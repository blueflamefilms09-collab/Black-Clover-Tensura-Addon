package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Time Magic as flowing magic, after the same design as TimeMagicLayer (which stays): glass sphere, white ribbon of Roman numerals, clock face, arrow hands, four-pointed sparkles, gold rain. The ground lies at y 0. Ticks. */
final class TimeFlow {
    private TimeFlow() {}
    private static final int WHITE = 0xFFFFFFFF, ICE = 0xFFB4CCFF, BLUE = 0xFF5A82F0, DEEP = 0xFF16205C, VIOLET = 0xFF8C84F5, GOLD = 0xFFFFD86B, AMBER = 0xFFE09030, INK = 0xFF8CA6EA, STEEL = 0xFFB4C0EC, PEARL = 0xFFFFFFFF;

    // ------------------------------------------------------------------ shared pieces
    /** An even see-through colour on a body turned round an axis: glass, a disc, a cone of light. */
    static void plain(MagicMesh m, boolean light, float x, float y, float z, float nx, float ny, float nz, int sides, int look) { m.turned(SOFT, light, x, y, z, nx, ny, nz, sides, 0, 0, 0.5f, 0.5f, 0, look); }

    /** Which way hour {@code h} (0..12) lies on a clock whose face looks along the normal given to {@link FlowParts#axes}. {@code out} 0..2. */
    private static final float[] D = new float[3];
    private static void hour(float h) { float a = TAU * h / 12, s = sin(a), c = cos(a); D[0] = F[6] * c + F[3] * s; D[1] = F[7] * c + F[4] * s; D[2] = F[8] * c + F[5] * s; }

    /** The hands of the anime's clock, along and half as wide: the short one like a chess piece with a spear head, the long one slender with a bulb, a pair of ovals and an arrow head. Firm, with a raised back; {@code left} burns them away. */
    private static final float[][] AL = {{-0.09f, -0.06f, 0, 0.05f, 0.07f, 0.085f, 0.12f, 0.14f, 0.16f, 0.24f, 0.36f, 0.50f, 0.515f, 0.54f, 0.58f, 0.605f, 0.62f, 0.67f, 0.68f, 0.84f, 1f}, {-0.07f, -0.04f, 0, 0.045f, 0.07f, 0.16f, 0.30f, 0.44f, 0.50f, 0.525f, 0.56f, 0.595f, 0.62f, 0.655f, 0.68f, 0.70f, 0.72f, 0.73f, 0.86f, 1f}};
    private static final float[][] HA = {{0.03f, 0.13f, 0.17f, 0.13f, 0.04f, 0.15f, 0.15f, 0.05f, 0.18f, 0.12f, 0.075f, 0.065f, 0.17f, 0.27f, 0.27f, 0.17f, 0.065f, 0.07f, 0.23f, 0.13f, 0.002f}, {0.01f, 0.05f, 0.062f, 0.045f, 0.014f, 0.052f, 0.040f, 0.012f, 0.03f, 0.070f, 0.080f, 0.050f, 0.050f, 0.065f, 0.035f, 0.016f, 0.016f, 0.085f, 0.042f, 0.002f}};
    static void hand(MagicMesh m, boolean small, float x, float y, float z, float nx, float ny, float nz, float h, float length, int dark, int light, float left, float glow) {
        float[] al = AL[small ? 0 : 1], ha = HA[small ? 0 : 1]; float fat = 1;
        axes(nx, ny, nz); hour(h);
        float dx = D[0], dy = D[1], dz = D[2]; hour(h + 3); float sx = D[0], sy = D[1], sz = D[2];
        if (ny < 0) dark = blend(dark, light, 0.75f); float side = (m.eye(0) - x) * F[0] + (m.eye(1) - y) * F[1] + (m.eye(2) - z) * F[2] >= 0 ? 1 : -1;
        if (glow > 0) { m.point(x - dx * 0.1f * length, y - dy * 0.1f * length, z - dz * 0.1f * length, 0.16f * length, alpha(ICE, glow)); m.point(x + dx * 1.08f * length, y + dy * 1.08f * length, z + dz * 1.08f * length, 0.16f * length, alpha(ICE, glow)); m.ribbon(SOFT, true, 0, 0.5f); }
        for (int half = -1; half <= 1; half += 2) {
            int c = shade(dark, light, F[0] * side * 0.7f + sx * half * 0.7f, F[1] * side * 0.7f + sy * half * 0.7f, F[2] * side * 0.7f + sz * half * 0.7f) & 0xFFFFFF | (int) (255 * clamp(left)) << 24;
            for (int i = 0; i < al.length; i++) {
                float a = al[i] * length, w = ha[i] * length * fat, up = (0.012f + 0.22f * ha[i]) * length * fat * side;
                m.node(x + dx * a + sx * w * half, y + dy * a + sy * w * half, z + dz * a + sz * w * half, 0.2f, al[i], c);
                m.node(x + dx * a + F[0] * up, y + dy * a + F[1] * up, z + dz * a + F[2] * up, 0.4f, al[i], blend(c, light & 0xFFFFFF | c & 0xFF000000, 0.35f));
            }
            m.net(MOON, false, 2);
        }
    }

