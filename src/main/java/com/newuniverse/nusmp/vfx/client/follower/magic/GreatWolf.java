package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;
import static com.newuniverse.nusmp.vfx.client.follower.magic.FenrirBMoves.*;

/**
 * Fenrir as he is, huge ({@link FenrirBModels3}, from Blender): his head hangs out of the storm of {@link RagnarokHunt}, and in Spectral Fenrir Lunge his ghost stands over the caster, held by Gleipnir, breaks free, runs the lane and bites shut.
 * Of the ghost only head, chest and forelegs are firm; what is behind them is cold spirit fire. At most about 1150 quads. Render thread only, nothing is allocated while drawing.
 */
final class GreatWolf {
    private GreatWolf() {}

    private static final int WHITE = 0xFFFFFFFF, SNOW = 0xFFE6F6FF, ICE = 0xFF6ADCFF, BLUE = 0xFF2E8CE8, DEEP = 0xFF183E90, NIGHT = 0xFF0E1838, GOLD = 0xFFFFD470, AMBER = 0xFFE8952A;
    private static final float TAU = 6.2832f, PI = 3.1416f;

    /** The head of the hunt: {@code h} = its middle, right, up and forward (each three) and its size. */
    static void hunter(MagicMesh m, float[] h, float open, float hot, float gone) {
        float s = h[12] * 0.66f;
        look(h); put(m, FenrirBModels3.HUNTER_HEAD, h[0], h[1], h[2], s, hot, ICE, gone);
        float jx = px(h[0], 0, -0.27f * s, 0.22f * s), jy = py(h[1], 0, -0.27f * s, 0.22f * s), jz = pz(h[2], 0, -0.27f * s, 0.22f * s);
        hinge(open); put(m, FenrirBModels3.HUNTER_JAW, jx, jy, jz, s, hot, ICE, gone);
    }
    /** {@code h} counts his own right as x, the models count their left: both sides are alike, so x is turned round. */
    private static void look(float[] h) { sx = h[3]; sy = h[4]; sz = h[5]; ux = h[6]; uy = h[7]; uz = h[8]; fx = h[9]; fy = h[10]; fz = h[11]; if ((sy * uz - sz * uy) * fx + (sz * ux - sx * uz) * fy + (sx * uy - sy * ux) * fz < 0) { sx = -sx; sy = -sy; sz = -sz; } }

    // ------------------------------------------------------------------ Spectral Fenrir Lunge
    private static final float S = 2.0f, FREE = 15, BITE = 28.5f, LANE = 21.2f;

