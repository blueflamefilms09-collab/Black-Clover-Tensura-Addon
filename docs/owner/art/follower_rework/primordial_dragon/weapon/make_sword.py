"""Firstfang, the greatsword of the two-legged Primordial Dragon: the first tooth they ever lost, set in black scale. Modelled in Blender's Python module (bpy 5.3.1, no window, no hand modelling). PREVIEW: writes only next to this file.
Run: <venv with bpy, pillow, numpy>/bin/python -B make_sword.py   -> firstfang.blend, .txt (the mod's weapon mesh format), .png, _glow.png
Units: 1 = one skin pixel. Blender z = along the sword (butt 0, tip 40), x = width (the edge is at -x, on the outside of the bend), y = thickness. The skin is painted by this script at one texel per unit, not baked. Same export as ../../dawnbreaker/make_sword.py"""
import math, os, sys
import bpy
import numpy as np
from PIL import Image
D = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; sys.path.insert(0, os.path.join(D, "..", "source"))

from dragon_kit import M, hexrgb
T = 32
MAT = {"ivory": (["#a88452", "#cfae76", "#ead3a0", "#f7e9c8", "#fffaea"], 0), "edge": (["#d8bd84", "#efdcae", "#fbf0d4", "#fffaea", "#ffffff"], 0), "root": (["#5e3a14", "#8c5a1f", "#b67f34", "#d6a552", "#ecc87e"], 0),
       "gold": (M["g"], 0), "scale": (M["k"], 0), "pearl": (M["o"], 0), "fire": (M["f"], 150)}
bpy.ops.wm.read_factory_settings(use_empty=True); mats = {}
for n, (r, _) in MAT.items(): m = mats[n] = bpy.data.materials.new(n); m.diffuse_color = (*[v / 255 for v in hexrgb(r[2])], 1)
def done(name, mat): o = bpy.context.object; o.name = name; o.data.materials.append(mats[mat]); bpy.ops.object.transform_apply(location=True, rotation=True, scale=True); return o
def box(name, mat, at, size, rot=(0, 0, 0)): bpy.ops.mesh.primitive_cube_add(size=1, location=at, scale=size, rotation=rot); return done(name, mat)
def drum(name, mat, z0, z1, r0, r1, flat=1., n=6, x=0): bpy.ops.mesh.primitive_cone_add(vertices=n, radius1=r0, radius2=r1, depth=z1 - z0, location=(x, 0, (z0 + z1) / 2), rotation=(0, 0, math.pi / n), scale=(1, flat, 1)); return done(name, mat)
def mesh(name, verts, faces):
    me = bpy.data.meshes.new(name); o = bpy.data.objects.new(name, me); bpy.context.collection.objects.link(o); use = sorted({m for _, m in faces}); me.from_pydata(verts, [], [f for f, _ in faces])
    for m in use: me.materials.append(mats[m])
    for p, (_, m) in zip(me.polygons, faces): p.material_index = use.index(m)
    return o
def spike(name, mat, path, sizes, flat=1.):
    """a claw: square rings along a path of (x, y, z), each `size` wide, the last one a point"""
    V, F = [], []
    for i, (p, s) in enumerate(zip(path, sizes)):
        a, b = np.array(path[max(0, i - 1)], float), np.array(path[min(len(path) - 1, i + 1)], float); t = (b - a) / np.linalg.norm(b - a); u = np.cross((0, 1, 0), t); u /= np.linalg.norm(u); v = np.cross(t, u)
        V += [tuple(np.array(p) + (u * cu + v * cv * flat) * s) for cu, cv in ((1, 1), (-1, 1), (-1, -1), (1, -1))]
    for i in range(len(path) - 1): F += [((i * 4 + k, i * 4 + (k + 1) % 4, i * 4 + 4 + (k + 1) % 4, i * 4 + 4 + k), mat) for k in range(4)]
    return mesh(name, V, F + [((3, 2, 1, 0), mat)])

# pommel: a small broken moon, cut open like the one on the card
R = 2.1; seg = 7
for k in range(seg):
    a = math.radians(-60 + k * 300 / seg); b = math.radians(-60 + (k + 1) * 300 / seg); m = (a + b) / 2; box(f"moon{k}", "gold", (math.sin(m) * 1.45 * 1., 0, 1.7 - math.cos(m) * 1.45), (1.25, 1.3 - .1 * (k % 2), 1.0), (0, -m, 0))
