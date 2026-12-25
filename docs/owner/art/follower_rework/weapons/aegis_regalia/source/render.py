"""Offline before / after renders (Blender Cycles) of the mod-format files: <python with bpy> render.py <weapon> <view | +view (after only)> ...   -> ../renders;   render.py sheets   -> ../*_sheet.png
Every picture is drawn from mesh text files and skins, the shipped ones (before) and ../model (after), with the game's own flat two-light formula, cutout and
alpha-weighted additive blending in sRGB space, and the same hand transforms as the renderer's. Not a screenshot of the game: no fog, shaders, armour pose or animation."""
import json, math, os, sys, tempfile
import bpy
import numpy as np
from PIL import Image, ImageDraw, ImageFont
HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.abspath(os.path.join(HERE, *[".."] * 7))
A = os.path.join(ROOT, "src/main/resources/assets/anime_multiverse")
sys.path[:0] = [os.path.join(ROOT, "tools/item_preview"), os.path.join(ROOT, "tools/weapon_grip")]
import preview_shields as PS
import grip_lib as GL
from preview_shields import T, S, RX, RY, RZ
MODEL, OUT = os.path.join(HERE, "..", "model"), os.path.join(HERE, "..", "renders")
OLD_GRIP = {k: v for k, v in json.load(open(os.path.join(ROOT, "tools/weapon_grip/grip_golden.json"))).items() if k == "sanguine_regalia"}


def load(path):
    M = dict(q=[], orbit={}, glow=(0xFFFFFF, .1, .6, 1), grip=None)
    for line in open(path):
        v = line.split()
        if not v or v[0] == "#": continue
        if v[0] == "place": M["place"] = [float(x) for x in v[1:]]
        elif v[0] == "gripxyz": M["grip"] = [float(x) for x in v[1:]]
        elif v[0] == "orbit": M["orbit"][int(v[1])] = [float(x) for x in v[2:]]
        elif v[0] == "q": M["q"].append((int(v[1]), np.array(v[2:22], float).reshape(4, 5), np.array(v[22:25], float)))
    return M


def paths(item, new):
    if new: return [os.path.join(MODEL, item + e) for e in (".txt", ".png", "_glow.png")]
    return [os.path.join(A, "weapon_meshes", item + ".txt")] + [os.path.join(A, "textures/entity/weapon", item + e) for e in (".png", "_glow.png")]


# a scene is a list of (points 4x3, uv 4x2 in 0..1, normal, texture, additive)
def weapon(item, new, m, time=0.0, aura=True, ward=True):
    M = load(paths(item, new)[0])
    _, skin, glow = paths(item, new)
    out = []
    for layer, p, n in M["q"]:
        X = np.eye(4)
        kinds = [(skin, False)] if layer == 0 else [(glow, True)]
        if layer > 2:
            o = M["orbit"][layer]
            if o[6] == 0 and not aura: continue
            if item == "bastion_aegis" and o[6] and not ward: continue                # the ward shows only while the shield is raised (port step 3)
            ax = {0: RX, 1: RY, 2: RZ}[int(np.argmax(np.abs(o[3:6])))]
            X = T(*o[:3]) @ ax(o[7] + o[6] * time) @ T(*[-c for c in o[:3]])
            kinds = [(skin, False), (glow, True)]
        W = m @ X
        P = p[:, :3] @ W[:3, :3].T + W[:3, 3]
        nn = W[:3, :3] @ n
        nn /= np.linalg.norm(nn)
        for t, add in kinds: out.append((P, p[:, 3:5] / 128, nn, t, add))
    return out