    static void lunge(MagicMesh m, float t) {
        if (t <= 0 || t >= 48) return;
        float strain = span(t, 7, 11, 14.5f, 15.5f), run = clamp((t - FREE) / 12.5f); run = run * run * (3 - 2 * run);
        float speed = span(t, 15, 17.5f, 25, 29), snap = clamp((t - 26.2f) / (BITE - 26.2f)); snap *= snap;
        float after = smooth((t - 30) / 6), gone = clamp((t - 32) / 11), phase = run * TAU * 2.35f;
        float x = 0.07f * strain * sin(t * 3.3f), z = -1.1f + 0.9f * strain + LANE * run + 0.9f * snap * (1 - 0.5f * after), y = 3.62f - 0.45f * strain + 0.85f * speed * Math.abs(sin(phase * 0.5f)) - 0.75f * snap * (1 - after);
        float pitch = -0.10f * strain + speed * 0.16f * cos(phase * 0.5f) * (sin(phase * 0.5f) >= 0 ? 1 : -1) - 0.20f * snap * (1 - after), legs = clamp((t - 1) / 5.5f), chest = clamp((t - 4) / 5.5f), skull = clamp((t - 6.5f) / 5);
        float open = 0.12f + 0.30f * strain + 0.75f * smooth((t - 16) / 7); open = mix(open, 0.02f, snap);
        float cold = 0.16f + 0.10f * sin(t * 0.5f) * (1 - gone) + 0.5f * gone;

        prints(m, t, run, z);
        if (t < 30) chains(m, t, x, y, z, pitch, strain);
        // the forelegs: they stand on both sides of the caster, then gallop
        for (int s = -1; s <= 1; s += 2) {
            float lag = s < 0 ? 0 : 0.7f, a = speed * 0.95f * sin(phase + lag) + 0.32f * strain * (s < 0 ? 1 : 0.4f) + 0.45f * snap * (1 - after), knee = speed * 1.0f * clamp(0.5f + 0.7f * cos(phase + lag)) + 0.35f * strain * (s < 0 ? 1 : 0.4f) + 0.5f * snap * (1 - after);
            turn(0, pitch, 0); float hx = px(x, s * 0.50f * S, -0.18f * S, 0.30f * S), hy = py(y, s * 0.50f * S, -0.18f * S, 0.30f * S), hz = pz(z, s * 0.50f * S, -0.18f * S, 0.30f * S);
            turn(0, pitch + a, s * 0.05f); put(m, FenrirBModels3.GHOST_ARM, hx, hy, hz, S, grow(cold, legs), ICE, Math.max(1 - legs, gone));
            float kx = px(hx, 0, -0.82f * S, 0), ky = py(hy, 0, -0.82f * S, 0), kz = pz(hz, 0, -0.82f * S, 0);
            turn(0, pitch + a - knee, 0); put(m, FenrirBModels3.GHOST_SHIN, kx, ky, kz, S, grow(cold, legs), ICE, Math.max(1 - legs * 1.3f, gone));
        }
        turn(0, pitch, 0);
        if (chest > 0) put(m, FenrirBModels3.GHOST_CHEST, x, y, z, S, grow(cold, chest), ICE, Math.max(1 - chest, gone));
        float nx = px(x, 0, 0.95f * S, 1.22f * S), ny = py(y, 0, 0.95f * S, 1.22f * S), nz = pz(z, 0, 0.95f * S, 1.22f * S);
        body(m, t, x, y, z, speed, chest * (1 - gone), phase);
        if (skull > 0) {
            float nod = pitch * 0.5f - 0.10f - 0.16f * strain + 0.30f * smooth((t - 17) / 6) * (1 - snap) - 0.55f * snap * (1 - after), yaw = 0.16f * strain * sin(t * 0.9f), k = 0.80f * S;
            turn(yaw, nod, 0.10f * strain * sin(t * 1.7f)); put(m, FenrirBModels3.HUNTER_HEAD, nx, ny, nz, k, grow(cold, skull), ICE, Math.max(1 - skull, gone));
            float jx = px(nx, 0, -0.27f * k, 0.22f * k), jy = py(ny, 0, -0.27f * k, 0.22f * k), jz = pz(nz, 0, -0.27f * k, 0.22f * k), mx = px(nx, 0, -0.3f * k, 1.0f * k), my = py(ny, 0, -0.3f * k, 1.0f * k), mz = pz(nz, 0, -0.3f * k, 1.0f * k);
            float lit = smooth((t - 10) / 3) * (1 - gone);
            for (int s = -1; s <= 1; s += 2) {                                       // his eyes wake last, and draw a line when he runs
                float ex = px(nx, s * 0.40f * k, 0.28f * k, 0.72f * k), ey = py(ny, s * 0.40f * k, 0.28f * k, 0.72f * k), ez = pz(nz, s * 0.40f * k, 0.28f * k, 0.72f * k); m.sprite(SOFT, true, ex, ey, ez, 0.7f, 0, alpha(ICE, 0.8f * lit));
                if (speed > 0) { for (int q = 0; q <= 5; q++) { float f = q / 5f; m.point(ex + s * 0.25f * f, ey + 0.35f * f + 0.15f * sin(t * 0.7f + f * 4), ez - 3.6f * f * speed, 0.16f * (1 - f) + 0.01f, alpha(blend(WHITE, ICE, f), lit * speed * (1 - f))); } m.ribbon(SOFT, true, 0, 0.5f); }
            }
            hinge(open); put(m, FenrirBModels3.HUNTER_JAW, jx, jy, jz, k, grow(cold, skull), ICE, Math.max(1 - skull, gone));
            if (open > 0.3f) m.light(mx, my, mz, 1.1f, ICE, 0.55f * open * lit);
        }
        if (t > BITE - 1) bitten(m, t, 0, LANE + 1.9f);
        if (gone > 0) wisps(m, t, y, z, gone);
    }
    /** He is made of light at first, then turns firm. */
    private static float grow(float cold, float k) { return Math.min(1, cold + 0.9f * (1 - smooth(k * 1.2f - 0.2f))); }

