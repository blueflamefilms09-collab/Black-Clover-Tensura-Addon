"""OFFLINE previews of the weapon mesh files (never in-game pictures).   <python with bpy> render.py sheet|hand|close [id ...]   -> ../renders/

Blender (Cycles) only as a rasteriser: it draws the .txt / .png files of ../meshes (AFTER) and of the mod (BEFORE) the way client/WeaponRenderer does: nearest texels,
vanilla's two-light item shading, backfaces culled, the glow layer and the light cards added on top (colour x alpha). Orbit groups stand at their start angle.
The figure is a plain player-model box figure with the follower's real skin (no armour); the held pose is computed from the item's display transform and the renderer's grip rule.
"""
import math
import os
import sys

import bpy
import numpy as np
from mathutils import Matrix, Vector
from PIL import Image, ImageDraw, ImageFont

HERE = os.path.dirname(os.path.abspath(__file__))
OUT, NEW = os.path.join(HERE, "..", "renders"), os.path.join(HERE, "..", "meshes")
MOD = os.path.abspath(os.path.join(HERE, *[".."] * 7, "src", "main", "resources", "assets", "anime_multiverse"))
L1, L2 = Vector((.2, 1, -.7)).normalized(), Vector((-.2, 1, .7)).normalized()
R = math.radians
Rx, Ry, Rz = [lambda a, ax=ax: Matrix.Rotation(R(a), 4, ax) for ax in "XYZ"]
T = Matrix.Translation

#        item: (follower, skin slim?, what the game gives today, old unused mesh, front yaw, title)
INFO = {
    "cantors_cinderstaff": ("cinder_sage", 0, None, "cantors_cinderstaff", 0, "Cinder Sage (SSR mage) - Cantor's Cinderstaff"),
    "aurora_crook": ("aurora_maid", 1, None, "aurora_lantern", 0, "Aurora Maid (SSR healer) - Aurora Crook (new item)"),
    "zephyrs_sigh": ("gale_lancer", 1, "sword:iron", "zephyrs_sigh", 0, "Gale Lancer (SSR warrior) - Zephyr's Sigh"),
    "seraph_wing_halberd": ("war_doll", 1, "sword:diamond", "seraph_wing_halberd", 0, "War-Doll Seraph (SSSR warrior) - Seraph Wing Halberd"),
    "sunbrand": ("dawnbreaker", 0, "sword:netherite", "sunbrand", 0, "Dawnbreaker Knight (UR warrior) - Sunbrand"),
    "nightfalls_reach": ("void_fletcher", 1, "bow", "nightfalls_reach", 90, "Void Fletcher (SSSR archer) - Nightfall's Reach"),
    "cairnbreaker_maul": ("stonehide", 0, "sword:iron", "cairnbreaker_maul", 0, "Stonehide Brute (SR tank) - Cairnbreaker Maul"),
    "monolith_shield": ("stonehide", 0, None, "monolith_shield", 0, "Stonehide Brute (SR tank) - Monolith Shield"),
    "timekeepers_bulwark": ("clockwork", 0, "sword:diamond", "timekeepers_bulwark", 0, "Clockwork Golem (SSSR tank) - Timekeeper's Bulwark"),
}
SHIELDS = {"monolith_shield", "timekeepers_bulwark"}
STAFFS = {"cantors_cinderstaff", "aurora_crook"}


def reset(bg):
    bpy.ops.wm.read_factory_settings(use_empty=True)
    s = bpy.context.scene
    s.render.engine, s.cycles.device, s.cycles.samples, s.cycles.use_denoising = "CYCLES", "CPU", 12, False
    s.cycles.max_bounces = s.cycles.transparent_max_bounces = 48
    s.cycles.use_adaptive_sampling = False
    s.view_settings.view_transform, s.sequencer_colorspace_settings.name = "Raw", "Raw" if False else s.sequencer_colorspace_settings.name
    w = bpy.data.worlds.new("w")
    s.world = w
    w.use_nodes = True
    nt = w.node_tree
    b = nt.nodes["Background"]
    # a soft vertical fade behind the subject, in window space
    tc, sep, mr = nt.nodes.new("ShaderNodeTexCoord"), nt.nodes.new("ShaderNodeSeparateXYZ"), nt.nodes.new("ShaderNodeMixRGB")
    nt.links.new(tc.outputs["Window"], sep.inputs[0]); nt.links.new(sep.outputs["Y"], mr.inputs[0]); nt.links.new(mr.outputs[0], b.inputs["Color"])
    mr.inputs[1].default_value, mr.inputs[2].default_value = (*bg[0], 1), (*bg[1], 1)
    s.camera = bpy.data.objects.new("cam", bpy.data.cameras.new("cam"))
    s.collection.objects.link(s.camera)
    return s


