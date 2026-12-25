"""Cinder Sage's staff, PREVIEW ONLY. Modelled as real objects with Blender's Python module (bpy), scripted and without a window; pixels painted by this script.
Run with a Python that has bpy, numpy, pillow:  python -B build_staff.py      writes ../model/hearthwood_crook.{blend,glb,txt,png} + _glow.png
Units: 32 = 1 block (one texel per unit, half a skin pixel). y up the staff in the mesh file, z in Blender. The crook opens along x."""
import math, os
import bpy, numpy as np
from mathutils import Matrix, Vector
from PIL import Image
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "model"); ID = "hearthwood_crook"; TS = 128
WOOD = ["#17121a", "#251d27", "#372b36", "#4d3d48", "#6a5560"]; EMBER = ["#7a2412", "#c2431a", "#ff7a2a", "#ffa63e", "#ffd876", "#fff1c0"]
RED = ["#551420", "#7c1f2a", "#9c2c30", "#bb4640", "#d46a56"]; GOLD = ["#6b4326", "#92652f", "#b8894a", "#d8b06c", "#f0d79c"]; COAL = ["#120e14", "#1f1820", "#30262d", "#463840"]
rgb = lambda h: tuple(int(h[i:i + 2], 16) for i in (1, 3, 5)) + (255,)
def rnd(*k):
    h = 2166136261
    for v in k: h = ((h ^ (int(v) & 0xFFFF)) * 16777619) & 0xFFFFFFFF
    h ^= h >> 13; return ((h * 1274126177) & 0xFFFFFFFF) / 0xFFFFFFFF
img, glo = np.zeros((TS, TS, 4), np.uint8), np.zeros((TS, TS, 4), np.uint8); shelf = [0, 0, 0]; cache = {}

def region(w, h, paint, side, seed):
    key = (w, h, paint.__name__, side, seed)
    if key in cache: return cache[key]
    if shelf[0] + w > TS: shelf[0], shelf[1], shelf[2] = 0, shelf[1] + shelf[2], 0
    x, y = shelf[0], shelf[1]; assert y + h <= TS, "sheet full"
    for j in range(h):
        for i in range(w):
            c, hot = paint(side, i, j, w, h, seed); img[y + j, x + i] = rgb(c)
            if hot: glo[y + j, x + i] = rgb(c)
    shelf[0] += w; shelf[2] = max(shelf[2], h); cache[key] = (x, y); return x, y

