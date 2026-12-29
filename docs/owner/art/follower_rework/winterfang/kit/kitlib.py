"""Tools for make_kit.py (the workshop first written for titan_of_ash/kit): bodies from hulls, lofts and carved sheets, unwrapped onto the cells of the sheet, shaded by their own hollows, baked in Blender and written as a Java file.
Blocks, y up, the front looks along +z. The corners of a face: the lower edge first (0, 1), then the upper one (2, 3), so Props can cut it at any height."""
import base64, gzip, math, os, struct, sys
import bpy, bmesh, numpy as np
from mathutils import Vector
from mathutils.bvhtree import BVHTree
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE); sys.dont_write_bytecode = True
from paint_kit import AT
V = lambda *a: np.array(a[0] if len(a) == 1 else a, float); unit = lambda v: v / max(1e-9, np.linalg.norm(v)); R = np.random.RandomState(4); T = math.tau; mix = lambda a, b, k: a + (b - a) * k
MATTE, METAL, GEM, GLOW, LEAF = range(5); SOFT = GEM | 256; W = V(1, 1, 1); Q, MODELS = [], {}
def quad(p, uv, col=W, kind=MATTE): Q.append(([V(x) for x in p], [tuple(map(float, x)) for x in uv], [V(col)] * 4 if np.ndim(col[0]) == 0 else [V(x) for x in col], 0, kind))
def place(n, st, off, free=True):
    """points in pixels -> their place in the cell: shifted as a whole into it, squeezed only when bigger than it"""
    x, y, a, b = AT[n]; st = np.array(st, float); lo, hi = st.min(0), st.max(0); size = np.maximum(hi - lo, 1e-6); room = V(a - .5, b - .5); k = np.minimum(1, room / size); st = (st - lo) * k; gap = room - size * k; o = V(off[0] % 1, off[1] % 1) * gap
    return [(x + .25 + s + o[0], y + b - .25 - t - o[1]) for s, t in st]
def flat(p, n):
    a = int(np.argmax(np.abs(n))); return (p[2] * -np.sign(n[0]), p[1]) if a == 0 else (p[0], -p[2] * np.sign(n[1])) if a == 1 else (p[0] * np.sign(n[2]), p[1])
ICE, SMOOTH = {"glass", "berg", "core", "frost"}, {"glass", "berg", "core", "frost", "snow"}                       # these cells are one long gradient each, root below and tip above: a body wears it as ONE picture
class Fit:
    """how one body wears a cell: t = how far along its way (0 root, 1 tip), s = across, from its left rim"""
    def __init__(o, pts, along=None):
        o.ax = unit(V((0, 1, 0) if along is None else along)); a = unit(np.cross(o.ax, V(0, 0, 1) if abs(o.ax[2]) < .9 else V(1, 0, 0))); o.side = (a, np.cross(o.ax, a)); o.rng = [(min(q), max(q)) for q in ([V(x) @ d for x in pts] for d in (o.ax, *o.side))]
    def uv(o, p, n, cell, k):
        x, y, a, b = AT[cell]; i = 0 if abs(n @ o.side[0]) < abs(n @ o.side[1]) else 1; (l0, l1), (s0, s1) = o.rng[0], o.rng[1 + i]
        if cell == "leo": return [(x + .5 + min(a - 1, (q @ o.side[i] - s0) * k + 18 * i), y + b - .5 - min(b - 1, (q @ o.ax - l0) * k)) for q in p]
        wide = min(a - 1, max(9, (s1 - s0) * k)); return [(x + .5 + wide * (q @ o.side[i] - s0) / max(1e-6, s1 - s0), y + b - .5 - (b - 1) * (q @ o.ax - l0) / max(1e-6, l1 - l0)) for q in p]
