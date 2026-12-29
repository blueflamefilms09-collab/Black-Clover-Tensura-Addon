import numpy as np
from PIL import Image
im=Image.open('tex/magic_own_draft.png').convert('RGBA'); a=np.asarray(im).astype(int).copy(); R,G,B=a[...,0],a[...,1],a[...,2]
k=(G>=B*.97)&(G>R+15)&(B>R+12); print('repainted',k.sum())
l=(.3*R+.55*G+.15*B)/255; s=np.array([[8,28,92],[24,104,232],[52,176,255],[216,246,255],[255,255,255]],float); p=np.clip(l*1.15,0,1)*4; i=np.minimum(p.astype(int),3); f=(p-i)[...,None]; c=s[i]*(1-f)+s[i+1]*f
a[k,:3]=c[k]; Image.fromarray(a.astype('uint8')).save('tex/magic_own_draft.png')
f=open('HqLightning.java').read()
def r(a,b,n=1):
    global f
    assert a in f,a[:90]; f=f.replace(a,b,n)
r("for (int i = 0; i < n; i++) m.point(bx[i], by[i], bz[i], 0.05f + 5.0f * bw[i], alpha(hue, 0.55f * on)); m.ribbon(SOFT, true, 0, 0.5f);",
"""for (int i = 0; i < n; i++) {                                            // the glow follows the middle of the jogs and is never wider than they are long, so it folds nowhere
            int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1), A = Math.max(0, i - 2), B = Math.min(n - 1, i + 2); float x = (bx[A] + bx[a] + 2 * bx[i] + bx[b] + bx[B]) / 6, y = (by[A] + by[a] + 2 * by[i] + by[b] + by[B]) / 6, z = (bz[A] + bz[a] + 2 * bz[i] + bz[b] + bz[B]) / 6, X = bx[B] - bx[A], Y = by[B] - by[A], Z = bz[B] - bz[A];
            m.point(x, y, z, Math.min(0.04f + 4.5f * bw[i], 0.45f * (float) Math.sqrt(X * X + Y * Y + Z * Z)) * (i == 0 || i == n - 1 ? 0.15f : 1), alpha(GLOW, 0.60f * on));
        } m.ribbon(SOFT, true, 0, 0.5f);""")
r("    private static boolean real;\n","    private static boolean real; private static final int GLOW = 0xFF2476FF;\n")
r("m.halo(x, y, z, 0.1f, 2.6f * r, alpha(hue, 0.75f * on));","m.halo(x, y, z, 0.1f, 2.1f * r, alpha(GLOW, 0.70f * on));"); r("m.halo(x, y, z, 0.05f, 1.1f * r, alpha(WHITE, on));","m.halo(x, y, z, 0.05f, 0.75f * r, alpha(WHITE, on));")
r("alpha(blend(hue, WHITE, 0.35f), on)); } m.net(SOFT, true, 2);","alpha(GLOW, on)); } m.net(SOFT, true, 2);")
# speed lines of light
r("k % 3 == 0 ? hue() : INK,","real ? k % 2 == 0 ? FROST : hue() : k % 3 == 0 ? hue() : INK,")
r("cos(w) * r * 1.2f, 0.035f, 0, k, INK, fade);","cos(w) * r * 1.2f, 0.022f, 0, k, FROST, 0.7f * fade);")
# chain, own eyes: straighter and thinner near
r("(first ? 0.6f : 1), 0.20f, AZURE","(first ? 0.5f : 1), first ? 0.11f : 0.20f, AZURE"); r("0.040f * k0, 0.34f, AZURE","0.040f * k0 * (first ? 0.6f : 1), first ? 0.17f : 0.34f, AZURE")
# arrow: slim, long blade, small swept feathers, little current round it
r("float back = 2.3f * k0, w = (o == 0 ? 0.62f : 0.42f) * k0 * s;","float back = 2.6f * k0, w = (o == 0 ? 0.44f : 0.30f) * k0 * s;")
r("bw[i] = 0.10f * k0 * (0.2f + 1.3f * sin(","bw[i] = 0.085f * k0 * (0.2f + 1.3f * sin(")
r("q = 0.55f * k0 * s * f; bx[i] = X - 0.9f * f;","q = 0.34f * k0 * s * f; bx[i] = X - 1.0f * f;")
r("f * 9 - t * 1.6f + 3.1416f * k, R = (0.18f + 0.32f * rnd(i, b + k))","f * 7 - t * 1.6f + 3.1416f * k, R = (0.16f + 0.16f * rnd(i, b + k))"); r("(0.3f + 1.2f * rnd(i, b + 3)); } light(m, AZURE, FROST, on, 3);","(0.3f + 1.2f * rnd(i, b + 3)); } light(m, AZURE, FROST, on, 1);")
r("tip = Math.max(x0 + 1.2f, len * clamp((t + 0.6f) / 1.8f))","tip = Math.max(x0 + 1.2f, len * clamp((t + 0.6f) / 1.8f) - 0.9f * k0)"); r("tail = Math.max(x0, tip - 6.5f * k0 * (1 - gone))","tail = Math.max(x0, tip - 7.5f * k0 * (1 - gone))")
# lance: a glow of its own
r("float back = Math.max(first ? 2.2f : 0.4f, x - 11)","if (on > 0) { bn = 7; for (int i = 0; i < 7; i++) { bx[i] = Math.max(first ? 2 : 0, x - 3.4f + 0.95f * i); by[i] = y; bz[i] = 0; bw[i] = 0.16f * sin(3.1416f * (0.08f + 0.86f * i / 6)); } for (int i = 0; i < 7; i++) m.point(bx[i], by[i], bz[i], 5 * bw[i], alpha(GLOW, 0.6f * on)); m.ribbon(SOFT, true, 0, 0.5f); }\n        float back = Math.max(first ? 2.2f : 0.4f, x - 11)")
# barrage: smaller end, the sign of lightning clean
r("float z = i == 0 ? 0 : i == 1 ? 0.55f","float z = i == 0 ? 0 : i == 1 ? 0.55f") if False else None
r("blast(m, len, 0, 0, 2.3f * k0 * ease((a + 0.4f) / 1.2f), 1885 + (int) (a / 2), AZURE, FROST, 1 - smooth((a - 2.2f) / 2.5f));","blast(m, len, 0, 0, 1.3f * k0 * ease((a + 0.4f) / 1.2f), 1885 + (int) a, AZURE, FROST, 1 - smooth((a - 1.4f) / 2));")
open('HqLightning.java','w').write(f)
g=open('LightFilm.java').read()
for l in ("new float[]{1}, foes(16, 0, 1.4f)","new float[]{6.4f}, foes(16, 0, 15.4f)","new float[]{121}, new float[][]{{8, 2, 121}"):
    assert l in g; g=g.replace(l,"new float[]{}, "+l.split(", ",1)[1])
g=g.replace("foes(16, 0, 1.4f)","foes(16, 0, 6.6f)").replace("{{.8f, .8f}}, new float[]{}, foes(16","{{1.4f, .5f}, {6.4f, .8f}}, new float[]{}, foes(16")
open('LightFilm.java','w').write(g)