def cube(x, y, z, w, hh, d, u, v, tw, th, inf, tex, m):
    """A vanilla box in model space (y down) with vanilla's box unwrap."""
    a, b, c, e, f, g = x - inf, y - inf, z - inf, x + w + inf, y + hh + inf, z + d + inf
    F = [((-1, 0, 0), [(a, f, g), (a, f, c), (a, b, c), (a, b, g)], (u, v + d, d, hh)), ((0, 0, -1), [(a, f, c), (e, f, c), (e, b, c), (a, b, c)], (u + d, v + d, w, hh)),
         ((1, 0, 0), [(e, f, c), (e, f, g), (e, b, g), (e, b, c)], (u + d + w, v + d, d, hh)), ((0, 0, 1), [(e, f, g), (a, f, g), (a, b, g), (e, b, g)], (u + 2 * d + w, v + d, w, hh)),
         ((0, -1, 0), [(a, b, c), (e, b, c), (e, b, g), (a, b, g)], (u + d, v, w, d)), ((0, 1, 0), [(a, f, c), (e, f, c), (e, f, g), (a, f, g)], (u + d + w, v, w, d))]
    out = []
    for n, P, (uu, vv, uw, uh) in F:
        P = np.array(P) / 16 @ m[:3, :3].T + m[:3, 3]
        n = m[:3, :3] @ np.array(n, float)
        uv = np.array([(uu, vv + uh), (uu + uw, vv + uh), (uu + uw, vv), (uu, vv)], float) / (tw, th)
        out.append((P, uv, n / np.linalg.norm(n), tex, False))
    return out


def figure(npc, blocking):
    skin, arm = [os.path.join(A, "textures/entity/gacha", npc + e) for e in (".png", "_armour.png")]
    W = PS.WORLD
    held = PS.arm_chain_only(False, blocking) @ T(5 / 16, -2 / 16, 0)
    other = T(5 / 16, 2 / 16, 0) @ RZ(-4) @ T(-5 / 16, -2 / 16, 0)
    part = {"Head": np.eye(4), "Body": np.eye(4), "RightArm": held, "LeftArm": other, "RightLeg": np.eye(4), "LeftLeg": np.eye(4)}
    q = []
    for name, (x, y, z, w, hh, d), a, b in (("Head", (-4, -8, -4, 8, 8, 8), (0, 0), (32, 0)), ("Body", (-4, 0, -2, 8, 12, 4), (16, 16), (16, 32)), ("RightArm", (-8, 0, -2, 4, 12, 4), (40, 16), (40, 32)),
                                          ("LeftArm", (4, 0, -2, 4, 12, 4), (32, 48), (48, 48)), ("RightLeg", (-4, 12, -2, 4, 12, 4), (0, 16), (0, 32)), ("LeftLeg", (0, 12, -2, 4, 12, 4), (16, 48), (0, 48))):
        for (u, v), inf in ((a, 0), (b, .5 if name == "Head" else .25)): q += cube(x, y, z, w, hh, d, u, v, 64, 64, inf, skin, W @ part[name])
    geo = json.load(open(os.path.join(A, "gacha_armour", npc + ".geo.json")))["minecraft:geometry"][0]
    parent = {b["name"]: b.get("parent") for b in geo["bones"]}
    for b in geo["bones"]:
        root = b["name"]
        while parent.get(root): root = parent[root]
        m = part.get(root.replace("biped", ""), np.eye(4))
        for c in b.get("cubes", []):
            (x, y, z), (w, hh, d) = c["origin"], c["size"]
            r = np.eye(4)
            if "rotation" in c:                                      # Bedrock's cube turn, brought to the y-down model space
                px, py, pz = c["pivot"]
                rx, ry, rz = c["rotation"]
                F = np.diag([-1, -1, 1, 1.0])                       # geckolib space (-x, y, z) to model space (x, -y, z)
                r = T(px / 16, (24 - py) / 16, pz / 16) @ F @ RZ(rz) @ RY(-ry) @ RX(-rx) @ F @ T(-px / 16, -(24 - py) / 16, -pz / 16)
            q += cube(x, 24 - y - hh, z, w, hh, d, *c["uv"], geo["description"]["texture_width"], geo["description"]["texture_height"], c.get("inflate", 0), arm, W @ m @ r)
    return q


