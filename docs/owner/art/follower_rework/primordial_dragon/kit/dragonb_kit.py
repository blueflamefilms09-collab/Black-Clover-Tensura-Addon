"""Models the solid things of the Primordial Dragon's second eleven attacks in Blender (nest of bones, bitten moon, stone swallows, hand of the tide, moon blades, pearl tooth, claw brazier, lava shell, the old shape, five dead crowns, the tail of ages),
unwraps them onto magic_kit_dragonb.png, bakes the soft shade of joints and corners into the corners' colours, saves dragonb_kit.blend beside this file and writes DragonBModels.java (drawn by Props.thing and DragonBMoves).
  <python with bpy> dragonb_kit.py <DragonBModels.java to write> <magic_kit_dragonb.png>
Blocks, y up, the front looks along +z. The corners of a face: the lower edge first (0, 1), then the upper one (2, 3), so Props can cut it at any height."""
import base64, gzip, math, os, struct, sys
import bpy, bmesh, numpy as np
from mathutils import Vector
from mathutils.bvhtree import BVHTree
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE); sys.dont_write_bytecode = True
from dragonb_paint import AT
V = lambda *a: np.array(a[0] if len(a) == 1 else a, float); unit = lambda v: v / max(1e-9, np.linalg.norm(v)); R = np.random.RandomState(7); T = math.tau; mix = lambda a, b, k: a + (b - a) * k
MATTE, METAL, GEM, GLOW, LEAF = range(5); FINE = 8; SW = SH = 256
Q, MODELS, part, W = [], {}, 0, V(1, 1, 1)
def quad(p, uv, col=W, kind=MATTE): Q.append(([V(x) for x in p], [tuple(map(float, x)) for x in uv], [V(col)] * 4 if np.ndim(col[0]) == 0 else [V(x) for x in col], part, kind))
def fit(n, st, off):
    """places on the sheet for points given in pixels: shifted as a whole into the cell, squeezed only when bigger than it"""
    x, y, a, b = AT[n]; st = np.array(st, float); lo, hi = st.min(0), st.max(0); size = np.maximum(hi - lo, 1e-6); room = V(a - .4, b - .4); k = np.minimum(1, room / size); st = (st - lo) * k; free = room - size * k; o = V(off[0] % 1, off[1] % 1) * free
    return [(x + .2 + s + o[0], y + b - .2 - t - o[1]) for s, t in st]
def skin(pts, n, cell, k=16., axis=None):
    """box unwrapping: seen along the strongest side of its normal; with an axis (foot, direction, length) the picture runs along it"""
    if axis is not None:
        o, d, l = V(axis[0]), unit(V(axis[1])), axis[2]; s = unit(np.cross(d, n) if abs(d @ n) < .95 else np.cross(d, V(.3, .8, .5))); h = AT[cell][3]; return fit(cell, [((p - o) @ s * k, np.clip((p - o) @ d / l, 0, 1) * (h - 1)) for p in pts], (R.rand(), 0))
    a = np.argmax(np.abs(n)); f = [(lambda p: (p[2] * -np.sign(n[0]), p[1])), (lambda p: (p[0], -p[2] * np.sign(n[1]))), (lambda p: (p[0] * np.sign(n[2]), p[1]))][a]; return fit(cell, [V(f(p)) * k for p in pts], (R.rand(), R.rand()))
def mesh(bm, cell, col=W, kind=MATTE, k=16., axis=None, top=None, tint=.05, out=None):
    """the faces of a bmesh as quads; top = (cell, how level): what lies on the faces that look up; out = a side nobody can see"""
    bmesh.ops.triangulate(bm, faces=bm.faces[:]); bmesh.ops.join_triangles(bm, faces=bm.faces[:], angle_face_threshold=.35, angle_shape_threshold=1.4, cmp_seam=False, cmp_sharp=False, cmp_uvs=False, cmp_vcols=False, cmp_materials=False)
    for f in bm.faces:
        p = [V(*v.co) for v in f.verts]; n = unit(V(*f.normal))
        if out is not None and n @ unit(V(out)) > .8: continue
        c, ax, w = cell, axis, V(col)
        if top and n[1] > top[1]: c, ax, w = top[0], None, W
        uv = skin(p, n, c, k, ax)
        if len(p) == 3: p, uv = [*p, p[2]], [*uv, uv[2]]
        quad(p, uv, w * (1 + (R.rand() - .5) * 2 * tint), kind)
    bm.free()
def hull(pts, cell, *a, **q):
    bm = bmesh.new(); [bm.verts.new(tuple(p)) for p in pts]; r = bmesh.ops.convex_hull(bm, input=bm.verts[:]); bmesh.ops.delete(bm, geom=list({g for g in r["geom_interior"] + r["geom_unused"] if isinstance(g, bmesh.types.BMVert)}), context="VERTS")
    bmesh.ops.dissolve_limit(bm, angle_limit=.09, verts=bm.verts[:], edges=bm.edges[:]); bmesh.ops.recalc_face_normals(bm, faces=bm.faces[:]); mesh(bm, cell, *a, **q)
def sym(pts, cell, *a, **q): hull([(s * x, y, z) for s in (1, -1) for x, y, z in pts], cell, *a, **q)
def both(pts, *a, **q): hull(pts, *a, **q); hull([(-x, y, z) for x, y, z in pts], *a, **q)
def loft(rings, cell, *a, caps=(True, True), **q):
    bm = bmesh.new(); r = [[bm.verts.new(tuple(p)) for p in g] for g in rings]; n = len(r[0])
    for x, y in zip(r, r[1:]): [bm.faces.new((x[i], x[(i + 1) % n], y[(i + 1) % n], y[i])) for i in range(n)]
    if caps[0]: bm.faces.new(r[0][::-1])
    if caps[1]: bm.faces.new(r[-1])
    if caps[0] or caps[1]: bmesh.ops.recalc_face_normals(bm, faces=bm.faces[:])
    mesh(bm, cell, *a, **q)
def path(rows, sides=8, rough=0., turn=.5):
    """rings across a way: rows of (place, half width along x, half width across)"""
    P = [V(r[0]) for r in rows]; out = []
    for i, (c, rx, ry) in enumerate(rows):
        d = unit(P[min(i + 1, len(P) - 1)] - P[max(i - 1, 0)]); x = V(1, 0, 0) - d * d[0]; x = unit(x if np.linalg.norm(x) > .2 else V(0, 0, 1) - d * d[2]); y = np.cross(d, x)
        out.append([P[i] + (x * math.cos(T * (j + turn) / sides) * rx + y * math.sin(T * (j + turn) / sides) * ry) * (1 + rough * (R.rand() - .5)) for j in range(sides)])
    return out
def lump(c, r, cell, n=14, rough=.13, **q): u = [V(math.cos(i * 2.39996) * math.sqrt(1 - h * h), h, math.sin(i * 2.39996) * math.sqrt(1 - h * h)) for i in range(n) for h in [1 - 2 * (i + .5) / n]]; hull([V(c) + v * V(r) * R.uniform(1 - rough, 1 + rough) for v in u], cell, **q)
def lock(b, d, l, w, cell, col=W, bend=(0, 0, 0), flat=.6, kind=MATTE, up=(0, 1, 0)):
    """a tuft of fur, a tooth, a horn: four sides, thick in its first third, bent, with a point"""
    b, d, bend = V(b), unit(V(d)), V(bend); s = np.cross(d, V(up)); s = unit(s if np.linalg.norm(s) > .1 else np.cross(d, V(1, 0, .2))); f = np.cross(s, d); at = lambda k: b + d * l * k + bend * l * k * k; ring = lambda k, h: [at(k) + s * w * h, at(k) + f * w * h * flat, at(k) - s * w * h, at(k) - f * w * h * flat]
    loft([ring(0, .8), ring(.38, 1), ring(1, .02)], cell, col, kind, caps=(False, False), axis=(b, at(1) - b, np.linalg.norm(at(1) - b)), k=20)