def image(path):
    im = bpy.data.images.load(path, check_existing=True)
    im.colorspace_settings.name = "Non-Color"
    im.alpha_mode = "CHANNEL_PACKED"
    return im


def material(img, glow=None, cull=True):
    """glow None: cutout body, lit like an item; glow (r, g, b): colour x alpha added to what is behind"""
    m = bpy.data.materials.new("m")
    m.use_nodes = True
    nt = m.node_tree
    N, L = nt.nodes, nt.links
    N.clear()
    out, em, tr, mix, geo = [N.new("ShaderNode" + k) for k in ("OutputMaterial", "Emission", "BsdfTransparent", "MixShader", "NewGeometry")]
    t = N.new("ShaderNodeTexImage")
    t.image, t.interpolation = img, "Closest"

    def mth(op, a, b=None, c=None):
        n = N.new("ShaderNodeMath")
        n.operation = op
        for i, x in enumerate((a, b, c)):
            if x is not None:
                if hasattr(x, "links"):
                    L.new(x, n.inputs[i])
                else:
                    n.inputs[i].default_value = x
        return n.outputs[0]
    if glow is None:
        s = .4
        for l in (L1, L2):
            d = N.new("ShaderNodeVectorMath")
            d.operation = "DOT_PRODUCT"
            L.new(geo.outputs["Normal"], d.inputs[0])
            d.inputs[1].default_value = l
            s = mth("ADD", s, mth("MULTIPLY", mth("MAXIMUM", d.outputs["Value"], 0.0), .6))
        L.new(mth("MINIMUM", s, 1.0), em.inputs["Strength"])
        L.new(t.outputs["Color"], em.inputs["Color"])
        fac = mth("GREATER_THAN", t.outputs["Alpha"], .1)
        if cull:
            fac = mth("MULTIPLY", fac, mth("SUBTRACT", 1.0, geo.outputs["Backfacing"]))
        L.new(fac, mix.inputs[0]); L.new(tr.outputs[0], mix.inputs[1]); L.new(em.outputs[0], mix.inputs[2]); L.new(mix.outputs[0], out.inputs[0])
    else:
        mul = N.new("ShaderNodeMixRGB")
        mul.blend_type = "MULTIPLY"
        mul.inputs[0].default_value = 1
        L.new(t.outputs["Color"], mul.inputs[1])
        mul.inputs[2].default_value = (*glow, 1)
        L.new(mul.outputs[0], em.inputs["Color"])
        L.new(mth("MULTIPLY", t.outputs["Alpha"], mth("SUBTRACT", 1.0, geo.outputs["Backfacing"])), em.inputs["Strength"])
        add = N.new("ShaderNodeAddShader")
        L.new(tr.outputs[0], add.inputs[0]); L.new(em.outputs[0], add.inputs[1]); L.new(add.outputs[0], out.inputs[0])
    return m


def mesh_obj(faces, mat, name):
    """faces: list of 4 x (x y z u v), uv 0..1 with v down"""
    V, F, UV = [], [], []
    for f in faces:
        q = [f[0]]
        for p in f[1:]:
            if max(abs(p[i] - q[-1][i]) for i in range(3)) > 1e-5 and max(abs(p[i] - q[0][i]) for i in range(3)) > 1e-5:
                q.append(p)
        if len(q) < 3:
            continue
        F.append(range(len(V), len(V) + len(q)))
        V += [p[:3] for p in q]
        UV += [(p[3], 1 - p[4]) for p in q]
    me = bpy.data.meshes.new(name)
    me.from_pydata(V, [], F)
    ul = me.uv_layers.new()
    for l in me.loops:
        ul.data[l.index].uv = UV[l.vertex_index]
    me.materials.append(mat)
    o = bpy.data.objects.new(name, me)
    bpy.context.scene.collection.objects.link(o)
    return o