def fit_shield(M, first=False):
    P = np.concatenate([p[:, :3] for l, p, _ in M["q"] if l < 3])
    if not first: return PS.new_frame([(0, P, None)])
    lo, hi = P.min(0), P.max(0)
    k = min(.75 / (hi[0] - lo[0]), 1 / (hi[1] - lo[1]))
    return T(-k * (lo[0] + hi[0]) / 2, -k * (lo[1] + hi[1]) / 2, max(2 / 16 - k * hi[2], -.25 - k * lo[2]) + .14) @ S(k, k, k)


def hold(item, new, blocking=False, first=False):
    """Mesh space to the world (third person) or to the camera (first person), by the renderer's rules."""
    M = load(paths(item, new)[0])
    disp = json.load(open(os.path.join(A, "models/item", item + ("_blocking" if blocking else "") + ".json")))["display"]
    d = disp[("first" if first else "third") + "person_righthand"]
    pose = PS.first_person(d, False) if first else PS.third_person(d, False, blocking)
    if item == "bastion_aegis": return pose @ fit_shield(M, first)
    grip = M["grip"] or [OLD_GRIP[item][k] for k in "xyz"]
    tgt = fp_target(d) if first else GL.hand_point(d["rotation"], d["translation"], d["scale"][0])
    ox, oy, ang, sc, ym = M["place"]
    place = T(ox, oy, .5) @ RZ(ang - 90) @ S(sc, sc, sc) @ T(0, -ym, 0)
    at = (place @ np.array([*grip, 1]))[:3]
    d3 = np.array(tgt) - at
    if first:                                                          # GripMath.firstPersonShare: only as far as the weapon stays in view
        B = [p for l, q, _ in M["q"] if l == 0 for p in q[:, :3]]
        d3 = d3 * GL.fp_share(M["place"], GL.body_box(B), list(d3), (d["rotation"], d["translation"], d["scale"][0]), False)
    return pose @ T(*d3) @ place


def fp_target(d):
    return GL.fp_target((d["rotation"], d["translation"], d["scale"][0]))


_mats = {}


def material(tex, add):
    if (tex, add) in _mats: return _mats[tex, add]
    m = bpy.data.materials.new("m")
    m.use_nodes = True
    nt = m.node_tree
    nt.nodes.clear()
    N, L = nt.nodes.new, nt.links.new
    im = N("ShaderNodeTexImage")
    im.image = bpy.data.images.load(tex, check_existing=True)
    im.image.colorspace_settings.name = "Non-Color"
    im.image.alpha_mode = "CHANNEL_PACKED"
    im.interpolation = "Closest"
    im.extension = "EXTEND"
    at = N("ShaderNodeVertexColor")
    at.layer_name = "shade"
    mul = N("ShaderNodeMix")
    mul.data_type, mul.blend_type = "RGBA", "MULTIPLY"
    mul.inputs[0].default_value = 1
    L(im.outputs[0], mul.inputs[6]); L(at.outputs[0], mul.inputs[7])
    em, tr, out, geo = N("ShaderNodeEmission"), N("ShaderNodeBsdfTransparent"), N("ShaderNodeOutputMaterial"), N("ShaderNodeNewGeometry")
    L(mul.outputs[2], em.inputs[0])
    face = N("ShaderNodeMath"); face.operation = "SUBTRACT"; face.inputs[0].default_value = 1; L(geo.outputs["Backfacing"], face.inputs[1])
    vis = N("ShaderNodeMath"); vis.operation = "MULTIPLY"; L(face.outputs[0], vis.inputs[0])
    if add:
        L(im.outputs[1], vis.inputs[1]); L(vis.outputs[0], em.inputs[1])
        sh = N("ShaderNodeAddShader"); L(tr.outputs[0], sh.inputs[0]); L(em.outputs[0], sh.inputs[1])
    else:
        cut = N("ShaderNodeMath"); cut.operation = "GREATER_THAN"; cut.inputs[1].default_value = .1; L(im.outputs[1], cut.inputs[0]); L(cut.outputs[0], vis.inputs[1])
        sh = N("ShaderNodeMixShader"); L(vis.outputs[0], sh.inputs[0]); L(tr.outputs[0], sh.inputs[1]); L(em.outputs[0], sh.inputs[2])
    L(sh.outputs[0], out.inputs[0])
    _mats[tex, add] = m
    return m


