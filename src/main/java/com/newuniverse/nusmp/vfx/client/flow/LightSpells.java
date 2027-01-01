package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Light Magic: Patry's wall of hanging swords that all fall forward at once, and what every page of light is made of. His other pages are in {@link LightPatry}, the common ones in {@link LightPlain}, Lumiere's lamps in {@link LightLamps}. */
final class LightSpells extends MagicArt {
    /** The first is drawn here; then come LightPatry's, LightPlain's and LightLamps's. */
    static final String[] PAGES = {"storm_of_light_imperial_swords", "judgment", "divine_punishment", "arrows_of_judgment", "bright_judgment_whip", "healing_ray", "heaven_splitting_flash", "quintet_sword_of_judgment",
        "light_speed", "photon_lance", "radiant_flare", "radiant_ward", "dawn_beam", "ultimate_light", "lamp_of_avior", "avior_lamp", "protecting_light"};
    private static final int PATRY = 1, PLAIN_LIGHT = 8, LAMPS = 14;
    /** The tick each strikes; the later ones brighten the ground there ({@link #cast}). */
    private static final float[] HITS = {20, 7.1f, 14, -1, 5.2f, -1, 8.8f, 16.2f, -1, -1, 1, -1, 1, -1, 26, -1, -1};
    private final LightPatry patry = new LightPatry();
    private final LightPlain plain = new LightPlain();
    private final LightLamps lamps = new LightLamps();
    @Override float blow(int spell, float dur) { return HITS[spell]; }
    static final int WHITE = 0xFFFFFFFF, HOT = 0xFFFFFDF2, LEMON = 0xFFFFF3CF, GOLD = 0xFFE9B43C, AMBER = 0xFFD8B25A, EMBER = 0xFFD39A26, INK = 0xFF05040A, SOOT = 0xFF1A1620, SKY = 0xFFFFF3CF, ROYAL = 0xFFE9B43C, DUST = 0xFFD9CEB8, MUD = 0xFFB5A68E, VIOLET = 0xFF8A5CF0;
    /** The light of the owner's yes: the values of HqSword (WHITE, PALE, GOLD, DEEP, GLOW). */
    /** Not a colour but the soft light round a thing: a band asked for in it is drawn wide, faint and without an edge. */
    static final int GLOW = 0xFFFFE6AE;
    static final float TAU = 6.2832f, PI = 3.1416f;
    /** How high the ground lies in the frame of the part that is drawn: under a hand, on the ground itself, under the middle of a body. */
    static float G = -1.47f;
    /** The same strokes in black light belong to the Demon Light book, whose drawings are not built in yet. */
    static final boolean dark = false;
    static final int KIT = picture("magic_kit_light");
    static final PaintFigure VERDICT = new PaintFigure("light_verdict", KIT), PLAIN = new PaintFigure("light_verdict_s", KIT), BLACK = new PaintFigure("light_black", KIT), CLOD = new PaintFigure("light_clod", KIT);
    static final float[] SEE = new float[10];
    @Override String[] pages() { return PAGES; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        G = -1.47f;
        if (spell == 0) conviction(m, t, dur, len, p / 1.5f); else if (spell < PLAIN_LIGHT) patry.cast(m, spell - PATRY, t, dur, len, p); else if (spell < LAMPS) plain.cast(m, spell - PLAIN_LIGHT, t, dur, len, p); else lamps.cast(m, spell - LAMPS, t, dur, len, p);
        float e = t - HITS[spell]; if (spell < PLAIN_LIGHT && HITS[spell] > 0 && e > 0 && e < 14) LightPlain.pool(m, len, 0, 5.5f * ease(e / 2), 0.55f * (1 - smooth(e / 14)));      // where it strikes the ground lies in light
        return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        return spell < PLAIN_LIGHT ? spell >= PATRY && patry.zone(m, spell - PATRY, t, dur, r) : spell < LAMPS ? plain.zone(m, spell - PLAIN_LIGHT, t, dur, r) : lamps.zone(m, spell - LAMPS, t, dur, r);
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        return spell < PLAIN_LIGHT ? spell >= PATRY && patry.burst(m, spell - PATRY, t, dur, p) : spell < LAMPS ? plain.burst(m, spell - PLAIN_LIGHT, t, dur, p) : lamps.burst(m, spell - LAMPS, t, dur, p);
    }

