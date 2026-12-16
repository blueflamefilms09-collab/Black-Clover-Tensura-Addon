"""Void Fletcher v3 weapon (ART-1): ECLIPSE RECURVE "Nightfall's Reach" - black recurve bow with gold vine filigree and hooked gold tips, a violet light string, and its MAGIC ARROW: a void-star flare + rune ring + light streak (an ability going off, not a stick). bpy + Cycles + GLB.
    python3 -B tools/blender/gacha_void_fletcher_art1.py"""
import math, os, sys, random
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gacha_art1_lib import *
R = random.Random(11)
sc = scene(bg=(10, 6, 24), rim=(.7, .35, 1.0), size=(1200, 800), samples=64)
black = M("black", (70, 56, 100), .5, .3, bump="brushed", bscale=2, bstr=.2)
gold = M("gold", (226, 184, 96), 1, .28)
violet = M("violet", (190, 110, 255), 0, .2, emit=(170, 80, 255), strength=8, bevel=0)
white = M("white", (255, 255, 255), 0, .2, emit=(255, 240, 255), strength=30, bevel=0)
# bow lies in the XZ plane (z up), grip at the origin, limbs curve toward the archer (-x side toward +x is the string side... tips curve +x)
def limb_pts(sign):
    return [(0, 0, 0), (-.12, 0, sign * .9), (-.2, 0, sign * 1.9), (-.1, 0, sign * 2.9), (.28, 0, sign * 3.7), (.8, 0, sign * 4.25)]
for sign in (1, -1):
    pts = limb_pts(sign)
    curve("limb%d" % sign, pts, .14, black, taper=True)
    curve("vine%d" % sign, [(p[0] - .02, -.12, p[2]) for p in pts[1:]], .035, gold, taper=False)
    hook = [(.8, 0, sign * 4.25), (1.0, 0, sign * 4.5), (1.0, 0, sign * 4.8)]
    curve("hook%d" % sign, hook, .045, gold, taper=False)
    for k in range(3):
        px, _, pz = pts[1 + k * 1]; poly("leaf%d_%d" % (sign, k), [(0, 0), (.14, .06), (.3, 0), (.14, -.06)], .012, gold, c=(px - .05, -.12, pz + sign * .2), bevel=0).rotation_euler = (0, math.radians(-30 * sign), 0)
cyl("grip", (-.05, 0, 0), .15, .8, M("grip", (50, 36, 60), 0, .6, bump="leather", bscale=3, bstr=.5), rot=(0, 0, 0), sides=12, bevel=.01)
for z in (-.45, .45): cyl("gripring%d" % (z > 0), (-.05, 0, z), .17, .06, gold, sides=14, bevel=0)
box("riser", (-.08, 0, 0), (.1, .26, 1.5), gold, bevel=.02)
# string: violet light from tip to tip pulled back to the nock
nock = (1.6, 0, 0)
curve("string_u", [(1.0, 0, 4.8), (1.3, 0, 2.4), nock], .012, violet, taper=False); curve("string_l", [nock, (1.3, 0, -2.4), (1.0, 0, -4.8)], .012, violet, taper=False)
# MAGIC ARROW: void star + rune ring + streak along +x? (the archer faces -x of the bow's string side: the effect flies AWAY from the string, to -x)
SX = -4.2
def star(cx, cz, L, W, mat):
    for rot in (0, 90): poly("starp%d" % rot, [(cx - L, cz), (cx - W, cz + W), (cx, cz + L), (cx + W, cz + W), (cx + L, cz), (cx + W, cz - W), (cx, cz - L), (cx - W, cz - W)], .03, mat, bevel=0).rotation_euler = (0, 0, 0)
poly("starA", [(SX - 1.6, 0), (SX - .14, .14), (SX, 1.6), (SX + .14, .14), (SX + 1.6, 0), (SX + .14, -.14), (SX, -1.6), (SX - .14, -.14)], .04, violet, bevel=0)
sb = poly("starB", [(SX - 1.6, 0), (SX - .14, .14), (SX, 1.6), (SX + .14, .14), (SX + 1.6, 0), (SX + .14, -.14), (SX, -1.6), (SX - .14, -.14)], .04, violet, bevel=0); sb.rotation_euler = (math.radians(90), 0, 0); sb.location = (0, 0, 0)
sphere("starcore", (SX, 0, 0), .26, white, seg=24)
torus("ring_a", (SX + .9, 0, 0), 1.3, .035, violet, rot=(0, 90, 0)); torus("ring_b", (SX + 1.4, 0, 0), 1.0, .03, gold, rot=(0, 90, 0)); torus("ring_c", (SX + 1.9, 0, 0), .7, .03, violet, rot=(0, 90, 0))
for k in range(12):
    a = math.radians(k * 30); poly("rune%d" % k, [(0, 0), (.1, .16), (.2, 0), (.1, -.1)], .01, gold, c=(SX + .9, 1.3 * math.sin(a), 1.3 * math.cos(a)), bevel=0).rotation_euler = (a, math.radians(90), 0)
cu = curve("streak", [(1.6, 0, 0), (0, 0, 0), (-2.4, 0, 0), (SX, 0, 0)], .1, violet, taper=True)
curve("streak2", [(1.6, .06, .1), (-1, .06, .08), (-3, 0, .02)], .035, white, taper=True)
for i in range(30):
    sphere("mote%d" % i, (SX + R.uniform(-1.5, 4.5), R.uniform(-1.2, 1.2), R.uniform(-2.2, 2.2)), R.uniform(.015, .045), violet if i % 3 else white, seg=8)
bpy.ops.object.light_add(type='POINT', location=(SX + .2, -.6, 0)); l = bpy.context.active_object; l.data.energy = 500; l.data.color = (.7, .4, 1)
ground(M("floor", (12, 8, 24), 0, .4), 40, -8.4)
camera((-.4, -17.5, .2), (-.9, 0, 0), 40)
for o in bpy.data.objects:
    if o.type == "MESH" and o.name != "Ground": pass
render("void_fletcher")
