package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Breach of Heaven: an arrow of light is nocked and drawn through a barrel of sigils, shoots off as a thin lance in wind and vapour and goes in like a star. Over that spot heaven opens: the clouds are pushed apart in a round,
 * slowly turning eye, a tower of sigils hangs in it, light falls through and arrows of light rain along the whole line; then the tower folds upward into one star and the clouds go with it.
 */
final class BreachOfHeaven {
    private static final int WHITE = 0xFFFFFBEE, PALE = 0xFFFFEFC2, GOLD = 0xFFFFBE46, AMBER = 0xFFE08A22, ICE = 0xFFBFE4FF, AZURE = 0xFF4C9CFF, DEEP = 0xFF2446C8, MILK = 0xFFF6EEF0, SHADE = 0xFF8C93BE, DUSK = 0xFF565C92;
    private static final float TAU = 6.2832f;
    private static final float X = 0.41f, Y = 1.475f, FIST = 0.66f, SHOT = 14, END = 11.6f;
    /** The eye in the clouds: how high it hangs, how wide it opens, when it starts to open and to fold up, how high its tower is; it looks down and a little back to the archer. */
    private static final float HIGH = 7.4f, WIDE = 3.3f, OPEN = 17.8f, FOLD = 38.5f, TALL = 3.1f, NY = 0.955f, NZ = 0.297f;
    /** The rain covers the whole line. */
    private static final float NEAR = 2.2f, FAR = 23.2f;

    private BreachOfHeaven() {}

    static void draw(MagicMesh m, float t) {
        if (t >= 46) return;
        if (t > OPEN) clouds(m, t);
        bow(m, t);
        lance(m, t);
        strike(m, t);
        if (t > OPEN) {
            shafts(m, t);
            gate(m, t);
            rain(m, t);
        }
    }

