package com.newuniverse.nusmp.vfx.client.flow;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

/**
 * The five great spells of Painting Magic. Figures are blocky models ({@link PaintFigure}), the magic round them is painted: storms are turned bodies that wear the bands of {@link MagicMesh#STORM_PAINTING}.
 * CAST frames look along +x (the target at len), BURST frames along +z (the caster at 0). No allocation; at most about 2,000 faces.
 */
final class PaintGrand {
    static final int FIRE = 0, ICE = 1, WIND = 2, WATER = 3;
    private static final float PI = (float) Math.PI, TAU = PI * 2;
    private static final int SMOKE_DARK = 0xFF6B5A4C, DUST = 0xFFB79A78, GOLD = 0xFFFFD860, PALE = 0xFFFFF4C8;
    private PaintGrand() {}

    static float back(float x) { x = clamp(x) - 1; return 1 + 2.7f * x * x * x + 1.7f * x * x; }      // past the mark, then home
    static int grey(float k) { int g = Math.round(255 * clamp(k)); return 0xFF000000 | g << 16 | g << 8 | g; }

    // ------------------------------------------------------------------ pieces
    static final int BALL = 0, COLUMN = 1;
    private static float sway(float f, float t, float k) { return 0.13f * sin(t * 0.21f + f * 4.6f + k) * f; }
    private static float girth(int shape, float f, float r0, float r1, float t) {
        if (shape == COLUMN) { float low = (1 - f) * (1 - f) * (1 - f), top = f * f * f * f; return r1 * (0.86f + 0.75f * low * low + 0.60f * top + 0.07f * sin(f * 15 - t * 0.55f)); }
        float q = f < 0.55f ? (f - 0.55f) / 0.57f : (f - 0.55f) / 0.455f; return Math.max(r0 * (1 - f), r1 * (float) Math.sqrt(Math.max(0, 1 - q * q)));
    }
    /**
     * A roaring storm: foot at x, y, z, {@code h} high, leaning towards lx, lz. A dim core, and round it broad painted coils that climb while they spin. A BALL swells from a foot r0 wide to r1 and closes again (the lips lie on it
     * like brush strokes); a COLUMN stays r1 wide, its coils roll over one another.
     */
    static void storm(MagicMesh m, int shape, int band, float x, float y, float z, float h, float r0, float r1, float lx, float lz, float t, int way, float left, float light) {
        if (left < 0.03f || h < 0.05f) return; boolean ball = shape == BALL; int rows = m.some(ball ? 10 : 7, 5), n = m.some(ball ? 16 : 12, 9);
        for (int i = 0; i <= rows; i++) {
            float f = i / (float) rows, r = girth(shape, f, r0, r1, t) * 0.93f, bow = f * f, top = left * (ball ? 1 : 1 - smooth((f - 0.80f) / 0.20f) * 0.9f);
            for (int k = 0; k <= n; k++) { float a = k % n * TAU / n; m.node(x + lx * bow + sway(f, t, 0) * r1 + cos(a) * r, y + h * f, z + lz * bow + sway(f, t, 1.6f) * r1 + sin(a) * r, way * k / (float) n + t * 0.05f, (band + 0.96f - 0.92f * f) / 4f, alpha(grey(light * (0.62f + 0.24f * f)), top)); }
        }
        m.net(STORM_PAINTING, false, n + 1);
        int arms = ball ? 4 : 3, along = m.some(ball ? 24 : 26, 13); float turns = ball ? 1.15f : 2.1f, rise = h / arms / turns * (ball ? 1.25f : 1.12f);
        for (int c = 0; c < arms; c++) {
            for (int i = 0; i <= along; i++) {
                float g = i / (float) along, f = g * 0.95f, a = way * (g * turns * TAU + t * 0.30f) + c * TAU / arms, bow = f * f, on = left * smooth(g * 9 + 0.05f) * smooth((1 - g) * 4), beat = 1 + 0.05f * sin(g * 19 - t * 0.7f + c), ca = cos(a), sa = sin(a), lit = light * (0.93f + 0.07f * (ca * -0.5f + sa * -0.8f));
                for (int j = 0; j < 4; j++) {
                    float up = (j == 0 ? -0.45f : j == 1 ? -0.10f : j == 2 ? 0.26f : 0.62f) * rise, out = (ball ? j == 0 ? 0.95f : j == 1 ? 1.05f : j == 2 ? 1.08f : 1.11f : j == 0 ? 0.92f : j == 1 ? 1.14f : j == 2 ? 1.22f : 1.12f) * beat, fy = clamp(f + up / h), r = girth(shape, ball ? fy : f, r0, r1, t) * out, by = ball ? fy * fy : bow;
                    m.node(x + lx * by + sway(f, t, 0) * r1 + ca * r, Math.max(y + 0.02f, y + h * f + up), z + lz * by + sway(f, t, 1.6f) * r1 + sa * r, g * 2.2f - t * 0.055f + c * 0.31f, (band + (ball ? 0.94f - 0.21f * c - 0.085f * j : 0.95f - 0.27f * c - 0.12f * j)) / 4f, alpha(grey(lit * (j == 0 ? ball ? 0.94f : 0.52f : j == 1 && !ball ? 0.84f : 1)), on * (j == 3 ? 0.36f : 1)));
                }
            }
            m.net(STORM_PAINTING, false, 4);
        }
    }
    /** The burning edge of a storm: tongues that stand outwards all along its outline, as the viewer sees it. */
    private static void rim(MagicMesh m, float x, float y, float z, float r, float h, float t, int count, int hot, int pale, float left) {
        float dx = m.eye(2) - z, dz = -(m.eye(0) - x), d = Math.max(1e-3f, (float) Math.sqrt(dx * dx + dz * dz)); dx /= d; dz /= d;
        for (int i = 0, n = m.some(count, count / 2); i < n; i++) {
            float a = -0.75f + (PI + 1.5f) * (i + 0.5f * sin(t * 0.2f + i)) / n, f = frac(t * 0.055f + rnd(i, 3)), l = r * (0.42f + 0.34f * rnd(i, 5)) * sin(PI * clamp(f * 1.05f)), q = 0.94f + 0.26f * f, c = cos(a), s = sin(a);
            m.sprite(LICK, true, x + dx * c * r * q, y + s * h * 0.5f * q, z + dz * c * r * q, l, PI / 2 - a + 0.25f * sin(t * 0.3f + i), alpha(i % 3 == 0 ? pale : hot, left * (1 - f * 0.6f)));
        }
    }
    /** A stream of storm along the points X, Y, Z with the half width W (FlowParts), n of them. */
    static void stream(MagicMesh m, int band, int n, float t, float left) { stream(m, STORM_PAINTING, band, n, 9, t, left); }
    static void stream(MagicMesh m, int tex, int band, int n, int sides, float t, float left) {
        for (int i = 0; i < n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1); float dx = X[b] - X[a], dy = Y[b] - Y[a], dz = Z[b] - Z[a], l = Math.max(1e-4f, (float) Math.sqrt(dx * dx + dy * dy + dz * dz)); dx /= l; dy /= l; dz /= l;
            float ux = Math.abs(dy) > 0.9f ? 1 : 0, uy = 1 - ux, px = dy * 0 - dz * uy, py = dz * ux, pz = dx * uy - dy * ux; l = Math.max(1e-4f, (float) Math.sqrt(px * px + py * py + pz * pz)); px /= l; py /= l; pz /= l;
            float qx = dy * pz - dz * py, qy = dz * px - dx * pz, qz = dx * py - dy * px, f = i / (n - 1f), on = left * smooth(f * 5 + 0.15f) * smooth((1 - f) * 7 + 0.25f);
            for (int k = 0; k <= sides; k++) { float g = k % sides * TAU / sides, w = W[i] * (1 + 0.16f * sin(2 * g + f * 15 - t * 0.9f)), c = cos(g) * w, s = sin(g) * w; m.node(X[i] + px * c + qx * s, Y[i] + py * c + qy * s, Z[i] + pz * c + qz * s, f * 1.6f - t * 0.09f, (band + 0.04f + 0.92f * k / sides) / 4f, alpha(0xFFFFFFFF, on)); }
        }
        m.net(tex, false, sides + 1);
    }
    /** Tongues of flame, or of frost, licking off a storm. */
    static void tongues(MagicMesh m, float x, float y, float z, float r, float h, float t, int count, int color, float left) {
        for (int i = 0, n = m.some(count, count / 3); i < n; i++) { float f = frac(t * 0.045f + rnd(i, 3)), a = i * 2.4f + t * 0.16f, q = r * (0.75f + 0.45f * f); m.sprite(LICK, true, x + cos(a) * q, y + h * (0.25f + 0.95f * f), z + sin(a) * q, r * (0.30f + 0.28f * rnd(i, 5)) * sin(PI * clamp(f * 1.1f)), 0.5f * sin(a), alpha(color, left * (1 - f) * 0.9f)); }
    }
    /** Dust thrown out over the ground. */
    static void dust(MagicMesh m, float x, float y, float z, float r, float e, int color, int count) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(count, count / 2); i < n; i++) { float a = i * 2.4f, v = 0.55f + 0.5f * rnd(i, 7), q = r * v * ease(e); m.sprite(SMOKE, false, x + cos(a) * q, y + 0.25f + (0.5f + 0.8f * rnd(i, 8)) * e * r * 0.3f, z + sin(a) * q, r * (0.18f + 0.26f * e), a + e, alpha(color, 0.62f * (1 - e) * smooth(e * 8))); }
    }
    /** Chunks of the ground flung up and falling again. */
    static void rubble(MagicMesh m, float x, float y, float z, float r, float high, float time, float life, int count, int salt) {
        float e = time / life; if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(count, count / 2); i < n; i++) {
            float a = i * 2.4f + salt, v = 0.45f + 0.65f * rnd(i, salt), up = high * (0.5f + 0.7f * rnd(i, salt + 1)) * 4 * e * (1 - e), s = (0.030f + 0.030f * rnd(i, salt + 2)) * smooth((1 - e) * 5);
            PaintFigure.rest(); for (int j = 0; j < 3; j++) PaintFigure.bend(j, time * 0.25f + i, time * 0.19f, i); chunk(m, i % 3, x + cos(a) * r * v * ease(e * 1.4f), y + up, z + sin(a) * r * v * ease(e * 1.4f), s);
        }
    }
    /** Slabs of ground pushed up in a ring, leaning outwards. */
    static void slabs(MagicMesh m, float x, float y, float z, float r, float size, float up, int count, int salt) {
        for (int i = 0, n = m.some(count, count / 2); i < n; i++) { float a = i * TAU / n + 0.3f * rnd(i, salt), q = r * (0.86f + 0.28f * rnd(i, salt + 1)), s = size * (0.7f + 0.6f * rnd(i, salt + 2)); PaintFigure.rest(); for (int j = 0; j < 3; j++) PaintFigure.bend(j, sin(a) * 0.65f, a * 3, -cos(a) * 0.65f); chunk(m, i % 4 == 3 ? 2 : i % 2, x + cos(a) * q, y - s * 5 * (1 - up), z + sin(a) * q, s); }
    }
    /** Paint that bursts from a point: long drops that stretch along their way, and fall. */
    static void spatter(MagicMesh m, float x, float y, float z, float r, float e, int count, int salt, int low, int high) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(count, count / 2); i < n; i++) {
            float a = i * 2.4f + salt, v = 0.5f + 0.6f * rnd(i, salt), lift = 0.35f + 0.9f * rnd(i, salt + 1), q = r * v * ease(e), h = r * lift * (2.6f * e - 2.9f * e * e), l = r * 0.34f * (1 - e), w = r * (0.045f + 0.05f * rnd(i, salt + 2)) * (1 - e * e);
int c = i % 3 == 0 ? high : low; float dx = cos(a) * l, dy = l * (lift - 1.8f * e), dz = sin(a) * l;
            for (int j = 0; j < 5; j++) { float g = j / 4f; m.point(x + cos(a) * q + dx * g, y + h + dy * g - l * 0.5f * (1 - g) * (1 - g), z + sin(a) * q + dz * g, w * 1.5f * (0.15f + g) * (j == 4 ? 0.45f : 1), blend(c, high, g)); }
            m.ribbon(SOFT, false, 1, 0);
        }
        m.sprite(PAINT_SPLASH, false, x, y + 0.1f, z, r * (0.35f + 0.5f * ease(e)), salt + e * 0.4f, alpha(low, 0.9f * (1 - e)));
    }
    /** A heavy blow: a white flash, cracked ground, spears of light, two rings, embers and rolling dust. {@code time} in ticks since it landed. */
    static void impact(MagicMesh m, float x, float y, float z, float r, float time, int hot, int pale) {
        if (time < 0) return; float e = clamp(time / 16);
        m.sign(CRACK, false, x, y + 0.03f, z, 0, 1, 0, r * 1.25f * ease(time / 3), 0.7f, alpha(0xFF140C08, 0.95f * (1 - smooth((time - 16) / 10))));
        if (e >= 1) return;
        m.halo(x, y + r * 0.35f, z, r * 0.2f, r * 1.2f * (1 - clamp(time / 6)), alpha(pale, 0.55f));
        m.wave(x, y + 0.12f, z, 0, 1, 0, r * 1.6f, clamp(time / 9), pale); m.wave(x, y + 0.18f, z, 0, 1, 0, r * 1.1f, clamp((time - 2.5f) / 10), hot);
        for (int i = 0, n = m.some(14, 7); i < n; i++) { float a = i * 2.4f, l = r * (0.7f + 0.8f * rnd(i, 21)) * ease(time / 4), up = 0.35f + 1.3f * rnd(i, 22), g = smooth(time / 8); m.streak(STREAK, true, x + cos(a) * l * g, y + l * up * g, z + sin(a) * l * g, cos(a) * l * (1 - g), l * up * (1 - g), sin(a) * l * (1 - g), r * 0.07f, alpha(pale, 1 - g), alpha(hot, 0)); }
        for (int i = 0, n = m.some(22, 8); i < n; i++) { float a = i * 2.4f + 1, q = r * (0.3f + 1.1f * rnd(i, 23)) * ease(e * 1.3f); m.sprite(SPARK, true, x + cos(a) * q, y + r * (0.3f + 1.4f * rnd(i, 24)) * (2.2f * e - 1.6f * e * e), z + sin(a) * q, 0.16f + 0.14f * rnd(i, 25), a, alpha(i % 2 == 0 ? hot : pale, 1 - e)); }
        dust(m, x, y, z, r * 1.3f, e, DUST, 16);
    }
    /** One of the three kinds of chunk; the others are shrunk away. */
    static void chunk(MagicMesh m, int kind, float x, float y, float z, float s) { PaintFigure.RUBBLE.part(m, kind, x, y, z, s); }
    /** A splat of wet paint lying on the ground. */
    static void splat(MagicMesh m, float x, float y, float z, float r, float turn, int color, float left) { m.sign(PAINT_SPLASH, false, x, y, z, 0, 1, 0, r, turn, alpha(color, left)); }
    static void sparks(MagicMesh m, float x, float y, float z, float r, float h, float t, int count, int color, float left) {
        for (int i = 0, n = m.some(count, count / 3); i < n; i++) { float f = frac(t * (0.018f + 0.02f * rnd(i, 1)) + rnd(i, 2)), a = i * 2.4f + f * 2; m.sprite(SPARK, true, x + cos(a) * r * (0.35f + 0.75f * rnd(i, 4)), y + h * f, z + sin(a) * r * (0.35f + 0.75f * rnd(i, 4)), 0.10f + 0.12f * rnd(i, 6), a, alpha(color, left * sin(PI * f))); }
    }
    /** Rays that fan out behind a figure. */
    static void rays(MagicMesh m, float x, float y, float z, float r, float t, int color, float left) {
        for (int i = 0; i < 9; i++) { float a = i * TAU / 9 + t * 0.012f, l = r * (0.75f + 0.35f * sin(i * 1.9f + t * 0.07f)), dx = (m.eye(2) - z), dz = -(m.eye(0) - x), d = Math.max(1e-3f, (float) Math.sqrt(dx * dx + dz * dz)); dx /= d; dz /= d; m.streak(STREAK, true, x + dx * cos(a) * r * 0.2f, y + sin(a) * r * 0.2f, z + dz * cos(a) * r * 0.2f, dx * cos(a) * l, sin(a) * l, dz * cos(a) * l, r * 0.10f, alpha(color, left * 0.55f), alpha(color, 0)); }
    }

    // ------------------------------------------------------------------ Souterrain Giant's Strong Arm
    static void strongArm(MagicMesh m, float t, float dur, float L) {
        float up = back((t - 4) / 6), gone = smooth((t - dur + 8) / 8), size = 0.122f, open = ease(t / 5), quake = t > 4 && t < 13 ? 0.09f * (1 - (t - 4) / 9) : 0;
        splat(m, L, 0.05f, 0, 6.6f * open, 0.4f, 0xFF3A1E0E, 1 - gone); splat(m, L, 0.07f, 0, 4.6f * open, 1.7f, 0xFF7A4A28, 1 - gone);
        for (int i = 0; i < 12; i++) { float a = i * TAU / 12 + 0.2f, q = 3.2f * (1 - 0.6f * clamp(t / 4)); m.streak(STREAK, false, L + cos(a) * q, 0.12f, sin(a) * q, -cos(a) * 1.4f, 0.1f, -sin(a) * 1.4f, 0.16f, alpha(0xFF2A140A, 1 - clamp((t - 2) / 3)), alpha(0xFFC79460, 0)); }      // the paint is sucked together first
        if (t < 4) return;
        float y = mix(-10.5f, 0.9f, up) - 2.0f * gone, sway = 0.05f * sin(t * 0.35f);
        PaintFigure.rest(); PaintFigure.bend(0, sway * 0.5f, (1 - clamp((t - 4) / 7)) * 1.9f, sway); PaintFigure.bend(1, 0.12f * sin(t * 0.7f) * (1 - clamp((t - 9) / 9)), 0, 0);
        PaintFigure.FIST.draw(m, L + quake * sin(t * 9), y, quake * cos(t * 7), size, -PI / 2, 0, -y - 0.6f, mix(11, -0.6f, gone) - y, 1.4f, 0xFFFFFFFF);
        for (int i = 0, n = m.some(26, 10); i < n; i++) { float a = i * 2.4f, q = 2.3f + 1.6f * rnd(i, 1), e = clamp((t - 4) / 9), h = 9f * e * (0.3f + 0.8f * rnd(i, 2)); m.streak(STREAK, false, L + cos(a) * q, h * 0.5f, sin(a) * q, cos(a) * 0.4f, 3.8f, sin(a) * 0.4f, 0.13f, alpha(0xFF6E4322, 0.9f * (1 - e)), alpha(0xFFF0D0A0, 0)); }      // paint torn upwards with it
        slabs(m, L, 0.1f, 0, 3.0f, 0.135f, up * (1 - gone), 13, 4); spatter(m, L, 0.8f, 0, 6.6f, clamp((t - 4) / 16), 34, 4, 0xFF5A3218, 0xFFC79460); spatter(m, L, 5.5f, 0, 5.4f, clamp((t - 7) / 14), 20, 7, 0xFF6E4322, 0xFFD8AC78); spatter(m, L, 0.6f, 0, 5.0f, clamp((t - 5) / 14), 10, 9, 0xFF2F9A5A, 0xFF58D0F0);
        for (int i = 0, n = m.some(12, 5); i < n; i++) { float f = frac(t * 0.06f + rnd(i, 11)), a = i * 2.4f, q = 2.0f + 0.4f * rnd(i, 12); if (t > 9) m.sprite(SOFT, false, L + cos(a) * q, mix(5.6f, 0.1f, f * f) - 2 * gone, sin(a) * q, 0.17f, 0, alpha(0xFF5A3218, 1 - gone)); }      // it drips
        rubble(m, L, 0.2f, 0, 7.6f, 6.4f, t - 4, 22, 18, 3); impact(m, L, 0, 0, 5.2f, t - 4, 0xFFFFA850, 0xFFFFF0D0); m.wave(L, 8.6f, 0, 0, 1, 0, 5.6f, clamp((t - 8) / 8), 0xFFFFFFFF);
    }

    // ------------------------------------------------------------------ Deux Tempetes of Fire and Ice
    static void tempests(MagicMesh m, float t, float dur, float p) {
        float in = back(t / 12), left = 1 - smooth((t - dur + 12) / 12), R = 3.3f * p; if (in < 0.03f) return;
        for (int k = 0; k < 2; k++) {
            float a = t * 0.024f + k * PI, x = cos(a) * R, z = sin(a) * R, gx = x - m.eye(0), gz = z - m.eye(2), low = in * clamp(((float) Math.sqrt(gx * gx + gz * gz) - 2) / 3), lx = cos(a) * 2.1f * low, lz = sin(a) * 2.1f * low, h = 6.4f * low, r = 2.75f * low;      // a storm beside the viewer crouches, or it would swallow the camera
            boolean fire = k == 0; int band = fire ? FIRE : ICE, way = fire ? 1 : -1, hot = fire ? 0xFFFF7A18 : 0xFF7CD0FF, pale = fire ? 0xFFFFE060 : 0xFFFFFFFF;
            if (low < 0.08f) continue;
            float mx = x + lx * 0.34f, my = -1 + h * 0.56f, mz = z + lz * 0.34f;
            m.halo(mx, my, mz, r * 0.9f, r * 1.75f, alpha(hot, 0.34f * left)); rim(m, mx, my, mz, r, h, t, 24, hot, pale, left);
            splat(m, x, -0.94f, z, 3.4f * low, t * 0.05f, fire ? 0xFF3A0E06 : 0xFFBFEAFF, 0.9f * left);
            storm(m, BALL, band, x, -1, z, h, 0.9f * low, r, lx, lz, t, way, left, 1);
            storm(m, BALL, fire ? FIRE : WATER, x - lx * 0.2f, -1, z - lz * 0.2f, h * 0.36f, 0.8f * low, 1.35f * low, lx * 0.1f, lz * 0.1f, t * 1.7f + 9, -way, left, 1);      // the boiling foot it is painted from
            for (int i = 0, n = m.some(16, 6); i < n; i++) { float f = frac(t * 0.05f + rnd(i, 31)), b = i * 2.4f + t * 0.1f, q = (0.9f + 1.5f * f) * low; m.sprite(fire ? FLAME : CLOUD, fire, x + cos(b) * q, -1 + (0.3f + 1.1f * f) * low, z + sin(b) * q, 0.95f * sin(PI * f) * low, b, alpha(fire ? 0xFFFF8A1E : 0xFFE6F6FF, 0.8f * left)); }
            sparks(m, x, -0.8f, z, 3.8f * low, 8 * low, t, 26, pale, left); dust(m, x, -1, z, 4.2f * low, frac(t / 22), fire ? 0xFF4A342C : 0xFFE4F2FF, 9);
            if (fire) { for (int i = 0, n = m.some(6, 3); i < n; i++) { float f = frac(t * 0.02f + i / 6f), b = i * 2.4f; m.sprite(SMOKE, false, mx + cos(b) * 1.4f * low, my + h * (0.45f + 0.45f * f), mz + sin(b) * 1.4f * low, (1.0f + 1.5f * f) * low, b + f, alpha(0xFF3A2A26, 0.5f * (1 - f) * left)); } }
            else for (int i = 0, n = m.some(18, 8); i < n; i++) { float b = i * 2.4f + t * 0.10f * way, v = -0.35f + 1.25f * (i + 0.5f) / n, c = (float) Math.sqrt(Math.max(0, 1 - v * v)), q = r * 1.06f; FlowSolids.crystal(m, mx + cos(b) * c * q, my + v * h * 0.5f, mz + sin(b) * c * q, cos(b) * c * low, v * low, sin(b) * c * low, (0.26f + 0.20f * rnd(i, 6)) * low * left, b, 0xFF5CBCF8, 0xFFFFFFFF, 1); }
        }
    }

    // ------------------------------------------------------------------ God's Game
    static void godsGame(MagicMesh m, float t, float dur) {
        float in = back((t - 2) / 14), left = 1 - smooth((t - dur + 14) / 14), x = -9.5f, z = 16f, y = 0.1f + 0.18f * sin(t * 0.07f), size = 0.168f, hit = smooth(t / 14);
float bx = x + 1.6f * (x - m.eye(0)) / 14, bz = z + 1.6f * (z - m.eye(2)) / 14;      // the glare lies behind his head, seen from the viewer
        rays(m, bx, y + 7.0f, bz, 9.5f * hit, t, 0xFFBFE8FF, left); m.halo(bx, y + 7.2f, bz, 3.4f, 7.5f * hit, alpha(0xFF9AD8FF, 0.42f * left)); m.halo(bx, y + 7.2f, bz, 1.4f, 3.2f * hit, alpha(0xFFFFFFFF, 0.5f * left));
        PaintFigure.rest(); float b = 0.03f * sin(t * 0.09f), blow = smooth((t - 12) / 10), knock = 0.10f * sin(t * 0.13f);
        PaintFigure.bend(0, b * 0.5f, -0.16f * blow, 0); PaintFigure.bend(1, 0.10f + b, 0.22f * sin(t * 0.045f) - 0.1f, 0);
        PaintFigure.bend(2, 0.10f + knock * 1.2f, 0, 0.62f + 0.18f * blow); PaintFigure.bend(3, -0.85f - 0.45f * blow, 0, 0.10f);      // both fists held low and wide, so that his face is seen
        PaintFigure.bend(5, 0.05f - knock * 1.2f, 0, -0.62f - 0.12f * blow); PaintFigure.bend(6, -0.95f - 0.35f * blow, 0, 0.10f);
        PaintFigure.bend(8, 0, 0.03f * sin(t * 0.05f), 0);
        float rise = mix(-5, 0, in); PaintFigure.CLOUD_GOD.draw(m, x, y + 1.6f + rise, z, size, 2.25f, 0, -9, mix(-2, 8, hit) * left + (left - 1) * 3, 1.4f, 0xFFFFFFFF);
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = i * 2.4f + t * 0.008f, q = 2.0f + 2.1f * rnd(i, 1); m.sprite(CLOUD, false, x + cos(a) * q * 1.7f, y - 0.4f + 0.9f * rnd(i, 2), z + sin(a) * q * 1.3f, 1.5f + 0.9f * rnd(i, 3), 0.2f * sin(a), alpha(0xFFF4F8FF, 0.72f * hit * left)); }
        sparks(m, x, y, z, 4.0f, 7.5f, t, 18, 0xFFE6F8FF, left);
        for (int k = 0; k < 5; k++) {      // the rules of the game: hard, cornered ribbons of light, like arrows of the sky, that turn round him and round which every shot bends
            float r = k == 4 ? 4.2f : 2.3f + 0.4f * (k % 2), open = smooth((t - 6 - k * 2) / 10) * left, spin = (k % 2 == 0 ? 0.10f : -0.075f) * t + k * TAU / 5, lift = k == 4 ? 2.6f : -0.5f + 0.62f * k; if (open < 0.03f) continue; int way = k % 2 == 0 ? 1 : -1;
            for (int side = 0; side < 2; side++) {
                for (int i = 0; i < 6; i++) { float f = i / 5f, a = spin - way * f * 2.6f * open, q = r * (1 + 0.13f * (i % 2 == 0 ? 1 : -1)); m.point(cos(a) * q, lift + 0.34f * (i % 2 == 0 ? 1 : -1), sin(a) * q, (side == 0 ? 0.30f : 0.075f) * (1 - 0.8f * f), alpha(side == 0 ? 0xFF58BCFF : 0xFFFFFFFF, open * (1 - 0.75f * f))); }
                m.ribbon(side == 0 ? SOFT : RIBBON, true, 1, 0);
            }
            float a = spin, q = r * 1.13f, y0 = lift + 0.34f; for (int s = -1; s <= 1; s += 2) m.streak(STREAK, true, cos(a) * q, y0, sin(a) * q, way * sin(a) * 0.8f * open, s * 0.45f * open, -way * cos(a) * 0.8f * open, 0.13f, alpha(0xFFFFFFFF, open), alpha(0xFF8AD8FF, 0));      // the arrow head
        }
        for (int k = 0; k < 3; k++) { float w = t * 0.9f + k * 17, on = (float) Math.pow(Math.max(0, sin(w * 0.11f)), 6) * left * hit; if (on > 0.1f) bolt(m, bx - 4 + k * 4, y + 9.5f, bz, bx - 7 + k * 7, y + 2, bz - 1, 2.4f, 0.09f, (int) (w / 3), on, 0xFF58BCFF, 0xFFFFFFFF); }
        splat(m, 0, -0.94f, 0, 3.6f * hit, -t * 0.02f, 0xFFBEE4FF, 0.55f * left); m.wave(0, -0.9f, 0, 0, 1, 0, 7f, clamp(t / 12), 0xFFDDF4FF);
    }
    /** A shot meets the rules: it runs once round a loop of light and comes apart in paint. */
    static void bent(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur);
        for (int i = 0; i < 16; i++) { float f = i / 15f, a = f * 5 + e * 4; m.point(cos(a) * p * (0.9f + 0.5f * e), sin(a) * p * (0.9f + 0.5f * e), 0.3f * p * sin(a * 2), 0.16f * p * sin(f * PI) * (1 - e), alpha(0xFFFFFFFF, 1 - e)); }
        m.ribbon(RIBBON, true, 1, 0); spatter(m, 0, 0, 0, 1.6f * p, e, 12, 5, 0xFF7CB4E8, 0xFFE4F6FF); m.wave(0, 0, 0, 1, 0, 0, 1.6f * p, e, 0xFFBFE8FF);
    }

    // ------------------------------------------------------------------ Master of Valhalla
    private static final float FACE = -0.62f;      // the war god is turned half towards the one who calls him
    static void valhalla(MagicMesh m, float t, float dur, float L) {
        float in = clamp(t / 11), left = 1 - smooth((t - dur + 12) / 12), size = 0.134f, x = 17f, z = -8.5f, call = back((t - 8) / 8), glow = smooth(t / 9) * left, tall = 10.8f, span = 9.2f;
        float ex = x - m.eye(0), ez = z - m.eye(2), d = Math.max(1, (float) Math.sqrt(ex * ex + ez * ez)), bx = x + ex / d * 2.2f, bz = z + ez / d * 2.2f;
        m.halo(bx, 6.2f, bz, 5.0f, 10.5f * glow, alpha(0xFFFFCC30, 0.42f)); m.halo(bx, 6.6f, bz, 2.4f, 5.6f * glow, alpha(0xFFFFF6B0, 0.40f)); rays(m, bx, 6.6f, bz, 12.5f * glow, t, GOLD, 1);
        splat(m, x, 0.05f, z, 6.4f * ease(t / 8), 0.6f, 0xFFF4C440, 0.9f * left); splat(m, x, 0.08f, z, 4.2f * ease(t / 8), 2.1f, 0xFFFFF2A8, 0.9f * left);
        PaintFigure.rest(); float b = 0.03f * sin(t * 0.12f), up = mix(0.12f, 1.24f, call), wind = 0.05f + 0.05f * sin(t * 0.30f);
        PaintFigure.bend(0, -0.05f * call + b * 0.4f, 0, 0); PaintFigure.bend(5, -0.14f * call - b, 0.12f * sin(t * 0.05f), 0);
        PaintFigure.bend(2, wind, 0, 0); PaintFigure.bend(3, wind * 0.9f, 0, 0.03f * sin(t * 0.25f)); PaintFigure.bend(4, 0.10f + 0.11f * sin(t * 0.30f - 1), 0, 0.04f * sin(t * 0.21f));
        PaintFigure.bend(6, -0.16f, 0, up + b); PaintFigure.bend(7, -0.10f, 0, 0.24f); PaintFigure.bend(8, 0, 0, 0.30f * call); PaintFigure.bend(9, -0.16f, 0, -up - b); PaintFigure.bend(10, -0.10f, 0, -0.24f); PaintFigure.bend(11, 0, 0, -0.30f * call);
        PaintFigure.WAR_GOD.draw(m, x, 0, z, size, FACE, 0, -1, mix(-1.2f, 13.5f, smooth(in)) * left + (left - 1) * 2, 1.8f, 0xFFFFFAE4);
        if (in < 1) { m.wave(x, 12f * smooth(in), z, 0, 1, 0, 5.0f, 0.45f, GOLD); sparks(m, x, 12f * smooth(in) - 1, z, 4, 1.5f, t * 3, 16, PALE, 1); }      // the brush line that paints him, from the foot up
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float a = i * 2.4f + 0.4f, q = 3.0f + 3.4f * rnd(i, 41), g = back((t - 5 - 5 * rnd(i, 42)) / 6) * left; if (g < 0.03f) continue; PaintFigure.rest(); PaintFigure.bend(3, 0.12f * sin(t * 0.2f + i), a, 0.1f * sin(t * 0.17f + i)); chunk(m, 3, x + cos(a) * q * 1.4f, 0.02f, z + sin(a) * q * 0.8f + 1.4f, 0.17f * g * (0.7f + 0.6f * rnd(i, 43))); }      // blue flowers spring up at his feet
        sparks(m, x, 0, z, 6.5f, 12, t, 28, PALE, glow); m.wave(x, 0.15f, z, 0, 1, 0, 10, clamp((t - 9) / 10), GOLD);
        if (t < 7) return; float go = smooth((t - 17) / (dur - 28)), born = back((t - 7) / 9), hard = clamp((t - dur + 13) / 4);
        for (int k = -1; k <= 1; k += 2) {      // two tornadoes as tall as he is, beside his hands; then they tear down the path and close on its end
            float tx = mix(x + k * span * cos(FACE), L, go), tz = mix(z - k * span * sin(FACE), k * 1.6f, clamp(go * 1.5f)), r = mix(1.75f, 1.35f, go) * Math.min(1, born), h = mix(tall, 7.5f, go) * born;
            storm(m, COLUMN, WIND, tx, 0, tz, h, r, r, 0.7f * sin(t * 0.13f + k), 0.6f * cos(t * 0.11f), t * 1.2f, k, left, 1);
            splat(m, tx, 0.06f, tz, 3.4f * r / 1.75f, t * 0.3f, 0xFF4E4258, 0.75f * left); dust(m, tx, 0, tz, 4.4f, frac(t / 11 + 0.3f * k), 0xFFCBC2D2, 9); sparks(m, tx, 0, tz, 3, 9, t * 2, 10, GOLD, left);
            for (int i = 0, n = m.some(4, 2); i < n; i++) { float f = frac(t / 26 + i / 4f), a = t * 0.42f * k + i * 0.9f, q = r * mix(1.5f, 2.0f, f); PaintFigure.rest(); PaintFigure.bend(0, t * 0.3f, t * 0.2f, i); chunk(m, 0, tx + cos(a) * q, 0.4f + h * 0.85f * f, tz + sin(a) * q, 0.062f * left * smooth((1 - f) * 6)); }
        }
        if (hard > 0) impact(m, L, 0, 0, 6, t - dur + 13, 0xFFFFC830, 0xFFFFF6D0);
    }

    // ------------------------------------------------------------------ Elemental Quintet
    /** The sword of light forms over him in a whirling globe of the elements, tips over and falls on the foe. */
    static void quintetSword(MagicMesh m, float t, float dur, float L) {
        float form = ease(t / (0.36f * dur)), fly = clamp((t - 0.54f * dur) / (0.14f * dur)), left = 1 - smooth((t - 0.88f * dur) / (0.12f * dur)), go = fly * fly, cx = Math.min(8.5f, L * 0.75f), high = 4.3f, size = 0.066f, lit = smooth(t / 5);
        float globe = form * (1 - smooth((t - 0.56f * dur) / (0.12f * dur))), r = 5.0f - 0.7f * smooth(t / (0.5f * dur));
        if (globe > 0.03f) {
            m.halo(cx, high, 0, r * 0.7f, r * 1.25f, alpha(0xFF8ACBFF, 0.20f * globe));
            for (int k = 0; k < 11; k++) {      // the whirl: water, wind, ice and fire run round one leaning axis and close into a globe
                int n = m.some(13, 7); float lat = -1.15f + 2.3f * (k + 0.5f) / 11, off = k * 2.4f + t * (0.30f + 0.05f * (k % 3)); if (k == 3 || k == 8) continue;
                for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = off - f * 2.5f, la = lat + 0.22f * sin(a * 2 + k), c = cos(la) * r, py = sin(la) * r, px = cos(a) * c; X[i] = cx + px * 0.95f - py * 0.30f; Y[i] = high + py * 0.95f + px * 0.30f; Z[i] = sin(a) * c; W[i] = (0.32f + 0.26f * rnd(k, 51)) * (float) Math.sqrt(Math.max(0, sin(PI * (0.04f + 0.92f * f)))) * globe; }
                stream(m, k == 5 ? FIRE : k % 3 == 0 ? WIND : k % 3 == 1 ? WATER : ICE, n, t, globe);
            }
            for (int i = 0, n = m.some(22, 10); i < n; i++) { float a = i * 2.4f + t * (0.22f + 0.1f * rnd(i, 52)), la = -1 + 2 * rnd(i, 53), c = cos(la) * r * (0.86f + 0.3f * rnd(i, 54)), py = sin(la) * r, px = cos(a) * c; PaintFigure.rest(); PaintFigure.bend(i % 3 == 2 ? 1 : 0, t * 0.2f + i, t * 0.15f, i); chunk(m, i % 3 == 2 ? 1 : 0, cx + px * 0.95f - py * 0.3f, high + py * 0.95f + px * 0.3f, sin(a) * c, 0.075f * globe * (0.35f + 1.1f * rnd(i, 55) * rnd(i, 56))); }
            for (int i = 0, n = m.some(26, 10); i < n; i++) { float a = i * 2.4f + t * 0.36f, la = 1.2f * sin(i * 1.7f), c = cos(la) * r * 1.03f; m.sprite(SPARK, true, cx + cos(a) * c, high + sin(la) * r, sin(a) * c, 0.16f + 0.16f * rnd(i, 57), a, alpha(i % 4 == 0 ? GOLD : 0xFFDFF6FF, globe)); }
            splat(m, cx, -0.94f, 0, 4.6f * globe, t * 0.06f, 0xFF7CB8E8, 0.7f * globe);
        }
        float tip = smooth((t - 0.46f * dur) / (0.10f * dur)), x = mix(cx, L, go), y = mix(high, 0.6f, go) + 0.8f * tip * (1 - go), turn = mix(0, PI / 2 + 0.75f, tip), s = size * form, dx = sin(turn), dy = cos(turn), foot = 22 * s;
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0.6f + (1 - form) * 7, 0);
        rays(m, x, y, 0, 6.2f * lit * (1 - go) * left, t * 2, PALE, 0.9f); m.halo(x, y, 0, 1.0f, 3.4f * form * left, alpha(0xFFFFE9A0, 0.30f));
        if (left > 0.03f) PaintFigure.SWORD.draw(m, x - dx * foot, y - dy * foot, 0, s, PI / 2, turn, -99, mix(-5, 11, form), 1.1f, alpha(0xFFFFFFFF, left));
        if (fly > 0 && fly < 1) for (int i = 0; i < 9; i++) { float a = i * TAU / 9, q = 0.5f + 0.7f * rnd(i, 58); m.streak(STREAK, true, x - 3.0f, y + 2.4f + cos(a) * q, sin(a) * q, 3.0f, -2.4f, 0, 0.10f, alpha(PALE, 0), alpha(0xFFFFFFFF, 0.9f)); }
        float w = t - 0.66f * dur; if (w <= 0) return; float e = clamp(w / (0.34f * dur));
        for (int i = 0; i < 5; i++) { float a = i * TAU / 5 + 0.3f, l = 10f * ease(e * 3); int c = i == 0 ? 0xFFFF7A2A : i == 1 ? 0xFF4AA8FF : i == 2 ? 0xFFBFF4DC : i == 3 ? 0xFFD8A060 : 0xFFFFE65A; m.streak(STREAK, true, L + cos(a) * 1.4f, -1, sin(a) * 1.4f, cos(a) * 1.2f, l * (0.6f + 0.3f * rnd(i, 59)), sin(a) * 1.2f, 0.75f * (1 - e), alpha(c, 1 - e), alpha(c, 0)); m.wave(L, -0.7f + 0.35f * i, 0, 0, 1, 0, 8.4f - i, clamp(e * 1.5f - 0.08f * i), c); }
        m.streak(STREAK, true, L, -1, 0, 0, 13f * ease(e * 3), 0, 2.0f * (1 - e), alpha(0xFFFFFFFF, 1 - e), alpha(GOLD, 0)); impact(m, L, -1, 0, 6.4f, w, GOLD, 0xFFFFFFFF); rubble(m, L, -1, 0, 7, 5.4f, e * 18, 18, 16, 5); slabs(m, L, -1, 0, 2.7f, 0.12f, ease(e * 5) * left, 11, 2);
    }
    /** One of the five strokes: a stream of its own element. */
    static void quintetStream(MagicMesh m, float t, float dur, float L, float p, int color) {
        float go = ease(t / (0.42f * dur)), gone = smooth((t - 0.55f * dur) / (0.45f * dur)), head = L * go, tail = L * gone, e = clamp((t - 0.40f * dur) / (0.60f * dur)); int kind = color == 0xFF5A3A ? FIRE : color == 0x4AA8FF ? WATER : color == 0x7CF0B0 ? WIND : color == 0xB0864A ? 4 : 5, n = m.some(16, 8);
        if (head - tail > 0.15f) {
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), at = mix(tail, head, f), a = at * 1.25f - t * 0.45f + kind, o = 0.42f * p * sin(PI * clamp(at / L)); X[i] = at; Y[i] = cos(a) * o + 0.7f * sin(PI * clamp(at / L)); Z[i] = sin(a) * o; W[i] = 0.38f * p * (0.45f + 0.55f * f); }
            if (kind < 4) { stream(m, kind, n, t, 1); if (kind == FIRE) for (int i = 0; i < n; i += 2) m.sprite(LICK, true, X[i], Y[i] + 0.25f, Z[i], 0.45f * p, i + t * 0.2f, 0xD0FF9A2A); }
            else if (kind == 4) for (int i = 0; i < n; i++) { PaintFigure.rest(); PaintFigure.bend(i % 3, t * 0.3f + i, i, t * 0.2f); chunk(m, i % 3 == 2 ? 1 : i % 3, X[i], Y[i], Z[i], 0.052f * p * (0.8f + 0.7f * rnd(i, 3))); m.sprite(SMOKE, false, X[i], Y[i], Z[i], 0.45f * p, i, 0x60B79A78); }
            else for (int s = 0; s < 5; s++) { float a = s * 2.4f + (int) (t / 2), y = s == 0 ? 0 : sin(a) * 0.9f * p, z = s == 0 ? 0 : cos(a) * 0.9f * p; bolt(m, tail, 0.2f, 0, mix(tail, head, s < 3 ? 1 : 0.55f + 0.1f * s), s < 3 ? 0 : y * 1.7f, s < 3 ? 0 : z * 1.7f, (s == 0 ? 1.5f : 2.6f) * p, (s == 0 ? 0.17f : 0.06f) * p, (int) (t / 2) * 5 + s, 1, 0xFFFFB81A, 0xFFFFFFF0); }
        }
        if (e <= 0) return; int low = kind == FIRE ? 0xFFB02A08 : kind == WATER ? 0xFF1450A4 : kind == WIND ? 0xFF8E95AA : kind == 4 ? 0xFF573319 : 0xFFF0B020, high = kind == FIRE ? 0xFFFFC02E : kind == WATER ? 0xFF8ADCF8 : kind == WIND ? 0xFFF7F9FC : kind == 4 ? 0xFFC79460 : 0xFFFFFBD0;
        spatter(m, L, 0, 0, 2.2f * p, e, 16, kind, low, high); m.wave(L, 0, 0, -1, 0.2f, 0, 1.9f * p, e, high);
    }
}
