package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.FollowerFxMesh;
import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Ragnarok Hunt: Gleipnir is written round the field link by link, four more chains of light run up into the storm and hold the wolf by the neck, who looks down out of it over the middle of the ring. He tears loose, howls, and hunts: he turns to one foe after the other, his cold breath pours down on it and three claws of light rake it.
 * At the end he snaps once more and sinks back into the storm while the chain springs apart. The wolf's head is a Blender model ({@link GreatWolf#hunter}).
 */
final class RagnarokHunt {
    private static final int WHITE = 0xFFF2FEFF, CYAN = 0xFF58E8FF, SKY = 0xFF3AB4F0, DEEP = 0xFF1C78C8, FUR = 0xFFDCE6FA, FUR_MID = 0xFF8E9CD6, FUR_DARK = 0xFF46508E, NIGHT = 0xFF20264A, GOLD_PALE = 0xFFFFE9A8, GOLD = 0xFFF0B040, GOLD_DARK = 0xFFA8641C;
    private static final float TAU = 6.2832f, R = 12, SKY_Y = 13, GAP = 0.9f, BREAK = 16, END = 57;
    private static final int PARTS = 11;
    private static final float[] HIT = {20, 27, 34, 41, 48, 55}, FOES = {4.4f, 4.2f, -5.2f, 5.4f, 2.2f, -6};
    /** The wolf's head at this moment: the middle of it (0-2), his right (3-5), up (6-8) and forward (9-11), his size (12). {@code baked}: the same where the file has it, looking down into the ring at no one. Render thread only. */
    private static final float[] h = new float[13], baked = new float[12], seen = new float[10], at = new float[3];
    /** Near enough for the soft glow under things. */
    private static boolean near;

    private RagnarokHunt() {}

    static void draw(MagicMesh m, float t) {
        if (t >= 80) return;
        head(m, t);
        near = m.some(10, 1) >= 5;
        m.sigil(SIGIL_STORM, 0, 0.06f, 0, 0, 1, 0, 3.6f, t * 0.03f, 0.12f, t / 11, smooth((t - 15) / 7), CYAN, GOLD);
        storm(m, t);
        gleipnir(m, t);
        if (t < BREAK + 11) bonds(m, t);
        if (h[12] > 0.3f) { GreatWolf.hunter(m, h, jaw(t), 0.10f + 0.5f * smooth((t - 60) / 4), clamp((t - 62) / 2.5f)); collar(m, t); mouth(m, t); }
        howl(m, t);
        for (int i = 0; i < HIT.length; i++) if (t > HIT[i] - 4) hunt(m, t, i);
        snow(m, t);
    }

    /** The solid head of the file goes where he really looks. (The head is a model of its own now, {@link GreatWolf#hunter}; the file holds no shapes.) */
    static void hang(FollowerFxMesh solid) { solid.hang(baked, h); }

    /** How far his jaws are open: half all the time, wide for the howl and before each blow. */
    private static float jaw(float t) {
        float wide = clamp((t - 23) / 3) * (1 - clamp((t - 33) / 5));
        for (float hit : HIT) wide = Math.max(wide, Math.min(clamp((t - hit + 5.5f) / 3), 1 - clamp((t - hit - 1) / 6)));
        return 0.16f + 0.42f * smooth(wide);
    }

    /**
     * He hangs out of the storm over the caster and looks down. {@code baked} are the same sums as in ragnarok_hunt_solids.py. Over that he turns to the foe of each blow: the turns to all of them are blended by weights that add up to one,
     * so nothing jumps, however many there are and wherever they run. A foe before him or beside him he turns to; for one behind he bows his head a little further, never so far that his eyes are lost, and the breath bends the rest of the way. His nose points a little above the foe: the open jaw does not.
     */
    private static void head(MagicMesh m, float t) {
        float s = clamp((t - 10) / 7) - 1, g = 1 + 2.70158f * s * s * s + 1.70158f * s * s, go = smooth((t - 57.5f) / 6.5f), q = clamp((t - 53) / 4), snap = q * q * (1 - ease((t - 57) / 5)), sweep = 0.2443f * sin(t * 0.06f), nod = -0.86f - 0.2f * snap, out = 1.2f * (g - 1) + 2 * snap;
        float y = 9.7f + 2 * (1 - clamp(g)) + 0.15f * sin(t * 0.08f) + 3.4f * go, z = 0.2f, yaw = 0, bow = 0, side = 0, lx = 0, lz = 0, rest = 1;
        for (int i = 0; i < HIT.length && foe(m, i); i++) {
            float w = smooth((t - HIT[i] + 7.2f) / 9) - (i < HIT.length - 1 ? smooth((t - HIT[i + 1] + 7.2f) / 9) : smooth((t - 57) / 6));
            if (w <= 0) continue;
            float x = at[0], down = Math.max(1, 9.7f - at[1] - 1), far = at[2] - z, r = (float) Math.sqrt(x * x + far * far), a = 1.05f * x / (r + 2), ahead = x * sin(a) + far * cos(a), lean = 1.1f / Math.max(4, r);
            rest -= w; yaw += w * a; lx += w * x * lean; lz += w * far * lean;
            bow += w * Math.max(-1.12f, Math.min(-0.66f, 0.22f - (float) Math.atan2(down, ahead)) - 0.2f * snap);
            side += w * Math.max(-0.6f, Math.min(0.6f, (float) Math.atan2(x * cos(a) - far * sin(a), Math.sqrt(down * down + ahead * ahead))));
        }
        turn(baked, sweep, nod, 0); turn(h, yaw + rest * sweep, bow + rest * nod, side);
        baked[0] = out * baked[9]; baked[1] = y + out * baked[10]; baked[2] = z + out * baked[11];
        h[0] = lx + out * h[9]; h[1] = y + out * h[10]; h[2] = z + lz + out * h[11];
        h[12] = t <= 10 || t >= 64.5f ? 0 : 3.3f * clamp(g) * (1 - 0.45f * go);
    }

