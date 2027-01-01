"""Offline previews of the staff, BEFORE and AFTER (Blender / Cycles). NOT the game: it copies the game's rules (the display and grip
maths of GripMath, item lighting, nearest texels, back-face culling, additive glow added in gamma space, no bloom), nothing more.
Run after build_staff.py:  python -B render_staff.py [name...]   (no names = all sheets)
"""
import json, math, os, sys
import bpy
import numpy as np
from PIL import Image, ImageDraw, ImageFont

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.abspath(os.path.join(HERE, *[".."] * 6))
AS = os.path.join(ROOT, "src", "main", "resources", "assets", "anime_multiverse")
TMP = os.environ.get("STAFF_TMP") or __import__("tempfile").mkdtemp()
BG = (0.150, 0.165, 0.225)
L1, L2 = (np.array(v) / np.linalg.norm(v) for v in ((0.2, 1.0, -0.7), (-0.2, 1.0, 0.7)))
OLD = json.load(open(os.path.join(AS, "models", "item", "wavecaller_staff.json")))
TODAY = OLD["display"]
UPRIGHT = {"rotation": [0, -76, -14], "translation": [0, 4, 0.5], "scale": [0.85] * 3}      # option B of DESIGN.md: the staff stands beside the holder


# ---------------------------------------------------------------- matrices
def T(x, y, z): m = np.eye(4); m[:3, 3] = (x, y, z); return m
def S(x, y=None, z=None): return np.diag([x, x if y is None else y, x if z is None else z, 1.0])
def Ro(ax, deg):
    c, s = math.cos(math.radians(deg)), math.sin(math.radians(deg)); m = np.eye(4); i, j = [(1, 2), (2, 0), (0, 1)]["xyz".index(ax)]
    m[i, i] = m[j, j] = c; m[i, j] = -s; m[j, i] = s; return m
def rot3(d): return Ro("x", d["rotation"][0]) @ Ro("y", d["rotation"][1]) @ Ro("z", d["rotation"][2])
def display(d): return T(*[t / 16 for t in d["translation"]]) @ rot3(d) @ S(*d["scale"]) @ T(-.5, -.5, -.5)


# ---------------------------------------------------------------- geometry: lists of (kind, four (x y z u v), texture name)
def staff(t=0.0):
    """The new staff from staff_mesh.txt in mesh units, its orbit groups at game time t (ticks)."""
    out, orb, meta = [], {}, {}
    for line in open(os.path.join(HERE, "staff_mesh.txt")):
        v = line.split()
        if v[0] == "place": meta["place"] = [float(x) for x in v[1:]]
        elif v[0] == "gripxyz": meta["grip"] = [float(x) for x in v[1:]]
        elif v[0] == "orbit": orb[int(v[1])] = [float(x) for x in v[2:]]
        elif v[0] == "q":
            lay, p = int(v[1]), np.array([float(x) for x in v[2:22]]).reshape(4, 5)
            p[:, 3:] /= 128
            if lay in orb:
                o = orb[lay]; piv, ax, a = np.array(o[:3]), np.array(o[3:6]), math.radians(o[6] * t + o[7])
                q = p[:, :3] - piv
                p[:, :3] = piv + q * math.cos(a) + np.cross(ax, q) * math.sin(a) + np.outer(q @ ax, ax) * (1 - math.cos(a))
            if lay != 2: out.append(("body", p, "skin"))
            if lay >= 2: out.append(("glow", p, "glow"))
    return out, meta


def old_staff():
    """Today's block model in its unit cube (elements turned 45 degrees about z, as the json says)."""
    out = []
    for e in OLD["elements"]:
        (x0, y0, z0), (x1, y1, z1) = e["from"], e["to"]
        F = {"north": [(x1, y1, z0), (x1, y0, z0), (x0, y0, z0), (x0, y1, z0)], "south": [(x0, y1, z1), (x0, y0, z1), (x1, y0, z1), (x1, y1, z1)],
             "west": [(x0, y1, z0), (x0, y0, z0), (x0, y0, z1), (x0, y1, z1)], "east": [(x1, y1, z1), (x1, y0, z1), (x1, y0, z0), (x1, y1, z0)],
             "up": [(x0, y1, z0), (x0, y1, z1), (x1, y1, z1), (x1, y1, z0)], "down": [(x0, y0, z1), (x0, y0, z0), (x1, y0, z0), (x1, y0, z1)]}
        r = e["rotation"]; M = T(*r["origin"]) @ Ro(r["axis"], r["angle"]) @ T(*[-c for c in r["origin"]])
        for d, f in e["faces"].items():
            u0, v0, u1, v1 = [c / 16 for c in f["uv"]]
            pts = [tuple((M @ np.array(p + (1,)))[:3] / 16) + uv for p, uv in zip(F[d], ((u0, v0), (u0, v1), (u1, v1), (u1, v0)))]
            out.append(("body", np.array(pts), "old"))
    return out


