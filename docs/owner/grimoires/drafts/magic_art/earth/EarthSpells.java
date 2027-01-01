package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSoft.puff;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Earth Magic, one drawing for every spell: heavy blocks of the ground itself (sixteen pixels a block), clay figures, dust and a little amber mana in the seams. */
final class EarthSpells extends MagicArt {
    private static final String[] PAGES = {"spike_line", "wall", "mother_earth_split", "boulder_shot", "witch_hunter_claws", "rampaging_mother_earth", "earth_golem", "earth_armor",
        "sinkhole", "rising_ground", "ground_wall", "mud_wall_cliff", "dirt_clod_seal", "giant_king_of_wisdom", "march_of_holy_fools"};
    private static final int SPIKES = 0, WALL = 1, SPLIT = 2, BOULDER = 3, CLAWS = 4, RAMPAGE = 5, GOLEM = 6, ARMOR = 7, SINK = 8, RISING = 9, GUARD = 10, CLIFF = 11, SEAL = 12, KING = 13, FOOLS = 14;
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure MOTHER = new PaintFigure("earth_mother", KIT), MYOO = new PaintFigure("earth_myoo", KIT), FOOL = new PaintFigure("earth_fool", KIT),
        CLAW = new PaintFigure("earth_claw", KIT), FIST = new PaintFigure("earth_fist", KIT), ROCK = new PaintFigure("earth_boulder", KIT);
    private static final int DIRT = 0, STONE = 1, GRASS = 2, TOP = 3, MUD = 4, DEEP = 5, CLAY = 6, VEIN = 7;
    private static final int DUST0 = 0xFF7E6444, DUST1 = 0xFFD2BA94, AMBER = 0xFFFFC23A, PALE = 0xFFFFF0C0, SHADOW = 0xFF120B06;
    private static float G = -1.5f;                                          // the ground: 1.5 under a cast, 0 under a zone
    private static boolean across;                                          // the two walls stand across the look: x and z change places
    private static final float[] B = new float[9], Q = new float[20];
    private static final int[] C = new int[4];

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ parts
    /** Turns B: first round x (pitch: the top goes to +z), then round z (roll: the top goes to -x), then round y. */
    private static void aim(float yaw, float pitch, float roll) {
        float cp = cos(pitch), sp = sin(pitch), cr = cos(roll), sr = sin(roll), cy = cos(yaw), sy = sin(yaw);
        B[0] = cr * cy; B[1] = sr; B[2] = -cr * sy;
        B[3] = -sr * cp * cy + sp * sy; B[4] = cr * cp; B[5] = sr * cp * sy + sp * cy;
        B[6] = sr * sp * cy + cp * sy; B[7] = -cr * sp; B[8] = -sr * sp * sy + cp * cy;
    }
    /** A block of the ground: middle, size, turn. Only the faces that look at you, each with its own patch of the tile. */
    private static void block(MagicMesh m, int tile, float x, float y, float z, float w, float h, float d, float yaw, float pitch, float roll, float tone, int seed) {
        if (w < 0.03f || h < 0.03f || d < 0.03f) return;
        if (across) { float k = x; x = z; z = k; k = w; w = d; d = k; k = pitch; pitch = -roll; roll = -k; yaw = -yaw; }
        aim(yaw, pitch, roll);
        for (int f = 0; f < 6; f++) {
            int a = f / 2, iu = a == 0 ? 2 : 0, iv = a == 1 ? 2 : 1; float s = f % 2 == 0 ? 1 : -1;
            float ha = (a == 0 ? w : a == 1 ? h : d) / 2, su = iu == 0 ? w : d, sv = iv == 1 ? h : d;
            float nx = B[a * 3] * s, ny = B[a * 3 + 1] * s, nz = B[a * 3 + 2] * s, cx = x + nx * ha, cy = y + ny * ha, cz = z + nz * ha;
            if (nx * (m.eye(0) - cx) + ny * (m.eye(1) - cy) + nz * (m.eye(2) - cz) <= 0) continue;
            int t = tile != GRASS ? tile : a != 1 ? GRASS : s * B[4] > 0 ? TOP : DIRT;
            float tu = Math.min(64, Math.max(2, Math.round(su * 16))), tv = Math.min(64, Math.max(2, Math.round(sv * 16)));
            float u0 = t * 64 + (int) (rnd(seed, f) * (64 - tu)), v0 = 448 + (t == GRASS ? 0 : (int) (rnd(seed, f + 9) * (64 - tv)));
            float k = clamp(0.66f + 0.36f * (nx * 0.36f + ny * 0.86f + nz * 0.30f)) * tone;
            int col = 0xFF000000 | (int) (255 * clamp(k)) * 0x010101;
            for (int c = 0; c < 4; c++) {
                float p = c == 1 || c == 2 ? 1 : -1, q = c < 2 ? 1 : -1, pu = p * su / 2, pv = q * sv / 2;
                Q[c * 5] = cx + B[iu * 3] * pu + B[iv * 3] * pv; Q[c * 5 + 1] = cy + B[iu * 3 + 1] * pu + B[iv * 3 + 1] * pv; Q[c * 5 + 2] = cz + B[iu * 3 + 2] * pu + B[iv * 3 + 2] * pv;
                Q[c * 5 + 3] = (u0 + (p > 0 ? tu : 0)) / 512f; Q[c * 5 + 4] = (v0 + (q < 0 ? tv : 0)) / 512f; C[c] = col;
            }
            m.face(KIT, false, Q, C);
        }
    }
    /** A spear of stone: blocks that step in to a point, leaning. x, y, z its foot. */
    private static void spike(MagicMesh m, float x, float y, float z, float high, float wide, float yaw, float pitch, float roll, int low, int top, int seed) {
        if (high < 0.1f) return;
        float at = 0;
        for (int k = 0; k < 4; k++) {
            float l = high * (k == 0 ? 0.36f : k == 1 ? 0.28f : k == 2 ? 0.22f : 0.18f), w = wide * (k == 0 ? 1 : k == 1 ? 0.70f : k == 2 ? 0.44f : 0.20f);
            aim(yaw, pitch, roll); float ux = B[3], uy = B[4], uz = B[5], c = at + l / 2;
            block(m, k < 2 ? low : top, x + ux * c, y + uy * c, z + uz * c, w, l * 1.08f, w, yaw, pitch, roll, k == 3 ? 1.12f : 1, seed * 7 + k);
            at += l;
        }
    }
    /** Cubes thrown out of the ground; they fall back on it. {@code e} 0..1. */
    private static void chips(MagicMesh m, float x, float y, float z, float reach, float high, float size, float e, int many, int salt, float ground) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float a = i * 2.4f + salt, q = reach * (0.25f + 0.75f * rnd(i, salt)) * ease(e * 1.25f), s = size * (0.55f + 0.9f * rnd(i, salt + 1)) * smooth((1 - e) * 4);
            float py = Math.max(ground + s / 2, y + high * (0.35f + 0.65f * rnd(i, salt + 2)) * (4 * e - 3.6f * e * e));
            block(m, i % 5 == 0 ? STONE : i % 5 == 1 ? GRASS : i % 5 == 2 ? DEEP : DIRT, x + cos(a) * q, py, z + sin(a) * q, s, s, s, a + e * 4, e * 7 + i, e * 3, 1, i + salt);
        }
    }
    /** A ring of dust that rolls outwards over the ground. */
    private static void dust(MagicMesh m, float x, float y, float z, float r, float size, float e, int many, int salt) {
        if (e <= 0 || e >= 1) return;
        if (across) { float k = x; x = z; z = k; }
        for (int i = 0, n = m.some(many, many / 2); i < n; i++) {
            float a = i * TAU / n + rnd(i, salt), q = r * (0.35f + 0.65f * ease(e)) * (0.85f + 0.3f * rnd(i, salt + 1));
            puff(m, x + cos(a) * q, y + size * (0.35f + 0.5f * e), z + sin(a) * q, size * (0.55f + 0.7f * e), DUST0, DUST1, 0.62f * smooth(e * 7) * (1 - smooth((e - 0.35f) / 0.65f)), i + salt, e * 20);
        }
    }
    private static void crack(MagicMesh m, float x, float y, float z, float r, float turn, float left) {
        m.sign(CRACK, false, x, y + 0.02f, z, 0, 1, 0, r, turn, alpha(SHADOW, left));
    }
    /** A flat round patch on the ground, its own colour in the middle and another at the rim. */
    private static void disc(MagicMesh m, float x, float y, float z, float r, int middle, int rim) {
        if (r < 0.05f) return;
        for (int i = 0; i <= 18; i++) { float a = i % 18 * TAU / 18, q = r * (0.90f + 0.18f * rnd(i % 18, 5)); m.node(x, y, z, 0.5f, 0.5f, middle); m.node(x + cos(a) * q, y, z + sin(a) * q, 0.5f, 0.5f, rim); }
        m.net(MOON, false, 2);
    }
    private static float out(float t, float dur, float ticks) { return smooth((t - dur + ticks) / ticks); }
    private static float over(float x) { x = clamp(x); return ease(x) * (1 + 0.18f * sin(PI * x)); }

    // ------------------------------------------------------------------ casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        FlowSoft.floor = G = -1.5f; across = false;
        if (spell != BOULDER) return false;
        boulder(m, t, dur, len, p);
        return true;
    }

    /** Earth Spikes: a stomp, then a crack races away and a fan of stone spears bursts up at every block, two ticks apart, each higher than the last. */
    private void spikes(MagicMesh m, float t, float dur, float len) {
        int n = Math.max(1, Math.min(14, Math.round(len)));
        float sink = out(t, dur, 8);
        m.wave(0.9f, G + 0.08f, 0, 0, 1, 0, 1.8f, clamp(t / 7), PALE);
        dust(m, 0.9f, G, 0, 1.6f, 0.45f, t / 12, 7, 3);
        chips(m, 1.2f, G, 0, 1.6f, 1.6f, 0.22f, (t + 1) / 14, 8, 2, G);
        for (int k = 1; k <= n; k++) {
            float at = 2 * k, near = Math.min(1, 0.3f + 0.17f * k), up = near * over((t - at + 2.2f) / 3.5f) * (1 - sink), x = len * k / n, g = 0.45f + 0.55f * k / n;
            if (t < at - 3) break;
            crack(m, x - 0.5f, G + 0.003f * k, 0, 0.95f, k * 1.9f, (1 - sink) * clamp((t - at + 3) / 2));
            float side = k % 2 == 0 ? 1 : -1;
            spike(m, x, G - 0.15f, 0.35f * side, (2.2f + 1.7f * g) * up, 0.62f + 0.24f * g, 0, 0.14f * side, -0.34f, STONE, k % 3 == 0 ? VEIN : CLAY, k);
            spike(m, x - 0.3f, G - 0.1f, -1.15f * side, (1.5f + 1.2f * g) * up, 0.46f + 0.14f * g, 0, -0.62f * side, -0.22f, STONE, CLAY, k + 40);
            spike(m, x + 0.15f, G - 0.1f, 1.5f * side, (1.0f + 1.0f * g) * up, 0.36f + 0.1f * g, 0, 0.80f * side, -0.18f, DEEP, STONE, k + 80);
            float e = (t - at + 1) / 11;
            chips(m, x, G, 0, 1.3f, 1.8f, 0.17f, e, 5, k * 3, G);
            if (e > 0 && e < 1) puff(m, x, G + 0.35f, -0.7f * side, 0.45f + 0.6f * e, DUST0, DUST1, 0.55f * sin(PI * e), k, t);
        }
    }

    /** Mud Wall Partition: a wet screen of mud pours UP both faces of the wall from a heap at its foot, curls over in a smooth lip, and slides down again. */
    private void mudScreen(MagicMesh m, float t, float dur, float len) {
        float fall = out(t, dur, 9), high = 3.35f;
        int cols = m.some(10, 6);
        float w = (len + 0.5f) / cols;
        for (int side = -1; side <= 1; side += 2) for (int i = 0; i < cols; i++) {
            float x = -0.25f + w * (i + 0.5f), mid = Math.abs(i - (cols - 1) / 2f) / cols, up = over((t - mid * 4) / 6) * (1 - fall);
            float h = (high + 0.38f * sin(i * 1.25f - t * 0.55f)) * up, z = side * (0.60f + 0.10f * sin(i * 2.3f - t * 0.4f));
            if (h < 0.1f) continue;
            block(m, MUD, x, G + h / 2, z, w * 1.02f, h, 0.20f, 0, 0, 0, i % 2 == 0 ? 1 : 0.9f, i + side * 20);
            block(m, DEEP, x, G + h * 0.14f, z + side * 0.14f, w * 1.02f, h * 0.30f, 0.20f, 0, side * -0.25f, 0, 1, i + 60);
            block(m, CLAY, x, G + h + 0.06f, z + side * 0.10f, w * 1.04f, 0.24f, 0.44f, 0, side * 0.35f, 0, 1.05f, i + 30);       // the lip
            for (int k = 0; k < 2; k++) {                                              // tongues of wet mud that run up the face and flop over the lip
                float run = frac(t * 0.075f + rnd(i, side + 5) + k * 0.5f), thick = sin(PI * run);
                block(m, k == 0 ? CLAY : DEEP, x + (rnd(i, k + 8) - 0.5f) * w * 0.6f, G + h * run, z + side * (0.08f + 0.10f * thick), w * (0.35f + 0.4f * thick), 0.2f + 0.55f * thick, 0.16f + 0.16f * thick, 0, 0, 0, k == 0 ? 0.92f : 1.15f, i + 90 + k);
            }
        }
        for (int i = 0, n = m.some(14, 7); i < n; i++) {
            float x = -0.3f + (len + 0.6f) * (i + 0.5f) / n, side = i % 2 == 0 ? 1 : -1, s = (0.42f + 0.3f * rnd(i, 1)) * ease(t / 4) * (1 - fall);
            block(m, i % 3 == 0 ? DEEP : MUD, x, G + s * 0.3f, side * (0.85f + 0.2f * rnd(i, 2)), s, s * 0.8f, s, rnd(i, 4) * 3, 0.3f, 0.2f, 1, i);
        }
        chips(m, len / 2, G + 1, 0, len * 0.6f, 3.2f, 0.2f, t / 20, 14, 11, G);
        dust(m, len / 2, G, 0, len * 0.6f, 0.55f, t / dur, 9, 4);
    }

    /** Mud Wall Cliff: crags of layered rock and mud shoulder up out of the ground, uneven and taller than a man twice over, grass on their heads; then they crumble. */
    private void cliff(MagicMesh m, float t, float dur, float len) {
        float fall = out(t, dur, 6);
        int cols = 6;
        for (int i = 0; i < cols; i++) {
            float x = -0.2f + (len + 0.4f) * (i + 0.5f) / cols, up = over((t - 0.7f * ((i * 5) % cols)) / 4.5f) * (1 - fall);
            float tall = 2.7f + 1.9f * rnd(i, 12) + (i == 2 ? 0.8f : 0), h = tall * up, w = (len + 0.4f) / cols * 1.18f, lean = (rnd(i, 13) - 0.5f) * 0.16f;
            if (h < 0.15f) continue;
            float base = G - (tall - h) * 0.15f;
            block(m, DIRT, x, base + h * 0.16f, 0, w * 1.15f, h * 0.34f, 1.75f, lean, 0, 0, 1, i);
            block(m, STONE, x + lean, base + h * 0.46f, (i % 2) * 0.18f - 0.09f, w, h * 0.30f, 1.45f, -lean, 0, lean, 1, i + 10);
            block(m, MUD, x, base + h * 0.70f, -(i % 2) * 0.14f + 0.07f, w * 1.06f, h * 0.22f, 1.55f, lean * 2, 0, -lean, 1, i + 20);
            block(m, CLAY, x - lean, base + h * 0.89f, 0, w * 0.82f, h * 0.20f, 1.2f, lean, 0, lean * 2, 1.05f, i + 30);
            block(m, GRASS, x - lean, base + h * 1.02f, 0, w * 0.94f, 0.28f, 1.34f, lean, 0, lean * 2, 1, i + 40);
            spike(m, x, base + h * 1.05f, (rnd(i, 14) - 0.5f) * 0.6f, (0.5f + 0.7f * rnd(i, 15)) * up, 0.36f, i, 0.2f, lean * 3, STONE, STONE, i + 50);
        }
        for (int i = 0, n = m.some(10, 5); i < n; i++) {
            float side = i % 2 == 0 ? 1 : -1, f = clamp((t - 3 - i * 0.6f) / 9), s = 0.24f + 0.26f * rnd(i, 2);
            if (f <= 0) continue;
            block(m, STONE, len * rnd(i, 3), Math.max(G + s / 2, G + 3.4f * (1 - f * f)), side * (0.9f + 0.8f * f), s, s, s, i, f * 6, f * 4, 1, i);
        }
        dust(m, len / 2, G, 0, len * 0.7f, 0.7f, t / dur, 11, 9);
        chips(m, len / 2, G + 0.3f, 0, len * 0.6f, 2.2f, 0.24f, (t - dur * 0.55f) / (dur * 0.45f), 18, 6, G);
    }

    /** Divided Mother Earth: the ground tears into a long black chasm with molten amber in its depth, both lips heave up as great tilted slabs, stone teeth catch the feet. */
    private void split(MagicMesh m, float t, float dur, float len) {
        float run = ease(t / 6), shut = out(t, dur, 9), open = smooth(t / 5) * (1 - shut), far = len * run;
        if (far < 0.2f) far = 0.2f;
        int n = m.some(16, 10);
        for (int pass = 0; pass < 3; pass++) {
            float wide = pass == 0 ? 1.15f : pass == 1 ? 0.8f : 0.34f, y = G + 0.02f + pass * 0.012f;
            int col = pass == 0 ? 0xFF2A1A0E : pass == 1 ? SHADOW : blend(0xFFE05A08, AMBER, 0.5f + 0.5f * sin(t * 0.5f));
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n, x = far * f, zig = (rnd(i, 7) - 0.5f) * 0.55f, w = wide * open * Math.min(1, 4 * f + 0.25f) * Math.min(1, (1 - f) * 4 + 0.1f) * (0.8f + 0.4f * rnd(i, 8));
                m.node(x, y, zig - w, 0.5f, 0.5f, col); m.node(x, y, zig + w, 0.5f, 0.5f, col);
            }
            m.net(MOON, false, 2);
        }
        int slabs = Math.max(3, Math.round(len / 1.35f));
        for (int i = 0; i < slabs; i++) for (int side = -1; side <= 1; side += 2) {
            float x = len * (i + 0.5f + 0.18f * side) / slabs, at = 6 * (1 - (float) Math.cbrt(1 - Math.min(0.99f, x / len))), up = over((t - at) / 4) * (1 - shut);
            if (up <= 0.02f) continue;
            float tip = (0.45f + 0.95f * rnd(i, side + 3)) * up, wide = 1.1f + 0.9f * rnd(i, side + 6), l = len / slabs * (0.7f + 0.35f * rnd(i, side + 8)), z = side * (0.70f + wide / 2 * cos(tip)), yy = G + wide / 2 * sin(tip) - 0.1f, yaw = (rnd(i, side + 9) - 0.5f) * 0.45f;
            block(m, i % 2 == 0 ? DIRT : STONE, x, yy, z, l, 0.6f, wide, yaw, -side * tip, 0, 1, i * 3 + side);          // a bank of the ground, heaved aside
            block(m, GRASS, x + B[3] * 0.34f, yy + B[4] * 0.34f, z + B[5] * 0.34f, l * 1.02f, 0.16f, wide, yaw, -side * tip, 0, 1, i * 3 + side + 50);
            spike(m, x - 0.2f, G - 0.1f, side * (1.0f + wide * cos(tip)), (0.8f + 2.0f * rnd(i, side + 7)) * up * Math.min(1, 0.4f + 0.3f * i), 0.34f + 0.3f * rnd(i, side + 2), 0, side * 0.45f, 0.15f, DEEP, STONE, i + 130);
            if (i % 2 == (side + 1) / 2) { spike(m, x + 0.3f, G - 0.1f, side * 0.7f, 1.8f * up, 0.42f, 0, -side * 0.5f, 0, STONE, CLAY, i + 70); spike(m, x - 0.4f, G - 0.1f, -side * 0.75f, 1.1f * up, 0.34f, 0, side * 0.45f, -0.2f, DEEP, STONE, i + 90); }      // the teeth that hold the feet
            chips(m, x, G, 0, 1.4f, 2.2f, 0.19f, (t - at) / 13, 4, i * 5 + side, G);
        }
        dust(m, far * 0.5f, G, 0, len * 0.35f, 0.7f, t / 24, 9, 2);
        for (int i = 0, k = m.some(8, 4); i < k; i++) { float x = far * (i + 0.5f) / k, h = (1.3f + 1.3f * rnd(i, 2)) * open * (0.75f + 0.25f * sin(t * 0.7f + i * 2)); m.streak(STREAK, true, x, G, 0, 0, h, 0, 0.34f, alpha(AMBER, 0.8f), alpha(AMBER, 0)); }
        chips(m, 1.2f, G, 0, 2.2f, 3.0f, 0.3f, t / 16, 10, 41, G);
    }

    /** Boulder Shot: a great rock tears out of the ground beside the shoulder, leaves a crater, and is hurled tumbling with stones and dust wheeling round it. */
    private void boulder(MagicMesh m, float t, float dur, float len, float p) {
        float go = Math.min(len, 2.0f + 1.4f * t), f = clamp(go / len), join = smooth((go - len * 0.55f) / (len * 0.45f)), x = go, y = mix(-0.6f, 0.35f, smooth(t / 3)) - 0.35f * join, z = mix(2.0f, 0, join), size = 0.118f * p;
        float hit = clamp((t - (len - 2.0f) / 1.4f) / 3);
        crack(m, 1.5f, G, 2.0f, 1.9f * ease(t / 3), 0.4f, 1 - out(t, dur, 5));
        chips(m, 1.5f, G, 2.0f, 2.2f, 2.8f, 0.36f, (t + 1) / 13, 14, 3, G);
        dust(m, 1.5f, G, 2.0f, 1.7f, 0.65f, (t + 1) / 13, 7, 5);
        m.wave(1.2f, -0.2f, 1.7f, 1, 0, 0, 2.1f, clamp(t / 5), PALE);
        if (hit < 1) {
            PaintFigure.rest(); PaintFigure.bend(0, t * 0.55f, 0.6f, t * 0.34f);
            ROCK.draw(m, x, y, z, size * (0.7f + 0.3f * ease(t / 2)) * (1 - hit), 0, 0, -99, 99, 0.1f, 0xFFFFFFFF);
        }
        for (int i = 0, n = m.some(8, 5); i < n; i++) {                            // the stones that wheel round it
            float a = i * TAU / n + t * 0.75f, R = 1.55f * p * (1 - hit) * ease(t / 3), s = (0.28f + 0.2f * rnd(i, 2)) * p * (1 - hit);
            block(m, i % 3 == 0 ? DIRT : STONE, x - 0.3f - 0.25f * (i % 3), y + sin(a) * R, z + cos(a) * R, s, s, s, a, a * 2, i, 1, i);
            for (int j = 0; j <= 5; j++) { float g = a - j * 0.22f; m.point(x - 0.3f - 0.3f * j, y + sin(g) * R, z + cos(g) * R, 0.13f * p * (1 - j / 6f) * (1 - hit), alpha(0xFFB89668, 0.9f * (1 - j / 6f))); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        for (int i = 0, n = m.some(14, 8); i < n; i++) {
            float back = 1.1f + i * 0.5f, xx = go - back, s = 0.42f * p * (1 - 0.7f * i / (float) n) * (1 - f * hit);
            if (xx < 0.8f) continue;
            float a = i * 2.4f, zz = mix(2.0f, 0, smooth((xx - len * 0.55f) / (len * 0.45f)));
            if (i % 2 == 0) puff(m, xx, y - 0.1f, zz, (0.55f + 0.07f * i) * p, DUST0, DUST1, 0.65f * (1 - i / (float) n) * (1 - hit), i, t);
            else block(m, DIRT, xx, y + sin(a) * 0.8f * p - 0.05f * i, zz + cos(a) * 0.9f * p, s, s, s, a, t * 0.4f + i, i, 1, i);
        }
        float e = (t - (len - 2.0f) / 1.4f) / Math.max(4, dur - (len - 2.0f) / 1.4f);      // where it arrives it breaks
        if (e > 0 && e < 1) {
            m.wave(len, 0.35f, 0, 1, 0, 0, 3.0f * p, clamp(e * 2), PALE);
            sparks(m, len, 0.5f, 0, 2.6f * p, e * 1.4f, 14, 5, PALE, AMBER);
            chips(m, len, 0.3f, 0, 3.0f * p, 2.8f * p, 0.42f * p, e, 20, 7, G);
            dust(m, len, -0.6f, 0, 2.2f * p, 0.9f * p, e, 9, 11);
        }
    }

    /** Rampaging Mother Earth: the earth's own mother rises to the waist in a breaking wave of ground and rides it forward, raking with both arms, throwing all up; then she sinks. */
    private void rampage(MagicMesh m, float t, float dur, float len) {
        float w = clamp(t / 24), front = len * (1 - (1 - w) * (1 - w) * (1 - w)), sink = out(t, dur, 11), rise = over(t / 7), size = 0.15f;
        float x = Math.max(3.6f, front - 1.3f), y = G + 0.9f - 8f * (1 - rise) - 9f * sink + 0.14f * sin(t * 0.9f);
        float rake = sin(t * 0.55f);
        PaintFigure.rest();
        PaintFigure.bend(0, 0.22f + 0.08f * sin(t * 0.55f + 1), 0.14f * rake, 0);
        PaintFigure.bend(1, 0.05f, -0.10f * rake, 0.05f * sin(t * 0.4f));
        PaintFigure.bend(2, -0.45f - 1.05f * rake, 0, 0.82f); PaintFigure.bend(3, -0.85f + 0.35f * rake, 0, -0.15f);
        PaintFigure.bend(4, -0.45f + 1.05f * rake, 0, -0.82f); PaintFigure.bend(5, -0.85f - 0.35f * rake, 0, 0.15f);
        MOTHER.draw(m, x, y, 0, size, PI / 2, 0, -y + G - 0.3f, 99, 0.15f, 0xFFFFFFFF);
        // the eyes and the light in her breast
        float ey = y + 35.4f * size;
        if (rise > 0.6f && sink < 0.4f) { m.light(x + 1.6f, y + 2.4f, 0, 1.2f, AMBER, 0.5f * (1 - sink)); m.light(x + 1.7f, ey, 0, 0.75f, 0xFFFFE14A, 0.55f * (1 - sink)); }
        // the breaking crest at the front
        float crest = sin(PI * Math.min(1, 0.12f + w * 0.85f)) * (1 - sink);
        for (int i = 0, n = m.some(13, 9); i < n; i++) {
            float z = -2.5f + 5.0f * i / (n - 1f), side = z / 2.5f, h = (2.0f - 0.8f * Math.abs(side) + 0.7f * rnd(i, 4)) * (0.35f + 0.65f * crest) * ease(t / 3) * (1 - sink);
            float xx = Math.max(1.3f, front) - 0.45f * side * side - 0.2f * rnd(i, 5), lean = -0.45f - 0.25f * rnd(i, 6);
            block(m, i % 2 == 0 ? DIRT : STONE, xx, G + h * 0.36f, z, 0.55f, h * 0.9f, 0.52f, side * 0.35f, side * 0.28f, lean, 1, i);
            block(m, GRASS, xx + sin(-lean) * h * 0.48f, G + h * 0.36f + cos(lean) * h * 0.52f, z + side * 0.28f * h * 0.45f, 0.62f * (1 - sink), 0.34f * (1 - sink), 0.58f * (1 - sink), side * 0.35f, side * 0.28f, lean, 1, i + 20);
        }
        // the torn ground she leaves behind
        for (int i = 0, n = m.some(24, 12); i < n; i++) {
            float f = (i + 0.5f) / n, xx = len * f, at = 24 * (1 - (float) Math.cbrt(1 - f));
            if (t < at) continue;
            float e = clamp((t - at) / 10), side = i % 2 == 0 ? 1 : -1, z = side * (0.9f + 1.4f * rnd(i, 7)), h = (0.45f + 0.55f * rnd(i, 8)) * (1 - 0.55f * e) * (1 - sink);
            block(m, i % 3 == 0 ? STONE : GRASS, xx, G + h * 0.3f + 1.0f * sin(PI * e) * rnd(i, 9), z, 0.85f, h, 0.8f, rnd(i, 10), side * 0.5f, -0.3f, 1, i + 40);
        }
        for (int i = 0, n = m.some(8, 4); i < n; i++) {
            float a = (i + 0.5f) / n, z = -2.8f + 5.6f * a;
            puff(m, Math.max(1, front - 0.6f - rnd(i, 11)), G + 0.6f, z * 1.1f, 0.7f + 0.5f * w, DUST0, DUST1, 0.55f * (1 - sink) * ease(t / 4), i, t);
        }
        chips(m, Math.max(2, front - 0.5f), G + 0.5f, 0, 3.0f, 3.6f, 0.28f, (t - 3) / 30, 16, 4, G);
        chips(m, 1.6f, G, 0, 2.4f, 2.4f, 0.26f, t / 16, 10, 9, G);
        m.wave(1.4f, G + 0.1f, 0, 0, 1, 0, 3.0f, clamp(t / 10), PALE);
        chips(m, x, G + 1, 0, 2.4f, 1.8f, 0.34f, (t - dur + 12) / 12, 20, 13, G);
    }

    /** March of Holy Fools: rank after rank of lumpy clay men with hollow eyes clamber out of the ground and stride down the lane shoulder to shoulder, then slump back into mud. */
    private void march(MagicMesh m, float t, float dur, float len) {
        float k = dur / 18f, T = t / k, gone = out(t, dur, 4.5f * k);
        int ranks = m.some(5, 3);
        float gap = (len - 4) / (ranks - 1f), size = 0.082f;
        for (int i = 0; i < ranks; i++) {
            float at = i * 0.85f, up = over((T - at + 1.2f) / 3.6f), walk = Math.max(0, T - at - 1) * 0.20f, step = T * 1.25f + i * 1.7f;
            for (int j = -1; j <= 1; j++) {
                float x = 2.9f + gap * i + walk + (j == 0 ? 0.75f : 0), z = j * 1.95f + 0.12f * (rnd(i, j + 3) - 0.5f), s = size * (0.9f + 0.22f * rnd(i * 3 + j + 1, 4));
                float leg = sin(step + j * 2) * 0.75f, y = G - 2.4f * (1 - up) - 2.8f * gone + 0.09f * Math.abs(cos(step + j * 2));
                PaintFigure.rest(); PaintFigure.bend(0, 0.10f, 0.12f * leg, 0.06f * leg);
                PaintFigure.bend(1, 0.06f * leg, 0, 0.12f * sin(step * 0.5f + j));
                PaintFigure.bend(2, -0.55f - leg * 0.75f, 0, 0.1f); PaintFigure.bend(3, -0.55f + leg * 0.75f, 0, -0.1f);
                PaintFigure.bend(4, leg, 0, 0); PaintFigure.bend(5, -leg, 0, 0);
                FOOL.draw(m, x, y, z, s, PI / 2, 0, -y + G - 0.15f, 99, 0.1f, 0xFFFFFFFF);
                if (j == (i % 2 == 0 ? -1 : 1) && gone < 0.5f) {                   // one of each rank bears a standard with a single amber eye
                    float zz = z + j * 0.35f, top = y + 4.3f, bob = 0.08f * leg;
                    block(m, DEEP, x, y + 2.2f, zz, 0.16f, 4.2f, 0.16f, 0, 0, bob, 1, i);
                    block(m, CLAY, x, top, zz, 0.2f, 0.95f, 1.05f, 0, bob, 0, 1.05f, i + 30);
                    block(m, VEIN, x, top, zz, 0.26f, 0.46f, 0.46f, 0, PI / 4, 0, 1.2f, i);
                    block(m, GRASS, x, top + 0.58f, zz, 0.28f, 0.2f, 1.2f, 0, bob, 0, 1, i + 60);
                }
            }
            float e = (T - at + 1) / 9;
            if (e > 0 && e < 1) { puff(m, 2.7f + gap * i, G + 0.4f, (i % 2 == 0 ? 1.9f : -1.9f), 0.5f + 0.8f * e, DUST0, DUST1, 0.6f * sin(PI * e), i, t); crack(m, 2.9f + gap * i, G, 0, 2.3f, i * 2.1f, 1 - e); chips(m, 2.9f + gap * i, G, 0, 2.4f, 1.6f, 0.2f, e, 5, i * 7, G); }
            chips(m, 3.2f + gap * i + walk, G + 0.7f, 0, 2.0f, 0.9f, 0.3f, (t - dur + 5 * k) / (5 * k), 7, i * 11, G);
        }
        m.wave(1.2f, G + 0.1f, 0, 0, 1, 0, 2.6f, clamp(T / 6), PALE);
    }

    // ------------------------------------------------------------------ zones
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        FlowSoft.floor = G = 0; across = spell == WALL || spell == CLIFF;
        switch (spell) {
            case SPIKES -> spikes(m, t, dur, r);
            case WALL -> mudScreen(m, t, dur, 4);
            case SPLIT -> split(m, t, dur, r);
            case RAMPAGE -> rampage(m, t, dur, 18);       // the game caps a zone at 14: the lane is 18
            case CLIFF -> cliff(m, t, dur, 4);
            case FOOLS -> march(m, t, dur, 18);
            case CLAWS -> claws(m, t, dur, r);
            case GOLEM -> forming(m, t, dur, r);
            case SINK -> sinkhole(m, t, dur, r);
            case RISING -> rising(m, t, dur, r);
            case GUARD -> ramparts(m, t, dur, r);
            case SEAL -> seal(m, t, dur, r);
            case KING -> king(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    /** Witch Hunter Claws: five hooked claws of grey rock burst up round the foe, rear back, and snap shut over its head on the ninth tick. */
    private void claws(MagicMesh m, float t, float dur, float r) {
        float up = over(t / 5), bite = clamp((t - 6.5f) / 2.5f), snap = bite * bite, left = out(t, dur, 8), size = 0.128f * r / 2.2f, q = r * 1.35f;
        crack(m, 0, 0, 0, r * 1.5f, 0.3f, 1 - left);
        disc(m, 0, 0.015f, 0, r * 0.92f * ease(t / 4) * (1 - left), 0xFF3A2616, 0xFF1E1209);
        for (int i = 0; i < 5; i++) {
            float a = i * TAU / 5 + PI / 5, x = cos(a) * q, z = sin(a) * q, rear = (1 - snap) * smooth(t / 6);
            float shake = t > 9 && t < 20 ? 0.035f * sin(t * 2.6f + i) : 0;
            PaintFigure.rest();
            PaintFigure.bend(0, -0.34f * rear + 0.12f * snap + shake, 0, 0);
            PaintFigure.bend(1, -0.04f + 0.24f * snap + 0.55f * left, 0, 0);
            PaintFigure.bend(2, 0.36f + 0.50f * snap + 0.4f * left, 0, 0);
            float y = -5f * (1 - up) - 4.5f * left;
            CLAW.draw(m, x, y, z, size * (i % 2 == 0 ? 1 : 0.9f), (float) Math.atan2(-cos(a), -sin(a)), 0, -y - 0.1f, 99, 0.12f, 0xFFFFFFFF);
            block(m, GRASS, cos(a) * q * 1.22f, 0.12f * up * (1 - left), sin(a) * q * 1.22f, 0.9f * (1 - left), 0.45f * (1 - left), 0.75f * (1 - left), -a, 0, 0.5f, 1, i);
        }
        chips(m, 0, 0, 0, r * 1.6f, 2.0f, 0.24f, (t + 1) / 14, 16, 2, 0);
        if (t >= 8.5f) {
            float e = (t - 8.5f) / 10;
            ripple(m, 0, 0.1f, 0, 0, 1, 0, r * 1.7f, e, DUST1);
            m.wave(0, 4.0f, 0, 0, 1, 0, r * 1.4f, clamp((t - 8.5f) / 5), PALE);
            sparks(m, 0, 4.1f, 0, r * 1.6f, e, 18, 3, PALE, AMBER);
            chips(m, 0, 3.6f, 0, r * 1.7f, 1.8f, 0.36f, e, 14, 8, 0);
            dust(m, 0, 0, 0, r * 1.3f, 0.8f, (t - 8.5f) / 16, 9, 7);
            for (int i = 0, n = m.some(5, 4); i < n && e < 0.8f; i++) puff(m, 0.3f * sin(i * 3), 3.4f + i * 0.6f * ease(e * 2), 0.3f * cos(i * 3), 0.7f + 0.12f * i, DUST0, DUST1, 0.7f * (1 - e / 0.8f), i, t);
            if (t < 13) m.light(0, 4.0f, 0, 2.4f, AMBER, 1 - (t - 8.5f) / 4.5f);
        }
        chips(m, 0, 2.2f, 0, r * 1.2f, 0.8f, 0.34f, (t - dur + 9) / 9, 14, 12, 0);
    }

    /** Clay Guardian, its birth: a churning pool of mud, clods spiral up out of it and pile into a tall heap that bursts as the guardian stands up. */
    private void forming(MagicMesh m, float t, float dur, float r) {
        float s = r / 1.4f * 1.3f, left = out(t, dur, 6), heave = ease(t / (dur * 0.55f)), burst = clamp((t - dur * 0.55f) / (dur * 0.45f));
        disc(m, 0, 0.02f, 0, 1.7f * s * ease(t / 3) * (1 - left), 0xFF2A180C, 0xFF5A3C22);
        disc(m, 0, 0.035f, 0, 0.9f * s * ease(t / 4) * (1 - left), 0xFF140B05, 0xFF3A2414);
        for (int i = 0, n = m.some(34, 18); i < n; i++) {
            float f = (i + 0.5f) / n, up = clamp((t - f * dur * 0.35f) / (dur * 0.25f));
            if (up <= 0) continue;
            float a = i * 2.4f + (1 - up) * 3 + t * 0.06f, q = s * mix(1.9f, 0.62f - 0.25f * f, ease(up)), h = f * 3.6f * s * ease(up);
            float fly = ease(burst), qq = q + fly * (1.3f + 1.2f * rnd(i, 2)) * s, hh = Math.max(0.12f, h + fly * 1.2f * rnd(i, 3) - burst * burst * 3.4f), b = (0.46f + 0.24f * rnd(i, 4)) * s * (1 - left);
            block(m, i % 6 == 0 ? GRASS : i % 6 == 1 ? STONE : i % 2 == 0 ? CLAY : DIRT, cos(a) * qq, hh, sin(a) * qq, b, b, b, a, (1 - up) * 3 + burst * 5, (1 - up) * 2, 1, i);
        }
        for (int i = 0; i < 3; i++) { float a = i * TAU / 3 + t * 0.35f; for (int j = 0; j < 9; j++) { float f = j / 8f; m.point(cos(a + f * 3) * (1.25f - 0.6f * f) * s, f * 2.9f * s * heave, sin(a + f * 3) * (1.25f - 0.6f * f) * s, 0.055f * s * sin(PI * clamp(f * 0.9f + 0.05f)), alpha(0xFFD89020, 0.8f * (1 - burst))); } m.ribbon(RIBBON, true, 1, t * 0.08f); }
        ripple(m, 0, 0.08f, 0, 0, 1, 0, 2.6f * s, burst, DUST1);
        m.wave(0, 0.12f, 0, 0, 1, 0, 2.6f * s, clamp(t / 7), PALE);
        chips(m, 0, 0, 0, 2.6f * s, 3.4f, 0.4f * s, (t + 1) / (dur * 0.6f), 14, 8, 0);
        dust(m, 0, 0, 0, 1.9f * s, 0.7f * s, t / dur, 9, 3);
    }

    /** Swallowing Ground: the earth caves into a black funnel, slabs of turf tip down into it and soil spirals in; at the end of a second the mouth claps shut. */
    private void sinkhole(MagicMesh m, float t, float dur, float r) {
        float open = ease(t / 6) * (1 - smooth((t - 22) / 3)), left = out(t, dur, 8), shut = clamp((t - 24) / 3);
        crack(m, 0, 0, 0, r * 1.45f * ease(t / 5), 1.1f, 1 - left);
        disc(m, 0, 0.02f, 0, r * 0.95f * ease(t / 4) * (1 - 0.9f * smooth((t - 25) / 5)), 0xFF2A190C, 0xFF6A4A2A);
        disc(m, 0, 0.035f, 0, r * 0.66f * open, 0xFF150C06, 0xFF2C1B0D);
        disc(m, 0, 0.05f, 0, r * 0.38f * open, 0xFF000000, 0xFF0C0603);
        for (int i = 0; i < 4; i++) {                                             // streams of soil that pour round and down
            for (int j = 0; j <= 12; j++) { float f = j / 12f, a = i * TAU / 4 + f * 3.4f + t * 0.33f, q = r * (1.0f - 0.82f * f); m.point(cos(a) * q, 0.14f, sin(a) * q, 0.24f * sin(PI * clamp(f * 0.92f + 0.04f)), alpha(i % 2 == 0 ? 0xFFC8A070 : 0xFF8E6A44, open)); }
            m.blade(SOFT, false, 0, 0.5f, 1, 0, 0);
        }
        for (int i = 0, n = m.some(10, 7); i < n; i++) {
            float a = i * TAU / n + 0.2f, c = cos(a), s = sin(a), dip = 0.55f * smooth(t / 8) * (1 - shut), snap = sin(PI * clamp((t - 19) / 8)) * 0.8f, tilt = dip - snap;
            float w = r * 0.56f, q = r * (0.97f - 0.12f * smooth((t - 4) / 16) + 0.02f * sin(t + i)), y = 0.28f + w * 0.28f * Math.abs(sin(tilt)) - 0.2f * left - 0.4f * (1 - ease(t / 4));
            block(m, GRASS, c * q, y, s * q, w * (1 - left), 0.44f * (1 - left), r * 0.52f * (1 - left), (float) Math.atan2(c, s), tilt, 0, 1, i);       // the rim: its inner edge hangs into the hole
        }
        for (int i = 0, n = m.some(18, 9); i < n; i++) {
            float f = frac(t * 0.045f + rnd(i, 1)), a = i * 2.4f + f * 2.6f, q = r * (1.05f - f * 0.9f), b = 0.26f * (1 - f * f) * open;
            block(m, i % 3 == 0 ? STONE : DIRT, cos(a) * q, 0.3f * (1 - f) + b / 3, sin(a) * q, b, b, b, a * 2, t * 0.3f + i, 0, 1, i);
        }
        float pour = open * (1 - left);
        for (int i = 0; i < 3 && pour > 0.05f; i++) {                                 // the whirl: everything over the mouth is dragged down
            for (int j = 0; j <= 14; j++) { float f = j / 14f, a = i * TAU / 3 + f * 4.6f + t * 0.45f, q = r * (1.15f - 0.95f * f); m.point(cos(a) * q, 4.2f * (1 - f) * (1 - f) + 0.15f, sin(a) * q, 0.34f * sin(PI * clamp(f * 0.9f + 0.05f)), alpha(i == 0 ? 0xFFD2B080 : 0xFF86603C, 0.9f * pour)); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        for (int i = 0, n = m.some(16, 8); i < n; i++) {
            float f = frac(t * 0.06f + i / (float) n), a = i * 2.4f + f * 5 + t * 0.2f, q = r * (1.2f - f), b = 0.55f * pour * (1 - f * 0.6f);
            block(m, i % 3 == 0 ? GRASS : i % 3 == 1 ? STONE : DIRT, cos(a) * q, 3.8f * (1 - f * f) + 0.2f, sin(a) * q, b, b, b, a * 2, t * 0.3f + i, i, 1, i);
        }
        dust(m, 0, 0, 0, r * 1.25f, 0.55f, t / 24, 10, 5);
        dust(m, 0, 0, 0, r * 0.9f, 0.9f, (t - 24) / 16, 8, 11);
    }

    /** Rising Ground: the whole floor under the foe bulges up as a great mound of square pillars, turf on top, rock at the root, and throws it into the air. */
    private void rising(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 9), cell = r / 3.2f;
        int k = 3;
        for (int i = -k; i <= k; i++) for (int j = -k; j <= k; j++) {
            float d = (float) Math.sqrt(i * i + j * j) / 3.3f;
            if (d > 1) continue;
            int seed = (i + 4) * 9 + j + 4;
            float up = over((t - d * 3.5f) / 4.5f) * (1 - left), h = (2.5f * (1 - d * d) + 0.45f + 0.35f * rnd(seed, 1)) * up;
            if (h < 0.08f) continue;
            float x = i * cell, z = j * cell, tip = d * d * 0.35f, pitch = j / 3.3f * tip, roll = -i / 3.3f * tip, cap = Math.min(h, cell * 0.55f);
            block(m, GRASS, x, h - cap / 2, z, cell * 0.98f, cap, cell * 0.98f, 0, pitch, roll, 1, seed);
            if (h > cap) block(m, d < 0.55f ? STONE : DIRT, x, (h - cap) / 2, z, cell * 0.94f, h - cap, cell * 0.94f, 0, pitch * 0.6f, roll * 0.6f, 0.94f, seed + 100);
        }
        ripple(m, 0, 0.12f, 0, 0, 1, 0, r * 1.5f, t / 11, DUST1);
        m.wave(0, 0.2f, 0, 0, 1, 0, r * 1.25f, clamp(t / 7), PALE);
        chips(m, 0, 2.2f, 0, r * 1.2f, 4.2f, 0.62f, (t - 1) / (dur - 1), 24, 4, 0);
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float a = i * TAU / n + 0.3f, q = r * (i == 0 ? 0 : 0.85f), e = clamp((t - 2) / (dur - 2)); if (e > 0 && e < 1) puff(m, cos(a) * q, 1.5f + 3.2f * ease(e) * (0.6f + 0.4f * rnd(i, 3)), sin(a) * q, 0.8f + 0.7f * e, DUST0, DUST1, 0.7f * (1 - smooth((e - 0.4f) / 0.6f)), i, t); }
        dust(m, 0, 0, 0, r * 1.15f, 0.8f, t / dur, 12, 6);
        for (int i = 0, n = m.some(8, 4); i < n; i++) { float a = i * TAU / n; if (t < 9) m.streak(STREAK, true, cos(a) * r * 0.75f, 0.2f, sin(a) * r * 0.75f, 0, 3.6f * ease(t / 6), 0, 0.14f, alpha(PALE, 0), alpha(PALE, 1 - t / 9)); }
    }

    /** Ground Wall: three thick ramparts of fitted stone with an amber ward in each stand up round you and wheel slowly, turf along their tops. */
    private void ramparts(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 8), R = 2.15f;
        crack(m, 0, 0, 0, 2.8f * ease(t / 5), 0.8f, 1 - left);
        ripple(m, 0, 0.1f, 0, 0, 1, 0, 3.2f, t / 9, DUST1);
        for (int i = 0; i < 3; i++) {
            float a = i * TAU / 3 + t * 0.075f, up = over((t - i) / 6) * (1 - left), drop = 2.2f * (1 - up);
            if (up < 0.03f) continue;
            for (int c = -1; c <= 1; c++) {                                        // three upright stones side by side, the middle one tallest
                float b = a + c * 0.34f, x = cos(b) * R, z = sin(b) * R, h = c == 0 ? 1.2f : 0.95f, yaw = (float) Math.atan2(cos(b), sin(b));
                block(m, c == 0 ? STONE : DEEP, x, h / 2 - drop, z, 0.68f, h, 0.38f, yaw, 0, 0, 1, i * 3 + c + 1);
                block(m, GRASS, x, h + 0.09f - drop, z, 0.72f, 0.24f, 0.46f, yaw, 0, 0, 1, i * 3 + c + 20);
                block(m, DIRT, cos(b) * R * 1.1f, 0.14f * up, sin(b) * R * 1.1f, 0.62f, 0.34f, 0.34f, yaw, 0.35f, 0, 1, i * 3 + c + 40);
            }
            float x = cos(a) * (R + 0.21f), z = sin(a) * (R + 0.21f), yaw = (float) Math.atan2(cos(a), sin(a));
            block(m, VEIN, x, 0.66f - drop, z, 0.5f, 0.5f, 0.12f, yaw, 0, PI / 4, 1.2f, i);
            m.light(cos(a) * (R + 0.35f), 0.66f - drop, sin(a) * (R + 0.35f), 0.55f, AMBER, 0.45f * up * (0.7f + 0.3f * sin(t * 0.4f + i)));
        }
        chips(m, 0, 0, 0, 2.6f, 1.4f, 0.18f, (t + 1) / 15, 14, 6, 0);
        dust(m, 0, 0, 0, 2.4f, 0.45f, t / 18, 9, 8);
    }

    /** Dirt Clod Seal: clods hurl in from every side and slap onto the foe, pack up to its chest, and set hard under two clay bands with a sealing stone. */
    private void seal(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 8), set = smooth((t - 13) / 4), q = Math.max(0.62f, Math.min(0.9f, r * 0.46f));
        crack(m, 0, 0, 0, r * 1.2f * ease(t / 6), 0.5f, 1 - left);
        disc(m, 0, 0.02f, 0, r * 0.85f * ease(t / 10) * (1 - left), 0xFF4A3018, 0xFF2A190C);
        for (int i = 0, n = m.some(34, 22); i < n; i++) {
            float f = (i + 0.5f) / n, at = f * 9, go = clamp((t - at) / 4);
            if (go <= 0) continue;
            float a = i * 2.4f, h = 0.18f + 1.45f * f, rad = q * (1.08f - 0.3f * f), e = ease(go), rr = mix(rad + 2.8f, rad, e) + left * 1.3f * rnd(i, 3);
            float y = mix(h * 0.3f, h, e) + 1.1f * sin(PI * go) * (go < 1 ? 1 : 0) - left * left * h * 1.2f, b = (0.52f + 0.18f * rnd(i, 2)) * (1 - left);
            block(m, i % 7 == 0 ? STONE : i % 5 == 0 ? GRASS : set > 0.5f && i % 2 == 0 ? CLAY : DIRT, cos(a) * rr, Math.max(b / 2, y), sin(a) * rr, b, b * (go < 1 ? 1 : 0.85f), b * 0.82f, -a + (1 - e) * 3, (1 - e) * 4, (rnd(i, 5) - 0.5f) * 0.5f, 1, i);
        }
        if (set > 0.02f && left < 0.9f) {
            float squeeze = 1 + 0.45f * (1 - set) + left;
            for (int band = 0; band < 2; band++) {
                float y = band == 0 ? 0.55f : 1.35f, w = (q * (band == 0 ? 2.35f : 2.0f) + 0.24f) * squeeze, turn = band * PI / 4 + 0.2f;
                for (int side = 0; side < 4; side++) {
                    float a = turn + side * PI / 2;
                    block(m, CLAY, cos(a) * w / 2, y - left * y, sin(a) * w / 2, 0.18f, 0.28f, w + 0.18f, -a, 0, 0, 1.25f * set, side + band * 4);
                    if (side % 2 == 0) block(m, VEIN, cos(a) * (w / 2 + 0.09f), y - left * y, sin(a) * (w / 2 + 0.09f), 0.08f, 0.38f, 0.38f, -a, PI / 4, 0, 1.2f, side + band);
                }
            }
            ripple(m, 0, 0.9f, 0, 0, 1, 0, 2.2f, (t - 14) / 8, PALE);
            m.light(0, 0.9f, 0, 1.6f, AMBER, 0.5f * (1 - clamp((t - 14) / 10)) * set);
        }
        chips(m, 0, 0.6f, 0, 2.2f, 1.8f, 0.24f, (t - 3) / 14, 14, 3, 0);
        for (int i = 0, n = m.some(5, 5); i < n; i++) {                            // five crooked roots of clay claw up the shell and hold it
            float a = i * TAU / n + 0.3f, h = (2.5f + 0.6f * rnd(i, 7)) * over((t - 6 - i) / 6) * (1 - left);
            spike(m, cos(a) * (q + 1.25f), -0.1f, sin(a) * (q + 1.25f), h, 0.55f, -a - PI / 2, 0.42f, 0, DEEP, CLAY, i + 30);
        }
        float fall = clamp((t - 5) / 8), ty = mix(6.0f, 3.0f, fall * fall), tb = (1 - left) * ease((t - 4) / 3), turn = 0.2f + (1 - fall) * 2;
        if (t > 4 && left < 0.98f) {                                              // the seal: it falls and stops just over the head
            block(m, CLAY, 0, ty, 0, 1.9f * tb, 0.42f * tb, 1.9f * tb, turn, 0, 0, 1.1f, 7);
            block(m, DEEP, 0, ty + 0.3f * tb, 0, 1.4f * tb, 0.22f * tb, 1.4f * tb, turn, 0, 0, 1, 8);
            block(m, VEIN, 0, ty, 0, 1.2f * tb, 0.3f * tb, 1.2f * tb, turn + PI / 4, 0, 0, 1.25f, 9);
            for (int i = 0; i < 4; i++) { float a = turn + i * PI / 2 + PI / 4; block(m, STONE, cos(a) * 1.3f * tb, ty, sin(a) * 1.3f * tb, 0.4f * tb, 0.7f * tb, 0.4f * tb, -a, 0, 0, 1, i + 50); }
            m.light(0, ty, 0, 1.5f, AMBER, 0.6f * set * (1 - left));
            if (fall >= 1) ripple(m, 0, 2.9f, 0, 0, 1, 0, 2.8f, (t - 13) / 9, PALE);
        }
        dust(m, 0, 0, 0, 1.6f, 0.5f, (t - 9) / 14, 8, 2);
        chips(m, 0, 0.9f, 0, 2.0f, 1.0f, 0.26f, (t - dur + 9) / 9, 16, 15, 0);
    }

    /** Giant King of Wisdom: a wisdom king of packed earth, wrathful face, flames of rock at his back and a sword of stone, heaves up with you between his feet and stamps. */
    private void king(MagicMesh m, float t, float dur, float r) {
        float size = 0.108f * r / 6, rise = over(t / 9), sink = out(t, dur, 11), y = -9.8f * (1 - rise) - 10.5f * sink;
        int beat = (int) (t / 10);
        float f = frac(t / 10f), lift = t < 8 || sink > 0.05f ? 0 : sin(PI * clamp((f - 0.2f) / 0.75f));     // a foot comes down on every tenth tick
        lift = lift * lift;
        float right = beat % 2 == 0 ? lift : 0, leftLeg = beat % 2 == 0 ? 0 : lift, jolt = t > 9 && f < 0.3f ? (1 - f / 0.3f) * 0.22f : 0;
        PaintFigure.rest();
        PaintFigure.bend(1, -0.55f * right, 0, 0.56f + 0.16f * right);
        PaintFigure.bend(2, -0.55f * leftLeg, 0, -0.56f - 0.16f * leftLeg);
        PaintFigure.bend(3, 0.04f * sin(t * 0.3f) + 0.14f * jolt, 0, 0.10f * (leftLeg - right));
        PaintFigure.bend(4, 0.16f, 0.14f * sin(t * 0.12f), 0);
        PaintFigure.bend(5, -0.35f * lift, 0, 0.22f); PaintFigure.bend(6, -0.45f - 0.25f * lift, 0.18f, 0);
        PaintFigure.bend(7, -0.1f, 0, -0.30f - 0.2f * lift); PaintFigure.bend(8, -0.55f, -0.2f, 0);
        PaintFigure.bend(9, 0, 0, 0.03f * sin(t * 0.2f));
        // he faces the way the caster does (+x)
        MYOO.draw(m, 0.7f, y - jolt - 0.25f, 0, size, PI / 2, 0, -y - 0.1f, 99, 0.3f, 0xFFFFFFFF);
        if (rise > 0.8f && sink < 0.3f) { float ey = y - jolt - 0.25f + 70 * size; m.light(0.7f + 11 * size, ey, 0, 1.3f, 0xFFFFD040, 0.55f * (1 - sink)); }
        crack(m, 0, 0, 0, r * 1.1f * ease(t / 8), 0.6f, 0.8f * (1 - sink));
        for (int i = 0, n = m.some(14, 9); i < n; i++) {                           // the ground he broke out of
            float a = i * TAU / n + 0.15f, q = 3.4f + 0.7f * rnd(i, 1), s = (0.65f + 0.5f * rnd(i, 2)) * ease(t / 6) * (1 - sink);
            block(m, i % 3 == 0 ? STONE : GRASS, cos(a) * q * r / 6, s * 0.2f + jolt * rnd(i, 3), sin(a) * q * r / 6, s, s * 0.7f, s * 1.1f, -a, 0, 0.55f, 1, i);
        }
        for (int k = 1; k * 10 <= dur - 8; k++) {
            float e = (t - k * 10) / 9;
            if (e <= 0 || e >= 1) continue;
            float z = k % 2 == 1 ? -2.3f : 2.3f;
            ripple(m, 0, 0.18f, 0, 0, 1, 0, r * 1.08f, e, DUST1);
            m.wave(0, 0.1f, 0, 0, 1, 0, r, clamp(e * 1.3f), PALE);
            dust(m, 0, 0, 0, r * 0.95f, 0.75f, e, 12, k);
            chips(m, 0, 0.1f, z * r / 6, 3.2f, 2.4f, 0.34f, e, 12, k * 7, 0);
            for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n + k, q = r * (0.35f + 0.65f * ease(e)), h = 0.9f * sin(PI * e); block(m, i % 2 == 0 ? DIRT : STONE, cos(a) * q, h * 0.4f, sin(a) * q, 0.55f, h, 0.55f, -a, 0, -0.35f, 1, i + k * 20); }
        }
        chips(m, 0, 4, 0, r * 0.8f, 2.0f, 0.7f, (t - dur + 11) / 11, 30, 21, 0);
        dust(m, 0, 0, 0, r * 0.75f, 1.2f, (t - dur + 11) / 11, 10, 17);
        dust(m, 0, 0, 0, r * 0.75f, 1.2f, t / 14, 10, 19);
    }

    // ------------------------------------------------------------------ bursts
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        FlowSoft.floor = -1; across = false;
        switch (spell) {
            case BOULDER -> shatter(m, t, dur, p);
            case GOLEM -> fists(m, t, dur, p);
            case ARMOR -> plate(m, t, dur, p);
            case SINK -> jaws(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    /** Where the boulder lands it breaks into great pieces that fly and roll, over a split floor. */
    private void shatter(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, left = out(t, dur, 6);
        crack(m, 0, -1, 0, 2.6f * p * ease(t / 3), 0.9f, 1 - left);
        m.wave(0, -0.85f, 0, 0, 1, 0, 3.0f * p, clamp(t / 8), PALE);
        m.wave(0, 0.2f, 0, 1, 0, 0, 2.0f * p, clamp(t / 6), PALE);
        for (int i = 0, n = m.some(9, 6); i < n; i++) {
            float a = i * TAU / n + 0.4f * rnd(i, 1), q = p * (0.5f + 2.0f * ease(e * 1.5f) * (0.6f + 0.5f * rnd(i, 2))), s = p * (0.55f + 0.35f * rnd(i, 3)) * (1 - left);
            float y = Math.max(-1 + s / 2, p * (0.3f + 1.5f * rnd(i, 4)) * (4 * e - 4.6f * e * e));
            block(m, i % 3 == 0 ? DEEP : i % 3 == 1 ? STONE : DIRT, cos(a) * q, y, sin(a) * q, s, s * 0.85f, s, a, e * 5 + i, e * 3, 1, i);
        }
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float a = i * TAU / n; spike(m, cos(a) * 0.9f * p, -1.1f, sin(a) * 0.9f * p, 1.5f * p * over(t / 3) * (1 - left), 0.45f * p, -a + PI / 2, 0.6f, 0, STONE, STONE, i); }
        chips(m, 0, 0, 0, 3.2f * p, 1.8f * p, 0.26f * p, e, 22, 7, -1);
        dust(m, 0, -1, 0, 2.2f * p, 0.8f * p, e, 10, 4);
    }

    /** The guardian's blow: two great fists of clay drive down side by side and the ground jumps round them. */
    private void fists(MagicMesh m, float t, float dur, float p) {
        float down = clamp(t / 2.5f), left = out(t, dur, 9), y = -0.8f + 3.2f * (1 - down * down) + 2.6f * left * left, size = 0.07f * p;
        for (int s = -1; s <= 1; s += 2) {
            PaintFigure.rest(); PaintFigure.bend(0, -0.62f, s * 0.20f, s * 0.08f);
            FIST.draw(m, s * 0.45f * p, y, s * 1.05f * p, size * (1 - left), PI / 2, 0, -99, 99, 0.1f, 0xFFFFFFFF);
            if (t < 4) m.streak(STREAK, false, s * 0.45f * p, y + 3.6f * p, s * 1.6f * p, 0, -2.2f * p, -s * 0.3f, 0.3f * p, alpha(0xFF6E5030, 0), alpha(0xFF6E5030, 0.7f * (1 - t / 4)));
        }
        if (t < 2.5f) return;
        float e = (t - 2.5f) / (dur - 2.5f);
        crack(m, 0, -1, 0, 3.0f * p * ease(e * 5), 0.2f, 1 - left);
        ripple(m, 0, -0.85f, 0, 0, 1, 0, 3.0f * p, e * 2, DUST1);
        m.wave(0, -0.8f, 0, 0, 1, 0, 2.6f * p, clamp(e * 3), PALE);
        for (int i = 0, n = m.some(11, 7); i < n; i++) {
            float a = i * TAU / n + 0.2f, q = p * (1.5f + 0.9f * ease(e * 2)), h = p * (0.4f + 0.4f * rnd(i, 1)) * over(e * 5) * (1 - smooth((e - 0.4f) / 0.5f));
            block(m, i % 3 == 0 ? STONE : GRASS, cos(a) * q, -1 + h * 0.4f, sin(a) * q, 0.62f * p, h, 0.55f * p, -a, 0, -0.45f, 1, i);
        }
        chips(m, 0, -0.8f, 0, 2.8f * p, 2.0f * p, 0.22f * p, e, 18, 5, -1);
        dust(m, 0, -1, 0, 2.6f * p, 0.65f * p, e, 10, 9);
    }

    /** Gnome Plate: eight great plates of soil with amber seams stand up in a wide ring, wheel in and lock on to you; broad turfed shoulders with stone horns are left standing out to both sides. */
    private void plate(MagicMesh m, float t, float dur, float p) {
        float left = out(t, dur, 6), k = dur / 26f, in = smooth((t - 9 * k) / (8 * k));
        disc(m, 0, -0.98f, 0, 1.7f * ease(t / 4) * (1 - left), 0xFF2E1C0E, 0xFF6A4828);
        crack(m, 0, -0.99f, 0, 3.4f * ease(t / 6), 0.3f, 1 - left);
        ripple(m, 0, -0.9f, 0, 0, 1, 0, 3.6f, t / 9, DUST1);
        for (int i = 0; i < 8 && in < 1; i++) {                                    // the ring of plates, as tall as you
            float a = i * TAU / 8 + PI / 8 + t * 0.09f, q = 2.7f - 2.15f * in * in, up = over((t - (i % 4) * 0.8f * k) / (5 * k)), g = 1 - 0.6f * in;
            float h = 1.4f * up * g, x = cos(a) * q, z = sin(a) * q, y = -1 + h / 2 + 0.5f * sin(PI * in), yaw = (float) Math.atan2(cos(a), sin(a));
            block(m, i % 2 == 0 ? DIRT : STONE, x, y, z, 0.95f * g, h, 0.3f, yaw, 0, 0, 1, i + 70);
            block(m, i % 2 == 0 ? STONE : DEEP, x, y + h * 0.56f, z, 0.62f * g, h * 0.18f, 0.34f, yaw, 0, 0, 1.05f, i + 80);
            block(m, GRASS, x, y + h * 0.69f, z, 0.68f * g, 0.18f * up, 0.4f, yaw, 0, 0, 1, i + 90);
            block(m, VEIN, cos(a) * (q + 0.17f), y, sin(a) * (q + 0.17f), 0.16f * g, h * 0.72f, 0.08f, yaw, 0, 0, 1.25f, i + 60);
        }
        for (int i = 0; i < 9; i++) {                                              // boots, knees, belt, chest, back, shoulders; he faces +x
            float side = i < 4 ? (i % 2 == 0 ? 1 : -1) : i == 7 ? 1 : i == 8 ? -1 : 0;
            float px = i == 5 ? 0.3f : i == 6 ? -0.3f : 0, pz = i < 4 ? side * 0.24f : side * 0.72f;
            float py = i < 2 ? -0.82f : i < 4 ? -0.42f : i == 4 ? -0.12f : i < 7 ? 0.2f : 0.5f;
            float w = i < 2 ? 0.6f : i < 4 ? 0.48f : i == 4 ? 0.62f : i < 7 ? 0.22f : 0.72f;
            float h = i < 2 ? 0.38f : i < 4 ? 0.3f : i == 4 ? 0.2f : i < 7 ? 0.62f : 0.38f;
            float d = i < 4 ? 0.44f : i == 4 ? 0.98f : i < 7 ? 0.92f : 0.66f;
            float at = (3 + i * 0.95f) * k, go = clamp((t - at) / (6 * k));
            if (go <= 0) continue;
            float e = ease(go), from = i == 5 ? 0 : i == 6 ? PI : side == 0 ? PI / 4 : side * PI / 2, far = (1 - e) * 3.4f + 1.6f * left, b = from + (1 - e) * 2.6f;
            float x = px + cos(b) * far, z = pz + sin(b) * far, y = mix(-0.9f, py, e) + 0.6f * sin(PI * go) - 0.3f * left, grow = (1 - left) * (1 + 0.5f * (1 - e * e)), spin = (1 - e) * 3;
            block(m, i == 4 ? CLAY : i > 6 ? STONE : MUD, x, y, z, w * grow, h * grow, d * grow, spin, spin, 0, 1.1f, i);
            if (i < 2 || i > 6) block(m, GRASS, x, y + h / 2 * grow, z, (w + 0.06f) * grow, 0.14f * grow, (d + 0.06f) * grow, spin, spin, 0, 1.1f, i + 20);
            if (i == 5 || i == 6) block(m, VEIN, x + Math.signum(px) * 0.13f * grow, y + 0.03f, z, 0.04f * grow, 0.3f * grow, 0.3f * grow, spin, spin + PI / 4, 0, 1.25f, i + 40);
            if (i > 6 && go >= 1) {                                                // horns of stone on each shoulder, leaning out: they stay clear of the eyes
                float up = over((t - at - 6 * k) / (4 * k)) * (1 - left);
                spike(m, x, y + 0.15f, z + side * 0.12f, 1.25f * up, 0.34f, 0, side * 0.75f, 0, STONE, CLAY, i + 100);
                spike(m, x - 0.28f, y + 0.1f, z, 0.85f * up, 0.26f, 0, side * 0.45f, 0.35f, DEEP, STONE, i + 110);
            }
            if (go < 1) m.streak(STREAK, false, x, y, z, cos(b + 0.9f) * 1.2f, -0.2f, sin(b + 0.9f) * 1.2f, 0.16f, alpha(0xFF6E5030, 0.85f), alpha(0xFF6E5030, 0));
            else if (t - at < 9 * k) m.light(x + px, y, z * 1.2f, 0.45f, AMBER, 0.6f * (1 - (t - at - 6 * k) / (3 * k)));
        }
        float lock = (t - 17 * k) / (8 * k);
        ripple(m, 0, -0.1f, 0, 0, 1, 0, 3.4f, lock, PALE);
        if (lock > 0 && lock < 1) sparks(m, 0, 0.2f, 0, 2.8f, lock, 16, 4, PALE, AMBER);
        dust(m, 0, -1, 0, 2.6f, 0.55f, t / (dur * 0.7f), 9, 3);
        chips(m, 0, -0.6f, 0, 3.0f, 1.6f, 0.26f, (t - dur + 9) / 9, 16, 9, -1);
    }

    /** Swallowing Ground's second blow: eight wedges of the floor rear up like jaws and clap together over the foe, and a column of soil shoots out between them. */
    private void jaws(MagicMesh m, float t, float dur, float p) {
        float bite = clamp(t / 4), left = out(t, dur, 10), a0 = bite * bite * 1.25f * (1 - left);
        float R = 2.3f * p;
        disc(m, 0, -0.97f, 0, R * (1 - left), 0xFF100904, 0xFF3A2414);
        for (int i = 0, n = 8; i < n; i++) {
            float a = i * TAU / n + 0.2f, c = cos(a), s = sin(a), l = (1.7f + 0.45f * (i % 2)) * p, ang = a0 * (0.9f + 0.2f * (i % 2));
            float mid = R - cos(ang) * l / 2, y = -1 + sin(ang) * l / 2 - 0.6f * left, yaw = (float) Math.atan2(c, s);
            block(m, GRASS, c * mid, y, s * mid, 1.05f * p * (1 - left), 0.4f * p * (1 - left), l * (1 - left), yaw, ang, 0, 1, i);            // hinged at the rim
            float tx = c * (R - cos(ang) * l), tz = s * (R - cos(ang) * l);
            spike(m, tx, -1 + sin(ang) * l, tz, 0.7f * p * (1 - left), 0.34f * p, yaw, ang - PI, 0, STONE, CLAY, i + 30);
        }
        if (t >= 3.5f) {
            float e = (t - 3.5f) / (dur - 3.5f);
            m.wave(0, 0.3f, 0, 0, 1, 0, 2.8f * p, clamp(e * 2.5f), PALE);
            sparks(m, 0, 0.8f, 0, 2.6f * p, e * 1.6f, 14, 2, PALE, AMBER);
            chips(m, 0, 0.6f, 0, 2.2f * p, 3.4f * p, 0.28f * p, e, 20, 6, -1);
            for (int i = 0, n = m.some(6, 4); i < n; i++) puff(m, 0.25f * sin(i * 3), -0.2f + i * 0.55f * p * ease(e * 2), 0.25f * cos(i * 3), (0.5f + 0.1f * i) * p, DUST0, DUST1, 0.6f * (1 - smooth((e - 0.3f) / 0.6f)), i, t);
        }
        dust(m, 0, -1, 0, 2.6f * p, 0.7f * p, t / dur, 10, 13);
    }
}
