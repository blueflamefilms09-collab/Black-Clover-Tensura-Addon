"""Models the solid things of the Dawnbreaker's ten attacks in Blender, gives every face its own painted patch on magic_kit_dawnknight.png (paint_kit.skin), bakes the soft shade of joints and corners into the corners' colours,
saves kit.blend beside this file and writes DawnKnightModels.java (drawn by DawnKnightMoves.show).
  <python with bpy> make_kit.py <DawnKnightModels.java to write> <folder of the pictures> [preview folder]
Blocks, y up, the front looks along +z, their left is +x. A model has parts; every part lies round its own joint, so Java can move it."""
import base64, gzip, math, os, struct, sys
import bpy, bmesh, numpy as np
from mathutils import Vector
from mathutils.bvhtree import BVHTree
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE); sys.dont_write_bytecode = True
import paint_kit as K
V = lambda *a: np.array(a[0] if len(a) == 1 else a, float); unit = lambda v: V(v) / max(1e-9, np.linalg.norm(v)); T = math.tau; mix = lambda a, b, k: a + (b - a) * k; W = V(1, 1, 1)
MATTE, METAL, GEM, GLOW, LEAF = range(5); FINE = 8
Q, MODELS, part, DENS = [], {}, 0, 10.
def rot(x=0, y=0, z=0):
    """degrees: x = the front goes down, y = the front goes to their left, z = its left goes up"""
    a, b, c = np.radians((x, y, z)); X = V([[1, 0, 0], [0, math.cos(a), -math.sin(a)], [0, math.sin(a), math.cos(a)]]); Y = V([[math.cos(b), 0, math.sin(b)], [0, 1, 0], [-math.sin(b), 0, math.cos(b)]]); Z = V([[math.cos(c), -math.sin(c), 0], [math.sin(c), math.cos(c), 0], [0, 0, 1]]); return Y @ X @ Z
def quad(p, mat, kind=MATTE, col=W, plain=False, dens=None, var=0, size=None):
    """corners: low left, low right, high right, high left, seen from outside"""
    p = [V(x) for x in p]; d = dens or DENS; w = max(np.linalg.norm(p[1] - p[0]), np.linalg.norm(p[2] - p[3])) * d; h = max(np.linalg.norm(p[3] - p[0]), np.linalg.norm(p[2] - p[1])) * d
    if size: w, h = size
    Q.append((p, (mat, w, h, plain, var), V(col), part, kind))
def cube(c, s, mat, R=None, taper=1., tz=None, skip="", kind=MATTE, col=W, plain=False, top=None, under=None, front=None, side=None, dens=None, shear=0.):
    """a box; its front (+z) end is `taper` as wide and `tz` as high, `shear` lifts it. skip: sides nobody sees, of l r u d f b. top, under, front, side: other stuff there"""
    x, y, z = [v / 2 for v in s]; tz = taper if tz is None else tz; R = np.eye(3) if R is None else R; c = V(c); P = lambda a, b, d: c + R @ V(a * x * (taper if d > 0 else 1), b * y * (tz if d > 0 else 1) + (shear if d > 0 else 0), d * z)
    F = {"f": [(-1, -1, 1), (1, -1, 1), (1, 1, 1), (-1, 1, 1)], "b": [(1, -1, -1), (-1, -1, -1), (-1, 1, -1), (1, 1, -1)], "l": [(1, -1, 1), (1, -1, -1), (1, 1, -1), (1, 1, 1)], "r": [(-1, -1, -1), (-1, -1, 1), (-1, 1, 1), (-1, 1, -1)], "u": [(-1, 1, 1), (1, 1, 1), (1, 1, -1), (-1, 1, -1)], "d": [(-1, -1, -1), (1, -1, -1), (1, -1, 1), (-1, -1, 1)]}
    for k, q in F.items():
        if k in skip: continue
        quad([P(*v) for v in q], {"u": top, "d": under, "f": front}.get(k) or (side if k in "lr" else None) or mat, kind, col, plain, dens)
def spike(a, b, r0, r1, mat, kind=MATTE, col=W, sides=4, dens=None, flat=1., turn=.5, cap=False, bend=None, n=1):
    """a horn, tooth or beam from a to b; bend = how far its middle is pushed aside"""
    a, b = V(a), V(b); bend = V(0, 0, 0) if bend is None else V(bend); at = lambda t: a + (b - a) * t + bend * 4 * t * (1 - t); rad = lambda t: mix(r0, r1, t); R = []
    d = unit(b - a); x = unit(np.cross(V(0, 1, 0) if abs(d[1]) < .9 else V(0, 0, 1), d)); y = np.cross(d, x)
    for i in range(n + 1): t = i / n; R.append([at(t) + (x * math.cos(T * (j + turn) / sides) + y * math.sin(T * (j + turn) / sides) * flat) * rad(t) for j in range(sides)])
    for i in range(n):
        for j in range(sides): quad([R[i][j], R[i][(j + 1) % sides], R[i + 1][(j + 1) % sides], R[i + 1][j]], mat, kind, col, False, dens, i)
    if cap:
        for g, k in ((R[-1], 1), (R[0], -1)): g = g if k > 0 else g[::-1]; [quad([g[0], g[j], g[j + 1], g[min(j + 2, sides - 1)]], mat, kind, col, False, dens) for j in range(1, sides - 1, 2)]
