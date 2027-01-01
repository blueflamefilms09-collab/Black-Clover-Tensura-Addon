
    // ------------------------------------------------------------------ Two Leaves Open
    private static final float[] BREATHE = {0, 32, 5, 54, 8, 54, 13, 39, 20, 45, 24, 42, 42, 43, 51, 30, 58, 32}, STEM_UP = {0, 0, 9, 0, 12, 0.30f, 14.5f, 0.55f, 19, 1.06f, 23, 1, 43, 1, 53, 0}, OPEN = {0, 0, 14.5f, 0, 20, 1.14f, 23.5f, 0.94f, 27, 1, 42, 1, 48, 0};
    /** They breathe on the seed, it cracks; a seedling as thick as an arm climbs out of the hands, nods, straightens and unfolds two huge round leaves over everybody; sap falls from the tips, one heavy drop on each friend; the leaves fold like hands and sink back into the seed. */
    private static void twoLeaves(MagicMesh m, float t) {
        if (t <= 0 || t >= 58) return;
        seedAt(key(t, BREATHE)); float sy0 = seedY + 0.12f, sz0 = seedZ, up = key(t, STEM_UP), open = key(t, OPEN), sway = sin(t * 0.13f), nod = span(t, 9, 13, 14, 19), lit = span(t, 18, 24, 40, 50);
        // the breath: two soft wisps of warm air that end on the seed, and the seed answers
        for (int i = 0; i < 4; i++) { float f = clamp((t - 2.5f - i * 1.3f) / 5); if (f > 0 && f < 1) brush(m, PUFF, false, 0.16f * sin(i * 2.1f) * f, mix(1.62f, sy0 + 0.05f, f), mix(0.42f, sz0 + 0.18f, f), 0.10f + 0.20f * f, i + t * 0.1f, alpha(0xFFFFF8D8, 0.7f * sin(f * PI))); }
        float crack = span(t, 7, 10, 16, 24); if (crack > 0) { brush(m, GLINT, false, 0, sy0 + 0.06f, sz0, 0.75f * crack, t * 0.05f, 0xFFFFF6C0); m.halo(0, sy0, sz0, 0.1f, 0.9f * crack, alpha(GOLD, 0.7f * crack)); }
        if (up <= 0.01f) return;
        // the stem: it comes out bent like a hook, and straightens
        float high = 4.75f * up, topX = 0.35f * sway * up, topY = sy0 + high, topZ = sz0 + 0.45f * up + 1.0f * nod * up;
        for (int k = 0; k <= 10; k++) { float f = k / 10f, hook = clamp((f - 0.55f) / 0.45f); way(topX * f * f, sy0 + high * f - 0.95f * nod * hook * hook * up, sz0 + (topZ - sz0) * f * f + 0.35f * nod * sin(hook * PI) + 0.10f * sin(f * 5 + t * 0.1f) * f, mix(0.13f, 0.27f, smooth(f * 1.6f)) * (0.45f + 0.55f * up) * (1 - 0.30f * f)); }
        warmA = 0.55f * (1 - lit * 0.4f); tone = 0xFFF2F6D0; topY -= 0.95f * nod * up; bend(m, OracleModels.STALK, 4, 1, 0, 0, 0.8f);
        // the two leaves: closed like hands over the tip, then wide open, a green roof, a little askew so that every side sees both
        float axis = 0.72f, big = 2.35f * mix(0.30f, 1, smooth((up - 0.3f) / 0.7f)) * (0.35f + 0.65f * smooth(open * 1.5f));
        for (int s = 0; s < 2; s++) {
            float k = s == 0 ? 1 : -1, pitch = mix(1.50f, 0.36f + 0.05f * sin(t * 0.17f + s * 2), open) - 0.35f * nod; at(A, topX, topY - 0.05f, topZ, axis + s * PI, pitch, 0.06f * k * sway, big); hot = 0.20f + 0.16f * lit; tone = 0xFFB4E24A; put(m, OracleModels.SEEDLEAF, A);
            // the veins fill with sap: one along the middle, two to the sides
            if (lit > 0.02f) for (int v = 0; v < 3; v++) { float run = smooth((t - 18 - v) / 7), a = v == 0 ? 0 : v == 1 ? 0.62f : -0.62f, from = v == 0 ? 0.05f : 0.55f; for (int j = 0; j <= 4; j++) { float f = j / 4f * run, l = v == 0 ? 0.05f + 1.90f * f : 0.85f * f, x = sin(a) * l, z = v == 0 ? l : from + cos(a) * l; way(spot(A, 0, x, 0.06f, z), spot(A, 1, x, 0.06f, z) - 0.02f, spot(A, 2, x, 0.06f, z), (v == 0 ? 0.13f : 0.085f) * lit * (1 - 0.55f * f)); } sap(m, 1); }
            // slow heavy drops from the tip
            for (int d = 0; d < 3; d++) { float f = (t - 21 - d * 6 - s * 3) / 11, w = (d - 1) * 0.55f; if (f <= 0 || f >= 1) continue; float hang = clamp(f / 0.45f), go = clamp((f - 0.45f) / 0.55f), x = spot(A, 0, w, -0.05f, 1.95f - 0.35f * Math.abs(w)), y = spot(A, 1, w, -0.05f, 1.95f - 0.35f * Math.abs(w)), z = spot(A, 2, w, -0.05f, 1.95f - 0.35f * Math.abs(w)); drop(m, x, mix(y, 0.1f, go * go), z, 0.30f * hang * clamp((1 - go) * 8), 0, 1, 0); if (go > 0.9f) puffs(m, (go - 0.9f) * 60, 9, 3, x, 0.1f, z, 0.8f, 0.5f, 0.3f, 0xFFF2DC5A, d); }
        }
        // green shade and warm light under the roof
        float roof = lit * clamp(open); pool(m, false, topX, 0, topZ, 5.2f, alpha(0xFF1E4A22, 0.42f * roof)); for (int i = 0; i < 4; i++) { float a = axis + i * PI / 2; print(m, SHADE, topX + 2.3f * sin(a), 0.05f, topZ + 2.3f * cos(a), 2.4f, i * 1.3f, alpha(0xFFC6DC62, 0.60f * roof)); }
        puffs(m, t - 19.5f, 15, 7, topX, topY + 0.2f, topZ, 4.4f, 1.5f, 0.55f, 0xD0E4E85A, 3);
        for (int i = 0, n = m.some(12, 5); i < n; i++) { float f = frac(t * 0.02f + rnd(i, 31)), a = i * 2.4f, r = 0.8f + 3.0f * rnd(i, 32); brush(m, GLINT, false, topX + sin(a + t * 0.02f) * r, 0.4f + (topY - 0.6f) * f, topZ + cos(a + t * 0.02f) * r, 0.26f * sin(f * PI) * roof, 0, 0xFFFFF2B0); }
        // one drop for everybody: it runs off the leaf, falls slowly, bursts over them and climbs down as light
        int n = count(m, FRIENDS, 5);
        for (int i = 0; i < n; i++) {
            float x = place(m, FRIENDS, i, 0), y = place(m, FRIENDS, i, 1), z = place(m, FRIENDS, i, 2), s = t - 20 - 2.2f * i, dx = x - topX, dz = z - topZ, l = Math.max(0.3f, len(dx, 0, dz)), r = Math.min(l, 4.4f), ex = topX + dx / l * r, ez = topZ + dz / l * r, ey = topY + 0.45f; if (s <= 0) continue;
            float swell = clamp(s / 5), go = clamp((s - 5) / 7);
            if (go < 1) { drop(m, mix(ex, x, go), mix(ey, y + 2.1f, go * go), mix(ez, z, go), 0.62f * swell * (1 + 0.10f * sin(t)), 0, 1, 0); m.halo(mix(ex, x, go), mix(ey, y + 2.1f, go * go) + 0.1f, mix(ez, z, go), 0.2f, 0.8f * swell, alpha(GOLD, 0.7f)); }
            else { splash(m, (s - 12) * 1.5f, 6, x, y + 1.9f, z, 1.6f, 0.9f, 0.20f); puffs(m, s - 12, 14, 4, x, y + 1.2f, z, 1.4f, 1.2f, 0.40f, 0xD0F2DC5A, i); climb(m, t, x, y, z, 31 + 2.2f * i, 48, i + 3, 2); }
        }
        // the end: a last green light runs into the seed
        float in = span(t, 47, 52, 53, 57); if (in > 0) { m.halo(0, sy0, sz0, 0.1f, 1.0f * in, alpha(LEAFY, 0.8f * in)); brush(m, GLINT, false, 0, sy0, sz0, 0.6f * in, t * 0.1f, 0xFFFFF6C0); }
    }
