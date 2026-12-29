package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSoft.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Rock Magic: raw grey boulders, flint, gravel, jagged crags and a torn-out peak; broken ground, dust and weight, with the amber light of the magic in the breaks. */
final class RockSpells extends MagicArt {
    private static final String[] PAGES = {"attribute_bolt", "attribute_cut", "attribute_field", "attribute_domain", "attribute_guard", "boulder_titan", "boulder_barrage", "gravel_spray", "flint_shards",
        "rockslide_skate", "rock_fortress", "rolling_boulder", "rock_hide", "avalanche_crush", "mountain_fall", "ultimate_rock"};
    private static final int KIT = picture("magic_kit_rock");
    private static final PaintFigure BOULDER = new PaintFigure("rock_boulder", KIT), HALF = new PaintFigure("rock_half", KIT), LUMP = new PaintFigure("rock_lump", KIT), BIT = new PaintFigure("rock_bit", KIT),
        BITA = new PaintFigure("rock_bita", KIT), BITD = new PaintFigure("rock_bitd", KIT), CRAG = new PaintFigure("rock_crag", KIT), FLAKE = new PaintFigure("rock_flake", KIT), SPIKE = new PaintFigure("rock_spike", KIT),
        PLATE = new PaintFigure("rock_plate", KIT), PEAK = new PaintFigure("rock_peak", KIT),
        KNAP = new PaintFigure("rock_knap", KIT);
    /** The block tiles in the bottom row of the sheet. */
    private static final int STONE = 0, COBBLE = 1, ANDESITE = 2, GRAVEL = 4, DEEP = 5, PIT = 6;
    private static final int DUST = 0xFFC9C5BC, SHADE = 0xFF77726C, AMBER = 0xFFFF9638, PALE = 0xFFFFE2B4, WHITE = 0xFFFFFFFF, DIM = 0xFFC4C4CA;
    /** The ground under the eye in a cast. */
    private static final float G = -1.58f, PI = (float) Math.PI, TAU = 2 * PI;

    @Override String[] pages() { return PAGES; }
    @Override float blow(int spell, float dur) { return spell == 15 && dur > 200 + 20 ? 200 : -1; }
    static float dark(float t, float hit, float most) { float e = t - hit; return e < 0 || e > 8 ? 0 : most * smooth(e / 1.2f) * (1 - smooth((e - 2.5f) / 5.5f)); }

    // ------------------------------------------------------------------ parts
    /** A figure, {@code wide} blocks for 16 of its pixels, tumbled by rx, ry, rz. */
    private static void rock(MagicMesh m, PaintFigure f, float x, float y, float z, float wide, float rx, float ry, float rz, int tone) {
        float ex = m.eye(0) - x, ey = m.eye(1) - y, ez = m.eye(2) - z;                              // a stone close to the eye is smaller, so it never covers the view
        wide *= clamp(((float) Math.sqrt(ex * ex + ey * ey + ez * ez) - 0.5f) / (0.5f + 2 * Math.min(1.8f, wide)));
        if (wide < 0.03f || tone >>> 24 < 8) return;
        PaintFigure.rest(); PaintFigure.bend(0, rx, ry, rz);
        f.draw(m, x, y, z, wide / 16, 0, 0, -99, 99, 0.1f, tone);
    }

    /** One of three pebbles by number. */
    private static PaintFigure bit(int i) { return i % 3 == 0 ? BIT : i % 3 == 1 ? BITA : BITD; }

    private static void dust(MagicMesh m, float x, float y, float z, float r, float thick, int seed, float t, float ground) {
        if (thick < 0.03f) return;
        floor = ground; puff(m, x, y, z, r, SHADE, DUST, Math.min(1, thick), seed, t); floor = AIR;
    }

    /** A low wall of dust that runs outward along the ground. */
    private static void surge(MagicMesh m, float x, float y, float z, float r, float high, float thick, int seed, float t) {
        if (thick < 0.03f || r < 0.2f) return;
        for (int i = 0, n = m.some(Math.max(8, Math.round(r * 3.2f)), 7); i < n; i++) {
            float a = i * TAU / n + seed, q = r * (0.9f + 0.2f * rnd(i, seed)), h = high * (0.7f + 0.6f * rnd(i, seed + 3));
            dust(m, x + cos(a) * q, y + h * 0.35f, z + sin(a) * q, h, thick, i + seed, t, y);
        }
    }

    /** A crack in the ground, dark, with the amber of the magic down in it. */
    private static void crack(MagicMesh m, float x, float y, float z, float half, float turn, float dark, float glow) {
        if (half < 0.05f) return;
        m.sign(CRACK, false, x, y + 0.02f, z, 0, 1, 0, half, turn, alpha(0xFF141418, dark));
        if (glow > 0.03f) m.sign(CRACK, true, x, y + 0.035f, z, 0, 1, 0, half * 0.62f, turn, alpha(AMBER, glow));
    }

    /** A dark round under something heavy that is coming down. */
    private static void shadow(MagicMesh m, float x, float y, float z, float r, float thick) {
        if (thick > 0.03f && r > 0.05f) m.sign(SOFT, false, x, y + 0.03f, z, 0, 1, 0, r, 0, alpha(0xFF08080A, thick));
    }

    private static final float[] F = new float[9];
    /** A block with the stone texture on it, turned by yaw and tipped by roll; only the sides you see. Half sizes. */
    private static void block(MagicMesh m, int tile, float x, float y, float z, float hx, float hy, float hz, float yaw, float roll, int seed, float tone) {
        if (hx < 0.02f || hy < 0.02f || hz < 0.02f || tone < 0.03f) return;
        float c = cos(yaw), s = sin(yaw), cr = cos(roll), sr = sin(roll);
        F[0] = c * cr; F[1] = sr; F[2] = -s * cr; F[3] = -c * sr; F[4] = cr; F[5] = s * sr; F[6] = s; F[7] = 0; F[8] = c;
        for (int f = 0; f < 6; f++) {
            int a = f / 2, u = a == 0 ? 2 : 0, v = a == 1 ? 2 : 1; float side = f % 2 == 0 ? 1 : -1, h = a == 0 ? hx : a == 1 ? hy : hz, hu = u == 0 ? hx : hz, hv = v == 1 ? hy : hz;
            float nx = F[a * 3] * side, ny = F[a * 3 + 1] * side, nz = F[a * 3 + 2] * side, px = x + nx * h, py = y + ny * h, pz = z + nz * h;
            if (nx * (m.eye(0) - px) + ny * (m.eye(1) - py) + nz * (m.eye(2) - pz) <= 0) continue;
            float lit = clamp(0.62f + 0.34f * ny + 0.16f * nx - 0.08f * nz); int col = alpha(blend(0xFF3A3A42, WHITE, lit), tone);
            float wu = Math.min(62, hu * 32), wv = Math.min(62, hv * 32), u0 = tile * 64 + 1 + (int) (rnd(seed, f) * (62 - wu) / 4) * 4, v0 = 449 + (int) (rnd(seed, f + 7) * (62 - wv) / 4) * 4;
            for (int k = 0; k < 4; k++) {
                float p = (k & 1) * 2 - 1, q = (k >> 1) * 2 - 1;
                m.node(px + F[u * 3] * hu * p + F[v * 3] * hv * q, py + F[u * 3 + 1] * hu * p + F[v * 3 + 1] * hv * q, pz + F[u * 3 + 2] * hu * p + F[v * 3 + 2] * hv * q, (u0 + wu * (k & 1)) / 512f, (v0 + wv * (1 - (k >> 1))) / 512f, col);
            }
            m.net(KIT, false, 2);
        }
    }

    /** The broken floor of a crater: a ragged round of dark stone just over the ground. */
    private static void crater(MagicMesh m, float x, float y, float z, float r, float thick, int seed) {
        if (r < 0.1f || thick < 0.03f) return;
        int n = m.some(14, 8);
        for (int i = 0; i < n; i++) {
            float a = i * TAU / n + seed, b = (i + 1) * TAU / n + seed, ra = r * (0.8f + 0.35f * rnd(i, seed)), rb = r * (0.8f + 0.35f * rnd((i + 1) % n, seed));
            m.node(x, y + 0.012f, z, (PIT * 64 + 32) / 512f, 480 / 512f, alpha(0xFFB8B8C0, thick)); m.node(x, y + 0.012f, z, (PIT * 64 + 32) / 512f, 480 / 512f, alpha(0xFFB8B8C0, thick));
            m.node(x + cos(a) * ra, y + 0.012f, z + sin(a) * ra, (PIT * 64 + 32 + 30 * cos(a)) / 512f, (480 + 30 * sin(a)) / 512f, alpha(WHITE, thick)); m.node(x + cos(b) * rb, y + 0.012f, z + sin(b) * rb, (PIT * 64 + 32 + 30 * cos(b)) / 512f, (480 + 30 * sin(b)) / 512f, alpha(WHITE, thick));
            m.net(KIT, false, 2);
        }
    }

    /** Slabs of the ground thrown up in a ring, their outer side lifted. {@code up} 0..1 how far they stand. */
    private static void heave(MagicMesh m, float x, float y, float z, float r, int n, float wide, float tip, float up, int seed) {
        if (up <= 0.01f) return;
        n = m.some(n, Math.min(n, 6));
        for (int i = 0; i < n; i++) {
            float a = (i + 0.4f * rnd(i, seed)) * TAU / n + seed, q = r * (0.92f + 0.18f * rnd(i, seed + 1)), w = wide * (0.75f + 0.55f * rnd(i, seed + 2)), lean = tip * (0.6f + 0.8f * rnd(i, seed + 4)) * up;
            // local +x points outward once turned by yaw = a, so a roll of +lean lifts the outer edge
            block(m, i % 3 == 0 ? COBBLE : i % 3 == 1 ? STONE : ANDESITE, x + cos(a) * q, y - w * 0.22f + w * 0.55f * sin(lean) * up, z + sin(a) * q, w * 0.55f, w * 0.20f, w * 0.48f, a, lean, i + seed, 1);
            if (i % 2 == 0) block(m, DEEP, x + cos(a + 0.2f) * (q + w * 0.4f), y + 0.06f * up, z + sin(a + 0.2f) * (q + w * 0.4f), w * 0.2f * up, w * 0.2f * up, w * 0.2f * up, a * 2, 0.4f, i, 1);
        }
    }