    /** The ribbon of numerals on a circle (or a spiral: radius and height may change along it). {@code sweep} turns of it exist, its end is thin and bright while it is being written. */
    static void numerals(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r0, float r1, float climb, float from, float sweep, float half, int n, float scroll, float left, float glow) { strip(m, NUMERALS, false, 32, INK, BLUE, x, y, z, nx, ny, nz, r0, r1, climb, from, sweep, half, n, scroll, left, glow); }
    /** Any picture on such a ribbon; {@code tile} = how many half widths long one picture is. */
    static void strip(MagicMesh m, int tex, boolean light, float tile, int ink, int shine, float x, float y, float z, float nx, float ny, float nz, float r0, float r1, float climb, float from, float sweep, float half, int n, float scroll, float left, float glow) {
        axes(nx, ny, nz);
        float rep = Math.max(1, Math.round(TAU * (r0 + r1) * 0.5f / (tile * half)));
        n = Math.max(4, Math.round(n * Math.abs(sweep)));
        for (int pass = 0; pass < (glow > 0 ? 2 : 1); pass++) {
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n * sweep, a = from + TAU * f, r = mix(r0, r1, f), up = climb * f, c = cos(a) * r, s = sin(a) * r, tip = Math.abs(sweep) >= 0.999f && climb == 0 ? 1 : Math.min(1, Math.min(i, n - i) / 2.5f), w = half * (pass == 0 ? 1 : 1.5f) * (0.25f + 0.75f * tip);
                float px = x + F[3] * c + F[6] * s + F[0] * up, py = y + F[4] * c + F[7] * s + F[1] * up, pz = z + F[5] * c + F[8] * s + F[2] * up; int col = pass == 0 ? alpha(ink, left * (0.5f + 0.5f * tip)) : alpha(shine, glow * left * tip);
                m.node(px + F[0] * w, py + F[1] * w, pz + F[2] * w, pass == 0 ? scroll + f * rep : 0.5f, pass == 0 ? 0 : 0, col); m.node(px - F[0] * w, py - F[1] * w, pz - F[2] * w, pass == 0 ? scroll + f * rep : 0.5f, 1, col);
            }
            m.net(pass == 0 ? tex : SOFT, light || pass == 1, 2);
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
    /** Blue glass runs up round the target and shuts at the top, a ribbon of numerals swings round it; what floats inside stops dead, big sparkles stand in it. At the end it breaks and time runs on. */
    static void stasis(MagicMesh m, float t, float dur, float r) {
        float shut = 9, breaks = dur - 9, h = t - breaks;
        if (t < 0 || t >= dur) return;
        float cy = r * 0.69f, close = ease(t / shut), foot = (float) Math.sqrt(Math.max(0.05f, r * r - cy * cy)), end = smooth(h / 9), still = t < shut ? t : shut + Math.max(0, h) * 1.5f, clang = t < shut ? 0 : clamp(1 - (t - shut) / 8);
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, foot * 1.6f, 0, alpha(DEEP, 0.65f * smooth(t / 5) * (1 - end)));
        m.ring(0, foot * 0.98f, alpha(ICE, 0.02f)); m.ring(0.02f, foot, alpha(ICE, 0.9f * smooth(t / 4) * (1 - end))); m.ring(0, foot * 1.22f, alpha(BLUE, 0.02f)); m.turned(RIBBON, true, 0, 0.04f, 0, 0, 1, 0, 28, 5, 0.6f, 0.2f, 0, 0, EVEN);
        if (h < 1) glass(m, cy, r, close, t, clang);
        // the ribbon: runs out round the sphere, then hangs there and only creeps, as now
        float yaw = 0.9f + t * 0.012f, tilt = 0.42f, nx = sin(tilt) * cos(yaw), ny = cos(tilt), nz = sin(tilt) * sin(yaw), out = 1 + 0.5f * end;
        numerals(m, 0, cy, 0, nx, ny, nz, r * 1.22f * out, r * 1.22f * out, 0, 2.4f, Math.max(0.05f, smooth((t - 3) / 9)), r * 0.125f, 40, t * 0.008f, 1 - end, 0.45f * clang);
        // what floated in there stands still
        for (int i = 0, n = m.some(26, 8); i < n; i++) {
            float u = rnd(i, 1) * 2 - 1, d = r * (0.35f + 0.55f * rnd(i, 2)), a = i * 2.4f + still * 0.22f, s = (float) Math.sqrt(1 - u * u), on = smooth((t - 2) / 5) * (1 - end);
            m.streak(SPARK, true, cos(a) * s * d, cy + u * d, sin(a) * s * d, -sin(a) * 0.13f, 0, cos(a) * 0.13f, 0.045f, alpha(BLUE, on), alpha(WHITE, on));
        }
        for (int i = 0, n = m.some(5, 3); i < n; i++) { float a = 1.2f + i * 2.4f, u = i == 0 ? 0.1f : rnd(i, 5) * 1.2f - 0.6f, w = sin(t * (0.13f + 0.05f * rnd(i, 8)) + i * 1.9f), on = Math.max(clang, w > 0 ? w * w : 0) * close * (1 - end); star4(m, cos(a) * r * 0.55f, cy + u * r * 0.7f, sin(a) * r * 0.55f, r * (0.36f + 0.22f * rnd(i, 7)), 0.35f + 0.25f * rnd(i, 9), on); }
        if (clang > 0) { float e = (t - shut) / 8; m.wave(0, 0.1f, 0, 0, 1, 0, r * 3.0f, e, ICE); m.light(0, cy + r, 0, r * 1.1f * clang, ICE, clang); twinkle(m, 0, cy + r, 0, r * 0.6f, clang); for (int q = 0; q <= 12; q++) { float g = PI * q / 12; m.ring(-cos(g) * r * (1 + 0.55f * ease(e)), Math.max(0.001f, sin(g) * r * (1 + 0.55f * ease(e))), alpha(ICE, 0.55f * clang)); } plain(m, true, 0, cy, 0, 0, 1, 0, 36, RIM); }
        if (h >= 0) shatter(m, cy, r, h);
    }

