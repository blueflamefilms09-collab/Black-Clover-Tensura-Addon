package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The magic of the Thornbow Scout: what grows is firm (bramble, roots, roses, hedges and the thistle of {@link ThornbowModels}, stems that are drawn here along a line), what makes it grow is light in ice blue and leaf green.
 * Nothing is allocated while drawing. Render thread only.
 */
final class ThornbowMoves {
    private static final int WHITE = 0xFFFBFFF4, ICE = 0xFFA9D8FF, AZURE = 0xFF5A9BE8, LEAFY = 0xFF8FD860, GREEN = 0xFF4E9A3C, MOSS = 0xFF2C5A2A, GOLD = 0xFFFFD872, BERRY = 0xFFF23A48, WINE = 0xFFA01226, PURPLE = 0xFFB060F0, LILAC = 0xFFDDC2FF, SILVER = 0xFFD8E4F6, NIGHT = 0xFF0A1410, DRY = 0xFF9A7A58, SOIL = 0xFF5A4230;
    private static final int KIT = KIT_THORNBOW, SIGN = SIGN_THORNBOW, BARK = 0, SHOOT = 1, ROOT = 2;
    private static final float TAU = 6.2832f;
    /** Where the arrow lies when the bow is drawn at the level: X Y, and its point. The baked poses hold bow and hand there (effects/scout.py). */
    private static final float X = 0.453f, Y = 1.44f, TIP = 1.05f;

    private ThornbowMoves() {}

    static final java.util.Set<String> MOVES = java.util.Set.of("thornbow_briar_shot", "thornbow_three_wild_roses", "thornbow_snare_root", "thornbow_hedge_gap", "thornbow_thistledown", "thornbow_berry_poultice", "thornbow_bramble_volley");

    static boolean draw(String move, MagicMesh m, float t) {
        switch (move) {
            case "thornbow_bramble_volley" -> volley(m, t);
            case "thornbow_briar_shot" -> briar(m, t);
            case "thornbow_three_wild_roses" -> roses(m, t);
            case "thornbow_snare_root" -> snare(m, t);
            case "thornbow_hedge_gap" -> gap(m, t);
            case "thornbow_thistledown" -> thistle(m, t);
            case "thornbow_berry_poultice" -> poultice(m, t);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ what all of them are made of
    private static final int MOST = 65;
    private static final float[] VX = new float[MOST], VY = new float[MOST], VZ = new float[MOST], VR = new float[MOST], RING = new float[MOST * 7 * 6], A = new float[3], B = new float[3], N = new float[3], P = new float[3];
    private static int stem;

    private static void knot(float x, float y, float z, float r) { if (stem < MOST) { VX[stem] = x; VY[stem] = y; VZ[stem] = z; VR[stem++] = r; } }

    /** A firm stem through the knots given: {@code sides} round, the bark of the sheet along it, sides turned away left out. {@code to} 0..1 = how far it has turned to {@code tint}, {@code left} 1..0 = how much is not yet crumbled away. */
    private static void grow(MagicMesh m, int bark, int sides, float along, float to, int tint, float left) {
        int n = stem;
        stem = 0;
        if (n < 2 || left <= 0.01f) return;
        float ax = 0.31f, ay = 0.17f, az = 0.93f;
        for (int i = 0; i < n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1);
            float x = VX[b] - VX[a], y = VY[b] - VY[a], z = VZ[b] - VZ[a], l = 1 / Math.max(1e-5f, len(x, y, z));
            x *= l; y *= l; z *= l;
            float d = ax * x + ay * y + az * z;
            ax -= d * x; ay -= d * y; az -= d * z;
            l = len(ax, ay, az);
            if (l < 0.05f) { ax = y; ay = z; az = x; d = ax * x + ay * y + az * z; ax -= d * x; ay -= d * y; az -= d * z; l = len(ax, ay, az); }
            ax /= l; ay /= l; az /= l;
            float bx = y * az - z * ay, by = z * ax - x * az, bz = x * ay - y * ax;
            for (int k = 0; k <= sides; k++) {
                float g = TAU * k / sides, c = cos(g), s = sin(g), nx = ax * c + bx * s, ny = ay * c + by * s, nz = az * c + bz * s;
                int o = (i * (sides + 1) + k) * 6;
                RING[o] = VX[i] + nx * VR[i]; RING[o + 1] = VY[i] + ny * VR[i]; RING[o + 2] = VZ[i] + nz * VR[i]; RING[o + 3] = nx; RING[o + 4] = ny; RING[o + 5] = nz;
            }
        }
        float ex = m.eye(0), ey = m.eye(1), ez = m.eye(2), run = along;
        for (int i = 0; i + 1 < n; i++) {
            float next = run + len(VX[i + 1] - VX[i], VY[i + 1] - VY[i], VZ[i + 1] - VZ[i]) * 0.0625f;
            for (int k = 0; k < sides; k++) {
                int p = (i * (sides + 1) + k) * 6, q = p + (sides + 1) * 6;
                float nx = RING[p + 3] + RING[p + 9], ny = RING[p + 4] + RING[p + 10], nz = RING[p + 5] + RING[p + 11];
                if (nx * (ex - RING[p]) + ny * (ey - RING[p + 1]) + nz * (ez - RING[p + 2]) <= 0 && nx * (ex - RING[q]) + ny * (ey - RING[q + 1]) + nz * (ez - RING[q + 2]) <= 0) continue;
                corner(m, p, run, bark, k / (float) sides, to, tint, left); corner(m, p + 6, run, bark, (k + 1f) / sides, to, tint, left); corner(m, q, next, bark, k / (float) sides, to, tint, left); corner(m, q + 6, next, bark, (k + 1f) / sides, to, tint, left);
                m.net(KIT, false, 2);
            }
            run = next;
        }
    }
    private static void corner(MagicMesh m, int o, float u, int bark, float v, float to, int tint, float left) {
        float k = 0.80f + 0.18f * RING[o + 4] + 0.17f * (RING[o + 3] * 0.55f - RING[o + 5] * 0.83f);
        m.node(RING[o], RING[o + 1], RING[o + 2], u, (bark * 16 + 0.5f + 15 * v) / 256, shade(blend(0xFFFFFFFF, tint, to), k, left));
    }
    private static int shade(int c, float k, float left) { return (int) (250 * clamp(left)) << 24 | Math.min(255, (int) ((c >> 16 & 255) * k)) << 16 | Math.min(255, (int) ((c >> 8 & 255) * k)) << 8 | Math.min(255, (int) ((c & 255) * k)); }
    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }

    /** Two directions across a third, all of length 1: {@link #N} along it, {@link #A} level if it can be, {@link #B} = N x A. */
    private static void across(float x, float y, float z) {
        float l = len(x, y, z);
        N[0] = x / l; N[1] = y / l; N[2] = z / l;
        float ax = N[2], az = -N[0], h = len(ax, 0, az);
        if (h < 0.05f) { ax = 1; az = 0; h = 1; }
        A[0] = ax / h; A[1] = 0; A[2] = az / h;
        if (h == 1 && Math.abs(N[1]) > 0.99f) { float d = N[0]; A[0] = 1 - d * N[0]; A[1] = -d * N[1]; A[2] = -d * N[2]; h = len(A[0], A[1], A[2]); A[0] /= h; A[1] /= h; A[2] /= h; }
        B[0] = N[1] * A[2] - N[2] * A[1]; B[1] = N[2] * A[0] - N[0] * A[2]; B[2] = N[0] * A[1] - N[1] * A[0];
    }

