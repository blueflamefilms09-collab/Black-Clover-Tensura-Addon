"""The Ironvine Duelist's sword, "Briar Oath" (PREVIEW, nothing goes into src/): a slender duelling sword; two twined iron briars make the guard ring and the knuckle bow, silver leaves grow on them.
Modelled in Blender 5.3 as a Python module:  python -B make_rapier.py   (interpreter with bpy, numpy, pillow)
Mesh helpers, pixel painter and export: ../../weapons/gear_lower_ranks/source/kit.py (read, not changed). y = along the blade, -x = the knuckle side (down in the fist), grip centre at 0 0 0.
Output: briar_oath.txt, .png, _glow.png, .blend"""
import math, os, sys
sys.dont_write_bytecode = True
import bpy, bmesh
import numpy as np
from mathutils import Vector
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "..", "weapons", "gear_lower_ranks", "source"))
from kit import Kit, Mat
sin, cos, pi, rad = math.sin, math.cos, math.pi, math.radians
k = Kit("briar_oath")
IRON = Mat("1c2029 303745 4c5567 717c91 a3aec1 dbe3ee", "metal", .22, .50)
VINE = Mat("1f242e 353d4c 525c6f 7a869b adb8ca e4ebf4", "metal", .30, .50)
VINE2 = Mat("191c24 292f3b 3f4757 5d687b 8793a7 bcc7d6", "metal", .30, .50)
STEEL = Mat("6d7d9c 8c9dbb a6b7d2 bccbe1 d6e2f1 f3f9ff", "steel", .05, .46)
WRAP = Mat("13111a 211c2a 332b3e 4a3f55 6a5d74", "wrap", base=.46, pitch=2.6)

def leafmat():
    def ribs(P, n):                                                     # Q space: y runs along the leaf
        yield (np.abs(P[:, 0]) < .5), "f2f8fb", 0
        yield (np.abs(P[:, 0]) >= .5) & ((np.abs(P[:, 0]) - P[:, 1] * .7) % 2.4 < .7), "56807e", 0
    return Mat("2f5452 4b7774 7ba19e b0cbca e2eff0", "metal", .1, .56, decal=ribs, local=True)
LEAF = leafmat()
def leaf(name, at, rot, L=8.0, W=4.2):
    """a folded leaf along +y: two flanks that meet in a rib, a point that curls back"""
    R = [[Vector((-w, y, z)), Vector((0, y, z + .55 * min(1, w))), Vector((w, y, z)), Vector((0, y, z + .55 * min(1, w) - .5))] for y, w, z in ((0, .35, 0), (L * .32, W / 2, .2), (L * .66, W * .36, .1), (L, .06, -.8))]
    k.put(k.loft(R, LEAF, name), at, rot)
def thorn(name, p, d, h=2.0, r=.62):
    """a three-sided thorn that points along d"""
    d = Vector(d).normalized(); q = Vector((0, 1, 0)).rotation_difference(d).to_matrix(); R = [[Vector(p) + q @ Vector((r * s * cos(2 * pi * i / 3), y, r * s * sin(2 * pi * i / 3))) for i in range(3)] for y, s in ((-.3, 1), (h, .04))]
    k.loft(R, VINE, name, caps=(False, False))
def briar(name, path, turns, r=.72, off=.62, taper=.35, n=22):
    """two iron stems twined round a line; both ends thin out"""
    P = [Vector(path(i / n)) for i in range(n + 1)]
    for s, m in ((0, VINE), (pi, VINE2)):
        L = []
        for i, p in enumerate(P):
            t = (Vector(path(min(1, i / n + .01))) - Vector(path(max(0, i / n - .01)))).normalized(); a = t.cross(Vector((0, 1, .01)) if abs(t.y) < .9 else Vector((1, 0, 0))).normalized(); b = t.cross(a); w = 2 * pi * turns * i / n + s
            L.append(p + (a * cos(w) + b * sin(w)) * off)
        k.tube(L, lambda t: r * (1 - taper * abs(2 * t - 1) ** 3), m, f"{name}{int(s > 0)}", 4)

# ---- pommel: an iron bud; grip in dark leather between two collars
k.lathe([(-15.2, .15), (-13.8, 1.5), (-11.6, 2.2), (-9.9, 1.6), (-9.0, 1.7)], IRON, "bud", 6, sq=(1, 1))
for i in range(4): k.put(k.loft([[Vector((-w, y, z)), Vector((0, y, z + .4)), Vector((w, y, z))] for y, w, z in ((-9.4, 1.0, 1.5), (-12.0, 1.35, 2.25), (-14.4, .1, 1.7))], LEAF, f"sepal{i}"), (0, 0, 0), (0, 45 + 90 * i, 0))
k.lathe([(-9.2, 1.45), (-2, 1.75), (3, 1.6), (6.4, 1.45)], WRAP, "grip", 8, sq=(1.12, .9), density=2)
for y in (-9.0, 6.4): k.lathe([(-.6, 1.5), (-.6, 2.15), (.6, 2.15), (.6, 1.5)], IRON, f"collar{y}", 8, (0, y, 0), caps=(False, False))
# ---- the root of the blade: a block, two leaf-shaped langets that lie on the flats
k.box((0, 8.6, 0), (5.6, 3.4, 3.2), IRON, "block", bevel=.7)
for f in (1, -1): k.prism([(-2.0, 8.5), (2.0, 8.5), (2.35, 12.0), (1.2, 15.0), (0, 18.6), (-1.2, 15.0), (-2.35, 12.0)], 1.02 * f, .34, LEAF, f"langet{f}", .2)
# ---- blade: long, straight, six-sided: flat with a narrow fuller line, ground edges
def grind(P, n):
    yield np.full(len(P), abs(n[0]) > .12), "f4faff", .16                       # the ground edges catch the light, as in the card
    yield (abs(n[0]) <= .12) & (np.abs(P[:, 0]) < .55) & (P[:, 1] < 70), "7486a8", 0