def face(p, cell, col=W, kind=MATTE, k=14., tint=.05, out=None, along=None, uv=None):
    """one face (3 or 4 corners) seen along the strongest side of its normal; along = the picture's upward way"""
    p = [V(x) for x in p]; n = unit(np.cross(p[1] - p[0], p[2] - p[0]) + (np.cross(p[2] - p[0], p[3] - p[0]) if len(p) == 4 else 0))
    if out is not None and n @ V(out) < 0: p = p[::-1]; n = -n
    if along is not None: v = unit(V(along) - n * (V(along) @ n)); u = np.cross(v, n); st = [(x @ u * k, x @ v * k) for x in p]
    else: st = [V(flat(x, n)) * k for x in p]
    off = R.rand(), R.rand()
    if uv is None: uv = place(cell, st, off)
    else: tint = 0; R.rand()
    if (cell in SMOOTH or cell == "leo") and kind in (MATTE, METAL): kind = SOFT
    if np.ndim(col) == 1: col = [V(col)] * len(p)
    if len(p) == 3: p, uv, col = [*p, p[2]], [*uv, uv[2]], [*col, col[2]]
    f = 1 + (R.rand() - .5) * 2 * tint if tint else 1; quad(p, uv, [c * f for c in col], kind)
def mesh(bm, cell, col=W, kind=MATTE, k=14., tint=.05, top=None, along=None, skip=None, own=None):
    """a bmesh as faces; top = (cell, how level): what lies on the faces that look up; skip = a direction nobody sees"""
    bmesh.ops.triangulate(bm, faces=bm.faces[:]); bmesh.ops.join_triangles(bm, faces=bm.faces[:], angle_face_threshold=.40, angle_shape_threshold=1.5, cmp_seam=False, cmp_sharp=False, cmp_uvs=False, cmp_vcols=False, cmp_materials=False)
    bm.normal_update(); fit = Fit([V(*v.co) for v in bm.verts], along)
    for f in bm.faces:
        n = unit(V(*f.normal)); p = [V(*v.co) for v in f.verts]
        if skip is not None and n @ unit(V(skip)) > .8: continue
        c = top[0] if top and n[1] > top[1] else cell; x, y, a, b = AT[c]; w = [V(col)] * len(p)
        uv = [(x + .5 + (a - 1) * own[v][0], y + b - .5 - (b - 1) * own[v][1]) for v in f.verts] if own and c in SMOOTH else fit.uv(p, n, c, k) if c in SMOOTH or c == "leo" else None
        if c in ("snow", "leo"): w = [V(col) * mix(V(.68, .80, .96), V(.98, .99, 1), min(1, .75 + .75 * v.normal.y)) / (.86 + .16 * n[1]) for v in f.verts]                                                            # snow and the ice cats have no edges: each corner is lit by the round body, not by its facet
        face(p, c, w, kind if c == cell else MATTE, k, tint, along=along if c == cell else None, uv=uv)
    bm.free()
def hull(pts, cell, *a, melt=.10, **q):
    bm = bmesh.new(); [bm.verts.new(tuple(p)) for p in pts]; r = bmesh.ops.convex_hull(bm, input=bm.verts[:]); bmesh.ops.delete(bm, geom=list({g for g in r["geom_interior"] + r["geom_unused"] if isinstance(g, bmesh.types.BMVert)}), context="VERTS")
    bmesh.ops.dissolve_limit(bm, angle_limit=melt, verts=bm.verts[:], edges=bm.edges[:]); bmesh.ops.recalc_face_normals(bm, faces=bm.faces[:]); mesh(bm, cell, *a, **q)
def both(pts, *a, **q): hull(pts, *a, **q); hull([(-p[0], p[1], p[2]) for p in pts], *a, **q)
def loft(rings, cell, *a, caps=(True, True), lay=None, **q):
    bm = bmesh.new(); r = [[bm.verts.new(tuple(p)) for p in g] for g in rings]; n = len(r[0])
    for x, y in zip(r, r[1:]): [bm.faces.new((x[i], x[(i + 1) % n], y[(i + 1) % n], y[i])) for i in range(n)]
    if caps[0]: bm.faces.new(r[0][::-1])
    if caps[1]: bm.faces.new(r[-1])
    vol = bm.calc_volume(signed=True) if all(caps) else sum((sum((V(*v.co) for v in f.verts), V(0, 0, 0)) / len(f.verts) - V(np.mean([p for g in rings for p in g], 0))) @ V(*f.normal) * f.calc_area() for f in (bm.normal_update(), bm.faces)[1])
    if vol < 0: bmesh.ops.reverse_faces(bm, faces=bm.faces[:])
    m = [np.mean([V(p) for p in g], 0) for g in rings]; far = np.cumsum([0, *[np.linalg.norm(y - x) for x, y in zip(m, m[1:])]]); far /= max(1e-6, far[-1])
    bm.normal_update(); mesh(bm, cell, *a, own={v: lay(i, j) if lay else (1 - abs(2 * j / n - 1), far[i]) for i, g in enumerate(r) for j, v in enumerate(g)}, **q)
