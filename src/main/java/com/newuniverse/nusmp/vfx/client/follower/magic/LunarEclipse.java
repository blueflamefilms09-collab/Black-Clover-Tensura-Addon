package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Lunar Eclipse, 52 ticks: the dancer's moon sigil is written on the ground under the foes while a moon climbs over them and waxes from a crescent to full. From 10 the round shadow of the earth slides over its face and
 * leaves it in copper; at 21 only the red ring stands and the sigil has turned red with it. He cuts down: the ring's light falls as one great crescent (29, the hit) and five small ones after it (34 to 44), each takes its part of the ring along.
 * The moon and its ring turn to whoever looks, so the shadow has the same round edge from every side.
 */
final class LunarEclipse {
    private static final int SILVER = 0xFFE4E2FF, VIOLET = 0xFF8A6CF0, INDIGO = 0xFF3C30A0, NIGHT = 0xFF05030C, STONE = 0xFFF6F2EA, GREY = 0xFFB9B2C4, RED = 0xFFFF2410, BLOOD = 0xFFB01218, PALE = 0xFFFFD2B8, COPPER = 0xFFD8512C, DARK = 0xFF4A0F14;
    private static final float R = 5, Z = 7, MY = 6.1f, MR = 2.1f, SHADE = 2.4f, ROLL = 0.42f, TOTAL = 21, HIT = 29, LAND = 34, LATER = 2.5f, FALL = 3.5f, TAU = 6.2832f, PI = 3.1416f;
    /** Worked out anew every frame (render thread only): how the moon is seen, see MagicMesh.facing. */
    private static final float[] V = new float[10];

    private LunarEclipse() {}

    static void draw(MagicMesh m, float t) {
        if (t >= 52) return;
        cut(m, t);
        m.hold(Z);                                                             // from here on everything hangs over the spot he points at
        float red = smooth((t - 13) / 8), y = mix(3.6f, MY, ease(t / 11)) + 1.2f * smooth((t - 42) / 10);
        field(m, t, red);
        moon(m, t, y, red);
        strike(m, t, y);
        m.hold(-1);
    }

    // ------------------------------------------------------------------ the field
    private static void field(MagicMesh m, float t, float red) {
        float on = smooth(t / 6) * (1 - smooth((t - 38) / 12)), hit = t < HIT ? 0 : 1 - clamp((t - HIT) / 7);
        m.sign(SOFT, false, 0, 0.03f, Z, 0, 1, 0, R * 1.35f, 0, alpha(NIGHT, (0.25f + 0.5f * red) * on));                  // the light goes out of the ground
        m.sign(SOFT, true, 0, 0.04f, Z, 0, 1, 0, R * 1.2f, 0, alpha(blend(VIOLET, BLOOD, red), (0.30f + 0.5f * hit) * on));
        m.sigil(SIGIL_MOON, 0, 0.07f, Z, 0, 1, 0, R, t * 0.012f, 0.04f, clamp(t / 13), smooth((t - 33) / 13), blend(SILVER, RED, red), blend(VIOLET, blend(RED, PALE, 0.25f), red));
        for (int i = 0, n = m.some(18, 8); i < n; i++) {                        // dust of light rises from it to the moon, silver first and then red
            float f = frac(t * 0.05f + rnd(i, 1)), a = i * 2.4f + t * 0.03f, d = R * (0.25f + 0.7f * rnd(i, 2)) * (1 - 0.75f * f), s = sin(PI * f) * on * (1 - smooth((t - 26) / 4));
            m.streak(SPARK, true, cos(a) * d, 0.2f + 4.4f * f * f, Z + sin(a) * d, 0, 0.35f + 0.5f * f, 0, 0.09f, alpha(VIOLET, 0), alpha(blend(SILVER, RED, red), 0.9f * s));
        }
    }

