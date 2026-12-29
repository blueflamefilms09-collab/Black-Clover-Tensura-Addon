package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSoft.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Ice Wedge Magic, one drawing for every spell: blunt teal wedges of glacier ice that are struck, driven and split, and ground that cracks open under them. */
final class IceWedgeSpells extends MagicArt {
    private static final String[] PAGES = {"ice_wedge_strike", "wedge_volley", "wedge_driver", "wedge_fan", "splitting_wedge", "frost_brand", "wedge_aegis", "wedge_wall",
            "wedge_step", "wedge_field", "world_end_martyr", "world_end_church", "wedge_anchor", "wedge_spiral", "wedge_cataclysm"};
    private static final int STRIKE = 0, VOLLEY = 1, DRIVER = 2, FAN = 3, SPLIT = 4, BRAND = 5, AEGIS = 6, WALL = 7, STEP = 8, FIELD = 9, MARTYR = 10, CHURCH = 11, ANCHOR = 12, SPIRAL = 13, CATACLYSM = 14;
    private static final int ABYSS = 0xFF03131F, DEEP = 0xFF0B4464, SEA = 0xFF1C82A8, CYAN = 0xFF5CD4EC, PALE = 0xFFC4F8FF, WHITE = 0xFFFFFFFF, FOG0 = 0xFF78B4CC, FOG1 = 0xFFE4FAFF;

    private static final int KIT = picture("magic_kit_ice_wedge");
    private static final PaintFigure WEDGE = new PaintFigure("ice_wedge_wedge", KIT), HALF = new PaintFigure("ice_wedge_half", KIT), NAIL = new PaintFigure("ice_wedge_nail", KIT),
            MAUL = new PaintFigure("ice_wedge_maul", KIT), CHUNK = new PaintFigure("ice_wedge_chunk", KIT), ANGEL = new PaintFigure("ice_wedge_martyr", KIT),
            BAY = new PaintFigure("ice_wedge_bay", KIT), SPUR = new PaintFigure("ice_wedge_spur", KIT), SPIRE = new PaintFigure("ice_wedge_spire", KIT);

