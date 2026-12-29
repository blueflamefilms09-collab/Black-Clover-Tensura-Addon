"""Gravity Well Mine, second version: a torn sod that bends into the dent (two kinds) and a pebble, modelled in Blender. The cloth itself is drawn in folds by HollowBMoves.mine with the picture painted here.
Paints one new cell, a strip of dark star cloth, into an empty place of the sheet, saves hollowb_fix2.blend beside this file and writes HollowBModels2.java.
  <python with bpy> hollowb_fix2.py <HollowBModels2.java to write> <magic_kit_hollowb.png, changed in place>
Helpers and bake are read from make_kit_hollowb.py, which is not changed. Blocks, y up; a sod's outer edge is at z 0, it hangs inward along +z."""
import os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; sys.path.insert(0, HERE); import numpy as np; from PIL import Image
CELL = (64, 240, 96, 16)                                               # in the units of the sheet; the file has two pixels for each
def paint(png):
    """repeats along its length; its top is the rim of the dent (dusk violet, soft clouds of stars), its foot the middle (nearly black); the clouds are drawn down and to one side, as if they ran into a drain"""
    P = np.array(Image.open(png).convert("RGBA")); x, y, w, h = (2 * c for c in CELL); a = P[y:y + h, x:x + w]; assert not a[..., 3].any() or (a[0, 0] == (62, 44, 120, 255)).all(), "the cell is taken"
    v, u = np.mgrid[0:h, 0:w].astype(float); g = np.random.RandomState(9); s = (u + v * 1.6) / w * 6.2832; n = sum(np.sin(s * f + p + v / h * q) * k for f, p, q, k in ((3, .4, 2, .5), (5, 2.1, -3, .35), (8, 4.0, 4, .3), (13, 1.0, -2, .2)))
    I = 4.1 - 4.2 * (v / h) ** .8 + 1.15 * n + ((u + v) % 2 - .5) * .5; C = [(5, 3, 14), (13, 8, 34), (24, 15, 62), (40, 26, 92), (62, 44, 120), (94, 66, 164), (134, 98, 206)]; a[..., :3] = np.array(C, np.uint8)[np.clip(np.round(I).astype(int), 0, 6)]; a[..., 3] = 255
    for i in range(46):                                                 # stars: a point, some with a short tail that points the way they fall
        X, Y = g.randint(w), g.randint(h - 3); c = ((246, 240, 255), (196, 168, 255), (255, 226, 160))[i % 7 % 3]; a[Y, X, :3] = c
        for k in range(1, 3 if i % 3 == 0 else 1): a[Y + k, (X - k) % w, :3] = (120, 92, 200)
    a[0, 0] = (62, 44, 120, 255); Image.fromarray(P).save(png)
paint(sys.argv[2])
K = open(os.path.join(HERE, "make_kit_hollowb.py"), encoding="utf8").read(); exec(K[:K.index("# ================================================================== STARFALL BEAM")])
for name, wide, long_, bow, seed in (("turf0", .62, .95, .30, 3), ("turf1", .48, .72, .20, 8)):
    g = np.random.RandomState(seed); N = 3; rows = []
    for i in range(N + 1): f = i / N; w = wide * (1 - .55 * f ** 1.6); y = .10 + bow * f * (1 - f) * 2.2 - .30 * f * f; rows.append([V(s * w * (1 + .22 * (g.rand() - .5)), y, long_ * f + .10 * (g.rand() - .5)) for s in (-1, 0, 1)])
    for i in range(N):                                                  # grass on its back, earth under it, a ragged brown edge
        for k in range(2):
            t = [rows[i][k], rows[i][k + 1], rows[i + 1][k + 1], rows[i + 1][k]]; t = t if np.cross(t[2] - t[0], t[3] - t[1])[1] > 0 else t[::-1]; face(t, "grass", W * (1.18 - .10 * i), MATTE, 22)
        for s, k in ((-1, 0), (1, 2)):
            a, b = rows[i][k], rows[i + 1][k]; d = V(-s * .10, -.17, 0); t = [a, b, b + d, a + d]; t = t if np.cross(t[2] - t[0], t[3] - t[1])[0] * s > 0 else t[::-1]; face(t, "earth", W * 1.35, MATTE, 22)
    a = rows[N]; d = V(0, -.16, -.10)
    for k in range(2): t = [a[k], a[k + 1], a[k + 1] + d, a[k] + d]; t = t if np.cross(t[2] - t[0], t[3] - t[1])[2] > 0 else t[::-1]; face(t, "earth", W * 1.45, MATTE, 22)
    for s in (-1, 1):                                                   # two hair roots at the torn edge
        c = a[1] + V(s * .16, -.10, -.02); face([c + V(-.03, 0, 0), c + V(.03, 0, 0), c + V(s * .10 + .01, -.24, .10), c + V(s * .10 - .01, -.24, .10)], "earth", W * 1.7, LEAF, 22)
    done(name, .2, .75)
ico(.5, "stone", 21, .22, W * 1.3, .72); done("pebble", .2, .8)
exec(K[K.index("# ------------------------------------------------------------------ into Blender"):].replace("kit_hollowb.blend", "hollowb_fix2.blend").replace("HollowBModels", "HollowBModels2").replace("The solid things of the Sovereign of Hollow Stars' second set of attacks", "The sods and pebbles of Gravity Well Mine, second version").replace("kit/make_kit_hollowb.py", "kit/hollowb_fix2.py"))
