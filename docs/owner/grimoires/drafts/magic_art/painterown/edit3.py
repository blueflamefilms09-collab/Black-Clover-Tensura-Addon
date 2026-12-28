p='PainterOwnSpells.java'; s=open(p).read()
def rep(a,b,n=1):
    global s
    assert s.count(a)==n, (a, s.count(a))
    s=s.replace(a,b)
def cut(a,b,new):
    global s
    i=s.index(a); j=s.index(b,i); s=s[:i]+new+s[j:]
rep("float burnt = Math.max(0.9f, head - 11 + arrived * 1.3f)", "float burnt = Math.max(0.9f, head - 11 + arrived * 0.7f)")
rep("float a = (i - 2) * 0.8f", "float a = (i - 2) * 0.82f")
rep("float d = mix(r * 1.1f, r * 0.5f, walk)", "float d = mix(r * 1.1f, r * 0.7f, walk)")
# the ink hit: a great blot slapped on the air, the dart stuck quivering in the middle of it
cut("    /** Where a dart strikes", "    // ------------------------------------------------------------------ Canvas Screen", '''    /** Where a dart strikes: a great blot is slapped flat on the air, the dart stands quivering in it, and it runs down. */
    private void inkBlot(MagicMesh m, float t, float dur, float p) {
        float open = back(t / 3.5f), gone = smooth((t - dur + 8) / 8), k = p * (1 - gone);
        if (k < 0.03f) return;
        float r = 1.45f * k * open;
        m.sign(PAINT_SPLASH, false, 0.12f, 0.05f, 0, -1, 0, 0, r * 1.12f, 2.3f, 0xFF3A50D8);
        m.sign(PAINT_SPLASH, false, 0.06f, 0, 0, -1, 0, 0, r, 0.5f, 0xFF0C0C2C);
        m.sign(PAINT_SPLASH, false, 0.02f, 0, 0, -1, 0, 0, r * 0.55f, 4.1f, 0xFF05050F);
        float shake = sin(t * 2.6f) * 0.22f * (float) Math.exp(-t * 0.22f), sz = 0.07f * k;
        PaintFigure.rest(); PaintFigure.bend(0, shake, shake * 0.6f, 0.5f); put(m, DART, -20 * sz, 0, 0, sz, PI / 2, 0, WHITE);
        dye(INK, INKHI, INKSHINE);
        float run = ease((t - 2.5f) / 9);
        for (int i = 0; i < 4 && run > 0.05f; i++) {
            float z = (i - 1.5f) * 0.42f * p, len = (0.5f + 0.7f * rnd(i, 3)) * run * p * 1.5f;
            int n = 6; for (int j = 0; j < n; j++) { float f = j / (n - 1f); X[j] = -0.03f; Z[j] = z; Y[j] = Math.max(-0.95f, -0.3f * p - len * f); W[j] = (0.12f - 0.08f * sin(PI * f * 0.8f) + 0.04f * f * f) * k; }
            rope(m, n, 6, 1); glob(m, X[n - 1], Y[n - 1], Z[n - 1], 0, -1, 0, 0.13f * k, 0.3f, t, i, 7, 1);
        }
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float a = i * TAU / n + 0.3f, g = ease(t / 8), q = (0.6f + (1.0f + 0.7f * rnd(i, 1)) * g) * p; glob(m, -0.1f - 0.3f * g * rnd(i, 2), sin(a) * q - 0.8f * g * g, cos(a) * q, 0, sin(a) - g, cos(a), (i % 3 == 0 ? 0.2f : 0.11f) * k, 1.3f, t, i, 6, 1); }
        splat(m, 0, -0.95f, 0, 1.5f * p * ease(t / 8) * (1 - gone), 1.3f, 0xFF12123A);
        float f = clamp(t / 6); if (f < 1) m.halo(0, 0, 0, 0.3f, 1.8f * p * (1 - f), alpha(0xFF7FA0FF, 0.7f));
    }

''')
open(p,'w').write(s)
