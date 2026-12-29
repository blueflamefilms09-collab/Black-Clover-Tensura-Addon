f=open('HqLightning.java').read()
def r(a,b,n=1):
    global f
    assert a in f,a[:90]; f=f.replace(a,b,n)
r("if (bn < 18) fray(seed); int n = bn;","if (twigs >= 0 && bn < 18) fray(seed); int n = bn;")
r("{@code twigs}: how many fine side branches.","{@code twigs}: how many fine side branches; -1 = as it is, no extra corners.")
a=f.index("    /** Thunder Arrow: the whole line"); b=f.index("    /** Thunder Lance, the flight")
f=f[:a]+'''    /** Thunder Arrow: one straight arrow of light, long blade in front, feathers behind; current winds round the shaft. It is at the target in two ticks, shakes there, and bursts from the tip backwards into bolts that run into the ground. */
    private static void arrow(MagicMesh m, float t, float dur, float len, float p) {
        float k0 = p / 1.2f, x0 = first ? 1.9f : 0.3f, tip = Math.max(x0 + 1.2f, len * clamp((t + 0.6f) / 1.8f)), gone = clamp((t - 6) / 3), low = first ? -0.55f : 0, out = first ? 0.75f : 0, tail = Math.max(x0, tip - 6.5f * k0 * (1 - gone)), jig = t > 1.4f ? 0.09f * sin(t * 5) * (1 - clamp((t - 1.4f) / 4)) : 0, on = 1 - gone; int b = beat(t, 1600);
        float y1 = low * (1 - tail / len) + jig, z1 = out * (1 - tail / len), y2 = low * (1 - tip / len), z2 = out * (1 - tip / len);
        if (on > 0.02f) {
            bn = 9; for (int i = 0; i < 9; i++) { float f = i / 8f; bx[i] = mix(tail, tip, f); by[i] = mix(y1, y2, f); bz[i] = mix(z1, z2, f); bw[i] = 0.11f * k0 * (0.15f + 0.85f * f) * (first ? 0.55f + 0.45f * clamp(bx[i] / 8) : 1); } light(m, AZURE, FROST, on, -1);
            for (int s = -1; s < 2; s += 2) for (int o = 0; o < 2; o++) {      // the blade: two long edges, upright and lying
                bn = 5; float back = 2.3f * k0, w = (o == 0 ? 0.62f : 0.42f) * k0 * s; for (int i = 0; i < 5; i++) { float f = i / 4f, q = sin(2.2f * f) * w; bx[i] = tip + 0.9f * k0 - back * f; by[i] = y2 + (o == 0 ? q : 0); bz[i] = z2 + (o == 0 ? 0 : q); bw[i] = 0.10f * k0 * (0.2f + 1.3f * sin(3.1416f * clamp(f * 0.9f + 0.05f))); } light(m, AZURE, FROST, on, -1);
                if (tip - tail > 3) for (int k = 0; k < 2; k++) { bn = 3; float X = tail + 0.5f + 0.7f * k; for (int i = 0; i < 3; i++) { float f = i / 2f, q = 0.55f * k0 * s * f; bx[i] = X - 0.9f * f; by[i] = y1 + (o == 0 ? q : 0); bz[i] = z1 + (o == 0 ? 0 : q); bw[i] = 0.05f * k0 * (1.1f - f); } light(m, AZURE, FROST, on, -1); }
            }
            for (int k = 0; k < 2; k++) { bn = 14; for (int i = 0; i < 14; i++) { float f = i / 13f, w = f * 9 - t * 1.6f + 3.1416f * k, R = (0.18f + 0.32f * rnd(i, b + k)) * k0; bx[i] = mix(tail, tip, f); by[i] = mix(y1, y2, f) + sin(w) * R; bz[i] = mix(z1, z2, f) + cos(w) * R; bw[i] = 0.030f * k0 * (0.3f + 1.2f * rnd(i, b + 3)); } light(m, AZURE, FROST, on, 3); }
        }
        if (t < 6) bolt(m, first ? 2.2f : 0.4f, low * 0.8f, out * 0.8f, Math.max(3, tail), y1, z1, b + 9, 0.035f, 0.10f, AZURE, FROST, 1 - smooth((t - 2) / 3), 9, 1);      // its road crackles after it
        if (!first && t < 3) blast(m, 0.4f, 0, 0, 0.9f * ease((t + 0.4f) / 1.2f), 1615 + (int) t, AZURE, FROST, 1 - smooth((t - 1) / 2));
        float a = t - 1.6f; if (a < 0) return; float late = t - 6; plane(1, 0); shock(m, len, 0, 0, 2.6f * k0, a / 6, 0.30f, 1610, AZURE, FROST); lit(m, len, -1.44f, 0, 3.6f, AZURE, 0.8f * (1 - smooth(a / 4)) + 0.7f * (late > 0 ? 1 - smooth(late / 5) : 0));
        blast(m, len, 0, 0, 1.9f * k0 * ease((a + 0.4f) / 1.2f), 1616 + (int) a, AZURE, FROST, 1 - smooth((a - 1.2f) / 2)); sparks(m, len, 0, 0, 3, a / 10, m.some(16, 8), 1617, AZURE, FROST, -1.4f);
        if (late > 0) blast(m, len, 0, 0, 2.4f * k0 * ease((late + 0.4f) / 1.2f), 1626 + (int) late, AZURE, FROST, 1 - smooth((late - 1) / 2.5f));
        for (int k = 0, n = late > 0 ? 5 : 2; k < n; k++) { int c = beat(t + 0.4f * k, 1620 + k); float w = TAU * (k + rnd(c, 1)) / n; bolt(m, len, 0, 0, len + 0.6f + cos(w) * 1.7f, k % 2 == 0 ? -1.42f : 1.3f * sin(w), sin(w) * 1.9f, c, 0.065f, 0.4f, AZURE, FROST, 1 - smooth((late - 3) / 5), 7, 0); }
        live(m, len, -1.42f, 0, 4, 2.0f, late > 0 ? stay(late, 9, dur - 6) : 0, t, 1627, AZURE, FROST); dust(m, len, -1.42f, 0, 1.8f, late / 12, m.some(8, 4), 1625, 0.8f);
    }

'''+f[b:]
# chain cost
r("on * (0.65f + 0.35f * rnd(b, 1)), 13, t < 4 ? 2 : 0);","on * (0.65f + 0.35f * rnd(b, 1)), 11, t < 3 ? 1 : 0);")
r("(rnd(b, 2) > 0.3f ? 0.9f : 0.3f), 12, 1);","(rnd(b, 2) > 0.3f ? 0.9f : 0.3f), 9, 0);")
r("0.58f, t < 5 ? 7 : 4, 0.050f","0.58f, t < 5 ? 5 : 3, 0.050f")
r("for (int k = 0; k < 2 && t < 8; k++) { int b = beat(t, 1733 + k);","for (int k = 0; k < 1 && t < 8; k++) { int b = beat(t, 1733 + k);")
r("m.some(12, 6), 1737","m.some(8, 5), 1737"); r("live(m, 0, g, 0, 3, 1.4f, stay(t - 1, 8, dur), t, 1736","live(m, 0, g, 0, 2, 1.4f, stay(t - 1, 8, dur), t, 1736")
open('HqLightning.java','w').write(f)
g=open('LightFilm.java').read()
g=g.replace("(depth[i / 3] > 0 && depth[i / 3] < 60 ? lamp * .75f : lamp * .12f)","lamp * (.10f + .65f * lampFar(depth[i / 3]))")
g=g.replace("    static float dist(float[] a","    static float lampFar(float d) { return d <= 0 || d > 900 ? 0 : 1 / (1 + d * d / 160); }\n    static float dist(float[] a",1)
open('LightFilm.java','w').write(g)
