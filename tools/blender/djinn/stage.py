"""Shared Blender stage for the Djinn rework previews: a player-shaped body, the piece placement of DjinnArmorLayer, lights, camera. Offline preview, not the game.

Model space is the player model's: pixels, y down, -z the front. conv() turns it into Blender's z up."""
import math
import os

import bpy
from mathutils import Matrix, Vector

ROOT = os.path.normpath(os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", ".."))
ASSETS = os.path.join(ROOT, "src", "main", "resources", "assets", "anime_multiverse")
C = Matrix(((1, 0, 0, 0), (0, 0, 1, 0), (0, -1, 0, 0), (0, 0, 0, 1)))            # model space -> Blender
CI = C.inverted()


def T(x, y, z): return Matrix.Translation((x, y, z))
def R(axis, deg): return Matrix.Rotation(math.radians(deg), 4, axis)
def S(k): return Matrix.Scale(k, 4)


def reset(w=640, h=720, fps=30):
    bpy.ops.wm.read_factory_settings(use_empty=True)
    s = bpy.context.scene
    s.render.engine = "BLENDER_EEVEE"
    s.render.resolution_x, s.render.resolution_y, s.render.fps = w, h, fps
    s.eevee.taa_render_samples = 8
    s.view_settings.view_transform = "Standard"
    world = bpy.data.worlds.new("w")
    s.world = world
    world.use_nodes = True
    world.node_tree.nodes["Background"].inputs[0].default_value = (0.05, 0.055, 0.075, 1)
    world.node_tree.nodes["Background"].inputs[1].default_value = 1.0
    return s


def material(name, image=None, rgb=(1, 1, 1), additive=False, strength=1.0):
    """Cutout pixel texture shaded by two fixed lights like Minecraft's entity shader, or an additive glow. The object colour's alpha fades it, its rgb adds a white-hot tint."""
    m = bpy.data.materials.new(name)
    m.use_nodes = True
    n, l = m.node_tree.nodes, m.node_tree.links
    n.clear()
    out = n.new("ShaderNodeOutputMaterial")
    info = n.new("ShaderNodeObjectInfo")
    if image is not None:
        tex = n.new("ShaderNodeTexImage")
        tex.image, tex.interpolation = image, "Closest"
        col, alp = tex.outputs[0], tex.outputs[1]
    else:
        c = n.new("ShaderNodeRGB")
        c.outputs[0].default_value = (*rgb, 1)
        col, alp = c.outputs[0], None
    em = n.new("ShaderNodeEmission")
    tr = n.new("ShaderNodeBsdfTransparent")
    if additive:
        mul = n.new("ShaderNodeMix"); mul.data_type = "RGBA"; mul.blend_type = "MULTIPLY"; mul.inputs[0].default_value = 1
        l.new(col, mul.inputs[6]); l.new(info.outputs["Color"], mul.inputs[7])
        l.new(mul.outputs[2], em.inputs[0])
        k = n.new("ShaderNodeMath"); k.operation = "MULTIPLY"; k.inputs[1].default_value = strength
        l.new(info.outputs["Alpha"], k.inputs[0]); l.new(k.outputs[0], em.inputs[1])
        add = n.new("ShaderNodeAddShader")
        l.new(em.outputs[0], add.inputs[0]); l.new(tr.outputs[0], add.inputs[1]); l.new(add.outputs[0], out.inputs[0])
    else:
        geo = n.new("ShaderNodeNewGeometry")
        lit = None
        for d in ((0.2, -0.7, 1.0), (-0.2, 0.7, 1.0)):
            v = Vector(d).normalized()
            dot = n.new("ShaderNodeVectorMath"); dot.operation = "DOT_PRODUCT"; dot.inputs[1].default_value = v
            l.new(geo.outputs["Normal"], dot.inputs[0])
            mx = n.new("ShaderNodeMath"); mx.operation = "MAXIMUM"; mx.inputs[1].default_value = 0
            l.new(dot.outputs["Value"], mx.inputs[0])
            if lit is None: lit = mx
            else:
                a = n.new("ShaderNodeMath"); a.operation = "MULTIPLY_ADD"; a.inputs[1].default_value = 1
                l.new(lit.outputs[0], a.inputs[0]); l.new(mx.outputs[0], a.inputs[2]); lit = a
        sh = n.new("ShaderNodeMath"); sh.operation = "MULTIPLY_ADD"; sh.inputs[1].default_value = 0.6; sh.inputs[2].default_value = 0.42; sh.use_clamp = True
        l.new(lit.outputs[0], sh.inputs[0]); l.new(sh.outputs[0], em.inputs[1])
        tint = n.new("ShaderNodeMix"); tint.data_type = "RGBA"; tint.blend_type = "ADD"; tint.inputs[0].default_value = 1
        l.new(col, tint.inputs[6]); l.new(info.outputs["Color"], tint.inputs[7])
        l.new(tint.outputs[2], em.inputs[0])
        a2 = n.new("ShaderNodeMath"); a2.operation = "MULTIPLY"; a2.inputs[1].default_value = 1
        l.new(info.outputs["Alpha"], a2.inputs[0])
        if alp is not None:
            st = n.new("ShaderNodeMath"); st.operation = "GREATER_THAN"; st.inputs[1].default_value = 0.1
            l.new(alp, st.inputs[0]); l.new(st.outputs[0], a2.inputs[1])
        mix = n.new("ShaderNodeMixShader")
        l.new(a2.outputs[0], mix.inputs[0]); l.new(tr.outputs[0], mix.inputs[1]); l.new(em.outputs[0], mix.inputs[2]); l.new(mix.outputs[0], out.inputs[0])
    m.surface_render_method = "BLENDED" if additive else "DITHERED"
    return m


def quad_object(name, quads, mat):
    """quads: lists of four (x, y, z, u, v) in model space, v down."""
    me = bpy.data.meshes.new(name)
    verts, faces, uvs = [], [], []
    for q in quads:
        b = len(verts)
        for x, y, z, u, v in q:
            verts.append((x, y, z)); uvs.append((u, 1 - v))
        faces.append((b, b + 1, b + 2, b + 3))
    me.from_pydata(verts, [], faces)
    uv = me.uv_layers.new(name="uv")
    for i, c in enumerate(uvs): uv.data[i].uv = c
    me.materials.append(mat)
    o = bpy.data.objects.new(name, me)
    o.color = (0, 0, 0, 1) if mat.surface_render_method != "BLENDED" else (1, 1, 1, 1)
    bpy.context.scene.collection.objects.link(o)
    o.rotation_mode = "QUATERNION"
    return o


def load_piece(set_dir, piece, body_mat, glow_mat, root=ASSETS):
    p = os.path.join(root, "djinn", set_dir, piece + ".txt")
    if not os.path.exists(p): return []
    layers = {0: [], 2: []}
    for line in open(p, encoding="utf8"):
        if not line.startswith("qn "): continue
        v = line.split()
        f = list(map(float, v[2:]))
        if int(v[1]) in layers: layers[int(v[1])].append([(f[k], f[k + 1], f[k + 2], f[k + 3] / 128, f[k + 4] / 128) for k in range(0, 32, 8)])
    return [quad_object(f"{set_dir}_{piece}_{k}", q, m) for k, q, m in ((0, layers[0], body_mat), (2, layers[2], glow_mat)) if q]


def load_weapon(djinn, k, new=None):
    """The Djinn's own weapon from the resources, or the remade one from the folder `new` (grip at the origin, tip towards +y), scaled by k, body and glow skins."""
    name, qs, gs = "djinn_weapon_" + djinn, [], []
    for line in open(os.path.join(new or os.path.join(ASSETS, "weapon_meshes"), name + ".txt"), encoding="utf8"):
        t = line.split()
        if t[0] not in ("q", "qn"): continue
        f, n = list(map(float, t[2:])), 8 if t[0] == "qn" else 5                      # qn: a normal per corner; q: one for the quad
        (gs if new and t[1] == "2" else qs).append([(f[i] * k, f[i + 1] * k, f[i + 2] * k, f[i + 3] / 128, f[i + 4] / 128) for i in range(0, 4 * n, n)])
    img = lambda s: bpy.data.images.load(os.path.join(new or os.path.join(ASSETS, "textures", "entity", "weapon"), name + s + ".png"))
    return [quad_object("weapon_0", qs, material("wb", img(""))), quad_object("weapon_2", gs or qs, material("wg", img("_glow"), additive=True, strength=.55))]


PIVOT = {"head": (0, 0, 0), "body": (0, 0, 0), "armR": (-5, 2, 0), "armL": (5, 2, 0), "legR": (-1.9, 12, 0), "legL": (1.9, 12, 0)}
LIMBS = {"head": (-4, -8, -4, 4, 0, 4), "body": (-4, 0, -2, 4, 12, 2), "armR": (-3, -2, -2, 1, 10, 2), "armL": (-1, -2, -2, 3, 10, 2), "legR": (-2, 0, -2, 2, 12, 2), "legL": (-2, 0, -2, 2, 12, 2)}
# piece: limb, phase it belongs to, delay, the side it flies in from (DjinnArmorLayer.render)
PLACE = {"crest": ("head", 2, 0, (0, -8, -8)), "helm": ("head", 3, 0, (0, -16, 0)), "horn_l": ("head", 3, 3, (6, -12, 0)), "horn_r": ("head", 3, 3, (-6, -12, 0)), "ears": ("head", 3, 4, (0, -5, 0)),
         "chest": ("body", 3, 2, (0, 0, -14)), "belt": ("body", 3, 5, (0, 10, -8)), "pauldron_r": ("armR", 2, 1, (-14, -4, 0)), "vambrace_r": ("armR", 2, 2, (-12, 2, -6)),
         "gauntlet_r": ("armR", 2, 3, (-10, 8, -6)), "pauldron_l": ("armL", 3, 3, (14, -4, 0)), "vambrace_l": ("armL", 3, 4, (12, 2, -6)), "gauntlet_l": ("armL", 3, 5, (10, 8, -6)),
         "greave_r": ("legR", 3, 6, (-3, 14, -6)), "greave_l": ("legL", 3, 7, (3, 14, -6))}


def pose(limb, t, raise_arm=0.0):
    """The limb's matrix in model space at t ticks: a slow idle, the main arm up by raise_arm."""
    m = T(*PIVOT[limb])
    if limb == "armR": m = m @ R("Z", 3 + math.sin(t * .09) * 1.5 - 20 * raise_arm) @ R("X", -165 * raise_arm + math.sin(t * .067) * 2)
    if limb == "armL": m = m @ R("Z", -3 - math.sin(t * .09) * 1.5) @ R("X", -math.sin(t * .067) * 2)
    if limb == "head": m = m @ R("X", -14 * raise_arm)
    return m


def put(o, m, frame, scale=1.0, alpha=1.0, tint=(0, 0, 0), additive=False):
    loc, rot, sc = (C @ m).decompose()
    o.location, o.rotation_quaternion, o.scale = loc, rot, sc * max(scale, 1e-4)
    o.color = (*tint, alpha) if not additive else (1, 1, 1, alpha)
    for p in ("location", "rotation_quaternion", "scale", "color"): o.keyframe_insert(p, frame=frame)


def camera(dist=95, height=15, target_z=-7, yaw=28, lens=60):
    cam = bpy.data.objects.new("cam", bpy.data.cameras.new("cam"))
    cam.data.lens = lens
    a = math.radians(yaw)
    cam.location = (math.sin(a) * -dist, -math.cos(a) * dist, target_z + height)
    d = Vector((0, 0, target_z)) - cam.location
    cam.rotation_euler = d.to_track_quat("-Z", "Y").to_euler()
    bpy.context.scene.collection.objects.link(cam)
    bpy.context.scene.camera = cam
    return cam
