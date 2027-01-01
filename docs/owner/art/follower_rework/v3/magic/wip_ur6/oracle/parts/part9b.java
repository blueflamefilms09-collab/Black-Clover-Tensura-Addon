
    // ------------------------------------------------------------------ Under the Willow
    /** The tips of the hair creep into the earth; behind them a weeping willow grows, a leaning gold-grey trunk, and all round long curtains of hanging twigs come down, light green with silver backs, moving like water; what comes near is brushed back; at the end the twigs roll themselves up from below, and the trunk is hair again. */
    private static void willow(MagicMesh m, float t) {
        if (t <= 0 || t >= 64) return;
        float grow = smooth((t - 4) / 10), leave = smooth((t - 53) / 10), there = grow * (1 - leave), Z = -2.3f, S = 1.0f, breeze = 0.03f * sin(t * 0.10f);
        // hair creeps down and back into the ground
        float creep = smooth(t / 5) * (1 - smooth((t - 58) / 5)); if (creep > 0.02f && (t < 16 || t > 50)) for (int i = 0; i < 4; i++) { float a = (i - 1.5f) * 0.5f, g = creep; for (int k = 0; k <= 6; k++) { float f = k / 6f; way(0.16f * (i - 1.5f) + sin(a) * 1.4f * f * g, mix(1.0f, 0.06f, smooth(f * 1.5f)) - 0.20f * clamp(f * 5 - 4), -0.30f - (0.25f + 1.75f * f) * g + 0.10f * sin(f * 7 + i + t * 0.3f), 0.15f * (1 - 0.5f * f) * creep); } bend(m, OracleModels.STALK, 4, 1, 0, 0, 0.5f); }
        pool(m, false, 0, 0, -0.4f, 5.6f, alpha(0xFF16301C, 0.55f * there)); for (int i = 0; i < 4; i++) print(m, SHADE, i < 2 ? 2.1f : -2.1f, 0.05f, i % 2 == 0 ? 1.8f : -2.2f, 2.3f, i * 1.3f + 0.04f * sin(t * 0.1f), alpha(0xFFB8D66A, 0.48f * span(t, 14, 20, 48, 56)));
        if (there <= 0.02f) return;
        at(A, 0, -0.1f, Z, 0.3f, 0.10f + breeze, 0.05f, S * (0.35f + 0.65f * spring(grow)) * (1 - 0.6f * leave)); put(m, OracleModels.WILLOW, A, -1, 7 * smooth((t - 4) / 9));
        float cx = spot(A, 0, 0, 6.2f, 0), cy = spot(A, 1, 0, 6.2f, 0), cz = spot(A, 2, 0, 6.2f, 0), hit = span(t, 17, 19, 20, 27), seer = (float) Math.atan2(m.eye(0), m.eye(2));
        // the curtains: an inner crown of short ones, an outer ring that reaches the ground; two gaps wander round it, so that whoever stands inside is always seen
        for (int i = 0, n = m.some(28, 17); i < n; i++) {
            boolean in = i % 3 == 2; float a = i * TAU / n + 0.10f * sin(i * 3.1f), late = 1.6f * rnd(i, 81), down = smooth((t - 10 - late) / 7), up = smooth((t - 50 - 2.5f * rnd(i, 82)) / 8), long_ = down * (1 - up); if (long_ <= 0.03f) continue;
            float gap = in ? 0 : part(a - t * 0.045f) + part(a - t * 0.045f - PI), r = in ? 2.3f : 4.3f + 0.35f * rnd(i, 83) + 0.9f * hit, low = in ? 3.4f + 0.6f * rnd(i, 84) : 0.45f + 0.8f * rnd(i, 84), roof = cy + 0.75f + 0.25f * rnd(i, 85); a += gap * 0.25f * (in ? 0 : Math.signum(wrap(a - t * 0.045f)));
            if (!in) low = mix(low, 3.1f, smooth(1.3f * part((wrap(a - seer)) * 0.75f)));            // before your own eyes the curtain hangs higher, so that they are never hidden
            for (int k = 0; k <= 9; k++) {
                float f = k / 9f * long_, o = clamp(f / 0.30f), h = clamp((f - 0.24f) / 0.76f), wave = (0.10f + 0.34f * h) * sin(t * 0.21f - h * 4.2f + a * 3), q = r * sin(o * PI / 2) + wave + 0.55f * hit * h * h, b = a + 0.10f * h * sin(t * 0.16f - h * 3 + i), curl = up * clamp((k - 5) / 4f) * 0.7f;
                way(cx * (1 - o) + sin(b) * (q - curl), mix(cy + (roof - cy) * sin(o * PI * 0.75f) * 1.3f, low, h * h * 0.35f + h * 0.65f) + curl * 0.8f, mix(cz, -0.4f, o) + cos(b) * (q - curl), (in ? 0.85f : 0.98f) * (0.55f + 0.45f * clamp(h * 4)) * clamp(long_ * 2));
            }
            back = 0.70f; hot = 0; warmB = 0.10f; tone = 0xFFE6F2A0; bend(m, OracleModels.STRAND, 6, cos(a), 0, -sin(a), 0);
        }
        // the moment they are down: leaves and air are swept outward, close over the ground, all round
        if (t > 17 && t < 34) { float s = t - 17; for (int i = 0; i < 12; i++) { float a = i * TAU / 12 + 0.2f, u = s / 17, r = 4.0f + 3.0f * ease(u * 1.4f); brush(m, PUFF, false, sin(a) * r, 0.5f + 0.7f * u, cos(a) * r, 0.95f + 0.6f * u, a + u, alpha(i % 2 == 0 ? 0xFFDDF0B0 : 0xFFA8CC5E, 0.80f * clamp(s) * (1 - u) * (1 - u * 0.3f))); } }
        flurry(m, GREENLEAF, t - 17, 24, 14, 0, 1.4f, 0, 6.2f, 2.2f, 0.40f, 0xFFE8F8C0, 4);
        for (int i = 0, n = m.some(12, 5); i < n; i++) { float f = frac(t * 0.022f + rnd(i, 86)), a = i * 2.4f + f; flake(m, GREENLEAF, sin(a) * (2 + 2.2f * rnd(i, 87)) + 0.5f * sin(t * 0.12f + i), 5.6f * (1 - f) + 0.08f, cos(a) * (2 + 2.2f * rnd(i, 87)), 0.24f, t * 0.12f + i, clamp(f * 7) * clamp((1 - f) * 5) * span(t, 18, 24, 48, 56), 0xFFF0FFC8); }
    }
    /** 1 in the middle of a gap, 0 beside it; and an angle between -PI and PI. */
    private static float part(float a) { float w = wrap(a) / 0.55f; return w * w >= 1 ? 0 : 1 - w * w; }
    private static float wrap(float a) { a = frac(a / TAU + 0.5f) - 0.5f; return a * TAU; }
