"""War-Doll Seraph's Seraph Wing Halberd, remade from the shipped one part for part (PREVIEW). Geometry scripted in Blender's Python module (bpy, bmesh) with the weapon lane's kit; skin painted by that kit.
Not hand-modelled in the Blender window.   <python with bpy> -B make_halberd.py      -> ../weapon/     1 unit = 1/40 block in the hand"""
import json, os, sys
H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(H, "..", "..", "weapons", "gear_lower_ranks", "source")); sys.dont_write_bytecode = True
import bpy                                                     # noqa: F401  (first: it brings bmesh and mathutils)
import numpy as np
from weapons import Kit, Mat, Vector, DOWN, GOLD, STEEL, WHITE, sin, cos, rad

GRIP = 32                                                      # the middle of the navy wrap, where her fist closes (the shaft is 14 longer than the shipped one: upright in her hand its foot is just over the ground and its wings stand free above her shoulder)
S0 = 58                                                        # the socket: the fans and the leaf start here
k = Kit("seraph_wing_halberd")
IVORY = "b79f76 d6c096 ecdcb8 f8eed2 fffaea"                    # the shipped fan is warm, not grey
au, po, na = Mat(GOLD), Mat(WHITE, "wood", .03, .66), Mat("141648 1e2468 2c3690 3a48aa 4a5abc", "wrap", .0, .46, pitch=4.7)
# shaft: bell foot, porcelain rod, gold ball joints, navy wrap with three rings
k.lathe([(-5, 2.0), (-4.2, 2.2), (-1.6, 1.2), (-.6, 1.55), (.2, 1.15)], au, "butt", 8)
k.lathe([(0, 1.2), (S0, 1.2)], po, "shaft", 8, caps=(False, False))
k.lathe([(GRIP - 7, 1.55), (GRIP + 7, 1.55)], na, "grip", 8, density=3)
for y in (GRIP - 7, GRIP + 7): k.lathe([(-.7, 1.6), (-.7, 2.0), (.7, 2.0), (.7, 1.6)], au, f"wrapring{y}", 8, (0, y, 0), caps=(False, False))
for y in (13, 48): k.lathe([(-1.8, 1.2), (-1.0, 2.2), (1.0, 2.2), (1.8, 1.2)], au, f"ball{y}", 8, (0, y, 0), caps=(False, False))
# the ribbon: one short clean tail that hangs down beside the shaft from the lower ring (the halberd stands upright in the fist)
k.cloth([Vector((-1.5 - 1.1 * sin(t * 2.6), GRIP - 7.4 - 8.5 * t, .4 * sin(t * 5))) for t in np.linspace(0, 1, 5)], [(1, 0, 0)] * 5, Mat("141648 1e2468 2c3690 3a48aa 4a5abc", "cloth", .06, .5), "ribbon", [.5, .9, 1.1, 1.25, 1.4], .12)
# head: crowned socket with the blue stone, a leaf point, two wings of broad feathers that lie over each other (ivory in front, periwinkle behind)
k.lathe([(S0 - 3, 1.2), (S0 - 2, 2.9), (S0 - .5, 3.4), (S0 + 2, 2.8), (S0 + 3.6, 3.3), (S0 + 4.6, 1.8)], au, "socket", 8)
for f in (1, -1): k.gem((0, S0 + 1.2, 3.0 * f), 1.5, Mat("3f7cff 8fc4ff f0f8ff", glow=("6fb0ff", 1)), f"core{f}", 1, (1, 1.3, .6))
def inlay(P, n): x, y = np.abs(P[:, 0]), P[:, 1]; yield (x < .75) & (y < S0 + 19), "e0ab3c", 0
k.blade([(S0 + y, -w, w) for y, w in ((3.5, 1.2), (7, 2.4), (11, 2.8), (17, 2.2), (22, 1.3), (27, .02))], .16, 1.15, Mat(STEEL, "steel", .06, .7, decal=inlay), "leaf", .34)
def shimmer(Q, m): x, y = Q[:, 0], Q[:, 1]; x = np.abs(x); yield (x > 1.1) & (x < 1.9) & (y % 4.2 < 2.4) & (y > 4.2) & (y < 13), "fffaf0", .2      # the shipped pale shimmer, as short strokes beside the light line
white, blue = Mat(IVORY, "wood", .0, .78, glow=("fff0d8", .14), decal=shimmer, local=True), Mat("4a52b0 6470d0 7f8cec 99a8fa b8c4ff", "wood", .0, .62)
light = Mat("ffe9a8 fffbe6", glow=("fff0b8", .9))
broad = lambda L, w: [(-w * .4, 0), (w * .4, 0), (w * .92, L * .4), (w, L * .68), (w * .55, L * .9), (0, L), (-w * .6, L * .9), (-w, L * .68), (-w * .92, L * .4)]
for s in (1, -1):
    for j, (a, L) in enumerate(((20, 16), (41, 16.4), (62, 15.6), (83, 14), (104, 12))):
        o = Vector((1.6 * s, S0 + 1.8, .95 + .42 * (j % 2))); R = (0, 0, -a * s); e = Vector((sin(rad(a)) * s, cos(rad(a)), 0)); k.prism(broad(L, 3.0), 0, .5, white, f"white{s}{j}", .18, o, R, density=1.5)
        k.box(o + e * L * .5 + Vector((0, 0, .55)), (.5, L * .62, .3), light, f"light{s}{j}", R)
    for j, (a, L) in enumerate(((30, 19), (51.5, 19), (72.5, 17.6), (94, 15.6), (113, 12.6))):
        o = Vector((1.6 * s, S0 + 1.8, -.75 - .42 * (j % 2))); R = (0, 0, -a * s); e = Vector((sin(rad(a)) * s, cos(rad(a)), 0)); k.prism(broad(L, 3.0), 0, .5, blue, f"blue{s}{j}", .18, o, R, density=1.5)
        for f in (1, -1): k.box(o + e * (L - 2.6) + Vector((0, 0, .55 * f)), (.5, 3.2, .3), au, f"quill{s}{j}{f}", R)
