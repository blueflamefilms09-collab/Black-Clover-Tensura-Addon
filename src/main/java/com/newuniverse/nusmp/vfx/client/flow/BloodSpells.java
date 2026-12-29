package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Blood Magic: a thick, dark, glossy liquid with weight that moves like something alive, and what it is when it sets: black-red glass with sharp breaks. Bright red only where light falls through a thin sheet. Never out of a body, never a wound. */
final class BloodSpells extends MagicArt {
    private static final String[] PAGES = {"red_beast", "scaffold_of_fresh_blood", "lifeblood_scythe", "curse_breaking_blood_cocoon", "blood_bullet", "crimson_rain", "blood_pact", "blood_whip",
        "herd_of_red_beasts", "puppet_bloodflow", "blood_spikes", "jets_of_blood", "thorn_sigil", "hemorrhage", "blood_surge", "blood_frenzy", "sanguine_eruption", "ultimate_blood"};
    private static final int BEAST = 0, SCAFFOLD = 1, SCYTHE = 2, COCOON = 3, BULLET = 4, RAIN = 5, PACT = 6, WHIP = 7, HERD = 8, PUPPET = 9, SPIKES = 10, JETS = 11, SIGIL = 12, PRESS = 13, SURGE = 14, FRENZY = 15, ERUPTION = 16, ULTIMATE = 17;
    static final int WHITE = 0xFFFFFFFF, INK = 0xFF12030A, SHADE = 0xFFB4A8AC, DUST = 0xFF8E7F70, MUD = 0xFF5A4238;
    static final float TAU = 6.2832f, PI = 3.1416f;
    static final int KIT = picture("magic_kit_blood");
    static float G = -1.5f;
    /** How high the eyes are over the zero of the frame when the frame does not start at them. */
    private static float EY;
    private static final PaintFigure BODY = new PaintFigure("blood_body", KIT), UPPER = new PaintFigure("blood_upper", KIT), FORE = new PaintFigure("blood_fore", KIT), HAND = new PaintFigure("blood_hand", KIT), REAPER = new PaintFigure("blood_reaper", KIT), SPIRE = new PaintFigure("blood_spire", KIT);
    @Override String[] pages() { return PAGES; }
    /** Where in the frame of a cast (from the eyes along the look) the right hand is. */
    private static final float HX = 0.70f, HY = -0.34f, HZ = 0.36f;
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) { ROUND = spell != SCAFFOLD; G = -1.5f; switch (spell) { case BEAST -> crescent(m, t, dur, len, p); case SCAFFOLD -> shoots(m, t, dur, 0.9f); case SCYTHE -> scythe(m, t, dur, len); case BULLET -> bullet(m, t, dur, len, p); case RAIN -> rises(m, t, dur); case WHIP -> whip(m, t, dur, len); case SIGIL -> runs(m, t, dur); case HERD, PRESS, ERUPTION -> shoots(m, t, dur, 0.75f); case PUPPET -> puppet(m, t, dur, len); case SPIKES -> spikes(m, t, dur, len); case JETS -> jets(m, t, dur, len); case SURGE -> surge(m, t, dur, len); default -> { return false; } } if (spell != SCYTHE && spell != PUPPET) motes(m, 0.9f, -1.0f, 0, 0.8f, 1.8f, t, 6, 0.05f, 940, span(t, 0, 2, dur - 6, dur)); return true; }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) { ROUND = spell != SCAFFOLD; G = 0.03f; switch (spell) { case BEAST -> beast(m, t, dur, r); case SCAFFOLD -> scaffold(m, t, dur, r); case RAIN -> rain(m, t, dur, r); case PACT -> pact(m, t, dur, r); case HERD -> herd(m, t, dur, r); case SIGIL -> sigil(m, t, dur, r); case PRESS -> press(m, t, dur, r); case ERUPTION -> eruption(m, t, dur, r); case ULTIMATE -> reaping(m, t, dur, r); default -> { return false; } } if (spell != SCAFFOLD) motes(m, 0, G + 0.2f, 0, r * 0.95f, Math.min(5, 1.6f + r * 0.35f), t, spell == ULTIMATE ? 26 : 14, 0.10f + 0.008f * r, 950, span(t, 0, 5, dur - 8, dur)); return true; }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) { ROUND = spell != SCAFFOLD; G = -0.97f; switch (spell) { case SCAFFOLD -> bound(m, t, dur, p); case COCOON -> cocoon(m, t, dur, p); case BEAST, SCYTHE, WHIP -> struck(m, t, dur, p); case BULLET -> hit(m, t, dur, p); case PUPPET -> cuffed(m, t, dur); case FRENZY -> frenzy(m, t, dur); case HERD, SPIKES -> struck(m, t, dur, p); default -> { return false; } } return true; }
    /** How much darker the screen is, 0..1: a blink at the hit and daylight again (never more than a quarter, never longer than eight ticks). Read by the screen effect; {@code hit} = tick of the blow. */
    @Override float blow(int spell, float dur) { return switch (spell) { case SCAFFOLD -> 1; case SCYTHE -> 4.2f; case ERUPTION -> 0.5f; case ULTIMATE -> dur > 175 ? 171 : -1; default -> -1; }; }
    static float dark(float t, float hit, float most) { float e = t - hit; return e < 0 || e > 8 ? 0 : most * smooth(e / 1.2f) * (1 - smooth((e - 2.5f) / 5.5f)); }

    // ------------------------------------------------------------------ the liquid
    private static final float WU = 443.5f / 512, WV = 451.5f / 512;
    private static float U, W; private static boolean HARD;
    /** Where on the picture of sky, horizon and ground a surface at x, y, z that looks along n shows its bit of world to the eye. {@code bend} shifts it: a wave running over the surface. */
    private static void mirror(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float bend) {
        float vx = m.eye(0) - x, vy = m.eye(1) - y, vz = m.eye(2) - z, l = 1 / Math.max(1e-4f, (float) Math.sqrt(vx * vx + vy * vy + vz * vz)); vx *= l; vy *= l; vz *= l;
        float d = 2 * (nx * vx + ny * vy + nz * vz), h = 1 / Math.max(0.05f, (float) Math.sqrt(vx * vx + vz * vz)), side = (nx * vz - nz * vx) * h, e = clamp((1 - (d * ny - vy)) * 0.5f + bend);
        U = (2 + (HARD ? 176 : 0) + 124 * clamp(0.5f + 0.5f * side + bend * 0.6f)) / 512; W = (386 + 124 * e) / 512;
    }
    private static final int MOST = 40;
    static final float[] PX = new float[MOST], PY = new float[MOST], PZ = new float[MOST], PW = new float[MOST]; private static int n;
    private static void to(float x, float y, float z, float w) { if (n < MOST) { PX[n] = x; PY[n] = y; PZ[n] = z; PW[n++] = Math.max(0, w); } }
    /** A rope of blood through the points given: the half you see, round and mirroring, before a line of ink. {@code hard} 0 = waves run through it .. 1 = still, with edges. */
    private static void rope(MagicMesh m, int seg, float t, float hard, int salt) { rope(m, seg, t, hard, salt, WHITE); }
    private static void rope(MagicMesh m, int seg, float t, float hard, int salt, int tone) {
        int c = n; n = 0; if (c < 2) return; float along = 0;
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < c; i++) {
                int a = Math.max(0, i - 1), b = Math.min(c - 1, i + 1); float dx = PX[b] - PX[a], dy = PY[b] - PY[a], dz = PZ[b] - PZ[a], l = Math.max(1e-4f, (float) Math.sqrt(dx * dx + dy * dy + dz * dz)), tilt = (PW[a] - PW[b]) / l; dx /= l; dy /= l; dz /= l;
                float vx = m.eye(0) - PX[i], vy = m.eye(1) - PY[i], vz = m.eye(2) - PZ[i], sx = dy * vz - dz * vy, sy = dz * vx - dx * vz, sz = dx * vy - dy * vx; l = 1 / Math.max(1e-4f, (float) Math.sqrt(sx * sx + sy * sy + sz * sz)); sx *= l; sy *= l; sz *= l;
                float ox = sy * dz - sz * dy, oy = sz * dx - sx * dz, oz = sx * dy - sy * dx, r = PW[i];
                if (pass == 0) { float w = r <= 0.004f ? 0 : r + 0.018f + 0.10f * r; for (int k = -1; k <= 1; k += 2) m.node(PX[i] + sx * w * k, PY[i] + sy * w * k, PZ[i] + sz * w * k, WU, WV, INK); continue; }
                if (i > 0) along += (float) Math.sqrt((PX[i] - PX[i - 1]) * (PX[i] - PX[i - 1]) + (PY[i] - PY[i - 1]) * (PY[i] - PY[i - 1]) + (PZ[i] - PZ[i - 1]) * (PZ[i] - PZ[i - 1]));
                float wave = (0.075f * sin(along * 5.1f - t * 0.55f + salt) + 0.05f * sin(along * 11.3f + t * 0.4f + salt * 2.3f)) * (1 - hard);
                for (int k = 0; k <= seg; k++) { float g = -PI / 2 + PI * k / seg, s = sin(g), o = cos(g), nx = sx * s + ox * o + dx * tilt, ny = sy * s + oy * o + dy * tilt, nz = sz * s + oz * o + dz * tilt, q = 1 / (float) Math.sqrt(nx * nx + ny * ny + nz * nz), x = PX[i] + (sx * s + ox * o) * r, y = PY[i] + (sy * s + oy * o) * r, z = PZ[i] + (sz * s + oz * o) * r; mirror(m, x, y, z, nx * q, ny * q, nz * q, wave); m.node(x, y, z, U, W, tone); }
            }
            m.net(KIT, false, pass == 0 ? 2 : seg + 1);
        }
    }
    private static final float[] SEE = new float[10]; private static final float[] BY = {-1, -0.42f, 0.42f, 1}, BX = {0.40f, 1, 1, 0.40f};
    /** A bead: a little ball with one window of light. */
    static void bead(MagicMesh m, float x, float y, float z, float r) {
        if (r < 0.012f) return; m.facing(x, y, z, SEE);
        for (int i = 0; i < 4; i++) for (int k = -1; k <= 1; k += 2) { float a = BX[i] * k * r, b = BY[i] * r; m.node(x + SEE[3] * a + SEE[6] * b, y + SEE[7] * b, z + SEE[5] * a + SEE[8] * b, (152 + 15.6f * BX[i] * k) / 512, (400 - 15.6f * BY[i]) / 512, WHITE); } m.net(KIT, false, 2);
    }
    /** A drop on its way: round in front, drawn out behind; from a bead when slow to a needle when fast. */
    private static void drop(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float r) { if (r < 0.012f) return; to(x + dx, y + dy, z + dz, r * 0.5f); to(x + dx * 0.4f, y + dy * 0.4f, z + dz * 0.4f, r); to(x - dx * 0.5f, y - dy * 0.5f, z - dz * 0.5f, r * 0.55f); to(x - dx * 1.4f, y - dy * 1.4f, z - dz * 1.4f, 0); rope(m, 2, 0, 1, 0); }
    /** A puddle that stands up from the ground with a round, heavy rim: {@code high} in blocks; rings run outward over it. Its outline has tongues. */
    static void pool(MagicMesh m, float x, float z, float r, float high, float t, int salt, float stir) {
        if (r < 0.03f) return; int s = r < 0.7f ? m.some(12, 8) : m.some(22, 12);
        for (int i = 0; i < 6; i++) { float f = i == 0 ? 0.02f : i == 1 ? 0.42f : i == 2 ? 0.76f : i == 3 ? 0.93f : i == 4 ? 1 : 1.05f, h = i == 0 ? 0.72f : i == 1 ? 0.74f : i == 2 ? 0.92f : i == 3 ? 0.80f : 0, slope = (i == 0 ? 0 : i == 1 ? -0.05f : i == 2 ? 0 : i == 3 ? 1.1f : 3) * Math.min(1, high / r * 3 + 0.35f);
            for (int k = 0; k <= s; k++) { float a = TAU * (k % s) / s, c = cos(a), d = sin(a), out = 1 + 0.16f * sin(a * 3 + salt * 1.7f) + 0.10f * sin(a * 5 + salt * 2.9f + t * 0.06f) + 0.05f * sin(a * 8 + salt), R = r * f * mix(1, out, f), run = sin(R * 5.2f - t * 0.9f + salt) * stir, q = -slope + run * 0.75f * (1 - f * f), l = 1 / (float) Math.sqrt(1 + q * q), X = x + c * R, Z = z + d * R, Y = G + 0.012f + high * h + run * 0.05f * (1 - f);
                if (i == 5) { m.node(X, G + 0.006f, Z, WU, WV, INK); continue; } mirror(m, X, Y, Z, -q * c * l, l, -q * d * l, (0.05f + 0.09f * Math.min(1, r / 3) * (1 - f)) * sin(X * 2.3f + 1.6f * sin(Z * 1.3f + t * 0.07f) + t * 0.12f)); m.node(X, Y, Z, U, W, i < 3 ? SHADE : WHITE); } }
        m.net(KIT, false, s + 1); if (r > 1.6f) roots(m, x, z, r, 0.45f + 0.28f * r, 1, salt);
    }
    /** Pieces on their throw: beads that fly, fall, bounce once, roll and sink away. {@code e} ticks since; {@code far} blocks, {@code up} how high. */
    private static void beads(MagicMesh m, float x, float y, float z, float e, float stay, int many, float far, float up, float size, int salt) {
        for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float a = TAU * (i + rnd(i, salt)) / k, v = 0.5f + 0.5f * rnd(i, salt + 1), T = 5 + 5 * rnd(i, salt + 2), h = up * (0.4f + 0.6f * rnd(i, salt + 3)), r = size * (0.45f + 0.9f * rnd(i, salt + 4) * rnd(i, salt + 5)), end = stay * (0.72f + 0.28f * rnd(i, salt + 6)), d = far * v * (e < T ? e / T : 1 + 0.35f * ease((e - T) / 9)), q = e / T, fall = y - G - r;
            float Y = q < 1 ? y + h * 4 * q * (1 - q) - fall * q * q : G + r + (q < 1.55f ? h * 0.25f * sin((q - 1) / 0.55f * PI) : 0); r *= 1 - smooth((e - end + 3) / 3); bead(m, x + cos(a) * d, Math.max(Y, G + r * 0.8f), z + sin(a) * d, r); }
    }
    static void dust(MagicMesh m, float x, float y, float z, float half, int i, float left) { m.sprite(SMOKE, false, x, y, z, half, i * 1.7f, alpha(blend(DUST, MUD, rnd(i, 9)), left)); }
    private static void ringDust(MagicMesh m, float x, float z, float r, float e, float life, int many, int salt) { for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float q = e / (life * (0.7f + 0.3f * rnd(i, salt))); if (q >= 1 || q < 0) continue; float a = TAU * (i + rnd(i, salt + 1)) / k, d = r * (0.6f + 0.6f * ease(q)); dust(m, x + cos(a) * d, G + 0.15f + 0.5f * q, z + sin(a) * d, r * (0.12f + 0.20f * q), i, 0.7f * (1 - q)); } }
    /** Dark cracks in the ground where something heavy came down. */
    private static void scar(MagicMesh m, float x, float z, float r, float e, float left, int salt) { if (left <= 0) return; for (int i = 0; i < 7; i++) { float a = TAU * (i + 0.7f * rnd(i, salt)) / 7, l = r * (0.5f + 0.6f * rnd(i, salt + 1)) * ease(e / 2.5f), X = x, Z = z; for (int k = 0; k <= 4; k++) { float w = 0.10f * (1 - k / 4f) * left; m.node(X - sin(a) * w, G + 0.008f, Z + cos(a) * w, .5f, .5f, INK); m.node(X + sin(a) * w, G + 0.008f, Z - cos(a) * w, .5f, .5f, INK); float b = a + (rnd(i * 5 + k, salt + 2) - 0.5f) * 1.4f; X += cos(b) * l / 4; Z += sin(b) * l / 4; } m.net(SOFT, false, 2); } }
    /** A crown thrown up round a place: thick arms of liquid that rise, lean out, let go a bead and fall back. */
    private static void crown(MagicMesh m, float x, float z, float r, float high, float e, float life, int arms, int salt) {
        float q = e / life; if (q <= 0 || q >= 1) return; float rise = q < 0.35f ? ease(q / 0.35f) : 1 - smooth((q - 0.35f) / 0.65f), out = r * (0.55f + 0.65f * ease(q));
        for (int i = 0; i < arms; i++) { float a = TAU * (i + 0.6f * rnd(i, salt)) / arms, h = high * (0.5f + 0.7f * rnd(i, salt + 1)) * rise, c = cos(a), s = sin(a), w = Math.min(0.30f, r * 0.17f) * (0.7f + 0.6f * rnd(i, salt + 2)) * (0.35f + 0.65f * rise), lean = 0.35f + 0.5f * q; if (h < 0.04f) continue;
            for (int k = 0; k <= 5; k++) { float f = k / 5f, d = out + lean * h * f * f; to(x + c * d, G + h * f, z + s * d, w * (k == 0 ? 1.8f : k == 5 ? 0.1f : 1.15f - 0.9f * f + (k == 4 ? 0.28f : 0))); } rope(m, r < 1 ? 2 : 4, e, 0, i + salt);
            if (q > 0.3f) { float g = (q - 0.3f) * life, y = G + high * (0.5f + 0.7f * rnd(i, salt + 1)) + 0.16f * g - 0.035f * g * g, d = out + lean * h + 0.06f * g; if (y > G) bead(m, x + c * d, y, z + s * d, w * 0.42f); } }
    }
    // ------------------------------------------------------------------ what it is when it has set, and when it is thin
    private static final float[] Q = new float[20]; private static final int[] C = new int[4];
    private static int shade(int c, float k) { return c & 0xFF000000 | Math.min(255, (int) ((c >> 16 & 255) * k)) << 16 | Math.min(255, (int) ((c >> 8 & 255) * k)) << 8 | Math.min(255, (int) ((c & 255) * k)); }
    private static boolean own(MagicMesh m, float x, float z) { return Math.abs(m.eye(0) - x) < 0.7f && Math.abs(m.eye(2) - z) < 0.6f; }
    /** One corner of the thin sheet: {@code f} across, {@code g} 0 the torn end .. 1 the thick root. */
    private static void thin(MagicMesh m, float x, float y, float z, float f, float g, int tone) { m.node(x, y, z, (312.5f + 63 * f) / 512, (384.5f + 63 * clamp(g)) / 512, tone); }
    /** A spike of blood glass: four flat sides, broken once, foot at x y z, along the unit vector d. */
    private static void spike(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float len, float w, float turn) {
        if (len < 0.03f) return; float l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz); dx /= l; dy /= l; dz /= l; float ax = Math.abs(dy) > 0.9f ? 1 : -dz, az = Math.abs(dy) > 0.9f ? 0 : dx; float d = ax * dx + az * dz; ax -= dx * d; float ay = -dy * d; az -= dz * d; l = 1 / (float) Math.sqrt(ax * ax + ay * ay + az * az); ax *= l; ay *= l; az *= l;
        float bx = dy * az - dz * ay, by = dz * ax - dx * az, bz = dx * ay - dy * ax, kink = 0.10f * len * sin(turn * 5);
        for (int s = 0; s < 4; s++) for (int h = 0; h < 2; h++) {
            float mx = 0, my = 0, mz = 0; for (int k = 0; k < 4; k++) { boolean up = k > 1, far = k == 1 || k == 2; float f = h == 0 ? (up ? 0.55f : 0) : (up ? 1 : 0.55f), W = w * (f == 0 ? 1 : f < 1 ? 0.72f : 0.02f), a = turn + (s + (far ? 1 : 0)) * PI / 2, c = cos(a) * W + (f > 0 && f < 1 ? kink : 0), e = sin(a) * W; Q[k * 5] = x + dx * len * f + ax * c + bx * e; Q[k * 5 + 1] = y + dy * len * f + ay * c + by * e; Q[k * 5 + 2] = z + dz * len * f + az * c + bz * e; Q[k * 5 + 3] = (380.3f + (far ? 5.4f : 0) + 7 * ((s + (int) (turn * 3 + 99)) % 4)) / 512; Q[k * 5 + 4] = (441.5f - 13 * ((int) (turn * 2 + 99) % 3) - 16 * f) / 512; }
            float a = turn + (s + 0.5f) * PI / 2, nx = ax * cos(a) + bx * sin(a), ny = ay * cos(a) + by * sin(a), nz = az * cos(a) + bz * sin(a); int tone = shade(WHITE, 0.62f + 0.5f * clamp(0.4f - 0.35f * nx + 0.7f * ny + 0.3f * nz)); for (int k = 0; k < 4; k++) C[k] = tone; m.face(KIT, false, Q, C); }
    }
    /** A figure from Blender with its own x axis along X and its height along Y ({@code tall} stretches it, {@code flip} -1 mirrors it), each side lit as it turns to the sky. Bends set before are used and cleared. */
    private static void place(MagicMesh m, PaintFigure f, float x, float y, float z, float Xx, float Xy, float Xz, float Yx, float Yy, float Yz, float size, float tall, float flip) {
        float Zx = Xy * Yz - Xz * Yy, Zy = Xz * Yx - Xx * Yz, Zz = Xx * Yy - Xy * Yx; int from = m.quads(); f.draw(m, 0, 0, 0, size, 0, 0, -99, 99, 1, WHITE); PaintFigure.rest();
        for (int p = from * 12; p < m.quads() * 12; p += 3) { float a = m.pos[p] * flip, b = m.pos[p + 1] * tall, c = m.pos[p + 2]; m.pos[p] = x + Xx * a + Yx * b + Zx * c; m.pos[p + 1] = y + Xy * a + Yy * b + Zy * c; m.pos[p + 2] = z + Xz * a + Yz * b + Zz * c; }
        lit(m, from);
    }
    private static void lit(MagicMesh m, int from) {
        for (int i = from; i < m.quads(); i++) { int p = i * 12; float ax = m.pos[p + 3] - m.pos[p], ay = m.pos[p + 4] - m.pos[p + 1], az = m.pos[p + 5] - m.pos[p + 2], bx = m.pos[p + 9] - m.pos[p], by = m.pos[p + 10] - m.pos[p + 1], bz = m.pos[p + 11] - m.pos[p + 2], nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx, l = 1 / Math.max(1e-9f, (float) Math.sqrt(nx * nx + ny * ny + nz * nz)); if (nx * (m.eye(0) - m.pos[p]) + ny * (m.eye(1) - m.pos[p + 1]) + nz * (m.eye(2) - m.pos[p + 2]) < 0) l = -l;
            float k = 0.60f + 0.50f * clamp(0.42f - 0.30f * nx * l + 0.66f * ny * l + 0.28f * nz * l); for (int c = i * 4; c < i * 4 + 4; c++) m.col[c] = shade(m.col[c], k); }
    }
    /** It is liquid again: everything drawn since {@code from} runs down in long drips and lies flat on the ground. {@code k} 0..1. */
    private static void melt(MagicMesh m, int from, float k) {
        if (k <= 0) return; float q = smooth(k * 1.05f), soak = 0.12f * smooth((k - 0.80f) / 0.20f);      // at the end the ground drinks it
        for (int p = from * 12; p < m.quads() * 12; p += 3) { float x = m.pos[p], y = m.pos[p + 1] - G, z = m.pos[p + 2], w = 0.5f + 0.5f * sin(x * 2.1f + 1.3f * sin(z * 1.7f)) * sin(z * 1.9f + 1), s = clamp(q * 1.35f - 0.35f * w); m.pos[p + 1] = G + (y < 0.03f ? y : Math.max(0.02f + 0.02f * rnd(p, 1), y * (1 - s))) - soak; if (y < 0.03f) continue; m.pos[p] = x + 0.18f * s * sin(z * 3 + y * 2); m.pos[p + 2] = z + 0.18f * s * sin(x * 3 + y * 2); }
    }
    /** Pieces of the glass thrown out from a place: they fly, turn, land and melt. */
    private static void splinters(MagicMesh m, float x, float y, float z, float e, float stay, int many, float far, float size, int salt) {
        if (e < 0) return; for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float a = TAU * (i + rnd(i, salt)) / k, T = 5 + 4 * rnd(i, salt + 1), q = Math.min(1, e / T), d = far * (0.4f + 0.6f * rnd(i, salt + 2)) * q, Y = y + (1.2f + 1.4f * rnd(i, salt + 3)) * 2 * q * (1 - q) + (G + 0.05f - y) * q * q, end = 1 - smooth((e - stay * (0.7f + 0.3f * rnd(i, salt + 4)) + 4) / 4), g = q < 1 ? e * 0.9f + i : i, l = size * (0.6f + 0.9f * rnd(i, salt + 5)) * end * debris(m, x + cos(a) * d, Y, z + sin(a) * d); spike(m, x + cos(a) * d, Y, z + sin(a) * d, cos(a) * cos(g), q < 1 ? sin(g) : 0.25f, sin(a) * cos(g), l, l * 0.24f, i); }
    }

    // ------------------------------------------------------------------ Red Beast
    private static final float PX_ = 0.092f, UP = 21 * PX_, LOW = 23 * PX_;
    private static float hx, hy, hz; private static boolean MINE;      // his own eyes: he sees the claws come in low from left and right, not the arm before his face
    private static final float[][] STROKE = {{-10, 4.1f, 0.62f, 2.5f}, {-7.5f, 4.1f, 0.62f, 2.5f}, {-2.6f, 1.6f, 4.1f, 3.9f}, {0, 4.7f, 0.75f, 1.2f}, {2.6f, 3.5f, 0.70f, -1.7f}, {8, 4.1f, 0.62f, 2.5f}, {10, 4.1f, 0.62f, 2.5f}};
    /** The hand of side {@code s} (1 right) at {@code e} ticks from its blow: planted in front, up and back, down across the ground, home. Every third blow goes to its own side. */
    private static void hand(float e, int s, int blow) {
        int i = 0; while (i < STROKE.length - 2 && e > STROKE[i + 1][0]) i++; float[] a = STROKE[i], b = STROKE[i + 1]; float q = clamp((e - a[0]) / (b[0] - a[0])); q = i == 2 ? q * q : i == 3 ? ease(q) : smooth(q);
        float x = mix(a[1], b[1], q), z = mix(a[3], b[3], q); if (MINE) { x += 0.4f; z = 0.9f + 0.62f * z; } z *= s; float side = blow % 3 == 2 ? s * 0.85f * span(e, -5, -1.5f, 3, 8) : 0, c = cos(side), d = sin(side); hx = x * c - z * d; hy = mix(a[2], b[2], q); hz = x * d + z * c;
    }
    /** An arm of the beast from the shoulder to the hand; what is too far is stretched, it is only blood. */
    private static void limb(MagicMesh m, float x, float y, float z, int s, float e, float swing) {
        float dx = hx - x, dy = hy - y, dz = hz - z, d = (float) Math.sqrt(dx * dx + dy * dy + dz * dz), far = Math.max(1, d / ((UP + LOW) * 0.96f)), a = UP * far, b = LOW * far; dx /= d; dy /= d; dz /= d;
        float f = (a * a - b * b + d * d) / (2 * d), h = (float) Math.sqrt(Math.max(0.01f, a * a - f * f)), ox = -0.25f, oy = 0.75f, oz = s * 0.8f, k = ox * dx + oy * dy + oz * dz; ox -= dx * k; oy -= dy * k; oz -= dz * k; k = 1 / (float) Math.sqrt(ox * ox + oy * oy + oz * oz); ox *= k; oy *= k; oz *= k;
        float ex = x + dx * f + ox * h, ey = y + dy * f + oy * h, ez = z + dz * f + oz * h; if (MINE) { ex = hx - 2.0f; ey = Math.min(hy, 1.4f) * 0.4f - 0.1f; ez = hz + s * 1.5f; ox = 0; oy = 0.3f; oz = s; b = (float) Math.sqrt((hx - ex) * (hx - ex) + (hy - ey) * (hy - ey) + (hz - ez) * (hz - ez)); far = b / LOW; } else bone(m, UPPER, x, y, z, ex, ey, ez, ox, oy, oz, far); bone(m, FORE, ex, ey, ez, hx, hy, hz, ox, oy, oz, far);
        float ux = (hx - ex) / b, uy = (hy - ey) / b, uz = (hz - ez) / b; ux = mix(ux, 0.75f, 0.55f); uy = mix(uy, -0.25f, 0.55f); uz = mix(uz, -s * 0.35f * swing, 0.55f); k = 1 / (float) Math.sqrt(ux * ux + uy * uy + uz * uz); ux *= k; uy *= k; uz *= k;
        float px = 0.1f, py = -1 + 0.4f * swing, pz = -s * 1.1f * swing; k = px * ux + py * uy + pz * uz; px -= ux * k; py -= uy * k; pz -= uz * k; k = 1 / (float) Math.sqrt(px * px + py * py + pz * pz); px *= k; py *= k; pz *= k;
        place(m, HAND, hx, hy, hz, uy * pz - uz * py, uz * px - ux * pz, ux * py - uy * px, ux, uy, uz, PX_ * 1.12f, 1, s > 0 ? -1 : 1);
    }
    private static void bone(MagicMesh m, PaintFigure f, float x, float y, float z, float X, float Y, float Z, float ox, float oy, float oz, float far) { float l = (float) Math.sqrt((X - x) * (X - x) + (Y - y) * (Y - y) + (Z - z) * (Z - z)), ux = (X - x) / l, uy = (Y - y) / l, uz = (Z - z) / l, k = ox * ux + oy * uy + oz * uz; ox -= ux * k; oy -= uy * k; oz -= uz * k; k = 1 / Math.max(1e-4f, (float) Math.sqrt(ox * ox + oy * oy + oz * oz)); place(m, f, x, y, z, ox * k, oy * k, oz * k, ux, uy, uz, PX_, far, 1); }
    /** Behind him it stands up out of the puddle: only its upper half, the rest is still liquid and hangs on his back. It rakes the ground by turns, a blow every ten ticks. */
    private static final float[] AT = new float[2]; private static final int[] BLOW = new int[2];
    private static void beast(MagicMesh m, float t, float dur, float r) {
        float end = clamp((t - dur + 13) / 11), sink = 1 - smooth((t - dur + 5) / 5), up = ease((t + 0.5f) / 6.5f), roar = span(t, 6, 8.5f, 12, 16), swayed = 0; boolean mine = own(m, 0, 0);
        pool(m, -0.7f, 0, (0.8f + 1.25f * ease(t / 5) + 0.5f * end) * sink, 0.15f * sink, t, 3, 1 - 0.5f * smooth(t / 20)); crown(m, -1.6f, 0, 1.5f, 2.0f, t, 13, 9, 4);
        float[] at = AT; int[] blow = BLOW; for (int s = 0; s < 2; s++) { float h = 10 * s + 20 * Math.round((t - 10 * s) / 20); blow[s] = Math.round(h / 10); at[s] = t - h; float w = span(at[s], -6, -2.6f, -1.5f, 1), v = span(at[s], -1.5f, 1.5f, 3, 9); swayed += (s == 0 ? 1 : -1) * (0.30f * w - 0.38f * v); }
        float bite = Math.max(span(at[0], -4, -1, 1, 5), span(at[1], -4, -1, 1, 5)), y = mix(-3.6f, 1.25f, up) + 0.07f * sin(t * 0.21f) + 0.4f * roar, x = -2.15f, lean = 0.10f + 0.16f * bite - 0.30f * roar, c = cos(swayed), d = sin(swayed), cl = cos(lean), sl = sin(lean); int from = m.quads();
        // its own frame: X to the left, Y up along the back, front = where he looks, turned by the blow
        float Xx = d, Xz = -c, Yx = sl * c, Yy = cl, Yz = sl * d; PaintFigure.rest(); PaintFigure.bend(1, 0.12f - 0.25f * roar, 0, 0.05f * sin(t * 0.17f)); PaintFigure.bend(2, 0.10f - 0.35f * roar + 0.18f * bite, -0.5f * swayed, 0); PaintFigure.bend(3, 0.10f + 0.55f * roar + 0.34f * bite, 0, 0);
        MINE = mine; if (!mine) place(m, BODY, x, y, 0, Xx, 0, Xz, Yx, Yy, Yz, PX_, 1, 1); PaintFigure.rest();
        for (int s = 0; s < 2; s++) { int g = s == 0 ? 1 : -1; float e = at[s], a = -g * 14.5f * PX_, b = 24.5f * PX_, f = 2.5f * PX_, Zx = -Xz * Yy, Zy = Xz * Yx - Xx * Yz, Zz = Xx * Yy; hand(e, g, blow[s]); hy = mix(-1.6f, hy, ease((t + 1) / 5)); limb(m, x + Xx * a + Yx * b + Zx * f, y + Yy * b + Zy * f, Xz * a + Yz * b + Zz * f, g, e, span(e, -4, -2, 3, 7)); }
        // what it stands on: five thick cords out of the puddle, one of them grown to his back
        for (int i = 0; i < 5; i++) { float g = (i - 2) * 0.42f, w = sin(t * 0.33f + i * 1.9f); for (int k = 0; k <= 7; k++) { float f = k / 7f; to(mix(i == 2 ? -0.16f : -1.1f - 0.5f * Math.abs(i - 2), x + 0.15f, smooth(f)) - 0.35f * sin(PI * f) + 0.06f * w * sin(PI * f), mix(i == 2 && !mine ? 1.15f : G, y + 0.5f, f) - (i == 2 ? 0.35f * sin(PI * f) : 0), g * mix(1.7f, 0.75f, f) + 0.10f * w * sin(PI * f), (i == 2 ? 0.10f + 0.24f * f : 0.36f - 0.18f * sin(PI * f) + 0.10f * f) * Math.min(1, up * 1.2f) * (1 + 0.10f * sin(t * 0.8f - k))); } rope(m, 4, t, 0, i); }
        melt(m, from, end); if (end > 0.45f) { crown(m, -0.6f, 0, 2.6f, 1.2f, (end - 0.45f) * 20, 11, 9, 14); beads(m, -0.6f, G + 0.8f, 0, (end - 0.45f) * 20, 14, 14, 4, 1.4f, 0.16f, 17); }
        float live = up * (1 - smooth(end * 3)); for (int i = 0, k = m.some(9, 4); i < k; i++) { float q = frac(t * 0.045f + rnd(i, 21)), g = i % 2 == 0 ? 1 : -1; bead(m, x + 0.3f + 1.7f * rnd(i, 22), mix(y + 1.6f, G, q * q), g * (0.35f + 1.0f * rnd(i, 23)), 0.075f * live * smooth(q * 6)); }
        // the blows: a thin red sheet behind the claws, three furrows, spray
        for (int s = 0; s < 2; s++) { int g = s == 0 ? 1 : -1; float e = at[s] < -9 ? at[s] + 20 : at[s]; int b = at[s] < -9 ? blow[s] - 2 : blow[s]; if (b < 0 || live <= 0) continue; sweep(m, e, g, b, live); }
    }
    private static void sweep(MagicMesh m, float e, int s, int blow, float live) {
        float head = Math.min(e, 3.2f), tail = e < 1.2f ? Math.max(-2.4f, e - 2.6f) : mix(-1.4f, 3.2f, smooth((e - 1.2f) / 4.5f));
        if (e > -2 && tail < head - 0.1f) { for (int k = 0; k <= 12; k++) { float f = k / 12f; hand(mix(tail, head, f), s, blow); float drop = 0.5f * smooth((e - 2) / 4) * (1 - f), X = hx + 0.75f, w = 0.62f * (0.45f + 0.55f * f); for (int i = 0; i <= 2; i++) thin(m, X + 0.30f * (i - 1), Math.max(G + 0.04f, hy - 0.15f + w * (i - 1) - drop), hz, i / 2f, f, WHITE); } m.net(KIT, false, 3); }
        if (e > -0.6f && e < 13) { float left = live * (1 - smooth((e - 8) / 5)), run = clamp((e + 0.6f) / 2.4f); for (int j = -1; j <= 1; j++) { for (int k = 0; k <= 8; k++) { float f = k / 8f * run; hand(mix(0, 2.4f, f), s, blow); float w = (0.19f - 0.03f * Math.abs(j)) * sin(PI * Math.min(1, k / 8f + 0.06f)) * left, l = 1 / (float) Math.sqrt(hx * hx + hz * hz), X = hx * (1 + (0.9f + 0.55f * j) * l), Z = hz * (1 + (0.9f + 0.55f * j) * l); m.node(X - hx * l * w, G + 0.012f, Z - hz * l * w, WU, WV, INK); m.node(X + hx * l * w, G + 0.012f, Z + hz * l * w, WU, WV, 0xFF3A0812); } m.net(KIT, false, 2); }
            hand(0.6f, s, blow); if (e > 0) { ringDust(m, hx + 0.8f, hz, 1.1f, e, 9, 5, blow); beads(m, hx + 0.8f, G + 0.2f, hz, e, 10, 7, 1.7f, 0.9f, 0.11f, blow + 30); } }
    }
    /** Every fourth blow lets go of its edge: a sickle of blood, set hard in front and thin and torn behind. */
    private static void crescent(MagicMesh m, float t, float dur, float len, float p) {
        float x = 1.2f + len * t / dur, left = smooth(t / 1.2f) * (1 - smooth((t - dur + 3) / 3)), R = 1.5f * p; if (left <= 0) return;
        for (int k = 0; k <= 12; k++) { float a = (k / 12f * 2 - 1) * 1.25f, c = cos(a), s = sin(a), long_ = (1.5f + 0.5f * sin(k * 2.3f)) * (0.25f + c) * left; for (int i = 0; i <= 2; i++) thin(m, x + (c - 1) * R * 0.9f - long_ * (1 - i / 2f), s * R * 0.35f - 0.2f + 0.06f * sin(k + t) * (2 - i), s * R * 1.25f, k / 12f * 2 % 1.0001f, i / 2f, WHITE); } m.net(KIT, false, 3);
        HARD = true; for (int k = 0; k <= 12; k++) { float a = (k / 12f * 2 - 1) * 1.25f, c = cos(a), s = sin(a); to(x + (c - 1) * R * 0.9f + 0.04f, s * R * 0.35f - 0.2f, s * R * 1.25f, 0.13f * c * left); } rope(m, 3, t, 1, 0); HARD = false;
        for (int i = 0; i < 6; i++) { float q = frac(t * 0.2f + rnd(i, 3)), z = (rnd(i, 4) * 2 - 1) * R; bead(m, x - 1.4f - 1.6f * q, -0.25f + 0.2f * z - 0.9f * q * q, z * 1.1f, 0.07f * left * (1 - q)); }
    }
    /** What a blow leaves on a foe: glass that shatters against it. Nothing comes out of the foe. */
    private static void struck(MagicMesh m, float t, float dur, float p) { splinters(m, -0.35f, 0.15f, 0, t, dur, 7, 1.7f, 0.42f * p / 0.6f, 40); ringDust(m, 0, 0, 0.8f, t, 9, 5, 48); }

    // ------------------------------------------------------------------ Scaffold of Fresh Blood
    /** At the edge of the caster's own sight: a thorny shoot of glass each side, up out of the ground and down again. */
    private static void shoots(MagicMesh m, float t, float dur, float high) {
        float up = ease(t / 3), end = clamp((t - dur + 8) / 8); int from = m.quads(); if (end >= 1) return;
        for (int s = -1; s <= 1; s += 2) { float z = s * 1.46f; pool(m, 2.0f, z * 1.05f, 0.60f * up * (1 - end), 0.12f, t, s + 3, 1); roots(m, 2, z * 1.05f, 0.55f * up * (1 - end), 0.5f, up, s + 3);
            for (int i = 0; i < 2; i++) { float h = (0.45f + high) * (1 - 0.42f * i) * up, w = 0.15f - 0.04f * i; for (int k = 0; k <= 9; k++) { float f = k / 9f; to(2.0f + 0.10f * i + 0.10f * sin(f * 4 + t * 0.16f + i * 2), G + h * (1.30f * f - 0.30f * f * f), z + s * (0.16f * i + 0.10f * sin(f * 5 - t * 0.21f + i)) - s * 0.20f * f * f, w * (k == 9 ? 0.05f : 1.25f - 0.95f * f + 0.20f * sin(f * 9 - t * 0.7f + i) + (k == 8 ? 0.25f : 0)) * up); } rope(m, 4, t, 0, 960 + i * 3 + s); }
            float q = frac(t * 0.09f + 0.3f * s); bead(m, 2.0f, G + (0.45f + high) * up * (1 - q * q), z - s * (0.20f + 0.10f * q), 0.055f * up * (1 - end)); }
        melt(m, from, end);
    }

    /** Crimson Thorn Sigil, at the caster's feet: two veins split the ground open and run ahead to where the sigil will be. */
    private static void runs(MagicMesh m, float t, float dur) { float left = 1 - smooth((t - dur + 8) / 8); for (int s = -1; s <= 1; s += 2) { ends(1.5f, G + 0.02f, s * 1.5f, 6.5f, G + 0.02f, s * 0.3f, 0, 0, s * 0.35f); branch(m, ease((t - 0.6f * (s + 1)) / 6), 0.09f * left, 0, 962 + s, 6, 0.9f); glint(m, t / 8, 0.05f, 962 + s); } }
    /** Crimson Rain, before it falls: drops let go of the ground all round and shoot up into the sky. */
    private static void rises(MagicMesh m, float t, float dur) { for (int i = 0, c = m.some(22, 12); i < c; i++) { float q = (t - 6 * rnd(i, 966)) / 8, x = 2.2f + 4.5f * rnd(i, 967), z = (i % 2 == 0 ? 1 : -1) * (1.0f + 2.6f * rnd(i, 968)), h = 6.5f * q * q; if (q <= 0 || q >= 1) continue; float w = 0.05f + 0.05f * rnd(i, 969); for (int k = 0; k <= 4; k++) { float f = k / 4f; to(x, G + h * (0.55f + 0.45f * f), z, w * sin(PI * (0.10f + 0.75f * f))); } rope(m, 3, t, 0, 970 + i); if (q < 0.5f) blot(m, x, G + 0.05f, z, 0.22f * (1 - 2 * q), i, i, 0xFFA81826); } }

    // ------------------------------------------------------------------ her language: veins that fork, stars that hold, motes in the air
    /** A picture out of the sheet that faces the eye: its corner {@code u v} and size {@code s} in pixels. */
    private static void pic(MagicMesh m, float x, float y, float z, float half, float turn, float u, float v, float s, int tone) {
        if (half < 0.01f || tone >>> 24 < 4) return; m.facing(x, y, z, SEE); float c = cos(turn) * half, d = sin(turn) * half;
        for (int k = 0; k < 4; k++) { float a = k % 2 * 2 - 1, b = k / 2 * 2 - 1, p = a * c - b * d, q = a * d + b * c; m.node(x + SEE[3] * p + SEE[6] * q, y + SEE[7] * q, z + SEE[5] * p + SEE[8] * q, (u + 0.3f + (s - 0.6f) * (k % 2)) / 512, (v + s - 0.3f - (s - 0.6f) * (k / 2)) / 512, tone); } m.net(KIT, false, 2);
    }
    private static void mote(MagicMesh m, float x, float y, float z, float half) { float dx = m.eye(0) - x, dy = m.eye(1) - y, dz = m.eye(2) - z, near = clamp((float) Math.sqrt(dx * dx + dy * dy + dz * dz) / 2.5f); half *= near; if (half < 0.012f) return; blot(m, x, y, z, half * 1.2f, x * 3 + z * 5, (int) Math.abs(x * 7 + z * 11), 0xFFA81826); }
    /** Small torn flecks of blood that drift upwards round a place. */
    private static void motes(MagicMesh m, float x, float y, float z, float r, float high, float t, int many, float size, int salt, float left) {
        if (left <= 0) return; for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float q = frac(t * (0.010f + 0.012f * rnd(i, salt)) + rnd(i, salt + 1)), a = TAU * rnd(i, salt + 2) + 0.6f * sin(t * 0.05f + i), d = r * (0.35f + 0.65f * rnd(i, salt + 3)); mote(m, x + cos(a) * d, y + high * q, z + sin(a) * d, size * (0.5f + rnd(i, salt + 4)) * smooth(Math.min(q, 1 - q) * 5) * left); }
    }
    /** A flat torn splash of the liquid. */
    private static void blot(MagicMesh m, float x, float y, float z, float half, float turn, int kind, int tone) { pic(m, x, y, z, half, turn, 332 + 34 * (kind % 4), 312, 32, tone); }
    /** The points given as one flat vein: 0 wet, with one lit side; 1 a thread of light. */
    private static void vein(MagicMesh m, int kind, int tone) {
        int c = n; n = 0; if (c < 2) return; float u = kind == 0 ? 260.3f : 272.3f;
        for (int i = 0; i < c; i++) { int a = Math.max(0, i - 1), b = Math.min(c - 1, i + 1); float dx = PX[b] - PX[a], dy = PY[b] - PY[a], dz = PZ[b] - PZ[a], vx = m.eye(0) - PX[i], vy = m.eye(1) - PY[i], vz = m.eye(2) - PZ[i], ax = dy * vz - dz * vy, ay = dz * vx - dx * vz, az = dx * vy - dy * vx, l = PW[i] / Math.max(1e-4f, (float) Math.sqrt(ax * ax + ay * ay + az * az)); ax *= l; ay *= l; az *= l;
            for (int s = -1; s <= 1; s += 2) m.node(PX[i] + ax * s, PY[i] + ay * s, PZ[i] + az * s, (u + 3.7f * (s + 1)) / 512, (312.5f + 31 * (i % 2)) / 512, tone); } m.net(KIT, false, 2);
    }
    private static float ax, ay, az, cx, cy, cz, ox, oy, oz; private static float seedOf;
    private static void bow(float f) { float o = sin(PI * f), w = 0.05f * o * Math.min(2.2f, (float) Math.sqrt((cx - ax) * (cx - ax) + (cy - ay) * (cy - ay) + (cz - az) * (cz - az))); OX = mix(ax, cx, f) + ox * o + w * sin(f * 11 + seedOf); OY = mix(ay, cy, f) + oy * o + w * sin(f * 13 + seedOf * 2); OZ = mix(az, cz, f) + oz * o + w * sin(f * 9 + seedOf * 3); }
    private static float OX, OY, OZ; /** The main run of a vein is round, not a strip (where the budget has room). */ private static boolean ROUND;
    private static void ends(float x0, float y0, float z0, float x1, float y1, float z1, float bowX, float bowY, float bowZ) { ax = x0; ay = y0; az = z0; cx = x1; cy = y1; cz = z1; ox = bowX; oy = bowY; oz = bowZ; }
    private static float thinNear(MagicMesh m) { float dx = m.eye(0) - OX, dy = m.eye(1) - OY, dz = m.eye(2) - OZ; return Math.min(1, 0.12f + 0.32f * (float) Math.sqrt(dx * dx + dy * dy + dz * dz)); }
    /** A vein between the {@link #ends}, grown as far as {@code g}, with {@code twigs} that fork off it on both sides, each with a little fork of its own. */
    private static void branch(MagicMesh m, float g, float w, int kind, int salt, int twigs, float reach) {
        if (g <= 0.03f || w < 0.003f) return; if (ROUND && own(m, 0, 0)) w *= 0.6f; seedOf = salt * 1.7f; g = Math.min(1, g); int c = Math.abs(cx - ax) > 3 ? 16 : 9;
        for (int k = 0; k <= c; k++) { float f = k / (float) c * g; bow(f); to(OX, OY, OZ, w * thinNear(m) * (1 - 0.55f * f) * (k == c ? 0.1f : 1)); } if (ROUND && kind == 0 && w > 0.02f) rope(m, 3, salt, 0.4f, salt); else vein(m, kind, WHITE);
        float l = (float) Math.sqrt((cx - ax) * (cx - ax) + (cy - ay) * (cy - ay) + (cz - az) * (cz - az));
        for (int i = 0; i < twigs; i++) { float f = 0.30f + 0.62f * (i + 0.6f * rnd(i, salt)) / twigs, e = clamp((g - f) * 5); if (e <= 0) continue; bow(f + 0.03f); float x1 = OX, y1 = OY, z1 = OZ; bow(f); float dx = x1 - OX, dy = y1 - OY, dz = z1 - OZ, q = 1 / Math.max(1e-4f, (float) Math.sqrt(dx * dx + dy * dy + dz * dz)), L = reach * (0.6f + 0.8f * rnd(i, salt + 1)) * e, a = (i % 2 == 0 ? 1 : -1) * (0.7f + 0.7f * rnd(i, salt + 2)), sx = -dz * q, sz = dx * q, sy = rnd(i, salt + 3) * 2 - 1; dx *= q; dy *= q; dz *= q;
            to(OX, OY, OZ, w * 0.60f); to(OX + (dx * 0.55f + sx * a * 0.35f) * L, OY + (dy * 0.55f + sy * 0.3f) * L, OZ + (dz * 0.55f + sz * a * 0.35f) * L, w * 0.42f); to(OX + (dx + sx * a) * L, OY + (dy + sy * 0.8f) * L, OZ + (dz + sz * a) * L, w * 0.08f); vein(m, kind, WHITE);
            to(OX + (dx * 0.55f + sx * a * 0.35f) * L, OY + (dy * 0.55f + sy * 0.3f) * L, OZ + (dz * 0.55f + sz * a * 0.35f) * L, w * 0.36f); to(OX + (dx * 1.15f + sx * a * 0.2f) * L, OY + (dy * 1.15f - sy * 0.2f) * L, OZ + (dz * 1.15f + sz * a * 0.2f) * L, w * 0.06f); vein(m, kind, WHITE); }
    }
    /** Fine red roots that run out over the ground from the rim of a pool. */
    private static void roots(MagicMesh m, float x, float z, float r, float far, float g, int salt) {
        if (g <= 0.02f || r < 0.05f) return; int s = m.some(24, 14); g = Math.min(1, g);
        for (int i = 0; i <= 2; i++) for (int k = 0; k <= s; k++) { float a = TAU * (k % s) / s, u = Math.abs((k * 4f / s + 0.5f) % 2 - 1), R = r * 0.86f + (far * (0.75f + 0.35f * sin(a * 3 + salt)) + r * 0.14f) * g * i / 2f; m.node(x + cos(a) * R, G + 0.011f, z + sin(a) * R, (260.5f + 191 * u) / 512, (303.5f - 47 * g * i / 2f) / 512, WHITE); } m.net(KIT, false, s + 1);
    }

    // ------------------------------------------------------------------ Scaffold of Fresh Blood
    /** The clearing is flooded: a wide lake, near black in the middle, its rim running out as fine red veins; torn splashes fly, round bubbles hang over it, tall slim needles stand up at its far side. */
    private static void scaffold(MagicMesh m, float t, float dur, float r) {
        float end = clamp((t - dur + 13) / 12), left = 1 - smooth((t - dur + 6) / 6); pool(m, 0, 0, r * 1.02f * ease((t + 0.6f) / 4) * (0.55f + 0.45f * left) * Math.min(1, left * 2), 0.16f * left, t, 9, 1 - 0.6f * smooth(t / 25)); int from = m.quads();
        gate(m, r * 0.80f, -r * 0.50f, 0.5f, 0.082f, t - 0.4f, -0.07f); gate(m, r * 0.96f, r * 0.10f, -0.1f, 0.105f, t, 0.05f); gate(m, r * 0.62f, r * 0.80f, -0.7f, 0.066f, t - 0.9f, 0.09f);
        for (int i = 0; i < 7; i++) { float a = 1.0f + 0.62f * i + 0.3f * rnd(i, 60), R = r * (0.90f + 0.12f * rnd(i, 61)); ends(cos(a) * R, G, sin(a) * R, cos(a) * R * 1.06f, G + 0.8f + 0.9f * rnd(i, 63), sin(a) * R * 1.06f, 0.15f * sin(i * 2f), 0, 0.15f * cos(i * 2f)); branch(m, ease((t - 1 - 2.5f * rnd(i, 62)) / 5), 0.055f, 0, 610 + i, 3, 0.40f); }
        melt(m, from, end); crown(m, 0, 0, r * 0.8f, 1.5f, t, 12, 7, 66); ringDust(m, 0, 0, r, t, 12, 8, 74);
        for (int i = 0, k = m.some(16, 9); i < k; i++) { float e = t - 0.4f - 1.5f * rnd(i, 640), q = e / (9 + 4 * rnd(i, 641)), a = TAU * i / k + rnd(i, 642), d = r * (0.25f + 0.75f * ease(q)); if (q <= 0 || q >= 1) continue; blot(m, cos(a) * d, G + 0.2f + (2.0f + 2.2f * rnd(i, 643)) * 4 * q * (1 - q), sin(a) * d, (0.16f + 0.30f * rnd(i, 644)) * (1 - 0.6f * q), i * 1.3f + e * 0.12f, i, i % 3 == 0 ? 0xFF8E1422 : 0xFF5A0C18); }
        for (int i = 0, k = m.some(9, 5); i < k; i++) { float a = TAU * i / k + 0.5f * rnd(i, 650), d = r * (0.30f + 0.68f * rnd(i, 651)), up = ease((t - 3 - 6 * rnd(i, 652)) / 10), y = G + 0.35f + (0.5f + 1.9f * rnd(i, 653)) * up + 0.08f * sin(t * 0.13f + i * 2) - 2.4f * end * end; if (up > 0.01f && y > G) bead(m, cos(a) * d, y, sin(a) * d, (0.10f + 0.20f * rnd(i, 654) * rnd(i, 655)) * up * (1 - smooth((end - 0.6f) / 0.4f))); }
        motes(m, 0, G + 0.1f, 0, r, 3.4f, t, 18, 0.13f, 660, smooth((t - 2) / 5) * left); if (end > 0.5f) beads(m, 0, G + 0.5f, 0, (end - 0.5f) * 24, 11, 10, r, 0.9f, 0.14f, 77);
    }
    /** Shoots up past its height and drops back into place. */
    private static float out(float e) { return e <= 0 ? 0 : e < 2 ? 1.12f * ease(e / 2) : 1 + 0.12f * (1 - smooth((e - 2) / 2)); }
    /** One tall slim needle of set blood; its flat face looks back to the caster, turned by {@code way}; {@code lean} tips it to its side. */
    private static void gate(MagicMesh m, float x, float z, float way, float size, float e, float lean) { float k = out(e); if (k <= 0) return; float c = cos(way), s = sin(way), l = cos(lean), o = sin(lean); place(m, SPIRE, x, G - (1 - k) * 72 * size, z, -s * l, -o, c * l, -s * o, l, c * o, size, 1, 1); }
    /** Round one foe: a needle shoots up behind him and veins grow out of it, twice round his waist and out to both wrists. He stands on his feet; nothing goes into him. */
    private static void bound(MagicMesh m, float t, float dur, float p) {
        float end = clamp((t - dur + 12) / 11), size = p >= 0.5f ? 0.062f : 0.050f, strain = 0.05f * sin(t * 0.9f) * span(t, 4, 8, dur - 20, dur - 12), take = ease((t - 1.2f) / 3), wy = G + 0.86f, X = 0.52f; int from = m.quads();
        gate(m, X + 0.12f, 0, 0.10f, size, t + 0.8f, p >= 0.5f ? 0.05f : -0.08f); roots(m, 0.3f, 0, 0.42f, 0.8f, ease(t / 5), 3);
        for (int s = -1; s <= 1; s += 2) { // round the waist: one from each side, they pass each other in front
            int c = 10; float g = take; if (g > 0.03f) { for (int k = 0; k <= c; k++) { float f = k / (float) c * g, a = s * (0.25f + 3.6f * f), R = mix(0.60f, 0.40f, smooth(f * 3)); to(cos(a) * R, wy + s * 0.07f + 0.10f * sin(a * 1.5f) * s + (1 - f) * 0.12f + strain * 0.3f, sin(a) * R, 0.075f * (1 - 0.6f * f) * (k == c && g < 1 ? 0.1f : 1)); } vein(m, 0, WHITE); }
            float wz = s * 0.47f, hy = -0.06f; ends(X, G + 1.75f + 0.1f * s, s * 0.12f, 0.02f, hy, wz, 0.22f, 0.10f + strain, s * 0.34f); branch(m, ease((t - 0.8f) / 3), 0.075f, 0, 670 + s, 3, 0.34f);
            ends(X, G + 0.5f, s * 0.16f, 0.05f, G + 0.62f, s * 0.24f, 0.05f, 0.05f, s * 0.36f); branch(m, ease((t - 1.6f) / 4), 0.050f, 0, 680 + s, 2, 0.26f);
            float R = 0.20f * ease((t - 3) / 2); if (R > 0.04f) { for (int k = 0; k <= 8; k++) { float a = TAU * k / 7; to(0.02f + cos(a) * R, hy + 0.10f * (k / 8f - 0.5f), wz + sin(a) * R, 0.050f * (1 - 0.4f * k / 8f)); } vein(m, 0, WHITE); pic(m, 0.02f - R, hy, wz, 0.15f, s, 304, 312, 24, WHITE); } }
        pic(m, -0.42f, wy, 0.02f, 0.20f * ease((t - 4) / 2), 0.4f, 304, 312, 24, WHITE);
        // while it holds, light runs along them now and then
        float run = (t - 8) % 26; if (t > 8 && run < 8 && end <= 0) for (int s = -1; s <= 1; s += 2) { ends(X, G + 1.75f + 0.1f * s, s * 0.12f, 0.02f, -0.06f, s * 0.47f, 0.22f, 0.10f + strain, s * 0.34f); glint(m, run / 8, 0.028f, 670 + s); }
        for (int i = 0; i < 4; i++) { float a = 0.9f * (i - 1.5f); spike(m, X + cos(a) * 0.45f, G - 0.04f, sin(a) * 0.55f, cos(a) * 0.5f, 1, sin(a) * 0.5f, (0.30f + 0.4f * rnd(i, 82)) * out(t - 0.3f - rnd(i, 83)), 0.07f, i); }
        melt(m, from, end); splinters(m, X, 0.4f, 0, t - dur + 13, 12, 5, 1.4f, 0.32f, 87); motes(m, 0, G + 0.2f, 0, 0.9f, 2.2f, t, 5, 0.09f, 690, take * (1 - end));
    }
    /** A bit of light that runs along the vein last set by {@link #ends}. */
    private static void glint(MagicMesh m, float q, float w, int salt) { if (q <= 0 || q >= 1) return; seedOf = salt * 1.7f; for (int k = 0; k <= 5; k++) { float f = clamp(q - 0.22f + 0.30f * k / 5f); bow(f); to(OX, OY, OZ, w * thinNear(m) * sin(PI * k / 5f)); } vein(m, 1, WHITE); }

    // ------------------------------------------------------------------ Puppet Bloodflow
    private static float slack(float t) { return span(t, 7, 9, 10, 14) + span(t, 23, 25, 26, 30) + span(t, 39, 41, 42, 46); }
    private static final float[][] HOLD = {{-0.10f, -0.33f, -1.9f, 0.55f}, {0.02f, -0.12f, -1.0f, 1.25f}, {-0.34f, 0.12f, 1.2f, 1.10f}, {-0.12f, 0.33f, 2.1f, 0.30f}, {-0.62f, 0.36f, 1.7f, -0.45f}};
    /** Out of the five fingers of one hand run five smooth veins, swing out wide, fork and take hold of the foe with little red stars. Three times the hand rises: they pull taut, light runs along them, he has to follow. */
    private static void puppet(MagicMesh m, float t, float dur, float len) {
        float reach = clamp((t + 0.4f) / 4.2f), back = smooth((t - dur + 10) / 8), pull = slack(t), grip = ease((t - 3.2f) / 3); if (back >= 1) return; boolean mine = own(m, 0, 0); float hx = 0.74f, hy = -0.20f + 0.18f * pull, hz = 0.30f, wide = (1 - 0.30f * pull) * Math.min(1.25f, len / 6f);
        // behind him the air fills with a dark web
        pic(m, len + 0.75f, -0.42f, 0, 1.55f * grip * (1 + 0.05f * pull) * (1 - back), 0.2f, 0, 131, 124, WHITE); m.sprite(SOFT, false, len + 0.95f, -0.42f, 0, 2.3f * grip * (1 - back), 0, 0xD0300410);
        for (int i = 0; i < 5; i++) { float[] h = HOLD[i]; float g = ease(reach * 1.25f - 0.06f * i), sway = 0.10f * sin(t * 0.21f + i * 1.3f), drop = back * back * 0.9f, tx = len - 0.20f, ty = h[0] + 0.05f * pull, tz = h[1];
            ends(hx + 0.02f * i, hy + 0.035f * (2 - Math.abs(i - 2)), hz + 0.045f * (i - 2), tx, ty - drop, tz, 0, (h[3] + sway) * wide * 0.8f - drop, (mine ? 0.9f + 0.42f * i : h[2] + sway) * wide); branch(m, g, (0.052f - 0.004f * i) * (1 - back), 0, 700 + i, 4, 0.55f * wide);
            if (g > 0.97f && back < 0.4f) { pic(m, tx, ty, tz, 0.19f * (1 + 0.25f * pull) * (1 - back * 2.4f), i, 304, 312, 24, WHITE); for (int k = 0; k < 2; k++) { float a = i * 1.9f + 2.4f * k; to(tx - 0.10f, ty, tz, 0.022f); to(tx, ty + 0.10f * sin(a), tz + 0.10f * cos(a), 0.018f); to(tx + 0.03f, ty + 0.24f * sin(a), tz + 0.20f * cos(a), 0.003f); vein(m, 0, WHITE); } }
            for (int k = 0; k < 3; k++) glint(m, (t - (k == 0 ? 7 : k == 1 ? 23 : 39) - 0.5f * i) / 5, 0.030f, 700 + i);
            if (back > 0.1f) for (int k = 0; k < 4; k++) { float f = 0.2f + 0.2f * k, e = back * 8 - 0.5f * k; bow(f); if (e <= 0) continue; float y = OY - 0.03f * e * e; to(OX, y + 0.20f + 0.05f * e, OZ, 0.003f); to(OX, y, OZ, 0.035f); to(OX, y - 0.07f, OZ, 0.008f); vein(m, 0, WHITE); } }
        // the light she holds between her fingers, and the motes of the open book at the left
        mote(m, hx + 0.02f, hy + 0.02f, hz, (0.10f + 0.10f * pull) * (1 - back)); motes(m, 0.75f, -0.75f, -0.55f, 0.35f, 1.1f, t, 6, 0.035f, 720, 1 - back); motes(m, len * 0.55f, -1.3f, 0, len * 0.38f, 2.6f, t, 14, 0.11f, 730, grip * (1 - back)); motes(m, len, -1.4f, 0, 1.2f, 2.4f, t, 8, 0.12f, 740, grip * (1 - back));
        cuffs(m, span(t, 0, 3, dur - 12, dur - 4), t);
    }
    /** At the foe's feet: his own magic is held, fine roots creep out from under him; at each pull they jump. */
    private static void cuffed(MagicMesh m, float t, float dur) { float left = 1 - smooth((t - dur + 9) / 8), g = ease((t - 3) / 5); pool(m, 0, 0, 0.46f * g * left, 0.05f, t, 4, 1); roots(m, 0, 0, 0.48f * left, 0.75f + 0.35f * slack(t), g * left, 5); ringDust(m, 0, 0, 0.6f, t - 4, 8, 4, 148); if (t > dur - 9) beads(m, 0, 0.3f, 0, t - dur + 9, 9, 7, 0.9f, 0.4f, 0.07f, 750); }

    // ------------------------------------------------------------------ Lifeblood Scythe
    /** tick; shaft x y z; the way the blade hooks x y z. Stands over his right shoulder, falls, crosses the front, turns up at the left and stands still. */
    private static final float[][] SWING = {{-1, 0.35f, 0.55f, 0.75f, 0.2f, 0.75f, -0.6f}, {0.6f, -0.14f, 0.92f, 0.36f, 0.12f, 0.42f, -0.90f}, {2.8f, -0.26f, 0.90f, 0.42f, 0.10f, 0.48f, -0.87f}, {3.7f, 0.45f, 0.42f, 0.80f, 0.55f, -0.10f, -0.80f}, {4.4f, 1, 0.02f, 0.05f, 0, -0.55f, -0.85f}, {5.2f, 0.42f, -0.06f, -0.92f, -0.75f, 0.20f, -0.45f}, {6.2f, 0.05f, 0.02f, -1, -0.50f, 0.86f, -0.02f}, {10.5f, 0.00f, 0.05f, -1, -0.45f, 0.89f, 0}, {30, 0.0f, 0.05f, -1, -0.45f, 0.89f, 0}};
    private static float sx, sy, sz, bx, by, bz;
    private static void swing(float t) { int i = 0; while (i < SWING.length - 2 && t > SWING[i + 1][0]) i++; float[] a = SWING[i], b = SWING[i + 1]; float q = clamp((t - a[0]) / (b[0] - a[0])); if (i == 0 || i == 5) q = ease(q); if (i == 2) q *= q;
        sx = mix(a[1], b[1], q); sy = mix(a[2], b[2], q); sz = mix(a[3], b[3], q); float l = 1 / (float) Math.sqrt(sx * sx + sy * sy + sz * sz); sx *= l; sy *= l; sz *= l; bx = mix(a[4], b[4], q); by = mix(a[5], b[5], q); bz = mix(a[6], b[6], q); l = bx * sx + by * sy + bz * sz; bx -= sx * l; by -= sy * l; bz -= sz * l; l = 1 / (float) Math.sqrt(bx * bx + by * by + bz * bz); bx *= l; by *= l; bz *= l; }
    /** A scythe with a blade twice as long as he is. It grows over his shoulder and stands there, falls through the front with a great red sheet behind it, stops dead at his left and stands; only then it melts. */
    private static void scythe(MagicMesh m, float t, float dur, float len) {
        float end = clamp((t - 11) / 9), size = len / 62f, grow = 0.35f + 0.65f * ease((t + 0.6f) / 1.5f); boolean mine = own(m, 0, 0); swing(t); float gx = 0.34f, gy = -0.36f, gz = 0.34f * sz; if (mine) { float g = 1 - smooth((t - 2.7f) / 0.8f); gx = mix(gx, 1.15f, g); gz = mix(gz, 0.74f, g); sx = mix(sx, 0.05f, g); sz = mix(sz, 0.04f, g); } int from = m.quads();
        place(m, REAPER, gx, gy, gz, sy * bz - sz * by, sz * bx - sx * bz, sx * by - sy * bx, sx, sy, sz, size * grow, 1, 1); for (int p = from * 12; p < m.quads() * 12; p += 3) m.pos[p + 1] = Math.max(m.pos[p + 1], G + 0.02f); melt(m, from, end);
        // it is made of veins that run up out of the ground and out of his hand into the pole
        float born = ease((t + 0.6f) / 1.6f), gone = smooth((t - 2.2f) / 1.4f); if (gone < 1 && !mine) for (int i = 0; i < 5; i++) { float f = 0.25f + 0.18f * i, a = TAU * i / 5 + 1; ends(cos(a) * 1.1f, G + 0.02f, sin(a) * 1.1f, gx + sx * len * 0.72f * f * 1.2f, gy + sy * len * 0.72f * f * 1.2f, gz + sz * len * 0.72f * f * 1.2f, cos(a) * 0.5f, 0.2f, sin(a) * 0.5f); branch(m, born * 1.2f, 0.060f * (1 - gone), 0, 900 + i, 3, 0.45f); }
        motes(m, 0, G + 0.2f, 0, 2.2f, 3.2f, t, 14, 0.12f, 910, smooth(t / 2) * (1 - smooth((t - dur + 7) / 6)));
        // the blow tears black ink and red strokes out of the air
        if (t > 3) { for (int i = 0, k = m.some(20, 12); i < k; i++) { float at = 3.1f + 2.3f * i / k, e = t - at, life = 5 + 5 * rnd(i, 920); if (e <= 0 || e >= life) continue; swing(at); float q = e / life, R0 = len * (0.62f + 0.5f * rnd(i, 921)) + 1.5f * ease(q) * rnd(i, 922); blot(m, gx + sx * R0 + bx * 0.35f * e, Math.max(G + 0.1f, gy + sy * R0 + (rnd(i, 923) - 0.35f) * 1.9f - 0.018f * e * e), gz + sz * R0 + bz * 0.35f * e, (0.16f + 0.34f * rnd(i, 924)) * (1 - q * q), i * 1.1f, i, i % 3 == 0 ? 0xFFA81826 : i % 3 == 1 ? 0xFF5A0C18 : INK); }
            for (int i = 0; i < 9 && t < 8; i++) { float a1 = Math.min(t, 6) - 0.12f * i, a0 = a1 - 0.9f - 0.8f * rnd(i, 930) , f0 = smooth((t - 5) / 2.6f), R0 = len * (0.50f + 0.60f * rnd(i, 931)), y0 = (rnd(i, 932) - 0.4f) * 1.8f; a0 = mix(Math.max(3, a0), a1, f0); if (a1 <= a0 + 0.05f) continue; for (int k = 0; k <= 6; k++) { swing(mix(a0, a1, k / 6f)); to(gx + sx * R0, Math.max(G + 0.05f, gy + sy * R0 + y0), gz + sz * R0, 0.030f * sin(PI * k / 6f)); } if (i % 3 == 2) vein(m, 1, WHITE); else vein(m, 0, i % 3 == 0 ? 0xFF606060 : WHITE); } }
        // what the blade drags along: one crescent of blood lying in the plane of the swing. Outside it is an edge, in the middle it is thick, it runs out to a point behind; then it tears from its tail and falls as drops
        float tail = t < 5.6f ? 2.9f : mix(2.9f, 6.05f, smooth((t - 5.6f) / 4.0f)), head = Math.min(t, 6); if (tail < head - 0.05f) { float drop = 1.0f * smooth((t - 6) / 4), torn = smooth((t - 5) / 4), low = mine ? 0.62f : 0; int c = 20;
            for (int side = 0; side < 2; side++) { for (int k = 0; k <= c; k++) { float f = k / (float) c; swing(mix(tail, head, f)); float nx = sy * bz - sz * by, ny = sz * bx - sx * bz, nz = sx * by - sy * bx, fl = side == 0 ? 1 : -1, wide = len * 0.46f * (float) Math.pow(f, 0.65) * (1 - 0.35f * f * f) * (1 - 0.35f * torn), th = 0.62f * wide * 0.42f, Ro = len * (0.96f + 0.02f * sin(f * 9)), cut = torn * 0.5f * Math.max(0, sin(f * 17 + 1)) + 0.12f * sin(f * 23 - t * 0.8f);
                for (int i = 0; i <= 4; i++) { float q = i / 4f, R = Ro - wide * q * (i == 4 ? 1 + cut : 1), hump = i == 0 || i == 4 ? 0 : i == 1 ? 0.62f : i == 2 ? 1 : 0.72f, o = th * hump * fl, sl = i == 0 ? 0.9f : i == 1 ? 0.55f : i == 2 ? 0 : -0.6f, x = gx + sx * R + nx * o, y = Math.max(G + 0.05f, gy - low + sy * R + ny * o - drop * (1 - 0.6f * f) - 0.25f * (i == 4 ? cut : 0)), z = gz + sz * R + nz * o; float ax2 = nx * fl + sx * sl, ay2 = ny * fl + sy * sl, az2 = nz * fl + sz * sl, l = 1 / (float) Math.sqrt(ax2 * ax2 + ay2 * ay2 + az2 * az2); mirror(m, x, y, z, ax2 * l, ay2 * l, az2 * l, 0.11f * sin(f * 21 - t * 1.6f + q * 3) + 0.05f * sin(q * 9 + f * 5)); m.node(x, y, z, U, W, i == 0 ? 0xFFFFD8CC : WHITE); } } m.net(KIT, false, 5); }
            for (int k = 0; k <= c; k++) { float f = k / (float) c; swing(mix(tail, head, f)); float R = len * (0.975f + 0.02f * sin(f * 9)); to(gx + sx * R, Math.max(G + 0.05f, gy - low + sy * R - drop * (1 - 0.6f * f)), gz + sz * R, 0.045f * (float) Math.pow(f, 0.6)); } vein(m, 0, 0xFF401018);
            for (int i = 0; i < 7; i++) { float f = 0.15f + 0.12f * i, e = t - 5.2f + 1.5f * f - 1.0f; if (e < 0 || e > 9) continue; swing(mix(2.9f, 6, f)); float R = len * (0.62f + 0.10f * rnd(i, 940)); drop(m, gx + sx * R + bx * 0.10f * e, Math.max(G + 0.1f, gy + sy * R - 0.03f * e * e), gz + sz * R + bz * 0.10f * e, 0.02f, -0.05f * e, 0, 0.11f * (1 - e / 10)); } }
        // the edge itself, for a blink: white-hot thin
        if (t > 3.2f && t < 7) { for (int k = 0; k <= 12; k++) { float f = k / 12f; swing(mix(Math.max(3, t - 1.6f), Math.min(t, 6), f)); m.point(gx + sx * len * 0.985f, gy - (mine ? 0.62f : 0) + sy * len * 0.985f, gz + sz * len * 0.985f, 0.10f * sin(PI * f * 0.95f) * (1 - smooth((t - 5) / 2)), 0xFFFFE3D6); } m.ribbon(SOFT, false, 0, 0.5f); }
        for (int i = 0, k = m.some(16, 8); i < k; i++) { float e = (t - 5.5f - 4 * rnd(i, 90)) / (5 + 2 * rnd(i, 91)); if (e <= 0 || e >= 1) continue; float b = 1.2f - 2.5f * rnd(i, 92), R = len * (0.55f + 0.4f * rnd(i, 93)) * (1 - e * e), h = 0.75f * sin(PI * e) * (rnd(i, 94) - 0.3f), X = cos(b) * R, Z = sin(b) * R; drop(m, mix(X, HX, e * e), mix(gy, HY, e * e) + h - 0.25f, mix(Z, HZ, e * e), -cos(b) * 0.22f * e, 0.05f, -sin(b) * 0.22f * e, 0.085f * (1 - 0.4f * e)); }
        if (t > 3) { crownless(m, t - 2.8f, len); if (end > 0) beads(m, 0, -0.6f, -len * 0.7f, t - 14, 8, 10, 1.6f, 0.4f, 0.13f, 97); }
    }
    /** The cut over the ground: a dark arc of wet earth, dust thrown out behind it. */
    private static void crownless(MagicMesh m, float t, float len) { float left = 1 - smooth((t - 12) / 6), run = smooth(t / 3.4f); for (int k = 0; k <= 16; k++) { float f = k / 16f * run, b = 1.5f - 2.9f * f, w = 0.12f * sin(PI * Math.min(1, k / 16f + 0.05f)) * left * (1 + 0.5f * sin(k * 2.1f)), R = len * 0.86f + 0.04f * sin(k * 1.7f); m.node(cos(b) * (R - w), G + 0.012f, sin(b) * (R - w), WU, WV, INK); m.node(cos(b) * (R + w), G + 0.012f, sin(b) * (R + w), WU, WV, 0xFF4A0A16); } m.net(KIT, false, 2);
        for (int i = 0; i < 9; i++) { float b = 1.3f - 2.5f * i / 8, e = t - 1.2f - 2 * i / 8f; if (e > 0 && e < 9) dust(m, cos(b) * (len * 0.9f + 0.10f * e), G + 0.2f + 0.05f * e, sin(b) * (len * 0.9f + 0.10f * e), 0.28f + 0.05f * e, i, 0.6f * (1 - e / 9)); } }

    // ------------------------------------------------------------------ Curse-Breaking Blood Cocoon
    private static float beat(float t) { return span(t, 17, 18, 18.4f, 21) * 0.8f + span(t, 21, 22, 22.4f, 26); }
    private static float orbY(float f, float R, float H) { return H - R * cos(PI * (0.20f + 0.80f * f)); }
    private static float orbR(float f, float R) { return R * sin(PI * (0.20f + 0.80f * f)); }
    /** Veins run out of the pointing finger, sweep round him down to the ground and climb up again as one large glowing orb, a skin of light full of fine veins; he stands in it and can be seen. Bright threads jump from the skin to him, twice it beats; then it lets go from the top down and falls as thin red rain. */
    private static void cocoon(MagicMesh m, float t, float dur, float p) {
        float open = t - 28, k0 = p / 0.6f, left = 1 - smooth((t - dur + 5) / 5), R = 1.42f * k0, H = G + R * 0.79f, b = beat(t), up = ease((t - 4) / 9), down = smooth(open / 8), top = up * (1 - down); boolean mine = own(m, 0, 0) && m.eye(1) > G + 1 && m.eye(1) < G + 2.2f; R *= 1 + 0.045f * b;
        pool(m, 0, 0, (0.50f + 0.45f * ease(t / 6)) * left, 0.07f * left, t, 2, 1 - 0.5f * smooth(t / 20)); roots(m, 0, 0, 0.95f * left, 0.9f + 0.2f * b, ease((t - 3) / 7) * left, 6); motes(m, 0, G + 0.2f, 0, 1.9f * k0, 2.9f, t, 16, 0.12f, 800, smooth((t - 1) / 4) * left);
        if (mine) { inside(m, t, open); return; }
        // out of the finger: five of them, each its own way round to the ground
        float go = clamp((t + 0.4f) / 6), let = smooth((t - 8) / 5); if (let < 1) { float fx = 0.62f, fy = G + 1.52f, fz = 0.20f; for (int i = 0; i < 5; i++) { float g = ease(go * 1.3f - 0.07f * i); if (g <= 0.03f) continue; int c = 14; for (int k = 0; k <= c; k++) { float f = k / (float) c * g, a = 0.3f + (i % 2 == 0 ? 1 : -1) * f * (3.4f + 0.5f * i), q = smooth(f * 1.6f), r = mix(0.62f, R * 1.03f, q); to(mix(fx, cos(a) * r, q), mix(fy, G + 0.05f + 1.75f * (1 - f) * (0.85f + 0.12f * i), q) + 0.20f * sin(f * 7 + i) * (1 - f), mix(fz, sin(a) * r, q), 0.060f * (1 - 0.45f * f) * (1 - let) * (k == c && g < 1 ? 0.1f : 1)); } vein(m, 0, WHITE); } mote(m, fx, fy, fz, 0.13f * (1 - let)); }
        if (top > 0.01f) {
            int S = m.some(26, 16), A = 11;
            for (int i = 0; i <= A; i++) for (int k = 0; k <= S; k++) { float f = i / (float) A * top, a = TAU * (k % S) / S, r = orbR(f, R), u = Math.abs(2f * k / S - 1); m.node(cos(a) * r, Math.max(G + 0.02f, orbY(f, R, H)), sin(a) * r, (0.5f + 255 * u) / 512, (383.5f - 127 * f) / 512, WHITE); } m.net(KIT, false, S + 1);
            // the skin shines where one looks along it, more while it beats
            float shine = 0.75f + 0.25f * b; for (int i = 0; i <= A; i++) for (int k = 0; k <= S; k++) { float f = i / (float) A * top, a = TAU * (k % S) / S, r = orbR(f, R), y = orbY(f, R, H), x = cos(a) * r, z = sin(a) * r, vx = m.eye(0) - x, vy = m.eye(1) - y, vz = m.eye(2) - z, l = 1 / Math.max(1e-3f, (float) Math.sqrt(vx * vx + vy * vy + vz * vz)), d = Math.abs((x * vx + (y - H) * vy + z * vz) * l / R), e = 1 - clamp(d); m.node(x * 1.01f, Math.max(G + 0.02f, y), z * 1.01f, .5f, .5f, alpha(blend(0xFFD4142A, 0xFFFF8A84, clamp(e * e * 0.8f + 0.35f * b)), clamp(0.17f + 0.75f * e * e + 0.12f * b) * shine)); } m.net(SOFT, false, S + 1);
            // the upper edge, as long as it is open: a wet lip with fingers
            if (top < 0.97f) { float r = orbR(top, R), y = orbY(top, R, H); for (int k = 0; k <= 20; k++) { float a = TAU * k / 20; to(cos(a) * r, y + 0.10f * sin(a * 5 + t), sin(a) * r, 0.055f + 0.02f * sin(k * 2.3f)); } vein(m, 0, WHITE); }
            // six strong veins that carry it
            for (int i = 0; i < 6; i++) { float w = i % 2 == 0 ? 1 : -1; int c = 9; for (int k = 0; k <= c; k++) { float f = k / (float) c * top * (0.96f - 0.10f * (i % 3)), a = TAU * i / 6 + w * f * 2.0f + 0.18f * sin(f * 9 + i), r = orbR(f, R) * 1.02f; to(cos(a) * r, Math.max(G + 0.03f, orbY(f, R, H)), sin(a) * r, 0.075f * (1 - 0.75f * k / c)); } vein(m, 0, WHITE); }
        }
        // threads of light between the skin and him: arms, chest, back; they jump to a new place every few ticks
        float heal = span(t, 11, 14, 27, 29); if (heal > 0) for (int i = 0; i < 6; i++) { int now = (int) (t / 3.5f + i * 0.37f); float a = TAU * i / 6 + 1.1f * rnd(now, 810 + i), f = 0.18f + 0.5f * rnd(now, 820 + i), r = orbR(f, R), h = G + 0.65f + 0.75f * rnd(now, 830 + i), q = frac(t / 3.5f + i * 0.37f); ends(cos(a) * r, orbY(f, R, H), sin(a) * r, cos(a) * 0.24f, h, sin(a) * 0.30f, 0.15f * sin(now * 2.1f), 0.20f * cos(now * 1.7f), 0.15f * cos(now)); branch(m, q * 3, 0.030f * heal * (1 - smooth((q - 0.75f) / 0.25f)) * (1 + 0.8f * b), 1, now + i, 2, 0.28f); }
        // it lets go: thin red rain straight down out of the skin
        if (open > 0) { for (int i = 0, k = m.some(34, 18); i < k; i++) { float f = 0.95f - 0.80f * rnd(i, 840), e = open - 8.5f * (1 - f) - 1.2f * rnd(i, 841), a = TAU * (i * 0.618f), r = orbR(f, R); if (e <= 0) continue; float y = orbY(f, R, H) - 0.05f * e - 0.030f * e * e, l = 0.18f + 0.09f * e; if (y < G) continue; to(cos(a) * r, y + l, sin(a) * r, 0.004f); to(cos(a) * r, y, sin(a) * r, 0.032f); to(cos(a) * r, Math.max(G, y - 0.08f), sin(a) * r, 0.010f); vein(m, 0, WHITE); }
            crown(m, 0, 0, 0.8f, 0.4f, open - 5, 9, 7, 850); ringDust(m, 0, 0, 1.4f, open - 2, 10, 6, 107); }
    }
    /** Seen by the one inside: the web of the skin stands round the edges of the view, threads of light jump along it at each beat; the middle stays free. */
    private static void inside(MagicMesh m, float t, float open) {
        float ex = m.eye(0) + 1, ey = m.eye(1), ez = m.eye(2), in = ease(t / 9) * (1 - ease(open / 7)), b = beat(t); if (in <= 0.02f) return;
        for (int i = 0; i <= 3; i++) for (int k = 0; k <= 24; k++) { float a = TAU * (k % 24) / 24, r = (i == 0 ? 0.70f : i == 1 ? 0.86f : i == 2 ? 1.05f : 1.5f) + 0.05f * sin(a * 5 + 1) + 0.5f * (1 - in) - 0.03f * b, u = Math.abs(2f * k / 24 - 1); m.node(ex, ey + sin(a) * r * 0.42f, ez + cos(a) * r * 0.72f, (0.5f + 255 * u) / 512, (383.5f - 40 * (3 - i)) / 512, alpha(WHITE, i == 0 ? 0 : i == 1 ? 0.45f : 0.95f)); } m.net(KIT, false, 25);
        for (int i = 0; i < 8; i++) { float a0 = TAU * i / 8 + 0.3f, w = i % 2 == 0 ? 1 : -1, g = clamp(in * 1.6f - 0.06f * i); for (int k = 0; k <= 8; k++) { float f = k / 8f * g, a = a0 + w * f * 1.1f, r = 1.08f - 0.30f * f + 0.05f * sin(f * 9 + i) + 0.5f * (1 - in); to(ex - 0.01f, ey + sin(a) * r * 0.42f, ez + cos(a) * r * 0.72f, 0.017f * (1 - 0.9f * k / 8f)); } vein(m, i % 4 == 3 && b > 0.1f ? 1 : 0, WHITE); }
    }

    // ------------------------------------------------------------------ the basic pages
    /** A bullet of set blood out of the palm: a dark glass point, two bright liquid strands wound round behind it, the wet ring it broke out of. */
    private static void bullet(MagicMesh m, float t, float dur, float len, float p) {
        float k = 1.35f * p / 0.9f; 
        for (int i = 0; i < 2; i++) { float s = i * PI, grow = ease((t + 0.6f) / 1.2f) * (1 - smooth((t - 2) / 3.5f)); if (grow > 0.02f) { for (int j = 0; j <= 9; j++) { float f = j / 9f, a = s + f * 5.2f + t * 0.35f, R = (0.30f - 0.15f * f) * (0.6f + 0.4f * grow); to(HX - 0.75f + 0.80f * f, HY - 0.34f * (1 - f) + sin(a) * R, HZ + 0.16f * (1 - f) + cos(a) * R, 0.045f * grow * sin(PI * clamp(f * 0.9f + 0.08f))); } rope(m, 3, t, 0, i); } }
        float o = t / 6; if (o < 1) { float R = 0.15f + 0.13f * ease(o); for (int j = 0; j <= 14; j++) { float a = TAU * j / 14; to(HX + 0.35f + 0.5f * ease(o) + 0.10f * sin(a * 4), HY * 0.9f + sin(a) * R, HZ * 0.9f + cos(a) * R, 0.042f * (1 - o) * (1 + 0.4f * sin(a * 5))); } rope(m, 2, t, 0, 7); for (int i = 0; i < 6; i++) { float a = TAU * (i + rnd(i, 1)) / 6; bead(m, HX + 0.5f + 1.2f * ease(o), HY + sin(a) * (0.2f + 0.7f * o) - 0.4f * o * o, HZ + cos(a) * (0.2f + 0.7f * o), 0.05f * (1 - o)); } }
        float x = 1.6f * t; if (x > len) return; float in = smooth((x - 0.4f) / 3), y = HY * (1 - in), z = HZ * (1 - in); x += 0.4f;
        HARD = true; to(x + 0.62f, y, z, 0.004f); to(x + 0.30f, y, z, 0.085f * k); to(x, y, z, 0.135f * k); to(x - 0.28f, y, z, 0.12f * k); to(x - 0.46f, y, z, 0.03f); rope(m, 5, t, 1, 2); HARD = false; for (int i = 0; i < 4; i++) { float a = TAU * i / 4 + t; spike(m, x - 0.18f, y + sin(a) * 0.09f * k, z + cos(a) * 0.09f * k, -0.9f, sin(a) * 0.55f, cos(a) * 0.55f, 0.30f * k, 0.04f, i); }
        float l = Math.min(2.3f, x - 0.3f); for (int i = 0; i < 2; i++) { for (int j = 0; j <= 10; j++) { float f = j / 10f, a = i * PI + f * 6.5f - t * 1.4f, R = (0.10f + 0.13f * sin(PI * f)) * k; to(x - 0.25f - l * f, y + sin(a) * R - 0.25f * f * f, z + cos(a) * R, 0.055f * k * (1 - 0.9f * f)); } rope(m, 3, t, 0, i + 4); }
        for (int i = 0; i < 6; i++) { float q = frac(t * 0.19f + rnd(i, 5)); if (x > 2.6f * q + 1) bead(m, x - 0.6f - 2.2f * q, y - 0.55f * q * q + 0.14f * (rnd(i, 6) - 0.5f), z + 0.5f * (rnd(i, 7) - 0.5f), 0.060f * k * (1 - q)); }
    }
    /** It sets hard in the moment it lands: a dark star of glass stands before the foe, then all its points fly off sideways and back the way they came. Nothing stays on the body, nothing runs down it. */
    private static void hit(MagicMesh m, float t, float dur, float p) {
        float k = p / 0.6f, open = out(t * 1.5f + 0.8f), go = t - 2.6f; if (go <= 0) spike(m, -0.36f, 0.15f, 0, -1, 0.06f, 0, 1.0f * k * open, 0.13f, 1);
        for (int i = 0; i < 15; i++) { boolean big = i < 9; float a = big ? TAU * (i + 0.35f * rnd(i, 11)) / 9 : TAU * (i - 9 + 0.5f) / 6, l = (big ? 0.85f + 0.50f * rnd(i, 12) : 0.75f) * k, dx = big ? -0.25f - 0.25f * rnd(i, 13) : -1.0f, dy = sin(a), dz = cos(a), x = -0.38f, y = 0.15f, z = 0;
            if (go > 0) { float T = 6 + 3 * rnd(i, 14), q = Math.min(1, go / T), out = 0.12f + (big ? 1.5f + 1.1f * rnd(i, 15) : 0.9f) * q, w = q < 1 ? go * (0.55f + 0.5f * rnd(i, 16)) : 0, c = cos(w), s = sin(w); x -= (0.9f + 1.5f * rnd(i, 17)) * q; z += dz * out; y = mix(0.15f + dy * out * 0.7f, G + 0.06f, q * q) + 1.1f * q * (1 - q); float e = dx * c - dy * s; dy = q < 1 ? dx * s + dy * c : 0.10f; dx = e; l *= 1 - smooth((t - dur + 5 * rnd(i, 18) + 1) / 3); }
            spike(m, x, y, z, dx, dy, dz, l * (go > 0 ? 1 : open), (big ? 0.12f : 0.09f) * k * Math.min(1, l * 2), i * 1.3f); }
        for (int i = 0; i < 6; i++) { float q = t / 7; if (q < 1) dust(m, -0.5f - 0.6f * q, 0.15f + 0.7f * q * sin(i * 1.05f), 0.8f * q * cos(i * 1.05f), 0.14f + 0.22f * q, i, 0.6f * (1 - q)); }
    }

    // ------------------------------------------------------------------ Crimson Rain
    /** A heavy lake of blood hangs in the air. Every twenty ticks its long drips let go, set hard as they fall and stand in the ground as needles. */
    private static void rain(MagicMesh m, float t, float dur, float r) {
        float form = ease((t + 0.8f) / 5), end = clamp((t - dur + 9) / 5), H = mix(6.4f, 0.2f, end * end), left = 1 - smooth((t - dur + 4) / 4), next = 20 - t % 20, pull = next < 8 && t + next < dur - 5 ? smooth((8 - next) / 6) : t > 20 && t < dur - 12 ? 1 - smooth(t % 20 / 4) : 0; int S = m.some(18, 12);
        if (end < 1) { for (int side = 0; side < 2; side++) { for (int i = 0; i <= 5; i++) for (int k = 0; k <= S; k++) { float f = i == 0 ? 0.02f : i == 1 ? 0.35f : i == 2 ? 0.65f : i == 3 ? 0.87f : i == 4 ? 0.98f : 1.0f, a = TAU * (k % S) / S, c = cos(a), d = sin(a), w = 1 + 0.12f * sin(a * 3 + 1 + t * 0.05f) + 0.07f * sin(a * 7 - t * 0.09f), R = r * 1.04f * form * f * mix(1, w, f), X = c * R, Z = d * R, wave = 0.16f * sin(X * 1.9f + t * 0.21f) * sin(Z * 1.7f - t * 0.17f), thick = (float) Math.sqrt(Math.max(0, 1 - f * f)), Y = H + (side == 0 ? -1.05f * thick * form * (1 + 0.22f * sin(X * 1.3f + 1) * sin(Z * 1.5f)) - 1.15f * pull * (1 - f * f) + wave : 0.70f * thick * form * (1 + 0.30f * sin(X * 1.6f) * sin(Z * 1.4f + 1)) - 1.25f * pull * (1 - f * f) + wave * 0.5f), sl = f * 0.9f + 0.02f, ny = side == 0 ? -1 : 1, l = 1 / (float) Math.sqrt(1 + sl * sl + wave * wave * 9); mirror(m, X, Y, Z, (c * sl + wave * 2) * l, ny * l, (d * sl - wave * 2) * l, 0.10f * sin(X * 1.7f + t * 0.1f) * sin(Z * 2.1f)); m.node(X, Y, Z, U, W, side == 0 ? 0xFFE6DCDE : WHITE); } m.net(KIT, false, S + 1); }
        for (int k = 0; k <= S; k++) { float a = TAU * (k % S) / S, w = 1 + 0.12f * sin(a * 3 + 1 + t * 0.05f) + 0.07f * sin(a * 7 - t * 0.09f), R = r * 1.04f * form * w; for (int i = -1; i <= 1; i += 2) m.node(cos(a) * (R + 0.02f), H + 0.055f * i, sin(a) * (R + 0.02f), WU, WV, INK); } m.net(KIT, false, 2); }
        // it came up out of the ground in one thick stream
        if (t < 7) { float up = ease((t + 1) / 3), thinner = 1 - smooth((t - 3) / 4); for (int j = 0; j <= 8; j++) { float f = j / 8f; to(0.35f * sin(f * 5 + t), G + f * up * 6, 0.35f * cos(f * 5 + t), (0.50f - 0.22f * sin(PI * f)) * thinner); } rope(m, 5, t, 0, 3); }
        for (int i = 0, k = m.some(13, 7); i < k; i++) { float a = i * 2.4f, q = (float) Math.sqrt((i + 0.6f) / k), R = r * 0.92f * q * form, own = 0.45f + 0.8f * rnd(i, 21), l = (own + 1.0f * pull * own) * form * (1 - end) * (t % 20 < 4 && t > 4 ? 0.55f + 0.45f * (t % 20) / 4 : 1), y = H - 0.70f * (float) Math.sqrt(Math.max(0, 1 - q * q)) - 1.0f * pull * (1 - q * q); if (l < 0.05f) continue; to(cos(a) * R, y + 0.12f, sin(a) * R, 0.24f); to(cos(a) * R, y - 0.15f * l, sin(a) * R, 0.12f); to(cos(a) * R, y - 0.6f * l, sin(a) * R, 0.055f); to(cos(a) * R, y - 0.90f * l, sin(a) * R, 0.085f); to(cos(a) * R, y - l - 0.08f, sin(a) * R, 0.01f); rope(m, 3, t, 0, i); }
        // the volleys: the lake lets itself down in thick streams. They stay joined to it, strike, run, thin out in the middle and part; what is above is drawn up, what is below slumps into the pool
        for (int v = 0; v < 4; v++) { float hit = v == 0 ? 4 : 20 * v, e = t - hit; if (e < -5 || e > 13) continue;
            for (int i = 0, k = m.some(11, 6); i < k; i++) { float a = i * 2.4f + v * 1.1f, q = (float) Math.sqrt((i + 0.4f) / k), R = r * 0.90f * q, g = e - 1.8f * rnd(i, 24 + v), X = cos(a) * R, Z = sin(a) * R, w = 0.15f + 0.10f * rnd(i, 25); if (g < -4) continue; float roof = H - 0.80f * (float) Math.sqrt(1 - 0.8f * q * q), foot = g < 0 ? mix(roof - 0.6f, G, (float) Math.pow((g + 4) / 4, 1.6)) : G, part = smooth((g - 3) / 2.2f), up = smooth((g - 4.5f) / 4), sink = smooth((g - 4.5f) / 6);
                for (int half = 0; half < (part >= 1 ? 2 : 1); half++) { float y0 = part < 1 ? roof + 0.15f : half == 0 ? roof + 0.15f : G + (roof - G) * 0.45f * (1 - sink), y1 = part < 1 ? foot : half == 0 ? mix(G + (roof - G) * 0.55f, roof - 0.2f, up) : G; int c = part < 1 ? 9 : 5; if (half == 0 && up >= 1 || half == 1 && sink >= 1) continue;
                    for (int j = 0; j <= c; j++) { float f = j / (float) c, y = mix(y0, y1, f), h = clamp((y - G) / (roof - G)), run = 0.22f * sin(y * 4.2f + t * 1.5f + i), pinch = 1 - part * 0.95f * (float) Math.exp(-14 * (h - 0.5f) * (h - 0.5f)), root = 1 + 1.1f * clamp((h - 0.86f) * 7) + (g > 0 ? 1.5f * clamp((0.10f - h) * 10) : 0), W = w * (0.75f + run) * pinch * root; if (g < 0 && j >= c - 1) W = j == c ? w * 0.7f : w * 1.5f; if (part >= 1) { W *= 1 - 0.5f * (half == 0 ? up : sink); if (half == 0 && j == c || half == 1 && j == 0) W = 0.01f; } float sway = 0.12f * sin(y * 1.1f + i * 2 + t * 0.13f); to(X + sway * cos(i), Math.max(y, G + 0.02f), Z + sway * sin(i), W); }
                    rope(m, 3, t, 0, i); }
                if (g > 0 && g < 8) crown(m, X, Z, 0.42f, 0.75f, g, 8, 4, 28 + i); }
            if (e > 0) ringDust(m, 0, 0, r * 0.8f, e, 9, 6, 28 + v); }
        for (int i = 0, k = m.some(30, 14); i < k && end <= 0; i++) { float q = frac(t * 0.14f + rnd(i, 31)), a = i * 2.4f + 0.7f, R = r * 0.95f * (float) Math.sqrt((i + 0.5f) / k) , y = mix(H - 0.8f, G, q); if (t < 4) break; m.point(cos(a) * R, y + 0.42f, sin(a) * R, 0.001f, 0xFFC02030); m.point(cos(a) * R, y, sin(a) * R, 0.022f, 0xFFD8303A); m.point(cos(a) * R, y - 0.06f, sin(a) * R, 0.001f, 0xFFD8303A); m.ribbon(SOFT, false, 0, 0.5f); }
        pool(m, 0, 0, (0.6f + r * 0.86f * smooth(t / 45)) * left * smooth((t + 1) / 3), 0.07f + 0.10f * end * left, t, 11, 1.4f); if (end > 0.8f) { float e = t - dur + 5; crown(m, 0, 0, r * 0.7f, 1.7f, e, 9, 10, 33); beads(m, 0, 0.6f, 0, e, 8, 12, r, 1, 0.15f, 36); }
    }

    // ------------------------------------------------------------------ Blood Pact
    /** A seal that draws itself: eight curved streams run out from his feet to a ring, claws of glass rear up on it and close inward, then all of it runs home to him. */
    private static void pact(MagicMesh m, float t, float dur, float r) {
        float out = ease((t + 0.5f) / 5), back = smooth((t - 14) / 10), left = 1 - smooth((t - dur + 5) / 5), R = r * 0.94f * out * (1 - back); pool(m, 0, 0, (0.75f + 0.55f * span(t, 0, 3, 18, 28)) * left, 0.12f * left, t, 4, 1.2f);
        for (int i = 0; i < 8; i++) { float a = TAU * i / 8; for (int k = 0; k <= 9; k++) { float f = k / 9f, b = a + 1.15f * f * (1 - 0.4f * back) - 0.25f, d = 0.35f + (R - 0.35f) * f; to(cos(b) * d, G + 0.05f, sin(b) * d, (0.15f - 0.06f * f) * (1 + 0.30f * sin(k * 1.9f - t * 1.1f + (back > 0 ? 2.6f * t : 0))) * left * (R < 0.5f ? 0 : 1)); } rope(m, 3, t, 0, i); }
        if (R > 0.6f) { int S = 32; float w = (0.30f - 0.10f * smooth(t / 8)) * left * (1 - 0.6f * back); for (int k = -1; k <= S + 1; k++) { float a = TAU * k / S, q = 1 + 0.04f * sin(a * 5 + t * 0.4f); to(cos(a) * R * q, G + 0.10f + 0.30f * span(t, 0, 2, 3, 7), sin(a) * R * q, w * (1 + 0.28f * sin(a * 9 + t * 0.5f))); } rope(m, 4, t, 0, 20); }
        // the claws
        float up = span(t, 2.5f, 6, 12, 14), shut = smooth((t - 6.5f) / 3), gone = clamp((t - 12) / 5); if (t > 2.5f && gone < 1) { int from = m.quads(); for (int i = 0; i < 11; i++) { float a = 0.52f + (TAU - 1.04f) * i / 10, h = (1.7f + 0.9f * rnd(i, 41)) * ease((t - 2.5f - rnd(i, 42)) / 3), c = cos(a), d = sin(a), w = 0.21f; if (h < 0.1f) continue; HARD = t > 7; for (int k = 0; k <= 6; k++) { float f = k / 6f, g = f * (0.35f + 1.5f * shut * f), D = r * 0.94f + 0.45f * sin(PI * f) - h * 0.75f * f * f * shut; to(c * D, G + h * sin(f * 1.45f) * (1 - 0.16f * g), d * D, w * (1 - 0.95f * f) + 0.01f); } rope(m, 4, t, HARD ? 1 : 0, i); HARD = false; } melt(m, from, gone); }
        ringDust(m, 0, 0, r * 0.9f, t - 2, 10, 10, 44); beads(m, 0, G + 0.3f, 0, t, 14, 10, r * 0.9f, 1.1f, 0.12f, 46);
        // what comes home climbs once round him and is gone
        float home = clamp((t - 18) / 6), f2 = clamp((t - 22) / 6); if (home > 0 && f2 < 1) for (int s = 0; s < 2; s++) { for (int k = 0; k <= 10; k++) { float f = mix(f2, home, k / 10f), a = s * PI + f * 5.5f + 0.6f, D = 0.80f - 0.22f * f; to(cos(a) * D, G + 1.25f * f, sin(a) * D, 0.075f * sin(PI * clamp(k / 10f * 0.92f + 0.04f))); } rope(m, 3, t, 0, s + 30); }
    }

    // ------------------------------------------------------------------ Blood Whip
    /** A long lash with weight: liquid by the hand, glass at the end. A wave runs down it and cracks, then it draws back in with what it drank. */
    private static void whip(MagicMesh m, float t, float dur, float len) {
        float reach = ease((t + 0.2f) / 2.8f), back = smooth((t - 9) / 8), wave = 1 - smooth((t - 1) / 4), slack = smooth((t - 3) / 5), L = len * (0.15f + 0.85f * reach) * (1 - 0.88f * back), left = 1 - smooth((t - dur + 3) / 3); int c = 26; if (left <= 0) return; float ex = 0, ey = 0, ez = 0, px = 0, py = 0, pz = 0; int spikes = 0;
        for (int pass = 0; pass < 2; pass++) { for (int k = 0; k <= c; k++) { float f = k / (float) c, x = HX + (L - HX) * f, o = sin(PI * f), y = HY * (1 - f) - 0.05f * f + wave * (1.15f * sin(f * 6.6f - t * 1.9f) * f * (1.2f - f)) + 0.35f * o * (1 - slack) - (0.95f * slack) * o * o * (0.7f + 0.3f * sin(f * 9 + t * 0.4f)) - 0.35f * back * f, z = HZ * (1 - f) + 0.55f * sin(f * 7.5f - t * 1.2f) * f * (1 - f) * 2 * (0.4f + 0.6f * wave + 0.5f * slack); y = Math.max(G + 0.08f, y); float bulge = back > 0 ? 0.045f * Math.max(0, sin(f * 16 + t * 1.7f)) : 0;
                if (pass == 0) to(x, y, z, ((0.082f - 0.022f * f + 0.030f * sin(PI * f)) * (1 + 0.16f * sin(k * 2.2f)) + bulge) * left * (k == c ? 0.2f : 1)); else if (k > 3 && k % 3 == 0) { float a = k * 2.1f, dx = x - px, dy = y - py, dz = z - pz, l = 1 / Math.max(0.01f, (float) Math.sqrt(dx * dx + dy * dy + dz * dz)); spike(m, x, y, z, dx * l * 0.7f, dy * l * 0.7f + sin(a) * 0.8f, dz * l * 0.7f + cos(a) * 0.8f, (0.40f + 0.20f * f) * left * (1 - back), 0.055f, k); } px = x; py = y; pz = z; if (k == c - 1) { ex = x; ey = y; ez = z; } } if (pass == 0) rope(m, 5, t, 0.15f, 1); }
        float l = 1 / Math.max(0.01f, (float) Math.sqrt((px - ex) * (px - ex) + (py - ey) * (py - ey) + (pz - ez) * (pz - ez))), dx = (px - ex) * l, dy = (py - ey) * l, dz = (pz - ez) * l, big = left * (1 - back); spike(m, px - dx * 0.1f, py - dy * 0.1f, pz - dz * 0.1f, dx, dy, dz, 0.95f * big, 0.11f, 1); for (int s = -1; s <= 1; s += 2) spike(m, px, py, pz, dx * 0.5f, dy * 0.5f + 0.5f, dz * 0.5f + s * 0.8f, 0.50f * big, 0.07f, 2 + s);
        // the crack: a thin red fan torn off the wave
        if (t > 1.2f && t < 7) { float q = (t - 1.2f) / 5.8f; for (int k = 0; k <= 8; k++) { float f = k / 8f, x = L * mix(0.45f, 0.97f, f), y = 0.55f * sin(PI * f) * (1 - q) - 0.1f - 0.9f * q * q; for (int i = 0; i <= 2; i++) thin(m, x - 0.3f * (2 - i) * (1 - f), y + 0.55f * (2 - i) * sin(PI * clamp(f + 0.05f)) * (1 - q), 0.25f * sin(f * 5) + 0.18f * (2 - i), f, i / 2f, WHITE); } m.net(KIT, false, 3); }
        if (t > 2.4f) { ringDust(m, len * 0.93f, 0, 0.8f, t - 2.4f, 9, 5, 54); splinters(m, len * 0.93f, 0, 0, t - 2.4f, 13, 5, 1.5f, 0.32f, 56); }
    }
    /** Only for his own eyes: two thin streams stand at the left and right edge of the view and reach for the hands. */
    private static void cuffs(MagicMesh m, float k, float t) { if (k <= 0.02f || !own(m, 0, 0)) return; for (int s = -1; s <= 1; s += 2) { for (int j = 0; j <= 7; j++) { float f = j / 7f; to(1.10f, EY - 0.54f + 0.52f * k * f, s * (0.75f - 0.09f * f * f + 0.025f * sin(f * 6 - t * 0.25f)), (j == 7 ? 0.004f : 0.060f - 0.040f * f + 0.010f * sin(f * 9 - t * 0.7f) + (j == 6 ? 0.012f : 0)) * k); } rope(m, 4, t, 0, 970 + s); float q = frac(t * 0.08f + 0.4f * s); bead(m, 1.10f, EY - 0.02f - 0.5f * q * q, s * (0.66f + 0.02f * q), 0.016f * k); } }

    // ------------------------------------------------------------------ Herd of Red Beasts
    private static final PaintFigure[] HOUND = {new PaintFigure("blood_hound0", KIT), new PaintFigure("blood_hound1", KIT), new PaintFigure("blood_hound2", KIT)};
    private static final int[] KIND = {0, 1, 2, 0, 1}; private static final float[] BIG = {0.074f, 0.080f, 0.078f, 0.060f, 0.062f};
    private static float rx, rz;
    /** Where beast {@code i} is at {@code t}: each has its own winding round through the circle, two run against the others; at the end all of them turn in to the middle. */
    private static void run(int i, float t, float dur, float r) { float way = i == 1 || i == 3 ? -1 : 1, a = TAU * i / 5 + 0.4f + way * t * 0.60f / (r * 0.62f), home = smooth((t - dur + 16) / 11), R = r * (0.62f + 0.27f * sin(a * 2.4f + i * 1.9f)) * (1 - 0.90f * home); rx = cos(a) * R; rz = sin(a) * R; }
    /** Five low beasts of the big one's family leap out of the puddle one after another and hunt through the circle; no two are alike. */
    private static void herd(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 5) / 5), end = clamp((t - dur + 9) / 8); pool(m, 0, 0, (r * 0.30f * ease((t + 1) / 6) + 0.8f * end) * left, 0.14f * left, t, 5, 1.2f); crown(m, 0, 0, r * 0.26f, 1.8f, t, 11, 7, 120);
        for (int i = 0; i < 5; i++) {
            float e = t - 1.4f * i, up = ease(e / 4), size = BIG[i], beat = e * 0.72f + i; if (e <= 0) continue; run(i, t + 0.4f, dur, r); float x1 = rx, z1 = rz; run(i, t - 0.4f, dur, r); float dx = x1 - rx, dz = z1 - rz, l = 1 / Math.max(1e-3f, (float) Math.sqrt(dx * dx + dz * dz)); dx *= l; dz *= l; run(i, t, dur, r); float x = rx, z = rz;
            // the track: a dark wet line that dries behind it
            for (int k = 0; k <= 7; k++) { float f = k / 7f, b = Math.max(1.4f * i, t - 9 * (1 - f)); run(i, b, dur, r); float X = rx, Z = rz; run(i, b - 0.3f, dur, r); float ex = X - rx, ez = Z - rz, q = 1 / Math.max(1e-3f, (float) Math.sqrt(ex * ex + ez * ez)), w = 0.20f * f * left * (1 + 0.4f * sin(b * 1.9f)); m.node(X - ez * q * w, G + 0.012f, Z + ex * q * w, WU, WV, INK); m.node(X + ez * q * w, G + 0.012f, Z - ex * q * w, WU, WV, 0xFF4A0A16); } m.net(KIT, false, 2);
            float hop = 0.30f * Math.max(0, sin(beat)) + 1.1f * sin(PI * clamp(e / 7)) * (1 - 0.5f * end), pitch = -0.13f * cos(beat) - 0.5f * span(e, 0, 1, 3, 6) + 0.35f * span(e, 4, 6, 7, 9), snap = span(t % 10, 7, 9, 9.3f, 10) + span(t % 10, -1, -0.5f, 0, 1.2f), c = cos(pitch), s = sin(pitch), y = G + mix(-1.5f, hop, up); int from = m.quads();
            PaintFigure.rest(); PaintFigure.bend(1, -0.10f - 0.5f * pitch + 0.12f * sin(beat + 1), 0.15f * sin(t * 0.19f + i), 0); PaintFigure.bend(2, 0.08f + 0.32f * snap, 0, 0); float f0 = 0.85f * sin(beat + 0.5f), b0 = 0.85f * sin(beat + 2.7f); PaintFigure.bend(3, f0, 0, 0); PaintFigure.bend(4, 0.85f * sin(beat + 0.05f), 0, 0); PaintFigure.bend(5, b0, 0, 0); PaintFigure.bend(6, 0.85f * sin(beat + 2.25f), 0, 0); PaintFigure.bend(7, 0.25f * sin(beat - 1), 0.3f * sin(t * 0.3f + i), 0);
            // front F = (dx c, -s.., dz c), up U; X = U x F
            float Yx = dx * s, Yy = c, Yz = dz * s; place(m, HOUND[KIND[i]], x, y, z, dz, 0, -dx, Yx, Yy, Yz, size, 1, 1);
            float low = clamp((G + 0.02f - y) / 1.5f); if (low > 0) for (int p = from * 12 + 1; p < m.quads() * 12; p += 3) m.pos[p] = Math.max(m.pos[p], G + 0.01f);
            melt(m, from, end); if (e < 9) crown(m, x, z, 0.7f, 1.1f, e, 8, 4, 124 + i);
            for (int k = 0; k < 3; k++) { float q = frac(t * 0.13f + k / 3f); run(i, t - 6 * q, dur, r); if (e > 6 * q + 2 && end < 0.2f) bead(m, rx + 0.3f * (rnd(k + i, 130) - 0.5f), G + 0.75f + 0.5f * q - 1.2f * q * q, rz + 0.3f * (rnd(k + i, 131) - 0.5f), 0.075f * (1 - q)); }
        }
        if (end > 0.3f) { crown(m, 0, 0, 1.6f, 2.0f, (end - 0.3f) * 11, 8, 8, 135); beads(m, 0, G + 0.6f, 0, (end - 0.3f) * 11, 8, 12, 3, 1.2f, 0.14f, 137); }
    }

    // ------------------------------------------------------------------ Blood Spikes
    /** A wet seam races along the ground; out of it great hooked spikes of blood glass shoot up one behind the other, each taller than the last. */
    private static void spikes(MagicMesh m, float t, float dur, float len) {
        G = 0.03f; float run = clamp((t + 0.5f) / 2.2f), end = clamp((t - 14) / 9), left = 1 - smooth((t - dur + 6) / 6); int from = m.quads();
        for (int k = 0; k <= 14; k++) { float f = k / 14f * run; to(0.5f + (len - 0.4f) * f, G + 0.03f, 0.16f * sin(f * 11), 0.20f * left * (1 - 0.6f * f) * (k == 14 ? 0.1f : 1)); } rope(m, 4, t, 0, 1);
        for (int i = 0; i < 8; i++) { float f = i / 7f, x = 1.1f + (len - 1.5f) * f, e = t - 2.1f * f, h = (0.95f + 1.75f * f) * out(e), z = (i % 2 == 0 ? 0.26f : -0.26f) * (1 - 0.5f * f), side = (i % 2 == 0 ? 1 : -1) * 0.28f; if (h < 0.06f) continue;
            HARD = true; for (int k = 0; k <= 5; k++) { float q = k / 5f; to(x + h * (0.18f * q + 0.42f * q * q), G - 0.1f + h * q, z + side * h * q * (0.5f + 0.5f * q), (0.13f + 0.10f * h) * (1 - q) * (1 - 0.18f * (k % 2)) + 0.004f); } rope(m, 4, t, 1, i); HARD = false;
            for (int k = 0; k < 3; k++) { float a = TAU * k / 3 + i, l = h * (0.34f + 0.20f * rnd(i * 3 + k, 151)); spike(m, x + 0.16f * cos(a), G - 0.04f, z + 0.16f * sin(a), 0.35f + 0.6f * cos(a), 0.9f, 0.8f * sin(a), l, 0.05f + 0.06f * l, k + i); }
            if (e > 0 && e < 8) for (int k = 0; k < 2; k++) { float a = i * 2.1f + PI * k; bead(m, x + cos(a) * 0.12f * e, G + 0.30f * e - 0.048f * e * e, z + sin(a) * 0.12f * e, 0.085f * (1 - e / 8)); } if (i % 2 == 1) ringDust(m, x, z, 0.8f, e, 9, 4, 153 + i); }
        melt(m, from, end); for (int i = 3; i < 8; i += 2) splinters(m, 1.1f + (len - 1.5f) * i / 7f, 0.8f + 0.12f * i, 0, t - 14, 10, 4, 1.3f, 0.36f, 157 + i);
        
    }

    // ------------------------------------------------------------------ Jets of Blood
    /** Two thick streams under pressure out of the palms. They wind round each other, throb, and break into a great flower at the end of the lane. */
    private static void jets(MagicMesh m, float t, float dur, float len) {
        float head = clamp((t + 0.35f) / 2.1f), tail = smooth((t - 10) / 5) * 1.0f; int c = 24; boolean mine = own(m, 0, 0);
        if (tail < 0.98f) for (int s = -1; s <= 1; s += 2) { for (int k = 0; k <= c; k++) { float f = mix(tail, head, k / (float) c), wind = s * PI / 2 + f * 9 - t * 0.8f, R = 0.17f * smooth(f * 2), in = (float) Math.pow(f, 0.75), w = (0.10f + 0.15f * smooth(f * 1.6f)) * (mine ? 0.55f + 0.45f * f : 1) * (1 + 0.13f * sin(f * 23 - t * 3.1f) + 0.09f * sin(f * 41 - t * 5.3f + s)); to(mix(0.75f, len, f), mix(mine ? -0.52f : -0.40f, -0.15f, in) + cos(wind) * R, mix(s * (mine ? 0.62f : 0.46f), 0, in) + sin(wind) * R, w * (k == c && head < 1 ? 0.5f : k == 0 && tail > 0 ? 0.1f : 1) * smooth((t + 1) / 1.5f)); } rope(m, 6, t * 3, 0, s + 3); }
        // thin skins torn off the sides of the streams
        if (t > 0.6f && t < 13) for (int s = -1; s <= 1; s += 2) { for (int k = 0; k <= 9; k++) { float f = mix(Math.max(tail, 0.40f), head * 0.95f, k / 9f), a = s * 1.1f + f * 9 - t * 0.8f, w = 0.42f * sin(PI * clamp(k / 9f * 0.95f + 0.03f)) * (1 - tail); for (int i = 0; i <= 2; i++) { float q = 0.30f + w * (2 - i) / 2; thin(m, mix(0.75f, len, f) - 0.5f * w * (2 - i), -0.05f + cos(a + 0.35f * (2 - i)) * q, sin(a + 0.35f * (2 - i)) * q, k / 9f * 2 % 1.0001f, i / 2f, WHITE); } } m.net(KIT, false, 3); }
        // the kick at the palms
        float o = t / 6; if (o < 1) for (int s = -1; s <= 1; s += 2) { float R = 0.12f + 0.13f * ease(o); for (int j = -1; j <= 10; j++) { float a = TAU * j / 10; to(0.95f + 0.35f * ease(o), -0.40f + sin(a) * R, s * (mine ? 0.62f : 0.46f) + cos(a) * R, 0.045f * (1 - o)); } rope(m, 2, t, 0, 4); }
        // the flower at the end: heavy arms thrown back and out, they fall and splash
        float hit = t - 1.9f, open = ease(hit / 3) * (1 - smooth((t - 13) / 5)); if (hit > 0 && open > 0.03f) for (int i = 0; i < 10; i++) { float a = TAU * (i + 0.4f * rnd(i, 161)) / 10, l = (0.9f + 0.7f * rnd(i, 162)) * open * (1 + 0.10f * sin(t * 1.9f + i * 2)); for (int k = 0; k <= 5; k++) { float f = k / 5f; to(len - 0.1f - 1.25f * l * f * f, -0.10f + sin(a) * (sin(a) < 0 ? 0.55f : 1) * l * f - 0.12f * f * f * l, cos(a) * l * f, (0.17f - 0.13f * f + (k == 4 ? 0.05f : 0)) * open * (k == 5 ? 0.15f : 1)); } rope(m, 3, t * 2, 0, i); }
        for (int i = 0, k = m.some(22, 10); i < k; i++) { float q = (frac(t * 0.10f + rnd(i, 164))), b = t - q * 10; if (b < 1.9f || b > 13) continue; float a = i * 2.4f, d = 0.5f + (0.7f + 1.8f * rnd(i, 165)) * q; float y = -0.05f + (0.9f + 1.2f * rnd(i, 166)) * 2 * q * (1 - q) + (G + 0.05f) * q * q; drop(m, len - 0.3f - 1.0f * q * rnd(i, 167), y, cos(a) * d, -0.05f, 0.12f - 0.30f * q, cos(a) * 0.12f, 0.075f); }
        pool(m, len - 1.4f, 0, 1.0f * ease((t - 3) / 8) * (1 - smooth((t - dur + 5) / 5)), 0.10f, t, 7, 1.6f); ringDust(m, len, 0, 1.2f, hit, 10, 6, 168);
    }

    // ------------------------------------------------------------------ Crimson Thorn Sigil
    /** Blood draws a sigil on the ground by itself: a rim, an inner ring, six hooks between them. Every ten ticks thorns tear up along another of its lines and sink back into it. */
    private static void sigil(MagicMesh m, float t, float dur, float r) {
        float draw = clamp((t + 0.8f) / 5), back = smooth((t - dur + 9) / 9), R = r * 0.94f * (1 - back), pulse = 1 + 0.45f * span(t % 10, -1, 0, 1, 5) + 0.3f * span(t % 10, 8, 10, 11, 12), w = 0.13f * pulse * (1 - smooth((t - dur + 3) / 3)), turn = 1.6f * back;
        if (R > 0.15f) { int S = 30, S2 = 16; for (int k = 0; k <= S + 1; k++) { float a = TAU * Math.min(k, S * draw * 1.05f) / S + turn; to(cos(a) * R, G + 0.05f, sin(a) * R, w * (1 + 0.35f * sin(a * 9 - t * 0.3f))); } rope(m, 3, t, 0, 1); for (int k = 0; k <= S2 + 1; k++) { float a = -TAU * Math.min(k, S2 * draw * 1.07f) / S2 + turn; to(cos(a) * R * 0.44f, G + 0.05f, sin(a) * R * 0.44f, w * 0.9f); } rope(m, 3, t, 0, 2);
            for (int i = 0; i < 6; i++) { float g = clamp(draw * 1.5f - 0.5f); if (g < 0.05f) break; for (int k = 0; k <= 7; k++) { float f = k / 7f * g, a = TAU * i / 6 + 1.15f * sin(f * 2.2f) * f + turn, d = R * mix(0.44f, 1.12f, f); to(cos(a) * d, G + 0.05f, sin(a) * d, w * (1.25f - 1.15f * f)); } rope(m, 3, t, 0, i + 3); to(cos(TAU * (i + 0.5f) / 6 + turn) * R * 0.44f, G + 0.05f, sin(TAU * (i + 0.5f) / 6 + turn) * R * 0.44f, w); to(cos(TAU * (i + 0.5f) / 6 + turn) * R * 0.25f, G + 0.05f, sin(TAU * (i + 0.5f) / 6 + turn) * R * 0.25f, w * 0.7f); to(cos(TAU * (i + 0.8f) / 6 + turn) * R * 0.10f, G + 0.05f, sin(TAU * (i + 0.8f) / 6 + turn) * R * 0.10f, 0.01f); rope(m, 3, t, 0, i); } }
        for (int v = 0; v * 10 < dur - 6; v++) { float e = t - 10 * v + (v == 0 ? -1.2f : 0.8f); if (e <= 0 || e > 12) continue; float gone = clamp((e - 6) / 5); int line = v % 3, from = m.quads(), n1 = line == 0 ? 9 : line == 1 ? 8 : 5; float at = line == 0 ? 0.94f : line == 1 ? 0.62f : 0.30f;
            for (int i = 0; i < n1; i++) { float a = TAU * (i + 0.5f * line) / n1 + 0.5f * v, h = (line == 2 ? 2.3f : line == 1 ? 1.7f : 1.9f) * (0.75f + 0.45f * rnd(i + 7 * v, 171)) * out(e - 0.5f * rnd(i, 172)), c = cos(a), s = sin(a), lean = line == 0 ? -0.55f : 0.35f; if (h < 0.06f) continue; HARD = true; for (int k = 0; k <= 5; k++) { float q = k / 5f, d = r * at + lean * h * q * q, b = 0.18f * h * q * q; to(c * d - s * b, G - 0.08f + h * q, s * d + c * b, (0.085f + 0.065f * h) * (1 - q) + 0.004f); } rope(m, 3, t, 1, i); HARD = false; spike(m, c * r * at, G, s * r * at, c * lean * -1.2f - s * 0.5f, 0.8f, s * lean * -1.2f + c * 0.5f, h * 0.42f, 0.07f, i); }
            melt(m, from, gone); ringDust(m, 0, 0, r * at, e, 9, 6, 174 + v); beads(m, 0, G + 0.25f, 0, e, 10, 7, r * at * 1.1f, 0.9f, 0.11f, 176 + v); }
    }

    // ------------------------------------------------------------------ Hemorrhage
    /** The ground turns to blood and pulls to the middle; from outside dark sheets stand up, lean in and press everything together, then fall over it and are drunk by the ground. */
    private static void press(MagicMesh m, float t, float dur, float r) {
        float up = ease((t + 0.6f) / 4), in = smooth((t - 1.5f) / 12), fall = smooth((t - 17) / 7), left = 1 - smooth((t - dur + 7) / 7), D = r * mix(1.0f, 0.36f, in) * (1 - 0.45f * fall);
        pool(m, 0, 0, r * (0.35f + 0.60f * up) * (1 - 0.35f * in) * left, 0.10f * left, t * 1.6f, 13, 2.2f);
        // the pull: thick streams that run inward over the ground, knots travel along them
        for (int i = 0; i < 9; i++) { float a0 = TAU * (i + 0.3f * rnd(i, 181)) / 9, far = r * mix(1.08f, 0.45f, smooth((t - 6) / 14)); if (far * left < 0.3f) continue; for (int k = 0; k <= 8; k++) { float f = k / 8f, a = a0 + 0.9f * (1 - f) * (1 - f) + 0.02f * t, d = mix(0.25f, far, f) * left; to(cos(a) * d, G + 0.07f, sin(a) * d, (0.20f - 0.10f * f) * (k == 8 ? 0.05f : 1) * up * left * (1 + 0.45f * sin(f * 12 + t * 1.25f + i))); } rope(m, 3, t, 0, i); }
        int from = m.quads(); float H = (2.5f + 0.35f * sin(t * 0.8f) * in) * up;
        for (int i = 0; i < 7; i++) { float a = TAU * (i + 0.5f) / 7 + 0.35f * in, h = H * (0.82f + 0.32f * rnd(i, 182)) * (i == 3 ? 0.55f : 1), half = Math.min(0.40f, 1.9f / Math.max(1, D)); for (int part = 0; part < 2; part++) { int J = part == 0 ? 5 : 2; for (int j = 0; j <= J; j++) { float f = part == 0 ? 0.86f * j / 5f : 0.80f + 0.34f * j / 2f; for (int k = 0; k <= 5; k++) { float q = k / 5f * 2 - 1, b = a + q * half * (1 - 0.30f * f * f), wave = 0.14f * sin(q * 5 + t * 0.35f + i * 2) * f, d = D + 0.42f * sin(PI * Math.min(1, f)) - (0.35f + 1.05f * in) * f * f * 1.25f + wave + (q * q) * -0.22f, y = G + h * f * (1 - 0.16f * f * in) * (1 - 0.10f * q * q); d = Math.max(0.10f, d - 0.7f * fall * f); float c = cos(b), s = sin(b); if (part == 1) { thin(m, c * d, y, s * d, k / 5f, 1 - j / 2f, WHITE); continue; } float sl = 0.9f * cos(PI * f) - 0.5f; mirror(m, c * d, y, s * d, c * 0.86f, -sl * 0.5f, s * 0.86f, 0.16f * sin(f * 9 - t * 0.6f + q * 2)); m.node(c * d, y, s * d, U, W, SHADE); } } m.net(KIT, false, 6); } }
        melt(m, from, clamp((t - 17) / 12)); ringDust(m, 0, 0, r, t, 10, 9, 184); if (t > 20) { crown(m, 0, 0, 1.3f, 1.3f, t - 20, 10, 8, 186); beads(m, 0, G + 0.6f, 0, t - 20, 11, 10, 2.2f, 1, 0.13f, 188); }
    }

    // ------------------------------------------------------------------ Blood Surge
    /** He rides a breaker of his own blood: it stands up behind him on both sides, carries him over the ground and breaks past him where he stops. {@code len} = the way he went; he stands at its end. */
    private static void surge(MagicMesh m, float t, float dur, float len) {
        G = -1; float head = len * clamp((t + 0.6f) / 1.6f) + 2.7f * ease((t - 0.6f) / 3.5f), tail = (len - 0.8f) * smooth((t - 2.5f) / 8), high = 1.55f * ease((t + 0.8f) / 1.6f), end = clamp((t - 7) / 9), left = 1 - smooth((t - dur + 5) / 5); int from = m.quads();
        for (int s = -1; s <= 1; s += 2) { for (int part = 0; part < 2; part++) { int J = part == 0 ? 4 : 2; for (int j = 0; j <= J; j++) { float q = part == 0 ? 0.88f * j / 4f : 0.80f + 0.32f * j / 2f; for (int k = 0; k <= 12; k++) { float f = k / 12f, x = mix(tail, head, f) - 0.55f * q * q, h = high * (0.25f + 0.75f * (float) Math.pow(sin(PI * clamp(0.08f + 0.60f * f)), 0.8)) * (1 + 0.16f * sin(f * 13 - t * 1.4f)), z = s * (0.50f + 0.62f * q * q + 0.35f * smooth((f - 0.75f) * 4) + 0.10f * sin(f * 9 + t)); if (part == 1) { thin(m, x, G + h * q, z + s * 0.10f * j, f * 2 % 1.0001f, 1 - j / 2f, WHITE); continue; } mirror(m, x, G + h * q, z, -0.12f, 0.35f + 0.3f * q, -s * 0.85f, 0.16f * sin(f * 14 - t * 1.6f + q * 3)); m.node(x, G + h * q, z, U, W, WHITE); } } m.net(KIT, false, 13); }
            for (int k = 0; k <= 10; k++) { float f = k / 10f; to(mix(tail, head + 0.3f, f), G + 0.12f, s * (0.42f + 0.10f * sin(f * 9 - t)), 0.24f * (0.4f + 0.6f * f) * left * (k == 10 ? 0.2f : 1)); } rope(m, 4, t * 2, 0, s + 4); }
        melt(m, from, end); boolean mine = own(m, len, 0); if (t > 1 && !mine) { crown(m, len + 0.9f, 0, 1.2f, 1.5f, t - 1, 11, 8, 191); beads(m, len + 0.8f, G + 0.5f, 0, t - 1, 14, 14, 2.6f, 1.1f, 0.14f, 193); } pool(m, len, 0, 1.15f * ease((t - 1) / 4) * left, 0.12f, t, 8, 1.6f);
        for (int i = 0; i < 8; i++) { float at = i / 7f, e = t - 1.2f * at; if (e > 0 && e < 9) dust(m, len * at, G + 0.2f + 0.06f * e, (i % 2 == 0 ? 1 : -1) * (0.9f + 0.10f * e), 0.30f + 0.05f * e, i, 0.6f * (1 - e / 9)); }
    }

    // ------------------------------------------------------------------ Blood Frenzy
    /** One claw of set blood over a hand: at x y z, the fingers along d. */
    private static void claw(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, int s, float size) { float l = 1 / (float) Math.sqrt(dx * dx + dy * dy + dz * dz); dx *= l; dy *= l; dz *= l; float px = 0.75f, py = -0.45f, pz = -s * 0.55f, k = px * dx + py * dy + pz * dz; px -= dx * k; py -= dy * k; pz -= dz * k; l = 1 / (float) Math.sqrt(px * px + py * py + pz * pz); px *= l; py *= l; pz *= l; place(m, HAND, x, y, z, dy * pz - dz * py, dz * px - dx * pz, dx * py - dy * px, dx, dy, dz, size, 1, s > 0 ? -1 : 1); }
    /** His own magic runs hot. Nothing is worn: veins stand up out of the ground round him and sway like weed in a stream, two ribbons float round his hands and end in sparks, red motes rise; every second it beats once and the roots under him leap outwards. */
    private static void frenzy(MagicMesh m, float t, float dur) {
        G = -1; float set = ease((t - 2) / 7), left = 1 - smooth((t - dur + 8) / 8), k0 = set * left, b = t < 10 ? 0 : span(t % 20, 0, 1.2f, 2, 6) + 0.6f * span(t % 20, 5, 6, 7, 11); boolean mine = own(m, 0, 0) && m.eye(1) > 0;
        pool(m, 0, 0, (0.95f * ease(t / 3) * (1 - 0.30f * smooth((t - 9) / 6)) + 0.4f * span(t, dur - 11, dur - 7, dur - 5, dur)) * left, 0.08f, t, 3, 1.4f); roots(m, 0, 0, 0.72f * left, 0.65f + 0.75f * b, k0, 7); motes(m, 0, G + 0.1f, 0, 1.1f, 2.4f, t, 14, 0.10f, 860, k0);
        if (mine) { float ex = m.eye(0) + 1.25f, ey = m.eye(1) - 0.74f, ez = m.eye(2); for (int i = 0; i < 5; i++) { float s = (i - 2) / 2f; ends(ex, ey - 0.35f, ez + s * 0.55f, ex + 0.1f, ey + (0.16f + 0.12f * Math.abs(s)) * (1 + 0.5f * b), ez + s * 1.35f, 0, 0.05f, s * 0.12f); branch(m, clamp(k0 * 1.3f - 0.08f * i), 0.050f + 0.030f * b, 0, 873 + i, 3, 0.22f + 0.10f * b); if (b > 0.05f) glint(m, frac(t % 20 / 8), 0.022f, 873 + i); } return; }      // his own eyes: veins creep in along the lower edge and leap at every beat
        // three thick streams that climb round him, one body with the pool, sagging and pulling long; each ends in a heavy drop that lets go
        for (int i = 0; i < 3; i++) { float a0 = TAU * i / 3 + t * 0.085f, high = (1.25f + 0.16f * sin(t * 0.11f + i * 2) + 0.18f * b) * set; for (int k = 0; k <= 15; k++) { float f = k / 15f, a = a0 + 4.4f * f, D = (0.98f - 0.16f * f + 0.05f * sin(f * 11 - t * 0.3f + i)) * (0.6f + 0.4f * set), w = (0.165f - 0.105f * f + 0.035f * sin(f * 13 - t * 0.55f + i) + (k == 14 ? 0.055f : 0) + 0.03f * b * sin(PI * f)) * k0; to(cos(a) * D, G + 0.03f + high * (float) Math.pow(f, 1.25) - 0.10f * sin(PI * f * 3) * f, sin(a) * D, k == 15 ? 0.01f : w); } rope(m, 5, t, 0, 880 + i); float q = frac(t * 0.05f + i / 3f), a = a0 + 4.4f; bead(m, cos(a) * 0.84f, G + high * (1 - q * q), sin(a) * 0.84f, 0.065f * k0 * Math.min(1, (1 - q) * 6)); }
        for (int i = 0; i < 4; i++) { float a = TAU * i / 4 + 0.6f, h = 0.7f + 0.3f * rnd(i, 881); ends(cos(a) * 1.15f, G, sin(a) * 1.15f, cos(a + 0.5f) * 1.25f, G + h * (1 + 0.2f * b), sin(a + 0.5f) * 1.25f, cos(a) * 0.15f, 0, sin(a) * 0.15f); branch(m, clamp(set * 1.4f - 0.05f * i) * left, 0.045f + 0.020f * b, 0, 882 + i, 3, 0.30f); glint(m, (t % 20 - 0.3f * (i % 3)) / 7 * (t > 10 ? 1 : 0), 0.022f * left, 882 + i); }
        // two ribbons that circle the hands without touching them
        for (int s = -1; s <= 1; s += 2) { for (int k = 0; k <= 13; k++) { float f = k / 13f, a = f * 6.6f + t * 0.24f * s + s, r = (0.30f + 0.10f * sin(f * 9 + t * 0.2f)) * set; to(0.27f + cos(a) * r, 0.05f - 0.55f * f + 0.10f * sin(t * 0.15f + f * 4), s * 0.60f + sin(a) * r, 0.050f * sin(PI * clamp(f * 0.94f + 0.03f)) * k0 * (1 + 0.4f * b)); } rope(m, 3, t, 0, 890 + s); mote(m, 0.30f, -0.12f, s * 0.62f, 0.16f * k0 * b); }
        if (t > 20 && left > 0.9f) { float e = t % 20; crown(m, 0, 0, 0.80f, 0.45f, e, 9, 7, 201); ringDust(m, 0, 0, 0.9f, e, 9, 4, 203); }
        if (t > dur - 10) beads(m, 0, 0.5f, 0, t - dur + 10, 10, 10, 1.3f, 0.5f, 0.09f, 890);
    }

    // ------------------------------------------------------------------ Sanguine Eruption
    /** The ground is struck and the blood in it stands up as one wide low crown of splashes: rings of tongues bent outwards, no two alike in height; it sets hard at its highest and breaks. */
    private static void eruption(MagicMesh m, float t, float dur, float r) {
        float end = clamp((t - 12) / 11), left = 1 - smooth((t - dur + 8) / 8), set = smooth((t - 4.5f) / 2); int S = m.some(20, 12), from; boolean hard = t > 6;
        pool(m, 0, 0, r * (0.30f + 0.65f * ease(t / 6)) * left, 0.18f * left, t, 15, 2 - 1.2f * set); from = m.quads(); HARD = hard;
        // the torn wall of the crater, leaning out
        float open = ease((t + 0.4f) / 4.5f); for (int i = 0; i <= 3; i++) for (int k = 0; k <= S; k++) { float f = i / 3f, a = TAU * (k % S) / S, lip = 0.55f + 0.45f * sin(a * 3 + 1) * sin(a * 5 + 2), c = cos(a), s = sin(a), d = r * (0.20f + 0.22f * open) + 1.1f * f * f * open; float y = G + (0.9f + 1.0f * lip) * f * open; mirror(m, c * d, y, s * d, c * 0.75f, 0.6f, s * 0.75f, 0.14f * sin(a * 6 + f * 5 - (hard ? 6 : t) * 1.4f)); m.node(c * d, y, s * d, U, W, WHITE); } m.net(KIT, false, S + 1);
        for (int i = 0; i < 22; i++) { int ring = i < 5 ? 0 : i < 13 ? 1 : 2, n = ring == 0 ? 5 : ring == 1 ? 8 : 9; float a = TAU * (i + 0.55f * rnd(i, 211)) / n + ring, g = ease((t + 0.3f - 0.7f * ring - 0.6f * rnd(i, 212)) / 3.2f), h = (ring == 0 ? 3.0f : ring == 1 ? 2.5f : 1.5f) * (0.60f + 0.75f * rnd(i, 213)) * g, lean = (ring == 0 ? 0.45f : 0.95f) * h, d0 = r * (ring == 0 ? 0.10f : ring == 1 ? 0.30f : 0.44f), c = cos(a), s = sin(a); if (g < 0.03f) continue;
            for (int k = 0; k <= 5; k++) { float f = k / 5f; to(c * (d0 + lean * f * f), G - 0.1f + h * (1.45f * f - 0.45f * f * f), s * (d0 + lean * f * f), (0.44f - 0.09f * ring) * (float) Math.pow(1 - f, 0.8) + 0.012f + (!hard && k == 4 ? 0.07f : 0)); } rope(m, 5, t, hard ? 1 : 0, i); }
        HARD = false; melt(m, from, end);
        beads(m, 0, G + 1, 0, t, 18, 18, r, 2.2f, 0.17f, 218); ringDust(m, 0, 0, r * 0.95f, t, 12, 12, 220); scar(m, 0, 0, r, t, left, 222);
        if (t > 11) { splinters(m, 0, 2.2f, 0, t - 11, 16, 18, r * 0.95f, 0.75f, 224); splinters(m, 0, 1.2f, 0, t - 12, 14, 10, r * 0.6f, 0.55f, 228); } if (t > 17) crown(m, 0, 0, r * 0.5f, 1.0f, t - 17, 10, 8, 231);
    }

    // ------------------------------------------------------------------ Crimson Sea Reaping
    private static final int WIND = 170;
    private static float level, wall, crest;
    /** Height of the sea over the ground at the share f of its radius, seen from the way a. */
    private static float sea(float f, float a, float R, float t, float e) {
        float w = 0.09f * sin(f * R * 1.3f - t * 0.24f + 2 * sin(a * 2)) + 0.07f * sin(a * 5 + t * 0.11f + f * R * 0.7f), near = smooth((f * R - 0.9f) / 2.2f), y = level * near + w * near * Math.min(1, level * 4);
        if (e < 0) y += wall * smooth((f - 0.70f) / 0.26f) * (0.80f + 0.20f * sin(a * 6 + t * 0.08f)); else for (int g = 0; g < 3; g++) { float q = e - 10 * g; if (q < 0 || q > 22) continue; float c = 1 - 0.90f * q / 22, d = (f - c) / 0.10f; y += (g == 0 ? wall : 1.6f - 0.3f * g) * (float) Math.exp(-d * d) * smooth((c - 0.28f) / 0.6f) * (g == 0 ? 1 : smooth(q / 3)); } return y;
    }
    /** A sea of blood spreads from his feet, its rim rises to a wall, three arms with scythes stand up out of it. At the release each in turn reaps through the whole field while the wall runs home; then the ground drinks the sea. */
    private static void reaping(MagicMesh m, float t, float dur, float r) {
        float e = t - WIND, drain = smooth((e - 34) / 44), R = r * smooth(t / 85) * (1 - 0.96f * smooth((e - 46) / 42)); level = 0.34f * smooth(t / 60) * (1 - 0.8f * drain); wall = 2.9f * smooth((t - 60) / 95); if (R < 0.3f || t >= dur) return;
        int S = m.some(30, 16), N = m.some(13, 11); for (int i = 0; i <= N; i++) { float f = i == 0 ? 0.03f : i == N ? 1.012f : (float) Math.pow(i / (N - 1f), 0.85); for (int k = 0; k <= S; k++) { float a = TAU * (k % S) / S, out = 1 + 0.05f * sin(a * 3 + 1) + 0.03f * sin(a * 7 + 2 + t * 0.03f), d = f * R * out, c = cos(a), s = sin(a), sw = a + 0.9f * drain * (1 - f), x = c * d, z = s * d; if (i == N) { mirror(m, x, G + 0.02f, z, c * 0.95f, 0.30f, s * 0.95f, 0.10f * sin(a * 5 + t * 0.07f)); m.node(x, G + 0.01f, z, U, W, SHADE); continue; } float y = i == N - 1 && e >= 0 ? mix(0.93f * sea(f, sw, R, t, e), 0.04f, smooth((e - 1) / 4)) : sea(f, sw, R, t, e), sl = (sea(Math.min(1, f + 0.03f), sw, R, t, e) - sea(f - 0.03f, sw, R, t, e)) / (0.06f * R); if (i == N - 1 && e < 0) y *= 0.93f; float l = 1 / (float) Math.sqrt(1 + sl * sl); mirror(m, x, G + 0.02f + y, z, -c * sl * l, l, -s * sl * l, 0.13f * sin(x * 0.9f + 1.6f * sin(z * 0.6f + t * 0.05f) + t * 0.09f)); m.node(x, G + 0.02f + y, z, U, W, i < N - 2 ? SHADE : WHITE); } } m.net(KIT, false, S + 1); for (int j = 0; j < 2; j++) for (int k = 0; k <= S; k++) { float a = TAU * (k % S) / S, d = R * (1.008f + 0.02f * j) * (1 + 0.05f * sin(a * 3 + 1) + 0.03f * sin(a * 7 + 2 + t * 0.03f)); m.node(cos(a) * d, G + 0.012f, sin(a) * d, WU, WV, INK); } m.net(KIT, false, S + 1);
        // the torn thin edge of the wall, light behind it
        for (int g = 0; g < (e < 0 ? 1 : 3); g++) { float q = e - 10 * g, c = e < 0 ? 0.97f : 1 - 0.90f * q / 22, h = e < 0 ? wall / 2.9f : q < 0 || q > 20 ? 0 : (g == 0 ? 1 : 0.6f) * smooth((c - 0.22f) / 0.5f); if (h < 0.08f) continue; for (int j = 0; j <= 2; j++) for (int k = 0; k <= S; k++) { float a = TAU * (k % S) / S, y = sea(c, a, R, t, e) - 0.45f + 1.05f * h * j / 2f, d = c * R * (1 + 0.05f * sin(a * 3 + 1) + 0.03f * sin(a * 7 + 2 + t * 0.03f)) - 0.55f * h * j * j / 4f; thin(m, cos(a) * d, G + y, sin(a) * d, k % 2, 1 - j / 2f, WHITE); } m.net(KIT, false, S + 1); }
        for (int k = 0; k < 3; k++) reaper(m, t - 78 - 16 * k, e - 10 * k, e, TAU * (k + 0.5f) / 3, r, k);
        if (e < 0) for (int i = 0, k = m.some(24, 12); i < k; i++) { float q = frac(t * 0.018f + rnd(i, 241)), a = i * 2.4f, d = R * (0.25f + 0.65f * rnd(i, 242)); bead(m, cos(a) * d, G + 0.2f + 3.6f * q, sin(a) * d, 0.15f * smooth(t / 60) * sin(PI * q)); }
        else { for (int g = 0; g < 3; g++) { float q = e - 10 * g; if (q > 0) { if (!own(m, 0, 0)) beads(m, 0, G + 1, 0, q, 22, 12, r * 0.85f, 3, 0.24f, 244 + g); ringDust(m, 0, 0, r, q, 14, 8, 247 + g); } } if (e > 21 && e < 36) crown(m, 0, 0, 3.2f, 2.4f, e - 21, 13, 9, 250); }
        if (own(m, 0, 0)) { EY = 1.55f; cuffs(m, span(t, 20, 60, WIND + 22, WIND + 40) * (1 + 0.3f * span(e, -2, 0, 2, 8)), t); EY = 0; }
    }
    /** One arm out of the sea with a scythe longer than a house is high; {@code up} ticks since it rises, {@code e} ticks since its own stroke. */
    private static void reaper(MagicMesh m, float up, float e, float all, float at, float r, int salt) {
        if (up <= 0) return; float k = smooth(up / 34), end = clamp((all - 30 - 2 * salt) / 16), D = r * 0.50f, x = cos(at) * D, z = sin(at) * D, size = 0.165f, L = 50 * size; if (end >= 1) return; int from = m.quads();
        float q = e < 0 ? 0 : e < 4 ? smooth(e / 4) : 1, back = smooth((e + 14) / 12) * (e < 0 ? 1 : 1 - q), az = at + PI + mix(1.75f, -1.75f, q), el = mix(mix(1.35f, 0.30f, back), 0.02f, Math.min(1, q * 2.2f)) + 0.45f * smooth((e - 5) / 8) + 0.04f * sin(up * 0.12f), hy1 = mix(-6, 3.3f, k) + 0.5f * back - 0.4f * q, ce = cos(el), turnIn = smooth((e + 14) / 12);
        float Yx = cos(az) * ce, Yy = sin(el), Yz = sin(az) * ce, Zx = mix(cos(at), sin(az), turnIn), Zz = mix(sin(at), -cos(az), turnIn), Zy = 0.25f + 0.35f * smooth((e - 5) / 8), d = Zx * Yx + Zy * Yy + Zz * Yz; Zx -= d * Yx; Zy -= d * Yy; Zz -= d * Yz; d = 1 / (float) Math.sqrt(Zx * Zx + Zy * Zy + Zz * Zz); Zx *= d; Zy *= d; Zz *= d;
        place(m, REAPER, x, G + hy1, z, Yy * Zz - Yz * Zy, Yz * Zx - Yx * Zz, Yx * Zy - Yy * Zx, Yx, Yy, Yz, size, 1, 1);
        float bx = x + cos(at) * 1.6f, bz = z + sin(at) * 1.6f, by = G - 1.6f + Math.min(0, hy1 + 1), wx = x - bx, wy = G + hy1 - 0.6f - by, wz = z - bz, l = (float) Math.sqrt(wx * wx + wy * wy + wz * wz); bone(m, FORE, bx, by, bz, x, G + hy1 - 0.6f, z, cos(at), 0.3f, sin(at), l / LOW);
        for (int p = from * 12; p < m.quads() * 12; p += 3) m.pos[p + 1] = Math.max(m.pos[p + 1], G + 0.02f); claw(m, x - Yx * 0.4f, G + hy1 - 0.7f, z - Yz * 0.4f, wx / l * 0.4f + Zx * 0.5f, 0.9f, wz / l * 0.4f + Zz * 0.5f, 1, 0.135f); melt(m, from, end);
        if (hy1 > -1) for (int i = 0; i < 4; i++) { float a = at + TAU * i / 4; to(bx + cos(a) * 1.6f, G + 0.1f, bz + sin(a) * 1.6f, 0.55f * k * (1 - end)); to(bx + cos(a) * 0.9f, G + 0.7f * k, bz + sin(a) * 0.9f, 0.34f * k * (1 - end)); to(mix(bx, x, 0.4f) + cos(a) * 0.45f, G + 1.9f * k * (1 - end), mix(bz, z, 0.4f) + sin(a) * 0.45f, 0.05f); rope(m, 3, up, 0, i); }
        // the sheet of the stroke
        float head = Math.min(e, 4), tail = e < 2.4f ? 0 : 4 * smooth((e - 2.4f) / 5); if (e > 0.2f && tail < head - 0.05f) { for (int i = 0; i <= 14; i++) { float f = i / 14f, b = at + PI + mix(1.75f, -1.75f, smooth(mix(tail, head, f) / 4)); for (int j = 0; j <= 2; j++) { float g = j / 2f, X = mix(L * 0.45f, L * 1.02f, g), drop = 1.6f * smooth((e - 4) / 5) * (1 - f); thin(m, x + cos(b) * X, G + hy1 + 0.2f + 1.5f * (g - 0.5f) * f - drop, z + sin(b) * X, f * 3 % 1.0001f, g * 0.95f, WHITE); } } m.net(KIT, false, 3); }
    }
}
