package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Time Magic, one drawing for every spell, in the look of TimeFlow: pale blue-white glass and clocks, Roman numerals, arrow hands, gold for the hours.
 * Chrono Anastasis keeps TimeFlow's clock and adds to it. Ticks and blocks; no allocation while drawn.
 */
final class TimeSpells extends MagicArt {
    private static final String[] PAGES = {"chrono_stasis", "grigora", "acceleration", "reversal", "stolen_time", "chrono_anastasis", "hourglass_step", "future_sight", "pendulum_ward", "age_breaker",
            "moment_reprise", "hourglass_storm", "stopwatch_strike", "borrowed_second", "frozen_instant", "dial_back", "slow_hour"};
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure WATCH = new PaintFigure("time_watch", KIT), GLASS = new PaintFigure("time_glass", KIT), ARROW = new PaintFigure("time_arrow", KIT), GRAVEL = new PaintFigure("time_gravel", KIT),
            COBBLE = new PaintFigure("time_cobble", KIT), HEART = new PaintFigure("time_heart", KIT);
    private static final PaintFigure[] HOURS = {new PaintFigure("time_hour1", KIT), new PaintFigure("time_hour2", KIT), new PaintFigure("time_hour3", KIT), new PaintFigure("time_hour4", KIT), new PaintFigure("time_hour5", KIT)};
    private static final int WHITE = 0xFFFFFFFF, ICE = 0xFFB4CCFF, BLUE = 0xFF5A82F0, DEEP = 0xFF16205C, INK = 0xFF6478E6, STEEL = 0xFFB4C0EC, GOLD = 0xFFFFD86B, AMBER = 0xFFE09030, BRASS = 0xFF8A5510, CREAM = 0xFFFFF3C0, SAND = 0xFFF0C868, MINT = 0xFFB8FFD0;

