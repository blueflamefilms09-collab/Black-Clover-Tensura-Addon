"""Offline preview renders (Blender Cycles, NOT in-game) of weapon mesh files in the mod's own format, drawn by the rules of client/WeaponRenderer + WeaponUpgrade:
layer 0 cutout, layer 2 additive full bright (RenderType.eyes: back faces culled), layer 3+ `orbit` groups turned about their axis (cutout + additive glow), the vanilla
item shading formula, and the vanilla / WeaponGrip hand transforms on a vanilla player figure. BEFORE reads the shipped files under src/ (read only), AFTER reads export/.

    python render.py            (needs bpy 5.x, numpy, pillow)
"""
import json, math, os, sys
import bpy, numpy as np
from mathutils import Matrix, Vector
from PIL import Image, ImageDraw
HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.abspath(os.path.join(HERE, *[".."] * 6))
sys.path.insert(0, os.path.join(ROOT, "tools", "weapon_grip"))
import grip_lib as G
A = os.path.join(ROOT, "src", "main", "resources", "assets", "anime_multiverse")
TMP = os.environ.get("RENDER_TMP") or sys.exit("set RENDER_TMP to a scratch directory")
SRC = {"before": (lambda i: os.path.join(A, "weapon_meshes_sz" if i == "rimefang_dagger" else "weapon_meshes", i + ".txt"), os.path.join(A, "textures", "entity", "weapon")),
       "after": (lambda i: os.path.join(HERE, "export", "weapon_meshes", i + ".txt"), os.path.join(HERE, "export", "textures"))}


def read(path):
    """-> dict(place, glow, orbits, gripxyz, grip, quads=[(layer, pts4x3, uv4x2, n)])"""
    m = dict(place=None, glow=None, orbits={}, gripxyz=None, grip=None, quads=[])
    for line in open(path):
        v = line.split()
        if not v: continue
        if v[0] == "place": m["place"] = [float(x) for x in v[1:]]
        elif v[0] == "glow": m["glow"] = (float(v[3]) + float(v[4])) / 2
        elif v[0] == "grip": m["grip"] = float(v[1])
        elif v[0] == "gripxyz": m["gripxyz"] = [float(x) for x in v[1:]]
        elif v[0] == "orbit": m["orbits"][int(v[1])] = [float(x) for x in v[2:]]
        elif v[0] == "q":
            a = np.array([float(x) for x in v[2:22]]).reshape(4, 5)
            m["quads"].append((int(v[1]), a[:, :3], a[:, 3:], np.array([float(x) for x in v[22:25]])))
    return m


def img_mat(path, mode, strength=1.0):
    key = mode + path + str(strength)
    if key in bpy.data.materials: return bpy.data.materials[key]
    m = bpy.data.materials.new(key); m.use_nodes = True; nt = m.node_tree; nt.nodes.clear()
    L = nt.links.new; N = nt.nodes.new
    t = N("ShaderNodeTexImage"); t.image = bpy.data.images.load(path, check_existing=True); t.interpolation = "Closest"; t.extension = "EXTEND"
    t.image.colorspace_settings.name = "Non-Color"; t.image.alpha_mode = "CHANNEL_PACKED"          # the game blends the raw sRGB numbers, so everything here stays in them (view transform Raw)
    e, tr, geo, out = N("ShaderNodeEmission"), N("ShaderNodeBsdfTransparent"), N("ShaderNodeNewGeometry"), N("ShaderNodeOutputMaterial")
    a = N("ShaderNodeAttribute"); a.attribute_name = "shade"
    mul = N("ShaderNodeVectorMath"); mul.operation = "SCALE"; L(t.outputs["Color"], mul.inputs[0])
    L(mul.outputs[0], e.inputs["Color"])
    front = N("ShaderNodeMath"); front.operation = "SUBTRACT"; front.inputs[0].default_value = 1; L(geo.outputs["Backfacing"], front.inputs[1])
    if mode == "cutout":
        L(a.outputs["Fac"], mul.inputs["Scale"])
        gt = N("ShaderNodeMath"); gt.operation = "GREATER_THAN"; gt.inputs[1].default_value = 0.1; L(t.outputs["Alpha"], gt.inputs[0])
        f = N("ShaderNodeMath"); f.operation = "MULTIPLY"; L(gt.outputs[0], f.inputs[0]); L(front.outputs[0], f.inputs[1])
        mix = N("ShaderNodeMixShader"); L(f.outputs[0], mix.inputs[0]); L(tr.outputs[0], mix.inputs[1]); L(e.outputs[0], mix.inputs[2]); L(mix.outputs[0], out.inputs[0])
    else:
        k = N("ShaderNodeMath"); k.operation = "MULTIPLY"; k.inputs[1].default_value = strength; L(front.outputs[0], k.inputs[0])
        L(k.outputs[0], mul.inputs["Scale"])
        add = N("ShaderNodeAddShader"); L(tr.outputs[0], add.inputs[0]); L(e.outputs[0], add.inputs[1]); L(add.outputs[0], out.inputs[0])
    return m


