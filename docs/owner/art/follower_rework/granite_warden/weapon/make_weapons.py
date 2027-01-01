"""Granite Warden: the lion shield and the stone hammer (PREVIEW, nothing goes into src/).
  <python with bpy> -B make_weapons.py        -> granite_hammer / lion_shield .txt .png _glow.png .blend
Geometry: scripted in Blender's Python module (bmesh, lathes, hulls, bevels) through the weapon lane's kit (../../weapons/gear_lower_ranks/source/kit.py, read only). Pixels: painted by that kit, two texels to a body pixel.
Units: 40 = 1 block, 2.5 = 1 body pixel. Hammer: grip at 0 0 0, haft along +y, it strikes along -x. Shield: +z is the front, the middle of the fist at 0 0 -BAR."""
import math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "..", "weapons", "gear_lower_ranks", "source"))
import bpy, bmesh, numpy as np
from mathutils import Matrix, Vector
from kit import Kit, Mat, noise
D, BAR, LEAN = .8, 12.5, 32                                                # texels per unit; fist to shield face; the hammer leans away from the head in the hand
STONE, DARK, GOLD, CRYS = "2f2834 4a4150 6a606c 8b818b aba1a7 cdc4c6", "241d2a 3b3340 524957 6d6370", "4a2a12 7d4f1b b27a29 dda941 f7d272 fff0b4", "3c1286 6a2ad0 9650f5 c58cff f0dcff"
def pits(P, n): q = noise(P, .8, 21); yield q > .93, "4a4150", 0; yield (q < .05), "cdc4c6", 0; yield (noise(P * [.5, 1, .5], .6, 5) > .965), "b27a29", 0      # pores, pale grains, a vein of gold
st = [Mat(STONE, "stone", .10, b, decal=pits) for b in (.44, .52, .60)]; dk, lea = Mat(DARK, "stone", .1, .5), Mat("1d1420 33222f 4b3340 684a55", "wrap", 0, .55, pitch=4)
au, au2 = Mat(GOLD, "calm", 0, .52), Mat(GOLD, "calm", 0, .36); ink, tooth = Mat("1a0c14 34141e", "calm", 0, .4), Mat("c9b48a efe0b8 fff8e0", "calm", 0, .6)
cr = [Mat(CRYS, "calm", 0, b, glow=("7a35dd", g)) for b, g in ((.40, .22), (.56, .32), (.72, .45))]; bed = Mat("2a0d5c 3f1688", "calm", 0, .5, glow=("5a1fb0", .25))

def hull(k, pts, mat, name):
    bm = bmesh.new(); [bm.verts.new(p) for p in pts]; r = bmesh.ops.convex_hull(bm, input=bm.verts[:]); bmesh.ops.delete(bm, geom=[g for g in r["geom_interior"] if isinstance(g, bmesh.types.BMVert)], context="VERTS")
    bmesh.ops.dissolve_limit(bm, angle_limit=.05, verts=bm.verts[:], edges=bm.edges[:]); return k.add(bm, mat, name, density=D)
def both(k, pts, mat, name):
    for s in (1, -1): hull(k, [(s * x, y, z) for x, y, z in pts], mat, f"{name}{s}")
def spike(k, c, r, h, mat, name, d=(0, 0, 1), sides=4, low=False):
    """a crystal: a four-sided splinter, the foot hidden in the stone"""
    d = Vector(d).normalized(); u = d.orthogonal().normalized(); v = d.cross(u); c = Vector(c); a0 = noise(np.array([c]), 1, 4)[0] * 2
    ring = lambda q, y: [tuple(c + d * y + (u * math.cos(a0 + math.tau * i / sides) + v * math.sin(a0 + math.tau * i / sides)) * q) for i in range(sides)]; k.loft([ring(r * 1.1, 0), ring(.05, h)] if low else [ring(r * .8, 0), ring(r, h * .55), ring(.05, h)], mat, name, caps=(False, False), density=D)

