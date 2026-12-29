"""Pictures of the clover grimoires exactly as the mod builds them: the vertices and textures come from DumpClover.java, the light is the game's (two fixed lamps and a floor of 0.4).
    python -B tools/grimoire_revamp/preview_clover.py DUMP_DIR OUT_DIR SIZE VIEW NAME...        VIEW: front | reader | onlooker | film
"""
import math
import os
import sys

import bpy
import numpy as np
from mathutils import Matrix, Vector

L0, L1 = Vector((.2, 1, -.7)).normalized(), Vector((-.2, 1, .7)).normalized()


def material(name, image, alpha, tint):
    m = bpy.data.materials.new(name); m.use_nodes = True
    nt = m.node_tree; nt.nodes.clear(); N = lambda t: nt.nodes.new("ShaderNode" + t)
    out, em, tr, mix, tex, col, mul, am = N("OutputMaterial"), N("Emission"), N("BsdfTransparent"), N("MixShader"), N("TexImage"), N("VertexColor"), N("MixRGB"), N("Math")
    tex.image, tex.interpolation, col.layer_name = image, "Closest" if not alpha == "HALO" else "Linear", "c"
    mul.blend_type, mul.inputs[0].default_value, am.operation = "MULTIPLY", 1, "MULTIPLY"
    nt.links.new(col.outputs[0], mul.inputs[2]); nt.links.new(mul.outputs[0], em.inputs[0])
    if name == "p": nt.links.new(tex.outputs[0], mul.inputs[1])
    elif alpha == "HALO": mul.inputs[1].default_value = (*tint, 1)
    else: nt.links.new(tex.outputs[0], mul.inputs[1])
    nt.links.new(tex.outputs[1], am.inputs[0]); nt.links.new(col.outputs[1], am.inputs[1])
    nt.links.new(am.outputs[0], mix.inputs[0]); nt.links.new(tr.outputs[0], mix.inputs[1]); nt.links.new(em.outputs[0], mix.inputs[2]); nt.links.new(mix.outputs[0], out.inputs[0])
    m.cycles.emission_sampling = "NONE"
    return m


def load(path):
    layers, glow = {}, (1, 1, 1)
    for line in open(path):
        t = line.split()
        if t[0] == "glow": glow = tuple((int(t[1][i:i + 2], 16) / 255) ** 2.2 for i in (0, 2, 4)); continue
        layers.setdefault(t[0], []).append([float(x) for x in t[1:]])
    return layers, glow


def obj(name, rows, mat, rot, light):
    a = np.array(rows, "f4"); n = len(a) // 4
    me = bpy.data.meshes.new(name)
    me.from_pydata([tuple(v) for v in a[:, :3]], [], [(4 * i, 4 * i + 1, 4 * i + 2, 4 * i + 3) for i in range(n)])
    uv, c = me.uv_layers.new(), me.color_attributes.new("c", "FLOAT_COLOR", "CORNER")
    uvs = a[:, 3:5].copy(); uvs[:, 1] = 1 - uvs[:, 1]
    uv.data.foreach_set("uv", uvs.ravel())
    col = np.ones((4 * n, 4), "f4"); col[:, 3] = a[:, 5]
    if light:
        for i in range(n):
            nn = Vector(a[4 * i, 6:9])
            nn = (rot @ nn).normalized() if nn.length > 1e-9 else Vector((0, 0, 1))
            col[4 * i:4 * i + 4, :3] = min(1, .4 + .6 * (max(0, nn.dot(L0)) + max(0, nn.dot(L1)))) ** 2.2
    c.data.foreach_set("color", col.ravel()); me.materials.append(mat)
    o = bpy.data.objects.new(name, me); bpy.context.scene.collection.objects.link(o)
    return o