class Weapon:
    def __init__(self, item, old=False, suffix=""):
        d = os.path.join(MOD, "weapon_meshes") if old else NEW
        sk = os.path.join(MOD, "textures", "entity", "weapon") if old else NEW
        self.lay, self.grip, self.gripxyz = {}, None, None
        for line in open(os.path.join(d, item + suffix + ".txt")):
            v = line.split()
            if not v:
                continue
            if v[0] == "place":
                self.place = [float(x) for x in v[1:]]
            elif v[0] == "grip":
                self.grip = float(v[1])
            elif v[0] == "gripxyz":
                self.gripxyz = Vector([float(x) for x in v[1:4]])
            elif v[0] == "glow":
                self.glow = tuple(int(v[1][i:i + 2], 16) / 255 * float(v[4]) for i in (0, 2, 4))
            elif v[0] in ("q", "qn"):
                s = 5 if v[0] == "q" else 8
                a = np.array([float(x) for x in v[2:2 + 4 * s]]).reshape(4, s)
                n = np.array([float(x) for x in v[22:25]]) if s == 5 else a[:, 5:8].mean(0)
                self.lay.setdefault(int(v[1]), []).append((a[:, :5], n))
        self.skin, g = os.path.join(sk, item + ".png"), os.path.join(sk, item + "_glow.png")
        self.gtex = g if os.path.exists(g) else None
        ys = np.concatenate([q[:, 1] for q, _ in self.lay[0]])
        self.lo, self.hi = float(ys.min()), float(ys.max())
        if self.gripxyz is None:
            self.gripxyz = Vector((0, self.lo + (self.hi - self.lo) * (self.grip if self.grip is not None else .22), 0))
        P = np.concatenate([q[:, :3] for l in self.lay.values() for q, _ in l])
        self.box = P.min(0), P.max(0)

    def objects(self, M):
        body, glow = material(image(self.skin)), material(image(self.gtex), self.glow) if self.gtex else None
        for l, qs in self.lay.items():
            uv = lambda a: np.concatenate([a[:, :3], a[:, 3:] / 128], 1)
            if l != 2:
                mesh_obj([uv(a) for a, _ in qs], body, f"b{l}").matrix_world = M
            if l >= 2 and glow:
                sc = (self.hi - self.lo) * 4e-4
                mesh_obj([uv(a) + np.array([*(n * sc), 0, 0]) for a, n in qs], glow, f"g{l}").matrix_world = M

    def item(self):
        ox, oy, ang, sc, ymin = self.place
        return T((ox, oy, .5)) @ Rz(ang - 90) @ Matrix.Scale(sc, 4) @ T((0, -ymin, 0))


def shoot(eye, target, h, size, path, ortho=False, fov=35):
    s = bpy.context.scene
    c = s.camera
    eye, target = Vector(eye), Vector(target)
    f = (target - eye).normalized()
    r = f.cross(Vector((0, 1, 0))).normalized()
    u = r.cross(f)
    c.matrix_world = Matrix(((r.x, u.x, -f.x, eye.x), (r.y, u.y, -f.y, eye.y), (r.z, u.z, -f.z, eye.z), (0, 0, 0, 1)))
    c.data.clip_start, c.data.clip_end = .01, 5000
    c.data.type, c.data.sensor_fit = ("ORTHO" if ortho else "PERSP"), "VERTICAL"
    c.data.ortho_scale = h
    c.data.angle = R(fov)
    s.render.resolution_x, s.render.resolution_y = size
    s.render.filepath = path
    s.render.image_settings.file_format = "PNG"
    bpy.ops.render.render(write_still=True)
    return Image.open(path).convert("RGB")


BG = ((.075, .08, .11), (.17, .18, .24))
DAY = ((.30, .36, .33), (.44, .52, .62))
TMP = os.environ.get("TMPDIR", "/tmp")


def font(n):
    return ImageFont.load_default(n)


