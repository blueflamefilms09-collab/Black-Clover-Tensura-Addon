"""War-Doll Seraph's Seraph Wing Halberd, remade from the shipped one part for part (PREVIEW). Geometry scripted in Blender's Python module (bpy, bmesh) with the weapon lane's kit; skin painted by that kit.
Not hand-modelled in the Blender window.   <python with bpy> -B make_halberd.py      -> ../weapon/     1 unit = 1/40 block in the hand"""
import json, os, sys
H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(H, "..", "..", "weapons", "gear_lower_ranks", "source")); sys.dont_write_bytecode = True
import bpy                                                     # noqa: F401  (first: it brings bmesh and mathutils)
import numpy as np
from weapons import Kit, Mat, Vector, GOLD, STEEL, WHITE, NAVY, sin, cos, rad

GRIP = 24                                                      # the middle of the navy wrap: that is where the shipped halberd is held
k = Kit("seraph_wing_halberd")
au, po, na, sky = Mat(GOLD), Mat(WHITE, "wood", .05, .60), Mat(NAVY, "wrap", .12), Mat("3c4496 5a64c0 7a84d8 949ee8 b4bcf4 dde2ff", "wood", .06, .55)
# shaft: bell foot, porcelain rod, gold ball joints, navy wrap with three rings and a ribbon
k.lathe([(-5.5, 2.0), (-4.6, 2.2), (-1.4, 1.1), (0, 1.5), (.8, 1.0)], au, "butt", 8)
k.lathe([(.8, 1.05), (59, 1.05)], po, "shaft", 8, caps=(False, False))
k.lathe([(17, 1.4), (31, 1.4)], na, "grip", 8)
for y in (17, 24, 31): k.lathe([(-.6, 1.45), (-.6, 1.8), (.6, 1.8), (.6, 1.45)], au, f"wrapring{y}", 8, (0, y, 0), caps=(False, False))
for y, b in ((34, 2.1), (47, 2.1)): k.lathe([(-1.7, 1.05), (-.9, b), (.9, b), (1.7, 1.05)], au, f"ball{y}", 8, (0, y, 0), caps=(False, False))
for z, L, x in ((.5, 9.5, 1.9), (-.5, 6.5, 3.1)): k.prism([(.7, 32), (1.9, 32), (x + 1.2, 32 - L * .5), (x + .9, 32 - L), (x - .5, 32 - L + 1.6), (x - .2, 32 - L * .5)], z, .3, na, f"ribbon{L}", .1)      # knotted over the hand
# head: crowned socket with the blue core, a leaf point, two fans of feathers (porcelain in front, blue behind)
k.lathe([(57, 1.1), (58, 2.6), (59.2, 2.9), (62, 2.3), (64, 2.9), (65, 1.6)], au, "socket", 8)
for f in (1, -1): k.gem((0, 61.4, 2.5 * f), 1.35, Mat("3f7cff 8fc4ff f0f8ff", glow=("6fb0ff", 1)), f"core{f}", 1, (1, 1.35, .6))
def inlay(P, n): x, y = np.abs(P[:, 0]), P[:, 1]; yield (x < .62) & (y < 84), "e0ab3c", 0
k.blade([(y, -w, w) for y, w in ((63.5, 1.1), (67, 2.3), (71, 2.7), (77, 2.3), (84, 1.4), (90.5, .02))], .14, .95, Mat(STEEL, "steel", .10, .66, decal=inlay), "leaf", .34)
def feather(name, s, a, L, w, z, mat, vein):
    o = (1.7 * s, 61.2 + (100 - a) * .012, z)
    k.prism([(-w * .45, 0), (w * .45, 0), (w * .95, L * .55), (w * .62, L * .84), (0, L), (-w * .85, L * .78), (-w * .8, L * .4)], 0, .36, mat, name, .14, o, (0, 0, -a * s))
    q = lambda d, dz: Vector((o[0] + sin(rad(a)) * d * s, o[1] + cos(rad(a)) * d, z + dz))
    k.box(q(L * .28, 0), (.5, L * .5, 1.35 if vein else 1.1), au, name + "quill", (0, 0, -a * s))
    if vein: k.box(q(L * .70, 0), (.42, L * .30, 1.05), Mat("ffe9a8 fffbe6", glow=("fff0b8", .9)), name + "light", (0, 0, -a * s))
for s in (1, -1):
    for j, (a, L) in enumerate(((18, 18.5), (37, 18), (56, 16.4), (75, 14), (94, 11.2))): feather(f"white{s}{j}", s, a, L, 2.05 - .1 * j, .45 + .28 * (j % 2), po, True)
    for j, (a, L) in enumerate(((27, 20.5), (47, 19.6), (67, 17.4), (88, 14.2))): feather(f"blue{s}{j}", s, a, L, 2.6 - .1 * j, -.75 - .28 * (j % 2), sky, False)
# the halo: it floats over the fans round the tip and turns slowly
C = Vector((0, 87.5, 0)); k.ring(7.4, .42, Mat("f3cb58 fff0a8 ffffff", glow=("ffd860", .8)), "halo", 20, 4, C, layer=3); k.orbit(3, C, (0, 0, 1), .6)
for i in range(6): a = rad(60 * i); k.shard(C + Vector((cos(a) * 7.4, sin(a) * 7.4, 0)), .85, 1.5, Mat("ffe28a ffffff", glow=("fff0b0", 1)), f"star{i}", (0, 0, 60 * i - 90), layer=3)
sc = 1 / 40 / .85; ys = [v.co.y for p in k.parts for v in p["bm"].verts if p["layer"] < 3]; d = (GRIP - min(ys)) * sc; o = .5 - d * cos(rad(45))
print(k.build(os.path.join(H, "..", "weapon"), (o, o, 45, sc), GRIP, ("FFFFFF", .08, .5, 1.0)))