def place(quads, M):
    out = []
    for k, p, t in quads:
        q = np.array(p, float); q[:, :3] = (np.c_[q[:, :3], np.ones(4)] @ M.T)[:, :3]
        out.append((k, q, t))
    return out


def in_cube(meta, d=None, fp=False):
    """WeaponRenderer's placement of the mesh in the item's unit cube, moved so its grip lies on the hand (GripMath)."""
    ox, oy, ang, sc, ymin = meta["place"]
    M = T(ox, oy, .5) @ Ro("z", ang - 90) @ S(sc) @ T(0, -ymin, 0)
    if d is None: return M
    g, R, s = (M @ np.array(meta["grip"] + [1]))[:3], rot3(d)[:3, :3], d["scale"][0]
    if fp: H = .5 + R.T @ (np.array([1.13, 3.2, 1.13]) / 16 + R @ (.68 * np.array([-.25, -.25, 0])) - np.array(d["translation"]) / 16) / s
    else: H = .5 - R.T @ (np.array(d["translation"]) / 16) / s
    return T(*(H - g)) @ M


# ---------------------------------------------------------------- the Adept (gacha_models/wavecaller.json, the shipped follower), posed like CubeModelLoader
PIV = {"head": (0, 0, 0), "body": (0, 0, 0), "right_arm": (-5, 2, 0), "left_arm": (5, 2, 0), "right_leg": (-1.9, 12, 0), "left_leg": (1.9, 12, 0)}
WORLD = S(.9375) @ S(-1, -1, 1) @ T(0, -1.501, 0) @ S(1 / 16)


def bone(b, pose): return T(*PIV[b]) @ Ro("z", pose.get(b, (0, 0, 0))[2]) @ Ro("y", pose.get(b, (0, 0, 0))[1]) @ Ro("x", pose.get(b, (0, 0, 0))[0])


def adept(pose):
    out = []
    for c in json.load(open(os.path.join(AS, "gacha_models", "wavecaller.json")))["cubes"]:
        f, t, e, pv = np.array(c["from"], float), np.array(c["to"], float), c["inflate"], PIV[c["bone"]]
        rr = c["rotation"] or (0, 0, 0); o = c["origin"] if c["rotation"] else (f[0], t[1], f[2])
        M = WORLD @ bone(c["bone"], pose) @ T(o[0] - pv[0], 24 - o[1] - pv[1], o[2] - pv[2]) @ Ro("z", -rr[2]) @ Ro("y", rr[1]) @ Ro("x", -rr[0])
        x0, y0, z0 = f[0] - o[0] - e, o[1] - t[1] - e, f[2] - o[2] - e
        w, hh, dd = t - f; x1, y1, z1 = x0 + w + 2 * e, y0 + hh + 2 * e, z0 + dd + 2 * e
        V7, V, V1, V2, V3, V4, V5, V6 = (x0, y0, z0), (x1, y0, z0), (x1, y1, z0), (x0, y1, z0), (x0, y0, z1), (x1, y0, z1), (x1, y1, z1), (x0, y1, z1)
        u, v = c["uv"]; a, b, cc, d_, e_, g = u, u + dd, u + dd + w, u + dd + 2 * w, u + 2 * dd + w, u + 2 * dd + 2 * w
        for P, uv in (((V4, V3, V7, V), (b, v, cc, v + dd)), ((V1, V2, V6, V5), (cc, v + dd, d_, v)), ((V7, V3, V6, V2), (a, v + dd, b, v + dd + hh)),
                      ((V, V7, V2, V1), (b, v + dd, cc, v + dd + hh)), ((V4, V, V1, V5), (cc, v + dd, e_, v + dd + hh)), ((V3, V4, V5, V6), (e_, v + dd, g, v + dd + hh))):
            if (P[0] == P[1] and P[2] == P[3]) or (P[0] == P[3] and P[1] == P[2]): continue
            uu = ((uv[2], uv[1]), (uv[0], uv[1]), (uv[0], uv[3]), (uv[2], uv[3]))
            out += place([("skin", np.array([p + (q[0] / 128, q[1] / 128) for p, q in zip(P, uu)]), "adept")], M)
    return out


