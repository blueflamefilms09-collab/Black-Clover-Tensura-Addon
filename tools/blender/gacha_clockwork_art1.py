"""Clockwork Golem v3 clock shield (ART-1): the cube clock face run through Blender: octagonal gold frame with brass rim cogs, cream dial with 12 raised hour blocks, minute ticks, filigree hour/minute hands on a jewelled hub, a domed glass cover, back grip and straps. bpy + Cycles + GLB.
    python3 -B tools/blender/gacha_clockwork_art1.py"""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gacha_art1_lib import *
sc = scene(bg=(36, 30, 48), rim=(1.0, .7, .35), size=(1000, 1000), samples=64)
gold = M("gold", (226, 182, 82), 1, .25, bump="brushed", bscale=2, bstr=.08)
brass = M("brass", (176, 128, 52), 1, .35, bump="hammer", bscale=4, bstr=.2)
dark = M("dark", (52, 34, 24), .4, .5)
cream = M("cream", (232, 222, 190), 0, .55, bump="leather", bscale=5, bstr=.08)
amber = M("amber", (255, 170, 60), 0, .2, emit=(255, 150, 40), strength=6, bevel=0)
glass = bpy.data.materials.new("glass"); glass.use_nodes = True; b = glass.node_tree.nodes["Principled BSDF"]; b.inputs["Roughness"].default_value = .02
for k in ("Transmission Weight", "Transmission"):
    if k in b.inputs: b.inputs[k].default_value = 1.0
# clock lies in the XZ plane facing -y (toward the camera)
R = 2.4
cyl("dial", (0, 0, 0), R * .95, .12, cream, rot=(90, 0, 0), sides=64, bevel=.01)
torus("rim_in", (0, -.02, 0), R * .95, .07, gold, rot=(90, 0, 0)); torus("rim_out", (0, 0, 0), R * 1.04, .13, gold, rot=(90, 0, 0))
# octagonal outer frame
import bmesh
for k in range(8):
    a = math.radians(k * 45 + 22.5); box("frame%d" % k, (math.sin(a) * R * 1.12, 0, math.cos(a) * R * 1.12), (.95, .3, .28), gold, rot=(0, math.degrees(a), 0), bevel=.03)
for k in range(12):
    a = math.radians(k * 30); x, z = math.sin(a) * R * .78, math.cos(a) * R * .78
    box("hour%d" % k, (x, -.1, z), (.1 if k % 3 else .16, .08, .34 if k % 3 == 0 else .22), dark, rot=(0, math.degrees(a), 0), bevel=.01, seg=1)
for k in range(60):
    if k % 5 == 0: continue
    a = math.radians(k * 6); box("tick%d" % k, (math.sin(a) * R * .88, -.08, math.cos(a) * R * .88), (.025, .04, .1), dark, rot=(0, math.degrees(a), 0), bevel=0)
# rim cogs
def cog(name, c, r, teeth, mat, th=.14):
    cyl(name + "_b", c, r, th, mat, rot=(90, 0, 0), sides=teeth * 2, bevel=.01)
    for t in range(teeth):
        a = math.radians(t * 360 / teeth); box("%s_t%d" % (name, t), (c[0] + math.sin(a) * r, c[1], c[2] + math.cos(a) * r), (r * .3, th, r * .38), mat, rot=(0, math.degrees(a), 0), bevel=.01, seg=1)
    cyl(name + "_h", (c[0], c[1] - .02, c[2]), r * .35, th + .06, dark, rot=(90, 0, 0), sides=12, bevel=0)
for k in range(4):
    a = math.radians(45 + 90 * k); cog("cog%d" % k, (math.sin(a) * R * 1.12, -.2, math.cos(a) * R * 1.12), .36, 10, brass)
cog("innercog", (0, -.12, -R * .42), .5, 12, brass, .1)
# hands: hour (short, spade) and minute (long, slender) with filigree
def hand(name, ang, L, W, mat, y):
    a = math.radians(ang)
    pts = [(0, -.12 * W), (W, 0), (W * .5, L * .5), (0, L), (-W * .5, L * .5), (-W, 0), (0, .12 * W)]
    o = poly(name, [(p[0], p[1]) for p in pts], .05, mat, bevel=.008, c=(0, y, 0)); o.rotation_euler = (0, math.radians(ang), 0)
    return o
hh = hand("hourhand", 30, 1.25, .22, gold, -.17); hm = hand("minhand", -62, 1.85, .14, brass, -.22)
sphere("hub", (0, -.3, 0), .22, gold); sphere("hubgem", (0, -.42, 0), .1, amber)
# glass dome + back + grip
sphere("domeglass", (0, -.1, 0), R * 1.02, glass, squash=(1, .12, 1), seg=48)
cyl("backplate", (0, .28, 0), R * 1.08, .2, brass, rot=(90, 0, 0), sides=8, bevel=.03)
box("gripbar", (0, .5, 0), (.28, .22, 1.9), dark, bevel=.03)
for z in (-.9, .9): box("strap%d" % (z > 0), (0, .5, z), (2.0, .16, .28), dark, bevel=.02)
ground(M("floor", (28, 22, 34), 0, .4), 30, -3.4)
camera((.8, -8.8, .9), (0, 0, 0), 55)
render("clockwork")
