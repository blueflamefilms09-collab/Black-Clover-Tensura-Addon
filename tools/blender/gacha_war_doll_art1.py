"""War-Doll Seraph v3 weapon (ART-1): SERAPH GLAIVE "Halo's Edge" - pearl-white shaft with gold bands and a navy grip, winged guard, a big swept crescent glaive blade with gold filigree inlay and a blue gem, navy ribbon, a floating halo ring. bpy + Cycles + GLB.
    python3 -B tools/blender/gacha_war_doll_art1.py"""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gacha_art1_lib import *
sc = scene(bg=(40, 44, 84), rim=(1.0, .85, .5), size=(1200, 700), samples=64)
pearl = M("pearl", (246, 246, 252), .2, .22, bump="brushed", bscale=2, bstr=.1)
gold = M("gold", (236, 190, 84), 1, .22)
navy = M("navy", (48, 54, 140), 0, .45, bump="leather", bscale=4, bstr=.15)
steel = M("steel", (246, 248, 255), .55, .3)
gem = M("gem", (110, 170, 255), 0, .1, emit=(90, 150, 255), strength=5, bevel=0)
glow = M("glow", (255, 232, 160), 0, .2, emit=(255, 220, 120), strength=6, bevel=0)
# along +x, grip at origin
def X(name, c, r, h, mat, **k): return cyl(name, (c, 0, 0), r, h, mat, rot=(0, 90, 0), **k)
X("shaft", 2.2, .07, 7.2, pearl)
X("grip", 0, .1, 1.5, navy, sides=14)
for i in range(8): X("wrap%d" % i, -.65 + i * .18, .105, .05, gold, sides=14, bevel=0)
for x in (-1.2, 1.3, 3.0, 4.6): X("band%d" % int(x * 10), x, .1, .12, gold, sides=16)
X("butt", -1.65, .09, .3, gold, sides=12, r2=.04); cyl("buttspike", (-1.95, 0, 0), .05, .5, gold, rot=(0, 90, 0), sides=8, r2=0)
X("collar", 5.9, .15, .45, gold, sides=14, r2=.11)
# crescent glaive blade in the XZ plane (poly): sweeps up from the collar, a long curved edge to a tip, inner hollow
outline = [(5.9, -.12), (6.5, -.7), (7.3, -1.25), (8.4, -1.55), (9.6, -1.35), (10.6, -.7), (10.9, -.2), (10.0, -.55), (9.0, -.62), (7.9, -.4), (6.6, -.15), (6.2, .14), (6.7, .5), (7.8, .62), (9.0, .46), (10.2, .12), (10.9, -.2)]
poly("blade", outline[:-1], .06, steel, bevel=.012)
inlay = [(6.5, -.12), (7.3, -.55), (8.4, -.82), (9.5, -.75), (10.1, -.4), (9.2, -.4), (8.3, -.46), (7.4, -.28)]
poly("inlay", inlay, .075, gold, bevel=.005)
for s in (1, -1):
    poly("wing%d" % s, [(5.6, .1 * s), (5.2, .6 * s), (5.0, 1.1 * s), (5.7, .9 * s), (6.2, .4 * s)], .04, pearl, bevel=.01)
    poly("wingtrim%d" % s, [(5.55, .12 * s), (5.2, .62 * s), (5.0, 1.12 * s), (5.1, .95 * s), (5.4, .5 * s)], .05, gold, bevel=.005)
sphere("gem", (6.15, 0, 0), .13, gem)
curve("ribbon", [(1.0, .08, 0), (.7, .3, -.4), (.2, .1, -1.0), (-.4, .35, -1.5)], .03, navy, taper=True)
torus("halo", (7.2, 0, .4), 1.0, .03, glow, rot=(70, 0, 0))
for i in range(5):
    a = math.radians(i * 72); sphere("star%d" % i, (7.2 + math.cos(a) * .9, math.sin(a) * .3, .4 + math.sin(a) * .85), .05, glow, seg=8)
ground(M("floor", (30, 34, 70), 0, .5), 40, -2.6)
camera((4.6, -17.5, 1.5), (4.6, 0, -.2), 46)
render("war_doll")