    // ------------------------------------------------------------------ the draw
    /** The arrow of light in the bow, the string to the drawing hand, feathers of light flowing into it and the barrel of signs. All of it hangs on the line the bow arm points along. */
    private static void bow(MagicMesh m, float t) {
        float arm = (float) Math.toRadians(t < 5 ? mix(34, 128, smooth(t / 5)) : t < SHOT ? mix(128, 90, smooth((t - 7) / 4)) : 90), dy = -cos(arm), dz = sin(arm), uy = dz, uz = -dy;      // dy, dz along the arrow, uy, uz up across it
        float pull = smooth((t - 6) / 5), reach = mix(0.56f, 0.66f, pull), hx = mix(0.18f, X, pull), hy = 1.375f + reach * dy + 0.1f * uy, hz = reach * dz + 0.1f * uz, on = smooth((t - 2.5f) / 2.5f), loose = t - SHOT;
        if (loose < 0) {
            float tail = 0.16f + 0.44f * pull, tip = 0.8f, hum = 1 + 0.12f * sin(t * 2.6f) * pull, full = smooth((t - 9) / 4);
            float ny = hy - dy * tail, nz = hz - dz * tail;
            for (int s = -1; s <= 1; s += 2) {                         // the string of light, from the horns of the bow to the hand
                m.point(hx + 0.22f * s, hy - dy * (0.16f + 0.11f * pull) + uy * 0.46f * s, hz - dz * (0.16f + 0.11f * pull) + uz * 0.46f * s, 0.05f, alpha(GOLD, on));      // the bow leans over 26 degrees
                m.point(hx, ny, nz, 0.05f, alpha(WHITE, on));
                m.ribbon(RIBBON, true, 0.6f, 0);
            }
            for (int k = 0; k < 2; k++) {                              // the shaft: a gold burr round a white thread
                m.point(hx, ny, nz, k == 0 ? 0.13f * hum : 0.05f, alpha(k == 0 ? GOLD : WHITE, on));
                m.point(hx, hy + dy * tip * 0.5f, hz + dz * tip * 0.5f, k == 0 ? 0.17f * hum : 0.06f, alpha(k == 0 ? GOLD : WHITE, on));
                m.point(hx, hy + dy * (tip + 0.35f), hz + dz * (tip + 0.35f), k == 0 ? 0.10f : 0.05f, alpha(k == 0 ? AMBER : WHITE, on));
                m.ribbon(RIBBON, true, 0.8f, -t * 0.12f);
            }
            if (on > 0) m.shard(hx, hy + dy * tip, hz + dz * tip, 0, dy * 0.55f, dz * 0.55f, 0.09f * on * hum, t * 0.05f, alpha(PALE, on));
            float run = frac(t * 0.22f), gy = hy + dy * mix(-tail, tip + 0.4f, run), gz = hz + dz * mix(-tail, tip + 0.4f, run);      // light runs along it
            m.sprite(SPARK, true, hx, gy, gz, 0.32f * on, t * 0.1f, alpha(WHITE, on * sin(3.14f * run)));
            m.light(hx, hy + dy * (tip + 0.3f), hz + dz * (tip + 0.3f), 0.5f + 0.55f * full, GOLD, 0.8f * on);
            if (full > 0) m.sprite(SPARK, true, hx, hy + dy * (tip + 0.45f), hz + dz * (tip + 0.45f), (0.7f + 0.15f * sin(t * 3)) * full, 0, alpha(PALE, full));
            for (int i = 0; i < 12; i++) {                               // threads of sky wind into the point
                float e = (t - 0.5f - i * 0.75f) / 6;
                if (e <= 0 || e >= 1) continue;
                for (int q = 0; q <= 7; q++) {
                    float g = clamp(e * 1.25f - q * 0.045f), r = 2.3f * (1 - g) * (1 - g), a = i * 2.4f + 4.2f * g, u = tip + 0.3f + 1.9f * (1 - g) * (rnd(i, 1) - 0.2f), v = sin(a) * r;
                    m.point(hx + cos(a) * r, hy + dy * u + uy * v, hz + dz * u + uz * v, 0.10f * (1 - q / 7f), alpha(i % 3 == 0 ? GOLD : i % 3 == 1 ? ICE : AZURE, sin(3.14f * Math.min(1, e * 1.1f)) * (1 - q / 9f)));
                }
                m.ribbon(RIBBON, true, 0.7f, -t * 0.05f);
            }
        }
        for (int i = 0; i < 4; i++) {                                    // the barrel: each sign wider than the last, they turn against each other and lock; the arrow blows them open
            float in = ease((t - 4 - i * 1.7f) / 3), go = clamp((loose - 0.3f - i * 0.35f) / (6 + i));
            if (in <= 0 || go >= 1) continue;
            float d = 1.15f + 0.72f * i, r = (0.62f + 0.24f * i) * in * (1 + 0.7f * ease(go)), lock = 1 - smooth((t - 9) / 4), turn = (i % 2 == 0 ? 1 : -1) * (0.35f * i + lock * 1.6f + 1.2f * go), a = in * (1 - go) * (1 - go) * (loose > 0 ? 0.75f : 0.95f);
            m.sigil(SIGIL_HEAVEN, hx, hy + dy * d, hz + dz * d, 0, dy, dz, r, turn, 0.07f, clamp((t - 4 - i * 1.7f) / 3.4f), go, alpha(i % 2 == 0 ? GOLD : AZURE, a), alpha(i % 2 == 0 ? ICE : GOLD, 0.9f * a));
        }
    }

    // ------------------------------------------------------------------ the shot
    private static float head(float t) { return mix(0.9f, END + 1.2f, clamp((t - SHOT) / 4)); }
    /** The moment the arrow goes by. */
    private static float pass(float z) { return SHOT + 4 * (z - 0.9f) / (END + 0.3f); }