    /** Right, up and forward of a head turned by {@code yaw}, nodding by {@code nod} (below 0 = down, past a quarter turn he looks back under himself) and leaning to his right by {@code side}. */
    private static void turn(float[] to, float yaw, float nod, float side) {
        float sa = sin(yaw), ca = cos(yaw), sb = sin(nod), cb = cos(nod), ss = sin(side), cs = cos(side), fx = sa * cb, fz = ca * cb;
        to[3] = ca * cs - fx * ss; to[4] = -sb * ss; to[5] = -sa * cs - fz * ss;
        to[6] = -sb * sa; to[7] = cb; to[8] = -sb * ca;
        to[9] = fx * cs + ca * ss; to[10] = sb * cs; to[11] = fz * cs - sa * ss;
    }

    /** Where the foe of blow number i stands, into {@link #at}: they take turns, as many as there are. False = there is none. */
    private static boolean foe(MagicMesh m, int i) {
        int there = m.places < 0 ? 3 : m.places;
        if (there == 0) return false;
        int f = i % there;
        at[0] = m.places < 0 ? FOES[f * 2] : m.place[f * 3]; at[1] = m.places < 0 ? 0 : m.place[f * 3 + 1]; at[2] = m.places < 0 ? FOES[f * 2 + 1] : m.place[f * 3 + 2];
        return true;
    }

    /** A place on the head, in his own sizes, from the middle of it; {@code k} 0 x, 1 y, 2 z. */
    private static float on(int k, float x, float y, float z) { return h[k] + 3.3f * (h[3 + k] * x + h[6 + k] * y + h[9 + k] * z); }

    // ------------------------------------------------------------------ the chain
    private static float ringX(float a) { return cos(a) * R; }
    private static float ringZ(float a) { return sin(a) * R; }

    /** Gleipnir on the real edge, in eleven lengths, one for each stroke of the sound. It has one open place, where it broke; in the end the lengths spring off, tumble and burn small. */
    private static void gleipnir(MagicMesh m, float t) {
        float creep = -0.5f + t * 0.004f, len = (TAU - GAP) / PARTS;
        for (int k = 0; k < PARTS; k++) {
            float born = clamp((t - 0.4f - 1.35f * k) / 1.6f), off = clamp((t - END - 1 - (k * 5) % 11 * 0.55f) / 12), fly = ease(off), left = (float) Math.sqrt(1 - off), mid = creep + GAP / 2 + len * (k + 0.5f), hop = 2.6f * sin(3.1416f * Math.min(1, fly * 1.15f)) * (0.6f + 0.5f * rnd(k, 1)), out = 1 + 0.17f * fly * (0.6f + rnd(k, 2)), tip = fly * (rnd(k, 3) - 0.5f) * 3.4f;
            if (born <= 0 || off >= 1) continue;
            if (t >= END) {
                for (int q = 0; q <= 5; q++) { float f = q / 5f - 0.5f, a = mid + len * f * left, y = 0.62f + 0.2f * sin((a - creep) * 7) + hop + tip * f * 2; m.point(ringX(a) * out, y, ringZ(a) * out, 0.62f * left, alpha(blend(GOLD, GOLD_PALE, 0.4f), 0.94f * (k == 0 && q == 0 || k == PARTS - 1 && q == 5 ? 0.1f : q == 0 || q == 5 ? 1 - clamp((t - END) / 2.5f) : 1) * (1 - smooth(off * 4 - 3)))); }
                m.ribbon(CHAIN, false, 3, 0);
            }
            if (born < 1) { float a = mid + len * (born - 0.5f); m.sprite(SPARK, true, ringX(a), 0.7f, ringZ(a), 1.2f, t * 0.1f, alpha(GOLD_PALE, 1 - 0.5f * born)); }
            if (off > 0) for (int q = 0, n = m.some(6, 3); q < n; q++) {                // what it burns to
                float f = q / 5f - 0.5f, a = mid + len * f, e = clamp(off * (1.1f + 0.4f * rnd(q, k))), y = 0.7f + hop * 0.8f + 1.6f * e * rnd(q, k + 20);
                m.sprite(SPARK, true, ringX(a) * (out + 0.05f * e * rnd(q, k + 40)), y, ringZ(a) * out, 0.5f * (1 - e), 0, alpha(q % 2 == 0 ? GOLD_PALE : GOLD, 1 - e));
            }
        }
        for (int q = 0; q <= PARTS * 5 && t < END; q++) {                        // whole until then: one band
            int k = Math.max(0, (q - 1) / 5);
            float a = creep + GAP / 2 + len * q / 5f, born = clamp((t - 0.4f - 1.35f * k) / 1.6f), shine = 0.55f * (1 - clamp((t - 2 - 1.35f * k) / 5)) + 0.6f * span(t, BREAK, BREAK + 1, BREAK + 2, BREAK + 10);
            m.point(ringX(a), 0.62f + 0.2f * sin((a - creep) * 7), ringZ(a), 0.62f, alpha(blend(GOLD, GOLD_PALE, shine), q == 0 || q == PARTS * 5 ? 0.1f : 0.94f * clamp((born * 1.2f - (q / 5f - k)) * 5)));
        }
        m.ribbon(CHAIN, false, PARTS * 3, 0);
        float all = near ? 1 - smooth((t - END) / 7) : 0, pen = clamp((t - 0.4f) / 15);        // one warm light under all of it, never cut into lengths
        for (int q = 0; q <= 30 && all > 0; q++) { float f = q / 30f, a = creep + GAP / 2 + (TAU - GAP) * f; m.point(ringX(a), 0.4f, ringZ(a), 1.5f, alpha(GOLD_DARK, all * clamp((pen * 1.05f - f) * 9) * clamp(f * 15) * clamp((1 - f) * 15) * (0.34f + 0.3f * span(t, BREAK, BREAK + 1, BREAK + 2, BREAK + 10)))); }
        m.ribbon(SOFT, true, 0, 0.5f);
        float on = smooth((t - 15) / 3) * (1 - smooth((t - END) / 4));              // the two hot ends
        for (int s = -1; s <= 1; s += 2) { float a = creep + s * GAP / 2 - (s > 0 ? 0.02f : -0.02f); m.light(ringX(a), 0.6f, ringZ(a), 1.1f + 0.15f * sin(t * 0.5f + s), CYAN, 0.9f * on); }
    }

