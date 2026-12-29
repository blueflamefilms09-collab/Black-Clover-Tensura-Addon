"""The kit of the followers with an animal's body: cubes with their own painted, light-baked faces (Blender), written as a follower look (bake_looks.py's file).
Runs in Blender's Python (needs numpy, pillow): <blender python> -B tools/followers/beasts/dragon.py | wolf.py      FOLLOWER_OUT = another assets folder for a try-out
Space: pixels (1/16 block), x = the animal's left, y up, z forward, the ground at 0; the follower stands at 0 0 0. In a cube z runs along it (its tip is +z), y is its top."""
import json, math, os, sys
import bpy, numpy as np
from mathutils import Matrix, Vector
from mathutils.bvhtree import BVHTree
from PIL import Image
sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, ".."))
import bake_looks as BL
DENS = 2                                  # painted pixels to a pixel of the model
V = lambda *a: np.array(a, float); unit = lambda v: np.asarray(v, float) / max(1e-9, np.linalg.norm(v))
hx = lambda s: np.array([[int(c[i:i + 2], 16) for i in (0, 2, 4)] for c in s.split()], float)
def rot(x=0, y=0, z=0):
    """degrees; x: the tip goes down, y: the tip goes to its left, z: the top goes to its right"""
    a, b, c = map(math.radians, (x, y, z)); return np.array(Matrix.Rotation(b, 3, "Y") @ Matrix.Rotation(a, 3, "X") @ Matrix.Rotation(c, 3, "Z"))
def frame(d, up=(0, 1, 0)):
    z = unit(d); x = np.cross(up, z); x = unit(x) if np.linalg.norm(x) > 1e-4 else V(1, 0, 0); return np.stack([x, np.cross(z, x), z], 1)
def spline(p, n):
    p = [np.asarray(q, float) for q in p]; p = [2 * p[0] - p[1]] + p + [2 * p[-1] - p[-2]]; o = []
    for i in range(n + 1): t = i / n * (len(p) - 3); k = min(int(t), len(p) - 4); f = t - k; a, b, c, d = p[k:k + 4]; o.append(.5 * (2 * b + (c - a) * f + (2 * a - 5 * b + 4 * c - d) * f * f + (3 * b - a - 3 * c + d) * f ** 3))
    return o
FACES = (("front", 2, 1), ("back", 2, -1), ("left", 0, 1), ("right", 0, -1), ("top", 1, 1), ("bottom", 1, -1))

