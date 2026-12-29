# part of veilb_kit.py: Empress Stun, the audience hall and the sleeping empress
# ------------------------------------------------------------------ her face: a carved sheet, chin at y 0, hairline at 2.7, half as wide as 1; the front looks along +z
import numpy as _n
_v = [0, .07, .18, .32, .50, .70, .85, 1]; W_ = lambda v: _n.interp(v, _v, [.30, .60, .88, 1.02, 1.07, 1.04, .95, .76]); D_ = lambda v: _n.interp(v, _v, [.66, .84, .94, .98, .97, .97, .92, .68]); G_ = lambda x, s: math.exp(-(x / s) ** 2)
def skull(u, v, out=0.):                                                         # round and soft: full cheeks, a small chin, only a hint of a nose
    a = u * math.radians(84); x = W_(v) * sin(a); z = D_(v) * max(0, cos(a)) ** .72 - .10; y = 2.7 * v
    z += .10 * G_(x, .10) * G_(v - .315, .035) + .035 * G_(x, .22) * G_(v - .205, .03) - .035 * G_(abs(x) - .44, .22) * G_(v - .43, .06)
    n = unit(V(sin(a) * .9, 0, cos(a) + .2)); return V(x, y, z) + n * out
US = [-1, -.78, -.56, -.36, -.18, -.06, .06, .18, .36, .56, .78, 1]; VS = [0, .06, .14, .22, .285, .315, .35, .50, .66, .80, 1]
carve(skull, 0, 0, "mask", kind=GEM, us=US, vs=VS, deep=.35)
tube([((0, -1.25, -.30), .52), ((0, -.75, -.26), .36), ((0, -.2, -.20), .33), ((0, .35, -.12), .38)], "skin", W * .90, n=10, k=12, caps=(False, False))
done("empress", 1.0, .62)
for name, cell in (("eyeopen", "eye"), ("eyeshut", "lid")):
    for s in (1, -1):
        us = [.10, .19, .28, .37, .46, .56]; vs = [.345, .425, .505]
        for j in range(2):
            for i in range(5):
                a, b = (us[i], us[i + 1]) if s > 0 else (-us[i + 1], -us[i]); P = [skull(a, vs[j], .035), skull(b, vs[j], .035), skull(b, vs[j + 1], .035), skull(a, vs[j + 1], .035)]; pic(P, cell, (i / 5, .5 * (1 - j), .2, .5), kind=GEM); L_.Q[-1] = L_.Q[-1] if s > 0 else (L_.Q[-1][0], [L_.Q[-1][1][q] for q in (1, 0, 3, 2)], *L_.Q[-1][2:])
    MODELS[name] = (list(L_.Q), .3, 1.); L_.Q.clear()
# hair: a dark fall round the back of the head, parted over the brow, two great buns with rose bands, two locks before the shoulders
def back_(u, v): a = math.radians(74 + 212 * (u + 1) / 2); y = mix(-1.5, 2.95, v); r = _n.interp(v, [0, .35, .7, .9, 1], [1.30, 1.22, 1.16, .98, .55]); w = 1 + .05 * cos(a * 9); return V(sin(a) * r * w, y, cos(a) * r * 1.05 * w - .22)
carve(back_, 12, 4, "hair", deep=.8); i0 = count()
for s in (1, -1):
    crown_ = [(s * .02, 2.40, .98), (s * .02, 3.05, .55), (s * .02, 3.12, -.35), (s * .55, 2.42, .80), (s * .92, 2.05, .42), (s * .98, 2.62, -.1), (s * .60, 2.98, .20), (s * .05, 2.75, .92), (s * .55, 2.70, .72), (s * 1.02, 1.6, .18), (s * .9, 1.6, -.2), (s * .7, 2.9, -.5)]; hull(crown_, "hair", W * 1.05, k=12, skip=(-s, 0, 0))
    lump((s * 1.12, 3.02, -.25), (.62, .60, .60), "hair", 14, W * 1.1, wild=.04, k=12); tube([((s * .74, 2.72, -.2), .40), ((s * .90, 2.86, -.22), .48), ((s * .98, 2.92, -.23), .42)], "rosep", W, n=7, k=12)
    tube([((s * .98, 1.9, .30), .20), ((s * 1.10, .9, .42), .24), ((s * 1.02, -.3, .52), .22), ((s * .98, -1.7, .55), .10)], "hair", W, n=5, k=12); tube([((s * 1.02, -.28, .52), .27), ((s * 1.01, -.55, .53), .25)], "gold", W, METAL, n=6, k=14)
    tube([((s * .35, 3.3, -.5), .05), ((s * 1.9, 3.55, -.1), .05)], "gold", W, METAL, n=4, k=14); lump((s * 2.0, 3.56, -.08), (.17, .17, .17), "pearl", 7, W, GEM, wild=.0, k=14)
    for q in range(2): lump((s * (1.92 + .02 * q), 3.24 - .28 * q, -.08), (.09, .11, .09), "pearl", 6, W, GEM, wild=0, k=14)
