
    // ------------------------------------------------------------------ One Leaf Carries
    /** Wind in the hair; behind them one great oak leaf rocks down; they step on it and it glides away with them, long and swaying, close over the ground, the stem up at the back like a rudder, small leaves in its wake; it tips them off gently, rocks on a little and lies down. The effect moves along with them. */
    private static void oneLeaf(MagicMesh m, float t) {
        if (t <= 0 || t >= 38) return;
        float come = smooth(t / 7.6f), ride = span(t, 7, 10, 23, 27), off = smooth((t - 25) / 9), rest = smooth((t - 32) / 5), rock = sin(t * 0.52f), x, y, z, yaw, pitch, roll;
        // it comes rocking from behind and above, slips under the feet, glides, goes on ahead and settles
        x = 2.6f * (1 - come) * sin(t * 0.85f) + 0.22f * ride * sin(t * 0.33f) + 2.6f * smooth(off * 1.7f); y = mix(5.6f, 0.16f, come) + 0.10f * ride * sin(t * 0.7f) + 0.45f * sin(smooth((off - 0.35f) / 0.65f) * PI) - 0.08f * off; z = mix(-5.6f, 0.10f, come) + 3.8f * off;
        yaw = 1.5f * (1 - come) + 0.10f * ride * sin(t * 0.33f + 1) - 1.0f * off; pitch = 0.45f * (1 - come) * sin(t * 0.85f + 1) + 0.15f * span(t, 7, 9, 10, 16) - 0.10f * span(t, 23, 26, 27, 31) + 0.16f * sin(off * 9) * (1 - off); roll = 0.75f * (1 - come) * cos(t * 0.85f) + 0.17f * ride * sin(t * 0.33f + 0.4f) + 0.40f * sin(off * 8) * (1 - off);
        at(A, x, y, z, yaw, pitch, roll, 1.32f * clamp(t * 0.6f) * (1 - 0.35f * rest)); gone = rest; pool(m, false, x, 0, z, 2.1f, alpha(0xFF14281A, 0.60f * clamp(1.3f - y * 0.3f) * clamp(t * 0.5f) * (1 - rest))); put(m, OracleModels.OAKBOAT, A);
        // the wind before it: a few soft bows that carry small leaves
        for (int i = 0; i < 5; i++) { float f = clamp((t - 0.5f - i * 0.8f) / 7), s = i % 2 == 0 ? 1 : -1; if (f <= 0 || f >= 1) continue; flake(m, OAK, s * (1.3f + 0.3f * sin(f * 6 + i)), 0.5f + 0.45f * i + 0.4f * sin(f * 7 + i), -4.5f + 8 * f, 0.36f, t * 0.4f + i, sin(f * PI), i % 2 == 0 ? WHITE : 0xFFFFD890); }
        // it takes them along: a gust under the leaf, leaves fly up on both sides
        for (int s = -1; s <= 1; s += 2) puffs(m, t - 7.4f, 14, 4, s * 1.5f, 0.05f, -1.2f, 1.7f, 0.9f, 0.55f, 0xD0E8D49A, 2 + s); flurry(m, OAK, t - 7.4f, 18, 12, 0, 0.3f, -0.6f, 3.0f, 2.2f, 0.42f, WHITE, 1);
        if (ride > 0.02f) {
            // the wake: two bands of moved air that swing from the edges of the leaf far back, and small leaves tumbling in them
            for (int s = -1; s <= 1; s += 2) {
                for (int k = 0; k <= 9; k++) { float f = k / 9f; m.point(x + s * (0.85f + 1.0f * f) + 0.35f * f * sin(t * 0.5f - f * 6), 0.30f + 0.75f * f * f + 0.10f * sin(t * 0.6f - f * 7), -1.2f - 7.0f * f * ride, 0.46f * (1 - 0.5f * f), alpha(blend(0xFFFFF2C8, 0xFFE8B050, f), ride * 0.95f * clamp(f * 6) * (1 - f))); } m.ribbon(SOFT, false, 0, 0.5f);
            }
            for (int i = 0, n = m.some(16, 8); i < n; i++) { float f = frac(t * 0.065f + i * 0.381f), a = i * 2.4f + f * 5; flake(m, i % 4 == 3 ? GREENLEAF : OAK, x * (1 - f) + (0.6f + 1.5f * f) * sin(a), 0.35f + 1.3f * f + 0.6f * f * cos(a), -1.6f - 7.0f * f, 0.36f + 0.24f * rnd(i, 71), t * 0.45f + i, clamp(f * 8) * clamp((1 - f) * 3) * ride, i % 3 == 0 ? 0xFFFFD890 : WHITE); }
            for (int i = 0; i < 5; i++) { float f = frac(t * 0.09f + i * 0.2f); brush(m, PUFF, false, 0.9f * sin(i * 2.4f), 0.20f + 0.35f * f, -1.4f - 5 * f, 0.45f + 0.7f * f, i + t * 0.1f, alpha(0xFFD8CFA0, 0.55f * ride * sin(f * PI))); }
        }
        puffs(m, t - 26, 10, 4, 0, 0.05f, 0.3f, 1.2f, 0.5f, 0.42f, 0xC0E8D49A, 5); flurry(m, OAK, t - 33, 5, 4, x, 0.1f, z, 1.2f, 0.5f, 0.28f, WHITE, 3);
    }
