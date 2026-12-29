package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Lightning: thin real lightning for the pages everybody can learn, kinked strokes of ink with colour in them for Luck, the sage and the archer; a bolt is a new one every second tick. What is worn on the body ({@link MagicWear}) keeps its look. */
final class LightningSpells extends MagicArt {
    private static final String[] PAGES = {"thunder_fiend", "apocalypra_astrauza", "thunderbird_cavalry", "black_lightning_battle_fiend", "thunder_boots", "thunder_gods_gloves", "thunderclap_crumbling_orb", "keraunos", "raging_lightning", "lightning_surge", "thunder_drum", "lightning_stomp",
        "tenjiolia", "pulsaranta", "judgment_bolt", "rising_salim", "thunderstorm_field", "thunder_arrow", "thunder_lance", "chain", "spark_shot", "volt_step", "static_aegis", "volt_barrage", "ultimate_lightning",
        "raging_lightning/luck", "lightning_surge/luck", "thunder_drum/luck", "lightning_stomp/luck"};
    /** Pages everybody has that are drawn as Luck does them (a dark border round every bolt) only when his grimoire casts them. */
    private static final int LUCK = 25;
    private static int page(int spell) { return spell < LUCK ? spell : switch (spell - LUCK) { case 0 -> 8; case 1 -> 9; case 2 -> 10; default -> 11; }; }
    /** Thunder Arrow: loosed, and how long it flies. */
    private static final float AWAY = 1.6f, FLIGHT = 2;
    /** The tick each strikes, -1 = when the server says so, or it strikes too often. */
    private static final float[] HITS = {-1, 12, 18, -1, -1, -1, -1, 1.2f, -1, -1, -1, 1.8f, 1, -1, 1, 4, -1, AWAY + FLIGHT, -1, -1, -1, -1, -1, -1, 1};
    @Override float blow(int spell, float dur) { return spell == 24 && (dur > 100 || dur < 50) ? -1 : HITS[page(spell)]; }
    /** The Ultimate is drawn from the ground up. */
    @Override float lift(int spell) { return spell == 24 ? 0 : 1; }
    /** The caster looks at it through his own eyes: they are where the frame begins, {@code up} over it. */
    private static boolean own(MagicMesh m, float up) { return Math.abs(m.eye(0)) < 0.9f && Math.abs(m.eye(1) - up) < 0.9f && Math.abs(m.eye(2)) < 0.9f; }
    private static final int INK = 0xFF03060C, WHITE = 0xFFFFFFFF, EARTH = 0xFF4A3A2C, DUST = 0xFF8A7A66;
    private static final int AZURE = 0xFF34B0FF, FROST = 0xFFD8F6FF, NAVY = 0xFF0C2F7E;
    private static final int GOLD = 0xFFFFC21E, STRAW = 0xFFFFF0A0, AMBER = 0xFFB85A08, RUST = 0xFF4A1804;
    private static final int VOLT = 0xFF4A3CFF, LILAC = 0xFFBCC0FF, NIGHT = 0xFF140E4A;
    /** Storm cloud that stands for seconds: grey, so that the day stays day under it. */
    private static final int CLOUD = 0xFF76849A;
    private static final float TAU = 6.2832f;
    private static final int OWN = picture("magic_own_lightning"), KIT = picture("magic_kit_lightning");
    private static final PaintFigure BLUE_DRUM = new PaintFigure("lightning_drum", KIT), BIRD = new PaintFigure("lightning_bird", KIT), BOW = new PaintFigure("lightning_bow", KIT), CLOD = new PaintFigure("lightning_clod", KIT);
    /** The black form: ink in the bolts, the colour only along their rim. */
    private static boolean black;
    /** What lies round a bolt: dark blue for the fist fighter, whose gear is white over blue, ink for the others. */
    private static int rim = INK;
    private static final int DRUM = 0, HAND_R = 0, HAND_L = 1, FOOT_R = 2, FOOT_L = 3, ARM_R = 4, ARM_L = 5, TRUNK = 6, HEAD = 7;