def shard(foot, d, l, half, sides=5, col=W, cell="ice"):
    d = unit(V(d)); foot = V(foot); x = unit(np.cross(d, V(.31, .2, .93))); y = np.cross(d, x); a0 = R.rand() * T; ring = lambda f, r: [foot + d * l * f + (x * math.cos(a0 + T * j / sides) + y * math.sin(a0 + T * j / sides)) * r * (1 + .25 * (j % 2)) for j in range(sides)]
    A, B, C = ring(0, half * .82), ring(.62, half), foot + d * l
    for j in range(sides):
        k = (j + 1) % sides; u = 8 * (j % 6); s = lambda a, b: [(u + .5, a), (u + 7.5, a), (u + 7.5, b), (u + .5, b)]; X, Y, *_ = AT[cell]; tone = V(col) * (.80, 1.12, .95, 1.2, .88)[j % 5]
        for f, uv in (([A[j], A[k], B[k], B[j]], s(47.5, 15)), ([B[j], B[k], C, C], s(15, .6))):
            n = np.cross(f[1] - f[0], f[2] - f[1]); f, uv = (f, uv) if n @ (sum(f) / 4 - foot - d * l * .4) > 0 else ([f[i] for i in (1, 0, 3, 2)], uv); quad(f, [(X + a, Y + b) for a, b in uv], tone, GEM)
def face(p, n, cell, uv=None, col=W, kind=MATTE):
    """one face that looks along n; uv: corners 0..1 of the cell, u to the right, v up"""
    p = [V(x) for x in p]; x, y, a, b = AT[cell]; uv = uv or [(0, 0), (1, 0), (1, 1), (0, 1)]; uv = [(x + .2 + u * (a - .4), y + b - .2 - v * (b - .4)) for u, v in uv]
    if np.cross(p[2] - p[0], p[3] - p[1]) @ V(n) < 0: p, uv = p[::-1], uv[::-1]
    quad(p, uv, col, kind)
def lower():
    for i, (p, uv, c, a, k) in enumerate(Q): s = max(range(4), key=lambda s: p[(s + 2) % 4][1] + p[(s + 3) % 4][1] - p[s][1] - p[(s + 1) % 4][1]); o = [(s + j) % 4 for j in range(4)]; Q[i] = ([p[j] for j in o], [uv[j] for j in o], [c[j] for j in o], a, k)
def done(name, far=.3, low=.5): global part; lower(); MODELS[name] = (list(Q), far, low); Q.clear(); part = 0
def moved(start, f):
    """moves what was modelled since `start`: f turns a place into another"""
    for i in range(start, len(Q)): p, uv, c, a, k = Q[i]; Q[i] = ([f(x) for x in p], uv, c, a, k)
C, S_ = math.cos, math.sin
def turn(v, axis, a):
    """a place turned round an axis through the origin"""
    v, k = V(v), unit(V(axis)); return v * C(a) + np.cross(k, v) * S_(a) + k * (k @ v) * (1 - C(a))
def strip(rows, cell, n=6, col=W, kind=MATTE, v=None, caps=(True, True), turn_=.5):
    """a round body along a way, rows (place, half along x, half across); the picture runs once round it and once along it (v 0 at the last row), so nothing swims"""
    r = path(rows, n, 0, turn_); x, y, a, b = AT[cell]; m = len(r); v = v or [1 - i / (m - 1) for i in range(m)]
    for i in range(m - 1):
        mid = (V(rows[i][0]) + V(rows[i + 1][0])) / 2
        for j in range(n):
            k = (j + 1) % n; f = [r[i][j], r[i][k], r[i + 1][k], r[i + 1][j]]; u0, u1 = x + .2 + (a - .4) * j / n, x + .2 + (a - .4) * (j + 1) / n; g = [(u0, y + .2 + v[i] * (b - .4)), (u1, y + .2 + v[i] * (b - .4)), (u1, y + .2 + v[i + 1] * (b - .4)), (u0, y + .2 + v[i + 1] * (b - .4))]
            q = np.cross(f[2] - f[0], f[3] - f[1])
            if q @ (sum(f) / 4 - mid) < 0: f, g = [f[z] for z in (1, 0, 3, 2)], [g[z] for z in (1, 0, 3, 2)]
            quad(f, g, V(col) * (1 + (R.rand() - .5) * .08), kind)
    for on, e in ((caps[0], 0), (caps[1], -1)):
        if on and max(rows[e][1:]) > .03:
            c = V(rows[e][0]); o = c - V(rows[1 if e == 0 else -2][0])
            for j in range(0, n, 2): face([c, r[e][j], r[e][(j + 1) % n], r[e][(j + 2) % n]], o, cell, [(.5, .5), (.2, .3), (.5, .2), (.8, .3)], col, kind)
bez = lambda a, b, c, k: V(a) * (1 - k) ** 2 + V(b) * 2 * k * (1 - k) + V(c) * k * k
def horn(a, b, c, r, n=4, sides=5, cell="horn", col=W, end=.04, kind=MATTE): strip([(bez(a, b, c, i / n), r * (1 - i / n) ** .8 + end, r * (1 - i / n) ** .8 + end) for i in range(n + 1)], cell, sides, col, kind, caps=(False, False))
box = lambda x0, x1, y0, y1, z0, z1, cell, col=W, kind=MATTE, **q: hull([(x, y, z) for x in (x0, x1) for y in (y0, y1) for z in (z0, z1)], cell, col, kind, **q)