class Beast:
    def __init__(s, card, painters, seed=5, shade=.78): s.shade = shade; s.card, s.paint, s.groups, s.cubes, s.sheets, s.rng, s.extra = card, painters, [], [], [], np.random.default_rng(seed), []
    def group(s, name, pivot, parent=None, **k): s.groups.append(dict(name=name, pivot=V(*pivot), parent=parent, **k)); return name
    def box(s, grp, mat, c, size, R=None, taper=1., tz=None, skip="", lit=False, cull=True): s.cubes.append(dict(grp=grp, mat=mat, c=np.asarray(c, float), h=np.asarray(size, float) / 2, R=np.eye(3) if R is None else np.asarray(R, float), taper=taper, tz=taper if tz is None else tz, skip=skip.split(), lit=lit, cull=cull))
    def seg(s, grp, mat, a, b, w, d, up=(0, 1, 0), over=1., **k): a, b = V(*a), V(*b); s.box(grp, mat, (a + b) / 2, (w, d, np.linalg.norm(b - a) * over), frame(b - a, up), **k)
    def tube(s, grp, mat, pts, n, r0, r1, over=1.12, up=(0, 1, 0), **k):
        q = spline(pts, n)
        for i in range(n): f = (i + .5) / n; r = r0 + (r1 - r0) * f; s.seg(grp, mat, q[i], q[i + 1], r, r, up, over, taper=1 - .1 * (r0 > r1), **k)
        return q
    def sheet(s, grp, mat, G, uv, lit=False): s.sheets.append((grp, mat, np.asarray(G, float), np.asarray(uv, float), lit))          # a skin: rows of points, and what the painter gets for each (a, b)
    def corners(s, c):
        o = []
        for name, ax, sg in FACES:
            if name in c["skip"]: continue
            h = c["h"]; a, b = [i for i in range(3) if i != ax]
            if ax == 2: u, v = V(sg, 0, 0), V(0, -1, 0)
            elif ax == 0: u, v = V(0, 0, -sg), V(0, -1, 0)
            else: u, v = V(1, 0, 0), V(0, 0, sg)
            n = V(0, 0, 0); n[ax] = sg; loc = [(n - u - v) * h, (n + u - v) * h, (n + u + v) * h, (n - u + v) * h]; w, hh = 2 * abs(u @ h), 2 * abs(v @ h)
            o.append((name, loc, w, hh))
        return o
    def bend(s, c, p):
        p = np.asarray(p, float); f = (p[..., 2] / max(1e-6, c["h"][2]) + 1) / 2; q = p.copy(); q[..., 0] *= 1 + (c["taper"] - 1) * f; q[..., 1] *= 1 + (c["tz"] - 1) * f; return q @ c["R"].T + c["c"]
    def inside(s, c, p):
        q = (p - c["c"]) @ c["R"]; f = np.clip((q[:, 2] / max(1e-6, c["h"][2]) + 1) / 2, 0, 1); return (np.abs(q[:, 2]) < c["h"][2] - .02) & (np.abs(q[:, 0]) < c["h"][0] * (1 + (c["taper"] - 1) * f) - .02) & (np.abs(q[:, 1]) < c["h"][1] * (1 + (c["tz"] - 1) * f) - .02)
    def build(s, blend=None):
        """every face that can be seen: its corners, its paint; then the light round it is baked in"""
        F = []; solid = [c for c in s.cubes if c["cull"]]; g = np.linspace(.04, .96, 7)
        for c in s.cubes:
            for name, loc, w, h in s.corners(c):
                tl, tr, br, bl = loc; grid = lambda us, vs: tl + us[None, :, None] * (tr - tl) + vs[:, None, None] * (bl - tl); p = s.bend(c, grid(g, g)).reshape(-1, 3)
                if any(o is not c and o["grp"] == c["grp"] and s.inside(o, p).all() for o in solid): continue
                nw, nh = max(1, round(w * DENS)), max(1, round(h * DENS)); L = grid((np.arange(nw) + .5) / nw, (np.arange(nh) + .5) / nh); im = s.paint[c["mat"]](L, c["h"], name, s.rng)
                F.append(dict(grp=c["grp"], q=s.bend(c, np.array(loc)), im=im, at=s.bend(c, L), lit=c["lit"], ao=not c["lit"]))
        for grp, mat, G, uv, lit in s.sheets:
            for i in range(len(G) - 1):
                for j in range(len(G[0]) - 1):
                    q = np.array([G[i, j], G[i, j + 1], G[i + 1, j + 1], G[i + 1, j]]); w = max(np.linalg.norm(q[1] - q[0]), np.linalg.norm(q[2] - q[3])); h = max(np.linalg.norm(q[3] - q[0]), np.linalg.norm(q[2] - q[1])); nw, nh = max(1, round(w * DENS)), max(1, round(h * DENS))
                    a, b = (np.arange(nw) + .5) / nw, (np.arange(nh) + .5) / nh; mix = lambda T: (T[i, j] * (1 - a)[None, :, None] + T[i, j + 1] * a[None, :, None]) * (1 - b)[:, None, None] + (T[i + 1, j] * (1 - a)[None, :, None] + T[i + 1, j + 1] * a[None, :, None]) * b[:, None, None]
                    im = s.paint[mat](mix(uv), mix(G), "sheet", s.rng)
                    if (im[..., 3] > 25).any(): F.append(dict(grp=grp, q=q, im=im, at=mix(G), lit=lit, ao=True, sheet=True))
        tree = BVHTree.FromPolygons([Vector(p) for f in F if not f["lit"] for p in f["q"]], [tuple(range(4 * i, 4 * i + 4)) for i in range(sum(not f["lit"] for f in F))]); rs = np.random.default_rng(1).normal(size=(20, 3)); rs /= np.linalg.norm(rs, axis=1)[:, None]
        for f in F:
            q = f["q"]; n = unit(np.cross(q[2] - q[0], q[3] - q[1])) * -1; f["n"] = n
            if not f["ao"]: continue
            way = rs * np.sign(rs @ n)[:, None] * 1. + n * .35; way /= np.linalg.norm(way, axis=1)[:, None]; H, W = f["im"].shape[:2]; dim = np.zeros((H, W)); step = 2 if H * W > 60 else 1
            for y in range(0, H, step):
                for x in range(0, W, step):
                    p = Vector(f["at"][y, x] + n * .06); k = 0
                    for r in way:
                        hit = tree.ray_cast(p, Vector(r), 9.)[3]
                        if hit is not None: k += 1 - hit / 9.
                    dim[y:y + step, x:x + step] = k / len(way)
            sky = .86 + .14 * (n[1] if not f.get("sheet") else 1); lo = np.round((1 - s.shade * dim) * sky * 14) / 14; f["im"] = f["im"].copy(); f["im"][..., :3] *= lo[..., None]
        s.faces = F; s.pack()
        if blend: s.blend(blend)
    def pack(s, W=512):
        F = s.faces; x = y = row = 0; at = {}
        for i in sorted(range(len(F)), key=lambda i: (-F[i]["im"].shape[0], -F[i]["im"].shape[1])):
            h, w = F[i]["im"].shape[:2]
            if x + w > W: x, y, row = 0, y + row, 0
            at[i] = (x, y); x += w; row = max(row, h)
        s.pic = np.zeros((y + row, W, 4), "uint8")
        for i, (x, y) in at.items(): im = F[i]["im"]; h, w = im.shape[:2]; s.pic[y:y + h, x:x + w] = im.clip(0, 255).astype("uint8"); F[i]["uv"] = V(x, y), V(x + w, y), V(x + w, y + h), V(x, y + h)
    def blend(s, path):
        bpy.ops.wm.read_factory_settings(use_empty=True); im = bpy.data.images.new(s.card, s.pic.shape[1], s.pic.shape[0], alpha=True); im.pixels.foreach_set((s.pic[::-1] / 255.).astype("float32").ravel()); im.pack(); m = bpy.data.materials.new(s.card); m.use_nodes = True; t = m.node_tree.nodes.new("ShaderNodeTexImage"); t.image = im; t.interpolation = "Closest"
        b = m.node_tree.nodes["Principled BSDF"]; m.node_tree.links.new(t.outputs[0], b.inputs["Base Color"]); m.node_tree.links.new(t.outputs[1], b.inputs["Alpha"]); H, W = s.pic.shape[:2]; made = {}
        for g in s.groups:
            fs = [f for f in s.faces if f["grp"] == g["name"]]; me = bpy.data.meshes.new(g["name"]); z = lambda p: (p[0] / 16, -p[2] / 16, p[1] / 16); pv = np.array(z(g["pivot"])); me.from_pydata([np.array(z(p)) - pv for f in fs for p in f["q"][::-1]], [], [tuple(range(4 * i, 4 * i + 4)) for i in range(len(fs))])
            if fs: me.uv_layers.new().data.foreach_set("uv", [c for f in fs for u in f["uv"][::-1] for c in (u[0] / W, 1 - u[1] / H)]); me.materials.append(m)
            o = bpy.data.objects.new(g["name"], me); bpy.context.scene.collection.objects.link(o); up = made.get(g["parent"]); o.location = pv - (up[1] if up else 0); o.parent = up[0] if up else None; made[g["name"]] = (o, pv)
        bpy.ops.wm.save_as_mainfile(filepath=path, compress=True)
    def write(s):
        kit = s
        class L(BL.Look):
            def __init__(me):
                me.card, me.groups, me.quads, me.images, me.pulses, me.cubes = kit.card, [], [], [], [("FFFFFF", 0., 1., 1.)], len(kit.cubes); me.spec = {"skin": "none"}; me.slim = False; me.swing, me.out = (0, 0), (0, 0); me.pivot = {l: V(0, 24, 0) for l in BL.LIMBS}; n = {}
                for g in kit.groups:
                    k = {q: v for q, v in g.items() if q not in ("name", "pivot", "parent")}; n[g["name"]] = me.group(g["name"], "body", -1 if g["parent"] is None else n[g["parent"]], g["pivot"] / 16, **k)
                T = me.image("skin", kit.pic)
                for f in kit.faces: me.quad(n[f["grp"]], f["q"] / 16, np.array(f["uv"]), T, f["n"], int(f["lit"]))
                for add in kit.extra: add(me, n)
                me.part(); me.check()
            def at(me, p): return p
            def write(me):
                op = BL.Image.open; BL.Image.open = lambda p, *a: Image.new("RGBA", (64, 64)) if p == "none" else op(p, *a)          # the player's skin under it: nothing
                try: BL.Look.write(me)
                finally: BL.Image.open = op
        L().write()
    def weapon(s, grp, mesh, put, light=1.):
        """a weapon of the follower worn on the body: put(points) -> pixels here"""
        def add(me, n):
            Q, orbit, glow = BL.mesh_file(mesh + ".txt"); im, gl = Image.open(mesh + ".png"), Image.open(mesh + "_glow.png"); T, G = me.image("w", im), me.image("wg", gl); me.pulses.append((glow[0], glow[1], glow[2] * light, glow[3] * light)); k = im.width / 128
            for l, q in Q:
                p = put(q[:, :3]) / 16; w = np.cross(p[2] - p[0], p[3] - p[1])
                if l != 2: me.solid(n[grp], p, q[:, 3:5] * k, T, w, 0, 0)
                if l >= 2: me.solid(n[grp], p, q[:, 3:5] * k, G, w, 2, len(me.pulses) - 1)
        s.extra.append(add)
