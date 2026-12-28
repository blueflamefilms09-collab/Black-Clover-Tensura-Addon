"""Undertow of Roots, second version: a long lotus root with its joints and hair roots, a thin runner, a floating round leaf, a closed bud on its bent stalk and one petal of the low flower, modelled in Blender. All of them are bent and laid on the water by GraceAMoves.roots.
Paints one new cell (wet root bark) into an empty place of the sheet, unwraps onto it, bakes the shade of the joints, saves gracea_kit_fix2.blend beside this file and writes GraceAModels2.java.
  <python with bpy> gracea_fix2.py <GraceAModels2.java to write> <magic_kit_gracea.png, changed in place>
Helpers and bake are read from gracea_kit.py, which is not changed. Blocks; what grows has its foot at y 0 and grows along y; +z is the upper side of a leaf, the inner side of a petal."""
import os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; sys.path.insert(0, HERE)
import gracea_paint; import numpy as np; from PIL import Image
NEW = {"wet": (0, 202, 48, 48), "budskin": (48, 202, 32, 48)}; gracea_paint.AT.update(NEW)
def paint(png):
    """wet: runs along the root (v), brown at the joints, pale ochre between, a wet light on top (u .25), green weed below; budskin: folded rose petals, green at the foot"""
    P = np.array(Image.open(png).convert("RGBA")); H = lambda h: (h >> 16 & 255, h >> 8 & 255, h & 255, 255); g = np.random.RandomState(5)
    x, y, w, h = NEW["wet"]; v, u = np.mgrid[0:h, 0:w]; j = np.abs((v % 24) - 12) / 12; I = 2.9 - 1.3 * j ** 7 + 1.3 * np.cos((u / w - .25) * 6.283) + g.randn(h, w) * .35 - 1.2 * (g.rand(h, w) > .965); I[(v % 24) < 1] = .6
    P[y:y + h, x:x + w] = np.array([H(c) for c in (0x3F2E20, 0x5C4530, 0x7C6144, 0x9C805A, 0xBFA67C, 0xE6D8B4)], np.uint8)[np.clip(np.round(I).astype(int), 0, 5)]; weed = (np.sin(u / w * 6.283) < -.55) & (g.rand(h, w) > .45); P[y:y + h, x:x + w][weed] = H(0x4C6A3A)
    x, y, w, h = NEW["budskin"]; v, u = np.mgrid[0:h, 0:w]; f = 1 - v / h; I = 1 + 4.2 * f - 1.6 * ((u + v // 3) % 8 == 0) + .8 * ((u + v // 3) % 8 == 2) + g.randn(h, w) * .25
    P[y:y + h, x:x + w] = np.array([H(c) for c in (0x3F7A46, 0xA8B878, 0xF3C9C4, 0xF193AC, 0xE0567F, 0xB92C5C)], np.uint8)[np.clip(np.round(I).astype(int), 0, 5)]
    Image.fromarray(P).save(png)
paint(sys.argv[2])
SRC = open(os.path.join(HERE, "gracea_kit.py"), encoding="utf8").read(); CUTS = "# ------------------------------------------------------------------ Dewdrop Mending", "# ------------------------------------------------------------------ into Blender"
exec(SRC[:SRC.index(CUTS[0])]); g_ = np.random.RandomState(3)
def long_root(name, L, rad, joints, n, hair, hairs):
    """a root along y: gentle swellings between its joints, thin at both ends, hair roots that lie back from every joint"""
    rows = []
    for i in range(joints * 2 + 1):
        f = i / (joints * 2); r = rad * (1.0 if i % 2 else .74) * (.45 + .55 * min(1, 5 * f)) * (.12 + .88 * min(1, 3.2 * (1 - f))); rows.append((max(.004, r), L * f))
    grid = [[V(cos(tau * k / n) * r, y, sin(tau * k / n) * r) for k in range(n + 1)] for r, y in rows]; loft(grid, "wet", lambda m: V(m[0], 0, m[2]), us=lambda k: k / n, v=(0, 1))
    for i, (p, t, c, pr, kd) in enumerate(Q): Q[i] = (p, [uv("wet", (q[0] - NEW["wet"][0]) / 48, (e[1] / L * joints / 2) % 1 if e[1] < L else .98) for q, e in zip(t, p)], c, pr, kd)
    for i, (p, t, c, pr, kd) in enumerate(Q):                                       # a face never runs over the end of the picture
        vs = [q[1] for q in t]
        if max(vs) - min(vs) > 30: Q[i] = (p, [(a, b + (47 if b < min(vs) + 10 else 0)) for a, b in t], c, pr, kd)
    for i in range(1, joints):
        for k in range(hairs): a = tau * (k + .37 * i) / hairs; o, y = V(cos(a), 0, sin(a)), L * i / joints; s = V(-sin(a), 0, cos(a)) * .022; quad([o * rad * .6 + V(0, y, 0) - s, o * rad * .6 + V(0, y, 0) + s, o * (rad + hair) + V(0, y - hair * 1.3, 0), o * (rad + hair) + V(0, y - hair * 1.3, 0)], [uv("wet", .5, .5)] * 4, V(.62, .50, .40), LEAF)
    done(name)
long_root("ROOT_LONG", 6.0, .27, 5, 6, .34, 3); long_root("ROOT_THIN", 6.0, .12, 4, 4, .30, 3)
# a floating leaf: a shallow bowl with a waved rim that turns up
n = 10; ring = lambda r, y: [V(cos(tau * k / n) * r * (1 + .05 * (k % 2)), y + .035 * (k % 2) * r, sin(tau * k / n) * r * (1 + .05 * (k % 2))) for k in range(n + 1)]; up = V(0, 1, 0); rr = ring(.74, .0); T_ = lambda p: uv("pad", .5 + .47 * p[0], .5 + .47 * p[2])
for k in range(0, n, 2): p = [V(0, -.05, 0), rr[k], rr[k + 1], rr[k + 2]]; p = p if np.cross(p[2] - p[0], p[3] - p[1]) @ up > 0 else p[::-1]; quad(p, [T_(x) for x in p], WHITE, LEAF)
r1 = ring(1.0, .15)
for k in range(n): p = [rr[k], rr[k + 1], r1[k + 1], r1[k]]; p = p if np.cross(p[2] - p[0], p[3] - p[1]) @ up > 0 else p[::-1]; quad(p, [T_(x) for x in p], WHITE * 1.0, LEAF)
done("LEAF_FLOAT")
turned("budskin", 6, ((.10, 0), (.25, .18), (.27, .42), (.15, .76), (.001, 1.04)), us=lambda k: k / 6, col=lambda i, k: WHITE * (.88 if k % 2 else 1.)); tube("stem", [(0, .04, 0), (.05, -.45, .0), (.0, -.95, .05)], lambda k: .055, 4, us=(0, .1)); done("BUD_SHUT")
petal("petal", "bud", 1.55, lambda v: .50 * math.sqrt(max(0, sin(pi * min(1, v * .80 + .20)))), .42, .06, 4, 2, inner=.95, tip=.10); done("PETAL_LOW")
exec(SRC[SRC.index(CUTS[1]):].replace("gracea_kit.blend", "gracea_kit_fix2.blend").replace("The solid things of the first eleven attacks of Grace of the First Dawn, modelled", "The water plants of Undertow of Roots, modelled").replace("gracea_kit.py writes", "gracea_fix2.py writes").replace("GraceAModels", "GraceAModels2"))
