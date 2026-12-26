"""Offline previews of the staff, version 2, against the original (Blender / Cycles). NOT the game: it copies the game's rules (the display and grip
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
TODAY = OLD["display"]                                                        # the only display values used here, for both staffs
sys.path.insert(0, os.path.join(ROOT, "tools", "weapon_grip")); sys.dont_write_bytecode = True
import grip_lib as GL  # noqa: E402  (the Python twin of the game's GripMath)
V1 = os.path.join(HERE, "..", "wavecaller_staff")


# ---------------------------------------------------------------- matrices
def T(x, y, z): m = np.eye(4); m[:3, 3] = (x, y, z); return m
def S(x, y=None, z=None): return np.diag([x, x if y is None else y, x if z is None else z, 1.0])
def Ro(ax, deg):
    c, s = math.cos(math.radians(deg)), math.sin(math.radians(deg)); m = np.eye(4); i, j = [(1, 2), (2, 0), (0, 1)]["xyz".index(ax)]
    m[i, i] = m[j, j] = c; m[i, j] = -s; m[j, i] = s; return m
def rot3(d): return Ro("x", d["rotation"][0]) @ Ro("y", d["rotation"][1]) @ Ro("z", d["rotation"][2])
def display(key):
    """ItemTransform.apply: a left-hand entry is mirrored (x move, y and z turn change sign)."""
    e = TODAY[key]; i = -1 if key.endswith("lefthand") else 1
    r, t, s = e.get("rotation", [0] * 3), e.get("translation", [0] * 3), e.get("scale", [1] * 3)
    return T(i * t[0] / 16, t[1] / 16, t[2] / 16) @ rot3({"rotation": [r[0], i * r[1], i * r[2]]}) @ S(*s) @ T(-.5, -.5, -.5)


# ---------------------------------------------------------------- geometry: lists of (kind, four (x y z u v), texture name)
def staff(t=0.0, folder=HERE):
    """The new staff from staff_mesh.txt in mesh units, its orbit groups at game time t (ticks)."""
    out, orb, meta = [], {}, {}
    for line in open(os.path.join(folder, "staff_mesh.txt")):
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
            if lay != 2: out.append(("body", p, "skin" if folder == HERE else "skin1"))
            if lay >= 2: out.append(("glow", p, "glow" if folder == HERE else "glow1"))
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


def in_cube(key=None):
    """WeaponRenderer's placement of the mesh in the item's unit cube, with the shift GripState makes for a hand context (none for ground, frame, slot)."""
    q, m = staff(); pl = m["place"]
    M = T(pl[0], pl[1], .5) @ Ro("z", pl[2] - 90) @ S(pl[3]) @ T(0, -pl[4], 0)
    if key is None or "person" not in key: return M
    left, d = key.endswith("lefthand"), GL.read_display(OLD, key)
    if key.startswith("third"): s = GL.shift_for(pl, m["grip"], GL.hand_point(*d, left=left))
    else:
        s = GL.shift_for(pl, m["grip"], GL.fp_target(d, left)); v = np.concatenate([p[:, :3] for k, p, _ in q if k == "body"]); lo, hi = v.min(0), v.max(0)
        k = GL.fp_share(pl, (lo[0], hi[0], lo[1], hi[1], lo[2], hi[2]), s, d, left); s = [k * c for c in s]
    return T(*s) @ M


def item(new, key, t=6):
    """A staff under one display entry, in the holder's (or the world's) item space."""
    return place(staff(t)[0], display(key) @ in_cube(key)) if new else place(old_staff(), display(key))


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


def held(new, pose, left=False):
    """The figure and the staff in its hand: LivingEntityRenderer + ItemInHandLayer + the display entry."""
    A = WORLD @ bone("left_arm" if left else "right_arm", pose) @ S(16) @ Ro("x", -90) @ Ro("y", 180) @ T((-1 if left else 1) / 16, .125, -.625)
    return adept(pose) + place(item(new, "thirdperson_" + ("left" if left else "right") + "hand"), A)


# ---------------------------------------------------------------- Blender
TEX = {"skin1": os.path.join(V1, "staff_skin.png"), "glow1": os.path.join(V1, "staff_skin_glow.png"), "skin": os.path.join(HERE, "staff_skin.png"), "glow": os.path.join(HERE, "staff_skin_glow.png"), "old": os.path.join(AS, "textures", "item", "wavecaller_staff.png"),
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


# ---------------------------------------------------------------- the sheets
def upright(new, t=6.0):
    """The staff alone, standing, in blocks, butt at y = 0, the open fork toward the viewer. new: 0 original, 1 version 1, 2 this one."""
    # version 1's file was exported a quarter turn round (its FORK_TURN): -90 undoes it, +90 would show its back
    if new: q, m = staff(t, V1 if new == 1 else HERE); return place(q, S(m["place"][3]) @ Ro("y", -90 if new == 1 else 0))
    return place(old_staff(), T(0, 1.0, 0) @ Ro("z", 45) @ T(-.5, -.5, -.5))


def rows(name, rws, note):
    """Several sheets stacked: [(label, image)...] per row."""
    f, g = ImageFont.load_default(17), ImageFont.load_default(13)
    W, Hh = max(sum(t.width + 6 for _, t in r) - 6 for r in rws), sum(max(t.height for _, t in r) + 32 for r in rws)
    im = Image.new("RGB", (W, Hh + 26), (22, 24, 34)); d = ImageDraw.Draw(im); y = 0
    for r in rws:
        x = 0
        for lab, t in r: im.paste(t.convert("RGB"), (x, y + 30)); d.text((x + 8, y + 5), lab, font=f, fill=(244, 200, 92)); x += t.width + 6
        y += max(t.height for _, t in r) + 32
    d.text((8, y + 5), note + "  Offline Blender render, not the game.", font=g, fill=(150, 160, 180)); im.save(os.path.join(HERE, name + ".png"), optimize=True); print("wrote", name, flush=True)


def check():
    """The middle of the new red wrap must lie on the middle of the original's in all seven contexts, and both axes must be parallel."""
    WRAP = .5 - 4.5 / 16 * math.sqrt(.5)
    for key in TODAY:
        D, M = display(key), display(key) @ in_cube(key)
        old, new = [D @ np.array([c, c, .5, 1]) for c in (.5 - 4.5 / 16 * math.sqrt(.5), .9)], [M @ np.array([0, y, 0, 1]) for y in (51, 150)]
        a, b = [(v[1] - v[0])[:3] / np.linalg.norm((v[1] - v[0])[:3]) for v in (old, new)]
        off, ang = np.linalg.norm((old[0] - new[0])[:3]), math.degrees(math.acos(min(1, a @ b)))
        print("%-22s wrap offset %.4f block, axis angle %.2f deg" % (key, off, ang)); assert off < .002 and ang < .1, key
        if key.startswith("third"):                                           # the same in the arm's own pixels (the arm's front face is z = -2)
            i = -1 if key.endswith("lefthand") else 1
            H = S(16) @ Ro("x", -90) @ Ro("y", 180) @ T(i / 16, .125, -.625)
            px = lambda m, *p: "(%.2f, %.2f, %.2f)" % tuple((H @ m @ np.array(p + (1,)))[:3])
            print("   arm pixels: wrap middle old %s new %s; new wrap ends %s %s" % (px(D, WRAP, WRAP, .5), px(M, 0, 51, 0), px(M, 0, 41, 0), px(M, 0, 61, 0)))
    body = [{tuple(np.round(p[:, :3], 2).ravel() + 0.0) for k, p, _ in place(upright(n), S(1 / .0152)) if k == "body"} for n in (1, 2)]
    print("version 1 quads (body and moving parts, seen from the same side) that version 2 has too: %d of %d; the rest are the 7 dropped drops, 6 quads each" % (len(body[0] & body[1]), len(body[0])))


