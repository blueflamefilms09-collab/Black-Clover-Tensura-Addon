package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The magic of Ravenshot: shadow in dark plum with a violet edge and threads of old gold; the ravens, the feathers, the dead tree, the coin and the claw are firm things made in Blender ({@link RavenshotModels}).
 * Nothing is allocated while drawing. Render thread only.
 */
final class RavenshotMoves {
    private static final int VIOLET = 0xFFB478FF, DEEP = 0xFF6A2EC8, PLUM = 0xFF3A1A52, INK = 0xFF140A22, NIGHT = 0xFF07050F, GOLD = 0xFFF0C25A, OLD = 0xFFB07A22, PALE = 0xFFF0DCFF, DUST = 0xFF3C3446;
    private static final int KIT = KIT_RAVENSHOT, SIGN = SIGN_RAVENSHOT;
    private static final float TAU = 6.2832f;
    /** Where the arrow lies when the bow is fully drawn at the level: X, Y, and its point ({@code effects/ravens.py} poses hold bow and hand there). */
    private static final float X = 0.463f, Y = 1.43f, TIP = 1.05f;

    private RavenshotMoves() {}

    static final java.util.Set<String> MOVES = java.util.Set.of("ravenshot_unkindness_of_ravens", "ravenshot_black_quill", "ravenshot_thiefs_errand", "ravenshot_one_feather_falls", "ravenshot_dead_tree_roost", "ravenshot_folded_cloak", "ravenshot_shiny_thing");

