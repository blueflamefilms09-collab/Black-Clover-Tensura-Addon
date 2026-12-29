
    // ------------------------------------------------------------------ An Apple Each
    private static final float[] BRANCH = {0, 1.15f, 3, 1.15f, 11, -0.10f, 14, 0.03f, 20, 0, 22, 0.05f, 25, 0.16f, 28, 0.05f, 33, 0.08f, 36, -0.02f, 43, 1.25f, 52, 1.3f}, RIPE = {0, 0, 14, 0, 19.5f, 1, 52, 1};
    /** The shadow of leaves falls where no tree stands; a long old apple branch full of blossom bends down out of nowhere; over every friend one blossom drops its white, swells and is a golden apple with a red cheek; it falls into their hands and bursts into warm light; the branch springs up again and one leaf sails after it. */
    private static void apples(MagicMesh m, float t) {
        if (t <= 0 || t >= 52) return;
        float shade = span(t, 1, 8, 34, 44), bend = key(t, BRANCH), there = smooth((t - 2) / 5) * (1 - smooth((t - 39) / 6)), S = 1.42f, warm = span(t, 22, 25, 34, 42);
        for (int i = 0; i < 7; i++) { float a = i * 1.05f, r = i == 6 ? 0 : 3.5f; print(m, SHADE, 0.6f + sin(a) * r, 0.05f, 0.4f + cos(a) * r, 2.5f, i * 1.3f + 0.05f * sin(t * 0.15f + i), alpha(0xFF0C2A14, 0.30f * shade)); } pool(m, false, 0.6f, 0, 0.8f, 6.0f, alpha(0xFF1E4A22, 0.42f * shade));
        final float X = 1.2f, Y = 8.0f, Z = -7.0f, YAW = -0.16f;
        if (there > 0.02f) {
            at(B, X, Y + 1.2f * (1 - there), Z, YAW, bend, 0.06f * sin(t * 0.12f), 1); on(A, B, 0, -1.9f * S, 5.4f * S, 0, 0, 0, S * mix(0.6f, 1, there)); put(m, OracleModels.BOUGH, A);
            for (int i = 0; i < 6; i++) { float a = i * 1.05f; brush(m, PUFF, false, X + 0.9f * cos(a) * there, Y + 0.3f + 0.8f * sin(a) * there, Z - 0.5f + 0.5f * sin(a * 2), 1.15f * there, a + t * 0.03f, alpha(i % 2 == 0 ? 0xFFE8F6D0 : 0xFF9CCB6A, 0.85f * there)); }        // where it reaches through from its own garden
            for (int i = 0; i < 4; i++) { float lz = -3.4f + 1.5f * i, lx = (i % 2 == 0 ? 0.55f : -0.60f), grow = spring((t - 9 - i) / 8); if (grow <= 0.02f) continue; float x = spot(A, 0, lx, 1.35f - 0.12f * i, lz), y = spot(A, 1, lx, 1.35f - 0.12f * i, lz), z = spot(A, 2, lx, 1.35f - 0.12f * i, lz); put(m, OracleModels.APPLE, at(C, x, y - 1.0f * grow, z, i * 1.9f, 0, 0.14f * sin(t * 0.22f + i), 0.80f * grow)); }
            for (int i = 0, n = m.some(12, 5); i < n; i++) { float f = frac((t - 8) * 0.03f + rnd(i, 51)); if (t < 9) break; float x = 3.6f * (rnd(i, 52) - 0.5f), z = -4 + 8 * rnd(i, 53); flake(m, PETAL, x + 0.7f * sin(t * 0.1f + i), 6.0f * (1 - f) + 0.1f, z + 0.8f * f, 0.17f, t * 0.16f + i * 2, clamp(f * 8) * clamp((1 - f) * 5) * there, 0xFFFFEAEE); }
        }
        int n = count(m, FRIENDS, 5);
        for (int i = -1; i < n; i++) {
            if (i < 0 && n > 3) continue;
            float x = i < 0 ? 0 : place(m, FRIENDS, i, 0), y = i < 0 ? 0 : place(m, FRIENDS, i, 1), z = i < 0 ? 0.75f : place(m, FRIENDS, i, 2), s = t - 1.0f * Math.max(0, i), land = 22; if (s < 5) continue;
            float reach = smooth((s - 6) / 7) * (1 - smooth((s - 30) / 8)), hang = y + 3.45f + 0.10f * sin(s * 0.25f), drop = clamp((s - 19.6f) / 2.4f), kick = 0.35f * span(s, 20, 21.5f, 22, 28);
            // a twig bends over to them out of the branch
            if (there > 0.05f && reach > 0.03f) {
                float lz = i < 0 ? -0.6f : clamp((z + 3.4f) / 8) * 2.6f - 2.4f, sx = spot(A, 0, 0, 1.55f, lz), sy = spot(A, 1, 0, 1.55f, lz), sz = spot(A, 2, 0, 1.55f, lz), ex = mix(sx, x, reach), ey = mix(sy, hang + 0.55f + kick, reach), ez = mix(sz, z, reach), top = Math.max(sy, ey) + 0.9f * reach;
                for (int k = 0; k <= 6; k++) { float f = k / 6f, u = 1 - f; way(u * u * sx + 2 * u * f * mix(sx, ex, 0.62f) + f * f * ex, u * u * sy + 2 * u * f * top + f * f * ey, u * u * sz + 2 * u * f * mix(sz, ez, 0.62f) + f * f * ez, 0.85f * (0.35f + 0.65f * reach)); } bend(m, OracleModels.TWIG, 4, 1, 0, 0, 0.5f);
                float open = spring((s - 9) / 4), ripe = key(s, RIPE);
                if (ripe < 0.35f) put(m, OracleModels.BLOSSOM, at(C, ex, ey - 0.02f, ez, i, PI, 0, 2.3f * open * (1 - ripe)));
                if (ripe > 0.02f && drop <= 0) { hot = 0.85f * (1 - smooth((ripe - 0.4f) / 0.6f)); tone = 0xFF9CD048; put(m, OracleModels.APPLE, at(C, ex, ey - 0.02f - 1.02f * mix(0.2f, 1.15f, ripe), ez, 0.8f + i, 0, 0.10f * sin(s * 0.3f), mix(0.2f, 1.15f, ripe))); m.halo(ex, ey - 0.55f, ez, 0.3f, 1.25f * ripe, alpha(GOLD, 0.65f * ripe)); }
            }
            flurry(m, PETAL, s - 14, 16, 5, x, hang + 0.3f, z, 0.9f, 0.4f, 0.20f, 0xFFFFF4F0, i + 2);
            if (s > 17.5f && s < 20.5f) brush(m, GLINT, false, x - 0.25f, hang - 0.05f, z + 0.1f, 0.45f * sin((s - 17.5f) / 3 * PI), 0.3f, 0xFFFFFFE8);
            float hands = i < 0 ? 1.35f : y + 1.15f;
            if (drop > 0 && drop < 1) { hot = 0.25f; put(m, OracleModels.APPLE, at(C, x, mix(hang - 0.65f, hands - 0.4f, drop * drop), z, 0.8f + i, 0, 0, 1.15f)); }
            if (s >= land) {
                float b = (s - land) / 5; if (b < 1) { m.halo(x, hands, z, 0.7f, (i < 0 ? 1.6f : 3.0f) * ease(b * 3), alpha(0xFFFFC22E, 1 - b * b)); hot = 0.15f + 0.6f * b; tone = 0xFFFFE27A; put(m, OracleModels.APPLE, at(C, x, hands - 0.4f - 0.2f * b, z, 0.8f + i + 0.5f * b, 0, 0, (i < 0 ? 0.9f : 1.15f + 0.65f * ease(b * 2)) * (1 - b * b * b))); }      // for a breath it swells and shines in their hands, then it is light
                puffs(m, s - land, 16, i < 0 ? 2 : 4, x, hands - 0.6f, z, 1.6f, 1.3f, i < 0 ? 0.34f : 0.50f, 0xC8FFD65A, i + 4); flurry(m, PETAL, s - land, 20, 6, x, hands, z, 1.7f, 1.6f, 0.17f, 0xFFFFE2E6, i + 9);
                float glow = span(s, land, land + 2, 38, 47); m.halo(x, y + 1.1f, z, i < 0 ? 1.6f : 0.6f, 2.1f, alpha(0xFFFFC83A, (i < 0 ? 0.45f : 0.75f) * glow)); pool(m, false, x, y + 0.01f, z, 1.5f, alpha(0xFFFFD85A, 0.6f * glow));
                for (int k = 0; k < 2; k++) { float f = frac((s - land) * 0.045f + k * 0.5f), a = k * PI + s * 0.09f; brush(m, GLINT, false, x + 0.6f * sin(a), y + 0.2f + 2.2f * f, z + 0.6f * cos(a), 0.34f * sin(f * PI) * glow, 0, 0xFFFFF6C8); }
            }
        }
        float f = clamp((t - 38) / 12.5f); if (f > 0 && f < 1) put(m, OracleModels.LEAF, at(C, 1.4f * sin(f * 9) * (1 - 0.4f * f), 5.4f * (1 - f) + 0.08f, 1.8f + 0.7f * f, 1.2f + f * 3, 1.3f + 0.6f * cos(f * 9), 0.8f * cos(f * 9), 1.1f * clamp(f * 8) * clamp((1 - f) * 7)));
    }