    private static void lance(MagicMesh m, float t) {
        float e = t - SHOT, left = 1 - smooth((t - 17.5f) / 5);
        if (e <= 0) return;
        float z1 = head(t), z0 = mix(FIST, 1.5f, clamp(e / 6));
        if (left > 0) {
            float w = 0.35f + 0.65f * left;
            for (int k = 0; k < 3; k++) {                                 // blue air, gold fire, white thread; thick at the arrow, a hair at the bow
                for (int q = 0; q <= 8; q++) {
                    float f = q / 8f, r = (k == 0 ? 0.52f : k == 1 ? 0.2f : 0.06f) * w * (0.55f + 0.45f * smooth(e / 2.5f)) * (0.25f + 0.75f * f) * (q == 8 ? 0.2f : 1);
                    m.ring(f * (z1 - z0), r, alpha(k == 0 ? blend(DEEP, AZURE, f) : k == 1 ? blend(AMBER, GOLD, f) : WHITE, left * (k == 0 ? 0.42f : k == 1 ? 0.6f : 1) * (q == 0 ? 0.2f : 1)));
                }
                m.turned(k == 0 ? FLAME : STREAK, true, X, Y, z0, 0, 0, 1, k == 2 ? 6 : 10, k == 0 ? 2 : 1, k == 0 ? 3 : 2, -t * 0.24f, t * 0.03f, k == 0 ? 1.4f : 0.3f, k == 0 ? EVEN : CORE);
            }
        }
        for (int k = 0; k < 3; k++) {                                     // wind winds off it in ribbons that open and thin out behind the arrow
            int n = m.some(30, 14), c = k == 0 ? AZURE : k == 1 ? DEEP : GOLD;
            for (int q = 0; q <= n; q++) {
                float z = mix(1.1f, Math.min(z1, END + 0.6f), q / (float) n), old = clamp((t - pass(z)) / 10), a = k * 2.094f + z * 0.62f - t * 0.3f, r = 0.26f + 0.74f * ease(old);
                m.point(X + cos(a) * r, Y + sin(a) * r, z, 0.11f * (1 - 0.4f * old), alpha(blend(c, ICE, 0.5f * old), (1 - old) * 0.8f));
            }
            m.ribbon(RIBBON, true, 4, -t * 0.12f);
        }
        for (int i = 0; i < 5; i++) {                                     // rings of vapour where it breaks the air
            float z = 2.1f + 2.05f * i, o = (t - pass(z)) / 9;
            if (o <= 0 || o >= 1) continue;
            float r = 0.3f + (0.95f + 0.13f * i) * ease(o), a = 1 - o * o;
            loop(m, FLAME, false, X, Y, z - 0.25f * o, r * 1.04f, 0.3f * (0.15f + 0.85f * o), 5, i * 0.3f - t * 0.01f, alpha(ICE, 0.5f * a));      // mist
            loop(m, RIBBON, true, X, Y, z, r, 0.04f + 0.06f * sin(3.14f * o), 6, t * 0.03f, alpha(i % 2 == 0 ? AZURE : ICE, a));
        }
        if (e < 5) {                                                         // the arrow itself: a point of light with swept feathers
            float a = 1 - smooth((e - 3.6f) / 1.2f);
            m.shard(X, Y, z1 - 0.5f, 0, 0, 1.5f, 0.17f * a, t * 0.2f, alpha(WHITE, a));
            for (int s = 0; s < 4; s++) {
                float g = 0.785f + s * 1.571f + t * 0.35f, c = cos(g), d = sin(g);
                m.point(X + c * 0.08f, Y + d * 0.08f, z1 + 0.1f, 0.16f, alpha(PALE, a)); m.point(X + c * 0.6f, Y + d * 0.6f, z1 - 1.3f, 0.2f, alpha(s % 2 == 0 ? GOLD : AZURE, a));
                m.blade(LEAF, true, 1, 0, -d, c, 0);
            }
            m.sprite(SPARK, true, X, Y, z1 + 0.5f, (0.7f + 0.8f * smooth(e / 3)) * a, 0.2f, alpha(PALE, a));
            m.light(X, Y, z1 + 0.3f, 1.2f, AMBER, 0.6f * a);
        }
        float puff = e / 8;                                                 // the string's snap at the bow
        if (puff < 1) {
            loop(m, RIBBON, true, X, Y, 0.95f, 0.2f + 1.3f * ease(puff), 0.11f * (1 - puff), 4, t * 0.05f, alpha(GOLD, 1 - puff));
            m.sprite(SPARK, true, X, Y, 1, 0.9f * (1 - puff) * (1 - puff), 0.1f, alpha(PALE, 1 - puff));
        }
    }

    /** A thin ring standing across the lane ({@code flat} false) or lying on the ground, always turned to you. */
    private static void loop(MagicMesh m, int tex, boolean light, float x, float y, float z, float r, float half, float repeat, float scroll, int argb) { loop(m, tex, light, x, y, z, r, half, repeat, scroll, argb, false); }
    private static void loop(MagicMesh m, int tex, boolean light, float x, float y, float z, float r, float half, float repeat, float scroll, int argb, boolean flat) {
        int n = m.some(26, 14);
        for (int q = 0; q <= n; q++) { float a = 6.2832f * q / n, c = cos(a) * r, d = sin(a) * r; m.point(x + c, flat ? y : y + d, flat ? z + d : z, half, argb); }
        m.ribbon(tex, light, repeat, scroll);
    }

