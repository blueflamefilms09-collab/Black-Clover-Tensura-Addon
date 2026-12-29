package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Meteor Constellation: seven sparks leave her bow and become seven dark stars, lines of light join them, nebula light fills the figure until it is a great bow over the field; it is drawn, its arrow kindles the star in the grip, and star after star burns out of it and falls. The stones of the meteors and the broken ground stay solid. */
final class MeteorConstellation {
    private static final int WHITE = 0xFFF9F0FF, LILAC = 0xFFCDA6FF, VIOLET = 0xFF8E44F2, INDIGO = 0xFF3C28A8, ROSE = 0xFFE468D8, GOLD = 0xFFFFC868, NIGHT = 0xFF130A26;
    private static final float CZ = 11, R = 8, TOP = 10.6f, TAU = 6.2832f, NY = -0.9536f, NZ = 0.3011f;
    /** The seven stars: across, and how far forward (down) in the plane of the bow; the same numbers as the solid file. */
    private static final float[] SX = {-7.7f, -6.1f, -3.4f, 0, 3.4f, 6.1f, 7.7f}, SY = {-1.1f, 1.5f, 3.1f, 2.6f, 3.1f, 1.5f, -1.1f};
    /** The meteors: x and z from the middle, the tick each leaves, the star it was. */
    private static final float[] DX = {0, -4.8f, 4.4f, -2.6f, 4.2f}, DZ = {0.2f, 2.4f, -2.2f, -4.6f, 4.4f};
    private static final int[] GO = {24, 29, 34, 39, 44}, STAR = {3, 1, 5, 0, 6};

    private MeteorConstellation() {}

    static void draw(MagicMesh m, float t) {
        if (t >= 76) return;
        float pull = ease((t - 14) / 9) * (t < 24 ? 1 : (1 - ease((t - 24) / 2)) - 0.22f * sin((t - 24) * 1.5f) * (float) Math.exp(-(t - 24) * 0.28f)), end = smooth((t - 50) / 18);
        field(m, t);
        for (int i = 0; i < 5; i++) smoke(m, t, i);
        bow(m, t, pull, end);
        stars(m, t, pull, end);
        arrow(m, t, pull);
        for (int i = 0; i < 5; i++) { meteor(m, t, i); crater(m, t, i); }
    }

    /** A place in the plane of the bow; the limbs bend with the draw. */
    private static float x(float x, float pull) { return x * (1 - 0.0016f * x * x * pull); }
    private static float down(float x, float y, float pull) { return y - 0.021f * x * x * pull; }
    private static float y(float t, float x, float d) { return TOP - d * 0.95f + 0.1f * sin(t * 0.15f + x); }
    private static float z(float d) { return CZ + d * 0.3f; }
    /** The smooth line through the stars, {@code f} 0..6, a little beyond both ends where the tips curl forward. */
    private static float at(float[] v, float f, boolean across) {
        if (f < 0 || f > 6) { float o = f < 0 ? -f : f - 6; return across ? (f < 0 ? -1 : 1) * (7.7f + 1.1f * o) : -1.1f - 0.9f * o + 1.9f * o * o; }
        int i = Math.min(5, (int) f); float k = f - i, a = i == 0 ? 2 * v[0] - v[1] : v[i - 1], b = v[i], c = v[i + 1], d = i == 5 ? 2 * v[6] - v[5] : v[i + 2];
        return b + 0.5f * k * (c - a + k * (2 * a - 5 * b + 4 * c - d + k * (3 * (b - c) + d - a)));
    }
    private static float lit(int i) { return 1.5f + 2 * i; }
    private static float gone(int i) { for (int k = 0; k < 5; k++) if (STAR[k] == i) return GO[k]; return 58 + i; }