def rings(rows, n=10, turn=.5, axis="y", sq=0., rough=0.):
    """level rings (height, half width x, half width z, middle x, middle z) of n corners; sq = how square they are"""
    out = []
    for h, a, b, *m in rows:
        mx, mz = (m + [0, 0])[:2]; g = []
        for j in range(n): t = T * (j + turn) / n; u, v = math.cos(t), math.sin(t); s = mix(1, min(1.42, 1 / max(abs(u), abs(v))), sq) * (1 + rough * (R.rand() - .5)); g.append((mx + u * a * s, h, mz + v * b * s) if axis == "y" else (mx + u * a * s, mz + v * b * s, h) if axis == "z" else (h, mx + u * a * s, mz + v * b * s))
        out.append(g)
    return out
def tube(way, cell, *a, n=6, **q):
    """a round thing along a way: rows of (place, half width)"""
    P = [V(p) for p, _ in way]; g = []; x = None
    for i, (p, r) in enumerate(way):
        d = unit(P[min(i + 1, len(P) - 1)] - P[max(i - 1, 0)]); x = (V(1, 0, 0) if abs(d[0]) < .9 else V(0, 1, 0)) if x is None else x; x = unit(x - d * (x @ d)); y = np.cross(d, x); g.append([P[i] + (x * math.cos(T * (j + .5) / n) + y * math.sin(T * (j + .5) / n)) * r for j in range(n)])
    loft(g, cell, *a, **q)
def box(x0, x1, y0, y1, z0, z1, cell, col=W, kind=MATTE, k=14., rough=0., only=None, **q):
    """six faces, its corners knocked about by rough"""
    c = {(i, j, l): V((x0, x1)[i], (y0, y1)[j], (z0, z1)[l]) + (R.rand(3) - .5) * 2 * rough for i in (0, 1) for j in (0, 1) for l in (0, 1)}; mid = V((x0 + x1) / 2, (y0 + y1) / 2, (z0 + z1) / 2)
    for name, f in (("-x", [(0, 0, 0), (0, 0, 1), (0, 1, 1), (0, 1, 0)]), ("+x", [(1, 0, 1), (1, 0, 0), (1, 1, 0), (1, 1, 1)]), ("-y", [(0, 0, 0), (1, 0, 0), (1, 0, 1), (0, 0, 1)]), ("+y", [(0, 1, 1), (1, 1, 1), (1, 1, 0), (0, 1, 0)]), ("-z", [(1, 0, 0), (0, 0, 0), (0, 1, 0), (1, 1, 0)]), ("+z", [(0, 0, 1), (1, 0, 1), (1, 1, 1), (0, 1, 1)])):
        if only and name not in only: continue
        p = [c[i] for i in f]; face(p, cell, col, kind, k, out=sum(p) / 4 - mid, **q)