L1, L2 = np.array([0.2, 1.0, -0.7]), np.array([-0.2, 1.0, 0.7]); L1 /= np.linalg.norm(L1); L2 /= np.linalg.norm(L2)


def add_quads(quads, M, mat, push=0.0, lit=True):
    """quads [(pts, uv, n)] through the 4x4 M into the scene (game axes x right, y up, z toward the viewer = Blender x, z, -y)."""
    vs, fs, uvs, sh = [], [], [], []
    R = M[:3, :3]
    for pts, uv, n in quads:
        p = np.c_[pts, np.ones(4)] @ M.T; nn = R @ n; nn /= np.linalg.norm(nn) or 1
        keep = [0, 1, 2, 3]
        for a in range(4):                                   # triangles are stored as quads with a doubled corner
            if a in keep and np.allclose(pts[a], pts[(a + 1) % 4], atol=1e-5) and len(keep) == 4: keep.remove(a)
        b = len(vs); g = np.cross(p[keep[1], :3] - p[keep[0], :3], p[keep[2], :3] - p[keep[0], :3])
        g = g / (np.linalg.norm(g) or 1)
        for a in keep:
            q = p[a, :3] + g * push; vs.append((q[0], -q[2], q[1])); uvs.append((uv[a, 0], 1 - uv[a, 1]))
        fs.append(tuple(range(b, len(vs)))); sh.append(min(1, 0.4 + 0.6 * (max(0, nn @ L1) + max(0, nn @ L2))) if lit else 1)
    if not fs: return
    me = bpy.data.meshes.new("m"); me.from_pydata(vs, [], fs); me.materials.append(mat)
    u = me.uv_layers.new(name="uv"); u.data.foreach_set("uv", np.array(uvs, np.float32).ravel())
    at = me.attributes.new("shade", "FLOAT", "FACE"); at.data.foreach_set("value", sh)
    bpy.context.scene.collection.objects.link(bpy.data.objects.new("m", me))


def T(x, y, z): m = np.eye(4); m[:3, 3] = x, y, z; return m
def S(s): return np.diag([s, s, s, 1.0])
def R(ax, deg): return np.array(Matrix.Rotation(math.radians(deg), 4, ax if isinstance(ax, str) else Vector(ax)))


def weapon(when, item, M, time=0.0, glow=True):
    """Adds a weapon whose item-unit-cube frame is M @ (cube point)."""
    path, tex = SRC[when]; m = read(path(item)); ox, oy, ang, sc, ymin = m["place"]
    M = M @ T(ox, oy, .5) @ R("Z", ang - 90) @ S(sc) @ T(0, -ymin, 0)
    skin = img_mat(os.path.join(tex, item + ".png"), "cutout"); gl = img_mat(os.path.join(tex, item + "_glow.png"), "add", m["glow"] or 1)
    pick = lambda L: [(p, uv / 128, n) for (ly, p, uv, n) in m["quads"] if ly == L]
    add_quads(pick(0), M, skin)
    if glow: add_quads(pick(2), M, gl, 4e-4)
    for L, o in m["orbits"].items():
        O = M @ T(*o[:3]) @ R(o[3:6], o[7] + o[6] * time) @ T(-o[0], -o[1], -o[2])
        add_quads(pick(L), O, skin)
        if o[8] and glow: add_quads(pick(L), O, gl, 4e-4)
    return m, M


