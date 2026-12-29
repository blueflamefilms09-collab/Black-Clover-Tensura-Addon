f=open('HqLightning.java').read()
def r(a,b,n=1):
    global f
    assert a in f,a[:90]; f=f.replace(a,b,n)
r("private static final int TEAL = 0xFF1FD8C4, MINT = 0xFFD8FFF6, DEEP = 0xFF0A3E46;","private static final int DEEP = 0xFF0C2F5E;")
f=f.replace("TEAL","AZURE").replace("MINT","FROST").replace("the pages anyone can learn: sea green, plain and quick","the pages anyone can learn: thin real lightning in the same blue-white as Luck's")
r("private static void look(int spell) {","private static void look(int spell) { real = spell > 15;")
r("    /** The line as one hard stroke","""    /** Real lightning (the pages anyone can learn): a thin white heart, hairs that end in nothing, a soft glow, a new way almost every tick; no dark border. */
    private static boolean real;
    private static final float[] TWIG = new float[7 * 7];
    /** The line gets twice as many corners: a small sharp jog in every pull. */
    private static void fray(int seed) {
        int n = bn - 1; if (n < 1 || 2 * n + 1 > bx.length) return;
        for (int i = n; i >= 0; i--) {
            float x = bx[i], y = by[i], z = bz[i], w = bw[i];
            if (i < n) { float X = bx[2 * i + 2], Y = by[2 * i + 2], Z = bz[2 * i + 2], l = 0.30f * (float) Math.sqrt((X - x) * (X - x) + (Y - y) * (Y - y) + (Z - z) * (Z - z)), f = 0.3f + 0.4f * rnd(i, seed); bx[2 * i + 1] = mix(x, X, f) + l * (rnd(i, seed + 1) - 0.5f); by[2 * i + 1] = mix(y, Y, f) + l * (rnd(i, seed + 2) - 0.5f); bz[2 * i + 1] = mix(z, Z, f) + l * (rnd(i, seed + 3) - 0.5f); bw[2 * i + 1] = mix(w, bw[2 * i + 2], 0.5f) * (0.25f + 1.1f * rnd(i, seed + 4)); }
            bx[2 * i] = x; by[2 * i] = y; bz[2 * i] = z; bw[2 * i] = w;
        }
        bn = 2 * n + 1;
    }
    /** The line in {@link #bx} as light. {@code twigs}: how many fine side branches. */
    private static void light(MagicMesh m, int hue, int pale, float on, int twigs) {
        int seed = (int) (bx[bn / 2] * 977 + by[bn / 2] * 613 + bz[bn - 1] * 389) & 8191; if (bn < 18) fray(seed); int n = bn;
        for (int k = 0; k < twigs; k++) { int i = 1 + (int) ((n - 2.01f) * (k + rnd(k, seed + 9)) / twigs), a = Math.max(0, i - 2), b = Math.min(n - 1, i + 2), o = k * 7; TWIG[o] = bx[i]; TWIG[o + 1] = by[i]; TWIG[o + 2] = bz[i]; TWIG[o + 3] = bx[b] - bx[a]; TWIG[o + 4] = by[b] - by[a]; TWIG[o + 5] = bz[b] - bz[a]; TWIG[o + 6] = bw[i]; }
        for (int i = 0; i < n; i++) m.point(bx[i], by[i], bz[i], 0.05f + 5.0f * bw[i], alpha(hue, 0.55f * on)); m.ribbon(SOFT, true, 0, 0.5f);
        stroke(m, 0.95f, 0.004f, true, hue, hue, 0.85f * on); stroke(m, 0.42f, 0.003f, false, WHITE, pale, on);
        for (int k = 0; k < twigs; k++) {
            int o = k * 7; float tx = TWIG[o + 3], ty = TWIG[o + 4], tz = TWIG[o + 5], l = 0.6f + 1.5f * rnd(k, seed + 10), s = (float) Math.sqrt(tx * tx + ty * ty + tz * tz) * 0.9f; bn = 5;
            for (int i = 0; i < 5; i++) { float f = i / 4f, u = s * l * f, j = i == 0 ? 0 : 0.28f * s; bx[i] = TWIG[o] + tx * l * f * 0.8f + u * 1.5f * (rnd(k, seed + 11) - 0.5f) + j * (rnd(i, seed + 12 + k) - 0.5f); by[i] = TWIG[o + 1] + ty * l * f * 0.8f + u * 1.5f * (rnd(k, seed + 20) - 0.5f) + j * (rnd(i, seed + 21 + k) - 0.5f); bz[i] = TWIG[o + 2] + tz * l * f * 0.8f + u * 1.5f * (rnd(k, seed + 30) - 0.5f) + j * (rnd(i, seed + 31 + k) - 0.5f); bw[i] = 0.5f * TWIG[o + 6] * (1 - f); }
            stroke(m, 1.5f, 0.004f, true, hue, hue, 0.8f * on); stroke(m, 0.45f, 0.002f, false, WHITE, pale, on);
        }
    }
    /** The flash on the ground: bright in the middle, gone at the rim. */
    private static void lit(MagicMesh m, float x, float y, float z, float r, int hue, float on) {
        if (on <= 0.02f) return; for (int i = 0; i <= 14; i++) { float a = TAU * i / 14; m.node(x + cos(a) * r, y, z + sin(a) * r, 0.5f, 0.5f, alpha(hue, 0)); m.node(x, y, z, 0.5f, 0.5f, alpha(blend(hue, WHITE, 0.35f), on)); } m.net(SOFT, true, 2);
    }
    /** The line as one hard stroke""")