    private static void bow(MagicMesh m, float t, float pull, float end) {
        float fill = smooth((t - 8) / 9), left = fill * (1 - end) * (1 - 0.3f * smooth((t - 24) / 24)), beat = 1 + 0.35f * span(t, 15, 23, 24, 28);
        float ex = m.eye(0), ey = m.eye(1) - TOP, ez = m.eye(2) - CZ, thin = 1 - 0.5f * smooth((Math.abs(ex) / Math.max(1, (float) Math.sqrt(ex * ex + ey * ey + ez * ez)) - 0.6f) / 0.35f);      // seen along its plane both limbs lie over each other
        for (int i = 0; i < 6; i++) {                                          // the constellation: a soft line from star to star
            float k = smooth((t - lit(i) - 0.6f) / 2.2f), on = (1 - 0.65f * fill) * (1 - end) * Math.min(1, 2 - fill);
            if (k <= 0 || on <= 0.02f) continue;
            float xa = x(SX[i], pull), da = down(SX[i], SY[i], pull), xb = mix(xa, x(SX[i + 1], pull), k), db = mix(da, down(SX[i + 1], SY[i + 1], pull), k);
            for (int o = 0; o < 2; o++) { for (int q = 0; q <= 4; q++) { float f = q / 4f, X = mix(xa, xb, f), d = mix(da, db, f); m.point(X, y(t, X, d), z(d), o == 0 ? 0.3f : 0.055f, alpha(o == 0 ? VIOLET : WHITE, on * (o == 0 ? 0.4f : 0.45f + 0.5f * Math.abs(2 * f - 1)))); } m.ribbon(o == 0 ? SOFT : RIBBON, true, o == 0 ? 0 : 1, o == 0 ? 0.5f : t * 0.04f); }
        }
        if (left > 0.01f) {
            for (int i = 0, n = m.some(26, 12); i < n; i++) {                    // the nebula it is made of: slow clouds of several colours round the limb
                float f = 6.2f * (i + 0.5f) / n - 0.1f, X = at(SX, f, true), d = down(X, at(SY, f, false), pull), o = (rnd(i, 1) - 0.5f) * 1.3f, w = Math.abs(f - 3) < 0.6f ? 0.75f : 1.15f;
                X = x(X, pull) * (1 + 0.03f * o);
                m.sprite(SMOKE, true, X, y(t, X, d) + o * 0.5f - 2.2f * end * rnd(i, 2), z(d) + (rnd(i, 3) - 0.5f) * 1.3f, w * (0.8f + 0.5f * rnd(i, 4)) * (1 + 0.7f * end), i + t * (i % 2 == 0 ? 0.02f : -0.025f), alpha(i % 4 == 0 ? ROSE : i % 4 == 2 ? VIOLET : INDIGO, left * (0.35f + 0.65f * thin) * (i % 4 == 0 ? 0.6f : 0.78f)));
            }
            for (int o = 0; o < 5; o++) {
                int n = 34;
                for (int q = 0; q <= n; q++) {
                    float f = mix(-0.75f, 6.75f, q / (float) n), in = clamp((fill * 1.25f - Math.abs(f - 3) / 3.75f) * 5), X = at(SX, f, true), d = down(X, at(SY, f, false), pull), u = Math.abs(f - 3) / 3.75f, thick = (1 - 0.92f * u * u * u) * (0.5f + 0.5f * smooth(u * 4)) * beat;
                    X = x(X, pull);
                    float off = o == 3 ? 0.17f * thick : o == 4 ? -0.17f * thick : 0;
                    m.point(X, y(t, X, d - off * 2), z(d - off * 2), (o == 0 ? 1.3f : o == 1 ? 1.05f : o == 2 ? 0.52f : 0.045f) * thick, alpha(o == 0 ? INDIGO : o == 1 ? blend(INDIGO, 0xFFD03CC8, 0.5f + 0.5f * sin(f * 2.1f - t * 0.1f)) : o == 2 ? blend(VIOLET, 0xFF5A8CFF, 0.5f + 0.5f * sin(f * 1.7f + 2 + t * 0.07f)) : f > 2.6f && f < 3.4f ? GOLD : WHITE, in * left * thin * (o == 0 ? 0.62f : o == 1 ? 0.58f : o == 2 ? 0.44f : 0.6f)));
                }
                m.ribbon(o == 0 ? SOFT : o == 2 ? FLAME : RIBBON, true, o == 0 ? 0 : o == 1 ? 5 : o == 2 ? 7 : 8, o == 0 ? 0.5f : t * (o == 2 ? -0.03f : 0.02f));
            }
            for (int i = 0, n = m.some(44, 16); i < n; i++) {                    // star dust drifting in it from the grip to the tips
                float k = frac(rnd(i, 11) + t * (0.006f + 0.01f * rnd(i, 12))), f = 3 + (i % 2 == 0 ? 3.6f : -3.6f) * k, X = at(SX, f, true), d = down(X, at(SY, f, false), pull) + (rnd(i, 13) - 0.5f) * 1.5f, tw = 0.55f + 0.45f * sin(t * (0.3f + 0.3f * rnd(i, 14)) + i);
                m.sprite(SPARK, true, x(X, pull), y(t, X, d) - 3 * end * rnd(i, 15), z(d) + (rnd(i, 16) - 0.5f) * 1.2f, 0.14f + 0.2f * rnd(i, 17) * rnd(i, 18), 0, alpha(i % 6 == 0 ? GOLD : i % 3 == 0 ? LILAC : WHITE, tw * Math.min(1, left * 1.6f)));
            }
        }
        float s = smooth((t - 11) / 4) * (1 - smooth((t - 28) / 7));                // the string, singing after the shot
        if (s > 0) {
            float xt = x(7.7f, pull), dt = down(7.7f, -1.1f, pull), nock = nock(pull);
            for (int side = -1; side <= 1; side += 2) for (int o = 0; o < 2; o++) {
                for (int q = 0; q <= 5; q++) { float f = q / 5f * smooth((t - 11) / 3), X = side * mix(xt, 0, f), d = mix(dt, nock, f) + (t > 24 ? 0.25f * sin(t * 3.1f) * (float) Math.exp(-(t - 24) * 0.35f) * sin(3.1416f * 0.5f * f) : 0); m.point(X, mix(y(t, side * xt, d), y(t, 0, d), f), z(d), o == 0 ? 0.22f : 0.045f, alpha(o == 0 ? VIOLET : WHITE, s * (o == 0 ? 0.4f : 0.9f))); }
                m.ribbon(o == 0 ? SOFT : RIBBON, true, o == 0 ? 0 : 2, o == 0 ? 0.5f : t * 0.1f);
            }
        }
    }
    private static float nock(float pull) { return -1.1f - 3.4f * pull; }

