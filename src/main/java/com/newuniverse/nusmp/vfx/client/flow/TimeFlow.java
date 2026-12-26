package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Time Magic as flowing magic, after the same design as TimeMagicLayer (which stays): glass sphere, white ribbon of Roman numerals, clock face, arrow hands, four-pointed sparkles, gold rain. The ground lies at y 0. Ticks. */
final class TimeFlow {
    private TimeFlow() {}
    private static final int WHITE = 0xFFFFFFFF, ICE = 0xFFB4CCFF, BLUE = 0xFF5A82F0, DEEP = 0xFF16205C, VIOLET = 0xFF8C84F5, GOLD = 0xFFFFD86B, AMBER = 0xFFE09030, INK = 0xFF6478E6, STEEL = 0xFFB4C0EC, PEARL = 0xFFFFFFFF, FAN = 0xFF4A48C8;

    // ------------------------------------------------------------------ shared pieces
    /** An even see-through colour on a body turned round an axis: glass, a disc, a cone of light. */
    static void plain(MagicMesh m, boolean light, float x, float y, float z, float nx, float ny, float nz, int sides, int look) { m.turned(SOFT, light, x, y, z, nx, ny, nz, sides, 0, 0, 0.5f, 0.5f, 0, look); }

    /** Which way hour {@code h} (0..12) lies on a clock whose face looks along the normal given to {@link FlowParts#axes}. {@code out} 0..2. */
    private static final float[] D = new float[3];
    private static void hour(float h) { float a = TAU * h / 12, s = sin(a), c = cos(a); D[0] = F[6] * c + F[3] * s; D[1] = F[7] * c + F[4] * s; D[2] = F[8] * c + F[5] * s; }

    /** The arrow hand of now (pivot, thin shaft, crossbar, bead, barbed head), along and half as wide, but solid with a raised back; {@code left} fades it. */
    private static final float[] AL = {-0.055f, -0.035f, 0, 0.035f, 0.055f, 0.06f, 0.445f, 0.45f, 0.48f, 0.485f, 0.535f, 0.555f, 0.58f, 0.605f, 0.625f, 0.755f, 0.76f, 0.80f, 1f}, HA = {0.01f, 0.045f, 0.058f, 0.045f, 0.02f, 0.02f, 0.02f, 0.10f, 0.10f, 0.02f, 0.02f, 0.036f, 0.045f, 0.036f, 0.02f, 0.02f, 0.085f, 0.075f, 0.002f};
    static void hand(MagicMesh m, boolean small, float x, float y, float z, float nx, float ny, float nz, float h, float length, int dark, int light, float left, float glow) {
        float[] al = AL, ha = HA; float fat = small ? 1.7f : 1.25f;
        axes(nx, ny, nz); hour(h);
        float dx = D[0], dy = D[1], dz = D[2]; hour(h + 3); float sx = D[0], sy = D[1], sz = D[2];
        dark = blend(dark, light, ny < 0 ? 0.9f : 0.5f); float side = (m.eye(0) - x) * F[0] + (m.eye(1) - y) * F[1] + (m.eye(2) - z) * F[2] >= 0 ? 1 : -1;
        if (glow > 0) { m.point(x - dx * 0.1f * length, y - dy * 0.1f * length, z - dz * 0.1f * length, 0.16f * length, alpha(ICE, glow)); m.point(x + dx * 1.08f * length, y + dy * 1.08f * length, z + dz * 1.08f * length, 0.16f * length, alpha(ICE, glow)); m.ribbon(SOFT, true, 0, 0.5f); }
        for (int half = -1; half <= 1; half += 2) {
            int c = shade(dark, light, F[0] * side * 0.7f + sx * half * 0.7f, F[1] * side * 0.7f + sy * half * 0.7f, F[2] * side * 0.7f + sz * half * 0.7f) & 0xFFFFFF | (int) (255 * clamp(left)) << 24;
            for (int i = 0; i < al.length; i++) {
                float a = al[i] * length, w = ha[i] * length * fat, up = 0.012f * length * fat * side;
                m.node(x + dx * a + sx * w * half, y + dy * a + sy * w * half, z + dz * a + sz * w * half, 0.2f, al[i], c);
                m.node(x + dx * a + F[0] * up, y + dy * a + F[1] * up, z + dz * a + F[2] * up, 0.4f, al[i], blend(c, light & 0xFFFFFF | c & 0xFF000000, 0.35f));
            }
            m.net(MOON, false, 2);
        }
    }

