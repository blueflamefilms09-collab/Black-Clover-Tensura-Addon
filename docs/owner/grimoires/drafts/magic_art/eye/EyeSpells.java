package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Eye Magic: great spectral irises, beams of a look, marks on the seen. Rose light, a gold slit pupil, plum shadow. */
final class EyeSpells extends MagicArt {
    private static final String[] PAGES = {"eye_strike", "piercing_glance", "seeker_eyes", "mark_of_sight", "blinding_flash", "evil_eye", "keen_sight", "iris_ward", "sight_step",
            "field_of_eyes", "reflect_iris", "all_seeing_eye", "hypnotic_gaze", "dazzle_sweep", "silencing_gaze", "watchful_circle"};
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure MIRROR = new PaintFigure("eye_mirror", KIT);

    private static final int PINK = 0xFFFF4A9A, HOT = 0xFFFF8CC4, PALE = 0xFFFFDCEC, GOLD = 0xFFFFC85A, BUTTER = 0xFFFFF0B8, PLUM = 0xFF3A1036, WINE = 0xFF78205A, INK = 0xFF12040E,
            PEARL = 0xFFFFF4FA, ROSEW = 0xFFE9B8D4, WHITE = 0xFFFFFFFF, INDIGO = 0xFF1C1248, LILAC = 0xFFBC94FF, VIOLET = 0xFF6A34C0, CRIM = 0xFFD0103C, BLOOD = 0xFF5A0420, NIGHT = 0xFF241050, TEAL = 0xFF46E8D0;