    /** The rest of him: haunches, hind legs and tail of spirit fire, that stream out behind when he runs. */
    private static void body(MagicMesh m, float t, float x, float y, float z, float speed, float on, float phase) {
        if (on <= 0.02f) return;
        float long_ = (3.0f + 2.6f * speed) * (0.4f + 0.6f * on);
        for (int o = 0; o < 3; o++) {
            for (int q = 0; q <= 6; q++) { float f = q / 6f, r = (0.60f + 0.16f * sin(PI * clamp(f * 1.7f)) - 0.66f * f * f) * S * (o == 0 ? 1.08f : o == 1 ? 1 : 0.86f) * (1 + 0.05f * sin(t * 0.8f - f * 7 + o)); m.ring(-1.7f + (long_ + 1.7f) * f, Math.max(0.03f, r), alpha(o == 0 ? blend(DEEP, NIGHT, f) : o == 1 ? blend(BLUE, DEEP, f) : blend(SNOW, ICE, f), on * (o == 0 ? 0.55f : o == 1 ? 0.95f : 0.75f) * (1 - f * f) * clamp(q * 2f))); }
            m.turned(o == 0 ? SOFT : FLAME, o == 2, x, y - 0.05f * S, z, 0, 0.05f, -1, 12, o == 0 ? 0 : 2, o == 0 ? 0 : 1.1f, o == 0 ? 0.5f : -t * (0.05f + 0.05f * speed) - o * 0.4f, o == 0 ? 0.5f : 0.03f * t * (o == 1 ? 1 : -1), 0, o == 2 ? RIM : EVEN);
        }
        // hind legs: hip, knee, hock, paw
        for (int s = -1; s <= 1; s += 2) {
            float a = speed * 0.9f * sin(phase + 2.6f + (s < 0 ? 0 : 0.6f)), hz = z - 1.55f * S, hy = y - 0.10f * S;
            for (int o = 0; o < 2; o++) {
                for (int q = 0; q <= 8; q++) { float f = q / 8f, bend = f < 0.45f ? f / 0.45f * 0.42f : 0.42f - (f - 0.45f) / 0.35f * 0.85f * Math.min(1, (0.8f - 0.45f) / 0.35f), k = f > 0.8f ? -0.43f + (f - 0.8f) / 0.2f * 0.55f : bend, down = -(hy - 0.12f) * f * (1 - 0.18f * speed * clamp(0.5f + cos(phase + 2.6f))); m.point(x + s * 0.50f * S, hy + down, hz + 0.42f * k * S + down * -(float) Math.tan(a * 0.7f), (0.46f - 0.33f * smooth(f * 1.6f) + (f > 0.85f ? 0.10f : 0)) * S * (o == 0 ? 1.15f : 0.85f), alpha(o == 0 ? blend(BLUE, DEEP, f) : blend(ICE, SNOW, f), on * (o == 0 ? 0.9f : 0.75f) * clamp(f * 5 + 0.2f))); }
                m.ribbon(o == 0 ? RIBBON : FLAME, o == 1, 1.2f, -t * 0.08f + s * 0.3f);
            }
        }
        // the mane and the tail: long licks
        for (int j = 0, n = m.some(t > 28 ? 7 : 11, 6); j < n; j++) {
            float a = -0.35f + (PI + 0.7f) * j / (n - 1), r = 0.62f * S, l = (2.3f + 1.3f * rnd(j, 301)) * (1 + 0.9f * speed);
            for (int q = 0; q <= 7; q++) { float f = q / 7f; m.point(x + cos(a) * r * (1 + 0.45f * f) + 0.22f * f * sin(t * 0.45f - f * 5 + j), y + sin(a) * r * (1 + 0.35f * f) + 0.30f * S * (1 - f) + 0.45f * f * f * (1 - speed) + 0.18f * f * sin(t * 0.5f - f * 6 + j * 2), z + 0.25f * S - l * f, 0.42f * (1 - f) * (0.5f + 0.5f * smooth(f * 5)) + 0.02f, alpha(blend(j % 3 == 0 ? SNOW : ICE, BLUE, f * 1.2f), on * 0.85f * (1 - f) * clamp(f * 5 + 0.1f))); }
            m.ribbon(j % 2 == 0 ? FLAME : RIBBON, j % 3 == 0, 1.3f, t * 0.11f + j * 0.37f);
        }
    }