    @Override String[] pages() { return PAGES; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 4 -> stolen(m, t, dur, len);
            case 6 -> step(m, t, dur, len);
            case 9 -> shear(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case 1 -> grigora(m, t, dur, r);
            case 2 -> accel(m, t, dur);
            case 3 -> reversal(m, t, dur, r);
            case 5 -> anastasis(m, t, dur, r);
            case 7 -> future(m, t, dur);
            case 8 -> pendulum(m, t, dur, r < 4.5f ? r * 1.43f : r);          // sent at 3.5, the field is 5
            case 10 -> reprise(m, t, dur, r < 4 ? r * 2.73f : r);             // sent at 2.2, allies are healed within 6
            case 11 -> { if (r < 2) strike(m, t, dur, r); else storm(m, t, dur, r); }       // a strike is sent at 1, the storm at 4 or 5
            case 12 -> stopwatch(m, t, dur, r);
            case 13 -> borrowed(m, t, dur);
            case 15 -> dialBack(m, t, dur, r < 4 ? r * 3 : r);                // sent at radius / 3
            case 16 -> slowHour(m, t, dur, r < 4.5f ? r * 1.43f : r);         // sent at 3.5, foes are held within 5
            default -> { return false; }
        }
        return true;
    }

    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case 0 -> stasis(m, t, dur, 0.6f * p);
            case 1 -> held(m, t, dur, 0.6f * p);
            case 14 -> instant(m, t, dur, p / 1.4f);
            default -> { return false; }
        }
        return true;
    }

    // ================================================================ shared pieces
    private static float yawTo(MagicMesh m, float x, float z) { return (float) Math.atan2(m.eye(0) - x, m.eye(2) - z); }

    /** A flat ring on a level plane, soft at both edges. */
    private static void band(MagicMesh m, boolean light, float x, float y, float z, float r, float w, int c) {
        if (r < 0.02f || c >>> 24 < 3) return;
        m.ring(0, Math.max(0.001f, r - w), alpha(c, 0)); m.ring(0, r, c); m.ring(0, r + w, alpha(c, 0));
        TimeFlow.plain(m, light, x, y, z, 0, 1, 0, m.some(36, 14), EVEN);
    }
    /** A flat disc across a direction. */
    private static void disc(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, int middle, int rim) {
        if (r < 0.02f) return;
        m.ring(0, 0.001f, middle); m.ring(0, r * 0.7f, middle); m.ring(0, r, rim);
        TimeFlow.plain(m, false, x, y, z, nx, ny, nz, m.some(32, 12), EVEN);
    }
    /** One four cornered face, a b c d round it; the colour of a b, then of c d. */
    private static void quad(MagicMesh m, int tex, boolean light, float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx, float dy, float dz, int ab, int cd) {
        m.node(ax, ay, az, 0.5f, 0.5f, ab); m.node(bx, by, bz, 0.5f, 0.5f, ab); m.node(dx, dy, dz, 0.5f, 0.5f, cd); m.node(cx, cy, cz, 0.5f, 0.5f, cd); m.net(tex, light, 2);
    }
    /** A straight thin stroke that faces you. */
    private static void line(MagicMesh m, boolean light, float x0, float y0, float z0, float x1, float y1, float z1, float half, int a, int b) {
        m.point(x0, y0, z0, half, a); m.point(x1, y1, z1, half, b); m.ribbon(SOFT, light, 0, 0.5f);
    }
    private static void glint(MagicMesh m, float x, float y, float z, float s, float on) {
        if (on < 0.05f) return;
        m.sprite(SOFT, true, x, y, z, s * 0.6f, 0, alpha(ICE, 0.45f * on)); m.sprite(SPARK, true, x, y, z, s * (0.6f + 0.4f * on), 0, alpha(WHITE, on));
    }

    /** The anime's arrow hand, big and flat on a level plane: ticks, crossbar, barbed head. Lies from r0 to r1 along the angle a (cos = x, sin = z). */
    private static final float[] HA_AT = {0, 0.50f, 0.52f, 0.56f, 0.58f, 0.70f, 0.72f, 1}, HA_W = {0.035f, 0.035f, 0.13f, 0.13f, 0.035f, 0.035f, 0.19f, 0.004f};
    private static void arrowHand(MagicMesh m, float x, float y, float z, float a, float r0, float r1, int edge, int face, float left) {
        float c = cos(a), s = sin(a);
        hand(m, x, y, z, c, 0, s, -s, 0, c, 0, 0.02f, 0, r0, r1, edge, face, left);
    }
    /** The same in any plane: u along it, v across it, n a hair towards whoever looks. */
    private static void hand(MagicMesh m, float x, float y, float z, float ux, float uy, float uz, float vx, float vy, float vz, float nx, float ny, float nz, float r0, float r1, int edge, int face, float left) {
        if (left < 0.04f) return;
        float l = r1 - r0, wide = Math.min(l, 3.4f) * 0.62f;
        for (int pass = -1; pass < 2; pass++) {                                       // the face on both sides of the edge
            int edged = pass == 0 ? 1 : 0;
            for (int i = 0; i < HA_AT.length; i++) {
                float at = r0 + l * HA_AT[i] + (edged == 1 && i == 0 ? -0.06f : edged == 1 && i == 7 ? 0.12f : 0), w = HA_W[i] * wide + edged * 0.07f;
                int col = alpha(edged == 1 ? edge : face, left);
                for (int k = -1; k <= 1; k += 2) m.node(x + ux * at + vx * w * k + nx * pass, y + uy * at + vy * w * k + ny * pass, z + uz * at + vz * w * k + nz * pass, 0.4f, 0.4f, col);
            }
            m.net(MOON, false, 2);
        }
    }
    /** A hand on a dial that looks along n (the eye): {@code turn} from twelve o'clock, clockwise as you see it. */
    private static void dialHand(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float turn, float r0, float r1, int edge, int face, float left) {
        float h = Math.max(0.01f, len(nx, 0, nz)), rx = nz / h, rz = -nx / h, upx = ny * rz, upy = nz * rx - nx * rz, upz = -ny * rx, c = cos(turn), q = sin(turn);
        float ux = upx * c + rx * q, uy = upy * c, uz = upz * c + rz * q, vx = rx * c - upx * q, vy = -upy * q, vz = rz * c - upz * q;
        hand(m, x, y, z, ux, uy, uz, vx, vy, vz, nx * 0.02f, ny * 0.02f, nz * 0.02f, r0, r1, edge, face, left);
    }
    /** The wake a running hand leaves: a level fan from angle a back over {@code span}. */
    private static void wake(MagicMesh m, float x, float y, float z, float a, float span, float r0, float r1, int in, int out, float on) {
        if (on < 0.04f || Math.abs(span) < 0.05f) return;
        int n = m.some(16, 7);
        for (int i = 0; i <= n; i++) {
            float f = i / (float) n, g = a - span * f, q = (1 - f) * on;
            m.node(x + cos(g) * r0, y, z + sin(g) * r0, 0.5f, 0.5f, alpha(in, 0.15f * q)); m.node(x + cos(g) * r1, y, z + sin(g) * r1, 0.5f, 0.5f, alpha(out, q));
        }
        m.net(SOFT, false, 2);
    }

    /** A glass ball round x y z as TimeFlow's: it builds up from the ground and shuts at the top, pale inside, blue along its outline. */
    private static void glass(MagicMesh m, float x, float y, float z, float r, float ground, float close, float clang, float left, int rings, int sides) {
        float foot = (float) Math.acos(clamp((y - ground) / r)), top = Math.max(foot + 0.02f, PI * close);
        if (left < 0.03f || r < 0.05f) return;
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0, n = m.some(rings, 6); i <= n; i++) { float g = Math.min(top, mix(foot, PI, i / (float) n)); m.ring(-cos(g) * r * (1 - 0.012f * pass), Math.max(0.001f, sin(g) * r), pass == 0 ? alpha(0xFF6E9AF0, 0.85f * left) : alpha(0xFFA8C8FF, (0.42f + 0.4f * clang) * left)); }
            TimeFlow.plain(m, pass == 1, x, y, z, 0, 1, 0, m.some(sides, 14), RIM);
        }
        for (int i = 0, n = m.some(rings - 4, 5); i <= n; i++) { float g = Math.min(top, mix(foot, PI, i / (float) n)); m.ring(-cos(g) * r * 0.97f, Math.max(0.001f, sin(g) * r * 0.97f), alpha(0xFF86AEF2, 0.17f * left)); }
        TimeFlow.plain(m, false, x, y, z, 0, 1, 0, m.some(sides * 2 / 3, 12), EVEN);
        if (close < 0.98f) { float q = Math.max(0.02f, sin(top) * r); band(m, true, x, y - cos(top) * r, z, q, 0.06f, alpha(WHITE, 0.9f * left)); }
        float dx = m.eye(0) - x, dz = m.eye(2) - z, h = Math.max(0.01f, len(dx, 0, dz)), lit = left * clamp((close - 0.7f) * 4);
        m.sprite(SOFT, true, x + (dx * 0.75f - dz * -0.4f) / h * r, y + r * 0.45f, z + (dz * 0.75f + dx * -0.4f) / h * r, r * 0.3f, 0, alpha(WHITE, 0.75f * lit));
    }

    /** Square splinters of broken glass flying off a ball or a prism. */
    private static void splinters(MagicMesh m, float x, float y, float z, float r, float e, int many) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, 6); i < n; i++) {
            float ux = way(i, n, 0), uy = way(i, n, 1), uz = way(i, n, 2), d = r * (0.95f + 1.1f * ease(e)), cx = x + ux * d, cy = y + uy * d - e * e * 0.7f, cz = z + uz * d, s = r * (0.14f + 0.12f * rnd(i, 61)) * (1 - 0.5f * e), a = e * 7 + i;
            float c = cos(a) * s, q = sin(a) * s;
            quad(m, SOFT, false, cx - c, cy - q, cz, cx + q, cy - c, cz + c * 0.4f, cx + c, cy + q, cz, cx - q, cy + c, cz - c * 0.4f, alpha(ICE, 0.9f * (1 - e)), alpha(BLUE, 0.75f * (1 - e)));
            if (i % 3 == 0) glint(m, cx, cy, cz, s, 1 - e);
        }
    }

    // ================================================================ Chrono Stasis
    /** One foe: the glass ball and its numeral ribbon as today, before a great dial whose hands whirl and then stop dead as the ball shuts. */
    private static void stasis(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 9) / 9), left = 1 - smooth(out), close = ease(t / 8), clang = t < 8 ? 0 : clamp(1 - (t - 8) / 8), ground = -1;
        if (left > 0.03f) {                                                          // the hours stop on the ground round it
            float q = r * 2.3f * ease(t / 6);
            disc(m, 0, ground + 0.03f, 0, 0, 1, 0, q, alpha(DEEP, 0.1f * left), alpha(INK, 0.6f * left));
            m.sigil(SIGIL_CLOCK, 0, ground + 0.07f, 0, 0, 1, 0, q, 0, 0, clamp(t / 7), 0, alpha(WHITE, left), 0);
            TimeFlow.strip(m, 0, NUMERALS, false, 32, INK, BLUE, 0, ground + 0.45f, 0, 0, 1, 0, q * 1.08f, q * 1.08f, 0, Math.min(t, 8) * 0.25f, Math.max(0.03f, smooth(t / 8)) * left, 0.3f, 40, 0, smooth(left * 4), 0.3f * clang);
        }
        float ex = m.eye(0), ey = m.eye(1), ez = m.eye(2), d = Math.max(0.01f, len(ex, ey, ez)), nx = ex / d, ny = ey / d, nz = ez / d, open = ease(t / 6) * (1 + 0.12f * clang), big = r * 2.3f * open, lift = r * 1.15f;
        float bx = -nx * r * 1.15f, by = -ny * r * 1.15f + lift, bz = -nz * r * 1.15f;
        if (left > 0.03f && big > 0.05f) {                                          // the dial stands behind the ball, whole
            m.ring(0, big * 0.74f, alpha(DEEP, 0)); m.ring(0, big * 0.80f, alpha(DEEP, 0.62f * left)); m.ring(0, big, alpha(INK, 0.75f * left)); m.ring(0, big * 1.05f, alpha(INK, 0)); TimeFlow.plain(m, false, bx, by, bz, nx, ny, nz, m.some(36, 16), EVEN);
            m.sigil(SIGIL_CLOCK, bx + nx * 0.05f, by + ny * 0.05f, bz + nz * 0.05f, nx, ny, nz, big, 0, 0, clamp(t / 6), 0, alpha(WHITE, left), 0);
            float run = Math.max(0, 8 - t), min = -1.05f - run * 0.95f, hor = 1.15f - run * 0.12f;      // whirling, then stopped
            dialHand(m, bx + nx * 0.14f, by + ny * 0.14f, bz + nz * 0.14f, nx, ny, nz, min, 0, big * 1.06f, DEEP, WHITE, left);
            dialHand(m, bx + nx * 0.10f, by + ny * 0.10f, bz + nz * 0.10f, nx, ny, nz, hor, 0, big * 0.80f, DEEP, ICE, left);
        }
        float yaw = (float) Math.atan2(ez, ex) - 0.4f + 0.25f * sin(t * 0.04f), tilt = 0.36f, run = clamp((t - 2) / 8), sweep = Math.max(0.03f, smooth(run) * (1 - smooth(out)));
        for (int part = -1; part <= 1; part += 2) {
            TimeFlow.strip(m, part, NUMERALS, false, 32, INK, BLUE, 0, 0, 0, sin(tilt) * cos(yaw), cos(tilt), sin(tilt) * sin(yaw), r * 1.22f, r * 1.22f, 0, 2.4f + 3 * out + Math.min(t, 8) * 0.22f, sweep, r * 0.13f, 40, t * 0.006f, smooth(left * 4), 0.3f * clang);
            if (part < 0) glass(m, 0, 0, 0, r, ground, close, clang, left, 12, 30);
        }
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float a = 1.2f + i * 2.4f, u = rnd(i, 5) * 1.5f - 0.75f, q = (float) Math.sqrt(1 - u * u), k = r * (0.3f + 0.5f * rnd(i, 6)), w = sin(t * (0.18f + 0.1f * rnd(i, 8)) + i * 1.9f); glint(m, cos(a) * q * k, u * k, sin(a) * q * k, r * (0.22f + 0.12f * rnd(i, 7)), Math.max(clang, w * w * w) * close * left); }
        if (clang > 0) { band(m, true, 0, ground + 0.05f, 0, r * (1.4f + 2.0f * (1 - clang)), 0.35f, alpha(ICE, clang)); m.halo(0, 0, 0, r, r * 1.6f, alpha(ICE, 0.45f * clang)); }
        if (t > dur - 9) splinters(m, 0, 0, 0, r, out, 18);
    }

    // ================================================================ Chrono Stasis Grigora
    /** The circle of the world that is held: a ribbed dome over a clock on the ground, gravel and arrows stopped dead in the air; at the end all of it falls. */
    private static void grigora(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 9) / 9), left = 1 - smooth(out), rise = ease(t / 9), run = Math.max(0, 10 - t), clang = t < 10 ? 0 : clamp(1 - (t - 10) / 8);
        disc(m, 0, 0.03f, 0, 0, 1, 0, r * rise, alpha(DEEP, 0.16f * left), alpha(INK, 0.55f * left));
        m.sigil(SIGIL_CLOCK, 0, 0.07f, 0, 0, 1, 0, r * rise, 0, 0, clamp(t / 8), 0, alpha(WHITE, left), 0);
        TimeFlow.hand(m, false, 0, 0.14f, 0, 0, 1, 0, 9.8f - run * 1.4f, r * 0.8f * rise, STEEL, WHITE, left, 0.2f * clang);
        TimeFlow.hand(m, true, 0, 0.11f, 0, 0, 1, 0, 2.1f - run * 0.2f, r * 0.55f * rise, STEEL, WHITE, left, 0.15f * clang);
        float top = PI / 2 * rise;                                                    // the dome: seen along its edge only, so the eyes inside stay free
        for (int i = 0; i <= 7; i++) { float g = top * i / 7f; m.ring(sin(g) * r, Math.max(0.001f, cos(g) * r), alpha(0xFF7FA8F4, (0.65f + 0.35f * clang) * left)); }
        TimeFlow.plain(m, false, 0, 0, 0, 0, 1, 0, m.some(36, 16), RIM);
        for (int k = 0, ribs = m.some(8, 6); k < ribs; k++) { float a = k * TAU / ribs + 0.2f; for (int i = 0; i <= 10; i++) { float g = top * i / 10f; m.point(cos(g) * cos(a) * r, sin(g) * r, cos(g) * sin(a) * r, 0.075f * (1 - 0.4f * i / 10f), alpha(i % 2 == 0 ? WHITE : ICE, (0.75f + 0.25f * clang) * left)); } m.ribbon(SOFT, false, 0, 0.5f); }
        TimeFlow.strip(m, 0, NUMERALS, false, 32, INK, BLUE, 0, 2.3f, 0, sin(0.24f), cos(0.24f), 0, r * 0.95f, r * 0.95f, 0, 1.0f + Math.min(t, 10) * 0.25f, Math.max(0.03f, smooth(t / 10)) * left, 0.34f, 44, 0, smooth(left * 4), 0.2f * clang);
        float stopped = ease((t - 1) / 9), fall = out * out;                          // everything flies for ten ticks, then does not move at all
        for (int i = 0, n = m.some(13, 6); i < n; i++) {
            float a = i * 2.39996f + 0.5f, d = r * (0.58f + 0.34f * rnd(i, 11)), up = i % 2 == 0 ? 0.35f + 0.6f * rnd(i, 12) : 2.3f + 1.5f * rnd(i, 12), h = up * stopped * (1 - fall) + 0.25f, s = (0.24f + 0.22f * rnd(i, 13)) / 16 * clamp(t / 3) * (1 - smooth((out - 0.6f) / 0.4f));
            if (s < 0.001f) continue;
            PaintFigure.rest();
            (i % 3 == 0 ? COBBLE : GRAVEL).draw(m, cos(a) * d, h, sin(a) * d, s, i * 1.7f + 0.6f * stopped, 0.3f + rnd(i, 14) * stopped, -99, 99, 0.1f, WHITE);
            if (i % 2 == 0) line(m, true, cos(a) * d, h - 0.3f, sin(a) * d, cos(a) * d, h - 0.3f - 0.7f * stopped, sin(a) * d, 0.035f, alpha(ICE, 0.7f * left), alpha(ICE, 0));
        }
        for (int i = 0, n = m.some(8, 4); i < n; i++) {
            float a = i * TAU / 8 + 0.35f, d = mix(r * 1.25f, 3.6f + 1.2f * rnd(i, 21), stopped), h = (i % 2 == 0 ? 0.9f : 2.3f + 0.6f * rnd(i, 22)) * (1 - fall) + 0.1f, s = 1.25f / 24 * (1 - smooth((out - 0.6f) / 0.4f)), cx = cos(a) * d, cz = sin(a) * d;
            if (s < 0.001f) continue;
            PaintFigure.rest();
            ARROW.draw(m, cx, h, cz, s, (float) Math.atan2(-cos(a), -sin(a)), 0.06f + out, -99, 99, 0.1f, WHITE);
            for (int k = 0; k < 2; k++) ripple(m, cx + cos(a) * (0.2f + 0.45f * k), h, cz + sin(a) * (0.2f + 0.45f * k), -cos(a), 0, -sin(a), (0.34f + 0.1f * k) * stopped, 0.5f, alpha(ICE, 0.8f * left));
        }
        if (clang > 0) band(m, true, 0, 0.12f, 0, r * (0.3f + 0.7f * (1 - clang)), 0.45f, alpha(ICE, 0.8f * clang));
    }

    /** One of those it holds (up to sixteen, so it is light): the ball, a level ribbon, and a stopped little dial flat over the head. */
    private static void held(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 9) / 9), left = 1 - smooth(out), close = ease(t / 7), ground = -Math.max(0.3f, (r - 0.25f) / 1.2f);
        TimeFlow.strip(m, -1, NUMERALS, false, 32, INK, BLUE, 0, 0, 0, 0, 1, 0, r * 1.15f, r * 1.15f, 0, t * 0.05f, Math.max(0.03f, close * left), r * 0.11f, 24, 0, left, 0);
        glass(m, 0, 0, 0, r, ground, close, 0, left, 9, 22);
        TimeFlow.strip(m, 1, NUMERALS, false, 32, INK, BLUE, 0, 0, 0, 0, 1, 0, r * 1.15f, r * 1.15f, 0, t * 0.05f, Math.max(0.03f, close * left), r * 0.11f, 24, 0, left, 0);
        float ex = m.eye(0), ez = m.eye(2), h = Math.max(0.01f, len(ex, 0, ez)), nx = ex / h, nz = ez / h, q = r * 0.95f * ease((t - 4) / 5), y = r * 1.25f + q;
        disc(m, 0, y, 0, nx, 0, nz, q * 1.08f, alpha(DEEP, 0.8f * left), alpha(ICE, 0.95f * left));
        if (q > 0.05f) m.sigil(SIGIL_CLOCK, nx * 0.04f, y, nz * 0.04f, nx, 0, nz, q, 0, 0, 1, 0, alpha(WHITE, left), 0);
        dialHand(m, nx * 0.1f, y, nz * 0.1f, nx, 0, nz, -1.05f, 0, q * 1.05f, DEEP, WHITE, left); dialHand(m, nx * 0.08f, y, nz * 0.08f, nx, 0, nz, 1.15f, 0, q * 0.75f, DEEP, ICE, left);
        for (int i = 0; i < 3; i++) glint(m, cos(i * 2.1f + 1) * r * 0.55f, sin(i * 1.3f) * r * 0.4f, sin(i * 2.1f + 1) * r * 0.55f, r * 0.25f, Math.max(0, sin(t * 0.2f + i * 2)) * left);
        if (t > dur - 9) splinters(m, 0, 0, 0, r, out, 8);
    }

    // ================================================================ Time Acceleration
    /** Beside the ribbons on the arms (those are the old look): his own clock races underfoot, the world slides back past him, two fast-forward marks flare at his sides. */
    private static void accel(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 8) / 8), in = ease(t / 5), turn = t * 0.25f + 0.012f * t * t;
        float r = 1.9f * in;
        disc(m, 0, 0.02f, 0, 0, 1, 0, r, alpha(DEEP, 0.05f * left), alpha(INK, 0.65f * left));
        m.sigil(SIGIL_CLOCK, 0, 0.06f, 0, 0, 1, 0, r, turn * 0.15f, 0, clamp(t / 6), 0, alpha(WHITE, left), 0);
        arrowHand(m, 0, 0.12f, 0, turn, 0.35f, r, DEEP, WHITE, left);
        wake(m, 0, 0.1f, 0, turn, Math.min(3.5f, 0.3f + t * 0.2f), 0.5f, r * 0.95f, BLUE, ICE, 0.7f * left);
        for (int s = -1; s <= 1; s += 2) for (int k = 0; k < 3; k++) {                // the two marks: three chevrons each, running forward
            float f = frac(t * 0.09f - k / 3f), on = sin(PI * clamp(f)) * left * in, x = -0.9f + 2.0f * f, y = 1.15f, z = s * (1.45f + 0.1f * k), a = 0.55f, w = 0.5f;
            if (on < 0.05f) continue;
            for (int up = -1; up <= 1; up += 2) {
                line(m, false, x - w, y + up * a, z, x + 0.05f, y, z, 0.2f, alpha(DEEP, on), alpha(DEEP, on));
                line(m, false, x - w + 0.03f, y + up * a, z + s * 0.02f, x + 0.03f, y, z + s * 0.02f, 0.11f, alpha(ICE, on), alpha(WHITE, on));
            }
        }
        for (int i = 0, n = m.some(22, 9); i < n; i++) {                              // the slow world streams past
            float f = frac(t * (0.085f + 0.05f * rnd(i, 3)) + rnd(i, 4)), z = (i % 2 == 0 ? 1 : -1) * (0.6f + 1.5f * rnd(i, 5)), y = 0.15f + 2.0f * rnd(i, 6), x = 2.4f - 5.6f * f, on = sin(PI * f) * left * in;
            line(m, false, x + 1.3f, y, z, x, y, z, 0.045f, alpha(BLUE, 0), alpha(i % 3 == 0 ? GOLD : ICE, on));
        }
        if (t < 12) { band(m, false, 0, 0.1f, 0, 0.7f + 2.8f * ease(t / 12), 0.35f, alpha(ICE, 1 - t / 12)); band(m, true, 0, 0.14f, 0, 0.5f + 2.0f * ease(t / 12), 0.2f, alpha(GOLD, 1 - t / 12)); }
    }

    // ================================================================ Time Reversal
    /** Broken stone flies back up into the three by three by three it came from, a dial running backwards under it. */
    private static void reversal(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 9) / 9), open = ease(t / 5), at = 5 - t * 0.55f;
        disc(m, 0, 0.03f, 0, 0, 1, 0, r * 1.5f * open, alpha(DEEP, 0.2f * left), alpha(INK, 0.7f * left));
        m.sigil(SIGIL_CLOCK, 0, 0.07f, 0, 0, 1, 0, r * 1.5f * open, 0, 0, clamp(t / 6), 0, alpha(WHITE, left), 0);
        TimeFlow.hand(m, false, 0, 0.14f, 0, 0, 1, 0, at, r * 1.2f * open, STEEL, WHITE, left, 0.2f); TimeFlow.hand(m, true, 0, 0.11f, 0, 0, 1, 0, 2 - t * 0.05f, r * 0.8f * open, STEEL, WHITE, left, 0.15f);
        float done = clamp((t - dur * 0.62f) / 6), cube = smooth(t / 8) * left, lit = 0.55f + 0.45f * (1 - clamp(Math.abs(t - dur * 0.65f) / 5)), h = 1.5f, cy = 0.55f;
        for (int a = 0; a < 3; a++) for (int i = -1; i <= 1; i += 2) for (int j = -1; j <= 1; j += 2) {      // the twelve edges of the cube
            float x = a == 0 ? -h : i * h, y = cy + (a == 1 ? -h : (a == 0 ? i : j) * h), z = a == 2 ? -h : j * h;
            line(m, false, x, y, z, x + (a == 0 ? 2 * h * cube : 0), y + (a == 1 ? 2 * h * cube : 0), z + (a == 2 ? 2 * h * cube : 0), 0.085f, alpha(blend(ICE, WHITE, lit), lit * left), alpha(blend(ICE, WHITE, lit), lit * left));
        }
        for (int i = 0, n = m.some(26, 10); i < n; i++) {
            float a = i * 2.39996f, far = 2.6f + 1.6f * rnd(i, 31), start = 1 + 7 * rnd(i, 32), f = smooth((t - start) / (dur * 0.62f - start)), back = 1 - f;
            float tx = (i % 3 - 1) * 0.95f, ty = cy + ((i / 3) % 3 - 1) * 0.95f, tz = ((i / 9) % 3 - 1) * 0.95f, sx = cos(a) * far, sz = sin(a) * far;
            float x = mix(sx, tx, f), y = mix(0.2f, ty, f) + 2.3f * sin(PI * f), z = mix(sz, tz, f), size = (0.5f + 0.14f * rnd(i, 33)) * (1 - 0.55f * done) * clamp(t / 3) * (1 - smooth((t - dur + 10) / 8)) / 16;
            if (size > 0.001f) { PaintFigure.rest(); (i % 4 == 0 ? GRAVEL : COBBLE).draw(m, x, y, z, size, back * (i + 3), back * (2 + rnd(i, 34) * 3), -99, 99, 0.1f, WHITE); }
            float g = Math.max(0, f - 0.16f);
            if (f > 0.02f && f < 0.98f) line(m, false, mix(sx, tx, g), mix(0.2f, ty, g) + 2.3f * sin(PI * g), mix(sz, tz, g), x, y, z, 0.07f, alpha(BLUE, 0), alpha(ICE, 0.85f * left));
            if (done > 0 && done < 1 && i % 3 == 0) glint(m, tx, ty, tz, 0.3f, 1 - done);
        }
        TimeFlow.numerals(m, 0, 0.25f, 0, 0, 1, 0, 2.5f * open, 2.2f * open, 1.9f, t * 0.13f, Math.max(0.03f, smooth((t - 2) / 14)) * 0.95f, 0.14f, 40, 0, smooth(left * 4), 0);
        if (done > 0) m.halo(0, cy, 0, 1.6f, 2.4f, alpha(ICE, 0.35f * done * left));
        float ex = m.eye(0), ez = m.eye(2), d = Math.max(0.01f, len(ex, 0, ez)), nx = ex / d, nz = ez / d, q = 1.5f * ease(t / 8), up = 4.3f;
        if (q > 0.1f) {                                                               // over the cube: the clock that runs the wrong way
            disc(m, 0, up, 0, nx, 0, nz, q * 1.1f, alpha(DEEP, 0.75f * left), alpha(ICE, left));
            m.sigil(SIGIL_CLOCK, nx * 0.04f, up, nz * 0.04f, nx, 0, nz, q, -t * 0.08f, 0, 1, 0, alpha(WHITE, left), 0);
            dialHand(m, nx * 0.1f, up, nz * 0.1f, nx, 0, nz, -t * 0.55f, 0, q * 1.05f, DEEP, WHITE, left); dialHand(m, nx * 0.08f, up, nz * 0.08f, nx, 0, nz, 2 - t * 0.05f, 0, q * 0.7f, DEEP, GOLD, left);
        }
    }

    // ================================================================ Stolen Time
    /** A great clock hand swept across the front as a blade; the moment it cuts off streams back into the caster. */
    private static void stolen(MagicMesh m, float t, float dur, float len) {
        float left = 1 - smooth((t - dur + 3) / 3), swing = ease(t / (dur * 0.6f)), a = mix(-1.35f, 1.2f, swing), px = 0.15f, py = -0.55f, reach = len * 0.98f, span = Math.min(2.3f, a + 1.35f) * (1 - 0.5f * clamp((t - dur * 0.6f) / (dur * 0.4f)));
        float tilt = 0.5f, ct = cos(tilt), st = sin(tilt);                            // the plane of the cut leans: its right end high
        for (int pass = 0; pass < 3; pass++) {                                        // the wake: blue body, pale inner, white edge
            int n = m.some(16, 8);
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n, g = a - span * f, c = cos(g), s = sin(g), q = (1 - f) * left, r0 = pass == 0 ? reach * 0.42f : pass == 1 ? reach * 0.78f : reach * 0.99f, r1 = pass == 2 ? reach * 1.1f : reach;
                m.node(px + c * r0, py + s * r0 * st, s * r0 * ct, 0.5f, 0.5f, alpha(pass == 2 ? ICE : INK, (pass == 0 ? 0.2f : pass == 1 ? 0.6f : 1) * q));
                m.node(px + c * r1, py + s * r1 * st, s * r1 * ct, 0.5f, 0.5f, alpha(pass == 0 ? ICE : WHITE, q));
            }
            m.net(SOFT, false, 2);
        }
        for (int pass = 0; pass < 2; pass++) {                                        // the edge has a body, so it reads from behind as well
            int n = m.some(16, 8);
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n, g = a - span * f, r = reach * (pass == 0 ? 0.97f : 1.0f), x = px + cos(g) * r, y = py + sin(g) * r * st, z = sin(g) * r * ct, high = (pass == 0 ? 0.6f : 0.14f) * (1 - f);
                m.node(x, y + high, z, 0.5f, 0.5f, alpha(pass == 0 ? ICE : WHITE, (1 - f) * left)); m.node(x, y - high, z, 0.5f, 0.5f, alpha(pass == 0 ? INK : WHITE, (1 - f) * left));
            }
            m.net(SOFT, false, 2);
        }
        float c = cos(a), s = sin(a);
        hand(m, px, py, 0, c, s * st, s * ct, -s, c * st, c * ct, -0.01f, ct * 0.03f, -st * 0.03f, 0.5f, reach * 1.12f, INK, WHITE, left);
        for (int i = 0, n = m.some(16, 8); i <= n; i++) {                             // the hours it cuts through
            float f = i / (float) n, g = a - span * f, k = cos(g), q = sin(g), u = f * span * 0.5f;
            m.node(px + k * reach * 0.82f, py + q * reach * 0.82f * st + 0.04f, q * reach * 0.82f * ct, u, 0, alpha(INK, (1 - f) * left)); m.node(px + k * reach * 0.96f, py + q * reach * 0.96f * st + 0.04f, q * reach * 0.96f * ct, u, 1, alpha(INK, (1 - f) * left));
        }
        m.net(NUMERALS, false, 2);
        for (int i = 0, n = m.some(12, 6); i < n; i++) {                              // the stolen seconds come home
            float g = mix(-1.0f, 1.0f, (i + 0.5f) / n), at = 1.5f + 4 * ((i + 0.5f) / n), f = smooth((t - at) / (dur - at)), r = reach * (0.55f + 0.45f * rnd(i, 51));
            if (t < at || f >= 0.97f) continue;
            float sx = px + cos(g) * r, sy = py + sin(g) * r * st, sz = sin(g) * r * ct, up = 0.6f + 0.7f * rnd(i, 52), h = Math.max(0, f - 0.22f);
            float x = mix(sx, 0.7f, f), y = mix(sy, -0.5f, f) + sin(PI * f) * up, z = mix(sz, 0, f);
            line(m, false, mix(sx, 0.7f, h), mix(sy, -0.5f, h) + sin(PI * h) * up, mix(sz, 0, h), x, y, z, 0.08f, alpha(AMBER, 0), alpha(GOLD, left));
            glint(m, x, y, z, 0.28f, left);
        }
    }

    // ================================================================ Chrono Anastasis
    /** TimeFlow's clock and rain of swords as they are, and more: a second ribbon that winds back round the face, and broken stone that climbs back into the ground. */
    private static void anastasis(MagicMesh m, float t, float dur, float r) {
        float high = r * 0.5f + 6, left = 1 - smooth((t - dur + 15) / 15), open = ease(t / 20);
        TimeFlow.clock(m, t, dur, r, high);
        TimeFlow.strip(m, 0, NUMERALS, false, 32, INK, BLUE, 0, high - 0.5f, 0, 0, 1, 0, r * 1.1f * open, r * 1.1f * open, 0, t * 0.035f, Math.max(0.03f, smooth((t - 6) / 24)) * left, 0.55f, 36, t * 0.01f, smooth(left * 4), 0);
        for (int i = 0, n = m.some(Math.min(20, Math.round(r * 2.2f)), 8); i < n; i++) {
            float a = i * 2.39996f, d = r * (0.3f + 0.65f * (float) Math.sqrt((i + 0.5f) / n)), at = 12 + 40 * rnd(i, 71), f = smooth((t - at) / 22), back = 1 - f, size = (0.7f + 0.35f * rnd(i, 72)) * clamp((t - 4) / 6) * left / 16;
            if (size < 0.002f) continue;
            float x = cos(a) * d, z = sin(a) * d, y = back > 0.999f ? 0.25f : 0.05f + 3.2f * sin(PI * f) - 0.5f * f;
            PaintFigure.rest(); (i % 3 == 0 ? GRAVEL : COBBLE).draw(m, x, y, z, size, back * i, back * (0.7f + rnd(i, 73)), -99, 99, 0.1f, WHITE);
            if (f > 0.03f && f < 0.97f) line(m, false, x, y - 1.6f * (f < 0.5f ? 1 : -1), z, x, y, z, 0.12f, alpha(BLUE, 0), alpha(ICE, 0.8f * left));
            if (f >= 0.97f) band(m, false, x, 0.05f, z, 0.75f, 0.14f, alpha(GOLD, left * (1 - clamp((t - at - 22) / 12))));
        }
    }

    // ================================================================ Hourglass Step
    /** An hourglass frame with its two bulbs and the sand in them, standing with its middle at x y z; {@code s} blocks a pixel, {@code drain} how much sand has run down, turned over by {@code tip}. */
    private static void hourglass(MagicMesh m, float x, float y, float z, float s, float tip, float spin, float drain, float left) {
        if (s < 0.002f || left < 0.04f) return;
        float c = cos(tip), q = sin(tip);
        for (int up = -1; up <= 1; up += 2) {
            float full = up > 0 ? 1 - drain : drain, high = 15 * s * full;            // sand: a cone in the bulb
            if (full > 0.04f && Math.abs(q) < 0.6f) {
                float base = up > 0 ? 1.5f * s : -16 * s;
                m.ring(base * c, (up > 0 ? 1.5f : 9) * s, alpha(AMBER, left)); m.ring((base + high * 0.7f) * c, (up > 0 ? 4 + 4 * full : 6) * s, alpha(SAND, left)); m.ring((base + high) * c, up > 0 ? (3 + 5 * full) * s : 0.001f, alpha(CREAM, left));
                TimeFlow.plain(m, false, x, y, z, 0, 1, 0, m.some(14, 8), EVEN);
            }
            m.ring(up * 1 * s, 1.8f * s, alpha(WHITE, 0.8f * left)); m.ring(up * 5 * s, 7 * s, alpha(ICE, 0.45f * left)); m.ring(up * 10 * s, 9.5f * s, alpha(ICE, 0.35f * left)); m.ring(up * 17 * s, 8 * s, alpha(WHITE, 0.6f * left));
            TimeFlow.plain(m, false, x, y, z, 0, c, q, m.some(16, 9), RIM);
        }
        PaintFigure.rest(); GLASS.draw(m, x, y, z, s, spin, tip, -99, 99, 0.1f, WHITE);
    }

    /** He folds the paces away: an hourglass turns over where he stood, its sand runs ahead of him, and he steps out of a standing clock. */
    private static void step(MagicMesh m, float t, float dur, float len) {
        float left = 1 - smooth((t - dur + 5) / 5), turn = smooth(t / 6), gone = 1 - smooth((t - 9) / 6);
        hourglass(m, 0, 0.25f, 0, 0.052f * gone * ease((t + 1) / 3), PI * (1 - turn), 0.5f + t * 0.1f, turn * clamp(t / 10), gone);
        float head = ease((t - 2) / 8) * len, tail = smooth((t - 6) / 10) * len;
        for (int k = 0; k < 3; k++) {                                                 // the sand runs the way he went
            float side = k == 0 ? 0 : k == 1 ? 1 : -1;
            for (int i = 0; i <= 16; i++) { float x = mix(tail, head, i / 16f), f = x / len, w = sin(PI * f); m.point(x, -0.35f + 0.5f * w + 0.25f * sin(f * 9 + k * 2 + t * 0.5f), side * w * 1.15f + 0.12f * sin(f * 13 + t), (k == 0 ? 0.30f : 0.10f) * (0.3f + 0.7f * i / 16f), alpha(k == 0 ? SAND : CREAM, left)); }
            if (head - tail > 0.2f) m.ribbon(k == 0 ? STREAK : SOFT, false, 1.5f, -t * 0.12f); else m.ribbon(SOFT, false, 0, 0);
        }
        for (int i = 0, n = m.some(22, 8); i < n; i++) { float f = rnd(i, 81), x = f * len, born = 2 + 8 * f, age = t - born; if (age < 0 || age > 9) continue; float a = i * 2.4f, d = 0.3f + age * 0.09f; m.sprite(SOFT, false, x, -0.1f + sin(a) * d - age * age * 0.008f, cos(a) * d, 0.08f * (1 - age / 9), 0, alpha(i % 2 == 0 ? GOLD : AMBER, left)); }
        float door = Math.max(0.6f, len - 1.7f);
        float open = ease((t - 5) / 5), q = 1.55f * open * (1 - 0.15f * smooth((t - 14) / 4));                  // the clock he steps out of
        if (q > 0.05f) {
            m.ring(0, q * 0.72f, alpha(DEEP, 0)); m.ring(0, q * 0.78f, alpha(DEEP, 0.6f * left)); m.ring(0, q, alpha(INK, 0.8f * left)); m.ring(0, q * 1.08f, alpha(INK, 0)); TimeFlow.plain(m, false, door, 0.25f, 0, 1, 0, 0, m.some(32, 14), EVEN);
            m.sigil(SIGIL_CLOCK, door - 0.05f, 0.25f, 0, -1, 0, 0, q, t * 0.02f, 0, clamp((t - 5) / 5), 0, alpha(WHITE, left), 0);
            hoop(m, door, 0.25f, 0, 1, 0, 0, q * 1.04f, 0.07f, 0.07f, 0, 20, BRASS, CREAM, left);
            TimeFlow.hand(m, false, door - 0.12f, 0.25f, 0, -1, 0, 0, 12 - t * 0.6f, q * 0.75f, STEEL, WHITE, left, 0);
        }
        float land = clamp((t - 8) / 8);
        if (t > 8) { band(m, false, len, -0.95f, 0, 0.4f + 1.8f * ease(land), 0.2f, alpha(GOLD, left * (1 - land))); glint(m, door, 0.25f, 0, 0.9f, 1 - land); }
        if (t < 6) ripple(m, 0, 0.25f, 0, 1, 0, 0, 2.0f, t / 6, alpha(CREAM, 1));
    }

    // ================================================================ Borrowed Future
    /** A see-through player of blocks, as he will be a moment from now; {@code walk} swings its limbs. It faces +x. */
    private static void ghost(MagicMesh m, float x, float z, float walk, float on) {
        if (on < 0.04f) return;
        cube(m, x, 1.75f, z, 0.25f, 0.25f, 0.25f, 0, on);
        cube(m, x, 1.125f, z, 0.125f, 0.375f, 0.25f, 0, on);
        for (int s = -1; s <= 1; s += 2) {
            float swing = sin(walk) * 0.55f * s;
            cube(m, x + sin(swing) * 0.375f, 1.45f - cos(swing) * 0.325f, z + s * 0.375f, 0.12f, 0.36f, 0.12f, swing, on);
            cube(m, x + sin(-swing) * 0.375f, 0.75f - cos(swing) * 0.375f, z + s * 0.13f, 0.12f, 0.37f, 0.12f, -swing, on);
        }
        quad(m, SOFT, true, x + 0.26f, 1.83f, z - 0.17f, x + 0.26f, 1.83f, z - 0.06f, x + 0.26f, 1.74f, z - 0.06f, x + 0.26f, 1.74f, z - 0.17f, alpha(WHITE, on), alpha(WHITE, on));
        quad(m, SOFT, true, x + 0.26f, 1.83f, z + 0.06f, x + 0.26f, 1.83f, z + 0.17f, x + 0.26f, 1.74f, z + 0.17f, x + 0.26f, 1.74f, z + 0.06f, alpha(WHITE, on), alpha(WHITE, on));
    }
    /** A see-through box with bright upright edges; turned by {@code a} in the x y plane. */
    private static void cube(MagicMesh m, float x, float y, float z, float w, float h, float d, float a, float on) {
        float ux = cos(a) * w, uy = sin(a) * w, vx = -sin(a) * h, vy = cos(a) * h;
        int top = alpha(0xFF9CC0FF, on), low = alpha(0xFF3450C8, 0.92f * on);
        float side = m.eye(2) > z ? d : -d, end = m.eye(0) > x ? 1 : -1;
        quad(m, SOFT, false, x - ux + vx, y - uy + vy, z + side, x + ux + vx, y + uy + vy, z + side, x + ux - vx, y + uy - vy, z + side, x - ux - vx, y - uy - vy, z + side, top, low);
        quad(m, SOFT, false, x + end * ux + vx, y + end * uy + vy, z - d, x + end * ux + vx, y + end * uy + vy, z + d, x + end * ux - vx, y + end * uy - vy, z + d, x + end * ux - vx, y + end * uy - vy, z - d, alpha(0xFF7EA0F4, 0.95f * on), alpha(DEEP, 0.9f * on));
        quad(m, SOFT, false, x - ux + vx, y - uy + vy, z - d, x + ux + vx, y + uy + vy, z - d, x + ux + vx, y + uy + vy, z + d, x - ux + vx, y - uy + vy, z + d, top, top);
        for (int k = 0; k < 4; k++) { float i = k % 2 == 0 ? 1 : -1, j = k < 2 ? 1 : -1; line(m, false, x + i * ux + vx, y + i * uy + vy, z + j * d, x + i * ux - vx, y + i * uy - vy, z + j * d, 0.034f, alpha(WHITE, on), alpha(WHITE, on)); }
        for (int j = -1; j <= 1; j += 2) line(m, false, x - ux + vx, y - uy + vy, z + j * d, x + ux + vx, y + uy + vy, z + j * d, 0.034f, alpha(WHITE, on), alpha(WHITE, on));
    }
    /** The next seconds, seen: selves to both sides that walk ahead of him, footprints where he will tread, a little racing dial over his head. */
    private static void future(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 12) / 12), in = smooth(t / 5), q = t % 34;
        for (int k = 0, n = m.some(3, 2); k < n; k++) for (int s = -1; s <= 1; s += 2) {
            float born = k * 4, f = ease((q - born) / 12), on = span(q, born, born + 3, born + 18, born + 30) * left * (1 - 0.2f * k);
            ghost(m, 0.6f + (0.9f + 1.0f * k) * f, s * (1.35f + (0.75f + 0.35f * k) * f), t * 0.45f + k * 1.6f, on);
        }
        for (int i = 0, n = m.some(10, 5); i < n; i++) {
            float x = 0.55f + i * 0.45f, z = i % 2 == 0 ? 0.2f : -0.2f, on = (0.25f + 0.75f * clamp(1 - Math.abs(frac(t * 0.045f) * 12 - i) / 2.5f)) * left * in;
            quad(m, SOFT, false, x - 0.15f, 0.04f, z - 0.11f, x + 0.19f, 0.04f, z - 0.11f, x + 0.19f, 0.04f, z + 0.11f, x - 0.15f, 0.04f, z + 0.11f, alpha(ICE, on), alpha(WHITE, on));
        }
        float y = 2.75f, r = 1.15f * ease(t / 8);
        m.sigil(SIGIL_CLOCK, 0, y, 0, 0, 1, 0, r, t * 0.03f, 0, clamp(t / 8), 0, alpha(WHITE, left), 0);
        band(m, false, 0, y, 0, r * 0.95f, 0.11f, alpha(INK, 0.8f * left));
        TimeFlow.hand(m, false, 0, y + 0.04f, 0, 0, 1, 0, t * 0.5f, r * 0.9f, STEEL, WHITE, left, 0);
        TimeFlow.numerals(m, 0, y, 0, sin(0.3f), cos(0.3f), 0, r * 1.45f, r * 1.45f, 0, t * 0.09f, Math.max(0.03f, in) * left, 0.09f, 30, 0, smooth(left * 4), 0);
        if (t < 12) { band(m, false, 0, 0.1f, 0, 0.6f + 3.2f * ease(t / 12), 0.45f, alpha(ICE, 1 - t / 12)); m.ring(0, 1.2f, alpha(ICE, 0.7f * (1 - t / 12))); m.ring(3.4f, 0.7f, alpha(BLUE, 0)); TimeFlow.plain(m, false, 0, 0, 0, 0, 1, 0, m.some(24, 10), RIM); }
    }

    // ================================================================ Pendulum Ward
    /** Two great pendulums of brass swing to either side of him, their faces clocks; everything inside the ring is drawn down. */
    private static void pendulum(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 10) / 10), open = ease(t / 10), py = 6.2f * (0.7f + 0.3f * open), l = 4.9f * open;
        disc(m, 0, 0.02f, 0, 0, 1, 0, r * open, alpha(DEEP, 0.04f * left), alpha(INK, 0.5f * left));
        band(m, false, 0, 0.06f, 0, r * open, 0.12f, alpha(WHITE, left)); band(m, false, 0, 0.05f, 0, r * 0.86f * open, 0.07f, alpha(ICE, left));
        for (int i = 0; i < 12; i++) { float a = i * PI / 6; line(m, false, cos(a) * r * 0.86f * open, 0.07f, sin(a) * r * 0.86f * open, cos(a) * r * open, 0.07f, sin(a) * r * open, 0.09f, alpha(WHITE, left), alpha(ICE, left)); }
        float wide = r * 0.74f;
        for (int i = 0; i <= 14; i++) { float f = i / 14f; m.point(0, py + 0.9f * sin(PI * f), mix(-wide, wide, f), 0.13f, alpha(GOLD, left)); } m.ribbon(SOFT, false, 0, 0.5f);
        m.sigil(SIGIL_CLOCK, 0, py + 0.95f, 0, 0, -1, 0, 1.5f * open, t * 0.02f, 0, clamp(t / 8), 0, alpha(WHITE, left), 0);
        disc(m, 0, py + 0.99f, 0, 0, -1, 0, 1.55f * open, alpha(DEEP, 0.6f * left), alpha(ICE, 0.9f * left));
        for (int s = -1; s <= 1; s += 2) {
            float swing = t * 0.155f + (s > 0 ? PI : 0), a = 0.82f * sin(swing), z = s * wide, x = sin(a) * l, y = py - cos(a) * l;
            line(m, false, 0, py, z, x, y, z, 0.085f, alpha(BRASS, left), alpha(GOLD, left)); line(m, true, 0, py, z, x, y, z, 0.03f, alpha(CREAM, left), alpha(CREAM, left));
            profile(CREAM); turn(-0.16f, 0.001f, BRASS, GOLD); turn(-0.16f, 0.92f, BRASS, GOLD); turn(-0.08f, 1.14f, BRASS, CREAM); turn(0.08f, 1.14f, BRASS, CREAM); turn(0.16f, 0.92f, BRASS, GOLD); turn(0.16f, 0.001f, BRASS, GOLD);
            lathe(m, x, y, z, 0, 0, 1, 18, 0, left);
            for (int face = -1; face <= 1; face += 2) {
                disc(m, x, y, z + face * 0.18f, 0, 0, face, 0.86f, alpha(DEEP, left), alpha(INK, left));
                m.sigil(SIGIL_CLOCK, x, y, z + face * 0.20f, 0, 0, face, 0.88f, 0, 0, 1, 0, alpha(WHITE, left), 0);
                TimeFlow.hand(m, false, x, y, z + face * 0.22f, 0, 0, face, t * 0.25f * face, 0.75f, STEEL, WHITE, left, 0);
            }
            hoop(m, 0, py, z, 0, 0, 1, 0.2f, 0.07f, 0.07f, 0, 10, BRASS, CREAM, left);
            float speed = cos(swing);                                                 // the arc it has just cut
            for (int i = 0; i <= 12; i++) { float f = i / 12f, b = 0.82f * sin(swing - 0.11f * i); m.point(sin(b) * l, py - cos(b) * l, z, 0.5f * (1 - f) * Math.abs(speed) + 0.02f, alpha(blend(WHITE, BLUE, f), 0.75f * (1 - f) * left)); } m.ribbon(SOFT, false, 0, 0.5f);
        }
        for (int i = 0, n = m.some(26, 9); i < n; i++) { float a = i * 2.39996f, d = r * (0.45f + 0.5f * rnd(i, 91)), f = frac(t * 0.05f + rnd(i, 92)), y = 3.4f * (1 - f * f); line(m, false, cos(a) * d, y + 0.7f, sin(a) * d, cos(a) * d, y, sin(a) * d, 0.035f, alpha(BLUE, 0), alpha(ICE, left * open * (1 - smooth((f - 0.85f) / 0.15f)))); }
        for (int k = 0; k < 2; k++) { float f = frac(t / 40 + k * 0.5f); band(m, false, 0, 0.09f, 0, r * (1 - 0.7f * f), 0.14f, alpha(ICE, 0.8f * left * open * (1 - f))); }
    }

    // ================================================================ Age Breaker
    /** The time-shear: a clock broken in two, its halves slid past each other, racing ahead; the ground it crosses cracks and crumbles to old sand. */
    private static void shear(MagicMesh m, float t, float dur, float len) {
        float left = 1 - smooth((t - dur + 9) / 9), go = clamp(t / 9), front = mix(2.2f, len, 1 - (1 - go) * (1 - go)), grow = 0.65f + 0.35f * ease(t / 4), ground = -1.55f, cut = 0.62f;
        float fly = 1 - smooth((t - 13) / 7), rad = 3.0f * grow, narrow = 0.82f;
        if (fly > 0.03f) {
            int n = m.some(18, 9);
            for (int half = 0; half < 2; half++) {                                    // the clock across the way, its halves slid past each other
                float s = half == 0 ? 1 : -1, oz = sin(cut) * s * 0.42f, oy = s * 0.3f, ox = half == 0 ? 0 : -0.5f;
                for (int pass = 0; pass < 3; pass++) {
                    float r0 = pass == 0 ? rad * 0.55f : pass == 1 ? rad * 0.96f : rad * 0.55f, r1 = pass == 0 ? rad : pass == 1 ? rad * 1.12f : rad * 0.63f;
                    for (int i = 0; i <= n; i++) {
                        float a = cut + (half == 0 ? 0 : PI) + PI * i / n, c = cos(a), q = sin(a), bow = front - 0.8f * q * q + ox - pass * 0.03f;
                        m.node(bow, oy + q * r0, oz + c * r0 * narrow, 0.5f, 0.5f, alpha(pass == 0 ? DEEP : WHITE, fly * (pass == 0 ? 0.88f : 1))); m.node(bow, oy + q * r1, oz + c * r1 * narrow, 0.5f, 0.5f, alpha(pass == 0 ? INK : ICE, fly));
                    }
                    m.net(SOFT, false, 2);
                }
                for (int i = 0; i < 6; i++) {                                         // the hours on that half
                    float a = cut + (half == 0 ? 0 : PI) + PI * (i + 0.5f) / 6, c = cos(a), q = sin(a), bow = front - 0.8f * q * q + ox - 0.1f;
                    line(m, false, bow, oy + q * rad * 0.68f, oz + c * rad * 0.68f * narrow, bow, oy + q * rad * 0.92f, oz + c * rad * 0.92f * narrow, i % 2 == 0 ? 0.15f : 0.09f, alpha(WHITE, fly), alpha(WHITE, fly));
                }
                float a = half == 0 ? 2.0f : 5.3f;
                hand(m, front + ox - 0.12f, oy, oz, -0.12f, sin(a), cos(a), 0, cos(a), -sin(a), -0.02f, 0, 0, 0, rad * 0.95f, DEEP, WHITE, fly);
            }
            for (int pass = 0; pass < 3; pass++) {                                    // the blade of the shear, upright along the way: a great crescent from the side
                int k = m.some(20, 10);
                for (int i = 0; i <= k; i++) {
                    float f = i / (float) k, a = mix(-1.25f, 1.25f, f), thick = sin(PI * f), y = sin(a) * rad * 1.15f + 0.15f, x = front + 0.8f - 3.2f * (1 - cos(a));
                    float in = pass == 0 ? 2.6f * thick : pass == 1 ? 1.4f * thick : 0.4f * thick, outw = pass == 2 ? 0.2f * thick : 0;
                    m.node(x + outw, y, 0.02f * pass, 0.5f, 0.5f, alpha(pass == 2 ? WHITE : pass == 1 ? ICE : BLUE, fly * (pass == 0 ? 0.8f : 1))); m.node(x - in, y, 0.02f * pass, 0.5f, 0.5f, alpha(pass == 0 ? DEEP : pass == 1 ? BLUE : ICE, fly * (pass == 0 ? 0.15f : 0.85f)));
                }
                m.net(SOFT, false, 2);
            }
            line(m, false, front, -sin(cut) * rad * 1.3f, -cos(cut) * rad * 1.3f, front, sin(cut) * rad * 1.3f, cos(cut) * rad * 1.3f, 0.17f, alpha(WHITE, fly), alpha(WHITE, fly));
            line(m, true, front, -sin(cut) * rad * 1.45f, -cos(cut) * rad * 1.45f, front, sin(cut) * rad * 1.45f, cos(cut) * rad * 1.45f, 0.4f, alpha(ICE, 0.5f * fly), alpha(ICE, 0.5f * fly));
        }
        for (int s = -1; s <= 1; s += 2) {                                            // the two walls of the rent it leaves
            for (int i = 0; i <= 14; i++) {
                float f = i / 14f, x = mix(1.8f, front - 0.8f, f), jag = 0.25f * sin(x * 3.1f + s), high = (0.9f + 2.3f * f) * (0.75f + 0.25f * sin(x * 5.3f)) * (1 - 0.7f * smooth((t - 10) / 12));
                m.node(x, ground + 0.03f, s * (1.25f + jag * 0.3f), 0.5f, 0.5f, alpha(DEEP, 0.95f * left * smooth(f * 3))); m.node(x - 0.2f, ground + high, s * (1.25f + jag), 0.5f, 0.5f, alpha(BLUE, 0.7f * left * f));
            }
            m.net(SOFT, false, 2);
            for (int i = 0; i <= 14; i++) { float f = i / 14f, x = mix(1.8f, front - 0.8f, f), jag = 0.25f * sin(x * 3.1f + s), high = (0.9f + 2.3f * f) * (0.75f + 0.25f * sin(x * 5.3f)) * (1 - 0.7f * smooth((t - 10) / 12)); m.point(x - 0.2f, ground + high, s * (1.25f + jag), 0.09f, alpha(WHITE, left * f)); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        for (int i = 0; i <= 20; i++) { float x = mix(1.6f, Math.max(1.7f, front - 0.4f), i / 20f); m.point(x, ground + 0.05f, (rnd(i, 95) - 0.5f) * 1.0f, 0.34f * sin(PI * (0.05f + 0.9f * i / 20f)), alpha(0xFF241C3C, left)); } m.blade(SOFT, false, 0, 0.5f, 0, 0, 1);
        for (int i = 0, n = m.some(40, 14); i < n; i++) {                             // what it passed grows old and falls
            float x = 2 + (len - 2) * rnd(i, 96), born = 9 * (x - 2.2f) / Math.max(1, len - 2.2f) * 0.7f, age = t - born; if (age < 0) continue;
            float z = (rnd(i, 97) - 0.5f) * 2.8f, y = Math.max(ground + 0.1f, 1.8f * (rnd(i, 98) - 0.35f) - 0.014f * age * age), s = (0.09f + 0.09f * rnd(i, 99)) * left;
            m.sprite(SOFT, false, x, y, z, s, 0, alpha(i % 3 == 0 ? ICE : i % 3 == 1 ? SAND : 0xFFA89070, left));
        }
        for (int i = 0, n = m.some(3, 2); i < n; i++) { float x = mix(3.2f, len - 2, i / 2f), born = 9 * (x - 2.2f) / Math.max(1, len - 2.2f) * 0.7f, a = clamp((t - born) / 4); if (a > 0) TimeFlow.numerals(m, x, ground + 0.2f, (i - 1) * 0.35f, sin(0.2f * (i - 1)), 1, 0, 1.15f * ease(a), 1.15f * ease(a), 0, i * 2.1f - t * 0.05f, 0.6f, 0.18f, 30, 0, left, 0); }
        if (t < 6) ripple(m, 2.3f, 0, 0, 1, 0, 0, 2.4f, t / 6, alpha(WHITE, 1));
    }

    // ================================================================ Moment Reprise
    /** A clock opens like a flower under the party and closes again as their moment is given back: petals, a ring of hours out and in, hearts rising. */
    private static void reprise(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 9) / 9), open = ease(t / 14), fold = smooth((t - dur * 0.58f) / (dur * 0.34f));
        float reach = r * open * (1 - 0.6f * fold);
        for (int i = 0; i < 12; i++) {
            float a = i * PI / 6 + 0.25f * fold - 0.25f * (1 - open), c = cos(a), s = sin(a), big = i % 2 == 0 ? 1 : 0.74f, r0 = 0.9f, r1 = Math.max(1f, reach * big), w = 0.55f * big * (0.4f + 0.6f * open);
            for (int pass = 0; pass < 2; pass++) {
                for (int k = 0; k <= 6; k++) {
                    float f = k / 6f, d = mix(r0, r1, f), q = sin(PI * Math.min(0.97f, f * 0.9f + 0.05f)) * w * (pass == 0 ? 1 : 0.55f), y = 0.05f + pass * 0.02f + f * f * (1.1f + 1.3f * fold);
                    int col = alpha(pass == 0 ? i % 2 == 0 ? INK : BLUE : i % 2 == 0 ? blend(GOLD, CREAM, f) : blend(ICE, WHITE, f), left * (pass == 0 ? 0.8f : 0.8f));
                    m.node(c * d - s * q, y, s * d + c * q, 0.5f, 0.5f, col); m.node(c * d + s * q, y, s * d - c * q, 0.5f, 0.5f, col);
                }
                m.net(SOFT, false, 2);
            }
        }
        float ring = r * ease(t / 16) * (1 - 0.75f * fold);
        TimeFlow.numerals(m, 0, 0.55f, 0, 0, 1, 0, ring, ring, 0, t < dur * 0.58f ? t * 0.02f : dur * 0.0116f - (t - dur * 0.58f) * 0.12f, Math.max(0.03f, smooth(t / 12)) * left, 0.32f, 44, 0, smooth(left * 4), 0);
        for (int i = 0, n = m.some(9, 4); i < n; i++) {
            float a = i * 2.39996f + 1, d = 1.8f + 1.5f * rnd(i, 101), born = 4 + 14 * rnd(i, 102), f = clamp((t - born) / 26), x = cos(a) * d, z = sin(a) * d, y = 0.7f + 2.6f * ease(f), s = 0.026f * ease((t - born) / 5) * (1 + 0.1f * sin(t * 0.5f + i)) * left;
            if (s < 0.002f || t < born) continue;
            PaintFigure.rest(); HEART.draw(m, x, y, z, s, yawTo(m, x, z), 0, -99, 99, 0.1f, WHITE);
            line(m, false, x, y - 1.1f, z, x, y - 0.35f, z, 0.14f, alpha(MINT, 0), alpha(MINT, 0.85f * left));
        }
        float high = 4.4f, q = 2.3f * ease(t / 10);                                   // the clock that opens over them, running back
        disc(m, 0, high + 0.04f, 0, 0, -1, 0, q, alpha(DEEP, 0.45f * left), alpha(GOLD, 0.75f * left));
        m.sigil(SIGIL_CLOCK, 0, high, 0, 0, -1, 0, q, -t * 0.1f, 0, clamp(t / 10), 0, alpha(CREAM, left), 0);
        TimeFlow.hand(m, false, 0, high - 0.08f, 0, 0, -1, 0, -t * 0.4f, q * 0.9f, STEEL, WHITE, left, 0);
        hoop(m, 0, high, 0, 0, 1, 0, q * 1.05f, 0.1f, 0.1f, 0, 28, BRASS, CREAM, left);
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float a = i * TAU / n + t * 0.02f, x = cos(a) * q, z = sin(a) * q, len = high * ease((t - 4 - i % 4) / 9); line(m, false, x, high, z, x, high - len, z, 0.13f, alpha(GOLD, 0.8f * left), alpha(MINT, 0)); }
        float flash = clamp(1 - Math.abs(t - 16) / 8);
        if (flash > 0) { m.ring(0, 1.6f, alpha(CREAM, 0.5f * flash)); m.ring(3.4f, 0.9f, alpha(CREAM, 0)); TimeFlow.plain(m, true, 0, 0, 0, 0, 1, 0, m.some(24, 10), RIM); band(m, true, 0, 0.2f, 0, r * (0.5f + 0.5f * (1 - flash)), 0.4f, alpha(GOLD, 0.8f * flash)); }
        for (int i = 0, n = m.some(20, 8); i < n; i++) { float a = i * 2.39996f, d = 1.3f + (r - 1.5f) * rnd(i, 103), f = frac(t * 0.028f + rnd(i, 104)), y = 0.1f + 2.0f * f, x = cos(a) * d, z = sin(a) * d, s = 0.13f, on = sin(PI * f) * left * open; line(m, false, x, y - s, z, x, y + s, z, 0.035f, alpha(MINT, on), alpha(WHITE, on)); line(m, false, x - s * 0.7f, y, z - s * 0.7f, x + s * 0.7f, y, z + s * 0.7f, 0.035f, alpha(MINT, on), alpha(WHITE, on)); }
    }

    // ================================================================ Hourglass Storm
    /** A great hourglass is turned over above the aimed spot and its golden sand storms round the ground; the five strikes are {@link #strike}. */
    private static void storm(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 10) / 10), open = ease(t / 9), high = 6.8f;
        disc(m, 0, 0.02f, 0, 0, 1, 0, r * open, alpha(0xFF3A2408, 0.24f * left), alpha(AMBER, 0.55f * left));
        m.sigil(SIGIL_CLOCK, 0, 0.06f, 0, 0, 1, 0, r * open, -t * 0.015f, 0, clamp(t / 8), 0, alpha(GOLD, left), 0);
        hourglass(m, 0, high, 0, 0.115f * open * (1 - 0.3f * smooth((t - dur + 8) / 8)), PI * (1 - smooth(t / 8)), 0.6f + t * 0.03f, clamp((t - 6) / 50), left);
        TimeFlow.numerals(m, 0, high, 0, sin(0.26f), cos(0.26f), 0, 2.9f * open, 2.9f * open, 0, t * 0.06f, Math.max(0.03f, smooth(t / 12)) * left, 0.27f, 36, 0, smooth(left * 4), 0);
        m.sigil(SIGIL_CLOCK, 0, high + 3.25f, 0, 0, -1, 0, 3.0f * open, t * 0.05f, 0, clamp(t / 10), 0, alpha(GOLD, 0.8f * left), 0);
        float pour = smooth((t - 6) / 6);
        if (pour > 0) { for (int i = 0; i <= 10; i++) { float f = i / 10f * pour, y = mix(high - 2.8f, 0.1f, f); m.point(0.06f * sin(y * 4 + t), y, 0.06f * cos(y * 3 + t * 1.3f), 0.20f + 0.14f * f, alpha(SAND, left)); } m.ribbon(SOFT, false, 0, 0.5f); for (int i = 0; i <= 10; i++) { float f = i / 10f * pour, y = mix(high - 2.8f, 0.1f, f); m.point(0.1f * sin(y * 5 + t * 1.4f), y, 0.1f * cos(y * 4 + t), 0.07f, alpha(CREAM, left)); } m.ribbon(SOFT, false, 0, 0.5f); }
        for (int k = 0, n = m.some(11, 5); k < n; k++) {                              // the storm on the ground
            float g = k * TAU / n + t * (0.16f + 0.05f * rnd(k, 111)), d = r * (0.35f + 0.65f * rnd(k, 112)) * open, y = 0.15f + 1.3f * rnd(k, 113);
            for (int i = 0; i <= 9; i++) { float f = i / 9f, a = g - 1.3f * f; m.point(cos(a) * d, y * (1 - 0.6f * f), sin(a) * d, 0.30f * (1 - f) + 0.01f, alpha(k % 3 == 0 ? CREAM : k % 3 == 1 ? SAND : AMBER, left * pour * (1 - f))); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        for (int i = 0, n = m.some(26, 8); i < n; i++) { float a = i * 2.39996f + t * 0.1f, d = r * rnd(i, 114), f = frac(t * 0.035f + rnd(i, 115)); m.sprite(SOFT, false, cos(a) * d * pour, 0.1f + 1.8f * f, sin(a) * d * pour, 0.07f * (1 - f), 0, alpha(GOLD, left * pour)); }
    }

    /** One of the five golden strikes: a great clock hand falls point first; sand bursts where it lands, over everything within two blocks. */
    private static void strike(MagicMesh m, float t, float dur, float p) {
        float fall = clamp(t / 2.4f), left = 1 - smooth((t - dur + 3) / 3), ground = 0, tip = mix(3.4f, ground, fall * fall), e = clamp((t - 2.4f) / (dur - 2.4f)), s = p;
        for (int k = 0; k < 2; k++) {                                                 // two crossed blades of the hand, so it reads from every side
            float ux = k == 0 ? 1 : 0, uz = k == 0 ? 0 : 1;
            for (int pass = 0; pass < 2; pass++) {
                for (int i = 0; i < HA_AT.length; i++) {
                    float at = 1 - HA_AT[i], w = (HA_W[i] * 6.0f + (pass == 0 ? 0.14f : 0)) * s, y = tip + at * 4.6f * s + (pass == 0 ? i == 7 ? -0.1f : 0 : 0); int col = alpha(pass == 0 ? AMBER : i > 5 ? WHITE : CREAM, left);
                    m.node(-ux * w + uz * (pass - 0.5f) * 0.04f, y, -uz * w + ux * (pass - 0.5f) * 0.04f, 0.4f, 0.4f, col); m.node(ux * w + uz * (pass - 0.5f) * 0.04f, y, uz * w + ux * (pass - 0.5f) * 0.04f, 0.4f, 0.4f, col);
                }
                m.net(SOFT, false, 2);
            }
        }
        line(m, true, 0, tip, 0, 0, tip + 4.2f * s, 0, 0.55f * s, alpha(GOLD, 0.55f * left), alpha(GOLD, 0));
        line(m, true, 0, tip + 3.5f * s, 0, 0, tip + 6.5f * s, 0, 0.3f * s, alpha(GOLD, 0.85f * left * (1 - e)), alpha(AMBER, 0));
        line(m, false, 0, tip, 0, 0, tip + 5.5f * s, 0, 0.45f * s * (1 - e), alpha(SAND, 0.55f * left), alpha(SAND, 0));
        if (t < 2.4f) return;
        band(m, false, 0, ground + 0.05f, 0, 2.3f * s * ease(e * 1.6f), 0.45f * (1 - e) + 0.08f, alpha(GOLD, left));
        band(m, false, 0, ground + 0.04f, 0, 1.2f * s * ease(e * 2.2f), 0.45f * (1 - e), alpha(AMBER, left));
        m.ring(0, 0.4f * s + 1.4f * s * ease(e), alpha(SAND, 0.85f * (1 - e))); m.ring(1.5f * ease(e) * (1 - 0.4f * e), 0.3f * s + 1.7f * s * ease(e), alpha(CREAM, 0)); TimeFlow.plain(m, false, 0, ground, 0, 0, 1, 0, m.some(20, 10), EVEN);
        for (int i = 0, n = m.some(14, 6); i < n; i++) { float a = i * 2.39996f, d = (0.3f + 1.7f * ease(e)) * s, y = ground + 0.2f + (1.2f + 1.6f * rnd(i, 121)) * sin(PI * e * 0.85f); line(m, false, cos(a) * d * 0.75f, y - 0.35f * (1 - e), sin(a) * d * 0.75f, cos(a) * d, y, sin(a) * d, 0.07f * (1 - e) + 0.01f, alpha(AMBER, 0), alpha(i % 2 == 0 ? CREAM : SAND, left)); }
        if (e < 0.6f) glint(m, 0, ground + 0.5f, 0, 1.3f * s, 1 - e / 0.6f);
    }

    // ================================================================ Stopwatch Strike
    /** A gold stopwatch as tall as a man snaps into being behind the foe: the crown clicks, a ring cracks across him, the hand runs back. */
    private static void stopwatch(MagicMesh m, float t, float dur, float r) {
        float ex = m.eye(0), ez = m.eye(2), h = Math.max(0.01f, len(ex, 0, ez)), nx = ex / h, nz = ez / h, yaw = (float) Math.atan2(ex, ez);
        float pop = ease(t / 3) * (1 + 0.22f * (t < 7 ? sin(PI * clamp((t - 2) / 5)) : 0)), gone = smooth((t - dur + 5) / 5), click = t < 4 ? 0 : clamp(1 - (t - 4) / 8), s = 1.6f / 16 * pop * (1 - gone);
        float x = -nx * 0.9f, z = -nz * 0.9f, y = 2.75f;
        if (s > 0.002f) {
            PaintFigure.rest(); PaintFigure.bend(2, 0, 0, t < 4 ? -t * 0.55f : -2.2f + (t - 4) * 0.62f);      // forward to the click, then back
            WATCH.draw(m, x, y, z, s, yaw, 0, -99, 99, 0.1f, WHITE);
            m.halo(x, y, z, 0.8f, 2.4f * pop, alpha(GOLD, (0.25f + 0.4f * click) * (1 - gone)));
        }
        if (t > 5 && t < dur - 3) {                                                   // the hand's way back, a fan on the face
            float a = -2.2f + (t - 4) * 0.62f, span = Math.min(2.6f, (t - 4) * 0.45f);
            for (int i = 0; i <= 10; i++) { float f = i / 10f, g = a - span * f, c = -sin(g), u = cos(g), px = x + nx * 0.6f, pz = z + nz * 0.6f;
                m.node(px + nz * c * 0.35f, y + u * 0.35f, pz - nx * c * 0.35f, 0.5f, 0.5f, alpha(BLUE, 0)); m.node(px + nz * c * 1.15f, y + u * 1.15f, pz - nx * c * 1.15f, 0.5f, 0.5f, alpha(BLUE, 0.6f * (1 - f) * (1 - gone))); }
            m.net(SOFT, false, 2);
        }
        float by = y + 2.25f * pop;
        if (click > 0) {
            glint(m, x + nx * 0.2f, by, z + nz * 0.2f, 1.0f, click);
            for (int i = -3; i <= 3; i++) { if (i == 0) continue; float a = i * 0.42f; line(m, false, x + nz * sin(a) * 0.45f, by + cos(a) * 0.45f, z - nx * sin(a) * 0.45f, x + nz * sin(a) * (1.0f + 0.5f * (1 - click)), by + cos(a) * (1.0f + 0.5f * (1 - click)), z - nx * sin(a) * (1.0f + 0.5f * (1 - click)), 0.06f * click, alpha(WHITE, click), alpha(GOLD, click)); }
            ripple(m, nx * 0.5f, 1.1f, nz * 0.5f, nx, 0, nz, 2.0f, 1 - click, alpha(CREAM, 1));
        }
        float q = r * 3.2f * ease(t / 4);
        disc(m, 0, 0.03f, 0, 0, 1, 0, q, alpha(AMBER, 0.05f * (1 - gone)), alpha(AMBER, 0.5f * (1 - gone)));
        band(m, false, 0, 0.05f, 0, q, 0.2f, alpha(GOLD, 1 - gone));
        if (t > 4 && t < 14) band(m, true, 0, 0.15f, 0, q * (0.6f + 0.9f * ease((t - 4) / 10)), 0.3f, alpha(CREAM, 1 - (t - 4) / 10));
        m.sigil(SIGIL_CLOCK, 0, 0.07f, 0, 0, 1, 0, q, -t * 0.12f, 0, clamp(t / 5), 0, alpha(CREAM, 1 - gone), 0);
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float a = i * 2.39996f, e = clamp((t - 4) / 12), d = 0.5f + 1.4f * ease(e); if (t > 4 && e < 1) glint(m, x + nz * cos(a) * d, 1.2f + sin(a) * d, z - nx * cos(a) * d, 0.2f, 1 - e); }
    }

    // ================================================================ Borrowed Second
    /** One second borrowed: a golden second hand sweeps once round him, a drop of light falls from tomorrow's clock into his chest, three beats ring out. */
    private static void borrowed(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 6) / 6), go = smooth((t - 1) / 19), a = -PI + go * TAU, r = 2.4f * ease(t / 4), y = 0.75f;
        band(m, false, 0, y - 0.06f, 0, r, 0.05f, alpha(GOLD, left));
        for (int i = 0, n = 36; i < n; i++) { float g = -PI + TAU * i / n, on = g <= a ? 1 : 0.4f, q = i % 6 == 0 ? 0.40f : 0.2f; line(m, false, cos(g) * (r - q), y - 0.05f, sin(g) * (r - q), cos(g) * r, y - 0.05f, sin(g) * r, i % 6 == 0 ? 0.06f : 0.03f, alpha(on > 0.9f ? CREAM : BRASS, left), alpha(on > 0.9f ? WHITE : GOLD, left)); }
        float run = 1 - smooth((t - 22) / 6);
        wake(m, 0, y - 0.03f, 0, a, Math.min(4.2f, go * TAU), 0.8f, r * 0.96f, AMBER, GOLD, 0.8f * left * run);
        arrowHand(m, 0, y, 0, a, 0.55f, r * 1.06f, AMBER, 0xFFFFFFE4, left * run);
        line(m, true, cos(a) * 0.6f, y + 0.06f, sin(a) * 0.6f, cos(a) * r, y + 0.06f, sin(a) * r, 0.16f, alpha(GOLD, 0.6f * left * run), alpha(CREAM, 0.8f * left * run));
        float cx = 1.5f, cy = 3.5f, q = 0.8f * ease(t / 6) * (1 - 0.3f * smooth((t - 30) / 8));      // tomorrow's clock
        float ex = m.eye(0) - cx, ey = m.eye(1) - cy, ez = m.eye(2), d = Math.max(0.01f, len(ex, ey, ez));
        disc(m, cx, cy, 0, ex / d, ey / d, ez / d, q, alpha(DEEP, 0.75f * left), alpha(ICE, left));
        m.sigil(SIGIL_CLOCK, cx + ex / d * 0.04f, cy + ey / d * 0.04f, ez / d * 0.04f, ex / d, ey / d, ez / d, q, 0, 0, clamp(t / 6), 0, alpha(WHITE, left), 0);
        TimeFlow.hand(m, false, cx + ex / d * 0.1f, cy + ey / d * 0.1f, ez / d * 0.1f, ex / d, ey / d, ez / d, t < 18 ? t * 0.1f : 1.8f - (t - 18) * 0.1f, q * 0.85f, STEEL, WHITE, left, 0);
        float f = smooth((t - 14) / 10);
        if (f > 0 && f < 1) {
            float x = mix(cx, 0.3f, f) + 0.6f * sin(PI * f), dy = mix(cy, 0.75f, f), g = Math.max(0, f - 0.35f);
            line(m, false, mix(cx, 0.3f, g) + 0.6f * sin(PI * g), mix(cy, 0.75f, g), 0, x, dy, 0, 0.22f, alpha(AMBER, 0), alpha(GOLD, 1));
            m.sprite(SOFT, false, x, dy, 0, 0.34f, 0, alpha(GOLD, 1)); glint(m, x, dy, 0, 0.6f, 1);
        }
        for (int k = 0; k < 3; k++) { float e = clamp((t - 23 - 4 * k) / 10); if (e > 0 && e < 1) band(m, false, 0, 0.2f + 0.9f * e + 0.15f * k, 0, 0.7f + 1.5f * ease(e), 0.14f, alpha(k == 1 ? GOLD : CREAM, (1 - e) * left)); }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float g = i * 2.39996f, e = clamp((t - 23 - rnd(i, 131) * 6) / 13), rr = 0.75f + 0.5f * rnd(i, 132), x = cos(g) * rr, z = sin(g) * rr, h = 0.4f + 1.9f * e, s = 0.15f, on = sin(PI * e) * left; if (e <= 0 || e >= 1) continue; line(m, false, x, h - s, z, x, h + s, z, 0.05f, alpha(MINT, on), alpha(MINT, on)); line(m, false, x - s * sin(g), h, z + s * cos(g), x + s * sin(g), h, z - s * cos(g), 0.05f, alpha(MINT, on), alpha(MINT, on)); }
    }

    // ================================================================ Frozen Instant
    /** One instant cut out and kept: the corners of a picture snap in round the foe, a tall pane of six sides shuts about it, a flash, and nothing moves until it shatters. */
    private static void instant(MagicMesh m, float t, float dur, float s) {
        float out = clamp((t - dur + 9) / 9), left = 1 - smooth(out), shut = ease(t / 5), flash = t < 5 ? 0 : clamp(1 - (t - 5) / 7), low = -0.92f, top = 1.8f * s, r = 1.55f * s * (1 + 0.9f * (1 - shut));
        float ex = m.eye(0), ez = m.eye(2), h = Math.max(0.01f, len(ex, 0, ez)), nx = ex / h, nz = ez / h;
        for (int i = 0; i < 6 && left > 0.03f; i++) {
            float a = i * PI / 3 + 0.5f, b = a + PI / 3, x0 = cos(a) * r, z0 = sin(a) * r, x1 = cos(b) * r, z1 = sin(b) * r;
            float near = clamp(0.5f + 0.5f * (cos(a + PI / 6) * nx + sin(a + PI / 6) * nz));
            quad(m, SOFT, false, x0, top, z0, x1, top, z1, x1, low, z1, x0, low, z0, alpha(blend(0xFF7CA4FF, 0xFFD0E0FF, i % 2), (0.5f - 0.22f * near + 0.45f * flash) * left), alpha(0xFF3454D8, (0.72f - 0.3f * near) * left));
            line(m, false, x0, low, z0, x0, top, z0, 0.05f, alpha(ICE, left), alpha(WHITE, left));
            line(m, false, x0, top, z0, x1, top, z1, 0.055f, alpha(WHITE, left), alpha(WHITE, left));
            line(m, false, x0, low + 0.04f, z0, x1, low + 0.04f, z1, 0.055f, alpha(INK, left), alpha(INK, left));
        }
        TimeFlow.strip(m, 0, NUMERALS, false, 32, INK, BLUE, 0, low + 0.3f, 0, 0, 1, 0, r * 1.04f, r * 1.04f, 0, 0.5f, Math.max(0.03f, shut * left), 0.17f, 24, 0, left, 0);
        float py = top + 1.15f * s, beat = shut * (1 + 0.25f * flash);                  // over it, the mark of a stopped picture: two upright bars
        for (int k = -1; k <= 1; k += 2) {
            float bx = nz * k * 0.42f * s * beat, bz = -nx * k * 0.42f * s * beat, half = 0.75f * s * beat;
            line(m, false, bx, py - half - 0.12f, bz, bx, py + half + 0.12f, bz, 0.34f * s, alpha(DEEP, left), alpha(DEEP, left));
            line(m, false, bx + nx * 0.03f, py - half, bz + nz * 0.03f, bx + nx * 0.03f, py + half, bz + nz * 0.03f, 0.22f * s, alpha(ICE, left), alpha(WHITE, left));
        }
        float wide = 2.7f * s * (1 + 1.0f * (1 - shut)), up = 2.5f * s * (1 + 0.7f * (1 - shut)), mid = 0.8f;      // the corners of the picture
        for (int i = -1; i <= 1; i += 2) for (int j = -1; j <= 1; j += 2) {
            float cx = nx * 0.3f + nz * i * wide, cz = nz * 0.3f - nx * i * wide, cy = mid + j * up;
            float tx = cx - nz * i * 1.3f, tz = cz + nx * i * 1.3f, down = cy - j * 1.3f;
            line(m, false, cx - nx * 0.02f, cy, cz - nz * 0.02f, tx - nx * 0.02f, cy, tz - nz * 0.02f, 0.32f, alpha(DEEP, left), alpha(DEEP, left));
            line(m, false, cx - nx * 0.02f, cy + j * 0.3f, cz - nz * 0.02f, cx - nx * 0.02f, down, cz - nz * 0.02f, 0.32f, alpha(DEEP, left), alpha(DEEP, left));
            line(m, false, cx + nx * 0.02f, cy, cz + nz * 0.02f, tx + nx * 0.02f, cy, tz + nz * 0.02f, 0.2f, alpha(WHITE, left), alpha(ICE, left));
            line(m, false, cx + nx * 0.02f, cy + j * 0.18f, cz + nz * 0.02f, cx + nx * 0.02f, down, cz + nz * 0.02f, 0.2f, alpha(WHITE, left), alpha(ICE, left));
            line(m, true, cx, cy, cz, tx, cy, tz, 0.55f, alpha(BLUE, 0.75f * left), alpha(BLUE, 0.2f * left));
            line(m, true, cx, cy, cz, cx, down, cz, 0.55f, alpha(BLUE, 0.75f * left), alpha(BLUE, 0.2f * left));
        }
        band(m, false, 0, low + 0.05f, 0, 2.6f * s * shut, 0.14f, alpha(ICE, left));
        for (int i = 0; i < 12 && left > 0.03f; i++) { float a = i * PI / 6 + 0.2f, q0 = 1.7f * s, q1 = (2.3f + 0.5f * rnd(i, 133)) * s * shut; if (q1 > q0) line(m, false, cos(a) * q0, low + 0.06f, sin(a) * q0, cos(a) * q1, low + 0.06f, sin(a) * q1, 0.09f, alpha(WHITE, left), alpha(BLUE, 0.4f * left)); }
        if (flash > 0) { m.halo(0, mid, 0, 1.1f, 2.6f * s, alpha(WHITE, 0.75f * flash)); glint(m, nx * r, top, nz * r, 1.5f * s, flash); band(m, false, 0, low + 0.06f, 0, (1.2f + 1.4f * (1 - flash)) * s, 0.2f, alpha(ICE, flash)); }
        for (int i = 0; i < 3; i++) glint(m, cos(i * 2.1f) * r, 0.2f + 0.6f * sin(i * 1.9f), sin(i * 2.1f) * r, 0.25f, Math.max(0, sin(t * 0.22f + i * 2.2f)) * left * shut);
        if (t > dur - 9) splinters(m, 0, mid, 0, 1.1f * s, out, 20);
    }

    // ================================================================ Dial Back
    /** The whole dial is wrenched backwards: one huge hand whips round him dragging a wall of time that shoves everything outward. */
    private static void dialBack(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 6) / 6), open = ease(t / 4), go = smooth((t - 1) / (dur - 6)), a = PI * 0.75f - go * TAU * 1.12f, big = r * open;
        disc(m, 0, 0.02f, 0, 0, 1, 0, big, alpha(DEEP, 0.08f * left), alpha(INK, 0.6f * left));
        m.sigil(SIGIL_CLOCK, 0, 0.06f, 0, 0, 1, 0, big, go * 2.2f, 0, clamp(t / 4), 0, alpha(WHITE, left), 0);
        arrowHand(m, 0, 0.5f, 0, a, 0.7f, big * 1.02f, DEEP, WHITE, left);
        line(m, false, cos(a) * 0.9f, 0.46f, sin(a) * 0.9f, cos(a) * big * 0.8f, 0.46f, sin(a) * big * 0.8f, 0.3f, alpha(INK, 0.5f * left), alpha(ICE, 0.85f * left));
        float span = -Math.min(2.8f, go * TAU * 1.12f + 0.2f);
        int n = m.some(24, 10);
        for (int pass = 0; pass < 2; pass++) {                                        // the wall behind the hand, then its bright crest
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n, g = a - span * f, c = cos(g), s = sin(g), q = (1 - f) * left, high = 2.7f * (1 - 0.6f * f) * open;
                if (pass == 0) { m.node(c * big * 0.97f, 0.05f, s * big * 0.97f, 0.5f, 0.5f, alpha(INK, q)); m.node(c * big * 1.04f, high, s * big * 1.04f, 0.5f, 0.5f, alpha(ICE, 0.9f * q)); }
                else { m.node(c * big * 1.04f, high, s * big * 1.04f, 0.5f, 0.5f, alpha(WHITE, q)); m.node(c * big * 1.06f, high + 0.3f, s * big * 1.06f, 0.5f, 0.5f, alpha(WHITE, 0)); }
            }
            m.net(SOFT, false, 2);
        }
        wake(m, 0, 0.46f, 0, a, span, 1.2f, big * 0.96f, BLUE, ICE, 0.55f * left);
        TimeFlow.numerals(m, 0, 0.8f, 0, 0, 1, 0, big * 0.88f, big * 0.88f, 0, -a, Math.max(0.03f, Math.min(1, go * 1.6f)) * left, 0.36f, 44, 0, smooth(left * 4), 0.15f);
        for (int k = 0; k < 2; k++) { float e = clamp((t - 6 - 6 * k) / 12); if (e > 0 && e < 1) band(m, false, 0, 0.12f, 0, r * (0.4f + 0.75f * ease(e)), 0.35f, alpha(ICE, (1 - e) * left)); }
        for (int i = 0, many = m.some(16, 8); i < many; i++) {                        // shoved outward: chevrons on the ground
            float g = i * TAU / 16, e = clamp((t - 5 - (i % 4)) / 14), d = r * (0.55f + 0.42f * ease(e)), c = cos(g), s = sin(g), on = sin(PI * e) * left;
            if (on < 0.05f) continue;
            for (int k = 0; k < 2; k++) { float tip = d + k * 0.45f; line(m, false, c * (tip - 0.35f) - s * 0.3f, 0.2f, s * (tip - 0.35f) + c * 0.3f, c * tip, 0.2f, s * tip, 0.07f, alpha(ICE, on), alpha(WHITE, on)); line(m, false, c * (tip - 0.35f) + s * 0.3f, 0.2f, s * (tip - 0.35f) - c * 0.3f, c * tip, 0.2f, s * tip, 0.07f, alpha(ICE, on), alpha(WHITE, on)); }
        }
    }

    // ================================================================ Slow Hour
    /** Five slow hours: stone numerals rise round the spot and light one after another, a heavy sagging dial hangs over it and drips, slowly. */
    private static void slowHour(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 10) / 10), open = ease(t / 14), high = 5.0f, face = r * 0.7f * open;
        int hour = Math.min(4, (int) (t / (dur / 5)));
        disc(m, 0, 0.02f, 0, 0, 1, 0, r * open, alpha(DEEP, 0.3f * left), alpha(0xFF7060C0, 0.6f * left));
        m.sigil(SIGIL_CLOCK, 0, 0.06f, 0, 0, 1, 0, r * open, t * 0.004f, 0, clamp(t / 14), 0, alpha(ICE, left), 0);
        for (int i = 0; i < 5; i++) {
            float g = PI + i * TAU / 5 + 0.35f, x = cos(g) * r * 0.82f, z = sin(g) * r * 0.82f, up = ease((t - i * 2) / 12), sink = smooth((t - dur + 9) / 9), lit = i < hour ? 0.55f : i == hour ? 1 : 0;
            if (sink < 0.97f) { PaintFigure.rest(); HOURS[i].draw(m, x, -1.9f * (1 - up) - 1.9f * sink, z, 0.06f, yawTo(m, x, z), 0, 0.01f, 99, 0.15f, WHITE); }
            if (lit > 0) { band(m, false, x, 0.09f, z, 0.95f, 0.18f, alpha(GOLD, lit * left)); }
            if (i == hour) { float e = frac(t / (dur / 5)); m.ring(0, 0.85f, alpha(GOLD, 0.7f * left)); m.ring(2.6f, 0.7f, alpha(GOLD, 0)); TimeFlow.plain(m, true, x, 0.1f, z, 0, 1, 0, 12, RIM); glint(m, x, 2.35f, z, 0.8f, left * (1 - e)); }
        }
        disc(m, 0, high + 0.06f, 0, 0, -1, 0, face, alpha(0xFF23205E, 0.5f * left), alpha(0xFF8C84F5, 0.85f * left));
        m.sigil(SIGIL_CLOCK, 0, high, 0, 0, -1, 0, face, 0, 0, clamp(t / 12), 0, alpha(WHITE, left), 0);
        float step = t / (dur / 5), tick = (float) Math.floor(step) + smooth(frac(step) * 4);      // it moves only when an hour ends, and drags
        TimeFlow.hand(m, false, 0, high - 0.12f, 0, 0, -1, 0, tick, face * 0.92f, STEEL, WHITE, left, 0); TimeFlow.hand(m, true, 0, high - 0.09f, 0, 0, -1, 0, 8 + tick / 12, face * 0.6f, STEEL, WHITE, left, 0);
        int n = m.some(30, 14);
        for (int i = 0; i <= n; i++) {                                                // the rim runs like wax
            float g = i * TAU / n, c = cos(g), s = sin(g), sag = (0.18f + 0.9f * Math.max(0, sin(g * 5 + 0.8f)) * (0.5f + 0.5f * Math.max(0, sin(g * 3)))) * smooth(t / 40);
            m.node(c * face, high + 0.08f, s * face, 0.5f, 0.5f, alpha(0xFFD8D4FF, left)); m.node(c * face * (1 + 0.02f * sag), high - 0.06f - sag, s * face * (1 + 0.02f * sag), 0.5f, 0.5f, alpha(0xFF7C7EE8, 0.9f * left));
        }
        m.net(SOFT, false, 2);
        for (int i = 0, many = m.some(12, 6); i < many; i++) {
            float g = i * 2.39996f, d = face * (i % 2 == 0 ? 1 : 0.35f + 0.55f * rnd(i, 141)), f = frac(t * 0.014f + rnd(i, 142)), x = cos(g) * d, z = sin(g) * d, y = high - 0.3f - (high - 0.4f) * f, on = left * smooth(t / 20) * smooth((1 - f) * 8);
            line(m, false, x, y + 0.9f, z, x, y + 0.08f, z, 0.07f, alpha(ICE, 0), alpha(ICE, 0.85f * on));
            m.sprite(SOFT, false, x, y, z, 0.24f, 0, alpha(i % 3 == 0 ? GOLD : ICE, on));
        }
        float beat = frac(t / 10);
        band(m, false, 0, 0.1f, 0, r * (0.2f + 0.8f * beat), 0.1f, alpha(ICE, 0.65f * left * open * (1 - beat)));
    }
}