    /** Four chains from the ring to the wolf's neck: each shoots up into the storm when its length of the ring is written. They pull tight, tremble and burst: the torn halves whip back and whole links fly. */
    private static void bonds(MagicMesh m, float t) {
        float gone = clamp((t - BREAK) / 5), pull = smooth((t - 11) / 4), on = smooth((t - 10) / 3.5f), left = (float) Math.sqrt(1 - gone);
        for (int i = 0; i < 4; i++) {
            float a = 0.25f + 1.3f * i, start = 1.6f + 1.35f * Math.max(0, (a + 0.05f) * PARTS / (TAU - GAP) - 0.5f), up = ease((t - start) / Math.max(2.6f, Math.min(7, 14.6f - start)));
            if (up <= 0) continue;
            float x0 = ringX(a), z0 = ringZ(a), w0 = (float) Math.atan2(x0 * h[6] + z0 * h[8], x0 * h[3] + z0 * h[5]), cx = cos(w0) * 0.86f, cy = -0.3f + sin(w0) * 0.8f, x1 = mix(x0 * 0.12f, on(0, cx, cy, -0.72f), on), y1 = mix(SKY_Y - 0.6f, on(1, cx, cy, -0.72f), on), z1 = mix(z0 * 0.12f, on(2, cx, cy, -0.72f), on), shake = 0.16f * pull * (1 - gone) * sin(t * 3.1f + i * 2);
            for (int side = 0; side < (gone <= 0 ? 1 : gone < 1 ? 2 : 0); side++) for (int o = near ? 0 : 1; o < 2; o++) {
                for (int q = 0; q <= 9; q++) {
                    float f = q / 9f, g = gone <= 0 ? f * up : side == 0 ? f * 0.46f * left * left : 1 - f * 0.46f * left * left, c = gone <= 0 ? clamp((1 - f) * 14 + (up >= 1 ? 1 : 0)) : clamp((1 - f) * 4), w = gone <= 0 ? 0 : ease(gone) * f * 1.6f * sin(i * 2.3f + side + 2.5f * f);
                    m.point(mix(x0, x1, g) + w, mix(0.6f, y1, g) - (1 - pull) * 2.2f * sin(3.1416f * g) + shake * sin(9 * g) + (side == 0 ? 1.4f : -1.2f) * f * sin(3.1416f * gone), mix(z0, z1, g) + w * 0.6f, (o == 0 ? 1 : 0.42f) * left, alpha(o == 0 ? GOLD : blend(GOLD, GOLD_PALE, pull), c * (o == 0 ? (0.2f + 0.2f * pull) * left : 0.95f)));
                }
                m.ribbon(o == 0 ? SOFT : CHAIN, o == 0, o == 0 ? 0 : gone <= 0 ? 8 * up + 0.01f : 4, o == 0 ? 0.5f : 0);
            }
            float x = mix(x0, x1, 0.46f), y = mix(0.6f, y1, 0.46f), z = mix(z0, z1, 0.46f), b = clamp((t - BREAK) / 11);
            if (b <= 0 || b >= 1) continue;                                      // where it bursts
            float e = 1 - b, flash = clamp(1 - b * 2.2f);
            m.light(x, y, z, 1.9f * flash, GOLD, flash); m.sprite(SPARK, true, x, y, z, 1.8f * flash * flash, 0.4f, alpha(GOLD_PALE, flash));
            for (int q = 0; q < 4; q++) {                                         // pairs of links, whole, spinning; they grow small instead of thin
                float w = q * 1.5708f + 0.5f + i, r = (1.4f + 2 * rnd(q, i + 50)) * ease(b), T = t * (0.35f + 0.25f * rnd(q, i + 60)) + q, k = 0.38f * (float) Math.sqrt(e), X = x + cos(w) * r, Y = y + (1.8f + 1.8f * rnd(q, i + 70)) * b - 5.5f * b * b + (q - 1.5f) * 0.5f, Z = z + sin(w) * r, dx = cos(T) * cos(w), dy = sin(T), dz = cos(T) * sin(w);
                for (int p = 0; p < 4; p++) { float l = (p - 1.5f) * 1.3333f * k; m.point(X + dx * l, Y + dy * l, Z + dz * l, k, alpha(blend(GOLD_PALE, GOLD, b * 2), p % 3 == 0 ? 0.3f : 0.96f)); }
                m.ribbon(CHAIN, false, 1.3333f, -0.4167f);
            }
            for (int q = 0, n = m.some(9, 4); q < n; q++) { float w = q * 0.7f + i, r = 3.2f * ease(b) * (0.5f + 0.6f * rnd(q, i)), dy = sin(q * 2.4f); m.streak(SPARK, true, x + cos(w) * r, y + dy * r * 0.8f - 2.6f * b * b, z + sin(w) * r, cos(w) * 0.5f * e, dy * 0.4f * e - b * 0.4f, sin(w) * 0.5f * e, 0.17f * e, alpha(GOLD, e), alpha(GOLD_PALE, e)); }
        }
    }