# ================================================================== Nest of Dusk: a rib (foot at the origin, it bends over towards +x), a joint of the spine, the horned skull and its jaw (both hang from the hinge, nose along +z)
RIB = [((.10, -.8, 0), .20, .30), ((-.55, 1.0, 0), .24, .36), ((-.95, 3.0, 0), .26, .42), ((-.60, 4.9, 0), .27, .46), ((.75, 6.5, 0), .27, .46), ((2.9, 7.45, 0), .27, .42), ((5.0, 7.75, 0), .30, .38), ((6.6, 7.55, 0), .42, .46)]
def ribbed(rows): return [(p, a, b) for p, a, b in rows]
strip([(p, b, a) for p, a, b in RIB], "bone", 6, W, v=[1, .8, .6, .4, .2, .4, .7, 1]); lump((6.55, 7.55, 0), (.55, .55, .62), "bone", 10)
done("rib", .5, .6)
strip([((0, 0, -.62), .36, .34), ((0, .05, -.45), .52, .50), ((0, 0, 0), .36, .34), ((0, .05, .45), .52, .50), ((0, 0, .62), .36, .34)], "bone", 6)
hull([(x, y, z) for x, y, z in ((.13, .3, -.3), (-.13, .3, -.3), (.13, .3, .35), (-.13, .3, .35), (.05, 1.25, -.75), (-.05, 1.25, -.75), (0, 1.35, -.5))], "bone", W * 1.05); both([(.3, -.05, -.2), (.3, .25, -.2), (.3, .05, .25), (1.05, .28, -.42), (1.0, .10, -.40)], "bone", W * .95)
done("joint", .4, .55)
K = dict(k=9)
sym([(.95, .55, -.9), (1.05, -.05, -.6), (.70, 1.02, -.75), (.55, 1.12, .1), (.92, .62, .55), (.75, -.15, .3), (.5, -.1, -1.1), (.45, .7, -1.25)], "bone", **K)                                                            # the skull
sym([(.62, .98, .1), (.70, .40, .5), (.42, .62, 1.7), (.50, .10, 1.7), (.36, .42, 2.9), (.46, .06, 2.9), (.24, .34, 3.45), (.32, .02, 3.5), (.60, .02, .5)], "bone", W * 1.05, **K)                                      # the snout
both([(.62, 1.06, .10), (1.18, .86, -.02), (1.10, .60, .75), (.70, .74, 1.05), (.90, .98, .42), (.72, .60, .62)], "bone", W * .92, **K); both([(.80, .02, -.5), (1.12, .10, -.4), (1.05, -.14, .35), (.62, -.12, 1.3), (.60, .10, 1.4), (1.08, .20, .3)], "bone", W * 1.02, **K)      # brow and cheekbone
for s in (1, -1):
    o = [V(s * .93, .20, .62), V(s * .74, .20, 1.10), V(s * .70, .58, 1.06), V(s * .92, .62, .60)]; face([p + V(s * .05, 0, .05) for p in o], (s, .1, .6), "ink"); hull([(s * x, y, z) for x, y, z in ((.86, .30, .72), (.90, .46, .70), (.80, .38, .95), (.82, .30, .90), (.93, .38, .82), (.80, .47, .86))], "ember", W * 1.1)
    face([(s * .22, .30, 3.38), (s * .34, .16, 3.30), (s * .36, .22, 2.98), (s * .26, .40, 3.02)], (s, .4, .5), "ink"); face([(s * .52, .22, 1.75), (s * .54, .16, 2.5), (s * .44, .36, 2.45), (s * .46, .46, 1.75)], (s, .5, .1), "ink")
    for z, l, w in ((3.30, .62, .13), (2.85, .36, .10), (2.45, .48, .12), (2.02, .36, .10), (1.62, .42, .11), (1.22, .30, .10)): lock((s * (.30 + (3.3 - z) * .09), .06, z), (s * .08, -1, .04), l * 1.1, w, "light", V(1.25, 1.12, .85), bend=(0, 0, -.12), flat=1, up=(1, 0, 0))
    horn((s * .62, .85, -.55), (s * 1.35, 2.0, -1.5), (s * 1.75, 2.1, -3.3), .34, 6, 6); horn((s * .92, .35, -.75), (s * 1.75, .55, -1.5), (s * 2.15, 1.25, -2.0), .22, 4, 5); horn((s * .95, -.05, -.7), (s * 1.45, -.25, -1.2), (s * 1.7, .0, -1.8), .15, 3, 5)
for z, h in ((-.2, .45), (.25, .36), (.7, .26)): hull([(x, y, q) for x, y, q in ((.10, 1.0, z + .2), (-.10, 1.0, z + .2), (.10, 1.0, z - .2), (-.10, 1.0, z - .2), (0, 1.1 + h, z - .35))], "horn", W * 1.3)
done("skull", .6, .5)
both([(.62, .02, -.2), (.84, .05, .1), (.72, -.42, .1), (.80, -.05, .8), (.34, .0, 2.9), (.28, -.26, 2.8), (.55, -.35, 1.2), (.50, .05, .9), (.20, .0, 2.85)], "bone", **K); sym([(.34, .02, 2.75), (.20, .04, 3.15), (.22, -.28, 3.05), (.34, -.30, 2.6), (.1, -.42, 2.5)], "bone", W * 1.05, **K)
for s in (1, -1):
    for z, l in ((3.0, .56), (2.6, .32), (2.2, .42), (1.8, .30), (1.4, .34)): lock((s * (.24 + (3.0 - z) * .16), -.04, z), (s * .06, 1, .03), l, .11, "light", V(1.25, 1.12, .85), bend=(0, 0, -.1), flat=1, up=(1, 0, 0))
done("skulljaw", .5, .5)

# ================================================================== Moonfall Bite: the moon (radius 1) with a bite out of its lower side, and the piece that was bitten off; the edge shows the marks of a row of teeth
def solid(rad, n, m, at=(0, 0, 0), wob=lambda u, v: 1.):
    me = bpy.data.meshes.new("s"); v = [(0, -1, 0)] + [(S_(math.pi * i / m) * S_(T * j / n), -C(math.pi * i / m), S_(math.pi * i / m) * C(T * j / n)) for i in range(1, m) for j in range(n)] + [(0, 1, 0)]; v = [V(p) * rad * wob(math.atan2(p[0], p[2]), p[1]) + V(at) for p in v]; f = [(0, 1 + (j + 1) % n, 1 + j) for j in range(n)] + [(1 + (i - 1) * n + j, 1 + (i - 1) * n + (j + 1) % n, 1 + i * n + (j + 1) % n, 1 + i * n + j) for i in range(1, m - 1) for j in range(n)] + [(1 + (m - 2) * n + j, 1 + (m - 2) * n + (j + 1) % n, len(v) - 1) for j in range(n)]
    me.from_pydata([tuple(p) for p in v], [], f); bm = bmesh.new(); bm.from_mesh(me); bmesh.ops.recalc_face_normals(bm, faces=bm.faces[:]); bm.to_mesh(me); bm.free(); o = bpy.data.objects.new("s", me); bpy.context.scene.collection.objects.link(o); return o
BC = V(0, -.56, .83); ax = unit(BC)
def cut(op):
    a = solid(1, 16, 9); b = solid(.95, 22, 9); up = V(0, 1, 0); q = np.cross(up, ax); an = math.acos(up @ ax)
    for v in b.data.vertices: p = V(*v.co); phi = math.atan2(p[0], p[2]); k = 1 + .17 * abs(S_(phi * 4.5)) * min(1, np.hypot(p[0], p[2]) * 1.8); p = turn(p * k, q, an); p = p * V(1.3, 1, 1) + BC * 1.06; v.co = tuple(p)
    a.data.materials.append(bpy.data.materials.new("o")); b.data.materials.append(bpy.data.materials.new("i")); a.data.materials.append(b.data.materials[0])
    for f in b.data.polygons: f.material_index = 0
    mo = a.modifiers.new("b", "BOOLEAN"); mo.operation = op; mo.solver = "EXACT"; mo.object = b; bpy.context.view_layer.update(); me = bpy.data.meshes.new_from_object(a.evaluated_get(bpy.context.evaluated_depsgraph_get()))
    raw = [i for i, x in enumerate(me.materials) if x and x.name.startswith("i")]; bm = bmesh.new(); bm.from_mesh(me); bmesh.ops.triangulate(bm, faces=[f for f in bm.faces if len(f.verts) > 4]); bmesh.ops.join_triangles(bm, faces=bm.faces[:], angle_face_threshold=.5, angle_shape_threshold=1.6, cmp_materials=True, cmp_seam=False, cmp_sharp=False, cmp_uvs=False, cmp_vcols=False)
    for f in bm.faces:
        if f.calc_area() < 1e-4: continue
        p = [V(*v.co) for v in f.verts]; n = unit(V(*f.normal)); inner = f.material_index in raw; x, y, a_, b_ = AT["raw" if inner else "moon"]
        if inner: uv = skin(p, n, "raw", 22); col = [W * (1.12 if abs(np.linalg.norm(v) - 1) > .06 else .75) for v in p]
        else: uv = [(x + .3 + abs(math.atan2(v[0], v[2] + 1e-6) / math.pi) * (a_ - .6), y + .3 + (.5 - .5 * v[1]) * (b_ - .6)) for v in p]; col = [W * (.95 if op == "DIFFERENCE" else 1.0)] * len(p)
        if len(p) == 3: p, uv, col = [*p, p[2]], [*uv, uv[2]], [*col, col[2]]
        quad(p, uv, col, GEM if inner else MATTE)
    bm.free(); [bpy.data.objects.remove(o) for o in (a, b)]