    /** At the end of the lane it goes in like a nail: a star, two waves and feathers of light thrown back. */
    private static void strike(MagicMesh m, float t) {
        float e = (t - pass(END)) / 13;
        if (e <= 0 || e >= 1) return;
        float f = (1 - e) * (1 - e);
        m.halo(X, Y + 0.3f, END, 0.8f, 1.9f, alpha(AZURE, 0.6f * f));
        m.sprite(SPARK, true, X, Y, END, 2.8f * f, 0, alpha(PALE, 0.6f + 0.4f * f));
        m.sprite(SPARK, true, X, Y, END, 1.6f * f, 0.785f, alpha(AMBER, 0.6f + 0.4f * f));
        for (int k = 0; k < 2; k++) {
            float w = clamp(e * 1.25f - 0.15f * k), a = (1 - w) * (1 - w * w);
            if (w <= 0 || w >= 1) continue;
            loop(m, RIBBON, true, X, Y, END, 0.3f + (2.1f - 0.7f * k) * ease(w), 0.05f + 0.1f * w * (1 - w), 5, t * 0.04f, alpha(k == 0 ? GOLD : ICE, a));
            loop(m, FLAME, true, X, 0.12f, END, 0.4f + (3 - k) * ease(w), 0.3f * (1 - 0.5f * w), 7, -t * 0.03f, alpha(k == 0 ? AZURE : GOLD, a), true);
        }
        for (int i = 0; i < 14; i++) {
            float a = i * 0.4488f + 0.2f * rnd(i, 2), c = cos(a), s = sin(a), l = (1.1f + 1.2f * rnd(i, 3)) * ease(e * 2), back = -0.5f - 0.9f * rnd(i, 4);
            for (int q = 0; q <= 3; q++) { float g = q / 3f, r = mix(0.25f + 1.2f * ease(e), 0.4f + l + 1.2f * e, g); m.point(X + c * r, Y + s * r, END + back * g * g * l, 0.15f * (1 - g * 0.8f), alpha(blend(PALE, i % 2 == 0 ? GOLD : AZURE, g * 1.4f), f)); }
            m.ribbon(FLAME, true, 0.6f, -t * 0.06f + i * 0.37f);
        }
    }

    // ------------------------------------------------------------------ heaven opens
    private static float open(float t) { return ease((t - OPEN) / 9); }
    private static float fold(float t) { return smooth((t - FOLD) / 6); }

    /**
     * The clouds round the eye. Three rings of heaped cloud, each turning at its own pace: dark and low outside, white in the middle, golden where the light of the opening falls on them. They are drawn from the far side to the near one,
     * so they lie over each other like real ones, and they stand up from the plane of the eye, so it has depth from every side.
     */
    private static void clouds(MagicMesh m, float t) {
        float open = open(t), fold = fold(t), on = smooth((t - OPEN) / 3) * (1 - smooth((t - 42) / 3.6f));
        if (on <= 0) return;
        float flat = flat(m);
        for (int k = 0; k < 2; k++) {                                       // haze that binds the heaps together
            for (int q = 0, n = m.some(16, 8); q < n; q++) { float a = TAU * q / n, r = (WIDE + (k == 0 ? 1.7f : 0.8f)) * (0.22f + 0.78f * open) * (1 - 0.8f * fold), h = fold * TALL * 0.75f, d = sin(a) * r; m.sprite(SOFT, false, X + cos(a) * r, ty(h, d), tz(h, d), (k == 0 ? 2.0f : 1.4f) * (0.4f + 0.6f * open) * (1 - 0.6f * fold), 0, alpha(k == 0 ? DUSK : MILK, (k == 0 ? 0.42f : 0.5f) * on)); }
        }
        for (int k = 0; k < 3; k++) {
            int n = m.some(k == 0 ? 20 : k == 1 ? 24 : 26, 11);
            float far = (float) Math.atan2(m.eye(2) - END, m.eye(0) - X) + 3.1416f, spin = t * (0.012f + 0.004f * k);
            for (int i = 0; i < n; i++) {
                float a = far + (i % 2 == 0 ? 1 : -1) * 3.1416f * ((i + 1) / 2) / (n / 2f), own = a - spin;      // the places stay sorted; what is there comes round with the turn
                float r1 = 0.5f + 0.5f * sin(own * 5 + k * 2), r2 = 0.5f + 0.5f * sin(own * 8 + 1.7f + k), r3 = 0.5f + 0.5f * sin(own * 3 + k * 4.1f), lit = 1 - flat * (0.5f - 0.5f * cos(a - far));      // from outside you see the unlit back of the near side
                float r = (WIDE + (k == 0 ? 1.75f : k == 1 ? 0.85f : 0.2f) + 0.45f * (r1 - 0.5f)) * (0.22f + 0.78f * open) * (1 - 0.8f * fold), h = (k == 0 ? -0.12f : k == 1 ? 0.22f : 0.05f) + 0.5f * (r2 - 0.4f) + fold * TALL * 0.75f, c = cos(a) * r, d = sin(a) * r;
                float half = (k == 0 ? 1.35f : k == 1 ? 1.1f : 0.8f) * (0.62f + 0.65f * r3) * (0.45f + 0.55f * open) * (1 - 0.6f * fold);
                int col = k == 0 ? blend(SHADE, DUSK, r2) : k == 1 ? blend(MILK, SHADE, 0.2f + 0.4f * r1 + 0.25f * (1 - lit)) : blend(blend(SHADE, MILK, 0.55f + 0.45f * lit), 0xFFFFD890, (0.4f + 0.6f * r1) * lit);
                m.sprite(CLOUD, false, X + c, HIGH + NY * h - NZ * d, END + NZ * h + NY * d, half, own * 2 + k, alpha(col, on * (k == 0 ? 0.72f : k == 1 ? 0.85f : 0.8f)));
            }
        }
    }

