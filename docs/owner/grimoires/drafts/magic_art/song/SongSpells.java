package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Song Magic, one drawing for every page: brass and rose staff lines with blocky notes, and one instrument or singing thing for each song. */
final class SongSpells extends MagicArt {
    private static final String[] PAGES = {"attribute_bolt", "attribute_cut", "attribute_field", "attribute_domain", "attribute_guard", "song_choir", "song_metronome", "song_harmony", "song_finale",
            "heal_lullaby", "mother_lullaby", "song_forte_bubbles", "song_silver_spiral"};
    private static final int STACCATO = 0, GLISS = 1, FIELD = 2, CONCERTO = 3, ARIA = 4, CHOIR = 5, METRONOME = 6, HARMONY = 7, FINALE = 8, HEAL = 9, MOTHER = 10, FORTE = 11, SILVER = 12;
    private static final int KIT = NAMES.length - 1;                       // the solid things of this magic (magic_kit_draft.png)
    private static final PaintFigure NOTE = fig("note_brass"), ROSY = fig("note_rosy"), SHINE = fig("note_silver"), BEAM = fig("beam_brass"), BEAM_ROSY = fig("beam_rosy"), BEAM_SILVER = fig("beam_silver"),
            CLEF = fig("clef"), HARP = fig("harp"), MOONFIG = fig("moon"), HORN = fig("horn"), BOOK = fig("book"), KEY = fig("key"), EBONY = fig("ebony");
    private static PaintFigure fig(String name) { return new PaintFigure("song_" + name, KIT); }

    private static final int BRASS = 0xFF8A5A1E, GOLD = 0xFFFFD24C, PALEGOLD = 0xFFFFF0B8, WINE = 0xFF5A1244, ROSEDEEP = 0xFFB43A86, ROSE = 0xFFFF86CE, PALE = 0xFFFFE6F6, WHITE = 0xFFFFFFFF,
            STEEL = 0xFF3C4A74, SILVERY = 0xFFC8D8F4, MINTDEEP = 0xFF147A4C, MINT = 0xFF8CFFC0, NIGHT = 0xFF120C3C;
    private static final float[] LX = new float[65], LY = new float[65], LZ = new float[65], LW = new float[65], SEEN = new float[10];

    @Override String[] pages() { return PAGES; }

    // ---------------------------------------------------------------- shared pieces
    /** One line of a staff through LX, LY, LZ: a dark soft seam round a solid bright bar. */
    private static void line(MagicMesh m, int n, float half, int core, int back, float left) {
        for (int o = 0; o < 2; o++) { for (int i = 0; i < n; i++) m.point(LX[i], LY[i], LZ[i], half * (o == 0 ? 2.7f : 1), alpha(o == 0 ? back : core, left * LW[i] * (o == 0 ? 0.6f * left : 1))); m.ribbon(o == 0 ? SOFT : RIBBON, false, 0, 0.5f); }
    }
    private static void bar(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float half, int argb) { m.point(x0, y0, z0, half, argb); m.point(x1, y1, z1, half, argb); m.ribbon(RIBBON, false, 0, 0.5f); }
    /** A flat ring on the level y. */
    private static void circle(MagicMesh m, float y, float r, float half, int core, int back, float left) {
        int n = Math.max(16, m.some(r > 6 ? 56 : 40, 16));
        for (int i = 0; i <= n; i++) { float a = i * TAU / n; LX[i] = cos(a) * r; LY[i] = y; LZ[i] = sin(a) * r; LW[i] = 1; }
        line(m, n + 1, half, core, back, left);
    }
    /** The turn that lets a figure show its face to you. */
    private static float face(MagicMesh m, float x, float z) { return (float) Math.atan2(m.eye(0) - x, m.eye(2) - z); }
    /** A figure whose middle is at x y z and that is {@code high} blocks tall ({@code units} its height in the model). */
    private static void put(MagicMesh m, PaintFigure f, float units, float x, float y, float z, float high, float yaw) {
        if (high < 0.05f) return; PaintFigure.rest(); f.draw(m, x, y - high / 2, z, high / units, yaw, 0, -99, 99, 0.1f, WHITE);
    }
    /** A blocky note: 0 brass, 1 rose, 2 silver; {@code pair} two joined by a beam. */
    private static void note(MagicMesh m, int colour, boolean pair, float x, float y, float z, float high, float yaw) {
        put(m, pair ? colour == 0 ? BEAM : colour == 1 ? BEAM_ROSY : BEAM_SILVER : colour == 0 ? NOTE : colour == 1 ? ROSY : SHINE, 18f, x, y, z, high, yaw);
    }
    /** A box with its long side from one point to another. */
    private static void rod(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float half, int dark, int light, float left) {
        float dx = x1 - x0, dy = y1 - y0, dz = z1 - z0; if (dx * dx + dy * dy + dz * dz < 1e-4f) return; axes(dx, dy, dz);
        box(m, (x0 + x1) / 2, (y0 + y1) / 2, (z0 + z1) / 2, dx / 2, dy / 2, dz / 2, F[3] * half, F[4] * half, F[5] * half, F[6] * half, F[7] * half, F[8] * half, dark, light, left);
    }
    /** The dot of a staccato note: a little cut diamond. */
    private static void dot(MagicMesh m, float x, float y, float z, float r, int argb) {
        if (r < 0.02f) return; for (int up = -1; up <= 1; up += 2) thorn(m, x, y, z, 0, up * r * 1.5f, 0, r, blend(argb, 0xFF7A2A10, 0.45f), blend(argb, WHITE, 0.55f));
    }
    /** A healing cross, turned to you. */
    private static void plus(MagicMesh m, float x, float y, float z, float s, float left) {
        if (s < 0.03f) return; m.facing(x, y, z, SEEN); float rx = SEEN[3], rz = SEEN[5];
        rod(m, x - rx * s, y, z - rz * s, x + rx * s, y, z + rz * s, s * 0.34f, 0xFF20B868, 0xFFD8FFE8, left); rod(m, x, y - s, z, x, y + s, z, s * 0.34f, 0xFF20B868, 0xFFD8FFE8, left);
    }
    /** A sharp accent spike that flies out. */
    private static void spike(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, boolean rose) { thorn(m, x, y, z, dx, dy, dz, half, rose ? ROSEDEEP : 0xFF9A5A0C, rose ? PALE : PALEGOLD); }

