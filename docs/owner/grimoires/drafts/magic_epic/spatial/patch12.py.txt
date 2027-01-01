s=open('HqSpatial.java').read()
def r(a,b):
    global s
    assert s.count(a)==1,(s.count(a),a[:110]); s=s.replace(a,b)
def block(a,b,new):
    global s
    i=s.index(a); j=s.index(b,i); s=s[:i]+new+s[j:]
r('"archangel_shootdown", "archangel_destruction"};','"archangel_shootdown", "archangel_destruction", "blackout", "myriad_black", "domination"};')
r("case 8 -> falling(m, t, dur, len, p); default","case 8 -> falling(m, t, dur, len, p); case 9 -> blackout(m, t, dur, len, p); case 10 -> myriad(m, t, dur, len, p); default")
r("case 8 -> fallen(m, t, dur, p); default","case 8 -> fallen(m, t, dur, p); case 11 -> grasp(m, t, dur, p); default")
r("    // ------------------------------------------------------------------ everybody",'''    // ------------------------------------------------------------------ Valtos: dark, sneaking, many small openings
    private static final int SOOT = 0xFF08060C, SMUT = 0xFF1C1624, ASH = 0xFF63566F, PALE = 0xFFBDB2C9;
    /** A rag of black matter that stands on the ground and leans over the one it hides; {@code rise} 0..1 how high, {@code lean} 1 = shut over the head, -1 = thrown open. */
    private static void rag(MagicMesh m, float x, float g, int k, int n, float rise, float lean, float p) {
        if (rise < 0.03f) return; float a = TAU * (k + 0.5f * rnd(k, 221)) / n, tall = p * (1.65f + 0.75f * rnd(k, 222)) * rise, w = p * (0.42f + 0.16f * rnd(k, 223)), tw = 0.7f * (rnd(k, 224) - 0.5f);
        for (int o = 0; o < 2; o++) { for (int j = 0; j <= 5; j++) { float h = j / 5f, R = p * (0.86f - 0.62f * lean * h * h + 0.10f * (rnd(j + 6 * k, 225) - 0.5f)), b = a + tw * h, v = w * (j == 5 ? 0.04f : (1 - 0.65f * h * h) * (0.8f + 0.4f * rnd(j + 6 * k, 226))) / Math.max(0.3f, R), e = o == 0 ? -v : v * 0.72f, y = g + tall * h; int c = o == 0 ? blend(SOOT, SMUT, h) : blend(SMUT, ASH, h * h);
            flat(m, x + cos(b + e) * R, y, sin(b + e) * R, c); flat(m, x + cos(b + v) * (R + 0.01f * o), y, sin(b + v) * (R + 0.01f * o), c); } m.net(SOFT, false, 2); }
    }
    /** The black it comes out of and goes back into: an uneven puddle with a dry, torn edge. */
    private static void puddle(MagicMesh m, float x, float y, float r, int seed) {
        if (r < 0.05f) return; int n = m.some(18, 11); for (int o = 0; o < 2; o++) { for (int i = 0; i <= n; i++) { float a = TAU * i / n, R = r * (0.72f + 0.50f * rnd(i % n, seed)); flat(m, x + cos(a) * R * (o == 0 ? 1.10f : 1), y + 0.004f * o, sin(a) * R * (o == 0 ? 1.10f : 1), o == 0 ? SMUT : SOOT); flat(m, x, y + 0.004f * o, 0, SOOT); } m.net(SOFT, false, 2); }
        for (int i = 0; i < 6; i++) { float a = TAU * (i + 0.6f * rnd(i, seed + 1)) / 6, R = r * (1.2f + 0.7f * rnd(i, seed + 2)), w = 0.10f * r; flat(m, x + cos(a) * R, y, sin(a) * R, SMUT); flat(m, x + cos(a) * R, y, sin(a) * R, SMUT); flat(m, x + cos(a) * r * 0.6f - sin(a) * w, y, sin(a) * r * 0.6f + cos(a) * w, SOOT); flat(m, x + cos(a) * r * 0.6f + sin(a) * w, y, sin(a) * r * 0.6f - cos(a) * w, SOOT); m.net(SOFT, false, 2); }
    }
    /** A small sly opening: hangs askew, dark inside, blinks open and shut. */
    private static void peep(MagicMesh m, float x, float y, float z, float r, float open, int seed, float vx, float vy, float vz) { if (open < 0.02f) return; sly = true; pointed = 0.55f; hollow(m, x, y, z, r, r * open * (0.45f + 0.25f * rnd(seed, 231)), 0.9f + 1.4f * rnd(seed, 232), seed, 0, vx, vy, vz, false); sly = false; pointed = 0; }
    /** Blackout: black rags close over all of them, the black runs along the ground from one small opening to the next, stands up again at the other end and is thrown open there. */
    private static void blackout(MagicMesh m, float t, float dur, float len, float p) {
        float g = -0.96f, in = ease((t + 1.2f) / 2.6f), sink = 1 - smooth((t - 4) / 5), up = ease((t + 1.5f) / 3), off = 1 - smooth((t - 13) / 8), open = smooth((t - 4.5f) / 5);
        puddle(m, 0, g, 1.25f * p * in * (1 - smooth((t - 8) / 8)), 227); puddle(m, len, g, 1.35f * p * up * (1 - smooth((t - 16) / 7)), 228);
        for (int k = 0; k < 9; k++) { rag(m, 0, g, k, 9, in * sink, 1, p); rag(m, len, g, k + 9, 9, up * off * (1 - 0.35f * open), mix(1, -1.1f, open), p); }
        for (int i = 0; i < 8; i++) {                                          // the way between: they open one after the other, never two alike
            float f = (i + 0.7f * rnd(i, 233)) / 8, a = t - 1 - 7 * f, o = smooth(a / 1.6f) * (1 - smooth((a - 4.5f) / 2)), x = mix(1.6f, len - 1.6f, f), z = (i % 2 == 0 ? 1 : -1) * (0.25f + 1.1f * rnd(i, 234)), y = -0.45f + 1.3f * rnd(i, 235); if (a <= 0) continue;
            peep(m, x, y, z, 0.30f + 0.30f * rnd(i, 236), o, 240 + i, 0.5f, -0.2f, 0); float d = clamp(a / 3), w = 1.5f; if (a < 5) pull(m, x - w * (1 - d), g + 0.03f, z * 0.4f, x + w * d, g + 0.03f, z * 0.4f, 0.10f * (1 - a / 5), 0.05f, SOOT, SMUT, 4);
        }
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = (t - 4.5f - 3 * rnd(i, 237)) / (8 + 6 * rnd(i, 238)); if (a <= 0 || a >= 1) continue; float b = TAU * rnd(i, 239), R = p * (0.9f + 1.5f * ease(a)), y = g + p * (0.4f + 1.5f * rnd(i, 240)) * (1 - a * a), h = 0.20f * (1 - a); pull(m, len + cos(b) * R, y, sin(b) * R, len + cos(b) * (R + h), y + h * 0.6f, sin(b) * (R + h), 0.05f * (1 - a), 0, SOOT, ASH, 2); }
    }
    /** Myriad Black, one of five: round a place in front of him small openings blink open, and out of each a black spike stabs to the middle. The next cast does it further off. */
    private static void myriad(MagicMesh m, float t, float dur, float len, float p) {
        int s = Math.round(len) * 5; float in = ease((t - 0.8f) / 1.6f), back = smooth((t - 4) / 3);
        for (int i = 0; i < 4; i++) { float a = TAU * (i + 0.55f * rnd(i + s, 251)) / 4 + len, R = p * (1.35f + 0.75f * rnd(i + s, 252)), x = len - 0.3f - 1.3f * rnd(i + s, 253), y = Math.max(-1.0f, sin(a) * R * 0.85f), z = cos(a) * R, late = 0.7f * rnd(i + s, 254), o = ease((t + 0.6f - late) / 1.5f) * (1 - smooth((t - dur + 3) / 2.4f)), dx = len - x + 0.5f, dy = 0.30f * (rnd(i + s, 255) - 0.5f) - y, dz = -z * 1.25f;
            peep(m, x, y, z, 0.42f + 0.18f * rnd(i + s, 256), o, 260 + i + s, -0.4f * dx, -0.4f * dy, -0.4f * dz);
            float h = ease((t - 0.8f - late) / 1.5f), b = back * back; if (h > 0.02f && b < 0.98f) for (int k = 0; k < 2; k++) for (int q = 0; q < 1; q++) { float w = (k == 0 ? 0.125f : 0.028f) * p * (1 - b); for (int j = 0; j <= 3; j++) { float f = mix(b, h, j / 3f); m.point(x + dx * f, y + dy * f + (k == 0 ? 0 : 0.03f), z + dz * f, w * (1 - j / 3f) * (j == 0 ? 0.7f : 1.25f), k == 0 ? blend(SOOT, SMUT, j / 3f) : j == 3 ? PALE : ASH); } edge(m); }
        }
        if (t > 1.8f && t < 6) { float q = (t - 1.8f) / 4.2f; for (int i = 0; i < 6; i++) { float a = TAU * (i + 0.6f * rnd(i + s, 257)) / 6, d = 0.15f + 0.8f * ease(q); pull(m, len, sin(a) * d, cos(a) * d, len, sin(a) * (d + 0.35f * (1 - q)), cos(a) * (d + 0.35f * (1 - q)), 0.030f * (1 - q), 0, SOOT, PALE, 2); } }
    }

    // ------------------------------------------------------------------ everybody''')
