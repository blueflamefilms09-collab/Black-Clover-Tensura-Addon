package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Steel Magic: heavy pieces, black where they come from the forge and bright where they were ground. They are shoved together, thrown, and in the end they bend and break. */
final class SteelSpells extends MagicArt {
    private static final String[] PAGES = {"klaus_piercing_lance", "klaus_spiral_lance", "klaus_castle_wall", "klaus_thunder_arrow", "returning_lance", "steel_chariot", "iron_maiden", "steel_shot", "obsidian_shot", "steel_spikes", "steel_needle", "steel_strike", "lance_vault", "steel_coffin", "restraining_steel", "steel_plating", "lance_downpour", "steel_blade_storm", "thousand_lances", "ultimate_steel"};
    static final int OWN = picture("magic_own_steel"), KIT = picture("magic_kit_steel");
    private static final PaintFigure PIERCE = new PaintFigure("steel_pierce", KIT), DRILL = new PaintFigure("steel_drill", KIT), SLAB = new PaintFigure("steel_slab", KIT), LANCE = new PaintFigure("steel_lance", KIT), DART = new PaintFigure("steel_dart", KIT), BLADE = new PaintFigure("steel_blade", KIT), SPIKE = new PaintFigure("steel_spike", KIT), BALL = new PaintFigure("steel_ball", KIT), ARROW = new PaintFigure("steel_arrow", KIT), WING = new PaintFigure("steel_wing", KIT),
        TWIN = new PaintFigure("steel_return", KIT), CHARIOT = new PaintFigure("steel_chariot", KIT), BAR = new PaintFigure("steel_bar", KIT), CAP = new PaintFigure("steel_cap", KIT), BITS = new PaintFigure("steel_bits", KIT);
    private static final int WHITE = 0xFFFFFFFF, HOT = 0xFFFFF2C0, FIRE = 0xFFFF9A2C, EMBER = 0xFFB83A0C, SOIL = 0xFF5A3A22, DUST = 0xFFB9A88E, SMOG = 0xFF6A6E78, AZURE = 0xFF34B0FF, FROST = 0xFFD8F6FF, NAVY = 0xFF0C2F7E;
    private static final int PLATE = 0, SPLINTER = 1, RIVET = 2, STUMP = 3, TURF = 4, CLOD = 5, CURL = 6, SWARF = 7;
    private static final float TAU = 6.2832f, PI = 3.1416f, U = 0.0625f;
    /** Height of the ground: a cast is seen from the hand, a zone from the ground. */
    private static float G = -1.48f;
    /** Both arms, right and left: the end of the hand, his left, up the arm, the front of the arm. */
    static final float[][][] ARM = {{{0.7f, -0.1f, 0.3f}, {0, 0, -1}, {-1, 0, 0}, {0, 1, 0}}, {{0.7f, -0.1f, -0.3f}, {0, 0, -1}, {-1, 0, 0}, {0, 1, 0}}};