    /** The ribbon of numerals on a circle (or a spiral: radius and height may change along it). {@code sweep} turns of it exist, its end is thin and bright while it is being written. */
    static void numerals(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r0, float r1, float climb, float from, float sweep, float half, int n, float scroll, float left, float glow) { strip(m, 0, NUMERALS, false, 32, INK, BLUE, x, y, z, nx, ny, nz, r0, r1, climb, from, sweep, half, n, scroll, left, glow); }
    /** Any picture on such a ribbon; {@code tile} = how many half widths long one picture is. The far side is laid before the near one, so its writing never shows through; {@code part} -1 = only the far side, 1 = only the near one, 0 = both. */
    static void strip(MagicMesh m, int part, int tex, boolean light, float tile, int ink, int shine, float x, float y, float z, float nx, float ny, float nz, float r0, float r1, float climb, float from, float sweep, float half, int n, float scroll, float left, float glow) {
        axes(nx, ny, nz);
        float rep = Math.max(1, Math.round(TAU * (r0 + r1) * 0.5f / (tile * half)));
        n = Math.max(4, Math.round(n * Math.abs(sweep)));
        float gx = F[3], gy = F[4], gz = F[5], hx = F[6], hy = F[7], hz = F[8], vx = m.eye(0) - x, vy = m.eye(1) - y, vz = m.eye(2) - z, seeG = gx * vx + gy * vy + gz * vz, seeH = hx * vx + hy * vy + hz * vz;
        for (int near = part > 0 ? 1 : 0; near <= (part < 0 ? 0 : 1); near++) for (int pass = 0; pass < (glow > 0 ? 2 : 1); pass++) {
            boolean open = false;
            for (int i = 0; i <= n; i++) {
                float am = from + TAU * (i + 0.5f) / n * sweep, ab = am - TAU / n * sweep;
                boolean next = i < n && (cos(am) * seeG + sin(am) * seeH >= 0) == (near == 1), last = i > 0 && (cos(ab) * seeG + sin(ab) * seeH >= 0) == (near == 1);
                if (!next && !last) { if (open) { m.net(pass == 0 ? tex : SOFT, light || pass == 1, 2); open = false; } continue; }
                open = true;
                float f = i / (float) n * sweep, a = from + TAU * f, r = mix(r0, r1, f), up = climb * f, c = cos(a) * r, s = sin(a) * r, tip = Math.abs(sweep) >= 0.999f && climb == 0 ? 1 : Math.min(1, Math.min(i, n - i) / 2.5f), w = half * (pass == 0 ? 1 : 1.5f) * (0.25f + 0.75f * tip);
                float px = x + F[3] * c + F[6] * s + F[0] * up, py = y + F[4] * c + F[7] * s + F[1] * up, pz = z + F[5] * c + F[8] * s + F[2] * up; int col = pass == 0 ? alpha(ink, left * (0.5f + 0.5f * tip)) : alpha(shine, glow * left * tip);
                m.node(px + F[0] * w, py + F[1] * w, pz + F[2] * w, pass == 0 ? scroll + f * rep : 0.5f, pass == 0 ? 0 : 0, col); m.node(px - F[0] * w, py - F[1] * w, pz - F[2] * w, pass == 0 ? scroll + f * rep : 0.5f, 1, col);
                if (!next) { m.net(pass == 0 ? tex : SOFT, light || pass == 1, 2); open = false; }
            }
            if (open) m.net(pass == 0 ? tex : SOFT, light || pass == 1, 2);
        }
    }