def lump(c, r, cell, n=14, *a, wild=.14, **q): u = [V(math.cos(i * 2.39996) * math.sqrt(1 - h * h), h, math.sin(i * 2.39996) * math.sqrt(1 - h * h)) for i in range(n) for h in [1 - 2 * (i + .5) / n]]; hull([V(c) + v * V(r) * R.uniform(1 - wild, 1 + wild) for v in u], cell, *a, **q)
def carve(f, nu, nv, cell, col=W, kind=MATTE, u=(-1, 1), v=(0, 1), deep=.9, keep=None, sub=None, us=None, vs=None):
    """a carved sheet: f(u, v) -> place; the picture lies on it as one piece, hollows are darker and edges lighter; keep(u, v) says which faces are there"""
    x0, y0, a, b = AT[cell]; sx0, sy0, sa, sb = sub or (0, 0, 1, 1); U = us if us is not None else np.linspace(*u, nu + 1); Vv = vs if vs is not None else np.linspace(*v, nv + 1); nu, nv = len(U) - 1, len(Vv) - 1; G = np.array([[f(x, y) for x in U] for y in Vv]); C = np.ones((nv + 1, nu + 1))
    for j in range(nv + 1):
        for i in range(nu + 1):
            nb = [G[j, max(0, i - 1)], G[j, min(nu, i + 1)], G[max(0, j - 1), i], G[min(nv, j + 1), i]]; n = unit(np.cross(nb[1] - nb[0], nb[3] - nb[2])); d = np.mean([(q - G[j, i]) @ n for q in nb if np.linalg.norm(q - G[j, i]) > 1e-6]); C[j, i] = 1 - deep * d if d > 0 else 1 - .35 * deep * d
    C = np.clip(C, .42, 1.12)
    for j in range(nv):
        for i in range(nu):
            if keep and not keep((U[i] + U[i + 1]) / 2, (Vv[j] + Vv[j + 1]) / 2): continue
            q = [(j, i), (j, i + 1), (j + 1, i + 1), (j + 1, i)]; uv = [(x0 + .3 + (a - .6) * (sx0 + sa * (U[k] - U[0]) / (U[-1] - U[0])), y0 + b - .3 - (b - .6) * (sy0 + sb * (Vv[l] - Vv[0]) / (Vv[-1] - Vv[0]))) for l, k in q]; quad([G[x] for x in q], uv, [V(col) * C[x] for x in q], kind)
    return G
def shift(i0, off=(0, 0, 0), turn=None, scale=1.):
    """moves everything built since face i0: first scaled and turned (a 3 x 3 matrix), then shifted"""
    M = np.eye(3) if turn is None else np.array(turn)
    for i in range(i0, len(Q)): p, uv, c, a, k = Q[i]; Q[i] = ([M @ (x * scale) + V(off) for x in p], uv, c, a, k)
def rot(axis, deg):
    c, s = math.cos(math.radians(deg)), math.sin(math.radians(deg)); return {"x": np.array([[1, 0, 0], [0, c, -s], [0, s, c]]), "y": np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]]), "z": np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])}[axis]
def shade(f, i0=0):
    """a light of its own on every corner: f(place) -> factor"""
    for i in range(i0, len(Q)): p, uv, c, a, k = Q[i]; Q[i] = (p, uv, [x * f(y) for x, y in zip(c, p)], a, k)
def lower():
    for i, (p, uv, c, a, k) in enumerate(Q):
        s = max(range(4), key=lambda s: p[(s + 2) % 4][1] + p[(s + 3) % 4][1] - p[s][1] - p[(s + 1) % 4][1]); o = [(s + j) % 4 for j in range(4)]; Q[i] = ([p[j] for j in o], [uv[j] for j in o], [c[j] for j in o], a, k)