    /** Her dark stars: a black heart in a thin burning rim, with a cross of light. Each comes as a spark from her own bow. */
    private static void stars(MagicMesh m, float t, float pull, float end) {
        for (int i = 0; i < 7; i++) {
            float at = lit(i), sx = x(SX[i], pull), d = down(SX[i], SY[i], pull), sy = y(t, SX[i], d), sz = z(d), k = (t - at + 4) / 4, on = ease((t - at) / 3) * (1 - smooth((t - gone(i) + 1) / 3)), big = i % 3 == 0 ? 1.25f : 0.95f, flash = clamp(1 - (t - at) / 5);
            if (k > 0 && k < 1.35f) {
                for (int q = 0; q <= 8; q++) { float f = clamp(k - 0.05f * (8 - q)), g = ease(f * 0.8f) / ease(0.8f); m.point(mix(0.25f, sx, f) * (0.4f + 0.6f * f) + 0.6f * sx * 0.4f * f * (1 - f), mix(1.9f, sy, g), mix(0.7f, sz, f), 0.02f + 0.13f * q / 8f, alpha(q > 5 ? WHITE : LILAC, q / 8f * clamp((1.35f - k) * 3))); }
                m.ribbon(FLAME, true, 0.8f, -t * 0.1f);
                if (k < 1) { float g = ease(k * 0.8f) / ease(0.8f); m.sprite(SPARK, true, mix(0.25f, sx, k) * (0.4f + 0.6f * k) + 0.24f * sx * k * (1 - k), mix(1.9f, sy, g), mix(0.7f, sz, k), 0.5f, 0, WHITE); }
            }
            if (t < at || on <= 0) continue;
            float r = 0.3f * big * on, tw = 1 + 0.12f * sin(t * 0.4f + i * 2);
            m.halo(sx, sy, sz, 0.4f, 1.7f * big * on, alpha(VIOLET, 0.55f * on));
            m.sprite(SPARK, true, sx, sy, sz, (1.35f * big + 1.8f * flash * flash) * tw * on, 0, alpha(i % 3 == 0 ? GOLD : LILAC, on)); m.sprite(SPARK, true, sx, sy, sz, (0.75f * big + flash) * on, 0.785f, alpha(WHITE, 0.9f * on));
            m.orb(MOON, false, sx, sy, sz, r, 0, NIGHT, EVEN, 12);
            float ex = m.eye(0) - sx, ey = m.eye(1) - sy, ez = m.eye(2) - sz;
            m.ring(r * 0.4f, r * 0.92f, alpha(WHITE, on)); m.ring(r * 0.4f, r * 1.2f, alpha(LILAC, 0.8f * on)); m.ring(0, r * 1.9f, alpha(VIOLET, 0.04f * on));
            m.turned(FLAME, true, sx, sy, sz, ex, ey, ez, 14, 2, 0.6f, -t * 0.03f, t * 0.02f + i, 0.3f, EVEN);
        }
    }