def shot(dump, book, frame, out, size, view, t=0.0):
    bpy.ops.wm.read_factory_settings(use_empty=True)
    sc = bpy.context.scene; sc.render.engine = "CYCLES"; sc.cycles.samples, sc.cycles.use_denoising, sc.cycles.max_bounces, sc.cycles.transparent_max_bounces = (6 if view == "film" else 16), False, 0, 40
    sc.render.resolution_x = sc.render.resolution_y = size; sc.view_settings.view_transform = "Standard"
    sc.world = bpy.data.worlds.new("w"); sc.world.use_nodes = True; bg = sc.world.node_tree.nodes["Background"]; bg.inputs[0].default_value, bg.inputs[1].default_value = tuple(float(c) for c in os.environ.get('SKY', '.013,.011,.022').split(',')) + (1,), 1
    layers, glow = load(os.path.join(dump, frame + ".txt"))
    tex = bpy.data.images.load(os.path.join(dump, book + ".png"))
    e = lambda x: max(0, min(1, x)) ** 2 * (3 - 2 * max(0, min(1, x)))
    if view == "film":
        o = e((t - 40) / 15) - e((t - 118) / 12)
        yaw, pitch, wide, shift = (-28 + 360 * e((t - 2) / 36)) * (1 - e((t - 40) / 15)) + 180 * e((t - 40) / 15) if t < 118 else 180 - 208 * e((t - 118) / 12), 12 + 10 * o, 21 + 9 * o, 0
    else: yaw, pitch, wide = {"front": (-28, 12, 18.5), "reader": (180, 24, 30), "onlooker": (24, 10, 30)}[view]
    rot = Matrix.Rotation(math.radians(pitch), 4, "X") @ Matrix.Rotation(math.radians(yaw), 4, "Y")
    mats = {"BOOK": material("b", tex, "BOOK", glow), "LIGHT": material("l", tex, "LIGHT", glow), "HALO": None}
    if "HALO" in layers:
        halo = bpy.data.images.load(os.path.abspath("src/main/resources/assets/anime_multiverse/textures/entity/grimoire_aura.png"))
        mats["HALO"] = material("h", halo, "HALO", glow)
    A = "src/main/resources/assets/anime_multiverse/textures/entity/"
    for l, pic, c in (("STAR", "weapon/ex_singularity_star.png", tuple(.65 * g + .35 for g in glow)), ("SMOKE", "grimoire_aura.png", (.0024, .0012, .0037)), ("EMBER", "grimoire_aura.png", glow)):
        if l in layers: mats[l] = material(l, bpy.data.images.load(os.path.abspath(A + pic)), "HALO", c)
    sharp = os.path.join(dump, book + "_pages.png")            # NAME_pages.png beside the dump: the two pages in full sharpness, laid over the sheet's
    if os.path.exists(sharp):
        on = lambda q: all(p[3] < 192.5 / 256 and 159.5 / 608 < p[4] < 288.5 / 608 for p in q)
        rows, keep, page = layers["BOOK"], [], []
        for i in range(0, len(rows), 4): (page if on(rows[i:i + 4]) else keep).extend(rows[i:i + 4])
        layers["BOOK"], layers["PAGE"] = keep, [p[:3] + [p[3] * 256 / 192, (p[4] * 608 - 160) / 128] + p[5:] for p in page]
        mats["PAGE"] = material("p", bpy.data.images.load(sharp), "HALO", (1, 1, 1))
    for l, rows in layers.items():
        ob = obj(l, rows, mats[l], rot.to_3x3(), l in ("BOOK", "PAGE")); ob.matrix_world = rot @ Matrix.Translation((-8, -8, -8))
    cam = bpy.data.objects.new("cam", bpy.data.cameras.new("cam")); sc.collection.objects.link(cam); sc.camera = cam
    cam.location, cam.data.type, cam.data.ortho_scale, cam.data.clip_end = (0, 0, 60), "ORTHO", wide, 200
    sc.render.filepath = os.path.join(out, frame + "_" + view + ".png"); bpy.ops.render.render(write_still=True)


if __name__ == "__main__":
    dump, out, size, view = sys.argv[1:5]; os.makedirs(out, exist_ok=True)
    for b in sys.argv[5:]:
        if view == "film":
            b, a, z = b.split(":")
            for f in range(int(a), int(z)): shot(dump, b, "%s_%03d" % (b, f), out, int(size), view, f)
        else: shot(dump, b.removesuffix("o") if view != "front" else b, b, out, int(size), view)
