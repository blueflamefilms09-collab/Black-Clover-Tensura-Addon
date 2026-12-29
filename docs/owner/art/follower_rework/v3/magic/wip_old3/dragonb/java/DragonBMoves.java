package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;
import static com.newuniverse.nusmp.vfx.client.follower.magic.DragonBModels.*;

/**
 * The second set of attacks of the Primordial Dragon: old bones, moonstone, sea water, lava and dead kings' gold really built ({@link DragonBModels}, from Blender), set in the first fire.
 * The poses are in docs/owner/art/follower_rework/primordial_dragon/effects; the moments here follow them. Render thread only, nothing is allocated while drawing.
 */
final class DragonBMoves {
    private DragonBMoves() {}

    static final java.util.Set<String> MOVES = java.util.Set.of("primordial_nest_of_dusk", "primordial_moonfall_bite", "primordial_shard_flock", "primordial_tidal_grip", "primordial_crescent_guard", "primordial_pearl_fang", "primordial_kindle_the_age", "primordial_last_ember", "primordial_true_shape", "primordial_dead_crowns", "primordial_age_coil");
    private static final int SOOT = 0xFF140A08, BLOOD = 0xFF5E1208, RED = 0xFFC22A0C, ORANGE = 0xFFFF7A14, GOLD = 0xFFFFC040, CREAM = 0xFFFFF0C0, SMOKED = 0xFF3A2A26, ASH = 0xFF6E5A50, EARTH = 0xFF6A4A30, SILVER = 0xFFDCEBFA, STEEL = 0xFF6E90C0, NIGHT = 0xFF22345E, SEA = 0xFF0E4A70, DEEP = 0xFF082A44, SPRAY = 0xFFC8F2F6, AMBER = 0xFFFFA024, BROWN = 0xFF7A3206;
    private static final float TAU = 6.2832f, PI = 3.1416f;

    static boolean draw(String move, MagicMesh m, float t) {
        switch (move) {
            case "primordial_nest_of_dusk" -> nest(m, t);
            case "primordial_moonfall_bite" -> moonfall(m, t);
            case "primordial_shard_flock" -> flock(m, t);
            case "primordial_tidal_grip" -> tide(m, t);
            case "primordial_crescent_guard" -> guard(m, t);
            case "primordial_pearl_fang" -> fang(m, t);
            case "primordial_kindle_the_age" -> kindle(m, t);
            case "primordial_last_ember" -> ember(m, t);
            case "primordial_true_shape" -> shape(m, t);
            case "primordial_dead_crowns" -> crowns(m, t);
            case "primordial_age_coil" -> coil(m, t);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ small parts all of them use
    /** The way a thing is turned: side, up and front. */
    private static float sx, sy, sz, ux, uy, uz, fx, fy, fz;
    private static void axes(float a, float b, float c, float d, float e, float f) { sx = a; sy = b; sz = c; ux = d; uy = e; uz = f; fx = sy * uz - sz * uy; fy = sz * ux - sx * uz; fz = sx * uy - sy * ux; }
    /** Front along (sin a, 0, cos a), then leaned: its top goes to the front by {@code lean}. */
    private static void face(float a, float lean) { float c = cos(a), s = sin(a), p = cos(lean), q = sin(lean); axes(c, 0, -s, s * q, p, c * q); }
    /** Rolls round its own front: the top goes to its side by {@code a}. */
    private static void roll(float a) { float c = cos(a), s = sin(a), x = sx, y = sy, z = sz; axes(x * c - ux * s, y * c - uy * s, z * c - uz * s, ux * c + x * s, uy * c + y * s, uz * c + z * s); }
    /** Nods round its own side: the top goes to its front by {@code a}. */
    private static void nod(float a) { float c = cos(a), s = sin(a); axes(sx, sy, sz, ux * c + fx * s, uy * c + fy * s, uz * c + fz * s); }
    /** Turns round its own up. */
    private static void spin(float a) { float c = cos(a), s = sin(a); axes(sx * c + fx * s, sy * c + fy * s, sz * c + fz * s, ux, uy, uz); }
    /** Its up along a direction, its front as near as it goes to the hint. */
    private static void stand(float dx, float dy, float dz, float hx, float hy, float hz) {
        float l = 1 / Math.max(1e-4f, (float) Math.sqrt(dx * dx + dy * dy + dz * dz)); dx *= l; dy *= l; dz *= l;
        float x = dy * hz - dz * hy, y = dz * hx - dx * hz, z = dx * hy - dy * hx; l = (float) Math.sqrt(x * x + y * y + z * z); if (l < 1e-3f) { x = 1; y = 0; z = 0; l = 1; }
        axes(x / l, y / l, z / l, dx, dy, dz);
    }
    /** Its front along a direction, its back up. */
    private static void aim(float dx, float dy, float dz) { stand(dx, dy, dz, 0, 1, 0); axes(-sx, -sy, -sz, fx, fy, fz); }
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float scale, float hot, int light, float gone) { if (scale > 0.01f) Props.thing(m, KIT_DRAGONB, d, x, y, z, ux, uy, uz, sx, sy, sz, scale, -99, 99, 1, hot, light, gone); }
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float scale) { put(m, d, x, y, z, scale, 0, 0, 0); }
    private static void tumble(float a, float b, float c) { face(a, b); roll(c); }