def shot(quads, eye, target, fov, size, bg=(.17, .18, .23), samples=24, pulse=.92, ortho=None):
    bpy.ops.wm.read_factory_settings(use_empty=True)
    _mats.clear()
    V, F, UV, C, MI, ms = [], [], [], [], [], []
    l1, l2 = np.array([.2, 1, -.7]), np.array([-.2, 1, .7])
    l1, l2 = l1 / np.linalg.norm(l1), l2 / np.linalg.norm(l2)
    for P, uv, n, tex, add in quads:
        m = material(tex, add)
        if m not in ms: ms.append(m)
        c = np.cross(P[1] - P[0], P[2] - P[0])
        if np.linalg.norm(c) < 1e-12: c = np.cross(P[2] - P[0], P[3] - P[0])
        if c @ n < 0: P, uv = P[::-1], uv[::-1]
        k = 3 if np.allclose(P[2], P[3]) or np.allclose(P[0], P[3]) else 4
        if k == 3 and np.allclose(P[0], P[1]): P, uv = P[1:], uv[1:]
        P, uv = P[:k], uv[:k]
        off = n * (3e-4 if add else 0)                              # the game draws the glow on the same plane; a ray tracer needs a hair's breadth
        F.append(tuple(range(len(V), len(V) + k)))
        V += [tuple(p + off) for p in P]
        UV += [(a, 1 - b) for a, b in uv]
        s = pulse if add else min(1, .4 + .6 * (max(0, n @ l1) + max(0, n @ l2)))
        C += [(s, s, s, 1)] * k
        MI.append(ms.index(m))
    me = bpy.data.meshes.new("s")
    me.from_pydata(V, [], F)
    for m in ms: me.materials.append(m)
    me.polygons.foreach_set("material_index", MI)
    me.uv_layers.new(name="uv").data.foreach_set("uv", [c for t in UV for c in t])
    me.color_attributes.new("shade", "FLOAT_COLOR", "CORNER").data.foreach_set("color", [c for t in C for c in t])
    sc = bpy.context.scene
    sc.collection.objects.link(bpy.data.objects.new("s", me))
    from mathutils import Vector
    cam = bpy.data.cameras.new("c")
    cam.clip_start = .01
    co = bpy.data.objects.new("c", cam)
    sc.collection.objects.link(co)
    sc.camera = co
    e, t = Vector(eye), Vector(target)
    b = (e - t).normalized()
    r = Vector((0, 1, 0)).cross(b).normalized()
    from mathutils import Matrix
    co.matrix_world = Matrix.Translation(e) @ Matrix((r, b.cross(r), b)).transposed().to_4x4()
    cam.sensor_fit = "VERTICAL"
    cam.angle = math.radians(fov)
    if ortho: cam.type, cam.ortho_scale = "ORTHO", ortho
    sc.render.engine = "CYCLES"
    sc.cycles.samples, sc.cycles.use_denoising = samples, False
    sc.cycles.max_bounces, sc.cycles.transparent_max_bounces = 0, 64
    sc.render.threads_mode, sc.render.threads = "FIXED", 3
    sc.view_settings.view_transform = "Raw"
    sc.render.resolution_x, sc.render.resolution_y = size
    w = bpy.data.worlds.new("w")
    sc.world = w
    w.use_nodes = True
    w.node_tree.nodes["Background"].inputs[0].default_value = (*bg, 1)
    f = os.path.join(tempfile.mkdtemp(prefix="aegis_"), "r.png")
    sc.render.filepath = f
    bpy.ops.render.render(write_still=True)
    im = Image.open(f).convert("RGB")
    im.load()
    return im


def around(yaw, pitch, dist, c):
    a, p = math.radians(yaw), math.radians(pitch)
    return (c[0] + dist * math.sin(a) * math.cos(p), c[1] + dist * math.sin(p), c[2] + dist * math.cos(a) * math.cos(p))


