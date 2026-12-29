
    // ------------------------------------------------------------------ Beanstalk in a Hurry
    /** Its leaps over the ground: from, to, how high, how far to the side. */
    private static final float[] LEAP = {2.4f, 8.6f, 4.1f, 0.9f, 8.3f, 14.4f, 4.7f, -0.9f, 14.1f, 20.2f, 4.0f, 0.7f};
    /** A speckled bean falls from the fingers, jumps twice, digs itself in; a beanstalk as thick as a barrel shoots away over the ground in high leaping bends, leaves as large as tables slap open left and right, pods pop; it stops as suddenly as it came, goes yellow from the far end back to the root and rustles down. */
    private static void beanstalk(MagicMesh m, float t) {
        if (t <= 0 || t >= 50) return;
        if (t < 8.5f) { float a = clamp(t / 3), b = clamp((t - 3) / 2.4f), d = clamp((t - 5.4f) / 1.8f), in = clamp((t - 7.2f) / 1.2f), z = 0.72f + 0.12f * a + 0.75f * b + 0.75f * d, y = t < 3 ? mix(1.25f, 0.18f, a * a) : t < 5.4f ? 0.18f + 3.6f * b * (1 - b) : 0.18f + 2.2f * d * (1 - d) - 0.6f * in; put(m, OracleModels.BEAN, at(A, 0.05f, y, z, 0.6f, -t * 0.9f, t * 0.4f, 1.15f)); }
        puffs(m, t - 7, 12, 5, 0, 0.05f, 2.5f, 1.3f, 1.3f, 0.6f, 0xF07A5A34, 1);
        if (t < 7) return;
        float dry = clamp((t - 28) / 12), down = t < 34 ? 0 : (t - 34) / 15;
        for (int i = 0; i < 3; i++) {
            int o = i * 4; float from = LEAP[o], to = LEAP[o + 1], high = LEAP[o + 2], side = LEAP[o + 3], start = 7.6f + 4.1f * i, g = clamp((t - start) / 4.6f), over = spring((t - start) / 7.5f); if (g <= 0) continue; g = 1 - (1 - g) * (1 - g);
            float late = (2 - i) * 0.16f, yellow = clamp(dry * 1.7f - late * 1.9f), fall = clamp(down * 1.5f - late), drop = fall * fall, here = 1 - smooth((fall - 0.70f) / 0.30f), shiver = 0.06f * sin(t * 1.9f + i) * span(t, 28, 32, 34, 40);
            // the leap itself: thick, with a tip that curls while it runs
            for (int k = 0; k <= 14; k++) { float f = k / 14f * g, y = arc(f) * high * (0.92f + 0.08f * over) * (1 - 0.94f * drop) - 0.55f * (1 - 4 * f * (1 - f)) * (1 - drop) - 0.1f, x = side * sin(f * PI * 2) + 0.14f * sin(f * 9 + t * 0.25f) + shiver; if (g < 1) { float c2 = clamp((k / 14f - 0.75f) / 0.25f); y += 0.9f * c2 * c2; } way(x, y, from + (to - from) * f, 0.60f * mix(0.55f, 1, clamp(g * 1.6f)) * (1 - 0.55f * smooth(g < 1 ? (k / 14f - 0.55f) / 0.45f : 0)) * (1 - 0.35f * drop)); }
            seen = here; tone = 0xFFD8A83A; warmA = warmB = 0.80f * yellow; bend(m, OracleModels.BEANSTALK, 10, 1, 0, 0, 1.5f);
            // leaves left and right, and pods
            for (int k = 0; k < 4; k++) {
                float f = 0.16f + 0.225f * k, s = t - start - 4.4f * f; if (s <= 0) continue; float slap = spring(s / 4.5f), y0 = arc(f) * high * (1 - 0.94f * drop) - 0.55f * (1 - 4 * f * (1 - f)) * (1 - drop) - 0.1f, x0 = side * sin(f * PI * 2) + 0.14f * sin(f * 9 + t * 0.25f) + shiver, z0 = from + (to - from) * f, k2 = k % 2 == 0 ? 1 : -1; if (f > g + 0.02f) continue;
                at(A, x0 + k2 * 0.45f, y0 + 0.35f, z0, k2 * (0.95f + 0.35f * (k - 1.5f)), mix(1.5f, 0.50f, slap) + 0.10f * sin(t * 0.3f + k + i) - 0.9f * drop, -0.55f * k2, 2.05f * clamp(slap + 0.15f) * here); hot = 0.80f * yellow; tone = 0xFFD8A83A; put(m, OracleModels.BEANLEAF, A);
                if (k == 1 || k == 2) { float pop = t - start - 11f - 2 * k; if (pop < 0) put(m, OracleModels.POD, at(B, x0 - k2 * 0.4f, y0 - 0.35f, z0, i + k, 0, 0.18f * sin(t * 0.5f + k), 1.35f * spring((s - 1.5f) / 5) * (1 + 0.12f * clamp(pop / 2 + 1)))); else { puffs(m, pop, 8, 2, x0 - k2 * 0.4f, y0 - 1.1f, z0, 1.0f, 0.4f, 0.36f, 0xD8D6E870, k); if (pop < 12) for (int b = 0; b < 1; b++) { float u = pop / 12, a = b * 2.4f + k * 2 + i; put(m, OracleModels.BEAN, at(B, x0 - k2 * 0.4f + sin(a) * 2.2f * u, Math.max(0.12f, y0 - 1.1f + 5 * u * (0.55f - u) * 2), z0 + cos(a) * 2.2f * u, a, t * 0.7f, 0, 0.95f * clamp((1 - u) * 5))); } } }
            }
            // it breaks out of the ground: earth and grass fly, everybody above goes up with it
            float b = t - start - 0.3f; puffs(m, b, 13, 4, 0, 0.1f, from + 0.4f, 1.9f, 1.8f, 0.95f, 0xF0745430, i); puffs(m, b - 2.2f, 12, 4, side * 0.5f, 1.4f, from + 3.0f, 1.9f, 2.6f, 0.80f, 0xD0C4E070, i + 4); flurry(m, GREENLEAF, b, 20, 5, 0, 0.6f, from + 1.4f, 2.4f, 3.4f, 0.34f, WHITE, i); flurry(m, GREENLEAF, t - 38 + 1.5f * i, 12, 4, side * 0.5f, 1.2f, from + 3, 2.6f, 0.9f, 0.30f, 0xFFF0C858, i + 6);
            pool(m, false, 0, 0, from + 0.2f, 1.7f, alpha(0xFF2A1C10, 0.85f * span(b, 0, 2, 26, 36)));
        }
    }
    /** The height of one leap, 0 at both ends and 1 in the middle, round on top. */
    private static float arc(float f) { return sin(clamp(f) * PI) * (0.86f + 0.14f * sin(clamp(f) * PI)); }