    // ------------------------------------------------------------------ the moon
    private static void moon(MagicMesh m, float t, float y, float red) {
        float wax = smooth((t - 1) / 10), wane = smooth((t - 40) / 10), eat = smooth((t - 9.5f) / 12), on = smooth(t / 4), left = 1 - (float) Math.pow(clamp((t - 42) / 9), 2.2), r = MR * (0.55f * on + 0.45f * ease(t / 10)) * left;      // it goes away as it came, into the depth
        if (left <= 0) return;
        float beat = t < TOTAL ? 0 : 0.5f + 0.5f * sin((t - TOTAL) * 0.7f - 1.57f), draw = smooth((t - 23) / 5) * (1 - smooth((t - HIT) / 3));      // it draws breath before the blow
        m.facing(0, y, Z, V);
        m.sprite(SOFT, false, 0, y, Z, r * 2.5f, 0, alpha(NIGHT, 0.85f * on * left));
        m.halo(0, y, Z, r * 0.6f, r * 2.5f, alpha(blend(VIOLET, BLOOD, red), (0.34f + 0.12f * draw) * on * (1 - wane)));
        m.halo(0, y, Z, r * 0.6f, r * 1.6f, alpha(blend(SILVER, RED, red), 0.42f * wax * (1 - 0.6f * eat * (1 - red)) * (1 - wane)));
        body(m, 0, y, Z, r, wax < 1 ? mix(0.93f, -1, wax) : mix(-1, 0.9f, wane), eat);
        float ring = smooth((t - 17) / 4.5f);                                    // the red ring; every crescent that falls takes a fifth of it away
        if (ring > 0) {
            float lit = 1;
            for (int k = 0; k < 5; k++) lit -= 0.2f * smooth((t - LAND - LATER * k + FALL) / 2);
            crown(m, 0, y, Z, r * 0.965f, alpha(PALE, ring), r * (1.035f + 0.02f * beat), alpha(RED, ring), r * (1.30f - 0.12f * draw), alpha(RED, 0), lit, ring);
            crown(m, 0, y, Z, r * 0.90f, alpha(RED, 0), r * 0.985f, alpha(PALE, 0.9f * ring), r * 1.03f, alpha(PALE, 0), lit, ring);
        }
        float gong = clamp((t - TOTAL) / 7);                                      // totality: one wave of red runs out round it
        if (gong > 0 && gong < 1) { float q = r * (1.1f + 1.5f * ease(gong)); crown(m, 0, y, Z, q * 0.93f, alpha(RED, 0), q, alpha(RED, 0.8f * (1 - gong)), q * 1.02f, alpha(RED, 0), 1, 1); }
        float arms = smooth((t - 8) / 9), away = smooth((t - 25) / 2.5f);           // three sabre moons circle it, as in the sigil; for the blow they close on it
        if (arms > 0 && away < 1) for (int k = 0; k < 3; k++) {
            float a = TAU * k / 3 + 0.075f * t, d = r * (1.62f - 0.5f * away);
            slash(m, 0, y, Z, V[3], V[4], V[5], V[6], V[7], V[8], d, a, 0.15f + 0.75f * arms, 0.24f * arms, blend(SILVER, PALE, red), blend(VIOLET, RED, red), arms * (1 - away));
        }
    }

