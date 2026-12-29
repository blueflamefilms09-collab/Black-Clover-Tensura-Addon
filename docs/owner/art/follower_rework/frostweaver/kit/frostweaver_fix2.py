"""The repair of Winter's Weave and Cross-Stitch (FrostweaverModels2.java), modelled in Blender: a body bound tight in a weave of ice (head, shoulders, hips and ankles stay readable; the cords over it are drawn in Java), the ice that grows up round its feet, and a long embroidery needle.
Paints one new cell into an empty place of magic_kit_frostweaver.png: a fine close weave of ice thread; its alpha is the height, so it frays when it goes.
  <python with bpy> frostweaver_fix2.py <FrostweaverModels2.java to write> <magic_kit_frostweaver.png> <file.blend to write>
Uses the building blocks and the bake of make_kit.py (same frame: blocks, y up)."""
import os, sys
import numpy as np
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__)); SRC = open(HERE + "/make_kit.py", encoding="utf8").read(); BAKE = "# ------------------------------------------------------------------ into Blender"
exec(SRC[:SRC.index("\n# ------------------------------------------------------------------ one arm of the loom")])
AT.update(plait=(152, 192, 64, 64))
def paint(png):
    P = np.array(Image.open(png).convert("RGBA")); X, Y, w, h = AT["plait"]; assert not P[Y:Y + h, X:X + w, 3].any(); y, x = np.mgrid[0:h, 0:w]
    u, v = (x + y) % 8, (x - y) % 8; over = ((x + y) // 8 + (x - y) // 8) % 2 == 0; a = np.where(over, v, u); n = np.where(a == 0, 0, np.where(a < 3, 2, np.where(a < 5, 4, np.where(a < 7, 3, 1)))) - np.where(over, 0, 1) + (np.random.RandomState(4).rand(h, w) > .97) * 2        # a fine close weave on the slant, deep in colour, so that the cords over it stand out
    ramp = np.array([(c >> 16 & 255, c >> 8 & 255, c & 255) for c in (0x453A9C, 0x5B58C0, 0x7580DA, 0x93A8EE, 0xB4CCFA, 0xE2F0FF)]); P[Y:Y + h, X:X + w, :3] = ramp[np.clip(n, 0, 5)]; P[Y:Y + h, X:X + w, 3] = np.clip(70 + 24 * n + 90 * np.random.RandomState(8).rand(8, 8).repeat(8, 0).repeat(8, 1), 70, 255); Image.fromarray(P).save(png)
# ================================================================== the wound body, 2.36 high: rows of height, half width, half depth (FrostweaverMoves.BODY knows them too)
BODY = [(0, .46, .42), (0.14, .34, .31), (0.5, .41, .36), (0.96, .54, .42), (1.2, .53, .38), (1.46, .74, .46), (1.62, .66, .42), (1.76, .32, .31), (1.94, .42, .41), (2.18, .40, .40), (2.34, .22, .22), (2.38, .03, .03)]
def at(y, k): return float(np.interp(y, [r[0] for r in BODY], [r[k] for r in BODY]))
N = 10; X, Y, w, h = AT["plait"]
for r, (lo, hi) in enumerate(zip(BODY, BODY[1:])):
    for i in range(N):
        p = lambda k, c: V(math.cos(T * k / N) * c[1], c[0], math.sin(T * k / N) * c[2]); f = [p(i + 1, lo), p(i, lo), p(i, hi), p(i + 1, hi)]; u0 = (i % 5) * 12.8; v = lambda y: Y + h - .3 - (h - .6) * (y % 2.4) / 2.4
        e = [(X + u0 + 12.5, v(lo[0])), (X + u0 + .3, v(lo[0])), (X + u0 + .3, v(hi[0])), (X + u0 + 12.5, v(hi[0]))]; quad(f, e, [W * (.80 if lo[0] in (1.76, .96, .14) else 1)] * 2 + [W * (.80 if hi[0] in (1.76, .96, .14) else 1)] * 2, GEM)
done("cocoon", .30, .74)
# ================================================================== ice round the feet: seven thick crystals that stand up and lean outwards, small between big
for j in range(7):
    a = T * j / 7 + .3; l = (.95, .52, .78, .46, 1.05, .58, .70)[j]; spear((math.cos(a) * .40, -.06, math.sin(a) * .36), (math.cos(a) * .62, 1, math.sin(a) * .62), l, .24 + .08 * l, .20 + .06 * l, "ice" if j % 2 == 0 else "deep", .42, .75, (V(.62, .62, 1.0), V(.86, .92, 1.0), W), GEM, V(-math.sin(a), 0, math.cos(a)) * .3 + V(math.cos(a), 0, math.sin(a)))
done("icefoot", .3, .6)
# ================================================================== the embroidery needle: a block long, its point at the origin; dark blue steel, a pale tip, a long golden eye
rows = [(0., .004), (.16, .026), (.50, .038), (.74, .044)]; tube([(0, y, 0) for y, h in rows], [h for y, h in rows], "deep", [V(1.0, 1.0, 1.0), V(.9, .9, 1.0), V(.75, .75, .95), V(.75, .75, .95)], GEM, n=4)
for s in (1, -1): tube([(0, .72, 0), (s * .075, .82, 0), (s * .060, .95, 0), (0, 1.02, 0)], [.036, .030, .028, .024], "gold", W, METAL, n=4, ref=(0, 0, 1), ends=False)
done("needle", .05, .9)
paint(sys.argv[2]); BLEND = os.path.abspath(sys.argv[3])
exec(SRC[SRC.index(BAKE):].replace('os.path.join(HERE, "kit.blend")', "BLEND").replace("FrostweaverModels", "FrostweaverModels2").replace("make_kit.py writes", "frostweaver_fix2.py writes"))