# the halo: it floats over the fans round the tip and turns slowly
C = Vector((0, S0 + 25.5, 0)); k.ring(8, .45, Mat("f3cb58 fff0a8 ffffff", glow=("ffd860", .8)), "halo", 20, 4, C, layer=3); k.orbit(3, C, (0, 0, 1), .6)
for i in range(6): a = rad(60 * i); k.shard(C + Vector((cos(a) * 8, sin(a) * 8, 0)), .9, 1.6, Mat("ffe28a ffffff", glow=("fff0b0", 1)), f"star{i}", (0, 0, 60 * i - 90), layer=3)
sc = 1 / 40 / .85; ys = [v.co.y for p in k.parts for v in p["bm"].verts if p["layer"] < 3]; d = (GRIP - min(ys)) * sc; o = .5 - d * cos(rad(45))
print(k.build(os.path.join(H, "..", "weapon"), (o, o, 45, sc), GRIP, ("FFFFFF", .08, .5, 1.0)))
# the same mesh as an openable file
out = os.path.join(H, "..", "weapon", "seraph_wing_halberd"); Q = [l.split() for l in open(out + ".txt") if l.startswith("q ")]; bpy.ops.wm.read_factory_settings(use_empty=True); bpy.context.preferences.filepaths.save_version = 0
for layer, tex in (("0", ""), ("2", "_glow"), ("3", "")):
    F = np.array([q[2:22] for q in Q if q[1] == layer], float).reshape(-1, 5); m = bpy.data.materials.new("layer" + layer); m.use_nodes = True; t = m.node_tree.nodes.new("ShaderNodeTexImage"); t.image = bpy.data.images.load(out + tex + ".png"); t.image.pack(); t.interpolation = "Closest"
    m.node_tree.links.new(t.outputs[0], m.node_tree.nodes["Principled BSDF"].inputs["Emission Color" if tex else "Base Color"]); m.node_tree.links.new(t.outputs[1], m.node_tree.nodes["Principled BSDF"].inputs["Alpha"])
    me = bpy.data.meshes.new("layer" + layer); me.from_pydata([tuple(v) for v in F[:, :3]], [], [tuple(range(i, i + 4)) for i in range(0, len(F), 4)]); uv = me.uv_layers.new(name="uv"); me.materials.append(m)
    for i, (u, v) in enumerate(F[:, 3:5]): uv.data[i].uv = (u / 128, 1 - v / 128)
    bpy.context.collection.objects.link(bpy.data.objects.new("layer" + layer, me))
bpy.ops.wm.save_as_mainfile(filepath=os.path.abspath(out + ".blend"), compress=True)