    /** 1 = you see the eye from the side, 0 = you stand under it. */
    private static float flat(MagicMesh m) { float s = sq(m.eye(0) - X) + sq(m.eye(2) - END); return (float) Math.sqrt(s / (s + sq(m.eye(1) - HIGH) + 0.01f)); }
    private static float sq(float x) { return x * x; }
    /** A place in the tower: {@code h} up its axis, {@code c, d} across it. */
    private static float ty(float h, float d) { return HIGH + NY * h - NZ * d; }
    private static float tz(float h, float d) { return END + NZ * h + NY * d; }

    /** The tower in the eye: five sigils over each other, each smaller and higher than the last, thin pillars of light between them and a star at the top. It folds up into that star. */
    private static void gate(MagicMesh m, float t) {
        float fold = fold(t), star = smooth((t - OPEN) / 3) * (1 - smooth((t - 43.6f) / 2.2f)), glow = open(t) * (1 - fold), under = 1 - 0.65f * flat(m);
        for (int q = 0, n = m.some(14, 8); q < n; q++) { float a = TAU * q / n, r = WIDE * (0.2f + 0.78f * open(t)) * (1 - 0.8f * fold), h = 0.05f + fold * TALL * 0.8f, d = sin(a) * r; m.sprite(SOFT, true, X + cos(a) * r, ty(h, d), tz(h, d), 1.0f, 0, alpha(AMBER, 0.2f * star * under)); }      // the lit rim of the clouds
        for (int i = 0; i < 5; i++) {
            float in = clamp((t - OPEN - 1 - 1.3f * i) / 5), up = smooth((t - FOLD + 0.5f - i * 0.35f) / 5), h = TALL * (0.02f + i * 0.215f) + (TALL - TALL * (0.02f + i * 0.215f)) * up, r = WIDE * (0.93f - 0.185f * i) * (0.75f + 0.25f * ease(in)) * (1 - up * up);
            if (in <= 0 || up >= 1) continue;
            m.sigil(SIGIL_HEAVEN, X, ty(h, 0), tz(h, 0), 0, NY, NZ, r, (i % 2 == 0 ? 1 : -1) * (t * (0.018f + 0.006f * i) + 0.4f * i), 0.1f, in, 0, alpha(i % 2 == 0 ? GOLD : PALE, 0.95f), alpha(i % 2 == 0 ? PALE : GOLD, i < 3 ? 0 : 0.95f));
        }
        for (int i = 0; i < 8; i++) {                                           // the pillars, from the wide ring to the star
            float a = TAU * i / 8 + t * 0.012f, on = clamp((t - OPEN - 4) / 5) * (1 - smooth((t - FOLD) / 4));
            if (on <= 0) break;
            for (int q = 0; q <= 5; q++) { float f = q / 5f, r = WIDE * 0.88f * (1 - f) * (1 - 0.25f * f), h = TALL * f; m.point(X + cos(a) * r, ty(h, sin(a) * r), tz(h, sin(a) * r), 0.04f, alpha(blend(AMBER, GOLD, f), on * 0.55f * clamp(on * 6 - 5 * (1 - f)))); }
            m.ribbon(RIBBON, true, 1, -t * 0.03f);
        }
        for (int q = 0; q <= 4; q++) { float f = q / 4f; m.ring(TALL * f, WIDE * 0.86f * (1 - f) * (1 - 0.25f * f) * (1 - fold) + 0.02f, alpha(blend(AMBER, GOLD, f), 0.24f * glow)); }
        m.turned(SOFT, true, X, HIGH, END, 0, NY, NZ, 16, 0, 0, 0.5f, 0.5f, 0, CORE);      // the light standing in it
        float x = X, y = ty(TALL, 0), z = tz(TALL, 0), beat = 1 + 0.08f * sin(t * 0.9f), last = sin(3.1416f * smooth((t - 41) / 4.8f));
        m.sign(SOFT, true, X, ty(0.4f, 0), tz(0.4f, 0), 0, NY, NZ, WIDE * 1.05f, 0, alpha(PALE, 0.3f * glow * under));      // the brightness behind the opening
        m.light(x, y, z, (1.5f + 1.2f * last) * beat, GOLD, star);
        m.sprite(SPARK, true, x, y, z, (1.1f * star + 2.4f * last) * beat, 0, alpha(PALE, star));
        for (int i = 0, n = m.some(18, 8); i < n; i++) {                         // sparks go up with it at the end
            float e = (t - FOLD - 5 * rnd(i, 21)) / 5;
            if (e <= 0 || e >= 1) continue;
            float a = rnd(i, 22) * TAU + 2.5f * e, r = WIDE * (0.4f + 0.7f * rnd(i, 23)) * (1 - e) * (1 - e), h = TALL * smooth(e);
            m.sprite(SPARK, true, X + cos(a) * r, ty(h, sin(a) * r), tz(h, sin(a) * r), 0.28f * sin(3.1416f * e), a, alpha(i % 2 == 0 ? PALE : GOLD, 1));
        }
    }

