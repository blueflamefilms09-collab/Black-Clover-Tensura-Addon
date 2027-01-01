"""The Dawn Lotus, focus of the Grace of the First Dawn (PREVIEW). Geometry scripted in Blender's Python module (bpy 5.3.1, bmesh) with the follower weapons' kit, skin painted by that kit; not hand-modelled in the window.
<python with bpy> -B make_lotus.py   -> ../weapon/dawn_lotus.{txt,png,_glow.png,blend}      1 unit = 1/40 block in the hand, y up out of the palms"""
import os, sys
H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(H, "..", "..", "weapons", "gear_lower_ranks", "source")); sys.dont_write_bytecode = True
import bpy                                                     # noqa: F401  (first: it brings bmesh and mathutils)
import numpy as np
from math import sin, cos, radians as rad
from kit import Kit, Mat, Vector
k = Kit("dawn_lotus")
PET = "c8a0ac e4c0c4 f7e2de fff4ec fffcf6"
def veins(ang, warm, tip):
    """warm light from the heart, a rose point and paler rose sides, so that every petal stands apart from the next"""
    c, s = cos(rad(ang)), sin(rad(ang))
    def f(P, n):
        u, v = P[:, 0] * c + P[:, 2] * s, np.abs(-P[:, 0] * s + P[:, 2] * c); yield (u > -99) & (n[1] <= -.2), "f8ded8", .42; yield (u > -99) & (n[1] > -.2), "fff0e8", .04; yield (v > 2.7) & (n[1] > -.2), "f3d0cc", .06; lit = .3 if n[1] <= -.2 else .03; yield u > tip - 2.4, "f2bcbc", lit; yield u > tip - 1.2, "e695a0", lit
        yield (u < warm) & (n[1] > -.2), "ffe2a8", .10; yield (u < warm - 1.6) & (n[1] > -.2), "ffcf78", .25
    return f
def rise(P, n):
    """the sun in three bands: white-gold where it leaves the water, then gold, then orange"""
    yield P[:, 1] < 8.2, "ffd468", .35; yield P[:, 1] < 6.6, "fff0b4", .6
gold, sun, core = Mat("8a5422 b97c30 e0aa48 f6d070 ffeeb0"), Mat("dc5520 ee7228 f98c34 ffa446 ffbc60", amp=0, base=.75, glow=("ff7a28", .22), decal=rise), Mat("ffe9a0 fff6d0", glow=("fff2b8", .7))
def petal(ang, r0, y0, tilt, L, W, curl, mat, name):
    """a petal with thickness: five stations along a line that bends upwards, a keel in the middle, a clear point"""
    out, side = Vector((cos(rad(ang)), 0, sin(rad(ang)))), Vector((-sin(rad(ang)), 0, cos(rad(ang)))); p, th, R = out * r0 + Vector((0, y0, 0)), tilt, []
    for i, w in enumerate((.42, .92, 1., .66, .04)):
        d = out * cos(rad(th)) + Vector((0, sin(rad(th)), 0)); n = Vector((0, cos(rad(th)), 0)) - out * sin(rad(th)); h = W * w / 2; t = .55 if i < 4 else .12; dish = .9 * w
        R.append([p + side * h + n * dish, p - n * .1 + n * t, p - side * h + n * dish, p - side * h * .9 + n * (dish - t), p - n * t, p + side * h * .9 + n * (dish - t)]); p = p + d * L / 4; th += curl
    k.loft(R, mat, name, density=1.2)
for i in range(8): petal(45 * i + 22.5, 3.2, 1.6, 4, 13.5, 7.6, 11, Mat(PET, "wood", .02, .50, glow=("ffd2be", .16), decal=veins(45 * i + 22.5, 0, 16)), f"outer{i}")
for i in range(8): petal(45 * i, 3.0, 2.8, 26, 11.5, 6.8, 12, Mat(PET, "wood", .02, .54, glow=("ffd2be", .20), decal=veins(45 * i, 6.2, 12)), f"mid{i}")
for i in range(6): petal(60 * i + 15, 3.4, 3.4, 52, 7.4, 5.6, 10, Mat(PET, "wood", .02, .58, glow=("ffcf9a", .26), decal=veins(60 * i + 15, 7.5, 99)), f"inner{i}")
k.lathe([(-1.2, .8), (-.4, 3.0), (1.2, 4.6), (2.6, 4.2)], gold, "calyx", 8)                     # the gold cup that rests on the palms
for i in range(4): k.shard((cos(rad(90 * i + 45)) * 4.4, .7, sin(rad(90 * i + 45)) * 4.4), .7, 1.9, gold, f"sepal{i}", (0, 0, 0))
# the rising sun: a faceted half ball that stands in the heart, a white-hot line where it meets the water, a thin gold ring round it, both turn slowly
k.lathe([(4.4, 5.3), (6.4, 6.1), (9.2, 5.4), (11.4, 3.6), (12.6, 1.2)], sun, "sun", 10, layer=3)
k.lathe([(4.6, 5.7), (4.9, 6.5), (5.5, 6.5), (5.8, 5.9)], core, "horizon", 10, caps=(False, False), layer=3)
for i in range(5): a = rad(72 * i); k.box((cos(a) * 5.75, 8.3, sin(a) * 5.75), (.5, 2.0, .7), core, f"ray{i}", (0, -72 * i, 0), layer=3)
k.orbit(3, (0, 6, 0), (0, 1, 0), .4)
print(k.build(os.path.join(H, "..", "weapon"), (.5, .5, 0, 1 / 40), 0, ("FFD890", .08, .5, 1.0)))
bpy.ops.wm.read_factory_settings(use_empty=True)               # the same geometry as an openable Blender file
for p in k.parts: me = bpy.data.meshes.new(p["name"]); p["bm"].to_mesh(me); bpy.context.scene.collection.objects.link(bpy.data.objects.new(p["name"], me))
bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(H, "..", "weapon", "dawn_lotus.blend"), compress=True)
