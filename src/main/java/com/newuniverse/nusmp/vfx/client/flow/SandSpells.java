package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSoft.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Sand Magic: golden streams of grains, blocks of sand and sandstone, dunes, a coffin, a tomb and whirlwinds. */
final class SandSpells extends MagicArt {
    private static final String[] PAGES = {"sand_spear", "sandstorm", "quicksand_tomb", "sand_blast", "desert_coffin", "sand_bullets", "dust_veil", "dune_step", "sand_whip", "sand_wall", "sand_mirage",
        "scouring_sand", "sinking_dune", "sand_cyclone", "dune_collapse", "ultimate_sand"};
    private static final int KIT = picture("magic_kit_sand"), GRAIN = picture("magic_own_sand");
    private static final PaintFigure CUBE = new PaintFigure("sand_cube", KIT), BLOCK = new PaintFigure("sand_block", KIT), SIGIL = new PaintFigure("sand_sigil", KIT), SPEAR = new PaintFigure("sand_spear", KIT),
        DOUBLE = new PaintFigure("sand_double", KIT), CAP = new PaintFigure("sand_cap", KIT), COFFIN = new PaintFigure("sand_coffin", KIT), SLAB = new PaintFigure("sand_slab", KIT);
    private static final int DARK = 0xFF7D5626, SAND = 0xFFD2A052, GOLD = 0xFFF0C264, PALE = 0xFFFFE6A8, DUST = 0xFFF0D8A0, SHADE = 0xFFB08850, WHITE = 0xFFFFFFFF;

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ parts
    /** A block of sand, {@code s} blocks wide, turned and rolled; {@code left} below 1 crumbles it pixel by pixel. */
    private static void cube(MagicMesh m, PaintFigure f, float x, float y, float z, float s, float yaw, float roll, float left) {
        cube(m, f, x, y, z, s, yaw, roll, left, WHITE);
    }

    private static void cube(MagicMesh m, PaintFigure f, float x, float y, float z, float s, float yaw, float roll, float left, int tint) {
        if (s < 0.03f || left < 0.03f) return;
        PaintFigure.rest(); PaintFigure.bend(0, roll, 0, roll * 0.7f);
        f.draw(m, x, y, z, s / 16, yaw, 0, -99, 99, 0.1f, alpha(tint, left));
    }

    /** A ribbon of grains through the first n points of X, Y, Z with half widths W; it thins to nothing at the tail (point 0). */
    private static void stream(MagicMesh m, int n, int tail, int head, float thick, float scroll) {
        if (thick < 0.03f) return;
        float len = 0;
        for (int i = 1; i < n; i++) len += len(X[i] - X[i - 1], Y[i] - Y[i - 1], Z[i] - Z[i - 1]);
        for (int i = 0; i < n; i++) { float f = i / (n - 1f); m.point(X[i], Y[i], Z[i], W[i], alpha(blend(tail, head, f), thick * Math.min(1, 0.35f + f * 1.4f))); }
        m.ribbon(GRAIN, false, Math.max(0.5f, len * 0.22f), scroll);
    }

    /** A flat band of grains round a point, lying level. */
    private static void hoop(MagicMesh m, float x, float y, float z, float r, float wide, int colour, float thick, float spin) {
        if (r < 0.05f || thick < 0.03f) return;
        m.ring(0, Math.max(0.02f, r - wide), alpha(colour, thick * 0.85f)); m.ring(0.02f, r, alpha(PALE, thick)); m.ring(0, r + wide, alpha(colour, thick * 0.7f));
        m.turned(GRAIN, false, x, y, z, 0, 1, 0, 22, Math.max(2, Math.round(r * 2.2f)), 0.5f, 0, spin, 0, EVEN);
    }

    /** The same standing across the flight, round the line along x. */
    private static void shock(MagicMesh m, float x, float y, float z, float r, float wide, float thick, float spin) {
        if (r < 0.05f || thick < 0.03f) return;
        m.ring(0, Math.max(0.02f, r - wide), alpha(SAND, thick)); m.ring(0.15f * r, r, alpha(PALE, thick)); m.ring(0, r + wide, alpha(GOLD, thick * 0.6f));
        m.turned(GRAIN, false, x, y, z, 1, 0.1f, 0.38f, 22, Math.max(3, Math.round(r * 3)), 0.6f, 0, spin, 0, EVEN);
    }

    private static void dust(MagicMesh m, float x, float y, float z, float r, float thick, int seed, float t, float ground) {
        floor = ground; puff(m, x, y, z, r, SHADE, DUST, thick, seed, t); floor = AIR;
    }

    /** What a blow of sand leaves: blocks thrown round, a burst of grain jets, a ring and dust. {@code h} 0..1 its life, {@code s} 1 = about four blocks across. */
    private static void crash(MagicMesh m, float x, float y, float z, float h, float t, float s, float ground, int seed) {
        if (h <= 0 || h >= 1) return;
        float g = ease(h * 2.2f), left = 1 - smooth((h - 0.5f) / 0.5f);
        for (int i = 0, n = m.some(9, 6); i < n; i++) {                                                    // jets of grain, up and out
            float a = i * TAU / n + seed, up = 0.15f + 1.0f * rnd(i + seed, 2), far = s * (1.6f + 0.9f * rnd(i + seed, 3));
            for (int k = 0; k < 6; k++) { float f = 0.2f + 0.8f * g * k / 5f; X[k] = x - 0.5f * s * f * (rnd(i, 4)); Y[k] = Math.max(ground, y + far * up * f - 1.6f * s * h * h * f); Z[k] = z + cos(a) * far * f * 0.9f; X[k] += sin(a) * far * f * 0.9f; W[k] = s * 0.26f * (0.3f + 0.7f * k / 5f) * left; }
            stream(m, 6, SAND, PALE, left, h * 2);
        }
        for (int i = 0, n = m.some(14, 7); i < n; i++) {                                                   // blocks
            float a = i * 2.4f + seed, v = 0.5f + rnd(i + seed, 5), q = s * (0.3f + 1.7f * v * ease(h * 1.5f)), hi = y + s * (2.6f * rnd(i + seed, 6) * h - 3.0f * h * h) + 0.2f * s;
            cube(m, i % 4 == 0 ? BLOCK : CUBE, x + sin(a) * q * 0.75f, Math.max(ground + 0.12f, hi), z + cos(a) * q, s * (0.18f + 0.26f * rnd(i, 7)), i + h * 4, i * 1.3f + h * 7 * v, left);
        }
        shock(m, x - 0.1f, y, z, s * (0.4f + 1.9f * g), s * 0.34f * (1 - h), 1 - h, t * 0.1f);
        for (int i = 0, n = m.some(8, 4); i < n; i++) { float a = i * TAU / n + 0.4f, q = s * (0.35f + 1.0f * g); dust(m, x, y + sin(a) * q * 0.7f, z + cos(a) * q, s * (0.55f + 0.5f * g), 0.8f * left, i + seed, t, ground); }
    }

    /** A faceted thorn of packed sand, dark in its shaded faces so it stands out from the dust. */
    private static void thorn(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, float turn, float left) {
        if (half > 0.01f && left > 0.03f) FlowSolids.point3(m, x, y, z, dx, dy, dz, half, half * 0.55f, 0.28f, 0.8f, 4, turn, 0xFF4A2A08, 0xFFEDB452, left);
    }

    /** Where the spear strikes, spikes of packed sand stab up out of the ground, the middle one above a man's head. */
    private static void spikes(MagicMesh m, float x, float ground, float z, float h, float s) {
        float g = ease(h * 6) * (1 - smooth((h - 0.6f) / 0.4f));
        if (h <= 0 || g < 0.03f) return;
        for (int i = 0; i < 8; i++) { float a = i * TAU / 7 + 0.4f, q = i == 7 ? 0 : (0.7f + 0.5f * rnd(i, 3)) * s, high = (i == 7 ? 3.8f : 1.5f + 1.5f * rnd(i, 4)) * s * g, lean = i == 7 ? 0 : 0.45f;
            thorn(m, x + cos(a) * q, ground, z + sin(a) * q, cos(a) * lean * high, high, sin(a) * lean * high, (i == 7 ? 0.5f : 0.34f) * s, a, 1); }
    }

    /** A knot of a surface laid with the block texture of sand (the big face at the top left of the sheet), one block a cell; the colour shades it. */
    private static void sandNode(MagicMesh m, float x, float y, float z, int i, int j, int tint) { m.node(x, y, z, (8 - Math.abs(i % 16 - 8)) / 32f + 0.0001f, (8 - Math.abs(j % 16 - 8)) / 32f + 0.0001f, tint); }

    private static int lit(float nx, float ny, float nz) { return shade(0xFF8C6E48, WHITE, nx, ny, nz); }

