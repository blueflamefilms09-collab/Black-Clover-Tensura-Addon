import re
k=open('kit.py').read()
if 'lacquered' not in k:
    k=k.replace("Image.fromarray(A)","""# 256..384: old lacquered planks as light and dark only (32 px a plank, chips, nail heads); 384..512: forged iron with rivets, below it chain links seen flat
r = np.kron(noise(16, 128, 5, 2), np.ones((8, 1))) * .30 + .62 + .10 * np.floor(g.random((128, 128)) * 3) / 2; x = np.arange(128); r *= np.array([.92, 1.05, .86, 1.0])[x // 32]; r[:, x % 32 < 2] *= .28; r[:, x % 32 == 2] *= 1.25; r[noise(128, 128, 5, 3) > .80] *= .45; r[8:11, x % 32 == 16] = .2; r[116:119, x % 32 == 16] = .2; put(0, 128, 256, 384, np.clip(r, 0, 1)[..., None] * 255 * np.ones(3))
r = .55 + .30 * noise(64, 128, 4, 4) + .12 * g.random((64, 128)); y, x = np.mgrid[0:64, 0:128]; q = np.hypot(x % 16 - 8, y % 16 - 8); r[q < 3] = 1; r[(q >= 3) & (q < 4.2)] = .25; put(0, 64, 384, 512, np.clip(r, 0, 1)[..., None] * 255 * np.ones(3))
y, x = np.mgrid[0:64, 0:128]; q = np.maximum(np.abs(x % 16 - 7.5) / 7.5, np.abs(y % 16 - 7.5) / 7.5); r = np.where(q < .42, .06, np.where(q > .8, .55, 1.)); put(64, 128, 384, 512, r[..., None] * 255 * np.ones(3))
Image.fromarray(A)""")
    open('kit.py','w').write(k)
s=open('old/r21.java').read()
def r(a,b,n=1):
    global s
    assert s.count(a)==n,(s.count(a),a[:90]); s=s.replace(a,b)