NPC = {"bastion_aegis": "last_bulwark", "sanguine_regalia": "crimson_sovereign"}


def view(item, new, name):
    shield = item == "bastion_aegis"
    if name in ("front", "side", "three", "back", "detail", "detail2", "tip", "noaura"):
        M = load(paths(item, new)[0])
        P = np.concatenate([p[:, :3] for l, p, _ in M["q"] if l == 0])
        lo, hi = P.min(0), P.max(0)
        k = (1.0 if shield else M["place"][3] * (hi[1] - lo[1])) / (hi[1] - lo[1])                  # blocks
        c = (lo + hi) / 2
        q = weapon(item, new, S(k, k, k) @ T(*-c), time=9, aura=name != "noaura")
        H = 1.36 if shield else 2.0
        W = (560, 700) if shield else (400, 900)
        if name == "tip": return shot(q, (0, .62, 3), (0, .62, 0), 0, (640, 640), ortho=.36)
        if name.startswith("detail"):
            t = {("detail", True): (0, .0, 0), ("detail2", True): (.2, .38, 0), ("detail", False): (0, -.44 if new else -.36, 0), ("detail2", False): (0, .3, 0)}[name, shield]
            yaw = 28 if name == "detail" else -30
            return shot(q, around(yaw, 12, 3, t), t, 0, (640, 640), ortho=.62)
        yaw = {"front": 0, "noaura": 0, "side": 90, "three": 35, "back": 180}[name]
        return shot(q, around(yaw, 10 if name == "three" else 0, 5, (0, 0, 0)), (0, 0, 0), 0, W, ortho=H)
    if name in ("first", "first_block"):
        q = weapon(item, new, hold(item, new, name == "first_block", True), time=9, ward=name == "first_block")
        return shot(q, (0, 0, 0), (0, 0, -1), 70, (800, 450), bg=(.42, .5, .58))
    day, small = name.endswith("_day"), name.startswith("game")
    base = name.removesuffix("_day").replace("game", "hold")
    block = "_block" in base
    q = figure(NPC[item], block) + weapon(item, new, hold(item, new, block), time=9, ward=block)
    bg = (.52, .64, .78) if day else (.17, .18, .23)
    eye = {"hold": (-2.6, 1.75, 4.2), "hold_side": (-5.6, 1.4, .7), "hold_front": (-.4, 1.3, 5), "hold_back": (-1.6, 1.6, -4.7),
           "hold_block": (-1.5, 1.6, 4.7), "hold_block_front": (0, 1.3, 5), "hold_block_back": (-1.6, 1.6, -4.7)}[base]
    if not shield and base == "hold": eye = (-4.2, 1.9, 3.3)                                            # from the side: a held sword points forward
    # "game": the size on a 1080p screen at the default field of view, 5.5 blocks away = 140 pixels a block (the big pictures are about twice that)
    return shot(q, eye, (-.12, 1.0, .1 if shield else .75 if base == "hold_side" else .45), 31, (310, 380) if small else (620, 760), bg=bg, samples=64 if small else 24)


def sheet(item, title, rows):
    """One picture from the single renders: rows of (label, view, 'before' or 'after')."""
    F, G = ImageFont.load_default(20), ImageFont.load_default(16)
    R = [[(t, Image.open(os.path.join(OUT, "%s_%s_%s.png" % (item, v, w)))) for t, v, w in r] for r in rows]
    W = max(sum(i.width for _, i in r) + 8 * (len(r) - 1) for r in R)
    s = Image.new("RGB", (W + 16, 64 + sum(max(i.height for _, i in r) + 34 for r in R)), (12, 12, 18))
    d = ImageDraw.Draw(s)
    d.text((10, 6), title, fill=(255, 236, 190), font=F)
    d.text((10, 34), "Offline Blender render of the mesh files with the game's light formula and hand transforms. Not a game screenshot; nothing here is in the mod.", fill=(170, 172, 184), font=G)
    y = 64
    for r in R:
        x = 8
        for t, i in r:
            d.text((x + 4, y + 4), t, fill=(236, 236, 240), font=G)
            s.paste(i, (x, y + 26))
            x += i.width + 8
        y += max(i.height for _, i in r) + 34
    s.save(os.path.join(HERE, "..", item + "_sheet.png"))