    /** Gleipnir on him: two chains from the ground behind to a ring of links round his neck. They pull tight, burst at the collar and whip away. */
    private static void chains(MagicMesh m, float t, float x, float y, float z, float pitch, float strain) {
        float on = smooth((t - 3) / 4) * (1 - smooth((t - 19) / 8)), free = clamp((t - FREE) / 9);
        turn(0, pitch, 0);
        float cx = px(x, 0, 0.62f * S, 0.78f * S), cy = py(y, 0, 0.62f * S, 0.78f * S), cz = pz(z, 0, 0.62f * S, 0.78f * S);
        if (t < FREE + 0.5f && t > 7) for (int o = 0; o < 2; o++) { for (int q = 0; q <= 16; q++) { float a = TAU * q / 16, r = (0.60f + 0.03f * strain * sin(t * 4)) * S; m.point(px(cx, cos(a) * r, sin(a) * r * 0.86f, -sin(a) * r * 0.4f), py(cy, cos(a) * r, sin(a) * r * 0.86f, -sin(a) * r * 0.4f), pz(cz, cos(a) * r, sin(a) * r * 0.86f, -sin(a) * r * 0.4f), o == 0 ? 0.8f : 0.40f, alpha(o == 0 ? AMBER : blend(GOLD, WHITE, 0.4f * strain), smooth((t - 7) / 3) * (o == 0 ? 0.35f : 1))); } m.ribbon(o == 0 ? SOFT : CHAIN, o == 0, o == 0 ? 0 : 9, o == 0 ? 0.5f : 0); }
        for (int s = -1; s <= 1; s += 2) {
            float gx = s * 4.6f, gz = -5.4f, tx = cx + s * 1.0f, ty = cy, tz = cz, sag = 1.6f * (1 - smooth((t - 4) / 5)), up = smooth((t - 1.5f - (s > 0 ? 0.8f : 0)) / 5);
            for (int q = 0; q <= 12; q++) {
                float f = q / 12f * up, X = mix(gx, tx, f), Y = mix(0.05f, ty, f) - sag * sin(PI * f), Z = mix(gz, tz, f);
                if (free > 0) { X = gx + s * 0.5f * f * free + (mix(gx, 1.0f * s, f) - gx) * (1 - 1.4f * free) + s * 1.1f * sin(PI * f) * free; Y = Math.max(0.12f, mix(0.05f, 4.8f, f) * (1 - free * free) + 2.6f * f * f * sin(PI * free)); Z = gz + (mix(gz, 0.4f, f) - gz) * (1 - 1.5f * free); }
                else { X += 0.05f * strain * sin(t * 5 + q); Y += 0.06f * strain * sin(t * 6 + q * 1.3f); }
                m.point(X, Y, Z, 0.42f, alpha(blend(GOLD, WHITE, 0.45f * strain * f), on));
            }
            m.ribbon(CHAIN, false, 7 * up, 0);
            float e = clamp((t - 1) / 7); if (e > 0 && e < 1) roll(m, t, 330 + s, gx, gz, 0.1f, 1.1f, 0.5f, 6, e, SNOW);
            m.sprite(SOFT, true, gx, 0.2f, gz, 1.0f, 0, alpha(GOLD, 0.55f * on));
        }
        float burst = (t - FREE) / 9;
        if (burst > 0 && burst < 1) { sparks(m, m.some(30, 14), 340, 0, 4.9f, 1.0f, 5.2f, 1.6f, burst, GOLD); m.light(0, 4.9f, 1.4f, 2.6f, GOLD, (1 - burst) * (1 - burst)); m.wave(0, 4.9f, 1.4f, 0, 0.2f, 1, 1 + 4.5f * ease(burst), 0.3f, alpha(GOLD, 0.6f * (1 - burst))); }
    }

