package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Storm Magic: thunderheads that boil, rain that falls like a weight. No bolts (Lightning) and no pale blades (Wind): the light stays inside the cloud. Kaiser Granvorka's Vortex Magic has its own violet and its own shapes. */
final class StormSpells extends MagicArt {
    private static final String[] PAGES = {"downburst", "eye_of_the_storm", "kaiser_area_helix", "vortex_shield", "storm_maelstrom", "thunderhead_strike", "squall_front", "rain_curtain", "thundercloud", "tempest_ring",
        "storm_lance", "thunder_sphere", "gust_jab", "static_snap", "squall_step", "hailstone_volley", "tempest_barrage", "ultimate_storm"};
    private static final int INK = 0xFF121924, NIGHT = 0xFF263342, SLATE = 0xFF435668, STEEL = 0xFF6D8398, FOG = 0xFFA6B7C6, RAIN = 0xFFD3DFE8, WHITE = 0xFFF8FDFF, GLOW = 0xFF9CC9B4, SOIL = 0xFF33261A;
    private static final int PLUM = 0xFF0F0A1A, GRAPE = 0xFF2B1D47, VIOLET = 0xFF5D4590, LILAC = 0xFFA58CD8, SILK = 0xFFE2D6F6, SAGE = 0xFFAFC296;
    private static final float TAU = 6.2832f, PI = 3.1416f;
    /** The painted sheet of this magic, 4 by 4: storm heads (row 0), heads the wind has combed (row 1), two long rags (row 2), rain, spray, gust, foam (row 3). */
    private static final int SHEET = picture("magic_own_storm");
    private static final PaintFigure TURF = new PaintFigure("storm_turf", picture("magic_kit_storm"));
    @Override String[] pages() { return PAGES; }