    /** The glass: clear in the middle, bright along its outline, a window's light on it, a bright lip where it is still closing. */
    private static void glass(MagicMesh m, float cy, float r, float close, float t, float clang) {
        float top = PI * close, foot = (float) Math.acos(clamp(cy / r));
        for (int pass = 0; pass < 2; pass++) { for (int i = 0, n = 14; i <= n; i++) { float g = Math.min(top, mix(foot, PI, i / (float) n)); m.ring(-cos(g) * r * (1 - 0.01f * pass), Math.max(0.001f, sin(g) * r), pass == 0 ? alpha(0xFF4F86E0, 0.95f) : alpha(0xFF7FB0FF, 0.34f + 0.6f * clang)); } plain(m, pass == 1, 0, cy, 0, 0, 1, 0, 32, RIM); }
        if (close >= 0.98f) { for (int i = 0; i <= 5; i++) { float g = PI * 0.49f * (1 - i / 5f); m.ring(cos(g) * r * 0.97f, Math.max(0.001f, sin(g) * r * 0.97f), alpha(i < 2 ? 0xFF3F7CEC : 0xFF6C9EF0, 0.44f)); } plain(m, false, 0, cy, 0, m.eye(0), m.eye(1) - cy, m.eye(2), 24, EVEN); }
        m.halo(0, cy, 0, r, r * 1.3f * close, alpha(BLUE, 0.22f + 0.4f * clang));
        if (close < 0.98f) { float g = top, q = Math.max(0.02f, sin(g) * r), y = -cos(g) * r; m.ring(y - 0.05f, q, alpha(ICE, 0.1f)); m.ring(y, q, WHITE); m.ring(y + 0.16f, q * 0.97f, alpha(BLUE, 0.05f)); m.turned(FLAME, true, 0, cy, 0, 0, 1, 0, 28, 4, 0.5f, t * 0.1f, t * 0.05f, 0, EVEN); return; }
        // reflections: a tall window upper left, its echo lower right; both slide a little so the ball feels round
        float ex = m.eye(0), ey = m.eye(1) - cy, ez = m.eye(2); axes(ex, ey, ez);
        float ux = F[6], uy = F[7], uz = F[8], sg = uy < 0 ? -1 : 1, lx = F[3], ly = F[4], lz = F[5];
        for (int k = 0; k < 3; k++) {
            float a0 = k == 0 ? 0.62f : k == 1 ? 0.80f : 0.98f, a1 = k == 0 ? 0.77f : k == 1 ? 0.86f : 1.13f, b0 = k == 2 ? -0.62f : 2.05f, b1 = k == 2 ? -1.25f : 2.85f; int nb = 7;
            for (int j = 0; j <= 2; j++) for (int i = 0; i <= nb; i++) { float a = mix(a0, a1, j / 2f), b = mix(b0, b1, i / (float) nb) + 0.05f * sin(t * 0.05f), c = cos(a) * r * 1.005f, s = sin(a) * r * 1.005f, X = cos(b) * s, Y = sin(b) * s * sg, e = sin(PI * i / nb); m.node(F[0] * c + lx * X + ux * Y, cy + F[1] * c + ly * X + uy * Y, F[2] * c + lz * X + uz * Y, 0.5f, 0.5f, alpha(k == 2 ? ICE : WHITE, (j == 1 ? 1 : 0) * e * (k == 0 ? 0.95f : k == 1 ? 0.5f : 0.55f))); }
            m.net(SOFT, true, nb + 1);
        }
        float sw = frac(t / 34f) * 2 - 0.5f;                                      // a glint that wanders over it now and then
        for (int j = 0; j <= 2; j++) for (int i = 0; i <= 8; i++) { float X = (sw * 2 - 1 + (j - 1) * 0.10f) * 0.9f, Y = (i / 8f * 2 - 1) * 0.95f; X += 0.25f * Y; float q = X * X + Y * Y, c = q < 1 ? (float) Math.sqrt(1 - q) : 0; m.node((F[0] * c + lx * X + ux * Y) * r, cy + (F[1] * c + ly * X + uy * Y) * r, (F[2] * c + lz * X + uz * Y) * r, 0.5f, 0.5f, alpha(ICE, j == 1 && q < 1 ? 0.5f * c : 0)); }
        m.net(SOFT, true, 9);
    }

