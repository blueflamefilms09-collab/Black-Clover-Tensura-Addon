package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.ThunderAwakening.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Cat Reflex: the blow finds only her shadow. She sways aside, the blow cuts the shadow that stayed ({@link #CUT}), it pours down like ink and lands on four paws as a small black cat ({@link #LAND}); that one looks at the foe, runs round her and slips into
 * her own shadow, wherever she is by then. No lightning: this is the first rank. Stage: the feet she dodged from at 0, the foe ahead (+z). No allocation per frame, no Minecraft class.
 */
final class CatReflex {
    static final float CUT = 2, LAND = 9.5f, RUN = 13.5f, HOME = 21, TICKS = 25;
    /** Set before {@link #draw}: to which side the shadow stands (she sways the other way), and how far off the foe is. */
    static float side = 1, foe = 2.2f;
    /** Set before {@link #draw}: the ground under the small cat's landing ({@code landed} false: none near), and where her feet are now. */
    static float floor, homeX, homeY, homeZ;
    static boolean landed = true;
    /** Where the shadow and where the small cat stand, by {@link #stand}. */
    static float sx, sz, cx, cz;
    private static final float[] V = new float[10];
    private CatReflex() {}

    /** How far she is bent aside, 0..1. */
    static float sway(float t) { return span(t, -0.3f, 1.6f, 5, 10); }

    /** Beside her, or in your own eyes ahead and aside, so that you still see the foe; {@code room} 0..1 draws both in where a wall is near. */
    static void stand(boolean own, float room) {
        sx = side * (own ? 0.95f : 0.22f) * room; sz = (own ? Math.min(1.7f, foe * 0.7f) : 0.42f) * room; cx = side * (own ? 1.25f : 0.75f) * room; cz = (own ? Math.min(2.7f, foe + 0.4f) : 0.95f) * room;
    }

    /** {@link #stand} comes first. */
    static void draw(MagicMesh m, float t) {
        if (t < 0 || t >= TICKS) return;
        twin(m, t);
        cut(m, t);
        ink(m, t);
        cat(m, t);
    }

    // ------------------------------------------------------------------ the shadow that takes the blow
    /** Half its outline from the feet up: how high, how wide. */
    private static final float[][] LOW = {{0, 0.17f}, {0.10f, 0.22f}, {0.40f, 0.20f}, {0.72f, 0.25f}, {0.76f, 0.40f}, {1.02f, 0.44f}}, TOP = {{1.02f, 0.44f}, {1.30f, 0.43f}, {1.41f, 0.34f}, {1.45f, 0.20f}, {1.50f, 0.25f}, {1.76f, 0.26f}, {1.86f, 0.20f}};
    private static float ox, oy, oz;
    /** A point of the shadow: {@code w} across, {@code y} up; the halves slide apart along the cut, then both run down into one drop. */
    private static void at(float t, boolean top, float w, float y, boolean seam) {
        float open = ease((t - CUT) / 4), pour = smooth((t - 4) / 3.6f), lag = clamp(pour * (top ? 1.15f : 1));
        if (seam) y += 0.32f * w * side;
        if (top) { float a = 0.30f * open * side, dy = y - 1.02f; w += 0.26f * open * side + dy * sin(a); y = 1.02f + 0.08f * open + dy * cos(a) - w * sin(a) * 0.5f; } else w -= 0.10f * open * side * y;
        w = (w + 0.05f * pour * sin(y * 7 + t * 1.3f)) * (1 - 0.86f * lag); y = mix(y, floor + 0.55f + 0.22f * (y - 0.9f), lag);
        ox = mix(sx, cx, lag) + V[3] * w; oy = y; oz = mix(sz, cz, lag) + V[5] * w;
    }
    private static void twin(MagicMesh m, float t) {
        float on = clamp(t * 1.5f + 0.2f) * (1 - smooth((t - 6.6f) / 1.4f));
        if (on <= 0) return;
        m.facing(sx, 1, sz, V);
        m.sprite(SOFT, true, sx - V[0] * 0.35f, 1, sz - V[2] * 0.35f, 1.25f, 0, alpha(VIOLET, 0.16f * on * (1 - smooth((t - 4) / 3))));
        for (int half = 0; half < 2; half++) {
            boolean top = half == 1; float[][] c = top ? TOP : LOW; int seam = top ? 0 : c.length - 1;
            for (int i = 0; i < c.length; i++) for (int s = -1; s <= 1; s++) { at(t, top, c[i][1] * s, c[i][0], i == seam); m.node(ox, oy, oz, 0.5f, 0.5f, alpha(NIGHT, 0.93f * on)); }
            m.net(SOFT, false, 3);
            for (int s = -1; s <= 1; s += 2) {
                for (int i = 0; i < c.length; i++) { at(t, top, c[i][1] * s, c[i][0], i == seam); m.point(ox, oy, oz, 0.05f + 0.02f * sin(i * 2.3f + t * 0.8f), alpha(VIOLET, 0.75f * on)); }
                m.ribbon(FLAME, true, 2, -t * 0.09f);
                if (!top) continue;
                for (int k = 0; k < 2; k++) for (int j = 0; j < 2; j++) { at(t, true, s * (k == 0 ? j == 0 ? 0.06f : 0.24f : 0.19f), 1.80f + 0.26f * k, false); m.node(ox, oy, oz, 0.5f, 0.5f, alpha(NIGHT, 0.93f * on)); }      // ears
                m.net(SOFT, false, 2);
                for (int k = 0; k < 3; k++) { at(t, true, s * (k == 0 ? 0.06f : k == 1 ? 0.19f : 0.24f), k == 1 ? 2.06f : 1.80f, false); m.point(ox, oy, oz, 0.035f, alpha(VIOLET, 0.7f * on)); }
                m.ribbon(FLAME, true, 1, -t * 0.09f);
            }
        }
        float edge = span(t, CUT, CUT + 0.6f, CUT + 2, CUT + 4.5f);                              // both lips of the cut glow
        if (edge > 0) for (int half = 0; half < 2; half++) { for (int i = 0; i < 5; i++) { float w = 0.44f * (i / 2f - 1); at(t, half == 1, w, 1.02f, true); m.point(ox, oy, oz, 0.035f * (1 - Math.abs(w)), alpha(HOT, edge)); } m.ribbon(STREAK, true, 1, 0); }
    }
    /** The blow itself: one long thin arc of steel light, from the foe's side through the shadow. */
    private static void cut(MagicMesh m, float t) {
        float to = ease((t - CUT + 1) / 1.8f), from = smooth((t - CUT) / 3), on = 1 - smooth((t - CUT - 0.5f) / 3);
        if (to <= from || on <= 0) return;
        m.facing(sx, 1, sz, V);
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i <= 12; i++) { float f = mix(from, to, i / 12f), w = (2 * f - 1) * 1.05f, b = 0.30f * (1 - w * w); m.point(sx + V[3] * w + V[0] * (0.05f + b), 1.04f + 0.32f * w * side, sz + V[5] * w + V[2] * (0.05f + b), (pass == 0 ? 0.075f : 0.022f) * sin(PI * clamp(0.03f + 0.94f * i / 12f)), pass == 0 ? alpha(LILAC, 0.8f * on) : alpha(0xFFFFFFFF, on)); }
            m.ribbon(STREAK, true, 1, 0);
        }
    }
    /** Ink out of the cut and along with the fall. */
    private static void ink(MagicMesh m, float t) {
        for (int i = 0, n = m.some(14, 5); i < n; i++) {
            float q = (t - CUT - 0.4f - 3 * rnd(i, 3)) / 4.5f; if (q <= 0 || q >= 1) continue;
            float a = TAU * rnd(i, 4), r = 0.75f * sin(PI * q) * (0.3f + rnd(i, 5)), x = mix(sx, cx, smooth(q)) + cos(a) * r, z = mix(sz, cz, smooth(q)) + sin(a) * r * 0.5f, y = mix(1.05f + 0.5f * (rnd(i, 6) - 0.4f), floor + 0.30f, q * q) + 0.35f * sin(PI * q);
            m.streak(SOFT, false, x, y, z, 0.10f * cos(a), 0.16f - 0.5f * q, 0.1f * sin(a), 0.055f, alpha(NIGHT, 0.4f), alpha(NIGHT, 1 - q * q * q));
            if (i % 3 == 0) m.sprite(SOFT, true, x, y, z, 0.12f, 0, alpha(VIOLET, 0.5f * (1 - q)));
        }
    }

    // ------------------------------------------------------------------ the small cat
    static final float SIZE = 0.92f;
    /** Legs (side, then hip, knee, paw: along, high): standing, stretched, gathered. */
    private static final float[][] STAND = {{0.07f, 0.17f, 0, 0.19f, -0.20f, 0.18f, -0.40f}, {-0.07f, 0.14f, 0, 0.14f, -0.20f, 0.13f, -0.40f}, {0.07f, -0.28f, 0, -0.33f, -0.18f, -0.28f, -0.40f}, {-0.07f, -0.25f, 0, -0.38f, -0.18f, -0.34f, -0.40f}};
    private static final float[][] FAR = {{0.07f, 0.17f, 0, 0.34f, -0.12f, 0.56f, -0.10f}, {-0.07f, 0.14f, 0, 0.27f, -0.18f, 0.46f, -0.20f}, {0.07f, -0.28f, 0, -0.46f, -0.14f, -0.70f, -0.12f}, {-0.07f, -0.25f, 0, -0.40f, -0.19f, -0.60f, -0.22f}};
    private static final float[][] NEAR = {{0.07f, 0.17f, 0, 0.18f, -0.20f, 0.04f, -0.34f}, {-0.07f, 0.14f, 0, 0.12f, -0.21f, -0.04f, -0.34f}, {0.07f, -0.28f, 0, -0.12f, -0.17f, 0.02f, -0.34f}, {-0.07f, -0.25f, 0, -0.06f, -0.19f, 0.10f, -0.34f}};
    private static final float[][] BACK = {{-0.40f, 0.02f, 0.05f}, {-0.35f, 0.02f, 0.115f}, {-0.22f, 0.02f, 0.130f}, {-0.06f, 0.00f, 0.120f}, {0.10f, 0.01f, 0.130f}, {0.21f, 0.05f, 0.115f}, {0.30f, 0.13f, 0.085f}, {0.35f, 0.20f, 0.07f}};
    private static float px, py, pz, sn, cs, tp, tc, big;
    private static void set(float side, float along, float up) { float l = (along * tc - up * tp) * big, u = (up * tc + along * tp) * big, s = side * big; ox = px + sn * l + cs * s; oy = py + u; oz = pz + cs * l - sn * s; }
    private static final float[] HALF = new float[24];
    private static int row(int n, float side, float along, float up, float half) { set(side, along, up); X[n] = ox; Y[n] = oy; Z[n] = oz; HALF[n] = half * big; return n + 1; }
    /** A solid black limb through the n points of X, Y, Z that turns its breadth to you, with a thin glow outside its edges ({@code root} 0: a leg, none where it grows out of the body; 2: the back, only along the top and not under the head). */
    private static void limb(MagicMesh m, int n, int night, float rim, float root) {
        for (int pass = 0; pass < 3; pass++) {
            for (int i = 0; i < n; i++) {
                int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1); float tx = X[b] - X[a], ty = Y[b] - Y[a], tz = Z[b] - Z[a], wx = ty * V[2] - tz * V[1], wy = tz * V[0] - tx * V[2], wz = tx * V[1] - ty * V[0], l = HALF[i] / Math.max(1e-4f, (float) Math.sqrt(wx * wx + wy * wy + wz * wz));
                float from = pass == 0 ? -1 : pass == 1 ? 0.9f : -0.9f, to = pass == 0 ? 1 : pass == 1 ? 1.75f : -1.75f, on = rim * (root == 0 ? clamp((i - 1) / 2f) : root == 2 ? (wy * from > 0 ? 1 : 0) * clamp((n - 1 - i) / 2f) : 1);
                m.node(X[i] + wx * l * from, Y[i] + wy * l * from, Z[i] + wz * l * from, 0.5f, 0.5f, pass == 0 ? night : alpha(LILAC, on)); m.node(X[i] + wx * l * to, Y[i] + wy * l * to, Z[i] + wz * l * to, 0.5f, 0.5f, pass == 0 ? night : alpha(VIOLET, 0));
            }
            m.net(SOFT, pass > 0, 2);
        }
    }
    /** Where it runs: round her heels and in to her feet, which may have gone on. */
    private static void way(float u) { float a = (float) Math.atan2(cx, cz) + side * PI * 1.35f * u, r = mix((float) Math.sqrt(cx * cx + cz * cz), 0.12f, u * u * u); ox = sin(a) * r + homeX * smooth(u); oz = cos(a) * r + homeZ * smooth(u); }
    private static void cat(MagicMesh m, float t) {
        float born = smooth((t - 5.6f) / 2), sink = smooth((t - HOME) / 3), on = born;
        if (born <= 0 || sink >= 1) return;
        float fall = clamp((t - 5.6f) / (LAND - 5.6f)), run = clamp((t - RUN) / (HOME - RUN)), u = run * (0.35f + 0.65f * run), go = smooth((t - RUN) / 1.2f) * (1 - sink), squash = t < LAND ? 0 : (float) Math.exp(-(t - LAND) * 0.9f) * 0.14f;
        way(u); px = ox; pz = oz;
        float x = px, z = pz; way(Math.min(1, u + 0.02f)); float hx = ox - x, hz = oz - z, l = (float) Math.sqrt(hx * hx + hz * hz);
        float face = 0, turn = smooth((t - RUN + 1.2f) / 2);                                       // first towards the foe, then the way it runs
        if (l > 1e-5f) { float a = (float) Math.atan2(hx, hz); face = a * turn; }
        sn = sin(face); cs = cos(face);
        float g = frac((t - RUN) / 5), air = go * sin(PI * clamp(g * 1.3f)), k = smooth(air * 1.4f), spin = (1 - ease(fall)) * -2.6f;
        big = SIZE * (0.35f + 0.65f * born) * (1 - 0.55f * sink); tp = sin(spin + 0.22f * go * cos(PI * clamp(g * 1.3f)) * k); tc = cos(spin + 0.22f * go * cos(PI * clamp(g * 1.3f)) * k);
        float ground = mix(floor, homeY, smooth(u));
        py = ground + big * (0.42f - squash) + 0.75f * (1 - fall * fall) + 0.22f * air - 0.45f * sink;
        int night = alpha(NIGHT, on * (1 - sink * sink)); float rim = 0.55f * on * (1 - sink);
        m.facing(px, py, pz, V);
        int n = 0;
        for (int i = 0; i <= 9; i++) {                                                              // the tail: a question mark while it stands, streaming when it runs
            float f = i / 9f, up = mix(0.62f * f + 0.05f * sin(f * 6 + t * 0.5f), 0.10f + 0.16f * sin(f * 4 - t * 0.6f) * f, go), back = mix(0.10f * sin(f * PI) + 0.16f * f * f, 0.62f * f, go), wag = 0.10f * f * sin(t * 0.55f + f * 3) * (1 - go);
            n = row(n, wag, -0.38f - back, 0.05f + up, 0.042f - 0.012f * f);
        }
        limb(m, n, night, rim, 1);
        for (int i = 0; i < 4; i++) {
            float[] a = STAND[i], f = FAR[i], e = NEAR[i];
            float kx = mix(a[3], mix(e[3], f[3], k), go), ky = mix(a[4], mix(e[4], f[4], k), go), fx = mix(a[5], mix(e[5], f[5], k), go), fy = mix(a[6], mix(e[6], f[6], k), go);
            n = row(0, a[0], a[1], a[2] + 0.02f, 0.085f); n = row(n, a[0], (a[1] + kx) / 2, (a[2] + ky) / 2, 0.066f); n = row(n, a[0], kx, ky, 0.044f); n = row(n, a[0], fx, fy, 0.036f); n = row(n, a[0], fx + 0.07f, fy - 0.01f, 0.026f);
            limb(m, n, night, rim, 0);
        }
        n = 0; for (float[] b : BACK) n = row(n, 0, b[0], b[1] + 0.05f * (1 - k) * go * (1 - 6 * b[0] * b[0]), b[2] * 1.12f);
        limb(m, n, night, rim, 2);
        head(m, t, on * (1 - sink), night);
        if (!landed) return;
        float dark = smooth((t - LAND + 2) / 2) * (1 - smooth((t - HOME - 1) / 3));
        m.sign(SOFT, false, px, ground + 0.02f, pz, 0, 1, 0, 0.42f * big * 1.3f, 0, alpha(NIGHT, 0.55f * dark));
        if (t >= LAND) m.wave(cx, floor + 0.05f, cz, 0, 1, 0, 0.8f, clamp((t - LAND) / 5), alpha(VIOLET, 0.7f));
        if (t >= HOME - 0.5f) { float q = clamp((t - HOME + 0.5f) / 4); m.wave(homeX, homeY + 0.05f, homeZ, 0, 1, 0, 1.0f, q, alpha(VIOLET, 0.8f)); m.sign(SOFT, false, homeX, homeY + 0.025f, homeZ, 0, 1, 0, 0.9f * sin(PI * q), 0, alpha(NIGHT, 0.75f)); }
    }
    private static void spot(MagicMesh m, float x, float y, float z, float ex, float ey, int c) { m.node(x + V[3] * ex + V[6] * ey + V[0] * 0.01f, y + V[7] * ey + V[1] * 0.01f, z + V[5] * ex + V[8] * ey + V[2] * 0.01f, 0.5f, 0.5f, c); }
    private static void corner(MagicMesh m, float x, float y, float z, int i, float r, float far, int c) { float a = TAU * i / 12; spot(m, x, y, z, cos(a) * r * far * 1.08f, sin(a) * r * far * 0.92f, c); }
    /** A round head with two ears that always shows its shape to you; the eyes only when it looks your way. */
    private static void head(MagicMesh m, float t, float on, int night) {
        set(0, 0.42f, 0.25f); float hx = ox, hy = oy, hz = oz, r = 0.155f * big;
        m.facing(hx, hy, hz, V);
        float look = sn * V[0] + cs * V[2], turn = sn * V[3] + cs * V[5];                         // how much it faces you, and to which side of the picture
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i <= 12; i++) corner(m, hx, hy, hz, i, r, pass == 0 ? 0 : 0.92f, pass == 0 ? night : alpha(LILAC, 0.55f * on));
            for (int i = 0; i <= 12; i++) corner(m, hx, hy, hz, i, r, pass == 0 ? 1 : 1.3f, pass == 0 ? night : alpha(VIOLET, 0));
            m.net(SOFT, pass == 1, 13);
        }
        for (int s = -1; s <= 1; s += 2) {
            for (int q = 0; q < 2; q++) for (int j = 0; j < 2; j++) { float ex = r * (q == 0 ? s * (j == 0 ? 0.12f : 1.0f) : s * 0.80f + 0.1f * turn), ey = r * (q == 0 ? j == 0 ? 0.80f : 0.30f : 1.72f); spot(m, hx, hy, hz, ex, ey, night); }
            m.net(SOFT, false, 2);
            for (int k = 0; k < 3; k++) { float ex = r * (k == 0 ? s * 0.12f : k == 1 ? s * 0.80f + 0.1f * turn : s * 1.0f), ey = r * (k == 0 ? 0.80f : k == 1 ? 1.72f : 0.30f); m.point(hx + V[3] * ex + V[6] * ey, hy + V[7] * ey, hz + V[5] * ex + V[8] * ey, 0.016f * big, alpha(LILAC, 0.8f * on)); }
            m.ribbon(STREAK, true, 1, 0);
        }
        float seen = clamp(look * 2 + 1.1f), blink = 1 - span(t, LAND + 1.6f, LAND + 2, LAND + 2.2f, LAND + 2.7f);
        if (seen > 0) for (int s = -1; s <= 1; s += 2) {
            float ex = r * (0.42f * s * Math.max(0.35f, Math.abs(look)) + 0.55f * turn), ey = 0.05f * r;
            if (Math.abs(ex) > r * 0.95f) continue;
            m.sprite(SOFT, true, hx + V[3] * ex + V[0] * 0.05f, hy + ey + V[1] * 0.05f, hz + V[5] * ex + V[2] * 0.05f, 0.085f * big, 0, alpha(GOLD, 0.8f * on * seen * blink));
            for (int j = 0; j <= 4; j++) { float f = j / 2f - 1; m.point(hx + V[3] * (ex + 0.040f * big * f) + V[0] * 0.05f, hy + ey + 0.008f * big * f * s + V[1] * 0.05f, hz + V[5] * (ex + 0.040f * big * f) + V[2] * 0.05f, 0.028f * big * blink * (1 - f * f) + 0.001f, alpha(blend(GOLD, HOT, 0.3f), on * seen)); }
            m.ribbon(SOFT, true, 1, 0);
        }
    }
}
