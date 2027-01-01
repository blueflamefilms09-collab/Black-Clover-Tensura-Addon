
    // ------------------------------------------------------------------ Maple Keys
    private static final float[] TARGETS = {-1.6f, 0, 7.0f, 1.5f, 0, 8.2f, -2.6f, 0, 10.4f, 2.9f, 0, 11.2f};
    /** One small winged seed turns down past their face; then giant maple keys, each as long as an oar, hang over the foes, tilt, begin to spin, and come down one on each, nut first, and drill themselves in; a tiny maple comes up out of every hole, unfolds two red leaves and wilts. */
    private static void mapleKeys(MagicMesh m, float t) {
        if (t <= 0 || t >= 50) return;
        float s0 = t / 10.5f; if (s0 < 1) put(m, OracleModels.KEY, at(A, 0.42f + 0.10f * sin(t), mix(2.75f, 0.75f, s0), 0.75f, -t * 1.25f, 0, -1.05f, 0.20f * clamp(t * 0.7f) * clamp((1 - s0) * 6)));
        int real = count(m, TARGETS, 5), n = real <= 0 ? 0 : Math.max(3, real); if (real <= 0) n = 3;
        for (int i = 0; i < n; i++) {
            int j = real <= 0 ? 0 : i % real, same = i / Math.max(1, real); float x, y, z; if (real <= 0) { x = 0; y = 0; z = 7; same = i; } else { x = place(m, TARGETS, j, 0); y = place(m, TARGETS, j, 1); z = place(m, TARGETS, j, 2); for (int k = 0; k < j; k++) if (Math.abs(place(m, TARGETS, k, 0) - x) + Math.abs(place(m, TARGETS, k, 2) - z) < 0.5f) same++; }
            float dir = same * 2.2f + 0.6f, off = same > 0 ? 1.55f : 0.15f, land = 20 + 8f * i / Math.max(1, n - 1), s = t - land + 20; x += sin(dir) * off; z += cos(dir) * off * 0.8f; if (s <= 4) continue;
            float big = 1.42f * spring((s - 5) / 6), tilt = smooth((s - 9) / 6), fall = clamp((s - 14) / 6), in = clamp(s - 20), up = mix(7.6f + 0.5f * same + 0.12f * sin(t * 0.4f + i), 0.35f, fall * fall * (0.35f + 0.65f * fall)), stand = smooth((s - 23) / 5), leave = smooth((s - 31) / 6);
            float spin = s < 9 ? 0.10f * s : 0.9f + 0.075f * (s - 9) * (s - 9); if (s > 20) spin = 0.9f + 0.075f * 121 + 1.65f * 5 * ease((s - 20) / 7); spin += i * 1.7f; float sway = s < 14 ? 0.5f * sin(s * 0.55f + i) : 0;
            if (leave < 1) {
                float roll = -mix(0.25f, 1.18f, tilt) * (1 - 0.72f * stand) + 0.10f * sin(s * 2.2f) * in * (1 - stand), sink = 0.30f * in + 1.5f * leave; hot = 0.6f * leave; tone = 0xFF6A4A22; at(A, x + sway * (1 - fall), y + up - sink * 0.8f, z, spin, 0, roll, big * (1 - 0.4f * leave)); put(m, OracleModels.KEY, A);
                // the air it cuts: a wide soft band that follows the tip of the wing
                float whirl = clamp((s - 11) / 4) * (1 - clamp((s - 22) / 4)); if (whirl > 0.02f) for (int side = 0; side < 2; side++) { float rr = big * (side == 0 ? 2.55f : 1.55f), h = y + up - sink * 0.8f + big * (side == 0 ? 1.05f : 0.75f); for (int k = 0; k <= 8; k++) { float a = spin + PI / 2 - k * 0.27f, f = k / 8f; m.point(x + sin(a) * rr, h + 0.05f * k * (1 - fall), z + cos(a) * rr, (side == 0 ? 0.42f : 0.26f) * (1 - 0.7f * f), alpha(side == 0 ? 0xFFF2D070 : 0xFFFFF3C0, whirl * 0.70f * (1 - f))); } m.ribbon(SOFT, false, 0, 0.5f); }
            }
            float b = s - 20; if (b > 0) {
                if (b < 6) m.wave(x, y + 0.10f, z, 0, 1, 0, 3.0f, b / 6, 0xFFFFD070);
                puffs(m, b, 15, 5, x, y + 0.15f, z, 1.9f, 1.3f, 0.85f, 0xF08A6A3C, i); puffs(m, b, 10, 3, x, y + 0.5f, z, 1.2f, 1.6f, 0.62f, 0xE0F0C850, i + 5); flurry(m, MAPLE, b, 24, 7, x, y + 0.4f, z, 2.4f, 2.7f, 0.34f, WHITE, i);
                if (b < 14) pool(m, false, x, y, z, 1.5f, alpha(0xFF2A1C10, 0.85f * (1 - b / 14)));
                float sprout = spring((b - 7) / 6), wilt = smooth((t - 41) / 7); if (b > 7 && wilt < 1) { hot = 0.85f * wilt; tone = 0xFF5A3A20; put(m, OracleModels.MAPLET, at(A, x + 0.35f, y - 0.6f * wilt, z + 0.25f, i * 1.3f, 0.5f * wilt, 0.4f * wilt, 1.35f * sprout * (1 - 0.35f * wilt))); }
            }
        }
    }