    @Override String[] pages() { return PAGES; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case STRIKE -> strike(m, t, dur, len, p);
            case VOLLEY -> nail(m, t, dur, len, p);
            case DRIVER -> drive(m, t, dur, len, p);
            case FAN -> fan(m, t, dur, len);
            case SPLIT -> lob(m, t, dur, len, p);
            case STEP -> step(m, t, dur, len);
            case MARTYR -> beam(m, t, dur, len, p);
            case ANCHOR -> anchor(m, t, dur, len);
            case SPIRAL -> spiral(m, t, dur, len, p);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case SPLIT -> pinned(m, t, dur, r);
            case BRAND -> brand(m, t, dur);
            case AEGIS -> aegis(m, t, dur, r);
            case WALL -> wall(m, t, dur);
            case FIELD -> { if (r < 2) thrust(m, t, dur); else field(m, t, dur, r); }
            case MARTYR -> { if (r > 4) martyr(m, t, dur); else if (dur > 30) shatter(m, t, dur); else stamp(m, t, dur); }
            case CHURCH -> { if (r > 6) church(m, t, dur, r); else if (dur > 30) rime(m, t, dur); else absolute(m, t, dur); }
            case CATACLYSM -> { if (r > 3) falling(m, t, dur); else landed(m, t, dur); }
            default -> { return false; }
        }
        return true;
    }

    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case STRIKE -> pierced(m, t, dur, p);
            case VOLLEY -> nailed(m, t, dur, p);
            case DRIVER -> lodged(m, t, dur);
            case SPLIT -> split(m, t, dur);
            case BRAND -> { if (p < 0.75f) pierced(m, t, dur, p); else stamped(m, t, dur); }
            case AEGIS -> { if (p < 0.75f) broken(m, t, dur); else flare(m, t, dur); }
            case WALL -> upheave(m, t, dur);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ shared pieces
    /** A figure with its foot at x y z; {@code left} below 1 and it crumbles away pixel by pixel. */
    private static void show(PaintFigure f, MagicMesh m, float x, float y, float z, float size, float yaw, float tip, float left) {
        if (size < 0.003f || left < 0.03f) return;
        f.draw(m, x, y, z, size, yaw, tip, -99, 99, 0.1f, alpha(WHITE, left));
    }
    /** A figure whose front looks along dx, dy, dz. */
    private static void aim(PaintFigure f, MagicMesh m, float x, float y, float z, float size, float dx, float dy, float dz, float left) {
        PaintFigure.rest();
        show(f, m, x, y, z, size, (float) Math.atan2(dx, dz), -(float) Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)), left);
    }
    /** How high what stands at x, z may be: beside whoever looks it stays under the eyes, from twelve blocks on it has its full height. */
    private static float low(MagicMesh m, float x, float z) { return mix(0.3f, 1, smooth((len(m.eye(0) - x, 0, m.eye(2) - z) - 3) / 9)); }
    /** A wedge standing on its head, edge up, its flat side looking along the ground angle {@code face}; it comes up out of the ground by {@code up} 0..1. */
    private static void rise(MagicMesh m, float x, float z, float size, float up, float lean, float face, float left) {
        if (up < 0.02f) return;
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, 0);
        float high = size * 29 * up, a = lean;
        show(WEDGE, m, x + cos(face) * sin(a) * (high - size * 13), high - size * 14.5f * cos(a), z + sin(face) * sin(a) * (high - size * 13), size, PI / 2 - face, -PI / 2 + a, left);
    }
    /** The ground splitting from a to b: a black gash with a cold light deep in it and two lips of ice heaved up beside it. {@code open} 0..1 how far it has run. */
    private static void crack(MagicMesh m, float ax, float az, float bx, float bz, float y, float wide, float open, int salt, float left) {
        float dx = bx - ax, dz = bz - az, l = len(dx, 0, dz);
        if (open < 0.02f || left < 0.03f || l < 0.1f) return;
        float sx = -dz / l, sz = dx / l; int n = Math.max(4, m.some(8, 4));
        for (int i = 0; i <= n; i++) {
            float f = open * i / n, k = (rnd(i, salt) - 0.5f) * wide * 1.8f * (i == 0 ? 0 : 1), w = wide * (1 - 0.8f * f / Math.max(0.01f, open)) * (0.7f + 0.6f * rnd(i, salt + 1)), h = w * (0.45f + 0.8f * rnd(i, salt + 2)) * left;
            float x = ax + dx * f + sx * k, z = az + dz * f + sz * k;
            for (int c = -3; c <= 3; c++) {
                int q = Math.abs(c); float o = w * (q == 0 ? 0 : q == 1 ? 0.45f : q == 2 ? 0.85f : 1.6f) * Math.signum(c);
                m.node(x + sx * o, y + 0.03f + (q == 2 ? h : q == 1 ? h * 0.25f : 0), z + sz * o, 0.4f, 0.4f, alpha(q == 0 ? ABYSS : q == 1 ? ABYSS : q == 2 ? (c < 0 ? PALE : CYAN) : SEA, left * (q == 3 ? 0.85f : 1)));
            }
        }
        m.net(MOON, false, 7);
        for (int i = 0; i <= n; i++) { float f = open * i / n, k = (rnd(i, salt) - 0.5f) * wide * 1.8f * (i == 0 ? 0 : 1); m.point(ax + dx * f + sx * k, y + 0.07f, az + dz * f + sz * k, wide * 0.3f * (1 - 0.8f * i / n), alpha(CYAN, left * 0.8f)); }
        m.ribbon(SOFT, true, 0, 0.5f);
    }
    /** Lumps of ice thrown from a place, falling back to {@code ground}. {@code e} 0..1. */
    private static void chips(MagicMesh m, float x, float y, float z, float reach, float e, int many, float size, int salt, float ground) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float a = i * 2.39996f + salt, d = reach * (0.3f + 0.7f * rnd(i, salt)) * ease(e), h = Math.max(ground, y + reach * e * (0.4f + 1.4f * rnd(i, salt + 1)) - 2.0f * reach * e * e);
            PaintFigure.rest();
            show(CHUNK, m, x + cos(a) * d, h, z + sin(a) * d, size * (0.5f + rnd(i, salt + 2)) / 9, a + e * 6, e * 7 + i, 1 - e * e * e);
        }
    }
    /** A textured spur of ice from its foot along d (its length), {@code half} thick at the foot. */
    private static void spur(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, float left) {
        float l = len(dx, dy, dz);
        if (l < 0.05f || half < 0.015f || left < 0.03f) return;
        aim(SPUR, m, x, y, z, l / 24, dx, dy, dz, left);
    }
    /** Pressure let go: a ring of splinters flung outward in the plane with the normal n, not a drawn line. */
    private static void press(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float e) {
        if (e <= 0 || e >= 1) return;
        float o = r * ease(e), left = 1 - e * e * e;
        axes(nx, ny, nz); float ux = F[3], uy = F[4], uz = F[5], vx = F[6], vy = F[7], vz = F[8];
        for (int i = 0, n = m.some(14, 8); i < n; i++) {
            float a = i * TAU / n + 0.2f, c = cos(a), s = sin(a), dx = ux * c + vx * s, dy = uy * c + vy * s, dz = uz * c + vz * s, q = o * (i % 2 == 0 ? 1 : 0.82f), l = r * (i % 2 == 0 ? 0.42f : 0.26f) * (1 - 0.6f * e);
            spur(m, x + dx * (q - l), y + dy * (q - l), z + dz * (q - l), dx * l, dy * l, dz * l, l * 0.2f * left, 1);
        }
        for (int i = 0; i <= 18; i++) { float a = i * TAU / 18, c = cos(a), s = sin(a), q = o * 0.7f; m.point(x + (ux * c + vx * s) * q, y + (uy * c + vy * s) * q, z + (uz * c + vz * s) * q, r * 0.1f * (1 - e), alpha(PALE, 0.55f * left)); }
        m.ribbon(SOFT, true, 0, 0);
    }
    /** A four-pointed glint. */
    private static void glint(MagicMesh m, float x, float y, float z, float r, float left) { if (left > 0.03f) { m.sprite(SPARK, true, x, y, z, r, 0, alpha(WHITE, left)); m.sprite(SOFT, true, x, y, z, r * 0.7f, 0, alpha(CYAN, left * 0.6f)); } }
    /** Cold air lying heavy. */
    private static void cold(MagicMesh m, float x, float y, float z, float r, int salt, float t, float left) { if (left > 0.03f && r > 0.05f) puff(m, x, y, z, r, FOG0, FOG1, 0.45f * left, salt, t); }
    /** A tapering sheet of ice between two places, flat to {@code sx sy sz}: a bright edge, a deep heart. */
    private static void sheet(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float sx, float sy, float sz, float wa, float wb, float left) {
        if (left < 0.03f) return;
        for (int i = 0; i <= 3; i++) {
            float f = i / 3f, w = mix(wa, wb, f), x = mix(ax, bx, f), y = mix(ay, by, f), z = mix(az, bz, f);
            for (int c = -2; c <= 2; c++) m.node(x + sx * w * c / 2, y + sy * w * c / 2, z + sz * w * c / 2, 0.4f, 0.4f, alpha(Math.abs(c) == 2 ? PALE : Math.abs(c) == 1 ? SEA : DEEP, left));
        }
        m.net(MOON, false, 5);
    }

    // ------------------------------------------------------------------ Wedge Strike: the page splits, one great wedge goes through everything
    private void strike(MagicMesh m, float t, float dur, float len, float p) {
        float head = len * clamp(t / dur), left = 1 - smooth((t - dur + 2.5f) / 2.5f), side = 1.5f * (1 - ease(head / 14)), s = 0.185f * p;
        float open = ease(t / 5), x = Math.max(4.0f, head);
        press(m, 2.6f, 0, side * 0.5f, 1, 0, 0, 3.0f, t / 8);                                                    // the blow that opens the page
        aim(WEDGE, m, x, 0.1f, side, s * ease(t / 4 + 0.3f), 1, 0, -side * 0.08f, left);
        for (int k = -1; k < 2; k += 2) {                                                                       // two halves split off and fly beside it
            PaintFigure.rest(); PaintFigure.bend(0, 0, 0, k < 0 ? PI : 0);
            show(HALF, m, Math.max(3.2f, x - 1.6f * p), 0.1f, side + k * (1.4f + 2.2f * open) * p, 0.14f * p * ease(t / 4 + 0.3f), PI / 2 + k * 0.2f * open, 0, left);
        }
        for (int k = -1; k < 2; k += 2) {                                                                       // what it splits is thrown to both sides
            for (int i = 0; i <= 8; i++) { float f = i / 8f, at = Math.max(1.0f, x - 8.5f * p * (1 - f)); m.point(at, -0.1f, side + k * (0.5f + 2.6f * (1 - f)) * p, (0.05f + 0.46f * f * (1 - 0.5f * f)) * p, alpha(f > 0.7f ? PALE : SEA, left * smooth(f * 2))); }
            m.ribbon(STREAK, false, 1, t * 0.2f);
            sheet(m, x - 2.0f * p, 0.1f, side + k * 2.2f * p, Math.max(1.0f, x - 6.5f * p), 1.2f * p, side + k * 3.9f * p, 0, 1, 0, 0.9f * p, 0.03f, left);
        }
        for (int i = 0; i <= 10; i++) { float f = i / 10f; m.point(mix(Math.max(0.8f, x - 9), x - 1.8f * p, f), 0.05f, side, 0.5f * p * f, alpha(CYAN, left * f * 0.8f)); }
        m.ribbon(SOFT, true, 0, 0);
        crack(m, 1.0f, 0, Math.max(1.2f, x - 0.5f), 0, -1.6f, 0.46f * p, 1, 3, 1 - smooth((t - dur + 4) / 4));
        for (int i = 0; i < 12; i++) {                                                                          // teeth of ice torn up along the split
            float at = 2.6f + i * 1.6f, age = t - at * dur / len, k = i % 2 == 0 ? 1 : -1;
            if (age <= 0 || at > len) continue;
            float up = ease(age / 2) * (1 - smooth((age - 7) / 5)), h = (1.8f + 1.1f * rnd(i, 3)) * up;
            spur(m, at, -1.7f, k * (1.8f + 0.5f * rnd(i, 2)) * p, 0.45f * h, h, k * 0.6f * h, 0.42f * up, 1);
        }
        glint(m, x + 2.2f * p, 0.1f, side, 1.1f * p, left);
    }
    private void pierced(MagicMesh m, float t, float dur, float p) {
        float in = ease(t / 3), left = 1 - smooth((t - dur * 0.6f) / (dur * 0.4f)), s = 0.11f * p;
        for (int i = 0; i < 3; i++) {                                                                           // three wedges punched through the point
            float a = i * TAU / 3 + 0.5f, up = i == 0 ? 0.75f : -0.1f, far = s * 9 + (1 - in) * 2.5f * p;
            float dx = cos(a), dz = sin(a), l = len(dx, up, dz); dx /= l; dz /= l; float dy = up / l;
            aim(WEDGE, m, dx * far, dy * far, dz * far, s, -dx, -dy, -dz, left);
        }
        press(m, 0, 0, 0, 1, 0.2f, 0.3f, 3.0f * p, t / 10);
        chips(m, 0, 0, 0, 3.2f * p, (t - 1) / (dur - 1), 16, 0.45f * p, 4, -1);
        glint(m, 0, 0, 0, 1.6f * p * in, 1 - t / 8);
        for (int i = 0; i < 3; i++) crack(m, 0, 0, cos(i * 2.1f + 1) * 2.6f * p, sin(i * 2.1f + 1) * 2.6f * p, -1, 0.3f * p, in, 7 + i, left);
    }

    // ------------------------------------------------------------------ Wedge Volley: five ice nails, struck out of the page
    private void nail(MagicMesh m, float t, float dur, float len, float p) {
        float go = clamp(t / dur), left = 1 - smooth((t - dur + 2) / 2);
        press(m, 2.4f, 0.2f, 0.6f, 1, 0, 0.24f, 2.8f, t / 7);                                                      // the page snaps: a ring of splinters
        for (int j = 0; j < 5; j++) {
            float off = (j - 2) * 0.12f, a = (float) Math.atan(off) - (float) Math.atan(-0.24f), at = Math.max(4.4f, len * go), near = 1 - ease(at / 18), grow = clamp(at / 13);
            float x = at * cos(a), z = at * sin(a) + (j - 2) * 2.4f * near, y = -0.05f + at * (Math.abs(off) * 0.5f - 0.12f) * 0.5f - (0.9f + Math.abs(j - 2) * 0.25f) * near;
            aim(NAIL, m, x, y, z, 0.25f * p * grow, cos(a), 0, sin(a), left);
            for (int k = 0; k < 4; k++) { float q = k * PI / 2 + PI / 4 + t * 0.25f; spur(m, x - cos(a) * 1.2f * grow, y, z - sin(a) * 1.2f * grow, -cos(a) * 1.3f * grow, sin(q) * 1.4f * grow, cos(q) * 1.4f * grow, 0.22f * grow, left); }
            float bx = x * 0.3f, bz = z * 0.3f + (j - 2) * 1.0f * near;
            for (int i = 0; i <= 8; i++) { float f = i / 8f; m.point(mix(bx, x - cos(a), f), y, mix(bz, z - sin(a), f), 0.34f * f, alpha(f > 0.6f ? PALE : SEA, left * f)); }
            m.ribbon(STREAK, false, 1, t * 0.2f);
            glint(m, 2.2f, y, (j - 2) * 1.5f, 1.2f, 1 - t / 4);                                                    // the blow that sends it
        }
    }
    private void nailed(MagicMesh m, float t, float dur, float p) {
        float left = 1 - smooth((t - dur * 0.6f) / (dur * 0.4f));
        for (int i = 0; i < 3; i++) {                                                                           // it multiplies into a tripod that pins the place
            float a = i * TAU / 3 + 0.3f, in = ease((t - i) / 3), far = 1.15f * p + (1 - in) * 2 * p, dx = cos(a) * 0.65f, dz = sin(a) * 0.65f, dy = 0.76f;
            if (in > 0.02f) aim(NAIL, m, dx * far, dy * far - 0.1f, dz * far, 0.13f * p, -dx, -dy, -dz, left);
        }
        press(m, 0, -0.9f, 0, 0, 1, 0, 2.4f * p, t / 9);
        chips(m, 0, -0.3f, 0, 2.2f * p, (t - 1) / (dur - 1), 10, 0.32f * p, 9, -1);
        glint(m, 0, 0.1f, 0, 1.1f * p, 1 - t / 7);
        cold(m, 0, -0.7f, 0, 0.9f * p, 3, t, left);
    }

    // ------------------------------------------------------------------ Wedge Driver: a maul, a wedge, one blow
    private void maul(MagicMesh m, float x, float y, float z, float s, float back, float left) {
        PaintFigure.rest();                                                                                     // swung about the end of its haft
        show(MAUL, m, x - sin(back) * 24 * s, y - 24 * s + cos(back) * 24 * s, z, s, PI / 2, -back, left);
    }
    private void drive(MagicMesh m, float t, float dur, float len, float p) {
        float hit = dur * 0.3f, go = clamp((t - hit) / (dur - hit)), z = 1.7f * (1 - go), y = 0.3f - 0.6f * go, x = mix(3.2f, len, go * go);
        float swing = t < hit ? mix(1.0f, -0.05f, smooth(t / hit) * smooth(t / hit)) : -0.05f - 0.25f * go, gone = 1 - smooth((t - hit - 1) / 3);
        maul(m, 1.7f, 0.35f, 1.8f, 0.11f * p, swing, gone);
        aim(WEDGE, m, x, y, z, 0.135f * p, len - 3.2f, -0.6f, -1.7f, 1 - smooth((t - dur + 1) / 1));
        if (t < hit) { for (int i = 0; i <= 8; i++) { float a = mix(1.0f, swing, i / 8f); m.point(1.7f - sin(a) * 2.9f, -2.65f + cos(a) * 2.9f, 1.7f, 0.5f * i / 8f, alpha(CYAN, i / 8f)); } m.ribbon(SOFT, true, 0, 0); }
        else {
            press(m, 2.2f, 0.3f, 1.4f, 1, 0, 0, 3.0f * p, (t - hit) / 6);
            glint(m, 2.0f, 0.3f, 1.7f, 1.8f, 1 - (t - hit) / 3);
            for (int k = -1; k < 2; k += 2) { for (int i = 0; i <= 6; i++) { float f = i / 6f; m.point(mix(1.8f, x - 1, f), y, z + k * 1.9f * (1 - f), 0.34f * f, alpha(PALE, f)); } m.ribbon(STREAK, false, 1, 0); }
        }
    }
    private void lodged(MagicMesh m, float t, float dur) {
        float blow = 4, left = 1 - smooth((t - dur + 6) / 6), deep = ease(t / 2) * 0.55f + ease((t - blow) / 2) * 0.45f;
        float dx = -0.45f, dy = 0.84f, dz = -0.3f, l = len(dx, dy, dz); dx /= l; dy /= l; dz /= l;                // the way it came in
        float far = 3.4f - 1.7f * deep;
        aim(WEDGE, m, dx * far, dy * far, dz * far, 0.135f, -dx, -dy, -dz, left);
        float back = t < blow ? 1.5f * (1 - smooth(t / blow) * smooth(t / blow)) : 0.3f * smooth((t - blow) / 6), top = far + 2.2f;
        PaintFigure.rest();
        show(MAUL, m, dx * top + back * 1.5f, dy * top + back * 0.7f, dz * top, 0.13f, (float) Math.atan2(-dx, -dz), (float) Math.asin(dy) - back, left * (1 - smooth((t - 10) / 5)));
        press(m, dx * 2.6f, dy * 2.6f, dz * 2.6f, dx, dy, dz, 3.0f, (t - blow) / 7);
        press(m, 0, -0.95f, 0, 0, 1, 0, 3.6f, (t - blow) / 10);
        if (t > blow) {
            for (int i = 0; i < 5; i++) crack(m, 0, 0, cos(i * 1.26f + 0.4f) * 3.1f, sin(i * 1.26f + 0.4f) * 3.1f, -1, 0.34f, ease((t - blow) / 4), 20 + i, left);
            chips(m, 0, 0, 0, 2.8f, (t - blow) / (dur - blow), 12, 0.42f, 2, -1);
            for (int i = 0, n = m.some(9, 4); i < n; i++) { float f = frac((t - blow) * 0.06f + i / (float) n), a = i * 2.4f; glint(m, cos(a) * (0.3f + f), f * 2.6f - 0.2f, sin(a) * (0.3f + f), 0.4f * (1 - f), left); }   // magicules bleeding out
        }
        glint(m, dx * 0.4f, dy * 0.4f, dz * 0.4f, 2.2f, t < blow ? 0 : 1 - (t - blow) / 5);
        for (int i = 0; i < 6; i++) { float a = i * PI / 3 + 0.6f, g = ease((t - blow) / 3) * left, h = 1.4f + 0.7f * rnd(i, 4); spur(m, cos(a) * 1.5f, -1, sin(a) * 1.5f, cos(a) * 0.6f * h * g, h * g, sin(a) * 0.6f * h * g, 0.34f * g, 1); }
    }

    // ------------------------------------------------------------------ Wedge Fan: ribs of ice spread along the ground and swept across
    private void fan(MagicMesh m, float t, float dur, float len) {
        float left = 1 - smooth((t - dur + 5) / 5), y = -1.55f;
        for (int i = 0, n = 9; i < n; i++) {
            float f = i / (float) (n - 1), a = mix(-0.98f, 0.98f, f), born = f * 5, g = ease((t - born) / 7), r = 1.1f + (len - 2.3f) * g, c = cos(a), s = sin(a);
            if (t < born) continue;
            crack(m, c * 0.9f, s * 0.9f, c * r, s * r, y, 0.27f, 1, 31 + i, left);
            aim(WEDGE, m, c * (r + 0.4f), y + 0.6f, s * (r + 0.4f), 0.078f, c, 0.55f, s, left);
            float up = ease((t - born - 5) / 3);
            if (up > 0 && i % 2 == 0) spur(m, c * (len - 0.5f), y - 0.1f, s * (len - 0.5f), c * 0.7f * up, 1.9f * up, s * 0.7f * up, 0.34f, left);
        }
        for (int i = 0; i <= 16; i++) { float a = mix(-1.0f, 1.0f, i / 16f * ease(t / 8)), r = 1.3f + (len - 1.3f) * ease(t / 9); m.point(cos(a) * r, -0.9f, sin(a) * r, 0.55f * sin(PI * i / 16f) + 0.05f, alpha(PALE, left * (1 - smooth((t - 8) / 6)))); }
        m.blade(STREAK, false, 1, 0, 0, 1, 0);
        for (int i = 0; i < 5; i++) { float a = -0.8f + i * 0.4f; cold(m, cos(a) * (len - 1), y + 0.4f, sin(a) * (len - 1), 1.1f * ease((t - 6) / 6), i, t, left); }
    }

    // ------------------------------------------------------------------ Splitting Wedge: lobbed over, pins, then splits apart
    private void lob(MagicMesh m, float t, float dur, float len, float p) {
        float e = clamp(t / dur), k = e * e * (3 - 2 * e), x = mix(2.6f, len, k), z = 2.0f * (1 - k), y = 1.5f + sin(PI * e) * 2.4f, th = mix(2.2f, -PI / 2 - TAU, e);
        aim(WEDGE, m, x, y, z, 0.17f * p * ease(t / 3 + 0.3f), cos(th), sin(th), -0.3f, 1);
        for (int s = -1; s < 2; s += 2) {
            for (int i = 0; i <= 9; i++) { float f = Math.max(0, e - 0.55f * (1 - i / 9f)), q = f * f * (3 - 2 * f); m.point(mix(2.6f, len, q), 1.5f + sin(PI * f) * 2.4f, 2.0f * (1 - q) + s * 1.1f * p, 0.38f * i / 9f, alpha(i > 6 ? PALE : CYAN, i / 9f)); }
            m.ribbon(STREAK, false, 1, 0);
        }
        glint(m, 2.2f, 1.5f, 1.8f, 1.8f, 1 - t / 4);
        press(m, 2.6f, 1.5f, 1.8f, 1, 0, 0, 2.2f, t / 6);
    }
    private void pinned(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 4), blows = (t / 12), tick = frac(blows), sink = Math.min(4, (int) blows + ease(tick * 4)) * 0.09f, left = 1 - smooth((t - dur + 2) / 2);
        float y = 3.55f - sink + (1 - in) * 3;
        aim(WEDGE, m, 0, y + 0.3f, 0, 0.135f, 0, -1, 0, 1);                                                             // hangs driven into the crown of the head
        press(m, 0, y + 2.2f, 0, 0, 1, 0, 2.0f, tick * 1.6f);
        glint(m, 0, y - 1.6f, 0, 1.1f, 1 - tick * 3);
        for (int i = 0; i < 4; i++) {                                                                           // four nails hold the feet
            float a = i * PI / 2 + PI / 4, g = ease((t - 2 - i) / 3), far = r * 0.8f + (1 - g) * 2;
            if (g > 0.02f) aim(NAIL, m, cos(a) * far, 0.55f + (1 - g) * 1.5f, sin(a) * far, 0.065f, -cos(a) * 0.7f, -0.72f, -sin(a) * 0.7f, left);
        }
        for (int k = -1; k < 2; k += 2) crack(m, 0, 0, k * 3.4f, 0.1f * k, 0, 0.24f, ease((t - 4) / Math.max(8, dur * 0.7f)), 40 + k, left);
        hoop(m, 0, 0.08f, 0, 0, 1, 0, r * 1.15f * in, 0.09f, 0.05f, PI / 8, 8, SEA, PALE, left);
        cold(m, 0, 0.3f, 0, 1.2f * in, 5, t, left * 0.7f);
    }
    private void split(MagicMesh m, float t, float dur) {
        float open = ease(t / 6), left = 1 - smooth((t - dur + 7) / 7), fall = ease((t - 6) / 14);
        for (int k = -1; k < 2; k += 2) {                                                                       // the halves tear apart and topple
            PaintFigure.rest(); PaintFigure.bend(0, 0, 0.2f * open + 0.75f * fall, k > 0 ? 0 : PI);
            show(HALF, m, 0, 1.35f - 1.1f * fall, -k * (0.15f + 1.5f * open), 0.11f, PI / 2, PI / 2, left);
        }
        for (int i = 0; i <= 12; i++) { float f = i / 12f; m.point((rnd(i, 3) - 0.5f) * 0.45f * (i > 0 && i < 12 ? 1 : 0), -1 + f * 5.2f * ease(t / 3), (rnd(i, 4) - 0.5f) * 0.3f, (0.16f + 0.5f * open) * sin(PI * f) + 0.02f, alpha(WHITE, 1 - smooth((t - 4) / 9))); }
        m.ribbon(RIBBON, false, 0, 0.5f);
        crack(m, 0, 0, 3.5f, 0.2f, -1, 0.42f, ease(t / 5), 51, left); crack(m, 0, 0, -3.5f, -0.2f, -1, 0.42f, ease(t / 5), 52, left);
        for (int i = 0; i < 4; i++) { float a = PI / 4 + i * PI / 2; crack(m, 0, 0, cos(a) * 3.3f, sin(a) * 3.3f, -1, 0.2f, ease((t - 2) / 5), 53 + i, left); }
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n + 0.2f, g = ease((t - 2 - rnd(i, 7) * 3) / 4) * left, q = 3.0f + 0.5f * rnd(i, 8), h = (1.0f + 0.9f * rnd(i, 9)) * g; spur(m, cos(a) * q, -1, sin(a) * q, cos(a) * 0.5f * h, h, sin(a) * 0.5f * h, 0.3f * g, 1); }
        press(m, 0, -0.85f, 0, 0, 1, 0, 3.7f, t / 10);
        chips(m, 0, 0.3f, 0, 3.4f, t / dur, 20, 0.42f, 6, -1);
        glint(m, 0, 0.5f, 0, 2.6f, 1 - t / 7);
    }

    // ------------------------------------------------------------------ Frost Brand: two toothed frost blades at the hands, a six-armed brand of ice under the feet
    /** The brand itself, flat on height y: six thick arms with barbs, the middle left open. */
    private static void mark(MagicMesh m, float y, float in, float out, float spin, float left) {
        float l = out - in;
        for (int i = 0; i < 6; i++) {
            float a = i * TAU / 6 + spin, c = cos(a), s = sin(a), q = in + l * 0.55f;
            sheet(m, c * in, y, s * in, c * out, y, s * out, -s, 0, c, out * 0.13f, 0.02f, left);
            for (int k = -1; k < 2; k += 2) { float b = a + k * 0.75f, e = out * 0.34f; sheet(m, c * q, y + 0.02f, s * q, c * q + cos(b) * e, y + 0.02f, s * q + sin(b) * e, -sin(b), 0, cos(b), out * 0.075f, 0.02f, left); }
        }
    }
    private void brand(MagicMesh m, float t, float dur) {
        float on = ease((t - 6) / 10) * (1 - smooth((t - dur + 12) / 12));
        if (on < 0.01f) return;
        for (int k = 0; k < 2; k++) {
            float a = t * 0.085f + k * PI, q = 1.6f, y = 0.85f + 0.08f * sin(t * 0.17f + k * 2), c = cos(a), s = sin(a), tx = -s, tz = c;
            aim(WEDGE, m, c * q, y, s * q, 0.062f * on, tx, 0.04f, tz, 1);
            for (int j = 0; j < 4; j++) {                                                                       // the frost that grows along the edge
                float at = 0.55f - j * 0.4f, h = (0.65f + 0.3f * (j % 2)) * (0.85f + 0.15f * sin(t * 0.2f + j * 2 + k)) * on;
                spur(m, c * q + tx * at, y + 0.25f, s * q + tz * at, -tx * h * 0.8f + c * h * 0.3f, h, -tz * h * 0.8f + s * h * 0.3f, 0.2f * on, 1);
            }
            for (int i = 0; i <= 9; i++) { float f = i / 9f, b = a - 0.7f - (1 - f) * 1.7f; m.point(cos(b) * q, y, sin(b) * q, 0.34f * f * on, alpha(f > 0.6f ? PALE : SEA, f * on)); }
            m.blade(STREAK, false, 1, t * 0.1f, 0, 1, 0);
            glint(m, c * q + tx * 1.1f, y, s * q + tz * 1.1f, 0.5f, on * (0.5f + 0.5f * sin(t * 0.3f + k * 3)));
        }
        mark(m, 0.05f, 0.45f, 2.2f * on, t * 0.012f, on);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + t * 0.012f, h = 0.3f + 0.3f * Math.max(0, sin(t * 0.14f + i * 2.1f)); spur(m, cos(a) * 2.15f * on, -0.05f, sin(a) * 2.15f * on, cos(a) * 0.2f * h, h * on, sin(a) * 0.2f * h, 0.14f * on, 1); }
        for (int i = 0; i < 4; i++) { float f = frac(t * 0.035f + i / 4f), a = i * 1.57f + t * 0.02f; glint(m, cos(a) * 1.3f, f * 1.3f + 0.1f, sin(a) * 1.3f, 0.24f * sin(PI * f), on); }
    }
    private void stamped(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 8) / 8), in = smooth(t / 7), hit = clamp((t - 7) / 6);
        for (int k = -1; k < 2; k += 2) {                                                                       // two blades close on the hands
            float q = 1.8f + 2.0f * (1 - in * in);
            aim(WEDGE, m, 0.3f, -0.05f, k * q, 0.075f, 0.45f, 0.3f * in, -k, 1 - smooth((t - 12) / 8));
        }
        float y = mix(2.8f, -0.93f, in * in), g = 0.5f + 0.5f * ease(t / 4);
        mark(m, y, 0.9f, 3.4f * g, PI / 6, left);                                                               // the iron comes down and prints itself in frost
        if (t < 7) for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + PI / 6, c = cos(a), s = sin(a); for (int j = 0; j <= 4; j++) m.point(c * 3.0f * g, y + (1.8f - j * 0.45f), s * 3.0f * g, 0.03f + 0.05f * j, alpha(PALE, j / 4f)); m.ribbon(STREAK, false, 1, 0); }
        press(m, 0, -0.8f, 0, 0, 1, 0, 4.0f, hit);
        for (int i = 0; i < 6; i++) {                                                                           // teeth burst up along every arm, outward
            float a = i * TAU / 6 + PI / 6, c = cos(a), s = sin(a);
            for (int j = 0; j < 3; j++) { float q = 1.4f + j * 0.85f, h = (0.6f + 0.5f * j) * ease((t - 7 - j * 1.5f) / 3) * left; spur(m, c * q, -1, s * q, c * 0.4f * h, h, s * 0.4f * h, 0.2f + 0.05f * j, 1); }
        }
        glint(m, 0.5f, -0.05f, 1.3f, 1.3f, t < 6 ? 0 : 1 - (t - 6) / 7); glint(m, 0.5f, -0.05f, -1.3f, 1.3f, t < 6 ? 0 : 1 - (t - 6) / 7);
        chips(m, 0, -0.5f, 0, 3.0f, (t - 7) / (dur - 7), 12, 0.3f, 12, -1);
    }

    // ------------------------------------------------------------------ Wedge Aegis: a ring of wedges, points out
    private void aegis(MagicMesh m, float t, float dur, float r) {
        float on = ease(t / 9) * (1 - smooth((t - dur + 12) / 12));
        for (int i = 0; i < 8; i++) {
            float a = i * TAU / 8 + t * 0.028f, y = 0.65f + 0.1f * sin(t * 0.11f + i * 1.6f) - (1 - ease((t - i) / 9)) * 1.4f, q = r * (0.45f + 0.55f * ease((t - i) / 11));
            aim(WEDGE, m, cos(a) * q, y, sin(a) * q, 0.04f * on * (i % 2 == 0 ? 1.15f : 0.9f), cos(a), 0, sin(a), 1);
        }
        hoop(m, 0, 0.65f, 0, 0, 1, 0, r * 0.66f * on, 0.07f, 0.09f, t * 0.028f, 8, SEA, PALE, on);
        hoop(m, 0, 0.05f, 0, 0, 1, 0, r * 1.15f * on, 0.11f, 0.03f, -t * 0.015f, 8, DEEP, CYAN, on * 0.85f);
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 - t * 0.05f; glint(m, cos(a) * r * 1.2f, 0.85f, sin(a) * r * 1.2f, 0.3f * Math.max(0, sin(t * 0.2f + i * 2)), on); }
    }
    private void flare(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 9) / 9), out = ease(t / 6);
        for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + PI / 8, q = 1.0f + 2.3f * out; aim(NAIL, m, cos(a) * q, -0.55f, sin(a) * q, 0.062f, cos(a), 0.2f, sin(a), left); }
        for (int i = 0; i < 8; i++) { float a = i * TAU / 8, h = 1.8f * ease((t - 1) / 5) * left; spur(m, cos(a) * 1.5f, -1, sin(a) * 1.5f, cos(a) * h * 0.9f, h * 0.75f, sin(a) * h * 0.9f, 0.36f * left, 1); }
        press(m, 0, -0.85f, 0, 0, 1, 0, 3.8f, t / 11);
                for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + PI / 8; glint(m, cos(a) * (1.4f + 1.8f * out), -0.2f, sin(a) * (1.4f + 1.8f * out), 0.4f, 1 - t / 14); }
    }
    /** A shot that came too close breaks on the ring. */
    private void broken(MagicMesh m, float t, float dur) {
        float left = 1 - t / dur;
        glint(m, 0, 0, 0, 1.8f, left);
        for (int k = -1; k < 2; k += 2) aim(NAIL, m, 0, 0.75f * k * ease(t / 2), -0.75f * k * ease(t / 2), 0.07f, 0, -k, k, left);       // two nails cross and stop it
        press(m, 0, 0, 0, 1, 0, 0, 1.6f, t / dur * 1.2f);
        chips(m, 0, 0, 0, 1.7f, t / dur, 10, 0.32f, 8, -3);
    }

    // ------------------------------------------------------------------ Wedge Wall: a V of wedges driven up out of the ground (x+ = where the caster looks)
    private void wall(MagicMesh m, float t, float dur) {
        float down = smooth((t - dur + 12) / 12);
        for (int w = -3; w <= 3; w++) {
            int q = Math.abs(w); float x = -0.7f * q, up = ease((t - q * 2) / 5) * (1 - down), over = 1 + 0.12f * sin(PI * clamp((t - q * 2 - 3) / 5));
            float size = 0.15f + (q % 2 == 0 ? 0.014f : -0.006f);
            if (up < 0.02f) continue;
            PaintFigure.rest();
            show(WEDGE, m, x, -2.6f + 4.45f * up * over * size / 0.15f - (q < 2 ? 2.6f : 0.1f * q), w, size, PI / 2, -PI / 2 + 0.07f, 1);
            if (w < 3) {                                                                                        // a spur between two, thrust toward the foe
                float h = (w == -1 || w == 0 ? 0.7f : 1.9f) * ease((t - q * 2 - 4) / 4) * (1 - down), xx = x + (w < 0 ? -0.35f : 0.35f);
                spur(m, xx + 0.45f, -0.1f, w + 0.5f, h * 0.75f, h * (0.8f + 0.5f * rnd(w + 3, 2)), 0, 0.34f, 1);
            }
            cold(m, x + 0.6f, 0.3f, w, 0.9f * up, w + 5, t, 0.7f * (1 - down));
        }
        press(m, -1.0f, 0.1f, 0, 0, 1, 0, 3.0f, t / 10);
        for (int k = -1; k < 2; k += 2) crack(m, 0.6f, 0, -2.0f, k * 3.5f, 0, 0.45f, ease(t / 8), 60 + k, 1 - down);
        for (int i = 0; i < 4; i++) { float f = frac(t * 0.04f + i * 0.25f); glint(m, -0.7f * Math.abs(i * 2 - 3), 2.6f + 1.2f * f, i * 2 - 3, 0.45f * sin(PI * f), 1 - down); }
    }
    private void upheave(MagicMesh m, float t, float dur) {
        for (int k = -1; k < 2; k += 2) { chips(m, 1.0f, -0.6f, k * 1.6f, 2.0f, t / dur, 8, 0.36f, 3 + k, -1); press(m, 1.2f, 0, k * 1.8f, 0, 1, 0, 1.8f, t / 9); }
        chips(m, 0, -0.6f, 0, 2.2f, t / dur, 8, 0.4f, 17, -1);
        for (int i = 0; i < 7; i++) { int w = i - 3; float g = ease((t - Math.abs(w)) / 4) * (1 - smooth((t - 14) / 10)), h = (1.3f + 0.7f * rnd(i, 1)) * g; spur(m, 1.6f - 0.7f * Math.abs(w), -1.05f, w, -0.5f * h, h, w * 0.12f * h, 0.34f * g, 1); }
        glint(m, 0, -0.3f, 0, 1.8f, 1 - t / 8);
    }

    // ------------------------------------------------------------------ Wedge Step: ride the wedge in low, then drive it home
    private void step(MagicMesh m, float t, float dur, float len) {
        float ride = dur * 0.5f, go = clamp(t / ride), x = mix(0.3f, len, ease(go)), left = 1 - smooth((t - dur + 4) / 4);
        aim(WEDGE, m, x - 0.8f, -0.75f, 0, 0.125f, 1, -0.04f, 0, 1 - smooth((t - ride) / 3));                        // the wedge being ridden
        for (int k = -1; k < 2; k += 2) {
            for (int i = 1; i <= 8; i++) {                                                                       // the wake it ploughs up
                float at = len * i / 9f, age = t - ride * (1 - (float) Math.cbrt(1 - i / 9f)), g = ease(age / 3) * (1 - smooth((age - 7) / 5)), h = (0.7f + 0.7f * rnd(i, k + 3)) * g;
                if (age > 0 && g > 0.03f) spur(m, at, -1.05f, k * (0.85f + 0.25f * rnd(i, 1)), -0.6f * h, h * 1.25f, k * 1.0f * h, 0.36f * g, 1);
            }
            for (int i = 0; i <= 10; i++) { float f = i / 10f; m.point(mix(Math.max(0.2f, x - 6), x, f), -0.45f, k * 0.5f, 0.2f * f, alpha(PALE, f * (1 - smooth((t - ride) / 5)))); }
            m.ribbon(STREAK, false, 1, 0);
        }
        crack(m, 0.2f, 0, Math.max(0.4f, x), 0, -1, 0.3f, 1, 71, left);
        float e = t - ride;
        if (e < -2) return;
        float in = smooth((e + 2) / 4), y = mix(4.2f, 0.85f, in * in);
        aim(WEDGE, m, len + 2.6f, y, 0, 0.105f, 0, -1, 0, left);                                                   // and drive it home
        press(m, len + 2.6f, -0.85f, 0, 0, 1, 0, 2.6f, (e - 2) / 7);
        glint(m, len + 2.6f, -0.4f, 0, 1.6f, e < 2 ? 0 : 1 - (e - 2) / 4);
        chips(m, len + 2.6f, -0.4f, 0, 2.0f, (e - 2) / (dur - ride - 2), 10, 0.3f, 5, -1);
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + 0.7f; crack(m, len + 2.6f, 0, len + 2.6f + cos(a) * 1.8f, sin(a) * 1.8f, -1, 0.18f, ease((e - 2) / 3), 72 + i, left); }
    }

    // ------------------------------------------------------------------ Wedge Field: the ground cracks and wedges come up through it, every second
    private void field(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 10) / 10);
        for (int i = 0; i < 7; i++) {
            float a = i * TAU / 7 + 0.2f, b = a + 0.35f * (rnd(i, 1) - 0.5f), mx = cos(b) * r * 0.55f, mz = sin(b) * r * 0.55f;
            crack(m, 0, 0, mx, mz, 0, 0.34f, ease(t / 6), 80 + i, left);
            crack(m, mx, mz, cos(a + 0.2f) * r, sin(a + 0.2f) * r, 0.01f, 0.2f, ease((t - 6) / 6), 90 + i, left);
        }
        int wave = (int) (t / 20); float age = t - wave * 20;
        for (int i = 0, n = m.some(13, 7); i < n; i++) {
            float a = i * 2.39996f + wave * 1.1f, q = r * (float) Math.sqrt((i + 0.6f) / (n + 0.4f)) * 0.93f, late = rnd(i, wave) * 3, up = ease((age - late) / 3) * (1 - smooth((age - late - 11) / 6)) * left;
            float x = cos(a) * q, z = sin(a) * q;
            rise(m, x, z, 0.11f + 0.04f * rnd(i, wave + 2), up * low(m, x, z), 0.22f + 0.2f * rnd(i, 5), a, 1);
            if (i % 6 == 0 && age > late) press(m, x, 0.1f, z, 0, 1, 0, 1.3f, (age - late) / 8);
        }
        for (int i = 0, n = m.some(24, 12); i < n; i++) { float a = i * TAU / n, g = ease((t - rnd(i, 9) * 6) / 5) * left, h = (0.45f + 0.5f * rnd(i, 8)) * g; spur(m, cos(a) * r, -0.05f, sin(a) * r, cos(a) * 0.45f * h, h, sin(a) * 0.45f * h, 0.24f * g, 1); }
        for (int i = 0, n = m.some(8, 4); i < n; i++) { float a = i * TAU / n + t * 0.012f; cold(m, cos(a) * r * 0.7f, 0.25f, sin(a) * r * 0.7f, 1.3f, i, t, left * 0.6f); }
    }
    /** One of the three thrusts the field sends each second: a great wedge and two small straight up. */
    private void thrust(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 5) / 5), up = ease(t / 3), low = low(m, 0, 0);
        left *= low;
        rise(m, 0, 0, 0.13f, up * left, 0.08f, 0.6f, 1);
        rise(m, 0.9f, 0.3f, 0.07f, ease((t - 1) / 3) * left, 0.45f, 0.3f, 1);
        rise(m, -0.6f, -0.8f, 0.07f, ease((t - 2) / 3) * left, 0.45f, 4.1f, 1);
        press(m, 0, 0.15f, 0, 0, 1, 0, 2.2f, t / 8);
        chips(m, 0, 0.4f, 0, 1.9f, t / dur, 8, 0.3f, (int) dur, 0);
        glint(m, 0, 3.4f * up * low, 0, 1.2f, 1 - (t - 2) / 6);
    }

    // ------------------------------------------------------------------ World End Martyr
    /** The giant itself, over the aim point, looking where the caster looks. */
    private void martyr(MagicMesh m, float t, float dur) {
        float up = ease(t / 22), left = 1 - smooth((t - dur + 10) / 10), flap = sin(t * 0.11f) * up;
        PaintFigure.rest();
        PaintFigure.bend(1, 0.12f + 0.05f * sin(t * 0.07f), 0, 0);
        PaintFigure.bend(2, 0, -0.14f * flap - (1 - up) * 1.0f, 0.1f * flap - (1 - up) * 0.5f);
        PaintFigure.bend(3, 0, 0.14f * flap + (1 - up) * 1.0f, -0.1f * flap + (1 - up) * 0.5f);
        PaintFigure.bend(4, 0, t * 0.06f, 0.06f * sin(t * 0.09f));
        PaintFigure.bend(5, 0, -t * 0.09f, -0.08f * sin(t * 0.09f));
        float stamp = t % 30 < 6 ? sin(PI * (t % 30) / 6) : 0;
        PaintFigure.bend(6, -0.25f * flap * 0.4f - 0.5f * stamp, 0, 0); PaintFigure.bend(7, -0.25f * flap * 0.4f - 0.5f * stamp, 0, 0);
        show(ANGEL, m, 0, -8.5f * (1 - up) + 0.15f * sin(t * 0.09f) * up, 0, 0.119f, PI / 2, 0, left);
        for (int i = 0, n = m.some(10, 6); i < n; i++) {                                                          // the ice it broke out of
            float a = i * TAU / n + 0.3f, g = ease((t - rnd(i, 1) * 8) / 6) * left, q = 3.2f + 1.3f * rnd(i, 2), h = (1.4f + 1.8f * rnd(i, 3)) * g;
            spur(m, cos(a) * q, -0.2f, sin(a) * q, cos(a) * 0.55f * h, h, sin(a) * 0.55f * h, 0.45f * g, 1);
        }
        for (int i = 0; i < 5; i++) crack(m, 0, 0, cos(i * 1.26f) * 7, sin(i * 1.26f) * 7, 0, 0.55f, ease(t / 12), 100 + i, left);
        glint(m, 0.8f, 7.1f, 0, 2.2f, left * up * (0.4f + 0.6f * Math.max(0, sin(t * PI / 10))));                // the head, where the beams leave
        m.halo(0, 7, 0, 3, 5, alpha(CYAN, 0.16f * up * left));
        for (int i = 0, n = m.some(16, 6); i < n; i++) { float f = frac(t * 0.018f + rnd(i, 4)), a = i * 2.4f; glint(m, cos(a) * (2 + 5 * rnd(i, 5)), 11 - 11 * f, sin(a) * (2 + 5 * rnd(i, 5)), 0.22f, left * sin(PI * f)); }
    }
    private void beam(MagicMesh m, float t, float dur, float len, float p) {
        float go = clamp(t / 2.5f), left = 1 - smooth((t - dur + 4) / 4), head = len * go, w = 0.3f * p * (0.8f + 0.2f * sin(t * 2.3f));
        for (int o = 0; o < 3; o++) {
            for (int i = 0; i <= 10; i++) { float f = i / 10f; m.point(head * f, 0, 0, w * (o == 0 ? 1.7f : o == 1 ? 1.0f : 0.4f) * (0.5f + 0.5f * f), alpha(o == 0 ? SEA : o == 1 ? CYAN : WHITE, left * (o == 0 ? 0.75f : 1))); }
            m.ribbon(o == 0 ? STREAK : RIBBON, o == 2, 3, -t * 0.4f);
        }
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float f = frac(i / (float) n + t * 0.07f), at = head * f, a = i * 2.4f + t * 0.3f; if (at < 1) continue; spur(m, at - 0.4f, cos(a) * w * 1.7f, sin(a) * w * 1.7f, 0.9f, cos(a) * 0.15f, sin(a) * 0.15f, 0.13f * left, 1); }
        glint(m, 0.3f, 0, 0, 1.4f * p, 1 - t / 7);
        if (go < 1) return;
        for (int i = 0; i < 7; i++) { float a = i * TAU / 7, g = ease((t - 2.5f) / 3) * left * p; spur(m, len, 0, 0, -0.45f * g, cos(a) * 1.15f * g, sin(a) * 1.15f * g, 0.2f * g, 1); }
        glint(m, len, 0, 0, 1.6f * p, left);
        chips(m, len, 0, 0, 1.8f * p, (t - 2.5f) / (dur - 2.5f), 6, 0.3f, 13, -3);
    }
    /** Its wings open: barriers shatter round it (the middle is three blocks up). */
    private void shatter(MagicMesh m, float t, float dur) {
        float e = t / dur, out = ease(e * 1.6f), left = 1 - smooth((e - 0.6f) / 0.4f);
        for (int i = 0, n = m.some(26, 12); i < n; i++) { float x = way(i, n, 0), y = way(i, n, 1) * 0.6f + 0.15f, z = way(i, n, 2), q = 2 + 9 * out; PaintFigure.rest(); show(CHUNK, m, x * q, y * q, z * q, 0.07f * (0.5f + rnd(i, 3)), i + t * 0.2f, t * 0.15f, left); }
        for (int i = 0, n = m.some(22, 12); i < n; i++) { float x = way(i, n, 0), y = way(i, n, 1) * 0.7f, z = way(i, n, 2), q = 1.5f + 9 * out, l = 3.0f * (1 - e * 0.6f); spur(m, x * q, y * q, z * q, x * l, y * l, z * l, 0.3f * left, 1); }
        for (int i = 0; i < 9; i++) { float x = way(i, 9, 0), y = way(i, 9, 1) * 0.5f, z = way(i, 9, 2), q = 1.5f + 6 * out; aim(WEDGE, m, x * q, y * q, z * q, 0.075f, -z + x * e * 3, y + e, x + z * e * 3, left); }
        glint(m, 0, 3, 0, 5, 1 - e * 3);
    }
    /** The talons come down: everything within five blocks. */
    private void stamp(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 8) / 8);
        press(m, 0, 0.3f, 0, 0, 1, 0, 5.4f, t / 11);
        for (int i = 0, n = m.some(12, 8); i < n; i++) { float a = i * TAU / n + 0.26f, g = ease((t - 2) / 4) * left, h = (1.1f + 0.7f * rnd(i, 2)) * g; spur(m, cos(a) * 4.6f, -0.1f, sin(a) * 4.6f, cos(a) * 0.8f * h, h, sin(a) * 0.8f * h, 0.36f * g, 1); }
        chips(m, 0, 0.3f, 0, 5.0f, t / dur, 14, 0.45f, 14, 0);
        for (int i = 0; i < 6; i++) crack(m, cos(i * 1.05f) * 1.2f, sin(i * 1.05f) * 1.2f, cos(i * 1.05f) * 4.8f, sin(i * 1.05f) * 4.8f, 0.02f, 0.3f, ease(t / 5), 110 + i, left);
    }

    // ------------------------------------------------------------------ World End Church
    private void church(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 16) / 16), s = 0.125f;
        for (int k = 0; k < 8; k++) {                                                                             // the bays rise one after another
            float a = PI / 8 + k * PI / 4, up = ease((t - k * 2) / 22); PaintFigure.rest();
            if (up > 0.02f) show(BAY, m, cos(a) * 51.7f * s, -10 * (1 - up), sin(a) * 51.7f * s, s, PI / 2 - a, 0, left);
        }
        float top = ease((t - 24) / 20); PaintFigure.rest();
        if (top > 0.02f) show(SPIRE, m, 0, 9 * (1 - top), 0, s, 0, 0, left * top);
        glint(m, 0, 18.6f, 0, 2.4f, left * ease((t - 42) / 8) * (0.7f + 0.3f * sin(t * 0.15f)));
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, r * ease(t / 30), 0, alpha(0xFFB8E8F8, 0.4f * left));           // the frozen floor
        m.sign(SIGIL_FROST, false, 0, 0.05f, 0, 0, 1, 0, 6.2f * ease(t / 20), t * 0.004f, alpha(SEA, 0.9f * left));
        for (int i = 0, n = m.some(18, 9); i < n; i++) {                                                          // the edge of the cold
            float a = i * TAU / n, g = ease((t - 10 - rnd(i, 1) * 14) / 8) * left, h = (0.7f + 0.9f * rnd(i, 2)) * g;
            spur(m, cos(a) * r, -0.1f, sin(a) * r, cos(a) * 0.4f * h, h, sin(a) * 0.4f * h, 0.3f * g, 1);
        }
        for (int i = 0, n = m.some(36, 12); i < n; i++) { float f = frac(t * (0.006f + 0.006f * rnd(i, 3)) + rnd(i, 4)), a = i * 2.39996f, q = r * (float) Math.sqrt(rnd(i, 5)); m.sprite(SPARK, true, cos(a) * q + 0.3f * sin(t * 0.05f + i), 9 * (1 - f), sin(a) * q, 0.16f, i, alpha(WHITE, left * smooth(f * 8) * smooth(t / 30))); }
        for (int i = 0, n = m.some(8, 4); i < n; i++) { float a = i * TAU / n + t * 0.006f; cold(m, cos(a) * 8.5f, 0.2f, sin(a) * 8.5f, 1.8f, i, t, left * 0.55f); }
    }
    /** The church comes up: cold pours up round the caster (the middle is one block up). */
    private void rime(MagicMesh m, float t, float dur) {
        float e = t / dur, left = 1 - smooth((e - 0.6f) / 0.4f);
        press(m, 0, -0.8f, 0, 0, 1, 0, 8, e * 1.3f);
        for (int i = 0, n = m.some(14, 8); i < n; i++) { float a = i * TAU / n, f = clamp(e * 1.8f - rnd(i, 1) * 0.6f); if (f > 0 && f < 1) { float q = 5.0f + 1.5f * rnd(i, 2), y = -1 + 6 * ease(f), h = 3.4f * sin(PI * f); spur(m, cos(a) * q, y - h * 0.3f, sin(a) * q, cos(a) * 0.15f * h, h, sin(a) * 0.15f * h, 0.45f * sin(PI * f), 1); } }
        for (int i = 0; i < 8; i++) { float a = i * PI / 4; cold(m, cos(a) * (2 + 6 * ease(e)), -0.5f, sin(a) * (2 + 6 * ease(e)), 1.6f, i, t, left); }
    }
    /** Every three seconds the temperature falls to nothing: a front of frost runs to the edge. */
    private void absolute(MagicMesh m, float t, float dur) {
        float e = t / dur, out = ease(e), left = 1 - e * e;
        press(m, 0, 0.25f, 0, 0, 1, 0, 9f, e);
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = i * TAU / n; cold(m, cos(a) * 14.2f * out, 0.5f, sin(a) * 14.2f * out, 2.4f, i, t, left); }
        for (int i = 0, n = m.some(32, 16); i < n; i++) { float a = i * TAU / n, q = 15 * out, h = (1.7f + 1.3f * rnd(i, 1)) * sin(PI * clamp(e * 1.15f)); spur(m, cos(a) * q, 0, sin(a) * q, cos(a) * h * 0.7f, h, sin(a) * h * 0.7f, 0.65f * left, 1); }
        for (int i = 0; i < 8; i++) glint(m, cos(i * PI / 4) * 7, 5.4f + 0.3f * sin(i), sin(i * PI / 4) * 7, 1.4f * sin(PI * e), left);
    }

    // ------------------------------------------------------------------ Wedge Anchor: driven in beside the foe, chained to it
    private void anchor(MagicMesh m, float t, float dur, float len) {
        float fly = 6, e = clamp(t / fly), left = 1 - smooth((t - dur + 7) / 7), g = -1.62f, s = t - fly;
        float nod = smooth((e - 0.5f) * 2), dx = mix(1, -0.12f, nod), dy = mix(0.25f, -1, nod);
        for (int k = -1; k < 2; k += 2) {
            float bx = len + 0.2f * k, bz = 2.6f * k, dz = mix(0.2f, -0.12f, nod) * k;
            float x = mix(1.8f, bx, e), y = mix(0.3f, 1.7f, e) + sin(PI * e) * 2.2f - smooth(s / 1.5f) * 1.6f, z = mix(1.6f * k, bz, e), size = mix(0.07f, 0.14f, e);
            aim(WEDGE, m, x, y, z, size, dx, dy, dz, left);                                                       // noses over and goes in like a stake
            float hx = x - dx * size * 13, hy = y - dy * size * 13, hz = z - dz * size * 13;
            float tx = e < 1 ? 1.2f : len, ty = e < 1 ? -0.5f : -0.55f, tz = (e < 1 ? 0.9f : 0.3f) * k;
            for (int i = 0; i < 14; i++) { float f = i / 13f; X[i] = mix(hx, tx, f); Y[i] = mix(hy, ty, f) - 0.45f * sin(PI * f) * (1 - smooth((s - 1) / 3)); Z[i] = mix(hz, tz, f); }
            chain(m, 14, 2.0f, 16, SEA, PALE, WHITE, frac(t * 0.04f + k * 0.25f), 0.1f, left);
            if (e < 1) continue;
            press(m, bx, g + 0.15f, bz, 0, 1, 0, 1.9f, s / 8);
            glint(m, bx, g + 0.5f, bz, 1.3f, 1 - s / 5);
            for (int i = 0; i < 4; i++) crack(m, bx, bz, bx + cos(i * 1.57f + k) * 1.7f, bz + sin(i * 1.57f + k) * 1.7f, g, 0.2f, ease(s / 4), 120 + i + k * 7, left);
            chips(m, bx, g + 0.3f, bz, 1.5f, s / 16, 6, 0.3f, 15 + k, g);
        }
        if (e < 1) return;
        hoop(m, len, -0.55f, 0, 0, 1, 0.08f, 0.75f, 0.13f, 0.15f, 0, 8, DEEP, PALE, ease(s / 3) * left);              // the shackle
        hoop(m, len, g + 0.08f, 0, 0, 1, 0, 1.6f * ease(s / 4), 0.09f, 0.04f, PI / 8, 8, SEA, CYAN, left);
        cold(m, len, g + 0.4f, 0, 1.1f, 6, t, left * 0.6f);
    }

    // ------------------------------------------------------------------ Wedge Spiral: a drill of wedges
    private void spiral(MagicMesh m, float t, float dur, float len, float p) {
        float arrive = dur * 0.55f, head = mix(2.0f, len, clamp(t / arrive)), left = 1 - smooth((t - dur + 6) / 6), R = 1.15f * p, spin = t * 0.55f;
        for (int i = 0, n = m.some(14, 7); i < n; i++) {                                                           // wedges wound round the way, edges leading
            float at = head - 0.6f - i * 0.95f; if (at < 0.9f) continue;
            float a = at * 1.15f - spin, grow = 1 - 0.45f * i / n;
            aim(WEDGE, m, at, cos(a) * R, sin(a) * R, 0.052f * p * grow, 1, -sin(a) * 0.8f, cos(a) * 0.8f, left);
        }
        for (int i = 0; i < 4; i++) {                                                                              // the bit
            float a = i * PI / 2 + spin * 1.3f;
            aim(WEDGE, m, head + 0.2f, cos(a) * 0.45f * p, sin(a) * 0.45f * p, 0.062f * p, 1, -cos(a) * 0.45f - sin(a) * 0.3f, -sin(a) * 0.45f + cos(a) * 0.3f, left);
        }
        for (int k = 0; k < 2; k++) {
            for (int i = 0; i <= 28; i++) { float f = i / 28f, at = mix(Math.max(0.7f, head - 11), head + 1.2f, f), a = at * 1.15f - spin + k * PI + 0.7f, q = R * (1.12f - 0.85f * smooth((f - 0.8f) / 0.2f)); m.point(at, cos(a) * q, sin(a) * q, 0.16f * p * smooth(f * 3), alpha(k == 0 ? CYAN : PALE, left)); }
            m.ribbon(STREAK, false, 1, 0);
        }
        glint(m, 1.4f, 0, 0, 1.8f, 1 - t / 5);
        crack(m, 1.2f, 0, Math.max(1.4f, head), 0, -1.6f, 0.36f, 1, 131, left);
        glint(m, head + 1.6f * p, 0, 0, 1.0f, left);
        if (t > arrive) { press(m, head, 0, 0, 1, 0, 0, 2.6f, (t - arrive) / 7); chips(m, head, 0, 0, 2.4f, (t - arrive) / (dur - arrive), 12, 0.34f, 16, -1.6f); }
    }

    // ------------------------------------------------------------------ Wedge Cataclysm: giants out of the sky
    private static final float[] CX = {0.2f, 3.7f, -2.0f, -3.0f, 1.7f}, CZ = {0.1f, 1.5f, 3.7f, -2.5f, -3.6f};
    private static void giant(MagicMesh m, int i, float high, float left) {
        float a = i * 1.7f, lx = i == 0 ? 0.05f : CX[i] * 0.07f, lz = i == 0 ? 0 : CZ[i] * 0.07f;
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, a);
        float size = (i == 0 ? 0.23f : 0.16f) * low(m, CX[i], CZ[i]), l = len(lx, 1, lz);
        show(WEDGE, m, CX[i] + lx / l * size * 11, high + size * 11, CZ[i] + lz / l * size * 11, size, (float) Math.atan2(-lx, -lz), (float) Math.asin(1 / l), left);
    }
    private void falling(MagicMesh m, float t, float dur) {
        float warn = ease(t / 5);
        m.sign(SOFT, false, 0, 0.04f, 0, 0, 1, 0, 5.6f * warn, 0, alpha(ABYSS, 0.5f * smooth(t / dur)));
        for (int i = 0, n = m.some(24, 12); i < n; i++) { float a = i * TAU / n + t * 0.03f, h = (0.4f + 0.3f * (i % 2)) * warn; spur(m, cos(a) * 5, 0, sin(a) * 5, -cos(a) * 0.5f * h, h, -sin(a) * 0.5f * h, 0.2f * warn, 1); }
        for (int i = 0; i < 5; i++) {
            float f = clamp((t - i * 0.7f) / (dur - 1 - i * 0.7f)), high = 9.5f * (1 - f * f);
            giant(m, i, high, 1);
            for (int k = 0; k <= 6; k++) { float q = k / 6f; m.point(CX[i], high + 3 + q * 6 * f, CZ[i], (i == 0 ? 0.6f : 0.4f) * (1 - q), alpha(PALE, (1 - q) * f * smooth(low(m, CX[i], CZ[i]) * 1.6f - 0.6f))); }
            m.ribbon(STREAK, false, 1, t * 0.2f);
            crack(m, CX[i], CZ[i], CX[i] * 1.5f + 0.7f, CZ[i] * 1.5f + 0.5f, 0, 0.14f, smooth((t - 6) / 8), 140 + i, 1);
        }
    }
    private void landed(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 9) / 9), sink = 0.5f * ease(t / 3);
        for (int i = 0; i < 5; i++) {
            giant(m, i, -sink, left);
            press(m, CX[i], 0.2f, CZ[i], 0, 1, 0, 2.2f, (t - i * 0.5f) / 9);
        }
        press(m, 0, 0.35f, 0, 0, 1, 0, 6.2f, t / 12);
        for (int i = 0; i < 7; i++) { float a = i * TAU / 7 + 0.4f; crack(m, cos(a) * 0.8f, sin(a) * 0.8f, cos(a) * 5.4f, sin(a) * 5.4f, 0.02f, 0.48f, ease(t / 5), 150 + i, left); }
        chips(m, 0, 0.5f, 0, 5.5f, t / dur, 24, 0.6f, 18, 0);
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float a = i * TAU / n; cold(m, cos(a) * (2 + 3.5f * ease(t / dur)), 0.5f, sin(a) * (2 + 3.5f * ease(t / dur)), 1.5f, i, t, left); }
    }
}
