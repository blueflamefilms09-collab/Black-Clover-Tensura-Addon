package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Transmutation Magic: white light with a blue rim swells in both hands and runs over a thing like poured water; behind its edge the thing is something else: gel is moss with blossoms, earth is iron, a small person is a giant. */
final class TransmutationAnime extends MagicArt {
    private static final int SPIKES = 0, CONVERT = 1, FLOWER = 5, GUISE = 8, REVERSAL = 17;                       // their places in TransmutationSpells
    static final int WHITE = 0xFFFFFFFF, LIGHT = 0xFFF2FCFF, RIM = 0xFF6FD2FF, DEEP = 0xFF3C9CF0, DUST = 0xFFB9A184, STEAM = 0xFFDCEEF6, MANA = 0xFF9CF4E0;
    static final float TAU = 6.2832f, PI = 3.1416f, HALF = 1.5708f, U = 1 / 512f;
    static final int KIT = picture("magic_kit_transmutation_anime"), MOSS = 0, GEL = 64, IRON = 128, ROW = 320;
    static float G = -1.5f;
    private static final HouseFigure BIG = new HouseFigure("tm_guise", KIT);
    @Override String[] pages() { return new String[0]; }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) { G = -1.5f; switch (spell) { case CONVERT -> convert(m, t, dur); case FLOWER -> flowerCast(m, t); case SPIKES -> spikes(m, t, dur, len); default -> { return false; } } return true; }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) { G = 0.03f; if (spell == REVERSAL) reversal(m, t, dur, r); else if (spell == FLOWER) flowering(m, t, dur, r); else return false; return true; }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) { G = spell == GUISE ? -0.97f : -1.5f; switch (spell) { case CONVERT -> turned(m, t, dur, p); case GUISE -> guise(m, t, dur); default -> { return false; } } return true; }

    // ------------------------------------------------------------------ the light and what it leaves behind
    private static final float[] SEE = new float[10], Q = new float[20]; private static final int[] C = new int[4];
    /** A ball of dense light, white inside, blue outside, with short soft rays like fur. */
    private static void orb(MagicMesh m, float x, float y, float z, float r, float t, float k, int salt) {
        if (k < 0.02f || r < 0.01f) return; m.sprite(SOFT, true, x, y, z, r * 2.6f, 0, alpha(DEEP, 0.55f * k)); m.facing(x, y, z, SEE); int n = m.some(16, 9);
        for (int i = 0; i < n; i++) { float a = TAU * (i + 0.4f * rnd(i, salt)) / n + 0.04f * t, l = r * (1.15f + 0.55f * rnd(i + (int) (t * 0.8f), salt + 1)); ray(m, x, y, z, a, r * 0.35f, l, r * 0.17f, RIM, k); }
        m.sprite(SOFT, true, x, y, z, r * 1.45f, 0, alpha(LIGHT, k)); m.sprite(SOFT, true, x, y, z, r * 0.95f, 0, alpha(WHITE, k)); m.light(x, y, z, r * 5, RIM, 0.8f * k);
    }
    /** One soft ray away from a middle, in the plane that faces you (call {@code m.facing} first). */
    private static void ray(MagicMesh m, float x, float y, float z, float a, float from, float to, float w, int c, float k) { float u = cos(a), v = sin(a), ux = SEE[3] * u + SEE[6] * v, uy = SEE[7] * v, uz = SEE[5] * u + SEE[8] * v, h = mix(from, to, 0.45f); m.point(x + ux * from, y + uy * from, z + uz * from, w * 0.5f, alpha(c, 0)); m.point(x + ux * h, y + uy * h, z + uz * h, w, alpha(c, k)); m.point(x + ux * to, y + uy * to, z + uz * to, 0, alpha(c, 0.1f * k)); m.ribbon(SOFT, true, 0, 0.5f); }
    private static void tile(MagicMesh m, float ux, float uy, float n, float x, float y, float z, float ax, float ay, float az, float bx, float by, float bz, int c) { // middle, half axes; the picture's top is +b
        for (int k = 0; k < 4; k++) { float s = k == 0 || k == 3 ? -1 : 1, v = k < 2 ? -1 : 1; Q[k * 5] = x + ax * s + bx * v; Q[k * 5 + 1] = y + ay * s + by * v; Q[k * 5 + 2] = z + az * s + bz * v; Q[k * 5 + 3] = (ux + (s < 0 ? 0.02f : n - 0.02f)) * U; Q[k * 5 + 4] = (uy + (v < 0 ? n - 0.02f : 0.02f)) * U; C[k] = c; } m.face(KIT, false, Q, C);
    }
    /** A blossom of half size {@code h} that looks along n (it need not be of length one). */
    private static void bloom(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float h, float spin, int tone) {
        if (h < 0.01f) return; float l = 1 / Math.max(1e-3f, (float) Math.sqrt(nx * nx + ny * ny + nz * nz)); nx *= l; ny *= l; nz *= l; float ax = nz, az = -nx, q = (float) Math.sqrt(ax * ax + az * az); if (q < 0.05f) { ax = 1; az = 0; q = 1; } ax /= q; az /= q; float bx = ny * az, by = nz * ax - nx * az, bz = -ny * ax, c = cos(spin) * h, s = sin(spin) * h;
        tile(m, 224, ROW, 32, x + nx * 0.03f, y + ny * 0.03f, z + nz * 0.03f, ax * c + bx * s, by * s, az * c + bz * s, bx * c - ax * s, by * c, bz * c - az * s, tone);
    }
    private static void petal(MagicMesh m, float x, float y, float z, float h, float a, float b, float k) { if (h * k < 0.01f) return; h *= k; float c = cos(a), s = sin(a), d = cos(b), e = sin(b); tile(m, 256, ROW, 16, x, y, z, c * h, 0, s * h, -s * e * h, d * h, c * e * h, WHITE); }
    /** Petals let go at one place: thrown out, then they rock down to the ground and lie. */
    private static void petals(MagicMesh m, float x, float y, float z, float e, float life, int many, float far, float up, float size, int salt) {
        if (e < 0 || e > life) return; for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float a = TAU * (i + rnd(i, salt)) / k, v = far * (0.35f + 0.65f * rnd(i, salt + 1)) * ease(e / 9), h = y + up * (0.3f + 0.7f * rnd(i, salt + 2)) * ease(e / 6) - 0.0045f * e * e * (0.6f + 0.8f * rnd(i, salt + 3)); boolean lies = h < G + 0.05f; petal(m, x + cos(a) * v + (lies ? 0 : 0.12f * sin(e * 0.35f + i)), Math.max(G + 0.04f, h), z + sin(a) * v, size * (0.7f + 0.6f * rnd(i, salt + 4)), a + (lies ? 0 : e * 0.2f), lies ? HALF : 0.9f * sin(e * 0.3f + i * 2), 1 - smooth((e - life + 5) / 5)); }
    }
    private static void puff(MagicMesh m, float x, float y, float z, float half, int i, int c, float k) { m.sprite(SMOKE, false, x, y, z, half, i * 1.7f, alpha(c, k)); }
    private static int shade(float v) { int c = Math.round(255 * clamp(v)); return 0xFF000000 | c << 16 | c << 8 | c; }

    // ------------------------------------------------------------------ a limb: a bent body, dark gel ahead of the light, long moss behind it
    private static final float[] TX = new float[3], TY = new float[3], TZ = new float[3], TR = new float[3]; private static boolean twig; private static final int N = 13; private static final float[] LX = new float[N], LY = new float[N], LZ = new float[N], LR = new float[N];
    /** Its path is in LX.. LR (foot first); it bends in the plane whose level normal is sx, sz. {@code done} 0..1: how far the light has run up it. */
    private static void limb(MagicMesh m, float sx, float sz, float done, float lump, float t, int salt) {
        int A = twig ? 5 : m.some(8, 6); float cut = done * (N - 1);
        for (int part = 0; part < 2; part++) {
            float lo = part == 0 ? 0 : cut, hi = part == 0 ? cut : N - 1; if (hi - lo < 0.02f) continue; int rings = Math.max(2, Math.round((hi - lo) * (twig ? 0.4f : 1)) + 1), u = part == 0 ? MOSS : GEL;
            for (int i = 0; i < rings; i++) {
                float f = mix(lo, hi, i / (rings - 1f)); int a = Math.min(N - 2, (int) f); float q = f - a, x = mix(LX[a], LX[a + 1], q), y = mix(LY[a], LY[a + 1], q), z = mix(LZ[a], LZ[a + 1], q), r = mix(LR[a], LR[a + 1], q), dx = LX[a + 1] - LX[a], dy = LY[a + 1] - LY[a], dz = LZ[a + 1] - LZ[a], l = 1 / Math.max(1e-3f, (float) Math.sqrt(dx * dx + dy * dy + dz * dz)); dx *= l; dy *= l; dz *= l; float bx = dy * sz, by = dz * sx - dx * sz, bz = -dy * sx;
                for (int j = 0; j <= A; j++) { float w = TAU * (j % A) / A, c = cos(w), s = sin(w), R = r * (1 + lump * (rnd(j % A + 13 * Math.round(f), salt) - 0.5f)), up = s * by, v = 0.62f + 0.38f * up; m.node(x + (sx * c + bx * s) * R, y + by * s * R, z + (sz * c + bz * s) * R, (u + 1 + 62 * j / (float) A) * U, (ROW + 1 + 62 * (f * 0.17f % 1f < 0 ? 0 : Math.min(1, f / (N - 1)))) * U, part == 0 ? shade(v) : shade(0.75f + 0.25f * up)); }
            }
            m.net(KIT, false, A + 1);
        }
        if (done > 0.01f && done < 0.99f) { int a = Math.min(N - 2, (int) cut); float q = cut - a, x = mix(LX[a], LX[a + 1], q), y = mix(LY[a], LY[a + 1], q), z = mix(LZ[a], LZ[a + 1], q), r = mix(LR[a], LR[a + 1], q); m.sprite(SOFT, true, x, y, z, r * 3.2f, 0, alpha(RIM, 0.9f)); m.sprite(SOFT, true, x, y, z, r * 2.0f, 0, WHITE); }
    }
    /** Blossoms on a limb behind the light. */
    private static void dress(MagicMesh m, float sx, float sz, float done, float grow, float size, int many, float gone, int salt) {
        for (int i = 0, n = m.some(many, many / 2); i < n; i++) { float f = 0.12f + 0.88f * (i + rnd(i, salt)) / n, k = clamp((done - f) * 5) * grow * (1 - smooth(gone * 1.8f - 0.8f * rnd(i, salt + 5))); if (k <= 0.02f) continue; float g = Math.min(N - 1.01f, f * (N - 1)); int a = (int) g; float q = g - a, w = TAU * rnd(i, salt + 1), dx = LX[a + 1] - LX[a], dy = LY[a + 1] - LY[a], dz = LZ[a + 1] - LZ[a], l = 1 / Math.max(1e-3f, (float) Math.sqrt(dx * dx + dy * dy + dz * dz)), bx = dy * l * sz, by = (dz * sx - dx * sz) * l, bz = -dy * l * sx, c = cos(w), s = sin(w), nx = sx * c + bx * s, ny = by * s, nz = sz * c + bz * s, r = mix(LR[a], LR[a + 1], q); float o = k < 1 ? k * (1.3f - 0.3f * k) : 1; bloom(m, mix(LX[a], LX[a + 1], q) + nx * r, mix(LY[a], LY[a + 1], q) + ny * r, mix(LZ[a], LZ[a + 1], q) + nz * r, nx, ny + 0.35f, nz, size * (0.6f + 0.8f * rnd(i, salt + 3)) * o, i, WHITE); }
    }

    // ------------------------------------------------------------------ Magic Convert
    private static void convert(MagicMesh m, float t, float dur) {
        float up = smooth(t / 5), push = ease((t - 5) / 5), left = 1 - smooth((t - dur + 6) / 6), W = 3.0f;
        for (int s = -1; s <= 1; s += 2) { float x = mix(0.9f, 1.15f, push), y = -0.42f, z = s * 0.62f; orb(m, x, y, z, 0.24f * up * (1 - 0.35f * push) * left, t, left, s + 5); if (push > 0) { float k = push * left; for (int q = 0; q < 2; q++) { for (int i = 0; i <= 8; i++) { float f = i / 8f; m.point(mix(x, W, f), y + 0.42f * f * f + 0.10f * sin(f * 5 - t * 0.7f + s), z * (1 - f * 0.55f) + 0.07f * cos(f * 6 - t * 0.6f), (q == 0 ? 0.20f : 0.08f) * (0.5f + 1.1f * f), alpha(q == 0 ? RIM : LIGHT, k * (1 - 0.55f * f))); } m.ribbon(SOFT, true, 0, 0.5f); } } }
        // the light stands in front of the hands: a shallow bowl, thin in the middle, thick and combed out like fur at its rim
        float R = 2.15f * push, k = push * left; if (R < 0.05f) return; int A = m.some(28, 16);
        for (int i = 0; i < 6; i++) { float f = 0.30f + 0.70f * i / 5f; for (int j = 0; j <= A; j++) { float a = TAU * (j % A) / A, r = R * f * (1 + 0.05f * sin(a * 5 + t * 0.35f) + 0.03f * sin(a * 9 - t * 0.5f)); m.node(W + 0.10f - 0.60f * f * f, sin(a) * r, cos(a) * r, 0.5f, 0.02f + 0.48f * (f - 0.3f) / 0.7f, alpha(i < 5 ? RIM : LIGHT, k * (i == 5 ? 0.95f : 0.10f + 0.55f * f * f * f))); } } m.net(SOFT, true, A + 1);
        for (int i = 0, n = m.some(54, 28); i < n; i++) { float a = TAU * (i + 0.5f * rnd(i, 3)) / n + 0.012f * t, g = frac(t / 9f + rnd(i, 4)), l = 0.75f + 0.65f * rnd(i, 5), r0 = R * (0.74f + 0.22f * g), r1 = r0 + l * R * 0.42f, x0 = W - 0.45f, c = cos(a), s = sin(a), w = 0.075f + 0.05f * rnd(i, 6); int q = i % 3 == 0 ? LIGHT : RIM; float b = k * sin(PI * g); m.point(x0, s * r0, c * r0, w * 0.4f, alpha(q, 0)); m.point(x0 - 0.10f, s * mix(r0, r1, .4f), c * mix(r0, r1, .4f), w, alpha(q, b)); m.point(x0 - 0.30f, s * r1, c * r1, 0, alpha(q, 0)); m.ribbon(SOFT, true, 0, 0.5f); }
        for (int i = 0, n = m.some(14, 8); i < n; i++) { float g = frac(t / 22 + rnd(i, 14)), a = TAU * i / n + 0.5f * g; if (t < 9) continue; float r = R * (0.9f + 0.35f * g), y = sin(a) * r - 0.8f * g * g; if (y < G + 0.1f) continue; petal(m, W - 0.5f - 0.5f * g, y, cos(a) * r, 0.11f, a + t * 0.15f, t * 0.2f + i, sin(PI * g) * left); }
        // the ground under it is already meadow
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float f = rnd(i, 21), z = (rnd(i, 22) - 0.5f) * 4.4f, x = W - 0.2f + (rnd(i, 23) - 0.4f) * 1.1f, g = ease((t - 9 - 6 * f) / 5) * left; if (g > 0) { tuft(m, x, z, 0.22f * g, i); bloom(m, x + 0.06f, G + 0.24f * g, z, -0.5f, 1, 0.3f * (f - 0.5f), 0.15f * g, i, WHITE); } }
    }
    private static void tuft(MagicMesh m, float x, float z, float h, int i) { if (h < 0.02f) return; for (int q = 0; q < 2; q++) { float a = i * 1.3f + q * HALF, c = cos(a) * h * 1.1f, s = sin(a) * h * 1.1f; tile(m, 192, ROW, 32, x, G + h * 0.72f, z, c, 0, s, 0, -h, 0, WHITE); } }
    /** What the light has touched: a lump of dark gel; the light runs up it, and it is a hill of moss full of blossoms that sinks to the ground and lets its petals go. */
    private static void turned(MagicMesh m, float t, float dur, float p) {
        float S = 0.64f * (0.6f + 0.4f * smooth(t / 3) + 0.22f * pulse(t, 5, 2.5f, 6)), fall = clamp((t - 7) / 6), left = 1 - smooth((t - dur + 9) / 8), done = smooth((t - 0.5f) / 5.5f), y = mix(0.35f, G + S * 0.62f, fall * fall) + 0.18f * sin(PI * clamp((t - 13) / 4)) * (t > 13 ? 1 : 0), sq = 1 + 0.18f * pulse(t, 13, 0.5f, 5);
        if (t < 9) { m.facing(0, y, 0, SEE); float k = smooth(t / 1.2f) * (1 - smooth((t - 3) / 6)); for (int i = 0, n = m.some(26, 14); i < n; i++) { float a = TAU * (i + rnd(i, 1)) / n; ray(m, 0, y, 0, a, S * 0.7f, S * (2.0f + 1.8f * rnd(i, 2)) * ease((t + 2) / 6), 0.16f, i % 3 == 0 ? DEEP : LIGHT, k); } m.sprite(SOFT, true, 0, y, 0, S * 3.2f, 0, alpha(RIM, 0.7f * k)); m.sprite(SOFT, true, 0, y, 0, S * 2.2f, 0, alpha(WHITE, 0.8f * k)); m.light(0, y, 0, 5, RIM, k); }
        float K = S * (0.15f + 0.85f * left); if (left > 0.02f) {
            for (int i = 0; i < N; i++) { float f = i / (N - 1f), a = PI * f; LX[i] = 0; LY[i] = y - cos(a) * K * (f < 0.5f ? 0.62f : 1.42f) / sq; LZ[i] = 0; LR[i] = K * sq * (0.03f + 0.97f * (float) Math.pow(sin(a), 0.88f)) * (f < 0.5f ? 1.14f : 1) * (1 + 0.07f * sin(f * 17)); } limb(m, 0, 1, done, 0.26f, t, 31); dress(m, 0, 1, done, 1, 0.17f, 22, 1 - left, 33);
            for (int j = 0; j < 5; j++) { float a = TAU * j / 5 + 0.9f + 0.7f * rnd(j, 46), c = cos(a), s = sin(a), h = y + K * (-0.20f + 0.75f * rnd(j, 47)); for (int i = 0; i < N; i++) { float f = i / (N - 1f); float far = 0.6f + (0.70f + 0.25f * rnd(j, 45)) * sin(HALF * f); LX[i] = c * K * far; LZ[i] = s * K * far; LY[i] = h + K * ((j % 2 == 0 ? 0.34f : -0.16f) * f * f + 0.10f * sin(PI * f) + 0.06f * sin(t * 0.3f + j + f * 3)); LR[i] = K * (0.27f * (float) Math.sqrt(1 - 0.93f * f * f) * (1 - 0.35f * f)) * (1 + 0.16f * sin(f * 14 + j)); } limb(m, -s, c, clamp(done * 1.6f - 0.6f), 0.2f, t, 41 + j); dress(m, -s, c, clamp(done * 1.6f - 0.6f), 1, 0.12f, 6, 1 - left, 51 + j); }
            if (done > 0.6f) for (int i = 0; i < 9; i++) { float a = TAU * i / 9, h = 0.30f * K * smooth((t - 5) / 3); tile(m, 192, ROW, 32, cos(a) * K * 1.12f * sq, y - 0.12f * K, sin(a) * K * 1.12f * sq, -sin(a) * K * 0.42f, 0, cos(a) * K * 0.42f, cos(a) * -0.06f, h, sin(a) * -0.06f, shade(0.85f)); }
        }
        petals(m, 0, y, 0, t - 4, dur - 4, 16, 1.9f, 0.9f, 0.10f, 61); petals(m, 0, G + 0.5f, 0, t - dur + 9, 14, 22, 1.3f, 0.9f, 0.10f, 71);
        if (t > 13) for (int i = 0; i < 8; i++) { float e = t - 13, q = e / 10; if (q < 1) puff(m, cos(i * 0.8f) * (0.5f + 0.9f * ease(q)), G + 0.2f, sin(i * 0.8f) * (0.5f + 0.9f * ease(q)), 0.25f + 0.25f * q, i, STEAM, 0.6f * (1 - q)); }
        for (int i = 0; i < 9; i++) { float e = (t - 8 - i * 1.6f) / 15; if (e > 0 && e < 1) { float a = i * 2.4f + e * 3; mote(m, cos(a) * (0.7f - 0.3f * e), y + 0.3f + 2.0f * e, sin(a) * (0.7f - 0.3f * e), 0.13f, sin(PI * e)); } }
    }
    private static void mote(MagicMesh m, float x, float y, float z, float h, float k) { m.sprite(SOFT, true, x, y, z, h * 1.8f, 0, alpha(MANA, 0.7f * k)); m.sprite(SPARK, true, x, y, z, h, 0, alpha(WHITE, k)); }
    private static float pulse(float t, float at, float up, float down) { float e = t - at; return e < -up || e > down ? 0 : e < 0 ? smooth(1 + e / up) : 1 - smooth(e / down); }

    // ------------------------------------------------------------------ Flowering
    private static void flowerCast(MagicMesh m, float t) { float k = smooth(t / 5) * (1 - smooth((t - 14) / 6)), low = smooth((t - 5) / 4); for (int s = -1; s <= 1; s += 2) { float x = 0.85f, y = mix(-0.25f, -0.75f, low), z = s * 0.75f; orb(m, x, y, z, 0.27f * k, t, k, s + 9); if (low > 0) for (int q = 0; q < 2; q++) { for (int i = 0; i <= 6; i++) { float f = i / 6f; m.point(x + 2.4f * f * low, mix(y, G + 0.1f, ease(f * 1.4f)), z * (1 + 0.8f * f) + 0.06f * sin(f * 6 - t), (q == 0 ? 0.24f : 0.09f) * (1 - 0.5f * f), alpha(q == 0 ? RIM : LIGHT, k * (1 - f * 0.8f))); } m.ribbon(SOFT, true, 0, 0.5f); } } }
    /** The edge of the light where it runs over the ground, {@code W} blocks from the middle. */
    private static void edge(MagicMesh m, float t, float W, float k) {
        int A = m.some(34, 18); for (int i = 0; i < 4; i++) for (int j = 0; j <= A; j++) { float a = TAU * (j % A) / A, R = W * (1 + 0.05f * sin(a * 6 + t * 0.3f) + 0.03f * sin(a * 11)) + (i - 2) * 0.55f, h = i == 2 ? 0.55f + 0.18f * sin(a * 9 + t * 0.6f) : i == 3 ? 0.02f : i == 1 ? 0.12f : 0.03f; R = Math.max(0.1f, R); m.node(cos(a) * R, G + h, sin(a) * R, 0.5f, i / 3f, alpha(i == 2 ? WHITE : RIM, k * (i == 0 ? 0 : i == 1 ? 0.5f : i == 2 ? 1 : 0.6f))); } m.net(SOFT, true, A + 1);
            for (int i = 0, n = m.some(30, 16); i < n; i++) { float a = TAU * (i + 0.5f * rnd(i, 3)) / n, R = W + 0.2f, h = 0.5f + 0.8f * rnd(i + (int) (t * 0.7f), 4), c = cos(a), s = sin(a); m.point(c * (R - 0.5f), G + 0.05f, s * (R - 0.5f), 0.10f, alpha(RIM, 0)); m.point(c * R, G + h * 0.5f, s * R, 0.10f, alpha(i % 2 == 0 ? LIGHT : RIM, k)); m.point(c * (R + 0.35f), G + h, s * (R + 0.35f), 0, alpha(RIM, 0)); m.ribbon(SOFT, true, 0, 0.5f); }
    }
    private static void flowering(MagicMesh m, float t, float dur, float r) {
        float run = clamp((t - 9) / 13), W = r * 0.80f * (run * (1.35f - 0.35f * run)), gone = smooth((t - dur + 14) / 13), left = 1 - gone;
        // the light runs out over the ground
        if (run > 0 && run < 1) edge(m, t, W, 1 - smooth((run - 0.7f) / 0.3f));
        // tendrils that reach for the caster: dark gel first, moss and blossoms once the light has run up them
        int many = 7; for (int j = 0; j < many; j++) {
            float a = TAU * (j + 0.5f + 0.35f * (rnd(j, 7) - 0.5f)) / many, D = r * (0.56f + 0.17f * rnd(j, 8)), c = cos(a), s = sin(a), up = ease((t - 0.5f * j) / 8) * (1 - 0.45f * gone * gone), at = 9 + 13 * 0.62f * D / (r * 0.8f), done = clamp((t - at) / 8), H = (3.0f + 1.5f * rnd(j, 9)) * up, hook = 2.3f * (1 - 0.35f * done); if (up <= 0.01f) continue;
            for (int i = 0; i < N; i++) { float f = i / (N - 1f), sway = 0.10f * f * sin(t * (done > 0.9f ? 0.10f : 0.35f) + j * 2 + f * 3), in = hook * f * f * (0.4f + 0.6f * f) * up - 0.5f * sin(PI * f) + sway; float roll = clamp((f - 0.55f) / 0.45f) * 4.4f, rr = 0.62f * up * (1 - 0.45f * clamp((f - 0.55f) / 0.45f)), bf = Math.min(f, 0.55f) / 0.55f, X0 = -0.45f * sin(PI * bf) + hook * 0.42f * bf * bf + sway, Y0 = H * sin(HALF * (0.12f + 0.88f * bf)) * (0.35f + 0.65f * bf); in = X0 + rr * sin(roll) * 1.25f; LX[i] = c * (D - in); LZ[i] = s * (D - in); LY[i] = G - 0.15f + Y0 - rr * (1 - cos(roll)); LR[i] = (0.50f * (float) Math.pow(1 - f, 1.25f) + 0.045f) * (1 + 0.20f * sin(f * 21 + j * 2)) * (0.35f + 0.65f * up) * (1 - 0.6f * smooth(gone * 1.5f - 0.5f * f)); }
            if (gone > 0.92f) continue; limb(m, -s, c, done, 0.34f, t, 11 + j); dress(m, -s, c, done, 1, 0.23f, 20, gone, 21 + j);
            for (int q = 0; q < 3; q++) { TX[q] = LX[2 + q * 2]; TY[q] = LY[2 + q * 2]; TZ[q] = LZ[2 + q * 2]; TR[q] = LR[2 + q * 2]; }
            if (done > 0.2f) for (int i = 1; i < 9; i++) { float g = clamp((done * N - i) / 2) * left, h = 0.42f * g * (0.7f + 0.6f * rnd(i, j)); if (g > 0.05f) tile(m, 192, ROW, 32, LX[i] - c * LR[i] * 0.55f, LY[i] - h * 0.85f, LZ[i] - s * LR[i] * 0.55f, -s * LR[i] * 1.5f, 0, c * LR[i] * 1.5f, 0, h, 0, shade(0.8f)); }
            for (int q = 0; q < 3; q++) { float side = q % 2 == 0 ? 1 : -1, g = up * (1 - gone), l = (0.95f - 0.17f * q) * g; if (g < 0.1f) continue; float ax = -s * side * 0.9f - c * 0.45f, az = c * side * 0.9f - s * 0.45f; for (int i = 0; i < N; i++) { float f = i / (N - 1f); LX[i] = TX[q] + ax * l * f; LZ[i] = TZ[q] + az * l * f; LY[i] = TY[q] + l * (0.75f * f * f + 0.15f * f - 0.35f * smooth((f - 0.75f) * 4)); LR[i] = TR[q] * 0.55f * (1 - 0.85f * f); } float d2 = clamp((done - 0.16f - 0.2f * q) * 3), nl = 1 / (float) Math.sqrt(ax * ax + az * az); twig = true; limb(m, -az * nl, ax * nl, d2, 0.2f, t, 91 + q); twig = false; dress(m, -az * nl, ax * nl, d2, 1, 0.20f, 7, gone, 81 + j * 3 + q); }
            petals(m, c * (D - 1.4f), G + H * 0.95f, s * (D - 1.4f), t - at - 6, 30, 5, 1.3f, 0.5f, 0.13f, 31 + j);
            if (t < 14) for (int i = 0; i < 3; i++) { float q = clamp((t - 0.5f * j) / 10), b = i * 2.1f + j; if (q > 0 && q < 1) puff(m, c * D + cos(b) * (0.4f + 0.7f * q), G + 0.25f, s * D + sin(b) * (0.4f + 0.7f * q), 0.4f + 0.3f * q, i + j, DUST, 0.75f * (1 - q)); }
        }
        // the meadow behind the light
        for (int i = 0, n = m.some(70, 34); i < n; i++) { float a = i * 2.39996f, R = r * 0.78f * (float) Math.sqrt((i + 0.7f) / n), e = ease((t - 10 - 13 * 0.62f * R / (r * 0.8f)) / 5) * left; if (R < 1.1f || e <= 0) continue; float x = cos(a) * R, z = sin(a) * R; if (i % 2 == 0) tuft(m, x, z, 0.42f * e * (0.7f + 0.6f * rnd(i, 40)), i); bloom(m, x + 0.1f, G + 0.06f + 0.26f * e * rnd(i, 41), z, 0.6f * (rnd(i, 42) - 0.5f), 1, 0.6f * (rnd(i, 43) - 0.5f), 0.27f * e * (0.7f + 0.6f * rnd(i, 44)), i, WHITE); }
        for (int i = 0, n = m.some(26, 14); i < n; i++) { float q = frac(t / 34 + rnd(i, 50)), a = i * 2.4f, R = r * 0.68f * (0.25f + 0.75f * rnd(i, 51)); if (t < 22) continue; petal(m, cos(a) * R + 0.5f * sin(t * 0.12f + i), G + 4.2f * (1 - q), sin(a) * R + 0.4f * cos(t * 0.1f + i), 0.13f, t * 0.12f + i, 0.9f * sin(t * 0.25f + i), Math.min(1, 4 * sin(PI * q)) * left * smooth((t - 22) / 5)); }
        for (int i = 0; i < 12; i++) { float e = frac(t / 20 + i / 12f), a = i * 2.4f; if (t > 20) mote(m, cos(a) * (1.2f + 0.25f * i), G + 0.3f + 1.6f * e, sin(a) * (1.2f + 0.25f * i), 0.12f, sin(PI * e) * left); }
    }

    // ------------------------------------------------------------------ Transformation: Borrowed Form
    private static void guise(MagicMesh m, float t, float dur) {
        float out = smooth((t - dur + 11) / 9), wrap = smooth(t / 3) * (1 - smooth((t - 7) / 5)), size = 0.062f; boolean mine = Math.abs(m.eye(0)) < 0.9f && Math.abs(m.eye(2)) < 0.9f; if (!mine && m.eye(1) > 0 && Math.abs(m.eye(0)) + Math.abs(m.eye(2)) < 2) mine = true;
        // light swells from the hands round the body, and bursts
        if (!mine) for (int p = 0; p < 2; p++) { for (int i = 0; i <= 8; i++) { float f = i / 8f; m.ring(G + 3.3f * f * smooth(t / 5), (p == 0 ? 1.45f : 1.05f) * (float) Math.pow(sin(PI * mix(0.10f, 0.97f, f)), 0.6f) * smooth(t / 5 + 0.2f), alpha(p == 0 ? RIM : WHITE, wrap * (p == 0 ? 0.8f : 1))); } m.turned(SOFT, true, 0, 0, 0, 0, 1, 0, 12, 1, 1, 0, 0, 0, EVEN); }
        for (int s = -1; s <= 1; s += 2) if (t < 8) orb(m, 0.55f, 0.35f * smooth(t / 5), s * 0.55f, 0.25f * wrap, t, wrap, s + 3);
        if (t < 13) { m.facing(0, G + 1.6f, 0, SEE); float k = pulse(t, 7, 2, 6); if (!mine) for (int i = 0, n = m.some(24, 12); i < n; i++) ray(m, 0, G + 1.6f, 0, TAU * (i + rnd(i, 1)) / n, 1.1f, 2.4f + 1.9f * rnd(i, 2) * ease((t - 4) / 6), 0.20f, i % 3 == 0 ? DEEP : LIGHT, k); if (!mine) m.sprite(SOFT, true, 0, G + 1.7f, 0, 3.4f, 0, alpha(RIM, 0.6f * k)); m.light(0, G + 1.6f, 0, 6, RIM, k); }
        // the big one comes out of the light part by part, each part swelling past its size
        if (t > 4 && out < 1) {
            HouseFigure.rest(); for (int j = 0; j < 9; j++) { float e = (t - 4 - (j == 0 ? 0 : j == 1 ? 0.8f : j == 2 ? 2.6f : j < 5 ? 1.7f : 1.9f)) / 3.2f; HouseFigure.K[j] = e <= 0 ? 0.02f : Math.min(1, ease(e)) * (1 + 0.28f * pulse(e, 0.75f, 0.5f, 0.8f)); }
            float br = 0.03f * sin(t * 0.35f), look = 0.38f * sin(PI * clamp((t - 15) / 10) * 2) * (t > 15 ? 1 : 0), stomp = pulse(t, 13, 3, 3);
            HouseFigure.bend(1, 0.10f + br + 0.06f * stomp, 0, 0); HouseFigure.bend(2, 0.10f - br, look, 0); HouseFigure.bend(3, -0.12f - 0.25f * stomp, 0, 0.12f + 0.15f * stomp + br); HouseFigure.bend(4, -0.35f, 0, 0); HouseFigure.bend(6, -0.12f - 0.25f * stomp, 0, -0.12f - 0.15f * stomp - br); HouseFigure.bend(7, -0.35f, 0, 0);
            if (mine) { HouseFigure.K[0] = HouseFigure.K[1] = HouseFigure.K[2] = 0; size *= .6f; HouseFigure.bend(3, -1.0f + br, 0, 0.05f); HouseFigure.bend(6, -1.0f + br, 0, -0.05f); for (int j = 3; j < 9; j++) { HouseFigure.OY[j] = -17; HouseFigure.OZ[j] = 4; } HouseFigure.bend(4, -0.55f, 0, 0); HouseFigure.bend(7, -0.55f, 0, 0); }
            for (int j = 0; j < 9; j++) { float g = clamp(out * 2.2f - 0.12f * (j == 2 ? 0 : j == 1 ? 1 : j < 5 ? 2 : 4)); HouseFigure.K[j] *= g > 0.7f ? 0 : 1 - g; HouseFigure.OY[j] += 7 * g; }
            BIG.draw(m, 0, G, 0, size, HALF, 0, 0, G, blend(WHITE, 0xFFBFE8FF, pulse(t, 5, 2, 5))); if (!mine && t > 9 && out < 0.2f) for (int s = -1; s <= 1; s += 2) m.sprite(SOFT, true, 0.72f, G + 2.78f, s * 0.21f - 0.4f * look, 0.16f, 0, alpha(LIGHT, 0.8f));
        }
        for (int i = 0; i < 12; i++) { float e = t - 13, q = e / 11, a = TAU * i / 12; if (e > 0 && q < 1) puff(m, cos(a) * (0.9f + 1.3f * ease(q)), G + 0.25f + 0.25f * q, sin(a) * (0.9f + 1.3f * ease(q)), 0.35f + 0.35f * q, i, DUST, 0.7f * (1 - q)); }
        // it was only light and mist: it drifts apart, and nobody stands there any more
        if (out > 0) for (int i = 0, n = m.some(24, 12); i < n; i++) { float q = clamp(out * 1.25f - 0.25f * rnd(i, 60)), a = i * 2.4f, h = G + 0.2f + 2.9f * rnd(i, 61); if (q <= 0 || q >= 1) continue; float R = (0.5f + 0.4f * rnd(i, 62)) * (mine ? 1.8f : 1) + 1.1f * q; puff(m, cos(a) * R, h + 0.5f * q, sin(a) * R, 0.45f + 0.5f * q, i, STEAM, 0.85f * sin(PI * Math.min(1, q + 0.15f))); if (i % 2 == 0) mote(m, cos(a) * R * 1.1f, h + 0.9f * q, sin(a) * R * 1.1f, 0.12f, sin(PI * q)); }
    }

    // ------------------------------------------------------------------ Alchemical Reversal (the Ultimate, our own, in the same language)
    private static final float BLOW = 180, TURN = 212;
    private static final int[] RINGS = {5, 8, 11}; private static final float[] FAR = {0.32f, 0.59f, 0.86f};
    /** The light runs out over the field and leaves iron behind it; tips of iron wait in the ground, columns of gel rise round the edge. Three blows drive the thorns up, ring by ring; then the light runs back and all of it is moss and blossom. */
    private static void reversal(MagicMesh m, float t, float dur, float r) {
        float k = r / 16, gone = smooth((t - dur + 16) / 15), left = 1 - gone, out = clamp((t - 14) / 60), W = r * out * (1.3f - 0.3f * out), back = clamp((t - TURN) / 22), B = r * (1 - ease(back) * 0.999f), iron = back <= 0 ? W : B, last = 0;
        for (int i = 0; i < 3; i++) last = Math.max(last, pulse(t, BLOW + 10 * i, 1.5f, 8));
        // the light swells in the middle, then runs
        float well = smooth(t / 12) * (1 - smooth((t - 16) / 10)); for (int s = -1; s <= 1; s += 2) orb(m, 1.0f, mix(1.1f, 0.35f, smooth((t - 8) / 6)), s * 0.75f, 0.27f * well, t, well, s + 9);
        if (out > 0 && out < 1) edge(m, t, W, 1 - smooth((out - 0.85f) / 0.15f)); if (back > 0 && back < 1) edge(m, t, B, 1 - smooth((back - 0.85f) / 0.15f));
        // the field of iron: plates that shine again at every blow
        if (iron > 0.6f && back < 1) { int A = 32; for (int i = 0; i < 6; i++) for (int j = 0; j <= A; j++) { float a = TAU * (j % A) / A, f = i / 5f, R = iron * f * (1 + (i == 5 ? 0.05f * sin(a * 6 + 1) + 0.03f * sin(a * 11) : 0)), u = j % 4 < 3 ? j % 4 / 2f : 0.5f; m.node(cos(a) * R, G + (i == 5 ? 0.01f : 0.05f), sin(a) * R, (IRON + 2 + 60 * u) * U, (ROW + 9 + 46 * (i % 2)) * U, blend(shade(0.62f + 0.25f * rnd(i * 32 + j % A, 81)), LIGHT, 0.55f * last)); } m.net(KIT, false, A + 1); }
        // the thorns: only their tips stand out of the ground until their ring is called
        for (int g = 0, id = 0; g < 3; g++) { float hit = BLOW + 10 * g, R = r * FAR[g], due = 14 + 60 * (0.62f * FAR[g]) + 4; for (int i = 0; i < RINGS[g]; i++, id++) {
            float a = TAU * (i + 0.5f * (g % 2) + 0.3f * (rnd(id, 82) - 0.5f)) / RINGS[g], c = cos(a), s = sin(a), e = t - hit - 1.5f * rnd(id, 83), wait = 0.24f * ease((t - due - 6 * rnd(id, 84)) / 8), h = (2.7f + 1.3f * g + 0.9f * rnd(id, 85)) * k * (e < 0 ? wait : mix(wait, 1, ease(e / 2.6f)) * (1 + 0.14f * pulse(e, 2.2f, 1, 3))), here = back <= 0 ? 0 : smooth((R - B) / (0.16f * r)); h *= 1 - here;
            if (h > 0.05f) { spike(m, c * R, s * R, (0.42f + 0.13f * g) * k, h, c * 0.22f * h, s * 0.22f * h, id, Math.max(e < 0 ? 0 : 1 - smooth((e - 1.5f) / 6), here)); }
            if (e > 0 && e < 12 && i % 2 == 0) puff(m, c * (R + 0.5f + 0.06f * e), G + 0.3f * k + 0.03f * e, s * (R + 0.5f + 0.06f * e), (0.6f + 0.07f * e) * k, id, DUST, 0.7f * (1 - e / 12));
            if (here > 0 && left > 0) { bloom(m, c * R, G + 0.16f + 0.5f * k * here * left, s * R, 0.3f * c, 1, 0.3f * s, 0.62f * k * here * left, id, WHITE); }
        } float e = t - hit; if (e > 0 && e < 7) { m.wave(0, G + 0.2f, 0, 0, 1, 0, R * (0.7f + 0.5f * ease(e / 7)), e / 7, alpha(RIM, 1 - e / 7)); m.light(0, G + 1, 0, R + 2, RIM, 0.7f * (1 - e / 7)); } }
        // columns of dark gel round the edge that bend in over the field; the light that comes back turns them to moss
        for (int j = 0; j < 5; j++) { float a = TAU * (j + 0.35f) / 5, c = cos(a), s = sin(a), D = r * 0.97f, up = ease((t - 84 - 7 * j) / 34) * (1 - 0.3f * gone), H = (6.6f + 1.6f * rnd(j, 86)) * k * up, done = clamp((t - TURN - 1 - 1.2f * j) / 13); if (up < 0.03f || gone > 0.95f) continue;
            for (int i = 0; i < N; i++) { float f = i / (N - 1f), in = (4.6f * f * f + 0.10f * sin(t * 0.12f + j * 2 + f * 4) * f) * k * up + 0.5f * last * f * f; LX[i] = c * (D - in); LZ[i] = s * (D - in); LY[i] = G - 0.1f + H * sin(HALF * 1.12f * f) - 0.4f * last * f; LR[i] = (0.95f * (float) Math.pow(1 - 0.92f * f, 0.7) + 0.02f) * k * Math.min(1, up * 1.4f) * left; }
            limb(m, -s, c, done, 0.30f, t, 41 + j); dress(m, -s, c, done, 1, 0.42f * k, 12, gone, 51 + j); petals(m, c * (D - 3.5f * k), G + H * 0.9f, s * (D - 3.5f * k), t - TURN - 12, 34, 5, 2.4f * k, 0.6f, 0.17f, 61 + j);
            if (t > 84 + 7 * j && t < 98 + 7 * j) { float q = (t - 84 - 7 * j) / 14; for (int i = 0; i < 3; i++) puff(m, c * D + cos(i * 2.1f) * (0.6f + q), G + 0.4f, s * D + sin(i * 2.1f) * (0.6f + q), 0.6f + 0.5f * q, i + j, DUST, 0.7f * (1 - q)); } }
        // the meadow that is left
        if (back > 0) for (int i = 0, n = m.some(64, 30); i < n; i++) { float a = i * 2.39996f, R = r * 0.95f * (float) Math.sqrt((i + 0.7f) / n), e = ease((R - B) / (0.14f * r)) * left; if (R < 1.2f || e <= 0) continue; float x = cos(a) * R, z = sin(a) * R; if (i % 2 == 0) tuft(m, x, z, 0.62f * e * (0.7f + 0.6f * rnd(i, 40)), i); bloom(m, x + 0.1f, G + 0.06f + 0.35f * e * rnd(i, 41), z, 0.6f * (rnd(i, 42) - 0.5f), 1, 0.6f * (rnd(i, 43) - 0.5f), 0.42f * e * (0.7f + 0.6f * rnd(i, 44)), i, WHITE); }
    }

    // ------------------------------------------------------------------ Iron Spikes (our own spell, in the same language: light runs, behind it the earth is iron)
    private static void spikes(MagicMesh m, float t, float dur, float len) {
        float L = Math.max(5, len), k = smooth(t / 3) * (1 - smooth((t - 10) / 5)), left = 1 - smooth((t - dur + 9) / 8), head = Math.min(L, 0.5f * t + 0.5f);
        for (int s = -1; s <= 1; s += 2) { float y = mix(-0.3f, -0.85f, smooth((t - 1) / 3)); orb(m, 0.85f, y, s * 0.5f, 0.23f * k, t, k, s + 9); if (t > 2) { for (int i = 0; i <= 5; i++) { float f = i / 5f; m.point(0.85f + 0.9f * f, mix(y, G + 0.05f, ease(f * 1.4f)), s * 0.5f * (1 - f * 0.6f), 0.17f, alpha(RIM, k)); } m.ribbon(SOFT, true, 0, 0.5f); } }
        // the strip of iron
        int S = 11; float far = Math.min(L + 0.6f, head); if (far > 1.2f) { for (int i = 0; i <= S; i++) { float x = mix(1.1f, far, i / (float) S), w = (0.75f + 0.45f * rnd(i, 3) + 0.05f * x) * (0.4f + 0.6f * left) * (i == 0 || i == S ? 0.35f : 1); for (int j = 0; j < 4; j++) m.node(x, G + (j == 0 || j == 3 ? 0.0f : 0.07f) - 0.12f * (1 - left), w * (j == 0 ? -1.15f : j == 1 ? -1 : j == 2 ? 1 : 1.15f), (IRON + 1 + 62 * (j == 0 ? 0 : j == 1 ? 0.06f : j == 2 ? 0.94f : 1)) * U, (ROW + 1 + 62 * i / (float) S) * U, WHITE); } m.net(KIT, false, 4); }
        if (t < 2 * L + 3 && t > 2.5f) { float f = 1 - smooth((t - 2 * L) / 3); m.sprite(SOFT, true, head, G + 0.3f, 0, 1.5f, 0, alpha(RIM, f)); m.sprite(SOFT, true, head, G + 0.25f, 0, 0.8f, 0, alpha(WHITE, f)); for (int s = -1; s <= 1; s += 2) { for (int i = 0; i <= 8; i++) { float q = i / 8f, x = Math.max(1.1f, head - 3.6f * q); m.point(x, G + 0.10f, s * (0.8f + 0.25f * sin(x * 2.1f)), 0.16f * (1 - q), alpha(i % 2 == 0 ? LIGHT : RIM, f * (1 - q))); } m.ribbon(SOFT, true, 0, 0.5f); } }
        int rows = Math.max(7, Math.round(L * 0.7f)); for (int i = 0; i < rows; i++) { float x = 1.9f + (L - 1.9f) * i / (rows - 1f), e = t - 2 * x + 1; if (e < 0) continue; float up = Math.min(1, ease(e / 2.6f)) * (1 + 0.14f * pulse(e, 2.2f, 1, 3)), down = smooth((t - dur + 9 + 0.4f * i) / 6);
            for (int j = 0; j < 4; j++) { float h = (j == 0 ? 1.75f + 0.55f * rnd(i, 7) + 0.05f * x : 0.75f + 0.6f * rnd(i * 4 + j, 8)) * up * (1 - down), w = j == 0 ? 0.36f : 0.20f, X = x + (j == 0 ? 0 : 0.55f * (rnd(i * 4 + j, 9) - 0.5f)), Z = j == 0 ? 0.35f * (rnd(i, 10) - 0.5f) : (j == 1 ? -1 : j == 2 ? 1 : 0.2f) * (0.45f + 0.3f * rnd(i * 4 + j, 11)), lx = 0.30f * h, lz = (j == 0 ? 0.12f : 0.45f) * h * (Z > 0 ? 1 : -1); if (h > 0.03f) spike(m, X, Z, w, h, lx, lz, i * 4 + j, 1 - smooth((e - 1.5f) / 6)); }
            float q = e / 12; if (q < 1) for (int j = 0; j < 4; j++) puff(m, x + 0.3f * cos(j * 1.6f), G + 0.2f + 0.3f * q, (j % 2 == 0 ? 1 : -1) * (0.5f + 0.9f * ease(q)), 0.28f + 0.35f * q, i + j, DUST, 0.75f * (1 - q)); if (e < 4) { m.sprite(SOFT, true, x, G + 0.7f, 0, 1.3f, 0, alpha(RIM, 0.8f * (1 - e / 4))); m.sprite(SPARK, true, x + 0.5f, G + 1.9f, 0, 0.7f * (1 - e / 4), e, WHITE); } }
    }
    /** A forged thorn: four sides with a ridge, a shoulder, a bright point; still white-hot with the light while {@code hot}. */
    private static void spike(MagicMesh m, float x, float z, float w, float h, float lx, float lz, int salt, float hot) {
        for (int i = 0; i < 5; i++) { float f = i == 0 ? 0 : i == 1 ? 0.16f : i == 2 ? 0.20f : i == 3 ? 0.62f : 1, r = w * (i == 0 ? 1.25f : i == 1 ? 1.15f : i == 2 ? 0.86f : i == 3 ? 0.50f : 0.0f); for (int j = 0; j <= 8; j++) { float a = TAU * (j % 8) / 8 + 0.4f * (salt % 3), R = r * (j % 2 == 0 ? 1 : 0.66f), v = 0.62f + 0.38f * cos(a - 2.2f); m.node(x + lx * f + cos(a) * R, G + h * f, z + lz * f + sin(a) * R, (IRON + 2 + 28 * (j % 2) + 32 * (salt % 2)) * U, (ROW + 2 + 27 * (1 - f)) * U, blend(shade(v + (i > 2 ? 0.1f : 0)), 0xFFD8F6FF, hot * 0.85f)); } } m.net(KIT, false, 9);
        if (hot > 0.02f) { m.point(x, G, z, w * 1.2f, alpha(RIM, 0.7f * hot)); m.point(x + lx * 0.6f, G + h * 0.6f, z + lz * 0.6f, w * 0.8f, alpha(RIM, 0.6f * hot)); m.point(x + lx, G + h * 1.05f, z + lz, 0, alpha(WHITE, hot)); m.ribbon(SOFT, true, 0, 0.5f); }
    }
}