    /** Stones thrown out of a blow, on real arcs, resting where they fall. {@code age} in ticks. */
    private static void spray(MagicMesh m, float x, float y, float z, float age, int n, float out, float up, float wide, float ground, float fade, int seed) {
        if (age <= 0 || fade <= 0.03f) return;
        for (int i = 0, k = m.some(n, n / 3); i < k; i++) {
            float a = i * 2.39996f + seed, v = out * (0.45f + 0.8f * rnd(i, seed)) / 9, vy = up * (0.45f + 0.75f * rnd(i, seed + 1)) / 5, g = up / 45;
            float w = wide * (0.55f + 0.9f * rnd(i, seed + 2)) * fade, land = (vy + (float) Math.sqrt(vy * vy + 2 * g * Math.max(0.01f, y - ground))) / g, a2 = Math.min(age, land);
            float px = x + cos(a) * v * a2, pz = z + sin(a) * v * a2, py = Math.max(ground + w * 0.22f, y + vy * a2 - 0.5f * g * a2 * a2);
            rock(m, i % 5 == 4 ? LUMP : bit(i), px, py, pz, i % 5 == 4 ? w * 0.85f : w, a2 * 0.5f + i, a2 * 0.3f + i * 2, a2 * 0.4f, WHITE);
        }
    }

    /** A thin line of the magic's light from one place to another, brightest at its head. */
    private static void thread(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float half, float on) {
        if (on < 0.03f) return;
        m.streak(SOFT, true, x0, y0, z0, x1 - x0, y1 - y0, z1 - z0, half * 2.6f, alpha(AMBER, 0), alpha(AMBER, on * 0.8f));
        m.streak(STREAK, true, x0, y0, z0, x1 - x0, y1 - y0, z1 - z0, half, alpha(AMBER, on * 0.2f), alpha(PALE, on));
    }

    /** A standing ring of grit and small stones round the path at x: the air punched aside by something heavy. */
    private static void punch(MagicMesh m, float x, float y, float age, float reach, int seed, float t) {
        float h = age / 8;
        if (h <= 0 || h >= 1) return;
        float q = 0.9f + reach * ease(h);
        for (int i = 0, n = m.some(12, 7); i < n; i++) {
            float a = i * TAU / n + seed, cy = y + sin(a) * q, cz = cos(a) * q;
            if (i % 2 == 1) dust(m, x, cy, cz, 0.30f + 0.30f * h, 0.8f * (1 - h * h), i + seed, t, G);
            if (cy > G) rock(m, i % 4 == 0 ? LUMP : bit(i), x + h, cy, cz, (i % 2 == 0 ? 0.55f : 0.36f) * (1 - h * h), t + i, i, t, WHITE);
        }
        m.wave(x - 0.2f, y, 0, 1, 0, 0, q * 1.15f, h, alpha(PALE, 0.7f));
    }

    // ------------------------------------------------------------------ casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 0 -> bolt(m, t, dur, len);
            case 6 -> barrage(m, t, dur, len);
            case 7 -> gravel(m, t, dur, len);
            case 8 -> flint(m, t, dur, len);
            case 9 -> { int q = m.quads(); skate(m, t, dur, len); OwnEye.ahead(m, q, len, 1.6f); }
            case 11 -> roller(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }

    /** The ground beside you rips: two plates tip up and stones leap from them to the place in front where the throw gathers. */
    private static void rip(MagicMesh m, float t, float dur, float tx, float ty, float tz, int stones) {
        float up = ease(t / 2.5f), down = 1 - smooth((t - dur * 0.55f) / (dur * 0.45f));
        for (int s = -1; s <= 1; s += 2) {
            float z = s * 1.7f;
            block(m, STONE, 1.0f, G + 0.30f * up * down - 0.1f, z, 0.62f, 0.17f, 0.55f, -s * PI / 2, 0.75f * up * down, 3 + s, down);
            block(m, COBBLE, 1.9f, G + 0.20f * up * down - 0.1f, z * 1.12f, 0.42f, 0.14f, 0.40f, -s * PI / 2 + 0.5f, 0.9f * up * down, 9 + s, down);
            crack(m, 1.3f, G, z * 0.85f, 1.3f * up, s * 2, 0.9f * down, 0.9f * (1 - smooth((t - 4) / 6)));
            dust(m, 1.1f, G + 0.25f, z * 1.15f, 0.55f + 0.05f * t, 0.8f * down, 4 + s, t, G);
        }
        for (int i = 0, n = m.some(stones, 6); i < n; i++) {
            float f = clamp((t - 0.2f * (i % 4)) / 3.2f); if (f >= 1) continue;
            int s = i % 2 == 0 ? 1 : -1; float x0 = 0.6f + 1.8f * rnd(i, 1), z0 = s * (1.3f + 0.9f * rnd(i, 2)), e = f * f;
            float x = mix(x0, tx, e), y = mix(G, ty, ease(f)), z = mix(z0, tz, e);
            rock(m, bit(i), x, y, z, 0.42f * (0.6f + 0.6f * rnd(i, 3)), t * 0.7f + i, i, t * 0.4f, WHITE);
            thread(m, mix(x0, tx, e * 0.6f), mix(G, ty, ease(f * 0.6f)), mix(z0, tz, e * 0.6f), x, y, z, 0.035f, 0.9f * (1 - f));
        }
    }

    /** Rock Bolt: stones leap together into one great boulder which is thrown, punching rings of grit from the air, in a shallow arc. */
    private static void bolt(MagicMesh m, float t, float dur, float len) {
        float go = Math.max(0, t - 1.6f), x = Math.min(len - 0.4f, 3.3f + 1.45f * go), y = Math.max(G + 0.95f, -0.35f - 0.012f * go * go), size = 1.75f * (0.35f + 0.65f * ease(t / 2.2f)) * (1 - smooth((t - dur + 1.5f) / 1.5f));
        rip(m, t, dur, x, y, 0, 14);
        float left = 1 - smooth((t - dur * 0.6f) / (dur * 0.4f));
        punch(m, 2.8f, -0.35f, t - 1.2f, 2.5f, 0, t);                                            // the throw
        for (int k = 1; k <= 2; k++) { float at = 2.8f + k * 4.2f; if (at < len - 1) punch(m, at, -0.35f - 0.012f * sq((at - 2.8f) / 1.45f), t - 1.6f - (at - 2.8f) / 1.45f, 2.7f, k * 3, t); }
        for (int arm = 0; arm < 2; arm++) for (int i = 0, n = m.some(11, 6); i < n; i++) {          // two arms of grit that wind behind it
            float back = 0.9f + i * 0.62f, at = x - back; if (at < 2.2f) break;
            float a = arm * PI + at * 0.85f, q = 1.15f + 0.12f * i, k = 1 - (float) i / n, cy = y + sin(a) * q * 0.8f, cz = cos(a) * q;
            dust(m, at, cy, cz, 0.30f + 0.05f * i, 0.95f * k * left, i + arm * 17, t, G);
            if (i % 2 == 0) rock(m, bit(i + arm), at, Math.max(G + 0.1f, cy), cz * 1.15f, 0.52f * k * left, t * 0.6f + i, i, t * 0.4f, WHITE);
        }
        for (int i = -1; i <= 1; i += 2) thread(m, x - 4.0f, y + 0.3f, i * 1.2f, x - 0.3f, y + 0.4f, i * 1.0f, 0.07f, clamp(go / 2) * left);
        thread(m, x - 4.4f, y + 1.3f, 0, x - 0.4f, y + 1.05f, 0, 0.07f, clamp(go / 2) * left * 0.8f);
        rock(m, BOULDER, x, y, 0, size, 0.3f * go, 0.5f, -0.75f * go, WHITE);
    }

    private static float sq(float a) { return a * a; }

    /** Rock Manifestation: a slam, then grey teeth of crag punch out of the ground one after another, left and right of a splitting crack. */
    private static void crags(MagicMesh m, float t, float dur, float len) {
        final float G = 0, back = -1.2f;                                                         // the middle of this drawing is 1.2 ahead of the caster
        float out = 1 - smooth((t - dur + 9) / 9), wide = Math.abs(m.eye(0) - back) < 0.9f && Math.abs(m.eye(2)) < 0.8f ? 1 : 0;      // the caster looks through between the teeth
        for (int s = -1; s <= 1; s += 2) {                                                      // the slam at your own feet
            float up = ease(t / 2.5f) * out;
            rock(m, CRAG, back + 0.7f, G - 1.0f * (1 - up), s * 1.25f, 0.55f, s * 0.45f, s, -0.3f, WHITE);
            dust(m, back + 0.8f, G + 0.2f, s * 1.3f, 0.5f + 0.04f * t, 0.75f * (1 - clamp(t / 12)), 2 + s, t, G);
        }
        crack(m, back + 1.2f, G, 0, 1.6f * ease(t / 3), 0.6f, 0.9f * out, 0.8f * (1 - smooth((t - 10) / 10)));
        for (int k = 1; k <= 8; k++) {
            float x = back + len * k / 8, born = k * 2 - 3.2f, up = ease((t - born) / 2.6f), over = up + 0.22f * sin(PI * clamp((t - born) / 4.5f));
            if (t < born - 3) continue;
            float z = (k % 2 == 0 ? 0.85f : -0.85f) * (1 + wide * (1.9f - 0.13f * k)), tall = (1.0f + 0.19f * k) * (1 - 0.25f * wide), seam = clamp(1 - (t - born) / 7);
            crack(m, x, G, 0, 1.1f * clamp((t - born + 3) / 3), k * 1.9f, 0.9f * out, t > born - 2 ? 0.85f * seam : 0);
            if (up <= 0) continue;
            float sink = 1 - out;
            rock(m, CRAG, x, G - tall * 2.0f * (1 - over) - tall * 1.6f * sink, z, tall, z > 0 ? 0.48f : -0.48f, z > 0 ? 0.2f : -0.2f + PI, z > 0 ? -0.12f : 0.12f, WHITE);
            rock(m, CRAG, x - 0.45f, G - (1 - up) - sink, -z * (2.2f - 0.9f * wide), tall * 0.62f, z > 0 ? -0.75f : 0.75f, k, 0.2f, WHITE);
            float h = (t - born) / 11;
            if (h < 1) { dust(m, x, G + 0.3f, z + (z > 0 ? 0.8f : -0.8f), 0.55f + 0.6f * h, 0.85f * (1 - h), k, t, G); dust(m, x + 0.4f, G + 0.25f, -z * 2.2f, 0.45f + 0.5f * h, 0.7f * (1 - h), k + 9, t, G); }
            spray(m, x, G + tall * 0.8f, z, t - born - 0.5f, 5, 1.3f, 1.3f, 0.30f, G, 1 - smooth((t - born - 9) / 6), k * 7);
            if (t > born && t < born + 5) m.light(x, G + 0.25f, 0, 0.9f, AMBER, 0.8f * (1 - (t - born) / 5));
        }
    }

