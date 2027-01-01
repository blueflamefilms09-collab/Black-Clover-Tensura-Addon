"""Firstleaf, the seed of light in the Verdant Oracle's hands (PREVIEW). Geometry scripted in Blender's Python module (bpy, bmesh) with the follower weapons' kit, skin painted by that kit; not hand-modelled in the window.
<python with bpy> -B make_seed.py   -> firstleaf.{txt,png,_glow.png,blend}      1 unit = 1/40 block in the hand, y up out of the palms, +z = towards the foe, 0 0 0 = where the palms meet"""
import os, sys
H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(H, "..", "..", "weapons", "gear_lower_ranks", "source")); sys.dont_write_bytecode = True
import bpy                                                     # noqa: F401  (first: it brings bmesh and mathutils)
import numpy as np
from math import sin, cos, radians as rad
from kit import Kit, Mat, Vector
k = Kit("firstleaf")
def heart(P, n):
    """the seed: a green-gold husk below, a crack of light round the shoulder, white-gold where the sprout breaks out"""
    y, a = P[:, 1], np.degrees(np.arctan2(P[:, 2], P[:, 0])); yield y > 6.5, "f4f08a", .45; yield y > 8.5, "fffbd0", .75; yield (np.abs((a + y * 5) % 60 - 30) < 7) & (y > 0), "fff6b0", .7
seed = Mat("8fae34 b4cc46 d2e060 e8ec84 f8f6b4", amp=.05, base=.55, glow=("d8ee60", .30), decal=heart)
gold = Mat("7a4c1a b07c2c dba740 f4cf6c ffefb0", grain="wood", amp=.12, base=.56)
stem = Mat("5f9a2e 82bc3c a6d850 cdee7c f0fbb8", amp=.05, base=.6, glow=("c8f070", .26))
root = Mat("eef0a0 fbfac8 fffff0", glow=("f4f6a8", .6), amp=0)
def leaf(p, out, tilt, L, W, curl, name, pale=False, face=58):
    """a leaf with thickness and a keel, its upper side turned `face` degrees towards the foe so that it can be read from the front. Its picture is painted in the leaf's own length and width"""
    out = Vector(out).normalized(); across = Vector((0, 1, 0)).cross(out).normalized(); lean = rad(face) * (1 if across.z > 0 else -1); p, th, R, line = Vector(p), tilt, [], []; N = 6; prof = (.16, .74, 1., .92, .58, .04)
    for i, w in enumerate(prof):
        d = out * cos(rad(th)) + Vector((0, sin(rad(th)), 0)); m = Vector((0, cos(rad(th)), 0)) - out * sin(rad(th)); n, side = m * cos(lean) + across * sin(lean), across * cos(lean) - m * sin(lean); h = W * w / 2; t = .55 if 0 < i < N - 1 else .25; dish = .22 * W * w; line.append((np.array(p), np.array(side)))
        R.append([p + side * h + n * dish, p + n * t, p - side * h + n * dish, p - side * h * .94 + n * (dish - 2 * t), p - n * t, p + side * h * .94 + n * (dish - 2 * t)]); p = p + d * L / (N - 1); th += curl
    pts = np.array([q for q, _ in line]); r = np.array(prof) * W / 2
    def art(P, n):
        d = ((P[:, None] - pts[None]) ** 2).sum(2); i = np.clip(d.argmin(1), 0, N - 2); seg = pts[i + 1] - pts[i]; t = np.clip(((P - pts[i]) * seg).sum(1) / (seg ** 2).sum(1), -.6, 1); u = (i + t) * L / (N - 1); v = ((P - pts[i]) * np.array([q for _, q in line])[i]).sum(1); half = np.interp(u, np.arange(N) * L / (N - 1), r)
        yield v > 0, "84c840" if not pale else "a4dc58", .16; yield v <= 0, "6cb234" if not pale else "8ccb48", .12
        yield ((u - np.abs(v) * .9) % 4.2 < 1.0) & (np.abs(v) > .6), "b6e46a", .24
        yield np.abs(v) > half - 1.0, "e6c65a", .20; yield np.abs(v) < .75, "f6f6a8", .60; yield u > L - 1.8, "f2dc7c", .35
    k.loft(R, Mat("4f8f2a 6cb234 84c840 a4dc58", amp=0, glow=("a8e060", .1), decal=art), name)
# the seed: a faceted almond, point up, in a nest of four gold twigs that rests on the palms
k.lathe([(-1.6, 1.6), (.4, 4.3), (3.2, 5.6), (6.0, 5.0), (8.6, 3.0), (10.6, 1.1)], seed, "seed", 10, sq=(1, .9))
for i in range(6):
    a = rad(60 * i); at = lambda r, y, da=0: (cos(a + rad(da)) * r, y, sin(a + rad(da)) * r)
    k.tube([at(1.2, -2.6), at(4.6, -1.4, 6), at(6.9, 1.6, 12), at(7.2, 4.4, 20), at(6.0, 6.4, 28)], lambda t: 1.25 - .75 * t, gold, "nest", 5)
    if i % 2 == 0: k.prism([(-.3, 0), (-1.7, 2.4), (-1.0, 4.6), (0, 6.6), (1.0, 4.6), (1.7, 2.4), (.3, 0)], 0, .4, gold, "nest_leaf", bevel=.2, at=at(7.0, 2.8, 16), rot=(24, 90 - 60 * i - 16, 0))
k.lathe([(-3.4, .8), (-2.8, 2.4), (-1.8, 2.8), (-1.2, 2.0)], gold, "knot", 8)
# the sprout: one clean stem in a soft bend, two big leaves, a small third one lower, a folded bud between them
S = [(0, 9.4, 0), (.4, 11.2, .1), (.7, 13.0, .1), (.4, 14.6, 0)]; k.tube(S, lambda t: 1.35 - .35 * t, stem, "stem", 6)
leaf((.4, 14.0, 0), (1, 0, .42), 24, 17, 9.5, -9, "leaf_big"); leaf((.3, 13.4, 0), (-1, 0, .46), 14, 15.5, 8.5, -7, "leaf_wide"); leaf((.7, 11.6, .5), (.45, 0, 1), 10, 9, 5.6, -8, "leaf_small", True, 0)
k.shard((.4, 17.0, 0), 1.3, 3.2, root, "bud", (0, 45, 0))
# three roots of light that run down between the hands, each ends in a drop
for x, z, L in ((.2, .6, 11.0), (-1.7, -.5, 7.2), (1.9, -.3, 5.8)):
    k.tube([(x * .4, -3.0, z * .4), (x, -5.4, z), (x * 1.25, -3 - L * .7, z), (x, -3 - L, z)], lambda t: .62 - .3 * t, root, "root", 4); k.shard((x, -3 - L - 1.0, z), .95, 1.7, root, "drop", (0, 45, 0))
print(k.build(H, (.5, .5, 0, 1 / 40), 0, ("F4F6A8", .08, .45, .9)))
bpy.ops.wm.read_factory_settings(use_empty=True)               # the same geometry as an openable Blender file
for p in k.parts: me = bpy.data.meshes.new(p["name"]); p["bm"].to_mesh(me); bpy.context.scene.collection.objects.link(bpy.data.objects.new(p["name"], me))
bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(H, "firstleaf.blend"), compress=True)