STEEL.decal = grind
k.blade([(9.5, -2.2, 2.2), (30, -2.05, 2.05), (52, -1.8, 1.8), (74, -1.5, 1.5), (84, -1.05, 1.05), (91, -.05, .05)], .12, .95, STEEL, "blade", .36)
# ---- the guard: a wide ring of briar round the fist, four stems that hold it, the knuckle bow down to the pommel
R, Y = 10.4, 9.0
tilt = lambda x, z: Y + .10 * x                                                             # the ring leans a little towards the knuckles
ring = lambda t: (R * cos(2 * pi * t), tilt(R * cos(2 * pi * t), 0), R * sin(2 * pi * t))
briar("ring", ring, 6, 1.15, .95, 0, 28)
bez = lambda *Q: lambda t: tuple(sum((Vector(q) * (math.comb(len(Q) - 1, i) * t ** i * (1 - t) ** (len(Q) - 1 - i)) for i, q in enumerate(Q)), Vector()))
briar("bow", bez((-R, tilt(-R, 0), 0), (-13.6, 2.5, 0), (-11.5, -11.5, 0), (-1.0, -12.0, 0)), 4, .95, .75, .3, 14)
for i, a in enumerate((35, 145, 215, 325)):
    c, s = cos(rad(a)), sin(rad(a)); k.tube([(R * c, tilt(R * c, 0), R * s), (7.4 * c, 11.6, 7.4 * s), (4.0 * c, 11.8, 4.0 * s), (1.6 * c, 8.8, 1.3 * s)], [.72, .62, .6, .7], (VINE, VINE2)[i % 2], f"stem{i}", 4)
# one thin vine climbs the blade: it lets go of the block and ends in a leaf
k.tube([(cos(t * 1.9 * pi + .4) * (3.1 - .25 * t), 10 + 17 * t, sin(t * 1.9 * pi + .4) * 1.9) for t in np.linspace(0, 1, 13)], lambda t: .85 - .4 * t, VINE, "climber", 4)
for i in range(10):
    a = 2 * pi * (i + .5) / 10; d = Vector((cos(a), (.55, -.45)[i % 2], sin(a))); thorn(f"thorn{i}", (R * cos(a) + d.x * .9, tilt(R * cos(a), 0) + d.y * .9, R * sin(a) + d.z * .9), d, 3.0, .95)
for i, t in enumerate((.25, .52, .78)):
    p = Vector(bez((-R, tilt(-R, 0), 0), (-13.6, 2.5, 0), (-11.5, -11.5, 0), (-1.0, -12.0, 0))(t)); d = Vector((-1, -.35 * i, (.5, -.5)[i % 2])); thorn(f"bthorn{i}", p + d.normalized() * .8, d, 2.2, .66)
leaf("leafA", (R * cos(rad(70)), 9.6, R * sin(rad(70))), (18, 20, -32), 9.0, 4.8)
leaf("leafB", (R * cos(rad(-60)), 9.8, R * sin(rad(-60))), (-20, 160, 30), 8.0, 4.4)
leaf("leafC", (-R * .96, 8.4, 2.4), (10, -70, 26), 8.0, 4.4)
leaf("leafD", (R * .98, 10.0, -1.5), (-8, 90, -12), 6.6, 3.8)
leaf("leafE", (2.6, 25.8, .3), (0, 25, -24), 6.4, 3.4)
st = k.build(HERE, (.5, .5, 45, 1 / 40), 0, ("FFFFFF", .05, .35, .7))
assert st["quads"] <= 1500, st
# the hand holds the middle of whatever is at the height of the grip, and the knuckle bow stood in that sum: the fist closed beside the leather. A clear speck opposite the bow puts the middle back on the grip
with open(os.path.join(HERE, "briar_oath.txt"), "a") as f: f.write("q 0 " + " ".join(f"{x} 0.0 {z} {u} {v}" for x, z, u, v in ((14.453, -6.905, 127.6, 127.6), (14.452, -6.905, 127.9, 127.6), (14.452, -6.904, 127.9, 127.9), (14.453, -6.904, 127.6, 127.9))) + "\n")
# the same bodies as Blender objects
bpy.ops.wm.read_factory_settings(use_empty=True)
for p in k.parts:
    me = bpy.data.meshes.new(p["name"]); p["bm"].to_mesh(me); o = bpy.data.objects.new(p["name"], me); bpy.context.scene.collection.objects.link(o); m = bpy.data.materials.new(p["name"]); m.diffuse_color = (*(p["mat"].ramp[len(p["mat"].ramp) // 2] / 255), 1); me.materials.append(m)
bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, "briar_oath.blend"))