    /** The sphere in pieces: triangles of glass that jump off, turn and fall. */
    private static void shatter(MagicMesh m, float cy, float r, float h) {
        float e = clamp(h / 9), left = 1 - e * e; m.light(0, cy, 0, r * 1.7f * (1 - e), ICE, 0.7f * (1 - e));
        for (int i = 0, n = m.some(54, 20); i < n; i++) {
            float u = 1 - 2 * (i + 0.5f) / n, a = i * 2.39996f, s = (float) Math.sqrt(1 - u * u), nx = cos(a) * s, nz = sin(a) * s, out = r * (1 + 1.0f * ease(e) * (0.4f + 0.7f * rnd(i, 21))), x = nx * out, y = Math.max(0.04f, cy + u * out - 1.6f * e * e * (0.5f + rnd(i, 22))), z = nz * out, spin = i + h * (0.25f + 0.4f * rnd(i, 23)), size = r * (0.15f + 0.12f * rnd(i, 24)) * (1 - 0.4f * e);
            axes(nx + 0.7f * e * sin(spin), u + 0.7f * e * cos(spin * 1.3f), nz + 0.6f * e * sin(spin * 0.7f)); float flash = 0.35f + 0.65f * Math.abs(sin(spin * 1.4f));
            for (int k = 0; k < 4; k++) { float g = spin * 0.6f + TAU * Math.min(k, 2) / 3 + (k == 1 ? 0.4f : 0), c = cos(g) * size, d = sin(g) * size; m.node(x + F[3] * c + F[6] * d, y + F[4] * c + F[7] * d, z + F[5] * c + F[8] * d, 0.5f, 0.5f, alpha(k == 0 ? WHITE : ICE, left * flash * (k == 0 ? 0.95f : 0.5f))); }
            m.net(SOFT, true, 2);
            if (i % 4 == 0) twinkle(m, x, y, z, 0.16f, left * flash);
        }
    }