cut("DIFFERENCE"); done("bittenmoon", .3, .85)
cut("INTERSECT"); M0 = sum(sum(q[0]) / 4 for q in Q) / len(Q); moved(0, lambda p: p - M0); print("the bitten piece sits at", M0.round(3)); done("bite", .3, .85)
hull([(x * (1 + .3 * R.rand()), y, z * (1 + .3 * R.rand())) for y, r in ((-.16, .55), (.02, .72), (.17, .5)) for a in range(6) for x, z in [(C(a * T / 6) * r, S_(a * T / 6) * r)]], "moon", top=("raw", .8), k=20); done("slab", .3, .7)
lump((0, 0, 0), (.42, .34, .38), "moon", 12, .3, k=20); done("moonbit", .3, .7)

# ================================================================== Shard Flock: a swallow of moonstone, wings that hinge at the shoulder; the rock it breaks out of
strip([((0, .0, -.62), .05, .04), ((0, .02, -.30), .15, .12), ((0, .0, .08), .22, .19), ((0, .03, .36), .17, .16), ((0, .07, .55), .17, .155), ((0, .06, .72), .07, .07), ((0, .03, .86), .012, .012)], "mstone", 6, caps=(False, False))
for s in (1, -1): hull([(s * x, y, z) for x, y, z in ((.0, .02, -.42), (.10, .02, -.45), (.0, -.03, -.45), (.30, .03, -1.30), (.16, .0, -.85))], "mstone", W * .85); hull([(s * x, y, z) for x, y, z in ((.13, .10, .60), (.165, .05, .62), (.13, .05, .67), (.10, .11, .64))], "ember", W * 1.1)
hull([(x, y, z) for x, y, z in ((-.08, -.02, .66), (.08, -.02, .66), (-.13, -.14, .30), (.13, -.14, .30), (0, -.16, .45))], "raw", W * .9); done("swallow", .2, .6)
for s, name in ((1, "swingr"), (-1, "swingl")):
    prof = [(0, .30, -.22, .055), (.45, .40, -.16, .05), (.95, .22, -.34, .04), (1.45, -.16, -.62, .025), (1.85, -.74, -.80, .008)]
    for a, b in zip(prof, prof[1:]):
        P = [[V(s * x, 0, z0), V(s * x, h, z0 * .55 + z1 * .45), V(s * x, 0, z1), V(s * x, -h, z0 * .55 + z1 * .45)] for x, z0, z1, h in (a, b)]
        for j in range(4): k = (j + 1) % 4; f = [P[0][j], P[0][k], P[1][k], P[1][j]]; face(f, (0, 1 if j < 2 else -1, 0), "mstone", [(a[0] / 2, (a[1] + 1) / 1.6 if j in (0, 3) else (a[2] + 1) / 1.6), (a[0] / 2, .5), (b[0] / 2, .5), (b[0] / 2, .7)], W * (1.15 if j == 0 else .85 if j == 1 else .7))
    done(name, .2, .7)
lump((0, 0, 0), (.72, .80, .68), "moon", 20, .22, k=18); done("moonrock", .3, .7)

# ================================================================== Tidal Grip: a hand of dark water; the palm looks along +z, the fingers go up; the wrist is a column that widens like a wave at its foot
strip([((0, -3.6, -.1), 1.9, 1.7), ((0, -3.0, -.05), 1.15, 1.0), ((0, -1.9, 0), .72, .56), ((0, -.75, 0), .66, .48), ((0, -.1, 0), 1.0, .50), ((0, .75, 0), 1.18, .46), ((0, 1.25, 0), 1.10, .36)], "water", 9, v=[1, .85, .62, .45, .32, .15, 0]); both([(.55, -.5, .25), (1.0, .1, .30), (1.10, .7, .25), (.5, .1, .62), (.75, .6, .52), (.6, -.2, .5)], "water", W * 1.15); done("palm", .4, .7)
strip([((0, -.12, 0), .26, .26), ((0, .08, .0), .335, .32), ((0, .5, .0), .30, .28), ((0, .92, 0), .315, .30), ((0, 1.08, 0), .24, .23)], "water", 6, W * 1.08); done("knuckle", .2, .75)
strip([((0, -.12, 0), .25, .25), ((0, .1, .0), .32, .30), ((0, .55, .0), .26, .25), ((0, .95, 0), .15, .15), ((0, 1.22, .05), .02, .02)], "water", 6, W * 1.08, caps=(True, False)); hull([(x, y, z) for x, y, z in ((-.10, .75, -.18), (.10, .75, -.18), (0, 1.36, -.02), (.05, .8, -.27), (-.05, .8, -.27))], "foam"); done("fingertip", .2, .75)
hull([V(C(i * 2.4) * math.sqrt(1 - h * h), h, S_(i * 2.4) * math.sqrt(1 - h * h)) * .52 for i in range(16) for h in [1 - 2 * (i + .5) / 16]], "mstone", W * 1.1, GEM, k=30); done("mooneye", .1, 1.)

# ================================================================== Crescent Guard: a heavy crescent (it lies in the plane x y, horns towards -x) with a grip of dragon bone between its horns
N = 12
for i in range(N):
    g = []
    for k in (i, i + 1):
        a = mix(-2.25, 2.25, k / N); f = S_(math.pi * k / N) ** .75; w = .46 * f; o = V(C(a), S_(a), 0) * 1.25; q = o - V(C(a), S_(a), 0) * w * 1.0 + V(.0, 0, 0); mid = o * .62 + q * .38; h = V(0, 0, .16 * f + .004); g.append((o, mid + h, q, mid - h, mid * .5 + o * .5 + h * .62, mid * .5 + o * .5 - h * .62))
    (o0, m0, q0, n0, e0, l0), (o1, m1, q1, n1, e1, l1) = g; u0, u1 = i / N, (i + 1) / N; mm = (o0 + o1) / 2
    for f, d, cell, c, kd in (([m0, e0, e1, m1], (0, 0, 1), "mstone", 1.12, METAL), ([e0, o0, o1, e1], (mm[0], mm[1], 2.4), "mstone", 1.5, METAL), ([q0, m0, m1, q1], (-mm[0], -mm[1], 1.6), "mstone", .72, METAL), ([n0, l0, l1, n1], (0, 0, -1), "mstone", 1.12, METAL), ([l0, o0, o1, l1], (mm[0], mm[1], -2.4), "mstone", 1.5, METAL), ([q0, n0, n1, q1], (-mm[0], -mm[1], -1.6), "mstone", .72, METAL)): face(f, d, cell, [(u0, .1), (u0, .9), (u1, .9), (u1, .1)], W * c, kd)
strip([((-.10, -.94, 0), .10, .10), ((.0, -.5, 0), .13, .12), ((.04, 0, 0), .11, .10), ((.0, .5, 0), .13, .12), ((-.10, .94, 0), .10, .10)], "bone", 6)
for y in (-.62, .62): strip([((-.02, y - .10, 0), .17, .16), ((-.02, y + .10, 0), .17, .16)], "gold", 6, W, METAL)
for y in (-.2, 0, .2): strip([((.03, y - .05, 0), .135, .125), ((.03, y + .05, 0), .135, .125)], "velvet", 6, W * 1.3, caps=(False, False))
done("crescent", .3, .6)