    /** What is left on him: the ring round his neck and two torn ends that swing under it. */
    private static void collar(MagicMesh m, float t) {
        float k = h[12] / 3.3f, on = smooth((t - 11) / 4) * (1 - smooth((t - 58.2f) / 1.5f)), left = 1 - smooth((t - 58.5f) / 3);
        if (on <= 0 || left <= 0) return;
        for (int o = near ? 0 : 1; o < 2; o++) {
            for (int q = 0; q <= 16; q++) { float a = TAU * q / 16, x = cos(a) * 0.86f * k, y = (-0.3f + sin(a) * 0.8f) * k, z = -0.72f * k; m.point(on(0, x, y, z), on(1, x, y, z), on(2, x, y, z), (o == 0 ? 1 : 0.46f) * k * left, alpha(o == 0 ? GOLD : blend(GOLD, GOLD_PALE, 0.35f), on * (o == 0 ? 0.25f : 0.95f))); }
            m.ribbon(o == 0 ? SOFT : CHAIN, o == 0, o == 0 ? 0 : 10, o == 0 ? 0.5f : 0);
        }
        float hang = smooth((t - BREAK - 4) / 7);
        for (int s = -1; s <= 1; s += 2) {
            for (int q = 0; q <= 6; q++) { float f = q / 6f, sw = f * f * (0.8f * sin(t * 0.13f + s) + 0.3f * sin(t * 0.21f + 3 * f)); m.point(on(0, s * 0.62f, -0.8f, -0.7f) + sw, on(1, s * 0.62f, -0.8f, -0.7f) - 3.1f * f * hang * k, on(2, s * 0.62f, -0.8f, -0.7f) - 0.7f * f - 0.4f * sw, 0.42f * left, alpha(blend(GOLD, CYAN, clamp(f * 3 - 2)), on * hang * clamp((1 - f) * 3.5f))); }
            m.ribbon(CHAIN, false, 3, 0);
        }
    }

    // ------------------------------------------------------------------ the storm that is his mane
    /** A flat bank of cloud that faces you, wide and low; {@code way} below 0 mirrors the picture. */
    private static void bank(MagicMesh m, int tex, boolean light, float x, float y, float z, float wide, float tall, float way, int argb) {
        m.facing(x, y, z, seen);
        float dx = seen[3] * wide * way, dz = seen[5] * wide * way;
        m.point(x - dx, y, z - dz, tall, argb); m.point(x + dx, y, z + dz, tall, argb); m.ribbon(tex, light, 1, 0);
    }