    // ------------------------------------------------------------------ Chrono Anastasis
    /** The great clock opens hour by hour over the place, its hands sweep back to twelve, gold rains down; when they meet the clock strikes and everything that fell runs up again. */
    static void clock(MagicMesh m, float t, float dur, float big, float high) {
        if (t < 0 || t >= dur) return;
        float end = smooth((t - dur + 13) / 13), strike = 46, h = t - strike, ring = h < 0 ? 0 : clamp(1 - h / 14), open = ease(t / 14), r = big * (0.55f + 0.45f * open), left = 1 - end;
        float run = 1 - smooth(t / strike) * 0.55f - 0.45f * clamp(t / strike), min = h < 0 ? 26 * run : -h * h * 0.012f, hor = h < 0 ? 4.4f * run : 0;
        // the face: blue-violet glass that looks down, a deeper middle, the dial in two layers over it
        for (int i = 0; i < 4; i++) m.ring(0, Math.max(0.01f, r * (i == 0 ? 0 : i == 1 ? 0.58f : i == 2 ? 0.92f : 1)), alpha(i < 2 ? 0xFF7A7CF6 : 0xFF6466EE, open * left * (i < 2 ? 0.60f : i == 2 ? 0.78f : 0.85f))); plain(m, false, 0, high + 0.12f, 0, 0, -1, 0, 40, EVEN);
        m.sign(CLOUD, true, 0, high + 0.10f, 0, 0, -1, 0, r * 0.95f, -t * 0.004f, alpha(0xFFA8B0FF, 0.30f * open * left)); m.sign(SOFT, true, 0, high + 0.2f, 0, 0, -1, 0, r * 1.55f, 0, alpha(VIOLET, 0.35f * open * left));
        m.sigil(SIGIL_CLOCK, 0, high, 0, 0, -1, 0, r, 0, 0, clamp(t / 17), end, PEARL, 0);
        m.ring(-0.02f, r * 0.985f, alpha(ICE, left * open * 0.55f)); m.ring(0.10f, r * 1.005f, alpha(WHITE, left * open * 0.75f)); m.ring(0.9f, r * 1.06f, alpha(VIOLET, 0.05f * left * open)); m.turned(FLAME, true, 0, high, 0, 0, -1, 0, 44, 12, 0.5f, t * 0.03f, -t * 0.01f, 0, EVEN);
        axes(0, -1, 0);
        for (int i = 0; i < 12; i++) {                                            // an hour lights up when it is written and whenever the long hand passes it
            float born = 3 + i * 1.1f, d = Math.abs(((min - i) % 12 + 18) % 12 - 6), near = clamp(1 - d / 0.9f), on = (clamp(1 - Math.abs(t - born) / 4) + near * 0.9f * open + ring) * left; if (on < 0.04f) continue;
            hour(i); float x = D[0] * r * 0.99f, z = D[2] * r * 0.99f; m.sprite(SPARK, true, x, high - 0.15f, z, big * 0.085f * (0.6f + 0.6f * clamp(on)), 0, alpha(ring > 0.2f ? GOLD : WHITE, clamp(on))); m.sprite(SOFT, true, D[0] * r * 0.80f, high - 0.12f, D[2] * r * 0.80f, big * 0.16f, 0, alpha(ring > 0.2f ? GOLD : ICE, 0.65f * clamp(on)));
        }
        float seen = smooth((t - 6) / 6) * left;
        axes(0, -1, 0);                                                           // the light the long hand leaves behind while it runs back
        float tail = clamp(Math.abs(run) * 1.4f) * 3.2f; if (h < 0 && seen > 0) { for (int i = 0; i <= 10; i++) { float f = i / 10f; hour(min + tail * f); m.node(D[0] * r * 0.10f, high - 0.16f, D[2] * r * 0.10f, 0.5f, 0.5f, alpha(ICE, 0.10f * seen * (1 - f))); m.node(D[0] * r * 0.63f, high - 0.16f, D[2] * r * 0.63f, 0.5f, 0.5f, alpha(ICE, 0.62f * seen * (1 - f) * (1 - f))); } m.net(SOFT, true, 2); }
        hand(m, false, 0, high - 0.30f, 0, 0, -1, 0, min, r * 0.66f, STEEL, PEARL, seen, 0.5f * seen); hand(m, true, 0, high - 0.22f, 0, 0, -1, 0, hor, r * 0.43f, STEEL, PEARL, seen, 0.4f * seen);
        rain(m, t, h, r, high, left);
        // the ground under it: a gold edge and the dial thrown down as light; the strike runs out from the middle
        float land = smooth((t - 15) / 8) * left;
        m.sigil(SIGIL_CLOCK, 0, 0.06f, 0, 0, 1, 0, big, 0, 0, clamp((t - 13) / 12), end, alpha(AMBER, 0.75f), 0);
        m.ring(0, big * 0.985f, alpha(GOLD, 0)); m.ring(0.03f, big, alpha(GOLD, land)); m.ring(0.7f + 0.5f * ring, big * 1.01f, alpha(AMBER, 0.02f)); m.turned(FLAME, true, 0, 0.05f, 0, 0, 1, 0, 44, 14, 0.7f, -t * 0.05f, 0, 0, EVEN);
        if (h >= 0 && h < 16) {
            float e = h / 16; for (int k = 0; k < 3; k++) { float q = clamp((h - k * 2.5f) / 13); if (q > 0 && q < 1) { m.wave(0, high - 0.4f, 0, 0, -1, 0, r * 1.25f, q, k == 1 ? ICE : GOLD); m.wave(0, 0.15f + 0.1f * k, 0, 0, 1, 0, big * 1.2f, q, k == 1 ? WHITE : GOLD); } }
            m.light(0, high - 0.6f, 0, big * 0.7f * (1 - e), GOLD, ring); for (int q = 0; q <= 6; q++) { float f = q / 6f; m.ring((high - 0.4f) * f, big * (0.05f + 0.10f * (1 - f) * (1 - f)) * (1 + e), alpha(blend(GOLD, WHITE, f * 0.6f), ring * 0.8f * (0.3f + 0.7f * f))); } m.turned(FLAME, true, 0, 0.05f, 0, 0, 1, 0, 18, 3, 1.4f, -t * 0.12f, 0, 0.3f, CORE);
        }
    }