    /** A model with its foot at a place, its y axis along a direction, turned by {@code turn} round it. */
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float dx, float dy, float dz, float turn, float scale, float from, float to, float hot, int light, float gone) {
        across(dx, dy, dz);
        float c = cos(turn), s = sin(turn);
        Props.thing(m, KIT, d, x, y, z, N[0], N[1], N[2], A[0] * c + B[0] * s, A[1] * c + B[1] * s, A[2] * c + B[2] * s, scale, from, to, 1, hot, light, gone);
    }
    /** An arrow of thorn: its point at a place, flying along a direction. */
    private static void arrow(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float turn, float length, float gone) { put(m, ThornbowModels.ARROW, x, y, z, -dx, -dy, -dz, turn, length / 2, -9, 99, 0, 0, gone); }

    /** A wild rose that looks along a direction: {@code open} 0 a bud .. 1 wide open, one petal after the other; {@code shed} 0..1 lets the petals fall, {@code gone} 0..1 burns them away. */
    private static void rose(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float size, float open, float turn, float shed, boolean great, float gone) {
        if (size < 0.02f || gone >= 1) return;
        across(nx, ny, nz);
        float ax = A[0], ay = A[1], az = A[2], bx = B[0], by = B[1], bz = B[2], ux = N[0], uy = N[1], uz = N[2];
        for (int i = 0; i < 5; i++) {
            float o = open * 1.6f - 0.15f * i, th = mix(0.10f, 1.30f, o < 0 ? 0 : o < 1 ? smooth(o) : 1) + (o > 0.7f && o < 1.5f ? 0.10f * sin((o - 0.7f) * 3.927f) : 0), g = turn + TAU * i / 5, c = cos(g), s = sin(g), rx = ax * c + bx * s, ry = ay * c + by * s, rz = az * c + bz * s, ct = cos(th), st = sin(th), off = 0.07f * size;
            float f = clamp(shed * 1.9f - 0.2f * i), drop = -1.9f * f * f, out = 0.55f * f, sway = 0.25f * f * sin(f * 9 + i * 2);
            float px = x + rx * (off + out) + sway * ax, py = y + ry * (off + out * 0.4f) + drop, pz = z + rz * (off + out) + sway * az;
            if (py < 0.03f) py = 0.03f;
            Props.thing(m, KIT, great ? ThornbowModels.PETAL : ThornbowModels.PETAL_SMALL, px, py, pz, ux * ct + rx * st, uy * ct + ry * st, uz * ct + rz * st, ax * s - bx * c, ay * s - by * c, az * s - bz * c, size * (0.55f + 0.45f * clamp(open * 3)), -9, 99, 1, 0.45f, WHITE, Math.max(gone, f * f));
        }
        if (open > 0.3f && shed < 0.9f) Props.thing(m, KIT, ThornbowModels.HEART, x + ux * 0.03f * size, y + uy * 0.03f * size, z + uz * 0.03f * size, ux, uy, uz, ax, ay, az, size * 0.62f * smooth((open - 0.3f) * 2.5f), -9, 99, 1, 0, 0, Math.max(gone, smooth(shed * 1.4f)));
    }

    /** Soft light round the point of the arrow while the bow is drawn, the string's blue light running into it, and small leaves of light that are drawn in. */
    private static void drawn(MagicMesh m, float t, float from, float shot, float x, float y, float z, float dy, float dz) {
        float on = smooth((t - from) / 4) * (1 - smooth((t - shot) / 1.5f));
        if (on <= 0) return;
        m.light(x, y, z, 0.55f * on, ICE, 0.75f * on); m.sprite(SPARK, true, x, y, z, 0.42f * on * (1 + 0.15f * sin(t * 2.3f)), 0.2f, alpha(WHITE, on));
        for (int i = 0; i < 7; i++) {
            float e = clamp((t - from - 0.6f * i) / Math.max(3, shot - from - 4));
            if (e <= 0 || e >= 1) continue;
            for (int q = 0; q <= 6; q++) { float g = clamp(e * 1.2f - q * 0.05f), r = 1.35f * (1 - g) * (1 - g), a = i * 2.4f + 4.4f * g, u = 0.9f * (1 - g) * (rnd(i, 1) - 0.3f), v = sin(a) * r; m.point(x + cos(a) * r, y + dz * v + dy * u, z - dy * v + dz * u, 0.055f * (1 - q / 7f), alpha(i % 2 == 0 ? LEAFY : ICE, sin(3.1416f * e) * (1 - q / 8f))); }
            m.ribbon(RIBBON, true, 0.7f, -t * 0.05f);
        }
    }
    /** A soft ring of light that runs outward over the ground, a wide breath and a thin line. */
    private static void swell(MagicMesh m, float x, float y, float z, float r, float age, int wide, int thin) {
        if (age <= 0 || age >= 1) return;
        for (int o = 0; o < 2; o++) {
            float d = r * ease(age), w = (o == 0 ? 0.24f * r * (0.3f + age) : 0.05f + 0.01f * r);
            for (int q = 0, n = m.some(28, 16); q <= n; q++) { float a = TAU * q / n, c = cos(a), g = sin(a); for (int k = 0; k <= 2; k++) { float e = Math.max(0, d + (k - 1.4f + (o == 0 ? 0 : 0.4f)) * w); m.node(x + c * e, y + 0.01f * o, z + g * e, 0.5f, 0.5f * k, alpha(o == 0 ? wide : thin, (1 - age) * (o == 0 ? 0.62f : 0.95f))); } }
            m.net(SOFT, true, 3);
        }
    }
    /** Dust of dry leaves and soil: soft, brown, it rises a little and is gone. */
    private static void dust(MagicMesh m, float x, float y, float z, float half, float age, int k, int argb) {
        if (age <= 0 || age >= 1) return;
        m.sprite(SMOKE, false, x + (rnd(k, 3) - 0.5f) * half * age, y + half * 0.5f * ease(age), z + (rnd(k, 4) - 0.5f) * half * age, half * (0.45f + 0.75f * ease(age)), k * 1.7f + age, alpha(argb, 0.62f * (1 - age) * smooth(age * 8)));
    }

    // ------------------------------------------------------------------ Bramble Volley
    private static final float VZ0 = 8, SKY = 7.6f, WIDE = 4.1f, SN = 0.955f, CN = -0.297f, FEET = 4.1f, SHOT = 14, HAIL = 23;
    private static final int RIBS = 7;

    /** The arrow goes up into the sky over the foes; the hedge rose of light it hits opens, thorn arrows hail out of it, and where seven of them stick a rib of bramble shoots up and lies over the others. Roses open on the cage; then it dries and falls to dust. */
    private static void volley(MagicMesh m, float t) {
        if (t >= 74) return;
        float wither = smooth((t - 55) / 13);
        sky(m, t);
        up(m, t);
        ground(m, t, wither);
        for (int k = 0; k < 15; k++) hail(m, t, k);
        rain(m, t);
        for (int k = 0; k < RIBS; k++) rib(m, t, k);
        m.hold(-1);
    }

    private static float foot(int k) { return TAU * k / RIBS + 0.35f; }
    private static float lands(int k) { return k < RIBS ? HAIL + 1 + 1.15f * (k * 3 % RIBS) : HAIL + 1.6f + 1.25f * (k - RIBS); }
    private static float tall(int k) { return 0.80f + 0.16f * (k * 3 % RIBS % 3); }

    /** The hedge-rose sigil: it writes itself while the bow is drawn, flares when the arrow goes in, and its five petals of light open wide for the hail. */
    private static void sky(MagicMesh m, float t) {
        float in = smooth((t - 1) / 12), pen = clamp((t - 1) / 14), flare = t < 17.6f ? 0 : 1 - smooth((t - 17.6f) / 11), out = clamp((t - 38) / 11), on = in * (1 - smooth((t - 38) / 9)), open = smooth((t - 17.6f) / 9);
        if (on <= 0) return;
        m.hold(VZ0);
        m.sign(SOFT, false, 0, SKY, VZ0, 0, SN, CN, WIDE * 1.45f * in, 0, alpha(NIGHT, 0.6f * on));                     // shade behind it, so it can be read by day too
        m.sign(SOFT, true, 0, SKY, VZ0, 0, SN, CN, WIDE * 1.25f * in, 0, alpha(GREEN, (0.34f + 0.4f * flare) * on));
        m.sigil(SIGN, 0, SKY, VZ0, 0, SN, CN, WIDE * (0.9f + 0.1f * in + 0.07f * open), t * 0.012f, 0.28f, pen, out, alpha(LEAFY, 0.92f), alpha(blend(ICE, WHITE, 0.4f), 0.95f));
        across(0, SN, CN);
        float ax = A[0], ay = A[1], az = A[2], bx = B[0], by = B[1], bz = B[2];
        if (open > 0) for (int i = 0; i < 5; i++) {                                                                   // the rose of light itself hangs down out of the figure and opens towards the ground
            float g = TAU * i / 5 + t * 0.012f, c = cos(g), s = sin(g), rx = ax * c + bx * s, ry = ay * c + by * s, rz = az * c + bz * s, th = mix(0.35f, 1.30f, open), l = 3.0f * (0.35f + 0.65f * open) * (1 + 0.25f * out);
            for (int q = 0; q <= 4; q++) for (int k = -1; k <= 1; k++) {
                hang(P, q / 4f, k, l, th, open, rx, ry, rz, ax * s - bx * c, ay * s - by * c, az * s - bz * c);
                m.node(P[0], P[1], P[2], (24 + 23 * k) / 256f, (95.5f - 11.75f * q) / 256, alpha(blend(LEAFY, AZURE, q / 3f), on * (0.36f + 0.10f * open)));
            }
            m.net(KIT, true, 3);
            for (int q = 0; q <= 16; q++) {                                                                             // and its rim, a thin bright line with a notch
                float e = q / 8f - 1, f = 1 - 0.95f * (float) Math.pow(Math.abs(e), 2.2) - 0.09f * Math.max(0, 1 - 4 * Math.abs(e)), w = (e < 0 ? -1 : 1) * sin(3.1416f * Math.min(1, Math.abs(e) * 1.05f + (e == 0 ? 0 : 0.02f))) * 0.86f;
                hang(P, f, w, l, th, open, rx, ry, rz, ax * s - bx * c, ay * s - by * c, az * s - bz * c); m.point(P[0], P[1], P[2], 0.05f, alpha(ICE, on * (0.35f + 0.6f * open)));
            }
            m.ribbon(RIBBON, true, 2, t * 0.03f + i);
        }
        float heart = on * (0.35f + 0.65f * Math.max(flare, smooth((t - 10) / 7) * 0.6f));
        m.light(0, SKY - 0.2f, VZ0, 1.2f * heart + 0.5f * flare * on, GOLD, 0.45f * heart); if (flare > 0) m.sprite(SPARK, true, 0, SKY - 0.3f, VZ0, 1.7f * flare * flare, 0.3f, alpha(ICE, 0.8f * flare));
        float fall = span(t, 18, 24, 33, 44);
        for (int i = 0; i < 4 && fall > 0; i++) {                                                                     // its light falls on the place
            float a = i * 1.571f + 0.5f, r = 2.3f;
            for (int q = 0; q <= 4; q++) { float f = q / 4f; m.point(cos(a) * r * (0.6f + 0.6f * f), SKY * (1 - f), VZ0 + sin(a) * r * (0.6f + 0.6f * f), 0.7f + 0.7f * f, alpha(blend(ICE, LEAFY, f), fall * 0.20f * (q == 0 || q == 4 ? 0 : 1))); }
            m.ribbon(SOFT, true, 0, 0.5f);
        }
        m.hold(-1);
    }

    /** A place on a petal of the rose of light: {@code f} 0..1 from its foot, {@code k} -1..1 across it. */
    private static void hang(float[] to, float f, float k, float l, float th, float open, float rx, float ry, float rz, float sx, float sy, float sz) {
        float d = l * f, e = th + 0.35f * f * f * open, w = 0.50f * l * k, down = -cos(e) * d - 0.05f - 0.10f * l * k * k * f, r = sin(e) * d;
        to[0] = rx * r - sx * w; to[1] = SKY + ry * r - sy * w + SN * down; to[2] = VZ0 + rz * r - sz * w + CN * down;
    }

    /** The one real arrow: a green and a blue thread wind up behind it. */
    private static void up(MagicMesh m, float t) {
        final float x = X, y = 1.73f, z = 0.35f, dy = 0.6157f, dz = 0.788f;
        drawn(m, t, 5, SHOT, x, y + dy * 0.62f, z + dz * 0.62f, dy, dz);
        if (t > 4 && t < SHOT + 6) m.sigil(SIGN, x, y + dy * 0.75f, z + dz * 0.75f, 0, dy, dz, 0.85f * (1 + 0.5f * smooth((t - SHOT) / 5)), t * 0.07f, 0.12f, clamp((t - 4) / 9), clamp((t - SHOT - 0.3f) / 5), alpha(ICE, 0.9f), alpha(LEAFY, 0.9f));
        float f = clamp((t - SHOT) / 3.6f), gone = smooth((t - SHOT - 3) / 9);
        if (f <= 0 || gone >= 1) return;
        for (int o = 0; o < 3; o++) {
            for (int q = 0; q <= 30; q++) {
                float g = mix(0.6f * gone, 1, q / 30f) * f, a = o * 3.1416f + g * 9 - t * 0.12f, w = o == 2 ? 0 : 0.30f * sin(3.1416f * Math.min(1, g / Math.max(0.05f, f) * 0.97f)) * (0.4f + 0.6f * gone + 0.5f * f);
                m.point(mix(x, 0, g) + cos(a) * w, mix(y, SKY, g) + dz * sin(a) * w, mix(z, VZ0, g) - dy * sin(a) * w, (o == 2 ? 0.07f : 0.13f) * (0.2f + 0.8f * q / 30f), alpha(o == 0 ? LEAFY : o == 1 ? AZURE : WHITE, (1 - gone) * smooth(q / 9f)));
            }
            m.ribbon(RIBBON, true, 3, -t * 0.1f);
        }
        if (f < 1) { float px = mix(x, 0, f), py = mix(y, SKY, f), pz = mix(z, VZ0, f), l = len(-x, SKY - y, VZ0 - z); arrow(m, px, py, pz, -x / l, (SKY - y) / l, (VZ0 - z) / l, 0, 1.3f, 0); m.light(px, py, pz, 0.9f, ICE, 0.9f); }
    }

    private static void ground(MagicMesh m, float t, float wither) {
        m.hold(VZ0);
        float on = smooth((t - 9) / 9) * (1 - smooth((t - 58) / 12));
        m.sign(SOFT, false, 0, 0.04f, VZ0, 0, 1, 0, 6.6f, 0, alpha(NIGHT, 0.62f * on));
        sign(m, 0, 0.07f, VZ0, 5.1f, -t * 0.008f, clamp((t - 9) / 13), clamp((t - 57) / 13), GREEN, 0);                                     // only its bramble ring and its letters
        if (t > HAIL + 1) swell(m, 0, 0.12f, VZ0, 5.4f, (t - HAIL - 1) / 13, LEAFY, ICE);
        float glow = span(t, 34, 44, 52, 62);
        m.light(0, 1.1f, VZ0, 2.6f, blend(LEAFY, GOLD, 0.5f), 0.34f * glow);
    }

    /** The thin arrows of light between the firm ones: they make the hail thick, run into the ground and leave nothing there. */
    private static void rain(MagicMesh m, float t) {
        m.hold(VZ0);
        for (int k = 0; k < 22; k++) {
            float u = t - (HAIL - 3.4f + 0.46f * k), f = u / 4.4f;
            if (f <= 0 || f >= 1.35f) continue;
            float a = k * 2.4f + 1, r = 3.9f * (float) Math.sqrt((k * 7 % 22 + 0.5f) / 22), x = cos(a) * r, z = sin(a) * r, head = Math.min(1, f * f), tail = Math.max(0, head - 0.42f * Math.min(1, 2 * f)), end = clamp((f - 1) / 0.35f);
            tail = mix(tail, 1, end);
            for (int q = 0; q <= 5; q++) { float g = mix(tail, head, q / 5f), s = mix(0.60f, 1, g); m.point(x * s, SKY * (1 - g) + 0.05f, VZ0 + z * s, 0.105f * sin(3.1416f * (0.03f + 0.93f * (float) Math.pow(q / 5f, 1.4))), alpha(k % 3 == 0 ? WHITE : k % 3 == 1 ? ICE : LEAFY, (1 - end) * smooth(q / 3f))); }
            m.ribbon(RIBBON, true, 0.8f, 0);
            if (end > 0) m.sprite(SPARK, true, x, 0.15f, VZ0 + z, 0.55f * (1 - end), k, alpha(ICE, 1 - end));
        }
        float hit = t < HAIL + 1 ? 0 : 1 - clamp((t - HAIL - 1) / 8);
        m.sign(SOFT, true, 0, 0.09f, VZ0, 0, 1, 0, 4.4f, 0, alpha(blend(LEAFY, ICE, 0.3f), 0.8f * hit));                                      // flat, or the ground would cut it in a straight line
        m.hold(-1);
    }

    /** One arrow of the hail: it slides out of the rose, falls, sticks and trembles. Those at the feet of the ribs are used up by them, the others dry with the cage. */
    private static void hail(MagicMesh m, float t, int k) {
        float land = lands(k), f = (t - land + 5.5f) / 5.5f, a = k < RIBS ? foot(k) : k * 2.4f, r = k < RIBS ? FEET : 0.8f + 2.1f * rnd(k, 5), gone = k < RIBS ? smooth((t - land - 5) / 4) : smooth((t - 50 - k * 0.6f) / 7);
        if (f <= 0 || gone >= 1) return;
        float tx = cos(a) * r, tz = VZ0 + sin(a) * r, sx = tx * 0.62f, sz = VZ0 + (tz - VZ0) * 0.62f + 0.4f, dx = tx - sx, dy = -SKY, dz = tz - sz, l = len(dx, dy, dz), e = clamp(f), at = e * e * l, u = t - land;
        dx /= l; dy /= l; dz /= l;
        float shake = u > 0 ? 0.10f * sin(u * 3.2f) * (1 - smooth(u / 7)) : 0, sink = u > 0 ? 0.35f : 0.35f * e;
        if (f < 1.7f) {                                                                                                // the light it falls in; it runs into the ground after it
            float tail = clamp((f - 1) / 0.7f);
            for (int o = 0; o < 2; o++) {
                for (int q = 0; q <= 5; q++) { float g = Math.max(0, at - (1 - q / 5f) * 4.2f * Math.min(1, f * 1.5f) * (1 - tail)); m.point(sx + dx * g, SKY + dy * g, sz + dz * g, (o == 0 ? 0.42f : 0.10f) * sin(3.0f * (0.02f + 0.95f * q / 5f * (0.6f + 0.4f * q / 5f))), alpha(o == 0 ? k % 2 == 0 ? LEAFY : AZURE : WHITE, (1 - tail) * (o == 0 ? 0.75f : 1) * q / 5f)); }
                m.ribbon(o == 0 ? SOFT : RIBBON, true, o == 0 ? 0 : 0.8f, o == 0 ? 0.5f : -t * 0.1f);
            }
        }
        across(dx, dy, dz);
        float ax = dx + A[0] * shake, az = dz + A[2] * shake, nl = len(ax, dy, az);
        put(m, ThornbowModels.ARROW, sx + dx * (at + sink), SKY + dy * (at + sink), sz + dz * (at + sink), -ax / nl, -dy / nl, -az / nl, k, 1.1f, -9, u > 0 ? 99 : (at + sink) / 1.1f, 0, 0, gone);       // only what is out of the rose already
        if (u > 0) { dust(m, tx, 0.15f, tz, 0.95f, u / 13, k, SOIL); if (u < 5) m.light(tx, 0.25f, tz, 0.9f * (1 - u / 5), k % 2 == 0 ? LEAFY : ICE, 0.8f * (1 - u / 5)); }
    }

    /** One rib of the cage and the roses on it. The line of the model is written down here again (kit.py, rib). */
    private static void rib(MagicMesh m, float t, int k) {
        float born = lands(k) + 1, up = (t - born) / 11, g = clamp((t - 56 - 0.7f * (k * 4 % RIBS)) / 13);
        if (up <= 0 || g >= 1) return;
        float a = foot(k), ca = cos(a), sa = sin(a), h = tall(k), grow = up >= 1 ? 99 : 4.5f * (float) Math.pow(ease(up), 1.25f), x = ca * FEET, z = VZ0 + sa * FEET, sway = 0.035f * sin(Math.min(1, up) * 9) * (1 - clamp(up - 1)), dry = smooth((t - 49 - k * 0.5f) / 9);
        m.hold(VZ0);
        Props.thing(m, KIT, ThornbowModels.RIB, x, -0.05f - 1.7f * g * g, z, -ca * sway, h, -sa * sway, -ca, 0, -sa, 1, -9, grow, 1, 0.62f * dry, DRY, g);
        if (up < 1.1f) {                                                                                               // the point it grows with
            float s = (float) Math.asin(clamp(grow / 4.4f)) / 1.5708f; at(k, Math.min(1, s), 0); m.light(P[0], P[1], P[2], 0.6f * (1 - clamp(up)) + 0.2f, LEAFY, 0.8f * (1 - clamp(up - 0.2f)));
        }
        dust(m, x, 0.2f, z, 1.0f, (t - born) / 14, k + 20, SOIL);
        for (int i = 0; i < 2; i++) {
            if (i == 1 && k % 2 == 1) continue;
            float s = i == 0 ? 0.44f + 0.06f * (k % 3) : 0.74f, o = (t - born - 9 - 2 * i - k * 0.5f) / 9, shed = clamp((t - 51 - k * 0.8f - 2 * i) / 13);
            if (o <= 0 || shed >= 1) continue;
            at(k, s, 0.2f);
            float x0 = P[0], y0 = P[1], z0 = P[2]; at(k, s, 1.2f); float nx = P[0] - x0, ny = P[1] - y0 + 0.15f, nz = P[2] - z0;
            rose(m, x0, y0 - 1.7f * g * g, z0, nx, ny, nz, 0.62f * ease(o * 2), clamp(o), k + i, shed, false, 0);
            if (o < 1.4f) m.light(x0 + nx * 0.2f, y0 + ny * 0.2f, z0 + nz * 0.2f, 0.75f * sin(3.1416f * clamp(o / 1.4f)), GOLD, 0.7f * sin(3.1416f * clamp(o / 1.4f)));
        }
        if (g > 0) for (int i = 0; i < 3; i++) { at(k, 0.25f + 0.28f * i, 0); dust(m, P[0], Math.max(0.2f, P[1] - 1.7f * g), P[2], 0.75f, clamp(g * 1.5f - 0.17f * (2 - i)), k * 3 + i, DRY); }
    }
    /** A place on rib k into {@link #P}: {@code s} 0..1 along it, {@code out} blocks away from the middle of the cage. */
    private static void at(int k, float s, float out) {
        float g = s * 1.5708f, h = tall(k), x = 5.2f * (1 - cos(g)) + 0.1f * sin(s * 17) - out * cos(g), y = 4.4f * sin(g) * h + out * sin(g), z = 0.42f * sin(s * 4.4f) + 0.08f * sin(s * 21), a = foot(k), ca = cos(a), sa = sin(a);
        // the model's x axis looks to the middle (-ca, 0, -sa), its z axis is x cross y = (sa, 0, -ca)
        P[0] = ca * FEET - ca * x + sa * z; P[1] = y; P[2] = VZ0 + sa * FEET - sa * x - ca * z;
    }

    // ------------------------------------------------------------------ Briar Shot
    /** The arrow flies the whole line in three ticks; behind it two stems of briar race on in a corkscrew, thorns and leaves snap out of them, they dry from the bow onwards and fall to dust. */
    private static void briar(MagicMesh m, float t) {
        final float shot = 7, end = 16.4f;
        if (t >= 34) return;
        drawn(m, t, 1.5f, shot, X, Y, TIP, 0, 1);
        if (t < shot + 5) for (int k = 0; k < 2; k++) m.sigil(SIGN, X, Y, 1.25f + 0.55f * k, 0, 0, 1, (0.62f + 0.34f * k) * (1 + 0.5f * smooth((t - shot) / 4)), t * (k == 0 ? 0.08f : -0.06f), 0.08f, clamp((t - 0.8f - k) / 5), clamp((t - shot - 0.4f * k) / 4.6f), alpha(k == 0 ? ICE : LEAFY, 0.9f), alpha(k == 0 ? LEAFY : ICE, 0.9f));
        if (t <= shot) return;
        float head = 1.1f + 15.6f * clamp((t - shot) / 3.4f), front = 1.0f + 15.4f * (float) Math.pow(clamp((t - shot - 0.3f) / 5.4f), 0.9), thread = 1 - smooth((t - shot - 5) / 6);
        if (t < shot + 5) {
            float left = 1 - clamp((t - shot - 3.4f) / 1.6f);
            if (t < shot + 3.6f) arrow(m, X, Y, head + 0.4f, 0, 0, 1, t * 0.8f, 1.35f, 0);
            m.light(X, Y, head, 0.95f * left, ICE, 0.9f * left); m.sprite(SPARK, true, X, Y, head + 0.4f, (t < shot + 3.4f ? 0.8f : 2.1f) * left, 0.3f, alpha(WHITE, left));
        }
        for (int o = 0; o < 3 && thread > 0; o++) {                                                                    // the light it leaves: a white thread, and green and blue wind round it
            for (int q = 0; q <= 26; q++) { float f = q / 26f, z = mix(mix(1, 6, 1 - thread), Math.min(head, end), f), a = o * 3.1416f + z * 0.9f - t * 0.35f, r = o == 0 ? 0 : 0.16f + 0.5f * (1 - thread); m.point(X + cos(a) * r, Y + sin(a) * r, z, (o == 0 ? 0.10f : 0.09f) * (0.2f + 0.8f * f), alpha(o == 0 ? WHITE : o == 1 ? LEAFY : AZURE, thread * smooth(f * 6) * (o == 0 ? 0.95f : 0.8f))); }
            m.ribbon(RIBBON, true, 5, -t * 0.12f);
        }
        float sag = (float) Math.pow(clamp((t - 21) / 12), 2);
        for (int s = 0; s < 2; s++) {
            int n = 58;
            for (int q = 0; q <= n; q++) {
                float z = 1.0f + (front - 1.0f) * q / n, r = coil(z), a = twist(z, s), dead = clamp((t - 18.5f - 0.42f * z) / 7), thin = (s == 0 ? 0.135f : 0.085f) * smooth((front - z) / 1.6f + 0.04f) * smooth((z - 0.2f) / 3.6f) * (1 - 0.98f * smooth(dead));
                knot(X + cos(a) * r, Y + sin(a) * r - 1.25f * sag * (0.3f + 0.7f * dead), z, Math.max(0.0015f, thin));
            }
            grow(m, s == 0 ? BARK : SHOOT, 4, s * 0.4f, 0.65f * smooth((t - 17) / 9), DRY, 1);
        }
        for (int i = 0; i < 44; i++) {                                                                                 // thorns on the brown stem, leaves on the green one
            boolean leaf = i % 2 == 1;
            float z = 2.6f + 13.3f * (i + 0.5f) / 44, u = (front - z) / 1.5f - 0.35f, dead = clamp((t - 17.5f - 0.42f * z) / 7), pop = u <= 0 ? 0 : u < 1 ? smooth(u) * 1.25f : 1 + 0.25f * (1 - clamp(u - 1)), a = twist(z, leaf ? 1 : 0), r = coil(z);
            if (pop <= 0 || dead >= 1) continue;
            float out = a + (rnd(i, 1) - 0.5f) * 1.5f, x = X + cos(a) * r, y = Y + sin(a) * r - 1.25f * sag * (0.3f + 0.7f * dead);
            put(m, leaf ? ThornbowModels.LEAF : ThornbowModels.THORN, x, y, z, cos(out), sin(out), leaf ? 0.5f : -0.45f, i * 1.3f, (leaf ? 0.62f : 0.58f) * pop * (1 - 0.6f * dead), -9, 99, 0.6f * smooth((t - 17) / 9), DRY, dead);
        }
        for (int i = 0; i < 12; i++) { float z = 1.6f + 1.25f * i, e = (t - 20.5f - 0.42f * z) / 8; dust(m, X, Y - 0.5f - 0.6f * clamp(e), z, 0.6f, e, i, i % 2 == 0 ? DRY : SOIL); }
    }
    private static float coil(float z) { return 0.46f * smooth((z - 0.8f) / 2.2f) + 0.03f * sin(z * 1.9f); }
    private static float twist(float z, int s) { return z * 1.36f + s * 3.1416f + 0.12f * sin(z * 0.9f + s); }

    // ------------------------------------------------------------------ Three Wild Roses
    /** Where the roses open when nobody is there: the film's three dummies. */
    private static final float[] WHERE = {-2.6f, 0, 6.2f, 0.4f, 0, 7.6f, 3f, 0, 5.6f};

    /** Three arrows off one string. Each draws a vine of light to its own foe; there a green shoot winds up round the foe and bears one great white rose, which opens petal by petal, folds again and is gone. */
    private static void roses(MagicMesh m, float t) {
        final float shot = 8, land = 12;
        if (t >= 40) return;
        drawn(m, t, 2.5f, shot, X, Y, TIP, 0, 1);
        if (t > 2 && t < shot + 5) m.sigil(SIGN, X, Y, 1.35f, 0, 0, 1, 0.95f * (1 + 0.5f * smooth((t - shot) / 4)), t * 0.07f, 0.12f, clamp((t - 2) / 5.5f), clamp((t - shot) / 4.6f), alpha(blend(ICE, WHITE, 0.3f), 0.9f), alpha(LEAFY, 0.95f));
        boolean own = m.places <= 0;
        for (int k = 0; k < 3; k++) {
            float side = k - 1;
            if (t >= 3 && t < shot && k != 1) {                                                                         // the two that lie beside the one the bow shows
                float pull = smooth((t - 4) / 3), nx = mix(0.262f, X, pull), nz = mix(0.312f, -0.03f, pull), g = 0.17f * side * smooth((t - 3) / 1.5f), c = cos(g), s = sin(g);
                arrow(m, nx + s * 0.95f, Y, nz + c * 0.95f, s, 0, c, 0, 0.95f, 1 - smooth((t - 3) / 1.5f));
            }
            int j = own ? k : k % m.places, twin = 0;
            float fx = own ? WHERE[j * 3] : m.place[j * 3], fy = own ? 0 : m.place[j * 3 + 1], fz = own ? WHERE[j * 3 + 2] : m.place[j * 3 + 2];
            for (int i = 0; i < k && !own; i++) if (len(m.place[i % m.places * 3] - fx, 0, m.place[i % m.places * 3 + 2] - fz) < 0.3f) twin++;      // several arrows for one foe: their roses stand side by side
            float far = Math.max(0.5f, len(fx, 0, fz)), wx = -fx / far, wz = -fz / far, off = twin == 0 ? 0 : twin == 1 ? 1.35f : -1.35f, x = fx + wx * 0.62f + wz * off, y = fy + (twin == 0 ? 1.25f : 0.80f), z = fz + wz * 0.62f - wx * off;
            flight(m, t - shot, land - shot, side, x, y, z, k);
            float u = t - land + 0.1f;
            if (u <= 0) continue;
            float open = smooth(u / 11) * (1 - 0.92f * smooth((u - 17) / 7)), gone = clamp((u - 22.5f) / 5), beat = 1 - clamp(u / 7), size = 1.02f * ease(u / 4) * (1 - 0.25f * gone);
            for (int q = 0, n = 12; q <= n; q++) {                                                                       // the shoot: from the ground, once round the foe, to the back of the rose
                float f = q / (float) n * ease(u / 4.5f), a = (float) Math.atan2(wz, wx) + 6.6f * (1 - f) + side * 0.4f, r = mix(0.95f, 0.50f, f);
                knot(mix(fx + cos(a) * r, x, smooth(f * 2.2f - 1.2f)), fy - 0.12f + (y - fy + 0.07f) * f, mix(fz + sin(a) * r, z, smooth(f * 2.2f - 1.2f)), Math.max(0.0015f, (0.075f - 0.03f * f) * (1 - 0.98f * smooth(gone * 1.3f - 0.4f * f)) * smooth((1 - q / (float) n) * 4 + 0.35f) * smooth(q * 0.4f + 0.15f)));
            }
            grow(m, SHOOT, 4, 0, 0, 0, 1);
            for (int i = 0; i < 4; i++) { float f = 0.14f + 0.15f * i, e = clamp((ease(u / 4.5f) - f) * 6) * (1 - gone), a = (float) Math.atan2(wz, wx) + 6.6f * (1 - f) + side * 0.4f, r = mix(0.95f, 0.50f, f); if (e > 0) put(m, ThornbowModels.LEAF, fx + cos(a) * r, fy + (y - fy) * f, fz + sin(a) * r, cos(a + 0.6f), 0.7f, sin(a + 0.6f), i, 0.36f * e, -9, 99, 0, 0, gone); }
            float nx = wx, ny = 0.42f, nz = wz;
            for (int i = 0; i < 5; i++) {                                                                                // five long sepals behind it
                across(nx, ny, nz); float g = 0.2f * side + TAU * (i + 0.5f) / 5, c = cos(g), s = sin(g), h = mix(0.95f, 0.12f, open), rx = A[0] * c + B[0] * s, ry = A[1] * c + B[1] * s, rz = A[2] * c + B[2] * s;
                float ux = rx + N[0] * h, uy = ry + N[1] * h, uz = rz + N[2] * h, ul = len(ux, uy, uz);
                Props.thing(m, KIT, ThornbowModels.LEAF, x - N[0] * 0.05f, y - N[1] * 0.05f, z - N[2] * 0.05f, ux / ul, uy / ul, uz / ul, -A[0] * s + B[0] * c, -A[1] * s + B[1] * c, -A[2] * s + B[2] * c, size * 0.52f, -9, 99, 1, 0, 0, gone);
            }
            m.halo(x, y, z, 0.5f, 1.9f * ease(u / 5), alpha(blend(LEAFY, GOLD, 0.35f), 0.42f * (1 - gone) * smooth(u / 3)));
            rose(m, x, y, z, nx, ny, nz, size, open, 0.2f * side + 0.02f * u, 0, true, gone);
            m.light(x + nx * 0.25f, y + 0.1f, z + nz * 0.25f, 0.62f * open, GOLD, 0.55f * open * (1 - gone));
            if (beat > 0) { m.sprite(SPARK, true, x, y, z, 2.0f * beat * beat, 0.4f, alpha(WHITE, beat)); swell(m, x, fy + 0.08f, z, 1.7f, u / 9, LEAFY, ICE); }
            if (gone > 0) for (int i = 0; i < 6; i++) { float g = i * 1.047f, r = 0.75f * (1 - 0.3f * gone); m.sprite(SPARK, true, x + cos(g) * r * wz, y + sin(g) * r + 0.7f * gone, z - cos(g) * r * wx, 0.26f * sin(3.1416f * gone), g, alpha(i % 2 == 0 ? WHITE : GOLD, 1 - gone)); }
        }
    }
    /** One arrow on its bent way and the vine of light behind it, with small tendrils that curl off. */
    private static void flight(MagicMesh m, float u, float last, float side, float x, float y, float z, int k) {
        float f = clamp(u / last), gone = smooth((u - last) / 10);
        if (u <= 0 || gone >= 1) return;
        float mx = mix(X, x, 0.5f) + side * 1.9f + (side == 0 ? 0.5f : 0), my = Math.max(Y, y) + (side == 0 ? 1.5f : 0.75f), mz = mix(1, z, 0.45f);
        for (int o = 0; o < 3; o++) {
            for (int q = 0; q <= 14; q++) {
                float g = mix(0.7f * gone, 1, q / 14f) * f, a = o * 3.1416f + g * 15 - u * 0.15f, w = o == 2 ? 0 : 0.17f * sin(3.1416f * Math.min(1, g / f * 0.96f)) * (0.6f + gone);
                bend(g, x, y, z, mx, my, mz); m.point(P[0] + cos(a) * w, P[1] + sin(a) * w, P[2], (o == 2 ? 0.055f : 0.085f) * (0.25f + 0.75f * q / 14f), alpha(o == 0 ? LEAFY : o == 1 ? GREEN : ICE, (1 - gone) * smooth(q / 4f)));
            }
            m.ribbon(RIBBON, true, 3, -u * 0.1f);
        }
        for (int i = 0; i < 3; i++) {                                                                                  // it leaves the vine, bows over and rolls itself in, as a real one does
            float at = 0.22f + 0.25f * i, e = clamp((f - at) * 4) * (1 - gone), s = i % 2 == 0 ? 1 : -1;
            if (e <= 0) continue;
            bend(at, x, y, z, mx, my, mz);
            for (int q = 0; q <= 10; q++) { float g = q / 10f * e, a = -2.2f + 5.8f * g, r = 0.32f * (1 - 0.80f * g); m.point(P[0] + s * (0.188f + r * cos(a)), P[1] + 0.259f + r * sin(a), P[2] + 0.12f * g, 0.05f * (1 - 0.75f * q / 10f), alpha(LEAFY, 0.9f * (1 - gone))); }
            m.ribbon(RIBBON, true, 0.8f, 0);
        }
        if (f < 1) { bend(f, x, y, z, mx, my, mz); float px = P[0], py = P[1], pz = P[2]; bend(f - 0.04f, x, y, z, mx, my, mz); float dx = px - P[0], dy = py - P[1], dz = pz - P[2], l = Math.max(1e-4f, len(dx, dy, dz)); arrow(m, px, py, pz, dx / l, dy / l, dz / l, k, 1.1f, 0); m.light(px, py, pz, 0.7f, ICE, 0.9f); }
    }
    private static void bend(float f, float x, float y, float z, float mx, float my, float mz) { float a = (1 - f) * (1 - f), b = 2 * f * (1 - f), c = f * f; P[0] = X * a + mx * b + x * c; P[1] = Y * a + my * b + y * c; P[2] = 1.0f * a + mz * b + z * c; }

    // ------------------------------------------------------------------ Snare Root
    /** A hedge sign writes itself on the soil, the arrow goes into its middle, the soil cracks, and three roots come up, run round the place like the loop of a snare and are drawn tight. */
    private static void snare(MagicMesh m, float t) {
        final float shot = 10, land = 12.6f, dy = -0.174f, dz = 0.985f;
        if (t >= 50) return;
        drawn(m, t, 3, shot, 0.45f, 1.28f, 1.0f, dy, dz);
        float on = smooth(t / 8) * (1 - smooth((t - 38) / 9)), u = t - land, end = clamp((t - 38) / 10), hit = u < 0 ? 0 : 1 - clamp(u / 8);
        m.hold(VZ0);
        m.sign(SOFT, false, 0, 0.03f, VZ0, 0, 1, 0, 4.6f, 0, alpha(NIGHT, 0.55f * on));
        sign(m, 0, 0.07f, VZ0, 3.3f - 0.75f * smooth((t - 19) / 8), t * 0.012f + 1.1f * smooth((t - 19) / 8), clamp(t / 11), clamp((t - 38) / 9), LEAFY, blend(LEAFY, GOLD, 0.4f));
        if (u > 0) {
            m.sign(CRACK, false, 0, 0.05f, VZ0, 0, 1, 0, 3.4f * ease(u / 5), 0.6f, alpha(0xFF1E120A, (1 - end) * 1f)); m.sign(CRACK, true, 0, 0.06f, VZ0, 0, 1, 0, 3.4f * ease(u / 5), 0.6f, alpha(LEAFY, 0.62f * (0.35f + 0.65f * hit) * (1 - end)));
            swell(m, 0, 0.1f, VZ0, 3.9f, u / 10, LEAFY, ICE);
            m.light(0, 0.4f, VZ0, 1.6f * hit, ICE, 0.9f * hit);
            for (int i = 0; i < 8; i++) { float a = i * 0.785f + 0.3f, r = 0.8f + 1.5f * rnd(i, 2); dust(m, cos(a) * r, 0.15f, VZ0 + sin(a) * r, 0.75f, (u - 0.8f * r) / 12, i, SOIL); }
        }
        m.hold(-1);
        float f = clamp((t - shot) / (land - shot));
        if (f > 0 && end < 1) {
            float px = 0.45f * (1 - f), py = mix(1.28f, 0, f), pz = mix(1.2f, VZ0, f), l = len(0.45f, 1.28f, VZ0 - 1.2f), k = 1.2f, sink = 0.25f * f;       // it goes in at a steeper angle than it flies, or it would lie on the ground
            float ax = -0.45f / l, ay = mix(-1.28f / l, -0.72f, f * f), az = (float) Math.sqrt(1 - ax * ax - ay * ay), shake = u > 0 ? 0.12f * sin(u * 3) * (1 - smooth(u / 8)) : 0;
            float al = len(ax + shake, ay, az); arrow(m, px + ax * sink, py + ay * sink, pz + az * sink, (ax + shake) / al, ay / al, az / al, 0.4f, k, smooth(end * 1.5f));
            float left = 1 - smooth((t - land) / 5);
            if (left > 0) for (int o = 0; o < 2; o++) { for (int q = 0; q <= 5; q++) { float g = mix(Math.max(0, f - 0.7f * left), f, q / 5f); m.point(0.45f * (1 - g), mix(1.28f, 0, g), mix(1.2f, VZ0, g), (o == 0 ? 0.24f : 0.06f) * q / 5f + 0.004f, alpha(o == 0 ? AZURE : WHITE, left * q / 5f * (o == 0 ? 0.6f : 1))); } m.ribbon(o == 0 ? SOFT : RIBBON, true, o == 0 ? 0 : 1, o == 0 ? 0.5f : 0); }
        }
        if (u <= 0.4f || end >= 1) return;
        m.hold(VZ0);
        float pull = smooth((t - 19) / 6), snap = t > 25 ? 0.07f * sin((t - 25) * 1.9f) * (1 - smooth((t - 25) / 7)) : 0, r1 = mix(2.35f, 0.92f, pull) + snap, sink = end * end;
        for (int k = 0; k < 3; k++) {
            float pen = ease((u - 0.4f - 1.1f * k) / 9), a0 = TAU * k / 3 + 0.4f, way = k == 1 ? -1 : 1, high = 0.28f + 0.36f * k;
            if (pen <= 0) continue;
            for (int q = 0, n = 36; q <= n; q++) {                                                                       // out of the soil in a bow, then once round and over its own beginning
                float s = (float) Math.pow(q / (float) n, 1.45) * pen, in = smooth(s * 4.2f), a = a0 + way * (round(s) + 0.9f * pull), r = mix(3.1f, r1 * (1 + 0.07f * k) - 0.10f * smooth((s - 0.8f) * 5), in) + 0.06f * sin(s * 23 + k);
                float y = -0.25f + (high + 0.25f) * in + 0.75f * sin(3.1416f * clamp(s * 3.6f)) * (1 - 0.5f * pull) + 0.13f * sin(s * 17 + k * 2) * in + 0.24f * smooth((s - 0.86f) * 7);
                knot(cos(a) * r, y * (1 - sink) - 0.45f * sink, VZ0 + sin(a) * r, (0.19f - 0.02f * k) * (1 - 0.72f * s) * smooth((pen - s) * 5 + 0.06f) + 0.004f);
            }
            grow(m, ROOT, 5, k * 0.3f, 0.5f * end, DRY, 1 - end * 0.9f);
            for (int i = 0; i < 5; i++) {                                                                                // side roots and a few leaves on it
                float s = 0.24f + 0.15f * i, e = clamp((pen - s) * 6);
                if (e <= 0) continue;
                float in = smooth(s * 4.2f), a = a0 + way * (round(s) + 0.9f * pull), r = mix(3.1f, r1 * (1 + 0.07f * k), in), y = high + 0.13f * sin(s * 17 + k * 2) * in + 0.75f * sin(3.1416f * clamp(s * 3.6f)) * (1 - 0.5f * pull);
                put(m, i % 2 == 0 ? ThornbowModels.LEAF : ThornbowModels.THORN, cos(a) * (r + 0.05f), y * (1 - sink) - 0.45f * sink + 0.06f, VZ0 + sin(a) * (r + 0.05f), cos(a), i % 2 == 0 ? 0.9f : 0.5f, sin(a), i + k, (i % 2 == 0 ? 0.42f : 0.36f) * e, -9, 99, 0.6f * end, DRY, end);
            }
            float g0 = a0 + way * 0.9f * pull, wx = cos(g0) * 3.1f, wz = sin(g0) * 3.1f; mound(m, wx, VZ0 + wz, 0.58f, 0.24f * ease(pen * 4) * (1 - end), k); dust(m, wx, 0.1f, VZ0 + wz, 0.9f, (u - 1.1f * k) / 11, k + 30, SOIL); dust(m, cos(a0 + 2) * 1.2f, 0.2f, VZ0 + sin(a0 + 2) * 1.2f, 1.0f, (t - 39 - k) / 9, k + 40, SOIL);
        }
        float tight = span(t, 21, 25, 26, 33);
        m.light(0, 0.6f, VZ0, 1.4f * tight, LEAFY, 0.6f * tight);
        m.hold(-1);
    }

    /** How far a root has run round the place at {@code s} 0..1 of its length: it leaves the soil straight and bends into the loop without a corner. */
    private static float round(float s) { return 7.4f * s * s / (s + 0.12f); }

    /** Soil thrown up round the place where a root comes out. */
    private static void mound(MagicMesh m, float x, float z, float r, float h, int k) {
        if (h < 0.01f) return;
        for (int q = 0; q <= 9; q++) for (int i = 0; i < 3; i++) {
            float a = TAU * q / 9, d = r * (i == 0 ? 0 : i == 1 ? 0.55f : 1.0f) * (i == 0 ? 1 : 0.85f + 0.3f * rnd(q % 9, k + 5));
            m.node(x + cos(a) * d, i == 0 ? h : i == 1 ? h * (0.72f + 0.35f * rnd(q % 9, k)) : 0.01f, z + sin(a) * d, (112 + cos(a) * d / r * 11) / 256, (176 + sin(a) * d / r * 11) / 256, shade(0xFFFFFFFF, 1.12f - 0.14f * i + 0.16f * cos(a - 1), 1));
        }
        m.net(KIT, false, 3);
    }

    /** The hedge sign lying on the ground: bramble ring, letters, rose, one after the other, written round by a small light. The same rings as {@link MagicMesh#sigil}, but its pen does not cut into the ground. */
    private static void sign(MagicMesh m, float x, float y, float z, float r, float turn, float pen, float out, int outer, int inner) {
        if (pen <= 0 || out >= 1) return;
        for (int b = 0; b < 3; b++) {
            float on = clamp(pen * 1.5f - 0.25f * b) * 1.15f, r0 = b == 0 ? 1 : b == 1 ? 0.805f : 0.60f, r1 = b == 0 ? 0.805f : b == 1 ? 0.60f : 0.02f, g0 = turn * (b == 1 ? -0.8f : 1);
            int n = m.some(b == 2 ? 14 : 26, 12), c = b == 2 ? inner : outer;
            if (inner == 0 && b == 2) break;
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n, a = TAU * f, ca = cos(a), sa = sin(a), cg = cos(a + g0), sg = sin(a + g0), l = clamp((on - f) * 5) * (1 - smooth(out * 1.7f - 0.7f * frac(f * 2 + b * 0.3f))) * 0.86f;
                for (int k = 0; k < 2; k++) { float d = k == 0 ? r0 : r1; m.node(x + cg * d * r, y + 0.01f * b, z + sg * d * r, 0.5f + 0.5f * ca * d, 0.5f + 0.5f * sa * d, alpha(c, l)); }
            }
            m.net(SIGN, true, 2);
            if (on > 0 && on < 1) { float g = TAU * on + g0, d = (r0 - 0.1f) * r; m.light(x + cos(g) * d, y + 0.12f, z + sin(g) * d, 0.3f + 0.06f * r, c, 0.9f); }
        }
    }

    // ------------------------------------------------------------------ Hedge Gap
    /** How far they have run (the effect moves with them, the hedges stay where they grew). */
    private static float ran(float t) { return 7.4f * (1 - (float) Math.pow(1 - clamp((t - 1) / 12), 1.8)); }

    /** Three pairs of hedge shoot up across the path; each pair swings open like a curtain just before they are there, leaves whirl after them, and the hedges sink back behind them. */
    private static void gap(MagicMesh m, float t) {
        if (t >= 30) return;
        float ran = ran(t), wind = span(t, 3, 7, 13, 23);
        for (int i = 0; i < 3; i++) {
            float z = 3.0f + 1.9f * i - ran, rise = clamp((t - 0.2f - 0.9f * i) / 4.2f), up = rise < 1 ? ease(rise) * (1 + 0.16f * sin(3.1416f * rise)) : 1, sink = clamp((t - 15 - 1.6f * i) / 9), open = smooth((ran - (0.2f + 1.9f * i)) / 1.9f), h = up * (1 - sink * sink);
            if (rise <= 0 || sink >= 1) continue;
            float bounce = open > 0 ? 0.10f * sin((t - 4 - 2 * i) * 0.9f) * (1 - smooth((t - 6 - 2 * i) / 9)) : 0;
            for (int s = -1; s <= 1; s += 2) {
                float x = s * mix(0.66f, 1.72f, open), yaw = s * (0.95f * open + bounce), lean = s * (0.20f * open + 0.5f * bounce), c = cos(yaw), d = sin(yaw), ux = sin(lean), uy = cos(lean);
                Props.thing(m, KIT, ThornbowModels.HEDGE, x, -2.75f * (1 - h), z + 0.35f * open, ux, uy, 0, uy * c, -ux * c, d, 1 + 0.08f * (i % 2), -9, 99, 1, 0.55f * sink, DRY, smooth(sink * 1.5f - 0.5f));
                dust(m, x, 0.15f, z, 0.95f, (t - 0.9f * i) / 9, i * 2 + s + 1, SOIL);
                if (sink > 0) dust(m, x, 0.2f, z, 0.9f, sink, i * 2 + s + 9, SOIL);
            }
            float seam = smooth((rise - 0.4f) * 2.5f) * (1 - smooth(open * 1.6f)), burst = open * (1 - open) * 4;                 // light in the seam before it opens
            if (seam > 0) { for (int q = 0; q <= 5; q++) m.point(0, 0.1f + 2.3f * h * q / 5f, z - 0.42f, 0.24f * sin(3.1416f * (q + 0.4f) / 6), alpha(blend(LEAFY, GOLD, 0.3f), 0.8f * seam)); m.ribbon(SOFT, true, 0, 0.5f); }
            if (burst > 0) for (int k = 0; k < 7; k++) { float g = k * 0.9f + i, e = open, q = (k % 2 == 0 ? 1 : -1) * (0.4f + 1.5f * e * (0.5f + rnd(k, i))); leaf(m, q, 0.5f + 1.5f * rnd(k, i + 5) + 0.5f * e, z - 0.5f - 0.8f * e, g + 4 * e, g * 2 + 3 * e, 0.34f * burst); }
        }
        if (wind <= 0) return;
        for (int k = 0; k < 5; k++) {                                                                                   // the slipstream
            for (int q = 0; q <= 12; q++) { float f = q / 12f, z = 0.9f - 5.2f * f * smooth((t - 3) / 5), a = k * 1.257f + f * 3.4f - t * 0.42f, r = 0.42f + 0.62f * f; m.point(cos(a) * r, 1.05f + sin(a) * r * 0.85f, z, 0.115f * sin(3.1416f * (0.06f + 0.9f * f)), alpha(k % 2 == 0 ? LEAFY : k == 1 ? ICE : GREEN, wind * (1 - f) * smooth(f * 5) * 0.95f)); }
            m.ribbon(RIBBON, true, 2, t * 0.12f);
        }
        for (int i = 0, n = m.some(24, 12); i < n; i++) {                                                                // the leaves that run after them in it
            float f = frac(t * 0.075f + rnd(i, 1)), a = i * 2.4f - t * 0.42f + f * 3.2f, r = 0.55f + 0.75f * f + 0.25f * rnd(i, 2), y = 1.05f + sin(a) * r * 0.85f;
            if (y > 0.05f) leaf(m, cos(a) * r, y, 0.8f - 5.4f * f, a * 1.3f, t * 0.4f + i, 0.36f * wind * sin(3.1416f * f));
        }
    }
    /** One loose leaf, tumbling. */
    private static void leaf(MagicMesh m, float x, float y, float z, float g, float h, float size) {
        if (size > 0.03f) put(m, ThornbowModels.LEAF, x, y, z, cos(g), 0.6f * sin(h), sin(g), h, size, -9, 99, 0, 0, 0);
    }

    // ------------------------------------------------------------------ Thistledown
    private static final float HEADY = 2.0f;

    /** Where the arrow lands a thistle as high as a house door shoots up, its head swells and swells, and bursts: the purple is blown off, and the silver down floats out slowly to all sides, each seed on its own parachute. */
    private static void thistle(MagicMesh m, float t) {
        final float shot = 6, land = 8, burst = 14;
        if (t >= 44) return;
        drawn(m, t, 1, shot, 0.45f, 1.28f, 1.0f, -0.174f, 0.985f);
        float f = clamp((t - shot) / (land - shot)), u = t - land, b = t - burst;
        if (f > 0 && f < 1) { float l = len(0.45f, 1.28f, VZ0 - 1.2f); arrow(m, 0.45f * (1 - f), mix(1.28f, 0.1f, f), mix(1.2f, VZ0, f), -0.45f / l, -1.28f / l, (VZ0 - 1.2f) / l, 0, 1.2f, 0); m.light(0.45f * (1 - f), mix(1.28f, 0.1f, f), mix(1.2f, VZ0, f), 0.7f, LILAC, 0.9f); }
        float trail = f <= 0 ? 0 : 1 - smooth(u / 5);
        if (trail > 0) for (int o = 0; o < 2; o++) { for (int q = 0; q <= 6; q++) { float g = mix(Math.max(0, f - 0.8f * trail), f, q / 6f); m.point(0.45f * (1 - g), mix(1.28f, 0.1f, g), mix(1.2f, VZ0, g), (o == 0 ? 0.26f : 0.06f) * q / 6f + 0.004f, alpha(o == 0 ? PURPLE : WHITE, trail * q / 6f * (o == 0 ? 0.6f : 1))); } m.ribbon(o == 0 ? SOFT : RIBBON, true, o == 0 ? 0 : 1, o == 0 ? 0.5f : 0); }
        m.hold(VZ0);
        float on = smooth(t / 6) * (1 - smooth((t - 26) / 12));
        m.sign(SOFT, false, 0, 0.03f, VZ0, 0, 1, 0, 4.4f, 0, alpha(NIGHT, 0.5f * on));
        sign(m, 0, 0.07f, VZ0, 2.1f + 1.3f * ease(b / 6), t * 0.02f, clamp(t / 8), clamp((t - 17) / 12), PURPLE, LILAC);
        if (u <= 0) { m.hold(-1); return; }
        float grown = ease(u / 4.5f), swell = 0.35f * ease((u - 1) / 2.5f) + 1.25f * smooth((u - 2) / 4), pulse = b < 0 ? 0.09f * sin(u * 3.4f) * smooth(u / 4) : 0, dry = smooth((t - 25) / 9), gone = clamp((t - 29) / 10), nod = 0.05f * sin(t * 0.5f) + (b > 0 ? 0.09f * sin(b * 1.1f) * (1 - smooth(b / 10)) : 0), hy = HEADY * grown;
        Props.thing(m, KIT, ThornbowModels.STALK, 0, -0.05f, VZ0, nod, 1, 0, 1, -nod, 0, 1.25f, -9, 1.62f * grown, 1, 0.6f * dry, DRY, gone);
        if (b < 0) {
            float s = swell + pulse;
            m.halo(nod * hy, hy + 0.8f * s, VZ0, 0.9f, 2.6f * swell, alpha(PURPLE, 0.32f * swell));
            Props.thing(m, KIT, ThornbowModels.HEAD, nod * hy, hy - 0.05f, VZ0, nod, 1, 0, 1, -nod, 0, Math.max(0.05f, s), -9, 99, 1, 0.22f * smooth((b + 2.5f) / 2.5f), LILAC, 0);
            m.light(nod * hy, hy + 1.3f * s, VZ0, 0.9f * s, LILAC, 0.55f * smooth((u - 2) / 4));
            for (int i = 0; i < 8; i++) {                                                                                 // it drinks light out of the ground
                float e = frac(u * 0.16f + i * 0.125f), k = sin(3.1416f * e) * smooth(u / 2) * (1 - smooth((b + 1.5f) / 1.5f));
                for (int q = 0; q <= 5; q++) { float g = clamp(e - 0.05f * q), a = i * 0.785f + 3.4f * g, r = 1.9f * (1 - g) * (1 - 0.4f * g) + 0.1f; m.point(cos(a) * r, 0.1f + hy * 1.1f * g * g, VZ0 + sin(a) * r, 0.075f * (1 - q / 6f), alpha(i % 2 == 0 ? PURPLE : LILAC, k * (1 - q / 6f))); }
                m.ribbon(RIBBON, true, 0.7f, 0);
            }
            dust(m, 0.3f, 0.15f, VZ0, 1.1f, u / 9, 3, SOIL); dust(m, -0.4f, 0.15f, VZ0 + 0.2f, 1.0f, u / 10, 4, SOIL);
            m.hold(-1);
            return;
        }
        float cy = hy + 1.0f, ox = nod * (hy + 1), flash = 1 - clamp(b / 7), pop = b < 3 ? 0.35f * sin(3.1416f * b / 3) : 0;
        Props.thing(m, KIT, ThornbowModels.HUSK, nod * hy, hy - 0.05f, VZ0, nod, 1, 0, 1, -nod, 0, 1.10f + 0.8f * pop - 0.20f * dry, -9, 99, 1, Math.max(0.6f * flash, 0.55f * dry), b < 7 ? LILAC : DRY, gone);
        if (flash > 0) { m.sprite(SPARK, true, ox, cy + 0.2f, VZ0, 3.4f * flash * flash, 0.4f, alpha(PURPLE, 0.85f * flash)); m.sprite(SOFT, true, ox, cy, VZ0, 3.2f * flash, 0, alpha(PURPLE, 0.5f * flash)); }
        swell(m, 0, 0.1f, VZ0, 4f, b / 11, PURPLE, LILAC);
        for (int i = 0, n = m.some(26, 14); i < n; i++) {                                                                // the purple threads fly off first
            float e = clamp((b - 1.5f * rnd(i, 6)) / 9);
            if (e <= 0 || e >= 1) continue;
            float a = i * 2.4f, v = rnd(i, 7), h = 0.15f + 1.1f * v, r = 0.5f + (1.8f + 1.9f * rnd(i, 8)) * ease(e), y = cy + h * r * 0.8f - 1.6f * e * e, l = 1.0f * (1 - 0.7f * e);
            m.streak(LICK, true, ox + cos(a) * r, y, VZ0 + sin(a) * r, -cos(a) * l, -h * l * 0.8f, -sin(a) * l, 0.20f * (1 - 0.6f * e), alpha(i % 3 == 0 ? LILAC : PURPLE, 1 - e * e), alpha(PURPLE, 0.4f * (1 - e)));
        }
        for (int i = 0; i < 5; i++) { float a = i * 1.257f, e = b / 13; if (e < 1) m.sprite(SMOKE, true, ox + cos(a) * 1.5f * ease(e), cy + 0.3f + 0.5f * sin(a * 2) + 0.4f * e, VZ0 + sin(a) * 1.5f * ease(e), 0.8f + 1.3f * ease(e), a + e, alpha(PURPLE, 0.75f * (1 - e) * smooth(b / 0.8f))); }
        for (int i = 0, n = m.some(50, 26); i < n; i++) down(m, t, b, i, n, cy);
        m.hold(-1);
    }
    /** One seed under its parachute of silver hairs. */
    private static void down(MagicMesh m, float t, float b, int i, int n, float cy) {
        float late = 3.2f * rnd(i, 1), e = clamp((b - late) / (25.5f - 0.6f * late));
        if (e <= 0 || e >= 1) return;
        float up = 1 - 1.45f * (i + 0.5f) / n, flat = (float) Math.sqrt(1 - up * up), a = i * 2.39996f + 0.55f * e, d = (2.0f + 1.7f * rnd(i, 2)) * (1 - (float) Math.pow(1 - e, 3.2)), x = cos(a) * flat * d + 0.5f * e * e + 0.14f * sin(t * 0.16f + i), z = VZ0 + sin(a) * flat * d + 0.14f * cos(t * 0.13f + i * 2), y = Math.max(0.35f, cy + up * d * 0.85f + 0.5f * e - 1.25f * e * e + 0.10f * sin(t * 0.2f + i * 1.7f));
        float half = (0.27f + 0.13f * rnd(i, 3)) * smooth(e * 7), left = 1 - smooth((e - 0.76f - 0.12f * rnd(i, 4)) / 0.12f), roll = 0.30f * sin(t * 0.17f + i * 1.3f) - 0.35f * cos(a) * (1 - e);
        card(m, 0, 160, 48, 48, x, y, z, half, roll, shade(WHITE, 1f, 0.62f * left));
        float tw = left * (0.55f + 0.45f * sin(t * 0.35f + i * 2.1f));
        if (i % 2 == 0) m.sprite(SOFT, true, x, y + 0.08f, z, half * 1.25f, 0, alpha(i % 4 == 0 ? LILAC : ICE, 0.42f * tw)); if (i % 5 == 0) m.sprite(SPARK, true, x, y, z, 0.30f * tw, 0, alpha(WHITE, tw));
    }
    /** A cut-out of the sheet that always faces you and hangs upright. */
    private static final float[] SEE = new float[10];
    private static void card(MagicMesh m, int px, int py, int w, int h, float x, float y, float z, float half, float roll, int argb) {
        if (half < 0.01f || argb >>> 24 < 4) return;
        m.facing(x, y, z, SEE);
        float c = cos(roll) * half, s = sin(roll) * half;
        for (int k = 0; k < 4; k++) { float p = k % 2 == 0 ? -1 : 1, q = k < 2 ? 1 : -1, a = p * c - q * s, b = p * s + q * c; m.node(x + SEE[3] * a + SEE[6] * b, y + SEE[7] * b, z + SEE[5] * a + SEE[8] * b, (px + (k % 2 == 0 ? 0.5f : w - 0.5f)) / 256, (py + (k < 2 ? 0.5f : h - 0.5f)) / 256, argb); }
        m.net(KIT, false, 2);
    }

    // ------------------------------------------------------------------ Berry Poultice
    /** Berries grow in the open left hand and are pressed; their juice runs round them once, down to the ground and on to every friend, where a small wreath of bramble closes round the waist and sinks in as warm light. */
    private static void poultice(MagicMesh m, float t) {
        if (t >= 46) return;
        final float hx = 0.36f, hy = 1.36f, hz = 0.60f;
        float born = ease((t - 1.5f) / 5), press = smooth((t - 9) / 4.5f), on = smooth(t / 6) * (1 - smooth((t - 32) / 10)), warm = span(t, 2, 8, 13, 19);
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, 2.6f, 0, alpha(NIGHT, 0.45f * on));
        sign(m, 0, 0.07f, 0, 1.75f, t * 0.015f, clamp(t / 10), clamp((t - 31) / 11), blend(BERRY, GOLD, 0.25f), LEAFY);
        if (press < 1 && born > 0) {
            float s = 0.92f * born * (1 - 0.55f * press), q = 1 - 0.55f * press;
            Props.thing(m, KIT, ThornbowModels.BERRIES, hx, hy - 0.03f, hz, 0, q, 0, 1, 0, 0, s, -9, 99, 1, 0.5f * press, BERRY, smooth(press * 1.3f - 0.3f));
        }
        m.light(hx, hy + 0.12f, hz, 0.85f * warm + 0.5f * press * warm, BERRY, 0.7f * warm);
        for (int i = 0; i < 9 && t < 11; i++) {                                                                          // small green lights run into them while they grow
            float e = clamp((t - 0.5f - 0.65f * i) / 4.5f); if (e <= 0 || e >= 1) continue;
            for (int q = 0; q <= 5; q++) { float g = clamp(e * 1.2f - 0.05f * q), r = 0.95f * (1 - g) * (1 - g), a = i * 2.4f + 4 * g; m.point(hx + cos(a) * r, hy + 0.1f + 0.5f * r * (rnd(i, 1) - 0.3f), hz + sin(a) * r, 0.04f * (1 - q / 6f), alpha(LEAFY, sin(3.1416f * e))); }
            m.ribbon(RIBBON, true, 0.6f, 0);
        }
        // the juice: one spiral round them, then a thread to every friend
        float run = smooth((t - 10.5f) / 8), dry = smooth((t - 18) / 9);
        if (run > 0 && dry < 1) for (int o = 0; o < 3; o++) {
            for (int q = 0, n = 34; q <= n; q++) {
                float f = mix(dry, run, q / (float) n), a = (float) Math.atan2(hz, hx) + 10.6f * f, r = mix(0.70f, 1.45f, smooth(f * 1.15f)) + (o == 2 ? 0.05f : 0), body = sin(3.1416f * clamp(0.04f + 0.94f * q / n));
                m.point(cos(a) * r, mix(hy - 0.02f, 0.12f, (float) Math.pow(f, 0.85)) + (o == 2 ? 0.06f : 0), sin(a) * r, (o == 0 ? 0.42f : o == 1 ? 0.125f : 0.035f) * (0.35f + 0.65f * body), alpha(o == 0 ? WINE : o == 1 ? BERRY : 0xFFFFC8B8, body * (o == 0 ? 0.75f : 1)));
            }
            m.ribbon(o == 0 ? SOFT : o == 1 ? STREAK : RIBBON, true, o == 0 ? 0 : 5, o == 0 ? 0.5f : -t * 0.10f);
        }
        if (press > 0 && press < 1) for (int i = 0; i < 6; i++) { float e = frac(press * 2 + i * 0.167f); m.streak(LICK, true, hx + 0.12f * cos(i * 1.05f), hy - 0.05f - 0.55f * e * e, hz + 0.12f * sin(i * 1.05f), 0, -0.14f, 0, 0.05f, alpha(BERRY, 1 - e), alpha(0xFFFF8A80, 1 - e)); }
        wreath(m, 0, 0, 0, t - 14, 0);
        boolean own = m.places < 0;
        for (int k = 0, n = own ? 3 : m.places; k < n; k++) {
            float x = own ? FRIEND[k * 3] : m.place[k * 3], y = own ? 0 : m.place[k * 3 + 1], z = own ? FRIEND[k * 3 + 2] : m.place[k * 3 + 2], far = Math.max(0.3f, len(x, 0, z)), go = smooth((t - 13 - 0.6f * k) / 6), left = smooth((t - 20 - k) / 8);
            if (go > 0 && left < 1) for (int o = 0; o < 2; o++) {
                for (int q = 0; q <= 15; q++) { float f = mix(left, go, q / 15f), w = 0.45f * sin(3.1416f * f) * (k % 2 == 0 ? 1 : -1), h = 0.12f + (y + 0.75f) * smooth((f - 0.45f) / 0.55f) + 0.06f * sin(f * 9 + t * 0.2f) * sin(3.1416f * f); m.point(x * mix(0.28f, 1, f) + z / far * w, h, z * mix(0.28f, 1, f) - x / far * w, (o == 0 ? 0.15f : 0.045f) * sin(3.1416f * (0.04f + 0.92f * q / 15f)), alpha(o == 0 ? BERRY : 0xFFFF7060, o == 0 ? 0.55f : 0.9f)); }
                m.ribbon(o == 0 ? SOFT : RIBBON, true, o == 0 ? 0 : 3, o == 0 ? 0.5f : -t * 0.12f);
            }
            wreath(m, x, y, z, t - 17 - 0.6f * k, k + 1);
        }
    }
    private static final float[] FRIEND = {-2.8f, 0, 1.6f, 2.6f, 0, 2.4f, 1.6f, 0, -2.6f};

    private static void wreath(MagicMesh m, float x, float y, float z, float u, int k) {
        float pen = ease(u / 8), in = smooth((u - 15) / 8), gone = clamp((u - 18) / 6);
        if (u <= 0 || gone >= 1) return;
        float r = mix(mix(0.95f, 0.64f, smooth(u / 9)), 0.30f, in), h = y + 0.98f + 0.05f * sin(u * 0.3f + k), a0 = k * 1.7f - 0.05f * u;
        for (int s = 0; s < 2; s++) {
            int n = 16;
            for (int q = 0; q <= n; q++) { float f = q / (float) n * pen * 1.04f, a = a0 + TAU * f, w = a * 5 + s * 3.1416f; knot(x + cos(a) * (r + 0.05f * cos(w)), h + 0.055f * sin(w) + 0.02f * s, z + sin(a) * (r + 0.05f * cos(w)), (s == 0 ? 0.045f : 0.032f) * (0.25f + 0.75f * smooth((pen * 1.04f - f) * 8 + (pen > 0.98f ? 1 : 0))) * (1 - 0.9f * gone)); }
            grow(m, s == 0 ? BARK : SHOOT, 3, 0, 0.9f * in, GOLD, 1 - gone);
        }
        for (int i = 0; i < 12; i++) {
            float f = (i + 0.5f) / 12, e = clamp((pen * 1.04f - f) * 7), a = a0 + TAU * f, c = cos(a), d = sin(a);
            if (e <= 0) continue;
            e = e < 1 ? smooth(e) * 1.2f : 1;
            if (i % 2 == 0) put(m, ThornbowModels.LEAF, x + c * r, h, z + d * r, c + d * 0.7f, i % 4 == 0 ? 0.75f : -0.35f, d - c * 0.7f, i, 0.30f * e * (1 - 0.6f * in), -9, 99, 0.85f * in, GOLD, gone);
            else for (int j = 0; j < (i % 4 == 1 ? 2 : 1); j++) card(m, 0, 208, 16, 16, x + c * (r + 0.09f) - d * 0.07f * (2 * j - 1), h + 0.05f - 0.09f * j, z + d * (r + 0.09f) + c * 0.07f * (2 * j - 1), 0.068f * e * (1 - 0.5f * in), 0, shade(blend(0xFFFFFFFF, 0xFFFFA070, 0.85f * in), 0.92f, 0.62f * (1 - gone)));
        }
        float glow = span(u, 1, 7, 12, 23), sinks = span(u, 14, 18, 19, 24);
        m.halo(x, h, z, 0.45f, 1.25f, alpha(blend(BERRY, GOLD, 0.2f + 0.6f * in), 0.42f * glow));
        if (sinks > 0) { for (int q = 0; q <= 18; q++) { float a = TAU * q / 18; m.point(x + cos(a) * r, h, z + sin(a) * r, 0.05f, alpha(GOLD, 0.9f * sinks)); } m.ribbon(RIBBON, true, 3, u * 0.05f); }
        if (sinks > 0) {
            m.light(x, h, z, 1.15f * sinks, blend(GOLD, BERRY, 0.25f), 0.75f * sinks);
            for (int i = 0; i < 6; i++) { float a = i * 1.047f + k, e = clamp((u - 14 - 0.5f * i) / 7); if (e > 0 && e < 1) m.streak(LICK, true, x + cos(a) * 0.42f, y + 0.5f + 1.3f * e, z + sin(a) * 0.42f, 0, 0.32f, 0, 0.075f, alpha(BERRY, sin(3.1416f * e) * 0.5f), alpha(GOLD, sin(3.1416f * e))); }
        }
    }
}