    private static void storm(MagicMesh m, float t) {
        float on = smooth(t / 13) * (1 - smooth((t - 67) / 12)), out = smooth((t - 62) / 17);
        if (on <= 0) return;
        for (int i = 0, n = m.some(9, 6); i < n; i++) {                         // a dark soft body, wide and low, that everything lies in
            float a = i * 2.4f + 0.4f, r = 4.6f * (float) Math.sqrt((i + 0.4f) / n);
            bank(m, SOFT, false, cos(a) * r, SKY_Y + 0.9f + 0.3f * sin(t * 0.05f + i), -0.6f + sin(a) * r, (5 - 0.2f * i) * (0.5f + 0.5f * on) * (1 + 0.3f * out), 2.3f, 1, alpha(blend(NIGHT, 0xFF0C1030, 0.5f), 0.8f * on));
        }
        for (int i = 0, n = m.some(30, 16); i < n; i++) {                        // heaps of very different size, flattened; the wind draws them out towards the back
            float a = i * 2.4f + t * 0.01f, q = (float) Math.sqrt((i + 0.5f) / n), r = 6.6f * q * (0.6f + 0.4f * on) * (1 + 0.35f * out), x = cos(a) * r, z = -0.8f + sin(a) * r * 0.9f, big = rnd(i, 4) * rnd(i, 4), s = (1.3f + 2.3f * big) * (1.15f - 0.5f * q) * (0.45f + 0.55f * on), y = SKY_Y + 1.25f - 1.1f * q * q + (0.9f - 1.2f * q) * rnd(i, 1) + 0.14f * sin(t * 0.09f + i), way = i % 2 == 0 ? 1 : -1;
            boolean low = i % 3 == 0 && q < 0.75f;
            bank(m, CLOUD, false, x, y - (low ? 0.5f : 0), z, s * (1.9f + 0.9f * rnd(i, 5)), s * (low ? 0.75f : 1), way, alpha(low ? blend(NIGHT, FUR_DARK, 0.5f * rnd(i, 2)) : blend(FUR_DARK, FUR_MID, 0.15f + 0.6f * rnd(i, 3) * (1 - q)), (low ? 0.75f : 0.62f) * on));
        }
        for (int i = 0, n = m.some(16, 7); i < n; i++) {                         // torn edges that stream off with the wind
            float e = frac(t * (0.018f + 0.01f * rnd(i, 6)) + rnd(i, 7)), a = i * 2.4f, r = 5.4f + 1.6f * rnd(i, 8), x = cos(a) * r * (1 + 0.15f * e), z = -0.5f + sin(a) * r * 0.8f - 4.5f * e;
            bank(m, SMOKE, false, x, SKY_Y + 0.2f + 1.5f * rnd(i, 9), z, 2.2f + 2 * e, 0.8f + 0.5f * e, i % 2 == 0 ? 1 : -1, alpha(blend(FUR_MID, FUR_DARK, e), on * sin(3.1416f * e)));
        }
        for (int i = 0, n = m.some(24, 14); i < n && h[12] > 0; i++) {           // his neck grows out of the cloud: heaps of it round the end of the neck, and a thick stem of them up into the storm. No end of him shows from any side
            boolean round = i < 9;
            float k = clamp(h[12] / 2.5f), g = round ? 0 : (i - 8.5f) / (n - 8.5f), a = i * (round ? TAU / 9 : 2.4f) + 0.3f, r = round ? 0.8f : 0.6f, x = cos(a) * r, y = -0.24f + sin(a) * r, z = round ? -0.98f : -1.35f;
            m.sprite(i % 3 == 2 ? SMOKE : CLOUD, false, mix(on(0, x, y, z), h[0] * 0.3f + x, g), mix(on(1, x, y, z), SKY_Y + 0.7f, g), mix(on(2, x, y, z), y - 0.8f, g), (round ? 1.75f : 2.7f) * k, i + 0.1f * sin(t * 0.07f + i), alpha(blend(FUR_DARK, FUR_MID, round ? 0.25f + 0.5f * rnd(i, 10) : 0.15f + 0.35f * rnd(i, 10)), (i % 3 == 2 ? 1 : 0.9f) * on * k));
        }
        mane(m, t, on);
        float lift = span(t, 9, 14, 18, 26) + span(t, 53, 57, 58, 66);                // light in the storm when he breaks loose, and when he goes
        m.facing(0, SKY_Y + 0.6f, 0, seen);
        float front = 5.5f * smooth((t - 57) / 3);                                      // it comes before him while the cloud closes, or his outline would cut a dark hole into it
        bank(m, SOFT, true, front * seen[0], SKY_Y + 0.6f + front * seen[1], front * seen[2], 9, 4.5f, 1, alpha(DEEP, (0.2f + 0.34f * lift) * on));
        if (t > END) swallow(m, t);
    }

    /** Smooth locks rise round the neck, run up behind him and spread under the storm to all sides in slow waves. Every lock keeps one direction for its width, half round the neck and half turned to you, so it never twists on itself. */
    private static void mane(MagicMesh m, float t, float on) {
        float grow = smooth((t - 6) / 11) * (1 - smooth((t - 57.5f) / 6));
        if (grow <= 0) return;
        for (int layer = near ? 0 : 1; layer < 3; layer++) for (int i = 0, most = layer == 1 ? 8 : 6, n = m.some(most, most / 2); i < n; i++) {
            float g = -0.75f + 4.64f * (i + 0.5f * (layer % 2)) / (n - 0.5f), c = cos(g), s = sin(g), back = (3.2f + 1.6f * rnd(i, 11 + layer)) * grow, wide = (3.2f + 2.6f * rnd(i, 14 + layer)) * grow;
            float X = h[3] * c + h[6] * s, Y = h[4] * c + h[7] * s, Z = h[5] * c + h[8] * s, l = Math.max(0.2f, (float) Math.sqrt(X * X + Z * Z)), ox = X / l, oz = Z / l, dx = 0.7f * ox - 0.7f * h[9], dy = -0.7f * h[10], dz = 0.7f * oz - 0.7f * h[11];      // X, Y, Z: out of the neck; ox, oz: level, out over the field; d: the way the lock runs
            float x0 = on(0, 0, -0.1f, -0.9f), y0 = on(1, 0, -0.1f, -0.9f), z0 = on(2, 0, -0.1f, -0.9f), tx = h[6] * c - h[3] * s, ty = h[7] * c - h[4] * s, tz = h[8] * c - h[5] * s;
            m.facing(x0 + X * 2.6f + dx * 2, y0 + Y * 2.6f + dy * 2, z0 + Z * 2.6f + dz * 2, seen);
            float vx = dy * seen[2] - dz * seen[1], vy = dz * seen[0] - dx * seen[2], vz = dx * seen[1] - dy * seen[0], way = vx * tx + vy * ty + vz * tz < 0 ? -1 : 1, round = 1.15f - Math.min(1, (float) Math.sqrt(vx * vx + vy * vy + vz * vz)), flat = 1.15f - round;      // across it and across your view, or round the neck when you look along it
            for (int q = 0; q <= 9; q++) {
                float f = q / 9f, flare = 1.6f + (layer == 0 ? 0.6f : layer == 1 ? 0.8f : 1) * smooth(f * 1.8f), up = back * (f - 0.42f * f * f) * 1.35f, level = wide * f * f, wave = sin(f * 3 - t * 0.17f + i * 1.3f) * 0.55f * f;
                m.point(x0 + X * flare - h[9] * up + ox * level + tx * wave, y0 + Y * flare - h[10] * up + ty * wave, z0 + Z * flare - h[11] * up + oz * level + tz * wave, layer == 0 ? 1.7f * (1 - f * f) * (0.4f + 0.6f * smooth(f * 4)) + 0.02f : (layer == 1 ? 0.95f : 0.42f) * (0.75f + 0.25f * f), alpha(layer == 0 ? blend(FUR_DARK, NIGHT, f) : layer == 1 ? blend(FUR_MID, FUR_DARK, f) : blend(FUR, DEEP, f), grow * on * clamp(f * 6 + 0.15f) * (layer == 0 ? 0.9f : layer == 1 ? 0.85f : 0.42f * (0.4f + 0.6f * flat)) * (1 - f * f)));
            }
            m.blade(layer == 0 ? SOFT : RIBBON, layer == 2, layer == 0 ? 0 : 0.3f, layer == 0 ? 0.5f : -t * 0.012f + i * 0.37f,      /* the width hardly changes: a tapering band would put a kink into the picture at every point */ vx * way + tx * round, vy * way + ty * round, vz * way + tz * round);
        }
    }