    /** Boulder Barrage: three boulders hang side by side for a blink and fly off in a wide fan. */
    private static void barrage(MagicMesh m, float t, float dur, float len) {
        float left = 1 - smooth((t - dur * 0.65f) / (dur * 0.35f));
        rip(m, t, dur, 2.6f, -0.3f, 0, 10);
        punch(m, 2.6f, -0.3f, t - 1.2f, 3.0f, 2, t);
        punch(m, 8.0f, -0.3f, t - 5, 3.2f, 5, t);
        for (int k = -1; k <= 1; k++) {
            float a = k * 0.297f, go = Math.max(0, t - 1.4f - (k == 0 ? 0.6f : 0)), r = Math.min(len - 0.4f, 2.6f + 1.35f * go), spread = 1.5f * (1 - clamp((r - 2.5f) / 7));
            float x = cos(a) * r, z = sin(a) * r + k * spread, y = Math.max(G + 0.7f, -0.3f + (k == 0 ? 1.05f : 0.1f) * clamp(go / 1.5f) * (1 - clamp((go - 3) / 7)) - 0.010f * go * go);
            float size = 1.6f * ease(t / 2) * (1 - smooth((t - dur + 1.5f) / 1.5f));
            for (int i = 1; i <= 5; i++) {
                float rr = r - i * 1.15f; if (rr < 2.2f) break;
                float zz = sin(a) * rr + k * spread * 0.6f;
                dust(m, cos(a) * rr, y - 0.15f, zz, 0.45f + 0.14f * i, 0.85f * (1 - i / 6.0f) * left, i + k * 9, t, G);
                if (i % 2 == 1) rock(m, bit(i + k + 3), cos(a) * rr, y - 0.3f - 0.05f * i * i, zz + 0.35f * k, 0.55f * left, t + i, i, t, WHITE);
            }
            thread(m, cos(a) * Math.max(2, r - 3.8f), y + 0.3f, sin(a) * Math.max(2, r - 3.8f) + k * spread * 0.5f, x - 0.2f * cos(a), y + 0.2f, z - 0.2f * sin(a), 0.085f, clamp(go / 2) * left);
            rock(m, BOULDER, x, y, z, size, 0.35f * go * (k == 0 ? 1 : -1), k * 1.3f, -0.8f * go, WHITE);
        }
    }

    /** Gravel Spray: a fistful of gravel bursts out of your hand in a wide fan of small stones and grit, and rattles down. */
    private static void gravel(MagicMesh m, float t, float dur, float len) {
        float left = 1 - smooth((t - dur * 0.6f) / (dur * 0.4f));
        for (int i = 0, n = m.some(120, 40); i < n; i++) {
            float a = (rnd(i, 1) - 0.5f) * 1.75f, e = (rnd(i, 2) - 0.30f) * 0.75f, born = rnd(i, 3) * 2.2f, age = t - born; if (age <= 0) continue;
            float far = len * (0.55f + 0.55f * rnd(i, 4)), d = 0.9f + (far - 0.9f) * ease(age / 9), x = cos(a) * d, z = sin(a) * d + 0.25f * (1 - clamp(d / 3)), y = -0.55f + sin(e) * d - 0.010f * age * age;
            if (y < G + 0.08f) y = G + 0.08f + Math.abs(sin(age * 0.8f + i)) * 0.18f * left;
            float w = (i % 7 == 0 ? 0.62f : 0.33f) * (0.7f + 0.7f * rnd(i, 5)) * clamp(d / 1.6f) * left;
            rock(m, bit(i), x, y, z, w, age * 0.9f + i, i * 2.1f, age * 0.6f, i % 4 == 0 ? 0xFFD8CCBC : WHITE);
            if (i % 5 == 0 && age < 8) m.streak(STREAK, false, x, y, z, -cos(a) * 0.9f, -sin(e) * 0.5f, -sin(a) * 0.9f, 0.05f, alpha(0xFFE8E4DC, 0.85f * (1 - age / 8)), alpha(0xFFE8E4DC, 0));
        }
        for (int i = 0, n = m.some(18, 9); i < n; i++) {                                        // the grit cloud
            float a = (i % 6 - 2.5f) * 0.31f, ring = i / 6, d = 1.4f + ease((t - ring) / 9) * (len * (0.45f + 0.22f * ring) - 1.0f);
            dust(m, cos(a) * d, -0.65f + 0.25f * sin(i), sin(a) * d, 0.24f + 0.14f * d, 0.62f * left * clamp(t / 2), i, t, G);
        }
        if (t < 5) { m.light(1.3f, -0.55f, 0.25f, 0.9f * (1 - t / 5), AMBER, 1 - t / 5); for (int i = 0; i < 9; i++) { float a = (i - 4) * 0.2f; thread(m, 1.2f, -0.55f, 0.2f, 1.2f + cos(a) * (1 + t * 0.6f), -0.55f + 0.12f * (i % 3 - 1), 0.2f + sin(a) * (1 + t * 0.6f), 0.03f, 1 - t / 5); } }
    }

    /** Flint Shards: flint strikes (a shower of orange sparks), and four long black flakes spin off in a fan with pale cuts behind them. */
    private static void flint(MagicMesh m, float t, float dur, float len) {
        float left = 1 - smooth((t - dur + 3) / 3);
        float h = t / 9;
        if (h < 1) {
            m.light(1.8f, -0.35f, 0, 1.5f * (1 - h), AMBER, 1 - h);
            for (int i = 0, n = m.some(30, 12); i < n; i++) {
                float a = i * 2.39996f, q = 0.7f + 3.2f * ease(h) * (0.4f + 0.8f * rnd(i, 3)), u = cos(a), v = sin(a);
                m.streak(STREAK, false, 1.8f + 0.3f * rnd(i, 2), -0.35f + v * q - 0.8f * h * h, u * q, 0.1f, v * 0.8f * (1 - h), u * 0.8f * (1 - h), 0.11f, alpha(0xFFE05A10, 0), alpha(0xFFFF9A20, 1 - h * h));
                if (i % 2 == 0) m.sprite(SPARK, true, 1.9f + 0.3f * rnd(i, 2), -0.35f + v * (q + 0.5f) - 0.8f * h * h, u * (q + 0.5f), 0.26f * (1 - h), a, alpha(PALE, 1 - h));
            }
        }
        for (int k = 0; k < 4; k++) {
            float off = (k - 1.5f) * 0.16f, go = Math.max(0, t - 1 - 0.3f * (k % 2)), r = Math.min(len - 0.3f, 2.6f + 1.8f * go);
            float near = 1 - clamp((r - 2.6f) / 9), x = cos(off) * r, z = sin(off) * r + (k - 1.5f) * 1.5f * near, y = -0.2f + (k == 0 || k == 3 ? 0.35f : 1.7f) * clamp(go / 1.5f) * (0.35f + 0.65f * near) + Math.abs(off) * 0.4f * r;
            float grow = (1.5f + 1.2f * clamp((r - 2.6f) / 6)) * ease(t / 1.6f) * left, spin = t * 1.5f + k * 1.6f;
            m.streak(STREAK, true, x - 0.6f, y, z, -Math.min(4.6f, r - 2.2f), 0, -sin(off) * 2.5f, 0.15f, alpha(0xFFE2EAF8, 0.95f * left), alpha(0xFF8894AA, 0));
            m.streak(SOFT, false, x - 0.3f, y, z, -Math.min(3.6f, r - 2), 0, 0, 0.36f, alpha(0xFF1C1D26, 0.7f * left), alpha(0xFF1C1D26, 0));
            for (int j = 0; j < 14; j++) { float a = spin - j * 0.2f; m.point(x + cos(a) * grow * 0.55f, y + sin(a) * grow * 0.16f, z + sin(a) * grow * 0.55f, 0.075f * (1 - j / 14f), alpha(0xFFDDE6F6, (1 - j / 14f) * left)); }
            m.ribbon(STREAK, false, 1, 0);
            knap(m, x, y, z, grow, spin);                                                                // they spin end over end, their faces to you
            for (int j = 1; j <= 4; j++) {                                                      // sparks left in the air behind each flake
                float rr = r - j * 1.5f - 0.3f * rnd(j, k); if (rr < 2.6f) break;
                float sy = y + (rnd(k, j + 9) - 0.5f) * 0.9f - 0.1f * j, sz = sin(off) * rr + (k - 1.5f) * 1.5f * near + (rnd(j, k + 3) - 0.5f) * 0.9f;
                m.sprite(SPARK, true, cos(off) * rr, sy, sz, 0.42f * (1 - j / 6f) * left, t + j, alpha(j % 2 == 0 ? PALE : AMBER, left));
            }
            if (go > 0 && go < 4) rock(m, BITD, x - 1.2f - go * 0.3f, y - 0.1f * go, z + 0.2f * (k - 1.5f), 0.22f * (1 - go / 4), t, k, t, WHITE);
        }
    }

