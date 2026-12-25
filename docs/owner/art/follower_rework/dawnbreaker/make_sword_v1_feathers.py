"""The Dawnlight greatsword, modelled in Blender's Python module (bpy 5.3.1, no window, no hand modelling). PREVIEW: writes only next to this file.
Run: <venv with bpy, pillow, numpy>/bin/python -B make_sword.py   -> dawnlight.blend, .txt (the mod's weapon mesh format), .png, _glow.png
Units: 1 = one skin pixel. Blender z = along the sword (butt 0, tip 46), x = the two cutting edges, y = thickness. The skin is painted by this script, not baked."""
import math, os, sys
import bpy
import numpy as np
from PIL import Image
D = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; sys.path.insert(0, os.path.join(D, *[".."] * 5, "npc_skin_guide", "tools"))
from skin_kit import ramp, hexrgb
W = ["#b0938f", "#d6c2b8", "#efe5da", "#faf5ec", "#fffdf8"]; T = 32
MAT = {"white": (W, 0), "edge": (["#c98a2e", "#e6ac48", "#f7cd74", "#ffe3a0", "#fff2cc"], 0), "gold": (ramp("#dda23a", 1.1), 0), "deep": (ramp("#a8691f", 1.1), 0), "wrap": (ramp("#4b2f2c", 1.1), 0),
       "orange": (ramp("#e4602a", 1.05), 0), "sun": (["#ffd873", "#ffe48f", "#ffeeb0", "#fff5cc", "#fffbe6"], 170), "core": (["#ff9d2e", "#ffb640", "#ffcb5c", "#ffdf8a", "#ffefb8"], 60)}
bpy.ops.wm.read_factory_settings(use_empty=True); mats = {}
for n, (r, _) in MAT.items(): m = mats[n] = bpy.data.materials.new(n); c = r[2]; c = hexrgb(c) if isinstance(c, str) else c; m.diffuse_color = (*[v / 255 for v in c], 1)
def done(name, mat): o = bpy.context.object; o.name = name; o.data.materials.append(mats[mat]); bpy.ops.object.transform_apply(location=True, rotation=True, scale=True); return o
def box(name, mat, at, size, lean=0): bpy.ops.mesh.primitive_cube_add(size=1, location=at, scale=size, rotation=(0, lean, 0)); return done(name, mat)
def drum(name, mat, z0, z1, r0, r1, flat=1, n=8): bpy.ops.mesh.primitive_cone_add(vertices=n, radius1=r0, radius2=r1, depth=z1 - z0, location=(0, 0, (z0 + z1) / 2), rotation=(0, 0, math.pi / n), scale=(1, flat, 1)); return done(name, mat)
def disc(name, mat, z, r, half, n=8): bpy.ops.mesh.primitive_cylinder_add(vertices=n, radius=r, depth=2 * half, location=(0, 0, z), rotation=(math.pi / 2, math.pi / n, 0)); return done(name, mat)
def mesh(name, verts, faces):
    """faces = [(corner numbers, material)]"""
    me = bpy.data.meshes.new(name); o = bpy.data.objects.new(name, me); bpy.context.collection.objects.link(o); use = sorted({m for _, m in faces}); me.from_pydata(verts, [], [f for f, _ in faces])
    for m in use: me.materials.append(mats[m])
    for p, (_, m) in zip(me.polygons, faces): p.material_index = use.index(m)
    return o

