"""Stonehide's club and shield. PREVIEW ONLY.   <python with bpy> build_weapons.py   -> ../model/  (.txt + .png + _glow.png, the mod's mesh format, and .blend)
Geometry: scripted in Blender's Python module with the weapon lane's kit (../../weapons/gear_lower_ranks/source/kit.py). Pixels: painted by that kit, not by hand.
  club    new: the stone-knob club of the card. A hewn boulder strapped to a wooden haft with leather, one hot crack.
  shield  the weapon lane's Monolith Shield, only re-exported: no chamfer on studs nobody can see, coarser pixels to match the skin, the rune at 45 % light."""
import math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "..", "weapons", "gear_lower_ranks", "source"))
import weapons as W
import bpy, numpy as np
from PIL import Image
from weapons import Kit, Mat, Vector, STONE, BRASS
OUT = os.path.join(HERE, "..", "model"); real = Kit.box
Kit.box = lambda self, c, s, mat, name, rot=(0, 0, 0), bevel=0.0, jitter=0.0, seed=0, **kw: real(self, c, s, mat, name, rot, 0 if max(s) < 2.5 else bevel, jitter, seed, **kw)

def club():
    k = Kit("stoneknob_club"); lea, au = Mat("2c160e 4a2817 6b3d24 8e5a38 b27f56", "wrap", .1), Mat(BRASS)
    def crack(P, n):
        a = np.abs(P[:, 0] - 1.6 * np.sin(P[:, 1] * .55) - .3 * (P[:, 1] - 48)); on = (n[2] > .5) & (P[:, 1] > 42) & (P[:, 1] < 57)
        yield on & (a < 1.7), "3a2a26", 0
        yield on & (a < 1.0), "ff8a32", .8
    st, plain = Mat(STONE, "stone", .20, .52, decal=crack), Mat(STONE, "stone", .20, .56)
    k.lathe([(-4, 1.6), (-2.6, 2.7), (-.4, 2.5), (.4, 1.7)], plain, "pommel", 6)
    k.lathe([(0, 1.7), (22, 1.5), (42, 2.2)], Mat("2a160d 45260f 663a18 875227 aa7340 cf9d62", "wood", .24), "haft", 6, caps=(False, False))
    k.lathe([(3, 2.2), (17, 2.0)], lea, "grip", 6); k.lathe([(-.9, 2.6), (.9, 2.6)], au, "ring", 6, (0, 19, 0)); k.lathe([(34, 2.5), (37, 3.6), (41, 3.9)], lea, "socket", 6)
    r = np.random.default_rng(4)
    def stone(c, s, seed, mat, n=3):                                              # a hewn block: a drum with its corners knocked off, few big faces
        q = np.random.default_rng(seed); pts = []
        for j, (y, f) in enumerate(((-1, .62), (-.45, 1), (.5, .96), (1, .55))):
            for i in range(6): a = math.tau * (i + .5 * (j % 2)) / 6; w = f * q.uniform(.88, 1.08); pts.append((c[0] + s[0] * w * math.cos(a), c[1] + s[1] * y + q.uniform(-.5, .5), c[2] + s[2] * w * math.sin(a)))
        k.add(W._hull(pts), mat, f"stone{seed}")
    stone((0, 49, 0), (9.2, 10.5, 8.0), 5, st); stone((-7.6, 53.5, 1.2), (4.6, 5.0, 4.4), 8, plain); stone((7.4, 44.6, -.8), (4.4, 4.6, 4.6), 12, plain); stone((3.4, 59.0, -1.6), (4.6, 4.2, 4.4), 17, plain)
    for z in (-1, 1): k.box((-2.4, 47.6, 7.0 * z), (2.6, 12.5, 1.8), lea, f"strap{z}", (0, 0, 14)); k.box((-1.2, 43.0, 8.0 * z), (1.8, 1.8, .9), au, f"stud{z}", (0, 0, 14))
    k.lathe([(-1.3, 9.6), (1.3, 9.6)], lea, "belt", 6, (0, 44.2, 0), (0, 0, 10), (1, .92), caps=(False, False))
    return k, 10.5, ("FFFFFF", .06, .5, 1.0), {}

total = 0
for name, fn, ang, ds, dens in (("stoneknob_club", club, 45, .85, .6), ("monolith_shield", W.monolith_shield, 90, 1.0, .8)):
    k, grip, glow, deform = fn(); sc = 1 / 40 / ds; d = (grip - min(v.co.y for p in k.parts for v in p["bm"].verts if p["layer"] < 3)) * sc
    for p in k.parts: p["d"] = dens
    bpy.ops.wm.read_factory_settings(use_empty=True)
    for p in k.parts: me = bpy.data.meshes.new(p["name"]); p["bm"].to_mesh(me); bpy.context.scene.collection.objects.link(bpy.data.objects.new(p["name"], me))
    bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.abspath(os.path.join(OUT, name + ".blend")))
    total += k.build(OUT, (.5 - d * math.cos(math.radians(ang)), .5 - d * math.sin(math.radians(ang)), ang, sc), grip, glow, deform)["quads"]
p = os.path.join(OUT, "monolith_shield_glow.png"); g = Image.open(p).convert("RGBA"); r, gr, b, a = g.split(); Image.merge("RGBA", (r, gr, b, a.point(lambda v: int(v * .45)))).save(p)
print("both hands:", total, "quads"); assert total <= 2000
