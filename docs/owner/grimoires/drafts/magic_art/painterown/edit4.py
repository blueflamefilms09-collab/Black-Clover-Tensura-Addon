p='PainterOwnSpells.java'; s=open(p).read()
i=s.index('        float r = 1.45f * k * open;'); j=s.index('        float shake = sin(t * 2.6f)',i)
s=s[:i]+'''        float r = 1.5f * k * open;
        m.sign(PAINT_SPLASH, false, 0.12f, 0.05f, 0, -1, 0, 0, r * 1.15f, 2.3f, 0xFF3A50D8);
        m.sign(PAINT_SPLASH, false, 0.04f, 0, 0, -1, 0, 0, r, 0.5f, 0xFF0C0C2C);
        for (int a = -1; a <= 1; a += 2) m.sign(PAINT_SPLASH, false, 0, 0, 0, -0.6f, 0, 0.8f * a, r * 0.8f, 2 + a, 0xFF15184E);
        // the thick of it: fat fingers of ink thrown out from the middle, each ending in a bead
        dye(INK, INKHI, INKSHINE);
        for (int i = 0, n = m.some(11, 7); i < n; i++) {
            float a = i * TAU / n + 0.2f, l = k * open * (i % 2 == 0 ? 1.95f : 1.15f) * (0.85f + 0.3f * rnd(i, 4)), lean = (rnd(i, 5) - 0.5f) * 0.7f;
            for (int j = 0; j < 6; j++) { float f = j / 5f; X[j] = -0.08f + lean * f * f; Y[j] = sin(a) * l * f; Z[j] = cos(a) * l * f; W[j] = k * (0.34f * (1 - f) * (1 - f) + 0.075f); }
            rope(m, 6, 6, 1); glob(m, X[5], Y[5], Z[5], 0, sin(a), cos(a), 0.17f * k * open, 0.5f, t, i, 7, 1);
        }
        glob(m, -0.12f, 0, 0, -1, 0, 0, 0.5f * k * open, -0.3f, t * 1.5f, 2, 12, 1);
'''+s[j:]
s=s.replace("float shake = sin(t * 2.6f) * 0.22f * (float) Math.exp(-t * 0.22f), sz = 0.07f * k;","float shake = sin(t * 2.6f) * 0.22f * (float) Math.exp(-t * 0.22f), sz = 0.058f * k;")
s=s.replace("put(m, DART, -20 * sz, 0, 0, sz, PI / 2, 0, WHITE);","put(m, DART, -0.3f - 20 * sz, 0, 0, sz, PI / 2, 0, WHITE);")
open(p,'w').write(s)
