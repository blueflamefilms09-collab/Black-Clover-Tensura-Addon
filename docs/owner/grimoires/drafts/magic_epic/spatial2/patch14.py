s=open('HqSpatial.java').read()
def r(a,b,n=1):
    global s
    assert s.count(a)==n,(s.count(a),a[:110]); s=s.replace(a,b)
r("j = f * (1 + (sly ? 0.42f : 0.13f) * (rnd((int) i % hn, hseed) - 0.5f))","j = f * (1 + (sly ? 0.42f : 0.20f) * (rnd((int) i % hn + (sly || f > 0.95f ? 0 : hn * (int) (f * 50)), hseed) - 0.5f))")
# spikes as solid blades that leave the opening
i=s.index("for (int k = 0; k < 2; k++) for (int q = 0; q < 1; q++) { float w = (k == 0 ? 0.20f"); j=s.index("\n",i)
s=s[:i]+"for (int k = 0; k < 2; k++) { float u = k == 0 ? 0 : 0.045f; pull(m, x + dx * b, y + dy * b + u, z + dz * b, x + dx * h, y + dy * h + u * 0.3f, z + dz * h, (k == 0 ? 0.17f : 0.022f) * p * (1 - 0.6f * b), 0, SOOT, k == 0 ? SMUT : PALE, 5); }"+s[j:]
r("back = smooth((t - 4) / 3);","back = smooth((t - 2.6f) / 3.4f);")
# three in a slanting row, not a triangle
r("w = TAU * k / 3 + 0.6f, f = clamp(x / Math.min(len, 11)), g = clamp(b / Math.min(len, 11)), oy = sin(w) * 0.36f, oz = cos(w) * 0.42f,","f = clamp(x / Math.min(len, 11)), g = clamp(b / Math.min(len, 11)), oy = ROWY[k], oz = ROWZ[k],")
r("w = TAU * k / 3 + 0.6f, s = smooth((a - 6) / 5),","s = smooth((a - 6) / 5),"); r("u = cos(w) * 0.38f * p, v = sin(w) * 0.34f * p, x = SEE","u = ROWZ[k] * 0.62f * p, v = ROWY[k] * 0.62f * p, x = SEE")
r("    /** Archangel Shootdown: three",'''    private static final float[] ROWY = {0, 0.46f, -0.52f}, ROWZ = {0, -0.62f, 0.50f};
    /** Archangel Shootdown: three''')
r("ends = Math.min(1, (1 - f) * dx / 1.3f) * (tail ? Math.min(1, f * dx / 2.5f) : 0.45f + 0.55f * Math.min(1, f * dx / 1.5f)), k = r * ends * (1 + 0.20f *","ends = Math.min(1, 0.35f + (1 - f) * dx / 0.7f) * (tail ? Math.min(1, f * dx / 2.2f) : 1), k = r * ends * (1 + 0.07f *")
r("band < 12; band++","band < 10; band++"); r("(band - 5.6f + 0.6f * rnd(band, seed + 5)) / 6.6f","(band - 5.7f + 0.7f * rnd(band, seed + 5)) / 4.6f")
r("(i == 0 ? 0.17f : 0.05f) * (1 - q)","(i == 0 ? 0.26f : 0.05f) * (1 - q)"); r("for (int i = 0; i < 4; i++) { float q = clamp((t - 0.3f * i) / 4.5f)","for (int i = 0; i < 2; i++) { float q = clamp((t - 0.6f * i) / 4.5f)")
open('HqSpatial.java','w').write(s)