r("private static boolean sly; ","private static boolean sly, folk; ")
r("int c = sly ? k % 2 == 0 ? ASH : PALE : k % 3 == 0 ? WHITE : ICE;","int c = sly ? k % 2 == 0 ? ASH : PALE : k % 3 == 0 ? WHITE : folk ? k % 2 == 0 ? VIOLET : PAPER : ICE;")
r("torn = 0.20f; private static boolean","torn = 0.20f, sink = 1; private static boolean"); r("d = D * 0.26f * (part == 0 ? k + o : k + 1)","d = sink > 1 ? D * sink * (float) Math.pow((part == 0 ? k + o : k + 1) / 4f, 1.9f) : D * 0.26f * (part == 0 ? k + o : k + 1)"); r("if (k == 0 && part == 0 && o == 0) col","if (sink > 1) col = bright(col, 1 - 0.22f * k); if (k == 0 && part == 0 && o == 0) col")
# --- shootdown
a=s.index("    /** Archangel Shootdown: three broad"); b=s.index("    /** It hits: in three jolts")
s=s[:a]+'''    /** The same cut seen from outside: no wall, only a thin torn slit, black, in uneven pieces, with the air bent along both its sides. */
    private static void slit(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float w, float head, int seed) {
        float dx = x1 - x0, dy = y1 - y0, dz = z1 - z0; int n = m.some(16, 9); if (dx * dx + dy * dy + dz * dz < 0.05f) return;
        for (int o = 0; o < 5; o++) { for (int i = 0; i <= n; i++) {
            float f = i / (float) n, end = Math.min(1, f * n / 3.5f) * Math.min(1, (1 - f) * n / 1.4f + head), x = x0 + dx * f, y = y0 + dy * f, z = z0 + dz * f, ex = m.eye(0) - x, ey = m.eye(1) - y, ez = m.eye(2) - z, X = dy * ez - dz * ey, Y = dz * ex - dx * ez, Z = dx * ey - dy * ex, l = Math.max(1e-4f, (float) Math.sqrt(X * X + Y * Y + Z * Z)), v = (0.35f + 1.25f * rnd(i, seed)) * end, jag = 0.9f * w * (rnd(i, seed + 1) - 0.5f) * end;
            float in = o == 0 ? v * w : o == 1 ? -v * w : v * w * (o == 4 ? 0.62f : 1), out = o == 0 ? v * w + 0.22f * end : o == 1 ? -v * w - 0.18f * end : o == 2 ? in + 0.030f * end * rnd(i, seed + 2) : o == 3 ? -v * w - 0.026f * end * rnd(i, seed + 3) : -in; if (o == 3) in = -v * w; if (Y < 0) { in = -in; out = -out; } in += jag; out += jag;
            boolean high = o == 0 || o == 2; int c = o < 2 ? alpha(high ? bright(ground, 0.95f) : sky, 0.85f) : o == 4 ? VOID : i % 3 == 0 ? WHITE : ICE; flat(m, x + X / l * in, y + Y / l * in, z + Z / l * in, c); flat(m, x + X / l * out, y + Y / l * out, z + Z / l * out, o < 2 ? alpha(high ? deep(sky) : ground, 0) : o == 4 ? VOID : STEEL); }
            m.net(SOFT, false, 2); }
    }
    /** Archangel Shootdown: three broad holes are bored through the air, from the left, from the right and from above the hand; they run together at the foe, 1.6 blocks a tick. Through his own eyes one looks along their walls; from outside there are only the three slits. Behind them they shut from the hand on, like a seam that is pulled to. */
    private static void shootdown(MagicMesh m, float t, float dur, float len, float p) {
        float far = Math.min(len, 16);
        for (int k = 0; k < 3; k++) {
            float x0 = first ? 1.9f : 0.8f, raw = 1.0f + 1.6f * (t - 0.5f * k), x = Math.min(len, Math.max(raw, t > 0.1f ? x0 + 0.4f : 0)), b = Math.max(x0, raw - 11), r = 0.60f * p; if (x < x0 || b >= len - 0.1f) continue; float f = 1 - clamp(x / far), f1 = 1 - clamp(b / far); boolean tail = b > x0 + 0.01f;
            if (first) { if (raw < len + 1) hollow(m, x, ROWY[k] * f, ROWZ[k] * f, r, r, 0, 354 + k, 0.5f, 0.42f, 0, 0, false); tunnel(m, b, x, far, k, r, tail); }
            else { slit(m, b, ROWY[k] * f1, ROWZ[k] * f1, x, ROWY[k] * f, ROWZ[k] * f, 0.17f * p, 0.6f, 380 + 5 * k); for (int i = 0; i < 5; i++) { float q = frac(t * 0.21f + rnd(i, 395 + k)), u = b + (x - b) * rnd(i + 5 * (int) (t * 0.21f + rnd(i, 395 + k)), 396 + k), g = 1 - clamp(u / far), a = TAU * rnd(i, 397 + k); pull(m, u, ROWY[k] * g + sin(a) * q, ROWZ[k] * g + cos(a) * q, u + 0.5f, ROWY[k] * g + sin(a) * (q + 0.2f), ROWZ[k] * g + cos(a) * (q + 0.2f), 0.035f * (1 - q), 0, i % 2 == 0 ? VOID : ICE, i % 2 == 0 ? STEEL : WHITE, 2); } }
            if (tail) snap(m, b, ROWY[k] * f1, ROWZ[k] * f1, 0.45f, 0.4f + k, 0.026f);
        }
        if (!first && t < 5) wipe(m, t, true);
    }
'''+s[b:]
r("h = 0.60f * p * grow; torn = 0.62f; hollow(m, 0, -0.17f * p + h * 0.7f * end, 0, 0.44f * p * grow","h = 0.90f * p * grow; torn = 0.62f; hollow(m, 0, -0.05f * p + h * 0.7f * end, 0, 0.66f * p * grow")
r("snap(m, 0, -0.17f * p + h * 0.7f, 0, 0.5f * p","snap(m, 0, -0.05f * p + h * 0.7f, 0, 0.75f * p"); r("d = p * (0.42f + 0.8f * ease(q))","d = p * (0.62f + 0.8f * ease(q))")
r('case 13 -> gash(m, 0, 0.05f, 0, 1.25f * p * ease((t + 0.4f) / 1.4f) * (1 - 0.6f * smooth((t - 12) / 9)), ease((t + 0.3f) / 2) * (1 - smooth((t - 9) / 9)), 0.55f, 3);','case 13 -> stabbed(m, t, dur, p);')
a=s.index("    // ------------------------------------------------------------------ everybody, the plain spells")
s=s[:a]+open('plain.txt').read()
r('"unopening_red_room", "crevice_men"}','"unopening_red_room", "crevice_men", "different_dimension_sphere", "ultimate_spatial"}')
r('case 17 -> redRoom(m, t, dur, r);','case 17 -> redRoom(m, t, dur, r); case 19 -> sphere(m, t, dur, r); case 20 -> edgeRises(m, t, dur, r);')
r('case 16 -> punched(m, t, dur, p);','case 16 -> punched(m, t, dur, p); case 20 -> collapse(m, t, dur, p);')
open('HqSpatial.java','w').write(s)
