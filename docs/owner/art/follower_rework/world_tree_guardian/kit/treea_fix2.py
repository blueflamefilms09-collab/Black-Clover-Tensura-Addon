"""Root Drag, second version: a middle root with side roots and earth on it and a thin root with hairs, modelled in Blender.
  <python with bpy> treea_fix2.py <TreeAModels2.java to write> <magic_kit_treea.png, changed in place>
Helpers and bake are read from treea_make_kit.py, which is not changed; saves treea_fix2.blend beside this file. Blocks. The roots stand straight along y, TreeAMoves.bend lays them along their way; the turf that bulges over them is drawn by TreeAMoves.drag with the picture painted here (one new cell in an empty place of the sheet)."""
import os, sys; import numpy as np; from PIL import Image
CELL = (64, 204, 48, 48)
def paint(png):
    """turf that is torn open along its middle: grass as bright as the ground on both sides, a ragged crack of dark earth with a few pebbles; it repeats along the crack"""
    P = np.array(Image.open(png).convert("RGBA")); x, y, w, h = CELL; a = P[y:y + h, x:x + w]; assert not a[..., 3].any() or a[..., 3].all(), "the cell is taken"; g = np.random.RandomState(6); v, u = np.mgrid[0:h, 0:w]
    G = np.array([(74, 118, 42), (92, 142, 52), (108, 160, 62), (124, 178, 74), (146, 198, 92)], np.uint8); E = np.array([(44, 28, 18), (66, 43, 27), (92, 62, 38), (120, 84, 54)], np.uint8)
    n = g.randn(h, w); a[..., :3] = G[np.clip(np.round(2 + n * .9).astype(int), 0, 4)]; s = v / h * 6.2832; mid = w / 2 + 1.6 * np.sin(s + 1) + .7 * np.sin(s * 3); wide = 4.6 + 1.5 * np.sin(s * 2 + 2) + .35 * g.randn(h)[:, None]; d = np.abs(u + .5 - mid)
    a[..., :3] = np.where((d < wide)[..., None], E[np.clip(np.round(d / wide * 2.2 + n * .55).astype(int), 0, 3)], a[..., :3]); a[..., :3] = np.where(((d >= wide) & (d < wide + 1.2))[..., None], np.array((58, 92, 34), np.uint8), a[..., :3]); a[..., 3] = 255; Image.fromarray(P).save(png)
paint(sys.argv[2])
HERE = os.path.dirname(os.path.abspath(__file__)); K = open(os.path.join(HERE, "treea_make_kit.py"), encoding="utf8").read(); exec(K[:K.index("# ------------------------------------------------------------------ 1. the root that is bent")])
def root_(name, L, r0, rows, sides, side, clods, seed):
    global R
    R = np.random.RandomState(seed); P = [(.05 * math.sin(i * 1.7 + seed), L * i / rows, .05 * math.cos(i * 2.6 + seed)) for i in range(rows + 1)]; rad = [r0 * (1 - .72 * (i / rows) ** 1.3) * (1 + .20 * math.sin(i * 2.4 + seed)) for i in range(rows)] + [.012]; limb(P, rad, "bark", sides, 32, .14, W * 1.12)
    for i, a, l, r in side:                                             # side roots: thin, kinked, they lie back along the root
        p = V(P[i]); d = V(math.cos(a), 0, math.sin(a)); limb([p, p + d * l * .65 + V(0, .25 * l, 0), p + d * l * .95 + V(0, .85 * l, 0)], [r, r * .75, .008], "bark", 3, 44, .05, W * 1.22)
    for i, a in clods: d = V(math.cos(a), 0, math.sin(a)); lump(V(P[i]) + d * rad[i] * .8, (.13, .15, .13), "dirt", W * 1.1, n=8, rough=.25, k=34)
    done(name, .3, .55)
root_("runner", 5.0, .185, 9, 5, ((2, 1.2, .55, .06), (4, 4.0, .60, .055), (6, .4, .50, .05)), ((5, 2.0),), 3)
root_("thread", 5.0, .095, 8, 3, ((3, .8, .45, .035), (5, 3.6, .42, .03)), (), 8)
exec(K[K.index("# ------------------------------------------------------------------ into Blender"):].replace("treea_kit.blend", "treea_fix2.blend").replace("TreeAModels", "TreeAModels2").replace("The solid things of the World-Tree Guardian's first ten attacks", "The roots of Root Drag, second version").replace("kit/treea_make_kit.py", "kit/treea_fix2.py"))