def held(new, d, pose, t=0.0):
    """The figure and the staff in its right hand: LivingEntityRenderer + ItemInHandLayer + the display entry."""
    A = WORLD @ bone("right_arm", pose) @ S(16) @ Ro("x", -90) @ Ro("y", 180) @ T(1 / 16, .125, -.625) @ display(d)
    q, meta = staff(t) if new else (old_staff(), None)
    return adept(pose) + place(q, A @ in_cube(meta, d) if new else A)


# ---------------------------------------------------------------- Blender
TEX = {"skin": os.path.join(HERE, "staff_skin.png"), "glow": os.path.join(HERE, "staff_skin_glow.png"), "old": os.path.join(AS, "textures", "item", "wavecaller_staff.png"),
       "adept": os.path.join(AS, "textures", "entity", "gacha", "wavecaller.png")}


def material(kind, tex):
    m = bpy.data.materials.new(kind + tex); m.use_nodes = True; N, K = m.node_tree.nodes, m.node_tree.links; N.clear()
    im = N.new("ShaderNodeTexImage"); im.image = bpy.data.images.load(TEX[tex], check_existing=True); im.image.colorspace_settings.name = "Non-Color"; im.image.alpha_mode = "CHANNEL_PACKED"; im.interpolation = "Closest"
    em, tr, out, geo = N.new("ShaderNodeEmission"), N.new("ShaderNodeBsdfTransparent"), N.new("ShaderNodeOutputMaterial"), N.new("ShaderNodeNewGeometry")
    fac = N.new("ShaderNodeMath"); front = N.new("ShaderNodeMath"); front.operation = "SUBTRACT"; front.inputs[0].default_value = 1; K.new(geo.outputs["Backfacing"], front.inputs[1])
    K.new(im.outputs["Color"], em.inputs["Color"])
    if kind == "glow":                                                        # what is behind + texture x alpha x pulse
        fac.operation = "MULTIPLY"; K.new(im.outputs["Alpha"], fac.inputs[0]); K.new(front.outputs[0], fac.inputs[1])
        K.new(fac.outputs[0], em.inputs["Strength"]); mix = N.new("ShaderNodeAddShader"); K.new(tr.outputs[0], mix.inputs[0]); K.new(em.outputs[0], mix.inputs[1])
    else:
        sh = N.new("ShaderNodeAttribute"); sh.attribute_name = "shade"; K.new(sh.outputs["Fac"], em.inputs["Strength"])
        cut = N.new("ShaderNodeMath"); cut.operation = "GREATER_THAN"; cut.inputs[1].default_value = .1; K.new(im.outputs["Alpha"], cut.inputs[0])
        fac.operation = "MULTIPLY"; K.new(cut.outputs[0], fac.inputs[0])
        if kind == "body": K.new(front.outputs[0], fac.inputs[1])
        else: fac.inputs[1].default_value = 1                                 # player models are drawn without culling
        mix = N.new("ShaderNodeMixShader"); K.new(fac.outputs[0], mix.inputs[0]); K.new(tr.outputs[0], mix.inputs[1]); K.new(em.outputs[0], mix.inputs[2])
    K.new(mix.outputs[0], out.inputs["Surface"]); return m


def lifted(p):
    """The game draws the glow pass on the same depth; a ray tracer cannot, so it is lifted a hair (0.0006 block)."""
    n = np.cross(p[2][:3] - p[0][:3], p[3][:3] - p[1][:3]); q = p.copy(); q[:, :3] += 6e-4 * n / (np.linalg.norm(n) or 1); return q