# ================================================================== Pearl Fang: one tooth, the root at the origin, 13 long along +y, bent towards +z
TO = [((0, 13 * f, 2.0 * f * f - .9 * f), 1.05 * (1 - f) ** .62 * (1 + .12 * S_(f * 9)) + .01) for f in (0, .06, .16, .30, .45, .60, .74, .86, .95, 1)]
strip([(p, r, r * 1.12) for p, r in TO], "pearl", 10, W, GEM, v=[1 - (i / 9) for i in range(10)], caps=(True, False))
for f, r, h, cell in ((-.02, 1.22, .55, "band"), (.075, 1.20, .16, "gold")):
    y0 = 13 * f; z0 = -.9 * max(0, f)
    for j in range(12):
        P = lambda a, y, q: V(C(T * a / 12) * q, y0 + y, S_(T * a / 12) * q * 1.1 + z0); o = P(j + .5, 0, 1) - V(0, y0, z0); u = lambda a: (a % 4) / 4 if cell == "band" else (a % 3) / 3
        face([P(j, 0, r), P(j + 1, 0, r), P(j + 1, h, r), P(j, h, r)], o, cell, [(u(j), 0), (u(j) + .25, 0), (u(j) + .25, 1), (u(j), 1)] if cell == "band" else [(u(j), 0), (u(j) + .3, 0), (u(j) + .3, .5), (u(j), .5)], W, METAL); face([P(j, h, r), P(j + 1, h, r), P(j + 1, h + .05, r - .28), P(j, h + .05, r - .28)], (0, 1, 0), "gold", [(u(j) * .9, 0), (u(j) * .9 + .1, 0), (u(j) * .9 + .1, .3), (u(j) * .9, .3)], W * 1.1, METAL)
for a in range(5): b = T * (a + .5) / 5; horn((C(b) * .9, .1, S_(b) * .95), (C(b) * 1.3, -.4, S_(b) * 1.35), (C(b) * .9, -1.5, S_(b) * .95), .20, 3, 5, "bone")
done("tooth", .5, .6)
hull([V(R.rand() - .5, (R.rand() - .5) * 1.5, R.rand() - .5) * .8 for _ in range(9)], "pearl", W, GEM); done("pearlbit", .2, .8)

# ================================================================== Kindle the Age: three dragon claws hold a bowl of stone; a burning brand; the circlet of a flame crown
for k in range(3):
    q = len(Q); a = T * k / 3 + .52
    strip([((.62, .10, 0), .20, .20), ((1.02, .42, 0), .26, .24), ((.78, .92, 0), .21, .20), ((1.12, 1.42, 0), .22, .20), ((1.42, 1.92, 0), .17, .16)], "scale", 6, W * 1.25, caps=(True, True)); horn((1.40, 1.86, 0), (1.56, 2.35, 0), (1.12, 2.62, 0), .17, 4, 5)
    for s in (-.34, 0, .34): horn((.95, .16, s * .5), (1.35, .34, s * 1.3), (1.62, -.05, s * 1.7), .11, 3, 5)
    for y, x in ((.45, 1.24), (.98, .97), (1.46, 1.32)): lock((x - .04, y, 0), (1, .35, 0), .26, .10, "gold", kind=METAL, up=(0, 0, 1))
    moved(q, lambda p, a=a: turn(p, (0, 1, 0), a))
PR = [(.28, .92), (.70, 1.04), (1.08, 1.40), (1.26, 1.82), (1.34, 1.94), (1.12, 1.96), (.98, 1.72)]
for i, (a, b) in enumerate(zip(PR, PR[1:])):
    for j in range(12):
        P = lambda k, q: V(C(T * k / 12) * q[0], q[1], S_(T * k / 12) * q[0]); o = V(C(T * (j + .5) / 12), 0, S_(T * (j + .5) / 12)); d = o * (b[1] - a[1]) - V(0, 1, 0) * (b[0] - a[0]) * 1.; face([P(j, a), P(j + 1, a), P(j + 1, b), P(j, b)], d, "band" if i == 2 else "stone", [((j % 4) / 4, 0), ((j % 4) / 4 + .25, 0), ((j % 4) / 4 + .25, 1), ((j % 4) / 4, 1)] if i == 2 else [((j % 3) / 3, i / 6), ((j % 3 + 1) / 3, i / 6), ((j % 3 + 1) / 3, (i + 1) / 6), ((j % 3) / 3, (i + 1) / 6)], W * (1.1 if i != 5 else .6), METAL if i == 2 else MATTE)
for j in range(0, 12, 2): P = lambda k, r=.99: V(C(T * k / 12) * r, 1.73, S_(T * k / 12) * r); face([V(0, 1.86, 0), P(j), P(j + 1), P(j + 2)], (0, 1, 0), "ember", [(.5, .5), (.1, .2), (.5, .1), (.9, .2)], W * 1.1)
for a, r in ((.4, .5), (1.9, .55), (3.4, .45), (5.0, .6)): lump((C(a) * r, 1.86, S_(a) * r), (.2, .14, .2), "lava", 8, .2)
done("brazier", .4, .55)
strip([((0, -.62, 0), .05, .05), ((.03, -.1, 0), .075, .07), ((0, .34, 0), .09, .09), ((0, .50, 0), .05, .05)], "wood", 5, W, v=[1, .6, .2, 0]); strip([((0, .16, 0), .115, .11), ((.01, .40, 0), .13, .125), ((0, .56, 0), .05, .05)], "lava", 5); done("brand", .2, .7)
for j in range(9): a = T * j / 9; q = len(Q); strip([((.31, -.05 + .05 * (j % 2), -.15), .035, .035), ((.35, .0, 0), .055, .05), ((.31, .05 - .05 * (j % 2), .15), .035, .035)], "lava" if j % 3 else "ember", 4, W * 1.1); moved(q, lambda p, a=a: turn(p, (0, 1, 0), a))
done("circlet", .1, .8)

# ================================================================== Last Ember: plates of cooled lava that close to a shell round the caster. Each looks out along +z at its own height; the shell stands on the ground
EGG = lambda y: 1.55 * math.sqrt(max(.02, 1 - ((y - 1.45) / 2.05) ** 2))
for n, (y0, y1, wide) in enumerate(((-.15, 1.0, T / 6), (.95, 2.1, T / 6), (2.05, 3.05, T / 5))):
    G = [[None] * 4 for _ in range(4)]
    for i in range(4):
        for j in range(4): y = mix(y0, y1, i / 3) + (R.rand() - .5) * .22; a = (j / 3 - .5) * wide * 1.06 + (R.rand() - .5) * .10; r = EGG(min(3.4, max(0, y))) + (.10 if 0 < i < 3 and 0 < j < 3 else 0) + .04 * R.rand(); G[i][j] = (V(S_(a) * r, y, C(a) * r), V(S_(a) * (r - .22), y, C(a) * (r - .22)))
    for i in range(3):
        for j in range(3): f = [G[i][j][0], G[i][j + 1][0], G[i + 1][j + 1][0], G[i + 1][j][0]]; g = [G[i][j][1], G[i][j + 1][1], G[i + 1][j + 1][1], G[i + 1][j][1]]; uv = [((j + a) / 3, (i + b) / 3) for a, b in ((0, 0), (1, 0), (1, 1), (0, 1))]; o = sum(f) / 4 * V(1, 0, 1) + V(0, n - 1, 0) * .4; face(f, o, "lava", uv); (i, j) == (1, 1) and face([G[0][0][1], G[0][3][1], G[3][3][1], G[3][0][1]], -o, "ember", col=W * .9)
    rim = [(0, 0), (0, 3), (3, 3), (3, 0)]
    for a, b in zip(rim, rim[1:] + rim[:1]): f = [G[a[0]][a[1]][0], G[b[0]][b[1]][0], G[b[0]][b[1]][1], G[a[0]][a[1]][1]]; m0 = sum(sum(G[1 + i][1 + j][0] for i in (0, 1)) for j in (0, 1)) / 4; face(f, sum(f) / 4 - m0, "ember", [(0, 0), (1, 0), (1, .4), (0, .4)], W * .8)
    done(f"crust{n}", .3, .9)
