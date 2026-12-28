package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Compass Magic, one drawing for every spell: brass dials with green faces, golden needles, lodestones, map lines and magnet pull. The needle decides where things go. */
final class CompassSpells extends MagicArt {
    private static final String[] PAGES = {"useless_north", "willful_compass", "another_atlas", "compass_rose", "needle_flick", "bearing_step", "magnet_draw", "true_heading",
            "lodestone_snare", "cardinal_volley", "declination_wave", "dead_reckoning", "safe_bearing", "magnetic_storm", "meridian_lance", "cardinal_burst"};
    private static final int DARK = 0xFF5A3608, BRASS = 0xFFFFCE55, SUN = 0xFFFFF4C8, GOLD = 0xFFF0A818, JADE = 0xFF4AD08A, MINT = 0xFFBFFFE0, DEEP = 0xFF0C3826,
            RED = 0xFFE0482C, INK = 0xFF3A2408, IRON = 0xFFC8D0E0, WHITE = 0xFFFFFFFF;

    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure DIAL = new PaintFigure("compass_dial", KIT), MINI = new PaintFigure("compass_mini", KIT), NEEDLE = new PaintFigure("compass_needle", KIT),
            LANCE = new PaintFigure("compass_lance", KIT), MAGNET = new PaintFigure("compass_magnet", KIT), STONE = new PaintFigure("compass_lodestone", KIT), BITS = new PaintFigure("compass_bits", KIT),
            LETTERS = new PaintFigure("compass_letters", KIT), MAP = new PaintFigure("compass_map", KIT), DIVIDERS = new PaintFigure("compass_dividers", KIT),
            STAR = new PaintFigure("compass_star", KIT), PIN = new PaintFigure("compass_pin", KIT);

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ shared pieces
    private static void fig(MagicMesh m, PaintFigure f, float x, float y, float z, float s, float yaw, float tip, float left) {
        if (left < 0.04f || s < 0.002f) return;
        f.draw(m, x, y, z, s, yaw, tip, -999, 999, 0.1f, alpha(WHITE, left));
    }
    /** A dial of radius {@code r} whose face looks along n, north as upright as it can be; {@code point} turns its needle from north. */
    private static void dial(MagicMesh m, PaintFigure f, float x, float y, float z, float r, float nx, float ny, float nz, float point, float left) {
        if (r < 0.05f) return;
        float l = Math.max(1e-4f, len(nx, ny, nz)); ny /= l;
        float tip = -(float) Math.acos(Math.max(-1, Math.min(1, ny))), yaw = Math.abs(nx) + Math.abs(nz) < 1e-3f ? PI / 2 : (float) Math.atan2(-nx, -nz);
        PaintFigure.rest(); PaintFigure.bend(1, 0, point, 0); fig(m, f, x, y, z, r / (f == DIAL ? 15.5f : 7.5f), yaw, tip, left);
    }
    /** A flying needle with its middle at x y z, {@code size} blocks long, pointing along d. */
    private static void needle(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float size, float roll, float left) {
        float l = Math.max(1e-4f, len(dx, dy, dz));
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, roll); fig(m, NEEDLE, x, y, z, size / 34f, (float) Math.atan2(dx, dz), -(float) Math.asin(dy / l), left);
    }
    /** A compass needle as a flat diamond turned to the eye: a red half towards d, an ivory half away, dark edged; d is half its length. */
    private static void spindle(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, float left) {
        if (left < 0.04f || half < 0.01f) return;
        for (int s = -1; s <= 1; s += 2) {
            int col = s > 0 ? RED : SUN;
            line(m, x, y, z, x + dx * s * 1.12f, y + dy * s * 1.12f, z + dz * s * 1.12f, half * 1.8f, 0.005f, alpha(DARK, left * 0.9f), alpha(DARK, left * 0.9f), false);
            line(m, x, y, z, x + dx * s, y + dy * s, z + dz * s, half * 1.3f, 0.004f, alpha(col, left), alpha(blend(col, GOLD, 0.35f), left), false);
        }
        brassRing(m, x, y, z, m.eye(0) - x, m.eye(1) - y, m.eye(2) - z, half * 0.36f, half * 0.2f, left);
    }
    /** A letter of a quarter (0 N, 1 E, 2 S, 3 W), {@code h} blocks high, turned to the eye. */
    private static void letter(MagicMesh m, int which, float x, float y, float z, float h) {
        if (h < 0.05f) return;
        PaintFigure.rest(); PaintFigure.bend(which, 0, (float) Math.atan2(m.eye(0) - x, m.eye(2) - z), 0); LETTERS.part(m, which, x, y, z, h / 14f);
    }
    private static void scrap(MagicMesh m, int i, float x, float y, float z, float s, float turn) {
        if (s < 0.04f) return;
        int which = i % 3 == 0 ? 0 : 1;
        PaintFigure.rest(); PaintFigure.bend(which, turn, turn * 0.7f + i, 0); BITS.part(m, which, x, y, z, s / (which == 0 ? 13 : 8));
    }
    /** A line from a to b, its two ends their own width and colour. */
    private static void line(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float wa, float wb, int ca, int cb, boolean light) {
        m.point(ax, ay, az, wa, ca); m.point(bx, by, bz, wb, cb); m.ribbon(SOFT, light, 0, 0.5f);
    }
    /** A bar of gold with a dark edge: reads by day. */
    private static void bar(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float half, int core, float left) {
        if (left < 0.04f || half < 0.004f) return;
        line(m, ax, ay, az, bx, by, bz, half * 2.1f, half * 2.1f, alpha(DARK, left * 0.75f), alpha(DARK, left * 0.75f), false);
        line(m, ax, ay, az, bx, by, bz, half, half, alpha(core, left), alpha(core, left), false);
    }
    /** A thin ring in the plane across n. */
    private static void band(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float wide, int argb, boolean light) {
        if (r < 0.05f || argb >>> 24 < 6) return;
        axes(nx, ny, nz); int n = Math.max(12, m.some(32, 12));
        for (int i = 0; i <= n; i++) { float a = TAU * i / n, c = cos(a) * r, s = sin(a) * r; m.point(x + F[3] * c + F[6] * s, y + F[4] * c + F[7] * s, z + F[5] * c + F[8] * s, wide, argb); }
        m.ribbon(SOFT, light, 0, 0.5f);
    }
    /** A brass ring of square bar, lit and shaded like a block. */
    private static void brassRing(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float wide, float left) {
        hoop(m, x, y, z, nx, ny, nz, r, wide * 1.3f, wide, 0, 24, 0xFFA06A0C, 0xFFFFE488, left);
    }
    /** A four or eight pointed star of light lying flat or facing: hard rays in two colours. */
    private static void glint(MagicMesh m, float x, float y, float z, float r, int rays, float turn, int hot, float left) {
        if (left < 0.04f || r < 0.05f) return;
        float fx = m.eye(0) - x, fy = m.eye(1) - y, fz = m.eye(2) - z; axes(fx, fy, fz);
        float ux = F[3], uy = F[4], uz = F[5], vx = F[6], vy = F[7], vz = F[8];
        for (int i = 0; i < rays; i++) {
            float a = turn + TAU * i / rays, q = r * (i % 2 == 0 ? 1 : 0.55f), c = cos(a), s = sin(a), dx = (ux * c + vx * s) * q, dy = (uy * c + vy * s) * q, dz = (uz * c + vz * s) * q;
            line(m, x, y, z, x + dx, y + dy, z + dz, r * 0.11f, 0.005f, alpha(DARK, left * 0.8f), alpha(DARK, 0), false);
            line(m, x, y, z, x + dx * 0.92f, y + dy * 0.92f, z + dz * 0.92f, r * 0.055f, 0.004f, alpha(SUN, left), alpha(hot, left * 0.5f), true);
        }
    }
    /** A raised point of a compass rose lying on the ground: a light and a dark half. */
    private static void point(MagicMesh m, float x, float y, float z, float a, float l, float w, float up, int lit, int shade, float left) {
        if (l < 0.1f || left < 0.04f) return;
        float c = cos(a), s = sin(a), mx = x + c * l * 0.28f, mz = z + s * l * 0.28f, tx = x + c * l, tz = z + s * l;
        for (int side = -1; side <= 1; side += 2) {
            float ex = mx - s * w * side, ez = mz + c * w * side;
            int col = alpha(side > 0 ? lit : shade, left);
            m.node(x, y + up, z, 0.5f, 0.5f, col); m.node(ex, y, ez, 0.5f, 0.5f, col); m.node(tx, y + 0.02f, tz, 0.5f, 0.5f, col); m.node(mx, y + up, mz, 0.5f, 0.5f, alpha(blend(side > 0 ? lit : shade, SUN, 0.3f), left)); m.net(MOON, false, 2);
        }
    }
    /** A bowed line of force from a to b, with a light that runs along it from a to b. */
    private static void force(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float ox, float oy, float oz, float wide, float run, int glow, float left) {
        if (left < 0.04f) return;
        int n = m.some(16, 8);
        for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n, k = sin(PI * f), lit = clamp(1 - Math.abs(f - run) * 4.5f);
                m.point(mix(ax, bx, f) + ox * k, mix(ay, by, f) + oy * k, mix(az, bz, f) + oz * k, wide * (o == 0 ? 2.2f : 1) * (0.35f + 0.65f * k + lit), alpha(o == 0 ? DARK : blend(glow, WHITE, lit), left * (o == 0 ? 0.6f : 0.55f + 0.45f * lit)));
            }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
    }
    /** A chevron flat on the ground pointing along d (unit). */
    private static void chevron(MagicMesh m, float x, float y, float z, float dx, float dz, float s, int argb) {
        if (s < 0.05f || argb >>> 24 < 8) return;
        for (int side = -1; side <= 1; side += 2) bar(m, x + dx * s * 0.5f, y, z + dz * s * 0.5f, x - dx * s * 0.45f - dz * s * 0.75f * side, y, z - dz * s * 0.45f + dx * s * 0.75f * side, s * 0.11f, argb, (argb >>> 24) / 255f);
    }

    // ------------------------------------------------------------------ flying
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        float out = 1 - smooth((t - dur + 3) / 3);
        switch (spell) {
            case 0 -> uselessNorth(m, t, dur, len, out);
            case 2 -> atlasNeedle(m, t, dur, len, out);
            case 3 -> roseNeedle(m, t, dur, len, out);
            case 4 -> flick(m, t, dur, len, out);
            case 5 -> bearing(m, t, dur, len, out);
            case 6 -> draw(m, t, dur, len, out);
            case 8 -> snare(m, t, dur, len);
            case 9 -> volley(m, t, dur, len, out);
            case 10 -> declination(m, t, dur, len);
            case 11 -> reckoning(m, t, dur, len);
            case 14 -> lance(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }

    /** Where a Useless North needle is after f of its way: out the wrong way to one side and up, then round on the target. */
    private static float way(float f, float len, int axis) {
        float bow = Math.min(0.3f * len, 3.4f), k = f * f * (3 - 2 * f);
        return axis == 0 ? len * (0.3f * f + 0.7f * f * f) : axis == 1 ? 0.45f * bow * sin(PI * k) : bow * sin(PI * (float) Math.sqrt(k)) * (1 - 0.25f * f);
    }
    /** Useless North: the needle leaves the wrong way inside a ball of green glass, turns in the air and comes round on the target. */
    private static void uselessNorth(MagicMesh m, float t, float dur, float len, float out) {
        float go = clamp(t / (0.75f * dur)), x = way(go, len, 0), y = way(go, len, 1), z = way(go, len, 2), a = Math.max(0, go - 0.02f), b = Math.min(1, go + 0.04f),
                dx = way(b, len, 0) - way(a, len, 0), dy = way(b, len, 1) - way(a, len, 1), dz = way(b, len, 2) - way(a, len, 2);
        float left = out * (go < 1 ? 1 : 1 - clamp((t - 0.75f * dur) / (0.25f * dur)));
        for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= 18; i++) { float k = i / 18f, f = Math.max(0, go - 0.55f * (1 - k)); m.point(way(f, len, 0), way(f, len, 1), way(f, len, 2), (o == 0 ? 0.55f : 0.18f) * (0.15f + 0.85f * k), alpha(o == 0 ? 0xFF2E9A66 : MINT, left * k * (o == 0 ? 0.65f : 1))); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        float grown = smooth(go * 3.5f);
        needle(m, x, y, z, dx, dy, dz, 3.0f * (0.3f + 0.7f * grown), t * 0.6f, out);
        float r = 1.45f * grown;
        m.shell(SOFT, false, x, y, z, r, t * 0.05f, alpha(0xFF1F8A5A, 0.85f * out), RIM);
        brassRing(m, x, y, z, dx, dy, dz, r, 0.08f, out);
        for (int i = 0; i < 8; i++) { float g = i * PI / 4 + t * 0.35f; axes(dx, dy, dz); float c = cos(g), s = sin(g), q = i % 2 == 0 ? r * 1.45f : r * 1.2f; bar(m, x + (F[3] * c + F[6] * s) * r, y + (F[4] * c + F[7] * s) * r, z + (F[5] * c + F[8] * s) * r, x + (F[3] * c + F[6] * s) * q, y + (F[4] * c + F[7] * s) * q, z + (F[5] * c + F[8] * s) * q, 0.06f, BRASS, out); }
        if (go >= 1) { float e = clamp((t - 0.75f * dur) / (0.25f * dur)); glint(m, len, 0, 0, 2.2f * ease(e), 8, 0.2f, JADE, 1 - e * e); }
    }

    /** Another Atlas: the needle flies the straight route the atlas charted: a dotted map line runs ahead of it, a cross marks the end. */
    private static void atlasNeedle(MagicMesh m, float t, float dur, float len, float out) {
        float go = clamp(t / (0.8f * dur)), x = 1.5f + (len - 1.5f) * go;
        for (int i = 0, n = m.some(14, 8); i < n; i++) {
            float a = len * i / n, b = a + len / n * 0.55f, lit = clamp(1 - Math.abs(a - x) / 4);
            if (b < 1.6f) continue;
            bar(m, Math.max(1.6f, a), -0.55f, 0, b, -0.55f, 0, 0.15f + 0.08f * lit, blend(GOLD, SUN, lit), out * clamp(t * 0.6f - i * 0.25f + 1));
        }
        for (int s = -1; s <= 1; s += 2) bar(m, len - 1.3f, -0.55f, -1.3f * s, len + 1.3f, -0.55f, 1.3f * s, 0.2f, RED, out * smooth(t / 3));
        float left = out * (go < 1 ? 1 : 0);
        for (int k = 0; k < 3; k++) {          // torn leaves of the atlas fly with it
            float xx = x - 0.4f - 1.5f * k; if (xx < 1.6f) continue;
            float flap = sin(t * 1.1f + k * 2), side = k == 0 ? 0 : k == 1 ? 2.1f : -2.1f;
            PaintFigure.rest(); fig(m, MAP, xx, (k == 0 ? -0.35f : 0.45f) + 0.25f * flap * k * 0.5f, side, (k == 0 ? 0.08f : 0.052f) * smooth(t / 3), PI / 2 + flap * 0.15f * k, -0.3f + flap * 0.25f, left);
        }
        line(m, Math.max(0.3f, x - 4), 0, 0, x - 0.5f, 0, 0, 0.02f, 0.2f, alpha(BRASS, 0), alpha(BRASS, left), false);
        needle(m, x, 0, 0, 1, 0, 0, 2.9f, PI / 4 + t * 0.25f, left);
        if (go >= 1) { float e = clamp((t - 0.8f * dur) / (0.2f * dur)); glint(m, len, 0, 0, 2.0f * ease(e), 4, PI / 4, RED, 1 - e); }
    }

    /** Compass Rose: each needle swings out wide and curls in on its foe, a great eight pointed rose wheeling behind it. */
    private static void roseNeedle(MagicMesh m, float t, float dur, float len, float out) {
        float go = clamp(t / (0.8f * dur)), e = go * go * 0.4f + go * 0.6f, x = 1.9f + (len - 1.9f) * e, y = 1.9f * sin(PI * e), z = 0.9f * (1 - e) + 1.9f * sin(PI * e), left = out * (go < 1 ? 1 : 0);
        float dx = len - 1.9f, dy = 1.9f * PI * cos(PI * e), dz = -0.9f + 1.9f * PI * cos(PI * e), grown = 0.4f + 0.6f * smooth(e * 3);
        for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= 12; i++) { float k = i / 12f, f = Math.max(0, e - 0.55f * (1 - k)); m.point(1.9f + (len - 1.9f) * f, 1.9f * sin(PI * f), 0.9f * (1 - f) + 1.9f * sin(PI * f), (o == 0 ? 0.55f : 0.22f) * k * grown, alpha(o == 0 ? DARK : SUN, out * k * (o == 0 ? 0.6f : 0.95f) * (1 - clamp((t - 0.8f * dur) / (0.2f * dur))))); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        float back = x - 0.75f, by = y - 0.75f * dy / dx, bz = z - 0.75f * dz / dx, spin = t * 0.45f;
        for (int i = 0; i < 8; i++) { float g = spin + i * PI / 4, q = (i % 2 == 0 ? 2.1f : 1.2f) * grown, c = cos(g), s = sin(g), w = (i % 2 == 0 ? 0.36f : 0.24f) * grown;
            line(m, back, by, bz, back - 0.15f, by + c * q, bz + s * q, w * 1.6f, 0.01f, alpha(DARK, left), alpha(DARK, left * 0.7f), false);
            line(m, back, by, bz, back - 0.15f, by + c * q * 0.93f, bz + s * q * 0.93f, w, 0.004f, alpha(i % 2 == 0 ? BRASS : MINT, left), alpha(i % 2 == 0 ? SUN : JADE, left), false); }
        brassRing(m, back, by, bz, 1, 0, 0, 1.2f * grown, 0.1f, left);
        needle(m, x, y, z, dx, dy, dz, 4.2f * grown, spin, left);
        if (go >= 1) { float q = clamp((t - 0.8f * dur) / (0.2f * dur)); glint(m, len, 0, 0, 2.2f * ease(q), 8, spin, GOLD, 1 - q); }
    }

    private static float flickY(float f) { return 1.1f * sin(PI * f); }
    private static float flickZ(float f) { return 1.3f * (1 - f) + 1.7f * sin(PI * f); }

    /** Needle Flick: a snap of the fingers at the right shoulder, the needle whirring like a compass card as it leaves, inside two gyroscope rings. */
    private static void flick(MagicMesh m, float t, float dur, float len, float out) {
        float x = Math.min(len, 1.8f + 1.6f * t), f = clamp((x - 1.8f) / Math.max(1, len - 1.8f)), y = flickY(f), z = flickZ(f), e = clamp(t / 4), left = out * (x < len ? 1 : 1 - clamp((1.8f + 1.6f * t - len) / 6));
        if (t < 7) { float q = t / 7; for (int o = 0; o < 2; o++) { for (int i = 0; i <= 12; i++) { float a = -2.4f + 4.8f * i / 12f * ease(t / 3), r = 2.1f; m.point(1.6f, sin(a) * r * 0.75f, 1.0f + cos(a) * r, (o == 0 ? 0.3f : 0.14f) * sin(PI * (i + 0.5f) / 13f), alpha(o == 0 ? DARK : SUN, 1 - q * q)); } m.ribbon(SOFT, false, 0, 0.5f); } glint(m, 1.5f, 0.1f, 1.3f, 1.4f, 4, t * 0.4f, GOLD, 1 - q); }
        for (int i = 0; i < 4; i++) { float xx = 3.0f + 6.5f * i, age = t - (xx - 1) / 1.6f; if (xx > len - 1 || age <= 0 || age >= 10) continue; float a = age / 10, g = (xx - 1.8f) / Math.max(1, len - 1.8f); brassRing(m, xx, flickY(g), flickZ(g), 1, 0, 0, 0.8f + 1.6f * ease(a), 0.18f * (1 - a) + 0.03f, 1 - a * a); }
        float g = t * 0.55f, a = 0.5f + (1 - e) * 5 + 0.55f * sin(t * 0.9f);
        needle(m, x, y, z, 1, 0, 0, 3.6f * (0.45f + 0.55f * e), t * 0.7f, left);
        spindle(m, x - 0.6f, y, z, 0, sin(a) * 2.1f * e, cos(a) * 2.1f * e, 0.42f * e, left);
        brassRing(m, x, y, z, cos(g) * 0.5f + 0.6f, sin(g), cos(g), 2.0f * e, 0.15f, left);
        brassRing(m, x, y, z, 0.6f - cos(g) * 0.5f, cos(g * 1.3f), -sin(g * 1.3f), 1.5f * e, 0.11f, left);
        for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= 12; i++) { float k = i / 12f, xx = Math.max(1.0f, x - 9 * (1 - k)), q = clamp((xx - 1.8f) / Math.max(1, len - 1.8f)); m.point(xx, flickY(q), flickZ(q), (o == 0 ? 0.6f : 0.27f) * k, alpha(o == 0 ? DARK : SUN, left * k * (o == 0 ? 0.75f : 1))); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        for (int i = 0; i < 5; i++) { float xx = x - 1.4f - 1.3f * i; if (xx < 1.6f) continue; float q = 0.55f - 0.06f * i, b = i * 2.2f + t * 0.3f, h = clamp((xx - 1.8f) / Math.max(1, len - 1.8f)), py = flickY(h) + cos(b) * 1.3f, pz = flickZ(h) + sin(b) * 1.3f; point3(m, xx, py, pz, 0, q, 0, q * 0.5f, 0.01f, 0.5f, 1, 4, 0, DARK, SUN, left); point3(m, xx, py, pz, 0, -q, 0, q * 0.5f, 0.01f, 0.5f, 1, 4, 0, DARK, BRASS, left); }
    }

    /** Bearing Step: brass dividers measure the step off along the ground, a dotted bearing under them, and a dial snaps shut where you arrive. */
    private static void bearing(MagicMesh m, float t, float dur, float len, float out) {
        float go = clamp(t / (0.55f * dur)), ground = -0.95f, here = len * ease(go);
        brassRing(m, 0, ground, 0, 0, 1, 0, 1.3f * ease(t / 3), 0.06f, out);
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = len * i / n, b = a + len / n * 0.55f; if (a > here) break; bar(m, a, ground, 0, Math.min(b, here), ground, 0, 0.11f, GOLD, out); }
        for (int i = 1; i <= 3; i++) { float a = len * i / 3.6f; if (a < here) chevron(m, a, ground + 0.02f, 0, 1, 0, 0.9f, alpha(SUN, out)); }
        float step = frac(go * 2), foot = (float) Math.floor(go * 2) * len / 2, hop = go < 1 ? sin(PI * step) : 0;
        float hinge = mix(Math.min(len, foot + len / 4), len, smooth((go - 0.75f) * 4)), open = 0.55f + 0.12f * hop;
        PaintFigure.rest(); PaintFigure.bend(1, 0, 0, -open); PaintFigure.bend(2, 0, 0, open);
        fig(m, DIVIDERS, hinge, ground + 0.8f * hop, 0, 0.11f, PI + (1 - go) * PI, 0, out * smooth(t / 2));
        float e = clamp((t - 0.55f * dur) / (0.45f * dur));
        dial(m, DIAL, len, ground + 0.06f, 0, 1.6f * ease(t / (0.55f * dur)), 0, 1, 0, -PI / 2 + (1 - go) * 9, out);
        if (e > 0) { ripple(m, len, ground + 0.1f, 0, 0, 1, 0, 2.8f, e, SUN); for (int s = -1; s <= 1; s += 2) glint(m, len, 0.4f, 1.3f * s, 0.7f * ease(e), 4, 0.3f * s, GOLD, 1 - e); }
    }

    /** Magnet Draw: a great horseshoe magnet at your side, bowed lines of force to the foe, and every loose bit of iron between you dragged home. */
    private static void draw(MagicMesh m, float t, float dur, float len, float out) {
        float in = ease(t / 3), mx = 2.4f, my = -0.25f, mz = 1.5f;
        float jerk = 0.15f * sin(t * 2.4f) * (1 - t / dur);
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, 0.2f); fig(m, MAGNET, mx + jerk, my + 0.15f, mz, 0.1f * in, (float) Math.atan2(len - mx, -mz), -1.15f, out);
        float reach = ease(t / (0.3f * dur));
        for (int i = 0; i < 4; i++) {
            float side = i < 2 ? 1 : -1, big = i % 2 == 0 ? 1 : 0.5f, run = 1 - frac(t / 8 + i * 0.25f);
            force(m, mx + 0.8f, my, mz - 0.3f, mix(mx, len, reach), mix(my, 0, reach), mix(mz, 0, reach), 0, side * big * 2.6f, (1.5f - big) * 1.1f * (i % 2 == 0 ? 1 : -1.4f), 0.11f, run, i % 2 == 0 ? BRASS : JADE, out);
        }
        for (int i = 0, n = m.some(14, 7); i < n; i++) {
            float f = frac(rnd(i, 3) + t / (dur * 0.6f)), k = 1 - f * f, x = mix(mx + 0.9f, len, k), q = sin(PI * k) * (0.5f + 1.1f * rnd(i, 4)), a = i * 2.4f + t * 0.2f;
            scrap(m, i, x, mix(my, 0, k) + cos(a) * q, mix(mz, 0, k) + sin(a) * q, 0.62f * out * smooth(t / 2), t * 0.5f);
            line(m, x, mix(my, 0, k) + cos(a) * q, mix(mz, 0, k) + sin(a) * q, Math.min(len, x + 1.4f), mix(my, 0, k) + cos(a) * q, mix(mz, 0, k) + sin(a) * q, 0.07f, 0.01f, alpha(IRON, 0.8f * out * f), alpha(IRON, 0), false);
        }
        for (int i = 0; i < 3; i++) { float f = 1 - frac(t / 7 + i / 3f), x = mix(mx + 1, len, f); brassRing(m, x, mix(my, 0, f), mix(mz, 0, f), 1, 0, 0, 0.8f + 1.3f * f, 0.08f, out * sin(PI * f)); }
    }

    /** Lodestone Snare: a needle as long as a man falls out of the air, nails the foe to a lodestone, and four lines of force hold it down. */
    private static void snare(MagicMesh m, float t, float dur, float len) {
        float out = 1 - smooth((t - dur + 6) / 6), fly = clamp(t / 4);
        if (fly < 1) { needle(m, mix(1.7f, len, fly), 0.3f * sin(PI * fly), 0, 1, 0, 0, 1.6f, t, 1); line(m, 1.0f, 0, 0, mix(1.7f, len, fly), 0, 0, 0.02f, 0.14f, alpha(BRASS, 0), alpha(SUN, 0.9f), false); return; }
        float u = t - 4, fall = clamp(u / 5), y = mix(7.0f, 1.9f, fall * fall), ground = -1.0f, hit = clamp((u - 5) / 9);
        PaintFigure.rest(); fig(m, STONE, len, ground - 0.3f + 0.3f * ease(u / 4), 0, 0.11f * ease(u / 4), 0.35f, 0, out);
        float quiver = hit > 0 ? 0.09f * sin(u * 3.1f) * (1 - hit) : 0;
        needle(m, len + quiver, y, 0, quiver * 2, -1, 0, 4.4f, 0.6f + u * 0.02f, out);
        for (int i = 0; i < 4; i++) {
            float a = PI / 4 + i * PI / 2, ex = len + cos(a) * 2.5f, ez = sin(a) * 2.5f, up = ease((u - 5) / 4);
            if (up <= 0) continue;
            needle(m, ex, ground + 0.9f * up, ez, -cos(a) * 0.3f, -0.95f, -sin(a) * 0.3f, 1.9f, 0.6f, out);
            force(m, ex, ground + 1.8f * up, ez, len, y + 1.2f, 0, cos(a) * 0.45f, 0.45f, sin(a) * 0.45f, 0.1f, frac(u / 12 + i * 0.25f), JADE, out * up);
        }
        if (hit > 0) { ripple(m, len, ground + 0.1f, 0, 0, 1, 0, 3.0f, hit, BRASS); sparks(m, len, ground + 0.4f, 0, 2.2f, hit, m.some(16, 8), 5, SUN, GOLD); }
        for (int k = 0; k < 2; k++) { float f = frac(u / 16 + k * 0.5f), r = 2.3f * (1 - f) + 0.3f; if (u > 6) brassRing(m, len, ground + 0.12f + 0.5f * f, 0, 0, 1, 0, r, 0.035f, out * sin(PI * f)); }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float f = frac(rnd(i, 2) + u / 20), a = i * 2.4f, r = 2.4f * (1 - f) + 0.4f; if (u > 5) scrap(m, i, len + cos(a) * r, ground + 0.12f + 0.3f * f, sin(a) * r, 0.28f * out * (1 - f * f), u * 0.3f); }
    }

    /** Cardinal Volley: four needles leave from the four quarters round you, each its own colour and letter, and close on the mark. */
    private static void volley(MagicMesh m, float t, float dur, float len, float out) {
        float go = clamp(t / (0.82f * dur)), e = go * (0.4f + 0.6f * go), left = out * (go < 1 ? 1 : 0), open = 0.4f + 0.6f * ease(t / 3);
        if (t < 8) { float f = t / 8; for (int i = 0; i < 4; i++) { float a = i * PI / 2; bar(m, 1.6f, cos(a) * 0.4f, sin(a) * 0.4f, 1.6f, cos(a) * (0.6f + 1.6f * ease(f)), sin(a) * (0.6f + 1.6f * ease(f)), 0.09f * (1 - f), BRASS, 1 - f); } }
        for (int i = 0; i < 4; i++) {
            float a = i * PI / 2, c = cos(a), s = sin(a), r = (i == 2 ? 1.6f : 2.7f) * open;
            int col = i == 0 ? RED : i == 1 ? BRASS : i == 2 ? IRON : JADE;
            float q = r + 0.6f * sin(PI * e), k = 1 - e * e * e, x = 1.6f + (len - 1.6f) * e, y = c * q * k, z = s * q * k;
            float e2 = Math.min(1, e + 0.05f), q2 = r + 0.6f * sin(PI * e2), k2 = 1 - e2 * e2 * e2;
            for (int o = 0; o < 2; o++) {
                for (int j = 0; j <= 10; j++) { float h = j / 10f, f = Math.max(0, e - 0.35f * (1 - h)), qf = r + 0.6f * sin(PI * f), kf = 1 - f * f * f; m.point(1.6f + (len - 1.6f) * f, c * qf * kf, s * qf * kf, (o == 0 ? 0.62f : 0.3f) * h, alpha(o == 0 ? DARK : col, out * h * (o == 0 ? 0.6f : 1) * (1 - clamp((t - 0.82f * dur) / (0.18f * dur))))); }
                m.ribbon(SOFT, false, 0, 0.5f);
            }
            needle(m, x, y, z, (len - 0.6f) * 0.05f, c * (q2 * k2 - q * k), s * (q2 * k2 - q * k), 3.6f, a, left);
            for (int h = 0; h < 4; h++) { float g = t * 0.3f + h * PI / 2, w = (h % 2 == 0 ? 1.1f : 0.8f) * open; line(m, x - 0.8f, y, z, x - 0.8f, y + cos(g) * w, z + sin(g) * w, 0.22f, 0.01f, alpha(DARK, left), alpha(DARK, left), false); line(m, x - 0.8f, y, z, x - 0.8f, y + cos(g) * w * 0.9f, z + sin(g) * w * 0.9f, 0.14f, 0.004f, alpha(col, left), alpha(col, left), false); }
            letter(m, i, x, y + c * 1.25f - 0.45f, z + s * 1.35f, 1.15f * open * left * (1 - 0.6f * e));
        }
    }

    /** Declination Wave: the field bends aside. A fan of crooked lines sweeps out, iron and needles thrown off true. */
    private static void declination(MagicMesh m, float t, float dur, float len) {
        float out = 1 - smooth((t - dur + 7) / 7), go = ease(t / (0.55f * dur)), far = 1.6f + (len - 0.6f) * go, y = -0.55f;
        int n = m.some(18, 10);
        for (int k = 0; k < 3; k++) {
            float d = far - 1.4f * k; if (d < 1.4f) continue;
            for (int o = 0; o < 2; o++) {
                for (int i = 0; i <= n; i++) { float f = i / (float) n, a = -0.75f + 1.5f * f, q = d + 0.45f * sin(f * 14 - t * 0.9f + k * 2); m.point(cos(a) * q, y + 0.35f * sin(f * 9 + k) * go, sin(a) * q, (o == 0 ? 0.42f : 0.18f) * sin(PI * (f * 0.92f + 0.04f)), alpha(o == 0 ? (k == 1 ? DEEP : DARK) : k == 1 ? JADE : BRASS, out * (o == 0 ? 0.8f : 1) * (1 - 0.22f * k))); }
                m.ribbon(SOFT, false, 0, 0.5f);
            }
        }
        for (int i = 0; i < 7; i++) {
            float a = -0.66f + 0.22f * i;
            for (int j = 0; j <= 10; j++) { float f = j / 10f, q = 1.4f + (far - 1.4f) * f, bend = a * (0.35f + 0.65f * f) + 0.24f * sin(f * PI * 2 + 0.6f) * go; m.point(cos(bend) * q, y - 0.35f, sin(bend) * q, 0.1f * sin(PI * (f * 0.9f + 0.05f)), alpha(i % 2 == 0 ? SUN : GOLD, out)); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        for (int i = 0; i < 6; i++) {          // lines of force standing along the front, every one knocked crooked
            float a = -0.7f + 0.28f * i, lean = (i % 2 == 0 ? 0.28f : -0.22f) * go, tall = (2.0f + 0.9f * rnd(i, 4)) * smooth(t / 4);
            for (int o = 0; o < 2; o++) {
                for (int j = 0; j <= 8; j++) { float f = j / 8f, g = a + lean * sin(f * PI * 1.6f), q = far - 0.3f + 0.9f * sin(f * PI) ; m.point(cos(g) * q, -1.55f + (tall + 1.0f) * f, sin(g) * q, (o == 0 ? 0.32f : 0.15f) * (1 - 0.8f * f), alpha(o == 0 ? DARK : i % 2 == 0 ? BRASS : JADE, out * (o == 0 ? 0.7f : 1))); }
                m.ribbon(SOFT, false, 0, 0.5f);
            }
        }
        for (int i = 0; i < 5; i++) {
            float a = -0.62f + 0.31f * i, q = far + 0.5f, spin = a + (1 - go) * 0.3f + 1.0f * go * (i % 2 == 0 ? 1 : 0.55f);
            needle(m, cos(a) * q, y + 0.2f + 0.3f * (i % 2), sin(a) * q, cos(spin), 0.35f * sin(i * 2f + t * 0.4f), sin(spin), 1.5f, t * 0.3f, out * smooth(t / 3));
        }
        for (int i = 0, c = m.some(14, 7); i < c; i++) {
            float a = -0.7f + 1.4f * rnd(i, 1) + 0.25f * go, q = 1.8f + (far - 1.2f) * (0.45f + 0.55f * rnd(i, 2));
            scrap(m, i, cos(a) * q, y - 0.3f + 1.4f * rnd(i, 3) * sin(PI * clamp(t / dur)), sin(a) * q, 0.4f * out * smooth(t / 3), t * 0.45f);
        }
    }

    /** Dead Reckoning: the course is plotted first, waypoint after waypoint, then a needle as long as a boat drives down it. */
    private static void reckoning(MagicMesh m, float t, float dur, float len) {
        float out = 1 - smooth((t - dur + 5) / 5), plot = ease(t / 4), go = clamp((t - 2) / (0.48f * dur)), x = 4.2f + (len - 4.2f) * go * go * (3 - 2 * go);
        for (int i = 0, n = m.some(16, 9); i < n; i++) { float a = 1.6f + (len - 1.6f) * i / n, b = a + (len - 1.6f) / n * 0.55f; if (a > len * plot) break; bar(m, a, -0.9f, 0, b, -0.9f, 0, 0.07f, BRASS, out); }
        for (int i = 1; i <= 4; i++) {
            float a = len * i / 4; if (a > len * plot) break;
            float passed = clamp((x - a) / 3), h = 1.55f + 0.7f * passed, left = out * (1 - 0.55f * passed), turn = PI / 4 * (1 - ease((t - i * 1.5f) / 5));
            for (int k = 0; k < 4; k++) {
                float g = turn + k * PI / 2 + PI / 4, cy = cos(g) * h * 1.25f, cz = sin(g) * h * 1.25f, g0 = g + PI * 0.75f, g1 = g - PI * 0.75f, arm = h * 0.3f;
                int dk = i == 4 ? 0xFF8A1E10 : 0xFFA06A0C, lt = i == 4 ? 0xFFFF7A50 : 0xFFFFE488;
                box(m, a, cy + cos(g0) * arm, cz + sin(g0) * arm, 0.09f, 0, 0, 0, cos(g0) * arm, sin(g0) * arm, 0, -sin(g0) * 0.11f, cos(g0) * 0.11f, dk, lt, left);
                box(m, a, cy + cos(g1) * arm, cz + sin(g1) * arm, 0.09f, 0, 0, 0, cos(g1) * arm, sin(g1) * arm, 0, -sin(g1) * 0.11f, cos(g1) * 0.11f, dk, lt, left);
                float c = cos(turn + k * PI / 2), sn = sin(turn + k * PI / 2); bar(m, a, c * h * 0.55f, sn * h * 0.55f, a, c * h * 1.05f, sn * h * 1.05f, 0.08f, SUN, left);
            }
            bar(m, a - 0.45f, -0.9f, -0.45f, a + 0.45f, -0.9f, 0.45f, 0.08f, RED, out); bar(m, a - 0.45f, -0.9f, 0.45f, a + 0.45f, -0.9f, -0.45f, 0.08f, RED, out);
            if (x > a && x < len) ripple(m, a, 0, 0, 1, 0, 0, 2.4f, passed, SUN);
        }
        if (go > 0) {
            float left = go < 1 ? out : out * (1 - clamp((t - 2 - 0.48f * dur) / 6));
            for (int o = 0; o < 2; o++) line(m, Math.max(0, x - 8), 0, 0, Math.max(0, x - 1.4f), 0, 0, 0.03f, o == 0 ? 0.75f : 0.3f, alpha(o == 0 ? DARK : SUN, 0), alpha(o == 0 ? DARK : SUN, left * (o == 0 ? 0.65f : 1)), false);
            needle(m, x, 0, 0, 1, 0, 0, 5.4f, PI / 4 + t * 0.2f, left);
            if (go >= 1) { float e = clamp((t - 2 - 0.48f * dur) / 7); glint(m, len, 0, 0, 2.8f * ease(e), 8, 0, GOLD, 1 - e); }
        }
    }

    /** Meridian Lance: a globe's meridians close round your arm, open into one long spindle down the whole line, and the great needle drives through it. */
    private static void lance(MagicMesh m, float t, float dur, float len) {
        float out = 1 - smooth((t - dur + 7) / 7), wind = ease(t / 4), go = ease((t - 2) / (0.32f * dur)), tip = 2 + (len - 2) * go;
        float gx = 2.4f, gr = 1.9f * wind * (1 - clamp((t - 6) / 5));
        if (gr > 0.1f) { for (int k = 0; k < 4; k++) { float g = k * PI / 4 + t * 0.12f; brassRing(m, gx, 0, 0, 0, cos(g), sin(g), gr, 0.05f, 1); } brassRing(m, gx, 0, 0, 1, 0, 0, gr, 0.06f, 1); }
        int n = m.some(24, 12);
        for (int k = 0; k < 6; k++) {
            float g = k * PI / 3 + PI / 6 + t * 0.035f, c = cos(g), s = sin(g), thin = 1 - 0.6f * clamp((t - 0.6f * dur) / (0.4f * dur));
            for (int o = 0; o < 2; o++) {
                for (int i = 0; i <= n; i++) { float f = i / (float) n, x = 1.4f + (tip - 1.4f) * f, q = 0.5f + 1.7f * (float) Math.sqrt(Math.max(0, sin(PI * (float) Math.sqrt(f)))); m.point(x, c * q, s * q, (o == 0 ? 0.2f : 0.085f) * thin, alpha(o == 0 ? (k % 2 == 0 ? DARK : DEEP) : k % 2 == 0 ? BRASS : JADE, out * wind * (o == 0 ? 0.75f : 1))); }
                m.ribbon(SOFT, false, 0, 0.5f);
            }
        }
        for (int i = 1; i <= 4; i++) { float f = i / 5f, x = 1.4f + (len - 1.4f) * f; if (x > tip) break; float q = 0.5f + 1.7f * (float) Math.sqrt(sin(PI * (float) Math.sqrt(f))); brassRing(m, x, 0, 0, 1, 0, 0, q, 0.09f, out * 0.9f); ripple(m, x, 0, 0, 1, 0, 0, 3.0f, clamp((tip - x) / 8) * 0.999f, SUN); }
        for (int o = 0; o < 2; o++) line(m, 1.6f, 0, 0, Math.max(1.6f, tip - 4), 0, 0, o == 0 ? 0.5f : 0.2f, o == 0 ? 0.8f : 0.34f, alpha(o == 0 ? GOLD : WHITE, 0), alpha(o == 0 ? GOLD : SUN, out * (o == 0 ? 0.55f : 0.9f) * (1 - clamp((t - 0.55f * dur) / (0.3f * dur)))), false);
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, t * 0.45f); fig(m, LANCE, Math.max(2.4f + 2.6f * wind, tip - 3.0f), 0, 0, 0.1f * wind, PI / 2, 0, out);
        if (go > 0.97f) { float e = clamp((t - 2 - 0.32f * dur) / 9); glint(m, len, 0, 0, 3.4f * ease(e), 8, 0.1f, GOLD, 1 - e); ripple(m, len, 0, 0, 1, 0, 0, 3.2f, e, SUN); }
    }

    // ------------------------------------------------------------------ on the ground
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        float out = 1 - smooth((t - dur + 8) / 8);
        switch (spell) {
            case 0 -> lock(m, t, dur, r, out);
            case 2 -> chart(m, t, dur, r, out);
            case 3 -> rose(m, t, dur, r, out);
            case 6 -> drag(m, t, dur, r, out);
            case 12 -> safe(m, t, dur, r, out);
            case 13 -> storm(m, t, dur, r, out);
            case 15 -> cardinal(m, t, dur, r, out);
            default -> { return false; }
        }
        return true;
    }

    /** Useless North's mark: four needles planted round the foe, turning until they all point at it. */
    private static void lock(MagicMesh m, float t, float dur, float r, float out) {
        float in = ease(t / 7), spin = (1 - ease(t / (0.55f * dur))) * 4;
        brassRing(m, 0, 0.06f, 0, 0, 1, 0, r * in, 0.06f, out); band(m, 0, 0.05f, 0, 0, 1, 0, r * 0.72f * in, 0.14f, alpha(DEEP, 0.75f * out), false);
        for (int i = 0; i < 4; i++) {
            float a = i * PI / 2 + spin + PI / 4, c = cos(a), s = sin(a);
            needle(m, c * r * in, 0.55f, s * r * in, -c, -0.12f, -s, r * 1.5f, PI / 4, out);
            point(m, 0, 0.04f, 0, i * PI / 2 - spin, r * 0.95f * in, r * 0.14f, 0.08f, BRASS, DARK, out);
        }
        float drop = ease(t / (0.55f * dur)), shut = mix(r, 0.85f, drop), swing = spin * 2.4f;
        float fx = -m.eye(2), fz = m.eye(0), fl = Math.max(0.1f, len(fx, 0, fz)); fx /= fl; fz /= fl;
        spindle(m, 0, 3.0f + 0.1f * sin(t * 0.3f), 0, fx * sin(swing) * r * 0.9f, -cos(swing) * r * 0.9f, fz * sin(swing) * r * 0.9f, r * 0.25f * in, out);
        brassRing(m, 0, mix(3.2f, 1.1f, drop), 0, sin(spin) * 0.4f, 1, cos(spin) * 0.4f * (1 - drop), shut, 0.07f, out);
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + spin; point3(m, cos(a) * (shut + 0.55f), mix(3.2f, 1.1f, drop), sin(a) * (shut + 0.55f), -cos(a) * 0.55f, 0, -sin(a) * 0.55f, 0.17f, 0.02f, 0.3f, 0.6f, 4, 0, DARK, SUN, out); }
        if (t > 0.55f * dur) ripple(m, 0, 0.3f, 0, 0, 1, 0, r * 1.6f, (t - 0.55f * dur) / (0.3f * dur), MINT);
    }

    /** Willful Compass: small compasses wheel round you on a brass hoop, faces outward, ready to take whatever comes and send it back. */
    private static void guard(MagicMesh m, float t, float dur, float r, float out) {
        float in = ease(t / 8), turn = t * 0.07f + 3 * ease(t / 12), y = -0.3f, q = r * 0.95f * in;
        brassRing(m, 0, y, 0, 0, 1, 0, q, 0.035f, out);
        band(m, 0, -0.95f, 0, 0, 1, 0, q, 0.07f, alpha(JADE, 0.8f * out), false); brassRing(m, 0, -0.93f, 0, 0, 1, 0, q * 0.82f, 0.03f, out * 0.9f);
        for (int i = 0; i < 5; i++) {
            float a = turn + i * TAU / 5, c = cos(a), s = sin(a), bob = 0.12f * sin(t * 0.15f + i * 2);
            dial(m, MINI, c * q, y + bob, s * q, 0.4f * in * out, c, 0.12f, s, t * 0.25f + i, 1);
            for (int o = 0; o < 2; o++) { for (int k = 0; k <= 7; k++) { float f = k / 7f, g = a - 0.95f + 0.62f * f; m.point(cos(g) * q, y + bob * f, sin(g) * q, (o == 0 ? 0.17f : 0.07f) * f, alpha(o == 0 ? DARK : SUN, out * f * in)); } m.ribbon(SOFT, false, 0, 0.5f); }
            float na = a + TAU / 10; needle(m, cos(na) * q, -0.85f, sin(na) * q, cos(na), 0, sin(na), 0.8f * in, 0, out);
        }
    }

    /** Another Atlas: the foe stands on a map that unrolls under it, a marker pin bobs over its head and a dial on the map never stops pointing at it. */
    private static void chart(MagicMesh m, float t, float dur, float r, float out) {
        float in = ease(t / 9);
        PaintFigure.rest(); fig(m, MAP, 0, 0.06f, 0, r * in / 17.5f, 0.2f + t * 0.004f, 0, out);
        brassRing(m, 0, 0.12f, 0, 0, 1, 0, r * 1.3f * in, 0.04f, out);
        for (int i = 0; i < 4; i++) {
            float a = i * PI / 2 + t * 0.02f, c = cos(a), s = sin(a), f = frac(t / 24 + i * 0.25f), q = r * 1.9f - f * r * 0.8f;
            chevron(m, c * q, 0.14f, s * q, -c, -s, 0.55f, alpha(BRASS, out * in * sin(PI * f)));
            letter(m, i, c * r * 1.35f * in, 0.12f, s * r * 1.35f * in, 0.5f * in * out);
        }
        float drop = ease(t / 8), y = mix(7, 3.0f, drop) + 0.18f * sin(t * 0.18f);
        PaintFigure.rest(); fig(m, PIN, 0, y, 0, 0.09f, t * 0.09f, 0, out);
        for (int i = 0; i < 2; i++) { float a = t * 0.05f + i * PI, c = cos(a), s = sin(a); dial(m, MINI, c * r * 0.95f, 1.5f, s * r * 0.95f, 0.42f * in * out, -c, 0.35f, -s, t * 0.02f, 1); force(m, c * r * 0.95f, 1.5f, s * r * 0.95f, 0, y + 0.6f, 0, c * 0.3f, 0.5f, s * 0.3f, 0.028f, frac(t / 20 + i * 0.5f), BRASS, out * in); }
        float beat = frac(t / 30); ripple(m, 0, 0.16f, 0, 0, 1, 0, r * 1.5f, beat * 0.999f, SUN);
    }

    /** Compass Rose: the rose of the whole compass breaks out of the ground, eight raised points, and its needle swings once round. */
    private static void rose(MagicMesh m, float t, float dur, float r, float out) {
        float grow = ease(t / 8), turn = 0.8f * (1 - ease(t / 16));
        band(m, 0, 0.03f, 0, 0, 1, 0, r * 0.62f * grow, r * 0.055f, alpha(DEEP, 0.8f * out), false);
        for (int i = 0; i < 8; i++) {
            boolean big = i % 2 == 0; float a = turn + i * PI / 4, up = big ? 0.16f * r : 0.1f * r;
            point(m, 0, big ? 0.06f : 0.04f, 0, a, r * (big ? 1 : 0.62f) * ease((t - (big ? 0 : 3)) / 7), r * (big ? 0.15f : 0.11f) * grow, Math.min(0.55f, up) * grow, big ? BRASS : MINT, big ? DARK : DEEP, out);
        }
        brassRing(m, 0, 0.14f, 0, 0, 1, 0, r * 0.62f * grow, r * 0.012f, out); brassRing(m, 0, 0.1f, 0, 0, 1, 0, r * 0.96f * grow, r * 0.008f + 0.01f, out);
        for (int i = 0, n = m.some(32, 16); i < n; i++) { float a = turn + i * TAU / n, c = cos(a), s = sin(a), q = r * 0.96f * grow; bar(m, c * q, 0.11f, s * q, c * (q - r * (i % 4 == 0 ? 0.12f : 0.06f)), 0.11f, s * (q - r * (i % 4 == 0 ? 0.12f : 0.06f)), r * 0.008f + 0.008f, SUN, out); }
        if (r > 3) { for (int i = 0; i < 4; i++) { float a = turn + i * PI / 2; letter(m, i, cos(a) * r * 1.08f, 0.1f, sin(a) * r * 1.08f, 0.95f * grow * out); } }
        float e = t / dur; ripple(m, 0, 0.3f, 0, 0, 1, 0, r * 1.15f, e * 1.4f, SUN);
        for (int i = 0; i < 8; i++) { float a = turn + i * PI / 4, q = r * (i % 2 == 0 ? 0.98f : 0.6f), h = (r < 3 ? (i % 2 == 0 ? 2.9f : 1.9f) : (i % 2 == 0 ? 2.2f : 1.3f)) * span(t, 3, 8, dur * 0.55f, dur * 0.85f); if (h > 0.1f) line(m, cos(a) * q, 0, sin(a) * q, cos(a) * q, h, sin(a) * q, r < 3 ? 0.17f : 0.13f, 0.01f, alpha(GOLD, out), alpha(SUN, 0), false); }
    }

    /** Magnet Draw's pull on the ground: chevrons and torn iron running from the foe back towards you (-x). */
    private static void drag(MagicMesh m, float t, float dur, float r, float out) {
        float in = ease(t / 5);
        for (int i = 0; i < 5; i++) { float f = frac(t / 14 + i / 5f), x = r * 1.3f - f * r * 2.9f; chevron(m, x, 0.08f, 0, -1, 0, r * 0.62f, alpha(i % 2 == 0 ? BRASS : GOLD, out * in * sin(PI * f))); }
        for (int s = -1; s <= 1; s += 2) {
            force(m, r * 0.9f, 0.1f, s * r * 0.35f, -r * 1.8f, 0.3f, s * r * 0.7f, 0, 0.3f, s * r * 0.55f, 0.06f, frac(t / 9), JADE, out * in);
            force(m, r * 0.3f, 1.9f, 0, -r * 1.8f, 0.5f, s * r * 0.3f, 0, 0.5f, s * r * 0.4f, 0.045f, frac(t / 9 + 0.5f), BRASS, out * in);
        }
        for (int i = 0; i < 3; i++) { float f = frac(t / 8 + i / 3f); brassRing(m, r * 0.6f - f * r * 2.2f, 1.0f, 0, 1, 0, 0, r * (0.5f + 0.55f * f), 0.07f, out * in * sin(PI * f)); }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float f = frac(rnd(i, 7) + t / 18), x = r * 1.2f - f * r * 2.6f, z = (rnd(i, 8) - 0.5f) * r * 2; scrap(m, i, x, 0.15f + 0.9f * sin(PI * f) * rnd(i, 9), z * (1 - f * 0.6f), 0.34f * out * sin(PI * f), t * 0.4f); }
    }

    /** Safe Bearing: a north star opens high over you, every needle on the ground turns to point home, and green life rises along the ways in. */
    private static void safe(MagicMesh m, float t, float dur, float r, float out) {
        float in = ease(t / 9), y = 3.7f;
        brassRing(m, 0, 0.07f, 0, 0, 1, 0, r * in, 0.07f, out); band(m, 0, 0.05f, 0, 0, 1, 0, r * 0.93f * in, 0.2f, alpha(DEEP, 0.7f * out), false); band(m, 0, 0.09f, 0, 0, 1, 0, 1.3f, 0.1f, alpha(JADE, out), false);
        for (int i = 0; i < 8; i++) {
            float a = i * PI / 4, c = cos(a), s = sin(a), swing = (1 - ease((t - 3) / (0.4f * dur))) * 2.6f, da = a + PI + swing;
            needle(m, c * r * 0.78f * in, 0.22f, s * r * 0.78f * in, cos(da), 0, sin(da), 1.5f, PI / 4, out);
            for (int k = 0; k < 4; k++) { float f = frac(k / 4f + t / 20), q = r * 0.66f * (1 - f) + 1.3f * f; bar(m, c * q, 0.1f, s * q, c * (q - 0.35f), 0.1f, s * (q - 0.35f), 0.07f, JADE, out * in * sin(PI * f)); }
        }
        PaintFigure.rest(); fig(m, STAR, 0, y + 0.12f * sin(t * 0.2f), 0, 0.062f * in * out, (float) Math.atan2(m.eye(0), m.eye(2)), 0, 1);
        m.halo(0, y, 0, 0.6f, 1.7f * in, alpha(SUN, 0.55f * out));
        for (int k = 0; k < 6; k++) { float a = k * TAU / 6 + t * 0.04f; line(m, 0, y - 0.4f, 0, cos(a) * r * 0.55f, 0.1f, sin(a) * r * 0.55f, 0.02f, 0.17f, alpha(SUN, 0.75f * out * in), alpha(JADE, 0), false); }
        for (int i = 0, n = m.some(14, 8); i < n; i++) {
            float f = frac(rnd(i, 1) + t / 26), a = i * 2.39996f, q = 1.4f + (r * 0.75f - 1.4f) * rnd(i, 2), py = 0.3f + 2.2f * f, s = 0.26f * sin(PI * f) * out;
            if (s < 0.04f) continue;
            s *= smooth((len(cos(a) * q - m.eye(0), py - m.eye(1), sin(a) * q - m.eye(2)) - 2.2f) / 2.5f); if (s < 0.04f) continue;
            float cx = cos(a) * q, cz = sin(a) * q, ex = m.eye(0) - cx, ez = m.eye(2) - cz, l = Math.max(0.01f, len(ex, 0, ez)), sx = -ez / l * s, sz = ex / l * s;
            for (int o = 0; o < 2; o++) { float k = o == 0 ? 1.25f : 1, w = s * (o == 0 ? 0.55f : 0.3f); int col = o == 0 ? 0xFF0A5A28 : 0xFF6CFF8C; line(m, cx - sx * k, py, cz - sz * k, cx + sx * k, py, cz + sz * k, w, w, col, col, false); line(m, cx, py - s * k, cz, cx, py + s * k, cz, w, w, col, col, false); }
        }
    }

    /** Magnetic Storm: a whirl of loose needles and torn iron over a dial gone mad; every half second it strikes. */
    private static void storm(MagicMesh m, float t, float dur, float r, float out) {
        float in = ease(t / 10), turn = t * 0.13f;
        brassRing(m, 0, 0.08f, 0, 0, 1, 0, r * in, 0.08f, out); band(m, 0, 0.05f, 0, 0, 1, 0, r * 0.9f * in, 0.3f, alpha(DEEP, 0.65f * out), false);
        for (int i = 0; i < 8; i++) point(m, 0, 0.06f, 0, i * PI / 4 - turn * 0.7f, r * (i % 2 == 0 ? 0.85f : 0.55f) * in, r * 0.08f, 0.1f, BRASS, DARK, out * 0.9f);
        for (int i = 0, n = m.some(13, 8); i < n; i++) {
            float q = r * (0.3f + 0.66f * rnd(i, 1)) * in, a = turn * (1.5f - q / r * 0.7f) * (0.8f + 0.4f * rnd(i, 2)) + i * 2.39996f, y = 0.5f + 3.0f * rnd(i, 3) + 0.4f * sin(t * 0.17f + i);
            float wild = sin(t * (0.21f + 0.1f * rnd(i, 4)) + i * 3), c = cos(a), s = sin(a);
            needle(m, c * q, y, s * q, -s + c * wild * 0.6f, wild * 0.45f, c + s * wild * 0.6f, 2.3f, t * 0.4f + i, out * smooth(t / 5 - i * 0.05f));
            for (int o = 0; o < 2; o++) { for (int k = 0; k <= 5; k++) { float f = k / 5f, g = a - 0.75f * (1 - f); m.point(cos(g) * q, y, sin(g) * q, (o == 0 ? 0.16f : 0.06f) * f, alpha(o == 0 ? DARK : i % 3 == 0 ? JADE : SUN, out * in * f * (o == 0 ? 0.55f : 0.9f))); } m.ribbon(SOFT, false, 0, 0.5f); }
        }
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float q = r * (0.2f + 0.7f * rnd(i, 5)) * in, a = turn * 1.3f + i * 2.1f; scrap(m, i, cos(a) * q, 0.3f + 2.4f * frac(rnd(i, 6) + t / 40), sin(a) * q, 0.45f * out, t * 0.3f); }
        for (int k = 0; k < 3; k++) { float g = turn * 1.8f + k * TAU / 3; for (int o = 0; o < 2; o++) { for (int i = 0; i <= 14; i++) { float f = i / 14f, a = g + 3.4f * f, q = r * (0.25f + 0.72f * f) * in; m.point(cos(a) * q, 0.2f + 3.2f * f, sin(a) * q, (o == 0 ? 0.24f : 0.08f) * sin(PI * (f * 0.9f + 0.05f)), alpha(o == 0 ? DEEP : JADE, out * (o == 0 ? 0.5f : 0.85f))); } m.ribbon(SOFT, false, 0, 0.5f); } }
        float beat = frac(t / 10); int bolt = (int) (t / 10);
        ripple(m, 0, 0.2f, 0, 0, 1, 0, r, beat * 0.999f, SUN);
        if (beat < 0.45f) for (int k = 0; k < 3; k++) { float a = rnd(bolt, k) * TAU, q = r * (0.3f + 0.6f * rnd(bolt + 7, k)) * in; arc(m, 0, 3.6f, 0, cos(a) * q, 0.1f, sin(a) * q, 8, 0.6f, 0.07f, bolt * 3 + k, 1, out * (1 - beat / 0.45f), DARK, BRASS, SUN); }
        m.halo(0, 3.6f, 0, 0.5f, 1.1f * in, alpha(GOLD, 0.5f * out));
    }

    /** Cardinal Burst: all four points fire at once. A great lance runs out to each quarter and its letter stands up where it stops. */
    private static void cardinal(MagicMesh m, float t, float dur, float r, float out) {
        float go = ease((t - 2) / 8), e = clamp((t - 2) / (dur * 0.6f));
        dial(m, DIAL, 0, 0.08f, 0, 1.7f * ease(t / 3), 0, 1, 0, 9 * (1 - ease(t / 6)), out);
        for (int i = 0; i < 4; i++) {
            float a = i * PI / 2, c = cos(a), s = sin(a), far = 1.4f + (r - 1.4f) * go;
            int col = i == 0 ? RED : i == 1 ? BRASS : i == 2 ? IRON : JADE;
            point(m, 0, 0.05f, 0, a, far * 1.05f, 0.85f, 0.3f, col, blend(col, DARK, 0.65f), out);
            PaintFigure.rest(); PaintFigure.bend(0, 0, 0, PI / 4); fig(m, LANCE, c * (far - 1.6f), 0.55f, s * (far - 1.6f), 0.055f * ease(t / 3), (float) Math.atan2(c, s), 0, out);
            letter(m, i, c * (r + 0.4f), -0.9f + 3.2f * ease((t - 8) / 6), s * (r + 0.4f), 1.5f * ease((t - 7) / 5) * out);
            if (t > 2) { line(m, c * 1.2f, 0.5f, s * 1.2f, c * far, 0.55f, s * far, 0.05f, 0.45f, alpha(col, 0), alpha(col, out * (1 - e)), false);
                for (int k = -1; k <= 1; k += 2) line(m, c * far * 0.3f - s * 0.45f * k, 0.6f, s * far * 0.3f + c * 0.45f * k, c * far - s * 0.3f * k, 0.6f, s * far + c * 0.3f * k, 0.01f, 0.07f, alpha(SUN, 0), alpha(SUN, out * (1 - e)), false); }
            if (t > 8) line(m, c * (r + 0.4f), -0.9f, s * (r + 0.4f), c * (r + 0.4f), -0.9f + 3.2f * ease((t - 8) / 6), s * (r + 0.4f), 0.3f, 0.05f, alpha(col, out * 0.9f), alpha(SUN, 0), false);
            float b = a + PI / 4; point(m, 0, 0.04f, 0, b, r * 0.45f * go, 0.3f, 0.12f, BRASS, DARK, out);
        }
        if (t > 3) { ripple(m, 0, 0.35f, 0, 0, 1, 0, r, clamp((t - 3) / 14), SUN); ripple(m, 0, 0.9f, 0, 0, 1, 0, r * 0.75f, clamp((t - 7) / 14), BRASS); }
        brassRing(m, 0, 0.07f, 0, 0, 1, 0, r * go, 0.07f, out * 0.8f);
        sparks(m, 0, 0.8f, 0, r * 0.6f, clamp((t - 2) / 16), m.some(24, 10), 9, SUN, GOLD);
    }

    // ------------------------------------------------------------------ round a body
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        float out = 1 - smooth((t - dur + 6) / 6);
        switch (spell) {
            case 0 -> array(m, t, dur, p, out);
            case 1 -> { if (dur > 60) guard(m, t, dur, p, out); else turned(m, t, dur, p, out); }          // the guard stays for seconds, a bent shot for a blink
            case 2 -> atlas(m, t, dur, out);
            case 3 -> swing(m, t, dur, out);
            case 4 -> prick(m, t, dur, p);
            case 7 -> heading(m, t, dur, p, out);
            case 9 -> cross(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    /** Useless North: the compasses hang in an arc behind your shoulders; their needles spin and all come to the same bearing (+x). p is how many. */
    private static void array(MagicMesh m, float t, float dur, float p, float out) {
        int n = Math.max(3, Math.min(6, Math.round(p * 2)));          // rows send half the needle count: a burst size stops at 4
        for (int k = 0; k < n; k++) {
            float f = k / (n - 1f) - 0.5f, a = f * 2.9f, in = ease((t - k * 0.8f) / 7), x = -0.55f, y = 0.25f + 1.35f * cos(a), z = sin(a) * 2.1f;
            float r = 0.66f * in * out; if (r < 0.05f) continue;
            float swing = (1 - ease((t - 3) / 14)) * (7 + k) + 0.12f * sin(t * 0.8f + k) * clamp(1 - t / 24);
            dial(m, MINI, x, y - 0.5f * (1 - in), z, r, -1, 0.06f, 0, swing, 1);
            brassRing(m, x - 0.05f, y - 0.5f * (1 - in), z, 1, 0, 0, r * 1.25f, 0.025f, out);
            m.halo(x, y, z, 0.3f, r * 1.9f, alpha(GOLD, 0.35f * out));
            if (t > 6) line(m, x + 0.2f, y, z, x + 2.8f, y * 0.8f, z * 0.85f, 0.05f, 0.008f, alpha(SUN, 0.85f * out * span(t, 6, 10, dur - 10, dur)), alpha(JADE, 0), false);
        }
    }

    /** Willful Compass bends a shot: a dial snaps open on it, and the path is wrenched round and thrown back. */
    private static void turned(MagicMesh m, float t, float dur, float p, float out) {
        float e = clamp(t / dur), open = ease(e * 3), ex = m.eye(0), ey = m.eye(1), ez = m.eye(2), l = Math.max(0.1f, len(ex, ey, ez));
        dial(m, DIAL, 0, 0, 0, p * 0.95f * open * out, ex / l, ey / l * 0.5f + 0.3f, ez / l, 0.6f + PI * ease(e * 1.8f) * 1.7f, 1);
        axes(ex, ey, ez);
        float ux = F[3], uy = F[4], uz = F[5], vx = F[6], vy = F[7], vz = F[8], head = ease(e * 1.6f);
        for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= 14; i++) { float f = i / 14f, a = -0.6f + 4.4f * head * f, q = p * 1.45f; m.point((ux * cos(a) + vx * sin(a)) * q, (uy * cos(a) + vy * sin(a)) * q, (uz * cos(a) + vz * sin(a)) * q, (o == 0 ? 0.26f : 0.11f) * f * p, alpha(o == 0 ? DARK : SUN, out * f)); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        float a = -0.6f + 4.4f * head, q = p * 1.45f;
        needle(m, (ux * cos(a) + vx * sin(a)) * q, (uy * cos(a) + vy * sin(a)) * q, (uz * cos(a) + vz * sin(a)) * q, -ux * sin(a) + vx * cos(a), -uy * sin(a) + vy * cos(a), -uz * sin(a) + vz * cos(a), 1.8f * p, 0, out);
        glint(m, 0, 0, 0, 2.0f * p * ease(e * 2), 8, e, GOLD, 1 - e);
        ripple(m, 0, 0, 0, ex, ey, ez, 2.2f * p, e * 1.3f, JADE);
    }

    /** Another Atlas, at your side: the open map rides at your left shoulder with the compass over it, needle on the charted bearing. */
    private static void atlas(MagicMesh m, float t, float dur, float out) {
        float in = ease(t / 9) * out, x = 0.25f, y = 0.25f + 0.07f * sin(t * 0.11f), z = -1.55f;
        PaintFigure.rest(); fig(m, MAP, x, y, z, 0.036f * in, PI / 2, -0.55f, 1);
        dial(m, MINI, x + 0.05f, y + 0.55f, z, 0.34f * in, -0.55f, 0.75f, 0.3f, 0.5f * sin(t * 0.06f), 1);
        brassRing(m, x, y + 0.5f, z, 0.1f, 1, 0, 0.62f * in, 0.022f, out);
        for (int i = 0; i < 3; i++) { float a = t * 0.08f + i * TAU / 3; point3(m, x + cos(a) * 0.62f * in, y + 0.5f, z + sin(a) * 0.62f * in, 0, 0.22f, 0, 0.07f * in, 0.01f, 0.5f, 1, 4, 0, DARK, SUN, out); }
        if (t < 16) { float e = t / 16; glint(m, x, y + 0.5f, z, 1.3f * ease(e), 8, 0, GOLD, 1 - e); }
    }

    /** Compass Rose: every needle round you swings at once to point out at a foe. */
    private static void swing(MagicMesh m, float t, float dur, float out) {
        float in = ease(t / 6), fire = clamp((t - 0.55f * dur) / (0.3f * dur));
        for (int i = 0; i < 8; i++) {
            float a = i * PI / 4, lock = ease((t - 5) / 7), over = t > 12 ? 0.28f * sin((t - 12) * 1.5f) * clamp(1 - (t - 12) / 8) : 0, d = a + (1 - lock) * (2.6f + 0.4f * (i % 3)) + over;
            float q = 1.75f * in + 3.4f * fire * fire, c = cos(a), s = sin(a), y = 0.15f + 0.3f * (i % 2);
            needle(m, c * q, y, s * q, cos(d), 0, sin(d), 1.45f * in, 0, out * (1 - fire * fire));
            if (fire > 0) line(m, c * (q - 2.4f * fire), y, s * (q - 2.4f * fire), c * q, y, s * q, 0.02f, 0.13f, alpha(SUN, 0), alpha(BRASS, out * (1 - fire)), false);
        }
        for (int o = 0; o < 2; o++) { float spin = o == 0 ? t * 0.2f : -t * 0.2f; for (int i = 0; i < 4; i++) { float a = spin + i * PI / 2; for (int k = 0; k <= 5; k++) { float g = a + k * 0.17f; m.point(cos(g) * 1.75f * in, o == 0 ? -0.2f : 0.55f, sin(g) * 1.75f * in, 0.07f * sin(PI * (k + 0.5f) / 6), alpha(o == 0 ? BRASS : JADE, out * (1 - fire))); } m.ribbon(SOFT, false, 0, 0.5f); } }
        if (t > 11) ripple(m, 0, 0.25f, 0, 0, 1, 0, 3.4f, (t - 11) / 12, SUN);
    }

    /** Needle Flick lands: a tall compass needle snaps upright out of the mark and quivers, the needle itself stuck under it in a sharp flash. */
    private static void prick(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), out = 1 - smooth((e - 0.7f) / 0.3f), q = 0.35f * sin(t * 2.6f) * (1 - e), up = ease(e * 3.5f), lean = 0.7f * sin(t * 1.3f) * (1 - e);
        float fx = -m.eye(2), fz = m.eye(0), fl = Math.max(0.1f, len(fx, 0, fz)); fx /= fl; fz /= fl;
        needle(m, -0.55f * p, 0.25f * p + q * 0.4f, q, 1, -0.45f + q, -q, 1.8f * p, PI / 4, out);
        spindle(m, 0, 1.2f * p * up, 0, fx * sin(lean) * 1.9f * p * up, cos(lean) * 1.9f * p * up, fz * sin(lean) * 1.9f * p * up, 0.42f * p * up, out);
        glint(m, 0, 0, 0, 2.5f * p * ease(e * 3), 4, 0.15f, GOLD, 1 - e * e);
        glint(m, 0, 0, 0, 1.5f * p * ease(e * 3), 4, 0.15f + PI / 4, JADE, 1 - e * e);
        brassRing(m, 0, 0.3f, 0, m.eye(0), m.eye(1), m.eye(2), 1.7f * p * ease(e * 2), 0.22f * (1 - e) + 0.03f, 1 - e);
        sparks(m, 0, 0, 0, 1.8f * p, e, m.some(14, 7), 3, SUN, GOLD);
    }

    /** True Heading: the dial under your feet swings and settles on north (where you look), the star rides over your head, and the way ahead runs gold. */
    private static void heading(MagicMesh m, float t, float dur, float p, float out) {
        float in = ease(t / 8), swing = (1 - ease(t / 20)) * 7 + (t < 34 ? 0.25f * sin(t * 0.9f) * clamp(1 - t / 34) : 0), ground = -0.93f;
        dial(m, DIAL, 0, ground, 0, 1.55f * p * in * out, 0, 1, 0, swing, 1);
        PaintFigure.rest(); fig(m, STAR, 0, 1.75f + 0.08f * sin(t * 0.13f), 0, 0.028f * in * out, (float) Math.atan2(m.eye(0), m.eye(2)), 0, 1);
        m.halo(0, 1.75f, 0, 0.3f, 0.75f * in, alpha(SUN, 0.45f * out));
        for (int i = 0; i < 4; i++) { float f = frac(t / 16 + i / 4f); chevron(m, 1.7f + 2.6f * f, ground + 0.02f, 0, 1, 0, 0.75f * p, alpha(i % 2 == 0 ? BRASS : GOLD, out * in * sin(PI * f))); }
        for (int s = -1; s <= 1; s += 2) {
            float bob = 0.1f * sin(t * 0.2f + s), z = s * 0.95f;
            needle(m, 0.2f, -0.15f + bob, z, 1, 0, 0, 1.25f * in, t * 0.12f * s, out);
            line(m, -1.5f - 0.3f * sin(t * 0.5f + s), -0.15f + bob, z, -0.35f, -0.15f + bob, z, 0.01f, 0.09f, alpha(SUN, 0), alpha(BRASS, 0.9f * out * in), false);
        }
        if (t < 34) { float e = t / 34; letter(m, 0, 3.4f, -0.2f + 0.5f * ease(e * 2), 0, 1.3f * ease(e * 3) * (1 - smooth((e - 0.75f) * 4))); ripple(m, 0, ground + 0.1f, 0, 0, 1, 0, 3.4f * p, e * 1.3f, SUN); }
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float f = frac(t / 30 + i / (float) n), a = i * 2.4f + t * 0.03f; point3(m, cos(a) * 1.3f, ground + 2.0f * f, sin(a) * 1.3f, 0, 0.3f * sin(PI * f), 0, 0.06f, 0.01f, 0.5f, 1, 4, t * 0.1f, DARK, SUN, out); }
    }

    /** Cardinal Volley lands: a needle strikes in from each quarter and a great needle of light stands up out of the foe, the four letters round it. */
    private static void cross(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), in = ease(e * 4), out = 1 - smooth((e - 0.7f) / 0.3f), q = p * mix(2.6f, 0.65f, in);
        for (int i = 0; i < 4; i++) {
            float a = i * PI / 2 + 0.35f, c = cos(a), s = sin(a);
            int col = i == 0 ? RED : i == 1 ? BRASS : i == 2 ? IRON : JADE;
            needle(m, c * q, 0.1f, s * q, -c, 0, -s, 1.7f * p, PI / 4, out);
            bar(m, 0, 0.1f, 0, c * 2.4f * p * in, 0.1f, s * 2.4f * p * in, 0.24f * p * (1 - e * e), col, 1 - e * e);
            letter(m, i, c * 2.4f * p * in, 0.2f + 0.8f * p * in, s * 2.4f * p * in, 0.55f * p * in * out);
        }
        spindle(m, 0, 0.3f + 1.7f * p * in, 0, 0.001f, 1.9f * p * in, 0, 0.45f * p, 1 - e * e * e);
        glint(m, 0, 0.1f, 0, 1.8f * p * in, 8, 0.35f, GOLD, 1 - e);
        axes(m.eye(0), m.eye(1), m.eye(2)); float ux = F[3], uy = F[4], uz = F[5], vx = F[6], vy = F[7], vz = F[8], a0 = vy < 0 ? -1 : 1;
        for (int i = 0; i < 4; i++) {
            float a = i * PI / 2, c = cos(a), s = sin(a) * a0, q0 = 0.5f * p, q1 = (i == 0 ? 2.4f : 2.1f) * p * in, dx = ux * c + vx * s, dy = uy * c + vy * s, dz = uz * c + vz * s;
            int col = i == 0 ? BRASS : i == 1 ? RED : i == 2 ? IRON : JADE;
            bar(m, dx * q0, 1.2f + dy * q0, dz * q0, dx * q1, 1.2f + dy * q1, dz * q1, 0.3f * p * (1 - e * e), col, 1 - e * e);
        }
        ripple(m, 0, -0.7f, 0, 0, 1, 0, 2.6f * p, e * 1.2f, SUN);
    }
}
