"""Stonehide's club and shield. PREVIEW ONLY.   <python with bpy> build_weapons.py   -> ../model/  (.txt + .png + _glow.png, the mod's mesh format, and .blend)
Geometry: scripted in Blender's Python module with the weapon lane's kit (../../weapons/gear_lower_ranks/source/kit.py). Pixels: painted by that kit, not by hand.
  club    the stone-knob club of the card: a hewn boulder strapped to a wooden haft with leather, one hot crack, the clay band of his other rock.
  shield  the weapon lane's Monolith Shield (every part of it is kept) with a new BACK: a grip bar on two iron posts that sits inside the fist, a strap round the forearm and a pad between forearm and slab.
One texel = one model unit, as on the body: density = model units per mesh unit. Both use his rock ramp (build_look.py "r") and clay band."""
import math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "..", "weapons", "gear_lower_ranks", "source"))
import bpy, bmesh, numpy as np
from PIL import Image
from kit import Kit, Mat, noise
BRASS = "2f1c0f 573819 82572a a8763a c99a52 e6c37e"
OUT = os.path.join(HERE, "..", "model")
CLUB, SHIELD, BAR, GRIP, FACE = .353, .43, 15.2, 5., 25                                                          # model units per mesh unit (sheet.py mounts them at this size / 16)
ROCK, PALE, CLAY = "403937 5f5854 817971 a49b8f c9bfae", "5f5854 817971 a49b8f c9bfae", "8a4f33"
calm = lambda ramp, base, decal=None: Mat(ramp, "calm", 0, base, decal=decal)       # no speckle: a flat face, a lit edge, a dark joint
lea, au, ir = Mat("2c160e 4a2817 6b3d24 8e5a38 b27f56", "calm", 0, .5), Mat(BRASS, "calm", 0, .55), Mat("2a282f 413e48 5e5a66 837e8a b4aeb8", "calm", 0, .5)

def hull(pts):
    bm = bmesh.new(); [bm.verts.new(p) for p in pts]; r = bmesh.ops.convex_hull(bm, input=bm.verts[:]); bmesh.ops.delete(bm, geom=[g for g in r["geom_interior"] if isinstance(g, bmesh.types.BMVert)], context="VERTS")
    bmesh.ops.dissolve_limit(bm, angle_limit=.09, verts=bm.verts[:], edges=bm.edges[:]); return bm

def club():
    k = Kit("stoneknob_club")
    def marks(P, n):
        side = abs(n[1]) < .75
        yield side & (np.abs(P[:, 1] - 45.5) < 1.6), CLAY, 0                          # the clay layer
        tx, ty = np.floor(P[:, 0] * CLUB + 1e-3), np.floor(P[:, 1] * CLUB + 1e-3) - 17                          # one crack that steps sideways and stays joined
        for col, row, c in ((-1, 0, "b04a18"), (-1, 1, "ff8a32"), (0, 1, "ffb050"), (0, 2, "ff8a32"), (0, 3, "b04a18")): yield (n[2] > .4) & (tx == col) & (ty == row), c, .7
    st, plain = calm(ROCK, .56, marks), calm(ROCK, .5)
    k.lathe([(-4, 1.6), (-2.6, 2.7), (-.4, 2.5), (.4, 1.7)], plain, "pommel", 6)
    k.lathe([(0, 1.7), (22, 1.5), (42, 2.2)], Mat("45260f 663a18 875227 aa7340", "calm", 0, .5), "haft", 6, caps=(False, False))
    k.lathe([(3, 2.2), (17, 2.0)], lea, "grip", 6); k.lathe([(-.9, 2.6), (.9, 2.6)], au, "ring", 6, (0, 19, 0)); k.lathe([(34, 2.5), (37, 3.6), (41, 3.9)], lea, "socket", 6)
    def stone(c, s, seed, mat):                                                   # a hewn block: a drum with its corners knocked off, few big faces
        q = np.random.default_rng(seed); pts = []
        for j, (y, f) in enumerate(((-1, .62), (-.45, 1), (.5, .96), (1, .55))):
            for i in range(6): a = math.tau * (i + .5 * (j % 2)) / 6; w = f * q.uniform(.88, 1.08); pts.append((c[0] + s[0] * w * math.cos(a), c[1] + s[1] * y + q.uniform(-.5, .5), c[2] + s[2] * w * math.sin(a)))
        k.add(hull(pts), mat, f"stone{seed}")
    stone((0, 49, 0), (9.2, 10.5, 8.0), 5, st); stone((-7.6, 53.5, 1.2), (4.6, 5.0, 4.4), 8, plain); stone((7.4, 44.6, -.8), (4.4, 4.6, 4.6), 12, plain); stone((3.4, 59.0, -1.6), (4.6, 4.2, 4.4), 17, calm(PALE, .5))
    for z in (-1, 1): k.box((-4.4, 47.6, 7.0 * z), (2.8, 12.5, 1.8), lea, f"strap{z}", (0, 0, 14)); k.box((-3.2, 43.0, 8.0 * z), (2.4, 2.4, .9), au, f"stud{z}", (0, 0, 14))
    k.lathe([(-1.3, 9.6), (1.3, 9.6)], lea, "belt", 6, (0, 42.4, 0), (0, 0, 10), (.95, .88), caps=(False, False))
    return k, 10.5, ("FFFFFF", .06, .5, 1.0)

