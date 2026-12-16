"""Gale Lancer v3 weapon (ART-1): TEMPEST SPEAR "Zephyr's Sigh" - jade shaft with gold rings and vine filigree, leaf blade with swept gold wing-fins, feather tassel, spiralling wind ribbons. bpy + Cycles + GLB.
    python3 -B tools/blender/gacha_gale_lancer_art1.py"""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gacha_art1_lib import *
sc = scene(bg=(70, 100, 140), rim=(.7, 1.0, .8), size=(1100, 700), samples=56)
sc.world.node_tree.nodes["Background"].inputs["Strength"].default_value = 1.1
jade = M("jade", (60, 140, 100), .1, .25, bump="brushed", bscale=2, bstr=.15)
jade_d = M("jade_d", (34, 90, 70), .1, .3)
blade = M("blade", (170, 230, 190), .5, .12)
gold = M("gold", (226, 184, 84), 1, .25)
white = M("white", (246, 246, 240), 0, .5, bump="leather", bscale=4, bstr=.1)
wind = M("wind", (150, 255, 190), 0, .2, emit=(120, 255, 170), strength=2, bevel=0)
L = 7.0                                                      # spear along +x (length 7), grip at the origin
def X(name, c, r, h, mat, **k): return cyl(name, (c, 0, 0), r, h, mat, rot=(0, 90, 0), **k)
X("shaft", 1.0, .075, 6.0, jade)
X("grip", 0.0, .095, 1.2, white, sides=14)
for i in range(7): X("wrap%d" % i, -.55 + i * .17, .1, .06, gold, sides=14, bevel=0)
for x in (-1.6, 1.7, 3.0): X("ring%d" % int(x * 10), x, .11, .1, gold, sides=16)
X("butt", -2.15, .1, .22, gold, sides=12, r2=.05); sphere("buttgem", (-2.32, 0, 0), .07, M("gem", (140, 255, 190), 0, .1, emit=(100, 255, 160), strength=6, bevel=0))
X("socket", 4.15, .13, .35, gold, sides=12, r2=.09)
# leaf blade: two crossed lozenge plates
leaf = [(0, 0), (.55, .22), (1.55, .3), (2.3, 0), (1.55, -.3), (.55, -.22)]
for rot in (0, 90):
    b = poly("blade%d" % rot, [(4.3 + x, z) for x, z in leaf], .045, blade, bevel=.01); b.rotation_euler = (math.radians(rot), 0, 0)
poly("blade_rib", [(4.3, 0), (6.3, 0.02), (6.6, 0), (6.3, -.02)], .09, gold, bevel=.01)
for s in (1, -1):
    poly("wing%d" % s, [(4.2, .09 * s), (4.7, .55 * s), (5.2, .62 * s), (4.9, .12 * s)], .03, gold, bevel=.008)
# vine filigree spiralling the upper shaft
import mathutils
pts = [(2.4 + t * .09, .11 * math.cos(t * .9), .11 * math.sin(t * .9)) for t in range(0, 18)]
curve("vine", pts, .014, gold, taper=False)
for k in range(5):
    t = 3 + k * 3; px, py, pz = pts[t]; poly("vleaf%d" % k, [(px, pz * 1.1), (px + .16, pz * 1.1 + .06), (px + .3, pz * 1.1), (px + .16, pz * 1.1 - .06)], .012, jade, c=(0, py * 1.2, 0), bevel=0)
# feather tassel
curve("tassel", [(1.9, .1, 0), (1.85, .18, -.25), (1.8, .26, -.8)], .03, white, taper=True)
for k in range(5):
    poly("feather%d" % k, [(1.75 + k * .02, -.95 - k * .07), (1.82, -.7 - k * .07), (1.75, -.5), (1.68, -.7 - k * .07)], .01, white, c=(0, .26 + k * .02, 0), bevel=0)
# wind ribbons (emissive helices around the blade and shaft)
for ph in (0, 2.1, 4.2):
    pts = [(1.5 + t * .12, .42 * math.cos(t * .55 + ph) * (1 + .03 * t), .42 * math.sin(t * .55 + ph) * (1 + .03 * t)) for t in range(0, 38)]
    curve("ribbon%d" % int(ph * 10), pts, .018, wind, taper=True)

camera((2.2, -12.5, 1.6), (2.2, 0, 0.1), 46)
for o in bpy.data.objects:
    if o.type == "CAMERA": o.rotation_euler = o.rotation_euler
render("gale_lancer")