CLS = G.classes(); FRAC = json.load(open(os.path.join(A, "weapon_grips.json"))).get("fractions", {})


def grip_shift(when, item, ctx):
    """(mesh, display entry, grip point) through tools/weapon_grip/grip_lib.py, the Python twin of the game's GripFinder."""
    js = os.path.join(HERE, "export", "models", "item", item + ".json")
    place, directive, xyz, body = G.load_mesh(SRC[when][0](item)); cls = CLS["weapons"][item]
    g = G.grip_point(body, cls, CLS["classes"][cls]["grip"], FRAC.get(item), directive, xyz)
    return place, G.read_display(json.load(open(js if when == "after" and os.path.exists(js) else os.path.join(A, "models", "item", item + ".json"))), ctx), g[:3], G.body_box(body)


def disp_matrix(d, left):
    r, t, s = d
    if left: r = [r[0], -r[1], -r[2]]; t = [-t[0], t[1], t[2]]
    return T(*[x / 16 for x in t]) @ R("X", r[0]) @ R("Y", r[1]) @ R("Z", r[2]) @ S(s) @ T(-.5, -.5, -.5)


def box(x, y, z, w, h, d, u, v, inflate=0.0, mirror=False):
    """A vanilla ModelPart cube (px, y down) as quads with 64x64 skin UVs."""
    a, b, c = x - inflate, y - inflate, z - inflate; X, Y, Z = x + w + inflate, y + h + inflate, z + d + inflate
    f = [([(a, b, c), (X, b, c), (X, Y, c), (a, Y, c)], (u + d, v + d, w, h), (0, 0, -1)), ([(X, b, Z), (a, b, Z), (a, Y, Z), (X, Y, Z)], (u + 2 * d + w, v + d, w, h), (0, 0, 1)),
         ([(a, b, Z), (a, b, c), (a, Y, c), (a, Y, Z)], (u, v + d, d, h), (-1, 0, 0)), ([(X, b, c), (X, b, Z), (X, Y, Z), (X, Y, c)], (u + d + w, v + d, d, h), (1, 0, 0)),
         ([(a, b, Z), (X, b, Z), (X, b, c), (a, b, c)], (u + d, v, w, d), (0, -1, 0)), ([(a, Y, c), (X, Y, c), (X, Y, Z), (a, Y, Z)], (u + d + w, v, w, d), (0, 1, 0))]
    out = []
    for p, (U, V, W, H), n in f:
        uv = np.array([(U, V), (U + W, V), (U + W, V + H), (U, V + H)], float) / 64
        p = np.array(p, float) / 16
        if np.cross(p[1] - p[0], p[2] - p[0]) @ np.array(n) < 0: p, uv = p[::-1], uv[::-1]
        out.append((p, uv, np.array(n, float)))
    return out