def sheets():
    b, a = "before", "after"
    G = "real game size"
    sheet("bastion_aegis", "Bastion Aegis (the Last Bulwark's shield): before and after", [
        [("BEFORE front", "front", b), ("AFTER front", "front", a), ("AFTER, halo off (ward still on)", "noaura", a), ("BEFORE back", "back", b), ("AFTER back", "back", a)],
        [("BEFORE three quarter", "three", b), ("AFTER three quarter", "three", a), ("BEFORE side", "side", b), ("AFTER side", "side", a)],
        [("BEFORE raised", "hold_block", b), ("AFTER raised", "hold_block", a), ("BEFORE raised, from the front", "hold_block_front", b), ("AFTER raised, from the front", "hold_block_front", a)],
        [("BEFORE lowered", "hold", b), ("AFTER lowered (ward hidden)", "hold", a), ("BEFORE raised, from behind", "hold_block_back", b), ("AFTER raised, from behind", "hold_block_back", a)],
        [("BEFORE lowered, from the front", "hold_front", b), ("AFTER lowered, from the front", "hold_front", a), ("BEFORE lowered, from behind", "hold_back", b), ("AFTER lowered, from behind", "hold_back", a)],
        [("BEFORE, " + G, "game_side", b), ("AFTER lowered", "game_side", a), ("BEFORE", "game", b), ("AFTER", "game", a), ("BEFORE raised", "game_block", b), ("AFTER raised", "game_block", a), ("BEFORE raised, day", "game_block_day", b), ("AFTER raised, day", "game_block_day", a)],
        [("BEFORE lowered, from the side", "hold_side", b), ("AFTER lowered, from the side", "hold_side", a), ("BEFORE, against a day sky", "hold_day", b), ("AFTER, against a day sky", "hold_day", a)],
        [("AFTER detail", "detail", a), ("AFTER detail", "detail2", a)],
        [("BEFORE first person, raised", "first_block", b), ("AFTER first person, raised", "first_block", a)]])
    sheet("sanguine_regalia", "Sanguine Regalia (the Crimson Sovereign's long blade): before and after", [
        [("BEFORE front", "front", b), ("AFTER front", "front", a), ("AFTER, halo off", "noaura", a), ("BEFORE side", "side", b), ("AFTER side", "side", a), ("BEFORE three quarter", "three", b), ("AFTER three quarter", "three", a)],
        [("BEFORE in hand", "hold", b), ("AFTER in hand", "hold", a), ("BEFORE from the side", "hold_side", b), ("AFTER from the side", "hold_side", a)],
        [("BEFORE from the front", "hold_front", b), ("AFTER from the front", "hold_front", a), ("BEFORE from behind", "hold_back", b), ("AFTER from behind", "hold_back", a)],
        [("BEFORE, " + G, "game", b), ("AFTER", "game", a), ("BEFORE", "game_side", b), ("AFTER", "game_side", a), ("BEFORE, day", "game_day", b), ("AFTER, day", "game_day", a)],
        [("BEFORE hilt", "detail", b), ("AFTER hilt", "detail", a), ("BEFORE blade", "detail2", b), ("AFTER blade", "detail2", a)],
        [("AFTER tip", "tip", a), ("AFTER, against a day sky", "hold_day", a), ("BEFORE first person", "first", b), ("AFTER first person", "first", a)]])


if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True)
    if sys.argv[1] == "sheets":
        sheets()
        sys.exit()
    item = sys.argv[1]
    for v in sys.argv[2:]:
        for new in ((True,) if v.startswith("+") else (False, True)):
            v2 = v.lstrip("+")
            view(item, new, v2).save(os.path.join(OUT, "%s_%s_%s.png" % (item, v2, "after" if new else "before")))