    /** The arrow on the string: a flame drawn out thin, with a star for its head. When it is loosed it runs through the star in the grip, sets it alight and burns up in the nose of the first meteor. */
    private static void arrow(MagicMesh m, float t, float pull) {
        float made = smooth((t - 12) / 6), w = Math.max(0, t - 24), on = made * (1 - smooth((t - 27) / 4));
        if (on <= 0) return;
        float full = 8.2f * made, d = nock(t < 24 ? pull : 1), g = smooth(w / 3), f0 = run(w), dy = NY, dz = NZ;
        float hx = 0, hy = y(t, 0, d) + NY * full, hz = z(d) + NZ * full;
        if (w > 0) {                                                             // from its place on the string to just ahead of the falling star, turning into that star's path
            float vx = px(0, 1) - px(0, 0), vy = py(0, 1) - py(0, 0), vz = pz(0, 1) - pz(0, 0), l = (float) Math.sqrt(vx * vx + vy * vy + vz * vz);
            dy = mix(NY, vy / l, g); dz = mix(NZ, vz / l, g);
            hy = mix(hy, py(0, f0) + 1.9f * vy / l, g); hz = mix(hz, pz(0, f0) + 1.9f * vz / l, g);
        }
        float len = mix(full, 2.2f, ease(w / 3.2f)), x = hx, y0 = hy - dy * len, z0 = hz - dz * len, glow = 1 + 0.35f * span(t, 17, 23, 24, 28);
        for (int o = 0; o < 4; o++) {                                            // a violet breath, two strands of flame that wind round each other, and a hair of white in the middle
            for (int q = 0; q <= 10; q++) {
                float f = q / 10f, turn = f * 7 - t * 0.5f + o * 3.1416f, off = o == 1 || o == 2 ? 0.1f * sin(3.1416f * f) : 0, half = o == 0 ? 0.55f : o == 3 ? 0.035f : 0.24f;
                m.point(x + off * cos(turn), y0 + dy * len * f + off * sin(turn) * NZ, z0 + dz * len * f - off * sin(turn) * NY, half * glow * (0.35f + 0.65f * sin(3.1416f * (0.1f + 0.8f * f))), alpha(o == 0 ? VIOLET : o == 3 ? blend(LILAC, WHITE, f) : blend(VIOLET, o == 1 ? LILAC : ROSE, f), on * (o == 0 ? 0.42f : o == 3 ? 0.75f : 0.72f) * smooth(f * 6 + 0.1f)));
            }
            m.ribbon(o == 0 ? SOFT : o == 3 ? RIBBON : FLAME, true, o == 0 ? 0 : 1.6f, o == 0 ? 0.5f : -t * 0.1f + o * 0.4f);
        }
        for (int k = 0; k < 3; k++) {                                            // three feathers of light that sweep back from the shaft
            float a = k * TAU / 3 + 0.5f, c = cos(a), s = sin(a), vy = -NZ * s, vz = NY * s;
            for (int q = 0; q <= 5; q++) { float f = q / 5f, r = 0.75f * f * (1.6f - 0.6f * f) * made, b = len * 0.24f * (1 - f) - 0.5f * f; m.point(x + c * r, y0 + dy * b + vy * r, z0 + dz * b + vz * r, 0.3f * sin(3.1416f * (0.08f + 0.84f * f)), alpha(blend(LILAC, VIOLET, f), on * (1 - g) * (0.9f - 0.45f * f))); }
            m.ribbon(FLAME, true, 0.7f, t * 0.05f + k * 0.3f);
        }
        m.ring(-1.5f * made, 0.02f, alpha(GOLD, 0.5f * on)); m.ring(-1.1f * made, 0.36f, alpha(LILAC, 0.7f * on)); m.ring(0, 0.18f, alpha(WHITE, on)); m.ring(0.9f * made, 0.01f, alpha(WHITE, on));
        m.turned(FLAME, true, hx, hy, hz, 0, dy, dz, 10, 2, 0.8f, -t * 0.08f, t * 0.05f, 0.3f, EVEN);
        m.sprite(SPARK, true, hx, hy, hz, 1.4f * glow * on, 0, alpha(GOLD, on)); m.light(hx, hy, hz, glow, LILAC, 0.5f * on);
        float in = span(t, 14, 18, 22, 24);
        if (in > 0) for (int i = 0, n = m.some(26, 10); i < n; i++) {               // light is drawn into it out of the bow
            float k = frac(t * 0.09f + rnd(i, 21)), a = i * 2.4f, r = 4.2f * (1 - k), c = 0.55f + 0.35f * rnd(i, 22), X = cos(a) * r, Y = y0 + dy * len * c + sin(a) * r * 0.6f, Z = z0 + dz * len * c + sin(a * 1.7f) * r * 0.5f;
            m.streak(SPARK, true, X, Y, Z, -cos(a) * 0.9f * (0.4f + k), -sin(a) * 0.54f * (0.4f + k), 0, 0.09f, alpha(VIOLET, in * k), alpha(i % 4 == 0 ? GOLD : WHITE, in * smooth(k * 3)));
        }
        w /= 6;
        if (w > 0 && w < 1) { float dd = 2.6f; m.light(0, y(t, 0, dd), z(dd), 4 * (1 - w), VIOLET, 1 - w); m.sprite(SPARK, true, 0, y(t, 0, dd), z(dd), 3.4f * (1 - w) * (1 - w), 0, alpha(LILAC, 1 - w)); }
    }

