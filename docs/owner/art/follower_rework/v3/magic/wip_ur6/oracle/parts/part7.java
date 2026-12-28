
    // ------------------------------------------------------------------ Fairy Ring After Rain
    /** Of the nine toadstools: how high, how wide the cap, how it leans, how much later it comes. Not in order round the circle, one is only a button. */
    private static final float[] SHROOM = {4.6f, 1.75f, 0.10f, 0, 2.5f, 1.15f, -0.12f, 2.0f, 3.6f, 1.45f, 0.14f, 1.0f, 1.15f, 0.62f, 0, 3.0f, 5.0f, 1.95f, -0.08f, 0.5f, 2.9f, 1.25f, 0.16f, 1.8f, 4.1f, 1.55f, -0.12f, 0.8f, 2.1f, 1.0f, 0.10f, 2.4f, 3.3f, 1.35f, -0.14f, 1.3f};
    /** One drop falls; in a wide ring the moss swells in small lumps, and nine giant toadstools stand up out of them, up to five blocks high; they sway together and all puff at once: thick golden and violet clouds fill the middle and small lights dance in them; then the caps droop, turn to ink and are gone. */
    private static void fairyRing(MagicMesh m, float t) {
        if (t <= 0 || t >= 64) return;
        if (t < 8) { float f = clamp((t - 3) / 5); drop(m, 0, mix(1.5f, 0.1f, f * f), 0.75f, 0.20f * clamp(t / 2.5f) * (1 - clamp((t - 7.4f) * 2)), 0, 1, 0); }
        final float Z = 8, RING = 4.7f; m.hold(Z);
        float wet = span(t, 4, 10, 54, 63), puff = span(t, 15.5f, 17.8f, 18.2f, 22), cloud = span(t, 18, 23, 42, 56), sway = 0.10f * sin((t - 18) * 0.225f) * span(t, 20, 26, 44, 52);
        pool(m, false, 0, 0, Z, 6.6f, alpha(0xFF16301C, 0.70f * wet)); pool(m, false, 0, 0.02f, Z, 3.6f, alpha(0xFF7A48B8, 0.55f * cloud));
        for (int i = 0; i < 9; i++) {
            int o = i * 4; float h = SHROOM[o], w = SHROOM[o + 1], lean = SHROOM[o + 2], late = SHROOM[o + 3], a = i * TAU / 9 + 0.35f + 0.16f * sin(i * 5f), r = RING + 0.55f * sin(i * 7.3f), x = sin(a) * r, z = Z + cos(a) * r;
            float lump = spring((t - 3 - late) / 5) * (1 - 0.35f * smooth((t - 10) / 6)) * (1 - smooth((t - 55) / 7)), up = spring((t - 7.5f - late) / 7), droop = smooth((t - 44 - late * 1.6f) / 9), gone_ = smooth((t - 52 - late) / 8);
            if (lump > 0.03f) { put(m, OracleModels.MOSSLUMP, at(A, x, 0, z, i, 0, 0, (0.45f + 0.50f * w) * lump)); }
            if (up <= 0.02f || gone_ >= 0.99f) continue;
            float squash = puff * 0.14f, high = h * up * (1 - squash) * (1 - 0.55f * gone_), bow = lean * h * 0.5f + sway * h, dx = cos(a) * bow + sin(a) * 0.9f * droop, dz = -sin(a) * bow + cos(a) * 0.9f * droop, thick = (0.55f + 0.20f * h) * mix(0.6f, 1, clamp(up)) * (1 - 0.5f * gone_), tx = x + dx, ty = high, tz = z + dz;
            for (int k = 0; k <= 5; k++) { float f = k / 5f; way(x + dx * f * f, high * f - 0.05f, z + dz * f * f, thick); } warmA = warmB = 0.85f * smooth((droop - 0.3f) * 1.4f); tone = 0xFF241A2C; bend(m, OracleModels.STEM, 1, 1, 0, 0, 0);
            float open = smooth((t - 12 - late * 0.7f) / 5), size = w * mix(0.55f, 1, clamp(up)) * mix(0.72f, 1.05f, open) * (1 + 0.10f * puff) * (1 - 0.75f * gone_); Props.Model cap = i == 3 ? OracleModels.BUTTON : open < 0.35f ? OracleModels.BUTTON : h > 3 && droop < 0.4f ? OracleModels.CAP_FLAT : OracleModels.CAP_HIGH;
            aim(A, tx, ty - (cap == OracleModels.CAP_FLAT ? 0.10f : 0.42f) * size, tz, dx * 0.35f + 0.8f * sin(a) * droop, 1, dz * 0.35f + 0.8f * cos(a) * droop, i * 1.4f, size); hot = 0.90f * smooth((droop - 0.25f) * 1.5f); tone = 0xFF1C1426; put(m, cap, A);
            // each cap breathes out: gold above, violet falling to the middle; and it drips ink at the end
            puffs(m, t - 16.6f - late * 0.4f, 17, 2, tx - sin(a) * 0.9f, ty - 0.1f, tz - cos(a) * 0.9f, 1.3f * w, 0.9f, 1.25f, i % 2 == 0 ? 0xFFFFC62E : 0xFFA763E0, i);
            if (i % 3 == 0 && droop > 0.45f && droop < 1) { float f = frac(t * 0.10f + i * 0.37f); hot = 1; { float ix = tx + sin(a) * size * 0.8f, iz = tz + cos(a) * size * 0.8f; hot = 1; tone = 0xFF1C1426; put(m, OracleModels.DROP, at(C, ix, (ty - 0.3f) * (1 - f * f), iz, 0, 0, 0, 0.24f * sin(f * PI))); } }
            pool(m, false, x + sin(a) * 0.5f, 0.02f, z + cos(a) * 0.5f, 1.5f * droop, alpha(0xFF1C1426, 0.85f * droop * (1 - smooth((t - 56) / 7))));
        }
        // the clouds low in the middle, turning slowly, thick; and the lights in them
        if (cloud > 0.02f) {
            for (int i = 0, n = m.some(15, 8); i < n; i++) { float a = i * 2.39996f + t * 0.030f * (i % 2 == 0 ? 1 : -1), r = 3.7f * (float) Math.sqrt((i + 0.5f) / n), in = mix(1.35f, 1, smooth((t - 18) / 10)); brush(m, PUFF, false, sin(a) * r * in, 0.75f + 0.75f * rnd(i, 61) + 0.18f * sin(t * 0.12f + i), Z + cos(a) * r * in, (1.10f + 0.55f * rnd(i, 62)) * (0.6f + 0.4f * cloud), a * 0.6f + i, alpha(i % 3 == 0 ? 0xFFC98CF2 : i % 3 == 1 ? 0xFFFFC93A : 0xFF9A55D8, 0.80f * cloud)); }
            for (int i = 0, n = m.some(10, 5); i < n; i++) { float a = i * 2.4f + t * 0.11f, r = 0.8f + 3.0f * rnd(i, 63), hop = Math.abs(sin(t * 0.16f + i * 1.3f)); brush(m, GLINT, false, sin(a) * r, 1.0f + 2.2f * hop * (0.5f + 0.5f * rnd(i, 64)), Z + cos(a) * r, (0.30f + 0.18f * rnd(i, 65)) * cloud, t * 0.1f + i, i % 2 == 0 ? 0xFFFFF7C0 : 0xFFF6DCFF); }
        }
        m.hold(-1);
    }
