"""Light tray + draught for the off hand, modelled in Blender (bpy 5.3.1). The mod's own aurora_tonic_tray has 2046 quads, over the 2000 for both hands together with the lantern; this one is for her hand only.
Run: <venv with bpy>/bin/python make_tray.py   -> aurora_tray_light.blend, .txt (the mod's weapon mesh format), .png, _glow.png"""
import math, os, sys
import bpy
import numpy as np
from PIL import Image
D = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(D, *[".."] * 5, "npc_skin_guide", "tools"))
from skin_kit import ramp
MAT = {"silver": ("#c3cbd9", 0), "gold": ("#dcae55", 0), "glass": ("#8fe6dc", 0), "draught": ("#4fe3c4", 1), "white": ("#eeecf6", 0), "teal": ("#1f7f78", 0), "tea": ("#ee9ad8", 1)}
bpy.ops.wm.read_factory_settings(use_empty=True)
mats = {n: bpy.data.materials.new(n) for n in MAT}
for n, m in mats.items(): m.diffuse_color = (*[int(MAT[n][0][i:i + 2], 16) / 255 for i in (1, 3, 5)], 1)
def done(name, mat, bevel=0):
    o = bpy.context.object; o.name = name; o.data.materials.append(mats[mat]); bpy.ops.object.transform_apply(location=True, rotation=True, scale=True); return o
def drum(name, mat, z, h, r0, r1, n=8): bpy.ops.mesh.primitive_cone_add(vertices=n, radius1=r0, radius2=r1, depth=h, location=(0, 0, z + h / 2), rotation=(0, 0, math.pi / n)); return done(name, mat)
def box(name, mat, at, size, turn=0, lean=0): bpy.ops.mesh.primitive_cube_add(size=1, location=at, scale=size, rotation=(0, lean, turn)); return done(name, mat)
# units: 1 = 1/16 block. Tray: plate, raised rim of eight silver bars with gold corner studs, two handles
drum("plate", "silver", 0, .6, 4.4, 5.2); drum("foot", "gold", -.5, .5, 2.2, 2.6)
for k in range(8):
    a = k * math.pi / 4; box(f"rim{k}", "silver", (5.1 * math.cos(a), 5.1 * math.sin(a), .8), (.7, 4.3, .7), a); b = a + math.pi / 8; box(f"stud{k}", "gold", (5.5 * math.cos(b), 5.5 * math.sin(b), .85), (.9, .9, .9), b)
for s in (1, -1): box(f"handle{s}", "gold", (6.3 * s, 0, 1), (.7, 3.2, .7)); [box(f"arm{s}{y}", "gold", (5.8 * s, y, 1), (1, .6, .6)) for y in (1.3, -1.3)]
# draught: bright liquid under a clear shoulder, collar, stopper, bow
C = (-1.2, .6)
for o in (drum("liquid_low", "draught", .6, 1, 1.3, 2.1), drum("liquid", "draught", 1.6, 1.7, 2.1, 2.1), drum("shoulder", "glass", 3.3, 1.2, 2.1, .8), drum("neck", "glass", 4.5, 1.2, .75, .75, 6), drum("collar", "gold", 5.6, .5, 1.05, 1.05), drum("stopper", "glass", 6.1, 1.3, .9, .3, 6)): o.location.x += C[0]; o.location.y += C[1]
for s in (1, -1): box(f"bow{s}", "white", (C[0] + 1.0 * s, C[1] - .95, 4.9), (1.7, .5, 1.1), 0, .35 * s)
box("bowknot", "teal", (C[0], C[1] - 1.1, 4.9), (.7, .7, .7))
# the cup of the Cleansing Tea
for o in (drum("saucer", "white", .6, .3, 1.5, 1.5), drum("cup", "white", .9, 1.3, .8, 1.15), drum("tea", "tea", 2.2, .08, .9, .9)): o.location.x += 2.6; o.location.y -= 1.5
box("cup_ear", "gold", (4.0, -1.5, 1.6), (.6, .35, .8))
bpy.ops.object.select_all(action="SELECT"); bpy.ops.object.transform_apply(location=True, rotation=False, scale=False); bpy.ops.wm.save_as_mainfile(filepath=os.path.join(D, "aurora_tray_light.blend"))

# export: 16-pixel tile per material, box projection at one texel per unit, y up along the item, as tools/blender/gacha_weapons_export.py does
im, gl = Image.new("RGBA", (128, 128)), Image.new("RGBA", (128, 128)); tile = {}
for i, (n, (c, lit)) in enumerate(MAT.items()):
    R = ramp(c, 1.0); tile[n] = (i * 16, 0)
    for y in range(16):
        for x in range(16): p = (i * 16 + x, y); im.putpixel(p, (*R[3 if (x + 2 * y) % 7 == 0 else 1 if (x * 3 + y) % 5 == 0 else 2], 255)); lit and gl.putpixel(p, (*R[4], 150))
im.save(os.path.join(D, "aurora_tray_light.png")); gl.save(os.path.join(D, "aurora_tray_light_glow.png")); lines, count = [], 0
for o in bpy.data.objects:
    n = o.data.materials[0].name; u0, v0 = tile[n]
    for f in o.data.polygons:
        V = [np.array(o.data.vertices[i].co) for i in f.vertices]; N = np.abs(np.array(f.normal)); ax = int(N.argmax()); keep = [k for k in range(3) if k != ax]
        for k in range(1, len(V) - 1, 2) if len(V) > 4 else [1]:
            q = [V[0], V[k], V[k + 1], V[min(k + 2, len(V) - 1)]] if len(V) != 3 else [*V, V[2]]
            uv = [(u0 + min(15.9, max(.1, p[keep[0]] + 8)), v0 + min(15.9, max(.1, 8 - p[keep[1]]))) for p in q]
            for layer in (0, 2) if MAT[n][1] else (0,): lines.append(f"q {layer} " + " ".join(f"{p[0]:.3f} {p[2]:.3f} {-p[1]:.3f} {a:.2f} {b:.2f}" for p, (a, b) in zip(q, uv))); count += 1
open(os.path.join(D, "aurora_tray_light.txt"), "w").write("# PREVIEW: light tray for Aurora Maid's off hand, modelled in Blender (make_tray.py)\n" + "\n".join(lines) + "\n"); print("quads", count)