box(-.55, .5, 2.9, 3.28, -.5, .55, "lava"); Q[:] = [(p, uv, c, a, k) for p, uv, c, a, k in Q]; moved(0, lambda p: p * V(1 - .25 * (p[1] > 3), 1, 1 - .25 * (p[1] > 3))); done("crusttop", .3, .9)

# ================================================================== True Shape: the old dragon after the owner's standard (Veldanava's): long skull with brow ridges, cheek fins and two pairs of horns, a neck with belly plates and spikes, a broad chest, two wings with bones and skin
G9 = dict(k=12)
sym([(.62, .52, -.62), (.70, -.02, -.5), (.60, .62, .1), (.66, .1, .35), (.42, -.12, .3), (.40, .60, -.9), (.44, .0, -.95)], "scale", **G9); sym([(.50, .42, .3), (.52, .0, .3), (.38, .24, 1.6), (.40, -.04, 1.6), (.24, .20, 2.10), (.27, -.02, 2.14)], "scale", W * 1.05, **G9)
sym([(.20, .58, .2), (.28, .44, .3), (.10, .34, 1.7), (.17, .24, 1.7)], "gold"); both([(.36, .62, .05), (.80, .56, -.10), (.72, .40, .55), (.38, .42, .72), (.56, .62, .30)], "scale", W * .8, **G9)
for s in (1, -1):
    face([(s * .66, .18, .30), (s * .52, .18, .66), (s * .50, .36, .64), (s * .67, .38, .30)], (s, .1, .5), "light", kind=GLOW)
    face([(s * .16, .20, 2.10), (s * .25, .10, 2.06), (s * .28, .16, 1.86), (s * .18, .27, 1.88)], (s, .6, .4), "ink")
    for y, z, l, b in ((.34, -.55, 1.15, .45), (.06, -.55, 1.0, .1), (-.18, -.5, .75, -.25)): hull([(s * .60, y - .13, z), (s * .60, y + .13, z), (s * .52, y, z - .2), (s * (.60 + l * .55), y + b * .6, z - l * .85), (s * .72, y, z + .1)], "belly", W * .9)
    horn((s * .40, .55, -.5), (s * .78, 1.35, -1.2), (s * .95, 1.6, -2.7), .23, 6, 5, "gold"); horn((s * .58, .42, -.5), (s * 1.25, .75, -1.0), (s * 1.45, 1.35, -1.6), .15, 4, 5, "gold")
    for z, l in ((1.95, .30), (1.55, .18), (1.15, .20), (.75, .15)): lock((s * (.25 + (1.95 - z) * .16), .0, z), (0, -1, .1), l, .07, "light", V(1, .95, .8), up=(1, 0, 0))
done("elderhead", .4, .6)
sym([(.42, .0, -.1), (.46, -.18, .3), (.20, .0, 1.85), (.16, -.20, 1.85), (.34, -.32, .7), (.24, -.3, 1.5)], "scale", W * .95, **G9); [horn((0, -.25, z), (0, -.6, z - .1), (0, -.72 - .1 * i, z - .45), .10, 3, 4, "horn") for i, z in enumerate((.9, 1.3, 1.65))]
for s in (1, -1): [lock((s * (.17 + (1.75 - z) * .13), -.03, z), (0, 1, .1), l, .06, "light", V(1, .95, .8), up=(1, 0, 0)) for z, l in ((1.75, .24), (1.35, .16), (.95, .16))]
done("elderjaw", .3, .6)
strip([((0, -.10, 0), .50, .50), ((0, .5, 0), .52, .52), ((0, 1.08, 0), .46, .46)], "scale", 7, caps=(False, False)); [hull([(x, y + h, z) for x in (-.27, .27) for h in (0, .42) for z in (.38, .57)], "belly") for y in (-.05, .50)]; [hull([(.07, y, -.44), (-.07, y, -.44), (.07, y + .4, -.44), (-.07, y + .4, -.44), (0, y - .05, -.95)], "gold") for y in (0, .5)]; done("elderneck", .3, .7)      # one length of the neck and the tail, 1 along +y, the throat towards +z
sym([(1.15, 1.7, -.6), (1.35, 1.0, .1), (1.05, .5, .95), (.55, 1.75, .75), (.9, -.7, .55), (.95, -1.0, -.6), (1.1, .6, -1.1), (.45, 2.1, -.2), (.55, -1.3, .1)], "scale", k=10); [sym([(.62 - .06 * abs(i - 1), 1.35 - .55 * i, .86 + .12 * (i in (1, 2))), (.60 - .06 * abs(i - 1), .92 - .55 * i, 1.0 + .10 * (i == 1)), (.5, 1.30 - .55 * i, 1.12 + .08 * (i in (1, 2))), (.45, .88 - .55 * i, 1.10 + .06 * (i == 1))], "belly") for i in range(4)]
for s in (1, -1): lump((s * 1.35, .95, .1), (.62, .72, .66), "scale", 14, .06, k=12); strip([((s * 1.55, .8, .2), .40, .40), ((s * 1.95, -.35, .35), .32, .32), ((s * 1.6, -1.15, 1.25), .24, .24), ((s * 1.45, -1.35, 1.6), .26, .2)], "scale", 6); [horn((s * 1.45 + q, -1.35, 1.65), (s * 1.45 + q * 1.8, -1.15, 2.15), (s * 1.45 + q * 1.9, -1.75, 2.3), .10, 3, 4) for q in (-.2, 0, .2)]
done("elderchest", .5, .6)
for s, name in ((1, "elderwingr"), (-1, "elderwingl")):              # the shoulder is the origin; the wing goes out along x, three fingers with skin between them; both sides are there
    J = [V(0, 0, 0), V(2.0, 1.7, -.35), V(3.5, 3.4, -.2)]; TIPS = [V(7.4, 3.9, -.9), V(6.9, 1.3, -1.1), V(5.3, -1.1, -1.1), V(2.9, -2.2, -.9), V(.2, -1.6, -.5)]; f = lambda p: V(p[0] * s, p[1], p[2])
    strip([(f(J[0]), .30, .30), (f(J[1]), .24, .24), (f(J[2]), .20, .20)], "scale", 6); horn(f(J[2]), f(J[2] + V(-.1, .6, .1)), f(J[2] + V(.4, 1.0, .3)), .15, 3, 5)
    for tip in TIPS[:4]: k = J[2]; strip([(f(k), .13, .13), (f((k + tip) / 2 + V(.15, .35, .1)), .09, .09), (f(tip), .02, .02)], "scale", 4, W * 1.1, caps=(False, False))
    MID = lambda a: (J[2] + a) / 2 + V(.15, .35, .1)
    for i, (a, b) in enumerate(zip(TIPS, TIPS[1:])):
        sag = (a + b) / 2 + (J[2] - (a + b) / 2) * .26; A, B = MID(a), MID(b) if i < 3 else V(1.7, .3, -.3)
        for g in ([J[2], A, (A + B) / 2, B], [A, a, sag, (A + B) / 2], [B, (A + B) / 2, sag, b]):
            if i == 3 and g[0] is J[2]: g = [J[2], A, B, J[1]]
            for side in (1, -1): face([f(p) for p in g], (0, 0, side), "scale", [(.1, .9), (.9, .9), (.9, .1), (.1, .1)], W * (.8 + .1 * i), 0)
    face([f(p) for p in (J[0], J[1], V(1.7, .3, -.3), TIPS[4])], (0, 0, 1), "scale", col=W * .8); face([f(p) for p in (J[0], J[1], V(1.7, .3, -.3), TIPS[4])], (0, 0, -1), "scale", col=W * .8)
    part = 0; done(name, .4, .8)