def view(w, yaw, pitch, size, bg=BG, ctr=None, span=None):
    """one tile of a weapon standing upright (mesh space)"""
    reset(bg)
    w.objects(Matrix.Identity(4))
    lo, hi = w.box
    c = Vector(ctr) if ctr else Vector((lo + hi) / 2)
    span = span or (hi[1] - lo[1]) * 1.06
    d = Vector((math.sin(R(yaw)) * math.cos(R(pitch)), math.sin(R(pitch)), math.cos(R(yaw)) * math.cos(R(pitch))))
    dist = span / 2 / math.tan(R(12))
    return shoot(c + d * dist, c, span, size, os.path.join(TMP, "t.png"), fov=24)


def label(im, text, sub=None, n=17):
    d = ImageDraw.Draw(im)
    d.text((8, 6), text, fill=(235, 238, 245), font=font(n), stroke_width=2, stroke_fill=(20, 22, 30))
    if sub:
        d.text((8, 28), sub, fill=(190, 196, 210), font=font(12), stroke_width=2, stroke_fill=(20, 22, 30))
    return im


HEAD = dict(cantors_cinderstaff=((0, 71, 0), 38), aurora_crook=((7, 69, 0), 40), zephyrs_sigh=((0, 95, 0), 48), seraph_wing_halberd=((0, 95, 0), 46), sunbrand=((0, 6, 0), 48),
            nightfalls_reach=((0, 0, 0), 34), cairnbreaker_maul=((0, 50, 0), 34), monolith_shield=((0, 0, 0), 52), timekeepers_bulwark=((0, 0, 0), 52))


def sheet(item):
    old, new = Weapon(INFO[item][3], True), Weapon(item)
    fy, H = INFO[item][4], 860
    wide = 430 if item in SHIELDS or item == "sunbrand" or item == "seraph_wing_halberd" else 330
    if item in SHIELDS:
        H = 520
    t = [label(view(old, fy, 0, (wide, H)), "BEFORE", "registered model, no follower holds it"), label(view(new, fy, 0, (wide, H)), "AFTER front"),
         label(view(new, fy + 90, 0, (wide - 60, H)), "side"), label(view(new, fy + (145 if item in SHIELDS else 35), 16, (wide, H)), "back 3/4" if item in SHIELDS else "3/4")]
    c, sp = HEAD[item]
    t.append(label(view(new, fy + 28, 14, (H if H < 600 else 700, H), ctr=c, span=sp), "close"))
    save(t, INFO[item][5], item + "_sheet.png")


def save(tiles, title, name, foot="Offline render of the mesh files (Blender as rasteriser). Not an in-game picture. Glow drawn at its brightest pulse."):
    h = tiles[0].height
    W = sum(i.width for i in tiles) + 4 * (len(tiles) - 1)
    im = Image.new("RGB", (W, h + 62), (14, 15, 20))
    d = ImageDraw.Draw(im)
    d.text((10, 7), title, fill=(245, 240, 225), font=font(20))
    d.text((10, h + 42), foot, fill=(140, 146, 160), font=font(12))
    x = 0
    for i in tiles:
        im.paste(i, (x, 36))
        x += i.width + 4
    os.makedirs(OUT, exist_ok=True)
    im.save(os.path.join(OUT, name), optimize=True)
    print("wrote", name, im.size)


# ---------------------------------------------------------------------------------------------- the figure
def cuboid(x, y, z, w, h, d, u, v, inf=0.0, tw=64, th=64):
    """a player-model box (model space: y down, px) with the vanilla box uv"""
    x0, y0, z0, x1, y1, z1 = x - inf, y - inf, z - inf, x + w + inf, y + h + inf, z + d + inf
    f = lambda pts, r: [(*p, q[0] / tw, q[1] / th) for p, q in zip(pts, ((r[2], r[1]), (r[0], r[1]), (r[0], r[3]), (r[2], r[3])))]
    A, B, C, D, E, F, G, H = (x0, y0, z0), (x1, y0, z0), (x1, y1, z0), (x0, y1, z0), (x0, y0, z1), (x1, y0, z1), (x1, y1, z1), (x0, y1, z1)
    return [f([F, B, C, G], (u + d + w, v + d, u + d + w + d, v + d + h)), f([A, E, H, D], (u, v + d, u + d, v + d + h)), f([F, E, A, B], (u + d, v, u + d + w, v + d)),
            f([C, D, H, G], (u + d + w, v + d, u + d + 2 * w, v)), f([B, A, D, C], (u + d, v + d, u + d + w, v + d + h)), f([E, F, G, H], (u + 2 * d + w, v + d, u + 2 * d + 2 * w, v + d + h))]


