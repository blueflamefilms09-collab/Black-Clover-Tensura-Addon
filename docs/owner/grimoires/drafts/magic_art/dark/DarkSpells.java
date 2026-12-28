package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Dark Magic after Yami and Ichika: the materials of DarkFlow (black that swallows the light, a thin violet edge). Every cut has its own shape, plane and end. */
final class DarkSpells extends MagicArt {
    private static final String[] PAGES = {"avidya_slash", "black_hole", "dimension_slash", "death_thrust", "black_blade", "avidya_wild_slash", "black_moon", "iai_slash", "dimension_slash_equinox",
            "dark_cloak", "black_hole_collapse", "black_star", "deep_black_blade", "black_crescent_moon", "black_cocoon", "dusk", "avidya_blunt_strike", "black_blade_shadow_strike"};
    private static final int AVIDYA = 0, HOLE = 1, DIMENSION = 2, THRUST = 3, BLADE = 4, WILD = 5, MOON_SPELL = 6, IAI = 7, EQUINOX = 8, CLOAK = 9, COLLAPSE = 10, STAR = 11, DEEPBLADE = 12, CRESCENT = 13, COCOON = 14, DUSK = 15, BLUNT = 16, SHADOW = 17;
    private static final int BLACK = 0xFF07040D, INK = 0xFF150B26, DEEP = 0xFF3A1C78, VIOLET = 0xFF9A5CFF, PALE = 0xFFE6D4FF, VOID = 0xFF0B0418;
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure KATANA = new PaintFigure("dark_katana", KIT), SHEATH = new PaintFigure("dark_sheath", KIT);
    private static final float[] SEE = new float[10];
    private static final float SHEAR = 0.6f;
    @Override String[] pages() { return PAGES; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case AVIDYA -> avidya(m, t, dur, len, p);
            case DIMENSION -> dimension(m, t, dur, len, p);
            case EQUINOX -> equinox(m, t, dur, len, p);
            case THRUST -> thrust(m, t, dur, len, p);
            case WILD -> wild(m, t, dur, len, p);
            case IAI -> iai(m, t, dur, len, p);
            case DEEPBLADE -> deepBlade(m, t, dur, len, p);
            case CRESCENT -> crescentMoon(m, t, dur, len, p);
            case BLUNT -> blunt(m, t, dur, len, p);
            case SHADOW -> shadowStrike(m, t, dur, len, p);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case HOLE -> blackHole(m, t, dur, r);
            case MOON_SPELL -> blackMoon(m, t, dur, r);
            case COLLAPSE -> collapseZone(m, t, dur, r);
            case STAR -> blackStar(m, t, dur, r);
            case COCOON -> cocoon(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case DIMENSION -> shatter(m, t, dur, p);
            case EQUINOX -> daySplit(m, t, dur, p);
            case THRUST -> pierced(m, t, dur, p);
            case BLADE -> blackBlade(m, t, dur, p);
            case IAI -> iaiRing(m, t, dur, p);
            case CLOAK -> cloak(m, t, dur, p);
            case COLLAPSE -> collapseBurst(m, t, dur, p);
            case STAR -> starHit(m, t, dur, p);
            case CRESCENT -> moonSets(m, t, dur, p);
            case DUSK -> dusk(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ shared pieces
    /** Torn black smoke with violet in its edges. */
    private static void smoke(MagicMesh m, float x, float y, float z, float r, float turn, float left) {
        m.sprite(CLOUD, false, x, y, z, r * 1.12f, turn, alpha(DEEP, 0.55f * left)); m.sprite(CLOUD, false, x, y, z, r, turn + 0.3f, alpha(BLACK, 0.92f * left));
    }

    /** The edge of a blade of darkness along X, Y, Z (n points): a wide deep glow, a violet line, a pale hair. */
    private static void edge(MagicMesh m, int n, float half, float left) {
        if (left < 0.04f) return;
        for (int o = 0; o < 3; o++) {
            for (int i = 0; i < n; i++) { float f = i / (n - 1f); m.point(X[i], Y[i], Z[i], half * (o == 0 ? 3.2f : o == 1 ? 1 : 0.38f) * (0.12f + 0.88f * sin(PI * f)), alpha(o == 0 ? DEEP : o == 1 ? VIOLET : PALE, left * (o == 0 ? 0.65f : 1))); }
            m.ribbon(o == 0 ? SOFT : RIBBON, o == 2, o == 0 ? 0 : 2, 0.5f);
        }
    }

    /** A crescent of darkness: its front point at c, the horns along u, bulging toward w (unit, at right angles). {@code half} the angle of each horn, {@code thick} how deep it is at the front. */
    private static void crescent(MagicMesh m, float cx, float cy, float cz, float ux, float uy, float uz, float wx, float wy, float wz, float r, float half, float thick, float left) {
        if (left < 0.03f || r < 0.05f) return;
        float nx = uy * wz - uz * wy, ny = uz * wx - ux * wz, nz = ux * wy - uy * wx; int n = m.some(20, 9);
        for (int pass = 0; pass < 2; pass++) {
            float side = pass == 0 ? 0.16f : -0.16f;
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n, a = (2 * f - 1) * half, s = sin(a), c = cos(a), th = thick * (float) Math.pow(Math.max(0, sin(PI * f)), 0.8f);
                float rx = ux * s + wx * c, ry = uy * s + wy * c, rz = uz * s + wz * c, ox = cx - wx * r + rx * r, oy = cy - wy * r + ry * r, oz = cz - wz * r + rz * r;
                m.node(ox - rx * th, oy - ry * th, oz - rz * th, 0.4f, 0.4f, alpha(DEEP, left));
                m.node(ox - rx * th * 0.45f + nx * side * th, oy - ry * th * 0.45f + ny * side * th, oz - rz * th * 0.45f + nz * side * th, 0.4f, 0.4f, alpha(INK, left));
                m.node(ox, oy, oz, 0.4f, 0.4f, alpha(BLACK, left));
            }
            m.net(MOON, false, 3);
        }
        for (int i = 0; i <= 20; i++) { float a = (i / 10f - 1) * half, s = sin(a), c = cos(a), q = r * 1.008f; X[i] = cx - wx * r + (ux * s + wx * c) * q; Y[i] = cy - wy * r + (uy * s + wy * c) * q; Z[i] = cz - wz * r + (uz * s + wz * c) * q; }
        edge(m, 21, thick * 0.13f, left);
    }

    /** Black fire standing on the height y. */
    private static void flame(MagicMesh m, float x, float y, float z, float high, float half, float t, int seed, int top, float left) {
        if (high < 0.08f || left < 0.04f) return;
        for (int o = 0; o < 2; o++) {
            for (int q = 0; q <= 5; q++) { float f = q / 5f, b = 0.2f * high * f * sin(t * 0.38f + seed * 1.7f - f * 3.2f); m.point(x + b, y + high * f, z + 0.7f * b, half * (o == 0 ? 1 : 0.55f) * (0.75f + 1.05f * f - 1.75f * f * f), alpha(o == 0 ? top : BLACK, left * (1 - 0.6f * f * f))); }
            m.ribbon(LICK, false, 0.8f, t * 0.065f + seed * 0.37f + o * 0.2f);
        }
    }

    /** Black tongues that trail from a point back along -x. */
    private static void wake(MagicMesh m, float x, float y, float z, float back, float half, float t, int seed, float left) {
        if (back < 0.1f || left < 0.04f) return;
        for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= 8; i++) { float f = i / 8f, w = 0.14f * f * sin(f * 7 - t * 0.8f + seed); m.point(x - back * f, y + w, z + w * 0.6f, half * (o == 0 ? 1.7f : 1) * (1 - f * 0.9f), alpha(o == 0 ? DEEP : BLACK, left * (1 - f * f) * (o == 0 ? 0.75f : 1))); }
            m.ribbon(LICK, false, 1.4f, -t * 0.09f + seed * 0.3f);
        }
    }