    /** The anime's sparkle: a tall cross of white light with a yellow-green edge, leaning a little. */
    private static void star4(MagicMesh m, float x, float y, float z, float half, float lean, float on) {
        if (on < 0.04f) return;
        axes(m.eye(0) - x, m.eye(1) - y, m.eye(2) - z);
        for (int o = 0; o < 2; o++) for (int k = 0; k < 2; k++) {
            float a = lean + k * PI / 2, c = cos(a), d = sin(a), l = half * (k == 0 ? 1.25f : 0.85f) * (0.6f + 0.4f * on), gx = F[3] * c + F[6] * d, gy = F[4] * c + F[7] * d, gz = F[5] * c + F[8] * d;
            for (int q = -3; q <= 3; q++) { float f = q / 3f, w = (1 - Math.abs(f)) * (1 - Math.abs(f)); m.point(x + gx * l * f, y + gy * l * f, z + gz * l * f, half * (o == 0 ? 0.20f : 0.11f) * w + 0.004f, alpha(o == 0 ? 0xFFC8E85A : 0xFFEAF8FF, on * (o == 0 ? 0.75f : 1) * (1 - 0.35f * Math.abs(f)))); }
            m.ribbon(o == 0 ? SOFT : RIBBON, true, 0, 0.5f);
        }
        m.sprite(SOFT, true, x, y, z, half * 0.42f, 0, alpha(0xFFD8F0FF, 0.75f * on));
    }

    private static void twinkle(MagicMesh m, float x, float y, float z, float half, float on) { if (on > 0.04f) { m.sprite(SPARK, true, x, y, z, half * (0.6f + 0.6f * on), 0, alpha(WHITE, on)); m.sprite(SOFT, true, x, y, z, half * 0.7f, 0, alpha(ICE, 0.5f * on)); } }