    /** Gold light: threads that fall from the face; after the strike the same threads and the dust on the ground go up again. */
    private static void rain(MagicMesh m, float t, float h, float r, float high, float left) {
        float drop = high - 0.3f, back = h < 0 ? 0 : h;
        for (int i = 0, n = m.some(150, 50); i < n; i++) {
            float a = i * 2.39996f, d = (float) Math.sqrt((i + 0.5f) / n) * r * 0.95f, late = 8 + 12 * rnd(i, 31), speed = 0.028f + 0.022f * rnd(i, 32), pass = (Math.min(t, 46) - back * 1.3f - late) * speed; if (t < late || pass < 0) continue;
            float k = frac(pass), len = 1.3f + 2.4f * rnd(i, 33), y = drop * (1 - k), on = left * smooth(k * 9) * smooth((1 - k) * 7) * (0.55f + 0.45f * sin(t * 0.7f + i)), x = cos(a) * d, z = sin(a) * d;
            if (i % 3 == 0) m.streak(RIBBON, true, x, Math.min(drop, y + len * 1.6f), z, 0, -Math.min(y + len * 1.6f, len * 3), 0, 0.075f, alpha(0xFFE8C840, 0.6f * on), alpha(0xFFFFF08C, on));
            else m.streak(LICK, true, x, Math.min(drop, y + len), z, 0, -Math.min(y + len, len), 0, 0.075f, alpha(AMBER, 0.2f * on), alpha(0xFFFFEBB0, on));
            if (h < 0 && k > 0.9f) m.sprite(SPARK, true, x, 0.12f, z, 0.35f * (k - 0.9f) * 10, 0, alpha(GOLD, left * (1 - k) * 10));
        }
        for (int i = 0, n = m.some(26, 8); i < n; i++) { float a = i * 2.39996f + 2, d = (float) Math.sqrt((i + 0.5f) / n) * r * 0.9f, on = left * smooth((t - 6 - 0.4f * i) / 6) * (0.5f + 0.5f * sin(t * 0.5f + i * 2.3f)); m.streak(RIBBON, true, cos(a) * d, high + 0.2f, sin(a) * d, 0, 3.2f + 2.5f * rnd(i, 35), 0, 0.07f, alpha(0xFFFFF08C, 0.8f * on), alpha(0xFFE8C840, 0.05f * on)); }
        for (int i = 0, n = m.some(14, 6); i < n; i++) {                          // wide soft shafts, the curtains of now
            float a = i * 2.39996f + 0.7f, d = (float) Math.sqrt((i + 0.5f) / n) * r * 0.86f, show = ease((t - 7 - i * 0.6f) / 11), on = left * show * (0.45f + 0.35f * sin(t * 0.21f + i * 1.9f)); if (show <= 0) continue;
            float x = cos(a) * d, z = sin(a) * d; m.point(x, high - 0.1f, z, 0.75f, alpha(GOLD, 0.66f * on + 0.1f)); m.point(x, high - drop * show * 0.6f, z, 0.95f, alpha(GOLD, 0.52f * on + 0.08f)); m.point(x, high - drop * show, z, 1.15f, alpha(AMBER, 0.2f * on)); m.ribbon(STREAK, true, 0.35f, i * 0.37f + 0.004f * t);
        }
        if (h >= 0) for (int i = 0, n = m.some(70, 24); i < n; i++) { float a = i * 2.4f + 1, d = r * (float) Math.sqrt(rnd(i, 41)), k = clamp((h - 6 * rnd(i, 42)) / (16 + 8 * rnd(i, 43))); if (k <= 0 || k >= 1) continue; m.streak(SPARK, true, cos(a) * d, 0.1f + high * 0.8f * k * k, sin(a) * d, 0, 0.35f + 0.8f * k, 0, 0.13f, alpha(AMBER, left * (1 - k)), alpha(0xFFFFF3C8, left * smooth(k * 8) * smooth((1 - k) * 3))); }
    }

