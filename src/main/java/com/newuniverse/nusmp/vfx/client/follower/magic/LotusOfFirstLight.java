package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Lotus of First Light: dew gathers in the hands, one drop falls and a shining pool opens, a great lotus of light unfolds on it, the small sun climbs out of its heart, and ribbons of dawn run to the allies and circle them. */
final class LotusOfFirstLight {
    private static final int ROSE = 0xFFFF9FC0, DEEP = 0xFFDB4C86, GOLD = 0xFFFFC04A, AMBER = 0xFFFF8A34, PALE = 0xFFFFEFD2, POND = 0xFF26356E, SKY = 0xFF8FD0F0;
    /** Where the sun is held, and how high it climbs; the allies the ribbons run to (x, z). */
    private static final float HY = 1.3f, HZ = 0.75f, TOP = 4.35f;
    private static final float[] ALLY = {3, 2, -3, 2.5f};

    private LotusOfFirstLight() {}

    static void draw(MagicMesh m, float t) {
        pool(m, t);
        dew(m, t);
        flower(m, t);
        sun(m, t);
        int n = m.places < 0 ? 2 : m.places;
        for (int i = 0; i < n; i++) gift(m, t, i, n);
        motes(m, t);
    }

    private static float sunY(float t) { return mix(HY + 0.75f * smooth((t - 10) / 8), TOP, smooth((t - 15) / 15)) + 0.07f * sin(t * 0.16f); }
    private static float sunZ(float t) { return HZ * (1 - smooth((t - 16) / 13)); }

    // ------------------------------------------------------------------ the pool
    private static void pool(MagicMesh m, float t) {
        float on = span(t, 9, 15, 53, 64), r = 5.7f * ease((t - 9) / 11) * (1 - 0.25f * smooth((t - 53) / 11));
        if (on <= 0) return;
        float lit = smooth((t - 16) / 14) * (1 - smooth((t - 52) / 10));
        m.ring(0, 0.01f, alpha(blend(0xFF5A4488, 0xFFE8A070, lit), 0.9f * on)); m.ring(0, r * 0.38f, alpha(blend(0xFF4A3F86, 0xFFC06A8A, lit), 0.88f * on)); m.ring(0, r * 0.72f, alpha(blend(POND, 0xFF5C5698, lit), 0.85f * on)); m.ring(0, r * 0.9f, alpha(POND, 0.75f * on)); m.ring(0, r * 1.02f, alpha(POND, 0));
        m.turned(SOFT, false, 0, 0.03f, 0, 0, 1, 0, 36, 0, 0, 0.5f, 0.5f, 0, EVEN);
        if (lit > 0) for (int i = 0; i < 8; i++) {                       // the petals over it, mirrored as long soft smears
            float a = (i + 0.5f) * 0.7854f + 0.2f - 0.3927f, c = cos(a), d = sin(a);
            m.point(c * 1.2f, 0.045f, d * 1.2f, 0.7f, alpha(GOLD, 0.25f * lit)); m.point(c * 3.2f, 0.045f, d * 3.2f, 1.15f, alpha(ROSE, 0.45f * lit)); m.point(c * 5.3f, 0.045f, d * 5.3f, 0.3f, alpha(ROSE, 0));
            m.blade(SOFT, true, 0, 0.5f, -d, 0, c);
        }
        for (int k = 0; k < 2; k++) {                                   // light caught in the water, two nets of it sliding over each other
            m.ring(0, r * 0.1f, alpha(k == 0 ? GOLD : ROSE, 0.1f * on)); m.ring(0, r * 0.6f, alpha(k == 0 ? ROSE : SKY, 0.2f * on)); m.ring(0, r, alpha(k == 0 ? ROSE : SKY, 0));
            m.turned(FLAME, true, 0, 0.05f + 0.01f * k, 0, 0, 1, 0, 20, 7 + 2 * k, 1.9f, -t * 0.006f * (k + 1), k == 0 ? t * 0.004f : -t * 0.005f, 0.15f, EVEN);
        }
        for (int k = 0; k < 5; k++) {                                   // ripples
            float e = (t - 9 - k * 8.5f) / 20, w = r * ease(e) * 1.02f;
            if (e <= 0 || e >= 1) continue;
            float b = k == 3 ? 0.5f + 0.5f * e : 0.1f + 0.14f * e;     // the fourth is the wave of healing itself
            m.ring(0, Math.max(0.02f, w - b), alpha(PALE, 0.8f * (1 - e) * on)); m.ring(0.03f, w, alpha(PALE, 0.8f * (1 - e) * on)); m.ring(0, w + b, alpha(k == 3 ? GOLD : SKY, 0.8f * (1 - e) * on));
            m.turned(SOFT, true, 0, 0.07f, 0, 0, 1, 0, 40, 0, 1, 0, 0.5f, 0, EVEN);
        }
        float open = ease((t - 11) / 10);
        m.sigil(SIGIL_DAWN, 0, 0.09f, 0, 0, 1, 0, r * 0.94f * (0.4f + 0.6f * open), t * 0.012f, 0.03f, open, 0, alpha(GOLD, (0.62f - 0.22f * smooth((t - 18) / 10)) * on), alpha(GOLD, (0.55f - 0.25f * smooth((t - 18) / 10)) * on));
        float s = smooth((t - 15) / 12) * on;                             // the sun's own light lying on the water
        m.sign(SOFT, true, 0, 0.1f, 0, 0, 1, 0, 3.4f, 0, alpha(AMBER, 0.45f * s));
        for (int i = 0, n = m.some(16, 6); i < n; i++) {                  // glints
            float a = rnd(i, 31) * 6.283f, q = r * (0.35f + 0.6f * rnd(i, 32)), g = sin(t * (0.25f + 0.2f * rnd(i, 33)) + i * 2);
            if (g > 0) m.sprite(SPARK, true, cos(a) * q, 0.12f, sin(a) * q, 0.32f * g, 0, alpha(PALE, g * on));
        }
    }