    @Override String[] pages() { return PAGES; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        float fade = 1 - smooth((t - dur + 4) / 4);
        switch (spell) {
            case 0 -> strike(m, t, dur, len, p, fade);
            case 1 -> glance(m, t, len, fade);
            case 2 -> seekers(m, t, dur, len, fade);
            case 3 -> brand(m, t, dur, len, fade);
            case 4 -> flash(m, t, dur, len, fade);
            case 5 -> evil(m, t, dur, len, fade);
            case 8 -> step(m, t, dur, len, fade);
            case 10 -> { if (dur >= 16) pane(m, t, dur, len, fade); else refract(m, t, len, fade); }
            case 12 -> hypnotic(m, t, dur, len);
            case 13 -> dazzle(m, t, dur, len, fade);
            case 14 -> silence(m, t, dur, len, fade);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        float fade = 1 - smooth((t - dur + 8) / 8);
        switch (spell) {
            case 7 -> ward(m, t, dur, r, fade);
            case 9 -> field(m, t, dur, r, fade);
            case 10 -> mirrors(m, t, dur, r, fade);
            case 11 -> country(m, t, dur, r, fade);
            case 15 -> watch(m, t, dur, r, fade);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        float fade = 1 - smooth((t - dur + 5) / 5);
        switch (spell) {
            case 0 -> pierced(m, t, dur, p, fade);
            case 1 -> revealed(m, t, dur, p, fade);
            case 2 -> blink(m, t, dur, p, fade);
            case 3 -> marked(m, t, dur, p, fade);
            case 5 -> cursed(m, t, dur, p, fade);
            case 6 -> keen(m, t, dur, p);
            case 7 -> snap(m, t, dur, p, fade);
            case 8 -> arrive(m, t, dur, p, fade);
            case 10 -> refrain(m, t, dur, p, fade);
            case 11 -> allSeeing(m, t, dur, p, fade);
            default -> { return false; }
        }
        return true;
    }

    // ================================================================== the eye itself
    private static final float[] B = new float[9], S = new float[10];
    private static float cx, cy, cz;
    private static boolean small;

    /** The plane an eye lies in: middle, its right (u) and its up (v); the layers are stacked toward whoever looks. */
    private static void plane(MagicMesh m, float x, float y, float z, float ux, float uy, float uz, float vx, float vy, float vz) {
        cx = x; cy = y; cz = z; B[0] = ux; B[1] = uy; B[2] = uz; B[3] = vx; B[4] = vy; B[5] = vz;
        float nx = uy * vz - uz * vy, ny = uz * vx - ux * vz, nz = ux * vy - uy * vx;
        float k = nx * (m.eye(0) - x) + ny * (m.eye(1) - y) + nz * (m.eye(2) - z) < 0 ? -1 : 1;
        B[6] = nx * k; B[7] = ny * k; B[8] = nz * k;
    }
    /** A plane that faces the viewer, rolled by {@code roll}. */
    private static void faced(MagicMesh m, float x, float y, float z, float roll) {
        m.facing(x, y, z, S); float c = cos(roll), s = sin(roll);
        plane(m, x, y, z, S[3] * c + S[6] * s, S[4] * c + S[7] * s, S[5] * c + S[8] * s, S[6] * c - S[3] * s, S[7] * c - S[4] * s, S[8] * c - S[5] * s);
    }
    private static void at(MagicMesh m, float u, float v, float layer, int col) {
        float l = layer * 0.014f, x = cx + B[0] * u + B[3] * v + B[6] * l, y = cy + B[1] * u + B[4] * v + B[7] * l, z = cz + B[2] * u + B[5] * v + B[8] * l;
        m.node(x, y, z, 0.31f + 0.17f * u, 0.47f + 0.19f * v, col);
    }
    /** A flat four-cornered piece in the plane. */
    private static void tri(MagicMesh m, float u0, float v0, float u1, float v1, float u2, float v2, float u3, float v3, float layer, int c0, int c1) {
        at(m, u0, v0, layer, c0); at(m, u1, v1, layer, c0); at(m, u3, v3, layer, c1); at(m, u2, v2, layer, c1); m.net(MOON, false, 2);
    }
    private static float curve(float s) { float k = Math.max(0, 1 - s * s); return k * (0.35f + 0.65f * k) + 0.0f; }
    private static float lidTop(float u, float hw, float hh, float open) { return hh * (1.45f * open - 0.45f) * curve(u / hw); }
    private static float lidLow(float u, float hw, float hh, float open) { return -hh * (0.45f * (1 - open) + 0.85f * open) * curve(u / hw); }

    private static final float[] RK = {0, 0.30f, 0.30f, 0.52f, 0.58f, 0.86f, 0.86f, 1.0f};

    /** An iris of radius {@code r} at (lu, lv), kept inside the lids when {@code hw} > 0: slit pupil, gold collar, rose fibres, a dark rim, a glint. */
    private static void iris(MagicMesh m, float lu, float lv, float r, float slit, float hw, float hh, float open, int colour, int rim, float fade, int n) {
        for (int i = 0; i <= n; i++) {
            float a = TAU * i / n, c = cos(a), s = sin(a);
            for (int q = 0; q < 8; q++) {
                float k = RK[q] * r, u = lu + c * k, v = lv + s * k;
                if (q > 0 && q < 3) { u = lu + c * r * 0.62f * slit; v = lv + s * r * 0.82f; }
                if (hw > 0) { u = Math.max(-hw, Math.min(hw, u)); v = Math.max(lidLow(u, hw, hh, open), Math.min(lidTop(u, hw, hh, open), v)); }
                int col = q < 2 ? INK : q < 4 ? blend(GOLD, BUTTER, q == 2 ? 0.8f : 0.1f) : q < 6 ? blend(colour, i % 2 == 0 ? WHITE : rim, q == 4 ? 0.3f : 0.14f) : rim;
                at(m, u, v, 2, alpha(col, fade));
            }
        }
        m.net(MOON, false, 8);
        if (r > 0.07f) {
            float u = lu - r * 0.34f, v = lv + r * 0.36f, g = r * 0.17f;
            if (hw > 0) v = Math.min(v, lidTop(u, hw, hh, open) - g);
            if (hw <= 0 || v - g > lidLow(u, hw, hh, open)) tri(m, u - g, v, u, v - g, u, v + g, u + g, v, 3, alpha(WHITE, fade), alpha(WHITE, fade));
        }
    }

    /** A lidded eye in the current plane, {@code 2 hw} wide: sclera, iris, two solid lids, lashes and swept corners. {@code open} 0 a closed line .. 1 wide. */
    private static void lids(MagicMesh m, float hw, float hh, float open, float lu, float lv, float ir, float slit, int colour, int rim, int lid, int edge, int white, int lashes, float fade) {
        if (fade < 0.04f || hw < 0.03f) return;
        int n = small ? 8 : hw > 0.9f ? 16 : hw > 0.45f ? 12 : 8;
        if (open > 0.04f) {
            for (int i = 0; i <= n; i++) {
                float s = -1 + 2f * i / n, u = s * hw, top = lidTop(u, hw, hh, open), low = lidLow(u, hw, hh, open);
                at(m, u, low, 0, alpha(blend(white, rim, 0.35f), fade)); at(m, u, low + (top - low) * 0.42f, 0, alpha(white, fade)); at(m, u, top, 0, alpha(blend(white, lid, 0.55f), fade));
            }
            m.net(MOON, false, 3);
            if (ir > 0) iris(m, lu, lv, ir, slit, hw, hh, open, colour, rim, fade, small ? 8 : hw > 0.9f ? 18 : hw > 0.45f ? 12 : 8);
        }
        float th = hw * 0.13f;
        for (int side = 0; side < 2; side++) {                                    // the lids, over the edge of everything
            for (int i = 0; i <= n; i++) {
                float s = -1 + 2f * i / n, u = s * hw * 1.02f, v = side == 0 ? lidTop(s * hw, hw, hh, open) : lidLow(s * hw, hw, hh, open), w = th * (side == 0 ? 0.35f + 0.65f * (1 - s * s) : 0.2f + 0.35f * (1 - s * s)) * (side == 0 ? 1 : -1);
                at(m, u, v - w * 0.1f, 4, alpha(edge, fade)); at(m, u, v + w * 0.3f, 4, alpha(edge, fade)); at(m, u, v + w * 0.32f, 4, alpha(lid, fade)); at(m, u, v + w * 1.25f, 4, alpha(lid, fade));
            }
            m.net(MOON, false, 4);
        }
        float shut = open < 0.3f ? -1 : 1;
        for (int i = 0; i < lashes; i++) {                                         // tapered lashes
            float s = -0.72f + 1.44f * (i + 0.5f) / lashes, u = s * hw, v = lidTop(u, hw, hh, open) + (shut > 0 ? th * 0.8f * (0.35f + 0.65f * (1 - s * s)) : 0), du = s * 0.7f * hw * 0.3f, dv = shut * hw * 0.26f * (1 - 0.3f * s * s), w = hw * 0.045f;
            tri(m, u - w, v, u + w, v, u + du - w * 0.1f, v + dv, u + du + w * 0.1f, v + dv, 4, alpha(lid, fade), alpha(edge, fade));
        }
        for (int e = -1; e < 2; e += 2) tri(m, e * hw * 0.93f, th * 0.3f * (open - 0.3f), e * hw * 0.93f, -th * 0.4f, e * hw * 1.34f, hh * 0.34f, e * hw * 1.34f, hh * 0.35f, 5, alpha(lid, fade), alpha(edge, fade));
    }
    /** The usual rose eye. */
    private static void eye(MagicMesh m, float hw, float open, float lu, float lv, int lashes, float fade) { lids(m, hw, hw * 0.58f, open, lu, lv, hw * 0.43f, 0.45f, PINK, WINE, PLUM, HOT, PEARL, lashes, fade); }

    /** Only the two lids of a great eye: a frame you can see through. */
    private static void frame(MagicMesh m, float hw, float hh, float open, int lid, int edge, float fade) { lids(m, hw, hh, 0, 0, 0, 0, 0, 0, 0, lid, edge, 0, 0, 0); arcs(m, hw, hh, open, lid, edge, fade); }
    private static void arcs(MagicMesh m, float hw, float hh, float open, int lid, int edge, float fade) {
        if (fade < 0.04f) return;
        for (int side = -1; side < 2; side += 2) {
            for (int i = 0; i <= 16; i++) {
                float s = -1 + i / 8f, u = s * hw, v = side * hh * open * curve(s), w = side * hw * 0.1f * (0.15f + 0.85f * (1 - s * s));
                at(m, u, v, 1, alpha(edge, fade)); at(m, u, v + w * 0.4f, 1, alpha(edge, fade)); at(m, u, v + w * 0.42f, 1, alpha(lid, fade)); at(m, u, v + w * 1.5f, 1, alpha(lid, fade));
            }
            m.net(MOON, false, 4);
        }
        for (int i = 0; i < 5; i++) { float s = -0.6f + 0.3f * i, u = s * hw, v = hh * open * curve(s) + hw * 0.13f * (1 - s * s); tri(m, u - hw * 0.03f, v, u + hw * 0.03f, v, u + s * hw * 0.22f, v + hw * 0.22f, u + s * hw * 0.23f, v + hw * 0.22f, 1, alpha(lid, fade), alpha(edge, fade)); }
    }

    /** A line of a look: a soft wide glow, a solid rose body and a white heart. */
    private static void look(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float half, int body, int heart, float fade) {
        if (fade < 0.04f) return;
        for (int o = 0; o < 3; o++) {
            float w = half * (o == 0 ? 2.6f : o == 1 ? 1 : 0.36f);
            int c = alpha(o == 2 ? heart : body, fade * (o == 0 ? 0.4f : 1));
            m.point(x0, y0, z0, w * 0.2f, c); m.point(mix(x0, x1, 0.18f), mix(y0, y1, 0.18f), mix(z0, z1, 0.18f), w, c); m.point(mix(x0, x1, 0.86f), mix(y0, y1, 0.86f), mix(z0, z1, 0.86f), w, c); m.point(x1, y1, z1, w * 0.15f, c);
            m.ribbon(SOFT, o == 2, 0, 0.5f);
        }
    }
    /** A four-pointed star of the glint. */
    private static void glint(MagicMesh m, float x, float y, float z, float r, float spin, int colour, float fade) {
        if (r < 0.03f || fade < 0.04f) return;
        faced(m, x, y, z, spin);
        for (int k = 0; k < 4; k++) {
            float a = PI / 2 * k, c = cos(a), s = sin(a), q = k % 2 == 0 ? 1 : 0.65f;
            tri(m, -s * r * 0.14f, c * r * 0.14f, s * r * 0.14f, -c * r * 0.14f, c * r * q, s * r * q, c * r * q, s * r * q, k % 2 * 0.2f, alpha(WHITE, fade), alpha(colour, fade));
        }
    }
    /** A flat ring (or part of one) in the current plane. */
    private static void band(MagicMesh m, float r0, float r1, float from, float sweep, int n, int c0, int c1, float layer) {
        for (int i = 0; i <= n; i++) { float a = from + sweep * i / n, c = cos(a), s = sin(a); at(m, c * r0, s * r0, layer, c0); at(m, c * r1, s * r1, layer, c1); }
        m.net(MOON, false, 2);
    }

    // ================================================================== Eye Strike: a lance of sight with a slit pupil for a head
    private void strike(MagicMesh m, float t, float dur, float len, float p, float fade) {
        float open = ease(t / 4f), start = 1 - smooth((t - 7) / 4);
        if (start > 0.05f) {                                                     // the sight is focused: four arcs close in on the line
            plane(m, 2.7f, 0, 0, 0, 0, 1, 0, 1, 0);
            float r = mix(2.3f, 1.25f, open);
            for (int k = 0; k < 4; k++) {
                float a = PI / 2 * k + t * 0.09f, c = cos(a), e = sin(a);
                band(m, r * 0.86f, r, a - 0.55f, 1.1f, 7, alpha(HOT, start), alpha(PINK, start), 1); band(m, r, r * 1.16f, a - 0.55f, 1.1f, 7, alpha(PLUM, start), alpha(PLUM, start), 1);
                tri(m, c * r * 0.86f - e * 0.1f, e * r * 0.86f + c * 0.1f, c * r * 0.86f + e * 0.1f, e * r * 0.86f - c * 0.1f, c * r * 0.55f, e * r * 0.55f, c * r * 0.55f, e * r * 0.55f, 2, alpha(GOLD, start), alpha(BUTTER, start));
            }
        }
        float x = Math.min(len, 1.2f + (len - 1.2f) * t / (dur * 0.85f)), tail = Math.max(1.6f, x - 9);
        for (float k = 3.5f; k < x - 1.5f; k += 3.6f) {                          // the eyes it has already looked through
            float old = 1 - smooth((x - k) / 14); plane(m, k, 0, 0, 0, 0, 1, 0, 1, 0); arcs(m, 1.5f, 1.3f, 1 - 0.45f * clamp((x - k) / 12), WINE, HOT, fade * old);
        }
        look(m, tail, 0, 0, x + 0.6f, 0, 0, 0.42f * p, PINK, WHITE, fade);
        for (int e = -1; e < 2; e += 2) {                                        // the two lids as wings behind the head
            for (int i = 0; i <= 10; i++) { float f = i / 10f; m.point(x + 0.3f - 3.8f * f, 0.05f * e, e * (0.2f + 2.2f * sin(PI * f * 0.72f)), 0.3f * sin(PI * (0.08f + 0.9f * f)), alpha(blend(HOT, WINE, f), fade)); }
            m.blade(SOFT, false, 0, 0.5f, 0.4f, 0, 1);
            for (int i = 0; i <= 8; i++) { float f = i / 8f; m.point(x - 3.2f * f, e * (0.1f + 1.4f * sin(PI * f * 0.7f)), 0, 0.2f * sin(PI * (0.1f + 0.88f * f)), alpha(blend(PALE, PINK, f), fade)); }
            m.blade(SOFT, false, 0, 0.5f, 0.3f, 1, 0);
        }
        float grow = 0.3f + 0.7f * smooth((x - 1.2f) / 6);
        plane(m, x, 0, 0, 0, 0, grow, 0, grow, 0);                                     // the head: an open iris ring with its slit standing in it
        band(m, 0.95f, 1.1f, t * 0.3f, TAU, 20, alpha(PINK, fade), alpha(HOT, fade), 0); band(m, 1.1f, 1.32f, t * 0.3f, TAU, 20, alpha(PLUM, fade), alpha(PLUM, fade), 0);
        for (int e = -1; e < 2; e += 2) tri(m, 0, -1.45f, 0, -1.45f, e * 0.34f, 0, 0, 1.45f, 1, alpha(GOLD, fade), alpha(BUTTER, fade));
        point3(m, x + 0.2f, 0, 0, 1.7f, 0, 0, 0.22f, 0.3f, 0.3f, 1, 4, t * 0.9f, GOLD, WHITE, fade);
        m.light(x, 0, 0, 1.0f, PINK, 0.8f * fade);
    }
    /** Where it ends: the pupil splits the air open and needles of sight run through both sides. */
    private void pierced(MagicMesh m, float t, float dur, float p, float fade) {
        p *= 1.45f;
        float open = ease(t / 4f), shut = smooth((t - dur + 8) / 7), r = 1.6f * p;
        faced(m, 0, 0.25f, 0, 0);
        for (int e = -1; e < 2; e += 2) {
            for (int i = 0; i <= 14; i++) {
                float s = -1 + i / 7f, c = curve(s), u = e * r * 0.55f * open * (1 - shut) * c, v = s * r * 1.25f * (0.4f + 0.6f * open);
                at(m, u * 0.55f, v, 1, alpha(INK, fade)); at(m, u, v, 1, alpha(PLUM, fade)); at(m, u + e * 0.02f, v, 1, alpha(HOT, fade)); at(m, u + e * 0.24f * p * c, v, 1, alpha(PINK, fade));
            }
            m.net(MOON, false, 4);
        }
        tri(m, 0, -r * 1.2f * open, 0, -r * 1.2f * open, -r * 0.09f, 0, r * 0.09f, 0, 3, alpha(BUTTER, fade * (1 - shut)), alpha(GOLD, fade));
        tri(m, -r * 0.09f, 0, r * 0.09f, 0, 0, r * 1.2f * open, 0, r * 1.2f * open, 3, alpha(GOLD, fade), alpha(BUTTER, fade * (1 - shut)));
        float out = ease(t / (dur * 0.6f));
        for (int i = 0, n = m.some(12, 8); i < n; i++) {
            float side = i % 2 == 0 ? 1 : -1, a = (rnd(i, 3) - 0.5f) * 2.0f, b = rnd(i, 5) * TAU, dx = cos(b) * cos(a) * 0.35f, dy = sin(a), dz = side * Math.abs(cos(a));
            float from = 0.35f + 2.0f * out * p, l = 1.5f * p * (1 - 0.6f * out);
            point3(m, dx * from, 0.25f + dy * from * 0.7f, dz * from, dx * l, dy * l * 0.7f, dz * l, 0.07f * p, 0.3f, 0.3f, 1, 4, 0, PINK, PALE, fade * (1 - 0.7f * out));
        }
        m.light(0, 0.25f, 0, r, PINK, (1 - t / dur) * 0.9f);
        ripple(m, 0, -0.9f, 0, 0, 1, 0, 2.6f * p, t / 12f, PINK);
    }

    // ================================================================== Piercing Glance: a sidelong eye at the shoulder, one needle of light, the target framed and read
    private void glance(MagicMesh m, float t, float len, float fade) {
        float open = ease(t / 3f);
        faced(m, 2.3f, 0.7f, 2.0f, -0.16f); eye(m, 0.8f, open, -0.34f, 0.0f, 4, fade);
        float reach = ease((t - 1) / 4f), x = mix(2.3f, len, reach), y = mix(0.7f, 0, reach), z = mix(2.0f, 0, reach);
        look(m, 2.3f, 0.7f, 2.0f, x, y, z, 0.15f, PINK, WHITE, fade);
        for (int i = 0; i < 4; i++) {                                              // chevrons that run along the look
            float f = frac(t * 0.14f + i / 4f) * reach, px = mix(2.3f, len, f), py = mix(0.7f, 0, f), pz = mix(2.0f, 0, f), dx = len - 2.3f, dz = -2.0f, l = len(dx, 0, dz); dx /= l; dz /= l;
            for (int e = -1; e < 2; e += 2) { m.point(px - dx * 0.55f - dz * e * 0.02f, py + e * 0.55f, pz - dz * 0.55f, 0.02f, alpha(PINK, fade)); m.point(px, py, pz, 0.11f, alpha(PALE, fade)); m.ribbon(SOFT, false, 0, 0.5f); }
        }
        glint(m, x, y, z, 1.0f * reach, t * 0.2f, PINK, fade);
    }
    private void revealed(MagicMesh m, float t, float dur, float p, float fade) {
        float in = ease(t / 5f);
        faced(m, 0, 0.3f, 0, 0);
        float w = mix(3.4f, 1.6f, in), h = mix(3.6f, 1.95f, in);
        for (int sx = -1; sx < 2; sx += 2) for (int sy = -1; sy < 2; sy += 2) {      // four corner brackets close on what was hidden
            tri(m, sx * w, sy * h, sx * w, sy * (h - 0.17f), sx * (w - 1.05f), sy * h, sx * (w - 1.05f), sy * (h - 0.25f), 40, alpha(HOT, fade), alpha(PINK, fade));
            tri(m, sx * w, sy * h, sx * (w - 0.25f), sy * h, sx * w, sy * (h - 1.05f), sx * (w - 0.25f), sy * (h - 1.05f), 41, alpha(HOT, fade), alpha(PINK, fade));
        }
        for (int i = 0; i < 3; i++) {                                              // lines of sight climb the body and read it through
            float f = frac(t / 11f + i / 3f), y = -0.95f + 2.4f * f, k = fade * sin(PI * f) * in;
            hoop(m, 0, y, 0, 0, 1, 0, 1.25f, 0.07f, 0.05f, PI / 4, 4, PINK, PALE, clamp(k * 1.6f));
        }
        faced(m, 0, 2.75f + 0.1f * sin(t * 0.5f), 0, 0); eye(m, 0.95f, ease((t - 3) / 4f), 0, -0.05f, 4, fade);
        tri(m, -0.3f, -0.75f, 0.3f, -0.75f, 0, -1.3f, 0, -1.3f, 3, alpha(GOLD, fade), alpha(BUTTER, fade));
        glint(m, 0.35f, 0.7f, -0.3f, 0.7f * sin(PI * clamp((t - 4) / 10f)), t * 0.1f, PINK, fade);
        ripple(m, 0, -0.95f, 0, 0, 1, 0, 2.2f, t / 10f, HOT);
    }

    // ================================================================== Seeker Eyes: four small winged eyes that weave to their prey
    private void seekers(MagicMesh m, float t, float dur, float len, float fade) {
        float go = smooth(Math.min(1, t * 1.25f / Math.max(4, len)) * 1.0f);
        if (t < 8) ripple(m, 1.8f, 0.2f, 0, 1, 0, 0, 2.0f, t / 8f, PINK);
        for (int k = 0; k < 4; k++) {
            float side = k < 2 ? -1 : 1, far = k == 0 || k == 3 ? 1 : 0.5f, up = k == 0 || k == 3 ? 0.15f : 1.0f, x = 0, y = 0, z = 0;
            for (int i = 8; i >= 0; i--) {
                float f = Math.max(0, go - i * 0.035f), a = sin(PI * Math.min(1, f * 0.9f + 0.08f));
                float px = 1.3f + (len - 1.6f) * f, py = up * a * 1.3f + 0.2f * sin(f * 14 + k * 1.7f) * a + (up + 0.1f) * f * f * 0.9f, pz = side * far * (2.4f * a + 1.5f * f * f) + 0.25f * cos(f * 11 + k) * a;
                m.point(px, py, pz, 0.24f * (1 - i / 9f), alpha(blend(HOT, WINE, i / 8f), fade * (1 - i / 10f)));
                if (i == 0) { x = px; y = py; z = pz; }
            }
            m.ribbon(SOFT, false, 0, 0.5f);
            float flap = sin(t * 1.4f + k * 2.1f), grow = ease(t / 3f);
            faced(m, x, y, z, side * 0.12f);
            for (int e = -1; e < 2; e += 2) for (int q = 0; q < 3; q++) {          // lash wings
                float root = e * 0.55f * grow, tip = e * (1.55f - 0.25f * q) * grow, high = (0.72f - 0.46f * q) + flap * 0.4f * (1 - 0.2f * q);
                tri(m, root, 0.14f - 0.14f * q, root, -0.04f - 0.14f * q, tip, high, tip, high + 0.015f, -1, alpha(q == 0 ? PLUM : WINE, fade), alpha(HOT, fade));
            }
            eye(m, 0.7f * grow, 1, 0.03f * side, 0, 0, fade);
            m.halo(x, y, z, 0.4f, 1.15f, alpha(PINK, 0.35f * fade));
        }
    }
    private void blink(MagicMesh m, float t, float dur, float p, float fade) {
        float open = ease(t / 3f) * (1 - smooth((t - 7) / 4)) + 0.85f * smooth((t - 11) / 3) * (1 - smooth((t - 15) / 4));
        p *= 1.35f;
        faced(m, 0, 1.9f, 0, 0); eye(m, 1.6f * p, open, 0, 0, 5, fade);
        for (int i = 0; i < 8; i++) {                                              // the dazzle: short rays thrown out
            float a = TAU * i / 8 + 0.39f, d = (1.5f + 0.8f * ease(t / 8f)) * p, l = 0.8f * p * (1 - smooth(t / dur)), c = cos(a), s = sin(a);
            faced(m, 0, 1.9f, 0, 0); tri(m, c * d - s * 0.09f, s * d + c * 0.09f, c * d + s * 0.09f, s * d - c * 0.09f, c * (d + l), s * (d + l), c * (d + l), s * (d + l), 6, alpha(BUTTER, fade), alpha(PINK, fade));
        }
        m.light(0, 1.9f, 0, 1.6f * p, HOT, 1 - t / dur);
        ripple(m, 0, -0.9f, 0, 0, 1, 0, 1.8f * p, t / 10f, PINK);
    }

    // ================================================================== Mark of Sight: a spinning brand is thrown, then hangs over the marked one
    private void brand(MagicMesh m, float t, float dur, float len, float fade) {
        float f = smooth(Math.min(1, t / (dur * 0.7f))), x = mix(1.7f, len, f), r = mix(1.1f, 2.1f, f) * ease(t / 3f), spin = t * 0.35f, lift = 1.9f * sin(PI * f);
        for (int k = 0; k < 4; k++) {                                              // four threads from its corners
            float a = spin + PI / 2 * k;
            m.point(Math.max(1.2f, x - 4.5f), lift * 0.3f + sin(a - 1.2f) * r * 0.3f, cos(a - 1.2f) * r * 0.3f, 0.01f, alpha(WINE, 0)); m.point(Math.max(1.4f, x - 1.8f), lift * 0.8f + sin(a - 0.5f) * r * 0.85f, cos(a - 0.5f) * r * 0.85f, 0.16f, alpha(PINK, fade * 0.8f)); m.point(x, lift + sin(a) * r, cos(a) * r, 0.2f, alpha(PALE, fade));
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        plane(m, x, lift, 0, 0, 0, 1, 0, 1, 0);
        band(m, r * 0.78f, r, spin, TAU, 4, alpha(PINK, fade), alpha(HOT, fade), 1); band(m, r, r * 1.16f, spin, TAU, 4, alpha(PLUM, fade), alpha(PLUM, fade), 1);
        for (int k = 0; k < 4; k++) { float a = spin + PI / 2 * k, c = cos(a), s = sin(a); tri(m, c * r * 1.1f - s * 0.16f, s * r * 1.1f + c * 0.16f, c * r * 1.1f + s * 0.16f, s * r * 1.1f - c * 0.16f, c * r * 1.55f, s * r * 1.55f, c * r * 1.55f, s * r * 1.55f, 2, alpha(HOT, fade), alpha(GOLD, fade)); }
        eye(m, r * 0.66f, 1, 0, 0, 3, fade);
        m.halo(x, lift, 0, 0.4f, r * 1.6f, alpha(PINK, 0.3f * fade));
    }
    private void marked(MagicMesh m, float t, float dur, float p, float fade) {
        float in = ease(t / 6f), bob = 0.09f * sin(t * 0.22f), stamp = 1 - smooth((t - 4) / 7), g = 1.95f;
        if (stamp > 0.02f) {                                                       // the burn: a great diamond that slams shut on the body
            faced(m, 0, 0.1f, 0, 0); float r = mix(3.4f, 0.9f, in);
            band(m, r * 0.84f, r, PI / 2, TAU, 4, alpha(HOT, stamp), alpha(PINK, stamp), 45); band(m, r, r * 1.12f, PI / 2, TAU, 4, alpha(PLUM, stamp), alpha(PLUM, stamp), 45);
            m.light(0, 0.1f, 0, 1.6f, PINK, stamp);
        }
        float y = 3.7f + bob + (1 - in) * 1.4f;
        faced(m, 0, y, 0, 0);                                                      // the wanted sign over the head: diamond, eye, and a point aimed down
        band(m, 0, 0.98f * in * g, PI / 2, TAU, 4, alpha(INK, fade), alpha(PLUM, fade), -3);
        band(m, 0.98f * in * g, 1.16f * in * g, PI / 2, TAU, 4, alpha(PINK, fade), alpha(HOT, fade), -2);
        eye(m, 0.66f * in * g, ease((t - 3) / 5f), 0, 0, 3, fade);
        for (int k = 0; k < 4; k++) {                                              // rays off its four points
            float a = PI / 2 * k, c = cos(a), s = sin(a), q = 1.3f * in * g, far = q + (k == 3 ? 0 : 0.9f * in);
            if (k != 3) tri(m, c * q - s * 0.2f, s * q + c * 0.2f, c * q + s * 0.2f, s * q - c * 0.2f, c * far, s * far, c * far, s * far, 1, alpha(HOT, fade), alpha(GOLD, fade));
        }
        tri(m, -0.9f, -2.55f, 0.9f, -2.55f, 0, -3.4f, 0, -3.4f, 2, alpha(HOT, fade * in), alpha(PINK, fade * in));
        tri(m, -0.42f, -2.7f, 0.42f, -2.7f, 0, -3.1f, 0, -3.1f, 3, alpha(BUTTER, fade * in), alpha(GOLD, fade * in));
        float spin = t * 0.07f;
        hoop(m, 0, -0.9f, 0, 0, 1, 0, mix(3.4f, 1.8f, in), 0.08f, 0.04f, spin, 20, WINE, PINK, fade);
        for (int k = 0; k < 4; k++) {                                              // four hooks at the feet: it cannot be lost
            float a = spin + PI / 2 * k, c = cos(a), s = sin(a), r = mix(3.4f, 1.8f, in);
            point3(m, c * r, -0.9f, s * r, -c * 0.85f, 0, -s * 0.85f, 0.2f, 0.25f, 0.2f, 0.4f, 4, 0, PLUM, HOT, fade);
            point3(m, c * r, -0.9f, s * r, 0, 1.0f * in, 0, 0.11f, 0.2f, 0.2f, 1, 4, 0, PINK, PALE, fade);
        }
        for (int k = 0; k < 2; k++) { float q = frac(t / 16f + k * 0.5f); hoop(m, 0, mix(1.5f, -0.6f, q), 0, 0, 1, 0, 0.62f, 0.03f, 0.02f, q, 12, PINK, PALE, fade * in * sin(PI * q)); }
    }

    // ================================================================== Blinding Flash: the eye flies open and the light inside is too much
    private void flash(MagicMesh m, float t, float dur, float len, float fade) {
        float open = ease(t / 3f), out = ease((t - 2) / 8f), rest = 1 - smooth((t - 10) / (dur - 10));
        if (t > 1) {
            for (int i = 0, n = m.some(14, 9); i < n; i++) {                       // solid wedges of light in a cone, clear between them
                float a = TAU * i / n + 0.11f, w = 0.11f + 0.05f * rnd(i, 4), l = (len - 2.5f) * out * (i % 2 == 0 ? 1 : 0.72f), x0 = 3.0f, x1 = 3.0f + l, r0 = 0.75f, r1 = 0.75f + l * 0.55f;
                int c = i % 2 == 0 ? BUTTER : PALE;
                for (int j = 0; j <= 3; j++) {
                    float f = j / 3f, x = mix(x0, x1, f), r = mix(r0, r1, f), wide = w * (0.25f + 0.75f * f) * (j == 3 ? 0.2f : 1);
                    for (int e = -1; e < 2; e++) m.node(x, sin(a + e * wide) * r, cos(a + e * wide) * r, 0.2f + 0.25f * j, 0.4f + 0.2f * e, alpha(e == 0 ? WHITE : blend(c, PINK, f), rest * (1 - 0.35f * f)));
                }
                m.net(MOON, false, 3);
            }
            for (int k = 0; k < 3; k++) { float q = clamp((t - 2 - k * 2.5f) / 10f); ripple(m, 3.0f + (len - 3.5f) * q, 0, 0, 1, 0, 0, 1.6f + 3.6f * q, q, k == 1 ? BUTTER : PINK); }
        }
        plane(m, 3.1f, 0, 0, 0, 0, 1, 0, 1, 0); arcs(m, 1.9f, 1.15f, open, PLUM, HOT, 1 - smooth((t - 12) / 8));
        m.light(3.2f, 0, 0, 1.2f * (1 - smooth(t / 14f)) + 0.2f, BUTTER, rest);
        glint(m, 3.0f, 0.9f, 1.5f, 1.5f * sin(PI * clamp(t / 10f)), 0.2f, GOLD, 1); glint(m, 3.0f, -0.4f, -1.8f, 1.1f * sin(PI * clamp((t - 2) / 10f)), 0.6f, GOLD, 1);
    }

    // ================================================================== Evil Eye: a heavy crimson eye, a long twisting stare, and it drinks
    private static void baleful(MagicMesh m, float hw, float open, float lu, float lv, float fade) {
        lids(m, hw, hw * 0.62f, open, lu, lv, hw * 0.46f, 0.28f, CRIM, BLOOD, INK, CRIM, 0xFF2A0A20, 6, fade);
    }
    private void evil(MagicMesh m, float t, float dur, float len, float fade) {
        float in = ease(t / 6f), ex = 3.0f, ey = 1.75f;
        faced(m, ex, ey, 0, 0); baleful(m, 1.2f * (0.5f + 0.5f * in), 0.62f * in, 0, -0.12f, fade);
        m.halo(ex, ey, 0, 0.6f, 2.2f, alpha(BLOOD, 0.55f * fade * in));
        float reach = ease((t - 3) / 8f);
        for (int k = 0; k < 3; k++) {                                              // the stare: three cords that wind round each other
            for (int i = 0; i <= 14; i++) {
                float f = reach * i / 14f, a = f * 11 - t * 0.4f + TAU * k / 3, w = 0.5f * sin(PI * f);
                m.point(mix(ex, len, f), mix(ey, 0.1f, smooth(f * 1.4f)) + sin(a) * w, cos(a) * w, (k == 0 ? 0.17f : 0.12f) * (1 - 0.5f * f), alpha(k == 0 ? INK : k == 1 ? BLOOD : CRIM, fade));
            }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        for (int i = 0, n = m.some(10, 6); i < n; i++) {                           // what it takes comes back
            float f = 1 - frac(t / 16f + i / (float) n); if (t < 9) break;
            float a = i * 2.4f + f * 4, w = 0.9f * sin(PI * f), x = mix(ex, len, f), y = mix(ey, 0.1f, smooth(f * 1.4f)) + sin(a) * w, z = cos(a) * w;
            stone(m, x, y, z, 0.12f, t * 0.4f + i, t * 0.25f, VIOLET, i % 3 == 0 ? PALE : LILAC);
        }
    }
    private void cursed(MagicMesh m, float t, float dur, float p, float fade) {
        float in = ease(t / 5f);
        faced(m, 0, 2.0f, 0, 0); baleful(m, 2.1f * (0.6f + 0.4f * in), 0.68f * in, 0.04f * sin(t * 0.3f), -0.28f, fade);
        m.halo(0, 2.0f, 0, 0.8f, 3.0f, alpha(BLOOD, 0.6f * fade * in));
        for (int i = 0; i < 5; i++) {                                              // black tears run down on to the one it looks at
            float u = -1.0f + 0.5f * i, f = clamp((t - 4 - (i * 3 % 5)) / 9f), top = 1.55f - 0.25f * curve(u / 1.75f), low = mix(top, -0.9f, f);
            faced(m, 0, 0, 0, 0);
            tri(m, u - 0.035f, top, u + 0.035f, top, u - 0.09f, low, u + 0.09f, low, 20 + i, alpha(PLUM, fade * in), alpha(INK, fade * in));
            if (f > 0.1f) tri(m, u - 0.14f, low, u + 0.14f, low, u, low - 0.26f, u, low - 0.26f, 26 + i, alpha(CRIM, fade), alpha(BLOOD, fade));
        }
        for (int i = 0; i < 7; i++) {                                              // the veins of the curse crawl out under it
            float a = TAU * i / 7 + 0.3f, r = 2.7f * p * ease((t - 3) / 9f);
            for (int j = 0; j <= 5; j++) { float f = j / 5f, b = a + (rnd(i * 7 + j, 2) - 0.5f) * 0.7f * f; m.point(cos(b) * r * f, -0.95f + 0.05f * (1 - f), sin(b) * r * f, 0.17f * (1 - 0.85f * f), alpha(j % 2 == 0 ? BLOOD : CRIM, fade)); }
            m.blade(SOFT, false, 0, 0.5f, -sin(a), 0, cos(a));
        }
        for (int k = 0; k < 2; k++) { float q = frac(t / 14f + k * 0.5f); hoop(m, 0, mix(1.0f, -0.75f, q), 0, 0, 1, 0, 0.75f, 0.06f, 0.04f, q * 2, 14, INK, CRIM, fade * sin(PI * q) * in); }
    }

    // ================================================================== Keen Sight: two hunting eyes of gold open over the shoulders
    private void keen(MagicMesh m, float t, float dur, float p) {
        float life = 1 - smooth((t - 34) / 10), open = ease(t / 4f) * (1 - 0.45f * smooth((t - 10) / 5));
        if (life > 0.03f) {
            for (int e = -1; e < 2; e += 2) {
                if (len(m.eye(0), 0, m.eye(2)) < 0.9f) break;
                faced(m, 0, 1.45f, 0, 0);
                m.facing(0, 1.45f, 0, S); float rx = S[3], rz = S[5], x = rx * e * 1.12f, z = rz * e * 1.12f;
                faced(m, x, 1.45f, z, e * 0.3f);
                lids(m, 0.9f * ease(t / 4f), 0.46f, open, -e * 0.08f, 0, 0.36f, 0.22f, GOLD, 0xFF8A4A10, NIGHT, TEAL, BUTTER, 3, life);
                m.halo(x, 1.45f, z, 0.4f, 1.1f, alpha(TEAL, 0.35f * life));
            }
            for (int i = 0, n = m.some(14, 8); i < n; i++) {                        // the dark turns to colour and the legs turn light
                float a = TAU * rnd(i, 9), q = frac(t / 12f + rnd(i, 11)), r = 0.9f + 1.3f * q, y = -0.85f + 0.7f * rnd(i, 12);
                m.streak(SOFT, false, cos(a) * r, y, sin(a) * r, cos(a) * 0.15f, 0.55f * (1 - q), sin(a) * 0.15f, 0.06f, alpha(TEAL, 0), alpha(i % 2 == 0 ? TEAL : GOLD, life * sin(PI * q)));
            }
            ripple(m, 0, -0.93f, 0, 0, 1, 0, 3.2f, t / 14f, TEAL); ripple(m, 0, -0.92f, 0, 0, 1, 0, 2.4f, (t - 4) / 14f, GOLD);
            hoop(m, 0, -0.9f, 0, 0, 1, 0, 1.5f * ease(t / 8f), 0.07f, 0.03f, t * 0.05f, 20, NIGHT, TEAL, life);
        }
        float rest = smooth((t - 30) / 12) * (1 - smooth((t - dur + 12) / 12));        // then two small eyes stay over the shoulders while the sight lasts, and blink
        if (rest < 0.04f) return;
        float blink = 1 - 0.9f * clamp(1 - Math.abs(frac(t / 70f) - 0.5f) * 24);
        for (int e = -1; e < 2; e += 2) {
            if (len(m.eye(0), 0, m.eye(2)) < 0.9f) break;                                 // never over your own sight
            m.facing(0, 1.3f, 0, S); float x = S[3] * e * 1.15f, y = 1.3f + 0.08f * sin(t * 0.09f + e), z = S[5] * e * 1.15f;
            faced(m, x, y, z, e * 0.3f);
            lids(m, 0.52f * rest, 0.27f, 0.6f * blink, -e * 0.05f, 0, 0.21f, 0.22f, GOLD, 0xFF8A4A10, NIGHT, TEAL, BUTTER, 3, rest);
            m.halo(x, y, z, 0.25f, 0.7f, alpha(TEAL, 0.4f * rest));
        }
        for (int k = 0; k < 2; k++) {
            float a = t * 0.11f + PI * k, x = cos(a) * 0.85f, z = sin(a) * 0.85f, y = -0.55f + 0.1f * sin(t * 0.2f + k);
            glint(m, x, y, z, 0.3f * rest, t * 0.05f, TEAL, rest);
        }
        hoop(m, 0, -0.9f, 0, 0, 1, 0, 1.1f, 0.04f, 0.02f, t * 0.05f, 16, NIGHT, TEAL, 0.8f * rest);
    }

    // ================================================================== Iris Ward: a great iris opens round the mage, its blades standing as a guard
    private void ward(MagicMesh m, float t, float dur, float r, float fade) {
        float in = ease(t / 10f), R = r * (0.35f + 0.65f * in), spin = t * 0.025f;
        plane(m, 0, 0.05f, 0, 1, 0, 0, 0, 0, 1);                                    // the iris on the ground, round your feet
        band(m, R * 0.30f, R * 0.34f, 0, TAU, 28, alpha(BUTTER, fade), alpha(GOLD, fade), 2);
        for (int i = 0, n = 36; i < n; i++) {
            float a = TAU * i / n + spin, c = cos(a), s = sin(a), far = R * (i % 3 == 0 ? 0.9f : i % 3 == 1 ? 0.76f : 0.62f), w = 0.035f * R / 4.5f;
            tri(m, c * R * 0.34f - s * w * 2, s * R * 0.34f + c * w * 2, c * R * 0.34f + s * w * 2, s * R * 0.34f - c * w * 2, c * far, s * far, c * far, s * far, 1, alpha(i % 2 == 0 ? PINK : GOLD, fade), alpha(WINE, fade));
        }
        band(m, R * 0.95f, R, 0, TAU, 40, alpha(PLUM, fade), alpha(PLUM, fade), 1); band(m, R * 0.92f, R * 0.95f, 0, TAU, 40, alpha(HOT, fade), alpha(PINK, fade), 1);
        for (int k = 0; k < 9; k++) {                                               // diaphragm blades standing on the rim, overlapping, turning
            float a0 = TAU * k / 9 - spin * 1.6f, rise = ease((t - k * 0.6f) / 9f) * fade;
            if (rise < 0.03f) continue;
            for (int i = 0; i <= 7; i++) {
                float f = i / 7f, a = a0 + f * 0.82f, q = R * (1.04f - 0.07f * f), h = (0.2f + 0.85f * sin(PI * Math.min(1, f * 0.8f))) * rise * (i == 7 ? 0.15f : 1);
                m.node(cos(a) * q, 0.06f, sin(a) * q, 0.2f, 0.4f, alpha(INK, fade));
                m.node(cos(a) * q, h * 0.8f, sin(a) * q, 0.4f, 0.4f, alpha(blend(PLUM, WINE, f), fade));
                m.node(cos(a) * q, h * 0.84f, sin(a) * q, 0.4f, 0.4f, alpha(HOT, fade));
                m.node(cos(a) * q, h, sin(a) * q, 0.4f, 0.4f, alpha(PALE, fade));
            }
            m.net(MOON, false, 4);
        }
        for (int k = 0; k < 6; k++) {                                               // the eyes that show every shot its own aim
            float a = TAU * k / 6 + spin * 2.2f, x = cos(a) * R, z = sin(a) * R, y = 2.2f + 0.18f * sin(t * 0.15f + k * 2);
            plane(m, x, y, z, -sin(a), 0, cos(a), 0, 1, 0); eye(m, 0.7f, ease((t - 5 - k) / 5f), 0.12f * sin(t * 0.11f + k), 0, 3, fade);
            m.point(x, 1.2f, z, 0.02f, alpha(HOT, 0)); m.point(x, y - 0.45f, z, 0.05f, alpha(HOT, fade * in)); m.ribbon(SOFT, false, 0, 0.5f);
        }
        ripple(m, 0, 0.1f, 0, 0, 1, 0, r * 1.15f, t / 14f, PINK);
    }
    /** A shot turned back: the aperture snaps on it and lets it go. */
    private void snap(MagicMesh m, float t, float dur, float p, float fade) {
        float shut = sin(PI * clamp(t / (dur * 0.8f))), r = 2.2f * p * (0.7f + 0.5f * ease(t / dur));
        faced(m, 0, 0, 0, 0);
        for (int k = 0; k < 6; k++) {
            float a = TAU * k / 6 + t * 0.12f, b = a + TAU / 6, in = r * (1 - 0.55f * shut), tw = 1.5f;
            tri(m, cos(a) * r, sin(a) * r, cos(b) * r, sin(b) * r, cos(a + tw) * in, sin(a + tw) * in, cos(a + tw) * in, sin(a + tw) * in, k * 0.35f, alpha(k % 2 == 0 ? PLUM : WINE, fade), alpha(HOT, fade));
        }
        band(m, r, r * 1.13f, 0, TAU, 6, alpha(PINK, fade), alpha(PALE, fade), 4);
        glint(m, 0, 0, 0, 3.0f * p * sin(PI * clamp((t - 3) / 9f)), 0.3f, PINK, fade);
        m.light(0, 0, 0, 1.4f * p, PINK, (1 - t / dur) * 0.8f);
    }

    // ================================================================== Sight Step: eye-shaped doorways along the look, then the lids part to let you out
    private void step(MagicMesh m, float t, float dur, float len, float fade) {
        float end = Math.max(2, len);
        int n = Math.max(3, Math.min(6, Math.round(end / 2.6f)));
        for (int i = 0; i < n; i++) {
            float x = 1.7f + (end - 3.4f) * i / (n - 1f), when = i * 8f / n, open = ease((t - when) / 3f), shut = smooth((t - when - 8) / 6);
            if (t < when || shut > 0.98f) continue;
            plane(m, x, -0.1f, 0, 0, 0, 1, 0, 1, 0);
            for (int e = -1; e < 2; e += 2) {                                       // a tall almond, stood on end, you go through the middle
                for (int j = 0; j <= 12; j++) {
                    float s = -1 + j / 6f, v = s * 1.55f, u = e * (0.95f * open * (1 - shut) + 0.04f) * curve(s);
                    at(m, u, v, 1, alpha(HOT, fade)); at(m, u + e * 0.08f, v, 1, alpha(PINK, fade)); at(m, u + e * 0.09f, v, 1, alpha(PLUM, fade)); at(m, u + e * (0.1f + 0.3f * curve(s)), v, 1, alpha(PLUM, fade * 0.9f));
                }
                m.net(MOON, false, 4);
            }
            for (int e = -1; e < 2; e += 2) tri(m, -0.09f, e * 1.55f, 0.09f, e * 1.55f, 0, e * 2.0f, 0, e * 2.0f, 2, alpha(GOLD, fade * (1 - shut)), alpha(BUTTER, fade * (1 - shut)));
        }
        float head = mix(1.2f, end, ease(t / (dur * 0.6f)));
        look(m, Math.max(1.2f, head - 8), -0.5f, 0, head, -0.3f, 0, 0.14f, PINK, WHITE, fade);
        for (int e = -1; e < 2; e += 2) look(m, Math.max(1.2f, head - 6), 0.2f, e * 0.8f, Math.max(1.3f, head - 1), 0.2f, e * 0.8f, 0.05f, HOT, PALE, fade);
        glint(m, head, -0.2f, 0, 0.7f, t * 0.3f, PINK, fade * (1 - smooth((t - 10) / 6)));
    }
    private void arrive(MagicMesh m, float t, float dur, float p, float fade) {
        float part = ease(t / 9f), gone = fade * (1 - smooth((t - 14) / (dur - 14)));
        for (int k = 0; k < 2; k++) {                                              // the tall eye you came through parts to both sides and lets you out
            float x = k * 0.5f - 0.15f, w = mix(0.35f, 2.7f - k * 0.6f, ease((t - k * 2) / 11f)) * p * 1.25f, h = 2.0f - 0.35f * k;
            plane(m, x, 0.45f, 0, 0, 0, 1, 0, 1, 0);
            for (int e = -1; e < 2; e += 2) {
                for (int i = 0; i <= 14; i++) {
                    float q = -1 + i / 7f, c = curve(q), u = e * w * c, v = q * h;
                    at(m, u, v, 1, alpha(PALE, gone)); at(m, u + e * 0.09f, v, 1, alpha(HOT, gone)); at(m, u + e * 0.1f, v, 1, alpha(k == 0 ? PLUM : WINE, gone)); at(m, u + e * (0.12f + 0.36f * c), v, 1, alpha(k == 0 ? PLUM : WINE, gone));
                }
                m.net(MOON, false, 4);
                for (int i = 0; i < 5; i++) { float q = -0.6f + 0.3f * i, c = curve(q), u = e * (w * c + 0.4f * c), v = q * h; tri(m, u, v - 0.06f, u, v + 0.06f, u + e * 0.45f, v + q * 0.4f, u + e * 0.45f, v + q * 0.4f + 0.02f, 1, alpha(PLUM, gone), alpha(HOT, gone)); }
                tri(m, -0.11f, e * h, 0.11f, e * h, 0, e * (h + 0.5f), 0, e * (h + 0.5f), 2, alpha(GOLD, gone), alpha(BUTTER, gone));
            }
        }
        plane(m, 0, -0.93f, 0, 0, 0, 1, 1, 0, 0);                                    // an eye opens on the spot you stand
        lids(m, 1.9f * p * (0.5f + 0.5f * part), 1.1f * p, ease((t - 1) / 5f), 0, 0, 0.62f * p, 0.45f, PINK, WINE, PLUM, HOT, ROSEW, 5, fade);
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.5f, q = frac(t / 11f + i / 6f); glint(m, cos(a) * 1.2f, -0.6f + 1.8f * q, sin(a) * 1.2f, 0.3f * sin(PI * q), 0, PINK, fade); }
        ripple(m, 0, -0.9f, 0, 0, 1, 0, 2.8f * p, t / 12f, PINK);
    }

    // ================================================================== Field of Eyes: the ground opens lidless eyes, and every one of them looks at you
    /** A lidless eye bulging out of the ground, its pupil turned toward the viewer. */
    private static void bulb(MagicMesh m, float x, float y, float z, float r, float open, float fade, int n, int hue) {
        float dx = m.eye(0) - x, dy = m.eye(1) - y, dz = m.eye(2) - z, l = Math.max(1e-3f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l;
        float ax = dx * 0.75f, ay = dy * 0.75f + 0.55f, az = dz * 0.75f; axes(ax, ay, az);
        for (int i = 0; i <= n; i++) {
            float a = TAU * i / n, c = cos(a), s = sin(a), ox = F[3] * c + F[6] * s, oy = F[4] * c + F[7] * s, oz = F[5] * c + F[8] * s;
            for (int q = 0; q < 9; q++) {
                float g = BA[q], rr = sin(g) * r, up = cos(g) * r * open * 0.55f, squeeze = q > 0 && q < 4 ? (Math.abs(c) > 0.5f ? 0.5f : 0.75f) : 1;
                int col = q < 2 ? INK : q == 2 ? BUTTER : q == 3 ? GOLD : q == 4 ? hue : q == 5 ? WINE : q == 6 ? PALE : q == 7 ? ROSEW : PLUM;
                float k = rr * squeeze;
                m.node(x + ox * k + F[0] * up, y + oy * k + F[1] * up, z + oz * k + F[2] * up, 0.3f + 0.2f * c * q / 9f, 0.45f + 0.2f * s * q / 9f, alpha(col, fade));
            }
        }
        m.net(MOON, false, 9);
        m.sprite(SPARK, true, x + F[0] * r * 0.6f * open - F[3] * r * 0.2f, y + F[1] * r * 0.6f * open + r * 0.22f, z + F[2] * r * 0.6f * open - F[5] * r * 0.2f, r * 0.34f, 0, alpha(WHITE, fade));
    }
    private static final float[] BA = {0, 0.36f, 0.36f, 0.52f, 0.60f, 0.74f, 0.76f, 1.45f, 1.8f};

    private void field(MagicMesh m, float t, float dur, float r, float fade) {
        int many = m.some(23, 13);
        for (int i = 0; i < many; i++) {
            float d = (float) Math.sqrt((i + 0.6f) / 23f) * r * 0.93f, a = i * 2.39996f, x = cos(a) * d, z = sin(a) * d, size = (0.5f + 0.36f * rnd(i, 5)) * (i % 7 == 3 ? 1.45f : 1);
            float when = d / r * 14 + 3 * rnd(i, 8), open = ease((t - when) / 5f);
            if (open < 0.05f) continue;
            float throb = 1 + 0.09f * sin(t * 0.63f - d * 1.6f);                       // the pulse every half second
            bulb(m, x, 0.02f, z, size * throb, open, fade, 8, i % 4 == 0 ? CRIM : PINK);
        }
        for (int i = 0; i < 5; i++) {                                                // a few rise on stems of light and stare down
            float a = TAU * i / 5 + 0.4f, d = r * 0.62f, x = cos(a) * d, z = sin(a) * d, up = ease((t - 10 - i * 2) / 10f) * fade, y = (1.7f + 0.35f * sin(i * 2.3f) + 0.1f * sin(t * 0.12f + i)) * up;
            if (up < 0.05f) continue;
            for (int j = 0; j <= 8; j++) { float f = j / 8f; m.point(x + 0.25f * sin(f * 5 + t * 0.14f + i) * sin(PI * f), y * f, z + 0.25f * cos(f * 4 + t * 0.11f) * sin(PI * f), 0.12f - 0.07f * f, alpha(blend(PLUM, PINK, f), fade)); }
            m.ribbon(SOFT, false, 0, 0.5f);
            bulb(m, x, y, z, 0.75f, up, fade, 10, PINK);
            m.halo(x, y, z, 0.6f, 1.1f, alpha(PINK, 0.3f * up));
        }
        for (int i = 0; i < 9; i++) {                                                // dark veins that join them
            float a = TAU * i / 9 + 0.2f;
            for (int j = 0; j <= 7; j++) { float f = j / 7f, b = a + (rnd(i * 9 + j, 4) - 0.5f) * 0.6f, d = r * f * ease(t / 12f); m.point(cos(b) * d, 0.025f, sin(b) * d, 0.09f * (1 - 0.7f * f), alpha(j % 2 == 0 ? PLUM : WINE, fade)); }
            m.blade(SOFT, false, 0, 0.5f, -sin(a), 0, cos(a));
        }
        hoop(m, 0, 0.06f, 0, 0, 1, 0, r * ease(t / 10f), 0.09f, 0.05f, t * 0.01f, 40, PLUM, PINK, fade);
        ripple(m, 0, 0.12f, 0, 0, 1, 0, r, frac(t / 20f), PINK);
    }

    // ================================================================== Union Magic: Reflect Iris: tall mirrors turn round the mage, each showing an eye
    /** One mirror standing at x y z, its glass turned to {@code yaw} (PI/2 looks along +x), with the eye that is seen in it. */
    private static void mirror(MagicMesh m, float x, float y, float z, float size, float yaw, float open, float fade) {
        PaintFigure.rest();
        MIRROR.draw(m, x, y, z, size, yaw, 0, -99, 99, 0.1f, alpha(WHITE, fade));
        float fx = sin(yaw), fz = cos(yaw), out = 0.55f * size * 1.0f;
        for (int e = -1; e < 2; e += 2) {
            plane(m, x + fx * e * out * 1.6f, y + 17 * size, z + fz * e * out * 1.6f, fz, 0, -fx, 0, 1, 0);
            if ((m.eye(0) - x) * fx * e + (m.eye(2) - z) * fz * e > 0) eye(m, 6.4f * size, open, 0, 0, 3, fade);
        }
    }
    private void mirrors(MagicMesh m, float t, float dur, float r, float fade) {
        float R = r * 0.55f, spin = t * 0.03f;
        for (int k = 0; k < 8; k++) {
            float a = TAU * k / 8 + spin, rise = ease((t - k) / 9f), x = cos(a) * R, z = sin(a) * R, y = (rise - 1) * 1.6f + 0.35f + 0.14f * sin(t * 0.13f + k * 1.9f);
            if (rise < 0.04f) continue;
            mirror(m, x, y, z, 0.066f * (0.4f + 0.6f * rise), PI / 2 - a, ease((t - 8 - k) / 5f), fade);
            float g = frac(t / 18f + k / 8f);
            m.streak(SOFT, false, cos(a) * R, y + 2.4f * g, sin(a) * R, -sin(a) * 0.8f, 0.3f, cos(a) * 0.8f, 0.04f, alpha(PALE, 0), alpha(PALE, fade * sin(PI * g)));
        }
        plane(m, 0, 0.05f, 0, 1, 0, 0, 0, 0, 1);
        band(m, R * 0.96f, R, 0, TAU, 32, alpha(HOT, fade), alpha(PINK, fade), 1);
        float far = r * ease(t / 14f);
        for (int k = 0; k < 8; k++) {                                                // almond petals of sight out to the edge of the reach
            float a = TAU * k / 8 + spin + TAU / 16;
            for (int e = -1; e < 2; e += 2) {
                for (int i = 0; i <= 6; i++) { float f = i / 6f, b = a + e * 0.3f * sin(PI * f), d = mix(R, far, f); m.point(cos(b) * d, 0.06f, sin(b) * d, 0.07f * (0.4f + sin(PI * f)), alpha(k % 2 == 0 ? PINK : LILAC, fade)); }
                m.blade(SOFT, false, 0, 0.5f, -sin(a), 0, cos(a));
            }
        }
        ripple(m, 0, 0.15f, 0, 0, 1, 0, r, frac(t / 30f), LILAC);
    }
    /** The mirror that stands before the caught one. */
    private void pane(MagicMesh m, float t, float dur, float len, float fade) {
        float rise = ease(t / 5f);
        mirror(m, 0, -1.35f - (1 - rise) * 0.8f, 0, 0.066f * (0.5f + 0.5f * rise), PI / 2, ease((t - 3) / 5f), fade);
        for (int k = 0; k < 3; k++) { float q = frac(t / 12f + k / 3f); ripple(m, 0.2f + (len - 0.2f) * q, -0.15f, 0, 1, 0, 0, 1.3f, q * 0.9f + 0.05f, LILAC); }
        look(m, 0.15f, -0.2f, 0, len, 0, 0, 0.09f, LILAC, WHITE, fade * rise);
        hoop(m, 0, -1.4f, 0, 0, 1, 0, 0.9f * rise, 0.06f, 0.04f, t * 0.1f, 8, PLUM, HOT, fade);
    }
    /** The look caught and thrown on: a beam that bends off two shards of mirror. */
    private void refract(MagicMesh m, float t, float len, float fade) {
        float g = ease(t / 4f);
        float ax = len * 0.3f, ay = 1.2f, az = 1.3f, bx = len * 0.68f, by = -0.1f, bz = -1.2f;
        look(m, 0, 0, 0, ax, ay, az, 0.13f, PINK, WHITE, fade);
        if (g > 0.33f) look(m, ax, ay, az, bx, by, bz, 0.13f, LILAC, WHITE, fade);
        if (g > 0.66f) look(m, bx, by, bz, len, 0, 0, 0.13f, PINK, WHITE, fade);
        for (int i = 0; i < 2; i++) {
            faced(m, i == 0 ? ax : bx, i == 0 ? ay : by, i == 0 ? az : bz, t * 0.14f + i);
            band(m, 0, 0.55f * g, 0, TAU, 4, alpha(PEARL, fade), alpha(LILAC, fade), 2); band(m, 0.55f * g, 0.68f * g, 0, TAU, 4, alpha(GOLD, fade), alpha(GOLD, fade), 2);
            eye(m, 0.3f * g, 1, 0, 0, 0, fade);
        }
        glint(m, len, 0, 0, 1.0f * g, t * 0.2f, PINK, fade);
    }
    /** Reflect Refrain: the shards close in from every side and strike at once. */
    private void refrain(MagicMesh m, float t, float dur, float p, float fade) {
        float in = ease(t / 7f), after = clamp((t - 7) / (dur - 7)), r = t < 7 ? mix(4.2f, 1.8f, in) : 1.8f + 2.0f * ease(after);
        for (int i = 0; i < 9; i++) {
            float a = TAU * i / 9 + 0.2f, y = 0.1f + 1.5f * (rnd(i, 6) - 0.4f) + (t < 7 ? 0 : -0.8f * after * after), x = cos(a) * r, z = sin(a) * r;
            if (t < 9) look(m, x, y, z, x * (1 - in), y * (1 - in) + 0.1f * in, z * (1 - in), 0.13f, i % 2 == 0 ? PINK : LILAC, WHITE, fade);
            faced(m, x, y, z, a * 3 + t * (t < 7 ? 0.05f : 0.22f));
            float s = 0.95f - 0.3f * after;
            tri(m, -s * 0.55f, -s * 0.2f, s * 0.1f, -s * 0.75f, -s * 0.1f, s * 0.9f, s * 0.5f, s * 0.15f, 2, alpha(GOLD, fade), alpha(PINK, fade));
            tri(m, -s * 0.4f, -s * 0.16f, s * 0.08f, -s * 0.57f, -s * 0.07f, s * 0.66f, s * 0.36f, s * 0.12f, 3, alpha(LILAC, fade), alpha(PEARL, fade));
        }
        if (t >= 6) {
            float boom = ease((t - 6) / 5f);
            faced(m, 0, 0.2f, 0, 0);
            for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.5f, c = cos(a), s = sin(a), l = 3.8f * boom * (i % 2 == 0 ? 1 : 0.65f); tri(m, -s * 0.2f, c * 0.2f, s * 0.2f, -c * 0.2f, c * l, s * l, c * l, s * l, 4 + i * 0.1f, alpha(PEARL, fade * (1 - after)), alpha(PINK, fade * (1 - after))); }
            m.light(0, 0.2f, 0, 2.2f, PINK, 1 - after);
            ripple(m, 0, -0.9f, 0, 0, 1, 0, 3.2f, (t - 6) / 12f, LILAC);
        }
    }

    // ================================================================== All-Seeing Eye: one vast eye opens overhead and the country lies open
    private void allSeeing(MagicMesh m, float t, float dur, float p, float fade) {
        float in = ease(t / 8f), y = 2.55f, open = ease((t - 4) / 8f);
        faced(m, 0, y, 0, 0);
        for (int i = 0; i < 18; i++) {                                              // a crown of long rays behind it
            float a = TAU * i / 18 + t * 0.012f, c = cos(a), s = sin(a), r0 = 1.2f, r1 = (i % 2 == 0 ? 3.4f : 2.5f) * in;
            tri(m, c * r0 - s * 0.13f, s * r0 * 0.7f + c * 0.13f, c * r0 + s * 0.13f, s * r0 * 0.7f - c * 0.13f, c * r1, s * r1 * 0.7f, c * r1, s * r1 * 0.7f, -3, alpha(i % 2 == 0 ? BUTTER : PINK, fade), alpha(i % 2 == 0 ? GOLD : WINE, fade * 0.9f));
        }
        lids(m, 2.0f * (0.4f + 0.6f * in), 1.2f, open, 0.1f * sin(t * 0.2f), -0.05f, 0.74f, 0.34f, GOLD, 0xFFB02870, PLUM, PINK, PEARL, 9, fade);
        m.halo(0, y, 0, 1.0f, 4.4f, alpha(PINK, 0.4f * fade * in));
        for (int k = 0; k < 3; k++) { float q = clamp((t - 8 - k * 5) / 14f); ripple(m, 0, y, 0, m.eye(0), m.eye(1) - y, m.eye(2), 6.0f, q, k == 1 ? GOLD : PINK); }
        for (int i = 0; i < 8; i++) {                                               // the mage stands in the light of it
            float a = TAU * i / 8, q = frac(t / 14f + i / 8f);
            m.streak(SOFT, false, cos(a) * 0.95f, -1.2f + 2.6f * q, sin(a) * 0.95f, 0, 0.7f, 0, 0.05f, alpha(GOLD, 0), alpha(BUTTER, fade * sin(PI * q) * in));
        }
    }
    private void country(MagicMesh m, float t, float dur, float r, float fade) {
        float wave = ease(t / (dur * 0.5f)), R = r * wave;
        plane(m, 0, 0.06f, 0, 0, 0, 1, 1, 0, 0);                                    // the outline of the great eye drawn over the land
        for (int e = -1; e < 2; e += 2) {
            for (int i = 0; i <= 24; i++) { float s = -1 + i / 12f, u = s * R, v = e * R * 0.62f * curve(s), w = e * 0.3f * (0.25f + curve(s)); at(m, u, v, 1, alpha(HOT, fade)); at(m, u, v + w * 0.4f, 1, alpha(PINK, fade)); at(m, u, v + w * 0.42f, 1, alpha(PLUM, fade)); at(m, u, v + w * 1.4f, 1, alpha(PLUM, fade * 0.85f)); }
            m.net(MOON, false, 4);
        }
        band(m, R * 0.30f, R * 0.34f, 0, TAU, 40, alpha(GOLD, fade), alpha(BUTTER, fade), 1); band(m, R * 0.38f, R * 0.40f, 0, TAU, 40, alpha(PINK, fade), alpha(HOT, fade), 1);
        for (int e = -1; e < 2; e += 2) tri(m, 0, -R * 0.27f, 0, -R * 0.27f, e * R * 0.035f, 0, 0, R * 0.27f, 2, alpha(GOLD, fade), alpha(BUTTER, fade));
        hoop(m, 0, 0.3f, 0, 0, 1, 0, R, 0.12f, 0.2f, 0, 48, WINE, HOT, fade);
        small = true;
        for (int i = 0, n = m.some(12, 8); i < n; i++) {                            // little eyes ride the wave out, each on its pin of light
            float a = TAU * i / n + 0.1f, x = cos(a) * R, z = sin(a) * R, y = 1.9f + 0.5f * (i % 2) + 0.15f * sin(t * 0.3f + i);
            faced(m, x, y, z, 0); eye(m, 1.0f, ease((t - 4 - i * 0.4f) / 5f), 0, 0, 3, fade);
            point3(m, x, 0.3f, z, 0, y - 0.8f, 0, 0.09f, 0.3f, 0.3f, 1, 4, 0, PINK, PALE, fade * wave);
        }
        small = false;
        ripple(m, 0, 0.4f, 0, 0, 1, 0, r, frac(t / 18f), GOLD);
    }

    // ================================================================== Hypnotic Gaze: rings upon rings down the line, and a turning spiral that will not let go
    private void hypnotic(MagicMesh m, float t, float dur, float len) {
        float fade = 1 - smooth((t - dur + 8) / 8), in = ease(t / 6f), reach = 1.6f + (len - 1.6f) * ease(t / 9f);
        for (int i = 0; i < 7; i++) {
            float f = frac(t / 22f + i / 7f), x = mix(1.6f, len, f); if (x > reach) continue;
            float r = mix(1.0f, 1.9f, f) * (0.6f + 0.4f * sin(PI * Math.min(1, f * 0.9f + 0.1f)));
            plane(m, x, 0, 0, 0, 0, 1, 0, 1, 0);
            band(m, r * 0.82f, r, 0, TAU, 20, alpha(i % 2 == 0 ? PALE : PINK, fade), alpha(i % 2 == 0 ? HOT : WINE, fade), 0);
            band(m, r, r * 1.1f, 0, TAU, 20, alpha(PLUM, fade), alpha(PLUM, fade), 0);
        }
        float turn = -t * 0.22f;
        plane(m, len + 0.75f, 0.15f, 0, 0, 0, 1, 0, 1, 0);                            // the spiral stands behind the held one
        float R = 2.5f * ease((t - 5) / 8f);
        if (R > 0.05f) {
            band(m, R * 0.38f, R, 0, TAU, 28, alpha(INK, fade), alpha(PLUM, fade), -4);
            for (int k = 0; k < 3; k++) {
                for (int i = 0; i <= 26; i++) { float f = i / 26f, a = turn + TAU * k / 3 + f * 7.5f, q = R * (0.36f + 0.64f * f), w = R * 0.16f * sin(PI * Math.min(1, f * 0.85f + 0.08f)); at(m, cos(a) * q, sin(a) * q, -2 + k * 0.3f, alpha(f < 0.3f ? BUTTER : PALE, fade)); at(m, cos(a) * (q + w), sin(a) * (q + w), -2 + k * 0.3f, alpha(PINK, fade)); }
                m.net(MOON, false, 2);
            }
            band(m, R, R * 1.07f, 0, TAU, 28, alpha(HOT, fade), alpha(PINK, fade), 0);
        }
        float sway = 1.0f * sin(t * 0.21f);                                          // the eye that swings like a watch on a chain
        float ex = len - 0.2f, ey = 2.6f - 0.2f * sway * sway, ez = sway * 1.5f;
        m.point(len, 4.3f, 0, 0.03f, alpha(GOLD, fade * in)); m.point(ex, ey + 0.35f, ez, 0.04f, alpha(GOLD, fade * in)); m.ribbon(SOFT, false, 0, 0.5f);
        faced(m, ex, ey, ez, sway * 0.3f); eye(m, 1.15f * in, 1, sway * 0.18f, 0, 4, fade);
        for (int k = 0; k < 3; k++) hoop(m, len, -0.7f + 0.55f * k + 0.1f * sin(t * 0.3f + k * 2), 0, 0, 1, 0, 0.7f, 0.05f, 0.035f, t * (k % 2 == 0 ? 0.2f : -0.2f), 14, WINE, HOT, fade * ease((t - 7 - k * 2) / 6f));
    }

    // ================================================================== Dazzle Sweep: the gaze sweeps the cone like a scythe of light and leaves stars
    private void dazzle(MagicMesh m, float t, float dur, float len, float fade) {
        float go = smooth((t - 1) / (dur * 0.6f)), a = mix(-1.15f, 1.15f, go);
        for (int k = 0; k < 4; k++) {                                                  // the blade of the look and its afterimages
            float b = a - k * 0.17f; if (b < -1.16f) continue;
            float left = fade * (1 - 0.25f * k) * (1 - smooth((t - dur * 0.6f - 2 + k) / 5));
            for (int i = 0; i <= 5; i++) {
                float f = i / 5f, d = mix(1.6f, len, f), w = 0.015f + 0.085f * f * (i == 5 ? 0.3f : 1), y = -0.2f - 0.03f * k;
                for (int e = -1; e < 2; e++) m.node(cos(b + e * w) * d, y + (e == 0 ? 0.04f : 0), sin(b + e * w) * d, 0.2f + 0.15f * i, 0.4f + 0.2f * e, alpha(e == 0 ? (k == 0 ? WHITE : PALE) : k == 0 ? BUTTER : PINK, left));
            }
            m.net(MOON, false, 3);
            for (int i = 0; i <= 5; i++) {                                             // and it stands up like a blade
                float f = i / 5f, d = mix(1.6f, len, f), h = (0.04f + 0.85f * f * (float) Math.sqrt(f)) * (i == 5 ? 0.75f : 1) * (1 - 0.18f * k);
                m.node(cos(b) * d, -0.2f - h * 0.8f, sin(b) * d, 0.2f + 0.15f * i, 0.3f, alpha(PINK, left)); m.node(cos(b) * d, -0.2f, sin(b) * d, 0.2f + 0.15f * i, 0.45f, alpha(k == 0 ? WHITE : PALE, left)); m.node(cos(b) * d, -0.2f + h, sin(b) * d, 0.2f + 0.15f * i, 0.6f, alpha(k == 0 ? BUTTER : HOT, left));
            }
            m.net(MOON, false, 3);
            look(m, cos(b) * 1.5f, -0.1f, sin(b) * 1.5f, cos(b) * len, 0.1f, sin(b) * len, 0.11f, PINK, WHITE, left * (k == 0 ? 1 : 0.6f));
        }
        for (int i = 0; i < 11; i++) {                                                  // stars burst where it has passed
            float b = -1.1f + 0.22f * i; if (b > a) break;
            float born = 1 + dur * 0.6f * (i / 10f), age = t - born, d = len * (i % 2 == 0 ? 0.95f : 0.62f), s = (i % 2 == 0 ? 1.15f : 0.8f) * ease(age / 3f) * (1 - smooth((age - 7) / 7));
            glint(m, cos(b) * d, 0.3f + 0.5f * (i % 3), sin(b) * d, s * clamp(len(m.eye(0) - cos(b) * d, m.eye(1) - 0.3f, m.eye(2) - sin(b) * d) / 9f), age * 0.12f, i % 3 == 0 ? GOLD : PINK, fade);
        }
        for (int i = 0; i <= 14; i++) { float b = -1.15f + (a + 1.15f) * i / 14f; m.point(cos(b) * len, 0.05f, sin(b) * len, 0.16f, alpha(HOT, fade * 0.9f)); }
        m.ribbon(SOFT, false, 0, 0.5f);
        faced(m, 3.0f, 1.55f, 0, 0); eye(m, 0.65f, ease(t / 3f), mix(-0.22f, 0.22f, go), 0, 4, fade);      // the eye whose glance it is
    }

    // ================================================================== Silencing Gaze: a narrow dark gaze, and shut eyes stamped down the line
    private static void shutEye(MagicMesh m, float hw, float fade) {
        if (fade < 0.04f) return;
        float hh = hw * 0.9f;
        for (int i = 0; i <= 14; i++) {                                             // the closed lid: it sags, a downward bow
            float s = -1 + i / 7f, u = s * hw, c = curve(s);
            at(m, u, hh * 0.45f * c, 0, alpha(LILAC, fade)); at(m, u, hh * 0.3f * c, 0, alpha(VIOLET, fade)); at(m, u, -hh * 0.5f * c, 0, alpha(0xFF4A2890, fade));
        }
        m.net(MOON, false, 3);
        for (int i = 0; i <= 14; i++) { float s = -1 + i / 7f, c = curve(s), v = -hh * 0.5f * c, w = hw * 0.11f * (0.25f + c); at(m, s * hw * 1.04f, v + w * 0.4f, 2, alpha(PALE, fade)); at(m, s * hw * 1.04f, v, 2, alpha(INDIGO, fade)); at(m, s * hw * 1.04f, v - w, 2, alpha(INDIGO, fade)); }
        m.net(MOON, false, 3);
        for (int i = 0; i < 7; i++) {                                                // long lashes hang from it
            float s = -0.75f + 0.25f * i, u = s * hw, v = -hh * 0.52f * curve(s), w = hw * 0.055f;
            tri(m, u - w, v, u + w, v, u + s * hw * 0.3f, v - hw * 0.4f, u + s * hw * 0.31f, v - hw * 0.4f, 3, alpha(INDIGO, fade), alpha(VIOLET, fade));
        }
        for (int i = 0; i <= 14; i++) { float q = -1 + i / 7f, c = curve(q), v = hh * 0.6f * c + hw * 0.1f; at(m, q * hw * 1.05f, v, 1, alpha(INDIGO, fade)); at(m, q * hw * 1.05f, v + hw * 0.16f * c, 1, alpha(VIOLET, fade)); }      // the brow over it
        m.net(MOON, false, 2);
        for (int i = -1; i < 2; i++) {                                               // and three stitches hold it
            float u = i * hw * 0.42f, v = -hh * 0.5f * curve(i * 0.42f), a = hw * 0.11f, w = hw * 0.028f;
            tri(m, u - a - w, v + a, u - a + w, v + a, u + a - w, v - a, u + a + w, v - a, 5, alpha(PALE, fade), alpha(PALE, fade));
            tri(m, u + a - w, v + a, u + a + w, v + a, u - a - w, v - a, u - a + w, v - a, 6, alpha(PALE, fade), alpha(PALE, fade));
        }
    }
    private void silence(MagicMesh m, float t, float dur, float len, float fade) {
        float reach = 1.4f + (len - 1.4f) * ease(t / 7f);
        for (int e = -1; e < 2; e += 2) {
            look(m, 1.3f, -0.15f, e * 0.55f, reach, -0.15f, e * 0.55f, 0.11f, VIOLET, LILAC, fade);
            look(m, 1.3f, -0.17f, e * 0.33f, reach, -0.17f, e * 0.33f, 0.1f, INDIGO, VIOLET, fade);
        }
        for (float x = 4.0f, i = 0; x < len - 1.4f; x += 3.2f, i++) {                    // lips of the eye: closed, crossed out, one after another
            if (x > reach) break;
            float age = t - i * 1.3f - 2, snap = ease(age / 4f), h = mix(1.7f, 0.95f, snap);
            float side = i % 2 == 0 ? 0.5f : -0.5f;
            plane(m, x, 0.1f, side * 4.6f, sin(side), 0, cos(side), 0, 1, 0);           // left and right of the gaze in turn, turned a little inward
            shutEye(m, h, fade * snap);
            m.halo(x, 0.1f, side * 4.6f, 0.4f, h * 1.3f, alpha(VIOLET, 0.45f * fade * snap));
        }
        if (reach > len - 0.5f) {
            float snap = ease((t - 6) / 4f);
            faced(m, len - 0.5f, 0.2f, 0, 0); shutEye(m, mix(3.2f, 2.0f, snap), fade * snap);
            faced(m, len - 0.4f, 0.2f, 0, t * 0.05f); band(m, 2.45f, 2.68f, PI / 4, TAU, 4, alpha(VIOLET, fade), alpha(LILAC, fade), -2);
            for (int i = 0; i < 8; i++) { float a = TAU * i / 8, q = clamp((t - 7) / 8f); stone(m, len - 0.5f + 0.2f * cos(a * 3), 0.2f + sin(a) * (1.2f + 1.1f * q), cos(a) * (1.2f + 1.1f * q), 0.11f * (1 - q), t * 0.3f + i, t * 0.2f, INDIGO, LILAC); }
        }
    }

    // ================================================================== Watchful Circle: tall eyes stand round in a ring, each throwing a searching light inward
    private void watch(MagicMesh m, float t, float dur, float r, float fade) {
        for (int k = 0; k < 7; k++) {
            float a = TAU * k / 7 + 0.45f, up = ease((t - k) / 7f), x = cos(a) * r, z = sin(a) * r, y = 0.2f + 1.9f * up;
            if (up < 0.04f) continue;
            float sweep = a + 0.45f * sin(t * 0.13f + k * 2.1f), tx = cos(sweep) * r * 0.36f, tz = sin(sweep) * r * 0.36f;
            float blink = 1 - smooth(1 - Math.abs(frac((t + k * 11) / 36f) - 0.5f) * 18);
            for (int i = 0; i <= 4; i++) {                                            // the searchlight
                float f = i / 4f, px = mix(x, tx, f), py = mix(y, 0.12f, f), pz = mix(z, tz, f);
                m.point(px, py, pz, 0.1f + 0.75f * f, alpha(blend(HOT, PINK, f), fade * up * (0.62f - 0.34f * f)));
            }
            m.ribbon(SOFT, false, 0, 0.5f);
            plane(m, tx, 0.1f + k * 0.004f, tz, 1, 0, 0, 0, 0, 1); band(m, 0.55f, 0.75f, 0, TAU, 12, alpha(PINK, fade * up), alpha(PALE, fade * up), 0);
            plane(m, x, y, z, -sin(a), 0, cos(a), 0, 1, 0);
            lids(m, 0.9f, 0.62f, up * blink, -0.1f * sin(t * 0.13f + k * 2.1f), -0.08f, 0.42f, 0.4f, PINK, WINE, PLUM, HOT, PEARL, 5, fade);
            point3(m, x, 0.0f, z, 0, Math.max(0.1f, y - 0.75f), 0, 0.16f, 0.25f, 0.2f, 1, 4, a, PLUM, PINK, fade);
            m.halo(x, y, z, 0.6f, 1.3f, alpha(PINK, 0.25f * fade * up));
        }
        float R = r * ease(t / 9f);
        hoop(m, 0, 0.07f, 0, 0, 1, 0, R, 0.1f, 0.05f, 0, 40, PLUM, HOT, fade);
        hoop(m, 0, 0.07f, 0, 0, 1, 0, R * 0.82f, 0.04f, 0.03f, 0, 36, WINE, PINK, fade);
        ripple(m, 0, 0.14f, 0, 0, 1, 0, r, frac(t / 10f), HOT);
    }
}
