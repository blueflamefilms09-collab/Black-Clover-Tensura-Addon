package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Demon Light Magic: black light with a white rim and a magenta bloom; horns, fangs and eyes that open. */
final class DemonLightSpells extends MagicArt {
    private static final String[] PAGES = {"demon_light_strike", "light_sword_of_judgment", "blinding_flash", "bright_judgment_whip", "prism_breaker", "purging_light", "light_prison", "light_step",
            "veil_of_black_light", "eclipse_domain", "light_shaft_of_divine_punishment", "demon_dawn", "black_light_ray", "demon_arrows_of_judgment", "demon_heaven_splitting_flash"};
    private static final int STRIKE = 0, SWORD = 1, FLASH = 2, WHIP = 3, PRISM = 4, PURGE = 5, PRISON = 6, STEP = 7, VEIL = 8, ECLIPSE = 9, SHAFT = 10, DAWN = 11, RAY = 12, ARROWS = 13, HEAVEN = 14;
    private static final int BLACK = 0xFF06020A, INK = 0xFF150720, PLUM = 0xFF3C1250, DEEP = 0xFF86106A, MAGENTA = 0xFFFF3AD0, PALE = 0xFFF2EAFF, LILAC = 0xFFC9A8FF;
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure EYE = new PaintFigure("demon_light_eye", KIT), SHARD = new PaintFigure("demon_light_shard", KIT), ARROW = new PaintFigure("demon_light_arrow", KIT),
            MIRROR = new PaintFigure("demon_light_mirror", KIT), WING = new PaintFigure("demon_light_wing", KIT), HAND = new PaintFigure("demon_light_hand", KIT);
    private static final float[] S = new float[10];
    @Override String[] pages() { return PAGES; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case STRIKE -> needle(m, t, dur, len, p);
            case SWORD -> shardThrown(m, t, dur, len, p);
            case WHIP -> whip(m, t, dur, len, p);
            case PRISM -> prism(m, t, dur, len, p);
            case PRISON -> barsFly(m, t, dur, len);
            case STEP -> step(m, t, dur, len);
            case RAY -> ray(m, t, dur, len);
            case ARROWS -> arrows(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case FLASH -> flash(m, t, dur, r);
            case PURGE -> purge(m, t, dur, r);
            case PRISON -> prison(m, t, dur, r);
            case ECLIPSE -> eclipse(m, t, dur, r);
            case SHAFT -> verdictSeal(m, t, dur, r);
            case DAWN -> sunrise(m, t, dur, r);
            case HEAVEN -> skySplit(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case STRIKE -> needleStops(m, t, dur, p);
            case SWORD -> judged(m, t, dur, p);
            case WHIP -> coiled(m, t, dur, p);
            case PRISM -> glassBreaks(m, t, dur, p);
            case STEP -> arrive(m, t, dur, p);
            case VEIL -> { if (dur < 40) mirrorPing(m, t, dur, p); else veil(m, t, dur, p); }
            case SHAFT -> { if (p > 1.4f) column(m, t, dur, p); else if (p > 1.15f) gather(m, t, dur, p); else aftershock(m, t, dur, p); }   // the three bursts of this page differ by power
            case DAWN -> wings(m, t, dur, p);
            case ARROWS -> arrowStruck(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ the family's pieces
    /** A blade of black light from a point along d: black body, a white rim behind it. Widest at {@code belly} of its length. 2 faces. */
    private static void blade(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float w, float belly, int body, int edge, float left) {
        float l = FlowParts.len(dx, dy, dz);
        if (left < 0.03f || l < 0.03f || w < 0.004f) return;
        float ux = dx / l, uy = dy / l, uz = dz / l, ex = m.eye(0) - x - dx * 0.5f, ey = m.eye(1) - y - dy * 0.5f, ez = m.eye(2) - z - dz * 0.5f;
        float sx = uy * ez - uz * ey, sy = uz * ex - ux * ez, sz = ux * ey - uy * ex, k = FlowParts.len(sx, sy, sz), e = FlowParts.len(ex, ey, ez);
        if (k < 1e-4f) return;
        sx /= k; sy /= k; sz /= k;
        float rim = 0.035f + w * 0.22f, push = 0.04f / e, bx = x + dx * belly, by = y + dy * belly, bz = z + dz * belly;
        for (int o = 0; o < 2; o++) {
            float g = o == 0 ? rim : 0, v = o == 0 ? w + rim : w, back = o == 0 ? push : 0, ox = -ex * back, oy = -ey * back, oz = -ez * back; int c = alpha(o == 0 ? edge : body, left);
            m.node(x - ux * g + ox, y - uy * g + oy, z - uz * g + oz, 0.4f, 0.4f, c);
            m.node(bx + sx * v + ox, by + sy * v + oy, bz + sz * v + oz, 0.4f, 0.4f, c);
            m.node(bx - sx * v + ox, by - sy * v + oy, bz - sz * v + oz, 0.4f, 0.4f, c);
            m.node(x + dx + ux * g * 2.5f + ox, y + dy + uy * g * 2.5f + oy, z + dz + uz * g * 2.5f + oz, 0.4f, 0.4f, c);
            m.net(MOON, false, 2);
        }
    }

    private static void spike(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float w, float left) { blade(m, x, y, z, dx, dy, dz, w, 0.3f, BLACK, PALE, left); }

    /** A spiked star facing you: n points from r0 to r. */
    private static void star(MagicMesh m, float x, float y, float z, float r0, float r, float w, float turn, int n, float left) {
        if (r < 0.05f || left < 0.03f) return;
        m.facing(x, y, z, S);
        float rx = S[3], rz = S[5], ux = S[6], uy = S[7], uz = S[8];
        for (int i = 0; i < n; i++) {
            float a = turn + TAU * i / n, c = cos(a), d = sin(a), dx = rx * c + ux * d, dy = uy * d, dz = rz * c + uz * d, k = i % 2 == 0 ? 1 : 0.68f;
            spike(m, x + dx * r0, y + dy * r0, z + dz * r0, dx * (r - r0) * k, dy * (r - r0) * k, dz * (r - r0) * k, w * k, left);
        }
    }

    /** The demon light's sign: a four-point spiked cross with a bar across each arm. 16 faces. */
    private static void cross(MagicMesh m, float x, float y, float z, float r, float turn, float left) {
        if (r < 0.05f || left < 0.03f) return;
        m.facing(x, y, z, S);
        float rx = S[3], rz = S[5], ux = S[6], uy = S[7], uz = S[8];
        for (int i = 0; i < 4; i++) {
            float a = turn + TAU * i / 4, c = cos(a), d = sin(a), dx = rx * c + ux * d, dy = uy * d, dz = rz * c + uz * d, px = -rx * d + ux * c, py = uy * c, pz = -rz * d + uz * c;
            spike(m, x, y, z, dx * r, dy * r, dz * r, r * 0.14f, left);
            blade(m, x + dx * r * 0.55f - px * r * 0.24f, y + dy * r * 0.55f - py * r * 0.24f, z + dz * r * 0.55f - pz * r * 0.24f, px * r * 0.48f, py * r * 0.48f, pz * r * 0.48f, r * 0.05f, 0.5f, BLACK, PALE, left);
        }
    }

    /** A flat firm disk that faces you. */
    private static void disk(MagicMesh m, float x, float y, float z, float r, int n, float turn, int color) {
        if (r < 0.02f || color >>> 24 < 8) return;
        m.facing(x, y, z, S);
        for (int k = 0; k < 2; k++) for (int i = 0; i <= n; i++) {
            float a = turn + TAU * i / n, c = cos(a) * r * k, d = sin(a) * r * k;
            m.node(x + S[3] * c + S[6] * d, y + S[7] * d, z + S[5] * c + S[8] * d, 0.4f, 0.4f, color);
        }
        m.net(MOON, false, n + 1);
    }

    /** A black ball with a white rim and a dark magenta glow behind it. */
    private static void blackSun(MagicMesh m, float x, float y, float z, float r, float left) {
        if (r < 0.03f || left < 0.03f) return;
        m.halo(x, y, z, r * 1.2f, r * 2.6f, alpha(MAGENTA, 0.55f * left));
        m.facing(x, y, z, S);
        float back = r * 0.2f;
        disk(m, x - S[0] * back, y - S[1] * back, z - S[2] * back, r * 1.13f, m.some(20, 10), 0, alpha(PALE, left));
        disk(m, x - S[0] * back * 0.5f, y - S[1] * back * 0.5f, z - S[2] * back * 0.5f, r * 1.03f, m.some(20, 10), 0.16f, alpha(PLUM, left));
        m.orb(MOON, false, x, y, z, r, 0, alpha(BLACK, left), EVEN, m.some(16, 8));
    }

    /** A flat ring on the ground (or at height y): black, with a white and a magenta line along its edges. */
    private static void band(MagicMesh m, float x, float y, float z, float r, float wide, float left) {
        if (r < 0.05f || left < 0.03f) return;
        int n = Math.min(36, m.some(32, 14));
        for (int o = 0; o < 3; o++) {
            float a = o == 0 ? r - wide / 2 - 0.07f : o == 1 ? r - wide / 2 : r + wide / 2, b = o == 0 ? r + wide / 2 + 0.07f : o == 1 ? r + wide / 2 : r + wide / 2 + 0.2f;
            float up = y + (o == 0 ? 0.015f : 0.03f); int c = alpha(o == 0 ? PALE : o == 1 ? BLACK : MAGENTA, left);
            for (int k = 0; k < 2; k++) for (int i = 0; i <= n; i++) { float g = TAU * i / n, q = Math.max(0.01f, k == 0 ? a : b); m.node(x + cos(g) * q, up, z + sin(g) * q, 0.4f, 0.4f, c); }
            m.net(MOON, false, n + 1);
        }
    }

    /** A horned demon eye that looks at you; {@code open} 0 shut .. 1. {@code wide} its width in blocks without the horns. */
    private static void eye(MagicMesh m, float x, float y, float z, float wide, float open, float left) {
        if (left < 0.03f || wide < 0.1f) return;
        float dx = m.eye(0) - x, dy = m.eye(1) - y, dz = m.eye(2) - z;
        PaintFigure.rest();
        PaintFigure.bend(0, -(float) Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * 0.8f, 0, 0);
        PaintFigure.bend(1, -1.95f * open, 0, 0);
        PaintFigure.bend(2, 1.95f * open, 0, 0);
        EYE.draw(m, x, y, z, wide / 37f, (float) Math.atan2(dx, dz), 0, -99, 99, 0.1f, alpha(0xFFFFFFFF, left));
    }

    /** A rope of black light through X, Y, Z (n points): black where it faces you, white at its outline, a magenta bloom round it. */
    private static void rope(MagicMesh m, int n, int sides, float bloom, float left) { rope(m, n, sides, bloom, PALE, left); }
    private static void rope(MagicMesh m, int n, int sides, float bloom, int edge, float left) {
        if (left < 0.04f) return;
        rimmed(m, n, sides, BLACK, edge, left);
        if (bloom <= 0) return;
        for (int i = 0; i < n; i++) m.point(X[i], Y[i], Z[i], W[i] * bloom, alpha(MAGENTA, 0.45f * left));
        m.ribbon(SOFT, true, 0, 0.5f);
    }

    /** Black motes that fly out and up from a point. */
    private static void motes(MagicMesh m, float x, float y, float z, float reach, float e, int many, int salt) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float a = i * 2.39996f, u = rnd(i, salt) * 2 - 0.7f, d = reach * (0.35f + 0.65f * rnd(i, salt + 3)) * ease(e), dx = cos(a), dz = sin(a), l = reach * 0.17f * (1 - e);
            blade(m, x + dx * d, y + u * d * 0.7f, z + dz * d, dx * l, u * l * 0.7f, dz * l, l * 0.18f, 0.5f, BLACK, i % 3 == 0 ? MAGENTA : PALE, 1 - e * e);
        }
    }

    // ------------------------------------------------------------------ Demon Light Strike
    /** A long black needle from over the right shoulder, a cross-shaped head, two swept wings of speed and crosses left hanging along its path. */
    private void needle(MagicMesh m, float t, float dur, float len, float p) {
        float s = Math.max(0.85f, Math.min(1.4f, p / 0.9f)), out = 1 - smooth((t - dur + 3) / 3), front = len * clamp((t + 1) / dur);
        float open = span(t, -1, 1.5f, 4, 9);
        star(m, 3.4f, 0.25f, 0.25f, 1.0f, 1.0f + 0.85f * open * s, 0.13f * open, 0.45f + t * 0.06f, 8, open);
        m.halo(3.4f, 0.25f, 0.25f, 0.8f, 1.5f, alpha(MAGENTA, 0.5f * open));
        float side = 1 - smooth(front / 9), y = 0.3f * side, z = 0.8f * side;
        float tail = Math.max(1.8f, front - 8 * s), long_ = front - tail;
        if (long_ > 0.2f) {
            blade(m, front, y, z, -long_, 0, 0, 0.5f * s * clamp(front / 9 + 0.35f), 0.18f, BLACK, PALE, out);
            blade(m, front - 0.5f, y, z, -long_ * 0.6f, 0, 0, 0.07f * s, 0.3f, MAGENTA, MAGENTA, out);
            float hx = front - 1.3f, near = 0.4f + 0.6f * clamp((front - 3) / 6);              // the head and wings spread once clear of the eyes
            gem(m, front - 1.3f, y, z, 1, 0, 0, 2.4f * s * near, 2.0f * s * near, 0.68f * s * near, t * 0.3f, out);   // a thick faceted head
            for (int i = 0; i < 4; i++) {
                float a = TAU * i / 4 + t * 0.35f + 0.4f, c = cos(a), d = sin(a);
                spike(m, hx + 0.3f, y + c * 0.15f, z + d * 0.15f, -1.5f * s, c * 2.5f * s * near, d * 2.5f * s * near, 0.4f * s * near, out);
            }
            for (int k = -1; k <= 1; k += 2) {
                float w = Math.min(long_, 5);
                blade(m, front - 1.2f, y, z + k * 0.45f, -w, -0.1f, k * 2.1f * s * near, 0.24f * s * near, 0.25f, BLACK, LILAC, out);
                m.streak(STREAK, true, front - 1, y + 0.45f, z + k * 0.55f, -Math.min(long_, 4), 0, k * 0.3f, 0.09f, alpha(MAGENTA, 0.8f * out), alpha(MAGENTA, 0));
            }
        }
        for (int k = 0; k < m.some(5, 3); k++) {
            float x = 3.6f + k * 3.9f, born = dur * x / len - 1, age = t - born;
            if (age < 0 || x > len) continue;
            float left = (1 - smooth((age - 3) / 5)) * out;
            cross(m, x, 0.3f * (k % 2 * 2 - 1), 1.9f * (k % 2 * 2 - 1), (0.75f + 0.9f * ease(age / 3)) * s, 0.79f + age * 0.05f, left);
        }
    }

    /** Where the needle stops: four black lances run through the point from all sides. */
    private void needleStops(MagicMesh m, float t, float dur, float p) {
        float out = 1 - smooth((t - dur * 0.6f) / (dur * 0.4f)), g = ease(t / 3);
        for (int i = 0; i < 6; i++) {
            float x = way(i, 6, 0), y = way(i, 6, 1), z = way(i, 6, 2), r = 2.9f * p * (i % 2 == 0 ? 1 : 0.75f);
            spike(m, x * r * g, y * r * g, z * r * g, -x * r * 1.5f * g, -y * r * 1.5f * g, -z * r * 1.5f * g, 0.3f * p, out);
        }
        cross(m, 0, 0, 0, 1.3f * p * g, 0.79f, out);
        m.wave(0, 0, 0, 0, 1, 0, 2.4f * p, clamp(t / dur * 1.6f), MAGENTA);
        m.light(0, 0, 0, 1.6f * p, MAGENTA, span(t, 0, 1, 3, 9));
        motes(m, 0, 0, 0, 2.6f * p, t / dur, 14, 7);
    }

    // ------------------------------------------------------------------ Light Sword of Judgment
    /** A faceted shard of black glass about a point along the unit way d: four faces in two darks, bright edges. 12 faces. */
    private static void gem(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float back, float front, float w, float roll, float left) {
        if (left < 0.03f || w < 0.02f) return;
        float ux = 1, uy = 0, uz = 0;
        if (Math.abs(dy) < 0.9f) { float q = FlowParts.len(dz, 0, dx); ux = -dz / q; uz = dx / q; }
        float vx = dy * uz - dz * uy, vy = dz * ux - dx * uz, vz = dx * uy - dy * ux, tx = x - dx * back, ty = y - dy * back, tz = z - dz * back, fx = x + dx * front, fy = y + dy * front, fz = z + dz * front;
        for (int k = 0; k < 4; k++) {
            float a = roll + PI / 2 * k, b = a + PI / 2, ax = ux * cos(a) + vx * sin(a), ay = uy * cos(a) + vy * sin(a), az = uz * cos(a) + vz * sin(a), bx = ux * cos(b) + vx * sin(b), by = uy * cos(b) + vy * sin(b), bz = uz * cos(b) + vz * sin(b);
            int c = alpha(k == 0 ? PLUM : k == 2 ? INK : BLACK, left);
            m.node(tx, ty, tz, 0.4f, 0.4f, c); m.node(x + ax * w, y + ay * w, z + az * w, 0.4f, 0.4f, c); m.node(x + bx * w, y + by * w, z + bz * w, 0.4f, 0.4f, c); m.node(fx, fy, fz, 0.4f, 0.4f, alpha(DEEP, left));
            m.net(MOON, false, 2);
            int e = alpha(k % 2 == 0 ? PALE : MAGENTA, left);
            m.point(tx, ty, tz, 0.012f, e); m.point(x + ax * w * 1.03f, y + ay * w * 1.03f, z + az * w * 1.03f, w * 0.14f, e); m.point(fx, fy, fz, 0.012f, e);
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
    }
    /** One shard of judgment, huge, with four long lines through it: it swells as it leaves his side and drives on. */
    private void shardThrown(MagicMesh m, float t, float dur, float len, float p) {
        float out = 1 - smooth((t - dur + 3) / 3), front = len * clamp(t / dur), s = Math.max(0.8f, Math.min(1.4f, p / 0.8f)), x = front + 1.6f, roll = t * 0.12f + 0.2f;
        float grow = (0.45f + 0.55f * smooth((x - 1.6f) / 5)) * s;                 // small beside the eye, full a few blocks on
        gem(m, x, 0, 0, 1, 0, 0, 2.3f * grow, 1.9f * grow, 0.9f * grow, roll, out);
        for (int i = 0; i < 4; i++) {                                             // the four lines, each at its own place along the shard
            float a = roll + PI / 4 * i, at = x + (0.55f - 0.37f * i) * grow, cy = cos(a) * 2.6f * grow, cz = sin(a) * 2.6f * grow;
            for (int q = -1; q < 2; q += 2) blade(m, at, 0, 0, -0.8f * grow, cy * q, cz * q, 0.22f * grow, 0.3f, BLACK, i % 2 == 0 ? PALE : MAGENTA, out);
        }
        float l = Math.min(front - 1.2f, 7f);
        if (l > 0.5f) for (int q = -1; q < 2; q += 2) { blade(m, x - 1.5f * grow, 0, q * 0.3f, -l, 0, q * 0.9f, 0.11f * s, 0.12f, BLACK, MAGENTA, out); blade(m, x - 1.5f * grow, q * 0.3f, 0, -l * 0.8f, q * 0.9f, 0, 0.11f * s, 0.12f, BLACK, PALE, out); }
        m.halo(x, 0, 0, 1.0f, 2.6f * grow, alpha(MAGENTA, 0.45f * out));
        float born = span(t, -1, 1, 6, 11), rise = ease((t + 1) / 4);            // the shards that rose beside him, waiting their turn
        for (int i = 0; i < 4; i++) {
            float side = i < 2 ? -1 : 1, y = (i % 2 == 0 ? 1.35f : -0.1f) - 0.8f * (1 - rise), z = side * (i % 2 == 0 ? 1.7f : 2.5f), o = born * rise;
            gem(m, 2.4f, y, z, 1, 0, 0, 0.9f, 1.0f, 0.36f * o, side * 0.5f, born);
            for (int q = -1; q < 2; q += 2) blade(m, 2.4f, y - 0.8f * o, z - 0.8f * o * q, 0, 1.6f * o, 1.6f * o * q, 0.08f * o, 0.5f, BLACK, q < 0 ? PALE : MAGENTA, born);
        }
    }

    /** The judgment lands: a great shard drops point first through the body, four long lines snap through it in a star, the ground is nailed. */
    private void judged(MagicMesh m, float t, float dur, float p) {
        float out = 1 - smooth((t - dur * 0.6f) / (dur * 0.4f)), g = ease((t + 1) / 3.5f), k = Math.max(0.9f, p), y = 1.5f * k + 3.5f * (1 - g);
        gem(m, 0, y, 0, 0, -1, 0, 2.6f * k, 2.6f * k, 0.85f * k, 0.6f, out);
        m.facing(0, 0.9f * k, 0, S);
        float rx = S[3], rz = S[5], nx = S[0] * 0.95f * k, ny = S[1] * 0.95f * k, nz = S[2] * 0.95f * k;
        for (int i = 0; i < 4; i++) {
            float grow = ease((t - 1 - i * 0.5f) / 2.5f), half = 2.4f * k * grow * (i % 2 == 0 ? 1 : 0.75f), a = PI / 8 + PI / 4 * i, c = cos(a), d = sin(a), dx = (rx * c + S[6] * d) * half, dy = (S[7] * d) * half, dz = (rz * c + S[8] * d) * half;
            if (grow <= 0) continue;
            for (int q = -1; q < 2; q += 2) blade(m, nx, 0.9f * k + ny, nz, dx * q, dy * q, dz * q, 0.2f * k, 0.3f, BLACK, i % 2 == 0 ? PALE : MAGENTA, out);
        }
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6, c = cos(a), d = sin(a), o = ease((t - 2) / 3); gem(m, c * 1.7f * k, -0.45f, d * 1.7f * k, c * 0.45f, 0.89f, d * 0.45f, 0.6f * o, 0.9f * o * k, 0.22f * o * k, a, out); }
        m.wave(0, -0.9f, 0, 0, 1, 0, 2.6f * k, clamp(t / dur * 1.6f), MAGENTA);
        m.light(0, 0, 0, 1.5f * k, MAGENTA, span(t, 0, 1, 3, 8));
        motes(m, 0, 0, 0, 2.2f * k, t / dur, 10, 11);
    }

    // ------------------------------------------------------------------ Blinding Flash
    /** A great horned eye opens over the caster and the black light blooms from it: a fan of rays overhead, rays along the ground, a ring of fangs running out. */
    private void flash(MagicMesh m, float t, float dur, float r) {
        float out = 1 - smooth((t - dur + 7) / 7), bloom = ease((t - 2.5f) / 6), rise = ease(t / 3);
        float ex = 3.2f, ey = 2.4f + 1.7f * rise;
        if (bloom > 0) {
            m.halo(ex, ey, 0, 2.5f, 6 * bloom, alpha(DEEP, 0.75f * out));
            for (int i = 0, n = m.some(17, 9); i < n; i++) {
                float a = -0.35f + 3.84f * i / (n - 1), c = cos(a), d = sin(a), l = r * (i % 2 == 0 ? 0.86f : 0.56f) * bloom, q = 1.5f;
                l = d < 0 ? Math.min(l, (ey - 0.2f) / -d) : l;
                spike(m, ex + 0.5f, ey + d * q, c * q, 0.4f, d * (l - q), c * (l - q), 0.28f * (i % 2 == 0 ? 1 : 0.7f), out);
            }
            int rays = m.some(20, 10);
            for (int i = 0; i < rays; i++) {
                float a = TAU * (i + 0.5f) / rays, c = cos(a), d = sin(a), l = r * (i % 2 == 0 ? 1 : 0.74f) * bloom;
                blade(m, c * 1.6f, 0.06f, d * 1.6f, c * (l - 1.6f), 0, d * (l - 1.6f), 0.33f, 0.2f, BLACK, i % 2 == 0 ? PALE : MAGENTA, out);
            }
            band(m, 0, 0.02f, 0, r * bloom, 0.22f, out);
            for (int i = 0, n = m.some(24, 12); i < n; i++) {
                float a = TAU * i / n, c = cos(a) * r * bloom, d = sin(a) * r * bloom;
                spike(m, c, 0, d, c * 0.07f, (i % 2 == 0 ? 1.5f : 0.9f) * bloom, d * 0.07f, 0.2f, out);
            }
        }
        eye(m, ex, ey, 0, 3.6f * (0.4f + 0.6f * rise), ease((t - 1.5f) / 3.5f), out);
        m.light(ex - 0.3f, ey, 0, 3.4f, MAGENTA, span(t, 3, 4.5f, 6, 11));
    }

    // ------------------------------------------------------------------ Bright Judgment Whip
    private static void lash(MagicMesh m, float t, float from, float len, float side, float seed, float fade) {
        float age = t - from, e = ease((age + 1) / 3.2f), left = fade * (1 - smooth((age - 7) / 3));
        if (age < -0.5f || left < 0.04f) return;
        int n = Math.max(14, m.some(24, 14));
        float wide = 3.6f * (1 - 0.6f * smooth((age - 2) / 5));
        for (int i = 0; i < n; i++) {
            float f = i / (n - 1f) * e, bow = sin(PI * (float) Math.pow(Math.min(1, f * 1.02f), 0.6f));
            X[i] = mix(0.5f, len, f);
            Y[i] = -0.25f * (1 - f) + bow * (1.3f + 0.9f * seed) * (1 - 0.6f * smooth((age - 1) / 5)) + 0.35f * sin(f * 9 - age * 1.9f) * bow;
            Z[i] = side * (0.75f * (1 - f) + bow * wide) + 0.45f * sin(f * 13 - age * 2.4f + seed) * bow;
            W[i] = (0.3f * (1 - 0.6f * f) + 0.03f) * smooth(f * 2.2f + 0.3f);
        }
        rimmed(m, n, 6, BLACK, PLUM, left);
        for (int i = 0; i < n; i++) m.point(X[i], Y[i] + W[i] * 1.05f, Z[i], W[i] * 0.3f, alpha(MAGENTA, left));
        m.ribbon(RIBBON, false, 0, 0.5f);
        for (int i = 2; i < n - 1; i += 2) {
            float dx = X[i + 1] - X[i - 1], dz = Z[i + 1] - Z[i - 1], l = Math.max(1e-4f, FlowParts.len(dx, 0, dz)), k = i % 4 == 0 ? 1 : -1, nx = -dz / l * k, nz = dx / l * k;
            float q = clamp((X[i] - 1.2f) / 3);                                                      // thorns grow away from the eyes
            spike(m, X[i], Y[i], Z[i], (nx * 1.0f - dx / l * 0.7f) * q, 0.55f * k * q, (nz * 1.0f - dz / l * 0.7f) * q, 0.2f * q, left);
        }
        if (age > 1.5f) cross(m, len - 0.4f, 0, 0, (0.9f + 1.5f * ease((age - 1.5f) / 3)), 0.3f + side * 0.45f, left);
    }

    /** Two lashes of a thorned whip of black light, the first from the right and wide, the second from the left. */
    private void whip(MagicMesh m, float t, float dur, float len, float p) {
        float out = 1 - smooth((t - dur + 4) / 4);
        lash(m, t, 0, len, 1, 0.4f, out);
        lash(m, t, 7, len, -1, 1, out);
        float open = span(t, -1, 1, 3, 7) + span(t, 6, 8, 10, 14);
        star(m, 2.0f, -0.6f, 1.4f, 0.3f, 1.0f * open, 0.09f * open, 0.7f + t * 0.1f, 6, open);
    }

    /** The whip wraps what it found: two thorned coils draw tight round the body. */
    private void coiled(MagicMesh m, float t, float dur, float p) {
        float out = 1 - smooth((t - dur * 0.65f) / (dur * 0.35f)), tight = ease(t / 4);
        for (int k = 0; k < 2; k++) {
            int n = Math.max(12, m.some(22, 12));
            float rad = (2.4f - 1.2f * tight) * p;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), a = f * TAU * 1.25f + k * PI + t * 0.45f;
                X[i] = cos(a) * rad; Z[i] = sin(a) * rad; Y[i] = (f - 0.5f) * (k == 0 ? 1.3f : -1.3f) * p; W[i] = 0.2f * p * sin(PI * (0.08f + 0.84f * f)) + 0.02f;
            }
            rimmed(m, n, 5, BLACK, PLUM, out);
            for (int i = 0; i < n; i++) m.point(X[i], Y[i] + W[i] * 1.05f, Z[i], W[i] * 0.3f, alpha(MAGENTA, out));
            m.ribbon(RIBBON, false, 0, 0.5f);
            for (int i = 3; i < n - 2; i += 4) spike(m, X[i], Y[i], Z[i], X[i] * 0.9f, 0.3f, Z[i] * 0.9f, 0.18f * p, out);
        }
        for (int k = 0; k < 5; k++) { float a = TAU * k / 5 + 0.7f, c = cos(a), d = sin(a); spike(m, c * 0.7f * p, -0.2f, d * 0.7f * p, c * 0.9f * p * tight, 3.0f * p * tight, d * 0.9f * p * tight, 0.22f * p, out); }
        star(m, 0, 0.1f, 0, 0.5f * p, 3.4f * p * ease(t / 3), 0.24f * p * (1 - t / dur), 0.2f, 8, out * (1 - smooth((t - 4) / 5)));
        m.light(0, 0, 0, 1.4f * p, MAGENTA, span(t, 0, 1, 3, 7));
        motes(m, 0, 0, 0, 2.2f * p, t / dur, 8, 17);
    }

