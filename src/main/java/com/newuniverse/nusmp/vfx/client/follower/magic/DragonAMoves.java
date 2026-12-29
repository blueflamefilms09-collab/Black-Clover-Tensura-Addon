package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The first set of attacks of the Primordial Dragon: scales, horn, bone and worn gold really built ({@link DragonAModels}, from Blender), set in the first fire and its smoke.
 * The poses are in docs/owner/art/follower_rework/primordial_dragon/effects; the moments here follow them. Render thread only, nothing is allocated while drawing.
 */
final class DragonAMoves {
    private DragonAMoves() {}

    static final java.util.Set<String> MOVES = java.util.Set.of("primordial_hoard_cleave", "primordial_wingclap", "primordial_low_flight", "primordial_shed_hide", "primordial_tail_reaper",
            "primordial_crossed_claws", "primordial_coal_spit", "primordial_jaw_snare", "primordial_king_silencer", "primordial_hoard_warmth");
    private static final int DEEP = 0xFF6E1206, RED = 0xFFD8300A, FIRE = 0xFFFF7A14, AMBER = 0xFFFFA62A, YELLOW = 0xFFFFD45A, SOOT = 0xFF20130E, SMOKY = 0xFF4A382E, AIR = 0xFFE6CFA0, DUST = 0xFF8C7450, GOLD = 0xFFFFC63C;
    private static final float TAU = 6.2832f, PI = 3.1416f;