POSE = {"right_arm": (-18, 0, 3), "left_arm": (-18, 0, -3)}
WHO = ("ORIGINAL", "NEW")


def main(want):
    check()
    go = lambda n: not want or n in want
    def alone(new, yaw, size=(300, 900), cy=1.24, o=2.75, pitch=0):
        a, p = math.radians(yaw), math.radians(pitch)
        return shot(upright(new), (6 * math.sin(a) * math.cos(p), cy + 6 * math.sin(p), 6 * math.cos(a) * math.cos(p)), (0, cy, 0), size, ortho=o)
    def fig(new, yaw, at=(0, 1.2, 0), size=(560, 640), pitch=6, o=2.9, left=False):
        a, p = math.radians(yaw), math.radians(pitch)
        return shot(held(new, POSE, left), (at[0] + 6 * math.sin(a) * math.cos(p), at[1] + 6 * math.sin(p), at[2] - 6 * math.cos(a) * math.cos(p)), at, size, ortho=o)
    def fp(new, left=False):
        return shot(place(item(new, "firstperson_" + ("left" if left else "right") + "hand"), T(-.56 if left else .56, -.52, -.72)), (0, 0, 0), (0, 0, -1), (843, 474), fov=70)
    if go("before_after"):
        head = lambda new, yaw, pitch=0: alone(new, yaw, (537, 560), 2.0, 1.15, pitch)
        rows("before_after", [[("ORIGINAL front", alone(0, 0)), ("ORIGINAL side", alone(0, 90)), ("VERSION 1 front", alone(1, 0)), ("VERSION 2 front", alone(2, 0)), ("VERSION 1 3/4", alone(1, 38, pitch=12)), ("VERSION 2 3/4", alone(2, 38, pitch=12)), ("VERSION 2 side", alone(2, 90))],
                              [("VERSION 1 head", head(1, 0)), ("VERSION 2 head", head(2, 0)), ("VERSION 1 head 3/4", head(1, 38, 12)), ("VERSION 2 head 3/4", head(2, 38, 12))]],
             "Quads in the file 1870 -> 1556, drawn per frame 2324 -> 1968 (version 1 -> 2). Same moment, same side, same scale per row; body and streams identical, aura in 2 steps, 8 drops for 15.")
    if go("placement"):
        hand = (WORLD @ bone("right_arm", POSE) @ np.array([-1, 9, -2, 1]))[:3]
        rws = [[("%s, third person %s" % (w, n), fig(i, y, (0, 1.2, dz))) for n, y, dz in (("front", 0, 0), ("side", 90, -.62)) for i, w in enumerate(WHO)],
               [("%s, hand from %s" % (w, n), fig(i, y, tuple(hand), pitch=p, o=.75)) for n, y, p in (("the side", 90, 0), ("front, above", 40, 25)) for i, w in enumerate(WHO)]]
        rws += [[("%s, first person %s" % (w, n), fp(i, l).resize((1129, 635), Image.LANCZOS)) for i, w in enumerate(WHO)] for n, l in (("right", False), ("left", True))]
        rows("placement", rws, "Both staffs use the original's display values, same camera in each pair.")
    if go("other_contexts"):
        flat = lambda i, key, o=1.9: shot(item(i, key), (0, 0, 6), (0, 0, 0) if key != "ground" else (0, .1, 0), (420, 420), ortho=o)
        back = lambda i: shot(item(i, "fixed"), (0, 0, -6), (0, 0, 0), (420, 420), ortho=1.9)
        rows("other_contexts", [[("%s, third person left" % w, fig(i, y, (0, 1.2, 0), (420, 480), left=True)) for y in (-40,) for i, w in enumerate(WHO)] + [("%s, ground" % w, flat(i, "ground")) for i, w in enumerate(WHO)],
                               [("%s, slot (gui)" % w, flat(i, "gui")) for i, w in enumerate(WHO)] + [("%s, item frame" % w, back(i)) for i, w in enumerate(WHO)]], "The original's display values.")


if __name__ == "__main__":
    main(sys.argv[1:])