    /** Light falls through the opening in shafts: from the star, through the eye, down to the ground; each breathes for itself. */
    private static void shafts(MagicMesh m, float t) {
        float down = ease((t - OPEN - 4) / 7), end = 1 - smooth((t - FOLD + 1) / 4);
        if (down <= 0 || end <= 0) return;
        for (int i = 0; i < 9; i++) {
            float a = i * 2.4f + t * 0.006f, q = i == 0 ? 0 : 0.35f + 0.5f * rnd(i, 31), c = cos(a) * WIDE * q, d = sin(a) * WIDE * q, y0 = ty(0.3f, d), z0 = tz(0.3f, d), gx = X + c * 1.25f, gz = END + d * 1.7f, breath = 0.6f + 0.4f * sin(t * (0.13f + 0.05f * rnd(i, 32)) + i * 1.9f);
            for (int k = 0; k < 2; k++) {
                for (int p = 0; p <= 4; p++) {
                    float f = p / 4f * down;
                    m.point(mix(X + c, gx, f), mix(y0, 0.05f, f), mix(z0, gz, f), (k == 0 ? 0.95f : 0.4f) * (0.6f + 0.8f * f), alpha(k == 0 ? blend(PALE, GOLD, 0.3f + 0.5f * f) : WHITE, end * breath * (k == 0 ? 0.24f : 0.3f) * (p == 0 ? 0.2f : p == 4 ? 0 : 1 - 0.6f * f)));
                }
                m.ribbon(SOFT, true, 0, 0.5f);
            }
            if (i % 3 == 0) m.sign(SOFT, true, gx, 0.05f, gz, 0, 1, 0, 1.5f, 0, alpha(GOLD, 0.3f * end * breath * down));
        }
    }

