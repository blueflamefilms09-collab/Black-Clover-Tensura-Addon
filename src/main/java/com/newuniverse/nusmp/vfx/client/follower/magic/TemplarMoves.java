package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The ten attacks of the Dragonbane Templar (docs/owner/art/follower_rework/kits_ur6.md): the last dragon and the hunters' tools, modelled in Blender ({@link TemplarModels}), and dragonfire: heavy emerald tongues with a pale heart and a black-green edge
 * that lick forward and curl under. Only Last Dragon's Fall opens with a sigil. The poses are in docs/owner/art/follower_rework/dragonbane_templar/effects; the moments here follow them. Nothing is allocated while drawing. Render thread only.
 */
final class TemplarMoves {
    private TemplarMoves() {}
    static final java.util.Set<String> MOVES = java.util.Set.of("templar_last_dragons_fall", "templar_bolt_for_a_dragon", "templar_every_scale_they_ever_took", "templar_the_shoulder_bites_first", "templar_the_breath_in_the_box",
            "templar_trap_for_something_bigger", "templar_roll_call_of_the_order", "templar_along_the_backbone", "templar_one_barrel_of_dragon_oil", "templar_the_string_breaks");
    static boolean draw(String move, MagicMesh m, float t) {
        switch (move) {
            case "templar_last_dragons_fall" -> { fall(m, t); m.hold(-1); }
            case "templar_bolt_for_a_dragon" -> bolt(m, t);
            case "templar_every_scale_they_ever_took" -> scales(m, t);
            case "templar_the_shoulder_bites_first" -> bite(m, t);
            case "templar_the_breath_in_the_box" -> box(m, t);
            case "templar_trap_for_something_bigger" -> { trap(m, t); m.hold(-1); }
            case "templar_roll_call_of_the_order" -> order(m, t);
            case "templar_along_the_backbone" -> backbone(m, t);
            case "templar_one_barrel_of_dragon_oil" -> barrel(m, t);
            case "templar_the_string_breaks" -> string(m, t);
            default -> { return false; }
        }
        return true;
    }

    private static final int KIT = KIT_TEMPLAR, WHITE = 0xFFFFFFFF, EMERALD = 0xFF1FC878, DEEP = 0xFF0B6A44, GOLD = 0xFFF2C24E, DUST = 0xFFBBA680, SMOG = 0xFF5E8F74, MIST = 0xFFA9DDBE;
    private static final float TAU = 6.2832f, PI = 3.1416f;

    // ------------------------------------------------------------------ frames: twelve numbers each, the side (their left), up and front axis and the place; a small stack of them
    private static final float[] F = new float[12 * 12], w = new float[12], uv = new float[8], see = new float[10], P = new float[3];
    private static int o;
    private static void at(float x, float y, float z) { o = 0; java.util.Arrays.fill(F, 0, 12, 0); F[0] = F[4] = F[8] = 1; F[9] = x; F[10] = y; F[11] = z; gone = 0; bright = 1; burns = true; }
    private static void push() { System.arraycopy(F, o, F, o + 12, 12); o += 12; }
    private static void pop() { o -= 12; }
    private static void shift(float a, float b, float c) { for (int k = 0; k < 3; k++) F[o + 9 + k] += F[o + k] * a + F[o + 3 + k] * b + F[o + 6 + k] * c; }
    private static void size(float a, float b, float c) { for (int k = 0; k < 3; k++) { F[o + k] *= a; F[o + 3 + k] *= b; F[o + 6 + k] *= c; } }
    private static void size(float a) { size(a, a, a); }
    private static void spin(int i, int j, float a) { float c = cos(a), s = sin(a); for (int k = 0; k < 3; k++) { float x = F[o + i + k], y = F[o + j + k]; F[o + i + k] = x * c + y * s; F[o + j + k] = y * c - x * s; } }
    /** The front goes to their left. */
    private static void yaw(float a) { spin(6, 0, a); }
    /** The front goes up. */
    private static void pitch(float a) { spin(6, 3, a); }
    /** Their left side goes up. */
    private static void roll(float a) { spin(0, 3, a); }
    /** A place of the present frame in the world, into {@link #P}. */
    private static void spot(float a, float b, float c) { for (int k = 0; k < 3; k++) P[k] = F[o + 9 + k] + F[o + k] * a + F[o + 3 + k] * b + F[o + 6 + k] * c; }