def hull(pts, mat, kind=MATTE, col=W, dens=None, plain=False):
    """the smallest body round some points, cut by Blender; every face gets its patch"""
    bm = bmesh.new(); [bm.verts.new(tuple(p)) for p in pts]; r = bmesh.ops.convex_hull(bm, input=bm.verts[:]); bmesh.ops.delete(bm, geom=list({g for g in r["geom_interior"] + r["geom_unused"] if isinstance(g, bmesh.types.BMVert)}), context="VERTS"); bmesh.ops.dissolve_limit(bm, angle_limit=.09, verts=bm.verts[:], edges=bm.edges[:])
    bmesh.ops.triangulate(bm, faces=[f for f in bm.faces if len(f.verts) > 4]); bmesh.ops.join_triangles(bm, faces=bm.faces[:], angle_face_threshold=.3, angle_shape_threshold=1.6, cmp_seam=False, cmp_sharp=False, cmp_uvs=False, cmp_vcols=False, cmp_materials=False); bmesh.ops.recalc_face_normals(bm, faces=bm.faces[:])
    for f in bm.faces:
        p = [V(*v.co) for v in f.verts]
        if len(p) == 3: j = int(np.argmin([abs(p[i][1] - p[(i + 1) % 3][1]) for i in range(3)])); p = [p[j], p[(j + 1) % 3], p[(j + 2) % 3], p[(j + 2) % 3]]
        else: j = int(np.argmin([p[i][1] + p[(i + 1) % 4][1] for i in range(4)])); p = [p[(j + i) % 4] for i in range(4)]
        quad(p, mat, kind, col, plain, dens)
    bm.free()
def move(last, R, c):
    """turns and shifts what was made since `last`"""
    for i in range(last, len(Q)): p, *r = Q[i]; Q[i] = ([V(c) + R @ x for x in p], *r)
def mirror(last):
    """the same on their other side"""
    for p, *r in Q[last:]: Q.append(([x * V(-1, 1, 1) for x in (p[1], p[0], p[3], p[2])], *r))
def done(name, reach=1.2, low=.55):
    global part
    MODELS[name] = (list(Q), reach, low); Q.clear(); part = 0
exec(open(os.path.join(HERE, "models.py"), encoding="utf8").read())

# ================================================================== the soft shade: rays from every corner against the model itself, part by part
def shade(faces, reach, low):
    out = []; trees = {}
    for a in {f[3] for f in faces}: bm = bmesh.new(); [bm.faces.new([bm.verts.new(tuple(x + V(0, 0, 0))) for x in p]) for p, _, _, q, _ in faces if q == a and len({tuple(np.round(x, 5)) for x in p}) == 4]; trees[a] = BVHTree.FromBMesh(bm); bm.free()
    dirs = [V(math.cos(i * 2.39996) * math.sqrt(1 - z * z), math.sin(i * 2.39996) * math.sqrt(1 - z * z), z) for i in range(22) for z in [math.sqrt((i + .5) / 22)]]
    for p, m, c, a, k in faces:
        n = np.cross(p[2] - p[0], p[3] - p[1]); n = unit(n); x = unit(np.cross(n, V(.3, .8, .51))); y = np.cross(n, x); mid = sum(p) / 4; s = []
        for q in p:
            o = q + (mid - q) * .12 + n * .012; hit = sum(trees[a].ray_cast(Vector(o), Vector(x * d[0] + y * d[1] + n * d[2]), reach)[0] is not None for d in dirs) / len(dirs); s.append(mix(1., low, hit ** .8))
        out.append([c * v for v in s])
    return out