    /** A flint head standing across the line of sight, {@code wide} blocks for 16 pixels, turned by {@code roll} in its own plane. */
    private static void knap(MagicMesh m, float x, float y, float z, float wide, float roll) {
        if (wide < 0.05f) return;
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, roll);
        KNAP.draw(m, x, y, z, wide / 16, -PI / 2, 0, -99, 99, 0.1f, WHITE);
    }

    /** A flake of flint with its point along the yaw, rolled about its own length. */
    private static void flake(MagicMesh m, float x, float y, float z, float wide, float yaw, float nose, float roll) {
        if (wide < 0.05f) return;
        PaintFigure.rest(); PaintFigure.bend(0, nose, 0, roll);
        FLAKE.draw(m, x, y, z, wide / 16, yaw, 0, -99, 99, 0.1f, WHITE);
    }

    /** Rockslide Skate: a sheet of rock tears loose and rushes along the ground with a curled lip, throwing a wake of broken plates to both sides. */
    private static void skate(MagicMesh m, float t, float dur, float len) {
        final float G = -1.02f; boolean me = OwnEye.arrived(m, len);                                                                  // its line is sent one block over the feet
        float go = smooth(t / 10) * 0.6f + 0.4f * clamp(t / 10), x = 0.6f + (len - 0.6f) * go, left = 1 - smooth((t - dur + 7) / 7), up = ease(t / 2);
        for (int i = 0, n = m.some(10, 6); i < n; i++) {                                         // the wake, two rows of tipped plates
            float at = 0.5f + i * (len - 0.5f) / n; if (at > x - 0.5f) continue;
            float age = clamp((x - at) / 2.5f), fall = 1 - smooth((t - 7 - i * 0.7f) / 8);
            for (int s = -1; s <= 1; s += 2) {
                float z = s * (1.0f + 0.65f * age + 0.2f * rnd(i, s + 3));
                block(m, i % 2 == 0 ? STONE : COBBLE, at, G - 0.1f + 0.34f * fall, z, 0.42f, 0.11f, 0.36f, -s * PI / 2 + 0.3f * rnd(i, 5), 0.85f * fall, i * 3 + s, fall);
                if (i % 2 == 0 && !me) dust(m, at, G + 0.35f, z * 1.25f, 0.45f + 0.5f * age, 0.8f * left * fall, i + s * 7, t, G);
            }
            if (i % 2 == 1) rock(m, LUMP, at, G + 0.2f * fall, 0.3f * (i % 4 - 2), 0.5f * fall, i, i * 2, i, WHITE);
            float hop = sin(PI * clamp((x - at) / 4.5f));                                        // rubble thrown up in two standing waves
            for (int s = -1; s <= 1; s += 2) if (hop > 0.05f) {
                rock(m, i % 3 == 0 ? BOULDER : LUMP, at - 0.2f, G + 0.3f + 1.45f * hop, s * (1.25f + 0.6f * age), (i % 3 == 0 ? 0.55f : 0.72f) * fall, t * 0.35f + i, i * s, t * 0.25f, WHITE);
                rock(m, bit(i), at + 0.3f, G + 0.2f + 0.9f * hop, s * (1.6f + 0.75f * age), 0.34f * fall, t * 0.5f, i, s + t * 0.3f, WHITE);
            }
        }
        float lift = G + 0.18f * up, fade = left;
        block(m, STONE, x, lift, 0, 1.15f * up, 0.16f, 1.05f * up * fade + 0.01f, 0, 0.09f, 41, fade);
        block(m, COBBLE, x - 1.0f, lift - 0.05f, 0, 0.6f * up, 0.11f, 0.7f * up, 0.2f, -0.06f, 43, fade);
        for (int i = -2; i <= 2; i++) {                                                          // the lip
            float a = i * 0.42f;
            rock(m, CRAG, x + 1.05f * cos(a), lift - 0.25f - 0.1f * Math.abs(i), sin(a) * 1.3f, 0.52f * up * fade, a * 0.5f, i, -0.95f, WHITE);
        }
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float f = frac(t * 0.13f + i / 6f); rock(m, bit(i), x - 0.2f - 1.8f * f, G + 0.3f + 1.5f * sin(PI * f), (i % 2 == 0 ? 1 : -1) * (0.9f + f), 0.24f * fade, t + i, i, t, WHITE); }
        for (int s = -1; s <= 1 && !me; s += 2) thread(m, Math.max(0.3f, x - 3.5f), G + 0.1f, s * 1.1f, x + 0.4f, G + 0.25f, s * 1.05f, 0.06f, up * fade * (1 - smooth((t - 9) / 5)));
        if (me) return;                                                                         // flat clouds are turned to the eye: moved ahead they would stand slanted
        dust(m, x + 0.9f, G + 0.35f, 0.9f, 0.6f, 0.6f * fade, 61, t, G); dust(m, x + 0.9f, G + 0.35f, -0.9f, 0.6f, 0.6f * fade, 62, t, G);
    }

    /** Rolling Boulder: a boulder taller than a man rolls away down the line, ploughing plates of ground aside, and breaks up at the end. */
    private static void roller(MagicMesh m, float t, float dur, float len) {
        float go = clamp((t - 1) / 12), x = 3.3f + (len - 3.3f) * (0.35f * go + 0.65f * go * go * (3 - 2 * go)), size = ease(t / 2.5f), broke = t - 14;
        float left = 1 - smooth((t - dur + 6) / 6);
        for (int i = 0, n = m.some(11, 6); i < n; i++) {
            float at = 2 + i * (len - 2) / n; if (at > x - 0.4f) continue;
            float age = clamp((x - at) / 3), fall = 1 - smooth((t - 10 - i * 0.6f) / 7);
            for (int s = -1; s <= 1; s += 2) block(m, (i + s) % 3 == 0 ? COBBLE : STONE, at, G - 0.1f + 0.32f * fall, s * (1.25f + 0.35f * age), 0.45f, 0.12f, 0.36f, -s * PI / 2, 0.9f * fall, i * 5 + s, fall);
            crack(m, at, G, 0, 1.1f, i * 2.2f, 0.85f * left, 0.6f * (1 - age));
            float kick = clamp((x - at) / 7), rise = sin(PI * kick);                                  // what it flings far out to both sides
            if (rise > 0.05f) for (int s = -1; s <= 1; s += 2) if ((i + s) % 2 == 0) {
                rock(m, i % 4 == 0 ? BOULDER : LUMP, at + 0.3f, G + 0.4f + 2.3f * rise, s * (1.5f + 3.0f * kick), (i % 4 == 0 ? 0.62f : 0.82f) * left, t * 0.3f + i, i, t * 0.2f * s, WHITE);
                dust(m, at, G + 0.3f + 1.6f * rise, s * (1.3f + 2.4f * kick), 0.7f, 0.65f * (1 - kick) * left, i + 40, t, G);
            }
            dust(m, at, G + 0.35f, (i % 2 == 0 ? 0.9f : -0.9f) * (1 + age), 0.55f + 0.55f * age, 0.75f * left * (1 - 0.5f * age), i, t, G);
        }
        if (broke < 0) {
            float r = 1.38f * size, y = G + r * 0.95f + 0.22f * Math.abs(sin(go * PI * 3)) * (1 - go * 0.5f);
            shadow(m, x, G, 0, 1.6f * size, 0.6f);
            rock(m, BOULDER, x, y, 0, 1.4f * r, 0, 0.35f, -(x - 3.3f) / Math.max(0.6f, r) - 0.5f, WHITE);
            for (int s = -1; s <= 1; s += 2) { thread(m, x - 3.2f, G + 0.5f, s * 1.35f, x - 0.2f, y, s * 1.2f, 0.07f, 0.8f * size * clamp(t / 4)); dust(m, x - 0.9f, G + 0.45f, s * 1.2f, 0.75f * size, 0.8f, 30 + s, t, G); }
            spray(m, x - 0.8f, G + 0.4f, 0, frac(t / 7) * 7, 12, 3.0f, 2.4f, 0.42f, G, size, 3);
            punch(m, 3.0f, -0.2f, t - 1, 2.0f, 4, t);
        } else {
            float y = G + 1.0f;
            for (int s = -1; s <= 1; s += 2) rock(m, HALF, x + 0.2f * broke, Math.max(G + 0.3f, y - 0.03f * broke * broke), s * (0.15f + 0.22f * ease(broke / 7) * 4), 1.45f * left, s * -0.2f * broke, s * -PI / 2, 0.1f * broke, WHITE);
            spray(m, x, y + 0.3f, 0, broke, 18, 3.0f, 2.6f, 0.40f, G, left, 9);
            surge(m, x, G, 0, 0.8f + 2.0f * ease(broke / 8), 0.8f, 0.8f * left, 5, t);
        }
    }

    // ------------------------------------------------------------------ zones
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case 1 -> crags(m, t, dur, r);
            case 2 -> rockfall(m, t, dur, r);
            case 3 -> quake(m, t, dur, r);
            case 4 -> orbit(m, t, dur, r);
            case 5 -> { if (dur < 35) roar(m, t, dur, r); else rising(m, t, dur, r); }
            case 10 -> fortress(m, t, dur, r);
            case 13 -> avalanche(m, t, dur, r);
            case 14 -> peakFall(m, t, dur, r);
            case 15 -> ultimate(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    /** Rock Field: stones keep dropping out of the air over the whole round, each with its shadow before it and a burst of grit after. */
    private static void rockfall(MagicMesh m, float t, float dur, float r) {
        float out = 1 - smooth((t - dur + 10) / 10), in = ease(t / 6);
        for (int i = 0, n = m.some(18, 10); i < n; i++) {                                       // the broken edge
            float a = (i + 0.3f * rnd(i, 3)) * TAU / n, q = r * (0.96f + 0.08f * rnd(i, 4));
            block(m, i % 2 == 0 ? COBBLE : DEEP, cos(a) * q, 0.05f * in - 0.05f, sin(a) * q, 0.34f * in * out, 0.16f * in * out, 0.26f * in * out, a + PI / 2 + rnd(i, 5), 0.3f, i, out);
            if (i % 3 == 0) crack(m, cos(a) * r * 0.62f, 0, sin(a) * r * 0.62f, r * 0.3f * in, a, 0.8f * out, 0.5f * out * (0.5f + 0.5f * sin(t * 0.45f + i)));
        }
        float beat = frac(t / 14);
        if (t < dur - 8) surge(m, 0, 0, 0, r * (0.25f + 0.75f * ease(beat * 1.4f)), 0.55f, 0.5f * (1 - beat), 3, t);
        for (int i = 0, n = m.some(19, 10); i < n; i++) {
            float period = 22, start = i * period / n - 5; int k = (int) Math.floor((t - start) / period); if (t < start) continue;
            float born = start + k * period, age = t - born; if (born > dur - 20) continue;
            float a = rnd(i + 31 * k, 1) * TAU, q = r * 0.88f * (float) Math.sqrt(rnd(i + 31 * k, 2)), x = cos(a) * q, z = sin(a) * q;
            boolean big = i % 3 == 0; float w = big ? 1.65f : 1.5f + 0.45f * rnd(i + k, 6), land = 7, y;
            if (age < land) {
                float f = age / land; y = mix(8.5f, w * 0.4f, f * f);
                shadow(m, x, 0, z, w * (0.4f + 0.7f * f), 0.65f * f);
                m.streak(SOFT, false, x, y + 0.3f, z, 0, 3.6f * f + 0.3f, 0, w * 0.42f, alpha(DUST, 0.7f), alpha(SHADE, 0));
                rock(m, big ? BOULDER : LUMP, x, y, z, big ? w * 0.8f : w, age * 0.4f + i, i, age * 0.3f, WHITE);
            } else {
                float h = (age - land) / 15, gone = 1 - smooth((h - 0.55f) / 0.45f);
                if (h >= 1) continue;
                rock(m, big ? BOULDER : LUMP, x, w * 0.28f - w * 0.9f * (1 - gone), z, big ? w * 0.8f : w, land * 0.4f + i, i, land * 0.3f, WHITE);
                crack(m, x, 0, z, w * 1.1f, i + k, 0.8f * gone, 0.6f * (1 - h * 2));
                if (h < 0.7f) for (int d = 0; d < 3; d++) { float b = d * TAU / 3 + i; dust(m, x + cos(b) * w * (0.5f + h), 0.25f, z + sin(b) * w * (0.5f + h), 0.35f + 0.6f * h, 0.85f * (1 - h / 0.7f), i + d, t, 0); }
                spray(m, x, w * 0.5f, z, age - land, 4, 2.0f, 2.2f, 0.36f, 0, gone, i * 5 + k);
            }
        }
    }

    /** Rock Domain: a quake runs out from you; rings of ground heave up one after another and a jaw of tall crags stands at the rim before it all drops. */
    private static void quake(MagicMesh m, float t, float dur, float r) {
        float out = 1 - smooth((t - dur + 9) / 9), front = r * ease(t / 11);
        for (int i = 0, n = m.some(9, 6); i < n; i++) { float a = i * TAU / n + 0.3f; crack(m, cos(a) * front * 0.55f, 0, sin(a) * front * 0.55f, front * 0.46f, a + i, 0.9f * out, 0.38f * (1 - smooth((t - 9) / 14))); }
        for (int k = 0; k < 3; k++) {
            float q = r * (0.34f + 0.23f * k), born = 1.5f + k * 2.4f, up = ease((t - born) / 2.5f) * (1 - 0.65f * smooth((t - born - 5) / 6)) * out;
            heave(m, 0, 0, 0, q, k == 0 ? 8 : k == 1 ? 11 : 14, 0.72f + 0.32f * k, 0.9f, up, 5 * k + 2);
            float h = (t - born) / 12;
            if (h > 0 && h < 1 && k == 2) surge(m, 0, 0, 0, q + 1.4f * h, 0.8f + 0.4f * h, 0.6f * (1 - h), k, t);
        }
        for (int i = 0, n = m.some(14, 9); i < n; i++) {                                       // the jaw at the rim
            float a = i * TAU / n + 0.12f, up = ease((t - 8 - (i % 3) * 0.7f) / 3), over = up + 0.2f * sin(PI * clamp((t - 8) / 6)), tall = (i % 2 == 0 ? 1.55f : 1.1f);
            if (up <= 0) continue;
            rock(m, CRAG, cos(a) * r, -tall * 2.2f * (1 - over * out), sin(a) * r, tall, 0.30f, PI / 2 - a, 0, WHITE);
        }
        if (t < 16) m.wave(0, 0.15f, 0, 0, 1, 0, r * 1.05f, t / 16, alpha(PALE, 0.28f));
        spray(m, 0, 0.5f, 0, t - 1, 26, r * 0.9f, 3.2f, 0.42f, 0, out, 4);
        for (int i = 0, n = m.some(12, 6); i < n; i++) {                                       // stones shaken off the ground all round
            float a = i * 2.39996f, q = r * (0.3f + 0.62f * rnd(i, 8)), h = clamp((t - 3 - q * 0.8f) / 16);
            if (h <= 0 || h >= 1) continue;
            rock(m, bit(i), cos(a) * q, 3.0f * sin(PI * h) * (0.5f + rnd(i, 9)), sin(a) * q, 0.45f * out, t * 0.4f + i, i, t * 0.3f, WHITE);
        }
    }

    /** Rock Guard: boulders tear up from the ground to wheel round you, low enough to see over; when it ends they fly apart. {@code r} about 2. */
    private static void orbit(MagicMesh m, float t, float dur, float r) {
        float end = dur - 14, burst = Math.max(0, t - end), fade = 1 - smooth((burst - 8) / 6);
        float h = t / 18;
        if (h < 1) {                                                                            // the gathering
            heave(m, 0, 0, 0, r * 0.95f, 9, 0.7f, 1.0f, ease(t / 3) * (1 - smooth((t - 10) / 8)), 7);
            surge(m, 0, 0, 0, r * (0.6f + 0.7f * ease(h)), 0.45f, 0.7f * (1 - h), 2, t);
            for (int i = 0, n = m.some(22, 10); i < n; i++) {
                float f = clamp((t - i * 0.35f) / 9); if (f <= 0 || f >= 1) continue;
                float a = i * 2.39996f + f * 3, q = mix(r * 1.35f, 0.62f, f * f), y = mix(0, 0.35f + 0.9f * rnd(i, 2), ease(f));
                rock(m, bit(i), cos(a) * q, y, sin(a) * q, 0.34f * (1 - 0.4f * f), t * 0.5f + i, i, t * 0.3f, WHITE);
                if (i % 3 == 0) thread(m, cos(a - 0.5f) * q * 1.2f, y * 0.5f, sin(a - 0.5f) * q * 1.2f, cos(a) * q, y, sin(a) * q, 0.03f, 0.8f * (1 - f));
            }
        }
        for (int i = 0; i < 6; i++) {
            float born = 3 + i * 1.6f, in = ease((t - born) / 8); if (in <= 0) continue;
            float a = i * TAU / 6 + t * 0.085f, q = r * (0.9f + 0.06f * (i % 2)) + burst * 0.36f * (1 + 0.25f * rnd(i, 3)), y = mix(-0.2f, i % 2 == 0 ? 0.55f : 1.0f, in) + 0.09f * sin(t * 0.13f + i * 2) - 0.018f * burst * burst;
            float w = (i % 2 == 0 ? 0.70f : 0.52f) * in * fade;
            y = Math.max(0.15f, y);
            rock(m, i % 2 == 0 ? BOULDER : LUMP, cos(a) * q, y, sin(a) * q, i % 2 == 0 ? w * 0.75f : w, t * 0.05f + i, -a, t * 0.03f, WHITE);
            for (int k = 1; k <= 2; k++) { float b = a - 0.2f * k; rock(m, bit(i + k), cos(b) * q, y - 0.08f * k, sin(b) * q, 0.17f * in * fade * (1 - 0.3f * k), t * 0.3f, i + k, t * 0.2f, WHITE); }
            for (int k = 0; k <= 6; k++) { float b = a - 0.13f * k - 0.14f; m.point(cos(b) * q, y, sin(b) * q, 0.07f * (1 - k / 7f), alpha(AMBER, 0.85f * in * fade * (1 - k / 7f))); }
            m.ribbon(STREAK, true, 1, 0);
        }
        float ring = in01(t, 4, 12) * fade;
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n; crack(m, cos(a) * r * 0.75f, 0, sin(a) * r * 0.75f, r * 0.34f * ring, a, 0.7f, i % 3 == 0 ? 0.45f + 0.25f * sin(t * 0.2f + i) : 0); }
        if (burst > 0) { spray(m, 0, 0.8f, 0, burst, 24, r * 2.4f, 1.6f, 0.34f, 0, fade, 12); surge(m, 0, 0, 0, r * (1 + burst * 0.09f), 0.6f, 0.75f * (1 - burst / 14), 8, t); }
    }

    /** For somebody who looks at it from behind the caster's side: 0 for what hangs between their eye and the middle of the field, 1 for everything else. */
    private static float sight(MagicMesh m, float x, float y, float z) {
        float ex = m.eye(0), ey = m.eye(1), ez = m.eye(2); if (ex > -1.5f || Math.abs(ez) > -0.6f * ex) return 1;
        float dx = -ex, dy = 0.8f - ey, dz = -ez, far = (float) Math.sqrt(dx * dx + dy * dy + dz * dz), px = x - ex, py = y - ey, pz = z - ez, on = (px * dx + py * dy + pz * dz) / far;
        if (on < 0 || on > far - 0.8f) return 1;
        float off = (float) Math.sqrt(Math.max(0, px * px + py * py + pz * pz - on * on));
        return clamp((off - 0.9f) / 1.2f);
    }

    private static float in01(float t, float a, float b) { return smooth((t - a) / (b - a)); }

    /** Boulder Titan's coming (turned so you stand at -x, where no crag rises): the ground bulges and splits, boulders are dragged up and wheel in to where the giant stands, and a shock runs out. */
    private static void rising(MagicMesh m, float t, float dur, float r) {
        float out = 1 - smooth((t - dur + 10) / 10);
        for (int i = 0, n = m.some(7, 5); i < n; i++) { float a = i * TAU / n + 0.5f; crack(m, cos(a) * r * 0.45f, 0, sin(a) * r * 0.45f, r * 0.45f * ease(t / 5), a + i, 0.9f * out, 0.9f * (1 - smooth((t - 16) / 14))); }
        heave(m, 0, 0, 0, r * 0.5f, 10, 1.1f, 0.95f, ease(t / 4) * out, 3);
        for (int i = 0, n = m.some(14, 8); i < n; i++) {                                        // boulders dragged up into its body
            float f = clamp((t - i * 0.45f) / 9); if (f <= 0 || f >= 1) continue;
            float a = i * 2.39996f + f * 2.6f, q = mix(r * 0.95f, 0.3f, f * f), y = mix(0.1f, 0.6f + 2.6f * rnd(i, 2), ease(f)), w = (i % 3 == 0 ? 0.95f : 0.7f);
            rock(m, i % 3 == 0 ? BOULDER : LUMP, cos(a) * q, y, 1.2f + sin(a) * q, i % 3 == 0 ? w * 0.72f : w, t * 0.2f + i, i, t * 0.14f, WHITE);
            thread(m, cos(a - 0.6f) * q * 1.15f, y * 0.55f, 1.2f + sin(a - 0.6f) * q * 1.15f, cos(a) * q, y, 1.2f + sin(a) * q, 0.06f, 0.85f * sin(PI * f));
        }
        float h = (t - 17) / 14;
        if (h > 0 && h < 1) {
            m.wave(0, 0.2f, 0, 0, 1, 0, r * 1.2f, h, alpha(AMBER, 0.65f));
            surge(m, 0, 0, 0, 1 + r * ease(h), 1.0f, 0.9f * (1 - h), 4, t);
            spray(m, 0, 0.3f, 0, t - 17, 22, r * 1.1f, 2.2f, 0.5f, 0, 1 - h, 6);
        }
    }

    /** The Titan's roar: two hard walls of grit driven out from it, the ground cracking and pebbles leaping. */
    private static void roar(MagicMesh m, float t, float dur, float r) {
        float h = t / dur, out = 1 - smooth((h - 0.6f) / 0.4f);
        for (int i = 0, n = m.some(8, 5); i < n; i++) { float a = i * TAU / n; crack(m, cos(a) * r * 0.5f, 0, sin(a) * r * 0.5f, r * 0.45f * ease(t / 5), a * 2, 0.85f * out, 0.8f * (1 - h)); }
        for (int k = 0; k < 2; k++) {
            float u = (t - k * 6) / 18; if (u <= 0 || u >= 1) continue;
            m.wave(0, 0.3f + k, 0, 0, 1, 0, r * 1.1f, u, k == 0 ? PALE : AMBER);
            surge(m, 0, 0, 0, 1 + (r - 1) * ease(u), 0.8f + 0.4f * u, 0.9f * (1 - u), 5 + k, t);
        }
        for (int i = 0, n = m.some(30, 16); i < n; i++) {
            float a = i * 2.39996f, q = 1.2f + (r - 1.2f) * ease(clamp(t / 18)) * (0.4f + 0.6f * rnd(i, 1)), y = 2.2f * sin(PI * clamp((t - rnd(i, 2) * 5) / 18)) * (0.3f + rnd(i, 3));
            rock(m, i % 6 == 0 ? LUMP : bit(i), cos(a) * q, 0.12f + y, sin(a) * q, (i % 6 == 0 ? 0.6f : 0.36f) * out, t * 0.3f + i, i, t * 0.2f, WHITE);
        }
    }

    /** Rock Fortress: a rampart of heaped boulders shoves up out of the ground, bristling with stone spikes on the far side. You stand at -x. */
    private static void fortress(MagicMesh m, float t, float dur, float r) {
        float fall = smooth((t - dur + 16) / 16);
        float up = ease(t / 5), shake = t < 7 ? 0.05f * sin(t * 4) : 0;
        float ex = m.eye(0) + 2.5f, ez = m.eye(2), see = clamp(((float) Math.sqrt(ex * ex + ez * ez) - 1) / 1.5f);      // 0 = whoever raised it still stands behind it: nothing of the drawing in the middle of the view
        crack(m, 0.3f, 0, 0, 2.8f * up, 1.2f, 0.85f * (1 - fall), 0.8f * (1 - smooth((t - 8) / 14)));
        for (int i = 0; i < 4; i++) {                                                           // the body of the wall, a block a column
            float z = i - 1.5f, high = i == 1 || i == 2 ? mix(0.4f, 1.62f, see) : 1.45f;
            float rise = ease((t - Math.abs(z) * 0.9f) / 5) * (1 - fall);
            block(m, i % 2 == 0 ? COBBLE : STONE, 0 + shake, -high + 2 * high * rise - 0.02f, z, 0.52f, high, 0.52f, 0, 0, 20 + i, 1);
        }
        for (int i = 0, n = 19; i < n; i++) {                                                   // the boulders that make its face
            float z = (i % 5 - 2) * 0.92f + 0.3f * (rnd(i, 1) - 0.5f) + (i / 5 % 2) * 0.4f - 0.2f, hi = 0.3f + (i / 5) * 0.88f + 0.25f * rnd(i, 2);
            float rise = ease((t - rnd(i, 3) * 3 - i / 5) / 5), drop = fall * (0.6f + rnd(i, 4));
            float x = (rnd(i, 5) > 0.4f ? 0.42f : -0.30f) + 0.15f * rnd(i, 6) + fall * 1.2f * (rnd(i, 7) - 0.3f);
            float y = Math.max(0.15f, mix(-0.7f, hi, rise) - 3.6f * drop * drop);
            if (i >= 15) { y = Math.max(0.1f, mix(-0.7f, 2.8f + 0.3f * rnd(i, 2), rise) - 3.8f * drop * drop); x = 0.05f; z = (i - 17) * 0.95f; }
            float w = (0.95f + 0.35f * rnd(i, 8)) * (1 - smooth((t - dur + 5) / 5)) * (Math.abs(z) < 1.3f && y > 0.6f ? see : 1);
            if (rise > 0) rock(m, i % 4 == 0 ? BOULDER : LUMP, x, y, z, i % 4 == 0 ? w * 0.68f : w, rnd(i, 9) - 0.5f + drop * 3, rnd(i, 10) * 3, rnd(i, 11) - 0.5f, WHITE);
        }
        float out = ease((t - 4) / 4) * (1 - fall);
        if (out > 0) for (int i = 0, n = 15; i < n; i++) {                                      // the spikes: forward, and a few over the top
            boolean top = i >= 11;
            float z = top ? (i - 12.5f) * 1.05f : (i % 4 - 1.5f) * 1.05f + (i / 4) * 0.3f - 0.3f, y = top ? 3.0f : 0.45f + (i / 4) * 0.95f + 0.2f * rnd(i, 12), x = top ? 0.1f : 0.5f;
            float w = (0.9f + 0.45f * rnd(i, 13)) * out * (Math.abs(z) < 1.3f && y > 0.6f ? see : 1);
            rock(m, SPIKE, x + (top ? 0 : 0.35f * out), y, z, w, (rnd(i, 14) - 0.5f) * 0.6f + (top ? 0 : 0), 0, top ? (rnd(i, 15) - 0.5f) * 0.7f : -PI / 2 + (rnd(i, 15) - 0.4f) * 0.55f, WHITE);
            if (t > 6 && t < 14 && i % 3 == 0) m.sprite(SPARK, true, x + 1.6f * w, y, z, 0.22f * (1 - (t - 6) / 8), t, PALE);
        }
        for (int s = -1; s <= 1; s += 2) {
            rock(m, CRAG, 0, -2.4f * (1 - up) - 2.4f * fall, s * 2.35f, 1.35f, s * 0.22f, s * 1.2f, 0, WHITE);
            rock(m, CRAG, 0.7f, -1.4f * (1 - up) - 1.6f * fall, s * 1.9f, 0.7f, s * 0.6f, s, -0.5f, WHITE);
        }
        float h = t / 14;
        if (h < 1) for (int i = 0, n = m.some(10, 6); i < n; i++) dust(m, (i % 2 == 0 || see < 1 ? 0.9f : -0.8f), 0.3f + 0.4f * h, (i / 2 - 2) * 1.1f, 0.55f + 0.5f * h, 0.85f * (1 - h), i, t, 0);
        spray(m, 0.4f, 0.4f, 0, t - 1, 14, 2.6f, 2.0f, 0.3f, 0, 1 - smooth((t - 18) / 10), 5);
        if (fall > 0.2f) surge(m, 0, 0, 0, 1.6f + fall, 0.6f, 0.8f * sin(PI * clamp((fall - 0.2f) / 0.8f)), 9, t);
    }

    /** Avalanche Crush: a river of rock and boulders pours down from one side in a great slope and grinds across the whole round, heaping up rubble. */
    private static void avalanche(MagicMesh m, float t, float dur, float r) {
        float out = 1 - smooth((t - dur + 9) / 9), in = ease(t / 5);
        float pile = smooth(t / (dur * 0.6f)) * out;
        for (int i = 0, n = m.some(16, 9); i < n; i++) {                                        // what it leaves
            float a = i * 2.39996f, q = r * 0.85f * (float) Math.sqrt((i + 0.5f) / n), a2 = clamp(pile * 2.2f - (float) i / n);
            block(m, i % 3 == 0 ? COBBLE : i % 3 == 1 ? GRAVEL : STONE, cos(a) * q, 0.12f * a2 - 0.06f, sin(a) * q, 0.55f * a2, 0.22f * a2, 0.45f * a2, a * 3, 0.25f * sin(i), i, out);
        }
        for (int i = 0, n = m.some(34, 18); i < n; i++) {
            float life = 20, born = i * 0.62f - 7, age = t - born; if (age < 0) continue;
            int k = (int) (age / life); float u = age / life - k; if (born + k * life > dur - 22) continue;
            float x = (rnd(i + 17 * k, 1) - 0.5f) * r * 1.5f, z = r * (1.15f - 2.05f * u) + (rnd(i, 2) - 0.5f) * 1.4f;
            float slope = Math.max(0, z - r * 0.05f) * 0.92f, bounce = Math.abs(sin(u * 17 + i)) * (0.3f + 1.0f * rnd(i + k, 3)) * clamp(u * 3) * (1 - u * 0.5f);
            float w = (i % 5 == 0 ? 2.0f : i % 2 == 0 ? 1.15f : 0.8f) * (1 - smooth((u - 0.82f) / 0.18f)) * in;
            float y = slope + bounce + w * 0.32f;
            w *= sight(m, x, y, z);
            rock(m, i % 5 == 0 ? BOULDER : i % 2 == 0 ? LUMP : bit(i), x, y, z, i % 5 == 0 ? w * 0.75f : w, -age * 0.45f - i, i * 1.7f, age * 0.2f, WHITE);
            if (i % 5 == 0) thread(m, x, y + 0.9f, z + 2.4f, x, y + 0.25f, z + 0.5f, 0.07f, 0.7f * out * (1 - u));
        }
        for (int i = 0, n = m.some(22, 12); i < n; i++) {                                       // the cloud that rides it
            float u = frac(t / 22 + i / 22f), x = (rnd(i, 6) - 0.5f) * r * 1.7f, z = r * (1.1f - 2.1f * u), y = Math.max(0, z - r * 0.05f) * 0.92f + 0.4f + 0.7f * u;
            dust(m, x, y, z, (0.7f + 1.3f * u) * sight(m, x, y, z), 0.78f * out * in * clamp(u * 4) * (1 - 0.6f * u), i, t, 0);
        }
        if (t < dur - 6) surge(m, 0, 0, 0, r * (0.9f + 0.1f * sin(t * 0.3f)), 0.6f, 0.45f * out * in, 3, t);
        for (int i = 0, n = m.some(6, 4); i < n; i++) { float a = i * TAU / n + 0.4f; crack(m, cos(a) * r * 0.55f, 0, sin(a) * r * 0.55f, r * 0.42f * in, a * 2, 0.75f * out, 0.55f * out * (0.6f + 0.4f * sin(t * 0.63f + i))); }
    }

    /** Mountain Fall: a whole crag drops out of the sky on the spot, buries its root, throws the ground up in a ring and breaks apart. */
    private static void peakFall(MagicMesh m, float t, float dur, float r) {
        float hit = 6, age = t - hit, out = 1 - smooth((t - dur + 10) / 10);
        boolean me = Math.abs(m.eye(0)) < 1 && Math.abs(m.eye(2)) < 1;      // the caster stands where it falls: keep their sight
        float s = r / 8;
        if (age < 0) {
            float f = t / hit, y = mix(17, 4.2f, f * f) * s;
            shadow(m, 0, 0, 0, r * (0.25f + 0.55f * f), 0.75f * f);
            if (!me) rock(m, PEAK, 0, y, 0, 2.3f * s * (0.75f + 0.25f * ease(f * 2)), 0.06f, 0.6f, -0.08f, WHITE);
            for (int i = 0; i < 8; i++) { float a = i * TAU / 8; m.streak(SOFT, false, cos(a) * 3.2f * s, y + 1, sin(a) * 3.2f * s, cos(a) * 0.4f, 7 * s, sin(a) * 0.4f, 0.55f * s, alpha(DUST, 0.75f), alpha(SHADE, 0)); thread(m, cos(a + 0.4f) * 3.6f * s, y + 8 * s, sin(a + 0.4f) * 3.6f * s, cos(a + 0.4f) * 3.2f * s, y, sin(a + 0.4f) * 3.2f * s, 0.08f * s, 0.8f); }
            for (int i = 0; i < 10; i++) { float a = i * 2.4f; rock(m, i % 2 == 0 ? LUMP : BIT, cos(a) * 3.8f * s, y + 2 * s + 3 * s * rnd(i, 3), sin(a) * 3.8f * s, 1.1f * s, t + i, i, t, WHITE); }
            m.ring(0, r * 0.97f, alpha(AMBER, 0)); m.ring(0, r, alpha(AMBER, f)); m.ring(0, r * 1.02f, alpha(AMBER, 0)); m.turned(FLAME, true, 0, 0.06f, 0, 0, 1, 0, 24, 8, 1, t * 0.1f, 0, 0, EVEN);
            return;
        }
        crater(m, 0, 0, 0, r * 0.68f * ease(age / 3), out, 2);
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n + 0.2f; crack(m, cos(a) * r * 0.62f, 0, sin(a) * r * 0.62f, r * 0.45f * ease(age / 4), a + i, 0.95f * out, 0.95f * (1 - smooth((age - 10) / 25))); }
        float sink = smooth((t - 30) / (dur - 30));
        float y = 4.2f * s - 1.0f * s * ease(age / 2) - 6.8f * s * sink;
        if (!me) rock(m, PEAK, (age < 6 ? 0.12f * sin(age * 5) : 0), y, 0, 2.3f * s * (1 - smooth((t - dur + 7) / 7)), 0.06f + 0.05f * sink, 0.6f, -0.08f - 0.12f * sink, WHITE);
        float up = ease(age / 4) * out;
        heave(m, 0, 0, 0, r * 0.62f, 12, 1.7f * s, 1.0f, up, 4);
        heave(m, 0, 0, 0, r * 0.92f, 16, 1.45f * s, 0.75f, ease((age - 2) / 4) * out, 11);
        for (int i = 0, n = m.some(10, 6); i < n; i++) {                                        // boulders that split from it
            float a = i * TAU / n + 0.5f, v = 0.65f + 0.45f * rnd(i, 4), a2 = Math.min(age, 13 + 4 * v), q = (2.2f + a2 * 0.34f * v) * s, h = (2.0f + a2 * 0.75f * v - 0.052f * a2 * a2) * s;
            rock(m, i % 3 == 0 ? BOULDER : LUMP, cos(a) * q, Math.max(0.35f, h), sin(a) * q, (i % 3 == 0 ? 1.25f : 1.5f) * s * out, a2 * 0.3f + i, i, a2 * 0.2f, WHITE);
        }
        float h = age / 20;
        if (h < 1) {
            m.wave(0, 0.2f, 0, 0, 1, 0, r * 1.2f, h * 1.1f > 1 ? 1 : h * 1.1f, AMBER);
            if (age < 9) m.wave(0, 1.2f, 0, 0, 1, 0, r * 0.85f, age / 9, PALE);
            surge(m, 0, 0, 0, r * (0.3f + 0.75f * ease(h)), 1.5f * s * (1 + h), 0.9f * (1 - h), 6, t);
            if (!me) surge(m, 0, 1.0f, 0, r * (0.2f + 0.35f * ease(h)), 1.3f * s * (1 + h), 0.75f * (1 - h), 16, t);
        }
        spray(m, 0, 1.0f, 0, age, 36, r * 1.15f, 4.2f, 0.55f * s, 0, out, 8);
        if (age < 6) m.light(0, 1, 0, 5 * s * (1 - age / 6), AMBER, 1 - age / 6);
    }

    // ------------------------------------------------------------------ bursts
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case 0 -> split(m, t, dur, p);
            case 5 -> {                                          // 24 ticks: the stomp; 26: the giant falls apart; the cast's own 22 and 28 are the zone's job
                if (dur >= 23 && dur < 25) stomp(m, t, dur, p * 0.9f);
                else if (dur >= 25 && dur < 27) collapse(m, t, dur);
                else pop(m, t, dur);
            }
            case 6 -> shatter(m, t, dur, p);
            case 8 -> splinter(m, t, dur, p);
            case 12 -> hide(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    /** The boulder's own first flash at the hand: only a little grit, so nothing bursts in the thrower's face. */
    private static void pop(MagicMesh m, float t, float dur) {
        float h = t / dur;
        for (int i = 0; i < 5; i++) { float a = i * TAU / 5; dust(m, cos(a) * 0.5f * h, -0.4f - 0.2f * h, sin(a) * (0.6f + h), 0.18f + 0.12f * h, 0.5f * (1 - h), i, t, AIR); }
    }

    /** Where the Rock Bolt lands: the boulder cracks in two and its halves fall apart over a crater, stones flung high. */
    private static void split(MagicMesh m, float t, float dur, float p) {
        if (dur < 24) { pop(m, t, dur); return; }
        p *= 1.2f;
        float out = 1 - smooth((t - dur * 0.65f) / (dur * 0.35f)), e = ease(t / 6), g = -1;
        crater(m, 0, g, 0, 2.3f * p * ease(t / 3), out, 5);
        for (int i = 0; i < 5; i++) { float a = i * TAU / 5 + 0.4f; crack(m, cos(a) * 1.7f * p, g, sin(a) * 1.7f * p, 1.5f * p * e, a + i, 0.95f * out, 0.9f * (1 - clamp(t / dur * 1.6f))); }
        heave(m, 0, g, 0, 2.3f * p, 9, 0.9f * p, 1.0f, ease(t / 3.5f) * out, 1);
        for (int s = -1; s <= 1; s += 2) {
            float z = s * (0.25f + 1.45f * e) * p, y = Math.max(g + 0.55f * p, -0.1f + 0.14f * t - 0.022f * t * t) - (1 - out) * 1.4f * p;
            rock(m, HALF, s * 0.2f * e, y, z, 1.6f * p, s * -0.85f * e, s * -PI / 2, 0.2f * s * e, WHITE);
        }
        if (t < 7) { float h = t / 7; m.light(0, 0.1f, 0, 2.4f * p * (1 - h), AMBER, 1 - h); for (int i = 0; i < 3; i++) m.streak(SOFT, true, (i - 1) * 0.15f, g, (i - 1) * 0.1f, (i - 1) * 0.5f, (2.6f + i % 2) * p * ease(h * 2), 0, 0.3f * p * (1 - h), alpha(AMBER, 1 - h), alpha(PALE, 0)); }
        if (t < 10) m.wave(0, g + 0.15f, 0, 0, 1, 0, 3.2f * p, t / 10, PALE);
        spray(m, 0, -0.2f, 0, t, 24, 3.2f * p, 4.4f * p, 0.52f * p, g, out, 2);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 1, q = (0.4f + t * 0.14f) * p, y = g + 0.4f + (t * 0.55f - 0.022f * t * t) * p * (0.7f + 0.5f * rnd(i, 6)); if (y > g) rock(m, i % 2 == 0 ? BOULDER : LUMP, cos(a) * q, y, sin(a) * q, (i % 2 == 0 ? 0.65f : 0.8f) * p * out, t * 0.25f + i, i, t * 0.18f, WHITE); }
        float h = t / dur;
        surge(m, 0, g, 0, (1.0f + 1.9f * ease(h * 2)) * p, 0.75f * p * (1 + h), 0.85f * out * (1 - h * 0.5f), 2, t);
        for (int i = 0, n = m.some(4, 2); i < n; i++) dust(m, (i - 1.5f) * 0.5f * p, g + (0.8f + 1.05f * i) * p * ease(h * 2.4f), (i % 2 - 0.5f) * 0.7f * p, (0.9f - 0.08f * i + 0.6f * h) * p, 0.8f * out * (1 - h), i + 3, t, g);
    }

    /** The Titan's stomp: a flat hard blow, the ground jumping in two rings under a rolling wall of dust. */
    private static void stomp(MagicMesh m, float t, float dur, float p) {
        float out = 1 - smooth((t - dur * 0.6f) / (dur * 0.4f)), g = -1, h = t / dur, w = p;
        crater(m, 0, g, 0, 1.3f * w * ease(t / 3), out * 0.9f, 8);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6; crack(m, cos(a) * 1.6f * w, g, sin(a) * 1.6f * w, 1.3f * w * ease(t / 4), a + 2 * i, 0.9f * out, 0.85f * (1 - h)); }
        heave(m, 0, g, 0, 1.4f * w, 8, 0.85f * w, 1.05f, ease(t / 3) * out, 9);
        heave(m, 0, g, 0, 2.3f * w, 13, 0.7f * w, 0.8f, ease((t - 3) / 3) * out, 13);
        surge(m, 0, g, 0, w * (0.6f + 2.0f * ease(h * 1.6f)), 0.95f * w, 0.85f * out * (1 - h * 0.6f), 7, t);
        if (t < 9) m.wave(0, g + 0.2f, 0, 0, 1, 0, 2.7f * w, t / 9, AMBER);
        spray(m, 0, g + 0.3f, 0, t, 18, 2.6f * w, 3.2f * w, 0.42f * w, g, out, 11);
        for (int i = 0; i < 5; i++) { float a = i * TAU / 5, y = g + (t * 0.42f - 0.02f * t * t) * w * (0.7f + 0.5f * rnd(i, 2)); if (y > g) rock(m, BOULDER, cos(a) * 1.9f * w, y, sin(a) * 1.9f * w, 0.55f * w * out, t * 0.2f + i, i, t * 0.15f, WHITE); }
    }

    /** The giant falls apart: its blocks drop from head height, spread into a heap and a ring of dust rolls out. */
    private static void collapse(MagicMesh m, float t, float dur) {
        float out = 1 - smooth((t - dur * 0.7f) / (dur * 0.3f)), g = -1, h = t / dur;
        for (int i = 0, n = m.some(26, 14); i < n; i++) {
            float a = i * 2.39996f, q = 0.25f + (0.3f + 2.0f * rnd(i, 1)) * ease(t / 14), high = g + 0.3f + 2.9f * (i + 0.5f) / n, s = (0.18f + 0.2f * rnd(i, 3)) * out;
            float y = Math.max(g + s, high - 0.035f * t * t * (0.6f + 0.6f * rnd(i, 4)));
            if (i % 5 == 0) rock(m, BOULDER, cos(a) * q, y + s, sin(a) * q, s * 3, t * 0.12f + i, i, 0, WHITE);
            else block(m, i % 3 == 0 ? COBBLE : i % 3 == 1 ? ANDESITE : STONE, cos(a) * q, y, sin(a) * q, s, s, s, a, y > g + s ? t * 0.25f + i : 0, i, 1);
        }
        crack(m, 0, g, 0, 2.2f * ease(t / 8), 1.1f, 0.85f * out, 0.7f * (1 - h));
        surge(m, 0, g, 0, 0.8f + 2.4f * ease(clamp((t - 5) / 16)), 0.9f, 0.85f * (1 - h) * clamp(t / 5), 23, t);
    }

    /** Where a barrage boulder lands: it goes to pieces, a spout of cobblestone blocks leaping straight up and raining back. */
    private static void shatter(MagicMesh m, float t, float dur, float p) {
        if (dur < 24) { pop(m, t, dur); return; }
        float out = 1 - smooth((t - dur * 0.72f) / (dur * 0.28f)), g = -1, h = t / dur, w = 1.9f * p;
        crack(m, 0, g, 0, 2.1f * w * ease(t / 3), 0.7f, 0.95f * out, 0.9f * (1 - h));
        for (int i = 0, n = m.some(17, 9); i < n; i++) {                                        // the spout
            float a = i * 2.39996f, q = (0.45f + 1.9f * rnd(i, 1)) * w * ease(t / 11), up = (2.0f + 3.0f * rnd(i, 2)) * w, age = t / (dur * 0.88f), y = g + 0.3f + up * 4 * age * (1 - age) * 0.85f;
            float s = (0.32f + 0.22f * rnd(i, 3)) * w * out;
            block(m, i % 3 == 0 ? STONE : COBBLE, cos(a) * q, Math.max(g + s, y), sin(a) * q, s, s, s, a + t * 0.2f, age < 1 ? t * 0.3f + i : 0, i, 1);
        }
        for (int i = 0; i < 3; i++) dust(m, 0, g + (0.6f + 1.35f * i) * w * ease(h * 3), 0, (0.8f - 0.13f * i + 0.45f * h) * w, 0.85f * out * (1 - h), i + 21, t, g);
        surge(m, 0, g, 0, (0.9f + 1.5f * ease(h * 2)) * w, 0.7f * w, 0.9f * (1 - h), 14, t);
        if (t < 5) m.light(0, -0.3f, 0, 1.5f * w * (1 - t / 5), PALE, 0.8f * (1 - t / 5));
        if (t < 12) m.wave(0, g + 0.2f, 0, 0, 1, 0, 2.8f * w, t / 12, PALE);
        spray(m, 0, -0.3f, 0, t, 10, 2.4f * w, 1.2f * w, 0.26f * w, g, out, 17);
    }

    /** Where a Flint Shard strikes: a spark crack and a star of black splinters standing out all round, then falling. */
    private static void splinter(MagicMesh m, float t, float dur, float p) {
        float out = 1 - smooth((t - dur * 0.6f) / (dur * 0.4f)), w = Math.max(1.6f, p * 3.2f), e = ease(t / 3.5f), fall = Math.max(0, t - dur * 0.45f);
        for (int i = 0; i < 13; i++) {
            float a = i * 2.39996f + 0.3f, el = i % 3 == 0 ? 1.1f : i % 3 == 1 ? 0.4f : -0.15f, q = (0.45f + 0.85f * e + 0.045f * t * rnd(i, 4)) * w * (i % 2 == 0 ? 1 : 0.75f);
            float x = cos(a) * cos(el) * q, z = sin(a) * cos(el) * q, y = Math.max(-0.9f, sin(el) * q - 0.012f * fall * fall);
            flake(m, x, y, z, (i % 2 == 0 ? 1.0f : 0.72f) * w * out, PI / 2 - a, -el, i);
            if (t < 12) m.streak(STREAK, false, x * 0.15f, y * 0.15f, z * 0.15f, x * 1.2f, y * 1.2f, z * 1.2f, 0.12f * w, alpha(AMBER, 0), alpha(i % 2 == 0 ? PALE : AMBER, 1 - t / 12));
        }
        float stab = ease(t / 3) * (1 - smooth((t - dur * 0.55f) / (dur * 0.45f)));                // three great blades driven up through the target
        for (int s = -1; s <= 1; s++) knap(m, s * 0.15f, -1 + (s == 0 ? 3.0f : 2.0f) * ease(t / 3) - 0.012f * fall * fall, s * 1.45f, (s == 0 ? 3.4f : 2.7f) * stab, -s * 0.6f);
        if (t < 9) m.wave(0, 0, 0, 1, 0, 0, 1.9f * w, t / 9, PALE);
        if (t < 7) { m.light(0, 0, 0, 1.4f * w * (1 - t / 7), AMBER, 1 - t / 7); for (int i = 0; i < 12; i++) { float a = i * 2.39996f, q = (0.5f + 1.3f * ease(t / 7)) * w; m.streak(SPARK, true, cos(a) * q, sin(a * 1.7f) * q * 0.6f, sin(a) * q, cos(a) * 0.3f, 0, sin(a) * 0.3f, 0.05f, alpha(AMBER, 0.3f), alpha(PALE, 1 - t / 7)); } }
        dust(m, 0, -0.2f, 0, (0.45f + 0.5f * t / dur) * w, 0.6f * out * (1 - t / dur), 9, t, -1);
    }

    /** Rock Hide: plates of stone fly in from all round and lock on to the body, legs first; they stay, and crumble off when it ends. */
    private static void hide(MagicMesh m, float t, float dur, float p) {
        float end = dur - 14, off = Math.max(0, t - end), fade = 1 - smooth((off - 8) / 6), g = -1;
        for (int i = 0; i < 17; i++) {
            float y, q, a, w;
            if (i < 4) { y = -0.72f; q = 0.27f; a = i * PI / 2 + 0.78f; w = 0.62f; }               // shins
            else if (i < 9) { y = -0.36f; q = 0.33f; a = (i - 4) * TAU / 5; w = 0.68f; }           // hips
            else if (i < 15) { y = 0.02f; q = 0.37f; a = (i - 9) * TAU / 6 + 0.5f; w = 0.74f; }    // chest and back
            else { y = 0.30f; q = 0.55f; a = i == 15 ? PI / 2 : -PI / 2; w = 0.80f; }              // shoulders
            float born = i * 0.55f, f = clamp((t - born) / 7), e = f * f;
            if (f <= 0) continue;
            float d = mix(3.0f, q, e), turn = a + (1 - e) * 2.2f, yy = mix(g + 0.15f, y, ease(f)), fall = off > 0 ? Math.max(0, off - (16 - i) * 0.3f) : 0;
            yy = Math.max(g + 0.08f, yy - 0.025f * fall * fall); d += fall * 0.09f;
            float x = cos(turn) * d, z = sin(turn) * d;
            PaintFigure.rest(); PaintFigure.bend(0, fall * 0.3f, 0, (1 - e) * (i % 2 == 0 ? 4 : -4) + fall * 0.2f);
            PLATE.draw(m, x, yy, z, w * fade / 14, PI / 2 - turn, 0, -99, 99, 0.1f, WHITE);
            if (i >= 15 && f >= 1) {                                                                 // the great shoulders and the fists
                float z2 = z * 1.3f;
                rock(m, BOULDER, x, yy + 0.08f, z2, 0.66f * fade, i, 0.4f, fall * 0.3f, WHITE);
                rock(m, SPIKE, x - 0.08f, yy + 0.22f, z2 * 1.05f, 0.62f * fade, z > 0 ? 0.35f : -0.35f, 0, 0.3f, WHITE);
                rock(m, LUMP, x, yy - 0.42f, z2 * 1.02f, 0.50f * fade, i * 2, fall, 0, WHITE);
                rock(m, LUMP, x + 0.05f, yy - 0.78f, z2 * 1.08f, 0.66f * fade, i * 3, 1, fall, WHITE);
            }
            if (t > born + 7 && t < born + 12) { float k = (t - born - 7) / 5; m.light(x * 1.2f, yy, z * 1.2f, 0.42f * (1 - k), AMBER, 0.9f * (1 - k)); dust(m, x * 1.5f, yy, z * 1.5f, 0.18f + 0.25f * k, 0.65f * (1 - k), i, t, g); }
            if (f < 1) thread(m, cos(turn + 0.5f) * d * 1.25f, yy - 0.2f, sin(turn + 0.5f) * d * 1.25f, x, yy, z, 0.035f, 0.9f * sin(PI * f));
        }
        float start = ease(t / 4) * (1 - smooth((t - 18) / 10));
        heave(m, 0, g, 0, 1.6f, 9, 0.6f, 1.0f, start, 3);
        if (t > 12 && t < 26) { float h = (t - 12) / 14; m.wave(0, g + 0.15f, 0, 0, 1, 0, 2.6f, h, AMBER); surge(m, 0, g, 0, 0.8f + 1.4f * ease(h), 0.45f, 0.7f * (1 - h), 5, t); }
        float hold = in01(t, 6, 16) * fade;
        crack(m, 0, g, 0, 1.3f * hold, 0.4f, 0.8f, 0.45f + 0.2f * sin(t * 0.15f));
        for (int i = 0; i < 4; i++) { float u = frac(t / 34 + i / 4f), a = i * PI / 2 + t * 0.05f; rock(m, bit(i), cos(a) * 0.85f, g + 0.1f + 1.1f * u, sin(a) * 0.85f, 0.15f * hold * sin(PI * u), t * 0.2f, i, t * 0.1f, WHITE); }
        if (off > 0) spray(m, 0, -0.1f, 0, off, 14, 2.0f, 1.2f, 0.26f, g, fade, 19);
    }
    // ------------------------------------------------------------------ Ultimate: Mountain Fall
    /** The ground cracks, boulders tear free and spiral up (0..190) into a mountain hanging over the field; it falls and strikes at 200. */
    private static void ultimate(MagicMesh m, float t, float dur, float r) {
        float fall = 200 - 6, s = r / 8;
        boolean me = Math.abs(m.eye(0)) < 1 && Math.abs(m.eye(2)) < 1;
        if (t >= fall) { peakFall(m, t - fall, dur - fall, r * 1.35f); return; }
        float g = smooth(t / 30), built = smooth((t - 50) / (fall - 60)), top = 17 * s;
        shadow(m, 0, 0, 0, r * (0.25f + 0.35f * built), 0.6f * built);
        for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + 0.2f; crack(m, cos(a) * r * 0.55f, 0, sin(a) * r * 0.55f, r * 0.42f * ease((t - i * 4) / 30), a + i, 0.9f * g, 0.8f * smooth((t - 60) / 80)); }
        for (int i = 0, n = m.some(26, 16); i < n; i++) {
            float born = i * 5.5f, q = clamp((t - born) / 60); if (q <= 0 || q >= 1) continue;
            float a = i * 2.39996f + q * 2.2f, d = r * (0.35f + 0.55f * rnd(i, 2)) * (1 - 0.85f * ease(q)), y = top * q * q + 0.2f;
            if (!me || d > 5) rock(m, i % 3 == 0 ? BOULDER : i % 3 == 1 ? LUMP : CRAG, cos(a) * d, y, sin(a) * d, (1.1f + rnd(i, 3)) * s, t * 0.07f + i, i, t * 0.05f, WHITE);
            if (q < 0.2f) dust(m, cos(a) * d, 0.3f, sin(a) * d, 1.4f * s, 0.8f * (1 - q * 5), i, t, 0);
        }
        if (built > 0.02f) rock(m, PEAK, 0, top + 0.3f * sin(t * 0.08f), 0, 2.3f * s * built, 0.06f, 0.6f + 0.2f * (1 - built), -0.08f, WHITE);
        for (int i = 0; i < 10; i++) { float a = i * TAU / 10 + t * 0.03f, q = 3.4f * s; if (built > 0.1f) rock(m, bit(i), cos(a) * q, top + sin(t * 0.1f + i) * s, sin(a) * q, 1.0f * s * built, t * 0.1f + i, i, t * 0.08f, WHITE); }
    }
}