    /** Yami's katana: the hands at h, the blade along d. */
    private static void katana(MagicMesh m, PaintFigure f, float hx, float hy, float hz, float dx, float dy, float dz, float size, float roll) {
        float l = Math.max(1e-4f, len(dx, dy, dz));
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, roll);
        f.draw(m, hx, hy, hz, size, (float) Math.atan2(dx, dz), -(float) Math.asin(dy / l), -99, 99, 0.1f, 0xFFFFFFFF);
    }

    /** Darkness gathered round a blade and grown past it: a long flat black body from the foot along d, violet on both edges. */
    private static void darkBlade(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float long_, float half, float t, float left) {
        float l = Math.max(1e-4f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l; if (long_ < 0.1f || left < 0.03f) return;
        axes(dx, dy, dz); float sx = F[3], sy = F[4], sz = F[5];
        m.facing(x + dx * long_ * 0.5f, y + dy * long_ * 0.5f, z + dz * long_ * 0.5f, SEE);                  // its flat side always turns to you
        float px = dy * SEE[2] - dz * SEE[1], py = dz * SEE[0] - dx * SEE[2], pz = dx * SEE[1] - dy * SEE[0]; float q = len(px, py, pz); if (q > 0.05f) { sx = px / q; sy = py / q; sz = pz / q; }
        int n = 14;
        for (int i = 0; i <= n; i++) {
            float f = i / (float) n, w = half * (0.55f + 0.45f * ease(f * 4)) * (1 - f * f * f) * (1 + 0.16f * sin(f * 17 - t * 0.9f)), bow = 0.35f * half * f * f;
            float mx = x + dx * long_ * f + sx * bow, my = y + dy * long_ * f + sy * bow, mz = z + dz * long_ * f + sz * bow;
            m.node(mx - sx * w, my - sy * w, mz - sz * w, 0.4f, 0.4f, alpha(DEEP, left)); m.node(mx, my, mz, 0.4f, 0.4f, alpha(BLACK, left)); m.node(mx + sx * w * 1.15f, my + sy * w * 1.15f, mz + sz * w * 1.15f, 0.4f, 0.4f, alpha(INK, left));
        }
        m.net(MOON, false, 3);
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i <= n; i++) { float f = i / (float) n, w = half * (0.55f + 0.45f * ease(f * 4)) * (1 - f * f * f) * (1 + 0.16f * sin(f * 17 - t * 0.9f)), bow = 0.35f * half * f * f; w *= side > 0 ? 1.15f : 1; X[i] = x + dx * long_ * f + sx * (bow + side * w); Y[i] = y + dy * long_ * f + sy * (bow + side * w); Z[i] = z + dz * long_ * f + sz * (bow + side * w); }
            edge(m, n + 1, half * 0.16f, left);
        }
        for (int i = 0, k = m.some(9, 4); i < k; i++) {                                                     // black fire off its back
            float f = frac(rnd(i, 3) + t * 0.035f), w = half * (1 - f * f);
            m.sprite(LICK, false, x + dx * long_ * f - sx * w, y + dy * long_ * f - sy * w + 0.2f * frac(t * 0.05f + i), z + dz * long_ * f - sz * w, half * 0.9f * sin(PI * clamp(f + 0.05f)), 0.5f * sin(i + t * 0.2f), alpha(i % 3 == 0 ? DEEP : BLACK, left));
        }
    }

    /** A jagged tear in space lying in the plane of x = at, its long axis (0, ay, az): a deep violet inside with stars, torn violet lips. */
    private static void tear(MagicMesh m, float at, float cy, float cz, float ay, float az, float halfLong, float wide, float t, int seed, float left) {
        if (left < 0.03f || wide < 0.01f) return;
        float ey = -az, ez = ay; int n = m.some(18, 10);
        for (int i = 0; i <= n; i++) {
            float f = i / (float) n, u = (2 * f - 1) * halfLong, w = wide * (float) Math.pow(Math.max(0, sin(PI * f)), 0.9f), j = (rnd(i, seed) - 0.5f) * 0.55f * wide, k = (rnd(i, seed + 5) - 0.5f) * 0.55f * wide;
            float y = cy + ay * u, z = cz + az * u;
            m.node(at + SHEAR * (z - cz), y + ey * (w + j), z + ez * (w + j), 0.4f, 0.4f, alpha(DEEP, left)); m.node(at + SHEAR * (z - cz) + 0.25f * wide, y, z, 0.4f, 0.4f, alpha(VOID, left)); m.node(at + SHEAR * (z - cz), y - ey * (w + k), z - ez * (w + k), 0.4f, 0.4f, alpha(DEEP, left));
        }
        m.net(MOON, false, 3);
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i <= n; i++) { float f = i / (float) n, u = (2 * f - 1) * halfLong, w = wide * (float) Math.pow(Math.max(0, sin(PI * f)), 0.9f) + (rnd(i, side > 0 ? seed : seed + 5) - 0.5f) * 0.55f * wide * sin(PI * f); Z[i] = cz + az * u + ez * w * side; X[i] = at - 0.02f + SHEAR * (Z[i] - cz); Y[i] = cy + ay * u + ey * w * side; }
            edge(m, n + 1, Math.min(0.14f, 0.05f + wide * 0.12f), left);
        }
        for (int i = 0, k = m.some(16, 6); i < k; i++) {                                                    // stars far inside
            float f = 0.12f + 0.76f * rnd(i, seed + 9), u = (2 * f - 1) * halfLong, w = wide * sin(PI * f) * (rnd(i, seed + 11) - 0.5f) * 1.5f;
            m.sprite(SPARK, true, at - 0.04f + SHEAR * (az * u + ez * w), cy + ay * u + ey * w, cz + az * u + ez * w, 0.07f + 0.11f * rnd(i, 7), 0, alpha(PALE, left * (0.6f + 0.4f * sin(t * 0.8f + i))));
        }
    }

    // ------------------------------------------------------------------ Avidya Slash: one wide flying wing of darkness that drinks the spells it passes
    private static void avidya(MagicMesh m, float t, float dur, float len, float p) {
        float head = mix(1.9f, len, clamp(t / dur)), grow = 0.3f + 0.7f * ease(t / 4), left = 1 - smooth((t - 0.8f * dur) / (0.2f * dur)), r = 3.3f * p * grow;
        float cy = 0.5f * ease(t / 4), ux = 0, uy = 0.34f, uz = 0.94f, wx = 0.48f, wy = 0.825f, wz = -0.298f;
        crescent(m, head, cy, 0, ux, uy, uz, wx, wy, wz, r, 1.25f, 1.45f * p * grow, left);
        for (int k = -2; k <= 2; k++) { float a = k * 0.55f, s = sin(a) * r, c = (cos(a) - 1) * r; wake(m, head + wx * c - 0.25f, cy + uy * s + wy * c, uz * s + wz * c, Math.min(4.5f * p, head - 1.7f), 0.17f * p * (1 - 0.18f * Math.abs(k)), t, k + 3, left); }
        for (int i = 0, n = m.some(18, 7); i < n; i++) {                                                    // what it swallows
            float k = frac(t * 0.11f + rnd(i, 2)), a = i * 2.4f, d = 2.4f * p * (1 - k) * (1 - k) + 0.1f, y = cy + sin(a) * d, z = cos(a) * d * 1.3f;
            m.streak(SPARK, true, head + 0.6f * (1 - k), y, z, -0.2f, -sin(a) * 0.55f * (1 - k), -cos(a) * 0.65f * (1 - k), 0.09f * p, alpha(PALE, left * k), alpha(VIOLET, 0));
        }
        if (t < 5) m.halo(1.9f, 0, 0, 0.3f, 1.1f * p, alpha(VIOLET, 0.5f * (1 - t / 5)));
    }

    // ------------------------------------------------------------------ Black Hole: a small round hole that drags coloured spells in and pulls them into threads
    private static void blackHole(MagicMesh m, float t, float dur, float r) {
        float come = ease(t / 7), left = 1 - smooth((t - dur + 7) / 7), on = come * left; if (on < 0.02f) return;
        float y = 2.1f, rad = 1.7f * come * (0.4f + 0.6f * left);
        m.halo(0, y, 0, 0.9f, rad * 3.0f, alpha(VIOLET, 0.75f * on));
        for (int i = 0; i < 2; i++) disk(m, 0, y, 0, rad * 1.18f, rad * 2.5f, t * (0.16f + 0.05f * i) + i * 2.1f, 0.34f - 0.16f * i, 0.2f - 0.3f * i, on * (i == 0 ? 1 : 0.7f));
        m.globe(MOON, false, 0, y, 0, rad, t * 0.05f, 0xFF020104, EVEN);
        rimRing(m, 0, y, 0, rad * 1.03f, 0.07f, on);
        for (int i = 0, n = m.some(10, 5); i < n; i++) {                                                    // spells of every colour, stretched as they fall in
            float k = frac(t * 0.028f + i / (float) n), a0 = i * 2.4f, high = (rnd(i, 4) - 0.35f) * 2.2f;
            int c = i % 4 == 0 ? 0xFFFF7A1E : i % 4 == 1 ? 0xFF2FB4FF : i % 4 == 2 ? 0xFF64E86A : 0xFFFFD23C;
            for (int o = 0; o < 2; o++) {
                for (int j = 0; j <= 7; j++) { float g = clamp(k - j * 0.035f), q = mix(r * 0.95f, rad * 0.7f, g * g * (2 - g)), a = a0 + g * g * 4.5f + t * 0.02f; m.point(cos(a) * q, y + high * (1 - g) * (1 - g), sin(a) * q, (o == 0 ? 0.45f : 0.2f) * (1 - j / 8f) * (0.5f + 0.5f * (1 - g * g)), alpha(o == 0 ? c : blend(c, 0xFFFFFFFF, 0.55f), on * smooth(k * 5) * (1 - smooth((g - 0.85f) / 0.15f)))); }
                m.ribbon(o == 0 ? SOFT : RIBBON, o == 1, o == 0 ? 0 : 1, 0.5f);
            }
        }
        float pull = frac(t * 0.04f); m.ring(0, mix(r, r * 0.2f, pull) - 0.35f, alpha(DEEP, 0)); m.ring(0, mix(r, r * 0.2f, pull), alpha(DEEP, on * (1 - pull))); m.ring(0, mix(r, r * 0.2f, pull) + 0.08f, alpha(DEEP, 0)); m.turned(SOFT, false, 0, 0.04f, 0, 0, 1, 0, 30, 0, 0, 0.5f, 0.5f, 0, EVEN);
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, 2.2f * come, 0, alpha(BLACK, 0.8f * on));
    }

    /** A flat ring of light and dark that turns round a hole, tipped by lean/roll. */
    private static void disk(MagicMesh m, float x, float y, float z, float r0, float r1, float spin, float lean, float roll, float left) {
        int n = m.some(32, 14);
        for (int i = 0; i <= n; i++) {
            float a = TAU * i / n, c = cos(a), s = sin(a), arm = 0.5f + 0.5f * sin(3 * a - spin * 2.2f);
            for (int k = 0; k < 3; k++) { float q = k == 0 ? r0 : k == 1 ? mix(r0, r1, 0.3f) : r1 * (0.82f + 0.18f * arm); m.node(x + c * q, y + s * q * lean + c * q * roll, z + s * q, a * 0.8f - spin * 0.3f, k * 0.45f, alpha(k == 0 ? PALE : k == 1 ? blend(DEEP, VIOLET, arm) : BLACK, left * (k == 2 ? 0.75f : 1))); }
        }
        m.net(RIBBON, false, 3);
    }

    /** A thin violet outline round a ball, turned to the eye. */
    private static void rimRing(MagicMesh m, float x, float y, float z, float r, float half, float left) {
        m.facing(x, y, z, SEE);
        for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= 26; i++) { float a = TAU * i / 26, c = cos(a) * r, s = sin(a) * r; m.point(x + SEE[3] * c + SEE[6] * s + SEE[0] * 0.05f, y + SEE[4] * c + SEE[7] * s + SEE[1] * 0.05f, z + SEE[5] * c + SEE[8] * s + SEE[2] * 0.05f, half * (o == 0 ? 2.6f : 0.6f), alpha(o == 0 ? VIOLET : PALE, left * (o == 0 ? 0.7f : 1))); }
            m.ribbon(SOFT, o == 1, 0, 0.5f);
        }
    }

    // ------------------------------------------------------------------ Dimension Slash: a tall downward cut that flies out, then space itself opens on a slant
    private static void dimension(MagicMesh m, float t, float dur, float len, float p) {
        float go = ease(t / 6), head = mix(1.9f, len, go), r = 1.9f * p, cutLeft = 1 - smooth((t - 6) / 6);
        float fall = 1 - ease(t / 3);                                                                       // it comes down out of the raised blade
        crescent(m, head, 1.1f + 2.2f * fall, 0.4f, 0, 0.6f, 0.8f, 0.6f, 0.64f, -0.48f, 1.25f * r * (0.55f + 0.45f * ease(t / 4)), 1.15f, 0.85f * p, cutLeft);
        float open = ease((t - 3) / 4) * (1 - smooth((t - 0.72f * dur) / (0.26f * dur)));
        tear(m, len * 0.62f, 0.95f, 0, 0.82f, 0.57f, 2.7f * p * ease((t - 2) / 4), 1.25f * p * open, t, 4, 1 - smooth((t - 0.9f * dur) / (0.1f * dur)));
        float seam = 1 - smooth((t - 9) / 8);
        if (seam > 0.03f) { for (int i = 0; i <= 12; i++) { float f = i / 12f; X[i] = mix(1.9f, head, f); Y[i] = -0.05f; Z[i] = 0; } edge(m, 13, 0.2f * p, seam); }
        for (int i = 0; i < 6 && open > 0.05f; i++) {                                                       // cracks running out of the tear
            float u = (i - 2.5f) * 0.62f * p, side = i % 2 == 0 ? 1 : -1, y = 0.95f + 0.82f * u, z = 0.57f * u;
            crack(m, len * 0.62f + SHEAR * z - 0.05f, y, z, SHEAR * 0.82f * side, -0.57f * side + (rnd(i, 3) - 0.5f), 0.82f * side, (1.0f + rnd(i, 5)) * p * ease((t - 4) / 3), i, open);
        }
    }

    /** A crack in the air: a broken black line with a violet rim, from a point along a direction. */
    private static void crack(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float long_, int seed, float left) {
        if (long_ < 0.1f || left < 0.04f) return;
        float l = Math.max(1e-4f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l;
        for (int i = 0; i <= 5; i++) { float f = i / 5f, j = i == 0 ? 0 : 0.3f * long_; X[i] = x + dx * long_ * f + (rnd(i, seed) - 0.5f) * j; Y[i] = y + dy * long_ * f + (rnd(i, seed + 7) - 0.5f) * j; Z[i] = z + dz * long_ * f + (rnd(i, seed + 13) - 0.5f) * j; }
        for (int o = 0; o < 2; o++) { for (int i = 0; i <= 5; i++) m.point(X[i], Y[i], Z[i], (o == 0 ? 0.15f : 0.07f) * (1 - i / 6f), alpha(o == 0 ? VIOLET : BLACK, left)); m.ribbon(o == 0 ? SOFT : RIBBON, false, 0, 0.5f); }
    }

    /** At the far end of the Dimension Slash: the sky there breaks like glass. */
    private static void shatter(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, out = ease(e * 1.5f), left = 1 - smooth((e - 0.6f) / 0.4f);
        m.facing(0, 0, 0, SEE);
        for (int i = 0, n = m.some(14, 7); i < n; i++) {
            float a = i * TAU / n + 0.3f * rnd(i, 2), d = p * (0.25f + 1.9f * out * (0.5f + 0.7f * rnd(i, 3))), u = cos(a) * d, v = sin(a) * d - 0.6f * p * e * e;
            float x = SEE[3] * u + SEE[6] * v, y = SEE[4] * u + SEE[7] * v, z = SEE[5] * u + SEE[8] * v, s = p * (0.95f + 0.8f * rnd(i, 4)) * (1 - 0.4f * e), turn = a + e * 4 * (rnd(i, 6) - 0.5f);
            float ax = SEE[3] * cos(turn) + SEE[6] * sin(turn), ay = SEE[4] * cos(turn) + SEE[7] * sin(turn), az = SEE[5] * cos(turn) + SEE[8] * sin(turn);
            point3(m, x, y, z, ax * s * 1.7f, ay * s * 1.7f, az * s * 1.7f, s * 0.42f, 0.02f, 0.3f, 0.12f, 3, 0.6f, VOID, DEEP, left);
            X[0] = x; Y[0] = y; Z[0] = z; X[1] = x + ax * s * 0.9f; Y[1] = y + ay * s * 0.9f; Z[1] = z + az * s * 0.9f; X[2] = x + ax * s * 1.7f; Y[2] = y + ay * s * 1.7f; Z[2] = z + az * s * 1.7f;
            edge(m, 3, 0.16f, left);
        }
        ripple(m, 0, 0, 0, SEE[0], SEE[1], SEE[2], 3.4f * p, clamp(e * 1.7f), VIOLET);
        for (int i = 0; i < 8; i++) { float a = i * 0.8f + 0.4f; crack(m, 0, 0, 0, SEE[3] * cos(a) + SEE[6] * sin(a), SEE[4] * cos(a) + SEE[7] * sin(a), SEE[5] * cos(a) + SEE[8] * sin(a), p * 3.8f * (0.6f + 0.6f * rnd(i, 8)) * ease(e * 4), i * 5 + 1, 1 - smooth((e - 0.4f) / 0.5f)); }
        m.light(0, 0, 0, 1.3f * p * (1 - e) * (1 - e), VIOLET, 1 - e);
    }

    // ------------------------------------------------------------------ Equinox: the whole horizon is cut, night below and a pale day above, and three blades run far out
    private static void equinox(MagicMesh m, float t, float dur, float len, float p) {
        float open = ease((t - 1) / 4) * (1 - smooth((t - 0.7f * dur) / (0.3f * dur))), at = 8f, wide = 3.2f * p * ease(t / 4), y = 0.25f;
        if (wide > 0.1f) {
            tear(m, at, y, 0, 0, 1, wide, 0.36f * p * open, t, 12, 1 - smooth((t - 0.9f * dur) / (0.1f * dur)));
            float glow = open * (1 - 0.4f * smooth(t / dur));
            for (int side = -1; side <= 1; side += 2) {                                                     // day above, night below
                for (int i = 0; i <= 16; i++) {
                    float f = i / 16f, u = (2 * f - 1) * wide, lens = open * sin(PI * f), wob = (i % 2 == 0 ? 1.45f : 0.5f) * (0.92f + 0.08f * sin(i * 0.8f + t * 0.3f)), x = at + 0.05f + SHEAR * u;
                    m.node(x, y + side * 0.3f * p * lens, u, 0.4f, 0.4f, alpha(side > 0 ? 0xFFFFF4FF : BLACK, glow)); m.node(x, y + side * 0.8f * p * lens * wob, u, 0.4f, 0.4f, alpha(side > 0 ? 0xFFD9B8FF : BLACK, glow * 0.85f)); m.node(x, y + side * 1.35f * p * lens * wob, u * 0.93f, 0.4f, 0.4f, alpha(side > 0 ? VIOLET : DEEP, 0));
                }
                m.net(MOON, false, 3);
            }
        }
        float head = mix(1.9f, len, ease(t / 11)), left = 1 - smooth((t - 0.6f * dur) / (0.3f * dur));
        for (int k = -1; k <= 1; k++) {
            float yaw = k * 0.105f, x = head * cos(yaw), z = head * sin(yaw), lean = 0.6f * k, r = (k == 0 ? 1.8f : 1.15f) * p * (0.5f + 0.5f * ease(t / 6));
            crescent(m, x, 0.5f, z, 0, cos(lean), sin(lean), 1, 0, 0, r, 1.3f, r * 0.32f, left);
            if (k != 0) { for (int i = 0; i <= 12; i++) { float f = i / 12f; X[i] = mix(at, x, f); Y[i] = y; Z[i] = mix(at * sin(yaw), z, f); } edge(m, 13, 0.07f * p, left); }
        }
        for (int i = 0, n = m.some(24, 8); i < n; i++) { float k = frac(t * 0.06f + rnd(i, 3)), u = (rnd(i, 5) - 0.5f) * 2 * wide; m.streak(SPARK, true, at - 0.1f, y + (i % 2 == 0 ? k : -k) * 1.3f * p * 0.6f, u, 0, i % 2 == 0 ? 0.3f : -0.3f, 0, 0.05f, alpha(VIOLET, 0), alpha(PALE, open * (1 - k))); }
    }

    /** The end of Equinox: a great cross of cut space, one half light and one half dark. */
    private static void daySplit(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, grow = ease(e * 3), left = 1 - smooth((e - 0.55f) / 0.45f);
        m.facing(0, 0, 0, SEE);
        float up = 0.55f * p;
        for (int half = -1; half <= 1; half += 2) {                                                         // a sun of two halves: day over, night under
            for (int i = 0; i <= 20; i++) { float a = half * PI * i / 20, c = cos(a) * 1.05f * p * grow, d = sin(a) * 1.05f * p * grow, b = -0.15f, x = SEE[3] * c + SEE[6] * d + SEE[0] * b, y = up + SEE[4] * c + SEE[7] * d + SEE[1] * b, z = SEE[5] * c + SEE[8] * d + SEE[2] * b;
                m.node(SEE[0] * b, up + SEE[1] * b, SEE[2] * b, 0.4f, 0.4f, alpha(half > 0 ? 0xFFFFF4FF : BLACK, left)); m.node(x, y, z, 0.4f, 0.4f, alpha(half > 0 ? 0xFFC7A0FF : VOID, left)); }
            m.net(MOON, false, 2);
        }
        rimRing(m, 0, up, 0, 1.08f * p * grow, 0.09f * p, left);
        for (int k = 0; k < 2; k++) {
            float a = k == 0 ? 0.0f : 1.5708f, q = (k == 0 ? 3.4f : 2.6f) * p * grow, cx = SEE[3] * cos(a) + SEE[6] * sin(a), cy = SEE[4] * cos(a) + SEE[7] * sin(a), cz = SEE[5] * cos(a) + SEE[8] * sin(a);
            for (int i = 0; i <= 14; i++) { float f = (i / 7f - 1) * q; X[i] = cx * f; Y[i] = up + cy * f; Z[i] = cz * f; }
            edge(m, 15, (k == 0 ? 0.2f : 0.12f) * p, left);
            for (int s = -1; s <= 1; s += 2) point3(m, 0, up, 0, cx * q * s, cy * q * s, cz * q * s, 0.17f * p * left, 0.17f * p * left, 0.1f, 0.4f, 4, t * 0.1f, VOID, INK, left);
        }
        for (int i = 0, n = m.some(20, 9); i < n; i++) { float d = p * (1.0f + 2.4f * ease(e)) * (0.5f + 0.6f * rnd(i, 3)), dx = way(i, n, 0), dy = way(i, n, 1), dz = way(i, n, 2); m.streak(STREAK, false, dx * d, dy * d, dz * d, dx * 0.9f * p, dy * 0.9f * p, dz * 0.9f * p, 0.11f * p, alpha(i % 2 == 0 ? BLACK : VIOLET, left), alpha(PALE, 0)); }
        ripple(m, 0, 0, 0, 0, 1, 0, 3.6f * p, clamp(e * 1.3f), VIOLET); sparks(m, 0, 0, 0, 2.8f * p, e, 24, 11, PALE, VIOLET);
    }

    // ------------------------------------------------------------------ Death Thrust: all the dark is drawn into the point of the sword, then one needle goes through
    private static void thrust(MagicMesh m, float t, float dur, float len, float p) {
        float wind = 0.24f * dur, k = clamp(t / wind), go = ease((t - wind) / 3), left = 1 - smooth((t - 0.74f * dur) / (0.26f * dur));
        float gx = 1.55f + 0.6f * go - 0.3f * (1 - go) * k, gy = -0.42f, gz = 0.55f - 0.3f * go, dx = 1, dy = 0.15f - 0.07f * go, dz = -0.2f + 0.1f * go;
        if (left > 0.3f) katana(m, KATANA, gx, gy, gz, dx, dy, dz, 0.055f, 0.6f);
        float tx = gx + 1.25f, ty = gy + 0.18f, tz = gz - 0.24f;
        if (t < wind + 1) {
            for (int i = 0, n = m.some(26, 10); i < n; i++) { float f = frac(k * 1.2f + rnd(i, 4)), d = 2.3f * (1 - f) + 0.08f; m.streak(STREAK, false, tx + way(i, n, 0) * d * 0.5f, ty + way(i, n, 1) * d, tz + way(i, n, 2) * d, way(i, n, 0) * 0.3f, way(i, n, 1) * 0.6f, way(i, n, 2) * 0.6f, 0.05f, alpha(VIOLET, k * f), alpha(BLACK, 0)); }
            for (int i = 0; i < 3; i++) { float f = frac(k * 1.5f + i / 3f); ripple(m, tx, ty, tz, 1, 0, 0, 2.6f * (1 - f) + 0.1f, 0.3f + 0.3f * f, VIOLET); }
            m.halo(tx, ty, tz, 0.4f, 0.4f + 1.1f * k, alpha(VIOLET, 0.9f * k)); m.orb(MOON, false, tx, ty, tz, 0.13f * k, 0, BLACK, EVEN, 10);
        }
        if (go <= 0) return;
        float head = mix(tx, len, go), lx = head - tx, thin = left * (0.5f + 0.5f * left);
        for (int o = 0; o < 2; o++) { for (int i = 0; i <= 10; i++) { float f = i / 10f; m.point(tx + lx * f, ty * (1 - f), tz * (1 - f), p * (o == 0 ? 1.6f : 0.55f) * sin(PI * (0.04f + 0.92f * f)) * thin, alpha(o == 0 ? VIOLET : PALE, left * (o == 0 ? 0.55f : 1))); } m.ribbon(SOFT, o == 1, 0, 0.5f); }
        point3(m, tx, ty, tz, lx, -ty, -tz, 0.6f * p * thin, 0.06f, 0.82f, 0.7f, 6, t, VOID, INK, left);                  // the needle
        for (int o = 0; o < 3; o++) {                                                                       // wound tight round it
            for (int i = 0; i <= 22; i++) { float f = i / 22f, a = o * TAU / 3 + f * 13 - t * 1.4f, q = p * 0.8f * (1 - f) * thin + 0.03f; m.point(tx + lx * f, ty * (1 - f) + cos(a) * q, tz * (1 - f) + sin(a) * q, p * 0.16f * sin(PI * (0.05f + 0.9f * f)), alpha(o == 0 ? VIOLET : BLACK, left)); }
            m.ribbon(LICK, false, 2, -t * 0.1f);
        }
        float h = t - wind;
        for (int i = 0; i < 4; i++) {                                                                       // the air bursts in rings along it
            float x = mix(tx + 0.8f, len, i / 3.6f), e = clamp((h - i * 0.7f) / (0.45f * dur)); if (x > head + 0.1f || e <= 0 || e >= 1) continue;
            float q = p * (1.35f + 0.4f * i) * (0.4f + 1.4f * ease(e)), f = (x - tx) / Math.max(0.1f, len - tx), cy = ty * (1 - f), cz = tz * (1 - f);
            m.ring(0, q * 0.66f, alpha(BLACK, 0)); m.ring(0.2f * p, q * 0.92f, alpha(BLACK, 1 - e)); m.ring(0, q * 1.08f, alpha(VIOLET, 1 - e)); m.ring(-0.04f, q * 1.14f, alpha(VIOLET, 0));
            m.turned(SOFT, false, x, cy, cz, 1, 0, 0, 26, 0, 0, 0.5f, 0.5f, 0, EVEN);
        }
    }

    /** What the thrust leaves in what it went through: a round hole with everything thrown out of it. */
    private static void pierced(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, out = ease(e * 4), left = 1 - smooth((e - 0.45f) / 0.55f); p *= 2.0f;
        m.facing(0, 0, 0, SEE);
        float hr = p * 0.85f * out * (1 - 0.7f * smooth((e - 0.3f) / 0.7f));
        for (int i = 0, n = m.some(13, 7); i < n; i++) {
            float a = i * TAU / n + rnd(i, 1) * 0.3f, c = cos(a), s = sin(a), cx = SEE[3] * c + SEE[6] * s, cy = SEE[4] * c + SEE[7] * s, cz = SEE[5] * c + SEE[8] * s, q = p * (1.3f + 1.6f * rnd(i, 2)) * out;
            point3(m, cx * hr * 0.8f, cy * hr * 0.8f, cz * hr * 0.8f, cx * q, cy * q, cz * q, 0.2f * p * left, 0.14f * p * left, 0.12f, 0.35f, 4, i, VOID, INK, left);
            m.streak(SPARK, true, cx * q * 0.9f, cy * q * 0.9f, cz * q * 0.9f, cx * 0.6f * p, cy * 0.6f * p, cz * 0.6f * p, 0.06f * p, alpha(PALE, left), alpha(VIOLET, 0));
        }
        if (hr > 0.05f) { m.sign(SOFT, false, SEE[0] * 0.1f, SEE[1] * 0.1f, SEE[2] * 0.1f, SEE[0], SEE[1], SEE[2], hr * 1.5f, 0, alpha(BLACK, left)); m.orb(MOON, false, 0, 0, 0, hr * 0.62f, 0, 0xFF020104, EVEN, 16); rimRing(m, 0, 0, 0, hr, 0.08f * p, left); }
        ripple(m, 0, 0, 0, SEE[0], SEE[1], SEE[2], 2.9f * p, clamp(e * 2), VIOLET); ripple(m, 0, 0, 0, SEE[0], SEE[1], SEE[2], 2.0f * p, clamp((e - 0.12f) * 2), PALE);
        m.light(0, 0, 0, 1.4f * p * (1 - e) * (1 - e), VIOLET, 1 - e);
    }

    // ------------------------------------------------------------------ Black Blade: the sword is raised overhead and darkness climbs into it and lengthens it
    private static void blackBlade(MagicMesh m, float t, float dur, float p) {
        float rise = ease(t / 6), grow = ease((t - 5) / 8), left = 1 - smooth((t - 0.78f * dur) / (0.22f * dur)), s = 0.75f + 0.55f * p;
        float gy = mix(1.45f, 1.75f, rise);
        if (left > 0.25f) katana(m, KATANA, 0, gy, 0, 0.001f, 1, 0, 0.042f * s, 0.9f + t * 0.02f);
        darkBlade(m, 0, gy + 0.2f, 0, 0, 1, 0, (0.8f + 1.9f * grow) * s, (0.13f + 0.2f * grow) * s, t, left * rise);
        for (int o = 0; o < 4; o++) {                                                                       // the dark climbs round the body into the blade
            float up = ease(t / 9);
            for (int pass = 0; pass < 2; pass++) {
                for (int i = 0; i <= 18; i++) { float f = clamp(i / 18f * up + 0.3f * smooth((t - 9) / 9)), a = o * TAU / 4 + f * 5.5f - t * 0.25f, q = (1.25f - 1.15f * f * f) * s; m.point(cos(a) * q, mix(-0.98f, gy + 0.5f, f), sin(a) * q, (pass == 0 ? 0.16f : 0.11f) * s * sin(PI * (0.05f + 0.9f * i / 18f)), alpha(pass == 0 ? VIOLET : BLACK, left * (1 - 0.7f * smooth((t - 14) / 6)))); }
                m.ribbon(LICK, false, 1.5f, -t * 0.1f + o * 0.3f);
            }
        }
        ripple(m, 0, -0.95f, 0, 0, 1, 0, 2.4f * s, clamp(t / 12), VIOLET);
        for (int i = 0, n = m.some(14, 6); i < n; i++) { float f = frac(t * 0.05f + rnd(i, 4)), a = i * 2.4f, q = 1.4f * (1 - f) * s; m.streak(SPARK, true, cos(a) * q, -0.9f + f * 2.8f, sin(a) * q, 0, 0.35f, 0, 0.06f, alpha(VIOLET, 0), alpha(PALE, left * (1 - f))); }
        float flash = span(t, 11, 13, 14, 19); if (flash > 0) m.halo(0, gy + 1.8f * s, 0, 0.5f, 1.6f * s, alpha(VIOLET, 0.6f * flash));
    }

    // ------------------------------------------------------------------ Avidya Wild Slash: ragged twin cuts that tumble as they fly and leave claw marks in the air
    private static void wild(MagicMesh m, float t, float dur, float len, float p) {
        float left = 1 - smooth((t - 0.75f * dur) / (0.25f * dur)), grow = 0.35f + 0.65f * ease(t / 3);
        for (int k = 0; k < 3; k++) {
            float head = mix(1.9f, len, clamp((t - k * 0.9f) / (dur - 1.8f))), a = k * 2.2f + 0.5f + t * (k == 1 ? -0.5f : 0.42f), c = cos(a), s = sin(a), r = (k == 0 ? 3.0f : 2.2f) * p * grow;
            float y = (k == 0 ? 0.55f : k == 1 ? -0.1f : 0.2f) * ease(t / 4), z = (k == 0 ? -0.3f : k == 1 ? 1.0f : -1.1f) * ease(t / 4);
            crescent(m, head, y, z, 0, c, s, 0.75f, -0.66f * s, 0.66f * c, r, 1.35f, 0.95f * p * grow, left);
            wake(m, head - 0.4f, y + c * r * 0.6f, z + s * r * 0.6f, Math.min(2.6f, head - 1.7f), 0.11f * p, t, k, left);
        }
        for (int k = 0; k < 4; k++) {                                                                       // the marks left hanging
            float born = k * dur * 0.14f + 1, age = (t - born) / 6; if (age <= 0 || age >= 1) continue;
            float x = mix(2.4f, len, (born + 1) / dur), a = k * 2.3f + 0.4f, q = (0.7f + 0.5f * rnd(k, 3)) * p * 1.6f, cy = (rnd(k, 5) - 0.5f) * 1.2f, cz = (rnd(k, 7) - 0.5f) * 1.6f;
            for (int i = 0; i <= 6; i++) { float f = i / 3f - 1; X[i] = x + 0.3f * f * f; Y[i] = cy + cos(a) * q * f; Z[i] = cz + sin(a) * q * f; }
            edge(m, 7, 0.11f * p, 1 - age);
        }
    }

    // ------------------------------------------------------------------ Black Moon: a cratered black moon over the field, a sigil of eclipse under it, every spell drawn up into it
    private static void blackMoon(MagicMesh m, float t, float dur, float r) {
        float come = ease(t / 14), left = 1 - smooth((t - dur + 16) / 16), on = come * left; if (on < 0.02f) return;
        float y = mix(3.5f, 7.0f, come), R = 2.1f * (0.3f + 0.7f * come) * (r / 9f);
        m.halo(0, y, 0, R * 1.3f, R * 2.3f, alpha(VIOLET, 0.8f * on));
        m.globe(MOON_FACE, false, 0, y, 0, R, t * 0.006f, alpha(0xFF33224F, on), EVEN);
        rimRing(m, 0, y, 0, R * 1.02f, 0.13f, on);
        m.facing(0, y, 0, SEE);
        for (int o = 0; o < 2; o++) {                                                                       // the thin bright side of the eclipse
            for (int i = 0; i <= 20; i++) { float f = i / 20f, a = -2.5f + f * 2.6f + t * 0.012f, c = cos(a) * R * 1.1f, s = sin(a) * R * 1.1f; m.point(SEE[3] * c + SEE[6] * s + SEE[0] * R, y + SEE[4] * c + SEE[7] * s + SEE[1] * R, SEE[5] * c + SEE[8] * s + SEE[2] * R, (o == 0 ? 0.55f : 0.16f) * sin(PI * f), alpha(o == 0 ? VIOLET : PALE, on)); }
            m.ribbon(o == 0 ? SOFT : RIBBON, o == 1, o, 0.5f);
        }
        m.sign(SIGIL_ECLIPSE, false, 0, 0.05f, 0, 0, 1, 0, r * come, t * 0.01f, alpha(0xFF241048, 0.95f * on));
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, r * 0.6f * come, 0, alpha(BLACK, 0.75f * on));
        for (int o = 0; o < 6; o++) {                                                                       // the zone: thin arms from the rim of the field up into the moon
            float a0 = TAU * o / 6 + t * 0.012f;
            for (int pass = 0; pass < 2; pass++) {
                for (int i = 0; i <= 18; i++) { float f = i / 18f, a = a0 + f * f * 1.1f, q = r * (1 - f * f * 0.9f) * come; m.point(cos(a) * q, mix(0.05f, y - R * 0.6f, (float) Math.pow(f, 1.4)), sin(a) * q, (pass == 0 ? 0.3f : 0.07f) * (0.4f + 0.6f * sin(PI * clamp(f + 0.1f))), alpha(pass == 0 ? BLACK : VIOLET, on * (pass == 0 ? 0.55f : 0.9f) * (0.6f + 0.4f * sin(f * 9 - t * 0.3f + o)))); }
                m.ribbon(pass == 0 ? SOFT : RIBBON, false, pass, -t * 0.03f);
            }
        }
        for (int i = 0, n = m.some(34, 12); i < n; i++) {                                                   // what it drinks
            float k = frac(t * 0.02f + rnd(i, 5)), a = i * 2.4f + k * 1.5f, q = r * 0.95f * (0.25f + 0.75f * rnd(i, 6)) * (1 - k * k), h = mix(0.4f, y - R * 0.5f, k * k);
            m.streak(SPARK, true, cos(a) * q, h, sin(a) * q, -cos(a) * 0.3f * k, 0.55f + 0.7f * k, -sin(a) * 0.3f * k, 0.09f, alpha(VIOLET, 0), alpha(PALE, on * sin(PI * k)));
        }
        for (int i = 0, n = m.some(14, 6); i < n; i++) { float a = i * TAU / n - t * 0.008f, q = r * 0.93f * come; flame(m, cos(a) * q, 0.02f, sin(a) * q, (1.6f + 0.6f * sin(t * 0.13f + i * 2)) * on, 0.45f, t, i, DEEP, on); }
    }

    // ------------------------------------------------------------------ Iai Slash: sheath, one rising razor line through the foe, and the two halves slide apart
    private static void iai(MagicMesh m, float t, float dur, float len, float p) {
        float draw = ease((t - 1.5f) / 2.5f), left = 1 - smooth((t - 0.7f * dur) / (0.3f * dur));
        if (left > 0.3f) {
            katana(m, SHEATH, 1.75f, -0.68f, -0.55f, 0.35f, 0.05f, -1, 0.03f, 0);
            katana(m, KATANA, 1.75f + 0.2f * draw, -0.66f + 0.3f * draw, -0.55f + 1.25f * draw, 0.2f + 0.3f * draw, 0.05f + 0.35f * draw, -1 + 2 * draw, 0.03f, 0.4f);
        }
        float at = Math.max(2.6f, len * 0.72f), sweep = ease((t - 3) / 2), apart = ease((t - 6) / 5), half = 2.8f * p;
        if (sweep <= 0) { m.halo(1.8f, -0.55f, -0.4f, 0.2f, 0.5f, alpha(PALE, 0.9f * smooth(t / 2))); return; }
        for (int side = -1; side <= 1; side += 2) {                                                         // the world in two pieces
            for (int i = 0; i <= 14; i++) {
                float f = i / 14f * sweep, z = -half + 2 * half * f, y = -0.9f + 1.9f * f, w = 0.8f * p * (float) Math.sqrt(Math.max(0, sin(PI * f))) * (0.35f + 0.65f * apart), g = side * apart * 0.26f * p;
                m.node(at + SHEAR * z * 0.7f, y + g, z + side * apart * 0.2f, 0.4f, 0.4f, alpha(BLACK, left)); m.node(at + SHEAR * z * 0.7f, y + g + side * w, z + side * apart * 0.2f, 0.4f, 0.4f, alpha(DEEP, left * (1 - 0.5f * apart)));
            }
            m.net(MOON, false, 2);
            for (int i = 0; i <= 14; i++) { float f = i / 14f * sweep; Z[i] = -half + 2 * half * f + side * apart * 0.2f; X[i] = at - 0.03f + SHEAR * 0.7f * (-half + 2 * half * f); Y[i] = -0.9f + 1.9f * f + side * apart * 0.26f * p; }
            edge(m, 15, 0.15f * p, left);
        }
        float flash = 1 - smooth((t - 4) / 4);
        if (flash > 0.05f) { for (int i = 0; i <= 10; i++) { float f = i / 10f * sweep; m.point(at - 0.06f + SHEAR * 0.7f * (-half * 1.25f + 2.5f * half * f), -0.9f + 1.9f * f, -half * 1.25f + 2.5f * half * f, 0.34f * p * sin(PI * f) * flash, 0xFFFFFFFF); } m.ribbon(SOFT, true, 0, 0.5f); }
        for (int o = -1; o <= 1; o += 2) { for (int i = 0; i <= 12; i++) { float f = i / 12f; m.point(mix(0.8f, len, f * ease(t / 4)), -0.9f + 0.05f * sin(f * 9 + o), o * 0.45f, 0.3f * sin(PI * f), alpha(BLACK, left * f)); } m.ribbon(LICK, false, 2, -t * 0.12f); }
        for (int i = 0, n = m.some(14, 6); i < n; i++) { float f = rnd(i, 3), e = clamp((t - 5) / (dur - 5)); if (e <= 0) continue; m.streak(SPARK, true, at - 0.1f, -0.9f + 1.9f * f + (rnd(i, 4) - 0.5f) * 1.8f * e, -half + 2 * half * f, -0.3f, (rnd(i, 4) - 0.5f) * 0.6f, 0.3f, 0.05f, alpha(VIOLET, 0), alpha(PALE, 1 - e)); }
    }

    /** Where the Iai ends: the follow-through, a razor circle low round the body. */
    private static void iaiRing(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, out = ease(t / 6), left = 1 - smooth((e - 0.5f) / 0.5f), r = (1.1f + 1.6f * out) * p * 1.1f, sweep = ease(t / 5), apart = ease((e - 0.3f) * 1.6f);
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i <= 30; i++) { float f = i / 30f, a = f * TAU * sweep + 0.6f, q = r + side * apart * 0.3f; X[i] = cos(a) * q; Y[i] = -0.3f + side * (0.04f + apart * 0.22f) + 0.12f * cos(a - 1); Z[i] = sin(a) * q; }
            edge(m, 31, 0.065f * p, left);
        }
        for (int i = 0; i <= 30; i++) { float f = i / 30f, a = f * TAU * sweep + 0.6f, w = 0.6f * p * f; m.node(cos(a) * (r - w), -0.3f + 0.12f * cos(a - 1), sin(a) * (r - w), 0.4f, 0.4f, alpha(DEEP, left)); m.node(cos(a) * r, -0.3f + 0.12f * cos(a - 1), sin(a) * r, 0.4f, 0.4f, alpha(BLACK, left)); }
        m.net(MOON, false, 2);
        for (int i = 0, n = m.some(16, 7); i < n; i++) { float a = i * 2.4f, q = r * (0.8f + 0.5f * e); m.sprite(LEAF, false, cos(a) * q, -0.3f - 0.7f * e * rnd(i, 2) + 0.3f * sin(i + e * 3), sin(a) * q, 0.15f * p, a + e * 9, alpha(i % 3 == 0 ? DEEP : BLACK, left * smooth(e * 6))); }
    }

    // ------------------------------------------------------------------ Guard: plates of hardened darkness fly in and lock on, then black fire stands up off them
    private static void cloak(MagicMesh m, float t, float dur, float p) {
        float lock = 9, k = ease(t / lock), left = 1 - smooth((t - 0.8f * dur) / (0.2f * dur));
        for (int i = 0; i < 10; i++) {
            // chest, back, two shoulders, two arms, hips front and back, two legs
            float sx = i == 2 || i == 4 ? -1 : i == 3 || i == 5 ? 1 : 0, x = sx * (i < 4 ? 0.42f : 0.46f), y = i < 2 ? 0.02f : i < 4 ? 0.32f : i < 6 ? -0.14f : i < 8 ? -0.42f : -0.72f, z = i == 0 || i == 6 ? 0.24f : i == 1 || i == 7 ? -0.24f : 0;
            float hx = 0, hy = 0.2f, hz = 0.07f, late = clamp((t - i * 0.35f) / lock), far = (1 - ease(late)) * 3.0f, a = i * 2.4f;
            if (i < 2) { hx = 0.25f; hy = 0.24f; } else if (i < 4) { hx = 0.2f; hy = 0.09f; hz = 0.2f; } else if (i < 6) { hx = 0.09f; hy = 0.2f; hz = 0.14f; } else if (i < 8) { hx = 0.26f; hy = 0.13f; } else { x = i == 8 ? -0.14f : 0.14f; hx = 0.12f; hy = 0.2f; hz = 0.15f; }
            x += cos(a) * far; z += sin(a) * far; y += far * 0.15f * (rnd(i, 3) - 0.6f);
            float turn = (1 - ease(late)) * 4, c = cos(turn), s = sin(turn);
            box(m, x, y, z, hx * c, 0, -hx * s, 0, hy, 0, hz * s, 0, hz * c, VOID, 0xFF4E3690, left * smooth(late * 5));
            for (int j = 0; j <= 4; j++) { int q = j % 4; float u = q == 0 || q == 3 ? -1 : 1, v = q < 2 ? -1 : 1, side = m.eye(2) >= z ? 1 : -1; X[j] = x + hx * c * u + hz * s * side; Y[j] = y + hy * v; Z[j] = z - hx * s * u + hz * c * side; }
            for (int j = 0; j <= 4; j++) m.point(X[j], Y[j], Z[j], 0.022f, alpha(VIOLET, left * smooth(late * 4))); m.ribbon(RIBBON, false, 0, 0.5f);
        }
        float flash = span(t, lock + 1, lock + 3, lock + 4, lock + 8);
        if (flash > 0) { m.halo(0, -0.1f, 0, 0.6f, 1.9f, alpha(VIOLET, 0.8f * flash)); }
        float up = ease((t - lock) / 5) * left;
        if (up > 0.02f) {
            for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = i * TAU / n + t * 0.07f, q = 0.55f + 0.14f * rnd(i, 4); flame(m, cos(a) * q, -0.98f, sin(a) * q, (0.8f + 0.9f * rnd(i, 6)) * up, 0.24f, t, i, i % 3 == 0 ? VIOLET : DEEP, left); }
            ripple(m, 0, -0.95f, 0, 0, 1, 0, 2.6f * p, clamp((t - lock) / 10), VIOLET);
            sparks(m, 0, 0, 0, 1.9f * p, clamp((t - lock) / (dur - lock)), 18, 5, PALE, VIOLET);
        }
    }

    // ------------------------------------------------------------------ Black Hole Collapse: a great hole that tears up the ground itself, then falls in on itself and bursts
    private static void collapseZone(MagicMesh m, float t, float dur, float r) {
        float come = ease(t / 10), fall = smooth((t - dur + 9) / 8), left = 1 - smooth((t - dur + 2) / 2); if (left < 0.02f) return;
        float y = 2.1f, R = (0.5f + 1.1f * come + 0.25f * smooth(t / dur)) * (r / 8f) * (1 - 0.88f * fall), breathe = 1 + 0.04f * sin(t * 0.7f);
        m.halo(0, y, 0, R * 1.4f, R * 3.1f + 0.4f, alpha(VIOLET, 0.8f * come));
        disk(m, 0, y, 0, R * 1.15f, R * 3.0f * (1 - 0.3f * fall), t * 0.3f, 0.3f, 0.16f, come * left);
        disk(m, 0, y, 0, R * 1.25f, R * 2.1f, t * 0.45f + 2, -0.55f, -0.25f, come * left * 0.7f);
        m.globe(MOON, false, 0, y, 0, R * breathe, t * 0.09f, 0xFF020104, EVEN);
        rimRing(m, 0, y, 0, R * 1.04f * breathe, 0.1f, come * left);
        for (int i = 0, n = m.some(34, 14); i < n; i++) {                                                   // blocks torn out of the ground
            float k = frac(t * 0.017f + rnd(i, 3)), g = k * k, a = i * 2.4f + g * 4.5f + t * 0.025f, q = mix(r * (0.4f + 0.55f * rnd(i, 4)), R * 0.9f, g), h = mix(0.1f, y, g * g) + 0.3f * smooth(k * 4) * sin(k * 3);
            float s = (0.13f + 0.17f * rnd(i, 6)) * smooth(k * 6) * (1 - smooth((k - 0.86f) / 0.14f)) * come;
            stone(m, cos(a) * q, h, sin(a) * q, s, a * 2 + i, t * 0.12f + i, i % 4 == 0 ? 0xFF27451C : 0xFF3A2414, i % 4 == 0 ? 0xFF6FAE48 : 0xFF9A6A40);
        }
        for (int o = 0; o < 7; o++) {                                                                       // the air drawn round and in
            for (int pass = 0; pass < 2; pass++) {
                for (int i = 0; i <= 20; i++) { float f = i / 20f, a = TAU * o / 7 + f * 3.4f + t * 0.11f, q = mix(r * come, R, f); m.point(cos(a) * q, mix(0.15f, y, f * f), sin(a) * q, (pass == 0 ? 0.42f : 0.12f) * sin(PI * (0.03f + 0.94f * f)), alpha(pass == 0 ? BLACK : VIOLET, left * (pass == 0 ? 0.7f : 0.8f) * come)); }
                m.ribbon(LICK, false, 1.6f, -t * 0.07f + o * 0.2f);
            }
        }
        m.sign(CRACK, false, 0, 0.05f, 0, 0, 1, 0, r * 0.8f * ease(t / 30), 0.3f, alpha(VIOLET, 0.9f * left));
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, r * 0.75f * come, 0, alpha(BLACK, 0.8f * left));
        float pull = frac(t * 0.05f), q = mix(r, 1.2f, pull); m.ring(0, q - 0.45f, alpha(VIOLET, 0)); m.ring(0, q, alpha(VIOLET, left * (1 - pull) * come)); m.ring(0, q + 0.1f, alpha(VIOLET, 0)); m.turned(SOFT, false, 0, 0.07f, 0, 0, 1, 0, 32, 0, 0, 0.5f, 0.5f, 0, EVEN);
        if (fall > 0.3f) m.halo(0, y, 0, 0.6f, 1.6f, alpha(PALE, fall));
    }

    /** The collapse: the point blows open, a shell of night rolls out over eight blocks, black spears stand up and the torn blocks fly. */
    private static void collapseBurst(MagicMesh m, float t, float dur, float p) {
        float R = 4 * p, e = clamp(t / dur), out = ease((t - 1) / 9), left = 1 - smooth((e - 0.5f) / 0.5f), y = 0.6f;
        if (t < 2.5f) { m.halo(0, y, 0, 0.5f, 1.5f, alpha(PALE, 1)); m.orb(MOON, false, 0, y, 0, 0.45f, 0, BLACK, EVEN, 14); }
        float shellLeft = 1 - smooth((e - 0.15f) / 0.4f);
        if (out > 0 && shellLeft > 0.03f) { m.shell(FLAME, false, 0, -0.9f, 0, R * 0.78f * out, t * 0.05f, alpha(BLACK, shellLeft), RIM); m.shell(SOFT, false, 0, -0.9f, 0, R * 0.82f * out, -t * 0.04f, alpha(VIOLET, 0.7f * shellLeft), RIM); }
        m.sign(SOFT, false, 0, -0.93f, 0, 0, 1, 0, R * out, 0, alpha(BLACK, 0.85f * left));
        for (int i = 0, n = m.some(18, 9); i < n; i++) {
            float a = i * 2.4f, q = R * (0.12f + 0.8f * (i + 0.5f) / n) * out, high = (3.6f - 2.0f * i / n) * p * 0.6f * ease((t - 2 - i * 0.2f) / 5) * (1 - smooth((e - 0.55f) / 0.45f));
            if (high < 0.1f) continue;
            point3(m, cos(a) * q, -0.95f, sin(a) * q, cos(a) * high * 0.35f, high, sin(a) * high * 0.35f, 0.3f * left, 0.34f * left, 0.12f, 0.7f, 5, a, VOID, INK, left);
            X[0] = cos(a) * q; Y[0] = -0.95f; Z[0] = sin(a) * q; X[1] = cos(a) * (q + high * 0.17f); Y[1] = -0.95f + high * 0.5f; Z[1] = sin(a) * (q + high * 0.17f); X[2] = cos(a) * (q + high * 0.35f); Y[2] = -0.95f + high; Z[2] = sin(a) * (q + high * 0.35f);
            edge(m, 3, 0.09f, left);
        }
        float beam = span(t, 1, 3, 7, 14);
        if (beam > 0) for (int o = 0; o < 3; o++) { m.point(0, -0.9f, 0, (o == 0 ? 2.2f : o == 1 ? 0.9f : 0.25f) * beam, alpha(o == 0 ? VIOLET : o == 1 ? BLACK : PALE, 0.9f)); m.point(0, 7 * beam, 0, (o == 0 ? 1.0f : o == 1 ? 0.35f : 0.1f) * beam, alpha(o == 0 ? VIOLET : o == 1 ? BLACK : PALE, 0)); m.ribbon(o == 1 ? LICK : SOFT, o == 2, o == 1 ? 2 : 0, o == 1 ? -t * 0.1f : 0.5f); }
        for (int i = 0, n = m.some(26, 12); i < n; i++) { float a = i * 2.4f, v = 0.4f + 0.6f * rnd(i, 7), q = R * v * ease(e * 1.6f); stone(m, cos(a) * q, -0.8f + (3 + 3 * rnd(i, 8)) * e * (1 - e) * 1.3f, sin(a) * q, (0.12f + 0.15f * rnd(i, 9)) * left, a + e * 9, e * 12 + i, i % 4 == 0 ? 0xFF27451C : 0xFF3A2414, i % 4 == 0 ? 0xFF6FAE48 : 0xFF9A6A40); }
        ripple(m, 0, -0.85f, 0, 0, 1, 0, R * 1.05f, clamp((t - 1) / 14), VIOLET); ripple(m, 0, -0.8f, 0, 0, 1, 0, R * 0.75f, clamp((t - 4) / 14), PALE);
        for (int i = 0, n = m.some(14, 7); i < n; i++) { float a = i * TAU / n, q = R * 0.8f * out; flame(m, cos(a) * q, -0.98f, sin(a) * q, (0.9f - 0.4f * e) * p * smooth(e * 6), 0.3f * p, t, i, INK, left); }
        m.light(0, y, 0, 3.0f * p * (1 - e) * (1 - e) * smooth(t), VIOLET, 1 - e);
    }

    // ------------------------------------------------------------------ Black Star: a small black sphere that bristles into a four-pointed star and reels brush rings in
    private static void blackStar(MagicMesh m, float t, float dur, float r) {
        if (r < 2) r = 4.5f;                                                                                // sent small: its pull reaches 4.5 blocks
        float come = ease(t / 6), left = 1 - smooth((t - dur + 5) / 5), on = come * left; if (on < 0.02f) return;
        float y = 2.2f, s = 1.25f * r / 4.5f;
        m.facing(0, y, 0, SEE);
        m.halo(0, y, 0, 0.7f, 2.2f * s, alpha(VIOLET, 0.8f * on));
        for (int i = 0; i < 8; i++) {                                                                       // the star: four long points and four short
            float a = i * TAU / 8 + t * 0.09f, c = cos(a), d = sin(a), q = (i % 2 == 0 ? 2.5f : 1.3f) * s * come * (1 + 0.08f * sin(t * 0.8f + i * 2)), cx = SEE[3] * c + SEE[6] * d, cy = SEE[4] * c + SEE[7] * d, cz = SEE[5] * c + SEE[8] * d;
            point3(m, cx * 0.18f, y + cy * 0.18f, cz * 0.18f, cx * q, cy * q, cz * q, (i % 2 == 0 ? 0.52f : 0.34f) * s * left, 0.34f * s, 0.12f, 0.25f, 4, a, VOID, INK, left);
            for (int side = -1; side <= 1; side += 2) { float w = 0.54f * s * side; X[0] = cx * 0.2f + (SEE[6] * c - SEE[3] * d) * w; Y[0] = y + cy * 0.2f + (SEE[7] * c - SEE[4] * d) * w; Z[0] = cz * 0.2f + (SEE[8] * c - SEE[5] * d) * w; X[1] = cx * q * 0.55f + (SEE[6] * c - SEE[3] * d) * w * 0.35f; Y[1] = y + cy * q * 0.55f + (SEE[7] * c - SEE[4] * d) * w * 0.35f; Z[1] = cz * q * 0.55f + (SEE[8] * c - SEE[5] * d) * w * 0.35f; X[2] = cx * (q + 0.18f * s); Y[2] = y + cy * (q + 0.18f * s); Z[2] = cz * (q + 0.18f * s); edge(m, 3, 0.1f, left); }
        }
        m.globe(MOON, false, 0, y, 0, 0.8f * s * come, t * 0.1f, 0xFF020104, EVEN); rimRing(m, 0, y, 0, 0.83f * s * come, 0.07f * s, on);
        for (int i = 0; i < 3; i++) {                                                                       // brush rings drawn inward
            float k = frac(t * 0.07f + i / 3f), q = mix(r * 0.8f, 0.6f, k);
            for (int j = 0; j <= 30; j++) { float f = j / 30f, a = f * TAU * 0.88f + i * 2.1f + k * 2; m.point(cos(a) * q, y - 0.15f + 0.25f * sin(a * 2 + i), sin(a) * q, 0.16f * s * sin(PI * f) * (1.3f - f), alpha(i == 1 ? DEEP : BLACK, on * sin(PI * k))); }
            m.ribbon(LICK, false, 2.5f, -t * 0.05f);
        }
        for (int i = 0, n = m.some(20, 8); i < n; i++) { float k = frac(t * 0.08f + rnd(i, 2)), d = r * (1 - k) + 0.3f; m.streak(STREAK, false, way(i, n, 0) * d, y + way(i, n, 1) * d * 0.5f, way(i, n, 2) * d, way(i, n, 0) * 0.7f, way(i, n, 1) * 0.3f, way(i, n, 2) * 0.7f, 0.05f, alpha(VIOLET, on * k), alpha(BLACK, 0)); }
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, 1.6f * s * come, 0, alpha(BLACK, 0.8f * on));
    }

    /** The first tug of the Black Star: a star of light round a black dot that snaps shut. */
    private static void starHit(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, shut = 1 - ease(e); p *= 1.7f; m.facing(0, 0, 0, SEE);
        for (int i = 0; i < 4; i++) {
            float a = i * TAU / 4 + 0.785f, c = cos(a), d = sin(a), q = 3.6f * p * shut + 0.2f, cx = SEE[3] * c + SEE[6] * d, cy = SEE[4] * c + SEE[7] * d, cz = SEE[5] * c + SEE[8] * d;
            point3(m, cx * q, cy * q, cz * q, -cx * 2.0f * p, -cy * 2.0f * p, -cz * 2.0f * p, 0.75f * p * (1 - e * e), 0.02f, 0.3f, 0.3f, 4, a, VOID, DEEP, 1 - e * e);
            X[0] = cx * q; Y[0] = cy * q; Z[0] = cz * q; X[1] = cx * (q - 1.0f * p); Y[1] = cy * (q - 1.0f * p); Z[1] = cz * (q - 1.0f * p); X[2] = cx * (q - 2.0f * p); Y[2] = cy * (q - 2.0f * p); Z[2] = cz * (q - 2.0f * p); edge(m, 3, 0.16f * p, 1 - e);
        }
        float dot = span(t, 0, 2, dur - 8, dur - 2); m.orb(MOON, false, 0, 0, 0, 0.7f * p * dot, 0, BLACK, EVEN, 14); rimRing(m, 0, 0, 0, 0.73f * p * dot, 0.09f * p, dot);
        ripple(m, 0, 0, 0, SEE[0], SEE[1], SEE[2], 2.9f * p, clamp(1 - e * 1.2f), VIOLET); ripple(m, 0, 0, 0, SEE[0], SEE[1], SEE[2], 2.0f * p, clamp(1 - (e - 0.2f) * 1.6f), PALE);
        m.light(0, 0, 0, 1.1f * p * e * (1 - e) * 3, VIOLET, 1 - e);
    }

    // ------------------------------------------------------------------ Deep Black Blade: the sword held out, the darkness on it deepens in three beats into a great blade
    private static void deepBlade(MagicMesh m, float t, float dur, float len, float p) {
        float left = 1 - smooth((t - 0.85f * dur) / (0.15f * dur)), s1 = ease((t - 2) / 4), s2 = ease((t - 10) / 4), s3 = ease((t - 18) / 4);
        float hx = 1.75f, hy = -0.75f, hz = 1.15f, dx = 0.55f, dy = 0.7f, dz = -0.6f, l = len(dx, dy, dz); dx /= l; dy /= l; dz /= l;
        if (left > 0.25f) katana(m, KATANA, hx, hy, hz, dx, dy, dz, 0.043f * p, 0.8f);
        float long_ = (1.5f * s1 + 1.3f * s2 + 1.5f * s3) * p * 0.9f, half = (0.18f * s1 + 0.15f * s2 + 0.2f * s3) * p;
        darkBlade(m, hx + dx * 0.35f, hy + dy * 0.35f, hz + dz * 0.35f, dx, dy, dz, long_, half, t, left);
        for (int o = 0; o < 2; o++) { for (int i = 0; i <= 12; i++) { float f = i / 12f; m.point(hx + dx * long_ * f, hy + dy * long_ * f, hz + dz * long_ * f, half * (o == 0 ? 3.4f : 1.8f) * sin(PI * (0.08f + 0.9f * f)), alpha(o == 0 ? VIOLET : DEEP, left * (o == 0 ? 0.35f : 0.3f) * (0.75f + 0.25f * sin(t * 0.6f)))); } m.ribbon(SOFT, o == 0, 0, 0.5f); }
        for (int i = 0; i < 3; i++) {                                                                       // a ring runs up the blade at each beat
            float e = (t - 2 - 8 * i) / 9; if (e <= 0 || e >= 1) continue;
            float f = long_ * e; ripple(m, hx + dx * f, hy + dy * f, hz + dz * f, dx, dy, dz, (0.9f + 0.35f * i) * p, 0.25f + 0.7f * e, VIOLET);
        }
        for (int i = 0, n = m.some(16, 7); i < n; i++) { float k = frac(t * 0.045f + rnd(i, 4)), a = i * 2.4f + t * 0.1f, f = rnd(i, 6) * long_, q = (1 - k) * 1.1f * p; m.streak(SPARK, true, hx + dx * f + cos(a) * q * 0.4f, hy + dy * f + sin(a) * q, hz + dz * f + cos(a) * q, -cos(a) * 0.1f, -sin(a) * 0.25f, -cos(a) * 0.25f, 0.045f, alpha(VIOLET, 0), alpha(PALE, left * k)); }
    }

    // ------------------------------------------------------------------ Black Crescent Moon: a true crescent moon, upright and facing you, that sails out and grows
    private static void crescentMoon(MagicMesh m, float t, float dur, float len, float p) {
        float go = ease(t / 10), x = mix(2.6f, len, go), r = p * (0.6f + 0.95f * go) * ease(t / 3), left = 1 - smooth((t - 0.66f * dur) / (0.34f * dur)), roll = -0.45f + 0.35f * go;
        float wy = -cos(roll) * 0.45f - sin(roll) * 0.89f, wz = -sin(roll) * 0.45f + cos(roll) * 0.89f, cy = 0.1f + r * 0.72f;
        for (int i = 2; i >= 1; i--) {                                                                      // where it has just been
            float g = ease((t - i * 1.6f) / 10), gx = mix(2.6f, len, g); if (t < i * 1.6f || gx > x - 0.6f) continue;
            float gr = p * (0.6f + 0.95f * g);
            for (int k = 0; k <= 24; k++) { float a = (k / 12f - 1) * 2.3f, s = sin(a), c = cos(a), uy = -wz, uz = wy; X[k] = gx; Y[k] = cy + (uy * s + wy * c) * gr; Z[k] = (uz * s + wz * c) * gr; }
            edge(m, 25, 0.12f * p, left * (1 - 0.35f * i) * (1 - go * 0.6f));
        }
        crescent(m, x, cy + wy * r, wz * r, 0, -wz, wy, 0, wy, wz, r, 2.45f, r * 0.62f, left);
        m.halo(x + 0.4f, cy, 0, 0.5f, r * 1.7f, alpha(DEEP, 0.55f * left));
        for (int i = 0, n = m.some(20, 8); i < n; i++) { float a = i * 2.4f, q = r * (0.9f + 0.35f * rnd(i, 3)), back = 1 + 2.5f * frac(t * 0.07f + rnd(i, 5)); m.streak(SPARK, true, x - back, cy + sin(a) * q, cos(a) * q, 0.9f, 0, 0, 0.05f, alpha(VIOLET, 0), alpha(PALE, left * smooth((x - back - 2) / 2))); }
        for (int k = -1; k <= 1; k += 2) { for (int i = 0; i <= 14; i++) { float f = i / 14f; m.point(mix(2.0f, x - 0.5f, f), -1.45f, k * r * 0.5f * f, 0.28f * sin(PI * f), alpha(BLACK, left)); } m.ribbon(LICK, false, 3, -t * 0.1f); }
    }

    /** Where the crescent goes down: the moon stands there, wanes, and sheds small crescents. */
    private static void moonSets(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, out = ease(t / 6), left = 1 - smooth((e - 0.6f) / 0.4f), R = 1.15f * p * out * (1 - 0.15f * e); m.facing(0, 0, 0, SEE);
        float up = R * 0.55f;
        m.halo(0, up, 0, 0.8f, R * 1.7f, alpha(VIOLET, 0.55f * left));
        float rx = SEE[3], ry = SEE[4], rz = SEE[5], ux = SEE[6], uy = SEE[7], uz = SEE[8];
        float wane = 0.75f * smooth((e - 0.1f) / 0.8f);
        crescent(m, -rx * R * 0.9f - ux * R * 0.44f, up - ry * R * 0.9f - uy * R * 0.44f, -rz * R * 0.9f - uz * R * 0.44f, -rx * 0.44f + ux * 0.9f, -ry * 0.44f + uy * 0.9f, -rz * 0.44f + uz * 0.9f, -rx * 0.9f - ux * 0.44f, -ry * 0.9f - uy * 0.44f, -rz * 0.9f - uz * 0.44f, R, 2.5f, R * (0.85f - wane), left);
        for (int i = 0, n = m.some(7, 4); i < n; i++) {
            float a = i * TAU / n + 0.5f, d = p * (0.6f + 1.5f * ease(e)), c = cos(a), s = sin(a), px = rx * c + ux * s, py = ry * c + uy * s, pz = rz * c + uz * s, qx = ux * c - rx * s, qy = uy * c - ry * s, qz = uz * c - rz * s;
            crescent(m, px * d, up + py * d, pz * d, qx, qy, qz, px, py, pz, 0.3f * p, 1.5f, 0.13f * p, left * smooth(e * 6));
        }
        ripple(m, 0, 0, 0, SEE[0], SEE[1], SEE[2], 2.6f * p, clamp(e * 1.6f), VIOLET); sparks(m, 0, 0, 0, 1.8f * p, e, 16, 8, PALE, VIOLET);
    }

    // ------------------------------------------------------------------ Black Cocoon: threads of night weave an egg round you; light strikes it and is swallowed
    private static void cocoon(MagicMesh m, float t, float dur, float r) {
        float weave = ease(t / 14), left = 1 - smooth((t - dur + 9) / 9); if (left < 0.02f) return;
        boolean inside = m.eye(0) * m.eye(0) + m.eye(2) * m.eye(2) < r * r * 1.7f && m.eye(1) < 2.8f;          // from within, only the foot of it and the crown
        float high = 2.55f * r / 1.4f, open = 1 - left;
        for (int k = 0; k < 14; k++) {
            float turn = k < 7 ? 1 : -1, a0 = k * TAU / 7 + (k < 7 ? 0 : 0.45f), top = weave * (inside ? 0.38f : 1);
            for (int i = 0; i <= 18; i++) {
                float f = i / 18f * top, q = r * (0.35f + 0.65f * sin(PI * (0.14f + 0.72f * f))) * (1 + 0.5f * open) * (1 + 0.02f * sin(t * 0.3f + k)), a = a0 + turn * f * 3.4f + t * 0.015f * turn;
                X[i] = cos(a) * q; Y[i] = 0.05f + high * f * f * 0.25f + high * f * 0.75f; Z[i] = sin(a) * q; W[i] = 0.25f * r * (0.35f + 0.65f * sin(PI * (0.08f + 0.84f * i / 18f))) * left;
            }
            for (int i = 0; i <= 18; i++) m.point(X[i], Y[i], Z[i], W[i], alpha(k % 3 == 0 ? INK : BLACK, left)); m.ribbon(LICK, false, 1.2f, k * 0.3f - t * 0.015f);
            for (int i = 0; i <= 18; i++) m.point(X[i], Y[i], Z[i], W[i] * 0.55f, alpha(BLACK, left)); m.ribbon(SOFT, false, 0, 0.5f);
            if (k % 2 == 0) { for (int i = 0; i <= 18; i++) m.point(X[i] * 1.02f, Y[i], Z[i] * 1.02f, 0.035f, alpha(VIOLET, left * (0.7f + 0.3f * sin(i * 0.9f - t * 0.5f + k)))); m.ribbon(RIBBON, false, 1, 0.5f); }
        }
        if (!inside) m.shell(SOFT, false, 0, high * 0.45f, 0, r * 0.96f * weave, 0, alpha(VOID, 0.8f * left), EVEN);
        m.sign(SIGIL_VOID, false, 0, 0.04f, 0, 0, 1, 0, r * 1.7f * weave, t * 0.02f, alpha(VIOLET, 0.8f * left));
        for (int i = 0; i < 3; i++) {                                                                       // arrows of light that break on it
            float e = (t - 14 - i * 12) / 7; if (e <= 0 || e >= 2 || left < 0.1f) continue;
            float a = i * 2.3f + 0.7f, h = 0.8f + 0.45f * i, c = cos(a), s = sin(a), q = r * 1.02f;
            if (e < 1) { float d = q + 4 * (1 - e); for (int o = 0; o < 2; o++) { m.point(c * d, h, s * d, o == 0 ? 0.45f : 0.15f, alpha(o == 0 ? 0xFFFFC840 : 0xFFFFFFF0, 1)); m.point(c * (d + 2.4f), h, s * (d + 2.4f), 0.02f, alpha(0xFFFFC840, 0)); m.ribbon(SOFT, o == 1, 0, 0.5f); } }
            else { ripple(m, c * q, h, s * q, c, 0, s, 1.0f, e - 1, 0xFFFFD860); m.light(c * q, h, s * q, 0.7f * (2 - e), 0xFFFFC840, 2 - e); }
        }
    }

    // ------------------------------------------------------------------ Dusk: the sun over you goes out, and a low wall of evening rolls away taking the light with it
    private static void dusk(MagicMesh m, float t, float dur, float p) {
        float R = 3.5f * p, e = clamp(t / dur), out = ease(t / (0.7f * dur)), left = 1 - smooth((e - 0.65f) / 0.35f), q = mix(1.3f, R, out);
        int n = m.some(36, 18); float g = 0.04f - 0.45f * Math.min(p, 2.5f);
        for (int layer = 0; layer < 2; layer++) {
            float qq = q * (layer == 0 ? 1 : 0.72f), h = (layer == 0 ? 2.3f : 1.3f) * (0.6f + 0.4f * out);
            for (int i = 0; i <= n; i++) {
                float a = TAU * (i % n) / n + layer * 0.1f, c = cos(a), s = sin(a), hh = h * (0.75f + 0.3f * sin((i % n) * TAU * 5 / n + t * 0.25f + layer * 2));
                m.node(c * qq, g, s * qq, 0.5f, 0.5f, alpha(VOID, left * 0.95f)); m.node(c * (qq - 0.1f), g + hh * 0.45f, s * (qq - 0.1f), 0.5f, 0.5f, alpha(layer == 0 ? DEEP : INK, left * 0.8f)); m.node(c * (qq - 0.3f), g + hh, s * (qq - 0.3f), 0.5f, 0.5f, alpha(0xFF8A3A78, 0));
            }
            m.net(SOFT, false, 3);
        }
        for (int i = 0; i <= n; i++) { float a = TAU * i / n; m.node(cos(a) * 0.02f, g + 0.01f, sin(a) * 0.02f, 0.4f, 0.4f, alpha(VOID, left * 0.2f)); m.node(cos(a) * q * 0.65f, g + 0.01f, sin(a) * q * 0.65f, 0.4f, 0.4f, alpha(VOID, left * 0.4f)); m.node(cos(a) * q, g + 0.01f, sin(a) * q, 0.4f, 0.4f, alpha(BLACK, left * 0.75f)); }
        m.net(MOON, false, 3);
        ripple(m, 0, g + 0.08f, 0, 0, 1, 0, R * 1.08f, clamp(t / (0.75f * dur)), 0xFFE0708C);
        float sun = ease(t / 5), dark = smooth((t - 4) / 9), sy = 2.6f - 1.0f * smooth((t - 6) / 16);             // the sun over your head, eclipsed and going down
        m.facing(0, sy, 0, SEE);
        m.halo(0, sy, 0, 0.6f, 1.5f * sun, alpha(blend(0xFFFF9A48, VIOLET, dark), left * (1 - 0.3f * dark)));
        m.orb(MOON, false, 0, sy, 0, 0.62f * sun, 0, alpha(blend(0xFFFFB858, 0xFF0A0512, dark), left), EVEN, 20);
        rimRing(m, 0, sy, 0, 0.66f * sun, 0.055f, left * sun);
        for (int i = 0, k = m.some(26, 12); i < k; i++) {                                                   // little lights that go out one by one
            float a = i * 2.4f, d = 2.2f + (R - 2.2f) * rnd(i, 3), y = -0.7f + 2.6f * rnd(i, 5), goes = 0.2f + 0.6f * d / R, on = 1 - smooth((e - goes) / 0.06f);
            if (len(cos(a) * d - m.eye(0), y - m.eye(1), sin(a) * d - m.eye(2)) < 3) continue;
            if (on > 0.05f) m.sprite(SPARK, true, cos(a) * d, y, sin(a) * d, 0.17f, 0, alpha(0xFFFFD890, on * smooth(t / 3)));
            else smoke(m, cos(a) * d, y + (e - goes) * 1.5f, sin(a) * d, 0.2f, a, left * (1 - smooth((e - goes) / 0.35f)));
        }
    }

    // ------------------------------------------------------------------ Avidya Blunt Strike: the dull back of the blade, a fat swing with no edge, and the wind knocked out
    private static void blunt(MagicMesh m, float t, float dur, float len, float p) {
        float swing = ease((t - 2.5f) / 3.5f), left = 1 - smooth((t - 0.66f * dur) / (0.34f * dur)), R = Math.max(2.6f, len * 0.8f), from = 1.15f, a = mix(from, -0.85f, swing), trail = Math.max(a, from - 2.0f * ease((t - 2.5f) / 5));
        float fade = 1 - smooth((t - 7) / 5);
        if (swing > 0 && fade > 0.03f) {
            for (int side = -1; side <= 1; side += 2) {                                                     // a thick rounded band, not an edge
                for (int i = 0; i <= 16; i++) {
                    float f = i / 16f, g = mix(from, a, f), c = cos(g), s = sin(g), body = (float) Math.sqrt(Math.max(0, f)) * (1 - 0.6f * smooth((f - 0.9f) / 0.1f)), w = 1.25f * body * p, th = 0.7f * body * p, y = 0.2f + 1.15f * s;
                    m.node(c * (R - w), y, s * (R - w), 0.4f, 0.4f, alpha(BLACK, fade * f)); m.node(c * R, y + side * th, s * R, 0.4f, 0.4f, alpha(side > 0 ? 0xFF5B438F : INK, fade * f)); m.node(c * (R + w * 0.55f), y, s * (R + w * 0.55f), 0.4f, 0.4f, alpha(BLACK, fade * f));
                }
                m.net(MOON, false, 3);
            }
            for (int o = 0; o < 3; o++) { for (int i = 0; i <= 16; i++) { float f = i / 16f, g = mix(from, a, f), q = R + 0.2f * o * p; m.point(cos(g) * q, 0.2f + 1.15f * sin(g) + 0.3f * (o - 1), sin(g) * q, 0.24f * p * f, alpha(o == 1 ? VIOLET : DEEP, fade * f)); } m.ribbon(SOFT, false, 0, 0.5f); }
        }
        if (left > 0.3f && t < 8) katana(m, KATANA, cos(a) * (R - 1.35f), 0.1f + 1.0f * sin(a), sin(a) * (R - 1.35f), cos(a), 0.1f, sin(a), 0.045f, PI);
        float h = t - 4.6f; if (h <= 0) return;
        float e = clamp(h / (dur - 4.6f)), hx = R, hy = 0.3f; p *= 1.4f;
        for (int i = 0; i < 3; i++) {                                                                       // thick rings of the blow
            float k = clamp((h - i * 1.3f) / 7); if (k <= 0 || k >= 1) continue;
            float q = p * (0.45f + 1.9f * ease(k));
            m.ring(0, q * 0.62f, alpha(BLACK, 0)); m.ring(0.15f, q * 0.85f, alpha(BLACK, 1 - k)); m.ring(0, q, alpha(i == 1 ? PALE : VIOLET, 1 - k)); m.ring(0, q * 1.12f, alpha(VIOLET, 0));
            m.turned(SOFT, false, hx + 0.3f * i, hy, 0, 1, 0, 0.45f, 28, 0, 0, 0.5f, 0.5f, 0, EVEN);
        }
        if (h < 2.5f) m.halo(hx, hy, 0, 0.5f, 1.5f * p, alpha(PALE, 0.9f * (1 - h / 2.5f)));
        float pop = ease(h / 2) * (1 - smooth((h - 4) / 4));
        if (pop > 0.03f) {                                                                                  // the blunt "crack" of it: a jagged flat star
            m.facing(hx, hy, 0, SEE);
            for (int layer = 0; layer < 2; layer++) {
                for (int i = 0; i <= 18; i++) { float g = TAU * i / 18, q = (i % 2 == 0 ? 2.1f - 0.5f * (i % 4 == 0 ? 0 : 1) : 0.85f) * p * pop * (layer == 0 ? 1 : 0.66f), c = cos(g) * q, d = sin(g) * q, b = 0.1f + 0.05f * layer;
                    m.node(hx + SEE[0] * b, hy + SEE[1] * b, SEE[2] * b, 0.4f, 0.4f, alpha(layer == 0 ? VIOLET : 0xFFFFF0B0, pop)); m.node(hx + SEE[3] * c + SEE[6] * d + SEE[0] * b, hy + SEE[4] * c + SEE[7] * d + SEE[1] * b, SEE[5] * c + SEE[8] * d + SEE[2] * b, 0.4f, 0.4f, alpha(layer == 0 ? DEEP : PALE, pop)); }
                m.net(MOON, false, 2);
            }
        }
        for (int i = 0; i < 5; i++) { float g = i * TAU / 5 + t * 0.55f; m.sprite(SPARK, true, hx + cos(g) * 0.55f * p, hy + 0.85f * p + 0.08f * sin(g * 2), sin(g) * 0.75f * p, 0.22f * p, t * 0.2f + i, alpha(i % 2 == 0 ? 0xFFFFE070 : PALE, left * smooth(h / 2))); }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float g = i * TAU / n; smoke(m, hx + 0.5f * e, hy + sin(g) * (0.4f + 1.2f * ease(e)) * p, cos(g) * (0.4f + 1.2f * ease(e)) * p, (0.18f + 0.22f * e) * p, g, (1 - e) * 0.9f); }
    }

    // ------------------------------------------------------------------ Shadow Strike: a shadow slides along the ground past the foe, and the long blade comes up out of it from behind
    private static void shadowStrike(MagicMesh m, float t, float dur, float len, float p) {
        float go = ease(t / 4.5f), left = 1 - smooth((t - 0.7f * dur) / (0.3f * dur)), x = mix(1.2f, len, go), floor = -0.96f;
        for (int i = 0; i <= 18; i++) { float f = i / 18f, w = (0.15f + 0.75f * f * f) * p * (1 + 0.15f * sin(f * 19 - t)); float px = mix(1.0f, x, f), z = 0.22f * sin(f * 8 + 1) * (1 - f); m.node(px, floor, z - w, 0.4f, 0.4f, alpha(DEEP, left * smooth(f * 3))); m.node(px, floor + 0.04f, z, 0.4f, 0.4f, alpha(BLACK, left * smooth(f * 3))); m.node(px, floor, z + w, 0.4f, 0.4f, alpha(DEEP, left * smooth(f * 3))); }
        m.net(MOON, false, 3);
        m.sign(SOFT, false, x, floor + 0.07f, 0, 0, 1, 0, 1.7f * p * go, 0, alpha(BLACK, left));
        ripple(m, x, floor + 0.1f, 0, 0, 1, 0, 1.9f * p, clamp((t - 3) / 7), VIOLET);
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float a = i * TAU / n + 0.3f, high = (0.5f + 0.9f * rnd(i, 3)) * p * span(t, 3, 6, 8, dur); if (high > 0.08f) flame(m, x + cos(a) * 1.2f * p, floor, sin(a) * 1.2f * p, high * 1.4f, 0.3f, t, i, DEEP, left); }
        float up = ease((t - 4) / 3); if (up <= 0) return;
        float ang = mix(-0.25f, 1.9f, up), bx = x + 0.3f;
        float dx = -sin(ang) * 0.9f, dy = 1 - 0.55f * smooth((ang - 1.0f) / 0.9f), dz = 0.6f * cos(ang);
        float q = len(dx, dy, dz); dx /= q; dy /= q; dz /= q;
        if (left > 0.3f) katana(m, KATANA, bx, floor + 0.35f, 0.35f, dx, dy, dz, 0.04f, 0.5f);
        darkBlade(m, bx + dx * 0.35f, floor + 0.35f + dy * 0.35f, 0.35f + dz * 0.35f, dx, dy, dz, 3.4f * p * ease((t - 4) / 2), 0.42f * p, t, left);
        float cut = 1 - smooth((t - 8) / 4);                                                                // the rising cut: from low on one side, over the foe's back, down the other
        for (int i = 0; i <= 18; i++) {
            float f = i / 18f * up, g = mix(-1.35f, 1.35f, f), w = 1.0f * p * sin(PI * clamp(i / 18f));
            float ox = bx - 1.4f * cos(g) * p, oy = floor + 0.3f + 3.0f * p * cos(g * 1.05f) + 0.5f * f, oz = sin(g) * 2.6f * p;
            m.node(ox, oy, oz, 0.4f, 0.4f, alpha(BLACK, cut)); m.node(ox + 0.2f, oy - w * cos(g), oz - w * sin(g), 0.4f, 0.4f, alpha(DEEP, cut)); X[i] = ox; Y[i] = oy; Z[i] = oz;
        }
        m.net(MOON, false, 2);
        edge(m, 19, 0.13f * p, cut);
    }
}