# ================================================================== the sheet: equal faces share a patch, the rest is packed in rows
def snap(v): v = max(2, int(round(v))); return v if v <= 8 else min(48, int(round(v / 2)) * 2) if v <= 24 else min(48, int(round(v / 4)) * 4)
def key(m): mat, w, h, plain, var = m; w, h = (w, h) if mat in K.PICTURE and mat in ("crescent",) else (snap(w), snap(h)); return (mat, w, h, bool(plain), var % 2 if w * h < 500 and mat not in K.PICTURE else 0)
def pack():
    keys = sorted({key(f[1]) for v in MODELS.values() for f in v[0]}, key=lambda k: (-k[2], -k[1], k[0])); sheet = np.zeros((256, 256, 4)); K.fixed(sheet); at = {}; rows = []; y = K.TOP
    for k in keys:
        for r in rows:
            if r[1] + k[1] <= 256 and k[2] <= r[2]: break
        else: r = [y, 0, k[2]]; y += k[2]; rows.append(r)
        at[k] = (r[1], r[0]); r[1] += k[1]
        if r[0] + k[2] <= 256: sheet[r[0]:r[0] + k[2], at[k][0]:at[k][0] + k[1]] = K.skin(k[0], k[1], k[2], k[3], k[4])
    print("sheet: patches", len(keys), "rows end at", y, "of 256; pixels", sum(k[1] * k[2] for k in keys)); 
    by = {}
    for k in keys: by[k[0]] = by.get(k[0], 0) + k[1] * k[2]
    print("  ", sorted(by.items(), key=lambda q: -q[1])[:9]); assert y <= 256, "the sheet is full"; return at, sheet
at, sheet = pack()
def uv(m): k = key(m); x, y = at[k]; w, h = k[1], k[2]; e = .5; return [(x + e, y + h - e), (x + w - e, y + h - e), (x + w - e, y + e), (x + e, y + e)]
# ================================================================== export
java = ['package com.newuniverse.nusmp.vfx.client.follower.magic;', '', '/** The solid things of the Dawnbreaker, modelled in Blender: docs/owner/art/follower_rework/dawnbreaker/kit/make_kit.py wrote this file. {@code _AT}: where the faces of every part begin. */', 'final class DawnKnightModels {', '    private DawnKnightModels() {}']
bpy.ops.wm.read_factory_settings(use_empty=True); cx = 0
for name, (faces, reach, low) in MODELS.items():
    faces.sort(key=lambda f: f[3]); cols = shade(faces, reach, low); parts = max(f[3] for f in faces) + 1; b = b""; mesh = bpy.data.meshes.new(name); vs, fs, us = [], [], []
    for (p, m, c, a, k), s in zip(faces, cols):
        u = uv(m); b += b"".join(struct.pack(">3h", *(int(round(max(-16.3, min(16.3, x)) * 2000)) for x in q)) for q in p) + b"".join(struct.pack(">2h", *(int(round(x / 256 * 4096)) for x in q)) for q in u) + b"".join(bytes(int(max(0, min(1, x)) * 255) for x in q) for q in s) + struct.pack("bb", a, k)
        q = [x + V(0, 0, 0) for x in p]; n = len(vs); vs += [(x[0], -x[2], x[1]) for x in q]; fs.append((n, n + 1, n + 2, n + 3)); us += [(x / 256, 1 - y / 256) for x, y in u]
    z = base64.b64encode(gzip.compress(b, 9, mtime=0)).decode(); print(f"{name:10s} {len(faces):4d} faces {parts:3d} parts {len(z) // 1024:3d} KB"); starts = [next((i for i, f in enumerate(faces) if f[3] >= a), len(faces)) for a in range(parts + 1)]; cut = "\"\n        + \"".join(z[i:i + 560] for i in range(0, len(z), 560))
    java.append(f'    static final short[] {name.upper()}_AT = {{{", ".join(map(str, starts))}}};\n    static final Props.Model {name.upper()} = Props.read({len(faces)}, {parts}, "{cut}");')
    mesh.from_pydata(vs, [], fs); l = mesh.uv_layers.new(name="sheet"); [setattr(l.data[i], "uv", x) for i, x in enumerate(us)]; o = bpy.data.objects.new(name, mesh); bpy.context.collection.objects.link(o); w = max(abs(v[0]) for v in vs) + 1; cx += w; o.location = (cx, 0, 0); cx += w
if len(java) and sum(map(len, java)) < 60000 or True: open(sys.argv[1], "w").write("\n".join(java + ["}", ""]))
Image.fromarray(sheet.clip(0, 255).astype("uint8"), "RGBA").save(sys.argv[2] + "/magic_kit_dawnknight.png"); K.sigil().save(sys.argv[2] + "/magic_sign_dawnknight.png")
img = bpy.data.images.load(os.path.abspath(sys.argv[2] + "/magic_kit_dawnknight.png")); img.pack(); mt = bpy.data.materials.new("kit"); mt.use_nodes = True; t = mt.node_tree.nodes.new("ShaderNodeTexImage"); t.image = img; t.interpolation = "Closest"; mt.node_tree.links.new(t.outputs[0], mt.node_tree.nodes["Principled BSDF"].inputs["Base Color"]); [o.data.materials.append(mt) for o in bpy.data.objects]
bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, "kit.blend"), compress=True)
if len(sys.argv) > 3: exec(open(os.path.join(HERE, "view.py"), encoding="utf8").read())