r("        if (black) { stroke(m, 1.75f","        if (real) { light(m, hue, pale, on, thin ? 1 : bn > 7 ? 4 : 2); return; }\n        if (black) { stroke(m, 1.75f")
r("private static int beat(float t, int salt) { return (int) (t / 2) * 31","private static int beat(float t, int salt) { return (int) (real ? t / 1.2f : t / 2) * 31")
# sickle
r("""        if (on <= 0.02f) return;
        int n = thin ? 7 : 12; for (int o = 0; o < 4; o++) { if (thin && o == 2) continue;""","""        if (on <= 0.02f) return; if (real) { thick *= 0.55f; on *= 0.8f; }
        int n = thin ? 7 : 12; for (int o = real ? 1 : 0; o < 4; o++) { if ((thin || real) && o == 2) continue;""")
r("s * q, 0.5f, 0.5f, col); }\n            m.net(SOFT, false, 2);","s * q, 0.5f, 0.5f, real ? alpha(col, o == 1 ? 0 : 0.9f) : col); }\n            m.net(SOFT, real, 2);")
# blast
r("        m.facing(x, y, z, SEE);\n        for (int o = 0; o < 4; o++) { if (thin && o == 2) continue;","""        m.facing(x, y, z, SEE);
        if (real) {                                                             // light: a white-hot heart, a soft glow, thin rays of very uneven length, hairs of current
            m.halo(x, y, z, 0.1f, 2.6f * r, alpha(hue, 0.75f * on)); m.halo(x, y, z, 0.05f, 1.1f * r, alpha(WHITE, on));
            for (int i = 0, n = thin ? 7 : 13; i < n; i++) { float a = TAU * (i + 0.9f * rnd(i, seed)) / n, l = r * (0.5f + 2.1f * rnd(i, seed + 1) * rnd(i, seed + 2)), c = cos(a) * l, s = sin(a) * l; m.streak(SOFT, true, x, y, z, SEE[3] * c + SEE[6] * s, SEE[4] * c + SEE[7] * s, SEE[5] * c + SEE[8] * s, 0.05f * r * (0.4f + rnd(i, seed + 3)), alpha(WHITE, on), alpha(hue, 0.02f)); }
            return;
        }
        for (int o = 0; o < 4; o++) { if (thin && o == 2) continue;""")
