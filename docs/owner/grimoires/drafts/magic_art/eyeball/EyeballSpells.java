package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Eyeball Magic: blocky free-floating eyes (Blender figures) with red veins, lids that open and shut, and solid gaze beams. One drawing for every spell. */
final class EyeballSpells extends MagicArt {
    private static final String[] PAGES = {"eyeball_strike", "sniper_eye", "roving_eyes", "petrifying_gaze", "magicule_scan", "eye_swap", "sight_share", "guardian_eyes",
        "scouting_eyes", "jamming_gaze_field", "catoblepas_s_evil_eye", "swarm_of_eyes", "eyeball_volley", "optic_beam", "eyeball_storm"};
    private static final int STRIKE = 0, SNIPER = 1, ROVING = 2, PETRIFY = 3, SCAN = 4, SWAP = 5, SHARE = 6, GUARD = 7, SCOUT = 8, JAM = 9, EVIL = 10, SWARM = 11, VOLLEY = 12, OPTIC = 13, STORM = 14;

    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure BIG = new PaintFigure("eyeball_big", KIT), MID = new PaintFigure("eyeball_mid", KIT), TINY = new PaintFigure("eyeball_tiny", KIT),
        LIDS = new PaintFigure("eyeball_lidded", KIT), BOOK = new PaintFigure("eyeball_book", KIT), STONE = new PaintFigure("eyeball_stone", KIT);

    private static final int VD = 0xFF3A0410, VL = 0xFFD02A34, VG = 0xFFFF5A4A, FD = 0xFF441022, FL = 0xFFD46A78, RED = 0xFFFF2A2A, DEEP = 0xFF7A0614, PALE = 0xFFFFE2D4;

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ eyes
    /** Puts a figure at x, y, z that looks along d; {@code r} the radius of its ball in blocks, {@code left} burns it away. */
    private static void put(MagicMesh m, PaintFigure f, float x, float y, float z, float r, float dx, float dy, float dz, float left) {
        r *= near(m, x, y, z, r);
        if (r < 0.02f || left < 0.04f) return;
        f.draw(m, x, y, z, r / (f == TINY ? 5.2f : 7f), (float) Math.atan2(dx, dz), (float) Math.atan2(-dy, Math.sqrt(dx * dx + dz * dz)), -99, 99, 0.1f, alpha(0xFFFFFFFF, left));
    }
    /** 0 for what would sit on the viewer's nose, 1 from a few blocks off. */
    private static float near(MagicMesh m, float x, float y, float z, float r) { return smooth((len(m.eye(0) - x, m.eye(1) - y, m.eye(2) - z) - r - 1.8f) / 3.0f); }
    /** Flying eye: the gaze roves and the nerves trail and whip. {@code joints} 3 for the great eye, 2 for the plain one, 1 for the tiny one. */
    private static void eye(MagicMesh m, PaintFigure f, float x, float y, float z, float r, float dx, float dy, float dz, float t, float seed, float left) {
        PaintFigure.rest();
        int first = f == TINY ? 1 : 2, n = f == BIG ? 3 : f == MID ? 2 : 1;
        if (f != TINY) PaintFigure.bend(1, 0.12f * sin(t * 0.37f + seed * 2.1f), 0.16f * sin(t * 0.23f + seed), 0);
        for (int i = 0; i < n; i++) PaintFigure.bend(first + i, 0.34f * sin(t * 0.8f - i * 1.3f + seed), 0.42f * sin(t * 0.65f - i * 1.6f + seed * 1.7f), 0);
        put(m, f, x, y, z, r, dx, dy, dz, left);
    }
    /** An eye with lids, {@code open} 0 shut .. 1 wide. */
    private static void lidded(MagicMesh m, float x, float y, float z, float r, float dx, float dy, float dz, float open, float t, float left) {
        PaintFigure.rest();
        PaintFigure.bend(1, 0.09f * sin(t * 0.19f), 0.13f * sin(t * 0.13f + 1), 0);
        float shut = 1 - clamp(open);
        PaintFigure.bend(2, 0.87f * shut - 0.08f * clamp(open), 0, 0); PaintFigure.bend(3, -0.87f * shut + 0.05f * clamp(open), 0, 0);
        put(m, LIDS, x, y, z, r, dx, dy, dz, left);
    }

