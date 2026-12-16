"""Cinder Sage v3 weapon (ART-1): EMBERWAKE STAFF - gnarled black staff, crown of six hooked prongs round a living ember orb, burning pages orbiting. bpy + Cycles, GLB export.
    python3 -B tools/blender/gacha_cinder_sage_art1.py -> docs/owner/art/npc_designs/cinder_sage/prop_blender.png"""
import math, os, sys, random
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gacha_art1_lib import *
R = random.Random(3)
sc = scene(bg=(10, 8, 12), rim=(1.0, .45, .2), size=(760, 1000), samples=56)
wood = M("blackwood", (30, 24, 28), 0, .55, bump="grain", bscale=1.4, bstr=.9)
crack = M("crack", (255, 120, 40), 0, .4, emit=(255, 110, 30), strength=6, bevel=0)
gold = M("gold", (214, 168, 80), 1, .3)
fire = M("fire", (255, 190, 80), 0, .3, emit=(255, 170, 50), strength=14, bevel=0)
fire2 = M("fire2", (255, 90, 30), 0, .3, emit=(255, 80, 20), strength=7, bevel=0)
paper = M("paper", (226, 204, 160), 0, .8, bump="leather", bscale=3, bstr=.15)
red = M("red", (140, 30, 30), 0, .6, bump="leather", bscale=2, bstr=.3)
# shaft: S-curved, with knots and glowing cracks
pts = [(0, 0, 0), (0.12, 0.05, 1.3), (-0.14, -0.06, 2.7), (0.1, 0.07, 4.1), (-0.05, 0, 5.3)]
curve("shaft", pts, .11, wood, taper=False)
for z, r in [(0.9, .17), (2.2, .2), (3.5, .18), (4.5, .16)]: sphere("knot%d" % int(z * 10), (0.0, 0, z), r, wood, squash=(1.1, 1.1, .8))
def sx(z):
    for (x0, y0, z0), (x1, y1, z1) in zip(pts, pts[1:]):
        if z0 <= z <= z1: t = (z - z0) / (z1 - z0); return x0 + (x1 - x0) * t, y0 + (y1 - y0) * t
    return 0, 0
for i, z in enumerate((0.55, 1.15, 1.9, 2.5, 3.2, 3.8, 4.35)):
    x, y = sx(z); torus("crack%d" % i, (x, y, z), .13, .022, crack, rot=(8 * (i % 3 - 1), 6, 0))
for i, (z, a) in enumerate([(1.4, 40), (3.0, -140)]):
    ar = math.radians(a); curve("twig%d" % i, [(0, 0, z), (.25 * math.cos(ar), .25 * math.sin(ar), z + .15), (.5 * math.cos(ar), .5 * math.sin(ar), z + .5)], .035, wood, taper=False)
cyl("grip", (0, 0, 1.25), .15, .7, red, sides=12, bevel=.01)
torus("gripring", (0, 0, 1.62), .15, .03, gold)
# crown: 6 hooked prongs round the orb + a gold ring
for k in range(6):
    a = math.radians(k * 60 + 10); cx, cy = math.cos(a), math.sin(a)
    curve("prong%d" % k, [(0, 0, 5.1), (.28 * cx, .28 * cy, 5.35), (.62 * cx, .62 * cy, 5.95), (.42 * cx, .42 * cy, 6.6)], .055, wood, taper=True)
    cyl("flame%d" % k, (.42 * cx, .42 * cy, 6.8), .07, .32, fire2, sides=6, bevel=0, r2=.0)
torus("crownring", (0, 0, 5.2), .3, .05, gold)
sphere("orb_core", (0, 0, 5.85), .3, M("core", (255, 230, 150), 0, .2, emit=(255, 200, 90), strength=40, bevel=0), seg=32); sphere("orb_shell", (0, 0, 5.85), .44, M("shell", (255, 120, 40), 0, .1, emit=(255, 80, 10), strength=5, bevel=0), seg=24)
bpy.ops.object.light_add(type='POINT', location=(0, -.4, 5.85)); lt = bpy.context.active_object; lt.data.energy = 900; lt.data.color = (1, .55, .2)
# orbiting burning pages and embers
for i in range(5):
    a = math.radians(i * 72 + 20); r = 1.0 + .15 * (i % 2); z = 4.4 + .45 * i
    pg = box("page%d" % i, (r * math.cos(a), r * math.sin(a), z), (.42, .02, .55), paper, rot=(20 * (i % 3), 10, math.degrees(a) + 90), bevel=0)
    box("pageburn%d" % i, (r * math.cos(a), r * math.sin(a), z + .27), (.42, .03, .12), fire2, rot=(20 * (i % 3), 10, math.degrees(a) + 90), bevel=0)
for i in range(22):
    a = R.random() * 6.28; r = .3 + R.random() * 1.4; sphere("mote%d" % i, (r * math.cos(a), r * math.sin(a), 3.5 + R.random() * 4), .03 + R.random() * .04, fire, seg=8)
ground(M("floor", (22, 18, 22), 0, .5), 30, -.02)
camera((0.3, -13.5, 3.7), (0, 0, 3.5), 50)
render("cinder_sage")
