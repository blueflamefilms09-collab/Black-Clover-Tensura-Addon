"""Falling Bough and Crownfall, second version: the old tree beside the spot with the torn fork the bough hangs on, its heaps of leaves, and for the giant tree its great limbs and three heaps of leaves that fall apart over the whole field. Modelled in Blender.
Paints one new cell (thick foliage) into an empty place of the sheet, saves treeb_fix2.blend beside this file and writes TreeBModels2.java. Drawn by TreeBMoves.bough and TreeBMoves.crownfall.
  <python with bpy> treeb_fix2.py <TreeBModels2.java to write> <magic_kit_treeb.png, changed in place>
Helpers and bake are read from treeb_kit.py, which is not changed. Blocks; what grows has its foot at y 0. ELDER looks with its torn fork along +x; a HEAP is about 1 in radius round its own middle."""
import os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; sys.path.insert(0, HERE); import numpy as np; from PIL import Image
CELL = (192, 192, 64, 64)
def paint(png):
    """thick foliage: small leaves over each other in five greens, each with a light tip and a dark foot, dark gaps between"""
    P = np.array(Image.open(png).convert("RGBA")); x, y, w, h = CELL; a = P[y:y + h, x:x + w]; assert not a[..., 3].any() or a[..., 3].all(), "the cell is taken"
    C = np.array([(22, 44, 20), (36, 68, 26), (54, 96, 32), (78, 128, 42), (108, 160, 54), (150, 196, 74)], np.uint8); g = np.random.RandomState(4); I = np.zeros((h, w), int)
    v, u = np.mgrid[0:h, 0:w]; soft = np.sin(u / w * 6.2832 * 2 + 1) * np.cos(v / h * 6.2832 * 2) * .6
    for n in range(640):
        X, Y = g.randint(w), g.randint(h); t = 2.2 + n / 640 * 1.3 + soft[Y, X] + g.randn() * .5; flip = 1 if g.rand() < .5 else -1
        for dx, dy, k in ((0, 0, 1), (1, 0, .5), (2, 0, 0), (0, 1, .3), (1, 1, -.2), (2, 1, -.8), (1, 2, -1.2), (-1, 0, .1), (-1, -1, .9), (0, -1, 1.3)): I[(Y + dy) % h, (X + dx * flip) % w] = int(np.clip(round(t + k), 0, 5))
    a[..., :3] = C[I]; a[..., 3] = 255; Image.fromarray(P).save(png)
