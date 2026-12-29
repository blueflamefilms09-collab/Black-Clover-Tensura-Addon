package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.W;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.X;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.Y;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.Z;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** The magic of the Frostweaver: winter as cloth. Everything is spun, sewn or woven of ice thread; the solid things ({@link FrostweaverModels}) are made in Blender. */
final class FrostweaverMoves {
    private FrostweaverMoves() {}

    static final java.util.Set<String> MOVES = java.util.Set.of("frostweaver_running_stitch", "frostweaver_snow_globe", "frostweaver_cross_stitch", "frostweaver_frost_shawl", "frostweaver_skaters_figure", "frostweaver_warp_and_weft", "frostweaver_winters_weave");

    static boolean draw(String move, MagicMesh m, float t) {
        if (t <= 0) return MOVES.contains(move);
        switch (move) {
            case "frostweaver_running_stitch" -> stitch(m, t);
            case "frostweaver_snow_globe" -> globe(m, t);
            case "frostweaver_cross_stitch" -> cross(m, t);
            case "frostweaver_frost_shawl" -> shawl(m, t);
            case "frostweaver_skaters_figure" -> skater(m, t);
            case "frostweaver_warp_and_weft" -> warp(m, t);
            case "frostweaver_winters_weave" -> weave(m, t);
            default -> { return false; }
        }
        return true;
    }

    private static final int WHITE = 0xFFFFFFFF, SNOW = 0xFFEAF2FF, PALE = 0xFFC4DCFF, ICE_ = 0xFF9FB4F4, VIOLET = 0xFF8A78E0, DEEP = 0xFF4A3A9C, GOLD = 0xFFF2CE7C;
    private static final float TAU = 6.2832f, PI = 3.1416f;
    private static final int KIT = KIT_FROSTWEAVER;

    // ------------------------------------------------------------------ small parts
    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
    private static void at(int i, float x, float y, float z, float w) { X[i] = x; Y[i] = y; Z[i] = z; W[i] = w; }

    /** How much farther and higher the real spot is than the one these moves are drawn for ({@link #spot}); while {@link #real} is set, threads are given in real places and the stretching is taken back. */
    private static float shift, rise;
    private static boolean real;
    private static void spot(MagicMesh m, float z) { m.hold(-1); float y = m.eye(1), a = m.eye(2); m.hold(z); shift = a - m.eye(2); rise = y - m.eye(1); }
    private static void knot(MagicMesh m, float x, float y, float z, float u, float v, int c) {
        if (real) { z = z <= 1 ? z : z >= 1.6f + shift ? z - shift : 1 + (z - 1) * 0.6f / Math.max(0.05f, 0.6f + shift); y -= rise * clamp(z / 1.6f); }
        m.node(x, y, z, u, v, c);
    }