    /** Before him the frost draws the marks of his paws; when he runs, every stride leaves one burning cold, and wind and snow are torn along the lane. */
    private static void prints(MagicMesh m, float t, float run, float z) {
        for (int k = 0; k < 10; k++) {
            float at = k < 2 ? 0.4f + k * 0.7f : 0, pz_ = k < 2 ? 0.2f : -0.5f + 2.25f * k, px_ = (k % 2 == 0 ? -1 : 1) * 1.02f, since = k < 2 ? t - at : z + 0.9f - pz_; if (since <= 0) continue;
            float on = (k < 2 ? smooth(since / 3) : clamp(since)) * (1 - smooth((t - 31 - k * 0.6f) / 8)), fresh = k < 2 ? 1 - smooth((t - 8) / 6) : 1 - clamp(since / 5);
            for (int i = t < 30 ? 0 : 3; i < 4; i++) { float a = i == 3 ? 0 : (i - 1) * 0.55f, d = i == 3 ? 0 : 0.55f; m.sign(SOFT, true, px_ + sin(a) * d, 0.05f, pz_ + cos(a) * d, 0, 1, 0, i == 3 ? 0.52f : 0.30f, 0, alpha(blend(BLUE, ICE, fresh), on * (0.55f + 0.45f * fresh))); }
            if (k < 2) for (int i = 0; i < 5; i++) { float e = frac(t * 0.10f + i * 0.2f + k * 0.13f), a = i * 2.4f; m.sprite(LICK, i % 2 == 0, px_ + cos(a) * 0.35f, 0.35f + 1.7f * e, pz_ + sin(a) * 0.35f, 0.50f * (1 - 0.6f * e), 0.12f * sin(t * 0.4f + i), alpha(blend(SNOW, BLUE, e), span(t, 1, 3, 7, 11) * (1 - e) * clamp(e * 6))); }
            else if (since < 5) for (int i = 0; i < 4; i++) { float a = i * 1.6f + k, e = since / 5; m.streak(SPARK, false, px_ + cos(a) * e * 1.3f, 0.15f + 2.4f * e * (1 - e), pz_ + sin(a) * e * 1.3f - 0.6f * e, cos(a) * 0.4f, 0.5f * (1 - 2 * e), sin(a) * 0.4f, 0.10f, alpha(ICE, 0.8f * (1 - e)), alpha(WHITE, 1 - e)); }
        }
        float wind = span(t, 16, 19, 25, 28.5f);
        if (wind > 0) for (int j = 0; j < 10; j++) { float s = j % 2 == 0 ? 1 : -1, w = s * (1.9f + 1.8f * rnd(j, 361)), h = 0.5f + 4.6f * rnd(j, 362), f0 = frac(t * 0.13f + rnd(j, 363)); for (int q = 0; q <= 6; q++) { float f = q / 6f; m.point(w + 0.15f * sin(f * 4 + j), h + 0.12f * sin(f * 5 + t * 0.2f), z + 3 - 8 * f0 - 4.5f * f, 0.09f * sin(PI * f) + 0.01f, alpha(j % 3 == 0 ? ICE : WHITE, 0.8f * wind * sin(PI * f) * sin(PI * f0))); } m.ribbon(SOFT, false, 0, 0.5f); }
    }