    // ------------------------------------------------------------------ the gathering
    private static void dew(MagicMesh m, float t) {
        for (int i = 0, n = m.some(44, 16); i < n; i++) {                 // beads of light lift from the ground and run together in the hands
            float k = clamp((t + 1 - i * 0.24f) / 8.5f);
            if (k <= 0 || k >= 1) continue;
            float a = i * 2.4f, g = k * k * (3 - 2 * k);
            for (int q = 0; q <= 4; q++) {
                float f = clamp(g - 0.16f + 0.04f * q), r = (2.6f + 1.8f * rnd(i, 1)) * (1 - f), b = a + 1.7f * f;
                m.point(cos(b) * r, mix(0.1f + 0.5f * rnd(i, 2), HY, f * f) + 0.9f * sin(3.14f * f) * rnd(i, 3), sin(b) * r + HZ * f, 0.03f + 0.028f * q, alpha(i % 3 == 0 ? ROSE : GOLD, q / 4f * sin(3.14f * k)));
            }
            m.ribbon(RIBBON, true, 0.5f, 0);
            float r = (2.6f + 1.8f * rnd(i, 1)) * (1 - g), b = a + 1.7f * g;
            m.sprite(SPARK, true, cos(b) * r, mix(0.1f + 0.5f * rnd(i, 2), HY, g * g) + 0.9f * sin(3.14f * g) * rnd(i, 3), sin(b) * r + HZ * g, 0.2f + 0.16f * rnd(i, 5), 0, alpha(PALE, sin(3.14f * k)));
        }
        float bowl = span(t, 0, 7, 12, 18);
        m.light(0, sunY(t), HZ, 1.5f, GOLD, 0.75f * bowl);
        float d = (t - 5.5f) / 4;                                        // one drop falls from the hands; where it lands the pool opens
        if (d > 0 && d < 1) { float y = mix(HY - 0.2f, 0.1f, d * d); m.streak(LICK, true, 0, y - 0.12f, HZ + 0.25f, 0, 0.55f, 0, 0.13f, PALE, alpha(GOLD, 0.8f)); m.light(0, y, HZ + 0.25f, 0.5f, GOLD, 0.8f); }
        float s = (t - 9) / 8;
        if (s > 0 && s < 1) for (int i = 0; i < 12; i++) {                // its splash
            float a = i * 0.5236f, r = 0.2f + 1.3f * s, y = 0.1f + (1.5f + 0.7f * rnd(i, 4)) * s * (1 - s) * 2;
            m.streak(LICK, true, cos(a) * r, y, HZ + sin(a) * r, -cos(a) * 0.1f, 0.24f * (1 - 2 * s), -sin(a) * 0.1f, 0.07f, alpha(PALE, 1 - s), alpha(GOLD, 1 - s));
        }
    }