# hilt: sun pommel, leather grip in five turns with gold rings, collar
drum("pommel_low", "gold", 0, 1.2, .5, 1.5); drum("pommel", "gold", 1.2, 2.4, 1.5, .9); disc("pommel_sun", "sun", 1.2, .75, 1.55)
for k in range(5): z = 2.4 + k * 1.9; drum(f"grip{k}", "wrap", z, z + 1.5, .95, 1.05, .8); drum(f"ring{k}", "gold", z + 1.5, z + 1.9, 1.15, 1.15, .85)
drum("collar", "deep", 11.9, 13, 1.2, 1.9, .8)
# guard: a sun, and a wing of two feathers over a gold horn to each side that sweep towards the blade
G = 14.6; disc("hub", "deep", G, 2.5, 1.0); disc("hub_rim", "gold", G, 2.1, 1.25); disc("hub_sun", "sun", G, 1.35, 1.5)
for s in (1, -1):
    box(f"arm{s}", "gold", (3.6 * s, 0, G - .3), (4.6, 1.5, 1.6), -.16 * s)
    for i, (ln, lean, up, m) in enumerate(((8.2, .30, .9, "white"), (6.6, .16, -.1, "white"))):       # long over short, like a folded wing
        c, q = math.cos(lean), math.sin(lean); at = np.array([2.2, 0, G + up]); d = np.array([c, 0, q]); p = np.array([-q, 0, c]); a, b, e = at, at + d * ln, at + d * (ln + 1.8) + p * .5; h, t = .62, .55 - .08 * i
        V = [tuple(np.array(v) * (s, 1, 1) + (0, y * t, 0)) for y in (1, -1) for v in (a - p * h, b - p * h, e, b + p * h, a + p * h)]
        tipm = "orange" if m == "white" else "gold"; F = [((0, 1, 3, 4), m), ((1, 2, 3), tipm), ((5, 9, 8, 6), m), ((6, 8, 7), tipm), ((0, 5, 6, 1), "gold"), ((1, 6, 7, 2), tipm), ((2, 7, 8, 3), tipm), ((3, 8, 9, 4), "gold")]
        mesh(f"feather{s}{i}", V, F)
    # from the shipped Sunbrand: a gold horn that sweeps out and up, a lit gem on its end
    H = [(1.8, -1.3, 1.1, .8), (5.2, -2.3, .85, .65), (8.4, -2.0, .6, .5), (10.9, -.5, .28, .3)]; V = [(s * x, y * t, G + z + e * w) for x, z, w, t in H for y, e in ((1, -1), (1, 1), (-1, 1), (-1, -1))]
    mesh(f"horn{s}", V, [((i * 4 + k, i * 4 + (k + 1) % 4, i * 4 + 4 + (k + 1) % 4, i * 4 + 4 + k), "gold") for i in range(3) for k in range(4)] + [((0, 1, 2, 3), "gold"), ((12, 13, 14, 15), "gold")])
    for up in (1, -1): bpy.ops.mesh.primitive_cone_add(vertices=4, radius1=.85, radius2=0, depth=1.1, location=(11.3 * s, 0, G + .1 + .55 * up), rotation=(0 if up > 0 else math.pi, 0, 0)); done(f"horn_gem{s}{up}", "sun")
    bpy.ops.mesh.primitive_cone_add(vertices=4, radius1=1.0, radius2=0, depth=3.6, location=(2.35 * s, 0, 19.4), rotation=(0, .1 * s, 0)); done(f"claw{s}", "gold")      # the claws that hold the blade
for k in (48, 90, 132, 212, 237, 303, 328): a = math.radians(k); bpy.ops.mesh.primitive_cone_add(vertices=4, radius1=.75, radius2=0, depth=2.8, location=(math.cos(a) * 3.4, 0, G + math.sin(a) * 3.4), rotation=(0, math.pi / 2 - a, 0)); done(f"ray{k}", "gold")
# blade: ricasso, a white blade with a warm edge, and one groove of light down each face
Z = [15.5, 18.5, 19.5, 24, 29, 34, 38, 41.5, 44, 46]; HW = [1.9, 1.9, 3.3, 3.1, 3.0, 2.9, 2.75, 2.2, 1.2, .02]; BV = [.5, .5, 1, 1, 1, 1, 1, .85, .5, .01]; TH = [.75, .75, .75, .72, .68, .64, .6, .52, .36, .02]; GR = [.3, .3, 1.25, 1.25, 1.2, 1.1, .95, .65, .25, .005]
V, F = [], []
for z, w, b, t, g in zip(Z, HW, BV, TH, GR): V += [(-w, 0, z), (-w + b, t, z), (-g, t, z), (0, t * .7, z), (g, t, z), (w - b, t, z), (w, 0, z), (w - b, -t, z), (g, -t, z), (0, -t * .7, z), (-g, -t, z), (-w + b, -t, z)]
for i in range(len(Z) - 1):
    for k in range(12): a, b = i * 12 + k, i * 12 + (k + 1) % 12; F.append(((b, a, a + 12, b + 12), "edge" if k in (0, 5, 6, 11) and i else "core" if k in (2, 3, 8, 9) and i else "deep" if not i else "white"))
