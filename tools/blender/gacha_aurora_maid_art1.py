"""Aurora Maid v3 props (ART-1): the LANTERN ("Aurora Lamp", brass hex lantern with glass panes, candle flame and drifting ribbon light) and the POTION BOTTLE (round glass flask with aurora liquid, cork, label, gold collar) on a silver tray. bpy + Cycles + GLB.
    python3 -B tools/blender/gacha_aurora_maid_art1.py -> docs/owner/art/npc_designs/aurora_maid/prop_blender.png"""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gacha_art1_lib import *
sc = scene(bg=(8, 14, 30), rim=(.5, 1.0, .9), size=(1100, 800), samples=64)
def glass(name, col, rough=.03, alpha_tint=1.0, emit=None, es=0.0):
    m = bpy.data.materials.new(name); m.use_nodes = True; b = m.node_tree.nodes["Principled BSDF"]
    b.inputs["Base Color"].default_value = (col[0] / 255, col[1] / 255, col[2] / 255, 1); b.inputs["Roughness"].default_value = rough
    for k in ("Transmission Weight", "Transmission"):
        if k in b.inputs: b.inputs[k].default_value = 1.0
    if "IOR" in b.inputs: b.inputs["IOR"].default_value = 1.45
    if emit: b.inputs["Emission Color"].default_value = (emit[0] / 255, emit[1] / 255, emit[2] / 255, 1); b.inputs["Emission Strength"].default_value = es
    return m
brass = M("brass", (214, 176, 96), 1, .3, bump="brushed", bscale=2, bstr=.1)
silver = M("silver", (200, 208, 220), 1, .22)
cork = M("cork", (150, 106, 66), 0, .8, bump="leather", bscale=5, bstr=.5)
paper = M("label", (240, 232, 214), 0, .7)
flame = M("flame", (255, 220, 140), 0, .2, emit=(255, 190, 80), strength=30, bevel=0)
aur1 = M("aur1", (120, 255, 230), 0, .2, emit=(100, 255, 220), strength=4, bevel=0)
aur2 = M("aur2", (255, 150, 230), 0, .2, emit=(255, 120, 220), strength=4, bevel=0)
liquid = glass("liquid", (110, 230, 220), .02, emit=(90, 240, 220), es=1.2)
gl = glass("glass", (230, 245, 250), .02)
# ---------- tray
cyl("tray", (0, 0, .05), 2.1, .1, silver, sides=48, bevel=.02); torus("tray_rim", (0, 0, .1), 2.1, .06, brass)
# ---------- potion bottle on the tray (left)
PX = -.7
sphere("flask", (PX, 0, .85), .72, gl, seg=40); sphere("liquid", (PX, 0, .72), .6, liquid, seg=32)
cyl("neck", (PX, 0, 1.75), .2, .7, gl, sides=24, bevel=0, r2=.17); cyl("neckliquid", (PX, 0, 1.5), .15, .4, liquid, sides=20, bevel=0)
torus("collar", (PX, 0, 2.1), .22, .05, brass); cyl("cork", (PX, 0, 2.3), .15, .38, cork, sides=16, bevel=.02, r2=.19)
box("label", (PX, -.7, .9), (.7, .02, .5), paper, bevel=0); box("labelline", (PX, -.72, .95), (.5, .01, .05), aur2, bevel=0, seg=1)
for i, a in enumerate((20, 140, 250)): sphere("bubble%d" % i, (PX + .2 * math.cos(math.radians(a)), .1 * math.sin(math.radians(a)), .55 + .2 * i), .06, aur1)
# ---------- lantern (right): hex cage, glass panes, candle, cap, ring handle
LX = 1.0
for i in range(6):
    a = math.radians(i * 60); x, y = LX + .55 * math.cos(a), .55 * math.sin(a)
    cyl("post%d" % i, (x, y, 1.25), .045, 1.5, brass, sides=8, bevel=0)
    b = box("pane%d" % i, (LX + .5 * math.cos(a + math.radians(30)), .5 * math.sin(a + math.radians(30)), 1.25), (.62, .02, 1.3), gl, rot=(0, 0, math.degrees(a + math.radians(30)) + 90), bevel=0, seg=1)
cyl("base", (LX, 0, .55), .66, .12, brass, sides=6, bevel=.02, rot=(0, 0, 30)); cyl("basefoot", (LX, 0, .45), .5, .1, brass, sides=6, bevel=.02, rot=(0, 0, 30))
cyl("cap", (LX, 0, 2.0), .68, .1, brass, sides=6, bevel=.02, rot=(0, 0, 30), r2=.5); cyl("cap2", (LX, 0, 2.2), .45, .3, brass, sides=6, bevel=.02, rot=(0, 0, 30), r2=.2)
torus("handle", (LX, 0, 2.55), .28, .04, brass, rot=(90, 0, 0)); sphere("finial", (LX, 0, 2.42), .07, brass)
cyl("candle", (LX, 0, .95), .1, .7, paper, sides=12, bevel=0); sphere("flame", (LX, 0, 1.45), .12, flame, squash=(1, 1, 1.9), seg=16)
bpy.ops.object.light_add(type='POINT', location=(LX, 0, 1.4)); l = bpy.context.active_object; l.data.energy = 350; l.data.color = (1, .78, .45)
for i in range(3): torus("ring%d" % i, (LX, 0, 1.0 + .35 * i), .5 + .04 * i, .012, aur1 if i % 2 == 0 else aur2)
# aurora ribbons from both props across the tray
curve("ribbonA", [(PX, 0, 2.4), (-.1, .5, 2.2), (.5, -.3, 2.6), (1.0, 0, 2.9)], .03, aur1, taper=True)
curve("ribbonB", [(LX, 0, 2.6), (.4, -.5, 2.8), (-.3, .2, 3.1), (-1.0, 0, 3.4)], .025, aur2, taper=True)
ground(M("floor", (16, 20, 34), 0, .35), 30, -.01)
camera((0.2, -8.2, 3.4), (.15, 0, 1.4), 50)
render("aurora_maid")