    private static float px(int i, float f) { return mix(SX[STAR[i]], DX[i], f); }
    private static float py(int i, float f) { return mix(y(0, SX[STAR[i]], SY[STAR[i]]), 0, f) + 0.4f; }
    private static float pz(int i, float f) { return mix(z(SY[STAR[i]]), CZ + DZ[i], f); }
    private static float run(float u) { return (float) Math.pow(clamp(u / 9), 1.5); }

    /** A burning stone: a torn coat of fire that streams back from its nose, and a long tail. */
    private static void meteor(MagicMesh m, float t, int i) {
        float u = t - GO[i], big = i == 0 ? 1.25f : 1;
        if (u <= 0 || u >= 14) return;
        float tail = 1 - clamp((u - 9) / 5), land = smooth((u - 7.8f) / 1.6f), r = 0.8f * big * ease(u / 9 * 4), f = run(u), x = px(i, f), y = py(i, f), z = pz(i, f), dx = px(i, 1) - px(i, 0), dy = py(i, 1) - py(i, 0), dz = pz(i, 1) - pz(i, 0), l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        dx /= l; dy /= l; dz /= l;
        for (int o = 0; o < 3; o++) {
            for (int q = 0; q <= 10; q++) { float k = q / 10f, g = run(u - (o == 1 ? 4.6f : 3.4f) * (1 - k)), wob = (o == 0 ? 0.16f : 0.05f) * (1 - k) * sin(k * 11 + t * 0.9f + i); m.point(px(i, g) + wob, py(i, g), pz(i, g) + wob, (o == 0 ? 1.15f : o == 1 ? 0.8f : 0.2f) * big * (0.08f + 0.92f * k) * (o == 1 ? 0.75f : 1) * (1 - 0.94f * land * smooth((k - 0.35f) / 0.65f)), alpha(o == 0 ? blend(INDIGO, VIOLET, k) : o == 1 ? blend(VIOLET, ROSE, k) : blend(VIOLET, WHITE, k), tail * (0.15f + 0.85f * k) * (o == 0 ? 0.75f : 0.95f))); }
            m.ribbon(o == 0 ? FLAME : o == 1 ? FLAME : RIBBON, true, 1.5f + o * 0.4f, -t * (0.08f + 0.03f * o));
        }
        if (u > 9) return;
        m.halo(x, y, z, 0.9f, 3.1f * big * ease(u / 3), alpha(VIOLET, 0.6f));
        for (int k = 0; k < 2; k++) {
            float w = k == 0 ? 1.45f : 1.12f;
            m.ring(r * 1.55f, 0.05f, alpha(GOLD, 0.9f)); m.ring(r * 1.05f, r * 0.8f * w, alpha(k == 0 ? GOLD : ROSE, 0.7f)); m.ring(0, r * 1.05f * w, alpha(k == 0 ? ROSE : VIOLET, 0.72f)); m.ring(-r * 1.8f, r * 0.95f * w, alpha(VIOLET, 0.6f)); m.ring(-r * (k == 0 ? 4.4f : 3.2f), r * 0.35f, alpha(INDIGO, 0.05f));
            m.turned(FLAME, true, x, y, z, dx, dy, dz, 12, 2, 1.3f, t * (0.12f + 0.04f * k), t * 0.03f * (k == 0 ? 1 : -1), 0.4f, CORE);
        }
        m.light(x + dx * r, y + dy * r, z + dz * r, 1.3f * big, GOLD, 0.75f);
        for (int k = 0, n = m.some(12, 6); k < n; k++) {
            float e = frac(t * 0.14f + rnd(k, 30 + i)), g = run(u - 4 * e), a = k * 2.4f + i, s = (0.5f + 1.1f * e) * big;
            m.streak(SPARK, true, px(i, g) + cos(a) * s, py(i, g) + sin(a) * s * 0.6f, pz(i, g) + sin(a) * s, -dx * 0.8f, -dy * 0.8f, -dz * 0.8f, 0.09f, alpha(k % 3 == 0 ? GOLD : WHITE, 1 - e), alpha(VIOLET, 0.6f * (1 - e)));
        }
    }