F.append((tuple(range(12)), "white")); mesh("blade", V, F)
bpy.ops.object.select_all(action="SELECT")
for o in bpy.data.objects: bpy.context.view_layer.objects.active = o; bpy.ops.object.mode_set(mode="EDIT"); bpy.ops.mesh.select_all(action="SELECT"); bpy.ops.mesh.normals_make_consistent(inside=False); bpy.ops.object.mode_set(mode="OBJECT")
bpy.ops.wm.save_as_mainfile(filepath=os.path.join(D, "dawnlight.blend"))

# export: one 32-pixel tile per material, box projection at one texel per unit, y along the sword, as the other follower previews do
im, gl, tile = Image.new("RGBA", (128, 128)), Image.new("RGBA", (128, 128)), {}
for i, (n, (R, lit)) in enumerate(MAT.items()):
    R = [hexrgb(c) if isinstance(c, str) else c for c in R]; u0, v0 = tile[n] = (i % 4 * T, i // 4 * T)
    for y in range(T):
        for x in range(T):
            lv = {"white": 4 if x % 5 == 2 else 2 if (x + y // 4) % 5 == 0 else 3, "edge": 4 if (x + y // 3) % 4 else 3, "sun": 3 + (y // 3 + x) % 2, "core": 2 + (y // 3 + x) % 2}.get(n, 3 if y % 4 == 0 else 1 if (x * 3 + y) % 5 == 0 else 2); p = (u0 + x, v0 + y); im.putpixel(p, (*R[lv], 255)); lit and gl.putpixel(p, (*R[2], lit))
im.save(os.path.join(D, "dawnlight.png")); gl.save(os.path.join(D, "dawnlight_glow.png")); lines, count = [], 0
for o in bpy.data.objects:
    for f in o.data.polygons:
        n = o.data.materials[f.material_index].name; u0, v0 = tile[n]; P = [np.array(o.data.vertices[i].co) for i in f.vertices]; ax = int(np.abs(np.array(f.normal)).argmax()); a, b = [k for k in range(3) if k != ax]; la, lb = min(p[a] for p in P) // 1, min(p[b] for p in P) // 1
        for k in range(1, len(P) - 1, 2):
            q = [P[0], P[k], P[k + 1], P[min(k + 2, len(P) - 1)]]; uv = [(u0 + min(T - .1, p[a] - la + .05), v0 + min(T - .1, p[b] - lb + .05)) for p in q]
            for layer in (0, 2) if MAT[n][1] else (0,):
                N = np.array(f.normal) * (.03 if layer else 0); lines.append(f"q {layer} " + " ".join(f"{p[0]:.3f} {p[2]:.3f} {-p[1]:.3f} {x:.2f} {y:.2f}" for p, (x, y) in zip([v + N for v in q], uv))); count += 1
open(os.path.join(D, "dawnlight.txt"), "w").write("# PREVIEW: Dawnlight greatsword, modelled in Blender's Python module (make_sword.py)\n" + "\n".join(lines) + "\n"); print("quads", count); assert count <= 2000