    /** The bite: two rows of great fangs of ice close over the place, and the cold bursts out of it. */
    private static void bitten(MagicMesh m, float t, float x, float z) {
        float e = (t - BITE) / 15, shut = clamp((t - BITE + 1) / 1.4f), left = 1 - smooth((t - 36) / 9);
        if (left > 0) for (int i = 0; i < 9; i++) {                                    // the lower row stays in the ground
            float a = TAU * i / 9 + 0.35f, r = 2.35f, l = (1.9f + 0.8f * rnd(i, 371)) * back(shut) * left, lean = 0.34f; m.shard(x + cos(a) * (r - lean * l * 0.5f), l * 0.42f, z + sin(a) * (r - lean * l * 0.5f), -cos(a) * lean * l * 0.5f, l * 0.55f, -sin(a) * lean * l * 0.5f, 0.42f * left, a, alpha(i % 2 == 0 ? 0xFFBFEFFF : ICE, 0.95f * left));
        }
        if (e <= 0 || e >= 1) return;
        float k = (1 - e) * (1 - e);
        m.light(x, 1.4f, z, 3.6f, ICE, k); m.wave(x, 0.25f, z, 0, 1, 0, 1.2f + 6.2f * ease(e), 0.25f, alpha(SNOW, 0.85f * (1 - e)));
        for (int o = 0; o < 2; o++) { for (int j = 0; j < 3; j++) for (int i = 0; i <= 16; i++) { float a = TAU * i / 16, r = (j == 0 ? 0.01f : j == 1 ? 2.8f : 5.0f * (0.94f + 0.06f * sin(a * 4 + 1))) * ease(e * 2.4f); m.node(x + cos(a) * r, 0.03f + 0.02f * o, z + sin(a) * r, o == 0 ? 0.5f : cos(a) * r * 0.2f, o == 0 ? 0.5f : sin(a) * r * 0.2f, alpha(o == 0 ? BLUE : SNOW, (1 - smooth(e * 1.3f - 0.3f)) * (j == 2 ? 0 : 0.85f))); } m.net(o == 0 ? SOFT : RIME, false, 17); }
        roll(m, t, 380, x, z, 0.8f, 5.2f, 1.6f, 10, e, SNOW); splinters(m, 6, 390, x, 1.2f, z, 4.2f, 2.0f, 1.5f, e); sparks(m, m.some(16, 8), 395, x, 1.6f, z, 5, 1.8f, e, ICE);
    }

    /** What is left of him goes up as small cold flames. */
    private static void wisps(MagicMesh m, float t, float y, float z, float gone) {
        for (int i = 0, n = m.some(24, 10); i < n; i++) {
            float at = 0.55f * rnd(i, 401), e = clamp((gone - at) / 0.45f); if (e <= 0 || e >= 1) continue;
            m.sprite(LICK, i % 2 == 0, (rnd(i, 402) - 0.5f) * 3.2f + 0.5f * sin(t * 0.3f + i), y - 2 + 4.6f * rnd(i, 403) + 2.6f * e, z - 4 + 7.5f * rnd(i, 404), 0.62f * (1 - e) + 0.1f, 0.2f * sin(t * 0.3f + i), alpha(blend(SNOW, BLUE, e), (1 - e) * clamp(e * 6)));
        }
    }
    private static float back(float x) { x = clamp(x) - 1; return 1 + 2.2f * x * x * x + 1.2f * x * x; }
}