    // ---------------------------------------------------------------- the casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case STACCATO -> staccato(m, t, dur, len, p);
            case GLISS -> { if (len < 2.5f) glissUp(m, t, dur); else glissando(m, t, dur, len, p); }
            case FORTE -> { if (len < 2.5f) popUp(m, t, dur); else forte(m, t, dur, len, p); }
            case SILVER -> { if (len < 2.5f) coilUp(m, t, dur); else silver(m, t, dur, len, p); }
            default -> { return false; }
        }
        return true;
    }

    /** Staccato Bolt: three fat notes snap out four ticks apart, each with its dot, a square beat where it leaves and short broken bits of staff behind it. */
    private void staccato(MagicMesh m, float t, float dur, float len, float p) {
        for (int k = 0; k < 3; k++) {
            float tk = t - 4 * k; if (tk < 0) continue;
            float x = 1.8f + 1.7f * tk, bow = sin(PI * clamp(x / len)), z = (k - 1) * (1.6f + 1.2f * bow), y = k == 1 ? 0.75f + 1.3f * bow : 0.0f, pop = 0.6f + 0.4f * smooth(tk / 2), left = 1 - smooth((t - dur + 4) / 4);
            float b = tk / 8;                                                                  // the beat it leaves behind: a square that snaps open round the line of sight
            if (b < 1) for (int o = 0; o < 2; o++) { float r = (0.6f + 1.7f * ease(b)) * (o == 0 ? 1 : 0.68f), a = 0.4f * k + o * PI / 4; for (int i = 0; i < 4; i++) { float a0 = a + i * PI / 2, a1 = a0 + PI / 2; bar(m, 1.7f + 0.25f * k, cos(a0) * r, sin(a0) * r, 1.7f + 0.25f * k, cos(a1) * r, sin(a1) * r, 0.11f * (1 - b) * (o == 0 ? 1 : 0.7f), alpha(k == 1 ? ROSE : GOLD, 1 - b * b)); } }
            if (x >= len) { float e = (tk - (len - 1.8f) / 1.7f) / 8; sparks(m, len, y, z, 2.2f * p, e, 12, k, WHITE, k == 1 ? ROSE : GOLD); x = len; }
            for (int j = 0; j < 3; j++) {
                float at = 4.5f + 4.0f * j, age = (tk - (at - 1.8f) / 1.7f) / 9; if (at >= len - 1 || age <= 0 || age >= 1) continue;
                float bw = sin(PI * at / len), cz = (k - 1) * (1.6f + 1.2f * bw), cy = k == 1 ? 0.75f + 1.3f * bw : 0, rr = 0.8f + 1.1f * ease(age);
                for (int i = 0; i < 4; i++) { float a = i * PI / 2, c = a + PI / 2; bar(m, at, cy + cos(a) * rr, cz + sin(a) * rr, at, cy + cos(c) * rr, cz + sin(c) * rr, 0.17f * (1 - age), alpha(k == 1 ? ROSE : GOLD, left * (1 - age * age))); }
            }
            float grow = 1 + 1.2f * clamp(x / Math.max(1, len)), high = 2.8f * p * grow * pop * left;
            note(m, k == 1 ? 1 : 0, false, x, y, z, high, face(m, x, z) + 0.35f);
            dot(m, x - 0.1f, y + 0.65f * high, z, 0.11f * high, k == 1 ? ROSE : GOLD);              // the staccato dot
            for (int i = 0; i < 4 && x > 4; i++) { float a = i * PI / 2 + tk * 0.12f, c = a + PI / 2, rr = 0.64f * high; bar(m, x - 0.6f, y + cos(a) * rr, z + sin(a) * rr, x - 0.6f, y + cos(c) * rr, z + sin(c) * rr, 0.055f * high, alpha(k == 1 ? ROSE : GOLD, 0.9f * left)); }
            for (int d = 0; d < 6; d++) {                                                      // short cut-off pieces of staff: nothing is held
                float a = x - 1.0f - 2.0f * d, c = a - 0.85f; if (c < 1.0f) break;
                for (int l = 0; l < 3; l++) bar(m, c, y - 0.6f + 0.6f * l, z, a, y - 0.6f + 0.6f * l, z, 0.17f * (1 - 0.12f * d), alpha(k == 1 ? ROSE : GOLD, left * (1 - 0.13f * d)));
                stone(m, a - 0.4f, y - 0.45f + 0.45f * ((d + k) % 3), z, 0.16f * (1 - 0.1f * d) * left, d, 0.5f, BRASS, PALEGOLD);
            }
        }
    }

    /** Glissando: a broad staff sweeps out from a great clef, a run of notes climbs its five lines and a double bar shuts it at the far end. */
    private void glissando(MagicMesh m, float t, float dur, float len, float p) {
        float head = 1.2f + (len - 1.2f) * ease(t / 7), left = 1 - smooth((t - 0.72f * dur) / (0.28f * dur)); if (left <= 0) return;
        int n = Math.max(16, m.some(44, 16));
        for (int k = 0; k < 5; k++) {
            for (int i = 0; i <= n; i++) { float f = i / (float) n, x = 1.2f + (head - 1.2f) * f, w = 0.14f * sin(x * 0.7f - t * 0.5f); LX[i] = x; LY[i] = (k - 2) * 0.40f * spread(x) + w; LZ[i] = (k - 2) * 0.55f * spread(x) + 0.6f * w; LW[i] = clamp(f * 6); }
            line(m, n + 1, 0.1f * (0.7f + 0.3f * left), k % 2 == 0 ? GOLD : ROSE, WINE, left);
        }
        for (int i = 0, c = m.some(15, 8); i < c; i++) {                                       // the run: up the five lines, again and again
            float x = 2.4f + (len - 3.2f) * i / (c - 1f); if (x > head) break;
            int k = i % 5; float born = smooth((t - 7 * x / (len * 1.6f)) / 3), jump = 1 + 0.45f * (1 - born), y = (k - 2) * 0.40f * spread(x) + 0.14f * sin(x * 0.7f - t * 0.5f) + 0.65f, z = (k - 2) * 0.55f * spread(x);
            note(m, k % 2, i % 5 == 4, x, y, z, (1.35f + 0.12f * k) * born * jump * (0.4f + 0.6f * left), face(m, x, z) + 0.3f * sin(t * 0.3f + i));
        }
        for (int i = 0; i <= 24; i++) { float f = i / 24f, x = 1.6f + (head - 1.6f) * f; m.point(x, -1.0f + 2.0f * f + 0.16f * sin(x * 3.2f), -0.85f + 1.7f * f, 0.11f * sin(PI * (0.05f + 0.9f * f)), alpha(PALE, left * (1 - smooth((t - 9) / 8)))); }      // the slanted wavy glide of the written sign
        m.ribbon(FLAME, true, 2, -t * 0.12f);
        put(m, CLEF, 37f, 2.3f, 0.35f, -1.75f, 2.7f * p / 1.4f * ease(t / 4) * (0.3f + 0.7f * left), face(m, 2.3f, -1.75f));
        float shut = clamp((t - 5) / 3); if (shut > 0 && head > len - 0.6f) {
            for (int b = 0; b < 2; b++) rod(m, len - 0.7f * b, -1.7f - 0.6f * (1 - shut), -1.5f, len - 0.7f * b, 1.9f + 0.6f * (1 - shut), 1.5f, b == 0 ? 0.26f : 0.12f, BRASS, PALEGOLD, left);
            m.light(len, 0, 0, 2.0f, ROSE, clamp(1 - (t - 7) / 7)); ripple(m, len, 0, 0, 1, 0, 0, 2.6f, (t - 6) / 10, GOLD); sparks(m, len, 0, 0, 2.2f, (t - 6) / 12, 22, 3, WHITE, GOLD);
        }
        ripple(m, 1.5f, 0, 0, 1, 0, 0, 1.9f, t / 9, ROSE);
    }
    /** How far apart the five lines stand at x. */
    private static float spread(float x) { return 0.35f + 0.65f * smooth((x - 1.2f) / 3) + 1.3f * smooth((x - 3) / 12); }
    /** The cast itself round the body for Glissando (x is up here): five rings run up the caster. */
    private void glissUp(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - 0.6f * dur) / (0.4f * dur));
        for (int k = 0; k < 5; k++) { float h = 0.15f + 2.0f * ease((t - k) / 9f); if (t < k) continue; for (int i = 0; i <= 32; i++) { float a = i * TAU / 32; LX[i] = h + 0.12f * sin(a * 3 + t * 0.4f); LY[i] = cos(a) * (1.25f + 0.08f * k); LZ[i] = sin(a) * (1.25f + 0.08f * k); LW[i] = 1; } line(m, 33, 0.035f, k % 2 == 0 ? GOLD : ROSE, WINE, left * (1 - 0.12f * k)); }
    }

    /** One soap bubble of song: clear in the middle, rose and gold toward the rim, with two window lights on it. */
    private static void bubble(MagicMesh m, float x, float y, float z, float r, float t, int seed, int sides, float left) {
        if (r < 0.03f || left < 0.04f) return; int n = m.some(sides, 6), rows = Math.max(4, n * 2 / 3);
        for (int k = 0; k <= rows; k++) for (int i = 0; i <= n; i++) {
            float a = PI * k / rows, b = TAU * (i % n) / n, c = -cos(a), s = sin(a), wob = 1 + 0.07f * sin(b * 2 + t * 0.7f + seed) * s + 0.05f * sin(a * 3 - t * 0.6f + seed), u = cos(b) * s, w = sin(b) * s, px = x + u * r * wob, py = y + c * r * wob, pz = z + w * r * wob;
            float ex = m.eye(0) - px, ey = m.eye(1) - py, ez = m.eye(2) - pz, rim = 1 - Math.abs(u * ex + c * ey + w * ez) / Math.max(1e-4f, FlowParts.len(ex, ey, ez)), hue = 0.5f + 0.5f * sin(c * 2.6f + b + t * 0.15f + seed);
            m.node(px, py, pz, 0.5f, 0.5f, alpha(blend(blend(0xFFF8209C, 0xFF1484E8, hue), WHITE, rim * rim * rim * 0.6f), left * clamp(0.42f + 0.9f * rim * rim)));
        }
        m.net(SOFT, false, n + 1);
        m.facing(x, y, z, SEEN); float dx = SEEN[0], dy = SEEN[1], dz = SEEN[2], rx = SEEN[3], rz = SEEN[5], ux = SEEN[6], uy = SEEN[7], uz = SEEN[8];
        if (sides > 9) { for (int i = 0; i <= 24; i++) { float a = i * TAU / 24, c = cos(a) * r, s = sin(a) * r; m.point(x + rx * c + ux * s, y + uy * s, z + rz * c + uz * s, 0.07f * r, alpha(blend(ROSE, WHITE, 0.3f + 0.3f * sin(a * 2 + t * 0.2f)), left)); } m.ribbon(RIBBON, false, 0, 0.5f); }      // its skin's edge
        for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= 8; i++) { float f = i / 8f, a = (o == 0 ? 1.7f : -1.3f) + 1.1f * f, c = cos(a) * 0.74f * r, s = sin(a) * 0.74f * r, q = 0.68f * r; m.point(x + dx * q + rx * c + ux * s, y + dy * q + uy * s, z + dz * q + rz * c + uz * s, (o == 0 ? 0.13f : 0.075f) * r * sin(PI * (0.1f + 0.8f * f)), alpha(WHITE, left * (o == 0 ? 1 : 0.7f))); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
    }

    /** Forte Bubbles: a great bubble with a note singing inside wobbles away, small ones spiral round it and are left behind. */
    private void forte(MagicMesh m, float t, float dur, float len, float p) {
        float x = Math.min(len, 2.1f + 1.6f * t), R = 1.2f * Math.max(1, p) * (1 + 1.3f * clamp(x / Math.max(1, len))), left = 1 - smooth((t - dur + 3) / 3), y = 0.12f * sin(t * 0.7f) + 2.4f * sin(PI * clamp(x / Math.max(1, len))), grow = 0.55f + 0.45f * smooth(t / 4);
        for (int i = 0, n = m.some(8, 5); i < n; i++) { float e = t / 18, a = i * TAU / n + 0.3f, q = 0.9f + 1.5f * ease(e); if (e < 0.8f) bubble(m, 1.6f, cos(a) * q, sin(a) * q, 0.36f * sin(PI * clamp(e * 1.1f)), t, i, 8, 1); else sparks(m, 1.6f, cos(a) * q, sin(a) * q, 0.7f, (e - 0.8f) / 0.35f, 6, i, WHITE, ROSE); }
        for (int i = 0, n = m.some(12, 6); i < n; i++) {                                       // the string of small ones it sheds
            float at = 2.2f + i * 1.8f, age = (t - (at - 2.1f) / 1.6f) / 18; if (age <= 0 || age >= 1 || at >= len) continue; float a = i * 2.4f;
            float q = 0.8f + 1.8f * ease(age), by = sin(a) * q * 0.7f + 0.8f * age, bz = cos(a) * q;
            if (age < 0.8f) bubble(m, at, by, bz, 0.55f * (1 + 0.5f * rnd(i, 1)) * smooth(age * 6), t, i + 3, 8, 1); else sparks(m, at, by, bz, 1.0f, (age - 0.8f) / 0.2f, 5, i, WHITE, ROSE);
        }
        note(m, 1, true, x, y, 0, R * 1.2f * grow * left, face(m, x, 0) + 0.25f * sin(t * 0.5f));
        bubble(m, x, y, 0, R * grow * (1 + 0.08f * sin(t * 1.3f)), t, 1, 18, left);
        for (int i = 0; i < 3; i++) { float a = t * 0.6f + i * TAU / 3; bubble(m, x - 0.5f - 0.2f * i, y + cos(a) * 1.55f * R, sin(a) * 1.55f * R, 0.45f * R * grow, t, i + 9, 8, left); }
        for (int k = 0; k < 2; k++) { for (int i = 0; i <= 20; i++) { float f = i / 20f, a = f * 7 - t * 0.6f + k * PI, q = R * (0.95f - 0.6f * f), bx = x - 0.4f - 4.0f * f; LX[i] = Math.max(1.3f, bx); LY[i] = y + cos(a) * q; LZ[i] = sin(a) * q; LW[i] = (1 - f) * clamp(bx - 1.3f); } line(m, 21, 0.17f, k == 0 ? GOLD : ROSE, WINE, left); }
    }
    private void popUp(MagicMesh m, float t, float dur) {
        float e = t / dur;
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float a = i * 2.4f, h = 0.2f + 1.6f * frac(rnd(i, 2) + e * 0.8f); bubble(m, h, cos(a) * 1.25f, sin(a) * 1.25f, 0.2f * sin(PI * clamp(e)), t, i, 8, 1); }
    }

    /** Silver Spiral: two broad ribbons of silver wind out in a corkscrew with silver notes riding on them, and fling open at the end. */
    private void silver(MagicMesh m, float t, float dur, float len, float p) {
        float k0 = p / 1.2f, head = 1.0f + (len - 1.0f) * ease(t / 8), left = 1 - smooth((t - 0.7f * dur) / (0.3f * dur)); if (left <= 0) return;
        int n = Math.max(24, m.some(60, 24));
        for (int k = 0; k < 2; k++) {
            for (int i = 0; i <= n; i++) { float f = i / (float) n, x = 1.0f + (head - 1.0f) * f, a = x * 1.25f - t * 0.55f + k * PI, q = k0 * (1.25f - 0.25f * smooth((x - 1) / 4)) * (1 + 0.5f * (1 - left)); LX[i] = x; LY[i] = cos(a) * q; LZ[i] = sin(a) * q; LW[i] = clamp(f * 9); }
            line(m, n + 1, 0.12f * (0.4f + 0.6f * left), k == 0 ? SILVERY : WHITE, STEEL, left);
        }
        for (int i = 0, c = m.some(11, 6); i < c; i++) {
            float x = 1.8f + (len - 1.8f) * i / c; if (x > head) break;
            float a = x * 1.25f - t * 0.55f + (i % 2) * PI, q = 1.2f * k0 * (1 + 0.5f * (1 - left));
            note(m, 2, i % 4 == 3, x, cos(a) * q, sin(a) * q, 1.4f * smooth((t - x * 0.35f) / 3) * left, face(m, x, sin(a) * q) + 0.4f * sin(t * 0.4f + i));
        }
        for (int i = 0; i <= 36; i++) { float f = i / 36f, a = f * TAU * 2.2f + t * 0.5f, q = k0 * (0.4f + 1.5f * f) * ease(t / 6); m.point(1.5f + 0.4f * f, cos(a) * q, sin(a) * q, 0.11f * sin(PI * (0.05f + 0.9f * f)), alpha(SILVERY, 1 - smooth((t - 6) / 8))); }        // the spiral that winds up round the hand
        m.ribbon(RIBBON, false, 0, 0.5f);
        float e = (t - 7) / 14; if (e > 0 && head > len - 0.5f) { m.light(len, 0, 0, 1.6f, SILVERY, clamp(1 - e * 1.6f)); for (int o = 0; o < 2; o++) ripple(m, len, 0, 0, 1, 0, 0, 1.9f + 0.7f * o, e - 0.18f * o, o == 0 ? WHITE : SILVERY); sparks(m, len, 0, 0, 2.4f, e, 20, 5, WHITE, SILVERY); }
    }
    private void coilUp(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - 0.6f * dur) / (0.4f * dur)), up = ease(t / 10);
        for (int k = 0; k < 2; k++) { for (int i = 0; i <= 40; i++) { float f = i / 40f, a = f * 9 + k * PI - t * 0.4f; LX[i] = 0.1f + 2.0f * f * up; LY[i] = cos(a) * 1.25f; LZ[i] = sin(a) * 1.25f; LW[i] = sin(PI * (0.05f + 0.9f * f)); } line(m, 41, 0.055f, k == 0 ? SILVERY : WHITE, STEEL, left); }
    }

    // ---------------------------------------------------------------- the areas
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case FIELD -> choirField(m, t, dur, r);
            case CONCERTO -> concerto(m, t, dur, r);
            case ARIA -> aria(m, t, dur, r);
            case CHOIR -> choirCall(m, t, dur, r);
            case METRONOME -> metronome(m, t, dur, r);
            case HARMONY -> harmony(m, t, dur, r);
            case FINALE -> finaleWaves(m, t, dur, r);
            case HEAL -> healWaves(m, t, dur, r);
            case MOTHER -> cradle(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    /** Choir Field: a round staff on the ground, three pillars of voice where the spirits stand, a great open hymn book turning its pages above, and a ring on every beat. */
    private void choirField(MagicMesh m, float t, float dur, float r) {
        float in = smooth(t / 10), left = 1 - smooth((t - dur + 10) / 10); if (left <= 0) return;
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, r * 1.25f, 0, alpha(WINE, 0.6f * in * left));
        for (int k = 0; k < 5; k++) circle(m, 0.06f + 0.004f * k, r * (1 - 0.075f * k) * ease(t / (8f + k)), 0.05f, k == 0 ? GOLD : k % 2 == 0 ? PALEGOLD : ROSE, WINE, left);
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n + t * 0.015f, q = r * 0.88f, hop = Math.abs(sin(t * PI / 20 + i * PI / 2)), x = cos(a) * q, z = sin(a) * q; note(m, i % 2, i % 3 == 2, x, 0.55f + 0.45f * hop, z, 1.15f * smooth((t - i) / 6) * left, face(m, x, z)); }
        for (int s = 0; s < 3; s++) {                                                          // the voices of the three spirits (they stand at these places)
            float a = s * TAU / 3 + 0.5f, x = cos(a) * r * 0.62f, z = sin(a) * r * 0.62f, high = 4.3f * ease((t - 2 - s * 2) / 14);
            for (int k = 0; k < 2; k++) { for (int i = 0; i <= 24; i++) { float f = i / 24f, b = f * 7 - t * 0.22f + k * PI + s, q = 0.55f + 0.5f * f; LX[i] = x + cos(b) * q; LY[i] = 0.1f + high * f; LZ[i] = z + sin(b) * q; LW[i] = clamp(f * 6) * clamp((1 - f) * 2.5f); } line(m, 25, 0.1f, k == 0 ? GOLD : ROSE, WINE, left); }
            for (int j = 0; j < 2; j++) { float f = frac(t / 30f + j * 0.5f + s * 0.31f), y = 1.8f + 3.0f * f; note(m, j, false, x + 0.3f * sin(f * 9 + s), y, z, 1.15f * sin(PI * f) * in * left, face(m, x, z)); }
        }
        float open = ease((t - 3) / 10) * left;
        if (open > 0.02f) {
            float y = 3.6f + 0.15f * sin(t * 0.12f), yaw = face(m, 0, 0), s = 0.11f * open;
            PaintFigure.rest(); PaintFigure.bend(1, 0, 0.35f, 0); PaintFigure.bend(2, 0, -0.35f, 0); BOOK.draw(m, 0, y - 8 * s, 0, s, yaw, 0, -99, 99, 0.1f, WHITE);
            float turn = frac(t / 20), a = PI * ease(turn), rx = cos(yaw), rz = -sin(yaw), fx = sin(yaw), fz = cos(yaw);      // a page goes over on every beat
            for (int i = 0; i <= 6; i++) { float f = i / 6f, u = 15 * s * f * cos(a), w = 15 * s * f * (0.25f + sin(a) * 0.55f) + 0.12f; for (int e = 0; e < 2; e++) m.node(rx * u + fx * w, y + (e == 0 ? -7 : 7) * s, rz * u + fz * w, 0.4f, 0.4f, alpha(PALE, 0.9f * left)); }
            m.net(MOON, false, 2);
            m.halo(0, y, 0, 0.8f, 2.6f, alpha(ROSE, 0.55f * in * left));
        }
        for (int b = 1; b <= (int) (dur / 20); b++) ripple(m, 0, 0.12f, 0, 0, 1, 0, r * 1.02f, (t - 20 * b + 4) / 14f, b % 2 == 0 ? ROSE : PALEGOLD);      // one for every hurt
        sparks(m, 0, 0.3f, 0, r * 0.8f, t / 16, 20, 2, WHITE, GOLD);
    }

    /** Grand Concerto: a whole keyboard bursts out of the ground in a ring and runs outward in a wave, six trumpets blow from over the caster's head. */
    private void concerto(MagicMesh m, float t, float dur, float r) {
        float go = ease(t / 11), q = mix(1.8f, r, go), left = 1 - smooth((t - 0.65f * dur) / (0.35f * dur)); if (left <= 0) return;
        int n = m.some(36, 22);
        float wide = Math.min(0.2f, TAU * q / n / 4.6f) * (0.4f + 0.6f * left);
        for (int i = 0; i < n; i++) {
            float a = i * TAU / n, x = cos(a) * q, z = sin(a) * q, hop = Math.max(0, sin(t * 0.55f - i * 0.9f)) * (1.3f * (1 - 0.6f * clamp(t / dur))), yaw = (float) Math.atan2(cos(a), sin(a));
            PaintFigure.rest(); KEY.draw(m, x, 0.15f + hop * left, z, wide, yaw, -0.25f * hop, -99, 99, 0.1f, WHITE);
            int k = i % 7; if (k != 2 && k != 6) { float b = a + PI / n; PaintFigure.rest(); EBONY.draw(m, cos(b) * (q - 2.4f * wide), 0.15f + 3 * wide + hop * left, sin(b) * (q - 2.4f * wide), wide, (float) Math.atan2(cos(b), sin(b)), -0.25f * hop, -99, 99, 0.1f, WHITE); }
        }
        for (int o = 0; o < 2; o++) circle(m, 0.08f, Math.max(0.3f, q - 1.6f - 0.6f * o), 0.07f, o == 0 ? GOLD : ROSE, WINE, left);
        float in = ease(t / 5);
        for (int i = 0; i < 4; i++) {
            float a = (i - 1.5f) * 0.66f, cx = cos(a), cz = sin(a), x = cx * 3.6f, z = cz * 3.6f, y = 2.6f + 0.35f * (i % 2), s = 0.058f * in * (1 + 0.12f * sin(t * 1.5f + i)) * (0.3f + 0.7f * left);
            PaintFigure.rest(); HORN.draw(m, x - cx * 10 * s, y, z - cz * 10 * s, s, (float) Math.atan2(cx, cz), -0.18f, -99, 99, 0.1f, WHITE);
            for (int b = 0; b < 2; b++) { float e = frac(t / 12 + b * 0.5f), d = 4.6f + 3.0f * e; if (t > 3 + b * 4) ripple(m, cx * d, y + 0.35f, cz * d, cx, 0, cz, 0.6f + 1.4f * e, 0.2f + 0.7f * e, b == 0 ? PALEGOLD : ROSE); }
            float e = clamp((t - 2) / 18), d = mix(4.8f, r, ease(e)); note(m, i % 2, i % 2 == 0, cx * d, 2.0f + 1.6f * sin(PI * e), cz * d, 1.3f * smooth(e * 6) * left, face(m, cx * d, cz * d) + e * 3);
        }
        m.light(0, 0.4f, 0, 3.0f, ROSE, clamp(1 - t / 8));
        for (int i = 0, c = m.some(6, 3); i < c; i++) { float e = clamp((t - 4) / 20), a = i * TAU / c, d = mix(2.0f, r * 0.75f, ease(e)); note(m, i % 2, false, cos(a) * d, 1.0f + 2.6f * sin(PI * e), sin(a) * d, 1.1f * smooth(e * 6) * left, face(m, cos(a) * d, sin(a) * d) + e * 4); }
        sparks(m, 0, 0.8f, 0, r * 0.9f, t / 18, 36, 7, WHITE, GOLD);
    }

    /** Aria Armour: a staff coils round the body from feet to breast, set with thorns, and three great clefs circle it as shields. Everything stays under the eyes. */
    private void aria(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 10), left = 1 - smooth((t - dur + 12) / 12), k0 = Math.max(0.9f, r) / 1.2f; if (left <= 0) return;
        int n = Math.max(18, m.some(34, 18));
        for (int k = 0; k < 5; k++) {
            for (int i = 0; i <= n; i++) { float f = i / (float) n, a = f * TAU * 1.15f + k * TAU / 5 + t * 0.09f, q = k0 * (1.08f - 0.22f * f + 0.6f * (1 - in)); LX[i] = cos(a) * q; LY[i] = 0.06f + 1.32f * f * in; LZ[i] = sin(a) * q; LW[i] = sin(PI * (0.08f + 0.84f * f)); }
            line(m, n + 1, 0.038f, k % 2 == 0 ? GOLD : ROSE, WINE, left * 0.95f);
        }
        for (int i = 0, c = m.some(12, 6); i < c; i++) { float a = i * TAU / c + t * 0.09f, q = k0 * (0.98f + 0.6f * (1 - in)), y = 0.3f + 0.75f * (i % 3) / 2f; spike(m, cos(a) * q, y * in, sin(a) * q, cos(a) * 0.55f * left, 0.12f, sin(a) * 0.55f * left, 0.11f * left, i % 2 == 1); }
        for (int i = 0; i < 3; i++) { float a = i * TAU / 3 - t * 0.055f, x = cos(a) * 1.45f * k0, z = sin(a) * 1.45f * k0; put(m, CLEF, 37f, x, 0.78f + 0.07f * sin(t * 0.14f + i * 2), z, 1.35f * ease((t - 3 * i) / 8) * left, (float) Math.atan2(cos(a), sin(a))); }
        circle(m, 0.05f, 1.45f * k0, 0.06f, GOLD, WINE, left * 0.9f);
        ripple(m, 0, 0.1f, 0, 0, 1, 0, 2.6f, t / 14, ROSE); sparks(m, 0, 0.8f, 0, 2.2f, t / 16, 20, 9, WHITE, GOLD);
    }

    /** Choir of Spirits: the conductor's stick beats four over your head, and three pillars of light open where the spirits step out. */
    private void choirCall(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - 0.7f * dur) / (0.3f * dur)), in = ease(t / 7); if (left <= 0) return;
        for (int s = 0; s < 3; s++) {
            float a = s * TAU / 3, x = cos(a) * 2.4f, z = sin(a) * 2.4f;                       // where the three appear
            m.ring(0, 0.65f * in, alpha(PALEGOLD, 0.95f * left)); m.ring(1.6f, 0.45f * in, alpha(ROSE, 0.85f * left)); m.ring(3.4f * in, 0.12f, alpha(ROSE, 0)); m.turned(SOFT, false, x, 0, z, 0, 1, 0, 10, 1, 0.5f, 0.3f, t * 0.02f, 0, EVEN);
            circle3(m, x, 2.6f + 0.1f * sin(t * 0.2f + s), z, 0.5f * in, PALEGOLD, left); circle3(m, x, 2.75f + 0.1f * sin(t * 0.2f + s), z, 0.32f * in, ROSE, left);
            star(m, x, 2.2f + 0.1f * sin(t * 0.2f + s), z, cos(a), 0, sin(a), 0.42f * in * left, t * 0.08f + s, 0xFFB87A10, GOLD, PALEGOLD); m.halo(x, 2.2f, z, 0.6f, 0.9f, alpha(ROSE, 0.6f * left));
            circle3(m, x, 0.08f, z, 0.85f * in, GOLD, left); circle3(m, x, 0.1f, z, 0.6f * in, ROSE, left);
            for (int i = 0; i < 2; i++) { float f = frac(t / 22 + i * 0.5f + s * 0.2f); note(m, (s + i) % 2, i == 1, x + 0.5f * sin(f * 6 + s), 0.4f + 2.6f * f, z + 0.5f * cos(f * 6 + s), 1.0f * sin(PI * f) * left, face(m, x, z)); }
        }
        for (int k = 0; k < 3; k++) circle(m, 0.05f, (2.15f + 0.25f * k) * in, 0.028f, GOLD, WINE, left);
        // the stick: down, left, right, up, one stroke every seven ticks, its path left shining behind it
        for (int i = 0; i <= 18; i++) { float f = i / 18f, at = Math.max(0, t - 9 * (1 - f)); tip(at); m.point(TIP[0], TIP[1], TIP[2], 0.02f + 0.12f * f, alpha(blend(ROSE, PALEGOLD, f), left * f)); }
        m.ribbon(RIBBON, false, 0, 0.5f);
        tip(t); float x = TIP[0], y = TIP[1], z = TIP[2], bx = x * 0.25f, by = 2.8f, bz = z * 0.25f;
        rod(m, bx, by, bz, x, y, z, 0.07f, 0xFFB8AC98, WHITE, left); stone(m, bx, by, bz, 0.11f * left, 0.6f, 0.4f, 0xFF7A4A08, PALEGOLD); m.light(x, y, z, 0.7f, PALEGOLD, left);
    }
    private static final float[] TIP = new float[3], BX = {0, 0, -1, 1}, BY = {1, -0.7f, 0, 0};
    private static void tip(float t) { float q = t / 7; int i = (int) q % 4, j = (i + 1) % 4; float f = smooth(q - (int) q); TIP[0] = mix(BX[i], BX[j], f) * 0.4f; TIP[1] = 3.9f + mix(BY[i], BY[j], f) * 0.9f - 0.35f * sin(PI * f); TIP[2] = mix(BX[i], BX[j], f) * 1.5f; }
    private static void circle3(MagicMesh m, float x, float y, float z, float r, int argb, float left) { for (int i = 0; i <= 16; i++) { float a = i * TAU / 16; m.point(x + cos(a) * r, y, z + sin(a) * r, 0.055f, alpha(argb, left)); } m.ribbon(RIBBON, false, 0, 0.5f); }

    /** Metronome: a great pendulum of light swings over the brass box, a dial of sixty strokes marks its reach and every tick runs out over the ground. */
    private void metronome(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 12), left = 1 - smooth((t - dur + 12) / 12); if (left <= 0) return;
        float R = r * in;
        circle(m, 0.06f, R, 0.075f, GOLD, WINE, left); circle(m, 0.06f, R * 0.8f, 0.035f, ROSE, WINE, left * 0.8f);
        for (int i = 0, n = m.some(48, 24); i < n; i++) { float a = i * TAU / n, c = cos(a), s = sin(a); boolean big = i % (n / 12 == 0 ? 1 : n / 12) == 0; rod(m, c * R * (big ? 0.8f : 0.9f), 0.08f, s * R * (big ? 0.8f : 0.9f), c * R, 0.08f, s * R, big ? 0.17f : 0.08f, 0xFFD89A20, big ? PALEGOLD : GOLD, left); }
        int beat = (int) ((t + 5) / 10); float since = frac((t + 5) / 10);
        circle(m, 0.14f, Math.max(0.2f, R * ease(since * 1.15f)), 0.19f * (1 - since), beat % 2 == 0 ? PALEGOLD : ROSE, beat % 2 == 0 ? BRASS : WINE, left * (1 - since * since));
        float swing = 0.72f * sin(PI * t / 10), py = 1.9f, L = 5.2f * in;
        for (int g = 3; g >= 1; g--) { float a = 0.72f * sin(PI * (t - g * 1.3f) / 10); bar(m, 0, py, 0, 0, py + cos(a) * L, sin(a) * L, 0.16f, alpha(ROSE, 0.22f * (4 - g) * left)); }
        float cy = cos(swing), sz = sin(swing);
        rod(m, 0, py, 0, 0, py + cy * L, sz * L, 0.17f, 0xFFD89A20, PALEGOLD, left);
        float wy = py + cy * L * 0.72f, wz = sz * L * 0.72f;                                    // the sliding weight, a brass wedge: three blocks
        for (int i = 0; i < 3; i++) { float h = 0.36f * (i - 1), w = 0.9f - 0.19f * i; box(m, 0, wy + cy * h, wz + sz * h, 0.34f, 0, 0, 0, cy * 0.18f, sz * 0.18f, 0, -sz * w, cy * w, 0xFFC88A18, i == 1 ? PALEGOLD : GOLD, left); }
        stone(m, 0, py + cy * L, sz * L, 0.38f * in * left, 0.7f, t * 0.2f, ROSEDEEP, PALE); stone(m, 0, py, 0, 0.22f * in * left, 0.7f, 0.5f, 0xFFD89A20, PALEGOLD);
        for (int i = -4; i <= 4; i++) { float a = i * 0.18f; rod(m, 0, py + cos(a) * L * 1.14f, sin(a) * L * 1.14f, 0, py + cos(a) * L * 1.25f, sin(a) * L * 1.25f, i % 2 == 0 ? 0.14f : 0.08f, 0xFFD89A20, PALEGOLD, left); }
        float wall = R * ease(since * 1.15f); m.ring(0, Math.max(0.2f, wall), alpha(beat % 2 == 0 ? GOLD : ROSE, 0.55f * (1 - since) * left)); m.ring(1.1f * (1 - since), Math.max(0.2f, wall), alpha(ROSE, 0)); m.turned(SOFT, false, 0, 0.1f, 0, 0, 1, 0, 24, 0, 0, 0.5f, 0, 0, EVEN);
        float hit = Math.max(0, 1 - since * 3) * (beat % 2 == 0 ? 1 : 0.8f), side = sin(PI * (beat * 10 - 5) / 10f) > 0 ? 1 : -1, ex = sin(0.72f) * side * L, ey = py + cos(0.72f) * L;
        if (hit > 0 && t > 4) { m.light(0, ey, ex, 1.6f, beat % 2 == 0 ? GOLD : ROSE, hit * left); note(m, beat % 2, false, 0, ey + 0.8f + since, ex * 1.3f, 1.5f * hit * left, face(m, 0, ex)); }
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float a = i * TAU / n + t * 0.03f, x = cos(a) * r * 0.55f, z = sin(a) * r * 0.55f, f = frac(t / 20 + i * 0.37f); note(m, i % 2, false, x, 0.4f + 2.0f * f, z, 0.6f * sin(PI * f) * in * left, face(m, x, z)); }
    }

    /** Harmony: three waves of three colours, each a third of a turn behind the other, braid into one ring and run out to every friend; chords ride on their crests. */
    private void harmony(MagicMesh m, float t, float dur, float r) {
        float q = mix(2.2f, r, ease(t / 16)), left = 1 - smooth((t - 0.6f * dur) / (0.4f * dur)); if (left <= 0) return;
        int n = Math.max(32, m.some(64, 32));
        for (int k = 0; k < 3; k++) {
            for (int i = 0; i <= n; i++) { float a = i * TAU / n, w = a * 8 + t * 0.25f + k * TAU / 3, o = q + 0.55f * cos(w) * clamp(q / 3); LX[i] = cos(a) * o; LY[i] = 1.0f + 0.75f * sin(w); LZ[i] = sin(a) * o; LW[i] = 1; }
            line(m, n + 1, 0.14f, k == 0 ? GOLD : k == 1 ? ROSE : SILVERY, k == 0 ? BRASS : k == 1 ? WINE : STEEL, left);
        }
        for (int i = 0, c = m.some(9, 6); i < c; i++) { float a = i * TAU / c + t * 0.02f, x = cos(a) * q, z = sin(a) * q; for (int k = 0; k < 3; k++) note(m, k, false, x, 1.9f + 0.62f * k, z, 0.72f * smooth((t - 2 - k * 2) / 4) * left, face(m, x, z)); }
        circle(m, 0.06f, Math.max(0.3f, q), 0.09f, PALEGOLD, WINE, left);
        ripple(m, 0, 0.1f, 0, 0, 1, 0, r, t / 22, ROSE); m.light(0, 1.0f, 0, 2.4f, PALEGOLD, clamp(1 - t / 8));
    }

    /** Grand Finale on the ground: a wall of five lines runs out over everyone, and pillars of light with climbing notes leap up behind it. */
    private void finaleWaves(MagicMesh m, float t, float dur, float r) {
        float go = ease(t / 22), q = mix(2.2f, r, go), left = 1 - smooth((t - 0.62f * dur) / (0.38f * dur)); if (left <= 0) return;
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, q * 1.2f, 0, alpha(WINE, 0.45f * left));
        int n = Math.max(28, m.some(56, 28));
        for (int k = 0; k < 5; k++) {
            for (int i = 0; i <= n; i++) { float a = i * TAU / n, w = q * (1 - 0.012f * k); LX[i] = cos(a) * w; LZ[i] = sin(a) * w; LY[i] = 0.3f + 0.55f * k + 0.3f * sin(a * 6 - t * 0.3f) * (0.4f + 0.6f * go); LW[i] = 1; }
            line(m, n + 1, 0.11f * (0.5f + 0.5f * left), k % 2 == 0 ? GOLD : ROSE, WINE, left);
        }
        for (int i = 0, c = m.some(18, 9); i < c; i++) {
            float a = i * TAU / c + (i % 2) * 0.1f, d = r * (i % 2 == 0 ? 0.55f : 0.86f), x = cos(a) * d, z = sin(a) * d, born = clamp((q - d) / 2.5f) * ease((t - 5 - (i % 2) * 4) / 6); if (born <= 0.02f) continue;
            float high = 6.5f * born;
            m.ring(0, 0.6f * left, alpha(PALEGOLD, 0.8f * left)); m.ring(high * 0.5f, 0.4f * left, alpha(i % 2 == 0 ? ROSE : GOLD, 0.7f * left)); m.ring(high, 0.05f, alpha(ROSE, 0)); m.turned(SOFT, false, x, 0, z, 0, 1, 0, 6, 1, 1, -t * 0.05f, 0, 0, EVEN);
            rod(m, x, 0.05f, z, x, 0.6f + high * 0.6f, z, 0.13f * left, i % 2 == 0 ? ROSEDEEP : BRASS, i % 2 == 0 ? PALE : PALEGOLD, left);
            note(m, i % 2, i % 3 == 0, x, 0.8f + high * 0.6f + 2.0f * clamp((t - 10) / 30), z, 2.0f * born * left, face(m, x, z) + 0.3f * sin(t * 0.3f + i));
        }
        ripple(m, 0, 0.15f, 0, 0, 1, 0, r, t / 26, PALE); ripple(m, 0, 0.12f, 0, 0, 1, 0, r, (t - 7) / 26, ROSE);
    }

    /** Heal Lullaby on the ground: three low swells of sound, mint, rose, mint, roll out to everyone in reach with notes riding their crests; green crosses rise behind them. */
    private void healWaves(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - 0.65f * dur) / (0.35f * dur)); if (left <= 0) return;
        for (int w = 0; w < 3; w++) {
            float e = (t - 7 * w) / 30f; if (e <= 0) continue;
            float q = Math.max(1.2f, r * ease(Math.min(1, e))), fade = left * (e < 1 ? 1 : 0.6f) * (1 - 0.18f * w), high = (1.15f - 0.2f * w) * smooth(e * 5); int n = m.some(48, 24), main = w == 1 ? ROSE : MINT, deep = w == 1 ? ROSEDEEP : MINTDEEP;
            for (int i = 0; i <= n; i++) { float a = i * TAU / n; m.node(cos(a) * (q - 1.4f), 0.05f, sin(a) * (q - 1.4f), 0.5f, 0.5f, alpha(main, 0)); m.node(cos(a) * q, 0.07f, sin(a) * q, 0.5f, 0.5f, alpha(main, 0.7f * fade)); }
            m.net(SOFT, false, 2);
            for (int i = 0; i <= n; i++) { float a = i * TAU / n, h = high * (0.55f + 0.45f * sin(a * 12 + t * 0.35f + w * 2)); LX[i] = cos(a) * q; LY[i] = 0.1f + h; LZ[i] = sin(a) * q; LW[i] = 1;
                m.node(cos(a) * q, 0.05f, sin(a) * q, 0.5f, 0.5f, alpha(deep, 0.35f * fade)); m.node(cos(a) * q, 0.1f + h, sin(a) * q, 0.5f, 0.5f, alpha(main, 0.85f * fade)); }
            m.net(SOFT, false, 2);
            line(m, n + 1, 0.11f, main, w == 1 ? WINE : MINTDEEP, fade);
            for (int i = 0, c = m.some(7, 4); i < c; i++) { float a = i * TAU / c + w * 0.45f, x = cos(a) * q, z = sin(a) * q; note(m, w == 1 ? 1 : 2, i % 3 == 0, x, high + 0.55f + 0.2f * sin(t * 0.3f + i), z, 0.85f * smooth(e * 4) * fade, face(m, x, z)); }
        }
        float q = r * ease(t / 26);
        for (int i = 0, n = m.some(14, 8); i < n; i++) {
            float a = i * 2.39996f, d = r * (0.2f + 0.65f * (float) Math.sqrt((i + 0.5f) / n)), x = cos(a) * d, z = sin(a) * d, up = frac((t - 6) / 26 + rnd(i, 3)); if (q < d || t < 6) continue;
            plus(m, x, 0.3f + 2.4f * up, z, 0.46f * sin(PI * up) * left, 1);
        }
        m.halo(0, 0.6f, 0, 1.0f, 2.4f, alpha(MINT, 0.35f * clamp(1 - t / 20)));
    }

    /** Mother Lullaby on the one sung to: a cradle of five lines rocks it, a sleeping crescent moon hangs over it and drowsy letters float up. */
    private void cradle(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 10), left = 1 - smooth((t - dur + 10) / 10), k0 = Math.max(0.8f, r) / 1.6f; if (left <= 0) return;
        float rock = 0.2f * sin(t * 0.13f);
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, 2.3f * k0, 0, alpha(NIGHT, 0.7f * in * left));
        for (int k = 0; k < 5; k++) {                                                          // the hammock of song, hung from two stars
            for (int i = 0; i <= 24; i++) { float u = i / 12f - 1, z = u * 2.5f * k0, y = -1.55f + (0.25f + 1.6f * u * u + 0.1f * k * (1 - u * u * 0.6f)) * in + 0.05f * sin(u * 6 + t * 0.2f), c = cos(rock), s = sin(rock); LX[i] = (k - 2) * 0.3f * (1 - 0.7f * u * u); LY[i] = 1.9f + y * c + z * s; LZ[i] = z * c - y * s * 0.4f; LW[i] = 1; }
            line(m, 25, 0.075f, k % 2 == 0 ? PALEGOLD : ROSE, NIGHT, left);
        }
        for (int e = -1; e <= 1; e += 2) star(m, 0, 2.0f + e * sin(rock) * 2.4f * k0, e * 2.5f * k0 * cos(rock), 1, 0, 0, 0.4f * in * left, t * 0.05f, 0xFFB87A10, GOLD, PALEGOLD);
        float s = 0.11f * ease((t - 2) / 10) * left;
        if (s > 0.004f) { float my = 2.2f + 0.12f * sin(t * 0.09f); PaintFigure.rest(); PaintFigure.bend(0, 0, 0, rock * 0.9f); MOONFIG.draw(m, 0, my, 0, s, face(m, 0, 0), 0, -99, 99, 0.1f, WHITE); m.halo(0, my + 15 * s, 0, 0.9f, 2.2f, alpha(0xFF8C74FF, 0.55f * left)); }
        for (int i = 0; i < 3; i++) {
            float f = frac(t / 34f + i / 3f), x = 0.2f * sin(f * 7), y = 1.3f + 2.3f * f, z = 0.8f * k0 + 1.6f * f, h = (0.18f + 0.26f * f) * sin(PI * Math.min(1, f * 1.1f)) * in; if (h < 0.04f) continue;
            m.facing(x, y, z, SEEN); float rx = SEEN[3] * h, rz = SEEN[5] * h;
            rod(m, x - rx, y + h, z - rz, x + rx, y + h, z + rz, h * 0.2f, 0xFF4A50C0, PALE, left); rod(m, x + rx, y + h, z + rz, x - rx, y - h, z - rz, h * 0.2f, 0xFF4A50C0, PALE, left); rod(m, x - rx, y - h, z - rz, x + rx, y - h, z + rz, h * 0.2f, 0xFF4A50C0, PALE, left);
        }
        for (int i = 0, n = m.some(8, 5); i < n; i++) { float a = i * TAU / n + t * 0.03f, tw = 0.5f + 0.5f * sin(t * 0.4f + i * 2.1f); star(m, cos(a) * 2.4f * k0, 2.9f + 1.4f * rnd(i, 1), sin(a) * 2.4f * k0, cos(a), 0, sin(a), (0.08f + 0.1f * tw) * in * left, i, 0xFFB87A10, GOLD, PALEGOLD); }
        ripple(m, 0, 0.1f, 0, 0, 1, 0, 2.6f * k0, t / 16, ROSE); ripple(m, 0, 0.1f, 0, 0, 1, 0, 2.6f * k0, (t - dur * 0.5f) / 18, 0xFF8C74FF);
    }

    // ---------------------------------------------------------------- the bursts
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case STACCATO -> accent(m, t, dur, p);
            case HARMONY -> chord(m, t, dur, p);
            case FINALE -> finale(m, t, dur, p);
            case HEAL -> harp(m, t, dur, p);
            case MOTHER -> lull(m, t, dur, p);
            case FORTE -> pop(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    /** Where a staccato note strikes: two accent marks clap together over it, hard square spikes and a square beat jump out. */
    private void accent(MagicMesh m, float t, float dur, float p) {
        p *= 1.45f;
        float e = clamp(t / dur), k = ease(e * 2.2f), left = 1 - smooth((e - 0.55f) / 0.45f);
        m.light(0, 0, 0, 1.6f * p, PALEGOLD, clamp(1 - e * 4));
        m.facing(0, 0, 0, SEEN); float rx = SEEN[3], rz = SEEN[5];
        float shut = ease(e * 4);
        for (int s = -1; s <= 1; s += 2) {                                                     // the accent marks: ">" from the left and "<" from the right
            float o = (3.2f - 1.8f * shut) * p * s, tipx = (o - 0.8f * p * s), th = 0.17f * p * left;
            for (int h = -1; h <= 1; h += 2) rod(m, rx * o, 0.3f + h * 0.85f * p, rz * o, rx * tipx, 0.3f, rz * tipx, th, s < 0 ? 0xFFC88A18 : ROSEDEEP, s < 0 ? PALEGOLD : ROSE, left);
        }
        for (int i = 0, n = m.some(14, 8); i < n; i++) { float x = way(i, n, 0), y = way(i, n, 1), z = way(i, n, 2), d = p * (0.3f + 1.1f * k), l = p * (0.75f + 0.5f * rnd(i, 2)) * left; spike(m, x * d, y * d, z * d, x * l, y * l, z * l, 0.14f * p * left, i % 2 == 0); }
        for (int o = 0; o < 2; o++) { float r = p * (0.6f + 1.4f * ease(e * 1.7f - 0.15f * o)); for (int i = 0; i < 4; i++) { float a = i * PI / 2 + o * PI / 4, b = a + PI / 2; bar(m, cos(a) * r, -0.9f + 0.02f * o, sin(a) * r, cos(b) * r, -0.9f + 0.02f * o, sin(b) * r, 0.12f * p * left, alpha(o == 0 ? GOLD : ROSE, left)); } }
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + 0.6f, d = p * (0.4f + 1.3f * k), x = cos(a) * d, z = sin(a) * d; note(m, i % 2, false, x, 0.6f + 3.0f * p * e * (1.3f - e), z, 1.0f * p * left, face(m, x, z) + 4 * e); }
        dot(m, 0, 1.7f * p + 0.9f * ease(e * 2), 0, 0.42f * p * left, GOLD);
        sparks(m, 0, 0, 0, 2.2f * p, e * 1.3f, 16, 4, WHITE, GOLD);
    }

    /** Harmony on each friend: three rings, gold, rose and silver, lock round the body and a chord of three notes joined by light turns with them. */
    private void chord(MagicMesh m, float t, float dur, float p) {
        float in = ease(t / 9), left = 1 - smooth((t - 0.75f * dur) / (0.25f * dur)), R = 1.55f; if (left <= 0) return;
        for (int k = 0; k < 3; k++) { float a = k * TAU / 3 + t * 0.07f, o = R * (1 + 1.2f * (1 - in)); hoop(m, 0, -0.35f, 0, cos(a) * 0.3f, 1, sin(a) * 0.3f, o, 0.08f, 0.06f, t * 0.05f, 28, k == 0 ? 0xFF9A5A0C : k == 1 ? ROSEDEEP : STEEL, k == 0 ? PALEGOLD : k == 1 ? PALE : WHITE, left); }
        for (int k = 0; k < 3; k++) {
            float a = k * TAU / 3 - t * 0.09f, b = a + TAU / 3, x = cos(a) * R, z = sin(a) * R, y = -0.15f + 0.1f * sin(t * 0.2f + k * 2);
            bar(m, x, y, z, cos(b) * R, -0.15f + 0.1f * sin(t * 0.2f + (k + 1) * 2), sin(b) * R, 0.05f, alpha(PALE, left * in));
            note(m, k, false, x, y, z, 1.0f * in * left, face(m, x, z));
            float up = ease((t - 3 * k) / 10); note(m, k, false, 0, 1.1f + 0.75f * k * up, 0, 0.9f * up * left, face(m, 0, 0) + 0.3f * sin(t * 0.15f + k));
        }
        circle(m, -0.93f, R * 1.15f * in, 0.06f, GOLD, WINE, left);
        m.halo(0, 0, 0, 0.7f, 1.6f, alpha(PALEGOLD, 0.45f * clamp(1 - t / 16))); sparks(m, 0, -0.2f, 0, 2.0f, t / 18, 14, 11, WHITE, ROSE);
    }

    /** Grand Finale: everything at once; a golden clef taller than a house rises over the singer, the staff whirls open round it and notes go off like fireworks, a pause sign crowns it. */
    private void finale(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), k = ease(e * 1.7f), left = 1 - smooth((e - 0.68f) / 0.32f);
        m.light(0, 0.5f, 0, 1.8f * p, ROSE, 1 - clamp(e * 4));
        float high = 1.55f * p * ease(e * 4) * (1 - 0.85f * smooth((e - 0.82f) / 0.18f)), cy = 1.3f + high / 2 + 0.5f * p * ease(e * 1.4f);
        m.halo(0, cy, 0, 1.0f, high * 0.8f, alpha(0xFFFF7AC8, 0.6f * left));
        put(m, CLEF, 37f, 0, cy, 0, high, face(m, 0, 0) + 0.5f * sin(e * 6));
        float top = cy + high / 2 + 0.7f;                                                      // the pause sign: a bow and a dot
        for (int i = 0; i <= 16; i++) { float a = PI * i / 16; m.facing(0, top, 0, SEEN); float q = 0.42f * p * cos(a) * ease(e * 3 - 0.4f); m.point(SEEN[3] * q, top + 0.3f * p * sin(a) * ease(e * 3 - 0.4f), SEEN[5] * q, 0.14f * sin(PI * (0.12f + 0.76f * i / 16f)) * left, alpha(PALEGOLD, left)); }
        m.ribbon(RIBBON, false, 0, 0.5f); stone(m, 0, top + 0.02f, 0, 0.22f * ease(e * 3 - 0.5f) * left, t * 0.2f, 0.5f, BRASS, PALEGOLD);
        int c = Math.max(24, m.some(52, 24));
        for (int l = 0; l < 5; l++) { for (int i = 0; i <= c; i++) { float f = i / (float) c, a = TAU * 1.4f * f + e * 6 + l * 0.06f, q = p * (0.3f + 1.75f * k * (0.4f + 0.6f * f)); LX[i] = cos(a) * q; LZ[i] = sin(a) * q; LY[i] = -0.7f + 0.3f * l + 3.4f * k * (1 - f) + 0.25f * sin(a * 3 + t * 0.3f); LW[i] = clamp(f * 6) * clamp((1 - f) * 6); } line(m, c + 1, 0.11f, l % 2 == 0 ? PALEGOLD : ROSE, l % 2 == 0 ? BRASS : ROSEDEEP, left * clamp(e * 9)); }
        for (int i = 0, n = m.some(18, 9); i < n; i++) {                                       // three salvos of notes
            int salvo = i % 3; float se = clamp((e - 0.04f - 0.2f * salvo) / 0.6f); if (se <= 0 || se >= 1) continue;
            float a = i * 2.39996f, d = p * (0.3f + 1.7f * ease(se) * (0.6f + 0.4f * rnd(i, 1))), x = cos(a) * d, z = sin(a) * d, y = cy + p * (0.9f * rnd(i, 2) - 0.3f) * ease(se) - 2.6f * se * se;
            note(m, i % 2, i % 4 == 0, x, y, z, 1.5f * smooth(se * 6) * (1 - smooth((se - 0.65f) / 0.35f)), face(m, x, z) + se * 4);
            sparks(m, x, y, z, 1.3f, se * 1.6f, 6, i, WHITE, GOLD);
        }
        for (int o = 0; o < 3; o++) ripple(m, 0, -0.85f, 0, 0, 1, 0, (2.0f + 0.4f * o) * p, e * 2.0f - 0.22f * o, o == 1 ? PALEGOLD : ROSE);
    }

    /** Heal Lullaby on the singer: a golden harp hangs over the head, its strings are plucked one by one and notes and green crosses drift down round the body. */
    private void harp(MagicMesh m, float t, float dur, float p) {
        float in = ease(t / 9), left = 1 - smooth((t - dur + 12) / 12), k0 = Math.max(0.9f, p) / 1.4f; if (left <= 0) return;
        float high = 1.9f * k0 * in * left, s = high / 32, y = 1.15f + 0.1f * sin(t * 0.1f), yaw = face(m, 0, 0);
        if (s > 0.004f) {
            m.halo(0, y + high / 2, 0, 0.8f, high * 0.7f, alpha(GOLD, 0.3f * left));
            PaintFigure.rest(); HARP.draw(m, 0, y, 0, s, yaw, 0, -99, 99, 0.1f, WHITE);
            float rx = cos(yaw), rz = -sin(yaw); int which = (int) (t / 3) % 6; float x = -6.4f + 2.8f * which + 0.3f, ring = 1 - frac(t / 3);
            for (int i = 0; i <= 10; i++) { float f = i / 10f, w = 0.6f * s * sin(f * PI * 3 + t * 2) * sin(PI * f) * ring, u = x * s + w; m.point(rx * u, y + s * mix(24 - 4.6f * which, 28.4f, f), rz * u, 0.09f * ring + 0.02f, alpha(WHITE, left)); }
            m.ribbon(RIBBON, true, 0, 0.5f);
        }
        for (int i = 0, n = m.some(8, 5); i < n; i++) {
            float f = frac(t / 36f + i / (float) n), a = i * TAU / n * 3 + f * 2.5f, q = 0.8f + 0.55f * f, x = cos(a) * q, z = sin(a) * q, yy = 1.7f - 2.4f * f, big = sin(PI * f) * in * left;
            if (i % 2 == 0) note(m, 1, false, x, yy, z, 0.6f * big, face(m, x, z) + 0.4f * sin(t * 0.2f + i)); else plus(m, x, yy, z, 0.24f * big, 1);
        }
        for (int k = 0; k < 2; k++) { for (int i = 0; i <= 36; i++) { float f = i / 36f, a = f * TAU * 1.6f + t * 0.06f + k * PI, q = 1.15f * k0; LX[i] = cos(a) * q; LY[i] = 1.4f - 2.3f * f * in; LZ[i] = sin(a) * q; LW[i] = sin(PI * (0.05f + 0.9f * f)); } line(m, 37, 0.035f, k == 0 ? MINT : ROSE, k == 0 ? MINTDEEP : WINE, left); }
        sparks(m, 0, 0.4f, 0, 2.2f, t / 20, 16, 6, WHITE, MINT);
    }

    /** Mother Lullaby from the singer (+x is where they look): the song leaves their lips as a slow swaying staff with drowsy notes on it. */
    private void lull(MagicMesh m, float t, float dur, float p) {
        float head = ease(t / (0.55f * dur)), left = 1 - smooth((t - 0.65f * dur) / (0.35f * dur)); if (left <= 0) return;
        for (int side = -1; side <= 1; side += 2) {
            for (int k = 0; k < 3; k++) { for (int i = 0; i <= 28; i++) { float f = i / 28f * head, x = 0.9f + 6.5f * f; LX[i] = x; LY[i] = 0.15f + (k - 1) * 0.26f * smooth(f * 3) + 0.4f * sin(x * 1.1f - t * 0.18f + side) * f; LZ[i] = side * lullZ(x, t) + (k - 1) * 0.12f; LW[i] = clamp(i / 5f) * clamp((28 - i) / 8f); } line(m, 29, 0.075f, k == 1 ? ROSE : PALEGOLD, NIGHT, left); }
            for (int i = 0, n = m.some(3, 2); i < n; i++) { float f = frac(i / (float) n + t / 50 + side * 0.17f), x = 2.1f + 4.9f * f; if (f > head) continue; float z = side * lullZ(x, t); note(m, 1, i == 2, x, 1.05f + 0.4f * sin(x * 1.1f - t * 0.18f + side) * f, z, 1.2f * sin(PI * Math.min(1, f * 1.15f)) * left, face(m, x, z) + 0.3f * sin(t * 0.15f + i)); }
        }
        for (int o = 0; o < 3; o++) { float e = frac(t / 18 + o / 3f); ripple(m, 1.1f + 2.0f * e, 0.2f, 0, 1, 0, 0, 0.9f + 1.5f * e, 0.15f + 0.8f * e, o % 2 == 0 ? ROSE : 0xFF8C74FF); }
    }

    private static float lullZ(float x, float t) { float f = (x - 0.9f) / 6.5f; return 0.45f + 1.9f * sin(PI * 0.8f * clamp(f)) + 0.2f * sin(x * 1.3f - t * 0.14f); }

    /** Where a Forte Bubble lands: it swells once, its skin flies apart in rags and drops, foam runs out to the edge of the blow and the notes it held jump free. */
    private void pop(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), swell = clamp(t / 3), h = clamp((t - 3) / (dur - 3)), R = 2.0f * p, left = 1 - smooth((h - 0.6f) / 0.4f);
        if (t < 3) { bubble(m, 0, 0.1f, 0, R * (0.4f + 0.45f * ease(swell)), t, 2, 18, 1); note(m, 1, true, 0, 0.1f, 0, R * 0.7f, face(m, 0, 0)); return; }
        m.light(0, 0, 0, R * 0.8f, ROSE, clamp(1 - h * 4));
        for (int i = 0, n = m.some(12, 7); i < n; i++) {                                        // rags of the skin
            float a = i * TAU / n, up = 0.75f * sin(i * 2.1f), v = R * (0.75f + 0.65f * ease(h)), s = (float) Math.sqrt(1 - up * up);
            for (int k = 0; k <= 8; k++) { float f = k / 8f, b = a + (f - 0.5f) * 0.95f * (1 - 0.4f * h); m.point(cos(b) * s * v, (up + 0.18f * sin(f * 3 + i)) * v - R * 0.6f * h * h, sin(b) * s * v, R * 0.13f * sin(PI * (0.08f + 0.84f * f)) * (1 - h), alpha(i % 2 == 0 ? ROSE : 0xFF8ADCFF, 0.95f * left)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float x = way(i, n, 0), y = way(i, n, 1), z = way(i, n, 2), v = R * (0.6f + 0.9f * ease(h) * (0.5f + rnd(i, 1))); FlowWet.dye(0xFF5A9CE0, 0xFFD8F4FF, WHITE); FlowWet.glob(m, x * v, y * v * 0.7f - 1.6f * h * h, z * v, x, y - 2 * h, z, 0.14f * p * (1 - h * h), 0.7f, 0, i, 6, left); }
        for (int i = 0, n = m.some(12, 8); i < n; i++) { float a = i * TAU / n, d = R * (0.35f + 0.9f * ease(h * 1.5f)), x = cos(a) * d, z = sin(a) * d; bubble(m, x, -0.75f, z, p * (0.2f + 0.14f * rnd(i, 4)) * smooth(h * 8) * left, t, i, 8, 1); }        // foam on the ground out to the reach of the blow
        for (int i = 0; i < 5; i++) { float a = i * TAU / 5 + 0.5f, d = R * (0.3f + 0.7f * ease(h * 1.3f)), x = cos(a) * d, z = sin(a) * d; note(m, i % 2, i == 2, x, 0.6f + 3.4f * ease(h) - 1.0f * h * h, z, 1.2f * p * smooth(h * 7) * left, face(m, x, z) + 3 * h); }
        FlowWet.dye(0xFFB0327C, 0xFFFF9AD8, WHITE); FlowWet.crown(m, 0, -0.9f, 0, 0, 1, 0, R, R * 0.8f, h * 1.15f, 8, 3, 1);
        ripple(m, 0, -0.85f, 0, 0, 1, 0, R * 1.3f, h * 1.3f, PALE); sparks(m, 0, 0, 0, R * 1.2f, h * 1.2f, 22, 8, WHITE, ROSE);
    }
}