    /** A tongue of the first fire, painted: it stands on a place, turned to you, bends as it burns; {@code lean} pushes its tip along x z. */
    private static void tongue(MagicMesh m, float t, int k, float x, float y, float z, float high, float leanX, float leanZ, int tint) {
        if (high < 0.06f) return;
        float ex = m.eye(0) - x, ez = m.eye(2) - z, l = 1 / Math.max(0.01f, (float) Math.sqrt(ex * ex + ez * ez)), rx = -ez * l, rz = ex * l, w = high * 0.31f, flip = k % 2 == 0 ? 1 : -1; int cell = Math.floorMod((int) (t * 0.62f + k * 1.7f), 6); float u0 = (cell * 40 + 0.5f) / 256, u1 = (cell * 40 + 39.5f) / 256;
        tint = alpha(tint, 0.996f);                                               // a hair under full: the cut at the edge stays clean
        for (int j = 0; j < 3; j++) {
            float f = j * 0.5f, o = 0.10f * high * f * sin(f * 3 - t * 0.33f + k * 2.1f), X = x + rx * o + leanX * f * f, Z = z + rz * o + leanZ * f * f, v = (255.5f - 63 * f) / 256;
            m.node(X - rx * w * flip, y + high * f, Z - rz * w * flip, u0, v, tint); m.node(X + rx * w * flip, y + high * f, Z + rz * w * flip, u1, v, tint);
        }
        m.net(KIT_DRAGONB, false, 2);
    }
    /** A round puff of smoke, dust or ash that turns slowly. */
    private static void puff(MagicMesh m, int k, float t, float x, float y, float z, float half, int argb, float on) { if (on > 0.03f) m.sprite(k % 2 == 0 ? SMOKE : CLOUD, false, x, Math.max(y, half * 0.55f), z, half, k * 1.9f + t * (k % 2 == 0 ? 0.03f : -0.025f), alpha(argb, on)); }
    /** Dust that is thrown up round a place and rolls out over the ground. */
    private static void dust(MagicMesh m, float t, int salt, float x, float z, float from, float far, float high, float size, int many, float e, int a, int b) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 2); i < n; i++) { float g = TAU * i / n + rnd(i, salt), q = from + (far - from) * ease(e) * (0.75f + 0.35f * rnd(i, salt + 1)); puff(m, i, t, x + cos(g) * q, high * (0.2f + e) * rnd(i, salt + 2), z + sin(g) * q, size * (0.55f + 0.7f * e) * (0.7f + 0.5f * rnd(i, salt + 3)), i % 3 == 0 ? b : a, 0.9f * clamp((1 - e) * 1.8f) * clamp(e * 9)); }
    }
    /** Sparks that fly off a point and fall. */
    private static void sparks(MagicMesh m, int n, int salt, float x, float y, float z, float wide, float up, float e, int tail, int head) {
        if (e <= 0 || e >= 1) return;
        float o = ease(e), left = 1 - e;
        for (int i = 0; i < n; i++) {
            float a = i * 2.4f + salt, q = 0.3f + 0.7f * rnd(i, salt), vx = cos(a) * wide * q, vz = sin(a) * wide * q, vy = up * (0.4f + 0.6f * rnd(i, salt + 1)), Y = Math.max(0.05f, y + vy * o - up * 0.9f * e * e), s = 0.20f * left + 0.04f;
            m.streak(SPARK, true, x + vx * o, Y, z + vz * o, vx * s, (vy * left - up * e) * s, vz * s, 0.08f + 0.14f * left, alpha(tail, 0.8f * left), alpha(head, left));
        }
    }
    /** Solid pieces that are thrown up, turn over and fall. */
    private static void rubble(MagicMesh m, Props.Model a, Props.Model b, int salt, float x, float y, float z, float wide, float far, float up, float size, int many, float e) { rubble(m, a, b, salt, x, y, z, wide, far, up, size, many, e, 0, 0); }
    private static void rubble(MagicMesh m, Props.Model a, Props.Model b, int salt, float x, float y, float z, float wide, float far, float up, float size, int many, float e, float hot, int tone) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0; i < many; i++) {
            float g = i * 2.4f + salt, q = 0.35f + 0.65f * rnd(i, salt), d = wide + far * q * ease(e), h = y * (1 - e * e) + up * (0.5f + 0.5f * rnd(i, salt + 1)) * 4 * e * (1 - e), s = size * (0.6f + 0.8f * rnd(i, salt + 2)) * clamp((1 - e) * 4);
            tumble(g + e * 5, e * 8 * (rnd(i, salt + 3) - 0.3f), i + e * 4); put(m, i % 2 == 0 ? a : b, x + cos(g) * d, Math.max(0.12f, h), z + sin(g) * d, s, hot, tone, 0);
        }
    }
    /** Embers that rise and sway; they come and go by themselves. */
    private static void embers(MagicMesh m, float t, int n, int salt, float x, float y, float z, float wide, float high, float on) {
        if (on <= 0.03f) return;
        for (int i = 0; i < n; i++) { float f = frac(rnd(i, salt) + t * (0.018f + 0.014f * rnd(i, salt + 1))), a = i * 2.4f + salt, r = wide * (float) Math.sqrt(rnd(i, salt + 2)), s = on * clamp(f * 6) * clamp((1 - f) * 2.5f); m.streak(SPARK, true, x + cos(a) * r + 0.3f * sin(t * 0.13f + i), y + high * f, z + sin(a) * r, 0.05f * sin(t * 0.2f + i), 0.34f, 0, 0.13f, alpha(RED, 0.5f * s), alpha(GOLD, s)); }
    }
    private static float beat(float t, float every) { float f = frac(t / every); return span(f, 0, 0.10f, 0.14f, 0.34f) + 0.65f * span(f, 0.30f, 0.40f, 0.44f, 0.80f); }

    // ------------------------------------------------------------------ Nest of Dusk
    private static final float[] RIBZ = {-10.5f, -7.2f, -3.9f, -0.6f, 2.7f, 6.0f}, RIBS = {0.96f, 1.22f, 1.38f, 1.40f, 1.26f, 1.02f};
    private static final float[] ARCX = {0, -0.55f, -0.95f, -0.60f, 0.75f, 2.9f, 6.5f}, ARCY = {0, 1.0f, 3.0f, 4.9f, 6.5f, 7.45f, 7.6f};
    /** Twelve ribs break out of the ground leaning outward and close in; joint after joint the spine falls into place above them, a horned skull rises at the front end and opens its jaws. Inside it is dusk, the floor is cracked and glows with a slow heart. */
    private static void nest(MagicMesh m, float t) {
        float beat = beat(t - 26, 15) * clamp((t - 22) / 6), out = smooth((t - 74) / 13), shut = clamp((t - 19) / 9), on = smooth((t - 14) / 14) * (1 - out);
        shut = shut * shut;
        for (int i = 0; i < 6; i++) for (int s = -1; s <= 1; s += 2) {
            float up = ease((t - 3 - 1.3f * i) / 13), back = smooth((t - 74 - 0.7f * i) / 11), g = RIBS[i], x = 6.55f * g, lean = 0.62f * (1 - shut) + 0.35f * back, sink = 8.6f * g * (1 - up * (1 - back)), c = cos(lean), d = sin(lean), rock = shut > 0.98f ? 0.012f * sin(t * 1.9f + i) * clamp((36 - t) / 8) : 0;
            if (sink > 8.4f * g) continue;
            axes(-s * c, d + rock, 0, s * d, c, 0); Props.thing(m, KIT_DRAGONB, RIB, s * x, -sink, RIBZ[i], ux, uy, uz, sx, sy, sz, g, (sink - 0.3f) / g - 0.5f, 99, 1, 0.34f * beat * (1 - out), RED, 0);
            float e = (t - 3 - 1.3f * i) / 15; dust(m, t, i * 7 + s, s * x, RIBZ[i], 0.2f, 1.6f, 0.6f, 0.75f, 4, e, EARTH, ASH);
        }
        for (int i = 0; i < 13; i++) {                                            // the spine, from the tail to the neck; it follows the tops of the ribs
            float z = i < 10 ? -12.0f + 2.0f * i : 6.9f + 0.9f * (i - 9), h = spine(z), dn = spine(z + 0.5f) - spine(z - 0.5f), in = clamp((t - 15 - i * 0.95f) / 5), go = clamp((t - 75 - 0.5f * i) / 8), s = 1.42f * (i < 2 ? 0.75f + 0.15f * i : i > 9 ? 1.05f : 1) * smooth(in * 3); in *= in;
            if (go >= 1 || s <= 0.02f) continue;
            aim(0, dn, 1); roll((1 - in) * 1.2f * (i % 2 == 0 ? 1 : -1)); put(m, JOINT, 0, h + 5.5f * (1 - in) - h * go * go, z, s * (1 - 0.4f * go), 0.30f * beat, RED, 0);
            if (in >= 1) sparks(m, 3, 40 + i, 0, h - 0.4f, z, 1.2f, 0.6f, (t - 20 - i * 0.95f) / 9, ORANGE, GOLD);
        }
        float rise = ease((t - 8) / 15) * (1 - out), jaw = 0.12f + 0.62f * span(t, 24, 31, 44, 60) + 0.05f * sin(t * 0.3f), hy = 3.1f - 6.4f * (1 - rise);
        if (rise > 0.02f) {
            face(0, 0.10f - 0.24f * span(t, 24, 31, 44, 60)); put(m, SKULL, 0, hy, 9.2f, 1.22f, 0.26f * beat, RED, 0); nod(jaw); put(m, SKULLJAW, 0, hy - 0.12f, 9.2f, 1.22f, 0.26f * beat, RED, 0);
            for (int s = -1; s <= 1; s += 2) { m.halo(s * 1.15f, hy + 0.45f, 10.2f, -0.35f, 0.75f, alpha(ORANGE, rise * on * (0.55f + 0.45f * beat))); }
            m.sprite(SOFT, true, 0, hy - 0.4f, 11.0f, 1.5f, 0, alpha(RED, 0.7f * on * jaw * 1.4f)); dust(m, t, 91, 0, 9.4f, 0.8f, 3.2f, 0.9f, 1.1f, 7, (t - 7) / 20, EARTH, ASH);
        }
        if (on > 0.02f) {                                                         // the dusk hangs between the ribs
            float a = (0.52f * on + 0.10f * beat) * shut * (1 - smooth((t - 68) / 7));
            for (int s = -1; s <= 1; s += 2) {
                for (int i = 0; i < 6; i++) { float g = RIBS[i], x = 6.55f * g; for (int j = 0; j < 7; j++) { float e = (i == 0 || i == 5 ? 0.25f : 1) * (j == 0 ? 0.55f : j > 4 ? 0.8f : 1); m.node(s * (x - ARCX[j] * g), ARCY[j] * g, RIBZ[i], 0.5f, 0.5f, alpha(blend(blend(BLOOD, 0xFF2A0E24, j / 6f), RED, 0.5f * beat * (1 - j / 6f)), a * e)); } }
                m.net(SOFT, false, 7);
            }
        }
        float open = ease((t - 2) / 12) * (1 - out);                              // the floor
        if (open > 0.01f) for (int k = 0; k < 7; k++) {
            float a = k * TAU / 7 + 0.3f, len = (5.2f + 3.4f * rnd(k, 3)) * open, c = cos(a), d = sin(a);
            for (int p = 0; p < 2; p++) {
                for (int i = 0; i <= 6; i++) { float f = i / 6f, w = 0.55f * sin(f * 9 + k * 2.3f) * f, r = 0.9f + len * f; m.point(c * r - d * w, 0.05f + 0.02f * p, d * r + c * w, (p == 0 ? 0.42f : 0.17f) * (1 - 0.8f * f) * open, alpha(p == 0 ? SOOT : blend(RED, GOLD, 0.25f + 0.75f * beat), p == 0 ? 0.95f : 0.75f + 0.25f * beat)); }
                m.blade(p == 0 ? SOFT : RIBBON, p == 1, p == 0 ? 0 : 2, p == 0 ? 0.5f : -t * 0.03f, -d, 0, c);
            }
            float f = frac(k * 0.37f + t * 0.028f), r = 1.6f + len * 0.75f * rnd(k, (int) (k * 0.37f + t * 0.028f) + 9); if (on > 0.3f) tongue(m, t, k, c * r, 0, d * r, (0.8f + 0.7f * rnd(k, 5)) * sin(PI * f) * on * (0.8f + 0.5f * beat), 0, 0, 0xFFFFFFFF);
        }
        m.sprite(SOFT, true, 0, 0.5f, 0, 5.0f, 0, alpha(RED, on * (0.16f + 0.40f * beat)));
        embers(m, t, m.some(16, 8), 5, 0, 0.2f, -1.5f, 7.5f, 6.5f, on);
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float f = frac(rnd(i, 6) + t * 0.010f), a = i * 2.4f + t * 0.008f, r = 2.5f + 4.6f * rnd(i, 7); puff(m, i, t, cos(a) * r, 0.5f + 5.5f * (1 - f), sin(a) * r * 1.2f - 1.5f, 0.9f + 0.5f * rnd(i, 8), i % 2 == 0 ? SMOKED : BLOOD, 0.42f * on * sin(PI * f)); }
    }
    /** How high the spine lies over a place: it follows the tops of the ribs, then the neck goes down to the skull and the tail to the ground. */
    private static float spine(float z) {
        if (z <= RIBZ[0]) return 7.6f * RIBS[0] - 0.4f * (RIBZ[0] - z) * (RIBZ[0] - z);
        if (z >= RIBZ[5]) { float f = clamp((z - RIBZ[5]) / 3.6f); return mix(7.6f * RIBS[5], 4.0f, smooth(f)); }
        int i = Math.min(4, (int) ((z - RIBZ[0]) / 3.3f)); float f = clamp((z - RIBZ[i]) / 3.3f); return 7.6f * mix(RIBS[i], RIBS[i + 1], f) + 0.4f * sin(PI * f) * 0.3f;
    }

    // ------------------------------------------------------------------ Moonfall Bite
    private static final float MX = 0, MY = 10.2f, MZ = 11.6f, MR = 4.2f;
    /** The moon hangs over the spot; a row of teeth marks lights up in it, the bitten piece tears off, tumbles down and breaks in slabs and silver dust. */
    private static void moonfall(MagicMesh m, float t) {
        float in = ease((t - 0.5f) / 9), gone = smooth((t - 43) / 14), shake = 0.10f * span(t, 9, 12, 13, 17) * sin(t * 5), yaw = PI + 0.12f, raw = clamp((t - 9) / 4);
        float s = MR * (0.35f + 0.65f * in) * (1 - 0.35f * gone), x = MX + shake, y = MY + 2.5f * (1 - in) + 3.0f * gone, z = MZ;
        if (t < 0.5f) return;
        if (gone < 1) {
            m.halo(x, y, z, 2.4f, s * 1.75f, alpha(STEEL, 0.55f * in * (1 - gone))); m.halo(x, y, z, 2.0f, s * 1.45f, alpha(SILVER, 0.5f * in * (1 - gone)));
            face(yaw, 0); put(m, BITTENMOON, x, y, z, s, 0.5f * (1 - in), STEEL, gone);
        }
        float bx = 0.368f * sin(yaw), bz = 0.368f * cos(yaw), fromX = MX + bx * MR, fromY = MY - 0.354f * MR, fromZ = MZ + bz * MR, f = clamp((t - 13) / 13), g = f * f;
        if (t < 26) {
            float X = mix(fromX, 0, smooth(f)), Y = mix(fromY, 1.2f, g), Z = mix(fromZ, 8, smooth(f)), k = t < 13 ? s : MR * (1 + 0.12f * f);
            face(yaw + 1.2f * g, 2.3f * g); roll(1.5f * g); put(m, BITE, t < 13 ? x + bx * s : X, t < 13 ? y - 0.354f * s : Y, t < 13 ? z + bz * s : Z, k * (t < 13 ? 1.002f : 1), t < 13 ? 0.5f * (1 - in) : 0, STEEL, 0);
            if (t > 13) {
                m.halo(X, Y, Z, 1.6f, 3.4f, alpha(ORANGE, 0.45f * clamp((t - 13) / 5)));
                for (int k2 = 0; k2 < 3; k2++) {                                  // what trails behind it: silver smoke, then the hot rim
                    for (int i = 0; i <= 6; i++) { float q = Math.max(0, f - i * 0.075f), a = k2 * 2.1f + t * 0.1f + i * 0.3f, w = 0.9f * (1 - i / 7f); m.point(mix(fromX, 0, smooth(q)) + cos(a) * w, mix(fromY, 1.2f, q * q) + 0.4f + i * 0.12f, mix(fromZ, 8, smooth(q)) + sin(a) * w, 1.05f * (1 - i / 6.5f), alpha(k2 == 0 ? STEEL : k2 == 1 ? SILVER : ORANGE, 0.85f * f * (1 - i / 6f))); }
                    m.ribbon(FLAME, k2 == 2, 1.2f, t * 0.05f);
                }
                for (int i = 0; i < 6; i++) { float q = clamp((t - 13 - i * 1.3f) / 11), a = i * 2.4f; if (q <= 0 || q >= 1) continue; tumble(a + t * 0.2f, t * 0.3f, i); put(m, MOONBIT, mix(fromX, 0, q) + cos(a) * 1.8f, mix(fromY, 0.2f, q * q), mix(fromZ, 8, q) + sin(a) * 1.8f, 1.1f); }      // crumbs
            }
        }
        if (t > 9 && t < 24) for (int i = 0, n = m.some(9, 6); i < n; i++) { float q = frac(rnd(i, 3) + (t - 9) * 0.07f), a = i * 2.4f; m.streak(SPARK, true, fromX + cos(a) * 1.9f, fromY - 3.0f * q, fromZ + sin(a) * 1.9f, 0, 0.7f, 0, 0.18f, alpha(ORANGE, 0.3f * raw * (1 - q)), alpha(GOLD, raw * (1 - q))); }
        if (t > 14 && t < 27) m.sign(SOFT, false, 0, 0.06f, 8, 0, 1, 0, 1.5f + 3.6f * f, 0, alpha(SOOT, 0.75f * f));
        float e = t - 26;
        if (e < 0) return;
        float flash = clamp(1 - e / 6); m.sprite(SOFT, true, 0, 1.6f, 8, 5.5f * (0.6f + 0.4f * ease(e / 3)), 0, alpha(GOLD, 0.8f * flash)); m.sprite(SPARK, true, 0, 1.4f, 8, 5.0f * flash, 0.3f, alpha(CREAM, flash));
        for (int i = 0; i < 11; i++) {                                            // the slabs: thrown out in a crown, they stick in the ground
            float a = i * 2.4f + 0.4f, far = (2.0f + 3.6f * rnd(i, 21)), q = clamp(e / (7 + 4 * rnd(i, 22))), h = (2.4f + 2.8f * rnd(i, 23)) * 4 * q * (1 - q), k = (1.15f + 0.75f * rnd(i, 24)) * (1 - smooth((t - 44 - i * 0.5f) / 8)), w = 1 - q;
            face(a, 0.5f + w * 5 * (0.4f + rnd(i, 25))); roll(0.5f * sin(i * 2f) + w * 3); put(m, SLAB, cos(a) * far * ease(q), 0.25f + h, 8 + sin(a) * far * ease(q), k);
        }
        rubble(m, MOONBIT, MOONBIT, 5, 0, 0.6f, 8, 0.8f, 6.0f, 2.6f, 1.0f, 9, e / 20);
        dust(m, t, 31, 0, 8, 1.0f, 5.6f, 1.6f, 1.75f, 18, e / 26, 0xFFB8C4D8, SILVER); dust(m, t, 47, 0, 8, 0.3f, 3.0f, 3.6f, 1.6f, 9, e / 20, STEEL, 0xFFE8E0CC);
        sparks(m, m.some(16, 9), 61, 0, 1.0f, 8, 6.5f, 4.6f, e / 18, ORANGE, CREAM);
        for (int i = 0, n = m.some(14, 7); i < n; i++) { float q = clamp((e - 4 - i * 0.6f) / 20), a = i * 2.4f, r = 5.0f * (float) Math.sqrt(rnd(i, 51)); if (q > 0 && q < 1) m.sprite(SPARK, true, cos(a) * r, 3.6f * (1 - q) + 0.2f, 8 + sin(a) * r, 0.34f * sin(PI * q), i + t * 0.1f, SILVER); }      // silver dust sinks
    }

    // ------------------------------------------------------------------ Shard Flock
    private static final float[] PREY = {-2.6f, 8.0f, 1.4f, 10.5f, 3.8f, 6.8f, -0.8f, 12.5f};
    private static float px, py, pz;
    /** Where bird k is at a moment: out of the rock, once round together over the caster, then down on its foe. */
    private static void bird(MagicMesh m, int k, float t) {
        float hit = 16 + 4 * k, part = hit - 6.5f, a = -0.6f + (Math.min(t, part) - 8) * 0.52f - k * 0.75f, r = 2.5f * smooth((t - 6.5f) / 4), h = 3.5f + 0.35f * k + 0.5f * sin(a * 2), out = smooth((t - 6.5f) / 4), x = mix(1.15f, sin(a) * r * 1.25f, out), y = mix(2.7f, h, out), z = mix(0.1f, 1.0f + cos(a) * r, out);
        if (t > part) {
            int n = m.places < 0 ? 4 : m.places; float tx, ty, tz, f = clamp((t - part) / 6.5f), g = f * f * (1.6f - 0.6f * f), b = 1 - g;
            if (n == 0) { tx = (k - 1.5f) * 2.2f; ty = 3.5f; tz = 15; } else if (m.places < 0) { tx = PREY[k * 2]; ty = 1.25f; tz = PREY[k * 2 + 1]; } else { int i = k % n; tx = m.place[i * 3]; ty = m.place[i * 3 + 1] + 1.25f; tz = m.place[i * 3 + 2]; }
            float cx = x + cos(a) * 3.0f + (tx - x) * 0.35f, cy = Math.max(y, ty) + 0.8f, cz = z - sin(a) * 1.5f + (tz - z) * 0.45f;
            x = b * b * x + 2 * b * g * cx + g * g * tx; y = b * b * y + 2 * b * g * cy + g * g * ty; z = b * b * z + 2 * b * g * cz + g * g * tz;
        }
        px = x; py = y; pz = z;
    }
    /** A lump of moon at the shoulder shakes and bursts; four stone swallows leave it, fly one round as a flock, part and strike. */
    private static void flock(MagicMesh m, float t) {
        float in = ease((t - 0.5f) / 6), sh = 0.07f * clamp((t - 3) / 4) * sin(t * 6);
        if (t < 8.01f) {
            face(t * 0.08f, 0.2f); put(m, MOONROCK, 1.15f + sh, 2.7f + 0.8f * (1 - in), 0.1f, 1.3f * in, 0, 0, 0); m.halo(1.15f, 2.7f, 0.1f, 0.6f, 1.7f * in, alpha(ORANGE, 0.55f * clamp((t - 2) / 5)));
            for (int i = 0; i < 6; i++) { float q = clamp((t - 0.3f - i * 0.4f) / 5), a = i * 2.4f; if (q < 1) { tumble(a + t * 0.3f, t * 0.2f, i); put(m, MOONBIT, 1.15f + cos(a) * 2.0f * (1 - q), 2.7f + sin(a * 1.7f) * 1.5f * (1 - q), 0.1f + sin(a) * 2.0f * (1 - q), 0.7f * clamp(t)); } }
            if (t > 3) for (int i = 0; i < 5; i++) { float a = i * 1.256f + 0.4f, l = clamp((t - 3) / 4); m.streak(RIBBON, true, 1.15f + sh, 2.7f, 0.1f, cos(a) * 1.0f * l, sin(a) * 1.0f * l, 0.3f * sin(i * 2f), 0.13f * l, alpha(GOLD, l), alpha(ORANGE, 0.4f * l)); }
        }
        float e = t - 7.9f;
        if (e > 0) { rubble(m, MOONBIT, MOONBIT, 3, 1.15f, 2.6f, 0.1f, 0.3f, 2.2f, 0.7f, 1.0f, 9, e / 13); float f = clamp(1 - e / 5); m.sprite(SPARK, true, 1.15f, 2.7f, 0.1f, 2.0f * f, 0.2f, alpha(CREAM, f)); for (int i = 0; i < 6; i++) { float q = clamp(e / 12), a = i * 1.05f; puff(m, i, t, 1.15f + cos(a) * (0.4f + 1.1f * ease(q)), 2.7f + sin(a) * (0.3f + 0.9f * ease(q)), 0.1f + 0.4f * sin(i * 3f), 0.45f + 0.4f * q, i % 2 == 0 ? STEEL : SILVER, 0.8f * (1 - q)); } }
        int n = m.places < 0 ? 4 : m.places;
        for (int k = 0; k < 4; k++) {
            float hit = 16 + 4 * k, part = hit - 6.5f;
            if (t > 6.5f && t < hit) {
                float dive = smooth((t - part - 2) / 3.5f), size = 1.25f * smooth((t - 6.5f) / 3), fade = n == 0 ? clamp((hit - t) / 3) : 1;
                for (int p = 0; p < 2; p++) { for (int i = 0; i <= 8; i++) { float q = Math.max(6.5f, t - i * (p == 0 ? 0.75f : 0.6f)); bird(m, k, q); m.point(px, py, pz, (p == 0 ? 0.30f : 0.12f) * size * (1 - i / 8.5f), alpha(p == 0 ? NIGHT : SILVER, (p == 0 ? 0.75f : 1) * (1 - i / 8f) * fade)); } m.ribbon(RIBBON, p == 1, 1, t * 0.08f); }
                bird(m, k, t + 0.4f); float ax = px, ay = py, az = pz; bird(m, k, t - 0.4f); float dx = ax - px, dy = ay - py, dz = az - pz; bird(m, k, t);
                float flap = (0.75f * sin(t * 1.15f + k * 1.3f) + 0.15f) * (1 - dive) + 0.55f * dive;
                aim(dx, dy, dz); roll(0.55f * (1 - dive)); put(m, SWALLOW, px, py, pz, size * fade);
                float ox = sx, oy = sy, oz = sz, qx = ux, qy = uy, qz = uz;
                for (int s = -1; s <= 1; s += 2) { axes(ox, oy, oz, qx, qy, qz); if (dive > 0) spin(s * 0.75f * dive); roll(-s * flap); put(m, s > 0 ? SWINGR : SWINGL, px + ox * s * 0.12f * size, py + oy * s * 0.12f * size, pz + oz * s * 0.12f * size, size * fade); }
            }
            float b = t - hit;
            if (b >= 0 && b < 18 && n > 0) {
                bird(m, k, hit); float x = px, y = py, z = pz, f = clamp(1 - b / 6);
                m.sprite(SOFT, false, x, y, z, 1.5f * f, 0, alpha(NIGHT, 0.7f * f)); m.sprite(SPARK, true, x, y, z, 1.3f * f, 0.4f + k, alpha(SILVER, f)); m.sprite(SOFT, true, x, y, z, 1.6f * f, 0, alpha(ORANGE, 0.7f * f));
                rubble(m, MOONBIT, MOONBIT, 11 + k * 3, x, y, z, 0.2f, 1.9f, 0.9f, 0.75f, 6, b / 17); sparks(m, 6, 23 + k, x, y, z, 2.2f, 1.6f, b / 12, STEEL, CREAM);
                for (int i = 0; i < 5; i++) { float q = b / 17, a = i * 1.256f + k; puff(m, i, t, x + cos(a) * (0.3f + 1.0f * ease(q)), y - 0.3f + 0.5f * sin(a * 2), z + sin(a) * (0.3f + 1.0f * ease(q)), 0.4f + 0.45f * q, i % 2 == 0 ? STEEL : SILVER, 0.75f * (1 - q)); }
            }
        }
    }

    // ------------------------------------------------------------------ Tidal Grip
    private static final float[] FB = {-0.84f, -0.29f, 0.28f, 0.82f}, FL = {0.92f, 1.08f, 1.02f, 0.80f};
    /** Dark water runs together from all sides, a giant hand with a moonstone in its palm rises out of it, closes over the spot, holds and falls back. */
    private static void tide(MagicMesh m, float t) {
        float cz = 8, flood = ease((t - 0.5f) / 9) * (1 - smooth((t - 45) / 10)), rise = ease((t - 5) / 11), fall = smooth((t - 41) / 10), grip = clamp((t - 16) / 4); grip = grip * grip;
        float squeeze = 0.05f * sin(t * 0.8f) * span(t, 20, 22, 36, 41), S = 1.55f, open = 1 - grip;
        if (flood > 0.01f) {                                                      // the flood: it runs inward and stands higher in the middle
            for (int p = 0; p < 2; p++) {
                for (int i = 0; i <= 5; i++) for (int k = 0; k <= 30; k++) { float f = i / 5f, a = TAU * k / 30, r = 9.0f * f * (0.86f + (0.07f * sin(a * 5 + t * 0.2f) + 0.07f * sin(a * 3 - t * 0.13f) + 0.05f * sin(a * 9 + 1)) * f) * (0.3f + 0.7f * flood), h = 0.06f + 0.05f * p + 0.95f * flood * (1 - f) * (1 - f) + 0.09f * sin(r * 1.7f + t * 0.55f) * (1 - f * 0.7f), v = Math.abs(frac(f * 1.1f + t * 0.03f) * 2 - 1); int shade = f > 0.95f ? 0xFFD8FFFF : blend(0xFFB0C8D8, 0xFFFFFFFF, 0.5f + 0.5f * sin(r * 1.7f + t * 0.55f));
                    if (p == 0) m.node(cos(a) * r, i == 5 ? -0.05f : Math.max(0.05f, h), cz + sin(a) * r, (192.5f + 63 * (k % 2)) / 256, (0.5f + 63 * v) / 256, shade); else m.node(cos(a) * r * 0.97f, Math.max(0.09f, h), cz + sin(a) * r * 0.97f, a * 1.2f + 0.2f * f, f * 1.4f + t * 0.045f, alpha(SPRAY, flood * (i == 5 || i == 0 ? 0 : 0.22f))); }
                m.net(p == 0 ? KIT_DRAGONB : FLAME, p == 1, 31);
            }
            for (int k = 0; k <= 60; k++) { float a = TAU * k / 60, r = 9.0f * (0.86f + 0.07f * sin(a * 5 + t * 0.2f) + 0.07f * sin(a * 3 - t * 0.13f) + 0.05f * sin(a * 9 + 1)) * (0.3f + 0.7f * flood); m.point(cos(a) * r, 0.16f, cz + sin(a) * r, 0.20f + 0.13f * sin(a * 13 + t * 0.3f) + 0.06f * sin(a * 29), alpha(k % 3 == 0 ? 0xFF6CC4D8 : SPRAY, 0.75f * flood)); }      // foam along its edge
            m.ribbon(RIBBON, false, 14, t * 0.02f);
            for (int k = 0, n = m.some(11, 7); k < n; k++) {                      // tongues of water with foam on their front, one after another towards the middle
                float q = frac(k * 0.382f + t * 0.055f), a = k * 2.4f, on = flood * sin(PI * q); if (t > 38) on *= clamp((46 - t) / 8);
                for (int j = 0; j <= 5; j++) { float f = j / 5f, r = 8.6f * (1 - q * 0.86f) + 1.9f * f, b = a + 0.22f * (1 - q) * f; m.point(cos(b) * r, 0.28f + 0.75f * (1 - q) * (1 - f) * q * 2, cz + sin(b) * r, 0.42f * (1 - f) + 0.08f, alpha(j == 0 ? SPRAY : 0xFF56B4CC, on * (1 - f))); }
                m.ribbon(FLAME, false, 1, t * 0.05f);
            }
        }
        if (rise > 0.01f && fall < 1) {
            float lean = -0.10f + 0.78f * grip, y = (3.45f - 9.5f * (1 - rise) - 7.0f * fall - 0.95f * grip) * S, z = cz + 2.3f - 0.6f * grip;
            face(PI, lean); float qsx = sx, qsy = sy, qsz = sz, qux = ux, quy = uy, quz = uz, qfx = fx, qfy = fy, qfz = fz;
            Props.thing(m, KIT_DRAGONB, PALM, 0, y, z, ux, uy, uz, sx, sy, sz, S * (1 + squeeze), -99, 99, 1, 0, 0, 0);
            for (int k = 0; k < 5; k++) {
                boolean thumb = k == 4; float x = thumb ? 0.98f : FB[k], h = thumb ? 0.10f : 1.12f - 0.10f * Math.abs(k - 1.4f), d = thumb ? 0.24f : 0.05f, len = thumb ? 0.95f : FL[k], side = thumb ? 0.95f - 0.75f * grip : (k - 1.5f) * 0.20f * (0.35f + open), a = thumb ? 0.25f + 0.9f * grip : 0.10f * open + 0.30f * grip - 0.10f + 0.06f * sin(t * 0.5f + k) * open, step = (thumb ? 0.18f + 0.50f * grip : 0.16f + 0.72f * grip) + squeeze;
                float X = x * S, Y = h * S, Z = d * S;
                for (int j = 0; j < 3; j++) {
                    float r = S * len * (j == 0 ? 1.02f : j == 1 ? 0.88f : 0.80f), c = cos(a), s = sin(a), vx = sin(side) * c, vy = cos(side) * c, vz = s;
                    float wx = qsx * X + qux * Y + qfx * Z, wy = qsy * X + quy * Y + qfy * Z, wz = qsz * X + quz * Y + qfz * Z;
                    stand(qsx * vx + qux * vy + qfx * vz, qsy * vx + quy * vy + qfy * vz, qsz * vx + quz * vy + qfz * vz, -qux * s + qfx * c, -quy * s + qfy * c, -quz * s + qfz * c);
                    put(m, j == 2 ? FINGERTIP : KNUCKLE, wx, y + wy, z + wz, r);
                    X += vx * r * 0.97f; Y += vy * r * 0.97f; Z += vz * r * 0.97f; a += step;
                }
            }
            axes(qsx, qsy, qsz, qux, quy, quz); float ex = 0.45f * S, gx = qux * ex + qfx * 0.52f * S, gy = quy * ex + qfy * 0.52f * S, gz = quz * ex + qfz * 0.52f * S;
            spin(t * 0.06f); put(m, MOONEYE, gx, y + gy, z + gz, 0.92f * S, 0.35f, SILVER, 0); m.sprite(SOFT, true, gx + qfx * 0.5f, y + gy + qfy * 0.5f, z + gz + qfz * 0.5f, 1.9f, 0, alpha(SILVER, 0.65f * (1 - fall) * rise)); m.halo(gx, y + gy, z + gz, 1.2f, 3.6f, alpha(STEEL, 0.35f * (1 - fall)));
            for (int i = 0, n = m.some(10, 6); i < n; i++) { float q = frac(rnd(i, 2) + t * 0.05f), a = i * 2.4f, r = 1.2f * S * (0.6f + 0.6f * rnd(i, 3)); m.streak(LICK, false, cos(a) * r, Math.max(0.1f, (y + 5.5f * (1 - q * q)) * 0.75f), z + sin(a) * r * 0.6f, 0, 0.55f, 0, 0.13f, alpha(0xFF56B4CC, 0.9f * sin(PI * q)), alpha(SPRAY, sin(PI * q))); }      // water runs off it
        }
        for (int i = 0, n = m.some(12, 8); i < n; i++) { float a = TAU * i / n, on = span(t, 5, 9, 38, 46), r = 2.5f + 0.35f * sin(t * 0.5f + i * 2); puff(m, i, t, cos(a) * r, 0.35f + 0.25f * sin(t * 0.7f + i), cz + 1.9f - 0.9f * grip + sin(a) * r * 0.85f, 0.75f + 0.2f * sin(t * 0.4f + i * 1.7f), i % 3 == 0 ? 0xFF7CC8DA : SPRAY, 0.85f * on); }
        dust(m, t, 71, 0, cz, 1.2f, 5.0f, 2.2f, 1.0f, 14, (t - 20) / 14, SPRAY, 0xFF56B4CC); dust(m, t, 77, 0, cz, 1.0f, 7.0f, 2.0f, 1.2f, 16, (t - 43) / 12, SPRAY, 0xFF56B4CC);
        for (int g = 0; g < 2; g++) { float e = (t - (g == 0 ? 20 : 43.5f)) / 12; if (e > 0 && e < 1) for (int i = 0, n = m.some(12, 7); i < n; i++) { float a = i * 2.4f + g, q = 0.4f + 0.6f * rnd(i, 81 + g), r = 1.4f + 5 * q * ease(e), h = 4.6f * q * 4 * e * (1 - e); m.streak(LICK, false, cos(a) * r, 0.2f + h, cz + sin(a) * r, cos(a) * 0.5f, 1.1f * (0.6f - e), sin(a) * 0.5f, 0.20f * (1 - e) + 0.05f, alpha(0xFF56B4CC, 0.9f), SPRAY); } }
    }

    // ------------------------------------------------------------------ Crescent Guard
    private static final float[] ORBY = {1.0f, 1.75f, 1.35f}, TILT = {0.35f, -0.55f, 1.05f}, SCRAPE = {17, 22, 26, 31, 36};
    /** Three heavy crescents of moonstone rise, circle the caster like planets, each on its own tilted path, and scrape sparks off what comes near; at the end they swing out wide once. */
    private static void guard(MagicMesh m, float t) {
        float out = clamp((t - 40) / 9), gone = clamp((t - 47) / 6);
        for (int k = 0; k < 3; k++) {
            float in = ease((t - 0.5f - k * 1.4f) / 9), a = orbit(k, t), size = 1.15f * in * (1 - gone * gone) * (1 + 0.25f * out);
            if (size <= 0.02f) continue;
            for (int p = 0; p < 2; p++) {                                         // the way it has just gone: a dark blue body with a silver edge in it
                float len = (p == 0 ? 1.25f : 1.0f) * clamp((t - 5) / 8) * (1 + 0.5f * out);
                for (int i = 0; i <= 11; i++) { float f = i / 11f; path(k, t, a - len * f); m.point(px, py, pz, (p == 0 ? 0.36f : 0.15f) * (1 - f) * size, alpha(p == 0 ? NIGHT : SILVER, (p == 0 ? 0.72f : 0.95f) * (1 - f) * (1 - gone))); }
                m.ribbon(RIBBON, p == 1, 1.4f, t * 0.06f);
            }
            path(k, t, a + 0.05f); float ax = px, ay = py, az = pz; path(k, t, a); float dx = ax - px, dy = ay - py, dz = az - pz, l = 1 / (float) Math.sqrt(dx * dx + dy * dy + dz * dz), ox = sin(a), oz = cos(a);
            dx *= l; dy *= l; dz *= l; float w = TILT[k] * 0.6f, cx = dy * oz, cy = dz * ox - dx * oz, cz = -dy * ox;      // outward is its edge; it stands up and leans into the turn
            float c = cos(w), s = sin(w); axes(ox, 0, oz, -cx * c + dx * s, -cy * c + dy * s, -cz * c + dz * s); float dot = ox * ux + oz * uz; ux -= dot * ox; uz -= dot * oz; l = 1 / (float) Math.sqrt(ux * ux + uy * uy + uz * uz); axes(ox, 0, oz, ux * l, uy * l, uz * l);
            if (out > 0) spin(out * 9 * out);
            put(m, CRESCENT, px - ox * 0.75f * size, py - 1.1f * (1 - in), pz - oz * 0.75f * size, size, 0.6f * (1 - in), SILVER, 0);
            m.halo(px, py, pz, 0.5f, 1.3f * size, alpha(STEEL, 0.4f * (1 - gone)));
        }
        for (int i = 0; i < SCRAPE.length; i++) {
            float e = t - SCRAPE[i]; if (e < 0 || e > 9) continue;
            int k = i % 3; path(k, SCRAPE[i], orbit(k, SCRAPE[i])); float f = clamp(1 - e / 4), x = px * 1.15f, z = pz * 1.15f; m.sprite(SPARK, true, x, py, z, 1.5f * f, i, alpha(CREAM, f)); sparks(m, 7, 7 + i, x, py, z, 1.8f, 1.2f, (e + 0.5f) / 10, ORANGE, CREAM);
        }
        dust(m, t, 3, 0, 0, 1.4f, 3.4f, 0.8f, 0.7f, 12, (t - 11) / 13, 0xFFB8C4D8, SILVER);
        float e = (t - 41) / 11; if (e > 0 && e < 1) for (int i = 0, n = m.some(9, 6); i < n; i++) { float a = TAU * i / n, r = 1.6f + 3.4f * ease(e); for (int j = 0; j <= 4; j++) { float b = a - j * 0.13f; m.point(sin(b) * r, 0.9f + 0.4f * sin(i * 2.3f), cos(b) * r, 0.30f * (1 - e) * sin(PI * (j + 0.5f) / 5), alpha(j < 2 ? SILVER : STEEL, 1 - e)); } m.ribbon(RIBBON, false, 1, 0); }
    }
    private static float orbit(int k, float t) { return k * TAU / 3 + t * 0.20f + 0.05f * Math.max(0, t - 38) * Math.max(0, t - 38) * 0.5f; }
    private static void path(int k, float t, float a) { float out = ease((t - 40) / 9), r = 1.95f + 2.6f * out, b = a + k * 1.9f; px = sin(a) * r; pz = cos(a) * r; py = ORBY[k] + 0.42f * (k == 1 ? 1.25f : 1) * sin(b) * (1 - 0.6f * out); }

    // ------------------------------------------------------------------ Pearl Fang
    /** Pearl light runs together on the drawn-back blade; at the thrust it has become a dragon's tooth as long as the whole way, the light runs down it, then it cracks and crumbles from the tip. */
    private static void fang(MagicMesh m, float t) {
        float x = -0.32f, y = 1.62f, z0 = 1.45f, shoot = clamp((t - 9.5f) / 4.5f), form = ease((t - 3) / 6), rot = clamp((t - 23) / 12.5f), left = 13.1f * (1 - rot * rot * (1.35f - 0.35f * rot)); shoot = shoot * shoot * (3 - 2 * shoot);
        if (t < 12) {                                                             // at the hip: threads of pearl come together on the blade
            float on = span(t, 0.5f, 5, 9.5f, 12), hx = -0.55f, hy = 1.15f, hz = -0.1f + 1.1f * shoot;
            if (on > 0) for (int k = 0; k < 6; k++) { float q = clamp((t - 0.6f * k) / 7), a = k * 1.05f; for (int i = 0; i <= 6; i++) { float f = i / 6f, r = (1 - f) * 2.6f * (1.1f - 0.6f * q); m.point(hx + cos(a + f * 0.9f) * r, Math.max(0.15f, hy + sin(a + f * 0.9f) * r * 0.8f), hz + 0.4f + (1 - f) * (0.4f + 1.2f * rnd(k, 2)), 0.05f + 0.20f * f * (1 - f) * 3 * q, alpha(k % 3 == 0 ? 0xFF8CE0D0 : k % 3 == 1 ? CREAM : 0xFFE8B070, on * f)); } m.ribbon(RIBBON, k % 2 == 0, 1, -t * 0.09f); }
            m.light(hx, hy, hz + 0.4f, 0.9f * form, CREAM, 0.8f * on);
        }
        float size = mix(0.10f * form, 1, shoot);
        if (t > 3 && left > 0.4f) {
            float px0 = mix(-0.62f, x, shoot), py0 = mix(1.05f, y, shoot), pz0 = mix(-0.2f, z0, shoot), trem = 0.03f * clamp((t - 21) / 4) * sin(t * 7);
            axes(-1, 0, 0, 0, 0, 1); axes(1, 0, 0, 0, 0.0f, 1); roll(trem);
            if (shoot > 0.05f) Props.thing(m, KIT_DRAGONB, TOOTH, px0, py0, pz0, ux, uy, uz, sx, sy, sz, size, -99, left, 1, 0.6f * (1 - shoot), CREAM, 0);
            float len = 13 * size;
            if (shoot > 0.3f) for (int p = 0; p < 3; p++) {                       // light runs down it
                float q = p == 2 ? 0 : clamp((t - 12 - 5 * p) / 6); if (p < 2 && (q <= 0 || q >= 1)) continue;
                for (int s = -1; s <= 1; s += 2) { for (int i = 0; i <= 7; i++) { float f = p == 2 ? i / 7f : clamp(q * 1.25f - 0.25f + i * 0.036f), g = Math.min(f, left / 13.1f), r = 1.12f * (float) Math.pow(1 - g, 0.62f); m.point(px0 + s * r * size, py0 + (0.9f * g - 2.0f * g * g) * size + 0.15f, pz0 + 13 * g * size, (p == 2 ? 0.16f : 0.5f * sin(PI * i / 7f)) * size, alpha(p == 2 ? 0xFF8CE0D0 : CREAM, (p == 2 ? 0.6f : 1) * (1 - rot))); } m.ribbon(RIBBON, true, 1, -t * 0.12f); }
            }
        }
        for (int i = 0; i < 16; i++) {                                            // pieces break off where it ends just now
            float f = 1 - i / 17f, born = 23 + 12.5f * (float) Math.sqrt(1 - f) * 0.86f, e = (t - born) / 8; if (e <= 0 || e >= 1) continue;
            float r = (float) Math.pow(1 - f, 0.62f), a = i * 2.4f, b = 0.4f + 0.75f * r; tumble(a + e * 4, e * 6, i); float py1 = y + 0.9f * f - 2 * f * f;
            put(m, PEARLBIT, x + cos(a) * (0.4f * r + 1.3f * e), Math.max(0.15f, py1 + 1.2f * e - (py1 + 1.1f) * e * e), z0 + 13 * f + sin(a) * 0.8f * e, b * 1.25f * clamp((1 - e) * 3)); puff(m, i, t, x + cos(a) * e, py1, z0 + 13 * f, 0.4f + 0.7f * e, i % 2 == 0 ? CREAM : 0xFFC8B090, 0.7f * (1 - e));
        }
        float e = t - 14; if (e > 0 && e < 12) { float f = clamp(1 - e / 5); m.sprite(SPARK, true, x, 0.7f, 14, 3.0f * f, 0.3f, alpha(CREAM, f)); for (int i = 0, n = m.some(14, 8); i < n; i++) { float z = 1.8f + 11.5f * rnd(i, 7), q = e / 12, s = i % 2 == 0 ? 1 : -1; puff(m, i, t, s * (0.8f + 1.7f * ease(q)), 0.2f + 0.7f * q, z, 0.45f + 0.65f * q, i % 3 == 0 ? CREAM : 0xFFB8A080, 0.8f * (1 - q)); } }
    }

    // ------------------------------------------------------------------ Kindle the Age
    private static final float[] KIN = {-3.6f, 2.6f, 3.4f, 3.4f, -2.6f, -2.8f, 3.0f, -2.2f};
    private static final float BZ = 2.7f, BS = 1.25f;
    /** Three claws push a stone bowl out of the ground; the first fire wakes in it, tall and quiet; brands fly from it to every friend and stand as a crown of flames over each head. */
    private static void kindle(MagicMesh m, float t) {
        float up = ease((t - 0.5f) / 9), down = smooth((t - 52) / 9), sink = 3.4f * (1 - up) + 3.4f * down, fire = smooth((t - 9) / 10) * (1 - smooth((t - 48) / 7)), rim = 1.9f * BS;
        if (sink < 3.3f) { face(0.35f, 0); Props.thing(m, KIT_DRAGONB, BRAZIER, 0, -sink, BZ, ux, uy, uz, sx, sy, sz, BS, sink / BS - 0.1f, 99, 1, 0.12f * fire, ORANGE, 0); }
        dust(m, t, 5, 0, BZ, 0.9f, 2.6f, 0.7f, 0.85f, 10, t / 16, EARTH, ASH); dust(m, t, 9, 0, BZ, 0.9f, 2.2f, 0.5f, 0.7f, 8, (t - 52) / 10, EARTH, ASH);
        if (fire > 0.02f) {
            float quiet = 0.95f + 0.05f * sin(t * 0.25f), y = rim - 0.15f - sink;
            m.halo(0, y + 1.5f, BZ, 0.9f, 3.6f * fire, alpha(ORANGE, 0.55f * fire));
            for (int i = 0; i < 6; i++) { float a = i * 1.047f + 0.3f; tongue(m, t, i, cos(a) * 0.82f, y, BZ + sin(a) * 0.82f, (1.15f + 0.45f * rnd(i, 2)) * fire, -cos(a) * 0.45f, -sin(a) * 0.45f, 0xFFFFFFFF); }
            for (int i = 0; i < 3; i++) { float a = i * 2.094f + 1.1f; tongue(m, t * 0.8f, i + 7, cos(a) * 0.36f, y + 0.05f, BZ + sin(a) * 0.36f, 2.4f * fire * quiet, -cos(a) * 0.25f, -sin(a) * 0.25f, 0xFFFFFFFF); }
            tongue(m, t * 0.7f, 11, 0, y + 0.1f, BZ, 3.9f * fire * quiet, 0, 0, 0xFFFFFFFF);
            m.sprite(SOFT, true, 0, y + 0.9f, BZ, 1.7f * fire, 0, alpha(GOLD, 0.45f * fire)); embers(m, t, m.some(9, 5), 3, 0, y + 0.8f, BZ, 0.7f, 4.6f, fire);
            for (int i = 0; i < 4; i++) { float f = frac(i * 0.25f + t * 0.02f); puff(m, i, t, 0.3f * sin(t * 0.1f + i * 2), y + 3.4f + 2.6f * f, BZ, 0.35f + 0.75f * f, SMOKED, 0.5f * fire * sin(PI * f)); }
        }
        int n = m.places < 0 ? 4 : Math.min(5, m.places);
        for (int k = 0; k <= n; k++) {                                            // one for the caster too
            float ax = 0, ay = 0, az = 0; if (k < n) { ax = m.places < 0 ? KIN[k * 2] : m.place[k * 3]; ay = m.places < 0 ? 0 : m.place[k * 3 + 1]; az = m.places < 0 ? KIN[k * 2 + 1] : m.place[k * 3 + 2]; if (ax * ax + az * az < 0.3f) continue; }
            float go = (t - 13 - 0.8f * (k % 5)) / 8, f = smooth(go), hy = ay + 2.35f, x = mix(0, ax, f), z = mix(BZ, az, f), y = mix(rim + 0.6f, hy, f) + 2.4f * 4 * f * (1 - f) * 0.8f, off = smooth((t - 51) / 8), on = clamp((go - 0.9f) * 4) * (1 - off);
            if (go > 0 && go < 1) {
                float q = f + 0.05f, X = mix(0, ax, q), Z = mix(BZ, az, q), Y = mix(rim + 0.6f, hy, q) + 1.92f * 4 * q * (1 - q); aim(X - x, Y - y, Z - z); nod(PI / 2 + go * 6.28f); put(m, BRAND, x, y, z, 1.25f);
                for (int p = 0; p < 2; p++) { for (int i = 0; i <= 6; i++) { float g = Math.max(0, f - i * 0.055f); m.point(mix(0, ax, g), mix(rim + 0.6f, hy, g) + 1.92f * 4 * g * (1 - g), mix(BZ, az, g), (p == 0 ? 0.42f : 0.2f) * (1 - i / 6.5f), alpha(p == 0 ? RED : GOLD, 1 - i / 6f)); } m.ribbon(FLAME, p == 1, 1, t * 0.09f); }
                tongue(m, t, k, x + ux * 0.6f, y + uy * 0.6f - 0.2f, z + uz * 0.6f, 1.1f, 0, 0, 0xFFFFFFFF);
            }
            if (on > 0.02f) {
                float pop = 1 + 0.5f * clamp(1 - (go - 1) * 1.2f), h = hy + 0.06f * sin(t * 0.15f + k), w = 0.44f * 1.15f * on; face(t * 0.03f + k, 0); put(m, CIRCLET, ax, h, az, 1.3f * on);
                for (int i = 0; i < 7; i++) { float a = i * 0.8976f + t * 0.03f; tongue(m, t, i + k * 3, ax + cos(a) * w, h, az + sin(a) * w, (i % 2 == 0 ? 0.95f : 0.66f) * on * pop, cos(a) * 0.12f, sin(a) * 0.12f, 0xFFFFFFFF); }
                m.halo(ax, h + 0.3f, az, 0.5f, 1.15f * on, alpha(ORANGE, 0.5f * on)); m.sprite(SPARK, true, ax, h + 0.3f, az, 1.6f * clamp(1 - (go - 1) * 1.3f), k, alpha(CREAM, on));
                for (int i = 0; i < 3; i++) { float q = frac(i * 0.33f + t * 0.03f), a = i * 2.1f + k; m.streak(SPARK, true, ax + cos(a) * 0.45f, ay + 2.1f * (1 - q) + 0.1f, az + sin(a) * 0.45f, 0, 0.3f, 0, 0.10f, alpha(ORANGE, 0.3f * on * sin(PI * q)), alpha(GOLD, on * sin(PI * q))); }      // warmth runs down them
            }
        }
    }

    // ------------------------------------------------------------------ Last Ember
    /** All light goes into the caster; plates of black lava close over them until only a red point glows in the breast. Silence. Then the crust bursts, and a low wall of fire rolls out with thick smoke behind it. */
    private static void ember(MagicMesh m, float t) {
        float in = span(t, 1, 8, 17, 23), dark = span(t, 2, 16, 29, 32), e = t - 30, pulse = 0.5f + 0.5f * sin(t * 0.9f);
        if (dark > 0.02f) m.sign(SOFT, false, 0, 0.05f, 0, 0, 1, 0, 8.5f * dark, 0, alpha(SOOT, 0.88f * dark));
        if (in > 0.02f) for (int i = 0, n = m.some(16, 9); i < n; i++) {          // long flames of light drawn into the breast from all sides
            float q = frac(rnd(i, 2) + t * 0.055f), a = i * 2.4f, h = 0.2f + 3.4f * rnd(i, 3), on = in * sin(PI * q);
            for (int j = 0; j <= 5; j++) { float f = clamp(1 - q * 1.15f + j * 0.045f * (1 + q)), r = 7.5f * f; m.point(cos(a + f * 0.5f) * r, mix(1.25f, h, f), sin(a + f * 0.5f) * r, 0.20f * sin(PI * (j + 0.4f) / 5.8f) + 0.02f, alpha(j < 2 ? GOLD : i % 2 == 0 ? ORANGE : RED, on * (1 - j / 6f))); }
            m.ribbon(FLAME, true, 0.8f, t * 0.06f);
        }
        int at = 0;
        for (int r = 0; r < 3; r++) for (int i = 0, n = r == 2 ? 5 : 6; i < n; i++, at++) {
            float a = TAU * i / n + r * 0.45f, close = clamp((t - 3 - r * 4 - (i * 5 % n) * 0.7f) / 7), shut = close * close * (3 - 2 * close), fly = clamp(e / (13 + 5 * rnd(at, 4))), c = sin(a), d = cos(a);
            Props.Model p = r == 0 ? CRUST0 : r == 1 ? CRUST1 : CRUST2; float my = r == 0 ? 0.45f : r == 1 ? 1.5f : 2.5f;
            if (close <= 0 || fly >= 1) continue;
            float far = e > 0 ? (3.4f + 4.5f * rnd(at, 5)) * ease(fly) : 1.9f * (1 - shut), h = e > 0 ? (1.2f + 2.6f * rnd(at, 6)) * 4 * fly * (1 - fly) - my * fly : -(my + 1.1f) * (1 - shut) + 0.9f * sin(PI * shut), tr = t > 26 && e < 0 ? 0.035f * sin(t * 6 + at) : 0, s = e > 0 ? 1 - 0.5f * smooth(fly * 2 - 1) : 0.35f + 0.65f * shut;
            float w = e > 0 ? fly : (1 - shut) * 0.35f; face(a + w * 2, w * 6 * (0.5f + rnd(at, 7))); float cool = t < 30 ? 0.62f * smooth((t - 17) / 7) * (1 - smooth((t - 26.5f) / 3)) : 0;
            float ox = ux * my * s + fx * 1.35f * s, oy = uy * my * s + fy * 1.35f * s, oz = uz * my * s + fz * 1.35f * s;      // it turns round its own middle
            put(m, p, c * (1.35f + far + tr) - ox, my + h - oy, d * (1.35f + far + tr) - oz, s, cool, SOOT, 0);
        }
        float cap = clamp((t - 15) / 6); if (cap > 0 && e < 9) { float q = clamp(e / 9); face(0.3f + q * 4, q * 5); put(m, CRUSTTOP, 0, (e > 0 ? 5 * q * (1 - q) * 3 : 2.2f * (1 - cap * cap)), 0, 1, t < 30 ? 0.6f * smooth((t - 17) / 7) * (1 - smooth((t - 26.5f) / 3)) : 0, SOOT, 0); }
        float breast = smooth((t - 6) / 10) * (e < 0 ? 1 : clamp(1 - e / 4));
        if (breast > 0.02f) { float x = m.eye(0), y = m.eye(1) - 1.35f, z = m.eye(2), l = 1.75f / Math.max(1, (float) Math.sqrt(x * x + y * y + z * z)), hush = t > 21 ? 0.55f + 0.45f * pulse : 1; x *= l; y *= l; z *= l; m.sprite(SOFT, true, x, 1.35f + y, z, 1.25f * breast * hush, 0, alpha(RED, 0.95f * breast)); m.sprite(SOFT, true, x, 1.35f + y, z, 0.5f * breast * hush, 0, alpha(GOLD, breast)); m.sprite(SPARK, true, x, 1.35f + y, z, 1.1f * breast * hush, 0, alpha(ORANGE, breast)); }
        for (int i = 0; i < 6; i++) { float q = frac(i * 0.167f + t * 0.03f); puff(m, i, t, 0.9f * sin(i * 2.1f), 3.0f + 1.8f * q, 0.9f * cos(i * 2.1f), 0.3f + 0.5f * q, SMOKED, 0.55f * span(t, 18, 23, 30, 32) * sin(PI * q)); }
        if (e <= 0) return;
        float run = ease(e / 24), R = 1.0f + 11.0f * run, off = smooth((t - 54) / 18), high = 3.3f * (1 - 0.22f * run) * clamp(e / 4) * (1 - off), flash = clamp(1 - e / 7);
        m.sprite(SOFT, true, 0, 1.5f, 0, 6.5f * (0.5f + 0.5f * ease(e / 3)), 0, alpha(ORANGE, 0.8f * flash)); m.sprite(SPARK, true, 0, 1.4f, 0, 6 * flash, 0.4f, alpha(CREAM, flash));
        for (int i = 0, n = m.some(48, 26); i < n; i++) { float a = TAU * i / n + 0.1f, w = R - 1.0f - 2.4f * rnd(i, 31); if (w < 0.6f) continue; puff(m, i * 2, t, cos(a) * w, high * 0.55f + 2.2f * rnd(i, 32) * run + 1.8f * off, sin(a) * w, 1.5f + 1.0f * rnd(i, 33) + 0.8f * off, i % 3 == 0 ? SOOT : i % 3 == 1 ? SMOKED : 0xFF24181A, 0.92f * clamp(e / 5) * (1 - smooth((t - 56) / 17))); }      // thick smoke behind it
        m.sign(SOFT, false, 0, 0.05f, 0, 0, 1, 0, R * 1.25f, 0, alpha(SOOT, 0.95f * (1 - smooth((t - 58) / 15))));      // burnt ground
        for (int row = 0; row < 3; row++) for (int i = 0, n = m.some(row == 0 ? 72 : row == 1 ? 60 : 44, 26); i < n; i++) { float a = TAU * (i + 0.37f * row) / n + 0.13f * rnd(i, 41), r = R + (row == 0 ? 0.55f : row == 1 ? -0.25f : -1.1f) + 0.5f * rnd(i, 44), c = cos(a), d = sin(a); if (r > 0.4f) tongue(m, t, i + row * 5, c * r, 0, d * r, high * (row == 0 ? 0.50f + 0.45f * rnd(i, 42) : row == 1 ? 0.75f + 0.40f * rnd(i, 45) : 1.0f + 0.4f * rnd(i, 43)) * (0.45f + 0.55f * clamp(R / 6)), c * 0.9f * high * 0.5f, d * 0.9f * high * 0.5f, 0xFFFFFFFF); }
        for (int i = 0, n = m.some(22, 12); i < n; i++) { float a = i * 2.4f, r = R * (0.2f + 0.6f * rnd(i, 51)), life = clamp((t - 34 - 6 * rnd(i, 52)) / 5) * (1 - smooth((t - 56 - 8 * rnd(i, 53)) / 8)); tongue(m, t, i, cos(a) * r, 0, sin(a) * r, (0.9f + 0.9f * rnd(i, 54)) * life, 0, 0, 0xFFFFFFFF); }      // what goes on burning
        embers(m, t, m.some(14, 8), 61, 0, 0.3f, 0, R * 0.9f, 4.0f, clamp(e / 6) * (1 - off));
    }

    // ------------------------------------------------------------------ True Shape
    private static final float[] c = new float[12], w = new float[12];
    private static final int[] tone = new int[4];
    /** A model drawn as glowing amber: see-through, dark gold where you look through it, bright along its outlines, and it thins away towards the ground. */
    private static void amber(MagicMesh m, float t, Props.Model d, float x, float y, float z, float scale, float on) {
        if (on <= 0.02f || scale < 0.02f) return;
        float ex = m.eye(0), ey = m.eye(1), ez = m.eye(2);
        for (int p = 0; p < (t > 54 ? 1 : 2); p++) for (int i = 0; i < d.faces; i++) {
            System.arraycopy(d.at, i * 12, c, 0, 12);
            for (int k = 0; k < 12; k += 3) { w[k] = x + (sx * c[k] + ux * c[k + 1] + fx * c[k + 2]) * scale; w[k + 1] = y + (sy * c[k] + uy * c[k + 1] + fy * c[k + 2]) * scale; w[k + 2] = z + (sz * c[k] + uz * c[k + 1] + fz * c[k + 2]) * scale; }
            float ax = w[6] - w[0], ay = w[7] - w[1], az = w[8] - w[2], bx = w[9] - w[3], by = w[10] - w[4], bz = w[11] - w[5], nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx, l = (float) Math.sqrt(nx * nx + ny * ny + nz * nz); if (l < 1e-7f) continue;
            float vx = ex - w[0], vy = ey - w[1], vz = ez - w[2], f = (nx * vx + ny * vy + nz * vz) / l / (float) Math.sqrt(vx * vx + vy * vy + vz * vz); if (f <= 0) continue;
            float edge = 1 - f, sun = 0.5f + 0.5f * (ny / l * 0.75f + nx / l * 0.35f - nz / l * 0.3f); 
            for (int k = 0; k < 4; k++) { float h = clamp((w[k * 3 + 1] - 1.0f) / 1.8f); int pic = d.col[i * 4 + k]; float shade = (pic >> 16 & 255) / 255f; tone[k] = p == 0 ? alpha(blend(BROWN, AMBER, clamp(0.12f + 0.75f * sun * shade + 0.35f * edge)), on * h * (0.60f + 0.34f * edge)) : alpha(edge > 0.6f ? GOLD : ORANGE, on * h * (0.24f + 0.70f * clamp((edge - 0.3f) * 1.2f))); }
            m.node(w[0], w[1], w[2], p == 0 ? 0.5f : w[0] * 0.3f, p == 0 ? 0.5f : w[1] * 0.3f - t * 0.04f, tone[0]); m.node(w[3], w[4], w[5], p == 0 ? 0.5f : w[3] * 0.3f, p == 0 ? 0.5f : w[4] * 0.3f - t * 0.04f, tone[1]); m.node(w[9], w[10], w[11], p == 0 ? 0.5f : w[9] * 0.3f, p == 0 ? 0.5f : w[10] * 0.3f - t * 0.04f, tone[3]); m.node(w[6], w[7], w[8], p == 0 ? 0.5f : w[6] * 0.3f, p == 0 ? 0.5f : w[7] * 0.3f - t * 0.04f, tone[2]);
            m.net(p == 0 ? SOFT : FLAME, p == 1, 2);
        }
    }
    /** The old sigil writes itself on the ground; out of it the old shape stands up behind the caster, a dragon of glowing amber, spreads its wings, bows its head and flows into them. Its veins of ember and its crown of horns stay. */
    private static void shape(MagicMesh m, float t) {
        m.sigil(SIGN_DRAGONB, 0, 0.07f, 0, 0, 1, 0, 3.6f, t * 0.012f, 0.10f, clamp(t / 15), clamp((t - 46) / 14), AMBER, GOLD);
        m.sign(SOFT, false, 0, 0.05f, 0, 0, 1, 0, 4.4f, 0, alpha(BLOOD, 0.6f * span(t, 1, 10, 44, 58)));
        float rise = ease((t - 9) / 17), flow = smooth((t - 50) / 12), bow = smooth((t - 41) / 9), spread = ease((t - 17) / 9), on = smooth((t - 9) / 8) * (1 - smooth((t - 57) / 5)), K = 1.18f * (0.35f + 0.65f * rise) * (1 - 0.80f * flow), breath = sin(t * 0.16f), beat = sin(t * 0.22f) * spread;
        float X = 0, Y = mix(1.0f, 4.1f + 0.12f * breath, rise), Z = mix(-0.6f, -1.9f, rise); Y = mix(Y, 1.4f, flow); Z = mix(Z, 0, flow);
        if (on > 0.02f) {
            m.halo(X, Y + 1.5f, Z, 1.8f, 7.0f * K / 1.18f, alpha(ORANGE, 0.42f * on));
            float lean = 0.10f + 0.30f * bow;
            float tx = 0, ty = -1.1f * K, tz = -0.4f * K, ta = 2.55f, tb = 0;                                                    // the tail, from its end of the back
            for (int i = 0; i < 7; i++) { float s = K * (1.55f - 0.19f * i), dx = sin(tb) * sin(ta), dy = cos(ta), dz = -cos(tb) * sin(ta); stand(dx, dy, dz, 0, 1, 0); amber(m, t, ELDERNECK, X + tx, Y + ty, Z + tz, s, on); tx += dx * s * 0.95f; ty += dy * s * 0.95f; tz += dz * s * 0.95f; ta -= i < 4 ? 0.20f : -0.05f; tb += 0.17f + 0.08f * sin(t * 0.12f - i * 0.6f); }
            for (int s = -1; s <= 1; s += 2) { face(0, lean * 0.5f); float ox = ux * 1.2f + s * sx * 1.05f - fx * 0.5f, oy = uy * 1.2f - fy * 0.5f, oz = uz * 1.2f - fz * 0.5f; spin(s * (1.25f * (1 - spread) + 0.22f + 0.45f * bow)); roll(s * (0.55f * (1 - spread) - 0.10f - 0.12f * beat + 0.25f * bow)); amber(m, t, s > 0 ? ELDERWINGR : ELDERWINGL, X + ox * K, Y + oy * K, Z + oz * K, K * 0.92f, on); }
            face(0, lean * 0.5f); amber(m, t, ELDERCHEST, X, Y, Z, K, on);
            float nx = 0, ny = 1.75f * K, nz = 0.25f * K, a = -0.62f + 0.25f * bow;
            for (int i = 0; i < 5; i++) { float s = K * (1.20f - 0.09f * i), dy = cos(a), dz = sin(a); stand(0, dy, dz, 0, 0, 1); amber(m, t, ELDERNECK, X, Y + ny, Z + nz, s, on); ny += dy * s * 0.92f; nz += dz * s * 0.92f; a += 0.36f + 0.22f * bow; }
            float roar = span(t, 22, 27, 34, 42), pitch = -0.22f * roar + 0.95f * bow + 0.03f * breath; face(0.10f * sin(t * 0.09f) * (1 - bow), pitch); float hx = X, hy = Y + ny + 0.10f * K, hz = Z + nz + 0.45f * K; amber(m, t, ELDERHEAD, hx, hy, hz, K * 1.12f, on);
            for (int s = -1; s <= 1; s += 2) { float k = K * 1.12f, qx = sx * 0.68f * s + ux * 0.28f + fx * 0.52f, qy = sy * 0.68f * s + uy * 0.28f + fy * 0.52f, qz = sz * 0.68f * s + uz * 0.28f + fz * 0.52f; m.sprite(SOFT, true, hx + qx * k, hy + qy * k, hz + qz * k, 0.55f, 0, alpha(CREAM, on * rise)); m.sprite(SPARK, true, hx + qx * k, hy + qy * k, hz + qz * k, 0.9f, 0, alpha(GOLD, on * rise)); }
            float gx = hx + fx * 1.9f * K, gy = hy + (fy * 1.9f - uy * 0.2f) * K, gz = hz + fz * 1.9f * K; nod(0.10f + 0.50f * roar); amber(m, t, ELDERJAW, hx, hy - 0.08f * K, hz, K * 1.12f, on);
            if (roar > 0.05f) for (int i = 0; i < 6; i++) { float q = frac(i * 0.167f + t * 0.06f); puff(m, i, t, gx + 0.5f * sin(i * 2.3f) * q, gy + 0.3f * q, gz + 2.2f * q, 0.3f + 0.7f * q, i % 2 == 0 ? RED : ORANGE, 0.8f * roar * sin(PI * q)); }
            for (int k = 0; k < 7; k++) {                                         // below the breast it is only flowing fire that comes up out of the sigil
                float a0 = k * 0.8976f + t * 0.03f; for (int i = 0; i <= 7; i++) { float f = i / 7f, r = mix(1.9f, 0.8f, f) * (1 - 0.25f * sin(f * 5 + t * 0.12f + k)); m.point(cos(a0 + f * 1.1f) * r, 0.1f + (Y - 0.6f) * f, mix(0, Z, f) + sin(a0 + f * 1.1f) * r, (0.55f - 0.2f * f) * K / 1.18f, alpha(k % 2 == 0 ? AMBER : RED, 0.75f * on * sin(PI * clamp(0.08f + f * 0.9f)))); }
                m.ribbon(FLAME, k % 2 == 0, 1.2f, -t * 0.05f);
            }
        }
        if (flow > 0.02f && t < 68) for (int k = 0, n = m.some(12, 8); k < n; k++) { float q = clamp((t - 49 - 0.7f * k) / 9), a = k * 2.4f, on2 = sin(PI * q); if (q <= 0 || q >= 1) continue; for (int i = 0; i <= 6; i++) { float f = clamp(1 - q * 1.2f + i * 0.06f), r = 5.0f * f; m.point(cos(a) * r, 1.2f + 6.5f * f * (0.4f + 0.6f * rnd(k, 3)), -2.2f * f + sin(a) * r * 0.5f, 0.30f * sin(PI * (i + 0.5f) / 7) , alpha(i < 3 ? GOLD : ORANGE, on2)); } m.ribbon(FLAME, true, 1, t * 0.08f); }
        float stay = smooth((t - 56) / 7) * (1 - smooth((t - 76) / 7.5f));
        if (stay > 0.02f) {
            float g = 0.75f + 0.25f * sin(t * 0.5f), pop = clamp(1 - (t - 60) / 8);
            face(0, 0); put(m, HORNCROWN, 0, 1.98f, 0, 1.25f * stay * (1 + 0.3f * pop * clamp((t - 60) * 2)), 0.25f * g, AMBER, 0); m.halo(0, 2.6f, 0, 0.6f, 1.7f * stay, alpha(ORANGE, 0.55f * stay));
            for (int k = 0; k < 6; k++) for (int p = 0; p < 2; p++) { float a = k * 1.047f + 0.4f; for (int i = 0; i <= 12; i++) { float f = i / 12f, b = a + 0.28f * sin(f * 6 + k * 1.7f) + 0.10f * sin(f * 17 + k), r = 0.33f + 0.10f * sin(PI * f); m.point(sin(b) * r, 0.1f + 1.55f * f * (0.7f + 0.3f * rnd(k, 5)), cos(b) * r, (p == 0 ? 0.11f : 0.045f) * (1 - 0.7f * f), alpha(p == 0 ? RED : GOLD, stay * (p == 0 ? 0.6f : g))); } m.ribbon(p == 0 ? SOFT : RIBBON, p == 1, p == 0 ? 0 : 2, p == 0 ? 0.5f : -t * 0.05f); }
            m.sprite(SOFT, true, 0, 1.2f, 0, 1.9f * (0.6f + pop), 0, alpha(ORANGE, stay * (0.25f + 0.6f * pop))); embers(m, t, 8, 71, 0, 0.2f, 0, 0.9f, 2.8f, stay);
        }
    }

    // ------------------------------------------------------------------ Rain of Dead Crowns
    private static final float[] FALLX = {0.2f, -6.4f, 5.4f, -2.6f, 8.8f, -8.6f, 2.8f, -4.4f, 7.6f, 1.6f}, FALLZ = {8.6f, 5.4f, 4.4f, 13.0f, 9.0f, 10.4f, 16.6f, 17.0f, 13.8f, 3.6f};
    private static final Props.Model[] KINGS = {CROWNJEWEL, CROWNIRON, CROWNBONE, CROWNWREATH, CROWNTHORN};
    /** Ten broken crowns, big as cart wheels, hang turning in a dusk high over the place; one after the other falls, rings on the ground, rolls or rocks and tips over, and the ghost flame in it goes out. */
    private static void crowns(MagicMesh m, float t) {
        float off = smooth((t - 62) / 13), sky = span(t, 0, 12, 40, 54);
        for (int i = 0, n = m.some(16, 10); i < n; i++) { float a = i * 2.4f, r = 9.0f * (float) Math.sqrt((i + 0.5f) / n); puff(m, i * 2, t, cos(a) * r, 13.4f + 1.0f * sin(i * 3f), 8.4f + sin(a) * r, 3.0f + 0.9f * rnd(i, 2), i % 3 == 0 ? 0xFF4A2A3A : i % 3 == 1 ? 0xFF5E3A3E : 0xFF7A4A40, 0.70f * sky); }
        for (int k = 0; k < 10; k++) {
            float land = 28 + 2.2f * k, x = FALLX[k], z = FALLZ[k], S = 1.80f - 0.12f * (k % 3), in = ease((t - 1 - k * 0.7f) / 8), f = clamp((t - land + 9) / 9), e = t - land, a0 = k * 1.7f; if (in <= 0) continue;
            boolean rolls = k % 2 == 1; Props.Model d = KINGS[k % 5]; off = smooth((t - Math.min(62, land + 25)) / 11); float X = x, Y, Z = z, s = S * in; int glowTone = 0xFFB8F0E0;
            if (e < 0) { float g = f * f; Y = mix(11.6f + 0.8f * sin(k * 2.1f) + 0.2f * sin(t * 0.15f + k), rolls ? S : 0.3f, g); if (rolls) { face(a0, 0.25f * sin(t * 0.1f + k) * (1 - f)); spin(t * 0.06f); nod(PI / 2 * g + (g - g * g) * 5); } else { face(a0 + t * 0.06f, 0.28f + 6.05f * g); } }
            else if (rolls) {                                                     // on its edge: it rolls in a bend and tips over
                float q = clamp(e / 16), go = 3.0f * ease(q), tip = smooth((e - 12) / 6), b = a0 + 0.9f * q; X += cos(a0) * go * 0.8f; Z += sin(a0) * go * 0.8f; float hop = 0.9f * Math.max(0, 1 - e / 5) * Math.abs(sin(e * 0.63f)); Y = mix(S, 0.1f, tip) + hop;
                float ox = -sin(b), oz = cos(b), h = tip * PI / 2; stand(ox * cos(h), sin(h), oz * cos(h), 0, 1, 0.01f); spin(go / S * 1.0f); Y = Math.max(Y, 0.05f);
            } else { float rock = 0.55f * Math.max(0, 1 - e / 17), q = e * 0.75f; Y = 0.05f + S * sin(rock) * 0.9f + 1.1f * Math.max(0, 1 - e / 5) * Math.abs(sin(e * 0.63f)); stand(sin(rock) * cos(q), cos(rock), sin(rock) * sin(q), 0, 0, 1); spin(a0); }
            put(m, d, X, Y, Z, s * (1 - 0.35f * off), 0.20f * clamp(1 - Math.abs(e) / 5), GOLD, off);
            if (e < 0) { m.sign(SOFT, false, x, 0.05f + 0.004f * k, z, 0, 1, 0, S * (0.7f + 1.0f * f), 0, alpha(SOOT, (0.35f + 0.5f * f) * in)); if (f > 0.05f) { for (int i = 0; i <= 5; i++) { float q = Math.max(0, f - i * 0.09f); m.point(x, mix(11.6f, 0.4f, q * q) + 0.4f, z, S * 0.75f * (1 - i / 5.5f), alpha(i < 2 ? ORANGE : BLOOD, 0.75f * (1 - i / 5f) * f)); } m.ribbon(FLAME, false, 1.3f, t * 0.07f); } }
            float live = e < 0 ? 0.6f * in : clamp(1 - (e - 3) / 13);             // the ghost flame
            if (live > 0.02f) for (int i = 0; i < 3; i++) { float a = i * 2.1f + k, h = (e < 0 ? 1.4f : 2.5f) * live * (0.8f + 0.2f * sin(t * 0.6f + i * 2)), y = e < 0 ? Y - 0.1f : 0.25f, xx = X + cos(a) * 0.35f * S, zz = Z + sin(a) * 0.35f * S; m.streak(LICK, false, xx, y, zz, 0.15f * sin(t * 0.3f + i), h, 0, 0.60f * live + 0.1f, alpha(0xFF1E7A74, 0.95f), alpha(0xFF4CC4B0, 0.9f)); if (i == 0) m.streak(LICK, true, X, y, Z, 0.1f * sin(t * 0.3f), h * 0.75f, 0, 0.34f * live + 0.05f, glowTone, alpha(glowTone, 0.7f)); }
            if (e >= 0 && e < 16) { float q = clamp(1 - e / 5); m.sprite(SPARK, true, x, 0.7f, z, 3.0f * q, k, alpha(CREAM, q)); dust(m, t, 100 + k * 5, x, z, 0.8f * S, 2.1f * S, 0.7f, 0.75f, 7, e / 15, EARTH, 0xFFA08870); sparks(m, 5, 200 + k, x, 0.4f, z, 2.4f, 2.0f, e / 11, ORANGE, GOLD); }
            if (e >= 13 && e < 22) puff(m, k, t, X, 0.5f + (e - 13) * 0.12f, Z, 0.4f + 0.07f * (e - 13), ASH, 0.8f * (1 - (e - 13) / 9));      // it has gone out
        }
    }

    // ------------------------------------------------------------------ Coil of Ages
    private static final float LAPS = 1.75f, ROOM = 7.6f;
    /** How tight the coil is: it closes in three heaves. */
    private static float tight(float t) { return 1 - 0.14f * (smooth((t - 25) / 4) + smooth((t - 35) / 4) + smooth((t - 45) / 4)); }
    /** Where the back of the tail lies after {@code s} of its way (0 = where it comes out of the ground), and how thick it is there. */
    private static float thick;
    private static void lie(float s, float t, float end) {
        float a = 2.4f + TAU * LAPS * s, k = tight(t), over = smooth((s - 0.44f) / 0.16f); thick = 1.45f * (1 - 0.60f * clamp(1 - (end - s) / 0.75f)); float r = (ROOM - 0.55f * s) * k * (1 - 0.05f * over);
        px = cos(a) * r; pz = sin(a) * r; py = thick * 0.82f + over * 2.15f + 2.6f * smooth((s - 0.86f) / 0.14f) * clamp(end * 1.4f - 0.4f) - 4.2f * (1 - smooth(s / 0.07f)) + 0.12f * sin(s * 40 - t * 0.35f) * (t < 26 ? 1 : 0.3f);
    }
    /** A giant tail with rings of age, moss and old spears in its scales breaks out of the ground, winds one and a half times round the foes, closes in three heaves and sinks again. */
    private static void coil(MagicMesh m, float t) {
        float end = 1.0f * ease((t - 5) / 21), sink = 8.2f * smooth((t - 65) / 17), heave = span(t, 26, 29, 30, 34) + span(t, 36, 39, 40, 44) + span(t, 46, 49, 50, 55), open = ease((t - 1) / 7);
        if (t < 24) {                                                            // the ground bulges and breaks where it comes out
            float x = cos(2.4f) * ROOM, z = sin(2.4f) * ROOM; dust(m, t, 3, x, z, 0.4f, 2.6f, 2.4f, 1.3f, 14, t / 22, EARTH, ASH); rubble(m, MOONROCK, MOONBIT, 9, x, 0.2f, z, 0.6f, 3.0f, 1.6f, 0.9f, 7, (t - 3) / 17, 0.8f, 0xFF4A3020);
            m.sprite(SOFT, true, x, 0.4f, z, 2.6f * open, 0, alpha(ORANGE, 0.6f * span(t, 1, 6, 12, 22)));
        }
        if (end > 0.01f) {
            float s = end; int i = 0; lie(s, t, end); float qx = px, qy = py, qz = pz;
            while (s > 0 && i < 46) {                                            // from the tip back to the hole
                float step = thick * 1.75f / (TAU * LAPS * ROOM * tight(t)), n = Math.max(0, s - step); lie(n, t, end); float x = px, y = py, z = pz, th = thick, dx = qx - x, dy = qy - y, dz = qz - z, l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz); if (l < 0.05f) break;
                stand(dx, dy, dz, -x * 0.35f, 1 * ROOM, -z * 0.35f); float squeeze = 1 + 0.07f * heave * sin(i * 0.9f + t * 0.8f);
                if (y - sink > -1.6f) put(m, i == 0 ? TAILTIP : i % 6 == 3 ? TAILOLD : TAIL, x, y - sink, z, i == 0 ? th * 0.95f : th * squeeze, 0.16f * heave, ORANGE, 0);
                qx = x; qy = y; qz = z; s = n; i++;
            }
        }
        for (int i = 0, n = m.some(9, 9); i < n; i++) {                          // earth is pushed along where it slides
            float s = i / (float) n * end * 0.66f; if (s <= 0) continue; lie(s, t, end); float q = frac(t * 0.06f + i * 0.37f), on = Math.max(span(t, 6, 12, 22, 28), Math.max(heave, span(t, 64, 68, 76, 82))); puff(m, i, t, px * (0.86f - 0.12f * q), 0.3f + 0.6f * q, pz * (0.86f - 0.12f * q), 0.7f + 0.7f * q, i % 3 == 0 ? ASH : EARTH, 0.85f * on * sin(PI * q));
        }
        if (heave > 0.03f) for (int i = 0, n = m.some(14, 8); i < n; i++) { float a = TAU * i / n, r = ROOM * tight(t) - 1.4f; for (int j = 0; j <= 4; j++) { float f = j / 4f, q = r * (1 - 0.55f * f) ; m.point(cos(a + 0.1f * f) * q, 0.25f + 0.25f * sin(PI * f), sin(a + 0.1f * f) * q, 0.34f * (1 - f) + 0.02f, alpha(j == 0 ? GOLD : ORANGE, heave * (1 - f))); } m.ribbon(FLAME, true, 1, -t * 0.08f); }      // the squeeze runs inward
        embers(m, t, m.some(12, 7), 31, 0, 0.4f, 0, ROOM * tight(t), 3.4f, span(t, 20, 27, 60, 70));
    }
}