def figure(when, item, both, pose=(-18, 0, -18), slim=False, skin="winterfang", time=0.0, armz=(4, 4)):
    """The vanilla player model holding the weapon the vanilla way (ItemInHandLayer). pose = right arm x, z, left arm x (degrees)."""
    W = np.diag([-1.0, -1.0, 1.0, 1.0]); W = R("Y", 180) @ T(0, 1.501, 0) @ W           # model space (y down) -> world, facing the camera
    sk = img_mat(os.path.join(ROOT, "docs/owner/art/npc_skins", skin, "skin.png"), "cutout"); aw = 3 if slim else 4
    add_quads(box(-4, -8, -4, 8, 8, 8, 0, 0) + box(-4, -8, -4, 8, 8, 8, 32, 0, .5) + box(-4, 0, -2, 8, 12, 4, 16, 16) + box(-4, 0, -2, 8, 12, 4, 16, 32, .25), W, sk)
    for (px, u1, v1, u2, v2) in ((-1.9, 0, 16, 0, 32), (1.9, 16, 48, 0, 48)):
        add_quads(box(-2, 0, -2, 4, 12, 4, u1, v1) + box(-2, 0, -2, 4, 12, 4, u2, v2, .25), W @ T(px / 16, 12 / 16, 0), sk)
    for left in (False, True):
        sx = 1 if left else -1
        rot = R("Z", -sx * armz[left]) @ R("X", pose[2] if left else pose[0])
        arm = W @ T(sx * 5 / 16, (2.5 if slim else 2) / 16, 0) @ rot
        x0 = -1 if left else (-2 if slim else -3)
        add_quads(box(x0, -2, -2, aw, 12, 4, *((32, 48) if left else (40, 16))) + box(x0, -2, -2, aw, 12, 4, *((48, 48) if left else (40, 32)), .25), arm, sk)
        if left and not both: continue
        place, d, g, _ = grip_shift(when, item, "thirdperson_lefthand" if left else "thirdperson_righthand")
        hand = W @ T((sx * 5 - (sx * .5 if slim else 0)) / 16, (2.5 if slim else 2) / 16, 0) @ rot
        hold = hand @ R("X", -90) @ R("Y", 180) @ T(-sx / 16, .125, -.625)
        M = hold @ disp_matrix(d, left) @ T(*G.shift_for(place, g, G.hand_point(*d, left))); weapon(when, item, M, time)
        if not left: at = (M @ np.array([*G.cube_point(place, *g), 1]))[:3]
    return at                                                                       # where the right fist holds it, in the world


def reset(bg):
    bpy.ops.wm.read_factory_settings(use_empty=True); s = bpy.context.scene
    s.render.engine = "CYCLES"; s.cycles.device = "CPU"; s.cycles.samples = 12; s.cycles.use_denoising = False; s.cycles.max_bounces = 2; s.cycles.transparent_max_bounces = 128
    s.cycles.pixel_filter_type = "BOX"; s.cycles.filter_width = 1.0; s.view_settings.view_transform = "Raw"
    s.display_settings.display_device = "sRGB"
    w = bpy.data.worlds.new("w"); s.world = w; w.use_nodes = True; w.node_tree.nodes["Background"].inputs[0].default_value = (*[c / 255 for c in bg], 1)


def shoot(size, target, yaw=0, pitch=0, height=None, fov=None, dist=6, cam=None):
    s = bpy.context.scene; c = bpy.data.cameras.new("c"); o = bpy.data.objects.new("c", c); s.collection.objects.link(o); s.camera = o
    s.render.resolution_x, s.render.resolution_y = size; c.clip_start = .01; c.sensor_fit = "VERTICAL"
    if fov: c.angle = math.radians(fov)
    else: c.type = "ORTHO"; c.ortho_scale = height
    if cam is None:
        y, p = math.radians(yaw), math.radians(pitch); t = Vector((target[0], -target[2], target[1]))
        d = Vector((math.sin(y) * math.cos(p), -math.cos(y) * math.cos(p), math.sin(p))); o.location = t + d * dist; o.rotation_euler = d.to_track_quat("Z", "Y").to_euler()
    else: o.location = (0, 0, 0); o.rotation_euler = (math.pi / 2, 0, 0)
    s.render.filepath = os.path.join(TMP, "shot.png"); s.render.image_settings.file_format = "PNG"
    bpy.ops.render.render(write_still=True); return Image.open(s.render.filepath).convert("RGB")


DARK, MID = (38, 40, 54), (92, 104, 120)
LEN = {"rimefang_dagger": .95, "starless_orrery": 2.35}


def upright(when, item, size, yaw=0, pitch=0, bg=DARK, zoom=None, time=0.0):
    """The weapon standing up, drawn at its true size in the world (both rows share one scale)."""
    reset(bg); m = read(SRC[when][0](item)); ox, oy, ang, sc, ymin = m["place"]
    weapon(when, item, np.linalg.inv(T(ox, oy, .5) @ R("Z", ang - 90)), time)
    h, c = zoom or (LEN[item] * 1.06, LEN[item] / 2 - .0); return shoot(size, (0, c, 0), yaw, pitch, h)