    // ------------------------------------------------------------------ what all three are made of
    /** A sword with its guard at x, y, z that points along dx, dy, dz (length 1). */
    static void sword(MagicMesh m, PaintFigure f, float x, float y, float z, float dx, float dy, float dz, float size, float roll, float from, float to, float soft) {
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, roll); f.draw(m, x, y, z, size, (float) Math.atan2(dx, dz), -(float) Math.asin(Math.max(-1, Math.min(1, dy))), from, to, soft, WHITE);
    }
    /** A plain line of one colour that comes to a point at both ends; it burns away from {@code f0} on. */
    static void line(MagicMesh m, boolean light, float x0, float y0, float z0, float x1, float y1, float z1, float f0, float half, int from, int to, int n) {
        if (!light) { for (int i = 0; i <= n; i++) { float f = mix(f0, 1, i / (float) n); PX[i] = mix(x0, x1, f); PY[i] = mix(y0, y1, f); PZ[i] = mix(z0, z1, f); PW[i] = half * (float) Math.pow(sin(PI * (0.01f + 0.98f * i / n)), 0.6f); } hard(m, n + 1, from, to); return; }
        for (int i = 0; i <= n; i++) { float f = mix(f0, 1, i / (float) n), w = (float) Math.pow(sin(PI * (0.03f + 0.94f * i / n)), 0.6f); m.point(mix(x0, x1, f), mix(y0, y1, f), mix(z0, z1, f), half * w, blend(from, to, f)); }
        m.ribbon(SOFT, light, 0, 0.5f);
    }
    static final float[] PX = new float[32], PY = new float[32], PZ = new float[32], PW = new float[32];
    /** The band through the first {@code n} points of P with edges like cut paper, turned to the eye. */
    static void hard(MagicMesh m, int n, int from, int to) {
        if (from == GLOW) { for (int i = 0; i < n; i++) m.point(PX[i], PY[i], PZ[i], PW[i] * 1.6f, alpha(GLOW, 0.24f)); m.ribbon(SOFT, true, 0, 0.5f); return; }
        float X = m.eye(0), Y = m.eye(1), Z = m.eye(2);
        for (int i = 0; i < n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1); float ux = PX[b] - PX[a], uy = PY[b] - PY[a], uz = PZ[b] - PZ[a], vx = X - PX[i], vy = Y - PY[i], vz = Z - PZ[i], sx = uy * vz - uz * vy, sy = uz * vx - ux * vz, sz = ux * vy - uy * vx, l = PW[i] / Math.max(1e-4f, (float) Math.sqrt(sx * sx + sy * sy + sz * sz)); int c = blend(from, to, i / (n - 1f));
            m.node(PX[i] - sx * l, PY[i] - sy * l, PZ[i] - sz * l, .5f, .5f, c); m.node(PX[i] + sx * l, PY[i] + sy * l, PZ[i] + sz * l, .5f, .5f, c);
        }
        m.net(SOFT, false, 2);
    }
    static final float[] ACROSS = {-1, -0.88f, -0.72f, 0.72f, 0.88f, 1}, SHINE = {-2.3f, -1.45f, -1, -0.99f, 0.99f, 1, 1.45f, 2.3f}, SOFTLY = {0, 0.12f, 0.38f, 0, 0, 0.38f, 0.12f, 0}; static final int[] LIT = {GOLD, 0xFFF6D47E, WHITE, WHITE, 0xFFF6D47E, GOLD};
    /** Light itself, through the first {@code n} points of P: a clean white body, a thin gold edge, a soft shine that ends soon; {@code fine} thin rays run inside it. */
    static void beam(MagicMesh m, int n, float t, int fine, float left) {
        for (int r = -2; r < fine; r++) {
            float off = r < 0 ? 0 : mix(-0.66f, 0.66f, frac(rnd(r, 27) + t * 0.021f * (r % 2 == 0 ? 1 : -1))), thin = 0.012f + 0.022f * rnd(r + 2, 28);
            for (int i = 0; i < n; i++) {
                int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1); float ux = PX[b] - PX[a], uy = PY[b] - PY[a], uz = PZ[b] - PZ[a], vx = m.eye(0) - PX[i], vy = m.eye(1) - PY[i], vz = m.eye(2) - PZ[i], sx = uy * vz - uz * vy, sy = uz * vx - ux * vz, sz = ux * vy - uy * vx, l = PW[i] / Math.max(1e-4f, (float) Math.sqrt(sx * sx + sy * sy + sz * sz));
                if (r == -2) for (int k = 0; k < 8; k++) m.node(PX[i] + sx * l * SHINE[k], PY[i] + sy * l * SHINE[k], PZ[i] + sz * l * SHINE[k], .5f, .5f, alpha(GLOW, SOFTLY[k] * left));
                else if (r < 0) for (int k = 0; k < 6; k++) m.node(PX[i] + sx * l * ACROSS[k], PY[i] + sy * l * ACROSS[k], PZ[i] + sz * l * ACROSS[k], .5f, .5f, alpha(LIT[k], left));
                else for (int k = -1; k <= 1; k += 2) { float d = (off + k * thin) * l; m.node(PX[i] + sx * d, PY[i] + sy * d, PZ[i] + sz * d, .5f, .5f, alpha(0xFFFFDC8C, left * (i == 0 || i == n - 1 ? 0 : 0.35f + 0.45f * rnd(i + r * 9 + (int) (t * 1.2f) * 5, 29)))); }
            }
            m.net(SOFT, r == -2, r == -2 ? 8 : r < 0 ? 6 : 2);
        }
    }
    /** A splinter of hard light: a sharp four-cornered flake with a dark rim. */
    static void chip(MagicMesh m, float x, float y, float z, float s, float a, int i, int body, int rim) {
        float ux = 0.7f * sin(a), uy = cos(a * 0.8f + i), uz = 0.8f * sin(a * 0.7f + 1), vx = cos(a), vy = 0.4f * sin(a + i), vz = 0.9f * cos(a * 0.6f + i);
        for (int o = 0; o < 2; o++) { float b = o == 0 ? s * 1.22f : s; int c = o == 0 ? rim : body; m.node(x - ux * b, y - uy * b, z - uz * b, .5f, .5f, c); m.node(x + vx * b * .5f, y + vy * b * .5f, z + vz * b * .5f, .5f, .5f, c); m.node(x - vx * b * .35f, y - vy * b * .35f, z - vz * b * .35f, .5f, .5f, c); m.node(x + ux * b, y + uy * b, z + uz * b, .5f, .5f, c); m.net(SOFT, false, 2); }
    }
    static void dust(MagicMesh m, float x, float y, float z, float half, int i, float left) { m.sprite(SMOKE, false, x, y, z, half, i * 1.7f, alpha(blend(DUST, MUD, rnd(i, 9)), left)); }

    /** The light stands behind him: the ground in front of him is lit in soft rays. */
    static void shade(MagicMesh m, float on, float far, int lit) {
        if (on <= 0.02f || Math.abs(m.eye(0)) < 1 && Math.abs(m.eye(2)) < 1) return;
        for (int s = -1; s <= 1; s += 2) {                                         // the lit ground, open where the shadow lies
            for (int i = 0; i <= 13; i++) for (int j = 0; j <= 3; j++) { float a = 2.95f * i / 13, r = (0.25f + (far * (0.75f + 0.6f * rnd(i, s + 5))) * j / 3f); m.node(cos(a) * r, G, s * sin(a) * r, 0.5f, 0.5f, alpha(LEMON, 0.6f * on * (j == 3 ? 0 : (i % 2 == 0 ? 0.34f : 0.12f) * (1 - 0.3f * j)))); }
            m.net(SOFT, true, 4);
        }
    }

    /** Wedges driven outward from the hit like the lines of a brush: ink, colour, white. {@code e} 0..1; they are there at once and close to threads. */
    static void wedges(MagicMesh m, float x, float y, float z, float r, float e, int n, int ink, int body, int heart, int salt) {
        if (e <= 0 || e >= 1) return;
        m.facing(x, y, z, SEE); float open = ease(e * 5), shut = 1 - smooth((e - 0.15f) / 0.85f);
        for (int o = 1; o < 3; o++) for (int i = 0; i < n; i++) {
            float a = TAU * (i + 0.8f * rnd(i, salt)) / n, big = rnd(i, salt + 1), far = r * (0.35f + 0.95f * big * big + (i % 5 == 0 ? 0.35f : 0)) * open * (o == 0 ? 1.12f : o == 1 ? 1 : 0.90f), in = r * (0.05f + 0.75f * smooth((e - 0.2f) / 0.8f)) * (0.6f + 0.6f * rnd(i, salt + 2)), wide = (0.05f + 0.10f * rnd(i, salt + 3)) * r * shut * (o == 0 ? 1.35f : o == 1 ? 0.7f : 0.46f);
            if (in >= far) continue;
            float up = sin(a), side = cos(a), c = -side, mid = mix(in, far, 0.35f); int col = o == 0 ? ink : o == 1 ? body : heart;
            float lift = 0.02f * o;
            corner(m, x, y, z, side * in, up * in, lift, col); corner(m, x, y, z, side * mid - up * wide, up * mid + side * wide, lift, col); corner(m, x, y, z, side * mid + up * wide, up * mid + c * wide, lift, col); corner(m, x, y, z, side * far, up * far, lift, col); m.net(SOFT, false, 2);
        }
    }
    /** One stroke of a brush as wide as a house, across the hit: many dry strands, ink, colour and white; it is drawn in one tick and thins out from where it began. */
    static void stroke(MagicMesh m, float x, float y, float z, float a, float far, float fat, float e, int n, int ink, int body, int heart, int salt) {
        if (e <= 0 || e >= 1) return;
        m.facing(x, y, z, SEE); float open = ease(e * 7), shut = smooth((e - 0.18f) / 0.82f), u = cos(a), v = sin(a);
        for (int o = 0; o < 3; o++) for (int i = 0; i < n; i++) {
            float d = ((i + rnd(i, salt)) / n - 0.5f) * 2, mid = 1 - d * d, from = -far * (0.55f + 0.45f * rnd(i, salt + 1)) * (0.45f + 0.55f * mid), to = far * (0.55f + 0.45f * rnd(i, salt + 2)) * (0.45f + 0.55f * mid); to = mix(from, to, open); from = mix(from, to, shut * (0.6f + 0.4f * rnd(i, salt + 3)));
            if (to - from < 0.1f || o == 0 && i % 2 == 1) continue;
            float w = fat * (0.10f + 0.22f * rnd(i, salt + 4)) * (1 - 0.8f * shut) * (o == 0 ? 1.6f : o == 1 ? 0.8f : 0.60f), off = d * fat * (1 + 0.8f * shut);
            for (int q = 0; q <= 5; q++) { float f = q / 5f, l = mix(from, to, f), b = off + 0.10f * fat * sin(l * 0.8f + i), h = y + SEE[7] * (l * v + b * u); PX[q] = x + SEE[3] * (l * u - b * v) + SEE[6] * (l * v + b * u) + SEE[0] * 0.1f * o; PY[q] = Math.max(G + 0.03f, h); PZ[q] = z + SEE[5] * (l * u - b * v) + SEE[8] * (l * v + b * u) + SEE[2] * 0.1f * o; PW[q] = h < G ? 0 : w * (float) Math.pow(sin(PI * (0.01f + 0.98f * f)), 0.7f) * (0.7f + 0.6f * rnd(i * 6 + q, salt + 5)); }
            hard(m, 6, o == 0 ? ink : o == 1 ? body : heart, o == 0 ? ink : o == 1 ? body : heart);
        }
    }
    /** The slash of light where something struck: long pointed strands side by side, white with a gold edge, drawn in a moment; they go out from where they began. {@code e} 0..1. */
    static void rough(MagicMesh m, float x, float y, float z, float a, float far, float fat, float e, int n, int ink, int body, int heart, int salt) {
        if (e <= 0 || e >= 1) return;
        m.facing(x, y, z, SEE); float open = ease(e * 8), dry = smooth((e - 0.12f) / 0.88f), u = cos(a), v = sin(a);
        for (int o = 0; o < 3; o++) for (int i = 0; i < n; i++) {
            if (o == 0 && i % 2 == 1) continue;
            float d = ((i + 0.5f) / n - 0.5f) * (n < 4 ? 1.0f : 2), at = -far * (0.62f + 0.38f * rnd(i, salt)), end = far * (0.62f + 0.38f * rnd(i, salt + 1)), slim = 1 - 0.75f * Math.min(1, d * d), w = fat / n * (1.5f + 0.8f * rnd(i, salt + 2)) * (o == 0 ? 1.7f : o == 1 ? 1 : 0.74f) * (1 - 0.6f * dry); at *= slim; end *= slim; end = mix(at, end, open);
            float f0 = mix(at, end, clamp(dry * 1.7f - 0.7f * rnd(i, salt + 4))); if (end - f0 < 0.12f) continue;   // it goes out from where it began
            for (int q = 0; q <= 8; q++) { float f = q / 8f, l = mix(f0, end, f), b = d * fat * (0.8f + 0.5f * rnd(i, salt + 8)) + 0.035f * fat * l * l / far, h = y + l * v + b * u; PX[q] = x + SEE[3] * (l * u - b * v) + SEE[0] * 0.05f * o; PY[q] = Math.max(G + 0.03f, h); PZ[q] = z + SEE[5] * (l * u - b * v) + SEE[2] * 0.05f * o; PW[q] = h < G ? 0 : 1.2f * w * (float) Math.pow(sin(PI * (0.01f + 0.98f * f)), 0.8f); }
            hard(m, 9, o == 0 ? ink : o == 1 ? body : heart, o == 0 ? ink : o == 1 ? body : heart);
        }
    }
    /** The blow itself, the same for every strike of light: a white flash, a ring of white with a gold edge that races off over the ground, long thin rays, and blocks of the ground thrown up. */
    static void boom(MagicMesh m, float x, float y, float z, float r, float e, int salt) {
        if (e <= 0 || e >= 14) return; float f = ease(e / 3.2f), left = 1 - smooth((e - 0.5f) / 4.5f), spark = 1 - smooth(e / 2.6f);
        if (left > 0) {
            for (int o = 0; o < 2; o++) { float w = r * 0.17f * left * (o == 0 ? 1 : 0.72f), R = r * (0.25f + 1.35f * f); for (int i = 0; i <= 28; i++) { float a = TAU * i / 28; for (int c = -1; c <= 1; c += 2) m.node(x + cos(a) * (R + c * w), G + 0.05f + 0.01f * o, z + sin(a) * (R + c * w), .5f, .5f, o == 0 ? GOLD : WHITE); } m.net(SOFT, false, 2); }
            m.facing(x, y, z, SEE); for (int i = 0; i < 16; i++) { float a = TAU * (i + 0.7f * rnd(i, salt)) / 16, l = r * (0.7f + 1.5f * rnd(i, salt + 1)), in = l * 0.8f * ease(e / 5), C = cos(a), S = Math.max(sin(a), (G - y) / l); m.streak(SOFT, true, x + SEE[3] * C * in, y + S * in, z + SEE[5] * C * in, SEE[3] * C * (l - in), S * (l - in), SEE[5] * C * (l - in), r * 0.045f * left, alpha(WHITE, left), alpha(GLOW, 0)); }
            if (spark > 0) { m.sprite(SOFT, true, x, y, z, r * (0.9f + 0.5f * f), 0, alpha(GLOW, 0.8f * spark)); m.sprite(SOFT, true, x, y, z, r * 0.55f, 0, alpha(WHITE, spark)); }
        }
        for (int i = 0, n = m.some(7, 3); i < n; i++) { float q = e / (9 + 5 * rnd(i, salt + 2)), a = TAU * (i + rnd(i, salt + 3)) / n, h = G + r * (0.9f + 0.9f * rnd(i, salt + 4)) * 4 * q * (1 - q), d = r * (0.2f + 1.1f * q); if (q >= 1) continue; PaintFigure.rest(); PaintFigure.bend(i % 3, 5 * q * rnd(i, salt + 5), i, 6 * q); clod(m, i % 3, x + cos(a) * d, Math.max(G + 0.1f, h), z + sin(a) * d, 0.022f * (float) Math.sqrt(r) * (1 - smooth(q * 4 - 3))); }
    }
    /** A scar in the ground from one place to another: torn black, embers in it that go out, turf heaved up along it. */
    static void scar(MagicMesh m, float x0, float z0, float x1, float z1, float w, float e, float left, int slabs, int fire, int salt) {
        if (e <= 0 || left <= 0) return; float run = ease(e / 2.5f), dx = x1 - x0, dz = z1 - z0, l = (float) Math.sqrt(dx * dx + dz * dz), ux = dx / l, uz = dz / l, cool = clamp((e - 2) / 15);
        for (int o = 1; o < 3; o++) { for (int i = 0; i <= 12; i++) { float f = i / 12f * run, k = w * (o == 1 ? 0.40f : 0.26f) * (float) Math.pow(sin(PI * (0.03f + 0.94f * i / 12f)), 0.5f), j = w * 0.18f * (rnd(i, salt) - 0.5f); for (int c = -1; c <= 1; c += 2) { float b = j + c * k * (0.9f + 0.2f * rnd(i * 2 + c, salt + 1)); m.node(x0 + dx * f - uz * b, G + 0.012f * (o + 1), z0 + dz * f + ux * b, .5f, .5f, alpha(o == 1 ? fire : HOT, left * (1 - 0.9f * cool))); } } m.net(SOFT, false, 2); }
        for (int i = 0; i < slabs; i++) {
            float f = clamp((i + 0.9f * rnd(i, salt + 5)) / slabs * 0.9f + 0.05f), q = (e - 2.5f * f) / 2.6f; if (q <= 0) continue; float side = rnd(i, salt + 6) < 0.5f ? 1 : -1, sw = 0.16f + 0.55f * rnd(i, salt + 7) * rnd(i, salt + 8), tilt = (0.15f + 0.9f * rnd(i, salt + 9)) * (ease(q) + 0.35f * sin(PI * clamp(q))), off = side * (0.10f + 0.4f * rnd(i, salt + 10));
            turn = (float) Math.atan2(uz, ux) + 1.2f * (rnd(i, salt + 11) - 0.5f); slab(m, x0 + dx * f - uz * off, z0 + dz * f + ux * off, side, 0.14f + 0.34f * rnd(i, salt + 12), sw, tilt, i + salt, left);
        }
    }
    /** A slab of turf as big as a block, thrown up by its inner edge: hinge at {@code z0}, small squares of green on top, earth below. */
    static void slab(MagicMesh m, float x, float z0, float side, float l, float w, float tilt, int i, float left) {
        float c = cos(tilt), s = sin(tilt), th = 0.30f * w + 0.10f, y0 = -1.47f;
        for (int a = 0; a < 2; a++) for (int b = 0; b < 2; b++) { quad(m, x, z0, side, l, c, s, y0, a - 1, a, w * b / 2, w * (b + 1) / 2, 0, 0, alpha(blend(0xFF2C4419, 0xFF5C8236, rnd(i * 4 + a * 2 + b, 85)), left)); }
        quad(m, x, z0, side, l, c, s, y0, -1, 1, w, w, 0, -0.3f * th, alpha(0xFF46682A, left)); quad(m, x, z0, side, l, c, s, y0, -1, 1, w, w, -0.3f * th, -th, alpha(blend(0xFF3A2718, 0xFF5C412B, rnd(i, 86)), left));
        for (int a = -1; a <= 1; a += 2) quad(m, x, z0, side, l, c, s, y0, a, a, 0, w, 0, -th, alpha(0xFF3A2718, left));
    }
    static float turn;
    static void quad(MagicMesh m, float x, float z0, float side, float l, float c, float s, float y0, float a0, float a1, float w0, float w1, float h0, float h1, int k) {
        boolean end = a0 == a1, face = w0 == w1;
        for (int q = 0; q < 4; q++) { float a = end ? a0 : (q & 1) == 0 ? a0 : a1, w = face ? w0 : end ? ((q & 1) == 0 ? w0 : w1) : ((q & 2) == 0 ? w0 : w1), h = h0 == h1 ? h0 : (q & 2) == 0 ? h0 : h1; float u = a * l, v = -side * (w * c - h * s), C = cos(turn), S = sin(turn); m.node(x + u * C - v * S, y0 + w * s + h * c, z0 + u * S + v * C, 0.5f, 0.5f, k); }
        m.net(SOFT, false, 2);
    }

    /** The air round a blade glows: tight along its edges, a hard thread of light out of its point and its grip, and it flickers in fine lines. */
    static void burn(MagicMesh m, float x, float y, float z, float X, float Y, float Z, float tip, float half, float t, int k, int near, int far, float left) {
        if (left <= 0.02f) return;
        float flick = 0.85f + 0.15f * sin(t * 2.1f + k * 1.7f);
        for (int o = 0; o < 2; o++) { for (int q = 0; q <= 5; q++) { float f = -0.14f + 1.30f * q / 5f, w = (float) Math.pow(sin(PI * (0.04f + 0.92f * q / 5f)), 0.5f); m.point(x + X * tip * f, y + Y * tip * f, z + Z * tip * f, half * w * (o == 0 ? 1.15f : 0.55f), alpha(o == 0 ? far : near, left * flick * (o == 0 ? 0.30f : 0.40f))); } m.ribbon(SOFT, true, 0, 0.5f); }
        for (int i = 0; i < 2; i++) { float f = frac(t * 0.13f + rnd(k, 17 + i)), a = t * 0.3f + k + i * 3, u = half * (0.35f + 0.9f * f); m.streak(SOFT, true, x + X * tip * f + sin(a) * u, y + Y * tip * f + cos(a) * u, z + Z * tip * f + cos(a) * u, X * 0.5f, Y * 0.5f, Z * 0.5f, half * 0.07f, alpha(near, 0), alpha(HOT, left * (1 - f))); }
        m.streak(SOFT, true, x + X * tip * 0.7f, y + Y * tip * 0.7f, z + Z * tip * 0.7f, X * tip * 0.75f, Y * tip * 0.75f, Z * tip * 0.75f, half * 0.10f, alpha(HOT, left), alpha(near, 0));
    }
    /** A point of the picture that faces you, but never under the ground. */
    static void corner(MagicMesh m, float x, float y, float z, float a, float b, float lift, int c) { m.node(x + SEE[3] * a + SEE[6] * b + SEE[0] * lift, Math.max(G + 0.02f, y + SEE[7] * b + SEE[1] * lift), z + SEE[5] * a + SEE[8] * b + SEE[2] * lift, 0.5f, 0.5f, c); }

    /** Cracks in the ground round a place, white-hot first, cooling to embers. */
    static void cracks(MagicMesh m, float x, float z, float r, float grow, float cool, int n, int hot, int cold, int salt) {
        if (cool >= 1) return;
        for (int o = 0; o < 3; o++) for (int i = 0; i < n; i++) {
            if (o == 0 && cold == EMBER) continue; float a = TAU * (i + 0.7f * rnd(i, salt)) / n, far = r * (0.45f + 0.75f * rnd(i, salt + 1)) * grow, X = x, Z = z;
            for (int q = 0; q <= 5; q++) { float f = q / 5f, w = (o == 0 ? 0.20f : o == 1 ? 0.085f : 0.055f) * (1 - f) * (0.6f + 0.8f * rnd(i * 6 + q, salt + 2)) * (o == 2 ? 1 - cool : 1); m.node(X - sin(a) * w, G + 0.012f * (o + 1), Z + cos(a) * w, 0.5f, 0.5f, alpha(o == 0 ? INK : o == 1 ? blend(hot, cold, cool * 1.4f + 0.4f * f) : WHITE, 1 - smooth(cool * 1.6f - 0.6f))); m.node(X + sin(a) * w, G + 0.012f * (o + 1), Z - cos(a) * w, 0.5f, 0.5f, alpha(o == 0 ? INK : o == 1 ? blend(hot, cold, cool * 1.4f + 0.4f * f) : WHITE, 1 - smooth(cool * 1.6f - 0.6f))); float b = a + (rnd(i * 6 + q, salt + 3) - 0.5f) * 1.5f; X += cos(b) * far / 5; Z += sin(b) * far / 5; }
            m.net(SOFT, false, 2);
        }
    }

    // ------------------------------------------------------------------ Light Sword of Conviction (Patry): blades hang over him like a verdict, row after row, tremble, and fall forward all at once
    static final int ROWS = 24;
    static final float SENT = 17, LAST = 28.5f, FLY = 3.1f;
    static float hx, hy, hz, ex, ey, ez, dx, dy, dz, way;
    /** Where sword k hangs, and where it goes: every third through the one who is aimed at, the others into the ground round him. */
    static void place(int k, float len) {
        int row = k / 8, i = k % 8 / 2, s = k % 2 == 0 ? 1 : -1;
        hx = -0.6f + 1.15f * i + 0.55f * i * i + 0.45f * row + 0.3f * rnd(k, 1); hy = 1.6f + 1.0f * row + 0.22f * i + 0.35f * (rnd(k, 2) - 0.5f); hz = s * (1.5f + 0.95f * i + 0.45f * row + 0.25f * rnd(k, 3));
        if (k % 3 == 0) { ex = len - 0.3f; ey = 0.55f * (rnd(k, 4) - 0.6f); ez = 0.5f * (rnd(k, 5) - 0.5f); } else { float a = TAU * rnd(k, 6), r = 0.8f + 1.9f * rnd(k, 7); ex = len + cos(a) * r; ey = G; ez = sin(a) * r; }
        aim();
    }
    static void aim() { dx = ex - hx; dy = ey - hy; dz = ez - hz; way = (float) Math.sqrt(dx * dx + dy * dy + dz * dz); dx /= way; dy /= way; dz /= way; }

    static void conviction(MagicMesh m, float t, float dur, float len, float p) {
        float size = 0.052f, tip = 45 * size, gone = smooth((t - 0.76f * dur) / (0.22f * dur));
        shade(m, smooth(t / 9) * (1 - smooth((t - 22) / 8)), 7.5f, GOLD);
        for (int k = 0; k < ROWS; k++) {
            place(k, len);
            float born = 0.4f + 3.2f * (k / 8) + 0.45f * (k % 8 / 2) + 0.8f * rnd(k, 11), go = SENT + 9.5f * rnd(k, 12), k0 = clamp((t - go) / FLY), land = t - go - FLY;
            if (t < born) continue;
            float in = ease((t - born) / 2.6f), turn = smooth((t - 12.4f - 1.6f * rnd(k, 13)) / 2.2f), pull = 0.55f * smooth((t - go + 1.8f) / 1.6f) * (1 - k0), shiver = 0.012f + 0.035f * smooth((t - 14) / 3) * (1 - k0);
            float a = mix(-PI / 2, (float) Math.asin(dy), turn + 0.10f * sin(PI * turn)), h = (float) Math.sqrt(dx * dx + dz * dz), X = cos(a) * dx / h, Y = sin(a), Z = cos(a) * dz / h, fly = k0 * k0 * 0.35f + k0 * 0.65f;
            float over = k % 3 == 0 ? 0 : 0.85f, run = (way - tip + over) * fly - pull, x = hx + dx * run + shiver * sin(t * 9 + k * 5), y = hy + dy * run + shiver * sin(t * 7.3f + k * 3), z = hz + dz * run + shiver * sin(t * 8.1f + k);
            boolean through = k % 3 == 0 && land > 0;
            if (k % 3 != 0 && k0 > 0.35f) { float g = smooth((k0 - 0.35f) / 0.65f), b = mix(Y, -0.80f - 0.12f * rnd(k, 16), g), c = (float) Math.sqrt(1 - b * b) / h; X = dx * c; Y = b; Z = dz * c; x = mix(x, ex - X * (tip - 0.85f), g); y = mix(y, ey - Y * (tip - 0.85f), g); z = mix(z, ez - Z * (tip - 0.85f), g); }   // it dives at the end, so that it stands in the ground
            if (!through && gone < 1) {
                float burnt = land > 0 ? clamp((t - 0.70f * dur - 5 * rnd(k, 14)) / 7) : 0, top = land > 0 ? mix(1.1f, -tip - 0.2f, burnt) : 99;       // stuck, it burns down from the grip
                if (burnt < 1) sword(m, k < 0 ? VERDICT : PLAIN, x, y, z, X, Y, Z, size, 0.25f * (rnd(k, 15) - 0.5f), turn > 0 ? -99 : mix(0.7f, -tip - 0.3f, in), top, 0.22f);
                if (burnt > 0 && burnt < 1) for (int i = 0; i < 3; i++) { float q = frac(t * 0.13f + i / 3f), f = burnt * 0.9f; m.streak(SPARK, true, x + X * tip * f, y + Y * tip * f + 1.3f * q, z + Z * tip * f + 0.3f * sin(i * 3 + t), 0, 0.35f, 0, 0.05f, alpha(AMBER, 0), alpha(LEMON, 1 - q)); }
                burn(m, x, y, z, X, Y, Z, tip, 0.44f, t, k, LEMON, GOLD, (land > 0 ? 0.6f * (1 - burnt) : 0.95f) * smooth(in * 3 - 2)); float shine = land > 0 ? 0.45f * (1 - burnt) : 0.85f * in; m.halo(x + X * tip * 0.45f, y + Y * tip * 0.45f, z + Z * tip * 0.45f, 0.4f, 1.05f, alpha(AMBER, 0.55f * shine));
            }
            if (in < 1) { line(m, true, hx, hy + 2.4f * (1 - in), hz, hx, hy - (tip + 0.2f) * in, hz, 0, 0.05f * (1 - in) + 0.01f, HOT, LEMON, 3); m.sprite(SOFT, true, hx, hy - tip * in, hz, 0.5f * (1 - in), 0, alpha(LEMON, 1 - in)); }
            if (k0 > 0) trail(m, k, land, x + X * tip * 0.3f, y + Y * tip * 0.3f, z + Z * tip * 0.3f, 1, GLOW, GOLD);
            if (land > 0 && land < 4) strike(m, k, land / 4, p);
            if (land > 0 && k % 3 != 0) hole(m, k, land, t, dur);
        }
        // the last word: the great one that stands over his raised hand, tips forward and is gone
        float big = 0.098f, l = 45 * big, in = ease((t - 9.5f) / 4.5f), k0 = clamp((t - LAST) / 2.4f), land = t - LAST - 2.4f, fell = clamp((t - LAST + 3.2f) / 3.2f); fell *= fell;
        hx = 0.10f; hy = 2.55f; hz = 0.25f; ex = len; ey = 0; ez = 0; aim();
        float run = way * (k0 * 0.5f + k0 * k0 * 0.5f), b = mix(1.70f, (float) Math.asin(dy), fell), shiver = 0.04f * smooth((t - 16) / 8) * (1 - fell), x = hx + dx * run + shiver * sin(t * 8), y = hy + dy * run, z = hz + dz * run + shiver * sin(t * 9.7f);
        if (t > 9.5f && land < 0) {
            sword(m, VERDICT, x, y, z, cos(b), sin(b), 0, big, 0, -99, in < 1 ? mix(-1, l + 0.4f, in) : 99, 0.3f); burn(m, x, y, z, cos(b), sin(b), 0, l, 0.95f, t, 9, LEMON, GOLD, in);
            m.halo(x + cos(b) * l * 0.5f, y + sin(b) * l * 0.5f, z, 0.8f, 2.4f * in, alpha(AMBER, 0.6f));
            if (in < 1) for (int i = 0, n = m.some(18, 8); i < n; i++) { float a = TAU * rnd(i, 21), q = frac(t * 0.16f + rnd(i, 22)), R = 2.4f * (1 - q * q), h = hy + l * rnd(i, 23) * in; m.streak(SPARK, true, x + sin(a) * R * 0.5f, h, z + cos(a) * R, -sin(a) * 0.2f, 0.1f, -cos(a) * 0.4f, 0.06f, alpha(GOLD, 0), alpha(HOT, q * (1 - in))); }
        }
        if (k0 > 0) { trail(m, 40, land, x, y, z, 3.4f, GLOW, GOLD); trail(m, 41, land, x, y + 0.25f, z - 0.3f, 1.6f, GLOW, GOLD); trail(m, 42, land, x, y - 0.3f, z + 0.35f, 1.2f, GLOW, LEMON); }
        wind(m, t, len, MUD);
        if (land > 0) verdict(m, land, dur - LAST - 2.4f, len, p);
    }

    /** The line a sword leaves: thin and white with a gold edge; it goes out from its start. */
    static void trail(MagicMesh m, int k, float land, float x, float y, float z, float w, int ink, int fire) {
        float f0 = smooth((land + 0.8f) / 6.5f), left = 1 - smooth((land - 2.5f) / 4.5f); if (left <= 0 || f0 > 0.98f) return;
        line(m, true, hx, hy, hz, x, y, z, f0, 0.16f * w, alpha(GLOW, 0), alpha(GLOW, 0.45f * left), 3);
        line(m, false, hx, hy, hz, x, y, z, f0, 0.045f * w * left, alpha(fire, 0), fire, 5); line(m, false, hx, hy, hz, x, y, z, f0, 0.033f * w * left, alpha(WHITE, 0), WHITE, 5);
    }
    /** One sword strikes: a slanted cross of hard light and a few chips. */
    static void strike(MagicMesh m, int k, float e, float p) {
        float o = ease(e * 2.5f), left = 1 - smooth(e), a = 0.5f + rnd(k, 31); m.facing(ex, ey, ez, SEE);
        for (int i = 0; i < 2; i++) { float b = a + i * 1.45f, r = (i == 0 ? 1.3f : 0.75f) * p * o, u = cos(b) * r, v = sin(b) * r; for (int c = 0; c < 2; c++) line(m, c == 1, ex - SEE[3] * u, Math.max(G, ey - v), ez - SEE[5] * u, ex + SEE[3] * u, ey + v, ez + SEE[5] * u, 0, (c == 0 ? 0.13f : 0.05f) * left, c == 0 ? alpha(GOLD, left) : HOT, c == 0 ? alpha(GOLD, left) : HOT, 4); }
        for (int i = 0; i < 3; i++) { float g = TAU * rnd(k * 3 + i, 32), r = 1.6f * o * (0.4f + rnd(k * 3 + i, 33)); chip(m, ex - 0.6f * r, Math.max(G, ey + Math.abs(sin(g)) * r - 1.1f * e * e), ez + cos(g) * r, 0.09f * left + 0.02f, g + e * 6, i, WHITE, GOLD); }
    }
    /** The hole it leaves in the ground: it shines and goes out. */
    static void hole(MagicMesh m, int k, float land, float t, float dur) {
        float cool = clamp(land / 16), left = 1 - smooth((t - dur + 5) / 5);
        for (int o = 0; o < 2; o++) { int c = alpha(o == 0 ? GOLD : HOT, left * (1 - cool)); for (int i = 0; i <= 7; i++) { float a = TAU * i / 7, r = (o == 0 ? 0.34f : 0.26f) * (0.7f + 0.6f * rnd(k * 8 + i % 7, 41)); m.node(ex, G + 0.03f + 0.01f * o, ez, .5f, .5f, c); m.node(ex + cos(a) * r, G + 0.03f + 0.01f * o, ez + sin(a) * r, .5f, .5f, c); } m.net(SOFT, false, 2); }
    }
    /** The ground feels the storm go over it: dust is torn off to both sides. */
    static void wind(MagicMesh m, float t, float len, int c) {
        for (int i = 0, n = m.some(26, 10); i < n; i++) { float f = (i + rnd(i, 51)) / n, q = (t - SENT - 1 - 3 * f - 8 * rnd(i, 52)) / 9; if (q <= 0 || q >= 1) continue; float s = i % 2 == 0 ? 1 : -1; dust(m, mix(2, len, f) + 1.5f * q, G + 0.2f + 0.7f * q, s * (0.4f + 2.2f * ease(q)), 0.35f + 0.75f * q, i, 0.3f * (1 - q)); }
    }
    static void verdict(MagicMesh m, float e, float dur, float x, float p) {
        float k = clamp(e / dur), out = ease(k * 1.7f), left = 1 - smooth((k - 0.45f) / 0.55f);
rough(m, x - 0.2f, 0.7f, 0, 0.42f, 6.8f * p, 0.95f * p, (e + 0.5f) / 9, 7, GLOW, GOLD, WHITE, 61); rough(m, x - 0.3f, 0.6f, 0, 1.95f, 4.6f * p, 0.55f * p, (e - 0.7f) / 7.5f, 5, GLOW, GOLD, WHITE, 66);
        boom(m, x, 0.3f, 0, 3.4f * p, e, 750); float stay = 1 - smooth((e - dur + 5) / 5); scar(m, x - 3.0f * p, -3.8f * p, x + 2.4f * p, 3.6f * p, 0.34f, e, stay, 11, GOLD, 610); scar(m, x + 2.6f * p, -2.2f * p, x - 2.8f * p, 2.0f * p, 0.24f, e - 0.9f, stay, 7, GOLD, 640);
        m.light(x, 0.2f, 0, 6f * p * (1 - clamp(e / 4)), GOLD, 1 - clamp(e / 4));
        cracks(m, x, 0, 4.2f * p, ease(e / 3), clamp((e - 2) / 14), 9, LEMON, EMBER, 71);
        for (int i = 0, n = m.some(46, 18); i < n; i++) { float a = TAU * rnd(i, 81), b = rnd(i, 82), far = (0.6f + 4.6f * b) * out * p, y = 0.2f + (0.4f + 3.2f * rnd(i, 83)) * out * p - 5.2f * k * k; chip(m, x + 0.7f * cos(a) * far, Math.max(G + 0.05f, y), sin(a) * far, (0.07f + 0.17f * rnd(i, 84)) * (1 - 0.6f * k), i + e * 0.9f * (rnd(i, 85) - 0.3f), i, alpha(blend(WHITE, LEMON, k), left), alpha(GOLD, left)); }
        for (int i = 0, n = m.some(26, 10); i < n; i++) { float a = TAU * rnd(i, 91), far = (0.8f + 3.6f * rnd(i, 92)) * out * p; dust(m, x + cos(a) * far, G + 0.3f + 1.5f * out * rnd(i, 93), sin(a) * far, (0.6f + 1.1f * out) * (0.6f + 0.6f * rnd(i, 94)), i, 0.4f * left); }
    }

    /** A stroke of black light: ink with a searing white rim that does not shine, it cuts. */
    static void stroke(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float f0, float left, int k) {
        if (f0 >= 0.98f) return;
        line(m, false, x0, y0, z0, x1, y1, z1, f0, 0.088f * left, WHITE, WHITE, 3); line(m, false, x0, y0, z0, x1, y1, z1, f0, 0.070f * left, VIOLET, VIOLET, 3); line(m, false, x0, y0, z0, x1, y1, z1, f0, 0.056f * left, INK, INK, 3);
    }
    static void clod(MagicMesh m, int joint, float x, float y, float z, float size) { size *= debris(m, x, y, z); if (size > 0.0005f) CLOD.part(m, joint, x, y, z, size); }
}
