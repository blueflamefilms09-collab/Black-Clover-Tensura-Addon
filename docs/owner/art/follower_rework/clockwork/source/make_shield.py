"""Timekeeper's Bulwark, the ONE design for the golem and the item. PREVIEW ONLY.   <python with bpy> make_shield.py  -> ../model/timekeepers_bulwark*
Geometry made in Blender's python module (bpy) with the weapons lane's kit (weapons/gear_lower_ranks/source/kit.py, read only); pixels painted by script in the skin's own ramps, one texel = 1/16 block.
From today's item: the plank-like cream face, four copper corner blocks, a dark and a gold hand, the bright square hub. From the weapons lane's version: steel planks behind, small cogs on the corners."""
import os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); OUT = os.path.join(HERE, "..", "model"); sys.path[:0] = [HERE, os.path.join(HERE, "..", "..", "weapons", "gear_lower_ranks", "source")]
import bpy, numpy as np
from math import sin, cos, pi, radians as rad
from kit import Kit, Mat
from make_look import M as RAMPS
_add = Kit.add
Kit.add = lambda self, bm, mat, name, layer=0, density=1.0, hidden=False: _add(self, bm, mat, name, layer, .4, hidden)     # .4 texel per 1/40 block = the skin's 1/16

def mat(m, **kw): return Mat(" ".join("%02x%02x%02x" % tuple(c) if not isinstance(c, str) else c[1:] for c in RAMPS[m]), amp=0, base=kw.pop("base", .5), **kw)      # flat steps by direction and edge, no noise
def cog(n, r0, r1, w):
    """n square teeth: straight flanks, `w` half wide"""
    P = []
    for i in range(n):
        a = 2 * pi * i / n; c, s = cos(a), sin(a); b = (r0 * r0 - w * w) ** .5; P += [(c * x - s * y, s * x + c * y) for x, y in ((b, -w), (r1, -w), (r1, w), (b, w))]
    return P

def shield():
    k = Kit("timekeepers_bulwark"); br, bz, ir, st, cu, cr = (mat(m) for m in "gbdskc"); lamp = Mat("ffae38 ffd674 fff3c0", amp=0, glow=("ffae38", .8))
    k.prism(cog(12, 20.4, 24, 3), -.6, 1.9, bz, "cog")
    planks = lambda P, n: [((P[:, 2] > .5) & (np.floor((P[:, 1] + 16.25) / 2.5) % 3 == 0), "%02x%02x%02x" % tuple(RAMPS["w"][2]), 0)]
    disc = lambda r, n=16: [(r * cos(2 * pi * (i + .5) / n), r * sin(2 * pi * (i + .5) / n)) for i in range(n)]
    k.prism(disc(17), 1.6, .6, mat("w", base=.55, decal=planks), "dial")
    k.ring(18.4, 2.0, br, "rim", 16, 4, (0, 0, 1.4), (0, 0, 11.25)); k.ring(15.9, .9, ir, "inner", 16, 4, (0, 0, 2.2), (0, 0, 11.25))
    for i in range(12):                                       # straight raised marks in dark iron: 4 thick, 8 thin
        a = rad(30 * i); q = i % 3 == 0; r = 12.2 if q else 12.8; k.box((r * sin(a), r * cos(a), 2.6), (3.2, 5.0, 1.2) if q else (1.5, 3.6, 1.2), ir, f"mark{i}", (0, 0, -30 * i))
    for i in range(4):                                       # today's copper corner blocks, a small cog and a steel pin on each
        a = rad(90 * i + 45); x, y = 19.6 * cos(a), 19.6 * sin(a); k.box((x, y, 1.6), (8, 8, 4.8), cu, f"corner{i}", (0, 0, 45)); k.prism(cog(6, 2.6, 3.8, .95), 4.5, .5, br, f"wheel{i}", 0, (x, y, 0)); k.box((x, y, 5.4), (1.9, 1.9, .9), st, f"pin{i}", (0, 0, 45))
    def hand(clock, L, w, m, name, layer, speed, z):          # modelled at its resting hour, so 10:10 without the game's turning; the orbit then moves it
        a = rad(clock); p = [(-w, -3), (w, -3), (w, L * .68), (w * 2.1, L * .68), (0, L), (-w * 2.1, L * .68), (-w, L * .68)]; k.prism([(x * cos(a) + y * sin(a), -x * sin(a) + y * cos(a)) for x, y in p], z, .45, m, name, layer=layer); k.orbit(layer, (0, 0, 0), (0, 0, 1), speed, 0)
    hand(305, 10.5, 1.1, mat("d", base=.3), "hour", 3, -.10, 3.8); hand(60, 14.2, .85, br, "minute", 4, -1.2, 5.0)
    k.box((0, 0, 4.2), (6.4, 6.4, 3.4), br, "hub"); k.box((0, 0, 6.2), (3.4, 3.4, 1.4), lamp, "core")
    for i, x in enumerate((-12, -6, 0, 6, 12)): k.box((x, 0, -3.0), (5.2, 2 * (15.5 ** 2 - (abs(x) * .85) ** 2) ** .5, 1.0), st, f"plank{i}")
    for y in (-10.2, 10.2): k.box((0, y, -4.0), (29, 3.4, 1.4), ir, f"brace{y}"); [k.box((x, y, -4.9), (1.6, 1.6, .6), br, f"stud{y}{x}") for x in (-1, 5, 12)]
    # the grip: a crimson bar as far behind the plate as a closed fist is deep, on two brass arms from the braces; a crimson pad where the forearm lies
    X, Z = -10, -12.2; k.box((X, 0, Z), (2.6, 21, 2.6), cr, "grip")
    for y in (-10.2, 10.2): k.box((X, y, (Z - 1.4 - 4) / 2), (3.4, 3.0, -Z + 1.4 - 4), br, f"mount{y}")
    k.box((X - 4, 10.2, -7), (3, 3, 5), br, "rest"); k.box((X - 4, 10.2, -10.5), (5.4, 5.4, 2.4), cr, "pad")
    for x, l, a in ((-3.4, 15, -5), (2.6, 11, 5)):            # the sash's crimson with a gold hem
        s, c = sin(rad(a)), cos(rad(a)); at = lambda d: (x + s * d, -21 - c * d, 1.4); k.box(at(l / 2), (5, l, .9), cr, f"ribbon{x}", (0, 0, a)); k.box(at(l - 2.2), (5.3, 1.6, 1.3), br, f"hem{x}", (0, 0, a))
    return k

if __name__ == "__main__":
    k = shield(); s = k.build(OUT, (.5, .5, 90, 1 / 40), 0, ("FFFFFF", .05, .62, 1.0)); print(s); assert s["quads"] <= 2000
    bpy.ops.wm.read_factory_settings(use_empty=True)
    for p in k.parts: me = bpy.data.meshes.new(p.get("name", "part")); p["bm"].to_mesh(me); bpy.context.scene.collection.objects.link(bpy.data.objects.new(me.name, me))
    bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.abspath(os.path.join(OUT, "timekeepers_bulwark.blend")), compress=True)