    /** The end of him: cloud closes over the head from your side while it is still whole, and rolls away when he is gone. */
    private static void swallow(MagicMesh m, float t) {
        float veil = smooth((t - 58.3f) / 2.7f) * (1 - smooth((t - 64.5f) / 5));             // a dark haze first, so that nothing of his outline shows through the cloud
        m.facing(h[0], h[1], h[2], seen);
        float ex = seen[0], ey = seen[1], ez = seen[2], size = Math.max(h[12], 1.8f), clear = size * (0.95f + 0.75f * Math.max(0, ex * h[9] + ey * h[10] + ez * h[11]));      // how far before the middle of him the cloud has to stand to hide the snout too
        bank(m, SOFT, false, h[0] + clear * ex, h[1] + 0.3f + clear * ey, h[2] + clear * ez, 4.6f, 4.2f, 1, alpha(blend(FUR_DARK, FUR_MID, 0.25f), veil));
        for (int i = 0, n = m.some(17, 12); i < n; i++) {
            float at = END + 0.1f + 2.2f * ((i * 7) % n + 0.5f) / n + 0.3f * rnd(i, 21), g = ease((t - at) / 3.2f), gone = clamp((t - 64.5f - 3 * rnd(i, 22)) / 9);
            if (g <= 0 || gone >= 1) continue;
            float f = -1.1f + 2.5f * ((i * 7) % n + 0.5f) / n, a = i * 2.4f, k = size / 3.3f, x = cos(a) * 0.62f, y = 0.05f + sin(a) * (f < 0.4f ? 0.85f : 0.5f), px = h[0] + 3.3f * k * (h[3] * x + h[6] * y + h[9] * f), py = h[1] + 3.3f * k * (h[7] * y + h[10] * f), pz = h[2] + 3.3f * k * (h[5] * x + h[8] * y + h[11] * f);
            float front = (clear + 0.4f - (px - h[0]) * ex - (py - h[1]) * ey - (pz - h[2]) * ez) * g, r = 1 + 0.9f * gone, s = (1.7f + 0.7f * rnd(i, 23)) * (0.35f + 0.65f * g) * (1 + 0.5f * gone);
            bank(m, i % 4 == 3 ? SMOKE : CLOUD, false, px * r + ex * front, py + ey * front - 0.8f * gone * rnd(i, 24), pz + ez * front + (pz - h[2]) * (r - 1), s * 1.45f, s * 0.95f, i % 2 == 0 ? 1 : -1, alpha(blend(FUR_MID, FUR_DARK, 0.45f + 0.5f * rnd(i, 25)), g * (1 - gone)));
        }
        for (int i = 0, n = m.some(14, 6); i < n; i++) { float e = clamp((t - 60 - 6 * rnd(i, 26)) / 14), a = i * 2.4f, r = (1.5f + 5 * e) * (0.5f + rnd(i, 27)); if (e > 0 && e < 1) bank(m, SMOKE, false, cos(a) * r, SKY_Y + 0.4f - 3.2f * e * e, h[2] + sin(a) * r * 0.6f, 1.8f + 1.8f * e, 1 + 0.7f * e, i % 2 == 0 ? 1 : -1, alpha(blend(FUR_MID, FUR_DARK, rnd(i, 28)), 0.9f * (1 - e) * clamp(e * 6))); }
    }

    /** Cold hangs from his jaws and drifts off; the eyes draw a line of light when he turns. */
    private static void mouth(MagicMesh m, float t) {
        float k = h[12] / 3.3f, on = smooth((t - 14) / 4) * (1 - smooth((t - END) / 4));
        for (int i = 0, n = m.some(9, 4); i < n; i++) {
            float e = frac(t * 0.045f + i / (float) n), s = (i % 3 - 1) * 0.2f, x = s * (1 + e), y = (-0.38f - 0.5f * e * e) * k, z = (0.75f + 0.55f * e) * k;
            m.sprite(SMOKE, true, on(0, x, y, z), on(1, x, y, z), on(2, x, y, z), 0.5f + 1.5f * e, i + e, alpha(blend(CYAN, DEEP, e), on * 0.5f * (1 - e) * clamp(e * 5)));
        }
        for (int s = -1; s <= 1; s += 2) {
            for (int q = 0; q <= 5; q++) { float f = q / 5f; m.point(on(0, s * (0.27f + 0.40f * f), 0.19f + 0.22f * f + 0.05f * sin(t * 0.3f + 5 * f), 0.48f - 1.20f * f), on(1, s * (0.27f + 0.40f * f), 0.19f + 0.22f * f, 0.48f - 1.20f * f), on(2, s * (0.27f + 0.40f * f), 0.19f + 0.22f * f, 0.48f - 1.20f * f), 0.3f * (1 - f) * k + 0.01f, alpha(blend(CYAN, DEEP, f), on * 0.8f * (1 - f))); }
            m.ribbon(RIBBON, true, 0.6f, -t * 0.05f);
        }
    }

