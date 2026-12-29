package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Fire Magic. White-gold heart, orange body, dark red torn ends, soot and embers over it. The fire is made of torn sheets that run and burn away; only lion, fist, ball and stones are figures. */
final class FireSpells extends MagicArt {
    private static final String[] PAGES = {"leo_rugiens", "calidos_brachium", "exploding_fireball",
        "mereoleona_brachium_barrage", "mereoleona_purgatory", "mereoleona_purgatory_abyss", "mereoleona_hellfire_incarnate", "purgatory_flame_burial",
        "spiral_flame", "leopold_deep_spiral_flame", "leopold_crimson_eruption", "wild_bursting_flame",
        "sol_linea", "leo_parma", "ignis_columna", "salamanders_breath", "spirit_dive", "flame_armour",
        "exploding_buckshot", "prison_kill_buckshot", "grand_slam", "soul_chain_deathmatch", "flame_rope_binding_formation", "gamblers_base_run", "flame_lightning_explosive_cannon", "shining_flame_cross",
        "basic_fireball", "combo_eruption", "calderos", "phoenix_flare", "cinder_jab", "smoulder_veil", "ultimate_fire", "ultimate_fire_release", "excelitius_leonum", "crimson_lion_king", "ignis_columna/fuegoleon",
        "exploding_fireball/magna"};
    private static final int SMUT = 0xFF3A2A26, DUST = 0xFF6B5A4A;
    /** The colours in use (set by {@link #start}, render thread only): plain fire, the blue of Purgatory, Leopold's deeper red. */
    private static int WHITE, GOLD, AMBER, RED, WINE, SOOT;
    private static final int[][] FIRES = {{0xFFFFF8DC, 0xFFFFCB4A, 0xFFFF8E14, 0xFFE0380A, 0xFF7A1206, 0xFF1A0C0A}, {0xFFF2FDFF, 0xFF8EE4FF, 0xFF2C9CFF, 0xFF1546D8, 0xFF0C1A78, 0xFF060816}, {0xFFFFEEC0, 0xFFFFB040, 0xFFFF6A14, 0xFFD02008, 0xFF6A0A0C, 0xFF16090A}};
    private static final float TAU = 6.2832f;
    /** The ground under the zero of this part, and the eye of the caster over it (far away = the spell does not stand on the caster). */
    private static float G, EY, NEAR = 0.45f;
    /** The one who looks is the caster, through their own eyes. */
    private static boolean mine;
    /** Fire as burning gas: big soft flames over a hot heart, instead of torn sheets. */
    private static boolean gas;
    /** Of a cast between two bodies: the hand (TX, TY, TZ), the level way to the other one (DX, DZ), how much higher or lower they are and the ground under them. All 0 for everything else. */
    private static float TX, TY, TZ, DX = 1, DZ, RISE, FOOT;
    private static boolean tied;
    private static float tie(float len) {
        CastSite s = SITE; tied = s.caster && s.foes > 0; if (!tied) { FOOT = G; return len; }
        TX = s.cx; TY = s.cy + 1.5f; TZ = s.cz; FOOT = s.y[0]; RISE = FOOT + 0.55f * s.high[0] - TY; G = Math.min(s.cy, FOOT); EY = TY; float x = s.x[0] - TX, z = s.z[0] - TZ, l = Math.max(1.2f, (float) Math.sqrt(x * x + z * z)); DX = x / l; DZ = z / l; return l;
    }
    /** From the straight line between the two into the world: {@code x} along it, y over the hand, z beside it. */
    private static void put(float x, float y, float z, float len) { wx = TX + DX * x - DZ * z; wy = TY + y + RISE * clamp(x / len); wz = TZ + DZ * x + DX * z; }
    private static void start(int fire, float ground, float eye) { int[] c = FIRES[fire]; WHITE = c[0]; GOLD = c[1]; AMBER = c[2]; RED = c[3]; WINE = c[4]; SOOT = c[5]; G = ground; EY = eye; NEAR = 0.45f; mine = false; gas = false; TX = TY = TZ = DZ = RISE = 0; DX = 1; }
    /** The casting hand, from the drawing's own zero. */
    static float hx = 0.8f, hy = -0.15f, hz = 0.3f;
    private static final int KIT = picture("magic_kit_fire");
    private static final PaintFigure LEO = new PaintFigure("fire_leo", KIT), FIST = new PaintFigure("fire_fist", KIT), PITCH = new PaintFigure("fire_pitch", KIT), ROCK = new PaintFigure("fire_rock", KIT), COLD = new PaintFigure("fire_fist_blue", KIT), RAW = new PaintFigure("fire_fist_red", KIT), PAW = new PaintFigure("fire_paw", KIT), BIRD = new PaintFigure("fire_phoenix", KIT), STRAY = new PaintFigure("fire_stray", KIT), KING = new PaintFigure("fire_king", picture("magic_kit_fire")), SHOT = new PaintFigure("fire_shot", KIT), LINK = new PaintFigure("fire_link", KIT);
    @Override String[] pages() { return PAGES; }
    @Override boolean caster(int spell) { return spell == 21 || spell == 22; }
    @Override float seek(int spell, int part, float size) { return spell == 21 || spell == 22 ? 3 : 0; }
    @Override boolean turns(int spell) { return spell >= 4 && spell <= 7 || spell == 31; }
    /** The Ultimate is two drawings: the sun that grows as long as the wind-up lasts, and its fall with the release. */
    @Override float blow(int spell, float dur) { return switch (spell) { case 1 -> 6; case 13 -> 4; case 3 -> 17; case 4 -> 14; case 5 -> 11; case 6 -> 1; case 7 -> 12; case 10 -> 24; case 11 -> 3; case 12, 24 -> 1.6f; case 25 -> 2; case 32 -> dur > 60 ? -1 : 1; case 35 -> 26; case 37 -> 10; default -> -1; }; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        start(spell == 8 || spell == 9 ? 2 : 0, -1.5f, 0); p /= 1.5f; gas = spell == 1 || spell == 29;
        switch (spell) { case 0 -> leo(m, t, dur, len, p); case 1 -> calidos(m, t, dur, len, p); case 2 -> fireball(m, t, dur, len, p); case 8 -> drill(m, t, dur, len, p, 2, 1.7f); case 9 -> { start(2, -1.1f, 0.5f); NEAR = 1.3f; drill(m, t, dur, len, p, 1, 1.5f); } case 12 -> sol(m, t, dur, len, p); case 18 -> buckshot(m, t, dur, len, p / 0.8f); case 19 -> prison(m, t, dur, len, p / 0.4f); case 20 -> slam(m, t, dur, len, p / 0.8f); case 21 -> { NEAR = 0.7f; gas = true; chain(m, t, dur, len, p); } case 22 -> { gas = true; rope(m, t, dur, len, p); } case 23 -> { start(0, -1, 0.62f); NEAR = 0.9f; run(m, t, dur, len, p); } case 24 -> cannon(m, t, dur, len, p / 0.8f);
            case 26 -> fireball(m, t, dur, len, p); case 37 -> pitch(m, t, dur, len, p); case 27 -> combo(m, t, dur, len, p); case 29 -> phoenix(m, t, dur, len, p); case 30 -> jab(m, t, dur, len, p); case 34 -> { gas = true; comrade(m, t, dur, len, p / 0.4f); fan(m, len, shot()); } case 35 -> king(m, t, dur, len, p / 1.4667f); default -> { return false; } }
        return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        start(spell > 11 ? 0 : 2, 0, spell == 10 || spell == 13 || spell == 14 || spell == 25 || spell == 28 || spell == 36 ? -99 : 1.6f); gas = spell == 13 || spell == 36; if (spell == 15) NEAR = 2; if (spell == 32 || spell == 33) { NEAR = 1.6f; float ex = m.eye(0), ez = m.eye(2); mine = ex * ex + ez * ez < 1 && m.eye(1) < 2.3f; }
        switch (spell) { case 9 -> formula(m, t, dur, r); case 10 -> eruption(m, t, dur, r); case 11 -> wild(m, t, dur, r); case 13 -> palma(m, t, dur, r / 1.6f); case 14 -> column(m, t, dur, r / 2.64f); case 15 -> breath(m, t, dur, r); case 25 -> cross(m, t, dur, r); case 28 -> calderos(m, t, dur, r); case 32 -> { if (dur > 60) gather(m, t, dur, r); else sunfall(m, t, dur, r); } case 33 -> sunfall(m, t, dur, r); case 36 -> columna(m, t, dur, r / 2.64f); default -> { return false; } }
        return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        start(spell == 4 || spell == 5 ? 1 : spell == 8 ? 2 : 0, -1, spell == 3 || spell == 8 || spell == 12 || spell == 20 || spell == 29 ? -99 : 0.6f); gas = spell >= 4 && spell <= 7 || spell == 29;
        float lx = m.eye(0), ly = m.eye(1) - 0.6f, lz = m.eye(2); boolean own = (spell >= 4 && spell <= 7 || spell == 16 || spell == 17 || spell == 31) && lx * lx + ly * ly + lz * lz < 0.6f;
        mine = own; if (own) NEAR = spell == 7 ? 0.6f : spell == 17 ? 0.9f : spell == 5 ? 2.4f : 1.7f; else if (gas) NEAR = -9;
        switch (spell) { case 3 -> barrage(m, t, dur, p / 1.4f); case 4 -> purgatory(m, t, dur, p / 1.1f); case 5 -> abyss(m, t, dur, p / 1.4f); case 6 -> hellfire(m, t, dur, p / 1.8f); case 7 -> burial(m, t, dur, p); case 8 -> bore(m, t, dur, p); case 12 -> pierced(m, t, dur, p); case 16 -> dive(m, t, dur, p); case 17 -> forge(m, t, dur, p); case 20 -> homer(m, t, dur, p); case 29 -> landing(m, t, dur, p / 1.8f * 1.5f); case 31 -> { veil(m, t, dur, p); OwnEye.calm(m, t, dur); } default -> { return false; } }
        return true;
    }

    // ------------------------------------------------------------------ what all of them are made of
    /** The colours of a cooling flame: 0 white-gold .. 1 soot. */
    private static int heat(float k) {
        k = clamp(k) * 5;
        return k < 1 ? blend(WHITE, GOLD, k) : k < 2 ? blend(GOLD, AMBER, k - 1) : k < 3 ? blend(AMBER, RED, k - 2) : k < 4 ? blend(RED, WINE, k - 3) : blend(WINE, SOOT, k - 4);
    }

    /** A lick of fire: {@code d} its whole way, {@code w} half its breadth. It hooks over, its three layers go their own ways, and its picture is as broad as it is long, so it tears instead of showing lines. {@code torn} 1 = it has come loose. */
    private static void tongue(MagicMesh m, float t, float x, float y, float z, float dx, float dy, float dz, float w, float cold, float torn, float on, int i) {
        on *= clear(x - 0.3f, y, z); if (on < 0.03f || w < 0.01f) return;
        if (gas) { cold = Math.min(cold, 0.62f); flame(m, t, x, y, z, 1.25f * dx, 1.25f * dy, 1.25f * dz, 1.9f * w, cold + 0.20f, 0.85f * on, i); flame(m, t, x, y, z, 0.8f * dx, 0.8f * dy, 0.8f * dz, 1.2f * w, 0.5f * cold, on, i + 3); return; }
        float l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz), a = rnd(i, 7) * TAU, X = cos(a) * l, Y = 0.5f * sin(a) * l, Z = sin(a + 1) * l, way = i % 2 == 0 ? 1 : -1, tile = Math.max(0.4f, l / (3.6f * w)); on = Math.min(1, on * 1.5f);
        for (int o = 0; o < 3; o++) {
            float far = (o == 0 ? 1 : o == 1 ? 0.78f : 0.5f) * (0.85f + 0.3f * rnd(i, 9 + o));
            for (int q = 0; q <= 6; q++) {
                float f = q / 6f * far, c = way * (0.55f * f * f * f + (0.10f + 0.05f * o) * f * sin(f * 6 - t * 0.9f + i + o * 1.3f)), k = mix(0.8f + 0.9f * f - 1.6f * f * f, 1.15f * (float) Math.pow(sin(3.1416f * (0.05f + 0.94f * (float) Math.pow(q / 6f, 0.65f))), 0.9f), torn) * (0.75f + 0.5f * rnd(i * 7 + q, 13 + o));
                m.point(x + dx * f + X * c, y + dy * f + Y * c - 0.12f * l * f * f * torn, z + dz * f + Z * c, w * Math.max(0.03f, k) * (o == 0 ? 1.25f : o == 1 ? 0.85f : 0.45f), alpha(heat(cold + (o == 0 ? 0.36f : o == 1 ? 0.18f : 0) + 0.30f * f), on * (q == 0 ? 0.5f : 1 - 0.35f * f)));
            }
            m.ribbon(FLAME, false, tile * far, -t * 0.10f + i * 0.37f + o * 0.27f);
        }
    }

    /** A crown of fire thrown outward across the line of {@link #along}: ragged from r0 to r1, {@code back} blocks deep along the line, {@code up} how much of it is swept upwards. */
    private static void crown(MagicMesh m, float t, float x, float y, float z, float r0, float r1, float back, float up, float cold, float on, int sides, int salt) {
        if (on < 0.03f || r1 < 0.05f) return; if (gas) { gush(m, t, x, y, z, r0, r1, back, up, cold, on, m.some(2 * sides, sides), salt); return; } boolean wide = sides > 25;      // a wall round a whole field: closer flames, and it stays a wall
        for (int o = 0; o < 3; o++) {
            for (int j = 0; j <= 4; j++) for (int i = 0; i <= sides; i++) {
                int c = i % sides; float f = j / 4f, a = TAU * i / sides + salt + (wide ? 0.06f : 0.35f) * f * sin(c * 2.7f + t * 0.3f), R = r0 + ((wide ? r1 * (1 - 0.06f * o) * (0.88f + 0.16f * rnd(c, salt + o)) : r1 * (o == 0 ? 1 : o == 1 ? 0.76f : 0.5f) * (0.45f + 0.85f * rnd(c, salt + o))) - r0) * f; at(x, y, z, back * f * f * (0.5f + rnd(c, salt + 4)), Math.max(0.02f, R), a);
                m.node(wx, Math.max(G + 0.04f + 0.03f * o, wy + up * f * f * r1), wz, i * (wide ? 1.1f : 0.24f) + o * 0.31f, f * (wide ? 1.2f : 0.42f * Math.max(1, r1)) - t * 0.15f, alpha(heat(cold + (o == 0 ? 0.52f : o == 1 ? 0.27f : 0) + 0.32f * f), on * (j == 0 ? 0.8f : 1 - 0.88f * f * f) * eyes(wx, wy, wz)));
            }
            m.net(FLAME, false, sides + 1);
        }
    }

    /** The crown as gas: soft flames thrown out on all sides, each with its own reach, the near ones hotter. */
    private static void gush(MagicMesh m, float t, float x, float y, float z, float r0, float r1, float back, float up, float cold, float on, int n, int salt) {
        for (int i = 0; i < n; i++) {
            float a = 2.4f * i + salt, l = (r1 - r0) * (0.45f + 0.85f * rnd(i, salt)) * (i % 2 == 0 ? 1.1f : 0.7f), b = a + 0.3f * (rnd(i, salt + 1) - 0.5f); at(x, y, z, 0, r0 * (0.6f + 0.5f * rnd(i, salt + 2)), a); float X = wx, Y = Math.max(G + 0.02f, wy), Z = wz; at(0, 0, 0, back * (0.4f + rnd(i, salt + 3)), l, b);
            flame(m, t, X, Y, Z, wx, wy + up * r1 + 0.25f * l, wz, 0.42f * l + 0.10f, Math.min(0.6f, cold + (i % 2 == 0 ? 0.16f : 0)), on * eyes(X, Y, Z), i + salt);
        }
    }

    /** A low wall of fire that stands on a circle and leans inward. */
    private static void ringfire(MagicMesh m, float t, float x, float z, float R, float h, float on, int salt) {
        if (on < 0.03f || h < 0.06f) return;
        if (gas) { for (int i = 0, n = m.some(22, 11); i < n; i++) { float a = TAU * (i + 0.7f * rnd(i, salt)) / n, r = R * (0.85f + 0.3f * rnd(i, salt + 1)), H = h * (0.45f + 0.9f * rnd(i, salt + 2)); flame(m, t, x + cos(a) * r, G - 0.04f, z + sin(a) * r, -0.3f * cos(a) * H, 1.3f * H, -0.3f * sin(a) * H, 0.48f * H, 0.12f + 0.2f * rnd(i, salt + 3), on, i + salt); } return; }
        for (int o = 0; o < 2; o++) {
            for (int j = 0; j <= 2; j++) for (int i = 0; i <= 26; i++) {
                int c = i % 26; float f = j / 2f, a = TAU * i / 26, tall = h * gust(c, 26, t, salt) * (o == 0 ? 1 : 0.6f) * (0.15f + 1.2f * frac(rnd(c, salt) + 0.25f * sin(t * 0.3f + c * 1.7f))), r = R * (0.88f + 0.24f * rnd(c, salt + 1) + 0.13f * sin(a * 2 + salt)) - 0.35f * tall * f + 0.2f * o + 0.12f * f * sin(t * 0.6f + c);
                m.node(x + cos(a) * r + 0.25f * f * h * sin(t * 0.4f + c), G + 0.03f + tall * f, z + sin(a) * r, i * 0.45f + o * 0.3f, f * 0.6f * h - t * 0.10f, alpha(heat((o == 0 ? 0.48f : 0.12f) + 0.36f * f), on * (j == 0 ? 0.45f : j == 1 ? 0.9f : 0.1f) * smooth(gust(c, 26, t, salt) * 3) * eyes(x + cos(a) * r, G + tall * f, z + sin(a) * r)));
            }
            m.net(FLAME, false, 27);
        }
    }

    private static float eyes(float x, float y, float z) { return mine ? clear(x, y, z) : 1; }

    /** How hard a ring of fire burns at the place {@code c} of {@code n}: it comes in gusts of different breadth with bare ground between them. */
    private static float gust(int c, int n, float t, int salt) { float a = TAU * (c % n) / n + salt; return clamp(0.05f + 0.62f * sin(a * 2 + 1.3f * sin(a + salt) + 0.05f * t) + 0.55f * sin(a * 3 + salt * 1.7f - 0.08f * t)) * 1.75f; }

    /** Slabs of ground that were pushed up round a crater and stand there tilted. */
    private static void rim(MagicMesh m, float x, float z, float R, float size, float e, int n, int salt) {
        if (e <= 0 || e >= 1) return; float up = ease(e * 9), sink = smooth((e - 0.8f) / 0.2f);
        for (int i = 0; i < n; i++) { float a = salt + TAU * ((i / 3) * 3 + 1.5f * rnd(i, salt)) / n, r = R * (0.80f + 0.45f * rnd(i, salt + 1)); PaintFigure.bend(i % 3, 0.6f * sin(a) * up + rnd(i, salt + 2), -a, -0.7f * cos(a) * up); ROCK.part(m, i % 3, x + cos(a) * r, G + (0.10f - 0.5f * (1 - up) - 0.8f * sink) * R * 0.4f, z + sin(a) * r, size * (0.4f + 1.3f * rnd(i, salt + 3) * rnd(i, salt + 4))); }
    }

    /** A fire that stands on the ground: a ragged ring of flame that leans together, every column with its own height. */
    private static void blaze(MagicMesh m, float t, float x, float z, float r, float h, float on, int salt) {
        if (on < 0.03f || h < 0.08f) return;
        for (int i = 0; i < 5; i++) { float a = TAU * (i + 0.6f * rnd(i, salt)) / 5 + salt, R = i == 0 ? 0 : r * (0.45f + 0.5f * rnd(i, salt + 1)), H = h * (i == 0 ? 1.25f : 0.55f + 0.6f * rnd(i, salt + 2)); flame(m, t, x + cos(a) * R, G - 0.02f, z + sin(a) * R, -0.25f * cos(a) * H, H, -0.25f * sin(a) * H, r * (0.55f + 0.35f * rnd(i, salt + 3)), 0.12f + 0.12f * rnd(i, salt + 4), on, i + salt); }
    }

    /** Embers that rise and swing, in a box round a place. */
    private static void embers(MagicMesh m, float t, float x, float y, float z, float wx, float up, float wz, int n, float on, int salt) {
        for (int i = 0; i < n && on > 0.02f; i++) {
            float k = frac(t * (0.025f + 0.03f * rnd(i, salt)) + rnd(i, salt + 1)), s = 0.035f + 0.05f * rnd(i, salt + 4), px = x + (rnd(i, salt + 2) - 0.5f) * wx + 0.4f * sin(t * 0.25f + i), pz = z + (rnd(i, salt + 3) - 0.5f) * wz + 0.4f * cos(t * 0.21f + i * 2), py = y + up * k;
            if ((px - m.eye(0)) * (px - m.eye(0)) + (py - m.eye(1)) * (py - m.eye(1)) + (pz - m.eye(2)) * (pz - m.eye(2)) < 6) continue;
            m.streak(SPARK, true, px, py, pz, 0.12f * cos(t * 0.25f + i), 0.22f + 0.3f * rnd(i, salt + 5), 0.12f * sin(t * 0.21f + i), s * (1 - 0.5f * k), alpha(RED, 0), alpha(i % 3 == 0 ? GOLD : AMBER, on * smooth(k * 8) * (1 - k * k)));
        }
    }

    /** Dust of the ground thrown out as a ring. */
    private static void dust(MagicMesh m, float x, float z, float e, float r, int n, int salt) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0; i < n; i++) { float a = TAU * (i + rnd(i, salt)) / n, o = ease(e) * (0.55f + 0.6f * rnd(i, salt + 1)) * r; m.sprite(SMOKE, false, x + cos(a) * o, G + 0.25f + 0.9f * e * rnd(i, salt + 2), z + sin(a) * o, (0.35f + 0.7f * e) * (0.5f + 0.25f * r), i + e, alpha(blend(DUST, SMUT, e), 0.7f * (1 - e))); }
    }

    /** Stones and clods in a high throw, tumbling. */
    private static void stones(MagicMesh m, float x, float z, float e, float r, float high, float size, int n, int salt) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0; i < n; i++) {
            float a = TAU * rnd(i, salt), o = r * (0.3f + 0.9f * rnd(i, salt + 1)) * (1 - (1 - e) * (1 - e)), h = high * (0.5f + 0.8f * rnd(i, salt + 2)), y = G + 4 * h * e * (1 - e * 1.02f); int j = i % 3;
            PaintFigure.bend(j, i + e * 11 * (rnd(i, salt + 3) - 0.3f), i * 2 + e * 7, e * 9 * (rnd(i, salt + 4) - 0.5f));
            float px = x + cos(a) * o, py = Math.max(G + 0.05f, y), pz = z + sin(a) * o, off = (float) Math.sqrt(px * px + (py - EY) * (py - EY) + pz * pz); if (off < 1.7f) continue;      // never in the caster's face
            ROCK.part(m, j, px, py, pz, size * smooth((off - 1.6f) / 1.8f) * (0.6f + 0.8f * rnd(i, salt + 5)) * (1 - smooth((e - 0.85f) / 0.15f)));
        }
    }

    /** The scar: black ground, cracks that glow and go cold, low flames that stand on it. */
    private static void scar(MagicMesh m, float t, float x, float z, float r, float e, int salt) {
        if (e <= 0 || e >= 1) return;
        float open = ease(e * 6), on = 1 - smooth((e - 0.7f) / 0.3f);
        for (int k = 0; k < 2; k++) m.sign(SMOKE, false, x, G + 0.02f + 0.01f * k, z, 0, 1, 0, r * open * (1.25f - 0.35f * k), salt + k * 2, alpha(k == 0 ? SMUT : SOOT, on));
        m.sign(SOFT, true, x, G + 0.05f, z, 0, 1, 0, r * 1.5f * open, 0, alpha(RED, 0.7f * (1 - smooth(e * 1.3f))));
        for (int k = 0; k < 2; k++) m.sign(CRACK, true, x, G + 0.06f, z, 0, 1, 0, r * open * (1.15f - 0.3f * k), salt * 1.7f + k * 2.1f, alpha(blend(GOLD, RED, e * 1.4f), 1 - smooth(e * 1.15f)));
for (int i = 0; i < 3; i++) { float a = i * 2.2f + salt, d = r * (0.25f + 0.5f * rnd(i, salt)); blaze(m, t, x + cos(a) * d, z + sin(a) * d, r * (0.22f + 0.12f * rnd(i, salt + 3)), r * (0.35f + 0.3f * rnd(i, salt + 1)) * smooth(e * 9) * (1 - smooth((e - 0.2f - 0.4f * rnd(i, salt + 2)) / 0.3f)), 1, i * 7 + salt); }
    }

    // ------------------------------------------------------------------ Leo Rugiens
    private static float bx, by, bz, size, yawS, yawC, tipS, tipC, hrx, hry, wx, wy, wz;
    /** A place on the lion's body in its pixels, to the world. */
    private static void on(float a, float b, float d) { float X = a * size, Y = b * size, Z = d * size, Y2 = Y * tipC - Z * tipS, Z2 = Y * tipS + Z * tipC; wx = bx + X * yawC + Z2 * yawS; wy = by + Y2; wz = bz - X * yawS + Z2 * yawC; }
    /** The same for its head, which nods and turns. */
    private static void head(float a, float b, float d) { b -= 20; d -= 10; float c = cos(hrx), s = sin(hrx), e = cos(hry), f = sin(hry); on(e * a + f * s * b + f * c * d, 20 + c * b - s * d, 10 - f * a + e * s * b + e * c * d); }

    /** Leo Rugiens: the great lion rises over the caster, who stands between its paws, takes one breath, and breathes a river of fire down the lane; where it lands the ground bursts. The front of it runs as the server's blow does ({@code run} ticks, slowing). */
    private static void leo(MagicMesh m, float t, float dur, float len, float p) {
        float run = 22, k = clamp(t / run), X = len * (1 - (1 - k) * (1 - k) * (1 - k)) * smooth((t - 2) / 2.5f), up = smooth((t - 0.7f) / 2.3f), breath = smooth((t - 2.4f) / 1.8f) * (1 - smooth((t - 30) / 5)), gone = smooth((t - 33) / 7), hold = smooth(t / 2) * (1 - smooth((t - 34) / 10)), e = t - run;
 ks = 1.5f * p; kyS = 1; kyC = 0; float tip = 0.10f * breath + 0.012f * sin(t * 2.3f) * breath; ktS = sin(tip); ktC = cos(tip); kx = -1.5f * ks - 0.25f * breath * ks; stance = 1.55f; kz = 0; ky = G; headY = 4.95f; headZ = 3.2f; float nod = -0.36f + 0.55f * smooth(t / 2) * (1 - smooth((t - 1.8f) / 1.4f)), peek = m.eye(0) * m.eye(0) + m.eye(1) * m.eye(1) + m.eye(2) * m.eye(2) < 0.5f ? 1 - smooth((t - 9) / 5) : 0; headY -= 0.60f * peek; headZ += 1.15f * peek; over = m.eye(0) * m.eye(0) + m.eye(1) * m.eye(1) + m.eye(2) * m.eye(2) < 0.5f ? 1 + peek : 0; knS = sin(nod); knC = cos(nod); kvS = 0.03f * sin(t * 1.7f) * breath; kvC = 1;
        form = 11 * up; spent = gone; if (gone < 1 && form > 0.6f) { lion(m, t * 1.25f, 1.2f, 0.12f * breath, 0.35f * breath, 0.12f + (0.98f - 0.5f * peek) * breath, m.some(4, 2)); m.halo(kx, G + 4 * ks, 0, 4 * p, 11 * p, alpha(RED, 0.42f * up * (1 - gone))); m.sign(SOFT, true, kx, G + 0.05f, 0, 0, 1, 0, 9 * p, 0, alpha(RED, 0.8f * up * (1 - gone))); }
        skull(0, -0.92f, 1.35f); float ox = wx, oy = wy, oz = wz;
        along(0.02f, 1, 0); float q = t / 9; if (q < 1) { for (int i = 0, n = m.some(14, 8); i < n; i++) { float a = TAU * (i + 0.6f * rnd(i, 181)) / n, R = (2.4f + 3.4f * ease(q)) * p, h = (2.4f + 2.6f * rnd(i, 182)) * p * smooth(q * 5) * (1 - 0.5f * q); flame(m, t, cos(a) * R, G, sin(a) * R, cos(a) * h * 0.35f, h, sin(a) * h * 0.35f, 1.2f * p, 0.10f + 0.3f * q, 1 - q * q, i + 183); } dust(m, 0, 0, q, 5 * p, m.some(10, 5), 184); }
        if (breath > 0.02f && X > 1) breathe(m, t, ox, oy, oz, len, G + 0.5f * p, 0, Math.max(0.15f, X / len), 0.75f * ks, 1.7f * p, breath);
        // the lane under it burns, and the earth is thrown aside
        for (int i = 0, n = m.some(13, 7); i < n; i++) { float f = (i + 0.7f) / n, l = mix(4.5f * p, len, f), since = t - run * (1 - (float) Math.cbrt(1 - Math.min(0.999f, l / len))); if (since <= 0 || l > len) continue; float d = (i % 2 * 2 - 1) * (0.9f + 1.0f * rnd(i, 191)) * p, h = (1.4f + 2.0f * rnd(i, 192)) * (0.6f + 0.7f * f) * p; flame(m, t, l, G, d, 0.5f * h, h * ease(since / 3), d * 0.3f, 0.85f * p, 0.12f + since * 0.012f, 1 - smooth((t - 32 - 8 * rnd(i, 193)) / 9), i + 194); { m.sign(SOFT, false, l + d, G + 0.02f, d * 0.3f, 0, 1, 0, 2.6f * p, i, alpha(SOOT, 0.85f * (1 - smooth((t - dur + 10) / 9)))); m.sign(SOFT, true, l + d, G + 0.035f, d * 0.3f, 0, 1, 0, 3.6f * p, i, alpha(blend(AMBER, RED, 0.5f), 0.5f * smooth(since / 2) * (1 - smooth((t - 28) / 12)))); } }
        embers(m, t, len * 0.5f, G, 0, len * 1.2f, 6 * p, 7 * p, m.some(28, 12), hold, 201); drift(m, t, hold, 1, 202);
        if (e <= -1) return;
        float b = e / (dur - run), g = (e + 1) / 17, o = ease(g); if (g < 1) tower(m, t, len, 0, 3.7f * p, g, o, 203); m.light(len, G + p, 0, 6 * p, GOLD, 0.9f * (1 - clamp(e / 11)));
        scar(m, t, len, 0, 3.4f * p, b, 211); rim(m, len, 0, 2.7f * p, 0.08f * p, b, m.some(9, 6), 212); dust(m, len, 0, e / 12, 6 * p, m.some(12, 6), 213); stones(m, len, 0, e / 16, 5 * p, 3.2f * p, 0.06f * p, m.some(9, 5), 214);
    }

    /** Three rings of tall flame that burst out of one place, the inner ones higher and hotter, and the smoke they leave. {@code r} the reach, {@code g} 0..1 its life, {@code o} how far it has opened. */
    private static void tower(MagicMesh m, float t, float x, float z, float r, float g, float o, int salt) {
        for (int k = 0, id = salt; k < 3; k++) for (int i = 0, n = m.some(11 - 2 * k, 7 - k); i < n; i++, id++) {
            float a = TAU * (i + 0.5f * rnd(id, 2191)) / n + k, R = (k == 0 ? 0.30f + o : k == 1 ? 0.20f + 0.48f * o : 0.13f) * r, h = (k == 0 ? 1.1f : k == 1 ? 1.95f : 2.8f) * r * (0.7f + 0.5f * rnd(id, 2192)) * o * (1 - 0.35f * g), out = 0.55f - 0.2f * k;
            flame(m, t, x + cos(a) * R, G - 0.1f, z + sin(a) * R, cos(a) * h * out, h, sin(a) * h * out, (k == 0 ? 0.46f : 0.57f) * r, 0.04f + 0.12f * (2 - k) + 0.35f * g, 1 - g * g, id);
        }
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * 2.4f, R = (0.3f + o * rnd(i, 2181)) * r; m.sprite(SMOKE, false, x + cos(a) * R, G + (0.45f + 2 * o * rnd(i, 2182)) * r, z + sin(a) * R, (0.22f + 0.48f * g) * r, i + g, alpha(blend(WINE, SOOT, g * 1.6f), 0.8f * smooth((g - 0.15f) * 4) * (1 - g))); }
    }

    /** The breath: a river of fire from one place to another that widens on its way. A solid bright heart, two sheets of running flame round it, torn flames that peel off, and a rolling front as long as it has not arrived ({@code f} how far it is, 0..1). */
    private static void breathe(MagicMesh m, float t, float x, float y, float z, float X, float Y, float Z, float f, float w0, float w1, float on) {
        float dx = X - x, dy = Y - y, dz = Z - z, L = (float) Math.sqrt(dx * dx + dy * dy + dz * dz) * f; along(dx, dy, dz); int n = 9, sides = 10;
        for (int o = 0; o < 3; o++) {
            for (int j = 0; j <= n; j++) for (int i = 0; i <= sides; i++) {
                float q = j / (float) n, l = L * q; int c = i % sides; float a = TAU * i / sides, wave = 1 + 0.13f * sin(l * 1.1f - t * 1.9f) + 0.10f * sin(c * 2.3f + l * 0.7f - t * 1.4f), r = mix(w0, w1, q * f) * smooth(q * 6 + 0.45f) * wave * (o == 0 ? 0.74f : o == 1 ? 0.95f : 1.25f) * (0.35f + 0.65f * on) * (j == n ? 0.35f : 1);
                at(x, y, z, l, r, a); if (wy < G + 0.04f) wy = G + 0.04f; m.node(wx, wy, wz, o == 0 ? 0.5f : i * 0.3f + o * 0.37f, o == 0 ? 0.5f : l * 0.13f - t * (0.34f + 0.06f * o), alpha(o == 0 ? blend(0xFFFFFFE0, GOLD, 0.35f * q) : heat((o == 1 ? 0.03f : 0.27f) + 0.12f * q), (o == 0 ? smooth(on * 1.8f - 0.75f) : on * (o == 1 ? 0.50f : 0.60f)) * (j == n ? 0 : 1) * clear(wx, wy, wz)));
            }
            m.net(o == 0 ? SOFT : FLAME, false, sides + 1);
        }
        float vx = ax, vy = ay, vz = az, px = sx, pz = sz, ex = ux, ey = uy, ez = uz;
        for (int i = 0, k = m.some(18, 9); i < k; i++) {
            float q = frac(i * 0.618f + t * 0.055f), l = L * q, a = i * 2.4f + 0.05f * t, r = mix(w0, w1, q * f) * 0.95f * on, c = cos(a), d = sin(a), h = (1.3f + 1.5f * rnd(i, 221)) * w1 * (0.6f + 0.6f * q), qx = px * c + ex * d, qy = ey * d, qz = pz * c + ez * d;
            flame(m, t, x + vx * l + qx * r, y + vy * l + qy * r, z + vz * l + qz * r, (vx * 0.85f + qx * 0.45f) * h, (vy * 0.85f + qy * 0.45f + 0.25f) * h, (vz * 0.85f + qz * 0.45f) * h, 0.42f * h, 0.14f + 0.18f * q, on * smooth(q * 8) * smooth((1 - q) * 6), i + 222);
        }
        if (f < 0.98f) for (int i = 0; i < 7; i++) { float a = i * 0.9f, c = cos(a), d = sin(a), h = 1.9f * w1; flame(m, t, x + vx * L, y + vy * L, z + vz * L, (vx * 0.5f + (px * c + ex * d) * 0.8f) * h, (vy * 0.5f + ey * d * 0.8f) * h, (vz * 0.5f + (pz * c + ez * d) * 0.8f) * h, 0.6f * h, 0.10f, on, i + 241); }
        m.light(x, y, z, 1.6f * w0, GOLD, on); m.light(x + vx * L, y + vy * L, z + vz * L, 2.6f * w1, AMBER, 0.8f * on);
    }

    /** The mane: three torn sheets that burn backwards from its collar, tongues along the back, at the heels and the tail. */
    private static void mane(MagicMesh m, float t, float on, float roar, float p) {
        for (int o = 0; o < 3; o++) {
            float L = (o == 0 ? 27 : o == 1 ? 20 : 12) * (1 + 0.25f * roar);
            for (int j = 0; j <= 5; j++) for (int i = 0; i <= 17; i++) {
                int c = i % 17; float f = j / 5f, a = TAU * i / 17 + 0.22f * f * sin(t * 0.5f + c * 1.9f + o), low = cos(a) < 0 ? 0.62f : 1, l = L * low * (0.62f + 0.62f * rnd(c, 120 + o)) * (0.88f + 0.16f * sin(t * 1.1f + c * 2.3f)), r = 8.2f + (17 + 6 * roar) * (float) Math.pow(f, 0.56f) * (0.62f + 0.6f * rnd(c, 123 + o)) * (o == 2 ? 0.62f : o == 1 ? 0.85f : 1);
                head(sin(a) * r, 21 + cos(a) * r, 24.2f - 3.2f * o - l * (float) Math.pow(f, 0.95f));
                m.node(wx, Math.max(G + 0.03f, wy), wz, i * 0.15f + o * 0.31f, f * 0.95f - t * 0.13f, alpha(heat((o == 0 ? 0.62f : o == 1 ? 0.34f : 0.12f) + 0.24f * f), on * by(wy) * (j == 0 ? 0.9f : 1 - 0.88f * f * f)));
            }
            m.net(FLAME, false, 18);
        }
        for (int i = 0, n = m.some(12, 7); i < n; i++) {
            float w = 0.30f * p, back = -0.9f * p, d = 0;
            if (i < 8) { d = 2 - i * 3f; on((i % 2 - 0.5f) * 5, 23.5f - 0.1f * i, d); } else if (i < 10) { on(0, 21 + 4 * (i - 8), -27 - 2 * (i - 8)); w *= 2.4f; back *= 2.6f; } else on(i % 2 == 0 ? 5 : -5, 5 + 3 * rnd(i, 131), i < 12 ? 7 : -13);
            tongue(m, t, wx, wy, wz, back * yawS * (0.7f + 0.6f * rnd(i, 132)), (0.75f + 0.5f * rnd(i, 133)) * p, back * yawC + 0.25f * sin(t * 0.5f + i), w, 0.12f, 0, on, i);
        }
        for (int o = 0; o < 2; o++) {                                            // fire runs over back and flanks to the tail
            for (int j = 0; j <= 4; j++) for (int i = 0; i <= 10; i++) {
                float f = j / 4f, a = (i / 10f - 0.5f) * 3.7f, r2 = 7.4f + (o == 0 ? 7 : 3.5f) * f * (0.5f + rnd(i, 135 + o)); on(sin(a) * r2, 16.5f + cos(a) * (r2 + 1.5f) + (o == 0 ? 4 : 1) * f, 6 - (o == 0 ? 34 : 25) * f * (0.75f + 0.45f * rnd(i, 137 + o)));
                m.node(wx, wy, wz, i * 0.19f + o * 0.4f, f * 1.3f - t * 0.15f, alpha(heat((o == 0 ? 0.55f : 0.20f) + 0.3f * f), on * smooth((1 - Math.abs(i / 5f - 1)) * 3) * (0.72f - 0.55f * f * f)));
            }
            m.net(FLAME, false, 11);
        }
        for (int i = -1; i <= 1; i += 2) {                                       // the eyes burn, and leave a line of light behind
            for (int q = 0; q <= 4; q++) { float f = q / 4f; head(i * 7.4f, 23.4f + 3.5f * f * f, 25.5f - 13 * f); m.point(wx, wy, wz, 0.13f * p * (1 - f), alpha(blend(0xFFFFFFFF, GOLD, f), on)); }
            m.ribbon(SOFT, true, 0, 0.5f); head(i * 7.4f, 23.4f, 25); m.light(wx, wy, wz, 0.55f * p, GOLD, on);
        }
        on(0, 14, 2); m.halo(wx, wy, wz, 2.5f, 5.0f * p, alpha(RED, 0.38f * on));
        for (int i = 0, n = m.some(18, 8); i < n; i++) { float q = frac(t * 0.12f + rnd(i, 141)); head((rnd(i, 142) - 0.5f) * 26, 14 + 18 * rnd(i, 143), 8 - 34 * q); m.streak(SPARK, true, wx, wy + 0.8f * q, wz, 0.35f, 0.08f, 0, 0.055f, alpha(RED, 0), alpha(GOLD, on * (1 - q))); }
    }
    private static float by(float y) { return smooth((y - G) / 0.35f + 0.3f); }

    /** The roar: a wave of fire out of its throat that rolls over the ground and over the one you look at, with torn rings of pressure running through it. */
    private static void roar(MagicMesh m, float t, float len, float p) {
        head(0, 15.5f, 27); float mx = wx, my = wy, mz = wz, e = t - 20.4f; if (e <= 0) { m.light(mx, my, mz, 1.6f * p * (1 + e), GOLD, 1); return; }
        float ax = len - mx, az = -mz, d = Math.max(0.5f, (float) Math.sqrt(ax * ax + az * az)); ax /= d; az /= d;
        float whole = d + 5.0f * p, far = whole * ease(e / 4.5f), tail = smooth((t - 29) / 6), on = 1 - smooth((t - 31) / 5); if (on <= 0) return;
        for (int o = 0; o < 3; o++) {
            for (int j = 0; j <= 5; j++) for (int i = 0; i <= 12; i++) {
                int c = i % 12; float f = j / 5f, a = TAU * i / 12 + 0.5f * f + 0.15f * sin(t * 0.7f + c + 3 * f), g = mix(tail, 1, f), l = far * g * (o == 0 ? 1 : o == 1 ? 0.86f : 0.66f) * (j == 0 ? 1 : 0.62f + 0.62f * rnd(c, 150 + o)), r = (0.25f + 3.7f * (float) Math.pow(g, 0.8f) * ease(e / 4) * (o == 0 ? 1 : o == 1 ? 0.8f : 0.5f) * (0.8f + 0.35f * sin(c * 2.1f - t * 0.9f + 4 * f))) * p;
                float y = mix(my, 0.3f, f) + sin(a) * r, over = Math.min(0, y - (G + 0.06f)), side = cos(a) * (r - over * 0.7f);
                m.node(mx + ax * l - az * side, y - over, mz + az * l + ax * side, i * 0.21f + o * 0.3f, f * 1.7f - t * 0.24f, alpha(heat((o == 0 ? 0.58f : o == 1 ? 0.30f : 0.08f) + 0.34f * f), on * (1 - f * f * (0.75f + 0.25f * rnd(c, 155))) * (j == 0 ? 0.9f - 0.9f * tail : 1)));
            }
            m.net(FLAME, o == 2, 13);
        }
        float dx = ax, dz = az; along(dx, -my / whole, dz);
        for (int s = 0; s < 2; s++) { float q = clamp((e - 0.2f - 3 * s) / 6), o = ease(q); if (q > 0 && q < 1) crown(m, t, mx + ax * whole * 0.75f * o, my * (1 - 0.7f * o), mz + az * whole * 0.75f * o, 0.8f * p * o, (1.6f + 3.4f * o) * p, -1.8f * p, 0.05f, 0.02f + 0.22f * q, 1 - q * q, 12, 160 + s); }      // the pressure of it, torn into teeth
        for (int i = 0, n = m.some(14, 7); i < n; i++) { float q = frac(t * 0.17f + rnd(i, 171)), a = TAU * rnd(i, 172), r = (0.4f + 3 * q) * p * 0.8f, y = sin(a) * r, w = cos(a) * r, l = far * q; tongue(m, t, mx + ax * l - az * w, Math.max(G + 0.1f, my * (1 - q) + y), mz + az * l + ax * w, ax * 2.4f * p, sin(a) * 0.7f + 0.2f, az * 2.4f * p, 0.42f * p, 0.10f + 0.3f * q, 1, on * smooth(q * 6) * (1 - q * q), i); }
        m.light(mx + 0.3f * ax, my, mz + 0.3f * az, 1.3f * p, GOLD, on * (1 - tail));
        for (int i = 0, n = m.some(16, 7); i < n; i++) { float q = frac(t * 0.05f + rnd(i, 181)), a = TAU * rnd(i, 182), l = far * (0.45f + 0.7f * q); m.sprite(SMOKE, false, mx + ax * l + cos(a) * p, 0.6f + 3.0f * q * p, mz + az * l + sin(a) * p, (0.6f + 1.3f * q) * p, i + t * 0.03f, alpha(blend(SOOT, SMUT, q), 0.8f * smooth(e / 5) * smooth(q * 5) * (1 - q) * (1 - smooth((t - 38) / 6)))); }
    }

    private static void leoGround(MagicMesh m, float t, float x0, float z0, float stop, float z1, float len, float p) {
        dust(m, x0 + 1.2f * p, z0, (t - 9.6f) / 9, 3.4f * p, m.some(14, 7), 201); dust(m, stop + 1, z1 + 1.5f * p, (t - 18.2f) / 10, 3.8f * p, m.some(18, 8), 211); stones(m, stop + 1.5f * p, z1 + 2.5f * p, (t - 18.2f) / 11, 3.6f * p, 1.7f * p, 0.055f * p, m.some(9, 5), 221); stones(m, x0 + p, z0, (t - 5) / 10, 2.6f * p, 1.6f * p, 0.05f * p, m.some(7, 4), 231);
        scar(m, t, x0 + 1.5f * p, z0, 2.6f * p, t / 26, 241); scar(m, t, len + 0.4f, 0, 3.4f * p, (t - 21.8f) / 26, 251);
        for (int i = 0; i < 5; i++) {                                            // fire drips off it in the leap and stands burning along its way
            float f = (i + 0.7f) / 6.8f, at = t - 11 - 9 * f; if (at <= 0) continue;
            blaze(m, t, mix(x0 + 2, stop, f) + rnd(i, 260), mix(z0, z1, f * f) * 0.75f + (rnd(i, 261) - 0.5f) * 1.6f * p, (0.35f + 0.3f * rnd(i, 264)) * p, (1.0f + 0.9f * rnd(i, 262)) * p * ease(at / 3) * (1 - smooth((at - 6 - 5 * rnd(i, 263)) / 8)), 1, i * 5 + 9);
        }
        embers(m, t, len * 0.55f, G, -0.5f, len, 4.5f * p, 6 * p, m.some(30, 12), smooth((t - 10) / 6) * (1 - smooth((t - 42) / 7)), 271);
    }

    /** It falls apart: every part of the body goes up as a flame of its own, and what is left rains down as embers. */
    private static void leoFalls(MagicMesh m, float t, float e, float p) {
        if (e >= 1) return;
        float left = 1 - smooth((e - 0.35f) / 0.6f), o = ease(e * 1.4f);
        for (int i = 0, n = m.some(26, 12); i < n; i++) {
            on((rnd(i, 301) - 0.5f) * 14, 3 + 23 * rnd(i, 302), -22 + 50 * rnd(i, 303)); float lag = 0.25f * rnd(i, 304), q = clamp((e - lag) / 0.6f), l = (0.8f + 1.2f * rnd(i, 305)) * p * sin(3.1416f * clamp(0.12f + q));
            tongue(m, t, wx + 0.8f * q * (rnd(i, 306) - 0.5f), Math.max(G, wy + 1.9f * q * p), wz + 1.8f * q * (rnd(i, 307) - 0.5f) * p, 0.4f * l, l, 0.3f * l * (rnd(i, 308) - 0.5f), 0.36f * p * (1 - 0.6f * q), 0.10f + 0.45f * q, 1, q > 0 && q < 1 ? 1 - q * q : 0, i + 80);
        }
        for (int i = 0, n = m.some(44, 16); i < n; i++) { on((rnd(i, 311) - 0.5f) * 20, 4 + 24 * rnd(i, 312), -24 + 54 * rnd(i, 313)); float y = wy + (1.4f * o - 4.2f * e * e * (0.4f + rnd(i, 314))) * p; if (y < G + 0.03f) y = G + 0.03f; m.sprite(i % 4 == 0 ? LICK : SPARK, i % 4 != 0, wx + 1.6f * o * (rnd(i, 315) - 0.5f), y, wz + 2.6f * o * (rnd(i, 316) - 0.5f), (0.09f + 0.12f * rnd(i, 317)) * (1 - 0.6f * e), i + t * 0.2f, alpha(i % 4 == 0 ? SOOT : i % 3 == 0 ? GOLD : AMBER, left)); }
        for (int i = 0, n = m.some(14, 6); i < n; i++) { on((rnd(i, 321) - 0.5f) * 12, 8 + 16 * rnd(i, 322), -18 + 40 * rnd(i, 323)); m.sprite(SMOKE, false, wx, wy + 2.4f * o * p, wz, (0.6f + 1.2f * o) * p, i + e, alpha(blend(SOOT, SMUT, e), 0.75f * smooth(e * 6) * left)); }
    }

    // ------------------------------------------------------------------ along a line: a frame of its own for arm, ball and blast
    private static float ax, ay, az, sx, sy, sz, ux, uy, uz;
    private static void along(float dx, float dy, float dz) {
        float l = Math.max(1e-4f, (float) Math.sqrt(dx * dx + dy * dy + dz * dz)); ax = dx / l; ay = dy / l; az = dz / l;
        float h = Math.max(1e-4f, (float) Math.sqrt(ax * ax + az * az)); sx = -az / h; sy = 0; sz = ax / h; ux = sy * az - sz * ay; uy = sz * ax - sx * az; uz = sx * ay - sy * ax;
    }
    /** From x, y, z: {@code l} along the line, then {@code r} away from it at the angle {@code a}. */
    private static void at(float x, float y, float z, float l, float r, float a) { float c = cos(a) * r, d = sin(a) * r; wx = x + ax * l + sx * c + ux * d; wy = y + ay * l + sy * c + uy * d; wz = z + az * l + sz * c + uz * d; }

    /** Fire dragged behind something that flies: ragged sheets from its rim to the back, {@code r} its half width, {@code l} their length. */
    private static void drag(MagicMesh m, float t, float x, float y, float z, float r, float l, float flare, float on, int sides, int salt) {
        if (on < 0.03f) return;
        if (gas) { for (int i = 0, n = m.some(26, 13); i < n; i++) { float q = frac(i * 0.618f + t * 0.09f), a = i * 2.4f + 0.2f * t, L = l * (0.45f + 0.55f * rnd(i, salt)); at(x, y, z, 0.5f * r - 0.75f * l * q, r * (0.85f + 0.3f * flare * q), a); float X = wx, Y = Math.max(G + 0.05f, wy), Z = wz; at(0, 0, 0, -L, 0.25f * r + 0.2f * flare * q * r, a); flame(m, t, X, Y, Z, wx, wy + 0.12f * L, wz, r * (0.75f - 0.25f * q), 0.10f + 0.42f * q, on * smooth(q * 8 + 0.3f) * (1 - q * q), i + salt); } return; }
        for (int o = 0; o < 3; o++) {
            for (int j = 0; j <= 4; j++) for (int i = 0; i <= sides; i++) {
                int c = i % sides; float f = j / 4f, a = TAU * i / sides + 0.4f * f * sin(t * 0.8f + c), R = r * (o == 0 ? 1.12f : o == 1 ? 0.98f : 0.8f) * (j == 0 ? 0.55f : 1 + flare * f * (0.4f + 1.1f * rnd(c, salt + o)));
                at(x, y, z, (j == 0 ? 0.75f * r : 0.35f * r) - l * (o == 0 ? 1 : o == 1 ? 0.72f : 0.45f) * f * (0.45f + 0.8f * rnd(c, salt + 3 + o)) * (0.85f + 0.2f * sin(t * 1.4f + c * 2.1f)), R * (1 - 0.25f * f), a);
                m.node(wx, Math.max(G + 0.04f, wy), wz, i * 0.22f + o * 0.3f, f * 1.1f - t * 0.24f, alpha(heat((o == 0 ? 0.62f : o == 1 ? 0.33f : 0.08f) + 0.28f * f), on * (j == 0 ? 0.55f : 1 - 0.9f * f * f) * clear(wx - 0.5f, wy, wz)));
            }
            m.net(FLAME, false, sides + 1);
        }
    }

    /** Hard lines of speed, black and pale, that run beside a blow and never through its middle. */
    private static void speed(MagicMesh m, float t, float x, float y, float z, float l, float r0, float r1, float on, int n, int salt) {
        for (int i = 0; i < n && on > 0.03f; i++) {
            int beat = (int) (t * 0.8f) * 31 + i; float a = TAU * rnd(beat, salt), r = mix(r0, r1, rnd(beat, salt + 1)), s = l * rnd(beat, salt + 2) * 0.7f, d = l * (0.2f + 0.3f * rnd(beat, salt + 3)), w = (0.012f + 0.03f * rnd(beat, salt + 4)); boolean dark = i % 5 < 3;
            for (int q = 0; q <= 2; q++) { at(x, y, z, s + d * q / 2, r, a); if (wy < G + 0.05f) wy = G + 0.05f; m.point(wx, wy, wz, w * (q == 1 ? 1 : 0.1f) * (dark ? 1.6f : 1), alpha(dark ? 0xFF0A0405 : 0xFFFFD9A0, on * (dark ? 0.9f : 0.7f))); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
    }

    // ------------------------------------------------------------------ Calidos Brachium
    /** The way of the arm: out of her fist, wide to the right, and in from the side on to the target. */
    private static float ex, ez, tx, ty, tz;
    private static void bow(float f) {
        float g = 1 - f, a = g * g, b = 2 * g * f, c = f * f, my = 3.0f; wx = a * hx + b * ex + c * tx; wy = a * hy + b * my + c * ty; wz = a * hz + b * ez + c * tz;
        along(g * (ex - hx) + f * (tx - ex), g * (my - hy) + f * (ty - my), g * (ez - hz) + f * (tz - ez));
    }
    private static void calidos(MagicMesh m, float t, float dur, float len, float p) {
        float go = clamp((t - 3.2f) / 2.8f), hit = t - 6, away = smooth((t - 11) / 7), root = smooth((t - 9) / 7); go = go * go * (2 - go) * 0.6f + go * 0.4f;
        ex = len * 0.60f; ez = 5.0f * p; tx = len + 0.15f; ty = -0.05f; tz = 1.15f * p;
        fistGather(m, t, p);
        crater(m, t, hit, len, p, dur);
        if (go <= 0 || away >= 1) return;
        float grown = mix(0.07f, 0.190f, go) * p * (1 + 0.12f * smooth(hit + 1) * (1 - smooth(hit / 3))), big = 7.2f * grown;
        // the arm: thin at her own fist, a swelling forearm, a wrist; the fire runs forward in it all the time
        for (int o = 0; o < 2; o++) {
            for (int j = 0; j <= 11; j++) {
                float f = j / 11f, g = mix(root, 1, f); bow(g * go * 0.985f); float cx = wx, cy = wy, cz = wz, body = 0.10f + big * (0.14f * smooth(g * 3) + 0.46f * (float) Math.pow(sin(3.1416f * clamp(g * g * 0.86f + 0.04f)), 1.3f) + 0.26f * g) * (1 + 0.10f * sin(g * 14 - t * 1.6f));
                for (int i = 0; i <= 10; i++) { int c = i % 10; float a = TAU * i / 10 + 1.5f * g - t * 0.05f, R = body * (o == 0 ? 0.45f + 0.12f * rnd(c * 11 + j, 402) : 0.84f + 0.40f * rnd(c * 13 + j, 401)); at(cx, cy, cz, 0, R, a); m.node(wx, Math.max(G + 0.05f, wy), wz, o == 0 ? 0.5f : i / 5f, o == 0 ? 0.5f : g * 3.0f - t * 0.34f, alpha(o == 0 ? blend(GOLD, AMBER, 0.15f + 0.95f * rnd(c * 7 + j, 409) * smooth(g * 4)) : heat(0.10f + 0.36f * rnd(c * 5 + j, 408)), (1 - 0.8f * away) * (j == 0 || j == 11 ? 0 : o == 0 ? 1 : 0.7f) * clear(cx, cy, cz))); }
            }
            m.net(o == 0 ? SOFT : FLAME, false, 11);
        }
        for (int i = 0, n = m.some(76, 36); i < n; i++) {                        // flames all along it, laid back by the blow
            float q = frac(i * 0.618f + t * 0.06f), g = mix(root, 1, q); bow(g * go * 0.985f); float cx = wx, cy = wy, cz = wz, b = 0.10f + big * (0.14f * smooth(g * 3) + 0.46f * (float) Math.pow(sin(3.1416f * clamp(g * g * 0.86f + 0.04f)), 1.3f) + 0.26f * g), a = i * 2.4f + 0.05f * t, L = (0.35f + 1.35f * b) * (0.8f + 0.6f * rnd(i, 414)); at(cx, cy, cz, 0, 0.95f * b, a); float X = wx, Y = wy, Z = wz; at(0, 0, 0, -0.55f * L, 0.60f * L, a + 0.9f);
            flame(m, t, X, Math.max(G + 0.05f, Y), Z, wx, wy + 0.45f * L, wz, 0.55f * L, 0.10f + 0.34f * rnd(i, 415), go * smooth(q * 6) * smooth((1 - q) * 7) * (1 - away) * clear(cx, cy, cz), i + 400);
        }
        bow(go); size = grown; float X = wx, Y = wy, Z = wz;
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, 0.35f + 1.2f * (1 - go));
        FIST.draw(m, X - ax * 6 * size, Y - ay * 6 * size, Z - az * 6 * size, size, (float) Math.atan2(ax, az), -(float) Math.asin(ay), -99, 99, 0.1f, alpha(blend(0xFFFFE6B8, 0xFFFF8A3A, away * 1.6f), away > 0 ? 0.42f * (1 - away) : 1));
        drag(m, t, X - ax * 4 * size, Y - ay * 4 * size, Z - az * 4 * size, 7.6f * size, mix(3.4f, 2.0f, smooth(hit / 2)) * p, 0.5f + 0.7f * smooth(hit) * (1 - away), 1 - away, 12, 420);
        m.halo(X, Y, Z, 1.5f, 3.2f * p, alpha(RED, 0.45f * (1 - away)));
        along(1, 0, 0); speed(m, t, 0, 0.2f, 0, len + 3, 2.2f * p, 5.0f * p, smooth((t - 3) / 1) * (1 - smooth((t - 8.5f) / 2)), m.some(30, 14), 431);
    }
    /** Nothing thick may stand right at the eye. */
    private static float clear(float x, float y, float z) { x -= TX; z -= TZ; y -= EY; return smooth(((float) Math.sqrt(x * x + y * y + z * z) - NEAR) / 0.9f); }

    /** She draws the fist back and the fire of the whole place goes into it. */
    private static void fistGather(MagicMesh m, float t, float p) {
        float k = t / 3.8f; if (k >= 1.2f) return; float left = 1 - smooth((k - 0.95f) / 0.25f), in = smooth(k);
        for (int i = 0, n = m.some(16, 8); i < n; i++) {
            float q = clamp((k * 1.25f - 0.45f * rnd(i, 441)) / 0.8f); if (q <= 0 || q >= 1) continue; q *= q;       // each scrap leaves at its own time and is torn long on the way in
            float a = TAU * rnd(i, 444), up = 2.2f * rnd(i, 445) - 0.7f, r = (1.6f + 2.2f * rnd(i, 442)) * p * (1 - q), b = a + 1.6f * q, x = hx + cos(b) * r - 0.4f * q, y = Math.max(G + 0.12f, hy + up * (1 - q) * p), z = hz + Math.abs(sin(b)) * r, L = 0.45f + 0.5f * sin(3.1416f * q);
            tongue(m, t, x, y, z, (x - hx) * L + 0.1f, (y - hy) * L + 0.15f, (z - hz) * L + 0.1f, (0.10f + 0.24f * rnd(i, 446)) * p * (1 - 0.6f * q), 0.10f + 0.35f * (1 - q), 1, left * smooth(q * 9), i + 440);
        }
        m.light(hx, hy, hz, (0.5f + 1.0f * in) * p, AMBER, left * in);
        dust(m, 0, 0, t / 7, 2.4f * p, m.some(10, 6), 451);
    }

    /** What is left where it struck: the ground bursts, a ring runs out, the bowl burns. */
    private static void crater(MagicMesh m, float t, float hit, float len, float p, float dur) {
        if (hit <= -0.2f) return; float e = clamp(hit / (dur - 6)), b = hit / 9, flash = 1 - clamp(hit / 2.2f);
        scar(m, t, len, 0, 3.1f * p, e, 461); dust(m, len, 0, hit / 13, 5.4f * p, m.some(24, 10), 465); stones(m, len, 0, hit / 14, 4.2f * p, 2.6f * p, 0.048f * p, m.some(16, 7), 471); rim(m, len, 0, 2.5f * p, 0.075f * p, e, 11, 475); ringfire(m, t, len, 0, 2.5f * p, 1.15f * p * smooth((hit - 1) / 3) * (1 - smooth((e - 0.45f) / 0.45f)), 1, 478);
        if (flash > 0) { m.light(len, 0, 0, (gas ? 2.2f : 4.2f) * p * flash, GOLD, flash); }
        if (b > 0 && b < 1) {
            float o = ease(b * 1.4f);
            for (int s = 0; s < 2; s++) {                                        // the shock: one ring round the fist, one along the ground, both torn
                float R = (s == 0 ? 3.6f : 5.6f) * p * o, W = (0.9f - 0.5f * b) * p;
                for (int j = 0; j < 3; j++) for (int i = 0; i <= 24; i++) { int c = i % 24; float a = TAU * i / 24, r = R + (j == 0 ? -0.9f : j == 1 ? 0 : 0.6f) * W * (0.3f + 1.5f * rnd(c, 481 + s)), h = s == 0 ? 0 : (j == 1 ? 0.75f : 0.05f) * p * (0.4f + rnd(c, 483)) * (1 - b); if (s == 0) m.node(len - 0.6f - (j == 0 ? 0.8f : 0) * p, Math.max(G + 0.06f, sin(a) * r), cos(a) * r, i * 0.25f, j * 0.45f - t * 0.1f, alpha(j == 1 ? GOLD : RED, (1 - b) * (j == 1 ? 1 : 0.4f))); else m.node(len + cos(a) * r, G + 0.05f + h, sin(a) * r, i * 0.3f, j * 0.45f - t * 0.1f, alpha(j == 1 ? AMBER : RED, (1 - b) * (j == 1 ? 1 : 0.45f))); }
                m.net(FLAME, s == 0, 25);
            }
        }
        along(0.25f, 0, -1); float q0 = clamp(hit / 8), o0 = ease(q0 * 1.3f); if (q0 > 0 && q0 < 1) { crown(m, t, len, 0, 0, 0.5f * p * o0, (1.2f + 2.9f * o0) * p, 1.7f * p * o0, 0.22f, 0.02f + 0.5f * q0, 1 - q0 * q0, 15, 491); }      // it bursts out on the far side of the blow
        along(1, 0, 0);
        for (int i = 0, n = m.some(16, 7); i < n; i++) { float q = clamp((hit - 1.5f - 5 * rnd(i, 501)) / 15), a = i * 2.4f, r = (0.6f + 1.9f * ease(q)) * p; if (q > 0 && q < 1) m.sprite(SMOKE, false, len + cos(a) * r, -0.4f + 3.6f * ease(q) * p * (0.5f + 0.5f * rnd(i, 502)), sin(a) * r, (0.7f + 1.1f * q) * p, i + t * 0.03f, alpha(blend(SOOT, SMUT, q), 0.85f * smooth(q * 6) * (1 - q))); }
        embers(m, t, len, G + 0.1f, 0, 5 * p, 4.6f * p, 5 * p, m.some(26, 10), smooth(hit / 2) * (1 - smooth((e - 0.7f) / 0.3f)), 511);
        for (int i = 0, n = m.some(22, 9); i < n && hit > 0 && hit < 8; i++) { float q = hit / 8, a = TAU * rnd(i, 521), r = (0.6f + 4.4f * rnd(i, 522)) * p * ease(q), v = 0.5f * (1 - q); m.streak(SPARK, true, len - 0.4f, sin(a) * r + 0.4f - 2 * q * q, cos(a) * r, 0, sin(a) * v, cos(a) * v, 0.07f, alpha(RED, 0), alpha(i % 3 == 0 ? WHITE : GOLD, 1 - q)); }
    }

    // ------------------------------------------------------------------ Exploding Fireball: a pitch
    private static final float OUT = 4, IN = 10;
    private static void pitch(MagicMesh m, float t, float dur, float len, float p) {
        float k = clamp((t - OUT) / (IN - OUT)), r = 0.074f * p * 6, X = mix(hx, len - 0.4f, k), Y = mix(hy, 0, smooth(k * 2)), Z = mix(hz, 0, smooth(k * 2));
        if (t < OUT) { X = hx; Y = hy + 0.1f; Z = hz; }
        windup(m, t, p);
        blast(m, t, t - IN, len, 1.25f * p, dur);
        wake(m, t, k, len, p);
        if (t >= IN) return;
        along(1, 0, -hz / len); float grow = smooth(t / 2.4f) * (t < OUT ? 0.24f : mix(0.24f, 1, smooth(k * 2.2f)));
        PaintFigure.rest(); PaintFigure.bend(0, -t * (t < OUT ? 0.4f : 2.1f), 0.5f, 1.2f);
        PITCH.draw(m, X, Y, Z, 0.074f * p * grow, 1.5708f, 0, -99, 99, 0.1f, 0xFFFFFFFF);
        if (t >= OUT) { drag(m, t, X, Y, Z, r * 1.15f, 3.6f * p * smooth(k * 5), 0.5f, 1, 10, 601); speed(m, t, 0, 0, 0, len, 1.3f * p, 3.4f * p, smooth(k * 6), m.some(26, 10), 611); }
        m.light(X, Y, Z, 2.2f * r * grow, AMBER, 0.8f);
    }

    /** The wind-up: fire is rolled into a ball in his hand, then the arm comes over and leaves a scorched arc. */
    private static void windup(MagicMesh m, float t, float p) {
        float left = 1 - smooth((t - 3) / 1.2f);
        if (left > 0) for (int i = 0, n = m.some(9, 5); i < n; i++) { float q = frac(t * 0.22f + rnd(i, 621)), a = i * 2.4f + t * 0.7f, R = (0.9f * (1 - q) + 0.18f) * p; tongue(m, t, hx + cos(a) * R, hy + 0.1f + sin(a * 1.3f) * R * 0.6f, hz + sin(a) * R, -sin(a) * 0.6f * p, 0.35f * p, cos(a) * 0.6f * p, 0.14f * p, 0.12f + 0.3f * (1 - q), 1, left * sin(3.1416f * q) * smooth(t), i + 620); }
        float e = (t - 2.4f) / 5; if (e <= 0 || e >= 1) return; float to = clamp((t - 2.4f) / 2);
        for (int o = 0; o < 3; o++) {
            for (int q = 0; q <= 9; q++) { float f = q / 9f, a = mix(2.7f, 2.7f - 3.3f * to, f); m.point(0.1f + cos(a) * 0.85f, 0.05f + sin(a) * 0.85f, 0.42f + 0.05f * f, (o == 0 ? 0.24f : o == 1 ? 0.15f : 0.05f) * p * f * (1 - 0.5f * e), alpha(o == 0 ? SOOT : o == 1 ? RED : GOLD, (1 - e) * f * (1 - smooth(cos(a) * 3)))); }
            m.ribbon(FLAME, false, 3.0f, -t * 0.15f + o * 0.3f);
        }
        dust(m, 0.5f, 0, (t - 3.6f) / 7, 2 * p, m.some(9, 5), 631);
    }

    /** What the ball leaves on its way: a rope of dirty smoke with sparks in it, and the grass blown aside. */
    private static void wake(MagicMesh m, float t, float k, float len, float p) {
        if (k <= 0) return;
        for (int i = 0, n = m.some(34, 14); i < n; i++) {
            float f = (i + 0.5f) / n, q = (t - OUT - (IN - OUT) * f) / (11 + 4 * rnd(i, 641)); if (q <= 0 || q >= 1) continue; float a = f * 26 + 3 * rnd(i, 642), r = (0.45f + 0.95f * ease(q) * rnd(i, 643) + 0.2f) * p, x = mix(hx, len, f) + rnd(i, 644) - 0.5f;
            m.sprite(i % 3 == 0 ? CLOUD : SMOKE, false, x - 0.5f * q, mix(hy, 0, smooth(f * 2)) + sin(a) * r + 0.7f * q * p, mix(hz, 0, smooth(f * 2)) + cos(a) * r, (0.34f + 0.75f * ease(q)) * (0.6f + 0.7f * rnd(i, 645)) * p, i + q * 2, alpha(blend(blend(RED, SOOT, q * 12), SMUT, q), (i % 3 == 0 ? 0.7f : 0.95f) * (1 - q) * smooth(q * 14) * (1 - 0.75f * smooth((t - IN) / 3)) * smooth((x - 0.6f) / 1.6f)));
        }
        for (int i = 0, n = m.some(30, 12); i < n; i++) { float f = (i + rnd(i, 651)) / n, q = (t - OUT - (IN - OUT) * f) / 8; if (q <= 0 || q >= 1) continue; float a = TAU * rnd(i, 652), r = (0.2f + 1.3f * ease(q) * rnd(i, 653)) * p; m.streak(SPARK, true, mix(1.2f, len, f) - 0.8f * q, sin(a) * r - 1.1f * q * q, cos(a) * r, -0.45f * (1 - q), -0.12f, cos(a) * 0.12f, 0.055f, alpha(RED, 0), alpha(i % 3 == 0 ? WHITE : GOLD, 1 - q)); }
        for (int i = 0, n = m.some(18, 8); i < n; i++) { float f = (i + rnd(i, 661)) / n, q = (t - OUT - (IN - OUT) * f) / 9; if (q <= 0 || q >= 1) continue; m.sprite(SMOKE, false, mix(1.6f, len, f), G + 0.2f + 0.4f * q, (i % 2 == 0 ? 1 : -1) * (0.3f + 1.7f * ease(q)) * p, (0.3f + 0.6f * q) * p, i, alpha(blend(DUST, SMUT, q), 0.55f * (1 - q))); }
    }

    /** The blast: black spikes and a white heart for a moment, then a dirty cloud that burns inside, rolls up and goes to soot; clods fly and trail smoke. */
    private static void blast(MagicMesh m, float t, float hit, float len, float p, float dur) {
        if (hit <= 0) return; float e = clamp(hit / (dur - IN)), flash = 1 - clamp(hit / 2);
        scar(m, t, len, 0, 2.8f * p, e, 671); dust(m, len, 0, hit / 12, 5 * p, m.some(20, 9), 675); stones(m, len, 0, hit / 15, 4.4f * p, 3.0f * p, 0.05f * p, m.some(16, 7), 681); rim(m, len, 0, 2.0f * p, 0.055f * p, e, 9, 685);
        for (int i = 0, n = m.some(15, 8); i < n && hit < 5; i++) {               // spikes of ink and fire
            float a = TAU * (i + 0.7f * rnd(i, 691)) / n, q = hit / 5, L = (2.4f + 2.4f * rnd(i, 692)) * p * ease(q * 3), s = L * 0.55f * ease(q); for (int o = 0; o < 2; o++) { for (int j = 0; j <= 3; j++) { float f = j / 3f, R = mix(s, L, f); m.point(len - 0.3f, Math.max(G + 0.05f, 0.1f + sin(a) * R), cos(a) * R, (o == 0 ? 0.42f : 0.16f) * p * (1 - f) * (1 - q), alpha(o == 0 ? 0xFF080304 : RED, 1)); } m.ribbon(o == 0 ? SOFT : FLAME, false, 1, 0.5f); }
        }
        for (int o = 0; o < 3; o++) for (int i = 0, n = m.some(o == 0 ? 34 : 24, 9); i < n; i++) {   // the cloud, from its black skin to its heart
            float a = i * 2.4f, h = (i + 0.5f) / n, q = clamp((hit - 1.2f * rnd(i, 701)) / (15 + 9 * rnd(i, 702))); if (q <= 0 || q >= 1) continue; float u = ease(q * 2), R = (float) Math.sqrt(1 - (h * 1.5f - 0.5f) * (h * 1.5f - 0.5f) * 0.8f) * (o == 0 ? 2.3f : o == 1 ? 1.9f : 1.3f) * p * u * (0.6f + 0.4f * rnd(i, 704)), y = -0.8f + (h * 3.0f * u + 2.2f * q * q + 0.7f * q) * p, w = (0.6f + 0.7f * rnd(i, 703)) * (o == 0 ? 1.25f : o == 1 ? 0.95f : 0.7f) * p * (0.35f + 0.65f * u);
            float cold = o == 0 ? 1.01f : o == 1 ? 0.42f + 1.3f * q : 0.10f + 1.7f * q, there = o == 0 ? 0.95f * (1 - q * q) : 1 - smooth(q * (o == 1 ? 1.4f : 1.9f)); if (there < 0.03f) continue;
            m.sprite(SMOKE, false, len + cos(a) * R * 0.8f - o * 0.3f, Math.max(G + 0.3f, y), sin(a) * R, w, i * 1.7f + o + 1.4f * q * (i % 2 == 0 ? 1 : -1), alpha(cold > 1 ? blend(SOOT, SMUT, q) : heat(cold), there));
        }
        along(-1, 0, 0); for (int s = 0; s < 2; s++) { float q = clamp((hit - 1.6f * s) / (7 + 3 * s)), o = ease(q * 1.4f); if (q > 0 && q < 1) crown(m, t, len, 0.1f + 0.5f * s, 0, 0.35f * p, (1.3f + (2.6f - 0.7f * s) * o) * p, 1.0f * p, 0.20f + 0.35f * s, 0.02f + 0.6f * q, 1 - q * q, 13, 711 + s * 7); }
        for (int i = 0; i < 7; i++) {                                             // clods that drag smoke and fire in an arc
            float a = TAU * (i + 0.6f * rnd(i, 721)) / 7, v = (3.4f + 2.6f * rnd(i, 722)) * p, h = (2.4f + 2.2f * rnd(i, 723)) * p, q = hit / 13; if (q >= 1) break;
for (int j = 0; j <= 6; j++) { float f = Math.max(0, q - 0.30f * (1 - j / 6f)); m.point(len + cos(a) * v * f, Math.max(G + 0.05f, G + 4 * h * f * (1 - f) + 0.8f * (1 - f)), sin(a) * v * f, 0.30f * p * (1 - 0.6f * j / 6f), alpha(j == 6 ? AMBER : j == 5 ? RED : SOOT, (1 - q) * j / 6f)); } m.ribbon(FLAME, false, 2.2f, i * 0.3f);
        }
        m.light(len, 0.2f, 0, 3.4f * p * flash, GOLD, flash); along(0.02f, 1, 0); float w0 = clamp(hit / 7), w1 = ease(w0 * 1.3f); if (w0 < 1) crown(m, t, len, G + 0.08f, 0, 3.2f * p * w1, (0.6f + 4.4f * w1) * p, 0.7f * p * (1 - w0), 0, 0.12f + 0.4f * w0, 1 - w0, 20, 741);
        embers(m, t, len, G + 0.2f, 0, 4 * p, 5 * p, 4 * p, m.some(24, 10), smooth(hit / 2) * (1 - smooth((e - 0.65f) / 0.35f)), 731);
    }

    // ------------------------------------------------------------------ Mereoleona: arms of fire and what they leave
    private static final float[] c3 = new float[12];
    private static void curve(float x0, float y0, float z0, float x1, float y1, float z1, float x2, float y2, float z2) { c3[0] = x0; c3[1] = y0; c3[2] = z0; c3[3] = x1; c3[4] = y1; c3[5] = z1; c3[6] = x2; c3[7] = y2; c3[8] = z2;
        float a = x1 - x0, b = y1 - y0, c = z1 - z0, d = x2 - x1, e = y2 - y1, f = z2 - z1; c3[9] = b * f - c * e; c3[10] = c * d - a * f; c3[11] = a * e - b * d; float l = (float) Math.sqrt(c3[9] * c3[9] + c3[10] * c3[10] + c3[11] * c3[11]); if (l < 1e-3f) c3[9] = 0; for (int i = 9; i < 12 && l >= 1e-3f; i++) c3[i] /= l; }
    /** A place on the last {@link #curve}, and the line there. */
    private static void go(float f) {
        float g = 1 - f, a = g * g, b = 2 * g * f, c = f * f; wx = a * c3[0] + b * c3[3] + c * c3[6]; wy = a * c3[1] + b * c3[4] + c * c3[7]; wz = a * c3[2] + b * c3[5] + c * c3[8];
        along(g * (c3[3] - c3[0]) + f * (c3[6] - c3[3]), g * (c3[4] - c3[1]) + f * (c3[7] - c3[4]), g * (c3[5] - c3[2]) + f * (c3[8] - c3[5]));
        if (c3[9] != 0 || c3[10] != 0 || c3[11] != 0) { sx = c3[9]; sy = c3[10]; sz = c3[11]; ux = sy * az - sz * ay; uy = sz * ax - sx * az; uz = sx * ay - sy * ax; }      // the same side all along, so the skin does not twist where it stands upright
    }

    /** An arm of fire along the {@link #curve}, grown to {@code go}, burnt away behind {@code root}; its fist is {@code big} blocks from the middle to the knuckle side. {@code away} 0..1: it goes to pieces. */
    private static void arm(MagicMesh m, float t, float grown, float root, float big, float away, PaintFigure fist, int salt) {
        if (grown <= 0.02f || away >= 1) return;
        for (int o = 0; o < 3; o++) {
            for (int j = 0; j <= 7; j++) {
                float g = mix(root, 1, j / 7f); go(g * grown * 0.97f); float cx = wx, cy = wy, cz = wz, body = big * (0.24f + 0.62f * (float) Math.pow(sin(3.1416f * clamp(g * g * 0.86f + 0.06f)), 1.3f) + 0.20f * g);
                for (int i = 0; i <= 8; i++) {
                    int c = i % 8; float a = TAU * i / 8 + 1.5f * g - t * 0.05f, R = body * (o == 0 ? 1.25f : o == 1 ? 1 : 0.68f) * (1 + (o == 0 ? 0.75f : 0.36f) * (rnd(c * 13 + j, salt + o) - 0.45f)); at(cx, cy, cz, 0, R, a);
                    m.node(wx, Math.max(G + 0.05f, wy), wz, i / 8f * 2 + o * 0.3f, g * 2.6f - t * 0.32f, alpha(heat((o == 0 ? 0.62f + 0.12f * sin(c * 2f) : o == 1 ? 0.36f : 0.10f) + (fist == COLD ? 0.17f : 0) + 0.30f * (1 - g) * rnd(c * 5 + j, salt + 4)), (1 - 0.8f * away) * (j == 0 ? 0 : j == 1 ? 0.7f : 1) * clear(cx, cy, cz)));
                }
            }
            m.net(FLAME, false, 9);
        }
        go(grown); size = big / 7.2f; float X = wx, Y = wy, Z = wz, fx = ax, fy = ay, fz = az;
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, salt * 0.7f);
        fist.draw(m, X - fx * 6 * size, Y - fy * 6 * size, Z - fz * 6 * size, size, (float) Math.atan2(fx, fz), -(float) Math.asin(fy), fy < -0.7f ? -99 : G - Y, 99, 0.1f, alpha(blend(fist == COLD ? 0xFFFFFFFF : fy < -0.7f ? 0xFFFF8A3C : 0xFFFFE6B8, AMBER, away * 0.8f), away > 0 ? 0.42f * (1 - away) : 1));
        for (int i = 0, n = fy < -0.7f ? 11 : fist == COLD ? 4 : 6; i < n; i++) { along(fx, fy, fz); float a = TAU * (i + 0.7f * rnd(i, salt + 31)) / n + salt, L = (0.9f + 1.0f * rnd(i, salt + 32)) * big; at(0, 0, 0, -0.9f * L, 0.55f * L, a); float vx = wx, vy = wy, vz = wz; at(X, Y, Z, (n > 6 ? 9 * rnd(i, salt + 33) - 1 : 4.5f + 2 * rnd(i, salt + 33)) * size, (n > 6 ? 7.5f : 5.5f) * size, a); tongue(m, t, wx, Math.max(G + 0.1f, wy), wz, vx, vy, vz, 0.30f * big, 0.16f + 0.22f * rnd(i, salt + 34), 0, 1 - away, i + salt); }      // torn fire over the knuckles
        drag(m, t, X - fx * 4 * size, Y - fy * 4 * size, Z - fz * 4 * size, 7.6f * size, 3.2f * big, 0.6f, 1 - away, 9, salt + 9);
    }

    /** A finger or a claw of fire along the {@link #curve}: wide and torn where it comes out, a point at the end. {@code cold} 0 white .. 0.5 dark. */
    private static void claw(MagicMesh m, float t, float grown, float w, float cold, float on, int skins, int salt) { claw(m, t, grown, w, cold, 0.42f, on, skins, salt); }
    /** {@code edge}: how much darker the skin is than the heart. */
    private static void claw(MagicMesh m, float t, float grown, float w, float cold, float edge, float on, int skins, int salt) {
        if (grown <= 0.03f || on < 0.03f) return; float l = (float) Math.sqrt((c3[6] - c3[0]) * (c3[6] - c3[0]) + (c3[7] - c3[1]) * (c3[7] - c3[1]) + (c3[8] - c3[2]) * (c3[8] - c3[2]));
        for (int o = 0; o < skins; o++) {
            for (int j = 0; j <= 7; j++) {
                float f = j / 7f; go(f * grown * (o == 0 ? 1 : 0.94f)); float cx = wx, cy = wy, cz = wz, R0 = w * (o == 0 ? 1 : o == 1 ? 0.72f : 0.42f) * (1.25f * (1 - f) * (1 - f) + 0.85f * (1 - f * f) * (0.55f + 0.45f * f) + 0.03f);
                for (int i = 0; i <= 6; i++) { int c = i % 6; at(cx, cy, cz, (rnd(c * 3 + j, salt + 2) - 0.5f) * 0.5f * w, R0 * (0.62f + 0.8f * rnd(c * 11 + j, salt + o)), TAU * i / 6 + f + salt); m.node(wx, Math.max(G + 0.03f, wy), wz, i * 0.33f + o * 0.3f, f * grown * l / (4.2f * w) - t * 0.16f, alpha(heat(cold + (o == 0 ? edge : o == 1 ? 0.48f * edge : 0) + 0.22f * f * (1 - cold) + 0.16f * (rnd(c * 5 + j, salt + 6) - 0.5f)), on * (j == 0 ? 0.15f : j == 1 ? 0.75f : 1) * clear(cx, cy, cz) * eyes(wx, wy, wz))); }
            }
            m.net(FLAME, false, 7);
        }
    }

    /** Where a fist lands: the fire flies on past it, white in the middle, with black splinters. */
    private static void smack(MagicMesh m, float t, float hit, float x, float y, float z, float p, int salt) {
        float q = hit / 5; if (q <= 0 || q >= 1) return; float o = ease(q * 1.4f);
        crown(m, t, x, y, z, 0.25f * p * o, (0.8f + 1.9f * o) * p, 1.5f * p * o, 0.10f, 0.0f + 0.45f * q, 1 - q * q, 10, salt); m.light(x, y, z, 2.2f * p * (1 - q), WHITE, 1 - q);
        for (int i = 0; i < 7; i++) { float a = TAU * (i + rnd(i, salt)) / 7, l = (1.2f + 2.0f * rnd(i, salt + 1)) * p, s = o * 1.6f * p; for (int j = 0; j <= 2; j++) { at(x, y, z, -0.2f, s + l * j / 2 * (1 - q), a); m.point(wx, Math.max(G + 0.05f, wy), wz, 0.09f * p * (j == 1 ? 1 : 0.1f) * (1 - q), i % 2 == 0 ? 0xFF080304 : GOLD); } m.ribbon(SOFT, false, 0, 0.5f); }
    }

    private static final float[] FROM = {2.5f, 4.6f, 5.4f, -1.0f, 2.2f, -6.8f, 6.0f, 4.4f, -3.0f, -1.6f, 0.9f, 6.8f, -1.2f, 9.6f, 1.2f};
    /** Brachium Barrage: no arm of hers is near it. The fists come out of the air round the target, one after the other from other sides, and the last one straight from above. */
    private static void barrage(MagicMesh m, float t, float dur, float p) {
        for (int i = 0, n = m.some(22, 9); i < n && t < 17; i++) {                // the blows between that nobody can count
            float T = 0.8f + 15 * (i + rnd(i, 801)) / n, q = (t - T) / 2.4f; if (q <= 0 || q >= 1) continue; float a = TAU * rnd(i, 802), e = 0.1f + 1.1f * rnd(i, 803), l = 5.2f * p * (1 - q) + 0.7f, x = cos(a) * cos(e) * l, y = sin(e) * l - 0.3f, z = sin(a) * cos(e) * l, w = (0.25f + 0.2f * rnd(i, 804)) * p;
            tongue(m, t, x, y, z, x * 0.55f, y * 0.55f, z * 0.55f, w, 0.0f, 1, sin(3.1416f * q), i + 800); m.sprite(SMOKE, false, x, y, z, w * 1.1f, i, alpha(WHITE, 1)); m.sprite(SMOKE, false, x * 1.08f, y * 1.08f, z * 1.08f, w * 1.7f, i + 1, alpha(AMBER, 0.8f));
        }
        for (int k = 0; k < 5; k++) {
            boolean last = k == 4; float T = last ? 17 : 2 + 4 * k, go = clamp((t - T + 2.4f) / 2.4f), hit = t - T, away = smooth((hit - (last ? 4 : 1.6f)) / (last ? 6 : 3.4f)); if (go <= 0 || away >= 1) { smack(m, t, hit, 0, last ? G + 0.6f : 0, 0, p, 810 + k); continue; }
            float fx = FROM[k * 3] * p, fy = FROM[k * 3 + 1] * p, fz = FROM[k * 3 + 2] * p, d = (float) Math.sqrt(fx * fx + fy * fy + fz * fz), s = last ? 0.2f : 0.55f * p; go *= go;
            curve(fx * 1.25f, fy * 1.1f, fz * 1.25f, fx * 0.5f + fz * 0.22f, fy * 0.6f + (last ? 0 : 1.2f * p), fz * 0.5f - fx * 0.22f, fx / d * s, last ? G + 0.9f * p : fy / d * s, fz / d * s);
            arm(m, t, go, smooth((hit - 0.5f) / 4) * 0.8f, (last ? 1.55f : 0.95f) * p, away, RAW, 820 + k * 12); go(1); smack(m, t, hit, 0, last ? G + 0.6f : 0, 0, (last ? 1.6f : 1) * p, 810 + k);
        }
        along(1, 0, 0); speed(m, t, -7, 0, 0, 12, 2.6f * p, 5.5f * p, smooth(t / 2) * (1 - smooth((t - 18) / 4)), m.some(20, 8), 871);
        float e = (t - 17) / (dur - 17); if (e <= 0) return;
        scar(m, t, 0, 0, 2.7f * p, e, 881); dust(m, 0, 0, (t - 17) / 12, 4.6f * p, m.some(18, 8), 883); stones(m, 0, 0, (t - 17) / 13, 3.8f * p, 3.0f * p, 0.055f * p, m.some(12, 6), 886); rim(m, 0, 0, 2.0f * p, 0.07f * p, e, 9, 889); embers(m, t, 0, G, 0, 5 * p, 4 * p, 5 * p, m.some(18, 8), 1 - e, 893);
    }

    /** A pillar of fire that is torn and leans: {@code turns} makes it wind. Its foot spreads, its top falls to rags. */
    private static void pillar(MagicMesh m, float t, float x, float z, float r, float h, float lx, float lz, float turns, float cold, float on, int sides, int skins, int salt) {
        if (on < 0.03f || h < 0.1f) return;
        for (int o = 0; o < skins; o++) {
            for (int j = 0; j <= 6; j++) for (int i = 0; i <= sides; i++) {
                int c = i % sides; float f = j / 6f, a = TAU * i / sides + turns * f * TAU - t * 0.10f * turns + 0.3f * sin(t * 0.5f + c + 4 * f) * f, H = h * (o == 0 ? 1 : o == 1 ? 0.78f : 0.55f) * (0.62f + 0.6f * rnd(c, salt + o)), R = r * (o == 0 ? 1 : o == 1 ? 0.76f : 0.48f) * (1.5f * (1 - f) * (1 - f) * (1 - f) + 0.55f + 0.5f * sin(3.1416f * f) - 0.35f * f) * (0.72f + 0.6f * rnd(c * 7 + j, salt + 3)), s = f * f * (0.8f + 0.2f * sin(t * 0.4f));
                m.node(x + cos(a) * R + lx * s, G + 0.03f + H * f, z + sin(a) * R + lz * s, i * (2.2f / sides) * Math.max(1, r * 0.8f) + o * 0.3f, f * 0.30f * h - t * 0.20f, alpha(heat(cold + (o == 0 ? 0.52f : o == 1 ? 0.27f : 0) + 0.26f * f * f + (o == 0 ? 0.2f * (rnd(c, salt + 5) - 0.5f) : 0)), on * (j == 0 ? 0.6f : 1 - 0.88f * f * f * f) * clear(x + cos(a) * R, G + H * f, z + sin(a) * R)));
            }
            m.net(FLAME, false, sides + 1);
        }
    }

    /** For the caster's own eyes only: the lasting fire stays in view. It licks up along the lower edge, higher to both sides, burns on the fists and drifts past; the middle stays free. */
    private static void inside(MagicMesh m, float t, float on, float p, int salt) {
        if (!mine || on < 0.03f) return; float near = NEAR; NEAR = -9;
        for (int i = 0; i < 12; i++) {
            int d = i % 2 * 2 - 1; float q = frac(t * 0.065f + (i / 2) * 0.382f + i % 2 * 0.5f), side = 0.35f + 1.75f * (i / 2 + rnd(i, salt + 2)) / 6, x = 1.7f + 0.5f * rnd(i, salt + 3), L = (0.28f + 0.42f * side) * (0.7f + 0.6f * rnd(i, salt + 4));
            tongue(m, t + i * 5, x, EY - 1.02f + 0.16f * side + 0.14f * q, d * side, 0.10f, L * (0.6f + 0.6f * q), d * 0.22f * L, 0.15f + 0.05f * side, 0.04f + 0.30f * q, 0.35f * q, on * smooth(q * 4) * (1 - q * q), i + salt);
        }
        for (int d = -1; d <= 1; d += 2) for (int i = 0; i < 3; i++) { float q = frac(t * 0.10f + i / 3f), b = 0.02f * sin(t * 0.25f + d); tongue(m, t + i * 4, 1.05f - 0.16f * i, EY - 0.62f + b - 0.05f * i, d * (0.70f + 0.05f * i), -0.10f, 0.26f + 0.12f * q, d * 0.10f, 0.10f, 0.02f + 0.3f * q, 0, on * (1 - q * q), i + salt + 20 + d); }      // the fists
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float q = frac(t * 0.035f + rnd(i, salt + 5)), z = (0.9f + 1.6f * rnd(i, salt + 6)) * (i % 2 == 0 ? 1 : -1); m.sprite(SMOKE, false, 2.6f, EY - 1.0f + 2.2f * q, z + 0.2f * sin(t * 0.1f + i), 0.30f + 0.3f * q, i + q, alpha(blend(WINE, SOOT, q), 0.30f * on * smooth(q * 4) * (1 - q))); }
        embers(m, t, 2.4f, EY - 1.0f, 0, 2.2f, 2.0f, 3.6f, m.some(14, 6), on, salt + 30); NEAR = near;
    }

    /** What stays on her: licks from legs to shoulders, a broken ring of fire where she burns others, embers. Low in front of the eyes. */
    private static void mantle(MagicMesh m, float t, float dur, float from, float ring, float p, float h, int salt) {
        float on = smooth((t - from) / 6) * (1 - smooth((t - dur + 8) / 8)); if (on <= 0) return; inside(m, t, on, p, salt + 40);
        for (int i = 0, n = mine ? 0 : m.some(13, 7); i < n; i++) { if (ring <= 0 && i % 3 > 0) continue; float q = frac(t * 0.07f + rnd(i, salt)), a = i * 2.4f + 0.3f * q, y = G + 0.1f + (cos(a) > -0.2f ? 0.55f : 1.5f) * rnd(i, salt + 1), r = 0.38f + 0.12f * rnd(i, salt + 2), L = (0.5f + 0.6f * rnd(i, salt + 3)) * p * (cos(a) > -0.2f ? 0.55f : 1); tongue(m, t, cos(a) * r, y + 0.2f * q, sin(a) * r, cos(a) * L * 0.4f, L, sin(a) * L * 0.4f, 0.24f * p, 0.06f + 0.22f * q, 0.5f * q, on * smooth(q * 5) * (1 - q * q), i + salt); }
        if (ring > 0) { ringfire(m, t, 0, 0, ring, h * on, on, salt + 9); m.sign(SOFT, true, 0, G + 0.04f, 0, 0, 1, 0, ring * 1.25f, 0, alpha(RED, 0.45f * on)); m.sign(SMOKE, false, 0, G + 0.02f, 0, 0, 1, 0, ring * 1.15f, salt, alpha(SOOT, 0.75f * on)); }
        embers(m, t, 0, G, 0, Math.max(2, ring * 2), 3.0f * p, Math.max(2, ring * 2), m.some(18, 7), on, salt + 20); m.halo(0, 0, 0, 0.8f, 1.7f * p, alpha(RED, 0.40f * on));
    }

    /** Purgatory: her orange fire creeps back into her and goes out. Then it comes back blue, all at once: two arms as high as a house stand up at her sides and strike their fists together over her head, in front of her. */
    private static void purgatory(MagicMesh m, float t, float dur, float p) {
        boolean own = mine; float near = NEAR; start(0, G, EY); gas = true; mine = own; NEAR = near; float in = clamp(t / 5.2f);
        for (int i = 0, n = m.some(15, 8); i < n && in < 1; i++) { float q = clamp(in * 1.35f - 0.35f * rnd(i, 901)), a = TAU * (i + rnd(i, 902)) / n + 1.2f * q, r = (4.6f * (0.5f + 0.7f * rnd(i, 903)) * (1 - q * q) + 0.4f) * p, L = (1.0f + 1.3f * rnd(i, 904)) * p; tongue(m, t, cos(a) * r, G + 0.15f + 0.5f * q, sin(a) * r, cos(a - 0.5f) * L, 0.45f * L * (1 + q), sin(a - 0.5f) * L, 0.26f * p, 0.05f + 0.6f * q, 0, smooth(t) * (1 - smooth((q - 0.8f) / 0.2f)), i + 900); }
        m.sign(SMOKE, false, 0, G + 0.02f, 0, 0, 1, 0, 3.6f * p * ease(t / 5), 2, alpha(SOOT, 0.9f * (1 - smooth((t - 20) / 10))));
        start(1, G, EY); gas = true; mine = own; NEAR = near; float e = t - 5; if (e <= 0) return; float meet = smooth((t - 12.2f) / 2.2f), gone = smooth((t - 17) / 6), w = e / 7; meet *= meet;
        for (int s = -1; s <= 1; s += 2) {
            float rise = smooth((t - 5.2f) / 5); curve(4.2f * p, G, s * 2.7f * p, mix(5.6f, 5.8f, meet) * p, 1.8f * p, s * mix(5.6f, 5.4f, meet) * p, mix(6.4f, 7.2f, meet) * p, mix(mix(2.2f, 5.2f, rise), 3.6f, meet) * p, s * mix(3.6f, 0.95f, meet) * p); arm(m, t, ease((t - 5.2f) / 3.4f), 0.55f * gone, 1.2f * p, gone, COLD, 920 + s * 6);
            for (int i = 0; i < 5 && gone < 1; i++) { go(0.2f + 0.17f * i); float L = (1.4f + 1.1f * rnd(i, 915 + s)) * p; tongue(m, t, wx, wy, wz + s * 0.5f * p, 0.2f * L, L * 0.8f, s * 0.75f * L, 0.36f * p, 0.05f + 0.1f * i, 0, smooth((t - 8.5f) / 2) * (1 - gone), i + 912 + s * 6); }
            blaze(m, t, 4.2f * p, s * 2.7f * p, 1.0f * p, 2.3f * p * ease(e / 2) * (1 - gone), 1 - gone, 941 + s); blaze(m, t + 5, 5.2f * p, s * 3.8f * p, 0.6f * p, 1.3f * p * ease(e / 3) * (1 - gone), 1 - gone, 945 + s);
        }
        for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 3 && t > 7 && gone < 1; i++) { float L = (1.2f + 0.8f * rnd(i, 951)) * p; tongue(m, t, (mix(6.0f, 6.8f, meet) + 0.5f * i) * p, mix(6.2f, 4.6f, meet) * p, s * (mix(3.9f, 1.1f, meet) + 0.3f * i) * p, -0.3f * L, L, s * 0.5f * L, 0.34f * p, 0.04f + 0.08f * i, 0, smooth((t - 7) / 2) * (1 - gone), i + 950 + s * 3); }
        float hit = t - 14.4f; along(0, 0, 1); smack(m, t, hit, 7.3f * p, 3.7f * p, 0, 1.7f * p, 931);
        if (hit > 0 && hit < 8) for (int i = 0, n = m.some(13, 6); i < n; i++) { float a = TAU * (i + rnd(i, 933)) / n, q = hit / 8, r = 4.2f * p * ease(q); tongue(m, t, 7.2f * p + cos(a) * r * 0.5f, 3.7f * p + sin(a) * r * 0.7f - 2.5f * q * q * p, sin(a * 2 + 1) * r * 0.6f, cos(a) * 1.5f * p, sin(a) * 1.5f * p, 0.8f * sin(a * 2 + 1) * p, 0.30f * p, 0.05f + 0.5f * q, 1, 1 - q * q, i + 930); }
        along(0.02f, 1, 0); if (w < 1) crown(m, t, 0, G + 0.08f, 0, (1.0f + 2.6f * ease(w)) * p, (1.6f + 3.4f * ease(w)) * p, 1.5f * p * (1 - w), 0, 0.05f + 0.4f * w, 1 - w * w, 18, 936);
        stones(m, 0, 0, e / 14, 3.6f * p, 2.6f * p, 0.04f * p, m.some(9, 5), 938); m.light(0, 0.5f, 0, 4 * p * (1 - clamp(e / 3)), WHITE, 1 - clamp(e / 3));
        mantle(m, t, dur, 17, 3.2f * p, p, 0.85f * p, 940);
    }

    /** The Abyss: the ground goes black and a wall of dark blue fire runs out from her. What it took is drawn back into the hole, and a hand comes up out of it, five claws higher than a tree, black outside and white within; it closes over her and sinks back with everything it holds. */
    private static void abyss(MagicMesh m, float t, float dur, float p) {
        float out = ease(t / 5), R = 7 * p * out, back = clamp((t - 6) / 6), pit = 1 - smooth((t - Math.min(dur, 66) * 0.62f) / 10);
        for (int k = 0; k < 3; k++) m.sign(SMOKE, false, 0, G + 0.02f + 0.01f * k, 0, 0, 1, 0, R * (1.15f - 0.25f * k), k * 2.1f, alpha(SOOT, pit)); m.sign(CRACK, true, 0, G + 0.07f, 0, 0, 1, 0, R * 0.95f, 1, alpha(blend(GOLD, RED, t / 9), pit * (1 - smooth((t - 14) / 14))));
        float wall = 1 - smooth((t - 4) / 4); if (wall > 0) { ringfire(m, t, 0, 0, R, 3.0f * p * wall * smooth(t), wall, 951); ringfire(m, t + 9, 0, 0, R * 0.86f, 2.0f * p * wall * smooth(t), wall, 954); }
        dust(m, 0, 0, t / 9, 8 * p, m.some(20, 9), 957); stones(m, 0, 0, t / 15, 6.5f * p, 2.2f * p, 0.04f * p, m.some(12, 6), 960);
        for (int i = 0, n = m.some(22, 9); i < n && back > 0 && back < 1; i++) { float q = clamp(back * 1.5f - 0.5f * rnd(i, 964)), a = TAU * (i + rnd(i, 965)) / n + 1.4f * q * q, r = (6.6f * (0.6f + 0.4f * rnd(i, 966)) * (1 - q * q) + 1.6f) * p, L = (2.0f + 2.2f * rnd(i, 967)) * p; tongue(m, t, cos(a) * r, G + 0.12f, sin(a) * r, cos(a - 0.35f) * L, 0.10f * L, sin(a - 0.35f) * L, 0.24f * p, 0.12f + 0.3f * (1 - q), 1, smooth(q * 8) * (1 - smooth((q - 0.85f) / 0.15f)), i + 960); }
        float shut = smooth((t - 17) / 4), down = smooth((t - 22.5f) / 5); down *= down; shut *= shut;
        for (int i = 0; i < 5 && down < 1; i++) {
            float up = ease((t - 10.5f - 0.7f * rnd(i, 975)) / 3.2f), a = CLAW[i * 3], h = CLAW[i * 3 + 1] * p, r = (i == 0 || i == 4 ? 5.4f : 4.4f) * p, out1 = r + 3.0f * p; if (up <= 0) continue; float sink = 10 * p * down, reach = mix(4.6f, 0.9f, shut) * p, top = mix(h, h * 0.62f, shut);
            curve(cos(a) * r, G - sink, sin(a) * r, cos(a) * mix(out1, out1 - p, shut), G + h * 0.62f - sink, sin(a) * mix(out1, out1 - p, shut), cos(a) * reach, G + top - sink, sin(a) * reach);
            claw(m, t, up, CLAW[i * 3 + 2] * p, 0.13f, 0.76f, 1 - down, 3, 971 + i * 9); blaze(m, t, cos(a) * r, sin(a) * r, 1.0f * p, 1.7f * p * up * (1 - down), 1 - down, 981 + i);
        }
        along(0.02f, 1, 0); float e = (t - 10.5f) / 7, fell = (t - 26) / 9; if (e > 0 && e < 1) { crown(m, t, 0, G + 0.08f, 0, 3.0f * p, (3.6f + 2.4f * ease(e)) * p, 1.6f * p * (1 - e), 0, 0.10f + 0.4f * e, 1 - e * e, 18, 985); stones(m, 0, 0, (t - 10.5f) / 16, 5 * p, 4 * p, 0.05f * p, m.some(12, 6), 987); }
        if (fell > 0 && fell < 1) crown(m, t, 0, G + 0.08f, 0, (1.0f + 1.8f * ease(fell)) * p, (1.4f + 3.6f * ease(fell)) * p, 0.8f * p * (1 - fell), 0, 0.15f + 0.4f * fell, 1 - fell, 16, 991);
        mantle(m, t, dur, 24, 4.5f * p, 1.1f * p, 1.0f * p, 994);
    }
    /** The claws of the hand from below: where round her, how high, how thick. The gap in front and the one behind her are wider. */
    private static final float[] CLAW = {0.62f, 9.0f, 0.95f, 1.30f, 11.5f, 1.05f, 2.02f, 9.6f, 0.90f, 4.38f, 10.6f, 1.0f, 5.50f, 6.5f, 1.2f};

    /** Hellfire Incarnate: she stops being a body. A wall of heat runs out, and out of her back a giant without legs tears itself up into the air, chest and hair of fire, spreads its arms, howls, and burns out from the hands inward. */
    private static void hellfire(MagicMesh m, float t, float dur, float p) {
        float w = clamp(t / 8), o = ease(w * 1.4f), up = ease((t - 1.5f) / 5), howl = smooth((t - 8) / 2) * (1 - smooth((t - 17) / 3)), fall = clamp((t - 19) / 8), shiver = 0.05f * sin(t * 2.6f) * howl * p;
        along(0.02f, 1, 0); if (w < 1) { crown(m, t, 0, G + 0.08f, 0, (1.0f + 6.6f * o) * p, (1.8f + 7.6f * o) * p, 2.2f * p * (1 - w), 0, 0.02f + 0.5f * w, 1 - w * w, 17, 1001); ringfire(m, t, 0, 0, 8.4f * p * o, 2.2f * p * (1 - w), 1 - w, 1004); }
        scar(m, t, 0, 0, 5.0f * p, clamp(t / Math.min(dur, 60) * 0.95f), 1007); dust(m, 0, 0, t / 10, 9 * p, m.some(16, 7), 1010); stones(m, 0, 0, t / 14, 7 * p, 3 * p, 0.045f * p, m.some(8, 5), 1013); m.light(0, 0.4f, 0, 4 * p * (1 - clamp(t / 3)), WHITE, 1 - clamp(t / 3));
        float on = smooth((t - 1.5f) / 1.5f) * (1 - fall * fall), top = 5.6f * p * up;
        if (on > 0.02f) {
            for (int k = 0; k < 3 && !mine; k++) {                                // tail, waist, chest, shoulders, neck
                for (int j = 0; j <= 7; j++) { float f = j / 7f, y = 1.2f + (top - 1.2f) * f * 1.04f, wide = BODY[j] * p * (k == 0 ? 1.12f : k == 1 ? 0.88f : 0.55f) * up, x = -0.5f * p * sin(3.1416f * f) + 0.35f * howl * f * p; for (int i = 0; i <= 12; i++) { int c = i % 12; float a = TAU * i / 12, g = 0.80f + 0.42f * rnd(c * 9 + j, 1021 + k); m.node(x + cos(a) * wide * 0.55f * g, y + 0.25f * (rnd(c + j * 5, 1024) - 0.5f) * p, sin(a) * wide * g + shiver, i * 0.25f + k * 0.3f, f * 1.6f - t * 0.14f, alpha(heat((k == 0 ? 0.50f : k == 1 ? 0.27f : 0.02f) + 0.35f * fall + 0.12f * (rnd(c * 3 + j, 1026) - 0.5f)), on * (j == 0 ? 0.2f : 1) * clear(x + cos(a) * wide * 0.5f, y, sin(a) * wide))); } }
                m.net(FLAME, false, 13);
            }
            float hx0 = 0.35f * howl * p, hy0 = top + 0.75f * p * up, big = 0.95f * p * up;
            for (int k = 0; k < 2 && !mine; k++) { for (int j = 0; j <= 4; j++) for (int i = 0; i <= 8; i++) { int c = i % 8; float b = 3.1416f * j / 4, a = TAU * i / 8, g = big * (k == 0 ? 1 : 0.7f) * (0.85f + 0.3f * rnd(c * 5 + j, 1031 + k)); m.node(hx0 + cos(a) * sin(b) * g, hy0 - cos(b) * g * 1.15f, sin(a) * sin(b) * g * 0.85f + shiver, i * 0.3f, j * 0.3f - t * 0.1f, alpha(heat((k == 0 ? 0.44f : 0.05f) + 0.4f * fall), on)); } m.net(FLAME, false, 9); }
            for (int d = -1; d <= 1; d += 2) for (int q = 0; q < 2; q++) { for (int j = 0; j <= 3; j++) { float f = j / 3f; m.point(hx0 + big * (q == 0 ? 1.02f : 1.0f), hy0 + (0.05f + 0.42f * f + (q == 0 ? 0 : 0.20f)) * big, d * (0.12f + 0.52f * f) * big + shiver, (q == 0 ? 0.13f : 0.11f) * big * sin(3.1416f * (0.15f + 0.7f * f)), alpha(q == 0 ? WHITE : SOOT, on)); } m.ribbon(SOFT, false, 0, 0.5f); }   // eyes and the black over them
            for (int k = 0; k < 2; k++) { for (int j = 0; j <= 4; j++) { float f = j / 4f; m.point(hx0 + big * (1.0f - 0.25f * Math.abs(f - 0.5f)), hy0 - big * (0.42f + 0.10f * sin(j * 2.3f)), (f - 0.5f) * big * 1.1f + shiver, (k == 0 ? 0.26f : 0.13f) * big * (0.3f + 0.9f * howl) * sin(3.1416f * (0.1f + 0.8f * f)), alpha(k == 0 ? SOOT : WHITE, on)); } m.ribbon(SOFT, false, 0, 0.5f); }
            for (int i = 0, n = mine ? 0 : m.some(11, 7); i < n; i++) { float a = i * 2.4f, L = (1.9f + 2.2f * rnd(i, 1035)) * p * (1 + 0.3f * howl); tongue(m, t, hx0 - 0.35f * p + 0.35f * cos(a) * p, hy0 + 0.25f * p, sin(a) * 0.65f * p, -0.6f * L, 0.85f * L, sin(a) * 0.75f * L, 0.46f * p, 0.05f + 0.35f * rnd(i, 1036) + 0.3f * fall, 0, on, i + 1030); }
            for (int d = -1; d <= 1; d += 2) {
                float open = smooth((t - 4) / 5), burnt = smooth((fall - 0.1f) / 0.7f); curve(-0.1f, top * 0.86f, d * 1.5f * p * up, -0.6f * p, top * mix(0.35f, 0.72f, open), d * mix(3.0f, 5.4f, open) * p, mix(1.8f, 1.2f, howl) * p, top * 0.9f + mix(-1.5f, 3.4f + 0.8f * howl, open) * p, d * mix(3.0f, 5.9f, open) * p);
                if (mine) { float dn = smooth((t - 4) / 6); curve(1.5f, 6.5f * p, d * 3.6f * p, 5.0f * p, mix(7.5f, 4.6f, dn) * p, d * mix(4.8f, 4.4f, dn) * p, 6.4f * p, mix(5.0f, 1.25f - 0.35f * howl, dn) * p, d * mix(3.8f, 2.9f, dn) * p); }      // the caster sees them come down from above, left and right
                limb(m, t, ease((t - 2.5f) / 4), (mine ? 0.62f : 0.80f) * p * up, mine ? 0.12f : 0, on * (1 - burnt), 3, 1041 + d * 7);
                for (int i = 0; i < 6 && mine && burnt < 1; i++) { go(0.42f + 0.10f * i); float L = (1.3f + 1.0f * rnd(i, 1091 + d)) * p; tongue(m, t + i * 3, wx - 0.2f, wy, wz + d * (0.5f - 0.35f * (i % 3)) * p, -0.2f * L, 0.75f * L, d * (0.8f - 0.55f * (i % 3)) * L, 0.40f * p, 0.10f + 0.09f * (i % 3), 0, on * (1 - burnt), i + 1090 + d * 7); }      // torn fire all along them
                go(1); float X = wx, Y = wy, Z = wz;
                for (int i = 0; i < 4 && burnt < 1 && t > 5; i++) { float a = (i - 1.5f) * 0.6f + 0.2f * d, L = (i == 0 ? 1.3f : 1.9f + 0.4f * rnd(i, 1046)) * p * ease((t - 5) / 3), s = sin(a), c = cos(a); if (mine) curve(X, Y, Z, X + 0.5f * L, Y - 0.15f * L, Z + (0.7f * s - 0.1f * d) * L, X + 0.7f * L, Y - (0.75f + 0.2f * howl) * L * c, Z + (0.9f * s - 0.3f * d) * L); else curve(X, Y, Z, X + 0.35f * L, Y + 0.65f * L * c, Z + d * L * s * 0.9f, X + (0.75f + 0.35f * howl) * L, Y + (1.15f - 0.25f * howl) * L * c, Z + d * L * s * 0.75f); claw(m, t, 1, (mine ? 0.32f : 0.24f) * p, 0.0f, on * (1 - burnt), 2, 1051 + i * 3 + d); }
            }
            m.halo(0, top, 0, 1.6f, 6 * p, alpha(RED, 0.45f * on));
        }
        if (mine) for (int k = 0; k < 2; k++) m.sign(SOFT, true, 5 * p, G + 0.05f, 0, 0, 1, 0, (7 - 2.5f * k) * p, 0, alpha(k == 0 ? RED : AMBER, on * (0.5f + 0.1f * sin(t * 0.9f))));      // his light on the ground
        inside(m, t, smooth((t - 5) / 4) * (1 - smooth((t - 20) / 6)), p, 1110);
        mantle(m, t, dur, 20, 6 * p, 1.2f * p, 1.1f * p, 1070);
    }
    /** Half width of the giant from the tail to the neck. */
    private static final float[] BODY = {0.18f, 0.34f, 0.55f, 0.85f, 1.25f, 1.75f, 1.55f, 0.55f};
    /** The same arm as gas, from {@code from} to {@code to} on the bow of {@link #go}: a white-hot heart, a running skin of fire, and flames along all of it that lie back. */
    private static void arm(MagicMesh m, float t, float from, float to, float w, float cold, float on, int salt) {
        int rows = w < 0.5f ? 6 : 9, sides = w < 0.5f ? 6 : 9;
        for (int o = 0; o < 2; o++) {
            for (int j = 0; j <= rows; j++) { float f = j / (float) rows; go(mix(from, to, f)); float cx = wx, cy = wy, cz = wz, R0 = w * (o == 0 ? 0.55f : 1.02f) * (0.80f + 0.30f * sin(f * 9.4f - t * 0.5f)); for (int i = 0; i <= sides; i++) { int c = i % sides; at(cx, cy, cz, 0, R0 * (o == 0 ? 1 : 0.8f + 0.4f * rnd(c * 7 + j, salt)), TAU * i / sides); m.node(wx, Math.max(G + 0.04f, wy), wz, o == 0 ? 0.5f : i * 3f / sides, o == 0 ? 0.5f : f * 2.2f - t * 0.22f, alpha(o == 0 ? blend(GOLD, AMBER, 0.1f + 0.8f * rnd(c * 7 + j, salt + 7)) : heat(0.7f * cold + 0.36f * rnd(c + j * 3, salt + 4)), on * (j == 0 || j == rows ? 0 : o == 0 ? 1 : 0.85f) * clear(cx, cy, cz))); } }
            m.net(o == 0 ? SOFT : FLAME, false, sides + 1);
        }
        for (int i = 0, n = w < 0.5f ? m.some(10, 5) : m.some(34, 16); i < n; i++) { float q = frac(i * 0.618f + t * 0.03f), a = i * 2.4f + 0.06f * t, L = w * (1.7f + 1.5f * rnd(i, salt + 5)); go(mix(from, to, q)); float cx = wx, cy = wy, cz = wz; at(cx, cy, cz, 0, 0.62f * w, a); float X = wx, Y = wy, Z = wz; at(0, 0, 0, -0.85f * L, 0.42f * L, a); flame(m, t, X, Math.max(G + 0.05f, Y), Z, wx, wy + 0.25f * L, wz, 0.42f * L, cold + 0.30f * rnd(i, salt + 6), on * smooth(q * 7) * smooth((1 - q) * 7), i + salt); }
    }

    /** An arm that keeps its thickness from the shoulder to the wrist: shoulder, elbow and forearm swell. */
    private static void limb(MagicMesh m, float t, float grown, float w, float cold, float on, int skins, int salt) {
        if (grown <= 0.03f || on < 0.03f) return;
        if (gas) { arm(m, t, 0, grown, w, cold, on, salt); return; }
        for (int o = 0; o < skins; o++) {
            for (int j = 0; j <= 8; j++) { float f = j / 8f; go(f * grown); float cx = wx, cy = wy, cz = wz, R0 = w * (o == 0 ? 1.15f : o == 1 ? 0.88f : 0.55f) * (1.0f - 0.35f * f + 0.28f * sin(f * 9.4f)); for (int i = 0; i <= 8; i++) { int c = i % 8; at(cx, cy, cz, 0, R0 * (0.72f + 0.56f * rnd(c * 7 + j, salt + o)), TAU * i / 8); m.node(wx, Math.max(G + 0.04f, wy), wz, i * 0.27f + o * 0.3f, f * 2.0f - t * 0.2f, alpha(heat(cold + (o == 0 ? 0.50f : o == 1 ? 0.28f : 0.03f) + 0.12f * (rnd(c + j * 3, salt + 4) - 0.5f)), on * clear(cx, cy, cz))); } }
            m.net(FLAME, false, 9);
        }
    }

    /** Flame Burial: arms of fire come out of the ground all round her and close over her like earth over a grave. The grave bursts, and what is left is a robe of fire that drags behind every blow. */
    private static void burial(MagicMesh m, float t, float dur, float p) {
        float shut = smooth((t - 6) / 2.4f), open = smooth((t - 12) / 3), end = 1 - smooth((t - dur + 7) / 7);
        for (int i = 0; i < 4 && open < 1; i++) {
            float lag = 1.6f * rnd(i, 1101), grown = ease((t - lag) / 3.6f), a = 0.5f + TAU * (i + 0.6f * rnd(i, 1102)) / 4, r = (1.9f + 0.9f * rnd(i, 1103)) * p, h = (0.9f + 1.4f * rnd(i, 1104)) * p, in = mix(1.75f, 0.50f, shut) * p, c = cos(a), s = sin(a), ty = G + mix(2.1f * p + 0.6f * h, 0.45f + 0.55f * h, shut); if (grown <= 0) continue;
            curve(c * r, G - 0.1f, s * r, c * r * 1.35f, G + 1.6f * p + 0.8f * h, s * r * 1.35f, c * in, ty, s * in);
            limb(m, t, grown, 0.23f * p, 0.14f, 1 - open, 2, 1111 + i * 5); go(grown); float X = wx, Y = wy, Z = wz;
            for (int k = 0; k < 3 && open < 0.5f; k++) { float L = (k == 0 ? 0.65f : 1.0f) * p * smooth(grown * 3 - 1.6f), g = (k - 1.6f) * mix(0.42f, 0.25f, shut), vx = -c * cos(g) - s * sin(g), vz = -s * cos(g) + c * sin(g), dip = mix(0.05f, 0.75f, shut); curve(X, Y, Z, X + vx * L * 0.6f, Y + 0.32f * L * (1 - shut), Z + vz * L * 0.6f, X + vx * L * mix(1, 0.75f, shut), Y - dip * L, Z + vz * L * mix(1, 0.75f, shut)); claw(m, t, 1, 0.13f * p, 0.06f, 1 - open, 1, 1114 + i * 5 + k); }
            blaze(m, t, c * r, s * r, 0.42f * p, 0.8f * p * grown * (1 - open), open > 0 ? 0 : 1, 1117 + i);
        }
        float b = (t - 12) / 9; if (b > 0 && b < 1) { along(0.02f, 1, 0); crown(m, t, 0, -0.1f, 0, 0.6f * p, (0.8f + 2.6f * ease(b)) * p, 0.6f * p, 0.35f, 0.02f + 0.5f * b, 1 - b * b, 13, 1131); stones(m, 0, 0, b, 3 * p, 1.6f * p, 0.045f * p, m.some(12, 6), 1134); m.light(0, 0, 0, 3 * p * (1 - b), GOLD, 1 - b); }
        scar(m, t, 0, 0, 2.2f * p, clamp(t / 30 + 0.02f), 1137);
        float robe = smooth((t - 12.5f) / 4) * end; if (robe <= 0) return;
        for (int i = 0, n = m.some(40, 20); i < n; i++) {                        // no cloth: flames that spring from the shoulders and the back and stream down behind
            float q = frac(i * 0.618f + t * 0.045f), a = mix(1.0f, TAU - 1.0f, rnd(i, 1141)), hind = 0.5f - 0.5f * cos(a), L = (0.55f + 0.5f * rnd(i, 1145)) * p, y = 1.45f - 1.15f * q; if (cos(a) > 0.1f && mine) continue;
            flame(m, t, cos(a) * (0.26f + 0.14f * q) - 0.75f * hind * q * q, G + y, sin(a) * (0.42f + 0.18f * q), -(0.25f + 0.85f * hind * (0.4f + q)) * L, (0.75f - 0.55f * q) * L, 0.35f * sin(a) * L, 0.40f * L, 0.06f + 0.42f * q, robe * smooth(q * 6) * (1 - q * q), i + 1146);
        }
        for (int i = 0; i < 6; i++) { float a = 1.6f + 3.1f * i / 5, q = frac(t * 0.06f + rnd(i, 1142)), L = (0.5f + 0.6f * rnd(i, 1143)) * p; tongue(m, t, cos(a) * 0.45f - 0.8f - 0.6f * q, G + 0.25f + 0.2f * q, sin(a) * 0.7f, -0.9f * L, 0.35f * L, 0.3f * sin(a) * L, 0.17f * p, 0.15f + 0.45f * q, 0.6f, robe * smooth(q * 5) * (1 - q * q), i + 1144); }      // rags that tear off the hem
        for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 3; i++) { float L = (0.55f + 0.3f * rnd(i, 1171)) * p; tongue(m, t, -0.05f, G + 1.45f - 0.28f * i, s * (0.32f + 0.05f * i), -0.7f * L, L, s * 0.35f * L, 0.17f * p, 0.05f + 0.1f * i, 0, robe, i * 2 + s + 1170); }
        mantle(m, t, dur, 13, 0, 0.9f * p, 0, 1150);
    }

    // ------------------------------------------------------------------ Leopold: everything he does turns
    /** One row of a torn sheet that winds round the line of {@link #along}: from the inside through the white seam to a tooth that lags behind the turn. Four knots, close with {@code net(FLAME, false, 4)}. */
    private static void tooth(MagicMesh m, float t, float x, float y, float z, float r, float w, float a, float lag, float cold, float on, int j, int salt) { tooth(m, t, x, y, z, r, w, a, lag, cold, on, j, salt, false); }
    /** {@code flat}: the sheet lies along the line like a belt instead of standing off it. */
    private static void tooth(MagicMesh m, float t, float x, float y, float z, float r, float w, float a, float lag, float cold, float on, int j, int salt, boolean flat) {
        float k = 0.35f + 1.5f * rnd(j, salt) * rnd(j, salt + 1), u = j * 0.21f + salt * 0.13f, b = 0.18f * (rnd(j, salt + 2) - 0.5f);
        for (int i = 0; i < 4; i++) { if (flat) at(x, y, z, w * (i == 0 ? -0.75f : i == 1 ? -0.1f + b : i == 2 ? 0.4f + b : 0.7f + 1.8f * k), r + w * 0.12f * i * i, a - lag * (i == 3 ? 0.55f * k : i == 2 ? 0.08f : 0)); else at(x, y, z, i == 3 ? -0.5f * w * k : 0, Math.max(0.02f, r + w * (i == 0 ? -0.75f - 0.5f * b : i == 1 ? -0.15f + b : i == 2 ? 0.30f + b : 0.55f + 1.5f * k)), a - lag * (i == 3 ? 0.55f * k : i == 2 ? 0.08f : 0)); m.node(wx, Math.max(G + 0.05f, wy), wz, u, i * 0.26f - t * 0.13f, alpha(heat(cold + (i == 0 ? 0.55f : i == 1 ? 0.04f : i == 2 ? 0.24f : 0.78f)), on * (i == 0 ? 0.55f : i == 3 ? 0.35f : 1) * clear(wx, wy, wz))); }
    }

    /** Spirals of fire bored forward: torn sheets with teeth that wind round the line, tight at the hand, wide behind the head, a point in front. {@code arms} 2 = one from each hand. */
    private static void drill(MagicMesh m, float t, float dur, float len, float p, int arms, float speed) {
        float X = Math.min(len, t * speed), at = len / speed, over = clamp((t - at) / 6), root = clamp((t - at * 0.8f) / (at * 0.8f)) * len; if (over >= 1) return; int n = arms == 2 ? 28 : 16;
        for (int s = 0; s < 2; s++) for (int o = 0; o < 2; o++) {                // the sheet and, a little behind it, its dark burnt double
            along(1, 0, 0);
            for (int j = 0; j <= n; j++) {
                float f = j / (float) n, x = mix(Math.min(root, X), X, f), tip = smooth((X - x) / 3.0f), free = smooth(x / 2.5f), a = -(x * (arms == 2 ? 1.05f : 1.2f) - t * 1.0f + s * 3.1416f + o * 0.35f), r = ((0.25f + 1.0f * (float) Math.pow(x / len, 0.75f)) * tip * (0.80f + 0.4f * rnd(j, 1206 + s)) + 1.7f * over * free) * p * (o == 0 ? 1 : 1.12f);
                tooth(m, t, x, mix(arms == 2 ? hy : 0, 0, free), mix(arms == 2 ? (s == 0 ? hz : -hz) : 0, 0, free), r * (0.35f + 0.65f * free), (o == 0 ? 0.50f : 0.62f) * p * (0.35f + 0.65f * x / len) * (0.3f + 0.7f * tip) * (s == 1 ? 0.7f : 1), a, 1.1f, (o == 0 ? 0 : 0.42f) + 0.45f * over, (1 - over * over) * smooth((x - root + 0.4f) / 2.6f) * (0.35f + 0.65f * smooth(3 * rnd(j, 1209 + o) + 0.2f)), j, 1200 + s * 7 + o * 3);
            }
            m.net(FLAME, false, 4);
        }
        along(1, 0, 0); float head = 1 - smooth((t - at) / 1.5f); crown(m, t, X + 0.2f, 0, 0, 0.05f, (0.5f + 0.7f * X / len) * p, -2.8f * p, 0, 0.0f, head * smooth(t / 2), arms == 2 ? 9 : 7, 1215); if (head > 0) m.light(X, 0, 0, 0.7f * p, GOLD, head * smooth((X - 1.5f) / 3));
        else if (arms == 1) { float b = clamp((t - at - 1.5f) / 7), o = ease(b); crown(m, t, len, 0, 0, 0.3f * p * o, (0.8f + 2.3f * o) * p, 1.2f * p * o, 0.25f, 0.45f * b, 1 - b * b * b, 9, 1217); m.light(len, 0, 0, 1.5f * p * (1 - b), GOLD, 1 - b); }      // it bursts where it ends
        for (int i = 0, k = arms == 2 ? m.some(12, 6) : m.some(4, 2); i < k; i++) {      // what the turning throws off flies along the tangent and falls
            float x = len * (0.15f + 0.85f * (i + rnd(i, 1221)) / k), q = (t - x / speed) / (5 + 3 * rnd(i, 1222)); if (q <= 0 || q >= 1) continue; float a = x * 1.15f - x / speed * 1.05f + i * 3.1416f, r = (0.9f + 0.5f * x / len) * p, L = (1.0f + 1.0f * rnd(i, 1223)) * p, v = 2.2f * q * p;
            tongue(m, t, x + 0.6f * q, Math.max(G + 0.1f, sin(a) * r + cos(a) * v - 1.4f * q * q), cos(a) * r - sin(a) * v, -0.25f * L, -cos(a) * L, sin(a) * L, 0.17f * p, 0.10f + 0.5f * q, 1, smooth(q * 6) * (1 - q * q), i + 1220);
        }
        for (int i = 0, k = arms == 2 ? m.some(12, 6) : m.some(4, 2); i < k; i++) { float x = len * (i + 0.5f) / k, q = (t - x / speed - 2) / 9; if (q <= 0 || q >= 1) continue; float a = i * 2.4f + q; m.sprite(SMOKE, false, x, 0.5f * q + sin(a) * 0.8f * p, cos(a) * 0.9f * p, (0.3f + 0.6f * q) * p, i + q, alpha(SOOT, 0.6f * smooth(q * 5) * (1 - q) * smooth((x - 1.5f) / 2))); }
        for (int i = 0, k = arms == 2 ? m.some(20, 8) : m.some(8, 4); i < k; i++) { float x = len * rnd(i, 1231), q = (t - x / speed) / 7; if (q <= 0 || q >= 1) continue; float a = i * 2.4f - q * 2, r = (0.7f + 2.2f * q) * p; m.streak(SPARK, true, x, sin(a) * r - q * q, cos(a) * r, 0.1f, -cos(a) * 0.35f * (1 - q), sin(a) * 0.35f * (1 - q), 0.05f, alpha(RED, 0), alpha(GOLD, 1 - q)); }
        if (arms == 1) for (int i = 0; i < 4; i++) { float a = len * (0.12f + 0.24f * i), b = Math.min(X, a + len * 0.2f), q = (t - a / speed) / 14; if (b > a && q < 1) { mark(m, a, 0.25f * sin(i * 2f), b, 0.25f * sin(i * 3f), 0.32f * p, 0.2f, alpha(heat(0.12f + 0.7f * q), 1 - q * q), i); float g = clamp((t - 6.5f - i * 0.6f) / 7); if (i > 1 && g > 0 && g < 1) blaze(m, t, b, 0.3f * sin(i * 3f), (0.35f + 0.2f * rnd(i, 1235)) * p, (0.9f + 0.7f * rnd(i, 1236)) * p * ease(g * 4) * (1 - smooth((g - 0.35f) / 0.65f)), 1, i * 5 + 1237); } }      // the furrow under it
    }

    /** Where the two spirals end: the screw bores into it, bursts open into three torn arms that whirl out of one another, and leaves a curl cut into the ground. */
    private static void bore(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, q = clamp(t / 11), o = ease(q);
        for (int s = 0; s < 3 && q < 1; s++) for (int k = 0; k < 2; k++) {
            along(1, 0.18f * (s - 1), 0.25f * (s - 1)); for (int j = 0; j <= 15; j++) { float f = j / 15f; tooth(m, t, -1.2f * p + 2.0f * p * f * f + 0.4f * s, 0.2f * p, 0, (0.2f + (0.7f + 2.6f * o) * f * (0.75f + 0.5f * rnd(s, 1242))) * p, (k == 0 ? 0.62f : 0.80f) * p * sin(3.1416f * (0.12f + 0.78f * f)) * (1 - 0.35f * q), -(TAU * s / 3 + rnd(s, 1241) + 3.4f * f - t * 0.6f * (1 - 0.5f * q) + 0.2f * k), 1.2f, (k == 0 ? 0 : 0.40f) + 0.10f * f + 0.45f * q, 1 - q * q, j, 1240 + s * 5 + k * 3); }
            m.net(FLAME, false, 4);
        }
        along(1, 0, 0); float b = t / 6; if (b < 1) crown(m, t, -0.6f, 0, 0, 0.3f, (0.8f + 2.4f * ease(b)) * p, 1.4f * p, 0.1f, 0.0f + 0.5f * b, 1 - b * b, 11, 1246);
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float v = clamp(t / (7 + 5 * rnd(i, 1248))), a = i * 2.4f, r = (0.6f + 3.4f * ease(v) * (0.6f + 0.5f * rnd(i, 1249))) * p, L = (1.4f + 1.2f * rnd(i, 1250)) * p; if (v < 1) tongue(m, t, 0.5f * v, Math.max(G + 0.1f, sin(a - v) * r - 1.5f * v * v), cos(a - v) * r, 0, cos(a - v) * -L, sin(a - v) * L, 0.24f * p, 0.05f + 0.5f * v, 1, 1 - v * v, i + 1244); }
        for (int s = 0; s < 3 && e < 1; s++) for (int i = 0; i < 4; i++) { float f = i / 4f, a = TAU * s / 3 + 3.0f * f, c = a + 0.85f, r0 = (0.3f + 2.7f * f) * p, r1 = (0.3f + 2.7f * (f + 0.27f)) * p, on = smooth(t - 1.2f * i) * (1 - smooth(e * 1.2f)); mark(m, cos(a) * r0, sin(a) * r0, cos(c) * r1, sin(c) * r1, 0.28f * p * (1.1f - 0.6f * f), -0.18f * p, alpha(heat(0.12f + 0.9f * e), on), i + s * 4); }
        scar(m, t, 0, 0, 1.9f * p, e, 1251); dust(m, 0, 0, t / 11, 4 * p, m.some(16, 7), 1254); stones(m, 0, 0, t / 13, 3.2f * p, 1.8f * p, 0.045f * p, m.some(9, 5), 1257); m.light(0, 0, 0, 2.8f * p * (1 - clamp(t / 3)), GOLD, 1 - clamp(t / 3));
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float v = clamp((t - 3 - 3 * rnd(i, 1261)) / 13), a = i * 2.4f + v; if (v > 0 && v < 1) m.sprite(SMOKE, false, cos(a) * (0.5f + v) * p, 2.2f * ease(v) * p - 0.3f, sin(a) * (0.5f + v) * p, (0.5f + 0.9f * v) * p, i + v, alpha(blend(SOOT, SMUT, v), 0.85f * smooth(v * 6) * (1 - v))); }
    }

    /** One stroke of fire writing on the ground: from one place to the other, thick in the middle, open at the ends. */
    private static void mark(MagicMesh m, float x0, float z0, float x1, float z1, float w, float hook, int argb, int i) {
        float dx = x1 - x0, dz = z1 - z0, l = Math.max(1e-3f, (float) Math.sqrt(dx * dx + dz * dz)), nx = -dz / l, nz = dx / l;
        for (int q = 0; q <= 4; q++) { float f = q / 4f, b = hook * sin(3.1416f * f), k = w * sin(3.1416f * (0.08f + 0.84f * f)), x = x0 + dx * f + nx * b, z = z0 + dz * f + nz * b; m.node(x - nx * k, G + 0.06f, z - nz * k, i * 0.3f, f * 0.8f, argb); m.node(x + nx * k, G + 0.06f, z + nz * k, i * 0.3f + 0.35f, f * 0.8f, argb); }
        m.net(FLAME, false, 2);
    }

    /** The formula at his feet for the four spirals: scribbled in a hurry, no closed circle, it burns off outward. */
    private static void formula(MagicMesh m, float t, float dur, float r) {
        float R = r * 1.25f, off = smooth((t - 9) / 9); m.sign(SMOKE, false, 0, G + 0.02f, 0, 0, 1, 0, R * 1.35f, 1, alpha(SOOT, 0.8f * smooth(t / 2) * (1 - smooth((t - dur * 0.6f) / 8))));
        for (int k = 0; k < 4; k++) for (int i = 0; i < 9; i++) { float f = i / 9f, on = smooth(t * 1.5f - 4 * f) * (1 - smooth((off * 1.6f - f * 0.6f) / 0.6f)), a = TAU * k / 4 + 0.785f + 1.5f * f, q = R * (0.28f + 0.85f * f) * (1 + 0.5f * off); if (on < 0.03f) continue; float b = a + 0.20f; mark(m, cos(a) * q, sin(a) * q, cos(b) * q * 1.08f, sin(b) * q * 1.08f, 0.11f + 0.09f * rnd(i + k * 9, 1301), 0.06f, alpha(heat(0.12f + 0.55f * f + 0.4f * off), on), i); if (i % 2 == 1) mark(m, cos(b) * q * 0.96f, sin(b) * q * 0.96f, cos(b + 0.12f) * q * (0.70f + 0.1f * rnd(i, 1303)), sin(b + 0.12f) * q * (0.70f + 0.1f * rnd(i, 1303)), 0.06f, 0.10f, alpha(heat(0.3f + 0.4f * off), on), i + 3); }
        along(0.02f, 1, 0); float w = t / 8; if (w < 1) crown(m, t, 0, G + 0.06f, 0, 0.7f + 1.2f * ease(w), 1.0f + 2.4f * ease(w), 1.1f * (1 - w), 0, 0.15f + 0.4f * w, 1 - w, 13, 1306);
        dust(m, 0, 0, t / 10, 3.4f, m.some(12, 6), 1309); embers(m, t, 0, G, 0, 4, 2.6f, 4, m.some(12, 6), smooth(t / 3) * (1 - smooth((t - dur * 0.6f) / 8)), 1312);
    }

    /** Crimson Eruption: he writes one long spiral over the ground, from the rim to the middle, with crooked signs along it. When the last stroke is done the ground holds its breath, then every arm of it goes up at once. */
    private static void eruption(MagicMesh m, float t, float dur, float r) {
        float p = r / 7, pen = smooth(t / 20), hit = t - 24, cool = smooth((t - 30) / 16), swell = smooth((t - 19) / 4) * (1 - smooth(hit / 2)), turns = 2.6f * TAU;
        for (int k = 0; k < 2; k++) m.sign(SMOKE, false, 0, G + 0.02f + 0.01f * k, 0, 0, 1, 0, r * 1.15f * (0.55f + 0.45f * pen), k * 2, alpha(SOOT, 0.85f * smooth(t / 5) * (1 - smooth((t - dur + 9) / 9))));
        for (int o = 0; o < 2; o++) {                                             // the long stroke, as a brush leaves it
            for (int j = 0; j <= 56; j++) { float f = j / 56f * pen, a = turns * f, q = r * (1 - 0.93f * f), w = (o == 0 ? 0.46f : 0.18f) * p * (0.55f + 0.8f * rnd(j, 1321)) * (1 + 0.6f * swell) * smooth((pen - f) * 30 + 0.2f), c = cos(a), s = sin(a); int col = alpha(heat(mix((o == 0 ? 0.52f : 0.10f) + 0.25f * clamp((pen - f) * 2) * (1 - swell), 0.95f, cool)), (1 - cool) * smooth(f * 20)); m.node(c * (q - w), G + 0.05f + 0.01f * o, s * (q - w), j * 0.42f, o * 0.3f, col); m.node(c * (q + w), G + 0.05f + 0.01f * o, s * (q + w), j * 0.42f, o * 0.3f + 0.4f, col); }
            m.net(FLAME, false, 2);
        }
        if (cool < 1 && hit < 5) {                                                // and the fire that stands on it, in gusts
            for (int j = 0; j <= 56; j++) { float f = j / 56f * pen, a = turns * f, q = r * (1 - 0.93f * f), h = (0.30f + 2.1f * rnd(j, 1323) * rnd(j, 1324) + 0.25f * sin(t * 0.8f + j * 1.9f)) * p * (1 + 0.5f * (1 - smooth((pen - f) * 6))) * (1 - 0.85f * swell) * (1 - smooth(hit / 4)); for (int i = 0; i < 3; i++) m.node(cos(a - 0.10f * i) * (q - 0.10f * i * p), G + 0.04f + Math.max(0.02f, h) * i * 0.5f, sin(a - 0.10f * i) * (q - 0.10f * i * p), j * 0.40f, i * 0.22f - t * 0.08f, alpha(heat(0.10f + 0.36f * i), smooth(f * 20) * smooth((pen - f) * 40 + 0.1f) * (i == 0 ? 0.6f : i == 1 ? 0.9f : 0.1f))); }
            m.net(FLAME, false, 3);
        }
        for (int i = 0; i < 22; i++) { float f = (i + 0.7f) / 22.5f, on = smooth((pen - f) * 14) * (1 - cool); if (on < 0.03f) continue; float a = turns * f, q = r * (1 - 0.93f * f) - 0.75f * p, h = 0.5f * p * (0.7f + 0.6f * rnd(i, 1325)); mark(m, cos(a) * (q + h), sin(a) * (q + h), cos(a + 0.5f * p / Math.max(1, q)) * (q - h), sin(a + 0.5f * p / Math.max(1, q)) * (q - h), 0.12f * p, 0.22f * p * (i % 2 == 0 ? 1 : -1), alpha(heat(0.16f + 0.4f * rnd(i, 1326) + 0.4f * cool), on), i); if (i % 3 != 0) mark(m, cos(a - 0.12f) * q, sin(a - 0.12f) * q, cos(a + 0.12f) * q, sin(a + 0.12f) * q, 0.08f * p, 0.1f * p, alpha(heat(0.3f + 0.4f * cool), on), i + 5); }
        float pa = turns * pen, pr = r * (1 - 0.93f * pen);                        // the fire that writes
        if (t < 21) { for (int i = 0; i < 6; i++) { float b = pa - 0.16f * i * p, L = (1.7f - 0.2f * i) * p; tongue(m, t, cos(b) * pr, G + 0.05f, sin(b) * pr, sin(b) * 0.5f * L, L, -cos(b) * 0.5f * L, 0.30f * p, 0.08f * i, 0, smooth(t) * (1 - smooth((t - 19) / 2)), i + 1330); } m.light(cos(pa) * pr, G + 0.5f, sin(pa) * pr, 0.9f * p, GOLD, 1); }
        embers(m, t, 0, G, 0, 2 * r, (2 + 4 * smooth(hit)) * p, 2 * r, m.some(24, 10), smooth(t / 6) * (1 - smooth((t - dur + 10) / 10)), 1341);
        if (swell > 0) { m.sign(CRACK, true, 0, G + 0.08f, 0, 0, 1, 0, r * 0.9f, 2, alpha(GOLD, swell)); m.sign(SOFT, true, 0, G + 0.09f, 0, 0, 1, 0, r * 1.2f, 0, alpha(RED, swell)); }
        if (hit <= 0) return;
        for (int i = 0; i < 7; i++) {                                             // the arms of the spiral go up, the middle highest, each in its own turn
            float lag = i == 0 ? 0 : 0.5f + 0.45f * i, e = hit - lag; if (e <= 0) continue; float f = i == 0 ? 1 : 1 - (i - 0.3f) / 7.2f, a = i * 2.2f + 0.8f, q = i == 0 ? 0 : r * (0.38f + 0.48f * rnd(i, 1351)), up = ease(e / 4), down = smooth((e - 7 - 3 * rnd(i, 1352)) / 8), h = (i == 0 ? 12.5f : 4.0f + 4.6f * rnd(i, 1353)) * p * up * (1 - 0.55f * down);
            pillar(m, t, cos(a) * q, sin(a) * q, (i == 0 ? 2.3f : 0.95f + 0.5f * rnd(i, 1354)) * p * (1 + 0.3f * down), h, i == 0 ? 0.6f * p : -sin(a) * 3.2f * p, i == 0 ? -0.9f * p : cos(a) * 3.2f * p, i == 0 ? 0.9f : 0.75f, 0.02f + 0.45f * down, 1 - down, i == 0 ? 13 : 8, i == 0 ? 3 : 2, 1360 + i * 7);
        }
        float wind = ease((hit - 1) / 6), loose = smooth((hit - 9) / 8);         // the spiral itself climbs round the highest one and flies off at the top
        if (hit > 1 && loose < 1) for (int k = 0; k < 2; k++) { along(0.06f, 1, -0.08f); for (int j = 0; j <= 30; j++) { float f = j / 30f, y = 10.5f * p * f * wind; tooth(m, t, 0, G + 0.3f + y, 0, (3.3f - 1.7f * f + 2.6f * f * f * f + 2.2f * loose) * p * (0.85f + 0.3f * rnd(j, 1405)), (k == 0 ? 0.80f : 1.05f) * p * (0.5f + 0.5f * sin(3.1416f * f)) * smooth((1 - f) * 5), f * wind * 13 - hit * 0.45f + 0.12f * k, 0.75f, (k == 0 ? 0.0f : 0.42f) + 0.4f * loose + 0.12f * f, (1 - loose * loose) * smooth(f * 6), j, 1401 + k * 4, true); } m.net(FLAME, false, 4); }
        along(0.02f, 1, 0); float w = hit / 9; if (w < 1) crown(m, t, 0, G + 0.08f, 0, r * 0.75f * ease(w), r * (0.3f + 1.05f * ease(w)), 1.8f * p * (1 - w), 0, 0.05f + 0.5f * w, 1 - w * w, 18, 1411);
        stones(m, 0, 0, hit / 19, r * 1.0f, 5.5f * p, 0.10f * p, m.some(16, 7), 1414); rim(m, 0, 0, r * 0.95f, 0.14f * p, hit / (dur - 24), 12, 1417); dust(m, 0, 0, hit / 14, r * 1.35f, m.some(18, 8), 1421); m.light(0, 0.5f, 0, 6 * p * (1 - clamp(hit / 4)), WHITE, 1 - clamp(hit / 4));
        for (int i = 0, n = m.some(14, 6); i < n; i++) { float b = clamp((hit - 5 - 5 * rnd(i, 1424)) / 18), a = i * 2.4f + 0.6f * b, q = r * 0.6f * rnd(i, 1425); if (b > 0 && b < 1) m.sprite(SMOKE, false, cos(a) * q, G + (1.5f + 8 * ease(b) * (0.5f + 0.5f * rnd(i, 1426))) * p, sin(a) * q, (0.9f + 1.6f * b) * p, i + b, alpha(blend(SOOT, SMUT, b), 0.85f * smooth(b * 5) * (1 - b))); }
    }

    /** Wild Bursting Flame: he stamps, and out from under his soles jump lumps of fire in every direction, three times, every time farther; they bounce off the ground and burst where they come down. */
    private static void wild(MagicMesh m, float t, float dur, float r) {
        float p = r / 5.5f; scar(m, t, 0, 0, 1.7f * p, clamp(t / dur), 1501);
        for (int w = 0; w < 3; w++) {
            float e = t - 6 * w, reach = r * (0.55f + 0.225f * w); if (e <= 0) continue; int n = 6 + 2 * w;
            along(0.02f, 1, 0); float k = e / 5; if (k < 1) { crown(m, t, 0, G + 0.06f, 0, 0.6f + 1.0f * ease(k), 1.1f + 1.7f * p * ease(k), 0.55f * p * (1 - k), 0, 0.05f + 0.5f * k, 1 - k * k, 11, 1510 + w); m.light(0, G + 0.2f, 0, 1.6f * p * (1 - k), GOLD, 1 - k); }
            dust(m, 0, 0, e / 8, 2.2f * p + w, m.some(8, 4), 1514 + w);
            for (int i = 0; i < n; i++) {
                int id = i + w * 11; float a = w * 0.9f + TAU * (i + 0.7f * rnd(id, 1521)) / n, far = reach * (0.72f + 0.36f * rnd(id, 1522)), fly = 2.8f + 1.0f * rnd(id, 1523), q = (e - 1.7f * rnd(id, 1524)) / fly, c = cos(a), s = sin(a), big = (0.34f + 0.26f * rnd(id, 1525)) * p; if (q <= 0) continue;
                if (q < 1) {
                    float hop = q < 0.55f ? q / 0.55f : (q - 0.55f) / 0.45f, y = G + 0.35f * p + (q < 0.55f ? 1.7f : 1.0f) * p * (0.7f + 0.6f * rnd(id, 1526)) * 4 * hop * (1 - hop) * 0.6f, d = 0.9f + (far - 0.9f) * q, vy = (1 - 2 * hop) * 1.1f;
                    float l = Math.min(d - 1.4f, 3.0f * p); for (int o = 0; o < 2 && l > 0.1f; o++) tongue(m, t, c * d, y, s * d, -c * l * (1 - 0.4f * o), -vy * (1.3f - 0.4f * o) * p * l / 3, -s * l * (1 - 0.4f * o), big * (o == 0 ? 1.0f : 0.55f) * (0.25f + 0.75f * smooth(q * 2.2f)), o == 0 ? 0.20f : 0, 1, 1, id * 2 + o + 1530); m.sprite(SMOKE, false, c * (d - 1.6f * p), y + 0.2f, s * (d - 1.6f * p), big * 1.3f, id, alpha(SOOT, 0.7f)); continue;
                }
                float b = (e - fly - 1.7f * rnd(id, 1524)) / (9 + 5 * rnd(id, 1527)); if (b >= 1) continue; float X = c * far, Z = s * far;
                m.sign(SMOKE, false, X, G + 0.03f, Z, 0, 1, 0, 0.95f * p, id, alpha(SOOT, 0.9f * (1 - smooth((b - 0.6f) / 0.4f)))); if (id % 3 == 0) blaze(m, t, X, Z, 0.6f * p, 1.9f * p * ease(b * 7) * (1 - smooth((b - 0.15f) / 0.75f)), 1, id * 3 + 1550);
                else for (int o = 0; o < 2; o++) { float g = a + (o * 2 - 1) * (0.25f + 0.5f * rnd(id, 1528)), L = (1.3f + 1.3f * rnd(id + o, 1531)) * p; tongue(m, t, X - c * 0.4f, G + 0.12f, Z - s * 0.4f, cos(g) * L, (0.25f + 0.5f * rnd(id + o * 3, 1532)) * L, sin(g) * L, 0.34f * p * (1 - 0.6f * b), 0.02f + 0.45f * b, 0, ease(b * 9) * (1 - smooth((b - 0.35f) / 0.6f)), id * 5 + o + 1650); }      // it ran out over the ground where it burst
                { float n0 = far * (0.35f + 0.4f * rnd(id, 1534)), n1 = far * (0.8f + 0.15f * rnd(id, 1535)), g = a + 0.12f * (rnd(id, 1536) - 0.5f); mark(m, cos(g) * n0, sin(g) * n0, c * n1, s * n1, 0.12f * p, 0.7f * (rnd(id, 1533) - 0.5f) * p, alpha(heat(0.35f + 0.65f * b), 0.8f * (1 - b * b)), id); }
                float z = b * 3; if (z < 1) for (int o = 0; o < 3; o++) { float g = a + (o - 1) * 1.1f, L = (0.9f + 0.7f * rnd(id + o, 1529)) * p; tongue(m, t, X + cos(g) * z * p, G + 0.2f + 0.7f * z * p, Z + sin(g) * z * p, cos(g) * L, L * (0.9f - z), sin(g) * L, 0.26f * p, 0.05f + 0.6f * z, 1, 1 - z * z, id * 3 + o + 1600); }
                if (b < 0.9f) m.sprite(SMOKE, false, X, G + 0.6f + 1.9f * b * p, Z, (0.4f + 0.8f * b) * p, id + b, alpha(SOOT, 0.75f * smooth(b * 5) * (1 - b)));
            }
        }
        embers(m, t, 0, G, 0, 2 * r, 2.6f * p, 2 * r, m.some(20, 8), smooth(t / 5) * (1 - smooth((t - dur + 8) / 8)), 1701);
    }

    // ------------------------------------------------------------------ Fuegoleon: he stands still, the fire obeys
    private static final int RAY = 0xFF2EDCFF, DEEPRAY = 0xFF1E6CFF, PALE = 0xFFEFFFFF;
    /** Sol Linea: a small sun between his hands goes white and empties itself in one straight ray, so hot that it is pale blue. Rings of blue light spring open round it, and all along its line fire shoots out of the ground. */
    private static void sol(MagicMesh m, float t, float dur, float len, float p) {
        float X = Math.min(len, t * 2.4f), at = len / 2.4f, over = smooth((t - at - 2.5f) / 5), sx0 = hx + 0.75f, sy0 = hy + 0.06f, sz0 = hz, on = 1 - over, own = m.eye(0) * m.eye(0) + m.eye(1) * m.eye(1) + m.eye(2) * m.eye(2) < 0.5f ? 0.33f : 1, big = 0.48f * own * p * smooth(t * 1.4f + 0.4f) * (1 - smooth((t - at) / 6)), hold = smooth(t / 1.5f) * (1 - smooth((t - at - 5) / 8));
 
        if (big > 0.01f) {                                                        // the sun: a bright ball with a boiling skin and flames that leap from it
            for (int o = 0; o < 2; o++) { for (int j = 0; j <= 6; j++) for (int i = 0; i <= 10; i++) { float b = 3.1416f * j / 6, a = TAU * i / 10 + t * 0.12f, g = big * (o == 0 ? 0.92f : 1.14f + 0.06f * sin(t + i % 10 * 2 + j)); m.node(sx0 + cos(b) * g, sy0 + cos(a) * sin(b) * g, sz0 + sin(a) * sin(b) * g, o == 0 ? 0.5f : i * 0.2f, o == 0 ? 0.5f : j * 0.2f - t * 0.08f, alpha(o == 0 ? 0xFFFFF070 : AMBER, o == 0 ? 1 : 0.85f)); } m.net(o == 0 ? SOFT : FLAME, false, 11); }
            for (int i = 0; i < 9; i++) { float a = i * 2.4f + 0.1f * t, b = i * 1.7f, L = (1.0f + 1.2f * rnd(i, 1303)) * big; flame(m, t, sx0 + sin(b) * big * 0.7f, sy0 + cos(a) * big * 0.7f, sz0 + sin(a) * big * 0.7f, sin(b) * L * 0.6f, cos(a) * L + 0.5f * L, sin(a) * L, 0.55f * big, 0.12f, 1, i + 1305); }
            m.light(sx0, sy0, sz0, 2.6f * big, AMBER, 0.6f); m.halo(sx0, sy0, sz0, 1.2f * big, 6 * big, alpha(AMBER, 0.6f));
        }
        float flash = smooth(t / 0.8f) * (1 - smooth((t - 1.5f) / 5)); m.light(sx0 + 0.3f, sy0, sz0, 1.5f * own * flash, RAY, 0.7f * flash);
        along(len, -sy0, -sz0); float vx = ax, vy = ay, vz = az;
        if (on > 0.01f && X > 0.3f) for (int o = 0; o < 4; o++) {                 // white heart, solid pale blue, a blue sheath, and hot air that boils round it
            int n = o == 3 ? 22 : 8, sides = 8;
            for (int j = 0; j <= n; j++) for (int i = 0; i <= sides; i++) { float q = j / (float) n, l = 0.2f + (X - 0.2f) * q, w = (o == 0 ? 0.045f : o == 1 ? 0.15f : o == 2 ? 0.24f : 0.36f) * p * (own < 1 ? 1.5f : 1.15f) * (0.35f + 0.65f * smooth(l / 2.5f)) * (0.15f + 0.85f * on) * (1 + 0.10f * sin(l * 2.2f - t * 3)) * (j == n && X < len ? 0.15f : 1) * (o == 3 ? 0.7f + 0.6f * rnd(i % sides + j * 9, 1311) : 1); at(sx0, sy0, sz0, l, w, TAU * i / sides); m.node(wx, Math.max(G + 0.04f, wy), wz, o == 3 ? i * 0.3f : 0.5f, o == 3 ? l * 0.2f - t * 0.8f : o == 0 ? 0.5f : 0.27f, alpha(o == 0 ? 0xFFFFFFFF : o == 1 ? RAY : o == 2 ? DEEPRAY : blend(AMBER, RED, rnd(i % sides + j, 1312)), (o == 0 ? 0.9f : o == 1 ? 1 : o == 2 ? 0.5f : 0.34f) * clamp(on * 3))); }
            m.net(o == 3 ? FLAME : SOFT, o < 3 && o != 1, sides + 1);
        }
        for (int i = 0; i < 6; i++) {                                             // rings of light that spring open one after the other
            float l = 0.8f + len * 0.92f * i / 6, e = (t - l / 2.4f) / 8; if (e <= 0 || e >= 1) continue; float R = (0.25f + (i % 2 == 0 ? 1.68f : 1.08f) * ease(e)) * p * (l < 2 ? 0.55f : 1); at(sx0, sy0, sz0, l, 0, 0); float cx = wx, cy = wy, cz = wz;
            for (int o = 0; o < 2; o++) { for (int j = 0; j <= 40; j++) { at(cx, cy, cz, 0, R, TAU * j / 40); m.point(wx, Math.max(G + 0.05f, wy), wz, (o == 0 ? 0.24f : 0.075f) * p * (1 - 0.6f * e), alpha(o == 0 ? DEEPRAY : RAY, wy < G + 0.05f ? 0 : (1 - e * e) * smooth(e * 6))); } m.ribbon(SOFT, true, 0, 0.5f); }
        }
        for (int i = 0, n = m.some(24, 11); i < n; i++) {                         // the line of fire: it follows the ray, stands up like a hedge and dies down from the near end
            float f = (i + 0.7f) / n, l0 = own < 1 ? 4.2f : 1.9f, l = l0 + (len - l0) * f, e = t - l / 2.4f - 0.8f; if (e <= 0) continue; float h = (1.0f + 1.5f * rnd(i, 1321)) * p * ease(e / 3.5f), d = sz0 * (1 - f) + (rnd(i, 1322) - 0.5f) * 0.7f * p, end = 1 - smooth((t - at - 4 - 4 * f - 3 * rnd(i, 1323)) / 6);
            flame(m, t, l, G, d, 0.45f * h, h, 0.2f * h * (rnd(i, 1324) - 0.5f), (0.50f + 0.35f * rnd(i, 1325)) * p, 0.10f + 0.02f * e, end, i + 1326); if (i % 2 == 0) { m.sign(SOFT, false, l, G + 0.02f, d, 0, 1, 0, 0.8f * p, i, alpha(SOOT, 0.9f * (1 - smooth((t - dur + 6) / 6)))); m.sign(SOFT, true, l, G + 0.04f, d, 0, 1, 0, 2.8f * p, 0, alpha(i % 4 == 0 ? RAY : AMBER, 0.28f * end)); }
        }
        embers(m, t, len * 0.5f, G, 0, len, 3 * p, 2.5f * p, m.some(22, 9), hold, 1341);
    }

    /** What the needle leaves in whoever it went through: a hole of white, fire torn out on the far side, a flat ring of shreds. */
    private static void pierced(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, q = clamp(t / 8), o = ease(q); along(1, 0, 0);
        for (int i = 0, n = m.some(15, 8); i < n; i++) { float a = i * 2.4f, L = (1.4f + 2.2f * rnd(i, 1341)) * p * o, way = i % 4 == 0 ? -0.5f : 1; flame(m, t, 0.15f * way, 0, 0, L * way * 1.1f, cos(a) * L * 0.6f + 0.25f * L, sin(a) * L * 0.6f, 0.42f * L, 0.05f + 0.4f * q, 1 - q * q, i + 1342); }
        m.light(0, 0, 0, 1.6f * p * (1 - q), WHITE, 1 - q); if (t < 4) m.sprite(SOFT, false, 0, 0, 0, 0.35f * p * (1 - t / 4), 0, WHITE);
        for (int i = 0, n = m.some(16, 7); i < n; i++) { float a = i * 2.4f, v = clamp(t / (6 + 8 * rnd(i, 1345))), x = 5 * p * ease(v) * (0.4f + 0.8f * rnd(i, 1346)), d = 1.6f * p * v * rnd(i, 1347); if (v < 1) m.streak(SPARK, true, x, Math.max(G + 0.05f, sin(a) * d - 1.4f * v * v), cos(a) * d, -0.5f * (1 - v), 0.1f, 0, 0.06f, alpha(GOLD, 1 - v), alpha(RED, 0)); }
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float v = clamp((t - 2) / (10 + 3 * i)); if (v > 0 && v < 1) m.sprite(SMOKE, false, (0.6f + 0.5f * i) * p, 0.8f * v, 0.4f * sin(i * 2.4f), (0.3f + 0.6f * v) * p, i, alpha(SOOT, 0.6f * smooth(v * 5) * (1 - v))); }
    }

    /** Leo Palma: two forelegs of a lion as thick as trees reach down from the sky behind the mark and pounce on the mark, left and right; one sees the broad backs of the paws. They hold it down; every second they press once more, claws out, deeper each time, and the ground gives way. */
    private static void palma(MagicMesh m, float t, float dur, float p) {
        float up = ease(t / 2.4f), down = clamp((t - 2.6f) / 1.3f), end = smooth((t - dur + 9) / 8), press = 0, deep = 0; down *= down; for (int k = 0; k < 3; k++) { float a = t - 4 - 18 * k; press += a < -5 ? 0 : a < -1.2f ? -0.55f * smooth((a + 5) / 3.8f) * (k > 0 ? 1 : 0) : a < 0 ? mix(k > 0 ? -0.55f : 0, 1, (a + 1.2f) / 1.2f) : Math.max(0, 1 - a / 5); deep += smooth((a + 0.5f) * 2); }
        if (end < 1) for (int d = -1; d <= 1; d += 2) {
            float X = mix(2.0f, 1.30f, down) * p, Y = mix(4.4f, 2.55f - 0.20f * deep, down) * p - 0.40f * press * p, Z = d * mix(2.1f, 1.42f - 0.04f * deep, down) * p;
            curve(6.0f * p, 13.5f * p, d * 6.4f * p, 3.6f * p, mix(6.8f, 5.6f, down) * p, d * 2.7f * p, X, Y, Z);
            limb(m, t, up, 0.86f * p, 0.22f + 0.35f * end, 1 - end, m.some(3, 2), 1361 + d); go(up); X = wx; Y = wy; Z = wz;
            for (int j = 0; j < 9; j++) { go(up * (0.98f - 0.075f * j)); float L = (1.0f + 0.7f * rnd(j, 1365 + d)) * p, x = wx, y = wy, z = wz, b = j * 2.4f; at(0, 0, 0, -0.95f * L, 0.35f * L, b); float vx = wx, vy = wy, vz = wz; at(x, y, z, 0, 0.62f * p, b); tongue(m, t, wx, wy, wz, vx, vy, vz, 0.30f * p, 0.12f + 0.05f * j + 0.3f * end, 0, up * (1 - end), j + d * 9 + 1390); }      // his fur is fire and lies along the leg
            PaintFigure.rest(); float out = clamp(press) * 0.9f + 0.25f * down; for (int j = 1; j < 5; j++) PaintFigure.bend(j, mix(-1.5f, 0.15f, clamp(out)), 0, 0);
            if (end < 0.35f) PAW.draw(m, X, Y, Z, 0.112f * p * up, (float) Math.atan2(-1, -d * 0.16f), mix(0.45f, 0.82f, down) + 0.10f * press, G - Y, 99, 0.1f, blend(0xFFFFFFFF, 0xFFFFB040, 0.10f + 2 * end));
            go(up); crown(m, t, wx, wy, wz, 0.50f * p, 1.05f * p, -1.1f * p, 0.05f, 0.14f + 0.35f * end, up * (1 - end), 11, 1371 + d);      // the tuft at the wrist
        }
        for (int k = 0; k < 3; k++) {                                             // the blow and the two times they press again
            float b = (t - 3.8f - 18 * k) / 10, o = ease(b); if (b <= 0 || b >= 1) continue; along(0.02f, 1, 0); crown(m, t, 0, G + 0.08f, 0, (0.6f + 2.2f * o) * p, (1.4f + 3.0f * o) * p, 1.0f * p * (1 - b), 0, 0.05f + 0.5f * b, 1 - b * b, 14, 1401 + k); stones(m, 0, 0, b, 3.4f * p, 1.9f * p, 0.055f * p, m.some(9, 5), 1404 + k); dust(m, 0, 0, b, 4.4f * p, m.some(12, 6), 1405 + k); m.light(0.3f, 0.3f, 0, 1.5f * p * (1 - b) * (1 - b) * (1 - b), AMBER, 0.6f * (1 - b));
            for (int i = 0, n = m.some(16, 7); i < n; i++) { float a = i * 2.4f, v = b * (1 + 0.6f * rnd(i, 1411)), R = (0.8f + 3.6f * ease(v)) * p * (0.5f + 0.6f * rnd(i, 1412)); if (v < 1) m.streak(SPARK, true, cos(a) * R, Math.max(G + 0.05f, 1.0f + 2.4f * v * (1 - 1.5f * v)), sin(a) * R, -0.6f * cos(a) * (1 - v), -0.25f * (1 - 2 * v), -0.6f * sin(a) * (1 - v), 0.07f, alpha(RED, 0), alpha(i % 3 == 0 ? WHITE : GOLD, 1 - v)); }
        }
        rim(m, 0, 0, (1.5f + 0.28f * deep) * p, 0.05f * p, clamp((t - 4) / (dur - 4)) * 0.999f, 7, 1415);
        for (int k = 0; k < 2; k++) m.sign(k == 0 ? SMOKE : CRACK, k == 1, 0, G + 0.02f + 0.03f * k, 0, 0, 1, 0, (1.7f + 0.55f * deep) * p * ease(t / 6), k * 2f, alpha(k == 0 ? SOOT : blend(RED, GOLD, clamp(press)), (1 - end) * (k == 0 ? 0.95f : 0.45f + 0.5f * clamp(press)))); m.sign(SOFT, true, 0, G + 0.04f, 0, 0, 1, 0, 3.6f * p, 0, alpha(RED, (0.4f + 0.4f * clamp(press)) * up * (1 - end)));
        embers(m, t, 0, G, 0, 6 * p, 3.6f * p, 7 * p, m.some(16, 8), up * (1 - end), 1407);
        if (end > 0 && end < 1) for (int i = 0; i < 8; i++) { float d = i % 2 * 2 - 1, L = (1.4f + rnd(i, 1408)) * p; tongue(m, t, (0.4f + 0.7f * (i / 2)) * p, G + 1.2f + 0.8f * (i / 2) + 2.0f * end, d * (0.8f + 0.5f * (i / 2)) * p, 0.2f * L, L, d * 0.2f * L, 0.52f * p, 0.25f + 0.5f * end, 1, smooth(end * 5) * (1 - end * end), i + 1409); }
    }

    /** Ignis Columna: fire runs together from all sides, and one twisted column, thick as a tower, stands up in a single stroke. It turns as a whole, lifts the ground with it, and in the end leaves the ground and burns away upward. */
    private static void columna(MagicMesh m, float t, float dur, float p) {
        float up = ease(t / 4), leave = clamp((t - dur + 12) / 12), H = 11.5f * p * up, foot = leave * leave * 0.85f, thick = mix(0.35f, 1, smooth((t - 1) / 3)) * (1 + 0.05f * sin(t * 0.9f)); if (leave >= 1) return;
        for (int o = 0; o < 2; o++) {                                            // a white-hot heart that turns, and the running skin over it, three swellings winding up
            for (int j = 0; j <= 11; j++) for (int i = 0; i <= 12; i++) {
                int c = i % 12; float f = j / 11f, a = TAU * i / 12, twist = a * 3 - f * 10 + t * 0.6f, y = mix(foot, 1, f) * H * (o == 0 ? 0.80f : 0.93f), R = 1.55f * p * thick * (o == 0 ? 0.62f : 1) * (1 + 0.6f * (1 - f) * (1 - f) * (1 - f) + 0.22f * cos(twist)) * (1 - 0.55f * f * f) * (1 - 0.45f * leave * (1 - f)), sway = 0.40f * p * f * f * sin(t * 0.22f + f * 2);
                m.node(cos(a) * R + sway, G + 0.03f + y, sin(a) * R + sway * 0.4f, o == 0 ? 0.5f : i * 0.25f + f * 0.9f, o == 0 ? 0.5f : f * 2.8f - t * 0.22f, alpha(o == 0 ? blend(WHITE, AMBER, 1.1f * f * f + 0.4f * leave) : heat(0.20f - 0.12f * cos(twist) + 0.24f * f + 0.3f * leave), (j == 0 ? 0.6f : j == 11 ? 0 : 1 - 0.5f * smooth(f * 3 - 2)) * (o == 0 ? 1 : 0.70f) * (1 - leave * leave)));
            }
            m.net(o == 0 ? SOFT : FLAME, false, 13);
        }
        for (int i = 0, n = m.some(66, 32); i < n; i++) {                        // the flames themselves: they wind round it upward, the last ones tear off at the top and die
            float q = frac(i * 0.618f + t * 0.035f), a = i * 2.4f + 3.2f * q + 0.10f * t, y = q * 1.04f * H, R = 1.42f * p * thick * (1 + 0.7f * (1 - q) * (1 - q) * (1 - q)) * (1 - 0.5f * q * q), L = (1.5f + 1.5f * rnd(i, 1431)) * p * (1 - 0.25f * q), sway = 0.40f * p * q * q * sin(t * 0.22f + q * 2); if (y < foot * H) continue;
            flame(m, t, cos(a) * R + sway, G + y, sin(a) * R + sway * 0.4f, (-sin(a) * 0.75f + cos(a) * 0.38f) * L, 0.95f * L, (cos(a) * 0.75f + sin(a) * 0.38f) * L, 0.46f * L, 0.10f + 0.22f * rnd(i, 1432) + 0.26f * q * q, smooth(q * 9 + 0.2f) * (1 - smooth((q - 0.86f) / 0.14f)) * up * (1 - leave * leave), i + 1430);
        }
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float q = frac(t * 0.03f + rnd(i, 1441)), a = i * 2.4f + 5 * q, R = (2.0f + 0.9f * rnd(i, 1442)) * p, y = 8 * p * q; if (y > H) continue; PaintFigure.bend(i % 3, a, t * 0.3f + i, a * 2); ROCK.part(m, i % 3, cos(a) * R, G + y, sin(a) * R, 0.055f * p * (0.6f + 0.8f * rnd(i, 1443)) * smooth(q * 8) * (1 - smooth((q - 0.8f) * 5)) * (1 - leave)); }      // ground that is lifted
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float q = frac(t * 0.04f + rnd(i, 1446)), a = i * 2.4f; m.sprite(SMOKE, false, cos(a) * (0.6f + 1.8f * q) * p, G + H * 0.92f + 2.2f * q * p, sin(a) * (0.6f + 1.8f * q) * p, (0.7f + 1.2f * q) * p, i + q, alpha(blend(WINE, SOOT, q * 2), 0.55f * up * smooth(q * 5) * (1 - q))); }
        float in = clamp(t / 4); if (in < 1) ringfire(m, t, 0, 0, mix(5.5f, 1.7f, in * in) * p, 1.3f * p, smooth(in * 5), 1451); ringfire(m, t, 0, 0, 2.5f * p, 1.1f * p * smooth((t - 3) / 4) * (1 - leave), 1, 1453);
        float b = (t - 1) / 9; if (b > 0 && b < 1) { along(0.02f, 1, 0); crown(m, t, 0, G + 0.08f, 0, (1.4f + 1.8f * ease(b)) * p, (2.2f + 3.6f * ease(b)) * p, 1.6f * p * (1 - b), 0, 0.05f + 0.5f * b, 1 - b * b, 16, 1456); stones(m, 0, 0, b, 4.5f * p, 2.4f * p, 0.055f * p, m.some(8, 5), 1458); dust(m, 0, 0, b, 5.5f * p, m.some(14, 7), 1459); }
        for (int k = 0; k < 2; k++) m.sign(k == 0 ? SMOKE : CRACK, k == 1, 0, G + 0.02f + 0.03f * k, 0, 0, 1, 0, (k == 0 ? 3.4f : 3.0f) * p * up, k, alpha(k == 0 ? SOOT : GOLD, 1 - leave)); m.sign(SOFT, true, 0, G + 0.04f, 0, 0, 1, 0, 6 * p, 0, alpha(RED, 0.7f * up * (1 - leave)));
        rim(m, 0, 0, 2.3f * p, 0.075f * p, clamp(t / dur), 9, 1461); m.halo(0, 3 * p, 0, 2 * p, 6 * p, alpha(RED, 0.45f * up * (1 - leave)));
    }

    /** Salamander's Breath: out of the spirit's jaws over his head a river of fire falls on the ground in front of him, white with heat, and floods everything there: banks of rolling fire, low in the middle, as high as houses at both sides. Where it has passed, heaps of flame go on burning. {@code r} its reach. */
    private static void breath(MagicMesh m, float t, float dur, float r) {
        boolean own = m.eye(0) * m.eye(0) + m.eye(2) * m.eye(2) < 0.6f; float k = r / 14, stop = smooth((t - dur * 0.52f) / 4), on = smooth((t - 0.2f) / 1.4f) * (1 - stop), hold = smooth(t / 1.5f) * (1 - smooth((t - dur + 6) / 6)), mx = own ? 1.6f : JAWX, my = own ? 4.3f : JAWY, mz = own ? -1.3f : 0, to = 5.6f * k;
 
        if (on > 0.02f) { breathe(m, t, mx, my, mz, to, G + 0.5f * k, 0, clamp((t + 0.6f) / 2), own ? 0.20f : 0.42f, (own ? 0.95f : 1.9f) * k, on); if (!own) m.light(to, G + 2.2f * k, 0, 2.3f * k, WHITE, 0.9f * on * smooth(t - 1)); m.sign(SOFT, true, to, G + 0.07f, 0, 0, 1, 0, 5.5f * k, 0, alpha(0xFFFFF0B8, on * smooth(t - 1))); }
        m.sign(SOFT, true, 7 * k, G + 0.05f, 0, 0, 1, 0, 11 * k, 0, alpha(blend(GOLD, AMBER, smooth(t / 12)), 0.95f * smooth(t / 2) * (1 - stop))); m.sign(SOFT, true, 7 * k, G + 0.055f, 0, 0, 1, 0, 12 * k, 0, alpha(RED, 0.6f * hold));
        for (int w = 0; w < 3; w++) {                                             // the banks: a white-hot heart that rolls outward, running fire over it
            float T = 1.3f + 3.1f * w, q = (t - T) / (dur * 0.62f - 1.2f * w); if (q <= 0 || q >= 1) continue; float R = (2.2f + 12.3f * ease(q * 1.15f)) * k, end = 1 - smooth((q - 0.62f) / 0.38f), hw = (1.3f + 1.5f * q) * k;
            for (int o = 0; o < 2; o++) {
                for (int j = 0; j <= 5; j++) for (int i = 0; i <= 14; i++) {
                    float g = i / 7f - 1, a = g * 0.93f, f = 3.1416f * j / 5, puff = 0.72f + 0.34f * sin(i * 1.9f + w * 2 + t * 0.55f) * sin(j * 1.3f + i * 0.7f - t * 0.4f) + 0.22f * rnd(i + j * 15, 1601 + w), h = (own ? 0.55f : 0.9f) * (0.75f + 2.6f * g * g) * (1.2f + 0.7f * q) * k * puff * (o == 0 ? 0.72f : 1) * smooth(q * 7) * (0.25f + 0.75f * end), d = R + (cos(f) - 1) * hw * (o == 0 ? 0.8f : 1) * puff - (o == 0 ? 0.2f * k : 0), y = G + 0.03f + sin(f) * h;
                    m.node(cos(a) * d, y, sin(a) * d, i * 0.33f + (w + o) * 0.3f, j * 0.22f - t * (o == 0 ? 0.13f : 0.09f), alpha(o == 0 ? blend(0xFFFFFFE4, GOLD, 0.25f + 0.55f * q + 0.2f * g * g) : heat(0.02f + 0.22f * sin(f) + 0.10f * g * g + 0.34f * q), (o == 0 ? smooth(end * 1.7f - 0.6f) * (j == 0 || j == 5 ? 0 : 1) : (j == 0 || j == 5 ? 0.12f : 0.80f) * end) * (1 - smooth((Math.abs(g) - (o == 0 ? 0.55f : 0.72f)) * 3.6f)) * clear(cos(a) * d, y, sin(a) * d)));
                }
                m.net(FLAME, false, 15);
            }
            for (int i = 0, n = m.some(15, 7); i < n; i++) { float g = (i + 0.8f * rnd(i, 1611 + w)) / n * 2 - 1, a = g * 0.92f, d = R - hw * (0.3f + 0.9f * rnd(i, 1612 + w)), h = (1.0f + 2.7f * g * g + 0.9f * rnd(i, 1613 + w)) * (own ? 0.6f : 1) * k * smooth(q * 6); flame(m, t, cos(a) * d, G + 0.25f * h, sin(a) * d, cos(a) * 0.55f * h, h, sin(a) * 0.55f * h, 0.52f * h, 0.06f + 0.30f * q, end, i + 1614 + w * 20); }
        }
        // the ground it leaves: black, still glowing, with heaps of flame that sink together
        float cold = clamp(t / dur); for (int i = 0; i < 9; i++) { float a = (rnd(i, 1511) * 2 - 1) * 0.7f, d = (3.5f + 1.15f * i) * k, g = smooth((t - 1.5f - 0.35f * i) / 2) * (1 - smooth((cold - 0.86f) * 7)); m.sign(SOFT, false, cos(a) * d, G + 0.015f + 0.002f * i, sin(a) * d, 0, 1, 0, (3.0f + 0.24f * i) * k, i, alpha(SOOT, 0.85f * g)); if (i % 2 == 0) m.sign(CRACK, true, cos(a) * d, G + 0.05f, sin(a) * d, 0, 1, 0, 1.7f * k, i * 1.3f, alpha(blend(GOLD, RED, cold * 1.3f), 0.8f * g)); }
        for (int i = 0; i < 6; i++) { float a = i == 0 ? 0 : (i % 2 * 2 - 1) * (0.25f + 0.13f * i), d = i == 0 ? 11 : 5.2f + 1.6f * i; heap(m, t, cos(a) * d * k, sin(a) * d * k, (i == 0 ? 1.35f : 0.8f + 0.5f * rnd(i, 1621)) * k, smooth((t - 6 - 0.25f * d) / 3), smooth((t - dur + 6 + 1.5f * rnd(i, 1622)) / 5.5f), 1623 + i * 12); }
        embers(m, t, 7 * k, G, 0, 13 * k, 6 * k, 14 * k, m.some(30, 12), hold, 1515); drift(m, t, hold, 1, 1516);
        for (int i = 0, n = m.some(8, 4); i < n; i++) { float q = clamp((t - 9 - 5 * rnd(i, 1521)) / 14), a = (rnd(i, 1522) * 2 - 1) * 0.75f, d = (4 + 9 * rnd(i, 1523)) * k; if (q > 0 && q < 1) m.sprite(SMOKE, false, cos(a) * d, G + 1.4f + 3.4f * q, sin(a) * d, (0.9f + 1.6f * q) * k, i + q, alpha(blend(WINE, SOOT, q * 2), 0.5f * smooth(q * 5) * (1 - q))); }
    }
    /** Where the jaws of the great Salamander are over him, as it hovers and breathes. */
    private static final float JAWX = 0.55f, JAWY = 4.85f;
    /** A heap of flame on the ground, as high as the shoulders of whoever stands in it: a glowing cone that melts downward, fire that licks up it. {@code on} it has grown, {@code gone} it sinks together. */
    private static void heap(MagicMesh m, float t, float x, float z, float R, float on, float gone, int salt) {
        if (on < 0.03f || gone >= 0.98f) return; float h = 1.0f * R * on * (1 - 0.7f * gone);
        for (int o = 0; o < 2; o++) { for (int j = 0; j <= 3; j++) for (int i = 0; i <= 9; i++) { int c = i % 9; float f = j / 3f, a = TAU * i / 9, rr = R * mix(1, 0.30f, (float) Math.pow(f, 0.8f)) * (0.85f + 0.3f * rnd(c + j * 9, salt)) * (o == 0 ? 0.88f : 1.05f) * (0.5f + 0.5f * on); m.node(x + cos(a) * rr, G + 0.03f + h * f * (0.9f + 0.2f * rnd(c, salt + 1)), z + sin(a) * rr, o == 0 ? 0.5f : i * 0.33f, o == 0 ? 0.27f : f * 0.6f - t * 0.05f, alpha(o == 0 ? blend(0xFFFF9A20, 0xFFB01A06, rnd(c * 3 + j, salt + 2) * 0.8f + 0.3f * gone) : heat(0.05f + 0.5f * rnd(c + j * 5, salt + 3)), (o == 0 ? 0.95f : 0.8f) * (1 - smooth(gone * 1.5f)) * clear(x, G + 0.5f, z))); } m.net(o == 0 ? SOFT : FLAME, false, 10); }
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float a = i * 2.4f, d = R * (i % 3 == 0 ? 0.45f : 0.95f), H = R * (0.7f + 0.6f * rnd(i, salt + 4)) * on * (1 - 0.5f * gone); flame(m, t, x + cos(a) * d, G + (i % 3 == 0 ? 0.55f * h : 0), z + sin(a) * d, 0.1f * H, H, 0.15f * sin(a) * H, 0.40f * H, 0.10f + 0.3f * gone, 1 - gone, salt + i); }
        m.sign(SOFT, true, x, G + 0.06f, z, 0, 1, 0, 2.6f * R, 0, alpha(AMBER, 0.6f * on * (1 - gone)));
    }

    /** Where the Salamander is on its way into him, {@code u} 0..1 : once round, sinking and closing in, at the end straight from the front into the chest. Leaves it in wx, wy, wz. */
    private static void way(float u, float p) { float a = -5.0f * (float) Math.pow(1 - u, 1.7f), R = (0.15f + 3.8f * (float) Math.pow(1 - u, 0.55f)) * p; wx = cos(a) * R; wy = G + (1.2f + 2.0f * sin(3.1416f * Math.min(1, u * 0.75f + 0.25f)) * (1 - u * u)) * p; wz = sin(a) * R; }
    /** Spirit Dive: the Salamander itself flies round him, a river of fire behind it, and goes head first into his chest (t 14.5, as the merging the mod has). The fire stands up round him, two wings of flame tear open, beat once and fold into the ones he wears. */
    private static void dive(MagicMesh m, float t, float dur, float p) {
        float hit = t - 14.5f, hold = smooth(t / 3) * (1 - smooth((t - dur + 9) / 9)); 
        if (hit < 5) {                                                            // the river it draws behind it
            float head = Math.min(1, t / 14.5f), tail = Math.max(0, head - 0.55f) + 0.55f * smooth(hit / 5);
            if (head > tail + 0.06f) for (int o = mine ? 1 : 0; o < 3; o++) {      // the white heart is only seen from outside
                for (int j = 0; j <= 16; j++) {
                    float q = j / 16f, u = mix(tail, head - 0.05f * (1 - smooth(hit)), q); way(Math.min(1, u + 0.02f), p); float X = wx, Y = wy, Z = wz; way(Math.max(0, u - 0.02f), p); along(X - wx, Y - wy, Z - wz); way(u, p); X = wx; Y = wy; Z = wz;
                    float w = (0.10f + 0.50f * q) * (1 - 0.92f * smooth((q - 0.8f) * 5)) * smooth(q * 9 + 0.1f) * (1 - 0.5f * u * u) * (o == 0 ? 0.55f : o == 1 ? 0.9f : 1.35f) * p * smooth(t / 3); for (int i = 0; i <= 7; i++) { int c = i % 7; at(X, Y, Z, 0, w * (o == 0 ? 1 : 0.7f + 0.6f * rnd(c + j * 7, 1531 + o)), TAU * i / 7); m.node(wx, Math.max(G + 0.03f, wy), wz, o == 0 ? 0.5f : i * 0.3f, o == 0 ? 0.5f : u * 7 - t * 0.3f, alpha(o == 0 ? blend(GOLD, 0xFFFFFFE0, q) : heat((o == 1 ? 0.05f : 0.28f) + 0.35f * (1 - q)), (o == 0 ? smooth(q * 2) : 0.65f * smooth(q * 4)) * eyes(wx, wy, wz))); }
                }
                m.net(o == 0 ? SOFT : FLAME, false, 8);
            }
            for (int i = 0, n = m.some(16, 8); i < n; i++) { float q = (i + 0.5f) / n, u = mix(tail, head, q); way(u, p); float X = wx, Y = wy, Z = wz; way(Math.max(0, u - 0.05f), p); float h = (0.5f + 0.9f * rnd(i, 1541)) * p, e = Math.max(0.05f, (float) Math.sqrt((X - wx) * (X - wx) + (Z - wz) * (Z - wz))); flame(m, t, X, Y, Z, (wx - X) / e * h * 0.8f, 0.75f * h, (wz - Z) / e * h * 0.8f, 0.45f * h, 0.12f + 0.3f * (1 - q), smooth(q * 4) * eyes(X, Y, Z), i + 1542); }
            way(head, p); if (hit < 1) m.light(wx, wy, wz, 1.6f * p, AMBER, 0.55f * smooth(t / 2) * eyes(wx, wy, wz));
        }
        // the ground takes fire under it; at the contact the fire stands up round him and is thrown outward
        float c0 = 1 - smooth((t - dur + 12) / 10); m.sign(SOFT, false, 0, G + 0.02f, 0, 0, 1, 0, 4.2f * p * ease(t / 6), 1, alpha(SOOT, 0.9f * c0)); m.sign(CRACK, true, 0, G + 0.05f, 0, 0, 1, 0, 2.8f * p * ease(t / 6), 2, alpha(blend(GOLD, RED, t / dur), 0.9f * c0)); m.sign(SOFT, true, 0, G + 0.04f, 0, 0, 1, 0, 7 * p, 0, alpha(blend(RED, AMBER, smooth(hit + 1) * (1 - smooth(hit / 14))), 0.75f * hold));
        for (int i = 0, n = m.some(14, 7); i < n && hit < 0; i++) { float a = TAU * (i + rnd(i, 1551)) / n + t * 0.10f, R = (2.6f - 0.9f * smooth(t / 12)) * p, h = (0.6f + 0.8f * rnd(i, 1552)) * (mine ? 1.3f : 1) * p * smooth(t / 3) * (1 + 0.6f * smooth(t / 12)); flame(m, t, cos(a) * R, G, sin(a) * R, -sin(a) * 0.5f * h, h, cos(a) * 0.5f * h, 0.45f * h, 0.16f, 1, i + 1553); }
        if (hit > 0) {
            float g = hit / 9, o = ease(g), q = hit / 9; if (g < 1) for (int i = 0, n = m.some(26, 12); i < n; i++) { int row = i % 2; float a = TAU * (i + 0.7f * rnd(i, 1561)) / n, R = (0.9f + (row == 0 ? 1.0f : 3.0f) * o) * p, h = (row == 0 ? 2.9f : 1.9f) * (0.7f + 0.6f * rnd(i, 1562)) * p * smooth(g * 7) * (1 - 0.6f * g); if (mine && cos(a) > 0.55f) { R += 2.2f * p; h *= 0.45f; } flame(m, t, cos(a) * R, G, sin(a) * R, cos(a) * h * 0.4f, h, sin(a) * h * 0.4f, 0.36f * h, 0.04f + 0.40f * g, 1 - g * g, i + 1563); }
            dust(m, 0, 0, q, 5.5f * p, m.some(14, 7), 1571); if (!mine) stones(m, 0, 0, hit / 13, 4 * p, 2.2f * p, 0.05f * p, m.some(9, 5), 1572); if (q < 1) { if (!mine) m.light(0, 0.1f, 0, 1.6f * p * (1 - q), WHITE, 1 - q); m.halo(0, 1.1f, 0, 0.8f * p, 2.5f * p, alpha(AMBER, 0.6f * (1 - q))); }
        }
        // the wings: long feathers of flame in two layers, the skin between them only glow; they open, beat once and fold away
        float wing = ease((t - 15.5f) / 4.5f), fold = smooth((t - 29) / 7), beat = 0.6f * sin(clamp((t - 20) / 7) * 6.2832f), S = p * wing * (1 - 0.62f * fold); if (wing > 0 && fold < 1) for (int d = -1; d <= 1; d += 2) {
            for (int j = 0; j <= 3; j++) for (int i = 0; i <= 9; i++) { feather(i / 9f, beat, fold, S, p); float f = j / 3f, L = f * (0.72f + 0.14f * (i % 2)), x = wx + ax * L, y = wy + ay * L, z = d * (wz + az * L); m.node(x, y, z, i * 0.3f, f * 1.2f - t * 0.12f, alpha(heat(0.06f + 0.42f * f), (j == 3 ? 0.1f : 0.70f) * (1 - fold) * eyes(x, y, z))); }
            m.net(FLAME, false, 10);
            for (int i = 0, n = m.some(24, 14); i < n; i++) { boolean edge = i % 4 == 0; float g = (i + 0.5f) / n; feather(g, beat, fold, S, p); float f0 = edge ? 0 : 0.08f + 0.40f * (i % 3) / 2, L = edge ? 0.5f : 1.05f - f0 + 0.15f * rnd(i, 1581), x = wx + ax * f0, y = wy + ay * f0, z = d * (wz + az * f0); if (mine && x > -0.8f && Math.abs(z) < 1.5f) continue; flame(m, t, x, y, z, ax * L, ay * L + (edge ? 0.8f * S : 0), d * az * L, (edge ? 0.30f : 0.36f) * S, (edge ? 0 : 0.04f) + 0.26f * f0 + 0.14f * (i % 2), 1 - fold, i + 1582 + d * 30); }
        }
        float near = NEAR; if (mine) NEAR = -9;
        if (mine && hit > -0.5f && hit < 11) for (int i = 0; i < 18; i++) { float g = clamp((hit + 0.5f - 2 * rnd(i, 1641)) / 8.5f); if (g <= 0 || g >= 1) continue; float a = TAU * (i + 0.6f * rnd(i, 1642)) / 18, R = 0.70f + 0.95f * ease(g), h = 2.1f * (0.7f + 0.6f * rnd(i, 1643)) * smooth(g * 5); flame(m, t, 2.1f - 0.6f * g, EY + sin(a) * R * 0.62f, cos(a) * R, -0.9f * h, sin(a) * h * 0.7f + 0.2f, cos(a) * h, 0.36f * h, 0.02f + 0.35f * g, 1 - g * g, i + 1644); }      // it goes into him: the fire bursts past his eyes to all sides
        if (mine && hit > -0.3f && hit < 6) m.light(2.6f, EY - 0.1f, 0, 2.2f, AMBER, 0.75f * smooth((hit + 0.3f) * 1.5f) * (1 - smooth(hit / 6)));
        if (mine && wing > 0 && fold < 1) for (int i = 0; i < 16; i++) { int d = i % 2 * 2 - 1; float g = (i / 2) / 7f, h = (2.4f - 1.0f * g) * wing * (1 - fold); flame(m, t, 2.2f + 0.3f * g, EY + 1.35f - 1.9f * g + 1.1f * beat, d * (3.2f - 0.4f * g) + d * 1.2f * (1 - wing), 0.4f * h, (0.35f - 0.8f * g + 0.6f * beat) * h, -d * 0.62f * h, 0.40f * h, 0.04f + 0.10f * (i / 2 % 3), wing * (1 - fold), i + 1650); }      // the feathers' ends come round into his own view, left and right
        // what stays: flame that licks up his legs, arms and back
        float on = smooth((t - 15) / 5) * (1 - smooth((t - dur + 7) / 7)); if (on > 0) for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = i * 2.4f, y = 0.1f + 1.35f * rnd(i, 1591), h = (0.45f + 0.5f * rnd(i, 1592)) * p, R = 0.34f + 0.12f * rnd(i, 1593); if (mine) { float s = i % 2 * 2 - 1; float side = 0.55f + 1.5f * rnd(i, 1596); flame(m, t, 1.6f, EY - 1.14f + 0.14f * side, s * side, -0.05f, (0.45f + 0.6f * side) * h, s * 0.15f * h, 0.26f * h, 0.12f + 0.1f * rnd(i, 1594), 0.9f * on, i + 1597); } else flame(m, t, cos(a) * R, G + y, sin(a) * R, cos(a) * 0.3f * h - 0.2f * h, h, sin(a) * 0.3f * h, 0.34f * h, 0.12f + 0.12f * rnd(i, 1598), 0.9f * on, i + 1597); }
        NEAR = near;
        embers(m, t, 0, G, 0, 7 * p, 5 * p, 7 * p, m.some(26, 11), hold, 1599); drift(m, t, hold, 1, 1600);
    }
    /** The feather at {@code g} of a wing, 0 at the wrist .. 1 next to the back: its root on the arm of the wing in wx, wy, wz, its whole length in ax, ay, az (z outward). */
    private static void feather(float g, float beat, float fold, float S, float p) { float s = 1 - g, an = mix(0.75f, -1.25f, (float) Math.pow(g, 0.7f)) + beat * (1 - 0.5f * g) - 0.6f * fold, L = mix(3.5f, 1.9f, g) * (0.92f + 0.12f * sin(g * 23)) * S, o = 2.5f * s * S; wx = -0.28f - 0.30f * s * S; wy = 0.30f * p + 1.7f * (float) Math.pow(s, 0.65f) * S * (1 + 0.55f * beat * s); wz = 0.14f + o; ax = -0.22f * L; ay = sin(an) * L; az = cos(an) * L * (g > 0.8f ? 0.7f : 1); }

    /** Flame Armour: he does not move. The pieces come flying as white-hot iron, each strikes home with sparks (the armour the mod has, in its own order and times), and when the last one sits a lion's mane of fire stands round his head and shoulders for one breath. */
    private static void forge(MagicMesh m, float t, float dur, float p) {
        for (int i = 0; i < 10; i++) {
            float T = PLATE[i * 7], x = PLATE[i * 7 + 1], y = G + PLATE[i * 7 + 2], z = PLATE[i * 7 + 3], fx = PLATE[i * 7 + 4] + (mine ? 0.8f : 0), fy = PLATE[i * 7 + 5], fz = PLATE[i * 7 + 6] * (mine ? 0.45f : 1), go = clamp((t - T) / 8), hit = (t - T - 8) / 6; go *= go;
            if (go > 0 && go < 1) { float k = 3.2f * (1 - go), X = x + fx * k, Y = Math.max(G + 0.2f, y + fy * k), Z = z + fz * k; tongue(m, t, X, Y, Z, fx * 1.8f * p, fy * 1.8f * p + 0.2f, fz * 1.8f * p, 0.24f * p, 0.0f, 0, 1, i + 1600); tongue(m, t + 4, X, Y, Z, fx * 1.1f * p, fy * 1.1f * p, fz * 1.1f * p, 0.17f * p, 0.0f, 1, 1, i + 1612); }
            if (hit > 0 && hit < 1) { along(fx, fy, fz); if (!mine) crown(m, t, x, y, z, 0.08f, (0.35f + 0.75f * ease(hit)) * p, 0.35f * p * ease(hit), 0.15f, 0.02f + 0.5f * hit, 1 - hit * hit, 7, 1625 + i); for (int j = 0, n = m.some(6, 3); j < n; j++) { float a = j * 2.4f + i, v = ease(hit) * (0.6f + 1.2f * rnd(j, 1636 + i)); at(x, y, z, 0.7f * v, v, a); m.streak(SPARK, true, wx, Math.max(G + 0.05f, wy - 0.9f * hit * hit), wz, 0.15f * cos(a), 0.12f, 0.15f * sin(a), 0.05f, alpha(RED, 0), alpha(GOLD, 1 - hit)); } }
        }
        float ring = smooth(t / 4) * (1 - smooth((t - 22) / 10)); ringfire(m, t, 0, 0, 2.0f * p * (1.1f - 0.1f * ring), 0.75f * p * ring, ring, 1651); m.sign(SMOKE, false, 0, G + 0.02f, 0, 0, 1, 0, 2.5f * p * ease(t / 5), 1, alpha(SOOT, 0.9f * (1 - smooth((t - dur + 10) / 9)))); m.sign(CRACK, true, 0, G + 0.05f, 0, 0, 1, 0, 2.1f * p * ease(t / 5), 1, alpha(blend(GOLD, RED, t / dur), 1 - smooth((t - 16) / 14))); m.sign(SOFT, true, 0, G + 0.04f, 0, 0, 1, 0, 3.2f * p, 0, alpha(RED, 0.6f * ring));
        float mane = ease((t - 17) / 3) * (1 - smooth((t - 27) / 7)), roar = (t - 17) / 10;      // the mane: two rows of long licks round the face, swept back
        if (mane > 0 && !mine) { along(-1, 0.25f, 0); crown(m, t, -0.02f, 0.72f, 0, 0.30f * p, 1.65f * p * mane, 0.75f * p * mane, 0.22f, 0.35f * (1 - mane), mane, 17, 1660); crown(m, t + 3, -0.25f, 0.40f, 0, 0.35f * p, 1.35f * p * mane, 1.3f * p * mane, 0.10f, 0.16f + 0.35f * (1 - mane), mane, 13, 1664); }
        if (roar > 0 && roar < 1) { along(0.02f, 1, 0); crown(m, t, 0, G + 0.08f, 0, (0.8f + 2.8f * ease(roar)) * p, (1.4f + 3.6f * ease(roar)) * p, 0.9f * p * (1 - roar), 0, 0.05f + 0.5f * roar, 1 - roar * roar, 15, 1671); dust(m, 0, 0, roar, 4.5f * p, m.some(12, 6), 1673); m.light(0, 0.5f, 0, 2 * p * (1 - roar), GOLD, 1 - roar); }
        inside(m, t, smooth((t - 2) / 5) * (1 - smooth((t - dur + 9) / 8)), p, 1680); embers(m, t, 0, G, 0, 3.5f * p, 3 * p, 3.5f * p, m.some(16, 7), smooth(t / 4) * (1 - smooth((t - dur + 9) / 8)), 1690);
    }
    /** Where and when the plates strike: tick it sets off, place on the body, the way it comes from (the times and sides of the armour's own forging). */
    private static final float[] PLATE = {0, 0, 1.75f, 0, 0, 1, 0, 1, -0.05f, 1.2f, 0, -0.9f, 0.2f, 0.1f, 2, 0, 1.4f, 0.45f, 0, 0.3f, 1, 2, 0, 1.4f, -0.45f, 0, 0.3f, -1, 4, 0.05f, 1.05f, 0.48f, 0.4f, 0, 0.9f, 4, 0.05f, 1.05f, -0.48f, 0.4f, 0, -0.9f, 5, 0.05f, 0.75f, 0.5f, 0.4f, -0.4f, 0.8f, 5, 0.05f, 0.75f, -0.5f, 0.4f, -0.4f, -0.8f, 6, 0.1f, 0.35f, 0.14f, 0.5f, -0.3f, 0.5f, 7, 0.1f, 0.35f, -0.14f, 0.5f, -0.3f, -0.5f};

    // ------------------------------------------------------------------ Magna: bat and ball, everything with the whole body
    /** One of his small balls in flight, its seams burning, fire dragged behind it; {@code dx, dy, dz} its way, {@code s} its half width. */
    private static void shot(MagicMesh m, float t, float x, float y, float z, float dx, float dy, float dz, float s, float tail, int salt) {
        float on = clear(x - 0.3f, y, z); if (on < 0.1f) return; along(dx, dy, dz); PaintFigure.rest(); PaintFigure.bend(0, t * 1.9f + salt, salt, t * 1.1f);
        SHOT.draw(m, x, y, z, s / 5.5f, 0, 0, -99, 99, 0.1f, 0xFFFFFFFF); drag(m, t, x, y, z, s * 1.25f, tail, 0.6f, on, 6, salt); m.light(x, y, z, 1.8f * s, AMBER, 0.6f);
    }

    /** A small ball goes off: black splinters, a torn star of fire, dirty smoke that stays. {@code hit} ticks since. */
    private static void pop(MagicMesh m, float t, float hit, float x, float y, float z, float p, int salt) {
        float q = hit / 7, e = hit / 15, o = ease(q * 1.5f); if (e <= 0 || e >= 1) return; along(-1, 0.35f, 0);
        if (q < 1) { crown(m, t, x, y, z, 0.15f * p, (0.5f + 1.3f * o) * p, 0.7f * p * o, 0.25f, 0.02f + 0.55f * q, 1 - q * q, 8, salt); m.light(x, y, z, 1.6f * p * (1 - q), GOLD, 0.6f * (1 - q) * (1 - q)); }
        for (int i = 0; i < 6 && q < 0.8f; i++) { float a = TAU * (i + rnd(i, salt)) / 6, l = (0.9f + 1.4f * rnd(i, salt + 1)) * p; for (int j = 0; j <= 2; j++) { at(x, y, z, 0.1f, o * p * 0.7f + l * j / 2, a); m.point(wx, Math.max(G + 0.05f, wy), wz, 0.12f * p * (j == 1 ? 1 : 0.1f) * (1 - q), i % 2 == 0 ? 0xFF080304 : RED); } m.ribbon(SOFT, false, 0, 0.5f); }
        for (int i = 0, n = m.some(8, 4); i < n; i++) { float a = i * 2.4f, w = (0.35f + 0.45f * ease(e)) * p * (0.7f + 0.5f * rnd(i, salt + 2)); m.sprite(SMOKE, false, x + cos(a) * 0.7f * o * p, Math.max(G + 0.2f, y + sin(a) * 0.5f * o * p + 1.0f * e * p), z + sin(a * 1.7f) * 0.7f * o * p, w, i + e, alpha(i % 3 == 0 && e < 0.35f ? heat(0.3f + 2 * e) : blend(SOOT, SMUT, e), 0.85f * (1 - e))); }
        for (int k = 0; k < 2; k++) m.sign(k == 0 ? SMOKE : CRACK, k == 1, x, G + 0.02f + 0.02f * k, z, 0, 1, 0, 0.9f * p * ease(e * 6), salt, alpha(k == 0 ? SOOT : blend(GOLD, RED, e * 1.5f), 1 - smooth((e - 0.5f) * 2)));
    }

    /** The bat goes through: a torn belt of fire round him, from the right over the front to behind his left shoulder. */
    private static void swung(MagicMesh m, float t, float p) {
        float e = t / 7, a1 = mix(0.5f, -2.5f, ease(t / 3)); if (e >= 1) return;
        for (int o = 0; o < 3; o++) { for (int q = 0; q <= 10; q++) { float f = q / 10f, a = mix(1.5f, a1, f), R = (1.75f + 0.15f * sin(q * 2.1f)) * p; m.point(cos(a) * R, -0.45f + 0.35f * sin(a) + 0.05f * o, sin(a) * R, (o == 0 ? 0.36f : o == 1 ? 0.22f : 0.08f) * p * (0.15f + f) * (0.6f + 0.7f * rnd(q, 1701 + o)) * (1 - 0.6f * e), alpha(o == 0 ? SOOT : o == 1 ? RED : GOLD, (1 - e) * smooth(f * 3 - 2 * e) * clear(cos(a) * R - 0.4f, 0, sin(a) * R))); } m.ribbon(FLAME, false, 3.0f, -t * 0.15f + o * 0.3f); }
        dust(m, 0, 0, t / 9, 2.4f * p, m.some(10, 5), 1705);
    }

    /** Exploding Buckshot: the ball holds for two blocks, then it cannot stand the blow and flies to pieces: nine small ones, each with its own line, some skip off the ground, and everything in front of him goes off. */
    private static void buckshot(MagicMesh m, float t, float dur, float len, float p) {
        swung(m, t, p); float B = 2.6f, T = 1.5f, x0 = mix(1.8f, B, clamp(t / T));
        if (t < T) { along(1, 0, 0); PaintFigure.rest(); PaintFigure.bend(0, t * 3, 0.5f, t); PITCH.draw(m, x0, -0.12f, 0, 0.038f * p * (1 + 0.35f * t / T), 1.57f, 0, -99, 99, 0.1f, 0xFFFFFFFF); drag(m, t, x0, 0, 0, 0.32f * p, 1.1f * p, 0.7f, 1, 9, 1711); }
        pop(m, t, t - T + 0.7f, B, 0, 0, 0.85f * p, 1713);
        for (int i = 0, n = m.some(9, 5); i < n; i++) {
            float yaw = i == 0 ? 0 : (i % 2 == 0 ? 1 : -1) * (0.12f + 0.52f * ((i + 1) / 2) / 4f + 0.10f * rnd(i, 1721)), D = len * (i == 0 ? 0.97f : 0.62f + 0.36f * rnd(i, 1722)) - B, v = 1.7f + 0.9f * rnd(i, 1723), q = (t - T) * v / D, high = i == 0 ? 0 : (0.2f + 1.5f * rnd(i, 1724)) * p, drop = i == 0 ? 0 : -0.5f - 0.7f * rnd(i, 1725); if (q <= 0) continue;
            float f = Math.min(1, q), c = cos(yaw), s = sin(yaw), side = (rnd(i, 1726) - 0.5f) * 2.2f; float hop = i % 3 == 1 ? Math.abs(sin(3.1416f * (f * 1.6f + 0.4f))) * 0.8f - 0.8f : 4 * high * f * (1 - f); float x = B + c * D * f - s * side * f * f, y = Math.max(G + 0.25f, hop + drop * f), z = s * D * f + c * side * f * f;
            for (int o = 0; o < 2; o++) { for (int j = 0; j <= 5; j++) { float g = f * j / 5f, h = i % 3 == 1 ? Math.abs(sin(3.1416f * (g * 1.6f + 0.4f))) * 0.8f - 0.8f : 4 * high * g * (1 - g); m.point(B + c * D * g - s * side * g * g, Math.max(G + 0.2f, h + drop * g) + 0.05f * o + 0.3f * Math.max(0, q - 1) * j / 5f, s * D * g + c * side * g * g, (o == 0 ? 0.20f : 0.07f) * p * (0.3f + j / 5f) * (1 + 0.5f * Math.max(0, q - 1)), alpha(o == 0 ? SOOT : blend(AMBER, WINE, clamp(q - 0.6f)), clamp(1.9f - 0.65f * q) * (0.2f + 0.8f * j / 5f))); } m.ribbon(FLAME, false, 2.4f, -t * 0.05f + i * 0.3f); }
            if (q < 1) shot(m, t, x, y, z, c * D, drop + high * 4 * (1 - 2 * f), s * D, (0.17f + 0.07f * rnd(i, 1727)) * p, 1.7f * p, 1730 + i); else pop(m, t, t - T - D / v, x, y, z, (0.75f + 0.4f * rnd(i, 1728)) * p, 1740 + i);
        }
        m.sign(SOFT, true, len * 0.6f, G + 0.04f, 0, 0, 1, 0, len * 0.6f, 0, alpha(RED, 0.5f * smooth((t - 1) / 3) * (1 - smooth((t - 9) / 10)))); embers(m, t, len * 0.65f, G, 0, 8 * p, 3 * p, 8 * p, m.some(16, 7), smooth((t - 4) / 3) * (1 - smooth((t - dur + 9) / 8)), 1749);
    }

    /** From where on their way his five balls come in: angle round the line (0 = right, up is positive), how far out. */
    private static final float[] WAYS = {1.25f, 4.9f, 0.30f, 5.8f, 2.45f, 4.0f, -0.30f, 3.4f, 3.30f, 5.4f};
    /** Prison Kill Buckshot: five balls from one hand. They fly apart as if he had missed, bend round, their smoke stands round the mark like five bars, and they come in one after the other from five sides. */
    private static void prison(MagicMesh m, float t, float dur, float len, float p) {
        for (int i = 0; i < 5; i++) {
            float a = WAYS[i * 2], R = Math.min(WAYS[i * 2 + 1], 0.34f * len + 1.2f), T0 = 0.3f * i, T1 = 9 + 1.3f * i, f = (t - T0) / (T1 - T0), old = clamp((t - T1) / 12); if (f <= 0 || old >= 1) continue; f = Math.min(1, f); f = f * (0.75f + 0.25f * f);
            curve(1.0f, -0.1f, 0.25f, len * (0.50f + 0.38f * rnd(i, 1750)) + 0.4f * R, Math.max(G + 0.9f, 1.75f * sin(a) * R), 2 * cos(a) * R, len, 0.15f * sin(a), 0.2f * cos(a)); float back = Math.max(0, mix(-0.1f, 0.35f, clamp(t / T1)) + 0.6f * old);
            for (int o = 0; o < 3; o++) { for (int j = 0; j <= 11; j++) { float u = j / 11f, g = mix(back, f, u); go(g); float w = (o == 0 ? 0.30f : o == 1 ? 0.17f : 0.06f) * p * (0.55f + 0.9f * rnd(j + (int) (g * 9), 1751 + o + i)) * (0.35f + 0.65f * u) * (1 + 0.8f * old); m.point(wx, Math.max(G + 0.1f, wy) + 0.25f * (1 - u) + 0.6f * old, wz, w, alpha(o == 0 ? SOOT : o == 1 ? heat(0.45f + 0.35f * (1 - u) + 0.4f * old) : heat(0.12f + 0.5f * (1 - u) + 0.6f * old), smooth(u * 4) * (1 - old * old) * clear(wx - 0.4f, wy, wz))); } m.ribbon(FLAME, false, 4.0f, -t * 0.12f + o * 0.3f + i * 0.2f); }
            go(f); if (t < T1) { float X = wx, Y = Math.max(G + 0.3f, wy), Z = wz; for (int k = 0; k < 3; k++) { float g = frac(t * 0.2f + k / 3f), L = 0.9f * p, b = k * 2.1f + i; at(0, 0, 0, -L, 0.5f * L, b); tongue(m, t, X, Y, Z, wx, wy, wz, 0.15f * p, 0.10f + 0.3f * g, 0.6f, 1 - g * g, i * 5 + k + 1760); } shot(m, t, X, Y, Z, ax, ay, az, 0.27f * p * (0.45f + 0.55f * smooth((t - T0) / 4)), 1.9f * p, 1770 + i); } else pop(m, t, t - T1, len, 0.3f * sin(a), 0.35f * cos(a), (0.85f + 0.22f * i) * p, 1780 + i);
        }
        float h = t - 14.2f, e = h / (dur - 14.2f); if (h > 0 && e < 1) { float o = ease(h / 8); along(0.02f, 1, 0); if (h < 8) crown(m, t, len, G + 0.08f, 0, 2.6f * p * o, (0.6f + 3.6f * o) * p, 0.7f * p * (1 - h / 8), 0, 0.10f + 0.5f * h / 8, 1 - h / 8, 14, 1791); stones(m, len, 0, h / 14, 3.4f * p, 2.6f * p, 0.05f * p, m.some(10, 5), 1793); dust(m, len, 0, h / 12, 4 * p, m.some(12, 6), 1795); scar(m, t, len, 0, 1.7f * p, e, 1797); }
        dust(m, 0.4f, 0, t / 8, 1.8f * p, m.some(8, 4), 1799);
    }

    /** Grand Slam: a bat as long as a cart, made of fire that turns round itself, comes round with him from right to left; three balls as big as heads leave it at once. */
    private static void slam(MagicMesh m, float t, float dur, float len, float p) {
        float a = mix(1.15f, -2.35f, ease(t / 4.2f)), away = smooth((t - 3.4f) / 3.6f), c = cos(a), s = sin(a), up = 0.06f + 0.42f * smooth((-a - 0.6f) / 1.6f), L = 5.0f * p * smooth(t * 1.2f + 0.45f);
        if (away < 1) {
            along(c, up, s); float x0 = 0.25f, y0 = -0.35f, z0 = 0.05f;
            for (int o = 0; o < 3; o++) {
                for (int j = 0; j <= 9; j++) for (int i = 0; i <= 9; i++) { int k = i % 9; float f = j / 9f, A = TAU * i / 9, R = (j == 9 ? 0.30f : 0.13f + 0.55f * smooth((f - 0.18f) / 0.65f)) * p * (o == 0 ? 1.12f : o == 1 ? 0.84f : 0.5f) * (1 + 0.52f * cos(A * 2 - f * 9 + t * 1.6f)) * (0.85f + 0.3f * rnd(k + j * 5, 1801 + o)) * (1 + 0.7f * away); at(x0, y0, z0, f * L * (o == 2 ? 0.94f : 1), R, A); m.node(wx, Math.max(G + 0.05f, wy), wz, i * 0.33f, f * 2.6f - t * 0.3f, alpha(heat((o == 0 ? 0.66f - 0.24f * cos(A * 2 - f * 9 + t * 1.6f) : o == 1 ? 0.48f - 0.16f * cos(A * 2 - f * 9 + t * 1.6f) : 0.16f) + 0.5f * away), smooth((1 - away) * 2 - rnd(k + j, 1804) * 0.8f) * clear(wx, wy, wz))); }
                m.net(FLAME, false, 10);
            }
            for (int o = 0; o < 2; o++) { for (int q = 0; q <= 7; q++) for (int j = 0; j <= 3; j++) { float g = q / 7f, b = Math.min(1.5f, a + 1.5f * g * smooth(t / 1.5f)), l = mix(0.45f, 1.04f, j / 3f) * L * (1 - 0.12f * g * rnd(q, 1806)); m.node(x0 + cos(b) * l, Math.max(G + 0.05f, y0 + up * l * (1 - g) + 0.3f * g * (rnd(q * 4 + j, 1807) - 0.5f) + 0.06f * o), z0 + sin(b) * l, g * 2.2f, j * 0.5f - t * 0.1f + o * 0.4f, alpha(heat((o == 0 ? 0.55f : 0.2f) + 0.4f * g + 0.4f * away), (1 - g) * (j == 0 || j == 3 ? 0.25f : 0.95f) * (1 - away) * clear(cos(b) * l, 0, sin(b) * l))); } m.net(FLAME, false, 4); }
            for (int i = 0, n = m.some(13, 7); i < n; i++) { float f = 0.35f + 0.65f * (i + rnd(i, 1808)) / n, b = i * 2.4f, l = (1.1f + 1.3f * rnd(i, 1809)) * p * (0.5f + 0.7f * f); at(x0, y0, z0, f * L, 0.45f * p * f, b); tongue(m, t, wx, wy, wz, 0.25f * c * l - s * -0.85f * l, 0.30f * l * sin(b) + 0.2f * l, 0.25f * s * l - c * 0.85f * l * (a < 1.2f ? -1 : 1), 0.30f * p, 0.10f + 0.25f * rnd(i, 1810) + 0.4f * away, 0, 1 - away, i + 1812); }      // the air it has set on fire
        }
        float hit = 0.7f, X = 2.6f + (t - hit) * 2.0f, over = X - len; along(1, 0, 0);
        if (t >= hit && over < 0) for (int i = -1; i <= 1; i++) { float yaw = 0.12f * i, x = cos(yaw) * X, z = sin(yaw) * X, r = 0.34f * p; along(1, 0, yaw); PaintFigure.rest(); PaintFigure.bend(0, -t * 1.7f + i, 0.5f + i, 1.2f); PITCH.draw(m, x, 0, z, r / 6, 1.57f, 0, -99, 99, 0.1f, 0xFFFFFFFF); drag(m, t, x, 0, z, r * 1.2f, 3.6f * p * smooth((X - 2) / 5), 0.55f, 1, 9, 1811 + i); m.light(x, 0, z, 1.8f * r, AMBER, 0.8f); }
        if (t < hit + 5) { float q = clamp((t - hit) / 5); if (q > 0) { along(1, 0, 0); crown(m, t, 2.2f, 0, 0, 0.4f * p, (0.8f + 2.0f * ease(q)) * p, -0.8f * p * q, 0.1f, 0.05f + 0.5f * q, (1 - q) * 0.9f, 11, 1821); m.light(2.4f, 0, 0, 1.2f * p * (1 - q), GOLD, 0.6f * (1 - q)); } along(1, 0, 0); speed(m, t, 0, 0, 0, len, 1.4f * p, 3.4f * p, smooth(t) * (1 - smooth((t - 6) / 3)), m.some(22, 9), 1823); }
        for (int i = 0, n = m.some(24, 10); i < n; i++) { int k = i % 3 - 1; float f = (i + 0.5f) / n, q = (t - hit - (f * len - 2.6f) / 2) / (9 + 4 * rnd(i, 1831)); if (q <= 0 || q >= 1) continue; m.sprite(SMOKE, false, f * len, 0.15f + 0.6f * q + 0.3f * (rnd(i, 1832) - 0.5f), f * len * 0.12f * k + 0.3f * (rnd(i, 1833) - 0.5f), (0.25f + 0.55f * ease(q)) * p, i + q, alpha(blend(blend(RED, SOOT, q * 9), SMUT, q), 0.8f * (1 - q) * smooth(q * 10))); }
        dust(m, 0, 0, t / 10, 3 * p, m.some(12, 6), 1835);
    }

    /** Where one of the three comes down: the ground is torn open toward the back, a fan of fire and clods, a black flower of smoke. */
    private static void homer(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, q = clamp(t / 8), o = ease(q); along(0.5f, 1, 0);
        crown(m, t, 0, G + 0.3f, 0, 0.2f * p, (0.8f + 2.3f * o) * p, 2.2f * p * o, 0.12f, 0.03f + 0.55f * q, 1 - q * q, 11, 1841); along(0.02f, 1, 0); if (q < 0.9f) crown(m, t, 0, G + 0.08f, 0, 2.2f * p * o, (0.5f + 2.9f * o) * p, 0.6f * p * (1 - q), 0, 0.15f + 0.4f * q, 1 - q, 11, 1843); m.light(0, -0.4f, 0, 1.4f * p * (1 - q) * (1 - q), GOLD, 0.7f * (1 - q));
        for (int i = 0; i < 9 && q < 1; i++) { float a = TAU * (i + 0.7f * rnd(i, 1845)) / 9, l = (1.6f + 1.8f * rnd(i, 1846)) * p * ease(q * 2.5f); along(1, 0.2f, 0); for (int j = 0; j <= 2; j++) { at(0, 0, 0, 0.3f * j, l * (0.5f + 0.5f * j / 2), a); m.point(wx, Math.max(G + 0.05f, wy), wz, 0.30f * p * (1 - j / 2f) * (1 - q), 0xFF080304); } m.ribbon(SOFT, false, 0, 0.5f); }
        for (int i = 0, n = m.some(18, 8); i < n; i++) { float a = i * 2.4f, h = (i + 0.5f) / n, v = clamp((t - rnd(i, 1847)) / (14 + 8 * rnd(i, 1848))), u = ease(v * 2), R = (1.9f - 1.0f * h) * (0.35f + rnd(i, 1854)) * u * p; if (v > 0 && v < 1) m.sprite(SMOKE, false, cos(a) * R + 0.5f * u, Math.max(G + 0.3f, G + 0.4f + (2.4f * h * u + 1.4f * v * v) * p), sin(a) * R, (0.45f + 0.65f * u) * p * (0.55f + 1.1f * rnd(i, 1849) * (1.2f - 0.6f * h)), i * 1.7f + v, alpha(i % 3 == 0 ? heat(0.25f + 1.8f * v) : blend(SOOT, SMUT, v), 0.92f * (1 - v * v))); }
        stones(m, 0, 0, t / 13, 3.2f * p, 2.4f * p, 0.05f * p, m.some(7, 4), 1851); dust(m, 0, 0, t / 11, 3.4f * p, m.some(9, 5), 1853);
        for (int k = 0; k < 2; k++) m.sign(k == 0 ? SMOKE : CRACK, k == 1, 0, G + 0.02f + 0.02f * k, 0, 0, 1, 0, 2.0f * p * ease(e * 6), k + 1, alpha(k == 0 ? SOOT : blend(GOLD, RED, e * 1.5f), 1 - smooth((e - 0.6f) * 2.5f)));
    }

    /** Soul Chain Deathmatch: his fist sends the chain out, it bites into the other one's chest and snaps tight. His half burns red, the other half blue; every second a pull goes through it and light runs from the blue end to his. */
    private static void chain(MagicMesh m, float t, float dur, float len, float p) {
        len = tie(len); float grown = ease(t / 4.5f), end = smooth((t - dur + 10) / 9), beat = frac((t - 8) / 20) * 20, pull = t < 8 ? 0 : Math.max(0, 1 - beat / 5), slack = mix(0.9f, 0.24f + 0.02f * len, smooth((t - 4) / 3)) * (1 - 0.7f * pull), x0 = 0.75f, y0 = -0.70f, X = mix(x0, len, grown); int n = Math.max(6, Math.min(m.some(20, 10), (int) (len / 0.72f))); float each = (len - x0) / n; if (end >= 1) return;
        int red = 0xFFFF6A1C, blue = 0xFF3C8CFF;
        for (int i = 0; i < n; i++) {
            float f = (i + 0.5f) / n, x = x0 + (len - x0) * f, gone = clamp(end * 1.8f - 0.8f * Math.abs(f - 0.5f) * 2); if (x > X + 0.2f || gone >= 1) continue; float wild = 0.5f * (1 - smooth((t - 3) / 4)) + 0.16f * pull, y = mix(y0, 0, f) - 4 * slack * f * (1 - f) + wild * sin(f * 9 - t * 1.6f) * sin(3.1416f * f) - 0.6f * gone, z = 0.35f * (1 - f) + wild * cos(f * 7 - t * 1.3f) * sin(3.1416f * f), run = t < 8 ? 0 : clamp(1 - Math.abs(f - 1 + beat / 9) * 5);
            PaintFigure.rest(); PaintFigure.bend(0, 0, 0, i % 2 * 1.5708f + 0.2f * sin(i + t * 0.2f)); int tint = blend(blend(red, blue, smooth((f - 0.44f) / 0.12f)), 0xFFFFFFFF, 0.18f + 0.6f * run); put(x, y, z, len); x = wx; y = wy; z = wz; float slope = (RISE - y0) / (len - x0) - 4 * slack * (1 - 2 * f) / (len - x0);
            LINK.draw(m, x, y, z, each / 9.6f, (float) Math.atan2(DX, DZ), -(float) Math.atan(slope), G - y, 99, 0.1f, alpha(tint, (gone > 0 ? 0.42f * (1 - gone) : 1) * (clear(x, y, z) > 0.7f ? 1 : 0)));
            if (i % 2 == 0) { if (f > 0.5f) { WHITE = FIRES[1][0]; GOLD = FIRES[1][1]; AMBER = FIRES[1][2]; RED = FIRES[1][3]; WINE = FIRES[1][4]; } else { WHITE = FIRES[0][0]; GOLD = FIRES[0][1]; AMBER = FIRES[0][2]; RED = FIRES[0][3]; WINE = FIRES[0][4]; } float q = frac(t * 0.06f + i * 0.37f), l = (0.55f + 0.5f * rnd(i, 1861) + 0.5f * run) * p; tongue(m, t, x, y + 0.05f, z, DX * (f > 0.5f ? 0.35f : -0.35f) * l, 0.9f * l, DZ * (f > 0.5f ? 0.35f : -0.35f) * l + 0.25f * l * sin(i * 2f), 0.19f * p, 0.08f + 0.3f * q, 0, (1 - end) * (0.6f + 0.4f * run), i + 1862); }
        }
        for (int s = 0; s < 2; s++) {                                             // the two souls it is made of
            int[] c = FIRES[s]; WHITE = c[0]; GOLD = c[1]; AMBER = c[2]; RED = c[3]; WINE = c[4]; if (s == 1 && tied) G = FOOT; else if (tied) G = TY - 1.5f; put(s == 0 ? 0 : len, 0, 0, len); float x = wx, z0 = wz, on = (s == 0 ? smooth(t / 3) : smooth((t - 4) / 3)) * (1 - end), h = (s == 0 ? 1.9f + 0.5f * smooth(t / dur) : 1.9f - 0.8f * smooth(t / dur)) * p; float near = NEAR; NEAR = s == 0 && self(m) ? 1.4f : -9;
            for (int i = 0, k = m.some(9, 5); i < k; i++) { float q = frac(t * 0.06f + rnd(i, 1871 + s)), a = i * 2.4f, R = 0.42f, L = (0.55f + 0.6f * rnd(i, 1873)) * h * 0.6f; tongue(m, t, x + cos(a) * R, G + 0.2f + 1.0f * rnd(i, 1875) + 0.3f * q, z0 + sin(a) * R, cos(a) * 0.35f * L, L, sin(a) * 0.35f * L, 0.22f * p, 0.06f + 0.3f * q, 0.3f * q, on * smooth(q * 5) * (1 - q * q), i + 1876 + s * 10); }
            NEAR = near; m.sign(SOFT, true, x, G + 0.04f, z0, 0, 1, 0, 1.9f * p, 0, alpha(RED, 0.6f * on)); m.sign(SMOKE, false, x, G + 0.02f, z0, 0, 1, 0, 1.2f * p, s, alpha(SOOT, 0.8f * on)); if (s == 1 || NEAR < 0 || !self(m)) embers(m, t, x, G, z0, 1.6f, 2.4f, 1.6f, m.some(9, 4), on, 1897 + s);
            float hit = t - 4.4f; if (s == 1) smackAt(m, t, hit, len, p); if (s == 1 && pull > 0) { m.light(x - 0.3f * DX, TY + RISE, z0, 0.8f * p * pull, GOLD, pull); dust(m, x, z0, beat / 10, 1.8f * p, m.some(8, 4), 1899); }
        }
    }
    private static void smackAt(MagicMesh m, float t, float hit, float len, float p) { along(DX, 0, DZ); put(len, 0, 0, len); float x = wx, z = wz; smack(m, t, hit, x, wy, z, 0.8f * p, 1901); dust(m, x, z, hit / 10, 2.4f * p, m.some(10, 5), 1903); }

    private static boolean self(MagicMesh m) { float x = m.eye(0) - TX, y = m.eye(1) - TY, z = m.eye(2) - TZ; return x * x + y * y + z * z < 0.6f; }

    /** A place on the rope: out of his fist in a wave that dies down, then round and round the one it caught. */
    private static void lay(float t, float f, float len, float tight) {
        float split = 0.52f; if (f < split) { float g = f / split, wave = 0.75f * (1 - smooth((t - 2) / 5)) + 0.05f; wx = mix(0.75f, len, g); wy = mix(-0.35f, -0.55f, g) - 0.55f * sin(3.1416f * g) * (1 - 0.8f * tight) + wave * sin(g * 11 - t * 1.4f) * sin(3.1416f * g); wz = mix(0.28f, 0.62f * (1 - 0.3f * tight), g) + wave * cos(g * 8 - t * 1.1f) * sin(3.1416f * g); }
        else { float g = (f - split) / (1 - split), a = 1.5708f - g * TAU * 3.2f, R = mix(1.25f, 0.50f, tight) * (1 + 0.10f * sin(g * 23)); wx = len + cos(a) * R; wz = sin(a) * R; wy = -0.55f + (g < 0.75f ? 1.05f * g : 0.79f - 2.0f * (g - 0.75f)); }
        put(wx, wy, wz, len);
    }
    /** Flame Rope Binding Formation: a rope of two strands of fire, thick as an arm, thrown like a lasso. It runs round its prey three times, he hauls, it goes tight and burns. In the end it burns through from his hand on. */
    private static void rope(MagicMesh m, float t, float dur, float len, float p) {
        len = tie(len); put(len, 0, 0, len); float ex = wx, ey = wy, ez = wz, out = clamp(t / 5.5f), tight = smooth((t - 5) / 2.5f), end = clamp((t - dur + 11) / 10), from = end * 0.55f, pull = t < 7 ? 0 : Math.max(0, 1 - frac((t - 7) / 16) * 16 / 5); out = out * (1.5f - 0.5f * out); if (end >= 1) return; int rows = 46;
        for (int s = 0; s < 2; s++) {
            for (int j = 0; j <= rows; j++) {
                float f = mix(from, out, j / (float) rows); lay(t, Math.min(1, f + 0.012f), len, tight); float bx1 = wx, by1 = wy, bz1 = wz; lay(t, f, len, tight); float x = wx, y = wy, z = wz; along(bx1 - x, by1 - y, bz1 - z); at(x, y, z, 0, 0.085f * p, s * 3.1416f + f * len * 5.2f); x = wx; y = wy; z = wz;
                float w = 0.125f * p * (0.8f + 0.4f * rnd(j, 1911 + s)) * (j == rows ? 0.3f : 1) * (1 - 0.5f * end); int hot = heat((s == 0 ? 0.10f : 0.50f) + 0.16f * rnd(j, 1913) - 0.10f * pull + 0.45f * end);
                for (int i = 0; i <= 4; i++) { at(x, y, z, 0, w * (i % 4 == 0 ? 1.15f : 0.9f), TAU * i / 4); m.node(wx, Math.max(G + 0.05f, wy), wz, i * 0.25f + s * 0.4f, f * 7 - t * 0.05f, alpha(i % 4 == 0 ? blend(hot, WINE, 0.55f) : hot, (1 - smooth(end * 3 - 2)) * clear(x, y, z))); }
            }
            m.net(FLAME, false, 5);
        }
        for (int i = 0, n = m.some(22, 10); i < n; i++) { float f = mix(from, out, (i + rnd(i, 1921)) / n), q = frac(t * 0.09f + rnd(i, 1922)), L = (0.45f + 0.5f * rnd(i, 1923) + 0.3f * pull) * p; L *= f < 0.52f ? 0.35f + 0.65f * smooth(f * 3) : 0.55f; lay(t, f, len, tight); tongue(m, t, wx, wy + 0.06f, wz, -0.35f * L, 0.85f * L, 0.3f * L * sin(i * 2.4f), 0.15f * p, 0.10f + 0.35f * q, 0.3f, smooth(q * 5) * (1 - q * q) * (1 - end), i + 1924); }
        lay(t, out, len, tight); if (t < 6) m.light(wx, wy, wz, 0.6f * p, GOLD, 0.8f); float b = (t - 6) / 9; if (b > 0 && b < 1) { along(0.02f, 1, 0); crown(m, t, ex, ey - 0.2f, ez, 0.6f * p, (0.9f + 1.0f * ease(b)) * p, 0.4f * p, 0.1f, 0.1f + 0.5f * b, 1 - b, 10, 1931); dust(m, ex, ez, b, 2.4f * p, m.some(10, 5), 1933); }
        float on = smooth((t - 4) / 3) * (1 - end); G = FOOT; m.sign(SMOKE, false, ex, G + 0.02f, ez, 0, 1, 0, 1.6f * p, 2, alpha(SOOT, 0.85f * on)); m.sign(CRACK, true, ex, G + 0.05f, ez, 0, 1, 0, 1.3f * p, 1, alpha(blend(RED, GOLD, pull), 0.8f * on)); m.sign(SOFT, true, ex, G + 0.04f, ez, 0, 1, 0, 2.4f * p, 0, alpha(RED, (0.45f + 0.3f * pull) * on));
        for (int i = 0; i < 5; i++) { put(len * (i + 0.5f) / 5, 0, 0.3f, len); m.sign(SOFT, true, wx, G + 0.04f, wz, 0, 1, 0, 1.3f * p, 0, alpha(RED, 0.25f * smooth((t - i) / 2) * (1 - end))); } embers(m, t, ex, G, ez, 2.4f * p, 2.6f * p, 2.4f * p, m.some(14, 6), on, 1935);
        if (end > 0) for (int i = 0; i < 10; i++) { float f = 0.05f * (i + 1), q = clamp((end - f) * 2.6f); if (q <= 0 || q >= 1) continue; lay(t, f, len, tight); m.streak(SPARK, true, wx, Math.max(G + 0.05f, wy - 0.9f * q * q), wz + 0.3f * q * sin(i * 2f), 0.1f, -0.25f, 0, 0.06f, alpha(RED, 0), alpha(GOLD, 1 - q)); }
    }

    /** Gambler's Base Run: his feet catch fire and he is gone, head down, all on one throw. Two wheels of fire run where his legs are, the way he took tears open and burns behind him, and he comes in sliding in a fan of dirt. */
    private static void run(MagicMesh m, float t, float dur, float len, float p) {
        float X = len * ease(t / 4.2f), end = clamp(t / dur), slide = smooth((t - 2.5f) / 2);
        for (int d = -1; d <= 1; d += 2) for (int o = 0; o < 2; o++) {              // a torn wall on both sides of the way
            for (int i = 0; i <= 16; i++) for (int j = 0; j <= 3; j++) { float f = i / 16f, x = 0.1f + (X - 0.1f) * f, g = j / 3f, age = clamp((t - 4.2f * f) / (7 + 13 * f)), h = (0.55f + 1.7f * rnd(i, 1941 + d) * frac(rnd(i, 1942) + 0.25f * sin(t * 0.5f + i))) * p * (o == 0 ? 1 : 0.6f) * smooth(f * 8 + 0.2f) * (1 - age * age) * smooth((1 - f) * 5 + 0.15f); m.node(x - 0.7f * h * g, G + 0.03f + h * g, d * (0.22f + 0.10f * rnd(i, 1943) + (0.35f + 0.5f * age) * g * h), f * len * 0.45f + o * 0.3f, g * 0.7f * Math.max(0.6f, h) - t * 0.12f, alpha(heat((o == 0 ? 0.42f : 0.08f) + 0.30f * g + 0.5f * age), (j == 0 ? 0.55f : j == 3 ? 0.08f : 1) * (1 - age * age) * clear(x, G + h * g, d * 0.4f))); }
            m.net(FLAME, false, 4);
        }
        float legs = smooth(t * 2) * (1 - smooth((t - 4) / 2.5f)); if (legs > 0.03f) for (int d = -1; d <= 1; d += 2) { along(0, 0, d); crown(m, t * 3, X, G + 0.55f, d * 0.24f, 0.22f * p, 0.95f * p, 0.25f, 0.05f, 0.04f, legs, 10, 1951 + d); }      // the wheels
        float ex = m.eye(0), rush = 1 - smooth((t - 5) / 9); if (Math.abs(m.eye(2)) < 0.5f && Math.abs(m.eye(1)) < 1.2f && ex > -0.6f && ex < len + 0.6f && rush > 0.03f) {      // his own eyes: fire beats up at both sides below and streams back past him, the middle is free
            float near = NEAR; NEAR = 0.2f; for (int i = 0; i < 12; i++) { float d = i % 2 * 2 - 1, q = frac(t * 0.17f + i / 12f), L = 0.8f + 0.6f * rnd(i, 1981); tongue(m, t, ex + 2.5f - 1.3f * q, G + 0.45f + 0.35f * rnd(i, 1982), d * (1.15f + 0.45f * rnd(i, 1983)), -0.9f * L, 0.75f * L, d * 0.5f * L, 0.26f, 0.06f + 0.35f * q, 0.3f, rush * smooth(q * 5) * (1 - q * q), i + 1984); }
            along(1, 0, 0); speed(m, t, ex, 0, 0, 8, 1.3f, 3.2f, smooth(t) * (1 - smooth((t - 3.5f) / 3)), m.some(20, 8), 1999); NEAR = near; }
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float f = (i + 0.4f) / n, age = (t - 4.2f * f * f) / 16; if (age <= 0 || age >= 1) continue; float z = (i % 2 == 0 ? 0.2f : -0.2f), x = len * f * 0.8f; m.sign(SMOKE, false, x, G + 0.02f, z, 0, 1, 0, 0.55f * p, i, alpha(SOOT, 0.9f * (1 - age * age))); mark(m, x - 0.32f, z, x + 0.30f, z * 1.15f, 0.13f * p, 0.03f, alpha(blend(GOLD, WINE, age * 1.3f), 1 - age * age), i); }      // his soles, burnt in
        along(-1, 0.25f, 0); float k = t / 7; if (k < 1) crown(m, t, 0.1f, G + 0.35f, 0, 0.2f * p, (0.6f + 1.4f * ease(k)) * p, 2.4f * p * ease(k), 0.10f, 0.05f + 0.6f * k, 1 - k * k, 10, 1961); dust(m, 0, 0, t / 10, 2.6f * p, m.some(12, 6), 1963); stones(m, 0, 0, t / 11, 2.2f * p, 1.0f * p, 0.04f * p, m.some(6, 3), 1965);
        for (int i = 0, n = m.some(20, 9); i < n; i++) { float q = (t - 2.6f - 1.6f * rnd(i, 1971)) / (7 + 6 * rnd(i, 1972)); if (q <= 0 || q >= 1) continue; float a = (rnd(i, 1973) - 0.5f) * 1.9f, D = (0.4f + 2.8f * ease(q)) * p; m.sprite(SMOKE, false, len - 0.8f + cos(a) * D, G + 0.2f + 1.0f * q * rnd(i, 1974), sin(a) * D, (0.3f + 0.6f * q) * p, i + q, alpha(blend(DUST, SMUT, q), 0.8f * (1 - q))); }      // the slide throws dirt ahead
        for (int d = -1; d <= 1; d += 2) mark(m, len * 0.68f, d * 0.2f, mix(len * 0.68f, len + 0.2f, slide), d * 0.24f, 0.12f * p, 0.04f, alpha(SOOT, 0.9f * slide * (1 - smooth((end - 0.6f) * 2.5f))), 3 + d);
        m.light(X, G + 0.5f, 0, 1.3f * p * legs, AMBER, legs); for (int i = 0; i < 4; i++) m.sign(SOFT, true, len * (i + 0.5f) / 4, G + 0.04f, 0, 0, 1, 0, 1.8f * p, 0, alpha(RED, 0.6f * smooth(t - i) * (1 - smooth((t - 6 - 2 * i) / 8)))); embers(m, t, len * 0.5f, G, 0, len, 2.2f, 1.6f, m.some(16, 7), smooth(t / 3) * (1 - smooth((end - 0.6f) * 2.5f)), 1975);
    }

    /** One bolt of Luck's: a jagged line that keeps its shape for two ticks and then takes another, blue skin, pale heart. */
    private static void bolt(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float wild, float w, float on, int seed) {
        for (int o = 0; o < 2; o++) { for (int j = 0; j <= 9; j++) { float f = j / 9f, k = wild * smooth(f * 6) * smooth((1 - f) * 6 + 0.2f); m.point(mix(x0, x1, f) + (rnd(j, seed + 2) - 0.5f) * 0.6f * wild, Math.max(G + 0.05f, mix(y0, y1, f) + (rnd(j, seed) - 0.5f) * 2 * k), mix(z0, z1, f) + (rnd(j, seed + 1) - 0.5f) * 2 * k, w * (o == 0 ? 1 : 0.38f) * (j == 0 || j == 9 ? 0.2f : 0.7f + 0.6f * rnd(j, seed + 3)), alpha(o == 0 ? 0xFF1F7CFF : 0xFFE6FAFF, on)); } m.ribbon(SOFT, false, 0, 0.5f); }
    }

    /** Flame-Lightning Explosive Cannon: he puts both fists together and lets it all go at once. A trunk of wild fire, and round it, never touching it for long, blue lightning with hard corners; where it ends both go off. */
    private static void cannon(MagicMesh m, float t, float dur, float len, float p) {
        float X = Math.min(len, t * 11), stop = clamp((t - dur * 0.46f) / (dur * 0.30f)), go = smooth(t / 1.5f), x0 = Math.max(0.9f, hx), y0 = hy, z0 = hz; int beat = (int) (t / 1.6f) * 7; boolean own = m.eye(0) * m.eye(0) + m.eye(1) * m.eye(1) + m.eye(2) * m.eye(2) < 0.6f; if (own) y0 -= 0.25f; along(len - x0, -y0, -z0);
        if (stop < 1) for (int o = 0; o < 3; o++) {
            for (int j = 0; j <= 16; j++) { float f = j / 16f, l = mix(X * stop * 0.9f, X, f), wide = (own ? 0.13f + 0.42f * f : 0.14f + 0.34f * smooth(l / 4) + 0.30f * f * f) * (1 + 0.16f * sin(l * 1.3f - t * 2.2f)) * (1 - 0.75f * stop) * p * go; for (int i = 0; i <= 8; i++) { int c = i % 8; at(x0, y0, z0, l + 0.7f * (rnd(c + j * 3, 1981) - 0.5f), wide * (o == 0 ? 1.2f : o == 1 ? 0.8f : 0.36f) * (0.6f + 0.85f * rnd(c * 5 + j + (int) t * 3, 1982 + o)), TAU * i / 8 + 0.25f * l); m.node(wx, Math.max(G + 0.08f, wy), wz, i * 0.33f + o * 0.3f, l * 0.22f - t * 0.75f, alpha(heat((o == 0 ? 0.56f : o == 1 ? 0.30f : 0.02f) + 0.16f * (rnd(c + j, 1985) - 0.5f) + 0.4f * stop), (j >= 15 ? 0.7f * (16 - j) : 1) * smooth((1 - stop) * 3 - 1.6f * rnd(c + j * 3, 1986)) * clear(wx - 0.4f, wy, wz))); } }
            m.net(FLAME, false, 9);
        }
        if (stop < 1) for (int i = 0, n = m.some(own ? 9 : 16, 7); i < n; i++) { float q = frac(t * 0.11f + rnd(i, 1987)), l = Math.max(own ? 3.5f : 1.2f, X * (0.08f + 0.85f * (i + q) / n)), a = i * 2.4f, L = (0.9f + 1.1f * rnd(i, 1988)) * p * (own ? 0.6f : 1); at(x0, y0, z0, l, 0.34f * p, a); float x = wx, y = wy, z = wz; at(0, 0, 0, 0.75f * L, 0.75f * L, a + 0.5f); tongue(m, t, x, y, z, wx, wy, wz, 0.30f * p, 0.12f + 0.5f * q + 0.3f * stop, 0, go * smooth(q * 6) * (1 - q * q) * (1 - stop), i + 1989); }      // it tears at the edges all the way
        float live = go * (1 - smooth((t - dur * 0.62f) / 4)); if (live > 0.05f) for (int i = 0; i < (own ? 3 : 6); i++) { float l0 = X * rnd(i + beat, 1991) * 0.6f, l1 = Math.min(X, l0 + X * (0.35f + 0.4f * rnd(i + beat, 1992))), a = TAU * rnd(i + beat, 1993), b = a + 2.2f * (rnd(i + beat, 1994) - 0.3f), R = (own ? 1.5f : 0.95f) * p; if (l0 < (own ? 5 : 1.6f)) l0 = own ? 5 : 1.6f; if (l1 < l0 + 1) continue; at(x0, y0, z0, l0, R * 0.6f, a); float x = wx, y = wy, z = wz; at(x0, y0, z0, l1, R * (1 + 0.8f * rnd(i + beat, 1995)), b); bolt(m, x, y, z, wx, wy, wz, 0.55f * p, 0.13f * p, live, i * 11 + beat); if (i < 3) bolt(m, wx, wy, wz, wx + 0.8f, G + 0.05f, wz + (rnd(i + beat, 1996) - 0.5f) * 2, 0.35f, 0.07f * p, live, i * 13 + beat); }
        float q = clamp(t / 6); if (q < 1) { along(1, 0, 0); crown(m, t, x0 + 0.5f, y0, z0, 0.25f * p, (0.6f + 1.2f * ease(q)) * p, -0.9f * p * ease(q), 0.1f, 0.05f + 0.5f * q, 1 - q * q, 10, 2001); }
        float hit = t - len / 11, e = hit / (dur - len / 11); if (hit > 0 && e < 1) {
            along(1, 0.15f, 0); for (int k = 0; k < 2; k++) { float v = clamp((hit - 5 * k) / 8), o = ease(v); if (v > 0 && v < 1) crown(m, t, len, 0, 0, 0.3f * p, (0.9f + 2.6f * o) * p, 1.8f * p * o, 0.15f, 0.02f + 0.55f * v, 1 - v * v, 12, 2003 + k * 5); }
            for (int i = 0; i < 6 && hit < 12; i++) { float a = TAU * (i + rnd(i + beat, 2011)) / 6, R = (1.6f + 2.2f * rnd(i + beat, 2012)) * p; bolt(m, len, 0, 0, len + 0.4f, sin(a) * R, cos(a) * R, 0.5f * p, 0.12f * p, 1 - hit / 12, i * 17 + beat + 5); }
            m.light(len, 0, 0, 2.6f * p * (1 - clamp(hit / 9)), GOLD, 1 - clamp(hit / 9)); stones(m, len, 0, hit / 14, 3.6f * p, 2.6f * p, 0.05f * p, m.some(8, 4), 2015); dust(m, len, 0, hit / 12, 4 * p, m.some(12, 6), 2017); for (int k = 0; k < 2; k++) m.sign(k == 0 ? SMOKE : CRACK, k == 1, len, G + 0.02f + 0.02f * k, 0, 0, 1, 0, 2.2f * p * ease(e * 6), k, alpha(k == 0 ? SOOT : blend(GOLD, RED, e * 1.5f), 1 - smooth((e - 0.6f) * 2.5f)));
            for (int i = 0, n = m.some(12, 6); i < n; i++) { float v = clamp((hit - 2 - 3 * rnd(i, 2021)) / 14), a = i * 2.4f; if (v > 0 && v < 1) m.sprite(SMOKE, false, len + cos(a) * 1.5f * p * ease(v), G + 0.6f + 2.6f * v * p * rnd(i, 2022), sin(a) * 1.5f * p * ease(v), (0.5f + 0.7f * v) * p, i + v, alpha(i % 3 == 0 ? heat(0.3f + 1.6f * v) : blend(SOOT, SMUT, v), 0.85f * smooth(v * 6) * (1 - v))); }
        }
        for (int i = 0; i < 6; i++) { float l = len * (i + 0.5f) / 6; if (l < X) m.sign(SOFT, true, l, G + 0.04f, 0, 0, 1, 0, 2.3f * p, 0, alpha(i % 2 == 0 ? RED : 0xFF1F5CD8, 0.5f * go * (1 - stop))); }
    }

    // ------------------------------------------------------------------ Theresia: small, hot, in order
    /** A straight beam of standing fire from one point to the other, {@code w} half as thick: dark red skin, gold, white heart; the edge burns, the line stays straight. */
    private static void beam(MagicMesh m, float t, float x0, float y0, float z0, float x1, float y1, float z1, float w, float cold, float on, int salt) {
        if (on < 0.03f) return; along(x1 - x0 + 0.01f, y1 - y0, z1 - z0);
        for (int o = 0; o < 3; o++) {
            for (int j = 0; j <= 9; j++) for (int i = 0; i <= 8; i++) { int c = i % 8; float f = j / 9f, a = TAU * (i + 0.5f) / 8, R = w * (o == 0 ? 1.30f : o == 1 ? 0.95f : 0.58f) * (c % 2 == 0 ? 1 : 1.08f) * (0.90f + (o == 0 ? 0.35f : 0.14f) * (rnd(c + j * 9, salt + o) - 0.4f + 0.3f * sin(t * 0.45f + c * 2 + j))) * (j == 0 || j == 9 ? 0.82f : 1), k = f + (j == 9 ? 0.02f * (rnd(c, salt + 5) - 0.2f) * (o == 0 ? 2 : 1) : 0); at(mix(x0, x1, k), mix(y0, y1, k), mix(z0, z1, k), 0, R, a);
                m.node(wx, Math.max(G + 0.03f, wy), wz, i * 0.30f + o * 0.3f, f * 2.2f - t * 0.07f, alpha(heat(cold + (o == 0 ? 0.66f : o == 1 ? 0.26f : 0) + 0.08f * (rnd(c + j, salt + 6) - 0.5f)), on)); }
            m.net(FLAME, false, 9);
        }
    }

    /** Shining Flame Cross: no throw, no shout. Four straight arms burn themselves into the ground, and out of their middle rises one tall cross of white-gold fire, facing him, and stands. Then the arms draw in and it goes down where it came from. */
    private static void cross(MagicMesh m, float t, float dur, float r) {
        float k = r / 3.2f, out = smooth((t - dur + 11) / 9), rise = ease((t - 0.8f) / 4.5f) * (1 - out * out), arms = ease((t - 3.2f) / 3) * (1 - smooth((t - dur + 12) / 5)), H = 10.5f * k * rise, bar = 7.3f * k, w = 0.56f * k, there = 1 - smooth((out - 0.75f) * 4), X = 0.55f * k;
        for (int arm = 0; arm < 4; arm++) { float c = cos(arm * 1.5708f), s = sin(arm * 1.5708f), g = r * ease(t / 3.5f) * (1 - 0.95f * out);
            for (int o = 0; o < 3; o++) mark(m, 0, 0, c * g * (o == 0 ? 1.10f : 1), s * g * (o == 0 ? 1.10f : 1), (o == 0 ? 0.62f : o == 1 ? 0.24f : 0.09f) * k, 0, alpha(o == 0 ? SOOT : o == 1 ? RED : WHITE, there), arm * 3 + o);
            for (int o = 0; o < 2; o++) { for (int i = 0; i <= 12; i++) for (int j = 0; j <= 2; j++) { float f = i / 12f, h = (1.25f - 0.75f * f) * (o == 0 ? 1 : 0.6f) * (0.35f + 0.9f * rnd(i, 2105 + arm)) * (1 + 0.12f * sin(t * 0.25f + i * 2)) * k * smooth(t / 3) * smooth((1 - f) * 8 + 0.2f), v = 0.05f * sin(i * 2.6f) * k; m.node(c * g * f - s * v, G + 0.04f + h * j / 2f, s * g * f + c * v, f * 3.2f + o * 0.4f, j * 0.4f - t * 0.05f, alpha(heat((o == 0 ? 0.36f : 0.05f) + 0.20f * j + 0.4f * out), (j == 2 ? 0.2f : 1) * there)); } m.net(FLAME, false, 3); } }
        if (H > 0.2f) { beam(m, t, X, G - 0.1f, 0, X, H, 0, w, 0.45f * out, there, 2031); if (arms > 0.03f && H > bar) beam(m, t, X, bar, -3.1f * k * arms, X, bar, 3.1f * k * arms, w * 0.94f, 0.45f * out, there, 2041); }
        float q = (t - 0.8f) / 8; if (q > 0 && q < 1) { along(0.02f, 1, 0); crown(m, t, 0, G + 0.06f, 0, 0.4f * k, (1.2f + 3.4f * ease(q)) * k, 1.8f * k, 0, 0.06f + 0.55f * q, 1 - q * q, 14, 2051); dust(m, 0, 0, q, 3.6f * k, m.some(12, 6), 2061); }
        m.halo(X, bar * rise, 0, 1.0f * k, 3.4f * k, alpha(AMBER, 0.35f * rise)); m.sign(SOFT, true, 0, G + 0.05f, 0, 0, 1, 0, 1.6f * r, 0, alpha(AMBER, 0.5f * smooth(t / 4) * (1 - out)));
        if (out > 0) for (int i = 0; i < 5; i++) { float s = clamp((t - dur + 9 - i * 0.6f) / 8); if (s <= 0 || s >= 1) continue; for (int j = 0; j <= 5; j++) { float f = j / 5f; m.point(X + 0.2f * f * sin(f * 5 + i + t * 0.12f), G + 0.4f + (1 + 3 * s) * f + 0.8f * s, (i - 2) * 0.7f * k * (i % 2 == 0 ? 1 : 0.6f), (0.06f + 0.14f * f) * k, alpha(SMUT, 0.8f * (1 - s) * smooth(f * 3) * (1 - f * f))); } m.ribbon(SMOKE, false, 1, 0); }
    }

    // ------------------------------------------------------------------ what every fire mage knows: plain orange fire, small, no shape but fire
    /** A lump of rolling fire: dark burning skin, orange body, a small pale heart that boils from side to side. */
    private static void lump(MagicMesh m, float t, float x, float y, float z, float r, float cold, float on, int rows, int sides, int salt) {
        if (on < 0.03f || r < 0.02f) return;
        for (int o = 0; o < 3; o++) {
            float off = o == 0 ? 0 : 0.16f * r * o, X = x + off * sin(t * 0.31f + salt), Y = y + off * sin(t * 0.23f + 2 + salt), Z = z + off * cos(t * 0.27f + salt);
            for (int j = 0; j <= rows; j++) for (int i = 0; i <= sides; i++) {
                int c = i % sides, k = j == 0 ? 90 : j == rows ? 91 : c + j * sides; float v = 3.1416f * (j + 0.02f) / (rows + 0.04f), a = TAU * i / sides + 0.5f * sin(t * 0.16f + j) + salt, R = r * (o == 0 ? 1.12f : o == 1 ? 0.86f : 0.50f) * (o == 2 ? 0.62f + 0.75f * rnd(k, salt + o) : 0.90f + 0.18f * rnd(k, salt + o) + 0.07f * sin(t * 0.8f + k * 1.9f));
                m.node(X + R * sin(v) * cos(a), Math.max(G + 0.03f, Y + R * cos(v)), Z + R * sin(v) * sin(a), i * (r > 1.4f ? 4f : 2f) / sides + o * 0.3f + 0.03f * t, j * (r > 1.4f ? 2.4f : 1.2f) / rows - t * 0.06f, alpha(heat(cold + (o == 0 ? 0.62f : o == 1 ? 0.32f : 0.05f) + 0.24f * (rnd(k, salt + 5 + o) - 0.5f)), on * (o == 0 ? 0.75f : 1) * clear(X - 0.3f, Y, Z)));
            }
            m.net(FLAME, false, sides + 1);
        }
    }

    /** Soot that hangs along the way something flew and sinks apart. {@code k} how far it has come. */
    private static void smut(MagicMesh m, float t, float from, float k, float y, float dz, float speed, float w, int n, int salt) {
        for (int i = 0; i < n; i++) { float x = from + (i + rnd(i, salt)) * 1.7f, age = (k - x) / speed / 11; if (age < 0.05f || age >= 1) continue; m.sprite(SMOKE, false, x, y + 0.7f * age * age + 0.12f * rnd(i, salt + 1), dz * x + 0.2f * (rnd(i, salt + 2) - 0.5f), w * (0.5f + age), i * 1.9f + age, alpha(age < 0.22f ? heat(0.45f + 2 * age) : blend(SOOT, SMUT, age), 0.60f * (1 - age) * smooth((x - 1.5f) / 1.5f))); }
    }

    /** The plain fireball: off the open palm, straight at the mark, a ragged tail behind it. It does not explode like a bomb: it bursts like a wet clod, the fire splashes on past the mark, and where the gobs land a few small flames stand and go out. */
    private static void fireball(MagicMesh m, float t, float dur, float len, float p) {
        float at = Math.max(1, (len - 0.9f) / 1.6f), hit = t - at, x = 0.9f + 1.6f * t, in = smooth(t / 4);
        smut(m, t, 1.6f, Math.min(x, len), -0.04f, 0, 1.6f, 0.26f * p, m.some(9, 4), 2201);
        if (hit < 0) {
            float y = -0.26f * (1 - in), z = 0.24f * (1 - in), s = (0.17f + 0.15f * in) * p; along(1, 0, 0); drag(m, t, x, y, z, s * 0.9f, (0.6f + 2.2f * in) * p, 0.5f, 1, 7, 2203);
            for (int i = 0; i < 6; i++) { float b = i * 2.4f + 0.35f * sin(t * 0.7f + i), L = (0.26f + 0.24f * rnd(i, 2204)) * (0.5f + in) * p, c = cos(b), d = sin(b); tongue(m, t * 1.6f, x + 0.1f * s, y + d * s * 0.6f, z + c * s * 0.6f, -L * 0.9f, d * L * 0.6f + 0.1f * L, c * L * 0.6f, s * 0.55f, 0.16f, 0.1f, 1, 2206 + i); }
            lump(m, t, x, y, z, s, 0, 1, 5, 8, 2205); m.light(x, y, z, 1.0f * p, RED, 0.30f * in);
            for (int i = 0, n = m.some(6, 3); i < n; i++) { float q = frac(t * 0.17f + rnd(i, 2207)), b = i * 2.4f; m.streak(SPARK, true, x - 0.4f - 2.6f * q, y + (0.12f + 0.3f * q) * sin(b) - 0.5f * q * q, z + (0.12f + 0.3f * q) * cos(b), 0.35f, 0, 0, 0.05f, alpha(RED, 0), alpha(GOLD, (1 - q) * clear(x - 2.6f * q - 1, 0, 0))); }
            return;
        }
        float e = hit / 14, o = ease(e * 2.2f); if (e >= 1) return; p *= 1.3f;
        if (e < 0.6f) { float q = e / 0.6f; along(1, 0.25f, 0); crown(m, t, len - 0.2f, 0, 0, 0.12f * p, (0.45f + 1.15f * o) * p, 1.3f * p * o, 0.10f, 0.02f + 0.62f * q, 1 - q * q, 9, 2211); if (q < 0.5f) lump(m, t, len, 0, 0, (0.4f + 0.5f * o) * p, 0.02f + 0.9f * q, 1 - q * 2 * q, 4, 7, 2213); m.light(len, 0, 0, 2.2f * p * (1 - q), GOLD, 0.7f * (1 - q) * (1 - q)); }
        for (int i = 0; i < 6; i++) {                                             // the gobs, and what burns where they land
            float a = (i - 2.5f) * 0.52f + 0.3f * (rnd(i, 2221) - 0.5f), v = (1.1f + 1.7f * rnd(i, 2222)) * p, fall = 4.5f + 2.0f * rnd(i, 2223), q = hit / fall, c = cos(a) * v, d = sin(a) * v, h = 0.6f + 0.5f * rnd(i, 2224); int salt = 2230 + i;
            if (q < 1) { float X = len + c * q, Y = 4 * h * q * (1 - q) + (G + 0.1f) * q * q, Z = d * q; tongue(m, t, X, Y, Z, -c * 0.6f, (0.5f - 0.2f * q) * p, -d * 0.6f, 0.26f * p, 0.08f + 0.2f * q, 0.6f, 1, salt); }
            else { float b = (hit - fall) / (14 - fall), h2 = (0.7f + 0.6f * rnd(i, 2225)) * p * smooth(b * 6) * (1 - b * b); m.sign(SMOKE, false, len + c, G + 0.02f, d, 0, 1, 0, 0.45f * p, i * 1.3f, alpha(SOOT, 0.8f * (1 - b * b))); if (i % 2 == 0) blaze(m, t, len + c, d, 0.32f * p, h2, 1, salt); else tongue(m, t, len + c, G + 0.03f, d, 0.1f, h2 * 1.2f, 0.05f, 0.15f * p, 0.12f + 0.5f * b, 0, 1 - b * b, salt); }
        }
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float a = i * 2.4f; m.sprite(SMOKE, false, len + (0.3f + 0.4f * rnd(i, 2241)) * o, 0.1f + (0.4f + 1.5f * e) * rnd(i, 2242), sin(a) * 0.6f * o * p, (0.3f + 0.6f * e) * p, i + e, alpha(blend(SOOT, SMUT, e), 0.7f * smooth(e * 5) * (1 - e))); }
        embers(m, t, len, G + 0.4f, 0, 2 * p, 2.2f * p, 2 * p, m.some(9, 4), 1 - e, 2243);
    }

    /** Combo Eruption: four balls out of both hands in turn, thrown wide; each one drinks itself fat at the mark, its skin goes black and splits, and then it erupts straight up and out, one after the other. */
    private static void combo(MagicMesh m, float t, float dur, float len, float p) {
        for (int k = 0; k < 4; k++) {
            float s = t - 3 * k, a = (k == 0 ? -1.5f : k == 1 ? -0.5f : k == 2 ? 0.5f : 1.5f) * 0.1f, dx = cos(a), dz = sin(a), side = k % 2 == 0 ? 1 : -1, x = 0.8f + 1.4f * s, hit = s - Math.max(1, (len - 0.8f) / 1.4f), in = smooth(s / 5); int salt = 2300 + 20 * k; if (s < 0) continue;
            if (hit < 0) { float y = -0.28f * (1 - in), z = dz * x + side * 0.55f * (1 - in), r = (0.16f + 0.10f * in) * p; along(dx, 0, dz); drag(m, t, dx * x, y, z, r, (0.4f + 1.5f * in) * p, 0.5f, 1, 5, salt); for (int i = 0; i < 2; i++) { float b = i * 2.6f + k + 0.4f * sin(t + i); tongue(m, t * 1.6f, dx * x, y + sin(b) * r * 0.6f, z + cos(b) * r * 0.6f, -0.35f * p, sin(b) * 0.22f * p, cos(b) * 0.22f * p, r * 0.6f, 0.2f, 0.1f, 1, salt + 14 + i); } lump(m, t, dx * x, y, z, r, 0.05f, 1, 4, 8, salt + 1); continue; }
            float X = dx * len, Z = dz * len, b = hit - 1.6f, e = b / 9;
            if (b < 0) { float g = ease(hit / 1.6f); lump(m, t * 2, X - 0.3f, 0, Z, (0.26f + 0.55f * g) * p, 0.34f * g, 1, 5, 9, salt + 2); m.light(X, 0, Z, 1.6f * p, RED, 0.5f * g); continue; }
            if (e >= 1) continue; float o = ease(e * 2);
            if (e < 0.75f) { float q = e / 0.75f; along(-0.8f, 0.6f, 0); crown(m, t, X, -0.1f, Z, 0.2f * p, (0.7f + 1.35f * o) * p, 0.8f * o * p, 0.25f, 0.02f + 0.6f * q, 1 - q * q, 9, salt + 3); if (q < 0.4f) m.light(X, 0, Z, 2.4f * p, GOLD, 0.7f * (1 - q * 2.5f)); }
            for (int i = 0; i < 5; i++) { float c = i * 2.4f + k, w = (1.0f + 0.8f * rnd(i, salt + 4)) * p; tongue(m, t, X + cos(c) * (0.3f + 0.8f * o), -0.3f + 0.9f * o * rnd(i, salt + 5), Z + sin(c) * (0.3f + 0.8f * o), cos(c) * w * 0.7f, w * (0.9f - 0.8f * e), sin(c) * w * 0.7f, 0.38f * p, 0.08f + 0.6f * e, 0.5f + e, 1 - e * e, salt + 6 + i); }
            for (int i = 0, n = m.some(5, 3); i < n; i++) m.sprite(SMOKE, false, X + 0.7f * (rnd(i, salt + 9) - 0.5f), 0.2f + (0.8f + 1.4f * e) * rnd(i, salt + 10), Z + 1.2f * (rnd(i, salt + 11) - 0.5f) * o, (0.35f + 0.6f * e) * p, i + e, alpha(blend(SOOT, SMUT, e), 0.8f * smooth(e * 6) * (1 - e)));
            m.sign(SMOKE, false, X, G + 0.02f, Z, 0, 1, 0, 1.0f * p * o, k, alpha(SOOT, 0.9f * (1 - e * e)));
        }
        embers(m, t, len, G + 0.4f, 0, 3, 3 * p, 4 * p, m.some(12, 5), smooth((t - len / 1.4f - 2) / 2) * (1 - smooth((t - dur + 6) / 6)), 2391);
    }

    /** Calderos: five rough rings burn themselves into the ground as a cross and draw together like a breath. A heartbeat later each spits up a pillar, the middle one first and tallest; they lean, go black at the top and drop back into their holes. */
    private static void calderos(MagicMesh m, float t, float dur, float r) {
        float out = smooth((t - dur + 8) / 7);
        for (int k = 0; k < 5; k++) {
            float d = r * 1.67f, x = k == 1 ? d : k == 2 ? -d : 0, z = k == 3 ? d : k == 4 ? -d : 0, wait = k == 0 ? 0 : 0.5f + 0.8f * rnd(k, 2401), in = ease((t - 0.6f * k) / 4), b = t - 0.6f - wait, rise = ease(b / 2.4f), fall = smooth((b - 11 - 2 * rnd(k, 2402)) / 8), R = 0.87f * r * in * (1 - 0.35f * smooth((t - 6) / 4) + 0.35f * rise), H = (k == 0 ? 9.5f : 5.6f + 2.2f * rnd(k, 2403)) * r / 1.5f; int salt = 2410 + k * 9;
            for (int o = 0; o < 3; o++) { for (int i = 0; i <= 14; i++) { int c = i % 14; float a = TAU * i / 14 + k, w = R * (o == 0 ? 0.34f : o == 1 ? 0.17f : 0.06f) * (0.35f + 1.3f * rnd(c, salt + o)), Q = R * (0.86f + 0.26f * rnd(c, salt + 3)); for (int j = -1; j <= 1; j += 2) m.node(x + cos(a) * (Q + j * w), G + 0.03f + 0.015f * o, z + sin(a) * (Q + j * w), i * 0.4f + o, j * 0.2f + 0.3f - t * 0.03f, alpha(o == 0 ? SOOT : o == 1 ? RED : AMBER, (1 - out) * (o == 0 ? 1 : (1 - 0.7f * fall) * (1 - 0.6f * rise)))); } m.net(FLAME, false, 2); }
            if (b < 0) { for (int i = 0; i < 3; i++) { float a = i * 2.2f + k * 1.3f; tongue(m, t, x + cos(a) * R, G + 0.03f, z + sin(a) * R, -cos(a) * 0.25f, (0.35f + 0.5f * rnd(i, salt)) * in, -sin(a) * 0.25f, 0.13f, 0.15f, 0, in, salt + i); } continue; }
            m.sign(SMOKE, false, x, G + 0.02f, z, 0, 1, 0, R * 1.1f, k, alpha(SOOT, 1 - out)); pillar(m, t, x, z, 0.62f * r, H * rise * (1 - fall), 0.5f * sin(k * 2.1f), 0.5f * cos(k * 1.7f), 0.15f, 0.04f + 0.45f * fall, 1 - fall * fall, 9, 3, salt);
            if (b < 6) { along(0.02f, 1, 0); crown(m, t, x, G + 0.05f, z, 0.3f * r, (0.45f + 0.5f * ease(b / 4)) * r, 0.9f * r * (1 - b / 6), 0, 0.10f + 0.5f * b / 6, 1 - b * b / 36, 8, salt + 5); }
            for (int i = 0; i < 2; i++) { float q = clamp((b - 3 - 3 * i) / 11); if (q > 0 && q < 1) m.sprite(SMOKE, false, x + 0.4f * sin(i * 3 + k), G + H * (0.8f + 0.5f * q), z + 0.4f * cos(i * 2 + k), (0.5f + 0.8f * q) * r * 0.7f, i + q, alpha(blend(SOOT, SMUT, q), 0.75f * smooth(q * 5) * (1 - q))); }
        }
        stones(m, 0, 0, (t - 1) / 13, 2.6f * r, 1.6f * r, 0.03f * r, m.some(9, 4), 2470); embers(m, t, 0, G, 0, 5 * r, 3 * r, 5 * r, m.some(16, 7), smooth(t / 3) * (1 - out), 2480);
    }

    /** Phoenix Flare: the bird is the mod's own. This is the fire it drags off its wings and tail, the burning feathers it loses, and its end: it dives into the mark and two great swathes of fire beat upward once, left and right, and fall apart. */
    private static void phoenix(MagicMesh m, float t, float dur, float len, float p) {
        p /= 0.87f; float at = Math.max(2, (len - 1.5f) / 1.1f); if (t > at + 0.8f) return;
        float x = 1.5f + 1.1f * t, grown = mix(0.25f, 1, smooth(t / 5)), y = 0.35f + 0.25f * sin(t * 0.35f) + 0.7f * smooth(t / 6);
        smut(m, t, 2, x - 1, 0, 0, 1.1f, 0.6f * p, m.some(9, 5), 2501);
        bird(m, t, x, y, 0, 0.165f * p * grown, 0, 0.55f + 0.75f * sin(t * 0.62f - 0.6f), -0.30f + 0.65f * sin(t * 0.62f - 1.5f), 1);
        for (int i = 0; i < 9; i++) { float born = 2 + i * 1.9f, q = (t - born) / 13; if (q <= 0 || q >= 1) continue; int d = i % 2 * 2 - 1; float X = 1.5f + 1.1f * born - 1, sway = 0.4f * sin(t * 0.4f + i * 2); flame(m, t * 0.4f, X - 0.6f * q, y - 1.5f * q * q - 0.2f * q, d * (1.2f + 1.6f * rnd(i, 2521)) * p + 0.3f * sway, 0.45f * cos(t * 0.35f + i), 0.25f + 0.12f * sway, 0.40f * sin(t * 0.35f + i), 0.17f * p, 0.05f + 0.5f * q, 1 - q * q, 2520 + i); }      // feathers
        embers(m, t, x - 2.5f * p, y - 1.4f, 0, 4 * p, 2.2f, 7 * p, m.some(18, 8), smooth(t / 4), 2531);
        m.sign(SOFT, true, x, G + 0.05f, 0, 0, 1, 0, 3.4f * p, 0, alpha(AMBER, 0.55f * smooth(t / 3)));
    }
    /** The bird of fire at x, y, z, beak +x lifted by {@code tip}: a small sharp body, and feathers that are flames. {@code a}, {@code b} how far the arm and the hand of its wings are lifted. */
    private static void bird(MagicMesh m, float t, float x, float y, float z, float s, float tip, float a, float b, float on) {
        if (on < 0.03f) return; float c = cos(tip), e = sin(tip);
        PaintFigure.rest(); PaintFigure.bend(1, -0.12f, 0, 0); PaintFigure.bend(2, 0.15f - 0.5f * tip, 0, 0); PaintFigure.bend(3, 0, 0, a); PaintFigure.bend(4, 0, 0, b); PaintFigure.bend(5, 0, 0, -a); PaintFigure.bend(6, 0, 0, -b);
        BIRD.draw(m, x, y, z, s, 1.5708f, -tip, -99, 99, 0.1f, alpha(0xFFFFFFFF, on)); m.halo(x, y, z, 5 * s, 24 * s, alpha(AMBER, 0.40f * on));
        for (int d = -1; d <= 1; d += 2) for (int i = 0, n = m.some(26, 13); i < n; i++) {          // the long feathers: from the arm backwards, from the hand outwards; two rows
            float f = (i + 0.5f) / n, u = 2.5f + 21.5f * f, in = Math.min(u, 13.4f), over = u - in, Z = in * cos(a) + over * cos(a + b), Y = 2 + in * sin(a) + over * sin(a + b), L = (9 + 9 * sin(0.5f + 2.3f * f)) * (i % 2 == 0 ? 1 : 0.7f), lag = 0.10f * sin(t * 0.62f - 2.6f - f), fan = 0.75f * f * f, X = i % 2 == 0 ? -4 : 0;
            float dx = -L * cos(fan), dy = L * (0.15f + lag + 0.5f * sin(a + b) * f), dz = L * sin(fan) * cos(a + b);
            flame(m, t, x + s * (X * c - Y * e), y + s * (Y * c + X * e), z + d * s * Z, s * (dx * c - dy * e), s * (dy * c + dx * e), d * s * dz, 3.1f * s, 0.06f + 0.10f * f + (i % 2 == 0 ? 0.12f : 0), on, i + 2560 + 40 * d);
        }
        for (int k = 0; k < 3; k++) for (int i = 0; i < 5; i++) { float f = i / 5f, w = (k - 1) * (1.5f + 9 * f), X = -7 - 24 * f, Y = -1.5f * f + (2 + 3 * f) * sin(t * 0.5f - 3 * f + k); flame(m, t, x + s * (X * c - Y * e), y + s * (Y * c + X * e), z + s * (w + 1.5f * sin(t * 0.4f - 4 * f + k * 2)), s * (-9 * c), s * (-9 * e + sin(t * 0.5f - 3 * f + k)), s * (k - 1) * 2, (2.6f - 1.0f * f) * s, 0.06f + 0.34f * f, on, 2620 + i + 7 * k); }      // three trains
        for (int i = 0; i < 6; i++) flame(m, t, x + s * ((3 - 3 * i) * c - 2.6f * e), y + s * (2.6f * c + (3 - 3 * i) * e), z + s * (i % 2 * 2 - 1) * 1.8f, -7 * s, 3.2f * s, s * (i % 2 * 2 - 1) * 1.5f, 2.2f * s, 0.05f + 0.05f * i, on, 2650 + i);      // its back burns
    }
    /** Where it comes down: it rears up out of the blow with open wings, twice as big, and goes up in flame. */
    private static void landing(MagicMesh m, float t, float dur, float p) {
        p /= 0.87f; float e = t / dur, up = ease(t / 5), out = smooth((e - 0.40f) / 0.5f); if (e >= 1) return;
        scar(m, t, 0, 0, 2.2f * p, e, 2541); dust(m, 0, 0, t / 11, 4.4f * p, m.some(12, 5), 2543);
        bird(m, t, 0.2f, G + (1.0f + 1.5f * up + 1.6f * out) * p, 0, 0.21f * p * mix(0.6f, 1, up), 1.05f * up, mix(-0.5f, 0.55f, up) + 0.12f * sin(t * 0.5f), 0.45f * up, 1 - out);
        if (t < 9) { float q = t / 9; along(0.02f, 1, 0); crown(m, t, 0, G + 0.05f, 0, 0.4f * p, (1.2f + 3.0f * ease(q)) * p, 0.9f * p * (1 - q), 0, 0.05f + 0.45f * q, 1 - q * q, 12, 2571); m.light(0, G + 1, 0, 3 * p * (1 - q), GOLD, 0.7f * (1 - q) * (1 - q)); }
        ringfire(m, t, 0, 0, 2.2f * p, 1.1f * p * smooth(t / 4) * (1 - out), 1, 2575);
        embers(m, t, 0, G + 0.3f, 0, 6 * p, 5 * p, 7 * p, m.some(20, 9), smooth(t / 2) * (1 - out), 2573);
    }

    /** Cinder Jab: the fist comes forward and spits what was glowing in it: a short dirty gush of fire, hot grit and cinders that fly a few blocks, bounce and lie glowing. */
    private static void jab(MagicMesh m, float t, float dur, float len, float p) {
        p /= 0.67f; float e = t / dur, o = ease(t / 3), q = clamp(t / 7), x0 = hx + 0.25f, y0 = hy, z0 = hz; if (e >= 1) return;
        if (q < 1) { along(1, 0, 0); at(0, 0, 0, 1, 0, 0); along(len - x0, -y0 - 0.1f, -z0); crown(m, t, x0 + 0.7f * o * q, mix(y0, 0, q), mix(z0, 0, q), 0.08f * p, (0.35f + 0.55f * o) * p, len * 0.62f * o, 0.10f, 0.04f + 0.7f * q, 1 - q * q, 8, 2601);
            for (int i = 0; i < 5; i++) { float a = i * 1.26f + 0.5f, l = len * (0.45f + 0.35f * rnd(i, 2603)) * o, b = 0.13f * l; at(0, 0, 0, l, b, a); float vx = wx, vy = wy, vz = wz; at(x0, y0, z0, 0.3f + len * 0.5f * q * q, 0.1f + 0.3f * q, a); tongue(m, t, wx, wy, wz, vx, vy + 0.2f * q, vz, 0.26f * p, 0.06f + 0.62f * q, 0.3f + 0.7f * q, 1 - q * q, 2605 + i); }
            m.light(x0 + 0.8f * o, y0 * (1 - o), z0 * (1 - 0.5f * o), 1.1f * p * (1 - q), RED, 0.5f * o * (1 - q)); speed(m, t, x0, y0, z0, len, 0.7f, 1.2f, 1 - q, 8, 2611); }
        for (int i = 0, n = m.some(15, 7); i < n; i++) {                          // cinders: heavy, they drop, hop once and lie there going cold
            float a = i * 2.4f, sp = 0.30f * (float) Math.sqrt((i + 0.5f) / n), v = len * (0.55f + 0.6f * rnd(i, 2613)), land = 3.6f + 2.6f * rnd(i, 2614), f = Math.min(1, t / (land * 1.7f)), g = t / land, X = x0 + (v - x0) * ease(f), Z = z0 * (1 - f) + sin(a) * sp * X, y = g < 1 ? mix(y0 + cos(a) * sp * X * 0.6f, G + 0.05f, g * g) : G + 0.05f + 0.5f * Math.max(0, sin(3.1416f * Math.min(1, (g - 1) / 0.6f))) * rnd(i, 2615), sz = (0.007f + 0.009f * rnd(i, 2616)) * p * (1 - smooth((e - 0.75f) * 4));
            PaintFigure.bend(i % 3, t * 1.3f + i, i, t); ROCK.part(m, i % 3, X, y, Z, sz); if (e < 0.9f) m.sprite(SOFT, true, X, y, Z, 0.13f * p, i, alpha(blend(AMBER, RED, e * 1.6f), (1 - 0.7f * e) * clear(X, y, Z))); if (g < 1 && i % 2 == 0) m.streak(SPARK, true, X, y, Z, 0.45f * (1 - f), 0.05f, 0, 0.05f * p, alpha(RED, 0), alpha(AMBER, (1 - g) * clear(X - 0.6f, y, Z)));
        }
        for (int i = 0, n = m.some(8, 4); i < n; i++) { float d = (0.35f + 0.65f * rnd(i, 2621)) * len * o, b = clamp(e * 1.2f - 0.1f * rnd(i, 2622)); m.sprite(SMOKE, false, x0 + d, y0 * (1 - o) + 0.4f * b + 0.25f * (rnd(i, 2623) - 0.7f), (rnd(i, 2624) - 0.5f) * 0.35f * d, (0.25f + 0.5f * b) * p, i + b, alpha(blend(SOOT, SMUT, b), 0.65f * smooth(b * 6) * (1 - b) * clear(x0 + d - 0.6f, 0, 0))); }
    }

    /** Smoulder Veil: nothing blazes. Scarves of soot with a glowing seam wind loosely round him, torn and open; cinders hang among them, the hem licks, and now and then a seam flares. */
    private static void veil(MagicMesh m, float t, float dur, float p) {
        float on = smooth(t / 7) * (1 - smooth((t - dur + 10) / 10)); if (on <= 0) return; boolean own = mine;
        if (own) { NEAR = -9; for (int i = 0; i < 6; i++) {                       // his own eyes: scarves that crawl along the lower corners, a glimmer on the fists
            int d = i % 2 * 2 - 1; float c = t / 30 + i * 0.31f, q = frac(c), z0 = 0.42f + 0.40f * rnd(i + 9 * (int) c, 2706), there = on * smooth(q * 4) * smooth((1 - q) * 3), flare = 0.4f + 0.6f * Math.max(0, sin(t * 0.23f + i * 2.1f));
            for (int o = 0; o < 3; o++) { for (int j = 0; j <= 9; j++) { float f = j / 9f; m.point(1.5f + 0.08f * i, EY - 0.62f + 0.24f * q + 0.42f * f * f + 0.06f * sin(j * 1.3f + t * 0.12f + i) - (o == 0 ? 0 : 0.07f), d * (z0 + 1.1f * f - 0.15f * q), (o == 0 ? 0.24f : o == 1 ? 0.11f : 0.035f) * (0.55f + 0.8f * rnd(j + i * 3, 2705)) * sin(3.1416f * (0.06f + 0.90f * f)), alpha(o == 0 ? blend(SOOT, SMUT, 0.7f * f) : o == 1 ? blend(WINE, RED, flare) : blend(RED, GOLD, flare), there * (o == 0 ? 0.62f : 0.9f * flare))); } m.ribbon(o == 0 ? SMOKE : FLAME, false, o == 0 ? 1.4f : 1.8f, i * 0.3f - t * 0.02f); }
        }
            for (int i = 0; i < 6; i++) { float q = frac(t * 0.07f + i / 6f); int d = i % 2 * 2 - 1; tongue(m, t, 1.0f, EY - 0.66f, d * (0.66f + 0.03f * i), 0, 0.16f + 0.12f * q, d * 0.05f, 0.055f, 0.16f + 0.4f * q, 0.4f * q, on * smooth(q * 4) * (1 - q * q), 2741 + i); }
            embers(m, t, 2.6f, EY - 1.0f, 0, 1.5f, 1.6f, 3.6f, m.some(10, 5), on, 2751); }
        for (int i = 0; i < 6 && !own; i++) {
            float life = 26 + 8 * rnd(i, 2703), c = (t + life * i / 6f) / life; int turn = (int) c; float q = c - turn, a0 = i * 2.4f + turn * 1.7f + t * 0.05f, y0 = G + 0.25f + 1.25f * frac(i * 0.38f + turn * 0.29f), there = on * smooth(q * 4) * smooth((1 - q) * 3), flare = Math.max(0, sin(t * 0.23f + i * 2.1f));
            for (int o = 0; o < 3; o++) { for (int j = 0; j <= 9; j++) { float f = j / 9f, a = a0 + 2.7f * f, R = (0.52f + 0.20f * f + 0.10f * sin(j * 1.7f + t * 0.1f)) * p, y = y0 + 0.55f * f + 0.30f * q + 0.08f * sin(j * 1.3f + t * 0.12f) - (o == 0 ? 0 : 0.10f); m.point(cos(a) * R, y, sin(a) * R, (o == 0 ? 0.32f : o == 1 ? 0.13f : 0.045f) * p * (0.55f + 0.8f * rnd(j + i * 3, 2705)) * sin(3.1416f * (0.06f + 0.90f * f)), alpha(o == 0 ? blend(SOOT, SMUT, 0.7f * f) : o == 1 ? blend(WINE, RED, 0.4f + 0.6f * flare) : blend(RED, GOLD, flare), there * (o == 0 ? 0.80f : o == 1 ? 0.9f : 0.35f + 0.65f * flare))); } m.ribbon(o == 0 ? SMOKE : FLAME, false, o == 0 ? 1.4f : 1.8f, i * 0.3f - t * 0.02f); }
        }
        for (int i = 0, n = own ? 0 : m.some(13, 6); i < n; i++) { float a = i * 2.4f + t * (0.03f + 0.03f * rnd(i, 2711)), R = (0.62f + 0.35f * rnd(i, 2712)) * p, y = G + 0.3f + 1.6f * rnd(i, 2713) + 0.12f * sin(t * 0.11f + i * 2), g = 0.5f + 0.5f * sin(t * 0.3f + i * 1.9f); PaintFigure.bend(i % 3, i + t * 0.05f, i * 2 + t * 0.07f, 0); ROCK.part(m, i % 3, cos(a) * R, y, sin(a) * R, (0.006f + 0.007f * rnd(i, 2714)) * p * on); m.sprite(SOFT, true, cos(a) * R, y, sin(a) * R, (0.09f + 0.07f * g) * p, i, alpha(blend(WINE, 0xFFFF5010, g), on * (0.45f + 0.5f * g))); }
        for (int i = 0; i < 7 && !own; i++) { float q = frac(t * 0.05f + rnd(i, 2721)), a = i * 2.4f + 0.02f * t; tongue(m, t, cos(a) * 0.42f, G + 0.05f + 0.25f * q, sin(a) * 0.42f, cos(a) * 0.15f, 0.30f + 0.35f * rnd(i, 2722), sin(a) * 0.15f, 0.11f * p, 0.20f + 0.4f * q, 0.5f * q, on * smooth(q * 4) * (1 - q * q), 2723 + i); }
        if (!own) embers(m, t, 0, G, 0, 1.8f, 2.6f, 1.8f, m.some(9, 4), on, 2731); m.sign(SMOKE, false, 0, G + 0.02f, 0, 0, 1, 0, 0.9f * p * on, 1, alpha(SOOT, 0.6f * on)); m.sign(SOFT, true, 0, G + 0.04f, 0, 0, 1, 0, 1.3f * p, 0, alpha(RED, 0.4f * on));
    }

    /** Crimson Sun Descent, the gathering: the field gives up its fire. Strands of it rise from all round and run together high above him into a boiling lump that grows and grows, black skin splitting over the glow; loose fire rolls off it. */
    private static void gather(MagicMesh m, float t, float dur, float r) {
        float g = ease(t / (dur * 0.85f)), drop = clamp((t - dur + 5) / 5), in = smooth(t / 5), R = (0.5f + 2.9f * g) * r / 16, Y = mix(8.6f, 3.0f, drop * drop) * r / 16 + 1.2f; float pulse = 1 + 0.03f * sin(t * 0.7f);
        for (int i = 0; i < 9; i++) {                                             // strands, never at the same time or of the same length
            float q = frac(t * 0.045f + i * 0.382f), a = i * 2.4f + 0.3f * (int) (t * 0.045f + i * 0.382f), d = r * (0.35f + 0.55f * rnd(i, 2801)), there = in * smooth(q * 5) * smooth((1 - q) * 4) * (1 - drop), head = Math.min(1, q * 1.7f), tail = Math.max(0, q * 1.7f - 0.75f);
            for (int o = 0; o < 2; o++) { for (int j = 0; j <= 7; j++) { float f = mix(tail, head, j / 7f), c = 1 - f, A = a + 1.3f * f, D = d * c * c + R * 0.6f * f * (1 - f), free = !mine || cos(A) <= 0 ? 1 : smooth((Math.abs(sin(A)) / cos(A) - 0.12f) / 0.25f); m.point(cos(A) * D, G + 0.05f + (Y + 0.05f) * f * f * (1.6f - 0.6f * f), sin(A) * D, (o == 0 ? 0.42f : 0.16f) * (0.5f + 0.9f * rnd(i * 5 + j, 2803)) * sin(3.1416f * (0.08f + 0.84f * j / 7f)) * r / 16, alpha(heat(o == 0 ? 0.60f - 0.15f * f : 0.12f + 0.1f * c), there * free)); } m.ribbon(FLAME, false, 3.0f, -t * 0.12f + i * 0.3f); }
        }
        for (int i = 0; i < 18; i++) { if (i == 9) lump(m, t * 0.45f, 0, Y, 0, R * pulse, 0.12f - 0.08f * drop, in, 9, 16, 2821); float b = 0.35f * sin(t * 0.09f + i), a = i * 2.4f + t * 0.05f, v = -0.8f + 1.75f * (i % 9 * 2 + i / 9 + 0.5f) / 18, c = (float) Math.sqrt(1 - v * v), L = R * (0.5f + 0.7f * rnd(i, 2811)); tongue(m, t * 0.6f, cos(a) * c * R * 0.85f, Y + v * R * 0.85f, sin(a) * c * R * 0.85f, (cos(a) * c * 0.5f - sin(a) * 0.8f) * L, (0.55f + 0.5f * v + b + 1.6f * drop) * L, (sin(a) * c * 0.5f + cos(a) * 0.8f) * L, 0.24f * R, i < 9 ? 0.24f : 0.42f, 0.2f, in, 2813 + i); }
        m.halo(0, Y, 0, R * 1.2f, R * 2.6f, alpha(RED, 0.35f * in));
        for (int i = 0; i < 5; i++) { float q = frac(t * 0.055f + i * 0.41f), a = i * 2.4f + (int) (t * 0.055f + i * 0.41f); tongue(m, t, cos(a) * R * 0.8f, Y - R * 0.6f - 5 * q * q, sin(a) * R * 0.8f, 0.1f, (0.5f + 0.9f * q) * r / 16, 0.1f, 0.22f * r / 16, 0.08f + 0.4f * q, 0.4f, in * smooth(q * 6) * (1 - q * q) * g, 2831 + i); }      // drips
        m.sign(SMOKE, false, 0, G + 0.02f, 0, 0, 1, 0, r * 0.75f * g, 1, alpha(SMUT, 0.55f * g)); m.sign(SOFT, true, 0, G + 0.04f, 0, 0, 1, 0, r * 0.9f, 0, alpha(blend(RED, AMBER, 0.4f + 0.6f * drop), (0.45f + 0.5f * g) * in));
        for (int i = 0; i < 9; i++) { float c = t * 0.045f + i * 0.29f, q = frac(c), a = i * 2.4f + 1.1f * (int) c, d = r * (0.18f + 0.45f * rnd(i + 11 * (int) c, 2851)); tongue(m, t, cos(a) * d, G + 0.1f + 3.4f * q * q, sin(a) * d, -cos(a) * 0.4f, 0.8f + 0.7f * rnd(i, 2852), -sin(a) * 0.4f, 0.17f, 0.10f + 0.3f * q, 0.2f + 0.8f * q, in * smooth(q * 5) * (1 - q * q) * (1 - drop), 2853 + i); }      // the grass gives up its heat for (int i = 0; i < 4; i++) m.sign(CRACK, true, cos(i * 2.4f) * r * 0.16f * i, G + 0.05f, sin(i * 2.4f) * r * 0.16f * i, 0, 1, 0, r * 0.22f * g, i * 1.3f, alpha(RED, 0.8f * g));
        embers(m, t, 0, G, 0, r * 1.3f, 8, r * 1.3f, m.some(26, 10), in, 2841);
    }

    /** The sun is down. It breaks on the ground and runs out over the whole field as a wall of fire; twice more the ground heaves, each time wider and dirtier, and fires stay standing until they have eaten what there was. */
    private static void sunfall(MagicMesh m, float t, float dur, float r) {
        float k = r / 16, out = smooth((t - dur + 14) / 13); if (mine) NEAR = 2.6f;      // his own eyes: the wall is born round him and is seen going away
        for (int i = 0; i < 2; i++) m.sign(SMOKE, false, 0, G + 0.02f + 0.01f * i, 0, 0, 1, 0, r * (1.15f - 0.3f * i) * ease(t / 10), i * 2, alpha(i == 0 ? SMUT : SOOT, 0.9f * (1 - out))); for (int i = 0; i < 7; i++) m.sign(CRACK, true, cos(i * 2.4f) * r * 0.13f * i, G + 0.06f, sin(i * 2.4f) * r * 0.13f * i, 0, 1, 0, r * 0.24f * ease((t - i) / 4), i * 1.3f, alpha(blend(GOLD, WINE, t / 40), 1 - smooth(t / 46)));
        if (t < 7) { float q = t / 7; lump(m, t, 0, G + 1.2f * k, 0, (2.6f + 2.2f * ease(q)) * k, 0.02f + 0.6f * q, 1 - q * q, 6, 11, 2901); m.light(0, 1, 0, 9 * k * (1 - q), GOLD, 0.8f * (1 - q) * (1 - q)); }
        for (int w = 0; w < 3; w++) {                                             // three waves, none like the other
            float e = (t - 10 * w) / (13 + 3 * w); if (e <= 0 || e >= 1) continue; float o = 1 - (1 - e) * (1 - e), R = r * (w == 0 ? 0.98f : w == 1 ? 1.0f : 1.08f) * o, h = (w == 0 ? 4.6f : w == 1 ? 2.8f : 1.8f) * k * smooth(e * 7) * (1 - e * e); along(0.02f, 1, 0);
            if (w > 0) { int n = w == 1 ? 11 : 13; for (int i = 0; i < n; i++) { float a = TAU * (i + 0.8f * rnd(i, 2911 + w)) / n, s = 0.55f + 0.55f * rnd(i, 2912 + w), X = cos(a) * R * s, Z = sin(a) * R * s; if (w == 1) blaze(m, t, X, Z, 1.2f * k, h * (0.7f + 0.9f * rnd(i, 2913)), 1, 2915 + i); else tongue(m, t, X, G + 0.05f, Z, cos(a) * 0.9f * k, h * (1.0f + 0.9f * rnd(i, 2914)), sin(a) * 0.9f * k, 0.42f * k, 0.22f + 0.25f * e, 0.2f + 0.5f * e, 1 - e * e, 2927 + i); } }
            else crown(m, t, 0, G + 0.05f, 0, Math.max(0.3f, R - (w == 0 ? 3.2f : 2.0f) * k), R + 0.8f * k, h, 0, 0.02f + 0.45f * e, 1 - e * e, 26, 2931 + w);
            dust(m, 0, 0, e, r * (0.8f + 0.1f * w), m.some(18, 8), 2941 + w); stones(m, 0, 0, e, r * 0.75f, (3.0f - 0.7f * w) * k, 0.04f * k, m.some(9, 4), 2951 + w * 7);
        }
        for (int i = 0; i < 8; i++) { float a = i * 2.4f, d = r * (0.28f + 0.62f * rnd(i, 2971)), at = d / r * 9 + 1, life = 30 + 16 * rnd(i, 2972), q = (t - at) / life; if (q <= 0 || q >= 1) continue; blaze(m, t, cos(a) * d, sin(a) * d, (0.7f + 0.6f * rnd(i, 2973)) * k, (1.3f + 1.6f * rnd(i, 2974)) * k * smooth(q * 8) * (1 - q * q), 1, 2975 + i); }
        for (int i = 0, n = m.some(14, 7); i < n; i++) { float a = i * 2.4f + 1, d = r * (0.25f + 0.65f * rnd(i, 2981)), q = clamp((t - 6 - 14 * rnd(i, 2982)) / 34); if (q > 0 && q < 1) m.sprite(SMOKE, false, cos(a) * d, G + 0.6f + 5 * q * k, sin(a) * d, (1.0f + 1.8f * q) * k, i + q, alpha(blend(SOOT, SMUT, q), 0.6f * smooth(q * 5) * (1 - q))); }
        embers(m, t, 0, G, 0, r * 1.5f, 6 * k, r * 1.5f, m.some(26, 10), smooth(t / 4) * (1 - out), 2991);
    }

    // ------------------------------------------------------------------ everybody's lions
    /** Puts the plain lion down and draws it. {@code gait} runs with the ground it covers, {@code jump} stretches it to the leap, {@code maw} opens it; the king burns only on mane and tail; the scruff is a short torn collar of real fire. */
    private static void stray(MagicMesh m, PaintFigure lion, float t, float x, float y, float z, float s, float yaw, float tip, float gait, float run, float jump, float maw, float nod, float gone, float p, int salt) {
        size = s; bx = x; by = y; bz = z; yawS = sin(yaw); yawC = cos(yaw); tip += 0.13f * run * sin(gait); tipS = sin(tip); tipC = cos(tip); hrx = nod - 0.10f * run * sin(gait); hry = 0; float on = 1 - gone;
        PaintFigure.rest(); PaintFigure.bend(1, 0.22f * run * sin(gait + 0.6f), 0, 0); PaintFigure.bend(2, hrx, 0, 0); PaintFigure.bend(3, 0.08f + 0.62f * maw, 0, 0);
        for (int k = 0; k < 2; k++) {
            float two = lion == KING ? 1.35f * k : 0.5f * k, a = sin(gait + two), b = sin(gait + 2.7f + two); int o = k * 2;
            PaintFigure.bend(4 + o, mix(-0.95f * a * run, -1.35f + 0.3f * k, jump), 0, 0); PaintFigure.bend(5 + o, mix(0.75f * run * clamp(-cos(gait + two)), 0.25f, jump), 0, 0);
            PaintFigure.bend(8 + o, mix(-0.95f * b * run, 1.1f - 0.25f * k, jump), 0, 0); PaintFigure.bend(9 + o, mix(0.8f * run * clamp(cos(gait + 2.7f + two)), 0.4f, jump), 0, 0);
        }
        PaintFigure.bend(12, 0.25f + 0.25f * sin(gait), 0.3f * sin(t * 0.5f + salt), 0); PaintFigure.bend(13, 0.4f, 0.3f * sin(t * 0.5f - 1 + salt), 0);
        lion.draw(m, bx, by, bz, size, yaw, tip, G - by, 99, 0.25f, alpha(blend(0xFFFFFFFF, 0xFFC04418, gone * 1.4f), gone > 0 ? 0.9f * on * on : 1));
        for (int o = 0; o < 2; o++) {                                            // the scruff: uneven, short, dark at the tips
            for (int j = 0; j <= 3; j++) for (int i = 0; i <= 11; i++) {
                int c = i % 11; float f = j / 3f, a = TAU * i / 11, l = (o == 0 ? 17 : 10) * (0.35f + 1.0f * rnd(c, salt + o)) * (0.85f + 0.2f * sin(t * 1.2f + c * 2.3f)), r = (lion == KING ? 8.5f : 5.6f) + (lion == KING ? 5 : o == 0 ? 11 : 7) * (float) Math.pow(f, 0.6f) * (0.45f + 0.8f * rnd(c, salt + 3 + o));
                head(sin(a) * r, 20.4f + cos(a) * r, (lion == KING ? 11 - 4.0f * o : 20 - 2.5f * o) - l * f); m.node(wx, Math.max(G + 0.03f, wy), wz, i * 0.2f + o * 0.31f, f * 0.7f - t * 0.13f, alpha(heat((o == 0 ? 0.62f : 0.30f) + 0.30f * f), on * (j == 0 ? 0.9f : 1 - 0.88f * f * f)));
            }
            m.net(FLAME, false, 12);
        }
        for (int i = lion == KING ? 4 : 0, n = lion == KING ? 7 : m.some(5, 3); i < n; i++) {             // what the running tears off back, heels and tail
            if (i < 4) on((i % 2 - 0.5f) * 5, 21.5f, 2 - 5 * i); else if (i == 4) on(0, 21, -33); else on(i == 5 ? 4 : -4, 4, i == 5 ? 7 : -13);
            float w = i == 4 ? 0.45f : 0.75f; tongue(m, t, wx, wy, wz, -yawS * (0.9f + 0.7f * run) * p * w * (0.7f + 0.6f * rnd(i, salt)), (0.55f + 0.4f * rnd(i, salt + 1)) * p * w, -yawC * (0.9f + 0.7f * run) * p * w, 0.24f * p, 0.30f, 0.2f, on, i + salt);
        }
        on(0, 14, 2); m.halo(wx, wy, wz, 1.6f * p, 4 * p, alpha(RED, 0.30f * on));
    }

    private static int shot() { return SITE.shot; }
    /** The four run side by side out of different places and meet at the foe: this one is swung round the end of its way. */
    private static void fan(MagicMesh m, float len, int k) {
        float a = (k % 4 - 1.5f) * 1.7f / Math.max(4, len), c = cos(a), s = sin(a); for (int i = 0, n = m.quads() * 12; i < n; i += 3) { float x = m.pos[i] - len, z = m.pos[i + 2]; m.pos[i] = len + x * c - z * s; m.pos[i + 2] = x * s + z * c; }
    }

    /** Excelitius Leonum, one of the four: a comrade's spirit gets up out of a heap of embers beside the caster, runs its foe down in two bounds and drags it to the ground. Then it lifts its head, and goes back up as sparks. */
    private static void comrade(MagicMesh m, float t, float dur, float len, float p) {
        float v = 1.8f, hit = Math.max(1.5f, (len - 1.1f) / v), x = Math.min(1.4f + v * t * (len - 2.5f) / Math.max(1, len - 1.1f), len - 1.1f), s = 0.070f * p, e = t - hit, look = smooth((e - 3) / 3.5f), up = smooth((t + 0.6f) / 1.8f), leap = smooth((t - hit + 3) / 1.4f) * (1 - smooth(e / 2)), go = clamp((e - 9) / 8);
        float y = G - 0.9f * p * (1 - up) + 0.75f * p * sin(3.1416f * clamp((t - hit + 3) / 4.2f)) + 0.30f * p * clamp(sin(t * 1.55f)) * (e < -3 ? 1 : 0);
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float f = (i + 0.2f) / n, q = (t - f * hit) / (5 + 6 * rnd(i, 2001)); if (q > 0 && q < 1) tongue(m, t, mix(0.8f, len - 1.5f, f), G + 0.02f, (i % 2 * 2 - 1) * (0.3f + 0.3f * rnd(i, 2002)) * p, -0.25f * p, (0.6f + 0.5f * rnd(i, 2003)) * p * ease(q * 5) * (1 - 0.6f * q), 0.1f * p, 0.30f * p, 0.10f + 0.4f * q, 0, 1 - q * q, i + 2004); }      // where its feet struck
        if (go < 1) stray(m, STRAY, t, x - 0.35f * p * look, y, 0.3f * p * look, s, 1.5708f + 2.5f * look, e > 0 ? 0.10f * (1 - go) : -0.22f * leap, t * 1.55f, e < 0 ? 1 : 0, leap, e < 0 ? 0.25f + 0.75f * leap : 1 - smooth((e - 1) / 2) + 0.8f * smooth((e - 7) / 2), e > 0 ? 0.55f * (1 - smooth((e - 2) / 2)) - 0.35f * smooth((e - 7) / 2) : 0, go, p, 2011);
        if (e > 0) {
            along(1, -0.3f, 0); if (e < 6) { float q = e / 6; crown(m, t, len - 0.3f, 0.1f, 0, 0.3f * p, (0.8f + 1.4f * ease(q)) * p, -0.8f * p, 0.3f, 0.1f + 0.4f * q, 1 - q * q, 8, 2021); }
            float b = e / (dur - hit); for (int k = 0; k < 2; k++) m.sign(k == 0 ? SMOKE : CRACK, k == 1, len, G + 0.02f + 0.02f * k, 0, 0, 1, 0, (1.5f - 0.4f * k) * p * ease(e / 2), k, alpha(k == 0 ? SMUT : AMBER, k == 0 ? 1 - smooth((b - 0.7f) / 0.3f) : 1 - smooth(b * 1.3f))); dust(m, len, 0, e / 9, 1.8f * p, m.some(6, 3), 2025); stones(m, len, 0, e / 10, 1.4f * p, 1.0f * p, 0.03f * p, m.some(2, 1), 2027);
            for (int i = 0, n = m.some(14, 6); i < n && go > 0; i++) { float q = clamp(go * 1.5f - 0.5f * rnd(i, 2031)); if (q <= 0 || q >= 1) continue; on((rnd(i, 2032) - 0.5f) * 10, 6 + 18 * rnd(i, 2033), -16 + 44 * rnd(i, 2034)); m.streak(SOFT, true, wx, wy + 2.6f * q * q * p, wz, 0.1f * sin(i + t * 0.4f), 0.45f * p, 0, 0.06f * p, alpha(RED, 0), alpha(i % 3 == 0 ? GOLD : AMBER, smooth(q * 5) * (1 - q))); }
        }
    }

    // ------------------------------------------------------------------ Crimson Lion King: a lion as high as a house, made of nothing but flame
    /** Where the lion stands, how it is turned and tipped, how its head nods and turns, how far it has risen out of the ground ({@code form}, a height) and burnt away. Lengths in blocks, front +z, feet at 0. */
    private static float kx, ky, kz, ks, kyS, kyC, ktS, ktC, knS, knC, kvS, kvC, headY, headZ, form, spent, stance = 1, nx, ny, nz, m0x, m0y, m0z;
    private static void body(float a, float b, float d) { b -= 3.7f; d += 2.4f; float Y = b * ktC + d * ktS + 3.7f, Z = d * ktC - b * ktS - 2.4f; wx = kx + (a * kyC + Z * kyS) * ks; wy = ky + Y * ks; wz = kz + (Z * kyC - a * kyS) * ks; }
    private static void skull(float a, float b, float d) { a *= 1.28f; b *= 1.28f; d *= 1.28f; float Y = b * knC + d * knS, Z = d * knC - b * knS; body(a * kvC + Z * kvS, headY + Y, headZ + Z * kvC - a * kvS); }
    private static void place(boolean skull, float a, float b, float d) { if (skull) skull(a, b, d); else body(a, b, d); }
    /** What is left of it at wx, wy, wz: it grows out of the ground and burns away again, and never covers the eye. */
    private static float left() { float a = wx - m0x, b = wy - m0y, c = wz - m0z; return clamp((form - (wy - G) / ks) * 0.7f) * (1 - spent) * clamp(((float) Math.sqrt(a * a + b * b + c * c) - 2.1f) * 0.6f); }
    /** One point of its skin: {@code a, b, d} the place, {@code oa, ob, od} the way out of the body there. Deep orange where it faces you, bright gold along the outline, as fire is where you look through more of it. */
    private static void skin(MagicMesh m, boolean skull, float a, float b, float d, float oa, float ob, float od, float u, float v, float hot) {
        place(skull, a + oa, b + ob, d + od); nx = wx; ny = wy; nz = wz; place(skull, a, b, d); nx -= wx; ny -= wy; nz -= wz; float l = Math.max(1e-4f, (float) Math.sqrt(nx * nx + ny * ny + nz * nz)), ex = m0x - wx, ey = m0y - wy, ez = m0z - wz, q = Math.max(1e-4f, (float) Math.sqrt(ex * ex + ey * ey + ez * ez)), f = 1 - Math.abs(nx * ex + ny * ey + nz * ez) / (l * q);
        m.node(wx, wy, wz, u, v, alpha(blend(blend(0xFFFF6A18, 0xFFFFC848, smooth(f * 1.15f)), 0xFFFFF0A0, hot), left() * (1 - smooth(spent * 1.7f))));
    }
    private static final int FLAMES = picture("magic_own_fire");
    private static final float COAT = 1 / 512f, FACE = 129 / 512f, PATCH = 126 / 512f, ROW = 377 / 512f, ROWS = 134 / 512f;
    private static final float[] way = new float[32];
    private static int rings;
    /** One more ring for the next limb. */
    private static void ring(float x, float y, float z, float r) { int i = 4 * rings++; way[i] = x; way[i + 1] = y; way[i + 2] = z; way[i + 3] = r; }
    /** A limb: rings of radius r round the points x, y, z laid down before with {@link #ring}. Within, the glowing body; over it a wider sheet of running flame. */
    private static void limb(MagicMesh m, boolean skull, float t, int sides, float flat, int salt) {
        int n = rings; rings = 0;
        for (int o = 0; o < 2; o++) {
            for (int j = 0; j < n; j++) {
                int i0 = Math.max(0, j - 1) * 4, i1 = Math.min(n - 1, j + 1) * 4; float ty = way[i1 + 1] - way[i0 + 1], tz = way[i1 + 2] - way[i0 + 2], l = Math.max(1e-4f, (float) Math.sqrt(ty * ty + tz * tz)); ty /= l; tz /= l;
                for (int i = 0; i <= sides; i++) {
                    int c = i % sides; float a = TAU * i / sides, r = way[j * 4 + 3] * (1 + 0.08f * sin(t * 0.9f + c * 2.4f + j * 1.7f + salt)) * (o == 0 ? 0.92f : 1.12f + 0.12f * sin(t * 0.7f + c * 1.9f - j * 1.3f)), oa = sin(a) * r * flat, k = -cos(a) * r, X = way[j * 4] + oa, Y = way[j * 4 + 1] + k * tz, Z = way[j * 4 + 2] - k * ty;
                    if (o == 0) skin(m, skull, X, Y, Z, oa, k * tz, -k * ty, COAT + PATCH * i / sides, ROW + ROWS * j / (n - 1), 0);
                    else { place(skull, X, Y, Z); m.node(wx, wy, wz, i * 0.24f + salt * 0.17f, j * 0.20f + t * (salt > 2 && salt < 9 ? -0.08f : 0.09f), alpha(heat(0.30f + 0.34f * rnd(c * 5 + j, salt)), 0.60f * left())); }
                }
            }
            m.net(o == 0 ? KIT : FLAME, false, sides + 1);
        }
    }
    /** One flame of its coat, from a, b, d along the way {@code x, y, z}, {@code sx, sy, sz} half its breadth. It streams, licks upward and burns off at the tip; its picture changes as fire does. */
    private static void lick(MagicMesh m, boolean skull, float t, float a, float b, float d, float x, float y, float z, float sx, float sy, float sz, float up, float cold, int i) {
        float run = t * 0.11f + rnd(i, 42) * 4, w = 0.12f * sin(t * 0.7f + i * 1.9f), born = frac(run), grow = 0.72f + 0.5f * born; int pic = (int) (4 * rnd((int) run + i * 7, 41)), flip = i % 2;      // each grows, tears off, and another takes its place
        for (int j = 0; j <= 4; j++) {
            float f = j / 4f, g = f * f, k = 1.25f + 0.25f * f, F = f * grow, X = a + x * F + sx * w * g * 4, Y = b + y * F + up * g + sy * w * g * 4, Z = d + z * F + sz * w * g * 4;
            for (int q = 0; q < 2; q++) { float o = (q * 2 - 1) * k; place(skull, X + sx * o, Y + sy * o, Z + sz * o); if (wy < G + 0.03f) wy = G + 0.03f; m.node(wx, wy, wz, (pic * 128 + 1 + 126 * Math.abs(q - flip)) / 512f, (254 - 252 * f) / 256f, alpha(heat(cold + 0.42f * f + 0.12f * born), left() * (1 - 0.45f * born * f) * (0.55f + 0.45f * smooth(born * 5)))); }
        }
        m.net(FLAMES, false, 2);
    }
    /** Half breadth, top, underside of the skull at steps from the back of the head to the nose. */
    private static final float[][] HEAD = {{0.95f, 0.80f, -0.70f}, {1.14f, 1.02f, -0.62f}, {1.18f, 1.10f, -0.50f}, {1.08f, 1.02f, -0.42f}, {0.88f, 0.66f, -0.36f}, {0.70f, 0.38f, -0.40f}, {0.70f, 0.32f, -0.50f}, {0.64f, 0.28f, -0.54f}, {0.38f, 0.10f, -0.36f}};
    /** A place on the face as it is painted: {@code u} 0 the ridge of the nose .. 1 the chin, {@code v} 0 the back of the head .. 1 the nose, on the side {@code s}. */
    private static void face(float s, float u, float v, float out) {
        float j = v * 8, a = 3.1416f * (1 - u), sa = sin(a), ca = -cos(a), q = j - (int) j; float[] A = HEAD[(int) j], B = HEAD[Math.min(8, (int) j + 1)];
        skull(s * mix(A[0], B[0], q) * (float) Math.pow(sa, 0.75f) * out, mix(mix(A[2], B[2], q), mix(A[1], B[1], q) * out, 0.5f + 0.5f * Math.signum(ca) * (float) Math.pow(Math.abs(ca), 0.8f)), 2.05f * j / 7.6f + 0.03f);
    }
    /** For the caster's own eyes: 0 not him, 1 .. 2 how far the lion leans into his view. */
    private static float over;
    /** A forepaw set down beside him, in the corner of his view, with its claws; {@code back} it is drawn back again. */
    private static void ownPaw(MagicMesh m, float t, float s, float back) {
        float X = 1.42f * s; ring(X * 1.04f, 0.95f, 2.55f + back, 0.03f); ring(X * 1.03f, 0.85f, 2.62f + back, 0.40f); ring(X, 0.52f, 3.0f + back, 0.50f); ring(X * 0.98f, 0.42f, 3.5f + back, 0.52f); ring(X * 0.97f, 0.30f, 3.85f + back, 0.40f); ring(X * 0.97f, 0.24f, 4.0f + back, 0.04f); limb(m, false, t, 9, 1.15f, 3);
        for (int i = 0; i < 4; i++) { float x = X * 0.97f + (i - 1.5f) * 0.22f; fang(m, false, x, 0.30f, 3.82f + back, 0, -0.26f, 0.40f, 0.09f); }
        for (int i = 0; i < 8; i++) lick(m, false, t, X + (i % 3 - 1) * 0.30f, 0.65f + 0.10f * (i % 3), 3.6f + back - 0.20f * i, 0.12f * s, 0.55f, -0.9f, 0.16f, 0.10f, 0.05f, 0.5f, 0.05f + 0.10f * (i % 4), 700 + i);
    }
    /** A tooth or a claw: from a, b, d the way x, y, z, {@code w} half as thick as it is at the root. Pale gold, white at the tip. */
    private static void fang(MagicMesh m, boolean skull, float a, float b, float d, float x, float y, float z, float w) {
        for (int j = 0; j <= 2; j++) for (int i = 0; i <= 5; i++) { float f = j / 2f, c = TAU * i / 5, R = w * (1 - f * f); place(skull, a + x * f + cos(c) * R, b + y * f + (Math.abs(y) > Math.abs(z) ? 0 : sin(c) * R), d + z * f + (Math.abs(y) > Math.abs(z) ? sin(c) * R : 0)); m.node(wx, Math.max(G + 0.02f, wy), wz, FACE + 0.05f + 0.005f * i, ROW + 0.23f + 0.01f * j, alpha(blend(j == 0 ? 0xFFF08A20 : 0xFFFFD890, 0xFFFFFFE8, f * 0.8f + 0.2f * sin(c)), left())); }
        m.net(KIT, false, 6);
    }
    private static void lion(MagicMesh m, float t, float gait, float go, float reach, float maw, int legs) {
        m0x = m.eye(0); m0y = m.eye(1); m0z = m.eye(2); float beat = sin(gait) * 0.22f * go;
        ring(0, 3.75f, -3.3f, 0.45f); ring(0, 3.85f, -2.9f, 1.05f); ring(0, 3.9f - beat, -2.0f, 1.28f); ring(0, 3.75f + beat, -0.8f, 1.12f); ring(0, 3.7f + beat, 0.4f, 1.32f); ring(0, 3.95f, 1.4f, 1.55f); ring(0, mix(4.3f, headY, 0.7f), mix(2.2f, headZ, 0.7f), 1.15f); limb(m, false, t, 10, 0.92f, 1);
        for (int k = 0; k < 4; k++) {                                                    // pillars of fire: shoulder, elbow or knee, ankle, paw
            boolean fore = k < 2; float s = k % 2 * 2 - 1, g = gait + (fore ? 0 : 2.5f) + 0.5f * (k % 2), top = fore ? 1.35f : -2.15f, fz = top + (fore ? 0.25f + reach : 0) + 1.9f * go * cos(g), fy = 0.32f + 1.5f * go * clamp(sin(g)) + (fore ? Math.max(0, -ktS) * 3.9f : 0), X = s * (fore ? stance : 1.05f), bend = fore ? -0.35f : 0.45f, low = fore ? -0.10f : -0.55f;
            if (over > 0 && fore) { if (over > 1.02f) ownPaw(m, t, s, 2.3f * (over - 2)); continue; }
            ring(X * (fore ? 0.95f / Math.max(1, stance) : 0.85f), 3.9f, top, 0.95f); ring(X, mix(3.7f, fy, 0.25f), mix(top, fz, 0.22f) + bend * 0.7f, 0.84f); ring(X, mix(3.7f, fy, 0.6f), mix(top, fz, 0.6f) + bend * 0.7f, 0.62f); ring(X, fy + 0.35f, fz + low * 0.3f, 0.54f); ring(X, fy + 0.08f, fz + 0.36f, 0.62f); ring(X, fy - 0.03f, fz + 0.92f, 0.28f); limb(m, false, t, 7, 1, 3 + k);
            for (int i = 0; i < legs; i++) { float f = (i + 0.7f) / legs, side = i % 2 * 2 - 1, y = mix(3.6f, fy + 0.35f, f), z = mix(top, fz, f) + bend * (1 - f); lick(m, false, t, X + s * 0.30f, y, z - 0.2f, s * 0.25f, 0.5f, -1.3f - 0.6f * rnd(i + k * 9, 51) - 0.8f * go, 0.10f, 0.42f, 0.14f * side, 0.5f, 0.16f, 60 + i + k * 9); }
        }
        for (int i = 0; i < 26; i++) {                                                      // its fur: narrow strokes in rows from the ridge down the flanks and over the rump, light and dark by turns, all lying backward
            int row = i % 4; float f = (i / 4 + 0.5f * (row % 2) + 0.3f * rnd(i, 62)) / 7, s = i % 2 * 2 - 1, a = 0.18f + 0.62f * (row / 2) * 1.05f + 0.35f * rnd(i, 61), L = 1.0f + 0.7f * rnd(i, 63); lick(m, false, t, s * sin(a) * 1.08f, 3.75f + cos(a) * 1.12f, mix(1.2f, -3.2f, f), s * 0.22f, (0.50f - 0.55f * sin(a)) * L, -1.25f * L - 0.7f * go, s * cos(a) * 0.30f, -sin(a) * 0.30f, 0, 0.42f * cos(a), i % 3 == 0 ? 0.42f : i % 3 == 1 ? 0.04f : 0.22f, 100 + i); }
        for (int i = 0; i < 6; i++) { float s = i % 2 * 2 - 1; lick(m, false, t, s * 0.60f, 2.9f, mix(1.6f, -1.9f, (i / 2 + 0.5f) / 3), s * 0.1f, -0.75f, -1.3f, 0.10f, 0.25f, 0.5f, 0.1f, 0.22f, 120 + i); }                               // belly
        float w1 = 0.35f * sin(t * 0.35f), w2 = 0.7f * sin(t * 0.35f - 0.8f);                      // the tail hangs on the hips and ends in one big flame
        ring(0, 4.0f, -3.0f, 0.44f); ring(w1 * 0.4f, 4.4f, -3.8f, 0.34f); ring(w1, 4.4f, -4.7f, 0.28f); ring(w2, 4.1f, -5.6f, 0.26f); ring(w2 * 1.3f, 4.3f, -6.3f, 0.22f); limb(m, false, t, 5, 1, 9);
        for (int i = 0; i < 5; i++) { float a = i * 1.26f; lick(m, false, t, w2 * 1.2f, 4.2f, -5.9f, 0.4f * cos(a), 0.45f + 0.4f * sin(a), -1.8f, 0.5f * sin(a), 0.5f * cos(a), 0, 0.6f, 0.08f, 130 + i); }
        if (over > 1.02f) { for (int i = 0; i < 4; i++) { float s0 = i % 2 * 2 - 1, big = i < 2 ? 1 : 0.55f; fang(m, true, s0 * (i < 2 ? 0.50f : 0.24f), -0.25f, i < 2 ? 1.95f : 2.08f, 0, -1.05f * big, 0.12f, 0.17f * big); } for (int i = 0; i < 10; i++) { float s0 = i % 2 * 2 - 1; lick(m, true, t, s0 * (0.55f + 0.05f * i), -0.55f, 1.5f - 0.16f * i, s0 * 0.75f, -0.25f, -0.55f, 0.10f, 0.05f, 0.22f, 0.2f, 0.06f + 0.12f * (i % 3), 720 + i); } }
        // mane: a full collar of fire, and four rows of streaming flame, the hindmost the longest
        ring(0, -0.55f, -2.2f, 0.25f); ring(0, -0.35f, -1.8f, 1.20f); ring(0, -0.15f, -1.2f, 1.60f); ring(0, 0, -0.5f, 1.48f); ring(0, 0.05f, 0.15f, 1.16f); limb(m, true, t, 11, 1, 11);
        for (int row = 0, id = 200; row < 4; row++) for (int i = 0, n = 14 - row; i < n; i++, id++) {
            float a = TAU * (i + 0.5f * (row % 2) + 0.7f * rnd(id, 71)) / n, r = row < 2 ? 1.35f : row == 2 ? 1.25f : 1.02f, z = (row == 0 ? -1.2f : row == 1 ? -0.65f : row == 2 ? -0.15f : 0.35f) + 0.5f * (rnd(id, 73) - 0.5f), l = (row == 0 ? 2.7f : row == 1 ? 2.5f : row == 2 ? 2.1f : 1.4f) * (0.65f + 0.7f * rnd(id, 72)), w = (row == 3 ? 0.50f : 0.72f) * (0.8f + 0.5f * rnd(id, 74)), c = cos(a), s = sin(a), tw = 1.9f * (rnd(id, 75) - 0.5f), cv = cos(tw), sv = sin(tw);
            lick(m, true, t, s * r, c * r, z, s * l * 0.85f, c * l * 0.85f, -l * (0.20f + 0.60f * go), c * w * cv, -s * w * cv, w * sv, c < -0.3f ? 0.10f : 0.60f, row == 0 ? 0.30f : row == 1 ? 0.20f : 0.08f, id);
        }
        // the head: broad forehead, short heavy muzzle; its underside is the glowing roof of the mouth
        for (int j = 0; j < 9; j++) for (int i = 0; i <= 16; i++) {
            float a = TAU * i / 16, sa = sin(a), ca = -cos(a), z = 2.05f * (j < 8 ? j / 7.6f : 1), x = HEAD[j][0] * Math.signum(sa) * (float) Math.pow(Math.abs(sa), 0.75f), y = mix(HEAD[j][2], HEAD[j][1], 0.5f + 0.5f * Math.signum(ca) * (float) Math.pow(Math.abs(ca), 0.8f));
            skin(m, true, x, y, z, sa, ca, j > 6 ? 0.8f : 0.2f, FACE + PATCH * i / 16, ROW + ROWS * (1 - j / 8f), ca < -0.75f && j > 2 ? 0.95f * clamp(maw * 3) : 0);
        }
        m.net(KIT, false, 17);
        for (int j = 0; j < 7; j++) for (int i = 0; i <= 12; i++) { int c = i % 12; float a = TAU * i / 12, sa = sin(a), ca = -cos(a), z = 2.05f * j / 7.6f, w = 1.07f + 0.06f * sin(t * 0.8f + c * 2.1f + j); skull(HEAD[j][0] * w * Math.signum(sa) * (float) Math.pow(Math.abs(sa), 0.75f), mix(HEAD[j][2], HEAD[j][1] * w, 0.5f + 0.5f * Math.signum(ca) * (float) Math.pow(Math.abs(ca), 0.8f)), z); m.node(wx, wy, wz, i * 0.33f, j * 0.30f + t * 0.09f, alpha(heat(0.30f + 0.2f * rnd(c * 5 + j, 77)), left() * (ca < -0.4f ? 0 : 0.62f - 0.07f * j))); }
        m.net(FLAME, false, 13);
        float js = sin(maw), jc = cos(maw);                                                     // the lower jaw swings at the back of the cheek
        for (int j = 0; j < 6; j++) for (int i = 0; i <= 10; i++) {
            float f = j / 5f, a = TAU * i / 10, h = mix(0.42f, 0.26f, f) * (j == 5 ? 0.6f : 1), x = sin(a) * mix(0.90f, 0.54f, f) * (j == 5 ? 0.7f : 1), y = -0.28f - cos(a) * h * (cos(a) > 0 ? 1 : 0.25f), z = 1.45f * f; skin(m, true, x, -0.42f + y * jc - z * js, 0.55f + z * jc + y * js, sin(a), -cos(a) * jc, -cos(a) * js, COAT + PATCH * i / 10, ROW + ROWS * f, cos(a) < -0.5f ? 0.95f * clamp(maw * 3) : 0);
        }
        m.net(KIT, false, 11);
        for (int i = 0; i < 5; i++) { float s = (i - 2) * 0.5f; lick(m, true, t, s * 0.55f, -0.62f - 1.2f * js, 0.55f + 1.1f * jc, s * 0.4f, -0.75f, -0.55f, 0.30f, 0, 0.12f, 0.1f, 0.12f, 280 + i); }      // beard
        for (int i = 0; i < 12; i++) {                                                           // fangs: a long pair in front, short ones behind
            boolean low = i >= 6; int k = i % 6 / 2; float s = i % 2 * 2 - 1, L = (k == 0 ? 0.62f : 0.26f) * (low ? 0.8f : 1), W = k == 0 ? 0.13f : 0.10f, x = s * (low ? 0.33f : 0.42f) * (1 + 0.16f * k), z = low ? 1.22f - 0.28f * k : 1.76f - 0.30f * k;
            for (int j = 0; j <= 1; j++) for (int q = 0; q <= 4; q++) { float a = TAU * q / 4, r = W * (j == 0 ? 1 : 0.12f), px = x + cos(a) * r, pz = z + sin(a) * r - (low ? 0 : 0.10f * j), py = low ? -0.18f + L * j : -0.40f - L * j; if (low) skull(px, -0.42f + py * jc - pz * js, 0.55f + pz * jc + py * js); else skull(px, py, pz); m.node(wx, wy, wz, FACE + 0.05f + 0.005f * q, ROW + 0.23f + 0.01f * j, alpha(j == 0 ? 0xFFFFC860 : 0xFFFFFFE8, left())); }
            m.net(KIT, false, 5);
        }
        for (int s = -1; s <= 1; s += 2) {                                                       // slanted burning eyes in dark sockets, ears of flame
            for (int o = 0; o < 2; o++) { float w = o == 0 ? 1 : 0.74f, h = o == 0 ? 0.090f : 0.052f; for (int j = 0; j < 2; j++) for (int q = 0; q < 4; q++) { float u = (q - 1.5f) / 1.5f * w; face(s, 0.21f + 0.120f * u, 0.540f - 0.085f * u + (j * 2 - 1) * h * (q == 1 || q == 2 ? 1 : 0.12f), 1.03f + 0.02f * o); m.node(wx, wy, wz, FACE + 0.05f, ROW + 0.23f, alpha(o == 0 ? 0xFF6A1006 : 0xFFFFFF9C, left())); } m.net(KIT, false, 4); }
            lick(m, true, t * 0.3f, s * 0.80f, 0.85f, 0.35f, s * 0.35f, 0.95f, -0.1f, 0.36f, -0.12f * s, 0, 0.1f, 0.12f, 302 + s);
        }
        skull(0, -0.55f, 1.0f); if (maw > 0.15f) m.light(wx, wy, wz, 1.5f * ks * maw, AMBER, 0.9f * left());
    }

    /** The spell: fire shoots up round the caster and stands as a lion over them; it charges down the lane, slower and slower, swings round, rears and roars, and bites the end of the lane shut. {@code run} ticks and the same slowing as on the server. */
    private static void king(MagicMesh m, float t, float dur, float len, float p) {
        float run = 26, k = clamp(t / run), left = (1 - k) * (1 - k) * (1 - k), X = len * (1 - left), go = smooth(t / 3) * (1 - smooth((t - 12) / 5)), e = t - run;
        float rear = smooth((t - 15) / 4) * (1 - smooth((t - 23) / 2.6f)), bite = smooth((t - 23) / 2.8f), turn = smooth((t - 5) / 10), yaw = 1.5708f - 2.75f * turn, gait = 1.2f + 8.5f * (1 - left);
        float hold = smooth(t / 2) * (1 - smooth((t - 32) / (dur - 36))); 
        ks = p; stance = 1; kyS = sin(yaw); kyC = cos(yaw); float tip = 0.42f * rear - 0.40f * bite + 0.10f * go * sin(gait + 1.2f), far = mix(1.6f, 6.1f, turn); ktS = sin(tip); ktC = cos(tip); kx = X - kyS * far * p; kz = -kyC * far * p; ky = G + p * (0.55f * go * clamp(sin(gait - 0.6f)) - 0.75f * bite);
        headY = 4.85f + 0.25f * rear - 0.9f * bite; headZ = 3.2f + 0.7f * bite; float nod = -0.10f * go - 0.42f * rear - 0.42f * bite, look = -0.30f * turn * (1 - 0.8f * bite); knS = sin(nod); knC = cos(nod); kvS = sin(look); kvC = cos(look);
        form = 11 * smooth((t - 0.7f) / 2.3f); spent = smooth((e - 1.5f) / 5); float maw = 0.22f * go + 0.75f * rear * (1 + 0.06f * sin(t * 3)) + 0.55f * bite * (1 - smooth((e + 1.2f) / 1.4f));
        if (spent < 1 && form > 0.6f) { lion(m, t, gait, go, 0.9f * bite + 0.5f * rear, maw, m.some(4, 2)); m.halo(kx, G + 4 * p, kz, 5 * p, 10 * p, alpha(RED, 0.45f * (1 - spent) * smooth(t / 3))); m.sign(SOFT, true, kx, G + 0.05f, kz, 0, 1, 0, 9 * p, 0, alpha(RED, 0.85f * (1 - spent) * smooth(t / 2))); }
        // it comes out of a ring of fire round the caster
        along(0.02f, 1, 0); float q = t / 9; if (q < 1) { for (int i = 0, n = m.some(14, 8); i < n; i++) { float a = TAU * (i + 0.6f * rnd(i, 2101)) / n, R = (2.4f + 3.2f * ease(q)) * p, h = (2.2f + 2.6f * rnd(i, 2102)) * p * smooth(q * 5) * (1 - 0.5f * q); flame(m, t, -1 + cos(a) * R, G, sin(a) * R, cos(a) * h * 0.35f, h, sin(a) * h * 0.35f, 1.1f * p, 0.10f + 0.3f * q, 1 - q * q, i + 2103); } dust(m, -1, 0, q, 5 * p, m.some(10, 5), 2131); }
        // every bound leaves a burning print, the ground jumps under it
        for (int i = 0; i < 7; i++) { float f = 0.06f + 0.14f * i, hit = run * (1 - (float) Math.cbrt(1 - f)), a = t - hit; if (a <= 0) continue; float s = i % 2 * 2 - 1, b = a / (dur - hit - 2); paw(m, t, len * f, s * 1.0f * p, 0.95f * p, b, i * 3 + 2145); dust(m, len * f, s * p, a / 9, 2.2f * p, m.some(4, 2), 2160 + i); if (i % 2 == 0) stones(m, len * f, s * p, a / 10, 1.8f * p, 1.0f * p, 0.04f * p, 3, 2170 + i); }
        embers(m, t, len * 0.5f, G, 0, len * 1.2f, 7 * p, 9 * p, m.some(34, 14), hold, 2136); drift(m, t, hold, 1, 2239);
        if (e <= -0.5f) return;
        // the jaws shut: a white flash, then a tower of fire that lights everything, thins out and blows away as smoke
        float b = e / (dur - run), g = (e + 0.5f) / 18, o = ease(g); m.light(len, G + 1.5f * p, 0, 9 * p * (1 - 0.5f * g), GOLD, 1.1f * (1 - clamp(e / 7))); if (e < 3) m.light(len, G + 1.3f * p, 0, 4 * p, WHITE, 1 - e / 3);
        if (g < 1) tower(m, t, len, 0, 4.6f * p, g, o, 2193);
        scar(m, t, len, 0, 4.6f * p, b, 2151); rim(m, len, 0, 3.6f * p, 0.10f * p, b, m.some(12, 7), 2152); dust(m, len, 0, e / 13, 8 * p, m.some(16, 8), 2153); stones(m, len, 0, e / 17, 6.5f * p, 4.2f * p, 0.075f * p, m.some(12, 6), 2154);
    }
    /** One big soft flame in the world, from x, y, z the way {@code dx, dy, dz}, {@code w} half its breadth, turned to whoever looks. */
    private static void flame(MagicMesh m, float t, float x, float y, float z, float dx, float dy, float dz, float w, float cold, float on, int i) {
        if (on < 0.03f) return; m.facing(x + dx * 0.5f, y + dy * 0.5f, z + dz * 0.5f, face); float sx = dy * face[2] - dz * face[1], sy = dz * face[0] - dx * face[2], sz = dx * face[1] - dy * face[0], l = Math.max(1e-3f, (float) Math.sqrt(sx * sx + sy * sy + sz * sz)); sx *= w / l; sy *= w / l; sz *= w / l;
        float run = t * 0.12f + rnd(i, 43) * 4, born = frac(run); int pic = (int) (4 * rnd((int) run + i * 7, 44)), flip = i % 2;
        for (int j = 0; j <= 4; j++) { float f = j / 4f, F = f * (0.8f + 0.35f * born), s = 0.35f * f * f * sin(t * 0.5f + i * 1.7f); for (int q = 0; q < 2; q++) { float o = q * 2 - 1 + s, X = x + dx * F + sx * o, Y = Math.max(G + 0.02f, y + dy * F + sy * o), Z = z + dz * F + sz * o; m.node(X, Y, Z, (pic * 128 + 1 + 126 * Math.abs(q - flip)) / 512f, (240 - 238 * f) / 256f, alpha(heat(cold + 0.40f * f + 0.10f * born), on * (j == 0 ? 0.10f : 1 - 0.4f * born * f) * (0.55f + 0.45f * smooth(born * 5)) * clear(X, Y, Z))); } }
        m.net(FLAMES, false, 2);
    }
    /** A paw print burnt into the ground: a pad and four toes, glowing, then black, with a little fire on it. */
    private static void paw(MagicMesh m, float t, float x, float z, float R, float e, int salt) {
        if (e <= 0 || e >= 1) return; float on = 1 - smooth((e - 0.7f) / 0.3f);
        for (int i = 0; i < 5; i++) { float a = (i - 2.5f) * 0.55f, d = i == 0 ? -0.35f : 0.75f, px = x + R * d * (i == 0 ? 1 : cos(a)), pz = z + (i == 0 ? 0 : R * d * sin(a) * 1.2f), w = R * (i == 0 ? 0.85f : 0.42f); m.sign(SOFT, false, px, G + 0.03f, pz, 0, 1, 0, w * 1.2f, i, alpha(SOOT, on)); m.sign(SOFT, true, px, G + 0.045f, pz, 0, 1, 0, w, i, alpha(blend(GOLD, RED, e * 1.6f), 1 - smooth(e * 1.3f))); }
        for (int i = 0; i < 4; i++) flame(m, t, x + (i % 2 - 0.5f) * R * (0.7f + rnd(i, salt)), G, z + (i / 2 - 0.5f) * R * 1.2f, -0.3f * R, R * (0.7f + 1.9f * rnd(i, salt + 1)) * smooth(e * 9), 0, (0.35f + 0.4f * rnd(i, salt + 2)) * R, 0.15f + 0.3f * e, 1 - smooth((e - 0.45f) / 0.35f), salt + i);
    }

    /** What the air carries past the one who looks on, wherever they stand: sparks and scraps of soot at both sides of the view, none in the middle. */
    private static void drift(MagicMesh m, float t, float on, float p, int salt) {
        m.facing(0, G + 2, 0, face); if (face[9] < 5 * p || on < 0.03f) return;
        for (int i = 0; i < 10; i++) {
            float q = frac(t * (0.03f + 0.02f * rnd(i, salt)) + rnd(i, salt + 1)), d = i % 2 * 2 - 1, r = d * (1.02f + 0.55f * rnd(i, salt + 2) + 0.15f * q), up = -1.1f + 2.2f * q + 0.5f * (rnd(i, salt + 3) - 0.5f), a = on * smooth(q * 5) * (1 - q);
            float x = m.eye(0) - face[0] * 2.4f + face[3] * r, y = m.eye(1) - face[1] * 2.4f + up, z = m.eye(2) - face[2] * 2.4f + face[5] * r;
            m.streak(SOFT, true, x, y, z, 0.03f * sin(t * 0.3f + i), 0.16f, 0, 0.030f, alpha(RED, 0), alpha(i % 2 == 0 ? GOLD : AMBER, a));
        }
    }
    private static final float[] face = new float[10];

    /** The print of a lion's paw, burnt into the ground: one broad pad and four toes before it, each its own shallow pit with fire in it. */
    private static void print(MagicMesh m, float t, float x, float z, float R, float e, int salt) {
        if (e <= 0 || e >= 1) return; float open = ease(e * 7), on = 1 - smooth((e - 0.72f) / 0.28f), hot = 1 - smooth(e * 1.2f);
        for (int k = 0; k < 4; k++) m.sign(SMOKE, false, x + R * 0.38f * cos(k * 1.9f + salt), G + 0.018f + 0.003f * k, z + R * 0.38f * sin(k * 1.9f + salt), 0, 1, 0, R * (0.75f + 0.3f * rnd(k, salt)) * open, k * 2 + salt, alpha(SMUT, 0.75f * on)); m.sign(SOFT, true, x, G + 0.03f, z, 0, 1, 0, R * 1.5f * open, 0, alpha(RED, 0.6f * hot));
        for (int i = 0; i < 5; i++) {
            float a = (i - 2.5f) * 0.52f, d = i == 0 ? -0.24f : 0.60f - 0.07f * Math.abs(i - 2.5f), px = x + R * (i == 0 ? d : d * cos(a)), pz = z + (i == 0 ? 0 : R * d * sin(a) * 1.15f), w = R * (i == 0 ? 0.44f : 0.19f) * open;
            for (int o = 0; o < 3; o++) for (int k = 0; k < 11; k++) {             // a filled, uneven pit: dark, hot, pale in the middle
                float A = TAU * k / 11, B = TAU * (k + 1) / 11, u = w * (o == 0 ? 1.15f : o == 1 ? 0.85f : 0.5f) * (0.88f + 0.24f * rnd(k, salt + i)), v = w * (o == 0 ? 1.15f : o == 1 ? 0.85f : 0.5f) * (0.88f + 0.24f * rnd((k + 1) % 11, salt + i)); int c = alpha(o == 0 ? SOOT : o == 1 ? blend(AMBER, WINE, e * 1.7f) : blend(WHITE, RED, e * 1.8f), on * (o == 0 ? 1 : 1 - smooth(e * 1.25f - 0.1f)));
                if (o == 2 && i > 0 && k % 2 == 1) continue;
                for (int c4 = 0; c4 < 4; c4++) { float r = c4 == 0 || c4 == 3 ? 0 : 1, an = c4 == 1 || c4 == 0 ? A : B, rr = c4 == 1 ? u : c4 == 2 ? v : 0; m.node(px + cos(an) * rr, G + 0.045f + 0.012f * o, pz + sin(an) * rr * (i == 0 ? 1.25f : 0.9f), r, k * 0.3f + c4 * 0.1f, c); if (c4 == 1 || c4 == 3) { } }
                m.net(SOFT, false, 2);
            }
            blaze(m, t, px, pz, w * 0.62f, R * (i == 0 ? 0.62f : 0.40f) * smooth(e * 9) * (1 - smooth((e - 0.3f - 0.3f * rnd(i, salt + 7)) / 0.3f)), 1, i * 7 + salt);
        }
    }

    /** Ignis Columna as everybody can cast it: a plain, straight, roaring chimney of fire. It shoots up out of a burning ring, jolts with every blow and at the end drops back into the ground. */
    private static void column(MagicMesh m, float t, float dur, float p) {
        float up = ease(t / 3.5f), end = clamp((t - dur + 9) / 9), beat = (float) Math.pow(1 - frac(t / 5), 2) * (1 - end), H = 9.5f * p * up * (1 - end * end) * (1 + 0.07f * beat), on = 1 - end * end * end;
        for (int k = 0; k < 2; k++) m.sign(k == 0 ? SMOKE : CRACK, k == 1, 0, G + 0.02f + 0.03f * k, 0, 0, 1, 0, (k == 0 ? 3.3f : 2.7f) * p * up, k + 1, alpha(k == 0 ? SOOT : AMBER, on)); m.sign(SOFT, true, 0, G + 0.04f, 0, 0, 1, 0, 5 * p, 0, alpha(RED, 0.7f * up * on));
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float q = frac(t * 0.045f + rnd(i, 2201)), a = i * 2.4f; m.sprite(SMOKE, false, cos(a) * (0.5f + 1.5f * q) * p, G + H * (0.8f + 0.1f * rnd(i, 2202)) + 2.4f * q * p, sin(a) * (0.5f + 1.5f * q) * p, (0.7f + 1.1f * q) * p, i + q, alpha(blend(WINE, SOOT, q * 2), 0.6f * up * smooth(q * 5) * (1 - q) * on)); }
        for (int o = 0; o < 3; o++) {                                            // straight walls with deep folds, ragged only at the top
            for (int j = 0; j <= 7; j++) for (int i = 0; i <= 13; i++) {
                int c = i % 13; float f = j / 7f, a = TAU * i / 13 + 0.10f * sin(t * 0.6f + c * 2 + f * 5), tall = H * (o == 0 ? 1 : o == 1 ? 0.88f : 0.70f) * (j < 5 ? 1 : mix(1, 0.62f + 0.75f * rnd(c, 2203 + o), (j - 4) / 3f)), R = (1.62f + 0.16f * beat) * p * (o == 0 ? 1 : o == 1 ? 0.78f : 0.48f) * (1 + 0.42f * (1 - f) * (1 - f) * (1 - f) * (1 - f) - 0.30f * f * f * f) * ((c % 2 == 0 ? 1.10f : 0.78f) + 0.30f * (rnd(c * 7 + j, 2206 + o) - 0.5f)), sway = 0.30f * p * f * f * sin(t * 0.3f + f * 3);
                m.node(cos(a) * R + sway, G + 0.03f + tall * f, sin(a) * R, i * 0.30f + o * 0.3f, f * 2.6f - t * 0.24f, alpha(heat((o == 0 ? 0.50f + (c % 2 == 0 ? 0.10f : -0.10f) : o == 1 ? 0.32f : 0.10f) + 0.30f * f * f), on * (j == 0 ? 0.7f : j == 7 ? 0.05f : 1)));
            }
            m.net(FLAME, false, 14);
        }
        drift(m, t, up * on, p, 2237);
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float q = frac(t * 0.07f + rnd(i, 2211)), a = i * 2.4f, L = (0.8f + 0.7f * rnd(i, 2212)) * p; if (q * 8 * p > H) continue; tongue(m, t, cos(a) * 1.45f * p, G + (0.3f + 7.5f * q) * p, sin(a) * 1.45f * p, cos(a) * 0.45f * L, L, sin(a) * 0.45f * L, 0.30f * p, 0.08f + 0.35f * q, 0.7f, smooth(q * 6) * (1 - q * q) * on, i + 2213); }
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float q = frac(t * 0.05f + rnd(i, 2221)), a = i * 2.4f; PaintFigure.bend(i % 3, a + t * 0.2f, t * 0.3f + i, a * 2); ROCK.part(m, i % 3, cos(a) * 2.0f * p, G + 5 * p * q * (1 - 0.3f * q), sin(a) * 2.0f * p, 0.045f * p * (0.6f + 0.8f * rnd(i, 2223)) * smooth(q * 8) * (1 - smooth((q - 0.8f) * 5)) * (1 - end)); }
        ringfire(m, t, 0, 0, (2.3f + 0.5f * end) * p, (1.0f + 0.35f * beat) * p * up * on, 1, 2225);
        float b = t / 9, d = (t - dur + 6) / 8; along(0.02f, 1, 0); if (b < 1) { crown(m, t, 0, G + 0.08f, 0, (1.0f + 1.6f * ease(b)) * p, (1.8f + 2.8f * ease(b)) * p, 1.2f * p * (1 - b), 0, 0.12f + 0.45f * b, 1 - b * b, 14, 2227); stones(m, 0, 0, b, 3.8f * p, 1.9f * p, 0.05f * p, m.some(7, 4), 2229); dust(m, 0, 0, b, 4.6f * p, m.some(10, 5), 2231); }
        if (d > 0 && d < 1) { crown(m, t, 0, G + 0.08f, 0, (1.2f + 2.0f * ease(d)) * p, (1.8f + 2.4f * ease(d)) * p, 0.5f * p * (1 - d), 0, 0.3f + 0.4f * d, 1 - d * d, 14, 2233); dust(m, 0, 0, d, 4.2f * p, m.some(9, 5), 2235); }
        m.halo(0, 2.6f * p, 0, 2 * p, 5 * p, alpha(RED, 0.35f * up * on));
    }
}
