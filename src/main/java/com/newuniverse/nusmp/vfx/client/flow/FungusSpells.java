package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Fungus Magic: mushrooms that push up out of broken earth, white mycelium that runs over the ground, clouds of square-edged spores, and Kirsch's Mr. Mushrooms with faces of their own. */
final class FungusSpells extends MagicArt {
    private static final String[] PAGES = {"fungus_strike", "spore_burst", "mycelium_roots", "heavy_mr_mushroom", "running_mr_mushroom", "talking_mr_mushroom", "spore_armor", "mushroom_wall", "mycelium_mending",
        "spore_cloud", "towering_mr_mushroom", "mycelium_bloom", "mushroom_cap_bounce", "puffball_barrage", "deathcap_garden", "ultimate_fungus"};
    private static final int STRIKE = 0, SPORE = 1, ROOTS = 2, HEAVYP = 3, RUN = 4, TALKP = 5, ARMOUR = 6, WALL = 7, MEND = 8, CLOUD = 9, TOWER = 10, BLOOM = 11, BOUNCE = 12, BARRAGE = 13, DEATHG = 14, ULTIMATE = 15;
    private static final float W0 = 456, W1 = 456;
    @Override String[] pages() { return PAGES; }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        G = -1.5f; if (len < 0.6f) { wisp(m, HX, HY, HZ, 0.28f, t, dur, 8, 3, GOLD); return true; }
        switch (spell) { case STRIKE -> strikeFly(m, t, dur, len); case SPORE -> podFly(m, t, dur, len); case HEAVYP -> heavyFly(m, t, dur, len); case RUN -> { runFly(m, t, dur, len); OwnEye.ahead(m, 0, len, 1.6f); } case CLOUD -> cloudFly(m, t, dur, len); case TOWER -> towerFly(m, t, dur, len); case BARRAGE -> puffFly(m, t, dur, len); default -> { return false; } } return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        int from = m.quads();
        G = 0.02f;
        switch (spell) { case SPORE -> patch(m, t, dur, Math.max(2, r)); case ROOTS -> roots(m, t, dur, Math.max(6, r)); case HEAVYP -> pinned(m, t, dur); case RUN -> troop(m, t, dur); case TALKP -> talking(m, t, dur, Math.max(4, Math.min(14, r))); case ARMOUR -> armourRing(m, t, dur);
            case WALL -> wall(m, t, dur); case MEND -> mend(m, t, dur, Math.max(2.5f, r)); case CLOUD -> morels(m, t, dur, Math.max(2.5f, r)); case TOWER -> tower(m, t, dur); case BLOOM -> bloom(m, t, dur, Math.max(4, r)); case DEATHG -> deathGarden(m, t, dur, Math.max(3, r)); case ULTIMATE -> apocalypse(m, t, dur); default -> { return false; } } if (spell == WALL) part(m, from); return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        int from = m.quads();
        G = -0.97f;
        switch (spell) { case STRIKE -> strikeHit(m, t, dur); case SPORE -> sporeBoom(m, t, dur); case HEAVYP -> heavyHit(m, t, dur); case RUN -> runHit(m, t, dur); case TALKP -> shout(m, t, dur); case ARMOUR -> armourUp(m, t, dur); case WALL -> wallUp(m, t, dur);
            case MEND -> { mendUp(m, t, dur); OwnEye.round(m, G); } case CLOUD -> cloudBoom(m, t, dur); case TOWER -> towerHit(m, t, dur); case BLOOM -> bloomUp(m, t, dur); case BOUNCE -> bounce(m, t, dur); case BARRAGE -> puffPop(m, t, dur); default -> { return false; } } if (spell == WALL) part(m, from); return true;
    }
    @Override float blow(int spell, float dur) { return switch (spell) { case ULTIMATE -> dur > 200 ? 180 : -1; default -> -1; }; }
    static final int WHITE = 0xFFFFFFFF, DUST = 0xFF8E7F70, MUD = 0xFF5A4238, SOIL = 0xFF6B4A32, TURF = 0xFF5C8A3A;
    static final float TAU = 6.2832f, PI = 3.1416f;
    static final int KIT = picture("magic_kit_fungus");
    /** Where the ground lies in the frame that is drawn. */
    private static float G = -1.5f;
    /** Where in the frame of a cast (from the eyes along the look) the right hand is. */
    private static final float HX = 0.70f, HY = -0.34f, HZ = 0.36f;
    private static final float[] SEE = new float[10], Q = new float[20]; private static final int[] C = new int[4];
    private static final int MOST = 40;
    private static final float[] PX = new float[MOST], PY = new float[MOST], PZ = new float[MOST], PW = new float[MOST], PL = new float[MOST]; private static int n;
    private static boolean own(MagicMesh m, float x, float z) { return Math.abs(m.eye(0) - x) < 0.7f && Math.abs(m.eye(2) - z) < 0.6f; }
    private static int shade(int c, float k) { return c & 0xFF000000 | Math.min(255, (int) ((c >> 16 & 255) * k)) << 16 | Math.min(255, (int) ((c >> 8 & 255) * k)) << 8 | Math.min(255, (int) ((c & 255) * k)); }
    private static float mid(float t, float a, float b) { return clamp((t - a) / (b - a)); }
    /** A small picture of the sheet (its corner u, v and size in pixels) that turns to the eye; {@code turn} rolls it. */
    private static void bit(MagicMesh m, float x, float y, float z, float half, float tall, float turn, int u, int v, int w, int h, int tone) {
        if (half < 0.008f) return; m.facing(x, y, z, SEE); float c = cos(turn), s = sin(turn);
        for (int i = 0; i < 4; i++) { float a = i == 1 || i == 2 ? 1 : -1, b = i > 1 ? 1 : -1, A = (a * c - b * s) * half, B = (a * s + b * c) * tall; Q[i * 5] = x + SEE[3] * A + SEE[6] * B; Q[i * 5 + 1] = y + SEE[7] * B; Q[i * 5 + 2] = z + SEE[5] * A + SEE[8] * B; Q[i * 5 + 3] = (u + (a > 0 ? w - 0.05f : 0.05f)) / 512; Q[i * 5 + 4] = (v + (b > 0 ? 0.05f : h - 0.05f)) / 512; C[i] = tone; }
        m.face(KIT, false, Q, C);
    }
    /** A picture of the sheet lying on the ground, {@code left} of it (its thin parts go first). */
    private static void lay(MagicMesh m, float x, float y, float z, float half, float turn, int u, int v, int w, int tone, float left) {
        if (half < 0.02f || left <= 0.01f) return; for (int i = 0; i < 4; i++) { float a = turn + (i + 0.5f) * PI / 2, r = half * 1.4142f; Q[i * 5] = x + cos(a) * r; Q[i * 5 + 1] = y; Q[i * 5 + 2] = z + sin(a) * r; Q[i * 5 + 3] = (u + (i == 0 || i == 3 ? w - 0.05f : 0.05f)) / 512; Q[i * 5 + 4] = (v + (i < 2 ? w - 0.05f : 0.05f)) / 512; C[i] = alpha(tone, left); }
        m.face(KIT, false, Q, C);
    }
    /** A clod of the meadow or a stone: a little cube in plain colours, lit from above; {@code W0}: the white spot of the sheet. */
    private static void cube(MagicMesh m, float x, float y, float z, float half, float a, float b, int side, int top) {
        half *= debris(m, x, y, z); if (half < 0.015f) return; float ca = cos(a), sa = sin(a), cb = cos(b), sb = sin(b);
        for (int f = 0; f < 6; f++) { float ny = 0; for (int k = 0; k < 4; k++) { float p = k == 1 || k == 2 ? 1 : -1, q = k > 1 ? 1 : -1, g = f % 2 == 0 ? 1 : -1, X = f < 2 ? g : p, Y = f < 2 ? q : f < 4 ? g : q, Z = f < 2 ? p : f < 4 ? q : g, X2 = X * ca - Z * sa, Z2 = X * sa + Z * ca, Y2 = Y * cb - Z2 * sb, Z3 = Y * sb + Z2 * cb; Q[k * 5] = x + X2 * half; Q[k * 5 + 1] = y + Y2 * half; Q[k * 5 + 2] = z + Z3 * half; Q[k * 5 + 3] = (W0 + 4f) / 512; Q[k * 5 + 4] = (W1 + 4f) / 512; ny += Y2 * 0.25f; }
            int c = shade(f == 2 ? top : side, 0.72f + 0.30f * ny + 0.05f * (f % 3)); for (int k = 0; k < 4; k++) C[k] = c; m.face(KIT, false, Q, C); }
    }
    /** Clods torn out of the ground: up, over and down again; they roll to a stop and sink away. {@code e} ticks since. */
    private static void clods(MagicMesh m, float x, float z, float e, float stay, int many, float from, float far, float up, float size, int salt) {
        if (e < 0 || e > stay) return; for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float a = TAU * (i + rnd(i, salt)) / k, T = 7 + 7 * rnd(i, salt + 1), q = e / T, h = up * (0.4f + 0.6f * rnd(i, salt + 2)), s = size * (0.5f + 0.7f * rnd(i, salt + 3)) * (1 - smooth((e - stay * (0.7f + 0.3f * rnd(i, salt + 4)) + 4) / 4)), d = from + far * (0.3f + 0.7f * rnd(i, salt + 5)) * (q < 1 ? q : 1 + 0.12f * ease(q - 1)), y = G + s * 0.8f + (q < 1 ? h * 4 * q * (1 - q) : 0), g = Math.min(e, T) * (0.3f + 0.3f * rnd(i, salt + 6)); cube(m, x + cos(a) * d, y, z + sin(a) * d, s, g + i, g * 1.3f, SOIL, i % 2 == 0 ? TURF : SOIL); }
    }
    private static void dust(MagicMesh m, float x, float y, float z, float half, int i, float left) { m.sprite(SMOKE, false, x, y, z, half, i * 1.7f, alpha(blend(DUST, MUD, rnd(i, 9)), left)); }
    private static void ringDust(MagicMesh m, float x, float z, float r, float e, float life, int many, int salt) { if (e < 0) return; for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float q = e / (life * (0.7f + 0.3f * rnd(i, salt))); if (q >= 1) continue; float a = TAU * (i + rnd(i, salt + 1)) / k, d = r * (0.6f + 0.6f * ease(q)); dust(m, x + cos(a) * d, G + 0.15f + 0.5f * q, z + sin(a) * d, r * (0.12f + 0.20f * q), i, 0.7f * (1 - q)); } }
    /** A figure from Blender with its own x axis along X and its height along Y ({@code tall} stretches it, {@code flip} -1 mirrors it), each side lit as it turns to the sky. Bends set before are used and cleared. */
    private static void place(MagicMesh m, PaintFigure f, float x, float y, float z, float Xx, float Xy, float Xz, float Yx, float Yy, float Yz, float size, float tall, float flip) {
        float Zx = Xy * Yz - Xz * Yy, Zy = Xz * Yx - Xx * Yz, Zz = Xx * Yy - Xy * Yx; int from = m.quads(); f.draw(m, 0, 0, 0, size, 0, 0, -999, 999, 1, WHITE); PaintFigure.rest();
        for (int p = from * 12; p < m.quads() * 12; p += 3) { float a = m.pos[p] * flip, b = m.pos[p + 1] * tall, c = m.pos[p + 2]; m.pos[p] = x + Xx * a + Yx * b + Zx * c; m.pos[p + 1] = y + Xy * a + Yy * b + Zy * c; m.pos[p + 2] = z + Xz * a + Yz * b + Zz * c; }
        lit(m, from);
    }
    private static void lit(MagicMesh m, int from) {
        for (int i = from; i < m.quads(); i++) { int p = i * 12; float ax = m.pos[p + 3] - m.pos[p], ay = m.pos[p + 4] - m.pos[p + 1], az = m.pos[p + 5] - m.pos[p + 2], bx = m.pos[p + 9] - m.pos[p], by = m.pos[p + 10] - m.pos[p + 1], bz = m.pos[p + 11] - m.pos[p + 2], nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx, l = 1 / Math.max(1e-9f, (float) Math.sqrt(nx * nx + ny * ny + nz * nz)); if (nx * (m.eye(0) - m.pos[p]) + ny * (m.eye(1) - m.pos[p + 1]) + nz * (m.eye(2) - m.pos[p + 2]) < 0) l = -l;
            float k = 0.60f + 0.50f * clamp(0.42f - 0.30f * nx * l + 0.66f * ny * l + 0.28f * nz * l); for (int c = i * 4; c < i * 4 + 4; c++) m.col[c] = shade(m.col[c], k); }
    }
    /** In the caster's own view a wall or cloud parts ahead of them: faces in the middle of the view are folded away. */
    private static void part(MagicMesh m, int from) {
        if (!own(m, 0, 0)) return;
        for (int q = from; q < m.quads(); q++) { int i = q * 12; float x = (m.pos[i] + m.pos[i + 3] + m.pos[i + 6] + m.pos[i + 9]) / 4, z = (m.pos[i + 2] + m.pos[i + 5] + m.pos[i + 8] + m.pos[i + 11]) / 4;
            if (x > 0 && Math.abs(z) < x * 0.28f) for (int k = 3; k < 12; k++) m.pos[i + k] = m.pos[i + k % 3]; }
    }
    private static final PaintFigure RED = fg("red"), BROWN = fg("brown"), TAN = fg("tan"), GLOW = fg("glow"), DEATH = fg("death"), HEAVY = fg("heavy"), TALK = fg("talk"), RUNNER = fg("runner"),
        GIANT = fg("giant"), PUFF = fg("puff"), FLAP = fg("flap"), POD = fg("pod"), SHELF = fg("shelf"), SKULL = fg("skull"), MOREL = fg("morel");
    private static PaintFigure fg(String n) { return new PaintFigure("fungus_" + n, KIT); }
    /** How tall each figure is, in its own units. */
    private static final float RED_H = 19.5f, BROWN_H = 15, TAN_H = 16.2f, GLOW_H = 16.6f, DEATH_H = 22, HEAVY_H = 23.4f, TALK_H = 22.4f, GIANT_H = 40.8f, MOREL_H = 25.2f;
    private static final int GOLD = 0xFFE8CE6A, OLIVE = 0xFFB8BC58, TANC = 0xFFC8A878, PLUM = 0xFF8A68A4, PALE = 0xFFF4F0E0, TEAL = 0xFF8CF0CC, VENOM = 0xFFA8D850, DIRTC = 0xFF9A7450;
    private static float clear(MagicMesh m, float x, float y, float z, float r) { float a = m.eye(0) - x, b = m.eye(1) - y, c = m.eye(2) - z; return smooth(((float) Math.sqrt(a * a + b * b + c * c) - r) / (r * 0.35f)); }
    private static void fig(MagicMesh m, PaintFigure f, float x, float y, float z, float size, float yaw, float tip, float left) { if (left > 0.05f && size > 0.001f) { int was = m.quads(); f.draw(m, x, y, z, size, yaw, tip, -99, 99, 0.1f, alpha(WHITE, left)); lit(m, was); } PaintFigure.rest(); }
    /** A mushroom that pushes up out of the ground to {@code tall} blocks: the earth breaks round it. */
    private static void grow(MagicMesh m, PaintFigure f, float fh, float x, float z, float tall, float yaw, float t, float left, int i) {
        if (t < 0 || left <= 0.05f) return; float e = t / 8, up = e >= 1 ? 1 : 1 + 2.2f * (e - 1) * (e - 1) * (e - 1) + 1.2f * (e - 1) * (e - 1), y = G - (1 - clamp(up)) * tall;
        float sway = sin(t * 0.11f + i) * 0.05f * clamp(t / 10); float s = tall / fh * (0.55f + 0.45f * up);
        if (left > 0.05f) { int was = m.quads(); f.draw(m, x, y, z, s, yaw + sway, sway, G - y - 0.02f, 99, 0.05f, alpha(WHITE, left * clear(m, x, G + tall * 0.6f, z, 0.5f + tall * 0.35f))); lit(m, was); } PaintFigure.rest();
        for (int k = 0; k < 5; k++) { float a = k * TAU / 5 + i, d = tall * 0.3f + 0.08f, q = clamp(t / 6); puff(m, x + cos(a) * d * (0.7f + q), G + 0.07f, z + sin(a) * d * (0.7f + q), tall * 0.13f + 0.08f, i + k, left * (1 - smooth((t - 6) / 14)), DIRTC); }
    }
    /** One cloud of spores: a painted heap facing the eye; as {@code a} falls its edges wear away first. */
    private static void puff(MagicMesh m, float x, float y, float z, float half, int i, float a, int tone) {
        if (a > 1) a = 1; a *= clear(m, x, y, z, half * 0.9f + 0.6f); if (a < 0.06f || half < 0.03f) return;
        bit(m, x, y, z, half, half * 0.92f, (rnd(i, 17) - 0.5f) * 0.5f, (i & 3) * 64, 384, 64, 64, alpha(tone, a));
    }
    private static void spore(MagicMesh m, float x, float y, float z, float half, float turn, int tone) { if (half > 0.008f) bit(m, x, y, z, half * clear(m, x, y, z, 0.8f), half, turn, 320, 384, 16, 16, tone); }
    /** Spores that drift up and circle in a round room of radius r. */
    private static void motes(MagicMesh m, float x, float y, float z, float r, float high, float size, int many, int salt, float t, float on, int tone) {
        if (on <= 0.05f) return;
        for (int i = 0, k = m.some(many, many / 3); i < k; i++) { float f = frac(t * 0.018f * (0.6f + 0.8f * rnd(i, salt)) + rnd(i, salt + 1)), a = i * 2.39996f + salt + t * 0.02f, q = r * (0.2f + 0.8f * (float) Math.sqrt(rnd(i, salt + 2)));
            spore(m, x + cos(a) * q, y + high * f, z + sin(a) * q, size * (0.6f + 0.8f * rnd(i, salt + 3)) * sin(PI * f) * on, a + t * 0.1f, tone); }
    }
    private static void to(float x, float y, float z, float w) { if (n < MOST) { PX[n] = x; PY[n] = y; PZ[n] = z; PW[n++] = w; } }
    private static void strip(MagicMesh m, float upx, float upy, float upz, int tone) {
        for (int i = 0; i + 1 < n; i++) { for (int j = 0; j < 4; j++) { int k = j == 1 || j == 2 ? i + 1 : i; float s = j > 1 ? 1 : -1; Q[j * 5] = PX[k] + upx * PW[k] * s; Q[j * 5 + 1] = PY[k] + upy * PW[k] * s; Q[j * 5 + 2] = PZ[k] + upz * PW[k] * s; Q[j * 5 + 3] = (j == 1 || j == 2 ? 318 : 258) / 512f; Q[j * 5 + 4] = (j > 1 ? 386 : 446) / 512f; C[j] = tone; } m.face(KIT, false, Q, C); }
        n = 0;
    }
    /** A thread of mycelium over the ground: white, crooked, forking once; {@code grown} how far it has run. */
    private static void thread(MagicMesh m, float x0, float z0, float x1, float z1, float grown, float half, int seed, int tone) {
        if (grown <= 0.03f) return; if (grown > 1) grown = 1; float dx = x1 - x0, dz = z1 - z0, l = Math.max(0.01f, (float) Math.sqrt(dx * dx + dz * dz)), px = -dz / l, pz = dx / l; n = 0;
        for (int i = 0; i <= 7; i++) { float f = i / 7f * grown, k = (rnd(i, seed) - 0.5f) * 0.8f * sin(PI * Math.min(0.97f, f + 0.03f)); to(x0 + dx * f + px * k, G + 0.03f + 0.002f * (seed % 9), z0 + dz * f + pz * k, half * (1 - 0.6f * i / 7f)); }
        float fx = PX[3], fz = PZ[3], w = PW[3]; strip(m, px, 0, pz, tone);
        if (grown > 0.55f) { float side = (seed & 1) == 0 ? 1 : -1; to(fx, G + 0.035f, fz, w * 0.8f); to(fx + px * side * l * 0.12f + dx / l * l * 0.1f, G + 0.035f, fz + pz * side * l * 0.12f + dz / l * l * 0.1f, w * 0.6f); to(fx + px * side * l * 0.2f + dx / l * l * 0.24f, G + 0.035f, fz + pz * side * l * 0.2f + dz / l * l * 0.24f, w * 0.2f); strip(m, px, 0, pz, tone); }
    }
    /** A web of threads from a middle. */
    private static void web(MagicMesh m, float x, float z, float r, float grown, int many, float half, float left, int tone, int salt) {
        if (left <= 0.05f) return; for (int i = 0; i < many; i++) { float a = i * TAU / many + rnd(i, salt), d = r * (0.6f + 0.4f * rnd(i, salt + 1)); thread(m, x, z, x + cos(a) * d, z + sin(a) * d, grown, half, i * 7 + salt, alpha(tone, left * clear(m, x, G, z, 0.8f))); }
    }
    private static void wisp(MagicMesh m, float x, float y, float z, float r, float t, float dur, int many, int salt, int tone) {
        float left = 1 - smooth((t - dur + 5) / 5);
        for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float q = frac(t * 0.045f + rnd(i, salt)), a = TAU * rnd(i, salt + 1) + t * 0.2f, d = r * (0.3f + 0.6f * q); puff(m, x + cos(a) * d, y + r * (1.4f * q - 0.4f), z + sin(a) * d, r * (0.3f + 0.3f * q), i + salt, (1 - q) * 1.3f * left, tone); spore(m, x + cos(a + 1) * d * 1.3f, y + r * q, z + sin(a + 1) * d * 1.3f, r * 0.14f * (1 - q) * left, a, PALE); }
    }
    /** A ring of spore cloud that rolls outward along the ground. */
    private static void ring(MagicMesh m, float x, float z, float r, float t, float life, int many, float half, int a, int b) {
        float q = t / life; if (q >= 1 || q < 0) return; float d = r * ease(q);
        for (int i = 0, k = m.some(many, many * 2 / 3); i < k; i++) { float g = i * TAU / k; puff(m, x + cos(g) * d, G + half * 0.7f, z + sin(g) * d, half * (0.6f + q), i, 1.1f - q, i % 2 == 0 ? a : b); }
    }
    /** A spore hit: a middle heap, cloud thrown round it, grains flying. */
    private static void boom(MagicMesh m, float t, float dur, float size, int a, int b) {
        float left = 1 - smooth((t - dur + 8) / 8), o = ease(t / 6);
        for (int i = 0, k = m.some(16, 10); i < k; i++) { float g = i * 2.4f, h = rnd(i, 3) - 0.3f, d = i == 0 ? 0 : size * o * (0.6f + 1.0f * rnd(i, 4)); puff(m, cos(g) * d, h * d * 0.8f + t * 0.01f, sin(g) * d, size * (0.28f + 0.3f * rnd(i, 5)) * (0.5f + 0.7f * o) * (i == 0 ? 1.7f : 1), i, left * (1.15f - t / 40f), i % 3 == 0 ? b : a); }
        for (int i = 0, k = m.some(22, 14); i < k; i++) { float g = i * 1.9f, d = size * (0.3f + 2.0f * ease(t / 10)) * (0.5f + 0.5f * rnd(i, 7)); spore(m, cos(g) * d, (rnd(i, 8) - 0.3f) * d - 0.001f * t * t, sin(g) * d, 0.1f * size * (1 - smooth((t - 10) / 12)) * left, g + t * 0.3f, i % 2 == 0 ? PALE : a); }
    }
    private static float fly(float t, float dur) { return clamp((t - 2) / Math.max(1, dur - 3)); }
    /** The trail every thrown thing leaves: clouds that swell and fall behind. */
    private static void trail(MagicMesh m, float x, float y, float z, float t, float half, int a, int b) {
        for (int i = 0, k = m.some(14, 9); i < k; i++) { float back = 0.35f + i * 0.36f, xx = x - back; if (xx < HX) break; float g = i * 1.9f - t * 0.5f; puff(m, xx, y + sin(g) * 0.012f * i, z + cos(g) * 0.02f * i, half + 0.012f * i, i, 1.0f - i / 15f, i % 3 == 0 ? b : a); spore(m, xx, y + sin(g * 1.7f) * 0.3f, z + cos(g * 1.7f) * 0.3f, 0.045f * (1 - i / 15f), g, PALE); }
    }
    private static void strikeFly(MagicMesh m, float t, float dur, float len) {
        float go = fly(t, dur), x = HX + (len - HX) * go, in = smooth(t / 2), y = HY * (1 - ease(go * 3)) - 0.04f, z = HZ * (1 - ease(go * 3)), left = 1 - smooth((t - dur + 1));
        if (go < 0.02f) wisp(m, HX, HY, HZ, 0.34f, t, dur, 10, 4, GOLD);
        for (int i = 0; i < 3; i++) { float g = i * TAU / 3 + t * 0.9f; fig(m, i == 1 ? TAN : RED, x - 0.1f * i, y + sin(g) * 0.16f - 0.1f, z + cos(g) * 0.16f, 0.24f / RED_H * in, t * 0.6f + i, t * 0.7f + i * 2, left); }
        puff(m, x, y, z, 0.3f * in, 1, left, GOLD); trail(m, x, y, z, t, 0.18f, GOLD, OLIVE);
    }
    private static void strikeHit(MagicMesh m, float t, float dur) {
        boom(m, t, dur, 1.1f, GOLD, OLIVE); float left = 1 - smooth((t - dur + 6) / 6), up = ease(t / 5);
        for (int i = 0; i < 6; i++) { float g = i * TAU / 6, d = 0.75f * up; fig(m, i % 2 == 0 ? RED : TAN, cos(g) * d, -0.35f + 0.5f * up * sin(g * 1.5f), sin(g) * d, (0.55f + 0.2f * (i % 3)) / RED_H * up, g, 0.6f * sin(g), left); }
        grow(m, RED, RED_H, 0, 0, 1.6f, PI / 2, t - 1, left, 3); web(m, 0, 0, 2.0f, ease(t / 7), 7, 0.1f, left, PALE, 2);
    }
    private static void podFly(MagicMesh m, float t, float dur, float len) {
        float go = fly(t, dur), x = HX + (len - HX) * go, in = smooth(t / 2), y = HY * (1 - ease(go * 3)) - 0.04f, z = HZ * (1 - ease(go * 3)), left = 1 - smooth((t - dur + 1));
        fig(m, POD, x, y, z, 0.55f / 14 * in, t * 0.8f, t * 0.55f, left); trail(m, x, y, z, t, 0.14f, OLIVE, TANC); if (go < 0.02f) wisp(m, HX, HY, HZ, 0.3f, t, dur, 8, 5, OLIVE);
    }
    private static void sporeBoom(MagicMesh m, float t, float dur) {
        boom(m, t, dur, 1.3f, OLIVE, TANC); float left = 1 - smooth((t - dur + 8) / 8);
        for (int i = 0; i < 5; i++) { float g = i * TAU / 5 + 0.4f, d = 0.5f + 1.3f * ease(t / 6); fig(m, FLAP, cos(g) * d, -0.2f - 0.002f * t * t, sin(g) * d, 0.04f * (1 - smooth((t - 9) / 8)), PI / 2 - g, -0.5f + t * 0.08f, left); }
        puff(m, 0, 0.5f + 1.4f * ease(t / 12), 0, 0.9f * ease(t / 6), 9, left, GOLD); ring(m, 0, 0, 3, t, 16, 14, 0.45f, OLIVE, TANC);
    }
    /** The ground the spores settle on: little caps push up all over it. */
    private static void patch(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 12) / 12); web(m, 0, 0, r * 1.05f, ease(t / 12), 11, 0.13f, left, PALE, 5);
        for (int i = 0; i < 12; i++) { float a = i * 2.4f, d = r * (0.15f + 0.8f * (float) Math.sqrt((i + 0.5f) / 12f)); grow(m, i % 3 == 0 ? RED : i % 3 == 1 ? TAN : BROWN, TAN_H, cos(a) * d, sin(a) * d, 0.35f + 0.55f * rnd(i, 2), a, t - d * 2.5f, left, i); }
        for (int i = 0, k = m.some(22, 14); i < k; i++) { float a = i * 2.4f + t * 0.015f, d = r * (float) Math.sqrt((i + 0.5f) / k); puff(m, cos(a) * d, G + 0.3f + 0.25f * sin(t * 0.1f + i), sin(a) * d, 0.42f, i, left * ease((t - d * 2) / 8) * 0.75f, i % 3 == 0 ? TANC : OLIVE); }
        motes(m, 0, G, 0, r, 1.8f, 0.07f, 26, 3, t, left, PALE);
    }
    /** Mycelium races ahead and roots arch up out of it, one row after another. */
    private static void roots(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 9) / 9);
        for (int i = 0; i < 7; i++) thread(m, 0.6f, (i - 3) * 0.25f, r * (0.75f + 0.25f * rnd(i, 1)), (i - 3) * r * 0.13f + (rnd(i, 2) - 0.5f), ease(t / 12), 0.16f, i * 5 + 1, alpha(PALE, left));
        for (int i = 0; i < 11; i++) { float x = 1.8f + i * (r - 2) / 10f, z = (i % 3 - 1) * (0.5f + x * 0.09f) + (rnd(i, 4) - 0.5f) * 0.5f, e = t - 1.0f - i * 1.1f; if (e < 0) break; float up = ease(e / 5) * left, high = 0.9f + 0.7f * rnd(i, 5);
            n = 0; for (int k = 0; k <= 6; k++) { float f = k / 6f; to(x + (f - 0.5f) * 1.1f, G + sin(PI * f) * high * up, z + (f - 0.5f) * (rnd(i, 6) - 0.5f) * 1.6f, 0.24f * (1 - 0.6f * f)); } strip(m, 0, 0.4f, 0.9f, alpha(TANC, left)); for (int k = 1; k < 6; k++) { float f = k / 6f; puff(m, x + (f - 0.5f) * 1.1f, G + sin(PI * f) * high * up, z + (f - 0.5f) * (rnd(i, 6) - 0.5f) * 1.6f, 0.13f, i * 6 + k, left * up, PALE); }
            grow(m, i % 2 == 0 ? TAN : BROWN, TAN_H, x + 0.3f, z + 0.3f, 0.45f + 0.3f * rnd(i, 7), i, e - 2, left, i);
            for (int k = 0; k < 3; k++) puff(m, x + (k - 1) * 0.4f, G + 0.15f + e * 0.02f, z, 0.25f + 0.02f * e, i + k, left * (1 - e / 12f), DIRTC); }
    }
    private static void heavyFly(MagicMesh m, float t, float dur, float len) {
        float go = fly(t, dur), x = HX + (len - HX) * go, in = smooth(t / 2), y = HY + (0.3f - HY) * go + 0.9f * go * (1 - go), z = HZ * (1 - ease(go * 3)), left = 1 - smooth((t - dur + 1));
        fig(m, HEAVY, x, y - 0.3f * in, z, 0.65f / HEAVY_H * in, -PI / 2, go * TAU, left); trail(m, x - 0.2f, y, z, t, 0.16f, PLUM, TANC); if (go < 0.02f) wisp(m, HX, HY, HZ, 0.3f, t, dur, 8, 6, PLUM);
    }
    private static void heavyHit(MagicMesh m, float t, float dur) {
        boom(m, t, dur, 0.9f, PLUM, TANC); float left = 1 - smooth((t - dur + 6) / 6); ring(m, 0, 0, 2.4f, t, 14, 12, 0.35f, PLUM, DIRTC); web(m, 0, 0, 2.2f, ease(t / 6), 8, 0.11f, left, PALE, 7); clods(m, 0, 0, t, 12, 8, 0.3f, 1.6f, 1.0f, 0.09f, 3);
    }
    /** Heavy Mr. Mushroom drops on the foe and sits there, its weight sinking the ground. */
    private static void pinned(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 9) / 9), fall = clamp(t / 6), y = G + 1.55f + 4.0f * (1 - fall * fall), squash = t < 6 ? 0 : 0.1f * (float) Math.exp(-(t - 6) * 0.2f) * sin((t - 6) * 1.1f);
        fig(m, HEAVY, 0, y - squash, 0, 2.1f / HEAVY_H, -PI / 2, 0.04f * sin(t * 0.15f), left * clear(m, 0, y + 1, 0, 1.2f));
        if (t < 5) return; float e = t - 5; ring(m, 0, 0, 2.8f, e, 14, 16, 0.4f, DIRTC, PLUM); web(m, 0, 0, 2.3f, ease(e / 8), 9, 0.14f, left, PALE, 9); clods(m, 0, 0, e, 16, 9, 0.6f, 2.0f, 1.3f, 0.11f, 4);
        for (int i = 0; i < 4; i++) { float a = i * TAU / 4 + PI / 4; n = 0; for (int k = 0; k <= 5; k++) { float f = k / 5f; to(cos(a) * (1.3f - 0.9f * f), G + 1.7f * f, sin(a) * (1.3f - 0.9f * f), 0.09f * (1 - 0.4f * f)); } strip(m, -sin(a), 0, cos(a), alpha(PALE, left * ease(e / 6))); }
        for (int i = 0; i < 10; i++) { float q = frac(t * 0.04f + rnd(i, 3)), a = i * 0.63f; puff(m, cos(a) * 1.25f, G + 1.6f - 1.4f * q, sin(a) * 1.25f, 0.18f, i, (1 - q) * left, PLUM); }
    }
    private static void runFly(MagicMesh m, float t, float dur, float len) {
        float go = fly(t, dur), x = 3.2f + Math.max(0, len - 3.2f) * go, left = 1 - smooth((t - dur + 2) / 2), hop = Math.abs(sin(t * 0.9f)) * 0.22f;
        runner(m, x, G + hop, 0, PI / 2, t, 1.15f, left);
        for (int i = 0, k = m.some(14, 9); i < k; i++) { float back = 0.5f + i * 0.45f; if (x - back < 0.6f) break; puff(m, x - back, G + 0.15f + 0.012f * i, (i % 2 - 0.5f) * 0.7f, 0.2f + 0.02f * i, i, 1.0f - i / 14f, DIRTC); }
    }
    private static void runner(MagicMesh m, float x, float y, float z, float yaw, float t, float tall, float left) {
        float s = sin(t * 0.9f); PaintFigure.bend(1, 0, 0, 0.5f * s); PaintFigure.bend(2, 0, 0, 0.5f * s); PaintFigure.bend(3, 0.9f * s, 0, 0); PaintFigure.bend(4, -0.9f * s, 0, 0);
        fig(m, RUNNER, x, y, z, tall / 19, yaw, 0.12f, left * clear(m, x, y + tall * 0.6f, z, 0.9f));
    }
    /** A troop of small Mr. Mushrooms hurries past. */
    private static void troop(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 6) / 6);
        for (int i = 0; i < 5; i++) { float x = -1.5f + i * 0.2f + t * 0.22f - (i % 2) * 0.8f, z = (i - 2) * 0.9f; runner(m, x, G + Math.abs(sin(t * 0.9f + i)) * 0.18f, z, PI / 2, t + i * 3, 0.7f, left * ease((t - i) / 4));
            for (int k = 0; k < 3; k++) puff(m, x - 0.4f - k * 0.45f, G + 0.12f, z, 0.17f + 0.04f * k, i * 3 + k, left * (0.9f - k * 0.28f), DIRTC); }
    }
    private static void runHit(MagicMesh m, float t, float dur) {
        boom(m, t, dur, 0.9f, TANC, DIRTC); float left = 1 - smooth((t - dur + 7) / 7); ring(m, 0, 0, 2.6f, t, 14, 12, 0.35f, DIRTC, TANC);
        for (int i = 0; i < 4; i++) { float a = i * TAU / 4 + 0.5f, d = 0.5f + 1.6f * ease(t / 10); runner(m, cos(a) * d, G + 1.6f * sin(PI * clamp(t / 14)), sin(a) * d, PI / 2 - a, t * 1.5f + i, 0.7f, left); }
    }
    /** Talking Mr. Mushroom stands and listens: its jaw moves, rings of sound go out, small caps answer over the land. */
    private static void talking(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 8) / 8), jaw = Math.max(0, sin(t * 0.9f)) * 0.5f;
        PaintFigure.bend(1, jaw, 0, 0); grow(m, TALK, TALK_H, 4.8f, 0.9f, 1.8f, -PI / 2, t, left, 1);
        web(m, 4.8f, 0, r, ease(t / 20), 12, 0.11f, left * 0.9f, PALE, 11);
        for (int i = 0; i < 3; i++) { float e = frac((t - i * 7) / 21f); if (t < i * 7) continue; float d = r * e; for (int k = 0, u = m.some(26, 16); k < u; k++) { float a = k * TAU / u; spore(m, 4.8f + cos(a) * d, G + 0.25f + 0.15f * sin(k * 3 + t * 0.3f), sin(a) * d, 0.11f * (1 - e) * left, a, GOLD); } }
        for (int i = 0; i < 7; i++) { float a = i * 2.4f + 0.7f, d = r * (0.45f + 0.5f * rnd(i, 2)); grow(m, RED, RED_H, 4.8f + cos(a) * d, sin(a) * d, 0.8f, a, t - 4 - i * 2, left, i);
            if (t > 14 + i * 2) puff(m, 4.8f + cos(a) * d, G + 1.3f + 0.2f * sin(t * 0.2f + i), sin(a) * d, 0.16f, i, left, GOLD); }
    }
    private static void shout(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 10) / 10);
        for (int i = 0; i < 4; i++) { float e = (t - i * 6) / 18f; if (e < 0 || e > 1) continue; for (int k = 0, u = m.some(24, 14); k < u; k++) { float a = k * TAU / u; spore(m, cos(a) * (0.4f + 3 * e), sin(a) * (0.4f + 3 * e) * 0.6f + 0.6f, 1.4f * e, 0.13f * (1 - e) * left, a, GOLD); } }
        motes(m, 0, -0.9f, 0, 1.6f, 2.2f, 0.09f, 18, 5, t, left, GOLD);
    }
    /** Spore armour: brackets of shelf fungus close round the body and a low spore haze turns about the feet. */
    private static void armourUp(MagicMesh m, float t, float dur) {
        float in = ease(t / 8), left = 1 - smooth((t - dur + 8) / 8);
        for (int i = 0; i < 9; i++) { int lv = i % 3; float a = i * TAU / 9 + t * 0.07f, d = 0.62f + 1.2f * (1 - in), y = -0.7f + 0.33f * lv; fig(m, SHELF, cos(a) * d, y, sin(a) * d, 0.038f, PI / 2 - a, 0.1f, left * clear(m, cos(a) * d, y, sin(a) * d, 0.9f)); }
        for (int i = 0; i < 10; i++) { float a = i * TAU / 10 - t * 0.09f; puff(m, cos(a) * 0.95f, -0.8f, sin(a) * 0.95f, 0.22f, i, left, i % 2 == 0 ? TANC : OLIVE); }
        motes(m, 0, -0.95f, 0, 1.1f, 1.7f, 0.06f, 16, 7, t, left, PALE);
    }
    private static void armourRing(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 10) / 10); web(m, 0, 0, 2.0f, ease(t / 10), 8, 0.12f, left, PALE, 13); ring(m, 0, 0, 2.6f, t, 14, 14, 0.3f, TANC, OLIVE);
        for (int i = 0; i < 7; i++) { float a = i * TAU / 7; grow(m, i % 2 == 0 ? BROWN : TAN, BROWN_H, cos(a) * 1.5f, sin(a) * 1.5f, 0.4f, a, t - i, left, i); }
    }
    /** A wall of packed mushrooms shoves up in a curve ahead of the caster. */
    private static void wall(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 12) / 12), low = own(m, 0, 0) ? 0.6f : 1;      // its caster sees over it
        for (int i = 0; i < 9; i++) { float u = i - 4, z = u * 0.75f, x = 3.6f - 0.06f * u * u; grow(m, i % 2 == 0 ? TAN : i % 4 == 1 ? RED : BROWN, TAN_H, x, z, (0.95f + 0.35f * rnd(i, 1)) * low, -PI / 2 + u * 0.08f, t - Math.abs(u), left, i);
            if (i % 2 == 0) grow(m, i % 4 == 0 ? RED : BROWN, RED_H, x + 0.55f, z + 0.35f, 0.55f, -PI / 2, t - 3 - Math.abs(u), left, i + 9); }
        for (int i = 0; i < 6; i++) fig(m, SHELF, 3.2f - 0.06f * (i - 2.5f) * (i - 2.5f), G + 0.25f + 0.2f * (i % 3), (i - 2.5f) * 0.95f, 0.05f, -PI / 2, 0, left * ease((t - 8) / 6));
        motes(m, 3.6f, G, 0, 3.2f, 2.4f, 0.07f, 16, 9, t, left, PALE);
    }
    private static void wallUp(MagicMesh m, float t, float dur) { float left = 1 - smooth((t - dur + 6) / 6); for (int i = 0; i < 9; i++) puff(m, 3.6f, G + 0.3f, (i - 4) * 0.75f, 0.45f + 0.02f * t, i, left * (1.1f - t / 25f), DIRTC); clods(m, 3.6f, 0, t, 18, 10, 0.5f, 1.6f, 1.6f, 0.1f, 5); }
    /** Mycelium Mending: soft glowing threads and caps round the wounded, motes rising. */
    private static void mend(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 10) / 10); web(m, 0, 0, r, ease(t / 14), 12, 0.13f, left, TEAL, 15);
        for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + 0.3f; grow(m, GLOW, GLOW_H, cos(a) * r * 0.8f, sin(a) * r * 0.8f, 0.6f + 0.2f * (i % 2), a, t - 3 - i, left, i); }
        motes(m, 0, G, 0, r, 2.4f, 0.09f, 30, 11, t, left, TEAL);
    }
    private static void mendUp(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 8) / 8);
        for (int s = 0; s < 3; s++) { n = 0; for (int k = 0; k <= 12; k++) { float f = k / 12f * ease(t / 12), a = s * TAU / 3 + f * 5 + t * 0.12f; to(cos(a) * 0.75f, -0.95f + 2.0f * f, sin(a) * 0.75f, 0.09f * (1 - 0.6f * f)); } strip(m, 0, 1, 0, alpha(TEAL, left)); }
        motes(m, 0, -0.95f, 0, 1.0f, 2.3f, 0.09f, 20, 13, t * 2, left, TEAL);
    }
    private static void cloudFly(MagicMesh m, float t, float dur, float len) {
        float go = fly(t, dur), x = HX + (len - HX) * go, in = smooth(t / 2), y = HY * (1 - ease(go * 3)), z = HZ * (1 - ease(go * 3)), left = 1 - smooth((t - dur + 1));
        for (int i = 0; i < 4; i++) { float g = i * TAU / 4 + t * 0.6f; puff(m, x - 0.1f * i, y + sin(g) * 0.18f, z + cos(g) * 0.18f, 0.28f * in, i, left, i % 2 == 0 ? TANC : OLIVE); }
        trail(m, x, y, z, t, 0.2f, TANC, OLIVE); if (go < 0.02f) wisp(m, HX, HY, HZ, 0.34f, t, dur, 10, 7, TANC);
    }
    private static void cloudBoom(MagicMesh m, float t, float dur) { boom(m, t, dur, 1.2f, TANC, DIRTC); ring(m, 0, 0, 3, t, 16, 14, 0.45f, TANC, DIRTC); }
    /** The spore cloud settles; morels stand up in it and go on smoking. */
    private static void morels(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 14) / 14);
        for (int i = 0; i < 5; i++) { float a = i * 2.4f, d = i == 0 ? 0.6f : r * 0.65f; float x = cos(a) * d, z = sin(a) * d; grow(m, MOREL, MOREL_H, x, z, 1.1f + 0.6f * rnd(i, 1), a, t - i * 2, left, i); float q = frac(t * 0.03f + rnd(i, 2)); puff(m, x, G + 1.5f + 1.3f * q, z, 0.25f + 0.45f * q, i, (1 - q) * left, TANC); }
        for (int i = 0, k = m.some(34, 22); i < k; i++) { float a = i * 2.4f + t * 0.02f * (i % 2 == 0 ? 1 : -1), d = r * (float) Math.sqrt((i + 0.5f) / k); puff(m, cos(a) * d, G + 0.35f + 0.5f * rnd(i, 3), sin(a) * d, 0.55f, i, left * ease((t - d * 2) / 9) * 0.85f, i % 3 == 0 ? DIRTC : TANC); }
        motes(m, 0, G, 0, r, 2.4f, 0.08f, 24, 15, t, left, GOLD);
    }
    private static void towerFly(MagicMesh m, float t, float dur, float len) {
        float go = fly(t, dur), x = HX + (len - HX) * go, in = smooth(t / 2), y = HY * (1 - ease(go * 3)) - 0.1f, z = HZ * (1 - ease(go * 3)), left = 1 - smooth((t - dur + 1));
        fig(m, GIANT, x, y - 0.25f * in, z, 0.55f / GIANT_H * in, PI / 2, t * 0.5f, left); trail(m, x - 0.2f, y, z, t, 0.18f, GOLD, TANC); if (go < 0.02f) wisp(m, HX, HY, HZ, 0.34f, t, dur, 10, 9, GOLD);
    }
    private static void towerHit(MagicMesh m, float t, float dur) { boom(m, t, dur, 1.4f, TANC, GOLD); ring(m, 0, 0, 3.6f, t, 16, 16, 0.5f, DIRTC, TANC); clods(m, 0, 0, t, 20, 12, 0.5f, 2.6f, 2.0f, 0.13f, 6); web(m, 0, 0, 2.8f, ease(t / 6), 10, 0.14f, 1 - smooth((t - dur + 8) / 8), PALE, 17); }
    /** Towering Mr. Mushroom rises, lifts both fists and slams them down. */
    private static void tower(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 12) / 12), up = ease(t / 14), lift = smooth((t - 14) / 10) - smooth((t - 30) / 3), down = smooth((t - 30) / 3) - smooth((t - 44) / 8), a = -0.9f * lift + 0.55f * down, y = G - (1 - up) * 5;
        PaintFigure.bend(1, 0, 0, a); PaintFigure.bend(2, 0, 0, a * 0.5f); PaintFigure.bend(3, 0, 0, -a); PaintFigure.bend(4, 0, 0, -a * 0.5f);
        { int was = m.quads(); GIANT.draw(m, 1.0f, y, 0, 5.2f / GIANT_H, -PI / 2, -0.1f * lift + 0.18f * down, G - y - 0.02f, 99, 0.05f, alpha(WHITE, left * clear(m, 1, G + 3, 0, 2.2f))); lit(m, was); PaintFigure.rest(); }
        web(m, 1, 0, 3.6f, ease(t / 16), 12, 0.18f, left, PALE, 19); ring(m, 1, 0, 2.6f, t, 16, 14, 0.5f, DIRTC, TANC);
        if (t > 32) { float e = t - 32; ring(m, -0.8f, 0, 4.5f, e, 18, 24, 0.55f, DIRTC, TANC); clods(m, -0.8f, 0, e, 22, 13, 0.6f, 2.4f, 2.0f, 0.13f, 8); }
        for (int i = 0; i < 6; i++) { float g = i * 2.4f; grow(m, i % 2 == 0 ? RED : TAN, RED_H, 1 + cos(g) * 2.6f, sin(g) * 2.6f, 0.55f, g, t - 6 - i, left, i); }
    }
    /** Mycelium Bloom: the whole ground webs over and every knot of it bursts into a mushroom. */
    private static void bloom(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 16) / 16); web(m, 0, 0, r, ease(t / 22), 16, 0.16f, left, PALE, 21);
        for (int i = 0; i < 16; i++) { float a = i * 2.4f, d = r * (0.25f + 0.72f * (float) Math.sqrt((i + 0.5f) / 16f)), e = t - 5 - d * 3, x = cos(a) * d, z = sin(a) * d; grow(m, i % 4 == 0 ? RED : i % 4 == 1 ? TAN : i % 4 == 2 ? BROWN : GLOW, TAN_H, x, z, 0.7f + 1.0f * rnd(i, 3), a, e, left, i);
            if (e > 6 && e < 30) puff(m, x, G + 1.3f + (e - 6) * 0.05f, z, 0.3f + (e - 6) * 0.03f, i, (1 - (e - 6) / 24f) * left, i % 2 == 0 ? GOLD : OLIVE); }
        motes(m, 0, G, 0, r, 2.8f, 0.09f, 36, 17, t, left, PALE);
    }
    private static void bloomUp(MagicMesh m, float t, float dur) { float left = 1 - smooth((t - dur + 6) / 6); ring(m, 0, 0, 4, t, 18, 18, 0.4f, GOLD, OLIVE); motes(m, 0, -0.95f, 0, 1.4f, 2.6f, 0.1f, 20, 19, t * 2, left, PALE); }
    /** A great red cap springs up underfoot, squashes and throws its rider. */
    private static void bounce(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 6) / 6), press = t < 4 ? -0.25f * (t / 4) : 0.45f * (float) Math.exp(-(t - 4) * 0.16f) * sin((t - 4) * 0.8f + 0.4f), tall = 0.62f * (1 + press);
        grow(m, RED, RED_H, 0, 0, Math.max(0.2f, tall), 0, t + 3, left, 2); ring(m, 0, 0, 2.6f, t - 3, 12, 14, 0.3f, TANC, DIRTC);
        for (int i = 0; i < 8; i++) { float a = i * TAU / 8, d = 0.9f + 0.6f * ease(t / 8); n = 0; for (int k = 0; k <= 3; k++) { float h = k / 3f; to(cos(a) * d, -0.9f + (0.3f + 1.6f * ease((t - 4) / 7)) * h, sin(a) * d, 0.05f * sin(PI * (0.1f + 0.8f * h))); } strip(m, -sin(a), 0, cos(a), alpha(PALE, left * (1 - smooth((t - 9) / 8)))); }
        motes(m, 0, -0.9f, 0, 1.3f, 2.4f, 0.09f, 16, 21, t * 2, left, PALE);
    }
    private static void puffFly(MagicMesh m, float t, float dur, float len) {
        float go = fly(t, dur), x = HX + (len - HX) * go, in = smooth(t / 2), left = 1 - smooth((t - dur + 1));
        for (int i = 0; i < 5; i++) { float u = i - 2, spread = sin(PI * go) * 1.0f, y = HY * (1 - ease(go * 3)) + 0.25f * (i % 2) * spread, z = HZ * (1 - ease(go * 3)) + u * 0.5f * spread, xx = x - 0.35f * Math.abs(u);
            if (xx < HX) xx = HX; fig(m, PUFF, xx, y - 0.14f, z, 0.3f / 12.4f * in, t * 0.35f + i, sin(t * 0.5f + i) * 0.5f, left);
            for (int k = 1; k < 4; k++) if (xx - k * 0.4f > HX) puff(m, xx - k * 0.4f, y, z, 0.09f + 0.03f * k, i * 4 + k, 1 - k * 0.27f, PALE); }
    }
    private static void puffPop(MagicMesh m, float t, float dur) {
        boom(m, t, dur, 0.8f, PALE, VENOM); float left = 1 - smooth((t - dur + 7) / 7);
        for (int i = 0; i < 4; i++) { float a = i * TAU / 4 + 0.6f, e = t - i * 2; if (e < 0) continue; float x = cos(a) * 1.1f, z = sin(a) * 1.1f, y = 0.2f * (i % 2); puff(m, x, y, z, 0.3f + 0.5f * ease(e / 7), i + 2, left * (1.2f - e / 16f), i % 2 == 0 ? PALE : VENOM);
            for (int k = 0; k < 4; k++) fig(m, FLAP, x + cos(k * PI / 2) * e * 0.08f, y - e * e * 0.003f, z + sin(k * PI / 2) * e * 0.08f, 0.018f * (1 - smooth((e - 8) / 8)), PI / 2 - k * PI / 2, e * 0.2f, left); }
    }
    /** Deathcap Garden: white death caps in a sick green haze, little skulls in what they breathe out. */
    private static void deathGarden(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 14) / 14); web(m, 0, 0, r * 1.05f, ease(t / 14), 13, 0.15f, left, PLUM, 23);
        for (int i = 0; i < 9; i++) { float d = i == 0 ? 0.8f : r * (i < 5 ? 0.45f : 0.85f), a = i * 2.4f, x = cos(a) * d, z = sin(a) * d; grow(m, DEATH, DEATH_H, x, z, 0.9f + 0.6f * rnd(i, 1), atanYaw(-x, -z), t - 2 - i * 2, left, i);
            if (i % 2 == 0 && t > 20) { float q = frac(t * 0.022f + rnd(i, 2)); fig(m, SKULL, x, G + 1.6f + 1.2f * q, z, 0.035f * sin(PI * q), t * 0.06f + i, 0, left * clear(m, x, G + 2, z, 0.8f)); puff(m, x, G + 1.45f + 1.2f * q, z, 0.3f, i, (1 - q) * left, VENOM); } }
        for (int i = 0, k = m.some(36, 24); i < k; i++) { float a = i * 2.4f - t * 0.018f, d = r * (float) Math.sqrt((i + 0.5f) / k); puff(m, cos(a) * d, G + 0.2f, sin(a) * d, 0.55f, i, left * ease((t - d * 2) / 10) * 0.8f, i % 3 == 0 ? PLUM : VENOM); }
        motes(m, 0, G, 0, r, 2.0f, 0.07f, 22, 23, t, left, VENOM);
    }
    private static float atanYaw(float x, float z) { return (float) Math.atan2(x, z); }
    /** Spore Apocalypse: the land webs over, giant mushrooms heave up, swell, and burst into one great rising spore cloud. */
    private static void apocalypse(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 22) / 22), e = t - 180; web(m, 0, 0, 19, ease(t / 120), m.some(18, 11), 0.45f, left, PALE, 25); web(m, 0, 0, 9, ease(t / 60), m.some(12, 8), 0.25f, left, PALE, 27);
        for (int i = 0; i < 13; i++) { float a = i * 2.4f, d = 6 + 12 * (float) Math.sqrt((i + 0.5f) / 13f), x = cos(a) * d, z = sin(a) * d, born = t - 14 - i * 7, swell = 1 + 0.18f * smooth((t - 150) / 30) + 0.03f * sin(t * 0.5f + i) * smooth((t - 130) / 30);
            if (e > 4) swell *= 1 - 0.25f * smooth((e - 4) / 30);
            grow(m, i % 4 == 0 ? RED : i % 4 == 1 ? DEATH : i % 4 == 2 ? MOREL : TAN, i % 4 == 2 ? MOREL_H : i % 4 == 1 ? DEATH_H : RED_H, x, z, (2.6f + 3.6f * rnd(i, 1)) * swell, atanYaw(-x, -z), born * 0.5f, left, i);
            if (e > 0) puff(m, x, G + 3 + e * 0.14f * (0.6f + rnd(i, 2)), z, 1.0f + e * 0.05f, i, left * (1.1f - e / 80f), i % 3 == 0 ? PLUM : i % 3 == 1 ? OLIVE : TANC); }
        for (int i = 0, k = m.some(10, 5); i < k; i++) { float a = i * TAU / k + 0.3f; grow(m, i % 2 == 0 ? BROWN : GLOW, BROWN_H, cos(a) * 3.6f, sin(a) * 3.6f, 0.9f, a, t - 30 - i * 3, left, i + 30); }
        for (int i = 0, k = m.some(32, 16); i < k; i++) { float a = i * 2.4f + t * 0.006f, d = 18 * (float) Math.sqrt((i + 0.5f) / k); puff(m, cos(a) * d, G + 0.5f + 0.4f * sin(t * 0.05f + i), sin(a) * d, 1.1f + 0.5f * rnd(i, 3), i, left * smooth((t - 30 - d * 3) / 40) * 0.8f, i % 3 == 0 ? TANC : OLIVE); }
        motes(m, 0, G, 0, 17, 9, 0.22f, 36, 27, t, left * ease(t / 60), GOLD);
        if (e < 0) return; float rise = ease(e / 40);
        for (int i = 0, k = m.some(20, 14); i < k; i++) { float f = i / (float) k; puff(m, 13 + sin(i * 2.4f) * 1.2f, G + 1 + 12 * rise * f, cos(i * 2.4f) * 1.2f, 1.5f + 0.8f * f, i, left, i % 2 == 0 ? TANC : OLIVE); }
        for (int i = 0, k = m.some(30, 20); i < k; i++) { float a = i * 2.4f, d = (2 + 5.5f * rnd(i, 5)) * rise; puff(m, 13 + cos(a) * d, G + 13 * rise + 2.2f * (rnd(i, 6) - 0.5f) - d * 0.18f, sin(a) * d, 1.9f, i, left, i % 4 == 0 ? PLUM : i % 4 == 1 ? GOLD : OLIVE); }
        ring(m, 13, 0, 15, e, 30, 22, 1.2f, TANC, OLIVE); clods(m, 13, 0, e, 26, 12, 2, 8, 3, 0.35f, 9);
    }
}