    // ------------------------------------------------------------------ Time Reversal
    /** A dial on the ground whose hands run back; a ribbon unwinds upward, sparks and rings run inward, as if the blow were taken back. */
    static void rewind(MagicMesh m, float t, float dur, float r) {
        if (t < 0 || t >= dur) return;
        float end = smooth((t - dur + 9) / 9), left = 1 - end, open = ease(t / 6), back = -(t * 0.42f + 0.012f * t * t), in = smooth(t / 5) * left;
        dial(m, t, r * open, left, 0.05f, end);
        trail(m, r * 0.63f * open, back, 3.4f, 0.09f, 0.75f * in, ICE);
        hand(m, false, 0, 0.13f, 0, 0, 1, 0, back, r * 0.68f * open, STEEL, PEARL, in, 0.4f * in); hand(m, true, 0, 0.10f, 0, 0, 1, 0, 8 + back / 12, r * 0.44f * open, STEEL, PEARL, in, 0.3f * in);
        // the ribbon comes off the dial and winds up, against the clock
        float un = smooth((t - 2) / 20); numerals(m, 0, 0.25f, 0, 0, 1, 0, r * 0.98f, r * 0.55f, 1.75f, t * 0.085f, Math.max(0.08f, 2.1f * un), 0.115f * r * 0.8f, 26, -t * 0.03f, left, 0.10f);
        for (int k = 0; k < 3; k++) { float q = frac(t * 0.045f + k / 3f), w = r * (1.75f - 0.65f * q), on = 0.8f * smooth(q * 4) * smooth((1 - q) * 4) * left * smooth((t - 1) / 4); m.ring(0, w, alpha(BLUE, 0)); m.ring(0.03f, w + 0.05f * r, alpha(ICE, on)); m.ring(0.02f, w + 0.34f * r, alpha(BLUE, 0)); m.turned(FLAME, true, 0, 0.08f, 0, 0, 1, 0, 26, 5, 0.5f, t * 0.05f, t * 0.02f, 0, EVEN); }
        for (int i = 0, n = m.some(46, 16); i < n; i++) {                         // sparks fly back to where they came from
            float q = frac(t * (0.030f + 0.015f * rnd(i, 1)) + rnd(i, 2)), o = 1 - q, a = i * 2.4f + 1.1f * q, d = r * (0.12f + 1.5f * o), y = 0.25f + (0.4f + 1.9f * rnd(i, 3)) * 4 * o * q + 0.7f * q, on = smooth(q * 5) * smooth(o * 5) * left; m.streak(SPARK, true, cos(a) * d, y, sin(a) * d, cos(a) * 0.32f, 0.05f, sin(a) * 0.32f, 0.075f, alpha(WHITE, on), alpha(BLUE, 0.35f * on));
        }
        for (int i = 0; i < 6; i++) { float w = sin(t * 0.3f + i * 2.2f), a = i * 2.4f; twinkle(m, cos(a) * r * 0.75f, 0.5f + 0.28f * i, sin(a) * r * 0.75f, 0.17f, w * w * w * left); }
        for (int q = 0; q <= 5; q++) { float f = q / 5f; m.ring(2.1f * f, r * (0.92f - 0.30f * f), alpha(blend(BLUE, VIOLET, f), left * open * 0.5f * (1 - f) + 0.02f)); } m.turned(AURORA, true, 0, 0.05f, 0, 0, 1, 0, 24, 2, 0.8f, t * 0.03f, -t * 0.008f, 0, RIM);
    }