    // ------------------------------------------------------------------ veins, beams, lids of air
    /** The wandering way of the i-th of the four eyes that left the grimoire. */
    private static float roveX(float k, float len) { return mix(2.1f, len, k * k * 0.5f + k * 0.5f); }
    private static float roveY(float k, int i) { return mix(-0.2f, 0, k) + (i % 2 == 0 ? 2.1f : 0.3f) * sin(PI * clamp(k)) + 0.45f * sin(k * 13 + i * 2); }
    private static float roveZ(float k, int i) { return mix(-1.9f, 0, smooth(k)) + (i < 2 ? -1 : 1) * (3.0f - i % 2 * 1.0f) * sin(PI * clamp(k)) * smooth(k * 6) + 0.7f * sin(k * 10 + i * 4); }
    /** A twisting solid vein from a to b, lifted by {@code arc} in the middle. */
    private static void vein(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float arc, float wild, float w0, float w1, int seed, float t, float glow) {
        if (w0 < 0.01f && w1 < 0.01f) return;
        int n = m.some(11, 5);
        for (int i = 0; i < n; i++) {
            float f = i / (n - 1f), k = wild * sin(PI * f);
            X[i] = mix(x0, x1, f) + k * sin(f * 9 + seed * 1.7f - t * 0.4f); Y[i] = mix(y0, y1, f) + arc * sin(PI * f) + k * sin(f * 11 + seed * 2.9f + t * 0.3f); Z[i] = mix(z0, z1, f) + k * sin(f * 8 + seed * 4.1f - t * 0.35f); W[i] = mix(w0, w1, f);
        }
        stem(m, n, 5, VD, VL, VG, glow, t);
    }
    /** A solid gaze beam: white core, red edge, soft light round it. */
    private static void beam(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float w0, float w1, int core, int edge, float t, float left) {
        if (left < 0.04f || w0 + w1 < 0.02f) return;
        int n = 9;
        for (int i = 0; i < n; i++) { float f = i / (n - 1f), beat = 1 + 0.16f * sin(f * 22 - t * 2.1f); X[i] = mix(x0, x1, f); Y[i] = mix(y0, y1, f); Z[i] = mix(z0, z1, f); W[i] = mix(w0, w1, f) * beat * left; }
        rimmed(m, n, 7, core, edge, 1);
        for (int i = 0; i < n; i++) m.point(X[i], Y[i], Z[i], W[i] * 3.2f, alpha(edge, 0.45f * left));
        m.ribbon(STREAK, false, 3, -t * 0.12f);
    }
    /** One eyelid of flesh in the plane (side, up): a thick arc from corner to corner; {@code high} above the middle (below when negative). */
    private static void lidArc(MagicMesh m, float x, float y, float z, float sx, float sz, float wide, float high, float thick, int dark, int light, float t, int lashes) {
        if (thick < 0.01f || wide < 0.05f) return;
        int n = m.some(13, 7);
        for (int i = 0; i < n; i++) { float u = i / (n - 1f) * 2 - 1, v = 1 - u * u; X[i] = x + sx * wide * u; Y[i] = y + high * v; Z[i] = z + sz * wide * u; W[i] = thick * (0.3f + 0.7f * v); }
        stem(m, n, 5, dark, light, VG, 0, t);
        for (int i = 0; i < lashes; i++) { float u = (i + 0.5f) / lashes * 2 - 1, v = 1 - u * u, way = Math.signum(high); thorn(m, x + sx * wide * u, y + high * v, z + sz * wide * u, sx * u * wide * 0.25f, way * 0.55f * v * thick * 5 + way * 0.1f, sz * u * wide * 0.25f, thick * 0.5f, dark, light); }
    }
    /** A firm bar between two points. */
    private static void bar(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float half, int dark, int light, float left) {
        float dx = (x1 - x0) / 2, dy = (y1 - y0) / 2, dz = (z1 - z0) / 2;
        if (half < 0.008f || left < 0.04f || len(dx, dy, dz) < 0.01f) return;
        axes(dx, dy, dz);
        box(m, x0 + dx, y0 + dy, z0 + dz, dx, dy, dz, F[3] * half, F[4] * half, F[5] * half, F[6] * half, F[7] * half, F[8] * half, dark, light, left);
    }
    /** A bar of the gun sight, in the plane that faces the viewer (SEEN from m.facing), between two points given round the circle. */
    private static void sight(MagicMesh m, float r0, float a0, float r1, float a1, float half, float left) {
        float u0 = cos(a0) * r0, v0 = sin(a0) * r0, u1 = cos(a1) * r1, v1 = sin(a1) * r1;
        bar(m, SEEN[3] * u0 + SEEN[6] * v0, 0.1f + SEEN[4] * u0 + SEEN[7] * v0, SEEN[5] * u0 + SEEN[8] * v0, SEEN[3] * u1 + SEEN[6] * v1, 0.1f + SEEN[4] * u1 + SEEN[7] * v1, SEEN[5] * u1 + SEEN[8] * v1, half, DEEP, 0xFFFF4438, left);
    }
    /** A tooth of stone: three blocks, each smaller, leaning out. */
    private static void tooth(MagicMesh m, float x, float y, float z, float lx, float lz, float high, int seed, float left) {
        if (high < 0.1f) return;
        PaintFigure.rest();
        for (int k = 0; k < 3; k++) { float f = k * 0.33f * high, half = high * (0.22f - 0.062f * k); STONE.draw(m, x + lx * f, y + f + half * 0.6f, z + lz * f, half / 4.5f, seed + k * 0.8f, 0.2f * sin(seed + k), -99, 99, 0.1f, alpha(0xFFFFFFFF, left)); }
    }
    /** Cubes of red flung out from a point, falling. */
    private static void drops(MagicMesh m, float x, float y, float z, float reach, float e, int many, float size, int salt) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float d = reach * (0.45f + 0.65f * rnd(i, salt)) * ease(e), ux = way(i, n, 0), uy = Math.abs(way(i, n, 1)) * 0.8f + 0.1f, uz = way(i, n, 2);
            stone(m, x + ux * d, y + uy * d - 1.2f * reach * e * e, z + uz * d, size * (1 - e * 0.7f) * (0.6f + 0.6f * rnd(i, salt + 3)), i + e * 7, i * 2 + e * 9, DEEP, 0xFFFF4A40);
        }
    }

    // ------------------------------------------------------------------ cast
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        float gone = 1 - smooth((t - (dur - 3)) / 3f);
        switch (spell) {
            case STRIKE -> {   // a lid of flesh tears open in the air, a great eye rips out of it and drags thick veins across the field
                float s = Math.min(1.3f, p), k = clamp((t - 1) / (dur - 1.5f)), x = mix(2.0f, len, k), side = 1.1f * (1 - smooth(x / 9f)), y = 0.45f * sin(PI * clamp(x / 14f));
                float open = span(t, 0, 3, 7, 11);
                lidArc(m, 2.0f, 0.15f, 0.2f, 0, 1, 2.2f, 1.55f * open, 0.2f * span(t, 0, 1.5f, 8, 11), FD, FL, t, 7);
                lidArc(m, 2.0f, 0.15f, 0.2f, 0, 1, 2.2f, -1.25f * open, 0.2f * span(t, 0, 1.5f, 8, 11), FD, FL, t, 5);
                eye(m, BIG, x, y, side, 1.5f * s * ease(t / 2.5f), 1, -0.04f, -side * 0.12f, t * 1.6f, 3, gone);
                for (int i = 0; i < 4; i++) {
                    float a = i * PI / 2 + PI / 4, rz = cos(a) * 2.0f, ry = sin(a) * 1.15f + 0.15f, tail = Math.max(2.0f, x - 8 - i);
                    float anchor = smooth((tail - 2) / 9f);
                    vein(m, tail, ry * (1 - anchor), 0.2f + rz * (1 - anchor), x - 0.5f, y + ry * 0.12f, side + rz * 0.12f, ry * 0.2f, 0.55f, 0.08f, 0.46f * s * gone, i + 2, t, 0.35f * gone);
                }
                for (int i = 0, n = m.some(5, 3); i < n; i++) { float back = x - 1.4f - i * 1.5f; if (back > 2) m.wave(back, y, side, 1, 0, 0, (1.0f + 0.22f * i) * s, 0.25f + 0.13f * i, alpha(RED, 0.7f * gone)); }
                m.streak(STREAK, false, Math.max(2, x - 9), y, side, Math.min(9, x - 2), 0, 0, 0.85f * s, 0, alpha(DEEP, 0.75f * gone));
            }
            case SNIPER -> {   // one lidded eye far ahead and high, a square scope in front of it, one instant shot
                float ex = Math.min(len * 0.4f, 7), ey = 3.0f, ez = 2.8f, on = span(t, 0, 1.5f, dur - 6, dur), dx = len - ex, dy = -ey, dz = -ez, l = len(dx, dy, dz); dx /= l; dy /= l; dz /= l;
                lidded(m, ex, ey, ez, 1.35f * ease(t / 2.5f), dx, dy, dz, ease(t / 2f) * (1 - smooth((t - (dur - 6)) / 5)), t * 0.3f, gone);
                axes(dx, dy, dz);
                float ax = F[3], ay = F[4], az = F[5], bx = F[6], by = F[7], bz = F[8];
                for (int i = 0; i < 2; i++) {                                                  // the scope: two square frames that turn against each other
                    float d = 2.2f + i * 1.5f, h = (i == 0 ? 1.35f : 0.85f) * on, a = (i == 0 ? 1 : -1) * t * 0.09f + PI / 4, cx = ex + dx * d, cy = ey + dy * d, cz = ez + dz * d;
                    for (int q = 0; q < 4; q++) { float a0 = a + q * PI / 2, a1 = a0 + PI / 2, u0 = cos(a0) * h, v0 = sin(a0) * h, u1 = cos(a1) * h, v1 = sin(a1) * h;
                        bar(m, cx + ax * u0 + bx * v0, cy + ay * u0 + by * v0, cz + az * u0 + bz * v0, cx + ax * u1 + bx * v1, cy + ay * u1 + by * v1, cz + az * u1 + bz * v1, 0.09f, DEEP, 0xFFFF4038, on); }
                }
                float shot = ease((t - 1) / 2f), thin = 1 - smooth((t - 10) / 9f), d0 = 1.5f, d1 = d0 + (l - d0) * shot;
                if (shot > 0) beam(m, ex + dx * d0, ey + dy * d0, ez + dz * d0, ex + dx * d1, ey + dy * d1, ez + dz * d1, 0.32f * thin, 0.14f * thin, PALE, RED, t, thin * gone);
                for (int i = 0; i < 3; i++) m.wave(ex + dx * 1.8f, ey + dy * 1.8f, ez + dz * 1.8f, dx, dy, dz, 1.4f + i * 0.55f, clamp((t - 1 - i * 1.5f) / 8f), RED);
                vein(m, 0.4f, -0.1f, 0.6f, ex - 0.7f, ey, ez - 0.3f, 0.8f, 0.25f, 0.04f, 0.11f * on, 5, t, 0.3f * on);   // the thread he watches through
            }
            case ROVING -> {   // an open grimoire at his side; four small eyes with whipping nerves slip out and wander to the prey
                float show = span(t, 0, 2, 9, 15);
                PaintFigure.rest(); float flap = 0.28f + 0.09f * sin(t * 1.3f);
                PaintFigure.bend(1, 0, 0, flap); PaintFigure.bend(2, 0, 0, -flap);
                BOOK.draw(m, 2.1f, -0.55f, -1.9f, 0.11f, -0.5f, -0.5f, -99, 99, 0.1f, alpha(0xFFFFFFFF, show));
                for (int i = 0; i < 4; i++) {
                    float k = clamp((t - 1 - i * 1.4f) / (dur - 7)), side = i < 2 ? -1 : 1, high = i % 2 == 0 ? 1.7f : 0.2f;
                    if (t < 1 + i * 1.4f) continue;
                    float x = roveX(k, len), y = roveY(k, i), z = roveZ(k, i), k2 = k + 0.04f;
                    eye(m, MID, x, y, z, 0.8f * p * 1.5f * smooth(k * 8 + 0.3f), roveX(k2, len) - x, roveY(k2, i) - y, roveZ(k2, i) - z, t * 1.4f, i * 2.3f, gone);
                    int n = m.some(9, 5);
                    for (int q = 0; q < n; q++) { float j = Math.max(0, k - 0.32f * (1 - q / (n - 1f)) - 0.02f); X[q] = roveX(j, len); Y[q] = roveY(j, i); Z[q] = roveZ(j, i); W[q] = (0.02f + 0.15f * q / (n - 1f)) * gone; }
                    stem(m, n, 4, VD, VL, VG, 0.35f * gone, t);
                }
                m.wave(2.1f, -0.3f, -1.9f, 1, 0.2f, 0.2f, 1.6f, clamp(t / 10f), RED);
            }
            case PETRIFY -> {   // an unblinking eye at his shoulder; a grey cone of gaze, and stone breaking out of the ground along it
                float on = span(t, 0, 2.5f, dur - 4, dur), ex = 2.2f, ey = 1.3f, ez = 2.7f, dx = len - ex, dy = -ey, dz = -ez, l = len(dx, dy, dz); dx /= l; dy /= l; dz /= l;
                lidded(m, ex, ey, ez, 0.95f * ease(t / 3f), dx, dy, dz, ease(t / 2.5f) * 1.2f, t * 0.2f, gone);
                float reach = ease((t - 2) / 5f), end = 1 + (l - 1) * reach;
                if (reach > 0) {
                    for (int i = 0; i <= 8; i++) { float f = i / 8f; m.ring(f * (end - 1), 0.3f + 1.4f * f, alpha(0xFFB4B0A8, on * (0.5f - 0.3f * f))); }
                    m.turned(SOFT, false, ex + dx, ey + dy, ez + dz, dx, dy, dz, 14, 0, 0, 0.5f, 0.5f, 0, EVEN);
                    beam(m, ex + dx, ey + dy, ez + dz, ex + dx * end, ey + dy * end, ez + dz * end, 0.18f, 0.42f, 0xFFFFF6C8, 0xFF8A8478, t, on);
                    for (int i = 1; i <= 3; i++) m.wave(ex + dx * end * i / 3.5f, ey + dy * end * i / 3.5f, ez + dz * end * i / 3.5f, dx, dy, dz, 0.6f + 0.45f * i, clamp((t - 2 - i) / 9f), 0xFFC8C4B0);
                }
                for (int i = 0, n = m.some(10, 6); i < n; i++) {
                    float x = 2.5f + i * (len - 3) / n, born = 2 + i * 7f / n, up = ease((t - born) / 2.5f) * (1 - smooth((t - (dur - 4)) / 4f));
                    if (up <= 0) continue;
                    float side = (i % 2 == 0 ? 1 : -1) * (0.5f + 0.7f * rnd(i, 9) + 0.04f * i), h = (0.55f + 0.7f * rnd(i, 4)) * (0.7f + i / (float) n);
                    tooth(m, x, -1.35f, side, 0.05f, side * 0.12f, h * 1.3f * up, i, 1);
                    PaintFigure.rest(); STONE.draw(m, x + 0.3f, -1.3f + 0.15f * up, side * 1.15f, 0.07f * up * (1 + i * 0.03f), i * 2.2f, rnd(i, 2), -99, 99, 0.1f, 0xFFFFFFFF);
                }
            }
            case SCAN -> {   // a reading ray to each foe, a square of red marks that locks round it, a tiny eye above
                float on = span(t, 0, 1.5f, dur - 4, dur), k = ease(t / (dur * 0.45f));
                beam(m, 0.8f, 0, 0, mix(0.8f, len, k), 0, 0, 0.06f, 0.1f, 0xFFFFC8B0, RED, t, on);
                float h = mix(3.6f, 2.3f, ease((t - 3) / 6f)) * on * clamp(k * 2), x = mix(1, len, k), a = t * 0.16f + PI / 4;
                for (int q = 0; q < 4; q++) { float a0 = a + q * PI / 2, a1 = a0 + PI / 2;
                    bar(m, x, sin(a0) * h, cos(a0) * h, x, mix(sin(a0), sin(a1), 0.32f) * h, mix(cos(a0), cos(a1), 0.36f) * h, 0.2f, DEEP, 0xFFFF5048, on);
                    bar(m, x, sin(a0) * h, cos(a0) * h, x, mix(sin(a0), sin(a0 - PI / 2), 0.32f) * h, mix(cos(a0), cos(a0 - PI / 2), 0.36f) * h, 0.2f, DEEP, 0xFFFF5048, on); }
                eye(m, MID, x, 3.0f, 0, 1.0f * on * clamp(k * 2), -1, -0.45f, 0, t, len, on);
                m.wave(x, 0, 0, 1, 0, 0, 1.6f, clamp((t - 6) / 9f), RED);
            }
            case SWAP -> {   // two eyes cross, spiralling round one another: one white-veined goes, one red-veined comes
                float k = smooth(t / (dur - 3)), r = 1.8f;
                for (int e = 0; e < 2; e++) {
                    float f = e == 0 ? k : 1 - k, x = mix(0.9f, len - 0.5f, f), a = f * 9 + e * PI, rr = r * (0.35f + 0.65f * sin(PI * clamp(f * 0.9f + 0.05f))), y = sin(a) * rr, z = cos(a) * rr;
                    float way = e == 0 ? 1 : -1;
                    eye(m, BIG, x, y, z, 0.9f * smooth(t / 2f), way, 0.1f, 0, t * 1.5f, e * 4, gone);
                    int n = m.some(20, 9);
                    for (int i = 0; i < n; i++) {
                        float g = clamp(f - way * 0.55f * k * (1 - i / (n - 1f))), gx = mix(0.9f, len - 0.5f, g), ga = g * 9 + e * PI, gr = r * (0.35f + 0.65f * sin(PI * clamp(g * 0.9f + 0.05f)));
                        X[i] = gx; Y[i] = sin(ga) * gr; Z[i] = cos(ga) * gr; W[i] = (0.04f + 0.26f * i / (n - 1f)) * gone;
                    }
                    if (t > 1) stem(m, n, 5, e == 0 ? 0xFF8A6A74 : VD, e == 0 ? 0xFFFFF0E4 : VL, e == 0 ? 0xFFFFD0C8 : VG, 0.4f * gone, t);
                }
                m.wave(1.2f, 0, 0, 1, 0, 0, 2.3f, clamp(t / 9f), PALE);
            }
            case GUARD -> {   // the eye's answer to a shot: a spike of gaze, and two lids that snap shut on it
                float k = ease(t / 3f), x = mix(0.9f, len, k), on = gone;
                if (len > 1) beam(m, 0.9f, 0, 0, x, 0, 0, 0.16f, 0.03f, PALE, RED, t, on);
                float bite = 1 - ease((t - 2) / 4f);
                lidArc(m, x, 0, 0, 0, 1, 0.75f, 0.15f + 0.7f * bite, 0.13f * on, FD, FL, t, 5);
                lidArc(m, x, 0, 0, 0, 1, 0.75f, -0.15f - 0.7f * bite, 0.13f * on, FD, FL, t, 5);
            }
            case SCOUT -> {   // three eyes are lobbed high to the spot, leaving a trail of crumbs
                for (int i = 0; i < 3; i++) {
                    float k = clamp((t - i * 1.6f) / (dur - 6)), side = i - 1;
                    if (t < i * 1.6f) continue;
                    float x = mix(1.2f, len + side * 1.2f, k), y = 0.2f + (3.0f - i * 0.45f) * sin(PI * k) + 1.6f * k, z = side * (0.9f + 1.6f * smooth(k * 2)) + 0.3f * (i == 1 ? 1 : 0);
                    eye(m, MID, x, y, z, 0.85f * smooth(k * 7 + 0.3f), 1, 0.9f * (0.5f - k), side * 0.2f, t, i * 3, gone);
                    for (int q = 1, n = m.some(9, 4); q <= n; q++) {
                        float j = k - q * 0.065f; if (j <= 0) break;
                        stone(m, mix(1.2f, len + side * 1.2f, j), 0.2f + (3.0f - i * 0.45f) * sin(PI * j) + 1.6f * j, side * (0.9f + 1.6f * smooth(j * 2)) + 0.3f * (i == 1 ? 1 : 0), 0.2f * (1 - q / (n + 2f)) * gone, q + t * 0.2f, q * 2, 0xFF8A5A10, 0xFFFFD870);
                    }
                }
            }
            case JAM -> {   // static from the great eye: a broken jagged line and a cross slapped over the foe
                float on = span(t, 0, 1, dur - 3, dur);
                arc(m, 0.3f, 0, 0, len, 0, 0, 12, 0.6f, 0.09f, (int) (t / 2) + (int) (len * 7), ease(t / 3f), on, DEEP, RED, PALE);
                float h = 1.6f * ease((t - 2) / 3f);
                bar(m, len - 0.5f, h, h, len - 0.5f, -h, -h, 0.24f, VD, 0xFFFF3830, on);
                bar(m, len - 0.5f, h, -h, len - 0.5f, -h, h, 0.24f, VD, 0xFFFF3830, on);
                for (int i = 0, n = m.some(8, 4); i < n; i++) { float f = frac(rnd(i, 3) + t * 0.13f); stone(m, len + (rnd(i, 5) - 0.5f) * 1.4f, (f - 0.5f) * 2.4f, (rnd(i, 8) - 0.5f) * 1.8f, 0.09f * on, 0, 0, 0xFF1A040A, 0xFF8A1420); }
            }
            case EVIL -> {   // the prey is read from three sides: three eyes close in round it and their lines meet in it
                float on = span(t, 0, 1.5f, dur - 3, dur), h = mix(3.4f, 2.5f, ease(t / 4f));
                beam(m, 0.8f, 0, 0, len, 0, 0, 0.02f, 0.02f, 0xFFFFC8B0, DEEP, t, on * 0.8f);
                for (int i = 0; i < 3; i++) {
                    float a = -PI / 2 + i * 2 * PI / 3 + t * 0.07f, y = -sin(a) * h, z = cos(a) * h, x = len - 0.8f;
                    eye(m, MID, x, y, z, 0.65f * ease(t / 2.5f), len - x, -y, -z, t, i * 2, gone);
                    float k = ease((t - 2) / 2.5f);
                    if (k > 0) beam(m, x + 0.2f, y * 0.8f, z * 0.8f, mix(x, len, k), y * 0.8f * (1 - k), z * 0.8f * (1 - k), 0.075f, 0.02f, PALE, RED, t, on);
                    bar(m, x, y, z, x, -sin(a + 2 * PI / 3) * h, cos(a + 2 * PI / 3) * h, 0.035f, DEEP, VL, on);
                }
            }
            case SWARM -> {   // one tiny eye darts out of the cloud, zigzagging, its tail lashing
                float k = clamp(t / (dur - 3)), x = mix(0, len, k * k * 0.6f + k * 0.4f), y = 0.55f * sin(k * 10) * (1 - k), z = 0.7f * sin(k * 7 + 1) * (1 - k);
                eye(m, TINY, x, y, z, 0.6f, 1, 0.3f * cos(k * 10) * (1 - k), 0.35f * cos(k * 7 + 1) * (1 - k), t * 2.2f, len, gone);
                int n = 8;
                for (int i = 0; i < n; i++) { float j = clamp(k - 0.05f * (n - 1 - i)); X[i] = mix(0, len, j * j * 0.6f + j * 0.4f) - 0.4f; Y[i] = 0.55f * sin(j * 10) * (1 - j); Z[i] = 0.7f * sin(j * 7 + 1) * (1 - j); W[i] = (0.02f + 0.15f * i / (n - 1f)) * gone; }
                if (t > 1) stem(m, n, 4, VD, VL, VG, 0.5f, t);
            }
            case VOLLEY -> {   // a salvo: three eyeballs in a triangle punch out of a wheel of veins, straight and hard
                float k = clamp((t - 2) / (dur - 3)), wind = ease(t / 2f), spin = span(t, 0, 1.5f, 6, 10);
                hoop(m, 2.2f, 0.1f, 0, 1, 0, 0, 1.7f * ease(t / 3f), 0.11f * spin, 0.09f * spin, t * 0.3f, 24, FD, FL, spin);
                for (int i = 0; i < 9; i++) { float a = i * 2 * PI / 9 + t * 0.12f; vein(m, 2.2f, 0.1f + sin(a) * 0.5f, cos(a) * 0.5f, 2.2f, 0.1f + sin(a) * 2.1f * ease(t / 3f), cos(a) * 2.1f * ease(t / 3f), 0, 0.18f, 0.09f * spin, 0.02f * spin, i, t, 0); }
                for (int i = 0; i < 3; i++) {
                    float a = PI / 2 + i * 2 * PI / 3, x = mix(2.3f, len, k), rr = mix(1.9f, 0.6f, smooth(k)), y = sin(a) * rr + 0.15f * (1 - k), z = cos(a) * rr;
                    eye(m, BIG, x, y, z, 0.75f * wind * p * 1.6f, 1, 0, 0, t * 2, i * 2, gone);
                    float tail = Math.min(6, x - 2.3f);
                    if (tail > 0.3f) { m.streak(STREAK, false, x - tail, y, z, tail - 0.3f, 0, 0, 0.5f, 0, alpha(VL, 0.95f * gone)); m.streak(STREAK, true, x - tail * 0.7f, y, z, tail * 0.7f - 0.4f, 0, 0, 0.13f, 0, alpha(PALE, gone)); }
                }
            }
            case OPTIC -> {   // five eyes line up in an arch over the shoulders and pour their gaze into one beam
                float on = span(t, 0, 1.5f, dur - 5, dur), line = ease(t / 3f), fx = 4.6f, shot = ease((t - 2) / 3f);
                for (int i = -2; i <= 2; i++) {
                    float x = 2.0f, z = i * 1.25f * line, y = 1.75f - 0.3f * i * i * line;
                    eye(m, i == 0 ? BIG : MID, x, y, z, (i == 0 ? 0.6f : 0.48f) * ease((t - Math.abs(i) * 0.4f) / 2f), fx - x, -y, -z, t * 0.7f, i * 2 + 5, gone);
                    if (shot > 0) beam(m, x + 0.4f, y - 0.1f, z, mix(x, fx, shot), mix(y, 0, shot), z * (1 - shot), 0.075f, 0.11f, PALE, RED, t, on);
                }
                if (shot > 0) {
                    float end = mix(fx, len, ease((t - 3) / 3f)), w = 0.52f * on;
                    beam(m, fx, 0, 0, end, 0, 0, w * 0.75f, w, PALE, RED, t, on);
                    m.light(fx, 0, 0, 1.2f * on, RED, on);
                    for (int i = 0, n = m.some(6, 3); i < n; i++) { float f = frac(t * 0.09f + i / (float) n), x = mix(fx, end, f); hoop(m, x, 0, 0, 1, 0, 0, 0.75f + 0.45f * sin(PI * f), 0.07f * on, 0.06f, t * 0.3f + i, 18, DEEP, 0xFFFF6050, on); }
                    hoop(m, fx, 0, 0, 1, 0, 0, 1.4f * ease((t - 2) / 4f), 0.12f * on, 0.1f, -t * 0.2f, 24, FD, FL, on);
                    m.light(end, 0, 0, 2.2f * on * ease((t - 5) / 2f), PALE, on);
                    sparks(m, end, 0, 0, 2.6f, clamp((t - 5) / 10f), 16, 4, PALE, RED);
                }
            }
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ zone
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        float on = span(t, 0, 5, dur - 8, dur), gone = 1 - smooth((t - (dur - 7)) / 7f);
        switch (spell) {
            case SCAN -> {   // eyes shoot out over the field in two rings and string a red net between them; a ring of light reads the ground
                float out = ease(t / 11f);
                for (int ring = 0; ring < 2; ring++) {
                    int n = ring == 0 ? 6 : 11; float rr = r * (ring == 0 ? 0.42f : 0.88f) * out, y = ring == 0 ? 2.6f : 3.4f;
                    for (int i = 0; i < n; i++) {
                        float a = i * 2 * PI / n + ring * 0.25f, x = cos(a) * rr, z = sin(a) * rr, bob = 0.2f * sin(t * 0.3f + i);
                        eye(m, MID, x, y + bob, z, ring == 0 ? 0.85f : 1.25f, x, -0.3f * rr, z, t, i + ring * 9, gone);
                        float a2 = a + 2 * PI / n, x2 = cos(a2) * rr, z2 = sin(a2) * rr;
                        net(m, x, y + bob, z, x2, y + 0.2f * sin(t * 0.3f + i + 1), z2, 0.11f * on, on);
                        if (ring == 0) net(m, 0, 0.1f, 0, x, y + bob - 0.3f, z, 0.06f * on, on * 0.8f);
                        else net(m, cos(a) * r * 0.42f * out, 2.6f, sin(a) * r * 0.42f * out, x, y + bob, z, 0.08f * on, on * 0.8f);
                        bar(m, x, 0.06f, z, x, y - 1.2f, z, 0.05f, DEEP, VL, on * 0.7f);
                    }
                }
                for (int i = 0; i < 3; i++) { float e = clamp((t - i * 6) / 17f); if (e > 0 && e < 1) { hoop(m, 0, 0.25f, 0, 0, 1, 0, r * ease(e), 0.16f * (1 - e * 0.5f), 0.12f, 0, 48, DEEP, 0xFFFF5048, 1 - e * e); m.wave(0, 0.3f, 0, 0, 1, 0, r, e, alpha(RED, 0.4f)); } }
            }
            case GUARD -> {   // six lidded eyes wheel round him, blinking, joined by a taut red ring
                float up = ease(t / 9f), rr = r * 0.76f;
                for (int i = 0; i < 5; i++) {
                    float a = i * 2 * PI / 5 + t * 0.085f, x = cos(a) * rr * up, z = sin(a) * rr * up, y = 0.8f * up + 0.25f * sin(t * 0.16f + i * 2), blink = frac(t * 0.022f + i * 0.37f), open = blink < 0.09f ? Math.abs(blink - 0.045f) / 0.045f : 1;
                    lidded(m, x, y, z, 0.52f, cos(a), 0, sin(a), open * up, t + i * 9, gone);
                    float a2 = a + 2 * PI / 5;
                    for (int q = 0; q <= 6; q++) { float f = q / 6f, g = mix(a, a2, mix(0.14f, 0.86f, f)); X[q] = cos(g) * rr * up; Z[q] = sin(g) * rr * up; Y[q] = y - 0.55f * sin(PI * f); W[q] = 0.075f * on; }
                    stem(m, 7, 4, VD, VL, VG, 0.6f * on, t);
                }
                hoop(m, 0, 0.08f, 0, 0, 1, 0, r * ease(t / 8f), 0.12f * on, 0.05f, -t * 0.03f, 40, DEEP, 0xFFE83038, on);
                m.wave(0, 1.0f, 0, 0, 1, 0, r, frac(t / 20f), alpha(RED, 0.7f * on));
            }
            case SCOUT -> {   // eyes left hanging in the air, each sweeping the ground with a cone of sight
                for (int i = 0; i < 7; i++) {
                    float a = i * 2 * PI / 6 + 0.4f, far = i == 6 ? 0 : r * 0.62f, hi = (i == 6 ? 5.6f : 3.6f + 0.8f * (i % 2)) * ease((t - i) / 8f);
                    float x = cos(a) * far, z = sin(a) * far, y = hi + 0.25f * sin(t * 0.11f + i * 2), wa = t * 0.045f * (i % 2 == 0 ? 1 : -1) + i * 1.9f, gx = x + cos(wa) * 2.4f, gz = z + sin(wa) * 2.4f;
                    eye(m, i == 6 ? BIG : MID, x, y, z, i == 6 ? 1.9f : 1.25f, gx - x, -y * 0.8f, gz - z, t * 0.5f, i * 3, gone);
                    float l = len(gx - x, y, gz - z);
                    for (int q = 0; q <= 3; q++) { float f = q / 3f; m.ring(f * (l - 0.6f), 0.2f + 2.2f * f, alpha(0xFFFFC030, on * (0.6f - 0.35f * f))); }
                    m.turned(SOFT, false, x, y - 0.4f, z, gx - x, -y, gz - z, 10, 0, 0, 0.5f, 0.5f, 0, EVEN);
                    hoop(m, gx, 0.07f, gz, 0, 1, 0, 2.3f * ease((t - i) / 8f), 0.16f * on, 0.03f, t * 0.05f, 16, 0xFF8A5A10, 0xFFFFD870, on);
                }
                for (int i = 0, n = m.some(36, 18); i < n; i++) { float a = i * 2 * PI / n + t * 0.006f, c = cos(a) * r, s = sin(a) * r; bar(m, c, 0.08f, s, cos(a + 1.3f * PI / n) * r, 0.08f, sin(a + 1.3f * PI / n) * r, 0.1f * on, 0xFF8A2A10, 0xFFFFB040, on); }
            }
            case JAM -> {   // the great eye opens over the circle and stares down; eyes on stalks ring it, veins crawl over the ground
                float open = ease((t - 2) / 10f) * (1 - smooth((t - (dur - 14)) / 10f)), y = 3.5f + 0.15f * sin(t * 0.09f);
                float wx = 0.35f * sin(t * 0.05f), wz = 0.35f * cos(t * 0.037f);
                float lj = Math.max(0.1f, len(m.eye(0), 0, m.eye(2)));
                lidded(m, 0, y, 0, 1.75f * ease(t / 7f), m.eye(0) / lj + wx, -0.5f, m.eye(2) / lj + wz, open, t, gone);
                for (int q = 0; q <= 5; q++) { float f = q / 5f; m.ring(f * (y - 0.6f), 1.0f + (r * 0.92f - 1.0f) * f, alpha(0xFFC01824, open * (0.36f - 0.26f * f))); }
                m.turned(STREAK, false, 0, y - 0.6f, 0, 0, -1, 0, 20, 8, 1.5f, -t * 0.06f, t * 0.004f, 0.2f, EVEN);
                for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * 2 * PI / n + 0.2f; vein(m, cos(a) * r * 0.2f, 0.07f, sin(a) * r * 0.2f, cos(a + 0.18f) * r, 0.07f, sin(a + 0.18f) * r, 0.05f, 0.35f, 0.2f * on * ease(t / 8f), 0.04f, i, 0, 0); }
                hoop(m, 0, 0.1f, 0, 0, 1, 0, r * ease(t / 7f), 0.2f * on, 0.09f, t * 0.02f, 44, DEEP, 0xFFFF3A38, on);
                hoop(m, 0, 0.1f, 0, 0, 1, 0, r * 0.44f * ease(t / 7f), 0.3f * on, 0.07f, -t * 0.03f, 28, VD, 0xFFD02A34, on);
                for (int i = 0; i < 8; i++) {
                    float a = i * PI / 4, up = ease((t - 3 - i * 0.6f) / 7f) * on, x = cos(a) * r, z = sin(a) * r, sway = 0.22f * sin(t * 0.13f + i * 2), hi = 1.9f * up;
                    vein(m, x, 0, z, x * 0.93f + sway, hi, z * 0.93f, 0, 0.14f, 0.17f * up, 0.09f * up, i + 3, t * 0.3f, 0);
                    eye(m, TINY, x * 0.93f + sway, hi + 0.2f, z * 0.93f, 0.4f * up, -x, 0.6f, -z, t, i, gone);
                }
                for (int i = 0, n = m.some(24, 10); i < n; i++) {   // the jamming: broken bits of static falling in the gaze
                    float f = frac(rnd(i, 4) + t * 0.035f), a = i * 2.4f, q = (0.8f + f * (r * 0.85f - 0.8f)) * rnd(i, 6);
                    float hi = y - 0.8f - f * (y - 0.9f);
                    bar(m, cos(a) * q, hi, sin(a) * q, cos(a) * q, hi - 0.35f, sin(a) * q, 0.06f * open, 0xFF2A0208, 0xFFE02830, open);
                }
            }
            case EVIL -> {   // the whole field under watch: a vast eye above, a flock of eyes spread out, every one tied to it
                float cy = 8.0f * ease(t / 14f), open = ease((t - 6) / 12f) * (1 - smooth((t - (dur - 8)) / 8f)), end = smooth((t - 178) / 8f);
                float le = Math.max(0.1f, len(m.eye(0), 0, m.eye(2)));
                lidded(m, 0, cy, 0, 3.0f * ease(t / 12f), m.eye(0) / le + 0.3f * sin(t * 0.03f), -0.4f, m.eye(2) / le, open, t * 0.6f, gone);
                for (int i = 0, n = m.some(12, 7); i < n; i++) {
                    float a = i * 2.39996f, q = r * (0.3f + 0.65f * (i + 0.5f) / n), born = 3 + i * 1.3f, up = ease((t - born) / 9f), x = cos(a) * q * up, z = sin(a) * q * up, y = (3.2f + 2.4f * rnd(i, 3)) * up + 0.3f * sin(t * 0.09f + i);
                    if (up <= 0) continue;
                    float wa = t * 0.035f + i * 2.7f, lx = mix(cos(wa), -x / q, end), lz = mix(sin(wa), -z / q, end);
                    eye(m, MID, x, y, z, 1.25f, lx, -0.35f * (1 - end), lz, t * 0.6f, i, gone);
                    net(m, x, y, z, 0, cy, 0, 0.09f * on, on * (0.55f + 0.45f * clamp(1 - frac(t / 20f) * 3) + 0.4f * end));
                    bar(m, x, 0.06f, z, x, y - 1.3f, z, 0.05f * on, DEEP, VL, on * 0.8f);
                }
                hoop(m, 0, 0.12f, 0, 0, 1, 0, r * ease(t / 14f), 0.28f * on, 0.12f, t * 0.008f, 56, DEEP, 0xFFFF3A38, on);
                hoop(m, 0, 0.1f, 0, 0, 1, 0, r * 0.3f * ease(t / 10f), 0.2f * on, 0.06f, -t * 0.015f, 32, VD, 0xFFD02A34, on);
                if (t > 18 && t < 200) { float e = frac(t / 20f); hoop(m, 0, 0.3f, 0, 0, 1, 0, r * ease(e), 0.2f * (1 - e), 0.1f, 0, 48, DEEP, 0xFFFF6050, (1 - e) * on); }
                if (end > 0) { beam(m, 0, cy - 2.4f, 0, 0, 0.1f, 0, 1.0f, 1.6f, PALE, RED, t, span(t, 180, 186, dur - 12, dur - 3)); m.wave(0, 0.3f, 0, 0, 1, 0, r, clamp((t - 180) / 22f), PALE); }
            }
            case SWARM -> {   // a cloud of tiny tadpole eyes about him: low and wide, a few high ones far out, the middle left open
                for (int i = 0, n = m.some(32, 16); i < n; i++) {
                    float way = i % 3 == 0 ? -1 : 1, sp = way * (0.09f + 0.08f * rnd(i, 1)), born = ease((t - i * 0.3f) / 10f);
                    boolean high = i % 6 == 0;
                    float q = (high ? 4.4f + 0.8f * rnd(i, 2) : 2.8f + 2.2f * rnd(i, 2)) * born, a = i * 2.39996f + t * sp;
                    float wob = 0.4f * sin(t * 0.23f + i * 1.7f), y = (high ? 2.3f + 0.7f * rnd(i, 3) : 0.1f + 1.1f * rnd(i, 3)) * born + 0.3f * sin(t * 0.17f + i * 2.3f) + 0.15f, x = cos(a) * (q + wob), z = sin(a) * (q + wob);
                    float vx = -sin(a) * way, vz = cos(a) * way, vy = 0.3f * cos(t * 0.17f + i * 2.3f);
                    eye(m, TINY, x, y, z, 0.21f + 0.1f * rnd(i, 5), vx + 0.4f * cos(a) * sin(t * 0.3f + i), vy, vz + 0.4f * sin(a) * sin(t * 0.3f + i), t * 1.6f, i, gone);
                    float v = near(m, x, y, z, 0.3f);
                    if (i % 4 == 1) m.streak(STREAK, false, x - vx * 1.3f, y - vy * 0.6f, z - vz * 1.3f, vx * 1.2f, vy * 0.55f, vz * 1.2f, 0.12f, 0, alpha(VL, 0.7f * on * v));
                }
                m.wave(0, 0.4f, 0, 0, 1, 0, 6, clamp(t / 12f), RED);
                hoop(m, 0, 0.06f, 0, 0, 1, 0, 2.2f * ease(t / 8f), 0.08f * on, 0.03f, t * 0.06f, 28, VD, VL, on * 0.8f);
            }
            case STORM -> {   // eyes caught in a low red whirlwind that circles him, the middle and the view above left clear
                float up = ease(t / 10f);
                for (int i = 0; i < 10; i++) {
                    float f = (i + 0.5f) / 10f, a = i * 2.39996f + t * (0.2f - 0.05f * f), q = (mix(4.4f, r, rnd(i, 8))) * up, y = 0.4f + 2.0f * f * up + 0.25f * sin(t * 0.2f + i);
                    float x = cos(a) * q, z = sin(a) * q;
                    eye(m, MID, x, y, z, 0.46f + 0.07f * (i % 3), -sin(a) + 0.5f * cos(a), 0.05f, cos(a) + 0.5f * sin(a), t * 1.3f, i, gone);
                }
                for (int k = 0; k < 4; k++) {                                               // the wind of it: narrow red bands that climb and spin
                    int n = m.some(16, 8); float f = k / 4f, q = mix(3.8f, r * 1.02f, f) * up, a0 = t * (0.27f - 0.06f * f) + k * 2.2f;
                    for (int i = 0; i < n; i++) { float g = i / (n - 1f), a = a0 + g * 2.4f; float hy = 0.15f + 1.7f * f + 0.5f * g, v = near(m, cos(a) * q, hy, sin(a) * q, 0.3f); m.point(cos(a) * q, hy, sin(a) * q, (0.04f + 0.32f * sin(PI * g)) * on * v, alpha(k % 2 == 0 ? 0xFFB01426 : 0xFF4A0614, (0.25f + 0.75f * g) * on * v)); }
                    m.ribbon(RIBBON, false, 1.5f, -t * 0.08f);
                    for (int i = 0; i < n; i++) { float g = i / (n - 1f), a = a0 + g * 2.4f + 0.1f; float hy = 0.22f + 1.7f * f + 0.5f * g, v = near(m, cos(a) * q, hy, sin(a) * q, 0.3f); m.point(cos(a) * q, hy, sin(a) * q, 0.06f * sin(PI * g) * on * v, alpha(PALE, g * on * v)); }
                    m.ribbon(RIBBON, true, 1, -t * 0.1f);
                }
                hoop(m, 0, 0.08f, 0, 0, 1, 0, r * up, 0.14f * on, 0.06f, t * 0.09f, 44, DEEP, 0xFFFF3A38, on);
                for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = i * 2 * PI / n + t * 0.11f; thorn(m, cos(a) * r, 0.1f, sin(a) * r, -sin(a) * 0.9f * on, 0.55f * on, cos(a) * 0.9f * on, 0.18f * on, VD, VL); }
            }
            default -> { return false; }
        }
        return true;
    }
    /** A thin strand of the eye-net: a sagging red band, two faces. */
    private static void net(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float half, float left) {
        if (left < 0.04f) return;
        m.point(x0, y0, z0, half, alpha(0xFFE0202C, left)); m.point((x0 + x1) / 2, (y0 + y1) / 2 - 0.35f, (z0 + z1) / 2, half * 0.7f, alpha(0xFF9A0A1A, left)); m.point(x1, y1, z1, half, alpha(0xFFE0202C, left));
        m.ribbon(RIBBON, false, 2, 0);
    }

    // ------------------------------------------------------------------ burst
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        float gone = 1 - smooth((t - (dur - 5)) / 5f), e = t / dur;
        switch (spell) {
            case STRIKE -> {   // the eye slams home and bursts into a star of veins that claws out three blocks
                float reach = 3.2f * p * ease(t / 5f);
                eye(m, BIG, 0, 0.25f, 0, (0.9f + 0.45f * sin(PI * clamp(t / 6f))) * p * (1 - smooth((t - 9) / 5f)), m.eye(0), m.eye(1), m.eye(2), t, 1, 1 - smooth((t - 9) / 5f));
                for (int i = 0, n = m.some(11, 6); i < n; i++) {
                    float ux = way(i, n, 0), uy = Math.abs(way(i, n, 1)) * 0.75f - 0.1f, uz = way(i, n, 2), k = 0.75f + 0.45f * rnd(i, 2);
                    vein(m, 0, 0, 0, ux * reach * k, uy * reach * k, uz * reach * k, 0.35f, 0.45f * p, 0.3f * p * gone, 0.03f, i, t * 0.3f, 0.5f * gone);
                    stone(m, ux * reach * k, uy * reach * k, uz * reach * k, 0.12f * p * gone, i + t * 0.2f, t * 0.3f, DEEP, 0xFFFF4A40);
                }
                drops(m, 0, 0.3f, 0, 3.2f * p, clamp(e * 1.3f), 22, 0.19f * p, 3);
                m.wave(0, -0.9f, 0, 0, 1, 0, 3.6f * p, clamp(e * 1.5f), RED); m.wave(0, 0, 0, m.eye(0), m.eye(1) * 0.3f, m.eye(2), 2.6f * p, clamp(t / 9f), PALE);
                m.light(0, 0.2f, 0, 2.6f * p, RED, 1 - smooth(t / 8f));
            }
            case SNIPER -> {   // the shot lands: a gun sight closes on the prey and a red pin is driven through it
                m.facing(0, 0.1f, 0, SEEN);
                float k = ease(t / 5f), h = mix(4.2f, 1.9f, k) * p, w = 0.13f * p * gone, a = 0.8f * (1 - k);
                for (int ring = 0; ring < 2; ring++) {
                    float rr = h * (ring == 0 ? 1 : 0.55f);
                    for (int i = 0; i < 16; i++) { if (i % 4 == 3) continue; float a0 = a * (ring == 0 ? 1 : -1) + i * PI / 8, a1 = a0 + PI / 8;
                        sight(m, rr, a0, rr, a1, w * (ring == 0 ? 1.2f : 0.8f), gone); }
                }
                for (int q = 0; q < 4; q++) { float a0 = a + q * PI / 2; sight(m, h * 1.45f, a0, h * 0.3f, a0, w, gone); }
                float pin = ease((t - 2) / 3f), thin = 0.2f * p * (1 - smooth((t - 9) / 9f));
                if (thin > 0 && pin > 0) beam(m, 0, mix(5.0f, -0.9f, pin) * p + 1.2f, 0, 0, -0.9f, 0, 0.04f, thin, PALE, RED, t, 1);
                m.light(0, 0.1f, 0, 2.6f * p, PALE, span(t, 2, 4, 6, 11));
                sparks(m, 0, 0.1f, 0, 3.4f * p, clamp((t - 3) / 14f), 24, 7, PALE, RED);
                for (int q = 0; q < 4; q++) { float a0 = q * PI / 2 + PI / 4, a1 = a0 + PI / 2, rr = 3.6f * p * ease((t - 3) / 9f); bar(m, cos(a0) * rr, -0.9f, sin(a0) * rr, cos(a1) * rr, -0.9f, sin(a1) * rr, 0.14f * p * (1 - e), DEEP, 0xFFFF5048, 1); }
            }
            case ROVING -> {   // the little eye pops and its nerves lash round the legs, holding
                float up = ease(t / 8f);
                for (int i = 0, n = m.some(6, 4); i < n; i++) {
                    int k = 14;
                    for (int q = 0; q < k; q++) { float f = q / (k - 1f), a = i * 2 * PI / n + f * 3.4f * (i % 2 == 0 ? 1 : -1), rr = mix(2.4f, 0.6f, ease(f * 1.4f)) * p; X[q] = cos(a) * rr; Z[q] = sin(a) * rr; Y[q] = -0.95f + f * 2.3f * up * p; W[q] = mix(0.22f, 0.04f, f) * p * gone * smooth((up - f) * 4 + 0.6f); }
                    stem(m, k, 5, 0xFF5A1426, 0xFFF08088, VG, 0.25f * gone, t);
                    float a = i * 2 * PI / n; eye(m, TINY, cos(a) * 2.4f * p, -0.55f, sin(a) * 2.4f * p, 0.45f * p * up, -cos(a), 0.6f, -sin(a), t, i, gone);
                }
                drops(m, 0, 0.2f, 0, 2.0f * p, clamp(e * 1.6f), 14, 0.16f * p, 9);
                m.wave(0, -0.9f, 0, 0, 1, 0, 2.4f * p, clamp(e * 1.8f), RED);
            }
            case VOLLEY -> {   // an eyeball splats: a flat star of red against the air and fat drops thrown wide
                m.facing(0, 0, 0, SEEN);
                float spread = 2.5f * p * ease(t / 4f), fade = 1 - smooth((t - 9) / 8f);
                for (int i = 0, n = m.some(10, 6); i < n; i++) {
                    float a = i * 2 * PI / n + 0.3f, k = i % 2 == 0 ? 1.25f : 0.7f, u = cos(a) * spread * k, v = sin(a) * spread * k;
                    float x = SEEN[3] * u + SEEN[6] * v, y = SEEN[4] * u + SEEN[7] * v, z = SEEN[5] * u + SEEN[8] * v;
                    point3(m, 0, 0, 0, x * fade, y * fade, z * fade, 0.45f * p * fade, 0.55f, 0.35f, 0.35f, 4, a, DEEP, 0xFFFF4A40, 1);
                    stone(m, x * 1.25f, y * 1.25f - 2 * e * e, z * 1.25f, 0.17f * p * fade, i + t, i, DEEP, 0xFFFF6A5A);
                }
                eye(m, MID, 0, 0, 0, 0.75f * p * (1 - smooth((t - 3) / 5f)), m.eye(0), m.eye(1), m.eye(2), t, 2, 1 - smooth((t - 3) / 5f));
                drops(m, 0, 0, 0, 2.6f * p, clamp(e * 1.4f), 14, 0.15f * p, 15);
                m.light(0, 0, 0, 2.0f * p, RED, 1 - smooth(t / 7f));
            }
            case PETRIFY -> {   // stone climbs the prey block by block, a fence of stone teeth round it, the eye above keeps staring
                float fall = smooth((t - (dur - 7)) / 7f), s = Math.max(1, p) * 1.3f;
                for (int i = 0, n = m.some(16, 10); i < n; i++) {
                    float f = i / (float) n, a = i * 2.39996f, up = ease((t - f * 9) / 3f), rr = (0.72f - 0.2f * f) * s, y = (-0.85f + 1.9f * f) * s;
                    if (up <= 0) continue;
                    PaintFigure.rest();
                    STONE.draw(m, cos(a) * rr * (1 + fall), y - fall * fall * (y + 0.85f) - (1 - up) * 0.5f, sin(a) * rr * (1 + fall), 0.058f * s * up * (1 - fall * 0.6f), a, 0.3f * sin(i) + fall * i, -99, 99, 0.1f, alpha(0xFFFFFFFF, 1 - smooth(fall * 1.6f - 0.6f)));
                }
                float up = ease(t / 5f) * (1 - fall);
                for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * 2 * PI / n, h = (i % 2 == 0 ? 1.8f : 1.0f) * (0.85f + 0.3f * rnd(i, 3)) * s * up; tooth(m, cos(a) * 1.9f * s, -1, sin(a) * 1.9f * s, cos(a) * 0.42f, sin(a) * 0.42f, h, i, 1 - fall); }
                eye(m, BIG, 0, 2.3f * s, 0, 0.65f * s * ease((t - 4) / 5f), m.eye(0), -1.2f, m.eye(2), t * 0.1f, 4, gone);
                m.wave(0, -0.9f, 0, 0, 1, 0, 3.0f * s, clamp(t / 12f), 0xFFC8C4B0);
                for (int i = 0, n = m.some(10, 5); i < n; i++) { float a = i * 2.1f, f = clamp((t - i * 0.6f) / 14f); if (f > 0 && f < 1) m.sprite(SMOKE, false, cos(a) * (1 + f) * s, -0.8f + f * 0.6f, sin(a) * (1 + f) * s, (0.25f + 0.45f * f) * s, i, alpha(0xFF9C9890, 0.8f * (1 - f))); }
            }
            case SWAP -> {   // where each stood, an eye as tall as a man opens in the air, stares, and blinks shut
                float open = ease(t / 5f) * (1 - smooth((t - (dur - 6)) / 5f)), w = 2.4f * p * ease(t / 4f), th = 0.27f * p * (1 - smooth((t - (dur - 3)) / 3f));
                float ex = m.eye(0), ez = m.eye(2), l = Math.max(0.1f, len(ex, 0, ez)), sx = ez / l, sz = -ex / l;
                lidArc(m, 0, 0.25f, 0, sx, sz, w, 2.0f * p * open + 0.02f, th, FD, FL, t, 7);
                lidArc(m, 0, 0.25f, 0, sx, sz, w, -1.6f * p * open - 0.02f, th, FD, FL, t, 5);
                for (int i = 0; i < 3; i++) hoop(m, 0, 0.3f, 0, ex, m.eye(1), ez, (1.3f - 0.36f * i) * p * open, 0.13f * p, 0.04f, t * (i % 2 == 0 ? 0.3f : -0.3f), 20, DEEP, i == 1 ? PALE : RED, open);
                eye(m, MID, 0, 0.3f, 0, 0.6f * p * open, sin(t * 0.6f) * sx + ex / l, 0, sin(t * 0.6f) * sz + ez / l, t, 2, open);
                sparks(m, 0, 0.2f, 0, 2.4f * p, clamp(t / 14f), 14, 5, PALE, RED);
                m.wave(0, -0.9f, 0, 0, 1, 0, 2.6f * p, clamp(e * 1.4f), RED);
            }
            case SHARE -> {   // a lidded eye opens over the head and lets its sight down round the wearer; six little eyes share it
                float open = ease((t - 2) / 7f) * (1 - smooth((t - (dur - 8)) / 6f)), y = 2.25f * p, a0 = t * 0.11f;
                float ll = Math.max(0.1f, len(m.eye(0), 0, m.eye(2)));
                lidded(m, 0, y + 0.08f * sin(t * 0.2f), 0, 0.72f * p * ease(t / 6f), m.eye(0) / ll + 0.4f * sin(t * 0.16f), -0.1f, m.eye(2) / ll, open, t, gone);
                for (int q = 0; q <= 4; q++) { float f = q / 4f; m.ring(f * (y + 0.4f), 0.25f + 1.45f * p * f, alpha(0xFF9CF0C0, open * (0.34f - 0.24f * f))); }
                m.turned(STREAK, false, 0, y - 0.5f, 0, 0, -1, 0, 14, 5, 1, -t * 0.07f, 0, 0, EVEN);
                for (int i = 0; i < 6; i++) { float a = a0 + i * PI / 3, q = 1.7f * p * ease(t / 9f), x = cos(a) * q, z = sin(a) * q; eye(m, TINY, x, y - 0.55f + 0.12f * sin(t * 0.25f + i), z, 0.24f * p, x, 0, z, t, i, gone); net(m, 0, y, 0, x, y - 0.55f, z, 0.035f, open); }
                hoop(m, 0, -0.93f, 0, 0, 1, 0, 1.7f * p * ease(t / 8f), 0.09f * gone, 0.03f, -t * 0.06f, 28, DEEP, 0xFFFF6050, gone);
            }
            case GUARD -> {   // the shot is bitten apart: an eye blinks open on it, two great lids snap shut and four fangs close in
                float k = ease(t / 4f), g = p * 1.5f, ex = m.eye(0), ez = m.eye(2), l = Math.max(0.1f, len(ex, 0, ez)), sx = ez / l, sz = -ex / l, snap = ease((t - 3) / 4f);
                lidArc(m, 0, 0, 0, sx, sz, 1.9f * g * k, (1.6f - 1.45f * snap) * g, 0.24f * g * gone, FD, FL, t, 7);
                lidArc(m, 0, 0, 0, sx, sz, 1.9f * g * k, -(1.6f - 1.45f * snap) * g, 0.24f * g * gone, FD, FL, t, 5);
                eye(m, MID, 0, 0, 0, 0.8f * g * k * (1 - snap), ex, m.eye(1), ez, t, 2, 1 - snap);
                for (int i = 0; i < 4; i++) { float a = i * PI / 2 + PI / 4, c = cos(a), sn = sin(a), rr = mix(3.0f, 0.7f, k) * g; point3(m, c * rr * sx, sn * rr, c * rr * sz, -c * sx * g * 1.6f * gone, -sn * g * 1.6f * gone, -c * sz * g * 1.6f * gone, 0.46f * g * gone, 0.2f, 0.3f, 0.5f, 4, a, DEEP, 0xFFFF4A40, 1); }
                drops(m, 0, 0, 0, 2.4f * g, clamp((t - 3) / (dur - 3)), 14, 0.16f * g, 3);
                sparks(m, 0, 0, 0, 3.2f * g, e, 20, 3, PALE, RED); m.wave(0, 0, 0, ex, m.eye(1), ez, 2.6f * g, e, PALE);
                m.light(0, 0, 0, 1.6f * g, RED, 1 - e);
            }
            case EVIL -> {
                if (dur <= 18) {   // sniped from above: one red lance down through the prey, a square mark on the ground
                    float k = ease(t / 3f), th = (1 - smooth((t - 5) / (dur - 5))) * p;
                    beam(m, 0, 4.0f * p, 0, 0, mix(4.0f * p, -0.9f, k), 0, 0.16f * th, 0.4f * th, PALE, RED, t, 1 - smooth((t - 6) / (dur - 6)));
                    eye(m, MID, 0, 4.4f * p, 0, 0.75f * p * ease(t / 2f), m.eye(0) * 0.2f, -3, m.eye(2) * 0.2f, t * 2, 1, gone);
                    for (int q = 0; q < 4; q++) { float a0 = q * PI / 2 + t * 0.09f, a1 = a0 + PI / 2, rr = 1.5f * p * ease(t / 5f); bar(m, cos(a0) * rr, -0.9f, sin(a0) * rr, cos(a1) * rr, -0.9f, sin(a1) * rr, 0.11f * p * gone, DEEP, 0xFFFF5048, gone); }
                    drops(m, 0, -0.3f, 0, 2.2f * p, clamp((t - 2) / (dur - 2)), 12, 0.15f * p, 5);
                } else {   // the last pulse: claws of vein close over the prey's head and one eye sits on the knot
                    float up = ease(t / 7f), loose = smooth((t - (dur - 8)) / 8f), s = Math.min(1.5f, p * 0.7f);
                    for (int i = 0, n = m.some(6, 4); i < n; i++) {
                        float a = i * 2 * PI / n + 0.3f; int k = 12;
                        for (int q = 0; q < k; q++) { float f = q / (k - 1f) * up, rr = (1.75f * cos(f * 1.35f) + loose * f * 1.5f) * s, y = -1 + 3.0f * s * sin(f * 1.75f) * (1 - loose * 0.4f); X[q] = cos(a) * rr; Y[q] = y; Z[q] = sin(a) * rr; W[q] = mix(0.24f, 0.05f, q / (k - 1f)) * s * gone; }
                        stem(m, k, 5, VD, VL, VG, 0.4f * gone, t);
                        thorn(m, X[6], Y[6], Z[6], cos(a) * 0.6f * gone, 0.3f * gone, sin(a) * 0.6f * gone, 0.15f * gone, VD, VL);
                    }
                    lidded(m, 0, 2.55f * s, 0, 0.8f * s * ease((t - 5) / 5f), m.eye(0), -0.6f, m.eye(2), ease((t - 7) / 4f) * (1 - loose), t * 0.2f, gone);
                    m.wave(0, -0.9f, 0, 0, 1, 0, 3.4f * s, clamp(t / 12f), RED); m.light(0, 0.5f, 0, 2.6f * s, RED, 1 - smooth(t / 9f));
                }
            }
            case SWARM -> {   // a nip: three tiny eyes recoil from a red bite
                for (int i = 0; i < 3; i++) { float a = i * 2 * PI / 3 + t * 0.2f, q = (0.4f + 1.1f * ease(e)) * p, x = cos(a) * q, z = sin(a) * q; eye(m, TINY, x, 0.2f + 0.7f * e, z, 0.3f * p, -x, -0.3f, -z, t * 2, i, gone); }
                m.facing(0, 0, 0, SEEN);
                float h = 1.0f * p * ease(t / 3f), th = 0.11f * p * (1 - e);
                for (int i = -1; i <= 1; i++) { float o = i * 0.42f * p; bar(m, SEEN[3] * (o - h * 0.5f) + SEEN[6] * h, SEEN[4] * (o - h * 0.5f) + SEEN[7] * h, SEEN[5] * (o - h * 0.5f) + SEEN[8] * h, SEEN[3] * (o + h * 0.5f) - SEEN[6] * h, SEEN[4] * (o + h * 0.5f) - SEEN[7] * h, SEEN[5] * (o + h * 0.5f) - SEEN[8] * h, th, DEEP, 0xFFFF5048, 1); }
                drops(m, 0, 0, 0, 1.6f * p, e, 7, 0.12f * p, 21);
            }
            default -> { return false; }
        }
        return true;
    }
    private static final float[] SEEN = new float[10];
}