r("    /** All of it is clapped into one line:",'''    /**
     * Sacred Mana Domination: the space round somebody is taken in the grip. A clear closed room out of the ground, five hard claws of folded air shut over it, it shivers, then it opens from the top.
     * A shot (sent weaker, and not from the ground) is only pinched out of the air.
     */
    private static void grasp(MagicMesh m, float t, float dur, float p) {
        float shutIn = ease((t + 0.4f) / 2.6f), off = smooth((t - 7) / 6), hot = 1 - smooth(t / 5);
        if (p < 0.55f) { float r = 0.62f * (1 - smooth((t - 3) / 3)); sly = true; pointed = 0.3f; hollow(m, 0, 0, 0, r, r * 0.8f, 0.5f, 290, hot, 0.3f, -0.2f, 0.3f, false); sly = false; pointed = 0; for (int i = 0; i < 4; i++) { float a = 0.5f + TAU * i / 4, d = mix(1.25f, 0.12f, shutIn), l = 0.6f * (1 - off); m.facing(0, 0, 0, SEE); for (int o = 0; o < 2; o++) pull(m, SEE[3] * cos(a) * d + SEE[6] * sin(a) * d, SEE[7] * sin(a) * d, SEE[5] * cos(a) * d + SEE[8] * sin(a) * d, SEE[3] * cos(a) * (d + l) + SEE[6] * sin(a) * (d + l), SEE[7] * sin(a) * (d + l), SEE[5] * cos(a) * (d + l) + SEE[8] * sin(a) * (d + l), (o == 0 ? 0.09f : 0.03f) * (1 - off), 0, o == 0 ? INK : PAPER, o == 0 ? NIGHT : VIOLET, 3); } return; }
        float cy = 1.0f, r = 2.45f * p * (1 + 0.03f * sin(t * 5) * (1 - smooth(t / 6))); Dome.glass(m, cy, r, shutIn * (1 - 0.72f * off), 0.7f * hot, 1 - smooth((t - 10) / 4), NIGHT, 0x302A2250, PAPER);
        for (int k = 0; k < 5; k++) {                                          // the claws: broad at the ground, bent once like a finger, their points meet over the head
            float a = TAU * (k + 0.35f * rnd(k, 281)) / 5 + 0.4f, reach = mix(0.35f, 2.55f + 0.25f * rnd(k, 282), shutIn) * (1 - 0.9f * off), tw = 0.55f + 0.5f * rnd(k, 283), foot = 0.42f; if (reach < 0.1f) continue;
            for (int o = 0; o < 3; o++) { for (int j = 0; j <= 6; j++) { float f = j / 6f, g = foot + reach * f, R = r * (1.05f + 0.10f * sin(PI * f) + (1 - shutIn) * 0.8f * f), b = a + tw * f * f, w = (0.21f - 0.05f * rnd(k, 284)) * (float) Math.pow(1 - f, 0.6f) * (j == 3 ? 1.25f : 1) * (1 - 0.5f * off), s = sin(g) * R, y = Math.max(0.02f, cy - cos(g) * R), e0 = o == 0 ? -1 : o == 1 ? 0.1f : 0.72f, e1 = o == 0 ? 1 : o == 1 ? 1 : 0.98f, c = Math.max(0.35f, s); int col = o == 0 ? INK : o == 1 ? blend(NIGHT, VIOLET, 0.15f + 0.45f * f) : blend(VIOLET, PAPER, f); float ry = y + 0.004f * o, q = s + 0.012f * o;
                flat(m, cos(b + e0 * w / c) * q, ry, sin(b + e0 * w / c) * q, col); flat(m, cos(b + e1 * w / c) * q, ry, sin(b + e1 * w / c) * q, col); } m.net(SOFT, false, 2); } }
        float seam = (float) Math.sqrt(Math.max(0.1f, r * r - cy * cy)) * 1.12f; for (int i = 0; i < 6; i++) { float a = TAU * (i + 0.5f * rnd(i, 285)) / 6, l = 0.7f * shutIn * (1 - off); for (int o = 0; o < 2; o++) { for (int j = 0; j <= 4; j++) { float b = a + l * j / 4, w = (o == 0 ? 0.10f : 0.03f) * sin(PI * (0.05f + 0.9f * j / 4)); flat(m, cos(b) * (seam - w), 0.02f + 0.004f * o, sin(b) * (seam - w), o == 0 ? INK : PAPER); flat(m, cos(b) * (seam + w), 0.02f + 0.004f * o, sin(b) * (seam + w), o == 0 ? NIGHT : VIOLET); } m.net(SOFT, false, 2); } }
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float q = (t - 1.2f * rnd(i, 286)) / 4; if (q >= 1 || q <= 0) continue; float a = TAU * rnd(i, 287), y = 0.15f + 2.3f * rnd(i, 288), d0 = r * mix(2.3f, 1.05f, q * q), d1 = r * mix(2.3f, 1.05f, clamp(q * q + 0.3f)); pull(m, cos(a) * d0, y, sin(a) * d0, cos(a) * d1, y, sin(a) * d1, 0.035f * sin(PI * q), 0, i % 3 == 0 ? PAPER : INK, i % 3 == 0 ? WHITE : NIGHT, 2); }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float q = (t - 1.5f) / (8 + 4 * rnd(i, 289)); if (q <= 0 || q >= 1) continue; float a = TAU * (i + rnd(i, 291)) / n, d = seam * (1.05f + 0.35f * ease(q)); m.sprite(SMOKE, false, cos(a) * d, 0.18f + 0.25f * q, sin(a) * d, 0.42f * (0.6f + 0.7f * q), i, alpha(blend(ground, PAPER, 0.35f), 0.55f * (1 - q))); }
    }
    /** All of it is clapped into one line:''')