# ------------------------------------------------ paint. L = where each painted pixel lies in the cube (pixels), h = half the cube, side = which face
def noise(L, rng, size, salt=0):
    q = np.floor(np.asarray(L) / size).astype(int); k = q[..., 0] * 73856093 ^ q[..., 1] * 19349663 ^ q[..., 2] * 83492791 ^ (salt * 2654435 + 97); k = (k ^ (k >> 13)) * 1274126177 & 0xFFFFFF; return k / 0xFFFFFF
def ramp(r, i, a=None): i = np.clip(i, 0, len(r) - 1.001); lo = np.floor(i).astype(int); f = np.round((i - lo) * 3)[..., None] / 3; c = r[lo] * (1 - f) + r[lo + 1] * f; return np.dstack([c, np.full(i.shape, 255.) if a is None else a])
def plane(L, side): return {"front": (L[..., 0], -L[..., 1]), "back": (L[..., 0], -L[..., 1]), "left": (L[..., 1], L[..., 2]), "right": (L[..., 1], L[..., 2]), "top": (L[..., 0], L[..., 2]), "bottom": (L[..., 0], L[..., 2])}[side]     # across, along
def rim(L, h, side):
    """0 at the edge of the face .. in pixels"""
    ax = {"front": (0, 1), "back": (0, 1), "left": (1, 2), "right": (1, 2), "top": (0, 2), "bottom": (0, 2)}[side]; return np.minimum(*(h[i] - np.abs(L[..., i]) for i in ax))