box("moon_core", "fire", (0, 0, 1.7), (.8, .8, .8), (0, math.pi / 4, 0))
# grip: black scale in overlapping rows, each a little wider at its lower edge
for k in range(5): z = 3.2 + k * 1.75; drum(f"grip{k}", "scale", z, z + 1.75, 1.12, .86, .8)
drum("ring", "gold", 11.9, 12.6, 1.3, 1.3, .85)
# guard = the gum the tooth sat in: a block of black scale with a gold lip, two gold claws that hold the tooth on each face, one pearl scale to the back
G = 14.2; box("gum", "scale", (0, 0, G - .2), (6.4, 2.9, 2.6)); box("gum_low", "scale", (0, 0, G - 1.6), (3.8, 2.4, 1.2)); box("lip", "gold", (0, 0, G + 1.3), (6.8, 3.2, .7))
spike("horn_edge", "gold", [(-2.8, 0, G - .2), (-5.0, 0, G - .5), (-6.7, 0, G + .7), (-7.4, 0, G + 2.6)], (1.0, .85, .55, .03)); spike("horn_back", "gold", [(2.8, 0, G - .2), (4.8, 0, G - .2), (6.0, 0, G - 1.4), (6.4, 0, G - 3.0)], (1.0, .8, .5, .03))
for s in (1, -1):
    for x in (-1.9, 1.7): spike(f"hold{x}{s}", "gold", [(x, 1.35 * s, G + .9), (x * 1.02, 1.75 * s, G + 2.6), (x * .8, 1.35 * s, G + 4.6)], (.62, .5, .03))
# the tooth: one edge at -x, bent back towards +x at the point, thick at the root like a real fang
Z = [15.2, 17.5, 20, 23, 26.5, 30, 33.5, 36.5, 38.7, 40.2]; t = [(z - Z[0]) / (Z[-1] - Z[0]) for z in Z]; X = [5.0 * u ** 2.1 - .9 * math.sin(math.pi * u) for u in t]
HW = [2.6, 3.0, 3.1, 3.05, 2.85, 2.55, 2.1, 1.5, .85, .03]; TH = [1.15, 1.15, 1.1, 1.0, .92, .82, .68, .5, .32, .02]
V, F = [], []
for z, w, h, x in zip(Z, HW, TH, X): V += [(x - w, 0, z), (x - w * .52, h * .8, z), (x + w * .25, h, z), (x + w, h * .45, z), (x + w, -h * .45, z), (x + w * .25, -h, z), (x - w * .52, -h * .8, z)]
for i in range(len(Z) - 1):
    for k in range(7): a, b = i * 7 + k, i * 7 + (k + 1) % 7; F.append(((b, a, a + 7, b + 7), "root" if i == 0 or (i == 1 and k in (2, 3, 4)) else "edge" if k in (0, 6) else "ivory"))
F.append((tuple(range(7)), "root")); mesh("fang", V, F)
at = lambda z: float(np.interp(z, Z, X)); thick = lambda z: float(np.interp(z, Z, TH))
# growth rings: two raised gold bands at the root; back: three black scales that thin out towards the point
for k, z in enumerate((18.3, 21.0)): box(f"band{k}", "gold", (at(z) + .1, 0, z), (float(np.interp(z, Z, HW)) * 1.62, thick(z) * 2.25, .55), (0, .10, 0))
for k, z in enumerate((19.0, 23.4, 27.4)): w = float(np.interp(z, Z, HW)); s = 1 - .16 * k; spike(f"back{k}", ("scale", "pearl", "scale")[k], [(at(z) + w - 1.0, 0, z - .6), (at(z) + w + .2, 0, z + 1.2), (at(z) + w + 1.7 * s, 0, z + 4.0 * s)], (1.3 * s, 1.0 * s, .03), .7)
# the crack: the first fire still burns inside. One broken line on each face, with two short branches, as raised bars
C = [(-.6, 22.3), (.35, 25.2), (-.45, 28.3), (.4, 31.2), (.0, 34.0)]
for s in (1, -1):
    def crack(n, a, b, w):                                      # the light, and a burnt groove a little wider under it
        (xa, za), (xb, zb) = a, b; xa += at(za); xb += at(zb); z = (za + zb) / 2; box(n, "fire", ((xa + xb) / 2, s * thick(z) * .98, z), (w, .32, math.hypot(xb - xa, zb - za) + .15), (0, math.atan2(xb - xa, zb - za), 0)); box(n + "_rim", "root", ((xa + xb) / 2, s * thick(z) * .93, z), (w + .7, .3, math.hypot(xb - xa, zb - za) + .5), (0, math.atan2(xb - xa, zb - za), 0))
    for k in range(4): crack(f"crack{k}{s}", C[k], C[k + 1], (.8, .7, .6, .45)[k])
    crack(f"branch0{s}", (.35, 25.2), (1.5, 27.0), .42); crack(f"branch1{s}", (-.45, 28.3), (-1.5, 29.8), .4)