# ------- Langris: removed space with depth
block("    /** The space round him guards itself:","    // ------------------------------------------------------------------ Valtos",'''    private static final int LOAM = 0xFF80553A, CLAY = 0xFF9A7650, ROCK = 0xFF6C6A74;
    private static final float[] STEP = {1, 0.80f, 0.60f, 0.40f}, SHINE = {0.92f, 0.55f, 0.27f};
    private static float pointed; private static boolean sly;                  // pointed 1 = a lens with two sharp ends; sly = the dark openings of the other one
    private static float hx, hy, hz, hrx, hry, hc, hs, hox, hoy, low = -99; private static int hseed, hn;
    /** One point of the cut: turn {@code i} of {@code hn}, {@code f} its share of the size, {@code in} 0..1 how deep behind the opening it lies. */
    private static void lip(MagicMesh m, float i, float f, float in, int c) {
        float a = TAU * i / hn, s = sin(a), j = f * (1 + 0.13f * (rnd((int) i % hn, hseed) - 0.5f)), u = cos(a) * hrx * j + hox * hrx * in, v = s * mix(1, Math.abs(s), pointed) * hry * j + hoy * hry * in, U = u * hc - v * hs, V = u * hs + v * hc; flat(m, hx + SEE[3] * U + SEE[6] * V, Math.max(low, hy + SEE[7] * V), hz + SEE[5] * U + SEE[8] * V, c);
    }
    private static float tall(float i, float f) { float a = TAU * i / hn, u = cos(a) * hrx * f, v = sin(a) * hry * f; return hy + SEE[7] * (u * hs + v * hc); }
    /** Earth as light as the place is now. */
    private static int soil(int c, float k) { return bright(c, k * ((ground >> 8 & 255) / 138f)); }
    /** What the wall shows at a height: the place itself was cut through, so sky above the horizon and ground below; deeper, the blue of high sky, loam and rock. */
    private static int wall(MagicMesh m, float y, int layer, float k) { boolean up = y > m.eye(1); int c = layer == 0 ? up ? bright(sky, k) : bright(ground, k * 1.15f) : layer == 1 ? up ? bright(deep(sky), k) : soil(LOAM, k * 1.2f) : up ? bright(blend(deep(sky), NIGHT, 0.35f), k) : soil(ROCK, k * 1.2f); return sly ? blend(c, SMUT, 0.80f) : c; }
    /**
     * A piece of space that is gone, seen into: three steps of cut wall, each lit from above and dark at its foot, then black. Its edge is broken, and the picture round it is bent (ground shows above, sky below).
     * rx, ry = half its size along and across {@code turn}; v = where it goes deeper (moves against the edge when you walk round it); {@code through} = it goes right through and the light of the other side is at its end.
     */
    private static void hollow(MagicMesh m, float x, float y, float z, float rx, float ry, float turn, int seed, float hot, float vx, float vy, float vz, boolean through) {
        if (rx < 0.03f || ry < 0.012f) return; m.facing(x, y, z, SEE); hx = x; hy = y; hz = z; hrx = rx; hry = ry; hc = cos(turn); hs = sin(turn); hseed = seed; hn = sly ? 11 : m.some(16, 11);
        float l = Math.max(1, (float) Math.sqrt(vx * vx + vy * vy + vz * vz) / 0.42f), sx = (vx * SEE[3] + vz * SEE[5]) / l, sy = (vx * SEE[6] + vy * SEE[7] + vz * SEE[8]) / l; hox = sx * hc + sy * hs; hoy = sy * hc - sx * hs;
        if (!sly) for (int k = 0; k < 3; k++) { float a = hn * (k + 0.5f * rnd(k, seed + 1)) / 3f, b = hn * (0.13f + 0.12f * rnd(k, seed + 2)); for (int i = 0; i <= 4; i++) { float q = a + b * i / 4, f = sin(PI * i / 4f), h = tall(q, 1.1f); int c = h > m.eye(1) ? bright(ground, 1.1f) : sky; lip(m, q, 1.0f, 0, alpha(c, 0.75f * f)); lip(m, q, 1.10f + 0.20f * f, 0, alpha(c, 0)); } m.net(SOFT, false, 2); }
        for (int k = 0; k < 3; k++) for (int i = 0; i < hn; i++) {
            float a = TAU * (i + 0.5f) / hn, up = sin(a) * hc + cos(a) * hs, h = tall(i + 0.5f, STEP[k]), lit = SHINE[k] * (0.78f - 0.36f * up) * (0.9f + 0.2f * rnd(i + 17 * k, seed)); int c = wall(m, h, k, lit), d = wall(m, h, k, lit * 0.45f); float in0 = k / 3f, in1 = (k + 1) / 3f;
            lip(m, i, STEP[k], in0, c); lip(m, i + 1, STEP[k], in0, c); lip(m, i, STEP[k + 1], in1, d); lip(m, i + 1, STEP[k + 1], in1, d); m.net(SOFT, false, 2);
        }
        int half = hn / 2; for (int i = 0; i <= half; i++) { lip(m, i, STEP[3], 1, VOID); lip(m, hn - i, STEP[3], 1, VOID); } m.net(SOFT, false, 2);
        if (through) for (int o = 0; o < 2; o++) { for (int i = 0; i <= half; i++) { float h = clamp((m.eye(1) - y) / Math.max(0.05f, ry * 0.26f) * 0.5f + 0.5f), f = 0.26f, a = TAU * i / hn, u = cos(a) * f * rx + hox * rx, v = sin(a) * f * ry, mid = Math.max(-v, Math.min(v, (h * 2 - 1) * f * ry)), v0 = (o == 0 ? v : mid) + hoy * ry, v1 = (o == 0 ? mid : -v) + hoy * ry; for (int q = 0; q < 2; q++) { float w = q == 0 ? v0 : v1, U = u * hc - w * hs, V = u * hs + w * hc; flat(m, x + SEE[3] * U + SEE[6] * V, y + SEE[7] * V, z + SEE[5] * U + SEE[8] * V, o == 0 ? blend(sky, WHITE, 0.4f) : bright(ground, 1.2f)); } } m.net(SOFT, false, 2); }
        float w = (0.022f + 0.03f * hot) * Math.min(1, 0.6f + 0.5f * rx) / rx;                                             // the edge: five splinters of light, no two alike, gaps between
        for (int k = 0; k < 5; k++) { float a = hn * (k + 0.7f * rnd(k, seed + 3)) / 5f, b = hn * (0.05f + 0.13f * rnd(k, seed + 4)); for (int i = 0; i <= 3; i++) { float q = a + b * i / 3, f = i == 0 || i == 3 ? 0 : 0.6f + 0.8f * rnd(k + 5 * i, seed + 5); int c = sly ? k % 2 == 0 ? ASH : PALE : k % 3 == 0 ? WHITE : ICE; lip(m, q, 1 - 0.3f * w * f, 0, c); lip(m, q, 1 + w * f, 0, c); } m.net(SOFT, false, 2); }
    }
    /**
     * A round bite out of the ground, looked into: steps of turf, loam, clay and rock down to the black, in true depth. {@code full} 0..1: the floor comes up again and brings the steps together.
     */
    private static void bowl(MagicMesh m, float x, float y, float z, float r, float full, int seed) {
        if (r < 0.08f || full > 0.98f) return; float ey = Math.max(0.4f, m.eye(1) - y), X = m.eye(0) - x, Z = m.eye(2) - z, D = r * (1 - full); int n = m.some(16, 10);
        for (int k = 3; k >= 0; k--) for (int part = 1; part >= 0; part--) {   // part 0 = the upright of a step, 1 = the flat below it
            for (int i = 0; i <= n; i++) { float a = TAU * i / n, c = cos(a), s = sin(a); for (int o = 0; o < 2; o++) {
                int ring = part == 0 ? k : k + o; float R = r * (ring == 4 ? 0 : 1 - 0.23f * ring) * (1 + (ring == 0 ? 0.14f : 0.22f) * (rnd(i % n + 19 * ring, seed) - 0.5f)), d = D * 0.26f * (part == 0 ? k + o : k + 1), q = ey / (ey + d), px = X * (1 - q) + c * R * q, pz = Z * (1 - q) + s * R * q, edge = r * 0.985f * (1 + 0.14f * (rnd(i % n, seed) - 0.5f)), g = Math.max(1, (float) Math.sqrt(px * px + pz * pz) / edge); if (g > 1) { px /= g; pz /= g; }
                float lit = (part == 0 ? 0.62f - 0.22f * c : 1) * (1 - 0.18f * k) * (part == 0 && o == 1 ? 0.7f : 1); int col = k == 0 ? part == 0 ? soil(LOAM, lit) : soil(LOAM, lit * 1.25f) : k == 1 ? soil(CLAY, lit * 1.1f) : k == 2 ? soil(ROCK, lit) : ring == 4 || part == 1 ? soil(ROCK, 0.12f) : soil(ROCK, lit * 0.6f); if (k == 0 && part == 0 && o == 0) col = bright(ground, 0.75f);
                m.node(x + px, y + 0.004f * (4 - k) + 0.002f * (1 - part), z + pz, (64 + px * 14) / 512, (64 + pz * 14 + (part == 0 ? 20 * o : 0)) / 512, col); } }
            m.net(KIT, false, 2); }
        for (int k = 0; k < 5; k++) { float a = TAU * (k + 0.7f * rnd(k, seed + 3)) / 5, b = 0.35f + 0.7f * rnd(k, seed + 4), w = 0.05f * (1 - full); for (int i = 0; i <= 3; i++) { float q = a + b * i / 3, f = i == 0 || i == 3 ? 0 : 1; flat(m, x + cos(q) * r * 0.99f, y + 0.024f, z + sin(q) * r * 0.99f, k % 2 == 0 ? WHITE : ICE); flat(m, x + cos(q) * (r + w * f), y + 0.024f, z + sin(q) * (r + w * f), k % 2 == 0 ? WHITE : ICE); } m.net(SOFT, false, 2); }
    }
    /** A thin line that jumps out of both ends when a lens snaps shut. */
    private static void snap(MagicMesh m, float x, float y, float z, float l, float turn, float w) { if (l < 0.03f) return; m.facing(x, y, z, SEE); float c = cos(turn) * l, s = sin(turn) * l; for (int o = 0; o < 2; o++) pull(m, x - SEE[3] * c - SEE[6] * s, y - SEE[7] * s, z - SEE[5] * c - SEE[8] * s, x + SEE[3] * c + SEE[6] * s, y + SEE[7] * s, z + SEE[5] * c + SEE[8] * s, w * (o == 0 ? 1 : 0.4f), 0, o == 0 ? STEEL : ICE, o == 0 ? STEEL : WHITE, 3); }
    /** The space round him guards itself: lens-shaped cuts blink open about him, look into nothing, snap shut to a line and open somewhere else. First a clean line runs out over the ground and shows how far they reach. */
    private static void guard(MagicMesh m, float t, float dur, float r) {
        float end = clamp((dur - t) / 8), q = t / 11; if (q < 1) for (int o = 0; o < 2; o++) { float R = 5 * ease(q), w = (o == 0 ? 0.10f : 0.035f) * (1 - q * q); int n = m.some(40, 24); for (int i = 0; i <= n; i++) { float a = TAU * i / n; flat(m, cos(a) * (R - w), 0.03f, sin(a) * (R - w), o == 0 ? STEEL : WHITE); flat(m, cos(a) * (R + w), 0.03f, sin(a) * (R + w), o == 0 ? VOID : ICE); } m.net(SOFT, false, 2); }
        for (int i = 0; i < 6; i++) {
            float every = 17 + 9 * rnd(i, 171), k = (t + 30 * rnd(i, 172)) / every, step = (float) Math.floor(k), c = (k - step) * every; int s = i + 9 * (int) step; float a = TAU * i / 6 + 2.1f * step + 0.9f * rnd(s, 173), R = r * (first ? 1.8f : 1.15f + 0.45f * rnd(s, 175)), y = first ? 0.35f + 0.35f * rnd(s, 174) : 0.45f + 1.65f * rnd(s, 174), turn = 1.5f * (rnd(s, 176) - 0.5f), rx = (0.42f + 0.20f * rnd(s, 177)) * end, x = cos(a) * R, z = sin(a) * R;
            float o = ease(c / 1.8f) * (1 - smooth((c - every * 0.62f) / 1.8f)), last = c - every * 0.62f - 1.5f; if (o > 0.03f) { pointed = 1; hollow(m, x, y, z, rx * (0.55f + 0.45f * o), rx * 0.62f * o, turn, 300 + s % 40, 1 - smooth(c / 4), 0.45f * cos(a), -0.25f, 0.45f * sin(a), false); pointed = 0; }
            if (last > 0 && last < 5) snap(m, x, y, z, rx * 1.5f * (1 - last / 5), turn, 0.030f); if (c < 1.2f && t > 2) snap(m, x, y, z, rx * 1.3f, turn, 0.026f);
        }
    }
    /** An enemy spell came in: a lens opens wide over it, it is drawn thin and long into the black, and the lens snaps shut on its tail. */
    private static void swallow(MagicMesh m, float t, float dur, float p) {
        float o = ease((t + 0.8f) / 1.5f) * (1 - smooth((t - 5.5f) / 1.6f)), rx = 0.98f * p; pointed = 0.8f; hollow(m, 0, 0, 0, rx * (0.6f + 0.4f * o), rx * 0.66f * o, 0.32f, 341, 1 - smooth(t / 4), 0.1f, -0.42f, 0.1f, false); pointed = 0; m.facing(0, 0, 0, SEE);
        for (int i = 0; i < 7; i++) { float q = (t - 0.35f * i * 0.8f) / 3.2f; if (q <= 0 || q >= 1) continue; float a = TAU * (i + 0.5f * rnd(i, 342)) / 7, d0 = 0.95f * (1 - q) * (1 - q), d1 = 0.95f * (1 - clamp(q + 0.35f)) * (1 - clamp(q + 0.35f)), cx = -0.02f, cy = -0.12f, u0 = cx + cos(a) * d0, v0 = cy + sin(a) * d0 * 0.6f, u1 = cx + cos(a + 0.5f) * d1, v1 = cy + sin(a + 0.5f) * d1 * 0.6f; pull(m, SEE[3] * u0 + SEE[6] * v0, SEE[7] * v0, SEE[5] * u0 + SEE[8] * v0, SEE[3] * u1 + SEE[6] * v1, SEE[7] * v1, SEE[5] * u1 + SEE[8] * v1, 0.055f * (1 - q), 0, i % 2 == 0 ? CREAM : WHITE, i % 2 == 0 ? CLAY : ICE, 3); }
        if (t > 6.2f) snap(m, 0, 0, 0, rx * 1.6f * (1 - smooth((t - 6.2f) / (dur - 6.2f))), 0.32f, 0.045f);
    }
    /** A narrow round tunnel through the air, seen from the side: its cut upper and lower wall, black between, broken edges, marks of the drill. */
    private static void tunnel(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float r0, float r1, int seed) {
        float dx = x1 - x0, dy = y1 - y0, dz = z1 - z0; if (dx < 0.3f) return;
        for (int band = 0; band < 7; band++) { boolean line = band > 4; for (int i = 0; i <= 6; i++) { float f = i / 6f, x = x0 + dx * f, y = y0 + dy * f, z = z0 + dz * f, ex = m.eye(0) - x, ey = m.eye(1) - y, ez = m.eye(2) - z, A = dy * ez - dz * ey, B = dz * ex - dx * ez, G = dx * ey - dy * ex, k = mix(r0, r1, f) * (1 + 0.16f * (rnd(i, seed) - 0.5f)) * (B < 0 ? -1 : 1) / Math.max(1e-4f, (float) Math.sqrt(A * A + B * B + G * G)), e = i == 0 || i == 6 ? 0 : 0.03f + 0.12f * rnd(i + 7 * band, seed + 1) * (rnd(i + 7 * band, seed + 2) < 0.35f ? 0 : 1);
            float s0 = band == 0 ? 1 : band == 1 ? 0.62f : band == 2 ? 0.25f : band == 3 ? -0.30f : band == 4 ? -0.66f : band == 5 ? 1 : -1, s1 = band == 0 ? 0.62f : band == 1 ? 0.25f : band == 2 ? -0.30f : band == 3 ? -0.66f : band == 4 ? -1 : band == 5 ? 1 + e : -1 - e; int c0 = line ? WHITE : band == 0 ? bright(sky, 0.55f) : band == 1 ? bright(deep(sky), 0.42f) : band == 2 ? VOID : band == 3 ? soil(ROCK, 0.25f) : soil(LOAM, 0.8f), c1 = line ? ICE : band == 0 ? bright(sky, 0.80f) : band == 1 ? VOID : band == 2 ? VOID : band == 3 ? soil(ROCK, 0.7f) : bright(ground, 1.1f);
            flat(m, x + A * k * s0, y + B * k * s0, z + G * k * s0, c0); flat(m, x + A * k * s1, y + B * k * s1, z + G * k * s1, c1); } m.net(SOFT, false, 2); }
    }
    /** Archangel Shootdown: three narrow holes are bored through the air to the foe, side by side, 1.6 blocks a tick. Behind them they shut from the hand on, like a seam that is pulled to. */
    private static void shootdown(MagicMesh m, float t, float dur, float len, float p) {
        for (int k = 2; k >= 0; k--) {
            float x0 = first ? 2.2f : 0.8f, raw = 1.0f + 1.6f * (t - 0.9f * k), x = Math.min(len, Math.max(raw, t > 0.1f ? x0 + 0.3f : 0)), b = Math.max(x0, raw - 8.5f), r = (0.27f - 0.04f * k) * p; if (x < x0 || b >= len - 0.1f) continue;
            float w = TAU * k / 3 + 0.6f, f = clamp(x / Math.min(len, 11)), g = clamp(b / Math.min(len, 11)), oy = sin(w) * 0.36f, oz = cos(w) * 0.42f, y1 = oy * (0.35f + 0.65f * f) - (first ? 0.75f * (1 - f) * (1 - f) : 0), z1 = oz * (0.35f + 0.65f * f) + (first ? 0.70f * (1 - f) * (1 - f) : 0), y0 = oy * (0.35f + 0.65f * g) - (first ? 0.75f * (1 - g) * (1 - g) : 0), z0 = oz * (0.35f + 0.65f * g) + (first ? 0.70f * (1 - g) * (1 - g) : 0);
            boolean tail = b > x0 + 0.01f; if (first && x < len) { r *= mix(0.55f, 1, f); } tunnel(m, b, y0, z0, x, y1, z1, tail ? 0.03f : r * (first ? 0.6f : 0.85f), r, 350 + k);
            if (raw < len + 1) hollow(m, x, y1, z1, r * 1.12f, r * 1.12f, 0, 354 + k, 0.5f, first ? 0.42f : -0.42f, 0, 0, false); if (tail && !first) snap(m, b, y0, z0, 0.35f, 0.4f + k, 0.022f);
        }
        if (!first && t < 5) wipe(m, t, true);
    }
    /** It hits: three narrow holes go right through the place of the foe, one after the other; through each one sees the light on the far side. They are screwed shut. */
    private static void struck(MagicMesh m, float t, float dur, float p) {
        for (int k = 0; k < 3; k++) { float a = t - 1.3f * k, w = TAU * k / 3 + 0.6f, s = smooth((a - 6) / 5), r = p * (0.285f - 0.03f * k) * ease((a + 0.5f) / 1.4f), turn = 0.7f * k + 2.6f * s; if (a < 0) continue; m.facing(0, 0, 0, SEE); float u = cos(w) * 0.30f * p, v = sin(w) * 0.27f * p, x = SEE[3] * u, z = SEE[5] * u; hollow(m, x, v, z, r * (1 - 0.15f * s), r * (1 - s), turn, 360 + k, 1 - smooth(a / 4), 0.10f * (k - 1), -0.12f, 0.12f, true); float q = (a - 10) / 6; if (q > 0 && q < 1) snap(m, x, v, z, r * 1.6f * (1 - q), turn, 0.034f); }
        for (int i = 0; i < 9; i++) { float q = (t - 1.3f * (i % 3)) / 5; if (q <= 0 || q >= 1) continue; float a = TAU * (i + 0.6f * rnd(i, 364)) / 9, d = p * (0.45f + 0.75f * ease(q)), h = 0.35f * (1 - q); m.facing(0, 0, 0, SEE); pull(m, SEE[3] * cos(a) * d + SEE[6] * sin(a) * d, SEE[7] * sin(a) * d, SEE[5] * cos(a) * d + SEE[8] * sin(a) * d, SEE[3] * cos(a) * (d + h) + SEE[6] * sin(a) * (d + h), SEE[7] * sin(a) * (d + h), SEE[5] * cos(a) * (d + h) + SEE[8] * sin(a) * (d + h), 0.035f * (1 - q), 0, STEEL, WHITE, 2); }
    }
    /** Archangel Destruction, one of five: a hollow as big as a head hangs high over him, then drops on its foe in one steep curve and grows. Which way it swings out depends on how far off the foe is. */
    private static void falling(MagicMesh m, float t, float dur, float len, float p) {
        float T = Math.max(3, Math.min(dur - 3, len / 1.8f)), q = clamp(t / T), side = 3.4f * (rnd((int) (len * 7.3f), 201) - 0.5f), r = p * mix(0.85f, 1.45f, q * q) * ease((t + 0.6f) / 2); if (t < T + 0.3f) {
            for (int k = 0; k < 4; k++) { float f = q - 0.09f * (k + 1), g = f - 0.10f; if (g < 0) break; float w = 0.55f * r * (1 - k * 0.2f), o = (k % 2 == 0 ? 1 : -1) * 0.35f * r; pull(m, len * f, high(f) + o, side * 4 * f * (1 - f), len * g, high(g) + o, side * 4 * g * (1 - g), 0.16f * w, 0, k % 2 == 0 ? STEEL : VOID, k == 1 ? ICE : STEEL, 2); }
            hollow(m, len * q, high(q), side * 4 * q * (1 - q), r, r * 0.94f, 0.3f * t, 370 + (int) (len * 7.3f) % 9, 0.4f, -0.3f, 0.35f, 0, false); }
    }
    private static float high(float f) { return 2.0f * (1 - f * f) + 6.0f * f * (1 - f) * (1 - 0.35f * f); }
    /** Where it falls: a big scoop out of the foe's place and out of the ground. The part in the air runs down into the bite like water, then the ground rises step by step and is whole. */
    private static void fallen(MagicMesh m, float t, float dur, float p) {
        float g = -0.97f, in = ease((t + 0.5f) / 1.5f), down = smooth((t - 4.5f) / 5), r = 3.7f * p * in, h = r * (1 - down) * 0.96f; bowl(m, 0, g, 0, r * 1.22f * (1 - 0.25f * smooth((t - 14) / 6)), smooth((t - 11) / 8.5f), 380);
        if (h > 0.05f) { low = g + 0.03f; hollow(m, 0, g + h * 0.86f, 0, r * (1 - 0.35f * down), h, 0, 383, 1 - smooth(t / 3), 0.10f, -0.42f, 0.10f, false); low = -99; }
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float q = (t - 0.6f * rnd(i, 384)) / (8 + 4 * rnd(i, 385)); if (q <= 0 || q >= 1) continue; float a = TAU * (i + 0.6f * rnd(i, 386)) / n, d = r * (1.25f + 0.25f * q), y = g + 0.06f + 1.6f * q * (1 - q) * rnd(i, 387), k = 0.10f * (1 - q), u = t * 0.4f + i; int c = soil(i % 3 == 0 ? ROCK : LOAM, 0.9f); m.node(cos(a) * d - k * cos(u), y, sin(a) * d - k * sin(u), 0.1f, 0.1f, c); m.node(cos(a) * d + k * sin(u), y + k, sin(a) * d - k * cos(u), 0.12f, 0.1f, c); m.node(cos(a) * d - k * sin(u), y + k * 0.3f, sin(a) * d + k * cos(u), 0.1f, 0.12f, bright(c, 0.7f)); m.node(cos(a) * d + k * cos(u), y + k, sin(a) * d + k * sin(u), 0.12f, 0.12f, bright(c, 0.7f)); m.net(KIT, false, 2); }
    }

''')
open('HqSpatial.java','w').write(s)
f=open('SpaceFilm.java').read()
new='''            case "blackout" -> new Scene("Blackout", PLAIN, 34, 7, false, new float[][]{STAND, {2, .10f, .10f, 0, .15f, .30f, -.8f, -.35f, .30f, -.8f, .35f, .10f, .18f, -.10f, -.18f, 0, 0}, {5, .14f, .12f, 0, .15f, .35f, -.7f, -.45f, .35f, -.7f, .45f, .12f, .20f, -.12f, -.20f, 0, 0}, {10, .02f, -.05f, 0, -.05f, .35f, -.35f, .85f, .35f, -.35f, -.85f, .10f, .22f, -.12f, -.22f, 0, 0}, {18, .01f, -.02f, 0, 0, .2f, -.8f, .5f, .2f, -.8f, -.5f, .08f, .20f, -.08f, -.20f, 0, 0}, at(28, STAND)},
                new float[][]{{0, 0, 0}, {.01f, 13, 0}, {1, 13, 0}}, new Ev[]{new Ev("cast", 0, 0, 1, 0, false, false, 13, 1.2f, 24, 0)}, new float[][]{}, new float[]{}, new float[][]{{12, .1f, 999, .3f}, {14, .1f, 999, .3f}, {17, -1.5f, 999}});
            case "myriad_black" -> new Scene("Myriad Black", PLAIN, 34, 6, false, new float[][]{STAND, {.01f, .04f, .04f, .25f, .05f, .30f, -.75f, -.45f, .25f, -.8f, .4f, .12f, .18f, -.14f, -.18f, 0, 0}, {2, .06f, .10f, -.20f, .05f, .85f, .02f, .25f, .25f, -.8f, .4f, .20f, .20f, -.18f, -.18f, 0, 0}, {12, .06f, .10f, .10f, .05f, .95f, .05f, -.20f, .25f, -.8f, .4f, .20f, .20f, -.18f, -.18f, 0, 0}, {16, .05f, .08f, .05f, .05f, .80f, -.25f, .05f, .25f, -.8f, .4f, .20f, .20f, -.18f, -.18f, 0, 0}, at(28, STAND)},
                STILL, new Ev[]{dark(0), dark(1), dark(2), dark(3), dark(4)}, new float[][]{}, new float[]{}, new float[][]{{6, .7f, 6}, {9.5f, -.6f, 12}, {12, .2f, 16}});
            case "domination" -> new Scene("Sacred Mana Domination", PLAIN, 52, 6, false, new float[][]{STAND, {.01f, .02f, 0, .20f, 0, .60f, -.20f, .45f, .1f, -.95f, -.25f, .10f, .18f, -.10f, -.18f, 0, 0}, {1.5f, .06f, .08f, -.25f, 0, .98f, .06f, .05f, .1f, -.95f, -.25f, .20f, .20f, -.18f, -.18f, 0, 0}, {5, .05f, -.06f, .15f, 0, .45f, -.15f, .30f, .1f, -.95f, -.25f, .16f, .20f, -.18f, -.18f, 0, 0}, {14, 0, 0, 0, 0, .2f, -.9f, .2f, .1f, -.95f, -.2f, .04f, .16f, -.04f, -.16f, 0, 0},
                {27.5f, .02f, 0, 0, 0, .2f, -.9f, .2f, .3f, -.6f, -.4f, .06f, .16f, -.06f, -.16f, 0, 0}, {29, .04f, .02f, .2f, 0, .1f, -.9f, .2f, .97f, .12f, -.10f, .10f, .18f, -.10f, -.18f, 0, 0}, {35, .02f, 0, .1f, 0, .1f, -.95f, .2f, .7f, -.3f, -.10f, .08f, .18f, -.08f, -.18f, 0, 0}, at(46, STAND)},
                STILL, new Ev[]{burst(0, 9.5f, 0, .8f, .6f, 14), burst(0, 5.51f, 0, .46f, .6f, 14), burst(28, 4.4f, 1.5f, -.7f, .5f, 14)}, new float[][]{{0, .2f}}, new float[]{}, new float[][]{{9.5f, .8f, .4f}, {5.51f, .46f, 999, .4f}, {17, -2.5f, 999}});
'''
a="            default -> throw new IllegalArgumentException(p);"; f=f.replace(a,new+a,1)
f=f.replace("    static float[][] foes(",'''    static Ev dark(int k) { return new Ev("cast", 3 * k, 0, 1.37f, 0, false, false, 4 + 2 * k, .9f, 10, 0); }
    static float[][] foes(''',1)
a="        if (!first && page.startsWith(\"door\"))"; f=f.replace(a,'''        if (!first && page.equals("blackout")) { set(eye, -3.4f, 3.6f, 8.6f); set(fw, 11.5f, -2.6f, -8.8f); }
'''+a,1)
a='if (page.equals("langris_spatial_auto_guard")) for (Ev e : sc.ev) if (e.dur == 14'; assert a in f
f=f.replace(a,'if (page.equals("langris_spatial_auto_guard") || page.equals("domination")) for (Ev e : sc.ev) if (e.dur == 14 && e.y > .5f')
open('SpaceFilm.java','w').write(f)
