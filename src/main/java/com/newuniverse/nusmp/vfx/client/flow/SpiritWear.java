package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** What {@link SpiritForms} draws, on the joints of {@link SpiritFigure#AT}: no game in here. x ahead, y up from the feet, z to the right, in blocks. Render thread only, nothing is made while it draws. */
final class SpiritWear {
    private SpiritWear() {}

    static final int ZEPHYR = 0, BOREAS = 1, EUROS = 2, NOTOS = 3, SAINT = 4, FORMS = 5;
    /** The number of the armour's own sheet in the mesh; it is no picture of {@link MagicMesh#NAMES}. */
    static final int SHEET = Short.MAX_VALUE;
    private static final float PI = 3.1416f, TAU = 6.2832f;
    private static final SpiritFigure[] NEAR = read(""), FAR = read("_far");
    private static final SpiritFigure HALF = new SpiritFigure("spirit_crown_half"), HALF_FAR = new SpiritFigure("spirit_crown_half_far"), RING = new SpiritFigure("spirit_crown_ring"), RING_FAR = new SpiritFigure("spirit_crown_ring_far"), CROSS = new SpiritFigure("spirit_cross");
    private static SpiritFigure[] read(String far) { String[] n = {"zephyr", "boreas", "euros", "notos", "saint"}; SpiritFigure[] f = new SpiritFigure[FORMS]; for (int i = 0; i < FORMS; i++) f[i] = new SpiritFigure("wind_" + n[i] + "_armour" + far); return f; }
    /** The greens of each form: shade, body, rim, vein, the light round it, the deep tone of its plates. */
    private static final int[][] HUE = {{0xFF50BE5A, 0xFFA4EA90, 0xFFECFFD8, 0xFF2F9644, 0xFF74F06C, 0xFF6CCB66}, {0xFF2C7F3C, 0xFF86C866, 0xFFF2FFD2, 0xFF1A5A2C, 0xFF7ED058, 0xFF5CB85E}, {0xFF3C8420, 0xFF8CCB48, 0xFFF2FFC6, 0xFF245C12, 0xFF98E850, 0xFF7CC048}, {0xFF14705A, 0xFF4CBC94, 0xFFE0FFF2, 0xFF0A4C3C, 0xFF3FD8A8, 0xFF4CC49C}, {0xFF50BE5A, 0xFFA4EA90, 0xFFECFFD8, 0xFF2F9644, 0xFF74F06C, 0xFF6CCB66}};
    private static int low, body, rim, vein, halo;
    private static final float[] q = new float[3];
    private static float run, air;

    /** The whole of it. {@code lean} how far the body leans forward (sneaking). */
    static void body(MagicMesh m, int form, float t, float up, float end, float runs, float flies, float lean, boolean far) {
        int[] h = HUE[form]; low = h[0]; body = h[1]; rim = h[2]; vein = h[3]; halo = h[4]; run = clamp(runs); air = clamp(flies);
        float from = end <= 0 ? -99 : 4.6f * end * end - 0.3f, to = up >= 1 ? 99 : 4.6f * up * up - 0.2f, beat = t * 0.13f, breath = 0.9f + 0.1f * sin(t * 0.16f), there = smooth(up * 2) * (1 - end), wing = smooth((up - 0.55f) / 0.45f) * (1 - smooth(end * 2.2f - 0.6f)), spread = 0.88f + 0.12f * Math.max(run, air);
        SpiritFigure f = far ? FAR[form] : NEAR[form];
        joints(f, t, lean, spread);
        f.draw(m, SHEET, -1, -1, from, to, beat, breath, h[5]);
        if (form == SAINT) { SpiritFigure under = far ? FAR[ZEPHYR] : NEAR[ZEPHYR]; joints(under, t, lean, spread); under.draw(m, SHEET, -1, -1, from, to, beat, breath, h[5]); }
        if (form == ZEPHYR) (far ? HALF_FAR : HALF).draw(m, SHEET, -1, SpiritFigure.HEAD, from, to, beat, 0.8f * breath, h[5]);
        if (form == BOREAS || form == SAINT) (far ? RING_FAR : RING).draw(m, SHEET, -1, SpiritFigure.HEAD, from, to, beat, 0.8f * breath, h[5]);
        for (int k = 0, n = form == NOTOS ? 4 : form == ZEPHYR ? 1 : 2; k < n; k++) sail(m, form, k, t, spread, wing, far);
        chest(0, 20, 0);
        if (far) { m.sprite(SOFT, true, q[0] - 0.2f, q[1], q[2], 1.2f, 0, alpha(halo, 0.30f * there)); return; }
        float side = form == ZEPHYR ? 0.22f : 0;
        m.sprite(SOFT, true, q[0] - 0.25f, q[1], q[2] - side, 1.05f, 0, alpha(halo, 0.15f * there));
        place(SpiritFigure.HEAD, 0, 30, 0); m.sprite(SOFT, true, q[0] - 0.2f, q[1], q[2] - side / 2, 0.55f, 0, alpha(halo, 0.20f * there));
        if (form == NOTOS) skirt(m, t, there);
        wisps(m, form, t, there);
    }

    /** One arm's armour as modelled. */
    static void sleeve(MagicMesh m, int form, boolean right, float t) {
        if (form == ZEPHYR && right) return;
        int j = right ? SpiritFigure.ARM_R : SpiritFigure.ARM_L; float glow = 0.9f + 0.1f * sin(t * 0.16f);
        NEAR[form].draw(m, SHEET, j, -1, -99, 99, t * 0.13f, glow, HUE[form][5]);
        if (form == SAINT) NEAR[ZEPHYR].draw(m, SHEET, j, -1, -99, 99, t * 0.13f, glow, HUE[form][5]);
    }

    /** What the player model has no part for: the cape streams with his speed, its hem follows late, the roots of the wings open and beat. */
    private static void joints(SpiritFigure f, float t, float lean, float spread) {
        float c = 0.12f + 0.75f * run, w = 0.10f * sin(t * 0.25f) + 0.05f * sin(t * 0.6f), shut = 1 - spread, beat = beat(t);
        f.hang(SpiritFigure.CAPE, SpiritFigure.CHEST, c + w - 0.5f * lean, 0, 0.04f * sin(t * 0.2f)); f.hang(SpiritFigure.HEM, SpiritFigure.CAPE, c * 0.5f + 0.16f * sin(t * 0.25f - 1.2f), 0, 0.10f * sin(t * 0.2f - 1));
        for (int k = 0; k < 2; k++) { int g = k == 0 ? 1 : -1, j = SpiritFigure.WING + 2 * k; f.hang(j, SpiritFigure.CHEST, 0, g * (0.30f + 0.55f * shut), g * (0.10f + 0.40f * shut + beat)); f.hang(j + 1, j, 0, g * (0.05f + 0.10f * shut), g * (0.42f - 2.45f * shut + 0.5f * beat)); }
    }
    /** The beat of the wings: hardly there on the ground, full strokes in the air. */
    private static float beat(float t) { return 0.04f * sin(t * 0.13f) * (1 - air) + 0.42f * air * sin(t * 0.42f); }

    /** A place on a part (pixels as modelled) to where it is now. */
    private static void place(int joint, float x, float y, float z) { int o = joint * 12; float[] a = SpiritFigure.AT; q[2] = -(a[o] * x + a[o + 1] * y + a[o + 2] * z + a[o + 3]) / 16; q[1] = (a[o + 4] * x + a[o + 5] * y + a[o + 6] * z + a[o + 7]) / 16; q[0] = (a[o + 8] * x + a[o + 9] * y + a[o + 10] * z + a[o + 11]) / 16; }
    private static void chest(float x, float y, float z) { place(SpiritFigure.CHEST, x, y, z); }

    /**
     * A wing: one great sail of wind, thin and curved like the wing of a dragonfly, with a bright upper rim and a trailing edge of long feathers. Notos carries the same wind broad and heavy: two shells down his back (0, 1), two over his shoulders (2, 3).
     * {@code u} 0..1 from the root to the tip, {@code v} -1..1 from the trailing edge to the rim.
     */
    private static void sailAt(int form, int k, float u, float v, float s, float t, float on, float thick) {
        float g = k % 2 == 0 ? 1 : -1;
        if (form == NOTOS && k < 2) { float half = 7.6f * (float) Math.pow(sin(PI * (0.14f + 0.78f * u)), 0.55) * on, l = 27 * on * u; chest(g * (6.6f + 2.2f * u - v * half), 27.5f - l + 1.5f * v * v, -5.4f - 3.0f * (1 - v * v) - (3.0f + 6 * run) * u * u + thick + 0.35f * sin(t * 0.15f - 3 * u + k)); return; }
        if (form == NOTOS) { float a = -0.25f + 2.15f * u * on, w = (5.6f + 1.6f * sin(PI * u)) * on; chest(g * (3.6f + sin(a) * 8.6f), 20.2f + cos(a) * 7.4f - 1.9f * v * v - thick, v * w + 0.25f * sin(t * 0.15f + 4 * u)); return; }
        float late = 0.42f * air * (sin(t * 0.42f - 1.1f * u) - sin(t * 0.42f)) * u, up = mix(1.16f, 0.72f, s) + beat(t) + late, l = mix(33, 41, s) * on * u, bend = -0.42f * u * u, a = up + bend + 0.03f * sin(t * 0.3f - 3 * u) * u, half = mix(8.2f, 11.5f, s) * on * (0.13f * (1 - u) + 1.32f * (float) Math.pow(u, 0.85f) * (float) Math.sqrt(1 - u * u));
        chest(g * (2.6f + cos(a) * l - sin(a) * v * half), 21 + sin(a) * l + cos(a) * v * half, -3.4f - mix(15, 8, s) * u - 5 * u * u * run + 2.4f * v * v - thick * (1 - v * v) + 0.7f * sin(t * 0.22f - 4 * u + v));
    }

    private static void sail(MagicMesh m, int form, int k, float t, float s, float on, boolean far) {
        if (on <= 0.01f) return;
        boolean heavy = form == NOTOS; float shine = 0.9f + 0.1f * sin(t * 0.16f + k); int cells = far ? 3 : 8, wide = far ? 1 : 2;
        if (!far && (form == ZEPHYR || form == SAINT)) { float g = k == 0 ? 1 : -1; for (int j = 0; j < 2; j++) { place(SpiritFigure.WING + 2 * k + j, g * (8 + 9 * j), 21 + 2 * j, -4); m.sprite(SOFT, true, q[0], q[1], q[2], (0.85f + 0.2f * j) * on, 0, alpha(halo, 0.16f * shine)); } }
        else if (!far) { for (int j = 0; j <= 5; j++) for (int c = -1; c <= 1; c++) { sailAt(form, k, j / 5f, c * 1.45f, s, t, on, 0); m.node(q[0], q[1], q[2], 0.5f, 0.5f + 0.5f * c, alpha(halo, 0.30f * shine * smooth(j * 0.8f))); } m.net(SOFT, true, 3); }      // the air shines round it
        if (form != ZEPHYR && form != SAINT) {                                              // those two have real feathers, they are part of the armour
        for (int j = 0; j <= cells; j++) for (int c = -wide; c <= wide; c++) { float u = j / (float) cells, v = c / (float) wide, g = 0.5f + 0.5f * sin(5 * u - 2.2f * v - t * 0.17f); sailAt(form, k, u, v * 0.98f, s, t, on, 0.6f); m.node(q[0], q[1], q[2], 0.5f, 0.5f + 0.05f * c, alpha(blend(blend(low, body, clamp(0.10f + 0.80f * u * (heavy ? 1 - 0.6f * u : 1) + 0.25f * v)), rim, 0.14f * g * g), (heavy ? 0.90f : 0.84f) * smooth(on * 2))); }
        m.net(SOFT, false, 2 * wide + 1);
        for (int e = 0; e < (heavy ? 2 : 1); e++) { int n = far ? 3 : heavy ? 7 : 9; for (int j = 0; j <= n; j++) { sailAt(form, k, j / (float) n, e == 0 ? 1 : -1, s, t, on, 0.8f); m.point(q[0], q[1], q[2], (heavy ? 0.045f : 0.036f) * on * (0.45f + sin(PI * j / n)), rim); } m.ribbon(SOFT, false, 0, 0.5f); }      // the bright rim
        if (heavy) { int n = far ? 2 : 4; for (int j = 0; j <= n; j++) { sailAt(form, k, 1, 1 - 2f * j / n, s, t, on, 0.8f); m.point(q[0], q[1], q[2], 0.045f * on, rim); } m.ribbon(SOFT, false, 0, 0.5f); }
        if (far) return;
        for (int i = 0, n = heavy ? 4 : FEATHERS[form]; i < n; i++) {                       // the feathers of the trailing edge, a dark line between each two
            float u0 = heavy ? 0.45f + 0.5f * i / n : 0.16f + 0.76f * i / (n - 1f), sway = 0.02f * sin(t * 0.25f + i);
            for (int o = 0; o < (heavy ? 1 : 2); o++) { for (int j = 0; j <= 3; j++) { float f = j / 3f; sailAt(form, k, Math.min(0.995f, u0 + 0.075f * f + sway * f + (o == 0 ? 0 : 0.034f)), mix(o == 0 ? -0.10f : 0.25f, o == 0 ? -1.38f : -0.98f, f), s, t, on, 1.0f + 0.4f * o); m.point(q[0], q[1], q[2], (o == 0 ? 0.105f * (1 - 0.92f * f * f) * (0.4f + 0.8f * f * (2 - f)) : 0.022f) * on, alpha(o == 0 ? blend(i % 2 == 0 ? low : body, rim, f * f * 0.75f) : vein, o == 0 ? smooth(f * 3 + 0.1f) : 0.85f * smooth(f * 4))); } m.ribbon(SOFT, false, 0, 0.5f); }
        }
        for (int i = 0, n = heavy ? 2 : STREAKS[form]; i < n; i++) { float v = 0.80f - 1.5f * i / n, head = frac(t * (0.022f + 0.012f * rnd(i + 9 * k, 351)) + rnd(i, 352 + k)) * 1.35f; for (int j = 0; j <= 4; j++) { float u = clamp(head - 0.42f * (1 - j / 4f)); sailAt(form, k, Math.max(0.03f, Math.min(0.97f, u)), v * (0.6f + 0.4f * u) + 0.04f * sin(9 * u + i), s, t, on, 1.5f); m.point(q[0], q[1], q[2], (i % 2 == 0 ? 0.030f : 0.022f) * on * sin(PI * (0.06f + 0.88f * j / 4f)), alpha(i % 2 == 0 ? rim : vein, 0.95f * smooth(5 * (1.35f - head)))); } m.ribbon(SOFT, false, 0, 0.5f); }      // streaks that run out through it
        }
        if (far || form != ZEPHYR) return;
        sailAt(form, k, 0.72f, -1.75f, s, t + 2, on, 0); float x = q[0], y = q[1] + 0.05f * sin(t * 0.12f), z = q[2];                       // the long cross that hangs at the wing
        SpiritFigure.set(CROSS_AT, 0, 0, 0, -z * 16, y * 16, x * 16, 0.10f * sin(t * 0.1f), 0.25f * sin(t * 0.07f), 0.45f + 0.06f * sin(t * 0.09f)); for (int i = CROSS_AT * 12; i < CROSS_AT * 12 + 12; i++) if (i % 4 != 3) SpiritFigure.AT[i] *= 0.93f * on;
        CROSS.draw(m, SHEET, -1, CROSS_AT, -99, 99, t * 0.13f, 1.1f, HUE[form][5]); m.sprite(SOFT, true, x, y, z, 0.42f * on, 0, alpha(halo, 0.35f * shine));
    }
    /** The last joint is free again when the wings of the armour are drawn. */
    private static final int CROSS_AT = SpiritFigure.JOINTS - 1;
    private static final int[] FEATHERS = {9, 5, 7, 0, 7}, STREAKS = {6, 3, 3, 0, 3};

    /** Loose wind off the shoulder, the forearm and the hem: it never stops, and there is little of it. */
    private static void wisps(MagicMesh m, int form, float t, float on) {
        for (int i = 0, n = form == ZEPHYR ? 7 : 4; i < n; i++) {
            float life = frac(t * (0.035f + 0.025f * rnd(i, 371)) + rnd(i, 372)), g = form != ZEPHYR && i % 2 == 1 ? -1 : 1, l = 0.35f + 0.55f * rnd(i, 376); int w = i % 4;
            if (w == 0) chest(g * (5 + 3 * rnd(i, 373)), 24, -1.5f); else if (w == 1) place(g > 0 ? SpiritFigure.ARM_L : SpiritFigure.ARM_R, g * 6, 22 - 10 * (0.4f + 0.6f * rnd(i, 374)), 0); else place(SpiritFigure.CAPE, g * 5 * rnd(i, 375), 9, -5);
            float x = q[0], y = q[1], z = q[2];
            for (int j = 0; j <= 4; j++) { float f = j / 4f, d = life * 0.45f + l * f; m.point(x - d * (0.9f + 0.7f * run), y + (w < 2 ? 0.45f : 0.10f) * d + 0.07f * sin(f * 6 + i + t * 0.3f) * (0.3f + f), z + 0.10f * sin(f * 4 + t * 0.2f + 2 * i) * f, (0.030f + 0.045f * rnd(i, 377)) * sin(PI * (0.10f + 0.86f * f)), alpha(i % 3 == 0 ? rim : i % 3 == 1 ? low : body, 0.75f * on * sin(PI * life))); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
    }

    /** Notos: heavy bands of wind that turn slowly round his legs and carry him. */
    private static void skirt(MagicMesh m, float t, float on) {
        for (int i = 0; i < 6; i++) { for (int j = 0; j <= 7; j++) { float f = j / 7f, a = TAU * i / 6 + t * (0.05f + 0.01f * (i % 2)) + 1.7f * f, y = 11.5f - 2.3f * i + 1.2f * sin(4 * f + i), r = 6.4f + 0.34f * (12 - y) + 0.6f * sin(3 * a); chest(sin(a) * r, y, cos(a) * r - 0.3f); m.point(q[0], Math.max(0.04f, q[1]), q[2], (i % 3 == 0 ? 0.075f : i % 3 == 1 ? 0.020f : 0.045f) * sin(PI * (0.05f + 0.9f * f)), alpha(i % 3 == 0 ? low : i % 3 == 1 ? rim : vein, 0.72f * on)); } m.ribbon(SOFT, false, 0, 0.5f); }
    }
}