    // ------------------------------------------------------------------ the lotus
    private static void flower(MagicMesh m, float t) {
        for (int k = 0; k < 3; k++) {
            int n = k == 2 ? 6 : 8;
            for (int i = 0; i < n; i++) {
                float at = 12 + k * 1.5f + (i % 2) * 1.2f, up = ease((t - at) / 9), o = smooth((t - at - 3 - k * 2) / 13), free = clamp((t - 48 - (2 - k) * 1.5f - (i * 3 % n) * 0.7f) / 12);
                if (up <= 0 || free >= 1) continue;
                float breath = sin(t * 0.11f + i * 1.3f + k), a = (i + 0.5f * (k % 2)) * 6.2832f / n + 0.2f + 0.5f * free * (i % 2 == 0 ? 1 : -1);
                float tilt = mix(1.05f, k == 0 ? 0.04f : k == 1 ? 0.24f : 0.5f, o) + 0.025f * breath + (1.1f - 0.45f * k) * free, curl = mix(1.15f, k == 0 ? 0.7f : k == 1 ? 0.85f : 0.9f, o) - 0.7f * free;
                float l = (k == 0 ? 3.8f : k == 1 ? 2.6f : 1.5f) * up * (1 - 0.55f * free), w = (k == 0 ? 1.1f : k == 1 ? 0.85f : 0.55f) * up * (0.7f + 0.3f * o) * (1 - 0.45f * free), r = (k == 0 ? 1.15f : k == 1 ? 0.95f : 0.8f) + (1.5f + 0.7f * k) * free, on = 1 - smooth((free - 0.25f) / 0.75f);
                petal(m, cos(a) * r, 0.1f + 0.1f * k + 2.6f * free * free + 0.6f * free, sin(a) * r, a, tilt, curl, l, w, 0.42f - 0.2f * o, on, k == 0 ? DEEP : k == 1 ? AMBER : ROSE, k == 0 ? ROSE : k == 1 ? GOLD : PALE, 7 - k, t * 0.02f + i * 0.37f, k < 2);
            }
        }
    }

    /** How wide a petal is along its length: narrow foot, full belly, pointed end. */
    private static float belly(float f) { return 0.3f * (1 - f) * (1 - f) + 2.75f * (float) (Math.pow(f, 0.7f) * Math.pow(1 - f, 0.8f)); }

    /** A bent, cupped petal of light: a soft see-through skin, long veins, a deep edge and a thin bright rim. Foot at x, y, z; {@code a} round the flower; it starts at {@code tilt} over the ground and bends up by {@code curl}. */
    private static void petal(MagicMesh m, float x, float y, float z, float a, float tilt, float curl, float l, float w, float cup, float on, int deep, int tone, int n, float slide, boolean fine) {
        if (on <= 0.02f) return;
        float ca = cos(a), sa = sin(a), mid = tilt + curl * 0.5f, up = sin(cup), nx = -sin(mid) * ca * up, ny = cos(mid) * up, nz = -sin(mid) * sa * up, c = cos(cup);
        for (int q = 0; q <= n; q++) { float f = q / (float) n, b = w * belly(f); at(m, x, y, z, ca, sa, tilt, curl, l, f, nx, ny, nz, b * 0.6f, b * c * 1.2f, alpha(blend(blend(PALE, tone, 0.45f + f), deep, f * f * 0.9f), on * Math.min(0.9f, 0.4f + f))); }
        m.blade(SOFT, false, 0, 0.5f, -sa, 0, ca);
        for (int s = -1; s <= 1; s += 2) for (int k = fine ? 0 : 1; k < 2; k++) {
            float dx = -sa * c * s + nx, dy = ny, dz = ca * c * s + nz;
            for (int q = 0; q <= n; q++) { float f = q / (float) n, b = w * belly(f) * 0.5f; at(m, x, y, z, ca, sa, tilt, curl, l, f, dx, dy, dz, b, b, k == 0 ? alpha(tone, on * 0.2f) : alpha(blend(tone, deep, 0.3f + 0.5f * f), on * (0.05f + 0.22f * f))); }
            if (k == 0) m.blade(STREAK, true, 0.5f, -slide, dx, dy, dz);
            else m.blade(MOON, true, 0.4f, a, dx, dy, dz);
        }
        if (fine) for (int q = 0; q <= n; q++) { float f = q / (float) n; at(m, x, y, z, ca, sa, tilt, curl, l, f * 0.93f, 0, 0, 0, 0, 0.07f * (1 - 0.7f * f), alpha(tone, on * 0.45f * (1 - f) * Math.min(1, 0.2f + 3 * f))); }
        if (fine) m.ribbon(SOFT, true, 0, 0.5f);
        for (int q = -n; q <= n; q++) {
            float f = 1 - Math.abs(q) / (float) n, s = q < 0 ? -1 : 1, k = w * belly(f);
            at(m, x, y, z, ca, sa, tilt, curl, l, f, -sa * c * s + nx, ny, ca * c * s + nz, k * 0.97f, 0.05f, alpha(blend(tone, PALE, 0.25f + 0.6f * f), on * Math.min(0.85f, 0.04f + f)));
        }
        m.ribbon(SOFT, true, 0, 0.5f);
    }

