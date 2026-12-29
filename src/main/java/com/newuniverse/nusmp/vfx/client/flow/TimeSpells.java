package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.shade;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Time Magic: the look of {@link TimeFlow} (white and pale blue light, Roman numerals, arrow hands, gold), but every spell has a shape and a movement of its own.
 * Chrono Anastasis and Time Acceleration are TimeFlow's own drawings. Ticks and blocks, +x is forward, +z is right; nothing is made anew while drawing.
 */
final class TimeSpells extends MagicArt {
    private static final String[] PAGES = {"chrono_stasis", "grigora", "acceleration", "reversal", "stolen_time", "chrono_anastasis", "hourglass_step", "future_sight", "pendulum_ward", "age_breaker",
            "moment_reprise", "hourglass_storm", "stopwatch_strike", "borrowed_second", "frozen_instant", "dial_back", "slow_hour", "chrono_anastasis_ward"};
    private static final int WHITE = 0xFFFFFFFF, ICE = 0xFFB4CCFF, BLUE = 0xFF5A82F0, INK = 0xFF6478E6, DEEP = 0xFF28348C, STEEL = 0xFFB4C0EC, GOLD = 0xFFFFD86B, AMBER = 0xFFE09030, BRASS = 0xFF8A5510, CREAM = 0xFFFFF3C0;
    private static final float TAU = 6.2831853f, PI = 3.1415927f;

    @Override String[] pages() { return PAGES; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 4 -> stolen(m, t, dur, len);
            case 6 -> step(m, t, dur, len);
            case 9 -> ages(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case 1 -> grigora(m, t, dur, r);
            case 2 -> arms(m, t, dur);
            case 3 -> reversal(m, t, dur);
            case 5 -> TimeFlow.clock(m, t, dur, r, r * 0.5f + 6);
            case 7 -> future(m, t, dur);
            case 8 -> pendulum(m, t, dur, r);
            case 10 -> reprise(m, t, dur, r);
            case 11 -> { if (r < 2) strike(m, t, dur, 0, 0); else storm(m, t, dur, r); }       // a strike is sent at 1, the storm at 4 or 5
            case 12 -> stopwatch(m, t, dur);
            case 13 -> borrowed(m, t, dur);
            case 15 -> dialBack(m, t, dur, r);
            case 16 -> slowHour(m, t, dur, r);
            case 17 -> ward(m, t, dur, Math.round(r) - 1);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case 0, 1 -> stasis(m, t, dur, 0.6f * p);
            case 14 -> instant(m, t, dur, p);
            case 17 -> { int n = Math.round(p); if (n > 12) leave(m, t, dur, n - 12); else fall(m, t, dur, n); }
            default -> { return false; }
        }
        return true;
    }