    /** Night-coloured smoke that hangs where a stone has flown, and the dust it throws up. Drawn before the light. */
    private static void smoke(MagicMesh m, float t, int i) {
        float u = t - GO[i];
        if (u <= 1 || u > 32) return;
        for (int k = 0; k < 7; k++) {
            float at = 2.2f + 0.95f * k, e = (u - at) / 13;
            if (e <= 0 || e >= 1) continue;
            float g = run(at), a = k * 2.1f + i;
            m.sprite(SMOKE, false, px(i, g) + 0.5f * e * cos(a), py(i, g) + 0.7f * e, pz(i, g) + 0.5f * e * sin(a), (0.55f + 0.9f * e) * (i == 0 ? 1.2f : 1), a + e, alpha(blend(0xFF5A3A9A, NIGHT, e * 1.6f), 0.62f * smooth(e * 6) * (1 - e)));
        }
        for (int k = 0, n = m.some(9, 5); k < n; k++) {
            float e = (u - 9 - 0.5f * rnd(k, 41)) / (13 + 5 * rnd(k, 42));
            if (e <= 0 || e >= 1) continue;
            float a = k * 2.4f + i, r = 0.6f + 2.3f * ease(e);
            m.sprite(SMOKE, false, DX[i] + cos(a) * r, 0.4f + 1.1f * e * (0.5f + rnd(k, 43)), CZ + DZ[i] + sin(a) * r, 0.6f + 0.8f * e, a + e, alpha(blend(0xFF6E569E, 0xFF2A2140, e * 1.4f), 0.75f * smooth(e * 8) * (1 - e)));
        }
    }