    private static boolean first;
    // ------------------------------------------------------------------ frames
    /** The tick the storm strikes; of the Ultimate only the release. */
    @Override float blow(int spell, float dur) { return switch (spell) { case 0 -> 4; case 1 -> 11; case 4 -> 5; case 5, 6, 9 -> 3; case 8 -> 20; case 10 -> 7.4f; case 11 -> 0.66f * dur; case 12 -> 2.6f; case 13 -> 8.3f; case 15 -> 0.55f * dur; case 16 -> 2.8f; case 17 -> dur < 80 ? 1.5f : -1; default -> -1; }; }
    @Override float lift(int spell) { return 0; }
    @Override boolean turns(int spell) { return spell == 8; }
    private static boolean eyes(MagicMesh m, float up) { float a = m.eye(0), b = m.eye(1) - 1.62f + up, c = m.eye(2); return first = a * a + b * b + c * c < 0.5f; }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        first = false; waiting = 0; drag(0, 0); switch (spell) { case 0 -> downburst(m, t, dur, r); case 1 -> eye(m, t, dur, r); case 2 -> helix(m, t, dur, r); case 3 -> { layers(m); shield(m, t, dur, r); } case 4 -> { layers(m); maelstrom(m, t, dur, r); } case 5 -> { layers(m); strike(m, t, dur, r); } case 7 -> { layers(m); curtains(m, t, dur, r); } case 8 -> { layers(m); companion(m, t, dur, r); } case 9 -> { layers(m); hoop(m, t, dur, r); } case 16 -> { layers(m); crown(m, t, dur, r); } case 17 -> { layers(m); typhoon(m, t, dur, 60, r); } default -> { return false; } } pour(m, t); return true;
    }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        if (spell != 6 && (spell < 10 || spell > 15)) return false; eyes(m, 1.48f); DOWN = spell == 6 || spell == 12 ? -1.60f : spell == 14 ? -0.98f : -1.46f; waiting = 0; drag(0, 0); layers(m);
        switch (spell) { case 6 -> { first = false; front(m, t, dur, len, p); } case 10 -> lance(m, t, dur, len); case 11 -> sphere(m, t, dur, len); case 12 -> jab(m, t, dur, len); case 13 -> snap(m, t, dur, len); case 14 -> step(m, t, dur, len); default -> hail(m, t, dur, len); } pour(m, t); return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) { if (spell != 17) return false; eyes(m, 0); waiting = 0; drag(0, 0); layers(m); typhoon(m, WIND_UP + t, WIND_UP, dur, p); pour(m, t); return true; }

    // ------------------------------------------------------------------ small parts
    /** The game draws picture by picture, in the order they first come: this fixes the order, so that the light of a cloud always lies on its dark. */
    private static void layers(MagicMesh m) { m.streak(SOFT, false, 0, 0.05f, 0, 0.01f, 0.01f, 0, 0.01f, 0x0C000000, 0x0C000000); m.streak(FLAME, false, 0, 0.05f, 0, 0.01f, 0.01f, 0, 0.01f, 0x0C000000, 0x0C000000); m.streak(STREAK, false, 0, 0.05f, 0, 0.01f, 0.01f, 0, 0.01f, 0x0C000000, 0x0C000000); m.streak(CLOUD, false, 0, 0.05f, 0, 0.01f, 0.01f, 0, 0.01f, 0x0C000000, 0x0C000000); }
    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
    /** What stands right before the eye lets go. */
    private static float near(MagicMesh m, float x, float y, float z) { return clamp((len(m.eye(0) - x, m.eye(1) - y, m.eye(2) - z) - 1.6f) * 0.30f); }
    private static void clod(MagicMesh m, float x, float y, float z, float s, float a, int i) { int j = 1 + i % 5; PaintFigure.bend(j, a, a * 0.7f + i, a * 0.4f); TURF.part(m, j, x, y, z, s / 16); }
    /** Six steps from black to white. */
    private static int tone(float l) { l = clamp(l) * 5; return l < 1 ? blend(INK, NIGHT, l) : l < 2 ? blend(NIGHT, SLATE, l - 1) : l < 3 ? blend(SLATE, STEEL, l - 2) : l < 4 ? blend(STEEL, FOG, l - 3) : blend(FOG, RAIN, l - 4); }

    /** The heads of a cloud wait here and are drawn from the far one to the near one, so that they lie on each other like painted ones. */
    private static final int HEADS = 420; private static final float[] HX = new float[HEADS], HY = new float[HEADS], HZ = new float[HEADS], HS = new float[HEADS], HL = new float[HEADS], HA = new float[HEADS], HD = new float[HEADS], HW = new float[HEADS]; private static final int[] HI = new int[HEADS], ORDER = new int[HEADS]; private static int waiting;
    private static float dragX, dragZ;                                             // where the wind drags the heads that come now; 0, 0 = still air
    private static void drag(float x, float z) { dragX = x; dragZ = z; }
    /** One head of the cloud. l = how much of the sun it gets: 0 belly, 0.6 the lit top, more = lightning inside it. */
    private static void head(MagicMesh m, float x, float y, float z, float s, float l, float on, int i, float t) {
        on *= near(m, x, y, z); if (on < 0.03f || s < 0.03f || waiting >= HEADS) return; int n = waiting++; float ex = m.eye(0) - x, ey = m.eye(1) - y, ez = m.eye(2) - z, d = Math.max(0.1f, len(ex, ey, ez));
        HX[n] = x; HY[n] = y; HZ[n] = z; HS[n] = s * (1 + 0.05f * sin(t * 0.13f + i)); HL[n] = l; HA[n] = on; HD[n] = d - 0.35f * s; HI[n] = i; ORDER[n] = n; HW[n] = (ez * dragX - ex * dragZ) / d;
    }
    /** Lays the waiting heads down, 1 face each, and lets one of them flicker from inside now and then. */
    private static void pour(MagicMesh m, float t) {
        for (int i = 1; i < waiting; i++) { int o = ORDER[i], j = i - 1; while (j >= 0 && HD[ORDER[j]] < HD[o]) { ORDER[j + 1] = ORDER[j]; j--; } ORDER[j + 1] = o; }
        int beat = (int) (t / 7); float spark = Math.max(0, 1 - Math.abs(t - beat * 7 - 2.2f) / 1.4f) + 0.6f * Math.max(0, 1 - Math.abs(t - beat * 7 - 4.6f) / 0.9f), shut = 1.5f * waiting;
        for (int k = 0; k < waiting; k++) {
            int n = ORDER[k], i = HI[n]; float ex = m.eye(0) - HX[n], ey = m.eye(1) - HY[n], ez = m.eye(2) - HZ[n], w = Math.max(0.05f, len(ex, 0, ez)), rx = ez / w, rz = -ex / w, d = len(ex, ey, ez), ux = -ex / d * ey / w, uy = w / d, uz = -ez / d * ey / w, s = HS[n] * 1.75f; boolean blown = Math.abs(HW[n]) > 0.3f && rnd(i, 82) < 0.62f, over = blown ? HW[n] < 0 : rx * 0.6f - rz * 0.8f > 0; float g = 0.30f * (rnd(i, 80) - 0.5f) + 0.05f * sin(t * 0.05f + i), c = cos(g), q = sin(g), wide = blown ? 1.35f : 1.12f;
            int lit = blend(0xFF1C2737, 0xFF7C93AD, clamp(0.10f + Math.min(HL[n], 0.62f) * 1.30f)); cell(m, (int) (rnd(i, 81) * 4) & 3, blown ? 1 : 0, 1, 1, HX[n], HY[n], HZ[n], (rx * c + ux * q) * s * wide, uy * q * s * wide, (rz * c + uz * q) * s * wide, (ux * c - rx * q) * s, uy * c * s, (uz * c - rz * q) * s, over, there(lit, HA[n]), there(blend(lit, 0xFF121924, 0.55f), HA[n]));
            float in = 0.55f * clamp((HL[n] - 0.70f) * 2) + 0.75f * spark * (rnd(i + 131 * beat, 83) * shut < 5 ? 1 : 0); if (in > 0.02f) m.sprite(SOFT, true, HX[n], HY[n] - 0.1f * HS[n], HZ[n], HS[n] * 1.5f, 0, alpha(GLOW, 0.55f * Math.min(1, in) * HA[n]));
        }
        waiting = 0; drag(0, 0);
    }
    private static final float[] FACE = new float[20]; private static final int[] FOUR = new int[4];
    /** One picture of the sheet, col and row, w by h cells: middle, half its width (ax..), half its height (bx..), mirrored or not, colour above and below. */
    private static void cell(MagicMesh m, int col, int row, int w, int h, float x, float y, float z, float ax, float ay, float az, float bx, float by, float bz, boolean over, int above, int below) {
        float u0 = (col + 0.01f) / 4, u1 = (col + w - 0.01f) / 4, v0 = (row + 0.01f) / 4, v1 = (row + h - 0.01f) / 4; if (over) { float k = u0; u0 = u1; u1 = k; }
        corner(0, x - ax - bx, y - ay - by, z - az - bz, u0, v1, below); corner(1, x + ax - bx, y + ay - by, z + az - bz, u1, v1, below); corner(2, x + ax + bx, y + ay + by, z + az + bz, u1, v0, above); corner(3, x - ax + bx, y - ay + by, z - az + bz, u0, v0, above); m.face(SHEET, false, FACE, FOUR);
    }
    /** Going away, the sheet tears along its own dark parts: on 0..1 is laid over the part of the alpha where that is seen. */
    private static int there(int c, float on) { return (int) (255 * (on < 0.02f ? 0 : 0.25f + 0.75f * Math.min(1, on))) << 24 | c & 0xFFFFFF; }
    private static void corner(int k, float x, float y, float z, float u, float v, int c) { FACE[k * 5] = x; FACE[k * 5 + 1] = y; FACE[k * 5 + 2] = z; FACE[k * 5 + 3] = u; FACE[k * 5 + 4] = v; FOUR[k] = c; }
    /** A long torn rag of cloud from its thick head along d; it turns its side to you. */
    private static void rag(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, int which, int tint) {
        float ex = m.eye(0) - x, ey = m.eye(1) - y, ez = m.eye(2) - z, bx = dy * ez - dz * ey, by = dz * ex - dx * ez, bz = dx * ey - dy * ex, l = half / Math.max(0.01f, len(bx, by, bz)); if (by < 0) l = -l;
        cell(m, which % 2 * 2, 2, 2, 1, x + dx / 2, y + dy / 2, z + dz / 2, dx / 2, dy / 2, dz / 2, bx * l, by * l, bz * l, false, there(tint, (tint >>> 24) / 255f), there(tint, (tint >>> 24) / 255f));
    }
    /** Water that beats up from the ground at x, z: one upright picture. */
    private static void splash(MagicMesh m, float x, float y, float z, float wide, float high, boolean over, int tint) { float ex = m.eye(0) - x, ez = m.eye(2) - z, w = Math.max(0.05f, len(ex, 0, ez)); cell(m, 1, 3, 1, 1, x, y + high, z, ez / w * wide, 0, -ex / w * wide, 0, high, 0, over, there(tint, (tint >>> 24) / 255f), there(tint, (tint >>> 24) / 255f)); }

    /** Where a blow of rain and wind lands: torn cloud flung out to all sides, spray over it, dark in the middle. {@code u} = ticks since. */
    private static void smash(MagicMesh m, float x, float y, float u, float last, float big, int seed) {
        float q = u / last; if (q <= 0 || q >= 1) return; float run = ease(q * 1.6f), on = 1 - smooth((q - 0.35f) / 0.65f);
        for (int i = 0; i < 16; i++) { boolean in = i > 9; float a = i * TAU / (in ? 6 : 10) + 0.5f * rnd(i, seed), h = big * (in ? 0.34f : 0.52f) * (0.35f + 0.65f * run) * (0.75f + 0.5f * rnd(i, seed + 1)), w = h * 0.95f, r = h * 0.9f + big * (in ? 0.05f : 0.22f) * run, Y = y + r * sin(a); if (Y > DOWN) cell(m, 1, 3, 1, 1, x - (in ? 0.35f : 0.1f), Y, r * cos(a), 0, w * cos(a), -w * sin(a), -0.35f * h, h * sin(a), h * cos(a), (i & 1) == 0, there(blend(STEEL, WHITE, in ? 0.9f : 0.25f + 0.6f * rnd(i, seed + 4)), on), there(blend(NIGHT, STEEL, in ? 1 : rnd(i, seed + 3)), on)); }
        for (int i = 0, c = m.some(70, 30); i < c; i++) { float a = i * 2.39996f, r = big * (0.3f + 1.5f * run * rnd(i, seed + 5)), Y = y + r * sin(a) - 0.4f * big * q * q; if (Y > DOWN) m.streak(SOFT, false, x, Y, r * cos(a), -0.1f, 0.35f * big * sin(a) * (1 - q), 0.35f * big * cos(a) * (1 - q), 0.02f + 0.03f * rnd(i, seed + 6), alpha(i % 3 == 0 ? RAIN : WHITE, on), alpha(FOG, 0)); }
    }

    // ------------------------------------------------------------------ Downburst
    private static final float HIT = 4, SIDE = 0.95f;                             // SIDE: the way the shelf stretches and the wind leans the rain
    /** The three curtains of rain: where each stands (along, across), how long and how thick it is, when it starts to fall and when it runs dry. */
    private static final float[][] VEILS = {{0.15f, 0.1f, 1.45f, 0.95f, 0, 0.35f}, {-2.0f, -0.5f, 0.50f, 0.42f, 0.5f, 0.10f}, {2.25f, 0.55f, 0.70f, 0.34f, 0.9f, 0.22f}};
    private static float vx, vz;
    /** A place on veil k: angle a round it, y high. The wind leans it, more the higher; at the ground it spreads. */
    private static void veil(int k, float a, float y, float top, float k0, float wide) {
        float[] v = VEILS[k]; float up = y / top, fl = 1 + 0.9f * (float) Math.pow(clamp(1 - y / (1.6f * k0)), 2), rag = 1 + 0.10f * sin(a * 3 + k) + 0.07f * sin(a * 7 + 2 * k), l = (v[0] - 1.9f * up * up + v[2] * (0.8f + 0.45f * up) * cos(a) * rag * fl * wide) * k0, w = (v[1] + v[3] * (0.8f + 0.45f * up) * sin(a) * rag * fl * wide) * k0;
        vx = l * cos(SIDE) - w * sin(SIDE); vz = l * sin(SIDE) + w * cos(SIDE);
    }
    private static void downburst(MagicMesh m, float t, float dur, float r) {
        float u = t - HIT, k = r / 5, top = 6.0f * k, end = clamp((t - dur * 0.46f) / (dur * 0.46f)), spread = u < 0 ? 0 : ease(u / 11), last = smooth((end - 0.35f) / 0.6f);
        ground(m, t, u, dur, r, k, spread);
        shelf(m, t, k, top, smooth(end * 1.25f));
        for (int c = 0; c < 3; c++) {
            float[] v = VEILS[c]; float fall = clamp((t - 1.6f - v[4]) / (HIT - 1.6f)), foot = (top - 0.4f) * (1 - fall * fall), dry = smooth((end - v[5]) / 0.55f), head = mix(top - 0.1f, 0.3f, dry); if (fall <= 0 || dry >= 1) continue; int n = m.some(c == 0 ? 26 : 16, 10);
            for (int pass = 0; pass < 2; pass++) {
                for (int j = 0; j < 7; j++) for (int i = 0; i <= n; i++) {
                    float f = j / 6f, a = i % n * TAU / n, y = Math.max(0.03f, mix(head, foot, f)); veil(c, a, y, top, k, 1 - 0.3f * dry); float ca = cos(a + SIDE), sa = sin(a + SIDE), ex = m.eye(0) - vx, ez = m.eye(2) - vz, see = (ca * ex + sa * ez) / Math.max(0.1f, (float) Math.sqrt(ex * ex + ez * ez)), flute = 0.5f + 0.25f * sin(a * 5 + 1.3f * sin(a * 3) + c) + 0.25f * sin(a * 9 + j * 0.3f - t * 0.2f);
                    float e = (c == 0 ? 1 : 0.86f) * (1 - dry) * clamp(0.05f + 1.7f * see) * near(m, vx, y, vz) * (j == 0 ? 0.3f : j == 6 && fall < 1 ? 0 : 1);
                    m.node(vx, y, vz, pass == 0 ? 0.5f : i * 3f / n + c * 0.3f, pass == 0 ? 0.5f : y * 0.17f / k + t * 0.34f, pass == 0 ? alpha(tone(0.05f + 0.40f * flute * flute + (c == 0 ? 0 : 0.10f)), e * 0.93f) : alpha(blend(FOG, RAIN, flute), e * 0.42f));
                }
                m.net(pass == 0 ? SOFT : SMOKE, false, n + 1);
            }
        }
        if (u > 0) { skew = 0.42f; foot(m, t, u, k, 2.0f * k, (1.8f + 3.7f * spread) * k, smooth(u / 3.5f) * (1 - 0.55f * last) * k, last); skew = 0; }
        rain(m, t, u, k, top, end, spread);
    }
    /** A low flat shelf of cloud, three times as wide as the rain under it, torn at the rim and drawn out to one side. It runs dry from its thin end. */
    private static void shelf(MagicMesh m, float t, float k, float top, float gone) {
        drag(cos(SIDE), sin(SIDE)); float grow = ease(t / 2.6f), flash = Math.max(0, Math.max(1 - Math.abs(t - 2.6f) / 1.6f, 1 - Math.abs(t - 8.4f) / 1.3f)); int n = 30;
        for (int j = 0; j < 4; j++) for (int i = 0; i <= n; i++) {                 // its flat belly
            float a = i % n * TAU / n, q = j / 3f; edge(a, q * 0.92f * grow, k); float in = flash * smooth(1 - len(vx - 1.5f, 0, vz) / 3.5f); m.node(vx, top - 0.05f + 0.25f * q * q, vz, 0.5f, 0.5f, alpha(blend(blend(INK, NIGHT, 1 - q), blend(GLOW, WHITE, 0.5f), 0.7f * in), (1 - smooth(gone * 3)) * near(m, vx, top, vz) * (j == 3 ? 0 : 1)));
        }
        m.net(SOFT, false, n + 1);
        for (int i = 0, c = m.some(112, 40); i < c; i++) {
            float a = i * 2.39996f, q = (float) Math.sqrt((i + 0.5f) / c); edge(a, q * grow, k); float x = vx, z = vz, s = (0.55f + 1.25f * rnd(i, 200) * rnd(i, 204)) * (1.25f - 0.33f * q) * k * grow, up = (0.30f + 0.75f * rnd(i, 201) * (1 - q * q)) * k, wait = rnd(i, 202) * 0.5f + 0.35f * (1 - q), fall = clamp(gone * 1.9f - wait); if (fall >= 1) continue;
            float in = flash * smooth(1 - len(x - 1.5f, 0, z) / 3.5f); head(m, x + 0.4f * fall, top + up - 1.8f * k * fall * fall, z, s * (1 + 0.3f * fall), 0.12f + 0.42f * up / k + 0.12f * rnd(i, 203) + 0.45f * in, 1 - smooth(fall), i + 300, t);
        }
        for (int i = 0, c = m.some(16, 8); i < c; i++) {                          // rags that hang from it, level and torn by the wind
            float a = i * 2.39996f + 1, q = 0.45f + 0.55f * rnd(i, 205); edge(a, q * grow, k); float s = (0.7f + 0.8f * rnd(i, 206)) * k, y = top - (0.15f + 0.45f * rnd(i, 207)) * k, on = (1 - smooth(gone * 2)) * near(m, vx, y, vz); m.point(vx - s * cos(SIDE), y + 0.1f, vz - s * sin(SIDE), 0.05f, alpha(NIGHT, 0)); m.point(vx, y, vz, 0.42f * k, alpha(blend(INK, NIGHT, 0.6f), on)); m.point(vx + s * cos(SIDE), y - 0.12f, vz + s * sin(SIDE), 0.10f, alpha(SLATE, 0)); m.ribbon(SMOKE, false, 1, i * 0.3f);
        }
    }
    /** The outline of the shelf at angle a, q of the way out. */
    private static void edge(float a, float q, float k) {
        float c = cos(a), rag = 1 + 0.13f * sin(a * 3 + 1) + 0.10f * sin(a * 5 + 2.4f) + 0.07f * sin(a * 9), l = q * k * rag * (c > 0 ? 9.4f : 7.0f) * c - 0.6f * k, w = q * k * rag * (3.9f - 1.3f * Math.max(0, c)) * sin(a); vx = l * cos(SIDE) - w * sin(SIDE); vz = l * sin(SIDE) + w * cos(SIDE);
    }
    /** A place on the rain foot: f 0 at the shaft, out flat over the ground, up and curled back at 1. Left in q. Its crest is ragged, no two places are as high. */
    private static final float[] q = new float[3]; private static float side = 1, skew; private static boolean masked;
    private static void curl(float a, float f, float t, float thick, float roll, float high) {
        if (skew > 0) { float to = cos(a - SIDE - 0.4f); roll *= 1 + skew * to + 0.10f * sin(a * 3); thick *= 1 + 0.3f * to; high *= 1 + 0.45f * to; } float rag = 0.62f + 0.22f * sin(a * 5 + 1.7f) + 0.16f * sin(a * 11 - t * 0.2f) + 0.10f * sin(a * 17 + t * 0.3f), c = high * rag, g = Math.max(0, f - 0.4f) / 0.6f, b = -PI / 2 + (1.2f + 2.6f * rag) * g, w = roll * (0.95f + 0.09f * sin(a * 4 + 2) + 0.05f * sin(a * 9)), r = f < 0.4f ? mix(thick * 0.85f, w, f / 0.4f) : w + side * 1.2f * c * cos(b);
        q[0] = r * cos(a); q[1] = f < 0.4f ? 0.05f + 0.10f * f : 0.09f + c * (1 + sin(b)); q[2] = r * sin(a);
    }
    /** The rain foot: the water has nowhere to go, shoots out flat, turns up at the end and curls back over itself as spray. */
    private static void foot(MagicMesh m, float t, float u, float k, float thick, float roll, float curl, float last) {
        int n = m.some(44, 20); float on = smooth(u / 1.2f) * (1 - smooth((last - 0.3f) / 0.7f)), high = 0.95f * curl * (1 - 0.8f * smooth((last - 0.2f) / 0.7f));
        for (int pass = 0; pass < 2; pass++) {
            for (int j = 0; j <= 7; j++) for (int i = 0; i <= n; i++) {
                float f = j / 7f, a = i % n * TAU / n; curl(a, f, t, thick, roll, high); float l = f < 0.4f ? 0.16f + 0.2f * f : 0.24f + 0.55f * (f - 0.4f) + 0.10f * sin(a * 7), e = on * near(m, q[0], q[1], q[2]) * (masked ? open(m, q[0], q[1], q[2]) : 1) * (j == 7 ? 0 : j == 6 ? 0.55f : 1);
                m.node(q[0], q[1], q[2], pass == 0 ? 0.5f : i * 9f / n, pass == 0 ? 0.5f : f * 1.6f - t * 0.16f, pass == 0 ? alpha(tone(l), e * 0.80f) : alpha(f < 0.55f ? blend(SLATE, FOG, f / 0.55f) : blend(FOG, RAIN, (f - 0.55f) / 0.6f), e * (0.45f + 0.55f * f)));
            }
            m.net(pass == 0 ? SOFT : FLAME, false, n + 1);
        }
        for (int i = 0, c = m.some(masked ? 90 : 170, 50); i < c; i++) {                         // fine drops that run along it and fly on from the crest
            float life = frac(t * (0.10f + 0.06f * rnd(i, 95)) + rnd(i, 96)), a = i * 2.39996f, f = 0.15f + 0.85f * life, g = high * (0.85f + 0.7f * rnd(i, 97)), e = on * smooth(life * 6) * (1 - smooth((life - 0.8f) / 0.2f)); curl(a, f, t, thick, roll, g); float x = q[0], y = q[1], z = q[2]; curl(a, Math.max(0, f - 0.13f), t, thick, roll, g);
            m.streak(SOFT, false, q[0], q[1], q[2], x - q[0], y - q[1], z - q[2], 0.018f + 0.035f * rnd(i, 98), alpha(FOG, 0.1f * e), alpha(i % 4 == 0 ? NIGHT : i % 4 == 1 ? FOG : WHITE, e * near(m, x, y, z) * (masked ? open(m, x, y, z) : 1)));
        }
        if (!masked) for (int i = 0, c = m.some(40, 16); i < c; i++) {                          // spray that hangs over it
            float a = i * 2.39996f + 0.7f, w = roll * (0.85f + 0.32f * rnd(i, 99)), y = (0.5f + 1.1f * rnd(i, 100)) * curl + 0.25f, s0 = (0.55f + 0.7f * rnd(i, 101)) * k; m.sprite(SMOKE, false, w * cos(a), Math.max(y, 0.55f * s0), w * sin(a), s0, i + 0.04f * t, alpha(i % 2 == 0 ? STEEL : FOG, 0.45f * smooth(u / 2) * on * near(m, w * cos(a), y, w * sin(a))));
        }
    }
    /** Heavy drops: long strokes that fall in the veils, hit the ground and run outwards. */
    private static void rain(MagicMesh m, float t, float u, float k, float top, float end, float spread) {
        for (int i = 0, n = m.some(215, 70); i < n; i++) {
            int c = i % 5 < 3 ? 0 : i % 5 - 2; float[] v = VEILS[c]; float dry = smooth((end - v[5]) / 0.55f), fall = clamp((t - 1.6f - v[4]) / (HIT - 1.6f)), head = mix(top, 0.3f, dry), life = frac(t * 0.21f + rnd(i, 50)), y = head * (1 - life * 1.1f), a = TAU * rnd(i, 51), h = Math.min((0.9f + 1.5f * rnd(i, 55)) * k, head - Math.max(0.05f, y)); if (h <= 0 || fall < 1 && y < top * (1 - fall * fall)) continue;
            y = Math.max(0.05f, y); float w = 0.75f + 0.75f * rnd(i, 53); veil(c, a, y, top, k, w); float x = vx, z = vz; veil(c, a, y + h, top, k, w); float e = (1 - dry) * smooth(life * 8) * near(m, x, y, z);
            m.streak(SOFT, false, x, y, z, vx - x, h, vz - z, 0.024f + 0.032f * rnd(i, 56), alpha(i % 4 == 0 ? WHITE : i % 7 == 1 ? NIGHT : RAIN, e), alpha(FOG, e * 0.1f));
        }
        float last = smooth((end - 0.35f) / 0.6f), thick = 2 * k, roll = (1.8f + 3.7f * spread) * k;
        if (u > 0) for (int i = 0, n = m.some(90, 30); i < n; i++) {               // thrown out flat along the ground
            float life = frac(t * 0.17f + rnd(i, 60)), a = TAU * rnd(i, 61), q = mix(thick, roll * 1.25f, ease(life)) * (1 + 0.42f * cos(a - SIDE - 0.4f)), y = 0.12f + (0.3f + 1.7f * rnd(i, 62)) * 4 * life * (1 - life) * 0.55f, l = 0.5f + 0.9f * rnd(i, 63), on = (1 - last) * smooth(life * 7) * (1 - smooth((life - 0.7f) / 0.3f)) * near(m, q * cos(a), y, q * sin(a));
            m.streak(SOFT, false, q * cos(a), y, q * sin(a), -l * cos(a), -0.10f * l, -l * sin(a), 0.03f, alpha(i % 3 == 0 ? WHITE : RAIN, on), alpha(FOG, 0));
        }
    }
    /** The place it hits: pressed dark and wet, turf and grass thrown outwards, a white rim for two ticks. */
    private static void ground(MagicMesh m, float t, float u, float dur, float r, float k, float spread) {
        float shade = smooth(t / 3) * (1 - smooth((t - dur * 0.72f) / (dur * 0.27f))), wet = (u < 0 ? 0.55f + 0.1f * t : 0.9f + 0.45f * spread) * r;
        for (int j = 0; j < 4; j++) for (int i = 0; i <= 24; i++) { float a = i % 24 * TAU / 24, q = j / 3f * wet * (1 + 0.10f * sin(a * 5 + 1) + 0.06f * sin(a * 9)); m.node(q * cos(a), 0.015f, q * sin(a), 0.5f, 0.5f, alpha(j == 2 ? blend(INK, SOIL, 0.5f) : INK, shade * (j == 0 ? 0.85f : j == 1 ? 0.8f : j == 2 ? 0.55f : 0))); }
        m.net(SOFT, false, 25);
        if (u <= 0) return; float on = 1 - smooth((t - dur * 0.7f) / (dur * 0.28f));
        for (int i = 0, n = m.some(16, 7); i < n; i++) { float a = TAU * (i + 0.6f * rnd(i, 70)) / n, v = 0.30f + 0.26f * rnd(i, 71), x = (1.4f + v * u) * k, y = 0.1f + (0.30f + 0.32f * rnd(i, 72)) * u - 0.040f * u * u; if (y > -0.2f) clod(m, x * cos(a), Math.max(0.05f, y), x * sin(a), (0.9f + 0.7f * rnd(i, 73)) * on, u * 0.5f + i, i); }
        float flash = 1 - clamp(u / 3); if (flash > 0) { float q = (1.8f + 1.5f * u) * k; for (int i = 0; i <= 28; i++) { float a = TAU * i / 28; m.point(q * cos(a), 0.10f + 0.05f * sin(a * 6), q * sin(a), 0.10f + 0.10f * flash, alpha(WHITE, flash)); } m.ribbon(SOFT, false, 1, 0); }
    }

    // ------------------------------------------------------------------ Eye of the Storm
    private static final int COLUMNS = 29, ROWS = 6; private static final float FULL = 11;
    private static float wallR, wallY, wallUp, wallOut;
    /** The eyewall stands like the seats of a round theatre: v 0 at its foot, 1 at its rim, wider the higher, in three ledges. */
    private static void wall(float v, float r) { float step = frac(v * 3 + 0.02f); wallR = (r * (0.86f + 0.50f * v * (float) Math.sqrt(v)) + 0.42f * step * step) * wallOut; wallY = (r * 0.90f * v - 0.16f * step) * wallUp; }
    /** On your side of it the wall stays low, so that you see who stands in the middle. In the eyes of the caster it opens as wide as the view: below the horizon the skirt, above it the rim. */
    private static float open(MagicMesh m, float x, float y, float z) {
        if (first) return Math.max(1 - smooth((y - 0.3f) / 0.7f), smooth((y - 2.9f) / 1.1f));
        float ex = m.eye(0), ez = m.eye(2), d = (float) Math.sqrt(ex * ex + ez * ez), q = (float) Math.sqrt(x * x + z * z); if (d < 3) return 1; float side = (x * ex + z * ez) / Math.max(0.1f, d * q); float o = 1 - smooth((side - 0.30f) / 0.35f) * smooth((y - 0.2f) / 0.6f); return o < 0.2f ? 0 : o * o;
    }
    private static void eye(MagicMesh m, float t, float dur, float r) {
        eyes(m, 0); float end = clamp((t - (dur - 15)) / 14), up = smooth((t - 1.5f) / 9.5f), pulse = t < 3 ? 1 : frac(t / 10) * 10, spin = 0.020f * t + 1.4f * (1 - ease(t / 12)), beat = t > 9 && end <= 0 ? 1 - ease(pulse / 6) : 0; int hitNo = (int) (t / 10);
        wallUp = up * (1 - 0.86f * end * end) * (1 + 0.05f * beat); wallOut = (1 + 0.55f * (1 - ease(t / 10))) * (1 + 0.30f * smooth(end)); float on = smooth(t / 2) * (1 - smooth((end - 0.62f) / 0.38f)), spark = TAU * rnd(hitNo, 110), lit = clamp(beat * 1.2f - 0.1f);
        // the floor: wet and dark under the wall, untouched in the middle
        for (int j = 0; j < 5; j++) for (int i = 0; i <= 28; i++) { float a = i % 28 * TAU / 28, q = r * wallOut * (j == 0 ? 0.42f : j == 1 ? 0.70f : j == 2 ? 0.92f : j == 3 ? 1.12f : 1.35f) * (1 + 0.05f * sin(a * 5)); m.node(q * cos(a), 0.015f, q * sin(a), 0.5f, 0.5f, alpha(INK, on * (j == 1 ? 0.55f : j == 2 ? 0.85f : j == 3 ? 0.7f : 0))); }
        m.net(SOFT, false, 29);
        // its body: three ledges of cloud drawn smooth by the turning, dark under each lip
        int n = m.some(40, 20);
        {
            for (int j = 0; j < 10; j++) for (int i = 0; i <= n; i++) {
                float a = i % n * TAU / n, v = j / 9f * 0.97f, f = frac(v * 3 + 0.02f); wall(v, r); float x = (wallR + 0.25f) * cos(a), z = (wallR + 0.25f) * sin(a), rag = 0.14f * sin(a * 7 + spin * 7) + 0.09f * sin(a * 13 - spin * 5), in = lit * smooth(1 - 1.3f * Math.abs(sin((a - spark) * 0.5f))), l = 0.05f + 0.22f * f + 0.10f * v + 0.08f * (cos(a) * 0.5f - sin(a) * 0.85f), e = on * open(m, x, wallY, z); if (!first) in *= open(m, x, 2, z);
                m.node(x, Math.max(0.02f, wallY + rag * v), z, 0.5f, 0.5f, alpha(in > 0.02f ? blend(tone(l), blend(GLOW, WHITE, in * 0.6f), in * 0.6f) : tone(l), e * (j == 9 ? 0 : 1)));
            }
            m.net(SOFT, false, n + 1);
        }
        // the heads of the cloud roll round on every lip, the far side first
        float back = (float) Math.atan2(-m.eye(2), -m.eye(0)), gap = TAU / COLUMNS; int near0 = Math.round((back - spin) / gap);
        for (int i = 0; i < COLUMNS; i++) for (int j = 0; j < ROWS; j++) {
            int c = Math.floorMod(near0 + ((i & 1) == 0 ? -i / 2 : (i + 1) / 2), COLUMNS), id = c * 7 + j * 31; float big = rnd(id, 114), a = (c + 0.5f * (j & 1) + 0.9f * (rnd(id, 111) - 0.5f)) * gap + spin * (1 + 0.10f * (j / 2)), v = (j / 2 + (j % 2 == 0 ? 0.30f : 0.80f) + 0.18f * rnd(id, 112)) / 3; boolean lip = j % 2 == 1; wall(Math.min(v, 0.98f), r);
            float late = smooth((t - 0.9f * j - 2 * rnd(id, 113)) / 5), w = r * (lip ? 0.155f + 0.022f * j + 0.13f * big * big * big : 0.15f + 0.03f * big) * late * (1 - 0.3f * end), q = wallR + (lip ? -0.12f : 0.40f) + 0.10f * sin(t * 0.09f + id), x = q * cos(a), z = q * sin(a), y = Math.max(wallY + 0.1f, w * 0.75f), in = lit * smooth(1 - 1.5f * Math.abs(sin((a - spark) * 0.5f)));
            if (!first || y > 2.4f) head(m, x, y, z, w, (lip ? 0.22f + 0.05f * j : 0.07f + 0.055f * j) + 0.14f * rnd(id, 115) + 0.10f * (cos(a) * 0.5f - sin(a) * 0.85f) + 0.42f * in, on * open(m, x, y, z) * (1 - smooth((end - 0.35f - 0.2f * big) / 0.3f)), id, t);
        }
        curtain(m, t, r, on, spin, end, beat);
        // every half second the wall strikes inwards: the water leaps up along its foot; at the end it all comes down and runs outwards
        side = end > 0 ? 1 : -1; masked = true; if (end > 0) foot(m, t, end * 12, 0.9f, r * 0.95f, r * (0.95f + 0.50f * ease(end)), smooth(end * 2.5f) * 1.2f, clamp((end - 0.4f) / 0.6f)); else if (t > 10) foot(m, t, 0.4f + pulse, 0.55f, r * 1.0f, r * (0.92f - 0.10f * ease(pulse / 7)), (first ? 0.45f : 0.75f) * smooth(pulse / 2.5f), clamp((pulse - 2) / 7)); side = 1; masked = false;
        calm(m, t, r, on * (1 - end), beat);
    }
    /** Rain before the wall, driven sideways, in gusts. */
    private static void curtain(MagicMesh m, float t, float r, float on, float spin, float end, float beat) {
        for (int i = 0, n = m.some(240, 70); i < n; i++) {
            int g = i % 11; float life = frac(t * 0.13f + rnd(i, 120) * 0.5f + g / 11f), a = TAU * (g + 1.5f * rnd(i, 121)) / 11 + spin * 1.6f + 0.35f * life, v = 1 - life; wall(v, r); float q = wallR - 0.25f - 1.1f * rnd(i, 122) * rnd(i, 123), y = Math.max(0.05f, wallY), x = q * cos(a), z = q * sin(a), h = (0.9f + 1.5f * rnd(i, 124)) * Math.min(1, wallUp + 0.2f), e = on * smooth(life * 6) * (first ? 0.55f + 0.45f * open(m, x, y, z) : open(m, x, y, z)) * near(m, x, y, z);
            m.streak(SOFT, false, x, y, z, 0.30f * h * sin(a), h, -0.30f * h * cos(a), 0.036f + 0.040f * rnd(i, 125), alpha(i % 3 == 0 ? WHITE : i % 7 == 1 ? NIGHT : RAIN, e), alpha(FOG, 0.12f * e));
        }
    }
    /** The eye: still air, a pale shaft of day, and drops that hang there and climb. */
    private static void calm(MagicMesh m, float t, float r, float on, float beat) {
        float k = on * smooth((t - 8) / 8); if (k <= 0) return;
        if (!first) { for (int j = 0; j <= 3; j++) for (int i = 0; i <= 16; i++) { float a = i % 16 * TAU / 16, y = r * 1.1f * j / 3f, q = 0.95f + 0.30f * y, x = q * cos(a), z = q * sin(a), see = Math.abs(cos(a) * m.eye(0) + sin(a) * m.eye(2)) / Math.max(0.1f, (float) Math.sqrt(m.eye(0) * m.eye(0) + m.eye(2) * m.eye(2))); m.node(x, y + 0.02f, z, 0.5f, 0.5f, alpha(RAIN, 0.17f * k * see * (j == 0 || j == 3 ? 0 : 1))); } m.net(SOFT, true, 17); }
        for (int i = 0, n = m.some(34, 12); i < n; i++) { float life = frac(t * 0.012f + rnd(i, 140)), a = i * 2.39996f, q = r * (0.25f + 0.45f * rnd(i, 141)), y = 0.1f + 3.2f * life + 0.25f * beat, e = k * smooth(life * 8) * (1 - smooth((life - 0.7f) / 0.3f)); m.sprite(SOFT, false, q * cos(a), y, q * sin(a), 0.045f + 0.03f * rnd(i, 142), 0, alpha(i % 3 == 0 ? WHITE : FOG, e)); }
    }

    // ------------------------------------------------------------------ Kaiser Granvorka: Area Helix
    private static float hx, hy, hz, ball, wring, mid;
    /** A place on the winding: s 0 on the ground, 1 at the pole; w -1..1 across the band; the strand begins at a0. The lower edge of each turn slips under the one below it, like the peel of an orange. */
    private static void wind(float s, float w, float a0) {
        float foot = PI - (float) Math.acos(clamp(mid / ball)), g = mix(foot, 0.10f, s) - w * 0.155f * (1 - 0.45f * s * s), a = a0 + 2.15f * TAU * s, q = ball * (0.985f - 0.045f * w) * Math.max(0.02f, sin(Math.min(foot + 0.1f, g))) * wring; hx = q * cos(a); hz = q * sin(a); hy = Math.max(0.02f, mid + ball * (0.985f - 0.045f * w) * cos(g));
    }
    private static int silk(float l) { l = clamp(l) * 4; return l < 1 ? blend(PLUM, GRAPE, l) : l < 2 ? blend(GRAPE, VIOLET, l - 1) : l < 3 ? blend(VIOLET, LILAC, l - 2) : blend(LILAC, SILK, l - 3); }
    private static void helix(MagicMesh m, float t, float dur, float r) {
        float close = smooth((t - 2) / 12), end = clamp((t - (dur - 13)) / 12), beat = t < 14 ? 9 : frac(t / 20) * 20, spin = -(0.045f * t + 1.6f * ease(t / 14) + 5 * end * end), left = 1 - smooth((end - 0.55f) / 0.4f), heat = Math.max(0, 1 - beat / 6) * (end > 0 ? 0 : 1);
        ball = r * 1.02f; mid = 0.16f * r; wring = 1 - 0.93f * smooth(end * 1.15f); boolean in = len(m.eye(0), m.eye(1) - mid, m.eye(2)) < ball;
        floor(m, t, r, close, end, spin);
        spindle(m, t, r, close, end, spin, heat);
        Dome.glass(m, mid, ball, close, 0.35f * heat, 1 - smooth(end * 2.2f), VIOLET, in ? 0x142B1D47 : 0x4A2B1D47, SILK);
        // the winding itself: two broad bands of one great screw
        int n = m.some(48, 24);
        for (int k = 0; k < 2; k++) for (int pass = 0; pass < 2; pass++) {
            float a0 = k * PI + spin;
            for (int j = 0; j <= n; j++) for (int i = 0; i < 4; i++) {
                float s = j / (float) n, w = i == 0 ? -1 : i == 1 ? -0.1f : i == 2 ? 0.80f : 1; wind(s, w, a0); float ex = m.eye(0) - hx, ez = m.eye(2) - hz, ey = m.eye(1) - hy, d = Math.max(0.1f, len(ex, ey, ez)), see = (hx * ex + (hy - mid) * ey + hz * ez) / (ball * d);
                float run = clamp(1 - Math.abs(s - beat / 9) * 7) * (end > 0 ? 0 : 1), grown = smooth((close * 1.25f - s) * 6), l = (i == 0 ? 0.10f : i == 1 ? 0.34f : i == 2 ? 0.62f : 0.95f) + 0.10f * (hx * 0.5f - hz * 0.85f) / ball + 0.10f * sin(s * 40 - t * 0.5f) * (i < 3 ? 1 : 0) + (i > 1 ? 0.5f : 0.25f) * run, thin = in ? 0.30f + 0.4f * s : see > 0 ? 0.72f : 0.95f, e = grown * left * thin * near(m, hx, hy, hz) * smooth(s * 14 + 0.2f);
                m.node(hx, hy, hz, pass == 0 ? 0.5f : i / 3f, pass == 0 ? 0.5f : s * 7 - t * 0.05f, pass == 0 ? alpha(silk(l), e * (i == 0 ? 0.15f : i == 1 ? 0.85f : 1)) : alpha(blend(LILAC, SILK, run + 0.2f), e * (0.45f + 0.55f * run)));
            }
            m.net(pass == 0 ? SOFT : SMOKE, false, 4);
        }
        if (end > 0.5f) {                                                      // the knot gives: one gust along the ground
            float g = ease((end - 0.5f) * 2), fade = 1 - smooth((end - 0.75f) / 0.25f); for (int j = 0; j < 4; j++) for (int i = 0; i <= 32; i++) { float a = i % 32 * TAU / 32, rag = 1 + 0.06f * sin(a * 7) + 0.04f * sin(a * 13), q = (0.4f + r * 1.05f * g) * (0.62f + 0.13f * j) * rag; m.node(q * cos(a), 0.03f + (j == 2 ? 0.55f : j == 3 ? 0.10f : 0.12f) * (1 - g * 0.5f), q * sin(a), i * 6f / 32 + j * 0.2f, j * 0.33f, alpha(j == 2 ? SILK : j == 1 ? LILAC : VIOLET, j == 0 || j == 3 ? 0 : fade)); } m.net(FLAME, false, 33);
        }
    }
    /** The middle of the screw, where everything ends up: a dark throat, wide at the ground and at the pole, a fist thick in between. */
    private static void spindle(MagicMesh m, float t, float r, float close, float end, float spin, float heat) {
        float up = ease(t / 5), left = 1 - smooth((end - 0.7f) / 0.3f), high = (mid + ball * 0.96f) * up; int n = m.some(20, 12);
        for (int pass = 0; pass < 2; pass++) {
            for (int j = 0; j <= 8; j++) for (int i = 0; i <= n; i++) {
                float v = j / 8f, w = 2 * Math.abs(v - 0.42f), a = i % n * TAU / n, q = r * (0.045f + 0.22f * w * w * w + 0.015f * sin(v * 14 - t * 0.5f)) * (1 - 0.7f * end) * (1 + 0.25f * heat * (1 - w)), x = q * cos(a) + 0.12f * sin(v * 5 + t * 0.2f), z = q * sin(a) + 0.12f * cos(v * 4 + t * 0.17f), f = 0.5f + 0.5f * sin(a * 3 + v * 16 + spin * 5);
                m.node(x, 0.03f + high * v, z, pass == 0 ? 0.5f : i * 2f / n + v * 1.6f + spin * 0.6f, pass == 0 ? 0.5f : v * 2 - t * 0.05f, pass == 0 ? alpha(silk(0.02f + 0.50f * f * f + 0.25f * heat), left * near(m, x, high * v, z) * (j == 0 || j == 8 ? 0.1f : 0.96f)) : alpha(LILAC, left * near(m, x, high * v, z) * (j == 0 || j == 8 ? 0 : 0.55f + 0.4f * heat)));
            }
            m.net(pass == 0 ? SOFT : STREAK, false, n + 1);
        }
        int c0 = m.some(34, 18); for (int pass = 0; pass < 2; pass++) {              // the air inside runs together like water over a drain: one wide sheet that dips into the throat, ragged at its edge
            for (int j = 0; j <= 5; j++) for (int i = 0; i <= c0; i++) {
                float f = j / 5f, a = i % c0 * TAU / c0, rag = 1 + 0.10f * sin(a * 3 + 2) + 0.06f * sin(a * 7), q = r * (0.05f + 0.80f * f * rag) * wring * close, y = mid + r * (0.10f + 0.40f * (float) Math.sqrt(f)) + 0.10f * r * f * sin(a + spin * 0.7f), x = q * cos(a), z = q * sin(a), e = close * left * near(m, x, y, z) * (j == 5 ? 0 : j == 4 ? 0.7f : 1);
                m.node(x, y, z, pass == 0 ? 0.5f : i * 4f / c0 - (float) Math.sqrt(f) * 1.5f - spin * 1.4f, pass == 0 ? 0.5f : f * 0.9f + t * 0.03f, pass == 0 ? alpha(blend(PLUM, GRAPE, f), 0.62f * e) : alpha(blend(SILK, VIOLET, f), 0.95f * e));
            }
            m.net(pass == 0 ? SOFT : SMOKE, false, c0 + 1);
        }
        for (int i = 0, c = m.some(52, 20); i < c; i++) {                         // what it has torn off: grit, a little of his sage green in it
            float life = frac(t * (0.018f + 0.012f * rnd(i, 160)) + rnd(i, 161)), q = mix(ball * 0.92f, 0.4f, life * life) * wring, a = i * 2.39996f + spin * (1.2f + 2 * life), y = mix(0.15f + r * 0.8f * rnd(i, 162), mid + 0.36f * r, life), x = q * cos(a), z = q * sin(a), e = close * left * smooth(life * 8) * near(m, x, y, z), l = 0.35f + 0.5f * life; m.streak(SOFT, false, x, y, z, -l * sin(a), 0, l * cos(a), 0.03f + 0.035f * rnd(i, 163), alpha(LILAC, 0), alpha(i % 5 == 0 ? SAGE : i % 3 == 0 ? PLUM : SILK, e));
        }
    }
    /** The ground under it: dark, and combed into one great spiral. */
    private static void floor(MagicMesh m, float t, float r, float close, float end, float spin) {
        float on = close * (1 - smooth((end - 0.5f) / 0.5f)); int n = m.some(34, 18);
        for (int pass = 0; pass < 2; pass++) { for (int j = 0; j < 6; j++) for (int i = 0; i <= n; i++) { float a = i % n * TAU / n, q = r * (j == 5 ? 1.10f : 0.03f + 0.20f * j) * (1 + 0.02f * sin(a * 9) * j); m.node(q * cos(a), 0.015f + 0.01f * pass, q * sin(a), pass == 0 ? 0.5f : i * 5f / n - j * 0.42f - spin * 0.8f, pass == 0 ? 0.5f : j * 0.30f + t * 0.02f, pass == 0 ? alpha(j < 2 ? PLUM : blend(PLUM, SOIL, 0.25f), on * (j == 5 ? 0 : 0.80f - 0.05f * j)) : alpha(j < 3 ? LILAC : VIOLET, on * (j == 0 || j == 5 ? 0 : 0.55f))); } m.net(pass == 0 ? SOFT : STREAK, false, n + 1); }
    }

    // ------------------------------------------------------------------ Kaiser Granvorka: Vortex Shield
    /** Four round shields, each a whirl that stands upright, go round him; a low band of the same wind ties them together. r = how far out they stand. */
    private static void shield(MagicMesh m, float t, float dur, float r) {
        eyes(m, 0); float up = ease((t - 1) / 11), end = clamp((t - (dur - 12)) / 11), left = 1 - smooth((end - 0.6f) / 0.4f), spin = 0.030f * t - 2.2f * (1 - up) - 3 * end * end, out = r * (0.25f + 0.75f * up) * (1 - 0.80f * smooth(end)); int n = m.some(44, 22);
        for (int pass = 0; pass < 2; pass++) {                                    // the ground is swept round, and the band runs over it
            for (int j = 0; j < 4; j++) for (int i = 0; i <= n; i++) { float a = i % n * TAU / n, q = out * (j == 0 ? 0.70f : j == 1 ? 1.0f : j == 2 ? 1.22f : 1.55f) * (1 + 0.03f * sin(a * 7 + t * 0.1f)); m.node(q * cos(a), 0.016f + 0.01f * pass, q * sin(a), pass == 0 ? 0.5f : i * 6f / n - t * 0.05f - j * 0.2f, pass == 0 ? 0.5f : j * 0.3f, alpha(pass == 0 ? PLUM : LILAC, (j == 0 || j == 3 ? 0 : pass == 0 ? 0.75f : 0.55f) * up * left)); } m.net(pass == 0 ? SOFT : FLAME, false, n + 1);
            for (int j = 0; j < 4; j++) for (int i = 0; i <= n; i++) {
                float a = i % n * TAU / n, wave = 0.5f + 0.5f * cos((a - spin) * 4), y = 0.05f + (j == 0 ? 0 : j == 1 ? 0.45f : j == 2 ? 0.85f : 1.05f) * (0.55f + 0.75f * wave) * up * (1 - 0.7f * end), q = out * (0.98f + 0.10f * j * j / 3f + 0.03f * sin(a * 9 - t * 0.3f)), x = q * cos(a), z = q * sin(a), l = 0.12f + 0.22f * j + 0.12f * sin(a * 12 - t * 0.5f), e = up * left * near(m, x, y, z) * (j == 3 ? 0 : 1) * (0.35f + 0.65f * wave) * (first ? 0.5f : 0.9f);
                m.node(x, y, z, pass == 0 ? 0.5f : j / 3f, pass == 0 ? 0.5f : i * 8f / n - t * 0.10f, pass == 0 ? alpha(silk(l), e) : alpha(j > 1 ? SILK : LILAC, e * 0.8f));
            }
            m.net(pass == 0 ? SOFT : FLAME, false, n + 1);
        }
        float back = (float) Math.atan2(-m.eye(2), -m.eye(0)); int k0 = Math.round((back - spin) / (TAU / 4));
        for (int i = 0; i < 4; i++) { int k = k0 + (i == 0 ? 0 : i == 1 ? 1 : i == 2 ? -1 : 2); float grow = ease((t - 0.4f - 1.8f * Math.floorMod(k, 4)) / 7) * (1 - smooth(end * 1.2f)); whirl(m, k * TAU / 4 + spin, out * 1.06f, 1.62f, r * 0.50f * grow, t, Math.floorMod(k, 4), left); }
        for (int i = 0, c = m.some(46, 16); i < c; i++) { float life = frac(t * (0.03f + 0.02f * rnd(i, 210)) + rnd(i, 211)), a = i * 2.39996f + spin * 2.4f + life * 2, q = out * (1.0f + 0.30f * rnd(i, 212)), y = 0.2f + 3.0f * rnd(i, 213), x = q * cos(a), z = q * sin(a), l = 0.4f + 0.6f * rnd(i, 214), e = up * left * sin(PI * life) * near(m, x, y, z); m.streak(SOFT, false, x, y, z, -l * sin(a), 0.05f, l * cos(a), 0.02f + 0.025f * rnd(i, 215), alpha(LILAC, 0), alpha(i % 6 == 0 ? SAGE : i % 3 == 0 ? VIOLET : SILK, e)); }
    }
    /** One of them: a round dish that bulges outwards, dark in the eye, arms of wind that run into it, one hard bright rim. */
    private static void whirl(MagicMesh m, float a, float q, float y, float s, float t, int id, float on) {
        if (s < 0.05f) return; float turn = t * 0.30f + id * 1.7f, glint = Math.max(0, 1 - Math.abs(frac(t / 46 + id * 0.27f) * 46 - 5) / 5); int n = m.some(30, 18); y = Math.max(y, s * 1.02f) + 0.06f * sin(t * 0.09f + id * 2);
        for (int j = 0; j < 6; j++) for (int i = 0; i <= n; i++) {                // the dark body, torn at the rim
            float g = i % n * TAU / n, f = j == 0 ? 0.05f : j / 5f, arm = 0.5f + 0.5f * sin(g * 3 + 5.0f * f - turn * 2), rag = j == 5 ? 0.92f + 0.16f * arm : 1; place(a, q, y, s, f * rag, g); m.node(hx, hy, hz, 0.5f, 0.5f, alpha(silk(0.04f + 0.10f * f + 0.24f * arm * f), on * near(m, hx, hy, hz) * (j == 5 ? 0 : j == 4 ? 0.35f + 0.6f * arm : 1) * (first ? 0.12f : 0.96f)));
        }
        m.net(SOFT, false, n + 1);
        for (int k = 0; k < 7; k++) for (int p = 0; p < 2; p++) {                 // the wind itself: arms that run in from beyond the rim and wind up in the eye
            boolean main = k < 3; if (p == 1 && !main) continue; float g0 = k * TAU / 3 + (main ? 0 : 0.45f + 0.5f * (k / 3 - 1)) + turn * 0.67f, far = main ? 1.20f : 0.85f + 0.28f * rnd(k + 9 * id, 217), w0 = (main ? 0.27f : 0.07f) * s;
            for (int j = 0; j <= 13; j++) { float f = j / 13f, d = mix(far, 0.07f, ease(f) * 0.6f + 0.4f * f), g = g0 - 2.6f * (1 - d); place(a, q + 0.03f + 0.02f * p, y, s, d, g + (p == 1 ? 0.16f : 0)); m.point(hx, hy, hz, w0 * (p == 1 ? 0.30f : 1) * sin(PI * (0.04f + 0.80f * f)) * (0.35f + 0.65f * d), alpha(p == 1 ? blend(LILAC, WHITE, 0.55f + 0.4f * glint) : silk((main ? 0.52f : 0.80f) - 0.35f * f + 0.25f * glint), on * near(m, hx, hy, hz) * smooth(f * 5) * (first ? 0.45f : p == 1 ? 0.9f : 1))); }
            m.ribbon(p == 1 || !main ? SOFT : FLAME, false, p == 1 || !main ? 0.02f : 1.6f, p == 1 || !main ? 0.5f : k * 0.3f - t * 0.09f);
        }
    }
    /** A place on whirl a: d of the way from its eye to its rim, g round it. The eye is drawn in towards the caster like a funnel. */
    private static void place(float a, float q, float y, float s, float d, float g) { float b = q - 0.42f * s * (1 - smooth(d * 1.25f)) + 0.10f * s * d * d, h = d * s * cos(g); hx = b * cos(a) - h * sin(a); hz = b * sin(a) + h * cos(a); hy = Math.max(0.05f, y + d * s * sin(g)); }

    // ------------------------------------------------------------------ Storm Maelstrom
    /** The whole storm seen like from the sky, lying on the ground: three arms of thundercloud. They are raked into one black knot, and at tick 5 the knot throws everything out again. */
    private static void maelstrom(MagicMesh m, float t, float dur, float r) {
        float u = t - 5, in = smooth(t / 4.8f), out = u < 0 ? 0 : ease(u / 9), wide = u < 0 ? mix(0.95f, 0.17f, in * in * in) : mix(0.17f, 1.0f, out), spin = u < 0 ? 0.12f * t * t : 3.0f + 0.46f * u - 0.012f * u * u, end = clamp((t - dur * 0.56f) / (dur * 0.42f)), on = smooth(t / 0.9f), flash = clamp(1 - Math.abs(u - 0.5f) / 1.8f), left = 1 - smooth((end - 0.25f) / 0.55f); int n = m.some(48, 26); lookX = m.eye(0) / Math.max(0.1f, len(m.eye(0), 0, m.eye(2))); lookZ = m.eye(2) / Math.max(0.1f, len(m.eye(0), 0, m.eye(2)));
        for (int j = 0; j < 4; j++) for (int i = 0; i <= 24; i++) { float a = i % 24 * TAU / 24, q = r * j / 3f * (0.45f + 0.6f * wide); m.node(q * cos(a), 0.016f, q * sin(a), 0.5f, 0.5f, alpha(INK, on * left * (j == 3 ? 0 : 0.8f * (1 - 0.6f * j / 3f)))); } m.net(SOFT, false, 25);
        if (u > 0) { masked = true; foot(m, t, u, r / 5, r * 0.10f, r * (0.12f + 0.70f * out), smooth(u / 3) * 0.55f, smooth((end - 0.1f) / 0.7f)); masked = false; }
        for (int pass = 0; pass < 2; pass++) {                                    // the whirl: a deep funnel of dark cloud, three pale bands wound down into its eye
            for (int j = 0; j < 8; j++) for (int i = 0; i <= n; i++) {
                float a = i % n * TAU / n, f = j / 7f; bowl(a, f, r, wide, u, in, out, spin, end); float wind = 1.9f * (float) Math.log(f + 0.12f) * 1.5f, arm = 0.5f + 0.5f * sin(3 * (a - spin) + 3 * wind), l = 0.03f + 0.10f * f + 0.42f * arm * arm * arm + flash * 0.35f * (1 - f), side = (hx * m.eye(0) + hz * m.eye(2)) / Math.max(0.1f, len(m.eye(0), 0, m.eye(2)) * len(hx, 0, hz)), e = on * left * near(m, hx, hy, hz) * (j == 7 ? pass == 0 ? 0.55f : 0 : 1) * (u < 0 ? 1 : 1 - 0.35f * smooth(side));
                m.node(hx, hy, hz, pass == 0 ? 0.5f : (a - spin) * 6 / TAU + wind * 6 / TAU, pass == 0 ? 0.5f : f * 1.1f + t * 0.06f, pass == 0 ? alpha(tone(l), e) : alpha(blend(STEEL, RAIN, arm * arm), e * (0.10f + 0.62f * arm * arm) * smooth(f * 4) * (u < 0 ? smooth(side * 3 + 0.4f) : 1)));
            }
            m.net(pass == 0 ? SOFT : FLAME, false, n + 1);
        }
        for (int i = 0, c = m.some(140, 50); i < c; i++) {                        // broken cloud along its rim, heaped where an arm runs out, torn away between
            float a = i * 2.39996f, arm = 0.5f + 0.5f * sin(3 * (a - spin) + 0.8f), f = 1.02f - (u < 0 ? 0.30f : 0.13f) * rnd(i, 220) * (0.3f + arm), fall = clamp(end * 1.7f - 0.7f * rnd(i, 222)); if (fall >= 1) continue; bowl(a, f, r, wide, u, in, out, spin, end); float s = r * (0.055f + 0.080f * arm * (0.4f + 0.8f * rnd(i, 223))) * mix(0.7f, 1, wide) * (u < 0 ? 1 : 1 - 0.45f * smooth((hx * lookX + hz * lookZ) / (r * wide)));
            head(m, hx * (1 + 0.10f * fall), Math.max(0.5f * s, hy + (0.5f * rnd(i, 224) + 0.3f * arm) * r * 0.09f - 1.6f * fall), hz * (1 + 0.10f * fall), s * (1 + 0.4f * fall), 0.08f + 0.24f * rnd(i, 224) + 0.10f * arm, on * (1 - smooth(fall)), i + 500, t);
        }
        if (flash > 0) m.light(0, 1.2f, 0, 3.0f, GLOW, 0.45f * flash);
        for (int i = 0, c = m.some(110, 36); i < c; i++) {                        // rain: dragged down along the funnel, then flung off its rim
            float a = i * 2.39996f + spin * 1.2f, f = u < 0 ? 1 - frac(t * 0.2f + rnd(i, 231)) : 0.8f + 0.5f * frac(t * 0.14f + rnd(i, 231)), l = 0.7f + 1.0f * rnd(i, 232), o = u < 0 ? -0.3f : 0.6f; bowl(a, f, r, wide, u, in, out, spin, end); float e = on * left * near(m, hx, hy, hz); m.streak(SOFT, false, hx, Math.max(0.05f, hy + 0.3f), hz, l * (sin(a) - o * cos(a)), u < 0 ? 0.5f * l : -0.35f, l * (-cos(a) - o * sin(a)), 0.024f + 0.03f * rnd(i, 233), alpha(i % 3 == 0 ? WHITE : RAIN, e), alpha(FOG, 0));
        }
        if (u > 0) for (int i = 0, c = m.some(18, 8); i < c; i++) { float a = i * 2.39996f + 0.10f * u, v = 0.30f + 0.32f * rnd(i, 234), x = 1.6f + 1.5f * v * u, y = 0.2f + (0.44f + 0.36f * rnd(i, 235)) * u - 0.036f * u * u; if (y > -0.2f) clod(m, x * cos(a), Math.max(0.05f, y), x * sin(a), (1 + 0.8f * rnd(i, 236)) * left, u * 0.5f + i, i); }
    }
    private static float lookX, lookZ;
    /** A place on the whirl: f of the way from its eye to its rim. Before the hit it hangs overhead and its middle is dragged to the ground; at the hit it is one knot; then it stands open as a bowl with a torn rim. */
    private static void bowl(float a, float f, float r, float wide, float u, float in, float out, float spin, float end) {
        float rag = 1 + 0.10f * sin(3 * (a - spin)) + 0.05f * sin(a * 5 + 1) + 0.04f * sin(a * 11 - spin), q = r * (0.05f + 0.95f * (float) Math.pow(f, u < 0 ? 1.5f : 1.25f)) * wide * (f > 0.6f ? 1 + (rag - 1) * (f - 0.6f) / 0.4f : 1), y = u < 0 ? mix(5.6f * smooth((f + 1 - 1.7f * in) * 1.1f), 1.5f * f, in * in * in) : 5.0f * (0.30f + 0.70f * out) * f * (0.45f + 0.55f * f) * (rag * rag) * (1 - 0.85f * smooth(end));
        hx = q * cos(a); hz = q * sin(a); hy = Math.max(0.05f, u < 0 ? y : y * (1 - 0.72f * smooth((hx * lookX + hz * lookZ) / Math.max(0.1f, q) * 1.2f + 0.25f)));
    }

    // ------------------------------------------------------------------ Thunderhead Strike
    /** Where the finger of cloud hangs: v 0 at the deck, 1 on the foe. Crooked, not a line. */
    private static void finger(float v, float top) { hy = top * (1 - v); hx = -1.7f * (1 - v) * (1 - v) + 0.75f * sin(v * 6.0f + 0.6f) * (1 - v) * v * 2; hz = 1.1f * (1 - v) + 0.85f * sin(v * 7.4f + 2) * (1 - v) * v * 2; }
    /** The cloud strikes, not the lightning: out of a small black deck one crooked finger of cloud comes down on the foe; the light only shows in its joints and burns it hollow from below. */
    private static void strike(MagicMesh m, float t, float dur, float r) {
        float top = 7.6f, down = smooth((t - 0.6f) / 2.4f), u = t - 3, burn = clamp((u - 2.2f) / (dur - 6.5f)), end = clamp((t - dur * 0.62f) / (dur * 0.36f)), glow = u > -0.6f ? clamp(1 - Math.abs(u - 0.4f) / 1.8f) + 0.8f * clamp(1 - Math.abs(u - 2.6f) / 1.3f) : 0;
        if (u > 0) foot(m, t, u, 0.5f, 0.3f, 0.5f + 1.9f * ease(u / 6), 0.75f * smooth(u / 2), smooth(end));
        for (int i = 0, c = m.some(46, 20); i < c; i++) {                         // the deck
            float a = i * 2.39996f, q = (float) Math.sqrt((i + 0.5f) / c), rag = 1 + 0.2f * sin(a * 3 + 1), x = -1.7f + 3.6f * q * rag * cos(a), z = 1.1f + 2.5f * q * rag * sin(a), fall = clamp(end * 1.7f - 0.7f * rnd(i, 240)), s = (0.7f + 0.8f * rnd(i, 241)) * (1.2f - 0.5f * q) * ease(t / 1.6f); if (fall >= 1) continue; head(m, x, top + 0.75f * (1 - q) * rnd(i, 242) + 0.8f * fall, z, s, 0.08f + 0.20f * rnd(i, 243) + 0.35f * glow * (1 - q), 1 - smooth(fall), i + 700, t);
        }
        for (int p = 0; p < 2; p++) { if (glow <= 0.03f) break; for (int j = 0; j <= 14; j++) { float v = j / 14f; finger(v, top); m.point(hx, hy, hz, (p == 0 ? 0.95f : 0.26f) * (1.15f - 0.55f * v), alpha(p == 0 ? GLOW : WHITE, glow * (p == 0 ? 0.55f : 1) * smooth((v - burn) * 6 + 1))); } m.ribbon(SOFT, p == 0, 0.02f, 0.5f); }
        for (int i = 0, c = m.some(120, 44); i < c; i++) {                        // its joints: thick ones, with a gap the light comes through
            float v = (i + 0.5f) / c; if (v > down) break; finger(v, top); float joint = 0.62f + 0.22f * cos(v * 4.3f * TAU + 1.5f * sin(v * 7)) + 0.16f * sin(v * 23), a = i * 2.39996f, stray = i % 5 == 0 ? 1.9f : 1, q = (0.50f - 0.22f * v) * (0.55f + 0.75f * joint) * stray, s = (0.62f - 0.26f * v) * (0.55f + 0.55f * joint) * (0.6f + 0.8f * rnd(i, 250)) * (stray > 1 ? 0.55f : 1), gone = clamp((burn - (1 - v) * 0.75f) * 4), edge = v > down - 0.12f ? 0.7f : 1; if (gone >= 1) continue;
            head(m, hx + q * cos(a) + 0.5f * gone * cos(a), hy + 0.25f * gone, hz + q * sin(a) + 0.5f * gone * sin(a), s * edge * (1 + 0.5f * gone), 0.06f + 0.24f * rnd(i, 251) + 0.45f * glow * (1 - joint), 1 - smooth(gone), i + 800, t);
        }
        for (int i = 0, c = m.some(40, 14); i < c; i++) { float life = frac(t * 0.24f + rnd(i, 255)), a = i * 2.39996f, q = 0.4f + 2.6f * rnd(i, 256), x = -1.4f * (1 - life) + q * cos(a), z = 0.9f * (1 - life) + q * sin(a), y = top * (1 - life), h = 0.9f + 0.7f * rnd(i, 257), e = (1 - smooth(end)) * smooth(t / 2) * near(m, x, y, z); m.streak(SOFT, false, x, y, z, -0.18f * h, h, 0.12f * h, 0.022f + 0.02f * rnd(i, 258), alpha(i % 3 == 0 ? WHITE : RAIN, e), alpha(FOG, 0)); }
        if (u > 0) for (int i = 0, c = m.some(9, 5); i < c; i++) { float a = i * 2.39996f, v = 0.16f + 0.16f * rnd(i, 260), y = 0.2f + (0.36f + 0.2f * rnd(i, 261)) * u - 0.05f * u * u; if (y > -0.2f) clod(m, v * u * cos(a), Math.max(0.05f, y), v * u * sin(a), 0.9f * (1 - smooth(end)), u * 0.6f + i, i); }
    }

    // ------------------------------------------------------------------ Squall Front
    /** A shelf cloud on the move: one long roll that leans over its own foot, rain close behind it, grass and earth torn up before it. x runs forward, the ground is 1.48 under the hand. */
    private static void front(MagicMesh m, float t, float dur, float len, float p) {
        float g = -1.48f, go = clamp((t - 1.0f) / 12f), at = mix(3.1f, len, go * (1.3f - 0.3f * go)), end = clamp((t - 12.4f) / (dur - 12.8f)), up = ease((t - 0.2f) / 3.4f) * (1 - 0.45f * smooth(end)), on = 1 - smooth((end - 0.4f) / 0.6f), half = 3.3f * (0.5f + 0.5f * ease(t / 5)); int n = m.some(20, 12);
        for (int j = 0; j <= 4; j++) for (int i = -2; i <= 2; i++) { float x = mix(Math.max(0.6f, at - 6), at + 0.9f, j / 4f); m.node(x - 0.10f * i * i, g + 0.016f, i * half * 0.52f, 0.5f, 0.5f, alpha(INK, Math.abs(i) == 2 || j == 0 || j == 4 ? 0 : 0.8f * on * j / 3f)); } m.net(SOFT, false, 5);
        for (int pass = 0; pass < 2; pass++) {
            for (int j = 0; j <= 6; j++) for (int i = 0; i <= n; i++) {           // the body: from the lip that hangs before it over the top and down its back, where it tears off into rain
                float w = 2f * i / n - 1, f = j / 6f, tall = crest(w, t) * up, x = at - 1.1f * w * w + 0.75f - 2.1f * f * (0.6f + 0.4f * up), y = g + tall * (f < 0.35f ? 0.52f + 0.48f * sin(f / 0.35f * PI / 2) : mix(1, 0.0f, (f - 0.35f) / 0.65f)), z = w * half, e = on * near(m, x, y, z) * (i == 0 || i == n ? 0 : 1) * (1 - smooth(end * 1.6f)) * (j == 6 ? 0 : j == 5 ? 0.75f : j == 0 ? 0.3f : 1);
                m.node(x, y, z, pass == 0 ? 0.5f : w * 2.6f, pass == 0 ? 0.5f : f * 1.3f + t * 0.14f, pass == 0 ? alpha(tone(0.05f + 0.20f * sin(PI * f) + 0.16f * f), e) : alpha(blend(FOG, RAIN, f), 0.52f * f * e));
            }
            m.net(pass == 0 ? SOFT : FLAME, false, n + 1);
        }
        for (int i = 0, c = m.some(150, 56); i < c; i++) {                        // heads that roll up its back, over the top and down before it
            float w = 2 * frac(i * 0.618034f) - 1, b = frac(rnd(i, 270) + t * 0.05f), tall = crest(w, t) * up, x = at - 1.4f - 1.1f * w * w + 2.3f * smooth(b) * (0.5f + 0.5f * up), y = g + 0.2f + tall * (b < 0.6f ? 0.42f + 0.58f * sin(b / 0.6f * PI / 2) : 1 - 0.62f * (b - 0.6f) / 0.4f), s = (0.30f + 0.62f * rnd(i, 271) * rnd(i, 274)) * (0.6f + 0.4f * up) * (1.15f - 0.4f * Math.abs(w)), fall = clamp(end * 1.5f - 0.5f * rnd(i, 272)); if (fall >= 1) continue;
            head(m, x + 0.8f * fall, Math.max(g + 0.5f * s, y - 0.8f * fall), w * half * (0.97f + 0.08f * rnd(i, 275)), s * (1 + 0.3f * fall), 0.06f + 0.18f * smooth((y - g) / 2.8f) + 0.14f * rnd(i, 273), (1 - smooth(fall)) * sin(PI * clamp(0.10f + 0.80f * b)), i + 900, t);
        }
        for (int i = 0, c = m.some(170, 56); i < c; i++) {                        // the rain that comes with it: a dense slanting sheet at its back
            float life = frac(t * 0.17f + rnd(i, 280)), w = 2 * rnd(i, 282) - 1, x = at - 1.0f - 0.9f * w * w - 3.0f * rnd(i, 281) * rnd(i, 286) * go, z = w * half, y = g + crest(w, t) * 0.9f * up * (1 - life), h = 0.7f + 0.9f * rnd(i, 283), e = on * near(m, x, y, z) * smooth(life * 5) * smooth((x - 0.5f) / 1.2f); m.streak(SOFT, false, x, Math.max(g + 0.05f, y), z, -0.55f * h, 0.85f * h, 0, 0.03f + 0.035f * rnd(i, 284), alpha(i % 3 == 0 ? WHITE : i % 3 == 1 ? RAIN : FOG, e), alpha(STEEL, 0));
        }
        for (int back = 0; back < 2; back++) for (int pass = 0; pass < 2; pass++) { // its foot: water that shoots out low before it and behind it, a ragged torn edge
            for (int j = 0; j < 4; j++) for (int i = 0; i <= n; i++) { float w = 2f * i / n - 1, f = j / 3f, rag = 0.60f + 0.22f * sin(w * 7 + back * 2 + t * 0.4f) + 0.18f * sin(w * 17 - t * 0.6f), x = at - 1.1f * w * w - 0.6f + (back == 0 ? 1 : -1) * (0.4f + f * (0.5f + 1.5f * rag * rag)), y = g + 0.04f + sin(PI * 0.80f * f) * 0.50f * rag * up, z = w * half * 1.02f, e = on * near(m, x, y, z) * (i == 0 || i == n || j == 3 ? 0 : 1); m.node(x, y, z, pass == 0 ? 0.5f : w * 3.5f, pass == 0 ? 0.5f : f * 0.9f - t * 0.2f, pass == 0 ? alpha(blend(SLATE, STEEL, f), 0.7f * e * (1 - 0.4f * f)) : alpha(blend(FOG, RAIN, f), 0.7f * e * clamp(1.5f * rag - 0.3f))); }
            m.net(pass == 0 ? SOFT : FLAME, false, n + 1);
        }
        for (int i = 0, c = m.some(40, 16); i < c; i++) {                         // drops and dust off it
            float life = frac(t * 0.13f + rnd(i, 285)), w = 2 * rnd(i, 287) - 1, side = i % 2 == 0 ? 1 : -1, x = at - 1.1f * w * w - 0.6f + side * (1.0f + 1.5f * ease(life)), y = g + 0.2f + 2.6f * (0.4f + 0.6f * rnd(i, 288)) * life * (1 - life), z = w * half, e = on * sin(PI * life) * near(m, x, y, z); if (i % 4 == 0) m.sprite(CLOUD, false, x, y, z, 0.30f + 0.6f * life, i, alpha(0xFF5E5644, 0.45f * e)); else m.streak(SOFT, false, x, y, z, -side * 0.45f, -0.35f * (1 - 2 * life), 0, 0.035f, alpha(WHITE, e), alpha(FOG, 0));
        }
        for (int i = 0, c = m.some(9, 5); i < c; i++) { float born = 1.5f + 10 * i / c, v = t - born; if (v < 0) continue; float x = mix(3.1f, len, clamp((born - 1f) / 12f)) + 0.7f + 0.34f * v, y = g + (0.30f + 0.16f * rnd(i, 288)) * v - 0.032f * v * v; if (y < g) continue; clod(m, x, y, (2 * rnd(i, 289) - 1) * half * 0.8f, (0.6f + 0.6f * rnd(i, 290)) * on, v * 0.5f + i, i); }
    }
    /** The uneven top line of the front: one high shoulder, one low one, notches between. */
    private static float crest(float w, float t) { return 2.75f * (1 - 0.40f * w * w * w * w) * (1 + 0.16f * sin(w * 4.2f + 0.8f) + 0.10f * sin(w * 9 + 2 + t * 0.15f) + 0.05f * sin(w * 19)); }

    // ------------------------------------------------------------------ Rain Curtain
    /** How fast the caster turns, in degrees per tick, + = to the right: the game hands it over before it draws, the cloth hangs back against it. */
    static float swing;
    private static float lag, lookA;
    /** Which way the eye looks, level: read off a picture nobody sees, since the mesh turns every sprite to the eye. */
    private static void gaze(MagicMesh m) { m.sprite(SOFT, false, 0, 1, 0, 0.01f, 0, 0x04000000); int k = (m.quads() - 1) * 12; lookA = (float) Math.atan2(m.pos[k] - m.pos[k + 3], m.pos[k + 5] - m.pos[k + 2]); }
    /** In his own eyes the middle of the view stays free: 0 there, 1 from its edge on. */
    private static float edgeOf(float x, float z) { float d = (float) Math.atan2(z, x) - lookA; return smooth((Math.abs((float) Math.atan2(sin(d), cos(d))) - 0.20f) / 0.22f); }
    /** The gusts that go round him: 0 = hardly a drop, 1 = it pours. Every depth has its own. */
    private static float gust(float a, float t, int deep) { float w = 0.5f + 0.5f * sin(2 * a - t * (0.17f - 0.02f * deep) + 1.9f * deep) * (0.6f + 0.4f * sin(3 * a + t * 0.06f + deep)), beat = 0.62f + 0.38f * sin(t * 0.115f + 1.3f * deep); return smooth(1.9f * w * beat - 0.10f); }
    /** A torn strip of cloud over his head lets rain down round him: thin sheets of it at four depths, slanted by the wind, thick in the gusts and nearly gone between them. r = 1. */
    private static void curtains(MagicMesh m, float t, float dur, float r) {
        eyes(m, 0); gaze(m); float drawn = (0.45f * clamp(t / 2) + 0.55f * smooth(t / 6)) * 1.10f, end = clamp((t - (dur - 12)) / 11), high = 3.25f * r, head = mix(high, 0.4f, end * end), on = 1 - smooth((end - 0.55f) / 0.45f); lag = clamp(swing * 0.06f + 0.5f) - 0.5f; lag *= 1.8f;
        for (int j = 0; j < 4; j++) for (int i = 0; i <= 24; i++) { float a = i % 24 * TAU / 24, q = (j == 0 ? 0.9f : j == 1 ? 1.45f : j == 2 ? 1.95f : 2.7f) * (1 + 0.08f * sin(a * 5) + 0.05f * sin(a * 9)) * r; m.node(q * cos(a), 0.015f, q * sin(a), 0.5f, 0.5f, alpha(INK, (j == 0 || j == 3 ? 0 : 0.62f) * smooth(t / 8) * on)); } m.net(SOFT, false, 25);
        for (int deep = 3; deep >= 0; deep--) for (int i = 0, c = m.some(26, 12); i < c; i++) {      // the sheets: each falls a little, is torn, and hangs somewhere else the next time
            int id = i + 40 * deep; float born = t * (0.085f + 0.03f * rnd(id, 300)) + rnd(id, 301), life = frac(born); int turn = (int) born; float w = frac(rnd(id + 7 * turn, 302) + i * 0.618034f), a = PI * 0.75f + TAU * w + (0.030f + 0.012f * deep) * life * 10, g = gust(a, t, deep), q = r * (1.10f + 0.40f * deep + 0.22f * rnd(id + 7 * turn, 303)); if (g < 0.06f) continue;
            float lean = 0.26f + 0.22f * g + 0.40f * lag, wide = r * (0.36f + 0.42f * rnd(id + turn, 304)) * (1 + 0.16f * deep), tall = head * (0.52f + 0.16f * rnd(id + turn, 305)), y = mix(head - 0.62f * tall, 0.42f * tall, 0.25f + 0.6f * life) + 0.15f, b = a - lag * 0.5f, x = q * cos(b), z = q * sin(b), tx = -sin(b), tz = cos(b), out = 0.10f + 0.10f * deep, front = first ? edgeOf(x, z) : see(m, x, z);
            float e = on * smooth((drawn - w) * 12) * smooth(life * 5) * (1 - smooth((life - 0.70f) / 0.30f)) * (0.35f + 0.85f * g) * front; if (e < 0.05f) continue; int tint = blend(deep == 0 ? 0xFF7C95AE : deep == 1 ? 0xFF5D7893 : 0xFF3F5872, RAIN, 0.45f * rnd(id, 306) * (0.4f + g));
            cell(m, 0, 3, 1, 1, x, y, z, tx * wide, 0, tz * wide, (tx * lean - cos(b) * out) * tall, tall, (tz * lean - sin(b) * out) * tall, (id & 1) == 0, alpha(tint, 0.62f + 0.38f * Math.min(1, e)), alpha(tint, 0.62f + 0.38f * Math.min(1, e)));
        }
        if (first) for (int i = 0; i < 14; i++) {                                 // before his own eyes: a gate of rain to both sides, open in the middle, always there, not only when a gust comes round
            float s = i % 2 * 2 - 1, life = frac(t * 0.11f + rnd(i, 320)), a = lookA + s * (0.34f + 0.075f * (i / 2)), q = r * (1.7f + 0.9f * rnd(i, 321)), tall = head * (0.45f + 0.25f * rnd(i, 322)), y = mix(head * 0.85f, 0.35f * tall, life), wide = 0.34f * r, e = on * clamp(t / 1.5f) * smooth(life * 6) * (1 - smooth((life - 0.75f) / 0.25f)); if (e > 0.04f) cell(m, 0, 3, 1, 1, q * cos(a), y, q * sin(a), -sin(a) * wide, 0, cos(a) * wide, -sin(a) * 0.24f * tall, tall, cos(a) * 0.24f * tall, i % 4 < 2, alpha(blend(0xFF5D7893, RAIN, 0.7f * rnd(i, 323)), 0.35f + 0.6f * e), alpha(blend(0xFF3F5872, RAIN, 0.5f * rnd(i, 324)), 0.35f + 0.6f * e)); }
        for (int i = 0, c = m.some(300, 100); i < c; i++) {                       // single drops in front of and behind the sheets, with the same wind
            float w = frac(i * 0.618034f), a = PI * 0.75f + TAU * w, life = frac(t * (0.15f + 0.05f * rnd(i, 307)) + rnd(i, 308)), g = gust(a, t, i & 3), q = r * (1.0f + 1.5f * rnd(i, 309)), lean = 0.26f + 0.22f * g + 0.40f * lag, b = a - lag * 0.5f + lean * (1 - life) * head * 0.35f / q, y = head * (1 - life), l = 0.30f + 0.55f * rnd(i, 310), x = q * cos(b), z = q * sin(b), e = on * smooth((drawn - w) * 12) * (0.10f + 0.90f * g) * (first ? edgeOf(x, z) : see(m, x, z)) * near2(m, x, y, z);
            m.streak(SOFT, false, x, y, z, -sin(b) * lean * l, l, cos(b) * lean * l, 0.010f + 0.013f * rnd(i, 311), alpha(i % 4 == 0 ? STEEL : i % 4 == 1 ? RAIN : WHITE, e), alpha(FOG, 0));
        }
        for (int i = 0, c = m.some(80, 30); i < c; i++) {                         // the ground: low fine spray where the gust stands
            float w = frac(i * 0.7549f), a = PI * 0.75f + TAU * w, life = frac(t * 0.19f + rnd(i, 312)), g = gust(a, t, i & 3), q = r * (1.10f + 1.30f * rnd(i, 313)), h = (0.05f + 0.10f * g) * (0.6f + 0.7f * rnd(i, 314)) * sin(PI * Math.min(1, life * 1.1f + 0.1f)); splash(m, q * cos(a), 0, q * sin(a), 0.15f + 0.15f * g, h, (i & 1) == 0, alpha(i % 3 == 0 ? STEEL : FOG, on * smooth((drawn - w) * 12) * (0.15f + 0.85f * g) * (1 - smooth((life - 0.6f) / 0.4f))));
        }
        for (int i = 0, c = m.some(90, 34); i < c; i++) { float w = frac(i * 0.5698f), a = PI * 0.75f + TAU * w, life = frac(t * 0.17f + rnd(i, 315)), q = r * (1.05f + 1.5f * rnd(i, 316)) + 0.2f * life, h = (0.12f + 0.22f * rnd(i, 317)) * 4 * life * (1 - life), e = on * smooth((drawn - w) * 12) * (1 - life) * (0.2f + 0.8f * gust(a, t, i & 3)); m.streak(SOFT, false, q * cos(a), 0.03f + h, q * sin(a), -0.05f * cos(a), -0.09f * (1 - 2 * life), -0.05f * sin(a), 0.013f, alpha(WHITE, e), alpha(FOG, 0)); }
        if (!first) for (int i = 0, c = m.some(76, 34); i < c; i++) {             // the strip of cloud: a torn collar, thick and thin
            float w = rnd(i, 305), a = PI * 0.75f + TAU * w, thick = 0.55f + 0.45f * sin(a * 2 + 1) * sin(a * 3), out = r * (1.15f + 0.62f * (rnd(i, 306) - 0.4f) * (0.6f + thick)), s = r * (0.11f + 0.27f * rnd(i, 307) * rnd(i, 308) + 0.09f * thick) * smooth((drawn - w) * 12) * (1 + 0.5f * end), b = a + 0.012f * t - 0.5f * lag, h = rnd(i, 309); drag(-sin(b), cos(b)); head(m, out * cos(b), mix(high, 0.9f * r, end * end) + (0.38f * thick * h - 0.05f) * r, out * sin(b), s, 0.10f + 0.38f * h + 0.08f * (cos(b) * 0.6f - sin(b) * 0.8f), 1 - smooth(end * 1.7f - 0.6f * rnd(i, 310)), i + 1000, t);
        }
    }
    private static float near2(MagicMesh m, float x, float y, float z) { return clamp((len(m.eye(0) - x, m.eye(1) - y, m.eye(2) - z) - 0.7f) * 1.2f); }
    /** Rain on your side of him is thinner, so that you see who stands in it. */
    private static float see(MagicMesh m, float x, float z) { float ex = m.eye(0), ez = m.eye(2), side = (x * ex + z * ez) / Math.max(0.1f, len(ex, 0, ez) * len(x, 0, z)); return 1 - 0.55f * smooth((side - 0.35f) / 0.5f); }

    // ------------------------------------------------------------------ Thundercloud

    private static float foeX, foeZ;
    /** The nearest foe within r, or a place before him. */
    private static void nearest(MagicMesh m, float r) {
        float best = r * r * 1.7f; foeX = 0.72f * r; foeZ = 0; 
    }
    /** A small whole thunderhead of his own hangs over his head, turning, dragging rags of rain. It leans over the nearest foe, clenches, and slams a shaft of water down on them. r = how far the water runs. */
    private static void companion(MagicMesh m, float t, float dur, float r) {
        eyes(m, 0); nearest(m, r); float up = ease((t - 1) / 8), end = clamp((t - (dur - 11)) / 10), beat = t < 20 ? t - 20 : frac(t / 20) * 20, go = t < 20 ? t : beat, squeeze = smooth((go - 14) / 5) * (end > 0 ? 0 : 1), after = t < 20 ? 1 : smooth((beat - 5) / 6), lean = (t >= 20 ? 1 - after : 0) + smooth((go - 8) / 9) * (end > 0 ? 0 : 1); lean = clamp(lean); float ahead = first ? 4.6f : 1.9f; if (first) lean = Math.max(lean, 0.8f * up);      // its owner sees it before them, not only when they look up
        float lit = Math.max(t >= 20 ? clamp(1 - Math.abs(beat - 0.8f) / 2.6f) : 0, 0.45f * squeeze * (0.6f + 0.4f * sin(t * 4))), fd = Math.max(0.5f, len(foeX, 0, foeZ)), ux = foeX / fd, uz = foeZ / fd, y0 = mix(1.6f, 3.9f, up) + 0.07f * sin(t * 0.12f) + 0.35f * squeeze, big = (0.35f + 0.65f * up) * (1 - 0.14f * squeeze + 0.10f * lit), on = 1 - smooth((end - 0.6f) / 0.4f), turn = 0.055f * t, cx = ux * ahead * lean, cz = uz * ahead * lean; int no = (int) (t / 20);
        for (int j = 0; j < 3; j++) for (int i = 0; i <= 24; i++) { float a = i % 24 * TAU / 24, q = (j == 0 ? 0 : j == 1 ? 1.0f : 1.9f) * (1 + 0.1f * sin(a * 4)); m.node(cx + q * cos(a), 0.015f, cz + q * sin(a), 0.5f, 0.5f, alpha(INK, j == 2 ? 0 : 0.65f * up * on)); } m.net(SOFT, false, 25);
        if (t >= 20 && end < 0.6f) slam(m, beat, r, cx, y0, cz, ux, uz, no);
        for (int i = 0, c = m.some(70, 26); i < c; i++) { float life = frac(t * 0.16f + rnd(i, 320)), a = i * 2.39996f + turn, q = 0.3f + 1.7f * rnd(i, 321), y = (y0 - 0.2f) * (1 - life), x = cx * (1 - 0.4f * life) + q * cos(a + 0.35f * life), z = cz * (1 - 0.4f * life) + q * sin(a + 0.35f * life), h = 0.5f + 0.6f * rnd(i, 322), e = up * on * (first ? 0.35f : 0.95f) * near(m, x, y, z); m.streak(SOFT, false, x, y + 0.03f, z, 0.25f * h * sin(a), h, -0.25f * h * cos(a), 0.016f + 0.020f * rnd(i, 323), alpha(i % 3 == 0 ? WHITE : RAIN, e), alpha(FOG, 0)); }
        for (int i = 0; i < 13; i++) {                                            // rags of rain it drags behind its turning
            float a = i * 2.39996f + turn, q = (1.0f + 1.1f * rnd(i, 324)) * big, l = (1.0f + 1.3f * rnd(i, 325)) * up, x = cx + 0.95f * q * cos(a), z = cz + 0.80f * q * sin(a), y = y0 + 0.05f - tilt(x - cx, z - cz, ux, uz, lean); if (!first) rag(m, x, y, z, 0.75f * l * sin(a), -l, -0.75f * l * cos(a), (0.55f + 0.45f * rnd(i, 326)) * big, i, alpha(blend(NIGHT, STEEL, 0.35f + 0.5f * rnd(i, 327)), on * near(m, x, y, z)));
        }
        for (int i = 0, c = m.some(118, 50); i < c; i++) {                        // a long torn body, one tower on it, all of it turning
            float f = i / (float) c, a = i * 2.39996f, fall = clamp(end * 1.7f - 0.7f * rnd(i, 330)), o = rnd(i, 331), v = rnd(i, 332); boolean tower = f > 0.62f; if (fall >= 1) continue;
            float q = (float) Math.sqrt(o), lx = (tower ? -0.35f + 0.72f * q * cos(a) : 2.15f * q * cos(a) * (1 + 0.14f * sin(a * 5))) * big, lz = (tower ? 0.66f * q * sin(a) : 1.45f * q * sin(a)) * big, b = turn + (tower ? 0 : 0.35f * (1 - q)), x = cx + lx * cos(b) - lz * sin(b), z = cz + lx * sin(b) + lz * cos(b), y = y0 + (tower ? 0.55f + 1.55f * v * (1 - 0.5f * q) : 0.05f + 0.70f * v * (1 - q * q)) * big - tilt(x - cx, z - cz, ux, uz, lean), s = (0.20f + 0.75f * rnd(i, 333) * rnd(i, 336)) * big * (tower ? 0.95f : 1.15f - 0.30f * q);
            drag(sin(b + a), -cos(b + a)); if (!tower && q < 0.6f) drag(0, 0); if (first && lean < 0.5f && y < 2.9f) continue; head(m, x, y - 1.4f * fall * fall, z, s, 0.03f + (tower ? 0.08f + 0.30f * v : 0.17f * v) + 0.10f * rnd(i, 337) - 0.10f * squeeze + 0.75f * lit * (tower ? 0.4f : 1) * rnd(i + no, 335), (1 - smooth(fall)) * on, i + 1100, t);
        }
    }
    /** How far the cloud hangs down on the side of the foe. */
    private static float tilt(float x, float z, float ux, float uz, float lean) { return 0.38f * lean * (x * ux + z * uz); }
    /** The blow: a hard shaft of water from the cloud onto the foe, then the water races out flat over the ground as far as r. */
    private static void slam(MagicMesh m, float b, float r, float cx, float y0, float cz, float ux, float uz, int no) {
        float down = clamp(b / 1.6f), dry = smooth((b - 4.5f) / 3.5f), fat = (0.75f + 0.35f * ease((b - 1) / 2)) * (1 - 0.55f * dry); int n = m.some(16, 10);
        if (dry < 1) for (int pass = 0; pass < 2; pass++) {
            for (int j = 0; j < 7; j++) for (int i = 0; i <= n; i++) { float a = i % n * TAU / n, f = mix(dry, down * down, j / 6f), rag = 1 + 0.16f * sin(a * 3 + no) + 0.10f * sin(a * 5 + f * 6 - b), q = fat * rag * (1.05f - 0.25f * f + 0.5f * Math.max(0, f - 0.86f) / 0.14f), x = mix(cx + ux * 0.6f, foeX, f) + q * cos(a), y = mix(y0 - 0.45f, 0.03f, f), z = mix(cz + uz * 0.6f, foeZ, f) + q * sin(a), e = near(m, x, y, z) * (j == 0 ? 0 : 1); m.node(x, y, z, pass == 0 ? 0.5f : i * 5f / n + 0.05f * sin(y * 4 + b * 2), pass == 0 ? 0.5f : f, pass == 0 ? alpha(blend(INK, SLATE, 0.35f + 0.3f * cos(a + 0.9f)), 0.94f * e) : alpha(blend(SLATE, RAIN, 0.35f + 0.35f * cos(a + 0.9f) + 0.3f * f), 0.85f * e)); }
            m.net(pass == 0 ? SOFT : STREAK, false, n + 1);
        }
        float u = b - 1.4f; if (u <= 0 || u > 13) return; float g = clamp(u / 11), run = ease(u / 8);
        for (int i = 0; i < 7; i++) { float a = i * TAU / 7 + no, q = 0.35f + 0.9f * ease(u / 5), s = (0.9f + 0.5f * rnd(i + no, 350)) * (1 - 0.3f * g), h = 1.25f * s * sin(PI * Math.min(1, 0.22f + 0.78f * u / 7)); if (h > 0.05f && u < 7) splash(m, foeX + q * cos(a), 0, foeZ + q * sin(a), s, h, (i & 1) == 0, alpha(i % 3 == 0 ? FOG : RAIN, 1 - smooth((u - 4) / 3))); }
        float ox = foeX * (1 - run), oz = foeZ * (1 - run);                       // the water runs from under the foe until it has covered the whole ground round him
        for (int i = 0, c = m.some(40, 18); i < c; i++) { float a = i * 2.39996f + no, q = (0.4f + (r - 0.4f) * run) * (0.62f + 0.42f * rnd(i + no, 352)), w = (0.7f + 1.5f * rnd(i, 355)) * (0.4f + 0.9f * run), l = (0.9f + 1.5f * rnd(i, 353)) * (1 - 0.4f * g); surge(m, ox, oz, a, q, l, w, 0.10f + 0.34f * sin(PI * g) * rnd(i, 356), alpha(blend(0xFF5C7690, RAIN, rnd(i, 354)), (1 - smooth((g - 0.25f) / 0.50f)) * near(m, ox + q * cos(a), 0, oz + q * sin(a))), (i & 1) == 0); }
        for (int i = 0, c = m.some(150, 50); i < c; i++) { int id = i + 211 * no; float a = i * 2.39996f, v = 0.25f + 0.55f * rnd(id, 310), q = 0.4f + v * u * 0.8f, h = (0.20f + 0.34f * rnd(id, 311)) * u - 0.040f * u * u, x = foeX + q * cos(a), z = foeZ + q * sin(a); if (h > 0.02f) m.streak(SOFT, false, x, h, z, -0.7f * v * cos(a), -0.5f * (0.27f - 0.08f * u), -0.7f * v * sin(a), 0.022f + 0.05f * rnd(id, 312) * rnd(id, 313), alpha(i % 3 == 0 ? RAIN : WHITE, near(m, x, h, z)), alpha(FOG, 0)); }
    }
    /** A flat torn tongue of water or wind on the ground at angle a, its front at q, l long, w wide, its front edge h high. */
    private static void surge(MagicMesh m, float x, float z, float a, float q, float l, float w, float h, int tint, boolean over) { float c = cos(a), s = sin(a), o = q - l / 2; int k = there(tint, (tint >>> 24) / 255f); cell(m, 2, 3, 1, 1, x + o * c, 0.03f + h / 2, z + o * s, -s * w / 2, 0, c * w / 2, c * l / 2, h / 2, s * l / 2, over, k, k); }

    // ------------------------------------------------------------------ Tempest Ring
    private static final float FAST = -0.5f;                                      // the side on which it runs ahead
    /** How far out the blade is at angle a: one side runs ahead, its edge is ragged. */
    private static float edgeAt(float a, float out, float spin) { return out * (1 + 0.24f * cos(a - FAST) + 0.05f * sin(a * 3 + 1.3f) + 0.035f * sin(a * 7 - spin)); }
    /** A thin flat blade of wind and rain. It is wound tight round his hips, then shoots out over the ground, one side faster than the other; behind it the grass lies flat. */
    private static void hoop(MagicMesh m, float t, float dur, float r) {
        float u = t - 1.4f, out = u < 0 ? mix(2.0f, 0.95f, smooth(t / 1.3f)) : mix(0.95f, r * 0.98f, ease(u / 8.5f)) + 0.05f * Math.max(0, u - 8), spin = u < 0 ? 0.55f * t : 1.6f + 0.42f * u, end = clamp((t - dur * 0.46f) / (dur * 0.50f)), on = smooth(t / 1.0f), len = u < 0 ? 0.55f : mix(0.6f, 2.9f, ease(u / 5)) * (1 - 0.45f * end), gone = 1 - smooth((end - 0.25f) / 0.75f); int n = 48;
        if (u > 0) press(m, t, u, out, spin, r, dur);
        if (u > 0) for (int i = 0; i < 26; i++) {                                 // on its edge the water stands up as high as a man: whoever is in the ring sees it run away from him on all sides
            float a = i * TAU / 26 + 0.3f * spin, q = edgeAt(a, out, spin), h = (0.75f + 0.75f * rnd(i, 367)) * smooth(u / 2) * (1 - smooth((u - 7 - 4 * rnd(i, 368)) / 7)), w = 0.75f + 0.06f * q; if (h > 0.05f) { splash(m, q * cos(a), 0, q * sin(a), w, h, (i & 1) == 0, alpha(i % 3 == 0 ? STEEL : i % 3 == 1 ? FOG : RAIN, 0.95f * near(m, q * cos(a), 0.6f, q * sin(a)))); if (i % 2 == 0) rag(m, q * cos(a), 0.6f * h + 0.35f, q * sin(a), sin(a) * 2.0f - 0.3f * cos(a), 0.25f, -cos(a) * 2.0f - 0.3f * sin(a), 0.42f * h, i, alpha(blend(SLATE, FOG, rnd(i, 369)), 0.9f * near(m, q * cos(a), 0.6f, q * sin(a)))); } }
        for (int j = 0; j < 4; j++) for (int i = 0; i <= n; i++) { float a = i % n * TAU / n, q = Math.max(0, edgeAt(a, out, spin) + (j == 0 ? -len : j == 1 ? -0.5f * len : j == 2 ? -0.05f : 0.25f)); m.node(q * cos(a), 0.018f, q * sin(a), 0.5f, 0.5f, alpha(INK, (j == 0 || j == 3 ? 0 : 0.5f) * on * gone)); } m.net(SOFT, false, n + 1);
        int fine = m.some(96, 48);
        for (int j = 0; j < 5; j++) for (int i = 0; i <= fine; i++) {            // the body of the blade: a hard jagged edge in front, thinning out behind
            float a = i % fine * TAU / fine, f = j == 1 ? 0.045f : j * j / 16f, mid = 0.5f + 0.5f * cos(a - FAST), tooth = 0.30f * rnd(i % fine, 366) * (0.4f + mid) * (j < 2 ? 1 : 0) * (u < 0 ? 0.3f : 1), tear = 0.65f + 0.35f * sin(a * 9 + 3 * f + spin); leaf(0, a, f + tooth / Math.max(0.3f, len), out, len * 1.05f, 1.0f, 0.75f * (0.6f + 0.6f * mid) * (1 - 0.55f * end), spin);
            m.node(FACE[0], FACE[1], FACE[2], 0.5f, 0.5f, alpha(blend(j == 0 ? 0xFFDDE8F0 : 0xFF5F7B98, 0xFF2A3B52, smooth(f * 1.4f)), on * gone * (j == 0 ? 0.55f + 0.4f * mid : 0.82f * (1 - f) * tear) * near(m, FACE[0], FACE[1], FACE[2])));
        }
        m.net(SOFT, false, fine + 1);
        for (int k = 0; k < 3; k++) {                                             // three thin sheets, one over the other, each wound back against the turning
            float back = k * 0.22f, high = (k == 0 ? 0.38f : k == 1 ? 0.95f : 0.68f) * (u < 0 ? 1.5f : 1) * (1 - 0.55f * end), l = len * (k == 0 ? 1.15f : k == 1 ? 0.75f : 0.5f), wind = (u < 0 ? 0.9f : 1.15f) + 0.22f * k;
            for (int i = 0; i < n; i++) {
                float a = i * TAU / n + spin * (k == 1 ? 0.35f : 0.25f), b = a + TAU / n, mid = 0.5f + 0.5f * cos(a - FAST), hole = 0.70f + 0.30f * smooth(2.6f * rnd(i / 3 + 40 * k, 360) - 0.35f); int tint = blend(k == 0 ? 0xFF3B4F66 : k == 1 ? 0xFF8199AE : 0xFFC3D2DD, k == 0 ? STEEL : WHITE, (k == 0 ? 0.6f : 0.5f) * mid);
                for (int j = 0; j < 4; j++) {
                    float f0 = j / 4f, f1 = (j + 1) / 4f, e = on * gone * hole * (0.72f + 0.28f * mid); leaf(0, a, f0, out - back, l, wind, high * (0.6f + 0.6f * mid), spin); leaf(1, b, f0, out - back, l, wind, high * (0.6f + 0.6f * mid), spin); leaf(2, b, f1, out - back, l, wind, high * (0.6f + 0.6f * mid), spin); leaf(3, a, f1, out - back, l, wind, high * (0.6f + 0.6f * mid), spin);
                    float w0 = (i % 6) / 6f, w1 = w0 + 1 / 6f; if ((i / 6 & 1) == 1) { w0 = 1 - w0; w1 = 1 - w1; } e *= near(m, FACE[0], FACE[1], FACE[2]); int c = there(tint, e); uv(0, w0, f0, c); uv(1, w1, f0, c); uv(2, w1, f1, c); uv(3, w0, f1, c); m.face(SHEET, false, FACE, FOUR);
                }
            }
        }
        for (int i = 0, c = m.some(260, 80); i < c; i++) {                        // rain it cuts out of the air, flat and fast
            float a = i * 2.39996f + spin, life = frac(t * 0.19f + rnd(i, 343)), q = edgeAt(a, out, spin) - len * (1 - 1.5f * life) * rnd(i, 341) + 0.5f * life, y = 0.10f + (0.75f + 0.25f * cos(a - FAST)) * rnd(i, 344) * (1 - 0.4f * end), l = 0.5f + 0.9f * rnd(i, 345), x = q * cos(a), z = q * sin(a), e = on * gone * (1 - life) * near(m, x, y, z); m.streak(SOFT, false, x, y, z, l * (0.8f * sin(a) - 0.6f * cos(a)), 0.03f, l * (-0.8f * cos(a) - 0.6f * sin(a)), 0.014f + 0.020f * rnd(i, 346), alpha(i % 3 == 0 ? RAIN : WHITE, e), alpha(FOG, 0));
        }
        for (int i = 0, c = 15; i < c; i++) {                                     // cloud only as torn rags on its crest
            float a = FAST + (rnd(i, 363) - 0.5f) * (i < 10 ? 2.6f : 6), q = edgeAt(a, out, spin) - 0.35f, l = (0.8f + 1.3f * rnd(i, 361)) * (u < 0 ? 0.6f : 1), x = q * cos(a), z = q * sin(a), y = 0.62f + 0.45f * rnd(i, 362) - 0.35f * end; rag(m, x, y, z, 1.5f * l * (0.90f * sin(a) - 0.35f * cos(a)), 0.10f * l, 1.5f * l * (-0.90f * cos(a) - 0.35f * sin(a)), 0.40f + 0.34f * rnd(i, 364), i, alpha(blend(SLATE, FOG, 0.2f + 0.6f * rnd(i, 365)), on * gone * near(m, x, y, z)));
        }
    }
    /** One corner of a sheet of the blade: f 0 its cutting edge, 1 the end it drags. */
    private static void leaf(int k, float a, float f, float out, float l, float wind, float high, float spin) { float q = Math.max(0.1f, edgeAt(a, out, spin) - l * f), b = a - wind * f, up = high * (0.35f + 2.6f * f * (1 - f) * (1 - 0.35f * f)); FACE[k * 5] = q * cos(b); FACE[k * 5 + 1] = 0.05f + up; FACE[k * 5 + 2] = q * sin(b); }
    private static void uv(int k, float u, float v, int c) { FACE[k * 5 + 3] = (2.02f + 0.96f * u) / 4; FACE[k * 5 + 4] = (3.04f + 0.90f * v) / 4; FOUR[k] = c; }
    /** Where it has passed, the grass lies flat, combed outwards and round; it stands up again at the end. */
    private static void press(MagicMesh m, float t, float u, float out, float spin, float r, float dur) {
        float up = smooth((t - dur * 0.72f) / (dur * 0.27f));
        for (int i = 0, c = m.some(330, 90); i < c; i++) {
            float a = i * 2.39996f, q = r * 1.15f * (float) Math.sqrt((i + 0.5f) / c), lies = smooth((edgeAt(a, out, spin) - 0.3f - q) * 1.6f) * (1 - up); if (lies < 0.03f || q < 0.7f) continue; float l = (0.45f + 0.35f * rnd(i, 370)) * lies, w = a - 0.75f + 0.3f * (rnd(i, 371) - 0.5f); int green = i % 3 == 0 ? 0xFFC6DA8E : i % 3 == 1 ? 0xFF1F3413 : 0xFF8FB35A;
            m.streak(SOFT, false, q * cos(a), 0.03f + 0.02f * rnd(i, 372), q * sin(a), l * cos(w), 0.02f + 0.10f * (1 - lies), l * sin(w), 0.045f + 0.03f * rnd(i, 373), alpha(green, 0.95f * lies), alpha(green, 0));
        }
    }

    // ------------------------------------------------------------------ Storm Lance
    private static float DOWN = -1.46f;                                     // the ground under a spell that leaves the hand
    /** Rain pressed so hard that it is one long dark spear: thick behind the point, wound round itself, a torn collar of cloud blown back from its neck. It goes through and bursts out behind the foe. */
    private static void lance(MagicMesh m, float t, float dur, float len) {
        float u = t - 2.6f, tip = u < 0 ? 1.5f : mix(1.5f, len + 1.2f, clamp(u / 5.2f)), body = mix(3.6f, 7.5f, smooth(u / 2)) * (u < 0 ? smooth(t / 1.6f) : 1), end = smooth((u - 5.4f) / 3.6f), on = 1 - end; int n = m.some(12, 8);
        if (on > 0.02f) for (int pass = 0; pass < 2; pass++) {
            for (int j = 0; j < 9; j++) for (int i = 0; i <= n; i++) { float f = j / 8f, s = f * f * body, a = i % n * TAU / n, q = (s < 1.5f ? 0.40f * (float) Math.pow(s / 1.5f, 0.85f) : 0.40f * (1 - 0.90f * (s - 1.5f) / Math.max(0.5f, body - 1.5f))) * (u < 0 ? 0.42f : mix(0.42f, 1, smooth(u / 2))) * (1 + 0.24f * sin(a * 2 + s * 1.9f - t)) * (1 - 0.5f * end), x = tip - s, y = q * cos(a), z = q * sin(a), e = on * lineOf(m, x, y, z) * (j == 8 ? 0 : 1), sun = 0.5f + 0.5f * (cos(a) * 0.8f - sin(a) * 0.4f);
                m.node(x, y, z, pass == 0 ? 0.5f : 3f * i / n + 0.22f * s - 0.12f * t, pass == 0 ? 0.5f : s * 0.3f, pass == 0 ? alpha(blend(0xFF0F1826, 0xFF4F6B88, sun), 0.96f * e) : alpha(blend(0xFF24374C, RAIN, sun * sun * 0.9f + (j < 2 ? 0.35f : 0)), 0.85f * e)); }
            m.net(pass == 0 ? SOFT : STREAK, false, n + 1);
        }
        for (int i = 0, c = first ? 3 : 7; i < c; i++) { float a = i * 2.39996f - 0.12f * t, s = 2.6f + 2.2f * rnd(i, 400), l = (1.0f + 1.5f * rnd(i, 401)) * smooth((u - 0.4f) / 1.6f), q = 0.22f, x = tip - s, y = q * cos(a), z = q * sin(a); if (l > 0.1f) rag(m, x, y, z, -1.9f * l, 0.05f * l * cos(a), 0.05f * l * sin(a), 0.10f + 0.12f * rnd(i, 402), i, alpha(blend(NIGHT, STEEL, 0.3f + 0.6f * rnd(i, 403)), on * lineOf(m, x, y, z))); }
        for (int i = 0, c = m.some(110, 40); i < c; i++) {                        // drops it tears along; before the throw they rush into the hand
            float a = i * 2.39996f, r1 = rnd(i, 404), life = frac(t * 0.14f + rnd(i, 405)); if (u < 0) { float q = 1.9f * (1 - life) * (0.4f + r1), x = 0.8f + 1.6f * (rnd(i, 406) - 0.4f); m.streak(SOFT, false, x, q * cos(a), q * sin(a), 0, 0.35f * q * cos(a), 0.35f * q * sin(a), 0.018f, alpha(i % 3 == 0 ? WHITE : FOG, (first ? 0.4f : 0.9f) * smooth(life * 4)), alpha(FOG, 0)); continue; }
            float s = body * (0.1f + 1.2f * r1), q = 0.30f + 0.75f * rnd(i, 407) * s / body, x = tip - s, y = Math.max(DOWN + 0.05f, q * cos(a) - 0.012f * s * s), z = q * sin(a); m.streak(SOFT, false, x, y, z, -(0.5f + 1.1f * rnd(i, 408)), 0.05f, 0, 0.014f + 0.018f * rnd(i, 409), alpha(i % 3 == 0 ? WHITE : RAIN, on * lineOf(m, x, y, z)), alpha(FOG, 0));
        }
        if (u > 0) for (int i = 0; i < 12; i++) { float x = 1.5f + (len - 2) * (i + 0.5f * rnd(i, 410)) / 12, v = (u - 5.2f * (x - 1.5f) / len) / 6; if (v > 0 && v < 1) splash(m, x, DOWN, 0.7f * (rnd(i, 411) - 0.5f), 0.5f + 0.4f * v, (0.35f + 0.3f * rnd(i, 412)) * sin(PI * (0.2f + 0.8f * v)), (i & 1) == 0, alpha(FOG, 0.8f * (1 - v) * near(m, x, DOWN, 0))); }
        smash(m, len, 0, u - 4.4f, 9, 2.3f, 750); float w = u - 4.8f; if (w > 0 && w < 8) { float g = w / 8, run = ease(w / 5);
            for (int i = 0, c = m.some(120, 40); i < c; i++) { float a = i * 2.39996f, v = 0.35f + 0.65f * rnd(i, 413), o = 0.45f * rnd(i, 414), x = len + 5.5f * run * v, q = 5.5f * run * v * o, y = q * cos(a) - 0.03f * w * w; if (y > DOWN) m.streak(SOFT, false, x, y, q * sin(a), -1.5f * v, -1.5f * v * o * cos(a), -1.5f * v * o * sin(a), 0.030f + 0.055f * rnd(i, 415), alpha(i % 3 == 0 ? RAIN : WHITE, 1 - g), alpha(FOG, 0)); }
            for (int i = 0; i < 9; i++) { float a = i * 2.39996f, q = (0.2f + 0.9f * rnd(i, 416)) * run, s = 0.75f + 1.0f * run * (0.6f + 0.5f * rnd(i, 417)); splash(m, len + 0.5f * i * run * 0.6f, q * cos(a) - 0.45f - 0.25f * s, q * sin(a), s, s * 0.8f, (i & 1) == 0, alpha(i % 3 == 0 ? 0xFF7C97B0 : i % 3 == 1 ? FOG : RAIN, 1 - smooth(g * 1.2f))); }
        }
    }
    /** Along his line of sight: what is right before the eye lets go sooner in his own view. */
    private static float lineOf(MagicMesh m, float x, float y, float z) { return first ? smooth((x - 1.6f) / 3) : near(m, x, y, z); }

    // ------------------------------------------------------------------ Thunder Sphere
    /** A thunderhead rolled up like a snail: two turns of cloud round one light, a tail of rags behind it and its own small rain under it. Where it hits it unrolls all at once. */
    private static void sphere(MagicMesh m, float t, float dur, float len) {
        float hitT = dur * 0.66f, go = clamp((t - 4) / (hitT - 4)), x0 = mix(1.5f, len, go), y0 = 0.10f + 0.12f * sin(t * 0.4f), grow = (0.22f + 0.60f * smooth(t / 8)), u = t - hitT, open = u > 0 ? ease(u / 5) : 0, on = u > 0 ? 1 - smooth((u - 1.5f) / (dur - hitT - 2.5f)) : 1, throb = 0.5f + 0.5f * sin(t * 1.3f) * sin(t * 0.7f);
        for (int j = 0; j < 3; j++) for (int i = 0; i <= 18; i++) { float a = i % 18 * TAU / 18, q = j * 0.75f * (1 + open); m.node(x0 + q * cos(a), DOWN + 0.015f, q * sin(a), 0.5f, 0.5f, alpha(INK, (j == 0 ? 0.6f : j == 1 ? 0.45f : 0) * on * grow)); } m.net(SOFT, false, 19);
        for (int i = 0, c = m.some(76, 34); i < c; i++) {                         // the snail lies on its side to the way it flies, so that you see its turns from behind and from the side
            float f = i / (float) c, w = 4.6f * PI * f, q = (0.16f + 0.98f * f) * grow * (1 + 0.9f * smooth((f - 0.72f) / 0.28f)) * (1 + 3.4f * open * (0.3f + 0.7f * rnd(i, 420))), a = w - 0.24f * t, side0 = (rnd(i, 421) - 0.5f) * 0.55f * grow * (1 + 2 * open), cx = q * cos(a), cy = q * sin(a), x = x0 + 0.55f * cx + 0.55f * side0 - 0.3f * open, y = y0 + cy * (1 - 0.35f * open) - 0.04f * Math.max(0, u) * u, z = 0.83f * cx - 0.80f * side0, s = (0.13f + 0.34f * f * (1 - 0.40f * smooth((f - 0.72f) / 0.28f)) + 0.14f * rnd(i, 422)) * grow * (1 + (0.6f + 1.5f * f) * open), deep = 0.5f + 0.5f * sin(w * 1.0f - 0.24f * t + 0.9f);
            if (u > 0) drag(cos(a), 0.8f * cos(a)); else if (f > 0.55f) drag(-1, -0.2f); else drag(0, 0); head(m, x, Math.max(DOWN + 0.3f * s, y), z, s, 0.05f + 0.55f * (1 - on) + 0.30f * deep * f + 0.10f * rnd(i, 423) + (0.75f * throb + (u > -2 && u < 2 ? 0.6f : 0)) * smooth(1 - f * 2.2f), on * (first ? lineOf(m, x, y, z) : 1), i + 1300, t);
        }
        m.sprite(SOFT, true, x0, y0, 0, (0.9f + 0.5f * throb + 2.2f * smooth(open) * (1 - smooth(u / 4))) * grow, 0, alpha(GLOW, (0.35f + 0.35f * throb) * on * (first ? smooth((x0 - 2) / 3) : 1)));
        if (u < 2) for (int i = 0; i < 8; i++) { float a = i * 2.39996f - 0.2f * t, q = 0.7f * grow, l = (1.1f + 1.6f * rnd(i, 424)) * smooth((t - 3) / 4), x = x0 - 0.3f, y = y0 + q * cos(a), z = q * sin(a); if (l > 0.1f) rag(m, x, y, z, -l, 0.10f * l * cos(a) - 0.08f * l, 0.10f * l * sin(a), 0.32f + 0.25f * rnd(i, 425), i, alpha(blend(NIGHT, FOG, 0.2f + 0.5f * rnd(i, 426)), on * lineOf(m, x, y, z))); }
        for (int i = 0, c = m.some(60, 22); i < c; i++) { float life = frac(t * 0.20f + rnd(i, 427)), a = i * 2.39996f, q = 0.9f * (float) Math.sqrt(rnd(i, 428)) * grow, x = x0 - 0.9f * life + q * cos(a), y = mix(y0 - 0.5f, DOWN + 0.03f, life), z = q * sin(a); m.streak(SOFT, false, x, y, z, 0.22f, 0.40f, 0, 0.014f + 0.014f * rnd(i, 429), alpha(i % 3 == 0 ? WHITE : RAIN, on * lineOf(m, x, y, z)), alpha(FOG, 0)); }
        for (int i = 0; i < 5 && u < 0; i++) { float life = frac(t * 0.22f + i * 0.2f); splash(m, x0 - 0.9f + 0.9f * (rnd(i, 430) - 0.5f), DOWN, 1.1f * (rnd(i, 431) - 0.5f), 0.32f, 0.20f * sin(PI * life), false, alpha(FOG, (1 - life) * grow * lineOf(m, x0, DOWN, 0))); }
        if (u > 0) { for (int i = 0; i < 8; i++) { float a = i * TAU / 8, q = 0.3f + 1.7f * open, h = 1.9f * (0.7f + 0.5f * rnd(i, 432)) * sin(PI * Math.min(1, 0.2f + u / 7)); if (h > 0.05f && u < 6.5f) splash(m, x0 + 1.4f * q * cos(a), DOWN, 1.4f * q * sin(a), 1.25f, h, (i & 1) == 0, alpha(i % 2 == 0 ? FOG : RAIN, 1 - smooth((u - 3) / 3.5f))); }
            for (int i = 0, c = m.some(120, 40); i < c; i++) { float a = i * 2.39996f, b = rnd(i, 433) * 2 - 0.7f, v = 0.3f + 0.5f * rnd(i, 434), q = v * u * 1.1f, y = y0 + q * b - 0.05f * u * u; if (y > DOWN) m.streak(SOFT, false, x0 + q * cos(a), y, q * sin(a), -0.6f * v * cos(a), -0.6f * v * b + 0.05f * u, -0.6f * v * sin(a), 0.02f + 0.04f * rnd(i, 435), alpha(i % 3 == 0 ? RAIN : WHITE, on), alpha(FOG, 0)); } }
    }

    // ------------------------------------------------------------------ Gust Jab

    /** A place on the fist of air: g round it, j from the middle of its face (0) over the knuckles (3) to the wrist (8). Left in hx (0 = its face), hy, hz. */
    private static void fist(float g, int j) {
        float c = cos(g), s = sin(g), z = 0.60f * Math.signum(c) * (float) Math.sqrt(Math.abs(c)), y = 0.47f * Math.signum(s) * (float) Math.sqrt(Math.abs(s)), q = j == 0 ? 0.04f : j == 1 ? 0.50f : j == 2 ? 0.86f : j == 3 ? 1 : j == 4 ? 1.02f : j == 5 ? 0.94f : j == 6 ? 0.66f : j == 7 ? 0.56f : 0.62f; hz = z * q; hy = y * q;
        float bump = Math.abs(sin((hz / 0.60f + 1) * 2 * PI)); hx = (j == 0 ? 0.04f : j == 1 ? 0.04f : j == 2 ? 0 : j == 3 ? -0.10f : j == 4 ? -0.36f : j == 5 ? -0.66f : j == 6 ? -0.95f : j == 7 ? -1.45f : -2.3f) + (j < 4 ? 0.15f * bump * (0.55f + 0.45f * s) : 0); if (j == 3 || j == 4) hy += 0.07f * bump * Math.max(0, s);
    }
    /** A jab that hits with the air alone: the air is dented in the shape of a fist, only spray and bent streaks show it. Whoever it hits is shoved out of their own body of spray. */
    private static void jab(MagicMesh m, float t, float dur, float len) {
        float u = t - 1.2f; if (u < 0) { for (int i = 0; i < 24; i++) { float a = i * 2.39996f, q = 0.9f * (1 - t / 1.2f) * rnd(i, 440); m.streak(SOFT, false, 0.8f, q * cos(a), q * sin(a), -0.2f, 0.4f * q * cos(a), 0.4f * q * sin(a), 0.016f, alpha(FOG, first ? 0.3f : 0.8f), alpha(FOG, 0)); } return; }
        float run = ease(u / 3.2f), front = mix(1.2f, len, run), hit = u - 1.7f, gone = smooth((u - 3.4f) / 3.6f), on = 1 - gone, big = (0.62f + 0.50f * smooth(u / 2.6f)) * (1 + 0.40f * gone), roll = 0.55f - 0.55f * smooth(u / 2.4f), cr = cos(roll), sr = sin(roll), mid = -0.05f; int n = 28;
        for (int pass = 0; pass < 1; pass++) {                                    // the fist: a breath of slate
            for (int j = 0; j <= 8; j++) for (int i = 0; i <= n; i++) {
                float g = i % n * TAU / n; fist(g, j); float crease = 1 - Math.abs(sin((hz / 0.60f + 1) * 2 * PI)), y = (hy * cr - hz * sr) * big, z = (hy * sr + hz * cr) * big, x = front + hx * big, lit = clamp(0.35f + 0.55f * sin(g) - 0.15f * cos(g)), e = on * (first ? 0.75f * smooth((x - 1.6f) / 1.6f) : 1) * (j == 8 ? 0 : j == 7 ? 0.45f : 1), v = j / 8f; if (j < 4) lit -= 0.35f * crease * crease;
                m.node(x, Math.max(DOWN + 0.05f, mid + y), z, 0.5f, 0.5f, alpha(blend(0xFF22364C, 0xFF8FA9C1, clamp(lit)), (0.80f - 0.50f * v) * (first ? 0.55f : 1) * e));
            }
            m.net(SOFT, false, n + 1);
        }
        for (int i = 0, c = m.some(420, 130); i < c; i++) {                       // the spray that shows it: every drop lies on the fist and is drawn out backwards, thick on the knuckles, none in the creases
            float g = i * 2.39996f, r1 = rnd(i, 460); int j = r1 < 0.55f ? 1 + (int) (r1 / 0.55f * 3.99f) : 5 + (int) ((r1 - 0.55f) / 0.45f * 2.99f); fist(g, j); float crease = 1 - Math.abs(sin((hz / 0.60f + 1) * 2 * PI)); if (j < 5 && crease > 0.72f) continue; float w = 1 + 0.10f * rnd(i, 461), y0 = hy * w, z0 = hz * w, x = front + (hx + 0.04f - 0.25f * frac(t * 0.5f + rnd(i, 462)) * (j > 3 ? 1 : 0.2f)) * big, y = mid + (y0 * cr - z0 * sr) * big, z = (y0 * sr + z0 * cr) * big, l = (j < 4 ? 0.10f : 0.30f) + 0.22f * rnd(i, 463) + 0.4f * gone, lit = clamp(0.45f + 0.5f * sin(g) - 0.2f * cos(g) - 0.5f * crease + 0.25f * (rnd(i, 464) - 0.5f)); if (y < DOWN) continue;
            m.streak(SOFT, false, x, y, z, -l * big, 0.05f * l * y0, 0.05f * l * z0, (first ? 0.6f : 1) * (0.028f + 0.050f * rnd(i, 465) * rnd(i, 466)) * big, alpha(blend(blend(0xFF2F4760, STEEL, lit * 2), WHITE, lit * 2 - 1), on * (first ? 0.9f * smooth((x - 1.5f) / 1.4f) : 1)), alpha(blend(SLATE, FOG, lit), 0.30f * on));
        }
        if (!first) for (int k = 0; k < 4; k++) for (int p = 0; p < 2; p++) {     // the four knuckles: a bright bow over each, dark under it
            for (int i = 0; i < 7; i++) { float f = i / 6f, z0 = -0.44f + 0.293f * k, y0 = 0.50f - 0.95f * f, bow = 0.16f * sin(PI * Math.min(1, f * 1.15f + 0.1f)), y = (y0 * cr - (z0 + (p == 0 ? 0.13f : 0)) * sr) * big, z = (y0 * sr + (z0 + (p == 0 ? 0.13f : 0)) * cr) * big, x = front + (0.05f + (p == 0 ? 0 : bow)) * big; m.point(x, mid + y, z, (p == 0 ? 0.045f : 0.060f) * big * sin(PI * (0.12f + 0.8f * f)), alpha(p == 0 ? 0xFF22344A : i < 3 ? WHITE : FOG, on * (first ? 0.7f * smooth((x - 1.6f) / 1.6f) : 0.95f))); } m.ribbon(SOFT, false, 0.02f, 0.5f);
        }
        for (int i = 0, c = m.some(24, 12); i < c; i++) {                         // the air has to go round it: streaks that come from the front, bend over the shoulder of the fist and are drawn out behind
            float a = i * 2.39996f, far = 0.10f + 0.55f * rnd(i, 441), stop = 0.55f + 0.45f * rnd(i, 442), slide = 0.10f * frac(t * 0.4f + rnd(i, 443)); int tint = i % 4 == 0 ? NIGHT : i % 4 == 1 ? STEEL : i % 4 == 2 ? RAIN : WHITE;
            for (int j = 0; j < 15; j++) { float f = j / 14f * stop + slide, q = (0.42f + (0.36f + far) * smooth(f * 3.2f) - 0.25f * f * f) * big, x = front + (0.62f - 3.6f * (float) Math.pow(f, 1.25f)) * big, b = a + 0.5f * f, y = Math.max(DOWN + 0.05f, mid + 0.86f * q * sin(b)), z = 1.12f * q * cos(b); m.point(x, y, z, (first ? 0.6f : 1) * (0.022f + 0.050f * rnd(i, 444)) * sin(PI * (0.10f + 0.86f * j / 14f)), alpha(tint, x < 0.8f ? 0 : on * (1 - 0.5f * f) * (first ? 0.6f * smooth((x - 2.0f) / 1.5f) : 1))); } m.ribbon(SOFT, false, 0.02f, 0.5f);
        }
        for (int i = 0, c = m.some(110, 40); i < c; i++) {                        // spray that flies with it and off its edges
            float a = i * 2.39996f, back = 2.4f * rnd(i, 445) * rnd(i, 446), q = (0.45f + 0.45f * rnd(i, 447) + 0.5f * gone) * big, x = front - back * big, y = mid + 0.85f * q * sin(a) - 0.012f * u * u, z = 1.15f * q * cos(a), l = 0.25f + 0.5f * rnd(i, 448); if (x > 0.8f && y > DOWN) m.streak(SOFT, false, x, y, z, -l, 0.10f * l * sin(a), 0.10f * l * cos(a), 0.010f + 0.020f * rnd(i, 449), alpha(i % 4 == 0 ? STEEL : WHITE, on * (first ? 0.8f * smooth((x - 1.5f) / 1.5f) : 1)), alpha(FOG, 0));
        }
        smash(m, len, 0, hit, 10, 1.9f, 760);
        if (first && u < 6) {                                                     // his own fist, and the ring of spray that jumps off it
            float q0 = 0.12f + 0.15f * ease((u - 0.6f) / 4), e0 = smooth((u - 0.5f) / 0.6f) * (1 - smooth((u - 2.5f) / 3)); for (int i = 0; i < 90; i++) { float a = i * 2.39996f, q = q0 * (0.90f + 0.35f * rnd(i, 455)), l = 0.05f + 0.10f * rnd(i, 456); m.streak(SOFT, false, 1.0f, -0.05f + q * sin(a), -0.42f + q * cos(a), -0.10f, l * sin(a + 0.5f), l * cos(a + 0.5f), 0.0035f + 0.006f * rnd(i, 457), alpha(i % 4 == 0 ? STEEL : WHITE, e0), alpha(FOG, 0)); }
            for (int i = 0; i <= 20; i++) { float a = i * TAU / 20; m.point(1.0f, -0.05f + q0 * (1 + 0.06f * sin(a * 5 + t)) * sin(a), -0.42f + q0 * cos(a), 0.007f + 0.006f * sin(a * 3 + t), alpha(RAIN, 0.8f * e0)); } m.ribbon(SOFT, false, 0.02f, 0.5f);
        }
        for (int i = 0, c = m.some(120, 40); i < c; i++) { float a = (rnd(i, 450) - 0.5f) * 1.2f, f = 0.8f + (len - 0.6f) * rnd(i, 451), lies = smooth((front - f) * 2) * (1 - smooth((t - dur * 0.62f) / (dur * 0.34f))), l = 0.6f * lies; if (lies > 0.03f) m.streak(SOFT, false, f * cos(a), DOWN + 0.03f, f * sin(a), l * cos(a), 0.02f, l * sin(a), 0.05f, alpha(i % 3 == 0 ? 0xFFC6DA8E : i % 3 == 1 ? 0xFF1F3413 : 0xFF8FB35A, 0.9f * lies), alpha(0xFF8FB35A, 0)); }
    }
    /** Whoever stands at x, z: a body of spray stays where they stood and is blown apart, and the water flies off to both sides. */
    private static void shoved(MagicMesh m, float u, float x, float z, int k) {
        float v = u / 8.5f; if (v >= 1) return;
        for (int i = 0; i < 16; i++) {                                            // the thick of it
            float torn = Math.max(0, u - 3.0f), side = i % 2 * 2 - 1, y0 = i < 2 ? 1.62f : i < 10 ? 0.80f + 0.18f * ((i - 2) / 2) : 0.12f + 0.27f * ((i - 10) / 2), w = i < 2 ? 0.08f : i < 6 ? 0.15f : i < 10 ? 0.27f : 0.12f, e = smooth(u * 1.5f) * (1 - smooth(torn / 3.2f)), s = 0.24f + 0.05f * torn; m.sprite(SOFT, false, x + 0.06f * u, DOWN + y0, z + side * (w + 0.13f * torn), s, i, alpha(i % 3 == 0 ? WHITE : FOG, 0.62f * e));
        }
        for (int i = 0, c = m.some(170, 60); i < c; i++) {                        // a body of spray stands where he stood, two or three ticks long, and is then blown apart to both sides
            float r0 = rnd(i, 470), r1 = rnd(i, 471) * 2 - 1, r2 = rnd(i, 472) * 2 - 1, wide = r0 < 0.38f ? 0.24f : r0 < 0.76f ? 0.48f : 0.23f, y0 = 0.05f + 1.83f * r0, torn = Math.max(0, u - 3.0f - 0.9f * rnd(i, 473)), side = r1 < 0 ? -1 : 1, go = torn * (0.03f + 0.42f * r1 * r1) * (1 + 0.10f * torn), y = DOWN + y0 + 0.05f * torn * (r0 - 0.4f) - 0.014f * torn * torn, z1 = z + wide * r1 * (1 + 0.12f * rnd(i, 475)) + side * go, x1 = x + 0.17f * r2 + 0.05f * u, l = 0.05f + 0.13f * rnd(i, 476) + 0.16f * Math.min(2.5f, torn), soft = 1 - 0.45f * Math.abs(r1), e = smooth(u * 2) * (1 - smooth((torn - 0.8f) / 3.6f)) * soft; if (y > DOWN) m.streak(SOFT, false, x1, y, z1 + side * l * 0.5f, 0, 0.06f * l - 0.02f * torn, -side * l, 0.07f + 0.10f * rnd(i, 477) * soft, alpha(i % 5 == 0 ? STEEL : i % 5 < 3 ? FOG : WHITE, 0.85f * e), alpha(FOG, 0.25f * e));
        }
        for (int s0 = -1; s0 <= 1; s0 += 2) {
            for (int i = 0; i < 3; i++) { float o = 0.80f + (0.22f + 0.10f * i) * u, y = DOWN + 0.55f + 0.45f * i - 0.012f * u * u, w = (0.62f + 0.12f * u) * (0.55f + 0.75f * rnd(i + 3 * s0 + 7 * k, 461)); if (rnd(i + 5 * s0 + 11 * k, 462) < 0.25f) continue; o -= 0.25f * (1 - w); cell(m, 1, 3, 1, 1, x - 0.25f + 0.05f * u, y, z + s0 * o, 0.08f, 0.26f + 0.05f * u, 0, 0.10f * w, (0.25f * (i - 1) + 0.5f * (rnd(i + 3 * s0 + 7 * k, 463) - 0.3f)) * w, s0 * w, (i & 1) == 0, there(RAIN, 0.60f * (1 - smooth(v * 1.8f))), there(FOG, 0.55f * (1 - smooth(v * 1.8f)))); }
            for (int i = 0; i < 60; i++) { float a = rnd(i + 40 * k, 452), f = (0.20f + 0.36f * rnd(i, 453)) * u, y = DOWN + 0.35f + 1.35f * a + 0.10f * u * (a - 0.3f) - 0.016f * u * u; if (y > DOWN) m.streak(SOFT, false, x - 0.2f + 0.25f * f, y, z + s0 * (0.62f + f), -0.10f, 0.03f * u, -s0 * 0.7f * (0.35f + 0.35f * rnd(i, 454)), 0.022f + 0.050f * rnd(i, 458) * rnd(i, 459), alpha(i % 4 == 0 ? STEEL : WHITE, 1 - v), alpha(FOG, 0)); }
        }
    }

    // ------------------------------------------------------------------ Static Snap
    /** A knot of storm no bigger than a fist flies out. On the foe it springs open into four cables of wrung-out rain; they stand round them for a moment, then snap tight and hold, their loose ends whipping. */
    private static void snap(MagicMesh m, float t, float dur, float len) {
        float hitT = 6, u = t - hitT, x0 = mix(1.2f, len, clamp((t - 1) / (hitT - 1))), end = smooth((t - dur * 0.70f) / (dur * 0.28f)), on = 1 - end;
        if (u < 0) {
            for (int i = 0; i < 14; i++) { float a = i * 2.39996f - t, q = 0.20f * (float) Math.sqrt(rnd(i, 460)), x = x0 - 0.35f * rnd(i, 461), y = q * cos(a), z = q * sin(a); drag(-1, 0); head(m, x, y, z, 0.13f + 0.12f * rnd(i, 462), 0.05f + 0.25f * rnd(i, 463) + (i < 3 ? 0.8f : 0), lineOf(m, x, y, z), i + 1400, t); }
            for (int i = 0; i < 4; i++) { float a = i * 1.7f - 0.5f * t, l = (0.8f + 0.9f * rnd(i, 464)) * smooth(t / 3); rag(m, x0 - 0.2f, 0.12f * cos(a), 0.12f * sin(a), -l, 0.12f * l * cos(a), 0.12f * l * sin(a), 0.20f, i, alpha(i % 2 == 0 ? NIGHT : STEEL, lineOf(m, x0, 0, 0))); }
            for (int i = 0; i < 30; i++) { float a = i * 2.39996f, l = 0.4f + 0.8f * rnd(i, 465), q = 0.15f + 0.25f * rnd(i, 466), x = x0 - 1.6f * rnd(i, 467); m.streak(SOFT, false, x, q * cos(a), q * sin(a), -l, 0, 0, 0.012f, alpha(i % 3 == 0 ? WHITE : FOG, lineOf(m, x, 0, 0)), alpha(FOG, 0)); }
            return;
        }
        float wide1 = u < 1.5f ? 1.75f * ease(u / 1.1f) * 1.3f : mix(1.75f, 0.85f, ease((u - 1.5f) / 0.8f)), pull = u > 2.3f ? Math.max(0, 1 - (u - 2.3f) / 5) : 0, y0 = -0.55f; wide1 += 0.07f * pull * sin(t * 6) + 0.9f * end; int n = 40;
        for (int j = 0; j < 2; j++) for (int i = 0; i <= 18; i++) { float a = i % 18 * TAU / 18, q = j * 1.3f; m.node(len + q * cos(a), DOWN + 0.015f, q * sin(a), 0.5f, 0.5f, alpha(INK, (j == 0 ? 0.6f : 0) * on)); } m.net(SOFT, false, 19);
        for (int k = 0; k < 4; k++) {
            float hy0 = y0 + (k - 1.5f) * 0.36f, lean = (k % 2 == 0 ? 0.30f : -0.36f) + 0.12f * k - 0.15f, spin = t * (k % 2 == 0 ? 0.50f : -0.42f) * (0.25f + pull) + 1.7f * k, fat = (0.17f + 0.08f * rnd(k, 470)) * (1 + 0.35f * Math.min(1, u / 2.3f)) * on;
            for (int pass = 0; pass < 3; pass++) { for (int i = 0; i <= n; i++) { float a = i * TAU / n, q = wide1 * (1 + 0.10f * sin(a * 3 + spin) * Math.min(1, wide1)) + (pass == 2 ? 0.02f : 0), y = hy0 + lean * q * sin(a + k) + 0.05f * sin(a * 5 + spin), strand = 0.5f + 0.5f * sin(a * 7 + spin * 2); m.point(len + q * cos(a), Math.max(DOWN + 0.08f, y), q * sin(a), fat * (pass == 0 ? 1.55f : pass == 1 ? 1 : 0.22f) * (0.75f + 0.35f * strand), pass == 0 ? alpha(0xFF101A28, 0.95f * on) : pass == 1 ? alpha(blend(0xFF3A5470, 0xFFB4C8D8, strand), on) : alpha(WHITE, on * strand * (0.35f + 0.65f * pull))); } m.ribbon(pass == 1 ? RIBBON : SOFT, false, pass == 1 ? 5 : 1, 0.2f * t); }
        }
        for (int k = 0; k < 5; k++) {                                             // the loose ends
            float a = k * 1.257f + 0.6f, l = (1.0f + 0.7f * rnd(k, 471)) * smooth(u / 1.5f) * (1 + 0.5f * end); for (int i = 0; i < 9; i++) { float f = i / 8f, w = 0.35f * f * sin(5 * f - t * 1.1f + k), q = wide1 + l * f; m.point(len + q * cos(a) - w * sin(a), Math.max(DOWN + 0.06f, y0 + 0.3f * sin(k * 2f) + 0.4f * f * (k % 2) - 0.5f * f * f + 0.6f * w), q * sin(a) + w * cos(a), 0.10f * (1 - f) + 0.008f, alpha(blend(0xFF22344A, FOG, f), on)); } m.ribbon(RIBBON, false, 2, 0);
        }
        for (int i = 0; i < 10; i++) { float a = i * 2.39996f, q = 0.20f * (float) Math.sqrt(rnd(i, 472)), x = len - wide1 + 0.05f, y = y0 + 0.1f + q * cos(a), z = q * sin(a) * 1.2f; drag(0, i % 2 * 2 - 1); head(m, x, y, z, (0.11f + 0.11f * rnd(i, 473)) * (1 + 0.6f * end), 0.08f + 0.25f * rnd(i, 474) + (i < 4 ? 0.7f * pull : 0), on, i + 1450, t); }      // the knot
        float flash = clamp(1 - Math.abs(u - 2.4f) / 1.5f); smash(m, len, y0 + 0.2f, u - 1.6f, 10, 2.0f, 740); if (flash > 0) { for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.3f; m.streak(SOFT, true, len + 0.6f * cos(a), y0 + 0.5f * sin(a * 2), 0.6f * sin(a), 0.9f * cos(a), 0.25f * sin(a * 3), 0.9f * sin(a), 0.03f * flash, alpha(WHITE, flash), alpha(WHITE, 0)); } }
        if (u > 2) for (int i = 0, c = m.some(110, 40); i < c; i++) { float a = i * 2.39996f, v = 0.22f + 0.5f * rnd(i, 475), w = u - 2.2f, q = 0.5f + v * w, y = y0 + (rnd(i, 476) - 0.25f) * 0.5f * w - 0.04f * w * w; if (w > 0 && w < 8 && y > DOWN) m.streak(SOFT, false, len + q * cos(a), y, q * sin(a), -0.8f * v * cos(a), 0.05f, -0.8f * v * sin(a), 0.02f + 0.035f * rnd(i, 477), alpha(i % 3 == 0 ? RAIN : WHITE, 1 - w / 8), alpha(FOG, 0)); }
        if (u > 4) for (int i = 0; i < 18; i++) { float life = frac(t * 0.13f + rnd(i, 478)), a = i * 2.39996f; m.streak(SOFT, false, len + 0.55f * cos(a), mix(y0 + 0.3f, DOWN, life * life), 0.55f * sin(a), 0, 0.18f, 0, 0.02f, alpha(RAIN, on), alpha(FOG, 0)); }
    }

    // ------------------------------------------------------------------ Squall Step
    /** Where he is on his way, 0 to 1. */
    static float stride(float t) { return ease((t - 1.3f) / 4.6f); }
    /** He goes through the rain like a ship: a bow wave opens to both sides of his way and falls over, the place he left is still a standing burst of cloud. */
    private static void step(MagicMesh m, float t, float dur, float len) {
        float T = t; boolean there = Math.abs(m.eye(0) - len) < 1.2f && Math.abs(m.eye(2)) < 0.8f && Math.abs(m.eye(1) - 1.6f - DOWN) < 0.6f; if (there) { t += 4.6f; dur += 4.6f;      // the server has put him down there already: through his own eyes the wave he pushed runs on ahead of him
            float on = 1 - smooth((T - 7) / 8), go = 9 * ease(T / 11); for (int i = 0; i < 18; i++) { float s = i % 2 * 2 - 1; int k = i / 2; float x = len + 3.0f + go - 0.55f * k, z = s * (0.35f + 0.42f * k + 0.10f * T), h = (0.45f + 0.10f * k) * (0.8f + 0.5f * rnd(i, 730)) * smooth(T / 1.5f + 0.4f); if (x > len + 2) splash(m, x, DOWN, z, 0.8f + 0.05f * k, h, k % 2 == 0, alpha(k % 3 == 0 ? STEEL : k % 3 == 1 ? FOG : RAIN, on)); }
            for (int i = 0; i < 12; i++) { float a = i * TAU / 12 + 0.26f, q = 1.7f + 0.8f * rnd(i, 731) + 0.05f * T, x = len + 2.8f + 1.0f * T * (0.6f + 0.5f * rnd(i, 732)), l = 2.2f + 1.6f * rnd(i, 733), y = 0.1f + q * 0.75f * sin(a); if (y > DOWN) rag(m, x + l, y, q * 1.25f * cos(a), -l, 0, 0, 0.42f + 0.25f * rnd(i, 734), i, alpha(blend(SLATE, RAIN, rnd(i, 735)), on * smooth((T + 0.6f) / 1.6f))); } }
        float at = len * stride(t); first = Math.abs(m.eye(0) - at) < 1.6f && Math.abs(m.eye(1) - 1.6f - DOWN) < 0.6f && Math.abs(m.eye(2)) < 0.6f; float end = smooth((t - dur * 0.52f) / (dur * 0.46f)), on = 1 - end; int n = m.some(30, 16);
        for (int j = 0; j < 3; j++) for (int i = 0; i <= n; i++) { float f = i / (float) n, x = at * f, w = (0.55f + 0.5f * (1 - f)) * (1 + 0.2f * sin(x * 3)); m.node(x, DOWN + 0.015f, (j - 1) * w, 0.5f, 0.5f, alpha(INK, (j == 1 ? 0.55f : 0) * on * smooth(f * 6) * smooth((1 - f) * 8 + 0.3f))); } m.net(SOFT, false, n + 1);
        for (int s = -1; s <= 1; s += 2) for (int pass = 0; pass < 2; pass++) {
            for (int j = 0; j < 6; j++) for (int i = 0; i <= n; i++) {
                float f = i / (float) n, x = at * f, age = clamp((at - x) / Math.max(1, len) * 1.6f + 0.05f + 0.6f * end), g = j / 5f, high = 1.55f * sin(PI * Math.min(1, 0.12f + 0.80f * age)) * (0.72f + 0.20f * sin(x * 2.3f + s) + 0.12f * sin(x * 5.1f)) * smooth(at / 2), out = 0.32f + 1.35f * age, b = -PI / 2 + 3.4f * g * (0.35f + 0.65f * age), y = DOWN + 0.03f + high * 0.5f * (1 + sin(b)), z = s * (out * (0.35f + 0.65f * g) + 0.45f * high * Math.max(0, cos(b)) * g), e = on * smooth((at - x) * 2 + 0.2f) * smooth(x * 1.2f + 0.2f) * (first ? 0.55f : 1) * near(m, x, y, z);
                m.node(x - 0.5f * g * age, y, z, pass == 0 ? 0.5f : x * 0.40f - 0.05f * t, pass == 0 ? 0.5f : g * 0.7f - 0.06f * t, pass == 0 ? alpha(blend(0xFF1D2A3B, 0xFF6C88A3, g * 0.8f + 0.1f * s), 0.88f * e * (j == 5 ? 0 : 1)) : alpha(blend(0xFF3E5873, FOG, g), e * (0.42f + 0.22f * g) * (j == 5 ? 0.5f : 1)));
            }
            m.net(pass == 0 ? SOFT : FLAME, false, n + 1);
        }
        for (int i = 0; i < 26; i++) { float x = len * (i + 0.7f * rnd(i, 496)) / 26, age = clamp((at - x) / Math.max(1, len) * 1.6f + 0.05f + 0.6f * end), s = (i & 1) * 2 - 1, high = 1.55f * sin(PI * Math.min(1, 0.12f + 0.80f * age)) * (0.72f + 0.20f * sin(x * 2.3f + s) + 0.12f * sin(x * 5.1f)) * smooth(at / 2), e = on * smooth((at - x) * 2) * near(m, x, 0, 0) * (first ? 0 : 1); if (e > 0.03f) splash(m, x - 0.3f * age, DOWN + 0.55f * high, s * (0.35f + 1.35f * age), 0.5f + 0.3f * rnd(i, 497), 0.32f + 0.30f * high * rnd(i, 498), (i & 2) == 0, alpha(i % 3 == 0 ? FOG : RAIN, e)); }      // its torn crest
        for (int i = 0, c = m.some(170, 60); i < c; i++) { float f = rnd(i, 480), x = len * f, age = t - 1.3f - 4.6f * (1 - (float) Math.cbrt(Math.max(0, 1 - f))), s = (i & 1) * 2 - 1, v = 0.12f + 0.26f * rnd(i, 481); if (age < 0 || age > 9) continue; float y = DOWN + 0.4f + (0.18f + 0.26f * rnd(i, 482)) * age - 0.032f * age * age, z = s * (0.4f + v * age); if (y > DOWN) m.streak(SOFT, false, x - 0.1f * age, y, z, -0.55f, -0.10f + 0.03f * age, -0.6f * s * v, 0.016f + 0.035f * rnd(i, 483) * rnd(i, 484), alpha(i % 3 == 0 ? RAIN : WHITE, (1 - age / 9) * near(m, x, y, z)), alpha(FOG, 0)); }
        for (int i = 0; i < 26; i++) { float a = i * 2.39996f, q = 0.75f * (float) Math.sqrt(rnd(i, 485)), y = DOWN + 0.2f + 1.5f * rnd(i, 486), go = 0.10f * t, x = q * cos(a) + go * 0.8f - 0.75f, z = q * sin(a) * (1.3f + 0.10f * t), s = (0.18f + 0.30f * rnd(i, 487)) * ease(t / 1.6f) * (1 + 0.05f * t); drag(1, 0); head(m, x, y, z, s, 0.06f + 0.16f * (y - DOWN) + 0.10f * rnd(i, 488), (1 - smooth((t - 2 - 3 * rnd(i, 489)) / 6)) * (first ? 0 : smooth((t - 0.8f) / 1.5f)), i + 1500, t); }
        if (t < 9) for (int i = 0; i < 9; i++) { float a = i * 2.39996f, l = (1.0f + 1.6f * rnd(i, 490)) * clamp(at / 2) * (1 - smooth((t - 5) / 4)), x = at - 0.25f, y = -0.35f + 0.75f * cos(a), z = 0.5f * sin(a); if (l > 0.1f) rag(m, x, y, z, -l, 0.05f, 0.15f * l * sin(a), 0.26f + 0.2f * rnd(i, 491), i, alpha(blend(SLATE, FOG, rnd(i, 492)), first ? 0 : 0.9f)); }
        if (first && t < 9) for (int i = 0; i < 5; i++) { float v = frac(t * 0.3f + i * 0.2f), s0 = (i & 1) * 2 - 1; splash(m, at + 3.2f - 1.2f * v, DOWN, s0 * (0.9f + 1.4f * v), 0.7f, 0.55f * sin(PI * (0.15f + 0.85f * v)), (i & 2) == 0, alpha(RAIN, (1 - v) * (1 - smooth((t - 5) / 3)))); }
        if (first && t < 9) for (int i = 0; i < 60; i++) { float a = i * 2.39996f, life = frac(t * 0.33f + rnd(i, 494)), q = 0.75f + 1.3f * rnd(i, 495), x = at + 6.5f - 6 * life; m.streak(SOFT, false, x, q * cos(a) * 0.8f, q * sin(a) * 1.2f, 1.3f, 0, 0, 0.012f, alpha(i % 3 == 0 ? STEEL : WHITE, smooth(t / 1.5f) * (1 - smooth((t - 5) / 4)) * smooth(life * 3) * 0.85f), alpha(FOG, 0)); }
        for (int i = 0; i < 14; i++) { float x = len * (i + 0.6f * rnd(i, 493)) / 14, v = (t - 1.3f - 4.6f * (1 - (float) Math.cbrt(Math.max(0, 1 - x / len)))) / 7, s = (i & 1) * 2 - 1; if (v > 0 && v < 1) splash(m, x, DOWN, s * (0.6f + 1.5f * v), 0.65f + 0.4f * v, 0.55f * sin(PI * (0.2f + 0.8f * v)), (i & 2) == 0, alpha(FOG, (1 - v) * near(m, x, DOWN, 0))); }
    }

    // ------------------------------------------------------------------ Hailstone Volley
    /** All five stones in one drawing. */
    private static void hail(MagicMesh m, float t, float dur, float len) {
        for (int k = 0; k < 5; k++) { float off = (k - 2) * 0.12f; stone(m, t - (k * 2 % 5) * 0.45f, dur, len, off, Math.abs(off) * 0.5f, k); }
    }
    /** A hailstone as big as a head: milky, lumpy, grown in rings, spinning, with a cold torn trail. It bursts into lumps that jump over the ground. */
    private static void stone(MagicMesh m, float t, float dur, float len, float turn, float rise, int k) {
        if (t < 0) return; float hitT = dur * 0.55f, f = clamp((t - 1) / (hitT - 1)), d = mix(1.0f, len, f), x = d * cos(turn), z = d * sin(turn) * 1.6f, y = d * rise * 0.35f + 0.9f * sin(PI * f) * (0.5f + 0.2f * k % 2) - 0.9f * f * f, u = t - hitT, c = cos(turn), s = sin(turn);
        if (u < 0) {
            float e = first && x < 2.6f ? 0 : 1; lump(m, x, y, z, 0.34f + 0.07f * rnd(k, 500), t * 0.55f + k, k, e);
            for (int i = 0; i < 3; i++) { float a = i * 2.1f + t * 0.3f, l = (1.1f + 0.9f * rnd(i + 5 * k, 501)) * smooth(t / 3); rag(m, x - 0.1f, y + 0.15f * cos(a), z + 0.15f * sin(a), -l * c, 0.10f * l, -l * s, 0.22f + 0.12f * rnd(i, 502), i + k, alpha(blend(SLATE, FOG, 0.4f + 0.5f * rnd(i, 503)), 0.9f * e)); }
            for (int i = 0; i < 16; i++) { float a = i * 2.39996f, q = 0.15f + 0.3f * rnd(i, 504), b = 1.9f * rnd(i + 30 * k, 505); m.streak(SOFT, false, x - b * c, y + q * cos(a), z - b * s + q * sin(a), -0.7f * c, 0.06f, -0.7f * s, 0.012f + 0.012f * rnd(i, 506), alpha(WHITE, e * (1 - b / 2.4f)), alpha(FOG, 0)); }
        } else if (u < 8) {
            float g = u / 8; for (int i = 0; i < 6; i++) { float a = i * 1.05f + k, v = 0.12f + 0.16f * rnd(i + 9 * k, 507), h = y + (0.10f + 0.30f * rnd(i, 508)) * u - 0.055f * u * u; h = Math.max(DOWN + 0.07f, h < DOWN ? DOWN + 0.35f * Math.abs(sin(u * 0.9f + i)) * (1 - g) : h); lump(m, x + v * u * cos(a), h, z + v * u * sin(a), (0.11f + 0.13f * rnd(i, 509)) * (1 - smooth((g - 0.6f) / 0.4f)), u + i, i + k, 1); }
            for (int i = 0; i < 20; i++) { float a = i * 2.39996f, v = 0.25f + 0.5f * rnd(i + k, 510), q = v * u * 0.7f, h = y + (rnd(i, 511) - 0.2f) * q - 0.03f * u * u; if (h > DOWN) m.streak(SOFT, false, x + q * cos(a), h, z + q * sin(a), -0.4f * v * cos(a), 0.05f, -0.4f * v * sin(a), 0.035f + 0.05f * rnd(i, 512), alpha(i % 3 == 0 ? FOG : WHITE, 1 - g), alpha(FOG, 0)); }
            if (u < 5) splash(m, x, y - 0.45f - 0.1f * u, z, 0.9f + 0.26f * u, 1.0f, (k & 1) == 0, alpha(i3(k), 1 - u / 5));
        }
    }
    private static int i3(int k) { return k % 2 == 0 ? RAIN : FOG; }
    /** A milky lump: rounded, dented, cloudy white where the light falls, blue-grey below; two darker rings show how it grew. */
    private static void lump(MagicMesh m, float x, float y, float z, float s, float a, int id, float on) {
        if (s < 0.01f || on < 0.03f) return; float ca = cos(a), sa = sin(a), cb = cos(a * 0.6f + id), sb = sin(a * 0.6f + id); int rows = s > 0.2f ? 7 : 4, n = s > 0.2f ? 10 : 6;
        for (int j = 0; j <= rows; j++) for (int i = 0; i <= n; i++) {
            float b = PI * j / rows, w = i % n * TAU / n, px = sin(b) * cos(w), py = cos(b), pz = sin(b) * sin(w), dent = 1 + 0.20f * sin(px * 4.6f + id) * sin(py * 4.2f + 1) + 0.16f * sin(pz * 6 + 2 * id) * sin(px * 5), ry = py * ca - pz * sa, rz = py * sa + pz * ca, rx = px * cb - rz * sb, r2 = px * sb + rz * cb, sun = clamp(0.5f + 0.62f * ry - 0.28f * r2 - 0.1f * rx), ring = 0.5f + 0.5f * sin(b * 5 + 0.8f * sin(w + id));
            m.node(x + rx * s * dent, y + ry * s * dent, z + r2 * s * dent, 0.5f, 0.5f, alpha(blend(blend(0xFF2A3D54, 0xFFE9F2F7, smooth(sun * 1.05f - 0.08f)), 0xFF5D7C9B, 0.60f * smooth(ring * 2.2f - 1.1f)), on));
        }
        m.net(SOFT, false, n + 1);
    }

    // ------------------------------------------------------------------ Tempest Barrage
    /** One blow; the server sends one for each foe. */

    private static void crown(MagicMesh m, float t, float dur, float r) {
        blow(m, t, 0, 0, 0);
    }
    /** One single drop as big as a man falls out of a low rag of cloud. It strikes and a crown of water stands round the foe, with a thin jet out of its middle. */
    private static void blow(MagicMesh m, float t, float ox, float oz, int k) {
        if (t < 0 || t > 14) return; float hit = 2.6f, u = t - hit, top = 7.4f, on = 1 - smooth((t - 9.5f) / 4.5f), g = clamp(u / 9);
        for (int i = 0, c = m.some(26, 12); i < c; i++) { float a = i * 2.39996f, q = (float) Math.sqrt((i + 0.5f) / c), x = ox + 1.9f * q * cos(a) - 0.3f + 0.05f * t, z = oz + 1.3f * q * sin(a), s = (0.30f + 0.60f * rnd(i + 30 * k, 520) * rnd(i, 521)) * ease((t + 1) / 2.4f), y = top + 0.55f * rnd(i, 522) * (1 - q * q); drag(1, 0.3f); head(m, x, y, z, s, 0.03f + 0.30f * (y - top) + 0.12f * rnd(i, 523) + 0.6f * clamp(1 - Math.abs(t - 1) / 1.5f) * rnd(i, 524), on, i + 1600 + 40 * k, t); }
        for (int j = 0; j < 3; j++) for (int i = 0; i <= 18; i++) { float a = i % 18 * TAU / 18, q = j * (0.5f + 0.9f * smooth(t / 4)); m.node(ox + q * cos(a), 0.015f, oz + q * sin(a), 0.5f, 0.5f, alpha(INK, (j == 2 ? 0 : 0.6f) * smooth(t / 2) * on)); } m.net(SOFT, false, 19);
        if (u < 0.5f) {                                                           // the drop: round below, drawn out to a thread above
            float f = clamp((t + 0.2f) / hit), y0 = mix(top, 0.5f, f * f); int n = 10; for (int pass = 0; pass < 2; pass++) { for (int j = 0; j < 8; j++) for (int i = 0; i <= n; i++) { float v = j / 7f, a = i % n * TAU / n, q = (0.50f + 0.07f * sin(a * 3 + v * 9 - t * 2)) * (v < 0.3f ? (float) Math.sqrt(Math.max(0, 1 - (1 - v / 0.3f) * (1 - v / 0.3f))) : (float) Math.pow(1 - (v - 0.3f) / 0.7f, 1.8f)), y = Math.min(top, y0 - 0.5f + 6.0f * v * v + 0.7f * v); float sun = 0.5f + 0.5f * (cos(a) * -0.5f + sin(a) * -0.8f); m.node(ox + q * cos(a), y, oz + q * sin(a), pass == 0 ? 0.5f : v * 0.9f - 0.3f * t, pass == 0 ? 0.5f : (float) i / n + 0.7f * v, pass == 0 ? alpha(blend(0xFF101C2B, 0xFF6787A8, sun), 0.96f * (1 - 0.8f * v)) : alpha(blend(0xFF2F475F, RAIN, sun * sun), 0.6f * (1 - v))); } m.net(pass == 0 ? SOFT : STREAK, false, n + 1); }
            for (int i = 0; i < 24; i++) { float a = i * 2.39996f, q = 0.3f + 0.5f * rnd(i, 525), y = Math.min(top, y0 + 0.5f + 4 * rnd(i, 526)); m.streak(SOFT, false, ox + q * cos(a), y, oz + q * sin(a), 0, 1.0f, 0, 0.016f, alpha(WHITE, 0.9f), alpha(FOG, 0)); }
        }
        if (u <= 0) return; float grow = ease(u / 4.5f), rise = sin(PI * Math.min(1, 0.06f + 0.94f * (float) Math.pow(clamp(u / 9.5f), 0.7f))); int n = m.some(40, 24);
        for (int pass = 0; pass < 2; pass++) {                                    // the crown: a thin wall that leans out, its rim drawn up into points
            for (int j = 0; j < 5; j++) for (int i = 0; i <= n; i++) { float a = i % n * TAU / n, v = j / 4f, p = Math.abs(sin(a * 5.5f + k)), tip = (1 - p) * (1 - 0.5f * p), h = 1.75f * rise * (0.66f + 0.18f * sin(a * 2 + k) + 0.42f * tip * v), q = 0.45f + 0.95f * grow + 0.85f * v * v * v * (0.5f + grow) + 0.06f * tip * v, x = ox + q * cos(a), z = oz + q * sin(a), y = 0.03f + h * v, sun = 0.5f + 0.5f * (cos(a) * -0.5f + sin(a) * 0.8f), e = on * (1 - smooth((u - 6) / 3.5f)) * near(m, x, y, z); m.node(x, y, z, pass == 0 ? 0.5f : i * 3f / n + 0.08f * sin(v * 5 + i), pass == 0 ? 0.5f : v - 0.1f * u, pass == 0 ? alpha(blend(0xFF1B2C40, 0xFF7F9FBC, 0.50f * v + 0.5f * sun), e * (0.92f - 0.42f * v)) : alpha(blend(0xFF3C566F, RAIN, 0.15f + 0.35f * sun + 0.5f * v * v), e * (0.42f + 0.38f * v))); }
            m.net(pass == 0 ? SOFT : STREAK, false, n + 1);
        }
        for (int i = 0; i < 11; i++) { float a = (i * PI - k) / 5.5f, h = 1.75f * rise * (0.66f + 0.18f * sin(a * 2 + k) + 0.42f), q = 0.45f + 0.95f * grow + 0.85f * (0.5f + grow) + 0.06f, e = on * (1 - smooth((u - 5) / 3)) * near(m, ox + q * cos(a), h, oz + q * sin(a)); m.sprite(SOFT, false, ox + q * cos(a), 0.03f + h, oz + q * sin(a), 0.15f + 0.05f * rnd(i, 533), 0, alpha(0xFF9DB8CE, e)); m.sprite(SOFT, false, ox + q * cos(a) - 0.03f, 0.08f + h, oz + q * sin(a) - 0.03f, 0.07f, 0, alpha(WHITE, e)); }      // beads on its points
        for (int i = 0; i < 11; i++) { float a = (i * PI - k) / 5.5f, v = 0.16f + 0.10f * rnd(i + k, 527), q = 1.0f + 0.95f * grow + v * u, y = 1.1f + (0.42f + 0.16f * rnd(i, 528)) * u - 0.058f * u * u; if (y > 0.04f) { m.streak(SOFT, false, ox + q * cos(a), y, oz + q * sin(a), -0.9f * v * cos(a), -0.30f + 0.08f * u, -0.9f * v * sin(a), 0.07f + 0.05f * rnd(i, 529), alpha(WHITE, 1 - smooth(g * 1.3f - 0.3f)), alpha(FOG, 0)); } }
        float jet = clamp((u - 2.5f) / 6); if (jet > 0 && jet < 1) { float h = 2.6f * sin(PI * jet); for (int i = 0; i < 5; i++) m.point(ox, 0.03f + h * i / 4, oz, 0.15f * (1 - 0.8f * i / 4f), alpha(i == 0 ? STEEL : RAIN, 0.9f)); m.ribbon(SOFT, false, 1, 0); m.sprite(SOFT, false, ox, 0.12f + h * 1.08f, oz, 0.14f, 0, alpha(WHITE, 0.95f)); }
        for (int i = 0; i < 5; i++) { float a = i * 1.257f + k, h = 0.55f * rise; if (h > 0.04f) splash(m, ox + (0.7f + 1.1f * grow) * cos(a), 0, oz + (0.7f + 1.1f * grow) * sin(a), 0.75f, h, (i & 1) == 0, alpha(FOG, on * (1 - g))); }
        for (int i = 0, c = m.some(40, 16); i < c; i++) { float a = i * 2.39996f, v = 0.15f + 0.45f * rnd(i + 7 * k, 530), q = 0.6f + v * u, y = (0.25f + 0.35f * rnd(i, 531)) * u - 0.05f * u * u; if (y > 0.03f) m.streak(SOFT, false, ox + q * cos(a), y, oz + q * sin(a), -0.6f * v * cos(a), -0.12f + 0.06f * u, -0.6f * v * sin(a), 0.018f + 0.035f * rnd(i, 532), alpha(i % 3 == 0 ? RAIN : WHITE, 1 - g), alpha(FOG, 0)); }
    }

    // ------------------------------------------------------------------ Heaven's Wrath Typhoon
    private static final float WIND_UP = 130;
    private static float skyAt(float a, float q, float turn) { return 0.5f + 0.5f * sin(2 * a - 2 * turn + 3.1f * (float) Math.log(q + 1.5f)); }
    /** The whole sky begins to turn: arms of black cloud as wide as the fight are wound in round one open eye right over him; it sinks and turns faster. Then it comes down three times, as walls of rain that run out from the eye, and is torn open to daylight. t counts through; the wind-up lasts up ticks, the release after that. */
    private static void typhoon(MagicMesh m, float t, float up, float after, float r) {
        float u = t - up, come = smooth(t / (up * 0.55f)), low = smooth((t - up * 0.35f) / (up * 0.6f)), end = u > 0 ? smooth((u - 26) / (after - 28)) : 0, slam = u > 0 ? Math.max(0, 1 - Math.abs(u - 1.5f) / 3) + 0.8f * Math.max(0, 1 - Math.abs(u - 11.5f) / 3) + 0.8f * Math.max(0, 1 - Math.abs(u - 21.5f) / 3) : 0;
        float turn = 0.006f * t + 0.00022f * Math.min(t, up) * Math.min(t, up) + 0.062f * Math.max(0, u), eyeR = r * mix(0.62f, 0.30f, low) * (1 + 1.6f * end), reach = r * 2.6f, high = mix(17, 11.5f, low) - 1.8f * slam + 5 * end; int n = m.some(64, 36), rows = 11;
        for (int j = 0; j < rows; j++) for (int i = 0; i <= n; i++) {             // the ceiling of cloud, seen from below: black arms, blue-grey gaps, bright round the eye
            float v = j / (rows - 1f), q = mix(eyeR, reach, v * v * 0.55f + v * 0.45f), a = i % n * TAU / n, arm = skyAt(a, q, turn), there = smooth(come * 1.5f - 0.5f * v - 0.35f * (1 - arm)) * (j == 0 || j == rows - 1 ? 0 : 1) * (1 - smooth(end * 1.6f - 0.5f * arm)), y = high + 2.4f * (1 - v) * (1 - v) * (j < 2 ? 1.5f : 0) - 2.4f * v * v - 1.3f * arm * arm, l = clamp(0.62f * (1 - arm) + 0.40f * smooth(1 - v * 4) + 0.06f * sin(a * 9 + q));
            m.node(q * cos(a), y, q * sin(a), 0.5f, 0.5f, alpha(blend(blend(0xFF111A27, 0xFF35485E, l * 1.7f), 0xFF9DB2C6, l * 1.7f - 1), 0.97f * there));
        }
        m.net(SOFT, false, n + 1);
        for (int i = 0, c = m.some(360, 140); i < c; i++) {                       // heads along the arms, small at the eye, huge at the rim
            float v = (i + 0.5f) / c, q = eyeR * 1.02f + (reach * 0.92f - eyeR) * (float) Math.pow(v, 0.95f), side0 = (i & 1) * PI, a = turn - 1.55f * (float) Math.log(q + 1.5f) + side0 + PI * 0.25f + (rnd(i, 540) - 0.5f) * 1.5f, grow = smooth(come * 1.6f - 0.6f * v - 0.15f * rnd(i, 541)), s = (0.7f + 0.075f * q + 1.9f * rnd(i, 542) * rnd(i, 543)) * grow, y = high - 0.7f - 2.4f * v * v - 1.2f * rnd(i, 544) + (q < eyeR * 1.35f ? 1.4f * rnd(i, 545) : 0), out = q * (1 + 0.9f * end * rnd(i, 546)); boolean lip = q < eyeR * 1.4f;
            drag(sin(a), -cos(a)); head(m, out * cos(a), y, out * sin(a), s, (lip ? 0.34f + 0.22f * rnd(i, 547) : 0.05f + 0.20f * rnd(i, 547) * rnd(i, 548)) + 0.10f * (cos(a) * 0.6f - sin(a) * 0.8f) + (rnd(i + 97 * (int) (t / 6), 549) > 0.985f ? 0.8f : 0) * low, grow * (1 - smooth(end * 1.7f - 0.6f * rnd(i, 550))), i + 1800, t);
        }
        for (int i = 0; i < 40; i++) {                                            // the wall of the eye: a closed ring of lit heads that leans inwards and turns
            float a = i * TAU / 40 + turn * 1.15f + 0.10f * (rnd(i, 565) - 0.5f), row = i & 1, q = eyeR * (1.00f + 0.16f * row + 0.05f * rnd(i, 566)), grow = smooth(low * 1.8f - 0.5f * rnd(i, 567)), s = (1.35f + 1.3f * rnd(i, 568) * rnd(i, 569)) * grow; drag(sin(a), -cos(a)); head(m, q * cos(a), high + 1.5f - 1.7f * row + 0.5f * rnd(i, 566), q * sin(a), s, 0.30f + 0.18f * rnd(i, 568) + 0.12f * (cos(a) * 0.6f - sin(a) * 0.8f), grow * (1 - smooth(end * 1.8f)), i + 2300, t);
        }
        for (int i = 0; i < 34; i++) { float a = i * 2.39996f + turn * 1.25f, q = eyeR * (1.2f + 2.6f * rnd(i, 551)), l = (3 + 5 * rnd(i, 552)) * low, x = q * cos(a), z = q * sin(a), y = high - 1.6f; if (l > 0.3f) rag(m, x, y, z, 0.75f * l * sin(a), -0.75f * l, -0.75f * l * cos(a), (0.9f + 1.0f * rnd(i, 553)) * low, i, alpha(blend(NIGHT, STEEL, 0.2f + 0.5f * rnd(i, 554)), (1 - smooth(end * 2)) * near(m, x, y, z))); }
        // daylight falls through the eye onto him
        for (int i = 0; i < 9; i++) { float a = i * 2.39996f + 0.02f * t, q = eyeR * 0.55f * (float) Math.sqrt(rnd(i, 555)), e = low * (1 - smooth(end * 2)) * (first ? 0.10f : 0.17f) * (0.6f + 0.4f * sin(t * 0.09f + i)); m.streak(SOFT, true, 0.6f * q * cos(a), 0.05f, 0.6f * q * sin(a), q * 0.8f * cos(a) + 1.6f, high + 1, q * 0.8f * sin(a) - 1.6f, 0.5f + 0.5f * rnd(i, 556), alpha(0xFFFFF6DC, 0), alpha(0xFFFFF6DC, e)); }
        for (int j = 0; j < 4; j++) for (int i = 0; i <= 32; i++) { float a = i % 32 * TAU / 32, q = (j == 0 ? 0.30f : j == 1 ? 0.55f : j == 2 ? 1.0f : 1.5f) * r; m.node(q * cos(a), 0.015f, q * sin(a), 0.5f, 0.5f, alpha(INK, (j == 1 ? 0.35f : j == 2 ? 0.5f : 0) * come * (1 - smooth(end)))); } m.net(SOFT, false, 33);
        for (int i = 0, c = m.some(300, 110); i < c; i++) {                       // rain and wind run round him, never into the eye
            float life = frac(t * (0.09f + 0.05f * low) + rnd(i, 557)), a = i * 2.39996f + turn * 1.6f + 0.9f * life, q = eyeR * 1.05f + (r * 1.25f - eyeR) * (float) Math.sqrt(rnd(i, 558)), y = (high - 1.5f) * (1 - life), h = 0.8f + 1.4f * rnd(i, 559), lie = 0.35f + 1.1f * low, x = q * cos(a), z = q * sin(a), e = low * (1 - smooth(end * 1.5f)) * near(m, x, y, z); m.streak(SOFT, false, x, y, z, h * lie * sin(a), h, -h * lie * cos(a), 0.022f + 0.030f * rnd(i, 560), alpha(i % 3 == 0 ? WHITE : i % 5 == 1 ? STEEL : RAIN, e), alpha(FOG, 0));
        }
        if (u < 0) for (int i = 0; i < 24; i++) { float a = i * 2.39996f - turn * 1.8f, q = r * (0.30f + 0.65f * rnd(i, 561)), life = frac(t * 0.06f + rnd(i, 562)), l = 1.6f + 2 * rnd(i, 563); a += 1.2f * life; surgeAlong(m, q * cos(a), q * sin(a), sin(a), -cos(a), l * low, 0.5f + 0.4f * rnd(i, 564), alpha(FOG, 0.8f * low * sin(PI * life) * near(m, q * cos(a), 0.2f, q * sin(a))), (i & 1) == 0); }
        if (u >= 0) for (int k = 0; k < 3; k++) wallOf(m, u - 10 * k, r, eyeR, high, k);
    }
    /** A tongue of driven spray on the ground along dx, dz. */
    private static void surgeAlong(MagicMesh m, float x, float z, float dx, float dz, float l, float w, int tint, boolean over) { if (l < 0.1f) return; int k = there(tint, (tint >>> 24) / 255f); cell(m, 2, 3, 1, 1, x, 0.16f, z, -dz * w, 0, dx * w, dx * l / 2, 0.12f, dz * l / 2, over, k, k); }
    /** One of the three blows: a round wall of rain drops from the rim of the eye, hits the ground and runs out to r. */
    private static void wallOf(MagicMesh m, float u, float r, float eyeR, float high, int k) {
        if (u < 0 || u > 15) return; float down = clamp(u / 2.2f), run = ease((u - 1.6f) / 11), q0 = mix(eyeR * 0.85f, r * 1.02f, run), top = mix(high - 1, 3.4f, smooth((u - 1) / 5)) * (1 - 0.75f * smooth((u - 6) / 9)), on = 1 - smooth((u - 9) / 6); int n = m.some(44, 26);
        for (int pass = 0; pass < 2; pass++) {
            for (int j = 0; j < 5; j++) for (int i = 0; i <= n; i++) { float a = i % n * TAU / n, v = j / 4f, rag = 1 + 0.05f * sin(a * 5 + k * 2) + 0.03f * sin(a * 11 - k), foot0 = u < 2.2f ? top * (1 - down * down) : 0.03f, y = foot0 + (top - foot0) * v * (0.80f + 0.20f * sin(a * 7 + k) * v), q = q0 * rag + 0.9f * (1 - v) * (1 - v) - 0.5f * v, x = q * cos(a), z = q * sin(a), sun = 0.5f + 0.35f * sin(a * 9 + 2 * sin(a * 4)) + 0.15f * cos(a), e = on * near(m, x, y, z) * (first ? 0.7f : 0.55f + 0.45f * smooth(1.2f - 1.4f * (x * m.eye(0) + z * m.eye(2)) / Math.max(1, q * len(m.eye(0), 0, m.eye(2))))); m.node(x, y, z, pass == 0 ? 0.5f : i * 22f / n - 0.10f * u + 0.10f * sin(v * 4 + a * 6), pass == 0 ? 0.5f : v, pass == 0 ? alpha(blend(0xFF17222F, 0xFF587390, sun), e * (j == 4 ? 0 : 0.86f)) : alpha(blend(0xFF3C566F, RAIN, sun * sun), e * (j == 4 ? 0 : 0.62f - 0.25f * v))); }
            m.net(pass == 0 ? SOFT : STREAK, false, n + 1);
        }
        if (u > 1.8f) for (int i = 0, c = 26; i < c; i++) { float a = TAU * (i + 0.6f * rnd(i + 9 * k, 570)) / c, h = (1.0f + 1.1f * rnd(i, 571)) * (1 - 0.5f * run) * smooth((u - 1.6f) / 1.5f), q = q0 + 0.7f, x = q * cos(a), z = q * sin(a); splash(m, x, 0, z, 1.7f + 0.8f * run, h, (i & 1) == 0, alpha(i % 3 == 0 ? FOG : RAIN, on * near(m, x, 0.5f, z))); }
    }
}