    /** The howl: rings of breath run out of the throat, and one wave of rime rolls over the ground to the chain. */
    private static void howl(MagicMesh m, float t) {
        for (int i = 0; i < 3; i++) {
            float e = (t - 23.5f - 3 * i) / 10;
            if (e <= 0 || e >= 1) continue;
            float d = 0.9f + 1.25f * ease(e), r = 0.12f + 0.62f * ease(e);          // torn breath in widening rounds, thrown out of the throat; in his own sizes
            for (int q = 0, n = m.some(11, 5); q < n; q++) { float w = TAU * (q + 0.5f * rnd(q, i)) / n + i, k = 0.75f + 0.4f * rnd(q, i + 30), x = cos(w) * r * k, y = -0.28f - 0.25f * (d - 0.9f) + sin(w) * r * k, z = d + 0.6f * (rnd(q, i + 40) - 0.5f) * ease(e); m.sprite(SMOKE, true, on(0, x, y, z), on(1, x, y, z), on(2, x, y, z), 0.6f + 1.7f * e, w + e, alpha(blend(CYAN, DEEP, e), (0.55f + 0.33f * smooth(e * 2)) * (1 - e * e) * clamp(e * 6))); }
        }
        for (int i = 0; i < 3; i++) {
            float at = i == 0 ? BREAK : i == 1 ? 25 : END, e = (t - at) / 13;
            if (e <= 0 || e >= 1) continue;
            float r = 1 + (R - 0.6f) * ease(e), a = 1 - e * e;
            m.ring(0, r * 0.7f, alpha(DEEP, 0)); m.ring(0.05f, r * 0.93f, alpha(i == 0 ? GOLD_DARK : DEEP, 0.55f * a)); m.ring(0.05f, r, alpha(i == 0 ? GOLD : SKY, 0.36f * a)); m.ring(0, r * 1.06f, alpha(DEEP, 0));
            m.turned(SOFT, true, 0, 0.06f, 0, 0, 1, 0, 30, 0, 0, 0.5f, 0.5f, 0, EVEN);
        }
    }

    // ------------------------------------------------------------------ the hunt
    /** A curve from a to c that leaves towards b. */
    private static float bend(float a, float b, float c, float g) { return (1 - g) * (1 - g) * a + 2 * g * (1 - g) * b + g * g * c; }

    /** Blow number i: the breath pours out of his mouth, the claws rake, ice stands where it fell. */
    private static void hunt(MagicMesh m, float t, int i) {
        if (!foe(m, i)) return;
        int there = m.places < 0 ? 3 : m.places;
        float x = at[0], y = at[1], z = at[2], u = t - HIT[i];
        if (u < 3) {
            // out of his throat the way he looks at this moment, then bent to the foe: point 0 is the throat, 1 lies before the open jaw, 2 is the foe
            float on = clamp((u + 4) / 2) * (1 - 0.6f * smooth(u / 3)), drop = clamp((u + 4) / 4.2f), rest = smooth((u + 0.5f) / 3), x0 = on(0, 0, -0.28f, 0.75f), y0 = on(1, 0, -0.28f, 0.75f), z0 = on(2, 0, -0.28f, 0.75f), x1 = on(0, 0, -0.4f, 1.9f), y1 = on(1, 0, -0.4f, 1.9f), z1 = on(2, 0, -0.4f, 1.9f), y2 = y + 0.35f;
            for (int o = near ? 0 : 1; o < 4; o++) {                             // the breath: one wide soft fall of light, and three streams that wind round it. All of them thin out into nothing at the front
                float w = o * 2.0944f + 0.4f * i;
                for (int q = 0; q <= 11; q++) { float k = q / 11f, g = mix(rest, 1, k) * drop, a = w + 2.6f * g - t * 0.2f, r = o == 0 ? 0 : 0.12f + 0.5f * sin(3.1416f * Math.min(1, g * 1.1f)) + 0.5f * g * g, end = smooth((1 - k) * 2.6f) * smooth(k * 4 + 0.5f * (1 - rest)) * (1 - rest * rest); m.point(bend(x0, x1, x, g) + cos(a) * r, bend(y0, y1, y2, g), bend(z0, z1, z, g) + sin(a) * r, (o == 0 ? 1.5f : 0.85f) * (0.35f + 0.8f * g) * (0.15f + 0.85f * end), alpha(o == 0 ? blend(DEEP, SKY, g) : blend(SKY, CYAN, g), on * end * (o == 0 ? 0.5f : 0.72f))); }
                m.ribbon(o == 0 ? SOFT : RIBBON, true, o == 0 ? 0 : 0.6f, o == 0 ? 0.5f : -t * 0.07f + o * 0.3f);
            }
            for (int q = 0, n = m.some(9, 4); q < n; q++) {                       // cold smoke falls with it and spreads where it lands
                float g = clamp((u + 4) / 4.4f - 0.32f * q / n), a = q * 2.4f + i, r = 0.25f + 1.1f * smooth(g * 4 - 3);
                if (g > 0) m.sprite(SMOKE, true, bend(x0, x1, x, g) + cos(a) * r, bend(y0, y1, y2, g), bend(z0, z1, z, g) + sin(a) * r, 0.35f + 0.8f * g * g, a + g, alpha(blend(SKY, FUR, 0.4f * rnd(q, i)), 0.75f * on * clamp(g * 5) * (1 - rest * (1 - 0.5f * g))));
            }
            m.light(x0, y0, z0, 1.6f, CYAN, 0.8f * on * (1 - rest));               // the cold light in his throat
        }
        if (u <= 0) return;
        if (u < 11) claws(m, u, x, y, z, i);
        float b = u / 13;
        if (b < 1) {
            float a = 1 - b;
            m.sign(SOFT, true, x, y + 0.05f, z, 0, 1, 0, 2.8f, 0, alpha(SKY, 0.7f * a)); m.wave(x, y + 0.08f, z, 0, 1, 0, 2.9f, b, i % 2 == 0 ? CYAN : SKY);
            for (int q = 0, n = m.some(8, 4); q < n; q++) { float w = q * TAU / n + i, r = 0.4f + 2.3f * ease(b) * (0.6f + 0.5f * rnd(q, i)); m.sprite(SMOKE, true, x + cos(w) * r, y + 0.35f + 0.8f * b * rnd(q, i + 7), z + sin(w) * r, 0.7f + 0.9f * b, w + b, alpha(blend(SKY, FUR_DARK, b), 0.62f * a)); }
        }
        if (i < 2 * there) ice(m, t, u, x, y, z, i, there);
    }