for j in range(8): a = T * j / 8; q = len(Q); strip([((.335, .0, -.14), .05, .035), ((.36, .0, 0), .06, .04), ((.335, .0, .14), .05, .035)], "gold", 4, W, METAL, caps=(False, False)); horn((.35, .02, 0), (.52, .30 + .1 * (j % 2), 0), (.40, .58 + .28 * (j % 2) + .2 * (j in (0, 1, 7)), -.0), .075, 3, 4, "horn" if j % 2 else "gold"); moved(q, lambda p, a=a: turn(p, (0, 1, 0), a))
done("horncrown", .2, .7)

# ================================================================== Rain of Dead Crowns: five crowns of radius 1, each broken somewhere; the band stands on y 0
def hoop(cell, r, y0, y1, n, th, miss=(), col=W, kind=MATTE, inn=None, rep=4):
    P = lambda a, y, q: V(C(T * a / n) * q, y, S_(T * a / n) * q); x = 1. / rep
    for j in range(n):
        if j in miss: continue
        o = P(j + .5, 0, 1); u = (j % rep) * x; g = [(u, 0), (u + x, 0), (u + x, 1), (u, 1)]; face([P(j, y0, r), P(j + 1, y0, r), P(j + 1, y1, r), P(j, y1, r)], o, cell, g, col, kind); face([P(j, y0, r - th), P(j + 1, y0, r - th), P(j + 1, y1, r - th), P(j, y1, r - th)], -o, inn or cell, g, V(col) * .6, 0 if inn else kind)
        face([P(j, y1, r), P(j + 1, y1, r), P(j + 1, y1, r - th), P(j, y1, r - th)], (0, 1, 0), cell, [(u, .8), (u + x, .8), (u + x, 1), (u, 1)], V(col) * 1.1, kind)
        for k, e in ((j, (j - 1) % n), (j + 1, (j + 1) % n)):
            if e in miss: a = P(k, 0, 1); d = V(-a[2], 0, a[0]) * (1 if k > j else -1); face([P(k, y0, r), P(k, y0, r - th), P(k, y1, r - th), P(k, y1, r)], d, cell, [(0, 0), (.1, 0), (.1, 1), (0, 1)], V(col) * .8, kind)
def spike(a, r, y, h, w, th, cell, col=W, kind=MATTE, cut=1., lean=0.):
    d = V(C(a), 0, S_(a)); s = V(-S_(a), 0, C(a)); b = [d * (r - th * (.5 - .45 * o)) + s * w * q + V(0, y - .05, 0) for o in (1, -1) for q in (-1, 1)]; t = d * (r - th * .5 + lean) + V(0, y + h, 0); hull([*b, *([t] if cut >= 1 else [x + (t - x) * cut + V(0, R.rand() * .12, 0) for x in b])], cell, col, kind)
hoop("iron", 1.0, 0, .34, 10, .13, (3,), W * 1.35, METAL); [spike(T * (j + .5) / 10, 1.0, .34, .62 + .3 * (j % 3 == 0), .22, .13, "iron", W * 1.35, METAL, .45 if j in (7, 4) else 1) for j in range(10) if j not in (3, 8)]; [lump((C(T * (j + .5) / 10) * 1.02, .17, S_(T * (j + .5) / 10) * 1.02), (.10, .10, .10), "gold", 5, 0, kind=METAL) for j in range(0, 10, 2)]; done("crowniron", .3, .55)
for k in range(2):
    n = 9; rr = [((C(T * j / n) * (1 + .09 * C(T * j * 5 / n + math.pi * k)), .22 + .15 * S_(T * j * 5 / n + math.pi * k), S_(T * j / n) * (1 + .09 * C(T * j * 5 / n + math.pi * k))), .10, .10) for j in range(n + (1 if k else -1))]; strip(rr, "wood", 4, W * (1.25 if k else 1.0), caps=(False, False))
for j in range(10): a = j * 2.4; o = V(C(a), 0, S_(a)); b = o * 1.02 + V(0, .22, 0); d = o * (.8 if j % 3 else -.2) + V(0, (.9, .5, 1.3)[j % 3], 0) + V(-o[2], 0, o[0]) * (.5 if j % 2 else -.5); lock(b, d, .36 + .2 * (j % 3 == 0), .065, "horn", W * 1.4, flat=1, up=(.3, .2, 1))
done("crownthorn", .3, .55)
hoop("band", 1.0, 0, .36, 10, .12, (8,), W * 1.1, METAL, "velvet")
for j in range(10):
    if j in (8, 2): continue
    a = T * (j + .5) / 10; big = j % 3 == 0; spike(a, 1.0, .36, .72 if big else .36, .17, .11, "gold", W * 1.1, METAL, .6 if j == 5 else 1); g = V(C(a), 0, S_(a)); lump(g * 1.03 + V(0, .18, 0), (.12, .14, .12), "gemr" if j % 2 else "gemb", 5, 0, kind=GEM, k=20)
    if big and j != 5: lump(g * .96 + V(0, 1.12, 0), (.13, .13, .13), "gemr", 6, 0, kind=GEM, k=20)
for a in (0, math.pi / 2 * 1.0): strip([((C(a) * .94, .4, S_(a) * .94), .06, .05), ((C(a) * .75, .85, S_(a) * .75), .07, .05), ((C(a) * .3, 1.12, S_(a) * .3), .06, .05)], "gold", 4, W, METAL)
done("crownjewel", .3, .55)
hoop("bone", 1.0, .02, .26, 10, .16, (6,), W * 1.05)
for j in range(10):
    if j == 6: continue
    a = T * (j + .5) / 10; o = V(C(a), 0, S_(a)); horn(o * .98 + V(0, .15, 0), o * 1.28 + V(0, .7, 0), o * (.95 + .1 * (j % 2)) + V(0, 1.05 + .3 * (j % 2), 0), .17, 2, 4, "bone", W * 1.1)
sym([(.24, .55, 1.02), (.28, .30, 1.0), (.14, .06, 1.05), (.20, .62, .86), (.22, .25, 1.12), (.16, .52, 1.12), (.10, .05, 1.12)], "bone", W * 1.15); [face([(s * .06, .28, 1.15), (s * .19, .28, 1.12), (s * .18, .43, 1.12), (s * .06, .42, 1.15)], (0, 0, 1), "ink") for s in (1, -1)]; done("crownbone", .3, .55)
for j in range(-5, 6):                                          # the wreath is open in front, its two branches of gold leaves run to the back
    if j == 0: continue
    a = -math.pi / 2 + j * .53; s = 1 if j > 0 else -1; o = V(C(a), 0, S_(a)); tn = V(-S_(a), 0, C(a)) * s
    for up in (1, -1):
        if j == 4 and up > 0: continue
        b = o * .97 + V(0, .28, 0); tip = b + tn * .68 + V(0, up * .48, 0) + o * .22; w = np.cross(tip - b, o); w = unit(w) * .23; m0 = (b + tip) / 2; hull([b, tip, m0 + w, m0 - w, m0 + o * .08], "leaf", W * 1.15, METAL, k=24)
    if j % 3 == 0: lump(o * 1.05 + V(0, .28, 0), (.08, .08, .08), "gemr", 6, 0, kind=GEM)
for s in (1, -1): strip([((C(-math.pi / 2 + s * q) * .96, .28, S_(-math.pi / 2 + s * q) * .96), .05, .05) for q in (.12, .75, 1.4, 2.05, 2.7)], "wood", 4)
done("crownwreath", .3, .6)