    // ------------------------------------------------------------------ Prism Breaker
    /** A triangle of black bars round the line, the prism's face, a horn at each corner. */
    private static void triangle(MagicMesh m, float x, float r, float turn, float bar, float left) {
        if (left < 0.04f || r < 0.1f) return;
        for (int i = 0; i < 3; i++) {
            float a = turn + TAU * i / 3, b = turn + TAU * (i + 1) / 3;
            for (int k = 0; k < 3; k++) { float f = k / 2f; X[k] = x; Y[k] = mix(cos(a) * r, cos(b) * r, f); Z[k] = mix(sin(a) * r, sin(b) * r, f); W[k] = bar; }
            rimmed(m, 3, 4, BLACK, PALE, left);
            spike(m, x, cos(a) * r, sin(a) * r, 0, cos(a) * r * 0.5f, sin(a) * r * 0.5f, bar * 2.2f, left);
        }
    }

    /** A three-faced beam, black, plum and magenta, out of a turning prism; the barriers on its way break into flying glass. */
    private void prism(MagicMesh m, float t, float dur, float len, float p) {
        float out = 1 - smooth((t - dur + 5) / 5), on = ease((t - 1) / 2), thick = (0.8f + 0.12f * sin(t * 1.3f)) * (0.3f + 0.7f * on) * (0.25f + 0.75f * out);
        float born = ease((t + 1) / 3);
        triangle(m, 2.3f, 2.0f * born, t * 0.09f, 0.13f, out);
        triangle(m, 3.3f, 1.35f * born, PI / 3 - t * 0.09f, 0.09f, out);
        if (on > 0) {
            float end = 2 + (len - 2) * on;
            int n = Math.max(6, m.some(14, 6));
            for (int f = 0; f < 3; f++) {
                int col = alpha(f == 0 ? BLACK : f == 1 ? PLUM : DEEP, out);
                for (int k = 0; k < 2; k++) for (int i = 0; i <= n; i++) {
                    float x = 1.6f + (end - 1.6f) * i / n, a = TAU * (f + k) / 3 + x * 0.16f - t * 0.12f, q = thick * smooth(i / 1.5f + 0.25f);
                    m.node(x, cos(a) * q, sin(a) * q, 0.4f, 0.4f, col);
                }
                m.net(MOON, false, n + 1);
            }
            for (int f = 0; f < 3; f++) {
                for (int i = 0; i <= n; i++) {
                    float x = 1.6f + (end - 1.6f) * i / n, a = TAU * f / 3 + x * 0.16f - t * 0.12f, q = thick * smooth(i / 1.5f + 0.25f) * 1.05f;
                    m.point(x, cos(a) * q, sin(a) * q, 0.085f, alpha(f == 0 ? PALE : f == 1 ? MAGENTA : LILAC, out));
                }
                m.ribbon(RIBBON, false, 0, 0.5f);
            }
            for (int i = 0; i <= n; i++) m.point(1.6f + (end - 1.6f) * i / n, 0, 0, thick * 2.6f, alpha(MAGENTA, 0.28f * out));
            m.ribbon(SOFT, true, 0, 0.5f);
            for (int f = 0; f < 3; f++) {                                                  // the light splits where it ends
                float a = TAU * f / 3 + end * 0.16f - t * 0.12f;
                spike(m, end - 0.3f, 0, 0, 2.6f * on, cos(a) * 1.9f, sin(a) * 1.9f, 0.22f, out);
            }
        }
        for (int k = 1, n = 5; k <= n; k++) {                                              // the server's five points where barriers break
            float x = len * k / n - 1.2f, age = t - 1 - k * 0.7f, e = clamp(age / 9);
            if (age < 0 || e >= 1) continue;
            float left = (1 - smooth((e - 0.5f) * 2)) * out, fly = 1.15f + 1.6f * ease(e);
            for (int i = 0; i < 6; i++) {
                float a = TAU * (i + 0.5f) / 6 + k, b = a + 0.85f, ya = cos(a) * fly, za = sin(a) * fly;
                blade(m, x + e * (rnd(i, k) - 0.5f) * 2, ya, za, e * (rnd(i, k + 3) - 0.5f) * 1.5f, cos(b) * fly - ya, sin(b) * fly - za, 0.13f * (1 - e * 0.5f), 0.5f, i % 2 == 0 ? PLUM : BLACK, PALE, left);
            }
        }
    }

