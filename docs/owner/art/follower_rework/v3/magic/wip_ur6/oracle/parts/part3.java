
    // ------------------------------------------------------------------ The Owl Already Knows
    private static final float[] WATCHED = {5.2f, 0, 5.0f, -4.6f, 0, 6.4f, 0.8f, 0, 9.4f}, LOOK = {0, 0, 17, 0, 22, 1.05f, 25, 1.05f, 32.5f, -3.5f, 36, 0.42f, 45, 0.70f, 57, -0.48f, 64, 0, 86, 0}, LID_L = {0, 0, 34.8f, 0, 36.2f, 1, 64, 1, 67, 0}, LID_R = {0, 0, 35.2f, 0, 36.6f, 1, 70, 1, 73, 0};
    /** A mossy stump grows behind them; the leaves on it are an owl eight blocks high. It turns its head left, then much too far right, and opens two eyes like lamps: whoever stands in their light stays where they are. It spreads the wings once without a sound, shuts one eye, then the other, and is a stump with leaves. */
    private static void owl(MagicMesh m, float t) {
        if (t <= 0 || t >= 86) return;
        final float Z = -4.4f, S = 1.02f; float stump = spring((t - 1) / 9) * (1 - smooth((t - 79) / 6)), grow = smooth((t - 7) / 11), fall = smooth((t - 72) / 9), breath = 1 + 0.012f * sin(t * 0.20f), left = key(t, LID_L), right = key(t, LID_R), look = key(t, LOOK), wings = spring((t - 41) / 8) * (1 - smooth((t - 57) / 8));
        pool(m, false, 0, 0, Z, 4.6f, alpha(0xFF14281A, 0.75f * clamp(stump)));
        at(A, 0, -1.9f * (1 - stump), Z, 0, 0, 0, S); put(m, OracleModels2.STUMP, A);
        // leaves come flying and are the owl; at the end they fall off again
        for (int i = 0, n = m.some(26, 10); i < n; i++) {
            float a = i * 2.39996f, h = 1.8f + 5.6f * rnd(i, 21), r = 1.7f; at(B, 0, 0, 0, 0, 0, 0, 1);
            if (t < 22) { float f = clamp((t - 3 - 9 * rnd(i, 22)) / 9); if (f <= 0 || f >= 1) continue; float R1 = mix(6.5f, r, ease(f)), b = a + 2.2f * (1 - f); put(m, OracleModels.LEAF, at(B, sin(b) * R1, mix(0.3f, h, smooth(f)), Z + cos(b) * R1, b + t * 0.4f, sin(t * 0.5f + i), 0.5f, 0.85f * clamp(f * 5))); }
            else { float f = clamp((t - 70 - 5 * rnd(i, 22)) / 11); if (f <= 0 || f >= 1) continue; float R1 = r + 2.6f * f; put(m, OracleModels.LEAF, at(B, sin(a + f) * R1, h * (1 - f * f) + 0.05f, Z + cos(a + f) * R1, a + t * 0.2f, sin(t * 0.4f + i) * (1 - f), 0.5f * cos(t * 0.35f + i) * (1 - f), 0.85f * clamp((1 - f) * 4))); }
        }
        if (grow <= 0.02f || fall >= 0.99f) return;
        float foot = 1.68f * S * stump, size = S * breath * mix(0.75f, 1, spring((t - 7) / 13)) * (1 - 0.30f * fall); at(A, 0, foot - 0.5f * fall, Z, 0, -0.03f * wings, 0, size); gone = clamp(fall * 1.15f); put(m, OracleModels2.OWLBODY, A, -2, 5.4f * smooth((t - 7) / 9));
        if (t > 12 && fall < 0.5f) put(m, OracleModels2.OWLFEET, on(B, A, 0, 0.02f, 0.55f, 0, 0, 0, 1 - fall * 1.6f));
        // the wings: folded they are gone into the body; they open wide, a little forward, and beat once
        if (wings > 0.03f) { float beat = 0.30f * sin((t - 41) * 0.42f); for (int s = 0; s < 2; s++) { float k = s == 0 ? 1 : -1; on(B, A, k * 1.25f, 4.15f, -0.15f, s == 0 ? -0.32f : PI + 0.32f, 0, mix(-1.35f, 0.30f, wings) + beat * wings, 1.30f * mix(0.45f, 1, wings)); put(m, OracleModels2.OWLWING, B); } }
        // the head turns for itself
        float up = spring((t - 13) / 8), tilt = 0.20f * span(t, 21, 24, 26, 29) - 0.16f * span(t, 46, 52, 56, 62); if (up <= 0.02f) return;
        on(B, A, 0, 4.95f - 3.2f * fall, 0.05f, look, -0.10f * span(t, 34, 38, 58, 66) - 0.10f * fall, tilt, 1.12f * up * (1 - 0.95f * smooth(fall * 1.7f))); float[] head = B; put(m, OracleModels2.OWLHEAD, head);
        for (int s = 0; s < 2; s++) {
            float k = s == 0 ? 1 : -1, open = s == 0 ? left : right, ex = spot(head, 0, k * 0.70f, 0.72f, 1.46f), ey = spot(head, 1, k * 0.70f, 0.72f, 1.46f), ez = spot(head, 2, k * 0.70f, 0.72f, 1.46f);
            if (open > 0.02f) { on(C, head, k * 0.70f, 0.72f, 1.34f, k * 0.24f, 0, 0, 1.30f); hot = 0.12f * open; tone = GOLD; put(m, OracleModels2.OWLEYE, C); }
            if (fall < 0.6f) { on(C, head, k * 0.70f, 0.74f + 0.26f * open, 1.36f, k * 0.24f, 1.25f * open, 0, 1.34f * (1 - 0.25f * open)); put(m, OracleModels2.OWLLID, C); }
            if (open < 0.03f) continue;
            // a lamp and its beam: a body of gold light, so that it stands against the sky too, and a clear core
            float w = look + k * 0.17f, reach = 14.5f, gx = sin(w) * reach, gz = Z + cos(w) * reach, on = open * (0.94f + 0.06f * sin(t * 0.7f + s));
            for (int i = 0; i <= 6; i++) { float f = i / 6f; m.point(mix(ex, gx, f), mix(ey, 0.25f, f), mix(ez, gz, f), 0.42f + 1.75f * f * open, alpha(blend(0xFFFFE070, 0xFFFFBE28, f), on * (i == 6 ? 0 : i == 0 ? 0.25f : 0.90f - 0.40f * f))); } m.ribbon(SOFT, false, 0, 0.5f);
            for (int i = 0; i <= 4; i++) { float f = i / 4f; m.point(mix(ex, gx, f), mix(ey, 0.25f, f), mix(ez, gz, f), 0.22f + 0.8f * f * open, alpha(PALE, on * (i == 4 || i == 0 ? 0 : 0.65f - 0.35f * f))); } m.ribbon(SOFT, true, 0, 0.5f);
            pool(m, false, gx, 0, gz, 3.3f * open, alpha(0xFFFFD24A, 0.72f * on)); pool(m, false, gx, 0.02f, gz, 1.8f * open, alpha(0xFFFFF4B8, 0.75f * on));
            brush(m, GLINT, false, ex, ey, ez, 0.42f * open, 0.2f * sin(t * 0.2f), alpha(0xFFFFF0A0, 0.8f)); m.halo(ex, ey, ez, 0.5f, (1.25f + 0.9f * span(t, 35.5f, 37, 38, 43)) * open, alpha(0xFFFFC02A, 0.8f * on));
            puffs(m, t - 36 - s, 14, 5, gx, 0.2f, gz, 2.9f, 2.0f, 1.0f, 0xFFFFDC6A, s + 6);
        }
        // whoever is seen: stands in light with a long shadow behind, and cannot move
        int n = count(m, WATCHED, 5); float held = span(t, 36, 38, 66, 74);
        if (held > 0.02f) for (int i = 0; i < n; i++) {
            float x = place(m, WATCHED, i, 0), y = place(m, WATCHED, i, 1), z = place(m, WATCHED, i, 2), dx = x, dz = z - Z, l = Math.max(0.5f, len(dx, 0, dz)); dx /= l; dz /= l;
            m.halo(x, y + 1.0f, z, 0.6f, 2.2f * held, alpha(0xFFFFD23A, 0.85f * held)); pool(m, false, x, y + 0.02f, z, 1.7f, alpha(0xFFFFE070, 0.8f * held));
            for (int k = 0; k <= 3; k++) m.point(x + dx * (0.3f + 1.6f * k), y + 0.09f, z + dz * (0.3f + 1.6f * k), 0.34f + 0.16f * k, alpha(0xFF101810, held * (0.75f - 0.22f * k))); m.blade(SOFT, false, 0, 0.5f, 0, 1, 0);
            for (int k = 0; k < 3; k++) { float a = k * TAU / 3 + t * 0.05f + i, u = frac(t * 0.03f + k * 0.33f); brush(m, GLINT, false, x + sin(a) * 0.75f, y + 0.3f + 1.9f * u, z + cos(a) * 0.75f, 0.42f * held * sin(u * PI), 0, 0xFFFFF3B0); }
        }
    }