def hammer():
    k = Kit("granite_hammer"); L = lambda *a, **q: k.lathe(*a, density=D, **q)
    L([(-19, .8), (-17, 2.6), (-14.6, 3.5), (-12.6, 3.1), (-12, 2.4)], au, "pommel", 6); L([(-12.4, 2.2), (31, 2.2)], lea, "haft", 6, caps=(False, False))
    for y in (-10.6, 9.6, 26.6): L([(-1, 2.9), (1, 2.9)], au if y < 20 else au2, f"ring{y}", 6, (0, y, 0))
    L([(27, 2.6), (28.6, 4.4), (33, 4.8)], au, "collar", 6); Y = 41                                            # middle of the head
    k.box((0, Y, 0), (19, 15, 13), st[1], "core", bevel=1.4, density=D)
    for s in (-1, 1):                                                                                          # two striking blocks, a gold band behind each, gold corners
        k.box((s * 13.6, Y, 0), (8.6, 18.4, 16.4), st[2 if s < 0 else 0], f"face{s}", bevel=1.7, density=D); k.box((s * 18.3, Y, 0), (1.6, 13, 11), st[1], f"strike{s}", bevel=.7, density=D); k.box((s * 8.4, Y, 0), (2.4, 19.4, 17.4), au, f"band{s}", density=D); [k.box((s * 19.2, Y - .6, q * 2.3), (1, 1.8, 6.4), au, f"sign{s}{q}", (q * 38, 0, 0), density=D) for q in (-1, 1)]
        for z in (-1, 1): k.box((s * 8.4, Y + 9.4 * 1, z * 8.4), (3.2, 3.2, 3.2), au, f"corner{s}{z}", density=D); k.box((s * 8.4, Y - 9.4, z * 8.4), (3.2, 3.2, 3.2), au2, f"cornerlow{s}{z}", density=D)
    for z in (-1, 1):                                                                                          # the crack full of crystal and the gold mountain sign on both cheeks
        k.box((0, Y + 2.0, z * 6.1), (11.5, 8.4, 1.6), bed, f"bed{z}", density=D)
        for i, (x, y, r, h) in enumerate(((-4.2, 3.6, 1.7, 3.0), (-1.4, 1.6, 2.1, 4.2), (1.8, 4.0, 1.9, 3.6), (4.3, 1.4, 1.6, 2.8))): spike(k, (x, Y + y, z * 6.2), r, h, cr[i % 3], f"c{i}{z}", (x * .06, .1, z))
        for s in (-1, 1): k.box((s * 2.9, Y - 4.1, z * 7.0), (7.6, 1.8, 1.4), au, f"chevron{s}{z}", (0, 0, -s * 38), density=D)
    for i, (x, z, r, h) in enumerate(((-3.6, 1, 2.0, 6.0), (.4, -1.4, 2.6, 9.0), (3.8, 1.6, 1.9, 5.2))): spike(k, (x, Y + 6.8, z), r, h, cr[2 - i % 3], f"top{i}", (x * .07, 1, z * .08))
    k.move(0, 0, Matrix.Rotation(math.radians(-LEAN), 4, "X")); return k, 0

