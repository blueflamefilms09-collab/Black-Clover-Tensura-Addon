s=open('HqGate.java').read()
i=s.rindex('}')
s=s[:i]+'''
    // ------------------------------------------------------------------ Langris: no door. A round piece of the world is gone, cut clean; what is left there is grey static in a thin burning violet edge (episode 109)
    static final int INDIGO = 0xFF4618F2, HAIR = 0xFFC9B8FF, HAZE = 0xFF2C0CC0, HOLE = 0xFF241F2E, GRIT = 0xFFECE8F6;
    /** Nothing of a bite is drawn lower than this. */
    static float floor = -99;
    private static void disc(MagicMesh m, float x, float y, float z, float near, float a, float r, float u, float v, int c) { float p = cos(a) * r, q = sin(a) * r, X = x + F[3] * p + F[6] * q, Y = Math.max(floor, y + F[7] * q), Z = z + F[5] * p + F[8] * q; m.node(mix(X, m.eye(0), near), mix(Y, m.eye(1), near), mix(Z, m.eye(2), near), u, v, c); }
    private static void hoop(MagicMesh m, float x, float y, float z, float near, int n, float r0, float r1, int c0, int c1) { for (int i = 0; i <= n; i++) { float a = TAU * i / n; disc(m, x, y, z, near, a, r0, 0.5f, 0.5f, c0); disc(m, x, y, z, near, a, r1, 0.5f, 0.5f, c1); } m.net(SOFT, false, 2); }
    /** One round bite. {@code hot} 1 = just cut. {@code pass} 0 = its light and edge, 1 = the static inside, below 0 = all of it; bites that touch are drawn pass by pass and become one hole. */
    static void bite(MagicMesh m, float x, float y, float z, float r, float t, int seed, float hot, int pass) {
        if (r < 0.03f) return; m.facing(x, y, z, F); int n = r < 0.42f ? 12 : m.some(26, 16); float e = Math.max(0.014f + 0.022f * r, F[9] * 0.0032f);
        if (pass <= 0) { hoop(m, x, y, z, 0.000f, n, r + 0.4f * e, r + e + (0.07f + 0.15f * r) * (1 + 0.8f * hot), alpha(HAZE, 0.80f), alpha(HAZE, 0)); hoop(m, x, y, z, 0.001f, n, 0.96f * r, r + e, INDIGO, INDIGO); hoop(m, x, y, z, 0.002f, n, r - 0.2f * e, r + (0.25f + 0.4f * hot) * e, HAIR, HAIR); }
        if (pass != 0) { int f0 = (int) (t / 1.6f) + seed, q = f0 / 4 & 3; float cell = (f0 & 3) * 128 + 64;
            for (int i = 0; i <= n; i++) { float a = TAU * i / n; disc(m, x, y, z, 0.003f, a, 0, 0.5f, 0.5f, HOLE); disc(m, x, y, z, 0.003f, a, 0.985f * r, 0.5f, 0.5f, blend(HOLE, sin(a) > 0 ? 0xFF0A0714 : 0xFF4A4258, Math.abs(sin(a)) * 0.8f)); } m.net(SOFT, false, 2);
            for (int i = 0; i <= n; i++) { float a = TAU * i / n, b = a + q * PI / 2; for (int j = 0; j < 3; j++) { float f = j == 0 ? 0 : j == 1 ? 0.66f : 0.985f, h = sin(a) * f; disc(m, x, y, z, 0.004f, a, f * r, (cell + cos(b) * f * 62) * PX, (576 + sin(b) * f * 62) * PX, alpha(blend(GRIT, h > 0 ? 0xFF6A5E8C : WHITE, Math.abs(h) * 0.75f), 0.86f - 0.30f * Math.max(0, h))); } } m.net(OWN, false, 3);
            if (pass < 0) hoop(m, x, y, z, 0.005f, n, 0.80f * r, 0.99f * r, alpha(INDIGO, 0), alpha(INDIGO, 0.75f)); }
    }
    /** What a bite leaves in the ground: a smooth round bowl, earth in clean layers. {@code full} 1 = grown over again. */
    static void scoop(MagicMesh m, float x, float g, float z, float r, float deep, float full, float hot) {
        if (r < 0.06f || full > 0.98f) return; float h = Math.max(0.4f, m.eye(1) - g), X = m.eye(0) - x, Z = m.eye(2) - z, D = deep * r * (1 - full), dim = (HqGate.ground >> 8 & 255) / 138f; int n = m.some(24, 14), R = 6;
        for (int i = 0; i <= n; i++) { float a = TAU * i / n, c = cos(a), s = sin(a); for (int j = 0; j <= R; j++) { float b = PI / 2 * j / R, w = r * cos(b), d = D * sin(b), q = h / (h + d), px = X * (1 - q) + c * w * q, pz = Z * (1 - q) + s * w * q, k = Math.max(1, len(px, pz, 0) / (0.985f * r)); float lit = (0.72f - 0.34f * c * cos(b) + 0.12f * s) * (1 - 0.30f * sin(b)) * dim;
            m.node(x + px / k, g + 0.004f + 0.0025f * j, z + pz / k, (2 + 124 * Math.abs((i * 0.5f) % 2 - 1)) * KX, (443 + 60 * clamp(d / 1.3f + 0.03f)) * KX, 0xFF000000 | Math.min(255, (int) (330 * lit)) << 16 | Math.min(255, (int) (325 * lit)) << 8 | Math.min(255, (int) (335 * lit))); } } m.net(KIT, false, R + 1);
        for (int k = 0; k < 2; k++) { for (int i = 0; i <= n; i++) { float a = TAU * i / n, w = k == 0 ? 0.05f + 0.16f * hot : 0.025f; m.node(x + cos(a) * r * 0.985f, g + 0.026f + 0.003f * k, z + sin(a) * r * 0.985f, 0.5f, 0.5f, alpha(k == 0 ? INDIGO : HAIR, k == 0 ? 0.35f + 0.6f * hot : hot)); m.node(x + cos(a) * (r + w), g + 0.026f + 0.003f * k, z + sin(a) * (r + w), 0.5f, 0.5f, alpha(k == 0 ? HAZE : INDIGO, k == 0 ? 0 : hot)); } m.net(SOFT, false, 2); }
    }
    /** Langris before the elf (episode 80): a small rose ball in a dark violet shell, deep violet light round it, black threads that rise off it. */
    static void rose(MagicMesh m, float x, float y, float z, float r, float t, int seed, float dx, float dy, float dz) {
        if (r < 0.03f) return; m.facing(x, y, z, F); int n = 14; hoop(m, x, y, z, 0, n, 0.9f * r, 2.0f * r, alpha(0xFF3408E0, 0.85f), alpha(0xFF3408E0, 0)); hoop(m, x, y, z, 0.001f, n, 0.8f * r, 1.10f * r, 0xFF16052E, 0xFF16052E); hoop(m, x, y, z, 0.002f, n, 0.55f * r, 0.97f * r, 0xFFFF9CF6, 0xFFC02CE8); hoop(m, x, y, z, 0.002f, n, 0, 0.56f * r, 0xFFFFE2FF, 0xFFFF9CF6);
        glint(m, x, y, z, 0, 0, 0, 0, 0, false, 0, 0);
        for (int k = 0; k < 4; k++) { float a = TAU * (k + 0.5f * rnd(k, seed)) / 4 + 0.05f * t, l = r * (2.6f + 1.6f * rnd(k, seed + 1)); m.facing(x, y, z, F); float ox = F[3] * cos(a) + F[6] * sin(a), oy = F[7] * sin(a), oz = F[5] * cos(a) + F[8] * sin(a); for (int o = 0; o < 2; o++) { for (int i = 0; i <= 5; i++) { float f = i / 5f, w = 0.35f * r * sin(5 * f + t * 0.9f + k) * f; m.point(x + ox * r * (1 + 0.25f * f) + dx * l * f + oy * w, y + oy * r * (1 + 0.25f * f) + dy * l * f + ox * w, z + oz * r * (1 + 0.25f * f) + dz * l * f, r * (o == 0 ? 0.20f : 0.10f) * (1 - f), o == 0 ? 0xFF3A0CD8 : 0xFF08030F); } m.ribbon(SOFT, false, 1, 0); } }
    }
    /** Finral's Fallen Angel (episode 80): a small blazing ball, bright green and jagged outside, its heart pale as cream. */
    static void blaze(MagicMesh m, float x, float y, float z, float r, float t, int seed) {
        if (r < 0.02f) return; stand(m, 0, 0, 0, false); float a = 1.9f * seed + 0.7f * (int) (t * 0.8f); glint(m, x, y, z, 2.1f * r, 0, 512, 256, 128, false, 0xFF2BE86A, 0.75f); glint(m, x, y, z, 1.35f * r, a, 512, 512, 128, false, 0xFF35F06C, 1); glint(m, x, y, z, 1.35f * r, a * 1.3f + 1, 640, 512, 128, false, 0xFFF4FFDC, 1);
    }
}
'''
s=s.replace("        glint(m, x, y, z, 0, 0, 0, 0, 0, false, 0, 0);\n","")
open('HqGate.java','w').write(s)
