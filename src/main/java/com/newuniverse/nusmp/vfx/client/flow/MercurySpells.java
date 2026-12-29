package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Mercury Magic as Nozel fights with it: a heavy liquid mirror. Every surface shows the sky, the dark line of the land and the ground bent over its own shape; it hangs, beads and rears up, and from one tick to the next it is hard. */
final class MercurySpells extends MagicArt {
    private static final String[] PAGES = {"silver_blade", "mercury_shield", "mercury_rain", "silver_eagle", "silver_bullet", "silver_spear", "silver_shining_regal_spear", "silver_star_of_execution", "quicksilver_pool", "silver_needles", "mercury_whip", "silver_skate", "silver_dome", "silver_shackles", "silver_wave", "toxic_quicksilver", "liquid_metal_tide", "mercury_vortex", "silver_wing_barrage", "ultimate_mercury"};
    static final int WHITE = 0xFFFFFFFF, LAKE = 0xFFB3BECB, INK = 0xFF2B333E, STEEL = 0xFF39424E, PALE = 0xFFC9D3DD, DUST = 0xFFA9A69C, MUD = 0xFF6E6A60;
    static final float TAU = 6.2832f, PI = 3.1416f;
    static final int KIT = picture("magic_kit_mercury");
    static float G = -1.47f;
    private static final PaintFigure EAGLE = new PaintFigure("merc_eagle", KIT), LANCE = new PaintFigure("merc_lance", KIT), BLADE = new PaintFigure("merc_blade", KIT), SPEAR = new PaintFigure("merc_spear", KIT);
    private static final int NECK = 1, HEAD = 2, ARM_R = 3, FORE_R = 4, HAND_R = 5, ARM_L = 6, FORE_L = 7, HAND_L = 8, TAIL = 9;
    @Override String[] pages() { return PAGES; }
    @Override float blow(int spell, float dur) { return switch (spell) { case 2 -> dur == 70 ? 8 : -1; case 3 -> dur == 28 ? 1 : -1; case 7 -> dur == 100 ? 6 : -1; case 14, 16 -> 3; case 19 -> dur == 78 ? 1 : -1; default -> -1; }; }
    /** Where in the frame of a cast (from the eyes along the look) the right hand is. */
    private static final float HX = 0.70f, HY = -0.34f, HZ = 0.36f;
    /** The basic pages are poured from a duller metal: pewter, without white in it. 176 / 36 pixels = where its pictures lie on the sheet, from those of Nozel's silver. */
    private static float DU, DV; private static void metal(int spell) { boolean dull = spell >= 8 && spell != 19; DU = dull ? 176 : 0; DV = dull ? 36 : 0; }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        G = -1.47f; metal(spell);
        switch (spell) {
            case 0 -> { if (p >= 1.5f) pour(m, t, 0); else blade(m, t, dur, len, Math.round(p * 100)); }
            case 2 -> needle(m, t, dur, len);
            case 3 -> eagle(m, t, dur, len, p);
            case 4 -> { if (p >= 1.5f) pour(m, t, 4); else bullet(m, t, dur, len); }
            case 5 -> { if (p >= 1.5f) pour(m, t, 5); else spear(m, t, dur, len, 1.2f, Math.round(p * 100)); }
            case 7 -> lance(m, t, dur, len);
            case 9 -> { if (p >= 1.5f) pour(m, t, 9); else sliver(m, t, dur, len, Math.round(p * 100)); }
            case 10 -> whip(m, t, dur, len);
            case 11 -> { G = -0.97f; skate(m, t, dur, len); }
            case 13 -> { G = -1.0f; shackles(m, t, dur, len); }
            case 14 -> wave(m, t, dur, len);
            case 15 -> toxic(m, t, dur, len);
            case 16 -> tide(m, t, dur, len);
            case 18 -> { if (p >= 1.5f) wings(m, t); else feather(m, t, dur, len, Math.round(p * 100) % 5); }
            default -> { return false; }
        } return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) { G = 0.03f; metal(spell); switch (spell) { case 2 -> rain(m, t, dur, r); case 7 -> star(m, t, dur, r); case 8 -> puddle(m, t, dur, r); case 12 -> dome(m, t, dur, r); case 17 -> vortex(m, t, dur, r); case 19 -> { if (dur == 78) requiem(m, t, dur, r); else rise(m, t, dur, r); } default -> { return false; } } return true; }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        G = -0.97f; metal(spell);
        switch (spell) {
            case 0, 5 -> struck(m, t, dur, spell);
            case 2 -> splash(m, t, dur, 0.55f, 0);
            case 3 -> { if (p > 1.5f) landing(m, t, dur); else if (p > 1) start(m, t, dur); else cut(m, t, dur); }
            case 4 -> dent(m, t, dur);
            case 7 -> { if (p > 1) spread(m, t, dur, p); else splash(m, t, dur, 0.5f, 1); }
            case 9 -> prick(m, t, dur);
            case 15 -> wound(m, t, dur);
            case 18 -> prick(m, t, dur);
            default -> { return false; }
        } return true;
    }

    // ------------------------------------------------------------------ the metal
    private static final float WU = 443.5f / 512, WV = 451.5f / 512;
    private static float U, W;
    /** Where on the picture of sky, horizon and ground a surface at x, y, z that looks along n shows its bit of world to the eye. {@code bend} shifts it: a wave running over the surface. */
    private static void mirror(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float bend) {
        float vx = m.eye(0) - x, vy = m.eye(1) - y, vz = m.eye(2) - z, l = 1 / Math.max(1e-4f, (float) Math.sqrt(vx * vx + vy * vy + vz * vz)); vx *= l; vy *= l; vz *= l;
        float d = 2 * (nx * vx + ny * vy + nz * vz), h = 1 / Math.max(0.05f, (float) Math.sqrt(vx * vx + vz * vz)), side = (nx * vz - nz * vx) * h, e = clamp((1 - (d * ny - vy)) * 0.5f + bend);
        U = (2 + DU + 124 * clamp(0.5f + 0.5f * side + bend * 0.6f)) / 512; W = (386 + 124 * e) / 512;
    }
    private static final int MOST = 40;
    static final float[] PX = new float[MOST], PY = new float[MOST], PZ = new float[MOST], PW = new float[MOST]; private static int n;
    private static void to(float x, float y, float z, float w) { if (n < MOST) { PX[n] = x; PY[n] = y; PZ[n] = z; PW[n++] = Math.max(0, w); } }
    /** A rope of metal through the points given: the half you see, round and mirroring, before a line of ink. {@code hard} 0 = waves run through it .. 1 = still, with edges. */
    private static void rope(MagicMesh m, int seg, float t, float hard, int salt) { rope(m, seg, t, hard, salt, WHITE); }
    private static void rope(MagicMesh m, int seg, float t, float hard, int salt, int tone) {
        int c = n; n = 0; if (c < 2) return; float along = 0;
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < c; i++) {
                int a = Math.max(0, i - 1), b = Math.min(c - 1, i + 1); float dx = PX[b] - PX[a], dy = PY[b] - PY[a], dz = PZ[b] - PZ[a], l = Math.max(1e-4f, (float) Math.sqrt(dx * dx + dy * dy + dz * dz)), tilt = (PW[a] - PW[b]) / l; dx /= l; dy /= l; dz /= l;
                float vx = m.eye(0) - PX[i], vy = m.eye(1) - PY[i], vz = m.eye(2) - PZ[i], sx = dy * vz - dz * vy, sy = dz * vx - dx * vz, sz = dx * vy - dy * vx; l = 1 / Math.max(1e-4f, (float) Math.sqrt(sx * sx + sy * sy + sz * sz)); sx *= l; sy *= l; sz *= l;
                float ox = sy * dz - sz * dy, oy = sz * dx - sx * dz, oz = sx * dy - sy * dx, r = PW[i];
                if (pass == 0) { float w = r <= 0.004f ? 0 : r + 0.010f + 0.05f * r; for (int k = -1; k <= 1; k += 2) m.node(PX[i] + sx * w * k, PY[i] + sy * w * k, PZ[i] + sz * w * k, WU, WV, INK); continue; }
                if (i > 0) along += (float) Math.sqrt((PX[i] - PX[i - 1]) * (PX[i] - PX[i - 1]) + (PY[i] - PY[i - 1]) * (PY[i] - PY[i - 1]) + (PZ[i] - PZ[i - 1]) * (PZ[i] - PZ[i - 1]));
                float wave = (0.075f * sin(along * 5.1f - t * 0.55f + salt) + 0.05f * sin(along * 11.3f + t * 0.4f + salt * 2.3f)) * (1 - hard);
                for (int k = 0; k <= seg; k++) { float g = -PI / 2 + PI * k / seg, s = sin(g), o = cos(g), nx = sx * s + ox * o + dx * tilt, ny = sy * s + oy * o + dy * tilt, nz = sz * s + oz * o + dz * tilt, q = 1 / (float) Math.sqrt(nx * nx + ny * ny + nz * nz), x = PX[i] + (sx * s + ox * o) * r, y = PY[i] + (sy * s + oy * o) * r, z = PZ[i] + (sz * s + oz * o) * r; mirror(m, x, y, z, nx * q, ny * q, nz * q, wave); m.node(x, y, z, U, W, tone); }
            }
            m.net(KIT, false, pass == 0 ? 2 : seg + 1);
        }
    }
    private static final float[] SEE = new float[10]; private static final float[] BY = {-1, -0.42f, 0.42f, 1}, BX = {0.40f, 1, 1, 0.40f};
    /** A bead: a little ball with the whole sky and ground in it. */
    static void bead(MagicMesh m, float x, float y, float z, float r) {
        if (r < 0.012f) return; m.facing(x, y, z, SEE);
        for (int i = 0; i < 4; i++) for (int k = -1; k <= 1; k += 2) { float a = BX[i] * k * r, b = BY[i] * r; m.node(x + SEE[3] * a + SEE[6] * b, y + SEE[7] * b, z + SEE[5] * a + SEE[8] * b, (152 + 15.6f * BX[i] * k) / 512, (400 + DV - 15.6f * BY[i]) / 512, WHITE); } m.net(KIT, false, 2);
    }
    /** A drop on its way: round in front, drawn out behind; from a bead when slow to a needle when fast. */
    private static void drop(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float r) { if (r < 0.012f) return; to(x + dx, y + dy, z + dz, r * 0.5f); to(x + dx * 0.4f, y + dy * 0.4f, z + dz * 0.4f, r); to(x - dx * 0.5f, y - dy * 0.5f, z - dz * 0.5f, r * 0.55f); to(x - dx * 1.4f, y - dy * 1.4f, z - dz * 1.4f, 0); rope(m, 2, 0, 1, 0); }
    /** A puddle that stands up from the ground with a round, heavy rim: {@code high} in blocks; rings run outward over it. Its outline has tongues. */
    static void pool(MagicMesh m, float x, float z, float r, float high, float t, int salt, float stir) {
        if (r < 0.03f) return; int s = r < 0.7f ? m.some(12, 8) : m.some(22, 12);
        for (int i = 0; i < 6; i++) { float f = i == 0 ? 0.02f : i == 1 ? 0.42f : i == 2 ? 0.76f : i == 3 ? 0.93f : i == 4 ? 1 : 1.05f, h = i == 0 ? 0.72f : i == 1 ? 0.74f : i == 2 ? 0.92f : i == 3 ? 0.80f : 0, slope = (i == 0 ? 0 : i == 1 ? -0.05f : i == 2 ? 0 : i == 3 ? 1.1f : 3) * Math.min(1, high / r * 3 + 0.35f);
            for (int k = 0; k <= s; k++) { float a = TAU * (k % s) / s, c = cos(a), d = sin(a), out = 1 + 0.16f * sin(a * 3 + salt * 1.7f) + 0.10f * sin(a * 5 + salt * 2.9f + t * 0.06f) + 0.05f * sin(a * 8 + salt), R = r * f * mix(1, out, f), run = sin(R * 5.2f - t * 0.9f + salt) * stir, q = -slope + run * 0.75f * (1 - f * f), l = 1 / (float) Math.sqrt(1 + q * q), X = x + c * R, Z = z + d * R, Y = G + 0.012f + high * h + run * 0.05f * (1 - f);
                if (i == 5) { m.node(X, G + 0.006f, Z, WU, WV, INK); continue; } mirror(m, X, Y, Z, -q * c * l, l, -q * d * l, (0.05f + 0.09f * Math.min(1, r / 3) * (1 - f)) * sin(X * 2.3f + 1.6f * sin(Z * 1.3f + t * 0.07f) + t * 0.12f)); m.node(X, Y, Z, U, W, i < 3 ? LAKE : WHITE); } }
        m.net(KIT, false, s + 1);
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
    /** A crown thrown up round a place: thick arms of metal that rise, lean out, let go a bead and fall back. */
    private static void crown(MagicMesh m, float x, float z, float r, float high, float e, float life, int arms, int salt) {
        float q = e / life; if (q <= 0 || q >= 1) return; float rise = q < 0.35f ? ease(q / 0.35f) : 1 - smooth((q - 0.35f) / 0.65f), out = r * (0.55f + 0.65f * ease(q));
        for (int i = 0; i < arms; i++) { float a = TAU * (i + 0.6f * rnd(i, salt)) / arms, h = high * (0.5f + 0.7f * rnd(i, salt + 1)) * rise, c = cos(a), s = sin(a), w = r * 0.17f * (0.7f + 0.6f * rnd(i, salt + 2)) * (0.35f + 0.65f * rise), lean = 0.35f + 0.5f * q; if (h < 0.04f) continue;
            for (int k = 0; k <= 5; k++) { float f = k / 5f, d = out + lean * h * f * f; to(x + c * d, G + h * f, z + s * d, w * (k == 0 ? 1.8f : k == 5 ? 0.1f : 1.15f - 0.9f * f + (k == 4 ? 0.28f : 0))); } rope(m, r < 1 ? 2 : 4, e, 0, i + salt);
            if (q > 0.3f) { float g = (q - 0.3f) * life, y = G + high * (0.5f + 0.7f * rnd(i, salt + 1)) + 0.16f * g - 0.035f * g * g, d = out + lean * h + 0.06f * g; if (y > G) bead(m, x + c * d, y, z + s * d, w * 0.75f); } }
    }
    /** The eagle and the lance are mirrors as well: every face from {@code from} on takes a little more or less light, as it turns towards sky or ground. */
    private static void sheen(MagicMesh m, int from, float k) {
        for (int i = from; i < m.quads(); i++) { int p = i * 12; float ax = m.pos[p + 3] - m.pos[p], ay = m.pos[p + 4] - m.pos[p + 1], az = m.pos[p + 5] - m.pos[p + 2], bx = m.pos[p + 9] - m.pos[p], by = m.pos[p + 10] - m.pos[p + 1], bz = m.pos[p + 11] - m.pos[p + 2], nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx, l = 1 / Math.max(1e-6f, (float) Math.sqrt(nx * nx + ny * ny + nz * nz)); nx *= l; ny *= l; nz *= l;
            float vx = m.eye(0) - m.pos[p], vy = m.eye(1) - m.pos[p + 1], vz = m.eye(2) - m.pos[p + 2]; l = 1 / Math.max(1e-4f, (float) Math.sqrt(vx * vx + vy * vy + vz * vz)); float d = 2 * (nx * vx + ny * vy + nz * vz) * l, e = d * ny - vy * l, s = d * nx - vx * l, light = e > 0.55f ? 0.88f : e > 0.02f ? 1.05f : e > -0.22f ? 0.68f : 0.80f; if (s * 0.5f + e * 0.75f > 0.78f) light = 1.18f; light = mix(1, light, k);
            for (int c = i * 4; c < i * 4 + 4; c++) { int o = m.col[c], g = Math.min(255, (int) ((o & 255) * light)); m.col[c] = o & 0xFF000000 | Math.min(255, (int) ((o >> 16 & 255) * light)) << 16 | Math.min(255, (int) ((o >> 8 & 255) * light)) << 8 | g; } }
    }

    // ------------------------------------------------------------------ Silver Eagle
    static final float AIR = 26;
    static float along(float t, float len) { return len * clamp((t + 1) / AIR); }
    /** It comes up out of the ground under his feet already flying, low like a ship; two slow strokes of the wings, and it goes down again as it came: metal. */
    private static void eagle(MagicMesh m, float t, float dur, float len, float p) {
        float x = along(t, len), out = smooth(t / 3.4f), gone = smooth((t - 25.5f) / 3.2f), size = 0.0625f; if (gone >= 1) { wake(m, t, dur, len); return; }
        float beat = beat(t), stroke = beat(t - 1.4f), stroke2 = beat(t - 2.8f), y = G + 0.06f + 0.03f * sin(t * 0.5f) + 0.05f * beat, sink = 1.5f * gone, open = smooth((t - 0.8f) / 3.2f) * (1 - gone);
        boolean mine = Math.abs(m.eye(2)) < 0.8f && Math.abs(m.eye(0) - x) < 0.8f; float reach = mine ? 1 : 0.45f;      // a bird throws its wings forward as it strikes down; the rider sees their ends come in left and right
        PaintFigure.rest();
        for (int s = -1; s <= 1; s += 2) { boolean r = s > 0; float fold = (1 - open), fa = reach * open * front(t), fb = reach * open * front(t - 0.7f), fc = reach * open * front(t - 1.4f); PaintFigure.bend(r ? ARM_R : ARM_L, 0, s * (0.75f * fold - 0.42f * fa), s * (0.62f + 0.42f * beat - 0.3f * fold)); PaintFigure.bend(r ? FORE_R : FORE_L, 0, s * (1.0f * fold - 0.40f * fb), s * (-0.02f + 0.30f * stroke)); PaintFigure.bend(r ? HAND_R : HAND_L, 0, s * (0.7f * fold - 0.48f * fc), s * (-0.06f + 0.28f * stroke2)); }
        PaintFigure.bend(NECK, 0.36f + 0.06f * beat + 0.9f * gone, 0, 0); PaintFigure.bend(HEAD, -0.22f - 0.04f * beat + 0.2f * gone, 0, 0); PaintFigure.bend(TAIL, 0.10f + 0.12f * beat, 0, 0);
        int from = m.quads(); EAGLE.draw(m, x, y - 0.5f * (1 - out) - sink, 0, size, PI / 2, 0, -0.42f - 0.5f * (1 - out) + sink, 99, 0.02f, WHITE); sheen(m, from, 1);
        // the metal holds his shins
        for (int s = -1; s <= 1; s += 2) { float a = (1 - gone) * out; to(x - 0.05f, y + 0.46f, s * 0.13f, 0.27f * a); to(x, y + 0.60f, s * 0.13f, 0.21f * a); to(x + 0.02f, y + 0.72f, s * 0.13f, 0.175f * a); to(x + 0.02f, y + 0.79f, s * 0.13f, 0.02f); rope(m, 5, t, 0, s + 3); }
        // the bow wave: two thick lips of metal and torn earth thrown aside where the breast ploughs
        float push = out * (1 - gone);
        for (int s = -1; s <= 1; s += 2) { for (int k = 0; k <= 8; k++) { float f = k / 8f, w = 0.5f + 0.5f * sin(t * 1.1f - k * 1.3f + s); to(x + 1.5f - 3.3f * f, G + 0.06f + (0.42f + 0.20f * w) * sin(PI * Math.min(1, f * 1.25f + 0.12f)) * push * (1 - 0.5f * f), s * (0.10f + 1.15f * f + 0.25f * f * w), (0.05f + 0.24f * sin(PI * clamp(f * 0.95f + 0.04f))) * push); } rope(m, 4, t, 0, s + 5); }
        for (int i = 0, k = m.some(12, 6); i < k; i++) { float q = frac(t * 0.13f + rnd(i, 31)), s = i % 2 == 0 ? 1 : -1, w = rnd(i, 32); drop(m, x + 0.9f - 3.4f * q - w, G + 0.2f + (1.5f + w) * 2.2f * q * (1 - q), s * (0.5f + (1.2f + 1.2f * w) * q), -0.10f, 0.12f * (0.5f - q), s * 0.08f, (0.05f + 0.07f * rnd(i, 33)) * push * (1 - q * 0.4f)); }
        for (int i = 0, k = m.some(9, 4); i < k; i++) { float q = frac(t * 0.11f + rnd(i, 35)), s = i % 2 == 0 ? 1 : -1; dust(m, x - 0.6f - 3.6f * q, G + 0.25f + 0.7f * q, s * (0.6f + 1.4f * q), 0.35f + 0.8f * q, i, 0.55f * push * (1 - q)); }
        // what the wings lose: from the last joint of each a string of beads, left where the wing was a moment ago, falling
        if (open > 0.2f) for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 8; i++) { float f = (i + frac(t * 0.6f)) / 8; tip(t - 4 * f, 1); bead(m, x - 0.9f - 3.4f * f, Math.max(G + 0.06f, y + by - 1.9f * f * f), s * (bz + 0.12f * sin(i * 2.4f)), (0.11f - 0.09f * f) * (0.7f + 0.5f * rnd(i, 42)) * open); }
        // the air it tears: dry strokes of ink
        for (int i = 0; i < 9; i++) { float q = frac(t * 0.17f + rnd(i, 37)), g = TAU * (i + rnd(i, 38)) / 9, R = 2.4f + 1.6f * rnd(i, 39), l = 1.6f + 2 * rnd(i, 40), Y = G + 1.4f + 1.2f * R * 0.5f * sin(g), Z = cos(g) * R; if (Y < G + 0.2f) continue; m.point(x + 3.5f - 8 * q, Y, Z, 0.001f, INK); m.point(x + 3.5f - 8 * q - l * 0.4f, Y, Z, 0.022f, alpha(INK, push)); m.point(x + 3.5f - 8 * q - l, Y, Z, 0.001f, INK); m.ribbon(SOFT, false, 0, 0.5f); }
        wake(m, t, dur, len);
    }
    /** Height (by) and distance (bz) of a wing's end over the back, {@code k} = how far the hand reaches. */
    private static void tip(float t, float k) { float a = 0.62f + 0.42f * beat(t), b = a - 0.02f + 0.30f * beat(t - 1.4f), c = b - 0.06f + 0.28f * beat(t - 2.8f); by = 0.40f + 0.81f * sin(a) + sin(b) + 1.35f * k * sin(c); bz = 0.44f + 0.81f * cos(a) + cos(b) + 1.35f * k * cos(c); }
    /** 1 while the wings strike down. */
    private static float front(float t) { return span(frac((t + 1.5f) / 11.5f), 0.46f, 0.70f, 0.86f, 1); }
    /** Up and down again: up slowly, down hard. -1 low .. 1 high. */
    private static float beat(float t) { float f = frac((t + 1.5f) / 11.5f); return f < 0.58f ? -1 + 2 * smooth(f / 0.58f) : 1 - 2 * smooth((f - 0.58f) / 0.42f); }
    /** The furrow it ploughs: dark earth, a vein of metal in it that draws together into beads. */
    private static void wake(MagicMesh m, float t, float dur, float len) {
        float x = along(t, len) - 0.6f, left = 1 - smooth((t - dur + 4) / 4); if (x < 0.5f || left <= 0) return; int k = 22;
        for (int i = 0; i <= k; i++) { float f = i / (float) k, X = f * x, w = (0.34f + 0.16f * sin(i * 2.1f) + 0.12f * rnd(i, 41)) * left * Math.min(1, (x - X) * 0.8f + 0.15f) * Math.min(1, 0.2f + X); for (int c = -1; c <= 1; c += 2) m.node(X, G + 0.010f, c * w + 0.12f * sin(i * 1.3f), WU, WV, 0xFF2B2620); } m.net(KIT, false, 2);
        for (int i = 0; i <= 26; i++) { float f = i / 26f, X = f * x, age = (x - X) / Math.max(0.5f, len) * AIR, dry = smooth((age - 5) / 9), w = 0.17f * mix(1, Math.max(0, 1.6f * sin(X * 2.6f + 1)), dry) * left * Math.min(1, age); to(X, G + 0.02f, 0.12f * sin(i * 1.05f), w); } rope(m, 3, t, 0.4f, 11);
    }
    /** The place it leaves: the ground breaks, a crown of metal stands and falls. */
    private static void start(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 6) / 6); scar(m, 0, 0, 2.4f, t, left, 50); pool(m, 0, 0, 1.75f * ease((t + 0.8f) / 3) * (0.25f + 0.75f * left), 0.13f * left, t, 3, 1 - 0.7f * smooth(t / 14));
        crown(m, 0, 0, 1.5f, 1.7f, t, 11, 9, 52); ringDust(m, 0, 0, 2.6f, t, 12, 10, 56); beads(m, 0, G + 0.5f, 0, t, dur, 16, 3.2f, 1.6f, 0.14f, 58);
    }
    /** The bird falls apart under him: one wave runs on over the ground, stands, and lies down in beads. */
    private static void landing(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 10) / 9), run = ease(t / 7); scar(m, 0.6f, 0, 2.6f, t, left, 60); pool(m, 0.7f * run, 0, 2.2f * ease((t + 0.6f) / 5) * (1 - 0.35f * smooth((t - 8) / 8)) * (0.2f + 0.8f * left), 0.12f * left, t, 7, 1 - 0.5f * smooth(t / 20));
        float up = ease(t / 3) * (1 - smooth((t - 4) / 8)); if (up > 0.01f) for (int i = 0; i < 7; i++) { float a = (i - 3) * 0.42f + 0.1f * rnd(i, 61), h = (1.0f + 1.0f * rnd(i, 62)) * up * (i == 3 ? 0.42f : i == 2 || i == 4 ? 0.85f : 1.15f), d = 1.1f + 2.0f * run; for (int k = 0; k <= 6; k++) { float f = k / 6f, D = d + 0.9f * h * f * f - 0.3f * (1 - f); to(cos(a) * D, G + h * sin(f * 1.9f) * 0.95f, sin(a) * D, (0.34f * (1 - f) + 0.06f + (k == 5 ? 0.10f : 0)) * (k == 6 ? 0.3f : 1) * (0.4f + 0.6f * up)); } rope(m, 4, t, 0, i + 20); }
        ringDust(m, 0.6f, 0, 3, t, 13, 12, 66); beads(m, 0.8f, G + 0.6f, 0, t, dur, 24, 4.2f, 1.7f, 0.17f, 68);
    }
    /** A foe in its way: feathers go through, three hard strokes, metal thrown off behind. */
    private static void cut(MagicMesh m, float t, float dur) {
        for (int i = 0; i < 3; i++) { float f = ease((t - i * 0.5f) / 1.8f), g = smooth((t - 2.2f - i * 0.5f) / 3); if (f <= g) continue; float y = 0.65f - 0.55f * i; for (int k = 0; k <= 6; k++) { float q = mix(g, f, k / 6f) * 2 - 1; to(0.35f - 0.45f * q * q, y + 0.30f * q, q * 1.5f, 0.11f * (1 - q * q) * sin(PI * k / 6f) + 0.003f); } rope(m, 2, 0, 1, i); }
        beads(m, 0, 0, 0, t, dur, 12, 2.2f, 0.9f, 0.12f, 71); ringDust(m, 0, 0, 0.9f, t, 9, 5, 75);
    }

    // ------------------------------------------------------------------ Silver Star of Execution
    private static final int BARS = 14, STEPS = 8;
    /** A place on bar {@code b}: even ones lean one way, odd ones the other, so they cross; {@code f} 0 the ground .. 1 the knot at the top. {@code hard} 0 = the rope still hangs and sways. */
    private static float bx, by, bz; private static void bar(int b, float f, float r, float t, float hard, float up) {
        float way = b % 2 == 0 ? 1 : -1, a = TAU * (b / 2) / (BARS / 2) + (b % 2 == 0 ? 0 : 0.18f), el = f * 1.50f, sway = (1 - hard) * (0.30f * sin(t * 0.45f + b * 2.1f + f * 6) + 0.14f * sin(t * 0.8f + b + f * 11)), az = a + way * f * 1.25f + sway * f * (1 - 0.6f * f), R = r * (1 + 0.10f * (1 - hard) * sin(f * 9 + t * 0.5f + b)) * cos(el);
        bx = cos(az) * R; bz = sin(az) * R; by = G + sin(el) * r * 0.92f * up;
    }
    private static void star(MagicMesh m, float t, float dur, float r) {
        float end = dur - 13, rear = ease((t - 2.2f) / 4.2f), hard = smooth((t - 6.2f) / 0.8f) * (1 - smooth((t - end) / 1.5f)), fall = clamp((t - end - 1) / 8.5f), up = 1 - fall * fall, left = 1 - smooth((t - dur + 4) / 4), ring = ease(t / 3);
        if (t > 6) Dome.glass(m, 0, r * 1.02f, smooth((t - 5.5f) / 3), 0.4f * (1 - smooth((t - 7) / 5)), 1 - smooth((t - end) / 4), STEEL, 0x1A39424E, PALE);
        // the moat the bars stand in
        for (int i = 0; i <= 30; i++) { float a = TAU * i / 30 + 0.02f; int k = i % 30; to(cos(a) * r * mix(0.35f, 1, ring), G + 0.03f, sin(a) * r * mix(0.35f, 1, ring), (0.17f + 0.10f * rnd(k, 81) + 0.06f * sin(t * 0.3f + k * 1.7f) + 0.25f * fall * (1 - fall)) * ring * left); } rope(m, 3, t, 0.2f, 1);
        float blow = blow(t, dur), first = Math.max(0, (t - 6.2f));
        float guard = t < end ? hard * smooth((phase(t) - 5) / 2.5f) * (1 - smooth((phase(t) - 14) / 2)) : 0;      // between two blows the bars are shields: they run out broad where they cross
        for (int b = 0; b < BARS; b++) {
            float own = clamp(rear * 1.35f - 0.35f * rnd(b, 82)), drop = clamp((t - end - 1 - 3 * rnd(b, 93)) / 6.5f), high = 1 - drop * drop; if (own <= 0.02f || high < 0.03f) continue;
            for (int k = 0; k <= STEPS; k++) { float f = k / (float) STEPS * own, w = (b % 2 == 0 ? 0.165f : 0.095f) + 0.10f * (1 - f) * (1 - f); bar(b, f, r * (1 + 0.12f * drop), t, hard, high * (1 - 0.35f * drop * sin(f * 5 + b))); w += (1 - hard) * 0.07f * sin(f * 17 - t * 0.9f + b * 1.9f); if (own < 1) w *= k == STEPS ? 0.15f : k == STEPS - 1 ? 1.5f : 1; w += guard * 0.42f * (b % 2 == 0 ? 1 : 0.5f) * smooth(1.25f - Math.abs(f - 0.40f) * 4.2f); w += hard * 0.10f * blow * Math.max(0, 1 - Math.abs(f - 0.33f) * 7); to(bx, Math.max(by, G + 0.05f), bz, w * (1 - 0.6f * drop) * left * (drop > 0 ? 1 + 0.8f * drop * sin(f * 23 + b) : 1)); }
            rope(m, hard > 0.5f ? 2 : 4, t, hard, b);
        }
        knot(m, t, r, hard, clamp((t - 5.2f) / 1.4f), up, end);
        // the bars strike: at each crossing a thorn of metal leaps inward and is drawn back
        if (hard > 0.5f) for (int b = 0; b < BARS; b++) { bar(b, b % 2 == 0 ? 0.33f : 0.60f, r, t, 1, 1); float l = r * 0.46f * blow * (0.7f + 0.3f * rnd(b + (int) (t / 20), 83)), q = 1 / (float) Math.sqrt(bx * bx + bz * bz), dx = -bx * q, dz = -bz * q; if (l < 0.1f) continue; for (int k = 0; k <= 3; k++) { float f = k / 3f; to(bx + dx * l * f, by - 0.25f * l * f, bz + dz * l * f, (k == 0 ? 0.36f : k == 1 ? 0.24f : 0.17f) * (1 - f) + 0.002f); } rope(m, 3, t, 1, b); }
        // drops gather out of the air into the bars; while it stands, slow beads hang round it
        for (int i = 0, k = m.some(18, 8); i < k; i++) { float a = TAU * (i + rnd(i, 84)) / k, h = 0.5f + r * 0.75f * rnd(i, 85), in = ease((t - rnd(i, 86) * 3) / 6), R = r * mix(1.5f + 0.5f * rnd(i, 87), 1.10f + 0.08f * rnd(i, 88), in), y = t < end ? G + h * ease(t / 5) + 0.10f * sin(t * 0.11f + i * 2.4f) : G + h - 0.055f * (t - end) * (t - end), s = (0.05f + 0.12f * rnd(i, 89)) * smooth(t / 2) * left; bead(m, cos(a + t * 0.004f) * R, Math.max(y, G + s), sin(a + t * 0.004f) * R, s); }
        if (t > 6 && t < 18) ringDust(m, 0, 0, r, t - 6, 11, 14, 90);
        if (t > end) { float e = t - end - 4; if (e > 0) beads(m, 0, G + 0.6f, 0, e + 2, 10, 22, r * 1.15f, 0.9f, 0.17f, 92); }
    }
    /** Ticks since the last blow of the bars; the server strikes every 20 ticks, from the first. */
    private static float phase(float t) { return t % 20; }
    private static float blow(float t, float dur) { float p = phase(t), next = 20 - p, a = p < 5 && t > 8 ? 1 - ease(p / 5) : 0, b = next < 3 && t + next < dur - 6 ? 0.25f * (1 - next / 3) : 0; return Math.max(a, b); }
    /** The knot at the top: metal that gathers, and at the moment it hardens throws out the points of a star, the longest one straight down. */
    private static void knot(MagicMesh m, float t, float r, float hard, float grow, float up, float end) {
        if (grow <= 0 || up < 0.05f) return; float y = G + 0.93f * r * up, s = 0.55f * grow * (r / 5), shot = ease((t - 6.0f) / 1.3f) * (1 - smooth((t - end) / 2));
        to(0, y - s * 0.75f, 0, 0.02f); to(0, y - s * 0.55f, 0, s * 0.62f); to(0, y - s * 0.1f, 0, s * 0.95f); to(0, y + s * 0.35f, 0, s * 0.72f); to(0, y + s * 0.62f, 0, 0.02f); rope(m, 6, t, hard, 4);
        if (shot > 0.02f) for (int i = 0; i < 10; i++) { float a = TAU * i / 8 + 0.2f, l = r * (i == 8 ? 0.52f : i == 9 ? 0.40f : i % 2 == 0 ? 0.42f : 0.24f) * shot, dx = i > 7 ? 0 : cos(a), dz = i > 7 ? 0 : sin(a), dy = i == 8 ? -1 : i == 9 ? 1 : 0.10f, w = s * (i == 8 ? 0.42f : 0.30f); for (int k = 0; k <= 3; k++) { float f = k == 0 ? 0.05f : k == 1 ? 0.28f : k == 2 ? 0.55f : 1; to(dx * l * f, y + dy * l * f, dz * l * f, k == 3 ? 0.002f : w * (k == 1 ? 1 : k == 0 ? 0.7f : 0.55f)); } rope(m, 2, t, 1, i); }
    }
    /** Where it begins: a blot that shoots out in tongues over the whole ground, thins, and leaves only what the ring has drawn to itself. */
    private static void spread(MagicMesh m, float t, float dur, float p) {
        float far = 4.6f * ease(t / 3.2f), back = smooth((t - 3.5f) / 5), left = 1 - smooth((t - 9) / 9); pool(m, 0, 0, 1.6f * ease((t + 0.6f) / 2) * (0.25f + 0.75f * left) * left, 0.15f * left, t, 9, 1);
        if (back < 1) for (int i = 0; i < 9; i++) { float a = TAU * (i + 0.5f * rnd(i, 101)) / 9, A = a, l = far * (0.75f + 0.35f * rnd(i, 102)), g = l * back; for (int k = 0; k <= 7; k++) { float f = k / 7f, d = mix(g, l, f), b = A + 0.35f * sin(f * 5 + i * 2); to(cos(b) * d, G + 0.05f + 0.10f * sin(f * 9 - t + i), sin(b) * d, (0.13f + 0.09f * sin(f * 13 + i) + (k == 6 ? 0.10f : 0)) * (k == 7 ? 0.3f : 1) * (1 - back * 0.6f)); } rope(m, 4, t, 0, i); }
        ringDust(m, 0, 0, 3.4f, t, 11, 8, 105); beads(m, 0, G + 0.3f, 0, t, 18, 14, 3.4f, 1.1f, 0.12f, 107);
    }
    /** One bar lets go a lance. */
    private static void lance(MagicMesh m, float t, float dur, float len) {
        float fly = len * clamp(t / 3.2f), stay = 1 - smooth((t - 7) / 4), foot = fly - 2.6f; if (t < 5) { for (int k = 0; k <= 6; k++) { float f = k / 6f, from = mix(0, foot, smooth((t - 1.5f) / 3)); to(mix(from, Math.max(from, foot + 0.4f), f), 0, 0, 0.13f * (1 - f) * (1 - t / 5) + 0.05f + 0.03f * sin(f * 15 - t)); } rope(m, 3, t, 0, 1); }
        if (stay > 0) { PaintFigure.rest(); PaintFigure.bend(0, 0.4f, 0, -PI / 2); int from = m.quads(); LANCE.part(m, 0, fly - 2.85f, 0, 0, 0.0625f * Math.min(1, 0.4f + t) * stay); sheen(m, from, 1); }
        if (t > 3) { float e = t - 3; m.sprite(SOFT, true, len, 0, 0, 0.9f, 0, alpha(PALE, 0.7f * (1 - e / 2.5f))); wedge(m, len, 0, 0, 1.25f, e); for (int i = 0; i < 12; i++) { float a = TAU * (i + rnd(i, 111)) / 12, v = 0.25f + 0.55f * rnd(i, 112), d = v * 3 * ease(e / 9); drop(m, len - 0.3f - 0.8f * d * rnd(i, 113), sin(a) * d + 0.05f * e - 0.018f * e * e, cos(a) * d, -0.05f, sin(a) * 0.12f, cos(a) * 0.12f, 0.085f * (1 - smooth((e - 6) / 5))); } }
        if (t > 7) for (int i = 0; i < 6; i++) bead(m, len - 0.25f * i, -0.02f * (t - 7) * (t - 7) - 0.1f * rnd(i, 114), 0.1f * (rnd(i, 115) - 0.5f), 0.12f * smooth((t - 7) / 2) * (1 - smooth((t - dur + 2) / 2)));
    }
    /** Hard strokes out of the place of a hit: ink, and white in it. */
    private static void wedge(MagicMesh m, float x, float y, float z, float r, float e) {
        float f = ease(e / 1.6f), left = 1 - smooth((e - 1) / 4); if (left <= 0) return; m.facing(x, y, z, SEE); for (int o = 0; o < 2; o++) { for (int i = 0; i < 9; i++) { float a = TAU * (i + 0.7f * rnd(i, 121)) / 9, l = r * (0.4f + 0.9f * rnd(i, 122)) * f * (o == 0 ? 1.1f : 0.8f), from = l * 0.8f * smooth((e - 0.8f) / 4), w = r * 0.07f * left * (o == 0 ? 1.8f : 0.8f), c = cos(a), s = sin(a); for (int k = 0; k <= 2; k++) { float d = k == 0 ? from : k == 1 ? mix(from, l, 0.35f) : l, h = k == 1 ? w : 0; for (int q = -1; q <= 1; q += 2) m.node(x + SEE[0] * 0.03f * o + SEE[3] * (c * d - s * h * q) + SEE[6] * (s * d + c * h * q), y + SEE[1] * 0.03f * o + SEE[7] * (s * d + c * h * q), z + SEE[2] * 0.03f * o + SEE[5] * (c * d - s * h * q) + SEE[8] * (s * d + c * h * q), .5f, .5f, o == 0 ? 0xFF7E8B9A : WHITE); } m.net(SOFT, false, 2); } }
    }

    // ------------------------------------------------------------------ Silver Rain
    private static final float HIGH = 7.7f;
    /** Metal rises out of the ground in slow beads and hangs overhead as one heavy lake with its bottom up. It bulges, draws out needles, and lets them go; below them the ground turns to a mirror. */
    private static void rain(MagicMesh m, float t, float dur, float r) {
        float end = dur - 14, full = ease((t - 1) / 5), empty = smooth((t - end) / 9), left = 1 - smooth((t - dur + 6) / 6), R = r * 1.08f * full * (1 - empty);
        for (int i = 0, k = m.some(34, 14); i < k; i++) { float q = (t - 2.6f * rnd(i, 131)) / (4.5f + 2 * rnd(i, 132)); if (q <= 0 || q >= 1) continue; float a = TAU * rnd(i, 133), d = r * (0.25f + 0.75f * (float) Math.sqrt(rnd(i, 134))), s = 0.10f + 0.15f * rnd(i, 135); bead(m, cos(a) * d, G + s + (HIGH - 0.5f) * q * q, sin(a) * d, s * Math.min(1, q * 6)); }
        for (int i = 0; i < 6; i++) { float s0 = 0.5f * i % 1.7f, head = ease((t - s0) / 4.6f), foot = smooth((t - s0 - 3) / 4.5f); if (head <= foot) continue; float a = TAU * (i + 0.5f * rnd(i, 153)) / 6, d = r * (0.45f + 0.5f * rnd(i, 154)); for (int k = 0; k <= 9; k++) { float f = k / 9f, y = mix(foot, head, f), A = a + 0.55f * y + 0.10f * sin(y * 7 + t * 0.5f + i), D = d * (1 - 0.35f * y) + 0.16f * sin(y * 9 - t * 0.6f + i); to(cos(A) * D, G + (HIGH - 0.4f) * y, sin(A) * D, (0.20f + 0.13f * sin(f * 11 - t * 0.7f + i) + 0.22f * (1 - f) * (1 - foot) * (1 - f)) * (k == 9 && head < 1 ? 0.15f : k == 8 && head < 1 ? 1.35f : 1) * (foot > 0 && k == 0 ? 0.1f : 1) * (1 - 0.4f * foot)); } rope(m, 4, t, 0, i + 30); if (foot < 0.02f) pool(m, cos(a) * d, sin(a) * d, 0.62f * head, 0.12f, t, i + 40, 0.6f); }
        lake(m, R, t, 1 - empty, r);
        for (int i = 0, k = m.some(66, 24); i < k; i++) { float every = 10.4f, T = (t - 4 - every * i / k), run = T < 0 ? -1 : T % every; int go = (int) (T / every), id = i + 31 * go; if (run < 0 || t - run > end - 1) continue; float a = TAU * rnd(id, 136), d = r * 0.96f * (float) Math.sqrt(rnd(id, 137)), x = cos(a) * d, z = sin(a) * d; shaft(m, x, z, run, 0.8f + 0.5f * rnd(id, 138), id); }
        float wet = smooth((t - 7) / 26); pool(m, 0, 0, r * 0.92f * wet * left, 0.07f * left, t, 13, 0.8f * (1 - empty));
        for (int i = 0; i < 3; i++) { float a = TAU * (i + 0.6f * rnd(i, 141)) / 3, w = smooth((t - 7 - 3 * i) / 9) * left; pool(m, cos(a) * r * 0.98f, sin(a) * r * 0.98f, 0.7f * w * (0.6f + 0.6f * rnd(i, 142)), 0.07f, t, i + 20, 0.5f); }
        if (t > 9 && t < end + 6) for (int i = 0, k = m.some(8, 4); i < k; i++) { float q = frac(t * 0.09f + rnd(i, 143)), a = TAU * rnd(i + 8 * (int) (t * 0.09f + rnd(i, 143)), 144); dust(m, cos(a) * r * 0.9f, G + 0.2f + 0.5f * q, sin(a) * r * 0.9f, 0.4f + 0.7f * q, i, 0.45f * (1 - q)); }
        if (t > end + 4) beads(m, 0, G + 0.2f, 0, t - end - 4, 10, 20, r * 1.1f, 0.4f, 0.15f, 146);
    }
    /** The hanging lake: its under side in bulges, thick rim, a flat dark back. */
    private static void lake(MagicMesh m, float R, float t, float full, float r) {
        if (R < 0.1f) return; int s = m.some(24, 14); for (int i = 0; i < 7; i++) { float f = i == 6 ? 0.03f : i / 5f, deep = i == 6 ? -0.45f : i == 5 ? 0 : 0.62f * (float) Math.sqrt(1 - f * f) + 0.10f;
            for (int k = 0; k <= s; k++) { float a = TAU * (k % s) / s, c = cos(a), d = sin(a), out = 1 + 0.13f * sin(a * 3 + 1) + 0.09f * sin(a * 5 + t * 0.05f) + 0.05f * sin(a * 9), q = R * Math.max(0.02f, f) * mix(1, out, f), x = c * q, z = d * q, b = i > 0 && i < 5 ? 0.30f * sin(x * 1.5f + t * 0.16f) * sin(z * 1.4f - t * 0.13f + 1) : 0, gx = i > 0 && i < 5 ? 0.9f * cos(x * 1.5f + t * 0.16f) * sin(z * 1.4f - t * 0.13f + 1) : 0, gz = i > 0 && i < 5 ? 0.85f * sin(x * 1.5f + t * 0.16f) * cos(z * 1.4f - t * 0.13f + 1) : 0, y = HIGH - (deep + b) * Math.min(1, R / 2), sl = f * f * 1.6f; if (i == 6) { m.node(x, HIGH + 0.45f, z, U, W, STEEL); continue; }
                float nx = c * sl - gx, ny = i == 5 ? -0.05f : -1, nz = d * sl - gz, l = 1 / (float) Math.sqrt(nx * nx + ny * ny + nz * nz); mirror(m, x, y, z, nx * l, ny * l, nz * l, 0); m.node(x, y, z, U, W, WHITE); } }
        m.net(KIT, false, s + 1);
    }
    /** One needle: a tear is drawn out of the lake, snaps hard, stands in the ground a moment, and is a puddle. */
    private static void shaft(MagicMesh m, float x, float z, float e, float l, int id) {
        if (e < 3) { float q = e / 3; to(x, HIGH - 0.5f, z, 0.24f * (1 - 0.4f * q)); to(x, HIGH - 0.65f - 1.0f * q, z, 0.13f); to(x, HIGH - 0.7f - 1.6f * q, z, 0.01f); rope(m, 2, e, 0, id); return; }
        float q = clamp((e - 3) / 2.4f), foot = mix(HIGH - 2.3f, G - 0.3f, q * q * 0.4f + q * 0.6f), h = 2.4f * l * (q < 1 ? 1.5f : 1), melt = smooth((e - 7.2f) / 2.6f); h *= 1 - melt;
        if (melt < 1) { to(x, foot, z, 0.01f); to(x, foot + h * 0.3f, z, 0.06f + 0.05f * melt); to(x, foot + h, z, 0.004f); rope(m, 2, e, 1 - melt, id); }
        if (q >= 1) { float g = e - 5.4f; for (int i = 0; i < 2; i++) { float a = TAU * (i / 3f + rnd(id + i, 151)), d = 0.8f * ease(g / 5); bead(m, x + cos(a) * d, G + 0.05f + 0.55f * Math.max(0, 4 * (g / 4.5f) * (1 - g / 4.5f)), z + sin(a) * d, 0.055f * (1 - smooth((g - 3.5f) / 2))); } }
    }
    /** One of the server's own drops, from the lake to where it wounds: thicker than the others, with a barbed head. */
    private static void needle(MagicMesh m, float t, float dur, float len) { float x = len * clamp(0.18f + t / 3.4f), l = 3.4f; to(Math.max(0, x - l), 0, 0, 0.004f); to(Math.max(0, x - l * 0.6f), 0, 0, 0.055f); to(x - l * 0.22f, 0, 0, 0.085f); to(x - l * 0.16f, 0, 0, 0.19f); to(x, 0, 0, 0.002f); rope(m, 2, t, 1, 2); }
    /** Where a drop goes in: a small crown, a puddle, beads. */
    private static void splash(MagicMesh m, float t, float dur, float r, int salt) { float left = 1 - smooth((t - dur + 5) / 5); if (salt == 0) { crown(m, 0, 0, r, 1.1f, t, 8, 5, 160); wedge(m, 0, G + 0.35f, 0, 1.0f, t); beads(m, 0, G + 0.2f, 0, t, dur, 6, 1.6f, 0.8f, 0.10f, 165); } else { wedge(m, 0, 0, 0, 0.7f, t); beads(m, 0, 0, 0, t, dur, 9, 1.3f, 0.4f, 0.10f, 167); } }

    // ------------------------------------------------------------------ swords and spears
    /** A thing of hard metal with its foot at x, y, z that points along {@code way} (0 = ahead, PI / 2 = up) and is turned by {@code roll} round itself; only what lies between the heights {@code low} and {@code high} of the frame is there. */
    private static void solid(MagicMesh m, PaintFigure f, float x, float y, float z, float way, float roll, float size, float low, float high) { PaintFigure.rest(); PaintFigure.bend(0, 0, roll, way - PI / 2); int from = m.quads(); f.draw(m, x, y, z, 0.0625f * size, 0, 0, low - y, high - y, 0.02f, WHITE); sheen(m, from, 0.45f); }
    private static final float BLADE_LONG = 3.0f, SPEAR_LONG = 3.3f;
    /** It stands with its point in the ground at x, z. It rings, and from {@code melt} 0..1 on it runs down itself into a puddle, from the top. */
    private static void stuck(MagicMesh m, PaintFigure f, float tall, float x, float z, float way, float roll, float e, float melt, int salt) {
        float ring = 0.07f * sin(e * 2.6f) * (1 - smooth(e / 6)), a = way + ring, c = cos(a), s = sin(a), px = x + 0.22f * c, py = G + 0.35f * s, fx = px - c * tall, fy = py - s * tall, cut = mix(fy + 0.4f, G, melt);
        if (melt < 0.97f) solid(m, f, fx, fy, z, a, roll, 1, G, cut); hole(m, x, z, e, salt);
        if (melt > 0) { float k = clamp((fy - cut) / Math.max(0.1f, fy - py)), X = mix(fx, px, k), w = 0.17f * (1 - melt) + 0.05f; if (melt < 0.97f) { bead(m, X, Math.min(cut, fy), z, w * 1.25f); for (int i = 0; i < 3; i++) { float q = frac(e * 0.22f + rnd(i, salt)); bead(m, mix(X, px, q) + 0.10f * (i - 1), mix(cut, G, q * q), z + 0.10f * (1 - i), 0.06f); } } }
        pool(m, x, z, 0.85f * smooth(melt * 1.4f) * (1 - smooth((melt - 1.1f) / 0.6f)), 0.10f, e, salt, 0.5f);
    }
    private static void hole(MagicMesh m, float x, float z, float e, int salt) { scar(m, x, z, 1.0f, e, 1 - smooth((e - 8) / 5), salt); ringDust(m, x, z, 0.8f, e, 9, 6, salt + 3); }
    /** What still runs off a thing that flies: a tail of liquid that thins, tears and lets go beads. */
    private static void tail(MagicMesh m, float x, float y, float z, float dy, float long_, float w, float t, int salt) {
        long_ = Math.min(long_, x - 2.4f); if (long_ < 0.3f) return;
        for (int k = 0; k <= 7; k++) { float f = k / 7f, r = w * (1 - f) * (0.75f + 0.45f * sin(f * 13 - t * 1.3f + salt)) + 0.004f; to(x - long_ * f, y + dy * f + 0.05f * sin(f * 9 + t * 0.8f + salt) * f, z + 0.05f * cos(f * 8 - t * 0.7f + salt) * f, k == 7 ? 0 : r); } rope(m, 2, t, 0, salt);
        for (int i = 0; i < 5; i++) { float q = frac(t * 0.21f + rnd(i, salt)); bead(m, x - long_ * (0.5f + 0.9f * q), y + dy * q + 0.2f * (rnd(i, salt + 1) - 0.5f) - 0.5f * q * q, z + 0.25f * (rnd(i, salt + 2) - 0.5f), w * 0.6f * (1 - q)); }
    }
    /** Out of the open hand: a lump of metal swells over the palm and pours up into what will fly. Each piece is gone from here at the tick it is let go (kind 0 swords, 4 balls, 5 spears, 9 slivers). */
    private static void pour(MagicMesh m, float t, int kind) {
        int many = kind == 4 ? 7 : kind == 9 ? 4 : 3; float still = 0;
        for (int i = 0; i < many; i++) {
            float go = kind == 4 ? i : kind == 9 ? 1 : 2 + 2 * i, own = ease((t + 1) / (go + 0.6f)), k = i - (many - 1) * 0.5f; if (t >= go) continue; still = 1;
            if (kind == 4) { float a = k * 0.42f; bead(m, HX + 0.5f, HY + 0.02f + 0.20f * cos(a), HZ + 0.30f + 0.34f * sin(a), (0.04f + 0.04f * own)); continue; }
            float x = kind == 9 ? HX + 0.2f : -1.1f, y = kind == 9 ? HY + 0.12f : kind == 0 ? 1.45f : 1.35f, z = kind == 9 ? HZ - 0.5f + 0.10f * k : k * (kind == 0 ? 0.7f : 0.8f);
            for (int j = 0; j <= 7; j++) { float f = j / 7f * own, w = (kind == 9 ? 0.03f : 0.10f) * (1 - 0.5f * f) * (0.8f + 0.4f * sin(f * 11 - t * 1.4f + i)) * (1 - 0.7f * smooth((t - go + 1.2f) / 1.2f)); to(mix(HX, x, f) - 0.25f * sin(PI * f), mix(HY, y, f * f * (1.6f - 0.6f * f)), mix(HZ, z, f), j == 7 ? 0.3f * w : w); } rope(m, 3, t, 0, i);
            if (own > 0.5f && kind != 9) solid(m, kind == 0 ? BLADE : SPEAR, x, y, z, 0.06f, i * 0.9f, 0.2f + 0.8f * smooth((own - 0.5f) * 2), -9, 9);
        }
        float lump = (0.17f + 0.03f * sin(t * 1.7f)) * (kind == 9 ? 0.5f : 1) * (still > 0 ? 1 - 0.5f * clamp(t / 6) : 0); if (lump > 0.02f) { bead(m, HX + 0.1f, HY + 0.10f, HZ, lump); beads(m, HX, HY, HZ, t, 7, 5, 0.6f, 0.3f, 0.05f, 233); }
    }
    /** A sword without a hand. It dives in from above his head, goes through, turns over on the far side, hangs there point down for a breath, and comes down by itself. */
    private static void blade(MagicMesh m, float t, float dur, float len, int salt) {
        float A = len / 2.2f, side = salt % 3 - 1, roll = 0.35f + 0.3f * side, up = 1.3f;
        if (t < A) { float f = t / A, x = 2.2f * t, y = up * (1 - f) * (1 - f), way = -2 * up * (1 - f) / len; solid(m, BLADE, x - BLADE_LONG, y - way * BLADE_LONG, 0, way, roll, 1, G, 9); tail(m, x - BLADE_LONG + 0.2f, y - way * BLADE_LONG, 0, 0.1f, 1.7f, 0.055f, t, salt); return; }
        float q = smooth((t - A) / 5), fall = clamp((t - A - 6.5f) / 1.5f), way = q * PI * 1.5f - 0.10f * side, X = len + 0.5f + 0.55f * side, Z = side * 0.8f * q;
        if (fall < 1) { float cx = mix(len + 0.8f, X, q) + 1.6f * sin(PI * q), cy = 2.5f * q + 0.06f * sin(t * 0.8f + salt) - (1.6f - G) * fall * fall, s = sin(way), c = cos(way); solid(m, BLADE, cx - c * BLADE_LONG * 0.5f, cy - s * BLADE_LONG * 0.5f, Z, way, roll + 1.2f * ease(q), 1, G, 9); if (q < 0.9f) tail(m, cx - c * 1.5f, cy - s * 1.5f, Z, -0.7f * q, 1.0f, 0.08f, t, salt); return; }
        stuck(m, BLADE, BLADE_LONG, X, Z, PI * 1.5f - 0.10f * side, roll + 1.2f, t - A - 8, 1.7f * smooth((t - A - 10) / (dur - A - 10)), salt + 240);
    }
    /** A spear: straight, hard, all its weight behind the point. It goes through and stands behind the foe in the ground. */
    private static void spear(MagicMesh m, float t, float dur, float len, float up, int salt) {
        float A = len / 2.2f, side = salt % 3 - 1, X = len + 2.4f + 0.5f * side;
        if (t < A) { float f = t / A, x = 2.2f * t, y = up * (1 - f) * (1 - f), way = -2 * up * (1 - f) / len; solid(m, SPEAR, x - SPEAR_LONG, y - way * SPEAR_LONG, 0, way, 0.4f, 1, G, 9); tail(m, x - SPEAR_LONG + 0.1f, y - way * SPEAR_LONG, 0, 0.05f, 2.2f, 0.07f, t, salt);
            for (int i = 0; i < 3; i++) { float a = TAU * (i + 0.4f * sin(t)) / 3 + 0.5f, l = 1.5f + i * 0.5f; m.point(x - 0.6f, y + 0.30f * sin(a), 0.30f * cos(a), 0.001f, INK); m.point(x - 0.6f - l * 0.4f, y + 0.42f * sin(a), 0.42f * cos(a), 0.028f, INK); m.point(x - 0.6f - l, y + 0.50f * sin(a), 0.50f * cos(a), 0.001f, INK); m.ribbon(SOFT, false, 0, 0.5f); } return; }
        float q = clamp((t - A) / 1.4f), way = -0.62f * q, tx = mix(len, X, q), ty = mix(0, G, q * q); if (q < 1) { solid(m, SPEAR, tx - cos(way) * SPEAR_LONG, ty - sin(way) * SPEAR_LONG, 0, way, 0.4f, 1, G, 9); return; }
        stuck(m, SPEAR, SPEAR_LONG, X, 0, -0.62f, 0.4f, t - A - 1.4f, 1.7f * smooth((t - A - 9) / Math.max(4, dur - A - 9)), salt + 250);
    }
    /** What it does to the one it hits: hard strokes, and metal thrown on behind him. */
    private static void struck(MagicMesh m, float t, float dur, int kind) { wedge(m, 0, 0.1f, 0, kind == 0 ? 1.3f : 1.0f, t); beads(m, 0, 0.1f, 0, t, dur, 11, 1.9f, 0.7f, 0.12f, 260); if (kind != 0) for (int i = 0; i < 6; i++) { float a = TAU * (i + rnd(i, 264)) / 6, g = ease(t / 2) * (1 - smooth((t - 2) / 4)); to(0, 0.1f, 0, 0.09f * g); to(0.5f * g * cos(a), 0.1f + 0.45f * g * sin(a), 0.4f * g * sin(a + 1), 0.06f * g); to(1.0f * g * cos(a), 0.1f + 0.75f * g * sin(a), 0.8f * g * sin(a + 1), 0); rope(m, 2, t, 1, i); } }

    // ------------------------------------------------------------------ Silver Bullet
    /** One ball, heavy as a fist, so fast that it is drawn long; a hard stroke of ink where it was. */
    private static void bullet(MagicMesh m, float t, float dur, float len) {
        float A = len / 2.6f, x = 2.6f * t; if (t >= A) return; float f = t / A, b = (1 - f) * (1 - f), y = (HY + 0.35f) * b, z = HZ * 0.6f * b, l = Math.min(2.6f, x);
        m.point(x, y, z, 0.05f, INK); m.point(x - l * 0.5f, y, z, 0.035f, INK); m.point(x - l, y, z, 0.001f, INK); m.ribbon(SOFT, false, 0, 0.5f);
        to(x + 0.16f, y, z, 0.05f); to(x + 0.06f, y, z, 0.135f); to(x - 0.10f, y, z, 0.14f); to(x - 0.34f, y, z, 0.07f); to(x - 0.95f, y, z, 0); rope(m, 4, t, 0.6f, 1); bead(m, x - 1.4f, y - 0.05f, z + 0.04f, 0.05f);
    }
    /** It flattens like lead: a coin with a torn rim, that peels off and drops. */
    private static void dent(MagicMesh m, float t, float dur) {
        float g = ease(t / 1.1f), off = smooth((t - 2.5f) / 3), y = -0.02f * Math.max(0, t - 3) * (t - 3), r = 0.34f * g * (1 - off); wedge(m, 0, 0, 0, 0.62f, t);
        if (r > 0.02f) { m.facing(0, 0, 0, SEE); for (int i = 0; i < 6; i++) { float a = TAU * (i + 0.5f * rnd(i, 270)) / 6, c = cos(a), s = sin(a), l = r * (0.9f + 0.7f * rnd(i, 271)); to(SEE[0] * 0.1f, y, SEE[2] * 0.1f, r * 0.42f); to((SEE[3] * c + SEE[6] * s) * l * 0.6f, y + (SEE[7] * s) * l * 0.6f, (SEE[5] * c + SEE[8] * s) * l * 0.6f, r * 0.30f); to((SEE[3] * c + SEE[6] * s) * l, y + SEE[7] * s * l, (SEE[5] * c + SEE[8] * s) * l, 0.01f); rope(m, 2, t, 0.3f, i); } }
        beads(m, 0, 0, 0, t, dur, 6, 1.2f, 0.5f, 0.09f, 272);
    }
    /** The last gap over his head shuts at once. */
    private static float snap(float k) { return k > 0.86f ? 1 : k; }

    // ------------------------------------------------------------------ Quicksilver Pool (pewter)
    /** It seeps up out of the ground, crawls outward in tongues and lies there, thick as porridge. Every second it heaves once: a ring runs outward, fingers come up and feel for ankles. */
    private static void puddle(MagicMesh m, float t, float dur, float r) {
        float out = 1 - (float) Math.pow(1 - clamp((t + 0.5f) / 8), 2), back = smooth((t - dur + 9) / 9), R = r * 0.95f * out * (1 - 0.75f * back), e = t % 20; boolean live = t < dur - 8; float heave = live ? sin(PI * clamp(e / 9)) : 0;
        pool(m, 0, 0, R, (0.13f + 0.03f * heave) * (1 - back), t, 5, 0.8f);
        for (int i = 0; i < 6; i++) { float a = TAU * (i + 0.6f * rnd(i, 320)) / 6, own = ease((t - 3 - 2 * rnd(i, 321)) / 7), l = r * (0.92f + 0.28f * rnd(i, 322)) * own * (1 - back); if (own <= 0 || back >= 1) continue; for (int k = 0; k <= 5; k++) { float f = k / 5f, d = mix(R * 0.7f, l, f), A = a + 0.22f * sin(f * 4 + i * 2); to(cos(A) * d, G + 0.03f, sin(A) * d, (0.26f * (1 - f) + 0.07f + (k == 4 ? 0.09f : 0)) * (k == 5 ? 0.3f : 1) * (1 - back)); } rope(m, 3, t, 0.2f, i); }
        if (live && e < 9) { float q = e / 9, d = r * 0.95f * ease(q); for (int i = 0; i <= 26; i++) { int k = i % 26; float a = TAU * i / 26, D = Math.min(R, d) * (1 + 0.06f * sin(k * 2.7f)); to(cos(a) * D, G + 0.13f, sin(a) * D, 0.20f * (1 - q) * Math.min(1, q * 6 + 0.2f) * (0.7f + 0.5f * rnd(k, 324))); } rope(m, 3, t, 0, 9); }
        if (live) for (int i = 0, n = m.some(9, 6); i < n; i++) { int go = i + n * (int) (t / 20); float s = (e - 1 - 3 * rnd(i, 325)) / 11; if (s <= 0 || s >= 1) continue; float a = TAU * (i + 0.7f * rnd(go, 326)) / n, d = r * (0.25f + 0.55f * rnd(go, 327)), h = (0.75f + 0.65f * rnd(go, 328)) * ease(s * 3) * (1 - smooth((s - 0.55f) / 0.45f)), x = cos(a) * d, z = sin(a) * d, b = a + 2.2f; if (h < 0.05f) continue; for (int k = 0; k <= 5; k++) { float f = k / 5f, g = 0.42f * f * f; to(x + cos(b) * g * h, G + 0.08f + h * sin(f * 2.1f), z + sin(b) * g * h, (0.17f * (1 - f) + 0.045f + (k == 4 ? 0.03f : 0)) * (k == 5 ? 0.3f : 1)); } rope(m, 3, t, 0, i + 4); }
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float q = frac(t * 0.05f + rnd(i, 330)), a = TAU * rnd(i + n * (int) (t * 0.05f + rnd(i, 330)), 331), d = R * 0.7f * (float) Math.sqrt(rnd(i, 332)); if (q < 0.8f) bead(m, cos(a) * d, G + 0.06f, sin(a) * d, 0.17f * smooth(q / 0.7f) * out * (1 - back)); }
        if (t < 10) ringDust(m, 0, 0, r * 0.8f, t, 10, 9, 334); if (back > 0) beads(m, 0, G + 0.15f, 0, t - dur + 9, 10, 14, r * 0.7f, 0.25f, 0.10f, 336);
    }

    // ------------------------------------------------------------------ Silver Needles (pewter)
    /** One splinter: long, crooked where it set, thin as a finger. It stays in and weeps. */
    private static void sliver(MagicMesh m, float t, float dur, float len, int salt) {
        float A = len / 1.8f, x = Math.min(1.8f * t, len + 0.35f), f = clamp(t / A), b = (1 - f) * (1 - f), y = (HY + 0.1f) * b, z = (HZ - 0.5f) * b, e = t - A, melt = smooth((e - 3) / 5), l = 1.6f * (1 - melt); if (melt >= 1) return; if (e > 2) y -= 0.05f * (e - 2) * (e - 2);
        to(x - l, y, z, 0.004f); to(x - l * 0.72f, y + 0.045f, z, 0.045f); to(x - l * 0.45f, y - 0.03f, z + 0.03f, 0.065f); to(x - l * 0.30f, y, z, 0.115f); to(x - l * 0.22f, y, z, 0.075f); to(x, y, z, 0.002f); rope(m, 2, t, 1, salt);
        if (e < 0) { m.point(x - 1.2f, y, z, 0.03f, INK); m.point(x - 2.0f, y, z, 0.02f, INK); m.point(x - 3.0f, y + 0.05f, z, 0.001f, INK); m.ribbon(SOFT, false, 0, 0.5f); for (int i = 0; i < 3; i++) { float q = frac(t * 0.3f + i / 3f); bead(m, x - 1.3f - 1.3f * q, y - 0.35f * q * q, z, 0.045f * (1 - q)); } }
        else for (int i = 0; i < 3; i++) { float q = frac(e * 0.16f + i / 3f); bead(m, x - 0.35f, y - 0.05f - 1.2f * q * q, z, 0.045f * (1 - q)); }
    }
    private static void prick(MagicMesh m, float t, float dur) { wedge(m, 0, 0, 0, 0.85f, t); beads(m, 0, 0, 0, t, Math.min(dur, 12), 6, 0.9f, 0.35f, 0.075f, 340); }

    // ------------------------------------------------------------------ Mercury Whip (pewter)
    private static float qx, qy, qz;
    private static void lash(float f, float L, float t, float head) { float b = (1 - f) * (1 - f), swing = 1 - head, slack = smooth((t - 5) / 5); qx = HX + (L - HX) * f; qy = (HY + 0.75f * swing) * b + swing * 1.9f * sin(PI * f * 0.8f) + 0.22f * sin(f * 7.5f - t * 1.5f) * f * (1 - f) * 3 * (1 - slack) - slack * (0.35f + 1.1f * sin(PI * f)) * (0.4f + 0.6f * f); qz = HZ * b + swing * 2.6f * sin(PI * f * 0.75f) + 0.30f * sin(f * 6 - t * 1.1f + 1) * f * (1 - f) * 3; qy = Math.max(qy, G + 0.09f); }
    /** A rope of metal thrown over the shoulder; its end is a lump that sets the moment it lands and has corners. Then it lies there, heavy, and crawls home. */
    private static void whip(MagicMesh m, float t, float dur, float len) {
        float head = ease((t + 0.8f) / 2.6f), back = smooth((t - 8) / 9), L = mix(HX, len, head * (1 - 0.92f * back)), left = 1 - smooth((t - dur + 2.5f) / 2.5f), hit = t - 1.7f; int c = 15;
        for (int i = 0; i <= c; i++) { float f = i / (float) c; lash(f, L, t, head); to(qx, qy, qz, (0.060f + 0.055f * f + 0.030f * sin(f * 19 - t * 1.6f) * (0.4f + f)) * left * (i == c ? 0.6f : 1)); } rope(m, 4, t, 0.1f, 2);
        lash(1, L, t, head); float set = smooth(hit / 0.6f) * (1 - smooth((t - 7) / 2)), w = (0.24f + 0.05f * set) * left * (1 - 0.6f * back); float X = qx, Y = qy, Z = qz; to(X - w * 1.3f, Y, Z, w * 0.3f); to(X - w * 0.6f, Y, Z, w); to(X + w * 0.35f, Y, Z, w * 0.95f); to(X + w * 1.0f, Y, Z, w * 0.25f); rope(m, set > 0.5f ? 2 : 4, t, set, 3);
        if (set > 0.05f) for (int i = 0; i < 8; i++) { float a = TAU * i / 8 + 0.3f, s = w * 0.7f, l = (0.30f + 0.18f * (i % 2)) * set, y = sin(a), z = cos(a); to(X, Y + y * s, Z + z * s, 0.10f * set); to(X + 0.12f * l, Y + y * (s + l), Z + z * (s + l), 0.002f); rope(m, 2, t, 1, i); }
        for (int i = 0, k = m.some(9, 5); i < k; i++) { float f = 0.35f + 0.6f * (i + rnd(i, 350)) / k, e = t - 1.0f - 2 * rnd(i, 351); if (e <= 0 || e > 9) continue; lash(f, L, 1.6f, 0.9f); bead(m, qx, Math.max(G + 0.05f, qy + 0.10f * e - 0.035f * e * e), qz + 0.07f * e * (rnd(i, 352) - 0.3f), 0.07f * (1 - smooth((e - 6) / 3))); }
        if (hit > 0) { wedge(m, len, 0, 0, 1.35f, hit); for (int i = 0; i < 12; i++) { float a = TAU * (i + rnd(i, 354)) / 12, v = 0.4f + 0.7f * rnd(i, 355), d = v * 1.5f * ease(hit / 8); drop(m, len + 0.5f * d, sin(a) * d + 0.06f * hit - 0.02f * hit * hit, cos(a) * d, 0.05f, 0.1f * sin(a), 0.1f * cos(a), 0.085f * (1 - smooth((hit - 5) / 5))); } ringDust(m, len, 0, 0.9f, hit - 0.5f, 9, 6, 357); }
    }

    // ------------------------------------------------------------------ Silver Skate (pewter)
    /** A strip of metal shoots ahead over the ground and carries him; behind him it draws up into beads, at its end it rears up once and falls. */
    private static void skate(MagicMesh m, float t, float dur, float len) {
        float head = len * ease((t + 1) / 2.2f), tail = len * smooth((t - 3) / (dur - 8)), left = 1 - smooth((t - dur + 4) / 4), end = len + 0.5f; int c = 20;
        for (int side = 0; side < 3; side++) { for (int i = 0; i <= c; i++) { float f = i / (float) c, x = mix(tail, head + 0.5f, f), edge = side - 1, w = 0.46f * Math.min(1, f * 5 + 0.1f) * Math.min(1, (1 - f) * 6 + 0.2f) * (1 + 0.16f * sin(x * 2.3f)), z = edge * w + 0.10f * sin(x * 0.9f), run = 0.35f * sin(x * 4.2f - t * 1.2f + edge); float l = 1 / (float) Math.sqrt(1 + run * run + 0.2f * edge * edge); mirror(m, x, G + 0.03f, z, run * l, l, 0.45f * edge * l, 0.10f * sin(x * 2 + edge)); m.node(x, G + 0.03f + (side == 1 ? 0.03f : 0), z, U, W, WHITE); } }
        m.net(KIT, false, c + 1);
        for (int s = -1; s <= 1; s += 2) { for (int i = 0; i <= 14; i++) { float f = i / 14f, x = mix(tail, head + 0.5f, f), k = Math.max(0, 1 - Math.abs(x - head) / 3.5f); to(x, G + 0.05f + 0.35f * k * k * (1 - smooth((t - 3) / 6)), s * (0.48f + 0.55f * k * k) * Math.min(1, f * 5 + 0.1f) + 0.10f * sin(x * 0.9f), (0.06f + 0.03f * sin(x * 5 - t) + 0.11f * k * (1 - smooth((t - 4) / 6))) * left * Math.min(1, f * 8) * (i == 14 ? 0.3f : 1)); } rope(m, 3, t, 0, s + 3); }
        float rear = ease((t - 1) / 2.5f) * (1 - smooth((t - 5) / 7)); if (rear > 0.02f) for (int i = 0; i < 5; i++) { float a = (i - 2) * 0.40f, h = (0.95f + 0.45f * rnd(i, 360)) * rear * (i == 2 ? 0.6f : 1); for (int k = 0; k <= 5; k++) { float f = k / 5f, d = 1.35f + 0.65f * h * f * f; to(len + cos(a) * d, G + h * sin(f * 1.9f), sin(a) * d * 1.2f, (0.36f * (1 - f) * (1 - 0.4f * f) + 0.06f) * (k == 5 ? 0.3f : 1) * (0.4f + 0.6f * rear)); } rope(m, 3, t, 0, i + 6); }
        for (int i = 0, k = m.some(20, 10); i < k; i++) { float x = len * (i + rnd(i, 362)) / k, e = t - 3 - (dur - 8) * x / len; if (e <= 0) continue; bead(m, x, G + 0.06f, 0.5f * (rnd(i, 363) - 0.5f), (0.05f + 0.07f * rnd(i, 364)) * ease(e / 2) * (1 - smooth((t - dur + 3) / 3))); }
        for (int i = 0, k = m.some(14, 7); i < k; i++) { float x = len * (i + 0.5f) / k, e = t - 2.0f * x / len, s = i % 2 == 0 ? 1 : -1; if (e <= 0 || e > 8) continue; float v = 0.10f + 0.10f * rnd(i, 366); drop(m, x + 0.10f * e, G + 0.1f + (0.20f + 0.12f * rnd(i, 367)) * e - 0.040f * e * e, s * (0.5f + v * e), 0.06f, 0.06f, 0.06f * s, 0.07f * (1 - e / 8)); if (i % 2 == 0) dust(m, x, G + 0.2f + 0.05f * e, s * (0.6f + 0.1f * e), 0.3f + 0.05f * e, i, 0.5f * (1 - e / 8)); }
    }

    // ------------------------------------------------------------------ Silver Dome (pewter)
    /** The mod's dome; round its foot a rampart of heavy waves that climb it, fall back and climb again. */
    private static void dome(MagicMesh m, float t, float dur, float r) {
        float end = dur - 12, shut = snap(smooth(t / 7)), gone = smooth((t - end) / 6), foot = (float) Math.sqrt(Math.max(0.2f, r * r - 0.64f)), up = ease((t + 0.5f) / 4) * (1 - gone), left = 1 - smooth((t - dur + 4) / 4); boolean mine = Math.abs(m.eye(0)) < 0.7f && Math.abs(m.eye(2)) < 0.7f && m.eye(1) > 1 && m.eye(1) < 2.2f;
        Dome.glass(m, 0.8f, r, shut, 0.4f * (1 - smooth((t - 7) / 5)), 1 - gone, 0xFF4A5058, 0x20505860, 0xFF5A626B);
        for (int i = 0; i <= 28; i++) { int k = i % 28; float a = TAU * i / 28; to(cos(a) * foot, G + 0.07f, sin(a) * foot, (0.19f + 0.05f * sin(k * TAU / 28 * 5) + 0.03f * sin(t * 0.25f + k * 1.9f)) * Math.min(1, (t + 0.5f) / 3) * left); } rope(m, 3, t, 0.1f, 1);
        for (int i = 0; i < 9; i++) { float a = TAU * (i + 0.5f * rnd(i, 371)) / 9, w = 0.5f + 0.5f * sin(t * 0.14f + i * 2.4f), tall = (0.35f + 0.85f * w + (t < 9 ? 0.7f * sin(PI * clamp(t / 9)) : 0)) * up; if (mine) tall = Math.min(tall, 0.75f); if (tall < 0.05f) continue;
            for (int k = 0; k <= 6; k++) { float f = k / 6f, el = (float) Math.asin(Math.min(0.99f, Math.max(-0.99f, (tall * f - 0.8f) / r))), R = cos(el) * r * 1.03f, A = a + 0.42f * f * f; to(cos(A) * R, G + tall * sin(f * 2.0f), sin(A) * R, (0.40f * (1 - f) * (1 - 0.4f * f) + 0.06f) * (k == 6 ? 0.3f : 1) * (0.5f + 0.5f * up)); } rope(m, 3, t, 0, i + 3); }
        // two belts that slide over it, never at the height of his eyes
        for (int b = 0; b < 2; b++) { float own = smooth((t - 6 - 3 * b) / 5) * (1 - gone); if (own < 0.02f) continue; for (int i = 0; i <= 13; i++) { float f = i / 13f, A = 2.6f * f * own + b * 3.3f + t * 0.022f * (b == 0 ? 1 : -1), el = 0.72f + 0.10f * b + 0.16f * sin(A * 2 + b), R = cos(el) * r * 1.02f; to(cos(A) * R, 0.8f + sin(el) * r * 1.02f, sin(A) * R, (0.10f * sin(PI * f) + 0.035f * sin(f * 17 - t * 0.3f)) * own + 0.002f); } rope(m, 3, t, 0, b + 15); }
        ringDust(m, 0, 0, r, t, 10, 11, 374); if (t > end) { beads(m, 0, G + 0.5f, 0, t - end, 12, 20, r * 1.25f, 0.7f, 0.13f, 376); ringDust(m, 0, 0, r, t - end - 3, 8, 8, 379); }
    }

    // ------------------------------------------------------------------ Silver Shackles (pewter)
    private static final float[] AT = {-0.78f, -0.20f, 0.38f};
    /** A rope of metal is thrown at him, breaks into three bands that go round him, and sets: hard collars with a lock, and four bars from them into the ground. */
    private static void shackles(MagicMesh m, float t, float dur, float len) {
        float head = ease((t + 0.6f) / 2.2f), torn = smooth((t - 4) / 5), wrap = smooth((t - 1.2f) / 3.2f), set = smooth((t - 5) / 0.8f), e = t - dur + 11, off = Math.max(0, e), left = 1 - smooth((e - 7) / 4);
        if (torn < 1) { for (int i = 0; i <= 11; i++) { float f = i / 11f, x = mix(mix(HX, len, torn), mix(HX, len - 0.3f, head), f), g = (x - HX) / (len - HX), b = (1 - g) * (1 - g); to(x, HY * b + 0.45f * sin(PI * g) * (1 - head) - 0.9f * torn * sin(PI * f) + 0.06f * sin(x * 3 - t * 1.5f), HZ * b + 0.08f * sin(x * 2.2f + t), (0.095f + 0.035f * sin(x * 4.5f - t * 1.8f)) * (1 - 0.5f * torn) * (head < 1 ? i == 10 ? 1.7f : i == 11 ? 0.15f : 1 : 1)); } rope(m, 4, t, 0, 1); for (int i = 0; i < 6; i++) { float q = (t - 4 - 3 * rnd(i, 380)) / 6; if (q > 0 && q < 1) bead(m, mix(HX, len, 0.35f + 0.6f * i / 6), Math.max(G + 0.05f, -0.2f - 1.3f * q * q), 0.1f, 0.08f * (1 - smooth((q - 0.7f) / 0.3f))); } }
        float snap = set * (1 - smooth((t - 5) / 4)), y0 = off * off * 0.03f;
        for (int b = 0; b < 3; b++) {
            float R = (b == 0 ? 0.40f : b == 1 ? 0.52f : 0.56f) * (1 + 0.5f * (1 - set) - 0.05f * snap), own = clamp(wrap * 1.3f - 0.15f * b), tilt = 0.10f * (b - 1), y = Math.max(G + 0.10f, AT[b] - y0 * (1 + 0.3f * b)); if (own <= 0.02f || left <= 0) continue;
            for (int part = 0; part < (off > 0 ? 2 : 1); part++) { int c = off > 0 ? 7 : 14; float push = off > 0 ? (part == 0 ? -1 : 1) * 0.09f * off : 0; for (int i = 0; i <= c; i++) { float f = off > 0 ? (part + i / (float) c) * 0.5f : i / 14f * own, a = PI + TAU * f + b * 0.7f, w = (0.105f + 0.05f * (1 - set) * sin(f * 21 - t)) * left; to(len + cos(a) * R + push * cos(PI * 0.5f + b * 0.7f), y + tilt * cos(a) + (1 - set) * 0.12f * sin(a * 2 + t), sin(a) * R + push, (i == 0 || i == c) && (own < 1 || off > 0) ? w * 0.3f : w); } rope(m, set > 0.5f ? 2 : 4, t, set, b); }
            if (set > 0.1f && off <= 0) { float a = PI + b * 0.7f + 0.35f, x = len + cos(a) * R * 1.1f, z = sin(a) * R * 1.1f; to(x, y - 0.20f * set, z, 0.07f); to(x, y - 0.13f * set, z, 0.17f * set); to(x, y + 0.13f * set, z, 0.17f * set); to(x, y + 0.20f * set, z, 0.07f); rope(m, 2, t, 1, b + 5); }
        }
        float bars = ease((t - 5) / 2) * (off > 0 ? 1 - smooth(off / 5) : 1); if (bars > 0.02f) for (int i = 0; i < 4; i++) { float a = PI * 0.25f + PI * 0.5f * i + 0.2f, c = cos(a), s = sin(a), y = i % 2 == 0 ? 0.38f : -0.20f; for (int k = 0; k <= 3; k++) { float f = k / 3f * bars, d = 0.5f + 0.85f * f; to(len + c * d, mix(y, G - 0.05f, f * f * 0.3f + f * 0.7f), s * d, (0.055f + 0.05f * f) * (off > 0 ? bars : 1)); } rope(m, 2, t, 1, i); if (t > 6 && t < 7 + 9) dust(m, len + c * 1.35f, G + 0.15f + 0.03f * (t - 6), s * 1.35f, 0.25f + 0.05f * (t - 6), i, 0.6f * (1 - (t - 6) / 10)); pool(m, len + c * 1.35f, s * 1.35f, 0.26f * bars, 0.09f, t, i + 5, 0); }
        if (t > 4.8f) { wedge(m, len, 0.1f, 0, 1.0f, t - 5); scar(m, len, 0, 1.3f, t - 5, left, 385); } if (t > 1 && t < 14) { beadsAt(m, len, t - 1.4f, 386); } if (off > 0) beadsAt(m, len, off, 388);
    }
    private static void beadsAt(MagicMesh m, float x, float e, int salt) { if (e > 0) beads(m, x, 0, 0, e, 11, 12, 1.5f, 0.6f, 0.10f, salt); }

    // ------------------------------------------------------------------ the waves (the plain pages 14 .. 17 and the last one)
    private static boolean mine(MagicMesh m) { return Math.abs(m.eye(0)) < 0.7f && Math.abs(m.eye(2)) < 0.7f && Math.abs(m.eye(1) - G - 1.5f) < 0.75f; }
    /** The side of a breaking wave, from its back foot over the crest and the lip into the hollow and to its front foot: along its way, height; and the same wave as a round swell. */
    private static final float[] BS = {-1.55f, -1.0f, -0.55f, -0.18f, 0.16f, 0.50f, 0.74f, 0.50f, 0.16f, 0.14f, 0.55f}, BY1 = {0, 0.20f, 0.56f, 0.90f, 1.0f, 0.90f, 0.66f, 0.76f, 0.62f, 0.24f, 0}, HS = {-1.4f, -1.05f, -0.72f, -0.40f, -0.12f, 0.14f, 0.40f, 0.62f, 0.84f, 1.08f, 1.3f}, HY1 = {0, 0.16f, 0.46f, 0.80f, 0.98f, 0.98f, 0.84f, 0.62f, 0.36f, 0.13f, 0};
    /** How far each row of the skin looks up or down beside its slope: the bands of sky and land that lie along a wave. */
    private static final float[] BN = {0.05f, 0.30f, 0.02f, 0.26f, -0.04f, 0.10f, 0.02f, 0, 0.12f, -0.05f, 0.10f};
    private static int way; private static float bR, bA, bB, bH, bT, bC; private static int bK; private static float wx, wy, wz, sx, sz;
    private static float tall(float u) { float a = TAU * u; return bH * (way == 0 ? Math.min(1, 9 * u * (1 - u) + 0.15f) * (0.88f + 0.12f * sin(u * 5 + bK - bT * 0.2f)) : bB - bA < 6.2f ? Math.min(1, 8 * u * (1 - u) + 0.12f) * (0.84f + 0.12f * sin(u * 8 + bK) + 0.06f * sin(u * 17 - bT * 0.3f + bK)) : 0.74f + 0.17f * sin(a * 5 + bK * 2.1f + bT * 0.03f) + 0.13f * sin(a * 8 + bK - bT * 0.05f)); }
    /** The point u 0..1 along the wave, s before its line, y high. */
    private static void at(float u, float s, float y) { if (way == 0) { float z = bA + (bB - bA) * u, q = 2 * u - 1; wx = bR - 1.1f * q * q + s; wy = y; wz = z; sx = 1; sz = 0; } else { float a = bA + (bB - bA) * u, r = Math.max(0.15f, bR + way * s); sx = cos(a) * way; sz = sin(a) * way; wx = cos(a) * r; wz = sin(a) * r; wy = y; } wy += G; }
    /**
     * One breaking wave as one skin of metal, ink under its lip, its crest torn into claws that let go beads. {@code dir} 1 = a ring that runs outward, -1 = one that runs in, 0 = a straight one that runs along x
     * (then from and to are its two ends across). {@code curl} 0 a swell .. 1 it breaks.
     */
    private static void breaker(MagicMesh m, int dir, float R, float from, float to, int seg, float h, float curl, float t, int claws, int salt) {
        if (h < 0.06f) return; way = dir; bR = R; bA = from; bB = to; bH = h; bT = t; bC = curl; bK = salt; boolean ring = dir != 0 && to - from > 6.2f; float ink = 0.03f + 0.035f * h;
        for (int j = 0; j <= 10; j++) { int p = Math.max(0, j - 1), q = Math.min(10, j + 1); float s = mix(HS[j], BS[j], curl), y = mix(HY1[j], BY1[j], curl), ds = mix(HS[q], BS[q], curl) - mix(HS[p], BS[p], curl), dy = mix(HY1[q], BY1[q], curl) - mix(HY1[p], BY1[p], curl), l = 1 / (float) Math.sqrt(ds * ds + dy * dy), ns = -dy * l, ny = ds * l;
            for (int i = 0; i <= seg; i++) { float u = (ring ? i % seg : i) / (float) seg, k = tall(u); at(u, s * k, y * k + 0.01f); float along = (dir == 0 ? to - from : (to - from) * R) * (ring ? Math.round(R * 1.1f) / (R * 1.1f) : 1), run = BN[j] * (0.95f + 0.22f * sin(u * along * 1.1f + j * 0.7f + salt)) + 0.085f * sin(u * along * 2.3f + y * 4 - t * 0.35f + salt); mirror(m, wx, wy, wz, sx * ns - sz * run * 2, ny, sz * ns + sx * run * 2, run); m.node(wx, wy, wz, U, W, j < 7 || curl < 0.4f ? WHITE : LAKE); } }
        m.net(KIT, false, seg + 1);
        for (int o = 0; o < 2; o++) for (int i = 0; i <= seg; i++) { float u = (ring ? i % seg : i) / (float) seg, k = tall(u); at(u, (mix(HS[6], BS[6], curl) + (o == 0 ? 0 : 0.02f)) * k, mix(HY1[6], BY1[6], curl) * k - (o == 0 ? 0 : ink * curl)); m.node(wx + sx * 0.012f, wy, wz + sz * 0.012f, WU, WV, INK); } m.net(KIT, false, seg + 1);
        if (curl > 0.35f) for (int i = 0; i < claws; i++) { float u = (i + 0.2f + 0.6f * rnd(i, salt)) / claws, k = tall(u), g = (curl - 0.35f) / 0.65f, l = k * (0.22f + 0.24f * rnd(i, salt + 1)) * g, w = k * 0.075f * (0.7f + 0.6f * rnd(i, salt + 2)); if (k < 0.3f) continue;
            at(u, BS[5] * k, BY1[5] * k); float X = wx, Y = wy, Z = wz; for (int j = 0; j <= 4; j++) { float f = j / 4f; to(X + sx * (l * f * 1.25f), Math.max(G + 0.03f, Y + l * (1.05f * f - 1.85f * f * f)), Z + sz * (l * f * 1.25f), w * (j == 0 ? 1.3f : j == 3 ? 0.75f : j == 4 ? 0.12f : 1)); } rope(m, 2, t, 0.3f, i);
            float q = frac(t * 0.13f + rnd(i, salt + 3)), d = l * (1.25f + 1.1f * q), y = Y - l * 0.9f - 1.3f * h * q * q; if (y > G) bead(m, X + sx * d, y, Z + sz * d, w * 0.95f * (1 - 0.5f * q) * g); }
    }

    // ------------------------------------------------------------------ Silver Wave (pewter)
    /** A sweep of the arm lifts a wave out of the ground before the feet; it runs out over the whole cone, gets higher, breaks at its end and falls to pieces. */
    private static void wave(MagicMesh m, float t, float dur, float len) {
        float run = clamp((t + 0.8f) / 5.2f), R = mix(1.3f, len - 0.6f, 1 - (1 - run) * (1 - run) * (1 - run)), fall = smooth((t - 6) / 5), A = 1.06f; boolean mine = mine(m);
        float h = mix(0.7f, 2.3f, ease(run)) * (1 - fall); if (mine) h = Math.min(h, 0.45f + 0.125f * R); breaker(m, 1, R + 1.0f * fall, -A, A, 20, h, smooth((t - 0.6f) / 3.5f), t, 11, 3);
        // what it leaves: tongues that hang back to where it came from, and thin
        for (int i = 0; i < 8; i++) { float a = -A * 0.88f + 1.76f * A * (i + 0.5f * rnd(i, 401)) / 7.5f, back = mix(1.1f, R - 1.2f, smooth((t - 2 - 2 * rnd(i, 402)) / 9)), on = 1 - smooth((t - 12 - 3 * rnd(i, 403)) / 5); if (R - back < 1.0f || on <= 0) continue; for (int k = 0; k <= 5; k++) { float f = k / 5f, d = mix(back, R - 0.8f, f), b = a + 0.10f * sin(f * 5 + i * 2); to(cos(b) * d, G + 0.03f, sin(b) * d, (0.04f + 0.24f * f * (1.35f - f) * 1.4f) * on * (k == 0 || k == 5 ? 0.15f : 1)); } rope(m, 2, t, 0.2f, i); }
        for (int i = 0, k = m.some(12, 7); i < k; i++) { float a = -A + 2 * A * (i + 0.5f) / k, q = (t - 0.5f - 3 * rnd(i, 404)) / 10, d = mix(1.4f, len, rnd(i, 405)); if (q > 0 && q < 1 && d < R) dust(m, cos(a) * d, G + 0.15f + 0.5f * q, sin(a) * d, 0.30f + 0.5f * q, i, 0.6f * (1 - q)); }
        if (t > 6) for (int i = 0, k = m.some(26, 14); i < k; i++) { float a = -A + 2 * A * (i + rnd(i, 406)) / k, e = t - 6 - 2 * rnd(i, 407), q = e / (6 + 3 * rnd(i, 408)); if (e < 0) continue; float d = len * 0.95f + 1.9f * rnd(i, 409) * Math.min(1.2f, q), y = q < 1 ? (0.5f + 1.5f * rnd(i, 411)) * (1 - q) + (0.8f + 3.2f * rnd(i, 412)) * q * (1 - q) : 0; bead(m, cos(a) * d, G + 0.07f + y, sin(a) * d, (0.05f + 0.10f * rnd(i, 410)) * (1 - smooth((t - dur + 5) / 4))); }
    }

    // ------------------------------------------------------------------ Liquid Metal Tide (pewter)
    /** The bed of the flood: a flat stream with a ragged rim, from x0 to x1. */
    private static void bed(MagicMesh m, float x0, float x1, float half, float high, float t, int salt) {
        if (x1 - x0 < 0.4f || high < 0.02f) return; int c = 13;
        for (int j = 0; j < 8; j++) { float v = j == 0 ? -1.04f : j == 7 ? 1.04f : -1 + 2 * (j - 0.5f) / 6; if (j == 1) v = -1; if (j == 6) v = 1; for (int i = 0; i <= c; i++) { float f = i / (float) c, x = mix(x0, x1, f), w = half * Math.min(1, 0.25f + 4 * f) * (0.88f + 0.10f * sin(x * 1.9f + (v < 0 ? 0 : 2) + salt) + 0.06f * sin(x * 4.1f - t * 0.4f)), up = (j == 0 || j == 7) ? 0 : (1 - 0.55f * v * v), wob = sin(x * 1.5f - t * 0.8f + v), z = v * w, y = G + 0.012f + high * up * (1 + 0.25f * wob);
            if (j == 0 || j == 7) m.node(x, G + 0.008f, z, WU, WV, INK); else { float gx = -0.45f * cos(x * 1.5f - t * 0.8f + v), gz = v * 0.8f, l = 1 / (float) Math.sqrt(1 + gx * gx + gz * gz); mirror(m, x, y, z, gx * l, l, gz * l, 0.06f * sin(x * 2.6f + v * 3 - t * 0.5f)); m.node(x, y, z, U, W, LAKE); } } }
        m.net(KIT, false, c + 1);
    }
    /** Both palms push: a flood as wide as three men, three breakers one behind the other on one bed; it runs its whole way, throws itself up at the end and drains. */
    private static void tide(MagicMesh m, float t, float dur, float len) {
        float run = clamp((t + 0.6f) / 9), R = mix(1.2f, len, run * (1.35f - 0.35f * run)), drain = smooth((t - 10) / 11), fall = smooth((t - 10) / 6), up = ease((t + 0.6f) / 3); boolean mine = mine(m);
        bed(m, mix(0.7f, len, drain), R, 1.75f, 0.42f * up * (1 - 0.8f * drain), t, 2);
        for (int k = 0; k < 3; k++) { float x = R - 0.4f - 4.1f * k, h = (2.25f - 0.45f * k) * up * smooth((x - 0.6f) / 2) * (1 - (k == 0 ? fall : smooth((t - 11 + 0.5f * k) / 6))); if (mine) h = Math.min(h, 0.40f + 0.085f * x); breaker(m, 0, x, -1.95f + 0.12f * k, 1.95f - 0.12f * k, 13, h, smooth((t - 1 - k) / 4) * (1 - 0.35f * fall), t, 6 - k, 5 + k); }
        for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 6; i++) { float x = 1.8f + (len - 2.2f) * (i + 0.6f * rnd(i, 420 + s)) / 6, e = (R - x) / (len / 9f); if (R < x || t > 20) continue; float g = t - 9 * (x / len) * 0.8f, h = 0.75f * sin(PI * clamp(g / 6)), z = s * 1.75f; if (g > 0 && g < 6) { for (int k = 0; k <= 4; k++) { float f = k / 4f; to(x + 0.35f * f, G + h * sin(f * 2.2f), z + s * 0.75f * f * f * (0.4f + h), 0.17f * (1 - f) + (k == 3 ? 0.06f : 0.02f)); } rope(m, 2, t, 0, i); } float q = (g - 1) / 9; if (q > 0 && q < 1) dust(m, x, G + 0.15f + 0.6f * q, s * (2.1f + 0.7f * q), 0.35f + 0.6f * q, i, 0.6f * (1 - q)); }
        if (t > 8.6f) { float e = t - 8.6f; splashAt(m, len, e, dur - 8.6f); }
    }
    private static void splashAt(MagicMesh m, float x, float e, float stay) { crown(m, x, 0, 1.3f, 2.4f, e, 11, 10, 425); beads(m, x, G + 0.6f, 0, e, Math.min(stay, 14), 20, 3.0f, 1.5f, 0.15f, 426); ringDust(m, x, 0, 2.2f, e, 10, 8, 427); scar(m, x, 0, 1.7f, e, 1 - smooth((e - 9) / 5), 428); }

    // ------------------------------------------------------------------ Mercury Vortex (pewter)
    /** A whirlpool that stands knee-high out of the ground: a heavy rim, five seas that chase each other down into a black throat; at the end the throat shuts and throws one fat drop up. */
    private static void vortex(MagicMesh m, float t, float dur, float r) {
        float own = ease((t + 0.6f) / 5), end = dur - 9, shut = smooth((t - end) / 5), R = r * (0.35f + 0.65f * own) * (1 - 0.72f * shut), H = r * 0.105f * own * (1 - 0.9f * shut), spin = t * 0.34f + 0.004f * t * t; int s = m.some(26, 16); if (t < dur) {
            for (int i = 0; i < 9; i++) { float f = i == 0 ? 0 : i < 7 ? 0.07f + 0.93f * (float) Math.pow(i / 6f, 1.15f) : i == 7 ? 1.11f : 1.135f, h = i < 7 ? H * (float) Math.pow(f, 1.5f) : i == 7 ? 0 : 0, slope = i < 6 ? 1.5f * H / R * (float) Math.sqrt(f) : i == 6 ? -0.2f : -2.2f;
                for (int k = 0; k <= s; k++) { float a = TAU * (k % s) / s, ph = 3 * (a + 2.0f * (float) Math.log(f + 0.12f) - spin), wob = sin(ph), out = R * f * (1 + 0.05f * sin(a * 4 + i * 0.4f + spin) * f), y = G + 0.015f + Math.max(0, h * (1 + 0.16f * wob)), c = cos(a), d = sin(a), g = 0.55f * cos(ph), nx = -slope * c + g * d, nz = -slope * d - g * c, l = 1 / (float) Math.sqrt(1 + nx * nx + nz * nz);
                    if (i == 8) { m.node(c * R * 1.11f * (1 + 0.05f * sin(a * 4 + 2.8f + spin) * 1.11f), G + 0.008f, d * R * 1.11f * (1 + 0.05f * sin(a * 4 + 2.8f + spin) * 1.11f), U, W, INK); continue; } mirror(m, c * out, y, d * out, nx * l, l, nz * l, 0.05f * wob); m.node(c * out, y, d * out, U, W, i == 0 ? INK : i == 1 ? blend(LAKE, INK, 0.45f) : i < 7 ? LAKE : 0xFF8A9099); } } m.net(KIT, false, s + 1);
            // the five seas in it, each with a torn crest
            for (int i = 0; i < 5; i++) { float A = TAU * i / 5 + spin, w = r * 0.075f * own * (1 - shut); if (w < 0.03f) break; for (int k = 0; k <= 9; k++) { float f = k / 9f, F = mix(1.02f, 0.20f, f), a = A + 1.55f * f, y = H * (float) Math.pow(F, 1.5f) + w * 0.55f; to(cos(a) * R * F, G + y, sin(a) * R * F, w * (k == 0 ? 0.12f : k == 1 ? 0.7f : 1.15f - 0.85f * f)); } rope(m, 3, t, 0, i); for (int j = 0; j < 2; j++) { float a = A + 0.05f + 0.20f * j, F = 0.98f - 0.12f * j, y = H * F + w * 0.9f, l = r * 0.10f * (0.7f + 0.6f * rnd(i * 2 + j, 431)) * own; for (int k = 0; k <= 3; k++) { float f = k / 3f; to(cos(a - 0.30f * f) * R * (F - 0.16f * f), G + y + l * (1.5f * f - 1.5f * f * f), sin(a - 0.30f * f) * R * (F - 0.16f * f), w * 0.55f * (1 - 0.6f * f) * (k == 3 ? 0.2f : 1)); } rope(m, 2, t, 0, j); } }
            for (int i = 0, k = m.some(14, 8); i < k; i++) { float q = frac(t * 0.07f + rnd(i, 433)), F = 1.25f * (1 - q) + 0.1f, a = TAU * rnd(i, 434) + spin * 0.6f + 2.4f * q * q; bead(m, cos(a) * R * F, G + 0.10f + H * Math.min(1, F) * 1.05f + 0.45f * sin(PI * q) * (F > 0.8f ? 1 : 0.4f), sin(a) * R * F, 0.10f * smooth(q * 6) * (1 - q * 0.5f) * own * (1 - shut)); }
        }
        ringDust(m, 0, 0, r * 0.95f, t, 10, 10, 435); for (int i = 0, k = m.some(8, 5); i < k; i++) { float q = frac(t * 0.055f + i / 8f), a = TAU * i / 8 + spin * 0.35f, d = r * (1.5f - 0.5f * q); if (t > 3 && t < end) dust(m, cos(a) * d, G + 0.2f, sin(a) * d, 0.35f, i, 0.45f * sin(PI * q)); }
        float e = t - end - 2.5f; if (e > 0) { float top = 0.62f * e - 0.052f * e * e, neck = 0.30f * (1 - smooth((e - 5) / 4)); if (neck > 0.02f && top > 0.2f) { for (int k = 0; k <= 6; k++) { float f = k / 6f; to(0.04f * sin(f * 7 + e), G + top * f, 0, (0.55f * (1 - f) * (1 - f) + neck * (0.55f + 0.35f * sin(f * 9 + e))) * (k == 6 ? 0.5f : 1)); } rope(m, 4, t, 0, 2); } if (top > 0 && e < 11) { ball(m, 0, G + top + 0.25f, 0, 0.34f, 0.12f * sin(e * 1.7f), t); } beads(m, 0, G + 0.2f, 0, e, 9.5f, 14, r * 0.5f, 0.9f, 0.13f, 436); }
    }
    /** A real, round drop that shivers: {@code sway} makes it longer or flatter. */
    private static void ball(MagicMesh m, float x, float y, float z, float r, float sway, float t) { for (int k = 0; k <= 6; k++) { float f = -1 + k / 3f, w = (float) Math.sqrt(Math.max(0.02f, 1 - f * f)); to(x, y + r * f * (1 + sway), z, r * w * (1 - sway) * (k == 0 || k == 6 ? 0.35f : 1)); } rope(m, 5, t, 0.6f, 0); }

    // ------------------------------------------------------------------ Toxic Quicksilver (pewter)
    private static final int FUME = 0xFFC3CC74, SICK = 0xFF87923C;
    private static void fume(MagicMesh m, float x, float y, float z, float half, int i, float left) { m.sprite(SMOKE, false, x, y, z, half, i * 1.9f, alpha(blend(FUME, SICK, rnd(i, 441)), left)); }
    /** One heavy drop, big as a head. It shivers, sheds a short tail and stinks: a dirty green breath hangs where it was. */
    private static void toxic(MagicMesh m, float t, float dur, float len) {
        float A = len / 1.6f, x = HX + (len - HX) * clamp(t / A), f = clamp(t / A), b = (1 - f) * (1 - f), y = (HY + 0.08f) * b + 0.10f * sin(PI * f), z = HZ * b, own = ease((t + 1.2f) / 2.4f);
        if (t < A) { float r = 0.27f * own, w = 0.16f * sin(t * 1.9f); to(x + r * (1.05f + w), y, z, r * 0.25f); to(x + r * 0.75f, y, z, r * 0.72f); to(x + r * 0.2f, y, z, r * (1.05f - w)); to(x - r * 0.45f, y, z, r * (0.98f - w)); to(x - r * 1.2f, y, z, r * 0.55f); if (x > 2.6f) { to(x - r * 2.4f, y + 0.03f, z, r * 0.20f); to(x - r * 3.6f, y + 0.05f, z, r * 0.24f); to(x - r * 4.6f, y + 0.06f, z, 0); } else to(x - r * 1.6f, y, z, 0.01f); rope(m, 5, t, 0.2f, 1); for (int i = 0; i < 4; i++) { float q = frac(t * 0.17f + i / 4f); if (x - 1.8f * q > 2) bead(m, x - 0.6f - 1.6f * q, y - 1.0f * q * q, z + 0.10f * (i - 1.5f), 0.07f * (1 - q)); } }
        for (int i = 0; i < 9; i++) { float X = 2.2f + (len - 2.6f) * (i + rnd(i, 442)) / 9, e = t - (X - HX) / 1.6f - 0.6f, q = e / 9; if (q > 0 && q < 1) fume(m, X, 0.10f * sin(PI * X / len) + 0.12f + 0.35f * q, 0.12f * (rnd(i, 443) - 0.5f), 0.20f + 0.34f * q, i, 0.80f * (1 - q)); }
    }
    /** It bursts on the body, and what is left goes in: black veins creep from the wound round the whole of it, swell with every heartbeat, drip and smoke. */
    private static void wound(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 6) / 6), beat = (float) Math.pow(Math.abs(sin(t * 0.32f)), 3); wedge(m, -0.3f, 0.15f, 0, 1.0f, t); beads(m, -0.3f, 0.15f, 0, t, Math.min(dur, 12), 9, 1.3f, 0.5f, 0.10f, 445);
        float g = ease((t + 0.4f) / 2); for (int i = 0; i < 7; i++) { float a = TAU * i / 7 + 0.4f, l = (0.30f + 0.14f * rnd(i, 446)) * g * left; to(-0.34f, 0.15f, 0, 0.13f * g * left); to(-0.37f, 0.15f + sin(a) * l * 0.55f, cos(a) * l * 0.55f, 0.10f * left); to(-0.33f, 0.15f + sin(a) * l, cos(a) * l, 0); rope(m, 2, t, 0, i); }
        to(-0.32f, 0.02f, 0, 0.05f * left); to(-0.40f, 0.10f, 0, (0.15f + 0.05f * beat) * left); to(-0.40f, 0.21f, 0, (0.15f + 0.05f * beat) * left); to(-0.32f, 0.30f, 0, 0.05f * left); rope(m, 4, t, 0, 3);
        for (int i = 0; i < 8; i++) { float grow = ease((t - 1.5f - 0.6f * i) / 8) * left, up = i % 2 == 0 ? 1 : -1; if (grow < 0.06f) continue; for (int k = 0; k <= 7; k++) { float f = k / 7f * grow, a = PI + (i - 3.5f) * 0.42f * Math.min(1, f * 1.6f) * (1 + f) + 0.30f * (rnd(i * 8 + k, 447) - 0.5f), y = 0.15f + up * (0.12f + 0.12f * rnd(i, 448)) * 0 + up * f * (0.45f + 0.35f * rnd(i, 449)) + 0.10f * (rnd(i * 8 + k, 450) - 0.5f), c = cos(a), s = sin(a), q = 0.31f / Math.max(Math.abs(c), Math.abs(s) * 0.62f); q = Math.min(q, 0.50f); to(c * q, Math.max(G + 0.05f, y), s * q, (0.050f * (1 - 0.7f * f) + 0.020f * beat * (k % 2)) * left); } rope(m, 2, t, 0.4f, i, STEEL); }
        for (int i = 0; i < 6; i++) { float q = frac(t * 0.09f + i / 6f), a = PI + (i - 2.5f) * 0.7f; if (t > 4) bead(m, cos(a) * 0.40f, mix(-0.05f, G + 0.05f, q * q), sin(a) * 0.40f, 0.055f * left * smooth(q * 5)); float p = frac(t * 0.06f + i / 6f + 0.1f); if (t > 2) fume(m, -0.55f + 0.5f * (rnd(i, 451) - 0.5f), 0.2f + 1.1f * p, 1.1f * (rnd(i, 452) - 0.5f), 0.20f + 0.34f * p, i, 0.75f * sin(PI * p) * left); }
        pool(m, -0.25f, 0, 0.55f * smooth((t - 6) / 8) * left, 0.05f, t, 4, 0.3f);
    }

    // ------------------------------------------------------------------ Silver Wing Barrage (pewter)
    private static final PaintFigure FEATHER = new PaintFigure("merc_feather", KIT);
    private static void plume(MagicMesh m, float x, float y, float z, float way, float yaw, float roll, float size) { PaintFigure.rest(); PaintFigure.bend(0, 0, roll, way - PI / 2); int from = m.quads(); FEATHER.draw(m, x, y, z, 0.0625f * size, yaw, 0, -99, 99, 0.02f, 0xFFA9ABAE); sheen(m, from, 0.45f); }
    private static float way(float f) { return 1.02f - 1.50f * (1 - f); }
    /** Two wings of steel feathers stand out behind the shoulders for one beat; at its end the five longest are let go and the rest runs down as drops. */
    private static void wings(MagicMesh m, float t) {
        float own = ease((t + 1.2f) / 2.4f), beat = smooth((t - 1.6f) / 1.4f), end = t - 3;
        for (int s = -1; s <= 1; s += 2) { if (end < 0) { to(-0.30f, -0.45f, s * 0.12f, 0.02f); to(-0.36f, -0.28f, s * 0.30f, 0.13f * own); to(-0.35f + 0.5f * beat, 0.02f, s * (0.75f - 0.2f * beat), 0.12f * own); to(-0.30f + 0.9f * beat, 0.24f, s * (1.15f - 0.3f * beat), 0.03f); rope(m, 3, t, 0, s + 3); }
            for (int i = 0; i < 6; i++) { float f = i / 5f, y = -0.26f + 0.46f * f, z = s * (0.34f + 0.72f * f), x = -0.35f + 0.55f * beat * f; if (end < 0) plume(m, x, y, z, way(f) - 0.35f * beat, -s * (1.72f - 1.35f * beat), 0, (0.52f + 0.42f * f) * own); else for (int k = 0; k < 2; k++) { float q = end / 7; if (q < 1) bead(m, x + 0.5f * q, Math.max(G + 0.06f, y + (0.3f + 1.1f * rnd(i * 2 + k, 497 + s)) * sin(way(f)) + 0.9f * rnd(i * 2 + k, 498 + s) * q - 2.4f * q * q), z + s * (0.3f + 1.2f * rnd(i * 2 + k, 497 + s)) * (1 + 0.5f * q), (0.06f + 0.06f * rnd(i * 2 + k, 499 + s)) * (1 - q)); } } }
    }
    /** One feather on its way: it leaves the wing wide and swings in to its foe, turning round its quill; ink and a thread of liquid behind it. {@code k} 0 .. 4 its place in the fan. */
    private static void feather(MagicMesh m, float t, float dur, float len, int k) {
        float A = len / 2.0f, x = 2.0f * t, f = clamp(t / A), b = (1 - f) * (1 - f), side = k - 2, z = (side + (k == 2 ? 0.4f : 0)) * 1.25f * b, y = (1.65f - 0.22f * side * side) * b, e = t - A; if (x < 0.8f) x = 0.8f; float X = Math.min(x, len + 0.25f), way = -2 * (1.65f - 0.22f * side * side) * (1 - f) / Math.max(4, len), yaw = 2 * side * 1.25f * (1 - f) / Math.max(4, len); float melt = smooth((e - 4) / 5); if (melt >= 1) return;
        plume(m, X - 2.3f * cos(way), y - 2.3f * sin(way) + (e > 0 ? 0.03f * sin(e * 2.6f) : 0), z - 2.3f * sin(yaw) * -1, way, yaw, e < 0 ? t * 0.8f + k : A * 0.8f + k, 1 - 0.9f * melt);
        if (e < 0 && X > 5) { float g = X - 2.5f; m.point(g, y, z, 0.035f, INK); m.point(g - 1.3f, y + 0.02f, z, 0.025f, INK); m.point(g - Math.min(3, g - 2.4f), y + 0.05f, z, 0.001f, INK); m.ribbon(SOFT, false, 0, 0.5f); for (int i = 0; i < 3; i++) { float q = frac(t * 0.3f + i / 3f); bead(m, g - 1.4f * q, y - 0.5f * q * q, z, 0.055f * (1 - q)); } }
        if (e > 0) { if (e < 7) wedge(m, len, 0, 0, 0.6f, e); for (int i = 0; i < 3; i++) { float q = frac(e * 0.14f + i / 3f); bead(m, len - 0.5f - 0.5f * i, y - 1.2f * q * q, 0, 0.07f * (1 - q)); } }
    }
    /** The sea it all stands in: one mirror from him to {@code r}, with long swells and a beat that runs out over it ({@code beat} blocks from him, 0 = none). */
    private static void sea(MagicMesh m, float r, float high, float t, float beat, float hollow) {
        if (r < 0.4f || high < 0.01f) return; int s = m.some(32, 18); for (int i = 0; i < 11; i++) { float f = i < 9 ? (float) Math.pow(i / 8f, 1.6f) * 0.96f + 0.012f : i == 9 ? 1 : 1.012f; for (int k = 0; k <= s; k++) { float a = TAU * (k % s) / s, c = cos(a), d = sin(a), R = r * f * (1 + (0.05f * sin(a * 5 + 1) + 0.04f * sin(a * 9 + t * 0.05f)) * f), X = c * R, Z = d * R, w = beat > 0 ? (float) Math.exp(-(R - beat) * (R - beat) * 0.55f) : 0, up = beat > 0 ? -(R - beat) * w : 0;
            if (i == 10) { m.node(X, G + 0.006f, Z, U, W, INK); continue; } float p = X * 0.52f + 1.5f * sin(Z * 0.31f + t * 0.05f) + t * 0.10f, q = Z * 0.60f + 1.2f * sin(X * 0.27f - t * 0.04f) - t * 0.08f, gx = -0.085f * cos(p) - c * up * 0.8f - (i == 9 ? -1.2f * c : 0), gz = -0.085f * cos(q) - d * up * 0.8f - (i == 9 ? -1.2f * d : 0), l = 1 / (float) Math.sqrt(1 + gx * gx + gz * gz), y = G + 0.012f + high * (i == 9 ? 0.5f : 1) * (0.7f + 0.15f * sin(p) + 0.15f * sin(q)) + 0.30f * w * Math.min(1, high * 9); mirror(m, X, y, Z, gx * l, l, gz * l, -0.075f + 0.06f * sin(p * 1.7f + q)); m.node(X, y, Z, U, W, LAKE); } } m.net(KIT, false, s + 1);
    }
    /**
     * The wind-up. Silver runs out from under his feet until it is a lake of {@code r} blocks that shows the whole sky; four slow beats go over it, and with each one the tide at its rim stands up higher, until a ring of breaking waves
     * taller than houses hangs over everything inside. Strings of silver run from his hands to its crests: he draws the tide up with them.
     */
    private static void rise(MagicMesh m, float t, float dur, float r) {
        float e = Math.max(0, t - dur), out = 1 - (float) Math.pow(1 - clamp((t + 1) / 46), 2.2f), b = t % 40, beat = t < dur ? b * 0.62f : 0; boolean mine = mine(m); if (e > 0) return;
        sea(m, r * out, 0.10f * ease(t / 14) + 0.04f, t, beat > 0.3f && beat < r * out ? beat : 0, 0);
        float h = 0; for (int i = 0; i < 4; i++) h += (i == 0 ? 1.0f : i == 3 ? 2.3f : 1.9f) * smooth((t - 28 - 36 * i) / 13); h += 0.25f * sin(t * 0.16f) * smooth((t - 40) / 20);
        if (h > 0.1f) breaker(m, -1, r * 0.98f, 0, TAU, m.some(46, 26), h, smooth((t - 56) / 60), t, m.some(26, 12), 3);
        // the strings: from his lifted hands to the crests. He pulls the tide up with them, and down
        cords(m, t, r, h, smooth((t - 44) / 40), beat);
        if (t < 40) ringDust(m, 0, 0, r * out * 0.9f, t % 14, 14, 10, 463 + (int) (t / 14)); if (t > 30) for (int i = 0, k = m.some(16, 8); i < k; i++) { float q = frac(t * 0.045f + rnd(i, 464)), a = TAU * (i + 0.5f * rnd(i, 465)) / k; dust(m, cos(a) * (r + 1.5f), G + 0.3f + 0.9f * q, sin(a) * (r + 1.5f), 0.7f + 1.1f * q, i, 0.5f * sin(PI * q)); }
    }
    private static final int CORDS = 12;
    private static void cords(MagicMesh m, float t, float r, float h, float own, float beat) {
        if (own < 0.05f) return; float lift = smooth((t - 60) / 92), low = t > 156 ? 1.35f * smooth((t - 156) / 5) : 0, Y = mix(1.15f, 2.25f, lift) - low; for (int i = 0; i < CORDS; i++) { int s = i % 2 == 0 ? 1 : -1; float a = s * (0.32f + 2.5f * (i / 2) / 5f), c = cos(a), d = sin(a), hz = s * mix(0.75f, 0.42f, lift), x0 = 0.12f, X = c * (r - 0.6f), Z = d * (r - 0.6f), far = own;
            for (int k = 0; k <= 9; k++) { float f = k / 9f * far, R = r * f, hum = 0.16f * (float) Math.exp(-(R - beat) * (R - beat) * 0.12f) * sin(t * 2.2f + k * 2), y = mix(Y, Math.max(0.3f, h * 0.93f), f * f * (0.45f + 0.55f * f)) - 0.75f * sin(PI * f) * (1 - 0.5f * lift); to(mix(x0, X, f) - d * hum, G + Math.max(0.12f, y) + hum, mix(hz, Z, f) + c * hum, (0.028f + 0.030f * f + 0.014f * sin(f * 31 - t * 0.5f + i)) * (k == 0 ? 0.4f : 1)); } rope(m, 2, t, 0.3f, i);
            float q = 1 - frac(t * 0.020f + rnd(i, 495)); if (q < far) { float y = mix(Y, Math.max(0.3f, h * 0.93f), q * q * (0.45f + 0.55f * q)) - 0.75f * sin(PI * q) * (1 - 0.5f * lift); if (q > 0.16f) bead(m, mix(x0, X, q), G + Math.max(0.12f, y), mix(hz, Z, q), 0.05f + 0.08f * q); } }
    }
    /** The release: three tides fall in, one with every blow, each over the back of the last, and drag all that stands there with them; where they meet they go up as one crown round him, high as a tower. It sets, rings, and comes down as rain. */
    private static void requiem(MagicMesh m, float t, float dur, float r) {
        boolean mine = mine(m); float down = smooth((t - 58) / 9), lake = r * (1 - 0.60f * smooth((t - 24) / 14)) * (1 - smooth((t - 62) / 13)); sea(m, lake, 0.13f * (1 - smooth((t - 66) / 9)), t, 0, 0);
        for (int k = 0; k < 3; k++) { float q = clamp((t - 10 * k) / 13), p = (float) Math.pow(q, 1.25f), R = mix(r * 0.98f, 3.6f, p), up = k == 0 ? 7.35f : (6.0f - 1.0f * k) * smooth((t - 10 * k + 7) / 7), h = up * mix(1, 0.36f, p) * (1 - smooth((t - 10 * k - 12) / 4)); if (mine) h = Math.min(h, mix(0.45f, 7.35f, (float) Math.pow(clamp((R - 3.2f) / 14.4f), 1.35f))); int seg = Math.round(m.some(40, 24) * mix(0.55f, 1, R / r)); if (h > 0.12f && t > 10 * k - 7) breaker(m, -1, R, 0, TAU, seg, h, 1, t, Math.round(m.some(20, 10) * mix(0.5f, 1, R / r)), 3 + k);
            // tongues that grip at every blow and go in with the tide
            float g = t - 10 * k; if (g > 0 && g < 9) for (int i = 0; i < 6; i++) { float a = TAU * (i + 0.7f * rnd(i, 470 + k)) / 6, R0 = mix(5.5f, r * 0.58f, rnd(i, 473 + k)), d = mix(R0, 3.5f, smooth(g / 9)), H = 2.0f * sin(PI * clamp(g / 9)); for (int j = 0; j <= 5; j++) { float f = j / 5f; to(cos(a) * (d - 1.5f * f * f), G + H * sin(f * 2.3f), sin(a) * (d - 1.5f * f * f), 0.20f * (1 - f) + (j == 4 ? 0.11f : 0.03f)); } rope(m, 3, t, 0, i); } }
        // the crown
        float up = ease((t - 30) / 6), set = smooth((t - 37) / 2), c = up * (1 - down); if (t > 30 && c > 0.02f) { float R = mine ? 5.0f : 3.7f; breaker(m, 1, R, 0, TAU, 24, (mine ? 0.8f : 3.2f) * c, 0.25f, t * (1 - set) + 38 * set, 0, 7);
            for (int i = 0; i < 12; i++) { float a = TAU * (i + 0.35f * rnd(i, 480)) / 12, H = (6.4f + 4.8f * rnd(i, 481) + (i % 3 == 0 ? 2.2f : 0)) * ease((t - 30 - 1.6f * rnd(i, 482)) / 6) * (1 - down) + 0.10f * set * sin(t * 2.3f + i) * (1 - smooth((t - 38) / 8)), w = (mine ? 0.30f : 0.62f) * (0.8f + 0.4f * rnd(i, 483)); if (H < 0.2f) continue; for (int k = 0; k <= 7; k++) { float f = k / 7f, d = R + H * (0.10f * f + 0.36f * f * f); to(cos(a) * d, G + H * f, sin(a) * d, w * (k == 7 ? 0.05f : (1.5f - 1.25f * f) + (k == 6 ? 0.30f : 0)) * (0.4f + 0.6f * c)); } rope(m, mine ? 3 : 4, t, set, i); float d = R + H * 0.52f; if (set < 0.98f || true) ball(m, cos(a) * d, G + H * 1.09f - (t > 58 ? 0.09f * (t - 58) * (t - 58) * 0.3f : 0), sin(a) * d, w * 0.55f * (1 - down), 0.1f * (1 - set) * sin(t * 1.3f + i), t); } }
        if (t > 30) { ringDust(m, 0, 0, 5.5f, t - 30, 14, 14, 485); beads(m, 0, G + 1.0f, 0, t - 31, 24, 26, 10, 5.0f, 0.24f, 486); }
        if (t > 57) for (int i = 0, k = m.some(44, 22); i < k; i++) { float e = t - 57 - 6 * rnd(i, 487), a = TAU * (i + rnd(i, 488)) / k, d = 3.5f + 4.5f * rnd(i, 489) + 0.10f * e, y = 3 + 7 * rnd(i, 490) - 0.045f * e * e; if (e < 0) continue; float s = (0.10f + 0.14f * rnd(i, 491)) * (1 - smooth((t - dur + 5) / 5)); if (y < 0) { y = 0; } bead(m, cos(a) * d, G + s + y, sin(a) * d, s); }
        for (int k = 0; k < 3; k++) ringDust(m, 0, 0, r * 0.7f, t - 10 * k, 13, 14, 492 + k);
    }
}