    // ================================================================ solid pieces: everything is built in a frame of right, up and out
    private static final float[] B = new float[9], S = new float[9];
    private static void frame(float[] f, float rx, float ry, float rz, float ux, float uy, float uz) {
        float a = Math.max(1e-5f, len(rx, ry, rz)); rx /= a; ry /= a; rz /= a; a = rx * ux + ry * uy + rz * uz; ux -= rx * a; uy -= ry * a; uz -= rz * a; a = Math.max(1e-5f, len(ux, uy, uz)); ux /= a; uy /= a; uz /= a;
        f[0] = rx; f[1] = ry; f[2] = rz; f[3] = ux; f[4] = uy; f[5] = uz; f[6] = ry * uz - rz * uy; f[7] = rz * ux - rx * uz; f[8] = rx * uy - ry * ux;
    }
    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
    /** A tumbling frame for loose pieces. */
    private static void tumble(float[] f, float a, float b) { float c = cos(a), s = sin(a), d = cos(b), e = sin(b); frame(f, c * d, s, c * e, -s * d, c, -s * e); }
    /** A box round x y z with the half sides p q d; only the faces you can see. */
    private static void box(MagicMesh m, float[] f, float x, float y, float z, float p, float q, float d, int hi, int lo, float k) {
        if (k < 0.04f) return;
        for (int i = 0; i < 6; i++) {
            int a = i / 2 * 3, u = (a + 3) % 9, v = (a + 6) % 9; float s = i % 2 == 0 ? 1 : -1, ea = (a == 0 ? p : a == 3 ? q : d) * s, eu = u == 0 ? p : u == 3 ? q : d, ev = v == 0 ? p : v == 3 ? q : d, nx = f[a] * s, ny = f[a + 1] * s, nz = f[a + 2] * s, X = x + f[a] * ea, Y = y + f[a + 1] * ea, Z = z + f[a + 2] * ea;
            if ((m.eye(0) - X) * nx + (m.eye(1) - Y) * ny + (m.eye(2) - Z) * nz <= 0) continue;
            int c = alpha(shade(lo, hi, nx, ny, nz), k);
            for (int g = -1; g < 2; g += 2) for (int h = -1; h < 2; h += 2) m.node(X + f[u] * eu * g + f[v] * ev * h, Y + f[u + 1] * eu * g + f[v + 1] * ev * h, Z + f[u + 2] * eu * g + f[v + 2] * ev * h, 0.4f, 0.4f, c);
            m.net(MOON, false, 2);
        }
    }
    /** A straight bar in the plane of {@link #B} from x0 y0 to x1 y1 (right, up). */
    private static void bar(MagicMesh m, float x, float y, float z, float x0, float y0, float x1, float y1, float w, float d, int hi, int lo, float k) {
        float dx = x1 - x0, dy = y1 - y0, l = Math.max(1e-4f, (float) Math.sqrt(dx * dx + dy * dy)), a = (x0 + x1) / 2, b = (y0 + y1) / 2; dx /= l; dy /= l;
        for (int i = 0; i < 3; i++) { S[i] = B[i] * dy - B[i + 3] * dx; S[i + 3] = B[i] * dx + B[i + 3] * dy; S[i + 6] = B[i + 6]; }
        box(m, S, x + B[0] * a + B[3] * b, y + B[1] * a + B[4] * b, z + B[2] * a + B[5] * b, w, l / 2, d, hi, lo, k);
    }
    private static final String[] ROMAN = {"XII", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI"};
    /** A Roman hour, h high, cut out of light in the plane of {@link #B}. */
    private static void glyph(MagicMesh m, int hour, float x, float y, float z, float h, int hi, int lo, float k) {
        if (k < 0.04f || h < 0.05f) return; String s = ROMAN[hour % 12]; float w = 0; for (int i = 0; i < s.length(); i++) w += s.charAt(i) == 'I' ? 0.26f : 0.62f;
        float at = -w / 2 * h, e = h * 0.46f, d = h * 0.07f;
        for (int i = 0; i < s.length(); i++) { char c = s.charAt(i); float g = (c == 'I' ? 0.26f : 0.62f) * h, a = at + g * 0.14f, b = at + g * 0.86f, o = at + g / 2;
            if (c == 'I') bar(m, x, y, z, o, -e, o, e, 0.06f * h, d, hi, lo, k); else if (c == 'V') { bar(m, x, y, z, a, e, o, -e, 0.065f * h, d, hi, lo, k); bar(m, x, y, z, b, e, o, -e, 0.035f * h, d * 0.8f, hi, lo, k); } else { bar(m, x, y, z, a, e, b, -e, 0.065f * h, d, hi, lo, k); bar(m, x, y, z, a, -e, b, e, 0.035f * h, d * 0.8f, hi, lo, k); }
            at += g; }
        for (int i = -1; i < 2; i += 2) bar(m, x, y, z, -w / 2 * h, i * e, w / 2 * h, i * e, 0.032f * h, d * 1.15f, hi, lo, k);
    }
    /** A solid arrow hand: from x y z along the up of {@link #B}, its breadth along the right of it. */
    private static void arrow(MagicMesh m, float x, float y, float z, float l, float fat, int hi, int lo, float k) {
        if (k < 0.04f) return; float w = l * fat;
        bar(m, x, y, z, 0, -0.08f * l, 0, 0.80f * l, 0.10f * w, 0.09f * w, hi, lo, k); bar(m, x, y, z, -0.42f * w, 0.50f * l, 0.42f * w, 0.50f * l, 0.10f * w, 0.11f * w, hi, lo, k); bar(m, x, y, z, 0, 0.57f * l, 0, 0.62f * l, 0.24f * w, 0.14f * w, hi, lo, k); bar(m, x, y, z, 0, -0.05f * l, 0, 0.03f * l, 0.30f * w, 0.16f * w, hi, lo, k);
        for (int i = 0; i < 4; i++) { float a = i % 2 == 0 ? 1 : -1, n = i < 2 ? 1 : -1; int c = alpha(shade(lo, hi, B[0] * a * 0.6f + B[6] * n * 0.8f, B[1] * a * 0.6f + B[7] * n * 0.8f, B[2] * a * 0.6f + B[8] * n * 0.8f), k);
            for (int j = 0; j < 4; j++) { float r = j == 1 ? 0.62f * w * a : 0, u = (j == 0 ? 0.78f : j == 1 ? 0.70f : j == 2 ? 0.82f : 1) * l, o = j == 0 || j == 2 ? 0.17f * w * n : 0; if (j == 2) { r = 0; } m.node(x + B[0] * r + B[3] * u + B[6] * o, y + B[1] * r + B[4] * u + B[7] * o, z + B[2] * r + B[5] * u + B[8] * o, 0.4f, 0.4f, c); }
            m.net(MOON, false, 2); }
    }
    /** A sharp splinter: a long diamond of four faces. */
    private static void splinter(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float back, float fore, float w, float turn, int hi, int lo, float k) {
        if (k < 0.04f) return; frame(S, -dz + 0.001f, 0.3f * sin(turn), dx, dx, dy, dz); dx = S[3]; dy = S[4]; dz = S[5]; float c = cos(turn), s = sin(turn);
        for (int i = 0; i < 4; i++) { float a = i * PI / 2, b = a + PI / 2, g0 = (cos(a) * c - sin(a) * s) * w, h0 = (sin(a) * c + cos(a) * s) * w * 0.45f, g1 = (cos(b) * c - sin(b) * s) * w, h1 = (sin(b) * c + cos(b) * s) * w * 0.45f, nx = S[0] * (g0 + g1) + S[6] * (h0 + h1) * 3, ny = S[1] * (g0 + g1) + S[7] * (h0 + h1) * 3, nz = S[2] * (g0 + g1) + S[8] * (h0 + h1) * 3, l = Math.max(1e-4f, len(nx, ny, nz));
            if (nx * (m.eye(0) - x) + ny * (m.eye(1) - y) + nz * (m.eye(2) - z) < 0) continue; int q = alpha(shade(lo, hi, nx / l, ny / l, nz / l), k);
            m.node(x - dx * back, y - dy * back, z - dz * back, 0.4f, 0.4f, q); m.node(x + S[0] * g0 + S[6] * h0, y + S[1] * g0 + S[7] * h0, z + S[2] * g0 + S[8] * h0, 0.4f, 0.4f, q); m.node(x + S[0] * g1 + S[6] * h1, y + S[1] * g1 + S[7] * h1, z + S[2] * g1 + S[8] * h1, 0.4f, 0.4f, q); m.node(x + dx * fore, y + dy * fore, z + dz * fore, 0.4f, 0.4f, q); m.net(MOON, false, 2); }
    }

    // ---------------------------------------------------------------- light
    private static void line(MagicMesh m, boolean light, float ax, float ay, float az, float bx, float by, float bz, float w, int a, int b) { if ((a >>> 24) + (b >>> 24) < 6) return; m.point(ax, ay, az, w, a); m.point(bx, by, bz, w, b); m.ribbon(SOFT, light, 0, 0.5f); }
    /** A glow that shows by plain day: colour laid over the picture first, light on top of it. */
    private static void glow(MagicMesh m, float x, float y, float z, float r, int c, float k) { if (k < 0.03f) return; m.sprite(SOFT, false, x, y, z, r, 0, alpha(c, 0.45f * k)); m.sprite(SOFT, true, x, y, z, r * 0.8f, 0, alpha(c, 0.8f * k)); m.sprite(SOFT, true, x, y, z, r * 0.3f, 0, alpha(WHITE, k)); }
    /** A ring on the ground, soft at both edges. */
    private static void band(MagicMesh m, boolean light, float x, float y, float z, float r, float w, int c) { if (r < 0.02f || c >>> 24 < 4) return; m.ring(0, Math.max(0.001f, r - w), alpha(c, 0)); m.ring(0, r, c); m.ring(0, r + w * 0.5f, alpha(c, 0)); TimeFlow.plain(m, light, x, y, z, 0, 1, 0, m.some(40, 16), EVEN); }
    /** A low wall of light standing on a circle. */
    private static void wall(MagicMesh m, float x, float y, float z, float r, float h, int c) { if (c >>> 24 < 4) return; m.ring(0, r, c); m.ring(h * 0.25f, r, alpha(c, 0.45f)); m.ring(h, r * 1.01f, alpha(c, 0)); TimeFlow.plain(m, true, x, y, z, 0, 1, 0, m.some(40, 16), EVEN); }
    /** A clod of earth. */
    private static void clod(MagicMesh m, float x, float y, float z, float s, int i, float turn, float k) { tumble(S, i * 1.7f + turn, i * 2.9f + turn * 0.6f); box(m, S, x, y, z, s, s * 0.8f, s * 0.9f, i % 3 == 0 ? 0xFF7FAE52 : 0xFF9A7350, i % 3 == 0 ? 0xFF3F6528 : 0xFF543A24, k * debris(m, x, y, z)); }

    // ================================================================ 1 Chrono Stasis: a glass ball; its ribbon of numerals runs slower and slower and is locked with a clasp of gold
    private static void stasis(MagicMesh m, float t, float dur, float r) {
        float lock = Math.min(14, dur * 0.4f), back = clamp((t - dur + 10) / 10), close = ease(t / 8), clang = t < lock ? 0 : clamp(1 - (t - lock) / 6), left = 1 - smooth(back), yaw = (float) Math.atan2(m.eye(2), m.eye(0)) - 0.35f, tilt = 0.36f, run = t < lock ? 1 - (1 - t / lock) * (1 - t / lock) : 1;
        if (len(m.eye(0), 0, m.eye(2)) < r * 1.3f) { yaw = 2.2f; left *= 0.55f; }                 // the one inside looks out
        for (int part = -1; part <= 1; part += 2) {
            TimeFlow.strip(m, part, NUMERALS, false, 32, INK, BLUE, 0, 0, 0, sin(tilt) * cos(yaw), cos(tilt), sin(tilt) * sin(yaw), r * 1.24f, r * 1.24f, 0, 2.4f + 4 * back, Math.max(0.03f, smooth((t - 1) / 7) * (1 - smooth(back))), r * 0.14f, 48, run * 1.6f, smooth(left * 4), 0.6f * clang);
            if (part < 0 && close > 0.2f) glass(m, r, close, clang, left);
        }
        float on = smooth((t - lock + 3) / 3) * left; if (on < 0.04f) return;                        // the clasp drops on the ribbon where you look at it
        float a = yaw + 0.35f, ny = -cos(a - yaw) * sin(tilt) / cos(tilt), l = len(cos(a), ny, sin(a)), R = r * (1.27f + 0.7f * (1 - on)), x = cos(a) / l * R, y = ny / l * R, z = sin(a) / l * R;
        frame(B, -sin(a), 0, cos(a), sin(tilt) * cos(yaw), cos(tilt), sin(tilt) * sin(yaw)); box(m, B, x, y, z, r * 0.075f, r * 0.21f, r * 0.05f, CREAM, AMBER, on); box(m, B, x + cos(a) * r * 0.04f, y, z + sin(a) * r * 0.04f, r * 0.13f, r * 0.10f, r * 0.05f, GOLD, BRASS, on);
        glow(m, x, y, z, r * (0.3f + 0.6f * clang), GOLD, on * (0.25f + 0.75f * clang)); m.halo(0, 0, 0, r * 0.98f, r * 1.2f, alpha(ICE, 0.5f * clang));
    }
    private static void glass(MagicMesh m, float r, float close, float clang, float left) {
        float foot = (float) Math.acos(clamp(1 / r)), top = Math.max(foot + 0.02f, PI * close);
        for (int pass = 0; pass < 3; pass++) {
            for (int i = 0, n = m.some(pass == 2 ? 10 : 15, 6); i <= n; i++) { float g = Math.min(top, mix(foot, PI, i / (float) n)); m.ring(-cos(g) * r * (1 - 0.012f * pass), Math.max(0.001f, sin(g) * r * (1 - 0.012f * pass)), pass == 0 ? alpha(0xFF6E9AF0, 0.85f * left) : pass == 1 ? alpha(0xFFA8C8FF, (0.42f + 0.4f * clang) * left) : alpha(0xFF86AEF2, 0.17f * left)); }
            TimeFlow.plain(m, pass == 1, 0, 0, 0, 0, 1, 0, m.some(pass == 2 ? 24 : 36, 14), pass == 2 ? EVEN : RIM);
        }
        if (close < 0.98f) band(m, true, 0, -cos(top) * r, 0, Math.max(0.02f, sin(top) * r), 0.08f, alpha(WHITE, 0.9f * left));
        float dx = m.eye(0), dz = m.eye(2), h = Math.max(0.01f, len(dx, 0, dz)), lit = left * clamp((close - 0.7f) * 4);
        for (int k = 0; k < 2; k++) m.sprite(SOFT, true, (dx * 0.72f + dz * 0.4f) / h * r, r * 0.46f, (dz * 0.72f - dx * 0.4f) / h * r, r * (k == 0 ? 0.40f : 0.18f), 0, alpha(k == 0 ? ICE : WHITE, lit * (k == 0 ? 0.45f : 0.9f)));
    }

    // ================================================================ 2 Grigora: numerals as tall as a man run out from the feet and stop dead; everything in the air stands still
    private static void grigora(MagicMesh m, float t, float dur, float r) {
        float out = ease(t / 6), go = clamp((t - dur + 8) / 8), left = 1 - smooth(go), clang = t < 6 ? 0 : clamp(1 - (t - 6) / 7), R = mix(0.8f, r * 0.94f, out) + 1.6f * go * go, h = 1.9f * (0.3f + 0.7f * out);
        band(m, false, 0, 0.04f, 0, R, 1.3f, alpha(0xFF8FB2FF, 0.55f * left)); band(m, true, 0, 0.05f, 0, R, 0.22f, alpha(ICE, left)); wall(m, 0, 0.05f, 0, R, 0.8f + 1.2f * clang, alpha(BLUE, (0.5f + 0.4f * clang) * left));
        for (int i = 0; i < 12; i++) { float a = TAU * (i + 0.5f) / 12, x = cos(a) * R, z = sin(a) * R, y = h * 0.5f + 0.08f + 0.05f * clang * sin(t * 6 + i), side = (m.eye(0) - x) * cos(a) + (m.eye(2) - z) * sin(a) > 0 ? -1 : 1;
            frame(B, -sin(a) * side, 0, cos(a) * side, 0, 1, 0); m.halo(x, y, z, 0.25f, h * 0.75f, alpha(BLUE, (0.45f + 0.5f * clang) * left)); glyph(m, i, x, y, z, h, WHITE, INK, left);
            if (t < 11) line(m, true, cos(a) * 0.8f, 0.4f, sin(a) * 0.8f, x * 0.96f, 0.7f, z * 0.96f, 0.10f, alpha(ICE, 0), alpha(ICE, 0.8f * (1 - t / 11))); }
        for (int i = 0, n = m.some(46, 14); i < n; i++) {                                            // what the blow threw up hangs where it was
            float a = i * 2.39996f, d = r * (0.28f + 0.62f * (float) Math.sqrt(rnd(i, 11))), f = ease((t - d * 0.5f) / 5), Y = (0.25f + 1.9f * rnd(i, 12)) * f - 0.05f * go * go * 40; if (f <= 0) continue; clod(m, cos(a) * d, Math.max(0.05f, Y), sin(a) * d, 0.05f + 0.07f * rnd(i, 13), i, f * 2, left);
            if (i % 2 == 0) { float b = a + 0.4f, e = d * 1.02f, q = 0.3f + 1.6f * rnd(i, 14); line(m, true, cos(b) * e, q * f, sin(b) * e, cos(b) * e, (q + 0.22f) * f, sin(b) * e, 0.02f, alpha(WHITE, 0.9f * left), alpha(WHITE, 0.9f * left)); } }
    }

    // ================================================================ 3 Time Acceleration: kept as the owner likes it, the ribbons round both arms (in the game TimeArms hangs them on the arms)
    private static void arms(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 8) / 8), on = Math.max(0.03f, smooth(t / 6) * smooth(left * 1.2f)), u = Math.min(t, 45), turn = t * 0.16f + 0.0065f * u * u;
        if (t < 26) { float go = ease(t / 26), k = smooth(t / 2) * (1 - smooth((t - 14) / 12)); for (int o = 0; o < 2; o++) { float R = 1.7f + (o == 0 ? 2.6f : 1.4f) * go; TimeFlow.numerals(m, 0, o == 0 ? 0.25f : 0.62f, 0, 0, -1, 0, R, R, 0, 0.6f, Math.max(0.03f, smooth(t / 4)), -0.17f + 0.05f * o, 44, (o == 0 ? -1 : 1) * t * (0.10f + 0.016f * t), k, 0.5f * k); }      // the hours race round the caster and are flung off: seen from their own eyes too, under the line of aim
            for (int i = 0; i < 16; i++) { float v = clamp((t - 0.7f * (i & 7)) / 11), a = TAU * i / 16 + 0.1f, R = 1.6f + 5 * v, e = sin(PI * v); if (e > 0.02f) line(m, true, cos(a) * R, 0.12f, sin(a) * R, cos(a) * (R + 1.6f * e), 0.12f, sin(a) * (R + 1.6f * e), 0.05f, alpha(BLUE, 0), alpha(i % 3 == 0 ? CREAM : ICE, e)); } }
        for (int a = -1; a < 2; a += 2) TimeFlow.numerals(m, 0, 0.80f, 0.37f * a, 0, 1, 0, 0.215f, 0.215f, 0.215f, -turn * 1.5f * a, 2.2f * on, 0.066f, 26, 0, smooth(left * 4), 0);
    }

    // ================================================================ 4 Time Reversal: the broken pieces fly home on bent paths and click together
    private static void reversal(MagicMesh m, float t, float dur) {
        float end = smooth((t - dur + 7) / 7), done = clamp((t - 27) / 3) * (1 - end);
        for (int i = 0; i < 27; i++) {
            int gx = i % 3 - 1, gz = i / 3 % 3 - 1, gy = i / 9 - 1; float T0 = 1.5f + i * 0.62f + rnd(i, 21), f = clamp((t - T0) / 9), a = i * 2.39996f + 0.4f, d = 3.6f + 2.6f * rnd(i, 22), q = f * f * (3 - 2 * f), b = a + 1.3f * q * (1 - q) * 4 * 0.45f, s = mix(0.27f, 0.5f, q);
            float x = mix(cos(b) * d, gx, q), z = mix(sin(b) * d, gz, q), y = mix(0.2f, gy + 0.5f, q) + (2.4f + rnd(i, 23)) * 4 * q * (1 - q) * 0.6f, spin = (1 - q) * (5 + 3 * rnd(i, 24)), hit = t - T0 - 9; if (gy < 0 && f >= 1) continue;
            tumble(S, spin, spin * 0.7f); int hi = i % 4 == 0 ? 0xFF9A9AA6 : i % 4 == 1 ? 0xFFB6B6BE : 0xFFA6A6AC; box(m, S, x, y, z, s, s, s, hi, 0xFF55555F, f < 1 ? 1 : 1 - end);
            if (f > 0 && f < 1) { float p = Math.max(0, q - 0.16f), B2 = a + 1.3f * p * (1 - p) * 1.8f, X = mix(cos(B2) * d, gx, p), Z = mix(sin(B2) * d, gz, p), Y = mix(0.2f, gy + 0.5f, p) + (2.4f + rnd(i, 23)) * 2.4f * p * (1 - p); m.halo(x, y, z, 0.6f, s * 2.4f, alpha(BLUE, 0.55f)); line(m, true, X, Y, Z, x, y, z, s * 0.9f, alpha(BLUE, 0), alpha(ICE, 0.75f)); }
            if (hit >= 0 && hit < 6) seams(m, gx, gy + 0.5f, gz, 0.505f, 0.035f, alpha(WHITE, 1 - hit / 6), alpha(BLUE, 1 - hit / 6));
        }
        if (done > 0) { seams(m, 0, 1, 0, 1.52f, 0.06f, alpha(WHITE, done), alpha(BLUE, done)); m.halo(0, 1, 0, 2, 3.4f, alpha(ICE, 0.7f * done * (1 - clamp((t - 30) / 6)))); }
        for (int i = 0, n = m.some(40, 12); i < n; i++) { float f = frac(t * 0.045f + rnd(i, 25)), a = i * 2.39996f + f, d = 1.6f + 5 * (1 - f) * rnd(i, 26); if (t > 28) break; clod(m, cos(a) * d, 0.1f + 0.9f * f * (1 - f) * 2, sin(a) * d, 0.05f, i, f * 6, smooth(f * 5) * smooth((1 - f) * 5)); }
    }
    /** The twelve edges of a cube (the top is 2 high at most, so the big one is flat at its foot). */
    private static void seams(MagicMesh m, float x, float y, float z, float s, float w, int c, int g) {
        float sy = s > 1 ? 1.01f : s;
        for (int i = 0; i < 12; i++) { int a = i / 4; float p = i % 2 == 0 ? -1 : 1, q = i / 2 % 2 == 0 ? -1 : 1, ax = a == 0 ? -1 : p, bx = a == 0 ? 1 : p, ay = a == 1 ? -1 : a == 0 ? p : q, by = a == 1 ? 1 : ay, az = a == 2 ? -1 : q, bz = a == 2 ? 1 : q;
            for (int o = 0; o < 2; o++) line(m, o == 0, x + ax * s, y + ay * sy, z + az * s, x + bx * s, y + by * sy, z + bz * s, o == 0 ? w * 3.5f : w, o == 0 ? g : c, o == 0 ? g : c); }
    }

    // ================================================================ 5 Stolen Time: a clock hand cuts like a blade, a slice of the hours comes loose and is pulled in
    private static void stolen(MagicMesh m, float t, float dur, float len) {
        float cut = ease((t - 0.3f) / 3.6f), a1 = mix(-1.15f, 1.1f, cut), pull = smooth((t - 5) / (dur - 5.6f)), end = 1 - smooth((t - dur + 1.5f) / 1.5f), a0 = mix(-1.15f, -0.25f, pull), top = mix(a1, 0.25f, pull), R = mix(len, 0.5f, pull * pull), r0 = mix(1.0f, 0.2f, pull), roll = 0.24f, low = -0.55f; int n = m.some(26, 10);
        for (int pass = 0; pass < 3; pass++) {                                                       // the slice: deep blue, its edge white, light over it
            for (int i = 0; i <= n; i++) { float f = i / (float) n, a = mix(a0, top, f), c = cos(a), s = sin(a), tip = Math.min(1, Math.min(f, 1 - f) * 8 + (pull > 0 ? 0.6f : f > 0.5f ? 1 : 0)); for (int j = 0; j < 4; j++) { float r = pass == 1 ? R * (j == 0 ? 0.86f : j == 1 ? 0.95f : j == 2 ? 0.99f : 1.03f) : mix(r0, R, j / 3f), k = pass == 1 ? (j == 0 || j == 3 ? 0 : 1) : (0.15f + 0.85f * j / 3f) * (pass == 0 ? 0.62f : 0.35f); m.node(c * r, low + s * r * roll, s * r, 0.5f, 0.5f, alpha(pass == 0 ? DEEP : pass == 1 ? WHITE : BLUE, k * tip * end)); } }
            m.net(SOFT, pass == 2, 4);
        }
        for (int i = 0; i <= 24; i++) { float a = mix(-1.15f, 1.1f, i / 24f); if (a > a1 || a < a0 || a > top) continue; float c = cos(a), s = sin(a), l = i % 4 == 2 ? 0.80f : 0.88f; line(m, false, c * R * l, low + 0.02f + s * R * l * roll, s * R * l, c * R * 0.95f, low + 0.02f + s * R * 0.95f * roll, s * R * 0.95f, (i % 4 == 2 ? 0.045f : 0.02f) * R / len, alpha(WHITE, end), alpha(WHITE, end)); }
        for (int i = 0; i < 4; i++) { float a = -0.78f + i * 0.5236f; if (a > a1 || a > top || a < a0 - 0.2f) continue; float c = cos(a), s = sin(a), r = R * 0.68f; frame(B, -s, c * roll, c, c, s * roll, s); glyph(m, 11 + i, c * r, low + 0.06f + s * r * roll, s * r, 0.62f * R / len, WHITE, ICE, end); }
        float c = cos(a1), s = sin(a1), k = 1 - smooth((t - 5) / 2); frame(B, -s, -c * roll, c, c, s * roll, s); arrow(m, c * 0.7f, low + 0.03f + s * 0.7f * roll, s * 0.7f, len - 0.6f, 0.17f, CREAM, AMBER, k); if (k > 0.03f && t < 6) glow(m, c * len, low + s * len * roll, s * len, 0.9f, GOLD, k * (1 - cut * 0.5f));
        if (t > 4.5f) for (int i = 0; i < 9; i++) { float a = mix(-1.0f, 1.0f, i / 8f), f = frac(t * 0.12f + i * 0.37f), r = mix(len, 0.6f, f), q = Math.min(len, r + 1.1f); line(m, true, cos(a) * q, low + sin(a) * q * roll, sin(a) * q, cos(a) * r, low + sin(a) * r * roll, sin(a) * r, 0.035f, alpha(GOLD, 0), alpha(GOLD, end)); }
        if (pull > 0.5f) glow(m, 0.5f, low, 0.15f, 0.8f, GOLD, (pull - 0.5f) * 2 * end);
    }

    // ================================================================ 7 Hourglass Step: the body turns to sand, runs over through a narrow neck and is built up again from the feet
    /** Middle and half sides of the six boxes of a player who looks along +x, feet at 0. */
    private static final float[] BODY = {0, 1.75f, 0, 0.25f, 0.25f, 0.25f, 0, 1.125f, 0, 0.125f, 0.375f, 0.25f, 0, 1.125f, -0.375f, 0.125f, 0.375f, 0.125f, 0, 1.125f, 0.375f, 0.125f, 0.375f, 0.125f, 0, 0.375f, -0.125f, 0.125f, 0.375f, 0.125f, 0, 0.375f, 0.125f, 0.125f, 0.375f, 0.125f};
    private static void sandMan(MagicMesh m, float x, float y, float to, float k) {
        frame(B, 0, 0, 1, 0, 1, 0);
        for (int i = 0; i < 36; i += 6) { float lo = BODY[i + 1] - BODY[i + 4], hi = Math.min(to, BODY[i + 1] + BODY[i + 4]); if (hi <= lo + 0.01f) continue; box(m, B, x + BODY[i], y + (lo + hi) / 2, BODY[i + 2], BODY[i + 5] + 0.03f, (hi - lo) / 2 + 0.01f, BODY[i + 3] + 0.03f, 0xFFFFE39A, 0xFFC4822C, k); }
    }
    private static void step(MagicMesh m, float t, float dur, float len) {
        float gone = 2.05f * (1 - clamp((t - 0.5f) / 6)), built = 2.05f * clamp((t - 6) / 6.5f), shed = smooth((t - 14) / 3.5f);
        if (gone > 0.02f) sandMan(m, 0, -1, gone, 1); if (built > 0.02f) sandMan(m, len, -1, built, 1 - shed);
        m.halo(0, 0, 0, 0.8f, 1.7f, alpha(GOLD, 0.8f * clamp(gone))); m.halo(len, 0, 0, 0.8f, 1.9f, alpha(GOLD, 0.8f * clamp(built) * (1 - shed)));
        for (int i = 0, n = m.some(230, 60); i < n; i++) {
            int b = i % 9 < 2 ? 0 : i % 9 < 4 ? 6 : i % 9 == 4 ? 12 : i % 9 == 5 ? 18 : i % 2 == 0 ? 24 : 30; float h = BODY[b + 1] + BODY[b + 4] * (2 * rnd(i, 31) - 1), px = BODY[b + 3] * (2 * rnd(i, 32) - 1), pz = BODY[b + 2] + BODY[b + 5] * (2 * rnd(i, 33) - 1), T = (t - 0.5f - (2 - h) * 3 + rnd(i, 34)) / 6.2f; if (T <= 0 || T >= 1.02f) continue;
            float q = smooth(T), neck = Math.abs(2 * q - 1), y = mix(h, 2 - h, q), x = mix(px, len + px, q), lift = 0.55f * (1 - neck * neck); neck = 0.10f + 0.90f * neck * neck; y = -1 + 1 + (y - 1) * neck + lift * 0.4f; float swirl = i + q * 7; tumble(S, swirl, i); float s = 0.032f + 0.03f * rnd(i, 35);
            box(m, S, x, y + 0.07f * sin(swirl) * (1 - neck), pz * neck + 0.09f * cos(swirl), s, s, s, i % 3 == 0 ? WHITE : 0xFFFFE08A, 0xFFD08A28, 1);
        }
        float a = clamp(t / 4) * (1 - smooth((t - 11) / 3)), f0 = clamp((t - 5) / 7), f1 = clamp(t / 6);
        for (int o = 0; o < 2; o++) { for (int i = 0; i <= 14; i++) { float q = mix(f0, f1, i / 14f), n = Math.abs(2 * q - 1); m.point(len * q, 0.22f * (1 - n * n), 0, (0.10f + 0.55f * n * n) * (o == 0 ? 1.5f : 0.55f), alpha(o == 0 ? AMBER : GOLD, a * (o == 0 ? 0.5f : 0.85f) * Math.min(1, Math.min(i, 14 - i) / 4f))); } m.ribbon(SOFT, o == 1, 0, 0.5f); }
        if (t > 12.5f) { float f = clamp((t - 12.5f) / 5); band(m, true, len, -0.96f, 0, 0.4f + 2 * ease(f), 0.6f, alpha(GOLD, 1 - f)); for (int i = 0; i < 40; i++) { float g = i * 2.39996f, d = 0.35f + (0.6f + 0.8f * rnd(i, 36)) * ease(f), y = Math.max(-0.96f, -1 + 2 * rnd(i, 37) - 1.8f * f * f); tumble(S, i + f, i); box(m, S, len + cos(g) * d, y, sin(g) * d, 0.04f, 0.04f, 0.04f, 0xFFFFE08A, 0xFFD08A28, 1 - f * f); } }
        band(m, false, 0, -0.97f, 0, 0.45f, 0.45f, alpha(0xFFE8B850, clamp(t / 6) * (1 - smooth((t - 13) / 5))));
    }

    // ================================================================ 8 Borrowed Future: three bodies of light do what you will do, a moment ahead
    private static void body(MagicMesh m, float x, float y, float z, float yaw, float swing, float strike, float k) {
        if (k < 0.04f) return; float fx = cos(yaw), fz = sin(yaw); m.halo(x, y + 1, z, 0.5f, 1.8f, alpha(BLUE, 0.6f * k));
        for (int i = 0; i < 36; i += 6) {
            float g = i == 12 ? swing * 0.8f : i == 18 ? mix(-swing * 0.8f, 1.7f, strike) : i == 24 ? -swing : i == 30 ? swing : 0, top = BODY[i + 1] + (i > 6 ? BODY[i + 4] : 0), h = i > 6 ? BODY[i + 4] : 0, s = sin(g), c = cos(g), px = x - fz * BODY[i + 2] + fx * s * h, pz = z + fx * BODY[i + 2] + fz * s * h, py = y + top - c * h;
            frame(B, -fz, 0, fx, -fx * s, c, -fz * s); float w = BODY[i + 5], v = BODY[i + 4], d = BODY[i + 3];
            for (int j = 0; j < 6; j++) { int a = j / 2 * 3, u = (a + 3) % 9, e = (a + 6) % 9; float q = j % 2 == 0 ? 1 : -1, ea = (a == 0 ? w : a == 3 ? v : d) * q, eu = u == 0 ? w : u == 3 ? v : d, ev = e == 0 ? w : e == 3 ? v : d, X = px + B[a] * ea, Y = py + B[a + 1] * ea, Z = pz + B[a + 2] * ea; if (((m.eye(0) - X) * B[a] + (m.eye(1) - Y) * B[a + 1] + (m.eye(2) - Z) * B[a + 2]) * q <= 0) continue;
                for (int r = -1; r < 2; r += 2) for (int o = -1; o < 2; o += 2) m.node(X + B[u] * eu * r + B[e] * ev * o, Y + B[u + 1] * eu * r + B[e + 1] * ev * o, Z + B[u + 2] * eu * r + B[e + 2] * ev * o, 0.5f, 0.5f, alpha(shade(0xFF5F86F0, 0xFFE4EEFF, B[a] * q, B[a + 1] * q, B[a + 2] * q), 0.72f * k)); m.net(SOFT, false, 2);
                for (int r = -1; r < 2; r += 2) { line(m, true, X + B[u] * eu * r - B[e] * ev, Y + B[u + 1] * eu * r - B[e + 1] * ev, Z + B[u + 2] * eu * r - B[e + 2] * ev, X + B[u] * eu * r + B[e] * ev, Y + B[u + 1] * eu * r + B[e + 1] * ev, Z + B[u + 2] * eu * r + B[e + 2] * ev, 0.022f, alpha(WHITE, k), alpha(WHITE, k)); line(m, true, X - B[u] * eu + B[e] * ev * r, Y - B[u + 1] * eu + B[e + 1] * ev * r, Z - B[u + 2] * eu + B[e + 2] * ev * r, X + B[u] * eu + B[e] * ev * r, Y + B[u + 1] * eu + B[e + 1] * ev * r, Z + B[u + 2] * eu + B[e + 2] * ev * r, 0.022f, alpha(WHITE, k), alpha(WHITE, k)); } }
        }
    }
    private static void future(MagicMesh m, float t, float dur) {
        if (t < 46) {
            float out = ease(t / 9) * (1 - smooth((t - 36) / 9)), k = smooth(t / 3) * (1 - smooth((t - 41) / 4));
            for (int i = 0; i < 3; i++) { float a = i == 0 ? -0.72f : i == 1 ? 0.72f : PI, d = 2.7f * out, run = out < 0.98f ? sin(t * 1.1f + i) * 0.8f : 0.1f * sin(t * 0.3f), T = t - 13 - 7 * i, hit = clamp(T / 2) * (1 - clamp((T - 5) / 5)), x = cos(a) * d + 0.4f * hit, z = sin(a) * d; body(m, x, 0, z, i == 2 ? 0 : 0, run, hit, k);
                for (int g = 1; g < 4 && out < 0.98f; g++) line(m, true, x * (1 - 0.3f * g), 0.4f * g, z * (1 - 0.3f * g), x, 0.4f * g + 0.1f, z, 0.05f, alpha(BLUE, 0), alpha(ICE, 0.8f * k));
                if (T > 0 && T < 6) { for (int j = 0; j <= 10; j++) { float g = mix(1.5f, -1.2f, clamp(T / 2.2f) * j / 10f); m.point(x + 0.35f + 1.25f * cos(g), 1.35f + 1.05f * sin(g), z + 0.3f - 0.3f * j / 10f, 0.17f * sin(PI * j / 10f) + 0.01f, alpha(WHITE, k * (1 - T / 6) * (0.2f + 0.8f * j / 10f))); } m.ribbon(SOFT, true, 0, 0.5f); } }
            if (t < 8) { band(m, true, 0, 0.05f, 0, 0.4f + 2.4f * ease(t / 8), 0.5f, alpha(BLUE, 1 - t / 8)); }
            if (t > 40) glow(m, 0, 1.1f, 0, 1.3f, ICE, (t - 40) / 6 * 0.7f * clamp((m.eye(0) * m.eye(0) + m.eye(2) * m.eye(2) - 1)));
        } else { float q = (t - 46) % 38; if (q < 12 && t < dur - 10) body(m, 1.3f * ease(q / 9), 0, 0.9f, 0, sin(q) * 0.8f, clamp((q - 6) / 3), 0.55f * (1 - q / 12)); }        // now and then one more runs ahead
    }

    // ================================================================ 9 Pendulum Ward: one great pendulum swings over you
    private static void pendulum(MagicMesh m, float t, float dur, float r) {
        float up = 8.2f, L = 5.35f * ease(t / 5), left = 1 - smooth((t - dur + 7) / 7), g = 1.05f * cos(TAU * t / 40), way = 1.05f + t * 0.010f, dx = cos(way), dz = sin(way), k = smooth(t / 3) * left, x = dx * sin(g) * L, y = up - cos(g) * L, z = dz * sin(g) * L;
        band(m, true, 0, 0.05f, 0, r, 0.5f, alpha(BLUE, 0.7f * k)); band(m, false, 0, 0.04f, 0, r, 0.12f, alpha(WHITE, 0.8f * k));
        for (int o = 0; o < 3; o++) {                                                                // the wake of the swing: a broad blade of light
            for (int i = 0; i <= 18; i++) { float T = Math.max(0, t - i * 0.55f), a = 1.05f * cos(TAU * T / 40), W = 1.05f + T * 0.010f, l = 5.35f * ease(T / 5); m.point(cos(W) * sin(a) * l, up - cos(a) * l, sin(W) * sin(a) * l, (o == 0 ? 0.95f : o == 1 ? 0.6f : 0.12f) * (1 - i / 19f), alpha(o == 0 ? BLUE : o == 1 ? ICE : WHITE, k * (o == 0 ? 0.55f : 0.7f) * (1 - i / 18f))); }
            m.ribbon(SOFT, o > 0, 0, 0.5f); }
        for (int p = 0; p < 4; p++) { float T = t - 10 - 20 * p; if (T < 0 || T > 17) continue; float f = T / 17;   // every pass through the middle: its arc stays for a moment, a wave runs over the grass
            float W = 1.05f + (10 + 20 * p) * 0.010f; for (int i = 0; i <= 20; i++) { float a = mix(-1.05f, 1.05f, i / 20f); m.point(cos(W) * sin(a) * 5.35f, up - cos(a) * 5.35f, sin(W) * sin(a) * 5.35f, 0.05f + 0.10f * (1 - f), alpha(GOLD, k * (1 - f) * sin(PI * (i + 0.5f) / 21))); } m.ribbon(SOFT, true, 0, 0.5f);
            float R = r * ease(T / 12); band(m, true, 0, 0.07f, 0, R, 1.6f, alpha(ICE, 0.85f * (1 - f) * left)); wall(m, 0, 0.05f, 0, R, 0.9f * (1 - f), alpha(BLUE, 0.8f * (1 - f) * left)); for (int i = 0, n = m.some(26, 8); i < n; i++) { float a = i * 2.39996f, Y = 1.3f * rnd(i, 42) * 4 * f * (1 - f); clod(m, cos(a) * R * 0.97f, 0.05f + Y, sin(a) * R * 0.97f, 0.05f + 0.05f * rnd(i, 43), i, T * 0.4f, (1 - f) * left); } }
        frame(B, dx * cos(g), sin(g), dz * cos(g), -dx * sin(g), cos(g), -dz * sin(g));
        bar(m, x, y, z, 0, 0.3f, 0, L, 0.055f, 0.055f, CREAM, AMBER, k); bar(m, x, y, z, -0.24f, 1.05f, 0.24f, 1.05f, 0.06f, 0.09f, GOLD, BRASS, k); tumble(S, 0, way); box(m, S, 0, up, 0, 0.34f, 0.12f, 0.22f, GOLD, BRASS, k); glow(m, 0, up, 0, 0.9f, GOLD, 0.7f * k);
        m.halo(x, y, z, 0.6f, 2.1f, alpha(GOLD, 0.75f * k)); m.lamp(0.4f, 0.8f, -0.3f, -0.25f, alpha(BRASS, k)); float R = 0.86f * smooth(t / 4);
        m.ring(-0.20f, 0.001f, alpha(CREAM, k)); m.ring(-0.20f, R * 0.42f, alpha(CREAM, k)); m.ring(-0.13f, R * 0.50f, alpha(AMBER, k)); m.ring(-0.16f, R * 0.74f, alpha(GOLD, k)); m.ring(0, R, alpha(CREAM, k)); m.ring(0.16f, R * 0.74f, alpha(GOLD, k)); m.ring(0.13f, R * 0.50f, alpha(AMBER, k)); m.ring(0.20f, R * 0.42f, alpha(CREAM, k)); m.ring(0.20f, 0.001f, alpha(CREAM, k)); m.turned(MOON, false, x, y, z, B[6], B[7], B[8], m.some(22, 12), 0, 0, 0.4f, 0.4f, 0, LAMP);
        glow(m, x + B[6] * 0.25f * (m.eye(0) * B[6] + m.eye(2) * B[8] > 0 ? 1 : -1), y, z + B[8] * 0.25f * (m.eye(0) * B[6] + m.eye(2) * B[8] > 0 ? 1 : -1), 0.4f, ICE, 0.8f * k);
    }

    // ================================================================ 10 Age Breaker: a clock hand torn off flies as a lance; what lies under its way grows old
    private static void ages(MagicMesh m, float t, float dur, float len) {
        float low = -1.58f, f = clamp((t - 2) / 5), tip = mix(2.4f, len, f), left = 1 - smooth((t - dur + 6) / 6), T = t - 7; int n = m.some(22, 8); float to = f <= 0 ? 0 : tip - 0.6f;
        if (f > 0) {
            for (int i = 0; i <= n; i++) { float q = i / (float) n, x = mix(1.6f, to, q), w = (0.75f + 0.45f * rnd(i, 51)) * Math.min(1, Math.min(q * 5, (1 - q) * 7 + 0.3f)); for (int j = 0; j < 5; j++) m.node(x, low + 0.03f, w * (j - 2) * (j == 0 || j == 4 ? 0.85f : 0.6f), 0.5f, 0.5f, alpha(j % 4 == 0 ? 0xFF8A7F60 : j == 2 ? 0xFF4A443C : 0xFF6A604C, (j % 4 == 0 ? 0 : 0.88f) * left)); } m.net(SOFT, false, 5);
            for (float x = 2.6f; x < to; x += 1.7f) m.sign(CRACK, false, x, low + 0.05f, 0.2f * sin(x * 3), 0, 1, 0, 1.05f, x * 2, alpha(0xFF1C1712, 0.95f * left));
            for (int i = 0, c = m.some(70, 20); i < c; i++) { float x = 1.8f + (len - 2.2f) * rnd(i, 52), age = clamp((tip - x) / 2.5f), z = (rnd(i, 53) - 0.5f) * 2.3f, h = 0.35f + 0.35f * rnd(i, 54), g = age * (1 + rnd(i, 55)), a = i * 2.4f; if (age <= 0) continue; line(m, false, x, low, z, x + cos(a) * sin(g) * h, low + cos(g) * h * 0.9f + 0.03f, z + sin(a) * sin(g) * h, 0.025f, alpha(blend(0xFF6FA045, 0xFF6B5A36, age), left), alpha(blend(0xFF8CC060, 0xFFB09A62, age), left)); }   // grass that withers and bends down
        }
        float whole = 1 - clamp(T / 1.5f), roll = t * 0.9f; if (whole > 0) {
            frame(B, 0, sin(roll), cos(roll), 1, 0, 0); float L = 3.6f * smooth((t + 1) / 2.5f); m.halo(tip - L * 0.5f, 0, 0, 0.5f, 1.7f, alpha(BLUE, 0.7f)); arrow(m, tip - L, 0, 0, L, 0.24f, WHITE, INK, whole); glow(m, tip, 0, 0, 0.8f, ICE, 0.9f * f);
            for (int o = 0; o < 2; o++) { m.point(Math.max(0.8f, tip - 9 * f - 1), 0, 0, 0.05f, alpha(BLUE, 0)); m.point(tip - 3, 0, 0, o == 0 ? 0.7f : 0.25f, alpha(o == 0 ? BLUE : WHITE, 0.6f * f)); m.point(tip, 0, 0, 0.1f, alpha(ICE, 0.8f * f)); m.ribbon(SOFT, true, 0, 0.5f); }
            for (int i = 0; i < 5 && f > 0; i++) { float x = tip - 0.9f - 1.3f * i; if (x > 1) { frame(S, 0, 0, 1, 0, 1, 0); float R = 0.25f + 0.22f * i; m.ring(0, R * 0.8f, alpha(ICE, 0)); m.ring(0, R, alpha(ICE, 0.8f - 0.14f * i)); m.ring(0, R * 1.08f, alpha(ICE, 0)); TimeFlow.plain(m, true, x, 0, 0, 1, 0, 0, 20, EVEN); } }
            if (t < 4) for (int i = 0; i < 8; i++) { float a = TAU * i / 8 + 0.3f, d = 0.5f + 0.6f * t / 4; splinter(m, 1.2f, cos(a) * d, sin(a) * d, 0, cos(a), sin(a), 0.1f, 0.3f, 0.07f, i, WHITE, INK, 1 - t / 4); }       // it is torn loose
        }
        for (int i = 0, c = m.some(46, 14); i < c; i++) { float x = 2 + (len - 2.5f) * rnd(i, 56), q = t - 2 - (x - 2.4f) / (len - 2.4f) * 5; if (q < 0 || q > 13) continue; float y = Math.max(low + 0.05f, 0.6f * (rnd(i, 57) - 0.3f) + 0.05f * q - 0.014f * q * q), z = (rnd(i, 58) - 0.5f) * (0.5f + 0.13f * q); tumble(S, i + q * 0.3f, i); float s = 0.05f + 0.06f * rnd(i, 59), a = clamp(q / 5); box(m, S, x, y, z, s, s * 0.35f, s, blend(WHITE, 0xFFB57A42, a), blend(INK, 0xFF5C3418, a), 1 - clamp((q - 8) / 5)); }   // flakes: bright metal that rusts as it falls
        if (T >= 0) { float g = clamp(T / 7); glow(m, len, 0, 0, 2.2f * (1 - g) + 0.3f, ICE, 1 - g); for (int i = 0; i < 26; i++) { float h = 1 - 2 * (i + 0.5f) / 26, q = (float) Math.sqrt(1 - h * h), a = i * 2.39996f, R = 2.6f * ease(T / 8) * (0.5f + 0.7f * rnd(i, 60)); splinter(m, len + cos(a) * q * R, Math.max(low + 0.1f, h * R - 0.02f * T * T), sin(a) * q * R, cos(a) * q, h, sin(a) * q, 0.14f, 0.42f, 0.09f, i + T * 0.2f, blend(WHITE, 0xFFB57A42, clamp(T / 9)), blend(INK, 0xFF5C3418, clamp(T / 9)), 1 - clamp((T - 7) / 6)); } band(m, true, len, low + 0.06f, 0, 0.3f + 2.6f * ease(T / 9), 0.8f, alpha(ICE, 1 - clamp(T / 9))); }
    }

    // ================================================================ 11 Moment Reprise: a tall spiral of numerals winds up out of the ground, golden rain falls upwards in it
    private static void reprise(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 9) / 9), off = smooth((t - dur + 14) / 14), grow = smooth(t / 16), way = m.eye(0) * m.eye(0) + m.eye(2) * m.eye(2) < r * r * 0.25f ? -1 : 1;      // seen from inside it winds the other way, so that its writing is never mirrored
        m.sign(SOFT, false, 0, 0.04f, 0, 0, 1, 0, r * 1.15f, 0, alpha(0xFFFFE9A0, 0.45f * grow * left)); m.sign(SOFT, true, 0, 0.05f, 0, 0, 1, 0, r * 0.9f, 0, alpha(GOLD, 0.45f * grow * left));
        TimeFlow.numerals(m, 0, 0.35f + 3.0f * off, 0, 0, 1, 0, r * 0.62f, r * 0.50f, 1.75f, way * (0.4f - t * 0.045f), way * Math.max(0.05f, 2.7f * grow * (1 - 0.6f * off)), 0.34f, 40, -t * 0.02f, left, 0.25f * left);
        for (int i = 0, n = m.some(120, 30); i < n; i++) { float a = i * 2.39996f, d = r * (float) Math.sqrt((i + 0.5f) / n), v = 0.7f + 0.6f * rnd(i, 61), T = t * v * 0.055f + rnd(i, 62), f = frac(T), y = 5.6f * f * f, k = smooth(f * 8) * smooth((1 - f) * 3) * left * smooth(t / 5), l = 0.3f + 1.1f * f, x = cos(a) * d, z = sin(a) * d; if (T - f < 0) continue; if (d < 1.4f) k *= 0.5f;
            line(m, false, x, y, z, x, y + l, z, 0.045f, alpha(0xFFFFB93C, 0), alpha(0xFFFFC84A, k)); line(m, true, x, y + l * 0.4f, z, x, y + l, z, 0.03f, alpha(GOLD, 0), alpha(CREAM, k));
            if (i % 3 == 0) { float q = clamp(1 - f * 4); band2(m, x, z, 0.55f * q, alpha(0xFFFFD25A, (1 - q) * clamp(q * 4) * left)); } }                                     // rings on the ground close where a drop leaves it
        if (t > 5 && t < 24) { float f = (t - 5) / 19; for (int o = 0; o < 2; o++) { m.ring(0, 0.75f, alpha(GOLD, 0.55f * (1 - f) * (o == 0 ? 1 : 0.6f))); m.ring(1.6f, 0.62f, alpha(GOLD, 0.35f * (1 - f))); m.ring(3.4f, 0.5f, alpha(GOLD, 0)); TimeFlow.plain(m, o == 1, 0, 0.05f, 0, 0, 1, 0, 20, RIM); } }
    }
    private static void band2(MagicMesh m, float x, float z, float r, int c) { if (r < 0.03f || c >>> 24 < 4) return; m.ring(0, r * 0.75f, alpha(c, 0)); m.ring(0, r, c); TimeFlow.plain(m, false, x, 0.06f, z, 0, 1, 0, 10, EVEN); }

    // ================================================================ 12 Hourglass Storm: a giant hourglass turns over in the sky, tips to five places and pours a pillar of sand on each
    private static void storm(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 9) / 9), k = smooth(t / 4) * left, Y = 8.6f, flip = PI * (1 - smooth((t - 1) / 6)), q = (t - 8) / 8, i0 = Math.max(0, Math.min(4, (float) Math.floor(q + 0.45f))), sw = smooth((q + 0.45f - i0) / 0.45f), way = TAU / 5 * (i0 - (i0 > 0 ? 1 - sw : 0)), lean = 0.80f * smooth((t - 5) / 3) * (1 - smooth((t - 48) / 7)), s = 1.0f;
        float ux = -sin(lean + flip) * cos(way), uy = cos(lean + flip), uz = -sin(lean + flip) * sin(way); if (t > 3 && t < 41) { float T = frac(q + 1000), j = T < 0.35f && t > 8 ? 0.12f * sin(t * 7) * (1 - T / 0.35f) : 0; Y += j; }
        frame(B, -sin(way), 0, cos(way), ux, uy, uz); m.halo(0, Y, 0, 3, 5.2f, alpha(GOLD, 0.65f * k));
        for (int e = -1; e < 2; e += 2) { box(m, B, ux * 2.35f * e, Y + uy * 2.35f * e, uz * 2.35f * e, 1.45f, 0.16f, 1.45f, CREAM, AMBER, k); box(m, B, ux * 2.12f * e, Y + uy * 2.12f * e, uz * 2.12f * e, 1.15f, 0.10f, 1.15f, GOLD, BRASS, k); }
        for (int c = 0; c < 4; c++) { float a = c % 2 == 0 ? -1.18f : 1.18f, b = c < 2 ? -1.18f : 1.18f, x = B[0] * a + B[6] * b, y = B[1] * a + B[7] * b, z = B[2] * a + B[8] * b; box(m, B, x, Y + y, z, 0.11f, 2.2f, 0.11f, CREAM, AMBER, k); box(m, B, x, Y + y, z, 0.18f, 0.16f, 0.18f, GOLD, BRASS, k); }
        float down = uy > 0 ? -1 : 1, full = clamp((t - 6) / 42); m.lamp(0.3f, 0.9f, -0.3f, -0.1f, alpha(0xFFB06F1E, k));    // the sand: less and less above, more and more below
        for (int e = 0; e < 2; e++) { float d = e == 0 ? -down : down, h = e == 0 ? 1.5f * (1 - full) + 0.1f : 0.35f + 1.0f * full, R0 = e == 0 ? 0.10f : 0.98f, R1 = e == 0 ? 0.10f + 0.9f * (h / 1.6f) : 0.55f; float at = e == 0 ? 0.05f : 2.0f - h; m.ring((e == 0 ? 0.05f : 2.0f) * d, R0, alpha(0xFFFFD978, k)); m.ring((e == 0 ? 0.05f + h * 0.6f : 2.0f - h * 0.5f) * d, e == 0 ? R1 * 0.72f : 0.94f, alpha(0xFFFFD978, k)); m.ring((e == 0 ? 0.05f + h : at) * d, R1, alpha(0xFFFFE9A8, k)); m.ring((e == 0 ? 0.05f + h : at - 0.15f) * d, 0.001f, alpha(0xFFFFE9A8, k)); m.turned(MOON, false, 0, Y, 0, ux, uy, uz, 14, 0, 0, 0.4f, 0.4f, 0, LAMP); }
        for (int o = 0; o < 2; o++) { for (int i = 0; i <= 10; i++) { float h = mix(-2.05f, 2.05f, i / 10f), a = Math.abs(h) / 2.05f; m.ring(h, 0.13f + 0.95f * (float) Math.sqrt(smooth(a * 1.25f)), alpha(o == 0 ? 0xFF7FA4F4 : 0xFFD8E6FF, k * (o == 0 ? 0.75f : 0.6f))); } TimeFlow.plain(m, o == 1, 0, Y, 0, ux, uy, uz, m.some(18, 10), RIM); }
        if (t > 8 && t < 46) { float T = frac(q) * 8, at = (float) Math.floor(q) * TAU / 5, x = cos(at) * r * 0.55f, z = sin(at) * r * 0.55f, e = clamp(T / 1.2f) * (1 - smooth((T - 4) / 3)); int c = alpha(0xFFFFCB55, e * k); float bx = -ux * 2.4f, by = Y - uy * 2.4f, bz = -uz * 2.4f; for (int o = 0; o < 2; o++) { m.point(bx, by, bz, 0.35f, c); m.point(mix(bx, x, 0.8f), by - 0.5f, mix(bz, z, 0.8f), 0.36f, c); m.point(x, by - 1.8f, z, 0.36f, c); m.ribbon(SOFT, o == 1, 0, 0.5f); } }
    }
    /** One pillar of sand, eight blocks high. */
    private static void strike(MagicMesh m, float t, float dur, float ox, float oz) {
        float fall = clamp(t / 1.6f), thin = 1 - smooth((t - 4.5f) / 4.5f), lo = 8 * (1 - fall), hi = 8 * (1 - smooth((t - 4) / 4)), R = 0.46f * thin, left = 1 - smooth((t - dur + 3) / 3); m.lamp(-0.4f, 0.5f, -0.6f, -0.1f, 0xFFB87420);
        if (hi > lo + 0.1f) { for (int i = 0; i <= 6; i++) m.ring(mix(lo, hi, i / 6f), R * (1 + 0.12f * sin(i * 2.1f - t * 3)) * (i == 0 && fall < 1 ? 0.3f : 1), alpha(i % 2 == 0 ? 0xFFFFE08A : 0xFFFFCF60, thin)); m.turned(MOON, false, ox, 0, oz, 0, 1, 0, 9, 0, 0, 0.4f, 0.4f, 0, LAMP); for (int o = 0; o < 2; o++) line(m, o == 1, ox, lo, oz, ox, hi, oz, R * (o == 0 ? 3.4f : 2.2f), alpha(AMBER, 0.6f * thin), alpha(GOLD, 0.5f * thin)); }
        if (fall < 1) return; float T = t - 1.6f, e = clamp(T / 7); m.lamp(0.3f, 0.9f, -0.3f, 0, 0xFFB87420); m.ring(0, 1.25f * ease(T / 4), alpha(0xFFFFD978, left)); m.ring(0.35f * ease(T / 4), 0.6f, alpha(0xFFFFD978, left)); m.ring(0.55f * ease(T / 4), 0.01f, alpha(0xFFFFE9A8, left)); m.turned(MOON, false, ox, 0.01f, oz, 0, 1, 0, 14, 0, 0, 0.4f, 0.4f, 0, LAMP);
        band(m, true, ox, 0.06f, oz, 0.4f + 2.1f * ease(T / 6), 0.8f, alpha(GOLD, 1 - e)); glow(m, ox, 0.6f, oz, 2.2f * (1 - e), GOLD, 1 - e);
        for (int i = 0, n = m.some(44, 14); i < n; i++) { float a = i * 2.39996f, v = 0.12f + 0.24f * rnd(i, 71), x = ox + cos(a) * (0.4f + v * T), z = oz + sin(a) * (0.4f + v * T), y = Math.max(0.04f, (0.2f + 0.5f * rnd(i, 72)) * T - 0.06f * T * T); tumble(S, i + T * 0.4f, i); float s = 0.04f + 0.06f * rnd(i, 73); box(m, S, x, y, z, s, s, s, 0xFFFFE39A, 0xFFC4822C, left * debris(m, x, y, z)); }
    }

    // ================================================================ 13 Stopwatch Strike: the button is pressed, the hand runs one lap, as long as the foe is slowed
    private static void stopwatch(MagicMesh m, float t, float dur) {
        float in = smooth((t + 1.2f) / 2), left = 1 - smooth((t - dur + 2.5f) / 2.5f), lap = clamp((t - 1) / (dur - 4.5f)), press = Math.max(clamp(1 - Math.abs(t - 1) / 1.5f), clamp(1 - Math.abs(t - dur + 3.5f) / 1.5f)), y = 3.35f - 0.10f * press, r = 1.02f * in, k = in * left, ex = m.eye(0), ez = m.eye(2), l = Math.max(0.01f, len(ex, 0, ez)); ex /= l; ez /= l;
        frame(B, ez, 0, -ex, 0, 1, 0); float nx = B[6], nz = B[8]; if (nx * ex + nz * ez < 0) { frame(B, -ez, 0, ex, 0, 1, 0); nx = B[6]; nz = B[8]; }
        m.halo(0, y, 0, 0.5f, 2.2f, alpha(GOLD, 0.65f * k)); m.lamp(ex * 0.5f - ez * 0.4f, 0.8f, ez * 0.5f + ex * 0.4f, -0.2f, alpha(BRASS, k));
        for (int i = 0; i < 7; i++) m.ring(i < 2 ? -0.16f : i < 4 ? 0.02f * (i - 2) : i == 4 ? 0.17f : i == 5 ? 0.17f : 0.09f, r * (i == 0 ? 0.01f : i == 1 ? 0.95f : i == 2 ? 1.06f : i == 3 ? 1.06f : i == 4 ? 1.0f : i == 5 ? 0.90f : 0.86f), alpha(i > 3 ? CREAM : GOLD, k)); m.turned(MOON, false, 0, y, 0, nx, 0, nz, 26, 0, 0, 0.4f, 0.4f, 0, LAMP);
        m.ring(0.09f, 0.001f, alpha(0xFFFDFBF2, k)); m.ring(0.09f, r * 0.87f, alpha(0xFFE9EEFF, k)); m.turned(MOON, false, 0, y, 0, nx, 0, nz, 26, 0, 0, 0.4f, 0.4f, 0, EVEN);
        int n = Math.max(1, Math.round(26 * lap)); for (int i = 0; i <= n; i++) { float a = TAU * lap * i / n; for (int j = 0; j < 2; j++) { float R = r * (j == 0 ? 0.1f : 0.66f); at(0, y, 0, sin(a) * R, cos(a) * R, 0.115f); m.node(P[0], P[1], P[2], 0.4f, 0.4f, alpha(j == 0 ? 0xFFB4C8FF : 0xFF7C9CF5, k)); } } m.net(MOON, false, 2);
        for (int i = 0; i < 30; i++) { float a = TAU * i / 30, d = i % 5 == 0 ? 0.68f : 0.76f; bar2(m, y, sin(a) * r * d, cos(a) * r * d, sin(a) * r * 0.83f, cos(a) * r * 0.83f, i % 5 == 0 ? 0.030f : 0.014f, k); }
        float a = TAU * lap; for (int i = 0; i < 3; i++) S2[i] = B[i]; for (int i = 0; i < 3; i++) { float R = B[i], U = B[i + 3]; B[i] = R * cos(a) - U * sin(a); B[i + 3] = U * cos(a) + R * sin(a); } arrow(m, nx * 0.17f, y, nz * 0.17f, r * 0.76f, 0.20f, 0xFF4A62D8, 0xFF1C2670, k);
        frame(B, S2[0], S2[1], S2[2], 0, 1, 0); bar(m, 0, y, 0, 0, r * 1.02f, 0, r * 1.20f, 0.11f, 0.11f, GOLD, BRASS, k); bar(m, 0, y - 0.12f * press, 0, 0, r * 1.20f, 0, r * 1.42f, 0.20f, 0.16f, CREAM, AMBER, k); for (int i = -1; i < 2; i += 2) bar(m, 0, y, 0, i * r * 0.70f, r * 0.76f, i * r * 0.88f, r * 0.94f, 0.09f, 0.09f, GOLD, BRASS, k);
        if (press > 0) glow(m, 0, y + r * 1.35f, 0, 0.9f, GOLD, press);
        for (int h = 0; h < 2; h++) { float T = t - (h == 0 ? 0.6f : dur - 3.5f); if (T < 0 || T > 7) continue; float f = T / 7, s = h == 0 ? 1 : 0.6f;                     // click: the blow; click: free again
            glow(m, ex * 0.4f, 1.1f, ez * 0.4f, 2.0f * s * (1 - f), h == 0 ? GOLD : ICE, 1 - f); for (int i = 0; i < 12; i++) { float g = TAU * i / 12, d0 = s * (0.5f + 1.7f * ease(f)), d1 = d0 + s * 0.7f * (1 - f); line(m, true, ex * 0.4f + B[0] * sin(g) * d0, 1.1f + cos(g) * d0, ez * 0.4f + B[2] * sin(g) * d0, ex * 0.4f + B[0] * sin(g) * d1, 1.1f + cos(g) * d1, ez * 0.4f + B[2] * sin(g) * d1, 0.07f, alpha(CREAM, 1 - f), alpha(GOLD, 1 - f)); }
            band(m, true, 0, 0.05f, 0, 0.4f + 2.4f * s * ease(f), 0.7f, alpha(h == 0 ? GOLD : ICE, 1 - f)); }
        for (int i = 0; i < 2; i++) { float q = i == 0 ? -0.55f : 0.55f; line(m, true, B[0] * q, y - r * 0.8f, B[2] * q, B[0] * q * 0.8f, 0.1f, B[2] * q * 0.8f, 0.05f, alpha(GOLD, 0.7f * k), alpha(GOLD, 0)); }
    }
    private static final float[] P = new float[3], S2 = new float[3];
    private static void at(float x, float y, float z, float r, float u, float o) { for (int i = 0; i < 3; i++) P[i] = (i == 0 ? x : i == 1 ? y : z) + B[i] * r + B[i + 3] * u + B[i + 6] * o; }
    private static void bar2(MagicMesh m, float y, float x0, float y0, float x1, float y1, float w, float k) { float dx = x1 - x0, dy = y1 - y0, l = Math.max(1e-4f, (float) Math.sqrt(dx * dx + dy * dy)); dx *= w / l; dy *= w / l; int c = alpha(DEEP, k); at(0, y, 0, x0 - dy, y0 + dx, 0.125f); m.node(P[0], P[1], P[2], 0.4f, 0.4f, c); at(0, y, 0, x0 + dy, y0 - dx, 0.125f); m.node(P[0], P[1], P[2], 0.4f, 0.4f, c); at(0, y, 0, x1 - dy, y1 + dx, 0.125f); m.node(P[0], P[1], P[2], 0.4f, 0.4f, c); at(0, y, 0, x1 + dy, y1 - dx, 0.125f); m.node(P[0], P[1], P[2], 0.4f, 0.4f, c); m.net(MOON, false, 2); }

    // ================================================================ 14 Borrowed Second: twelve strokes of light stand round you; eleven go out, the golden one is yours
    private static void borrowed(MagicMesh m, float t, float dur) {
        float into = clamp((t - 19) / 4), own = clamp(len(m.eye(0), 0, m.eye(2)) - 0.4f), beat = t < 23 ? 0 : clamp(1 - (t - 23) / 9);
        for (int i = 0, j = 0; i < 12; i++) {
            boolean gold = i == 1; float a = TAU * i / 12 - 0.1f, born = smooth((t - i * 0.3f) / 2), T = gold ? -1 : t - 8 - 0.95f * j++, k = born * (gold ? 1 : 1 - clamp(T / 2.5f)); if (k <= 0) continue; float d = 1.45f, x = cos(a) * d, z = sin(a) * d, y = 1.05f, h = i % 3 == 0 ? 0.62f : 0.42f; if (gold) { h = 0.62f; float q = into * into; x = mix(x, 0.12f, q); z = mix(z, 0, q); y = mix(y, 1.15f, q) + 0.6f * into * (1 - into); h *= 1 - 0.75f * q; if (into >= 1) continue; } else if (T > 0) y -= 0.05f * T * T;
            float cx = -sin(a), cz = cos(a); frame(B, cx, 0, cz, 0, 1, 0); m.halo(x, y, z, 0.15f, h * (gold ? 1.9f : 1.3f), alpha(gold ? 0xFFFFB52E : BLUE, k * (gold ? 0.95f : 0.65f))); box(m, B, x, y, z, 0.075f, h * born, 0.05f, gold ? CREAM : WHITE, gold ? AMBER : INK, k); box(m, B, x, y + h * born, z, 0.12f, 0.035f, 0.075f, gold ? CREAM : WHITE, gold ? AMBER : INK, k); box(m, B, x, y - h * born, z, 0.12f, 0.035f, 0.075f, gold ? CREAM : WHITE, gold ? AMBER : INK, k);
            if (T > 0) for (int g = 0; g < 5; g++) { float b = g * 1.3f + i, e = 0.35f * ease(T / 2.5f); m.sprite(SOFT, true, x + cos(b) * e, y + 0.3f * (g - 2) + 0.1f * T, z + sin(b) * e, 0.13f, 0, alpha(ICE, k)); }
            if (gold && into > 0) line(m, true, cos(a) * d, 1.05f, sin(a) * d, x, y, z, 0.3f, alpha(AMBER, 0), alpha(GOLD, 1));
        }
        if (beat > 0) { float f = 1 - beat; glow(m, 0.15f, 1.15f, 0, 0.5f + 1.3f * beat, GOLD, beat * (0.15f + 0.85f * own)); band(m, true, 0, 0.05f, 0, 0.4f + 2 * ease(f), 0.6f, alpha(GOLD, beat)); for (int i = 0; i < 14; i++) { float a = TAU * i / 14, d = 0.45f + 0.1f * rnd(i, 81), y = 0.1f + 2.3f * frac(rnd(i, 82) + f * 1.6f); line(m, true, cos(a) * d, y, sin(a) * d, cos(a) * d, y + 0.5f, sin(a) * d, 0.035f, alpha(GOLD, 0), alpha(CREAM, beat * (0.3f + 0.7f * own))); } }
        else if (t > 30 && t < dur) for (int i = 0; i < 6; i++) { float f = frac(t * 0.09f + i * 0.17f), z = (i % 2 == 0 ? -1 : 1) * (0.45f + 0.1f * i / 6); line(m, true, 0.4f - 1.8f * f, 0.4f + 0.25f * i, z, -0.3f - 1.8f * f, 0.4f + 0.25f * i, z, 0.03f, alpha(CREAM, smooth((dur - t) / 6) * (1 - f)), alpha(GOLD, 0)); }
    }

    // ================================================================ 15 Frozen Instant: the blow bursts, and stops in the middle of bursting: splinters, clods and rays hang still until time goes on
    private static void instant(MagicMesh m, float t, float dur, float p) {
        float go = clamp((t - dur + 8) / 8), f = t < 3 ? 0.62f * ease(t / 3) : 0.62f + 0.38f * ease(go), left = 1 - smooth((go - 0.35f) / 0.65f), snap = t < 3 ? 0 : clamp(1 - (t - 3) / 5), jit = t > dur - 13 && go <= 0 ? 0.03f * sin(t * 9) : 0, R = 1.75f * p; float ex = m.eye(0), ey = m.eye(1), ez = m.eye(2), l = Math.max(0.01f, len(ex, ey, ez));
        m.halo(0, 0.1f, 0, 0.7f, R * 1.7f, alpha(0xFFFFC04A, 0.7f * left)); glow(m, ex / l * 0.45f, 0.15f, ez / l * 0.45f, R * (t < 3 ? 0.9f * (1 - t / 6) : 0.30f + 0.25f * snap), GOLD, left);
        for (int i = 0, n = m.some(78, 24); i < n; i++) { float h = 1 - 2 * (i + 0.5f) / n, q = (float) Math.sqrt(1 - h * h), a = i * 2.39996f, dx = cos(a) * q, dy = h * 0.85f + 0.12f, dz = sin(a) * q, d = R * (0.55f + 0.75f * rnd(i, 91)) * f + 0.2f + jit, s = (0.16f + 0.42f * rnd(i, 92) * rnd(i, 93)) * p, y = dy * d - 0.6f * go * go; if (y < -0.95f) y = -0.95f;
            boolean pale = i % 4 == 0; splinter(m, dx * d, y, dz * d, dx, dy, dz, s * 0.7f, s * 1.7f, s * 0.34f, i * 1.3f, pale ? WHITE : CREAM, pale ? 0xFF8FA2EE : 0xFFD08420, left * (0.2f + 0.8f * debris(m, dx * d, y, dz * d))); }
        for (int i = 0; i < 15; i++) { float a = i * 2.39996f + 0.6f, h = 0.9f - 1.5f * rnd(i, 94), q = (float) Math.sqrt(Math.max(0, 1 - h * h)), d = R * (1.1f + 0.7f * rnd(i, 95)) * f; line(m, true, cos(a) * q * 0.3f, h * 0.3f, sin(a) * q * 0.3f, cos(a) * q * d, Math.max(-0.9f, h * d), sin(a) * q * d, 0.09f, alpha(WHITE, left), alpha(AMBER, 0)); }         // rays that stand like spikes
        for (int o = 0; o < 2; o++) { for (int i = 0; i <= 40; i++) { float a = TAU * i / 40, r = R * 1.15f * f * (1 + 0.06f * sin(a * 7) + 0.04f * sin(a * 13 + 1)); m.point(cos(a) * r, -0.15f + 0.12f * sin(a * 5), sin(a) * r, o == 0 ? 0.20f : 0.05f, alpha(o == 0 ? AMBER : WHITE, left * (o == 0 ? 0.7f : 1))); } m.ribbon(SOFT, true, 0, 0.5f); }                       // the wave of the blow, stopped
        for (int i = 0, n = m.some(30, 10); i < n; i++) { float a = i * 2.39996f, d = (0.6f + 1.4f * rnd(i, 96)) * f * p, y = -0.95f + (0.4f + 1.5f * rnd(i, 97)) * f * (1 - go * go * 0.9f); clod(m, cos(a) * d, y, sin(a) * d, 0.06f + 0.08f * rnd(i, 98), i, f * 2, left); }
        band(m, true, 0, -0.95f, 0, R * 1.2f * f, 0.7f, alpha(GOLD, 0.8f * left));
    }

    // ================================================================ 16 Dial Back: one great hand sweeps back round you at knee height and throws the hours out of their places
    private static void dialBack(MagicMesh m, float t, float dur, float r) {
        float f = smooth((t - 1.5f) / 8.5f), turn = -TAU * f, in = smooth(t / 1.6f), k = in * (1 - smooth((t - 12) / 5)), L = r * 0.90f, c = cos(turn), s = sin(turn), run = f > 0 && f < 1 ? 1 : 0;
        for (int i = 0; i < 12; i++) {                                                              // the hours lie loose in the grass, no circle round them
            float a = TAU * i / 12, pass = i == 0 ? 0.02f : 1 - i / 12f, T = -1; if (f >= pass) { float q = pass, lo = 0; for (int b = 0; b < 10; b++) { float mid = lo + 1f / (2 << b); if (smooth(mid) < q) lo = mid; } T = t - 1.5f - 8.5f * lo; }
            float R = r * 0.70f, y = 0.12f, left = in; tumble(S, 0, 0); if (T > 0) { R += 0.62f * T * (1 - 0.018f * T); a -= 0.035f * T; y += 0.42f * T - 0.032f * T * T; if (y < 0.12f) y = 0.12f; left = 1 - smooth((T - 8) / 6); } float x = cos(a) * R, z = sin(a) * R, g = Math.max(0, T) * 0.55f, C = cos(a), Z = sin(a);
            frame(B, -Z, 0, C, C * cos(g), sin(g), Z * cos(g)); if (T > 0) m.halo(x, y, z, 0.3f, 1.3f, alpha(BLUE, 0.6f * left)); glyph(m, i, x, y, z, 1.25f, WHITE, INK, left * (T > 0 ? debris(m, x, y, z) : 1));
            if (T > 0 && T < 9) { line(m, true, x - C * 1.6f, Math.max(0.1f, y - 0.5f), z - Z * 1.6f, x, y, z, 0.35f, alpha(BLUE, 0), alpha(ICE, 0.7f * (1 - T / 9))); for (int j = 0; j < 4; j++) { float b = a + (rnd(i * 4 + j, 101) - 0.5f) * 0.5f, d = r * 0.7f + T * (0.15f + 0.3f * rnd(i * 4 + j, 102)); clod(m, cos(b) * d, Math.max(0.05f, 0.35f * T * rnd(i * 4 + j, 103) - 0.035f * T * T), sin(b) * d, 0.06f + 0.05f * rnd(j, 104), i + j, T * 0.4f, 1 - T / 9); } }
        }
        float y = 0.62f; if (run > 0 || k > 0.05f) for (int o = 0; o < 2; o++) { int n = m.some(20, 8); float back = Math.min(1.5f, TAU * f) * run; for (int i = 0; i <= n; i++) { float g = turn + back * i / n, q = (1 - i / (float) n) * k; for (int j = 0; j < 4; j++) { float R = mix(1.1f, L * 1.02f, j / 3f); m.node(cos(g) * R, y - 0.02f, sin(g) * R, 0.5f, 0.5f, alpha(o == 0 ? BLUE : j == 3 ? WHITE : ICE, q * (o == 0 ? 0.65f : 0.6f) * (0.1f + 0.9f * j / 3f))); } } m.net(SOFT, o == 1, 4); }
        frame(B, -s, 0, c, c, 0, s); m.halo(c * L * 0.6f, y, s * L * 0.6f, 0.5f, 1.8f, alpha(GOLD, 0.6f * k)); arrow(m, c * 0.55f, y, s * 0.55f, L - 0.5f, 0.20f, CREAM, AMBER, k);
        for (int i = 0; i < 4; i++) { float T = t - 1.5f - 2.1f * i; if (T > 0 && T < 8) band(m, true, 0, 0.06f, 0, 1 + r * ease(T / 8), 1.1f, alpha(i % 2 == 0 ? ICE : BLUE, 0.55f * (1 - T / 8))); }
    }

    // ================================================================ 17 Slow Hour: heavy wheels lie half sunk in the ground and turn by one tooth at every blow
    private static void gear(MagicMesh m, float x, float y, float z, float r, int teeth, float turn, float high, int hi, int lo, float k) {
        m.lamp(-0.35f, 0.75f, -0.5f, 0.05f, alpha(lo, k)); int c = alpha(hi, k), n = m.some(teeth * 2, 12); float in = r * 0.66f;
        m.ring(-0.3f, r, c); m.ring(high, r, c); m.turned(MOON, false, x, y, z, 0, 1, 0, n, 0, 0, 0.4f, 0.4f, 0, LAMP); m.ring(high, r, c); m.ring(high, in, c); m.turned(MOON, false, x, y, z, 0, 1, 0, n, 0, 0, 0.4f, 0.4f, 0, EVEN); m.ring(high, in, alpha(lo, k)); m.ring(-0.05f, in, alpha(lo, k)); m.turned(MOON, false, x, y, z, 0, 1, 0, n, 0, 0, 0.4f, 0.4f, 0, EVEN);
        for (int i = 0; i < teeth; i++) { float a = turn + TAU * i / teeth, C = cos(a), Z = sin(a), w = r * 0.72f / teeth * 2.2f; frame(S, -Z, 0, C, 0, 1, 0); box(m, S, x + C * (r + 0.14f), y + high / 2 - 0.1f, z + Z * (r + 0.14f), w * 0.62f, high / 2 + 0.1f, 0.17f, hi, lo, k); }
        for (int i = 0; i < 5; i++) { float a = turn + TAU * i / 5, C = cos(a), Z = sin(a); frame(S, -Z, 0, C, 0, 1, 0); box(m, S, x + C * in * 0.55f, y + high * 0.55f, z + Z * in * 0.55f, r * 0.075f, high * 0.3f, in * 0.5f, hi, lo, k); }
        m.lamp(-0.35f, 0.75f, -0.5f, 0.05f, alpha(BRASS, k)); m.ring(0, r * 0.24f, alpha(GOLD, k)); m.ring(high * 1.25f, r * 0.24f, alpha(GOLD, k)); m.ring(high * 1.25f, 0.01f, alpha(CREAM, k)); m.turned(MOON, false, x, y, z, 0, 1, 0, 12, 0, 0, 0.4f, 0.4f, 0, LAMP); band(m, true, x, y + high + 0.02f, z, r * 0.83f, r * 0.06f, alpha(ICE, 0.8f * k));
    }
    private static void slowHour(MagicMesh m, float t, float dur, float r) {
        float up = smooth(t / 6), left = 1 - smooth((t - dur + 8) / 8), y = -1.2f + 1.2f * up * left, n = (float) Math.floor(t / 10), q = t - 10 * n, tooth = n + (q < 2.2f ? -0.12f * sin(PI * clamp(q / 0.8f)) * (q < 0.8f ? 1 : 0) + smooth((q - 0.6f) / 1.6f) : 1) , hit = q < 1.6f ? 0 : clamp(1 - (q - 1.6f) / 6), ang = TAU / 16 * tooth, k = up * left, s = r / 5;
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, r * 1.25f, 0, alpha(0xFF3A4CA8, 0.55f * k)); band(m, true, 0, 0.05f, 0, r, 0.5f, alpha(BLUE, (0.45f + 0.5f * hit) * k));
        gear(m, 0, y, 0, 2.25f * s, 16, ang, 0.60f, 0xFFE8EEFF, 0xFF7484CC, k);
        for (int i = 0; i < 4; i++) { float a = 0.55f + TAU * i / 4 + (i % 2) * 0.12f; int te = i % 2 == 0 ? 8 : 6; float R = 2.25f * s * te / 16f, d = 2.25f * s + R + 0.27f, x = cos(a) * d, z = sin(a) * d, mine = a + PI + PI / te + (a - ang) * 16 / te; gear(m, x, y, z, R, te, mine, i % 2 == 0 ? 1.10f : 0.75f, i % 2 == 0 ? 0xFFFFE9A8 : 0xFFD8E2FF, i % 2 == 0 ? 0xFFB07020 : 0xFF5C6CC0, k);
            float X = cos(a) * (2.25f * s + 0.1f), Z = sin(a) * (2.25f * s + 0.1f); glow(m, X, y + 0.8f, Z, 0.5f + 0.5f * hit, GOLD, hit * left); if (hit > 0.2f) for (int j = 0; j < 5; j++) { float b = a + (rnd(i * 5 + j, 111) - 0.5f) * 3, T = q - 1.6f, D = 0.16f * T; line(m, true, X + cos(b) * D, y + 0.55f + 0.16f * T - 0.03f * T * T, Z + sin(b) * D, X + cos(b) * (D + 0.25f), y + 0.65f + 0.16f * T - 0.03f * T * T, Z + sin(b) * (D + 0.25f), 0.03f, alpha(AMBER, 0), alpha(CREAM, hit)); } }
        if (hit > 0) { float R = r * ease((q - 1.6f) / 6); wall(m, 0, 0.05f, 0, R, 1.6f * hit, alpha(ICE, 0.8f * hit * left)); }
        for (int i = 0, c = m.some(44, 12); i < c; i++) { float a = i * 2.39996f, d = r * (float) Math.sqrt((i + 0.5f) / c), Y = 2.4f - ((rnd(i, 112) * 2.4f + tooth * 0.22f) % 2.4f), e = smooth(Y * 2) * smooth((2.4f - Y) * 3) * k; line(m, true, cos(a) * d, Y, sin(a) * d, cos(a) * d, Y + 0.35f, sin(a) * d, 0.028f, alpha(WHITE, e), alpha(BLUE, 0)); }            // dust that sinks by jerks
    }

    // ================================================================ 17 The ward of Chrono Anastasis: twelve swords on the hours of a thin dial round the caster
    private static final float RING = 2.5f, TALL = 1.15f;
    /** A sword of light: point at x y z, the grip along d (length 1), l long. Lit = it holds a blow. */
    private static void sword(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float l, float face, float lit, float k) {
        if (k < 0.04f) return; frame(S, cos(face), 0, sin(face), dx, dy, dz); frame(B, S[6], S[7], S[8], dx, dy, dz); int edge = blend(0xFFFFF0C0, 0xFFFFFFF0, lit), side = blend(0xFFC9A860, 0xFFFFC23C, lit); float ax = B[0], ay = B[1], az = B[2], bx = B[6], by = B[7], bz = B[8];
        for (int j = 0; j < 3; j++) { float w = l * (j == 0 ? 0.003f : j == 1 ? 0.042f : 0.050f), f = l * (j == 0 ? 0 : j == 1 ? 0.16f : 0.74f); for (int i = 0; i < 5; i++) { float u = i == 0 || i == 4 ? w : i == 2 ? -w : 0, v = i == 1 ? w * 0.45f : i == 3 ? -w * 0.45f : 0; m.node(x + dx * f + ax * u + bx * v, y + dy * f + ay * u + by * v, z + dz * f + az * u + bz * v, 0.4f, 0.4f, alpha(i % 2 == 0 ? edge : side, k)); } }
        m.net(MOON, false, 5); int hi = blend(0xFFE8C878, 0xFFFFE9A0, lit), lo = blend(0xFF8A5E20, 0xFFD08A20, lit); box(m, B, x + dx * l * 0.76f, y + dy * l * 0.76f, z + dz * l * 0.76f, l * 0.15f, l * 0.022f, l * 0.03f, hi, lo, k); box(m, B, x + dx * l * 0.88f, y + dy * l * 0.88f, z + dz * l * 0.88f, l * 0.018f, l * 0.10f, l * 0.018f, hi, lo, k);
        if (lit > 0.03f) { line(m, true, x - dx * 0.1f, y - dy * 0.1f, z - dz * 0.1f, x + dx * l * 0.8f, y + dy * l * 0.8f, z + dz * l * 0.8f, 0.20f * l, alpha(0xFFFFB030, 0.35f * lit * k), alpha(0xFFFFC84A, 0.75f * lit * k)); }
    }
    /** Worn. {@code held}: how many swords burn already. 0 = it opens; more = sent anew for that blow, the last sword flares up. All stays under the eyes, so that the view is free. */
    private static void ward(MagicMesh m, float t, float dur, int held) {
        held = Math.max(0, Math.min(12, held)); float left = 1 - smooth((t - dur + 10) / 10), open = held > 0 ? 1 : ease((t + 0.5f) / 8), hit = held > 0 ? 1 - smooth(t / 9) : 0; boolean own = m.eye(0) * m.eye(0) + m.eye(2) * m.eye(2) < RING * RING * 0.7f; if (left <= 0) return;      // his own eyes look through the swords
        m.sigil(SIGIL_CLOCK, 0, 0.05f, 0, 0, 1, 0, RING * 1.12f * open, 0, 0, held > 0 ? 1 : clamp(t / 8), 0, alpha(0xFFE9E4FF, 0.42f * left), 0);
        m.ring(0, RING * 1.12f * open, alpha(GOLD, 0)); m.ring(0, RING * 1.15f * open, alpha(GOLD, (0.45f + 0.5f * hit) * left)); m.ring(0, RING * (1.19f + 0.25f * hit) * open, alpha(GOLD, 0)); TimeFlow.plain(m, true, 0, 0.06f, 0, 0, 1, 0, 40, EVEN);
        for (int i = 0; i < 12; i++) {
            float in = held > 0 ? 1 : clamp((t - 1 - 0.7f * i) / 5), a = TAU * i / 12 - PI / 2, x = cos(a) * RING, z = sin(a) * RING, lit = i < held ? 1 : 0, now = i == held - 1 ? hit : 0; if (in <= 0) continue;
            float y = 0.14f + 0.03f * sin(t * 0.11f + i * 0.9f) + 3.2f * (1 - ease(in)) + 0.18f * now;
            if (own) { float k = left * smooth(in * 2) * (0.62f + 0.15f * lit + 0.2f * now), top = y + TALL * 0.76f, sx = -sin(a) * 0.17f, sz = cos(a) * 0.17f; int c = lit > 0 ? 0xFFFFC23C : 0xFFFFF0C0; line(m, lit > 0, x, y, z, x, top, z, 0.080f, alpha(c, k), alpha(c, k)); line(m, lit > 0, x - sx, top, z - sz, x + sx, top, z + sz, 0.050f, alpha(c, k), alpha(c, k)); line(m, lit > 0, x, top, z, x, top + 0.24f, z, 0.03f, alpha(c, k), alpha(c, k)); }
            else sword(m, x, y, z, 0, 1, 0, TALL * (1 + 0.15f * now), a, lit, left * smooth(in * 2) * (lit > 0 ? 1 : 0.80f));
            if (lit > 0) m.sign(SOFT, true, x, 0.07f, z, 0, 1, 0, 0.55f + 0.6f * now, 0, alpha(0xFFFFC23C, (0.5f + 0.5f * now) * left));
            if (now > 0) { m.halo(x, y + 0.6f, z, 0.1f, 1.5f * now, alpha(0xFFFFD25A, 0.9f * now)); float o = 1 - now; for (int j = 0; j < 7; j++) { float g = j * 0.9f, e = 0.25f + 0.9f * ease(o); line(m, true, x + cos(g) * e, y + 0.6f + sin(g) * e, z, x + cos(g) * (e + 0.35f * now), y + 0.6f + sin(g) * (e + 0.35f * now), z, 0.035f, alpha(CREAM, now), alpha(GOLD, 0)); } }
        }
    }
    /** The return: the swords that hold a blow tip outward, shoot up and are gone. One block over the ground. */
    private static void leave(MagicMesh m, float t, float dur, int n) {
        for (int i = 0; i < Math.min(12, n); i++) { float a = TAU * i / 12 - PI / 2, T = t - 0.35f * i, f = clamp((T - 2) / 7), tip = ease(T / 3), out = RING + 4 * f * f, y = -0.86f + 0.7f * tip + 9 * f * f; if (f >= 1) continue; float c = cos(PI * tip), s = 0.35f * sin(PI * tip) + 0.30f * f, l = len(s, c, 0);
            sword(m, cos(a) * out, y + 1.15f * tip, sin(a) * out, -cos(a) * s / l, c / l, -sin(a) * s / l, TALL, a, 1, 1 - smooth((f - 0.75f) / 0.25f)); if (f > 0) line(m, true, cos(a) * out, y, sin(a) * out, cos(a) * RING, y - 5 * f, sin(a) * RING, 0.10f, alpha(0xFFFFC84A, 0.8f * (1 - f)), alpha(GOLD, 0)); }
    }
    /** {@code n} swords fall on one foe, one after the other, and stand in the ground round it. The first strikes at tick 4. One block over the ground. */
    private static void fall(MagicMesh m, float t, float dur, int n) {
        n = Math.max(1, Math.min(12, n)); float left = 1 - smooth((t - dur + 7) / 7), gy = -1; if (left <= 0) return;
        for (int i = 0; i < n; i++) {
            float T = t - Math.min(1.1f, 10f / n) * i, a = i * 2.39996f + 0.6f, d = i == 0 ? 0.10f : 0.45f + 0.75f * rnd(i, 171), lx = 0.42f * cos(a), lz = 0.42f * sin(a), q = len(lx, 1, lz), ux = lx / q, uy = 1 / q, uz = lz / q, high = T < 4 ? 8.5f * (1 - T / 4) : -0.28f, x = cos(a) * d + ux * high, y = gy + uy * high, z = sin(a) * d + uz * high; if (T < 0) continue;
            float after = T - 4, shakes = after > 0 ? 0.05f * (float) Math.exp(-after * 0.5f) * sin(after * 5) : 0;
            sword(m, x + shakes, y, z, ux, uy, uz, 1.75f, a, after < 0 ? 1 : 0.35f + 0.65f * (float) Math.exp(-after * 0.3f), left * smooth(T * 2));
            if (after < 1) line(m, true, x, y, z, x + ux * 4.5f, y + uy * 4.5f, z + uz * 4.5f, 0.16f, alpha(0xFFFFD25A, 0.9f), alpha(GOLD, 0));
            if (after >= 0 && after < 6) { float o = after / 6, X = cos(a) * d, Z = sin(a) * d; m.halo(X, gy + 0.3f, Z, 0.1f, 1.3f * (1 - o), alpha(0xFFFFE08A, 1 - o)); band2(m, X, Z, 0.3f + 1.1f * ease(o), 0); m.ring(0, 0.25f + 0.9f * ease(o), alpha(GOLD, 0)); m.ring(0, 0.32f + 1.1f * ease(o), alpha(GOLD, 0.9f * (1 - o))); TimeFlow.plain(m, true, X, gy + 0.05f, Z, 0, 1, 0, 12, EVEN);
                for (int j = 0; j < 4; j++) { float g = a + j * 1.7f, v = 0.22f + 0.14f * rnd(i * 4 + j, 173), h = gy + 0.05f + after * v - 0.035f * after * after; if (h < gy) continue; tumble(S, after * 0.7f + j, after * 0.4f); box(m, S, X + cos(g) * after * 0.17f, h, Z + sin(g) * after * 0.17f, 0.06f, 0.06f, 0.06f, j % 2 == 0 ? 0xFF6E9A48 : 0xFF8A6240, 0xFF4A3420, 1 - o * o); } }
        }
    }
}