# cracks & live thinner
r("stroke(m, 1.4f, 0.03f, false, INK, INK, on); if (!black)","stroke(m, real ? 0.7f : 1.4f, real ? 0.01f : 0.03f, false, INK, INK, on); if (!black)")
r("float wide = 0.25f + 0.75f * on; stroke","float wide = 0.25f + 0.75f * on; if (real) { fray(b); stroke(m, 0.45f * wide, 0.01f, true, hue, hue, on * (0.3f + 0.4f * rnd(b, 1))); bn = 7; path(x, y, z, x + cos(w) * l, y, z + sin(w) * l, 6, seed + 2 + k, 0.030f * Math.min(reach, 5), 0.42f, 1, 0.03f); for (int i = 0; i < bn; i++) by[i] = y + 0.01f; } else { stroke")
r("stroke(m, 0.50f * wide, 0.01f, false, WHITE, pale, clamp(on * 3) * (0.75f + 0.25f * rnd(b, 2)));","stroke(m, 0.50f * wide, 0.01f, false, WHITE, pale, clamp(on * 3) * (0.75f + 0.25f * rnd(b, 2))); }")
# step ground line, dart ink
r("stroke(m, 1.6f, 0.04f, false, INK, INK, off); stroke(m, 0.6f, 0, false, AZURE, FROST, off);","stroke(m, 0.55f, 0.02f, false, INK, INK, 0.8f * off); stroke(m, 0.35f, 0, true, AZURE, FROST, off * (0.4f + 0.6f * rnd(b, k)));")
r("stroke(m, 1.8f, 0.01f, false, INK, INK, 1); stroke(m, 1, 0, false, AZURE, AZURE, 1);","light(m, AZURE, FROST, 0.8f, 2);")
# chain
a=f.index("    /** One link: a closed loop"); b=f.index("    /** Spark Shot:")
f=f[:a]+'''    /** Chain Lightning, one jump: it is simply there, from the hand to the foe or from foe to foe; the trunk finds a new way almost every tick, a second thinner one runs beside it, then it breaks up into glowing pieces. */
    private static void chain(MagicMesh m, float t, float dur, float len, float p) {
        float k0 = p / 0.7f, x0 = first ? 1.5f : 0.15f, y0 = first ? -0.42f : 0, z0 = first ? 0.42f : 0, on = 1 - smooth((t - 4) / 3.5f), hard = 1 - smooth((t - 0.8f) / 3); int b = beat(t, 1701);
        if (t < 7.5f) {
            bolt(m, x0, y0, z0, len, 0, 0, b, (0.075f + 0.09f * hard) * k0 * (first ? 0.6f : 1), 0.20f, AZURE, FROST, on * (0.65f + 0.35f * rnd(b, 1)), 13, t < 4 ? 2 : 0);
            if (t < 5.5f) bolt(m, x0, y0, z0, len, 0.25f, 0.15f, b + 7, 0.040f * k0, 0.34f, AZURE, FROST, on * (rnd(b, 2) > 0.3f ? 0.9f : 0.3f), 12, 1);
        }
        if (t > 3) for (int k = 0; k < 5; k++) { float f = (k + 0.7f * rnd(k, 1705)) / 5, a = (t - 3 - 1.5f * rnd(k, 1706)) / 5, X = mix(x0 + 1.5f, len - 0.3f, f); if (a > 0 && a < 1) bolt(m, X, 0.5f * (rnd(k, 1707) - 0.5f) - 0.5f * a, 0.8f * (rnd(k, 1708) - 0.5f), X + 1.0f * (1 - a), 0.5f * (rnd(k, 1709) - 0.5f) - 0.5f * a, 0.8f * (rnd(k, 1710) - 0.5f), beat(t, 1711 + k), 0.035f * (1 - a), 0.5f, AZURE, FROST, 1 - a, 5, 0); }      // what is left hangs in the air, crackles and goes out
        if (!first && t < 4) blast(m, 0.15f, 0, 0, 0.75f * k0 * ease((t + 0.4f) / 1.2f), 1721 + (int) t, AZURE, FROST, 1 - smooth((t - 1) / 2));
        lit(m, len * 0.5f, -1.44f, 0, 3.2f, AZURE, 0.55f * hard); sparks(m, len, 0, 0, 1.8f, t / 9, m.some(10, 5), 1722, AZURE, FROST, -1.4f);
    }
    /** Short arcs that cling to a body: over chest and back, round the arms, down the legs. {@code g} is the ground, {@code r} how close. */
    private static void cling(MagicMesh m, float t, float g, float r, int n, float half, float on, int seed) {
        for (int k = 0; k < n; k++) {
            int b = beat(t + 0.45f * k, seed + k); if (rnd(b, 8) < 0.22f) continue; float w = TAU * rnd(b, 1), turn = (rnd(b, 2) > 0.5f ? 1 : -1) * (0.9f + 1.1f * rnd(b, 3)), h0 = 0.15f + 1.65f * (k + rnd(b, 4)) / n, h1 = Math.max(0.05f, Math.min(2.0f, h0 + 1.1f * (rnd(b, 5) - 0.5f))); bn = 9;
            for (int i = 0; i < 9; i++) { float f = i / 8f, a = w + turn * f, h = mix(h0, h1, f) + 0.16f * (rnd(i, b + 6) - 0.5f), R = r * (h < 0.75f ? 0.62f : h > 1.5f ? 0.66f : 1) * (0.92f + 0.30f * sin(3.1416f * f) + 0.22f * (rnd(i, b + 7) - 0.5f)); bx[i] = cos(a) * R * 0.72f; by[i] = g + h; bz[i] = sin(a) * R; bw[i] = half * (0.4f + 1.1f * rnd(i, b + 9)) * (i == 0 || i == 8 ? 0.2f : 1); }
            light(m, AZURE, FROST, on, 2);
        }
    }
    /** The one it takes: a hard flash, then the current runs over the whole body until it is spent into the ground. */
    private static void tied(MagicMesh m, float t, float dur, float p) {
        float g = -0.95f, on = 1 - smooth((t - 7) / 5); cling(m, t, g - 0.05f, 0.58f, t < 5 ? 7 : 4, 0.050f, on, 1730);
        for (int k = 0; k < 2 && t < 8; k++) { int b = beat(t, 1733 + k); float w = TAU * rnd(b, 1); bolt(m, 0, 0.2f + 0.6f * k, 0, cos(w) * 1.3f, g, sin(w) * 1.3f, b, 0.045f, 0.35f, AZURE, FROST, on, 7, 0); }
        blast(m, 0, 0.15f, 0, 1.15f * ease((t + 0.4f) / 1.2f), 1735 + (int) t, AZURE, FROST, 1 - smooth((t - 1) / 2)); lit(m, 0, g + 0.02f, 0, 2.6f, AZURE, 0.8f * (1 - smooth(t / 4))); live(m, 0, g, 0, 3, 1.4f, stay(t - 1, 8, dur), t, 1736, AZURE, FROST); sparks(m, 0, 0.1f, 0, 2.0f, t / 9, m.some(12, 6), 1737, AZURE, FROST, g);
    }

'''+f[b:]
# aegis
a=f.index("    /** Static Aegis:"); b=f.index("    /** Volt Barrage, one of five")
f=f[:a]+'''    /** Static Aegis: no ball, no glass. The current shoots up out of the ground, closes round the body and stays there as arcs that jump over arms, chest and back; now and then one reaches out for whoever stands too near. At the end it runs down into the ground. */
    private static void aegis(MagicMesh m, float t, float dur) {
        float in = clamp(t / 4), end = clamp((t - dur + 9) / 8), on = smooth(in * 2) * (1 - end), snap = t < 5 ? 0 : 1 - smooth((t - 5) / 5), g = 0.03f;
        if (t < 7) for (int k = 0; k < 5; k++) { int b = beat(t + 0.3f * k, 1850 + k); float w = TAU * (k + 0.5f * rnd(b, 1)) / 5, q = ease(t / 5), R = mix(2.3f, 0.55f, q); if (first && cos(w) > 0.3f) continue; bolt(m, cos(w) * (R + 0.7f), g, sin(w) * (R + 0.7f), cos(w + 0.5f) * R * 0.8f, 0.1f + 1.6f * q * rnd(b, 2), sin(w + 0.5f) * R * 0.8f, b, 0.07f, 0.35f, AZURE, FROST, 1 - smooth((t - 5) / 2), 8, 1); }      // it is called in from the ground
        if (!first) cling(m, t, -0.02f - 0.9f * end * end, 0.72f + 0.10f * snap, snap > 0.2f ? 9 : 7, 0.042f + 0.03f * snap, on, 1860);
        else { ground(m, t, 0, 1, on * smooth((t - 4) / 3)); ground(m, t, 1, -1, on * smooth((t - 4) / 3)); for (int k = 0; k < 4; k++) { int b = beat(t + 0.5f * k, 1865 + k); float s = k % 2 == 0 ? 1 : -1; if (rnd(b, 1) < 0.3f) continue; bolt(m, 1.7f, 0.45f + 0.3f * rnd(b, 2), s * 1.05f, 2.0f, 1.2f + 0.8f * rnd(b, 3), s * (1.35f + 0.25f * rnd(b, 4)), b, 0.022f, 0.45f, AZURE, FROST, on, 7, 0); } }      // own eyes: at the edges of the view, the middle stays free
        if (t > 6) for (int k = 0; k < 2; k++) { int b = beat(t + 0.6f * k, 1880 + k); if (rnd(b, 1) < 0.55f || on < 0.5f) continue; float w = TAU * rnd(b, 2), far = 1.1f + 0.7f * rnd(b, 3); if (first && cos(w) > 0.4f) continue; bolt(m, cos(w) * 0.5f, 1.0f + 0.5f * rnd(b, 4), sin(w) * 0.5f, cos(w) * far, rnd(b, 5) < 0.6f ? g : 0.9f, sin(w) * far, b, 0.045f, 0.38f, AZURE, FROST, on, 8, 1); }
        if (snap > 0 && !first) blast(m, 0, 1.0f, 0, 1.7f * ease((t - 4.7f) / 1.2f), 1875 + (int) t, AZURE, FROST, 1 - smooth((t - 6) / 2.5f));
        lit(m, 0, g, 0, 3.0f, AZURE, on * (0.22f + 0.6f * snap + 0.12f * rnd(beat(t, 1), 3))); live(m, 0, g, 0, 5, first ? 3.4f : 2.1f, 0.5f * on, t, 1870, AZURE, FROST);
        if (t > 5) { sparks(m, 0, 1, 0, 2.6f, (t - 5) / 10, m.some(14, 7), 1877, AZURE, FROST, g); dust(m, 0, 0, 0, 2.2f, (t - 5) / 9, m.some(7, 4), 1876, 0.6f); }
    }

'''+f[b:]
open('HqLightning.java','w').write(f)
g=open('LightFilm.java').read()
g=g.replace("{.72f, 1.05f, 1.02f}}","{.62f, .95f, 1.15f}}")
s="float g = (rgb[i] * .3f + rgb[i + 1] * .55f + rgb[i + 2] * .15f), k = dim * .85f, l = 1 - .66f * dim; for (int c = 0; c < 3; c++) rgb[i + c] = (rgb[i + c] + (g * TONE[sc.who][c] - rgb[i + c]) * k) * l; }"
assert s in g
g=g.replace(s,"float g = (rgb[i] * .3f + rgb[i + 1] * .55f + rgb[i + 2] * .15f), k = dim * .85f, l = 1 - .66f * dim + (depth[i / 3] > 0 && depth[i / 3] < 60 ? lamp * .75f : lamp * .12f); for (int c = 0; c < 3; c++) rgb[i + c] = (rgb[i + c] + (g * TONE[sc.who][c] - rgb[i + c]) * k) * l; }",1)
g=g.replace("        draw(q); if (dim > 0) for","        float lamp = 0; if (sc.who == PLAIN) for (float[] h : sc.hits) { float c = t - h[0]; if (c >= 0 && c < 5) lamp = Math.max(lamp, (c < 1.2f ? 1 : .55f * (1 - (c - 1.2f) / 3.8f)) * dim); }      // the flash lights ground and figures\n        draw(q); if (dim > 0) for",1)
open('LightFilm.java','w').write(g)