    /** A twisted thread of ice through the first n points of X, Y, Z with the half widths W: firm, always turned to you, dark along its edges so it stays readable before the sky. {@code gold}: the gold one. {@code slide} pulls it along itself. */
    private static void thread(MagicMesh m, int n, boolean gold, float slide, int tint) {
        float u0 = gold ? 16.5f / 256 : 0.5f / 256, u1 = gold ? 23.5f / 256 : 15.5f / 256, v = slide;
        for (int i = 0; i < n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1);
            float dx = X[b] - X[a], dy = Y[b] - Y[a], dz = Z[b] - Z[a], vx = m.eye(0) - X[i], vy = m.eye(1) - Y[i], vz = m.eye(2) - Z[i], x = dy * vz - dz * vy, y = dz * vx - dx * vz, z = dx * vy - dy * vx, k = W[i] / Math.max(1e-5f, len(x, y, z));
            if (i > 0) v += len(X[i] - X[i - 1], Y[i] - Y[i - 1], Z[i] - Z[i - 1]) * 0.9f;
            knot(m, X[i] - x * k, Y[i] - y * k, Z[i] - z * k, u0, v, tint); knot(m, X[i] + x * k, Y[i] + y * k, Z[i] + z * k, u1, v, tint);
        }
        m.net(KIT, false, 2);
    }
    /** Light over the thread laid last. */
    private static void shine(MagicMesh m, int n, float wide, int argb, float on) {
        if (on < 0.02f) return;
        for (int i = 0; i < n; i++) m.point(X[i], Y[i], Z[i], W[i] * wide, alpha(argb, on * (i == 0 || i == n - 1 ? 0.3f : 1)));
        m.ribbon(SOFT, true, 0, 0.5f);
    }
    /** A thread hung between two places, {@code sag} blocks deep in the middle, drawn up to {@code upTo} 0..1. */
    private static void hang(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float sag, float half, int n, float upTo, float slide) {
        if (upTo < 0.02f || half < 0.004f) return;
        for (int i = 0; i <= n; i++) { float f = upTo * i / n; at(i, mix(x0, x1, f), mix(y0, y1, f) - sag * 4 * f * (1 - f), mix(z0, z1, f), half); }
        thread(m, n + 1, false, slide, WHITE);
    }
    private static void puff(MagicMesh m, float x, float y, float z, float r, int argb, float on) { m.sprite(SOFT, false, x, y, z, r, 0, alpha(argb, on)); }
    /** Fine frost that floats down from a cloud of places; {@code u} 0..1 from birth to gone. */
    private static void dust(MagicMesh m, float x, float y, float z, float wide, float high, float fall, float u, int many, int salt, float size) {
        if (u <= 0 || u >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float late = 0.35f * rnd(i, salt + 4), e = clamp((u - late) / (1 - late)); if (e <= 0) continue;
            float a = i * 2.4f + salt, r = wide * (float) Math.sqrt((i + 0.5f) / n) * (1 + 0.15f * e), q = y + high * rnd(i, salt) - fall * e * (0.6f + 0.6f * rnd(i, salt + 1)); if (q < 0.03f) q = 0.03f;
            float px = x + cos(a) * r + 0.25f * sin(e * 6 + i), pz = z + sin(a) * r + 0.25f * cos(e * 5 + i), s = size * (0.6f + 0.8f * rnd(i, salt + 2)) * sin(PI * Math.min(1, 0.12f + 0.88f * e));
            if (i % 3 == 0) m.sprite(SPARK, true, px, q, pz, s * 2.6f, i + e * 2, i % 2 == 0 ? SNOW : ICE_); else m.sprite(SOFT, false, px, q, pz, s * 1.5f, 0, i % 3 == 1 ? SNOW : 0xFFB6B0F0);
        }
    }

    private static final float[] H = new float[3];
    /** Where a hand is: side -1 their right (at -x), 1 their left; forward, outward, twist of the arm in degrees as in the pose files. */
    private static void hand(int side, float f, float o, float w) {
        final float d = 0.0174533f; float q = 0.625f, x = q * sin(o * d) * side, y = -q * cos(o * d), z = -sin(f * d) * y; y *= cos(f * d); float c = -side * w * d;
        H[0] = side * 0.3125f + x * cos(c) + z * sin(c); H[1] = 1.375f + y; H[2] = -x * sin(c) + z * cos(c);
    }
    /** The middle of the loom while both arms have turned {@code up} degrees as one. */
    private static void loomAt(float up) { float a = up * 0.0174533f; H[0] = 0.02f; H[1] = 1.375f - 0.45f * cos(a) + 0.80f * sin(a); H[2] = 0.45f * sin(a) + 0.80f * cos(a); }

    /** The snowflake loom as it leaves the hands: six arms and the heart, looking along n (unit) with its first arm along s (unit, at right angles). */
    private static void flake(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float sx, float sy, float sz, float scale, float turn, float light) {
        if (scale < 0.02f) return;
        float tx = ny * sz - nz * sy, ty = nz * sx - nx * sz, tz = nx * sy - ny * sx;
        for (int k = 0; k < 6; k++) {
            float a = turn + TAU * k / 6, c = cos(a), d = sin(a), dx = sx * c + tx * d, dy = sy * c + ty * d, dz = sz * c + tz * d;
            Props.thing(m, KIT, FrostweaverModels.ARM, x, y, z, dx, dy, dz, dy * nz - dz * ny, dz * nx - dx * nz, dx * ny - dy * nx, scale, 0, 1, 1, light, SNOW, 0);
        }
        Props.thing(m, KIT, FrostweaverModels.HEART, x, y, z, tx, ty, tz, sx, sy, sz, scale * 1.2f, -9, 9, 1, light, SNOW, 0);
    }
    /** The loom comes back thread by thread, for a moment when much else is in the air. */
    private static void spun(MagicMesh m, float u) {
        if (u <= 0.02f || u >= 1) return;
        loomAt(0); float x = H[0], y = H[1], z = H[2], r = 0.52f * u;
        for (int k = 0; k < 6; k++) { float a = TAU * k / 6 + 2 * (1 - u), b = a + TAU / 6; hang(m, x, y, z, x + sin(a) * r, y + cos(a) * r, z, 0, 0.030f, 1, 1, k); for (int q = 1; q < 3; q++) { float o = r * 0.36f * q, f = clamp(u * 2 - 0.2f * k); hang(m, x + sin(a) * o, y + cos(a) * o, z, x + sin(b) * o, y + cos(b) * o, z, 0.02f, 0.014f, 1, f, k); } }
        m.light(x, y, z, 0.55f * (1.2f - u), VIOLET, 0.7f * (1 - u));
    }
    /** The loom undoes itself into light where it hangs in the hands, or comes back there: {@code u} 0..1 is how much of it is there. */
    private static void between(MagicMesh m, float up, float u, float turn) {
        if (u <= 0.02f || u >= 1) return;
        loomAt(up); float a = up * 0.0174533f; flake(m, H[0], H[1], H[2], 0, sin(a), cos(a), 0, cos(a), -sin(a), 0.5f * u, turn * (1 - u), 0.7f * (1 - u)); m.light(H[0], H[1], H[2], 0.55f * (1.2f - u), VIOLET, 0.7f * (1 - u));
    }

    // ------------------------------------------------------------------ Winter's Weave
    private static final float WZ = 8, WR = 6.4f, WY = 6.0f, SNUG = 1.15f;
    private static final float[] ROUND = {1.35f, 2.55f, 3.75f, 4.95f, 6.0f}, FOE = new float[8 * 2];
    private static int foes;
    /** The wound body (height, half width, half depth): the same rows as in frostweaver_fix2.py. */
    private static final float[] BODY = {0f, 0.46f, 0.42f, 0.14f, 0.34f, 0.31f, 0.5f, 0.41f, 0.36f, 0.96f, 0.54f, 0.42f, 1.2f, 0.53f, 0.38f, 1.46f, 0.74f, 0.46f, 1.62f, 0.66f, 0.42f, 1.76f, 0.32f, 0.31f, 1.94f, 0.42f, 0.41f, 2.18f, 0.4f, 0.4f, 2.34f, 0.22f, 0.22f, 2.38f, 0.03f, 0.03f};
    private static float girth(float y, int k) { int i = 0; while (i < BODY.length - 6 && y > BODY[i + 3]) i += 3; return mix(BODY[i + k], BODY[i + 3 + k], clamp((y - BODY[i]) / (BODY[i + 3] - BODY[i]))); }
    /** How high the net hangs before it falls, at the distance r from its middle. */
    private static float hangs(float r) { return WY - 0.10f * r - 0.25f * sin(PI * r / WR); }
    private static int near(float x, float z) { int best = 0; float d = 1e9f; for (int i = 0; i < foes; i++) { float a = x - FOE[i * 2], b = z - FOE[i * 2 + 1], q = a * a + b * b; if (q < d) { d = q; best = i; } } return best; }

    private static final float[] N = new float[3];
    /** Where a knot of the net is now (its place in the sky: x, z, at the distance r). It hangs under the flake; then it is let go, sinks as one loose sheet that ripples, and every knot is drawn to the nearest foe and lies down on their body: the middle of the net on the head, its rim round the ankles. */
    private static void net(float x, float z, float r, int foe, float t) {
        float k = clamp((t - 20.3f) / 5.4f), in = clamp((t - 23.0f) / 4.7f), wave = 0.30f * sin(x * 1.3f + t * 0.9f) * sin(z * 1.1f - t * 0.7f) * 4 * k * (1 - k); k = k * k * (1.5f - 0.5f * k); in = in * in * (1.6f - 0.6f * in);
        float dx = x - FOE[foe * 2], dz = z - FOE[foe * 2 + 1], d = (float) Math.sqrt(dx * dx + dz * dz), y = 2.34f * (1 - clamp(d / (foes == 1 ? 5.6f : 4.6f))) + 0.06f, a = d < 0.01f ? 0 : (float) Math.atan2(dz, dx) + 1.2f * in, w = 1.09f * SNUG;
        N[0] = FOE[foe * 2] + mix(dx, cos(a) * girth(y, 1) * w, in); N[2] = FOE[foe * 2 + 1] + mix(dz, sin(a) * girth(y, 2) * w, in); N[1] = mix(mix(hangs(r), 2.55f, k), y * SNUG, in) + wave;
    }

    private static void weave(MagicMesh m, float t) {
        if (t >= 78) return;
        spot(m, WZ); m.hold(-1);
        foes = 0;
        if (m.places < 0) { foes = 2; FOE[0] = -1.7f; FOE[1] = 0.9f; FOE[2] = 1.9f; FOE[3] = -1.1f; } else for (int i = 0; i < m.places && foes < 8; i++) { float x = m.place[i * 3], z = m.place[i * 3 + 2] - shift - WZ; if (x * x + z * z > 52) continue; FOE[foes * 2] = x; FOE[foes++ * 2 + 1] = z; }
        if (foes == 0) { foes = 1; FOE[0] = FOE[1] = 0; }                            // nobody there: the net closes on itself
        // the loom leaves the hands: it is light for a moment, then turns to a flying flake that lies down in the air over the spot
        if (t < 3) { loomAt(-7 * smooth(t / 3)); m.light(H[0], H[1], H[2], 0.8f, VIOLET, smooth(t / 3)); }
        float fly = smooth((t - 3) / 6.5f), back = (t - 64) / 8;
        links(m, t);
        if (back > 0 && back < 1) { between(m, 0, smooth(back), 2.5f); for (int s = -1; s <= 1; s += 2) for (int k = 0; k < 2; k++) { hand(s, 72, 12, 0); float u = clamp(back * 1.4f - 0.2f * k); hang(m, H[0], H[1] + 0.1f * k, H[2], 0.02f + s * 0.18f, 0.95f + 0.25f * k, 0.8f, 0.10f * (1 - u), 0.018f * sin(PI * clamp(back)), 6, u, t * 0.1f); } }
        m.hold(WZ);
        float turn = 0.012f * Math.min(t, 28) + 0.5f, hub = hangs(0);
        // on the ground: the cold runs out under the net, a skin of frost with veins
        float cold = smooth((t - 12) / 14) * (1 - smooth((t - 62) / 13));
        if (cold > 0.01f) { m.ring(0, 0.02f, alpha(DEEP, 0.40f * cold)); m.ring(0, 4.6f, alpha(DEEP, 0.34f * cold)); m.ring(0, 7.3f, alpha(DEEP, 0)); m.turned(SOFT, false, 0, 0.025f, WZ, 0, 1, 0, 20, 0, 0, 0.5f, 0.5f, 0, EVEN); }
        float froze = smooth((t - 25.5f) / 3) * (1 - smooth((t - 58) / 14));
        if (froze > 0.01f) { m.ring(0, 0.05f, alpha(PALE, 0.62f * froze)); m.ring(0, 0.3f + 3.6f * ease((t - 25.5f) / 5), alpha(ICE_, 0.50f * froze)); m.ring(0, 0.4f + 7.0f * ease((t - 25.5f) / 7), alpha(VIOLET, 0)); m.turned(SOFT, false, 0, 0.04f, WZ, 0, 1, 0, 20, 0, 0, 0.5f, 0.5f, 0, EVEN); ferns(m, turn + 0.26f, 0.06f, 7.2f, 12, froze * 0.95f, t, false); }
        // the sigil: lace of light that writes itself round the flake while its arms grow
        if (t > 7 && t < 29) m.sigil(SIGN_FROSTWEAVER, 0, WY + 0.25f, WZ, 0, 1, 0, WR * 1.13f, -turn, -0.35f, clamp((t - 7) / 13.5f), clamp((t - 21) / 7.5f), alpha(PALE, 0.95f), alpha(VIOLET, 0.95f));
        if (fly > 0 && t < 11) {
            float x = 0.02f * (1 - fly), y = above(fly) - rise, z = mix(0.8f, WZ + shift, fly) - shift, a = fly * 1.5708f;
            flake(m, x, y, z, 0, sin(a), cos(a), 0, cos(a), -sin(a), mix(0.5f, 1.25f, fly) * (t < 9.5f ? 1 : 1 + 0.4f * (t - 9.5f)), t * 0.35f, 0.35f);
            for (int k = 0; k < 3; k++) {                                        // threads it draws after it
                for (int i = 0; i <= 10; i++) { float f = Math.max(0, fly - 0.032f * (10 - i)), g = TAU * k / 3 + t * 0.35f + i * 0.1f, r = 0.5f * (0.3f + i / 14f); at(i, cos(g) * r, above(f) - rise + sin(g) * r * (1 - f), mix(0.8f, WZ + shift, f) - shift + sin(g) * r * f, 0.030f * i / 10f); }
                thread(m, 11, false, t * 0.2f, WHITE);
            }
            m.light(x, y, z, 1.1f, VIOLET, 0.7f);
        }
        // the six arms, one after another; when the net is let go they stay up there and burn away to snow from their points inwards
        for (int k = 0; k < 6; k++) {
            float g = ease((t - 8.5f - 1.75f * k) / 4.2f), a = turn + TAU * k / 6, c = cos(a), d = sin(a), dy = (hangs(WR) - hub) / WR, l = (float) Math.sqrt(1 + dy * dy), gone = clamp((t - 20.6f - 0.4f * (k * 5 % 6)) / 4.8f);
            if (g < 0.02f || gone >= 1) continue;
            Props.thing(m, KIT, FrostweaverModels.ARM, 0, hub, WZ, c / l, dy / l, d / l, -d, 0, c, WR * l, 0.0f, g, 1, 0.45f * (1 - smooth((t - 9 - 1.75f * k) / 9)) + 0.5f * gone, SNOW, gone);
            if (g < 1) { m.sprite(SPARK, true, c * WR * g, hub + dy * WR * g, WZ + d * WR * g, 1.0f * (1 - g) + 0.3f, t * 0.2f, SNOW); m.light(c * WR * g, hub + dy * WR * g, WZ + d * WR * g, 0.7f, VIOLET, 1 - g); }
            if (gone > 0) dust(m, c * WR * (1 - gone), hub + dy * WR * (1 - gone), WZ + d * WR * (1 - gone), 0.7f, 0.4f, 1.6f, gone, 8, 60 + k, 0.07f);
        }
        float heart = smooth((t - 9) / 4) * (1 - smooth((t - 25) / 3));
        Props.thing(m, KIT, FrostweaverModels.HEART, 0, hub + 0.05f, WZ, sin(-turn), 0, cos(turn), cos(turn), 0, sin(turn), WR * 0.5f * heart, -9, 9, 1, 0f, SNOW, 0);
        // the threads: six thin spokes between the arms, then five rounds that run from arm to arm; between two foes the net tears
        float half = 0.052f * (1 - smooth((t - 26.8f) / 1.8f)), torn = clamp((t - 22.5f) / 2.5f);
        for (int k = 0; k < 6 && t < 28.6f; k++) {
            float a = turn + TAU * (k + 0.5f) / 6, c = cos(a), d = sin(a), g = clamp((t - 12.5f - 0.8f * k) / 4); if (g <= 0) continue;
            int foe = near(c * 3.4f, d * 3.4f);
            for (int i = 0; i <= 8; i++) { float r = 0.4f + 5.3f * g * i / 8; net(c * r, d * r, r, foe, t); at(i, N[0], Math.max(0.04f, N[1]), WZ + N[2], half * 0.8f); }
            thread(m, 9, false, 0, WHITE);
        }
        for (int q = 0; q < 5; q++) {
            float g = clamp((t - 14.5f - 1.15f * q) / 4.6f) * 12; if (g <= 0 || t >= 28.6f) continue;
            float r0 = ROUND[q], ph = turn + TAU * q / 6;
            for (int s = 0; s < 12 && s < g; s++) {                              // twelve bows
                float part = clamp(g - s), b0 = ph + TAU * s / 12, b1 = b0 + TAU / 12; int foe = near(cos(b0) * r0, sin(b0) * r0);
                float w = half * (foe == near(cos(b1) * r0, sin(b1) * r0) ? 1 : 1 - torn); if (w < 0.004f) continue;
                int n = q < 2 ? 2 : 3;
                for (int i = 0; i <= n; i++) { float f = part * i / n, b = ph + TAU * (s + f) / 12, r = r0 * (1 - 0.10f * sin(PI * f)); net(cos(b) * r, sin(b) * r, r, foe, t); at(i, N[0], Math.max(0.05f, N[1] - 0.10f * sin(PI * f) * (1 - torn)), WZ + N[2], w); }
                thread(m, n + 1, false, s * 0.3f, WHITE);
                if (part < 1) { shine(m, n + 1, 5, VIOLET, 0.7f); m.sprite(SPARK, true, X[n], Y[n], Z[n], 0.55f, t * 0.3f, SNOW); }
            }
        }
        for (int i = 0; i < foes; i++) cocoon(m, t, i, FOE[i * 2], WZ + FOE[i * 2 + 1]);
        for (int i = 0, n = 7 - Math.min(foes, 5); i < n; i++) {                       // the ground freezes with them: ice stands up round the spot
            float a = turn + i * TAU / n + 0.4f, r = 3.3f + 1.6f * rnd(i, 41), x = cos(a) * r, z = sin(a) * r, g = ease((t - 25.6f - 0.35f * r) / 4), gone = smooth((t - 57 - 5 * rnd(i, 42)) / 7); int f = near(x, z); if (g <= 0 || gone >= 1 || len(x - FOE[f * 2], 0, z - FOE[f * 2 + 1]) < 1.6f) continue;
            float s = 0.9f + 0.7f * rnd(i, 43); Props.thing(m, KIT, FrostweaverModels2.ICEFOOT, x, -s * (1 - g) - 1.1f * s * gone, WZ + z, 0, 1, 0, cos(i * 2.1f), 0, sin(i * 2.1f), s, 1 - g + 1.1f * gone, 9, 1, 0.5f * (1 - g), SNOW, 0);
        }
        dust(m, 0, 0.6f, WZ, 6.2f, 4.6f, 3.6f, (t - 24) / 26, 34, 5, 0.075f);
        dust(m, 0, 0.5f, WZ, 6.0f, 2.2f, 1.8f, (t - 57) / 20, 30, 25, 0.085f);
        m.hold(-1);
    }
    /** One foe, wound up: the bands run round them from the feet to the crown while the threads close, they are jerked tight at the landing, ice grows up round the feet and frost flowers open; at the end it cracks, and falls as snow. */
    private static void cocoon(MagicMesh m, float t, int i, float x, float z) {
        float wound = clamp((t - 24.2f) / 3.6f), gone = clamp((t - 57 - 0.5f * (i % 4)) / 9), jerk = t > 27.6f && t < 32 ? 0.05f * sin((t - 27.6f) * 3.2f) * (1 - (t - 27.6f) / 4.4f) : 0, k = SNUG * (1.10f - 0.10f * smooth((t - 25.5f) / 2.3f) - jerk), yaw = 0.25f * (i % 3 - 1) + 3.2f * (1 - ease(wound));
        if (wound > 0 && gone < 1) {
            Props.thing(m, KIT, FrostweaverModels2.COCOON, x, 0.01f, z, 0, 1, 0, cos(yaw), 0, sin(yaw), k, 0, 2.4f * smooth(wound), 1, 0.45f * clamp(1 - (t - 27.5f) / 3) + 0.5f * smooth((t - 55) / 4), SNOW, gone);
            float ice = ease((t - 26.4f) / 4);
            if (ice > 0) Props.thing(m, KIT, FrostweaverModels2.ICEFOOT, x, -1.0f * (1 - ice) - 1.1f * gone * gone, z, 0, 1, 0, cos(i * 1.7f), 0, sin(i * 1.7f), 1.6f, 0.8f * (1 - ice) + 0.88f * gone * gone, 9, 1, 0.5f * (1 - ice), SNOW, 0);
        }
        // the cords: the threads of the net, wound round the body from both sides, crossing in diamonds; when it cracks they come off and fall
        float soft = clamp((t - 56 - 0.5f * (i % 4)) / 11); int many = foes < 4 ? 3 : foes < 6 ? 2 : 1, n = m.some(10, 6);
        if (wound > 0.15f && soft < 1) for (int c = 0; c < 2 * many; c++) {
            float s = c < many ? 1 : -1, last = clamp((wound - 0.15f) / 0.85f);
            for (int q = 0; q <= n; q++) { float f = last * q / n, y = 0.10f + 2.18f * f, a = s * (4.4f * f + 1.1f * (1 - ease(wound))) + TAU * (c % many + 0.25f * (1 - s)) / many, w = (c < many ? 1.10f : 1.14f) * k + 0.5f * piece(q + 11 * c + 40 * i, soft); at(q, x + cos(a) * girth(y, 1) * w, Math.max(0.05f, y * k - fell(q + 11 * c + 40 * i, soft)), z + sin(a) * girth(y, 2) * w, 0.050f * (1 - piece(q + 11 * c + 40 * i, soft))); }
            thread(m, n + 1, false, 0, WHITE);
        }
        if (wound > 0 && wound < 1) { float a = t * 2.6f + i, y = 2.4f * smooth(wound); m.sprite(SPARK, true, x + cos(a) * 0.7f, y, z + sin(a) * 0.6f, 0.6f, t * 0.3f, SNOW); }
        if (t > 27 && t < 35) { float u = (t - 27) / 8; m.light(x, 1.25f, z, 1.9f * (1 - 0.4f * u), VIOLET, 0.55f * (1 - u)); }
        for (int f = 0, buds = foes < 3 ? 3 : foes < 5 ? 2 : foes < 7 ? 1 : 0; f < buds; f++) {                        // frost flowers where the threads are knotted: at the heart, on the shoulder, at the hip
            float a = f == 0 ? -1.75f : f == 1 ? 0.35f : 2.3f, y = f == 0 ? 1.34f : f == 1 ? 1.62f : 0.86f, g = ease((t - 29.0f - 1.6f * f - 0.4f * i) / 5), shut = clamp((t - 54 - 0.8f * f) / 5), s = (f == 0 ? 0.80f : 0.62f) * g * (1 - shut * shut); if (s < 0.03f) continue;
            float c = cos(a), d = sin(a), l = 0.94f, px = x + c * girth(y, 1) * SNUG * 1.10f, pz = z + d * girth(y, 2) * SNUG * 1.10f, b = (1 - g) * 2.2f, sx = -d, sz = c, tx = -0.34f * c, ty = l, tz = -0.34f * d;
            Props.thing(m, KIT, FrostweaverModels.FLOWER, px, y * SNUG, pz, c * l, 0.34f, d * l, sx * cos(b) + tx * sin(b), ty * sin(b), sz * cos(b) + tz * sin(b), s, 0, 9, 1, 0.75f * (1 - g) + shut * 0.6f, WHITE, 0);
            if (g < 1) m.sprite(SPARK, true, px + c * 0.2f, y * SNUG, pz + d * 0.2f, 0.8f * (1 - g) + 0.15f, a, SNOW);
        }
        if (gone > 0) dust(m, x, 1.9f * (1 - gone) + 0.2f, z, 0.9f, 0.6f, 0.9f, gone, foes < 4 ? 14 : 7, 80 + i, 0.08f);
    }
    /** Ferns of frost on the ground, each in its own slice of the circle; they grow out of the middle with {@code on}. */
    private static void ferns(MagicMesh m, float turn, float y, float r, int many, float on, float t, boolean light) {
        for (int k = 0; k < many; k++) {
            float a = turn + TAU * k / many, w = PI / many * 1.15f, l = r * (k % 2 == 0 ? 1 : 0.82f);
            for (int q = 0; q < 3; q++) for (int e = 0; e < 2; e++) { float o = l * (q == 0 ? 0.04f : q * 0.5f), b = a + (e == 0 ? -w : w); m.node(cos(b) * o, y, WZ + sin(b) * o, e, q * 0.5f, alpha(q == 2 ? ICE_ : SNOW, on * (q == 2 ? 0.8f : 1))); }
            m.net(RIME, light, 2);
        }
    }
    /** The net breaks thread by thread: how far a piece has fallen, and how much of it has gone. */
    private static float fell(int i, float soft) { float e = clamp((soft - 0.55f * rnd(i, 7)) / 0.4f); return 1.5f * e * e; }
    private static float piece(int i, float soft) { return smooth((soft - 0.55f * rnd(i, 7)) / 0.4f); }

    private static final float[][] ARMS = {{0, 78, 6, 2, 46, 4, -4}, {3, 71, 6, 2, 39, 4, -4}, {9, 138, 20, 0, 138, 20, 0}, {21, 146, 30, 0, 146, 30, 0}, {28, 58, 26, 8, 58, 26, 8}, {33, 52, 24, 8, 52, 24, 8}, {52, 48, 26, 8, 48, 26, 8}, {58, 66, 34, 0, 66, 34, 0}, {70, 78, 6, 2, 46, 4, -4}};
    /** Two long threads from each hand hold the flake in the sky and draw the net down and tight; from then on they run to the bound foes: the pose of winters_weave.py. */
    private static void links(MagicMesh m, float t) {
        float on = smooth((t - 4) / 4) * (1 - smooth((t - 50) / 6)); if (on < 0.03f) return;
        int k = 0; while (k < ARMS.length - 2 && t > ARMS[k + 1][0]) k++;
        float[] a = ARMS[k], b = ARMS[k + 1]; float f = clamp((t - a[0]) / (b[0] - a[0])); f = b[0] == 28 ? (float) Math.pow(f, 2.2) : smooth(f);
        float fly = smooth((t - 3) / 6.5f), out = smooth((t - 9) / 6), taut = smooth((t - 21) / 7);
        for (int s = -1; s <= 1; s += 2) {
            int o = s < 0 ? 1 : 4; hand(s, mix(a[o], b[o], f), mix(a[o + 1], b[o + 1], f), mix(a[o + 2], b[o + 2], f)); float hx = H[0], hy = H[1], hz = H[2];
            for (int j = 0; j < 2; j++) {
                float r = WR * (j == 0 ? 0.55f : 0.86f) * out, g = -PI / 2 + s * (0.55f + 0.35f * j), x = cos(g) * r, z = sin(g) * r, y = t < 9.5f ? above(fly) : rise + hangs(r); int foe = foes == 1 ? 0 : ((s < 0 ? 0 : 1) + 2 * j) % foes;
                if (taut > 0) { float to = j == 0 ? 1.50f : 0.95f; x = mix(x, FOE[foe * 2] + s * 0.30f, taut); z = mix(z, FOE[foe * 2 + 1] - 0.42f, taut); y = mix(y, rise + to, taut); }
                float ez = t < 9.5f ? mix(0.8f, WZ + shift, fly) : WZ + shift + z; int n = 12;
                for (int i = 0; i <= n; i++) { float e = i / (float) n; at(i, mix(hx, x, e), mix(hy, y, e) - (0.35f + 0.12f * j) * 4 * e * (1 - e) * (1 - 0.9f * taut), mix(hz, ez, e), 0.034f * on); }
                real = true; thread(m, n + 1, false, t * 0.15f, WHITE); real = false;
            }
        }
    }
    /** The height of the loom on its way from the hands to the sky over the spot. */
    private static float above(float f) { return mix(0.92f, WY + rise, f) + 1.6f * sin(PI * f) * (1 - f); }

    // ------------------------------------------------------------------ Running Stitch
    /** Rows of (tick, value, how: 0 soft, 1 a blow): the same moments as in the pose files. */
    private static float rows(float t, float[] r) {
        if (t <= r[0]) return r[1];
        for (int i = 3; i < r.length; i += 3) if (t < r[i]) { float f = (t - r[i - 3]) / (r[i] - r[i - 3]); return mix(r[i - 2], r[i + 1], r[i + 2] > 0 ? (float) Math.pow(f, 2.2) : smooth(f)); }
        return r[r.length - 2];
    }
    private static final float[] STITCH_UP = {0, 0, 0, 6, 20, 0, 9, 2, 1, 15, 2, 0, 19, 26, 1, 22, 20, 0, 32, 0, 0};
    private static final float S0 = 2.25f, S1 = 16.4f, STEP = 3.3f;
    private static float tight;
    private static float seamX(float z) { return 0.42f * sin((z - S0) * PI / STEP) * tight; }
    private static float seamY(float z) { return mix(0.02f + 0.075f * cos((z - S0) * TAU / STEP), 0.42f + 0.92f * cos((z - S0) * TAU / STEP), tight); }

    private static void stitch(MagicMesh m, float t) {
        if (t >= 36) return;
        float pull = smooth((t - 17.5f) / 1.8f), ring = t > 19 ? 0.10f * sin((t - 19) * 2.4f) * (float) Math.exp(-(t - 19) * 0.55f) : 0, end = smooth((t - 27) / 7), up = rows(t, STITCH_UP);
        tight = 1 - pull + ring;
        loomAt(up); float lx = H[0], ly = H[1], lz = H[2];
        float make = ease(t / 4.5f), fly = clamp((t - 7.6f) / 8.4f), head = mix(S0, S1, fly), wait = 1 - smooth((t - 7) / 1.5f);
        // the needle: it freezes together before the loom, draws back a little, then dives in and out of the ground
        float x = seamX(head), y = seamY(head) + 0.10f * wait * sin(t * 0.6f) + (ly - 0.85f) * wait * 0.35f, z = head - 0.35f * smooth((t - 4) / 2.5f) * wait, dz = 0.12f, dx = (seamX(head + dz) - seamX(head - dz)) * 0.5f, dy = (seamY(head + dz) - seamY(head - dz)) * 0.5f;
        if (wait > 0) { dx *= 1 - wait; dy *= 1 - wait; }
        float l = len(dx, dy, dz); dx /= l; dy /= l; float nz = dz / l, nl = 1.9f, ex = x - dx * nl * 0.89f, ey = y - dy * nl * 0.89f, ez = z - nz * nl * 0.89f, away = smooth((t - 16.6f) / 2.5f), sl = Math.max(1e-3f, len(nz, 0, dx));
        if (away < 1) {
            Props.thing(m, KIT, FrostweaverModels.NEEDLE, x, y, z, -dx, -dy, -nz, nz / sl, 0, -dx / sl, nl, 0, make, 1, 0.6f * (1 - make) + away, SNOW, away);
            if (make < 1) { m.light(x, y, z - nl * make, 0.6f, VIOLET, 1 - make); m.sprite(SPARK, true, x, y, z - nl * make, 0.55f, t * 0.2f, SNOW); }
            if (fly > 0) { m.halo(x, y, z, 0.3f, 0.7f, alpha(VIOLET, 0.5f * (1 - away))); m.sprite(SPARK, true, x, y, z, 0.35f, t * 0.4f, alpha(SNOW, 1 - away)); }
        }
        // the thread: out of the loom, through the eye, and along everything the needle has sewn; pulled tight it lies on the ground as a row of stitches
        float w = 0.070f * (1 - end), loose = smooth((t - 1.5f) / 5);
        if (loose > 0 && w > 0.004f) {
            if (fly <= 0) {
                for (int i = 0; i <= 14; i++) { float f = i / 14f * loose, s = sin(PI * f); at(i, mix(lx, ex, f) + 0.30f * s * sin(f * 5 + 1) * (1.3f - loose), mix(ly, ey, f) - 0.42f * s * (1.25f - 0.6f * smooth((t - 5) / 3)), mix(lz, ez, f) + 0.12f * sin(TAU * f), 0.030f); }
                thread(m, 15, false, -t * 0.25f, WHITE); shine(m, 15, 4, VIOLET, 0.45f); m.sprite(SPARK, true, X[14], Y[14], Z[14], 0.4f * (1 - smooth((t - 6) / 2)), t * 0.3f, SNOW);
            } else {
                float to = away > 0 ? S1 : Math.max(S0 - 0.4f, ez);
                for (int part = 0; part < 3; part++) {
                    float a = part == 0 ? S0 - 0.4f : mix(S0, S1, part / 3f), b = Math.min(to, mix(S0, S1, (part + 1) / 3f)); if (b <= a + 0.02f) continue;
                    int n = Math.max(3, Math.round((b - a) * 3.6f)), k = 0;
                    if (part == 0) { float off = smooth((t - 25) / 5); if (off < 1) for (; k < 5; k++) { float f = k / 5f; at(k, mix(lx, seamX(a), f), mix(ly, seamY(a), f) - 0.25f * sin(PI * f) * (1 - pull), mix(lz, a, f), 0.032f * (1 - off)); } }
                    for (int i = 0; i <= n; i++) { float q = a + (b - a) * i / n; at(k + i, seamX(q), seamY(q), q, w * (1 + 0.5f * pull)); }
                    thread(m, k + n + 1, false, -t * 0.12f - pull * 1.2f, WHITE);
                    if (t < 21) shine(m, k + n + 1, 3.2f, VIOLET, pull > 0 ? 0.8f * (1 - Math.abs(t - 18.8f) / 2.4f) : 0.35f);
                }
            }
        }
        // the seam in the ground: a dark slit behind the needle, drawn shut when the thread is pulled
        float far = Math.min(S1, head) - 0.6f, slit = (1 - end) * mix(0.44f, 0.17f, pull);
        if (far > S0) { for (int i = 0; i <= 12; i++) { float q = mix(S0 - 0.3f, far, i / 12f), s = sin(PI * clamp(0.04f + i / 12f * 0.94f)); m.point(seamX(q) * 0.5f, 0.022f, q, slit * (0.35f + 0.65f * s), alpha(0xFF2C2060, 0.85f * (1 - end))); } m.blade(SOFT, false, 0, 0.5f, 1, 0, 0); }
        for (int k = 0; k < 9; k++) {                                            // frost thrown up where the needle breaks through
            float q = S0 + STEP * (k * 0.5f + 0.32f), at = 7.6f + 8.4f * (q - S0) / (S1 - S0), u = (t - at) / 7; if (q > S1 || u <= 0 || u >= 1) continue; float e = ease(u);
            for (int i = 0; i < 5; i++) { float a = i * 1.257f + k, r = 0.15f + 0.45f * e; puff(m, cos(a) * r + 0.4f * sin((q - S0) * PI / STEP), 0.12f + 0.5f * e * (0.5f + 0.5f * rnd(i, k)), q + sin(a) * r, 0.22f + 0.2f * e, i % 2 == 0 ? SNOW : ICE_, 0.75f * (1 - u)); }
            dust(m, 0.4f * sin((q - S0) * PI / STEP), 0.5f, q, 0.4f, 0.7f, 0.9f, u, 6, 40 + k, 0.05f);
        }
        float rime = smooth((t - 18.5f) / 3) * (1 - smooth((t - 28) / 7));
        if (rime > 0.01f) for (int k = 0; k < 2; k++) { for (int i = 0; i <= 14; i++) { float f = i / 14f; m.point(0.25f * sin(i * 1.7f + k), 0.03f + 0.01f * k, mix(S0 - 0.6f, S1 + 0.6f, f), (k == 0 ? 1.15f : 0.7f) * (0.8f + 0.25f * sin(i * 2.3f)) * smooth((t - 18.2f - 3 * f) / 3) * sin(PI * (0.06f + 0.88f * f)) + 0.01f, alpha(k == 0 ? ICE_ : SNOW, (k == 0 ? 0.75f : 0.85f) * rime)); } m.blade(k == 0 ? SOFT : FLAME, false, k == 0 ? 0 : 6, 0.5f, 1, 0, 0); }
        // and frost blooms on both sides of it
        for (int k = 0; k < 18; k++) {
            int s = k % 2 == 0 ? 1 : -1; float q = S0 + 0.3f + 0.79f * k, g = ease((t - 18.8f - 0.17f * k) / 4.5f), gone = clamp((t - 27.5f - 0.15f * k) / 5), size = (1.05f + 0.85f * rnd(k, 3)) * g * (1 - 0.5f * gone); if (g < 0.03f || gone >= 1) continue;
            if (k % 3 == 1) { float a = k * 1.3f + (1 - g) * 2, c = cos(a), d = sin(a), b = s * 0.42f, fl = (float) Math.sqrt(1 + b * b), q0 = c * b / fl; float sx = c - b / fl * q0, sy = -q0 / fl, fs = len(sx, sy, d); Props.thing(m, KIT, FrostweaverModels.FLOWER, s * 0.30f, 0.10f, q, b / fl, 1 / fl, 0, sx / fs, sy / fs, d / fs, 1.25f * g * (1 - gone), 0, 9, 1, 0.6f * (1 - g) + gone, WHITE, 0); continue; }
            float lean = 0.55f + 0.25f * rnd(k, 5) - 0.35f * (1 - g), turn = 0.7f * (rnd(k, 9) - 0.5f), ox = s * cos(turn), oz = sin(turn), c = cos(lean), d = sin(lean);      // it bends over to the outside
            Props.thing(m, KIT, FrostweaverModels.FROND, s * 0.13f, 0.0f, q, ox * d * 0.7f, c / (float) Math.sqrt(c * c + 0.49f * d * d), oz * d * 0.7f, s * -oz * s, 0, ox * s, size, 0, 9, 1, 0.35f + 0.4f * (1 - g) + gone * 0.6f, SNOW, gone);
        }
        for (int k = 0; k < 6; k++) dust(m, 0, 0.5f, 3 + 2.4f * k, 0.9f, 0.5f, 0.6f, (t - 26 - 0.3f * k) / 8, 7, 90 + k, 0.06f);
        if (pull > 0 && t < 23) for (int k = 0; k < 5; k++) m.light(0, 0.15f, 3.4f + 2.9f * k, 0.8f, ICE_, 0.6f * (1 - Math.abs(t - 19.5f) / 3.5f));
    }

    // ------------------------------------------------------------------ Snow Globe
    private static final float GR = 4.9f, GY = 3.70f, TILT = 0.15f;
    private static final float[] B = new float[9];                               // the globe's own axes: side, up, front
    private static float gx, gy, gz, gs;
    private static float in(int axis, float x, float y, float z) { return (axis == 0 ? gx : axis == 1 ? gy : gz) + gs * (B[axis] * x + B[3 + axis] * y + B[6 + axis] * z); }
    /** A thing that stands in the globe at x, y, z of its own space, turned by {@code turn}. */
    private static void inside(MagicMesh m, Props.Model d, float x, float y, float z, float turn, float scale, float gone) {
        float c = cos(turn), s = sin(turn);
        Props.thing(m, KIT, d, in(0, x, y, z), in(1, x, y, z), in(2, x, y, z), B[3], B[4], B[5], B[0] * c - B[6] * s, B[1] * c - B[7] * s, B[2] * c - B[8] * s, gs * scale, 0, 99, 1, 0.5f * gone, SNOW, gone);
    }

    private static void globe(MagicMesh m, float t) {
        if (t >= 62) return;
        spun(m, 1 - smooth(t / 3.5f)); spun(m, smooth((t - 21) / 4.5f));
        spot(m, 8);
        // it lies on the open hand, is lobbed over, set down, and grows until it has closed over the spot
        float hold = smooth((t - 1) / 4), fly = smooth((t - 6.5f) / 4.5f), grow = ease((t - 10.5f) / 4.8f), tip = t > 23 && t < 37 ? sin(PI * smooth((t - 23) / 14)) * TILT : t >= 37 && t < 45 ? 0.022f * sin((t - 37) * 1.6f) * (1 - (t - 37) / 8) : 0;
        if (hold < 0.02f) { m.hold(-1); return; }
        hand(1, 70, -4, -6); float hx = H[0] - 0.02f, hy = H[1] + 0.09f + 0.02f * sin(t * 0.7f), hz = H[2] + 0.10f, away = clamp((t - 46) / 14);
        gs = mix(0.050f * hold, 1, grow); gx = mix(hx, 0, fly); gy = mix(hy, 0.0f, fly) + 3.0f * 4 * fly * (1 - fly) * 0.8f; gz = mix(hz, 8 + shift, fly);
        float spin = 0.55f * (1 - fly) * 6 + 0.35f, st = sin(tip), ct = cos(tip), cs = cos(spin), ss = sin(spin);
        gx += 4.6f * gs * (1 - ct); gy += Math.abs(st) * 4.6f * gs; gz -= shift; gy -= rise * (1 - fly);
        // leaning over to +x about its own edge: up, and the two directions of the floor
        B[3] = st; B[4] = ct; B[5] = 0; B[0] = ct * cs; B[1] = -st * cs; B[2] = ss; B[6] = -ct * ss; B[7] = st * ss; B[8] = cs;
        if (fly <= 0) { m.light(gx, gy + 0.25f, gz, 0.7f, ICE_, 0.6f * hold); }
        if (fly > 0 && grow < 0.6f) { for (int i = 0; i <= 8; i++) { float f = Math.max(0, fly - 0.05f * (8 - i)); m.point(mix(hx, 0, f), mix(hy + 0.2f, 0.2f, f) + 9.6f * f * (1 - f) - rise * (1 - f), mix(hz, 8 + shift, f) - shift, 0.22f * i / 8f, alpha(i % 2 == 0 ? ICE_ : VIOLET, 0.6f * i / 8f)); } m.ribbon(RIBBON, false, 1, 0.5f); }
        if (t > 9) { float on = smooth((t - 9) / 5) * (1 - smooth((t - 54) / 8)); m.sign(SOFT, false, 0, 0.02f, 8, 0, 1, 0, 6.4f * mix(0.3f, 1, grow), 0, alpha(0xFF2E2A5C, 0.55f * on)); }
        if (t > 10.5f && t < 19) { float u = (t - 10.5f) / 8.5f; for (int i = 0, n = m.some(14, 7); i < n; i++) { float a = TAU * i / n, r = 1 + 4.9f * ease(u * 1.6f); puff(m, cos(a) * r, 0.3f + 0.5f * u, 8 + sin(a) * r, 0.7f + 0.9f * u, i % 2 == 0 ? SNOW : PALE, 0.65f * (1 - u)); } }

        // the foot, the snowy floor, the house and the two firs
        float low = smooth((t - 53) / 8), sink = -1.25f * low;
        inside(m, FrostweaverModels.FOOT, 0, sink, 0, 0, 1, 0);
        float melt = smooth((t - 50) / 9);
        for (int q = 0; q < 3; q++) for (int i = 0; i <= 14; i++) { float a = TAU * i / 14, r = q == 0 ? 0.02f : q * 2.04f, h = (q == 0 ? 0.55f : q == 1 ? 0.42f + 0.10f * sin(a * 3) : 0.30f) * (1 - low) - 0.05f, x = cos(a) * r, z = sin(a) * r; m.node(in(0, x, h, z), in(1, x, h, z), in(2, x, h, z), (168 + 15 * cos(a) * r / 4.1f) / 256, (80 + 15 * sin(a) * r / 4.1f) / 256, alpha(q == 2 ? 0xFFC2CCF2 : 0xFFE6ECFF, 1)); }
        m.net(KIT, false, 15);
        inside(m, FrostweaverModels.HOUSE, -1.1f, 0.38f - 2.8f * melt, -1.5f, -0.5f, 1.35f, 0);
        inside(m, FrostweaverModels.FIR, 1.55f, 0.32f - 3.2f * melt, -2.0f, 0.4f, 1.30f, 0); inside(m, FrostweaverModels.FIR, -2.6f, 0.30f - 2.6f * melt, 0.5f, 1.7f, 0.95f, 0);
        { float x = -1.1f - 0.05f, y = 1.05f; m.halo(in(0, x, y, -0.4f), in(1, x, y, -0.4f), in(2, x, y, -0.4f), 0.2f, 1.1f * gs, alpha(0xFFFFB85C, 0.30f * (1 - melt))); }

        // the snow: it whirls when it has been set down and again when it is tipped, then settles
        float storm = 0.35f + 0.65f * Math.max(1 - clamp((t - 17) / 9), 1 - clamp(Math.abs(t - 33) / 11)), left = 1 - smooth((t - 47) / 10), wind = 0.10f * t + 1.3f * smooth((t - 12) / 8) + 2.6f * smooth((t - 25) / 14);
        if (grow > 0.05f) {
            for (int i = 0; i < 8; i++) { float a = i * 2.4f + wind * (0.7f + 0.3f * rnd(i, 21)), r = 0.8f + 2.0f * rnd(i, 22), h = 1.1f + (0.6f + 2.4f * storm) * rnd(i, 23), x = cos(a) * r, z = sin(a) * r; m.sprite(SOFT, false, in(0, x, h, z), in(1, x, h, z), in(2, x, h, z), gs * (1.7f + 0.6f * rnd(i, 24)), 0, alpha(i % 3 == 0 ? ICE_ : SNOW, left * grow * (0.30f + 0.45f * storm))); }
            for (int k = 0; k < 5; k++) {                                        // the snow is driven round in streams that thin out behind
                float a0 = k * 2.4f + wind * (1.1f + 0.35f * rnd(k, 25)), r0 = 1.5f + 2.1f * rnd(k, 26), h0 = 1.0f + 4.6f * rnd(k, 27) * (0.35f + 0.65f * storm);
                for (int i = 0; i < 10; i++) { float f = i / 10f, a = a0 - 2.1f * f, r = r0 * (1 - 0.15f * f) + 0.30f * (rnd(i + 11 * k, 29) - 0.5f), h = h0 + 0.35f * sin(a * 2 + k) - 0.6f * f + 0.45f * (rnd(i + 11 * k, 30) - 0.5f), x = cos(a) * r, z = sin(a) * r; m.sprite(CLOUD, false, in(0, x, h, z), in(1, x, h, z), in(2, x, h, z), gs * (0.40f - 0.24f * f) * (0.55f + 0.45f * storm) * (0.75f + 0.5f * rnd(i + 11 * k, 28)), i * 1.3f + t * 0.06f, alpha(i % 3 == 0 ? 0xFFC6CEF8 : WHITE, left * grow * (0.35f + 0.60f * storm) * (1 - 0.6f * f))); }
            }
        }
        for (int i = 0, n = m.some(96, 34); i < n; i++) {
            float f = frac(rnd(i, 11) - t * (0.010f + 0.012f * rnd(i, 12)) * (1.3f - 0.6f * storm)), h = 0.45f + 7.6f * f, max = (float) Math.sqrt(Math.max(0.05f, GR * GR * 0.86f - (h - GY) * (h - GY))), a = i * 2.4f + wind * (0.7f + 0.9f * rnd(i, 13)), r = Math.min(max, 4.4f) * (0.15f + 0.85f * (float) Math.sqrt(rnd(i, 14))), x = cos(a) * r, z = sin(a) * r;
            if (h > 8.4f * (1 - away)) continue;
            m.sprite(CLOUD, false, in(0, x, h, z), in(1, x, h, z), in(2, x, h, z), gs * (gs < 0.2f ? 0.42f : 0.10f + 0.09f * rnd(i, 15)) * sin(PI * Math.min(0.5f, 0.1f + 3 * Math.min(f, 1 - f))), 0, i % 4 == 0 ? 0xFFB9B4F2 : WHITE);
        }

        // the glass, from its foot up to where it has melted down to
        float open = PI - smooth((t - 45.5f) / 13.5f) * 2.56f;                      // the angle from below to its present edge
        float foot = 0.571f;
        if (open > foot + 0.03f) {
            for (int k = 0; k < 2; k++) {
                for (int i = 0; i <= 6; i++) { float g = mix(foot, open, i / 6f), wet = t > 45.5f && i > 4 ? 0.5f : 0; m.ring(gs * (GY - cos(g) * GR), Math.max(0.001f, gs * sin(g) * GR), k == 0 ? alpha(blend(VIOLET, DEEP, 0.35f - wet * 0.5f), 0.95f) : alpha(SNOW, 0.72f)); }
                m.turned(SOFT, k == 1, gx, gy, gz, B[3], B[4], B[5], 24, 0, 0, 0.5f, 0.5f, 0, RIM);
            }
            // the window that shines in it, bent along the glass on the side you look at
            m.facing(in(0, 0, GY, 0), in(1, 0, GY, 0), in(2, 0, GY, 0), F10); 
            for (int k = 0; k < 2; k++) {
                for (int i = 0; i <= 8; i++) { float a = (k == 0 ? 2.05f : 5.25f) + (k == 0 ? 0.85f : 0.5f) * (i / 8f - 0.5f) * 2, q = 0.80f, c = cos(a) * q, d = sin(a) * q, o = 0.60f, R = GR * gs * 0.985f; m.point(in(0, 0, GY, 0) + R * (F10[3] * c + F10[6] * d + F10[0] * o), in(1, 0, GY, 0) + R * (F10[4] * c + F10[7] * d + F10[1] * o), in(2, 0, GY, 0) + R * (F10[5] * c + F10[8] * d + F10[2] * o), gs * (k == 0 ? 0.30f : 0.15f) * sin(PI * (0.06f + 0.88f * i / 8f)), alpha(WHITE, (k == 0 ? 0.62f : 0.42f) * (1 - smooth((t - 46) / 4)))); }
                m.ribbon(SOFT, false, 0, 0.5f);
            }
        }
        if (t > 46 && open > foot + 0.05f) {                                     // its wet edge, and drops that run down from it
            float hy2 = GY - cos(open) * GR, hr = sin(open) * GR;
            for (int i = 0; i <= 24; i++) { float a = TAU * i / 24, w = hy2 + 0.13f * sin(a * 5 + t * 0.2f), x = cos(a) * hr, z = sin(a) * hr; m.point(in(0, x, w, z), in(1, x, w, z), in(2, x, w, z), 0.10f + 0.05f * sin(a * 7), i % 2 == 0 ? SNOW : ICE_); }
            m.ribbon(SOFT, false, 0, 0.5f);
            for (int i = 0; i < 12; i++) { float a = TAU * (i + rnd(i, 31)) / 12, f = frac(t * 0.09f + rnd(i, 32)), g = open - 0.75f * f; if (g < foot) continue; float x = cos(a) * sin(g) * GR, z = sin(a) * sin(g) * GR, w = GY - cos(g) * GR, g2 = Math.min(open, g + 0.16f), x2 = cos(a) * sin(g2) * GR, z2 = sin(a) * sin(g2) * GR, w2 = GY - cos(g2) * GR; m.streak(LICK, false, x, w, 8 + z, x2 - x, w2 - w, z2 - z, 0.13f, alpha(SNOW, 1 - f), alpha(ICE_, 0.8f * (1 - f))); }
        }
        dust(m, 0, 1.2f, 8, 4.6f, 1.5f, 1.0f, (t - 48) / 14, 30, 7, 0.075f);
        m.hold(-1);
    }
    private static final float[] F10 = new float[10];

    // ------------------------------------------------------------------ Cross-Stitch
    private static final float[] EX = {-2.6f, 9, 0.2f, 7, 2.6f, 10};
    /** The ends of the cat's cradle: four fingers of each hand, {@code open} 0..1 how far the hands have pulled it. */
    private static void finger(int s, int i, float open, float t) { hand(s, mix(74, 82, open), mix(-8, 6, open), mix(20, 4, open)); H[1] += -0.02f + (i - 1.2f) * 0.17f * (0.5f + 0.5f * open); H[2] += 0.10f + 0.05f * (i % 2); H[0] -= s * 0.02f; }

    private static void cross(MagicMesh m, float t) {
        if (t >= 38) return;
        between(m, 0, 1 - smooth(t / 3.5f), 2.5f); between(m, 0, smooth((t - 26) / 6), 2.5f);
        float open = smooth((t - 3) / 6), net = smooth((t - 1.5f) / 2), off = smooth((t - 11.5f) / 1.5f);
        if (net > 0 && off < 1) {                                                // from finger to finger: every thread runs across to another one and back
            for (int k = 0; k < 8; k++) {
                float g = clamp((t - 2 - 0.75f * k) / 2); if (g <= 0) continue;
                int a = k % 4, b = k < 4 ? 3 - a : (a + 2) % 4; finger(-1, a, open, t); float x = H[0], y = H[1], z = H[2]; finger(1, b, open, t);
                hang(m, x, y, z, H[0], H[1], H[2], 0.03f * sin(t * 1.3f + k) * (1 - open) + 0.015f, 0.021f * (1 - off), 6, g, t * 0.1f + k); shine(m, 7, 4.2f, k % 2 == 0 ? VIOLET : ICE_, 0.45f + 0.5f * open);
                if (g < 1) m.sprite(SPARK, true, X[6], Y[6], Z[6], 0.28f, t * 0.4f, SNOW);
            }
            m.light(0, 1.35f, 0.72f, 0.55f + 0.35f * open, VIOLET, 0.55f * net * (1 - off));
        }
        int n = m.places < 0 ? 3 : Math.max(1, Math.min(4, m.places));
        for (int i = 0; i < n; i++) {
            float x, y, z;
            if (m.places < 0) { x = EX[i * 2]; y = 0; z = EX[i * 2 + 1]; } else if (m.places == 0) { x = 0; y = 0; z = 8; } else { x = m.place[i * 3]; y = m.place[i * 3 + 1]; z = m.place[i * 3 + 2]; }
            sewn(m, t, i, x, y, z);
        }
    }
    /** The way of the needle over one foe (your right, up, towards you): up through the air low on the left, slantwise over them, in again high on the right, down behind them, out low on the right, slantwise over the first thread, in high on the left and away. */
    private static final float[] SEW = {-1.22f, 0.02f, -0.55f, -1.25f, 0.10f, 0.28f, -0.62f, 0.68f, 0.62f, 0.02f, 1.24f, 0.70f, 0.66f, 1.80f, 0.60f, 1.25f, 2.36f, 0.24f, 1.32f, 2.36f, -0.46f, 1.36f, 1.24f, -0.72f, 1.30f, 0.12f, -0.46f, 1.25f, 0.10f, 0.28f, 0.62f, 0.68f, 0.68f, -0.02f, 1.24f, 0.80f, -0.66f, 1.80f, 0.66f, -1.25f, 2.36f, 0.24f, -1.36f, 2.42f, -0.40f, -1.75f, 2.75f, -0.50f};
    private static final int LAST = SEW.length / 3 - 1;
    private static float qx, qz, wx, wz, bx, by, bz, wide, slack;
    /** A place on that way, {@code u} 0..LAST: a round curve through the points. While it is slack the slants hang down and away from the body. */
    private static void sew(float u) {
        int i = Math.max(0, Math.min(LAST - 1, (int) u)); float f = u - i, a = 0, b = 0, c = 0;
        for (int k = -1; k < 3; k++) {
            float w = k == -1 ? f * (-0.5f + f * (1 - 0.5f * f)) : k == 0 ? 1 + f * f * (-2.5f + 1.5f * f) : k == 1 ? f * (0.5f + f * (2 - 1.5f * f)) : f * f * (-0.5f + 0.5f * f); int p = Math.max(0, Math.min(LAST, i + k)) * 3;
            a += w * SEW[p]; b += w * SEW[p + 1]; c += w * SEW[p + 2];
        }
        float loose = slack * Math.max(sin(PI * clamp((u - 1) / 4)), sin(PI * clamp((u - 9) / 4)));
        a *= wide; b = 1.22f + (b - 1.22f) * wide - 0.40f * loose; c += 0.55f * loose;
        H[0] = bx + qx * a + wx * c; H[1] = Math.max(by + 0.03f, by + b); H[2] = bz + qz * a + wz * c;
    }
    /** One foe, sewn to the air with one running thread: the needle takes it from a finger over to them, stitches the cross and is gone; at the landing the thread is jerked tight, at the closing of the fists once more, and it cracks and falls as frost. */
    private static void sewn(MagicMesh m, float t, int salt, float px, float py, float pz) {
        m.facing(px, py + 1, pz, F10); qx = F10[3]; qz = F10[5]; wx = -qz; wz = qx;                              // your right there, and the level way to you
        if (wx * F10[0] + wz * F10[2] < 0) { wx = -wx; wz = -wz; }
        float come = smooth((t - 5.4f) / 3.2f), head = LAST * clamp((t - 8.4f) / 4.4f), tight = smooth((t - 11.8f) / 1.4f), pull = smooth((t - 18) / 2.2f), crack = clamp((t - 23) / 11), shiver = 0.03f * (span(t, 13, 13.4f, 13.6f, 16) + span(t, 20, 20.4f, 20.6f, 23)) * sin(t * 5);
        if (come <= 0) return;
        bx = px; by = py; bz = pz; slack = 1 - tight; wide = 1.12f - 0.12f * tight - 0.14f * pull + shiver;
        float half = 0.044f;
        // the long thread from the hand to the first stitch: it swings over in an arc, and is straight as a string once it is pulled
        float gone = smooth((t - 21.5f) / 2);
        if (gone < 1) {
            finger(salt % 2 == 0 ? -1 : 1, salt < 2 ? 1 : 2, 1, t); float hx = H[0], hy = H[1], hz = H[2]; sew(0); float tx = H[0], ty = H[1], tz = H[2], high = 1.3f * (1 - 0.94f * smooth((t - 9.5f) / 3.5f)); int n = m.some(12, 6);
            for (int i = 0; i <= n; i++) { float f = mix(gone, come, i / (float) n); at(i, mix(hx, tx, f), mix(hy, ty, f) + high * sin(PI * f), mix(hz, tz, f), half * 0.62f); }
            thread(m, n + 1, false, -t * 0.4f, WHITE); if (t < 13) shine(m, n + 1, 4, VIOLET, 0.5f);
            if (head <= 0) pin(m, X[n], Y[n], Z[n], X[n - 1], Y[n - 1], Z[n - 1], t);
        }
        if (head <= 0 || crack >= 1) return;
        // where it goes through the air: a dark eye with a breath of frost in each of the four corners
        for (int k = 0; k < 4; k++) { float u = k == 0 ? 0.6f : k == 1 ? 5.5f : k == 2 ? 8.6f : 13.5f, on = clamp((head - u) * 2) * (1 - smooth(crack * 2)); if (on <= 0) continue; sew(u); m.sprite(SOFT, false, H[0], H[1], H[2], 0.27f, 0, alpha(DEEP, 0.95f * on)); float e = (t - 8.4f - u * 4.4f / LAST) / 4; if (e < 1) m.sprite(SPARK, true, H[0], H[1], H[2], 0.75f * (1 - e), t * 0.2f + k, SNOW); }
        int seg = m.some(30, 16);
        if (crack < 0.3f) { for (int s = 0; s < 2; s++) { float from = s == 0 ? 1 : 9, to = Math.min(head, from + 4); if (to <= from) continue; for (int i = 0; i <= 5; i++) { sew(mix(from, to, i / 5f)); m.point(H[0] - wx * 0.05f, H[1], H[2] - wz * 0.05f, 0.17f, alpha(DEEP, 0.62f * (1 - crack / 0.3f))); } m.ribbon(SOFT, false, 0, 0.5f); } }
        float flash = Math.max(span(t, 12, 13, 13.4f, 17), span(t, 19.4f, 20.2f, 20.6f, 23));
        for (int j = 0; j < 2; j++) for (int part = 0; part < (crack > 0 ? seg / 3 : 1); part++) {               // two plies side by side; when it breaks, short ends that curl and fall
            float e = crack > 0 ? clamp((crack - 0.35f * rnd(part + 11 * j, 31 + salt)) / 0.6f) : 0; if (e >= 1) continue;
            int from = part * 3, k = crack > 0 ? 3 : seg; float drop = 1.6f * e * e, off = (j == 0 ? -1 : 1) * 0.040f;
            for (int i = 0; i <= k; i++) {
                float u = head * (from + i) / seg, slant = u > 9 ? -1 : 1; sew(u); float w = off * (u > 5.4f && u < 8.7f ? 0.3f : 1), curl = 0.16f * e * sin(i * 1.9f + j + part);
                at(i, H[0] - qx * w * 0.7f * slant + wx * 0.35f * e, Math.max(py + 0.04f, H[1] + w * 0.7f - drop + curl), H[2] - qz * w * 0.7f * slant + wz * 0.35f * e, half * (u > 5.4f && u < 8.7f ? 0.55f : 1) * (1 - smooth(e)) * (e > 0 && (i == 0 || i == k) ? 0.35f : 1));
            }
            thread(m, k + 1, false, 0, j == 0 ? WHITE : 0xFFC6CCFF); if (crack <= 0 && j == 0) shine(m, k + 1, 4, ICE_, 0.35f + 0.5f * flash);
        }
        if (head < LAST) { sew(head); float x = H[0], y = H[1], z = H[2]; sew(Math.max(0, head - 0.5f)); pin(m, x, y, z, H[0], H[1], H[2], t); }
        else { float away = smooth((t - 16) / 3); if (away < 1) { sew(LAST); float x = H[0], y = H[1], z = H[2]; sew(LAST - 0.6f); float dx = x - H[0], dy = y - H[1], dz = z - H[2]; pinned(m, x, y, z, dx, dy, dz, away); } }
        dust(m, px, py + 0.5f, pz, 0.9f, 1.7f, 1.5f, (t - 22.5f) / 15, 22, 50 + salt, 0.07f);
        for (int i = 0; i < 4 && t > 22.5f && t < 32; i++) { float u = (t - 22.5f) / 9.5f, a = i * 1.571f; puff(m, px + cos(a) * (0.5f + 0.5f * u), py + 1.3f - 0.9f * u + 0.3f * sin(i * 2), pz + sin(a) * (0.5f + 0.5f * u), 0.35f + 0.4f * u, i % 2 == 0 ? SNOW : ICE_, 0.45f * (1 - u)); }
    }
    /** The needle with its point ahead of x y z, coming from the other place. */
    private static void pin(MagicMesh m, float x, float y, float z, float fromX, float fromY, float fromZ, float t) { pinned(m, x, y, z, x - fromX, y - fromY, z - fromZ, 0); m.sprite(SPARK, true, x, y, z, 0.34f, t * 0.4f, SNOW); }
    private static void pinned(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float gone) {
        float l = Math.max(1e-4f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l; float h = Math.max(1e-3f, (float) Math.sqrt(dx * dx + dz * dz)), size = 1.25f;
        Props.thing(m, KIT, FrostweaverModels2.NEEDLE, x + dx * size, y + dy * size, z + dz * size, -dx, -dy, -dz, dz / h, 0, -dx / h, size, -1, 2, 1, 0.8f * gone, SNOW, gone);
    }

    // ------------------------------------------------------------------ Frost Shawl
    private static final float[] SHAWL_UP = {0, 0, 0, 3, 24, 0, 9, 30, 0, 13, 6, 1, 18, 10, 0, 38, 12, 0, 41, 30, 1, 48, 0, 0};
    private static final float[] GX = new float[29 * 5], GY_ = new float[29 * 5], GZ = new float[29 * 5];

    private static void shawl(MagicMesh m, float t) {
        if (t >= 50) return;
        final int N = 28, R = 4; float up = rows(t, SHAWL_UP); loomAt(up); float ly = H[1], lz = H[2];
        float woven = clamp((t - 1) / 8) * R, open = smooth((t - 40) / 8), gone = clamp((t - 40.5f) / 9), blow = t < 13 ? 0 : (float) Math.exp(-(t - 13) * 0.16f) * smooth((t - 12.2f) / 1.2f), pulse = 0.5f + 0.5f * sin(t * 0.25f);
        for (int i = 0; i <= N; i++) {
            float u = i / (float) N, k = smooth((t - 8.6f - 1.6f * (1 - u)) / 3.4f), wave = sin(u * 40 + t * 0.22f);
            for (int j = 0; j <= R; j++) {
                float v = j / (float) R, a0 = (u - 0.5f) * 1.75f, a1 = PI + (u - 0.5f) * 5.5f, a = mix(a0, a1, k);
                float bell = 0.50f + 0.62f * (float) Math.pow(v, 1.35) + 1.15f * blow * v + (0.05f + 0.07f * v) * v * wave + 1.7f * open * (0.4f + v), r = mix(lz + 0.13f + 0.04f * wave * v, bell, k) + 0.55f * sin(PI * k) * (0.6f + 0.4f * v);
                float high = mix(ly - 0.36f - 1.10f * v * Math.min(1, woven / R + 0.15f), 1.47f - 0.86f * v + 0.30f * blow * v + 0.03f * sin(t * 0.15f + u * 9) * v + 0.7f * open * v, k) + 0.25f * sin(PI * k);
                int q = i * 5 + j; GX[q] = sin(a) * r * (k < 1 ? 1 : 1); GZ[q] = cos(a) * r; GY_[q] = Math.max(0.04f, high);
            }
        }
        // the lace, cell by cell; row after row comes into being, and at the end cell after cell flakes away
        for (int i = 0; i < N; i++) for (int j = 0; j < R; j++) {
            float row = woven - j; if (row <= 0) continue;
            int go = j % 2 == 0 ? i : N - 1 - i; if (row < 1 && go > row * N) continue;                         // the shuttle runs to and fro
            float e = gone <= 0 ? 0 : clamp((gone - 0.45f * rnd(i * 5 + j, 71)) / 0.5f), s = 1 - smooth(e); if (s < 0.03f) continue;
            int a = i * 5 + j, b = a + 5; float cx = (GX[a] + GX[b + 1]) / 2, cy = (GY_[a] + GY_[b + 1]) / 2, cz = (GZ[a] + GZ[b + 1]) / 2, drop = 0.7f * e * e, fl = 0.7f * e, u0 = (88.3f + 63.4f * j / R) / 256, u1 = (88.3f + 63.4f * (j + 1) / R) / 256, v0 = i * 0.0625f, v1 = v0 + 0.0625f;
            int c = blend(0xFFFFFFFF, 0xFFC9C4F6, 0.5f + 0.5f * sin(i * 1.43f + t * 0.22f)); c = blend(c, WHITE, blow);
            for (int k = 0; k < 4; k++) { int p = k == 0 ? a : k == 1 ? a + 1 : k == 2 ? b : b + 1; m.node(cx * (1 + fl) + (GX[p] - cx) * s, cy - drop + (GY_[p] - cy) * s, cz * (1 + fl) + (GZ[p] - cz) * s, k % 2 == 0 ? u0 : u1, k < 2 ? v0 : v1, c); }
            m.net(KIT, false, 2);
        }
        if (woven > 0 && woven < R) {                                             // the shuttle, and the threads from the loom that it is woven on
            int j = (int) woven; float f = woven - j; int i = Math.round((j % 2 == 0 ? f : 1 - f) * N), q = i * 5 + Math.min(R, j + 1); m.sprite(SPARK, true, GX[q], GY_[q], GZ[q] + 0.05f, 0.45f, t * 0.4f, SNOW); m.light(GX[q], GY_[q], GZ[q] + 0.05f, 0.35f, VIOLET, 0.8f);
        }
        float warp = smooth(t / 2) * (1 - smooth((t - 8.5f) / 2));
        if (warp > 0.02f) for (int i = 0; i < 9; i++) { int q = (int) (i * 3.5f) * 5; hang(m, 0.02f + (i - 4) * 0.05f, ly - 0.10f, lz, GX[q], GY_[q], GZ[q], 0, 0.014f * warp, 1, 1, 0); }
        // a rope of thread along the shoulders, fringes along the hem
        if (woven >= 1 && gone < 0.6f) { float w = 0.045f * (1 - gone / 0.6f); for (int i = 0; i <= N; i++) at(i, GX[i * 5], GY_[i * 5], GZ[i * 5], w); thread(m, N + 1, false, 0, WHITE); }
        if (woven >= R) for (int i = 0; i <= N; i++) {
            float s = smooth((t - 8.5f - 0.05f * i) / 2) * (1 - smooth((gone - 0.2f * rnd(i, 75)) / 0.4f)); if (s < 0.03f) continue; int q = i * 5 + R; float o = 1 + 0.06f * sin(t * 0.3f + i) + 0.10f * blow;
            at(0, GX[q], GY_[q], GZ[q], 0.030f * s); at(1, GX[q] * (1.02f + 0.05f * blow), GY_[q] - 0.13f * s, GZ[q] * (1.02f + 0.05f * blow), 0.024f * s); at(2, GX[q] * o, Math.max(0.03f, GY_[q] - 0.27f * s), GZ[q] * o, 0.006f); thread(m, 3, i % 7 == 0, 0, WHITE);
        }
        // the push at the moment it lies on: cold air rolls out low over the ground, no ring of light
        if (t > 12.5f && t < 22) { float u = (t - 12.5f) / 9.5f; for (int i = 0, n = m.some(18, 9); i < n; i++) { float a = i * 2.4f, r = 0.8f + 2.7f * ease(u * 1.3f) * (0.8f + 0.25f * rnd(i, 77)); puff(m, cos(a) * r, 0.18f + 0.35f * u * rnd(i, 78), sin(a) * r, 0.45f + 0.55f * u, i % 2 == 0 ? SNOW : ICE_, 0.72f * (1 - u)); } dust(m, 0, 0.5f, 0, 2.6f, 0.8f, 0.7f, u, 22, 33, 0.065f); }
        float calm = smooth((t - 15) / 4) * (1 - smooth((t - 39) / 3));
        if (calm > 0.02f) for (int i = 0, n = m.some(16, 6); i < n; i++) { float f = frac(t * 0.022f + rnd(i, 81)), a = i * 2.4f + t * 0.03f, r = 0.75f + 0.5f * rnd(i, 82); m.sprite(i % 3 == 0 ? SPARK : SOFT, i % 3 == 0, cos(a) * r, 1.9f - 1.7f * f, sin(a) * r, (i % 3 == 0 ? 0.17f : 0.075f) * sin(PI * f) * calm, i, i % 2 == 0 ? SNOW : 0xFFB9B4F2); }
        dust(m, 0, 0.6f, 0, 2.1f, 1.1f, 1.1f, (t - 40.5f) / 9.5f, 44, 36, 0.08f);
    }

    // ------------------------------------------------------------------ Skater's Figure
    /** How far they have glided: what lies on the ground is left behind by it. */
    private static float ran(float t) { float u = 1 - clamp((t - 6) / 11); return 9.2f * (1 - u * u); }
    private static final float LONG = 10.4f;
    /** The line of the glide: one long curve to their left and home again; drawn round where they are now. */
    private static float bend(float z) { return 0.95f * sin(PI * clamp(z / 9.2f)); }

    private static void skater(MagicMesh m, float t) {
        if (t >= 30) return;
        float run = ran(t), me = bend(run), spread = ease((t - 0.5f) / 5), lane = mix(1.3f * spread, LONG, smooth((t - 4.5f) / 8)), thaw = clamp((t - 19) / 10.5f);
        // the ice: a sheet with thickness and a broken edge; it runs ahead of the feet
        int n = 22;
        for (int pass = 0; pass < 3; pass++) {                                    // its top, and both its edges
            int cells = 0;
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n, z = -1.3f * spread + (lane + 1.3f * spread) * f, tip = (float) Math.sqrt(Math.max(0, 1 - (2 * f - 1) * (2 * f - 1) * (2 * f - 1) * (2 * f - 1))), melt = 1 - smooth((thaw - 0.5f * f) / 0.5f), wl = (0.98f + 0.20f * sin(z * 1.9f) + 0.10f * sin(z * 4.3f + 1)) * tip * spread * melt, wr = (0.98f + 0.20f * sin(z * 1.6f + 2.2f) + 0.10f * sin(z * 4.7f + 4)) * tip * spread * melt, c = bend(z) - me, y = 0.065f * melt, zz = z - run, v = z * 0.09f;
                float v0 = (68 + (i % 2) * 24) / 256f;
                if (pass == 0) { m.node(c - wl, y, zz, 154f / 256, v0, 0xFFA6B8F2); m.node(c - wl * 0.55f, y, zz, 162f / 256, v0, 0xFFC2D6FF); m.node(c + wr * 0.55f, y, zz, 174f / 256, v0, 0xFFC2D6FF); m.node(c + wr, y, zz, 182f / 256, v0, 0xFFA2B2F0); }
                else { float o = pass == 1 ? -wl : wr; m.node(c + o, y, zz, 156f / 256, v0, 0xFFD8DCFF); m.node(c + o * 1.07f, 0, zz, 180f / 256, v0, 0xFF8E88D8); }
            }
            m.net(KIT, false, pass == 0 ? 4 : 2);
            if (pass > 0) {                                                        // hoarfrost along the rim, uneven, and clear dark water under the middle
                for (int i = 0; i <= n; i++) { float f = i / (float) n, z = -1.3f * spread + (lane + 1.3f * spread) * f, q = 2 * f - 1, tip = (float) Math.sqrt(Math.max(0, 1 - q * q * q * q)), melt = 1 - smooth((thaw - 0.5f * f) / 0.5f), w = (0.98f + (pass == 1 ? 0.20f * sin(z * 1.9f) + 0.10f * sin(z * 4.3f + 1) : 0.20f * sin(z * 1.6f + 2.2f) + 0.10f * sin(z * 4.7f + 4))) * tip * spread * melt; m.point(bend(z) - me + (pass == 1 ? -w : w) * 0.88f, 0.072f, z - run, (0.20f + 0.09f * sin(z * 5.3f + pass)) * melt * spread, alpha(WHITE, 0.85f * melt)); }
                m.blade(SOFT, false, 0, 0.5f, 1, 0, 0);
                for (int i = 0; i <= n; i++) { float f = i / (float) n, z = -1.0f * spread + (lane + 0.7f * spread) * f, melt = 1 - smooth((thaw - 0.5f * f) / 0.5f); m.point(bend(z) - me + (pass == 1 ? -0.34f : 0.30f) + 0.16f * sin(z * 1.3f + pass * 2), 0.070f, z - run, (0.20f + 0.12f * sin(z * 2.3f + pass)) * sin(PI * f) * melt * spread, alpha(0xFF6C7FD8, 0.55f * melt)); }
                m.blade(SOFT, false, 0, 0.5f, 1, 0, 0);
            }
        }
        for (int i = 0; i < 9; i++) {                                             // it creaks: fine cracks shoot through it
            float g = clamp((t - 1.5f - 0.6f * i) / 1.6f), a = i * 2.4f, z = i < 4 ? 0.2f * i : 1.6f * (i - 3), l = (0.45f + 0.5f * rnd(i, 44)) * g; if (g <= 0 || thaw > 0.4f || z > lane) continue; float x = bend(z) - me, zz = z - run;
            for (int k = 0; k <= 3; k++) at(k, x + sin(a) * l * k / 3 + 0.05f * (k % 2), 0.075f, zz + cos(a) * l * k / 3 + 0.04f * (k % 2), 0.018f * (1 - k / 4f)); for (int k = 0; k <= 3; k++) m.point(X[k], Y[k], Z[k], W[k] * 1.6f, alpha(0xFF5A4CB4, 0.9f * (1 - thaw * 2.5f))); m.ribbon(SOFT, false, 0, 0.5f);
        }
        if (t < 6) { for (int i = 0; i < 8; i++) { float a = i * 0.785f + 0.3f, r = 0.4f + 0.8f * spread; puff(m, sin(a) * r, 0.12f, cos(a) * r, 0.35f, i % 2 == 0 ? SNOW : ICE_, 0.55f * (1 - spread) * smooth(t)); } }
        // two lines cut by the skates: the right foot's long stroke, the left one's that swings out and crosses it
        float cut = 1 - smooth((t - 20) / 8);
        for (int s = 0; s < 2; s++) {
            float to = Math.min(run, s == 0 ? 9.2f : 8.6f), from = s == 0 ? 0 : 1.2f; if (to <= from + 0.05f || cut < 0.03f) continue;
            for (int i = 0; i <= 20; i++) { float z = mix(from, to, i / 20f), x = bend(z) - me + (s == 0 ? -0.10f : 0.14f + 0.48f * sin((z - 1.2f) * PI / 3.7f)); at(i, x, 0.085f, z - run, (s == 0 ? 0.070f : 0.055f) * cut * smooth((i + 1) / 4f)); }
            for (int i = 0; i <= 20; i++) m.point(X[i], 0.078f, Z[i], W[i] * 3.0f, alpha(0xFF5A4CC4, 0.9f * cut)); m.blade(SOFT, false, 0, 0.5f, 1, 0, 0);
            for (int i = 0; i <= 20; i++) m.point(X[i], 0.090f, Z[i], W[i], 0xFFFFFFFF); m.blade(MOON, false, 2, 0, 1, 0, 0);
        }
        float speed = smooth((t - 6.5f) / 1.5f) * (1 - smooth((t - 14) / 3));
        if (speed > 0.02f) {                                                       // powder behind the edge, and frost that streams off the hem of the cloak
            for (int i = 0, k = m.some(16, 8); i < k; i++) { float f = frac(t * 0.17f + rnd(i, 46)), z = -0.2f - 2.6f * f, x = bend(run + z) - me + (rnd(i, 47) - 0.5f) * (0.2f + 0.9f * f); puff(m, x, 0.12f + 0.55f * f * (1.2f - f), z, 0.12f + 0.30f * f, i % 2 == 0 ? WHITE : 0xFFC9C6F8, 0.85f * speed * (1 - f)); }
            for (int s = -1; s <= 1; s += 2) { for (int i = 0; i <= 9; i++) { float f = i / 9f, z = -0.25f - 3.4f * f; m.point(bend(run + z) - me + s * (0.35f + 0.10f * sin(f * 7 - t * 0.6f)), 0.62f + 0.35f * f * s * 0.3f + 0.08f * sin(f * 9 + t * 0.5f), z, 0.16f * sin(PI * (0.08f + 0.86f * f)), alpha(s < 0 ? ICE_ : 0xFFD8D4FF, 0.80f * speed * (1 - f))); } m.ribbon(RIBBON, false, 1.4f, -t * 0.12f); }
        }
        // the stop: the edge turns across and throws up a fan of ice dust, ahead and to the side
        float u = (t - 14.6f) / 13;
        if (u > 0 && u < 1) {
            float g = ease(u * 1.9f), fall = u * u, on = 1 - smooth((u - 0.35f) / 0.65f), foot = 9.2f - run;
            for (int layer = 0; layer < 3; layer++) {
                float lean = 0.75f + 0.28f * layer, big = (4.3f - 0.75f * layer) * g;
                for (int i = 0; i <= 12; i++) { float a = -1.25f + 2.5f * i / 12f, sx = sin(a * 0.92f), cz = 0.35f + 0.65f * cos(a), h = (0.55f + 0.45f * cos(a * 1.1f)) * big * (0.86f + 0.14f * sin(i * 2.6f + layer)); for (int q = 0; q < 5; q++) { float f = q / 4f, o = f * big * lean * 0.75f; m.node(sx * (0.35f + o), Math.max(0.05f, 0.06f + h * f * (1.35f - 0.55f * f) * 0.72f - 1.1f * fall * f), foot + 0.15f + cz * (0.15f + o * 0.8f), i / 12f * 3 + 0.3f * layer, 0.9f * f - t * 0.045f, alpha(q == 0 ? WHITE : layer == 0 ? 0xFFA9B2F4 : q % 2 == 0 ? SNOW : PALE, on * (q == 0 ? 0.95f : q == 4 ? 0 : 0.86f - 0.12f * q))); } }
                m.net(FLAME, false, 5);
            }
            for (int i = 0, k = m.some(46, 18); i < k; i++) { float a = -1.3f + 2.6f * rnd(i, 51), v = 0.8f + 0.7f * rnd(i, 52), e = clamp(u * 1.25f), h = 0.1f + 3.4f * v * e * (0.9f + 0.4f * rnd(i, 53)) - 4.2f * e * e, r = 0.3f + 2.9f * v * ease(e * 0.9f); if (h < 0.03f) h = 0.03f; m.sprite(i % 4 == 0 ? SPARK : SOFT, i % 4 == 0, sin(a) * r, h, foot + 0.2f + (0.35f + 0.65f * cos(a)) * r * 0.8f, (i % 4 == 0 ? 0.22f : 0.14f) * (0.6f + 0.8f * rnd(i, 54)) * (1 - 0.8f * u), i, i % 3 == 1 ? 0xFFB9B4F2 : WHITE); }
        }
    }

    // ------------------------------------------------------------------ Warp and Weft
    private static final float CH = 4.7f, CA = 1.30f;
    private static final int WARPS = 17, WEFTS = 11;
    private static float torn, fallen, cx, cy, cz, cnx, cnz;
    /** A place on the standing cloth, u -1..1 along its bow, h 0..1 up, {@code out} blocks out of its face; behind the tear both halves lean apart, curl and sink. */
    private static void cloth(float u, float h, float out, int half, float t) {
        float a = u * CA, x = 4.0f * sin(a), z = 2.7f * cos(a) - 1.5f, y = h * CH, o = clamp((h - 1 + torn * 1.12f) / 0.75f), near = 1 - 0.55f * Math.abs(u); cnx = sin(a) * 0.68f; cnz = cos(a); float l = len(cnx, 0, cnz); cnx /= l; cnz /= l;
        float wave = 0.10f * sin(u * 7 + t * 0.20f) * h; out += wave; o = o * o * (3 - 2 * o);
        x += half * 1.35f * o * near; z += 1.5f * o * o * near * (half > 0 ? 1 : -0.8f); y -= 0.9f * o * o * near;
        float s = fallen * (0.55f + 0.45f * h); y *= 1 - s; z += (half > 0 ? 1.1f : -0.9f) * s * h; x += half * 0.7f * s * h;
        cx = x + cnx * out; cy = Math.max(0.04f, y); cz = 8 + z + cnz * out;
    }

    private static void warp(MagicMesh m, float t) {
        if (t >= 46) return;
        spot(m, 8);
        torn = t < 19 ? 0 : clamp((t - 19) / 5.5f); torn = torn * (0.4f + 0.6f * torn); fallen = smooth((t - 25) / 12); float left = 1 - smooth((t - 31) / 12), cold = smooth((t - 4) / 8) * left;
        if (cold > 0.02f) m.sign(SOFT, false, 0, 0.02f, 8, 0, 1, 0, 6.2f, 0, alpha(0xFF463C96, 0.50f * cold));
        // the pricks in the ground: three rows of points of light, one after another
        for (int i = 0; i < WARPS; i++) for (int r = 0; r < 3; r++) {
            float at = 0.4f + 0.22f * i + 0.9f * r, on = smooth((t - at) / 1.2f) * (1 - smooth((t - 12 - 0.1f * i) / 5)); if (on < 0.03f) continue; float u = -1 + 2f * i / (WARPS - 1); cloth(u, 0, (r - 1) * 0.95f, 1, 0);
            m.sprite(SPARK, true, cx, 0.10f, cz, (r == 1 ? 0.52f : 0.36f) * on * (1 + 0.8f * (1 - smooth((t - at) / 3))), 0.4f * i, r == 1 ? SNOW : ICE_); m.sprite(SOFT, false, cx, 0.05f, cz, 0.20f * on, 0, 0xFFD9D4FF);
        }
        // the warp: upright threads shoot up out of the pricks
        float body = 0.046f;
        for (int i = 0; i < WARPS; i++) {
            float g = ease((t - 5.2f - 2.6f * rnd(i, 61)) / 3.4f); if (g < 0.02f || left < 0.03f) continue; float u = -1 + 2f * i / (WARPS - 1), slack = (1 - smooth((t - 11) / 3)); int half = i < WARPS / 2 ? -1 : i > WARPS / 2 ? 1 : i % 2 == 0 ? 1 : -1;
            for (int k = 0; k <= 6; k++) { float h = g * 1.04f * k / 6; cloth(u, h, slack * 0.35f * sin(h * 5 + i * 1.7f + t * 0.5f) * h, half, t); at(k, cx, cy, cz, body * left); }
            thread(m, 7, false, -g * 2, WHITE); if (t < 13) shine(m, 7, 4, VIOLET, 0.5f * (1 - smooth((t - 10) / 3)));
            if (g < 1) m.sprite(SPARK, true, X[6], Y[6], Z[6], 0.55f, i, SNOW);
        }
        // the weft: threads run through from both sides, over and under; the tear cuts every one of them in the middle
        for (int j = 0; j < WEFTS; j++) {
            float g = clamp((t - 8.6f - 0.42f * j) / 2.6f); if (g <= 0 || left < 0.03f) continue; float h = (j + 0.7f) / (WEFTS + 0.4f); boolean flip = j % 2 == 1; float to = g * 2 - 1;
            boolean cut = h > 1 - torn * 1.12f;
            for (int half = -1; half <= 1; half += 2) {
                float a = flip ? (half < 0 ? 0 : 1) : (half < 0 ? -1 : 0), b = flip ? (half < 0 ? -1 : 0) : (half < 0 ? 0 : 1), end = flip ? -to : to;            // each half in the direction it runs
                if (flip ? end >= a : end <= a) continue; b = flip ? Math.max(b, end) : Math.min(b, end); int n = 12;
                for (int k = 0; k <= n; k++) { float u = mix(a, b, k / (float) n), over = 0.075f * cos((u + 1) * (WARPS - 1) / 2f * PI) * (flip ? -1 : 1), ragged = cut ? 0.10f * sin(j * 2.7f) : 0; if (cut && Math.abs(u) < 0.10f + ragged) { u = half * (0.10f + ragged) * (0.4f + 0.6f * Math.abs(u) / 0.2f); over += 0.25f * (0.1f + ragged - Math.abs(u)); } cloth(u, h, over, half, t); at(k, cx, cy, cz, body * left); }
                thread(m, n + 1, false, 0, WHITE);
                if (g < 1 && b == end) { cloth(end, h, 0, half, t); m.sprite(SPARK, true, cx, cy, cz, 0.60f, t * 0.3f, SNOW); m.light(cx, cy, cz, 0.45f, VIOLET, 0.7f); }
            }
        }
        // the cloth closes between them, from the ground up, and shines when it is whole
        float full = clamp((t - 11.2f) / 4.6f);
        if (full > 0 && left > 0.05f) for (int p = 0; p < 4; p++) {
            int half = p < 2 ? -1 : 1;
            for (int k = 0; k <= 8; k++) for (int i = 0; i <= 4; i++) { float h = k / 8f, u = -1 + (p + i / 4f) * 0.5f, there = clamp((full * 1.35f - h) / 0.35f) * (1 - smooth((t - 27 - 5 * rnd(k * 5 + i + 40 * p, 66)) / 8)); cloth(u, h, 0, half, t); m.node(cx, cy, cz, (24.5f + 63 * i / 4f) / 256, 1 - h * 0.62f, alpha(blend(0xFFB7B2F4, WHITE, 0.35f + 0.65f * h), there * 0.92f)); }
            m.net(KIT, false, 5);
        }
        float flash = 1 - Math.abs(t - 16) / 3.2f;
        if (flash > 0) for (int p = 0; p < 2; p++) { for (int i = 0; i <= 10; i++) { float u = -1 + 2 * i / 10f; for (int k = 0; k <= 1; k++) { cloth(u, k, p == 0 ? 0.12f : -0.12f, u < 0 ? -1 : 1, t); m.node(cx, cy, cz, 0.5f, 0.5f, alpha(k == 0 ? VIOLET : ICE_, 0.42f * flash)); } } m.net(SOFT, true, 2); }
        // the tear: a white line runs down, frayed ends and frost fly from it
        if (t > 18.6f && t < 27) {
            float h = 1 - Math.min(1, torn * 1.12f); cloth(0, h, 0.05f, 1, t); m.light(cx, cy, cz, 1.2f, ICE_, torn < 1 ? 0.9f : 0.9f * (1 - smooth((t - 24.5f) / 2))); if (torn < 1) m.sprite(SPARK, true, cx, cy, cz, 1.25f, 0.4f, WHITE);
            for (int i = 0; i < 12; i++) { float q = 1 - i / 12f, u = (torn * 1.12f - (1 - q)) * 2.6f; if (u <= 0 || u >= 1) continue; float a = i * 2.4f; for (int k = 0; k < 2; k++) { float s = k == 0 ? 1 : -1; m.streak(STREAK, false, s * 0.2f + s * 1.6f * u, q * CH - 0.8f * u * u, 9.2f + sin(a) * u, s * 0.5f, 0.12f * sin(a), 0.4f * sin(a), 0.05f, alpha(ICE_, 0), alpha(WHITE, 1 - u)); } }
        }
        for (int i = 0; i < 6; i++) dust(m, (i - 2.5f) * 1.25f, 0.5f, 8.2f + 0.8f * cos((i - 2.5f) * 0.6f), 0.9f, 3.0f - 2.2f * fallen, 1.8f, (t - 23 - 0.6f * (i % 3)) / 17, 11, 100 + i, 0.075f);
        m.hold(-1);
    }
}