for s in (1, -1):                                                                 # two soft wings of hair from the parting down to the temples
    low = lambda u: .86 - .40 * u ** 1.5; carve(lambda u, v: skull(s * mix(.0, 1.06, u), mix(low(u), 1.0, v), .06 + .10 * sin(v * pi * .8)), 5, 3, "hair", W * 1.25, u=(0, 1) if s > 0 else (1, 0), deep=.5)
done("empresshair", 1.0, .5)
# crown: a gold band, five leaf spikes with pearls, a rose jewel
arc = lambda a, r, y: V(sin(a) * r, y, cos(a) * r - .12)
for i in range(8):
    a, b = (-1.25 + 2.5 * k / 8 for k in (i, i + 1)); face([arc(a, 1.05, 2.52), arc(b, 1.05, 2.52), arc(b, 1.12, 2.86), arc(a, 1.12, 2.86)], "gold", W, METAL, k=14, out=arc((a + b) / 2, 1, 0)); face([arc(a, 1.12, 2.86), arc(b, 1.12, 2.86), arc(b, .9, 2.86), arc(a, .9, 2.86)], "gold", W, METAL, k=14, out=(0, 1, 0))
for i, h in enumerate((.75, 1.15, 1.75, 1.15, .75)):
    a = (i - 2) * .56; c, t = arc(a, 1.10, 2.80), unit(V(cos(a), 0, -sin(a))); n = unit(V(sin(a), 0, cos(a))); w = .30 if i != 2 else .36; hull([c + t * w * .5, c - t * w * .5, c + t * w + V(0, h * .42, 0) + n * .05, c - t * w + V(0, h * .42, 0) + n * .05, c + V(0, h, 0) + n * .12, c + n * .14 + V(0, h * .36, 0), c - n * .05 + V(0, h * .3, 0)], "gold", W, METAL, k=14, skip=(0, -1, 0)); lump(c + V(0, h + .10, 0) + n * .13, (.12, .12, .12), "pearl", 6, W, GEM, wild=0, k=14)
    hull([c + n * (.13 + .10 * z) + t * x * .12 + V(0, h * .36 + y * .17, 0) for x, y, z in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1))], "rosep" if i % 2 == 0 else "nacre", W, GEM, k=20)
done("empresscrown", .5, .7)
# shoulders and robe, the crossed collar; its lower end fades into the hall
sh = lambda y, a, b, z: [(cos(T * j / 14) * a, y, z + sin(T * j / 14) * b) for j in range(14)]
loft([sh(-4.4, 2.0, 1.35, -.3), sh(-3.0, 2.15, 1.30, -.3), sh(-2.1, 2.12, 1.18, -.3), sh(-1.55, 1.85, 1.02, -.30), sh(-1.18, 1.35, .84, -.28), sh(-.92, .80, .62, -.28)], "brocade", W, k=11, caps=(False, False))
for s in (1, -1):
    for off, w, cell in ((0, .34, "pale"), (.27, .22, "gold")): q = [V(s * (.46 + off), -.74 - off * .5, .22), V(s * (.36 + off * .8), -1.12, .60 + .02 * s), V(-s * (.12 - off), -1.95, .98 + .02 * s), V(-s * (.45 - off), -3.2, 1.08 + .02 * s)]; [face([a - V(s * w * .5, 0, -.03), a + V(s * w * .5, 0, .03), b + V(s * w * .5, 0, .03), b - V(s * w * .5, 0, -.03)], cell, W, k=14, out=(0, .2, 1)) for a, b in zip(q, q[1:])]
    tube([((s * 1.75, -1.75, -.2), .62), ((s * 2.25, -2.7, .25), .70), ((s * 1.75, -3.5, .95), .72), ((s * .6, -3.75, 1.35), .60)], "rosed", W, n=8, k=11, caps=(False, False)); tube([((s * .72, -3.72, 1.32), .66), ((s * .50, -3.77, 1.38), .64)], "gold", W, METAL, n=8, k=14, caps=(False, False))