    static boolean draw(String move, MagicMesh m, float t) {
        if (t <= 0 && MOVES.contains(move)) return true;
        switch (move) {
            case "primordial_hoard_cleave" -> cleave(m, t);
            case "primordial_wingclap" -> clap(m, t);
            case "primordial_low_flight" -> flight(m, t);
            case "primordial_shed_hide" -> shed(m, t);
            case "primordial_tail_reaper" -> reaper(m, t);
            case "primordial_crossed_claws" -> claws(m, t);
            case "primordial_coal_spit" -> spit(m, t);
            case "primordial_jaw_snare" -> snare(m, t);
            case "primordial_king_silencer" -> king(m, t);
            case "primordial_hoard_warmth" -> warmth(m, t);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ small parts all of them use
    /** How a thing is turned: its side (x), up (y) and front (z). */
    private static float sx, sy, sz, ux, uy, uz, fx, fy, fz;
    private static final float[] view = new float[10];

    /** Its front goes along f, its top stays up as far as it can, then it rolls round f. */
    private static void front(float x, float y, float z, float roll) {
        float l = 1 / Math.max(1e-5f, len(x, y, z)); fx = x * l; fy = y * l; fz = z * l;
        float h = (float) Math.sqrt(fx * fx + fz * fz); if (h < 1e-3f) { sx = 1; sy = 0; sz = 0; } else { sx = fz / h; sy = 0; sz = -fx / h; }
        ux = fy * sz - fz * sy; uy = fz * sx - fx * sz; uz = fx * sy - fy * sx; roll(roll);
    }
    /** Its y axis goes along u, its front as near to f as it can. */
    private static void rise(float x, float y, float z, float gx, float gy, float gz) {
        float l = 1 / Math.max(1e-5f, len(x, y, z)); ux = x * l; uy = y * l; uz = z * l;
        float d = gx * ux + gy * uy + gz * uz; gx -= d * ux; gy -= d * uy; gz -= d * uz; l = 1 / Math.max(1e-5f, len(gx, gy, gz)); fx = gx * l; fy = gy * l; fz = gz * l;
        sx = uy * fz - uz * fy; sy = uz * fx - ux * fz; sz = ux * fy - uy * fx;
    }
    private static void roll(float a) {
        if (a == 0) return;
        float c = cos(a), s = sin(a), x = sx * c + ux * s, y = sy * c + uy * s, z = sz * c + uz * s; ux = ux * c - sx * s; uy = uy * c - sy * s; uz = uz * c - sz * s; sx = x; sy = y; sz = z;
    }
    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
    /** Where a point of the thing lies that stands at the origin with this scale. */
    private static float atX(float x, float y, float z) { return sx * x + ux * y + fx * z; }
    private static float atY(float x, float y, float z) { return sy * x + uy * y + fy * z; }
    private static float atZ(float x, float y, float z) { return sz * x + uz * y + fz * z; }

    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float scale, float from, float to, float hot, int light, float gone) { Props.thing(m, KIT_DRAGONA, d, x, y, z, ux, uy, uz, sx, sy, sz, scale, from, to, 1, hot, light, gone); }
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float scale, float hot, int light, float gone) { put(m, d, x, y, z, scale, -99, 99, hot, light, gone); }
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float scale) { put(m, d, x, y, z, scale, -99, 99, 0, 0, 0); }
    /** The same thing as see-through light: only the rims of its scales and its veins are firm. */
    private static void ghost(MagicMesh m, Props.Model d, float x, float y, float z, float scale, int colour, float gone) { Props.thing(m, SIGN_DRAGONA, d, x, y, z, ux, uy, uz, sx, sy, sz, scale, -99, 99, 1, 0.94f, colour, gone); }

    /** A picture of the follower's own sheet of light that faces you: {@code cell} 1 and 2 = tongues of flame, 3 = smoke. */
    private static void brush(MagicMesh m, int cell, boolean light, float x, float y, float z, float half, float turn, int argb) {
        if (half < 0.01f || argb >>> 24 < 4) return;
        m.facing(x, y, z, view); float c = cos(turn) * half, s = sin(turn) * half, ax = view[3] * c + view[6] * s, ay = view[4] * c + view[7] * s, az = view[5] * c + view[8] * s, bx = view[6] * c - view[3] * s, by = view[7] * c - view[4] * s, bz = view[8] * c - view[5] * s, u = cell * 0.25f + 0.004f, w = 0.242f;
        m.node(x - ax - bx, y - ay - by, z - az - bz, u, 0.996f, argb); m.node(x + ax - bx, y + ay - by, z + az - bz, u + w, 0.996f, argb); m.node(x - ax + bx, y - ay + by, z - az + bz, u, 0.754f, argb); m.node(x + ax + bx, y + ay + by, z + az + bz, u + w, 0.754f, argb); m.net(SIGN_DRAGONA, light, 2);
    }
    /** Smoke: {@code e} 0..1 is its life, it swells, rises and thins out. */
    private static void smoke(MagicMesh m, int k, float x, float y, float z, float half, float up, float e, int argb, float on) {
        if (e <= 0 || e >= 1) return;
        float o = ease(e), r = half * (0.45f + 0.75f * o); brush(m, 3, false, x, Math.max(y + up * o, r * 0.55f), z, r, k * 1.9f + e * (k % 2 == 0 ? 0.9f : -0.9f), alpha(argb, on * clamp(e * 6) * (1 - e * e)));
    }
    /** A tongue of the first fire from its root along a direction: it sways, burns deep red at the rim and yellow at the heart. */
    private static void flame(MagicMesh m, int k, float t, float x, float y, float z, float dx, float dy, float dz, float high, float wide, float on) {
        if (high < 0.04f || on < 0.03f) return;
        float l = 1 / Math.max(1e-4f, len(dx, dy, dz)); dx *= l; dy *= l; dz *= l;
        float vx = m.eye(0) - x, vy = m.eye(1) - y, vz = m.eye(2) - z, ax = dy * vz - dz * vy, ay = dz * vx - dx * vz, az = dx * vy - dy * vx; l = 1 / Math.max(1e-4f, len(ax, ay, az)); ax *= l; ay *= l; az *= l;
        float u = (1 + Math.floorMod(k + (int) (t * 0.30f + k * 0.37f), 2)) * 0.25f + 0.004f, flip = Math.floorMod(k + (int) (t * 0.17f), 2) == 0 ? 1 : -1, beat = 0.90f + 0.12f * sin(t * 0.8f + k * 2.1f); high *= beat;
        for (int j = 0; j < 4; j++) {
            float f = j / 3f, off = 0.20f * wide * f * sin(f * 2.8f - t * 0.42f + k * 1.7f) * 2, w = wide * flip; int c = alpha(j == 0 ? AMBER : j == 1 ? FIRE : j == 2 ? RED : DEEP, on * (j == 0 ? 0.80f : 0.92f));
            float X = x + dx * high * f + ax * off, Y = y + dy * high * f + ay * off, Z = z + dz * high * f + az * off;
            m.node(X - ax * w, Y - ay * w, Z - az * w, u, 0.996f - 0.242f * f, c); m.node(X + ax * w, Y + ay * w, Z + az * w, u + 0.242f, 0.996f - 0.242f * f, c);
        }
        m.net(SIGN_DRAGONA, false, 2);
    }
    /** A standing sheet of driven air on a circle: {@code a} is its middle (0 = ahead), {@code wide} half its angle; its foot stands on {@code r0, y0}, its top leans to {@code r2, y2}. */
    private static void gust(MagicMesh m, float x, float y, float z, float a, float wide, float r0, float y0, float r1, float y1, float r2, float y2, float slide, int argb) {
        for (int j = 0; j < 3; j++) {
            float q = j == 0 ? r0 : j == 1 ? r1 : r2, h = j == 0 ? y0 : j == 1 ? y1 : y2;
            for (int i = 0; i <= 6; i++) { float f = i / 6f, w = a + (2 * f - 1) * wide, thin = clamp(4 * f * (1 - f) * 1.6f); m.node(x + sin(w) * q, y + h, z + cos(w) * q, 0.004f + 0.40f * f + 0.15f * slide, 0.565f + 0.182f * (1 - j / 2f), alpha(argb, (argb >>> 24) / 255f * thin)); }
        }
        m.net(SIGN_DRAGONA, false, 7);
    }
    /** Embers that are thrown out from a point, glow and fall. */
    private static void embers(MagicMesh m, int n, int salt, float x, float y, float z, float wide, float up, float size, float e) {
        if (e <= 0 || e >= 1) return;
        float o = ease(e), left = 1 - e;
        for (int i = 0; i < n; i++) {
            float a = i * 2.4f + salt, q = 0.35f + 0.65f * rnd(i, salt), vx = cos(a) * wide * q, vz = sin(a) * wide * q, vy = up * (0.4f + 0.6f * rnd(i, salt + 1)), Y = Math.max(0.06f, y + vy * o - up * 1.1f * e * e), s = 0.10f + 0.16f * left; int c = rnd(i, salt + 2) < 0.5f ? FIRE : AMBER;
            m.streak(LICK, false, x + vx * o, Y, z + vz * o, vx * s * 0.7f, (vy * left - up * e) * s, vz * s * 0.7f, size * (0.5f + 0.5f * left), alpha(RED, left * 1.5f), alpha(c, left * 1.8f));
        }
    }
    /** Solid pieces that are thrown up, turn over and fall back. */
    private static void rubble(MagicMesh m, Props.Model a, Props.Model b, int salt, float x, float y, float z, float wide, float far, float up, float size, int many, float e) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0; i < many; i++) {
            float g = i * 2.4f + salt, q = 0.35f + 0.65f * rnd(i, salt), d = wide + far * q * e, h = y * (1 - e * e) + up * (0.5f + 0.5f * rnd(i, salt + 1)) * 4 * e * (1 - e), s = size * (0.6f + 0.8f * rnd(i, salt + 2)) * clamp((1 - e) * 4);
            front(sin(g + e * 5), 1.2f * sin(i + e * 7), cos(g + e * 5), i + e * 6); put(m, i % 2 == 0 ? a : b, x + cos(g) * d, Math.max(0.1f, h), z + sin(g) * d, s);
        }
    }
    /** How much farther than in the picture the marked place really lies (moves that are aimed at a spot 8 blocks ahead). Leaves the frame unstretched. */
    private static float reach(MagicMesh m) { m.hold(0); float a = m.eye(2); m.hold(8); float d = a - m.eye(2); m.hold(0); return Math.max(-6.5f, d); }
    private static float reachY(MagicMesh m) { m.hold(0); float a = m.eye(1); m.hold(8); float d = a - m.eye(1); m.hold(0); return d; }

    // ------------------------------------------------------------------ Hoard Cleave
    private static final int WAVES = 7;
    /** When a length of the wave is born, and how it goes: it follows the blade from right to left. */
    private static float born(int i) { return 3.5f + i * 1.05f; }
    /** Coins stir in the grass, then a breaking wave of treasure follows the sword in a wide arc, a crown on its crest; it tips over and the hoard falls clinking. */
    private static void cleave(MagicMesh m, float t) {
        for (int i = 0; i < 16; i++) {                                                                       // the hoard stirs under the grass: coins hop up along the way the blade will take
            float g = (i + 0.5f) / 8 - 1, b = 0.3f + 3.6f * rnd(i, 21) + (g + 1) * 1.3f, e = (t - b) / 5.5f, w = g * 1.05f, r = 1.9f + 1.5f * rnd(i, 22), a = e * 11 + i, s = smooth(e * 4) * smooth((1 - e) * 5); if (e <= 0 || e >= 1) continue;
            rise(sin(a), cos(a), 0.4f, cos(i), 0.2f, sin(i)); put(m, i % 5 == 2 ? DragonAModels.RUBY : DragonAModels.COIN, sin(w) * r, 0.1f + (1.0f + 0.7f * rnd(i, 23)) * 4 * e * (1 - e), cos(w) * r, 0.62f * s); if (i % 2 == 0) smoke(m, i, sin(w) * r, 0.1f, cos(w) * r, 0.5f, 0.3f, e, DUST, 0.7f);
        }
        for (int i = 0; i < WAVES; i++) {
            float e = t - born(i), a = (i - 3) * 0.335f, up = ease(e / 5.5f), down = smooth((e - 9.5f) / 7), r = 2.0f + 2.4f * ease(e / 11), s = 1.02f + 0.30f * ease(e / 9), sink = 2.4f * (1 - up) + 2.5f * down; if (e <= 0 || down >= 1) continue;
            front(sin(a), -0.50f * smooth((e - 6) / 9), cos(a), 0); put(m, DragonAModels.WAVE, sin(a) * r, -sink * s + 0.10f * sin(e * 1.4f), cos(a) * r, s);
            if (e < 13) for (int k = 0; k < 2; k++) smoke(m, i * 2 + k, sin(a) * (r + 1.0f) + (k - 0.5f), 0.15f, cos(a) * (r + 1.0f), 0.75f, 0.5f, clamp((e - 1 - 2 * k) / 11), DUST, 0.7f);
        }
        float ride = t - born(3), a = 0.02f, r = 2.0f + 2.4f * ease(ride / 11), fall = clamp((ride - 8.5f) / 6), out = 1 - smooth((t - 35) / 6);                      // the king's crown rides the crest, then tumbles down in front
        if (ride > 1 && out > 0) { float up = ease(ride / 5.5f), y = mix(2.95f * up, 0.02f, fall * fall) + 1.0f * fall * (1 - fall) * 2, z = r + 0.95f + 1.6f * fall; front(sin(0.5f), -1.6f * sin(fall * PI) , cos(0.5f), 0.30f * (1 - fall)); put(m, DragonAModels.CROWN, a, Math.max(0, y), z, 1.25f * smooth(ride / 4) * out); }
        for (int i = 0, n = m.some(27, 14); i < n; i++) {                                                   // what flies off the crest: coins, goblets, gems
            float g = (i + 0.5f) / n * 2 - 1, w = g * 1.12f, b = 3.5f + (g + 1) * 3.15f + 3 + 5 * rnd(i, 3), e = (t - b) / 11, R = 2.6f + 1.4f * rnd(i, 4), far = 0.6f + 2.2f * rnd(i, 5); if (e <= 0) continue;
            float q = Math.min(1, e), y = 2.2f * (1 - q * q) + (1.0f + 1.6f * rnd(i, 6)) * 4 * q * (1 - q) * 0.6f, hop = e > 1 && e < 1.5f ? 0.22f * sin((e - 1) * 2 * PI) : 0, d = R + far * Math.min(1.25f, e), gone = smooth((t - 32 - 6 * rnd(i, 7)) / 4), s = 1 - gone, x = sin(w) * d, z = cos(w) * d, live = clamp((1.25f - e) * 4); if (s <= 0) continue;
            int kind = i % 6; float turn = e * (6 + 5 * rnd(i, 8)) * live;
            if (kind == 1) { rise(sin(i) * (1 - live) + sin(turn) * live, 0.25f + cos(turn) * live, cos(i) * (1 - live) + 0.2f, 1, 0, 0.3f); put(m, DragonAModels.GOBLET, x, Math.max(0.20f, y + hop), z, 0.85f * s); }
            else if (kind == 4) { front(sin(turn), 0.5f * sin(turn * 0.7f), cos(turn), turn); put(m, i % 4 == 0 ? DragonAModels.RUBY : DragonAModels.EMERALD, x, Math.max(0.18f, y + hop), z, 1.0f * s); }
            else { rise(sin(turn) * live + 0.10f * sin(i), cos(turn) * live + (1 - live), 0.5f * sin(turn + i) * live, cos(i), 0, sin(i)); put(m, DragonAModels.COIN, x, Math.max(0.06f, y + hop), z, (0.55f + 0.30f * rnd(i, 9)) * s); }
            if (i % 5 == 0 && e < 1) { float glint = Math.max(0, sin(t * 0.9f + i)); m.sprite(SPARK, true, x, Math.max(0.1f, y) + 0.1f, z, 0.42f * glint, 0, alpha(YELLOW, glint)); }
        }
    }

    // ------------------------------------------------------------------ Wingclap
    /** One of the two wings, its arm turned out by {@code a} from the front, its hand by {@code b}. */
    private static void wing(MagicMesh m, int s, float a, float b, float y, float z, float scale, float hot, float gone) {
        sx = cos(a); sy = 0; sz = s * sin(a); ux = 0; uy = 1; uz = 0; fx = -s * sin(a); fy = 0; fz = cos(a);
        float x = s * 0.38f; put(m, s > 0 ? DragonAModels.ARM_L : DragonAModels.ARM_R, x, y, z, scale, hot, FIRE, gone);
        float wx = x + atX(s * 2.35f, 2.45f, 0.05f) * scale, wy = y + 2.45f * scale, wz = z + atZ(s * 2.35f, 2.45f, 0.05f) * scale;
        sx = cos(b); sz = s * sin(b); fx = -s * sin(b); fz = cos(b); put(m, s > 0 ? DragonAModels.HAND_L : DragonAModels.HAND_R, wx, wy, wz, scale, hot, FIRE, gone);
    }
    /** Two great wings stand up behind, swing round and strike together in front; the pressed air runs out flat with embers and dust in it. */
    private static void clap(MagicMesh m, float t) {
        float up = ease((t - 0.5f) / 7), swing = (float) Math.pow(clamp((t - 7.5f) / 6.5f), 2.2), hit = t - 14, back = smooth(hit / 9), gone = clamp((t - 23) / 11);
        if (up > 0 && gone < 1) {
            float a = mix(-0.42f, 1.42f, swing) - 0.62f * back, b = a - 0.50f * sin(PI * swing) - 0.18f + 0.30f * swing + 0.10f * sin(t * 0.3f) * (1 - swing), y = mix(-3.4f, 1.15f, up);
            wing(m, 1, a, b, y, -0.75f, 1.32f, 0.55f * (1 - up) + 0.5f * gone, gone); wing(m, -1, a, b, y, -0.75f, 1.32f, 0.55f * (1 - up) + 0.5f * gone, gone);
            if (gone > 0) for (int i = 0; i < 14; i++) { int s = i % 2 == 0 ? 1 : -1; float f = rnd(i, 3), o = 1.0f + 5.5f * f; embers(m, 1, i, s * (0.4f + cos(a) * o), 1.0f + 3.4f * rnd(i, 4), -0.75f + sin(a) * o, 0.9f, 0.8f, 0.10f, clamp((t - 23 - 7 * rnd(i, 5)) / 9)); }
        }
        if (t > 2 && t < 14) for (int i = 0; i < 6; i++) { float e = frac((t - 2) / 9 + i / 6f); smoke(m, i, (i % 2 * 2 - 1) * (1.2f + 0.5f * (i / 2)), 0.1f, -0.9f, 0.8f, 0.7f, e, DUST, 0.55f * span(t, 2, 4, 10, 14)); }
        if (hit > 0 && hit < 20) {
            float open = clamp(hit / 13), o = ease(open), r = 0.8f + 5.8f * o, on = 1 - open * open * open;                             // the pressed air runs out in two low sheets that roll over at the top, embers in the second
            for (int p = 0; p < 2; p++) for (int i = 0; i < 6; i++) {
                float a = i * 1.047f + 0.5f * p, q = Math.max(0.3f, r - 1.5f * p * o), h = (p == 0 ? 1.55f : 1.15f) * (1 - 0.35f * open) * (0.85f + 0.3f * rnd(i, 30 + p));
                gust(m, 0, 0.02f, 0.4f, a, 0.62f, q - 0.75f, 0, q, h * 0.55f, q + 0.55f, h, frac(hit * 0.06f + i * 0.3f), alpha(p == 0 ? AIR : FIRE, 0.82f * on));
            }
            for (int i = 0, n = m.some(14, 8); i < n; i++) { float a = i * TAU / n + 0.2f; float q = r * (0.72f + 0.34f * rnd(i, 43)); smoke(m, i, cos(a) * q, 0.25f, 0.4f + sin(a) * q, 1.0f + 0.9f * rnd(i, 44), 0.6f, clamp((hit - 1 - 2 * rnd(i, 7)) / 15), i % 3 == 0 ? SMOKY : DUST, 0.7f); }
            for (int i = 0, n = m.some(22, 10); i < n; i++) { float a = i * TAU / n + 0.4f * rnd(i, 8), q = r * (0.72f + 0.38f * rnd(i, 9)), l = 1.1f * on; m.streak(LICK, false, cos(a) * q, 0.35f + 0.9f * rnd(i, 10), 0.4f + sin(a) * q, cos(a) * l, 0.05f, sin(a) * l, 0.13f, alpha(RED, on), alpha(AMBER, on)); }
            float flash = 1 - clamp(hit / 5); m.light(0, 2.4f, 3.6f, 3.0f * flash, AMBER, flash * 0.8f);
        }
    }

    // ------------------------------------------------------------------ Low Flight
    private static float went(float t) { float f = 1 - clamp((t - 7) / 8.5f); return 14f * (1 - f * f); }
    /** Where the spine of the ember dragon runs, {@code q} blocks behind its chest. */
    private static float spineX(float q, float t) { return 0.05f * q * sin(q * 1.1f - t * 0.55f); }
    private static float spineY(float q, float t) { return 0.52f + 0.05f * Math.abs(q) * sin(q * 0.9f - t * 0.5f + 1) + (q < 0 ? -0.10f * q : 0); }
    /** A long dragon of ember light gathers from its tail to its head under the caster and shoots away a hand above the ground; behind its wings the grass burns in two lines. */
    private static void flight(MagicMesh m, float t) {
        float run = went(t), off = smooth((t - 17) / 9), zz = 5.0f * off * off, gone = clamp((t - 18) / 9), rise = 0.9f * off * off;
        for (int s = -1; s <= 1; s += 2) {
            float x = s * 1.45f, from = 0.2f, on = 1 - smooth((t - 26) / 9);
            if (run > 0.3f && on > 0) {
                for (int j = 0; j <= 6; j++) m.point(x + 0.08f * sin(j * 2.1f + s), 0.04f, from - (run + from) * j / 6f, 0.46f * (j == 0 || j == 6 ? 0.3f : 1), alpha(SOOT, on * 0.9f)); m.blade(RIBBON, false, 3, 0, 1, 0, 0);
                for (int j = 0; j <= 6; j++) m.point(x + 0.08f * sin(j * 2.1f + s), 0.07f, from - (run + from) * j / 6f, 0.30f * (j == 0 || j == 6 ? 0.3f : 1), alpha(FIRE, on * (0.55f + 0.2f * sin(t * 0.7f + j)))); m.blade(FLAME, true, 4, 0, 1, 0, 0);
                for (int k = 0, n = m.some(16, 9); k < n; k++) {
                    float w = 14f * (k + 0.5f) / n, z = w - run, since = z < 0 ? 1 : 0; if (z > 0) continue;
                    float age = t - (7 + 8.5f * (1 - (float) Math.sqrt(1 - w / 14f))), h = ease(age / 4) * (1 - smooth((age - 9 - 5 * rnd(k, 2)) / 9)) * since; flame(m, k + (s > 0 ? 7 : 0), t, x + 0.15f * sin(k * 3f), 0, z, 0.10f * s, 1, -0.30f, (1.15f + 0.65f * rnd(k, 3 + s)) * h, 0.42f + 0.10f * rnd(k, 5), h * 1.3f);
                    if (k % 4 == 0) smoke(m, k, x, 0.9f, z, 0.8f, 1.5f, clamp((age - 4) / 14), SMOKY, 0.55f);
                }
            }
        }
        if (gone >= 1) return;
        {
            for (int i = 8; i >= 0; i--) {
                float q = -1.7f + i * 0.80f, in = ease((t - 0.35f * (8 - i)) / 3.5f), s = (i == 0 ? 0.72f : i == 1 ? 0.86f : i < 5 ? 1.04f : 1.04f - 0.10f * (i - 4)) * (0.4f + 0.6f * in); if (in <= 0) continue;
                float x = spineX(q, t), y = spineY(q, t) * (0.3f + 0.7f * in) + rise, z = -q + 0.25f + zz; front(spineX(q - 0.4f, t) - spineX(q + 0.4f, t), spineY(q - 0.4f, t) - spineY(q + 0.4f, t), 0.8f, 0);
                body(m, DragonAModels.RIDE_PART, x, y, z, s * (i > 5 ? 1.10f : 1), in, gone);
                if (i == 8) { q += 0.75f; front(spineX(q - 0.4f, t) - spineX(q + 0.4f, t), spineY(q - 0.4f, t) - spineY(q + 0.4f, t), 0.8f, 0); body(m, DragonAModels.RIDE_TAIL, spineX(q, t), spineY(q, t) + rise, -q + 0.15f + zz, 0.95f * in, in, gone); }
            }
            float in = ease((t - 3) / 4);
            if (in > 0) {
                front(0.05f * sin(t * 0.4f), 0.06f * sin(t * 0.5f), 1, 0); body(m, DragonAModels.RIDE_HEAD, spineX(-2.4f, t), spineY(-2.4f, t) + rise, 2.95f + zz, 1.05f * (0.5f + 0.5f * in), in, gone);
                float beat = 0.16f * sin(t * 0.6f); for (int s = -1; s <= 1; s += 2) { front(-0.10f * s, 0.05f, 1, s * (0.10f + beat)); body(m, s > 0 ? DragonAModels.RIDE_WING_L : DragonAModels.RIDE_WING_R, s * 0.36f, 0.86f + rise, 0.75f + zz, 1.0f * in, in, gone); }
            }
        }
        float on = smooth(t / 5) * (1 - gone); m.halo(0, 0.5f, -0.5f + zz, 1.0f, 3.2f, alpha(FIRE, 0.45f * on)); m.light(0, 0.6f, 2.9f + zz, 0.9f, AMBER, 0.35f * on);
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float f = frac(t * 0.09f + i * 0.618f), g = i * 2.4f; m.streak(LICK, false, 0.7f * cos(g), 0.6f + 0.5f * sin(g), 2.5f - 7 * f + zz, 0, 0.05f, 0.45f, 0.09f, alpha(RED, on * (1 - f)), alpha(AMBER, on * (1 - f) * 1.4f)); }
    }
    private static void body(MagicMesh m, Props.Model d, float x, float y, float z, float s, float in, float gone) {
        put(m, d, x, y, z, s, 0.26f + 0.4f * (1 - in), 0xFFFFA82C, gone);
    }

    // ------------------------------------------------------------------ Shed Hide
    /** Pieces of the old hide: which model, where its middle lies round the caster (angle from the spine, height, how far out). */
    private static final float[] MID_A = {0.41f, 1.18f, 1.90f, 3.14f}, MID_Y = {1.4f, 1.4f, 1.2f, 3.05f}, MID_R = {1.2f, 1.2f, 1.25f, 0.8f};
    private static Props.Model hide(int i, boolean left) {
        return switch (i) { case 0 -> left ? DragonAModels.HIDE_BACK_L : DragonAModels.HIDE_BACK_R; case 1 -> left ? DragonAModels.HIDE_SIDE_L : DragonAModels.HIDE_SIDE_R; case 2 -> left ? DragonAModels.HIDE_FRONT_L : DragonAModels.HIDE_FRONT_R; default -> left ? DragonAModels.HIDE_HEAD_L : DragonAModels.HIDE_HEAD_R; };
    }
    /** An old, paper-dry dragon skin stands up round the caster like a tent, light shines through it; it splits along the spine and the pieces whirl away. */
    private static void shed(MagicMesh m, float t) {
        float grow = 3.9f * smooth((t - 0.5f) / 9.5f), e = t - 13, warm = 0.06f + 0.42f * smooth((t - 5) / 7) * (0.8f + 0.2f * sin(t * 0.9f));
        if (t < 16) { m.halo(0, 1.5f, 0, 0.3f, 3.3f * smooth(t / 9), alpha(AMBER, 0.8f * smooth((t - 4) / 8) * (1 - clamp((t - 14) / 3)))); }
        for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 4; i++) {
            float late = 0.5f * i, w = clamp((e - late) / 20), o = ease(w), open = smooth(e / 4), gone = clamp((e - 11 - i) / 11), a = s * MID_A[i], mx = sin(a) * MID_R[i], mz = -cos(a) * MID_R[i] + (i == 3 ? 0.1f : 0), my = MID_Y[i]; if (gone >= 1) continue;
            float whirl = s * (0.30f * open + 1.9f * o), far = 0.35f * open + 3.6f * o, tip = 0.25f * open + 1.5f * o * (0.7f + 0.5f * rnd(i, 3)), n = a + whirl, X = sin(n) * (MID_R[i] + far), Z = -cos(n) * (MID_R[i] + far), Y = my + 1.6f * o * (1 - 0.7f * o) - 0.55f * w * w * my;
            front(sin(whirl), 0, cos(whirl), 0);                                                            // turned with the whirl, then tipped over outward
            float ox = sin(n), oz = -cos(n), c = cos(tip), d = sin(tip); lean(ox, oz, c, d);
            if (i == 3 && e <= 0) { sx = 1; sy = 0; sz = 0; ux = 0; uy = 1; uz = 0; fx = 0; fy = 0; fz = 1; }
            put(m, hide(i, s > 0), X - atX(mx, my, mz), Y - atY(mx, my, mz), Z - atZ(mx, my, mz), 1.12f, -9, grow, warm * (1 - o), 0xFFFFB040, gone);
        }
        float slit = span(t, 9, 12.5f, 14, 18);                                                           // the light in the split along the spine
        if (slit > 0) { for (int j = 0; j <= 6; j++) { float f = j / 6f, y = 0.1f + 3.1f * f; m.point(0.04f * sin(j * 2.3f), y, -(1.75f - 0.40f * f - 0.75f * f * f) - 0.05f, 0.30f * slit * (0.4f + 0.6f * sin(PI * (0.1f + 0.8f * f))), alpha(j % 2 == 0 ? AMBER : YELLOW, slit)); } m.ribbon(RIBBON, true, 1.5f, t * 0.05f); }
        for (int i = 0; i < 8; i++) { float a = i * 0.785f; smoke(m, i, cos(a) * (1.7f + 1.8f * ease(e / 14)), 0.2f, sin(a) * (1.7f + 1.8f * ease(e / 14)), 0.9f, 0.7f, clamp((e - 0.6f) / 15), 0xFFB49A70, 0.65f); }
        for (int i = 0; i < 7; i++) { float f = frac(t / 13 + i * 0.37f), a = i * 2.4f; smoke(m, i, cos(a) * 1.8f, 0.1f, sin(a) * 1.8f, 0.6f, 0.4f, f, 0xFFB49A70, 0.5f * span(t, 1, 3, 8, 12)); }
        for (int i = 0, n = m.some(14, 7); i < n; i++) {                                                     // flakes of it come down turning
            float b = 15 + 6 * rnd(i, 11), f = (t - b) / (16 + 6 * rnd(i, 12)); if (f <= 0 || f >= 1) continue;
            float a = i * 2.4f + 1.2f * f, r = 1.6f + 2.4f * ease(f * 1.6f) * (0.5f + 0.5f * rnd(i, 13)), y = 0.05f + (2.2f + 1.2f * rnd(i, 14)) * (1 - f), s = 0.20f * smooth((1 - f) * 5), q = t * 0.35f + i, cx = cos(q) * s, cz = sin(q) * s, h = s * 0.8f * sin(q * 1.3f), X = cos(a) * r, Z = sin(a) * r;
            m.node(X - cx, y - h, Z - cz, 0.27f, 0.12f, 0xF0F2DCB0); m.node(X + cz, y + s * 0.4f, Z - cx, 0.31f, 0.12f, 0xF0F2DCB0); m.node(X - cz, y - s * 0.4f, Z + cx, 0.27f, 0.17f, 0xF0D8BC88); m.node(X + cx, y + h, Z + cz, 0.31f, 0.17f, 0xF0D8BC88); m.net(KIT_DRAGONA, false, 2);
        }
    }
    /** Turns everything over the outward direction (ox, oz): its top goes outward. */
    private static void lean(float ox, float oz, float c, float d) {
        for (int k = 0; k < 3; k++) {
            float x = k == 0 ? sx : k == 1 ? ux : fx, y = k == 0 ? sy : k == 1 ? uy : fy, z = k == 0 ? sz : k == 1 ? uz : fz, along = x * ox + z * oz, side = x * -oz + z * ox, a = along * c + y * d, h = y * c - along * d; x = ox * a - oz * side; z = oz * a + ox * side;
            if (k == 0) { sx = x; sy = h; sz = z; } else if (k == 1) { ux = x; uy = h; uz = z; } else { fx = x; fy = h; fz = z; }
        }
    }

    // ------------------------------------------------------------------ Tail Reaper
    private static final int LINKS = 11;
    private static float b0y, b1y, b1z, b2y, b2z, b3y, b3z, b1x, b2x, b3x;
    private static float bez(float a, float b, float c, float d, float u) { float v = 1 - u; return v * v * v * a + 3 * v * v * u * b + 3 * v * u * u * c + u * u * u * d; }
    private static final float[] run = new float[25];
    /** Measures the bend, so that the links can be laid along it by length; anew for every picture. */
    private static void measure() { run[0] = 0; for (int i = 1; i < 25; i++) { float a = (i - 1) / 24f, b = i / 24f; run[i] = run[i - 1] + len(bez(0, b1x, b2x, b3x, b) - bez(0, b1x, b2x, b3x, a), bez(b0y, b1y, b2y, b3y, b) - bez(b0y, b1y, b2y, b3y, a), bez(-1.5f, b1z, b2z, b3z, b) - bez(-1.5f, b1z, b2z, b3z, a)); } }
    private static float at(float u) { float w = clamp(u) * run[24]; int i = 1; while (i < 24 && run[i] < w) i++; return (i - 1 + (w - run[i - 1]) / Math.max(1e-4f, run[i] - run[i - 1])) / 24f; }
    private static float tailX(float u) { return bez(0, b1x, b2x, b3x, at(u)); }
    private static float tailY(float u) { return bez(b0y, b1y, b2y, b3y, at(u)); }
    private static float tailZ(float u) { return bez(-1.5f, b1z, b2z, b3z, at(u)); }
    /** A giant armoured tail breaks out of the ground behind the caster, sways high overhead, and hammers its scythe of bone into the spot; the ground breaks in slabs. */
    private static void reaper(MagicMesh m, float t) {
        float far = 8 + reach(m), low = reachY(m), out = ease((t - 0.5f) / 9) * (1 - smooth((t - 37) / 11)), back = smooth((t - 6) / 8), strike = (float) Math.pow(clamp((t - 14.5f) / 5.5f), 2.4) * (1 - smooth((t - 33) / 9)), hit = t - 20, sway = 0.7f * sin(t * 0.28f) * (1 - strike), S = 1.25f;
        b0y = -0.9f; b1y = mix(4.6f, 10.2f, strike); b1z = mix(-3.4f, -2.6f, strike); b2y = mix(9.0f, 5.0f + low, strike); b2z = mix(-3.0f - 1.2f * back, far - 6.0f, strike); b3y = mix(7.6f, 2.95f + low, strike); b3z = mix(0.6f - 1.4f * back, far - 2.6f, strike); b1x = 0; b2x = sway; b3x = sway * 1.6f; measure();
        if (out > 0) {
            float u = 0, step = 0.1348f;
            for (int i = 0; i < LINKS; i++) {                                                               // the links get shorter and thinner towards the blade
                float a = u * out, n = u + step, b = n * out, dx = tailX(b) - tailX(a), dy = tailY(b) - tailY(a), dz = tailZ(b) - tailZ(a), l = len(dx, dy, dz); u = n; step *= 0.917f; if (l < 0.02f) continue;
                front(dx, dy, dz, tailZ(b) < tailZ(a) - 0.2f * l || dz < 0 && dy > 0 ? PI : 0); float k = Math.min(1.9f, l * 1.12f); put(m, DragonAModels.TAIL, tailX(a), tailY(a), tailZ(a), k, 0.10f * (1 - out), FIRE, 0);
            }
            u *= out; float dx = tailX(u) - tailX(u - 0.02f), dy = tailY(u) - tailY(u - 0.02f), dz = tailZ(u) - tailZ(u - 0.02f); if (len(dx, dy, dz) < 1e-4f) dy = 1;
            front(dx, dy, dz, (dz < 0 && dy > 0 ? PI : 0) + 0.42f - 0.30f * strike); put(m, DragonAModels.SCYTHE, tailX(u), tailY(u), tailZ(u), S * out, 0, 0, 0);
        }
        float hole = span(t, 0, 4, 40, 49);                                                                // where it comes out of the ground
        for (int i = 0; i < 5; i++) { float a = i * 1.2566f + 0.5f; front(cos(a), 0.75f * hole, sin(a), 0.3f); put(m, i % 2 == 0 ? DragonAModels.SLAB_A : DragonAModels.SLAB_B, cos(a) * 1.15f, -0.55f + 0.62f * hole, -1.6f + sin(a) * 1.15f, 0.72f * hole); smoke(m, i, cos(a) * 1.2f, 0.2f, -1.6f + sin(a) * 1.2f, 0.95f, 0.9f, clamp((t - i * 0.6f) / 13), DUST, 0.7f); }
        if (hit <= 0) { m.hold(-1); return; }
        float open = ease(hit / 4), close = smooth((t - 40) / 9), heat = 1 - smooth((hit - 3) / 20);
        m.sign(CRACK, false, 0, low + 0.05f, far, 0, 1, 0, 6.0f * open, 0.4f, alpha(SOOT, 1 - close)); m.sign(CRACK, true, 0, low + 0.07f, far, 0, 1, 0, 5.8f * open, 0.4f, alpha(FIRE, heat));
        for (int i = 0; i < 13; i++) {                                                                     // slabs of turf stand up round the blade, the inner ones steeper
            boolean in = i < 5; float a = in ? i * 1.2566f + 0.3f : (i - 5) * 0.7854f, r = in ? 1.7f : 3.7f, late = in ? 0 : 1.2f, h = ease((hit - late) / 3) * (1 - close), kick = 0.5f * sin(PI * clamp((hit - late) / 6)), s = (in ? 1.05f : 1.25f) * (0.85f + 0.3f * rnd(i, 5)); if (h <= 0) continue;
            front(cos(a), (in ? 0.95f : 0.55f) * h, sin(a), 0.35f * (rnd(i, 6) - 0.5f)); put(m, i % 2 == 0 ? DragonAModels.SLAB_A : DragonAModels.SLAB_B, cos(a) * r, low - 0.45f + (in ? 0.72f : 0.52f) * h + kick * 0.7f, far + sin(a) * r, s);
        }
        m.hold(8); rubble(m, DragonAModels.ROCK, DragonAModels.ROCK, 3, 0, 0.3f, 8, 0.8f, 4.6f, 1.0f, 0.55f, 9, clamp(hit / 15)); embers(m, m.some(14, 7), 5, 0, 0.4f, 8, 4.4f, 3.2f, 0.13f, clamp(hit / 14));
        for (int i = 0; i < 10; i++) { float a = i * 0.6283f, r = 1.2f + 3.4f * ease(hit / 9); smoke(m, i, cos(a) * r, 0.2f, 8 + sin(a) * r, 1.5f, 1.2f, clamp((hit - 0.2f * i) / 17), i % 3 == 0 ? SMOKY : DUST, 0.75f); }
        m.hold(-1);
    }

    // ------------------------------------------------------------------ Crossed Claws
    /** The way of a hand (s = 1 the left one): out wide and high, then down across the front. 0..1 of the blow; what comes back lies in {@link #hx}. */
    private static float hx, hy, hz, gx, gy, gz;
    private static void way(int s, float u) {
        float a = mix(1.05f, -1.05f, u); hx = s * 3.3f * sin(a) + s * 0.25f; hy = 1.80f + 2.05f * sin(a) + (s > 0 ? 0.18f : 0); hz = 1.7f + 2.1f * cos(a) + (s > 0 ? 0.35f : 0);
        gx = -s * 3.3f * cos(a); gy = -2.05f * cos(a); gz = 2.1f * sin(a);
    }
    private static final float[] FAN = {-0.50f, -0.17f, 0.17f, 0.50f};
    /** Two great scaled hands reach out from left and right, spread their black claws and cross in front; eight molten grooves stay in the air and drip. */
    private static void claws(MagicMesh m, float t) {
        float come = ease((t - 0.5f) / 7), u = (float) Math.pow(clamp((t - 8.5f) / 6.5f), 2), S = 1.0f, after = smooth((t - 15) / 9), gone = clamp((t - 18) / 9);
        for (int s = -1; s <= 1; s += 2) {
            if (come > 0 && gone < 1) {
                way(s, -0.10f * (1 - u) * smooth((t - 5) / 4) + 0.60f * u + 0.28f * smooth((t - 14.5f) / 5)); float ax = s * mix(0.55f, -0.35f, u), ay = mix(0.55f, -0.10f, u), px = hx, py = hy, pz = hz; rise(ax, ay, 1, gx, gy, gz);
                float bx = sx, by = sy, bz = sz, cx = ux, cy = uy, cz = uz, dx = fx, dy = fy, dz = fz, back = 3.0f * (1 - come), ex = px - cx * (3.0f * S + back), ey = py - cy * (3.0f * S + back), ez = pz - cz * (3.0f * S + back), hot = 0.7f * (1 - come) + 0.6f * gone;
                put(m, DragonAModels.PALM, ex, ey, ez, S, hot, FIRE, gone);
                for (int k = 0; k < 5; k++) {                                                            // four fingers and a thumb, each bent in two joints; open before the blow, hooked in it
                    float curl = mix(-0.10f, 0.42f, smooth((t - 8) / 5)) + 0.05f * sin(t * 0.5f + k), side = k < 4 ? FAN[k] * (1.10f - 0.35f * u) : 0; float fx0, fy0, fz0, rx, ry, rz;
                    if (k < 4) { fx0 = FAN[k]; fy0 = 2.98f; fz0 = -0.06f; } else { fx0 = -s * 0.62f; fy0 = 2.15f; fz0 = 0.12f; side = -s * 0.95f; curl += 0.25f; }
                    float ox = ex + (bx * fx0 + cx * fy0 + dx * fz0) * S, oy = ey + (by * fx0 + cy * fy0 + dy * fz0) * S, oz = ez + (bz * fx0 + cz * fy0 + dz * fz0) * S, c = cos(side) * cos(curl), q = sin(side) * cos(curl), w = sin(curl);
                    rx = bx * q + cx * c + dx * w; ry = by * q + cy * c + dy * w; rz = bz * q + cz * c + dz * w; rise(rx, ry, rz, dx, dy, dz); float len = k == 4 ? 0.85f : k == 1 || k == 2 ? 1.12f : 1.0f; put(m, DragonAModels.FINGER, ox, oy, oz, S * len, hot, FIRE, gone);
                    ox += rx * 0.66f * S * len; oy += ry * 0.66f * S * len; oz += rz * 0.66f * S * len; curl += 0.35f + 0.25f * u; c = cos(side) * cos(curl); q = sin(side) * cos(curl); w = sin(curl); rx = bx * q + cx * c + dx * w; ry = by * q + cy * c + dy * w; rz = bz * q + cz * c + dz * w; rise(rx, ry, rz, dx, dy, dz); put(m, DragonAModels.CLAW, ox, oy, oz, S * len, hot, FIRE, gone);
                }
                for (int k = 0; k < 4; k++) { float f = frac(t * 0.10f + k * 0.25f); smoke(m, k, ex + 0.4f * cos(k * 1.6f), ey - 0.4f + 0.3f * sin(k * 1.6f), ez, 0.95f, 0.6f, f, k % 2 == 0 ? SMOKY : SOOT, 0.75f * come * (1 - gone)); flame(m, k, t, ex + 0.35f * cos(k * 1.6f), ey + 0.2f * sin(k * 1.6f), ez, cx + 0.5f * bx * (k - 1.5f), cy + 0.5f, cz, 1.1f * come * (1 - gone), 0.34f, 1 - gone); }
            }
            float cut = clamp((0.60f * u + 0.28f * smooth((t - 14.5f) / 5) - 0.10f) / 0.74f), cool = smooth((t - 17) / 15), on = 1 - smooth((t - 29) / 9); if (cut <= 0 || on <= 0) continue;
            for (int k = 0; k < 4; k++) for (int p = 0; p < 2; p++) {                                        // the grooves: a burnt body with a molten line in it
                for (int j = 0; j <= 7; j++) {
                    float f = j / 7f * cut, v = mix(0.12f + 0.06f * ((k * 2 + (s > 0 ? 1 : 0)) % 4), 0.94f - 0.05f * ((k * 3 + 1) % 4), f); way(s, v); float ax = s * mix(0.55f, -0.35f, v), ay = mix(0.55f, -0.10f, v); rise(ax, ay, 1, gx, gy, gz); float fan = FAN[k] * (2.05f - 1.25f * f), y = 1.55f, w = sin(PI * (0.04f + 0.92f * (float) Math.pow(j / 7f, 1.5f))) * (1 - 0.35f * cool);
                    m.point(hx + sx * fan + ux * y, hy + sy * fan + uy * y - 0.10f * cool, hz + sz * fan + uz * y + 0.15f, (p == 0 ? 0.33f : 0.14f) * w, alpha(p == 0 ? blend(DEEP, SOOT, 0.3f + 0.6f * cool) : blend(FIRE, RED, cool), on));
                }
                m.ribbon(p == 0 ? RIBBON : STREAK, false, p == 0 ? 1.5f : 0.6f, 0);
            }
            for (int i = 0, n = m.some(9, 5); i < n; i++) {                                                   // fire drips out of them
                float f = frac((t - 14) / 9 + i * 0.618f), v = 0.2f + 0.65f * rnd(i, 4 + s); if (t < 14) continue; way(s, v); rise(s * mix(0.55f, -0.35f, v), mix(0.55f, -0.10f, v), 1, gx, gy, gz); float fan = FAN[i % 4] * (2.05f - 1.25f * v), X = hx + sx * fan + ux * 1.3f, Y = hy + sy * fan + uy * 1.3f, Z = hz + sz * fan + uz * 1.3f, y = Y * (1 - f * f);
                m.streak(LICK, false, X, y, Z, 0, 0.42f, 0, 0.13f * (1 - 0.4f * f), alpha(AMBER, on), alpha(RED, on)); if (y < 0.5f) flame(m, i, t, X, 0, Z, 0, 1, 0, 0.55f * on, 0.22f, on);
            }
        }
        float hit = t - 14; if (hit > 0) { embers(m, m.some(16, 8), 2, 0, 1.5f, 4.4f, 3.2f, 2.0f, 0.13f, clamp(hit / 14)); float f = 1 - clamp(hit / 5); m.light(0, 1.6f, 4.2f, 2.2f * f, AMBER, 0.7f * f); }
    }

    // ------------------------------------------------------------------ Coal Spit
    private static final float[] MARKS = {-2.6f, 9.0f, 0.4f, 11.0f, 3.0f, 8.0f};
    private static float hop(float a, float b, float f, float up) { return mix(a, b, f) + up * 4 * f * (1 - f); }
    /** A dragon's neck of horn and scale rises over the shoulder, coughs three times; lumps of glowing coal roll through the air on thick smoke and burst on the foes. */
    private static void spit(MagicMesh m, float t) {
        float up = ease((t - 0.5f) / 7) * (1 - smooth((t - 33) / 10)), gone = clamp((t - 34) / 9), cough = 0, X = 1.05f, k0 = 0; int n = m.places < 0 ? 3 : Math.min(3, m.places), aim = 0;
        for (int i = 0; i < 3; i++) { float e = t - 11 - 5 * i; if (e > -3) aim = i; cough = Math.max(cough, e < 0 ? 0 : 1 - smooth((e - 0.5f) / 3.5f)); k0 = Math.max(k0, span(e, -4, -0.6f, 0, 0.8f)); }
        float ax = n == 0 ? 0 : m.places < 0 ? MARKS[aim * 2] : m.place[aim % n * 3], az = n == 0 ? 9 : m.places < 0 ? MARKS[aim * 2 + 1] : m.place[aim % n * 3 + 2], l = 1 / Math.max(1, len(ax, 0, az)); ax = clamp(ax * l * 0.8f + 0.5f) * 1.6f - 0.8f; az = 1;
        float hy0 = mix(0.4f, 2.75f, up) + 0.18f * k0, hz0 = 0.75f - 0.40f * k0 + 0.45f * cough, S = 0.86f * (0.35f + 0.65f * up);
        if (up > 0.02f && gone < 1) {
            for (int i = 0; i < 5; i++) {
                float a = i / 5f, b = (i + 1) / 5f, x0 = bez(0.75f, 1.15f, 1.25f, X, a), y0 = bez(-0.2f, 1.3f, 3.0f, hy0 + 0.1f, a), z0 = bez(-1.2f, -1.9f, -1.1f, hz0 - 0.4f, a), dx = bez(0.75f, 1.15f, 1.25f, X, b) - x0, dy = bez(-0.2f, 1.3f, 3.0f, hy0 + 0.1f, b) - y0, dz = bez(-1.2f, -1.9f, -1.1f, hz0 - 0.4f, b) - z0;
                front(dx, dy, dz, dz < 0 && dy > 0 ? PI : 0); put(m, DragonAModels.NECK, x0, y0, z0, len(dx, dy, dz) * 1.08f * (0.5f + 0.5f * up), 0.5f * (1 - up), FIRE, gone);
            }
            float jaw = 0.10f + 0.62f * cough + 0.10f * k0, nod = 0.10f * k0 - 0.06f * cough; front(ax, nod + 0.30f * cough, az, 0); put(m, DragonAModels.SPIT_UP, X, hy0, hz0, S, 0.5f * (1 - up), FIRE, gone); front(ax, nod - jaw, az, 0); put(m, DragonAModels.SPIT_LOW, X, hy0 - 0.06f * S, hz0 + 0.02f, S, 0.5f * (1 - up), FIRE, gone);
            float g = k0 * 0.9f + cough * 0.6f; m.light(X + ax * 0.75f, hy0 - 0.12f, hz0 + 0.95f, 0.75f * g, AMBER, 0.8f * g);                                                               // the glow in its throat
            for (int i = 0; i < 4; i++) { float a = i * 1.57f; smoke(m, i, 0.75f + 0.5f * cos(a), 0.1f, -1.2f + 0.5f * sin(a), 0.85f, 0.6f, frac(t / 12 + i * 0.25f), SMOKY, 0.7f * up); }
        }
        for (int i = 0; i < 3; i++) {
            float go = 11.6f + 5 * i, land = 16 + 5 * i, f = (t - go) / (land - go), e = t - land; if (f <= 0) continue;
            int at = n == 0 ? 0 : i % n; float tx = n == 0 ? (i - 1) * 1.5f : m.places < 0 ? MARKS[at * 2] : m.place[at * 3], ty = n == 0 || m.places < 0 ? 1.0f : m.place[at * 3 + 1] + 1.0f, tz = n == 0 ? 9 : m.places < 0 ? MARKS[at * 2 + 1] : m.place[at * 3 + 2], mx = X + 0.5f, my = 2.75f, mz = 2.0f, arch = 0.6f; mx = X + ax * 0.9f;
            for (int j = 0; j < 9; j++) { float q = (j + 0.5f) / 9; if (q < f) { float old = clamp((f - q) * 0.55f + Math.max(0, e) / 11); smoke(m, i * 7 + j, mix(mx, tx, q) + 0.9f * (rnd(j, i) - 0.5f), hop(my, ty, q, arch) + 0.8f * (rnd(j, i + 3) - 0.5f) + 0.7f * old, mix(mz, tz, q) + 0.5f * (rnd(j, i + 6) - 0.5f), 0.50f + 0.45f * rnd(j, i + 9) + 0.9f * old, 0.9f, old, j % 3 == 0 ? SOOT : SMOKY, 0.80f); } }       // the smoke it rolls on
            if (f < 1) {
                float x = mix(mx, tx, f), y = hop(my, ty, f, arch), z = mix(mz, tz, f), dx = tx - mx, dy = ty - my + arch * 4 * (1 - 2 * f), dz = tz - mz; for (int k = 0; k < 4; k++) flame(m, k + i, t, x + 0.22f * cos(k * 1.6f), y + 0.22f * sin(k * 1.6f), z, -dx, -dy + 0.12f * (k - 1.5f) * len(dx, dy, dz), -dz, 1.9f, 0.42f, 1);
                front(dx, dy, dz, 0); float a = t * 0.9f + i, c = cos(a), s = sin(a), q = uy * c + fy * s; float vx = ux * c + fx * s, vz = uz * c + fz * s; fx = fx * c - ux * s; fy = fy * c - uy * s; fz = fz * c - uz * s; ux = vx; uy = q; uz = vz; put(m, DragonAModels.COAL, x, y, z, 1.30f * smooth(f * 5)); m.halo(x, y, z, 0.3f, 1.2f, alpha(FIRE, 0.5f));
            } else if (e < 18) {
                float o = e / 18; rubble(m, DragonAModels.CHIP, DragonAModels.CHIP, i * 5, tx, ty, tz, 0.3f, 2.2f, 0.7f, 0.75f, 7, clamp(e / 14)); embers(m, m.some(12, 6), i * 3, tx, ty, tz, 2.2f, 1.9f, 0.14f, clamp(e / 13));
                float h = ease(e / 3) * (1 - smooth((e - 7) / 10)); for (int k = 0; k < 7; k++) { float a = k * 0.8976f + i; flame(m, k + i, t, tx + 0.45f * cos(a), ty - 0.95f, tz + 0.45f * sin(a), 0.35f * cos(a), 1, 0.35f * sin(a), (1.5f + 0.9f * rnd(k, i)) * h, 0.44f, h * 1.2f); }
                for (int k = 0; k < 3; k++) smoke(m, k + i, tx + (k - 1) * 0.5f, ty + 0.6f, tz, 1.1f, 1.6f, clamp((e - 1 - k) / 16), SOOT, 0.8f); float b = 1 - clamp(e / 4); m.light(tx, ty, tz, 1.8f * b, AMBER, 0.8f * b);
            }
        }
    }

    // ------------------------------------------------------------------ Jaw Snare
    /** One half of the trap, opened by {@code a} from shut: bone, and teeth of see-through gold light. */
    private static void half(MagicMesh m, boolean upper, float z, float y, float a, float s, float in, float gone) {
        float c = cos(a), d = sin(a), w = upper ? 1 : -1; sx = w; sy = 0; sz = 0; fx = 0; fy = d; fz = w * c; ux = 0; uy = c; uz = -w * d; float hot = 0.35f * (1 - in) + 0.6f * gone;
        put(m, upper ? DragonAModels.SNARE_UP : DragonAModels.SNARE_LOW, 0, y, z, s, hot, AMBER, gone); Props.Model f = upper ? DragonAModels.FANGS_UP : DragonAModels.FANGS_LOW; if (gone >= 1) return;
        ghost(m, f, 0, y, z, s, 0xFFFFB428, gone); Props.thing(m, SIGN_DRAGONA, f, 0, y, z, ux, uy, uz, sx, sy, sz, s * 0.995f, -99, 99, 1, 0.94f, 0xFFFFD050, gone);
    }
    /** A trap that is a dragon's bite opens flat in the grass round the foe, snaps shut upright with teeth of gold light, drags its catch to the caster and chews once. */
    private static void snare(MagicMesh m, float t) {
        float D = 8 + reach(m), low = reachY(m), in = ease((t - 0.5f) / 9), snap = (float) Math.pow(clamp((t - 15) / 3), 1.8), pull = smooth((t - 21) / 12), chew = span(t, 34, 38.2f, 38.5f, 41), gone = clamp((t - 42) / 9), z = mix(D, Math.min(D, 2.7f), pull), y = low * (1 - pull) + mix(-0.75f, 0.26f, in), s = 0.80f * (0.55f + 0.45f * in);
        float a = mix(0.02f - 0.10f * smooth((t - 10) / 4), 1.40f, snap) - 0.09f * sin((t - 18) * 1.5f) * (1 - clamp((t - 18) / 5)) * clamp((t - 18) * 2) - 0.55f * chew;
        if (in > 0 && gone < 1) { half(m, true, z, y, a, s, in, gone); half(m, false, z, y, a, s, in, gone); }
        float on = in * (1 - gone); m.halo(0, y + 0.8f, z, 0.8f, 2.4f, alpha(GOLD, 0.40f * on));
        for (int i = 0; i < 8; i++) { float g = i * 0.785f; smoke(m, i, cos(g) * 1.5f, low + 0.1f, D + sin(g) * 1.5f, 0.8f, 0.5f, clamp((t - 0.3f * i) / 12), DUST, 0.7f); if (t > 18) smoke(m, i, cos(g) * (0.9f + 1.2f * ease((t - 18) / 8)), low + 0.1f, D + sin(g) * (0.9f + 1.2f * ease((t - 18) / 8)), 0.9f, 0.6f, clamp((t - 18) / 12), DUST, 0.8f); }
        if (t > 18) { embers(m, m.some(14, 7), 4, 0, low + 1.9f, D, 2.0f, 1.4f, 0.11f, clamp((t - 18) / 12)); float f = 1 - clamp((t - 18) / 5); m.light(0, low + 1.3f, D, 2.2f * f, GOLD, 0.7f * f); }
        if (pull > 0 && t < 51) for (int w = -1; w <= 1; w += 2) {                                               // two furrows where the hinges dragged through the turf
            float left = 1 - smooth((t - 41) / 10), x = w * 0.95f; for (int j = 0; j <= 6; j++) m.point(x + 0.06f * sin(j * 2.2f + w), mix(low, 0, j / 6f * pull) + 0.05f, mix(D, z, j / 6f), 0.24f * (j == 0 ? 0.3f : 1), alpha(0xFF4A2C16, left)); m.blade(RIBBON, false, 3, 0, 1, 0, 0);
            if (pull < 1) for (int k = 0; k < 3; k++) smoke(m, k, x + 0.3f * w, y - 0.1f, z + 0.5f * k, 0.6f, 0.5f, frac(t * 0.12f + k * 0.33f), DUST, 0.75f * sin(PI * pull));
        }
        if (t > 41 && t < 50) { embers(m, 10, 9, 0, 1.6f, z, 1.6f, 1.2f, 0.11f, clamp((t - 41) / 9)); }
        m.hold(-1);
    }

    // ------------------------------------------------------------------ King Silencer
    /** The head of the ancient dragon with its beard of horns rises over the caster and roars: the air runs out in thick shells, the grass lies flat, small crowns fall and roll. */
    private static void king(MagicMesh m, float t) {
        float up = ease((t - 0.5f) / 11), sink = smooth((t - 44) / 11), gone = clamp((t - 43) / 11), roar = span(t, 16, 18.5f, 36, 42), draw = span(t, 9, 14, 15, 18), shake = roar * 0.05f * sin(t * 2.6f), S = 1.12f, hy = mix(-1.0f, 4.15f, up) - 0.8f * sink + shake + 0.15f * draw, hz = 0.25f - 0.45f * draw + 0.55f * roar;
        if (up > 0.02f && gone < 1) {
            for (int i = 0; i < 6; i++) {
                float a = i / 6f, b = (i + 1) / 6f, y0 = bez(-0.6f, 1.8f, 4.6f, hy, a), z0 = bez(-1.6f, -3.4f, -2.7f, hz - 0.65f, a), dy = bez(-0.6f, 1.8f, 4.6f, hy, b) - y0, dz = bez(-1.6f, -3.4f, -2.7f, hz - 0.65f, b) - z0; if (y0 < -0.9f) continue;
                front(0, dy, dz, dz < 0 ? PI : 0); put(m, DragonAModels.KING_NECK, 0, y0, z0, Math.max(1.35f, len(0, dy, dz) * 1.10f), 0.4f * (1 - up), FIRE, gone);
            }
            float nod = -0.16f + 0.16f * draw + 0.34f * roar; front(shake, nod, 1, 0); put(m, DragonAModels.KING_HEAD, 0, hy, hz, S, 0.4f * (1 - up), FIRE, gone); front(shake, nod - 0.10f - 0.85f * roar, 1, 0); put(m, DragonAModels.KING_JAW, 0, hy - 0.12f, hz - 0.05f, S, 0.4f * (1 - up), FIRE, gone);
            float g = 0.25f * draw + 0.5f * roar; m.light(0, hy - 0.25f, hz + 1.5f, 1.3f, FIRE, g * (1 - gone));
        }
        for (int i = 0; i < 6; i++) { float a = i * 1.047f; smoke(m, i, 1.0f * cos(a), 0.2f, -1.7f + 1.0f * sin(a), 1.2f, 0.9f, frac(t / 14 + i / 6f), SMOKY, 0.75f * up * (1 - gone)); }
        for (int k = 0; k < 3; k++) {                                                                       // the roar: shells of shaken air, thick at the rim, one after the other
            float e = clamp((t - 17.5f - 5.5f * k) / 15), o = 1 - (1 - e) * (1 - e) * 0.9f - 0.1f * (1 - e), r = 2.0f + 8.0f * o, late = clamp((e - 0.6f) / 0.4f), on = 0.74f * (1 - late * late) * clamp(e * 5); if (e <= 0 || e >= 1) continue;
            for (int i = 0; i < 4; i++) { float far = r * (0.80f + 0.34f * rnd(i, k + 50)), h = (2.2f + 1.4f * o) * (0.75f + 0.5f * rnd(i, k + 60)); gust(m, 0, 0.05f, 0.3f, i * 1.571f + 0.6f * k + 0.5f * rnd(i, k + 70), 0.70f + 0.2f * rnd(i, k), far, 0, far * 0.93f + 0.25f, h * 0.6f, far * 0.72f, h, frac(t * 0.05f + i * 0.3f), alpha(k % 2 == 0 ? AIR : 0xFFC09058, on)); }
        }
        for (int i = 0, n = m.some(18, 10); i < n; i++) {                                                    // grass: it lies down as the first shell passes
            float a = i * 2.4f, r = 2.0f + 6.6f * (float) Math.sqrt((i + 0.5f) / n), x = cos(a) * r, z = 0.3f + sin(a) * r, tall = ease((t - 2 - 5 * rnd(i, 3)) / 6) * (1 - smooth((t - 46 - 6 * rnd(i, 4)) / 6)), lie = smooth((t - 17.5f - 0.7f * r) / 2.5f) * (1 - 0.7f * smooth((t - 40) / 9)), bend = 1.35f * lie + 0.10f * sin(t * (roar > 0.1f ? 1.9f : 0.3f) + i); if (tall <= 0) continue;
            rise(cos(a) * sin(bend), cos(bend), sin(a) * sin(bend), cos(a), 0, sin(a)); put(m, DragonAModels.TUFT, x, 0, z, (1.0f + 0.5f * rnd(i, 5)) * tall);
        }
        for (int i = 0; i < 4; i++) {                                                                      // the crowns of lesser kings
            float a = i * 1.571f + 0.5f, r = 3.4f + 1.6f * rnd(i, 7), b = 18.5f + 0.7f * r * 0.8f, e = t - b, f = clamp(e / 6), on = smooth((t - b + 5) / 4) * (1 - smooth((t - 49 - i * 0.6f) / 5)), go = 2.2f * smooth((e - 5) / 15); if (on <= 0) continue;
            float y = 2.05f * (1 - f * f) + 0.5f * sin(PI * clamp((e - 6) / 5)) * (1 - clamp((e - 6) / 5)), rol = go / 0.54f, flat = smooth((e - 19) / 5), d = r + go, x = cos(a) * d, z = 0.3f + sin(a) * d;
            if (e < 6) rise(cos(a) * f, 1 - 0.8f * f, sin(a) * f, -sin(a), 0, cos(a)); else { float w = 1 - flat; rise(-sin(a) * w, 0.15f + flat, cos(a) * w, cos(a) * cos(rol), -sin(rol), sin(a) * cos(rol)); y += 0.51f * w; }
            put(m, DragonAModels.CROWNLET, x, y + 0.01f, z, 1.5f * on);
        }
        for (int i = 0; i < 12; i++) { float a = i * 2.4f, e = t - 18, r = 1.5f + (3.5f + 3.6f * rnd(i, 41)) * ease(e / 18); smoke(m, i, cos(a) * r, 0.2f, 0.3f + sin(a) * r, 0.8f + 0.9f * rnd(i, 42), 0.6f, clamp((e - i * 0.2f) / 20), DUST, 0.6f); }
    }

    // ------------------------------------------------------------------ Hoard Warmth
    private static final float[] FRIENDS = {-3.6f, 1.6f, 3.4f, 3.4f, -2.2f, 5.6f};
    /** A nest of gold with a little dragon asleep round a fire settles before the caster; with every breath warm light goes over the ground to the friends, and a coin glows over each. */
    private static void warmth(MagicMesh m, float t) {
        final float Z = 2.7f; float in = ease((t - 0.5f) / 10), out = smooth((t - 55) / 10), here = in * (1 - out), y = -1.0f * (1 - in) - 1.1f * out, breath = 0.5f - 0.5f * cos((t - 10) * TAU / 20), burn = smooth((t - 11) / 7) * (1 - smooth((t - 53) / 7)), S = 1.0f;
        if (here > 0) {
            front(0.25f, 0, 1, 0); put(m, DragonAModels.NEST, 0, y, Z, S, 0.35f * (1 - in), GOLD, 0);
            float small = smooth((t - 4) / 8) * (1 - out); front(-0.35f, 0, 1, 0); float b = 1 + 0.075f * breath; ux *= b; uy *= b; uz *= b; put(m, DragonAModels.DRAGONET, 0, y + 0.34f, Z, 1.22f * small, 0.07f + 0.09f * breath * burn, AMBER, 0);
            for (int i = 0; i < 5; i++) { float a = i * 1.2566f, r = i == 0 ? 0 : 0.24f; flame(m, i, t * 0.6f, cos(a) * r, y + 0.40f, Z + sin(a) * r, 0.12f * cos(a), 1, 0.12f * sin(a), (i == 0 ? 1.75f : 1.15f) * burn * (0.85f + 0.25f * breath), i == 0 ? 0.52f : 0.36f, burn * 1.2f); }
            m.halo(0, y + 1.0f, Z, 0.8f, 2.8f * burn * (0.8f + 0.3f * breath), alpha(AMBER, 0.55f * burn));
        }
        for (int i = 0; i < 9; i++) {                                                                      // coins roll in while the nest is laid
            float e = clamp((t - 0.5f * i) / 9), a = i * 2.4f, r = 3.6f * (1 - ease(e)) + 1.7f; if (e <= 0 || e >= 1) continue; rise(sin(a), 0.2f, -cos(a), cos(a) * cos(e * 9), sin(e * 9), sin(a) * cos(e * 9)); put(m, DragonAModels.COIN, cos(a) * r, 0.36f * smooth(e * 5), Z + sin(a) * r, 0.7f * smooth(e * 5));
        }
        int n = m.places < 0 ? 3 : Math.min(4, m.places);
        for (int k = 0; k < 3; k++) {                                                                      // each breath: warm light that creeps over the ground, thick and slow, in folds
            float e = clamp((t - 18 - 14 * k) / 16), o = ease(e), on = sin(PI * Math.min(1, e * 1.05f)); if (e <= 0 || e >= 1) continue;
            m.sign(SOFT, true, 0, 0.09f, Z, 0, 1, 0, 2 + 6.5f * o, 0, alpha(FIRE, 0.50f * on));
            for (int i = 0; i < 5; i++) { float far = 0.62f + 0.42f * rnd(i, k + 80); gust(m, 0, 0.04f, Z, i * 1.257f + 0.5f * k + 0.5f * rnd(i, k + 90), 0.45f + 0.18f * rnd(i, k + 85), (1.5f + 1.2f * o) * far, 0.06f, (1.9f + 3.6f * o) * far, 0.50f, (2.1f + 6.4f * o) * far, 0.05f, frac(t * 0.03f + i * 0.3f), alpha(k % 2 == 0 ? AMBER : FIRE, 0.78f * Math.min(1, 1.5f * on))); }
            for (int i = 0; i < n; i++) {                                                                     // and carries sparks of it to every friend
                float gx = m.places < 0 ? FRIENDS[i * 2] : m.place[i * 3], gy0 = m.places < 0 ? 0 : m.place[i * 3 + 1], gz0 = m.places < 0 ? FRIENDS[i * 2 + 1] : m.place[i * 3 + 2];
                for (int j = 0; j < 5; j++) { float q = clamp(e * 1.7f - 0.12f * j); if (q <= 0 || q >= 1) continue; float side = 0.4f * sin(q * 5 + j * 2 + i); m.streak(LICK, false, gx * q + side, gy0 * q + 0.5f + 1.1f * sin(PI * q), Z + (gz0 - Z) * q + side, gx * 0.10f, 0.35f * cos(PI * q), (gz0 - Z) * 0.10f, 0.17f, alpha(FIRE, sin(PI * q) * 1.5f), alpha(YELLOW, sin(PI * q) * 1.5f)); }
            }
        }
        for (int i = 0; i <= n; i++) {
            boolean self = i == n; float x = self ? 0 : m.places < 0 ? FRIENDS[i * 2] : m.place[i * 3], gy = self || m.places < 0 ? 0 : m.place[i * 3 + 1], z = self ? 0 : m.places < 0 ? FRIENDS[i * 2 + 1] : m.place[i * 3 + 2], on = smooth((t - 22 - i) / 5) * (1 - smooth((t - 56) / 7)); if (on <= 0) continue;
            float Y = gy + (self ? 3.35f : 2.75f) + 0.07f * sin(t * 0.15f + i), a = t * 0.11f + i; if (self && m.places >= 0 && n > 0) { Y = 3.35f; }
            m.halo(x, Y, z, 0.4f, 1.1f * on, alpha(AMBER, 0.6f * on)); rise(cos(a), 0.12f, sin(a), 0, -1, 0); put(m, DragonAModels.COIN, x, Y, z, 0.80f * on, 0.12f + 0.12f * breath, YELLOW, 0);
            for (int k = 0; k < 4; k++) { float f = frac(t * 0.045f + k * 0.25f), w = k * 1.57f + 1.5f * f + i; m.streak(LICK, false, x + 0.55f * cos(w), gy + 0.15f + 2.0f * f, z + 0.55f * sin(w), 0, 0.34f, 0, 0.12f, alpha(FIRE, on * sin(PI * f)), alpha(YELLOW, on * sin(PI * f))); }
        }
    }
}