    /** Where a stone has struck: a burst, two waves, a burning crack, and violet fire that stays in the broken ground. */
    private static void crater(MagicMesh m, float t, int i) {
        float h = t - GO[i] - 9, x = DX[i], z = CZ + DZ[i], big = i == 0 ? 1.25f : 1, on = 1 - smooth((t - 59 - i * 1.6f) / 9);
        if (h < 0 || on <= 0) return;
        float e = h / 10, left = clamp(1 - e), up = ease(h / 3);
        m.sign(SOFT, true, x, 0.05f, z, 0, 1, 0, 2.6f * big * up, 0, alpha(VIOLET, 0.6f * on * (0.55f + 0.45f * left)));
        m.sign(CRACK, true, x, 0.07f, z, 0, 1, 0, 2.7f * big * up, i * 1.3f, alpha(blend(LILAC, VIOLET, clamp(h / 14)), on * (0.6f + 0.4f * left)));
        if (e < 1) {
            m.wave(x, 0.12f, z, 0, 1, 0, 3.4f * big, e, i % 2 == 0 ? LILAC : ROSE); m.light(x, 0.8f, z, 3.2f * big * left * left, i % 2 == 0 ? GOLD : ROSE, 0.6f * left); m.sprite(SPARK, true, x, 0.9f, z, 4.2f * big * left * left * left, 0, alpha(LILAC, left));
            for (int q = 0; q <= 4; q++) { float f = q / 4f; m.ring(f * 3.4f * big * ease(e * 2.2f), (0.5f + 1.1f * f * f + 0.5f * e) * big, alpha(blend(WHITE, VIOLET, f * 1.3f), left * (1 - 0.95f * f))); }
            m.turned(FLAME, true, x, 0.05f, z, 0, 1, 0, 12, 2, 1.1f, -t * 0.09f, t * 0.02f, 0.4f, EVEN);
            for (int k = 0, n = m.some(14, 7); k < n; k++) { float a = k * 2.4f + i, c = 0.5f + 0.5f * rnd(k, 51), r = 3 * c * ease(e) * big, y = 0.2f + (5 + 4 * rnd(k, 52)) * e * (1 - e); m.streak(SPARK, true, x + cos(a) * r, y, z + sin(a) * r, cos(a) * 0.35f, 0.7f * (1 - 2 * e), sin(a) * 0.35f, 0.12f, alpha(VIOLET, left), alpha(k % 3 == 0 ? GOLD : WHITE, left)); }
        }
        for (int k = 0, n = m.some(9, 5); k < n; k++) {
            float a = k * 2.4f + i * 1.7f, r = (0.25f + 0.95f * (float) Math.sqrt(k / 9f)) * big, l = (1.9f - 1.1f * k / 9f) * big * up * on * (1 + 0.8f * left * left) * (0.88f + 0.16f * sin(t * 0.7f + k * 2));
            if (l < 0.08f) continue;
            for (int q = 0; q <= 4; q++) { float f = q / 4f, b = 0.2f * l * f * sin(t * 0.36f + k * 1.7f - f * 3); m.point(x + cos(a) * r + b, 0.05f + l * f, z + sin(a) * r + 0.7f * b, (0.14f + 0.17f * l) * (0.7f + 1.1f * f - 1.76f * f * f), alpha(f < 0.35f ? blend(k % 3 == 0 ? LILAC : VIOLET, VIOLET, f * 2.8f) : blend(VIOLET, k % 4 == 0 ? 0xFFD03CC8 : INDIGO, (f - 0.35f) * 1.6f), on * (0.8f - 0.45f * f))); }
            m.ribbon(FLAME, true, 0.75f, t * 0.06f + k * 0.37f);
        }
    }

    /** Her mark on the ground, its ring on the true edge, and motes that rise from it at the end. */
    private static void field(MagicMesh m, float t) {
        float broken = smooth((t - 60) / 12);
        m.sign(SOFT, false, 0, 0.03f, CZ, 0, 1, 0, R * 1.2f, 0, alpha(NIGHT, 0.55f * smooth((t - 4) / 10) * (1 - broken)));
        m.sigil(SIGIL_VOID, 0, 0.06f, CZ, 0, 1, 0, R / 0.98f, t * 0.007f, 0.03f, clamp((t - 3) / 15), broken, VIOLET, alpha(LILAC, 0.75f * (1 - 0.6f * smooth((t - 30) / 6))));
        for (int i = 0, n = m.some(34, 14); i < n; i++) {
            float k = (t - 48 - 14 * rnd(i, 61)) / 13, a = i * 2.4f, r = R * (float) Math.sqrt(rnd(i, 62));
            if (k <= 0 || k >= 1) continue;
            m.sprite(SPARK, true, cos(a) * r + 0.3f * sin(t * 0.2f + i), 0.2f + (2 + 3 * rnd(i, 63)) * k, CZ + sin(a) * r, 0.14f + 0.16f * rnd(i, 64), 0, alpha(i % 4 == 0 ? GOLD : i % 2 == 0 ? LILAC : WHITE, sin(3.1416f * k)));
        }
    }
}