    /** Three claws of light in one stroke across the foe, always seen from the front. */
    private static void claws(MagicMesh m, float u, float x, float y, float z, int i) {
        m.facing(x, y + 1.2f, z, seen);
        float side = i % 2 == 0 ? 1 : -1, tip = ease(u / 3.2f), tail = smooth((u - 1.6f) / 7), on = 1 - smooth((u - 3) / 8);
        for (int c = -1; c <= 1; c++) for (int o = near ? 0 : 1; o < 3; o++) {
            for (int q = 0; q <= 9; q++) {
                float f = mix(tail * 0.75f, tip * (1 - 0.06f * Math.abs(c)), q / 9f), v = f * 2 - 1, X = side * (1.55f * v + 0.72f * c - 0.75f * v * v + 0.3f), Y = -1.75f * v + 0.42f * c * side * side + 0.35f * (1 - v * v), wide = (float) Math.sqrt(clamp(4 * f * (1 - f))) * sin(3.1416f * clamp(q / 9f * 0.93f + 0.05f)), front = 0.55f + 0.25f * (1 - v * v);
                m.point(x + seen[3] * X + seen[6] * Y + seen[0] * front, y + 1.2f + seen[7] * Y + seen[1] * front, z + seen[5] * X + seen[8] * Y + seen[2] * front, (o == 0 ? 0.62f : o == 1 ? 0.3f : 0.1f) * wide * (c == 0 ? 1.15f : 0.9f) + 0.004f, alpha(o == 0 ? DEEP : o == 1 ? CYAN : WHITE, on * (o == 0 ? 0.55f : o == 1 ? 0.85f : 1)));
            }
            m.ribbon(o == 0 ? SOFT : RIBBON, true, o == 0 ? 0 : 1, o == 0 ? 0.5f : u * 0.05f);
        }
        float s = 1 - clamp(u / 5);
        m.sprite(SPARK, true, x + seen[0], y + 1.2f + seen[1], z + seen[2], 0.9f * s, 0.5f * side, alpha(CYAN, 0.8f * s));
    }

    /** Clear ice where the breath fell; a second blow on the same foe makes it longer. It melts into light when he goes. */
    private static void ice(MagicMesh m, float t, float u, float x, float y, float z, int i, int there) {
        boolean more = i >= there;
        float g = ease(u / 3) * (1 - smooth((t - 62 - i % 3) / 9));
        if (g <= 0.03f) return;
        for (int q = 0; q < (more ? 1 : 3); q++) {
            float a = q * 2.0944f + i * 0.9f + (more ? 1 : 0), c = cos(a), s = sin(a), l = (more ? 1.9f : 1.15f + 0.45f * (q % 2)) * g, lean = 0.42f, w = (more ? 0.27f : 0.2f) * g;
            for (int k = 0; k < (near ? 2 : 1); k++) {
                m.ring(0, w * 0.8f, alpha(DEEP, 0.85f)); m.ring(l * 0.45f, w, alpha(SKY, 0.8f)); m.ring(l, 0.003f, WHITE);
                m.turned(k == 0 ? STREAK : RIBBON, k == 1, x + c * 0.7f, y, z + s * 0.7f, c * lean, 1, s * lean, 5, 1, 0.8f, i * 0.31f, a, 0.1f, k == 0 ? EVEN : RIM);
            }
        }
    }

    /** Snow in the wind of the storm. */
    private static void snow(MagicMesh m, float t) {
        float on = smooth((t - 4) / 10) * (1 - smooth((t - 68) / 11));
        for (int i = 0, n = m.some(56, 20); i < n; i++) {
            float f = frac(t * (0.013f + 0.012f * rnd(i, 31)) + rnd(i, 32)), r = 3.5f + 8 * (float) Math.sqrt(rnd(i, 33)), a = i * 2.4f + t * (0.035f + 0.02f * rnd(i, 34)), y = (SKY_Y - 1) * (1 - f) + 0.2f, s = 0.07f + 0.09f * rnd(i, 35);
            m.streak(i % 3 == 0 ? SPARK : SOFT, true, cos(a) * r, y, sin(a) * r, -sin(a) * s * 5, -s * 2, cos(a) * s * 5, s, alpha(SKY, on * sin(3.1416f * f)), alpha(i % 4 == 0 ? CYAN : WHITE, on * sin(3.1416f * f)));
        }
    }
}
