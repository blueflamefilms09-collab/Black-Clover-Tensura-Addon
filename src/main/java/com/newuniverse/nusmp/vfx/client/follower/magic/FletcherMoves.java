package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The seven newer attacks of the Void Fletcher (docs/owner/art/follower_rework/new_effects_4.md, section fletcher). Their solid things ({@link FletcherModels}) are modelled in Blender: docs/owner/art/follower_rework/void_fletcher/kit/make_kit.py.
 * The void is a dark liquid with a bright lip here ({@link #pour}), never smoke. {@link MagicMesh#SIGN_FLETCHER} is her one sigil (Event Horizon only). The poses are in void_fletcher/effects. Render thread only, nothing is allocated while drawing.
 */
final class FletcherMoves {
    private FletcherMoves() {}

    static final java.util.Set<String> MOVES = java.util.Set.of("event_horizon", "star_eater_arrow", "dark_star_arrow", "star_shot", "triple_constellation", "void_net", "singularity_arrow");
    private static final int WHITE = 0xFFFFFFFF, PALE = 0xFFF4EAFF, LILAC = 0xFFC79BFF, VIOLET = 0xFF8A4BEA, DEEP = 0xFF45209A, INK = 0xFF140A2E, GOLD = 0xFFFFC44A, AMBER = 0xFFF08A1C, CREAM = 0xFFFFF0C0;
    private static final float TAU = 6.2832f, PI = 3.1416f;
    private static final int KIT = KIT_FLETCHER;

    static boolean draw(String move, MagicMesh m, float t) {
        if (t <= 0) return MOVES.contains(move);                                 // every one grows from nothing
        switch (move) {
            case "event_horizon" -> horizon(m, t);
            case "star_eater_arrow" -> eater(m, t);
            case "dark_star_arrow" -> obelisk(m, t);
            case "star_shot" -> shot(m, t);
            case "triple_constellation" -> beasts(m, t);
            case "void_net" -> weaver(m, t);
            case "singularity_arrow" -> bottle(m, t);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ how a thing stands: its side, its up (the y of the model) and its front
    private static float sx, sy, sz, ux, uy, uz, fx, fy, fz;
    /** It looks along +z: first rolled, then its nose lifted, then turned to its left (+x). */
    private static void look(float yaw, float pitch, float roll) {
        float c = cos(pitch), s = sin(pitch), a = cos(yaw), b = sin(yaw), p = cos(roll), q = sin(roll);
        fx = b * c; fy = s; fz = a * c;
        float vx = -b * s, vy = c, vz = -a * s;
        sx = a * p + vx * q; sy = vy * q; sz = -b * p + vz * q;
        ux = vx * p - a * q; uy = vy * p; uz = vz * p + b * q;
    }
    /** Its y runs along d, its front lies as near to n as it can. */
    private static void along(float dx, float dy, float dz, float nx, float ny, float nz) {
        float l = Math.max(1e-5f, len(dx, dy, dz)); ux = dx / l; uy = dy / l; uz = dz / l;
        sx = uy * nz - uz * ny; sy = uz * nx - ux * nz; sz = ux * ny - uy * nx; l = Math.max(1e-5f, len(sx, sy, sz)); sx /= l; sy /= l; sz /= l;
        fx = sy * uz - sz * uy; fy = sz * ux - sx * uz; fz = sx * uy - sy * ux;
    }
    /** Turns it round its own side: the front goes towards its up. */
    private static void tip(float a) {
        float c = cos(a), s = sin(a), x = ux, y = uy, z = uz;
        ux = x * c - fx * s; uy = y * c - fy * s; uz = z * c - fz * s; fx = fx * c + x * s; fy = fy * c + y * s; fz = fz * c + z * s;
    }
    /** ... and round its own up. */
    private static void swing(float a) {
        float c = cos(a), s = sin(a), x = sx, y = sy, z = sz;
        sx = x * c - fx * s; sy = y * c - fy * s; sz = z * c - fz * s; fx = fx * c + x * s; fy = fy * c + y * s; fz = fz * c + z * s;
    }
    private static final float[] KEEP = new float[9];
    private static void keep() { KEEP[0] = sx; KEEP[1] = sy; KEEP[2] = sz; KEEP[3] = ux; KEEP[4] = uy; KEEP[5] = uz; KEEP[6] = fx; KEEP[7] = fy; KEEP[8] = fz; }
    private static void back() { sx = KEEP[0]; sy = KEEP[1]; sz = KEEP[2]; ux = KEEP[3]; uy = KEEP[4]; uz = KEEP[5]; fx = KEEP[6]; fy = KEEP[7]; fz = KEEP[8]; }
    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
    /** Past 1 and back again: something that arrives with weight. */
    private static float over(float x) { x = clamp(x); return 1 + 2.2f * (x - 1) * (x - 1) * (x - 1) + 1.2f * (x - 1) * (x - 1); }

    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float scale) { put(m, d, x, y, z, scale, -99, 99, 0, 0, 0); }
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float scale, float from, float to, float hot, int light, float gone) { Props.thing(m, KIT, d, x, y, z, ux, uy, uz, sx, sy, sz, scale, from, to, 1, hot, light, gone); }
    /** Squeezed: {@code wide} along its side, {@code high} along its up. */
    private static void squeeze(MagicMesh m, Props.Model d, float x, float y, float z, float wide, float high, float hot, int light, float gone) { Props.thing(m, KIT, d, x, y, z, ux * high, uy * high, uz * high, sx * wide, sy * wide, sz * wide, 1, -99, 99, 1, hot, light, gone); }

    // ------------------------------------------------------------------ the void, a dark liquid: bands and bodies painted with a cell of the sheet
    private static final int KNOTS = 200;
    private static final float[] X = new float[KNOTS], Y = new float[KNOTS], Z = new float[KNOTS], H = new float[KNOTS];
    private static final int[] C = new int[KNOTS];
    private static int n;
    private static void at(float x, float y, float z, float half, int argb) { if (n < KNOTS) { X[n] = x; Y[n] = y; Z[n] = z; H[n] = half; C[n++] = argb; } }
    /** The points given become a firm band that is turned to you, the cell's u along it from u0 to u1 and its height across it (v0 at the left edge). "flow" runs on past its end. */
    private static void band(MagicMesh m, float cx, float cy, float cw, float ch, float u0, float u1) {
        int k = n; n = 0; if (k < 2) return;
        for (int i = 0; i < k; i++) {
            int a = Math.max(0, i - 1), b = Math.min(k - 1, i + 1);
            float dx = X[b] - X[a], dy = Y[b] - Y[a], dz = Z[b] - Z[a], vx = m.eye(0) - X[i], vy = m.eye(1) - Y[i], vz = m.eye(2) - Z[i], x = dy * vz - dz * vy, y = dz * vx - dx * vz, z = dx * vy - dy * vx, l = H[i] / Math.max(1e-5f, len(x, y, z)), u = (cx + mix(u0, u1, i / (k - 1f)) * cw) / 256f;
            m.node(X[i] - x * l, Y[i] - y * l, Z[i] - z * l, u, (cy + 0.3f) / 256f, C[i]); m.node(X[i] + x * l, Y[i] + y * l, Z[i] + z * l, u, (cy + ch - 0.3f) / 256f, C[i]);
        }
        m.net(KIT, false, 2);
    }
    /** The same with the liquid of the void: lip on one side, depth on the other; it runs by {@code scroll}. */
    private static void pour(MagicMesh m, float u, float scroll) { band(m, 0, 0, 256, 48, scroll, scroll + u); }
    /** The rings given (x = how far along, h = radius) turned round an axis; the cell goes {@code round} times round it, folded so that no seam shows, and its height runs along it. */
    private static void turned(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, int sides, float cx, float cy, float cw, float ch, float round, float scroll, float lean) {
        int k = n; n = 0; along(dx, dy, dz, 0, Math.abs(dy) > 0.9f ? 0 : 1, Math.abs(dy) > 0.9f ? 1 : 0); int s = m.some(sides, Math.max(6, sides / 2));
        for (int i = 0; i < k; i++) for (int j = 0; j <= s; j++) {
            float a = TAU * j / s, w = 1 + wavy * i / k * (sin(a * 5 + wavy * 9) + 0.6f * sin(a * 8 + 2)), c = cos(a) * H[i], d = sin(a) * H[i], u = cw > 200 ? round * j / s + scroll + lean * i : 1 - Math.abs(frac(round * j / s * 0.5f + scroll * 0.5f) * 2 - 1);
            m.node(x + ux * X[i] * w + sx * c + fx * d, y + uy * X[i] * w + sy * c + fy * d, z + uz * X[i] * w + sz * c + fz * d, (cx + 0.3f + u * (cw - (cw > 200 ? 0 : 0.6f))) / 256f, (cy + 0.3f + (ch - 0.6f) * Y[i]) / 256f, C[i]);
        }
        m.net(KIT, false, s + 1); wavy = 0;
    }
    /** Tongues on the next {@link #turned} body: how much its height differs round it. */
    private static float wavy;
    private static void ring(float along, float radius, float v, int argb) { at(along, v, 0, radius, argb); }

    // ------------------------------------------------------------------ light that keeps its colour by day: a body first, the light on top
    private static void lamp(MagicMesh m, float x, float y, float z, float r, int argb, float on) {
        if (on <= 0.02f || r <= 0.01f) return;
        m.sprite(SOFT, false, x, y, z, r * 1.5f, 0, alpha(argb, 0.6f * on)); m.sprite(SOFT, true, x, y, z, r * 1.5f, 0, alpha(argb, 0.5f * on)); m.sprite(SOFT, true, x, y, z, r * 0.55f, 0, alpha(blend(argb, WHITE, 0.7f), 0.8f * on));
    }
    /** A ray of light with a saturated body, thick in the middle, pointed at both ends. */
    private static void beam(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, int body, int heart, float on) {
        if (on <= 0.02f) return;
        for (int k = 0; k < 2; k++) { for (int i = 0; i <= 3; i++) { float f = i / 3f; m.point(x + dx * f, y + dy * f, z + dz * f, half * (k == 0 ? 1 : 0.45f) * (i == 0 ? 0.45f : i == 1 ? 1 : i == 2 ? 0.62f : 0.03f), alpha(k == 0 ? body : heart, on * (1 - 0.35f * f))); } m.ribbon(SOFT, false, 0, 0.5f); }
    }
    /** Where the nock is while the string is drawn {@code f} of the way (level shot; fletch.py prints it). */
    private static float nockX(float f) { return f < 0.5f ? 0.267f - 0.018f * f : mix(0.258f, 0.455f, smooth(f * 2 - 1)); }
    private static float nockZ(float f) { return f < 0.5f ? mix(0.311f, 0.253f, f * 2) : mix(0.253f, -0.019f, f * 2 - 1); }

    // ================================================================== Event Horizon: a sewn-up eye opens, everything runs into its pupil, it blinks once and is sewn up again
    private static final float EZ = 8f, EY = 4.75f;
    private static void horizon(MagicMesh m, float t) {
        // her sigil writes itself in the sky behind her, turned to whoever looks
        float drawn = clamp((t - 2) / 27), broken = clamp((t - 31) / 9);
        if (broken < 1) {
            float x = 0, y = 4.9f, z = -2.6f, vx = m.eye(0) - x, vz = m.eye(2) - z, l = Math.max(0.1f, len(vx, 0, vz)); vx /= l; vz /= l; float dark = smooth(drawn * 3) * (1 - broken), beat = 0.9f + 0.1f * sin(t * 0.4f);
            m.sprite(SOFT, false, x - vx * 0.5f, y, z - vz * 0.5f, 5.2f, 0, alpha(DEEP, 0.75f * dark)); m.sprite(SOFT, false, x - vx * 0.4f, y, z - vz * 0.4f, 4.3f, 0, alpha(INK, dark)); m.sprite(SOFT, false, x - vx * 0.4f, y, z - vz * 0.4f, 3.6f, 0, alpha(INK, dark));
            m.sigil(SIGN_FLETCHER, x, y, z, vx, 0, vz, 2.9f, 2.05f + 0.12f * (1 - drawn), 0.12f, drawn, broken, alpha(LILAC, beat), alpha(0xFFFFE2A0, beat));
        }
        m.hold(EZ);
        float ex = m.eye(0), ey = m.eye(1) - EY, ez = m.eye(2) - EZ, flat = Math.max(0.5f, len(ex, 0, ez)), yaw = (float) Math.atan2(ex, ez), pitch = 0.6f * (float) Math.atan(ey / flat);
        float wide = ease((t - 4) / 9), high = smooth((t - 9) / 11), fold = clamp((t - 83) / 7), gone = smooth((t - 89) / 6); wide *= 1 - gone; high = mix(0.045f, 1, high) * (1 - 0.955f * smooth(fold));
        float peek = 0.10f * span(t, 28, 29.5f, 31, 32.5f), open = t < 33 ? peek : t < 62 ? over((t - 33) / 5f) * (0.97f + 0.03f * sin(t * 0.7f)) : 1 - ease((t - 62) / 3.2f), pull = smooth((t - 33) / 3) * (1 - smooth((t - 60) / 4)), shake = 0.05f * (span(t, 28, 30, 33, 35) + span(t, 64, 65, 67, 71)) * sin(t * 4.3f);
        float cy = EY + 0.12f * sin(t * 0.11f) - 0.25f * span(t, 64, 65.5f, 67, 76) + shake;
        look(yaw, pitch, 0); keep(); float qx = fx, qy = fy, qz = fz;
        if (wide > 0.02f) {
            // what stands behind it: a wide dark night so that it stands out from the sky
            m.sprite(SOFT, false, -qx * 3.4f, cy - qy * 3.4f, EZ - qz * 3.4f, 8.2f * wide * mix(0.3f, 1, high), 0, alpha(DEEP, 0.70f * wide * (0.5f + 0.5f * open)));
            float squash = span(t, 63, 65, 65.5f, 71), hw = wide * (1 + 0.05f * squash), hh = high * Math.min(1, wide * 1.4f) * (1 - 0.16f * squash), born = 0.55f * (1 - smooth((t - 8) / 12)) + 0.8f * smooth((t - 80) / 8);
            squeeze(m, FletcherModels.HOOD, 0, cy, EZ, hw, hh, born, GOLD, 0);
            if (open > 0.02f) {
                squeeze(m, FletcherModels.IRIS, 0, cy, EZ, hw, hh, 0.25f * span(t, 34, 36, 37, 42), LILAC, 0);
                float r = 1.92f; m.orb(MOON, false, qx * 1.0f, cy + qy * 1.0f, EZ + qz * 1.0f, r, 0, 0xFF020104, EVEN, 16);
                corona(m, t, qx * 2.75f, cy + qy * 2.75f, EZ + qz * 2.75f, qx, qy, qz, open);
            }
            tip(1.24f * open); squeeze(m, FletcherModels.LIDUP, 0, cy, EZ, hw, hh, born, GOLD, 0); back();
            tip(-0.24f * open); squeeze(m, FletcherModels.LIDDOWN, 0, cy, EZ, hw, hh, born, GOLD, 0); back();
        }
        stitches(m, t, cy, wide * (1 - fold));
        needle(m, t, cy, wide);
        if (pull > 0.01f) torn(m, t, cy, pull, qx, qy, qz);
        clods(m, t, cy, qx, qy, qz);
        // it opens: a ring of lilac light bursts from the pupil, rays through the lashes
        float hit = clamp((t - 34.5f) / 9);
        if (hit > 0 && hit < 1) {
            float on = (1 - hit) * (1 - hit), r = 2 + 6.5f * ease(hit);
            for (int i = 0; i < 14; i++) { float a = TAU * (i + 0.5f * rnd(i, 3)) / 14, c = cos(a), s = sin(a), l = (2.6f + 2.4f * rnd(i, 5)) * ease(hit * 1.6f + 0.2f), px = KEEP[0] * c + KEEP[3] * s, py = KEEP[1] * c + KEEP[4] * s, pz = KEEP[2] * c + KEEP[5] * s, b = 1.9f + r * 0.35f; beam(m, qx * 3 + px * b, cy + qy * 3 + py * b * 0.8f, EZ + qz * 3 + pz * b, px * l, py * l, pz * l, 0.62f * on, i % 3 == 0 ? AMBER : VIOLET, i % 3 == 0 ? CREAM : LILAC, on * 1.2f); }
        }
        // it blinks: what it holds is crushed, a wave of night with a bright lip runs out from the shut seam
        float crush = clamp((t - 64) / 13);
        if (crush > 0 && crush < 1) {
            float on = 1 - crush * crush;
            int k = m.some(20, 10); for (int i = 0; i < k; i++) {            // thrown out of the shut seam: strands of the void and of light
                float s = 1.72f * (i + 0.5f) / k - 0.86f, c = cos(s * 1.5708f), th = -0.506f * c, x = sin(s * 1.5708f) * 5.4f, y = 3.1f * c * sin(th), z = 3.1f * c * cos(th), dx = s * 1.3f + 0.5f * (rnd(i, 61) - 0.5f), dy = (i % 2 == 0 ? 0.75f : -0.42f) * (0.6f + 0.7f * rnd(i, 63)), dz = 0.75f * c, near = 6.5f * ease(crush * 1.25f - 0.12f), far = 7.5f * ease(crush * 1.5f), w = (i % 3 == 0 ? 0.42f : 0.26f) * (1 - crush * crush);
                for (int q = 0; q < (i % 3 == 0 ? 1 : 2); q++) {
                    for (int j = 0; j <= 5; j++) { float f = j / 5f, l = mix(near, far, f), X = x + dx * l, Y = y + dy * l, Z = z + dz * l, h = w * (0.1f + 0.9f * sin(PI * Math.min(1, f * 0.92f + 0.08f))); float wx = KEEP[0] * X + KEEP[3] * Y + qx * Z, wy = Math.max(0.1f, cy + KEEP[1] * X + KEEP[4] * Y + qy * Z), wz = EZ + KEEP[2] * X + KEEP[5] * Y + qz * Z; if (i % 3 == 0) at(wx, wy, wz, h, WHITE); else m.point(wx, wy, wz, h * (q == 0 ? 1 : 0.45f), alpha(q == 0 ? VIOLET : LILAC, on)); }
                    if (i % 3 == 0) pour(m, 0.3f, i * 0.2f); else m.ribbon(SOFT, false, 0, 0.5f);
                }
            }
        }
        if (gone > 0 && t < 96) { float on = span(t, 89, 92, 92, 96); m.sprite(SPARK, false, 0, cy, EZ, 1.5f * on, 0.3f, alpha(VIOLET, on)); m.sprite(SPARK, true, 0, cy, EZ, 1.2f * on, 0.3f, alpha(PALE, on)); }
        m.hold(-1);
    }
    private static float new4(int i, float a, float b, float c, float d) { return i == 0 ? a : i == 1 ? b : i == 2 ? c : d; }

    /** The iris burns: a thin ring of fire round the black, a saturated body with light on it. */
    private static void corona(MagicMesh m, float t, float x, float y, float z, float nx, float ny, float nz, float open) {
        float on = clamp(open * 1.6f - 0.4f), flare = 1 + 0.35f * span(t, 33, 36, 37, 46) + 0.04f * sin(t * 0.9f);
        for (int k = 0; k < 2; k++) {
            m.ring(0, 1.70f, alpha(k == 0 ? VIOLET : PALE, on)); m.ring(0.05f, 1.70f + (k == 0 ? 0.30f : 0.16f) * flare, alpha(k == 0 ? VIOLET : LILAC, on)); m.ring(0, 1.70f + (k == 0 ? 0.62f : 0.40f) * flare, alpha(k == 0 ? DEEP : VIOLET, 0.05f * on));
            m.turned(k == 0 ? SOFT : FLAME, k == 1, x, y, z, nx, ny, nz, 22, k == 0 ? 0 : 7, k == 0 ? 0 : 0.7f, k == 0 ? 0.5f : -t * 0.05f, t * 0.01f, 0.05f, EVEN);
        }
    }

    /** Everything runs towards the pupil: long bent strands of dark liquid and of light, round the eye and in over its lids; they end at the burning rim, never before the black. */
    private static void torn(MagicMesh m, float t, float cy, float pull, float qx, float qy, float qz) {
        int strands = m.some(26, 12);
        for (int i = 0; i < strands; i++) {
            boolean dark = i % 3 == 0; float speed = 1 / (13f + 6 * rnd(i, 7)), life = (t - 33) * speed + 0.2f + rnd(i, 9) * 0.55f; int turn = (int) life; life -= turn;
            float a = TAU * i / strands * 1.0f + 0.5f * rnd(i + 31 * turn, 13), far = 6.6f + 2.2f * rnd(i + 31 * turn, 15), head = clamp(life * 1.95f), tail = clamp(life * 1.95f - 0.88f), w = dark ? 0.46f : 0.24f; if (head <= tail + 0.02f) continue;
            for (int k = 0; k < (dark ? 1 : 2); k++) {
                for (int j = 0; j <= 8; j++) {
                    float f = mix(tail, head, j / 8f), g = f * f * (1.7f - 0.7f * f), r = mix(far, 1.86f, g), b = a + 1.5f * g, c = cos(b) * r * 1.08f, s = sin(b) * r * (sin(b) < 0 ? 0.56f + 0.3f * g : 0.88f), d = mix(0.4f, 3.15f, smooth(f * 1.5f)), e = sin(PI * j / 8f), half = w * (0.12f + 0.88f * e) * (1 - 0.55f * g);
                    float x = KEEP[0] * c + KEEP[3] * s + qx * d, y = Math.max(0.1f, cy + KEEP[1] * c + KEEP[4] * s + qy * d), z = EZ + KEEP[2] * c + KEEP[5] * s + qz * d;
                    if (dark) at(x, y, z, half, alpha(WHITE, pull)); else m.point(x, y, z, half * (k == 0 ? 1 : 0.5f), alpha(k == 0 ? blend(DEEP, VIOLET, f) : LILAC, pull * (0.25f + 0.75f * e)));
                }
                if (dark) pour(m, 0.4f, i * 0.23f - t * 0.03f); else m.ribbon(SOFT, false, 0, 0.5f);
            }
        }
    }

    private static void stitches(MagicMesh m, float t, float cy, float wide) {
        for (int i = 0; i < 7; i++) {
            float s = -0.66f + 0.22f * i, c = cos(s * 1.5708f), off = clamp((t - 29 - Math.abs(i - 3) * 0.9f) / 10), sewn = clamp((t - 70 - i * 1.9f) / 2.2f), on = t < 60 ? smooth((t - 14 - i * 0.8f) / 4) : sewn > 0 ? over(sewn) : 0;
            if (on <= 0.02f || t < 60 && off >= 1 || wide < 0.1f) continue;
            back(); float x = sin(s * 1.5708f) * 5.4f * wide, th = -0.506f * c, y = 3.1f * c * sin(th), z = 3.1f * c * cos(th), fly = t < 60 ? ease(off) : 0;
            float px = sx * x + ux * y + fx * (z + 1.8f * fly), py = sy * x + uy * y + fy * (z + 1.8f * fly) + fly * (0.9f - 2.4f * off) * 1.6f, pz = sz * x + uz * y + fz * (z + 1.8f * fly);
            if (off > 0 && t < 60) { tip(off * 5 * (i % 2 * 2 - 1)); swing(off * 3); }
            put(m, FletcherModels.STITCH, px, cy + py, EZ + pz, 1.25f * on * (1 - off * off * (t < 60 ? 1 : 0)));
        }
        back();
    }

    /** The needle: her arrow. It flies up to the seam and cuts the stitches; at the end it sews them again, a gold thread behind it. */
    private static final float[] NX = {0.224f, 0.311f, 0.460f}, NY = {1.561f, 1.514f, 1.412f}, NZ = {0.272f, 0.166f, -0.085f};
    private static void needle(MagicMesh m, float t, float cy, float wide) {
        if (t < 30) {
            float f = smooth((t - 9) / 11), k = f < 0.5f ? f * 2 : f * 2 - 1; int i = f < 0.5f ? 0 : 1; float x = mix(NX[i], NX[i + 1], k), y = mix(NY[i], NY[i + 1], k), z = mix(NZ[i], NZ[i + 1], k), up = 0.384f, on = smooth((t - 6) / 3);
            if (t <= 23) { m.hold(-1); along(0, sin(up), cos(up), 0, 1, 0); put(m, FletcherModels.SHAFT, x, y, z, 0.62f * on); put(m, FletcherModels.NEEDLE, x, y + 0.66f * sin(up), z + 0.66f * cos(up), 0.42f * on, -99, 99, 0.3f * span(t, 12, 20, 22, 23), GOLD, 0); lamp(m, x, y + 1.45f * sin(up), z + 1.45f * cos(up), 0.30f * smooth((t - 12) / 9), GOLD, 1); m.hold(EZ); return; }
            float g = (t - 23) / 7, gx = mix(0.46f, fx * 3, g), gy = mix(1.9f, cy - 0.8f, g) + 1.3f * g * (1 - g), gz = mix(0.9f, EZ + fz * 3, g);
            m.hold(gz); along(gx - 0.46f + 0.001f, 0.42f - 0.9f * (g - 0.3f), 1, 0, 1, 0); put(m, FletcherModels.NEEDLE, gx - ux, gy - uy, gz - uz, 0.9f);
            for (int j = 0; j <= 6; j++) { float q = j / 6f, s = 3.4f * (1 - q); at(gx - ux * (s + 1), gy - uy * (s + 1) + 0.10f * sin(q * 9 + t), gz - uz * (s + 1), 0.10f * (0.2f + 0.8f * q), alpha(WHITE, clamp(q * 3))); }
            band(m, 0, 240, 96, 16, 0, 1); lamp(m, gx, gy, gz, 0.6f, GOLD, 1); m.hold(EZ); back(); return;
        }
        float g = clamp((t - 69) / 15); if (g <= 0 || g >= 1) return;                // in and out through both lids, from corner to corner
        float on = smooth(g * 12) * smooth((1 - g) * 12), lx = 0, ly = 0, lz = 0, hx = 0, hy = 0, hz = 0; int N = 22;
        for (int j = 0; j <= N; j++) {
            float q = g * j / N, s = -0.86f + 1.72f * q, c = cos(s * 1.5708f), x = sin(s * 1.5708f) * 5.4f * wide, th = -0.506f * c, y = 3.05f * c * sin(th) + 0.42f * sin(q * TAU * 7.2f), z = 3.05f * c * cos(th) + 0.30f + 0.18f * cos(q * TAU * 7.2f) + 1.2f * smooth((j - N + 3) / 3f) * 0.3f;
            lx = hx; ly = hy; lz = hz; hx = sx * x + ux * y + fx * z; hy = cy + sy * x + uy * y + fy * z; hz = EZ + sz * x + uz * y + fz * z; at(hx, hy, hz, 0.075f, alpha(WHITE, on));
        }
        band(m, 0, 240, 96, 16, 0, 2.99f * 0.33f); along(hx - lx, hy - ly, hz - lz, 0.2f, 1, 0.3f); put(m, FletcherModels.NEEDLE, hx, hy, hz, 0.8f * on); lamp(m, hx + ux * 0.8f, hy + uy * 0.8f, hz + uz * 0.8f, 0.45f, GOLD, on); back();
    }

    /** The meadow is pulled up in clods; they turn, shrink and are gone in the black. At the blink those still on their way are thrown out. */
    private static void clods(MagicMesh m, float t, float cy, float qx, float qy, float qz) {
        int k = m.some(15, 8);
        for (int i = 0; i < k; i++) {
            float a = TAU * i / k * 2.4f + rnd(i, 21), r0 = 4.2f + 3.6f * rnd(i, 23), t0 = 34 + 19 * rnd(i, 25), g = (t - t0) / (9 + 4 * rnd(i, 27)); if (g <= 0) continue;
            float stop = clamp((63.5f - t0) / (9 + 4 * rnd(i, 27))), out = clamp((t - 64.5f) / 10); boolean thrown = t > 63.5f && stop < 1; if (thrown) g = stop; if (g >= 1 || out >= 1) continue;
            float f = g * g * (1.3f - 0.3f * g), r = r0 * (1 - f), b = a + 0.9f * f, x = mix(cos(b) * r, qx * 2.9f, f * f), y = mix(-0.25f, cy + qy * 2.9f, smooth(f * 1.15f)) + 0.5f * smooth(g * 3), z = mix(sin(b) * r, qz * 2.9f, f * f), s = (0.8f + 0.75f * rnd(i, 29)) * smooth(g * 5) * (1 - smooth((f - 0.35f) / 0.4f));
            if (thrown) { float e = ease(out); x += cos(a) * 5 * e; z += sin(a) * 5 * e; y = Math.max(0.1f, y + 2.2f * e - 6.5f * out * out); s *= 1 - out * out * out; }
            look(a + g * 3.5f + out * 2, g * 3 + i, 0.6f + g * 2); put(m, i % 2 == 0 ? FletcherModels.CLOD0 : FletcherModels.CLOD1, x, y, EZ + z, s, -99, 99, 0.35f * f, 0xFF6A40C0, 0);
        }
        back();
    }

    // ================================================================== Star-Eater Arrow: a dragonfish out of the deep sky lies on the string, a small sun before its mouth; it snaps it and burns from inside all the way down the lane
    private static final float LOOSE = 32f, END = 40f;
    private static void eater(MagicMesh m, float t) {
        float f = smooth((t - 10) / 18), go = clamp((t - LOOSE) / (END - LOOSE)), run = go * (0.55f + 0.45f * go) * (1.0f), size = mix(0.76f, 1.34f, smooth((t - LOOSE) / 4)), body = 8.5f * size, x = mix(nockX(f), 0, smooth((t - LOOSE) / 4)), y = 1.443f + 1.5f * smooth((t - LOOSE) / 7), z = t < LOOSE ? nockZ(f) : mix(-0.02f, 24.0f - body, run);
        float knit = smooth((t - 3) / 14) * 5.4f, burst = clamp((t - END - 1) / 5), out = clamp((t - END - 26) / 17), tremble = t > 24 && t < LOOSE ? 0.018f * sin(t * 3.3f) : 0;
        if (out >= 1 && t > 88) return;
        y += tremble; float mid = Math.max(0, z + body * 0.5f); m.hold(mid);
        float bite = smooth((t - 30.4f) / 1.5f), gape = 0.16f + 0.75f * smooth((t - 19) / 9) * (1 - bite) + (t > END ? 0.95f * ease(burst) : 0.05f * sin(t * 1.4f)), nod = t < LOOSE ? 0.05f * sin(t * 0.35f) + 0.20f * smooth((t - 19) / 9) * (1 - bite) : 0.30f * ease(burst);
        float glow = bite * (t < END ? 1 : 1 + 0.4f * span(t, END, END + 3, END + 8, END + 16)) * (1 - smooth((t - 58) / 14)), hot = 0;
        along(0, 0, 1, 0, 1, 0); keep();
        lance(m, t, x, y, z, size, glow);
        belly(m, t, x, y, z, size, glow, burst);
        // spine, ribs, fins: knitted out of the night from the string forward, burnt away from the head at the end
        float gone = smooth(out), edge = t < 20 ? 0.8f : 0;
        if (gone < 1) {
            put(m, FletcherModels.SPINE, x, y, z, size, -1, knit, 0.7f * (1 - smooth((t - 12) / 9)) + 0.15f * glow, VIOLET, gone);
            for (int k = 0; k < 4; k++) { float on = over((t - 6 - k) / 6); back(); if (k % 2 == 0) { swing(k * 1.5708f + 0.0f); } else swing(k * 1.5708f); if (t > 5 + k) put(m, FletcherModels.FIN, x, y, z + 0.1f * size, size * (k % 2 == 0 ? 0.95f : 0.62f) * on * mix(0.40f, 1.1f, smooth((t - LOOSE) / 5)), -99, 99, 0.6f * (1 - on), VIOLET, gone); }
            for (int i = 0; i < 8; i++) {
                float at = 1.62f + 0.47f * i, on = over((knit - at + 0.25f) * 1.5f), big = (0.50f + 0.66f * sin(0.45f + i * 0.30f)) * on, spread = 0.95f * ease(burst * 1.2f - 0.02f * i) + 0.06f * sin(t * 0.5f + i) + (t < LOOSE ? 0 : 0.10f * (1 - burst)); if (on <= 0.02f) continue;
for (int s = 0; s < 2; s++) { back(); if (s == 1) { sx = -sx; sy = -sy; sz = -sz; ux = -ux; uy = -uy; uz = -uz; } swing(-spread); put(m, FletcherModels.RIB, x, y + 0.02f * at * size, z + at * size, size * big, -99, 99, 0.35f * glow * (0.6f + 0.4f * sin(t * 0.8f - i)), GOLD, gone); }
            }
        }
        float head = over((t - 13) / 8), hz = z + 5.25f * size, hy = y + 0.10f * size;
        if (head > 0.02f && gone < 1) {
            float hs = size * 0.98f * head; back(); tip(-nod); keep2();
            put(m, FletcherModels.SKULL, x, hy, hz, hs, -99, 99, 0.6f * (1 - smooth((t - 15) / 8)) + 0.12f * glow, VIOLET, gone);
            back(); tip(gape * 0.9f); put(m, FletcherModels.JAW, x, hy - 0.10f * hs, hz + 0.05f * hs, hs, -99, 99, 0.6f * (1 - smooth((t - 15) / 8)) + 0.12f * glow, VIOLET, gone);
            // the lure: a rod from its brow with a claw that holds the sun; at the bite it bends down into the mouth
            float rise = over((t - 17) / 6), curl = bite; back3(); tip(1.0f * curl - 1.1f * (1 - rise)); float lx = ux * 1.0f * hs, bx = x + bu(0, 1.0f, 0.62f) * hs, by = hy + bu(1, 1.0f, 0.62f) * hs, bz = hz + bu(2, 1.0f, 0.62f) * hs;
            if (rise > 0.02f) put(m, FletcherModels.LURE, bx, by, bz, hs * rise * (1 - 0.35f * curl), -99, 99, 0, 0, gone);
            float sun = over((t - 20) / 6), eaten = smooth((t - 30.6f) / 1.4f), px = bx + (ux * 3.36f + fx * 0.06f) * hs * rise, py = by + (uy * 3.36f + fy * 0.06f) * hs * rise, pz = bz + (uz * 3.36f + fz * 0.06f) * hs * rise;
            px = mix(px, x, eaten); py = mix(py, hy - 0.05f, eaten); pz = mix(pz, hz + 0.9f * hs, eaten);
            if (sun > 0.02f && t < LOOSE + 1) sun(m, t, px, py, pz, (0.40f + 0.02f * sin(t * 0.9f)) * sun * (1 - 0.35f * eaten), 1);
            // light between the teeth and out of the eyes
            if (glow > 0.02f) { lamp(m, x, hy + 0.05f, hz + 1.5f * hs, (0.9f + 0.9f * ease(burst)) * size, AMBER, 0.85f * glow * (1 - gone)); }
        }
        // the bite: a clap of light
        float clap = clamp((t - 31.3f) / 4); if (clap > 0 && clap < 1) for (int i = 0; i < 9; i++) { float a = TAU * i / 9 + 0.2f, l = (2.5f + 1.2f * (i % 2)) * ease(clap * 1.4f); beam(m, x, hy, hz + 1.9f * size, cos(a) * l, sin(a) * l, (0.7f + 0.3f * (i % 3)) * l, 0.46f * (1 - clap), i % 3 == 0 ? VIOLET : AMBER, i % 3 == 0 ? LILAC : CREAM, 1 - clap * clap); }
        bursting(m, t, x, y, z, size, burst);
        m.hold(-1);
    }
    private static final float[] KEPT = new float[9];
    private static void keep2() { KEPT[0] = sx; KEPT[1] = sy; KEPT[2] = sz; KEPT[3] = ux; KEPT[4] = uy; KEPT[5] = uz; KEPT[6] = fx; KEPT[7] = fy; KEPT[8] = fz; }
    private static void back3() { sx = KEPT[0]; sy = KEPT[1]; sz = KEPT[2]; ux = KEPT[3]; uy = KEPT[4]; uz = KEPT[5]; fx = KEPT[6]; fy = KEPT[7]; fz = KEPT[8]; }
    /** A place on the skull: {@code f} forward, {@code b} towards its back. */
    private static float bu(int axis, float f, float b) { return KEPT[3 + axis] * f + KEPT[6 + axis] * b; }

    private static void sun(MagicMesh m, float t, float x, float y, float z, float r, float on) {
        m.sprite(SOFT, false, x, y, z, r * 3.6f, 0, alpha(AMBER, 0.80f * on)); m.sprite(SOFT, true, x, y, z, r * 4.2f, 0, alpha(GOLD, 0.6f * on)); keep3();
        look((float) Math.atan2(m.eye(0) - x, m.eye(2) - z), 0, t * 0.03f);        // its tongues of fire stand round it like the petals of a sunflower, turned to you
        for (int i = 0; i < 12; i++) { float a = TAU * i / 12, l = r * (i % 2 == 0 ? 1.75f : 1.15f) * (1 + 0.14f * sin(t * 0.7f + i * 2.3f)), c = cos(a), s = sin(a), dx = sx * c + ux * s, dy = sy * c + uy * s, dz = sz * c + uz * s; beam(m, x + dx * r * 0.7f, y + dy * r * 0.7f, z + dz * r * 0.7f, dx * l, dy * l, dz * l, r * 0.42f, i % 2 == 0 ? AMBER : GOLD, CREAM, on); }
        look(t * 0.12f, 0.3f, t * 0.05f); put(m, FletcherModels.SUN, x, y, z, r, -99, 99, 0.25f, CREAM, 0); back4();
    }
    private static final float[] KEPT2 = new float[9];
    private static void keep3() { KEPT2[0] = sx; KEPT2[1] = sy; KEPT2[2] = sz; KEPT2[3] = ux; KEPT2[4] = uy; KEPT2[5] = uz; KEPT2[6] = fx; KEPT2[7] = fy; KEPT2[8] = fz; }
    private static void back4() { sx = KEPT2[0]; sy = KEPT2[1]; sz = KEPT2[2]; ux = KEPT2[3]; uy = KEPT2[4]; uz = KEPT2[5]; fx = KEPT2[6]; fy = KEPT2[7]; fz = KEPT2[8]; }

    /** The black lance: a wide lane of dark liquid behind and round it, with the fire of the eaten star running down its middle; it thins out and closes after the hit. */
    private static void lance(MagicMesh m, float t, float x, float y, float z, float size, float glow) {
        if (t < LOOSE) return;
        float die = smooth((t - 46) / 20), from = mix(0.9f, 7f, smooth((t - 42) / 22)), to = z + 2.0f * size, on = smooth((t - LOOSE) / 3f) * (1 - die); if (on <= 0.02f) return;
        m.hold(-1);
        for (int k = 0; k < 6; k++) {                                            // six bands of night round the lane, waving, their lips outside
            float a = TAU * k / 6 + 0.5f;
            for (int i = 0; i <= 12; i++) { float f = i / 12f, g = f * 6 - t * 0.55f + k * 1.9f, r = (0.12f + 1.15f * smooth(f * 2.6f)) * (1 - 0.72f * smooth((f - 0.72f) * 3.6f)) * (0.75f + 0.25f * on); at(mix(0.4f, 0, smooth(f * 4)) + cos(a + 0.25f * sin(g)) * r, 1.44f + (y - 1.44f) * smooth(f * 3) + sin(a + 0.25f * sin(g)) * r * 0.9f, mix(from, to, f), 0.36f * (0.75f + 0.35f * sin(f * 13 + t * 0.8f + k * 2.1f)) * smooth(f * 5 + 0.1f) * (1 - 0.5f * smooth((f - 0.85f) * 6)) * (0.35f + 0.65f * on), alpha(WHITE, clamp(f * 5 + 0.2f) * (0.25f + 0.75f * on))); }
            pour(m, 1.1f, k * 0.31f - t * 0.045f);
        }
        for (int k = 0; k < 3; k++) { for (int i = 0; i <= 8; i++) { float f = i / 8f; m.point(mix(0.4f, 0, smooth(f * 4)), 1.44f + (y - 1.44f) * smooth(f * 3) + 0.10f * sin(f * 11 - t * 0.7f), mix(from, to, f), (k == 0 ? 1.05f : k == 1 ? 0.60f : 0.34f) * smooth(f * 4 + 0.1f) * (0.4f + 0.6f * on), alpha(k == 0 ? AMBER : k == 1 ? GOLD : CREAM, on * smooth(f * 3) * 0.95f)); } m.ribbon(SOFT, false, 0, 0.5f); }
        m.hold(Math.max(0, z + 4.25f * size));
    }

    /** The star in its belly: a long fire inside the ribs, rays of light out between them. */
    private static void belly(MagicMesh m, float t, float x, float y, float z, float size, float glow, float burst) {
        if (glow <= 0.02f) return;
        float in = smooth((t - 31) / 2.5f), r = size * (0.60f + 0.32f * ease(burst)) * glow, cy = y - 0.42f * size; if (r < 0.05f) return;
        for (int i = 0; i <= 6; i++) { float f = i / 6f; ring(mix(5.1f, 1.7f, in * f) * size, r * (float) Math.sqrt(Math.max(0.0001f, 1 - (2 * f - 1) * (2 * f - 1))) * (0.92f + 0.10f * sin(t * 0.9f + i * 2)), 0.12f + 0.76f * f, alpha(WHITE, clamp(glow * 1.2f))); }
        turned(m, x, cy, z, 0, 0, 1, 14, 176, 208, 48, 48, 4, t * 0.05f, 0); back();
        for (int i = 0; i < 3; i++) lamp(m, x, cy, z + (2.2f + 1.3f * i) * size * mix(1.3f, 1, in), size * (1.15f + 0.8f * burst), i == 1 ? GOLD : AMBER, 0.55f * glow);
        for (int i = 0; i < 14; i++) { float a = 0.5f + 4.8f * rnd(i, 33) - 1.0f, on = glow * (0.5f + 0.5f * sin(t * 0.8f + i * 2.1f)) * (1 - 0.5f * burst), l = size * (1.2f + 0.9f * rnd(i, 35)); beam(m, x + sin(a) * r * 0.8f, cy - cos(a) * r * 0.8f, z + (1.8f + 3.2f * i / 14) * size, sin(a) * l, -cos(a) * l, -0.5f * l, 0.17f * size, AMBER, CREAM, on); }
    }

    /** It bursts from inside: a star of thick rays through all its ribs, a shell of night torn open round it, embers that rise. */
    private static void bursting(MagicMesh m, float t, float x, float y, float z, float size, float burst) {
        float b = clamp((t - END - 1f) / 14); if (b <= 0) return;
        float cz = z + 3.6f * size, cy = y - 0.2f, on = 1 - b * b;
        if (b < 1) {
            for (int i = 0; i < 18; i++) { float a = TAU * (i + 0.4f * rnd(i, 41)) / 18, e = 0.9f * (rnd(i, 43) - 0.5f) * 2, l = (4.0f + 3.0f * rnd(i, 45)) * ease(b * 2.2f), c = cos(e); beam(m, x + cos(a) * 0.5f, cy + sin(a) * 0.5f, cz + e * 1.6f, cos(a) * c * l, sin(a) * c * l, sin(e) * l, 0.85f * (1 - b), i % 3 == 0 ? VIOLET : AMBER, i % 3 == 0 ? PALE : CREAM, on); }
            lamp(m, x, cy, cz, 3.6f * (0.5f + 0.5f * ease(b * 3)), AMBER, on);
        }
        int k = m.some(16, 8); for (int i = 0; i < k; i++) { float g = clamp((t - END - 4 - 20 * rnd(i, 51)) / 20); if (g <= 0 || g >= 1) continue; float a = TAU * rnd(i, 53), r = 1.0f + 1.4f * rnd(i, 55); m.sprite(SPARK, false, x + cos(a) * r, 0.6f + 4.6f * ease(g) + sin(a) * 0.4f, cz + (rnd(i, 57) - 0.5f) * 9, 0.42f * span(g, 0, 0.2f, 0.5f, 1), g * 2 + i, alpha(i % 3 == 0 ? VIOLET : AMBER, 1)); m.sprite(SPARK, true, x + cos(a) * r, 0.6f + 4.6f * ease(g) + sin(a) * 0.4f, cz + (rnd(i, 57) - 0.5f) * 9, 0.34f * span(g, 0, 0.2f, 0.5f, 1), g * 2 + i, i % 3 == 0 ? PALE : CREAM); }
    }

    /** The points given become a strand of light with a saturated body (their colour gives only how strong it is there). */
    private static void strand(MagicMesh m, int body, int heart) {
        int k = n; n = 0; if (k < 2) return;
        for (int q = 0; q < 2; q++) { for (int i = 0; i < k; i++) m.point(X[i], Y[i], Z[i], H[i] * (q == 0 ? 1 : 0.42f), alpha(q == 0 ? body : heart, (C[i] >>> 24) / 255f)); m.ribbon(SOFT, false, 0, 0.5f); }
    }
    /** A burst of thick rays into all directions round a place. */
    private static void rays(MagicMesh m, int count, float x, float y, float z, float from, float reach, float half, float on, int seed, int odd, int even) {
        for (int i = 0; i < count; i++) {
            float e = 1 - 2 * (i + 0.5f) / count, a = i * 2.39996f + seed, c = (float) Math.sqrt(1 - e * e), l = reach * (0.65f + 0.7f * rnd(i, seed)), dx = c * cos(a), dy = e * 0.9f + 0.18f, dz = c * sin(a);
            beam(m, x + dx * from, y + dy * from, z + dz * from, dx * l, dy * l, dz * l, half, i % 3 == 0 ? odd : even, i % 3 == 0 && odd == GOLD ? CREAM : PALE, on);
        }
    }
    /** A part of a creature that stands as {@link #keep} noted: at (lx, ly, lz) of its body, turned round its side by {@code swing} (up = forward). */
    private static void limb(MagicMesh m, Props.Model d, float x, float y, float z, float size, float lx, float ly, float lz, float swing, float hot, float gone) {
        back(); float px = x + (sx * lx + ux * ly + fx * lz) * size, py = y + (sy * lx + uy * ly + fy * lz) * size, pz = z + (sz * lx + uz * ly + fz * lz) * size; tip(swing); put(m, d, px, py, pz, size, -99, 99, hot, GOLD, gone);
    }

    // ================================================================== Dark Star Arrow: out of a hole over her shoulder she hauls the splinter of an obelisk; it flies heavily, the stars in its way go out, dark night stands up on both sides of its path and falls shut again
    private static void obelisk(MagicMesh m, float t) {
        float px, py, pz, d; m.hold(-1);
        // the hole in the air, as dark as the arrow, big enough for an arm
        float hole = over((t - 1) / 3) * (1 - smooth((t - 7) / 2.5f)), hx = 0.42f, hy = 1.86f, hz = -0.42f;
        if (hole > 0.03f) {
            for (int i = 0; i < 5; i++) ring(i == 0 ? -0.30f : i == 1 ? -0.12f : i == 2 ? 0.04f : i == 3 ? 0.10f : 0.03f, (i == 0 ? 0.02f : i == 1 ? 0.24f : i == 2 ? 0.44f : i == 3 ? 0.56f : 0.66f) * hole * (1 + 0.05f * sin(t * 1.3f + i)), i == 0 ? 1 : i == 1 ? 0.8f : i == 2 ? 0.4f : i == 3 ? 0.06f : 0.16f, alpha(WHITE, i == 4 ? 0.4f : 1));
            turned(m, hx, hy, hz, 0.15f, 0.93f, -0.33f, 14, 0, 0, 256, 48, 2, t * 0.06f, 0.10f);
        }
        float out = ease((t - 4) / 3.2f), fall = clamp((t - 7.2f) / 2.5f); fall *= fall; float a = mix(1.78f, 0, fall) + (t > 9.7f && t < 12 ? 0.05f * sin((t - 9.7f) * 4) * (12 - t) / 2.3f : 0), size = 0.92f;
        float fly = clamp((t - 12) / 2), sink = smooth((t - 27) / 13), len = 5.85f;
        if (t < 12) { float f = smooth((t - 9) / 2), h = smooth((t - 7) / 2); px = mix(mix(0.42f, 0.36f, h), nockX(f), fall); py = mix(1.88f, 1.443f, fall); pz = mix(-0.24f, nockZ(f), fall); }
        else { size = mix(0.92f, 1.2f, smooth(t - 12)); px = mix(0.455f, 0, smooth((t - 12) / 1.5f)); a = -0.05f * fly - 0.34f * smooth((t - 13.4f) / 1.2f); pz = mix(-0.02f, 23.4f - len * size, fly * (0.8f + 0.2f * fly)) + (t > 14 ? 0.12f * sin((t - 14) * 3) * Math.max(0, 1 - (t - 14) / 4) : 0); py = 1.443f + 1.0f * smooth((t - 12) / 2) + 0.9f * smooth((t - 13.4f) / 1.2f) - 1.6f * sink; }
        // stars over her path: lit while she draws, each one goes out as the point passes it
        float head = pz + len * size * cos(a);
        for (int i = 0; i < 11; i++) {
            float z = 5.2f + 1.75f * i, x = (i % 2 == 0 ? 1 : -1) * (0.35f + 0.8f * rnd(i, 71)), y = 1.5f + 2.6f * rnd(i, 73), lit = over((t - 1 - i * 0.55f) / 3), dead = t < 12 ? 0 : Math.max(clamp((head - z + 1) / 2.6f), clamp((t - 14) / 3)), s = 0.52f * lit * (1 - dead) * (0.9f + 0.1f * sin(t * 0.9f + i)); if (s <= 0.02f) continue;
            m.sprite(SOFT, false, x, y, z, s * 1.5f, 0, alpha(i % 3 == 0 ? AMBER : VIOLET, 0.55f)); m.sprite(SPARK, false, x, y, z, s * 1.5f, 0.1f * i, i % 3 == 0 ? GOLD : LILAC); m.sprite(SPARK, true, x, y, z, s * 1.4f, 0.1f * i, WHITE);
        }
        if (t >= 12 && t < 42) wake(m, t, head);
        if (out > 0 && sink < 1) {
            m.hold(t < 12 ? -1 : pz + 3); along(0, sin(a), cos(a), 0, cos(a), -sin(a)); keep(); float hide = (1 - out) * len, gone = smooth((t - 30) / 9);
            float ox = px, oy = py - uy * hide * size, oz = pz - uz * hide * size, hot = 0.55f * (1 - smooth((t - 6) / 4)) + 0.4f * span(t, 13, 14, 15, 22);
            put(m, FletcherModels.OBELISK, ox, oy, oz, size, hide, 99, hot, VIOLET, gone);
            for (int i = 0; i < 4; i++) { back(); swing(i * 1.5708f + 0.785f); if (out > 0.9f) put(m, FletcherModels.VANE, px + ux * 0.62f * size, py + uy * 0.62f * size, pz + uz * 0.62f * size, size * 0.8f * over((t - 6.4f) / 2) * (1 - gone), -99, 99, 0, 0, 0); }
            // violet light runs through its cracks to the head
            float cx = px + ux * 4.92f * size, cy = py + uy * 4.92f * size, cz = pz + uz * 4.92f * size, on = smooth((t - 8) / 3) * (1 - smooth((t - 22) / 8));
            if (t > 9) for (int i = 0; i < 6; i++) { float q = frac(t * 0.09f + i / 6f), g = TAU * i * 0.4f + t * 0.3f, r = (0.12f + 0.26f * q) * size; back(); swing(g); lamp(m, px + ux * q * 4.6f * size + fx * r, py + uy * q * 4.6f * size + fy * r, pz + uz * q * 4.6f * size + fz * r, 0.20f * size, VIOLET, on * sin(PI * q)); }
            m.sprite(SOFT, false, cx, cy, cz, 1.9f * size, 0, alpha(DEEP, 0.55f * on));
        }
        // it strikes: the dark splashes up like a crown, violet light breaks out of the star
        float hit = clamp((t - 13.4f) / 14), z = 22.4f;
        if (hit > 0 && hit < 1) {
            m.hold(z); float o = ease(hit * 1.7f), high = 4.2f * sin(PI * Math.min(1, 0.12f + hit * 0.95f)), b = clamp((t - 13.4f) / 7);
            for (int i = 0; i < 6; i++) ring((i == 0 ? 0 : i == 1 ? 0.35f : i == 2 ? 0.72f : i == 3 ? 1 : i == 4 ? 0.98f : 0.80f) * high, (i == 0 ? 0.55f : i == 1 ? 0.62f : i == 2 ? 0.80f : i == 3 ? 1.08f : i == 4 ? 1.20f : 1.26f) * (0.7f + 2.3f * o), i == 0 ? 0.95f : i == 1 ? 0.75f : i == 2 ? 0.45f : i == 3 ? 0.10f : i == 4 ? 0.05f : 0.35f, alpha(WHITE, (i == 5 ? 0.35f : i == 3 || i == 4 ? 0.62f : 1) * (1 - 0.75f * smooth(hit * 1.8f - 0.8f))));
            wavy = 0.30f; turned(m, 0, 0, z, 0, 1, 0, 26, 0, 0, 256, 48, 3, t * 0.02f, 0.07f);
            if (b < 1) rays(m, 16, 0, 2.6f, z - 0.3f, 0.6f, 5.0f * ease(b * 1.8f), 0.85f * (1 - b), 1 - b * b, 3, LILAC, VIOLET);
        }
        m.hold(-1);
    }
    /** The swell on each side of the trench, a wave that breaks outward: outward, up, and which height of the liquid's cell; inner foot, back, crest, hanging lip, the hollow under it, outer foot. */
    private static final float[] LIP = {0, 0, 0.96f,  0.06f, 0.48f, 0.72f,  0.20f, 0.82f, 0.46f,  0.46f, 1.00f, 0.27f,  0.80f, 0.95f, 0.13f,  1.05f, 0.72f, 0.04f,  1.06f, 0.52f, 0.07f,  0.84f, 0.50f, 0.36f,  0.68f, 0.26f, 0.62f,  0.98f, 0, 0.96f};
    /** The trench at a place on the lane: where its middle runs, half its width, how high the wave stands (a block at the most) and how much of it is there. Both ends are round, the height comes and goes in long waves. */
    private static float mid, half, crest, there;
    private static void lane(float t, float z, float far, int s) {
        float age = t - 12 - 2 * (z - 1.5f) / 20, up = ease(age / 2.2f), low = smooth((age - 8) / 4), shut = smooth((age - 13) / 6), end = smooth((age - 16) / 6), a = 1 - clamp((z - 1.5f) / 3.2f), b = 1 - clamp((far - z) / 3.2f), round = (float) Math.sqrt(Math.max(0, (1 - a * a) * (1 - b * b)));
        mid = 0.24f * sin(z * 0.42f + 0.6f); half = (0.12f + 0.90f * up) * (1 - shut) * round; crest = (0.72f + 0.20f * sin(z * 0.62f + s * 1.1f - t * 0.10f) + 0.08f * sin(z * 1.25f + s + t * 0.13f)) * up * (1 - 0.55f * low) * (1 - end) * round; there = clamp(age * 3) * (1 - smooth((age - 19) / 4));
    }
    /** The arrow parts the ground like water: dark liquid rolls up along both sides in one long low wave with a bright lip, stays half a second, sinks, and the trench closes to a glowing seam. */
    private static void wake(MagicMesh m, float t, float head) {
        int rows = m.some(18, 11), k = LIP.length / 3; float far = Math.min(21.8f, head - 0.6f); if (far < 2.6f) return;
        for (int i = 0; i < rows; i++) { float z = mix(1.5f, far, i / (rows - 1f)), u = (z * 5 - t * 2.4f) / 256f; lane(t, z, far, 0); m.node(mid - half - 0.05f, 0.05f, z, u, 24 / 256f, alpha(WHITE, there)); m.node(mid + half + 0.05f, 0.05f, z, u, 46 / 256f, alpha(WHITE, there)); }
        m.net(KIT, false, 2);
        for (int s = -1; s < 2; s += 2) {
            for (int i = 0; i < rows; i++) {
                float z = mix(1.5f, far, i / (rows - 1f)), u = (z * 5 - t * 2.4f) / 256f; lane(t, z, far, s); float w = 0.10f + 0.95f * crest;
                for (int j = 0; j < k; j++) m.node(mid + s * (half + LIP[j * 3] * w), 0.04f + LIP[j * 3 + 1] * crest, z, u, (0.4f + LIP[j * 3 + 2] * 47.2f) / 256f, alpha(WHITE, there));
            }
            m.net(KIT, false, k);
            // the lip, bright from end to end, and two long threads of current that wander over the back and through the hollow
            for (int c = 0; c < 3; c++) {
                for (int i = 0; i < rows; i++) {
                    float z = mix(1.5f, far, i / (rows - 1f)); lane(t, z, far, s); float w = 0.10f + 0.95f * crest, run = 0.5f + 0.5f * sin(z * 0.75f - t * 0.35f + c * 2 + s), x = c == 0 ? 1.08f : c == 1 ? 0.30f + 0.30f * run : 0.72f + 0.10f * run, y = c == 0 ? 0.63f : c == 1 ? 0.93f + 0.08f * run : 0.24f + 0.20f * run;
                    m.point(mid + s * (half + x * w), 0.06f + y * crest, z, (c == 0 ? 0.13f : 0.05f + 0.03f * run) * Math.min(1, crest * 3), alpha(c == 0 ? 0xFFA765FF : LILAC, there * (c == 0 ? 1 : 0.25f + 0.65f * run)));
                }
                m.ribbon(SOFT, false, 0, 0.5f);
            }
            for (int i = 0; i < 6; i++) { float z = 3 + 3.1f * i + (s > 0 ? 1.4f : 0) + 0.12f * t; if (z > far - 0.8f) continue; lane(t, z, far, s); float q = 0.17f * (0.7f + 0.3f * sin(t * 0.8f + i * 2)) * there * Math.min(1, crest * 2.5f); m.sprite(SPARK, false, mid + s * (half + 0.60f * (0.10f + 0.95f * crest)), 0.10f + 1.02f * crest, z, q * 1.4f, 0, i % 3 == 0 ? GOLD : PALE); }
        }
        float seam = smooth((t - 27) / 4) * (1 - smooth((t - 34) / 8)); if (seam > 0.02f) { for (int c = 0; c < 2; c++) { for (int i = 0; i < 12; i++) { float f = i / 11f, z = mix(1.5f, far, f); m.point(0.24f * sin(z * 0.42f + 0.6f), 0.09f, z, (c == 0 ? 0.26f : 0.10f) * sin(PI * mix(0.04f, 0.96f, f)), alpha(c == 0 ? VIOLET : PALE, seam)); } m.ribbon(SOFT, false, 0, 0.5f); } }
    }

    // ================================================================== Star Shot: a star of her cloak, laid on the string, draws itself long; a quick flight with a comb of light behind it; at the end it opens as a flower of thick rays
    private static final float[] PICK = {0.64f, 0.94f, -0.24f, 0.69f, 0.97f, -0.20f, 0.42f, 0.90f, 0.22f, 0.267f, 1.445f, 0.36f};
    private static void shot(MagicMesh m, float t) {
        float fly = clamp((t - 8) / 2.8f), z, x, y = 1.443f, size; m.hold(-1);
        if (t < 8) {                                                               // between two fingers, then on the string
            float g = clamp((t - 2) / 3) * 3; int i = Math.min(2, (int) g); g -= i; float f = smooth((t - 5) / 2.5f), lay = smooth((t - 4.4f) / 1.6f); size = 0.42f * over((t - 0.4f) / 1.6f) + 0.62f * lay * over((t - 4.4f) / 2.6f); float big = smooth((t - 1) / 5);
            float nx = nockX(f), nz = nockZ(f); x = mix(mix(PICK[i * 3], PICK[i * 3 + 3], g), nx, lay); y = mix(mix(PICK[i * 3 + 1], PICK[i * 3 + 4], g), 1.443f, lay); z = mix(mix(PICK[i * 3 + 2], PICK[i * 3 + 5], g), nz, lay); float reach = 2.1f * ease((t - 4.6f) / 2);
            if (reach > 0.05f) { for (int k = 0; k < 2; k++) { for (int j = 0; j <= 3; j++) m.point(x, y, z + reach * j / 3f, (k == 0 ? 0.22f : 0.09f) * (0.4f + 0.6f * j / 3f), k == 0 ? VIOLET : PALE); m.ribbon(SOFT, false, 0, 0.5f); } }
            look(0, 0, 0); along(0, 0, 1, 0, 1, 0); swing(t * 0.5f); put(m, FletcherModels.STAR8, x, y, z + reach, size, -99, 99, 0.15f, WHITE, 0); m.sprite(SOFT, false, x, y, z + reach, size * 3.0f, 0, alpha(DEEP, 0.6f)); lamp(m, x, y, z + reach, size * 1.5f, VIOLET, 0.8f);
            for (int k = 0; k < 8; k++) { float a = TAU * k / 8 + 0.12f * t, l = (k % 2 == 0 ? 2.3f : 1.4f) * big * (0.92f + 0.08f * sin(t * 2.1f + k)), c = cos(a), q = sin(a); beam(m, x + 0.16f * c, y + 0.16f * q, z + reach - 0.05f, c * l * 0.55f, q * l, c * l * 0.75f, 0.30f * big, k % 2 == 0 ? VIOLET : AMBER, k % 2 == 0 ? PALE : CREAM, 0.95f * big); }      // it shines wider and wider, eight long rays m.sprite(SPARK, true, x, y, z + reach, size * (1.9f + 0.3f * sin(t * 1.7f)), t * 0.1f, LILAC);
            for (int k = 0; k < 9; k++) { float q = clamp((t - 0.3f - 0.45f * k) / 2.6f); if (q <= 0 || q >= 1) continue; float a = TAU * k * 0.382f + 1.8f * q, b = 3.2f * (1 - q * q), X = x + cos(a) * b, Y = y + sin(a) * b * 0.9f, Z = z + reach + sin(a * 1.7f) * b * 0.8f; m.sprite(SPARK, false, X, Y, Z, 0.95f * sin(PI * q), k + t * 0.1f, k % 2 == 0 ? AMBER : VIOLET); m.sprite(SPARK, true, X, Y, Z, 0.7f * sin(PI * q), k + t * 0.1f, k % 2 == 0 ? GOLD : LILAC); }     // the small stars of the cloak run to it
            m.hold(-1); return;
        }
        z = mix(1.4f, 20.2f, fly * (0.85f + 0.15f * fly)); x = mix(0.455f, 0, fly); y = 1.443f + 1.05f * fly; size = mix(0.55f, 1.45f, smooth((t - 8) / 1.2f));
        // the comb: nine teeth of light that hang in the lane behind it, they sway and thin out from her end
        float die = smooth((t - 12) / 10), from = mix(1.2f, 13, ease((t - 9.5f) / 11));
        if (die < 1) for (int k = 0; k < 11; k++) {
            float a = TAU * k / 11 + 0.3f, w = 0.42f + 0.14f * (k % 3); boolean gold = k % 3 == 1;
            float start = from + 2.6f * rnd(k, 81) * clamp(fly * 2), end = z - 0.2f; if (end - start < 0.4f) continue;
            for (int j = 0; j <= 8; j++) { float q = j / 8f, b = 1 - q, r = (0.10f + 1.35f * (float) Math.sqrt(b)) * smooth((end - start) / 7) * (1 + 0.5f * die) * smooth(q * 4 + 0.25f), g = a + 0.35f * b + 0.10f * sin(q * 7 - t * 0.8f + k); at(x + cos(g) * r, y + sin(g) * r, mix(start, end, q), w * (0.10f + 0.9f * smooth(q * 1.6f)) * (1 - 0.35f * q), alpha(WHITE, (1 - die) * smooth(q * 3 + 0.15f))); }
            strand(m, gold ? AMBER : VIOLET, gold ? CREAM : PALE);
        }
        m.hold(z);
        if (fly < 1) { along(0, 0, 1, 0, 1, 0); swing(t * 0.9f); put(m, FletcherModels.STAR8, x, y, z, size, -99, 99, 0.1f, WHITE, 0); m.sprite(SOFT, false, x, y, z, size * 2.6f, 0, alpha(DEEP, 0.6f)); lamp(m, x, y, z, size * 1.3f, VIOLET, 0.7f); }
        flower(m, t, x, y + 0.2f, z);
        float clap = clamp((t - 8.2f) / 4); if (clap > 0 && clap < 1) { m.hold(-1); for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.3f; beam(m, 0.4f, 1.44f, 1.1f, cos(a) * 1.0f * ease(clap), sin(a) * 1.0f * ease(clap), 1.1f * ease(clap), 0.16f * (1 - clap), i % 2 == 0 ? VIOLET : AMBER, PALE, 1 - clap); } }
        m.hold(-1);
    }
    private static void flower(MagicMesh m, float t, float x, float y, float z) {
        float b = (t - 10.6f) / 22.4f; if (b <= 0 || b >= 1) return; float gone = smooth((t - 22) / 14), flash = clamp((t - 10.6f) / 6);
        m.sprite(SOFT, false, x, y, z, 5.2f * ease(flash * 1.6f) * (1 - 0.5f * gone), 0, alpha(DEEP, 0.55f * (1 - gone)));
        for (int i = 0; i < 26; i++) {
            float e = 1 - 2 * (i + 0.5f) / 26, a = i * 2.39996f + 0.25f * ease(b * 2) , c = (float) Math.sqrt(1 - e * e), on = over((t - 10.6f - 1.6f * rnd(i, 91)) / 3.2f); if (on <= 0.02f) continue;
            float dx = c * cos(a), dy = e, dz = c * sin(a), l = (i % 3 == 0 ? 1.62f : i % 3 == 1 ? 1.12f : 0.85f) * on * (1 - 0.25f * gone); along(dx, dy, dz, -dy, dx, 0.3f); keep(); float w = l * (1.15f - 0.35f * gone);
            Props.thing(m, KIT, FletcherModels.RAY, x + dx * 0.25f, y + dy * 0.25f, z + dz * 0.25f, ux * l, uy * l, uz * l, sx * w, sy * w, sz * w, 1, -99, 99, 1, i % 3 == 1 ? 0.85f : 0.45f * (1 - flash), i % 3 == 1 ? 0xFFFFD064 : PALE, gone);
        }
        along(0, 1, 0, 0, 0, 1); swing(t * 0.05f); put(m, FletcherModels.STAR8, x, y, z, 1.25f * over((t - 10.6f) / 3) * (1 - gone), -99, 99, 0.2f, CREAM, 0); lamp(m, x, y, z, 1.7f * (1 - gone), GOLD, 0.75f);
        if (flash < 1) rays(m, 14, x, y, z, 1.0f, 5.2f * ease(flash * 1.7f), 0.55f * (1 - flash), 1 - flash * flash, 7, GOLD, VIOLET);
        for (int i = 0; i < 12; i++) { float g = clamp((t - 14 - 9 * rnd(i, 93)) / 10); if (g <= 0 || g >= 1) continue; float a = TAU * rnd(i, 95), r = 1.5f + 2.2f * rnd(i, 97) + g; m.sprite(SPARK, false, x + cos(a) * r, y + 1.4f * (rnd(i, 99) - 0.5f) * 3 - 0.8f * g, z + sin(a) * r, 0.42f * sin(PI * g), i, i % 2 == 0 ? VIOLET : AMBER); }
    }

    // ================================================================== Triple Constellation: three stars over her shoulder become a hare, an archer fish and a fox; they run in curves, one gold thread between them, and the thread is drawn tight
    private static final float[] SPOTS = {-1.6f, 8.6f, 1.5f, 7.4f, 0.1f, 10.0f};
    private static final int[] LAND = {16, 20, 24};
    private static final float[] AT = new float[9];
    private static float foeX(MagicMesh m, int k) { return m.places > 0 ? m.place[k % m.places * 3] : SPOTS[k * 2]; }
    private static float foeY(MagicMesh m, int k) { return m.places > 0 ? m.place[k % m.places * 3 + 1] : 0; }
    private static float foeZ(MagicMesh m, int k) { return m.places > 0 ? m.place[k % m.places * 3 + 2] : SPOTS[k * 2 + 1]; }
    /** Where animal k is at tick t: over her shoulder, on its curve, then half round its foe. Written to AT (k * 3). */
    private static void beast(MagicMesh m, int k, float t) {
        float hx = k == 0 ? 1.7f : k == 1 ? 0.15f : -1.5f, hy = (k == 1 ? 3.75f : 3.0f) + 0.10f * sin(t * 0.35f + k * 2), hz = k == 0 ? 1.75f : k == 1 ? -0.15f : -2.0f, tx = foeX(m, k), ty = foeY(m, k), tz = foeZ(m, k), g = clamp((t - 12) / (LAND[k] - 12f)), stand = k == 0 ? 0.95f : k == 1 ? 1.7f : 1.25f;
        if (t <= LAND[k]) {
            float w = g * (0.55f + 0.45f * g), bow = (k == 0 ? 3.0f : k == 1 ? -3.4f : 4.2f) * sin(PI * w) * (1 - 0.3f * w) * (k == 2 ? -1 : 1), down = smooth(w * 2.2f); float hop = k == 0 ? 1.15f * Math.abs(sin(g * PI * 2)) * smooth(g * 4) * (1 - smooth((g - 0.8f) * 5)) : k == 1 ? 0.35f * sin(g * 7) * smooth(g * 3) * (1 - g) : 0.45f * Math.abs(sin(g * PI * 3)) * smooth(g * 4) * (1 - g);
            AT[k * 3] = mix(hx, tx, w) + bow; AT[k * 3 + 1] = mix(hy, ty + stand, down) + hop; AT[k * 3 + 2] = mix(hz, tz, w); return;
        }
        float a0 = k * TAU / 3 + 0.5f, e = ease((t - LAND[k]) / 9), r = 2.35f * smooth((t - LAND[k]) / 3), a = a0 + (k == 1 ? -1 : 1) * 2.6f * e, hop = k == 0 ? 0.6f * Math.abs(sin(e * PI * 2)) * (1 - e) : k == 1 ? 0.25f * sin(t * 0.3f) : 0;
        AT[k * 3] = tx + cos(a) * r; AT[k * 3 + 1] = ty + stand + hop; AT[k * 3 + 2] = tz + sin(a) * r;
    }
    private static void beasts(MagicMesh m, float t) {
        float leave = smooth((t - 40) / 8); m.hold(-1);
        for (int k = 0; k < 3; k++) {
            float born = 2 + 2 * k; if (t <= born) continue; beast(m, k, t + 0.35f); float ax = AT[k * 3], ay = AT[k * 3 + 1], az = AT[k * 3 + 2]; beast(m, k, t); float x = AT[k * 3], y = AT[k * 3 + 1], z = AT[k * 3 + 2], dx = ax - x, dy = ay - y, dz = az - z, far = clamp((t - 12) / 3), size = mix(1.0f, k == 1 ? 1.5f : 1.55f, far);
            m.hold(t < 13 ? -1 : z); float form = clamp((t - born - 1) / 3.5f), sp = len(dx, 0, dz), yaw = t < 12.2f ? 0 : sp > 0.02f ? (float) Math.atan2(dx, dz) : 0;
            if (t > LAND[k] + 7) { float a = k * TAU / 3 + 0.5f + (k == 1 ? -2.6f : 2.6f); float want = (float) Math.atan2(-cos(a), -sin(a)); yaw = sp > 0.004f ? turnTo((float) Math.atan2(dx, dz), want, smooth((t - LAND[k] - 6.5f) / 2.5f)) : want; }
            float pitch = clampS(dy * 1.1f, 0.55f) * smooth(sp * 8);
            // the star first, then the lines between its joints, then the beast fills with night
            float star = span(t, born, born + 1.2f, born + 2.5f, born + 6); lamp(m, x, y + 0.2f, z, 0.55f * star, GOLD, 1); if (star > 0.02f) { m.sprite(SPARK, false, x, y + 0.2f, z, 1.15f * star, 0.2f, AMBER); m.sprite(SPARK, true, x, y + 0.2f, z, 0.75f * star, 0.2f, GOLD); }
            m.sprite(SOFT, false, x, y + 0.1f, z, 1.35f * size * form, 0, alpha(VIOLET, 0.42f * form * (1 - leave)));
            if (form > 0) animal(m, k, t, x, y, z, yaw, pitch, size * (0.35f + 0.65f * over(form)), 0.75f * (1 - form), Math.max(leave, 0), sp);
            float hit = (t - LAND[k]) / 8; if (hit > 0 && hit < 1) { float X = foeX(m, k), Y = foeY(m, k) + 1.2f, Z = foeZ(m, k); m.hold(Z); rays(m, 9, X, Y, Z, 0.4f, 3.8f * ease(hit * 1.7f), 0.72f * (1 - hit), 1 - hit * hit, 11 + k, GOLD, VIOLET); lamp(m, X, Y, Z, 1.5f * (1 - hit), k == 1 ? LILAC : GOLD, 1 - hit); }
        }
        if (t > 7 && t < 15) {                                                     // the arrow itself, a star at its point: it leaves first and pulls the three after it
            float f = smooth((t - 8) / 3.5f), g = Math.max(0, t - 12) / 3, on = over((t - 7) / 1.5f) * (1 - smooth((t - 14) / 1)), x = mix(nockX(f), 0, g), z = nockZ(f) + 8 * g; m.hold(t < 12 ? -1 : z); along(0, 0, 1, 0, 1, 0);
            put(m, FletcherModels.SHAFT, x, 1.443f, z, 0.68f * on); put(m, FletcherModels.STAR8, x, 1.443f, z + 0.92f, 0.17f * on, -99, 99, 0.3f, GOLD, 0); lamp(m, x, 1.443f, z + 0.92f, 0.34f * on, GOLD, 0.8f);
        }
        thread(m, t, 1 - smooth((t - 41) / 5));
        // drawn tight: every foe is laced up, a star breaks out of the knot
        float pull = clamp((t - 24) / 3), knot = clamp((t - 26.5f) / 9); int foes = m.places > 0 ? Math.min(3, m.foes()) : 3;
        for (int k = 0; k < foes; k++) {
            float X = foeX(m, k), Y = foeY(m, k), Z = foeZ(m, k), wound = smooth((t - LAND[k]) / 4), r = mix(1.35f, 0.50f, pull * pull) * (1 + 0.6f * smooth((t - 40) / 6)), on = wound * (1 - smooth((t - 40) / 6)); if (on <= 0.02f) continue; m.hold(Z);
            for (int q = 0; q < 2; q++) { float lean = q == 0 ? 0.28f : -0.28f, y = Y + 0.80f + 0.55f * q; for (int j = 0; j <= 11; j++) { float a = TAU * j / 11 * Math.min(1, wound * 1.4f - 0.1f * q) + q; at(X + cos(a) * r, y + sin(a + q) * r * lean, Z + sin(a) * r, 0.10f, alpha(WHITE, on)); } band(m, 0, 240, 96, 16, 0, 1); }
            if (knot > 0 && knot < 1) { rays(m, 9, X, Y + 1.15f, Z, 0.5f, 4.0f * ease(knot * 1.7f), 0.75f * (1 - knot), 1 - knot * knot, 21 + k, VIOLET, GOLD); m.sprite(SPARK, false, X, Y + 1.2f, Z, 2.6f * (1 - knot), t * 0.05f, alpha(AMBER, 1 - knot)); m.sprite(SPARK, true, X, Y + 1.2f, Z, 2.4f * (1 - knot), t * 0.05f, CREAM); }
        }
        m.hold(-1);
    }
    private static float clampS(float x, float r) { return Math.max(-r, Math.min(r, x)); }
    private static float turnTo(float a, float b, float f) { float d = b - a; while (d > PI) d -= TAU; while (d < -PI) d += TAU; return a + d * f; }
    private static void animal(MagicMesh m, int k, float t, float x, float y, float z, float yaw, float pitch, float s, float hot, float gone, float speed) {
        float run = smooth(speed * 6), step = t * 1.25f; look(yaw, pitch, k == 1 ? 0.12f * sin(t * 0.5f) : 0); keep();
        if (k == 0) {
            float a = sin(step) * run, idle = 0.06f * sin(t * 0.3f); y += 0.05f * a * s; put(m, FletcherModels.HARE, x, y, z, s, -99, 99, hot, GOLD, gone);
            for (int i = 0; i < 2; i++) { float q = i == 0 ? 1 : -1; limb(m, FletcherModels.HIND, x, y, z, s, 0.24f * q, 0.02f, -0.46f, -0.75f * run + 0.95f * a + 0.12f * i * run, hot, gone); limb(m, FletcherModels.FORE, x, y, z, s, 0.15f * q, 0.0f, 0.26f, 0.55f * run - 1.0f * a - 0.15f * i * run, hot, gone); limb(m, FletcherModels.EAR, x, y, z, s, 0.10f * q, 0.52f, 0.62f, -(0.10f + 0.75f * run) - idle * (i + 1) - 0.12f * a, hot, gone); }
        } else if (k == 1) { put(m, FletcherModels.FISH, x, y, z, s, -99, 99, hot, GOLD, gone); float w = 0.55f * sin(t * (0.5f + 0.7f * run)); back(); float px = x - fx * 0.68f * s, py = y - fy * 0.68f * s, pz = z - fz * 0.68f * s; swing(w); put(m, FletcherModels.TAILFIN, px, py, pz, s, -99, 99, hot, GOLD, gone); }
        else {
            float a = sin(step * 0.9f) * run; y += 0.06f * a * s; put(m, FletcherModels.FOX, x, y, z, s, -99, 99, hot, GOLD, gone);
            for (int i = 0; i < 2; i++) { float q = i == 0 ? 1 : -1; limb(m, FletcherModels.LEG, x, y, z, s, 0.15f * q, 0.04f, -0.58f, 0.95f * a * (i == 0 ? 1 : 0.75f) - 0.15f * run, hot, gone); limb(m, FletcherModels.LEG, x, y, z, s, 0.16f * q, 0.04f, 0.24f, -0.95f * a * (i == 0 ? 1 : 0.75f) + 0.15f * run, hot, gone); }
            limb(m, FletcherModels.BRUSH, x, y, z, s, 0, 0.12f, -0.74f, 0.25f - 0.30f * a - 0.35f * (1 - run) + 0.10f * sin(t * 0.4f), hot, gone);
        }
    }
    /** One gold thread: out of the bow, to the fox, the fish and the hare; slack while they run, straight as a string from 24 on. */
    private static void thread(MagicMesh m, float t, float on) {
        if (t < 7 || on <= 0.02f) return; m.hold(-1); float tight = smooth((t - 22) / 4), grow = clamp((t - 7) / 3);
        for (int k = 0; k < 3; k++) {
            float ax = k == 2 ? 0.3f : AT[k * 3], ay = k == 2 ? 1.45f : AT[k * 3 + 1] + 0.15f, az = k == 2 ? 0.6f : AT[k * 3 + 2]; int o = k == 2 ? 2 : k + 1; float bx = AT[o * 3], by = AT[o * 3 + 1] + 0.15f, bz = AT[o * 3 + 2], sag = 0.22f * len(bx - ax, by - ay, bz - az) * (1 - tight) + 0.05f; if (k == 2 && t < 12) continue;
            for (int j = 0; j <= 10; j++) { float q = j / 10f * grow; at(mix(ax, bx, q), Math.max(0.15f, mix(ay, by, q) - sag * 4 * q * (1 - q) + 0.05f * tight * sin(q * 25 + t * 5) * sin(PI * q)), mix(az, bz, q), 0.075f, alpha(WHITE, on)); }
            band(m, 0, 240, 96, 16, 0, 1);
            if (t > 13) lamp(m, mix(ax, bx, frac(t * 0.13f)), Math.max(0.15f, mix(ay, by, frac(t * 0.13f)) - sag * 4 * frac(t * 0.13f) * (1 - frac(t * 0.13f))), mix(az, bz, frac(t * 0.13f)), 0.28f, GOLD, on);
        }
    }

    // ================================================================== Void Net: a spool bursts high up, a weaver of night glass comes down on one thread, spreads its eight legs to the rim and presses its web over them
    private static void weaver(MagicMesh m, float t) {
        if (t < 14) {                                                              // the arrow with the spool, straight up into the sky over them
            float f = smooth((t - 4) / 4), up = 0.698f; float nx = f < 0.5f ? mix(0.154f, 0.338f, f * 2) : mix(0.338f, 0.471f, f * 2 - 1), ny = f < 0.5f ? mix(1.649f, 1.521f, f * 2) : mix(1.521f, 1.311f, f * 2 - 1), nz = f < 0.5f ? mix(0.213f, 0.08f, f * 2) : mix(0.08f, -0.183f, f * 2 - 1);
            float g = clamp((t - 9) / 4.5f), on = smooth((t - 1) / 3) * (1 - smooth((t - 13.2f) / 0.8f)), x = mix(nx, 0, g), y = mix(ny, 9.0f, g * (1.5f - 0.5f * g)), z = mix(nz, 8, g), big = mix(0.68f, 1.5f, smooth(g * 3)); m.hold(t < 9 ? -1 : z); along(-0.03f * g, sin(up), cos(up) * (1 + 0.6f * g), 0, 1, -1);
            put(m, FletcherModels.SHAFT, x, y, z, big * on); put(m, FletcherModels.SPOOL, x + ux * 1.45f * big, y + uy * 1.45f * big, z + uz * 1.45f * big, big * on * 1.15f, -99, 99, 0.2f, LILAC, 0); lamp(m, x + ux * 1.6f * big, y + uy * 1.6f * big, z + uz * 1.6f * big, 0.35f * big * on, LILAC, 0.8f);
            if (g > 0) { for (int j = 0; j <= 9; j++) { float q = j / 9f, h = g * q; at(mix(0.471f, 0, h) + 0.12f * sin(q * 8 + t) * q * (1 - q) * 4, mix(1.6f, 9.0f, h * (1.5f - 0.5f * h)), mix(0.3f, 8, h), 0.09f * smooth(q * 5 + 0.1f), alpha(WHITE, on * smooth(q * 4))); } m.hold(-1); band(m, 0, 208, 96, 16, 0, 1); }
        }
        m.hold(8); float pop = clamp((t - 12.8f) / 6); if (pop > 0 && pop < 1) rays(m, 12, 0, 9.0f, 8, 0.3f, 3.6f * ease(pop * 1.6f), 0.34f * (1 - pop), 1 - pop * pop, 31, GOLD, LILAC);
        if (t < 13) { m.hold(-1); return; }
        float tug = span(t, 26, 27.5f, 28, 31.5f) + span(t, 34, 35.5f, 36, 39.5f), down = (t - 13) / 5.6f, press = smooth((t - 17.6f) / 1.4f), fold = smooth((t - 42) / 6), climb = clamp((t - 46.5f) / 11), born = over((t - 13) / 3), size = 1.12f * born;
        float by = mix(9.0f, 3.5f, smooth(down)) - 0.75f * press * (1 - 0.45f * smooth((t - 20) / 5)) * (1 - fold) + 0.08f * sin(t * 0.5f) - 0.55f * tug + 9 * climb * climb, gone = smooth((t - 52) / 6);
        m.sprite(SOFT, false, 0, by + 0.4f, 8 , 3.8f * born, 0, alpha(DEEP, 0.45f * (1 - gone)));
        for (int j = 0; j <= 4; j++) at(0.03f * sin(j + t * 0.4f), by + 0.8f + 2.6f * j, 7.4f, 0.10f * born, alpha(WHITE, (1 - gone) * (1 - 0.24f * j))); band(m, 0, 208, 96, 16, 0, 1);
        look(PI, 0.10f * sin(t * 0.3f) - 0.12f * press * (1 - fold), 0.05f * sin(t * 0.23f)); keep(); put(m, FletcherModels.WEAVER, 0, by, 8 - 0.55f * size, size, -99, 99, 0.6f * (1 - smooth((t - 13) / 4)), LILAC, gone);
        for (int i = 0; i < 8; i++) {
            int s = i < 4 ? 1 : -1, r = i % 4; float a = (0.42f + 0.76f * r) * s, late = 0.5f * r, sp = smooth((t - 14.5f - late * 0.5f) / 3.2f) * (1 - smooth((t - 42 - late) / 5)), hx = sin(a) * 1.0f * size, hz = 8 - cos(a) * 0.9f * size, R = mix(1.7f, r == 1 || r == 2 ? 6.1f : 5.7f, sp), tx = sin(a) * R, tz = 8 - cos(a) * R, tap = 0.35f * Math.max(0, sin(t * 0.55f + i * 2.4f)) * sp * smooth((t - 22) / 4) * (i % 3 == 0 ? 1 : 0), ty = mix(by - 2.8f + 0.5f * sin(t * 0.7f + i), 0.05f + tap, sp);
            FOOT[i * 3] = tx; FOOT[i * 3 + 1] = ty; FOOT[i * 3 + 2] = tz; leg(m, hx, by + 0.02f, hz, tx, ty, tz, 3.0f * size, 4.6f * size, size, gone);
        }
        web(m, t, by, press, tug, fold, 1 - smooth((t - 44) / 5));
        float hit = clamp((t - 18.4f) / 9); if (hit > 0 && hit < 1) for (int i = 0; i < 8; i++) { float X = FOOT[i * 3], Z = FOOT[i * 3 + 2], near = Z < 4 ? 0.5f : 1, l = 4.2f * near * ease(hit * 1.7f); for (int q = 0; q < 2; q++) { float a = (float) Math.atan2(X, Z - 8) + (q - 0.5f) * 0.9f; beam(m, X, 0.1f, Z, sin(a) * l * 0.7f, l * (0.7f + 0.3f * q), cos(a) * l * 0.7f, 0.95f * near * (1 - hit), q == 0 ? VIOLET : AMBER, q == 0 ? LILAC : CREAM, 1 - hit * hit); } }
        if (hit > 0 && hit < 1) rays(m, 12, 0, 1.6f, 8, 1.4f, 4.6f * ease(hit * 1.7f), 0.8f * (1 - hit), 1 - hit * hit, 37, VIOLET, LILAC);
        m.hold(-1);
    }
    private static final float[] FOOT = new float[24];
    /** Hip, knee and foot: the knee stands up and out. */
    private static void leg(MagicMesh m, float hx, float hy, float hz, float tx, float ty, float tz, float a, float b, float size, float gone) {
        float dx = tx - hx, dy = ty - hy, dz = tz - hz, d = Math.max(b - a + 0.05f, Math.min(a + b - 0.05f, len(dx, dy, dz))), l = Math.max(0.01f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l;
        float x = (a * a - b * b + d * d) / (2 * d), h = (float) Math.sqrt(Math.max(0, a * a - x * x)), out = len(hx, 0, hz - 8), vx = 0.35f * hx / out, vy = 1, vz = 0.35f * (hz - 8) / out, dot = vx * dx + vy * dy + vz * dz; vx -= dot * dx; vy -= dot * dy; vz -= dot * dz; l = Math.max(0.01f, len(vx, vy, vz));
        float kx = hx + dx * x + vx / l * h, ky = hy + dy * x + vy / l * h, kz = hz + dz * x + vz / l * h; along(kx - hx, ky - hy, kz - hz, 0, 0, 1); put(m, FletcherModels.THIGH, hx, hy, hz, size, -99, 99, 0, 0, gone); along(tx - kx, ty - ky, tz - kz, 0, 0, 1); put(m, FletcherModels.SHIN, kx, ky, kz, size, -99, 99, 0, 0, gone);
    }
    /** The web between its feet: eight ropes, three rounds that sag between them, a star in every second knot. It hangs under the body, is slammed down and then lies over what stands there. */
    private static void web(MagicMesh m, float t, float by, float press, float tug, float fold, float on) {
        on *= smooth((t - 14.5f) / 2.5f); if (on <= 0.02f) return; float top = mix(by - 0.5f, 2.05f - 0.5f * tug, press * (1 - fold)), throb = 0.05f * sin(t * 0.9f) * press; m.hold(8);
        for (int i = 0; i < 8; i++) {
            float X = FOOT[i * 3], Y = FOOT[i * 3 + 1], Z = FOOT[i * 3 + 2]; int o = NEXT[i]; float X2 = FOOT[o * 3], Y2 = FOOT[o * 3 + 1], Z2 = FOOT[o * 3 + 2];
            for (int j = 0; j <= 5; j++) { float q = j / 5f; at(X * q, drape(q, top, Y, press) + throb, 8 + (Z - 8) * q, 0.15f, alpha(WHITE, on)); } band(m, 0, 208, 96, 16, 0, 1.0f);
            for (int r = 0; r < 3; r++) { float q = r == 0 ? 0.32f : r == 1 ? 0.60f : 0.86f; for (int j = 0; j <= 3; j++) { float f = j / 3f, c = 4 * f * (1 - f), w = q * (1 - 0.13f * c); at(mix(X, X2, f) * w, drape(q, top, mix(Y, Y2, f), press) - 0.28f * c * (1 - 0.7f * press) + throb, 8 + (mix(Z, Z2, f) - 8) * w, 0.12f, alpha(WHITE, on)); } band(m, 0, 208, 96, 16, 0, 0.6f); }
            float flash = 1 + 1.8f * span(t, 18, 19, 20, 26) + 0.9f * tug, q = i % 2 == 0 ? 0.60f : 0.86f, s = 0.34f * flash * on * (0.85f + 0.15f * sin(t * 0.8f + i)); m.sprite(SPARK, false, X * q, drape(q, top, Y, press) + 0.12f, 8 + (Z - 8) * q, s * 1.3f, 0.3f * i, i % 2 == 0 ? AMBER : VIOLET); m.sprite(SPARK, true, X * q, drape(q, top, Y, press) + 0.12f, 8 + (Z - 8) * q, s * 1.1f, 0.3f * i, CREAM);
        }
    }
    private static final int[] NEXT = {1, 2, 3, 7, 0, 4, 5, 6};
    private static float drape(float q, float top, float foot, float press) { return mix(mix(top, foot, q) - 0.9f * sin(PI * q) * (1 - press), Math.max(0.12f, top * (1 - smooth(q * 1.05f)) + foot * q + 0.10f), press); }

    // ================================================================== Singularity Arrow: a bottle for a head; it lands, and out of its neck pours a funnel of night that drinks the meadow, until the stopper snaps back on
    private static void bottle(MagicMesh m, float t) {
        float up = 0.244f;
        if (t < 18) {
            float f = smooth((t - 4) / 6.5f), g = clamp((t - 12) / 6), nx = mix(0.242f, 0.458f, f * f), ny = mix(1.519f, 1.43f, f), nz = mix(0.291f, -0.054f, f), on = smooth((t - 1.5f) / 3), x = mix(nx, 0, g), z = mix(nz, 8.6f, g), y = mix(ny, 0.6f, g) + 9.5f * g * (1 - g), big = mix(0.66f, 1.25f, smooth(g * 3)); m.hold(t < 12 ? -1 : z);
            float slope = t < 12 ? (float) Math.tan(up) : ((0.6f - 1.43f) + 9.5f * (1 - 2 * g)) / 8.6f; along(0, slope, 1, 0, 1, -slope); keep(); put(m, FletcherModels.SHAFT, x, y, z, big * on); float hx = x + ux * 1.2f * big, hy = y + uy * 1.2f * big, hz = z + uz * 1.2f * big, s = 0.42f * big / 0.66f * on;
            swing(t * 0.25f * g * 6); put(m, FletcherModels.BOTTLE, hx, hy, hz, s, -99, 99, 0.15f + 0.1f * sin(t), VIOLET, 0); put(m, FletcherModels.STOPPER, hx + ux * 1.80f * s, hy + uy * 1.80f * s, hz + uz * 1.80f * s, s); lamp(m, hx + ux * 0.5f * s, hy + uy * 0.5f * s, hz + uz * 0.5f * s, 0.75f * s, VIOLET, 0.6f);
            if (g > 0) { for (int j = 0; j <= 7; j++) { float q = j / 7f, h = Math.max(0, g - 0.45f * (1 - q)); at(mix(0.458f, 0, h), mix(1.43f, 0.6f, h) + 9.5f * h * (1 - h), mix(-0.054f, 8.6f, h) - 0.1f, 0.26f * q + 0.02f, alpha(WHITE, q)); } m.hold(-1); strand(m, VIOLET, LILAC); }
            m.hold(-1); return;
        }
        m.hold(8); float grow = over((t - 17.6f) / 3), rest = smooth((t - 43) / 3), roll = clamp((t - 45) / 9), gone = smooth((t - 47.5f) / 7.5f), full = smooth((t - 20) / 18) * (1 - rest), shake = 0.03f * full * sin(t * 4.1f), size = mix(0.8f, 2.15f, grow) * (1 + 0.05f * full) * (1 - 0.06f * span(t, 41.6f, 42, 42.2f, 44));
        float el = mix(0.70f, 0.02f, rest * rest), ox = shake + 2.6f * smooth(roll), oy = mix(0.75f, 0.66f * size, rest), oz = 10.4f; along(0.05f * sin(t * 1.7f) * full + 0.10f * rest, sin(el), -cos(el), 0, cos(el), sin(el)); keep(); float dx = ux, dy = uy, dz = uz, nx = ox + dx * 1.80f * size, ny = oy + dy * 1.80f * size, nz = oz + dz * 1.80f * size;
        m.sprite(SOFT, false, ox + dx * size, oy + dy * size, oz + dz * size, 1.7f * size, 0, alpha(DEEP, 0.55f * (1 - gone))); swing(-roll * 7); put(m, FletcherModels.BOTTLE, ox, oy, oz, size, -99, 99, 0.10f + 0.30f * full + 0.4f * span(t, 41.5f, 42, 42.5f, 46), VIOLET, gone); lamp(m, ox + dx * 0.5f * size, oy + dy * 0.5f * size, oz + dz * 0.5f * size, (0.55f + 0.35f * full) * size, VIOLET, (0.35f + 0.5f * full) * (1 - gone));
        // the stopper: off with a crack, it dances beside the neck on its last bit of wax, and snaps back
        float off = ease((t - 18) / 4) * (1 - smooth((t - 39.5f) / 2.4f)); back(); if (off > 0.01f) { tip(2.2f * off + 0.3f * sin(t * 0.6f) * off); swing(t * 0.4f * off); } else swing(-roll * 7);
        put(m, FletcherModels.STOPPER, nx + 2.6f * off, ny + (0.9f + 0.25f * sin(t * 0.5f)) * off + 2 * off * (1 - off), nz + 0.6f * off, size, -99, 99, 0.5f * span(t, 41.4f, 42, 42.4f, 45), CREAM, gone);
        float open = over((t - 18) / 4) * (1 - smooth((t - 37.5f) / 4.2f)); if (open > 0.02f) funnel(m, t, nx, ny, nz, dx, dy, dz, open);
        // the crack, and the click
        float hit = clamp((t - 17.8f) / 8), click = clamp((t - 41.8f) / 5); if (hit > 0 && hit < 1) rays(m, 16, nx + dx, ny + dy, nz + dz, 0.8f, 4.2f * ease(hit * 1.8f), 0.55f * (1 - hit), 1 - hit * hit, 41, GOLD, VIOLET); if (click > 0 && click < 1) rays(m, 10, nx, ny, nz, 0.3f, 2.0f * ease(click * 1.6f), 0.30f * (1 - click), 1 - click, 43, VIOLET, GOLD);
        m.hold(-1);
    }
    /** The whirlpool that stands in the neck: its wall is dark, its lip bright and curled over; strands of light and pieces of the meadow run down it. */
    private static final float[] LONG = {0, 0.45f, 1.05f, 1.75f, 2.30f, 2.62f, 2.50f, 2.02f}, WIDE = {0.01f, 0.42f, 0.95f, 2.1f, 3.45f, 4.35f, 4.92f, 5.05f}, DEPTH = {0.98f, 0.85f, 0.68f, 0.48f, 0.26f, 0.06f, 0.02f, 0.20f};
    private static void funnel(MagicMesh m, float t, float x, float y, float z, float dx, float dy, float dz, float open) {
        float s = mix(0.25f, 1, open); for (int i = 0; i < 8; i++) ring(LONG[i] * s, WIDE[i] * (i < 2 ? 1 : open) * (1 + 0.025f * sin(t * 0.8f + i)), DEPTH[i], alpha(WHITE, i == 7 ? 0.45f : 1)); turned(m, x, y, z, dx, dy, dz, 24, 0, 0, 256, 48, 3, t * 0.045f, -0.16f);
        float ax = sx, ay = sy, az = sz, bx = fx, by = fy, bz = fz;
        for (int j = 0; j <= 18; j++) { float a = TAU * j / 18, c = cos(a) * WIDE[6] * open, d = sin(a) * WIDE[6] * open, w = 1 + 0.5f * sin(a * 3 + t * 0.9f), l = LONG[6] * s + 0.05f; at(x + dx * l + ax * c + bx * d, y + dy * l + ay * c + by * d, z + dz * l + az * c + bz * d, 0.17f * w, alpha(WHITE, 0.9f * open)); }
        strand(m, VIOLET, PALE);                                                   // the bright lip
        for (int i = 0; i < 9; i++) {                                              // strands of light out of the air, over the lip and down its inside
            float life = frac(t * 0.055f + i / 9f), h = clamp(life * 1.7f), q0 = clamp(life * 1.7f - 0.6f); if (h - q0 < 0.05f) continue; int count = 7;
            for (int j = 0; j <= count; j++) { float q = mix(q0, h, j / (float) count), w = 9.4f * (1 - q), air = Math.max(0, w - 6.4f); w = Math.min(6.4f, w); int k = (int) w; float f = w - k, r = mix(WIDE[k], WIDE[k + 1], f) * open * 0.96f + air * 0.75f, l = mix(LONG[k], LONG[k + 1], f) * s + 0.14f + 0.45f * air, a = TAU * i / 9 + 3.6f * q + t * 0.10f, c = cos(a) * r, d = sin(a) * r; at(x + dx * l + ax * c + bx * d, Math.max(0.1f, y + dy * l + ay * c + by * d), z + dz * l + az * c + bz * d, 0.30f * sin(PI * (j + 0.3f) / (count + 0.6f)) * (1 - 0.5f * q), alpha(WHITE, open)); }
            strand(m, i % 3 == 0 ? AMBER : VIOLET, i % 3 == 0 ? CREAM : PALE);
        }
        int k = m.some(12, 7); for (int i = 0; i < k; i++) {                       // turf and stones: off the ground, round the wall, into the neck
            float t0 = 18.5f + 15 * rnd(i, 101), g = (t - t0) / 9; if (g <= 0 || g >= 1) continue; float a = TAU * i / k + 2.8f * g * g, r0 = 4.4f + 1.6f * rnd(i, 103), gx = cos(a) * r0 * (1 - 0.3f * g), gz = 6.5f + sin(a) * r0 * (1 - 0.3f * g), h = smooth((g - 0.25f) / 0.75f), w = (1 - h) * 3.6f * open, l = 0.3f + 2.2f * (1 - h) * s, q = TAU * i / k + 5 * g, c = cos(q) * w, d = sin(q) * w, in = smooth(g * 1.7f);
            float X = mix(gx, x + dx * l + ax * c + bx * d, in), Y = Math.max(0.15f, mix(-0.2f + 1.6f * g, y + dy * l + ay * c + by * d, in)), Z = mix(gz, z + dz * l + az * c + bz * d, in), size = (0.65f + 0.6f * rnd(i, 105)) * smooth(g * 6) * (1 - 0.85f * h); look(q, g * 5 + i, g * 3); put(m, i % 2 == 0 ? FletcherModels.CLOD0 : FletcherModels.CLOD1, X, Y, Z, size, -99, 99, 0.25f * h, 0xFF6A40C0, 0);
        }
        back();
    }
}
