"""A proposed set on the stage, front and back, weapon in hand, before it is animated: python new_look.py -- <djinn> <set dir> <weapon dir> <out dir>. Offline preview, not the game."""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import bpy
import stage as s
did, sets, weap, out = sys.argv[sys.argv.index("--") + 1:][:4]
sc = s.reset(560, 640); sc.eevee.taa_render_samples = 6; sc.eevee.use_shadows = False
img = lambda n: bpy.data.images.load(os.path.join(sets, did + n))
body, glow = s.material("b", img("_n_armor.png")), s.material("g", img("_n_armor_glow.png"), additive=True, strength=.95)
skin = s.material("skin", rgb=(.38, .2, .12)); cloth = s.material("cloth", rgb=(.075, .075, .1)); eye = s.material("eye", rgb=(.5, .7, .9))


def box(b, mat):
    (x0, y0, z0, x1, y1, z1) = b
    P = lambda *i: [((x0, x1)[i[k]], (y0, y1)[i[k + 1]], (z0, z1)[i[k + 2]], 0, 0) for k in range(0, 12, 3)]
    return s.quad_object("box", [P(0,0,0, 1,0,0, 1,1,0, 0,1,0), P(1,0,1, 0,0,1, 0,1,1, 1,1,1), P(0,0,1, 0,0,0, 0,1,0, 0,1,1), P(1,0,0, 1,0,1, 1,1,1, 1,1,0), P(0,0,1, 1,0,1, 1,0,0, 0,0,0), P(0,1,0, 1,1,0, 1,1,1, 0,1,1)], mat)


for limb, b in s.LIMBS.items(): s.put(box(b, skin if limb == "head" else cloth), s.pose(limb, 0), 1)
for x in (-3, 1): s.put(box((x, -4.4, -4.15, x + 2, -3.2, -4), eye), s.pose("head", 0), 1)


def add(piece, m):
    for o in s.load_piece("n_" + did, piece, body, glow, sets): s.put(o, m, 1, 1, .9 if o.name.split(".")[0].endswith("_2") else 1, additive=o.name.split(".")[0].endswith("_2"))


for p, (limb, *_r) in s.PLACE.items(): add(p, s.pose(limb, 0))
HOLD = s.Matrix.Translation((s.pose("armR", 0) @ s.T(-1, 10.5, -1)).translation) @ s.R("Y", 140 if did == "zepar" else 0) @ s.R("X", 4) @ s.R("Z", 180)
for o in s.load_weapon(did, 1.03, weap): s.put(o, HOLD, 1, additive=o.name.startswith("weapon_2"))
if did == "amon":
    add("backdrop", s.T(0, -5, 6)); add("cloak_a", s.T(0, .6, 3) @ s.R("X", 8)); add("cloak_b", s.T(0, .6, 3) @ s.R("X", 8) @ s.T(0, 11, 0) @ s.R("X", 6))
if did == "focalor":
    add("backdrop", s.T(0, 4, 5))
    for side in (1, -1):
        for k in range(7): add("feather", s.T(side * (3.5 + k * 1.1), 2 - k * .3, 5 + k * .5) @ s.R("Z", side * (28 + k * 17)) @ s.R("Y", side * -14) @ s.T(0, -3, 0) @ s.S(1 - .05 * abs(k - 2)))
if did == "zagan":
    add("backdrop", s.T(0, 1, 5)); add("heart", s.T(0, 25.6, 0))
    for r in range(2):
        for k in range(7): add("petal", s.T(0, 25.4 + r * .8, 0) @ s.R("Y", k * 360 / 7 + r * 26) @ s.R("X", 8 - r * 16) @ s.T(0, 0, -2) @ s.S(1 - r * .22 if r == 0 else 1.15))
if did == "zepar":
    add("backdrop", s.T(0, 3, 8)); add("tail", s.T(0, 11, 3) @ s.R("X", 38))
    for side, c in ((1, "l"), (-1, "r")):
        m = s.T(side * 1.8, 3, 6) @ s.R("Y", -side * 18) @ s.R("Z", -side * 34)
        add("wing_in_" + c, m); add("wing_out_" + c, m @ s.T(side * 11, 0, 0) @ s.R("Z", side * 22))
os.makedirs(out, exist_ok=True)
for i, yaw in enumerate((24, 180 - 28)):
    s.camera(yaw=yaw, dist=135, height=16, target_z=5)
    sc.render.filepath = os.path.join(out, f"{did}_{i}.png")
    bpy.ops.render.render(write_still=True)