    static boolean draw(String move, MagicMesh m, float t) {
        switch (move) {
            case "ravenshot_unkindness_of_ravens" -> unkindness(m, t);
            case "ravenshot_black_quill" -> quill(m, t);
            case "ravenshot_thiefs_errand" -> errand(m, t);
            case "ravenshot_one_feather_falls" -> feather(m, t);
            case "ravenshot_dead_tree_roost" -> tree(m, t);
            case "ravenshot_folded_cloak" -> cloak(m, t);
            case "ravenshot_shiny_thing" -> shiny(m, t);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ what all of them are made of
    private static final float[] A = new float[3], B = new float[3], N = new float[3], P = new float[3], O = new float[3];

    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
    private static void set(float x, float y, float z) { P[0] = x; P[1] = y; P[2] = z; }

    /** Two directions across a third, all of length 1: {@link #N} along it, {@link #A} level if it can be, {@link #B} = N x A. */
    private static void across(float x, float y, float z) {
        float l = Math.max(1e-6f, len(x, y, z));
        N[0] = x / l; N[1] = y / l; N[2] = z / l;
        float ax = N[2], az = -N[0], ay = 0, h = len(ax, 0, az);
        if (h < 0.05f) { ax = 1 - N[0] * N[0]; ay = -N[0] * N[1]; az = -N[0] * N[2]; h = len(ax, ay, az); }
        A[0] = ax / h; A[1] = ay / h; A[2] = az / h;
        B[0] = N[1] * A[2] - N[2] * A[1]; B[1] = N[2] * A[0] - N[0] * A[2]; B[2] = N[0] * A[1] - N[1] * A[0];
    }

    /** A model with its foot at a place, its y axis along a direction, turned by {@code turn} round it. */
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float dx, float dy, float dz, float turn, float scale, float from, float to, float hot, int light, float gone) {
        across(dx, dy, dz);
        float c = cos(turn), s = sin(turn);
        Props.thing(m, KIT, d, x, y, z, N[0], N[1], N[2], A[0] * c + B[0] * s, A[1] * c + B[1] * s, A[2] * c + B[2] * s, scale, from, to, 1, hot, light, gone);
    }
    /** Their arrow: its point at a place, flying along a direction. */
    private static void arrow(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float length, float gone) { put(m, RavenshotModels.ARROW, x, y, z, -dx, -dy, -dz, 0.4f, length / 1.25f, -9, 99, 0, 0, gone); }

    /** How the wings of the next bird stand: angle at the shoulder and at the wrist (up is more), and how far they are laid back. */
    private static float lift, bend, sweep;
    /** A wing beat: down fast and wide, up with the tips hanging. */
    private static void beat(float phase, float wide) { lift = 0.16f + 0.72f * wide * sin(phase); bend = -0.10f + 0.62f * wide * sin(phase - 1.1f); sweep = 0.10f + 0.16f * wide * (1 + sin(phase + 1.4f)); }

    /** A raven, its breast at a place, flying along a direction, leaning into its turn by {@code roll}: {@code near} = the whole one (up to 120 faces), else the small one of the swarm (up to 15). The wings as {@link #beat} left them. */
    private static void raven(MagicMesh m, boolean near, float x, float y, float z, float fx, float fy, float fz, float roll, float s, float hot, int light, float gone) {
        if (s < 0.02f || gone >= 1) return;
        across(fx, fy, fz);
        float c = cos(roll), e = sin(roll), Fx = N[0], Fy = N[1], Fz = N[2], sx = A[0] * c + B[0] * e, sy = A[1] * c + B[1] * e, sz = A[2] * c + B[2] * e, ux = B[0] * c - A[0] * e, uy = B[1] * c - A[1] * e, uz = B[2] * c - A[2] * e;
        // the body's own up is forward x side
        Props.thing(m, KIT, near ? RavenshotModels.RAVEN : RavenshotModels.FLOCK, x, y, z, ux, uy, uz, sx, sy, sz, s, -9, 99, 1, hot, light, gone);
        float cw = cos(sweep), sw = sin(sweep);
        for (int k = 1; k >= -1; k -= 2) {
            float px = x + (sx * 0.09f * k + ux * 0.055f + Fx * 0.08f) * s, py = y + (sy * 0.09f * k + uy * 0.055f + Fy * 0.08f) * s, pz = z + (sz * 0.09f * k + uz * 0.055f + Fz * 0.08f) * s, g = lift;
            for (int j = 0; j < 2; j++) {
                float a = cos(g), b = sin(g) * k, Sx = sx * a + ux * b, Sy = sy * a + uy * b, Sz = sz * a + uz * b, Ux = ux * a - sx * b, Uy = uy * a - sy * b, Uz = uz * a - sz * b, q = (j == 0 ? sw : sin(sweep * 2.2f)) * k, w = j == 0 ? cw : cos(sweep * 2.2f);
                float Tx = Sx * w - Fx * q, Ty = Sy * w - Fy * q, Tz = Sz * w - Fz * q;
                Props.thing(m, KIT, near ? k > 0 ? j == 0 ? RavenshotModels.WING_L : RavenshotModels.TIP_L : j == 0 ? RavenshotModels.WING_R : RavenshotModels.TIP_R : k > 0 ? j == 0 ? RavenshotModels.FLAP_L : RavenshotModels.FLIP_L : j == 0 ? RavenshotModels.FLAP_R : RavenshotModels.FLIP_R,
                        px, py, pz, Ux, Uy, Uz, Tx, Ty, Tz, s, -9, 99, 1, hot, light, gone);
                px += Tx * 0.415f * k * s; py += Ty * 0.415f * k * s; pz += Tz * 0.415f * k * s; g += bend;
            }
        }
    }

    /** A band of shadow or light that swims along a line, from {@code z0} to {@code z1}; {@code k} picks its own way round the line, {@code wide} how far it strays. */
    private static void current(MagicMesh m, int tex, boolean light, float x, float y, float z0, float z1, int k, float t, float wide, float half, int c, float on) {
        int n = m.some(20, 10);
        if (z1 - z0 < 0.3f || on < 0.02f) return;
        for (int q = 0; q <= n; q++) {
            float f = q / (float) n, z = mix(z0, z1, f), w = wide * (0.45f + 0.55f * smooth((z - z0) / 5)), a = k * 2.4f;
            m.point(x + w * (0.75f * cos(a) + 0.34f * sin(z * 0.52f - t * 0.30f + k * 1.9f)), y + w * (0.55f * sin(a) + 0.30f * sin(z * 0.43f - t * 0.24f + k * 2.7f)), z, half * (0.35f + 0.65f * sin(3.1416f * Math.min(1, 0.1f + 0.86f * f))), alpha(c, on * smooth(f * 6) * smooth((1 - f) * 5)));
        }
        m.ribbon(tex, light, (z1 - z0) / 5, -t * 0.09f + k * 0.37f);
    }
    /** A breath of dark smoke, soft and round. */
    private static void smoke(MagicMesh m, float x, float y, float z, float half, float age, int k, int c, float on) {
        if (age <= 0 || age >= 1) return;
        m.sprite(SMOKE, false, x, y, z, half * (0.55f + 0.6f * ease(age)), k * 1.7f + 0.6f * age, alpha(c, on * smooth(age * 5) * (1 - age)));
    }

    // ------------------------------------------------------------------ Unkindness of Ravens
    private static final float GATE = 2.5f, SHOT = 26, END = 21f, HALF = 1.75f;
    private static final int FLOCK = 44;

    /** A raven sigil writes itself before the bow; the cloak comes apart, feather by feather, each opens to a bird that wheels behind them; the arrow goes, the whole swarm pours after it through the sigil and down the line, spreads and wheels up at the end. */
    private static void unkindness(MagicMesh m, float t) {
        if (t >= 78) return;
        float drawn = smooth((t - 8) / 14) * (1 - smooth((t - SHOT) / 1.5f));
        // the shadow that flows down the line: it carries the birds
        float front = GATE + (END + 1 - GATE) * ease((t - SHOT - 0.4f) / 3.2f), rear = GATE + (END - 4) * smooth((t - 49) / 13), on = smooth((t - SHOT) / 2) * (1 - smooth((t - 52) / 12));
        for (int k = 0; k < 6; k++) current(m, k % 2 == 0 ? SMOKE : RIBBON, false, X, Y + 0.15f, rear, front - 0.5f * k, k, t, 1.25f, k % 2 == 0 ? 1.0f : 0.55f, k % 2 == 0 ? INK : PLUM, on * (k % 2 == 0 ? 0.9f : 0.6f));
        current(m, SOFT, true, X, Y + 0.1f, rear, front, 1, t, 0.3f, 1.9f, DEEP, on * 0.42f);
        for (int k = 0; k < 4; k++) current(m, RIBBON, true, X, Y + 0.15f, rear, front, k + 7, t * 1.3f, 1.15f, k == 3 ? 0.05f : 0.09f, k == 3 ? GOLD : VIOLET, on * 0.55f);
        for (int k = 0, n = m.some(14, 7); k < n; k++) { float u = frac(k * 0.618f + t * 0.045f), z = mix(GATE, END, (k + 0.5f) / n); if (z < front) smoke(m, X + 1.5f * (rnd(k, 1) - 0.5f), Y + 1.3f * (rnd(k, 2) - 0.5f), z + u * 2, 1.0f, u, k, k % 3 == 0 ? PLUM : INK, on * 0.7f); }
        gate(m, t);
        // the arrow at the string, and on its way
        if (t < SHOT && drawn > 0) m.light(X, Y, TIP + 0.12f, 0.55f * drawn, VIOLET, 0.7f * drawn);
        float go = (t - SHOT) / 2.6f;
        if (go > 0 && go < 1) { float z = mix(TIP + 0.3f, END, go); arrow(m, X, Y, z, 0, 0, 1, 1.6f, 0); m.light(X, Y, z, 1.2f, VIOLET, 0.9f); }
        float hit = 1 - clamp((t - SHOT - 2) / 7);
        if (t > SHOT + 2 && hit > 0) { m.halo(X, Y, END - 1, 0, 3.2f * (1 - 0.4f * hit), alpha(DEEP, 0.7f * hit)); m.sprite(SPARK, true, X, Y, END - 1, 2.6f * hit, 0.3f, alpha(PALE, 0.9f * hit)); }
        for (int k = 0, n = m.some(FLOCK, 18); k < n; k++) one(m, t, k);
        settle(m, t);
    }

    /** The sigil in front of the bow: dark behind, so it is read by day too; it opens like water as the birds go through and flies apart at the end. */
    private static void gate(MagicMesh m, float t) {
        float pen = clamp((t - 2) / 18), in = smooth((t - 1) / 9), out = clamp((t - 50) / 12), left = in * (1 - smooth((t - 50) / 8)), flare = t < SHOT ? 0 : 1 - smooth((t - SHOT) / 9);
        if (left <= 0 && out >= 1) return;
        m.sign(SOFT, false, X, Y, GATE + 0.05f, 0, 0, 1, HALF * 1.42f * in, 0, alpha(NIGHT, 0.88f * left));
        m.sign(SOFT, false, X, Y, GATE + 0.04f, 0, 0, 1, HALF * 1.6f * in, 0, alpha(INK, 0.85f * left));
        m.sprite(SOFT, true, X, Y, GATE, HALF * (1.2f + 0.5f * flare), 0, alpha(DEEP, (0.30f + 0.45f * flare) * left));
        m.sigil(SIGN, X, Y, GATE, 0, 0, 1, HALF * (0.92f + 0.08f * in + 0.05f * flare), -0.9f * (1 - pen) * (1 - pen), 0.16f, pen, out, alpha(blend(VIOLET, PALE, 0.4f * flare), 0.80f), alpha(blend(OLD, GOLD, 0.4f + 0.6f * flare), 0.66f));
    }

    private static float born(int k) { return 11.5f + 11f * ((k * 7) % FLOCK) / FLOCK; }
    private static float leaves(int k) { return SHOT + 0.4f + 19f * k / FLOCK; }

    /** Where bird {@code k} is: loose from the cloak, wheeling behind them, through the sigil, down the line, up and away. */
    private static void way(int k, float t) {
        float b = born(k), s = leaves(k), a = k * 2.4f, r = 0.9f + 0.9f * rnd(k, 3), g = a + (t - b) * (0.20f + 0.05f * rnd(k, 4));
        // the wheel behind and over them
        float wx = -0.3f + 2.3f * r * cos(g), wy = 3.75f + 0.95f * sin(a * 1.7f) + 0.35f * sin(g * 2), wz = -0.9f + 1.4f * r * sin(g), up = ease((t - b) / 8);
        float cx = -0.42f - 0.12f * rnd(k, 5), cy = 0.35f + 1.05f * rnd(k, 6), cz = 0.62f * (rnd(k, 7) - 0.5f);                 // its place on the cloak; they stand sideways then
        set(mix(cx, wx, up), mix(cy, wy, up), mix(cz, wz, up));
        float u = t - s + 5;                                                                                            // five ticks to dive through the sigil
        if (u <= 0) return;
        float q = 1.05f * (float) Math.sqrt(rnd(k, 8)), gx = X + q * cos(a), gy = Y + q * sin(a), speed = 1.55f + 0.25f * rnd(k, 9);
        float e = smooth(u / 5), z = GATE + (u - 5) * speed, far = Math.max(0, z - GATE), open = 1 + 0.9f * smooth(far / 12);
        float lx = X + q * open * cos(a + far * 0.05f) + 0.35f * sin(t * 0.33f + k) * smooth(far / 4), ly = Math.max(0.45f, Y + 0.25f * smooth(far / 6) + q * open * 0.8f * sin(a + far * 0.05f) + 0.25f * sin(t * 0.41f + 2 * k) * smooth(far / 4)), end = z - (END - 5.5f);
        if (end > 0) {                                                                                                  // spreads, turns up in a wide bend and comes round over the line
            float R = 3.6f + 2.2f * rnd(k, 10), w = end / R, side = cos(a) >= 0 ? 1 : -1;
            z = END - 5.5f + R * sin(w); lx += side * R * (1 - cos(w)) * 0.95f; ly += (3.6f + 2.4f * rnd(k, 14)) * smooth(w / 3.4f);
        }
        set(u < 5 ? mix(P[0], gx, e) : lx, u < 5 ? mix(P[1], gy, e) : mix(gy, ly, smooth(far / 2)), u < 5 ? mix(P[2], GATE, e * e) : z);
    }

    private static void one(MagicMesh m, float t, int k) {
        float b = born(k), s = leaves(k), end = s + 22 + 4 * rnd(k, 11), gone = clamp((t - end + 7) / 7);
        if (t <= b || gone >= 1) return;
        way(k, t + 0.4f); O[0] = P[0]; O[1] = P[1]; O[2] = P[2];
        way(k, t);
        float x = P[0], y = P[1], z = P[2], fx = O[0] - x, fy = O[1] - y, fz = O[2] - z, l = len(fx, fy, fz), hatch = smooth((t - b - 3.5f) / 3.5f), size = (1.45f + 0.55f * rnd(k, 12)) * (0.62f + 0.38f * smooth((t - s) / 7));
        if (l < 1e-4f) { fx = 0; fy = 0; fz = 1; }
        if (hatch < 1) {                                                                                                // still a feather, turning on itself as it rises
            float a = t * 0.35f + k; put(m, RavenshotModels.PLUME, x, y - 0.25f, z, 0.5f * sin(a), 0.8f, 0.5f * cos(a * 0.8f), a, 0.62f * (1 - hatch) * smooth((t - b) * 1.5f + 0.4f), -9, 99, 0, VIOLET, 0);
            if (hatch > 0) m.light(x, y, z, 0.75f * sin(3.1416f * hatch), VIOLET, 0.7f * sin(3.1416f * hatch));
        }
        if (hatch > 0) { beat(t * 1.05f + k * 1.9f, 0.55f + 0.45f * rnd(k, 13)); raven(m, false, x, y, z, fx, fy * 0.8f, fz, 0.35f * sin(t * 0.2f + k), size * hatch, 0.55f * (1 - hatch) + 0.6f * gone, VIOLET, gone); }
        if (gone > 0 && k % 2 == 0) { float g = clamp((t - end + 7) / 14); put(m, RavenshotModels.PLUME, x + 0.4f * sin(t * 0.3f + k), y - 1.6f * g, z, cos(t * 0.3f + k), 0.5f, sin(t * 0.3f + k), k, 0.55f * smooth(gone * 3), -9, 99, 0.3f * gone, VIOLET, smooth((gone - 0.5f) * 2)); }
    }

    /** The last of them come home as feathers and lay themselves back on the shoulders. */
    private static void settle(MagicMesh m, float t) {
        for (int k = 0; k < 16; k++) {
            float u = (t - 53 - 0.55f * k) / 11.5f, a = k * 2.4f;
            if (u <= 0 || u >= 1.25f) continue;
            float e = smooth(Math.min(1, u)), down = 1 - e, r = 0.30f + 2.3f * down, g = a + 2.4f * down, side = k % 2 == 0 ? 1 : -1;
            float x = mix(side * (0.18f + 0.22f * rnd(k, 1)), cos(g) * r + 0.5f * sin(u * 8 + k) * down, down), y = mix(1.42f - 0.9f * rnd(k, 2), 5.2f, down), z = mix(-0.26f, sin(g) * r + 1.2f, down);
            put(m, RavenshotModels.PLUME, x, y, z, 0.7f * sin(u * 9 + k) * down + 0.05f * side, mix(-1, 0.4f, down), 0.6f * cos(u * 7 + k) * down - 0.12f, a, 0.60f * smooth(u * 5), -9, 99, 0.15f, VIOLET, smooth((u - 1.02f) * 5));
            if (u > 0.8f) m.light(x, y - 0.2f, z, 0.4f * (1 - Math.abs(u - 1) * 4), VIOLET, 0.5f * clamp(1 - Math.abs(u - 1) * 4));
        }
    }

    // ------------------------------------------------------------------ Black Quill
    /** The bird gives a feather, it lies on the string as an arrow. It leaves a long cut in the daylight: dark inside with a dust of stars, gold at its rims. From the bow onwards the cut is drawn shut like a seam. */
    private static void quill(MagicMesh m, float t) {
        final float shot = 7, end = 20.5f;
        if (t >= 32) return;
        float give = clamp((t - 0.6f) / 3.6f), pull = smooth((t - 4) / 2);
        if (t > 0.6f && t < 4.2f) {                                                                                     // from the beak to the string
            float g = smooth(give), turn = 0.87f * smooth(t / 3), rx = 0.64f * cos(turn) + 0.1f * sin(turn), rz = -0.64f * sin(turn) + 0.1f * cos(turn), hump = sin(3.1416f * g);
            float x = mix(rx, 0.29f, g), y = mix(1.80f, Y, g) + 0.38f * hump, z = mix(rz + 0.16f, 0.55f, g);
            put(m, RavenshotModels.PLUME, x, y, z - 0.3f * g, 0.5f * hump, mix(0.9f, 0.02f, g), mix(0.3f, 1, g), 1.2f + 3 * g, 0.62f * smooth(give * 5), -9, 99, 0.25f, VIOLET, 0);
            m.light(x, y + 0.15f, z, 0.55f * smooth(give * 4), VIOLET, 0.75f);
        }
        if (t >= 3.6f && t < shot) { float z = mix(1.02f, TIP, pull), x = mix(0.272f, X, pull); m.light(x, Y, z + 0.1f, 0.30f + 0.35f * pull, VIOLET, 0.7f); m.sprite(SPARK, true, x, Y, z + 0.1f, 0.34f * pull * (1 + 0.2f * sin(t * 3)), 0.2f, alpha(GOLD, 0.9f * pull)); }
        if (t <= shot) return;
        float go = clamp((t - shot) / 3.0f), head = mix(TIP, end, go), seam = mix(0.2f, end + 1, (float) Math.pow(clamp((t - 16) / 14.5f), 0.9)), fade = 1 - smooth((t - 29) / 3);
        cut(m, t, 1.25f, head - 0.2f, seam, fade);
        if (go < 1) { arrow(m, X, Y, head + 0.5f, 0, 0, 1, 1.5f, 0); m.light(X, Y, head, 1.0f, VIOLET, 0.8f); }
        float hit = 1 - clamp((t - shot - 2.4f) / 4);
        if (go >= 0.8f && hit > 0) m.sprite(SPARK, true, X, Y, end, 1.6f * hit, 0.4f, alpha(GOLD, hit));
        if (t > 16 && seam < end) { half(m, t, seam + 1.2f, 1.25f, head, seam); m.light(P[0], P[1], P[2], 0.6f, GOLD, 0.8f * fade); m.sprite(SPARK, true, P[0], P[1], P[2], 0.55f + 0.1f * sin(t * 2), t * 0.2f, alpha(GOLD, 0.8f * fade)); }       // the needle that sews it
    }

    /** Half the height of the cut at {@code z}; its middle line goes to {@link #P}, the direction it gapes to (always across your view, so it is as wide from every side) to {@link #A}. */
    private static float half(MagicMesh m, float t, float z, float from, float to, float seam) {
        P[0] = X + 0.05f * sin(z * 0.9f); P[1] = Y + 0.07f * sin(z * 0.55f + 1); P[2] = z;
        float vx = m.eye(0) - X, vy = m.eye(1) - Y, l = Math.max(0.05f, len(vx, vy, 0)), calm = smooth(l / 3); P[0] = mix(X, P[0], calm); P[1] = mix(Y, P[1], calm);       // looked at from the bow it is one straight slit
        A[0] = -vy / l; A[1] = vx / l; A[2] = 0;
        if (A[1] < 0) { A[0] = -A[0]; A[1] = -A[1]; }
        float body = 0.42f * smooth((z - from) / 5) * (0.35f + 0.65f * smooth((21.5f - z) / 6)) * (1 + 0.09f * sin(z * 1.3f));
        return body * smooth((to - z) / 2.6f) * smooth((z - seam) / 3.2f);
    }

    private static void cut(MagicMesh m, float t, float from, float to, float seam, float on) {
        int n = m.some(30, 16); float a = Math.max(from, seam);
        if (to - a < 0.4f || on <= 0.02f) return;
        for (int q = 0; q <= n; q++) {                                                                                 // a breath of dark round it: it stands out by day
            float z = mix(a, to, q / (float) n), h = half(m, t, z, from, to, seam); m.point(P[0], P[1], z, 0.12f + 1.9f * h, alpha(INK, 0.75f * on * smooth(h * 6)));
        }
        m.ribbon(SOFT, false, 0, 0.5f);
        for (int q = 0; q <= n; q++) {
            float z = mix(a, to, q / (float) n), h = half(m, t, z, from, to, seam) * on;
            for (int k = -1; k <= 1; k++) m.node(P[0] + A[0] * h * k, P[1] + A[1] * h * k, z, 0.5f + 0.2f * k, z * 0.1f, k == 0 ? NIGHT : 0xFF24103A);
        }
        m.net(MOON, false, 3);
        float cx = m.eye(0) - X, cy = m.eye(1) - Y, l = 0.03f / Math.max(0.1f, len(cx, cy, 0));
        for (int q = 0; q <= n; q++) {                                                                                 // the night behind it: a milky band that drifts slower than the cut
            float z = mix(a, to, q / (float) n), h = half(m, t, z, from, to, seam) * 0.94f;
            for (int k = -1; k <= 1; k += 2) m.node(P[0] + A[0] * h * k + cx * l, P[1] + A[1] * h * k + cy * l, z, 0.5f + 0.45f * k * h / 0.42f, z * 0.085f - t * 0.006f, alpha(blend(DEEP, VIOLET, 0.35f), 0.62f * on));
        }
        m.net(MILKY, true, 2);
        for (int i = 0, c = m.some(26, 12); i < c; i++) {
            float z = 2.2f + 17.5f * frac(i * 0.618f), h = half(m, t, z, from, to, seam); if (h < 0.10f) continue;
            float k = 1.5f * (rnd(i, 1) - 0.5f), tw = 0.55f + 0.45f * sin(t * 0.7f + i * 2.3f); m.sprite(SPARK, true, P[0] + A[0] * h * k + cx * l * 1.6f, P[1] + A[1] * h * k + cy * l * 1.6f, z, (0.07f + 0.10f * rnd(i, 2)) * tw + 0.03f, 0, alpha(i % 4 == 0 ? GOLD : PALE, tw * on));
        }
        for (int s = -1; s <= 1; s += 2) for (int o = 0; o < 2; o++) {
            for (int q = 0; q <= n; q++) { float z = mix(a, to, q / (float) n), h = half(m, t, z, from, to, seam) * on, e = h + (o == 0 ? 0.05f : 0.015f); m.point(P[0] + A[0] * e * s + cx * l, P[1] + A[1] * e * s + cy * l, z, o == 0 ? 0.02f + 0.10f * smooth(h * 5) : 0.008f + 0.022f * smooth(h * 5), alpha(o == 0 ? OLD : GOLD, on * (o == 0 ? 0.45f : 1) * smooth((q + 0.3f) / 2) * smooth((n - q) / 2f + 0.1f))); }
            m.ribbon(o == 0 ? SOFT : RIBBON, true, o == 0 ? 0 : 4, o == 0 ? 0.5f : -t * 0.05f);
        }
    }

    // ------------------------------------------------------------------ Thief's Errand
    private static final float[] FOES = {-2.6f, 6.2f, 0.4f, 7.8f, 3f, 5.6f, 1.2f, 9.6f}, KT = new float[12], KX = new float[12], KY = new float[12], KZ = new float[12], TX = new float[4], TY = new float[4], TZ = new float[4];
    private static int stops;
    private static void stop(float t, float x, float y, float z) { KT[stops] = t; KX[stops] = x; KY[stops] = y; KZ[stops++] = z; }
    private static float along(float[] k, int i, float t) {
        int a = Math.max(0, i - 1), b = i + 1, c = Math.min(stops - 1, i + 2); float d = KT[b] - KT[i], u = clamp((t - KT[i]) / d), u2 = u * u, u3 = u2 * u, m0 = (k[b] - k[a]) / (KT[b] - KT[a]) * d, m1 = (k[c] - k[i]) / (KT[c] - KT[i]) * d;
        return (2 * u3 - 3 * u2 + 1) * k[i] + (u3 - 2 * u2 + u) * m0 + (3 * u2 - 2 * u3) * k[b] + (u3 - u2) * m1;
    }
    /** Where the thief is at a moment of its flight, into {@link #P}. */
    private static void fly(float t) { int i = 0; while (i < stops - 2 && t > KT[i + 1]) i++; set(along(KX, i, t), along(KY, i, t), along(KZ, i, t)); }

    /** The raven opens its wings, leaves the shoulder and flies one looping way from foe to foe and back; out of each it pecks a shard of light, and all of them follow it on a thread and end in its beak. */
    private static void errand(MagicMesh m, float t) {
        final float home = 40;
        if (t < 3.5f || t >= 46) return;
        int n = m.places < 0 ? 4 : Math.min(4, m.places); boolean none = n == 0;
        for (int i = 0; i < n; i++) { TX[i] = m.places < 0 ? FOES[i * 2] : m.place[i * 3]; TY[i] = m.places < 0 ? 0 : m.place[i * 3 + 1]; TZ[i] = m.places < 0 ? FOES[i * 2 + 1] : m.place[i * 3 + 2]; }
        if (none) { TX[0] = 0; TY[0] = 0.8f; TZ[0] = 7; n = 1; }                                                          // nobody there: it goes and looks
        stops = 0;
        final float sx = 0.66f, sy = 1.78f, sz = 0.10f, gap = n == 1 ? 0 : 18f / (n - 1) * 0.92f;
        stop(6, sx, sy, sz); stop(8.6f, 0.9f, 2.9f, 0.9f);
        for (int i = 0; i < n; i++) {
            float at = 13 + gap * i; stop(at, TX[i], TY[i] + 1.45f, TZ[i] - 0.35f);
            if (i + 1 < n) { float ax = TX[i], az = TZ[i], bx = TX[i + 1], bz = TZ[i + 1], s = i % 2 == 0 ? 1 : -1; stop(at + gap * 0.5f, (ax + bx) / 2 + s * 0.35f * (bz - az) , Math.max(TY[i], TY[i + 1]) + 3.5f, (az + bz) / 2 + 1.1f); }
        }
        float last = 13 + gap * (n - 1); stop(mix(last, home, 0.45f), TX[n - 1] * 0.4f + 2.2f, 3.6f, TZ[n - 1] * 0.55f); stop(home - 2.5f, 1.1f, 2.5f, 1.3f); stop(home, sx, sy, sz);
        for (int i = 0; i < n && !none; i++) robbed(m, t, i, 13 + gap * i);
        fly(Math.min(t + 0.4f, home)); O[0] = P[0]; O[1] = P[1]; O[2] = P[2]; fly(Math.min(t, home));
        float x = P[0], y = P[1], z = P[2], fx = O[0] - x, fy = O[1] - y, fz = O[2] - z, l = len(fx, fy, fz), perch = 1 - smooth((t - 5.5f) / 2) * (1 - smooth((t - home + 1.5f) / 2)), open = smooth((t - 3.5f) / 2) * (1 - smooth((t - home - 0.5f) / 3));
        fly(Math.min(t + 1.2f, home)); float tx = P[0] - O[0], tz = P[2] - O[2], turn = l < 1e-3f ? 0 : clamp(1 - perch) * Math.max(-0.9f, Math.min(0.9f, 1.6f * (fz * tx - fx * tz) / Math.max(0.05f, l * len(tx, 0, tz))));
        // its shadow on the air
        if (t > 6) for (int o = 0; o < 3; o++) {
            int q0 = m.some(30, 16); float back = 9 * smooth((t - 6) / 6), end = Math.min(t, home), start = Math.min(end, Math.max(6, t - back));
            for (int q = 0; q <= q0; q++) { float f = q / (float) q0; fly(mix(start, end - 0.15f, f)); m.point(P[0], P[1] + 0.03f, P[2], (o == 0 ? 0.42f : o == 1 ? 0.13f : 0.025f) * smooth(f * 1.3f), alpha(o == 0 ? INK : o == 1 ? DEEP : GOLD, smooth(f * 2) * (o == 0 ? 0.85f : o == 1 ? 0.45f : 0.5f) * (1 - smooth((t - home) / 5)))); }
            m.ribbon(o == 0 ? SMOKE : RIBBON, o > 0, 1.6f, t * 0.05f);
        }
        if (l < 1e-3f) { fx = 0.45f; fy = 0; fz = 1; l = 1; }
        fx = mix(fx / l, 0.45f, perch); fy = mix(fy / l * 0.75f, 0.35f, perch); fz = mix(fz / l, 0.9f, perch);
        boolean flap = fy > -0.12f || perch > 0.3f; beat(t * 1.45f, flap ? 0.95f : 0.30f); lift = mix(-1.05f, lift, open); bend = mix(-0.25f, bend, open); sweep = mix(1.15f, sweep, open);
        float s = 1.12f + 0.25f * (1 - perch), leave = smooth((t - 43.2f) / 0.8f);
        if (leave < 1) raven(m, true, x, y, z, fx, fy, fz, turn, s, 0, VIOLET, 0);
        // what it carries: the shards follow one behind the other, at home they are one in its beak
        if (!none) for (int i = 0; i < n; i++) {
            float at = 13 + gap * i, u = t - at; if (u < 0) continue;
            float lag = 1.1f + 0.85f * i * 1.0f, join = smooth((t - home + 4) / 4), take = smooth(u / 2.2f), gone = smooth((t - 41.2f) / 2);
            fly(Math.min(home, Math.max(at, t - lag * (1 - join)))); across(fx, fy, fz);
            float bx = mix(P[0], x + N[0] * 0.62f * s, join), by = mix(P[1] - 0.12f, y + N[1] * 0.62f * s + 0.05f, join), bz = mix(P[2], z + N[2] * 0.62f * s, join), q = (0.95f - 0.35f * join) * (i > 0 ? 1 - 0.75f * join : 1);
            bx = mix(TX[i], bx, take); by = mix(TY[i] + 1.1f, by, take); bz = mix(TZ[i], bz, take);
            put(m, RavenshotModels.SHARD, bx, by, bz, 0.3f * sin(t * 0.4f + i), 1, 0.3f * cos(t * 0.4f + i), t * 0.30f + i, q * smooth(u * 1.5f) * (1 - gone), -9, 99, 0.25f, PALE, 0);
            m.light(bx, by + 0.05f, bz, 0.75f * q * (1 - gone), VIOLET, 0.75f * (1 - gone));
        }
    }

    /** What is left where it has pecked: a spark, the light that is drawn out of the chest as a thread, a dark breath that sinks. */
    private static void robbed(MagicMesh m, float t, int i, float at) {
        float u = t - at, x = TX[i], y = TY[i] + 1.15f, z = TZ[i];
        if (u < -3) return;
        float fear = smooth((u + 3) / 3) * (1 - smooth(u / 2)); m.light(x, y, z, 0.6f * fear, VIOLET, 0.8f * fear);        // it can be seen what it is after
        if (u <= 0) return;
        float pop = clamp(u / 5); if (pop < 1) { m.sprite(SPARK, true, x, y + 0.2f, z - 0.3f, 1.3f * (1 - pop), 0.5f, alpha(PALE, 1 - pop)); m.halo(x, y, z, 0.2f, 1.2f * (1 - 0.4f * pop), alpha(DEEP, 0.7f * (1 - pop))); }
        float th = 1 - smooth(u / 7);
        if (th > 0) { for (int q = 0; q <= 8; q++) { float f = q / 8f; fly(Math.min(40, at + Math.max(0, u - 1.1f) * f)); m.point(mix(x, P[0], smooth(f * 3)), mix(y, P[1], smooth(f * 3)), mix(z, P[2], smooth(f * 3)), 0.09f * (1 - 0.6f * f), alpha(VIOLET, th * 0.8f)); } m.ribbon(RIBBON, true, 1, -t * 0.1f); }
        for (int k = 0; k < 3; k++) smoke(m, x + 0.3f * (rnd(k, i) - 0.5f), y - 0.1f - 0.05f * u, z + 0.3f * (rnd(k, i + 5) - 0.5f), 0.55f, (u - 1.5f * k) / 11, k + i, INK, 0.75f);
        for (int k = 0; k < 2; k++) { float g = (u - k) / 13, a = k * 3 + i; if (g > 0 && g < 1) put(m, RavenshotModels.PLUME, x + 0.5f * cos(a) + 0.3f * sin(g * 9 + a), Math.max(TY[i] + 0.05f, y + 0.5f - 1.6f * g), z + 0.5f * sin(a), cos(g * 9 + a), 0.3f, sin(a), a, 0.34f, -9, 99, 0, VIOLET, smooth((g - 0.7f) * 3.3f)); }
    }

    // ------------------------------------------------------------------ One Feather Falls
    private static final float SPOT = 8;

    /** A shot straight up, a hush. A shadow grows, one black feather six blocks long rocks down, stands on its quill for a heartbeat; a clean dark crescent runs out from it to either side; it goes to soft down. */
    private static void feather(MagicMesh m, float t) {
        final float shot = 8, land = 19;
        if (t >= 54) return;
        float up = (t - shot) / 4;
        if (t > 5.5f && t < shot) { float k = smooth((t - 5.5f) / 1.5f); m.light(mix(0.06f, 0.449f, k), mix(2.34f, 2.0f, k), mix(0.52f, 0.31f, k), 0.45f * k, VIOLET, 0.7f * k); }
        if (up > 0 && up < 1.8f) {
            float f = Math.min(1, up), back = clamp(up - 0.5f), dy = 0.90f, dz = 0.44f;
            if (up < 1) arrow(m, 0.449f, 2.0f + 13 * f * dy, 0.31f + 13 * f * dz, 0, dy, dz, 1.4f, smooth((f - 0.8f) * 5));
            for (int o = 0; o < 2; o++) { for (int q = 0; q <= 8; q++) { float g = mix(back, f, q / 8f) * 13; m.point(0.449f, 2.0f + g * dy, 0.31f + g * dz, (o == 0 ? 0.20f : 0.05f) * (0.2f + 0.8f * q / 8f), alpha(o == 0 ? PLUM : VIOLET, (1 - clamp(up - 0.8f)) * smooth(q / 4f))); } m.ribbon(RIBBON, o == 1, 2, -t * 0.1f); }
        }
        m.hold(SPOT);
        float fall = clamp((t - 6.5f) / (land - 6.5f)), down = fall * fall * 0.35f + fall * 0.65f, high = 10.5f * (1 - down), rock = 1.35f * sin((1 - fall) * 7.6f) * (float) Math.pow(1 - fall, 0.45), burst = clamp((t - 36) / 5), after = t - land, on = smooth((t - 6.5f) / 4);
        float sx = -1.5f * cos((1 - fall) * 7.6f) * (1 - fall) * smooth(fall * 4) , tip = -rock;
        // its shadow, small and faint at first, then long and dark
        float sh = smooth((t - 5) / 13) * (1 - smooth((t - 40) / 12));
        m.sign(SOFT, false, sx * 0.6f, 0.04f, SPOT, 0, 1, 0, 1.2f + 3.3f * sh, 0, alpha(NIGHT, 0.80f * sh)); m.sign(SOFT, false, sx * 0.8f, 0.05f, SPOT, 0, 1, 0, 0.5f + 1.3f * sh, 0, alpha(NIGHT, 0.85f * sh));
        if (on > 0 && burst < 1) {
            float shiver = after > 0 ? 0.07f * sin(after * 2.6f) * (1 - smooth(after / 7)) : 0, a = tip + shiver, lx = sin(a), ly = cos(a), yaw = after > 0 ? 0.15f : 0.15f + 0.8f * (1 - fall), c = cos(yaw), s = sin(yaw), hang = 2.6f * (1 - smooth(fall * 1.1f));
            float px = sx - lx * hang, py = high + 0.02f + (1 - ly) * hang - (after > 0 ? 0.22f * smooth(after * 2) : 0);
            m.halo(px + lx * 3, py + ly * 3, SPOT, 0.8f, 2.6f * on, alpha(DEEP, 0.32f * on * (1 - burst)));
            Props.thing(m, KIT, RavenshotModels.FEATHER, px, py, SPOT, lx * c, ly, -lx * s, ly * c, -lx, -ly * s, 1, -9, 99, 1, 0.5f * (1 - on) + 0.75f * burst, VIOLET, Math.max(1 - on, smooth(burst)));
            for (int k = 0; k < 2; k++) {                                                                              // the air it lies on: two long soft strokes under it
                for (int q = 0; q <= 8; q++) { float f = q / 8f - 0.5f; m.point(px + lx * (3 + 4.6f * f) + ly * (k == 0 ? 0.75f : -0.75f) , py + ly * (3 + 4.6f * f) - lx * (k == 0 ? 0.75f : -0.75f) - 0.25f, SPOT, 0.10f * cos(3 * f), alpha(PALE, 0.30f * (1 - 4 * f * f) * Math.abs(rock) * on * (after > 0 ? 0 : 1))); }
                m.ribbon(RIBBON, true, 1.2f, t * 0.1f);
            }
        }
        if (after > 0) {
            float hit = 1 - clamp(after / 6); m.light(0, 0.2f, SPOT, 1.0f * hit, GOLD, hit); m.sprite(SPARK, true, 0, 0.18f, SPOT, 1.4f * hit, 0.3f, alpha(PALE, hit));
            crescent(m, (after - 0.6f) / 15, -2.6f + 4.6f * ease((after - 0.6f) / 15), 4.9f, 0.55f);                   // it swings round as it goes out, so it mows the whole place
            for (int k = 0; k < 7; k++) { float a = k * 0.9f; smoke(m, 2.6f * cos(a) * ease(after / 14), 0.35f, SPOT + 2.6f * sin(a) * ease(after / 14), 1.0f, (after - 0.8f) / 16, k, k % 2 == 0 ? INK : PLUM, 0.65f); }
        }
        if (burst > 0) for (int k = 0, n = m.some(30, 14); k < n; k++) {                                              // it goes to down, from the tip to the quill, and that sinks
            float h = 5.8f * (k + 0.5f) / n, u = (t - 36 - 3.0f * (1 - h / 6)) / (11 + 3 * rnd(k, 1)), a = k * 2.4f;
            if (u <= 0 || u >= 1) continue;
            float r = 0.25f + (1.2f + 1.3f * rnd(k, 2)) * ease(u); boolean tuft = k % 5 != 0; float soft = smooth(u * 5) * (1 - smooth((u - 0.45f) / 0.55f));
            float X = 0.34f * sin(Math.max(0, h - 0.6f) / 5.4f * 2.6f) + r * cos(a) + 0.25f * sin(t * 0.25f + k), Y = Math.max(0.12f, h + 0.35f * sin(3.1416f * Math.min(1, 2 * u)) - (1.2f + 1.4f * rnd(k, 3)) * u * u), Z = SPOT + r * sin(a);
            smoke(m, X, Y, Z, 0.48f + 0.25f * rnd(k, 4), 0.15f + 0.6f * u, k, k % 3 == 0 ? NIGHT : k % 3 == 1 ? PLUM : 0xFF6A5A86, 0.95f * soft);   // the fluff itself, soft; a little plume in every one
            put(m, tuft ? RavenshotModels.DOWN : RavenshotModels.PLUME, X, Y, Z, sin(t * 0.12f + k), 0.7f, cos(t * 0.15f + k), a, (tuft ? 0.40f + 0.18f * rnd(k, 5) : 0.42f) * smooth(u * 6), -9, 99, 0.15f + 0.35f * (1 - u), VIOLET, smooth((u - 0.55f) * 2.2f));
        }
        m.hold(-1);
    }

    /** A dark crescent that runs outward flat over the ground, thick in the middle and sharp at its horns, gold along its edge. {@code open} 0..1 from birth to gone. */
    private static void crescent(MagicMesh m, float open, float dir, float r, float y) {
        if (open <= 0 || open >= 1) return;
        int n = m.some(22, 12); float d = r * ease(open), on = 1 - smooth((open - 0.55f) / 0.45f), wide = 1.35f * r * 0.22f * (0.5f + 0.5f * smooth(open * 4)) * (1 - 0.6f * open);
        for (int pass = 0; pass < 2; pass++) {
            for (int q = 0; q <= n; q++) {
                float f = 2f * q / n - 1, a = dir + 1.45f * f, w = wide * (1 - f * f), c = cos(a), s = sin(a), hump = 0.17f * (1 - f * f);
                for (int k = 0; k < 3; k++) { float e = d - w * (k == 0 ? 1 : k == 1 ? 0.35f : 0); m.node(c * e, y + (k == 1 ? (pass == 0 ? hump : -hump) : 0), SPOT + s * e, 0.4f + 0.1f * k, 0.3f + 0.05f * q, alpha(k == 2 ? 0xFF4A2270 : k == 1 ? INK : NIGHT, on)); }
            }
            m.net(MOON, false, 3);
        }
        for (int o = 0; o < 2; o++) {
            for (int q = 0; q <= n; q++) { float f = 2f * q / n - 1, a = dir + 1.45f * f; m.point(cos(a) * (d + 0.02f), y, SPOT + sin(a) * (d + 0.02f), (o == 0 ? 0.38f : 0.055f) * (1 - 0.8f * f * f), alpha(o == 0 ? DEEP : GOLD, on * (o == 0 ? 0.5f : 1) * (1 - f * f * f * f))); }
            m.ribbon(o == 0 ? SOFT : RIBBON, true, o == 0 ? 0 : 3, o == 0 ? 0.5f : t0(open));
        }
        for (int q = 0; q <= n; q++) { float f = 2f * q / n - 1, a = dir + 1.3f * f, e = d - wide * (0.8f + 1.2f * open); m.point(cos(a) * e, y - 0.1f, SPOT + sin(a) * e, 0.55f * (1 - f * f), alpha(PLUM, 0.55f * on)); }      // the shadow it drags along
        m.ribbon(SMOKE, false, 2, -open);
    }
    private static float t0(float open) { return -open * 1.5f; }

    // ------------------------------------------------------------------ Dead Tree Roost
    /** An arrow sticks in the ground, takes on bark and is a dead tree; eyes open on its branches, two by two, and look at who stands under it; they blink; the tree goes down into its own shadow. */
    private static void tree(MagicMesh m, float t) {
        final float shot = 8, hit = 10.4f;
        if (t >= 60) return;
        if (t > 4 && t < shot) { float k = smooth((t - 4) / 3); m.light(mix(0.27f, X, k), 1.34f, TIP + 0.05f, 0.5f * k, VIOLET, 0.75f * k); }
        float fly = (t - shot) / (hit - shot), trail = 1 - smooth((t - hit) / 5);
        if (fly > 0 && trail > 0) {
            float f = Math.min(1, fly);
            if (fly < 1) arrow(m, mix(X, 0, f), mix(1.40f, 0.05f, f * f), mix(1.0f, SPOT, f), -0.06f, -0.12f - 0.25f * f, 1, 1.4f, 0);
            for (int o = 0; o < 2; o++) { for (int q = 0; q <= 10; q++) { float g = mix(1 - trail, f, q / 10f); m.point(mix(X, 0, g), mix(1.40f, 0.05f, g * g), mix(1.0f, SPOT, g), (o == 0 ? 0.26f : 0.06f) * (0.2f + 0.8f * q / 10f), alpha(o == 0 ? PLUM : VIOLET, trail * smooth(q / 5f))); } m.ribbon(RIBBON, o == 1, 2, -t * 0.1f); }
        }
        float u = t - hit; if (u <= 0) return;
        float grow = ease(u / 8.5f), sink = smooth((t - 45) / 13), dark = smooth(u / 6) * (1 - smooth((t - 50) / 9)), scale = 1.18f * mix(0.16f, 1, grow), drop = -7.6f * sink * sink;
        m.hold(SPOT);
        m.sign(SOFT, false, 0, 0.03f, SPOT, 0, 1, 0, 5.6f * dark, 0, alpha(NIGHT, 0.80f * dark)); m.sign(SOFT, false, 0, 0.04f, SPOT, 0, 1, 0, 2.6f * dark, 0, alpha(NIGHT, 0.9f * dark));
        m.sign(CRACK, false, 0, 0.06f, SPOT, 0, 1, 0, 5.2f * smooth(u / 9), 0.5f, alpha(INK, 0.95f * dark)); m.sign(CRACK, true, 0, 0.07f, SPOT, 0, 1, 0, 5.0f * smooth(u / 9), 0.5f, alpha(DEEP, 0.42f * dark));
        m.halo(0, 3.6f * grow, SPOT, 1.6f, 4.6f * grow, alpha(DEEP, 0.30f * dark));                                      // dusk behind it, so its branches stand out at night
        float creak = 0.035f * sin(t * 0.22f) * grow + 0.10f * sin(Math.min(u, 14) * 0.9f) * (1 - smooth((u - 6) / 8)), l = len(creak, 1, 0);
        if (sink < 1) Props.thing(m, KIT, RavenshotModels.TREE, 0, drop, SPOT, creak / l, 1 / l, 0, 1 / l, -creak / l, 0, scale, Math.max(-9, -drop / scale - 0.05f), mix(0.6f, 7.5f, grow), 1, 0.55f * (1 - smooth(u / 5)), VIOLET, 0);
        for (int k = 0; k < 7; k++) { float a = k * 0.9f; smoke(m, cos(a) * (0.5f + 1.4f * ease(u / 14)), 0.35f, SPOT + sin(a) * (0.5f + 1.4f * ease(u / 14)), 0.9f, u / 15, k, k % 2 == 0 ? DUST : INK, 0.75f); smoke(m, 1.3f * cos(a + 1), 0.3f + 0.05f * (t - 46), SPOT + 1.3f * sin(a + 1), 1.2f, (t - 45 - 0.7f * k) / 11, k + 9, INK, 0.75f); }
        int pairs = RavenshotModels.EYES.length / 3;
        for (int i = 0; i < pairs; i++) {
            int o = (i * 5 + 2) % pairs * 3; float born = 15 + 0.95f * i, open = ease((t - born) / 3.5f), blink = shut(t, 33.5f) * shut(t, 38.5f + 0.35f * i) * (1 - smooth((t - 45 - 0.4f * i) / 3));
            if (t < born || o == 0) continue;                                                                             // the pair at the foot would sit on another
            float ex = RavenshotModels.EYES[o] * scale, ey = RavenshotModels.EYES[o + 1] * scale, ez = RavenshotModels.EYES[o + 2] * scale;
            eyes(m, ex + creak * ey, ey + drop + 0.05f, SPOT + ez, 0.125f + 0.05f * rnd(i, 3), open * blink, open, t, i);
        }
        float gaze = smooth((t - 24) / 5) * (1 - smooth((t - 42) / 5)) * shut(t, 33.5f);
        for (int i = 0; i < 5 && gaze > 0; i++) {                                                                       // their looks lie heavy on the place
            int o = i * 2 * 3; float ex = RavenshotModels.EYES[o] * scale, ey = RavenshotModels.EYES[o + 1] * scale, ez = RavenshotModels.EYES[o + 2] * scale, a = i * 1.257f + 0.4f;
            for (int q = 0; q <= 5; q++) { float f = q / 5f; m.point(mix(ex, 1.7f * cos(a), f), mix(ey, 0.1f, f), SPOT + mix(ez, 1.7f * sin(a), f), 0.12f + 0.95f * f, alpha(DEEP, gaze * 0.20f * sin(3.1416f * (0.08f + 0.86f * f)))); }
            m.ribbon(SOFT, true, 0, 0.5f);
        }
        m.hold(-1);
    }
    /** 1, and for a moment 0 round {@code at}. */
    private static float shut(float t, float at) { return smooth(Math.abs(t - at) * 0.8f - 0.25f); }

    /** Two eyes side by side: almonds of violet light with a slit that looks down at the foes; they turn with you, so somebody is always watched. */
    private static void eyes(MagicMesh m, float x, float y, float z, float r, float open, float there, float t, int k) {
        m.facing(x, y, z, FACE);
        float dx = FACE[0], dy = FACE[1], dz = FACE[2], ax = FACE[3], az = FACE[5], bx = FACE[6], by = FACE[7], bz = FACE[8]; x += dx * 0.22f; y += dy * 0.22f; z += dz * 0.22f;
        m.sprite(SOFT, false, x, y, z, r * 3.0f, 0, alpha(NIGHT, 0.75f * there * (0.3f + 0.7f * open)));
        if (open < 0.03f) return;
        m.sprite(SOFT, true, x + dx * 0.02f, y, z + dz * 0.02f, r * 2.6f, 0, alpha(DEEP, 0.45f * open));
        for (int s = -1; s <= 1; s += 2) {
            float cx = x + ax * s * r * 1.12f + dx * 0.03f, cy = y + dy * 0.03f, cz = z + az * s * r * 1.12f + dz * 0.03f, tilt = 0.26f * s;
            for (int q = 0; q <= 5; q++) {
                float f = q / 2.5f - 1, h = r * 0.62f * open * (float) Math.sqrt(Math.max(0, 1 - f * f)) * (1 - 0.15f * f * s), u = f * r * 0.95f, v = f * r * tilt;
                m.node(cx + ax * u + bx * (v + h), cy + by * (v + h), cz + az * u + bz * (v + h), 0.42f, 0.42f, blend(VIOLET, PALE, 0.25f)); m.node(cx + ax * u + bx * (v - h * 0.8f), cy + by * (v - h * 0.8f), cz + az * u + bz * (v - h * 0.8f), 0.58f, 0.58f, blend(DEEP, VIOLET, 0.5f));
            }
            m.net(MOON, false, 2);
            float look = -x * ax * 0.30f - (z - SPOT) * az * 0.30f, px = r * 0.42f * Math.max(-1, Math.min(1, look)), pv = -0.10f * r;
            for (int q = 0; q <= 2; q++) { float f = q - 1, w = r * 0.15f * (q == 1 ? 1 : 0.05f), h = f * r * 0.46f * open; m.node(cx + ax * (px - w) + bx * (h + pv) + dx * 0.012f, cy + by * (h + pv) + dy * 0.012f, cz + az * (px - w) + bz * (h + pv) + dz * 0.012f, 0.4f, 0.4f, NIGHT); m.node(cx + ax * (px + w) + bx * (h + pv) + dx * 0.012f, cy + by * (h + pv) + dy * 0.012f, cz + az * (px + w) + bz * (h + pv) + dz * 0.012f, 0.6f, 0.6f, NIGHT); }
            m.net(MOON, false, 2);
        }
    }
    private static final float[] FACE = new float[10];

    // ------------------------------------------------------------------ Folded Cloak
    /** The cloak lifts, closes over them and is one great raven of shadow that skims along the ground, wings half laid back; feathers and shadow stream off it; at the end it opens and falls back as a cloak. */
    private static void cloak(MagicMesh m, float t) {
        if (t >= 30) return;
        float in = smooth((t - 3.2f) / 3.6f), out = smooth((t - 20.5f) / 4.5f), run = smooth((t - 6) / 2.5f) * (1 - smooth((t - 20) / 4));
        for (int k = 0; k < 14; k++) {                                                                                 // the feathers of the cloak rise and fold in
            float u = (t - 0.4f - 0.16f * k) / 5.2f, a = k * TAU / 14 + 0.3f; if (u <= 0 || u >= 1) continue;
            float r = 0.55f + 0.95f * sin(3.1416f * u), y = 0.5f + 1.5f * smooth(u) * (0.6f + 0.4f * sin(a * 2)); put(m, RavenshotModels.PLUME, cos(a) * r, y - 0.2f, sin(a) * r - 0.3f, -cos(a) * (2 * u - 0.7f), 1, -sin(a) * (2 * u - 0.7f) - 0.6f * u, a, 0.95f * sin(3.1416f * Math.min(1, u * 0.8f + 0.12f)), -9, 99, 0, VIOLET, smooth((u - 0.8f) * 5));
        }
        float bob = 0.07f * sin(t * 0.9f) * run, roll = 0.16f * sin(t * 0.55f) * run, s = 5.2f * mix(0.45f, 1, in) * (1 + 0.25f * out), y = 0.84f + bob + 0.9f * out, nose = mix(0.42f, 0.02f, smooth((t - 4) / 3.5f)) + 0.75f * out, cr = cos(roll), sr = sin(roll), cn = cos(nose), sn = sin(nose);
        if (in > 0 && out < 1) {
            m.halo(0, 1.1f, -0.3f, 0.9f, 2.7f * in * (1 - out), alpha(DEEP, 0.34f * in * (1 - out)));
            Props.thing(m, KIT, RavenshotModels.GREAT, 0, y, -0.35f - 1.0f * out, -sr, cr * cn, -cr * sn, cr, sr * cn, -sr * sn, s, -9, 99, 1, 0.45f * (1 - in) + 0.4f * out, DEEP, Math.max(0.75f * (1 - smooth((t - 3.2f) / 2.2f)), out));
        }
        float veil = smooth((t - 4) / 2) * (1 - smooth((t - 22) / 4));                                                  // shadow hangs from its breast: nobody is seen in it
        for (int k = 0; k < 9 && veil > 0; k++) { float a = k * 0.7f, d = 0.30f + 0.25f * rnd(k, 2); m.sprite(SMOKE, false, d * cos(a), 0.56f + 0.06f * sin(a * 3 + t * 0.5f), 0.45f - 0.17f * k, 0.50f, a + t * 0.12f, alpha(k % 3 == 0 ? PLUM : NIGHT, 0.92f * veil)); }
        if (run > 0) {
            for (int k = 0; k < 6; k++) current(m, k % 2 == 0 ? SMOKE : RIBBON, k == 5, 0, 1.05f, -7.5f, -0.9f, k, t * 2.4f, 0.85f, k == 5 ? 0.06f : k % 2 == 0 ? 0.62f : 0.30f, k == 5 ? VIOLET : k % 2 == 0 ? INK : PLUM, run * 0.75f);
            for (int s2 = -1; s2 <= 1; s2 += 2) for (int o = 0; o < 2; o++) {                                           // the tips of the wings write two lines on the air
                for (int q = 0; q <= 12; q++) { float f = q / 12f; m.point(s2 * (2.35f + 0.45f * f + 0.16f * sin(f * 6 + t)), 1.25f + 0.25f * f + 0.18f * sin(f * 5 - t * 0.7f), -2.9f - 5.2f * f * run, (o == 0 ? 0.20f : 0.045f) * (1 - 0.85f * f), alpha(o == 0 ? PLUM : VIOLET, run * (1 - f) * smooth(f * 7) * 0.9f)); }
                m.ribbon(RIBBON, o == 1, 2, t * 0.12f);
            }
            for (int k = 0; k < 8; k++) { float u = frac(t * 0.085f + k * 0.125f), side = k % 2 == 0 ? 1 : -1; m.sprite(SMOKE, false, side * (0.7f + 1.3f * u), 0.22f + 0.25f * u, 0.8f - 6 * u, 0.35f + 0.65f * u, k + u, alpha(DUST, 0.55f * run * (1 - u) * smooth(u * 6))); }
        }
        for (int k = 0; k < 16; k++) {                                                                                 // feathers peel off and stay behind
            float u = (t - 7 - 0.95f * k) / 7.5f, side = k % 2 == 0 ? 1 : -1; if (u <= 0 || u >= 1) continue;
            float a = u * 7 + k; put(m, RavenshotModels.PLUME, side * (0.5f + 1.5f * rnd(k, 1) + 0.5f * u), Math.max(0.1f, 1.1f + 0.7f * rnd(k, 2) - 0.9f * u * u + 0.15f * sin(a)), -1.2f - 6.5f * u, 0.7f * sin(a), 0.5f * cos(a), -1, a, 0.72f, -9, 99, 0, VIOLET, smooth((u - 0.65f) * 3));
        }
        for (int k = 0; k < 14; k++) {                                                                                 // it opens: the feathers fall round them and lie down again
            float u = (t - 21.5f - 0.13f * k) / 6.2f, a = k * 2.4f; if (u <= 0 || u >= 1) continue;
            float r = 0.40f + 1.7f * sin(3.1416f * (0.35f + 0.65f * u)) * (1 - 0.3f * u); put(m, RavenshotModels.PLUME, cos(a) * r, mix(2.1f, 0.75f, u) + 0.3f * rnd(k, 3), sin(a) * r - 0.35f, cos(a) * (1 - u), mix(0.9f, -1, smooth(u)), sin(a) * (1 - u), a, 0.80f * smooth(u * 5), -9, 99, 0, VIOLET, smooth((u - 0.8f) * 5));
        }
    }

    // ------------------------------------------------------------------ Shiny Thing
    private static final float HOOK = 4.75f, COIN = 1.55f, EYELET = 1.10f;

    /** A trinket on the arrow glitters as it is drawn. Over the place the arrow stands still in the air, a gold coin with a raven's face hangs from it on a fine chain, turns, and throws moving spots of light; everything leans in; then a dark claw comes down and closes round it. */
    private static void shiny(MagicMesh m, float t) {
        final float shot = 10, there = 12.8f;
        if (t >= 52) return;
        float pull = smooth((t - 5) / 4), e = 0.314f, dy = sin(e), dz = cos(e);
        if (t > 1.5f && t < shot) {                                                                                     // on the string
            float on = smooth((t - 1.5f) / 2), ax = mix(0.235f, 0.47f, pull), ay = mix(1.57f, 1.55f, pull) + 0.55f * dy, az = mix(0.42f, 0.46f, pull) + 0.55f * dz, sw = 0.25f * sin(t * 1.1f), big = 0.30f * on;
            for (int k = 0; k < 3; k++) put(m, RavenshotModels.LINK, ax + 0.02f * sw * k, ay - 0.04f - 0.075f * k, az, 0.1f * sw, 1, 0, k * 1.5708f, 0.62f * on, -9, 99, 0, 0, 0);
            float g = t * 0.55f; Props.thing(m, KIT, RavenshotModels.COIN, ax + 0.06f * sw, ay - 0.19f - 0.72f * big, az, 0, 1, 0, cos(g), 0, sin(g), big, -9, 99, 1, 0, 0, 0);
            glint(m, ax, ay - 0.19f - 0.72f * big, az, g, 0.75f * on, t); m.light(ax, ay - 0.35f, az, 0.5f * on, GOLD, 0.6f * on);
        }
        float fly = clamp((t - shot) / (there - shot)), sx = 0.47f, sy = 1.75f, sz = 1.0f;
        if (t >= shot && t < there + 4) {
            float back = smooth((t - there + 1) / 5); for (int o = 0; o < 2; o++) { for (int q = 0; q <= 10; q++) { float g = mix(back, fly, q / 10f); m.point(mix(sx, 0, g), mix(sy, HOOK, g) + 0.8f * sin(3.1416f * g), mix(sz, SPOT, g), (o == 0 ? 0.24f : 0.06f) * (0.2f + 0.8f * q / 10f), alpha(o == 0 ? PLUM : GOLD, (1 - back) * smooth(q / 5f))); } m.ribbon(RIBBON, o == 1, 2, -t * 0.1f); }
        }
        if (t >= shot && t < there) { float g = fly; arrow(m, mix(sx, 0, g), mix(sy, HOOK, g) + 0.8f * sin(3.1416f * g), mix(sz, SPOT, g) + 0.6f, 0, 0.35f - 0.35f * g, 1, 1.4f, 0); }
        float u = t - there; if (u <= 0) return;
        m.hold(SPOT);
        float hang = smooth(u / 3.5f), grab = smooth((t - 33) / 5.5f), up = smooth((t - 41) / 9), rise = 3.2f * up * up, gone = smooth((t - 44) / 7), shine = hang * (1 - smooth((t - 36) / 4)), bob = 0.06f * sin(t * 0.3f), hook = HOOK + bob + rise, sway = 0.05f * sin(t * 0.21f) * (1 - grab), drop = (0.35f + 0.85f * hang), cy = hook - drop - EYELET + 0.10f, spin = 0.9f + 0.36f * u - 0.10f * Math.max(0, u - 21) * grab;
        arrow(m, 0, hook, SPOT + 0.62f + 0.05f * sin(u * 2.5f) * (1 - smooth(u / 6)), 0, 0.02f, 1, 1.5f, smooth((t - 30) / 5));
        for (int k = 0, n = 9; k < n; k++) { float f = (k + 0.5f) / n; put(m, RavenshotModels.LINK, sway * f, hook - 0.03f - drop * f, SPOT, sway, 1, 0, k * 1.5708f, 1.0f, -9, 99, 0, 0, gone); }
        float size = COIN * mix(0.22f, 1, ease(u / 4)), l = len(sway * 0.5f, 1, 0), nx = sway * 0.5f / l, ny = 1 / l, c = cos(spin), s = sin(spin);
        Props.thing(m, KIT, RavenshotModels.COIN, sway * 1.4f, cy, SPOT, nx, ny, 0, ny * c, -nx * c, s, size, -9, 99, 1, 0.30f * (1 - smooth(u / 3)), PALE, gone);
        m.halo(0, cy, SPOT, 0.8f, 2.3f * shine, alpha(GOLD, 0.50f * shine)); glint(m, sway * 1.4f, cy, SPOT, spin, 2.0f * shine, t);
        // dusk on the ground, so its spots of light can be seen by day
        m.sign(SOFT, false, 0, 0.03f, SPOT, 0, 1, 0, 7.0f * shine, 0, alpha(INK, 0.72f * shine));
        for (int k = 0, n = m.some(15, 9); k < n && shine > 0; k++) {
            float a = k * 2.4f + spin * (k % 2 == 0 ? 0.55f : -0.38f), r = 1.0f + 3.9f * (float) Math.sqrt((k + 0.5f) / n), x = cos(a) * r, z = SPOT + sin(a) * r, tw = shine * (0.55f + 0.45f * sin(spin * 2 + k * 1.9f)), w = 0.28f + 0.09f * r;
            m.sign(SOFT, true, x, 0.05f, z, 0, 1, 0, w * 1.25f, a, alpha(GOLD, 0.85f * tw)); m.sign(SOFT, true, x, 0.06f, z, 0, 1, 0, w * 0.55f, a, alpha(PALE, 0.75f * tw));
            if (k % 2 == 0) { m.point(sway, cy, SPOT, 0.05f, alpha(GOLD, 0.30f * tw)); m.point(x * 0.5f, cy * 0.5f, mix(SPOT, z, 0.5f), 0.05f + 0.10f * r * 0.5f, alpha(GOLD, 0.20f * tw)); m.point(x, 0.06f, z, 0.10f + 0.10f * r, alpha(GOLD, 0.08f * tw)); m.ribbon(SOFT, true, 0, 0.5f); }
        }
        // everything leans in: long bent breaths of shadow and gold dust that are drawn to it from all sides
        float lean = smooth((t - 14.5f) / 3) * (1 - smooth((t - 35) / 5));
        for (int k = 0, n = m.some(14, 8); k < n && lean > 0; k++) {
            float f0 = frac((t - 14) * 0.075f + k * 0.618f), a = k * TAU / n + 0.25f * sin(k * 5), reach = 6.2f; boolean gold = k % 4 == 0;
            for (int q = 0; q <= 8; q++) { float f = clamp(f0 * 1.5f - 0.5f + 0.5f * q / 8f), g = 1 - f, r = 0.45f + reach * g * g, b = a + 0.55f * f; m.point(cos(b) * r, mix(0.25f + 0.5f * rnd(k, 4), cy, (float) Math.pow(f, 2.2)), SPOT + sin(b) * r, (gold ? 0.025f : 0.34f) * sin(3.1416f * (0.04f + 0.9f * q / 8f)), alpha(gold ? GOLD : k % 2 == 0 ? INK : PLUM, lean * smooth(f0 * 5) * (1 - smooth((f0 - 0.8f) * 5)) * (gold ? 0.9f : 0.75f))); }
            m.ribbon(gold ? RIBBON : SMOKE, gold, 1, k * 0.3f);
        }
        claw(m, t, hook, cy, grab, rise, gone);
        float snap = 1 - clamp((t - 38.2f) / 5); if (t > 38.2f && snap > 0) { m.halo(0, cy, SPOT, -0.6f, 2.4f * (1.3f - snap), alpha(DEEP, 0.8f * snap)); m.sprite(SPARK, true, 0, cy, SPOT - 0.9f, 1.8f * snap, 0.4f, alpha(GOLD, snap)); }
        m.hold(-1);
    }

    /** The flash that runs over the coin when its face turns to you. */
    private static void glint(MagicMesh m, float x, float y, float z, float spin, float half, float t) {
        float vx = m.eye(0) - x, vz = m.eye(2) - z, l = Math.max(0.1f, len(vx, 0, vz)), f = Math.abs((-sin(spin) * vx + cos(spin) * vz) / l); f *= f; f *= f; f *= f;
        m.sprite(SPARK, true, x + vx / l * 0.25f * half + 0.18f * half, y + 0.20f * half, z + vz / l * 0.25f * half, half * (0.14f + 0.36f * f), 0.35f, alpha(blend(GOLD, PALE, 0.6f), 0.35f + 0.6f * f));
    }

    /** Leg, three toes in front and one behind; {@code grab} 0 far above and open .. 1 closed round the coin. */
    private static void claw(MagicMesh m, float t, float hook, float cy, float grab, float rise, float gone) {
        float come = smooth((t - 30) / 6); if (come <= 0 || gone >= 1) return;
        float palm = cy + 1.62f + 4.6f * (1 - come), close = smooth((t - 35.2f) / 3.2f);
        for (int k = 0; k < 7; k++) { float a = k * 0.9f + t * 0.05f, on = come * (1 - gone); m.sprite(SMOKE, false, 0.75f * cos(a), palm + 2.5f + 0.35f * sin(a * 2), SPOT + 0.75f * sin(a), 1.25f, a, alpha(k % 2 == 0 ? INK : NIGHT, 0.85f * on)); }          // it reaches out of a piece of night
        put(m, RavenshotModels.SHANK, 0, palm, SPOT, 0.05f, 1, 0.03f, 0.4f, 1.0f, -9, 2.9f, 0, 0, gone);
        for (int k = 0; k < 4; k++) {
            float a = k == 3 ? -1.5708f : 1.5708f + (k - 1) * 0.95f, rx = cos(a), rz = sin(a), th = mix(0.55f, 0.95f, close);                  // angle from level: each joint bends further down and in
            float x = rx * 0.14f, y = palm + 0.05f, z = SPOT + rz * 0.14f, g = mix(-0.15f, 0.42f, close);
            for (int j = 0; j < 3; j++) {
                float dx = cos(g) * rx, dy = -sin(g), dz = cos(g) * rz, ln = j == 0 ? 1.02f : j == 1 ? 1.12f : 1.15f;
                if (j < 2) put(m, RavenshotModels.TOE, x, y, z, dx, dy, dz, 0, ln * (j == 0 ? 1.05f : 1f), -9, 99, 0, 0, gone);
                else { float ix = -sin(g) * rx, iy = -cos(g), iz = -sin(g) * rz; Props.thing(m, KIT, RavenshotModels.TALON, x, y, z, dx, dy, dz, dy * iz - dz * iy, dz * ix - dx * iz, dx * iy - dy * ix, ln, -9, 99, 1, 0, 0, gone); }
                x += dx * ln * 0.94f; y += dy * ln * 0.94f; z += dz * ln * 0.94f; g += j == 0 ? mix(0.50f, 1.05f, close) : mix(0.45f, 0.62f, close);
            }
        }
    }
}