def shot(quads, eye, target, size, ortho=None, fov=40, bg=BG, up="Y", lift=0.0, transparent=False):
    """quads in Minecraft axes (y up); returns an image."""
    bpy.ops.wm.read_factory_settings(use_empty=True); sc = bpy.context.scene
    B = lambda p: (p[0], -p[2], p[1])
    for key in sorted({(k, t) for k, _, t in quads}):
        qs = [p for k, p, t in quads if (k, t) == key]
        if key[0] == "glow": qs = [lifted(p) for p in qs]
        me = bpy.data.meshes.new("_".join(key)); me.from_pydata([B(v) for p in qs for v in p], [], [tuple(range(4 * i, 4 * i + 4)) for i in range(len(qs))])
        uv = me.uv_layers.new(); at = me.attributes.new("shade", "FLOAT", "FACE")
        for i, v in enumerate(v for p in qs for v in p): uv.data[i].uv = (v[3], 1 - v[4])
        for i, p in enumerate(qs):
            n = np.cross(p[2][:3] - p[0][:3], p[3][:3] - p[1][:3]); n /= np.linalg.norm(n) or 1
            if key[0] == "skin": n = -n if np.linalg.det(WORLD[:3, :3]) < 0 else n
            at.data[i].value = min(1, .4 + .6 * (max(0, n @ L1) + max(0, n @ L2)))
        ob = bpy.data.objects.new(me.name, me); me.materials.append(material(*key)); sc.collection.objects.link(ob)
    cam = bpy.data.cameras.new("c"); co = bpy.data.objects.new("c", cam); sc.collection.objects.link(co); sc.camera = co
    from mathutils import Vector
    e, t = Vector(B(eye)), Vector(B(target)); co.location = e; co.rotation_euler = (t - e).to_track_quat("-Z", "Y").to_euler(); cam.clip_start = .02
    if ortho: cam.type = "ORTHO"; cam.ortho_scale = ortho
    else: cam.sensor_fit = "VERTICAL"; cam.angle = math.radians(fov)
    w = bpy.data.worlds.new("w"); sc.world = w; w.use_nodes = True; w.node_tree.nodes["Background"].inputs[0].default_value = tuple(bg) + (1,)
    r = sc.render; r.engine = "CYCLES"; sc.cycles.samples = 12; sc.cycles.use_denoising = False; sc.cycles.transparent_max_bounces = 64; sc.cycles.max_bounces = 0; sc.cycles.pixel_filter_type = "BOX"
    r.resolution_x, r.resolution_y = size; r.film_transparent = transparent; sc.view_settings.view_transform = "Raw"; sc.display_settings.display_device = "sRGB"
    r.image_settings.file_format = "PNG"; r.image_settings.color_mode = "RGBA"; r.filepath = os.path.join(TMP, "s.png"); r.threads_mode = "FIXED"; r.threads = 3
    bpy.ops.render.render(write_still=True); return Image.open(r.filepath).convert("RGBA").copy()


def sheet(name, tiles, note):
    f, g = ImageFont.load_default(17), ImageFont.load_default(13)
    W, Hh = sum(t.width for _, t in tiles) + 6 * (len(tiles) - 1), max(t.height for _, t in tiles)
    im = Image.new("RGB", (W, Hh + 56), (22, 24, 34)); x = 0; d = ImageDraw.Draw(im)
    for lab, t in tiles: im.paste(t.convert("RGB"), (x, 30)); d.text((x + 8, 5), lab, font=f, fill=(244, 200, 92)); x += t.width + 6
    d.text((8, Hh + 35), note + "  Offline Blender render, not the game.", font=g, fill=(150, 160, 180)); im.save(os.path.join(HERE, name + ".png"), optimize=True); print("wrote", name, flush=True)


# ---------------------------------------------------------------- the sheets
def upright(new, t=0.0):
    """The staff alone, standing, in blocks, butt at y = 0, the open fork toward the viewer."""
    if new: q, m = staff(t); return place(q, S(m["place"][3]) @ Ro("y", 90))
    return place(old_staff(), T(0, 1.0, 0) @ Ro("z", 45) @ T(-.5, -.5, -.5))