    /** Arrows of light, from the eye fanned out over the whole line; the volley runs from the archer outward. A small sigil opens where each goes in. */
    private static void rain(MagicMesh m, float t) {
        for (int i = 0, n = m.some(26, 14); i < n; i++) {
            float f = (i + rnd(i, 81) * 0.8f) / n, gz = mix(NEAR, FAR, f), gx = X + (i % 2 == 0 ? 1 : -1) * (0.15f + 0.95f * rnd(i, 82)), born = 23.5f + 11.5f * f + 1.5f * rnd(i, 83), e = (t - born) / 3.2f, gone = smooth((t - born - 5.4f) / 3);
            if (e <= 0 || gone >= 1) { if (e > 0) hit(m, t, i, gx, gz, born + 2.9f); continue; }
            float a = rnd(i, 84) * TAU, r = WIDE * 0.7f * rnd(i, 85), sx = X + cos(a) * r, sy = ty(0, sin(a) * r), sz = tz(0, sin(a) * r), dx = gx - sx, dy = -sy, dz = gz - sz, l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz), k = Math.min(1, e * e * 0.35f + e * 0.65f), on = Math.min(1, e * 4) * (1 - gone);
            dx /= l; dy /= l; dz /= l;
            float s = l * k - 0.1f, x = sx + dx * s, y = sy + dy * s, z = sz + dz * s, tail = Math.min(s, e < 1 ? 1.5f + 2.4f * e : 1.35f + 2.2f * (1 - clamp((e - 1) * 1.6f)));
            for (int q = 0; q < 2; q++) {                                        // its trail, gold round white
                m.point(x - dx * tail, y - dy * tail, z - dz * tail, 0.01f, alpha(q == 0 ? AMBER : PALE, 0.35f * on));
                m.point(x - dx * tail * 0.4f, y - dy * tail * 0.4f, z - dz * tail * 0.4f, q == 0 ? 0.09f : 0.028f, alpha(q == 0 ? GOLD : WHITE, 0.8f * on));
                m.point(x, y, z, q == 0 ? 0.11f : 0.04f, alpha(q == 0 ? GOLD : WHITE, on));
                m.ribbon(RIBBON, true, 1, -t * 0.1f + i * 0.3f);
            }
            m.point(x - dx * 0.55f, y - dy * 0.55f, z - dz * 0.55f, 0.13f, alpha(GOLD, on)); m.point(x + dx * 0.12f, y + dy * 0.12f, z + dz * 0.12f, 0.13f, alpha(WHITE, on)); m.ribbon(LEAF, true, 1, 0);      // the head
            for (int v = -1; v <= 1; v += 2) {                                     // two feathers of light at the nock
                m.point(x - dx * 1.0f, y - dy * 1.0f, z - dz * 1.0f, 0.05f, alpha(PALE, on)); m.point(x - dx * 1.45f + 0.17f * v, y - dy * 1.45f, z - dz * 1.45f + 0.1f * v, 0.09f, alpha(i % 3 == 0 ? ICE : GOLD, on)); m.ribbon(LEAF, true, 1, 0);
            }
            hit(m, t, i, gx, gz, born + 2.9f);
        }
    }

    private static void hit(MagicMesh m, float t, int i, float x, float z, float at) {
        float h = (t - at) / 9;
        if (h <= 0 || h >= 1) return;
        float pop = (1 - h) * (1 - h);
        m.sprite(SPARK, true, x, 0.35f, z, 1.25f * pop * pop, 0, alpha(PALE, 1 - h));
        m.sprite(SOFT, true, x, 0.25f, z, 0.9f, 0, alpha(GOLD, 0.45f * (1 - h)));
        m.sign(SIGIL_HEAVEN, true, x, 0.06f + 0.004f * (i % 5), z, 0, 1, 0, 0.35f + 0.55f * ease(h * 3), i + h * (i % 2 == 0 ? 1.2f : -1.2f), alpha(i % 3 == 0 ? ICE : GOLD, 1 - smooth((h - 0.35f) / 0.65f)));
        for (int q = 0; q < 3; q++) { float a = q * 2.094f + i, r = 0.9f * ease(h); m.streak(SPARK, true, x + cos(a) * r, 0.1f + 2.4f * h * (1 - h) * (0.5f + rnd(i * 4 + q, 86)), z + sin(a) * r, cos(a) * 0.12f, 0.24f * (1 - 2 * h), sin(a) * 0.12f, 0.08f, alpha(AMBER, 1 - h), alpha(PALE, 1 - h)); }
    }
}
