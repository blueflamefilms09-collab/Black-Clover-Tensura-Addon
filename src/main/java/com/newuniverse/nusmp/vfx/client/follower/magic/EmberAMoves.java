package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Ten attacks of the Ember Archmage. Her fire is feathered: every flame is a long feather with a bright shaft and barbs that peel off it ({@link #tongue}, brushes of her own in {@link MagicMesh#SIGN_EMBER}); her solid things ({@link EmberAModels}) come from Blender,
 * docs/owner/art/follower_rework/ember_archmage/kit/ember_kit.py. The poses are in ember_archmage/effects/ember_*.py. Render thread only, nothing is allocated while drawing.
 */
final class EmberAMoves {
    private EmberAMoves() {}

    static final java.util.Set<String> MOVES = java.util.Set.of("ember_phoenix_dart", "ember_crown_flare", "ember_pyre_lance", "ember_meteor_rain", "ember_phoenix_dive", "ember_flame_wall", "ember_phoenix_tears", "ember_inferno_chain", "ember_phoenix_nova", "ember_rebirth_flame");
    private static final int WHITE = 0xFFFFF6DC, CREAM = 0xFFFFE9B0, GOLD = 0xFFFFC455, AMBER = 0xFFFF9A34, ORANGE = 0xFFFF6E1E, RED = 0xFFE03C18, DEEP = 0xFF9A1C1A, WINE = 0xFF5C1018, CHAR = 0xFF2A1614, SMOKY = 0xFF4A3A3A, DUST = 0xFF8C7664;
    private static final float TAU = 6.2832f, PI = 3.1416f;

    static boolean draw(String move, MagicMesh m, float t) {
        if (t <= 0) return MOVES.contains(move);                                                                        // every one grows from nothing
        switch (move) {
            case "ember_phoenix_dart" -> dart(m, t);
            case "ember_crown_flare" -> crown(m, t);
            case "ember_pyre_lance" -> lance(m, t);
            case "ember_meteor_rain" -> meteors(m, t);
            case "ember_phoenix_dive" -> dive(m, t);
            case "ember_flame_wall" -> wall(m, t);
            case "ember_phoenix_tears" -> tears(m, t);
            case "ember_inferno_chain" -> chain(m, t);
            case "ember_phoenix_nova" -> nova(m, t);
            case "ember_rebirth_flame" -> rebirth(m, t);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ her fire
    /** The brushes: a feather of flame, a second one that bends more, a fire that stands on the ground, a wisp of smoke, a splash, a curl. */
    private static final int FEATHER = 0, PLUME = 1, STAND = 2, WISP = 3, SPLASH = 4, CURL = 5;
    private static final float[] CELL = {0, 0, 0.25f, 1, 0.25f, 0, 0.5f, 1, 0.5f, 0, 0.75f, 1, 0.75f, 0, 1, 0.5f, 0.75f, 0.5f, 1, 0.75f, 0.75f, 0.75f, 1, 1};
    private static final float[] V = new float[3], N = new float[3];

    /**
     * One flame: from its root along d, bent by b (grows with the square of the way), swaying more to its tip. {@code low} and {@code top} are its colours, {@code on} how much of it still burns (it burns back along its barbs). Always turned to the eye. {@code rows} faces.
     */
    private static void tongue(MagicMesh m, boolean light, int cell, float x, float y, float z, float dx, float dy, float dz, float bx, float by, float bz, float half, float sway, float t, int seed, int low, int top, float on, int rows) {
        if (on <= 0.02f || half <= 0.01f) return;
        rows = m.some(rows, 2);
        float l = len(dx, dy, dz); if (l < 0.03f) return;
        float ax = dy * 0.3f - dz, ay = dz * 0.2f - dx * 0.3f, az = dx - dy * 0.2f, al = Math.max(1e-4f, len(ax, ay, az)), u0 = CELL[cell * 4], v0 = CELL[cell * 4 + 1], u1 = CELL[cell * 4 + 2], v1 = CELL[cell * 4 + 3], beat = t * 0.42f + seed * 1.9f;
        if (seed % 2 != 0) { float h = u0; u0 = u1; u1 = h; }
        for (int i = 0; i <= rows; i++) {
            float f = i / (float) rows, w = sway * l * f * (0.35f + 0.65f * f), s1 = sin(beat - f * 3.4f) * w, s2 = cos(beat * 0.8f - f * 2.6f) * w * 0.5f, up = 1 + 0.05f * sin(beat * 1.3f) * f;
            float px = x + dx * f * up + bx * f * f + ax / al * s1, py = y + dy * f * up + by * f * f + ay / al * s1 + s2 * 0.3f, pz = z + dz * f * up + bz * f * f + az / al * s1;
            float tx = dx + 2 * bx * f, ty = dy + 2 * by * f, tz = dz + 2 * bz * f, ex = m.eye(0) - px, ey = m.eye(1) - py, ez = m.eye(2) - pz, nx = ty * ez - tz * ey, ny = tz * ex - tx * ez, nz = tx * ey - ty * ex, nl = Math.max(1e-4f, len(nx, ny, nz)), k = half * (1 + 0.08f * sin(beat * 1.7f + f * 5)) / nl;
            int c = alpha(blend(low, top, f * 1.15f), on * (1 - 0.10f * f * (1 + sin(beat * 2.1f + f * 4))));
            m.node(px - nx * k, py - ny * k, pz - nz * k, u0, v1 + (v0 - v1) * f, c); m.node(px + nx * k, py + ny * k, pz + nz * k, u1, v1 + (v0 - v1) * f, c);
        }
        m.net(SIGN_EMBER, light, 2);
    }

    /** A whole flame: a deep body and a bright heart over its lower part. 2 x 4 faces. */
    private static void flame(MagicMesh m, int cell, float x, float y, float z, float dx, float dy, float dz, float bx, float by, float bz, float half, float sway, float t, int seed, float on, float light) {
        tongue(m, false, cell, x, y, z, dx, dy, dz, bx, by, bz, half, sway, t, seed, AMBER, RED, on * 0.86f, 4);
        if (light > 0) tongue(m, true, cell == STAND ? STAND : (cell + 1) % 2, x, y, z, dx * 0.72f, dy * 0.72f, dz * 0.72f, bx * 0.5f, by * 0.5f, bz * 0.5f, half * 0.62f, sway, t + 1.5f, seed + 1, GOLD, ORANGE, on * light, 4);
    }
    private static void flame(MagicMesh m, int cell, float x, float y, float z, float dx, float dy, float dz, float bx, float by, float bz, float half, float sway, float t, int seed, float on) { flame(m, cell, x, y, z, dx, dy, dz, bx, by, bz, half, sway, t, seed, on, 0.54f); }
    private static void flame(MagicMesh m, int cell, float x, float y, float z, float dx, float dy, float dz, float half, float t, int seed, float on) { flame(m, cell, x, y, z, dx, dy, dz, 0, 0, 0, half, 0.10f, t, seed, on); }

    /** A wisp of smoke that curls up and thins out; {@code f} 0..1 is its life. */
    private static void smoke(MagicMesh m, int seed, float t, float f, float x, float y, float z, float high, float half, int argb, float on) {
        if (f <= 0 || f >= 1) return;
        float g = ease(f); tongue(m, false, WISP, x, y + high * 0.7f * f, z, high * 0.15f * sin(seed * 2.1f), high * (0.45f + 0.75f * g), high * 0.15f * cos(seed * 1.7f), 0.2f * high, 0, 0.1f * high, half * (0.5f + 0.9f * g), 0.12f, t * 0.5f, seed, argb, argb, on * smooth(f * 6) * (1 - f * f), 4);
    }

    /** Sparks that fly off a point and fall; {@code e} 0..1. */
    private static void sparks(MagicMesh m, int n, int salt, float x, float y, float z, float far, float up, float e) {
        if (e <= 0 || e >= 1) return;
        float left = 1 - e;
        for (int i = 0; i < n; i++) {
            float a = i * 2.4f + salt, q = 0.35f + 0.65f * rnd(i, salt), d = far * q * ease(e), h = up * (0.35f + 0.65f * rnd(i, salt + 1)), c = cos(a), s = sin(a), v = h * 4 * e * (1 - e) + 0.05f, dv = h * (1 - 2 * e) * 0.4f;
            m.streak(LICK, true, x + c * d, Math.max(0.05f, y + v), z + s * d, c * 0.45f * left * q, dv, s * 0.45f * left * q, 0.09f * left + 0.03f, alpha(ORANGE, 0.9f * left), alpha(i % 3 == 0 ? CREAM : GOLD, 0.3f + 0.7f * left));
        }
    }

    /** Embers that drift up off a place. */
    private static void drift(MagicMesh m, int n, int salt, float t, float x, float y, float z, float wide, float high, float on) {
        if (on <= 0.02f) return;
        for (int i = 0; i < n; i++) { float f = frac(rnd(i, salt) + t * (0.022f + 0.02f * rnd(i, salt + 2))), a = TAU * rnd(i, salt + 1) + 1.4f * f, r = wide * (float) Math.sqrt(rnd(i, salt + 3)), h = sin(PI * f) * on; m.streak(LICK, true, x + cos(a) * r, y + high * f, z + sin(a) * r, 0.06f * sin(a * 3 + t * 0.2f), 0.24f, 0.05f, 0.07f, alpha(ORANGE, h), alpha(GOLD, h)); }
    }

    private static void scorch(MagicMesh m, float x, float z, float half, float on) { m.sign(SOFT, false, x, 0.03f, z, 0, 1, 0, half, 0, alpha(CHAR, on)); m.sign(SOFT, false, x, 0.035f, z, 0, 1, 0, half * 0.7f, 0.4f, alpha(CHAR, on)); }

    // ------------------------------------------------------------------ solid things
    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }

    /** A model with its y axis along u and its x axis as near to s as it goes. */
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float ux, float uy, float uz, float sx, float sy, float sz, float scale, float from, float to, float hot, int light, float gone) {
        if (scale <= 0.01f || gone >= 1) return;
        float l = len(ux, uy, uz); if (l < 1e-5f) return; ux /= l; uy /= l; uz /= l;
        float k = sx * ux + sy * uy + sz * uz; sx -= k * ux; sy -= k * uy; sz -= k * uz; l = len(sx, sy, sz);
        if (l < 1e-3f) { sx = uy; sy = -ux; sz = 0; l = len(sx, sy, sz); if (l < 1e-3f) { sx = 0; sy = uz; sz = -uy; l = len(sx, sy, sz); } }
        Props.thing(m, KIT_EMBER, d, x, y, z, ux, uy, uz, sx / l, sy / l, sz / l, scale, from, to, 1, hot, light, gone);
    }
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float ux, float uy, float uz, float sx, float sy, float sz, float scale) { put(m, d, x, y, z, ux, uy, uz, sx, sy, sz, scale, -99, 99, 0, GOLD, 0); }

    /** A tumbling stone. */
    private static void stone(MagicMesh m, Props.Model d, int seed, float turn, float x, float y, float z, float scale, float gone) { float a = seed * 1.7f + turn, b = seed * 2.9f + turn * 0.7f; put(m, d, x, y, z, sin(a) * cos(b), cos(a), sin(a) * sin(b), cos(b), 0.3f, -sin(b), scale, -99, 99, 0, GOLD, gone); }

    /** Where a bird is: its middle (0-2), its left (3-5), its up (6-8), its way (9-11). */
    private static final float[] B = new float[12];
    private static void frame(float x, float y, float z, float fx, float fy, float fz, float roll) {
        float l = Math.max(1e-5f, len(fx, fy, fz)); fx /= l; fy /= l; fz /= l;
        float ax = fz, az = -fx, al = Math.max(1e-4f, len(ax, 0, az)); ax /= al; az /= al;                       // left = up x way
        float ux = fy * az, uy = fz * ax - fx * az, uz = -fy * ax, c = cos(roll), s = sin(roll);
        B[0] = x; B[1] = y; B[2] = z; B[3] = ax * c + ux * s; B[4] = uy * s; B[5] = az * c + uz * s; B[6] = ux * c - ax * s; B[7] = uy * c; B[8] = uz * c - az * s; B[9] = fx; B[10] = fy; B[11] = fz;
    }
    private static float at(int axis, float a, float b, float c) { return B[axis] + B[3 + axis] * a + B[6 + axis] * b + B[9 + axis] * c; }
    private static float way(int axis, float a, float b, float c) { return B[3 + axis] * a + B[6 + axis] * b + B[9 + axis] * c; }
    private static final float[] W = new float[24];
    /** One joint of a wing: root W[o], along the wing W[o+3], ahead W[o+6]. {@code up} lifts it, {@code back} sweeps it. */
    private static void joint(int o, float rx, float ry, float rz, int side, float up, float back) {
        float cu = cos(up) * side, su = sin(up), cb = cos(back), sb = sin(back); W[o] = rx; W[o + 1] = ry; W[o + 2] = rz;
        for (int k = 0; k < 3; k++) { float e = B[3 + k] * cu + B[6 + k] * su; W[o + 3 + k] = e * cb - B[9 + k] * sb; W[o + 6 + k] = e * sb + B[9 + k] * cb; }
    }

    /** One long bent feather of the sheet, hanging behind a bird: root, way, how it waves. u0..v1 = its cell in pixels. */
    private static void streamer(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float length, float half, float t, int seed, float wave, float on, int hot, float turned) {
        float ax = B[3], ay = B[4], az = B[5];
        for (int i = 0; i <= 5; i++) {
            float f = i / 5f, s = wave * length * f * sin(t * 0.5f - f * 3 + seed * 1.6f), u = 0.6f * wave * length * f * cos(t * 0.43f - f * 2.6f + seed), px = x + dx * length * f + ax * s + B[6] * u, py = y + dy * length * f + ay * s + B[7] * u, pz = z + dz * length * f + az * s + B[8] * u;
            float ex = m.eye(0) - px, ey = m.eye(1) - py, ez = m.eye(2) - pz, nx = dy * ez - dz * ey, ny = dz * ex - dx * ez, nz = dx * ey - dy * ex, k = half / Math.max(1e-4f, len(nx, ny, nz)), v = (255.5f - 95 * f) / 256;
            int c = (int) (196 * clamp(on)) << 24 | blend(0xFFFFFFFF, hot, turned) & 0xFFFFFF;
            m.node(px - nx * k, py - ny * k, pz - nz * k, 0.3f / 256, v, c); m.node(px + nx * k, py + ny * k, pz + nz * k, 27.7f / 256, v, c);
        }
        m.net(KIT_EMBER, false, 2);
    }

    /** The small bird of the dart, at the frame B. {@code beat} lifts its wings, {@code open} 0..1 unfolds them. */
    private static void swift(MagicMesh m, float t, int seed, float scale, float beat, float open, float hot) {
        put(m, EmberAModels.DART, B[0], B[1], B[2], B[6], B[7], B[8], B[3], B[4], B[5], scale, -99, 99, hot, GOLD, 0);
        for (int s = 1; s >= -1; s -= 2) {
            joint(0, at(0, 0.09f * s * scale, 0.05f * scale, 0.10f * scale), at(1, 0.09f * s * scale, 0.05f * scale, 0.10f * scale), at(2, 0.09f * s * scale, 0.05f * scale, 0.10f * scale), s, beat, 1.25f * (1 - open) + 0.12f);
            put(m, EmberAModels.DARTWING, W[0], W[1], W[2], W[3], W[4], W[5], W[6], W[7], W[8], scale, -99, 99, hot, GOLD, 0);
        }
        for (int i = -1; i <= 1; i++) { float dx = way(0, 0.22f * i, -0.05f, -1), dy = way(1, 0.22f * i, -0.05f, -1), dz = way(2, 0.22f * i, -0.05f, -1); streamer(m, at(0, 0.03f * i * scale, 0, -0.34f * scale), at(1, 0.03f * i * scale, 0, -0.34f * scale), at(2, 0.03f * i * scale, 0, -0.34f * scale), dx, dy, dz, (1.25f - 0.2f * Math.abs(i)) * scale * (0.3f + 0.7f * open), 0.13f * scale, t, seed + i + 2, 0.09f, 1, GOLD, hot); }
    }

    /** The great phoenix, at the frame B. {@code beat} lifts the wings, {@code fold} 0..1 pulls them in for the dive, {@code hot} turns it to light, {@code gone} burns it away. */
    private static void phoenix(MagicMesh m, float t, float scale, float beat, float fold, float hot, int light, float gone, float fire) {
        put(m, EmberAModels.BIRD, B[0], B[1], B[2], B[6], B[7], B[8], B[3], B[4], B[5], scale, -99, 99, hot, light, gone);
        float nod = 0.62f * fold, cn = cos(nod), sn = sin(nod); put(m, EmberAModels.NECK, at(0, 0, 0.10f * scale, 0.42f * scale), at(1, 0, 0.10f * scale, 0.42f * scale), at(2, 0, 0.10f * scale, 0.42f * scale), B[6] * cn + B[9] * sn, B[7] * cn + B[10] * sn, B[8] * cn + B[11] * sn, B[3], B[4], B[5], scale, -99, 99, hot, light, gone);
        for (int s = 1; s >= -1; s -= 2) {
            float a1 = beat * (1 - 0.55f * fold) + 0.10f, b1 = -0.42f * fold, a2 = beat * 0.45f * (1 - fold) - 0.10f + 0.12f * fold, b2 = 0.10f + 1.28f * fold;
            joint(0, at(0, 0.33f * s * scale, 0.18f * scale, 0.34f * scale), at(1, 0.33f * s * scale, 0.18f * scale, 0.34f * scale), at(2, 0.33f * s * scale, 0.18f * scale, 0.34f * scale), s, a1, b1);
            put(m, EmberAModels.WINGIN, W[0], W[1], W[2], W[3], W[4], W[5], W[6], W[7], W[8], scale, -99, 99, hot, light, gone);
            joint(9, W[0] + (W[3] * 1.18f + W[6] * 0.25f) * scale, W[1] + (W[4] * 1.18f + W[7] * 0.25f) * scale, W[2] + (W[5] * 1.18f + W[8] * 0.25f) * scale, s, a2, b2);
            put(m, EmberAModels.WINGOUT, W[9], W[10], W[11], W[12], W[13], W[14], W[15], W[16], W[17], scale, -99, 99, hot, light, gone);
            if (fire > 0) for (int i = 0; i < 4; i++) {                                                          // fire that streams off the ends of the feathers
                float h = 0.15f + 0.30f * i, back = 1.15f, x = W[9] + (W[12] * h - W[15] * back) * scale, y = W[10] + (W[13] * h - W[16] * back) * scale, z = W[11] + (W[14] * h - W[17] * back) * scale, d = (1.5f - 0.15f * i) * scale;
                tongue(m, true, i % 2, x, y, z, -W[15] * d + W[12] * 0.3f * d, -W[16] * d + W[13] * 0.3f * d + 0.25f * d * (1 - fold), -W[17] * d + W[14] * 0.3f * d, 0, 0, 0, 0.30f * scale, 0.10f, t, i + s, AMBER, ORANGE, fire, 3);
            }
        }
        for (int i = -1; i <= 1; i++) { float dx = way(0, 0.26f * i, -0.10f, -1), dy = way(1, 0.26f * i, -0.10f, -1) - 0.35f * (1 - fold), dz = way(2, 0.26f * i, -0.10f, -1); streamer(m, at(0, 0.08f * i * scale, 0, -0.85f * scale), at(1, 0.08f * i * scale, 0, -0.85f * scale), at(2, 0.08f * i * scale, 0, -0.85f * scale), dx, dy, dz, (3.0f - 0.5f * Math.abs(i)) * scale, 0.27f * scale, t, i + 2, 0.06f, 1 - gone, light, hot); }
    }

    /** Where a mark stands, or the move's own example when there is no game round it. */
    private static float spot(MagicMesh m, float[] own, int i, int axis) { return m.places > 0 ? m.place[i % m.places * 3 + axis] : axis == 1 ? 0 : own[i * 2 + axis / 2]; }

    // ------------------------------------------------------------------ Phoenix Dart
    private static final float[] DARTS = {2.0f, 9f, -2.0f, 10f};
    /** Way of bird k, {@code f} 0..1: out of the palm to its own side and up, then in a curve down on the foe. */
    private static void dartWay(MagicMesh m, int k, float f) {
        float s = k == 0 ? 1 : -1, x0 = 0.42f + 0.55f * s, y0 = 2.0f, z0 = 0.95f, x1 = spot(m, DARTS, k, 0), y1 = spot(m, DARTS, k, 1) + 1.1f, z1 = spot(m, DARTS, k, 2), g = 1 - f, b = 3 * g * g * f, c = 3 * g * f * f, a = g * g * g, d = f * f * f, far = Math.max(1, len(x1 - x0, 0, z1 - z0));
        V[0] = a * x0 + b * (x0 + s * 0.34f * far) + c * (x1 + s * 0.30f * far) + d * x1; V[1] = a * y0 + b * (y0 + 1.6f) + c * (y1 + 1.7f) + d * y1; V[2] = a * z0 + b * (z0 + 0.22f * far) + c * mix(z0, z1, 0.72f) + d * z1;
    }
    private static void dart(MagicMesh m, float t) {
        if (t >= 36) return;
        float px = 0.42f, py = 1.42f, pz = 0.80f, on = span(t, 0.2f, 4, 9.5f, 13);
        // ---- a flame in the open palm; the birds hatch out of it
        for (int i = 0; i < 4; i++) { float a = i * 1.57f + 0.4f; flame(m, i % 2, px + 0.05f * cos(a), py, pz + 0.05f * sin(a), 0.26f * cos(a), 0.62f + 0.28f * on, 0.26f * sin(a), 0.24f * on, t, i, on); }
        if (on > 0) { m.halo(px, py + 0.35f, pz, 0.5f, 1.2f * on, alpha(ORANGE, 0.45f * on)); drift(m, 7, 3, t, px, py, pz, 0.35f, 1.5f, on); }
        for (int k = 0; k < 2; k++) {
            float s = k == 0 ? 1 : -1, born = smooth((t - 2.5f - 0.6f * k) / 4), go = clamp((t - 9 - 0.3f * k) / (5 - 0.3f * k)), f = 0.25f * go + 0.75f * go * go;
            if (born > 0 && t < 14) {
                dartWay(m, k, Math.min(1, f + 0.03f)); float ax = V[0], ay = V[1], az = V[2]; dartWay(m, k, f); float x = V[0], y = V[1], z = V[2], turn = smooth((t - 8) / 2.2f), l = Math.max(1e-4f, len(ax - x, ay - y, az - z));
                x = mix(px, x, born); y = mix(py + 0.25f, y + (1 - turn) * 0.06f * sin(t * 0.9f + k * 2), born); z = mix(pz, z, born);
                frame(x, y, z, mix(-0.55f * s, (ax - x) / l, turn), mix(0.25f, (ay - y) / l, turn), mix(1, (az - z) / l, turn), -0.75f * s * turn * (1 - f));
                float beat = go > 0 ? 0.30f + 0.62f * sin(t * 1.9f) : 0.35f + 0.75f * sin(t * 1.25f + k), size = 0.95f * (0.15f + 0.85f * born) * (1 + 0.45f * go);
                swift(m, t, k * 5, size, beat * born, born, 0.65f * (1 - born));
                if (go > 0) for (int q = 0; q < 2; q++) {                                                        // the fire it leaves in the air along its way
                    for (int i = 0; i <= 9; i++) { float g = Math.max(0, f - (0.045f + 0.012f * q) * i - 0.03f); dartWay(m, k, g); float w = 0.10f * i * (1 - 0.05f * i) * 0.35f; m.point(V[0] + w * sin(i * 1.1f - t + q * 3), V[1] + w * cos(i * 0.9f - t * 0.8f + q * 2), V[2], (0.30f - 0.10f * q) * (1 - i / 10f) + 0.02f, alpha(blend(q == 0 ? ORANGE : GOLD, q == 0 ? DEEP : ORANGE, i / 8f), (i == 0 ? 0.4f : 0.85f) * (1 - i / 10f))); }
                    m.ribbon(FLAME, q == 1, 1.6f, t * 0.16f + q * 0.4f);
                }
            }
            float e = t - 14, x = spot(m, DARTS, k, 0), y = spot(m, DARTS, k, 1) + 1.1f, z = spot(m, DARTS, k, 2);
            if (e > 0) {                                                                                             // it bursts into feathers of fire: a fan of long flames all round, every one a feather, and real ones that float down
                float out = ease(e / 4), left = 1 - smooth((e - 4) / 9);
                if (e < 5) m.light(x, y, z, 1.7f, ORANGE, 0.8f * (1 - e / 5));
                if (left > 0) for (int i = 0; i < 11; i++) { float v = 0.94f - 1.75f * (i + 0.5f) / 11, a = i * 2.4f + k, c = (float) Math.sqrt(1 - v * v), l = (1.45f + 0.75f * rnd(i, 11 + k)) * out; flame(m, i % 2, x + cos(a) * c * 0.2f, y + v * 0.2f, z + sin(a) * c * 0.2f, cos(a) * c * l, v * l + 0.35f * e / 9, sin(a) * c * l, 0.40f * (0.6f + 0.4f * out), t, i + k, left); }
                sparks(m, m.some(9, 5), 4 + k, x, y, z, 2.2f, 1.1f, e / 12);
                for (int i = 0; i < 7; i++) {
                    float g = clamp(e / (15 + 6 * rnd(i, 21))), a = i * 0.9f + k, r = 0.4f + 1.5f * ease(g * 1.6f) * (0.6f + 0.4f * rnd(i, 22)), w = t * 0.24f + i * 2, fy = y + 0.9f * sin(PI * clamp(g * 1.5f)) * (0.4f + rnd(i, 23)) - 1.25f * g * g; if (g >= 1) continue;
                    put(m, EmberAModels.PLUME, x + cos(a) * r + 0.2f * sin(w), fy, z + sin(a) * r, cos(a + 0.4f * sin(w)), 0.5f * cos(w), sin(a), sin(w), 1, cos(w), 0.19f * (1 - 0.2f * g), -99, 99, 0.7f * (1 - g), GOLD, smooth((g - 0.6f) / 0.4f));
                }
                flame(m, STAND, x, y - 1.1f, z, 0, 1.5f * span(e, 1, 5, 12, 21), 0, 0.55f, t, k, span(e, 1, 4, 12, 21));      // it burns on
                smoke(m, k, t, clamp((e - 5) / 16), x, y + 0.4f, z, 1.7f, 0.5f, SMOKY, 0.6f);
            }
        }
    }

    // ------------------------------------------------------------------ Crown Flare
    /** The crown grows round her brow, seven spikes of fire tall, comes down over her shoulders, and every spike lashes out over the ground like a petal. */
    private static void crown(MagicMesh m, float t) {
        if (t >= 44) return;
        float grow = ease(t / 6), tall = smooth((t - 3) / 7), down = smooth((t - 10.5f) / 3.5f), hit = t - 14.2f, lash = ease(hit / 4.5f), size = (0.72f + 0.55f * tall) * grow + 0.75f * down, y = 2.02f + 0.10f * tall - 0.78f * down - 0.95f * lash, turn = 0.04f * t, gone = smooth((t - 25) / 12), quake = 0.02f * smooth((t - 6) / 4) * (1 - down) * sin(t * 2.6f);
        if (hit < 0) m.halo(0, y + 0.5f, 0, 0.9f, 1.4f + 0.9f * tall, alpha(ORANGE, 0.40f * grow));
        put(m, EmberAModels.CROWN, quake, y, 0, 0, 1, 0, cos(turn), 0, -sin(turn), size * (1 + 0.55f * lash), -99, 99, 0.25f * smooth((t - 8) / 5) * (1 - lash), GOLD, smooth((hit - 0.4f) / 3));
        for (int i = 0; i < 7; i++) {
            float a = TAU * i / 7 + PI / 2 - turn, c = cos(a), s = sin(a), late = 0.12f * (i * 3 % 7), k = clamp((hit - late) / 3.6f), o = ease(k), r = 0.50f * size, up = 0.10f * size;
            float lean = 0.08f + 0.10f * sin(t * 0.7f + i) * tall - 0.30f * smooth((t - 12.4f) / 1.8f) * (1 - clamp(hit * 2)) + 1.42f * o, high = (0.35f + 1.05f * tall * (i % 2 == 0 ? 1.12f : 0.92f)) * grow + 1.6f * o, x = c * (r + 2.6f * o), z = s * (r + 2.6f * o), yy = y + up + 0.55f * sin(PI * k) + (0.22f - y - up) * o * o;
            put(m, EmberAModels.SPIKE, x + quake, yy, z, c * sin(lean), cos(lean), s * sin(lean), s, 0, -c, high, -99, 99, 0.25f * tall + 0.35f * o, GOLD, gone);
            float on = smooth((t - 4) / 5) * (1 - 0.6f * down) * (1 - clamp(hit)); if (on > 0) tongue(m, true, i % 2, x, yy + 0.25f * high, z, c * 0.25f, 0.95f * high, s * 0.25f, 0, 0, 0, 0.20f * high, 0.10f, t, i, GOLD, ORANGE, 0.62f * on, 3);
            if (hit <= late) continue;
            // ---- the petal: one long feather of fire down the middle, two that part from it, and flames that stand up along it
            float left = 1 - smooth((hit - 9 - 0.6f * (i % 3)) / 13), run = 5.3f * o, wx = -s, wz = c;
            m.sign(SOFT, false, c * 3.3f, 0.03f, s * 3.3f, 0, 1, 0, 2.2f * o, 0, alpha(CHAR, 0.62f * left));
            for (int q = -1; q <= 1; q++) flame(m, q == 0 ? FEATHER : PLUME, c * 1.0f, 0.22f, s * 1.0f, c * run * (1 - 0.13f * Math.abs(q)) + wx * q * 0.6f, 0.25f, s * run * (1 - 0.13f * Math.abs(q)) + wz * q * 0.6f, wx * q * 0.75f, 0.35f, wz * q * 0.75f, 0.62f - 0.12f * Math.abs(q), 0.035f, t, i * 3 + q + 1, left, q == 0 ? 0.50f : 0);
            for (int q = 0; q < 3; q++) { float d = 2.0f + 1.55f * q, g = clamp((run - d + 0.6f) * 1.2f) * (1 - smooth((hit - 13 - 2 * q - i % 3) / 11)), b = 0.35f * (q % 2 == 0 ? 1 : -1); if (g > 0) flame(m, STAND, c * d + wx * b, 0, s * d + wz * b, c * 0.45f, (1.55f + 0.5f * rnd(i * 3 + q, 5)) * g, s * 0.45f, 0.48f, t, i + q * 2, g); }
        }
        if (hit > 0 && hit < 6) { m.light(0, 0.9f, 0, 1.6f, ORANGE, 0.7f * (1 - hit / 6)); }
        sparks(m, m.some(22, 10), 7, 0, 0.6f, 0, 6.2f, 2.0f, hit / 15);
        if (hit > 8) for (int i = 0; i < 7; i++) { float a = i * 0.9f; smoke(m, i, t, clamp((hit - 8 - 0.8f * i) / 17), cos(a) * 3.4f, 0.3f, sin(a) * 3.4f, 2.0f, 0.55f, SMOKY, 0.55f); }
    }

    // ------------------------------------------------------------------ Pyre Lance
    private static void lance(MagicMesh m, float t) {
        if (t >= 46) return;
        final float L = 4.6f, S = 1.5f, Y = 1.42f, REACH = 20.5f; float made = smooth((t - 1.2f) / 10.3f), back = 0.75f * smooth((t - 11) / 3), go = clamp((t - 14.4f) / 4.6f), fly = go * go * (3 - 2 * go) * 0.35f + go * 0.65f, butt = 1.0f - back + (REACH - L * S - 0.4f - 1.0f + back) * fly, gone = smooth((t - 19.2f) / 5), roll = 0.62f + 0.05f * sin(t * 0.4f) + 2.6f * go, shake = 0.015f * smooth((t - 8) / 5) * (1 - go) * sin(t * 3.1f), cr = cos(roll), sr = sin(roll);
        float edge = butt + S * L * (1 - made), X = 0.32f * (1 - smooth(go * 1.5f));
        // ---- forged from its point back to the butt: a stream of melted light runs out of her hand to the hot end, which moves towards her
        if (t < 24 && made > 0) {
            float hot = t < 14 ? 0.55f * (1 - smooth((t - 8) / 5)) : 0.30f * go;
            put(m, EmberAModels.LANCE, X + shake, Y + shake, butt, 0, 0, 1, cr, sr, 0, S, L * (1 - made), 99, hot, AMBER, 0);
            if (gone > 0) m.light(X, Y, butt + 2.6f * S, 1.9f, ORANGE, gone < 1 ? 0.6f * (1 - gone) : 0);
        }
        float on = smooth(t / 2.5f) * (1 - smooth((t - 10.8f) / 1.8f));
        if (on > 0) {
            for (int k = 0; k < 3; k++) { for (int i = 0; i <= 9; i++) { float f = i / 9f, w = sin(PI * f) * 0.30f; m.point(0.36f * (1 - f) + X * f + w * sin(f * 5 - t * 0.55f + k * 2.1f), 1.45f + (Y - 1.45f) * f + w * cos(f * 4 - t * 0.5f + k * 2.1f) - 0.10f * sin(PI * f), 0.72f + (edge - 0.72f) * f, 0.055f + 0.10f * f * (k == 0 ? 1.5f : 0.8f), alpha(blend(k == 0 ? AMBER : ORANGE, k == 0 ? GOLD : AMBER, f), on * (0.35f + 0.5f * f))); } m.ribbon(k == 0 ? RIBBON : FLAME, k != 0, 1.3f, -t * 0.12f); }
            m.light(X, Y, edge, 0.62f + 0.08f * sin(t * 1.9f), ORANGE, 0.75f * on);
            for (int i = 0; i < 6; i++) { float a = i * 1.05f + 0.3f * t, c = cos(a), s = sin(a); flame(m, i % 2, X + c * 0.05f, Y + s * 0.05f, edge, c * 0.75f, s * 0.75f + 0.25f, 0.80f, 0.27f, t, i, on); }                  // the fire of the forge licks forward over the new metal
            for (int i = 0; i < m.some(9, 5); i++) { float f = frac(t * 0.09f + rnd(i, 31)), a = i * 2.4f; m.streak(LICK, true, X + cos(a) * 0.5f * f, Math.max(0.05f, Y + 0.35f * f * (1 + sin(a)) - 1.5f * f * f), edge + 0.3f * sin(a * 2) * f, 0.05f * cos(a), -0.22f * f, 0, 0.05f, alpha(ORANGE, on * (1 - f)), alpha(CREAM, on * (1 - f))); }
        }
        if (t > 9 && t < 15) { float h = span(t, 9, 12.5f, 14, 15); for (int i = 0; i < 4; i++) { float s = i < 2 ? 1 : -1; tongue(m, true, i % 2, X + s * cr * 0.8f, Y + s * sr * 0.8f, butt + 1.75f * S, s * cr * 1.0f, s * sr * 1.0f + 0.3f, -1.2f - 0.4f * (i % 2), 0, 0.3f, 0, 0.32f, 0.08f, t, i, GOLD, ORANGE, 0.65f * h, 3); } }      // its wings catch fire
        // ---- it shoots: long feathers of fire stream off it
        if (go > 0 && t < 25) { float left = 1 - gone, tail = Math.min(7, butt - 0.6f); for (int i = 0; i < 8; i++) { float a = i * 0.785f + t * 0.2f, c = cos(a), s = sin(a); flame(m, i % 2, X + c * 0.16f, Y + s * 0.16f, butt + 2.4f * S, c * 0.95f, s * 0.95f, -(0.55f + 0.45f * rnd(i, 41)) * tail - 0.8f, 0.46f, t, i, left); }
            for (int i = 0; i <= 8; i++) { float f = i / 8f; m.point(X, Y, butt + 4.2f * S - f * (tail + 3.6f * S), 0.22f + 0.28f * f, alpha(blend(CREAM, ORANGE, f), left * (i == 0 ? 0.2f : 0.8f) * (1 - 0.8f * f))); } m.ribbon(STREAK, true, 1.5f, t * 0.3f); }
        // ---- the furrow: broken ground on both sides of a glowing split, with standing flames
        float front = Math.min(REACH, butt + 3.2f * S), heat = 1 - smooth((t - 27) / 16);
        if (go > 0) {
            for (int q = 0; q < 2; q++) { for (int i = 0; i <= 14; i++) { float z = 1.2f + (front - 1.2f) * i / 14f, w = (q == 0 ? 0.70f : 0.30f) * (0.75f + 0.25f * sin(z * 2.3f)) * smooth(i / 1.5f) * smooth((14 - i) / 1.5f + 0.1f), x = 0.10f * sin(z * 1.7f); int c = q == 0 ? alpha(CHAR, 0.92f * (1 - smooth((t - 36) / 9))) : alpha(blend(AMBER, DEEP, 1 - heat), 0.72f * heat); m.node(x - w, 0.035f + 0.02f * q, z, 0.15f, z * 0.22f, c); m.node(x + w, 0.035f + 0.02f * q, z, 0.85f, z * 0.22f, c); } m.net(q == 0 ? RIBBON : FLAME, q == 1, 2); }
            for (int i = 0; i < 18; i++) {
                float z = 1.7f + i * 1.05f, age = t - 14.4f - 4.6f * clamp((z - 3) / 17); if (z > front || age <= 0) continue; float s = i % 2 == 0 ? 1 : -1, up = Math.min(1, age / 2.2f), sink = smooth((t - 36 - 3 * rnd(i, 44)) / 6), jump = 0.5f * sin(PI * clamp(age / 5));
                stone(m, i % 3 == 0 ? EmberAModels.RUBBLE2 : EmberAModels.RUBBLE1, i, 0.6f * (1 - up), s * (0.55f + 0.25f * up * rnd(i, 45)), 0.06f + jump - 0.35f * sink, z + 0.7f * rnd(i, 46), 0.85f + 0.55f * rnd(i, 47), 0);
                if (i % 2 == 0) { float h = span(age, 0.5f, 4, 17 + 5 * rnd(i, 48), 25); if (h > 0) flame(m, i % 6 == 0 ? STAND : i % 6 / 4, 0.30f * s * rnd(i, 43), 0, z + 0.9f * rnd(i, 42), 0.15f * s, (1.35f + 0.85f * rnd(i, 49)) * h, 0.10f, 0.52f, t, i / 2, h); }
            }
            sparks(m, m.some(14, 8), 12, 0, Y, Math.min(REACH, butt + 4 * S), 2.6f, 1.4f, (t - 18.5f) / 11);
            for (int i = 0; i < 6; i++) smoke(m, i, t, clamp((t - 24 - i) / 18), 0.2f, 0.3f, 3 + 3 * i, 1.8f, 0.55f, SMOKY, 0.55f);
        }
    }

    // ------------------------------------------------------------------ Meteor Rain
    private static final Props.Model[] METEOR = {EmberAModels.METEOR2, EmberAModels.METEOR3, EmberAModels.METEOR1, EmberAModels.METEOR6, EmberAModels.METEOR5, EmberAModels.METEOR4, EmberAModels.METEOR7};
    /** Where they strike round the spot, and how big they are. The last one, the biggest, takes the middle. */
    private static final float[] STRIKE = {-3.6f, -2.2f, 1.25f, 3.9f, 1.2f, 1.35f, 0.8f, -4.9f, 1.2f, -5.2f, 2.4f, 1.3f, 2.4f, 5.2f, 1.45f, 5.6f, -3.0f, 1.25f, 0f, 0.2f, 2.0f};
    private static void meteors(MagicMesh m, float t) {
        if (t >= 70) return;
        final float Z = 8; m.hold(Z);
        for (int i = 0; i < 7; i++) {
            float x = STRIKE[i * 3], z = Z + STRIKE[i * 3 + 1], size = STRIKE[i * 3 + 2], hit = 24 + 4 * i, wake = 0.8f + 0.9f * i, f = clamp((t - hit + 11) / 11), e = t - hit; f = 0.35f * f + 0.65f * f * f;
            final float sx = -6.5f, sy = 10.5f, sz = 9.5f;                                                                   // all of them come from the same corner of the sky
            if (e < 0) {
                float born = smooth((t - wake) / 5), g = 1 - f, px = x + sx * g, py = size * 0.45f + sy * g + 0.25f * sin(t * 0.15f + i) * (f <= 0 ? 1 : 0), pz = z + sz * g; if (born <= 0) continue;
                float l = len(sx, sy, sz), dx = sx / l, dy = sy / l, dz = sz / l, fire = smooth(f * 5);
                if (f > 0.02f) m.halo(px, py, pz, 1.2f, size * 1.7f, alpha(ORANGE, 0.45f * fire)); else m.halo(px, py, pz, 1.0f, size * 1.5f * born, alpha(RED, 0.5f * born));
                stone(m, METEOR[i], i, 0.05f * t + 1.9f * f, px, py, pz, size * (0.3f + 0.7f * born), 0);
                if (f > 0) {                                                                                                          // a long mane of feathered fire, and smoke behind it
                    float far = size * (1.4f + 3.6f * smooth(f * 2.5f));
                    for (int q = 0; q < 6; q++) { float a = q * 1.047f + i, c = cos(a), s = sin(a), ax = dy * c, ay = -dx * c + dz * s, az = -dy * s, r = 0.55f * size; flame(m, q % 2, px + ax * r - dx * size * 0.35f, py + ay * r - dy * size * 0.35f, pz + az * r - dz * size * 0.35f, dx * far * (0.75f + 0.4f * rnd(q, i)) + ax * 0.15f, dy * far * (0.75f + 0.4f * rnd(q, i)) + ay * 0.15f, dz * far * (0.75f + 0.4f * rnd(q, i)) + az * 0.15f, 0.62f * size, t * 1.4f, q + i, fire); }
                    for (int q = 0; q < 3; q++) { float b = far * (0.55f + 0.5f * q), w = 5.5f + 1.5f * q, on = 0.85f * fire * smooth((f - 0.12f * q) * 4); tongue(m, false, WISP, px + dx * b, py + dy * b, pz + dz * b, dx * w, dy * w, dz * w, 0.5f * sin(q * 2 + i), 0.6f, 0.4f * cos(q * 2 + i), size * (0.95f + 0.25f * q), 0.05f, t * 0.4f, q + i, 0xFF8A5A4A, 0xFF5E5254, on, 4); }
                }
                if (t > hit - 9) { float w = smooth((t - hit + 9) / 9); m.sign(SOFT, false, x, 0.03f, z, 0, 1, 0, size * (0.8f + 0.9f * w), 0, alpha(CHAR, 0.75f * w)); }                                  // its shadow, growing
                continue;
            }
            float open = ease(e / 2.5f), cool = smooth((e - 8) / 14), sink = smooth((t - 60 - 0.5f * i) / 6.5f);
            if (sink < 1) {
                m.sign(SOFT, false, x, 0.04f, z, 0, 1, 0, size * 2.3f, 0, alpha(CHAR, 0.95f * (1 - sink)));
                put(m, EmberAModels.CRATER, x, -0.16f * size - 0.9f * size * sink, z, 0, 1, 0, cos(i * 1.3f), 0, sin(i * 1.3f), size * (0.55f + 0.55f * open), -99, 99, 0.35f * (1 - smooth(e / 6)), AMBER, 0);
                stone(m, METEOR[i], i, 0.05f * hit + 1.9f, x, 0.10f * size - 1.2f * size * sink, z, size * 0.80f, 0);                                                      // it lies in its crater and cools
            }
            if (e < 13) {
                float left = 1 - smooth((e - 3) / 9); if (e < 4) m.light(x, 0.8f, z, size * 1.3f, ORANGE, 0.5f * (1 - e / 4));
                for (int q = 0; q < 6; q++) { float a = q * 1.047f + i * 0.7f, c = cos(a), s = sin(a), h = size * (1.5f + 0.8f * rnd(q, 50 + i)) * ease((e + 0.7f) / 3); flame(m, q % 2, x + c * 0.6f * size, 0.1f, z + s * 0.6f * size, c * h * 0.75f, h, s * h * 0.75f, c * h * 0.35f, -h * 0.25f, s * h * 0.35f, 0.42f * size, 0.06f, t, q + i, left); }
            }
            if (e < 11) for (int q = 0; q < (i == 6 ? 6 : 4); q++) { float g = e / 11, a = q * (i == 6 ? 1.05f : 1.57f) + i + 0.5f, r = size * (0.7f + 2.6f * ease(g * 1.1f) * (0.6f + 0.4f * rnd(q, 60 + i))), y = size * (2.0f + 1.2f * rnd(q, 61 + i)) * 4 * g * (1 - g); stone(m, q % 2 == 0 ? EmberAModels.RUBBLE1 : EmberAModels.RUBBLE2, q + i, e * 0.35f, x + cos(a) * r, y + 0.05f, z + sin(a) * r, 0.9f + 0.7f * size * rnd(q, 62), 0); }
            else { float h = span(e, 8, 12, 60 - hit - 4, 67 - hit); if (h > 0) flame(m, STAND, x, 0.35f * size, z, 0, 1.15f * size * h, 0, 0.5f * size, t, i, h * 0.95f); }
            smoke(m, i, t, clamp((e - 1) / 20), x, 0.6f, z, 2.6f * size, 0.95f * size, blend(DUST, SMOKY, 0.5f), 0.8f); smoke(m, i + 3, t, clamp((e - 5) / 20), x + 0.4f, 0.6f, z, 2.2f * size, 0.75f * size, SMOKY, 0.7f);
        }
        m.hold(-1);
    }

    // ------------------------------------------------------------------ Phoenix Dive (it hangs on the caster, who flies along: the target lies {@link #AHEAD} of her when she lands)
    private static final float AHEAD = 7;
    private static void diveWay(float f) { float g = 1 - f, y0 = 4.1f, z0 = -1.6f; V[0] = 0; V[1] = g * g * y0 + 2 * g * f * 4.9f + f * f * 1.15f; V[2] = g * g * z0 + 2 * g * f * 0.9f + f * f * AHEAD; }
    private static void dive(MagicMesh m, float t) {
        if (t >= 52) return;
        float up = ease(t / 9), fold = smooth((t - 10.5f) / 3.3f), go = clamp((t - 13.2f) / 5.6f), f = go * go, e = t - 18.8f;
        // ---- it rises out of a fire behind her, wings wide
        float nest = span(t, 0, 3, 9, 15);
        if (nest > 0) for (int i = 0; i < 8; i++) { float x = (i - 3.5f) * 0.52f, a = i * 1.3f; flame(m, i % 3, x, 0, -1.7f + 0.3f * sin(a), 0.14f * (i - 3.5f), (1.6f + 1.5f * sin(PI * (i + 0.5f) / 8)) * nest, -0.2f, 0.55f, t, i, nest); }
        float beat = t < 11 ? 0.52f + 0.42f * sin(t * 0.62f - 1.2f) : 0.35f;
        if (e < 0) {
            diveWay(f); float x = V[0], y = V[1], z = V[2]; diveWay(Math.min(1, f + 0.04f)); float dy = V[1] - y, dz = V[2] - z, turn = smooth((t - 11.5f) / 3);
            frame(x, mix(1.0f, y, up), z, 0, mix(0.12f, dy, turn), mix(1, dz, turn), 0);
            m.halo(B[0], B[1], B[2], 1.5f, 2.6f * up, alpha(ORANGE, 0.42f * up));
            phoenix(m, t, 0.10f + 1.40f * up, beat, fold, 0.45f * (1 - smooth(t / 7)) + 0.30f * go, GOLD, 0, 0.62f * smooth((t - 3) / 4));
            if (go > 0) {                                                                                                  // the stoop: long feathers of fire lie back along its way
                for (int i = 0; i < 9; i++) { float a = i * 0.698f + 0.3f, l = 1.4f + (3.2f + 1.6f * rnd(i, 71)) * smooth(go * 1.6f), c = cos(a) * 0.55f, s = sin(a) * 0.40f; flame(m, i % 2, at(0, c, s, -0.5f), at(1, c, s, -0.5f), at(2, c, s, -0.5f), way(0, c * 1.3f, s * 1.1f, -l), way(1, c * 1.3f, s * 1.1f, -l), way(2, c * 1.3f, s * 1.1f, -l), 0.46f, t * 1.3f, i, 0.95f * smooth(go * 3)); }
                for (int k = -1; k <= 1; k += 2) { for (int i = 0; i <= 9; i++) { diveWay(Math.max(0, f - 0.075f * i)); float w = i / 9f; m.point(k * (0.9f + 0.7f * w), V[1] + 0.2f + 0.10f * sin(i - t), V[2] - 0.8f, 0.16f + 0.24f * w, alpha(blend(GOLD, RED, w), (i == 0 ? 0.1f : 0.8f) * (1 - w) * go)); } m.ribbon(FLAME, true, 1.4f, t * 0.2f); }
            }
            return;
        }
        // ---- it opens its wings in the blow: the detonation IS a pair of wings, two storeys of feathers of fire with the bird of light between them
        float open = ease((e + 0.4f) / 4), left = 1 - smooth((e - 10) / 14), Z = AHEAD; scorch(m, 0, Z, 4.2f * open, 0.7f * (1 - smooth((e - 21) / 11)));
        if (e < 5) m.light(0, 1.4f, Z, 2.3f, ORANGE, 0.7f * (1 - e / 5));
        if (e < 13) { frame(0, 1.25f + 1.9f * ease(e / 10), Z, 0, 0.55f, 0.85f, 0); phoenix(m, t, 1.5f + 0.35f * open, 0.35f + 0.55f * open, 0.9f * (1 - ease(e / 2.2f)), 0.25f + 0.65f * smooth((e - 1) / 8), CREAM, smooth((e - 3.5f) / 8), 0); }
        for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 9; i++) {
            float h = i / 8f, late = clamp((e + 0.4f - 0.15f * i) / 4), o = ease(late); if (late <= 0) continue;
            float ax = s * (0.35f + 2.35f * h) * open, ay = 0.7f + (1.0f + 1.5f * h - 0.5f * h * h) * open, az = Z - 0.95f * h * h * open, a = 0.12f + 1.42f * h - 0.32f * (1 - open) , l = (1.75f + 1.75f * sin(0.5f + h * 1.9f)) * o, bx = s * sin(a) * l, by = cos(a) * l * 1.05f, bz = -0.55f * l * h;       // from the shoulder up and out to the side: the inner ones stand, the outer ones lie flat
            flame(m, i % 2, ax, ay, az, bx, by, bz, s * 0.10f * l, -0.30f * l * h, 0, 0.50f + 0.05f * i, 0.05f, t, i, left);
            if (i % 2 == 0) flame(m, (i / 2) % 2, ax * 0.8f, ay - 0.35f, az + 0.35f, bx * 0.62f, by * 0.30f - 0.9f * h, 0.5f * o + bz, 0.44f, t, i + 3, left);
        }
        for (int i = 0; i < 8; i++) { float a = PI * (i + 0.5f) / 8 + (i % 2) * PI, r = 0.8f, d = 3.0f * ease(e / 5); flame(m, i % 2, cos(a) * r, 0.2f, Z + sin(a) * r, cos(a) * d, 0.35f, sin(a) * d, 0.5f, t, i, 1 - smooth((e - 4) / 10)); }
        sparks(m, m.some(20, 10), 13, 0, 1.0f, Z, 4.4f, 3.2f, e / 16);
        for (int i = 0; i < 9; i++) { float g = clamp((e - 1) / (17 + 9 * rnd(i, 75))), a = i * 2.4f, r = 1.0f + 3.0f * ease(g * 1.5f) * (0.5f + 0.5f * rnd(i, 76)), w = t * 0.2f + i; if (g <= 0 || g >= 1) continue; put(m, EmberAModels.STUB, cos(a) * r, 0.1f + (2.6f + 1.4f * rnd(i, 77)) * (1 - g * g), Z + sin(a) * r, cos(a) + 0.5f * sin(w), 0.4f * cos(w), sin(a), sin(w), 1, cos(w), 0.27f, -99, 99, 0.5f * (1 - g), GOLD, smooth((g - 0.65f) / 0.35f)); }
        for (int i = 0; i < 5; i++) { float a = i * 1.26f, h = span(e, 4, 9, 19 + i, 29); flame(m, STAND, cos(a) * 2.0f, 0, Z + sin(a) * 2.0f, 0, (1.2f + 0.5f * rnd(i, 78)) * h, 0, 0.5f, t, i, h); smoke(m, i, t, clamp((e - 9 - i) / 17), cos(a) * 1.6f, 0.8f, Z + sin(a) * 1.6f, 2.4f, 0.75f, SMOKY, 0.6f); }
    }

    // ------------------------------------------------------------------ Flame Wall
    private static void wall(MagicMesh m, float t) {
        if (t >= 62) return;
        final float Z = 8; m.hold(Z);
        float fire = smooth((t - 10) / 4), fall = smooth((t - 44) / 9), down = smooth((t - 51) / 9);
        // ---- cracks and dust where they will come up, then columns and baskets push out of the ground, the middle one first
        for (int q = 0; q < 2; q++) { for (int i = 0; i <= 8; i++) { float x = -5.2f + 10.4f * i / 8f, w = (q == 0 ? 0.75f : 0.24f) * smooth(t / 5) * smooth(i + 0.15f) * smooth(8.15f - i) * (1 - down), z = Z + 0.12f * sin(x * 2.1f); int c = q == 0 ? alpha(CHAR, 0.9f * (1 - down)) : alpha(blend(ORANGE, DEEP, fall), 0.75f * smooth(t / 3) * (1 - fall)); m.node(x, 0.035f + 0.02f * q, z - w, 0.15f, x * 0.23f, c); m.node(x, 0.035f + 0.02f * q, z + w, 0.85f, x * 0.23f, c); } m.net(q == 0 ? RIBBON : FLAME, q == 1, 2); }
        for (int i = 0; i < 7; i++) {
            float x = (i - 3) * 1.62f, late = 0.9f * Math.abs(i - 3), k = ease((t - 1.6f - late) / 6.4f), quake = 0.03f * sin(t * 2.7f + i) * (1 - k); boolean post = i % 2 == 0;
            if (t < 1.6f + late) continue; float high = post ? i == 2 || i == 4 ? 3.42f : 2.6f : 1.95f, scale = post ? 1.12f : 1.15f, sinkY = -high * scale * (1 - k) - (high * scale + 0.2f) * down, z = Z + (post ? 0 : 0.42f * (i == 1 ? 1 : -1));
            if (down < 1) put(m, post ? i == 2 || i == 4 ? EmberAModels.COLUMN : EmberAModels.BROKEN : EmberAModels.BASKET, x + quake, sinkY, z, post ? 0.03f * (i - 3) : 0, 1, 0, cos(i * 0.9f), 0, sin(i * 0.9f), scale, -sinkY / scale - 0.05f, 99, 0, GOLD, 0);
            for (int q = 0; q < 1; q++) { float a = i * 2.4f; smoke(m, q + i, t, clamp((t - 1.6f - late - 0.6f * q) / 10), x + 0.5f * cos(a), 0, Z + 0.5f * sin(a), 0.8f, 0.55f, DUST, 0.75f); }
            if (k < 1) for (int q = 0; q < 1; q++) { float g = clamp((t - 1.6f - late) / 7), a = q * 3.1f + i * 1.3f; stone(m, EmberAModels.RUBBLE2, i + q, t * 0.3f, x + cos(a) * (0.4f + 0.8f * g), 1.3f * 4 * g * (1 - g), z + sin(a) * (0.4f + 0.8f * g), 0.7f, 0); }
            float burn = smooth((t - 8.5f - 0.5f * late) / 3) * (1 - smooth((t - 47 - late) / 8)), top = sinkY + high * scale;
            if (burn > 0) { if (post) flame(m, STAND, x, top - 0.12f, z, 0.12f * sin(t * 0.2f + i), (1.25f + 0.2f * sin(t * 0.5f + i)) * burn, 0, 0.46f, t, i, burn); else for (int q = 0; q < 2; q++) flame(m, q, x + 0.16f * (q * 2 - 1), top - 0.4f, z, 0.2f * (q * 2 - 1), (1.7f - 0.3f * q) * burn, 0, 0, 0, 0, 0.42f, 0.10f, t, i + q, burn, q == 0 ? 0.54f : 0); }
        }
        // ---- the curtains: four sheets of fire hang from the heads of the columns in deep folds and swing in the wind; every one is a body with a bright lining behind it
        if (fire > 0 && fall < 1) for (int s = 0; s < 3; s++) {
            float x0 = -4.86f + 3.24f * s, x1 = x0 + 3.24f, h0 = s == 0 ? 2.75f : 3.62f, h1 = s == 2 ? 2.75f : 3.62f;
            for (int layer = 0; layer < 2; layer++) {
                int rows = layer == 0 ? 4 : 2; for (int r = 0; r <= rows; r++) for (int c = 0; c <= 8; c++) {
                    float u = c / 8f, v = r / (float) rows, hang = mix(h0, h1, u) - 0.75f * 4 * u * (1 - u), drop = v * fire, wind = sin(t * 0.22f + s * 1.3f + u * 2 - v * 1.6f), foldZ = 0.20f * sin(u * 4 * PI + s + 0.5f * wind) * (0.3f + 0.7f * v), y = Math.max(0.04f, hang * (1 - drop)), z = Z + (layer == 0 ? 0.14f : -0.14f) + foldZ + 0.55f * v * v * wind, x = mix(x0, x1, u) + 0.12f * sin(u * 4 * PI) * v;
                    float burn = clamp((1 - fall * 1.5f - 0.5f * fall * (1 - v) + 0.25f * sin(u * 9 + s))), ragged = v > 0.85f ? 0.72f : 1; if (fall <= 0) burn = 1;
                    m.node(x, y, z, u * 1.5f + s * 0.31f + layer * 0.4f, v * 0.9f - t * 0.045f, layer == 0 ? alpha(blend(blend(AMBER, ORANGE, v * 2.6f), RED, (v - 0.3f) * 1.4f), (0.80f + 0.04f * sin(u * 12)) * burn * ragged) : alpha(blend(AMBER, RED, v * 1.6f), 0.24f * burn * ragged));
                }
                m.net(FLAME, layer == 1, 9);
            }
            for (int q = 0; q < 3; q++) { float u = (q + 0.5f) / 3, y = mix(h0, h1, u) - 3.0f * u * (1 - u) - 0.25f, x = mix(x0, x1, u), g = fire * (1 - fall); flame(m, q % 2, x, y, Z, 0.1f * sin(t * 0.2f + q), (1.05f + 0.55f * rnd(q + 6 * s, 81)) * g, 0.1f, 0, 0, 0, 0.66f, 0.10f, t, q + s, g, 0); }       // it burns upward off the hem it hangs from
            for (int q = 0; q < 2; q++) { float u = (q + 0.5f) / 2, g = smooth((t - 13) / 3) * (1 - fall); flame(m, STAND, mix(x0, x1, u), 0, Z + 0.35f * (q % 2 == 0 ? 1 : -1), 0, (1.1f + 0.5f * rnd(q + s * 4, 82)) * g, 0, 0.5f, t, q + s, g); }
        }
        drift(m, m.some(12, 8), 9, t, 0, 0.5f, Z, 4.6f, 4.8f, fire * (1 - fall));
        if (fire > 0) for (int i = 0; i < 5; i++) { float f = frac(t * 0.045f + i * 0.2f); smoke(m, i, t, f, (i - 2) * 2.0f, 3.6f, Z, 2.2f, 0.8f, SMOKY, 0.45f * fire * (1 - fall)); }
        m.hold(-1);
    }

    // ------------------------------------------------------------------ Phoenix Tears
    private static final float[] FRIENDS = {3.2f, 3.0f, -3.4f, 2.4f, 2.2f, -3.6f};
    private static void tears(MagicMesh m, float t) {
        if (t >= 60) return;
        int n = m.places < 0 ? 3 : Math.min(4, m.places); final float K = 1.6f;
        float warm = span(t, 0, 7, 46, 59), bow = smooth((t - 3) / 9) * (1 - smooth((t - 41) / 13)), breath = 0.04f * sin(t * 0.13f), y = 5.25f + 1.7f * (1 - bow) + breath, z = -1.1f - 0.7f * (1 - bow), tilt = 0.30f + 0.65f * (1 - bow) + 0.04f * sin(t * 0.1f), c = cos(tilt), s = sin(tilt), there = smooth((t - 2) / 6) * (1 - smooth((t - 46) / 10));
        final float co = 0.40f, si = 0.9165f;                                                                        // it bows across her, not along her look: so its face is seen from behind and from the front
        // ---- warm light above, soft and wide, with long feathers of light hanging out of it like a mane
        final float ry = y + (0.35f * c - 0.62f * s) * K, rz = z + (-0.35f * s - 0.62f * c) * K, hx = z * si, hz = z * co;                              // where its neck comes out of the light
        m.halo((rz - 0.8f) * si, ry, (rz - 0.8f) * co, 1.0f, 3.2f * warm, alpha(AMBER, 0.45f * warm)); m.halo((rz - 0.6f) * si, ry, (rz - 0.6f) * co, 0.6f, 1.6f * warm, alpha(CREAM, 0.42f * warm));
        for (int i = 0; i < 11; i++) { float a = i * 0.5712f, cx = cos(a), up = sin(a), r = i % 2 == 0 ? 0.72f : 0.50f, l = 1 + 0.35f * rnd(i, 88), z0 = rz + 0.25f, z1 = -2.5f * l, x1 = cx * 0.9f * l; tongue(m, false, i % 2, cx * r * co + z0 * si, ry + up * r, z0 * co - cx * r * si, x1 * co + z1 * si, (0.55f + 0.75f * up) * l, z1 * co - x1 * si, cx * 0.25f * co - 0.2f * si, 0.55f, -0.2f * co - cx * 0.25f * si, 0.66f, 0.05f, t * 0.35f, i, i % 2 == 0 ? GOLD : AMBER, i % 2 == 0 ? ORANGE : RED, 0.80f * warm, 3); }
        // ---- the head bows out of it; the lids close
        if (there > 0) {
            float gone = 1 - there; put(m, EmberAModels.WEEPER, hx, y, hz, -s * si, c, -s * co, co, 0, -si, K, -99, 99, 0.7f * (1 - there), GOLD, gone);
            float shut = smooth((t - 12) / 3) * (1 - smooth((t - 37) / 4)); if (shut > 0.02f) put(m, EmberAModels.LIDS, hx, y, hz, -s * si, c, -s * co, co, 0, -si, K, -0.28f - 0.66f * shut, 99, 0.7f * (1 - there), GOLD, gone);
        }
        // eyes in the head's own frame: x +-0.4, y -0.44, z 1.42
        float ey = y + (-0.62f * c + 1.42f * s) * K, ezz = z + (0.62f * s + 1.42f * c) * K;
        for (int k = -1; k <= n - 1; k++) {
            float tx = k < 0 ? 0 : spot(m, FRIENDS, k, 0), ty = k < 0 ? 0 : spot(m, FRIENDS, k, 1), tz = k < 0 ? 0 : spot(m, FRIENDS, k, 2), side = (k < 0 ? -1 : tx * co - tz * si >= 0 ? 1 : -1) * 0.44f * K, x0 = side * co + ezz * si, ez = ezz * co - side * si, swell = smooth((t - 13.2f - 0.3f * (k + 1)) / 3), f = clamp((t - 16.6f) / 5.4f), e = t - 22, g = f * f * 0.6f + f * 0.4f;
            float dx = mix(x0, tx, g), dz = mix(ez, tz, g), dy = mix(ey, ty + 2.0f, g) + 1.6f * sin(PI * f) * Math.min(1, len(tx, 0, tz) * 0.3f) * 0.5f;
            if (swell > 0 && e < 0) {
                float size = (k < 0 ? 0.62f : 0.95f) * swell * (0.45f + 0.55f * smooth(f * 3)), sq = 1 + 0.12f * sin(t * 1.1f + k);
                float vx = (tx - x0) * 0.06f * f, vz = (tz - ez) * 0.06f * f;
                m.halo(dx, dy, dz, 0.4f, 1.1f * size, alpha(AMBER, 0.6f * swell));
                put(m, EmberAModels.DROP, dx, dy, dz, -vx, 1, -vz, 1, 0, 0, size * sq);
                if (f > 0) { for (int i = 0; i <= 6; i++) { float w = i / 6f, b = Math.max(0, f - 0.09f * i), h = b * b * 0.6f + b * 0.4f; m.point(mix(x0, tx, h), mix(ey, ty + 2.0f, h) + 1.6f * sin(PI * b) * Math.min(1, len(tx, 0, tz) * 0.3f) * 0.5f + 0.35f * size, mix(ez, tz, h), 0.15f * size * (1 - w) + 0.02f, alpha(GOLD, (i == 0 ? 0.2f : 0.75f) * (1 - w))); } m.ribbon(RIBBON, false, 1, t * 0.1f); }
            }
            if (e >= 0) {                                                                                                              // it opens over the head like a small crown, runs down as light, and warm feathers rise round the healed
                float o = ease(e / 4), r = 1 - smooth((e - 8) / 5), y0 = ty + 2.0f;
                if (r > 0) { put(m, EmberAModels.SPLASH, tx, y0 - 0.05f, tz, 0, 1, 0, cos(k * 0.7f), 0, sin(k * 0.7f), (0.55f + 0.60f * o) * (0.6f + 0.4f * r), -99, 0.12f + 0.75f * o, 0.35f * (1 - o), CREAM, 1 - r); m.halo(tx, y0 + 0.2f, tz, 0.6f, 1.35f * o, alpha(AMBER, 0.5f * r)); }
                for (int i = 0; i < 2; i++) { float a = i * PI + 0.4f, q = clamp((e - 0.8f * i) / 13), fl = y0 + 0.35f - 2.1f * q * q; if (q > 0 && q < 1) put(m, EmberAModels.DROP, tx + cos(a) * (0.62f + 0.12f * q), Math.max(ty + 0.1f, fl + 0.4f * sin(PI * Math.min(1, q * 2))), tz + sin(a) * (0.62f + 0.12f * q), 0, 1, 0, 1, 0, 0, 0.32f * (1 - 0.5f * q)); }
                float glow = span(e, 2, 7, 20, 33); if (glow > 0) for (int i = 0; i < 5; i++) { float a = i * 1.2566f + 0.03f * t, h = (1.35f + 0.35f * rnd(i, 91)) * glow; tongue(m, false, i % 2, tx + cos(a) * 0.68f, ty + 0.05f, tz + sin(a) * 0.68f, cos(a) * 0.12f, h, sin(a) * 0.12f, cos(a) * 0.25f, 0, sin(a) * 0.25f, 0.24f, 0.06f, t * 0.5f, i, GOLD, i % 2 == 0 ? AMBER : ORANGE, 0.66f * glow, 3); }
                drift(m, 3, 40 + k, t, tx, ty, tz, 0.7f, 2.4f, glow);
            }
        }
    }

    // ------------------------------------------------------------------ Inferno Chain
    private static final float[] PREY = {-2.4f, 6.0f, 2.6f, 7.6f, -1.6f, 11.0f, 3.0f, 12.4f};
    private static final int STEPS = 132;
    /** The way of the serpent: x y z of its points and how far along they are. Worked out anew at every draw. */
    private static final float[] SX = new float[STEPS + 1], SY = new float[STEPS + 1], SZ = new float[STEPS + 1], SL = new float[STEPS + 1];
    private static void sample(float along) {
        int a = 0, b = STEPS; if (along <= 0) { V[0] = SX[0]; V[1] = SY[0]; V[2] = SZ[0]; return; } if (along >= SL[STEPS]) { V[0] = SX[STEPS]; V[1] = SY[STEPS]; V[2] = SZ[STEPS]; return; }
        while (b - a > 1) { int c = (a + b) / 2; if (SL[c] <= along) a = c; else b = c; }
        float k = (along - SL[a]) / Math.max(1e-4f, SL[b] - SL[a]); V[0] = mix(SX[a], SX[b], k); V[1] = mix(SY[a], SY[b], k); V[2] = mix(SZ[a], SZ[b], k);
    }
    private static final int LEAP = 15, COIL = 18;
    private static void chainWay(MagicMesh m) {
        float x = 0.42f, y = 1.45f, z = 0.85f; int o = 0; final float R = 0.85f;
        for (int k = 0; k < 4; k++) {
            float cx = spot(m, PREY, k, 0), cy = spot(m, PREY, k, 1), cz = spot(m, PREY, k, 2), nx = spot(m, PREY, Math.min(3, k + 1), 0), nz = spot(m, PREY, Math.min(3, k + 1), 2), a0 = (float) Math.atan2(z - cz, x - cx) + 0.9f, far = len(cx - x, 0, cz - z), ex = cx + cos(a0) * R, ez = cz + sin(a0) * R, ey = cy + 1.75f, h = 0.9f + 0.30f * far + (far < 1.5f ? 1.6f : 0);
            for (int i = 0; i < LEAP; i++) { float f = i / (float) LEAP; SX[o] = mix(x, ex, f) + (far < 1.5f ? 1.3f * sin(PI * f) : 0); SY[o] = mix(y, ey, f) + (k == 0 ? 0.6f : 1) * h * 4 * f * (1 - f); SZ[o++] = mix(z, ez, f); }
            for (int i = 0; i < COIL; i++) { float f = i / (float) COIL, a = a0 + f * TAU * 1.05f; SX[o] = cx + cos(a) * R; SY[o] = ey - 1.15f * f + 0.35f * Math.max(0, f - 0.8f) * 5; SZ[o++] = cz + sin(a) * R; }
            float a = a0 + TAU * 1.05f; x = cx + cos(a) * R; y = ey - 0.8f; z = cz + sin(a) * R;
        }
        SX[STEPS] = x; SY[STEPS] = y; SZ[STEPS] = z; SL[0] = 0;
        for (int i = 1; i <= STEPS; i++) SL[i] = SL[i - 1] + len(SX[i] - SX[i - 1], SY[i] - SY[i - 1], SZ[i] - SZ[i - 1]);
    }
    private static final float[] BITE = {14, 19, 24, 29};
    private static void chain(MagicMesh m, float t) {
        if (t >= 46) return;
        chainWay(m); final int LINKS = 24; final float K = 1.22f, STEP = 0.60f;
        // the head reaches the foe on the tick, has wound round it 2.4 ticks later, and springs on
        float head = 0; int leg = LEAP + COIL;
        if (t > 6) for (int k = 0; k < 4; k++) { float from = k == 0 ? 7.5f : BITE[k - 1] + 2.4f, a = SL[k * leg], b = SL[k * leg + LEAP], c = SL[(k + 1) * leg]; if (t >= from) head = t < BITE[k] ? mix(a, b, (t - from) / (BITE[k] - from)) : mix(b, c, clamp((t - BITE[k]) / 2.4f)); }
        float grow = smooth((t - 1) / 6), burst = smooth((t - 33) / 9), white = 0.55f * smooth((t - 30) / 5), px = 0.42f, py = 1.45f, pz = 0.85f;
        // ---- in her hand: fire in which the rings join, the head lifts out of it and opens its jaws
        float palm = span(t, 0, 3, 9, 15);
        if (palm > 0) { m.halo(px, py, pz, 0.4f, 1.0f, alpha(ORANGE, 0.5f * palm)); for (int i = 0; i < 6; i++) { float a = i * 1.047f; flame(m, i % 2, px, py, pz, cos(a) * 0.45f, 0.35f + 0.3f * (i % 2), sin(a) * 0.45f, 0.22f, t, i, palm); } }
        float lift = head <= 0 ? grow : 0; sample(head); float hx = V[0], hy = V[1], hz = V[2]; sample(head + 0.35f); float dx = V[0] - hx, dy = V[1] - hy, dz = V[2] - hz; if (head >= SL[STEPS] - 0.36f) { sample(head - 0.35f); dx = hx - V[0]; dy = hy - V[1]; dz = hz - V[2]; }
        if (head <= 0) { hy += 0.75f * lift; hz -= 0.05f; dx = 0.15f * sin(t * 0.6f); dy = 0.15f; dz = 1; }
        if (burst < 1 && grow > 0) {
            frame(hx, hy, hz, dx, dy, dz, 0.25f * sin(t * 0.5f)); float jaw = 0.10f + 0.42f * Math.max(0, sin(t * 0.63f)) + (head <= 0 ? 0.45f * smooth((t - 4) / 3) : 0), cj = cos(jaw), sj = sin(jaw), size = 1.55f * grow;
            put(m, EmberAModels.SERPENT, hx, hy, hz, B[6], B[7], B[8], B[3], B[4], B[5], size, -99, 99, white, GOLD, burst);
            put(m, EmberAModels.JAW, hx, hy, hz, B[6] * cj + B[9] * sj, B[7] * cj + B[10] * sj, B[8] * cj + B[11] * sj, B[3], B[4], B[5], size, -99, 99, white, GOLD, burst);
            tongue(m, true, CURL, at(0, 0, 0, 0.5f), at(1, 0, 0, 0.5f), at(2, 0, 0, 0.5f), way(0, 0, 0.05f, 1.1f), way(1, 0, 0.05f, 1.1f), way(2, 0, 0.05f, 1.1f), 0, 0, 0, 0.35f, 0.1f, t, 1, GOLD, ORANGE, 0.65f * smooth(jaw * 3) * (1 - burst), 3);
            for (int k = -1; k <= 1; k++) { float a = 0.8f * k; flame(m, k == 0 ? 0 : 1, at(0, 0.2f * k, 0.15f, -0.2f), at(1, 0.2f * k, 0.15f, -0.2f), at(2, 0.2f * k, 0.15f, -0.2f), way(0, 0.5f * k, 0.55f, -1.3f), way(1, 0.5f * k, 0.55f, -1.3f), way(2, 0.5f * k, 0.55f, -1.3f), 0.28f * size / 1.55f, t, k + 2, grow * (1 - burst)); }       // its mane
        }
        // ---- the body: ring in ring, every second one on its side
        for (int i = 0; i < LINKS; i++) {
            float s = head - 0.42f - STEP * i, x, y, z, ax, ay, az, gone = smooth((t - 33 - 0.32f * (LINKS - i)) / 3.5f); if (gone >= 1) { float e = clamp((t - 36.5f - 0.32f * (LINKS - i)) / 7); if (e > 0 && e < 1 && s > 0) { sample(s); sparks(m, 2, i, V[0], V[1], V[2], 0.7f, 0.5f, e); } continue; }
            if (s > 0) { sample(s + 0.22f); ax = V[0]; ay = V[1]; az = V[2]; sample(s - 0.22f); ax -= V[0]; ay -= V[1]; az -= V[2]; sample(s); x = V[0]; y = V[1]; z = V[2]; }
            else if (head <= 0 && i < 4) { float f = (i + 0.7f) / 4; x = px + 0.10f * sin(i * 1.6f); y = py + 0.75f * lift * (1 - f); z = pz; ax = 0.2f * cos(i * 1.6f); ay = 1; az = 0.05f; if (grow < f) continue; }
            else continue;
            float roll = i % 2 * 1.5708f + 0.4f, l = Math.max(1e-4f, len(ax, 0, az)), ux = az / l, uz = -ax / l; if (l < 0.02f) { ux = 1; uz = 0; } float ll = Math.max(1e-4f, len(ax, ay, az)), wx = ay * uz / ll, wy = (az * ux - ax * uz) / ll, wz = -ay * ux / ll, c = cos(roll), q = sin(roll);
            put(m, EmberAModels.LINK, x, y, z, ax, ay, az, ux * c + wx * q, wy * q, uz * c + wz * q, K * (1 - 0.018f * i), -99, 99, 0.26f + 0.10f * sin(t * 0.8f - i) + white, i % 2 == 0 ? AMBER : ORANGE, gone);
            { float d = (i % 2 == 1 ? 1.15f : 0.85f) - 0.015f * i, f = (1 - gone) * grow; tongue(m, i % 4 == 1, i / 2 % 2, x, y, z, -ax / ll * d * 0.8f, 0.55f * d - ay / ll * d * 0.7f, -az / ll * d * 0.8f, 0, 0.35f, 0, 0.30f, 0.12f, t, i, GOLD, i % 4 == 1 ? ORANGE : RED, (i % 4 == 1 ? 0.7f : 0.9f) * f, 3); }
        }
        // ---- where it bites and coils
        for (int k = 0; k < 4; k++) {
            float e = t - BITE[k], x = spot(m, PREY, k, 0), y = spot(m, PREY, k, 1), z = spot(m, PREY, k, 2); if (e <= 0 || e > 13) continue; float on = span(e, 0, 2, 5, 13);
            if (e < 4) m.light(x, y + 1.2f, z, 1.5f, ORANGE, 0.7f * (1 - e / 4));
            for (int i = 0; i < 4; i++) { float a = i * 1.571f + e * 0.25f + k; flame(m, i % 2, x + cos(a) * 0.55f, y + 0.1f, z + sin(a) * 0.55f, -sin(a) * 0.5f, (1.5f + 0.5f * (i % 2)) * on, cos(a) * 0.5f, 0.38f, t, i + k, on); }
            sparks(m, 6, k, x, y + 1.3f, z, 1.7f, 0.8f, e / 10);
        }
    }

    // ------------------------------------------------------------------ Phoenix Nova
    private static void nova(MagicMesh m, float t) {
        if (t >= 66) return;
        float grow = smooth((t - 0.5f) / 13), open = smooth((t - 5) / 14), quake = smooth((t - 17) / 5) * (1 - smooth((t - 24) / 1.5f)), gather = smooth((t - 21) / 3) * (1 - smooth((t - 24.4f) / 1.2f)), hit = t - 24.6f, k = clamp(hit / 8.5f), run = ease(k), up = 0.35f * grow + 0.15f * quake, gone = smooth((t - 38) / 15);
        // ---- white fire at the heart of the flower, under her feet
        float heart = span(t, 0, 10, 24, 30);
        if (heart > 0) { m.halo(0, 1.0f, 0, 1.0f, 2.6f * heart, alpha(ORANGE, 0.42f * heart)); for (int i = 0; i < 8; i++) { float a = i * 0.785f + 0.02f * t, h = (0.9f + 0.5f * (i % 2)) * heart; flame(m, i % 2, cos(a) * 0.55f, 0, sin(a) * 0.55f, cos(a) * 0.35f, h, sin(a) * 0.35f, 0.34f, t, i, heart); } drift(m, m.some(14, 7), 5, t, 0, 0.2f, 0, 2.6f, 4.2f, heart); }
        // ---- the ring of twelve great feathers: a bud, a flower, a wave
        for (int i = 0; i < 12; i++) {
            float a = TAU * (i + 0.5f) / 12, c = cos(a), s = sin(a), big = i % 2 == 0 ? 1.0f : 0.86f, late = 0.45f * (i % 3), lean = mix(0.78f, 0.86f + (i % 2 == 0 ? 0 : 0.20f), smooth((t - 5 - late) / 13)) - 0.30f * gather + 0.05f * quake * sin(t * 2.9f + i * 1.7f) + 0.62f * smooth(hit / 4) + 0.05f * sin(t * 0.2f + i), r = 1.35f + 6.6f * run, y = up + 0.25f * (1 - run) + 0.55f * sin(PI * k) * 0.6f, size = (0.12f + 0.88f * grow) * big * (1 - 0.06f * run);
            if (grow <= 0 || gone >= 1) continue;
            float sl = sin(lean), cl = cos(lean);
            put(m, EmberAModels.PLUME, c * r, y, s * r, c * sl, cl, s * sl, -s, 0, c, size, -99, 99, 0.45f * (1 - grow) + 0.40f * gather + 0.30f * run * (1 - smooth((t - 32) / 8)), CREAM, gone);
            float on = smooth((t - 8) / 6) * (1 - smooth((t - 34) / 8)), tip = 3.4f * size; if (on > 0) tongue(m, true, i % 2, c * r + c * sl * tip, y + cl * tip, s * r + s * sl * tip, c * sl * 1.7f, cl * 1.7f + 0.35f, s * sl * 1.7f, 0, 0.3f, 0, 0.42f, 0.08f, t, i, GOLD, ORANGE, 0.62f * on, 3);
        }
        if (hit <= 0) return;
        // ---- the white-gold wave: a wall of long feathers of fire that leans outward and runs ahead of the feathers over the burnt ground
        float left = 1 - smooth((hit - 9) / 15), R = 1.2f + 9.9f * run; scorch(m, 0, 0, R * 1.02f, 0.72f * (1 - smooth((hit - 24) / 16)));
        for (int q = 0; q < 2; q++) { m.ring(0, Math.max(0.2f, R - 2.6f + q), alpha(q == 0 ? ORANGE : GOLD, 0)); m.ring(0.25f, R - 1.0f + 0.4f * q, alpha(q == 0 ? ORANGE : CREAM, 0.75f * left)); m.ring(1.15f - 0.35f * q, R, alpha(q == 0 ? RED : AMBER, 0.72f * left)); m.ring(2.1f - 0.9f * q, R + 0.7f, alpha(q == 0 ? DEEP : ORANGE, 0.10f * left)); m.turned(FLAME, q == 1, 0, 0.03f, 0, 0, 1, 0, 24, 8, 0.9f, -t * 0.06f, q * 0.3f, 0, EVEN); }
        for (int i = 0, n = m.some(28, 16); i < n; i++) { float a = TAU * (i + 0.3f * rnd(i, 95)) / n, c = cos(a), s = sin(a), r = R - 0.3f - 1.1f * rnd(i, 96), h = (1.7f + 1.1f * rnd(i, 97)) * Math.min(1, hit / 3) * (0.4f + 0.6f * left); flame(m, i % 2, c * r, 0, s * r, c * h * 0.55f, h, s * h * 0.55f, c * 0.3f, -0.2f, s * 0.3f, 0.58f, 0.07f, t, i, left); }
        if (hit < 6) m.light(0, 1.2f, 0, 2.6f, AMBER, 0.7f * (1 - hit / 6));
        for (int i = 0, n = m.some(24, 10); i < n; i++) { float a = i * 2.4f, r = 1.8f + 8.0f * (float) Math.sqrt((i + 0.5f) / n), h = span(hit, 0.30f * r, 2 + 0.45f * r, 22 + 6 * rnd(i, 99), 38); flame(m, STAND, cos(a) * r, 0, sin(a) * r, 0, (1.3f + 0.9f * rnd(i, 94)) * h, 0, 0.6f, t, i, h); }
        sparks(m, m.some(26, 12), 17, 0, 1.0f, 0, 11.5f, 3.4f, hit / 20);
        for (int i = 0; i < 8; i++) { float a = i * 0.785f + 0.4f; smoke(m, i, t, clamp((hit - 15 - 0.7f * i) / 20), cos(a) * 6.5f, 0.3f, sin(a) * 6.5f, 2.6f, 0.8f, SMOKY, 0.5f); }
    }

    // ------------------------------------------------------------------ Rebirth Flame
    private static final float[] KIN = {4.6f, 3.4f, -4.8f, 3.0f, 3.0f, -4.6f, -3.4f, -3.8f};
    private static final Props.Model[] SHARD = {EmberAModels.SHARD1, EmberAModels.SHARD2, EmberAModels.SHARD3, EmberAModels.SHARD4, EmberAModels.SHARD5};
    private static void rebirth(MagicMesh m, float t) {
        if (t >= 72) return;
        final float Z = 2.3f, K = 1.45f; float ash = ease(t / 5), rise = ease((t - 2) / 7), sink = smooth((t - 60) / 10), pulse = 0.5f + 0.5f * sin(t * t * 0.022f + 1), crack = t - 23, y = 0.12f - 1.7f * (1 - rise), rock = 0.10f * smooth((t - 9) / 8) * sin(t * 0.85f) * (crack < 0 ? 1 : 0);
        // ---- ash blows together; the black egg comes up out of it, and gold light beats in its cracks
        put(m, EmberAModels.NEST, 0, -0.10f - 0.55f * (1 - ash) - 0.7f * sink, Z, 0, 1, 0, 1, 0, 0, 1.15f * (0.1f + 0.9f * ash), -99, 99, 0, GOLD, 0);
        for (int i = 0; i < 9; i++) { float f = clamp((t - 0.35f * i) / 9), a = i * 2.4f + 1.8f * f, r = 2.6f * (1 - f) + 0.3f; smoke(m, i, t, f, cos(a) * r, 0.05f, Z + sin(a) * r, 0.7f, 0.42f, 0xFF8C807C, 0.75f); }
        float warm = smooth((t - 6) / 12) * (1 - smooth(crack / 5)); m.halo(0, y + 0.9f, Z, 0.9f, (1.4f + 0.35f * pulse) * warm, alpha(AMBER, 0.6f * warm));
        if (sink < 1) put(m, EmberAModels.CUP, 0, y - 1.2f * sink, Z, sin(rock), cos(rock), 0, 1, 0, 0, K, -99, 99, 0, GOLD, 0);
        for (int i = 0; i < 5; i++) {
            float a = TAU * (2 * i + 1) / 10, c = cos(a), s = -sin(a), g = clamp((crack - 0.2f * i) / 10), o = ease(g * 1.3f), r = 0.36f * K + 2.0f * o * (0.75f + 0.4f * rnd(i, 101)), fly = 0.35f * 4 * g * (1 - g), spin = 5.5f * o + 0.4f * i * o; if (sink >= 1) break;
            float x = c * r, yy = mix(y + 0.92f * K, 0.18f, g * g) + fly - 0.6f * sink, z = Z + s * r, cl = cos(spin), sl = sin(spin); if (g <= 0) { x += sin(rock) * 1.3f; }
            put(m, SHARD[i], x, yy, z, c * sl + (g <= 0 ? sin(rock) : 0), g <= 0 ? 1 : cl, s * sl, s, 0, -c, K, -99, 99, 0, GOLD, 0);
        }
        // ---- it breaks: light stands up out of the cup, and in it a chick of flame stretches
        float glow = span(crack, -1.5f, 2, 26, 38), born = smooth((crack + 1) / 6), stretch = span(crack, 3, 7, 26, 34);
        if (crack > -2 && crack < 7) m.light(0, 1.4f, Z, 1.5f, AMBER, 0.75f * span(crack, -2, 0.5f, 2, 7));
        if (glow > 0) for (int i = 0; i < 7; i++) { float a = i * 0.898f; flame(m, i % 2, cos(a) * 0.42f, y + 0.55f, Z + sin(a) * 0.42f, cos(a) * 0.45f, (0.9f + 0.45f * (i % 2)) * glow, sin(a) * 0.45f, 0.30f, t * 0.7f, i, 0.9f * glow); }
        float grown = smooth((crack - 5) / 6), leave = smooth((t - 56) / 12), size = (0.45f + 0.75f * born) * (1 + 0.65f * grown) * 1.15f, cy = y + 0.72f + 0.35f * born + 1.0f * grown + 0.05f * sin(t * 0.25f);
        if (born > 0 && leave < 1) {
            float nod = 0.10f * sin(t * 0.33f); put(m, EmberAModels.CHICK, 0, cy + 2.0f * leave * leave, Z, 0, 1, nod - 0.22f * stretch, 1, 0, 0, size, -99, 99, 0.40f * (1 - born) + 0.10f * grown + 0.5f * leave, GOLD, leave);
            for (int s = 1; s >= -1; s -= 2) { float a = -0.7f + 1.75f * stretch + 0.35f * sin(t * 0.8f) * stretch; put(m, EmberAModels.STUB, s * 0.26f * size, cy + 0.17f * size + 2.0f * leave * leave, Z + 0.02f, s * cos(a), sin(a), -0.15f, 0, 0, 1, size * 1.15f, -99, 99, 0.25f, GOLD, leave); }
        }
        // ---- its shadow of light: two wings, each of eight long feathers, that open wide and then fold down over everybody
        float wide = ease((crack - 3) / 8), bend = smooth((crack - 9) / 13), left = span(crack, 2.5f, 6, 31, 45);
        if (left > 0) {
            for (int s = 1; s >= -1; s -= 2) for (int i = 0; i < 9; i++) {
                float h = i / 8f, a = -1.05f + 1.75f * h, c = cos(a), q = sin(a), arm = 1.0f + 1.5f * sin(PI * h), l = (6.6f + 1.3f * sin(PI * h)) * wide, x = s * (0.35f + 0.9f * c) , y0 = cy + 0.4f + 0.9f * sin(PI * h), z = Z * (1 - 0.35f * bend) + 0.9f * q, dx = s * c * l * 0.98f, dy = (3.0f - 0.4f * Math.abs(q) + 0.35f * arm) * wide, dz = q * l * 0.72f - 1.1f * bend, fall = -(1.5f + 2.9f * bend) * wide;
                tongue(m, i % 2 == 1, i % 2, x, y0, z, dx, dy, dz, 0, fall, 0, 0.92f, 0.025f, t * 0.35f, i + (s > 0 ? 0 : 9), i % 2 == 1 ? GOLD : AMBER, i % 2 == 1 ? ORANGE : RED, (i % 2 == 1 ? 0.42f : 0.86f) * left, 6);
                if (i % 2 == 0) tongue(m, true, 1, x, y0 + 0.05f, z, dx * 0.55f, dy * 0.75f, dz * 0.55f, 0, fall * 0.4f, 0, 0.42f, 0.025f, t * 0.35f, i, CREAM, AMBER, 0.34f * left, 4);
            }
            for (int i = 0; i < 3; i++) tongue(m, true, i % 2, 0.2f * (i - 1), cy + 0.7f, Z - 0.2f, 0.9f * (i - 1), 2.2f * wide, -0.6f, 0, 0.2f, -0.6f, 0.34f, 0.05f, t * 0.5f, i, CREAM, AMBER, 0.6f * left, 4);        // its crest
        }
        int n = m.places < 0 ? 4 : Math.min(4, m.places);
        for (int k = -1; k < n; k++) {
            float x = k < 0 ? 0 : spot(m, KIN, k, 0), yy = k < 0 ? 0 : spot(m, KIN, k, 1), z = k < 0 ? 0 : spot(m, KIN, k, 2), on = span(crack, 7, 12, 31, 43); if (on <= 0) continue;
            for (int i = 0; i < 6; i++) { float a = i * 1.047f + 0.04f * t; tongue(m, i % 2 == 0, i % 2, x + cos(a) * 0.72f, yy + 0.03f, z + sin(a) * 0.72f, cos(a) * 0.15f, (1.25f + 0.4f * rnd(i, 105)) * on, sin(a) * 0.15f, -cos(a) * 0.35f, 0.2f, -sin(a) * 0.35f, 0.26f, 0.06f, t * 0.5f, i, GOLD, i % 2 == 0 ? AMBER : ORANGE, 0.66f * on, 3); }
            drift(m, 5, 60 + k, t, x, yy, z, 0.7f, 2.3f, on);
        }
        drift(m, m.some(14, 7), 77, t, 0, 0.8f, Z, 2.0f, 4.5f, span(crack, 0, 6, 34, 46));
    }
}