bpy.ops.object.select_all(action="SELECT")
for o in bpy.data.objects: bpy.context.view_layer.objects.active = o; bpy.ops.object.mode_set(mode="EDIT"); bpy.ops.mesh.select_all(action="SELECT"); bpy.ops.mesh.normals_make_consistent(inside=False); bpy.ops.object.mode_set(mode="OBJECT")
bpy.ops.wm.save_as_mainfile(filepath=os.path.join(D, "firstfang.blend"))

# export: one 32-pixel tile per material, box projection at one texel per unit
im, gl, tile = Image.new("RGBA", (128, 128)), Image.new("RGBA", (128, 128)), {}
for i, (n, (R_, lit)) in enumerate(MAT.items()):
    R_ = [hexrgb(c) for c in R_]; u0, v0 = tile[n] = (i % 4 * T, i // 4 * T)
    for y in range(T):
        for x in range(T):
            lv = {"ivory": 4 if (x * 2 + y // 5) % 7 == 0 else 2 if (x + y // 6) % 4 == 1 else 3, "edge": 4 if (x + y // 3) % 4 else 3, "root": 1 if y % 4 == 3 else 3 if (x + y // 4) % 3 == 0 else 2, "scale": (2, 3, 1)[y % 3] + ((x + y // 3 * 2) % 4 == 0),
                  "pearl": 1 + (x + y // 2) % 4, "fire": 2 + (y // 2 + x) % 3}.get(n, 4 if x % 5 == 2 else 2 if y % 4 == 3 else 3); p = (u0 + x, v0 + y); im.putpixel(p, (*R_[min(4, lv)], 255)); lit and gl.putpixel(p, (*R_[2], lit))
im.save(os.path.join(D, "firstfang.png")); gl.save(os.path.join(D, "firstfang_glow.png")); lines, count = [], 0
for o in bpy.data.objects:
    for f in o.data.polygons:
        n = o.data.materials[f.material_index].name; u0, v0 = tile[n]; P = [np.array(o.data.vertices[i].co) for i in f.vertices]; ax = int(np.abs(np.array(f.normal)).argmax()); a, b = [k for k in range(3) if k != ax]; la, lb = min(p[a] for p in P) // 1, min(p[b] for p in P) // 1
        for k in range(1, len(P) - 1, 2):
            q = [P[0], P[k], P[k + 1], P[min(k + 2, len(P) - 1)]]; uv = [(u0 + min(T - .1, p[a] - la + .05), v0 + min(T - .1, p[b] - lb + .05)) for p in q]
            for layer in (0, 2) if MAT[n][1] else (0,):
                N = np.array(f.normal) * (.03 if layer else 0); lines.append(f"q {layer} " + " ".join(f"{p[0]:.3f} {p[2]:.3f} {-p[1]:.3f} {x:.2f} {y:.2f}" for p, (x, y) in zip([v + N for v in q], uv))); count += 1
open(os.path.join(D, "firstfang.txt"), "w").write("# PREVIEW: Firstfang greatsword, modelled in Blender's Python module (make_sword.py)\n" + "\n".join(lines) + "\n"); print("quads", count); assert count <= 2000