fan_ = lambda r, y0, y1: (lambda u, v: (lambda a: V(sin(a) * mix(.62, r, v), mix(y0, y1 - .55 * abs(u) ** 2, v), -.28 + cos(a) * mix(.55, r * .8, v)))(math.radians(180 + 112 * u)))      # a high collar stands round the nape
G1 = [[V(fan_(1.62, -1.02, .55)(-1 + i / 5, j / 2)) for i in range(11)] for j in range(3)]
for j in range(2):
    for i in range(10): P = [G1[j][i], G1[j][i + 1], G1[j + 1][i + 1], G1[j + 1][i]]; m = sum(P) / 4; [face([p + V(o_[0], 0, o_[2]) * .03 for p in P], cell, W, k=11, out=o_) for cell, o_ in (("rosed", V(m[0], .3, m[2])), ("pale", -V(m[0], .3, m[2])))]
for i in range(10): a, b = G1[2][i], G1[2][i + 1]; [face([a, b, b + V(0, .13, 0), a + V(0, .13, 0)], "gold", W, METAL, k=14, out=V(a[0], 0, a[2]) * o_) for o_ in (1, -1)]
done("empressrobe", 1.0, .55)
# ------------------------------------------------------------------ the wide stair, z 0 (first step) to -3.6, 8.4 wide, 2.1 high; a rose carpet, lacquer cheeks with gold caps
ST = 6
for i in range(ST):
    y, z = i * .35, -.55 * i
    for a, b, cell in ((-4., -1.2, "stone"), (-1.2, 1.2, "brocade"), (1.2, 4., "stone")): face([(a, y, z), (b, y, z), (b, y + .35, z), (a, y + .35, z)], cell, W * .82, k=10, out=(0, 0, 1)); face([(a, y + .35, z), (b, y + .35, z), (b, y + .35, z - .55), (a, y + .35, z - .55)], cell, W, k=10, out=(0, 1, 0))
for s in (1, -1):
    hull([(s * x, y, z) for x in (4.0, 4.5) for y, z in ((0, .35), (.62, .35), (2.75, -3.2), (2.75, -3.9), (0, -3.9))], "lacquer", W, METAL, k=10, skip=(0, -1, 0)); hull([(s * x, y, z) for x in (3.93, 4.57) for y, z in ((.62, .42), (.74, .42), (2.75, -3.2), (2.88, -3.2), (2.75, -3.95), (2.88, -3.95))], "gold", W, METAL, k=10); lump((s * 4.25, 1.02, .16), (.30, .32, .30), "pearl", 8, W, GEM, wild=0, k=12)
face([(-4, 2.1, -3.3), (4, 2.1, -3.3), (4, 2.1, -4.4), (-4, 2.1, -4.4)], "stone", W, k=8, out=(0, 1, 0)); done("stair", 1.4, .5)
# ------------------------------------------------------------------ the gate of the hall: lacquer pillars with gold rings, a beam, a bent roof with raised corners; 9.4 wide, z 0, foot at 0
for s in (1, -1):
    loft(rings([(0, .55, .55, s * 4.1, 0), (.35, .55, .55, s * 4.1, 0), (.45, .42, .42, s * 4.1, 0), (7.1, .37, .37, s * 4.1, 0)], 6), "lacquer", V(1.3, 1.1, 1.1), METAL, k=8, caps=(False, False))
    for y in (2.6, 6.4): loft(rings([(y, .47, .47, s * 4.1, 0), (y + .28, .47, .47, s * 4.1, 0)], 6), "gold", W, METAL, k=10)
box(-5.0, 5.0, 6.75, 7.25, -.32, .32, "lacquer", V(1.3, 1.1, 1.1), METAL, k=8); box(-4.6, 4.6, 7.25, 7.40, -.36, .36, "gold", W, METAL, k=8)
rf = lambda x: (7.55 + .85 * (abs(x) / 5.9) ** 3, 9.0 + .35 * (abs(x) / 5.) ** 3)
X_ = [-5.9, -4.2, 0, 4.2, 5.9]
for a, b in zip(X_, X_[1:]):
    for s in (1, -1): p = [(a, rf(a)[0], 1.75 * s), (b, rf(b)[0], 1.75 * s), (b * .86, rf(b)[1], .12 * s), (a * .86, rf(a)[1], .12 * s)]; m = [(a * .93, rf(a)[0] + .42, 1.0 * s), (b * .93, rf(b)[0] + .42, 1.0 * s)]; face([p[0], p[1], m[1], m[0]], "rosed", W, METAL, k=9, out=(0, 1, s), along=(0, 1, 0)); face([m[0], m[1], p[2], p[3]], "rosed", W * .85, METAL, k=9, out=(0, 1, s), along=(0, 1, 0)); face([(a, rf(a)[0] - .16, 1.78 * s), (b, rf(b)[0] - .16, 1.78 * s), (b, rf(b)[0] + .04, 1.78 * s), (a, rf(a)[0] + .04, 1.78 * s)], "gold", W, METAL, k=9, out=(0, 0, s))
    face([(a, rf(a)[0] - .14, 1.7), (b, rf(b)[0] - .14, 1.7), (b, rf(b)[0] - .14, -1.7), (a, rf(a)[0] - .14, -1.7)], "plum", W, k=6, out=(0, -1, 0)); hull([(x * .86, rf(x)[1] + e, z) for x in (a, b) for e in (-.05, .22) for z in (-.16, .16)], "gold", W, METAL, k=9)