    /** The part of the moon's face to the right of the terminator {@code c} (1 = new, -1 = full), the earth's round shadow {@code eat} 0..1 over it from the left. Both parts keep one picture, so craters run on under the shadow. */
    private static void body(MagicMesh m, float x, float y, float z, float r, float c, float eat) {
        float cr = cos(ROLL), sr = sin(ROLL), sx = -1 - SHADE + 2.02f * eat;
        int rows = m.some(18, 10);
        for (int part = 0; part < 3; part++) {                                      // 0 in the shadow, 1 still in the light, 2 beyond the terminator: the unlit side, hardly to be seen
            if (part == 0 ? eat <= 0 : part == 1 ? eat >= 1 : c <= -0.995f) continue;
            int cols = part == 0 ? 6 : part == 1 ? 5 : 4;
            for (int i = 0; i <= rows; i++) {
                float v = sin(PI * (i / (float) rows - 0.5f)), wide = (float) Math.sqrt(Math.max(0, 1 - v * v)), from = c * wide, edge = Math.max(from, Math.min(wide, sx + (float) Math.sqrt(SHADE * SHADE - v * v)));
                for (int k = 0; k <= cols; k++) {
                    float g = k / (float) cols, u = part == 2 ? mix(-wide, from, g) : part == 0 ? mix(from, edge, 0.5f - 0.5f * cos(PI * g)) : mix(edge, wide, 0.5f - 0.5f * cos(PI * g)), w = (float) Math.sqrt(Math.max(0, 1 - u * u - v * v)), p = (u * cr - v * sr) * r, q = (u * sr + v * cr) * r, out = u * u + v * v;
                    int e;
                    if (part == 2) e = blend(0xFF0C0A18, eat > 0.5f ? 0xFF3A0E18 : 0xFF2C2A48, out * out);
                    else if (part == 1) e = blend(blend(STONE, GREY, out * out), 0xFF4A3038, (1 - smooth((u - edge) / 0.42f)) * (eat > 0 ? 0.8f : 0) + (c > -0.98f ? (1 - smooth((u - from) / 0.45f)) * 0.75f : 0));
                    else e = blend(blend(DARK, COPPER, out * out * 0.8f), 0xFF1A080C, smooth((u - edge + 0.55f) / 0.55f) * 0.75f * (1 - smooth((eat - 0.85f) / 0.15f)));      // darkest just inside its edge, copper further in
                    m.node(x + V[3] * p + V[6] * q + V[0] * w * r, y + V[7] * q + V[1] * w * r, z + V[5] * p + V[8] * q + V[2] * w * r, 0.5f + (u * cr - v * sr) * 0.47f, 0.5f - (u * sr + v * cr) * 0.47f, 0xFF000000 | e);
                }
            }
            m.net(MOON_FACE, false, cols + 1);
        }
    }

    /** A smooth ring of light that always faces you, {@code lit} of it there (it is used up from below, on both sides alike), written round from below on both sides by {@code pen}. */
    private static void crown(MagicMesh m, float x, float y, float z, float r0, int c0, float r1, int c1, float r2, int c2, float lit, float pen) {
        int n = m.some(40, 20);
        for (int i = 0; i <= n; i++) {
            float f = i / (float) n, a = -PI / 2 + TAU * f, whole = clamp((lit - 0.9f) * 10), on = clamp((f - (1 - lit) / 2) * 9 + whole) * clamp((1 - (1 - lit) / 2 - f) * 9 + whole) * clamp((pen * 1.2f - Math.abs(f * 2 - 1)) * 5);
            for (int k = 0; k < 3; k++) {
                float r = k == 0 ? r0 : k == 1 ? r1 : r2, c = cos(a) * r, s = sin(a) * r;
                m.node(x + V[3] * c + V[6] * s + V[0] * 0.02f, y + V[7] * s + V[1] * 0.02f, z + V[5] * c + V[8] * s + V[2] * 0.02f, 0.5f, 0.5f, alpha(k == 0 ? c0 : k == 1 ? c1 : c2, on));
            }
        }
        m.net(SOFT, true, 3);
    }

    // ------------------------------------------------------------------ the crescents
    /** A crescent of light in the plane x, y round a place: a bright outer edge, its colour thinning inward, both ends run out to nothing. {@code half} = half its angle, {@code deep} = how far the light reaches in, as a part of the radius. */
    private static void slash(MagicMesh m, float cx, float cy, float cz, float xx, float xy, float xz, float yx, float yy, float yz, float r, float mid, float half, float deep, int edge, int c, float on) {
        if (on <= 0.01f || r < 0.05f) return;
        for (int i = 0; i <= 12; i++) {
            float f = i / 6f - 1, a = mid + half * f, s = 1 - f * f, u = cos(a), v = sin(a);
            for (int k = 0; k < 4; k++) {
                float q = r * (1 - deep * s * (k == 0 ? -0.05f : k == 1 ? 0 : k == 2 ? 0.28f : 1));
                m.node(cx + (xx * u + yx * v) * q, Math.max(0.05f, cy + (xy * u + yy * v) * q), cz + (xz * u + yz * v) * q, 0.5f, 0.5f, alpha(k == 1 ? edge : c, on * (k == 0 || k == 3 ? 0 : k == 1 ? Math.min(1, s * 2.5f) : 0.62f * s)));
            }
        }
        m.net(SOFT, true, 4);
    }