WORLD = Matrix.Diagonal((-1 / 16, -1 / 16, 1 / 16, 1)) @ T((0, -24, 0))


def figure(npc, slim, ra, la, legs=(0, 0)):
    mat = material(image(os.path.join(MOD, "textures", "entity", "gacha", npc + ".png")), cull=False)
    a = 3 if slim else 4
    pr, pl = T((-5, 2.5 if slim else 2, 0)), T((5, 2.5 if slim else 2, 0))
    Mr = pr @ Rz(ra[2]) @ Ry(ra[1]) @ Rx(ra[0])
    Ml = pl @ Rz(la[2]) @ Ry(la[1]) @ Rx(la[0])
    for name, M, boxes in (("head", Matrix.Identity(4), [(-4, -8, -4, 8, 8, 8, 0, 0, 0), (-4, -8, -4, 8, 8, 8, 32, 0, .5)]), ("body", Matrix.Identity(4), [(-4, 0, -2, 8, 12, 4, 16, 16, 0), (-4, 0, -2, 8, 12, 4, 16, 32, .25)]),
                           ("ra", Mr, [(-(a - 1), -2, -2, a, 12, 4, 40, 16, 0), (-(a - 1), -2, -2, a, 12, 4, 40, 32, .25)]), ("la", Ml, [(-1, -2, -2, a, 12, 4, 32, 48, 0), (-1, -2, -2, a, 12, 4, 48, 48, .25)]),
                           ("rl", T((-1.9, 12, 0)) @ Rx(legs[0]), [(-2, 0, -2, 4, 12, 4, 0, 16, 0), (-2, 0, -2, 4, 12, 4, 0, 32, .25)]), ("ll", T((1.9, 12, 0)) @ Rx(legs[1]), [(-2, 0, -2, 4, 12, 4, 16, 48, 0), (-2, 0, -2, 4, 12, 4, 0, 48, .25)])):
        mesh_obj([f for b in boxes for f in cuboid(*b)], mat, name).matrix_world = WORLD @ M
    return Mr, Ml


HANDHELD = dict(r=(0, -90, 55), t=(0, 4, .5), s=.85)
BOW = dict(r=(-80, 260, -40), t=(-1, -2, 2.5), s=.9)
SHIELD_L = dict(r=(0, 90, 0), t=(10, 6, 12), s=1.0)
SHIELD_R = dict(r=(0, 90, 0), t=(10, 6, -4), s=1.0)


def held(M, disp, left=False, item=None, grip=None, turn=0, slim=False):
    """item space -> world for a stack in the hand of arm matrix M (ItemInHandLayer + ItemTransform.apply); grip (item space) lands in the fist, as WeaponRenderer's grip rule does"""
    i = -1 if left else 1
    px = Matrix.Scale(16, 4)
    r, t, s = disp["r"], disp["t"], disp["s"]
    base = M @ px @ Rx(-90) @ Ry(180) @ T((i / 16, .125, -.625)) @ T((i * t[0] / 16, t[1] / 16, t[2] / 16)) @ Rx(r[0]) @ Ry(i * r[1]) @ Rz(i * r[2]) @ Matrix.Scale(s, 4) @ T((-.5, -.5, -.5))
    if grip is not None:
        fist = M @ Vector(((-1 if not slim else -.5) * i, 9.0, 0))
        base = T(fist - base @ grip) @ base
        if turn:
            base = T(fist) @ Rx(turn) @ T(-fist) @ base
    return WORLD @ base


SW = ["                ", "             kkk", "            klHk", "           klHlk", "          klHlk ", "         klHlk  ", "        klHlk   ", "       klHlk    ", "  kk  klHlk     ", "  kLkklHlk      ", "   kLklLk       ", "   kLLkk        ",
      "    kLLk        ", "  bBkkLLk       ", " kBb  kkk       ", " kk             "]