for s in (1, -1): tube([((s * 5.0, rf(5.)[1] + .05, 0), .22), ((s * 5.5, rf(5.)[1] + .35, 0), .18), ((s * 5.6, rf(5.)[1] + .85, 0), .05)], "gold", W, METAL, n=5, k=10); face([(s * 5.9, rf(5.9)[0], 1.75), (s * 5.9, rf(5.9)[0], -1.75), (s * 5.07, rf(5.9)[1], 0)], "plum", W * 1.2, k=8, out=(s, 0, 0))
done("gate", 1.6, .5)
# ------------------------------------------------------------------ a crane of rose gold on a lacquer foot, neck high, wings half open; 3.6 high, looks along +z
loft(rings([(0, .62, .62), (.14, .60, .60), (.22, .48, .48), (.58, .46, .46), (.72, .58, .58)], 6), "lacquer", W, METAL, k=12, caps=(False, True))
for s in (1, -1): tube([((s * .14, .72, .05), .05), ((s * .15, 1.35, -.10), .045), ((s * .12, 1.9, .0), .08)], "gold", W, METAL, n=4, k=12)
loft(rings([(-1.05, .04, .04, 0, 2.0), (-.55, .24, .20, 0, 2.05), (0, .36, .34, 0, 2.08), (.38, .22, .26, 0, 2.28), (.52, .12, .14, 0, 2.45)], 6, axis="z"), "copper", W, METAL, k=12)
tube([((0, 2.32, .42), .16), ((0, 2.75, .62), .10), ((0, 3.15, .45), .075), ((0, 3.50, .50), .08), ((0, 3.62, .66), .10), ((0, 3.60, .80), .05)], "copper", W, METAL, n=4, k=12); hull([(.045, 3.60, .78), (-.045, 3.60, .78), (0, 3.66, .78), (0, 3.52, 1.42)], "gold", W, METAL, k=14); hull([(.07, 3.70, .62), (-.07, 3.70, .62), (0, 3.80, .55), (0, 3.70, .78)], "rosep", W, GEM, k=14)
for s in (1, -1):
    for i in range(5): cup((s * .30, 2.28 - .03 * i, .28 - .16 * i), (s * (.95 - .16 * i), .85 - .10 * i, -.25 - .28 * i), (s * .3, -.4, 1), 1.55 - .10 * i, .46, "ray", V(.86, .50, .46) * (1 - .06 * i), bend=-.12, n=1)
for i in range(3): cup((0, 2.05, -.8), ((i - 1) * .3, -.2, -1), (0, 1, 0), .85, .36, "ray", V(.80, .44, .42), bend=-.1, n=1)
done("crane", .8, .55)
# ------------------------------------------------------------------ a shell of mother-of-pearl that closes round a foe: one of four curved plates, foot at 0, 2.5 high, before +z; its rim is thick and dark
rr = lambda v: _n.interp(v, [0, .12, .35, .6, .8, .93, 1], [.45, .66, .82, .78, .56, .28, .04]); fp = lambda u, v, r=1.: V(sin(u * .80) * r * rr(v), 2.5 * v, cos(u * .80) * r * rr(v))
for j in range(3):
    for i in range(2): a, b, c, d = i - 1, i, (0, .30, .72)[j], (.30, .72, 1)[j]; taper = lambda v: .97; face([fp(a * taper(c), c), fp(b * taper(c), c), fp(b * taper(d), d), fp(a * taper(d), d)], "nacre", W * (.86 + .14 * j / 3), METAL, k=14, out=fp(0, c) * V(1, 0, 1) + V((a + b) * .3, 0, 0))
    c, d = (0, .30, .72)[j], (.30, .72, 1)[j]; face([fp(-.97, c, .9), fp(.97, c, .9), fp(.97, d, .9), fp(-.97, d, .9)], "plum", W * 1.2, k=14, out=-fp(0, c) * V(1, 0, 1))
    face([fp(.97, c, 1.005), fp(.78, c, 1.03), fp(.78, d, 1.03), fp(.97, d, 1.005)], "gold", W, METAL, k=14, out=fp(1, c) * V(1, 0, 1))
done("shellplate", .5, .7)
lump((0, 0, 0), (1, 1, 1), "pearl", 16, W, GEM, wild=0, k=8); done("pearl", .2, .9)
