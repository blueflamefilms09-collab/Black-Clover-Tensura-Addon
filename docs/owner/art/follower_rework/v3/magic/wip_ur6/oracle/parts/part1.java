    // ------------------------------------------------------------------ Garden Without Winter
    private static final float[] GARDEN_ARM = {0, 32, 9, 44, 16, 30};
    /** The seed goes into the ground and a sigil draws itself round it; outside it turns winter, inside a whole garden grows; warm light, sap climbs up every friend; then it all folds itself back into the seed. */
    private static void garden(MagicMesh m, float t) {
        if (t <= 0 || t >= 116) return;
        // the seed: out of the hands, into the ground, and back
        if (t >= 9 && t <= 107) {
            float sink = smooth((t - 9) / 6), lift = smooth((t - 98) / 9); seedAt(44); float y = mix(mix(seedY - 0.42f, 0.02f, sink), seedY - 0.20f, lift), z = mix(mix(seedZ + 0.16f, 0.95f, sink), seedZ + 0.12f, lift), beat = 1 + 0.10f * sin(t * 0.45f);
            hot = 0.25f + 0.2f * sin(t * 0.45f); put(m, OracleModels.SEED, at(A, 0, y, z, 0, 0, 0, 1.15f * beat)); m.light(0, y + 0.25f, z, 1.1f * beat, GOLD, 0.8f);
        }
        float drawn = smooth((t - 11) / 28), broken = clamp((t - 45) / 11), cold = span(t, 12, 34, 92, 108), warm = span(t, 48, 58, 88, 102), fold = smooth((t - 90) / 17);
        // the ground: dark under the sigil, snow outside, fresh green inside
        if (t > 11 && t < 57) { pool(m, false, 0, 0, 0, 7.4f, alpha(DARK, 0.80f * smooth((t - 11) / 12) * (1 - broken))); m.sigil(SIGN, 0, 0.10f, 0, 0, 1, 0, 5.6f, t * 0.005f, 0.09f, drawn, broken, 0xF0FFF0B0, 0xF0FFE27A); }
        if (cold > 0.02f) { int a = alpha(0xFFEAF4FF, 0), b = alpha(0xFFF2F8FF, 0.95f * cold); m.ring(0.03f, 8.7f, a); m.ring(0.05f, 10.2f, b); m.ring(0.05f, 13.2f, b); m.ring(0.03f, 15.6f, a); m.turned(SMOKE, false, 0, 0, 0, 0, 1, 0, 16, 8, 2, 0, 0, 0, EVEN); }
        for (int i = 0; i < 10; i++) { float up = smooth((t - 15 - 1.1f * (i * 7 % 10)) / 13), down = smooth((t - 96 - 0.7f * (i * 3 % 10)) / 10); if (up <= 0.01f || down >= 1) continue; at(A, 0, -1.45f * (1 - up) - 1.5f * down, 0, i * TAU / 10 + 0.31f, 0, 0, 1); gone = 0.5f * down; put(m, OracleModels2.WINTERHEDGE, A); }
        for (int i = 0, n = m.some(22, 12); i < n; i++) {
            float a = i * 2.39996f + 0.10f * sin(t * 0.05f + i), r = 8.9f + 4.6f * rnd(i, 1), f = frac(t * (0.013f + 0.006f * rnd(i, 2)) + rnd(i, 3)), y = 8.5f * (1 - f), x = sin(a) * r + 0.5f * sin(t * 0.09f + i * 2), z = cos(a) * r, on = cold * clamp(f * 6) * clamp(y * 1.5f); brush(m, STAR, false, x, y, z, 0.20f + 0.16f * rnd(i, 4), t * 0.05f + i, alpha(i % 3 == 0 ? 0xFFB6D2F6 : 0xFFF2F8FF, on));
        }
        if (t < 26) return;
        // May: a wave of green runs out from the seed, and what it passes grows
        float wave = 11 * smooth((t - 28) / 24);
        for (int i = 0; i < 9; i++) { float up = grown(t, wave, 7.0f + (i * 4 % 9) * 0.22f, 8), k = fold(t, 8); if (up <= 0.01f || k <= 0.01f) continue; float a = (i + 1) * TAU / 10; at(A, 0, -1.2f * (1 - up) , 0, a, 0, 0, k); put(m, OracleModels2.HEDGE, A); }
        thing(m, t, wave, OracleModels2.ARBOUR, 0, 0, 0.35f, 1.0f, 5.6f, 12, 0.30f);
        thing(m, t, wave, OracleModels2.BLOOMTREE, -3.4f, -5.0f, 0.6f, 1.06f, 7, 11, 1.2f); thing(m, t, wave, OracleModels2.BLOOMTREE, 4.0f, 5.6f, 2.4f, 0.92f, 7, 11, 4.4f);
        thing(m, t, wave, OracleModels2.GATE, 0, 8.0f, 0, 1.12f, 4, 9, 0); thing(m, t, wave, OracleModels2.BIRDBATH, -4.9f, 3.7f, 2.2f, 1.0f, 2.2f, 8, 0);
        for (int i = 0, n = m.some(9, 4); i < n; i++) { float a = i * 2.39996f + 0.7f, r = 2.9f + 4.4f * (float) Math.sqrt(rnd(i, 7)), up = grown(t, wave, r, 5) * fold(t, r); put(m, OracleModels2.TUFT, at(A, sin(a) * r * fold(t, r), 0, cos(a) * r * fold(t, r), i, 0.10f * sin(t * 0.1f + i), 0, up * (0.8f + 0.5f * rnd(i, 8)))); }
        if (t < 54) { float r = wave, on = span(t, 28, 32, 46, 54); m.ring(0, r * 0.72f, alpha(LEAFY, 0)); m.ring(0.35f, r * 0.94f, alpha(LEAFY, 0.75f * on)); m.ring(0.10f, r + 0.25f, alpha(PALE, 0.9f * on)); m.turned(FLAME, false, 0, 0.05f, 0, 0, 1, 0, 18, 7, 0.8f, -t * 0.03f, 0, 0, EVEN); }
        if (warm > 0.02f) {                                                          // the light of a clear morning falls in from high up
            for (int i = 0; i < 5; i++) { float a = i * 1.26f + 0.3f, r = i == 0 ? 0.4f : 4.4f, x = sin(a) * r, z = cos(a) * r, w = 1.35f + 0.45f * rnd(i, 9), on = warm * (0.75f + 0.25f * sin(t * 0.08f + i * 2)); for (int k = 0; k <= 4; k++) { float f = k / 4f; m.point(x + 4.2f * (1 - f), 10.5f * (1 - f) + 0.1f, z - 2.4f * (1 - f), w * (0.55f + 0.45f * f), alpha(k == 0 ? PALE : 0xFFFFE07A, on * 0.62f * clamp(k * 0.8f) * (k == 4 ? 0.4f : 1))); } m.ribbon(SOFT, false, 0, 0.5f); }
            pool(m, false, 0, 0.02f, 0, 8.8f, alpha(0xFFC8E84A, 0.62f * warm));
            for (int i = 0, n = m.some(12, 5); i < n; i++) { float s = i % 2 == 0 ? 1 : -1, f = frac((t - 48) * 0.022f + rnd(i, 5)), x = (s > 0 ? 4.0f : -3.4f) + 2.2f * (rnd(i, 6) - 0.5f) + 0.6f * sin(t * 0.12f + i), z = (s > 0 ? 5.6f : -5.0f) + 2.2f * (rnd(i, 7) - 0.5f) - s * 1.4f * f; flake(m, PETAL, x, 4.6f * (1 - f) + 0.05f, z, 0.18f, t * 0.14f + i, clamp(f * 8) * clamp((1 - f) * 5) * warm, 0xFFFFE4EA); }
        }
        int n = count(m, FRIENDS, 5);
        for (int i = -1; i < n; i++) {
            float x = i < 0 ? 0 : place(m, FRIENDS, i, 0), y = i < 0 ? -0.1f : place(m, FRIENDS, i, 1), z = i < 0 ? 0.1f : place(m, FRIENDS, i, 2), late = i < 0 ? 0 : 1 + i;
            if (i >= 0) { float g = smooth((t - 40 - late) / 13), on = 1 - smooth((t - 84) / 8); if (g > 0 && on > 0) { for (int k = 0; k <= 8; k++) { float f = k / 8f * g, w = sin(f * PI) * 0.5f * sin(f * 7 + i * 2); way(x * f + w * z / 6, mix(0.10f, y + 0.10f, f) + 0.06f * sin(f * 9), 0.95f + (z - 0.95f) * f - w * x / 6, 0.105f * on * (1 - 0.35f * k / 8)); } sap(m, on); } }
            climb(m, t, x, y, z, 52 + late, 88, i + 1, n > 2 ? 2 : 3); puffs(m, t - 55 - late, 16, 3, x, y + 0.5f, z, 1.6f, 1.2f, 0.48f, 0xD8F2DC5A, i);
        }
    }
    /** How far a thing at this distance has grown when the wave has passed it, with a small bounce. */
    private static float grown(float t, float wave, float r, float slow) { return t < 50 ? spring((wave - r) / slow * 1.35f) : spring(Math.max((wave - r) / slow * 1.35f, (t - 44) / 12)); }
    /** The garden folds itself: what stands far out comes in first. 1 = as it was, 0 = in the seed. */
    private static float fold(float t, float r) { return 1 - smooth((t - 88 - 0.45f * (9 - Math.min(9, r))) / 14); }
    /** One thing of the garden: it grows up from the ground and gets thicker, and at the end it slides into the seed. */
    private static void thing(MagicMesh m, float t, float wave, Props.Model d, float x, float z, float yaw, float size, float high, float slow, float sway) {
        float r = len(x, 0, z), up = clamp((t - 30 - r * 1.5f) / slow), k = fold(t, r); if (up <= 0 || k <= 0.01f) return;
        float g = spring(up); at(A, x * k, 0, 0.95f * (1 - k) + z * k, yaw + 2.2f * (1 - k), 0, 0.012f * sway * sin(t * 0.09f + x), size * mix(0.55f, 1, g) * k); hot = 0.5f * clamp((1 - k) * 1.6f); tone = PALE; if (d == OracleModels2.BLOOMTREE) { A[12] = size * mix(0.12f, 1, g) * k; put(m, d, A); } else put(m, d, A, -1, high * smooth(up * 1.15f) + 0.05f);
    }
    /** Small flat things that sail through the air: a petal, a red maple leaf, a green leaf; an oak leaf is the model. */
    private static final int PETAL = 0, MAPLE = 4, GREENLEAF = 8, OAK = -1;
    private static final float[] CUT = {@PETALX0@f, @PETALY0@f, @PETALX1@f, @PETALY1@f, @REDLEAFX0@f, @REDLEAFY0@f, @REDLEAFX1@f, @REDLEAFY1@f, @LEAFX0@f, @LEAFY0@f, @LEAFX1@f, @LEAFY1@f};
    private static void flake(MagicMesh m, int kind, float x, float y, float z, float size, float turn, float on, int col) {
        if (on < 0.05f) return; if (kind == OAK) { put(m, OracleModels.OAKLEAF, at(C, x, y, z, turn * 0.7f, 0.9f * sin(turn), 0.8f * cos(turn * 1.3f), size * on * 2.1f)); return; } turn(turn * 0.7f, 0.9f * sin(turn), 0.8f * cos(turn * 1.3f)); float s = size * on, w = s * (kind == MAPLE ? 1 : kind == PETAL ? 0.8f : 0.5f);
        float v = kind == PETAL ? 0.22f * w : w;      // a petal is narrow where it grew
        m.node(x - R[0] * v - R[6] * s, y - R[1] * v - R[7] * s, z - R[2] * v - R[8] * s, CUT[kind], CUT[kind + 3], col); m.node(x + R[0] * v - R[6] * s, y + R[1] * v - R[7] * s, z + R[2] * v - R[8] * s, CUT[kind + 2], CUT[kind + 3], col);
        m.node(x - R[0] * w + R[6] * s, y - R[1] * w + R[7] * s, z - R[2] * w + R[8] * s, CUT[kind], CUT[kind + 1], col); m.node(x + R[0] * w + R[6] * s, y + R[1] * w + R[7] * s, z + R[2] * w + R[8] * s, CUT[kind + 2], CUT[kind + 1], col); m.net(KIT, false, 2);
    }
    /** A burst of them: thrown out and up, then they sail down turning. */
    private static void flurry(MagicMesh m, int kind, float s, float life, int n, float x, float y, float z, float wide, float high, float size, int col, int salt) {
        if (s <= 0 || s >= life) return; float u = s / life, out = ease(u * 1.3f);
        for (int i = 0; i < n; i++) { float a = i * 2.39996f + salt, r = wide * out * (0.5f + 0.6f * rnd(i, salt + 41)), h = high * (0.45f + 0.75f * rnd(i, salt + 42)), Y = y + h * (ease(u * 2.2f) - 1.05f * u * u) - y * u * u; flake(m, kind, x + sin(a + u) * r, Math.max(0.06f, Y), z + cos(a + u) * r, size * (0.7f + 0.6f * rnd(i, salt + 43)), s * 0.35f + i * 1.7f, clamp(u * 10) * clamp((1 - u) * 5), col); }
    }
    /** Thick golden-green sap climbs up somebody from the feet to the crown, three threads that lean and meet, with a drop at each head; warm light behind them. */
    private static void climb(MagicMesh m, float t, float x, float y, float z, float from, float until, int salt, int threads) {
        float lit = span(t, from + 2, from + 8, until - 6, until + 4); if (t < from || t > until + 4) return;
        m.halo(x, y + 1.1f, z, 0.6f, 2.3f, alpha(GOLD, 0.60f * lit)); pool(m, false, x, y + 0.01f, z, 1.3f, alpha(0xFFE6E04A, 0.55f * lit));
        for (int i = 0; i < threads; i++) {
            float head = smooth((t - from - i * 1.3f) / 15), foot = smooth((t - until + 14 - i) / 15), on = clamp((head - foot) * 9); if (on <= 0) continue; float a0 = i * TAU / threads + salt * 0.8f + 0.4f, X = 0, Y = 0, Z = 0;
            for (int k = 0; k <= 4; k++) { float f = mix(foot, head, k / 4f), a = a0 + 0.55f * sin(f * 3.2f + i) , r = 0.62f - 0.10f * f + 0.10f * sin(f * 8 + t * 0.14f + i * 2) - 0.34f * smooth((f - 0.75f) * 4); X = x + cos(a) * r; Y = y + 0.06f + 2.25f * f; Z = z + sin(a) * r; way(X, Y, Z, (0.035f + 0.062f * smooth(k / 4f)) * on); }
            sap(m, 1); if (i == 0) drop(m, X, Y + 0.06f, Z, 0.17f * on, 0, 1, 0);
        }
    }

    /** Soft puffs of pollen that burst out of a place, slow down and hang: {@code s} = ticks since the burst. */
    private static void puffs(MagicMesh m, float s, float life, int n, float x, float y, float z, float wide, float high, float size, int argb, int salt) {
        if (s <= 0 || s >= life) return; float u = s / life, out = ease(u * 1.5f);
        for (int i = 0; i < n; i++) { float a = i * TAU / n + salt * 1.3f, r = wide * out * (0.75f + 0.4f * rnd(i, salt + 3)), h = high * out * (0.2f + rnd(i, salt + 5)); brush(m, PUFF, false, x + sin(a) * r, y + h, z + cos(a) * r, size * (0.5f + 0.8f * out) * (0.8f + 0.4f * rnd(i, salt)), a + u, alpha(argb, clamp(u * 9) * (1 - u * u))); }
    }