BW = ["   kkkkkkk      ", "  kBbbbbbkkk   ", "      kkkbbkw  ", "         kbbk  ", "        w kbbk ", "       w   kbk ", "      w    kbk ", "     w     kbk ", "    w      kbk ", "   w      kbk  ", "  w       kbk  ", " w       kbk   ", " kw     kbk    ", "  k            "]
PAL = {"iron": ("444444", "d8d8d8", "ffffff"), "diamond": ("0e3f36", "33ebcb", "a1fbe8"), "netherite": ("111111", "4d494d", "737173"), "bow": ("493615", "896727", "ffffff")}


def vanilla(kind, M):
    """a stand-in for the vanilla item: a small extruded sprite drawn here (the game's own texture is not in this repo)"""
    rows, p = (BW, PAL["bow"]) if kind == "bow" else (SW, PAL[kind.split(":")[1]])
    c = dict(k=p[0], l=p[1], L=p[1], H=p[2], b="896727", B="493615", w="dddddd")
    im = Image.new("RGBA", (16, 16))
    F = []
    for j, row in enumerate(rows):
        for i, ch in enumerate(row[:16]):
            if ch != " ":
                h = c[ch]
                im.putpixel((i, j), (int(h[:2], 16), int(h[2:4], 16), int(h[4:], 16), 255))
                for f in cuboid(i, 15 - j, 7.5, 1, 1, 1, 0, 0):
                    F.append([(*[q / 16 for q in v[:3]], (i + .5) / 16, (j + .5) / 16) for v in f])
    path = os.path.join(TMP, "v_%s.png" % kind.replace(":", "_"))
    im.save(path)
    mesh_obj(F, material(image(path), cull=False), "vanilla").matrix_world = M


def hold(item, what):
    npc, slim, today, oldid = INFO[item][:4]
    reset(DAY)
    ra, la, legs = [-18, 0, 4], [2, 0, -4], (8, -8)
    if what == "after":
        if item in STAFFS:
            ra = [-38, 0, 6]
        if item == "nightfalls_reach":
            ra, la = [-90, -6, 0], [-88, 40, 0]
    if item in SHIELDS and what != "today":
        la = [-22, 10, -4]
    Mr, Ml = figure(npc, slim, ra, la, legs)
    if what == "today":
        if today:
            vanilla(today, held(Mr, BOW if today == "bow" else HANDHELD))
        elif item == "monolith_shield":
            vanilla("sword:iron", held(Mr, HANDHELD))
        return
    ids = [(item if what == "after" else oldid, item in SHIELDS)]
    if npc == "stonehide":                                              # he carries both
        ids = [("cairnbreaker_maul", False), ("monolith_shield", True)]
    for i, sh in ids:
        w = Weapon(i, what != "after", "_pull3" if i == "nightfalls_reach" and what == "after" else "")
        if sh:
            w.objects(held(Ml, SHIELD_L, True) @ w.item())
        else:
            g = w.item() @ w.gripxyz
            w.objects(held(Mr, BOW if "nightfall" in i else HANDHELD, grip=g, turn=(TURN.get(i, 0) if what == "after" else 0), slim=slim) @ w.item())


TURN = dict(cantors_cinderstaff=-110, aurora_crook=-110)               # followers only: a caster at rest carries the staff upright


def hand(item):
    out = []
    for what, t, s in (("today", "TODAY IN GAME", "stand-in for the vanilla item" if INFO[item][2] or item == "monolith_shield" else "empty hands"), ("old", "EXISTING MODEL", "registered, but not given to followers"), ("after", "REMADE", None)):
        hold(item, what)
        eye = Vector((1.6, 1.55, -5.4))
        a = shoot(eye, (.1, 1.12, -.12), 0, (520, 760), os.path.join(TMP, "h.png"), fov=29)
        out.append(label(a, t, s))
        if what == "after":
            b = shoot((5.6, 1.4, -.9), (0, 1.12, -.3), 0, (520, 760), os.path.join(TMP, "h.png"), fov=29)
            out.append(label(b, "REMADE, side"))
    save(out, INFO[item][5] + "   in hand", item + "_hand.png", "Offline render on a box figure with the follower's real skin (no armour), held by the item's display transform. Not an in-game picture.")


if __name__ == "__main__":
    for i in sys.argv[2:] or INFO:
        {"sheet": sheet, "hand": hand}[sys.argv[1]](i)