    // ------------------------------------------------------------------ Chrono Stasis
    /** As TIME_STASIS: a glass ball, a tilted ribbon of numerals, sparkles inside, nothing on the ground. New: the ball builds up from the ground and shuts at the top, the ribbon runs out round it, and runs off again when the ball fades. */
    static void stasis(MagicMesh m, float t, float dur, float r, float cy) {
        if (t < 0 || t >= dur) return;
        float shut = 9, back = clamp((t - dur + 10) / 10), close = ease(t / shut), clang = t < shut ? 0 : clamp(1 - (t - shut) / 7), left = 1 - smooth(back);
        float ex = m.eye(0), ez = m.eye(2), yaw = (len(ex, 0, ez) < r ? 2.5f : (float) Math.atan2(ez, ex)) - 0.4f + 0.25f * sin(t * 0.04f), tilt = 0.36f;      // it leans towards whoever looks, so that they see an open ring from every side; the one in the ball has it still
        for (int part = -1; part <= 1; part += 2) {                                 // the far half of the ribbon lies behind the glass
            strip(m, part, NUMERALS, false, 32, INK, BLUE, 0, cy, 0, sin(tilt) * cos(yaw), cos(tilt), sin(tilt) * sin(yaw), r * 1.2f, r * 1.2f, 0, 2.4f + 3 * back, Math.max(0.03f, smooth((t - 2) / 9) * (1 - smooth(back))), r * 0.12f, 48, t * 0.008f, smooth(left * 4), 0.25f * clang);
            if (part < 0 && close > 0.27f) glass(m, cy, r, close, t, clang, left);
        }
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float u = rnd(i, 5) * 1.6f - 0.8f, a = 1.2f + i * 2.4f, q = (float) Math.sqrt(1 - u * u), d = r * (0.25f + 0.55f * rnd(i, 6)), w = sin(t * (0.18f + 0.10f * rnd(i, 8)) + i * 1.9f), on = Math.max(0.8f * clang, w > 0 ? w * w * w : 0) * close * left; star4(m, cos(a) * q * d, cy + u * d, sin(a) * q * d, r * (0.20f + 0.14f * rnd(i, 7)), t * 0.01f, on); }
        if (clang > 0) { twinkle(m, 0, cy + r, 0, r * 0.42f, clang); m.halo(0, cy, 0, r * 0.98f, r * 1.12f, alpha(ICE, 0.5f * clang)); }
    }

    /** The glass: pale and clear in the middle, bluer along its outline, one soft light on the upper left, a bright lip where it is still closing. */
    private static void glass(MagicMesh m, float cy, float r, float close, float t, float clang, float left) {
        float top = PI * close, foot = (float) Math.acos(clamp(cy / r));
        for (int pass = 0; pass < 2; pass++) { for (int i = 0, n = m.some(16, 6); i <= n; i++) { float g = Math.min(top, mix(foot, PI, i / (float) n)); m.ring(-cos(g) * r * (1 - 0.01f * pass), Math.max(0.001f, sin(g) * r), pass == 0 ? alpha(0xFF6E9AF0, 0.85f * left) : alpha(0xFFA8C8FF, (0.42f + 0.4f * clang) * left)); } plain(m, pass == 1, 0, cy, 0, 0, 1, 0, m.some(40, 16), RIM); }
        for (int i = 0, n = m.some(12, 5); i <= n; i++) { float g = Math.min(top, mix(foot, PI, i / (float) n)); m.ring(-cos(g) * r * 0.97f, Math.max(0.001f, sin(g) * r * 0.97f), alpha(0xFF86AEF2, 0.17f * left)); } plain(m, false, 0, cy, 0, 0, 1, 0, m.some(28, 12), EVEN);
        if (close < 0.98f) { float g = top, q = Math.max(0.02f, sin(g) * r), y = -cos(g) * r; m.ring(y - 0.10f, q * 1.004f, alpha(ICE, 0)); m.ring(y - 0.015f, q, alpha(ICE, 0.9f * left)); m.ring(y + 0.015f, q * 0.99f, alpha(WHITE, 0.9f * left)); m.ring(y + 0.05f, q * 0.96f, alpha(BLUE, 0)); plain(m, true, 0, cy, 0, 0, 1, 0, 40, EVEN); }
        axes(m.eye(0), m.eye(1) - cy, m.eye(2));
        float up = F[7] < 0 ? -1 : 1, lit = left * clamp((close - 0.75f) * 5), a = -0.40f, b = 0.44f * up, c = 0.80f;
        for (int k = 0; k < 2; k++) m.sprite(SOFT, true, (F[0] * c + F[3] * a + F[6] * b) * r, cy + (F[1] * c + F[4] * a + F[7] * b) * r, (F[2] * c + F[5] * a + F[8] * b) * r, r * (k == 0 ? 0.42f : 0.20f), 0, alpha(k == 0 ? ICE : WHITE, lit * (k == 0 ? 0.45f : 0.9f)));
    }

    // ------------------------------------------------------------------ Chrono Anastasis
    /** As TIME_CLOCK: the great face opens, its hands sweep back, gold light rains from it, a thin gold line on the ground marks how far it reaches. New: the dial is written hour by hour, solid hands with a fan of light behind them, glints that run down the threads. */
    static void clock(MagicMesh m, float t, float dur, float big, float high) {
        if (t < 0 || t >= dur) return;
        float end = smooth((t - dur + 15) / 15), left = 1 - end, open = ease(t / 20), r = Math.max(0.05f, big * open), round = (int) (t / 72), q = t - 72 * round, back = 71.6f * round + (round > 0 && dur - 72 * round < 45 ? 1.5f * q : q < 16 ? 0.35f * q : q < 28 ? 5.6f : 5.6f + 1.5f * (q - 28)), min = 26 - back * 0.3056f, hor = 2.1f - back * 0.0255f, seen = smooth((t - 2) / 6) * left;
        for (int i = 0; i < 4; i++) m.ring(0, Math.max(0.01f, r * (i == 0 ? 0 : i == 1 ? 0.60f : i == 2 ? 0.93f : 1)), alpha(i < 2 ? 0xFF7C7EE8 : 0xFF9C9CF5, left * (i < 2 ? 0.74f : 0.84f))); plain(m, false, 0, high + 0.12f, 0, 0, -1, 0, 48, EVEN);
        m.sign(SOFT, true, 0, high + 0.2f, 0, 0, -1, 0, r * 1.5f, 0, alpha(0xFF9C9CF5, 0.35f * left));
        m.sigil(SIGIL_CLOCK, 0, high, 0, 0, -1, 0, r, 0, 0, clamp(t / 13), 0, alpha(PEARL, left), 0);
        m.ring(0, r * 0.985f, alpha(ICE, 0)); m.ring(0, r, alpha(ICE, 0.45f * left)); m.ring(0, r * 1.035f, alpha(ICE, 0)); plain(m, true, 0, high, 0, 0, -1, 0, 48, EVEN);
        axes(0, -1, 0);
        for (int i = 0; i < 12; i++) { float d = Math.abs(((min - i) % 12 + 18) % 12 - 6), on = Math.max(clamp(1 - Math.abs(t - 2 - i) / 4), clamp(1 - d / 0.8f) * 0.7f) * left; if (on < 0.04f) continue; hour(i); m.sprite(SOFT, true, D[0] * r * 0.84f, high - 0.12f, D[2] * r * 0.84f, big * 0.15f, 0, alpha(ICE, 0.7f * on)); }
        fan(m, r * 0.63f, min, 2.4f, high - 0.16f, seen, -1);
        hand(m, false, 0, high - 0.30f, 0, 0, -1, 0, min, r * 0.64f, STEEL, PEARL, seen, 0); hand(m, true, 0, high - 0.22f, 0, 0, -1, 0, hor, r * 0.42f, STEEL, PEARL, seen, 0);
        if (round > 0 && dur - 72 * round < 45) q = 72; else blades(m, q, big, high, left); if (q > 14 && q < 26) m.light(0, high - 0.4f, 0, r * 0.7f * clamp(1 - Math.abs(q - 16) / 9), ICE, 0.25f * clamp(1 - Math.abs(q - 16) / 9));
        m.ring(0, big * 0.98f, alpha(AMBER, 0)); m.ring(0, big * 0.99f, alpha(GOLD, 0.8f * open * left)); m.ring(0, big * 1.003f, alpha(AMBER, 0)); plain(m, true, 0, 0.06f, 0, 0, 1, 0, 64, EVEN);
    }

    /** What the spell undoes, as in the anime (Licht's Arrows of Judgment): swords of light rain down, stop dead in the air when the hands stop, then fly back up into the clock and are gone as the hands run backwards. */
    private static void blades(MagicMesh m, float t, float r, float high, float left) {
        for (int i = 0, n = m.some(Math.max(6, Math.min(64, Math.round(5.4f * r))), Math.max(3, Math.min(24, Math.round(2 * r)))); i < n; i++) {
            float a = i * 2.39996f + 0.7f, d = (float) Math.sqrt((i + 0.5f) / n) * r * 0.9f, stop = Math.max(Math.min(1.2f, 0.3f * high), high * (0.16f + 0.66f * rnd(i, 41))), late = 5 * rnd(i, 42), size = (1.45f + 0.5f * rnd(i, 43)) * Math.min(1, Math.max(0.25f, high / 11)), y, v;
            float land = 16, up = 28 + 14 * rnd(i, 44);
            if (t < land) { float f = clamp((t - late) / (land - late)); if (f <= 0) continue; y = mix(high + 7, stop, 1 - (1 - f) * (1 - f * 0.4f)); v = -(1 - f); }
            else if (t < up) { y = stop + 0.03f * sin(t * 2.3f + i); v = 0; }
            else { float f = t - up; y = stop + 0.012f * f * f * (1 + 0.6f * rnd(i, 45)); v = clamp(f / 14); }
            float on = left * clamp((high - 0.2f - y) / 1.6f + (t < land ? 1 : 0)) * smooth((t - late) / 3); if (on <= 0.02f) continue;
            blade(m, cos(a) * d, y, sin(a) * d, i * 1.3f, size, on);
            if (Math.abs(v) > 0.04f) m.streak(SOFT, true, cos(a) * d, y + (v < 0 ? 0.9f * size : -0.1f), sin(a) * d, 0, v < 0 ? 4.5f * -v : -3.0f * v, 0, 0.07f * size, alpha(0xFFFFD25A, 0.85f * on), alpha(GOLD, 0));
            else if (t < 26) m.halo(cos(a) * d, y + 0.3f, sin(a) * d, 0.1f, 0.55f * size, alpha(ICE, 0.55f * on * clamp(1 - (t - land) / 8)));
        }
    }
    /** One sword of light, point down: a four-sided blade with a bright edge, a cross guard and a grip. */
    private static void blade(MagicMesh m, float x, float y, float z, float turn, float s, float on) {
        float c = cos(turn), e = sin(turn);
        for (int row = 0; row < 3; row++) for (int k = 0; k < 5; k++) { float w = (row == 2 ? 0.004f : row == 1 ? 0.060f : 0.068f) * s, u = k % 4 == 0 ? w : k == 2 ? -w : 0, v = k == 1 ? w * 0.42f : k == 3 ? -w * 0.42f : 0; m.node(x + c * u - e * v, y + (row == 0 ? 0.55f : row == 1 ? -0.55f : -0.80f) * s, z + e * u + c * v, 0.4f, 0.4f, alpha(k % 2 == 0 ? 0xFFFFFBE0 : 0xFFFFC84A, on)); }
        m.net(MOON, false, 5);
        for (int q = 0; q < 3; q++) { float gx = q == 1 ? -e : c, gz = q == 1 ? c : e, w = q == 2 ? 0.032f * s : 0.24f * s, lo = q == 2 ? 0.58f : 0.53f, hi = q == 2 ? 0.88f : 0.61f; if (q == 1) w = 0.05f * s; for (int k = 0; k < 4; k++) m.node(x + gx * (k < 2 ? -w : w), y + (k % 2 == 0 ? lo : hi) * s, z + gz * (k < 2 ? -w : w), 0.4f, 0.4f, alpha(q == 2 ? 0xFFFFD25A : 0xFFFFF3B8, on)); m.net(MOON, false, 2); }
        m.streak(SOFT, true, x, y + 0.6f * s, z, 0, -1.4f * s, 0, 0.24f * s, alpha(0xFFFFC23C, 0.60f * on), alpha(0xFFFFC23C, 0.35f * on));
    }

    // ------------------------------------------------------------------ Time Reversal, Time Acceleration
    /** As TIME_REWIND: the dial at the feet, hands that run back, one ribbon that turns against the clock. New: the dial is written, the ribbon runs out, a few sparks fly back to the middle. */
    static void rewind(MagicMesh m, float t, float dur, float r) {
        if (t < 0 || t >= dur) return;
        float left = 1 - smooth((t - dur + 10) / 10), open = ease(t / 5), at = 5 - t * 0.668f;
        dial(m, t, r * open, left, at, 2 - t * 0.0557f, 2.2f);
        belt(m, t, 0.9f, 0.12f, r * 0.9f * open, 0.11f * Math.max(0.6f, r), -1, 0.035f, left);
        for (int i = 0, n = m.some(18, 6); i < n; i++) { float q = frac(t * (0.030f + 0.015f * rnd(i, 1)) + rnd(i, 2)), o = 1 - q, a = i * 2.4f + 1.1f * q, d = r * (0.15f + 1.0f * o), on = smooth(q * 5) * smooth(o * 5) * left; m.streak(SPARK, true, cos(a) * d, 0.25f + 1.3f * rnd(i, 3), sin(a) * d, cos(a) * 0.22f, 0, sin(a) * 0.22f, 0.05f, alpha(WHITE, on), alpha(BLUE, 0.3f * on)); }
    }

    /** Time Acceleration as the owner asked for it: nothing but the ribbon of numerals, close to the body, spinning faster and faster. {@code arm} 0: round the chest. -1 or 1: round one arm, which hangs along y with the end of its hand at 0,0,0 and its shoulder at y 0.75. */
    static void accel(MagicMesh m, float t, float dur, int arm) {
        if (t < 0 || t >= dur) return;
        float left = 1 - smooth((t - dur + 8) / 8), on = Math.max(0.03f, smooth(t / 6) * smooth(left * 1.2f)), u = Math.min(t, 45), turn = t * 0.16f + 0.0065f * u * u + (t - u) * 0.013f * u;   // faster and faster, then steady: the boost lasts up to 220 ticks
        if (arm == 0) { float w = 0.13f; numerals(m, 0, 1.10f, 0, sin(w), cos(w), 0.05f, 0.64f, 0.64f, 0, -turn, on, 0.085f, 44, 0, smooth(left * 4), 0); streaks(m, 0, 1.10f, 0, sin(w), cos(w), 0.05f, 0.70f, 0.10f, turn * 1.25f, 3, left * on); return; }
        numerals(m, 0, 0.10f, 0, 0, 1, 0, 0.215f, 0.215f, 0.215f, -turn * 1.5f * arm, 2.2f * on, 0.066f, 26, 0, smooth(left * 4), 0); streaks(m, 0, 0.34f, 0, 0, 1, 0, 0.26f, 0.22f, turn * 1.9f, 2, left * on);
    }
    /** Thin speed lines that race along with a ribbon. */
    private static void streaks(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float spread, float turn, int n, float on) {
        axes(nx, ny, nz);
        for (int s = 0; s < n; s++) { float up = (rnd(s + 3, 2) * 2 - 1) * spread; for (int i = 0; i <= 8; i++) { float f = i / 8f, g = -turn + s * TAU / n + 1.1f * f, c = cos(g) * r, e = sin(g) * r; m.point(x + F[3] * c + F[6] * e + F[0] * up, y + F[4] * c + F[7] * e + F[1] * up, z + F[5] * c + F[8] * e + F[2] * up, 0.013f * (1 - 0.7f * f), alpha(blend(WHITE, BLUE, f), 0.9f * on * (1 - f))); } m.ribbon(SOFT, true, 0, 0.5f); }
    }

    /** A level ribbon round the caster; it runs out in the first ticks. */
    private static void belt(MagicMesh m, float t, float y, float wobble, float r, float half, float dir, float speed, float left) { numerals(m, 0, y, 0, sin(wobble), cos(wobble), 0, r, r, 0, 0.6f, Math.max(0.03f, smooth(t / 7) * smooth((left - 0.1f) * 1.3f)), half, 44, -dir * t * speed, smooth(left * 4), 0); }

    /** The small dial: see-through glass, the clock on it, its two hands. */
    private static void dial(MagicMesh m, float t, float r, float left, float min, float hor, float tail) {
        float y = 0.05f; r = Math.max(0.05f, r);
        for (int i = 0; i < 3; i++) m.ring(0, Math.max(0.01f, r * (i == 0 ? 0 : i == 1 ? 0.62f : 1)), alpha(i < 2 ? 0xFF7E98DC : 0xFFB4CCFF, left * (i < 2 ? 0.44f : 0.58f))); plain(m, false, 0, y - 0.02f, 0, 0, 1, 0, 40, EVEN);
        m.sigil(SIGIL_CLOCK, 0, y, 0, 0, 1, 0, r, 0, 0, clamp(t / 6), 0, alpha(PEARL, left), 0);
        fan(m, r * 0.62f, min, tail, y + 0.03f, 0.7f * left, 1);
        hand(m, false, 0, y + 0.07f, 0, 0, 1, 0, min, r * 0.64f, STEEL, PEARL, left, 0.2f * left); hand(m, true, 0, y + 0.04f, 0, 0, 1, 0, hor, r * 0.42f, STEEL, PEARL, left, 0.15f * left);
        m.sprite(SOFT, true, 0, 0.25f, 0, r * 0.6f, 0, alpha(ICE, 0.28f * left));
    }

    /** The fan of light a running hand leaves behind; {@code span} in hours, against its way. */
    private static void fan(MagicMesh m, float r, float at, float span, float y, float on, float up) {
        axes(0, up, 0);
        for (int i = 0; i <= 10; i++) { float f = i / 10f, q = (1 - f) * (1 - f); hour(at + span * f); m.node(D[0] * r * 0.1f, y, D[2] * r * 0.1f, 0.5f, 0.5f, alpha(FAN, 0.2f * on * q)); m.node(D[0] * r, y, D[2] * r, 0.5f, 0.5f, alpha(FAN, 0.75f * on * q)); }
        m.net(SOFT, false, 2);
    }
}