def main(want):
    go = lambda n: not want or n in want
    def alone(new, yaw, size=(300, 900), cy=1.24, o=2.75, pitch=0):
        a, p = math.radians(yaw), math.radians(pitch)
        return shot(upright(new, 6), (6 * math.sin(a) * math.cos(p), cy + 6 * math.sin(p), 6 * math.cos(a) * math.cos(p)), (0, cy, 0), size, ortho=o)
    if go("before_after"):
        sheet("before_after", [("BEFORE front", alone(0, 0)), ("BEFORE side", alone(0, 90)), ("AFTER front", alone(1, 0)), ("AFTER three-quarter", alone(1, 38, pitch=12)), ("AFTER side", alone(1, 90)), ("AFTER back", alone(1, 180))], "Same scale (2.75 blocks high).")
    if go("head_closeup"):
        sheet("head_closeup", [("BEFORE", alone(0, 25, (560, 720), 1.75, .95, 10)), ("AFTER front", alone(1, 0, (560, 720), 2.02, 1.05)), ("AFTER three-quarter", alone(1, 38, (560, 720), 2.02, 1.05, 14))], "")
    pose = {"right_arm": (-18, 0, 3), "left_arm": (0, 0, -3)}; cast = {"right_arm": (-62, -8, 0), "left_arm": (-30, 0, -14)}
    def fig(new, yaw, d=None, ps=None, size=(470, 700), t=6, pitch=6, cy=1.25, o=2.9):
        a, p = math.radians(yaw), math.radians(pitch)
        q = held(new, d or TODAY["thirdperson_righthand"], ps or pose, t)
        return shot(q, (6 * math.sin(a) * math.cos(p), cy + 6 * math.sin(p), -6 * math.cos(a) * math.cos(p)), (0, cy, 0), size, ortho=o)
    if go("in_hand"):
        sheet("in_hand", [("BEFORE front", fig(0, 0)), ("BEFORE 3/4", fig(0, 40)), ("AFTER front", fig(1, 0)), ("AFTER 3/4", fig(1, 40)), ("AFTER side", fig(1, 90))], "The shipped Wavecaller Adept, right hand, today's display values.")
    if go("in_hand_upright"):
        sheet("in_hand_upright", [("front", fig(1, 0, UPRIGHT)), ("3/4", fig(1, 38, UPRIGHT)), ("side", fig(1, 90, UPRIGHT)), ("back 3/4", fig(1, 205, UPRIGHT)), ("arm raised, 3/4", fig(1, 30, UPRIGHT, cast))], "Option B: a display entry that stands the staff beside the holder.")
    if go("first_person"):
        def fp(new):
            d = dict(TODAY["firstperson_righthand"]); q, m = (staff(6) if new else (old_staff(), None))
            if new: d.update(FP_NEW)
            M = T(.56, -.52, -.72) @ display(d)
            return shot(place(q, M @ in_cube(m, d, True) if new else M), (0, 0, 0), (0, 0, -1), (800, 450), fov=70)
        sheet("first_person", [("BEFORE", fp(0)), ("AFTER", fp(1))], "70 degree view, resting hand.")
    if go("dark"):
        k = (.02, .025, .045); a = math.radians(35)
        sheet("aura_dark", [("%d ticks" % t, shot(upright(1, t), (6 * math.sin(a), 2.6, 6 * math.cos(a)), (0, 1.24, 0), (330, 900), ortho=2.75, bg=k)) for t in (0, 8, 16, 24)], "The aura against a night background, four moments of its motion.")
    if go("gif"):
        fr = [shot(upright(1, t * 2.5), (6 * math.sin(.5), 2.9, 6 * math.cos(.5)), (0, 1.75, 0), (340, 520), ortho=1.7).convert("RGB") for t in range(24)]
        fr[0].save(os.path.join(HERE, "aura_motion.gif"), save_all=True, append_images=fr[1:], duration=125, loop=0, optimize=True)
    if go("icon"):
        q, m = staff(0); q = [x for x in place(q, Ro("z", -45) @ S(m["place"][3]) @ Ro("y", 90) @ T(0, -84, 0))]
        im = shot(q, (0, 0, 6), (0, 0, 0), (128, 128), ortho=1.92, transparent=True); im.resize((64, 64), Image.BOX).save(os.path.join(HERE, "icon_64.png"))


FP_NEW = {"rotation": [0, -90, 62], "translation": [1.13, 3.2, 1.13], "scale": [0.5] * 3}
if __name__ == "__main__":
    main(sys.argv[1:])