# ================================================================== Coil of Ages: one length of the tail (1 along +y, back towards +z, radius 1), a moss-grown one with an old spear, the spiked tip
def tail(extra):
    n = 8; P = lambda a, y, r: V(S_(T * a / n) * r * (1.0 if abs(a % n - n / 2) > .6 else 1), y, C(T * a / n) * r)
    for j in range(n):
        back = C(T * (j + .5) / n) > -.55; o = P(j + .5, 0, 1); u = (j % 3) / 3; g = [(u, 0), (u + .333, 0), (u + .333, 1), (u, 1)]; face([P(j, -.10, 1.0), P(j + 1, -.10, 1.0), P(j + 1, 1.95, .90), P(j, 1.95, .90)], o, "scale" if back else "belly", g if back else [((j - 3) / 3, 0), ((j - 2) / 3, 0), ((j - 2) / 3, 1), ((j - 3) / 3, 1)], W * 1.05); face([P(j, -.14, 1.07), P(j + 1, -.14, 1.07), P(j + 1, .08, 1.05), P(j, .08, 1.05)], o, "gold", [(u, .1), (u + .3, .1), (u + .3, .6), (u, .6)], W * .95, METAL); face([P(j, .08, 1.05), P(j + 1, .08, 1.05), P(j + 1, .10, .95), P(j, .10, .95)], (0, 1, 0), "gold", [(u, .1), (u + .3, .1), (u + .3, .3), (u, .3)], W * .7)
    for o in (.0, .95): hull([(x, y + o, z) for x, y, z in ((.16, .15, .85), (-.16, .15, .85), (.10, .85, .85), (-.10, .85, .85), (0, .15, 1.62), (0, .02, 1.55), (0, .6, 1.1))], "horn", W * 1.5)
    if extra:
        for a, y, r in ((.9, .6, .40), (1.5, .45, .30), (.5, 1.25, .30), (-1.3, 1.1, .36)): lump((S_(a) * .93, y, C(a) * .93), (r, r * .9, r), "moss", 10, .2)
        strip([((-.55, .5, .55), .05, .05), ((-1.35, .85, 1.35), .05, .05), ((-2.05, 1.1, 2.15), .045, .045)], "wood", 4); lock((-1.05, .72, 1.05), (-.7, -.6, .1), .5, .16, "velvet", W * 1.6, flat=.2)
tail(False); done("tail", .4, .65); tail(True); done("tailold", .4, .65)
strip([((0, -.1, 0), 1.0, 1.0), ((0, 1.2, 0), .72, .72), ((0, 2.6, 0), .42, .42), ((0, 3.6, 0), .2, .2)], "scale", 7, W * 1.05, caps=(False, False)); [horn((C(a) * .35, 2.4 + .3 * q, S_(a) * .35), (C(a) * 1.3, 3.2 + .3 * q, S_(a) * 1.3), (C(a) * 1.5, 4.6 + .6 * q, S_(a) * 1.5), .26, 4, 5) for q, a in enumerate((.0, 1.57, 3.14, 4.71))]; horn((0, 3.4, 0), (0, 4.4, 0), (0, 5.6, .2), .26, 3, 5); done("tailtip", .4, .65)
# ------------------------------------------------------------------ into Blender: one object each with its unwrapping, the shade of joints and corners baked, the scene saved
bpy.ops.wm.read_factory_settings(use_empty=True); PNG = os.path.abspath(sys.argv[2])
mat = bpy.data.materials.new("kit"); mat.use_nodes = True; nt = mat.node_tree; bs = nt.nodes["Principled BSDF"]; at = nt.nodes.new("ShaderNodeVertexColor"); at.layer_name = "Col"; mx = nt.nodes.new("ShaderNodeMix"); mx.data_type = "RGBA"; mx.blend_type = "MULTIPLY"; mx.inputs[0].default_value = 1
im = nt.nodes.new("ShaderNodeTexImage"); im.image = bpy.data.images.load(PNG); im.interpolation = "Closest"; im.image.pack(); nt.links.new(im.outputs["Color"], mx.inputs[7]); nt.links.new(at.outputs["Color"], mx.inputs[6]); nt.links.new(mx.outputs[2], bs.inputs["Base Color"])
golden = [unit(V(math.cos(i * 2.39996) * math.sqrt(1 - ((i + .5) / 48) ** 2), math.sin(i * 2.39996) * math.sqrt(1 - ((i + .5) / 48) ** 2), (i + .5) / 48)) for i in range(48)]; lines = []; X = 0
for name, (faces, far, low) in MODELS.items():
    body = [f for f in faces if f[4] & 7 != GLOW]; tree = BVHTree.FromPolygons([Vector(p) for f in body for p in f[0]], [[4 * i + k for k in range(4)] for i in range(len(body))]); out = []
    for p, uv, c, prt, kind in faces:
        n = unit(np.cross(p[2] - p[0], p[3] - p[1])); mid = sum(p) / 4; shade = []
        for x, col in zip(p, c):
            if kind & 7 == GLOW or low >= 1: shade.append(col); continue
            t = unit(np.cross(n, V(.31, .87, .39))); b = np.cross(n, t); a_ = x + (mid - x) * .12 + n * .012; hit = 0
            for g in golden: h = tree.ray_cast(Vector(a_), Vector(t * g[0] + b * g[1] + n * g[2]), far); hit += (1 - h[3] / far) if h[0] is not None else 0
            shade.append(col * mix(1, low, min(1, 1.6 * hit / len(golden))))
        out.append((p, uv, shade, prt, kind))
    me = bpy.data.meshes.new(name); me.from_pydata([(x[0], -x[2], x[1]) for f in out for x in f[0]], [], [[4 * i + k for k in range(4)] for i in range(len(out))]); uvl = me.uv_layers.new(name="UVMap"); cl = me.color_attributes.new("Col", "FLOAT_COLOR", "CORNER")
    for i, f in enumerate(out):
        for k in range(4): uvl.data[4 * i + k].uv = (f[1][k][0] / SW, 1 - f[1][k][1] / SH); cl.data[4 * i + k].color = (*f[2][k], 1)
    me.materials.append(mat); ob = bpy.data.objects.new(name, me); bpy.context.collection.objects.link(ob); ob.location.x = X; X += 4; print(name, len(out), end="  ", flush=True)
    # a colour over white (night fur is lifted) is kept in the byte as far as it goes
    raw = b"".join(struct.pack(">12h8h", *(int(round(v * 2000)) for x in f[0] for v in x), *(int(round(v)) for x in f[1] for v in (x[0] * 4096 / SW, x[1] * 4096 / SH))) + bytes(int(round(255 * min(1, max(0, v)))) for x in f[2] for v in x) + bytes((f[3], f[4])) for f in out); s = base64.b64encode(gzip.compress(raw, 9, mtime=0)).decode()
    lines.append(f"    static final Props.Model {name.upper()} = Props.read({len(out)}, {max(f[3] for f in out) + 1},\n            " + "\n            + ".join(f'"{s[i:i + 230]}"' for i in range(0, len(s), 230)) + ");")
bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, "dragonb_kit.blend")); print()
open(sys.argv[1], "w", encoding="utf8").write("package com.newuniverse.nusmp.vfx.client.follower.magic;\n\n/** The solid things of the Primordial Dragon's second eleven attacks, modelled in Blender: docs/owner/art/follower_rework/primordial_dragon/kit/dragonb_kit.py writes this file. Drawn by {@link Props#thing} and DragonBMoves. */\nfinal class DragonBModels {\n    private DragonBModels() {}\n\n" + "\n".join(lines) + "\n}\n")
