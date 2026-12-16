"""Dawnbreaker Knight v3 weapon (ART-1): SUNBRAND "Dawn-Edge" - greatsword with a glowing fullered blade, a winged sunburst crossguard with a gem, wrapped grip and sun-disc pommel, planted point-down with light rays. bpy + Cycles + GLB.
    python3 -B tools/blender/gacha_dawnbreaker_art1.py"""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gacha_art1_lib import *
sc = scene(bg=(120, 70, 60), rim=(1.0, .7, .4), size=(800, 1100), samples=64)
sc.world.node_tree.nodes["Background"].inputs["Strength"].default_value = 1.2
steel = M("steel", (250, 246, 230), .8, .12, bump="brushed", bscale=1.5, bstr=.05)
edge = M("edge", (255, 250, 220), 0, .1, emit=(255, 225, 140), strength=3.5, bevel=0)
gold = M("gold", (240, 196, 84), 1, .2)
gold_d = M("gold_d", (200, 150, 60), .6, .4, bump="hammer", bscale=4, bstr=.2)
grip = M("grip", (100, 62, 40), 0, .6, bump="leather", bscale=4, bstr=.5)
gem = M("gem", (255, 190, 80), 0, .1, emit=(255, 160, 40), strength=7, bevel=0)
glow = M("glow", (255, 240, 190), 0, .2, emit=(255, 230, 150), strength=9, bevel=0)
# z up; the tip at z=0, planted. blade z 0..4.4, guard 4.4..4.8, grip 4.8..5.8, pommel 5.8..6.3
bl_outline = [(0, 0), (.28, .5), (.36, 1.2), (.34, 3.2), (.36, 4.4), (-.36, 4.4), (-.34, 3.2), (-.36, 1.2), (-.28, .5)]
poly("blade", [(x, z) for x, z in bl_outline], .12, steel, bevel=.02)
poly("fuller", [(x * .35, z * .92 + .25) for x, z in bl_outline[1:8]], .14, edge, bevel=0)
for s in (1, -1): poly("edge%d" % s, [(0, 0), (.3 * s, .5), (.37 * s, 1.2), (.35 * s, 4.4), (.31 * s, 4.4), (.33 * s, 1.2), (.26 * s, .5)], .13, gold, bevel=0)
# crossguard: central sun disc + swept wings with feather tips
cyl("sundisc", (0, 0, 4.6), .5, .2, gold, rot=(90, 0, 0), sides=32, bevel=.02)
for k in range(12): cyl("ray%d" % k, (math.sin(math.radians(k * 30)) * .62, 0, 4.6 + math.cos(math.radians(k * 30)) * .62), .06, .34, gold, rot=(0, k * 30, 0), sides=6, bevel=0, r2=0).rotation_euler = (math.radians(90), 0, 0) if False else (0, math.radians(k * 30), 0)
sphere("gem", (0, -.12, 4.6), .2, gem)
for s in (1, -1):
    for j, (dx, dz, L, a) in enumerate([(.5, 0, 1.2, 0), (.5, .02, 1.5, 14), (.5, .06, 1.7, 28), (.5, .1, 1.5, 42)]):
        pts = [(s * dx, 0), (s * (dx + L), .28 * (j + 1) * .5), (s * (dx + L * .94), .05), (s * dx, -.12)]
        poly("wing%d_%d" % (s, j), [(p[0], p[1] + 4.6 + dz) for p in pts], .08, gold if j % 2 == 0 else gold_d, bevel=.01)
    sphere("guardball%d" % s, (s * 2.35, 0, 4.9), .12, gem)
cyl("grip", (0, 0, 5.3), .13, 1.0, grip, rot=(0, 0, 0), sides=12, bevel=.01)
for z in (4.95, 5.15, 5.35, 5.55, 5.75): cyl("wrap%d" % int(z * 100), (0, 0, z), .145, .05, gold_d, sides=12, bevel=0)
sphere("pommel", (0, 0, 6.05), .3, gold); cyl("pommeldisc", (0, 0, 6.05), .38, .08, gold_d, rot=(90, 0, 0), sides=24, bevel=0)
sphere("pommelgem", (0, -.2, 6.05), .1, gem)
# light rays behind the blade
for k, (a, L) in enumerate([(-24, 4.6), (-12, 5.4), (0, 6.2), (12, 5.4), (24, 4.6)]):
    cyl("beam%d" % k, (math.sin(math.radians(a)) * L / 2 * .9, .4, 3.4 + math.cos(math.radians(a)) * L / 2 * .9), .04, L, glow, rot=(0, a, 0), sides=6, bevel=0, r2=.0)
for i in range(26):
    sphere("mote%d" % i, (math.sin(i * 2.3) * 1.8, math.cos(i * 1.7) * .6, 1 + (i * 0.23) % 5.8), .025 + .02 * (i % 3), glow, seg=8)
ground(M("floor", (80, 50, 44), 0, .6), 30, -.02)
bpy.ops.object.light_add(type='POINT', location=(0, -1.2, 4.6)); l = bpy.context.active_object; l.data.energy = 300; l.data.color = (1, .85, .55)
camera((0, -11.5, 3.4), (0, 0, 3.2), 50)
render("dawnbreaker")