def held(when, item, size, yaw, **k):
    reset(MID); h, cy, cz = k.pop("frame", (2.6, 1.05, 0)); close = k.pop("close", None); at = figure(when, item, item == "rimefang_dagger", **k); print(when, item, "fist at", np.round(at, 4))
    if close: return shoot(size, at + np.array([0, .05, 0]), yaw, 15, close)
    return shoot(size, (0, cy, cz), yaw, 8, h)


def first(when, item, size, time=0.0):
    """First person at rest: camera at the origin, the hand where ItemInHandRenderer puts it, WeaponGrip's first-person shift. (The bare arm is not drawn with an item, as in vanilla.)"""
    reset(MID)
    for left in ((False, True) if item == "rimefang_dagger" else (False,)):
        place, d, g, bx = grip_shift(when, item, "firstperson_lefthand" if left else "firstperson_righthand")
        s = np.array(G.shift_for(place, g, G.fp_target(d, left)))
        weapon(when, item, T(-.56 if left else .56, -.52, -.72) @ disp_matrix(d, left) @ T(*(s * G.fp_share(place, bx, s, d, left))), time)
    return shoot(size, None, fov=70, cam=1)


def sheet(rows, titles, labels, path, note):
    w = sum(i.width for i in rows[0]) + 8 * (len(rows[0]) + 1); H = sum(r[0].height + 26 for r in rows) + 40
    im = Image.new("RGB", (w, H), (20, 21, 28)); d = ImageDraw.Draw(im); y = 4
    for r, lab in zip(rows, labels):
        x = 8
        for i, t in zip(r, titles): d.text((x + 2, y + 5), lab + " - " + t, fill=(230, 220, 170)); im.paste(i, (x, y + 20)); x += i.width + 8
        y += r[0].height + 26
    d.text((10, H - 24), note, fill=(150, 155, 170)); im.save(path, optimize=True)


NOTE = "Offline Blender (Cycles) render of the mesh files by the renderer's own rules. NOT an in-game screenshot."
if __name__ == "__main__":
    only = sys.argv[1:]
    for item, name, skin, slim in (("rimefang_dagger", "rimefang", "winterfang", False), ("starless_orrery", "orrery", "hollow_star", True)):
        if only and name not in only and not any(o in ("before", "after") for o in only): continue
        whens = [w for w in ("before", "after") if (w in only or not {"before", "after"} & set(only)) and os.path.exists(SRC[w][0](item))]
        dag = item == "rimefang_dagger"; sz = (300, 640) if dag else (330, 800)
        rows = [[upright(w, item, sz), upright(w, item, sz, 35, 12, time=9), upright(w, item, sz, 90, time=20)] for w in whens]
        sheet(rows, ["front", "three-quarter", "side"], [w.upper() for w in whens], os.path.join(HERE, name + ("_before_after.png" if len(whens) > 1 else "_%s.png" % whens[0])), NOTE)
        fr = (2.4, 1.05, .35) if dag else (3.0, 1.15, .6); k = dict(skin=skin, slim=slim)
        rows = [[held(w, item, (400, 620), 0, **k), held(w, item, (620, 620), -52, pose=(-60, 0, -35), time=12, frame=fr, **k), held(w, item, (620, 620), -90, time=25, frame=fr, **k), held(w, item, (620, 620), -70, pose=(-60, 0, -18), close=1.05 if dag else 1.2, time=12, **k), first(w, item, (1100, 620))] for w in whens]
        sheet(rows, ["held, front", "held, arm raised", "held, side", "close: the fist on the grip", "first person"], [w.upper() for w in whens], os.path.join(HERE, name + ("_in_hand_before_after.png" if len(whens) > 1 else "_in_hand_%s.png" % whens[0])), NOTE)