    @Override String[] pages() { return PAGES; }
    @Override float blow(int spell, float dur) { return switch (spell) { case 1 -> 7; case 2 -> 3; case 3 -> 4; case 5 -> 6; case 6 -> 7.4f; case 11 -> 3.4f; case 13 -> 5; case 19 -> dur > RELEASE ? RELEASE : -1; default -> -1; }; }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        G = -1.48f; m.sprite(SOFT, false, 0, -1.6f, 0, 0.02f, 0, 0x10000000); if (t <= 0 || t >= dur) return true;
        switch (spell) { case 0 -> pierce(m, t, dur, len); case 1 -> spiral(m, t, dur, len); case 3 -> thunder(m, t, dur, len); case 4 -> twin(m, t, dur, len); case 5 -> chariot(m, t, dur, len); case 9 -> spikes(m, t, dur, len); case 11 -> strike(m, t, dur); case 12 -> vault(m, t, dur);
            case 7, 8, 10, 17, 18 -> { G = -60; switch (spell) { case 7 -> shots(m, t, dur, len); case 8 -> cannon(m, t, dur, len); case 10 -> needle(m, t, dur, len); case 17 -> blades(m, t, dur, len); default -> lances(m, t, dur, len); } }      // along the look: the ground may be anywhere
            default -> { return false; } } return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float p) {
        G = 0.02f; m.sprite(SOFT, false, 0, -0.1f, 0, 0.02f, 0, 0x10000000); if (t <= 0 || t >= dur) return true;
        switch (spell) { case 2 -> castle(m, t, dur); case 6 -> cage(m, t, dur); case 12 -> landing(m, t, dur); case 13 -> coffin(m, t, dur); case 14 -> bars(m, t, dur, p); case 15 -> { plating(m, t, dur); OwnEye.calm(m, t, dur); } case 16 -> downpour(m, t, dur, p); case 19 -> fortress(m, t, dur, p);
            default -> { return false; } } return true;
    }

    // ------------------------------------------------------------------ what every page uses
    static boolean own(MagicMesh m, float eyeY) { return Math.abs(m.eye(0)) < 1 && Math.abs(m.eye(2)) < 1 && Math.abs(m.eye(1) - eyeY) < 1; }
    /** Runs a little too far and comes back: something heavy that stops. */
    private static float slam(float k) { return k <= 0 ? 0 : k >= 1 ? 1 : 1 - (1 - k) * (1 - k) * cos(k * 6); }
    private static float len(float a, float b, float c) { return (float) Math.sqrt(a * a + b * b + c * c); }
    /** One piece of a model, {@code off} blocks along its own length from x, y, z; it points along +x, pitched up, turned to the left, rolled. */
    private static void piece(MagicMesh m, PaintFigure f, int j, float x, float y, float z, float off, float size, float roll, float yaw, float pitch) { if (size < 0.004f) return; PaintFigure.bend(j, roll, yaw, pitch); f.part(m, j, x + off * cos(pitch) * cos(yaw), y + off * sin(pitch) * cos(yaw), z - off * sin(yaw), size); }
    /** The same along a direction of length one. */
    private static void aimed(MagicMesh m, PaintFigure f, float x, float y, float z, float size, float roll, float dx, float dy, float dz) { piece(m, f, 0, x, y, z, 0, size, roll, (float) Math.asin(Math.max(-1, Math.min(1, -dz))), (float) Math.atan2(dy, dx)); }
    /** One bright scratch from a to b, turned to the eye. */
    private static void line(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float w0, float w1, int c0, int c1) {
        float dx = bx - ax, dy = by - ay, dz = bz - az, ex = m.eye(0) - ax, ey = m.eye(1) - ay, ez = m.eye(2) - az, x = dy * ez - dz * ey, y = dz * ex - dx * ez, z = dx * ey - dy * ex, l = Math.max(1e-4f, len(x, y, z)); x /= l; y /= l; z /= l;
        m.node(ax - x * w0, ay - y * w0, az - z * w0, .5f, .5f, c0); m.node(ax + x * w0, ay + y * w0, az + z * w0, .5f, .5f, c0); m.node(bx - x * w1, by - y * w1, bz - z * w1, .5f, .5f, c1); m.node(bx + x * w1, by + y * w1, bz + z * w1, .5f, .5f, c1); m.net(SOFT, false, 2);
    }
    /** One spark, q ticks old, thrown at vx, vy, vz: white, orange, dark red; it falls, jumps once off the ground and is out. */
    private static void spark(MagicMesh m, float x, float y, float z, float vx, float vy, float vz, float q, float life, float w) {
        if (q <= 0 || q >= life) return; float k = q / life, b = Math.max(0, q - 0.9f), drag = 1 - 0.35f * k, y1 = y + vy * q - 0.035f * q * q, y0 = y + vy * b - 0.035f * b * b; if (y1 < G) y1 = G + 0.35f * (G - y1); if (y0 < G) y0 = G + 0.35f * (G - y0);
        line(m, x + vx * b * drag, y0, z + vz * b * drag, x + vx * q * drag, y1, z + vz * q * drag, w * 0.2f, w * (1 - 0.6f * k), k < 0.5f ? FIRE : EMBER, k < 0.35f ? HOT : k < 0.7f ? FIRE : EMBER);
    }
    /** A sheaf of sparks out of one place, along dx, dy, dz. */
    private static void sparks(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float wild, float q, int many, int few, float w, int salt) {
        if (q <= 0 || q > 13) return; for (int i = 0, n = m.some(many, few); i < n; i++) { float s = 0.35f + 0.9f * rnd(i, salt); spark(m, x, y, z, dx * s + wild * (rnd(i, salt + 1) - 0.5f), dy * s + wild * (rnd(i, salt + 2) - 0.4f), dz * s + wild * (rnd(i, salt + 3) - 0.5f), q - 1.2f * rnd(i, salt + 4), 5 + 7 * rnd(i, salt + 5), w * (0.6f + 0.8f * rnd(i, salt + 6))); }
    }
    /** A piece with weight, q ticks after it was knocked off: flies, falls, hops once, lies; it sinks when {@code end} runs from 0 to 1. */
    private static void bit(MagicMesh m, int kind, float x, float y, float z, float vx, float vy, float vz, float q, float size, float end, int salt) {
        if (q <= 0 || end >= 1) return; float h = y - G - 0.05f, land = (vy + (float) Math.sqrt(Math.max(0, vy * vy + 0.18f * h))) / 0.09f, f = Math.min(q, land), hop = clamp((q - land) / 4), py = y + vy * f - 0.045f * f * f + 0.6f * size * 4 * hop * (1 - hop) * (q > land ? 1 : 0), go = f + 1.6f * ease((q - land) / 4), spin = f + 1.2f * smooth((q - land) / 3);
        PaintFigure.bend(kind, spin * (0.5f * rnd(salt, 1) - 0.2f) + salt, spin * 0.3f * rnd(salt, 2) + salt * 2, spin * (0.6f * rnd(salt, 3) - 0.3f)); BITS.part(m, kind, x + vx * go, py - 0.4f * end * end - 0.05f * end, z + vz * go, size * U * 4 * Math.min(1, q));
    }
    /** A burst of pieces: bits of steel out of one place, to all sides or along ax, az. */
    private static void bits(MagicMesh m, float x, float y, float z, float ax, float ay, float az, float wild, float q, int many, int few, float size, float end, boolean earth, int salt) {
        if (q <= 0) return; for (int i = 0, n = m.some(many, few); i < n; i++) { float a = TAU * (i + 0.8f * rnd(i, salt)) / n, s = 0.3f + 0.8f * rnd(i, salt + 1); int kind = earth ? i % 3 == 0 ? TURF : CLOD : i % 5 == 4 ? RIVET : i % 5 == 3 ? SWARF : i % 5 == 2 ? CURL : i % 5; bit(m, kind, x + 0.2f * cos(a), y, z + 0.2f * sin(a), ax * s + wild * cos(a) * s, ay * (0.5f + 0.8f * rnd(i, salt + 2)), az * s + wild * sin(a) * s, q - 0.8f * rnd(i, salt + 3), size * (0.55f + 0.8f * rnd(i, salt + 4)), clamp(end * 1.4f - 0.4f * rnd(i, salt + 5)), salt + i); }
    }
    private static final float[] SEE = new float[10];
    /** One cloud of dry dust (cell 0..2) turned to the eye. */
    private static void puff(MagicMesh m, float x, float y, float z, float half, float turn, int cell, int c) {
        if (half < 0.02f || (c >>> 24) < 6) return; m.facing(x, y, z, SEE); if (SEE[9] < 1.2f) return; float a = cos(turn) * half, b = sin(turn) * half, v = cell * 0.25f;
        for (int i = 0; i < 4; i++) { float s = i < 2 ? -1 : 1, u = i % 2 == 0 ? -1 : 1, r = u * a - s * b, h = u * b + s * a; m.node(x + SEE[3] * r + SEE[6] * h, Math.max(G + 0.02f, y + SEE[7] * h), z + SEE[5] * r + SEE[8] * h, u < 0 ? 0.752f : 0.998f, s < 0 ? v + 0.248f : v + 0.002f, c); } m.net(OWN, false, 2);
    }
    /** Dust thrown aside at x, z along ax, az: low, heavy, it rolls and settles. q 0..1 */
    private static void dust(MagicMesh m, float x, float z, float ax, float az, float far, float half, float q, int n, int salt) {
        if (q <= 0 || q >= 1) return; for (int i = 0; i < n; i++) { float w = rnd(i, salt), g = ease(q) * far * (0.4f + 0.7f * w), s = half * (0.45f + 0.8f * rnd(i, salt + 1)) * (0.5f + 0.9f * ease(q)); puff(m, x + ax * g + 0.7f * half * (rnd(i, salt + 2) - 0.5f), G + 0.55f * s + 0.25f * q * w, z + az * g + 0.7f * half * (rnd(i, salt + 3) - 0.5f), s, salt + i * 2 + q * (w - 0.5f) * 2, (i + salt) % 3 == 0 ? 1 : 0, alpha(blend(DUST, SOIL, 0.45f * w), 0.95f * smooth(q * 8) * (1 - q * q))); }
    }
    /** Dust in a ring, for something that comes down or breaks out of the ground. */
    private static void ringdust(MagicMesh m, float x, float z, float r, float far, float half, float q, int n, int salt) { if (q > 0 && q < 1) for (int i = 0; i < n; i++) { float a = TAU * (i + 0.7f * rnd(i, salt)) / n, c = cos(a), s = sin(a); dust(m, x + r * c, z + r * s, c, s, far, half, q, 1, salt + 11 * i); } }
    /** The torn furrow from x0 to x1 with its lips of soil; it has run to {@code head} and closes when shut runs to 1. */
    private static void furrow(MagicMesh m, float x0, float z0, float x1, float z1, float w, float head, float shut, int salt) {
        if (head <= 0.02f || shut >= 1) return; float dx = x1 - x0, dz = z1 - z0, l = Math.max(0.01f, len(dx, 0, dz)), nx = -dz / l, nz = dx / l; int n = Math.max(3, Math.min(16, (int) (l * 0.8f)));
        for (int i = 0; i <= n; i++) { float f = clamp(head) * i / n, k = w * (0.75f + 0.5f * rnd(i, salt)) * (1 - shut) * smooth(f * l * 2 + 0.2f) * smooth((clamp(head) - f) * l * 1.2f + 0.15f), c = 0.25f * w * (rnd(i, salt + 1) - 0.5f), x = x0 + dx * f + nx * c, z = z0 + dz * f + nz * c; int col = blend(SOIL, 0xFF7E5A3A, rnd(i, salt + 2)); m.node(x - nx * k, G + 0.006f, z - nz * k, 0.255f, f * l * 0.25f, col); m.node(x + nx * k, G + 0.006f, z + nz * k, 0.495f, f * l * 0.25f, col); } m.net(OWN, false, 2);
    }
    /** A dry stroke through the first n points of X, Y, Z: the air that is torn along. */
    private static final float[] X = new float[40], Y = new float[40], Z = new float[40];
    private static void stroke(MagicMesh m, int n, float w0, float w1, float rep, float run, int col, float a) {
        if (a <= 0.03f) return; for (int i = 0; i < n; i++) { int p = Math.max(0, i - 1), q = Math.min(n - 1, i + 1); float f = i / (n - 1f), ax = X[q] - X[p], ay = Y[q] - Y[p], az = Z[q] - Z[p], ex = m.eye(0) - X[i], ey = m.eye(1) - Y[i], ez = m.eye(2) - Z[i], x = ay * ez - az * ey, y = az * ex - ax * ez, z = ax * ey - ay * ex, h = mix(w0, w1, f) / Math.max(1e-4f, len(x, y, z)), k = a * smooth(f * 4 + 0.05f) * smooth((1 - f) * 4 + 0.05f) * smooth((len(ex, ey, ez) - 0.7f) / 1.2f); m.node(X[i] - x * h, Y[i] - y * h, Z[i] - z * h, 0.505f, rep * f - run, alpha(col, k)); m.node(X[i] + x * h, Y[i] + y * h, Z[i] + z * h, 0.745f, rep * f - run, alpha(col, k)); } m.net(OWN, false, 2);
    }
    private static void straight(int n, float ax, float ay, float az, float bx, float by, float bz) { for (int i = 0; i < n; i++) { float f = i / (n - 1f); X[i] = mix(ax, bx, f); Y[i] = mix(ay, by, f); Z[i] = mix(az, bz, f); } }

    // ------------------------------------------------------------------ Klaus: Blazing Piercing Lance
    /** The lance shoots out of his fist piece by piece, each piece out of the one before, until it is longer than three men; then he lets go and it flies as it stands. Its point is always where the blow is: 2.4 blocks a tick. */
    private static final float LONG = 106 * U;
    private static final float[] SEGS = {8 * U, 34 * U, 60 * U, 78 * U};
    private static void pierce(MagicMesh m, float t, float dur, float len) {
        float v = 2.4f, tip = Math.min(len, v * t + 0.4f), hold = LONG / v, stop = (len - 0.4f) / v, a = t - stop, end = smooth((t - dur + 9) / 8), hx = ARM[0][0][0], hy = ARM[0][0][1], hz = ARM[0][0][2]; boolean me = own(m, 0);
        float back = Math.max(0, tip - LONG), free = smooth((tip - LONG) / 7), gx = Math.max(hx, 0) * (1 - clamp((tip - LONG) / 2)) + back, gy = hy * (1 - free), gz = hz * (1 - free), dip = smooth((tip - len + 5) / 5);
        // in the ground: the point stands fast, the long shaft swings behind it, bends, and snaps at the second joint
        float set = 0.36f * dip, ty = mix(0, G - 0.25f, dip * dip), quiver = a > 0 ? 0.10f * sin(a * 2.6f) * (float) Math.exp(-a / 5) : 0, sag = 0.16f * smooth((a - 7) / 5), snap = a - 12.5f;
        if (a <= 0 && tip < len - 5) {      // out of the fist and away
            float yaw = (float) Math.atan2(gz, Math.max(6, 9 - gx)), pitch = (float) Math.atan2(-gy, Math.max(6, 9 - gx)), out = tip - gx + 0.0f, roll = 0.9f * t;
            for (int j = 4; j > 0; j--) { float rest = LONG - SEGS[j - 1], off = Math.min(0, out - LONG) * (j == 4 ? 1 : 1) , o = j == 4 ? off : Math.min(0, off + (LONG - SEGS[j] - 0) ); piece(m, PIERCE, j, gx, gy, gz, Math.max(-SEGS[j - 1] + 0.1f, o), U, roll, yaw, pitch); }
            piece(m, PIERCE, 0, gx, gy, gz, 0, U * Math.min(1, 0.4f + t), roll, yaw, pitch);
        } else {
            float px = tip, py = ty, pit = -set, size = U; for (int j = 4; j >= 0; j--) {      // from the point backwards, every joint a little more out of line
                float from = j == 0 ? 0 : SEGS[j - 1], to = j == 4 ? LONG : SEGS[j], bow = pit - (4 - j) * (quiver + sag) * 0.5f; boolean off = snap > 0 && j < 3; float q = off ? snap : 0;
                float fall = off ? Math.min(0.05f * q * q, 1) : 0, x0 = px - (to - 0) * cos(bow), y0 = py - to * sin(bow); if (off) { float drop = Math.max(G + 0.18f - (y0 + 0.5f * (from + to) * sin(bow)), -0.05f * q * q * 1.2f); bow *= 1 - smooth(q / 5); y0 += drop; x0 -= 0.10f * Math.min(q, 6); }
                if (end < 1) piece(m, PIERCE, j, x0, y0 - 0.9f * end * end, 0, 0, size, 0.9f * Math.min(t, stop), 0, bow); px -= (to - from) * cos(bow); py -= (to - from) * sin(bow); }
            if (snap > 0 && end < 1) { float bx = tip - (LONG - SEGS[2]) * cos(set + sag), by = ty + (LONG - SEGS[2]) * sin(set + sag); sparks(m, bx, by, 0, -0.10f, 0.16f, 0, 0.30f, snap, 26, 12, 0.022f, 31); bits(m, bx, by, 0, -0.03f, 0.22f, 0, 0.12f, snap, 9, 5, 0.42f, end, false, 32); }
        }
        // shavings that the joints throw off as they shoot out, to both sides of him
        for (int j = 0; j < 4; j++) { float q = t - 0.4f - 0.65f * j; sparks(m, gx + 0.5f + (t < hold ? 0 : 0), gy, gz, 0.10f, 0.05f, 0.02f, 0.26f, q, 10, 5, 0.014f, 40 + j); for (int s = -1; s < 2; s += 2) for (int i = 0; i < 2; i++) bit(m, i == 0 ? CURL : SWARF, 1.2f + 0.9f * j, -0.1f, 0.4f * s, 0.12f * rnd(j + i, 46), 0.18f + 0.12f * rnd(j, 47 + i), s * (0.10f + 0.10f * rnd(i + 2 * j, 48)), q - 0.3f * i, 0.18f, smooth((t - dur + 18 - 3 * rnd(j, 49)) / 7), 50 + 4 * j + i + s); }
        // the air it goes through is torn into dry strokes that lag behind, and sparks come off the ground edges
        float go = Math.min(tip, v * t), wake = 1 - smooth((t - stop - 1) / 5); for (int k = 0; k < 5; k++) { float w = TAU * k / 5 + 0.6f, r = 0.55f + 0.35f * rnd(k, 61), x1 = go - 0.8f - 1.2f * rnd(k, 62), x0 = Math.max(me ? 3.2f : 1.0f, x1 - 7 - 4 * rnd(k, 63)); if (x1 - x0 < 1.5f) continue; for (int i = 0; i < 8; i++) { float f = i / 7f, q = r * (1.6f - f) ; X[i] = mix(x0, x1, f); Y[i] = sin(w + 0.5f * f) * q; Z[i] = cos(w + 0.5f * f) * q; } stroke(m, 8, 0.05f, 0.20f, 0.6f, 0.2f * k, k % 2 == 0 ? 0xFFE9F1F8 : 0xFF39424E, wake * 0.9f); }
        for (int i = 0, n = m.some(54, 24); i < n; i++) { float at = 1.5f + (len - 2) * i / n, q = t - at / v, w = TAU * rnd(i, 66); spark(m, at, 0.12f * sin(w), 0.12f * cos(w), 0.35f, 0.10f * sin(w) + 0.03f, 0.13f * cos(w), q, 5 + 5 * rnd(i, 67), 0.018f); }
        // the ground under it is laid open, dust stands up on both sides
        float head = clamp((v * t - 3) / (len - 3)); furrow(m, 3, 0, len, 0, 0.20f, head, end, 70); for (int k = 0; k < 7; k++) { float f = (k + 0.5f) / 7, x = mix(3, len, f), q = (t - x / v - 0.5f) / 13; dust(m, x, 0, 0.3f, k % 2 == 0 ? 1 : -1, 1.3f, 0.42f, q, 2, 72 + k); }
        // it strikes
        if (a > 0) { sparks(m, len, G + 0.1f, 0, -0.16f, 0.26f, 0, 0.5f, a, 40, 18, 0.026f, 90); bits(m, len, G, 0, -0.03f, 0.34f, 0, 0.18f, a, 14, 8, 0.75f, end, true, 91); ringdust(m, len, 0, 0.3f, 2.0f, 0.7f, a / 16, 8, 92); for (int i = 0; i < 5; i++) { float w = TAU * (i + 0.6f * rnd(i, 93)) / 5; furrow(m, len, 0, len + cos(w) * (1.2f + rnd(i, 94)), sin(w) * (1.2f + rnd(i, 95)), 0.11f, ease(a / 2), end, 96 + i); } }
        recoil(m, t, dur, 100);
    }
    /** What he feels of it himself: the ground splits under his front foot and dust runs away to both sides, at the edges of his own view. */
    private static void recoil(MagicMesh m, float t, float dur, int salt) {
        for (int s = -1; s < 2; s += 2) { dust(m, 2.0f, 1.5f * s, 0.2f, s, 2.2f, 0.55f, (t - 1.5f) / 14, 3, salt + s); furrow(m, 1.6f, 0.9f * s, 4.4f, 2.6f * s, 0.12f, ease((t - 1) / 3), smooth((t - dur + 9) / 8), salt + 5 + s); }
        for (int i = 0; i < 6; i++) { float s = i % 2 == 0 ? 1 : -1; bit(m, i % 3 == 0 ? TURF : CLOD, 1.9f + 0.5f * rnd(i, salt + 7), G + 0.1f, 1.3f * s, 0.05f, 0.24f + 0.14f * rnd(i, salt + 8), s * (0.06f + 0.10f * rnd(i, salt + 9)), t - 1.2f - 0.3f * i, 0.28f, smooth((t - dur + 14) / 8), salt + 10 + i); }
    }

    // ------------------------------------------------------------------ Klaus: Violent Spiral Lance
    /** A lance with a drill for a head, as thick as a man is high. It screws itself together at the end of the shaft, he throws his weight behind it, and it ploughs down the line, 2 blocks a tick; at the end it goes on turning on the spot until it jams and shears off in three pieces. */
    private static void spiral(MagicMesh m, float t, float dur, float len) {
        float v = 2, tip = Math.min(len, v * t + 1.2f), stop = (len - 1.2f) / v, a = t - stop, jam = a - 9, end = smooth((t - dur + 9) / 8), size = U * 1.12f, L = 64 * size; boolean me = own(m, 0);
        float foot = tip - L, lead = Math.max(me ? 3.4f : 1.5f, foot), spin = 0.95f * Math.min(t, stop + 9) - (a > 0 ? 0.02f * a * a * (jam < 0 ? 1 : 0) : 0), low = -0.12f - 0.10f * clamp(a / 3), jolt = jam < 0 && a > 0 ? 0.05f * sin(t * 7) : 0, hx = ARM[0][0][0], hy = ARM[0][0][1], hz = ARM[0][0][2], near = clamp((foot - 1.5f) / 5);
        if (end < 1) {
            for (int j = 1; j < 4; j++) {      // the three rounds of the drill come out of the ground to his left and right and clap on, foot first
                float on = clamp((t - 0.1f - 0.45f * (j - 1)) / 0.9f), g = 1 - ease(on), side = j % 2 == 0 ? -1 : 1, off = jam > 0 ? smooth(jam / 4) : 0, q = Math.max(0, jam), fall = Math.min(0.045f * q * q, 1.0f - 0.24f * j), twist = q > 0 ? (j - 2) * 0.35f * Math.min(q, 5) : 0; if (on <= 0) continue;
                float x = lead + (j - 2) * 0.55f * off + 0.10f * (q > 0 ? 0 : 0), y = low + jolt - 1.0f * g - fall, z = 1.6f * g * side + (j - 2) * 0.5f * off * (j == 3 ? 1.6f : 1);
                piece(m, DRILL, j, x, y - 0.8f * end * end, z, 0, size * (0.5f + 0.5f * on), spin + g * 3 + twist, 0.30f * off * (j - 2), -0.10f * off * j);
            }
            float sy = mix(hy, low, me ? 0.5f + 0.5f * near : near), sz = mix(hz, 0, near), q = Math.max(0, jam), drop = Math.min(0.05f * q * q, 1.15f); piece(m, DRILL, 0, lead, low + jolt - drop - 0.6f * end, 0, 0, size * Math.min(1, 0.3f + t), 0, (float) Math.atan2(-(0 - sz), 2.6f) * (1 - near) * -1, (float) Math.atan2(low - sy, 2.6f) * (1 - near) - 0.06f * smooth(jam / 3));
        }
        // steel off steel: long curled shavings peel away, sparks fly off the thread in a wheel
        float until = stop + 9; for (int i = 0, n = m.some(12, 7); i < n; i++) { float born = 0.8f + (until - 1) * (i + 0.5f * rnd(i, 110)) / n, q = t - born, x = Math.min(len, v * born + 1.2f) - 1.2f - 1.6f * rnd(i, 111), w = TAU * rnd(i, 112), s = sin(w) > 0 ? 1 : -1; if (q > 0 && x > 1.5f) bit(m, i % 3 == 0 ? CURL : SWARF, x, low + 0.9f * Math.abs(sin(w)), 0.9f * cos(w), -0.08f + 0.06f * rnd(i, 113), 0.16f + 0.24f * rnd(i, 114), 0.20f * cos(w) + 0.05f * s, q, 0.18f + 0.16f * rnd(i, 115), smooth((t - dur + 16 - 6 * rnd(i, 116)) / 6), 120 + i); }
        for (int i = 0, n = m.some(90, 40); i < n; i++) { float born = 1 + (until - 1) * i / n, q = t - born; if (q <= 0 || q > 8) continue; float x = Math.min(len, v * born + 1.2f) - 0.3f - 3.2f * rnd(i, 130), r = 0.25f + 0.32f * (Math.min(len, v * born + 1.2f) - x), w = 0.95f * born * 2 + TAU * rnd(i, 131); if (x < 1.8f) continue; spark(m, x, low + r * sin(w), r * cos(w), -0.10f, 0.26f * cos(w) + 0.05f, -0.26f * sin(w), q, 4 + 4 * rnd(i, 132), 0.022f); }
        // it ploughs: a trench, lips of earth, clods to both sides
        float head = clamp((v * t - 0.8f) / (len - 2)), y = G + 0.05f; furrow(m, 2, 0, len + 0.4f, 0, 0.75f, head, end, 140);
        for (int i = 0, n = m.some(22, 12); i < n; i++) { float f = (i + rnd(i, 141)) / n, x = mix(2.2f, len + 0.2f, f), q = t - (x + 0.6f) / v, s = i % 2 == 0 ? 1 : -1; bit(m, i % 3 == 0 ? TURF : CLOD, x, y, 0.5f * s, 0.10f * rnd(i, 142), 0.24f + 0.30f * rnd(i, 143), s * (0.06f + 0.16f * rnd(i, 144)), q, 0.26f + 0.30f * rnd(i, 145), smooth((t - dur + 16 - 7 * rnd(i, 146)) / 6), 150 + i); }
        for (int k = 0; k < 9; k++) { float x = mix(2.4f, len, (k + 0.4f) / 9), q = (t - x / v - 0.6f) / 16; dust(m, x, 0.5f * (k % 2 == 0 ? 1 : -1), -0.2f, k % 2 == 0 ? 1 : -1, 1.9f, 0.62f, q, 2, 160 + k); }
        // the air is wrung round it: dark and pale strokes, broken, never a closed screw
        float wring = clamp(t / 2) * (1 - smooth((a - 6) / 5)); for (int k = 0; k < 6; k++) { float w0 = TAU * k / 6 + spin * 0.55f + rnd(k, 171), x1 = tip - 0.5f - 0.6f * k, x0 = x1 - 2.2f - 2.2f * rnd(k, 172); if (x0 < (me ? 3.6f : 1.6f)) continue; for (int i = 0; i < 9; i++) { float f = i / 8f, r = 0.55f + 0.95f * (1 - f) + 0.15f * rnd(k, 173), w = w0 + 1.7f * f; X[i] = mix(x0, x1, f); Y[i] = Math.max(G + 0.1f, low + r * sin(w)); Z[i] = r * cos(w); } stroke(m, 9, 0.24f, 0.07f, 0.5f, 0.3f * k, k % 2 == 0 ? 0xFFF2F7FB : 0xFF2A323C, wring * 0.95f); }
        // at the end: a crater, and with the jam a last hard burst
        if (a > 0) { ringdust(m, len - 1, 0, 0.7f, 2.4f, 0.8f, a / 17, 9, 180); if (jam > 0) { sparks(m, len - 2, low, 0, 0, 0.20f, 0, 0.75f, jam, 40, 18, 0.030f, 190); bits(m, len - 2, low, 0, 0, 0.34f, 0, 0.26f, jam, 7, 4, 0.40f, end, false, 191); ringdust(m, len - 2, 0, 0.4f, 2.2f, 0.7f, (jam - 3) / 14, 7, 192); } }
        recoil(m, t, dur, 200);
    }

    /** A slab, its foot at x, z, its face turned to yaw, {@code h} blocks of it still in the ground, tipped forward by tip. 27 wide, 47 high in its own size. */
    private static void slab(MagicMesh m, float x, float z, float yaw, float h, float size, float tip) { PaintFigure.rest(); SLAB.draw(m, x, G - h, z, size, yaw, tip, h > 0.02f ? h : -99, 99, 0.03f, WHITE); }

    // ------------------------------------------------------------------ Klaus: Steel Castle's Armored Wall
    /** Sixteen plain dark slabs, as tall as a man and a half, shoot out of the ground round him one after the other, front first; that is all the castle is. The joints are welded from above. Whoever stands inside looks out over the ones before him. At the end they come loose and fall outwards one by one. */
    private static void castle(MagicMesh m, float t, float dur) {
        float R = 4.25f, half = R * 0.41421f * 0.5f, size = 2 * half / 27.4f, fall = dur - 30; boolean me = own(m, 1.62f);
        for (int k = 0; k < 16; k++) {
            int f = k / 2, side = f <= 4 ? f : 8 - f; float yaw = PI / 2 - f * PI / 4, nx = sin(yaw), nz = cos(yaw), s = (k % 2 == 0 ? half : -half), x = nx * R + nz * s, z = nz * R - nx * s, born = 0.6f + 1.5f * side + 0.7f * (k % 2) + (f > 4 ? 0.6f : 0), up = slam((t - born) / 3.2f), low = (me ? side == 0 ? 1.66f : side == 1 ? 1.1f : 0.2f : 0) + 0.28f * rnd(k, 209), down = t - fall - 0.9f * ((k * 5) % 16), tip = down > 0 ? 1.45f * clamp(0.018f * down * down) : 0, gone = smooth((down - 14) / 7); if (t <= born || gone >= 1) continue;
            if (tip >= 1.44f) tip = 1.45f - 0.05f * sin(Math.min(PI, Math.max(0, down - 9))); slab(m, x, z, yaw, low + 3.0f * (1 - up) + 0.5f * gone, size, tip);
            furrow(m, x - nz * half, z + nx * half, x + nz * half, z - nx * half, 0.36f, ease((t - born + 1) / 2), smooth((t - dur + 9) / 8), 210 + k); dust(m, x, z, nx, nz, 1.8f, 0.62f, (t - born) / 15, 2, 220 + 3 * k); bits(m, x, G, z, nx * 0.10f, 0.28f, nz * 0.10f, 0.10f, t - born, 3, 2, 0.6f, smooth((t - born - 22) / 8), true, 270 + 9 * k);
            float hit = down - 9; if (hit > 0) { dust(m, x + 1.6f * nx, z + 1.6f * nz, nx, nz, 1.6f, 0.75f, hit / 15, 2, 420 + k); sparks(m, x + 2.4f * nx, G + 0.1f, z + 2.4f * nz, nx * 0.12f, 0.12f, nz * 0.12f, 0.35f, hit, 6, 3, 0.022f, 440 + k); }
            // the weld: a drop of white heat runs down the joint between two slabs, sparks fall off it
            float w = (t - 6 - 1.1f * side - 0.6f * (k % 2)) / 7; if (w > 0 && w < 1.5f) { float X0 = x + nz * half - 0.22f * nx, Z0 = z - nx * half - 0.22f * nz, top = G + 2.6f - low, y1 = mix(top, G, Math.min(1, w)); line(m, X0, top, Z0, X0, y1, Z0, 0.030f, 0.045f, alpha(EMBER, 1 - smooth((w - 0.8f) * 1.5f)), alpha(w < 1 ? HOT : FIRE, 1 - smooth((w - 1) * 2))); if (w < 1) m.light(X0, y1, Z0, 0.28f, FIRE, 0.8f); for (int i = 0; i < 4; i++) { float q = (7 * w + 1.7f * i) % 6; if (w < 1) spark(m, X0, y1, Z0, 0.10f * (rnd(i, 460 + k) - 0.5f) - 0.05f * nx, 0.04f, 0.10f * (rnd(i, 461 + k) - 0.5f) - 0.05f * nz, q, 6, 0.016f); } }
        }
    }

    // ------------------------------------------------------------------ Blazing Steel Shot, Steel Cannon, Steel Needle
    /** The heat round something that flies: a glow and a short tail, no more. */
    private static void heat(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float w, float on) { line(m, x - 1.5f * dx, y - 1.5f * dy, z - 1.5f * dz, x + 0.2f * dx, y + 0.2f * dy, z + 0.2f * dz, 0.2f * w, w, alpha(EMBER, 0.10f * on), alpha(FIRE, 0.75f * on)); m.light(x, y, z, 2.6f * w, FIRE, 0.8f * on); }
    /** Three darts straight from the forge, white-hot in front, one just behind the other, two blocks a tick. Where they strike they splash. */
    private static void shots(MagicMesh m, float t, float dur, float len) {
        for (int k = 0; k < 3; k++) { float q = t - 0.9f * k, v = 2, tip = v * q + 1.2f, stop = (len - 1.2f) / v, a = q - stop, spread = 0.06f * (k - 1), y0 = -0.16f, z0 = 0.18f * (k - 1), in = clamp(q * v / 5), x = Math.min(len, tip), y = mix(y0, 0.10f * (rnd(k, 800) - 0.5f), in), z = z0 * (1 - in) + spread * x; if (q <= 0) continue; boolean hits = len < (k == 1 ? 23.9f : 9); if (a > 0 && !hits) continue;
            if (a < 7) { float s = a > 0 ? 1 - smooth((a - 3) / 4) : 1; piece(m, DART, 0, x, y, z, -26 * U * 0.7f, U * 0.7f * Math.min(1, q + 0.3f) * s, a > 0 ? 0 : 0.8f * q, 0, a > 0 ? 0.05f * sin(3 * a) : 0); if (s > 0.1f) heat(m, x - 0.1f, y, z, 1, 0, 0, 0.16f, s * (a > 0 ? 1 - clamp(a / 5) : 1)); }
            for (int i = 0, n = m.some(16, 8); i < n; i++) { float born = stop * i / n, b = q - born; if (v * born > 0.6f) spark(m, v * born + 0.6f, y, z, 0.25f, 0.07f * (rnd(i, 801 + k) - 0.3f), 0.09f * (rnd(i, 802 + k) - 0.5f), b, 4 + 4 * rnd(i, 803 + k), 0.016f); }
            if (hits && a > 0) { sparks(m, len - 0.3f, y, z, -0.10f, 0.12f, 0, 0.5f, a, 26, 12, 0.022f, 810 + 9 * k); if (a < 4) m.light(len - 0.3f, y, z, 0.55f * (1 - a / 4), FIRE, 1); } }
        for (int i = 0; i < 3; i++) puff(m, 0.9f + 0.25f * t * (0.4f + rnd(i, 840)), -0.2f + 0.04f * t, 0.3f * (i - 1), 0.12f + 0.05f * t, i, i, alpha(SMOG, 0.6f * smooth(t * 2) * (1 - smooth(t / 9))));
    }
    /** Eight plates shut to a short barrel before his hand, it bucks, and a ball of steel as thick as a head and a half is out: 1.8 blocks a tick, dark, with the air torn behind it. It bursts nothing: it hits, rings, and drops. */
    private static void cannon(MagicMesh m, float t, float dur, float len) {
        boolean me = own(m, 0); float v = 1.8f, x = Math.min(len, v * t + 1), stop = (len - 1) / v, a = t - stop, size = U * (me ? 0.58f : 0.85f), bx = me ? 2.2f : 1.25f, by = me ? -0.85f : -0.10f, bz = me ? 0.85f : 0.3f, kick = 0.35f * smooth(t / 0.8f) * (1 - smooth((t - 1.5f) / 5)), off = clamp((t - 9) / 6), in = smooth(x / 6);
        if (off < 1) piece(m, BALL, 1, bx - kick, by - 0.9f * off * off, bz, 0, size * ease((t + 0.6f) / 1.2f) * (1 - 0.6f * off), 0.3f * off, 0, 0.10f * kick - 0.5f * off);
        float hot = 1 - clamp((t - 1) / 3); if (hot > 0) { float mx = bx + 1.0f; m.light(mx, by, bz, 0.8f * hot, FIRE, 1); for (int i = 0; i < 10; i++) { float w = TAU * i / 10; line(m, mx, by + 0.3f * sin(w), bz + 0.3f * cos(w), mx + (1.0f + 0.7f * rnd(i, 850)) * ease(t / 2), by + (0.5f + 0.5f * rnd(i, 851)) * sin(w) * ease(t / 2), bz + (0.5f + 0.5f * rnd(i, 851)) * cos(w) * ease(t / 2), 0.09f * hot, 0.01f, HOT, FIRE); } }
        for (int i = 0; i < 9; i++) { float w = TAU * i / 9, q = (t - 0.5f) / 13; if (q > 0 && q < 1) puff(m, bx + 0.9f + 0.9f * ease(q) * rnd(i, 853), by + 0.3f * q + (0.35f + 0.8f * ease(q)) * sin(w), bz + (0.35f + 0.8f * ease(q)) * cos(w), 0.18f + 0.36f * ease(q), i + q, i % 3, alpha(SMOG, 0.7f * smooth(q * 8) * (1 - q * q))); }
        sparks(m, bx + 0.9f, by, bz, 0.35f, 0.06f, 0, 0.40f, t - 0.4f, 26, 12, 0.020f, 855); boolean hits = len < 29.9f; float y = mix(by, 0, in), z = mix(bz, 0, in); if (a > 0 && !hits) return;
        float back = a > 0 ? 0.10f * Math.min(a, 8) : 0, drop = a > 0 ? 0.03f * a * a : 0, s = 1 - smooth((t - dur + 5) / 4) * 1f; if (drop < 2.2f) piece(m, BALL, 0, x - back - 0.3f * (a > 0 ? 1 : 0), y - drop, z, 0, U * 1.05f * s, 0.35f * t, 0, a > 0 ? 0.25f * a : 0.1f * t);
        if (a <= 0) for (int k = 0; k < 6; k++) { float w = TAU * k / 6 + 0.2f * t, x1 = x - 0.4f - 0.5f * rnd(k, 860), x0 = Math.max(me ? 3 : 1.5f, x1 - 2.5f - 2 * rnd(k, 861)); if (x1 - x0 < 0.8f) continue; for (int i = 0; i < 7; i++) { float f = i / 6f, r = 0.55f + 0.25f * f; X[i] = mix(x1, x0, f); Y[i] = y + r * sin(w + 0.7f * f); Z[i] = z + r * cos(w + 0.7f * f); } stroke(m, 7, 0.10f, 0.02f, 0.4f, -0.3f * t, k % 2 == 0 ? 0xFFEFF5FA : 0xFF39424E, 0.8f); }
        if (a > 0) { sparks(m, len - 0.5f, y, z, -0.14f, 0.12f, 0, 0.75f, a, 46, 20, 0.028f, 865); bits(m, len - 0.5f, y, z, -0.12f, 0.16f, 0, 0.26f, a, 8, 5, 0.40f, smooth((a - 7) / 5), false, 866); float q = a / 12; if (q < 1) for (int i = 0; i < 9; i++) { float w = TAU * i / 9; puff(m, len - 0.5f, y + 1.2f * ease(q) * sin(w), z + 1.2f * ease(q) * cos(w), 0.25f + 0.4f * ease(q), i, i % 3, alpha(DUST, 0.7f * smooth(q * 8) * (1 - q * q))); } }
    }
    /** A steel wire with a point: out of the hand and through everything on sixteen blocks in two ticks, it sings, then it is drawn back. */
    private static void needle(MagicMesh m, float t, float dur, float len) {
        float hand = own(m, 0) ? 1.5f : 0.7f, tip = len * clamp(t / 2), back = smooth((t - 9) / 5), at = mix(tip, 1.8f, back), a = t - 2, hy = -0.10f, hz = own(m, 0) ? 0.35f : 0.30f, sing = a > 0 ? 0.07f * (float) Math.exp(-a / 4) * (1 - back) : 0; if (back >= 1) return;
        for (int layer = 0; layer < 2; layer++) { for (int i = 0; i < 13; i++) { float f = i / 12f; X[i] = mix(hand, at, f); float e = 1 - f; Y[i] = hy * e * e + sing * sin(3 * PI * f) * sin(4.1f * t); Z[i] = hz * e * e + sing * sin(2 * PI * f) * cos(3.3f * t); } for (int i = 0; i < 12; i++) line(m, X[i], Y[i] + 0.008f * layer, Z[i], X[i + 1], Y[i + 1] + 0.008f * layer, Z[i + 1], layer == 0 ? 0.034f : 0.013f, layer == 0 ? 0.034f : 0.013f, layer == 0 ? 0xFF232B36 : 0xFFDCE8F2, layer == 0 ? 0xFF232B36 : WHITE); }
        piece(m, DART, 0, at, 0, 0, -26 * U, U * 1.0f, 1.2f * t, 0, 0); float glint = (0.9f * t) % 6 / 6, gx = mix(1, at, glint); line(m, gx, 0, 0, gx + 1.6f, 0, 0, 0.03f, 0.005f, WHITE, FROST);
        for (int i = 0, n = m.some(50, 24); i < n; i++) { float f = (i + rnd(i, 870)) / n, w = TAU * rnd(i, 871); spark(m, 1.2f + (len - 1.2f) * f, 0, 0, 0.20f, 0.08f * sin(w) + 0.02f, 0.09f * cos(w), t - 2 * f, 4 + 4 * rnd(i, 872), 0.013f); }
        if (len < 15.9f) sparks(m, len, 0, 0, -0.14f, 0.10f, 0, 0.42f, a, 30, 14, 0.020f, 873);
    }

    // ------------------------------------------------------------------ Steel Spikes, Steel Strike, Lance Vault
    /** Two crooked rows of four-sided spikes break out of the ground away from him, the farther the taller, and draw back in the same order. */
    private static void spikes(MagicMesh m, float t, float dur, float len) {
        for (int i = 0; i < 18; i++) { float f = (i + 0.5f) / 18, x = mix(1.6f, len, f), z = (i % 2 == 0 ? 1 : -1) * (0.22f + 0.42f * rnd(i, 880)), q = t - 3.2f * f, end = smooth((t - dur + 12 - 5 * f) / 5), up = slam(q / 2.2f), size = (0.55f + 0.55f * f + 0.25f * rnd(i, 881)) * U * 0.72f; if (q <= 0 || end >= 1) continue; float h = 38 * size * (1 - up * (1 - end)); PaintFigure.rest(); SPIKE.draw(m, x, G - h, z, size, z > 0 ? 0.25f : PI - 0.25f, 0.10f + 0.28f * rnd(i, 882), h > 0.02f ? h : -9, 99, 0.03f, WHITE);
            dust(m, x, z, 0.3f, z > 0 ? 1 : -1, 1.0f, 0.40f, q / 13, 1, 890 + i); bits(m, x, G, z, 0.03f, 0.26f, 0, 0.12f, q, 2, 1, 0.42f, smooth((q - 16) / 6), true, 900 + 3 * i); if (i % 2 == 0) sparks(m, x, G + 0.3f, z, 0.03f, 0.20f, 0, 0.20f, q, 6, 3, 0.016f, 930 + i); }
        furrow(m, 1.2f, 0, len + 0.3f, 0, 0.42f, clamp(t / 3.4f), smooth((t - dur + 9) / 8), 950);
    }
    /** One slab, as he stood it up, and he throws it over: it comes down flat on what stands before him. */
    private static void strike(MagicMesh m, float t, float dur) {
        boolean me = own(m, 0); float size = 0.056f, up = slam(t / 1.4f), f = clamp((t - (me ? 0.4f : 1.2f)) / (me ? 3.0f : 2.2f)), a = t - 3.4f, tip = 1.50f * f * f + (a > 0 ? 0.05f * Math.abs(sin(1.6f * a)) * (float) Math.exp(-a / 2) * -1 : 0), end = smooth((t - dur + 8) / 7); if (end < 1) { PaintFigure.rest(); float h = 2.4f * (1 - up) + 0.3f * end; SLAB.draw(m, 0.95f, G - h + 0.06f * f, 0, size, PI / 2, tip, h > 0.02f ? h : -9, 99, 0.03f, WHITE); }
        dust(m, 0.9f, 0, 0, 1, 1, 0.4f, t / 12, 2, 960); dust(m, 0.9f, 0, 0, -1, 1, 0.4f, t / 12, 2, 961); if (a <= 0) return; for (int s = -1; s < 2; s += 2) for (int i = 0; i < 4; i++) { float x = 1.2f + 0.75f * i; dust(m, x, 0.8f * s, 0.15f, s, 1.9f, 0.60f, a / 15, 2, 962 + 3 * i + s); furrow(m, x, 0.75f * s, x + 0.5f, (1.5f + 0.7f * rnd(i, 970 + s)) * s, 0.16f, ease(a / 2), end, 971 + i + 5 * s); }
        dust(m, 3.6f, 0, 1, 0, 2.0f, 0.7f, a / 15, 4, 985); furrow(m, 3.4f, 0, 4.9f, 0.4f, 0.22f, ease(a / 2), end, 986); sparks(m, 2.6f, G + 0.15f, 0, 0.10f, 0.16f, 0, 0.75f, a, 46, 22, 0.024f, 987); bits(m, 2.4f, G + 0.1f, 0, 0.03f, 0.30f, 0, 0.26f, a, 12, 7, 0.55f, end, true, 988);
    }
    /** The lance is rammed into the ground before his feet and carries him off; it leans after him and falls. */
    private static void vault(MagicMesh m, float t, float dur) {
        float end = smooth((t - dur + 5) / 4), pit = mix(2.0f, 0.30f, smooth((t - 1) / 9)), in = ease(t / 1.2f), x = 1.1f, size = U * 0.62f; if (end < 1) piece(m, LANCE, 0, x + 66 * size * cos(pit) * 0.94f, G - 0.2f + 66 * size * sin(pit) * 0.94f * in - 0.7f * end, 0.25f, 0, size, 0, 0, pit + PI); ringdust(m, x, 0.25f, 0.2f, 1.3f, 0.42f, t / 13, 6, 990); sparks(m, x, G + 0.1f, 0.25f, -0.05f, 0.18f, 0, 0.36f, t - 0.5f, 18, 9, 0.018f, 991); bits(m, x, G, 0.25f, -0.03f, 0.24f, 0, 0.14f, t, 6, 4, 0.45f, end, true, 992);
    }
    /** Where he comes down the ground answers: ten spikes lean outwards round him, dust runs off, clods fly. He stands in the free middle. */
    private static void landing(MagicMesh m, float t, float dur) {
        float end = smooth((t - dur + 10) / 7); for (int i = 0; i < 10; i++) { float w = TAU * (i + 0.5f * rnd(i, 1000)) / 10, r = 1.7f + 0.9f * rnd(i, 1001), q = t - 0.2f - 0.6f * rnd(i, 1002), up = slam(q / 1.8f), size = U * (0.55f + 0.28f * rnd(i, 1003)), h = 38 * size * (1 - up * (1 - end)); if (q <= 0 || end >= 1) continue; PaintFigure.rest(); SPIKE.draw(m, r * cos(w), G - h, r * sin(w), size, PI / 2 - w, 0.42f, h > 0.02f ? h : -9, 99, 0.03f, WHITE); furrow(m, 0.6f * cos(w), 0.6f * sin(w), (r + 0.9f) * cos(w), (r + 0.9f) * sin(w), 0.18f, ease(t / 1.5f), end, 1010 + i); }
        ringdust(m, 0, 0, 0.9f, 2.6f, 0.75f, t / 16, 12, 1020); sparks(m, 0, G + 0.15f, 0, 0, 0.14f, 0, 0.9f, t, 40, 18, 0.022f, 1021); bits(m, 0, G, 0, 0, 0.34f, 0, 0.28f, t, 14, 8, 0.55f, end, true, 1022);
    }

    // ------------------------------------------------------------------ Steel Coffin, Restraining Steel, Steel Plating
    /** Four slabs stand up round the foe with a step between them, slide shut, and a lid with a bolt comes down on top. Nothing goes into it: it is a box. At the end the bolt jumps and the sides fall outwards. */
    private static void coffin(MagicMesh m, float t, float dur) {
        float hold = dur - 20, size = 0.050f, shut = clamp((t - 2.4f) / 2.6f), r = mix(1.9f, 0.74f, shut * shut), a = t - 5, open = t - hold, end = smooth((t - dur + 7) / 6), knock = a > 6 && open < 0 ? (float) Math.exp(-((t - 11) % 15) / 2.2f) * 0.05f * sin(5 * t) : 0;
        for (int k = 0; k < 4; k++) { float yaw = PI / 2 - k * PI / 2 + 0.4f, nx = sin(yaw), nz = cos(yaw), born = 0.2f + 0.4f * k, up = slam((t - born) / 1.7f), down = open - 3 - 1.4f * k, tip = down > 0 ? 1.46f * clamp(0.022f * down * down) : knock * (k % 2 == 0 ? 1 : 0); if (t <= born || end >= 1) continue; slab(m, nx * r, nz * r, yaw, 2.4f * (1 - up) + 0.4f * end * end, size, tip);
            dust(m, nx * r, nz * r, nx, nz, 1.1f, 0.40f, (t - born) / 12, 2, 1030 + k); furrow(m, nx * 1.95f, nz * 1.95f, nx * 0.7f, nz * 0.7f, 0.30f, shut, end, 1035 + k); if (a > 0) { float c = yaw + PI / 4; sparks(m, 0.95f * sin(c), G + 1.1f, 0.95f * cos(c), 0.12f * sin(c), 0.10f, 0.12f * cos(c), 0.30f, a, 9, 5, 0.020f, 1040 + k); } if (down > 8) dust(m, nx * 2.4f, nz * 2.4f, nx, nz, 1.2f, 0.5f, (down - 8) / 12, 2, 1045 + k); }
        float c = t - 6.6f, low = clamp((t - 4.4f) / 2.2f), top = G + 47 * size + 0.10f, y = mix(top + 3, top, low * low) + knock; if (t > 4.4f && end < 1) { float q = Math.max(0, open), fly = 0.30f * q - 0.040f * q * q, py = q > 0 ? Math.max(G + 0.12f, y + fly) : y, sx = 0.12f * Math.min(q, 10); PaintFigure.rest(); PaintFigure.bend(0, 0.2f * Math.min(q, 9), 0, 0); PaintFigure.bend(1, 0, 2.6f * ease((t - 6.6f) / 3), 0); CAP.part(m, 0, sx, py - 0.4f * end, 0, 0.112f); CAP.part(m, 1, sx, py + (q > 0 ? 0.3f * Math.min(q, 6) : 0) - 0.4f * end, 0, 0.112f * (1 - smooth((q - 4) / 6))); }
        if (c > 0) { sparks(m, 0, top + 0.2f, 0, 0, 0.14f, 0, 0.55f, c, 30, 14, 0.022f, 1050); ringdust(m, 0, 0, 1.0f, 1.4f, 0.45f, c / 13, 8, 1051); } if (open > 0) sparks(m, 0, top + 0.2f, 0, 0, 0.24f, 0, 0.5f, open, 26, 12, 0.022f, 1052);
    }
    /** Flat bars come up all over the place and bend down again like croquet hoops, over feet and ankles; every second they are drawn a little tighter. They hold, they do not cut. */
    private static void bars(MagicMesh m, float t, float dur, float r) {
        for (int i = 0; i < 11; i++) { float d = 0.88f * r * (float) Math.sqrt((i + 0.4f) / 11), w = 2.39996f * i, x = d * cos(w), z = d * sin(w), born = 0.2f + 3.5f * rnd(i, 1060), q = t - born, up = slam(q / 2), end = smooth((t - dur + 11 - 4 * rnd(i, 1061)) / 6), beat = t > 18 ? (float) Math.exp(-((t - 20 + 20) % 20) / 2.5f) : 0, shut = clamp((q - 1.5f) / 2.5f), yaw = TAU * rnd(i, 1062), size = 0.036f + 0.010f * rnd(i, 1063), h = 43 * size * (1 - up) + 1.2f * end; if (q <= 0 || end >= 1) continue; shut *= shut;
            PaintFigure.rest(); PaintFigure.bend(1, -0.62f * shut - 0.05f * beat, 0, 0); PaintFigure.bend(2, -1.85f * shut - 0.10f * beat, 0, 0); BAR.draw(m, x, G - h, z, size, yaw, 0, h > 0.02f ? h : -9, 99, 0.03f, WHITE); dust(m, x, z, sin(yaw), cos(yaw), 0.9f, 0.36f, q / 12, 1, 1070 + i); dust(m, x, z, -sin(yaw), -cos(yaw), 0.9f, 0.36f, q / 12, 1, 1085 + i); bits(m, x, G, z, 0, 0.22f, 0, 0.10f, q, 2, 1, 0.4f, smooth((q - 14) / 6), true, 1100 + 3 * i);
            float X0 = x - 21 * size * sin(yaw), Z0 = z - 21 * size * cos(yaw); if (q > 4) sparks(m, X0, G + 0.1f, Z0, 0, 0.12f, 0, 0.30f, q - 4, 8, 4, 0.016f, 1140 + i); if (t > 20) sparks(m, X0, G + 0.1f, Z0, 0, 0.10f, 0, 0.24f, t % 20, 5, 2, 0.014f, 1160 + i); }
    }
    /** Not worn: five narrow slabs stand up round him, a hand between them and him, go where he goes, ring once when they lock, and sink again. His hardness stays longer than they do. */
    private static void plating(MagicMesh m, float t, float dur) {
        boolean me = own(m, 1.62f); for (int k = 0; k < 5; k++) { float yaw = PI / 2 - TAU * (k + 0.5f) / 5, nx = sin(yaw), nz = cos(yaw), born = 0.3f + 0.7f * ((k * 2) % 5), up = slam((t - born) / 2), end = smooth((t - dur + 9 - 0.6f * k) / 5), lock = t - 7, r = 1.45f - 0.22f * slam((t - 5) / 2), size = 0.038f, h = (me ? 0.75f : 0) + 1.9f * (1 - up * (1 - end)); if (t <= born || end >= 1) continue; slab(m, nx * r, nz * r, yaw, h, size, 0.07f);
            dust(m, nx * r, nz * r, nx, nz, 1.0f, 0.36f, (t - born) / 12, 2, 1180 + k); if (lock > 0) { float c = yaw + TAU / 10; sparks(m, 1.35f * sin(c), G + (me ? 0.8f : 1.2f), 1.35f * cos(c), 0.10f * sin(c), 0.10f, 0.10f * cos(c), 0.24f, lock, 9, 5, 0.018f, 1190 + k); }
            float g = ((t - 10 - 3 * k) % 26) / 5; if (t > 10 + 3 * k && g < 1) { float y = G + (47 * size - h) * (1 - g), ax = 0.38f * nz, az = -0.38f * nx, o = r + 0.13f; line(m, nx * o - ax, y, nz * o - az, nx * o + ax, y + 0.12f, nz * o + az, 0.004f, 0.022f, alpha(FROST, 0.3f), WHITE); } }
    }

    // ------------------------------------------------------------------ Lance Downpour, Steel Blade Storm, Thousand Lances
    /** One lance that falls to x, z at tick land and stays there. */
    private static void falls(MagicMesh m, PaintFigure f, float long0, float x, float z, float t, float land, float size, float lean, float turn, float end, int salt) {
        float q = t - land, up = Math.max(0, -q * 3.8f), L = long0 * size; if (up > 13 || end >= 1) return; float deep = 0.30f + 0.8f * end * end, ring = q > 0 ? 0.05f * sin(3 * q) * (float) Math.exp(-q / 3) : 0, c = sin(lean + ring), dy = -cos(lean + ring), dx = c * cos(turn), dz = c * sin(turn), oy = -L * dy, px = x - L * dx, pz = z - L * dz; aimed(m, f, px, G - deep + oy + up, pz, size, 0.7f * salt, dx, dy, dz);
        if (q < 2) for (int i = 0; i < 2; i++) line(m, px + 0.10f * (i * 2 - 1), G + oy + up + 0.2f, pz, px + 0.10f * (i * 2 - 1), G + oy + up + 0.2f + 3 * (1 - clamp(q / 2)), pz, 0.035f, 0.004f, 0xFFEFF5FA, alpha(0xFFEFF5FA, 0.1f)); if (q <= 0) return;
        ringdust(m, x, z, 0.12f, 1.0f, 0.38f, q / 12, 3, salt); sparks(m, x, G + 0.1f, z, 0, 0.18f, 0, 0.40f, q, 9, 4, 0.018f, salt + 1); if (q < 24) bits(m, x, G, z, 0, 0.24f, 0, 0.13f, q, 2, 1, 0.42f, smooth((q - 16) / 7), true, salt + 2);
    }
    /** Five showers of six lances; every one stays where it struck, so the place fills up with them. */
    private static void downpour(MagicMesh m, float t, float dur, float r) {
        for (int i = 0; i < 30; i++) { int wave = i / 6; float w = TAU * (i % 6 + 0.8f * rnd(i, 1200)) / 6 + wave, d = r * (0.18f + 0.78f * (float) Math.sqrt(rnd(i, 1201))), land = 12 * wave + 1 + 3.5f * rnd(i, 1202); falls(m, LANCE, 66, d * cos(w), d * sin(w), t, land, U * (0.58f + 0.12f * rnd(i, 1203)), 0.22f * (rnd(i, 1204) - 0.5f), TAU * rnd(i, 1205), smooth((t - dur + 12 - 5 * rnd(i, 1206)) / 6), 1210 + 5 * i); }
    }
    /** A fan of plain blades, all at once out of his arm's swing, flat and turning, nine blocks wide and far; the air is full of short bright strokes. */
    private static void blades(MagicMesh m, float t, float dur, float len) {
        float far = Math.max(4, len), near = own(m, 0) ? 2.2f : 0.7f; for (int i = 0; i < 22; i++) { float q = t - 2.6f * rnd(i, 1370), v = 1.7f + 0.8f * rnd(i, 1371), d = near + v * q, left = 1 - smooth((d - far + 1) / 2); if (q <= 0 || left <= 0) continue; float yaw = 1.9f * ((i + 0.5f) / 22 - 0.5f) * (i % 2 == 0 ? 1 : 0.85f), pit = 0.34f * (rnd(i, 1372) - 0.45f), cy = cos(yaw) * cos(pit), sy = sin(pit), cz = -sin(yaw) * cos(pit), x = d * cy, y = -0.15f + d * sy, z = d * cz, size = U * (0.52f + 0.2f * rnd(i, 1373)) * Math.min(1, 0.4f + q) * left;
            aimed(m, BLADE, x - 21 * size * cy, y - 21 * size * sy, z - 21 * size * cz, size, 1.1f * q + i, cy, sy, cz); float l = Math.min(d - near + 0.1f, 1.6f); line(m, x - l * cy, y - l * sy, z - l * cz, x - 0.4f * cy, y - 0.4f * sy, z - 0.4f * cz, 0.004f, 0.030f * left, alpha(0xFFB9C7D6, 0.2f), 0xFFF2F7FB); if (i % 2 == 0) for (int k = 0; k < 4; k++) { float born = 1 + 1.1f * k, b = q - born, e = near + v * born; if (e < far) spark(m, e * cy, -0.15f + e * sy, e * cz, 0.3f * cy + 0.08f * (rnd(k + i, 1375) - 0.5f), 0.06f, 0.3f * cz, b, 5, 0.015f); } }
        for (int k = 0; k < 5; k++) { float o = ease(t / 3), a = 1 - smooth((t - 2 - 0.4f * k) / 5), R = 1.5f + 0.75f * k + 2.6f * o; for (int i = 0; i < 11; i++) { float w = (0.35f + 0.6f * rnd(k, 1376)) * (i / 5f - 1) + 0.5f * (rnd(k, 1377) - 0.5f); X[i] = R * cos(w); Y[i] = -0.35f + 0.22f * k + 0.15f * w; Z[i] = R * sin(w); } stroke(m, 11, 0.10f, 0.06f, 0.5f, 0.3f * t, k % 2 == 0 ? 0xFFF2F7FB : 0xFF39424E, a); }
    }
    /** Sent once for each of the five that hunt: one great lance, 1.8 blocks a tick, and seven thinner ones in its wake, so that five look like the thousand of the name. */
    private static void lances(MagicMesh m, float t, float dur, float len) {
        int who = SITE.shot * 9; float v = 1.8f, stop = (len - 1.4f) / v; boolean hits = len < 19.9f; for (int i = 0; i < 8; i++) { float q = t - (i == 0 ? 0 : 0.5f + 3.2f * rnd(i, 1390)), d = 1.4f + v * q, a = q - stop, w = TAU * rnd(i + who, 1391), r = (i == 0 ? who == 0 ? 0 : 0.75f : 0.45f + 0.85f * rnd(i + who, 1392)) * sin(PI * clamp(0.12f + 0.88f * d / len)), x = Math.min(len, d), y = -0.1f + r * sin(w), z = r * cos(w), size = U * (i == 0 ? 0.82f : 0.40f + 0.12f * rnd(i, 1393)), gone = smooth((a - 4) / 4); if (q <= 0 || gone >= 1 || a > 0 && !hits) continue; float drop = a > 0 ? 0.02f * a * a : 0;
            piece(m, LANCE, 0, x, y - drop, z, -66 * size, size * Math.min(1, 0.3f + q) * (1 - gone), a > 0 ? 0 : 0.7f * q, 0, a > 0 ? 0.10f * a * (rnd(i, 1394) - 0.3f) : 0); if (a <= 0) line(m, Math.max(0.6f, x - 66 * size - 2.4f), y, z, Math.max(0.7f, x - 66 * size), y, z, 0.003f, i == 0 ? 0.045f : 0.022f, alpha(0xFFB9C7D6, 0.2f), 0xFFF2F7FB); if (hits && a > 0) sparks(m, len - 0.2f, y, z, -0.12f, 0.12f, 0, i == 0 ? 0.6f : 0.35f, a, i == 0 ? 34 : 6, i == 0 ? 16 : 3, i == 0 ? 0.024f : 0.016f, 1400 + 4 * i); }
        for (int i = 0, n = m.some(24, 12); i < n; i++) { float born = stop * i / n; spark(m, 1.2f + v * born, -0.1f, 0, 0.22f, 0.10f * (rnd(i, 1440) - 0.3f), 0.12f * (rnd(i, 1441) - 0.5f), t - born, 5, 0.016f); }
    }

    // ------------------------------------------------------------------ Ultimate Steel Magic: Iron Fortress Fall
    private static final float RELEASE = 170;
    private static final int WALL = 14;
    /** Fourteen slabs as tall as a house come up out of the ground round the whole place, before him first and closing behind him, and over it blades gather with their points down. At the release every second slab is thrown down inwards, the others are shoved in after them, and the blades fall in three showers, ten ticks apart as the blows are. The middle, where he stands, stays free. At the end the wall falls outwards. */
    private static void fortress(MagicMesh m, float t, float dur, float r) {
        float k = t - RELEASE, R = 0.94f * r, size = 2 * R * 0.2282f / 27.2f, high = 47 * size, end = t - dur;
        for (int i = 0; i < WALL; i++) { int o = i < 8 ? i : i - 14; float yaw = PI / 2 - TAU * i / WALL, nx = sin(yaw), nz = cos(yaw), born = 12 + 17 * Math.abs(o) + (o < 0 ? 8 : 0), q = t - born, up = slam(q / 9), late = k - 1 - 0.5f * ((i * 3) % 7), in = 0, tip = 0; if (q <= 0) continue; boolean falls = i % 2 == 1;
            float hit = -1; if (late > 0) { if (falls) { float f = clamp(late / 6); tip = -1.50f * f * f; hit = late - 6; } else { in = 0.20f * R * ease((late - 5) / 4); hit = late - 6; } } float gone = clamp((end + 24 - 0.5f * ((i * 5) % 14)) / 9), sink = smooth((end + 12) / 11); if (!falls && gone > 0) tip = 1.45f * gone * gone; if (sink >= 1) continue;
            float wind = k < 0 ? smooth((k + 10) / 9) : 1, shake = k < 0 ? 0.012f * wind * sin(5 * t + i) : 0, x = nx * (R - in), z = nz * (R - in), h = high * 1.02f * (1 - up) + 2.2f * sink + (falls && hit > 0 ? 0.55f * smooth(hit / 4) : 0); slab(m, x, z, yaw, h, size, tip + shake);
            float half = 13 * size; for (int j = -1; j < 2; j += 2) { dust(m, x + nz * half * 0.6f * j, z - nx * half * 0.6f * j, nx, nz, 3.0f, 1.2f, q / 22, 2, 1500 + 3 * i + j); dust(m, x + nz * half * 0.5f * j, z - nx * half * 0.5f * j, -nx, -nz, 3.0f, 1.0f, q / 22, 1, 1550 + 3 * i + j); } furrow(m, x - nz * half, z + nx * half, x + nz * half, z - nx * half, 0.7f, ease(q / 4), sink, 1600 + i); bits(m, x, G, z, -nx * 0.05f, 0.42f, -nz * 0.05f, 0.30f, q, 4, 2, 1.1f, smooth((q - 24) / 8), true, 1620 + 5 * i);
            if (hit > 0) { if (falls) { for (int j = 0; j < 3; j++) { float d = R - high * (0.35f + 0.32f * j); dust(m, nx * d, nz * d, nz * (j % 2 == 0 ? 1 : -1), -nx * (j % 2 == 0 ? 1 : -1), 3.2f, 1.1f, hit / 20, 2, 1700 + 4 * i + j); } float e = R - high * 0.92f; sparks(m, nx * e, G + 0.2f, nz * e, -nx * 0.10f, 0.22f, -nz * 0.10f, 0.8f, hit, 12, 6, 0.032f, 1760 + i); bits(m, nx * e, G, nz * e, -nx * 0.04f, 0.36f, -nz * 0.04f, 0.20f, hit, 3, 2, 0.9f, smooth((hit - 18) / 8), true, 1780 + 5 * i); } else dust(m, x, z, -nx, -nz, 3, 1.2f, hit / 18, 2, 1850 + i); }
            if (!falls && gone >= 1) dust(m, nx * (R + 0.7f * high), nz * (R + 0.7f * high), nx, nz, 2.5f, 1.2f, (end + 15 - 0.5f * ((i * 5) % 14)) / 14, 2, 1870 + i); }
        for (int i = 0; i < 30; i++) { float d = r * (0.20f + 0.64f * (float) Math.sqrt((i + 0.5f) / 30)), w = 2.39996f * i, x = d * cos(w), z = d * sin(w), born = 60 + 90 * rnd(i, 1900), s = U * (1.0f + 0.3f * rnd(i, 1901)), hang = 6.5f + 3 * rnd(i, 1902), land = 10 * (i % 3) + 1.5f + 2.5f * rnd(i, 1903), q = t - born, L = 42 * s; if (q <= 0) continue; if (k < land - hang / 3.8f) { piece(m, BLADE, 0, x, G + hang + L + 0.10f * sin(0.1f * t + i), z, 0, s * slam(q / 5), 1.7f * i, 0, -PI / 2); sparks(m, x, G + hang + L, z, 0, -0.02f, 0, 0.25f, q, 6, 3, 0.022f, 1910 + i); } else falls(m, BLADE, 42, x, z, k, land, s, 0, 1.7f * i, smooth((end + 14 - 6 * rnd(i, 1904)) / 7), 1950 + 5 * i); }
        if (k > 0) ringdust(m, 0, 0, 1.5f, 5, 1.3f, k / 20, 12, 2110);
    }

    // ------------------------------------------------------------------ the lightning of the one who fights with his fists, as approved: a kinked stroke, blue in dark blue, a white thread in it, new every second tick
    private static final float[] bx = new float[40], by = new float[40], bz = new float[40], bw = new float[40];
    private static int bn;
    private static void path(float x0, float y0, float z0, float x1, float y1, float z1, int n, int seed, float half, float wild, float thin0, float thin1) {
        float dx = x1 - x0, dy = y1 - y0, dz = z1 - z0, l = Math.max(1e-3f, len(dx, dy, dz)), ax, ay, az, a; if (Math.abs(dy) > 0.8f * l) { ax = 1 - dx * dx / l / l; ay = -dx * dy / l / l; az = -dx * dz / l / l; } else { ax = dz / l; ay = 0; az = -dx / l; } a = Math.max(1e-3f, len(ax, ay, az)); ax /= a; ay /= a; az /= a;
        float cx = (dy * az - dz * ay) / l, cy = (dz * ax - dx * az) / l, cz = (dx * ay - dy * ax) / l, w = wild * l; bn = n + 1;
        for (int i = 0; i <= n; i++) { boolean end = i == 0 || i == n; float f = end ? i / (float) n : (i + 0.75f * (rnd(i, seed) - 0.5f)) / n, big = sin(PI * f), side = i % 2 == 0 ? 1 : -1, root = (float) Math.sqrt(n), u = end ? 0 : w * (side * (0.18f + 0.62f * rnd(i, seed + 1)) / root + 0.55f * big * (rnd(i / 3, seed + 2) - 0.5f)), v = end ? 0 : w * ((rnd(i, seed + 3) - 0.5f) * 1.2f / root + 0.55f * big * (rnd(i / 3, seed + 4) - 0.5f)); bx[i] = mix(x0, x1, f) + ax * u + cx * v; by[i] = Math.max(G + 0.02f, mix(y0, y1, f) + ay * u + cy * v); bz[i] = mix(z0, z1, f) + az * u + cz * v; bw[i] = half * (0.55f + 0.9f * rnd(i, seed + 5)) * mix(thin0, 1, clamp(f * 4)) * mix(1, thin1, smooth((f - 0.25f) / 0.75f)); }
    }
    private static void pen(MagicMesh m, float wide, float more, int c0, int c1, float on) {
        for (int i = 0; i < bn; i++) { int a = Math.max(0, i - 1), b = Math.min(bn - 1, i + 1); float tx = bx[b] - bx[a], ty = by[b] - by[a], tz = bz[b] - bz[a], vx = m.eye(0) - bx[i], vy = m.eye(1) - by[i], vz = m.eye(2) - bz[i], x = ty * vz - tz * vy, y = tz * vx - tx * vz, z = tx * vy - ty * vx, k = (bw[i] * wide + more) / Math.max(1e-4f, len(x, y, z)); int c = alpha(blend(c0, c1, i / (float) (bn - 1)), on); m.node(bx[i] - x * k, by[i] - y * k, bz[i] - z * k, .5f, .5f, c); m.node(bx[i] + x * k, by[i] + y * k, bz[i] + z * k, .5f, .5f, c); } m.net(SOFT, false, 2);
    }
    private static void layers(MagicMesh m, float half, float on) { pen(m, 1.45f, half * 0.55f, NAVY, NAVY, on * 0.92f); pen(m, 1.12f, half * 0.10f, AZURE, AZURE, on); pen(m, 0.62f, 0, WHITE, FROST, on); }
    private static void bolt(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, int seed, float half, float wild, float on, int n, int forks) {
        if (on <= 0.02f) return; path(x0, y0, z0, x1, y1, z1, n, seed, half, wild, 0.7f, 0.15f); layers(m, half, on); float dx = x1 - x0, dy = y1 - y0, dz = z1 - z0, l = Math.max(1e-3f, len(dx, dy, dz));
        for (int k = 0; k < forks; k++) { path(x0, y0, z0, x1, y1, z1, n, seed, half, wild, 0.7f, 0.15f); int at = 1 + (int) ((n - 2) * (k + 0.8f * rnd(k, seed + 7)) / Math.max(1, forks)); float x = bx[at], y = by[at], z = bz[at], s = Math.min(2.6f, l * (0.16f + 0.26f * rnd(k, seed + 8))), q = s * 0.85f; path(x, y, z, x + dx / l * s + q * (rnd(k, seed + 9) - 0.5f) * 2, y + dy / l * s + q * (rnd(k, seed + 10) - 0.5f) * 2, z + dz / l * s + q * (rnd(k, seed + 11) - 0.5f) * 2, 4, seed + 20 + k, half * 0.55f, wild * 1.1f, 1, 0.05f); layers(m, half * 0.55f, on); }
    }
    private static int beat(float t, int salt) { return (int) (t / 2) * 31 + salt * 101; }

    // ------------------------------------------------------------------ Klaus, Luck and Puli: Thunder Arrow
    /** A wing: five feathers of pale steel that fan out from one joint; side 1 = right. */
    private static void wing(MagicMesh m, float x, float y, float z, float side, float open, float beat, float size, float pitch) { for (int i = 0; i < 5; i++) piece(m, WING, i, x - 0.10f * i * size / U, y, z + 0.04f * side, 0, size, 0.25f * side + 1.2f * beat * side, side * -(0.25f + open * (0.30f + 0.27f * i)), pitch - open * (0.55f - 0.10f * i) - beat * 0.5f); }
    /** Three things in one: his steel forges the arrow, the lightning is wound round it, the wings unfold at its tail. Then he strikes it on the nock with the flat of his hand and it is there, at the other end, at once. It shakes in the ground, the lightning runs down it, and it bursts along its joints. */
    private static final float SHOT = 2.6f;
    private static void thunder(MagicMesh m, float t, float dur, float len) {
        float a = t - SHOT, fly = clamp(a / 1.4f), end = smooth((t - dur + 9) / 8), boom = a - 15, size = U * 1.05f, tail = 47 * size, home = 1.05f + tail; boolean me = own(m, 0); float hx = ARM[0][0][0], hy = ARM[0][0][1], hz = ARM[0][0][2];
        float stand = clamp((fly - 0.75f) * 4), pit = -0.42f * stand * stand, qv = a > 1.4f ? 0.09f * sin(a * 3.1f) * (float) Math.exp(-(a - 1.4f) / 5) : 0, x = a < 0 ? home - 0.35f * smooth(t / SHOT) : mix(home, len - 48 * size * cos(pit), fly), y = a < 0 ? 0.10f : mix(0.10f, G + 46 * size * sin(-pit), stand), z = a < 0 ? hz * 0.55f : mix(hz * 0.55f, 0, fly); if (stand >= 1) pit += qv;
        float yaw = a < 0 ? (float) Math.atan2(z, 9) : 0; if (boom <= 0) {
            for (int j = 0; j < 3; j++) { float on = clamp((t - 0.25f * j) / 0.9f), g = 1 - ease(on); if (on <= 0) continue; piece(m, ARROW, j, x, y + (j == 1 ? 0 : 1.4f * g * (j - 1)), z + (j == 1 ? 0.9f * g : 0), (j - 1) * 1.3f * g, size * (0.4f + 0.6f * on), 2 * g + (a > 0 ? a * 0.6f * (1 - stand) : 0), yaw, pit); }
            float open = slam((t - 1.1f) / 1.4f) * (1 - 0.72f * fly) + 0.45f * stand; if (t > 1.1f) for (int s = -1; s < 2; s += 2) wing(m, x - 30 * size * cos(pit), y - 30 * size * sin(pit), z, s, open, a < 0 ? -0.25f * smooth((t - 2) * 2) : 0.5f * clamp(a * 2) * (1 - stand), size * (me ? 0.80f : 1.05f), pit);
            // lightning wound round the shaft, never the same way twice
            if (t > 0.6f && !(fly > 0 && fly < 1)) for (int k = 0; k < 3; k++) { int b = beat(t + 0.6f * k, 400 + k); float f = -40 + 26 * k, w = TAU * rnd(b, 1); bolt(m, x + f * size * cos(pit), y + f * size * sin(pit) + 0.25f * sin(w), z + 0.25f * cos(w), x + (f + 34) * size * cos(pit), y + (f + 34) * size * sin(pit) - 0.25f * sin(w), z - 0.25f * cos(w), b, 0.045f, 0.26f, 1, 7, a < 0 ? 0 : 1); }
        } else if (end < 1) {      // it bursts along its joints
            for (int j = 0; j < 3; j++) { float q = boom, s = j - 1, land = Math.min(q, 9), py = j == 2 ? y : Math.max(G + 0.2f, y + (0.34f - 0.1f * j) * land - 0.045f * land * land); piece(m, ARROW, j, x + (j == 2 ? 0 : -0.16f * land * (1 - 0.3f * j)), py - 0.8f * end * end, z + (j == 2 ? 0 : (j == 0 ? 0.13f : -0.10f) * land), 0, size, 0.5f * land * s, j == 2 ? 0 : 0.10f * land * (j == 0 ? 1 : -1), j == 2 ? pit : pit + (0.16f + 0.05f * j) * land); }
            sparks(m, x, y, 0, 0, 0.25f, 0, 0.8f, boom, 50, 22, 0.028f, 410); bits(m, x, y, 0, -0.02f, 0.36f, 0, 0.26f, boom, 14, 8, 0.6f, end, false, 411);
            for (int k = 0; k < 6; k++) { int b = beat(t, 420 + k); float w = TAU * (k + 0.6f * rnd(b, 1)) / 6, r = 1.8f + 1.6f * rnd(b, 2); bolt(m, x, y, 0, x + cos(w) * r, k % 2 == 0 ? G + 0.05f : y + 1.5f * rnd(b, 3), sin(w) * r, b, 0.085f, 0.32f, 1 - smooth((boom - 2) / 3), 7, 1); }
        }
        // the line it has gone: for a moment the whole way is one bolt, then it breaks up, earths itself, and is out
        if (a > 0) { float tip = mix(1.8f, len, clamp(a / 1.2f)), left = 1 - smooth((a - 5) / 5); for (int k = 0; k < 2; k++) { int b = beat(t, 430 + k); bolt(m, me ? 3.0f : 1.4f, me ? -0.35f : 0, me ? 0.5f * (1 - 2 * k) : 0, tip, 0, 0, b, (k == 0 ? 0.13f : 0.06f) * (a < 2 ? 1.3f : 1), k == 0 ? 0.05f : 0.10f, left, 18, k == 0 ? 4 : 2); }
            for (int k = 0; k < 8; k++) { int b = beat(t + 0.7f * k, 440 + k); float f = (k + 0.7f * rnd(b, 1)) / 8, X0 = mix(2.5f, len, f), s = k % 2 == 0 ? 1 : -1; if (X0 > tip) continue; bolt(m, X0, 0, 0, X0 + 0.9f * (rnd(b, 2) - 0.3f), G + 0.03f, s * (0.7f + 1.5f * rnd(b, 3)), b, 0.05f, 0.4f, (1 - smooth((a - 7 + 2 * f) / 4)) * (rnd(b, 4) > 0.25f ? 1 : 0), 6, 1); }
            // the wings have thrown the air down on both sides of him: two sweeps, and feathers that come down slowly
            for (int s = -1; s < 2; s += 2) for (int k = 0; k < 3; k++) { float r = 1.6f + 0.75f * k, o = ease(a / 3), l = 1 - smooth((a - 3 - k) / 6); for (int i = 0; i < 9; i++) { float f = i / 8f, w = 0.25f + 1.55f * f * o; X[i] = 2.4f + 0.7f * k + 0.9f * o - 1.6f * f * f; Y[i] = 0.35f + r * 0.62f * cos(w) - 0.35f - 0.4f * f; Z[i] = s * r * sin(w) * 1.15f; } stroke(m, 9, 0.08f, 0.34f - 0.06f * k, 0.6f, 0.3f * k, k == 1 ? 0xFF9FB4D0 : 0xFFF4F9FF, l); }
            for (int i = 0, n = m.some(16, 9); i < n; i++) { float q = a - 0.5f - 1.5f * rnd(i, 451), X0 = 2.2f + (len - 5) * rnd(i, 452) * rnd(i, 453), s = i % 2 == 0 ? 1 : -1, y0 = 1.3f * rnd(i, 454) + 0.5f, py = y0 - 0.055f * q, sway = sin(q * 0.4f + i); if (q <= 0) continue; boolean lies = py < G + 0.05f; if (lies) { py = G + 0.05f; sway = sin((y0 - G - 0.05f) / 0.055f * 0.4f + i); } if (end < 1) piece(m, WING, 2 + i % 3, X0 + 0.25f * sway, py - 0.2f * end, s * (0.9f + 1.6f * ease(q / 5) * rnd(i, 455)) + 0.35f * sway, 0, U * 0.42f * Math.min(1, q), lies ? 1.57f : 1.2f + 0.5f * sway, i * 1.3f + 0.4f * sway, lies ? 0 : 0.35f * sway); }
        }
        float head = clamp((a * 14 - 2) / (len - 2)); furrow(m, 2.6f, 0, len, 0, 0.30f, head, end, 460); for (int k = 0; k < 7; k++) { float X0 = mix(3, len, (k + 0.5f) / 7); dust(m, X0, 0, 0.2f, k % 2 == 0 ? 1 : -1, 1.8f, 0.5f, (a - 0.6f - 0.12f * k) / 15, 2, 462 + k); }
        float h = a - 1.2f; if (h > 0) { sparks(m, len, G + 0.1f, 0, -0.18f, 0.28f, 0, 0.6f, h, 40, 18, 0.028f, 470); bits(m, len, G, 0, -0.03f, 0.40f, 0, 0.22f, h, 16, 9, 0.8f, end, true, 471); ringdust(m, len, 0, 0.4f, 2.4f, 0.8f, h / 17, 9, 472); for (int k = 0; k < 4; k++) { int b = beat(t + 0.5f * k, 480 + k); float w = TAU * (k + rnd(b, 1)) / 4, r = 1.4f + 1.6f * rnd(b, 2); bolt(m, len, G + 0.1f, 0, len + cos(w) * r, G + 0.04f, sin(w) * r, b, 0.06f, 0.4f, 1 - smooth((h - 11) / 4), 6, 1); } }
        recoil(m, Math.max(0, t - 1.6f), dur - 1.6f, 490);
    }

    // ------------------------------------------------------------------ Returning Lance
    /** A lance with a head at both ends. Thrown flat, 2 blocks a tick; at the far end it turns over in the air, and flies home with its other head first, into the open hand. */
    private static final float FAR = 8;
    private static void twin(MagicMesh m, float t, float dur, float len) {
        float hx = ARM[0][0][0], hy = ARM[0][0][1], hz = ARM[0][0][2], half = 53 * U, v = 2, home = 2 * FAR + 1.2f, x, y, z, pit = 0, yaw = 0, roll = 0.8f * Math.min(t, home), end = smooth((t - dur + 8) / 7), drop = t - home - 8; boolean me = own(m, 0);
        if (t < 1.1f) { x = hx + 0.2f; y = hy; z = hz; } else if (t < FAR) { x = Math.min(len - 0.6f, v * t - half * 0.35f); float k = smooth((x - 1) / 6); y = hy * (1 - k); z = hz * (1 - k); }
        else if (t < home) { float k = clamp((t - FAR - 1.4f) / (home - FAR - 1.4f)), n = smooth(k * 1.0f); x = mix(len - 0.6f, hx, k); float in = smooth((7 - x) / 6); y = mix(0.9f * sin(PI * clamp((t - FAR) / 2.2f)) * 0.6f, hy, in); z = mix(0, me ? Math.max(hz, 0.75f) : hz, in); }
        else { x = hx; y = hy; z = hz; } float flip = smooth((t - FAR + 0.8f) / 2.8f); pit = PI * flip; if (t > home) pit = PI + 0.10f * sin((t - home) * 2) * (float) Math.exp((home - t) / 3) + 0.75f * smooth((t - home) / 3); if (me && t > home) yaw = -0.5f * smooth((t - home) / 3);
        float out = slam(t / 1.2f); for (int j = 0; j < 3; j++) { float s = j == 0 ? 0 : j == 1 ? 1 : -1, off = -s * 0.95f * (1 - out); if (drop <= 0) { piece(m, TWIN, j, x, y, z, off, U * Math.min(1, 0.3f + t), roll, yaw, pit); continue; }      // home again: the heads come off, it falls out of his hand
            if (end < 1) { float l = Math.min(drop, 6 + 2 * j), py = Math.max(G + 0.12f, y - 0.05f * l * l + (j == 1 ? 0.1f * l : 0)); piece(m, TWIN, j, x + s * 0.09f * l, py - 0.4f * end * end, z + (0.05f + 0.05f * j) * l, 0, U, roll + 0.3f * l * s, yaw + 0.1f * s * l, pit * (1 - smooth(l / 6)) + PI * smooth(l / 6)); } }
        // the hooks tear the air: two strokes that cross behind it, on the way out and on the way home
        boolean back = t > FAR + 1; float d = back ? 1 : -1, w = t < home ? clamp((t - 1) / 2) : 1 - smooth((t - home) / 3); for (int k = 0; k < 4; k++) { float f0 = d * (1.0f + 0.6f * k), l = 3.2f + 1.5f * rnd(k, 501); for (int i = 0; i < 9; i++) { float f = i / 8f, q = roll + PI * k / 2 - 1.4f * f, r = 0.85f * (0.6f + 0.6f * f); X[i] = clampTo(x + f0 + d * l * f, me ? 2.8f : 0.6f, len + 1); Y[i] = y + r * sin(q); Z[i] = z + r * cos(q); } if (Math.abs(X[8] - X[0]) > 1) stroke(m, 9, 0.17f, 0.04f, 0.5f, 0.3f * k, k % 2 == 0 ? 0xFFF2F7FB : 0xFF39424E, w * (Math.abs(t - FAR) < 1.4f ? 0.3f : 0.9f)); }
        for (int i = 0, n = m.some(70, 34); i < n; i++) { float born = 1 + (home - 1) * i / n, q = t - born, X0 = born < FAR ? Math.min(len, v * born) : mix(len, 1.5f, clamp((born - FAR - 1.4f) / (home - FAR - 1.4f))), a = TAU * rnd(i, 511); if (X0 > 2) spark(m, X0, 0.3f * sin(a), 0.3f * cos(a), 0.12f * (born < FAR ? 1 : -1), 0.12f * sin(a) + 0.04f, 0.14f * cos(a), q, 5 + 4 * rnd(i, 512), 0.018f); }
        // where it turns over, one head goes through the ground and throws it up
        float a = t - FAR - 0.2f; if (a > 0) { sparks(m, len - 0.6f, G + 0.1f, 0, 0.05f, 0.30f, 0, 0.6f, a, 34, 16, 0.024f, 520); bits(m, len - 0.6f, G, 0, 0.05f, 0.40f, 0, 0.20f, a, 13, 7, 0.7f, end, true, 521); ringdust(m, len - 0.6f, 0, 0.3f, 2.0f, 0.65f, a / 15, 7, 522); furrow(m, len - 2.6f, -0.2f, len + 1.2f, 0.25f, 0.34f, ease(a / 2), end, 523); }
        float s1 = clamp((v * t - 2) / (len - 3)); for (int k = 0; k < 5; k++) { float X0 = 3 + (len - 5) * k / 4f; dust(m, X0, 0, 0, k % 2 == 0 ? 1 : -1, 1.2f, 0.40f, (t - X0 / v) / 12, 2, 530 + k); dust(m, X0, 0, 0, k % 2 == 0 ? -1 : 1, 1.4f, 0.45f, (t - FAR - 1.4f - (len - X0) / 2.1f) / 13, 2, 536 + k); } furrow(m, 3, 0.05f, len - 1, 0, 0.13f, s1, end, 541);
        // it hits the hand: a clap, sparks off the grip, his feet plough back
        float c = t - home; if (c > 0) { sparks(m, hx + 0.1f, hy, hz + 0.1f, 0.16f, 0.12f, 0.10f, 0.30f, c, 26, 12, 0.018f, 550); for (int s = -1; s < 2; s += 2) { dust(m, 1.7f, 1.4f * s, 0.2f, s, 2.0f, 0.5f, c / 13, 3, 551 + s); for (int i = 0; i < 2; i++) bit(m, i == 0 ? SWARF : CURL, 1.6f + 0.6f * i, 0.1f, 1.0f * s, 0.05f, 0.18f + 0.08f * i, 0.12f * s, c - 0.4f * i, 0.36f, end, 555 + i + 2 * s); } }
        recoil(m, t, dur, 560);
    }
    private static float clampTo(float v, float a, float b) { return Math.max(a, Math.min(b, v)); }

    // ------------------------------------------------------------------ Steel Chariot
    /** How far he has been carried at tick t. */
    static float ride(float t, float len) { return len * smooth((t - 2.6f) / 6.8f); }
    /** Floor, wheels, sides and ram shoot together round him, he is off, it runs down what stands before it, turns broadside as it brakes, loses a wheel and falls to pieces under him. */
    private static void chariot(MagicMesh m, float t, float dur, float len) {
        float x0 = ride(t, len); boolean drives = t < 15 && Math.abs(m.eye(1)) < 1 && Math.abs(m.eye(2)) < 1 && (own(m, 0) || Math.abs(m.eye(0) - x0) < 3.5f); float x = drives ? m.eye(0) + 0.65f : x0, slew = drives ? 0 : 0.75f * smooth((t - 7.5f) / 4.5f), wreck = t - 15, end = smooth((t - dur + 9) / 8), y = G - (drives ? 0.70f : 0.56f), rock = 0.04f * sin(t * 2.3f) * clamp((t - 2.5f) * 2) * (1 - smooth((t - 9) / 4)); boolean me = own(m, 0) || Math.abs(m.eye(0) - x) < 1 && Math.abs(m.eye(2)) < 1 && Math.abs(m.eye(1)) < 1; float cy = cos(slew), sy = sin(slew), q = Math.max(0, wreck);
        if (end < 1) {
            float sag = 0.16f * smooth(q / 2), sink = 0.9f * end * end; for (int j = 0; j < 6; j++) { if (j == 4) continue;
                float on = clamp((t * (drives ? 1.8f : 1) - 0.25f * (j == 0 ? 0 : j == 1 ? 3 : j == 5 ? 4 : 2)) / 1.4f), g = 1 - ease(on), ox = j == 1 ? 2.2f * g : j == 5 ? -2 * g : 0, oy = j == 0 ? -0.6f * g : 0.7f * g, oz = j == 2 ? 1.8f * g : j == 3 ? -1.8f * g : 0; if (on <= 0) continue; float k = clamp((q - 1.2f * j) / 6), f = k * k, roll = 0, pit = rock + (j == 0 ? 0 : 0);
                if (j == 2) { roll = 1.45f * f; oz += 0.75f * f; oy -= 0.05f * f; } if (j == 3) { roll = -1.45f * f; oz -= 0.75f * f; } if (j == 1) { pit -= 1.0f * f; ox += 0.95f * f; oy += 0.55f * f; } if (j == 5) { pit += 1.2f * f; ox -= 0.6f * f; } if (j == 0) { roll = sag * 0.6f; }
                float py = j == 2 || j == 3 ? 0.75f * sin(Math.abs(roll)) * 0.9f : 0; PaintFigure.bend(j, roll, slew, pit); CHARIOT.part(m, j, x + ox * cy + oz * sy, y + oy + py - sag * (j == 0 ? 0.5f : 0.3f) - sink, -ox * sy + oz * cy, U); }
            for (int s = -1; s < 2; s += 2) { float on = clamp((t * (drives ? 1.8f : 1) - 0.4f) / 1.6f), g = 1 - ease(on), R = 14.4f * U, roll = 0, z = s * (1.18f + 2.6f * g + (drives ? 0.10f : 0)), wx = drives ? 1.7f : 0, spin = -((drives ? ride(t, len) + 0.5f * t : x) + 2.6f * g * s) / R, away = s > 0 ? Math.max(0, wreck + 1) : Math.max(0, wreck - 4), py = G + R; if (on <= 0) continue;      // the wheels; the right one runs on by itself, sways and falls over
                if (away > 0) { float go = s > 0 ? 3.4f * ease(away / 13) : 0.4f * ease(away / 5), lie = smooth((away - (s > 0 ? 8 : 1)) / 5); wx = go; spin -= go / R; z += s * (0.2f * go + 0.5f * lie); roll = s * (0.18f * sin(away * 0.9f) * (1 - lie) * clamp(away / 4) + 1.45f * lie); py = G + R * cos(roll) + 0.12f * Math.abs(sin(roll)); }
                PaintFigure.bend(4, roll, slew, spin); wheel(m, x + wx * cy + z * sy, py - sink, -wx * sy + z * cy, roll, slew, spin); }
        }
        // iron on stone: sparks out of both wheels, two ruts, clods and dust
        for (int s = -1; s < 2; s += 2) { float run = clamp((x + 0.4f) / (len + 0.4f)); furrow(m, -0.4f, 1.18f * s, len - 0.3f, 1.18f * s, 0.26f, run, end, 600 + s); if (slew > 0.05f) furrow(m, len - 1.6f, 1.18f * s, len + 0.55f * s, 1.6f * s - 0.5f, 0.40f, slew / 0.75f, end, 603 + s);
            for (int i = 0, n = m.some(50, 24); i < n; i++) { float born = 2.6f + 10 * i / n, a = t - born, X0 = ride(born, len) - 0.5f; spark(m, X0, G + 0.08f, 1.2f * s, -0.22f - 0.2f * rnd(i, 611), 0.10f + 0.22f * rnd(i, 612), s * 0.16f * rnd(i, 613), a, 5 + 5 * rnd(i, 614), 0.022f); }
            for (int i = 0, n = m.some(12, 7); i < n; i++) { float born = 3 + 8.5f * i / n; bit(m, i % 3 == 0 ? TURF : CLOD, ride(born, len) - 0.6f, G + 0.1f, 1.2f * s, -0.12f * rnd(i, 621), 0.22f + 0.22f * rnd(i, 622), s * (0.05f + 0.12f * rnd(i, 623)), t - born, 0.6f, smooth((t - dur + 15 - 5 * rnd(i, 624)) / 6), 630 + i + 20 * s); }
            for (int k = 0; k < 7; k++) { float born = 2.8f + 1.35f * k; dust(m, ride(born, len) - 0.8f, 1.2f * s, -0.7f, 0.6f * s, 1.7f, 0.55f, (t - born) / 16, 2, 640 + 3 * k + s); } }
        // the ram pushes the air aside in front: two broken bow waves
        float rush = smooth((t - 3) / 1.5f) * (1 - smooth((t - 8) / 2.5f)); for (int s = -1; s < 2 && !drives; s += 2) for (int k = 0; k < 2; k++) { for (int i = 0; i < 9; i++) { float f = i / 8f; X[i] = x + 2.5f - 3.6f * f * f - 0.4f * k; Y[i] = -0.55f + 0.5f * k + 0.35f * f; Z[i] = s * (0.35f + (1.7f + 0.5f * k) * f); } stroke(m, 9, 0.05f, 0.24f, 0.5f, -0.3f * t, k == 0 ? 0xFFF2F7FB : 0xFF39424E, rush); }
        // it clamps shut round him, and it comes apart
        sparks(m, 0.9f, -0.6f, 0, 0.04f, 0.16f, 0, 0.42f, t - 1.6f, 26, 12, 0.020f, 650); if (wreck > 0) { sparks(m, x, G + 0.4f, 1.2f * cy, 0.05f, 0.16f, 0.08f, 0.4f, wreck, 30, 14, 0.024f, 651); bits(m, x, G + 0.5f, 0.4f, 0.03f, 0.26f, 0, 0.20f, wreck, 12, 7, 0.45f, end, false, 652); ringdust(m, x, 0, 1.4f, 1.6f, 0.6f, (wreck - 3) / 15, 9, 653); }
    }
    /** The wheel turns round its own axle first, then it leans, then it is turned with the car. */
    private static void wheel(MagicMesh m, float x, float y, float z, float roll, float yaw, float spin) { PaintFigure.bend(4, roll, yaw, 0); WHEEL_SPIN = spin; CHARIOT.part(m, 4, x, y, z, U); }
    private static float WHEEL_SPIN;

    // ------------------------------------------------------------------ Iron Maiden: a cage
    /** Seven flat bars stand up out of the ground round the foe like an opened hand, fall shut, and a cap with a bolt is driven down on them. Nothing in it is sharp; the foe stands upright between the bars and can be seen. At the end the bolt shoots out, the bars fall open and lie there like the spokes of a wheel. */
    private static void cage(MagicMesh m, float t, float dur) {
        float hold = dur - 20, size = 0.066f, r = 1.22f, end = smooth((t - dur + 8) / 7), pull = clamp((t - 2.6f) / 3), shut = pull * pull * pull, a = t - 5.6f, open = t - hold, rattle = a > 6 && open < 0 ? (float) Math.exp(-((t - 9) % 13) / 2.5f) * 0.05f * sin(t * 6) : 0;
        for (int k = 0; k < 7; k++) {
            float yaw = PI / 2 + PI / 7 + TAU * k / 7, nx = sin(yaw), nz = cos(yaw), born = 0.2f + 0.28f * ((k * 3) % 7), up = slam((t - born) / 1.8f), h = 1.0f * (1 - up) + 0.35f * end * end, drop = clamp((open - 0.5f * ((k * 3) % 7)) / 6), f = drop * drop, bounce = a > 0 ? 0.10f * sin(a * 2.2f) * (float) Math.exp(-a / 2.2f) : 0; if (t <= born || end >= 1) continue;
            PaintFigure.rest(); PaintFigure.bend(1, mix(1.05f, 0.02f, shut) + bounce * 0.5f + rattle + (1.50f - 0.02f) * f, 0, 0); PaintFigure.bend(2, mix(0.55f, -0.76f, shut) + bounce + 0.76f * f, 0, 0); BAR.draw(m, nx * r, G - h, nz * r, size, yaw, 0, h > 0.02f ? h : -9, 99, 0.03f, WHITE);
            dust(m, nx * r, nz * r, nx, nz, 1.0f, 0.36f, (t - born) / 12, 1, 700 + k); furrow(m, nx * (r - 0.3f), nz * (r - 0.3f), nx * (r + 0.9f), nz * (r + 0.9f), 0.20f, ease((t - born) / 2), end, 710 + k); if (open > 0) { dust(m, nx * (r + 1.8f), nz * (r + 1.8f), nx, nz, 0.9f, 0.42f, (open - 6 - 0.5f * ((k * 3) % 7)) / 12, 1, 720 + k); sparks(m, nx * (r + 2.2f), G + 0.1f, nz * (r + 2.2f), nx * 0.1f, 0.12f, nz * 0.1f, 0.25f, open - 6 - 0.5f * ((k * 3) % 7), 5, 3, 0.02f, 730 + k); }
            float w = TAU * (k + 0.5f) / 7; if (a > 0 && a < 9) sparks(m, nx * 0.42f, 2.52f, nz * 0.42f, nx * 0.14f, 0.05f, nz * 0.14f, 0.16f, a, 6, 3, 0.020f, 740 + k);
        }
        // the cap comes down, its bolt is screwed home
        float down = clamp((t - 5) / 2.4f), top = 2.50f, cy = mix(5.4f, top, down * down) + rattle * 0.4f, turn = 2.6f * ease((t - 7.4f) / 3); if (t > 5 && end < 1) { float q = Math.max(0, open), fly = q > 0 ? 0.42f * q - 0.045f * q * q : 0, py = Math.max(G + 0.12f, cy + (q > 0 ? 0.5f * fly : 0)); if (q > 0 && cy + 0.5f * fly < G + 0.12f) py = G + 0.12f; PaintFigure.rest(); PaintFigure.bend(0, 0.24f * Math.min(q, 9), turn, 0); CAP.part(m, 0, 0.14f * Math.min(q, 10), py - 0.4f * end, 0.10f * Math.min(q, 10), size); float by = Math.max(G + 0.12f, cy + 0.75f * (1 - ease((t - 7.4f) / 3)) + (q > 0 ? fly * 1.3f + 0.2f : 0.05f)); PaintFigure.bend(1, 0.5f * Math.min(q, 10), turn * 2, 0.4f * Math.min(q, 10)); CAP.part(m, 1, -0.10f * Math.min(q, 11), by - 0.4f * end, 0.16f * Math.min(q, 11), size); }
        float c = t - 7.4f; if (c > 0) { sparks(m, 0, top + 0.2f, 0, 0, 0.16f, 0, 0.55f, c, 34, 16, 0.024f, 750); bits(m, 0, top + 0.1f, 0, 0, 0.10f, 0, 0.20f, c, 8, 5, 0.34f, end, false, 751); ringdust(m, 0, 0, 1.3f, 1.7f, 0.5f, c / 14, 9, 752); } if (open > 0) { sparks(m, 0, top + 0.2f, 0, 0, 0.26f, 0, 0.5f, open, 30, 14, 0.024f, 755); bits(m, 0, top, 0, 0, 0.20f, 0, 0.22f, open, 9, 5, 0.38f, end, false, 756); }
        // every 13 ticks the prisoner throws himself against it: it rings, sparks and scale fall off the joints
        if (a > 6 && open < 2) { float q = (t - 9) % 13; int k = (int) ((t - 9) / 13) * 3 % 7; float yaw = PI / 2 + PI / 7 + TAU * k / 7; sparks(m, sin(yaw) * 1.15f, 1.65f, cos(yaw) * 1.15f, sin(yaw) * 0.12f, 0.08f, cos(yaw) * 0.12f, 0.25f, q, 16, 8, 0.022f, 760 + k); }
    }
}