# paints: j counts from the tip end of a bar. Hard steps of a ramp, light on one long edge, dark on the other
def wood(s, i, j, w, h, sd):
    k = 2 + (i == 0) - (i == w - 1 and w > 1) + (rnd(i, j // 3, s, sd) > .72) - (rnd(i, j // 2, s, sd, 7) > .8); crack = (j + 2 * i + sd * 3 + s) % 11
    if s < 4 and w > 2 and i == (1 + (j // 3 + sd) % (w - 1)) and crack in (3, 4, 5): return EMBER[2 + (crack == 4)], True
    return WOOD[max(0, min(4, k))], False
def bark(s, i, j, w, h, sd): return WOOD[max(0, min(4, 3 - (j * 3 // max(1, h)) + (i == 0) + (rnd(i, j, s, sd) > .8)))], False
def tip(s, i, j, w, h, sd): return (EMBER[3 - (j > 0)], True) if j < 2 and s < 4 else (WOOD[1 + (i == 0)], False)
def cord(s, i, j, w, h, sd): return RED[[3, 2, 1][(j + i) % 3]], False
def gold(s, i, j, w, h, sd): return GOLD[3 if i == 0 or j == 0 else 1 if i == w - 1 or j == h - 1 else 2], False
def heart(s, i, j, w, h, sd): e = min(i, j, w - 1 - i, h - 1 - j); return EMBER[min(5, 3 + e + (rnd(i, j, s) > .7))], True
def crust(s, i, j, w, h, sd): return (EMBER[2], True) if (i + j + s + sd) % 5 == 0 else (COAL[1 + (j == 0) + (rnd(i, j, s, sd) > .6)], False)
def spark(s, i, j, w, h, sd): return EMBER[4 if j == 0 else 3], True

bpy.ops.wm.read_factory_settings(use_empty=True); mats = {}
for n in ("skin",): m = bpy.data.materials.new(n); m.use_nodes = True; mats[n] = m
FACES = [((1, 0, 0), (0, 0, 1), (0, 1, 0)), ((0, 0, 1), (-1, 0, 0), (0, 1, 0)), ((-1, 0, 0), (0, 0, -1), (0, 1, 0)), ((0, 0, -1), (1, 0, 0), (0, 1, 0)), ((0, 1, 0), (1, 0, 0), (0, 0, 1)), ((0, -1, 0), (1, 0, 0), (0, 0, -1))]
def block(name, M, half, paint, seed=0, layer=0):
    """one box as a Blender object; local y = its length. half = (x, y, z) half sizes in units."""
    vs, fs, uvs = [], [], []
    for s, (n, u, v) in enumerate(FACES):
        n, u, v = (np.array(q, float) for q in (n, u, v)); H = np.array(half); w, h = (max(1, round(2 * abs(q) @ H)) for q in (u, v)); x, y = region(w, h, paint, s, seed)
        c = [n * H + (u * a + v * b) * H for a, b in ((-1, -1), (1, -1), (1, 1), (-1, 1))]; k = len(vs); vs += [Vector(q) for q in c]
        fs.append((k, k + 1, k + 2, k + 3) if np.cross(c[1] - c[0], c[3] - c[0]) @ n > 0 else (k + 3, k + 2, k + 1, k)); t = [(x + .02, y + h - .02), (x + w - .02, y + h - .02), (x + w - .02, y + .02), (x + .02, y + .02)]; uvs += t if fs[-1][0] == k else t[::-1]
    me = bpy.data.meshes.new(name); me.from_pydata(vs, [], fs); L = me.uv_layers.new(name="UVMap")
    for i, (a, b) in enumerate(uvs): L.data[i].uv = (a / TS, 1 - b / TS)
    me.materials.append(mats["skin"]); o = bpy.data.objects.new(name, me); bpy.context.scene.collection.objects.link(o); o["layer"] = layer
    o.matrix_world = Matrix.Rotation(math.pi / 2, 4, "X") @ M; return o
def bar(name, a, b, hw, paint, seed=0, twist=0., layer=0, over=.35):
    a, b = Vector(a), Vector(b); d = b - a; q = Vector((0, 1, 0)).rotation_difference(d.normalized()).to_matrix().to_4x4()
    hw = (hw, hw) if np.isscalar(hw) else hw; return block(name, Matrix.Translation((a + b) / 2) @ q @ Matrix.Rotation(twist, 4, "Y"), (hw[0], d.length / 2 + over, hw[1]), paint, seed, layer)
def limb(name, pts, h0, h1, paint=wood, seed=0, twist=.12, last=None):
    n = len(pts) - 1
    for i in range(n): bar(f"{name}{i}", pts[i], pts[i + 1], h0 + (h1 - h0) * i / max(1, n - 1), last if last and i == n - 1 else paint, seed + i, twist * i)

# shaft: grown, not turned. Small bends, a knot at each, a stump of a twig here and there
S = [(0, 0, 0), (.9, 8, .4), (-.3, 17, -.5), (.4, 25, .2), (0, 34, 0), (-1.0, 41, .6), (0, 47, 0)]
limb("shaft", S, 1.45, 1.7, seed=1)
for i, (x, y, z) in enumerate(S[1:-1]): block(f"knot{i}", Matrix.Translation((x, y, z)) @ Matrix.Rotation(.5 + i, 4, "Y") @ Matrix.Rotation(.2, 4, "X"), (2.1, 1.2, 2.0), bark, i) if i != 1 else None
bar("twig0", (.4, 30, .1), (4.2, 34, 1.4), .8, tip); bar("twig1", (-.6, 41, .5), (-4.4, 44, 2.2), .8, tip, 1); bar("twig2", (.2, 35, 0), (-1.8, 38, -3.6), .7, tip, 2)
for k in range(3): a = k * math.tau / 3 + .4; bar(f"root{k}", (0, 2.2, 0), (2.6 * math.cos(a), -1.6, 2.6 * math.sin(a)), .85, bark, k)
# the hand's place: crimson cord between two gold bands, a tassel
bar("wrap", (-.1, 14, -.1), (0, 24, .1), 2.0, cord, over=0); bar("band0", (0, 13, -.1), (0, 14.2, -.1), 2.4, gold, over=0); bar("band1", (.2, 23.8, 0), (.2, 25, 0), 2.4, gold, 1, over=0)
bar("string", (2.2, 13.6, .4), (3.4, 10.5, .8), .4, cord, 1, over=0); bar("tassel_head", (3.4, 10.8, .8), (3.5, 9.2, .8), 1.0, gold, 2, over=0); bar("tassel", (3.5, 9.3, .8), (3.7, 4, .9), .9, cord, 2, over=0)
# the crook: one great hook that curls over the ember, a short prong against it, two claws in front and behind
C = Vector((2.4, 58.5, 0)); R = 9.4
hook = [(C.x + R * (1 - .012 * i) * math.cos(math.radians(a)), C.y + R * 1.06 * math.sin(math.radians(a)), .9 * math.sin(i * 1.7)) for i, a in enumerate((-112, -146, 180, 144, 108, 72, 38, 12))]
limb("hook", [(0, 46.5, 0)] + hook, 2.1, 1.0, seed=3, twist=.2, last=tip)
limb("prong", [(0, 47, 0), (5, 48.6, .5), (10.2, 51.6, .2), (12.6, 55.8, -.4)], 1.6, .8, seed=5, last=tip)
for s in (1, -1): limb(f"claw{s}", [(.3, 47.5, .8 * s), (2.0, 50.5, 5.4 * s), (2.6, 55.5, 7.4 * s), (2.6, 60, 6.4 * s)], 1.3, .7, seed=7 + s, last=tip)
for i, a in enumerate((166, 124, 86)): q = math.radians(a); bar(f"thorn{i}", C + Vector((math.cos(q), math.sin(q), 0)) * 9.6, C + Vector((math.cos(q + .35), math.sin(q + .35), .1 * (i - 1))) * 14.2, .75, tip, 3 + i)
# the ember: a coal that broke open. Bright heart, crust plates standing off it, sparks that circle (orbit groups 3 and 4 of the mesh file)
turned = lambda a, b, c: Matrix.Rotation(a, 4, "Y") @ Matrix.Rotation(b, 4, "X") @ Matrix.Rotation(c, 4, "Z"); at = Matrix.Translation(C)
block("ember_heart", at @ turned(.6, .6, .3), (3, 3, 3), heart, 0, 3)
for i, (n, sz) in enumerate((((1, .4, .3), 2.2), ((-1, .2, .5), 2.0), ((.1, 1, -.2), 2.3), ((.2, -1, .3), 2.1), ((.3, .3, -1), 2.2), ((-.4, -.3, 1), 1.9))): v = Vector(n).normalized(); block(f"crust{i}", Matrix.Translation(C + v * 3.9) @ Vector((0, 1, 0)).rotation_difference(v).to_matrix().to_4x4() @ Matrix.Rotation(i, 4, "Y"), (sz, .8, sz * .8), crust, i, 3)
for i in range(6): a = i * math.tau / 6; block(f"spark{i}", Matrix.Translation(C + Vector((6.1 * math.cos(a), (i % 3 - 1) * 2.6, 6.1 * math.sin(a)))) @ turned(a, .7, .5), (.55, .55 + .3 * (i % 2), .55), spark, i, 4)

I = {}
for n, a in (("", img), ("_glow", glo)):
    p = os.path.join(OUT, ID + n + ".png"); Image.fromarray(a).save(p); I[n] = bpy.data.images.load(os.path.abspath(p)); I[n].pack()
nt = mats["skin"].node_tree; b = nt.nodes["Principled BSDF"]
for n, sock in (("", "Base Color"), ("_glow", "Emission Color")): t = nt.nodes.new("ShaderNodeTexImage"); t.image = I[n]; t.interpolation = "Closest"; nt.links.new(t.outputs["Color"], b.inputs[sock])
b.inputs["Emission Strength"].default_value = 1; bpy.context.view_layer.update()
quads = []
for o in bpy.context.scene.objects:                          # exported from the Blender objects, not from the script's lists
    me, M = o.data, Matrix.Rotation(-math.pi / 2, 4, "X") @ o.matrix_world
    for f in me.polygons:
        n = (M.to_3x3() @ f.normal).normalized(); P = [M @ me.vertices[v].co for v in f.vertices]; T = [me.uv_layers[0].data[l].uv for l in f.loop_indices]; x0, x1 = sorted((min(t[0] for t in T) * TS, max(t[0] for t in T) * TS)); y0, y1 = sorted(((1 - max(t[1] for t in T)) * TS, (1 - min(t[1] for t in T)) * TS))
        row = " ".join(f"{p.x:.3f} {p.y:.3f} {p.z:.3f} {t[0] * 128:.3f} {(1 - t[1]) * 128:.3f}" for p, t in zip(P, T)) + f" {n.x:.4f} {n.y:.4f} {n.z:.4f}"; L = o["layer"]; quads.append(f"q {L} " + row)
        if L < 3 and glo[int(y0 + .1):int(y1 - .1) + 1, int(x0 + .1):int(x1 - .1) + 1, 3].any(): quads.append("q 2 " + row)
ys = [float(l.split()[k]) for l in quads for k in (3, 8, 13, 18)]; LEN = max(ys) - min(ys); SC = 1.28 / 64 / LEN * 70; k = math.cos(math.pi / 4); drawn = len(quads) + sum(l[2] in "34" for l in quads)
open(os.path.join(OUT, ID + ".txt"), "w", newline="\n").write("\n".join([f"# PREVIEW, not in the mod: docs/owner/art/follower_rework/cinder_sage/source/build_staff.py; {len(quads)} quads", f"place {.5 - LEN * SC / 2 * k:.5f} {.5 - LEN * SC / 2 * k:.5f} 45.000 {SC:.6f} 0.000", "gripxyz 0 19 0", "orient manual", "glow FFFFFF 0.10 0.72 1.0",
    f"orbit 3 {C.x:.2f} {C.y:.2f} 0 0.2 1 0.1 1.500 0.000 1", f"orbit 4 {C.x:.2f} {C.y:.2f} 0 0 1 0 -3.000 0.000 1"] + quads) + "\n")
bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.abspath(os.path.join(OUT, ID + ".blend"))); bpy.ops.export_scene.gltf(filepath=os.path.abspath(os.path.join(OUT, ID + ".glb")), export_format="GLB")
assert drawn <= 2000; print("quads", len(quads), "drawn", drawn, "length", round(LEN, 1), "sheet", shelf)