    // ------------------------------------------------------------------ Time Acceleration
    /** Two ribbons race round the caster with speed lines behind them, the hands of the dial at the feet blur; it ends with a jerk forward. */
    static void accel(MagicMesh m, float t, float dur, float r) {
        if (t < 0 || t >= dur) return;
        float end = smooth((t - dur + 8) / 8), left = 1 - end, open = ease(t / 5), run = 0.3f * t + 0.016f * t * t, in = smooth(t / 4) * left, R = r * 1.35f;
        dial(m, t, R * open, left, 0.05f, end);
        for (int k = 0; k < 2; k++) trail(m, R * 0.63f * open, run + 6 * k, -5.2f, 0.09f + 0.01f * k, 0.8f * in, k == 0 ? ICE : GOLD);
        hand(m, false, 0, 0.13f, 0, 0, 1, 0, run, R * 0.68f * open, STEEL, PEARL, in, 0.5f * in); hand(m, true, 0, 0.10f, 0, 0, 1, 0, 2 + run / 12, R * 0.44f * open, STEEL, PEARL, in, 0.3f * in);
        for (int k = 0; k < 2; k++) {
            float w = (k == 0 ? 0.15f : -0.17f), y = 0.55f + 0.85f * k + 0.06f * sin(t * 0.3f + k * 2), q = R * (0.88f - 0.10f * k) * (0.7f + 0.3f * open) * (1 + 0.35f * end), a = -t * (0.20f + 0.004f * t) * (1 + 0.25f * k) + k * 2.2f;
            numerals(m, 0, y, 0, sin(w), cos(w), 0.1f * w, q, q, 0, a, 0.86f * smooth(t / 6) + 0.02f, 0.115f * r, 34, 0, left, 0.12f);
            axes(sin(w), cos(w), 0.1f * w);
            for (int s = 0, n = m.some(9, 4); s < n; s++) {                      // speed lines on the same ring
                float a0 = a * 1.25f + s * TAU / n, d = q * (1.04f + 0.13f * rnd(s + 20 * k, 1)), up = (rnd(s + 20 * k, 2) - 0.5f) * 0.5f; for (int i = 0; i <= 8; i++) { float f = i / 8f, g = a0 + 0.95f * f, c = cos(g) * d, e = sin(g) * d; m.point(F[3] * c + F[6] * e + F[0] * up, y + F[4] * c + F[7] * e + F[1] * up, F[5] * c + F[8] * e + F[2] * up, 0.032f * (1 - 0.7f * f), alpha(blend(WHITE, s % 3 == 0 ? GOLD : BLUE, f * 1.3f), 0.95f * in * (1 - f))); }
                m.ribbon(RIBBON, true, 0.5f, s * 0.3f);
            }
        }
        for (int o = 0; o < 2; o++) { for (int q = 0; q <= 5; q++) { float f = q / 5f; m.ring(2.3f * f * open, R * (0.72f - 0.22f * f + 0.12f * o), alpha(blend(o == 0 ? ICE : BLUE, VIOLET, f), in * 0.34f * (1 - f) + 0.01f)); } m.turned(FLAME, true, 0, 0.05f, 0, 0, 1, 0, 22, 4, 0.7f, -t * 0.09f, t * 0.07f, 0.9f, RIM); }
        for (int i = 0, n = m.some(34, 12); i < n; i++) { float q = frac(t * (0.05f + 0.02f * rnd(i, 1)) + rnd(i, 2)), a = i * 2.4f + t * 0.24f, d = R * (0.45f + 0.5f * rnd(i, 3)); m.streak(SPARK, true, cos(a) * d, 0.1f + 2.3f * q, sin(a) * d, sin(a) * 0.12f, 0.30f, -cos(a) * 0.12f, 0.06f, alpha(BLUE, 0.4f * in * (1 - q)), alpha(i % 4 == 0 ? GOLD : WHITE, in * smooth(q * 6) * smooth((1 - q) * 4))); }
        for (int k = 0; k < 3; k++) { float q = frac(t / 13f + k / 3f); m.wave(0, 0.1f, 0, 0, 1, 0, R * 1.5f, q, alpha(k == 0 ? GOLD : ICE, 0.75f * in)); }
        if (end > 0 && end < 1) { m.wave(0, 1, 0, 0, 1, 0, R * 2.2f, end, WHITE); m.light(0, 1, 0, 1.6f * left, ICE, left); }
    }

    /** The small dial at somebody's feet: see-through glass, the clock over it. */
    private static void dial(MagicMesh m, float t, float r, float left, float y, float end) {
        for (int i = 0; i < 3; i++) m.ring(0, Math.max(0.01f, r * (i == 0 ? 0 : i == 1 ? 0.9f : 1)), alpha(i < 2 ? 0xFF5E66E8 : 0xFF6E7CF4, left * (i < 2 ? 0.62f : 0.78f))); plain(m, false, 0, y - 0.02f, 0, 0, 1, 0, 32, EVEN);
        m.sign(SOFT, true, 0, y - 0.01f, 0, 0, 1, 0, r * 1.5f, 0, alpha(BLUE, 0.42f * left)); m.sigil(SIGIL_CLOCK, 0, y, 0, 0, 1, 0, r, 0, 0, clamp(t / 7), end, PEARL, 0);
        for (int o = 0; o < 1; o++) { m.ring(0, r * 0.99f, alpha(ICE, 0.6f * left)); m.ring(0.04f, r * 1.01f, alpha(WHITE, 0.8f * left)); m.ring(0.26f, r * 1.04f, alpha(BLUE, 0.03f)); m.turned(FLAME, true, 0, y, 0, 0, 1, 0, 30, 6, 0.6f, -t * 0.04f, 0, 0, EVEN); }
    }

    /** The fan of light behind a running hand; {@code span} in hours, against its way. */
    private static void trail(MagicMesh m, float r, float at, float span, float y, float on, int argb) {
        axes(0, 1, 0);
        for (int i = 0; i <= 10; i++) { float f = i / 10f, q = (1 - f) * (1 - f); hour(at + span * f); m.node(D[0] * r * 0.1f, y, D[2] * r * 0.1f, 0.5f, 0.5f, alpha(argb, 0.08f * on * q)); m.node(D[0] * r, y, D[2] * r, 0.5f, 0.5f, alpha(argb, 0.7f * on * q)); }
        m.net(SOFT, true, 2);
    }
}