    /** The beam's end: a great triangle of black glass stands on the point, breaks in six pieces and splits the light into a fan of hard rays. */
    private void glassBreaks(MagicMesh m, float t, float dur, float p) {
        float out = 1 - smooth((t - dur * 0.6f) / (dur * 0.4f)), e = ease((t - 2) / (dur - 2)), up = ease((t + 1) / 3);
        float k = Math.max(1.1f, Math.min(1.7f, p)), r = 2.1f * k * up, y = 0.4f;
        m.facing(0, y, 0, S);
        float rx = S[3], rz = S[5], uy = S[7], ux = S[6], uz = S[8];
        for (int i = 0; i < 6; i++) {                                               // the triangle, each side in two halves
            int side = i / 2; float a0 = PI / 2 + TAU * side / 3, a1 = a0 + TAU / 3, f0 = (i % 2) * 0.5f, f1 = f0 + 0.5f, n = a0 + TAU / 6, turn = (i % 2 == 0 ? -0.6f : 0.6f) * e, drift = 1.2f * k * e;
            float x0 = mix(cos(a0), cos(a1), f0) * r, y0 = mix(sin(a0), sin(a1), f0) * r, x1 = mix(cos(a0), cos(a1), f1) * r, y1 = mix(sin(a0), sin(a1), f1) * r;
            float cx = (x0 + x1) / 2, cy = (y0 + y1) / 2, hx = (x1 - x0) / 2, hy = (y1 - y0) / 2, qx = hx * cos(turn) - hy * sin(turn), qy = hx * sin(turn) + hy * cos(turn);
            cx += cos(n) * drift; cy += sin(n) * drift;
            float ax = cx - qx, ay = cy - qy;
            blade(m, rx * ax + ux * ay, y + uy * ay, rz * ax + uz * ay, rx * 2 * qx + ux * 2 * qy, uy * 2 * qy, rz * 2 * qx + uz * 2 * qy, 0.26f * k, 0.5f, i % 2 == 0 ? PLUM : BLACK, PALE, out);
        }
        for (int i = 0; i < 5; i++) {                                               // the light it splits, thrown up and out in a fan
            float a = -PI / 2 + (i - 2) * 0.62f, l = 3.4f * k * ease((t - 1.5f) / 4), c = cos(a), d = -sin(a) * 0.55f + 0.25f;
            blade(m, 0, y, 0, rx * c * l + ux * d * l, uy * d * l, rz * c * l + uz * d * l, 0.2f * k, 0.8f, i % 2 == 0 ? MAGENTA : DEEP, i % 2 == 0 ? PALE : LILAC, out);
        }
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.5f, go = (0.4f + 2.0f * e) * k, c = cos(a), d = sin(a), dx = rx * c + ux * d, dy = uy * d, dz = rz * c + uz * d, w = (1 - 0.5f * e) * k;
            gem(m, dx * go, y + dy * go, dz * go, dx, dy, dz, 0.3f * w, 0.75f * w, 0.24f * w, a + e * 3, out * up); }
        m.light(0, y, 0, 1.8f * k, MAGENTA, span(t, 0, 1, 2, 7));
        motes(m, 0, y, 0, 2.4f * k, t / dur, 10, 23);
    }

    // ------------------------------------------------------------------ Purging Light
    /** A tongue of black fire: a solid stepped body with a magenta fringe behind it, licking. */
    private static void blackFlame(MagicMesh m, float x, float z, float high, float half, float t, int seed, float left) {
        if (high < 0.1f || left < 0.04f) return;
        m.facing(x, 0, z, S);
        float rx = S[3], rz = S[5], fx = S[0], fz = S[2];
        int step = (int) (t / 2);
        for (int o = 0; o < 2; o++) {
            float push = o == 0 ? -0.07f : 0;
            for (int q = 0; q <= 6; q++) {
                float f = q / 6f, lean = 0.3f * half * sin(t * 0.55f + seed * 1.7f - f * 4) * f * 3, wob = 0.75f + 0.5f * rnd(q + step * 7, seed);
                float w = half * (q == 0 ? 0.8f : (1 - f) * wob * 1.45f) + (o == 0 ? 0.1f : 0), up = high * f * (o == 0 ? 1.1f : 1);
                for (int k = -1; k <= 1; k += 2) m.node(x + rx * (lean + k * w) + fx * push, up, z + rz * (lean + k * w) + fz * push, 0.4f, 0.4f, alpha(o == 0 ? MAGENTA : BLACK, left));
            }
            m.net(MOON, false, 2);
        }
        for (int q = 0; q <= 4; q++) { float f = q / 4f; m.point(x + fx * 0.05f, 0.1f + high * 1.25f * f, z + fz * 0.05f, half * (0.45f - 0.35f * f), alpha(MAGENTA, left * (0.8f - 0.6f * f))); }
        m.ribbon(FLAME, true, 0.8f, t * 0.07f + seed * 0.37f);
    }

    /** Holy fire, dark: rings of black flame roll outward from the caster, spiked crosses drive down into the ground, one great cross rises overhead. */
    private void purge(MagicMesh m, float t, float dur, float r) {
        float out = 1 - smooth((t - dur + 8) / 8), wave = ease((t + 1) / 14);
        float outer = mix(1.6f, r - 0.4f, wave);
        for (int i = 0, n = m.some(26, 13); i < n; i++) {
            float a = TAU * i / n + 0.12f, c = cos(a) * outer, d = sin(a) * outer;
            blackFlame(m, c, d, (1.6f + 1.5f * rnd(i, 5)) * ease((t + 1) / 4) * (0.35f + 0.65f * out), 0.56f, t, i, out);
        }
        float in = mix(1.4f, r * 0.55f, ease((t - 5) / 12));
        for (int i = 0, n = m.some(14, 7); i < n && t > 5; i++) {
            float a = TAU * i / n + 0.5f, c = cos(a) * in, d = sin(a) * in;
            blackFlame(m, c, d, (0.8f + 0.6f * rnd(i, 9)) * ease((t - 5) / 5) * out, 0.38f, t, i + 40, out);
        }
        band(m, 0, 0.02f, 0, outer, 0.18f, out);
        for (int i = 0; i < 6; i++) {                                                     // the crosses fall
            float a = TAU * i / 6 + 0.02f, c = cos(a) * r * 0.74f, d = sin(a) * r * 0.74f, age = t - 2 - i * 1.3f, fall = 5 * (1 - ease(age / 4));
            if (age < 0) continue;
            blade(m, c, fall + 3.1f, d, 0, -3.2f, 0, 0.26f, 0.22f, BLACK, PALE, out);
            m.facing(c, fall + 2.2f, d, S);
            blade(m, c - S[3] * 0.9f, fall + 2.2f, d - S[5] * 0.9f, S[3] * 1.8f, 0, S[5] * 1.8f, 0.17f, 0.5f, BLACK, PALE, out);
            m.streak(STREAK, true, c, fall + 0.1f, d, 0, 3.6f, 0, 0.3f, alpha(MAGENTA, 0.8f * out * (1 - smooth((age - 4) / 8))), alpha(MAGENTA, 0));
        }
        float up = ease(t / 6);
        cross(m, 0, 2.2f + 1.4f * up, 0, 1.55f * up * (0.6f + 0.4f * out), 0, out);
        m.halo(0, 2.2f + 1.4f * up, 0, 0.8f, 2.4f * up, alpha(MAGENTA, 0.6f * out));
        m.wave(0, 0.4f, 0, 0, 1, 0, r, clamp(t / 16), MAGENTA);
    }

    // ------------------------------------------------------------------ Light Prison
    /** Four bars fly out wide from the caster and close on the target. */
    private void barsFly(MagicMesh m, float t, float dur, float len) {
        float out = 1 - smooth((t - dur + 3) / 3), f = clamp(t / (dur * 0.75f));
        for (int i = 0; i < 4; i++) {
            float sz = i < 2 ? -1 : 1, sy = i % 2 == 0 ? 1.15f : -0.35f;
            float x = mix(0.8f, len - 1.0f, f), swell = sin(PI * Math.min(1, 0.22f + f * 0.78f));
            float y = sy * swell * 1.15f, z = sz * swell * (i % 2 == 0 ? 1.7f : 2.2f);
            float back = Math.min(x, 3.6f), f0 = clamp(f - back / len), sw0 = sin(PI * Math.min(1, 0.22f + f0 * 0.78f));
            float x0 = x - back, y0 = sy * sw0 * 1.15f, z0 = sz * sw0 * (i % 2 == 0 ? 1.7f : 2.2f);
            for (int k = 0; k < 4; k++) { float q = k / 3f; X[k] = mix(x0, x, q); Y[k] = mix(y0, y, q); Z[k] = mix(z0, z, q); W[k] = 0.08f + 0.22f * q; }
            rope(m, 4, 5, 2.4f, PLUM, out);
            spike(m, x, y, z, 1.6f, (y - y0) / back * 1.6f, (z - z0) / back * 1.6f, 0.5f, out);
            cross(m, x, y, z, 0.75f, t * 0.2f, out);
        }
        float ring = ease((t - 4) / 5);
        if (ring > 0) star(m, len, 0, 0, 2.6f - 1.4f * ring, 2.9f - 0.9f * ring, 0.16f, t * 0.2f, 8, out * ring);
    }

    /** A horned cage of black light: eight bars slam down one after another, bands close, and an eye opens on top to watch. */
    private void prison(MagicMesh m, float t, float dur, float r) {
        float out = 1 - smooth((t - dur + 7) / 7), burstOut = smooth((t - dur + 7) / 7), q = r * 0.82f * (1 + 0.35f * burstOut);
        for (int i = 0; i < 8; i++) {
            float a = TAU * i / 8 + 0.39f, c = cos(a) * q, d = sin(a) * q, age = t - i * 0.45f, fall = 4.5f * (1 - ease(age / 3.5f));
            if (age < 0) continue;
            for (int k = 0; k < 4; k++) { float h = k / 3f; X[k] = c * (1 - 0.12f * h * h); Z[k] = d * (1 - 0.12f * h * h); Y[k] = fall + 0.05f + 3.0f * h; W[k] = 0.11f; }
            rimmed(m, 4, 5, BLACK, PALE, out);
            spike(m, X[3], Y[3], Z[3], c * 0.32f, 1.05f, d * 0.32f, 0.17f, out);                      // horns
            spike(m, c, fall + 0.5f, d, -c * 0.1f, -0.7f, -d * 0.1f, 0.14f, out);
        }
        float shut = ease((t - 3) / 4);
        if (shut > 0) {
            hoop(m, 0, 0.45f, 0, 0, 1, 0, q * (2 - shut), 0.1f, 0.09f, t * 0.03f, 20, BLACK, PLUM, out * shut);
            hoop(m, 0, 2.6f, 0, 0, 1, 0, q * 0.9f * (2 - shut), 0.12f, 0.12f, -t * 0.03f, 20, BLACK, PLUM, out * shut);
            band(m, 0, 0.02f, 0, r, 0.2f, out * shut);
            for (int i = 0; i < 8; i++) {                                                        // the light between the bars
                float a = TAU * i / 8 + 0.39f, b = a + TAU / 8, age = (t * 0.12f + i * 0.37f) % 1;
                float y = 0.5f + 2 * age;
                m.point(cos(a) * q, y, sin(a) * q, 0.05f, alpha(MAGENTA, out * shut)); m.point(cos(b) * q, y + 0.35f, sin(b) * q, 0.05f, alpha(MAGENTA, out * shut));
                m.ribbon(RIBBON, false, 0, 0.5f);
            }
        }
        eye(m, 0, 4.0f, 0, 1.9f, ease((t - 6) / 4), out * ease((t - 3) / 3));
        m.halo(0, 1.3f, 0, 1.2f, 2.6f, alpha(DEEP, 0.55f * out * shut));
    }

    // ------------------------------------------------------------------ Light Step
    /** A black shape of the caster left behind, feet at y. */
    private static void shade(MagicMesh m, float x, float y, float z, float left) {
        if (left < 0.04f) return;
        for (int o = 0; o < 6; o++) {
            float cz = o < 2 ? (o == 0 ? -0.13f : 0.13f) : o < 4 ? (o == 2 ? -0.38f : 0.38f) : 0, cy = o < 2 ? 0.38f : o < 5 ? 1.1f : 1.72f;
            float hy = o == 5 ? 0.22f : 0.37f, hz = o == 2 || o == 3 ? 0.11f : o == 4 ? 0.25f : o == 5 ? 0.23f : 0.11f, hx = o == 5 ? 0.23f : 0.13f;
            box(m, x, y + cy, z + cz, hx, 0, 0, 0, hy, 0, 0, 0, hz, BLACK, PLUM, left);
        }
        for (int k = -1; k <= 1; k += 2) {
            blade(m, x - 0.24f, y + 1.74f, z + k * 0.08f, 0, 0.03f, k * 0.14f, 0.05f, 0.5f, MAGENTA, MAGENTA, left);                       // eyes
            spike(m, x, y + 1.9f, z + k * 0.17f, -0.2f, 0.55f, k * 0.3f, 0.09f, left);                                                     // horns
        }
    }

    /** The caster is a line of black light: a broad jagged streak, speed lines beside it, horned after-images left where he passed. */
    private void step(MagicMesh m, float t, float dur, float len) {
        float out = 1 - smooth((t - dur + 5) / 5), front = len * ease((t + 1) / 4.5f);
        int n = 11;
        float end = Math.max(0.6f, front - 0.4f);
        for (int i = 0; i < n; i++) {
            float f = i / (n - 1f), kink = i == 0 || i == n - 1 ? 0 : (i % 2 == 0 ? 1 : -1) * (0.25f + 0.45f * rnd(i, 4));
            X[i] = end * f; Y[i] = -0.15f + kink * 0.55f; Z[i] = kink * 0.9f; W[i] = (0.08f + 0.3f * f) * (0.3f + 0.7f * out);
        }
        rope(m, n, 6, 2.5f, out);
        for (int k = 0; k < 6; k++) {
            float z = (k % 2 == 0 ? -1 : 1) * (0.9f + 0.33f * (k / 2)), y = -0.85f + 0.55f * (k / 2) + 0.2f * (k % 2), x = end * (0.35f + 0.6f * rnd(k, 8));
            blade(m, x + 2.4f, y, z, -4.6f, 0, z * 0.22f, 0.075f, 0.2f, BLACK, k % 2 == 0 ? PALE : MAGENTA, out * clamp((end - x) * 2 + 1));
        }
        for (int k = 0; k < 3; k++) {
            float x = len * (0.16f + 0.27f * k), passed = front - x;
            if (passed < 0) continue;
            float z = (k % 2 == 0 ? 1.25f : -1.25f), left = out * (1 - smooth((t - 3 - k * 2.2f) / 5));
            shade(m, x, -1, z, left);
            cross(m, x + 1.4f, 0.1f, -z * 0.6f, 1.15f * ease(passed / 3), 0.79f, left);
        }
        float go = span(t, -1, 1, 3, 7);
        star(m, 0.3f, -0.2f, 0, 0.5f, 2.2f * go, 0.18f * go, 0.3f, 8, go);
    }

    /** He arrives: two great curved blades of black light sweep up behind his back and the ground splits round his feet. */
    private void arrive(MagicMesh m, float t, float dur, float p) {
        float out = 1 - smooth((t - dur * 0.6f) / (dur * 0.4f)), g = ease((t + 1) / 4);
        for (int k = -1; k <= 1; k += 2) for (int j = 0; j < 3; j++) {
            float size = (0.78f - j * 0.18f) * p;
            int n = 8;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f) * g, a = -0.5f + 2.2f * f;
                X[i] = -0.7f - 0.5f * f - j * 0.25f; Y[i] = -0.85f + j * 0.15f + sin(a * 0.8f) * 2.5f * size; Z[i] = k * (0.5f + 1.9f * sin(Math.min(a + 0.55f, 2.3f) * 0.8f) * size);
                W[i] = 0.16f * size * sin(PI * (0.12f + 0.82f * (i / (n - 1f)))) + 0.015f;
            }
            rope(m, n, 5, j == 0 ? 2.6f : 0, PLUM, out);
        }
        for (int i = 0; i < 10; i++) {
            float a = TAU * (i + 0.5f) / 10, c = cos(a), d = sin(a), l = (i % 2 == 0 ? 3.2f : 2.1f) * p * g;
            blade(m, c * 0.7f, -0.94f, d * 0.7f, c * l, 0, d * l, 0.2f, 0.3f, BLACK, i % 2 == 0 ? PALE : MAGENTA, out);
        }
        m.wave(0, -0.9f, 0, 0, 1, 0, 3.4f * p, clamp(t / dur * 1.5f), MAGENTA);
        motes(m, 0, -0.3f, 0, 2.5f * p, t / dur, 12, 29);
    }

    // ------------------------------------------------------------------ Veil of Black Light
    /** Black mirrors with horned heads turn slowly round the caster, a thin film of light hung between them. All below the eyes. */
    private void veil(MagicMesh m, float t, float dur, float p) {
        float out = 1 - smooth((t - dur + 10) / 10), R = 1.9f * p, turn = t * 0.035f;
        int n = m.some(6, 4);
        PaintFigure.rest();
        for (int i = 0; i < n; i++) {
            float a = turn + TAU * i / n, up = ease((t - i * 0.8f) / 5), x = cos(a) * R, z = sin(a) * R, bob = 0.07f * sin(t * 0.18f + i * 1.9f);
            if (up <= 0) continue;
            MIRROR.draw(m, x, -0.95f + bob - (1 - up) * 0.3f, z, 0.035f * p * (0.3f + 0.7f * up), (float) Math.atan2(-x, -z), 0, -99, 99, 0.1f, alpha(0xFFFFFFFF, out));
            float glint = frac(t * 0.03f - i * 0.17f);
            m.streak(STREAK, true, x * 1.02f, -0.8f + 1.4f * glint, z * 1.02f, -sin(a) * 0.5f, 0.35f, cos(a) * 0.5f, 0.09f, alpha(PALE, 0), alpha(PALE, out * up * sin(PI * glint)));
        }
        for (int k = 0; k < 3; k++) {                                                              // the film: thin lines of black light from pane to pane
            float y = -0.75f + 0.62f * k;
            int s = Math.min(48, m.some(40, 18));
            for (int i = 0; i <= s; i++) {
                float a = turn + TAU * i / s;
                m.point(cos(a) * R * 1.01f, y + 0.09f * sin(a * 6 + t * 0.2f + k * 2), sin(a) * R * 1.01f, k == 1 ? 0.03f : 0.022f, alpha(k == 1 ? MAGENTA : BLACK, out * ease(t / 8)));
            }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        for (int k = 0; k < 2; k++) for (int i = 0; i <= 24; i++) {
            float a = turn + TAU * i / 24;
            m.node(cos(a) * R, k == 0 ? -0.95f : 0.35f, sin(a) * R, 0.4f, 0.4f, alpha(k == 0 ? DEEP : LILAC, (k == 0 ? 0.4f : 0.02f) * out * ease(t / 8)));
            if (i == 24) { if (k == 1) m.net(SOFT, false, 25); }
        }
        band(m, 0, -0.96f, 0, R, 0.12f, out * ease(t / 6));
        float born = span(t, 0, 2, 5, 12);
        m.wave(0, -0.6f, 0, 0, 1, 0, 3.6f, clamp(t / 12), MAGENTA);
        m.halo(0, 0, 0, 1.5f, 2.2f, alpha(MAGENTA, 0.5f * born));
    }

    /** A shot is thrown back: a six-sided mirror flashes where it was and spits spikes. */
    private void mirrorPing(MagicMesh m, float t, float dur, float p) {
        float out = 1 - smooth((t - dur * 0.55f) / (dur * 0.45f)), g = ease((t + 1) / 3), r = 2.1f * p * g;
        m.facing(0, 0, 0, S);
        float ex = S[0], ey = S[1], ez = S[2];
        disk(m, -ex * 0.05f, -ey * 0.05f, -ez * 0.05f, r * 1.14f, 6, 0.5f, alpha(PALE, out));
        disk(m, 0, 0, 0, r, 6, 0.5f, alpha(BLACK, out));
        disk(m, ex * 0.04f, ey * 0.04f, ez * 0.04f, r * 0.55f, 6, 0.5f, alpha(PLUM, out));
        star(m, ex * 0.1f, ey * 0.1f, ez * 0.1f, r * 0.9f, r * 2.3f, 0.2f * p, 0.5f, 6, out);
        m.light(ex * 0.3f, ey * 0.3f, ez * 0.3f, 2 * p, MAGENTA, out);
    }

    // ------------------------------------------------------------------ Eclipse Domain
    /** A black sun with a horned corona and an open eye hangs over a fanged circle; dark light beats down from it every half second. */
    private void eclipse(MagicMesh m, float t, float dur, float r) {
        float out = 1 - smooth((t - dur + 12) / 12), rise = ease((t + 1) / 10), h = 2.0f + 4.9f * rise, R = r * 0.34f * (0.35f + 0.65f * rise);
        blackSun(m, 0, h, 0, R, out);
        m.facing(0, h, 0, S);
        float ex = S[0], ey = S[1], ez = S[2], rx = S[3], rz = S[5], ux = S[6], uy = S[7], uz = S[8];
        for (int i = 0, n = 12; i < n; i++) {                                                  // the corona: curved horns, turning
            float a = TAU * i / n + t * 0.025f, long_ = (i % 2 == 0 ? 1.25f : 0.65f) * R * rise, c = cos(a), d = sin(a), c1 = cos(a + 0.34f), d1 = sin(a + 0.34f);
            float x0 = (rx * c + ux * d) * R * 1.08f, y0 = h + uy * d * R * 1.08f, z0 = (rz * c + uz * d) * R * 1.08f;
            spike(m, x0 - ex * 0.3f, y0 - ey * 0.3f, z0 - ez * 0.3f, (rx * c1 + ux * d1) * long_, uy * d1 * long_, (rz * c1 + uz * d1) * long_, R * 0.14f, out);
        }
        float blink = frac((t - 8) / 40f) > 0.92f ? 1 - sin(PI * (frac((t - 8) / 40f) - 0.92f) / 0.08f) : 1;
        eye(m, ex * (R + 0.15f), h + ey * (R + 0.15f), ez * (R + 0.15f), R * 1.35f, ease((t - 7) / 6) * blink, out * rise);
        band(m, 0, 0.02f, 0, r * ease((t + 2) / 8), 0.34f, out);
        band(m, 0, 0.02f, 0, r * 0.45f * ease((t + 2) / 10), 0.16f, out);
        for (int i = 0, n = m.some(20, 12); i < n; i++) {                                     // fangs round the rim, bent inward
            float a = TAU * i / n, c = cos(a) * r, d = sin(a) * r, up = (i % 2 == 0 ? 1.7f : 1.0f) * ease((t - 2 - (i % 5) * 0.6f) / 5);
            spike(m, c, 0, d, -c / r * up * 0.45f, up, -d / r * up * 0.45f, 0.22f, out);
        }
        if (t > 6) {
            float beat = frac(t / 10f);
            for (int i = 0, n = m.some(9, 5); i < n; i++) {                                    // the rays of this beat
                float a = TAU * i / n + (int) (t / 10) * 0.8f, q = r * (0.45f + 0.45f * rnd(i, (int) (t / 10))), x = cos(a) * q, z = sin(a) * q, fall = ease(beat * 2.2f);
                blade(m, x * fall, h - h * fall, z * fall, -x * 0.28f, (h - 0.2f) * 0.3f, -z * 0.28f, 0.17f, 0.2f, BLACK, PALE, out * (1 - smooth((beat - 0.6f) * 2.5f)));
                m.streak(STREAK, true, x * fall, h - h * fall, z * fall, -x * 0.5f * fall, h * 0.55f * fall, -z * 0.5f * fall, 0.13f, alpha(MAGENTA, out * (1 - beat)), alpha(MAGENTA, 0));
            }
            m.wave(0, 0.15f, 0, 0, 1, 0, r, beat, MAGENTA);
        }
    }

    // ------------------------------------------------------------------ Light Shaft of Divine Punishment
    /** Two clawed hands cup the light above the caster until it is a great black sphere; then it leaves for the sky. */
    private void gather(MagicMesh m, float t, float dur, float p) {
        float grow = ease(t / (dur * 0.85f)), go = smooth((t - dur + 4) / 4), out = 1 - smooth((t - dur + 2) / 2);
        float x = 3.0f, y = 3.1f, sy = y + go * go * 9, R = 0.12f + 0.95f * grow;
        blackSun(m, x, sy, 0, R, out);
        PaintFigure.rest();
        PaintFigure.bend(1, 0.55f * grow, 0, 0);
        for (int k = -1; k <= 1; k += 2)
            HAND.draw(m, x, y - 1.35f, k * (R * 0.75f + 0.75f), 0.072f, k > 0 ? PI : 0, -k * 0.55f, -99, 99, 0.1f, alpha(0xFFFFFFFF, (1 - go) * ease((t + 1) / 3)));
        for (int i = 0, n = m.some(14, 7); i < n; i++) {                                        // light drawn in
            float a = i * 2.39996f, u = 1 - 2 * (i + 0.5f) / n, s = (float) Math.sqrt(1 - u * u), dx = cos(a) * s, dz = sin(a) * s, f = 1 - frac(t * 0.11f + rnd(i, 3)), q = R + 2.4f * f;
            blade(m, x + dx * q, sy + u * q, dz * q, dx * 0.8f * f, u * 0.8f * f, dz * 0.8f * f, 0.06f, 0.35f, BLACK, i % 2 == 0 ? PALE : MAGENTA, out * (1 - go) * (1 - f * f));
        }
        if (go > 0) m.streak(STREAK, true, x, sy - 4 * go, 0, 0, 4 * go, 0, R * 0.8f, alpha(MAGENTA, 0), alpha(MAGENTA, out));
        m.light(x, sy, 0, R * 1.4f, MAGENTA, 0.5f * span(t, 2, 8, dur - 5, dur));
    }

    /** The mark of punishment: a horned circle on the ground, a great cross pointing at its middle, the sphere swelling high above. */
    private void verdictSeal(MagicMesh m, float t, float dur, float r) {
        float out = 1 - smooth((t - 25) / 7), g = ease((t + 1) / 8);
        band(m, 0, 0.02f, 0, r * g, 0.34f, out);
        band(m, 0, 0.02f, 0, r * 0.62f * g, 0.14f, out);
        for (int i = 0; i < 4; i++) {
            float a = TAU * i / 4 + t * 0.02f, c = cos(a), d = sin(a);
            blade(m, c * r * 1.22f * g, 0.08f, d * r * 1.22f * g, -c * r * 1.05f * g, 0, -d * r * 1.05f * g, 0.42f, 0.25f, BLACK, PALE, out);
        }
        for (int i = 0, n = m.some(16, 8); i < n; i++) {
            float a = TAU * i / n - t * 0.02f, c = cos(a) * r * g, d = sin(a) * r * g, up = (i % 2 == 0 ? 2.0f : 1.1f) * ease((t - 3 - i * 0.5f) / 8);
            spike(m, c, 0, d, c / r * up * 0.4f, up, d / r * up * 0.4f, 0.24f, out);
        }
        float swell = ease((t - 2) / 22), sky = 13;
        blackSun(m, 0, sky, 0, 0.3f + r * 0.42f * swell, out * (1 - smooth((t - 24) / 3)));
        if (t > 6) m.streak(STREAK, true, 0, sky - r * 0.4f, 0, 0, -(sky - r * 0.4f), 0, 0.14f + 0.2f * swell, alpha(MAGENTA, out), alpha(MAGENTA, 0.6f * out));
    }

    /** The punishment: a column of black light drops from the sky, jagged blades for its walls and a white-hot heart, and drives a ring out over the ground. */
    private void column(MagicMesh m, float t, float dur, float p) {
        float R = 2.8f * p, fall = ease((t + 0.6f) / 2.6f), out = 1 - smooth((t - dur + 10) / 10), thin = 1 - 0.8f * smooth((t - dur + 14) / 14), top = 24, low = top * (1 - fall);
        int n = Math.min(24, m.some(20, 10));
        for (int o = 0; o < 3; o++) {                                                          // plum wall, magenta wall, white heart
            float q = R * thin * (o == 0 ? 0.92f : o == 1 ? 0.55f : 0.24f);
            for (int k = 0; k < 6; k++) {
                float f = k / 5f, y = low + (top - low) * f, swell = 1 + 0.45f * (1 - f) * (1 - f) * (1 - f) + 0.05f * sin(f * 17 + t * 1.6f);
                for (int i = 0; i <= n; i++) {
                    float a = TAU * i / n + t * (o == 1 ? -0.1f : 0.07f);
                    m.node(cos(a) * q * swell, y, sin(a) * q * swell, 3f * i / n, f * 2 + t * 0.2f, alpha(o == 0 ? BLACK : o == 1 ? DEEP : PALE, out * (o == 0 ? 0.62f : o == 1 ? 0.75f : 0.95f) * (1 - f * 0.5f)));
                }
            }
            m.net(o == 2 ? SOFT : FLAME, o == 2, n + 1);
        }
        for (int i = 0, k = m.some(12, 8); i < k; i++) {                                        // the walls of black blades
            float a = TAU * i / k + t * 0.09f, c = cos(a) * R * thin, d = sin(a) * R * thin, h = 7 + 5 * rnd(i, 2), y = low + (i % 3) * 1.1f;
            blade(m, c, y + h, d, c * 0.16f, -h, d * 0.16f, 0.36f * thin, 0.72f, BLACK, PALE, out);
            float yy = low + (top - low) * frac(rnd(i, 6) - t * 0.07f);
            blade(m, c * 0.96f, yy + 3.5f, d * 0.96f, 0, -3.5f, 0, 0.2f * thin, 0.7f, BLACK, MAGENTA, out);
        }
        for (int k = 0; k < 3; k++) {
            float y = low + 0.3f + (top * 0.6f) * frac(0.33f * k - t * 0.055f);
            float q = R * thin * 1.12f;
            band(m, 0, y, 0, q, 0.1f, out);
            for (int i = 0; i < 8; i++) { float a = TAU * i / 8 + t * 0.12f + k; spike(m, cos(a) * q, y, sin(a) * q, cos(a) * 1.5f * thin, -0.5f, sin(a) * 1.5f * thin, 0.22f, out); }
        }
        float hit = ease((t - 1.5f) / 6);
        if (hit > 0) {
            band(m, 0, 0.05f, 0, R * (0.9f + 0.7f * hit), 0.5f * (1 - hit) + 0.14f, out);
            for (int i = 0, k = m.some(20, 10); i < k; i++) {
                float a = TAU * (i + 0.5f) / k, c = cos(a), d = sin(a), l = R * (i % 2 == 0 ? 1.0f : 0.6f) * hit;
                spike(m, c * R * 0.95f, 0, d * R * 0.95f, c * l, (i % 2 == 0 ? 2.8f : 1.5f) * hit * out, d * l, 0.4f, out);
            }
            m.wave(0, 0.5f, 0, 0, 1, 0, R * 2.1f, clamp((t - 1.5f) / 12), MAGENTA);
            motes(m, 0, 1, 0, R * 1.9f, (t - 1.5f) / 18, 20, 31);
        }
        m.light(0, 1.2f, 0, R * 1.3f, MAGENTA, span(t, 1, 2.5f, 4, 14));
        for (int i = 0; i < 6; i++) m.point(0, low + (top - low) * i / 5f, 0, R * thin * 1.9f * (1 - i * 0.1f), alpha(MAGENTA, 0.28f * out));
        m.ribbon(SOFT, true, 0, 0.5f);
    }

    /** The second blow: a ring of black teeth breaks out of the ground and runs outward. */
    private void aftershock(MagicMesh m, float t, float dur, float p) {
        float out = 1 - smooth((t - dur * 0.55f) / (dur * 0.45f)), R = 5.7f * p, run = ease(t / 9);
        for (int k = 0; k < 2; k++) {
            float q = R * run * (k == 0 ? 1 : 0.62f), high = (k == 0 ? 4.0f : 2.4f) * sin(PI * Math.min(0.85f, 0.2f + t / dur));
            for (int i = 0, n = m.some(k == 0 ? 22 : 14, 8); i < n; i++) {
                float a = TAU * i / n + k * 0.3f, c = cos(a), d = sin(a), h = high * (0.6f + 0.7f * rnd(i, k + 4));
                spike(m, c * q, 0, d * q, c * h * 0.4f, h, d * h * 0.4f, 0.5f, out);
            }
            band(m, 0, 0.03f, 0, q, 0.24f, out);
        }
        m.wave(0, 0.3f, 0, 0, 1, 0, R * 1.15f, clamp(t / 12), MAGENTA);
        m.light(0, 0.6f, 0, 4, MAGENTA, span(t, 0, 1, 3, 9));
    }

    // ------------------------------------------------------------------ Dawn of the Demon Light
    /** A black sun rises ahead like a morning: horned rays fan up behind it, an eye opens in it, its light crosses the whole field. */
    private void sunrise(MagicMesh m, float t, float dur, float r) {
        float out = 1 - smooth((t - dur + 12) / 12), rise = ease((t + 2) / 24), x = r * 0.75f, R = r * 0.36f, y = -R * 0.75f + R * 1.05f * rise;
        m.halo(x, Math.max(0.5f, y), 0, 2, R * 2.6f, alpha(MAGENTA, 0.5f * out * rise));
        int n = m.some(32, 16);
        for (int o = 0; o < 3; o++) {                                                          // the half of the sun over the ground
            float q = R * (o == 0 ? 1.1f : o == 1 ? 1.02f : 0.9f), bx = x + (o == 0 ? 0.12f : o == 1 ? 0.06f : 0);
            float from = (float) Math.asin(Math.max(-1, Math.min(1, -y / q)));
            for (int k = 0; k < 2; k++) for (int i = 0; i <= n; i++) {
                float a = from + (PI - 2 * from) * i / n;
                m.node(bx, k == 0 ? Math.max(0, y) : y + sin(a) * q, k == 0 ? 0 : cos(a) * q, 0.4f, 0.4f, alpha(o == 0 ? PALE : o == 1 ? MAGENTA : BLACK, out));
            }
            m.net(MOON, false, n + 1);
        }
        for (int i = 0; i < 13; i++) {                                                          // rays
            float a = PI * (i + 0.5f) / 13, c = cos(a), d = sin(a), l = R * (i % 2 == 0 ? 1.35f : 0.65f) * ease((t - 4 - Math.abs(i - 6) * 0.8f) / 10), q = R * 1.2f;
            if (l <= 0 || y + d * q < 0) continue;
            spike(m, x + 0.2f, y + d * q, c * q, 0, d * l, c * l, R * (i % 2 == 0 ? 0.11f : 0.08f), out);
        }
        eye(m, x - 0.45f, Math.max(0.3f, y) + R * 0.38f, 0, R * 0.95f, ease((t - 14) / 7), out * ease((t - 9) / 5));
        for (int i = 0, k = m.some(14, 8); i < k; i++) {                                        // the morning crosses the ground
            float a = TAU * (i + 0.5f) / k, c = cos(a), d = sin(a), g = ease((t - 6) / 18);
            float ex = c * r, ez = d * r;
            blade(m, x - 1, 0.06f, 0, (ex - x + 1) * g, 0, ez * g, 0.45f, 0.75f, BLACK, i % 2 == 0 ? PALE : MAGENTA, out * clamp(g * 3));
        }
        band(m, 0, 0.02f, 0, r * ease((t - 4) / 22), 0.3f, out);
        for (int k = 0; k < 2; k++) m.wave(0, 0.3f, 0, 0, 1, 0, r, clamp((t - 6 - k * 14) / 26), MAGENTA);
    }

    /** The blessing: wings of black light open behind the caster and his allies' share of the morning rises in motes. */
    private void wings(MagicMesh m, float t, float dur, float p) {
        float out = 1 - smooth((t - dur + 9) / 9), open = ease((t + 1) / 9), beat = 0.14f * sin(t * 0.3f);
        float size = 0.036f * p * (0.45f + 0.55f * open);
        for (int k = 0; k < 2; k++) {
            PaintFigure.rest();
            PaintFigure.bend(0, 0, 0, -0.9f * (1 - open));
            PaintFigure.bend(1, 0, 0, -1.5f * (1 - open) + beat);
            WING.draw(m, -0.6f, 0.1f, k == 0 ? 0.3f : -0.3f, size, k == 0 ? -PI / 2 - 0.3f : PI / 2 + 0.3f, 0, -99, 99, 0.1f, alpha(0xFFFFFFFF, out));
        }
        m.halo(-0.8f, 0.8f, 0, 0.7f, 3.0f * open, alpha(MAGENTA, 0.5f * out));
        for (int i = 0, n = m.some(16, 8); i < n; i++) {
            float a = i * 2.39996f, q = 1.3f + 1.5f * rnd(i, 3), f = frac(rnd(i, 9) + t * 0.045f);
            spike(m, cos(a) * q, -1 + 3.2f * f, sin(a) * q, 0, 0.5f * (1 - f) + 0.15f, 0, 0.08f, out * sin(PI * f));
        }
        band(m, 0, -0.95f, 0, 2.0f * ease(t / 10), 0.14f, out);
        m.wave(0, -0.5f, 0, 0, 1, 0, 3.8f, clamp(t / 16), MAGENTA);
    }

    // ------------------------------------------------------------------ Black Light Ray
    /** A square frame of black bars round the line. */
    private static void frame(MagicMesh m, float x, float r, float turn, float bar, float left) {
        if (left < 0.04f || r < 0.1f) return;
        for (int i = 0; i < 4; i++) {
            float a = turn + TAU * i / 4, b = turn + TAU * (i + 1) / 4, y0 = cos(a) * r, z0 = sin(a) * r;
            blade(m, x, y0, z0, 0, cos(b) * r - y0, sin(b) * r - z0, bar, 0.5f, BLACK, PALE, left);
        }
    }

    /** A dense, narrow ray: a hard black core, two tight threads wound round it, square frames strung on it, a cross where it ends. */
    private void ray(MagicMesh m, float t, float dur, float len) {
        float out = 1 - smooth((t - dur + 6) / 6), on = ease((t + 1) / 2.5f), end = Math.max(1, len * on), thick = 0.2f * (0.35f + 0.65f * out);
        int n = 12;
        for (int i = 0; i < n; i++) { X[i] = 0.9f + (end - 0.9f) * i / (n - 1); Y[i] = Z[i] = 0; W[i] = i == 0 ? 0.05f : thick * (i == 1 ? 1.5f : 1); }
        rope(m, n, 6, 3.2f, out);
        for (int k = 0; k < 2; k++) {
            int q = Math.max(16, m.some(36, 16));
            for (int i = 0; i < q; i++) {
                float x = 1.4f + (end - 1.4f) * i / (q - 1), a = x * 1.55f - t * 1.1f + k * PI;
                m.point(x, cos(a) * 0.55f, sin(a) * 0.55f, 0.075f * out, alpha(k == 0 ? BLACK : MAGENTA, out));
            }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        float born = ease((t + 1) / 3), snap = 1 + 0.25f * span(t, 0, 2, 3, 6);
        frame(m, 1.9f, 1.55f * born * snap, t * 0.06f, 0.13f, out);
        frame(m, 2.3f, 1.05f * born * snap, PI / 4 - t * 0.1f, 0.09f, out);
        for (int k = 1; k <= 4; k++) {
            float x = len * k / 4.4f + 1.5f;
            if (x > end) break;
            frame(m, x, (0.95f - 0.08f * k) * ease((t - k) / 3), t * 0.12f * (k % 2 * 2 - 1) + k, 0.09f, out);
        }
        for (int i = 0; i < 4; i++) {
            float a = TAU * i / 4 + PI / 4;
            spike(m, 1.6f, cos(a) * 0.4f, sin(a) * 0.4f, -0.5f, cos(a) * 1.7f * born, sin(a) * 1.7f * born, 0.15f, out * (1 - smooth((t - 5) / 5)));
        }
        if (on > 0.9f) {
            float g = ease((t - 1.5f) / 4);
            star(m, end - 0.2f, 0, 0, 0.3f, 2.2f * g, 0.22f * out, 0.79f, 8, out);
            m.light(end, 0, 0, 1.6f, MAGENTA, span(t, 1, 3, 6, 12));
        }
    }

    // ------------------------------------------------------------------ Arrows of Judgment
    /** A horned arc opens over the shoulders; five black arrows leave it, climb, and dive on the target. */
    private void arrows(MagicMesh m, float t, float dur, float len) {
        float out = 1 - smooth((t - dur + 5) / 5), born = ease((t + 1) / 3);
        int n = 13;
        float bow = 1 - smooth((t - 8) / 6);
        for (int i = 0; i < n; i++) {
            float f = i / (n - 1f) * 2 - 1, a = f * 1.35f * born;
            X[i] = 0.7f - 0.35f * f * f; Y[i] = -0.35f + cos(a) * 1.75f; Z[i] = sin(a) * 2.5f; W[i] = 0.13f * (1 - 0.7f * f * f) + 0.02f;
        }
        if (bow > 0) rope(m, n, 5, 2.4f, bow);
        for (int k = -1; k <= 1; k += 2) spike(m, X[k < 0 ? 0 : n - 1], Y[k < 0 ? 0 : n - 1], Z[k < 0 ? 0 : n - 1], 0.4f, -0.35f, k * 0.9f, 0.14f, bow * born);
        float travel = Math.min(dur - 5, len / 1.8f + 2);
        for (int k = 0; k < 5; k++) {
            float side = k - 2, a = side * 0.55f, f = clamp((t - Math.abs(side) * 0.4f) / travel);
            float x0 = 0.6f, y0 = -0.35f + cos(a) * 1.75f, z0 = sin(a) * 2.5f, x1 = len - 0.5f - Math.abs(side) * 0.15f, y1 = -0.15f, z1 = side * 0.3f;
            float x = mix(x0, x1, f), y = mix(y0, y1, f) + 3.4f * sin(PI * f) * (1 - 0.12f * Math.abs(side)), z = mix(z0, z1, f) + side * 1.5f * sin(PI * f);
            float vx = x1 - x0, vy = y1 - y0 + 3.4f * PI * cos(PI * f) * (1 - 0.12f * Math.abs(side)), vz = z1 - z0 + side * 1.5f * PI * cos(PI * f);
            float flat = (float) Math.sqrt(vx * vx + vz * vz);
            PaintFigure.rest();
            PaintFigure.bend(0, -(float) Math.atan2(vy, flat), 0, 0);
            ARROW.draw(m, x, y, z, 0.095f * born, (float) Math.atan2(vx, vz), 0, -99, 99, 0.1f, alpha(0xFFFFFFFF, out));
            float l = FlowParts.len(vx, vy, vz), tail = Math.min(2.8f, f * len * 0.6f);
            if (tail > 0.2f && f < 1) m.streak(STREAK, true, x - vx / l * 0.8f, y - vy / l * 0.8f, z - vz / l * 0.8f, -vx / l * tail, -vy / l * tail, -vz / l * tail, 0.32f, alpha(MAGENTA, out), alpha(MAGENTA, 0));
        }
    }

    /** An arrow comes down and stands in the ground of its mark, a cross of light bursting round it. */
    private void arrowStruck(MagicMesh m, float t, float dur, float p) {
        p *= 1.4f;
        float out = 1 - smooth((t - dur * 0.65f) / (dur * 0.35f)), g = ease((t + 1) / 3);
        p *= 1.35f;
        PaintFigure.rest();
        PaintFigure.bend(0, PI / 2, 0, 0);
        ARROW.draw(m, 0, 2.6f * p - 1.7f * p * g, 0, 0.1f * p, 0.6f, 0, -99, 99, 0.1f, alpha(0xFFFFFFFF, out));
        cross(m, 0, 0, 0, 2.1f * p * g, 0.79f, out * (1 - smooth((t - 7) / 7)));
        for (int i = 0; i < 6; i++) {
            float a = TAU * i / 6, c = cos(a), d = sin(a);
            spike(m, c * 0.3f, -0.9f, d * 0.3f, c * 1.4f * p * g, 0.9f * p * g, d * 1.4f * p * g, 0.16f * p, out);
        }
        m.wave(0, -0.85f, 0, 0, 1, 0, 2.2f * p, clamp(t / dur * 1.6f), MAGENTA);
        m.light(0, 0, 0, 1.4f * p, MAGENTA, span(t, 0, 1, 3, 8));
    }

    // ------------------------------------------------------------------ Heaven-Splitting Flash
    /** The sky is torn from top to ground: a fanged rift that gapes like a mouth, an eye inside it, cracks running over the field. */
    private void skySplit(MagicMesh m, float t, float dur, float r) {
        float out = 1 - smooth((t - dur + 6) / 6), fall = ease((t + 0.7f) / 3), gape = ease((t - 2) / 5) * (1 - 0.85f * smooth((t - dur + 8) / 8)), top = r * 2.6f;
        m.facing(0, 3, 0, S);
        float rx = S[3], rz = S[5], fx = S[0], fz = S[2];
        int n = Math.max(12, m.some(18, 10));
        float low = top * (1 - fall);
        for (int o = 0; o < 2; o++) {                                                          // the dark inside, and the glow of it
            float push = o == 0 ? -0.12f : -0.06f;
            for (int k = 0; k < 3; k++) for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), y = low + (top - low) * f, half = (0.12f + gape * r * 0.52f * (float) Math.pow(Math.max(0, sin(PI * Math.min(1, f * 0.92f + 0.08f))), 0.8f)) * (o == 0 ? 1.12f : 0.82f);
                float jag = (rnd(i, 13) - 0.5f) * 0.9f, s = (k - 1) * half + jag;
                m.node(rx * s + fx * push, y, rz * s + fz * push, 0.4f, 0.4f, alpha(o == 0 ? MAGENTA : k == 1 ? BLACK : INK, out));
            }
            m.net(MOON, false, n);
        }
        for (int k = -1; k <= 1; k += 2) {                                                     // the two lips, and their teeth
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), y = low + (top - low) * f, half = 0.12f + gape * r * 0.52f * (float) Math.pow(Math.max(0, sin(PI * Math.min(1, f * 0.92f + 0.08f))), 0.8f);
                float jag = (rnd(i, 13) - 0.5f) * 0.9f, s = k * half + jag;
                X[i] = rx * s; Y[i] = y; Z[i] = rz * s; W[i] = 0.2f * (0.3f + 0.7f * sin(PI * Math.min(1, f * 0.85f + 0.15f)));
            }
            rope(m, n, 5, 2.6f, out);
            for (int i = 1; i < n - 1; i += 1) {
                float l = (i % 2 == 0 ? 0.6f : 0.95f) * gape;
                if (l < 0.05f) continue;
                spike(m, X[i] + fx * 0.05f, Y[i], Z[i] + fz * 0.05f, -k * rx * r * 0.17f * l, -0.25f * l, -k * rz * r * 0.17f * l, 0.2f, out);
                if (i % 3 == 0) spike(m, X[i], Y[i], Z[i], k * rx * 1.9f * l, 0.9f * l, k * rz * 1.9f * l, 0.22f, out);
            }
        }
        for (int k = 0; k < 4; k++) {                                                          // the tear runs on across the sky
            float way = k % 2 == 0 ? 1 : -1, h = top * (k < 2 ? 0.78f : 0.52f) + k % 2, reach = r * (k < 2 ? 1.55f : 1.05f) * ease((t - 1 - k * 0.5f) / 5);
            if (reach < 0.3f) continue;
            for (int q = 0; q < 8; q++) {
                float f = q / 7f, s = way * (gape * r * 0.2f + reach * f);
                X[q] = rx * s; Z[q] = rz * s; Y[q] = h + (rnd(q, k + 40) - 0.5f) * 1.6f + f * (k < 2 ? 1.4f : -0.8f); W[q] = 0.8f * (1 - f) * (0.4f + 0.6f * out) + 0.04f;
            }
            rope(m, 8, 4, 2.4f, out);
        }
        for (int o = 0; o < 2; o++) {                                                          // the flash itself: a white bolt down the middle of the tear
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), s = (rnd(i, 21) - 0.5f) * r * 0.3f * gape;
                m.point(rx * s + fx * (0.15f + o * 0.05f), low + (top - low) * f, rz * s + fz * (0.15f + o * 0.05f), (o == 0 ? 0.5f : 0.2f) * (0.3f + 0.7f * out), alpha(o == 0 ? MAGENTA : PALE, out));
            }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        eye(m, fx * 0.5f, top * 0.28f, fz * 0.5f, r * 0.45f * (0.4f + 0.6f * gape), ease((t - 6) / 4), out * ease((t - 4) / 3));
        float crack = ease((t - 1.5f) / 5);
        if (crack > 0) {
            for (int i = 0, k = m.some(11, 7); i < k; i++) {
                float a = TAU * i / k + 0.2f;
                for (int q = 0; q < 6; q++) {
                    float f = q / 5f * crack, bend = a + (rnd(q, i) - 0.5f) * 0.5f;
                    X[q] = cos(bend) * r * f; Z[q] = sin(bend) * r * f; Y[q] = 0.07f; W[q] = 0.2f * (1 - q / 6f) + 0.02f;
                }
                rimmed(m, 6, 4, BLACK, PALE, out);
                spike(m, X[3], 0, Z[3], X[3] * 0.14f, 1.3f * crack, Z[3] * 0.14f, 0.2f, out);
            }
            band(m, 0, 0.02f, 0, r * crack, 0.2f, out);
            m.wave(0, 0.4f, 0, 0, 1, 0, r * 1.15f, clamp((t - 1.5f) / 14), MAGENTA);
        }
        m.light(0, 1.5f, 0, r * 0.7f, MAGENTA, span(t, 1, 2.5f, 4, 12));
        for (int i = 0; i < 5; i++) m.point(0, low + (top - low) * i / 4f, 0, 1.6f + gape * r * 0.45f, alpha(MAGENTA, 0.3f * out));
        m.ribbon(SOFT, true, 0, 0.5f);
    }
}