def shield():
    k = Kit("monolith_shield"); d = SHIELD
    def face(P, n):
        front = (P[:, 2] > 1.0) & (n[2] > .6); tx, ty = (np.floor(np.abs(P[:, i] * d) + 1e-3) for i in (0, 1)); r = tx + ty
        yield np.abs(P[:, 1] + 10.5) < 1.2, CLAY, 0                                  # clay layer under the rune
        yield front & (np.abs(P[:, 0]) > 7.2), "403937", 0                         # the shipped dark side frame
        yield front & (r <= 5), "403937", 0; yield front & (r == 4), "b04a18", .5; yield front & (r == 3), "ff8a32", .85; yield front & (r <= 2), "ffc470", .9; yield front & (r <= 1), "fff0c8", 1    # the solid lit diamond of the shipped shield, sunk in dark stone
        q = noise(P * d, 1, 43); yield (np.abs(n[2]) > .6) & (q > .62) & (P[:, 1] < -16), "5c7f38", 0; yield (np.abs(n[2]) > .6) & (q > .7) & (P[:, 1] > 15.5), "7ea84e", 0      # moss, low and high as before
    st, hw = calm(ROCK, .5, face), (calm(ROCK, .56), calm(ROCK, .44), calm(ROCK, .62))
    k.prism([(-11.5, -21), (-9.0, -23.6), (8.6, -23.2), (11.6, -20.4), (12.0, 14), (8.0, 20.2), (2.4, 22.8), (-3.2, 21.6), (-9.4, 18.2), (-12.0, 12.6)], 0, 2.0, st, "slab", 0)
    r = np.random.default_rng(9)
    edge = [((-11.6, -17), 88, 8.4), ((-11.9, -8.0), 91, 8.4), ((-12.0, 1.2), 90, 8.6), ((-11.9, 10.0), 89, 7.6), ((-9.6, 17.0), 54, 7.6), ((-3.6, 21.0), 22, 7.4), ((3.6, 21.6), -20, 7.6), ((9.6, 17.2), -50, 8.2), ((11.9, 9.4), 90, 8.4), ((12.0, .4), 91, 8.4), ((11.8, -8.6), 89, 8.2), ((11.4, -17.2), 92, 7.8)]
    for i, ((x, y), a, L) in enumerate(edge): k.box((x, y, .3), (L, 3.6 + r.uniform(-.3, .9), 6.0 + r.uniform(-.8, 1.0)), hw[i * 2 % 3], f"block{i}", (0, 0, a + r.uniform(-4, 4)), .7, .35, i)
    for y in (-14.2, 14.6):
        k.box((0, y, 2.5), (26.6, 2.6, 1.1), lea, f"strap{y}")
        for x in (-12.4, -6.2, 0, 6.2, 12.4): k.box((x, y, 3.5 if abs(x) < 12 else 4.0), (1.8, 1.8, 1.3), au, f"stud{y}{x}", (0, 0, 45))
    for i, (x, y, h) in enumerate(((-7.5, 21.4, 3.6), (7.0, 21.8, 4.2), (0.2, 24.2, 3.4))): k.lathe([(-1.6, 1.7), (.6, 1.5), (h, .15)], hw[2], f"crown{i}", 4, (x, y, 0), (0, 40 * i, (-x) * 2.2))
    # the back. (0, GRIP, -BAR) is the middle of the fist. Bar and strap lie square to the arm, the slab is turned FACE degrees towards the front; iron and a fur pad bridge the wedge between them
    c, q = math.cos(math.radians(FACE)), math.sin(math.radians(FACE)); at = lambda u, v, y: (u * c + v * q, GRIP + y, -BAR - u * q + v * c); T = (0, FACE, 0)      # u along the bar (front to back of the arm), v away from the body
    k.box(at(0, 0, 0), (17.6, 2.4, 2.4), lea, "grip bar", T)
    for u in (-8.4, 8.4): x, y, z = at(u, 0, 0); k.box((x, y, z / 2 - .4), (2.2, 2.6, -z + .8), ir, f"post{u}"); k.box((x, y, -2.4), (5.0, 6.4, 1.2), ir, f"plate{u}"); k.box((x, y + 2.2, -3.3), (1.2, 1.2, .7), au, f"nail{u}")
    for u in (-8.1, 8.1): k.box(at(u, 2.7, 9.4), (1.0, 3.4, 16.3), lea, f"arm strap{u}", T)
    for v in (-5.15, 10.6): k.box(at(0, v, 9.4), (17.2, 3.4, .6), lea, f"arm band{v}", T)
    k.box(at(-8.8, 1.0, 9.4), (.8, 4.2, 3.4), au, "arm buckle", T)
    k.box((4.6, GRIP + 9.4, -(BAR - 8.6) / 2 - 1), (10.0, 7.6, BAR - 8.6), Mat("8d7455 b39a77 d2b588 ecd9b4", "calm", 0, .5), "pad")                       # fur pad between slab and forearm
    for y in (-13.6, 13.6 + 2.6): k.box((0, y, -2.5), (22, 2.4, .9), lea, f"loop{y}")                                                              # the two flat straps of the old back
    for z, r_, s in ((3.9, 12, .42), (5.0, 9, .30)): k.card([(-r_, -r_, z), (r_, -r_, z), (r_, r_, z), (-r_, r_, z)], "radial", res=.43, col="ff5a18", core="ffb870", s=s)
    for y, w in ((-22.9, 25.4), (22.0, 13.0)):
        k.box((0, y, .3), (w, 3.0, 7.4), au, f"rail{y}")
        for x in (-w * .36, w * .36): k.box((x, y, 4.2), (1.7, 1.7, .8), ir, f"railnail{y}{x}", (0, 0, 45))
    return k, 0, ("FFFFFF", .05, .55, 1.0)

if __name__ == "__main__":
    total = 0
    for name, fn, ang, unit in (("stoneknob_club", club, 45, CLUB), ("monolith_shield", shield, 90, SHIELD)):
        k, grip, glow = fn(); sc = unit / 16; low = (grip - min(v.co.y for p in k.parts for v in p["bm"].verts if p["layer"] < 3)) * sc
        for p in k.parts: p["d"] = unit
        bpy.ops.wm.read_factory_settings(use_empty=True)
        for p in k.parts: me = bpy.data.meshes.new(p["name"]); p["bm"].to_mesh(me); bpy.context.scene.collection.objects.link(bpy.data.objects.new(p["name"], me))
        bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.abspath(os.path.join(OUT, name + ".blend")))
        total += k.build(OUT, (.5 - low * math.cos(math.radians(ang)), .5 - low * math.sin(math.radians(ang)), ang, sc), grip, glow)["quads"]
    p = os.path.join(OUT, "monolith_shield_glow.png"); g = Image.open(p).convert("RGBA"); r, gr, b, a = g.split(); Image.merge("RGBA", (r, gr, b, a.point(lambda v: int(v * .45)))).save(p)
    print("both hands:", total, "quads"); assert total <= 2000