paint(sys.argv[2])
K = open(os.path.join(HERE, "treeb_kit.py"), encoding="utf8").read(); exec(K[:K.index("# ================================================================== Grove Without Axes")]); AT["foliage"] = CELL
_lf = loft; loft = lambda g, cell, *a, **q: _lf(g, cell, *a[:3], lambda k: .08 + .55 * (k % 2) + .15 * (k // 2 % 2), lambda i: .05 + .50 * (i % 2) + .2 * (i // 2 % 2)) if cell == "foliage" else _lf(g, cell, *a, **q)                  # on the round heaps the picture is folded face by face, never stretched
def heap(at, r, seed, n=8, flat=.62, tone=1., bumps=2, cards=5):
    """a heap of leaves with smaller ones growing out of it, twigs of loose leaves on its outline"""
    clump(at, r, flat, "foliage", n, seed, cards, "leaves", tone)
    for j in range(bumps): a = seed * 1.9 + tau * j / bumps + .5; clump(V(at) + V(cos(a) * .72, .10 + .18 * (j % 2), -sin(a) * .72) * r, r * (.56 - .06 * (j % 2)), .78, "foliage", 5, seed + 11 + j, 1, "leaves", tone * (1.08 - .1 * (j % 2)))
# ================================================================== Falling Bough: roots, trunk and the torn fork (0), the crown (1)
T_ = curve((0, -.5, 0), (.12, 1.4, .05), (-.16, 3.2, 0), (.05, 5.2, -.08), (-.18, 7.6, 0), n=8); tube("bark", T_, lambda k: .92 * (1 - .66 * k) + .34 * max(0, 1 - k * 5), 9, shape=ridge(4, .11), vs=V4)
for k in range(5): a = tau * k / 5 + .5; d, s = V(cos(a), 0, -sin(a)), V(-sin(a), 0, -cos(a)); L = 1.7 + .4 * sin(k * 2.2); loft([[d * r + s * u * t + UP * y for u, y in ((-1.6, -.3), (-.7, h * .6), (.7, h * .6), (1.6, -.3))] for r, h, t in ((.6, 1.1, .22), (1.1, .55, .19), (L, .04, .08))], "bark", lambda m, s=s, d=d: s * (m @ s) * 4 + UP * .4 + d * .1, us=lambda k: k / 3, vs=lambda i: tri(i / 2))
tube("bark", curve((-.05, 3.5, 0), (.55, 4.35, .0), (1.30, 5.05, 0), n=3), lambda k: .62 - .10 * k, 8, shape=ridge(3, .10), vs=V4, cut="wood", jag=.75)          # the fork: a jagged pale wound where the bough was
for w, r in (([(0, 4.7, 0), (-1.1, 6.0, .7), (-1.8, 7.0, 1.2)], .30), ([(-.1, 5.4, 0), (-.9, 6.8, -.9), (-1.4, 7.8, -1.3)], .28), ([(-.1, 6.2, 0), (.5, 7.3, .8), (.8, 8.2, 1.2)], .24), ([(0, 2.4, 0), (-.8, 2.9, -.5), (-1.2, 2.9, -.9)], .17)): fork(w, r, .07, 4, 2)
part = 1
for i, (x, y, z, r, b) in enumerate(((-.5, 9.1, 0, 2.05, 2), (-2.2, 7.7, 1.2, 1.45, 1), (-1.7, 8.1, -1.7, 1.45, 1), (1.0, 8.7, 1.5, 1.35, 1), (.7, 9.6, -1.4, 1.30, 0))): heap((x, y, z), r, i + 2, 7, .66, (1.05, .92, .96, 1.0, 1.10)[i], b, 3)
clump((-1.35, 3.1, -1.0), .5, seed=31, cell="foliage", cards=2); done("ELDER")
# the bough itself, the same as in treeb_kit.py, but with the new thick leaves
i0 = K.index("# ================================================================== Falling Bough"); exec(K[i0:K.index("done(", i0)].replace("seed=i + 20)", 'seed=i + 20, cell="foliage")')); done("BOUGH")
# ================================================================== Crownfall: the great limbs of the giant (they grow out of the end of its trunk, foot at 0), three heaps of leaves
for w, r in (([(0, -.6, 0), (1.9, 1.2, .9), (3.9, 2.0, 1.7)], .46), ([(0, -.4, 0), (-1.8, 1.3, -1.2), (-3.8, 2.3, -1.9)], .46), ([(0, 0, 0), (-1.0, 1.9, 2.0), (-1.7, 2.9, 3.7)], .40), ([(0, 0, 0), (1.1, 1.9, -2.0), (1.6, 3.0, -3.7)], .40), ([(0, .2, 0), (.2, 2.6, .2), (-.2, 4.8, -.1)], .44)): fork(w, r, .09, 6, 3)
done("LIMBS")
heap((0, 0, 0), 1., 3, 9, .66, 1.04, 3, 6); done("HEAP_A"); heap((0, 0, 0), 1., 7, 8, .72, .93, 2, 6); done("HEAP_B"); heap((0, 0, 0), 1., 12, 8, .60, 1.12, 2, 5); done("HEAP_C")
exec(K[K.index("# ------------------------------------------------------------------ into Blender"):].replace("treeb_kit.blend", "treeb_fix2.blend").replace("TreeBModels", "TreeBModels2").replace("The solid things of the World-Tree Guardian's second eleven attacks", "The tree of Falling Bough and the crown of Crownfall, second version").replace("kit/treeb_kit.py", "kit/treeb_fix2.py").replace('"TREE", "OAK", "TAPROOT"', '"ELDER",'))