def shield():
    k = Kit("lion_shield"); pol = lambda r, a, z=0: (r * math.cos(math.radians(a)), r * math.sin(math.radians(a)), z)
    k.prism([pol(21, a + 11.25)[:2] for a in np.arange(0, 360, 22.5)], -1.6, 1.0, dk, "plate", density=D)
    for i in range(12):                                                                                       # rim: twelve hewn blocks
        a = 30 * i; w = 14.0; h = (0, .8, .3)[i % 3]; q = [pol(17.4, a - w), pol(23.2, a - w), pol(23.2, a + w), pol(17.4, a + w)]
        k.prism([p[:2] for p in q], .7 + h / 2, 3.2 + h / 2, st[(i * 2) % 3], f"rim{i}", bevel=.9, density=D)
    for i, a in enumerate((45, 135, 225, 315)):                                                                # four gold clamps like small roofs, as on the card
        hull(k, [pol(24.4, a - 7, 4.2), pol(24.4, a + 7, 4.2), pol(24.4, a - 7, -2.2), pol(24.4, a + 7, -2.2), pol(20.6, a - 8, 4.4), pol(20.6, a + 8, 4.4), pol(23.4, a, 5.8), pol(15.8, a, 4.6), pol(21, a - 8, 2), pol(21, a + 8, 2)], au, f"clamp{i}")
    k.prism([pol(17.6, a)[:2] for a in np.arange(0, 360, 30)], -.2, .6, bed, "bed", density=D)
    for i in range(18): a = 20 * i + 6 * (i % 2); spike(k, pol(15.6 - 1.1 * (i % 2), a, .2), 1.9 + .3 * (i % 3), 3.2 + 1.5 * (i % 3 == 1), cr[i % 3], f"geode{i}", (*pol(.25, a)[:2], 1), low=True)
    for i in range(8): a = 45 * i + 22.5; k.prism([pol(r, a + s * 20)[:2] for r, s in ((9, -1), (13.2, -1), (13.2, 1), (9, 1))], 1.0, 2.0 + .4 * (i % 2), st[(i + 1) % 3], f"inner{i}", bevel=.7, density=D)
    # ---- the lion: two rows of pointed mane locks round a low-poly head that roars
    def mane(a, r0, r1, w, z, mat, tag):
        c, s = Vector(pol(1, a)), Vector(pol(1, a + 90)); up = Vector((0, 0, 1)); b, t = c * r0, c * r1
        hull(k, [b - s * w * .55 + up * z, b + s * w * .55 + up * z, b + up * (z + 2.2), c * (r0 + (r1 - r0) * .45) - s * w + up * z, c * (r0 + (r1 - r0) * .45) + s * w + up * z, c * (r0 + (r1 - r0) * .4) + up * (z + 2.6), t + up * (z + .5)], mat, tag)
    for i in range(13): a = -90 + 360 / 13 * i; f = abs((a + 90 + 180) % 360 - 180) / 180; mane(a, 6, 17.0 - 4.0 * f + (2.4 if i == 0 else 1.2 * (i % 2)), 3.1, 2.6, au2, f"mane{i}")
    for i in range(11): a = 90 + 360 / 11 * (i + .5); mane(a, 4.5, 11.4 + .8 * (i % 2) - 1.6 * math.sin(math.radians(a)), 3.0, 4.8, Mat(GOLD, "calm", 0, .44), f"tuft{i}")
    hull(k, [(x, y, z) for x, y, z in ((-5.2, 5.6, 5), (5.2, 5.6, 5), (-6, 0, 5), (6, 0, 5), (-4.6, -3, 5), (4.6, -3, 5), (-3.4, 6.4, 8.6), (3.4, 6.4, 8.6), (-4.8, 1, 8.8), (4.8, 1, 8.8), (-3.8, -2.4, 9), (3.8, -2.4, 9))], Mat(GOLD, "calm", 0, .58), "skull")
    hull(k, [(-1.3, 6.2, 8.6), (1.3, 6.2, 8.6), (-1.5, 2.6, 10.6), (1.5, 2.6, 10.6), (-1.9, -1.2, 13), (1.9, -1.2, 13), (-1.9, -1.2, 8), (1.9, -1.2, 8)], Mat(GOLD, "calm", 0, .62), "bridge")
    hull(k, [(-1.9, -.6, 13.1), (1.9, -.6, 13.1), (-1.1, -2.2, 13.6), (1.1, -2.2, 13.6), (-1.6, -.8, 11), (1.6, -.8, 11), (0, -2.6, 12)], ink, "nose")
    both(k, [(.6, 4.0, 9.6), (4.9, 5.6, 8.6), (5.2, 4.4, 8.8), (.9, 2.6, 10.8), (3.2, 4.4, 10.4), (4.4, 3.2, 9)], au, "brow"); both(k, [(1.5, 2.6, 9.6), (3.9, 3.6, 9.2), (3.7, 2.2, 9.4), (1.7, 1.8, 9.8), (2.7, 2.7, 9.9)], Mat("a45cff e2c4ff fff4ff", "calm", 0, .8, glow=("b070ff", .7)), "eye")
    both(k, [(.2, -1.4, 12.6), (3.4, -.8, 10.6), (4.0, -3.2, 10.2), (.2, -3.4, 12.4), (2.4, -3.8, 11.4), (3.6, -1.6, 8), (3.8, -3.4, 8), (.2, -1.4, 8), (.2, -3.4, 8)], Mat(GOLD, "calm", 0, .58), "muzzle")
    k.box((0, -5.2, 7.8), (6.4, 5, 2.4), ink, "mouth", density=D); both(k, [(1.6, -3.0, 11.6), (2.9, -3.0, 11.2), (2.2, -3.0, 10.2), (2.2, -6.6, 11.5)], tooth, "fang"); both(k, [(1.4, -7.4, 10.8), (2.5, -7.4, 10.4), (2.0, -7.4, 9.6), (2.0, -5.0, 10.6)], tooth, "low fang")
    hull(k, [(-3.6, -6.8, 7), (3.6, -6.8, 7), (-2.8, -7.0, 10.8), (2.8, -7.0, 10.8), (-2.2, -9.2, 10.2), (2.2, -9.2, 10.2), (-2.4, -9.6, 7), (2.4, -9.6, 7), (0, -13.4, 7.4)], au, "jaw"); both(k, [(3.4, 5.8, 6), (6.6, 6.2, 5.6), (6.4, 9.2, 5.8), (4.0, 7.8, 6), (5.2, 6.6, 7.8)], au, "ear")
    # ---- the back: a leather grip bar on two gold-shod posts that sits inside the fist, a strap for the forearm
    k.box((0, 0, -BAR), (15, 2.6, 2.6), lea, "grip bar", density=D)
    for s in (-1, 1): k.box((s * 7.6, 0, -BAR / 2 - .6), (2, 2.8, BAR - 1), dk, f"post{s}", density=D); k.box((s * 7.6, 0, -3.0), (4.6, 5.4, 1), au2, f"plate{s}", density=D); k.box((s * 8.8, 0, -BAR), (1.2, 3.6, 3.6), au, f"cap{s}", density=D)
    for y in (-13, 13): k.box((0, y, -3.0), (22, 2.4, .8), lea, f"batten{y}", density=D)
    return k, 0

if __name__ == "__main__":
    total = 0
    for fn in (hammer, shield):
        k, grip = fn(); bpy.ops.wm.read_factory_settings(use_empty=True)
        for p in k.parts: me = bpy.data.meshes.new(p["name"]); p["bm"].to_mesh(me); bpy.context.scene.collection.objects.link(bpy.data.objects.new(p["name"], me))
        bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, k.id + ".blend"))
        total += k.build(HERE, (.5, .5, 45 if fn is hammer else 90, 1 / 40), grip, ("FFFFFF", .06, .6, 1.0))["quads"]
    print("both hands:", total, "quads"); assert total <= 1500