    /** The present frame goes to x y z and looks along d (one block of the model = {@code stretch} blocks along it), turned by {@code turn} round that way. */
    private static void aim(float x, float y, float z, float dx, float dy, float dz, float turn, float thick, float stretch) {
        float l = Math.max(1e-4f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l; float sx = dz, sz = -dx, q = (float) Math.sqrt(sx * sx + sz * sz); if (q < 1e-3f) { sx = 1; sz = 0; } else { sx /= q; sz /= q; }
        float ux = dy * sz, uy = dz * sx - dx * sz, uz = -dy * sx;
        F[o] = sx; F[o + 1] = 0; F[o + 2] = sz; F[o + 3] = ux; F[o + 4] = uy; F[o + 5] = uz; F[o + 6] = dx; F[o + 7] = dy; F[o + 8] = dz; F[o + 9] = x; F[o + 10] = y; F[o + 11] = z; if (turn != 0) roll(turn); size(thick, thick, stretch);
    }
    /** A part that is one block long (a rope, a string) from one place to another. */
    private static void cord(MagicMesh m, Props.Model d, short[] from, int part, float ax, float ay, float az, float bx, float by, float bz, float thick) { push(); aim(ax, ay, az, bx - ax, by - ay, bz - az, 0, thick, len(bx - ax, by - ay, bz - az)); show(m, d, from, part); pop(); }
    /** A clod of earth or old bone thrown up: {@code q} 0..1 is its flight from x z along c s, {@code far} blocks out and {@code high} blocks up. */
    private static void clod(MagicMesh m, int i, float x, float z, float c, float s, float far, float high, float big, float q) {
        if (q <= 0 || q >= 1) return; float y = 4 * high * q * (1 - q) + 0.1f; push(); at2(x + c * far * q, y, z + s * far * q); gone = 0; bright = 1; yaw(i * 2.1f + q * 4); pitch(i + q * 7 * (i % 2 == 0 ? 1 : -1)); size(big * (1 - 0.5f * q * q)); show(m, TemplarModels.SPINEOLD, TemplarModels.SPINEOLD_AT, 3 + i % 2); pop();
    }
    /** The present frame (not the whole stack) stands straight at a place. */
    private static void at2(float x, float y, float z) { java.util.Arrays.fill(F, o, o + 12, 0); F[o] = F[o + 4] = F[o + 8] = 1; F[o + 9] = x; F[o + 10] = y; F[o + 11] = z; }

    // ------------------------------------------------------------------ solid things
    /** 0 = whole .. 1 = burnt away: its faces turn to green embers one after the other and fly off pixel by pixel. */
    private static float gone;
    /** How many of its faces are green embers while it goes; false = the boards just vanish one after the other. */
    private static boolean burns = true;
    /** Its own brightness, for things in shadow or in the light of the fire. */
    private static float bright;
    private static void show(MagicMesh m, Props.Model d, short[] from, int part) {
        if (gone >= 1) return;
        float ex = m.eye(0), ey = m.eye(1), ez = m.eye(2), hand = (F[o + 1] * F[o + 5] - F[o + 2] * F[o + 4]) * F[o + 6] + (F[o + 2] * F[o + 3] - F[o] * F[o + 5]) * F[o + 7] + (F[o] * F[o + 4] - F[o + 1] * F[o + 3]) * F[o + 8];
        if (Math.abs(hand) < 1e-9f) return;
        float far = Math.abs(ex - F[o + 9]) + Math.abs(ey - F[o + 10]) + Math.abs(ez - F[o + 11]); boolean fine = far < 30 + 20 * m.detail();
        for (int i = from[part], n = from[part + 1]; i < n; i++) {
            int kind = d.kind[i] & 7; if (!fine && (d.kind[i] & 8) != 0) continue;
            for (int k = 0; k < 4; k++) { float a = d.at[i * 12 + k * 3], b = d.at[i * 12 + k * 3 + 1], c = d.at[i * 12 + k * 3 + 2]; for (int j = 0; j < 3; j++) w[k * 3 + j] = F[o + 9 + j] + F[o + j] * a + F[o + 3 + j] * b + F[o + 6 + j] * c; }
            float ax = w[6] - w[0], ay = w[7] - w[1], az = w[8] - w[2], bx = w[9] - w[3], by = w[10] - w[4], bz = w[11] - w[5], nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx, l = (float) Math.sqrt(nx * nx + ny * ny + nz * nz) * (hand < 0 ? -1 : 1);
            if (Math.abs(l) < 1e-7f) continue; nx /= l; ny /= l; nz /= l;
            if (nx * (ex - w[0]) + ny * (ey - w[1]) + nz * (ez - w[2]) <= 0) { if (kind != 4) continue; nx = -nx; ny = -ny; nz = -nz; }
            float lit = (kind == 2 ? 1.05f : 0.84f + 0.16f * ny + 0.17f * (nx * 0.55f - nz * 0.83f)) * bright, on = 0.62f; boolean ember = false;
            if (gone > 0) { float g = gone * 1.7f - 0.7f * rnd(i + part * 57, 3); ember = burns && g > 0; on = ember ? 1 - 0.75f * clamp(g * 1.25f - 0.15f) : 0.62f - 0.6f * clamp(g * 1.3f); if (g >= 0.95f) continue; }
            if (kind == 1) { float hx = ex - w[0], hy = ey - w[1], hz = ez - w[2], h = 1 / Math.max(1e-3f, len(hx, hy, hz)), s; hx = hx * h + 0.36f; hy = hy * h + 0.78f; hz = hz * h - 0.51f; s = Math.max(0, (nx * hx + ny * hy + nz * hz) / len(hx, hy, hz)); s *= s; s *= s; lit += 0.35f * s * s; }
            for (int q = 0; q < 4; q++) {
                int k = q < 2 ? q : 5 - q, c = d.col[i * 4 + k];
                if (ember) m.node(w[k * 3], w[k * 3 + 1], w[k * 3 + 2], (k == 1 || k == 2 ? 239 : 225) / 256f, (k > 1 ? 33 : 47) / 256f, alpha(WHITE, on));
                else m.node(w[k * 3], w[k * 3 + 1], w[k * 3 + 2], d.uv[i * 8 + k * 2], d.uv[i * 8 + k * 2 + 1], alpha(shade(c, lit), on));
            }
            m.net(KIT, false, 2);
        }
    }
    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
    private static int shade(int c, float k) { return c & 0xFF000000 | Math.min(255, (int) ((c >> 16 & 255) * k)) << 16 | Math.min(255, (int) ((c >> 8 & 255) * k)) << 8 | Math.min(255, (int) ((c & 255) * k)); }

    // ------------------------------------------------------------------ painted pictures: they always look at you
    /** A picture of the sheet (left, top, wide, high in pixels), {@code hw} and {@code hh} half as wide and high. */
    private static void card(MagicMesh m, int px, int py, int pw, int ph, float x, float y, float z, float hw, float hh, float turn, int col) {
        if (hw <= 0.01f || col >>> 24 < 6) return; if (col >>> 24 > 248) col = 0xF8000000 | col & 0xFFFFFF;
        m.facing(x, y, z, see); float c = cos(turn), s = sin(turn);
        for (int k = 0; k < 4; k++) { float a = (k % 2 == 0 ? -1 : 1) * hw, b = (k < 2 ? -1 : 1) * hh, A = a * c - b * s, B = a * s + b * c; m.node(x + see[3] * A + see[6] * B, y + see[4] * A + see[7] * B, z + see[5] * A + see[8] * B, (k % 2 == 0 ? px + 0.5f : px + pw - 0.5f) / 256f, (k < 2 ? py + ph - 0.5f : py + 0.5f) / 256f, col); }
        m.net(KIT, false, 2);
    }
    /** A heap of dust, mist or smoke; {@code on} 0..1 how much of it is left. */
    private static void puff(MagicMesh m, float x, float y, float z, float half, float turn, int col, float on) { float r = frac(sin(turn * 12.9f) * 43.7f); m.sprite(CLOUD, false, x, y + 0.25f * half * (r - 0.4f), z, half * (0.95f + 0.6f * r), turn, alpha(col, (0.62f + 0.25f * r) * on)); }
    private static void ember(MagicMesh m, float x, float y, float z, float half, float turn, float on) { card(m, 240, 32, 16, 16, x, y, z, half, half, turn, alpha(WHITE, on)); }
    /**
     * A tongue of dragonfire: a painted lick (0 to 2, 3 = the thin spatter, 4 = the fat curl, 5 = a sliver of gold: a spark) that lies along a bent line from x y z by d, pulled aside by c, and is turned to you all along. {@code left} 0..1 = what is not burnt yet; {@code wide} is half its width.
     */
    private static void lick(MagicMesh m, int kind, float x, float y, float z, float dx, float dy, float dz, float cx, float cy, float cz, float wide, float left, boolean flip) {
        if (left <= 0.03f || wide <= 0.01f) return;
        int n = 5, col = alpha(WHITE, 0.16f + 0.81f * left); float X = x + dx * 0.5f + cx * 0.25f, Y = y + dy * 0.5f + cy * 0.25f, Z = z + dz * 0.5f + cz * 0.25f, tx = dx + 0.6f * cx, ty = dy + 0.6f * cy, tz = dz + 0.6f * cz, vx = m.eye(0) - X, vy = m.eye(1) - Y, vz = m.eye(2) - Z, ax = ty * vz - tz * vy, ay = tz * vx - tx * vz, az = tx * vy - ty * vx, l = Math.max(1e-4f, len(ax, ay, az)), full = Math.max(1e-4f, len(tx, ty, tz) * len(vx, vy, vz)), flat = clamp(1.4f - 4 * l / full);
        ax /= l; ay /= l; az /= l; if (flat > 0) { float h = Math.max(1e-4f, (float) Math.sqrt(vx * vx + vz * vz)), s = ax * vz - az * vx >= 0 ? 1 : -1; ax = mix(ax, s * vz / h, flat); ay = mix(ay, 0, flat); az = mix(az, -s * vx / h, flat); }      // one side for the whole tongue, so it never twists; seen along its way it lies level
        for (int i = 0; i <= n; i++) {
            float s = i / (float) n, w0 = wide * (0.30f + 0.70f * Math.min(1, left * 1.7f)) * (kind == 5 ? 1 - Math.abs(2 * s - 1.3f) / 1.3f : y > 0.02f ? Math.min(1, 0.08f + 2.0f * s) : 1); X = x + dx * s + cx * s * s; Y = y + dy * s + cy * s * s; Z = z + dz * s + cz * s * s;
            for (int k = 0; k < 2; k++) {
                float q = k == 0 ? -w0 : w0, a = (k == 0) == flip ? 1 : 0, u, v;
                if (kind < 3) { u = 64 + 32 * kind + 0.5f + 31 * a; v = 47.5f - 47 * s; } else if (kind == 3) { u = 208.5f + 47 * s; v = 48.5f + 15 * a; } else if (kind == 5) { u = 122 + 4 * a; v = 52; } else { u = 160.5f + 31 * s; v = 48.5f + 15 * a; }
                m.node(X + ax * q, Y + ay * q, Z + az * q, u / 256, v / 256, col);
            }
        }
        m.net(KIT, false, 2);
    }
    /** Overshoots a little and settles. */
    private static float spring(float x) { x = clamp(x); float y = x - 1; return 1 + 2.4f * y * y * y + 1.4f * y * y; }
    private static float key(float[] k, float t, int row, int rows) { int n = k.length / (rows + 1), i = 0; while (i < n - 2 && t >= k[(i + 1) * (rows + 1)]) i++; int a = i * (rows + 1), b = a + rows + 1; return mix(k[a + row], k[b + row], smooth((t - k[a]) / Math.max(0.01f, k[b] - k[a]))); }

    // ================================================================== Last Dragon's Fall
    /** How the neck (7 joints and the head) and the tail (9) bend up or down: flying, roaring, falling, lying on the ground. */
    private static final float[][] NECK = {{0.30f, 0.12f, 0.02f, -0.06f, -0.10f, -0.12f, -0.10f, -0.10f}, {0.62f, 0.40f, 0.22f, 0.02f, -0.24f, -0.34f, -0.30f, 0.05f}, {0.70f, 0.42f, 0.30f, 0.20f, 0.10f, 0.05f, 0.10f, 0.25f}, {-0.22f, -0.22f, 0, 0.12f, 0.15f, 0.11f, 0.05f, 0.02f}},
        TAIL = {{0.05f, 0.03f, 0.02f, 0, 0, -0.02f, -0.02f, -0.03f, -0.04f}, {-0.20f, -0.12f, -0.05f, 0.05f, 0.12f, 0.16f, 0.16f, 0.14f, 0.10f}, {0.35f, 0.22f, 0.14f, 0.10f, 0.05f, 0, -0.05f, -0.1f, -0.1f}, {-0.30f, -0.14f, 0.12f, 0.20f, 0.10f, 0.02f, 0, 0, 0}};
    /** What the dragon does now: how much of each of the four bends, its neck and tail to the side, the wave through them, jaw and lids; per wing (their left, right) how high, how far folded, how far the hand hangs behind. */
    private static final float[] much = new float[4], raise = new float[2], fold = new float[2], hang = new float[2], tips = new float[2 * 4 * 3], line = new float[20 * 3];
    private static float neckYaw, tailYaw, wave, jaw, lid, tuck, melt;
    private static float bend(float[][] b, int i) { return b[0][i] * much[0] + b[1][i] * much[1] + b[2][i] * much[2] + b[3][i] * much[3]; }
    /** How far the part at {@code s} (0 the tip of the tail .. 1 the head) has gone to sparks. */
    private static float burnt(float s) { return clamp((melt - s * 20) / 6); }
    private static void mark(int i) { line[i * 3] = F[o + 9]; line[i * 3 + 1] = F[o + 10]; line[i * 3 + 2] = F[o + 11]; }

    /** The last dragon in the present frame, looking along its front. */
    private static void dragon(MagicMesh m) {
        gone = burnt(0.48f); show(m, TemplarModels.TRUNK, TemplarModels.TRUNK_AT, 0); mark(9);
        push(); shift(0, 0.10f, -3.0f);
        for (int i = 0; i < 9; i++) {
            float k = 1 - 0.082f * i; yaw(tailYaw + 0.13f * wave * sin(wave * 3 - i * 0.7f)); pitch(-bend(TAIL, i)); mark(8 - i); gone = burnt(0.36f - 0.04f * i);
            push(); size(1.12f * k, 1.12f * k, 1); show(m, TemplarModels.SPINE, TemplarModels.SPINE_AT, i < 8 ? 1 : 2); pop(); shift(0, 0, -0.95f);
        }
        pop(); push(); shift(0, 0.35f, 2.85f);
        for (int i = 0; i < 7; i++) {
            float k = 1.22f - 0.062f * i; yaw(neckYaw * (i < 4 ? 1 : -0.6f)); pitch(bend(NECK, i)); mark(10 + i); gone = burnt(0.62f + 0.035f * i);
            push(); size(k, k, 1); show(m, TemplarModels.SPINE, TemplarModels.SPINE_AT, 0); pop(); shift(0, 0, 0.80f);
        }
        pitch(bend(NECK, 7)); yaw(neckYaw * -0.5f); shift(0, 0.05f, 0.1f); mark(17); gone = burnt(1); head(m); pop();
        for (int s = 1; s >= -1; s -= 2) for (int f = 0; f < 2; f++) {
            push(); if (f == 0) shift(s * 1.30f, -0.55f, 1.55f); else shift(s * 1.15f, -0.30f, -2.25f); if (s < 0) size(-1, 1, 1); float g = f == 0 ? 1 : 1.22f; size(g); gone = burnt(f == 0 ? 0.60f : 0.40f);
            roll(0.25f + 0.55f * much[3]); pitch(f == 0 ? -0.95f * tuck : 0.75f * tuck); show(m, TemplarModels.LEG, TemplarModels.LEG_AT, 0); shift(0, -1.28f, 0); pitch(f == 0 ? 1.7f * tuck : -1.55f * tuck); show(m, TemplarModels.LEG, TemplarModels.LEG_AT, 1); shift(0, -1.18f, 0.05f); pitch(-0.75f * tuck); show(m, TemplarModels.LEG, TemplarModels.LEG_AT, 2); pop();
        }
        wing(m, 0); wing(m, 1);
    }
    /** Skull, jaw and lids in the present frame. */
    private static void head(MagicMesh m) {
        show(m, TemplarModels.HEAD, TemplarModels.HEAD_AT, 0); push(); shift(0, -0.28f, 0.42f); pitch(-jaw); show(m, TemplarModels.HEAD, TemplarModels.HEAD_AT, 1); pop();
        if (lid > 0.05f) { push(); shift(0, 0.46f, 0); size(1.01f, lid, 1.01f); show(m, TemplarModels.HEAD, TemplarModels.HEAD_AT, 2); pop(); }
        spot(0, -0.35f, 2.5f);
    }
    private static final float[] REACH = {5.3f, 5.5f, 4.9f, 4.0f}, FAN = {0.10f, 0.52f, 0.98f, 1.50f};
    /** A wing: upper arm, forearm, four fingers, and the torn skin between them and to the hip. It really folds: the elbow goes back, the hand lies against the arm. */
    private static void wing(MagicMesh m, int side) {
        float s = side == 0 ? 1 : -1, f = fold[side], up = raise[side]; float g0 = burnt(0.52f), g1 = burnt(0.60f);
        push(); shift(s * 0.7f, 0.95f, -1.7f); spot(0, 0, 0); float hx = P[0], hy = P[1], hz = P[2]; pop();
        push(); shift(s * 1.10f, 1.15f, 1.55f); if (s < 0) size(-1, 1, 1);
        roll(up); yaw(mix(0.28f, 1.05f, f)); gone = g0; show(m, TemplarModels.WING, TemplarModels.WING_AT, 0); spot(0.2f, 0, -0.1f); float ax = P[0], ay = P[1], az = P[2];
        shift(2.75f, 0, 0); roll(-hang[side] * 0.45f); yaw(mix(-0.42f, -2.15f, f)); show(m, TemplarModels.WING, TemplarModels.WING_AT, 1); spot(0, 0, 0); float ex = P[0], ey = P[1], ez = P[2];
        shift(3.05f, 0, 0.05f); show(m, TemplarModels.WING, TemplarModels.WING_AT, 3); roll(-hang[side]); spot(0, 0, 0); float wx = P[0], wy = P[1], wz = P[2]; gone = g1;
        for (int i = 0; i < 4; i++) { push(); yaw(mix(FAN[i], 2.35f + 0.10f * i, f)); roll(-hang[side] * 0.25f * i); size(REACH[i] * (1 - 0.18f * f), 1.1f, 1.1f); show(m, TemplarModels.WING, TemplarModels.WING_AT, 2); spot(1, 0, 0); System.arraycopy(P, 0, tips, i * 3, 3); pop(); }
        pop();
        float sag = 0.55f * (1 - 0.6f * f) * (0.4f + hang[side]);
        for (int i = 0; i < 3; i++) web(m, wx, wy, wz, tips[i * 3], tips[i * 3 + 1], tips[i * 3 + 2], tips[i * 3 + 3], tips[i * 3 + 4], tips[i * 3 + 5], wx, wy, wz, sag, g1);
        web(m, ex, ey, ez, tips[9], tips[10], tips[11], hx, hy, hz, ax, ay, az, sag, g0);      // the last skin reaches from the hand over the elbow to the hip
        web(m, wx, wy, wz, tips[9], tips[10], tips[11], ex, ey, ez, ex, ey, ez, 0, g0);
    }
    /** The skin between two rays: from the wrist (x) to the tips a and b; {@code q} is where the second ray starts. */
    private static void web(MagicMesh m, float x, float y, float z, float ax, float ay, float az, float bx, float by, float bz, float qx, float qy, float qz, float sag, float burn) {
        if (burn >= 1) return;
        float nx = (ay - y) * (bz - z) - (az - z) * (by - y), ny = (az - z) * (bx - x) - (ax - x) * (bz - z), nz = (ax - x) * (by - y) - (ay - y) * (bx - x), l = Math.max(1e-4f, len(nx, ny, nz)); nx /= l; ny /= l; nz /= l; float k = nx * (m.eye(0) - x) + ny * (m.eye(1) - y) + nz * (m.eye(2) - z) > 0 ? 1 : -1, d = ny < 0 ? -1 : 1, lit = 0.90f + 0.22f * ny * k + 0.10f * (nx * 0.55f - nz * 0.83f) * k; int c = alpha(shade(WHITE, lit), 0.97f - 0.6f * burn);
        for (int i = 0; i <= 3; i++) for (int j = 0; j <= 2; j++) {
            float v = i == 0 ? 0.04f : i / 3f, u = j / 2f, drop = -sag * d * sin(PI * u) * v, X = mix(mix(x, qx, u), mix(ax, bx, u), v), Y = mix(mix(y, qy, u), mix(ay, by, u), v), Z = mix(mix(z, qz, u), mix(az, bz, u), v);
            m.node(X + nx * drop, Y + ny * drop, Z + nz * drop, (160.5f + 63 * u) / 256, (0.5f + 47 * v) / 256, c);
        }
        m.net(KIT, false, 3);
    }

    private static void fall(MagicMesh m, float t) {
        // ---- under the knight: the sigil writes itself, and the sword stands in broken earth
        m.hold(0);
        if (t < 74) m.sigil(SIGN_TEMPLAR, 0, 0.06f, 0.2f, 0, 1, 0, 3.1f, t * 0.006f, 0.02f, clamp((t - 3) / 36), clamp((t - 62) / 11), 0xFFE9B93C, 0xFF35D98A);
        m.hold(8);
        // ---- the dragon: circles, roars, is struck, falls, lies, goes
        final float S = 0.92f, end = 2.263f; float in = clamp((t - 12) / 34), a = end - 7.6f * (1 - in), r = 9.5f * (1 - smooth((t - 30) / 20)) + 0.2f, y, head = a + PI / 2, tilt = 0, lean, beat = t * 0.42f;
        float roar = span(t, 44, 48, 52, 55), hit = clamp((t - 52.5f) / 1.5f), drop = clamp((t - 54) / 8), lie = smooth((t - 61) / 3), late = smooth((t - 62.5f) / 5), breath = lie * sin(Math.max(0, t - 70) * 0.33f);
        y = mix(28, 13.2f, ease((t - 11) / 12)) - 3.0f * smooth((t - 30) / 14); lean = -0.42f * span(t, 14, 20, 36, 46);
        y = mix(y, 1.32f, (float) Math.pow(drop, 1.75)) + 0.45f * sin(PI * clamp((t - 62) / 4)) * (t > 62 ? 1 : 0) + 0.05f * breath; float x = sin(a) * r, z = 8 + cos(a) * r + 0.9f * smooth((t - 50) / 10); x += 0.9f * smooth((t - 50) / 10);
        tilt = 0.34f * roar - 0.30f * hit * (1 - lie) * (1 - drop) + 0.35f * sin(PI * drop); lean += TAU * smooth((t - 53.5f) / 8.2f) + 0.20f * lie;
        // its shadow on the ground, larger with every round
        if (t > 9 && t < 63) { float on = smooth((t - 9) / 6), k = 2.2f + 3.6f * smooth((t - 10) / 36) + 3.2f * drop * drop, c = cos(head), s = sin(head); for (int i = 0; i < 4; i++) { float u = (i % 2 == 0 ? -1 : 1) * k * 2, v = (i < 2 ? -1 : 1) * k; m.node(x + c * u + s * v, 0.05f, z - s * u + c * v, (i % 2 == 0 ? 128.5f : 159.5f) / 256, (i < 2 ? 63.5f : 48.5f) / 256, alpha(0xFF2B4630, on * 0.8f)); } m.net(KIT, false, 2); }
        if (t > 11 && t < 109) {
            much[3] = late; much[2] = clamp(drop * 2.2f) * (1 - late); much[1] = smooth((t - 43) / 5) * (1 - much[2] - much[3]); much[1] = Math.max(0, much[1]); much[0] = Math.max(0, 1 - much[1] - much[2] - much[3]);
            float free = 1 - hit; neckYaw = 0.05f * sin(t * 0.11f) * free + 0.13f * late; tailYaw = 0.05f * sin(t * 0.13f + 1) * free - 0.12f * late; wave = (0.25f + 0.5f * hit) * (1 - late); tuck = 1 - 0.55f * lie; jaw = 0.10f + 0.72f * roar + 0.40f * hit * (1 - late) + 0.10f * late; lid = clamp(0.30f * late + 0.75f * smooth((t - 97) / 4)) + span(t, 34, 35, 36, 37); lid = Math.min(1, lid); melt = t - 82;
            for (int i = 0; i < 2; i++) {
                float b = beat, flap = 0.10f + 0.62f * sin(b), after = 0.45f * cos(b) + 0.1f, ground = i == 0 ? 0.98f : -0.20f;
                raise[i] = mix(mix(flap + 0.35f * roar, 1.15f, clamp(drop * 2.5f) * (1 - lie)), ground + 0.03f * breath, smooth((t - 62 - i) / 5)); hang[i] = mix(mix(after, -0.35f, clamp(drop * 2.5f)), i == 0 ? 0.62f : 0.08f, late); fold[i] = mix(mix(0.10f + 0.16f * Math.max(0, -cos(b)), 0.30f, clamp(drop * 2)), i == 0 ? 0.42f : 0.10f, late);
            }
            at(x, y, z); size(S); yaw(head); pitch(tilt); roll(lean); dragon(m); gone = 0;
            float mx = P[0], my = P[1], mz = P[2];
            if (roar > 0) for (int i = 0; i < m.some(7, 4); i++) { float q = frac(t * 0.16f + i * 0.37f), g = i * 2.4f; push(); spot(0, 0, 0); pop(); lick(m, i % 3, mx, my, mz, -1.9f * (0.5f + q) + cos(g) * 0.5f, 0.6f + 1.0f * q, -2.2f * (0.5f + q) + sin(g) * 0.5f, 0, -0.9f * q, 0, (0.35f + 0.55f * q) * roar, roar * (1 - q * q), i % 2 == 0); }
            if (t > 70 && t < 96) for (int i = 0; i < 3; i++) { float q = (t - 71 - i * 5) / 13; if (q > 0 && q < 1) puff(m, mx - 0.7f * q, 0.6f + 1.5f * q, mz - 0.6f * q + 0.2f * i, 0.22f + 0.5f * q, i + q, MIST, 1 - q * q); }
        }
        // ---- the light from the pommel
        if (t > 46 && t < 57) { m.hold(-1); lance(m, t, x, y, z); m.hold(8); }
        // ---- it lands: a wall of dragonfire and dust rolls outwards, earth jumps
        if (t >= 61.5f && t < 92) {
            float e = t - 62, out = ease(e / 14);
            for (int ring = 0; ring < 2; ring++) for (int i = 0, n = m.some(ring == 0 ? 24 : 15, 9); i < n; i++) {
                float g = TAU * (i + 0.5f * ring) / n + 0.13f * sin(i * 5), R = mix(2.4f, ring == 0 ? 9.2f : 6.6f, out) * (0.93f + 0.14f * rnd(i, 7)), q = clamp((e - ring * 2.5f - 1.6f * rnd(i, 9)) / (13 + 6 * rnd(i, 11))), h = (ring == 0 ? 4.4f : 3.4f) * (0.75f + 0.5f * rnd(i, 13)) * spring(q * 5) * (1 - 0.45f * q), c = cos(g), s = sin(g); if (q <= 0 || q >= 1 || s < -0.90f && R > 4.2f) continue;      // it parts round the knight
                float lx = 1.5f + 1.6f * q; lick(m, (i + (int) (t * 0.34f + i * 0.7f)) % 3, c * R, -0.35f, 8 + s * R, c * lx * 0.2f, h, s * lx * 0.2f, c * lx, -0.35f * h * q, s * lx, 0.42f * h * (1 - 0.25f * q), 1 - q * q * q, i % 2 == 0);
            }
            for (int i = 0, n = m.some(16, 8); i < n; i++) { float q = clamp(e / (18 + 6 * rnd(i, 21))), g = TAU * i / n + 0.2f, R = mix(3.0f, 10.4f, ease(q * 1.2f)), h = 0.9f + 1.1f * q; if (q > 0 && q < 1 && (sin(g) > -0.8f || R < 5)) puff(m, cos(g) * R, h * 0.75f + 0.8f * q, 8 + sin(g) * R, 0.9f + 1.2f * ease(q * 2), i * 1.3f + q, i % 3 == 0 ? SMOG : DUST, 1 - q * q); }
        }
        // ---- its sparks, from the tail to the head
        if (t > 82) for (int i = 0, n = m.some(34, 14); i < n; i++) { float s = (i + 0.5f) / n, q = clamp((t - 82.5f - s * 20) / 7.4f); if (q <= 0 || q >= 1) continue; float f = s * 17; int k = Math.min(16, (int) f); f -= k; float X = mix(line[k * 3], line[k * 3 + 3], f), Y = mix(line[k * 3 + 1], line[k * 3 + 4], f), Z = mix(line[k * 3 + 2], line[k * 3 + 5], f); ember(m, X + (rnd(i, 1) - 0.5f) * 2.2f + 0.5f * sin(q * 5 + i), Y + 0.3f + (2.4f + 2.6f * rnd(i, 2)) * ease(q), Z + (rnd(i, 3) - 0.5f) * 2.2f, 0.42f * (1 - 0.5f * q), 0.3f * sin(i + t * 0.3f), 1 - q * q); }
    }
    /** A line of white-gold light from the pommel to the breast of the dragon. */
    private static void lance(MagicMesh m, float t, float x, float y, float z) {
        float a = clamp((t - 48) / 3.5f), b = clamp((t - 52) / 4), X = -0.19f, Y = 1.75f, Z = 0.44f; float g = smooth((t - 46) / 2) * (1 - clamp((t - 53) / 3));
        m.light(X, Y, Z, 0.9f * g, GOLD, g);
        if (a > 0 && b < 1) for (int k = 0; k < 2; k++) { for (int i = 0; i <= 10; i++) { float s = mix(b, a, i / 10f), v = i / 10f; m.point(mix(X, x, s), mix(Y, y, s), mix(Z, z, s), (k == 0 ? 0.42f : 0.20f) * (float) Math.sqrt(Math.max(0, sin(PI * Math.min(1, v * 0.93f + 0.04f)))), k == 0 ? 0xFFD9931E : 0xFFFFF6CC); } m.ribbon(STREAK, k == 1, 2.2f, -t * 0.3f); }
        float q = (t - 51.5f) / 5; if (q > 0 && q < 1) for (int i = 0; i < 9; i++) { float c = TAU * i / 9, l = 3.2f * ease(q); lick(m, 5, x + cos(c) * l * 0.4f, y + sin(c) * l * 0.4f, z, cos(c) * l, sin(c) * l, -0.6f * l, 0, -0.4f * q, 0, 0.22f * (1 - q), 1, false); }
        if (q > 0 && q < 1) m.light(x, y, z, 3.2f * (1 - q), 0xFFFFE9A8, 1 - q);
    }

    // ================================================================== Bolt for a Dragon
    private static final float BOW = -5.6f, HOUSE = 1.25f;
    private static float path(float z) { float k = 1 - clamp((z + 4) / 11), d = clamp((z - 13) / 10); return 1.25f + 3.4f * k * k - 0.95f * d * d; }
    private static void bolt(MagicMesh m, float t) {
        final float loose = 38.7f; float roll = 1 - ease(t / 15), back = smooth((t - 58) / 22), kick = t > loose ? 0.95f * (float) Math.exp(-(t - loose) * 0.22f) * sin(Math.min(PI * 0.5f, (t - loose) * 0.9f)) : 0, z0 = BOW - 8.5f * roll - 5 * back * back - kick, rock = 0.035f * sin(t * 0.9f) * (1 - smooth((t - 14) / 8)) * smooth(t / 3) + (t > loose ? 0.09f * sin((t - loose) * 0.8f) * (float) Math.exp(-(t - loose) * 0.16f) : 0);
        float crank = 0; for (int i = 0; i < 6; i++) crank += spring((t - 17 - i * 3) / 2.2f) / 6; float shot = clamp((t - loose) / 1.1f), pull = crank * (1 - shot), twang = t > loose ? sin((t - loose) * 2.3f) * (float) Math.exp(-(t - loose) * 0.17f) : 0;
        float melted = Math.max(1 - clamp(t / 9), clamp((t - 60) / 21)); burns = false;
        if (melted < 1) {
            at(0, 0, z0); size(HOUSE); burns = false; pitch(rock); gone = melted; show(m, TemplarModels.BALLISTA, TemplarModels.BALLISTA_AT, 0);
            for (int s = 1; s >= -1; s -= 2) for (int k = 0; k < 2; k++) { push(); if (s < 0) size(-1, 1, 1); shift(1.62f, 1.33f, k == 0 ? 1.45f : -1.75f); pitch(-(z0 + 20) / 1.69f); gone = clamp(melted * 1.1f - 0.05f * k); show(m, TemplarModels.BALLISTA, TemplarModels.BALLISTA_AT, 1); pop(); }
            shift(0, 3.42f, 0.5f); pitch(-0.17f - 0.02f * pull); gone = melted; show(m, TemplarModels.BALLISTA, TemplarModels.BALLISTA_AT, 5);
            push(); shift(0, 0.12f, -3.35f); pitch(crank * 8.2f - clamp((t - loose) / 9) * 9); show(m, TemplarModels.BALLISTA, TemplarModels.BALLISTA_AT, 3); pop();
            float nock = mix(1.35f + 0.25f * twang, -2.35f, pull), bent = mix(-0.05f - 0.10f * twang, 0.86f, pull);
            push(); shift(0, 0.32f, nock); show(m, TemplarModels.BALLISTA, TemplarModels.BALLISTA_AT, 6); spot(0, 0.18f, 0.1f); float nx = P[0], ny = P[1], nz = P[2]; pop();
            for (int s = 1; s >= -1; s -= 2) { push(); if (s < 0) size(-1, 1, 1); shift(0.86f, 0.14f, 1.7f); yaw(-bent); show(m, TemplarModels.BALLISTA, TemplarModels.BALLISTA_AT, 2); spot(3.0f, 0.1f, 0.92f); pop(); float tx = P[0], ty = P[1], tz = P[2], sag = 0.35f * twang; if (melted < 0.55f) { cord(m, TemplarModels.BALLISTA, TemplarModels.BALLISTA_AT, 7, tx, ty, tz, (tx + nx) / 2, (ty + ny) / 2 + sag, (tz + nz) / 2, 1); cord(m, TemplarModels.BALLISTA, TemplarModels.BALLISTA_AT, 7, (tx + nx) / 2, (ty + ny) / 2 + sag, (tz + nz) / 2, nx, ny, nz, 1); } }
            spot(0, 0.22f, -3.3f); if (melted < 0.55f && nock > -3) cord(m, TemplarModels.BALLISTA, TemplarModels.BALLISTA_AT, 7, P[0], P[1], P[2], nx, ny - 0.1f, nz, 0.8f);
            if (t < loose) { push(); shift(0, 0.55f, nock + 3.1f); show(m, TemplarModels.BALLISTA, TemplarModels.BALLISTA_AT, 4); spot(0, 0, 3.7f); pop(); glow(m, t, P[0], P[1], P[2], clamp((t - 18) / 16)); }
            for (int i = 0; i < m.some(8, 4); i++) { float q = frac(t * 0.075f + i * 0.29f), on = Math.max(roll > 0.02f ? 1 : 0, back > 0 && back < 0.8f ? 1 : 0) * smooth(t / 4); puff(m, (i % 2 == 0 ? 2.1f : -2.1f) * (1 + 0.35f * q), 0.35f + 0.8f * q, z0 + (i % 4 < 2 ? 1.4f : -1.8f) - 1.2f * q, 0.45f + 0.75f * q, i + q, DUST, on * (1 - q)); }
        }
        // the bolt in the air: down the whole line and into the ground
        float far = t - loose, z = BOW + 2.6f + far * 7.6f, stop = 22.4f, stuck = t - loose - (stop - BOW - 2.6f) / 7.6f; if (t >= loose) {
            float hum = stuck > 0 ? 0.16f * sin(stuck * 2.6f) * (float) Math.exp(-stuck * 0.16f) : 0; z = Math.min(z, stop); at(0, path(z) + (stuck > 0 ? 0.55f : 0), z); size(HOUSE); burns = false; pitch(stuck > 0 ? -0.30f + hum : (path(z + 0.5f) - path(z)) * 1.6f); roll(t * 0.35f * (stuck > 0 ? 0 : 1)); gone = clamp((t - 62) / 18); show(m, TemplarModels.BALLISTA, TemplarModels.BALLISTA_AT, 4);
            // the air it tears: a green tail with a pale heart, thick at the bolt
            float tail = Math.max(-3, z - 15), left = 1 - clamp((t - loose - 4) / 8); if (left > 0) for (int k = 0; k < 2; k++) { for (int i = 0; i <= 12; i++) { float v = i / 12f, q = mix(tail, z + 2.5f, v); m.point(0.18f * sin(q * 0.8f + t * 0.5f) * (1 - v), path(q), q, (k == 0 ? 1.15f : 0.50f) * v * (1.15f - v * v) * 1.6f * left, k == 0 ? EMERALD : 0xFFF2F7A8); } m.ribbon(STREAK, false, 3, -t * 0.7f); }
            for (int i = 0, n = m.some(20, 9); i < n; i++) {      // what stands along the line is thrown aside when it has passed
                float d = 1.6f + 20.6f * i / (n - 1f), e = t - loose - (d - BOW - 4) / 7.6f, q = e / (13 + 5 * rnd(i, 3)); if (q <= 0 || q >= 1) continue; int s = i % 2 == 0 ? 1 : -1; float big = d > 3 && d < 10 ? 1.25f : 0.85f, k = ease(q * 1.5f);
                puff(m, s * (0.9f + 2.5f * k) * big, 0.5f + 0.9f * k, d, (0.55f + 0.65f * k) * big, i + q, DUST, 0.9f * (1 - q));
                lick(m, (i + (int) (e * 0.5f)) % 3, s * 0.35f, -0.25f, d - 0.6f, s * 1.3f * big * k + 0.2f * s, 3.9f * big * k * (0.8f + 0.4f * rnd(i, 8)), 1.5f, s * 1.0f * k, -1.2f * k, 1.3f, 1.25f * big, 1 - q * q * q, s > 0);
                clod(m, i, s * 0.4f, d, s, 0.3f, 2.6f + 1.4f * rnd(i, 5), 1.9f + rnd(i, 6), 0.62f * big, q);
            }
            if (stuck > 0) for (int i = 0; i < m.some(9, 5); i++) { float g = TAU * i / 9, q = stuck / 13; clod(m, i, cos(g) * 0.4f, stop + 2.6f + sin(g) * 0.4f, cos(g), sin(g), 2.2f, 1.8f, 0.5f, q); if (q < 1) puff(m, cos(g) * (0.5f + 1.7f * ease(q)), 0.4f + q, stop + 2.6f + sin(g) * (0.5f + 1.7f * ease(q)), 0.6f + 0.8f * q, i, DUST, 1 - q * q); }
        }
    }
    /** The poison-green fire on the head of the bolt: small tongues that lick back. */
    private static void glow(MagicMesh m, float t, float x, float y, float z, float on) { if (on <= 0) return; for (int i = 0; i < 5; i++) { float q = frac(t * 0.13f + i * 0.2f), g = i * 2.4f; lick(m, i % 3, x + 0.1f * cos(g), y + 0.1f * sin(g), z - 0.3f * i / 5f, 0.35f * cos(g), 0.25f + 0.7f * q, -0.9f * q - 0.3f, 0, 0.3f, -0.4f, 0.32f * on, on * (1 - q * q), i % 2 == 0); } m.light(x, y, z, 1.1f * on, EMERALD, 0.8f * on); }

    // ================================================================== Every Scale They Ever Took
    private static final int[] BEAT = {26, 38, 50};
    private static float reach(float t) { float r = 2.15f + 0.25f * sin(t * 0.3f); for (int i = 0; i < 3; i++) if (t > BEAT[i] - 1.5f) r = mix(i == 0 ? 2.2f : i == 1 ? 4.3f : 6.7f, i == 0 ? 4.9f : i == 1 ? 7.6f : 9.9f, spring((t - BEAT[i] + 1.5f) / 5)) * (1 - 0.06f * smooth((t - BEAT[i] - 4) / 6)); return r; }
    /** The three tails of scales: 0 = wound together into a spire over the knight's head, 1 = lying out flat; how far they are lifted between two beats. */
    private static float flat(float t) { float q = clamp((t - 20.5f) / 5); return q * q * (3 - 2 * q); }
    private static float raised(float t) { return Math.max(smooth((t - 29) / 5) * (1 - smooth((t - 35) / 2.6f)), Math.max(smooth((t - 41) / 5) * (1 - smooth((t - 47) / 2.6f)), 0.35f * smooth((t - 54) / 8))); }
    /** Where tail {@code k} runs at {@code s} (0 at the knight .. 1 its tip), into {@link #P}. */
    private static void tail(int k, float s, float t, float R, float open, float lift) {
        float turn = 0.06f * t + 0.0011f * t * t, g = TAU * k / 3 + turn - mix(3.0f, 1.25f, open) * s, r = mix(1.30f - 0.85f * s * s, 2.5f + (R - 2.5f) * s, open), y = mix(2.9f + 5.4f * s, 0.62f + 0.95f * sin(PI * Math.min(1, s * 1.15f)) * (1 - s) + 1.1f * s * s * s * s + lift * (0.6f + 3.4f * s * s), open);
        P[0] = sin(g) * r; P[1] = y; P[2] = cos(g) * r;
    }
    private static void scales(MagicMesh m, float t) {
        int rows = m.some(7, 6); float R = reach(t), open = flat(t), lift = raised(t), beat = 0; for (int b : BEAT) beat = Math.max(beat, t > b - 1.5f ? (float) Math.exp(-(t - b + 1.5f) * 0.30f) : 0);
        for (int k = 0; k < 3; k++) for (int j = 0; j < rows; j++) for (int c = 0; c < 3; c++) {
            boolean last = k == 0 && j == rows - 1 && c == 1; int i = k * 40 + j * 3 + c; float s = (j + (c == 1 ? 0.55f : 0)) / (rows - 0.45f), rank = rnd(i, 11), up = t - 2.5f - 12 * s - 2.5f * rank, home = last ? t - 68 : t - 54 - 9 * (1 - s) - 4 * rank;
            float a = ease(up / 7), h = smooth(home / (last ? 9 : 8)); if (up <= 0 || h >= 1) continue;
            tail(k, Math.min(1, s + 0.04f), t, R, open, lift); float x = P[0], y = P[1], z = P[2]; tail(k, Math.max(0, s - 0.04f), t, R, open, lift); float dx = P[0] - x, dy = P[1] - y, dz = P[2] - z; tail(k, s, t, R, open, lift); x = P[0]; y = P[1]; z = P[2];
            float low = mix(1, duck(m, x, z), open); y *= low; float l = Math.max(1e-4f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l;
            // up of the tail: the sky when it lies, away from the knight's axis while it stands
            float o1 = Math.max(1e-4f, (float) Math.sqrt(x * x + z * z)), nx = x / o1 * (1 - open), ny = open, nz = z / o1 * (1 - open), d = nx * dx + ny * dy + nz * dz; nx -= d * dx; ny -= d * dy; nz -= d * dz; l = Math.max(1e-4f, len(nx, ny, nz)); nx /= l; ny /= l; nz /= l;
            float sx = dy * nz - dz * ny, sy = dz * nx - dx * nz, sz = dx * ny - dy * nx, w = (c - 1) * mix(0.95f, 1.12f, open), cw = cos(w), sw = sin(w), Nx = nx * cw + sx * sw, Ny = ny * cw + sy * sw, Nz = nz * cw + sz * sw;
            float thick = mix(0.34f, 0.62f, open) * (1 - 0.75f * s * s), S = mix(1.40f, 2.05f, open) * (0.86f + 0.35f * sin(PI * s) - 0.40f * s * s) * (c == 1 ? 1 : 0.94f) + 0.18f * beat, go = a * (1 - h), rise = 1.4f * sin(PI * a) * (1 - a) + 2.2f * sin(PI * h) * (last ? 1.5f : 0.6f);
            float tilt = 0.30f + 0.16f * beat + 0.03f * sin(t * 1.3f + i), ct = cos(tilt), st = sin(tilt), ux = dx * ct - Nx * st, uy = dy * ct - Ny * st, uz = dz * ct - Nz * st, fx = Nx * ct + dx * st, fy = Ny * ct + dy * st, fz = Nz * ct + dz * st;
            S *= 0.45f + 0.55f * low; thick *= low; float hx = (rank - 0.5f) * 1.1f, hy = 0.45f + 1.0f * rnd(i, 12), hz = -0.60f; S = mix(0.30f, S, a) * mix(1, 0.20f, h);
            at(mix(hx, x + Nx * thick, go), Math.max(0.1f, mix(hy, y + Ny * thick, go) + rise), mix(hz, z + Nz * thick, go));
            F[0] = uy * fz - uz * fy; F[1] = uz * fx - ux * fz; F[2] = ux * fy - uy * fx; F[3] = ux; F[4] = uy; F[5] = uz; F[6] = fx; F[7] = fy; F[8] = fz; if (go < 1) { yaw(2.2f * (1 - go)); roll(5 * h * (1 - h) + 2.5f * a * (1 - a)); }
            size(S); bright = (c == 1 ? 1.14f : 1.0f) + 0.12f * beat; show(m, TemplarModels.SCALE, TemplarModels.SCALE_AT, 0);
        }
        for (int b = 0; b < 3; b++) {                             // every beat: the three tails hit the ground, dust and sods along them, and a gust to the edge
            float e = t - BEAT[b] + 1, q = e / 13; if (q <= 0 || q >= 1) continue; float r0 = b == 0 ? 1.8f : b == 1 ? 4 : 6.4f, r1 = b == 0 ? 5.4f : b == 1 ? 8.2f : 10.6f, k = ease(q * 1.4f); int N = m.some(13 + 3 * b, 7);
            for (int i = 0; i < N; i++) { float g = TAU * (i + 0.37f * b) / N, r = mix(r0, r1, k), c = cos(g + 0.5f * k), s = sin(g + 0.5f * k); puff(m, c * r, 0.45f + 0.7f * k, s * r, 0.65f + 0.8f * k, i * 1.7f + q, DUST, 0.9f * (1 - q)); clod(m, i, c * r0, s * r0, c, s, r1 - r0, 1.7f + rnd(i, b), 0.55f, q); }
        }
    }

    // ================================================================== The Shoulder Bites First
    /** The head: tick, joint x y z, how far up and to their left it looks, jaw, size. */
    private static final float[] BITE = {0, -0.62f, 1.72f, 0.10f, 0, 0, 0, 0.10f, 3, -0.70f, 1.90f, 0.05f, 0.1f, -0.1f, 0.05f, 0.18f, 8, -1.25f, 3.70f, -0.50f, 0.25f, -0.15f, 0.30f, 1.05f, 12.4f, -0.95f, 4.40f, -1.70f, 0.42f, -0.06f, 1.02f, 1.45f, 14.5f, 0, 1.80f, 2.15f, 0.02f, 0, 1.05f, 1.5f, 15.4f, 0, 1.55f, 2.55f, -0.10f, 0, -0.02f, 1.55f,
        18, 0.1f, 1.70f, 2.45f, -0.05f, 0.14f, 0.05f, 1.5f, 21, -0.1f, 1.80f, 2.35f, 0, -0.14f, 0.02f, 1.5f, 26, -0.25f, 2.90f, 1.10f, 0.20f, 0, 0.34f, 1.35f, 31, -0.6f, 3.20f, 0, 0.12f, 0.12f, 0.16f, 1.0f, 38.5f, -0.70f, 1.95f, 0.05f, 0, 0, 0, 0.22f, 43, -0.62f, 1.72f, 0.10f, 0, 0, 0, 0.08f};
    private static void bite(MagicMesh m, float t) {
        float hx = key(BITE, t, 1, 7), hy = key(BITE, t, 2, 7), hz = key(BITE, t, 3, 7), up = key(BITE, t, 4, 7), side = key(BITE, t, 5, 7), open = key(BITE, t, 6, 7), S = key(BITE, t, 7, 7), wake = smooth(t / 3) * (1 - smooth((t - 39) / 3)), gape = Math.max(0, open), fly = Math.max(1 - clamp((t - 2) / 5), clamp((t - 35) / 7));
        if (t < 8) { m.light(-0.80f, 1.70f, 0.30f, 0.45f * wake, 0xFFF8A820, wake); for (int i = 0; i < 4; i++) { float q = (t - 1 - i * 1.4f) / 7; if (q > 0 && q < 1) puff(m, -0.75f - 0.2f * q, 1.75f + 0.5f * q, 0.45f + 0.7f * q, 0.10f + 0.22f * q, i + q, MIST, 0.8f * (1 - q)); } }
        if (fly < 1) {
            float dx = sin(side) * cos(up), dy = sin(up), dz = cos(side) * cos(up), ax = -0.55f, ay = 1.66f, az = -0.02f, back = 1.7f * S, k1 = Math.min(1, S), bx = ax - 0.35f * k1, by = ay + 1.5f * k1, bz = az - 0.9f * k1, cx = hx - dx * back, cy = hy - dy * back + 0.5f * k1, cz = hz - dz * back; int n = 9;
            for (int i = 0; i < n; i++) {                         // the neck grows out of the shoulder: fire below, scales above
                float u = i / (float) n, v = (i + 1f) / n, X = arc(ax, bx, cx, hx, u), Y = arc(ay, by, cy, hy, u), Z = arc(az, bz, cz, hz, u), x = arc(ax, bx, cx, hx, v) - X, y = arc(ay, by, cy, hy, v) - Y, z = arc(az, bz, cz, hz, v) - Z, thick = mix(0.26f * k1, 0.94f * S, (float) Math.sqrt(v));
                at2(X, Y, Z); o = 0; aim(X, Y, Z, x, y, z, 0, thick, len(x, y, z) * 1.55f); bright = 1; burns = true; gone = Math.max(fly, clamp(0.72f - 0.95f * u + 0.10f * sin(t * 0.8f + i * 2))); show(m, TemplarModels.BEAST, TemplarModels.BEAST_AT, 4);
                if (i < 8) for (int k = 0; k < 2; k++) { float q = frac(t * 0.10f + i * 0.31f + k * 0.5f), g = i * 2.4f + k * PI, w0 = thick * 0.55f; lick(m, (i + k) % 3, X + cos(g) * w0, Y + sin(g) * w0 * 0.6f, Z, -x * 1.5f + cos(g) * 0.5f * k1, 0.35f * k1 - y * 0.7f, -z * 1.5f, 0, 0.7f * k1 * q, -0.4f * k1, 0.42f * thick * (0.6f + 0.6f * q), (1 - q * q) * (1 - fly), k == 0); }
            }
            at(hx, hy, hz); yaw(side); pitch(up + gape * 0.30f); size(S); gone = fly; show(m, TemplarModels.BEAST, TemplarModels.BEAST_AT, 0);
            float shut = Math.max(span(t, 28, 29, 30, 31), smooth((t - 34) / 4)); if (shut > 0.05f) { push(); shift(0, 0.62f, 0); size(1.01f, shut, 1.01f); show(m, TemplarModels.BEAST, TemplarModels.BEAST_AT, 3); pop(); }
            push(); shift(0, -0.42f, 0.30f); pitch(-gape * 1.05f); show(m, TemplarModels.BEAST, TemplarModels.BEAST_AT, 1); float lap = span(t, 22, 24, 28, 31); push(); shift(0, 0.10f, 0.2f + 0.7f * lap); yaw(0.75f * lap * sin((t - 22) * 0.75f)); pitch(0.28f * lap); show(m, TemplarModels.BEAST, TemplarModels.BEAST_AT, 2); pop(); pop();
            if (t < 15) for (int i = 0; i < 5; i++) { float q = frac(t * 0.16f + i * 0.2f); spot(0.35f * (i - 2), -0.45f, 1.1f); lick(m, i % 3, P[0], P[1], P[2], 0.2f * (i - 2), 0.5f + 0.6f * q, 1.3f * q * S, 0, 0.5f, -0.6f, 0.34f * S, clamp(gape * 1.5f) * (1 - q * q), i % 2 == 0); }
        }
        float e = t - 14.6f; if (e > 0 && e < 14) {               // shut: the fire squirts out between the teeth to all sides
            for (int i = 0, n = m.some(22, 12); i < n; i++) {
                float q = clamp((e - 1.8f * rnd(i, 4)) / (8 + 4 * rnd(i, 5))); if (q <= 0 || q >= 1) continue; int s = i % 2 == 0 ? 1 : -1; float along = (i / 2 + 0.5f) * 2 / n, z = 3.6f + 2.7f * along, k = ease(q * 1.4f), front = along > 0.8f ? 1.6f : 0.2f;
                lick(m, i % 4, s * (1.35f - 0.5f * along), 0.75f + 0.35f * rnd(i, 6), z, s * (2.9f - along) * k, (0.05f + 0.75f * rnd(i, 7)) * k, front * 1.6f * k + 0.4f, s * 0.8f * k, -1.0f * q, 0.3f, (0.42f + 0.26f * rnd(i, 8)) * (1 - 0.3f * q), 1 - q * q * q, s > 0);
            }
            for (int i = 0; i < m.some(10, 6); i++) { float g = TAU * i / 10, q = e / 13, k = ease(q * 1.3f); puff(m, cos(g) * (1.2f + 2.4f * k), 0.35f + 0.5f * k, 4.6f + sin(g) * (1.2f + 1.9f * k), 0.5f + 0.6f * k, i + q, DUST, 0.9f * (1 - q)); }
            m.light(0, 1.4f, 4.6f, 2.6f * (1 - clamp(e / 6)), EMERALD, 1 - clamp(e / 6));
        }
    }
    private static float arc(float a, float b, float c, float d, float t) { float s = 1 - t; return s * s * s * a + 3 * s * s * t * b + 3 * s * t * t * c + t * t * t * d; }

    // ================================================================== The Breath in the Box
    private static float middle(int axis, float s, float t, float z0) { return axis == 0 ? 1.85f * (1 - smooth(s / 5.5f)) + 0.22f * sin(s * 0.7f - t * 0.5f) * clamp(s / 4) : axis == 1 ? 1.30f + 1.20f * smooth(s / 1.3f) * (1 - smooth((s - 1.2f) / 3.6f)) + 0.20f * sin(s * 0.9f - t * 0.6f) * clamp(s / 4) : z0 + s; }
    private static void box(MagicMesh m, float t) {
        if (t <= 0) return;
        final float S = 1.22f, X = 1.95f; float drop = clamp(t / 4.5f), fall = 4.2f * (1 - drop * drop), hop = t > 5 && t < 17.5f ? Math.abs(sin(t * 1.15f)) * 0.30f * smooth((t - 6) / 9) : 0, shake = t > 5 && t < 17.5f ? sin(t * 2.6f) * 0.11f * smooth((t - 6) / 9) : 0, open = spring((t - 16.8f) / 4) * (1 - clamp((t - 42.5f) / 2.5f) * clamp((t - 42.5f) / 2.5f)), blow = smooth((t - 17.4f) / 1.6f) * (1 - smooth((t - 38) / 5)), Z = 0.35f - 1.5f * ease((t - 18) / 14) + 0.3f * smooth((t - 44) / 6), lie = t > 45 ? 0.10f * Math.abs(sin((t - 45) * 1.3f)) * (float) Math.exp(-(t - 45) * 0.5f) : 0, out = clamp((t - 47.5f) / 6);
        at(X, fall + hop, Z); size(S); yaw(-0.10f); roll(shake); pitch(0.10f * blow + 0.05f * blow * sin(t * 2.1f)); gone = out; burns = true;
        if (out < 1) {
            show(m, TemplarModels.CHEST, TemplarModels.CHEST_AT, 0);
            push(); shift(0, 1.42f, -0.72f); pitch(1.95f * open + 0.09f * (t < 17 ? Math.max(0, shake * 8) : 0) + lie); show(m, TemplarModels.CHEST, TemplarModels.CHEST_AT, 1); shift(0, -0.30f, 1.42f); show(m, TemplarModels.CHEST, TemplarModels.CHEST_AT, 2); if (t > 7) { shift(0, 0, 0.18f + 0.8f * (1 - smooth((t - 7) / 3))); roll(TAU * smooth((t - 11) / 5)); size(1.15f); gone = Math.max(out, 1 - clamp((t - 7) / 2)); show(m, TemplarModels.CHEST, TemplarModels.CHEST_AT, 3); gone = out; } pop();
            if (t > 4 && t < 18) for (int i = 0; i < m.some(12, 7); i++) {      // light and small tongues through every crack
                float q = frac(t * 0.12f + i * 0.37f), on = smooth((t - 4) / 8), a = i % 4 == 0 ? 1.2f : i % 4 == 1 ? -1.2f : (rnd(i, 1) - 0.5f) * 2.2f, c = i % 4 < 2 ? (rnd(i, 2) - 0.5f) * 1.3f : 0.78f; spot(a, 1.40f, c); float x = P[0], y = P[1], z = P[2]; spot(a * 1.25f, 1.55f, c * 1.5f); lick(m, i % 3, x, y, z, (P[0] - x) * 2 * q, (0.45f + 0.7f * q) * (0.5f + on), (P[2] - z) * 2 * q, 0, 0.2f, 0, (0.18f + 0.16f * q) * (0.6f + on), on * (1 - q * q), i % 2 == 0); }
            if (t > 4 && t < 18) { spot(0, 1.42f, 0.2f); m.light(P[0], P[1], P[2], 1.5f * smooth((t - 4) / 10) * (0.8f + 0.2f * sin(t * 1.9f)), EMERALD, 0.8f); }
        }
        if (t > 4 && t < 16) for (int i = 0; i < 9; i++) { float q = (t - 4.4f) / 10, g = TAU * i / 9; if (q > 0 && q < 1) puff(m, X + cos(g) * (1.0f + 1.2f * ease(q)), 0.25f + 0.3f * q, 0.35f + sin(g) * (0.8f + 1.1f * ease(q)), 0.35f + 0.45f * q, i, DUST, 0.9f * (1 - q)); }
        // the river
        float far = 20.5f * ease((t - 17.6f) / 6), from = 20.5f * clamp((t - 38.5f) / 8) * clamp((t - 38.5f) / 8), z0 = Z - 0.25f; if (far > 0.3f && from < far - 0.3f) {
            int rows = 15; float fat = 1.18f * smooth((t - 17.4f) / 2.5f) * (1 - 0.55f * smooth((t - 36) / 9)), scroll = -t * 0.14f, total = (far - from) * 11f / 32;
            for (int i = 0; i < rows; i++) {                      // a tube of flowing fire; every ring of it swells and sinks as it runs
                float v = scroll + total * i / rows; v -= (float) Math.floor(v); float step = total / rows;
                for (int j = 0; j < 2; j++) { float s = mix(from, far, (i + j) / (float) rows), r = fat * (0.50f + 0.50f * smooth((s - 1) / 3)) * (1 + 0.17f * sin(s * 1.15f - t * 0.95f) + 0.10f * sin(s * 2.3f - t * 1.5f)) * (1 - 0.55f * clamp((s - far + 1.6f) / 1.6f)) * (from > 0.1f ? smooth((s - from) / 1.8f) : 1), x = middle(0, s, t, z0), y = middle(1, s, t, z0), z = middle(2, s, t, z0);
                    for (int k = 0; k <= 8; k++) { float g = TAU * k / 8 + 0.12f * s, R = r * (1 + 0.10f * sin(g * 3 + s * 2 - t)); m.node(x + cos(g) * R, Math.max(0.03f, y + sin(g) * R), z, (0.5f + 63 * k / 8f) / 256, (0.5f + 32 * v + 31 * Math.min(1, step) * j) / 256, alpha(WHITE, 0.97f)); } }
                m.net(KIT, false, 9);
            }
            for (int i = 0, n = m.some(26, 13); i < n; i++) {     // tongues that peel off it, lick forward and curl under
                float q = frac(t * 0.075f + i * 0.618f), s = mix(from + 1, far, frac((i + rnd(i, 13)) / n + t * 0.012f)), g = TAU * rnd(i, 12), c = cos(g), u = sin(g) * 0.8f + 0.25f, r = fat * 0.62f; lick(m, i % 3, middle(0, s, t, z0) + c * r, Math.max(0.15f, middle(1, s, t, z0) + u * r), middle(2, s, t, z0), c * (0.6f + 1.4f * q), (u > 0 ? 1.0f : 0.2f) * (0.7f + 1.5f * q), 1.3f + 1.9f * q, c * 0.7f * q, -1.6f * q, 0.6f, (0.75f + 0.55f * rnd(i, 9)) * smooth(q * 5) * (0.5f + 0.5f * fat), 1 - q * q * q, i % 2 == 0); }
            if (t < 27) for (int i = 0; i < 8; i++) { float g = TAU * i / 8, on = 1 - smooth((t - 23) / 4); lick(m, i % 3, middle(0, far, t, z0) + cos(g) * 0.4f, middle(1, far, t, z0) + sin(g) * 0.4f, z0 + far - 0.8f, cos(g) * 1.5f, sin(g) * 1.2f + 0.3f, 1.9f, cos(g) * 0.6f, -0.6f, -1.3f, 0.9f, on, i % 2 == 0); }
        }
        float e = t - 18; if (e > 0 && e < 13) for (int i = 0, n = m.some(12, 8); i < n; i++) { float q = clamp((e - 2.5f * rnd(i, 3)) / 10), g = TAU * i / n, z = 3.8f + 2.8f * rnd(i, 5), k = ease(q * 1.5f); if (q > 0 && q < 1) lick(m, i % 3, cos(g) * 0.7f, 0.9f, z, cos(g) * 2.0f * k, (2.4f + 1.6f * rnd(i, 6)) * k, 1.2f, cos(g) * 0.9f * k, -2.0f * q, 0.8f, 1.15f, 1 - q * q * q, i % 2 == 0); }
        if (t > 45.5f && t < 53.5f) { float q = (t - 45.5f) / 8; at(X, 0, Z); size(S); yaw(-0.1f); spot(0, 0.95f, 0.98f); lick(m, 1, P[0], P[1], P[2], 0.15f, 0.35f + 0.5f * q, 0.9f * spring(q * 2), 0.1f * sin(t * 0.7f), 0.55f, -0.5f, 0.34f, 1 - q * q * q, false); }
    }

    // ================================================================== Trap for Something Bigger
    private static void trap(MagicMesh m, float t) {
        m.hold(8); float e8 = m.eye(2), y8 = m.eye(1); m.hold(0); float Z = 8 + m.eye(2) - e8, Y = m.eye(1) - y8;
        float rise = spring((t - 4) / 5), sink = clamp((t - 48) / 9), snap = clamp((t - 15.4f) / 2.6f); snap = snap * snap * snap; float shut = snap * (1 - 0.22f * smooth((t - 46) / 3)), ring = t > 18 ? (float) Math.exp(-(t - 18) * 0.22f) : 0, tug = Math.max(ring, Math.max(span(t, 26, 27, 28, 32), span(t, 35, 36, 37, 41)) * 0.6f), shake = tug * sin(t * 2.9f);
        // the chain: it runs out over the ground, lies slack, pulls tight; when the jaws shut a wave goes through it
        float run = ease(t / 7), tight = smooth((t - 7) / 3), L = Z - 3.0f; int n = Math.max(3, Math.min(16, Math.round(L / 0.62f))); float lost = clamp((t - 47) / 9);
        if (L > 0.5f) for (int i = 0; i < n; i++) {
            float u = (i + 0.5f) / n; if (u > run || u < lost) continue; float wave = ring * 0.75f * Math.abs(sin(u * 9 - (t - 18) * 0.9f)), sway = (1 - tight) * 0.40f * sin(u * 11 + 1); at(-0.35f * (1 - u) + sway, 0.13f + wave + 0.22f * (1 - tight) * Math.abs(sin(t * 1.4f + i)) * clamp((run - u) * -6 + 1) + Y * u, 0.55f + L * u); yaw(0.3f * (1 - tight) * cos(u * 11)); roll(i % 2 == 0 ? 0.2f : 1.45f); size(1.25f, 1.25f, 1.25f * L / n / 0.62f); show(m, TemplarModels.TRAP, TemplarModels.TRAP_AT, 2);
        }
        if (t > 1 && lost < 1) { at(-0.35f, 0.0f, 0.55f); size(0.8f); pitch(0.35f); gone = lost; show(m, TemplarModels.TRAP, TemplarModels.TRAP_AT, 3); gone = 0; }
        m.hold(8);
        if (t > 4 && sink < 1) {
            at(0.10f * shake, -0.9f * (1 - rise) - 5.2f * sink * sink + 0.12f * ring * Math.abs(sin(t * 2)), 8); yaw(0.62f + 0.03f * shake); size(Math.min(1, 0.25f + 0.75f * rise)); show(m, TemplarModels.TRAP, TemplarModels.TRAP_AT, 1);
            for (int s = 0; s < 2; s++) { push(); shift(0, 0.10f, (s == 0 ? -1 : 1) * (0.32f - 0.17f * shut)); if (s == 1) yaw(PI); pitch(1.42f * (1 - shut) + 0.055f * snap - 0.05f * shake); show(m, TemplarModels.TRAP, TemplarModels.TRAP_AT, 0); pop(); }
        }
        for (int i = 0, k = m.some(18, 9); i < k; i++) {          // old leaves: they lie on the plate, are thrown up by the snap, sail down
            float g = i * 2.4f, r = 2.9f * (float) Math.sqrt((i + 0.5f) / k), on = smooth((t - 3 - 3 * rnd(i, 1)) / 4) * (1 - smooth((t - 50 - 4 * rnd(i, 2)) / 4)), e = Math.max(0, t - 17.6f - rnd(i, 3)), up = (2.2f + 2.6f * rnd(i, 4)) * ease(e / 6) * (1 - smooth((e - 5) / (15 + 6 * rnd(i, 5)))), far = r + 1.7f * ease(e / 14); int c = i % 4 == 0 ? 0xFF8A5A26 : i % 4 == 1 ? 0xFFB07A2C : i % 4 == 2 ? 0xFF6C3A1C : 0xFF77803A;
            card(m, 96, 48, 16, 16, cos(g) * far + 0.4f * sin(e * 0.4f + i), 0.42f + 0.3f * (t < 17 ? 0 : 0) + up + 1.5f * (1 - smooth((t - 3) / 5)) * (t < 9 ? 1 : 0), 8 + sin(g) * far, 0.30f, 0.30f * (0.55f + 0.45f * Math.abs(cos(e * 0.35f + i))), g + e * 0.25f, alpha(c, 0.97f * on)); }
        float e = t - 17.6f; if (e > 0 && e < 12) {              // iron on iron
            at(0, 0, 8); yaw(0.62f); for (int i = 0, k = m.some(16, 9); i < k; i++) { float a = PI * (i + 0.5f) / k, q = clamp((e - rnd(i, 8)) / (6 + 4 * rnd(i, 9))); if (q <= 0 || q >= 1) continue; spot(3.3f * cos(a), 0.4f + 3.4f * sin(a), 0); float x = P[0], y = P[1], z = P[2], s = i % 2 == 0 ? 1 : -1, l = 2.3f * ease(q * 1.5f); spot(3.3f * cos(a) * 1.4f, 0.4f + 3.4f * sin(a) * 1.35f, s * 1.3f); float X = P[0] - x, V = P[1] - y, W = P[2] - z; lick(m, 5, x + X * l * 0.7f, y + V * l * 0.7f - 1.6f * q * q, z + W * l * 0.7f, X * l * 0.75f, V * l * 0.75f - 0.8f * q, W * l * 0.75f, 0, -0.3f * q, 0, 0.13f * (1 - q), 1, false); }
            for (int i = 0; i < m.some(14, 8); i++) { float g = TAU * i / 14, q = e / 12, k = ease(q * 1.3f); puff(m, cos(g) * (1.5f + 3.6f * k), 0.45f + 0.7f * k, 8 + sin(g) * (1.5f + 3.6f * k), 0.7f + 0.8f * k, i + q, DUST, 1 - q); clod(m, i, 0, 8, cos(g + 0.2f), sin(g + 0.2f), 4.6f, 1.5f + 1.4f * rnd(i, 2), 0.5f, q); }
            m.light(0, 3.8f, 8, 2.8f * (1 - clamp(e / 5)), 0xFFFFC860, 1 - clamp(e / 5));
        }
    }

    // ================================================================== Roll Call of the Order
    private static void order(MagicMesh m, float t) {
        final float S = 1.30f; float knock = t > 15.5f ? (float) Math.exp(-(t - 15.5f) * 0.35f) : 0, wall = clamp((t - 16) / 6), left = 1 - clamp((t - 49) / 5);
        for (int i = 0, n = m.some(18, 10); i < n; i++) {         // mist to the knees, it moves slowly round the feet
            float g = i * 2.4f + t * 0.012f, r = 0.7f + 2.3f * (float) Math.sqrt((i + 0.5f) / n), on = smooth((t - 1 - r) / 6) * (1 - smooth((t - 52) / 11)); puff(m, cos(g) * r * (0.6f + 0.4f * smooth(t / 12)), 0.40f + 0.08f * sin(t * 0.13f + i), sin(g) * r * (0.6f + 0.4f * smooth(t / 12)), 0.50f + 0.10f * sin(t * 0.1f + i * 2), i, i % 3 == 0 ? 0xFF8FC9A8 : MIST, 0.85f * on); }
        for (int i = 0; i < 4; i++) {
            float a = PI * 0.25f + PI * 0.5f * i, e = t - 2.5f - i * 1.2f, walk = ease(e / 9), go = clamp((t - 50 - 3 * i) / 5), salute = smooth((t - 43 - 2 * i) / 4), r = mix(0.75f, 1.62f, walk), in = 1 - clamp(e / 6); if (e <= 0 || go >= 1) continue;
            float slam = clamp((t - 12.5f) / 3); slam = slam * slam; float lift = smooth((t - 9) / 3) * (1 - slam), put = smooth((t - 12.5f) / 3);
            at(sin(a) * r, 1.05f * S - 0.25f * in + 0.05f * Math.abs(sin(e * 0.7f)) * (1 - walk) + 0.6f * go * go, cos(a) * r); yaw(a + 0.04f * sin(t * 0.08f + i) * (1 - put)); size(S); burns = true; gone = Math.max(in, go); pitch(-0.10f * knock); float body = gone;
            show(m, TemplarModels.KNIGHT, TemplarModels.KNIGHT_AT, 0);
            push(); shift(0, 1.0f, 0); pitch(-0.35f * (1 - walk) + 0.06f * sin(t * 0.1f + i * 2) - 0.25f * salute * (1 - smooth((t - 47 - 2 * i) / 3))); yaw(0.25f * sin(t * 0.07f + i * 1.7f) * put); show(m, TemplarModels.KNIGHT, TemplarModels.KNIGHT_AT, 1 + i); pop();
            push(); shift(0.44f, 0.74f, 0); pitch(0.85f + 0.35f * lift); show(m, TemplarModels.KNIGHT, TemplarModels.KNIGHT_AT, 5); pop();                                    // the arm behind the shield
            push(); size(-1, 1, 1); shift(0.44f, 0.74f, 0); pitch(mix(0.45f, 2.05f, salute)); roll(-0.25f * salute); show(m, TemplarModels.KNIGHT, TemplarModels.KNIGHT_AT, 5); shift(0.04f, -0.74f, 0.04f); pitch(mix(-0.75f, -2.05f, salute)); show(m, TemplarModels.KNIGHT, TemplarModels.KNIGHT_AT, 7); pop();
            float grow = mix(1.0f, 2.12f, put); push(); shift(0, mix(0.25f, -0.52f, put) + 0.35f * lift + 0.05f * knock * sin(t * 3), 0.62f + 0.06f * put); size(grow, 1, 1); bright = 1 + 0.35f * knock + 0.25f * Math.max(0, 1 - 1.2f * Math.abs(frac(i / 4f + 0.0625f - wall * 0.999f) * 4 - 0.25f)); show(m, TemplarModels.KNIGHT, TemplarModels.KNIGHT_AT, 6); bright = 1; pop(); gone = body;
        }
        if (wall > 0 && left > 0) {                               // the golden line runs from shield to shield until it is closed
            float R = 2.50f, half = 1.36f;
            for (int i = 0; i < 12; i++) {                        // in the four gaps three golden bars, thicker in the middle
                int k = i / 3; float u = (k * 2 + 1) / 8f, on = clamp(wall * 8 - k * 2 - 1) * clamp(left * 8 - k * 2); if (on <= 0) continue; float y = 1.42f - 0.42f * (i % 3), h = 0.055f + 0.07f * knock + 0.015f * sin(t * 0.35f + i);
                for (int j = 0; j <= 4; j++) { float v = u + on * j / 32f, x = seam(v, R, half, 0), z = seam(v, R, half, 1), w0 = h * (0.8f + 0.35f * j * (4 - j) / 4f); m.node(x, y - w0, z, 122 / 256f, 54 / 256f, 0xF8E8B040); m.node(x, y + w0, z, 122 / 256f, 50 / 256f, 0xF8FFFFFF); } m.net(KIT, false, 2);
            }
            float u = wall < 1 ? wall : frac(t * 0.03f), x = seam(u, R + 0.22f, half, 0), z = seam(u, R + 0.22f, half, 1); if (left >= 1) { m.light(x, 1.42f, z, 0.75f, 0xFFFFD060, 1); for (int j = 0; j < 4; j++) { float g = PI * 0.5f * j + t * 0.1f; lick(m, 5, x, 1.42f, z, 0, 0.45f * sin(g), 0, 0.3f * cos(g), 0, 0.3f * cos(g), 0.07f, 1, false); } }
        }
        float e = t - 15.5f; if (e > 0 && e < 12) for (int i = 0; i < 4; i++) {      // the one knock: gold jumps from the four seams, the mist is blown out
            float a = PI * 0.5f * i, q = e / 9, k = ease(q * 1.4f); if (q < 1) for (int j = 0; j < 5; j++) { float g = (j - 2) * 0.42f, c = cos(g), u = sin(g); lick(m, 5, sin(a) * (2.9f + 1.4f * c * k), 1.3f + 1.9f * u * k + 0.3f * k - 0.9f * q * q, cos(a) * (2.9f + 1.4f * c * k), sin(a) * c * 1.0f, u * 1.0f, cos(a) * c * 1.0f, 0, -0.3f * q, 0, 0.12f * (1 - q), 1, false); }
            for (int j = 0; j < 4; j++) { float g = a + (j - 1.5f) * 0.4f, w0 = 2.5f + 1.9f * ease(e / 12); puff(m, sin(g) * w0, 0.4f + 0.5f * e / 12, cos(g) * w0, 0.55f + 0.5f * ease(e / 12), g + j, j % 2 == 0 ? MIST : DUST, 0.9f * (1 - e / 12)); }
            m.light(sin(a) * 2.7f, 1.4f, cos(a) * 2.7f, 1.3f * (1 - clamp(e / 5)), 0xFFFFD468, 1 - clamp(e / 5));
        }
    }
    /** The line over the edges of the four shields: x or z at 0..1 of the way. */
    private static float seam(float u, float R, float half, int axis) { u = frac(u) * 8; int k = (int) u; u -= k; float a = PI * 0.25f + PI * 0.5f * (k / 2), b = PI * 0.25f + PI * 0.5f * ((k + 1) / 2), p = k % 2 == 0 ? -half : half, q = k % 2 == 0 ? half : -half; float x0 = sin(a) * R + cos(a) * p, z0 = cos(a) * R - sin(a) * p, x1 = sin(b) * R + cos(b) * q, z1 = cos(b) * R - sin(b) * q; return axis == 0 ? mix(x0, x1, u) : mix(z0, z1, u); }

    // ================================================================== Along the Backbone
    private static float arch(float z, float t) { float up = smooth((t - 2) / 6), end = smooth((t - 19) / 9), c = -4.2f * end; z -= c; float h = 3.05f * (float) Math.exp(-z * z / mix(19, 9, end)) + 0.95f * (0.5f + 0.5f * cos(z * 0.95f - t * 0.25f)) * (float) Math.exp(-z * z / 90); return -1.55f + h * up * (1 - 0.35f * end) - 3.2f * smooth((t - 29) / 9); }
    private static void backbone(MagicMesh m, float t) {
        final float X = 0.66f; int n = 22; float off = 4.5f + 12.5f * smooth((t - 7) / 12) - 9.5f * smooth((t - 20) / 17);
        for (int j = 0; j < n; j++) {
            float z = j * 1.10f - off; if (z > 11 || z < -17) continue; float y = arch(z, t), k = j < 6 ? 0.45f + 0.09f * j : 1; if (j == 0) y += 0.5f * sin(t * 0.6f) * smooth((t - 22) / 5) * (1 - smooth((t - 32) / 5)); if (y < -1.15f) continue;
            float wag = 0.20f * sin(z * 0.6f + t * 0.45f) * clamp(Math.abs(z) / 3); at(X + wag, y, z); yaw(0.10f * cos(z * 0.6f + t * 0.45f)); pitch((float) Math.atan2(arch(z + 0.3f, t) - arch(z - 0.3f, t), 0.6f)); roll(0.06f * sin(t * 0.7f + j)); size(k); bright = 1.14f; gone = clamp((t - 36 + 0.15f * j) / 4); show(m, TemplarModels.SPINEOLD, TemplarModels.SPINEOLD_AT, j == 0 ? 2 : j < 4 ? 1 : 0);
        }
        gone = 0; bright = 1;
        for (int s = 0; s < 2; s++) {                             // where it comes out of the ground and where it goes in again: earth heaves, breaks and falls off
            float end = smooth((t - 19) / 9), z0 = (s == 0 ? 4.1f : -4.1f) * mix(1, 0.62f, end) - 4.2f * end, on = smooth((t - (s == 0 ? 0.5f : 7)) / 3) * (1 - smooth((t - 33) / 5)); if (on <= 0) continue;
            for (int i = 0, k = m.some(6, 4); i < k; i++) { float q = frac(t * 0.085f + i / (float) k + rnd(i, 3 + s)), g = i * 2.4f; clod(m, i + s, X + cos(g) * 0.5f, z0 + sin(g) * 0.7f, cos(g), sin(g) + (s == 0 ? 0.4f : -0.6f), 1.5f, 1.3f + 0.9f * rnd(i, 5), 0.85f * on, q); if (i % 2 == 0) puff(m, X + cos(g) * (0.6f + 1.0f * q), 0.3f + 0.8f * q, z0 + sin(g) * (0.6f + 1.0f * q), 0.45f + 0.6f * q, i + s, DUST, on * (1 - q)); }
            for (int i = 0; i < 4; i++) { float g = TAU * i / 4 + s + 0.6f; at(X + cos(g) * 0.95f, -0.18f, z0 + sin(g) * 1.05f); yaw(g); pitch(0.5f); size(1.15f * on, 0.95f * on, 1.0f * on); show(m, TemplarModels.SPINEOLD, TemplarModels.SPINEOLD_AT, 3 + i % 2); }      // the lip of the hole
        }
        for (int i = 0, k = m.some(5, 4); i < k; i++) {          // dry soil runs off the ribs while they are carried along
            float q = frac(t * 0.11f + i * 0.31f), z = (rnd(i, 7) - 0.5f) * 6, y = arch(z, t), on = smooth((t - 5) / 3) * (1 - smooth((t - 20) / 5)); if (y < 0 || on <= 0) continue; float s = i % 2 == 0 ? 1 : -1; at(X + s * (0.8f + 0.5f * q), y * (1 - q * q) + 0.1f, z - 1.6f * q); yaw(i + q * 5); size(0.34f * on * (1 - 0.4f * q)); show(m, TemplarModels.SPINEOLD, TemplarModels.SPINEOLD_AT, 3 + i % 2);
        }
        float e = t - 7.5f; if (e > 0 && e < 18) for (int i = 0, k = m.some(8, 6); i < k; i++) {      // what stands in the way is thrown aside, all along the run
            float q = clamp((e - 10f * i / k) / 7); if (q <= 0 || q >= 1) continue; int s = i % 2 == 0 ? 1 : -1; float a = ease(q * 1.4f); puff(m, X + s * (0.9f + 2.1f * a), 0.5f + 1.1f * a, 2.2f - 7f * q, 0.6f + 0.75f * a, i + q, DUST, 1 - q); clod(m, i, X + s * 0.8f, 1.8f - 5 * q, s, -0.5f, 2.6f, 2.0f + rnd(i, 4), 0.75f, q); }
        for (int i = 0, k = m.some(14, 8); i < k; i++) {          // green sparks off the point of the sword
            float q = frac(t * 0.09f + i / (float) k), on = smooth((t - 6) / 3) * (1 - smooth((t - 22) / 5)); ember(m, -0.95f + 0.5f * (rnd(i, 1) - 0.5f) * q * 3, 1.75f + (rnd(i, 2) - 0.6f) * 1.6f * q, -1.7f - 5.5f * q, 0.30f * (1 - 0.6f * q), i + t * 0.2f, on * (1 - q * q)); }
    }

    // ================================================================== One Barrel of Dragon Oil
    private static final float KEG = 2.15f;
    /** 1 = as high as it is, less = it stands between your eye and the knight and stays low, so that you see them. */
    private static float duck(MagicMesh m, float x, float z) {
        float ex = m.eye(0), ez = m.eye(2), l = Math.max(1e-3f, (float) Math.sqrt(ex * ex + ez * ez)), on = (x * ex + z * ez) / l, off = Math.abs(x * ez - z * ex) / l; return 1 - 0.74f * smooth((2.9f - off) / 1.1f) * smooth((on - 0.2f) / 0.8f) * smooth((l - on) / 2);
    }
    private static void barrel(MagicMesh m, float t) {
        if (t <= 0) return;
        final float hit = 17.4f; float drop = clamp(t / 4.4f), y = 5.2f * (1 - drop * drop) + 0.28f * Math.abs(sin(clamp((t - 4.4f) / 4) * PI)) * (t > 4.4f ? 1 : 0), tilt = t > 4.4f && t < 12 ? 0.10f * sin((t - 4.4f) * 1.4f) * (float) Math.exp(-(t - 4.4f) * 0.35f) : 0, e = t - hit;
        if (e <= 0) {
            at(0, y, KEG); yaw(PI); roll(tilt); size(1.05f * clamp(0.3f + t)); for (int i = 0; i < 10; i++) { push(); yaw(TAU * i / 10); show(m, TemplarModels.BARREL, TemplarModels.BARREL_AT, 0); pop(); }
            for (int i = 0; i < 4; i++) { push(); yaw(PI * 0.5f * i); show(m, TemplarModels.BARREL, TemplarModels.BARREL_AT, 3); pop(); } push(); shift(0, 1.99f, 0); show(m, TemplarModels.BARREL, TemplarModels.BARREL_AT, 1); pop(); for (int i = 0; i < 4; i++) { float h = i == 0 ? 0.22f : i == 1 ? 0.66f : i == 2 ? 1.44f : 1.88f, r = i == 0 || i == 3 ? 0.80f : 0.90f; push(); shift(0, h, 0); size(r, 1, r); show(m, TemplarModels.BARREL, TemplarModels.BARREL_AT, 2); pop(); }
            if (t > 4) for (int i = 0; i < 10; i++) { float q = (t - 4.2f) / 9, g = TAU * i / 10; if (q > 0 && q < 1) puff(m, cos(g) * (0.8f + 1.3f * ease(q)), 0.25f + 0.3f * q, KEG + sin(g) * (0.8f + 1.3f * ease(q)), 0.35f + 0.45f * q, i, DUST, 1 - q); }
        } else if (e < 32) {
            float gone0 = clamp((t - 38) / 9), lean = 0.62f * spring(e / 7), apart = 0.12f + 0.75f * ease(e / 8);
            for (int h = 0; h < 2; h++) {                         // split down the middle: the two halves fall open like an egg and stay standing in the fire, the burnt-in dragons on them
                float mid = PI * (0.5f + h) - 0.314f; at(0, 0, KEG); yaw(PI + mid); shift(0, 0, apart + 0.68f); pitch(-lean); shift(0, 0, -0.68f); size(1.05f); gone = gone0;
                for (int i = 0; i < 5; i++) { push(); yaw(TAU * (i + 5 * h) / 10 - mid); show(m, TemplarModels.BARREL, TemplarModels.BARREL_AT, 0); pop(); }
                push(); yaw(PI * (0.5f + h) - mid); show(m, TemplarModels.BARREL, TemplarModels.BARREL_AT, 3); pop();
            }
            float q0 = clamp(e / 15), ly = 2.1f + 0.72f * e - 0.052f * e * e; if (ly > 0.1f || e < 6) { at(-2.6f * q0, Math.max(0.1f, ly), KEG + 1.8f * q0); pitch(e * 0.5f); roll(e * 0.3f); gone = gone0; show(m, TemplarModels.BARREL, TemplarModels.BARREL_AT, 1); }
            for (int i = 0; i < 4; i++) { float g = i * 1.7f + 0.6f, r = 5.2f * ease(e / 14), h = 1.2f + 0.62f * e - 0.047f * e * e; if (h < 0.1f) h = 0.1f; at(sin(g) * r, h, KEG + cos(g) * r); yaw(g); pitch(Math.min(e, 14) * 0.45f); roll(e < 14 ? e * 0.2f : 0); size(0.85f * (1 + 0.2f * sin(e)), 1, 0.85f); gone = gone0; show(m, TemplarModels.BARREL, TemplarModels.BARREL_AT, 2); }
            float hang = clamp(e / 2.2f), burn = clamp((e - 2.4f) / 3); if (burn < 1) for (int i = 0; i < 9; i++) {      // the oil: for a breath it hangs there, a splash with fingers
                float g = TAU * i / 9 + 0.3f, c = cos(g), s = sin(g), far = (1.5f + 0.9f * rnd(i, 5)) * ease(hang) + 0.3f * burn, high = (1.7f + 1.3f * rnd(i, 6)) * ease(hang);
                for (int j = 0; j <= 5; j++) { float u = j / 5f, r = far * u * (0.55f + 0.45f * u), h = 0.7f + high * (u * 1.6f - 0.6f * u * u) - 0.1f * e * u, th = (j == 0 ? 0.34f : j == 1 ? 0.30f : j == 2 ? 0.20f : j == 3 ? 0.13f : j == 4 ? 0.24f : 0.05f) * (1 - burn); for (int k = 0; k <= 5; k++) { float b = TAU * k / 5, q = cos(b) * th, w0 = sin(b) * th * (j == 5 ? 0.3f : 1); m.node(c * r - s * q, h + w0, KEG + s * r + c * q, (64.5f + 31 * k / 5f) / 256, (48.5f + 15 * (j % 2)) / 256, alpha(shade(0xFFC8E8D0, 0.72f + 0.42f * sin(b)), 0.97f)); } } m.net(KIT, false, 6); }
        }
        float f = t - 18.4f; if (f > 0 && f < 26) {               // it catches: a crown of twelve great flames runs outwards and leaves its middle empty; runners of burning oil lead out to them
            float k = ease(f / 14), on = 1 - smooth((f - 15) / 9), H = 4.5f * spring(f / 3.2f) * (1 - 0.30f * smooth((f - 8) / 12)), back = mix(KEG, 0, k), R = 0.9f + 5.9f * k;
            for (int i = 0; i < 12; i++) {
                float g = TAU * (i + 0.5f) / 12, c = sin(g), s = cos(g), x = c * R, z = back + s * R, near = smooth(((float) Math.sqrt(x * x + z * z) - 1.3f) / 1.6f) * duck(m, x, z), beat = 0.92f + 0.12f * sin(t * 0.55f + i * 2.1f), h = H * near * beat * (i % 2 == 0 ? 1 : 0.80f); int kind = (i + (int) (f * 0.25f + i * 0.37f)) % 3;
                lick(m, kind, x, -0.30f, z, c * 0.25f * h, h, s * 0.25f * h, c * 0.42f * h, -0.10f * h, s * 0.42f * h, 0.42f * h, on, i % 2 == 0);
                lick(m, (kind + 1) % 3, x + s * 0.55f - c * 0.5f, -0.25f, z - c * 0.55f - s * 0.5f, c * 0.2f * h, 0.62f * h, s * 0.2f * h, c * 0.30f * h, 0, s * 0.30f * h, 0.27f * h, on, i % 2 == 1);
            }
            for (int i = 0, n = m.some(24, 14); i < n; i++) { float g = TAU * i / n, c = sin(g), s = cos(g), q = frac(f * 0.09f + i * 0.41f), x = c * (R + 0.5f), z = back + s * (R + 0.5f), near = smooth(((float) Math.sqrt(x * x + z * z) - 1.0f) / 1.5f), h = (0.9f + 0.5f * rnd(i, 4)) * near * clamp(f / 2); lick(m, i % 3, x, -0.2f, z, c * 0.5f, h * (0.8f + 0.3f * sin(q * TAU)), s * 0.5f, c * 0.6f * q, -0.2f, s * 0.6f * q, 0.42f * h, on, i % 2 == 0); }
            for (int i = 0; i < 10; i++) { float g = TAU * (i + 0.25f) / 10, c = sin(g), s = cos(g), q = clamp(f / 9 - 0.25f * rnd(i, 7)), r0 = mix(0.7f, R * 0.72f, smooth(q)), l0 = 2.3f * smooth(f / 3) * (1 - smooth((f - 9) / 6)); if (l0 > 0.05f) lick(m, i % 3, c * r0, 0.16f, KEG * (1 - 0.7f * q) + s * r0, c * l0, 0.45f, s * l0, 0, 0.5f, 0, 0.42f, on * clamp(l0), i % 2 == 0); }
        }
        if (f > 4) for (int i = 0, n = m.some(12, 7); i < n; i++) { float q = (f - 4 - 9 * rnd(i, 14)) / 15, g = i * 2.4f, r = 5.0f + 2.2f * rnd(i, 15); if (q > 0 && q < 1) puff(m, cos(g) * r, 2.6f + 3.0f * ease(q), sin(g) * r, 0.6f + 0.9f * q, i, i % 2 == 0 ? SMOG : 0xFF3E5E50, 0.75f * (1 - q) * smooth(q * 6)); }
        if (f > 15) for (int i = 0; i < 9; i++) { float on = smooth((f - 15 - 2 * rnd(i, 21)) / 3) * (1 - smooth((t - 44 - 4 * rnd(i, 22)) / 4)), g = TAU * i / 9 + 0.05f * f * (i % 2 == 0 ? 1 : -1), r = 5.0f + 2.4f * rnd(i, 23) + 0.05f * f, q = frac(t * 0.13f + i * 0.4f); lick(m, (i + (int) (t * 0.25f)) % 3, cos(g) * r, -0.12f, sin(g) * r, -sin(g) * 0.4f, (1.7f + 0.35f * sin(t * 0.8f + i * 2)) * on, cos(g) * 0.4f, -sin(g) * 0.5f * q, -0.2f, cos(g) * 0.5f * q, 0.66f * on, on, i % 2 == 0); }
        float b = e / 5; if (b > 0 && b < 1) { m.light(0, 1.3f, KEG, 2.6f * (1 - b), 0xFFB8FFC0, 1 - b); for (int i = 0; i < 8; i++) { float g = TAU * i / 8 + 0.2f; lick(m, 5, sin(g) * 1.6f * b, 1.5f + cos(i * 2) * 1.4f * b, KEG + cos(g) * 1.6f * b, sin(g) * 1.3f, cos(i * 2), cos(g) * 1.3f, 0, -0.4f, 0, 0.12f * (1 - b), 1, false); } }
    }

    // ================================================================== The String Breaks
    private static final float[] MARKS = {-2.6f, 7.0f, 0.3f, 8.6f, 2.8f, 6.6f, -1.0f, 11.0f, 1.9f, 12.0f};
    /** The necklace: u -1..1 from the right end over the breast to the left end, into P. */
    private static void hung(float u, float t, float size, float wide) { float a = u * 2.05f + 0.28f * sin(t * 0.22f), r = 1.75f * wide; P[0] = sin(a) * r * size; P[2] = (0.25f + cos(a) * r * 0.82f) * size; P[1] = mix(1.45f, 2.75f + 1.05f * (1 - cos(u * 2.05f)) - 0.35f * (wide - 1) * 4 * (1 - Math.abs(u)), size); }
    private static void string(MagicMesh m, float t) {
        gone = 0; bright = 1; burns = true;
        final float tear = 14.5f; float size = spring((t - 0.5f) / 8), pull = smooth((t - 8) / 5), creak = pull * (t < tear ? 1 : 0), wide = 1 + 0.16f * pull + 0.012f * creak * sin(t * 5), rip = t - tear; int foes = m.places < 0 ? 5 : m.places == 0 ? 0 : m.foes(), n = 9;
        if (t < 30) for (int i = 0; i < 16; i++) {                // the string; when it tears in the middle its halves whip back and fall
            float u0 = -1 + i / 8f, u1 = u0 + 0.125f; if (rip > 11) break; hung(u0, Math.min(t, tear), size, wide); float x0 = P[0], y0 = P[1], z0 = P[2]; hung(u1, Math.min(t, tear), size, wide); float x1 = P[0], y1 = P[1], z1 = P[2];
            if (rip > 0) { float a = (1 - Math.abs(u0)) * rip, b = (1 - Math.abs(u1)) * rip, f0 = 0.045f * rip * rip; x0 += Math.signum(u0) * a * 0.20f; x1 += Math.signum(u1) * b * 0.20f; z0 -= a * 0.16f; z1 -= b * 0.16f; y0 = Math.max(0.05f, y0 + 0.5f * sin(a) - f0); y1 = Math.max(0.05f, y1 + 0.5f * sin(b) - f0); if (i == 7 || i == 8) continue; }
            cord(m, TemplarModels.STRING, TemplarModels.STRING_AT, 2, x0, y0, z0, x1, y1, z1, 1.1f * size);
        }
        for (int i = 0; i < 8; i++) {                             // the beads between them; they hop over the ground and go out
            float u = -0.875f + i * 0.25f; u = u * 0.9f; hung(u, Math.min(t, tear), size, wide); float x = P[0], y = P[1], z = P[2], g = i * 2.4f, off = 0;
            if (rip > 0) { float fall = (float) Math.sqrt(y / 0.045f), f = rip; if (f < fall) y -= 0.045f * f * f; else { f -= fall; float hop = 1, T = 7; while (f > T && hop > 0.2f) { f -= T; T *= 0.7f; hop *= 0.5f; } y = 0.16f + (hop > 0.2f ? 1.1f * hop * 4 * (f / T) * (1 - f / T) : 0); } x += cos(g) * 0.085f * rip; z += sin(g) * 0.085f * rip; off = clamp((t - 34 - i * 0.8f) / 5); }
            if (off >= 1) continue; at(x, y, z); yaw(t * 0.1f + i); pitch(rip > 0 ? rip * 0.4f : 0); size(1.15f * size * (1 - off)); show(m, TemplarModels.STRING, TemplarModels.STRING_AT, 1);
        }
        for (int j = 0; j < n; j++) {
            float u = -0.80f + 0.20f * j, start = tear + 0.75f * j, hit = 18 + j, q = clamp((t - start) / (hit - start)), e = t - hit; hung(u, Math.min(t, tear), size, wide); float x = P[0], y = P[1], z = P[2], X, Y, Z, out = PI * 0.5f - u * 2.05f;
            if (foes <= 0) { X = (j - 4) * 1.1f; Y = 0; Z = 8 + (j % 2) * 1.5f; } else { int a = j % foes; X = m.places < 0 ? MARKS[a * 2] : m.place[a * 3]; Y = m.places < 0 ? 0 : m.place[a * 3 + 1]; Z = m.places < 0 ? MARKS[a * 2 + 1] : m.place[a * 3 + 2]; float ring = j / foes, g = j * 2.4f + 0.5f, r = foes == 1 ? 0.3f + 1.15f * (j % 3) : 0.55f * Math.min(1, ring); X += cos(g) * r; Z += sin(g) * r * 0.8f; }
            if (t < start || q <= 0) {                            // it hangs from the string, tips outwards a little; loose for a moment when that is torn
                float loose = Math.max(0, t - tear); at(x, y - 0.012f * loose * loose, z); yaw(u * 2.05f); pitch(0.25f + 0.22f * sin(t * 0.32f + j * 0.7f) * (1 - pull) + 0.05f * creak * sin(t * 5 + j) + 0.10f * loose); size(1.12f * size); show(m, TemplarModels.STRING, TemplarModels.STRING_AT, 0); continue;
            }
            float gx = x + (x - 0) * 1.1f, gy = Math.max(y, 3) + 2.6f + 0.9f * rnd(j, 3), gz = z * 0.6f + 1.0f, kx = X + (X - x) * 0.05f, ky = Y + 5.0f, kz = Z - 1.3f, s = q * q * (1.6f - 0.6f * q);
            if (e < 0) {
                float ox = arc(x, gx, kx, X, s), oy = arc(y, gy, ky, Y + 0.9f, s), oz = arc(z, gz, kz, Z, s), s1 = Math.min(1, s + 0.04f), dx = arc(x, gx, kx, X, s1) - ox, dy = arc(y, gy, ky, Y + 0.9f, s1) - oy, dz = arc(z, gz, kz, Z, s1) - oz; if (s1 >= 1) { dx = X - kx; dy = Y + 0.9f - ky; dz = Z - kz; }
                for (int i = 0; i < 2; i++) {                 // the green tail: two tongues that lie along the way it came
                    float b = Math.max(0, s - 0.42f + 0.14f * i), h = (s + b) / 2, mx = arc(x, gx, kx, X, h) - ox, my = arc(y, gy, ky, Y + 0.9f, h) - oy, mz = arc(z, gz, kz, Z, h) - oz, ex = arc(x, gx, kx, X, b) - ox, ey = arc(y, gy, ky, Y + 0.9f, b) - oy + (i - 0.5f) * 0.5f, ez = arc(z, gz, kz, Z, b) - oz; lick(m, (j + i) % 3, ox, oy, oz, 4 * mx - ex, 4 * my - ey, 4 * mz - ez, 2 * ex - 4 * mx, 2 * ey - 4 * my, 2 * ez - 4 * mz, 0.55f, 1, (i + j) % 2 == 0); }
                at(ox, oy, oz); aim(ox, oy, oz, dx, dy, dz, 0, 1.2f, 1.2f); pitch(1.5708f); shift(0, 0.7f, 0); show(m, TemplarModels.STRING, TemplarModels.STRING_AT, 0); continue;
            }
            float die = clamp((e - 6 - (n - j) * 0.6f) / 6), jolt = (float) Math.exp(-e * 0.45f) * sin(e * 2.6f) * 0.25f; if (die < 1) { float dx = X - kx, dy = Y + 0.9f - ky, dz = Z - kz; at(X, Y + 0.45f, Z); aim(X, Y + 0.45f, Z, dx, dy, dz, 0, 1.25f, 1.25f); pitch(1.5708f + jolt); shift(0, 1.2f, 0); gone = die; burns = true; show(m, TemplarModels.STRING, TemplarModels.STRING_AT, 0); }
            float b = e / 9; if (b < 1) for (int i = 0, c = m.some(foes == 1 ? 4 : 6, 3); i < c; i++) { float g = TAU * i / c + j * 1.3f, k = ease(b * 1.5f); lick(m, (i + j) % 3, X + cos(g) * 0.25f, Y + 0.15f, Z + sin(g) * 0.25f, cos(g) * 1.3f * k, (1.5f + 1.0f * rnd(i + j * 7, 2)) * k, sin(g) * 1.3f * k, cos(g) * 0.8f * k, -1.4f * b, sin(g) * 0.8f * k, 0.62f, 1 - b * b * b, i % 2 == 0); if (i % 2 == 0) puff(m, X + cos(g) * (0.4f + 1.3f * k), Y + 0.35f + 0.4f * b, Z + sin(g) * (0.4f + 1.3f * k), 0.4f + 0.5f * k, g, DUST, 0.8f * (1 - b)); }
        }
    }
}