    // ------------------------------------------------------------------ casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 0 -> spear(m, t, dur, len, p);
            case 3 -> blast(m, t, dur, len, p);
            case 5 -> bullets(m, t, dur, len, p);
            case 7 -> step(m, t, dur, len);
            case 8 -> whip(m, t, dur, len, p);
            case 11 -> scour(m, t, dur, len, p);
            default -> { return false; }
        }
        return true;
    }

    /** Sand Spear: grains wind into a long spear of packed sand with a sandstone head; it spins off in a double coil of sand and bursts apart. */
    private static void spear(MagicMesh m, float t, float dur, float len, float p) {
        float arrive = 0.55f * dur, go = clamp((t - 1.5f) / (arrive - 1.5f)), h = clamp((t - arrive) / (dur - arrive)), x = mix(2.6f, len, go * (0.5f + 0.5f * go)), form = ease(t / 3f), s = 1.15f * p;
        if (h < 0.3f) {
            float size = s / 14 * (0.4f + 0.6f * form), gone = 1 - h / 0.3f, mid = Math.max(1.6f + 31 * size, x - 36 * size), tip = mid + 36 * size;     // it never reaches back into the caster
            PaintFigure.rest(); PaintFigure.bend(0, 0, 0, t * 0.55f);
            SPEAR.draw(m, mid, 0, 0, size, PI / 2, 0, -99, 99, 0.1f, alpha(0xFFE8B468, form * gone));
            for (int i = 0; i < 4; i++) { float a = i * PI / 2 + PI / 4 + t * 0.55f, ca = cos(a) * form, sa = sin(a) * form;                        // four barbs that reach out past the body
                thorn(m, tip - 2.0f * s, ca * 0.3f, sa * 0.3f, -2.4f * s, ca * 1.5f * s, sa * 1.5f * s, 0.36f * s * form, a, gone);
                thorn(m, Math.max(2.4f, tip - 4.4f * s), ca * 0.2f, sa * 0.2f, -1.6f * s, ca * 0.9f * s, sa * 0.9f * s, 0.22f * s * form, a, gone); }
        }
        float back = Math.max(0, x - 16f), thin = 1 - smooth(h * 1.4f);
        for (int c = 0, n = 2; c < n; c++) {                                                                  // the coil round it and behind it
            for (int i = 0; i < 26; i++) { float f = i / 25f, u = mix(back, Math.max(back, x - 3.4f * s), f), a = u * 1.15f - t * 0.55f + c * PI, q = p * (1.9f - 0.7f * f * f); X[i] = u; Y[i] = cos(a) * q; Z[i] = sin(a) * q; W[i] = p * (0.04f + 0.16f * sin(PI * clamp(0.05f + 0.9f * f))) * thin; }
            stream(m, 26, DARK, GOLD, thin, -t * 0.12f);
        }
        for (int i = 0; i < 8; i++) { float f = i / 7f; X[i] = mix(back, Math.max(back, x - 3.8f * s), f); Y[i] = 0; Z[i] = 0; W[i] = p * (0.1f + 0.45f * f) * thin; }
        stream(m, 8, DARK, GOLD, thin, -t * 0.2f);
        for (int c = -1; c <= 1; c += 2) {                                                                    // two broad wings of sand flung back and out from the head
            for (int i = 0; i < 14; i++) { float f = i / 13f, u = x - 2.0f - (1 - f) * 6f, open = (float) Math.sqrt(1 - f); X[i] = Math.max(2.0f, u); Z[i] = c * p * (0.3f + 3.0f * open * ease(t / 8f)); Y[i] = p * (0.9f * open - 0.1f + 0.2f * sin(f * 9 - t * 0.8f)); W[i] = p * (0.06f + 0.55f * sin(PI * clamp(0.1f + f * 0.85f))) * thin; }
            stream(m, 14, SAND, PALE, thin, -t * 0.25f);
        }
        for (int k = 0; k < 4; k++) {                                                                          // the air rings behind it, one at the hand and three on the way
            float at = k == 0 ? 2.6f : len * (0.22f * k + 0.08f), born = k == 0 ? 0 : 1.5f + (arrive - 1.5f) * (0.22f * k), a = (t - born) / 9f;
            if (a > 0 && a < 1) shock(m, at, 0, 0, p * (0.6f + (2.0f + 0.35f * k) * ease(a)), p * (0.42f - 0.2f * a), 1 - smooth(a * 1.6f - 0.6f), t * 0.2f);
        }
        for (int i = 0, n = m.some(14, 6); i < n; i++) { float f = (i + 0.5f) / n, a = (t - arrive * f) / 9f; if (a <= 0 || a >= 1) continue; float an = i * 2.4f; cube(m, CUBE, mix(2.6f, len, f), sin(an) * (0.6f + a) * p - 1.2f * a * a, cos(an) * (0.7f + a) * p, 0.20f * p * (1 - a * 0.5f), i, i + a * 5, 1 - smooth(a * 2 - 1)); }
        crash(m, len, 0, 0, h, t, 1.3f * p, -1.5f, 3);
        spikes(m, len, -1.5f, 0, h, 1.3f * p);
    }

    /** Sand Blast: one scouring shot gun of sand, a cone of thrown blocks, straight jets and rings that grow as they go. */
    private static void blast(MagicMesh m, float t, float dur, float len, float p) {
        float go = ease(t / (0.45f * dur)), h = clamp(t / dur), left = 1 - smooth((h - 0.55f) / 0.45f), s = p / 1.5f;
        for (int i = 0, n = m.some(14, 8); i < n; i++) {                                                   // jets that fan out into the cone
            float a = i * TAU / n + 0.2f, q = (i % 2 == 0 ? 3.3f : 1.9f) * s;
            for (int k = 0; k < 8; k++) { float f = k / 7f * go, u = smooth(t / (dur * 0.9f)) * 0.25f, g = u + f * (1 - u); X[k] = 1.3f + (len - 1.3f) * g; Y[k] = sin(a) * q * g * 0.75f - 0.2f * (1 - g); Z[k] = cos(a) * q * g; W[k] = (0.05f + 0.5f * g) * s * left; }
            stream(m, 8, DARK, i % 3 == 0 ? GOLD : SAND, left, -t * 0.25f);
        }
        for (int k = 0; k < 3; k++) { float a = clamp((t - k * 2.2f) / (dur * 0.6f)), g = ease(a); if (a > 0 && a < 1) shock(m, 1.6f + (len - 1.6f) * g, 0, 0, s * (0.7f + 3.0f * g), s * (0.55f - 0.25f * a), 1 - smooth(a * 1.6f - 0.6f), t * (0.2f - 0.15f * k)); }
        float flash = 1 - smooth((t - 4) / 6f);
        if (flash > 0) for (int i = 0; i < 10; i++) { float a = i * TAU / 10 + 0.3f, long_ = (i % 2 == 0 ? 2.6f : 1.6f) * s * ease(t / 2.5f);          // the muzzle: a wheel of thorns round the caster
            thorn(m, 1.6f, sin(a) * 0.4f, cos(a) * 0.4f, 1.9f * s * (0.6f + 0.6f * rnd(i, 8)), sin(a) * long_ * 0.8f, cos(a) * long_, 0.34f * s * flash, a, 1); }
        for (int i = 0, n = m.some(24, 12); i < n; i++) {                                                  // the shot itself: heavy thorns of packed sand
            float a = i * 2.4f + 1, q = sqrt((i + 0.5f) / n), far = go * (0.55f + 0.5f * rnd(i, 5)) + 0.1f * h, x = 1.6f + (len - 1.6f) * far, y = sin(a) * q * 3.0f * s * far * 0.75f - 0.8f * h * h, z = cos(a) * q * 3.0f * s * far, ox = len - 1.6f, oy = sin(a) * q * 2.2f * s, oz = cos(a) * q * 3.0f * s, l = sqrt(ox * ox + oy * oy + oz * oz), long_ = (0.8f + 0.8f * rnd(i, 6)) * s / l;
            thorn(m, x - ox * long_, y - oy * long_, z - oz * long_, ox * long_, oy * long_, oz * long_, (0.13f + 0.12f * rnd(i, 7)) * s, i + t * 0.4f, left);
        }
        for (int i = 0, n = m.some(34, 16); i < n; i++) {                                                  // the thrown blocks
            float a = i * 2.4f, q = sqrt((i + 0.5f) / n), far = go * (0.62f + 0.45f * rnd(i, 1)) + 0.12f * h, x = 1.4f + (len - 1.4f) * far, y = sin(a) * q * 3.2f * s * far * 0.75f - 1.1f * h * h, z = cos(a) * q * 3.2f * s * far;
            cube(m, i % 5 == 0 ? BLOCK : CUBE, x, Math.max(-1.3f, y), z, (0.16f + 0.34f * rnd(i, 2)) * s * (0.4f + 0.6f * go), i + t * 0.3f, i * 1.7f + t * 0.45f, left);
        }
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float a = i * TAU / n, g = go * (0.75f + 0.25f * rnd(i, 4)); dust(m, 1.6f + (len - 1.6f) * g, sin(a) * 1.7f * s * g, cos(a) * 2.6f * s * g, (0.5f + 0.9f * h) * s, 0.75f * left, i, t, -1.5f); }
    }

    /** Sand Bullets: three packed pellets, each a knot of blocks with a twisting grain tail, thrown from a spray of sand round the hands. */
    private static void bullets(MagicMesh m, float t, float dur, float len, float p) {
        for (int k = -1; k <= 1; k++) {
            float speed = Math.max(1.8f, len / (dur * 0.7f)), u = 1.5f + speed * Math.max(0, t - 0.3f), x = Math.min(len, u), side = k * 0.14f, up = Math.abs(side) * 0.5f, a = clamp((u - len) / (speed * 4));
            float left = 1 - smooth(a * 1.3f), near = 1 - smooth((x - 1) / 18f), wide = k * 1.8f * p * near, high = (k == 0 ? 1.1f : -0.1f) * p * near;
            if (u < len) {
                float z = side * x + wide, y = up * x + high, s = 1.25f * p;
                cube(m, BLOCK, x, y, z, s * ease(t / 2f), t * 0.6f + k, t * 0.8f + k * 2, 1);
                for (int j = 0; j < 4; j++) { float b = t * 0.9f + j * PI / 2 + k; cube(m, CUBE, x - 0.2f * p, y + sin(b) * 0.55f * p, z + cos(b) * 0.55f * p, s * 0.55f, -b, b * 1.3f, 1); }
            }
            float back = Math.max(1.2f, x - 8f * p);
            if (x - back > 0.3f && left > 0) for (int c = 0; c < 2; c++) {
                for (int i = 0; i < 14; i++) { float f = i / 13f, v = mix(back, x, f), b = v * 1.4f - t * 0.8f + c * PI, q = 0.6f * p * (1 - 0.3f * f), n2 = 1 - smooth((v - 1) / 18f); X[i] = v; Y[i] = up * v + sin(b) * q + (k == 0 ? 1.1f : -0.1f) * p * n2; Z[i] = side * v + cos(b) * q + k * 1.8f * p * n2; W[i] = p * (0.12f + 0.55f * f) * left; }
                stream(m, 14, c == 0 ? SAND : GOLD, PALE, left, -t * 0.2f);
            }
        }
        float spray = 1 - smooth((t - 4) / 8f), g = ease(t / 6f);
        if (spray > 0) for (int i = 0, n = m.some(9, 6); i < n; i++) {                                          // the throw: sand flung out all round the hands
            float a = i * TAU / n + 0.4f, far = (1.4f + 0.9f * rnd(i, 3)) * p;
            for (int j = 0; j < 6; j++) { float f = j / 5f; X[j] = 1.6f + 1.8f * f * g; Y[j] = sin(a) * (0.5f + far * f) * g - 0.3f * f * f; Z[j] = cos(a) * (0.5f + far * f) * g; W[j] = 0.34f * p * sin(PI * clamp(0.12f + 0.85f * f)) * spray; }
            stream(m, 6, GOLD, PALE, spray, -t * 0.3f);
        }
        for (int k = -1; k <= 1; k++) shock(m, 2.0f, k == 0 ? 1.1f * p : -0.1f * p, k * 1.7f * p, p * (0.3f + 1.0f * ease(t / 7f)), p * 0.34f, 1 - t / 10f, t * 0.3f);
        for (int i = 0, n = m.some(14, 7); i < n; i++) { float a = i * 2.4f, v = ease(t / 9f); cube(m, CUBE, 1.8f + 2.5f * rnd(i, 1) * v, sin(a) * (0.4f + 1.6f * v * rnd(i, 2)) - 1.2f * v * v, cos(a) * (0.5f + 2.0f * v), 0.22f * p, i, i + t * 0.5f, 1 - smooth(t / 10f - 0.2f)); }
    }

    /** Dune Step: the ground swells into a wave of sand blocks under a curling crest that runs from where you stood to where you land. The ground is one block under the line. */
    private static void step(MagicMesh m, float t, float dur, float len) {
        float gy = -1, run = clamp(t / (dur * 0.5f)), w = len * (1 - (1 - run) * (1 - run)), end = 1 - smooth((t - dur * 0.65f) / (dur * 0.35f));
        for (int i = 0, n = 13; i < n; i++) {
            float x = len * i / (n - 1f), d = (w - x) / 1.7f, bump = d > -0.7f ? (float) Math.exp(-d * d) : 0, trail = clamp((w - x) / 1.2f) * end;
            for (int k = -1; k <= 1; k++) {
                float high = (bump * (1.5f - 0.6f * Math.abs(k)) + trail * (0.1f + 0.75f * Math.abs(sin(i * 1.15f + k * 0.8f - t * 0.25f)) * (1 - 0.4f * Math.abs(k)))) * end;
                if (high < 0.04f) continue;
                cube(m, (i + k) % 3 == 0 ? BLOCK : CUBE, x, gy + high - 0.42f, k * 0.82f + 0.1f * sin(i * 2.1f), 0.84f, bump * 0.25f * k, -bump * 0.35f, 1);
            }
        }
        float fall = smooth((t - dur * 0.45f) / (dur * 0.4f)), high = 2.9f * ease(t / 3f) * (1 - fall);
        if (high > 0.05f) {                                                                                  // the crest: a sheet of sand that curls over forward
            int n = 9;
            for (int j = 0; j <= 7; j++) for (int i = 0; i <= n; i++) {
                float f = j / 7f, c = i / (float) n * 2 - 1, edge = (1 - c * c * c * c * 0.6f) * (i % 2 == 0 ? 1.12f : 0.86f), a = f * 3.5f, q = high * 0.62f * edge, x = w + 0.1f - 1.0f * (1 - f) + sin(a) * q * 0.8f - c * c * 0.9f, y = gy + (1 - cos(a)) * q * 0.85f + f * 0.25f * high * edge;
                sandNode(m, x + (j == 7 ? 0.35f * rnd(i, 6) : 0), y + (j == 7 ? 0.3f * rnd(i, 7) - 0.2f : 0), c * 2.0f + 0.12f * sin(f * 9 + i), i, j, j == 7 ? alpha(WHITE, 0.55f) : blend(lit(-cos(a) * 0.8f, sin(a * 0.5f) - 0.2f, c * 0.5f), 0xFFFFE8B0, i % 2 * 0.4f));
            }
            m.net(KIT, false, n + 1);
            for (int c = -2; c <= 2; c++) { for (int j = 0; j < 8; j++) { float f = j / 7f, edge = 1 - c * c / 5.2f, a = f * 3.5f, q = high * 0.66f * edge; X[j] = w + 0.1f - (1 - f) + sin(a) * q * 0.85f - c * c * 0.22f; Y[j] = gy + (1 - cos(a)) * q * 0.9f + f * 0.25f * high * edge; Z[j] = c * 0.85f; W[j] = 0.2f * sin(PI * clamp(0.1f + f * 0.85f)); } stream(m, 8, PALE, PALE, 1 - fall, -t * 0.3f); }
        }
        for (int c = -1; c <= 1; c += 2) {                                                                  // two wings of spray from the crest
            for (int i = 0; i < 10; i++) { float f = i / 9f, x = w - 4.2f * (1 - f); X[i] = Math.max(0, x); Y[i] = gy + 0.25f + 1.0f * sin(PI * f) * end; Z[i] = c * (2.5f - 1.3f * f) + 0.2f * sin(f * 8 - t); W[i] = (0.1f + 0.5f * f) * end; }
            stream(m, 10, SAND, PALE, end, -t * 0.2f);
        }
        for (int i = 0, n = m.some(14, 7); i < n; i++) { float f = (i + 0.5f) / n, a = (w - len * f) / 5f + (t - dur * 0.5f) * 0.04f; if (a <= 0 || a >= 1) continue; float side = i % 2 * 2 - 1; dust(m, len * f, gy + 0.35f + a * 0.6f, side * (1.0f + 1.3f * a), 0.5f + 0.6f * a, 0.7f * (1 - a) * end, i, t, gy); }
        float h = (t - dur * 0.5f) / (dur * 0.5f);                                                          // it arrives
        if (h > 0 && h < 1) { hoop(m, len, gy + 0.08f, 0, 0.5f + 2.2f * ease(h), 0.45f * (1 - h), SAND, 1 - h, t * 0.1f);
            for (int i = 0, n = m.some(10, 5); i < n; i++) { float a = i * TAU / n, q = 0.6f + 1.8f * ease(h * 1.5f); cube(m, CUBE, len + cos(a) * q, Math.max(gy + 0.1f, gy + 0.3f + 2.4f * h - 3.2f * h * h), sin(a) * q, 0.24f, i, i + h * 8, 1 - smooth(h * 2 - 1)); } }
    }

    /** Sand Whip: a lash of packed sand flung up over the shoulder in a great S, cracking at the end of its reach and rolling a wave down itself. */
    private static void whip(MagicMesh m, float t, float dur, float len, float p) {
        float out = ease(t / 4.5f), lash = 1 - smooth((t - 5) / 12f), left = 1 - smooth((t - dur * 0.7f) / (dur * 0.3f)), fall = clamp((t - dur * 0.55f) / (dur * 0.45f)), s = p / 1.2f;
        float reach = len * (0.45f + 0.55f * out);
        int n = 34;
        for (int i = 0; i < n; i++) {
            float f = i / (n - 1f), wave = sin(f * 11f - t * 1.0f) * f * (1 - 0.6f * fall) * (1 - smooth((t - 10) / 10f));
            float x = 0.9f + (reach - 0.9f) * f, z = 0.6f * (1 - f) + (sin(f * TAU * 0.85f) * 3.4f * lash + wave * 0.5f) * s,
                y = -0.4f * (1 - f) + sin(PI * f) * 3.0f * lash * s + wave * 0.5f - 1.2f * fall * fall * sin(PI * f * 0.8f);
            X[i] = x; Y[i] = y; Z[i] = z; W[i] = (0.12f + 0.2f * sin(PI * clamp(f * 0.85f + 0.1f))) * s * left;
        }
        for (int i = 2; i < n; i++) cube(m, i % 3 == 0 ? BLOCK : CUBE, X[i], Y[i], Z[i], (0.5f - 0.3f * i / n) * s, i * 0.5f, i * 0.8f + t * 0.3f, left);
        stream(m, n, SAND, PALE, left, -t * 0.3f);
        for (int i = 0; i < n; i++) { Y[i] += 0.3f * s * sin(i * 0.9f - t); Z[i] += 0.3f * s * cos(i * 0.9f - t); W[i] *= 0.7f; }
        stream(m, n, DARK, GOLD, left, -t * 0.4f);
        float h = (t - 3.5f) / 14f;                                                                              // the crack
        if (h > 0 && h < 1) {
            float g = ease(h * 2), k = 1 - smooth(h * 1.6f - 0.4f);
            for (int i = 0, c = m.some(10, 7); i < c; i++) { float a = i * TAU / c + 0.3f, far = (i % 2 == 0 ? 2.8f : 1.7f) * s; for (int j = 0; j < 4; j++) { float f = 0.2f + 0.8f * g * j / 3f; X[j] = len + 0.5f * far * f * rnd(i, 1); Y[j] = sin(a) * far * f; Z[j] = cos(a) * far * f; W[j] = 0.34f * s * k * (j == 3 ? 0.2f : 1); } stream(m, 4, GOLD, PALE, k, h); }
            shock(m, len, 0, 0, s * (0.6f + 2.2f * g), 0.5f * s * (1 - h), 1 - h, t * 0.2f);
            for (int i = 0, c = m.some(14, 7); i < c; i++) { float a = i * 2.4f, q = s * (0.4f + 2.1f * g); cube(m, i % 4 == 0 ? BLOCK : CUBE, len + rnd(i, 2), Math.max(-1.45f, sin(a) * q - 1.6f * h * h), cos(a) * q, 0.32f * s, i, i + h * 9, k); }
            for (int i = 0, c = m.some(5, 3); i < c; i++) dust(m, len, sin(i * 2.4f) * 0.9f * g, cos(i * 2.4f) * 1.1f * g, (0.6f + 0.7f * g) * s, 0.8f * (1 - h), i, t, -1.5f);
        }
        for (int i = 0, c = m.some(11, 5); i < c; i++) { float f = (i + 0.6f) / c, a = (t - 2 - 4 * f) / 12f; if (a > 0 && a < 1) cube(m, CUBE, len * f, Math.max(-1.45f, sin(PI * f) * 2.4f * s - 4f * a * a), sin(f * TAU * 0.85f) * 2.6f * s + 0.6f * sin(i * 2.3f) * a, 0.22f, i, i + a * 6, 1 - smooth(a * 2 - 1)); }
    }

    /** Scouring Sand: a sweeping gale of grit, curved blades of sand that swing across the whole cone and widen as they travel. */
    private static void scour(MagicMesh m, float t, float dur, float len, float p) {
        float s = p / 1.75f;
        for (int k = 0, blades = 5; k < blades; k++) {
            float a = (t - k * 1.7f) / (dur * 0.62f); if (a <= 0 || a >= 1) continue;
            float g = a * (1.6f - 0.6f * a), far = 1.4f + (len - 1.4f) * g, wide = 0.8f + 0.56f * far * s, sweep = (k % 2 == 0 ? 1 : -1), tilt = sweep * (0.42f + 0.06f * k), y = (k % 3 - 1) * 0.3f * g + 0.1f, left = 1 - smooth(a * 2.4f - 1.4f);
            int n = 12;
            for (int i = 0; i <= n; i++) {                                                                    // a slanted crescent: thick in the middle, horns trailing back
                float c = i / (float) n * 2 - 1, q = 1 - c * c, x = far - c * c * (0.5f + 0.24f * far), z = c * wide + sweep * (1 - g) * 1.8f, yy = y + c * wide * tilt + 0.08f * sin(c * 11 + k), thick = (0.08f + 0.6f * q) * s * (0.4f + 0.6f * g);
                sandNode(m, x, yy + thick, z - thick * tilt, i, 0, alpha(i % 2 == 0 ? WHITE : 0xFFC89A58, left)); sandNode(m, x + 0.15f, yy, z, i, 1, alpha(i % 3 == 0 ? 0xFFFFF8E0 : 0xFFE8C480, left)); sandNode(m, x - (0.3f + 0.9f * q) * s, yy - thick, z + thick * tilt, i, 2, alpha(0xFFB89060, left * 0.6f));
            }
            m.net(KIT, false, 3);
            for (int i = 0; i < 11; i++) { float c = i / 10f * 2 - 1, q = 1 - c * c; X[i] = far - c * c * (0.5f + 0.24f * far) + 0.2f; Y[i] = y + c * wide * tilt + (0.1f + 0.6f * q) * s * (0.4f + 0.6f * g); Z[i] = c * wide * 1.04f + sweep * (1 - g) * 1.8f; W[i] = 0.26f * s * (1 - c * c * 0.6f); }
            stream(m, 11, PALE, PALE, left, t * 0.3f + k);
            for (int i = 1; i < 10; i += 3) cube(m, i == 4 ? BLOCK : CUBE, X[i] + 0.35f, Y[i] + 0.3f * sin(t + i + k), Z[i], 0.3f * s * (0.5f + g), i + t * 0.4f, k + t * 0.6f, left);
            for (int i = 0; i < 11; i++) { float c = i / 10f * 2 - 1, q = 1 - c * c; X[i] -= 1.1f * s; Y[i] -= (0.2f + 0.8f * q) * s; W[i] = 0.62f * s * (1 - c * c * 0.7f); }
            stream(m, 11, GOLD, SAND, left * 0.85f, t * 0.3f + k);
        }
        float all = 1 - smooth((t - dur * 0.7f) / (dur * 0.3f)), go = ease(t / 8f);
        for (int i = 0, n = m.some(12, 6); i < n; i++) {                                                    // grit driven flat across
            float a = frac(t * 0.075f + rnd(i, 1)), c = rnd(i, 2) * 2 - 1;
            for (int j = 0; j < 7; j++) { float f = clamp(a - 0.3f + 0.3f * j / 6f), x = 1.2f + (len - 1.2f) * f; X[j] = x; Z[j] = c * (0.4f + x * 0.62f * s) + sin(f * 5 + i) * 0.4f; Y[j] = (rnd(i, 3) - 0.55f) * (0.3f + x * 0.32f); W[j] = 0.14f * s * (j / 6f) * all * go; }
            stream(m, 7, SAND, PALE, all * go, -t * 0.4f);
        }
        for (int i = 0, n = m.some(36, 14); i < n; i++) { float a = frac(t * 0.06f + rnd(i, 4)), x = 1.3f + (len - 1.3f) * a, c = rnd(i, 5) * 2 - 1; cube(m, CUBE, x, Math.max(-1.4f, (rnd(i, 6) - 0.55f) * (0.3f + x * 0.4f) - 0.3f * a), c * (0.3f + x * 0.66f * s) + sin(a * 6 + i) * 0.5f, (0.09f + 0.12f * rnd(i, 7)) * s, i, i + t * 0.6f, all * go * sin(PI * a)); }
        for (int i = 0, n = m.some(8, 4); i < n; i++) { float f = (i + 0.5f) / n, x = 1.8f + (len - 1.8f) * f * ease(t / 9f); dust(m, x, -0.7f, sin(i * 2.4f) * x * 0.55f * s, 0.55f + 0.14f * x, 0.6f * all * go, i, t, -1.5f); }
    }

    // ------------------------------------------------------------------ zones
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case 1 -> storm(m, t, dur, r);
            case 2 -> Pressed.tomb(m, t, dur, 0);
            case 4 -> coffin(m, t, dur, r);
            case 6 -> veil(m, t, dur, r);
            case 9 -> wall(m, t, dur);
            case 12 -> sink(m, t, dur, r);
            case 13 -> cyclone(m, t, dur, r);
            case 14 -> Pressed.mass(m, t, dur, r);
            case 15 -> Pressed.ultimate(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    /** Sandstorm: a broad wall of driven sand that circles the whole area, streaks and blocks racing round inside it under a brown cloud. */
    private static void storm(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 8f), end = 1 - smooth((t - dur + 12) / 12f), up = in * end; if (up <= 0) return;
        float R = r * (0.45f + 0.55f * in);
        for (int k = 0; k < 2; k++) {                                                                        // the body of it: two skins that turn past each other
            float q = R * (k == 0 ? 1.0f : 0.78f), high = (k == 0 ? 2.9f : 4.1f) * in;
            m.ring(0, q * 1.05f, alpha(DARK, up * 0.8f)); m.ring(high * 0.3f, q * 0.96f, alpha(SAND, up * 0.85f)); m.ring(high * 0.65f, q * 1.0f, alpha(GOLD, up * 0.65f)); m.ring(high, q * 1.14f, alpha(PALE, 0.05f));
            m.turned(GRAIN, false, 0, 0, 0, 0, 1, 0, 26, k == 0 ? 7 : 5, 0.75f, -t * 0.02f, t * (k == 0 ? 0.035f : 0.055f), 1.1f, EVEN);
        }
        for (int i = 0, n = m.some(18, 9); i < n; i++) {                                                     // long streaks
            float a0 = i * 2.4f + t * (0.16f + 0.08f * rnd(i, 1)), high = 0.25f + 3.8f * (i + 0.5f) / n, q = R * (0.86f + 0.24f * rnd(i, 2)), arc = 1.3f + rnd(i, 3);
            for (int j = 0; j < 10; j++) { float f = j / 9f, a = a0 + f * arc; X[j] = cos(a) * q; Z[j] = sin(a) * q; Y[j] = high * in + 0.35f * sin(a * 2 + i); W[j] = 0.34f * sin(PI * clamp(0.04f + f * 0.92f)) * up; }
            stream(m, 10, i % 3 == 0 ? GOLD : SAND, i % 3 == 0 ? PALE : GOLD, up, t * 0.05f);
        }
        for (int i = 0, n = m.some(34, 14); i < n; i++) {
            float a = i * 2.4f + t * (0.14f + 0.1f * rnd(i, 4)), q = R * (0.6f + 0.55f * rnd(i, 5)), high = 0.3f + 3.6f * rnd(i, 6) + 0.4f * sin(t * 0.15f + i);
            cube(m, i % 6 == 0 ? BLOCK : CUBE, cos(a) * q, high * in, sin(a) * q, (0.18f + 0.3f * rnd(i, 7) * rnd(i, 7)), a, i + t * 0.25f, up);
        }
        for (int i = 0, n = m.some(13, 7); i < n; i++) { float a = i * TAU / n + t * 0.06f; dust(m, cos(a) * R * 1.02f, 0.5f, sin(a) * R * 1.02f, 1.15f * up, 0.7f * up, i, t, 0); }
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float a = i * TAU / n - t * 0.09f; dust(m, cos(a) * R * 0.82f, (3.7f + 0.5f * rnd(i, 8)) * in, sin(a) * R * 0.82f, 1.1f * up, 0.6f * up, i + 20, t, AIR); }
        hoop(m, 0, 0.06f, 0, R, 0.7f, SAND, up, -t * 0.06f);
    }

    /** A patch of loose sand: a sunken dark middle, rings stepping up to a ragged rim, arms that wind into it. Laid with the sand block's texture. */
    private static void whirlpool(MagicMesh m, float t, float r, float thick, float rim) {
        if (thick <= 0.03f) return;
        int n = m.some(36, 20);
        for (int j = 0; j <= 8; j++) for (int i = 0; i <= n; i++) {
            float f = j / 8f, a = i % n * TAU / n, q = r * f * (j == 8 ? 1 + 0.12f * rnd(i % n, 3) : 1) * (0.45f + 0.55f * thick), arm = frac((a * 3 + f * 9 + t * 0.22f) / TAU);
            float y = 0.04f + (j == 8 ? 0 : rim * smooth((f - 0.45f) / 0.45f) + 0.16f * arm * f);
            int c = blend(0xFF2A1804, blend(0xFF8A6430, WHITE, smooth(arm * 2.2f) * (1 - smooth((arm - 0.7f) * 4))), smooth(f * 1.9f - 0.12f));
            sandNode(m, cos(a) * q, y, sin(a) * q, i, j, alpha(c, thick * 1.5f));
        }
        m.net(KIT, false, n + 1);
    }

    /** Desert Coffin: the sand swallows the ground, a great carved coffin rises out of it round everyone inside with its lid swung open, the lid slams shut, and the whole thing is dragged under. It faces back along +x, to the caster. */
    private static void coffin(MagicMesh m, float t, float dur, float r) {
        float s = r / 5f, sink = smooth((t - dur + 22) / 20f), end = 1 - smooth((t - dur + 6) / 6f), rise = ease(t / 6f), slam = (t - 15) / 15f;
        whirlpool(m, t, r * 1.1f, ease(t / 4f) * end, 0.3f);
        float unit = 0.8f * s / 16, tall = 128 * unit, y = 64 * unit - tall * 0.9f * (1 - rise) - (tall + 0.5f) * sink * sink + 0.1f;
        float shut = clamp((t - 8) / 6f), open = 2.0f * (1 - shut * shut) * ease(t / 4f) + (slam > 0 && slam < 0.4f ? 0.12f * sin(slam / 0.4f * PI) : 0), shake = slam > 0 && slam < 0.5f ? 0.1f * sin(t * 9) * (1 - slam * 2) : 0;
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, -PI / 2); PaintFigure.bend(1, -open, 0, 0);                  // stood on its foot, the lid on a hinge down one side
        if (end > 0) COFFIN.draw(m, shake + 22 * unit, y, 0, unit, PI, 0, 0.02f - y, 99, 0.15f, WHITE);
        if (t < 14) for (int i = 0, n = m.some(8, 5); i < n; i++) {                                                  // sand pouring off it as it comes up
            float f = (i + 0.5f) / n * 2 - 1, z = f * 2.9f * s, top = y + (58 - 26 * f * f) * unit;
            for (int j = 0; j < 6; j++) { X[j] = -1.6f * s - 0.15f * j / 5f; Z[j] = z * (1 + 0.05f * j); Y[j] = Math.max(0.1f, top * (1 - j / 5f)); W[j] = 0.3f * s * (0.4f + 0.6f * j / 5f); } stream(m, 6, PALE, SAND, rise * (1 - smooth((t - 10) / 4f)), -t * 0.25f);
        }
        if (slam > 0 && slam < 1) {
            float g = ease(slam * 1.6f);
            hoop(m, 0, 0.15f, 0, r * (0.55f + 0.65f * g), 0.8f * (1 - slam), SAND, 1 - slam, t * 0.05f);
            for (int i = 0, n = m.some(16, 9); i < n; i++) { float a = i * TAU / n; dust(m, cos(a) * (1.8f + 3f * g) * s, 0.6f + 0.8f * g, sin(a) * (3.0f + 2.4f * g) * s, (0.8f + 0.9f * g) * s, 0.85f * (1 - slam), i, t, 0); }
            for (int i = 0, n = m.some(28, 12); i < n; i++) { float a = i * 2.4f, v = 0.6f + rnd(i, 2), q = (2.4f + 3.6f * v * slam) * s, h = (1.0f + 4.0f * rnd(i, 3) + 7f * rnd(i, 3) * slam - 12f * slam * slam) * s; if (h > 0) cube(m, i % 4 == 0 ? BLOCK : CUBE, cos(a) * q * 0.7f, h, sin(a) * q, (0.25f + 0.35f * rnd(i, 4)) * s, i, i + slam * 8 * v, 1); }
            for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * PI / (n - 1f), k = 1 - smooth(slam * 1.5f - 0.2f); for (int j = 0; j < 6; j++) { float f = j / 5f, q = (2.6f + 2.8f * f * g) * s; X[j] = -1.4f * s; Z[j] = cos(a) * q; Y[j] = Math.max(0.1f, 3.0f * s + sin(a) * q * 0.9f * (1 + 0.2f * f) - 3f * slam * f * f); W[j] = 0.5f * s * k * (1 - 0.6f * f); } stream(m, 6, SAND, PALE, k, -t * 0.2f); }      // sand struck out from the seam
        }
        if (sink > 0) for (int i = 0, n = m.some(14, 7); i < n; i++) { float a = i * TAU / n; dust(m, cos(a) * 2.4f * s, 0.4f, sin(a) * 3.4f * s, (0.6f + 0.9f * sink) * s, 0.8f * sin(PI * clamp(sink)), i + 9, t, 0); }
    }

    /** Dust Veil: one pale ring of fine dust bursting from your feet to the rim, a thin curtain of it hanging for a moment. No blocks: it is powder. */
    private static void veil(MagicMesh m, float t, float dur, float r) {
        float g = ease(t / 9f), left = 1 - smooth((t - dur * 0.5f) / (dur * 0.5f)), q = 0.7f + (r - 0.7f) * g, high = 0.6f + 1.3f * ease(t / 14f);
        m.ring(0, q * 1.04f, alpha(SAND, left)); m.ring(high * 0.5f, q, alpha(DUST, left * 0.8f)); m.ring(high * 1.25f, q * 0.93f, alpha(PALE, left * 0.1f));
        m.turned(GRAIN, false, 0, 0, 0, 0, 1, 0, 26, Math.max(5, Math.round(q * 2.4f)), 0.6f, -t * 0.04f, t * 0.01f, 0.4f, EVEN);
        for (int i = 0, n = m.some(20, 10); i < n; i++) { float a = i * TAU / n + 0.1f, k = q * (0.94f + 0.1f * rnd(i, 1)); dust(m, cos(a) * k, 0.45f + 0.55f * g * rnd(i, 2), sin(a) * k, 0.45f + 0.6f * g, 0.9f * left, i, t, 0); }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float a = i * TAU / n + t * 0.02f, k = q * 0.62f; dust(m, cos(a) * k, 0.3f, sin(a) * k, 0.35f + 0.5f * g, 0.6f * left * (1 - g * 0.4f), i + 30, t, 0); }
        hoop(m, 0, 0.07f, 0, q * 1.08f, 0.3f, PALE, left, t * 0.05f);
        hoop(m, 0, 0.05f, 0, r * ease((t - 3) / 10f), 0.45f, SAND, left * 0.8f, -t * 0.05f);
        for (int i = 0, n = m.some(16, 8); i < n; i++) {                                                     // needles of powder thrown out
            float a = i * TAU / n + 0.25f, k = 1 - smooth(t / 14f - 0.3f);
            for (int j = 0; j < 4; j++) { float f = j / 3f, d = q * (0.55f + 0.55f * f); X[j] = cos(a) * d; Z[j] = sin(a) * d; Y[j] = 0.35f + 0.9f * rnd(i, 3) * f; W[j] = 0.16f * f + 0.01f; } stream(m, 4, GOLD, PALE, k, t * 0.1f);
        }
        for (int i = 0, n = m.some(40, 16); i < n; i++) { float a = i * 2.4f, k = q * (0.8f + 0.3f * rnd(i, 4)); cube(m, CUBE, cos(a) * k, 0.15f + 1.7f * rnd(i, 5) * g - 0.7f * smooth(t / dur * 2 - 0.8f), sin(a) * k, 0.08f + 0.06f * rnd(i, 6), i, i + t * 0.2f, left); }
    }

    /** Sand Wall: sand surges up both faces and sets into sandstone (4 wide, 3 high, across +x), a row of cut stones crowns it, and at the end it breaks into blocks. The thin panel sits inside the real blocks. */
    private static void wall(MagicMesh m, float t, float dur) {
        float crumble = clamp((t - dur + 30) / 30f), rise = ease(t / 9f);
        PaintFigure.rest();
        for (int c = 0; c < 4; c++) for (int h = 0; h < 3; h++) {
            float x = 0, y = h + 0.5f, z = c - 1.5f, k = c * 3 + h, come = ease((t - h * 2.2f - 0.5f * c) / 5f);
            if (crumble <= 0) {
                if (come > 0) SLAB.draw(m, x, mix(-0.6f, y, come), z, 1f / 16 * 0.995f, PI / 2, 0, -99, 99, 0.1f, WHITE);
                continue;
            }
            float a = clamp(crumble * 1.7f - (2 - h) * 0.16f - 0.12f * rnd((int) k, 1)), drop = a * a * (y - 0.3f) * 1.6f, out = (rnd((int) k, 2) - 0.5f) * 2;
            cube(m, BLOCK, x + out * 1.3f * ease(a), Math.max(0.3f, y - drop), z + (c - 1.5f) * 0.35f * ease(a), 0.98f - 0.4f * a, PI / 2 + out * a, a * (2 + out * 2), 1 - smooth(crumble * 2.2f - 1.2f));
        }
        float crown = ease((t - 8) / 6f) * (1 - smooth(crumble * 4));
        if (crown > 0) for (int c = 0; c < 4; c++) cube(m, c == 1 || c == 2 ? SIGIL : BLOCK, 0, 3.05f + 0.24f - 0.2f * (1 - crown), c - 1.5f, 0.48f * crown, PI / 2, 0, 1);
        float surge = 1 - smooth((t - 9) / 9f);
        if (surge > 0) for (int side = -1; side <= 1; side += 2) {                                            // the sheet of sand that runs up it
            float top = 3.5f * rise;
            for (int j = 0; j <= 5; j++) for (int i = 0; i <= 10; i++) {
                float f = j / 5f, c = i / 10f * 4.4f - 2.2f, ragged = 0.35f * sin(i * 2.3f + t * 0.9f) + 0.3f * rnd(i, 4), y = f * (top + ragged * rise);
                m.node(side * (0.62f + 0.45f * (1 - f) * (1 - f)), y, c, 0.4f, 0.4f, alpha(blend(shade(DARK, PALE, side * -0.3f, f - 0.3f, 0.2f * sin(i + j)), j == 5 ? PALE : GOLD, 0.45f * rnd(i * 7 + j + (int) (t * 0.6f), 3)), surge * (j == 5 ? 0.45f : 1)));
            }
            m.net(MOON, false, 11);
            for (int c = 0; c < 4; c++) { float z = c - 1.5f; for (int j = 0; j < 7; j++) { float f = j / 6f; X[j] = side * (1.5f - 0.9f * ease(f)); Y[j] = f * (top + 0.9f); Z[j] = z + 0.3f * sin(f * 5 + c + t * 0.3f); W[j] = 0.45f * sin(PI * clamp(0.1f + f * 0.85f)); } stream(m, 7, SAND, PALE, surge, -t * 0.2f); }
        }
        float settle = 1 - smooth(crumble * 1.5f - 0.5f);
        for (int side = -1; side <= 1; side += 2) {                                                            // drifts at its foot
            float high = ease(t / 14f) * (0.42f + 0.5f * ease(crumble * 1.4f)) * settle; if (high < 0.03f) continue;
            for (int i = 0; i <= 12; i++) { float c = i / 12f * 4.8f - 2.4f, q = (1 - (c / 2.5f) * (c / 2.5f)) * (0.75f + 0.45f * rnd(i + side * 7, 5));
                sandNode(m, side * 0.45f, high * q + 0.03f, c, i, 0, WHITE); sandNode(m, side * (0.75f + 0.3f * q), high * q * (0.35f + 0.3f * rnd(i + side * 9, 3)) + 0.02f, c, i, 3, lit(side * 0.5f, 0.6f, 0)); sandNode(m, side * (1.0f + 0.8f * q + 0.3f * rnd(i + side * 5, 4)), 0.02f, c, i, 5, lit(side * 1f, 0, 0)); }
            m.net(KIT, false, 3);
            for (int i = 0; i < 6; i++) cube(m, i % 3 == 0 ? BLOCK : CUBE, side * (0.9f + 0.6f * rnd(i + side * 3, 11)), 0.1f, i * 0.85f - 2.1f, (0.2f + 0.22f * rnd(i, 12)) * ease(t / 14f) * settle, i * 1.7f, 0.3f * (i % 3 - 1), 1);
        }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float f = frac(t * 0.045f + rnd(i, 7)), z = rnd(i, 8) * 3.8f - 1.9f, side = i % 2 * 2 - 1, k = span(t, 12, 20, dur - 34, dur - 28);
            for (int j = 0; j < 4; j++) { X[j] = side * 0.57f; Z[j] = z; Y[j] = Math.max(0.05f, 3 * (1 - f) + (3 - j) * 0.3f); W[j] = 0.11f * (j / 3f); } stream(m, 4, GOLD, PALE, k * (1 - f * 0.5f), t * 0.1f); }
        if (t < 24) { float a = t / 24f; for (int i = 0, n = m.some(10, 6); i < n; i++) { float z = i / (n - 1f) * 4.6f - 2.3f; dust(m, (i % 2 * 2 - 1) * (0.9f + a), 0.4f + 0.5f * a, z, 0.5f + 0.5f * a, 0.8f * (1 - a), i, t, 0); } }
        if (crumble > 0) for (int i = 0, n = m.some(12, 7); i < n; i++) { float z = rnd(i, 9) * 4.4f - 2.2f, side = i % 2 * 2 - 1; dust(m, side * (0.4f + 1.4f * crumble), 0.5f + 0.6f * crumble, z, 0.6f + 0.8f * crumble, 0.85f * sin(PI * clamp(crumble)), i + 5, t, 0); }
    }

    /** Sinking Dune: a wide crater of loose sand, blocks tipping and going under, grain winding down to the middle, a ring drawn inward with every hurt. */
    private static void sink(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 8f), end = 1 - smooth((t - dur + 10) / 10f), k = in * end; if (k <= 0) return;
        whirlpool(m, t, r, k, 1.1f);
        for (int i = 0, n = m.some(16, 8); i < n; i++) {                                                     // blocks dragged in and under
            float life = frac(t / 34f + rnd(i, 1)), a = i * 2.4f + life * 1.6f, q = r * (0.92f - 0.75f * life), go = sin(PI * clamp(life * 1.15f)), y = 0.55f - 1.1f * life * life + 0.35f * go * (1 - q / r) + 0.75f * smooth((q / r - 0.45f) / 0.45f);
            cube(m, i % 4 == 0 ? BLOCK : CUBE, cos(a) * q, y, sin(a) * q, (0.55f + 0.4f * rnd(i, 2)) * k, i + life, (rnd(i, 3) - 0.5f) * 0.6f + life * (i % 2 * 2 - 1) * 1.6f, clamp(life * 6) * clamp((1 - life) * 6));
        }
        for (int c = 0, n = m.some(6, 4); c < n; c++) {
            for (int i = 0; i < 16; i++) { float f = i / 15f, q = r * (1.02f - 0.9f * f), a = c * TAU / n + f * 3.2f + t * 0.11f; X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = 0.3f + 0.75f * smooth((q / r - 0.45f) / 0.45f); W[i] = 0.38f * sin(PI * clamp(0.05f + 0.9f * f)) * k; }
            stream(m, 16, GOLD, PALE, k, -t * 0.15f);
        }
        for (int c = 0, n = m.some(7, 5); c < n; c++) {                                                       // arms of sand that rise from the rim, curl over and drag down
            float a = c * TAU / n + t * 0.03f, f0 = frac(t / 40f + c * 0.43f), high = 4.6f * sin(PI * clamp(f0 * 1.1f)) * k;
            for (int i = 0; i < 12; i++) { float f = i / 11f, q = r * (0.95f - 0.55f * f * f), b = a + f * 0.7f; X[i] = cos(b) * q; Z[i] = sin(b) * q; Y[i] = 0.4f + high * sin(f * 2.6f); W[i] = 0.55f * (1 - 0.7f * f) * k; }
            stream(m, 12, DARK, GOLD, k * 1.2f, -t * 0.2f);
            for (int i = 2; i < 12; i += 2) cube(m, i % 4 == 0 ? BLOCK : CUBE, X[i], Y[i], Z[i], (0.62f - 0.035f * i) * clamp(high), i + c, i + t * 0.15f, k);
        }
        float pulse = frac(t / 10f);
        hoop(m, 0, 1.1f * smooth((1 - pulse - 0.45f) / 0.45f) + 0.2f, 0, r * (1 - 0.85f * pulse), 0.55f, SAND, k * (1 - pulse * 0.6f), -t * 0.1f);
        for (int i = 0, n = m.some(11, 6); i < n; i++) { float a = i * TAU / n - t * 0.02f, f = frac(t * 0.05f + rnd(i, 5)); dust(m, cos(a) * r, 0.7f + f, sin(a) * r, 0.5f + 0.5f * f, 0.75f * (1 - f) * k, i, t, 0); }
        for (int i = 0, n = m.some(4, 3); i < n; i++) { float f = frac(t * 0.06f + i * 0.25f); for (int j = 0; j < 6; j++) { float a = i * TAU / n + j * 0.5f - t * 0.2f, q = 0.9f * (1 - j / 7f); X[j] = cos(a) * q; Z[j] = sin(a) * q; Y[j] = j * 0.45f * f + 0.1f; W[j] = 0.2f * (1 - f) * k; } stream(m, 6, DARK, GOLD, k * (1 - f), t * 0.1f); }
    }

    /** Sand Cyclone: one tall twisting funnel over the eye, ribbons of sand climbing it, blocks carried up, and arms on the ground that drag in from the rim. */
    private static void cyclone(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 9f), end = 1 - smooth((t - dur + 10) / 10f), k = in * end; if (k <= 0) return;
        float high = 7.5f * in, s = r / 5f, sway = 0.5f * s;
        for (int skin = 0; skin < 2; skin++) {
            float w = skin == 0 ? 1 : 0.68f;
            m.ring(0, 0.9f * s * w, alpha(DARK, k)); m.ring(high * 0.18f, 0.75f * s * w, alpha(DARK, k)); m.ring(high * 0.45f, 1.35f * s * w, alpha(SAND, k)); m.ring(high * 0.75f, 2.5f * s * w, alpha(GOLD, k * 0.9f)); m.ring(high, 3.9f * s * w, alpha(PALE, k * 0.3f));
            m.turned(GRAIN, false, 0, 0, 0, 0, 1, 0, 22, skin == 0 ? 6 : 4, 1.1f, -t * 0.05f, t * (skin == 0 ? 0.09f : 0.14f), 1.6f, EVEN);
        }
        for (int c = 0, n = m.some(5, 3); c < n; c++) {                                                      // solid ribbons of sand wound up it
            for (int i = 0; i <= 20; i++) {
                float f = i / 20f, y = high * f, q = (0.75f + 3.0f * f * f) * s + 0.1f, a = c * TAU / n + f * 6.5f + t * 0.42f, h = (0.12f + 0.62f * sin(PI * clamp(0.04f + 0.92f * f))) * k, x = sway * sin(f * 3 + t * 0.12f) * f, z = sway * cos(f * 2.4f + t * 0.1f) * f;
                m.node(x + cos(a) * q, y - h * 0.5f, z + sin(a) * q, 0.4f, 0.4f, alpha(blend(DARK, SAND, 0.5f + 0.5f * sin(a)), k * 1.4f)); m.node(x + cos(a) * (q + 0.12f), y, z + sin(a) * (q + 0.12f), 0.4f, 0.4f, alpha(blend(SAND, PALE, 0.5f + 0.5f * sin(a)), k * 1.4f)); m.node(x + cos(a) * q, y + h * 0.5f, z + sin(a) * q, 0.4f, 0.4f, alpha(blend(SAND, GOLD, 0.5f + 0.5f * sin(a)), k * 1.4f));
            }
            m.net(MOON, false, 3);
        }
        for (int i = 0, n = m.some(34, 14); i < n; i++) {
            float f = frac(t * 0.022f + rnd(i, 1)), q = (0.9f + 2.7f * f * f + 0.6f * rnd(i, 2)) * s, a = i * 2.4f + t * (0.45f - 0.2f * f);
            cube(m, i % 5 == 0 ? BLOCK : CUBE, cos(a) * q, high * f, sin(a) * q, (0.18f + 0.34f * rnd(i, 3)) * s, a, i + t * 0.3f, clamp(f * 8) * clamp((1 - f) * 6) * k);
        }
        for (int c = 0, n = m.some(9, 6); c < n; c++) {                                                      // the pull
            float a0 = c * TAU / n + t * 0.05f;
            for (int i = 0; i < 14; i++) { float f = i / 13f, q = r * (1 - 0.86f * f), a = a0 + f * f * 2.2f; X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = 0.12f + 0.5f * f * f; W[i] = (0.08f + 0.45f * f) * k; }
            stream(m, 14, SAND, PALE, k, -t * 0.18f);
            float g = frac(t * 0.07f + c * 0.37f), q = r * (1 - 0.86f * g), a = a0 + g * g * 2.2f; cube(m, CUBE, cos(a) * q, 0.3f + g * g, sin(a) * q, 0.34f * s, c, t * 0.5f + c, k * clamp(g * 6) * clamp((1 - g) * 5));
        }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float a = i * TAU / n - t * 0.16f; dust(m, cos(a) * 1.5f * s, 0.4f, sin(a) * 1.5f * s, 0.85f * s * k, 0.85f * k, i, t, 0); }
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float a = i * TAU / n + t * 0.11f; dust(m, cos(a) * 3.0f * s + sway * sin(3 + t * 0.12f), high, sin(a) * 3.0f * s + sway * cos(2.4f + t * 0.1f), 1.15f * s * k, 0.65f * k, i + 11, t, AIR); }
    }

    /** The height of the dune that caves in, 0..1, over x and z given in half lengths: a crescent with a sharp crest, a long back towards the caster, a steep face behind and two horns. */
    private static float hill(float x, float z) {
        float crest = 0.12f + 0.5f * z * z, d = x - crest, side = Math.max(0, 1 - z * z), edge = clamp((1 - x * x - z * z) * 4);
        float across = d < 0 ? (float) Math.pow(clamp(1 + d / 1.0f), 1.6f) : (float) Math.pow(clamp(1 - d / 0.4f), 1.2f);
        return across * side * edge * (1 + 0.16f * sin(z * 8 + 1));
    }

    // ------------------------------------------------------------------ bursts
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case 0 -> { crash(m, 0, 0, 0, t / dur, t, 1.0f * p, -1, 3); spikes(m, 0, -1, 0, t / dur, 1.15f * p); }
            case 5 -> crash(m, 0, 0, 0, t / dur, t, 1.2f * p, -1, 11);
            case 10 -> mirage(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    /** Sand Mirage: a double of you made of sand forms at your side, walks on while you vanish, shimmers, and slumps into a heap. It walks towards +x. */
    private static void mirage(MagicMesh m, float t, float dur, float p) {
        float form = ease(t / 8f), fall = smooth((t - dur + 16) / 14f), walk = ease(t / (dur * 0.75f)), x = 0.8f + 2.4f * walk, z = 1.9f * ease(t / 14f), gy = -1, size = p / 14f, tall = 2.8f * p;
        float swing = sin(t * 0.45f) * 0.6f * (1 - fall) * clamp((dur * 0.75f - t) / 6f), yaw = PI / 2 + 0.35f * smooth((t - 10) / 14f);      // it turns a little as it goes
        PaintFigure.rest(); PaintFigure.bend(2, swing, 0, -0.08f); PaintFigure.bend(3, -swing, 0, 0.08f); PaintFigure.bend(4, -swing, 0, 0); PaintFigure.bend(5, swing, 0, 0); PaintFigure.bend(1, 0, 0.3f * sin(t * 0.17f), 0);
        float shown = tall * form * (1 - fall);
        DOUBLE.draw(m, x, gy, z, size, yaw, 0, -99, shown, 0.25f, WHITE);
        for (int i = 0; i < 2; i++) {                                                                         // heat shimmer lifting off the ground round it
            float f = frac(t * 0.045f + i * 0.5f), k = sin(PI * f) * (1 - fall) * form;
            for (int j = 0; j < 17; j++) { float a = j * TAU / 16, q = 1.0f + 0.09f * sin(a * 5 + t * 0.6f + i); X[j] = x + cos(a) * q; Z[j] = z + sin(a) * q; Y[j] = gy + 0.1f + 0.8f * f + 0.08f * sin(a * 3 - t * 0.5f); W[j] = 0.09f; } stream(m, 17, GOLD, PALE, k * 0.8f, t * 0.05f);
        }
        for (int c = 0, n = m.some(3, 2); c < n; c++) {                                                       // the sand it is drawn up from, and the swirl that hides you
            float k = 1 - smooth((t - 10) / 12f);
            for (int i = 0; i < 14; i++) { float f = i / 13f, a = c * TAU / 3 + f * 4.5f + t * 0.4f, q = 1.5f - 0.7f * f; X[i] = x * f + cos(a) * q * (0.5f + 0.5f * f); Z[i] = z * f + sin(a) * q * (0.5f + 0.5f * f); Y[i] = gy + 0.1f + 1.3f * f * f * form; W[i] = 0.3f * sin(PI * clamp(0.05f + 0.9f * f)); }
            stream(m, 14, SAND, PALE, k, -t * 0.2f);
        }
        hoop(m, 0, gy + 0.06f, 0, 0.8f + 1.2f * ease(t / 12f), 0.4f, SAND, 1 - smooth((t - 8) / 14f), t * 0.1f);
        for (int i = 0, n = m.some(6, 4); i < n; i++) { float a = i * TAU / n, k = 1 - smooth(t / 18f - 0.2f); dust(m, cos(a) * 1.3f, gy + 0.4f, sin(a) * 1.3f, 0.55f + t * 0.02f, 0.7f * k, i, t, gy); }
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float f = frac(t * 0.05f + rnd(i, 1)), a = i * 2.4f; cube(m, CUBE, x + cos(a) * 0.65f, gy + Math.max(0.06f, shown * (rnd(i, 2)) - 1.4f * f * f), z + sin(a) * 0.65f, 0.12f * p, i, i + t * 0.3f, form * (1 - smooth(f * 2 - 1))); }
        if (fall > 0) {                                                                                         // the heap it leaves
            float high = 0.85f * ease(fall) * (1 - smooth((t - dur + 4) / 4f));
            if (high > 0.02f) { for (int j = 0; j <= 4; j++) for (int i = 0; i <= 14; i++) { float f = j / 4f, a = i % 14 * TAU / 14, q = 1.3f * f * (0.5f + 0.5f * fall); sandNode(m, x + cos(a) * q, gy + 0.02f + high * (1 - f * f) * (0.8f + 0.4f * rnd(i % 14 + j * 20, 5)), z + sin(a) * q, i, j, lit(cos(a) * f, 0.7f, sin(a) * f)); } m.net(KIT, false, 15); }
            for (int i = 0, n = m.some(6, 3); i < n; i++) { float a = i * TAU / n; dust(m, x + cos(a) * (0.6f + fall), gy + 0.3f, z + sin(a) * (0.6f + fall), 0.5f + 0.4f * fall, 0.75f * sin(PI * clamp(fall)), i + 7, t, gy); }
        }
    }

    private static float sqrt(float x) { return (float) Math.sqrt(x); }

    /** Sand Magic: sand as something to build with. It is pressed into layers and grooves like stone the wind has cut, and it is only held: where he lets go it runs out, grain by grain, the soft layers first. */
    static final class Pressed {
        private static final float TAU = 6.2832f, PI = 3.1416f, G = 0, WIND_UP = 190;
        private static final int PRESSED = picture("magic_kit_sand_pressed"), LOOSE = picture("magic_kit_sand_loose"), GRAIN = picture("magic_kit_sand_fall"), SHEET = picture("magic_kit_sand_guard");
        private static final PaintFigure BLOCKS = new PaintFigure("sand_blocks", SHEET), GUARD = new PaintFigure("sand_guard", SHEET);
        private static boolean first;
        private static boolean eyes(MagicMesh m, float up) { float a = m.eye(0), b = m.eye(1) - 1.62f + up, c = m.eye(2); return first = a * a + b * b + c * c < 0.5f; }
        // ------------------------------------------------------------------ pressed sand
        private static final int MOST = 640;
        /** The grid of the body that is being drawn: place, where the picture lies on it, how much of it is still held together (1 pressed .. 0 poured away). */
        private static final float[] X = new float[MOST], Y = new float[MOST], Z = new float[MOST], U = new float[MOST], V = new float[MOST], KEEP = new float[MOST];
        private static int knots;
        private static void knot(float x, float y, float z, float u, float v) { if (knots >= MOST) return; int i = knots++; X[i] = x; Y[i] = y; Z[i] = z; U[i] = u; V[i] = v; KEEP[i] = 1; }
        /** Loosens the last knot: 1 whole .. 0 gone, grain by grain, the soft layers first. */
        private static void wear(float keep) { if (knots > 0) KEEP[knots - 1] = clamp(keep); }
        private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
        /** What stands right before the eye lets go. */
        private static float near(MagicMesh m, float x, float y, float z) { return clamp((len(m.eye(0) - x, m.eye(1) - y, m.eye(2) - z) - 1.1f) * 0.6f); }
        /** Ochre in the sun, cold violet brown where it turns away from it. l: 0 .. 1 */
        private static int tone(float l) { l = clamp(l) * 3; return l < 1 ? blend(0xFF544A66, 0xFFA07C5C, l) : l < 2 ? blend(0xFFA07C5C, 0xFFEBBE7C, l - 1) : blend(0xFFEBBE7C, 0xFFFFF0C8, l - 2); }
        /** Draws the grid. {@code out} 1 or -1 = which side is the outside; {@code left} 1 there .. 0 poured away; {@code dark} takes light away (0 none). */
        private static void body(MagicMesh m, int tex, int across, float out, float left, float dark) {
            int rows = knots / across;
            for (int i = 0; i < knots; i++) {
                int r = i / across, c = i % across, a = c > 0 ? i - 1 : i, b = c < across - 1 ? i + 1 : i, d = r > 0 ? i - across : i, e = r < rows - 1 ? i + across : i;
                float ax = X[b] - X[a], ay = Y[b] - Y[a], az = Z[b] - Z[a], bx = X[e] - X[d], by = Y[e] - Y[d], bz = Z[e] - Z[d], nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx, k = out / Math.max(1e-4f, len(nx, ny, nz)), sun = (nx * -0.38f + ny * 0.72f + nz * 0.58f) * k;
                m.node(X[i], Y[i], Z[i], U[i], V[i], alpha(tone(0.47f + 0.50f * sun - dark), left * KEEP[i] * near(m, X[i], Y[i], Z[i])));
            }
            m.net(tex, false, across); knots = 0;
        }
        private static void block(MagicMesh m, float x, float y, float z, float s, float a, int kind) { if (s < 0.02f || near(m, x, y, z) < 0.3f) return; PaintFigure.bend(kind, a, a * 0.7f + kind, a * 0.4f); BLOCKS.part(m, kind, x, y, z, s / 8); }
        /** Sand that runs down in the air: a thin curtain of single grains from (x, y, z) to the height low, leaning by dx, dz. thick 0 .. 1 = how many grains. */
        private static void pour(MagicMesh m, float x, float y, float z, float low, float dx, float dz, float w, float thick, float t, int seed) {
            if (y - low < 0.08f || thick < 0.03f) return; float e = near(m, x, y, z); if (e < 0.05f) return;
            for (int j = 0; j <= 4; j++) { float f = j / 4f, g = (float) Math.sqrt(f); m.point(x + dx * g, mix(y, low, f), z + dz * g, w * (0.75f + 0.55f * f + 0.12f * sin(j * 2 + seed)), alpha(tone(0.78f - 0.16f * f), e * thick * (j == 0 ? 0.9f : 0.70f - 0.22f * f))); }
            m.ribbon(GRAIN, false, Math.max(0.4f, (y - low) * 0.35f), 0.16f * t + seed * 0.37f);
        }
        /** Grains that are thrown: n short smears of them, out and up, and down again. */
        private static void spray(MagicMesh m, int n, int seed, float x, float y, float z, float w, float out, float up, float fat, float low) {
            if (w < 0) return;
            for (int i = 0; i < n; i++) {
                float a = i * 2.39996f + seed, v = out * (0.5f + 0.8f * rnd(i, seed)), vy = up * (0.55f + 0.7f * rnd(i, seed + 1)), px = x + v * w * cos(a), pz = z + v * w * sin(a), py = y + vy * w - 0.045f * w * w, dy = vy - 0.09f * w, l = 0.9f + 0.6f * rnd(i, seed + 2); if (py < low) continue; float e = near(m, px, py, pz) * clamp(1.2f - w / 16);
                m.point(px - v * 2.2f * l * cos(a), py - dy * 2.2f * l, pz - v * 2.2f * l * sin(a), fat * 0.4f, alpha(tone(0.55f), 0.45f * e)); m.point(px - v * 0.8f * l * cos(a), py - dy * 0.8f * l, pz - v * 0.8f * l * sin(a), fat, alpha(tone(0.75f), 0.85f * e)); m.point(px, py, pz, fat * 0.8f, alpha(tone(0.88f), 0.75f * e)); m.ribbon(GRAIN, false, 0.35f, i * 0.31f);
            }
        }
        private static void dust(MagicMesh m, float x, float y, float z, float r, float turn, float a) { if (a > 0.02f) m.sprite(SMOKE, false, x, y, z, r, turn, alpha(blend(0xFFB08A5C, 0xFFDDBD86, frac(turn * 1.7f)), a * near(m, x, y, z))); }
        private static void shade(MagicMesh m, float x, float y, float z, float rx, float rz, float a) { int n = 18; for (int j = 0; j < 3; j++) for (int i = 0; i <= n; i++) { float g = i % n * TAU / n, w = j == 0 ? 0 : j == 1 ? 0.7f : 1.15f; m.node(x + rx * w * cos(g), y, z + rz * w * sin(g), 0.5f, 0.5f, alpha(0xFF241C26, j == 2 ? 0 : a)); } m.net(SOFT, false, n + 1); }

        // ------------------------------------------------------------------ Quicksand Tomb
        /** The sand box: under the foe the ground gives way, four corners rise out of it like fingers and close to a casket, tier over tier, up to the neck. While it holds it closes tighter, thump after thump, and runs out at every ledge. When he opens the hand the tiers slide off one another and it is a heap, and then nothing. */
        private static void tomb(MagicMesh m, float t, float dur, float len) {
            float X0 = len, end = smooth((t - dur + 10) / 6), gone = smooth((t - dur + 6) / 5.8f), jolt = 0, tight = 0; for (int k = 0; k < 8; k++) { float w = t - 12 - 11 * k; if (w < 0 || w > 11 || t > dur - 9) continue; jolt = (float) Math.exp(-w * 0.45f) * sin(w * 1.6f + 0.4f); tight = k + smooth(w / 2); } float sq = 1.10f - 0.045f * Math.min(5, tight) - 0.13f * jolt;
            int n = 26, rows = 6; float open = smooth(t / 5);
            shade(m, X0, G + 0.012f, 0, 2.7f * open, 2.7f * open, 0.45f * (1 - gone));
            for (int j = 0; j <= rows; j++) for (int i = 0; i <= n; i++) {             // the dish: ripples run inwards and under
                float a = i % n * TAU / n, f = j / (float) rows, q = 0.75f + (2.75f * open - 0.75f) * f * (1 + 0.06f * sin(a * 5 + 1) + 0.04f * sin(a * 9)), y = 0.02f + 0.42f * (float) Math.pow(sin(PI * Math.min(1, f * 1.02f)), 1.5) * (1 + 0.25f * sin(a * 3)) * open + 0.05f * sin(q * 6 + 0.55f * t); knot(X0 + q * cos(a), G + (j == rows ? 0.01f : Math.max(0.015f, y * (1 - 0.6f * gone))), q * sin(a), a / TAU * 2, q * 0.13f + 0.012f * Math.min(t, dur - 8)); wear((j == rows ? 0.25f : j == rows - 1 ? 0.75f : 1));
            }
            body(m, LOOSE, n + 1, 1, 1 - gone, 0);
            n = 40; float H = 1.55f; int tiers = 6;                                    // the casket
            for (int j = 0; j <= tiers * 2 + 2; j++) for (int i = 0; i <= n; i++) {
                int e = i % 10, o = i % n / 10; float g = e == 0 ? -1.10f : e == 1 ? -0.80f : e == 9 ? 0.80f : -0.80f + 1.6f * (e - 1) / 8f, deep = e < 2 || e > 8 ? 1.10f : e == 2 || e == 8 ? 0.95f : 0.97f + 0.03f * sin(e * 5 + o), c = o == 0 ? deep : o == 1 ? -g : o == 2 ? -deep : g, s = o == 0 ? g : o == 1 ? deep : o == 2 ? -g : -deep, corner = e < 2 || e > 8 ? 1 : 0, box = 1.12f; int k = Math.min(tiers - 1, j / 2); float up = ease((t - 1.2f - 0.55f * k - 1.7f * (1 - corner) - 0.8f * rnd(e + o * 11, 4)) / 3.0f), h, q;
                if (j < tiers * 2) { h = H * (k + (j % 2 == 0 ? 0.02f : 0.98f)) / tiers; q = k == 0 ? 1.12f : k == 1 ? 1.00f : k == 2 ? 1.03f : k == 3 ? 0.99f : k == 4 ? 1.02f : 1.13f; q *= 1 + (j % 2 == 0 ? -0.025f : 0.01f); } else { h = H - (j == tiers * 2 + 2 ? 0.16f : 0); q = j == tiers * 2 ? 1.02f : j == tiers * 2 + 1 ? 0.52f : 0.46f; }
                float slip = end * (0.35f + 0.9f * rnd(k, 3)) * (1 - 0.1f * k), fall = 1 - end * (0.40f + 0.38f * h / H) - 0.2f * gone; q = q * sq * box * (1 + 0.50f * end * (1 - 0.7f * h / H)); float y = Math.min(h, H * 1.02f * up) * fall;
                knot(X0 + q * c + 0.55f * slip * cos(k * 2.1f + 1), G + Math.max(0.02f, y + 0.02f * jolt), q * s + 0.55f * slip * sin(k * 2.1f + 1), i * 2f / n, j < tiers * 2 ? h * 0.20f : 0.32f + 0.15f * (1 - q)); wear(up < 0.05f ? 0 : 1 - 0.5f * gone);
            }
            body(m, PRESSED, n + 1, -1, 1 - gone, 0.02f);
            for (int k = 0; k < 4; k++) { float a = k * PI / 2 + PI / 4, up = ease((t - 0.8f - 0.5f * k) / 3.4f), sink = end, d = 1.60f * sq + 0.7f * sink; if (gone > 0.9f) continue; PaintFigure.bend(4, 0.35f * (1 - up) * sin(a) + 1.2f * sink * sin(a), 0, -0.35f * (1 - up) * cos(a) - 1.2f * sink * cos(a)); BLOCKS.part(m, 4, X0 + d * cos(a), G + mix(-0.95f, 0.80f, up) - 0.75f * sink, d * sin(a), 0.135f * (1 - 0.7f * gone)); } // four posts, there first, like fingers
            if (t < dur - 8) { float in = smooth((t - 6) / 3); for (int k = 0; k < 4; k++) { float a = k * PI / 2 + PI / 4, drop = (1 - ease((t - 6 - 0.7f * k) / 3)) * 1.2f, d = 1.60f * sq; PaintFigure.bend(3, 0, k * PI / 2, 0); if (t > 6 + 0.7f * k) BLOCKS.part(m, 3, X0 + d * cos(a), G + H + 0.16f + drop + 0.28f * Math.max(0, jolt) * (0.6f + 0.4f * (k % 2)), d * sin(a), 0.085f); } } // four stones fall on the corners and hold the lid
            for (int k = 0; k < 12; k++) { float a = k * TAU / 12 + 0.2f, c = cos(a), s = sin(a), box = 1 / (float) Math.pow(Math.pow(Math.abs(c), 7) + Math.pow(Math.abs(s), 7), 1 / 7.0), q = 1.12f * sq * box, top = H * (k % 3 == 0 ? 1.0f : k % 3 == 1 ? 0.66f : 0.33f), w = smooth((t - 7 - 0.4f * k) / 3) * (1 - end); pour(m, X0 + q * c, G + top, q * s, G + 0.22f, 0.12f * c, 0.12f * s, 0.15f + 0.10f * rnd(k, 5), w * (0.55f + 0.6f * Math.abs(jolt) + 0.15f * sin(t * 0.3f + k)), t, k); }
            if (t < 12) { spray(m, 12, 10, X0, G + 0.1f, 0, t - 1, 0.13f, 0.34f, 0.12f, G + 0.03f); for (int i = 0; i < 7; i++) { float a = i * 2.4f, w = Math.max(0, t - 0.6f), v = 0.12f + 0.08f * rnd(i, 7); block(m, X0 + (1.1f + v * w) * cos(a), Math.max(G + 0.1f, G + 0.1f + (0.32f + 0.1f * rnd(i, 8)) * w - 0.045f * w * w), (1.1f + v * w) * sin(a), 0.24f * smooth((12 - t) / 3), w * 0.6f + i, 7); } }
            for (int k = 0; k < 8; k++) { float w = t - 12 - 11 * k; if (w > 0 && w < 7 && t < dur - 8) spray(m, 7, 20 + k * 3, X0, G + H, 0, w, 0.13f, 0.15f, 0.07f, G + 0.05f); }
            float u = t - dur + 10; if (u > 0) for (int i = 0; i < 14; i++) { float a = i * 2.39996f, v = 0.06f + 0.13f * rnd(i, 9), q = 0.8f + v * u, y = Math.max(G + 0.12f, G + 0.3f + 1.2f * rnd(i, 11) + 0.14f * u - 0.045f * u * u); block(m, X0 + q * cos(a), y, q * sin(a), (0.34f + 0.34f * rnd(i, 12)) * (1 - gone), Math.min(u, 6) * 0.35f * (i % 2 * 2 - 1) + i, i % 6); }
            if (u > 0) for (int i = 0; i < 7; i++) { float a = i * 0.9f, g = u / 10; dust(m, X0 + (0.9f + 1.1f * g) * cos(a), G + 0.3f + 0.4f * g, (0.9f + 1.1f * g) * sin(a), 0.5f + 0.6f * g, i + g * 0.3f, 0.34f * sin(PI * clamp(g))); }
        }

        // ------------------------------------------------------------------ Dune Collapse
        /** The dune it becomes, as wind would leave it: a long back, a bent crest, a steep fall behind it, and a smaller one that leans on it. */
        private static float dune(float x, float z) {
            float p = x - 1.3f + 0.16f * z * z, q = x + 2.2f + 0.10f * (z - 3) * (z - 3); float a = 2.15f * (float) Math.exp(-z * z / 11) * (p < 0 ? smooth((p + 5.2f) / 5.2f) : 1 - smooth(p / 1.5f)), b = 1.0f * (float) Math.exp(-(z - 3) * (z - 3) / 4) * (q < 0 ? smooth((q + 3) / 3) : 1 - smooth(q / 1.0f)); return Math.max(a, b);
        }
        /** The crushing mass: out of six ropes of sand a block as big as a house packs itself over their heads, layer on layer, and he throws it down. It drives its foot into the ground; then the layers lose one another, slide off and run out as a dune. */
        private static void mass(MagicMesh m, float t, float dur, float r) {
            float hit = 5, u = t - hit, grow = ease(t / 2.8f), flat = u < 0 ? 0 : u, end = smooth((t - dur + 12) / 11.5f), high = u < 0 ? (t < 2.6f ? 5.4f + 1.3f * ease(t / 2.6f) : 6.7f * (1 - (t - 2.6f) * (t - 2.6f) / 5.76f)) : 0, s = r / 7; int n = 28;
            shade(m, 0, 0.012f, 0, (1.2f + 1.9f * grow) * s, (1.2f + 1.9f * grow) * s, (u < 0 ? 0.25f + 0.4f * smooth(t / 5) : 0.6f * (1 - smooth(u / 8))) * (1 - end));
            int tiers = 6, last = tiers * 2 + 5;
            for (int j = 0; j <= last; j++) for (int i = 0; i <= n; i++) {             // rows 0..2 the foot, then tier over tier, then the head
                float a = i % n * TAU / n, c4 = Math.abs(cos(a + 0.35f)), s4 = Math.abs(sin(a + 0.35f)), crag = 0.98f / (float) Math.pow(Math.pow(c4, 6) + Math.pow(s4, 6), 1 / 6.0), q, h; int k = Math.max(0, Math.min(tiers - 1, (j - 3) / 2)); float wob = 1 + 0.10f * (rnd(i % n / 3 + k * 17, 27) - 0.5f) + 0.07f * sin(a + k * 2.2f); if ((i + 14 * (k / 3)) % 7 == (k < 3 ? 2 : 5) && j > 2) crag *= 0.80f;
                if (j < 3) { q = j == 0 ? 0 : j == 1 ? 0.9f : 1.75f; h = j == 2 ? 0.22f : 0; } else if (j < 3 + tiers * 2) { q = (k == 0 ? 2.35f : k == 1 ? 2.75f : k == 2 ? 2.60f : k == 3 ? 2.80f : k == 4 ? 2.55f : 2.15f) + ((j - 3) % 2 == 0 ? -0.10f : 0.04f); h = 0.35f + 0.98f * (k + ((j - 3) % 2 == 0 ? 0.03f : 0.95f)); } else { q = j == last - 1 ? 1.5f : 0; h = j == last - 1 ? 6.35f : 6.45f; }
                q *= crag * wob * (0.35f + 0.65f * grow); h = h * (0.35f + 0.65f * grow) + 0.16f * sin(a + k * 1.3f) * (j > 3 ? 1 : 0);
                float slide = u < 0 ? 0 : ease((u - 1.0f - 0.55f * (tiers - 1 - k)) / 9), g = j / (float) last, w = (1 - g) * r * 0.98f * (1 + 0.10f * sin(a * 2 + 1) + 0.06f * sin(a * 5 + 1) + 0.03f * sin(a * 9)), dune = dune(w * cos(a), w * sin(a)) * smooth(g * 6) * (1 - 0.55f * end) + 0.05f * sin(w * 3.4f * cos(a) + sin(w * sin(a) * 1.7f)) * smooth(g * 6), sunk = u < 0 ? 0 : 0.75f * ease(u / 1.2f);
                float dx = 0.7f * sin(k * 2.3f + 1) * sin(PI * slide), dz = 0.7f * cos(k * 1.7f) * sin(PI * slide); if (j < 3) { w = Math.max(w, r * 0.9f); dune = 0; }
                float q0 = q; q = mix(q, w, slide); h = mix(Math.max(0, h - sunk), Math.max(0.012f, dune), slide); knot((q * cos(a) + dx) * s, 0.012f + high + h * (j > 2 || u < 0 ? 1 : 0) , (q * sin(a) + dz) * s, i * 2f / n, mix(j < 3 ? q0 * 0.1f : h * 0.10f, w * 0.12f, slide)); wear(slide > 0.9f && j < 5 ? 0.6f : 1);
            }
            float loose = smooth((u - 3.5f) / 5.5f); int had = knots;
            if (loose < 1) { if (u > 3.5f) for (int i = 0; i < had; i++) { X[i] *= 1.006f; Y[i] = Y[i] * 1.006f + 0.02f; Z[i] *= 1.006f; } body(m, PRESSED, n + 1, -1, (1 - loose) * clamp(0.25f + grow), 0.03f); if (u > 3.5f) for (int i = 0; i < had; i++) { X[i] /= 1.006f; Y[i] = (Y[i] - 0.02f) / 1.006f; Z[i] /= 1.006f; } }
            if (u > 3.5f) { knots = had; for (int i = 0; i < had; i++) { U[i] = 0.07f * Z[i]; V[i] = 0.10f * X[i] + 0.035f * Z[i] - 0.05f * Y[i]; } body(m, LOOSE, n + 1, -1, 1 - end, 0.05f); } // the pressed skin lets go grain by grain, under it lies loose sand
            if (t < 4.2f) for (int k = 0; k < 6; k++) {                                // the ropes that feed it
                float a = k * TAU / 6 + 0.4f, up = ease(t / 2.0f), off = smooth((t - 2.2f) / 1.8f); for (int j = 0; j <= 8; j++) { float f = off + (1 - off) * j / 8f, g = Math.min(f, up), q = mix(4.6f, 1.6f, g) * s; m.point(q * cos(a + 0.7f * g), (high + 1.4f) * (float) Math.pow(g, 1.5), q * sin(a + 0.7f * g), (0.42f + 0.08f * sin(j * 2.1f + k - t)) * (0.7f + 0.9f * g * g), alpha(tone(0.72f + 0.15f * sin(a + 1)), f > up + 0.13f ? 0 : 0.80f * (1 - 0.6f * off))); } m.ribbon(GRAIN, false, 3.0f, -0.5f * t); }
            if (u < 3) for (int k = 0; k < 14; k++) { float a = k * TAU / 14, q = 2.9f * (0.35f + 0.65f * grow) * s, y = high + 0.9f + 0.98f * (k % 5), v = u < 0 && t > 2.6f ? (t - 2.6f) * 0.75f : 0; if (v > 0.3f) pour(m, q * cos(a), y + 1.1f * v + 0.4f, q * sin(a), y, 0, 0, 0.16f, 0.6f, -t * 2, k); else if (u < 0) pour(m, q * cos(a), y, q * sin(a), Math.max(0, y - 2.2f * t), 0, 0, 0.12f, 0.5f * grow, t, k); } // grains stay behind it
            if (u < 0) return;
            for (int j = 0; j < 5; j++) for (int i = 0; i <= 30; i++) {                // the wave that runs out from under it
                float a = i % 30 * TAU / 30, go = ease(u / 9), at = (2.2f + (r - 1.9f) * go) * s * (1 + 0.04f * sin(a * 6 + 2)), f = j / 4f, h = (j == 0 || j == 4 ? 0 : j == 1 ? 0.75f : j == 2 ? 1.0f : 0.35f) * 1.05f * (1 - smooth(u / 11)) * smooth(u / 1.2f) * (1 + 0.28f * sin(a * 7 + u * 0.5f) + 0.15f * sin(a * 13)), q = at + (j == 0 ? 0.35f : j == 1 ? 0.30f : j == 2 ? 0 : j == 3 ? -0.9f : Math.min(-1.3f, 2.2f * s - at)); knot(q * cos(a), 0.02f + h, q * sin(a), i * 3f / 30, f * 0.35f - 0.04f * u); wear(j == 0 ? 0.7f : j == 4 ? 0.7f : 1); }
            body(m, LOOSE, 31, -1, 1 - smooth((u - 7) / 5), 0);
            for (int i = 0, c = m.some(26, 14); i < c; i++) {                          // slabs that jump out of it, tumble and lie
                float a = i * 2.39996f, w = Math.max(0, u - 0.25f * (i % 5)), v = 0.16f + 0.20f * rnd(i, 21), q = (2.2f + v * Math.min(w, 13)) * s, y = Math.max(0.14f, 0.4f + 2.2f * rnd(i, 22) + (0.22f + 0.30f * rnd(i, 23)) * w - 0.048f * w * w); block(m, q * cos(a), y, q * sin(a), (0.36f + 0.55f * rnd(i, 24)) * (1 - end), Math.min(w, 13) * (0.35f + 0.3f * rnd(i, 25)) + i, i % 6); }
            spray(m, 22, 30, 0, 0.6f, 0, u, 0.34f * s, 0.42f, 0.26f, 0.05f); if (u > 1.5f) spray(m, 12, 60, 0, 1.6f, 0, u - 1.5f, 0.2f * s, 0.34f, 0.2f, 0.05f);
            for (int i = 0; i < 12; i++) { float a = i * TAU / 12 + 0.2f, g = u / 18; if (g < 1) dust(m, (2.5f + 3.8f * ease(g)) * s * cos(a), 0.45f + 0.7f * g, (2.5f + 3.8f * ease(g)) * s * sin(a), 0.7f + 0.8f * g, i * 0.37f + g * 0.3f, 0.36f * sin(PI * clamp(g * 1.1f + 0.1f))); }
            for (int i = 0; i < 9; i++) { float a = i * 2.4f + 1, w = u - 14 - 1.2f * i, q = (1.2f + 4.2f * rnd(i, 26)) * s; if (w > 0) pour(m, q * cos(a), 0.9f * (1 - q / 9) + 0.2f, q * sin(a), 0.05f, 0.7f * cos(a), 0.7f * sin(a), 0.24f, 0.6f * smooth(w / 3) * (1 - end), t, i); } // last trickles
        }

        // ------------------------------------------------------------------ Desert Sovereign's Grave
        private static float blow(float u, int k) { float w = u - 10 * k; return w < -4 ? 0 : w < 0 ? smooth((w + 4) / 4) : 1; }
        private static float quake(float u, int k) { float w = u - 10 * k; return w < 0 || w > 9 ? 0 : (float) Math.exp(-w * 0.5f); }
        /** The guard in sand armour. Up to the hips it stands in the dune, faces him who called it, and obeys. up 0 .. 1 = how far it has come out. */
        private static void guard(MagicMesh m, float t, float u, float gx, float size, float up, float rot) {
            float breath = sin(t * 0.09f), r = 0, l = 0, both = 0, bow = 0.10f + 0.05f * breath, wind = smooth((t - 168) / 14);
            float raiseR = wind, raiseL = 0, downR = 0, downL = 0;
            if (u > -4) { downR = blow(u, 0) * (1 - smooth((u - 11) / 5)); raiseL = smooth((u - 1) / 6); downL = blow(u, 1) * (1 - smooth((u - 13) / 4)); both = smooth((u - 12) / 4); r = blow(u, 2); raiseR = u < 11 ? 1 : 1; downR = Math.max(downR, r); downL = Math.max(downL, r); }
            float fallen = smooth((u - 26) / 14); bow += 0.24f * Math.max(downR, downL) + 0.12f * r - 0.16f * Math.max(raiseR * (1 - downR), raiseL * (1 - downL)) * wind + 0.35f * fallen;
            PaintFigure.rest(); PaintFigure.bend(0, 0, 0, 0); PaintFigure.bend(1, bow, 0.22f * (raiseL * (1 - downL) - raiseR * (1 - downR)) + 0.08f * (downL - downR) * (1 - r), 0); PaintFigure.bend(2, 0.22f + 0.2f * fallen - 0.5f * bow, 0.05f * sin(t * 0.05f), 0);
            float ar = mix(mix(-0.15f, -2.55f, raiseR), -0.98f, downR) - 0.03f * breath, al = mix(mix(-0.15f, -2.55f, raiseL), -0.98f, downL) - 0.03f * breath, er = mix(mix(-0.45f, -0.75f, raiseR), -0.05f, downR), el = mix(mix(-0.45f, -0.75f, raiseL), -0.05f, downL);
            PaintFigure.bend(3, ar, 0, -0.10f - 0.16f * raiseR * (1 - downR) + 0.12f * r); PaintFigure.bend(6, al, 0, 0.10f + 0.16f * raiseL * (1 - downL) - 0.12f * r); PaintFigure.bend(4, er, 0, 0); PaintFigure.bend(7, el, 0, 0); PaintFigure.bend(5, 0.1f, 0, 0); PaintFigure.bend(8, 0.1f, 0, 0);
            GUARD.draw(m, gx, mix(-13.6f, -1.3f, up), 0, size, -PI / 2, 0, -14, mix(17, -1.5f, rot) + 12.3f * (1 - up), 5.0f, 0xFFFFFFFF);
        }
        /** He kneels and lays both hands on the ground, and the ground is a desert. The grave stones come up round it, then, in three heaves, the guard in sand armour. Three blows: right, left, both; at each the desert runs inwards. Then its work is done: it pours away from the helmet down and buries what lies there. */
        private static void grave(MagicMesh m, float t, float dur, float r) {
            float u = t - WIND_UP, spread = smooth(t / 42), end = u < 0 ? 0 : smooth((u - 34) / 22), gone = u < 0 ? 0 : smooth((u - dur + 14) / 13.5f), gx = 12f, up = 0.10f * smooth((t - 40) / 12) + 0.24f * ease((t - 60) / 9) + 0.30f * ease((t - 88) / 9) + 0.36f * ease((t - 118) / 11), rot = u < 0 ? 0 : smooth((u - 24) / 22); int n = m.some(40, 26), rows = 10;
            for (int j = 0; j <= rows; j++) for (int i = 0; i <= n; i++) {
                float a = i % n * TAU / n, f = j / (float) rows, q = mix(0.05f, Math.max(2.4f, r * spread) * (1 + 0.04f * sin(a * 5) + 0.03f * sin(a * 9 + 2)), (float) Math.pow(f, 0.95)), x = q * cos(a), z = q * sin(a), y = j == 0 || j == rows ? 0.02f : 0.10f + 0.34f * smooth((q - 2) / 8) * (0.5f + 0.5f * sin(q * 1.3f + 1.5f * sin(a * 2) + 0.03f * t)) + 0.10f * smooth((t - 60) / 80) * sin(a * 6 + q);
                float dx = x - gx, d = len(dx, 0, z), hill = up * 1.5f * smooth((5.2f - d) / 3.4f) + 1.7f * rot * smooth((5.5f - d) / 5) * (1 - 0.8f * gone); y += (j == 0 ? 0 : hill);
                if (u >= 0) for (int k = 0; k < 3; k++) { float w = u - 10 * k; if (w < 0 || w > 12) continue; float at = r * (1 - ease(w / 11)) + 2.2f, g = (q - at) / 1.2f; y += (j == rows || j < 2 ? 0 : 1.7f) * (float) Math.exp(-g * g) * (1 - w / 13) * smooth(w / 1.5f); }
                knot(x, y * (1 - 0.8f * gone), z, 0.09f * z, 0.09f * x + (u < 0 ? 0 : 0.012f * u)); wear(j == rows ? 0.25f : j == rows - 1 ? 0.8f : 1);
            }
            body(m, LOOSE, n + 1, 1, smooth(t / 6) * (1 - gone), 0);
            for (int k = 0; k < 11; k++) {                                              // the stones of the grave, half a ring open towards his back
                float a = (k - 5) * 0.52f, w = t - 18 - 7 * Math.abs(k - 5) - 3 * (k % 2), rise = ease(w / 12), q = r * 0.93f; if (w < 0 || Math.abs(a) < 0.3f) continue; float drop = u < 0 ? 0 : smooth((u - 22 - 1.3f * Math.abs(k - 5)) / 7), s = 0.8f + 0.35f * rnd(k, 40); PaintFigure.bend(6, 0.10f * sin(k * 3) + 0.10f * smooth(u / 4) + 1.45f * drop * drop, -a - PI / 2, 0);
                BLOCKS.part(m, 6, q * cos(a), mix(-4.4f * s, 0.05f, rise) - 0.6f * drop - 1.5f * gone, q * sin(a), 0.135f * s * (1 - 0.5f * gone)); if (rise > 0 && rise < 0.98f) spray(m, 5, 70 + k, q * cos(a), 0.3f, q * sin(a), w, 0.09f, 0.24f, 0.16f, 0.05f); }
            if (up > 0 && rot < 0.98f) { guard(m, t, u, gx, 0.165f, up, rot);
                float moving = smooth((t - 60) / 5) * (1 - smooth((t - 76) / 8)) + smooth((t - 88) / 5) * (1 - smooth((t - 104) / 8)) + smooth((t - 118) / 5) * (1 - smooth((t - 142) / 18)), shed = Math.min(1, 0.22f + moving), H = mix(-13.6f, -1.3f, up);
                for (int k = 0; k < 14; k++) { float z = -5.5f + 11f * k / 13f, top = H + (Math.abs(z) < 1.6f ? 8.9f : Math.abs(z) < 2.9f ? 6.6f : 7.4f), x = gx - 2.1f + 0.6f * (k % 2); if (u > 24) { top = Math.min(top, 14 * (1 - rot)); shed = 1; } if (top > 1.2f) pour(m, x, top, z, Math.max(0.6f, top - 5.5f), -0.5f, 0, 0.32f + 0.22f * rnd(k, 41), shed * (0.5f + 0.35f * sin(t * 0.13f + k * 2)), t, k); } }
            if (rot > 0.02f && rot < 0.9f) { float top = mix(17, -1.5f, rot) - 1.3f - 3.2f; if (top < 5.6f && top > 0.5f) { for (int j = 0; j <= 3; j++) for (int i = 0; i <= 14; i++) { float a = i % 14 * TAU / 14, f = j / 3f, q = (top > 4 ? 2.0f : 2.4f) * f; knot(gx - 0.9f + 0.75f * q * cos(a), top + 0.75f * (1 - f * f) + 0.1f * sin(a * 3), 1.5f * q * sin(a), i / 7f, 0.2f * f - 0.03f * u); if (j == 3) wear(0.6f); } body(m, LOOSE, 15, 1, 1, 0); } } // where it is gone the sand lies heaped in it, it is not hollow
            for (int h = 0; h < 3; h++) { float w = t - (h == 0 ? 60 : h == 1 ? 88 : 118); if (w > 0 && w < 16) { spray(m, 14, 90 + 5 * h, gx - 1.5f, 0.8f, 0, w, 0.30f, 0.46f, 0.32f, 0.3f); for (int i = 0; i < 7; i++) { float a = i * 2.4f + h, v = 0.16f + 0.16f * rnd(i, 42), y = 0.8f + (0.5f + 0.25f * rnd(i, 43)) * w - 0.045f * w * w; if (y > 0.2f) block(m, gx - 1 + (2.5f + v * w) * cos(a), y, (3 + v * w) * sin(a), 0.5f + 0.5f * rnd(i, 44), w * 0.4f + i, i % 6); } } }
            if (u >= 0) for (int k = 0; k < 3; k++) for (int side = -1; side <= 1; side += 2) { if (k == 0 && side > 0 || k == 1 && side < 0) continue; float w = u - 10 * k, hx = 4.0f, hz = side * (k == 2 ? 3.3f : 3.9f); if (w < 0 || w > 18) continue;
                spray(m, 12, 110 + 7 * k + side, hx, 0.5f, hz, w, 0.30f, 0.44f, 0.26f, 0.2f); for (int i = 0; i < 8; i++) { float a = i * 2.4f + k, v = 0.16f + 0.18f * rnd(i + k * 9, 45), q = Math.min(w, 12), y = Math.max(0.35f, 0.5f + (0.42f + 0.3f * rnd(i + k * 5, 46)) * w - 0.05f * w * w); block(m, hx + (1.2f + v * q) * cos(a), y, hz + (1.2f + v * q) * sin(a), (0.35f + 0.5f * rnd(i, 47)) * (1 - smooth((w - 13) / 5)), q * 0.5f + i, i % 6); }
                for (int i = 0; i < 5; i++) { float a = i * 1.26f + k, g = w / 14; if (g < 1) dust(m, hx + (1.3f + 1.6f * g) * cos(a), 0.7f + 0.5f * g, hz + (1.3f + 1.6f * g) * sin(a), 0.7f + 0.6f * g, i * 0.4f + g * 0.3f, 0.30f * sin(PI * clamp(g + 0.15f))); } }
            if (u < 0 && t > 100) for (int i = 0; i < 18; i++) { float a = i * 2.39996f, g = frac(t * 0.018f + rnd(i, 48)), q = r * (1 - 0.8f * g), y = 0.55f + 0.2f * sin(i * 3), ca = cos(a), sa = sin(a), e = 0.55f * sin(PI * g) * smooth((t - 100) / 20); m.point((q + 1.6f) * ca, y, (q + 1.6f) * sa, 0.05f, alpha(tone(0.6f), 0)); m.point((q + 0.6f) * ca, y + 0.06f, (q + 0.6f) * sa, 0.17f, alpha(tone(0.75f), e)); m.point(q * ca, y, q * sa, 0.08f, alpha(tone(0.85f), e)); m.ribbon(GRAIN, false, 0.5f, i * 0.3f); } // it already pulls
            if (first) { float w = u < 0 ? smooth(t / 20) * (0.7f + 0.3f * smooth((t - 60) / 60)) : 1 - smooth((u - 30) / 10); for (int k = 0; k < 10; k++) { float s = k % 2 * 2 - 1; pour(m, 1.9f + 0.2f * (k % 3), 0.95f - 0.07f * (k % 4), s * (1.05f + 0.035f * k), 0.2f, -0.05f, 0.05f * s, 0.10f, 0.6f * w, t, k); } }
        }
        /** The Ultimate: its wind-up is as long as the server says, the release lies behind it. */
        static void ultimate(MagicMesh m, float t, float dur, float r) { eyes(m, 0); if (dur > 90) grave(m, t * WIND_UP / dur, 60, r); else grave(m, WIND_UP + t, dur, r); }
    }
}