    /** Where the limbs of somebody standing still are, from his feet: for each its place, which way it hangs, his right hand side there. */
    static final float[] LIMB = {.1f, .72f, .40f, .1f, -1, .1f, 0, 0, 1, .1f, .72f, -.40f, .1f, -1, -.1f, 0, 0, 1, 0, 0, .13f, 0, -1, 0, 0, 0, 1, 0, 0, -.13f, 0, -1, 0, 0, 0, 1, 0, 1.42f, .37f, 0, -1, 0, 0, 0, 1, 0, 1.42f, -.37f, 0, -1, 0, 0, 0, 1, 0, 1.2f, 0, 0, -1, 0, 0, 0, 1, 0, 1.75f, 0, 0, -1, 0, 0, 0, 1};
    /** Is this Luck's grimoire? */
    private static boolean luck;
    /** Seen through his own eyes: what sits on his head and chest is not drawn. */
    static boolean first;
    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ the bolt
    private static final float[] bx = new float[40], by = new float[40], bz = new float[40], bw = new float[40];
    private static float sx, sy, sz;
    private static int bn;
    /** The kinked line itself: long pulls and short hooks, never even; thick and thin like a pressed brush. */
    private static void path(float x0, float y0, float z0, float x1, float y1, float z1, int n, int seed, float half, float wild, float thin0, float thin1) {
        float dx = x1 - x0, dy = y1 - y0, dz = z1 - z0, l = Math.max(1e-3f, (float) Math.sqrt(dx * dx + dy * dy + dz * dz)), ax, ay, az, a;
        if (Math.abs(dy) > 0.8f * l) { ax = 1 - dx * dx / l / l; ay = -dx * dy / l / l; az = -dx * dz / l / l; } else { ax = dz / l; ay = 0; az = -dx / l; }
        a = Math.max(1e-3f, (float) Math.sqrt(ax * ax + ay * ay + az * az)); ax /= a; ay /= a; az /= a;
        float cx = (dy * az - dz * ay) / l, cy = (dz * ax - dx * az) / l, cz = (dx * ay - dy * ax) / l, w = wild * l; bn = n + 1;
        for (int i = 0; i <= n; i++) {
            boolean end = i == 0 || i == n; float f = end ? i / (float) n : (i + 0.75f * (rnd(i, seed) - 0.5f)) / n, big = sin(3.1416f * f), side = i % 2 == 0 ? 1 : -1;
            float u = end ? 0 : w * (side * (0.18f + 0.62f * rnd(i, seed + 1)) / (float) Math.sqrt(n) + 0.55f * big * (rnd(i / 3, seed + 2) - 0.5f)), v = end ? 0 : w * ((rnd(i, seed + 3) - 0.5f) * 1.2f / (float) Math.sqrt(n) + 0.55f * big * (rnd(i / 3, seed + 4) - 0.5f));
            bx[i] = mix(x0, x1, f) + ax * u + cx * v; by[i] = mix(y0, y1, f) + ay * u + cy * v; bz[i] = mix(z0, z1, f) + az * u + cz * v;
            bw[i] = half * (0.55f + 0.9f * rnd(i, seed + 5)) * mix(thin0, 1, clamp(f * 4)) * mix(1, thin1, smooth((f - 0.25f) / 0.75f));
        }
    }
    /** Real lightning (the pages anyone can learn): a thin white heart, hairs that end in nothing, a soft glow, a new way almost every tick; no dark border. */
    private static boolean real, slim, poor; private static final int GLOW = 0xFF2476FF;
    private static final float[] TWIG = new float[7 * 7];
    /** The line gets twice as many corners: a small sharp jog in every pull. */
    private static void fray(int seed) {
        int n = bn - 1; if (n < 1 || 2 * n + 1 > bx.length) return;
        for (int i = n; i >= 0; i--) {
            float x = bx[i], y = by[i], z = bz[i], w = bw[i];
            if (i < n) { float X = bx[2 * i + 2], Y = by[2 * i + 2], Z = bz[2 * i + 2], l = 0.30f * (float) Math.sqrt((X - x) * (X - x) + (Y - y) * (Y - y) + (Z - z) * (Z - z)), f = 0.3f + 0.4f * rnd(i, seed); bx[2 * i + 1] = mix(x, X, f) + l * (rnd(i, seed + 1) - 0.5f); by[2 * i + 1] = mix(y, Y, f) + l * (rnd(i, seed + 2) - 0.5f); bz[2 * i + 1] = mix(z, Z, f) + l * (rnd(i, seed + 3) - 0.5f); bw[2 * i + 1] = mix(w, bw[2 * i + 2], 0.5f) * (0.25f + 1.1f * rnd(i, seed + 4)); }
            bx[2 * i] = x; by[2 * i] = y; bz[2 * i] = z; bw[2 * i] = w;
        }
        bn = 2 * n + 1;
    }
    /** The line in {@link #bx} as light. {@code twigs}: how many fine side branches; -1 = as it is, no extra corners. */
    private static void light(MagicMesh m, int hue, int pale, float on, int twigs) {
        int seed = (int) (bx[bn / 2] * 977 + by[bn / 2] * 613 + bz[bn - 1] * 389) & 8191; if (twigs > 1 && m.detail() < 0.75f) twigs /= 2; if (twigs >= 0 && bn < 18 && m.detail() >= (thin ? 0.75f : 0.35f)) fray(seed); int n = bn;
        for (int k = 0; k < twigs; k++) { int i = 1 + (int) ((n - 2.01f) * (k + rnd(k, seed + 9)) / twigs), a = Math.max(0, i - 2), b = Math.min(n - 1, i + 2), o = k * 7; TWIG[o] = bx[i]; TWIG[o + 1] = by[i]; TWIG[o + 2] = bz[i]; TWIG[o + 3] = bx[b] - bx[a]; TWIG[o + 4] = by[b] - by[a]; TWIG[o + 5] = bz[b] - bz[a]; TWIG[o + 6] = bw[i]; }
        for (int i = 0; i < n; i++) {                                            // the glow follows the middle of the jogs and is never wider than they are long, so it folds nowhere
            int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1), A = Math.max(0, i - 2), B = Math.min(n - 1, i + 2); float x = (bx[A] + bx[a] + 2 * bx[i] + bx[b] + bx[B]) / 6, y = (by[A] + by[a] + 2 * by[i] + by[b] + by[B]) / 6, z = (bz[A] + bz[a] + 2 * bz[i] + bz[b] + bz[B]) / 6, X = bx[B] - bx[A], Y = by[B] - by[A], Z = bz[B] - bz[A];
            m.point(x, y, z, Math.min(0.04f + 4.5f * bw[i], 0.45f * (float) Math.sqrt(X * X + Y * Y + Z * Z)) * (i == 0 || i == n - 1 ? 0.15f : 1) * (slim && first ? 0.6f : 1), alpha(GLOW, 0.60f * on));
        } m.ribbon(SOFT, true, 0, 0.5f);
        stroke(m, 0.95f, 0.004f, true, hue, hue, 0.85f * on); stroke(m, 0.42f, 0.003f, false, WHITE, pale, on);
        for (int k = 0; k < twigs; k++) {
            int o = k * 7; float tx = TWIG[o + 3], ty = TWIG[o + 4], tz = TWIG[o + 5], l = 0.6f + 1.5f * rnd(k, seed + 10), s = (float) Math.sqrt(tx * tx + ty * ty + tz * tz) * 0.9f; bn = 5;
            for (int i = 0; i < 5; i++) { float f = i / 4f, u = s * l * f, j = i == 0 ? 0 : 0.28f * s; bx[i] = TWIG[o] + tx * l * f * 0.8f + u * 1.5f * (rnd(k, seed + 11) - 0.5f) + j * (rnd(i, seed + 12 + k) - 0.5f); by[i] = TWIG[o + 1] + ty * l * f * 0.8f + u * 1.5f * (rnd(k, seed + 20) - 0.5f) + j * (rnd(i, seed + 21 + k) - 0.5f); bz[i] = TWIG[o + 2] + tz * l * f * 0.8f + u * 1.5f * (rnd(k, seed + 30) - 0.5f) + j * (rnd(i, seed + 31 + k) - 0.5f); bw[i] = 0.5f * TWIG[o + 6] * (1 - f); }
            stroke(m, 1.5f, 0.004f, true, hue, hue, 0.8f * on); stroke(m, 0.45f, 0.002f, false, WHITE, pale, on);
        }
    }
    /** The flash on the ground: bright in the middle, gone at the rim. */
    private static void lit(MagicMesh m, float x, float y, float z, float r, int hue, float on) {
        if (on <= 0.02f) return; for (int i = 0; i <= 14; i++) { float a = TAU * i / 14; m.node(x + cos(a) * r, y, z + sin(a) * r, 0.5f, 0.5f, alpha(hue, 0)); m.node(x, y, z, 0.5f, 0.5f, alpha(GLOW, on)); } m.net(SOFT, true, 2);
    }
    /** A hit that is seen from afar: light on the ground, a tall flare round the body, long low rays. {@code g} is the ground. */
    private static void hit(MagicMesh m, float a, float g, float size, int seed) {
        if (a < 0 || a > 6) return; float on = 1 - smooth((a - 0.8f) / 4), o = ease((a + 0.5f) / 1.5f); lit(m, 0, g + 0.02f, 0, 4.8f * size * o, AZURE, on); lit(m, 0, g + 0.03f, 0, 1.9f * size * o, FROST, on);
        m.halo(0, 0.1f, 0, 0.3f, 2.6f * size * o, alpha(GLOW, 0.75f * on)); m.halo(0, 0.1f, 0, 0.6f, 1.1f * size * o, alpha(WHITE, 0.9f * on)); m.facing(0, 0, 0, SEE);
        for (int k = 0; k < 6; k++) { float l = (k < 2 ? 5.5f : 2.6f + rnd(k, seed)) * size * o * on, w = k < 2 ? 0.06f + 3.1416f * k : TAU * (k + rnd(k, seed + 1)) / 6, c = cos(w) * l, s = sin(w) * l; m.streak(SOFT, true, 0, 0.1f, 0, SEE[3] * c + SEE[6] * s, SEE[7] * s, SEE[5] * c + SEE[8] * s, 0.10f * size, alpha(WHITE, on), alpha(AZURE, 0)); }
    }
    /** The line as one hard stroke, turned to the eye, its corners cut. */
    private static void stroke(MagicMesh m, float wide, float more, boolean light, int c0, int c1, float on) {
        for (int i = 0; i < bn; i++) {
            int a = Math.max(0, i - 1), b = Math.min(bn - 1, i + 1); float tx = bx[b] - bx[a], ty = by[b] - by[a], tz = bz[b] - bz[a], vx = m.eye(0) - bx[i], vy = m.eye(1) - by[i], vz = m.eye(2) - bz[i];
            float X = ty * vz - tz * vy, Y = tz * vx - tx * vz, Z = tx * vy - ty * vx, k = (bw[i] * wide + (bw[i] > 0.002f ? more : 0)) / Math.max(1e-4f, (float) Math.sqrt(X * X + Y * Y + Z * Z)) * (slim && first ? clamp((float) Math.sqrt(vx * vx + vy * vy + vz * vz) / 6) : 1); int c = alpha(blend(c0, c1, i / (float) (bn - 1)), on);
            m.node(bx[i] - X * k, by[i] - Y * k, bz[i] - Z * k, 0.5f, 0.5f, c); m.node(bx[i] + X * k, by[i] + Y * k, bz[i] + Z * k, 0.5f, 0.5f, c);
        }
        m.net(SOFT, light, 2);
    }
    private static void layers(MagicMesh m, float half, int hue, int pale, float on) {
        if (real) { light(m, hue, pale, on, poor ? -1 : thin ? 1 : bn > 7 && !slim ? 4 : 2); return; }
        if (black) { stroke(m, 1.75f, half * 0.75f, false, WHITE, WHITE, on); stroke(m, 1.12f, half * 0.10f, false, INK, INK, on); return; }
        stroke(m, 1.45f, half * 0.55f, false, rim, rim, on * 0.92f); stroke(m, 1.12f, half * 0.10f, false, hue, hue, on); stroke(m, rim == INK ? 0.42f : 0.62f, 0, false, WHITE, pale, on);
        if (!thin) for (int i = 0; i < bn; i += bn > 7 ? 2 : 1) m.point(bx[i], by[i], bz[i], half * 5.5f * bw[i] / half, alpha(hue, 0.42f * on)); if (!thin) m.ribbon(SOFT, true, 0, 0.5f);
    }
    private static void bolt(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, int seed, float half, float wild, int hue, int pale, float on, int n, int forks) {
        if (on <= 0.02f) return;
        path(x0, y0, z0, x1, y1, z1, n, seed, half, wild, 0.7f, 0.15f); layers(m, half, hue, pale, on);
        float dx = x1 - x0, dy = y1 - y0, dz = z1 - z0, l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        for (int k = 0; k < forks; k++) {                                      // it splits: thinner arms that lean on with it
            path(x0, y0, z0, x1, y1, z1, n, seed, half, wild, 0.7f, 0.15f);
            int at = 1 + (int) ((n - 2) * (k + 0.8f * rnd(k, seed + 7)) / Math.max(1, forks)); float X = bx[at], Y = by[at], Z = bz[at], long_ = l * (0.16f + 0.26f * rnd(k, seed + 8)), q = long_ * 0.85f;
            path(X, Y, Z, X + dx / l * long_ + q * (rnd(k, seed + 9) - 0.5f) * 2, Y + dy / l * long_ + q * (rnd(k, seed + 10) - 0.5f) * 2, Z + dz / l * long_ + q * (rnd(k, seed + 11) - 0.5f) * 2, 4, seed + 20 + k, half * 0.55f, wild * 1.1f, 1, 0.05f); layers(m, half * 0.55f, hue, pale, on);
        }
    }
    private static int beat(float t, int salt) { return (int) (real ? t / 1.2f : t / 2) * 31 + salt * 101; }

    // ------------------------------------------------------------------ other strokes
    /** One pull of the pen from a to b: pressed on at a, thin as a hair at b. */
    private static void pull(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float half, float wild, int seed, int c, float on) {
        if (on <= 0.02f) return;
        path(x0, y0, z0, x1, y1, z1, wild > 0 ? 4 : 2, seed, half, wild, 0.5f, 0.02f); stroke(m, 1, 0, false, c, c, on);
    }
    private static final float[] U = new float[6];
    /** The plane a stroke is drawn in: 0 lies on the ground, 1 stands across the look, 2 stands along it. */
    private static void plane(int p, float lean) { U[0] = p == 1 ? 0 : 1; U[1] = p == 1 ? 1 : 0; U[2] = 0; U[3] = 0; U[4] = p == 0 ? sin(lean) : p == 1 ? sin(lean) : cos(lean); U[5] = p == 0 || p == 1 ? cos(lean) : sin(lean); }
    /** A sickle: one swing of the brush round a place, thick in its middle, ink outside and white inside. */
    private static void sickle(MagicMesh m, float x, float y, float z, float r, float a0, float a1, float thick, int seed, int hue, int pale, float on) {
        if (on <= 0.02f) return; if (real) { thick *= 0.55f; on *= 0.8f; }
        int n = thin ? 7 : 12; for (int o = real ? 1 : 0; o < 4; o++) { if ((thin || real) && o == 2) continue;
            float g = o == 0 ? black ? 1.7f : 1.35f : o == 1 ? 1 : o == 2 ? 0.55f : 0.30f;
            for (int i = 0; i <= n; i++) { float f = i / (float) n, a = mix(a0, a1, f), w = thick * g * (float) Math.pow(sin(3.1416f * clamp(0.02f + 0.96f * f * f * (1.6f - 0.6f * f))), 0.8f) * (0.75f + 0.5f * rnd(i, seed)), c = cos(a), s = sin(a), R = r + w * 0.55f, q = r - w * (i % 2 == 0 ? 0.35f : 0.8f), e = o * 0.012f; int col = alpha(o == 0 ? black ? WHITE : rim : black ? INK : o == 1 ? hue : o == 2 ? pale : WHITE, on); m.node(x + U[0] * c * R + U[3] * s * R + e * (U[1] - U[0] * 0.5f), y + U[1] * c * R + U[4] * s * R + e, z + U[2] * c * R + U[5] * s * R, 0.5f, 0.5f, col); m.node(x + U[0] * c * q + U[3] * s * q + e * (U[1] - U[0] * 0.5f), y + U[1] * c * q + U[4] * s * q + e, z + U[2] * c * q + U[5] * s * q, 0.5f, 0.5f, real ? alpha(col, o == 1 ? 0 : 0.9f) : col); }
            m.net(SOFT, real, 2);
        }
    }
    /** A blow that runs out from a place: three broken sickles of one ring, each of its own length, growing and thinning. */
    private static void shock(MagicMesh m, float x, float y, float z, float r, float q, float thick, int seed, int hue, int pale) {
        if (q <= 0 || q >= 1) return; float R = r * ease(q), w = thick * (1 - q * q);
        for (int k = 0; k < (thin ? 2 : 3); k++) { float a = TAU * (k + 0.4f * rnd(k, seed)) / 3 + seed; sickle(m, x, y, z, R * (0.94f + 0.12f * rnd(k, seed + 1)), a, a + 1.2f + 0.8f * rnd(k, seed + 2), w * (0.7f + 0.6f * rnd(k, seed + 3)), seed + k, hue, pale, 1 - smooth((q - 0.45f) / 0.3f)); }
    }
    /** The burst of an ink drawing: long uneven spikes round one place, turned to the eye; ink, colour, white. */
    private static final float[] SEE = new float[10];
    private static void blast(MagicMesh m, float x, float y, float z, float r, int seed, int hue, int pale, float on) {
        if (on <= 0.02f || r < 0.02f) return;
        float ex = m.eye(0) - x, ey = m.eye(1) - y, ez = m.eye(2) - z; if (first && r > 0.6f && ex * ex + ey * ey + ez * ez < (1.2f + 0.4f * r) * (1.2f + 0.4f * r)) return;      // never in one's own face
        m.facing(x, y, z, SEE);
        if (real) {                                                             // light: a white-hot heart, a soft glow, thin rays of very uneven length, hairs of current
            m.halo(x, y, z, 0.1f, Math.min(2.1f * r, 2.8f), alpha(GLOW, 0.70f * on)); m.halo(x, y, z, 0.05f, 0.75f * r, alpha(WHITE, on));
            for (int i = 0, n = thin ? 7 : 13; i < n; i++) { float a = TAU * (i + 0.9f * rnd(i, seed)) / n, l = r * (0.5f + 2.1f * rnd(i, seed + 1) * rnd(i, seed + 2)), c = cos(a) * l, s = sin(a) * l; m.streak(SOFT, true, x, y, z, SEE[3] * c + SEE[6] * s, SEE[4] * c + SEE[7] * s, SEE[5] * c + SEE[8] * s, 0.05f * r * (0.4f + rnd(i, seed + 3)), alpha(WHITE, on), alpha(hue, 0.02f)); }
            return;
        }
        for (int o = 0; o < 4; o++) { if (thin && o == 2) continue;
            float g = o == 0 ? 1.18f : o == 1 ? 1 : o == 2 ? 0.72f : 0.50f;
            for (int i = 0; i <= 30; i++) { int q = i % 30, big = 2 * (int) (rnd(3, seed) * 15), next = (big + 8 + 2 * (int) (rnd(4, seed) * 7)) % 30; float s0 = rnd(q, seed + 1), a = TAU * (q + (q % 2 == 0 ? 1.3f : 0.5f) * (rnd(q, seed) - 0.5f)) / 30, far = r * g * (q == big ? 2.3f : q == next ? 1.6f : q % 2 == 0 ? 0.42f + 0.85f * s0 * s0 * s0 : 0.22f + 0.16f * rnd(q, seed + 2)) + (o == 0 ? (black ? 0.16f : 0.05f) * r : 0), c = cos(a) * far, s = sin(a) * far; int col = alpha(o == 0 ? black ? WHITE : rim : black ? INK : o == 1 ? hue : o == 2 ? pale : WHITE, on); m.node(x + SEE[0] * o * 0.02f, y + SEE[1] * o * 0.02f, z + SEE[2] * o * 0.02f, 0.5f, 0.5f, col); m.node(x + SEE[3] * c + SEE[6] * s, y + SEE[4] * c + SEE[7] * s, z + SEE[5] * c + SEE[8] * s, 0.5f, 0.5f, col); }
            m.net(SOFT, false, 2);
        }
    }
    private static void sparks(MagicMesh m, float x, float y, float z, float far, float q, int n, int seed, int hue, int pale, float floor) {
        if (q <= 0 || q >= 1) return;
        float o = ease(q);
        for (int i = 0; i < n; i++) { float a = TAU * rnd(i, seed), b = rnd(i, seed + 1) * 1.5f - 0.35f, r = far * (0.3f + 0.7f * rnd(i, seed + 2)) * o, v = 0.10f + 0.32f * (1 - q); float X = cos(a) * cos(b), Y = sin(b), Z = sin(a) * cos(b), h = y + Y * r - 1.6f * q * q; if (h < floor) continue; m.streak(SOFT, i % 2 == 0, x + X * r, h, z + Z * r, X * v, Y * v - 0.12f * q, Z * v, 0.030f * (1 - 0.6f * q), alpha(hue, 0.1f), alpha(i % 2 == 0 ? pale : WHITE, 1 - q * q)); }
    }
    private static void dust(MagicMesh m, float x, float y, float z, float far, float q, int n, int seed, float size) {
        if (q <= 0 || q >= 1) return;
        float o = ease(q);
        for (int i = 0; i < n; i++) { float a = TAU * (i + rnd(i, seed)) / n, r = far * (0.55f + 0.5f * rnd(i, seed + 1)) * o; m.sprite(SMOKE, false, x + cos(a) * r, y + 0.15f + (0.25f + 0.6f * rnd(i, seed + 2)) * o * size, z + sin(a) * r, size * (0.4f + 0.7f * o), i * 1.7f + q, alpha(blend(real ? 0xFF56606E : DUST, EARTH, real ? 0 : q), 0.72f * (1 - q) * smooth(q * 9))); }
    }
    /** The ground breaks: a few heavy black cracks from one place, light deep inside them, and short arcs that jump up out of them. */
    private static void cracks(MagicMesh m, float x, float y, float z, int n, float reach, float out, float hot, float on, float t, int seed, int hue, int pale) {
        if (on <= 0.02f) return;
        for (int k = 0; k < n; k++) {
            float w = TAU * (k + 0.6f * rnd(k, seed)) / n, l = reach * (0.55f + 0.6f * rnd(k, seed + 1)) * out; path(x, y, z, x + cos(w) * l, y, z + sin(w) * l, 6, seed + 2 + k, (real ? 0.016f : 0.030f) * Math.min(reach, 5), 0.42f, 1, 0.03f); for (int i = 0; i < bn; i++) by[i] = y;
            if (black) stroke(m, 2.0f, 0.05f, false, WHITE, WHITE, on * hot); stroke(m, real ? 0.7f : 1.4f, real ? 0.01f : 0.03f, false, INK, INK, on); if (!black) stroke(m, 0.45f, 0, false, pale, hue, on * hot);
            if (hot > 0.15f && k % 2 == 0) { int b = beat(t + k, seed + 40 + k), i = 2 + (int) (rnd(b, 1) * 3.9f); float X = bx[i], Z = bz[i], h = 0.10f * reach * (0.8f + rnd(b, 2)) * hot; bolt(m, X, y, Z, X + (rnd(b, 3) - 0.5f) * h, y + h, Z + (rnd(b, 4) - 0.5f) * h, b, 0.010f * reach, 0.5f, hue, pale, 1, 4, 0); }
        }
    }
    /** What stays in the cracks (same place, number and seed as {@link #cracks}): they glow and flicker, a bolt crawls outward in each, and now and then one jumps in an arc from crack to crack. */
    private static void live(MagicMesh m, float x, float y, float z, int n, float reach, float on, float t, int seed, int hue, int pale) {
        if (on <= 0.03f) return; boolean was = poor; poor |= slim;
        for (int k = 0; k < n; k++) {
            float w = TAU * (k + 0.6f * rnd(k, seed)) / n, l = reach * (0.55f + 0.6f * rnd(k, seed + 1)); int b = beat(t + k, seed + 60 + k);
            path(x, y, z, x + cos(w) * l, y, z + sin(w) * l, 6, seed + 2 + k, (real ? 0.016f : 0.030f) * Math.min(reach, 5), 0.42f, 1, 0.03f); for (int i = 0; i < bn; i++) by[i] = y + 0.01f;
            float wide = 0.25f + 0.75f * on; if (real) { fray(b); stroke(m, 0.45f * wide, 0.01f, true, hue, hue, on * (0.3f + 0.4f * rnd(b, 1))); bn = 7; path(x, y, z, x + cos(w) * l, y, z + sin(w) * l, 6, seed + 2 + k, (real ? 0.016f : 0.030f) * Math.min(reach, 5), 0.42f, 1, 0.03f); for (int i = 0; i < bn; i++) by[i] = y + 0.01f; } else { stroke(m, 1.15f * wide, 0.03f * wide, false, hue, hue, clamp(on * 3) * (0.55f + 0.4f * rnd(b, 1))); stroke(m, 0.50f * wide, 0.01f, false, WHITE, pale, clamp(on * 3) * (0.75f + 0.25f * rnd(b, 2))); }
            float run = frac(t * 0.11f + rnd(k, seed + 61)) * 4.9f; int i = (int) run; float f = run - i, X = mix(bx[i], bx[i + 1], f), Z = mix(bz[i], bz[i + 1], f), X1 = mix(bx[i + 1], bx[Math.min(6, i + 2)], f), Z1 = mix(bz[i + 1], bz[Math.min(6, i + 2)], f), h = 0.08f * reach * (0.6f + rnd(b, 3)) * (0.4f + 0.6f * on);
            bolt(m, X, y + 0.04f, Z, X1, y + h, Z1, b, 0.026f * Math.min(reach, 5) * (0.4f + 0.6f * on), 0.8f, hue, pale, 1, 5, 0);
            if (rnd(b, 4) > (thin ? 0.8f : 0.45f)) { float v = w + TAU / n, d = l * (0.35f + 0.4f * rnd(b, 5)), H = 0.22f * reach * (0.7f + 0.6f * rnd(b, 6)) * (0.35f + 0.65f * on), mx = x + (cos(w) + cos(v)) * d * 0.5f, mz = z + (sin(w) + sin(v)) * d * 0.5f, th = 0.017f * Math.min(reach, 5) * (0.4f + 0.6f * on); bolt(m, x + cos(w) * d, y, z + sin(w) * d, mx, y + H, mz, b + 1, th, 0.4f, hue, pale, 1, 4, 0); bolt(m, mx, y + H, mz, x + cos(v) * d, y, z + sin(v) * d, b + 2, th, 0.4f, hue, pale, 1, 4, 0); }
        } poor = was;
    }
    /** It strikes once more, smaller: one bolt from above on the same place. */
    private static void again(MagicMesh m, float x, float g, float z, float a, float size, int seed, int hue, int pale) {
        if (a < 0 || a > 9) return; float on = 1 - smooth((a - 2.5f) / 4); int b = beat(a, seed);
        bolt(m, x + 1.6f * (rnd(seed, 1) - 0.5f) * size, g + 7, z + 1.2f * size, x, g, z, b, 0.12f * size * (0.3f + 0.7f * on), 0.17f, hue, pale, smooth(on * 4), 10, 1); blast(m, x, g + 0.35f * size, z, 1.35f * size * ease(a / 1.3f), seed + (int) (a / 2), hue, pale, 1 - smooth((a - 1.5f) / 2));
        plane(0, 0); shock(m, x, g + 0.05f, z, 2.6f * size, a / 7, 0.26f * size, seed + 1, hue, pale); sparks(m, x, g + 0.3f, z, 2.2f * size, a / 9, m.some(8, 5), seed + 2, hue, pale, g);
    }
    /** How bright the current in the ground still is: steady, up again at the second strike, then quickly out. */
    private static float stay(float a, float second, float out) { return a < 0 ? 0 : (0.72f + 0.28f * (1 - smooth(a / 6)) + 0.28f * smooth(a - second + 1) * (1 - smooth((a - second) / 6))) * (1 - smooth((a - out + 5) / 5)); }
    /** Own eyes: his bolts leave the hands (low left and right) and the feet and run away past both sides of the view; the middle stays free. */
    private static void through(MagicMesh m, float t, float on, float g, int seed, int hue, int pale) {
        if (!first || on <= 0.02f) return; float x = m.eye(0), y = m.eye(1), z = m.eye(2);
        for (int k = t >= 10 && seed == 1173 ? 2 : 0; k < 6; k++) {
            int b = beat(t + 0.7f * (k / 2), seed + k); float s = k % 2 == 0 ? 1 : -1; boolean foot = k > 3; poor = slim && k > 1;
            if (foot) bolt(m, x + 1.6f, g, z + s * 0.75f, x + 7, g + 0.1f + 0.5f * rnd(b, 1), z + s * (2.2f + 1.2f * rnd(b, 2)), b, 0.055f, 0.32f, hue, pale, on, 8, 1);
            else bolt(m, x + 0.95f, y - 0.42f, z + s * 0.50f, x + 5.5f, y + (k < 2 ? 1.5f : -0.2f) + 0.8f * rnd(b, 1), z + s * (2.7f + 1.1f * rnd(b, 2)), b, k < 2 ? 0.035f : 0.026f, seed == 1173 ? 0.16f : 0.30f, hue, pale, on, 9, 2);
        } poor = false;
    }
    /** Smoke that comes out of the ground where it was struck: puff after puff climbs, leans away, widens, thins out. */
    private static void smoke(MagicMesh m, float x, float floor, float wide, float a, float dur, int seed, int hot) {
        for (int i = 0, n = thin ? 9 : m.some(26, 10); i < n; i++) {
            float born = dur * 0.60f * i / n, q = (a - born) / (dur - born) * (1.05f + 0.35f * rnd(i, seed)); if (q <= 0 || q >= 1) continue;
            float w = TAU * rnd(i, seed + 1), o = ease(q), s = wide * (0.32f + 0.75f * o) * (0.7f + 0.5f * rnd(i, seed + 2)), rr = wide * 0.75f * rnd(i, seed + 3) * (1 + 0.8f * q);
            m.sprite(SMOKE, false, x + cos(w) * rr + 0.7f * q * q * wide, floor + 0.45f * s + (0.6f + 2.2f * rnd(i, seed + 4)) * wide * 0.8f * q, sin(w) * rr, s, i * 1.9f + q * 0.7f, alpha(blend(blend(hot, INK, smooth(q * 5)), DUST, 0.75f * q), 0.92f * smooth(q * 12) * (1 - smooth((q - 0.25f) / 0.75f))));
        }
    }
    /** A clod of the ground on its arc; it comes down again. */
    private static void clod(MagicMesh m, int i, float x, float z, float vx, float vy, float vz, float age, float floor, float size) {
        if (age <= 0) return;
        float g = 0.085f, y = floor + vy * age - g * age * age * 0.5f, land = 2 * vy / g, on = 1 - smooth((age - land - 5) / 5); if (on <= 0) return; if (age > land) { y = floor; age = land; }
        PaintFigure.bend(i % 3, age * 0.35f * (rnd(i, 3) - 0.3f), i * 1.3f, age * 0.3f * (rnd(i, 4) - 0.5f)); rock(m, i % 3, x + vx * age, y + 0.1f, z + vz * age, size * on);
    }

    // ================================================================== Thunder Fiend: the whole body in lightning
    private static final float ROAR = 31;
    private static float ox, oy, oz;
    private static void at(int limb) { ox = LIMB[limb * 9]; oy = LIMB[limb * 9 + 1]; oz = LIMB[limb * 9 + 2]; }
    /** The gear on his limbs has up to 1500 faces of its own: beside it every stroke is drawn with fewer. */
    private static boolean thin;
    private static void look(int spell) { poor = false; slim = spell == 7 || (spell == 9 || spell == 11) && !luck; real = spell > 15 || slim || spell >= 8 && spell < 12 && !luck; thin = spell == 0 || spell == 3; black = spell == 3; rim = spell == 1 || spell == 2 || spell > 11 ? INK : 0xFF0F52C4; }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        PaintFigure.rest(); luck = spell >= LUCK; spell = page(spell); first = own(m, 1.62f); look(spell);
        switch (spell) { case 10 -> drumfield(m, t, dur, r); case 11 -> stomp(m, t, dur, r); case 15 -> salim(m, t, dur, r); case 16 -> storm(m, t, dur, r); case 22 -> { aegis(m, t, dur); OwnEye.calm(m, t, dur); } case 24 -> verdict(m, t, dur, r); default -> { return false; } }
        return true;
    }

    /** Five thunder drums stand up in a ring behind his back; they are struck in turn. */
    private static float dx, dy, dz;

    /** Short bolts that stand up from the ground ahead, on one side of the way. */
    private static int hue() { return rim == INK ? AZURE : AZURE; }
    private static void ground(MagicMesh m, float t, int i, float side, float on) {
        for (int k = 0; k < 2; k++) {
            int b = beat(t + i + 0.7f * k, 470 + i * 2 + k); if (rnd(b, 1) < 0.3f) continue; float x = 2.6f + 3.5f * rnd(b, 2), z = side * x * (0.42f + 0.4f * rnd(b, 3)), h = 0.35f + 0.55f * rnd(b, 4);
            bolt(m, x, 0.03f, z, x + (rnd(b, 5) - 0.5f) * h, h, z + (rnd(b, 6) - 0.5f) * h, b, 0.026f, 0.5f, hue(), rim == INK ? FROST : FROST, on, 5, 1);
        }
    }

    // ================================================================== the two that fly along the look
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        PaintFigure.rest(); luck = spell >= LUCK; spell = page(spell); first = own(m, 0.12f); look(spell);
        switch (spell) { case 1 -> astrauza(m, t, dur, len, p); case 2 -> cavalry(m, t, dur, len, p); case 6 -> orb(m, t, dur, len, p); case 7 -> keraunos(m, t, dur, len, p); case 8, 10 -> strike(m, t, dur, len, p); case 9 -> surge(m, t, dur, len);
            case 12 -> tenjiolia(m, t, dur, len, p); case 13 -> pulsar(m, t, dur, len); case 14 -> judgment(m, t, dur, len, p);
            case 15 -> pillar(m, t, dur, len, p); case 17 -> arrow(m, t, dur, len, p); case 18 -> lance(m, t, dur, len, p); case 19 -> chain(m, t, dur, len, p); case 20 -> spark(m, t, dur, len, p); case 21 -> step(m, t, dur, len); case 23 -> dart(m, t, dur, len, p); default -> { return false; } }
        return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        PaintFigure.rest(); luck = spell >= LUCK; spell = page(spell); first = own(m, 0.62f); look(spell);
        switch (spell) { case 6 -> crumble(m, t, dur, p); case 8 -> { if (p > 0.8f) rage(m, t, dur, p); else splash(m, t, dur, p, 1.9f, AZURE, FROST, NAVY); } case 9 -> { thin = true; poor = t > 1.5f; splash(m, t, dur, p, 0.8f, AZURE, FROST, NAVY); } case 12 -> splash(m, t, dur, p, 1.9f, GOLD, STRAW, AMBER); case 13 -> crown(m, t, dur, p);
            case 15 -> thrown(m, t, dur, p); case 18 -> stuck(m, t, dur, p); case 19 -> tied(m, t, dur, p); case 20 -> pop(m, t, dur, p); case 24 -> { if (dur > 50) sentence(m, t, dur, p); else echo(m, t, dur, p); } default -> { return false; } }
        return true;
    }

    // ------------------------------------------------------------------ Apocalypra Astrauza
    private static final float OUT = 12, SHUT = 23;
    private static void astrauza(MagicMesh m, float t, float dur, float len, float p) {
        if (t < OUT + 2) formula(m, t);
        palm(m, t);
        if (t > OUT - 0.6f) { torn_ground(m, t - OUT, len, p); if (t < SHUT + 4) beam(m, t - OUT, len, p); }
        if (t > OUT + 1) struck(m, t - OUT - 1, dur - OUT - 1, len, p);
    }
    /** One formula: a closed band of writing, written round once, that turns faster and faster and draws tight before the palm; the bolt goes through it and bursts it. */
    private static void formula(MagicMesh m, float t) {
        float in = clamp((t - 2) / 10), tight = in * in * (2.4f - 1.4f * in), burst = clamp((t - OUT) / 2), r = mix(1.42f, 0.40f, tight) * (1 + 2.2f * ease(burst)), x = mix(1.45f, 1.75f, tight), turn = 0.05f * t + 0.030f * t * t, wide = mix(0.56f, 0.25f, tight) * (1 + burst), written = clamp((t + 0.6f) / 4) * 14;
        for (int o = 0; o < 2; o++) for (int i = 0; i < 14; i++) {
            float pen = clamp(written - i); if (pen <= 0) continue; int k = (i * 5) % 8; float u = (k % 4) * 0.25f, v = (k / 4) * 0.25f, hot = Math.max(1 - clamp((written - i) / 5), smooth((t - 8) / 4));
            for (int j = 0; j <= 2; j++) { float f = j * 0.5f * pen, a = TAU * (i + f) / 14 - turn, c = cos(a), s = sin(a), far = r + wide * 0.35f + 0.012f * o, near = r - wide * 0.65f - 0.012f * o; int col = o == 0 ? alpha(INK, 0.8f * (1 - burst)) : alpha(blend(GOLD, WHITE, hot * 0.8f), (1 - burst) * (1 - burst)); float X = x + 0.02f - 0.02f * o; m.node(X, 0.06f + s * far, c * far, u + 0.003f + 0.244f * f, v + 0.004f, col); m.node(X, 0.06f + s * near, c * near, u + 0.003f + 0.244f * f, v + 0.246f, col); }
            m.net(OWN, false, 2);
        }
    }
    /** All of it runs into the open hand. */
    private static void palm(MagicMesh m, float t) {
        float k = clamp((t - 0.3f) / 11), on = t < OUT ? k : 1 - smooth((t - SHUT) / 4); if (on <= 0) return; at(HAND_R); float x = ox + 0.12f, y = oy - 1.5f, z = oz;
        m.light(x, y, z, (first ? 0.30f : 0.75f) * (0.3f + k * k) * on, GOLD, on); if (t >= OUT) return;
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float q = frac(t * 0.11f + rnd(i, 530)), a = TAU * rnd(i, 531), r = (first ? 0.9f : 2.0f) * (1 - q * q), v = 0.26f * (0.4f + q) * (first ? 0.4f : 1), X = 0.5f * (rnd(i, 532) - 0.3f), Y = sin(a), Z = cos(a); m.streak(SOFT, true, x + X * r, y + Y * r, z + Z * r, -X * v, -Y * v, -Z * v, first ? 0.008f : 0.018f, alpha(AMBER, 0), alpha(STRAW, k * smooth(q * 5))); }
        if (t > 6) { int b = beat(t, 540); float a = -0.6f + 0.9f * (rnd(b, 1) - 0.5f), r = mix(1.42f, 0.40f, clamp((t - 2) / 10)); bolt(m, 1.6f, 0.06f + sin(a) * r, cos(a) * r, x, y, z, b, first ? 0.012f : 0.035f, 0.35f, GOLD, STRAW, k, 6, 0); }     // the band feeds the hand
    }

    /** The bolt: one, as thick as a tower at its far end, white-hot nearly to the rim. It is kinked like any bolt, and new every second tick; three heavy arms tear off it. */
    private static float wide(float x, float p, float live) { return (0.10f + 0.112f * x) * p * 0.8f * live; }
    private static void beam(MagicMesh m, float a, float len, float p) {
        if (a < 0) return; float head = 1 + (len + 1.2f) * clamp(a / 1.8f), close = clamp((a - (SHUT - OUT)) / 3), live = (1 - smooth(close)) * (0.90f + 0.10f * sin(a * 2.6f)) * (1 + 0.40f * (1 - ease(a / 3))); if (live < 0.02f) return;
        int b = (int) (a / 2) * 17;
        for (int o = 0; o < 4; o++) {
            float g = o == 0 ? 1.12f : o == 1 ? 1 : o == 2 ? 0.80f : 0.66f, more = o == 0 ? 0.04f : 0; int s = o < 2 ? 24 : 16, n = 7;
            for (int i = 0; i <= n; i++) {                                       // needles lie along it, each with its own reach: a ragged burst from the front, a torn bolt from the side
                float x0 = mix(1.05f, head, i / (float) n), kink = i == 0 || i == n ? 0 : wide(x0, p, live) * 0.75f, dy = kink * (rnd(i, b + 6) - 0.5f) * 1.2f + (i % 2 == 0 ? 0.30f : -0.30f) * kink, dz = kink * (rnd(i, b + 7) - 0.5f) + (i % 2 == 0 ? -0.35f : 0.35f) * kink;
                for (int k = 0; k <= s; k++) { int q = k % s, side = q * 24 / s; float w = TAU * (q + 0.5f * rnd(side, b)) / s, spike = rnd(side, b + 3), R = wide(x0, p, live) * g * (side % 2 == 0 ? 0.80f + (o < 2 ? 0.95f : 0.35f) * spike * spike : 0.64f + 0.12f * spike) * (0.88f + 0.24f * rnd(i * 24 + side, b + 4)) + more, y = 0.06f + dy + sin(w) * R; m.node(x0 + (i == n ? 1.4f * spike : 0), y, cos(w) * R + dz, 0.5f, 0.5f, alpha(o == 0 ? INK : o == 1 ? blend(GOLD, AMBER, 0.6f * rnd(i * 24 + side, b + 9)) : o == 2 ? STRAW : WHITE, smooth((y + 1.52f) / 0.4f))); }
            }
            m.net(SOFT, false, s + 1);
        }
        for (int k = 0; k < 3 && a > 1; k++) {
            float w = k == 0 ? 0.9f : k == 1 ? 2.5f : 5.9f, x0 = len * (0.42f + 0.16f * k), r0 = wide(x0, p, live) * 0.6f; int s = beat(a, 560 + k); w += 0.5f * (rnd(s, 1) - 0.5f); float r1 = 6.2f + 2.2f * rnd(s, 2);
            bolt(m, x0, sin(w) * r0, cos(w) * r0, x0 + len * 0.30f, Math.max(-1.42f, sin(w) * r1), cos(w) * r1, s, 0.24f * p * 0.8f * (1 - close), 0.30f, GOLD, WHITE, smooth((1 - close) * 5), 7, k == 0 ? 1 : 0);
        }
        for (int k = 0; k < 8; k++) {                                            // speed lines, outside of it only
            float q = frac(a * 0.21f + rnd(k, 570)), w = TAU * k / 8 + rnd(k, 571), x = mix(1.5f, len, q * 0.7f), l = 3 + 3.5f * rnd(k, 572), r = wide(x, p, 1) * (1.5f + 0.4f * rnd(k, 573)), R = wide(x + l, p, 1) * (1.7f + 0.4f * rnd(k, 573)); if (x + l > head) continue; float y = sin(w) * r, Y = sin(w) * R; if (Y < -1.4f) continue;
            pull(m, x + l, Y, cos(w) * R, x, y, cos(w) * r, (0.02f + 0.008f * x) * (0.6f + rnd(k, 574)), 0, k, INK, (1 - close) * 0.9f);
        }
    }

    /** The recoil: behind him the ground is ripped open and thrown back, under the beam it is ploughed to both sides. */
    private static void torn_ground(MagicMesh m, float a, float len, float p) {
        if (a < 0) return; float g = -1.46f, left = 1 - smooth((a - 20) / 11), run = clamp(a / 2);
        for (int o = 0; o < 3; o++) {                                           // the furrow: ink wide, a burning lip, ink again
            for (int i = 0; i <= 16; i++) { float f = i / 16f * run, x = mix(1.4f, len + 0.8f, f), w = (0.20f + 0.055f * x) * (o == 0 ? 1.25f : o == 1 ? 0.80f : 0.58f) * p * 0.8f; for (int j = -1; j <= 1; j += 2) { float q = w * (0.6f + 0.8f * rnd(i * 2 + j, 600)); m.node(x + 0.25f * j * rnd(i, 603), g + 0.012f * o, j * q, 0.5f, 0.5f, alpha(o == 1 ? blend(GOLD, RUST, smooth((a - 6) / 15)) : INK, left * (o == 0 ? 0.8f : 1) * smooth(i * 0.5f))); } }
            m.net(SOFT, false, 2);
        }
        for (int k = 0; k < 7; k++) {                                            // claws of the recoil behind his heels
            float w = 3.1416f + (k - 3) * 0.27f + 0.12f * (rnd(k, 605) - 0.5f), l = (2.4f + 1.9f * rnd(k, 606)) * ease(a / 2.2f); path(-0.35f, g + 0.01f, (k - 3) * 0.10f, -0.35f + cos(w) * l, g + 0.01f, sin(w) * l, 7, 610 + k, 0.13f, 0.30f, 1, 0.02f); stroke(m, 1.5f, 0.03f, false, INK, INK, left); stroke(m, 0.55f, 0, false, GOLD, RUST, left * (1 - smooth((a - 5) / 12)));
        }
        for (int i = 0, n = m.some(24, 9); i < n; i++) {
            float s = i % 2 == 0 ? 1 : -1; if (i % 3 == 0) clod(m, i, -0.8f - rnd(i, 621), (rnd(i, 622) - 0.5f) * 1.6f, -0.12f - 0.22f * rnd(i, 623), 0.26f + 0.36f * rnd(i, 624), (rnd(i, 625) - 0.5f) * 0.2f, a - 0.4f - 1.5f * rnd(i, 626), g, 0.026f + 0.034f * rnd(i, 627));
            else { float f = (i + rnd(i, 628)) / n, x = mix(2, len, f); clod(m, i, x, s * 0.3f, 0.10f, 0.24f + 0.34f * rnd(i, 629), s * (0.07f + 0.15f * rnd(i, 630)), a - 1.8f * f, g, 0.026f + 0.036f * rnd(i, 631)); }
        }
        for (int i = 0, n = m.some(30, 12); i < n; i++) {
            float s = i % 2 == 0 ? 1 : -1, f = (i + rnd(i, 640)) / n; boolean rear = i % 3 == 0; float q = (a - (rear ? 0.2f : 2 * f)) / 15; if (q <= 0 || q >= 1) continue; float o = ease(q);
            float x = rear ? -0.7f - (1.2f + 3.2f * rnd(i, 641)) * o : mix(1.8f, len, f), z = rear ? s * (0.2f + 2.0f * rnd(i, 642) * o) : s * (0.3f + 0.05f * x + (1.3f + rnd(i, 643)) * o); m.sprite(SMOKE, false, x, g + 0.25f + 0.9f * o * rnd(i, 644), z, 0.4f + 0.9f * o, i * 1.3f + q, alpha(blend(DUST, EARTH, q), 0.75f * (1 - q)));
        }
    }

    private static void struck(MagicMesh m, float a, float dur, float len, float p) {
        blast(m, len + 0.3f, 0.06f, 0, 2.7f * p * 0.8f * ease(a / 2), 700 + (int) (a / 2) * 3, GOLD, STRAW, 1 - smooth((a - 4) / 3));
        if (a > 8) smoke(m, len, -1.46f, 1.7f, a - 8, dur - 8, 720, AMBER);
        sparks(m, len, 0, 0, 5, a / 14, m.some(22, 10), 730, GOLD, STRAW, -1.45f);
    }

    // ------------------------------------------------------------------ Thunderbird Cavalry
    private static final float LOOSE = 10, DIVE = 13.6f, LAND = 18.2f;
    private static void cavalry(MagicMesh m, float t, float dur, float len, float p) {
        float cant = first ? 0.22f : 0.30f, up = ease((t - 0.8f) / 4), draw = smooth((t - 3) / 6), snap = clamp((t - LOOSE) / 1.2f), away = smooth((t - 19) / 8); at(HAND_L); float x = ox + 0.06f, y = oy - 1.5f, z = oz, size = (first ? 0.022f : 0.052f) * up * (1 - away);
        PaintFigure.bend(0, 0, 0, cant); float flex = 0.30f * draw * (1 - snap) - 0.12f * snap * (float) Math.exp(-(t - LOOSE) * 0.5f) * cos((t - LOOSE) * 3); PaintFigure.bend(1, -flex, 0, 0); PaintFigure.bend(2, flex, 0, 0);
        if (size > 0.002f) BOW.draw(m, x, y, z, size, 1.5708f, 0, -99, 99, 0.1f, 0xFFFFFFFF);
        float reach = 30 * size, tx = -(4 + 14 * (draw * (1 - snap))) * size, cz = sin(cant), cy = cos(cant); at(HAND_R); float hx = mix(x - 0.15f, first ? 0.50f : ox + 0.05f, draw), hy = mix(y, first ? -0.30f : oy - 1.5f, draw), hz = mix(z, first ? -0.10f : oz, draw);
        if (t > 2.5f && size > 0.004f) for (int s = -1; s <= 1; s += 2) {        // the string is a bolt
            float ex = x + tx, ey = y + s * cy * reach, ez = z + s * cz * reach; if (t < LOOSE) bolt(m, ex, ey, ez, hx, hy, hz, beat(t, 800 + s), first ? 0.0035f : 0.018f, 0.12f, VOLT, LILAC, smooth((t - 2.5f) / 2), 7, 0); else if (s > 0) bolt(m, ex, ey, ez, x + tx, y - cy * reach, z - cz * reach, (int) t * 7, first ? 0.005f : 0.018f, 0.20f * (1 - snap * 0.5f), VOLT, LILAC, 1 - away, 9, 0);
        }
        if (t < 6) for (int s = -1; s <= 1; s += 2) bolt(m, x - 0.5f, y + s * 3.6f, z + s * cz * 2, x, y + s * cy * reach, z + s * cz * reach, beat(t, 810 + s), 0.05f * (first ? 0.4f : 1), 0.4f, VOLT, LILAC, smooth(t / 1.2f) * (1 - smooth((t - 3) / 3)), 7, 1);
        if (t > 4 && t < LOOSE) {                                               // the arrow lies on it and drinks light
            float k = smooth((t - 4) / 3), s = first ? 0.018f : 0.050f; PaintFigure.bend(3, 0, 1.5708f, 0); BOW.part(m, 3, hx + 14 * s, mix(hy, 0, 0.3f), hz * 0.6f, s * k); m.light(x + 0.35f, y, z, (first ? 0.28f : 0.8f) * k, VOLT, k);
            for (int i = 0, n = m.some(18, 8); i < n; i++) { float q = frac(t * 0.12f + rnd(i, 820)), a = TAU * rnd(i, 821), r = 1.9f * (1 - q * q); m.streak(SOFT, true, x + 0.5f + 0.8f * (1 - q), y + sin(a) * r, z + cos(a) * r, 0, -sin(a) * 0.22f, -cos(a) * 0.22f, 0.018f, alpha(VOLT, 0), alpha(LILAC, k * smooth(q * 5))); }
        }
        shot(m, t - LOOSE, len, x, y, z);
        bird(m, t, len, p);
        if (t > LAND) thunder(m, t - LAND, dur - LAND, len, p);
    }
    /** Faster than the eye: one tick after the string the line is there, whole. Then it stands in the air and tears. */
    private static void shot(MagicMesh m, float a, float len, float x, float y, float z) {
        if (a < 0 || a > 9) return; float on = 1 - smooth((a - 3) / 5), x0 = x + 0.5f, far = len + 1.5f, tear = clamp((a - 1.5f) / 5);
        path(x0, y * 0.5f, z * 0.5f, far, 0.05f, 0, 14, 830 + (int) (a / 2), 0.055f * on, 0.004f + 0.05f * tear, 1, 1); for (int i = 0; i < bn; i++) bw[i] = on * (first ? 0.006f + 0.0055f * i : 0.045f + 0.002f * i); stroke(m, 2.6f, 0.02f, false, INK, INK, on); stroke(m, 1.3f, 0, false, VOLT, VOLT, on); stroke(m, 0.6f, 0, false, WHITE, WHITE, on);
        if (a < 4) { blast(m, x + 0.25f, y, z, (first ? 0.30f : 1.0f) * ease(a), 840, VOLT, LILAC, 1 - smooth((a - 0.5f) / 2)); blast(m, len, 0.05f, 0, 1.7f * ease(a / 1.2f), 841, VOLT, LILAC, 1 - smooth((a - 1) / 2.5f)); }
        for (int k = 0; k < 12 && a < 6; k++) { float w = TAU * (k + 0.8f * rnd(k, 842)) / 12, r = (0.5f + 0.8f * rnd(k, 843)) * (1 + 0.15f * a), xa = 1.5f + 6 * rnd(k, 844), l = 4 + 5 * rnd(k, 845); float Y = sin(w) * r; if (Y < -1.35f) continue; pull(m, xa, Y, cos(w) * r, xa + l, Y * 0.6f, cos(w) * r * 0.6f, 0.012f + 0.028f * rnd(k, 846), 0, k, k % 4 == 0 ? VOLT : INK, 0.95f * (1 - smooth((a - 1.5f) / 4))); }
    }
    /** The thunderbird: it rises out of a cloud behind the bow, waits with its wings up while the arrow is already there, and goes after it. */
    private static void bird(MagicMesh m, float t, float len, float p) {
        float in = ease((t - 0.6f) / 5), wait = smooth((t - LOOSE) / 2.5f), go = clamp((t - DIVE) / (LAND - DIVE)), k = go * go, gone = clamp((t - LAND) / 0.5f); if (t < 0.6f || gone >= 1) return;
        float x = mix(first ? 6 : 0.35f - 0.35f * wait * (1 - go), len, k), y = mix((first ? 1.15f : 2.0f) + (first ? 0.15f : 0.45f) * wait * (1 - go) + 0.08f * sin(t * 0.5f), 0.15f, smooth(go * 1.5f)), size = 0.046f * p * 0.72f * (0.35f + 0.65f * in) * ((first ? 0.85f : 1.15f) + 1.2f * go), fold = 0.62f * smooth(go * 1.6f), flap = 0.16f * sin(t * 0.6f);
        PaintFigure.rest(); float rear = mix(1.32f, 0.72f, fold / 0.62f), look = 1 - smooth(go * 3); PaintFigure.bend(0, -rear, 0, 0.25f * sin(go * 6)); PaintFigure.bend(1, rear + 0.2f * (1 - look), 0, 1.35f * look); PaintFigure.bend(2, 0.5f * wait, 0, 0);
        float raise = mix(mix(1.2f, 0.12f, in) + flap, 0.10f, fold), sweep = mix(-0.20f - 0.18f * wait, 0.55f, fold);
        PaintFigure.bend(3, 0, sweep, raise); PaintFigure.bend(4, 0, mix(-0.1f, 0.45f, fold), mix(0.35f - 0.6f * flap, 0, fold)); PaintFigure.bend(5, 0, -sweep, -raise); PaintFigure.bend(6, 0, -mix(-0.1f, 0.45f, fold), -mix(0.35f - 0.6f * flap, 0, fold)); PaintFigure.bend(7, 0.12f * sin(t * 0.7f), 0, 0);
        BIRD.draw(m, x, y, 0, size, 1.5708f, 0, mix(4, -5, in), 99, 0.5f, 0xFFFFFFFF);
        if (go <= 0) {
            m.halo(x, y, 0, 1.2f, 3.4f * in, alpha(VOLT, 0.42f * in));
            for (int i = 0, n = m.some(20, 9); i < n; i++) { float a = TAU * i / n + t * 0.04f, r = 1.5f + 0.9f * rnd(i, 850); m.sprite(SMOKE, false, x + 1.5f + 0.3f * rnd(i, 853), y + 0.15f + sin(a) * r * (0.15f + 0.45f * rnd(i, 854)), cos(a) * r * (0.3f + 1.2f * rnd(i, 855)), 0.95f * in * (0.7f + 0.6f * rnd(i, 851)), i + t * 0.04f, alpha(blend(INK, NIGHT, 0.6f * rnd(i, 852)), 0.9f * in)); }
            for (int i = 0; i < 3; i++) { int b = beat(t + i * 0.6f, 860 + i); float s = i == 1 ? -1 : 1; bolt(m, x, y + 0.3f, s * 0.3f, x + (rnd(b, 1) - 0.5f) * 1.5f, y + (0.4f + 1.2f * rnd(b, 2)) * (i == 2 ? -1 : 1), s * (1.8f + 1.4f * rnd(b, 3)), b, 0.035f, 0.45f, VOLT, LILAC, in, 7, 1); }
            return;
        }
        for (int s = -1; s <= 1; s += 2) for (int o = 0; o < 2; o++) {          // what it drags: two sheets of torn night behind the wings
            float back = Math.min(x + 1.2f, 6.5f) * (o == 0 ? 1 : 0.7f); for (int j = 0; j <= 5; j++) for (int i = 0; i <= 5; i++) { float f = j / 5f, w = i / 5f, h = 0.35f * f * sin(i * 1.9f + t * 1.4f + o + s); m.node(x - 0.4f - back * f * (1 - 0.3f * w * rnd(i, 870)), y + 0.1f + h - 0.1f * o, s * (0.15f + w * 1.5f * (1 - 0.35f * f)), i * 0.23f + o * 0.3f, f * 1.2f - t * 0.25f, alpha(o == 0 ? blend(VOLT, NIGHT, f) : INK, (1 - gone) * (1 - f * f))); } m.net(FLAME, false, 6);
        }
        for (int i = 0; i < 2; i++) { int b = beat(t, 880 + i); float s = i % 2 == 0 ? 1 : -1; bolt(m, x, y, s * 0.6f, x - 2.5f - 2 * rnd(b, 1), i < 2 ? -1.42f : 0.8f + rnd(b, 2), s * (1.2f + 1.4f * rnd(b, 3)), b, 0.06f, 0.4f, VOLT, LILAC, 1, 7, 1); }
        for (int i = 0, n = m.some(16, 7); i < n; i++) { float f = i / (float) n, X = mix(0, x, f), q = 1 - (x - X) / Math.max(1, len); if (q <= 0) continue; float s = i % 2 == 0 ? 1 : -1; m.sprite(SMOKE, false, X, -1.2f + 0.4f * (1 - q), s * (0.5f + 2 * (1 - q)), 0.5f + 0.6f * (1 - q), i, alpha(DUST, 0.65f * q)); }
    }
    /** Now the thunder: the sky falls on the place where the arrow has long been. */
    private static void thunder(MagicMesh m, float a, float dur, float len, float p) {
        float on = 1 - smooth((a - 3) / 6), q = a / dur, out = ease(a / 5), g = -1.45f;
        if (a < 9) for (int k = 0; k < 3; k++) { float w = (k - 1) * 2.4f; boolean mid = k == 1; int b = beat(a, 900 + k); bolt(m, len + 1.5f * (rnd(b, 1) - 0.5f), mid ? 13 : 9 + 2 * rnd(b, 2), w * 1.9f + 1.2f * (rnd(b, 3) - 0.5f), len + (mid ? 0 : rnd(k, 4) - 0.2f), g, w * 0.9f, b, mid ? 0.50f * on : 0.13f * on, 0.22f, VOLT, mid ? WHITE : LILAC, smooth(on * 5), mid ? 11 : 8, mid ? 3 : 0); }
        cracks(m, len, g + 0.02f, 0, 7, 3.9f, out, 1 - smooth((a - 6) / 10), 1 - smooth((q - 0.7f) / 0.3f), a, 905, VOLT, LILAC);
        blast(m, len, 0.2f, 0, 3.9f * p * 0.8f * ease(a / 1.6f), 910 + (int) (a / 2), VOLT, LILAC, 1 - smooth((a - 1.5f) / 2.5f));
        plane(0, 0); shock(m, len, g + 0.05f, 0, 5.4f, a / 9, 0.55f, 915, VOLT, LILAC);
        dust(m, len, g, 0, 4.6f, a / 16, m.some(18, 8), 920, 1.2f); sparks(m, len, 0.2f, 0, 5, a / 11, m.some(24, 10), 921, VOLT, LILAC, g);
        if (a > 2) smoke(m, len, g, 1.7f, a - 2, dur - 2, 930, NIGHT);
        for (int i = 0, n = m.some(26, 10); i < n; i++) {                       // its feathers come down, each a kinked splinter, and burn out
            float w = TAU * rnd(i, 940), r = (1 + 3.6f * rnd(i, 941)) * ease(a / 7), h = 0.6f + 3.2f * rnd(i, 942) * ease(a / 4) - 0.016f * a * a * (0.6f + rnd(i, 943)), z = sin(w) * r + 0.25f * sin(a * 0.4f + i), s = 1 - smooth((q - 0.5f - 0.3f * rnd(i, 944)) / 0.2f), l = 0.26f + 0.24f * rnd(i, 945), tilt = a * 0.22f * (rnd(i, 946) - 0.5f) + i; if (h < g || s <= 0) continue;
            float X = len + cos(w) * r, c = cos(tilt) * l, d = sin(tilt) * l; path(X - c, h - d, z, X + c, h + d, z + 0.1f, 3, i, 0.06f * s, 0.35f, 0.2f, 0.1f); stroke(m, 1.5f, 0.02f, false, INK, INK, s); stroke(m, 0.8f, 0, false, VOLT, LILAC, s);
        }
    }

    // ================================================================== the other pages of the fist fighter

    /** Three tears of a claw, side by side and not alike, from upper left to lower right (or mirrored). */
    private static void claws(MagicMesh m, float x, float y, float z, float r, float s, float a, int seed) {
        float out = ease(a / 1.2f), on = 1 - smooth((a - 2.5f) / 3.5f); if (a < 0 || on <= 0) return;
        for (int k = 0; k < 3; k++) {
            float o = (k - 1) * 0.42f * r, l = r * (k == 1 ? 1.25f : 0.8f + 0.25f * rnd(k, seed)), y0 = y + l + o * 0.5f, z0 = z - s * (l * 0.6f) + o * 1.05f, y1 = y - l + o * 0.5f, z1 = z + s * l * 0.6f + o * 1.05f; path(x, y0, z0, x + 0.12f, mix(y0, y1, out), mix(z0, z1, out), 5, seed + k, 0.13f * r * on, 0.10f, 0.1f, 0.05f); bw[2] *= 1.5f; bw[3] *= 1.3f;
            if (real) { light(m, AZURE, FROST, on, 0); continue; }
            stroke(m, 1.9f, 0.05f * r, false, INK, INK, on); stroke(m, 1.15f, 0, false, AZURE, AZURE, on); stroke(m, 0.5f, 0, false, WHITE, FROST, on);
        }
    }

    /** A ball that is no ball: plates of black glass round a white heart, light in the joints between them. {@code apart} 0..1 lets the plates go. */
    private static void ball(MagicMesh m, float x, float y, float z, float r, float t, float apart, int seed, int hue, int pale, float on) {
        m.halo(x, y, z, 0.2f, r * 1.7f, alpha(hue, 0.32f * on)); blast(m, x, y, z, r * 1.05f, seed + (int) (t / 2), hue, pale, on);
        for (int i = 0; i < 16; i++) {                                          // plates, spread like the seeds of a sunflower
            float v = 1 - 2 * (i + 0.5f) / 16, w = i * 2.4f + t * 0.16f, c = (float) Math.sqrt(1 - v * v), X = cos(w) * c, Y = v, Z = sin(w) * c, R = r * (0.92f + 2.2f * apart * (0.5f + rnd(i, seed))), s = r * (0.30f + 0.16f * rnd(i, seed + 1)) * (1 - apart * 0.6f), ax = -sin(w), az = cos(w), tx = -az * Y, ty = az * X - ax * Z, tz = ax * Y;
            for (int o = 0; o < 2; o++) { float g = o == 0 ? 1.28f : 1, q = R + o * 0.05f * r; for (int k = 0; k < 4; k++) { float p = (k == 0 || k == 1 ? -1 : 1) * g * s * (0.7f + 0.6f * rnd(i * 4 + k, seed + 2)), u = (k == 0 || k == 2 ? -1 : 1) * g * s * (0.7f + 0.6f * rnd(i * 4 + k, seed + 3)); m.node(x + X * q + ax * p + tx * u, y + Y * q + ty * u - apart * apart * 0.6f, z + Z * q + az * p + tz * u, 0.5f, 0.5f, alpha(o == 0 ? hue : INK, on * (1 - smooth((apart - 0.6f) / 0.4f)))); } m.net(SOFT, false, 2); }
        }
        for (int k = 0; k < 3; k++) { int b = beat(t + k * 0.6f, seed + 10 + k); float w = TAU * rnd(b, 1), v = TAU * rnd(b, 2), R = r * 1.15f; bolt(m, x + cos(w) * R * 0.7f, y + sin(v) * R * 0.8f, z + sin(w) * R * 0.7f, x + cos(w + 1.7f) * R * 1.5f, y + sin(v + 1.4f) * R * 1.5f, z + sin(w + 1.7f) * R * 1.5f, b, 0.055f * r, 0.5f, hue, pale, on, 6, 0); }
    }
    /** Thunderclap Crumbling Orb: it swells between the claws, is thrown, and loses its shell on the way. The server's ball flies 2.2 blocks a tick. */
    private static void orb(MagicMesh m, float t, float dur, float len, float p) {
        float x = Math.max(first ? 1.7f : 0.7f, 2.2f * t), fly = smooth((x - 1.5f) / 3), r = 0.62f * p * ease((t + 0.4f) / 1.6f) * (first ? 0.45f + 0.55f * fly : 1), y = -0.25f * (1 - fly), late = clamp((x - len) / 3); if (late < 1) ball(m, Math.min(x, len), y, 0, r, t, late * 0.5f, 1060, AZURE, FROST, 1 - late);
        for (int i = 0, n = m.some(26, 12); i < n; i++) {                        // what crumbles off: black splinters with a glowing edge, they fall and lie
            float f = (i + rnd(i, 1061)) / n, X = mix(1.8f, len, f), a = t - X / 2.2f; if (a <= 0) continue; float w = TAU * rnd(i, 1062), d = 0.35f + (0.05f + 0.05f * rnd(i, 1063)) * a, Y = Math.max(-1.42f, sin(w) * d - 0.022f * a * a), s = (0.07f + 0.10f * rnd(i, 1064)) * (1 - smooth((a - 4) / 6)), tip = a * (rnd(i, 1065) - 0.5f) * (Y > -1.4f ? 0.7f : 0) + i; if (s < 0.004f) continue; float c = cos(tip) * s, q = sin(tip) * s; if (first && Math.abs(Y) < 0.35f && X < 6) continue;
            path(X - c, Y - q, cos(w) * d, X + c, Y + q, cos(w) * d + s, 2, i, s * 0.7f, 0.5f, 0.3f, 0.1f); stroke(m, 1.5f, 0.012f, false, AZURE, FROST, 1); stroke(m, 1, 0, false, INK, INK, 1);
        }
        float on = 1 - smooth((t - 6) / 7), back = Math.max(1.8f, Math.min(x, len) - 6 + t * 0.2f); if (Math.min(x, len) - back > 1) for (int k = 0; k < 2; k++) bolt(m, Math.min(x, len) - 0.3f, y, 0, back, (k - 0.5f) * 0.9f, (0.5f - k) * 0.9f, beat(t, 1070 + k), first ? 0.03f : 0.075f, 0.24f, AZURE, FROST, on * (1 - late), 9, 1);
        for (int k = 0; k < 6 && t < 9; k++) { float w = TAU * (k + rnd(k, 1071)) / 6, X = Math.min(x, len) - 1.5f - 3 * rnd(k, 1072), Y = sin(w) * 0.8f; if (X < 2) continue; pull(m, X + 1, Y, cos(w) * 0.8f, X - 1.6f, Y * 1.2f, cos(w), 0.035f, 0, k, INK, on); }
    }
    private static float high(int k) { return k % 3 == 0 ? 2.7f : k % 3 == 1 ? 1.1f : 1.9f; }
    /** Its end: the shell cracks open, plates fly, and a web of bolts stands over all that it hurts. */
    private static void crumble(MagicMesh m, float t, float dur, float p) {
        float g = -1.1f, q = t / dur, k0 = p * 0.95f, R = 2.46f * p, web = 1 - smooth((t - dur + 9) / 6), open = ease(t / 5);      // R: what the server hurts
        if (t < 12) ball(m, 0, 0.35f, 0, 0.95f * k0 * (0.85f + 0.4f * ease(t / 2)), t, clamp((t - 1) / 9), 1060, AZURE, FROST, 1 - smooth((t - 7) / 5)); blast(m, 0, 0.3f, 0, 3.0f * k0 * ease(t / 1.5f), 1080 + (int) (t / 2), AZURE, FROST, 1 - smooth((t - 1.6f) / 2));
        for (int k = 0; k < 7; k++) {                                           // the web: threads out of the heart to the edge, and threads between them
            int b = beat(t + 0.4f * k, 1082 + k), c = beat(t + 0.4f * k + 1, 1480 + k); float w = TAU * (k + 0.5f * rnd(k, 1081)) / 7, v = TAU * (k + 1 + 0.5f * rnd((k + 1) % 7, 1081)) / 7, far = R * (0.85f + 0.25f * rnd(k, 1083)) * open, far1 = R * (0.85f + 0.25f * rnd((k + 1) % 7, 1083)) * open, h = high(k) * k0 * (0.6f + 0.4f * web) * open, th = (0.085f + 0.08f * (1 - smooth((t - 4) / 6))) * k0; if (web <= 0.02f) break;
            bolt(m, 0, 0.3f * web, 0, cos(w) * far * 0.55f, g + h, sin(w) * far * 0.55f, b, th * 1.2f, 0.30f, AZURE, FROST, smooth(web * 3), 6, 0); bolt(m, cos(w) * far * 0.55f, g + h, sin(w) * far * 0.55f, cos(w) * far, g, sin(w) * far, b + 3, th, 0.32f, AZURE, FROST, smooth(web * 3), 5, k % 2);
            if (t > 2 && rnd(c, 1) > 0.25f) bolt(m, cos(w) * far, g + 0.05f, sin(w) * far, cos(v) * far1, g + 0.05f, sin(v) * far1, c, th * 0.75f, 0.28f, AZURE, FROST, smooth(web * 3), 6, 0);
            if (t > 1 && rnd(c, 2) > 0.45f) bolt(m, cos(w) * far * 0.55f, g + h, sin(w) * far * 0.55f, cos(v) * far1 * 0.55f, g + high((k + 1) % 7) * k0 * (0.6f + 0.4f * web) * open, sin(v) * far1 * 0.55f, c + 5, th * 0.7f, 0.28f, AZURE, FROST, smooth(web * 3), 5, 0);
        }
        cracks(m, 0, g, 0, 6, 2.9f * k0, ease(t / 3), web, web, t, 1090, AZURE, FROST); plane(0, 0); shock(m, 0, g + 0.04f, 0, 3.8f * k0, t / 8, 0.45f, 1091, AZURE, FROST); shock(m, 0, g + 0.04f, 0, 3.6f * k0, (t - 9) / 8, 0.3f, 1095, AZURE, FROST);
        dust(m, 0, g, 0, 3, t / 14, m.some(14, 7), 1092, 1); sparks(m, 0, 0, 0, 3.4f, t / 12, m.some(20, 9), 1093, AZURE, FROST, g); if (t > 3) smoke(m, 0, g, 1.1f, t - 3, dur - 3, 1094, NAVY);
    }

    /** One ring of writing. {@code flat}: it lies like a crown, else it stands across the look. */
    private static void band(MagicMesh m, float x, float y, float z, float r, float wide, float turn, float written, float hot, float on, boolean flat, int hue) {
        if (on <= 0.02f) return;
        for (int o = 0; o < 2; o++) for (int i = 0; i < 14; i++) {
            float pen = clamp(written * 14 - i); if (pen <= 0) continue; int k = (i * 5) % 8, col = o == 0 ? alpha(INK, 0.85f * on) : alpha(blend(hue, WHITE, hot * 0.8f), on); float u = (k % 4) * 0.25f, v = (k / 4) * 0.25f, e = 0.02f * o;
            for (int j = 0; j <= 2; j++) { float f = j * 0.5f * pen, a = TAU * (i + f) / 14 - turn, c = cos(a), s = sin(a), far = flat ? r : r + wide * 0.35f, near = flat ? r : r - wide * 0.65f, h1 = flat ? wide * 0.5f : 0, h0 = -h1; float R = far + (flat ? e : 0), q = near + (flat ? e : 0); if (flat) { m.node(x + c * R, y + h1 + 0.30f * c * R, z + s * R, u + 0.003f + 0.244f * f, v + 0.004f, col); m.node(x + c * q, y + h0 + 0.30f * c * q, z + s * q, u + 0.003f + 0.244f * f, v + 0.246f, col); } else { m.node(x - e, y + s * R, z + c * R, u + 0.003f + 0.244f * f, v + 0.004f, col); m.node(x - e, y + s * q, z + c * q, u + 0.003f + 0.244f * f, v + 0.246f, col); } }
            m.net(OWN, false, 2);
        }
    }

    /** Own eyes, on the run: strokes that fly past on all sides. */
    private static void rush(MagicMesh m, float a, float dur) {
        if (first && a > 0 && a < dur) for (int k = 0; k < 12; k++) { float w = TAU * (k + 0.8f * rnd(k, 1133)) / 12, R = 1.0f + 0.8f * rnd(k, 1134), x = m.eye(0) + 2.2f + 2 * rnd(k, 1135); pull(m, x + 4, sin(w) * R * 1.3f + 0.5f, cos(w) * R * 1.3f, x, sin(w) * R + 0.5f, cos(w) * R, real ? 0.025f : 0.05f, 0, k, real ? k % 2 == 0 ? FROST : hue() : k % 3 == 0 ? hue() : INK, 1 - smooth((a - 0.4f * dur) / (0.6f * dur))); }
    }

    /** Keraunos: rings of writing behind him are pressed together like a spring, and he is the point of a white wedge. Body high, ground one block lower. */
    private static void keraunos(MagicMesh m, float t, float dur, float len, float p) {
        float g = -0.97f, off = 1.2f, a = t - off, tip = len * ease(a / 1.8f), live = 1 - smooth((a - 3.5f) / 5), w0 = 1.05f * (0.7f + 0.2f * p);
        if (!first) for (int k = 0; k < 3; k++) { float press = ease(t / off), x = -0.4f - (k + 1) * mix(0.75f, 0.16f, press) - (a > 0 ? k * 0.7f * ease(a / 3) : 0); band(m, x, 0.1f, 0, (0.75f + 0.38f * k) * (1 + (a > 0 ? 0.5f * ease(a / 4) : 0)), 0.34f, t * 0.25f * (k % 2 == 0 ? 1 : -1), 1, 0.6f, 1 - smooth((a - 1) / 4), false, AZURE); }
        if (t < 9 || !first) cracks(m, -0.3f, g, 0, 5, 3.0f, ease(t / 2), 1 - smooth(t / 10), 1 - smooth((t - dur + 6) / 6), t, 1100, AZURE, FROST); dust(m, -0.5f, g, 0, 3.2f, t / 13, m.some(14, 7), 1101, 1);
        if (a > 0 && live > 0 && tip > 1.5f) {
            int b = (int) (a / 2) * 13; float rear = Math.min(tip - 1, Math.max(first ? 6 : 0, len * clamp((a - 3) / 6) * 0.75f));
            for (int o = 0; o < 3; o++) { int s = 14; float h = o == 0 ? 1.7f : o == 1 ? 1 : 0.5f;                         // a wedge of light: glow, blue, white heart; torn at the back
                for (int i = 0; i <= 7; i++) { float f = i / 7f, x = mix(rear, tip - 0.6f, f), wide = w0 * live * (0.05f + 0.75f * (float) Math.pow(1 - (x - rear * 0.6f) / Math.max(1, tip - rear * 0.6f), 0.8f)); for (int k = 0; k <= s; k++) { int q = k % s; float v = TAU * q / s, sp = rnd(q, b + 1), R = wide * h * (o == 0 ? 1 : 0.65f + 0.6f * rnd(i * 20 + q, b + 2)), y = Math.max(g + 0.03f * (4 - o), sin(v) * R); m.node(x - (i == 0 ? 2.2f * sp * wide : 0), y, cos(v) * R, 0.5f, 0.5f, alpha(o == 0 ? GLOW : o == 1 ? AZURE : WHITE, (i == 0 ? 0 : o == 0 ? 0.10f : o == 1 ? 0.35f : 0.9f) * clamp(f * 2.5f))); } }
                m.net(SOFT, o < 2, s + 1); }
            for (int k = 0; k < 4; k++) { float w = 0.3f + 2.6f * k / 3f, r0 = w0 * live * (0.8f + 0.4f * rnd(k, b)); bn = 12; for (int i = 0; i < 12; i++) { float f = i / 11f, j = 0.45f * (rnd(i, b + 5 * k) - 0.5f), R = r0 * (1 - 0.9f * f); bx[i] = mix(rear, tip, f); by[i] = Math.max(g + 0.05f, sin(w) * R + j); bz[i] = cos(w) * R + 0.45f * (rnd(i, b + 5 * k + 1) - 0.5f); bw[i] = (0.02f + 0.06f * rnd(i, b + k)) * live; } light(m, AZURE, FROST, smooth(live * 3), 1); }      // the current runs along it
            for (int k = 0; k < 3; k++) { int s = beat(a, 1120 + k); float x = mix(rear + 1, tip - 1, 0.2f + 0.3f * k); bolt(m, x, 0, 0, x - 1.5f - 2 * rnd(s, 1), k == 0 ? g : 1.6f * rnd(s, 2), (k == 1 ? -1 : 1) * (1.6f + 1.8f * rnd(s, 3)), s, 0.10f * live, 0.4f, AZURE, FROST, smooth(live * 4), 7, 1); }
        }
        if (a > 0) for (int k = 0; k < 5; k++) { float f0 = k / 5f, f1 = Math.min(f0 + 0.19f, tip / len), on = 1 - smooth((t - 10 - 1.2f * k) / 5); if (f1 <= f0 || on <= 0) continue; path(len * f0, g, 0, len * f1, g, 0, 5, 1130 + k, 0.05f, 0.35f, 0.5f, 0.5f); for (int i = 0; i < bn; i++) by[i] = g; stroke(m, 1, 0.01f, false, INK, INK, 0.8f * on); stroke(m, 0.6f, 0.01f, true, FROST, AZURE, on * (1 - smooth((t - 6) / 6))); }
        rush(m, a, 4); through(m, t, a < 0 ? 0.9f : 1 - smooth((a - 5) / 4), g, 1137, AZURE, FROST);
        
        if (first && t < 2) for (int k = 0; k < 4; k++) { float z = (k - 1.5f) * 1.3f; bolt(m, 4.5f, g, z * 1.5f, 2.3f, g, z, beat(t, 1136 + k), 0.03f, 0.5f, AZURE, FROST, 1, 6, 0); }
        float l = t - off - 1.8f; if (l < 0) return;                              // he lands: the ground takes what is left
        boolean came = !first && m.eye(0) > 2 && Math.abs(m.eye(2)) < 1.2f; float X = len + (first ? 3.4f : 1.4f); if (came) X = Math.max(X, m.eye(0) + 4.5f); poor = true; again(m, X + 0.5f, g, first ? 1.3f : -0.7f, l - 12, 1, 1160, AZURE, FROST); blast(m, X + (first ? 1.6f : 0), first ? g + 0.3f : 0, 0, (first ? 0.9f : came ? 1.2f : 2.5f) * ease(l / 1.4f), 1140 + (int) (l / 2), AZURE, FROST, 1 - smooth((l - 1.5f) / 2.5f)); cracks(m, X - 0.6f, g, 0, 6, 3.6f, ease(l / 3), 1 - smooth((l - 3) / 8), 1 - smooth((t - dur + 5) / 5), t, 1141, AZURE, FROST); live(m, X - 0.6f, g, 0, 6, 3.6f, stay(l - 1, 11, dur - 5), t, 1141, AZURE, FROST); 
        for (int k = 0; k < 3 && l < 9; k++) { int b = beat(l, 1142 + k); bolt(m, X, g + 0.1f, 0, X + 2.5f + 2.5f * rnd(b, 1), g + (k == 1 ? 1.4f : 0.05f), (k - 1) * (1.4f + 1.6f * rnd(b, 2)), b, first ? 0.05f : 0.12f, 0.4f, AZURE, FROST, 1 - smooth((l - 4) / 5), 8, 1); }
        dust(m, X, g, 0, 3.6f, l / 14, m.some(16, 8), 1150, 1.1f); sparks(m, X, g + 0.4f, 0, 4, l / 11, m.some(20, 9), 1151, AZURE, FROST, g); for (int i = 0, n = m.some(9, 5); i < n; i++) clod(m, i, X, (rnd(i, 1152) - 0.5f) * 1.5f, 0.12f + 0.16f * rnd(i, 1153), 0.25f + 0.3f * rnd(i, 1154), (rnd(i, 1155) - 0.5f) * 0.4f, l, g, 0.020f + 0.02f * rnd(i, 1156));
    }

    /** Lightning Surge, one jump: the road he took, and at its end this time a fist, claws or a kick. */
    private static void surge(MagicMesh m, float t, float dur, float len) {
        if (!first && m.eye(0) > len + 0.3f && m.eye(0) < len + 2.8f && Math.abs(m.eye(2)) < 1.2f) { arrived(m, t, dur, len, m.eye(0)); return; }      // he who jumped already stands behind the foe: he sees where the lightning runs on, not the road behind his back
        thin = t > 1.5f; poor = t > 2.2f;                                                        // the blow he is at now is drawn in full, those behind him lighter
        float g = -0.97f, run = clamp(t / 1.5f), old = clamp((t - 2.5f) / 6), on = 1 - smooth((t - 4) / 5); int b = beat(t, 1160), how = (int) (len * 5) % 3; float x0 = Math.max(first ? 1.5f : 0, len * old * 0.9f), x1 = len * run;
        if (x1 - x0 > 0.7f && on > 0) { bolt(m, x0, 0, 0, x1, 0, 0, b, first ? 0.05f : 0.14f, 0.26f, AZURE, FROST, on, t < 4 ? 9 : 7, t < 4 ? 2 : 0); path(x0, 0.4f, 0, x1, 0.5f, 0, 7, b + 1, 0.05f, 0.3f, 0.2f, 0.4f); light(m, AZURE, FROST, 0.8f * on, 1); }
        path(0, g, 0, Math.max(0.5f, x1), g, 0, 8, 1161 + how, 0.07f, 0.3f, 0.3f, 0.8f); for (int i = 0; i < bn; i++) by[i] = g; float lie = 1 - smooth((t - dur + 6) / 6); stroke(m, 1, 0.01f, false, INK, INK, 0.8f * lie); stroke(m, 0.6f, 0.01f, true, AZURE, FROST, lie);
        for (int k = 0; k < (thin ? 1 : 2); k++) { int c = beat(t + k, 1162 + k); float X = x1 * (0.15f + 0.7f * rnd(c, 1)); bolt(m, X, g, 0, X + 1.1f, g + 0.25f + 0.5f * rnd(c, 2), 0.7f * (rnd(c, 3) - 0.5f), c, 0.05f * lie, 0.6f, AZURE, FROST, smooth(lie * 3), 6, 0); }
        rush(m, t, 2.2f); through(m, t < 1.7f ? 10 + t : 99, t < 1.7f ? 1 : 0, g, 1173, AZURE, FROST); if (first) again(m, len + 5.5f, g, 0.9f, t - 8, 0.8f, 1177, AZURE, FROST); if (first && t > 1.5f) {  cracks(m, len + 4.0f, g, 0, 3, 3.4f, ease((t - 1.5f) / 2), 1 - smooth((t - 8) / 6), lie, t, 1175, AZURE, FROST); live(m, len + 4.0f, g, 0, 3, 3.4f, stay(t - 2, 99, dur), t, 1175, AZURE, FROST);  dust(m, len + 4, g, 0, 2, (t - 1.5f) / 10, 6, 1176, 0.7f); }
        float a = t - 1.3f; if (a < 0) return; float off = 1 - smooth((a - 2) / 3.5f), d = first ? 0.62f : 1; if (first) len += 2.6f;        // before his own eyes the blow stands on the foe, not in his face
        if (how == 0) { claws(m, len, 0, 0, 1.15f * d, 1, a, 1162); claws(m, len + 0.15f, 0.1f, 0, 1.0f * d, -1, a - 1.2f, 1163); }
        else if (how == 1) { plane(1, 0); shock(m, len + 0.2f, 0.1f, 0, 2.4f * d, a / 6, 0.40f * d, 1164, AZURE, FROST); shock(m, len + 1.2f, 0.1f, 0, 1.5f * d, (a - 0.8f) / 6, 0.26f * d, 1165, AZURE, FROST); for (int k = 0; k < 6 && !first; k++) { float w = TAU * (k + rnd(k, 1166)) / 6, r = 0.4f + 0.4f * rnd(k, 1167); pull(m, len + 0.4f, sin(w) * r, cos(w) * r, len + 3 + 2 * rnd(k, 1168), sin(w) * r * 1.7f, cos(w) * r * 1.7f, 0.05f, 0, k, k % 2 == 0 ? FROST : AZURE, off); } }
        else { plane(2, 0.45f); sickle(m, len - 1.0f, -0.3f, 0, 1.7f * d, -1.1f, -1.1f + 3.0f * ease(a / 1.6f), 0.40f * d * off, 1169, AZURE, FROST, off); }
    }

    /** Lightning Surge through his own eyes, after the jump: the lightning he came with shoots past him on both sides, claws the air before him and runs on over the ground. */
    private static void arrived(MagicMesh m, float t, float dur, float len, float eye) {
        float g = -0.97f, X = eye + 4.6f, on = 1 - smooth((t - 6) / 5); int b = beat(t, 1700), how = (int) (len * 5) % 3; poor = t > 5;
        for (int s = -1; s <= 1 && on > 0; s += 2) {
            bolt(m, eye + 1.4f, 0.3f * s, 1.5f * s, X, -0.1f, 0.35f * s, b + s, 0.10f, 0.35f, AZURE, FROST, on, 9, 2);
            bolt(m, eye + 1.8f, g, 2.1f * s, X + 5 * ease(t / 3), g + 0.05f, 2.6f * s, beat(t, 1705 + s), 0.09f, 0.35f, AZURE, FROST, on, 9, 1);
        }
        claws(m, X, 0.1f, 0, how == 2 ? 1.5f : 1.25f, 1, t - 0.6f, 1162); if (how != 1) claws(m, X + 0.2f, 0.2f, 0, 1.1f, -1, t - 2.2f, 1163);
        cracks(m, X - 0.6f, g, 0, 5, 3.6f, ease(t / 3), 1 - smooth((t - 5) / 6), 1 - smooth((t - dur + 5) / 5), t, 1710, AZURE, FROST); live(m, X - 0.6f, g, 0, 5, 3.6f, stay(t - 1, 99, dur), t, 1710, AZURE, FROST);
        dust(m, X - 1, g, 0, 3.4f, t / 12, m.some(12, 6), 1711, 0.9f); sparks(m, X, 0, 0, 3.6f, t / 10, m.some(18, 8), 1712, AZURE, FROST, g);
        again(m, X + 1.2f, g, -1.4f, t - 9, 0.9f, 1713, AZURE, FROST);
    }

    /** A hit on a body, small: star, two arcs into the ground, a scar. */
    private static void splash(MagicMesh m, float t, float dur, float p, float star, int hue, int pale, int dark) {
        float g = -0.95f, k0 = 0.45f + 0.55f * p, q = t / dur; blast(m, 0, 0, 0, star * k0 * ease(t / 1.2f), 1170 + (int) (t / 2) + (int) (p * 10), hue, pale, 1 - smooth((t - 1.3f) / 2.2f));
        for (int k = 0; k < (star < 1 ? 1 : 3) && t < 9; k++) { int b = beat(t, 1172 + k); float w = TAU * (k + 0.8f * rnd(b, 1)) / 3, R = (1.2f + 1.3f * rnd(b, 2)) * k0; bolt(m, 0, 0.2f, 0, cos(w) * R, g, sin(w) * R, b, 0.085f * k0, 0.45f, hue, pale, 1 - smooth((t - 4) / 4), 7, 1); }
         if (star < 1) again(m, 0.5f, g, 0.4f, t - 10, 0.6f, 1185, hue, pale); else again(m, 0.7f, g, -0.6f, t - 10, 0.8f, 1186, hue, pale);
        cracks(m, 0, g, 0, star < 1 ? 2 : 5, 2.4f * k0, ease(t / 3), 1 - smooth((t - 3) / 7), 1 - smooth((q - 0.65f) / 0.35f), t, 1176, hue, pale); if (star > 1 || t > 2.5f) live(m, 0, g, 0, star < 1 ? 2 : 5, 2.4f * k0, stay(t - 1, 9, dur - 1), t, 1176, hue, pale); dust(m, 0, g, 0, 2.1f * k0, t / 11, star < 1 ? 4 : m.some(9, 5), 1177, 0.8f * k0); sparks(m, 0, 0, 0, 2.6f * k0, t / 9, star < 1 ? 5 : m.some(12, 6), 1178, hue, pale, g); if (t > 3) smoke(m, 0, g, 0.65f * k0, t - 3, dur - 3, 1179, dark);
    }

    /** Raging Lightning: it runs into him over the ground, and breaks out of him on all sides at once. */
    private static void rage(MagicMesh m, float t, float dur, float p) {
        float g = -0.97f, a = t - 3, near = first ? 1.9f : 0.25f;
        if (a < 1) for (int k = 0; k < 6; k++) { float w = TAU * (k + 0.6f * rnd(k, 1180)) / 6, q = clamp((t + 0.5f - 0.2f * k) / 3), r1 = mix(4.4f, near, q * q), r0 = r1 + 2.6f * (1 - q) + 0.8f; bolt(m, cos(w) * r0, g, sin(w) * r0, cos(w) * r1, g + 0.7f * q * q, sin(w) * r1, beat(t, 1181 + k), 0.11f, 0.35f, AZURE, FROST, smooth(t * 3) * (1 - clamp(a)), 6, 1); }
        if (a < 0) return; float on = 1 - smooth((a - 3) / 6);
        for (int k = 0; k < 7 && on > 0; k++) {                                  // seven arms, no two alike; two of them go to the sky
            int b = beat(a + k * 0.3f, 1190 + k); float w = TAU * (k + 0.55f * rnd(b, 1)) / 7, R = (2.4f + 2.6f * rnd(b, 2)) * p * 0.85f * ease((a + 0.6f) / 1.5f), up = k % 3 == 1 ? 1.8f + 2 * rnd(b, 3) : g; if (first && Math.abs(sin(w)) < 0.35f && cos(w) > 0) w += 0.8f; bolt(m, cos(w) * near, 0.1f + (up > 0 && first ? 0.6f : 0), sin(w) * near, cos(w) * (R + near), up, sin(w) * (R + near), b, (k % 3 == 0 ? 0.17f : 0.10f) * (first ? 0.38f : 1), 0.40f, AZURE, FROST, smooth(on * 4), 9, k % 3 == 0 ? 2 : 1);
        }
        if (!first) { blast(m, -0.7f, 0.3f, 0, 2.3f * p * 0.8f * ease(a / 1.3f), 1200 + (int) (a / 2), AZURE, FROST, 1 - smooth((a - 1.5f) / 2.5f)); }
        through(m, t, a < 0 ? 0 : 1 - smooth((a - 6) / 5), g, 1208, AZURE, FROST);  again(m, 2.6f, g, 2.3f, a - 9, 0.9f, 1209, AZURE, FROST); again(m, 2.0f, g, -2.6f, a - 11.5f, 0.75f, 1213, AZURE, FROST);
        cracks(m, first ? 2.4f : 0, g, 0, 7, 4.2f, ease(a / 3), 1 - smooth((a - 4) / 8), 1 - smooth((t - dur + 5) / 5), t, 1201, AZURE, FROST); live(m, first ? 2.4f : 0, g, 0, 7, 4.2f, stay(a - 1, 9, dur - 3), t, 1201, AZURE, FROST); plane(0, 0); shock(m, 0, g + 0.05f, 0, 5.2f, a / 8, 0.5f, 1202, AZURE, FROST);
        dust(m, 0, g, 0, 4.2f, a / 13, m.some(16, 8), 1203, 1.1f); sparks(m, 0, 0.2f, 0, 4.4f, a / 10, m.some(18, 8), 1204, AZURE, FROST, g); for (int i = 0, n = m.some(9, 5); i < n; i++) { float w = TAU * (i + rnd(i, 1205)) / n; if (first && cos(w) > 0 && Math.abs(sin(w)) < 0.45f) continue; clod(m, i, cos(w) * 1.8f, sin(w) * 1.8f, cos(w) * 0.12f, 0.25f + 0.3f * rnd(i, 1206), sin(w) * 0.12f, a, g, 0.020f + 0.02f * rnd(i, 1207)); }
    }

    /** One bolt out of a scrap of black cloud, down to the end of +x; its foot runs out over the ground there. */
    private static void strike(MagicMesh m, float t, float dur, float len, float p) {
        float on = 1 - smooth((t - 4) / 5), k0 = 0.6f + 0.5f * p; int b = beat(t, 1210); float X = len + 0.92f, up = 1 - smooth((t - dur + 6) / 6);
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float w = TAU * i / n; m.sprite(SMOKE, false, 0.3f * rnd(i, 1211), sin(w) * (0.4f + 0.7f * rnd(i, 1212)), cos(w) * (0.4f + 0.9f * rnd(i, 1213)), 0.75f * smooth((t + 1) / 2) * (0.7f + 0.5f * rnd(i, 1214)), i + t * 0.06f, alpha(blend(INK, NAVY, 0.5f * rnd(i, 1215)), 0.9f * up)); }
        bolt(m, 0.2f, 0, 0, X, 0, 0, b, 0.20f * k0 * on, 0.16f, AZURE, FROST, smooth(on * 5), 10, 3); blast(m, len, 0, 0, 1.7f * k0 * ease(t / 1.2f), 1216 + (int) (t / 2), AZURE, FROST, 1 - smooth((t - 1.3f) / 2));
        for (int k = 0; k < 5; k++) { float w = TAU * (k + 0.6f * rnd(k, 1217)) / 5, l = (1.2f + 0.8f * rnd(k, 1218)) * k0 * ease(t / 2.5f); path(X, 0, 0, X, sin(w) * l, cos(w) * l, 5, 1219 + k, 0.08f, 0.4f, 1, 0.05f); for (int i = 0; i < bn; i++) bx[i] = X; stroke(m, 1.4f, 0.02f, false, INK, INK, up); stroke(m, 0.5f, 0, false, FROST, AZURE, up * (1 - smooth((t - 3) / 6))); }
    }

    /** Raijin's Thunder Drums: five great drums come down round the place and are beaten one after the other, every tenth tick, when the bolt falls. */
    private static void drumfield(MagicMesh m, float t, float dur, float r) {
        float end = clamp((t - dur + 8) / 8), all = 1 - smooth(end * 1.6f); int turn = (int) (t / 10); float since = t - turn * 10;
        for (int k = 0; k < 5; k++) {
            float w = TAU * k / 5 + 0.62f, a = t - 0.5f - 0.9f * k, in = clamp(a / 3), c = cos(w), s = sin(w), R = r * 0.98f; if (a <= 0) continue;
            float h = turn > 0 && end <= 0 && (turn - 1) % 5 == k ? 1 - clamp(since / 6) : 0, y = 1.75f + 7 * (1 - in * in) + 0.08f * sin(t * 0.25f + k) - 0.25f * h + 1.2f * end * end, size = 0.125f * (r / 5) * (1 + 0.16f * h) * (1 - smooth(end * 1.7f - 0.12f * k)); if (size < 0.003f) continue;
            PaintFigure.bend(DRUM, 0, 1.5708f - w + 3.1416f, 0); BLUE_DRUM.part(m, DRUM, c * R, y, s * R, size); m.halo(c * R, y, s * R, 0.6f, 1.5f + 1.2f * h, alpha(AZURE, (0.35f + 0.4f * h) * all));
            if (in < 1) bolt(m, c * R, 12, s * R, c * R, y, s * R, beat(t, 1230 + k), 0.09f, 0.2f, AZURE, FROST, 1, 9, 1); else { cracks(m, c * R, 0.03f, s * R, 4, 1.7f, ease((a - 3) / 2), Math.max(h, 1 - smooth((a - 3) / 6)), all, t, 1240 + k * 9, AZURE, FROST); dust(m, c * R, 0, s * R, 1.6f, (a - 3) / 10, m.some(6, 3), 1241 + k, 0.8f); if (rnd(beat(t, k), 6) > 0.5f) bolt(m, c * R, y - 0.7f, s * R, c * R * (1 + 0.1f * rnd(beat(t, k), 7)), 0.04f, s * R * 1.05f, beat(t, 1250 + k), 0.035f, 0.45f, AZURE, FROST, all, 5, 0); }
            if (h > 0.05f) { blast(m, c * R * 0.9f, y, s * R * 0.9f, 1.5f * ease(since / 1.2f), 1260 + k, AZURE, FROST, 1 - smooth((since - 1) / 2)); bolt(m, c * R * 0.9f, y, s * R * 0.9f, c * R * 0.25f, 6.0f, s * R * 0.25f, beat(t, 1261), 0.12f, 0.3f, AZURE, FROST, h, 8, 1); }
        }
        float tie = clamp((t - 6) / 3) * all; if (tie <= 0) return;
        for (int k = 0; k < 5; k++) { float w = TAU * k / 5 + 0.62f, v = w + TAU / 5; bolt(m, cos(w) * r, 1.75f, sin(w) * r, cos(v) * r, 1.75f, sin(v) * r, beat(t + 0.4f * k, 1270 + k), 0.055f, 0.32f, AZURE, FROST, tie, 8, k % 2); }
        if (turn > 0 && since < 8) { plane(0, 0); shock(m, 0, 0.06f, 0, r * 1.05f, since / 8, 0.42f, 1280 + turn, AZURE, FROST); }
        for (int i = 0, n = m.some(18, 8); i < n; i++) { float w = TAU * i / n + t * 0.03f, R = r * (0.15f + 0.55f * rnd(i, 1281)); m.sprite(SMOKE, false, cos(w) * R, 6.3f + 0.5f * rnd(i, 1282), sin(w) * R, 1.5f * (0.7f + 0.6f * rnd(i, 1283)), i + t * 0.03f, alpha(blend(CLOUD, NAVY, 0.55f * rnd(i, 1284) + 0.4f * (since < 2 ? 1 - since / 2 : 0)), 0.88f * tie)); }
    }

    /** Lightning Stomp: the foot is up at tick one and down at tick two; the ground breaks into slabs, and light stands up out of the breaks. */
    private static void stomp(MagicMesh m, float t, float dur, float r) {
        float a = t - 1.8f, s = r / 4; if (a < 0) { at(FOOT_R); for (int k = 0; k < 4; k++) { float w = TAU * k / 4 + 0.5f; bolt(m, cos(w) * 2.4f, 0.03f, sin(w) * 2.4f, ox + (first ? 2 : 0), Math.max(0.1f, oy), oz, beat(t, 1290 + k), 0.05f, 0.4f, AZURE, FROST, smooth(t * 2), 6, 0); } return; }
        float lie = 1 - smooth((t - dur + 7) / 7), X = first ? 2.6f : 0.1f;  again(m, first ? 4.5f : 2.0f, 0.03f, first ? 2.0f : 1.5f, a - 12, 1, 1340, AZURE, FROST); cracks(m, X, 0.03f, 0, 9, 4.4f * s, ease(a / 2.5f), 1 - smooth((a - 6) / 9), lie, t, 1300, AZURE, FROST); live(m, X, 0.03f, 0, 9, 4.4f * s, stay(a - 1, 12, dur - 4), t, 1300, AZURE, FROST);  if (!first) blast(m, 0.1f, 0.25f, 0.1f, 2.0f * ease(a / 1.2f), 1310, AZURE, FROST, 1 - smooth((a - 1.2f) / 2)); plane(0, 0); shock(m, 0, 0.07f, 0, 4.8f * s, a / 8, 0.55f, 1311, AZURE, FROST);
        for (int k = 0; k < 5 && a < 12; k++) { int b = beat(a + 0.5f * k, 1312 + k); float w = TAU * (k + 0.6f * rnd(b, 1)) / 5, R = (1.7f + 1.6f * rnd(b, 2)) * s, h = (1.2f + 2.0f * rnd(b, 3)) * (1 - smooth((a - 3) / 9)); if (first && cos(w) > 0 && Math.abs(sin(w)) < 0.4f) R += 2.5f; bolt(m, cos(w) * R, 0.03f, sin(w) * R, cos(w) * R * 1.12f, h, sin(w) * R * 1.12f, b, 0.09f, 0.32f, AZURE, FROST, 1, 7, 1); }
        for (int i = 0; i < 9; i++) {                                           // slabs of turf, tipped up away from the foot; they sink back
            float w = TAU * (i + 0.5f * rnd(i, 1320)) / 9, R = (1.3f + 1.1f * rnd(i, 1321)) * s + (first ? 1.4f : 0), up = ease((a - 0.3f * rnd(i, 1322)) / 2) * (1 - smooth((a - 13) / 8)); if (up <= 0 || first && cos(w) > 0 && Math.abs(sin(w)) < 0.5f) continue; PaintFigure.bend(i % 3, -0.7f * up * sin(w), i * 0.9f, 0.7f * up * cos(w)); rock(m, i % 3, cos(w) * R, -0.35f + 0.42f * up, sin(w) * R, 0.055f + 0.03f * rnd(i, 1323));
        }
        dust(m, X, 0, 0, 4.4f * s, a / 13, m.some(18, 8), 1330, 1.1f); sparks(m, X, 0.3f, 0, 4, a / 10, m.some(20, 9), 1331, AZURE, FROST, 0.02f); for (int i = 0, n = m.some(12, 6); i < n; i++) { float w = TAU * (i + rnd(i, 1332)) / n; clod(m, i, X + cos(w), sin(w), cos(w) * 0.14f, 0.22f + 0.34f * rnd(i, 1333), sin(w) * 0.16f, a, 0.02f, 0.016f + 0.018f * rnd(i, 1334)); }
    }

    // ================================================================== the other pages of the sage
    /** Its course: hand, first ring, second ring, target, jagged all the way; heavier the further off it is, so that it does not shrink to a thread. */
    private static void lane(MagicMesh m, float len, float head, float x1, float x2, float k0, float half, float t, int b) {
        bn = 0; for (int i = 0; i <= 12; i++) { float f = i / 12f, x = mix(first ? 1.8f : 0.25f, len, f), j = i == 0 || i == 12 ? 0 : 0.20f + 0.03f * x; if (x > head) break; float y = x < x1 ? mix(0, k0, x / x1) : x < x2 ? mix(k0, -k0 * 0.8f, (x - x1) / (x2 - x1)) : mix(-k0 * 0.8f, 0, (x - x2) / (len - x2)), z = x < x1 ? mix(0, -k0 * 0.9f, x / x1) : x < x2 ? mix(-k0 * 0.9f, k0 * 1.1f, (x - x1) / (x2 - x1)) : mix(k0 * 1.1f, 0, (x - x2) / (len - x2)); bx[bn] = x; by[bn] = y + j * (i % 2 == 0 ? 1 : -1) * (0.3f + 0.7f * rnd(i, b)); bz[bn] = z + 1.2f * j * (rnd(i, b + 1) - 0.5f); bw[bn++] = half * (0.75f + 0.5f * rnd(i, b + 2)) * (first ? 0.25f + 0.13f * x : 0.7f + 0.09f * x); }
        if (bn < 2) { bn = 2; bx[1] = bx[0] + 0.3f; by[1] = by[0]; bz[1] = bz[0]; bw[1] = half; }
    }
    /** Tenjiolia: one long forked stroke out of the palm, over there within a tick. Where it is to turn, a ring of writing stands in the air, and it turns there. */
    private static void tenjiolia(MagicMesh m, float t, float dur, float len, float p) {
        float head = 0.4f + (len + 0.3f) * clamp((t + 0.35f) / 1.1f), live = 1 - smooth((t - 6) / 5), k0 = Math.min(0.8f, len * 0.055f), x1 = len * 0.34f, x2 = len * 0.68f, half = 0.12f * p * (0.35f + 0.65f * live) * (0.9f + 0.1f * sin(t * 2.7f)) * (first ? 0.7f : 1); int b = beat(t, 1340);
        if (live > 0) for (int o = 0; o < 4; o++) {                              // one stroke from the hand over both rings to the target; then the arms that split from it
            lane(m, len, head, x1, x2, k0, half, t, b); if (o > 0) { int c = 1 + o * 3; if (c >= bn) break; float X = bx[c], Y = by[c], Z = bz[c], l = 2.2f + 0.10f * len * (0.5f + rnd(o, b + 5)), s = o % 2 == 0 ? 1 : -1; path(X, Y, Z, X + l * 0.9f, Math.max(-1.3f, Y + (o % 3 - 1) * l * 0.55f + 0.2f), Z + s * l * 0.6f, 5, b + 30 + o, half * (0.45f + 0.04f * X), 0.35f, 1, 0.05f); }
            layers(m, o == 0 ? half * 1.6f : half * 0.8f, GOLD, STRAW, smooth(live * 4));
        }
        for (int k = 0; k < 2; k++) { float x = k == 0 ? x1 : x2, y = k == 0 ? k0 : -k0 * 0.8f, z = k == 0 ? -k0 * 0.7f : k0 * 0.9f, a = t - 0.4f - 0.5f * k, go = clamp((t - 7 - 1.2f * k) / 3.5f); if (a <= 0) continue; float r = (k == 0 ? 0.62f : 0.95f) * mix(1.7f, 1, ease(a / 2)) * (1 - 0.85f * go * go); band(m, x, y, z, r, r * 0.55f, t * (0.30f + 0.3f * go) * (k == 0 ? 1 : -1), 1, Math.max(go, 1 - smooth((t - 2) / 6)), 0.9f * (1 - smooth((go - 0.8f) * 5)), false, GOLD); if (go > 0.75f) blast(m, x, y, z, 0.8f * smooth((t - 9.4f - 1.2f * k) / 1.2f), 1355 + k, GOLD, STRAW, 1 - smooth((t - 10.8f - 1.2f * k) / 1.6f)); }
        at(HAND_R); if (!first) blast(m, 0.15f, 0, 0, 0.75f * ease(t + 0.4f), 1360 + (int) (t / 2), GOLD, STRAW, 1 - smooth((t - 2) / 3)); if (!first) m.light(0.2f, 0, 0, 0.8f, GOLD, live);
        for (int i = 0, n = m.some(18, 8); i < n; i++) { float f = (i + rnd(i, 1361)) / n, x = mix(1.5f, len, f), q = (t - 6 - 3 * rnd(i, 1362)) / 8; if (q <= 0 || q >= 1) continue; float w = TAU * rnd(i, 1363); m.streak(SOFT, false, x, sin(w) * 0.5f * q - 0.7f * q * q, cos(w) * 0.5f * q, 0.12f, 0.10f * (rnd(i, 1364) - 0.6f), 0, 0.025f * (1 - q), alpha(GOLD, 0.2f), alpha(STRAW, 1 - q)); }
        for (int k = 0; k < 6 && t < 6; k++) { float w = TAU * (k + rnd(k, 1370)) / 6, r = 0.7f + 0.5f * rnd(k, 1371), x = len * (0.1f + 0.6f * rnd(k, 1372)); pull(m, x + 2.5f, sin(w) * r, cos(w) * r, x, sin(w) * r, cos(w) * r, 0.03f, 0, k, INK, 1 - smooth((t - 1) / 4)); }
    }

    /** Pulsaranta, one of three: a black ball of current that a ring of writing holds together. The server's ball flies 1.3 blocks a tick. */
    private static void pulsar(MagicMesh m, float t, float dur, float len) {
        float x = 1.3f * t, X = Math.max(first ? 1.9f : 0.7f, x), gone = clamp((x - len + 0.5f) / 1.5f); if (gone >= 1) return; float in = ease((t + 0.5f) / 2), beat = 1 + 0.12f * sin(t * 1.9f), r = 0.34f * in * beat * (first ? mix(0.5f, 1, clamp((x - 1.5f) / 4)) : 1), y = first ? -0.25f * (1 - clamp(x / 5)) : 0;
        ball(m, X, y, 0, r, t, gone * 0.4f, 1380, GOLD, STRAW, 1 - gone); band(m, X, y, 0, r * 2.1f, r * 1.1f, t * 0.45f, clamp((t + 0.7f) / 2), 0.4f, 1 - gone, false, GOLD);
        if (x > 3) { bolt(m, X - 0.3f, y, 0, Math.max(1.6f, X - 3.2f), y + 0.25f, 0.2f, beat(t, 1381), 0.045f * (first ? 0.6f : 1), 0.35f, GOLD, STRAW, 1 - gone, 7, 1); for (int k = 0; k < 3; k++) { float w = TAU * k / 3 + t; pull(m, X - 0.8f, sin(w) * 0.5f, cos(w) * 0.5f, X - 2.6f, sin(w) * 0.7f, cos(w) * 0.7f, 0.03f, 0, k, INK, 0.9f); } }
        if (first || t > 5) return; blast(m, 0.35f, 0, 0, 0.8f * ease(t), 1382, GOLD, STRAW, 1 - smooth((t - 1) / 2));
    }
    /** It hits: the ring of writing closes round the head, and the current runs down the body into the ground. */
    private static void crown(MagicMesh m, float t, float dur, float p) {
        float g = -0.95f, close = ease(t / 3), off = 1 - smooth((t - dur + 7) / 5), jolt = 1 - smooth((t - 8) / 6); blast(m, 0, 0.55f, 0, 1.25f * ease(t), 1390, GOLD, STRAW, 1 - smooth((t - 1) / 1.8f));
        band(m, 0, 0.72f, 0, mix(1.7f, 0.66f, close) * (1 + 0.8f * ease((t - dur + 7) / 6)), 0.55f, t * 0.5f, 1, jolt, off, true, GOLD);
        for (int k = 0; k < 3 && jolt > 0; k++) { int b = beat(t + k * 0.7f, 1391 + k); float w = TAU * (k + rnd(b, 1)) / 3; bolt(m, cos(w) * 0.42f, 0.6f, sin(w) * 0.42f, cos(w + 1.6f) * 0.5f, g, sin(w + 1.6f) * 0.5f, b, 0.055f, 0.40f, GOLD, STRAW, smooth(jolt * 3), 6, 0); if (t < 8) bolt(m, cos(w) * 0.5f, 0.8f, sin(w) * 0.5f, cos(w) * 1.7f, 1.0f + 0.9f * rnd(b, 2), sin(w) * 1.7f, b + 5, 0.035f, 0.5f, GOLD, STRAW, jolt, 5, 0); }
        for (int j = 0; j < 2; j++) { float a = t - 7 * j, u = 1 - smooth((a - 2) / 3.5f); if (a < 0 || u <= 0) continue; plane(0, 0); shock(m, 0, g + 0.05f, 0, 4.2f, a / 7, 0.42f, 1395 + j, GOLD, STRAW);     // each pulse throws it outward
            for (int k = 0; k < 4; k++) { int b = beat(a, 1405 + j * 7 + k); float w = TAU * (k + 0.5f * rnd(b, 1) + 0.5f * j) / 4, R = (2.3f + 1.4f * rnd(b, 2)) * ease((a + 0.7f) / 1.8f); bolt(m, cos(w) * 0.3f, k % 2 == 0 ? 0.5f : -0.2f, sin(w) * 0.3f, cos(w) * R, k % 3 == 0 ? 1.2f : g, sin(w) * R, b, 0.095f, 0.34f, GOLD, STRAW, smooth(u * 3), 6, k == 0 ? 1 : 0); } }
         cracks(m, 0, g, 0, 4, 2.2f, ease((t - 1.5f) / 3), jolt, 1 - smooth((t - dur + 6) / 6), t, 1400, GOLD, STRAW); live(m, 0, g, 0, 2, 2.2f, 0.8f * stay(t - 2, 7, dur - 2), t, 1400, GOLD, STRAW);  sparks(m, 0, 0.6f, 0, 2, t / 10, m.some(12, 6), 1401, GOLD, STRAW, g); if (t > 6) smoke(m, 0, g + 0.9f, 0.45f, t - 6, dur - 6, 1402, AMBER);
    }

    /** The same cracks full of molten light that cools: white, gold, amber, dark red, out from the tips inward. */
    private static void cool(MagicMesh m, float x, float y, float z, int n, float reach, float q, float t, int seed) {
        if (q <= 0 || q >= 1) return; int in = q < 0.25f ? blend(WHITE, STRAW, q * 4) : q < 0.6f ? blend(STRAW, GOLD, (q - 0.25f) / 0.35f) : blend(GOLD, AMBER, (q - 0.6f) / 0.4f), out = q < 0.5f ? blend(GOLD, 0xFFFF7A10, q * 2) : blend(0xFFFF7A10, 0xFFB03008, (q - 0.5f) * 2); float on = 1 - smooth((q - 0.85f) / 0.15f);
        for (int k = 0; k < n; k++) { float w = TAU * (k + 0.6f * rnd(k, seed)) / n, l = reach * (0.55f + 0.6f * rnd(k, seed + 1)) * ease(q * 12); path(x, y, z, x + cos(w) * l, y, z + sin(w) * l, 6, seed + 2 + k, (real ? 0.016f : 0.030f) * Math.min(reach, 5), 0.42f, 1, 0.03f); for (int i = 0; i < bn; i++) by[i] = y + 0.012f; float cut = 1.75f - 1.2f * q; for (int i = 0; i < bn; i++) bw[i] *= clamp((cut - i / 6f) * 4); stroke(m, 2.1f, 0.05f, false, out, blend(out, RUST, 0.6f), on * 0.85f); stroke(m, 1.0f, 0.01f, false, in, out, on * (0.85f + 0.15f * sin(t * 0.9f + k * 2))); }
        m.halo(x, y + 0.2f, z, 0.1f, reach * 0.8f, alpha(out, 0.35f * on * (1 - q)));
    }

    /** Judgment Bolt: he lets the arm fall. One ring of writing under a black cloud, and out of it the bolts walk down the lane, each heavier than the last. */
    private static void judgment(MagicMesh m, float t, float dur, float len, float p) {
        float g = -1.46f, sky = 5.0f, off = smooth((t - dur + 16) / 12), up = ease((t + 0.6f) / 2) * (1 - off), mid = len * 0.55f;
        for (int i = 0, n = m.some(34, 14); i < n; i++) { float f = (i + 0.5f) / n, w = i * 2.4f; m.sprite(SMOKE, false, mix(0.5f, len + 2, f), sky + 1.1f + 0.7f * rnd(i, 1410) + 1.5f * off, sin(w) * (0.6f + 2.4f * rnd(i, 1411)), (1.2f + 1.1f * rnd(i, 1412)) * (0.4f + 0.6f * up), i + t * 0.03f, alpha(blend(INK, RUST, 0.7f * rnd(i, 1413) * (t < 7 ? 1 : 0.4f)), 0.92f * smooth(up * 2))); }
        band(m, mid + 1, sky - 0.2f, 0, 3.0f * (1 + 0.5f * off), 1.1f, t * 0.12f, clamp((t + 0.5f) / 1.5f), 1 - smooth((t - 6) / 8), 1 - off, true, GOLD);
        for (int k = 0; k < 5; k++) {
            float f = k / 4f, a = t - 0.5f - 0.95f * k, x = mix(Math.min(4, len * 0.3f), len, f), z = k == 4 ? 0 : (k % 2 == 0 ? 0.55f : -0.65f), big = 0.6f + 0.55f * f; if (a <= 0) continue; float on = 1 - smooth((a - 3) / 5); int b = beat(a, 1420 + k * 7);
            bolt(m, mix(mid, x, 0.55f), sky, z * 1.5f, x, g, z, b, 0.30f * big * p * 0.8f * on, 0.15f, GOLD, STRAW, smooth(on * 5), 9, k == 4 ? 3 : 1); blast(m, x, g + 0.5f, z, 2.1f * big * ease(a / 1.3f), 1430 + k + (int) (a / 2), GOLD, STRAW, 1 - smooth((a - 1.2f) / 2));
            cool(m, x, g + 0.02f, z, 5, 2.5f * big, a / (dur - 5 - 0.95f * k), t, 1440 + k * 11); if (k == 4) again(m, x - 0.8f, g, 0.9f, a - 14, 1, 1465, GOLD, STRAW);
            cracks(m, x, g + 0.02f, z, 5, 2.5f * big, ease(a / 2.5f), 1 - smooth((a - 4) / 10), 1 - smooth((t - dur + 17) / 12), t, 1440 + k * 11, GOLD, STRAW); dust(m, x, g, z, 2.4f * big, a / 13, m.some(8, 4), 1450 + k, big); sparks(m, x, g + 0.4f, z, 2.8f, a / 9, m.some(8, 4), 1460 + k, GOLD, STRAW, g);
        }
        if (t > 6) smoke(m, len, g, 1.4f, t - 6, dur - 6, 1470, AMBER);
    }

    // ================================================================== Salim: the god that comes up
    private static final int VIOLET = 0xFFB04CFF, ORCHID = 0xFFF0D8FF, PLUM = 0xFF2A0A44;
    private static final PaintFigure GOD = new PaintFigure("lightning_god", KIT), LANCE = new PaintFigure("lightning_lance", KIT);
    /** God of Lightning Rising Salim, the place: the ground is pushed open, a giant of storm comes up out of it to the waist and swings both fists to the sky at the tick the server throws everyone up; he stands, roars, and falls apart into bolts. */
    private static void salim(MagicMesh m, float t, float dur, float r) {
        float s = r / 4.5f, up = ease(t / 4.4f), end = clamp((t - dur + 11) / 9), swing = clamp((t - 1.6f) / 2.6f), jolt = t > 4 ? (float) Math.pow(clamp(1 - (t - 4) / 7), 2) : 0, size = 0.105f * s * (0.55f + 0.45f * up), y = mix(-3.6f * s, 1.0f * s, up) + 0.10f * sin(t * 0.35f) - 1.6f * end * end;
        cracks(m, 0, 0.03f, 0, 8, r, ease(t / 2.2f), 1 - smooth(end * 1.4f), 1 - smooth((t - dur + 5) / 5), t, 1500, VIOLET, ORCHID); live(m, 0, 0.03f, 0, 8, r, stay(t - 1, 5, dur - 2), t, 1500, VIOLET, ORCHID);
        for (int i = 0, n = m.some(26, 12); i < n; i++) { float w = TAU * (i + rnd(i, 1510)) / n, q = frac(t * 0.045f + rnd(i, 1511)), R = s * (1.0f + 1.5f * rnd(i, 1512)) * (1 + 0.5f * q); m.sprite(SMOKE, false, cos(w) * R, 0.2f + 1.7f * q, sin(w) * R, s * (0.9f + 1.1f * q), i + q, alpha(blend(blend(PLUM, INK, rnd(i, 1513)), VIOLET, 0.25f * jolt), 0.9f * smooth(q * 6) * (1 - q) * smooth(t) * (1 - end))); }
        if (end < 0.75f) {                                                     // the giant: first the head and shoulders, fists low, then both arms go up
            float a = mix(0.35f, -2.75f, ease(swing)) + 0.10f * sin(t * 0.5f), rear = -0.28f * smooth(swing) + 0.22f * (1 - smooth(t / 3)); PaintFigure.rest(); PaintFigure.bend(0, rear * 0.5f, 0.05f * sin(t * 0.2f), 0); PaintFigure.bend(1, rear * 1.3f, 0.10f * sin(t * 0.4f), 0);
            for (int k = 0; k < 2; k++) { float d = k == 0 ? 1 : -1; PaintFigure.bend(2 + 2 * k, a, 0, d * mix(0.1f, -0.38f, ease(swing))); PaintFigure.bend(3 + 2 * k, mix(-1.0f, -0.35f, ease(swing)), 0, 0); }
            m.halo(0, y + 2.6f * s, 0, 1.5f * s, 4.6f * s, alpha(PLUM, 0.75f * up * (1 - end))); GOD.draw(m, 0, y, 0, size * (1 - 0.25f * end), -1.5708f, 0, -99, 99, 0.1f, blend(WHITE, VIOLET, 0.35f * end));
        }
        for (int k = 0; k < 4 && t > 1; k++) {                                  // from fist to fist, from the shoulders to the ground
            int b = beat(t + 0.5f * k, 1520 + k); float d = k % 2 == 0 ? 1 : -1, H = y + (k < 2 ? 5.4f : 3.0f) * s; if (rnd(b, 1) < 0.25f) continue;
            if (k < 2) bolt(m, 0, H, d * 2.6f * s, 0.8f * (rnd(b, 2) - 0.5f), H + 1.8f * rnd(b, 3), -d * 0.4f, b, 0.10f * s, 0.3f, VIOLET, ORCHID, 1 - end, 7, 1); else bolt(m, 0, H, d * 2.2f * s, r * 0.8f * (rnd(b, 2) - 0.5f), 0.03f, d * r * (0.6f + 0.4f * rnd(b, 3)), b, 0.09f * s, 0.3f, VIOLET, ORCHID, 1 - end, 8, 1);
        }
        if (end > 0.02f) for (int k = 0; k < 7; k++) { int b = beat(t, 1530 + k); float w = TAU * (k + 0.6f * rnd(b, 1)) / 7, R = r * 0.75f * ease(end * 1.5f), h = (4.2f - 0.5f * (k % 3)) * s * (1 - end); bolt(m, 0, h, 0, cos(w) * R, 0.03f, sin(w) * R, b, 0.12f * s * (1 - 0.7f * end), 0.35f, VIOLET, ORCHID, smooth(end * 5) * smooth((1 - end) * 4), 8, 1); }
        dust(m, 0, 0, 0, r * 1.1f, t / 12, m.some(14, 7), 1540, 1.2f); for (int i = 0, n = m.some(12, 6); i < n; i++) { float w = TAU * (i + rnd(i, 1541)) / n; clod(m, i, cos(w) * 1.6f * s, sin(w) * 1.6f * s, cos(w) * 0.10f, 0.45f + 0.35f * rnd(i, 1542), sin(w) * 0.10f, t - 2.4f, 0.02f, 0.022f + 0.022f * rnd(i, 1543)); }
    }
    /** The sky answers: one column of three bolts twisted into each other, down to where he comes up. */
    private static void pillar(MagicMesh m, float t, float dur, float len, float p) {
        float down = clamp((t + 0.6f) / 1.6f), on = 1 - smooth((t - dur + 6) / 6), k0 = 0.5f * p; int b = beat(t, 1550);
        for (int i = 0, n = m.some(22, 10); i < n; i++) { float w = i * 2.4f; m.sprite(SMOKE, false, 6 + 1.2f * rnd(i, 1551), sin(w) * (0.6f + 3.4f * rnd(i, 1552)), cos(w) * (0.6f + 3.4f * rnd(i, 1552)), 1.9f * (0.6f + 0.7f * rnd(i, 1553)) * smooth((t + 1) / 3), i + t * 0.05f, alpha(blend(INK, PLUM, rnd(i, 1554)), 0.92f * on)); }
        for (int k = 0; k < 3; k++) { float w = TAU * k / 3 + 0.8f; bolt(m, 6, cos(w) * 0.8f, sin(w) * 0.8f, mix(6, len, down), cos(w) * 0.3f, sin(w) * 0.3f, b + k, (k == 0 ? 0.42f : 0.17f) * k0 * (0.25f + 0.75f * on), k == 0 ? 0.10f : 0.22f, VIOLET, ORCHID, smooth(on * 4), 12, k == 0 ? 2 : 1); }
    }
    /** Everything goes up: bolts and rock leave the ground like a crown, the ring runs out as far as it hurts. */
    private static void thrown(MagicMesh m, float t, float dur, float p) {
        float g = -1.0f, s = p / 2, on = 1 - smooth((t - 4) / 6);
        for (int k = 0; k < 9 && on > 0; k++) { int b = beat(t + 0.3f * k, 1560 + k); float w = TAU * (k + 0.5f * rnd(b, 1)) / 9, R = 3.0f * s, h = (3.0f + 3.2f * rnd(b, 2)) * s * ease((t + 0.6f) / 2.5f); if (first && cos(w) > 0 && Math.abs(sin(w)) < 0.35f) continue; bolt(m, cos(w) * R * 0.8f, g, sin(w) * R * 0.8f, cos(w) * R * 1.45f, g + h, sin(w) * R * 1.45f, b, 0.12f * s, 0.30f, VIOLET, ORCHID, smooth(on * 4), 8, 1); }
        plane(0, 0); shock(m, 0, g + 0.05f, 0, 4.7f * s, t / 9, 0.6f, 1570, VIOLET, ORCHID); shock(m, 0, g + 2.2f * s, 0, 3.4f * s, (t - 1) / 8, 0.35f, 1571, VIOLET, ORCHID); dust(m, 0, g, 0, 4.4f * s, t / 14, m.some(14, 7), 1572, 1.3f);
        sparks(m, 0, 0.5f, 0, 5 * s, t / 14, m.some(22, 10), 1573, VIOLET, ORCHID, g); smoke(m, 0, g, 1.5f * s, t, dur, 1574, PLUM);
    }

    // ================================================================== the pages anyone can learn: thin real lightning in the same blue-white as Luck's
    private static final int DEEP = 0xFF0C2F5E;
    /** Thunder Arrow: a thin bow of lightning with a string of light is drawn, the needle leaves it, with a clear head and three short barbs; it is over there in two ticks and leaves one straight line behind; at its end it bursts. */
    private static void arrow(MagicMesh m, float t, float dur, float len, float p) {
        float k0 = p / 1.2f, bx0 = first ? 2.3f : 0.9f, oy = first ? -0.42f : 0.12f, oz = first ? 0.05f : -0.05f, size = first ? 0.72f : 1.35f, pulled = t < AWAY ? ease((t + 0.5f) / 1.7f) : (float) Math.cos((t - AWAY) * 3) * 0.18f * (float) Math.exp(AWAY - t), bow = 1 - smooth((t - 6) / 4), up = cos(first ? 1.12f : 0.75f), over = sin(first ? 1.12f : 0.75f);
        float f1 = clamp((t - AWAY) / FLIGHT), string = bx0 - 0.55f * size - 0.60f * size * pulled, tip = t < AWAY ? string + 1.85f * size : mix(string + 1.85f * size, len, f1), y = mix(oy, 0, clamp(tip / len)), z = mix(oz, 0, clamp(tip / len)); int b = beat(t, 1600);
        if (bow > 0.02f) {                                                     // bow: thickest at the grip, ends bent forward; the string is one hard kink where the arrow sits
            for (int s = -1; s < 2; s += 2) { bn = 9; for (int i = 0; i < 9; i++) { float f = i / 8f, a = f * 1.15f; float h = s * size * 1.15f * sin(a) + (i % 2 == 0 ? 0 : 0.05f * size * (rnd(i, b + s) - 0.5f)); bx[i] = bx0 - size * (0.95f * f * f - 0.50f * f * f * f * f) - 0.12f * size * pulled * f; float low = 0.50f * size * f * f; by[i] = oy + up * h - over * low; bz[i] = oz + over * h + up * low; bw[i] = 0.050f * size * (1.1f - 0.85f * f) * (0.8f + 0.4f * rnd(i, b)); } light(m, AZURE, FROST, bow, -1);
                bn = 3; for (int i = 0; i < 3; i++) { float f = i / 2f; bx[i] = mix(string, bx0 - 0.55f * size, f); float low = size * (0.22f * pulled * (1 - f) + 0.50f * f); by[i] = oy + up * s * size * 1.05f * f - over * low; bz[i] = oz + over * s * size * 1.05f * f + up * low; bw[i] = 0.012f * size; } light(m, AZURE, WHITE, bow, -1); }
        }
        float gone = clamp((t - AWAY - FLIGHT - 2.4f) / 2), on = 1 - gone;
        if (on > 0.02f) {                                                      // needle: a long thin shaft, a head like a leaf, three barbs behind it
            float fly = f1 > 0 ? 1 : 0, n0 = Math.max(first ? 1.2f : -0.4f, tip - mix(1.75f * size, 5.5f * k0, clamp(f1 * 3))), w = k0 * (first ? 0.45f + 0.55f * clamp((tip - 3) / 9) : 0.6f + 0.4f * f1); float yb = mix(oy, 0, clamp(n0 / len)), zb = mix(oz, 0, clamp(n0 / len));
            bn = 6; for (int i = 0; i < 6; i++) { float f = i / 5f; bx[i] = mix(n0, tip, f); by[i] = mix(yb, y, f); bz[i] = mix(zb, z, f); bw[i] = 0.085f * w * (0.35f + 0.65f * f); } light(m, AZURE, FROST, on, -1);
            for (int k = 0; k < 3; k++) { float v = TAU * k / 3 + 1.57f, c = cos(v) * w, s = sin(v) * w; for (int i = 0; i < 4; i++) { float x = tip + 0.55f * w - 1.5f * w * (i / 3f), h = i == 0 ? 0 : i == 1 ? 0.20f : i == 2 ? 0.30f : 0.04f; m.node(x, y, z, 0.5f, 0.5f, alpha(WHITE, on)); m.node(x, y + s * h, z + c * h, 0.5f, 0.5f, alpha(FROST, on)); } m.net(SOFT, false, 2);
                m.streak(SOFT, false, tip - 1.05f * w, y + 0.05f * s, z + 0.05f * c, -0.85f * w, 0.62f * s, 0.62f * c, 0.055f * w, alpha(WHITE, on), alpha(AZURE, 0.6f * on)); }
            m.halo(tip, y, z, 0.1f, (0.9f + 0.9f * fly) * w, alpha(GLOW, 0.8f * on));
        }
        float road = 1 - smooth((t - AWAY - FLIGHT - 1) / 6);                   // the line it leaves: straight, from bow to foe, thin sparks jump off it
        if (f1 > 0 && road > 0.02f) { float from = first ? 2.4f : bx0; bn = 8; for (int i = 0; i < 8; i++) { float f = i / 7f; bx[i] = mix(from, tip, f); by[i] = mix(oy, y, f); bz[i] = mix(oz, z, f); bw[i] = (first ? 0.018f + 0.045f * f : 0.055f) * k0 * road; } light(m, AZURE, FROST, road, -1);
            for (int k = 0; k < 3; k++) { int c = beat(t + 0.4f * k, 1605 + k); float X = mix(from + 1, tip - 1, rnd(c, 1)), q = mix(oy, 0, X / len); if (X > from) bolt(m, X, q, 0, X + 1.4f, q + 0.9f * (rnd(c, 2) - 0.5f), 0.9f * (rnd(c, 3) - 0.5f), c, 0.025f * road, 0.4f, AZURE, FROST, road, 5, 0); } }
        if (!first && t > AWAY && t < AWAY + 3) blast(m, bx0 + 0.2f, oy, oz, 0.8f, 1615 + (int) t, AZURE, FROST, 1 - (t - AWAY) / 3);
        float a = t - AWAY - FLIGHT; if (a < 0) return; float late = a - 2.6f; plane(1, 0); shock(m, len, 0, 0, 3.2f * k0, a / 6, 0.32f, 1610, AZURE, FROST); lit(m, len, -1.44f, 0, 5.5f, AZURE, 1 - smooth(a / 5) + 0.6f * (late > 0 ? 1 - smooth(late / 5) : 0)); lit(m, len, -1.43f, 0, 2.2f, FROST, 1 - smooth(a / 4));
        m.halo(len, 0, 0, 0.6f, 3.2f * k0, alpha(GLOW, 0.8f * (1 - smooth(a / 4)))); blast(m, len, 0, 0, 2.3f * k0 * ease((a + 0.4f) / 1.2f), 1616 + (int) a, AZURE, FROST, 1 - smooth((a - 1.2f) / 2.5f)); sparks(m, len, 0, 0, 3, a / 10, m.some(16, 8), 1617, AZURE, FROST, -1.4f);
        if (late > 0) blast(m, len, 0, 0, 2.4f * k0 * ease((late + 0.4f) / 1.2f), 1626 + (int) late, AZURE, FROST, 1 - smooth((late - 1) / 2.5f));
        for (int k = 0, n = late > 0 ? 5 : 2; k < n; k++) { int c = beat(t + 0.4f * k, 1620 + k); float w = TAU * (k + rnd(c, 1)) / n; bolt(m, len, 0, 0, len + 0.6f + cos(w) * 1.7f, k % 2 == 0 ? -1.42f : 1.3f * sin(w), sin(w) * 1.9f, c, 0.065f, 0.4f, AZURE, FROST, 1 - smooth((late - 3) / 5), 7, 0); }
        live(m, len, -1.42f, 0, 4, 2.0f, late > 0 ? stay(late, 9, dur - 6) : 0, t, 1627, AZURE, FROST); dust(m, len, -1.42f, 0, 1.8f, late / 12, m.some(8, 4), 1625, 0.8f);
    }

    /** Thunder Lance, the flight: a lance as long as three men, thrown overhead; two bolts are wound round its road. The server's lance flies 2.4 blocks a tick. */
    private static void lance(MagicMesh m, float t, float dur, float len, float p) {
        float x = Math.min(len, 2.4f * t + (first ? 2.6f : 1)), done = clamp((2.4f * t + 1 - len) / 2), on = 1 - done, y = first ? 0.10f * (1 - clamp(x / 8)) : 0.25f * (1 - clamp(x / 4)); if (on > 0) { PaintFigure.rest(); LANCE.draw(m, x - 1.0f, y, 0, 0.095f * p / 0.8f * (first ? 0.22f + 0.78f * clamp((x - 3) / 9) : 1), 1.5708f, 0, -99, 99, 0.1f, WHITE); }
        if (on > 0) { bn = 7; for (int i = 0; i < 7; i++) { bx[i] = Math.max(first ? 2 : 0, x - 3.4f + 0.95f * i); by[i] = y; bz[i] = 0; bw[i] = 0.16f * sin(3.1416f * (0.08f + 0.86f * i / 6)); } for (int i = 0; i < 7; i++) m.point(bx[i], by[i], bz[i], 5 * bw[i], alpha(GLOW, 0.6f * on)); m.ribbon(SOFT, true, 0, 0.5f); }
        float back = Math.max(first ? 2.2f : 0.4f, x - 11), fade = 1 - smooth((t - dur + 4) / 4); if (x - back > 1.5f) for (int k = 0; k < 2; k++) { bn = 0; int b = beat(t, 1640 + k); for (int i = 0; i <= 16; i++) { float f = i / 16f, X = mix(back, x - 1, f), w = X * 0.95f + 3.1416f * k - t * 0.5f, R = (0.55f + 0.5f * (1 - f)) * (0.8f + 0.5f * rnd(i, b)); bx[bn] = X; by[bn] = y + sin(w) * R; bz[bn] = cos(w) * R; bw[bn++] = 0.075f * (0.5f + 0.9f * rnd(i, b + 1)) * (0.2f + 0.8f * f); } layers(m, 0.075f, AZURE, FROST, fade); }
        if (!first) { plane(1, 0); shock(m, 0.5f, 0.2f, 0, 2.2f, t / 6, 0.34f, 1645, AZURE, FROST); } dust(m, 0, -1.46f, 0, 1.8f, t / 10, m.some(8, 4), 1646, 0.7f);
        for (int k = 0; k < 6; k++) { float w = TAU * (k + rnd(k, 1647)) / 6, r = 0.9f + 0.4f * rnd(k, 1648), X = x - 2 - 3 * rnd(k, 1649); if (X > 2) pull(m, X, sin(w) * r, cos(w) * r, X - 3, sin(w) * r * 1.2f, cos(w) * r * 1.2f, 0.022f, 0, k, FROST, 0.7f * fade); }
    }
    /** It sticks: the lance stands slanting in the struck place, bolts climb it, then it goes off from the head up. */
    private static void stuck(MagicMesh m, float t, float dur, float p) {
        float g = -1.1f, k0 = p / 0.9f, go = clamp((t - 8) / 3), on = 1 - smooth((t - dur + 5) / 5); if (go < 1) { PaintFigure.rest(); LANCE.draw(m, -1.2f * k0, 0.75f * k0 + 0.07f * sin(t * 5) * clamp(1 - t / 5), 0, 0.082f * k0 * (1 - go), 1.5708f, 0.55f, -99, 99, 0.1f, blend(WHITE, AZURE, go)); }
        hit(m, t, g, 1.1f, 1698); hit(m, t - 9, g, 1.4f, 1699); blast(m, 0, 0, 0, 1.9f * k0 * ease(t / 1.2f), 1650 + (int) (t / 2), AZURE, FROST, 1 - smooth((t - 1) / 2)); live(m, 0.3f, g, 0, 6, 2.4f * k0, stay(t - 1, 8, dur), t, 1651, AZURE, FROST);
        for (int k = 0; k < 3 && t < 10; k++) { int b = beat(t + 0.6f * k, 1655 + k); float f = frac(t * 0.17f + 0.33f * k), h = 1.9f * k0; bolt(m, -f * h * 1.45f, g * (1 - f) + f * h * 0.8f, 0.3f * (k - 1), -(f + 0.35f) * h * 1.45f, (f + 0.35f) * h * 0.8f, -0.3f * (k - 1), b, 0.05f, 0.5f, AZURE, FROST, 1 - go, 5, 1); }
        float a = t - 9; if (a > 0) { blast(m, -0.4f, 0.5f, 0, 2.3f * k0 * ease(a / 1.2f), 1660 + (int) (a / 2), AZURE, FROST, 1 - smooth((a - 1.2f) / 2)); for (int k = 0; k < 5; k++) { int b = beat(a, 1665 + k); float w = 0.35f + 2.4f * (k + 0.5f * rnd(b, 1)) / 5; bolt(m, 0, g, 0, -1.3f + 1.4f * (rnd(b, 2) - 0.5f), g + sin(w) * 3.4f * k0, cos(w) * 3.0f * k0, b, 0.11f, 0.32f, AZURE, FROST, on, 8, 1); } }
        plane(0, 0); shock(m, 0, g + 0.04f, 0, 2.8f * k0, t / 7, 0.3f, 1670, AZURE, FROST); shock(m, 0, g + 0.04f, 0, 3.4f * k0, a / 7, 0.38f, 1671, AZURE, FROST); dust(m, 0, g, 0, 2.4f, t / 13, m.some(10, 5), 1672, 0.9f); sparks(m, 0, 0.2f, 0, 3, a / 8, m.some(14, 7), 1673, AZURE, FROST, g);
    }

    /** Chain Lightning, one jump: it is simply there, from the hand to the foe or from foe to foe; the trunk finds a new way almost every tick, a second thinner one runs beside it, then it breaks up into glowing pieces. */
    private static void chain(MagicMesh m, float t, float dur, float len, float p) {
        float k0 = p / 0.7f, x0 = first ? 1.5f : 0.15f, y0 = first ? -0.42f : 0, z0 = first ? 0.42f : 0, on = 1 - smooth((t - 4) / 3.5f), hard = 1 - smooth((t - 0.8f) / 3); int b = beat(t, 1701);
        if (t < 7.5f) {
            bolt(m, x0, y0, z0, len, 0, 0, b, (0.075f + 0.09f * hard) * k0 * (first ? 0.5f : 1), first ? 0.11f : 0.20f, AZURE, FROST, on * (0.65f + 0.35f * rnd(b, 1)), 11, t < 3 ? 1 : 0);
            if (t < 3.6f) bolt(m, x0, y0, z0, len, 0.25f, 0.15f, b + 7, 0.040f * k0 * (first ? 0.6f : 1), first ? 0.17f : 0.34f, AZURE, FROST, on * (rnd(b, 2) > 0.3f ? 0.9f : 0.3f), 9, 0);
        }
        if (t > 3) for (int k = 0; k < 2; k++) { float f = (k + 0.7f * rnd(k, 1705)) / 2, a = (t - 3 - 1.5f * rnd(k, 1706)) / 5, X = mix(x0 + 1.5f, len - 0.3f, f); if (a > 0 && a < 1) bolt(m, X, 0.5f * (rnd(k, 1707) - 0.5f) - 0.5f * a, 0.8f * (rnd(k, 1708) - 0.5f), X + 1.0f * (1 - a), 0.5f * (rnd(k, 1709) - 0.5f) - 0.5f * a, 0.8f * (rnd(k, 1710) - 0.5f), beat(t, 1711 + k), 0.035f * (1 - a), 0.5f, AZURE, FROST, 1 - a, 5, 0); }      // what is left hangs in the air, crackles and goes out
        if (!first && t < 4) blast(m, 0.15f, 0, 0, 0.75f * k0 * ease((t + 0.4f) / 1.2f), 1721 + (int) t, AZURE, FROST, 1 - smooth((t - 1) / 2));
        lit(m, len * 0.5f, -1.44f, 0, 3.2f, AZURE, 0.55f * hard); sparks(m, len, 0, 0, 1.8f, t / 9, m.some(10, 5), 1722, AZURE, FROST, -1.4f);
    }
    /** Short arcs that cling to a body: over chest and back, round the arms, down the legs. {@code g} is the ground, {@code r} how close. */
    private static void cling(MagicMesh m, float t, float g, float r, int n, float half, float on, int seed) {
        for (int k = 0; k < n; k++) {
            int b = beat(t + 0.45f * k, seed + k); if (rnd(b, 8) < 0.22f) continue; float w = TAU * rnd(b, 1), turn = (rnd(b, 2) > 0.5f ? 1 : -1) * (0.9f + 1.1f * rnd(b, 3)), h0 = 0.15f + 1.65f * (k + rnd(b, 4)) / n, h1 = Math.max(0.05f, Math.min(2.0f, h0 + 1.1f * (rnd(b, 5) - 0.5f))); bn = 9;
            for (int i = 0; i < 9; i++) { float f = i / 8f, a = w + turn * f, h = mix(h0, h1, f) + 0.16f * (rnd(i, b + 6) - 0.5f), R = r * (h < 0.75f ? 0.62f : h > 1.5f ? 0.66f : 1) * (0.92f + 0.30f * sin(3.1416f * f) + 0.22f * (rnd(i, b + 7) - 0.5f)); bx[i] = cos(a) * R * 0.72f; by[i] = g + h; bz[i] = sin(a) * R; bw[i] = half * (0.4f + 1.1f * rnd(i, b + 9)) * (i == 0 || i == 8 ? 0.2f : 1); }
            light(m, AZURE, FROST, on, first || n > 6 ? 2 : 1);
        }
    }
    /** The one it takes: a hard flash, then the current runs over the whole body until it is spent into the ground. */
    private static void tied(MagicMesh m, float t, float dur, float p) {
        float g = -0.95f, on = 1 - smooth((t - 7) / 5); cling(m, t, g - 0.05f, 0.58f, t < 4 ? 4 : 3, 0.065f, on, 1730);
        for (int k = 0; k < 3 && t < 12; k++) { int b = beat(t, 1733 + k); float w = TAU * (k + rnd(b, 1)) / 3, far = 1.9f + 0.9f * rnd(b, 2); bolt(m, 0, 0.2f + 0.5f * k, 0, cos(w) * far, k == 2 ? 1.6f : g, sin(w) * far, b, 0.065f, 0.35f, AZURE, FROST, on, 7, 0); }
        blast(m, 0, 0.15f, 0, 1.7f * ease((t + 0.4f) / 1.2f), 1735 + (int) t, AZURE, FROST, 1 - smooth((t - 2) / 3)); lit(m, 0, g + 0.02f, 0, 2.6f, AZURE, 0.8f * (1 - smooth(t / 4))); live(m, 0, g, 0, 2, 1.4f, stay(t - 1, 8, dur), t, 1736, AZURE, FROST); sparks(m, 0, 0.1f, 0, 2.0f, t / 9, m.some(8, 5), 1737, AZURE, FROST, g);
    }

    /** Spark Shot: a crackling star flicked off the fingers. It tumbles, three tails whip round behind it, small sparks go off beside its road. 1.6 blocks a tick. */
    private static void spark(MagicMesh m, float t, float dur, float len, float p) {
        float x = 1.6f * t + 0.5f, X = Math.max(first ? 2.2f : 0.7f, Math.min(len, x)), gone = clamp((x - len) / 2), near = first ? clamp(0.3f + X / 9) : 1, r = 0.62f * p / 0.9f * near, y = first ? -0.22f * (1 - clamp(X / 6)) : 0; int b = beat(t, 1750);
        if (gone < 1) { m.halo(X, y, 0, 0.2f, 1.7f * r, alpha(AZURE, 0.5f * (1 - gone))); blast(m, X, y, 0, r * (0.85f + 0.3f * rnd(b, 1)), 1751 + b % 5, AZURE, FROST, 1 - gone); for (int k = 0; k < 3; k++) { bn = 8; float l = Math.min(4.2f, X - (first ? 1.6f : 0.2f)); for (int i = 0; i < 8; i++) { float f = i / 7f, w = TAU * k / 3 + t * 1.1f - f * 4.2f, R = r * (0.25f + 1.5f * f) * (0.8f + 0.4f * rnd(i, b + k)); bx[i] = X - l * f; by[i] = y + sin(w) * R; bz[i] = cos(w) * R; bw[i] = 0.075f * near * (1 - 0.85f * f); } layers(m, 0.06f, AZURE, FROST, 1 - gone); } }
        for (int k = 0; k < 9; k++) { float at = 2.5f + 2.9f * k, a = (x - at) / 1.6f; if (at > len || a < 0 || a > 6) continue; float w = k * 2.4f, R = 0.75f + 0.4f * rnd(k, 1755); blast(m, at, sin(w) * R, cos(w) * R, 0.42f * ease((a + 0.4f) / 1.2f), 1756 + k, AZURE, FROST, 1 - smooth((a - 1.4f) / 2)); sparks(m, at, sin(w) * R, cos(w) * R, 0.9f, a / 6, 4, 1757 + k, AZURE, FROST, -1.4f); }
        if (!first) blast(m, 0.2f, 0, 0, 0.7f * ease(t), 1770, AZURE, FROST, 1 - smooth((t - 0.8f) / 1.6f));
    }
    /** It goes off: eight hooks curl out like the legs of a spider, a second round of small stars follows. */
    private static void pop(MagicMesh m, float t, float dur, float p) {
        float g = -0.9f, o = ease(t / 3), on = 1 - smooth((t - 5) / 5); hit(m, t, g, 1.2f, 1799); blast(m, 0, 0, 0, 1.6f * ease(t / 1.2f), 1775 + (int) (t / 2), AZURE, FROST, 1 - smooth((t - 1.4f) / 2));
        for (int k = 0; k < 8 && on > 0; k++) { m.facing(0, 0, 0, SEE); bn = 7; int b = beat(t, 1780 + k); float w = TAU * (k + 0.4f * rnd(k, 1781)) / 8, R = (1.5f + 0.6f * rnd(k, 1782)) * o; for (int i = 0; i < 7; i++) { float f = i / 6f, a = w + 1.5f * f * f, q = R * sin(1.9f * f) / 0.95f; float c = cos(a) * q, v = sin(a) * q + 0.12f * (rnd(i, b) - 0.5f); bx[i] = SEE[3] * c + SEE[6] * v; bz[i] = SEE[5] * c + SEE[8] * v; by[i] = Math.max(g + 0.03f, SEE[4] * c + SEE[7] * v); bw[i] = 0.085f * (1 - 0.85f * f) * (0.7f + 0.6f * rnd(i, b + 1)); } layers(m, 0.085f, AZURE, FROST, on); }
        for (int k = 0; k < 6; k++) { float a = t - 3 - 0.8f * k, w = k * 2.4f; if (a > 0) blast(m, cos(w) * 1.7f, 0.2f + 1.2f * rnd(k, 1790), sin(w) * 1.7f, 0.5f * ease(a), 1791 + k, AZURE, FROST, 1 - smooth((a - 1.2f) / 2)); }
        live(m, 0, g, 0, 4, 1.7f, stay(t - 1, 6, dur - 2), t, 1795, AZURE, FROST); sparks(m, 0, 0, 0, 2.6f, t / 11, m.some(16, 8), 1796, AZURE, FROST, g); if (t > 3) smoke(m, 0, g, 0.6f, t - 3, dur - 3, 1797, DEEP);
    }

    /** What is left of someone who was too quick: head, trunk, arms and legs as strokes of light, on the run; it leans on and tears upwards. */
    private static void ghost(MagicMesh m, float x, float g, float z, float a, int seed, float size) {
        if (a < 0 || a > 9 || first && x < m.eye(0) + 1.8f) return; float on = 1 - smooth((a - 4) / 5), tear = clamp((a - 3) / 6); int b = beat(a, seed); float h = g + 0.75f, lift = 1.1f * tear * tear;
        for (int k = 0; k < 5; k++) { float X0 = k < 2 ? 0 : 0.36f, Y0 = k < 2 ? 0 : 0.70f, Z0 = k % 2 == 0 ? 0.12f : -0.12f, X1 = k == 0 ? 0.62f : k == 1 ? -0.70f : k == 2 ? 0.95f : k == 3 ? -0.45f : 0, Y1 = k == 0 ? -0.72f : k == 1 ? -0.45f : k == 2 ? 0.50f : k == 3 ? 0.35f : 0, Z1 = k < 2 ? Z0 * 1.4f : k < 4 ? Z0 * 4 : 0; bolt(m, x + X0 * size, h + Y0 * size + lift, z + Z0 * size, x + X1 * size, h + Y1 * size + lift * (1 + rnd(k, b)), z + Z1 * size, b + k, (k > 3 ? 0.085f : 0.060f) * (1 - 0.6f * tear) * size, 0.18f + 0.5f * tear, AZURE, FROST, on, 4, 0); }
        bn = 4; for (int i = 0; i < 4; i++) { bx[i] = x + (0.44f + 0.06f * i) * size; by[i] = h + (0.72f + 0.17f * i) * size + lift; bz[i] = z; bw[i] = (i == 0 ? 0.05f : i == 3 ? 0.03f : 0.085f) * size; } layers(m, 0.085f * size, AZURE, FROST, on);
    }
    /** Volt Step: not one road but three hard corners, left, right, there; at every corner stands what was him a moment ago. */
    private static void step(MagicMesh m, float t, float dur, float len) {
        float g = -0.97f, run = 3 * clamp((t + 0.6f) / 2.4f), off = 1 - smooth((t - dur + 5) / 5), wide = first ? 2.2f : 1.5f; rush(m, t, 3); through(m, t, 1 - smooth((t - 3) / 3), g, 1835, AZURE, FROST); if (first && t > 2) { float X = len + 4.2f; cracks(m, X, g, 0, 6, 3, ease((t - 2) / 2), 0, off, t, 1836, AZURE, FROST); live(m, X, g, 0, 6, 3, off, t, 1836, AZURE, FROST); } else if (t > 2) live(m, len, g, 0, 5, 2.1f, off, t, 1837, AZURE, FROST); int b = beat(t, 1800);
        for (int k = 0; k < 3; k++) { float e = clamp(run - k), x0 = len * k / 3f, x1 = len * (k + 1) / 3f, z0 = k == 0 ? 0 : k == 1 ? wide : -wide, z1 = k == 0 ? wide : k == 1 ? -wide : 0; if (e <= 0) break; float X = mix(x0, x1, e), Z = mix(z0, z1, e);
            path(x0, g, z0, X, g, Z, 6, 1801 + k, 0.17f, 0.12f, 0.8f, 0.8f); for (int i = 0; i < bn; i++) by[i] = g; stroke(m, 0.55f, 0.02f, false, INK, INK, 0.8f * off); stroke(m, 0.35f, 0, true, AZURE, FROST, off * (0.4f + 0.6f * rnd(b, k))); if (!(first && k == 0)) bolt(m, x0, -0.35f, z0, X, -0.35f, Z, b + k, first ? 0.05f : 0.10f, 0.14f, AZURE, FROST, off, 6, 1); }
        if (!first) ghost(m, 0.1f, g, 0, t - 0.4f, 1810, 1.05f); ghost(m, len / 3, g, wide, t - 1.0f, 1811, 1); ghost(m, len * 2 / 3, g, -wide, t - 1.8f, 1812, 1);
        for (int k = 0; k < 3; k++) { float a = t - 0.8f * k, x = len * (k + (k == 2 ? 1 : 0)) / 3f, z = k == 1 ? wide : 0; dust(m, x, g, z, 1.5f, a / 9, m.some(7, 4), 1820 + k, 0.6f); plane(0, 0); shock(m, x, g + 0.04f, z, 1.6f, a / 6, 0.2f, 1825 + k, AZURE, FROST); }
        sparks(m, len, g + 0.4f, 0, 2, (t - 2) / 8, m.some(10, 5), 1830, AZURE, FROST, g);
    }

    /** Static Aegis: no ball, no glass. The current shoots up out of the ground, closes round the body and stays there as arcs that jump over arms, chest and back; now and then one reaches out for whoever stands too near. At the end it runs down into the ground. */
    private static void aegis(MagicMesh m, float t, float dur) {
        float in = clamp(t / 4), end = clamp((t - dur + 9) / 8), on = smooth(in * 2) * (1 - end), snap = t < 5 ? 0 : 1 - smooth((t - 5) / 5), g = 0.03f;
        if (t < 7) for (int k = 0; k < 5; k++) { int b = beat(t + 0.3f * k, 1850 + k); float w = TAU * (k + 0.5f * rnd(b, 1)) / 5, q = ease(t / 5), R = mix(2.3f, 0.55f, q); if (first && cos(w) > 0.3f) continue; bolt(m, cos(w) * (R + 0.7f), g, sin(w) * (R + 0.7f), cos(w + 0.5f) * R * 0.8f, 0.1f + 1.6f * q * rnd(b, 2), sin(w + 0.5f) * R * 0.8f, b, 0.07f, 0.35f, AZURE, FROST, 1 - smooth((t - 5) / 2), 8, 1); }      // it is called in from the ground
        if (!first) cling(m, t, -0.02f - 0.9f * end * end, 0.72f + 0.10f * snap, snap > 0.2f ? 9 : 7, 0.042f + 0.03f * snap, on, 1860);
        else { ground(m, t, 0, 1, on * smooth((t - 4) / 3)); ground(m, t, 1, -1, on * smooth((t - 4) / 3)); for (int k = 0; k < 4; k++) { int b = beat(t + 0.5f * k, 1865 + k); float s = k % 2 == 0 ? 1 : -1; if (rnd(b, 1) < 0.3f) continue; bolt(m, 1.7f, 0.45f + 0.3f * rnd(b, 2), s * 1.05f, 2.0f, 1.2f + 0.8f * rnd(b, 3), s * (1.35f + 0.25f * rnd(b, 4)), b, 0.022f, 0.45f, AZURE, FROST, on, 7, 0); } }      // own eyes: at the edges of the view, the middle stays free
        if (t > 6) for (int k = 0; k < 2; k++) { int b = beat(t + 0.6f * k, 1880 + k); if (rnd(b, 1) < 0.55f || on < 0.5f) continue; float w = TAU * rnd(b, 2), far = 1.1f + 0.7f * rnd(b, 3); if (first && cos(w) > 0.4f) continue; bolt(m, cos(w) * 0.5f, 1.0f + 0.5f * rnd(b, 4), sin(w) * 0.5f, cos(w) * far, rnd(b, 5) < 0.6f ? g : 0.9f, sin(w) * far, b, 0.045f, 0.38f, AZURE, FROST, on, 8, 1); }
        if (snap > 0 && !first) blast(m, 0, 1.0f, 0, 1.7f * ease((t - 4.7f) / 1.2f), 1875 + (int) t, AZURE, FROST, 1 - smooth((t - 6) / 2.5f));
        lit(m, 0, g, 0, 3.0f, AZURE, on * (0.22f + 0.6f * snap + 0.12f * rnd(beat(t, 1), 3))); live(m, 0, g, 0, 5, first ? 3.4f : 2.1f, 0.5f * on, t, 1870, AZURE, FROST);
        if (t > 5 && !first) { sparks(m, 0, 1, 0, 2.6f, (t - 5) / 10, m.some(14, 7), 1877, AZURE, FROST, g); dust(m, 0, 0, 0, 2.2f, (t - 5) / 9, m.some(7, 4), 1876, 0.6f); }
    }

    /** Volt Barrage, one of five: a crooked dart like the sign for lightning, thrown wide round to one side and back in; it breaks on what it meets. 1.8 blocks a tick. */
    private static void dart(MagicMesh m, float t, float dur, float len, float p) {
        float past = first ? (rnd((int) (len * 37), 1880) < 0.5f ? -1 : 1) * (1.0f + 0.5f * rnd((int) (len * 37), 1889)) : 0;      // before his own eyes they come from beside him, left or right
        float x = 1.8f * t + 0.6f, f = clamp(x / len), side = (rnd((int) (len * 37), 1880) - 0.5f) * 2.6f, high = 0.5f + 1.3f * rnd((int) (len * 37), 1881), k0 = p / 0.6f, near = first ? clamp(0.30f + x / 12) : 1, gone = clamp((x - len) / 1.5f); if (first) x = Math.max(2.4f, x);
        if (gone < 1) { bn = 5; for (int i = 0; i < 5; i++) { float X = Math.min(len, x) + 0.55f * k0 - i * 0.62f * k0, q = clamp(X / len), z = i == 0 ? 0 : i == 1 ? 0.55f : i == 2 ? -0.50f : i == 3 ? 0.38f : -0.35f; bx[i] = X; by[i] = high * sin(3.1416f * q) + z * 0.9f * k0 * near; bz[i] = side * sin(3.1416f * q) + past * (1 - q) * (1 - q) + z * 0.5f * k0 * near; bw[i] = 0.075f * k0 * near * (i == 0 ? 0.15f : i == 1 ? 0.8f : i == 2 ? 1 : i == 3 ? 0.7f : 0.1f); } layers(m, 0.055f * near, AZURE, FROST, 1 - gone);
            float x0 = Math.max(first ? 1.8f : 0.4f, x - 6); if (x - 2 > x0 + 0.5f) { bn = 6; int b = beat(t, 1882); for (int i = 0; i < 6; i++) { float X = mix(x - 1.8f, x0, i / 5f), q = clamp(X / len); bx[i] = X; by[i] = high * sin(3.1416f * q) + 0.25f * (rnd(i, b) - 0.5f); bz[i] = side * sin(3.1416f * q) + past * (1 - q) * (1 - q) + 0.25f * (rnd(i, b + 1) - 0.5f); bw[i] = 0.05f * near * (1 - i / 5.5f); } light(m, AZURE, FROST, 0.8f, 2); } }
        if (!first && t < 3) blast(m, 0.3f, 0, 0, 0.6f * ease(t + 0.5f), 1884, AZURE, FROST, 1 - smooth((t - 0.6f) / 1.6f));
        float a = t - (len - 0.6f) / 1.8f; if (a < 0) return; blast(m, len, 0, 0, 1.3f * k0 * ease((a + 0.4f) / 1.2f), 1885 + (int) a, AZURE, FROST, 1 - smooth((a - 1.4f) / 2)); plane(0, 0); shock(m, len, -1.38f, 0, 1.9f, a / 6, 0.26f, 1891, AZURE, FROST); sparks(m, len, 0, 0, 1.8f, a / 8, 4, 1892, AZURE, FROST, -1.4f); for (int k = 0; k < 2; k++) { int b = beat(a, 1887 + k); bolt(m, len, 0, 0, len + 1.4f * (rnd(b, 1) - 0.4f), -1.4f, (k * 2 - 1) * (0.6f + rnd(b, 2)), b, 0.09f, 0.4f, AZURE, FROST, 1 - smooth((t - dur + 3) / 3), 5, 0); }
    }

    /** Thunderstorm Field: an anvil of cloud with a hole in its middle turns over the place, rain of static comes down, and with every beat of the server three bolts fall and the ground answers. */
    private static void storm(MagicMesh m, float t, float dur, float r) {
        float in = smooth((t + 2) / 4), end = clamp((t - dur + 12) / 11), on = in * (1 - end), sky = 6.2f; int beat = (int) (t / 20); float a = t - 20 * beat - 0.3f, glow = (a < 0 ? 0 : 1 - smooth(a / 5)) * on;
        for (int i = 0, n = m.some(44, 18); i < n; i++) {                       // three arms of cloud wound round the eye, dark on top, lit from under when it strikes
            float f = (i + 0.5f) / n, w = f * TAU * 2.1f + TAU * (i % 3) / 3 + t * 0.022f * (1.5f - f), R = r * (0.34f + 0.86f * f) * (1 + 0.25f * end) * (0.6f + 0.4f * in); m.sprite(SMOKE, false, cos(w) * R, sky + 0.9f * rnd(i, 1900) - 0.5f * f + 1.2f * end + 1.5f * (1 - in), sin(w) * R, (1.5f + 1.3f * rnd(i, 1901)) * (0.5f + 0.5f * in), i * 1.7f + t * 0.02f, alpha(blend(blend(CLOUD, DEEP, 0.5f * rnd(i, 1902)), AZURE, 0.45f * glow * rnd(i, 1903 + beat)), 0.93f * on)); }
        for (int i = 0, n = m.some(22, 10); i < n; i++) { float q = frac(t * 0.13f + rnd(i, 1910)), w = TAU * rnd(i, 1911), R = r * (float) Math.sqrt(rnd(i, 1912)), y = sky * (1 - q); if (first && R < 1.6f) continue; m.streak(SOFT, i % 3 == 0, cos(w) * R, y, sin(w) * R, 0.03f, -0.42f, 0, 0.022f, alpha(AZURE, 0.05f), alpha(FROST, 0.75f * on)); }
        for (int k = 0; k < 3; k++) { float w = TAU * rnd(k + beat * 3, 1920) , R = r * (0.25f + 0.65f * rnd(k + beat * 3, 1921)), b0 = a - 1.3f * k; if (first && R < 2.6f) R = 2.6f; float x = cos(w) * R, z = sin(w) * R; if (b0 < 0 || on <= 0) continue; float o = 1 - smooth((b0 - 2.5f) / 4);      // the strikes of this beat
            if (o > 0) { bolt(m, x * 0.7f, sky, z * 0.7f, x, 0.03f, z, beat(b0, 1925 + k), (k == 0 ? 0.20f : 0.12f) * (0.3f + 0.7f * o), 0.17f, AZURE, FROST, smooth(o * 4) * (1 - end), 10, 1); blast(m, x, 0.4f, z, (k == 0 ? 1.9f : 1.2f) * ease(b0 / 1.2f), 1930 + k + (int) (b0 / 2), AZURE, FROST, 1 - smooth((b0 - 1.2f) / 2)); }
            cracks(m, x, 0.03f, z, 4, 1.9f, ease(b0 / 2), 0, (1 - smooth((b0 - 14) / 5)) * (1 - end), t, 1940 + k + beat, AZURE, FROST); live(m, x, 0.03f, z, 3, 1.9f, 0.85f * (1 - smooth((b0 - 10) / 7)) * (1 - end), t, 1940 + k + beat, AZURE, FROST); dust(m, x, 0, z, 1.6f, b0 / 11, m.some(6, 3), 1945 + k, 0.7f); }
        for (int k = 0; k < 2 && on > 0.75f; k++) { int b = beat(t + 0.6f * k, 1950 + k); float w = TAU * rnd(b, 1), R = r * (0.5f + 0.5f * rnd(b, 2)); bolt(m, cos(w) * R, sky, sin(w) * R, cos(w + 0.7f) * R, sky - 0.7f * rnd(b, 3), sin(w + 0.7f) * R, b, 0.05f, 0.35f, AZURE, FROST, 1, 6, 1); }      // it flickers in the cloud
        plane(0, 0); shock(m, 0, 0.05f, 0, r, a / 9, 0.40f, 1960 + beat, AZURE, FROST);
    }

    // ------------------------------------------------------------------ Thunder Sovereign's Verdict
    private static final float CROWN = 9.2f;
    /** The crown itself: a jagged hoop and nine points of standing lightning, every second one tall. {@code born} 0..1 it is written point after point. */
    private static void diadem(MagicMesh m, float y, float R, float h, float born, float turn, float t, float heat, float on) {
        if (on <= 0.02f) return; float th = 0.17f * (1 + 0.5f * heat);
        for (int o = 0; o < 2; o++) for (int part = 0; part < 3; part++) { bn = 0; int b = beat(t, 1970 + o * 3 + part); for (int i = 0; i <= 9; i++) { float f = (part * 9 + i) / 27f; if (f > born * 1.2f) break; float a = TAU * f + turn, q = R * (1 + (i == 0 || i == 9 ? 0 : 0.05f * (rnd(i, b) - 0.5f))); bx[bn] = cos(a) * q; bz[bn] = sin(a) * q; by[bn] = y + o * 0.16f * h + (i == 0 || i == 9 ? 0 : 0.30f * (rnd(i, b + 1) - 0.5f)); bw[bn++] = th * (0.7f + 0.6f * rnd(i, b + 2)) * (o == 0 ? 1.25f : 0.7f); } if (bn > 1) layers(m, th, AZURE, FROST, on); }
        for (int k = 0; k < 9; k++) { float up = clamp(born * 11 - k); if (up <= 0) continue; float a = TAU * k / 9 + turn, c = cos(a), s = sin(a), H = h * (k % 2 == 0 ? 1 : 0.55f) * ease(up), w = TAU / 9 * 0.42f; int b = beat(t + 0.3f * k, 1980 + k); bn = 9; for (int i = 0; i < 9; i++) { float f = i <= 4 ? i / 4f : (8 - i) / 4f, z = (i <= 4 ? -1 : 1) * w * (1 - f) * (i % 2 == 0 ? 1.12f : 0.62f), q = R * (1 + 0.16f * f); bx[i] = cos(a + z) * q; bz[i] = sin(a + z) * q; by[i] = y + H * f + 0.10f * (rnd(i, b) - 0.5f); bw[i] = th * (i == 4 ? 0.4f : 1.05f); } layers(m, th, AZURE, FROST, on); if (k % 2 == 0) blast(m, c * R * 1.17f, y + H + 0.25f, s * R * 1.17f, 0.55f * up * (1 + heat), 1985 + b % 4, AZURE, FROST, on); }
    }
    /** The long wind-up: the current of the whole place runs to him over the ground, clouds pile up, and a crown is written in the sky point after point. In its last ticks it goes white and starts to fall. */
    private static void verdict(MagicMesh m, float t, float dur, float r) {
        float full = clamp(t / dur), born = clamp(t / (dur * 0.72f)), fall = clamp((t - dur + 5) / 5), y = CROWN - 1.8f * fall * fall, on = smooth(t / 4);
        for (int i = 0, n = m.some(44, 18); i < n; i++) { float w = i * 2.4f + t * 0.012f, R = 2 + (r * 0.55f) * (float) Math.sqrt((i + 0.5f) / n); m.sprite(SMOKE, false, cos(w) * R, CROWN + 4.6f + 1.4f * rnd(i, 2000), sin(w) * R, (2.2f + 1.8f * rnd(i, 2001)) * smooth(born * 2.5f - 0.6f * rnd(i, 2002)), i + t * 0.01f, alpha(blend(blend(CLOUD, DEEP, 0.5f * rnd(i, 2003)), AZURE, 0.25f * full), 0.9f)); }
        m.halo(0, y + 1, 0, 3.0f, 8.5f, alpha(DEEP, 0.55f * born)); thin = true; diadem(m, y, 4.4f, 3.2f, born, t * 0.012f, t, Math.max(fall, 0.4f * (full - 0.7f) * 3), 1);
        for (int k = 0; k < 5; k++) {                                           // rivers on the ground, from as far as it will hit
            float w = TAU * (k + 0.5f * rnd(k, 2010)) / 5, q = frac(t * 0.045f + rnd(k, 2011)), r1 = r * (1 - q) * (1 - q) + (first ? 2.2f : 1.0f), r0 = Math.min(r, r1 + 3.4f * (1 - q) + 1.2f), v = w + 0.25f * sin(q * 6 + k); if (first && Math.abs(sin(w)) < 0.2f) v += 0.5f; bolt(m, cos(v + 0.12f) * r0, 0.04f, sin(v + 0.12f) * r0, cos(v) * r1, 0.05f, sin(v) * r1, beat(t, 2012 + k), 0.10f + 0.05f * full, 0.30f, AZURE, FROST, on * smooth(q * 6), 7, 1); }
        float q = frac(t / 20); plane(0, 0); sickle(m, 0, 0.05f, 0, r * (1 - q) + 0.8f, 6.1f * rnd((int) (t / 20), 2020), 6.1f * rnd((int) (t / 20), 2020) + 2.6f, 0.45f * (1 - q), 2021, AZURE, FROST, smooth(q * 4) * (1 - q)); live(m, first ? 2.6f : 0, 0.03f, 0, 5, 3.6f, 0.35f + 0.6f * full, t, 2022, AZURE, FROST);
        for (int k = 0; k < 2 && t > 12; k++) { int b = beat(t + k, 2030 + k); if (rnd(b, 1) < 0.4f) continue; float w = TAU * rnd(b, 2); if (first && cos(w) > 0.6f) w += 1.5f; bolt(m, cos(w) * 4.4f, y, sin(w) * 4.4f, cos(w) * (first ? 2.4f : 0.6f), 0.05f, sin(w) * (first ? 2.4f : 0.6f), b, 0.07f, 0.2f, AZURE, FROST, 1, 9, 1); }      // it reaches down for him
        { int k = (int) (t / 13); float w = (k % 2 == 0 ? 0.55f : -0.5f) + 0.3f * (rnd(k, 2040) - 0.5f), R = 7 + 4 * rnd(k, 2041); if (t > 8) again(m, cos(w) * R, 0.03f, sin(w) * R, t - 13 * k - 1, 0.8f + 0.4f * full, 2042 + k, AZURE, FROST); }      // and warns: a bolt strikes before him, left, right, left
    }
    /** The verdict: the crown comes down round him, each of its points a column that stands in the ground, and the ring of the blow runs out over the whole place. */
    private static void sentence(MagicMesh m, float t, float dur, float p) {
        thin = true; float g = 0.03f, s = p / 18, R = 18 * s, on = 1 - smooth((t - 9) / 9), hit = clamp((t + 0.4f) / 1.4f), late = stay(t - 1, 99, dur - 8);
        if (t < 3) diadem(m, mix(7.4f, 0.4f, hit * hit), 4.4f + 1.4f * hit, 3.2f * (1 - 0.4f * hit), 1, 1.44f, t, 1, 1 - smooth((t - 1.4f) / 1.6f));
        for (int k = 0; k < 7 && on > 0; k++) { float w = TAU * k / 7 + 1.44f, r = 5.8f + 1.8f * ease((t - 3) / 12), x = cos(w) * r, z = sin(w) * r; int b = beat(t + 0.4f * k, 2050 + k); bolt(m, x * 0.9f, 15, z * 0.9f, x, g, z, b, (k % 2 == 0 ? 0.40f : 0.24f) * (0.15f + 0.85f * on), 0.09f, AZURE, FROST, smooth(on * 4), 9, 1); if (t < 5 && k % 2 == 0) blast(m, x, 0.7f, z, 2.3f * ease(t / 1.3f), 2060 + k + (int) (t / 2), AZURE, FROST, 1 - smooth((t - 1.4f) / 2.5f)); }
        for (int k = 0; k < 3; k++) { plane(0, 0); shock(m, 0, 0.08f + 0.02f * k, 0, R * (1 - 0.18f * k), (t - 3 * k) / 13, 1.1f - 0.25f * k, 2070 + k, AZURE, FROST); }
        cracks(m, first ? 3 : 0, g, 0, 7, R * 0.62f, ease(t / 6), late, 1 - smooth((t - dur + 9) / 9), t, 2080, AZURE, FROST); if (t > 3) live(m, first ? 3 : 0, g, 0, 5, R * 0.62f, 0.9f * late, t, 2080, AZURE, FROST);
        for (int k = 0; k < 2 && t < dur - 12; k++) { int b = beat(t + 0.5f * k, 2090 + k); float w = TAU * rnd(b, 1), r = R * (0.35f + 0.5f * rnd(b, 2)); if (rnd(b, 3) < 0.3f) continue; bolt(m, cos(w) * r, g, sin(w) * r, cos(w + 0.12f) * r, 1.6f + 2.4f * rnd(b, 4), sin(w + 0.12f) * r, b, 0.12f, 0.3f, AZURE, FROST, smooth(late * 3), 7, 1); }
        dust(m, 0, 0, 0, R * 0.6f, t / 20, m.some(14, 7), 2100, 2.6f); sparks(m, 0, 1, 0, R * 0.45f, t / 18, m.some(14, 7), 2101, AZURE, FROST, g); for (int i = 0, n = m.some(14, 7); i < n; i++) { float w = TAU * (i + rnd(i, 2102)) / n; clod(m, i, cos(w) * 5.5f, sin(w) * 5.5f, cos(w) * 0.18f, 0.35f + 0.4f * rnd(i, 2103), sin(w) * 0.18f, t, 0.02f, 0.035f + 0.03f * rnd(i, 2104)); }
        for (int i = 0, n = m.some(18, 8); i < n; i++) { float w = i * 2.4f, q = clamp((t - 2 - 6 * rnd(i, 2110)) / (dur - 12)), r = 4.5f + 5 * rnd(i, 2111); if (q > 0 && q < 1) m.sprite(SMOKE, false, cos(w) * r, 0.5f + 3.5f * q, sin(w) * r, 1.2f + 2.6f * q, i + q, alpha(blend(blend(AZURE, INK, smooth(q * 6)), DUST, 0.6f * q), 0.85f * smooth(q * 9) * (1 - q))); }
    }
    /** Its two echoes: a ring of five lesser bolts further out. */
    private static void echo(MagicMesh m, float t, float dur, float p) {
        thin = true; float s = p / 18, on = 1 - smooth((t - 4) / 6); for (int k = 0; k < 5; k++) { float a = t - 0.35f * k, w = TAU * (k + 0.6f * rnd(k, 2120)) / 5, r = 18 * s * (0.45f + 0.38f * rnd(k, 2121)), x = cos(w) * r, z = sin(w) * r; if (a < 0) continue; bolt(m, x * 0.92f, 13, z * 0.92f, x, 0.03f, z, beat(a, 2122 + k), 0.22f * (0.2f + 0.8f * on), 0.13f, AZURE, FROST, smooth(on * 4), 9, 1); if (k % 2 == 0) blast(m, x, 0.5f, z, 1.8f * ease(a / 1.2f), 2130 + k, AZURE, FROST, 1 - smooth((a - 1.2f) / 2)); if (k % 2 == 1) live(m, x, 0.03f, z, 2, 2.2f, 0.9f * (1 - smooth((a - dur + 16) / 10)), t, 2140 + k * 5, AZURE, FROST); dust(m, x, 0, z, 2, a / 13, m.some(3, 2), 2150 + k, 1); }
        plane(0, 0); shock(m, 0, 0.06f, 0, 18 * s, t / 11, 0.6f, 2160, AZURE, FROST);
    }
    private static void rock(MagicMesh m, int joint, float x, float y, float z, float size) { size *= debris(m, x, y, z); if (size > 0.0005f) CLOD.part(m, joint, x, y, z, size); }
}