    /** One point of a petal: on its middle line, {@code out} to the side given. */
    private static void at(MagicMesh m, float x, float y, float z, float ca, float sa, float tilt, float curl, float l, float f, float dx, float dy, float dz, float out, float half, int argb) {
        float g = Math.abs(curl) < 0.01f ? 0.01f : curl, r = l * (sin(tilt + g * f) - sin(tilt)) / g, h = l * (cos(tilt) - cos(tilt + g * f)) / g;
        m.point(x + ca * r + dx * out, y + h + dy * out, z + sa * r + dz * out, half, argb);
    }

    // ------------------------------------------------------------------ the sun
    private static void sun(MagicMesh m, float t) {
        float on = span(t, 4, 12, 52, 62), up = smooth((t - 15) / 15), end = clamp((t - 52) / 10), y = sunY(t), z = sunZ(t), r = (0.2f + 0.45f * up) * ease((t - 5) / 7) * (1 - end * end);
        if (on <= 0) return;
        float beat = 1 + 0.05f * sin(t * 0.4f), shine = up * on;
        m.halo(0, y, z, 1.2f, (1.2f + 3.2f * up) * beat, alpha(AMBER, 0.55f * on));
        m.halo(0, y, z, 0.8f, (0.6f + 1.3f * up) * beat, alpha(GOLD, 0.6f * on));
        for (int i = 0; i < 16; i++) {                                    // the fan of dawn rays
            float a = i * 0.3927f + t * 0.008f, s = sin(a), c = cos(a), l = (2.2f + 1.6f * rnd(i, 6) + 0.4f * sin(t * 0.13f + i * 1.7f)) * shine, tip = 0.16f + 0.3f * rnd(i, 7);
            if (l < 0.1f) continue;
            for (int q = 0; q <= 4; q++) { float f = q / 4f, g = r * 0.85f + l * 1.15f * f; m.point(c * g, y + s * g, z, mix(0.12f, tip * 1.35f, f), alpha(blend(PALE, AMBER, f * 1.2f), 0.5f * shine * (1 - f) * (1 - f * 0.4f))); }
            m.ribbon(SOFT, true, 0, 0.5f);
        }
        m.globe(MOON, false, 0, y, z, r, t * 0.03f, alpha(0xFFFFB03C, clamp(on * 1.5f)), EVEN);
        m.shell(FLAME, true, 0, y, z, r * 1.03f, t * 0.025f, alpha(AMBER, 0.45f * on), EVEN);
        m.shell(MOON, true, 0, y, z, r * 1.16f, -t * 0.04f, alpha(GOLD, 0.8f * on), RIM);
        m.halo(0, y, z, -r * 1.3f, r * 2.3f, alpha(GOLD, 0.45f * on));
        m.halo(0, y, z, -r * 1.1f, r * 1.35f, alpha(PALE, 0.62f * on));
        if (end > 0) { float f = sin(3.1416f * end); m.sprite(SPARK, true, 0, y, z, 1.5f * f, 0, alpha(PALE, 0.8f * f)); }
    }