    /** One crescent on its way down, edge first, with two paler ones behind it: it peels off the rim of the moon, where you see the rim, and never comes out of the disc. {@code s} 0..1. */
    private static void fall(MagicMesh m, float y, float x1, float z1, float s, float r0, float r1) {
        float gx = x1, gy = 0.2f - y, gz = z1 - Z, away = gx * V[0] + gy * V[1] + gz * V[2];
        gx -= away * V[0]; gy -= away * V[1]; gz -= away * V[2];
        float far = MR * 0.98f / Math.max(0.5f, (float) Math.sqrt(gx * gx + gy * gy + gz * gz)), x0 = gx * far + V[0] * 0.3f, y0 = y + gy * far + V[1] * 0.3f, z0 = Z + gz * far + V[2] * 0.3f;
        for (int k = 0; k < 3; k++) {
            float g = s - 0.09f * k;
            if (g <= 0) continue;
            float f = (float) Math.pow(g, 1.2), dx = x1 - x0, dy = 0.2f - y0, dz = z1 - z0, l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz), r = mix(r0, r1, f), x = x0 + dx * f, h = y0 + dy * f, z = z0 + dz * f;
            dx /= l; dy /= l; dz /= l;
            float ex = m.eye(0) - x, ey = m.eye(1) - h, ez = m.eye(2) - z, sx = dy * ez - dz * ey, sy = dz * ex - dx * ez, sz = dx * ey - dy * ex, q = Math.max(1e-3f, (float) Math.sqrt(sx * sx + sy * sy + sz * sz));
            slash(m, x - dx * r, h - dy * r, z - dz * r, dx, dy, dz, sx / q, sy / q, sz / q, r, 0, 1.25f, 0.62f, PALE, RED, clamp(s * 6) * (k == 0 ? 1 : k == 1 ? 0.45f : 0.2f));
        }
    }

    /** Where one lands: a flash, a scar of light in the shape of a crescent, fine rings, and red sparks thrown up. */
    private static void land(MagicMesh m, float x, float z, float u, float size, float turn, int sparks) {
        if (u <= 0 || u >= 1) return;
        float left = 1 - u, f = left * left * left;
        m.sprite(SPARK, true, x, 0.3f + 0.3f * size, z, 0.8f * size * f, 0, alpha(blend(RED, PALE, 0.5f), left)); m.sprite(SOFT, true, x, 0.3f * size, z, 1.5f * size, 0, alpha(RED, 0.7f * f));
        m.sign(SOFT, true, x, 0.06f, z, 0, 1, 0, 1.7f * size, 0, alpha(BLOOD, left));
        slash(m, x, 0.12f, z, 1, 0, 0, 0, 0, 1, size * (0.55f + 0.5f * ease(u * 1.6f)), turn, 1.7f, 0.7f, PALE, RED, Math.min(1, left * 1.5f));
        hoop(m, x, z, size * 1.6f, u * 1.3f, RED);
        for (int k = 0, n = m.some(sparks, 4); k < n; k++) {
            float a = k * 2.4f + turn, d = size * (0.25f + 0.9f * ease(u)) * (0.5f + 0.6f * rnd(k, 7)), h = 0.1f + size * (2.2f + 2 * rnd(k, 8)) * u * (1.25f - u);
            m.streak(SPARK, true, x + cos(a) * d, h, z + sin(a) * d, cos(a) * 0.15f, 0.5f * (1 - 1.6f * u), sin(a) * 0.15f, 0.12f, alpha(BLOOD, left), alpha(k % 3 == 0 ? PALE : RED, left));
        }
    }

    private static void hoop(MagicMesh m, float x, float z, float wide, float e, int c) {
        if (e <= 0 || e >= 1) return;
        float r = wide * ease(e), w = 0.07f + 0.02f * wide;
        m.ring(0, Math.max(0.01f, r - w * 2.5f), alpha(BLOOD, 0)); m.ring(0, r, alpha(c, 1 - e)); m.ring(0, r + w, alpha(BLOOD, 0));
        m.turned(SOFT, true, x, 0.1f, z, 0, 1, 0, wide > 3 ? 36 : 20, 0, 0, 0.5f, 0.5f, 0, EVEN);
    }

    private static void strike(MagicMesh m, float t, float y) {
        if (t > 25 && t < HIT) fall(m, y, 0, Z, (t - 25) / 4, MR * 1.02f, 3.1f);
        float u = (t - HIT) / 13;
        if (u > 0 && u < 1) {
            land(m, 0, Z, u, 2.7f, -0.6f, 20);
            for (int k = 0; k < 2; k++) hoop(m, 0, Z, R * 1.05f, (t - HIT - 2 * k) / 10, k == 0 ? PALE : RED);
            float w = clamp((t - HIT) / 9), r = mix(1.2f, R * 0.97f, ease(w)), a = (1 - w) * (1 - w), h = 2.6f * (1 - 0.5f * w);      // a low wall of red light runs out with it
            if (w < 1) { m.ring(0, r * 0.97f, alpha(blend(RED, PALE, 0.6f), 0.9f * a)); m.ring(h * 0.35f, r, alpha(RED, 0.75f * a)); m.ring(h, r * 1.04f, alpha(BLOOD, 0)); m.turned(STREAK, true, 0, 0.05f, Z, 0, 1, 0, 32, 4, 0.5f, 0, t * 0.01f, 0.02f, EVEN); }
        }
        for (int k = 0; k < 5; k++) {
            float at = LAND + LATER * k, a = k * 2.4f + 0.7f, d = R * 0.86f * (float) Math.sqrt((k + 0.6f) / 5), x = cos(a) * d, z = Z + sin(a) * d;
            if (t > at - FALL && t < at) fall(m, y, x, z, (t - at + FALL) / FALL, 0.85f, 1.25f);
            land(m, x, z, (t - at) / 8, 1.05f, a, 8);
        }
    }

    // ------------------------------------------------------------------ his cut
    private static void cut(MagicMesh m, float t) {
        float up = span(t, 1, 7, 18, 24);
        if (up > 0) for (int i = 0; i < 8; i++) {                                   // moonlight gathers over his lifted arms
            float f = frac(t * 0.07f + i / 8f), a = i * 2.4f + 2.5f * f, d = 1.3f * (1 - f);
            m.sprite(SPARK, true, cos(a) * d, 2.4f + 0.7f * (1 - f), 0.1f + sin(a) * d, 0.24f * sin(PI * f), 0, alpha(i % 2 == 0 ? SILVER : VIOLET, up));
        }
        float s = (t - 23.5f) / 3.5f, on = clamp(s * 5) * (1 - smooth((t - 27) / 4));
        if (on > 0) {                                                               // and falls with them: one long stroke from over his head to the ground before him
            float e = ease(s), a1 = 2.0f - 2.7f * e, a0 = Math.min(2.0f, a1 + 2.2f * (1 - 0.35f * smooth((t - 27) / 4)));
            slash(m, 0, 1.25f, 0.25f, 0.18f, 0, 0.984f, -0.30f, 0.954f, 0.05f, 1.95f, (a0 + a1) / 2, (a0 - a1) / 2 + 0.05f, 0.42f, PALE, RED, on);
        }
    }
}
