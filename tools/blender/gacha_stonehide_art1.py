"""Stonehide Brute v3 weapons (ART-1): CAIRNBREAKER (stone-knuckle maul) and the MONOLITH tower shield. Blender via bpy, Cycles render + GLB.
    python3 -B tools/blender/gacha_stonehide_art1.py   ->  docs/owner/art/npc_designs/stonehide/prop_blender.png"""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gacha_art1_lib import *
sc = scene(rim=(1.0, .55, .25), size=(1000, 760))
stone = M("stone", (168, 146, 122), 0, .85, bump="hammer", bscale=2.4, bstr=.7, bevel=.05)
stone_d = M("stone_d", (92, 76, 66), 0, .9, bump="hammer", bscale=3, bstr=.8, bevel=.05)
stone_l = M("stone_l", (214, 192, 160), 0, .8, bump="hammer", bscale=3, bstr=.6, bevel=.04)
wood = M("wood", (126, 84, 48), 0, .65, bump="grain", bscale=1.6, bstr=.35)
leather = M("leather", (96, 58, 36), 0, .6, bump="leather", bscale=2, bstr=.5)
brass = M("brass", (198, 156, 70), 1, .32)
rune = M("rune", (255, 150, 60), 0, .4, emit=(255, 130, 40), strength=9.0, bevel=0)
# ---------------- CAIRNBREAKER: a stout oak haft, leather-wrapped grip, brass collars, and a head of five lashed monolith stones around a glowing rune core
HZ = 0
cyl("haft", (0, 0, 1.6), .13, 3.4, wood, sides=10, r2=.15)
for i in range(7): cyl("wrap%d" % i, (0, 0, .5 + i * .16), .17, .1, leather, sides=12, bevel=.01)
cyl("pommel", (0, 0, -.12), .22, .22, brass, sides=10, r2=.17)
for z in (2.45, 2.62): cyl("collar%d" % int(z * 10), (0, 0, z), .28, .12, brass, sides=14)
core = rock("core", (0, 0, 3.15), .62, stone, seed=1, sub=2, k=.18, squash=(1.1, 1.1, 1.05))
for i, (a, z, r, s) in enumerate([(0, 3.15, .5, stone_l), (72, 3.35, .42, stone), (144, 3.0, .46, stone_d), (216, 3.4, .44, stone_l), (288, 3.1, .5, stone)]):
    ar = math.radians(a); rock("knob%d" % i, (.74 * math.cos(ar), .74 * math.sin(ar), z), r, s, seed=i + 2, sub=1, k=.3, squash=(1, 1, 1.15), rot=(a, 30, a))
rock("crown", (0, 0, 3.85), .36, stone_l, seed=9, sub=1, k=.3)
torus("lash", (0, 0, 2.75), .46, .06, leather)
for i in range(6):
    a = math.radians(i * 60 + 12); box("rune%d" % i, (.64 * math.cos(a), .64 * math.sin(a), 3.1), (.05, .16, .55), rune, rot=(0, 0, math.degrees(a)), bevel=.01, seg=1)
# the maul stands leaning on its pommel
for o in list(bpy.data.objects):
    if o.type == "MESH" and o.name != "Ground" and not o.name.startswith("shield"): o.rotation_euler = (0, math.radians(12), 0); o.location = (o.location.x * math.cos(math.radians(12)) + o.location.z * math.sin(math.radians(12)) - 2.4, o.location.y, o.location.z * math.cos(math.radians(12)) - o.location.x * math.sin(math.radians(12)))
# ---------------- MONOLITH: tower shield, chiselled border, sunk panel, glowing diamond rune, brass caps, leather straps
S = (1.9, 0.5, 4.2); cx, cz = 1.9, 2.15
box("shield_slab", (cx, 0, cz), S, stone, bevel=.07)
box("shield_border", (cx, -.27, cz), (S[0] - .15, .14, S[2] - .15), stone_d, bevel=.05)
box("shield_panel", (cx, -.3, cz), (S[0] - .55, .12, S[2] - .6), stone, bevel=.05)
for i, (dx, dz, w, h) in enumerate([(0, .0, .22, 1.9), (0, 0, .75, .16)]): box("shield_cross%d" % i, (cx + dx, -.38, cz + 0.2 + dz), (w, .1, h), rune, bevel=.01, seg=1)
box("shield_diamond", (cx, -.4, cz + .2), (.5, .08, .5), rune, rot=(0, 45, 0), bevel=.01, seg=1)
for z in (0.9, 3.4): box("shield_strap%d" % int(z), (cx, -.3, z), (S[0] + .12, .2, .32), leather, bevel=.03)
for sx in (-1, 1):
    for z in (0.9, 3.4): sphere("shield_rivet", (cx + sx * .78, -.42, z), .06, brass)
for sx in (-1, 1): rock("shield_chip", (cx + sx * .7, 0, cz + 2.1), .3, stone_l, seed=4 + sx, sub=1, k=.35, squash=(1, .8, .7))
box("shield_cap_t", (cx, -.26, cz + 2.12), (S[0] + .2, .28, .16), brass, bevel=.02); box("shield_cap_b", (cx, -.26, cz - 2.12), (S[0] + .2, .28, .16), brass, bevel=.02)
ground(); camera((.8, -10.5, 3.6), (.8, 0, 2.2), 45)
render("stonehide")
