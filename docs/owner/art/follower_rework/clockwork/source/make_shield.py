"""Timekeeper's Bulwark in the golem's own bronze, brass and crimson, inside the 2000-quad budget. PREVIEW ONLY.   <python with bpy> make_shield.py  -> ../model/timekeepers_bulwark*
Geometry made in Blender's python module (bpy) with the weapons lane's kit (weapons/gear_lower_ranks/source/kit.py, read only); pixels painted by script. Design after that lane's shield."""
import os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); OUT = os.path.join(HERE, "..", "model"); sys.path.insert(0, os.path.join(HERE, "..", "..", "weapons", "gear_lower_ranks", "source"))
import bpy, numpy as np
from math import sin, cos, pi, radians as rad
from kit import Kit, Mat
BRONZE, BRASS, IRON = "3a2018 5a3524 7c4b30 99643f b98256 d8a878", "4a2c14 7d5220 a97830 d3a045 ecc56c ffe9a6", "1f1618 32252a 4b3737 675050 8c7470 b09a94"
CRIM = "3c0d1a 5e1522 801f2b 9c2833 bd4640 dd7058"

_add = Kit.add
Kit.add = lambda self, bm, mat, name, layer=0, density=1.0, hidden=False: _add(self, bm, mat, name, layer, density * .5, hidden)     # texels of 1/20 block instead of 1/40: close to the skin's 1/16

def cog(n, r0, r1, c=(0, 0)):
    return [(c[0] + q * cos(2 * pi * i / n + d * pi / n), c[1] + q * sin(2 * pi * i / n + d * pi / n)) for i in range(n) for d, q in ((-.66, r0), (-.42, r1), (.42, r1), (.66, r0))]

def shield():
    k = Kit("timekeepers_bulwark"); bz, br, ir, cr = Mat(BRONZE, amp=.14), Mat(BRASS), Mat(IRON), Mat(CRIM, "wrap", .12); lamp = Mat("f0861c ffd674", glow=("ffae38", .9))
    k.prism(cog(16, 20.4, 24), -.6, 1.9, bz, "cog", .4)
    def dial(P, n):
        r, a = np.hypot(P[:, 0], P[:, 1]), np.degrees(np.arctan2(P[:, 0], P[:, 1])) % 360; f = P[:, 2] > .5; q = np.abs((a + 45) % 90 - 45); w = np.abs((a + 15) % 30 - 15) * np.pi / 180 * r
        yield f & (np.abs(r - 15.4) < .8), "7d5220", 0
        yield f & (r > 9.2) & (r < 14) & (w < np.where(q < 12, 1.7, 1.15)), "8a5a30", 0
        yield f & (np.abs(r - 7.8) < .6), "d3a045", 0
    k.lathe([(0, 16.4), (2.0, 16.4)], Mat("a89468 c6b488 dccfae ece2c6 f8f1dc", "stone", .08, .62, decal=dial), "dial", 20, rot=(90, 0, 0), phase=0, caps=(False, True), density=2.0)     # the dial keeps 1/40, or its hour marks turn to mush

    k.ring(17.8, 1.9, br, "rim", 24, 6, (0, 0, 1.3))
    for i in range(4): a = rad(90 * i); k.box((17.8 * cos(a), 17.8 * sin(a), 3.2), (2.2, 2.2, 1.2), lamp, f"lamp{i}", (0, 0, 45), .25)
    for i in range(4):                                       # four wheels let into the rim, each on a pin
        a = rad(90 * i + 45); c = (21.6 * cos(a), 21.6 * sin(a), 2.0); k.prism(cog(8, 4.2, 5.4), 0, 1.0, br, f"wheel{i}", .25, c); k.box((c[0], c[1], 3.4), (2.4, 2.4, .9), ir, f"pin{i}", (0, 0, 45), .3)
    def hand(L, w, name, layer, speed, phase, z):
        k.prism([(-w * .5, -3.4), (w * .5, -3.4), (w * .45, L * .5), (w * 1.7, L * .62), (0, L), (-w * 1.7, L * .62), (-w * .45, L * .5)], z, .8, Mat("1f1618 32252a 4b3737 5a4038 6e5044 8a6a58"), name, .16, layer=layer)
        k.orbit(layer, (0, 0, 0), (0, 0, 1), speed, phase)
    hand(9.0, 2.2, "hour", 3, -.10, 58, 2.3); hand(13.6, 1.6, "minute", 4, -1.2, -50, 3.4)
    k.lathe([(1.9, 4.2), (4.6, 3.6), (5.2, 2.4)], br, "hub", 10, rot=(90, 0, 0)); k.gem((0, 0, 5.4), 2.1, lamp, "core", 1, (1, 1, .7))
    for x, l, a in ((-3.2, 15, -7), (1.6, 11, 5)):           # crimson ribbon ends under the rim, the sash's cloth
        k.box((x, -20 - l / 2, 2.0), (4.2, l, .7), cr, f"sash{x}", (0, 0, a), .2); k.box((x + .12 * l / 2 * (1 if a > 0 else -1), -20 - l + 1.6, 2.0), (4.5, 1.2, .95), br, f"hem{x}", (0, 0, a), .2)
    for a in (0, 90): k.box((0, 0, -2.6), (38, 4.4, 1.6), ir, f"brace{a}", (0, 0, a), .35)
    k.box((0, 0, -4.6), (2.4, 12.5, 2.2), cr, "grip", bevel=.4)
    for y in (-7, 7): k.box((0, y, -4), (4.2, 2.2, 2.8), br, f"mount{y}", bevel=.4)
    return k

if __name__ == "__main__":
    k = shield(); s = k.build(OUT, (.5, .5, 90, 1 / 40), 0, ("FFFFFF", .05, .62, 1.0)); print(s); assert s["quads"] <= 2000
    bpy.ops.wm.read_factory_settings(use_empty=True)
    for p in k.parts: me = bpy.data.meshes.new(p.get("name", "part")); p["bm"].to_mesh(me); bpy.context.scene.collection.objects.link(bpy.data.objects.new(me.name, me))
    bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.abspath(os.path.join(OUT, "timekeepers_bulwark.blend")), compress=True)
