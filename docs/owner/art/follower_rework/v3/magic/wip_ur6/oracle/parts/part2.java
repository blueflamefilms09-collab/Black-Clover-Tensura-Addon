
    // ------------------------------------------------------------------ Something Hungry Grows Here
    /** How far the jaws stand open (radians each), how large they are, how high the hinge hangs. */
    private static final float[] JAW = {0, 0.05f, 17, 0.05f, 28, 0.86f, 37, 0.78f, 41.6f, 1.04f, 44, -0.03f, 46, 0.09f, 48.5f, 0, 51, 0.16f, 54, 0, 57, 0.15f, 60, 0, 65, 0, 68, 0.95f, 71, 0.80f, 76, 0.03f, 84, 0.03f}, JAW_BIG = {0, 0.02f, 7, 0.10f, 20, 0.62f, 28, 1.12f, 41, 1.18f, 44, 1.10f, 47, 1.24f, 51, 1.14f, 54, 1.24f, 57, 1.15f, 60, 1.23f, 66, 1.18f, 70, 0.95f, 76, 0.55f, 83, 0.02f},
            JAW_HIGH = {0, 0.1f, 8, 0.4f, 18, 2.3f, 28, 0.55f, 41, 0.50f, 44, 0.45f, 49, 1.15f, 54, 0.85f, 58, 1.2f, 64, 1.0f, 69, 0.7f, 77, 1.3f, 84, 0.1f};
    /** A sweet smell and a red shine under the leaves; a flytrap as large as a house unfolds on a thick bent stalk; vines draw everybody in; it waits one breath and claps shut; it chews, thinks, opens, spits them out and is a bud again. */
    private static void hungry(MagicMesh m, float t) {
        if (t <= 0 || t >= 84) return;
        final float Z = 8; m.hold(Z);
        float lure = span(t, 2, 10, 38, 44), leaves = spring((t - 4) / 12) * (1 - smooth((t - 74) / 9)), open = key(t, JAW), big = key(t, JAW_BIG), high = key(t, JAW_HIGH), shake = t > 30 && t < 42 ? 0.018f * sin(t * 2.3f) * clamp((t - 30) / 6) : 0;
        float yaw = 0.42f + 0.06f * sin(t * 0.11f), think = 0.16f * span(t, 58, 61, 64, 66), chew = t > 45 && t < 64 ? 0.05f * sin((t - 45) * 1.05f) : 0;
        pool(m, false, 0, 0, Z, 6.4f, alpha(0xFF20301A, 0.72f * leaves)); if (lure > 0) { pool(m, false, 0, 0.02f, Z, 3.6f, alpha(0xFFD02A4A, 0.75f * lure)); m.halo(0, 0.9f, Z, 1.5f, 3.4f, alpha(0xFFFF4A60, 0.60f * lure)); }
        for (int i = 0, n = m.some(9, 4); i < n; i++) { float f = frac(t * 0.028f + i * 0.381f), a = i * 2.4f + f * 1.4f, r = 1.2f + 3.4f * f; brush(m, PUFF, false, sin(a) * r, 0.5f + 1.3f * f, Z + cos(a) * r, 0.45f + 0.5f * f, a, alpha(i % 3 == 0 ? 0xFFFFD25A : 0xFFFF8FA8, 0.75f * lure * sin(f * PI))); }
        // the leaves on the ground
        for (int i = 0; i < 7; i++) { float a = i * TAU / 7 + 0.2f, late = clamp(leaves * 1.3f - 0.05f * i); if (late <= 0.02f) continue; at(A, sin(a) * 0.7f, 0.02f, Z + cos(a) * 0.7f, a, 0.10f + 0.65f * (1 - late) + 0.04f * sin(t * 0.12f + i), 0, late * (1.15f + 0.25f * (i % 2))); hot = 0.7f * smooth((t - 76) / 8); tone = 0xFF9A8A30; put(m, OracleModels2.TRAPLEAF, A); }
        // the bent stalk: out of the ground beside it, over in a bow, into the end of the hinge
        float cy = cos(yaw), sy = sin(yaw), end = 3.3f * big, tip = high + 0.15f, X = cy * end, W = Z - sy * end, g = smooth(t / 14) * (1 - smooth((t - 78) / 6)), bow = (2.2f + 0.4f * sin(t * 0.13f)) * g;
        if (g > 0.03f) { for (int k = 0; k <= 9; k++) { float f = k / 9f, u = 1 - f; way(X + cy * 1.9f * u * g + cy * 1.6f * sin(f * PI) * g, u * u * -0.3f + tip * f * f + bow * 1.5f * f * u * 2, W - sy * 1.9f * u * g - sy * 1.6f * sin(f * PI) * g, (0.62f - 0.18f * f) * g); } bend(m, OracleModels.STALK, 4 * 0.80f, 1, 0, 0, 0.6f); }
        // vines: they run out flat over the ground, take hold and draw in
        float out = smooth((t - 17) / 9), in = smooth((t - 27) / 14), there = out * (1 - smooth((t - 44) / 4));
        if (there > 0.02f) for (int i = 0; i < 6; i++) {
            float a = i * TAU / 6 + 0.5f, r = mix(mix(1.0f, 7.0f, out), 2.0f, in) * (1 + 0.05f * sin(t * 1.3f + i)), curl = 0.9f * smooth((t - 22) / 5); for (int k = 0; k <= 11; k++) { float f = k / 11f, w = 0.55f * sin(f * 6 - t * 0.35f + i * 2) * f * (1 - f) * 2.2f, hook = clamp((f - 0.72f) / 0.28f), q = curl * hook * 4.4f; way(sin(a) * r * f + cos(a) * (w + 0.55f * hook * sin(q)), 0.18f + 0.35f * sin(f * PI) + 1.15f * hook * hook * curl + 0.12f * sin(t + i) * hook, Z + cos(a) * r * f - sin(a) * (w + 0.55f * hook * sin(q)), 0.26f * (1 - 0.45f * f) * clamp(there * 2)); }
            warmB = 0.45f; tone = 0xFFE05A6A; bend(m, OracleModels.STALK, 4, 0, 1, 0, 0);
        }
        // the two jaws, their honey, a shine on the wet inside
        for (int s = 0; s < 2; s++) {
            at(A, 0, high, Z, yaw + s * PI + chew * (s == 0 ? 1 : -1), open + shake + (s == 0 ? think : -think), chew, big); put(m, OracleModels2.LOBE, A);
            if (open > 0.4f && t < 43) for (int i = 0; i < 5; i++) { float x = (i - 2) * 1.15f, y = 2.0f + 1.0f * rnd(i, s + 2), hang = 0.5f + 0.5f * frac(t * 0.04f + rnd(i, s)); float px = spot(A, 0, x, y, -0.55f), py = spot(A, 1, x, y, -0.55f), pz = spot(A, 2, x, y, -0.55f); drop(m, px, py, pz, 0.24f * big + 0.10f * hang, A[6] * 0.4f, 1, A[8] * 0.4f); if (i % 2 == 0) brush(m, GLINT, false, px, py + 0.2f, pz, 0.40f * span(frac(t * 0.05f + i * 0.3f), 0, 0.1f, 0.2f, 0.4f), 0, PALE); }
        }
        // shut: sap and dust fly; later it spits
        splash(m, t - 43.6f, 13, 0, 1.6f, Z, 5.2f, 5.0f, 0.42f); puffs(m, t - 43.6f, 15, 9, 0, 0.3f, Z, 5.4f, 1.6f, 1.25f, 0xFFA8C83C, 2); if (t > 43.6f && t < 52) { float f = (t - 43.6f) / 8.4f; m.wave(0, 0.25f, Z, 0, 1, 0, 7.5f, f, 0xFFFF9AA8); }
        splash(m, t - 66.5f, 12, 0, 1.8f, Z, 3.6f, 6.2f, 0.36f); puffs(m, t - 66.5f, 14, 6, 0, 1.2f, Z, 2.8f, 3.0f, 0.95f, 0xFFD6E04A, 4);
        m.hold(-1);
    }
    /** Thick drops of sap thrown up and out, and they fall again: {@code s} = ticks since then, {@code n} of them. */
    private static void splash(MagicMesh m, float s, int n, float x, float y, float z, float wide, float high, float size) {
        if (s <= 0 || s >= 16) return; float u = s / 16;
        for (int i = 0; i < n; i++) { float a = i * 2.39996f, r = wide * (0.55f + 0.6f * rnd(i, 14)), h = high * (0.6f + 0.6f * rnd(i, 15)), Y = y + 4 * h * u * (1 - u) - y * u * u, vy = 4 * h * (1 - 2 * u) - 2 * y * u; drop(m, x + sin(a) * r * u, Y, z + cos(a) * r * u, size * (0.6f + 0.6f * rnd(i, 16)) * clamp(u * 12) * clamp((1 - u) * 5), -sin(a) * r, -vy, -cos(a) * r); }
    }