def done(name, far=1.2, low=.5): lower(); MODELS[name] = (list(Q), far, V(low * .80, low * 1.03, min(1, low * 1.36))); Q.clear()
def write(java, png, title):
    """into Blender: one object each with its unwrapping, the shade of joints and corners baked, the scene saved; then the Java file"""
    bpy.ops.wm.read_factory_settings(use_empty=True); mat = bpy.data.materials.new("kit"); mat.use_nodes = True; nt = mat.node_tree; bs = nt.nodes["Principled BSDF"]; at = nt.nodes.new("ShaderNodeVertexColor"); at.layer_name = "Col"; mx = nt.nodes.new("ShaderNodeMix"); mx.data_type = "RGBA"; mx.blend_type = "MULTIPLY"; mx.inputs[0].default_value = 1
    im = nt.nodes.new("ShaderNodeTexImage"); im.image = bpy.data.images.load(os.path.abspath(png)); im.interpolation = "Closest"; im.image.pack(); nt.links.new(im.outputs["Color"], mx.inputs[7]); nt.links.new(at.outputs["Color"], mx.inputs[6]); nt.links.new(mx.outputs[2], bs.inputs["Base Color"])
    gold = [unit(V(math.cos(i * 2.39996) * math.sqrt(1 - ((i + .5) / 40) ** 2), math.sin(i * 2.39996) * math.sqrt(1 - ((i + .5) / 40) ** 2), (i + .5) / 40)) for i in range(40)]; lines = []; X = 0
    for name, (faces, far, low) in MODELS.items():
        tree = BVHTree.FromPolygons([Vector(p) for f in faces for p in f[0]], [[4 * i + k for k in range(4)] for i in range(len(faces))]); out = []; same = {}; key = lambda x: tuple(np.round(x, 3))
        for p, uv, c, prt, kind in faces:
            n = unit(np.cross(p[2] - p[0], p[3] - p[1])); mid = sum(p) / 4; sh = []; t = unit(np.cross(n, V(.31, .87, .39))); b = np.cross(n, t)
            for x, col in zip(p, c):
                if kind & 7 == GLOW or kind & 263 == GEM: sh.append(col); continue
                a_ = x + (mid - x) * .12 + n * .012; hit = 0
                for g in gold: h = tree.ray_cast(Vector(a_), Vector(t * g[0] + b * g[1] + n * g[2]), far); hit += (1 - h[3] / far) if h[0] is not None else 0
                much = min(1, 1.6 * hit / len(gold)); sh.append((col, much)); same.setdefault(key(x), []).append(much)
            out.append((p, uv, sh, prt, kind))
        out = [(p, uv, [s if not isinstance(s, tuple) else s[0] * mix(1, low, np.mean(same[key(x)]) if kind == SOFT else s[1]) for x, s in zip(p, sh)], prt, kind) for p, uv, sh, prt, kind in out]      # smooth bodies: one shade per corner, whichever face asks
        me = bpy.data.meshes.new(name); me.from_pydata([(x[0], -x[2], x[1]) for f in out for x in f[0]], [], [[4 * i + k for k in range(4)] for i in range(len(out))]); uvl = me.uv_layers.new(name="UVMap"); cl = me.color_attributes.new("Col", "FLOAT_COLOR", "CORNER")
        for i, f in enumerate(out):
            for k in range(4): uvl.data[4 * i + k].uv = (f[1][k][0] / 256, 1 - f[1][k][1] / 256); cl.data[4 * i + k].color = (*f[2][k], 1)
        me.materials.append(mat); ob = bpy.data.objects.new(name, me); bpy.context.collection.objects.link(ob); ob.location.x = X; X += 10
        big = max(abs(v) for f in out for x in f[0] for v in x); assert big < 16.3, (name, big)
        raw = b"".join(struct.pack(">12h8h", *(int(round(v * 2000)) for x in f[0] for v in x), *(int(round(v * 16)) for x in f[1] for v in x)) + bytes(int(round(255 * min(1, max(0, v)))) for x in f[2] for v in x) + bytes((f[3], f[4] & 255)) for f in out); s = base64.b64encode(gzip.compress(raw, 9, mtime=0)).decode(); print(name, len(out), end="  ")
        lines.append(f"    static final Props.Model {name.upper()} = Props.read({len(out)}, 1, " + "\n            + ".join(f'"{s[i:i + 230]}"' for i in range(0, len(s), 230)) + ");")
    print(); bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, "kit.blend"))
    who = os.path.basename(java)[:-5]; open(java, "w", encoding="utf8").write(f"package com.newuniverse.nusmp.vfx.client.follower.magic;\n\n/** {title}, modelled in Blender: docs/owner/art/follower_rework/{os.path.basename(os.path.dirname(HERE))}/kit/make_kit.py writes this file. Drawn by {{@link Props#thing}}. */\nfinal class {who} {{\n    private {who}() {{}}\n\n" + "\n".join(lines) + "\n}\n")