    // ------------------------------------------------------------------ what each ally is given
    private static void gift(MagicMesh m, float t, int i, int all) {
        float x = m.places < 0 ? ALLY[i * 2] : m.place[i * 3], z = m.places < 0 ? ALLY[i * 2 + 1] : m.place[i * 3 + 2], go = (t - 26 - i * 1.5f) / 22, on = 1 - smooth((t - 50) / 10);
        if (go <= 0 || on <= 0) return;
        float sy = sunY(t), sz = sunZ(t), a0 = (float) Math.atan2(z - sz, x), head = smooth(go) * 1.35f;
        for (int k = 0; k < (all > 2 ? 1 : 3); k++) {                     // three (one each for three or four allies) ribbons: down from the sun in one arc, then round and up the ally
            int n = m.some(40, 20);
            for (int q = 0; q <= n; q++) {
                float f = clamp(head - 0.62f * (1 - q / (float) n) - 0.03f * k), h = smooth(f / 0.42f), g = clamp((f - 0.3f) / 0.7f), a = a0 + 3.1416f + k * 2.094f * smooth(f * 2) + g * 11, r = 0.85f * smooth((f - 0.2f) / 0.2f) * (1 - 0.35f * g);
                float px = mix(0, x, h) + cos(a) * r, pz = mix(sz, z, h) + sin(a) * r, py = mix(sy, 0.25f, h * h) + 1.1f * sin(3.1416f * h) + 2.5f * g * g;
                float tail = q / (float) n, thin = clamp((1 - f) * 5);
                m.point(px, py, pz, (0.04f + 0.1f * sin(3.1416f * tail)) * thin, alpha(blend(k == 0 ? GOLD : k == 1 ? ROSE : AMBER, GOLD, 0.2f), on * clamp(tail * 2.2f) * clamp((1.02f - tail) * 9) * 0.62f * thin));
            }
            m.ribbon(RIBBON, true, 3, -t * 0.1f);
        }
        float open = smooth((t - 36 - i * 1.5f) / 9), free = smooth((t - 52) / 9);
        if (open > 0) {
            m.sign(SIGIL_DAWN, true, x, 0.12f, z, 0, 1, 0, 1.15f * open, -t * 0.02f, alpha(GOLD, 0.55f * on));
            for (int k = 0, p = all > 2 ? 3 : 6; k < p; k++) { float a = k * 6.2832f / p + i; petal(m, x + cos(a) * (0.35f + 0.4f * free), 0.1f + 0.8f * free, z + sin(a) * (0.35f + 0.4f * free), a, mix(1.2f, 0.45f, open) + free, 0.9f - 0.5f * free, 0.95f * open, 0.32f * open, 0.3f, on, DEEP, ROSE, 4, t * 0.02f, false); }
            m.sprite(SOFT, true, x, 1.1f, z, 1.5f * open, 0, alpha(GOLD, 0.42f * on));
            for (int k = 0; k < 9; k++) { float f = frac(t * 0.035f + rnd(k, 41 + i)), a = k * 2.4f + t * 0.05f; m.sprite(SPARK, true, x + cos(a) * 0.55f, 0.2f + 2.3f * f, z + sin(a) * 0.55f, 0.2f * sin(3.1416f * f), 0, alpha(PALE, on * open)); }
        }
    }

    // ------------------------------------------------------------------ loose petals and motes
    private static void motes(MagicMesh m, float t) {
        for (int i = 0, n = m.some(30, 12); i < n; i++) {
            float k = (t - 20 - 30 * rnd(i, 51)) / (16 + 8 * rnd(i, 52));
            if (k <= 0 || k >= 1) continue;
            float a = rnd(i, 53) * 6.283f + k * 1.3f, r = 1 + 3.4f * rnd(i, 54) + 0.6f * k, y = 0.3f + (2.5f + 2.5f * rnd(i, 55)) * k, s = sin(3.1416f * k), x = cos(a) * r + 0.2f * sin(t * 0.2f + i), z = sin(a) * r;
            if (i % 2 == 0) m.sprite(SPARK, true, x, y, z, 0.16f + 0.12f * rnd(i, 56), 0, alpha(i % 4 == 0 ? GOLD : PALE, s));
            else petal(m, x, y, z, a + t * 0.09f, 0.4f + sin(t * 0.13f + i), 0.9f, 0.42f, 0.13f, 0.3f, s, DEEP, ROSE, 2, 0, false);
        }
    }
}
