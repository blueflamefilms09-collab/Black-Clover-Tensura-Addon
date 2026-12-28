"""Models the solid things of the Sovereign of Hollow Stars' second set of attacks in Blender: the star gate with its leaves and star stones, the horned rift gate with pane, keystone and step, the lens in its fork, the gravity mine and clods,
the crane of night glass with jointed wings, the black sun and its crust plates, a twelfth of the corona, the mended bowl and the slabs of the split lane. Unwraps them onto magic_kit_hollowb.png, bakes the soft shade into the corners' colours,
saves kit_hollowb.blend beside this file and writes HollowBModels.java (drawn by Props.thing).
  <python with bpy> make_kit_hollowb.py <HollowBModels.java to write> <magic_kit_hollowb.png>
Blocks, y up, the front looks along +z. The helpers and the baking come from clockwork/kit/make_kit_clock.py."""
import base64, gzip, math, os, struct, sys
import bpy, bmesh, numpy as np
from mathutils import Vector
from mathutils.bvhtree import BVHTree
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE); sys.dont_write_bytecode = True
from paint_kit_hollowb import AT
V = lambda *a: np.array(a[0] if len(a) == 1 else a, float); unit = lambda v: v / max(1e-9, np.linalg.norm(v)); R = np.random.RandomState(7); T = math.tau; mix = lambda a, b, k: a + (b - a) * k
MATTE, METAL, GEM, GLOW, LEAF = range(5); FINE = 8; SW = SH = 256; W = V(1, 1, 1)
WHOLE = ("lens", "night", "inlay", "step")
Q, MODELS, part = [], {}, 0
O, B = V(0, 0, 0), np.eye(3)                                   # where the next faces stand: a place and three directions (rows)
def rot(axis, deg): c, s = math.cos(math.radians(deg)), math.sin(math.radians(deg)); return {"x": np.array([[1, 0, 0], [0, c, s], [0, -s, c]]), "y": np.array([[c, 0, -s], [0, 1, 0], [s, 0, c]]), "z": np.array([[c, s, 0], [-s, c, 0], [0, 0, 1]])}[axis]
class at:
    """everything inside is moved to a place and turned (rows of the matrix = where x, y and z go)"""
    def __init__(self, x=0, y=0, z=0, m=None): self.o, self.m = V(x, y, z), np.eye(3) if m is None else m
    def __enter__(self): global O, B; self.old = O, B; O, B = O + self.o @ B, self.m @ B
    def __exit__(self, *a): global O, B; O, B = self.old
def quad(p, uv, col=W, kind=METAL): Q.append(([V(x) @ B + O for x in p], [tuple(map(float, x)) for x in uv], [V(col)] * 4 if np.ndim(col[0]) == 0 else [V(x) for x in col], part, kind))
def pic(p, n, col=W, kind=METAL, u0=0, v0=0, u1=1, v1=1): x, y, w, h = AT[n]; X = lambda u: x + .25 + (w - .5) * u; Y = lambda v: y + .25 + (h - .5) * v; quad(p, [(X(u0), Y(v1)), (X(u1), Y(v1)), (X(u1), Y(v0)), (X(u0), Y(v0))], col, kind)      # a whole cell or a part of it over one face: low left, low right, high right, high left
def fit(n, st, off):
    x, y, a, b = AT[n]; st = np.array(st, float); lo, hi = st.min(0), st.max(0); size = np.maximum(hi - lo, 1e-6); room = V(a - .4, b - .4); k = np.minimum(1, room / size); st = (st - lo) * k; free = room - size * k; o = V(off[0] % 1, off[1] % 1) * free
    return [(x + .2 + s + o[0], y + b - .2 - t - o[1]) for s, t in st]
def skin(pts, n, cell, k=16., axis=None):
    if axis is not None: o, d, l = V(axis[0]), unit(V(axis[1])), axis[2]; s = unit(np.cross(d, n) if abs(d @ n) < .95 else np.cross(d, V(.3, .8, .5))); h = AT[cell][3]; return fit(cell, [((p - o) @ s * k, np.clip((p - o) @ d / l, 0, 1) * (h - 1)) for p in pts], (R.rand(), 0))
    a = np.argmax(np.abs(n)); f = [(lambda p: (p[2] * -np.sign(n[0]), p[1])), (lambda p: (p[0], -p[2] * np.sign(n[1]))), (lambda p: (p[0] * np.sign(n[2]), p[1]))][a]; return fit(cell, [V(f(p)) * k for p in pts], (R.rand(), R.rand()))
def face(p, cell, col=W, kind=METAL, k=16., tint=.04): p = [V(x) for x in p]; n = unit(np.cross(p[2] - p[0], p[3] - p[1])); quad(p, skin(p, n, cell, k), V(col) * (1 + (R.rand() - .5) * 2 * tint), kind)
def mesh(bm, cell, col=W, kind=METAL, k=16., axis=None, tint=.05, out=None):
    bmesh.ops.triangulate(bm, faces=bm.faces[:]); bmesh.ops.join_triangles(bm, faces=bm.faces[:], angle_face_threshold=.35, angle_shape_threshold=1.4, cmp_seam=False, cmp_sharp=False, cmp_uvs=False, cmp_vcols=False, cmp_materials=False)
    for f in bm.faces:
        p = [V(*v.co) for v in f.verts]; n = unit(V(*f.normal))
        if out is not None and n @ V(out) > .8: continue                          # a side nobody can see
        uv = skin(p, n, cell, k, axis)
        if len(p) == 3: p, uv = [*p, p[2]], [*uv, uv[2]]
        quad(p, uv, V(col) * (1 + (R.rand() - .5) * 2 * tint), kind)
    bm.free()
def hull(pts, cell, *a, **q):
    bm = bmesh.new(); [bm.verts.new(tuple(p)) for p in pts]; r = bmesh.ops.convex_hull(bm, input=bm.verts[:]); bmesh.ops.delete(bm, geom=list({g for g in r["geom_interior"] + r["geom_unused"] if isinstance(g, bmesh.types.BMVert)}), context="VERTS")
    bmesh.ops.dissolve_limit(bm, angle_limit=.09, verts=bm.verts[:], edges=bm.edges[:]); bmesh.ops.recalc_face_normals(bm, faces=bm.faces[:]); mesh(bm, cell, *a, **q)
def loft(rings, cell, *a, caps=(True, True), **q):
    bm = bmesh.new(); r = [[bm.verts.new(tuple(p)) for p in g] for g in rings]; n = len(r[0])
    for x, y in zip(r, r[1:]): [bm.faces.new((x[i], x[(i + 1) % n], y[(i + 1) % n], y[i])) for i in range(n)]
    if caps[0]: bm.faces.new(r[0][::-1])
    if caps[1]: bm.faces.new(r[-1])
    bmesh.ops.recalc_face_normals(bm, faces=bm.faces[:]); mesh(bm, cell, *a, **q)
def path(rows, sides=6, turn=.5):
    P = [V(r[0]) for r in rows]; out = []
    for i, (c, r) in enumerate(rows): d = unit(P[min(i + 1, len(P) - 1)] - P[max(i - 1, 0)]); x = V(1, 0, 0) - d * d[0]; x = unit(x if np.linalg.norm(x) > .2 else V(0, 0, 1) - d * d[2]); y = np.cross(d, x); out.append([P[i] + (x * math.cos(T * (j + turn) / sides) + y * math.sin(T * (j + turn) / sides)) * r for j in range(sides)])
    return out
def box(x0, x1, y0, y1, z0, z1, cell, col=W, faces="xXyYzZ", kind=METAL, k=16.):
    F = {"Z": ((x0, y0, z1), (x1, y0, z1), (x1, y1, z1), (x0, y1, z1)), "z": ((x1, y0, z0), (x0, y0, z0), (x0, y1, z0), (x1, y1, z0)), "X": ((x1, y0, z1), (x1, y0, z0), (x1, y1, z0), (x1, y1, z1)), "x": ((x0, y0, z0), (x0, y0, z1), (x0, y1, z1), (x0, y1, z0)), "Y": ((x0, y1, z1), (x1, y1, z1), (x1, y1, z0), (x0, y1, z0)), "y": ((x0, y0, z0), (x1, y0, z0), (x1, y0, z1), (x0, y0, z1))}
    for f in faces: face(F[f], cell, col, kind, k)
def turned(rows, sides, cells, col=W, kind=METAL, turn=.5, cap=(None, None), wrap=None):
    """a body turned round y through rows of (radius, height); cells: one picture for all or one for each step, which runs round it; wrap = how many pixels of it go to one side"""
    q = lambda g, r, y: V(math.cos(g) * r, y, -math.sin(g) * r)
    for i, ((r0, y0), (r1, y1)) in enumerate(zip(rows, rows[1:])):
        c = cells if isinstance(cells, str) else cells[i]; x, y, w, h = AT[c]; px = wrap or max(3, min(w, T * max(r0, r1) / sides * 16)); hi = min(h - .5, max(3, 16 * math.hypot(r1 - r0, y1 - y0))); hi = h - .5 if h <= 16 else hi
        for j in range(sides):
            a, b = T * (j + turn) / sides, T * (j + 1 + turn) / sides; u = (j * px) % max(1, w - px + .01); quad([q(a, r0, y0), q(b, r0, y0), q(b, r1, y1), q(a, r1, y1)], [(x + .2 + u, y + .25 + hi), (x + u + px - .2, y + .25 + hi), (x + u + px - .2, y + .25), (x + .2 + u, y + .25)], (col if np.ndim(col[0]) == 0 else V(col[i])) * (1 + (R.rand() - .5) * .06), kind)
    for e, (r, y), s in ((cap[0], rows[0], -1), (cap[1], rows[-1], 1)):
        if e: disc([q(T * (j + turn) / sides * s, r, y) for j in range(sides)], e, col if np.ndim(col[0]) == 0 else V(col[0]), kind)
def disc(p, cell, col=W, kind=METAL):
    """a round plate as a fan of quads, its picture laid over it as a whole"""
    n = len(p); mid = sum(p) / n; r = max(np.linalg.norm(x - mid) for x in p); nn = unit(np.cross(p[1] - p[0], p[2] - p[1])); up = V(0, 1, 0) if abs(nn[1]) < .9 else V(0, 0, -1) * np.sign(nn[1]); s = unit(np.cross(up, nn)); up = np.cross(nn, s); x, y, w, h = AT[cell]; m = min(w, h) if cell in WHOLE else min(w, h, 32 * r); uv = lambda v: (x + w / 2 + (v - mid) @ s / r * (m / 2 - .3), y + h / 2 - (v - mid) @ up / r * (m / 2 - .3)); e = 1 if m == min(w, h) else 1
    for j in range(0, n, 2): f = [mid, p[j], p[(j + 1) % n], p[(j + 2) % n]]; quad(f, [uv(v) for v in f], col, kind)
DARK = W * .62
def lower():
    for i, (p, uv, c, a, k) in enumerate(Q): s = max(range(4), key=lambda s: p[(s + 2) % 4][1] + p[(s + 3) % 4][1] - p[s][1] - p[(s + 1) % 4][1]); o = [(s + j) % 4 for j in range(4)]; Q[i] = ([p[j] for j in o], [uv[j] for j in o], [c[j] for j in o], a, k)
def done(name, far=.4, low=.6): global part; lower(); MODELS[name] = (list(Q), far, low); Q.clear(); part = 0
def pr(r, a, y=0.): return V(math.sin(a) * r, y, math.cos(a) * r)              # round y, a = 0 looks along +z
def ringed(rows, sides, cells, col=W, a0=0., a1=T, kind=METAL, ends=False):
    """a closed profile of (radius, height) carried round y from a0 to a1; cells one or one for each side of the profile (None = open)"""
    n = len(rows)
    for i in range(n):
        c = cells if isinstance(cells, str) or cells is None else cells[i]
        if c is None: continue
        (r0, y0), (r1, y1) = rows[i], rows[(i + 1) % n]
        for j in range(sides):
            a, b = a0 + (a1 - a0) * j / sides, a0 + (a1 - a0) * (j + 1) / sides; p = [pr(r0, a, y0), pr(r0, b, y0), pr(r1, b, y1), pr(r1, a, y1)]
            if c in ("band", "bandb"): u = (j % 3) / 3; pic(p, c, V(col), kind, u, 0, u + 1 / 3, 1)
            else: face(p, c, col, kind)
def spike(base, tip, r, cell, col=W, sides=4, kind=METAL, turn=.5):
    base, tip = V(base), V(tip); d = unit(tip - base); x = unit(np.cross(d, V(0, 1, 0) if abs(d[1]) < .9 else V(1, 0, 0))); y = np.cross(d, x); P = [base + (x * math.cos(T * (j + turn) / sides) + y * math.sin(T * (j + turn) / sides)) * r for j in range(sides)]
    for j in range(sides): a, b = P[j], P[(j + 1) % sides]; quad([a, b, tip, tip], [*fit(cell, [(0, 0), (r * 20, 0), (r * 10, np.linalg.norm(tip - base) * 16)], (0, 0)), fit(cell, [(0, 0), (r * 20, 0), (r * 10, np.linalg.norm(tip - base) * 16)], (0, 0))[2]], V(col) * (1.05, .9, .8, 1.0)[j % 4], kind)
def gem(c, r, h, cell="jewel", col=W, sides=4, kind=GEM):
    c = V(c); P = [c + V(math.cos(T * (j + .5) / sides) * r, 0, math.sin(T * (j + .5) / sides) * r) for j in range(sides)]
    for s in (1, -1):
        for j in range(sides): a, b = P[j], P[(j + 1) % sides]; a, b = (b, a) if s > 0 else (a, b); t = c + V(0, h * s, 0); x, y, w, hh = AT[cell]; quad([a, b, t, t], [(x + 1, y + hh - 1), (x + w - 1, y + hh - 1), (x + w / 2, y + 1), (x + w / 2, y + 1)], V(col) * (1.1, .85, .7, .95)[j % 4], kind)
def ico(r, cell, seed, rough=.18, col=W, squash=1.):
    g = np.random.RandomState(seed); f = (1 + 5 ** .5) / 2; P = [V(*p) for p in ((-1, f, 0), (1, f, 0), (-1, -f, 0), (1, -f, 0), (0, -1, f), (0, 1, f), (0, -1, -f), (0, 1, -f), (f, 0, -1), (f, 0, 1), (-f, 0, -1), (-f, 0, 1))]
    hull([unit(p) * r * g.uniform(1 - rough, 1 + rough) * V(1, squash, 1) for p in P], cell, col, MATTE, k=26, tint=.12)
def slab(poly, y0, y1, top, side, under, col=W, kind=MATTE, k=16.):
    """a thick plate over a flat outline (x, z), counted so that it turns from +z to +x"""
    n = len(poly); u = [V(x, y1, z) for x, z in poly]; d = [V(x, y0, z) for x, z in poly]
    for i in range(1, n - 1, 2):
        q = [u[0], u[i], u[i + 1], u[min(i + 2, n - 1)]]; e = [d[0], d[min(i + 2, n - 1)], d[i + 1], d[i]]
        if top: face(q, top, col, kind, k)
        if under: face(e, under, col, METAL, k)
    for i in range(n): a, b = i, (i + 1) % n; face([d[a], d[b], u[b], u[a]], side, V(col) * .95, kind, k)

# ================================================================== STARFALL BEAM: the star gate (a round window of silver that lies in the sky), one of its eight leaves, a sinking star stone
ringed([(1.46, -.20), (1.80, -.26), (1.98, 0), (1.80, .22), (1.46, .16)], 14, ["silver", "band", "silver", "silver", "band"], W)
for i in range(8):
    a = T * i / 8; spike(pr(1.86, a), pr(2.75 if i % 2 == 0 else 2.35, a, -.10), .24, "horn", W * 1.05); b = T * (i + .5) / 8; spike(pr(1.72, b, -.22), pr(1.72, b, -.62), .13, "jewel", W, 3, GEM)
done("window", .4, .6)
f = [(0, 0), (-.56, .02), (-.44, .55), (0, 1.42), (.44, .55), (.56, .02)]     # hinge at the ring, the point at the middle: lies along -z, night on the side that faces down
def leaf(t, cell, s, y): return [V(x * s, y, -.02 - (z - .04) * s) for x, z in f]
o, i_ = leaf(0, 0, 1, .05), leaf(0, 0, 1, -.05)
for q in ((0, 1, 2, 3), (0, 3, 4, 5)): face([o[j] for j in q][::-1], "night", W * 1.1, GEM, 26); face([i_[j] for j in q], "silver", W * .9)
for a in range(6): b = (a + 1) % 6; face([i_[b], i_[a], o[a], o[b]], "silver", W * 1.1)
spike((0, -.05, -.45), (0, -.18, -1.30), .10, "horn"); done("petal", .3, .8)
ico(.5, "crust", 11, .2, W * 1.1, 1.25); done("starstone", .3, .85)

# ================================================================== RIFT GATE: horned arch on two steps, its pane of night, the loose keystone, a step of the road
def P2(x, y, z): return V(x, y, z)
slab([(-2.1, 1.0), (2.1, 1.0), (2.3, .7), (2.3, -.7), (2.1, -1.0), (-2.1, -1.0), (-2.3, -.7), (-2.3, .7)], 0, .22, "stone", "band", None, W, MATTE); slab([(-1.75, .68), (1.75, .68), (1.75, -.68), (-1.75, -.68)], .22, .42, "stone", "stone", None, W * 1.12, MATTE)
for s in (1, -1):
    X = lambda x: s * x
    hull([(X(x), y, z) for x, z in ((1.02, .46), (1.72, .46), (1.02, -.46), (1.72, -.46)) for y in (.42, .85)], "silver", W * .95)
    hull([(X(x), .85, z) for x in (1.08, 1.62) for z in (.38, -.38)] + [(X(x), 2.55, z) for x in (1.02, 1.50) for z in (.30, -.30)], "crust", W * 1.1, MATTE)
    hull([(X(x), y, z) for x, z in ((.92, .40), (1.62, .40), (.92, -.40), (1.62, -.40)) for y in (2.5, 2.78)], "silver", W * 1.05)
    A = [((X(1.27), 2.74, 0), .36), ((X(1.16), 3.30, 0), .34), ((X(.80), 3.82, 0), .31), ((X(.34), 4.18, 0), .27)]; loft(path(A, 6), "crust", W * 1.05, MATTE)                                         # the pointed arch, open at the top where the keystones float
    spike((X(.36), 4.16, 0), (X(.06), 4.62, 0), .20, "horn", W); H_ = path([((X(1.36), 2.9, 0), .27), ((X(1.95), 3.35, 0), .22), ((X(2.18), 4.05, 0), .16), ((X(1.98), 4.85, 0), .09), ((X(1.62), 5.35, 0), .015)], 5); loft(H_, "horn", W * 1.05)          # the horns
    for z in (.40, -.40): gem((X(1.36), 1.70, z), .15, .34)
done("arch", .4, .55)
pane = [V(-1.12, .42, 0), V(1.12, .42, 0), V(1.06, 2.6, 0), V(.98, 3.15, 0), V(.62, 3.66, 0), V(0, 4.25, 0), V(-.62, 3.66, 0), V(-.98, 3.15, 0), V(-1.06, 2.6, 0)]; x, y, w, h = AT["night"]; uv = lambda p: (x + 1 + (p[0] + 1.15) / 2.3 * (w - 2) * .62 + 12, y + h - 1 - (p[1] - .4) / 3.9 * (h - 2))
for q in ((0, 1, 2, 8), (8, 2, 3, 7), (7, 3, 4, 6), (6, 4, 5, 5)): quad([pane[j] for j in q], [uv(pane[j]) for j in q], W * 1.15, GEM + 0); quad([pane[j] for j in q][::-1], [uv(pane[j]) for j in q][::-1], W * 1.15, GEM)
done("pane", .3, 1)
hull([(x, y, z) for x, y, z in ((-.20, 0, .24), (.20, 0, .24), (-.20, 0, -.24), (.20, 0, -.24), (-.36, .62, .30), (.36, .62, .30), (-.36, .62, -.30), (.36, .62, -.30))], "crust", W * 1.15, MATTE); [gem((0, .34, z), .13, .2) for z in (.28, -.28)]; done("keystone", .3, .8)
slab([(-.62, .34), (-.30, .52), (.34, .50), (.64, .24), (.60, -.30), (.26, -.52), (-.34, -.50), (-.64, -.26)], -.16, .10, None, "stone", None, W * 1.1); disc([V(x, .10, z) for x, z in ((-.62, .34), (-.30, .52), (.34, .50), (.64, .24), (.60, -.30), (.26, -.52), (-.34, -.50), (-.64, -.26))], "step", W * 1.2, GEM); done("step", .2, .9)

# ================================================================== LENS RING: a great lens in its mount on a fork, the arm that carries it
def tor(r, n=12):
    for (r0, z0), (r1, z1), c in (((.60, .12), (.80, .06), "silver"), ((.80, .06), (.80, -.06), "band"), ((.80, -.06), (.60, -.12), "silver")):
        for j in range(n): a, b = T * j / n, T * (j + 1) / n; q = lambda r, g, z: V(math.sin(g) * r, .98 + math.cos(g) * r, z); p = [q(r0, a, z0), q(r0, b, z0), q(r1, b, z1), q(r1, a, z1)]; (pic(p, "band", W, METAL, (j % 3) / 3, 0, (j % 3 + 1) / 3, 1) if c == "band" else face(p, c, W * 1.05))
tor(.7)
x, y, w, h = AT["lens"]
for s in (1, -1):                                                # both faces of the glass bulge and carry the sky upside down
    uv = lambda p: (x + 32 + p[0] * s / .62 * 30.5, y + 32 - (p[1] - .98) / .62 * 30.5); q = lambda r, g, z: V(math.sin(g) * r, .98 + math.cos(g) * r, z * s)
    for j in range(12):
        a, b = T * j / 12, T * (j + 1) / 12; p = [q(.62, a, .08), q(.62, b, .08), q(.36, b, .22), q(.36, a, .22)]; p = p if s < 0 else p[::-1]; quad(p, [uv(v) for v in p], W, GEM)
    for j in range(0, 12, 2): a = [T * (j + k) / 12 for k in range(3)]; p = [V(0, .98, .27 * s), q(.36, a[0], .22), q(.36, a[1], .22), q(.36, a[2], .22)]; p = p if s < 0 else p[::-1]; quad(p, [uv(v) for v in p], W * 1.05, GEM)
for s in (1, -1): loft(path([((s * .10, .02, 0), .09), ((s * .60, .14, 0), .08), ((s * .90, .98, 0), .09)], 4), "burnt", W * 1.25); gem((s * .96, .98, 0), .11, .13)
turned([(.17, -.14), (.17, .10), (.10, .16)], 8, "silver", cap=("silver", "silver")); done("lens", .3, .7)
turned([(.13, 0), (.09, .5), (.13, 1)], 6, "burnt", W * 1.3); turned([(.20, -.12), (.22, 0), (.20, .12)], 8, "silver", cap=("silver", "silver")); done("strut", .2, .8)

# ================================================================== GRAVITY WELL MINE: iron ball with eight blunt horns; clods of the ground
turned([(.0, -.62), (.34, -.53), (.55, -.28), (.62, -.07)], 12, "iron", W * 1.35); turned([(.62, .07), (.55, .28), (.34, .53), (.0, .62)], 12, "iron", W * 1.45); turned([(.60, -.07), (.60, .07)], 12, "core", W, GEM); turned([(.62, -.07), (.66, -.10), (.66, -.05), (.60, -.05)], 12, "silver", W * .9); turned([(.60, .05), (.66, .05), (.66, .10), (.62, .07)], 12, "silver")
for i in range(8):
    a, el = T * (i % 4 + (.5 if i > 3 else 0)) / 4 , (.62 if i < 4 else -.50); d = V(math.sin(a) * math.cos(el), math.sin(el), math.cos(a) * math.cos(el)); x = unit(np.cross(d, V(0, 1, 0))); m = np.array([x, d, np.cross(x, d)])
    with at(*(d * .50), m): turned([(.20, 0), (.20, .10), (.13, .12), (.11, .34), (.05, .42)], 6, ["silver", "silver", "horn", "horn"], W, cap=(None, "silver"))
turned([(.16, .56), (.16, .66), (.08, .72)], 6, "silver", cap=(None, "core")); done("mine", .35, .6)
G = np.random.RandomState(5)
for v in range(2):
    p = [(math.sin(T * i / 7) * G.uniform(.38, .52), math.cos(T * i / 7) * G.uniform(.38, .52)) for i in range(7)]; hull([V(x, .16 + G.uniform(-.04, .04), z) for x, z in p] + [V(x * .62, -.34 - G.uniform(0, .1), z * .62) for x, z in p[::2]], "earth", W * 1.15, MATTE, k=20, out=(0, 1, 0)); hull([V(x * 1.04, .15, z * 1.04) for x, z in p] + [V(x * .9, .25, z * .9) for x, z in p], "black", W * 1.05, MATTE, k=14); done(f"clod{v}", .2, .85)

# ================================================================== CONSTELLATION SEAL: a crane of night glass; the wings in two lengths, bent at the wrist
def feather(root, tip, w, thick=.05, col=W, droop=0.):
    """one long feather: a ridge along its quill, wide near the end, pointed; seen from above and below"""
    root, tip = V(root), V(tip); d = tip - root; s = unit(np.cross(d, V(0, 1, 0))) * w; m = root + d * .70 + V(0, droop, 0); up = V(0, thick, 0); x, y, ww, h = AT["feather"]; U = lambda u, v: (x + 16 + u * 15, y + 1 + v * 62)
    for k in (1, -1):
        rg, mg = root + up * k * .6, m + up * k
        for e in (1, -1):
            a = [root + s * .35 * e, m + s * e, mg, rg]; t = [U(.35 * e, 0), U(e, .7), U(0, .7), U(0, 0)]; b = [m + s * e, tip, tip, mg]; u = [U(e, .7), U(0, 1), U(0, 1), U(0, .7)]
            flip = (e * k) > 0
            quad(a[::-1] if flip else a, t[::-1] if flip else t, V(col) * (1.12 if e > 0 else .92)); quad(b[::-1] if flip else b, u[::-1] if flip else u, V(col) * (1.12 if e > 0 else .92))
C_ = [((0, .02, -1.05), .10, .10), ((0, .06, -.70), .30, .26), ((0, .02, -.20), .46, .42), ((0, .04, .35), .44, .42), ((0, .14, .82), .28, .30), ((0, .30, 1.10), .16, .18)]
loft([[V(c[0] + math.cos(T * (j + .5) / 8) * a, c[1] + math.sin(T * (j + .5) / 8) * b, c[2]) for j in range(8)] for c, a, b in C_], "glass", W * 1.15)
loft(path([((0, .28, 1.02), .17), ((0, .62, 1.42), .13), ((0, 1.10, 1.58), .11), ((0, 1.62, 1.52), .10), ((0, 2.06, 1.62), .11), ((0, 2.20, 1.80), .12)], 6), "glass", W * 1.25)
hull([(x, y, z) for x, y, z in ((-.13, 2.12, 1.70), (.13, 2.12, 1.70), (-.15, 2.34, 1.80), (.15, 2.34, 1.80), (0, 2.46, 1.84), (-.10, 2.14, 2.06), (.10, 2.14, 2.06), (0, 2.34, 2.10))], "glass", W * 1.5); spike((0, 2.21, 2.02), (0, 2.06, 2.92), .10, "horn", W * 1.1); [gem((s * .13, 2.29, 1.97), .05, .06, "white") for s in (1, -1)]
for i, (x, z, y) in enumerate(((0, -.72, .75), (-.10, -.80, .58), (.10, -.80, .58))): feather((x, 2.38, 1.84), (x * 2.6, 2.34 + y * .45, 1.86 + z * .8), .09, .03, W * 1.6)     # the crest
for i in range(5): u = i / 4 - .5; feather((u * .35, .02, -.86), (u * 1.5, -.05 + .1 * abs(u), -2.25 + abs(u) * .7), .24, .05, W * 1.1)
for s in (1, -1): loft(path([((s * .16, -.30, -.45), .07), ((s * .15, -.34, -1.25), .05), ((s * .14, -.22, -2.35), .035)], 4), "horn", W * .9, caps=(False, False)); spike((s * .14, -.22, -2.30), (s * .16, -.16, -2.85), .06, "horn", W * .9)
done("crane", .4, .75)
for s, n in ((1, "l"), (-1, "r")):                               # shoulder at 0, the wrist 2 blocks out; the hand starts at its own 0
    M = np.diag((s, 1., 1.)); loft([[V(s * x, y + math.cos(T * (j + .5) / 6) * r, z + math.sin(T * (j + .5) / 6) * r * 1.3) for j in range(6)][::s] for x, y, z, r in ((0, 0, .1, .20), (1.0, .10, .24, .16), (2.0, 0, .30, .13))], "glass", W * 1.3)
    for i in range(6): x = .12 + i * .36; feather((s * x, .02, .12 + .03 * i), (s * (x + .10 + .05 * i), -.04, -1.30 - .10 * i), .34, .06, W * (1.05 + .05 * (i % 2)))
    done(f"wing_{n}", .3, .8)
    loft([[V(s * x, y + math.cos(T * (j + .5) / 5) * r, z + math.sin(T * (j + .5) / 5) * r * 1.3) for j in range(5)][::s] for x, y, z, r in ((-.05, 0, .30, .14), (.65, .03, .26, .10), (1.25, 0, .10, .04))], "glass", W * 1.3)
    for i in range(7): g = math.radians(8 + 13.0 * i); feather((s * (.05 + .16 * i), .01, .16 - .01 * i), (s * (.05 + .16 * i + math.sin(g) * (1.75 + .10 * i)), 0, .16 - math.cos(g) * (1.85 + .07 * i)), .27, .055, W * (1.05 + .06 * (i % 2)))
    done(f"tip_{n}", .3, .8)

# ================================================================== SUN NOVA: the black heart and one of the eight plates of its crust (an eighth of a ball, x y z all above 0)
turned([(math.sin(math.pi * i / 6) * .84, -math.cos(math.pi * i / 6) * .84) for i in range(7)], 14, "void", W); done("heart", .2, 1)
def octant(r, sh):
    c = unit(V(1, 1, 1)); E_ = [V(1, 0, 0), V(0, 1, 0), V(0, 0, 1)]; N_ = 4; g = {}
    for i in range(N_ + 1):
        for j in range(N_ + 1 - i): k = N_ - i - j; p = unit((E_[0] * i + E_[1] * j + E_[2] * k) / N_); p = unit(c + (p - c) * sh); g[i, j] = p * r * (1 + (.0 if (i, j) in ((1, 1), (2, 1), (1, 2)) else -.02) + (R.rand() - .5) * .05)
    return g
o, n_ = octant(1.06, .80), octant(.88, .74); N_ = 4; tri = [((i, j), (i + 1, j), (i, j + 1)) for i in range(N_) for j in range(N_ - i)] + [((i + 1, j), (i + 1, j + 1), (i, j + 1)) for i in range(N_ - 1) for j in range(N_ - 1 - i)]
bm = bmesh.new(); vs = {k: bm.verts.new(tuple(p)) for k, p in o.items()}; [bm.faces.new([vs[a] for a in t]) for t in tri]; bmesh.ops.recalc_face_normals(bm, faces=bm.faces[:]); bm.faces.ensure_lookup_table()
if bm.faces[0].normal.dot(bm.faces[0].calc_center_median()) < 0: bmesh.ops.reverse_faces(bm, faces=bm.faces[:])
bmesh.ops.join_triangles(bm, faces=bm.faces[:], angle_face_threshold=.6, angle_shape_threshold=3, cmp_seam=False, cmp_sharp=False, cmp_uvs=False, cmp_vcols=False, cmp_materials=False)
for f in bm.faces:
    p = [V(*v.co) for v in f.verts]; uv = skin(p, unit(V(*f.normal)), "crust", 20)
    if len(p) == 3: p, uv = [*p, p[2]], [*uv, uv[2]]
    quad(p, uv, W * 1.15 * (1 + (R.rand() - .5) * .14), MATTE)
bm.free(); rim = [(N_ - i, i) for i in range(N_)] + [(0, N_ - i) for i in range(N_)] + [(i, 0) for i in range(N_)]
for a, b in zip(rim, rim[1:] + rim[:1]):
    f = [n_[a], n_[b], o[b], o[a]]; m = sum(f) / 4; c = V(1, 1, 1) / 1.8; nn = np.cross(f[2] - f[0], f[3] - f[1]); f = f if nn @ (m - c * (m @ c) / (c @ c)) > 0 else f[::-1]; face(f, "core", W * .95, GEM, 14)
f = [n_[0, 0], n_[4, 0], n_[0, 4]]; nn = np.cross(f[1] - f[0], f[2] - f[0]); f = f if nn @ V(1, 1, 1) < 0 else f[::-1]; face([*f, f[2]], "core", W * .8, GEM, 12); done("plate", .15, .9)

# ================================================================== DARK CORONA: one twelfth of the crown, stands on the circle of 8.5 blocks with its middle at 0 and its outside along +z
RR = 8.5; half = T / 24; cp = lambda r, a, y: V(math.sin(a) * r, y, math.cos(a) * r - RR)
for (r0, y0), (r1, y1), c, w_ in (((8.95, 0), (8.85, .28), "burnt", 1.), ((8.85, .28), (8.72, .30), "burnt", 1.2), ((8.72, .30), (8.70, 1.02), "bandb", 1.25), ((8.70, 1.02), (8.90, 1.06), "burnt", .8), ((8.90, 1.06), (8.84, 1.30), "burnt", 1.15), ((8.84, 1.30), (8.28, 1.30), "burnt", 1.3), ((8.28, 1.30), (8.22, 0), "burnt", .9)):
    for j in (-1, 0): a, b = half * j, half * (j + 1); p = [cp(r0, a, y0), cp(r0, b, y0), cp(r1, b, y1), cp(r1, a, y1)]; (pic(p, c, W * w_, METAL, (j + 1) / 2, 0, (j + 2) / 2, 1) if c == "bandb" else face(p, c, W * w_, METAL, 12))
def blade(rows, cell="burnt", col=W, dx=0.):
    """a prong: flat rhombus of (height, forward, half width, half depth), a ridge along its front and back"""
    L = [[V(dx + w, y, z), V(dx, y, z + d), V(dx - w, y, z), V(dx, y, z - d)] for y, z, w, d in rows]
    for a, b, y0, y1 in zip(L, L[1:], rows, rows[1:]):
        for j in range(4): k = (j + 1) % 4; face([a[k], a[j], b[j], b[k]][::-1], cell, V(col) * (1.2, 1.05, .8, .9)[j], METAL, 12)
blade([(1.25, 0, 1.15, .36), (2.0, .16, .72, .32), (3.1, .42, .58, .28), (4.2, .62, .74, .26), (4.9, .58, .52, .20), (6.3, .10, .01, .01)], col=W * 1.05)
for s in (1, -1): blade([(1.25, -.02, .42, .22), (2.1, .14, .30, .18), (3.1, .20, .01, .01)], col=W * .95, dx=s * 1.62)
gem((0, 4.35, .92), .30, .52); gem((0, 1.72, .46), .26, .30); done("prong", .6, .6)

# ================================================================== GALACTIC MENDING: the mended bowl
prof = [(.62, 0), (.66, .10), (.58, .20), (1.30, .42), (1.95, .86), (2.34, 1.48), (2.42, 1.72), (2.28, 1.72), (1.86, 1.00), (1.20, .56), (.0, .44)]; N_ = 16; wob = [1 + .03 * math.sin(3 * T * j / 16 + 1) for j in range(17)]
q = lambda i, j: V(math.cos(T * j / N_) * prof[i][0], prof[i][1] + (.07 * math.sin(T * 2 * j / N_ + .5) if i in (6, 7) else 0), -math.sin(T * j / N_) * prof[i][0])
for i in range(len(prof) - 1):
    for j in range(N_):
        gold = i in (5, 4, 6, 7) and j in (3, 4) and (i, j) != (4, 4); face([q(i, j), q(i, j + 1), q(i + 1, j + 1), q(i + 1, j)], "gold" if i == 6 or gold else "silver" if i < 2 else "glaze", W * (1.1 if i < 6 else .95) if not gold else W * 1.1, METAL, 13)
turned([(.0, 0), (.62, 0)], 8, "silver", W * .7)
def seam(pts, r=.05, inn=False):
    """a ridge of gold along points (row of the outline with fractions, place round) on the outside"""
    def on(i, j, off): i = 7 + (6 - i) * .9 if inn else i; k = int(min(i, 9.999)); f = i - k; a = T * j / N_; r0, y0 = (prof[k][0] + (prof[k + 1][0] - prof[k][0]) * f, prof[k][1] + (prof[k + 1][1] - prof[k][1]) * f); d = V(math.cos(a), 0, -math.sin(a)); n = unit(d * .75 + V(0, -.65, 0)) * (-1 if inn else 1); return d * r0 + V(0, y0, 0) + n * off
    P = [on(i, j, .015) for i, j in pts]; O_ = [on(i, j, .085) for i, j in pts]
    for a, b, c, d in zip(P, P[1:], O_, O_[1:]):
        w = unit(np.cross(b - a, c - a)) * r
        for s in (1, -1): f = [a + w * s, b + w * s, d, c]; f = f if s > 0 else f[::-1]; nn = np.cross(f[2] - f[0], f[3] - f[1]); f = f if nn @ (w * s + (c - a)) > 0 else f[::-1]; face(f, "seam", W * 1.15, METAL, 14)
SEAMS = ([(6, 3), (4, 3), (3.4, 3.7), (2.4, 3.2)], [(6, 5), (5, 5), (4, 4), (3.4, 3.7)], [(6, 9), (5.2, 9.7), (4.3, 9.1), (3.2, 10), (2.3, 9.6)], [(4.3, 9.1), (4.0, 7.6), (3.2, 6.6), (2.4, 7)], [(4.0, 7.6), (5.0, 6.9), (6, 7.3)], [(6, 13), (5.1, 12.2), (4.2, 13.2), (3.1, 12.6), (2.4, 13.4)], [(4.2, 13.2), (4.6, 14.8), (5.4, 15.4), (6, 15)], [(3.2, 10), (3.1, 11.4), (3.1, 12.6)], [(4.6, 14.8), (3.6, 16.2), (2.5, 16)])
for p in SEAMS: seam(p); seam(p, .05, True) if p[0][0] == 6 else None
done("bowl", .5, .6)

# ================================================================== CRACK OF STARS: three slabs of the lane.  Their top is night glass with gold in its cracks (it was grass). The hinge is at x 0, the broken edge at +x; they are 2.6 long along z
Z_ = [([(0, 1.28), (1.55, 1.30), (2.15, .86), (2.62, .30), (2.10, -.30), (2.42, -.84), (1.70, -1.28), (0, -1.28)]), ([(0, 1.28), (2.05, 1.28), (2.55, .72), (1.92, .22), (2.40, -.52), (2.02, -1.28), (0, -1.28)]), ([(0, 1.28), (1.72, 1.29), (2.36, .52), (2.70, -.10), (2.05, -.62), (2.20, -1.24), (0, -1.28)])]
for v, poly in enumerate(Z_): slab(poly, -.42, 0, "black", "stone", None, W * 1.6, MATTE, 13); p2 = [(x * .97 + .02 if x > 0 else .04, z * .96) for x, z in poly]; slab(p2, -.66, -.42, None, "black", "black", W * 1.25, METAL, 14); done(f"slab{v}", .3, .85)

# ------------------------------------------------------------------ into Blender: one object each with its unwrapping, the shade of joints and corners baked, the scene saved
bpy.ops.wm.read_factory_settings(use_empty=True); PNG = os.path.abspath(sys.argv[2])
mat = bpy.data.materials.new("kit"); mat.use_nodes = True; nt = mat.node_tree; bs = nt.nodes["Principled BSDF"]; vc = nt.nodes.new("ShaderNodeVertexColor"); vc.layer_name = "Col"; mx = nt.nodes.new("ShaderNodeMix"); mx.data_type = "RGBA"; mx.blend_type = "MULTIPLY"; mx.inputs[0].default_value = 1
im = nt.nodes.new("ShaderNodeTexImage"); im.image = bpy.data.images.load(PNG); im.interpolation = "Closest"; im.image.pack(); nt.links.new(im.outputs["Color"], mx.inputs[7]); nt.links.new(vc.outputs["Color"], mx.inputs[6]); nt.links.new(mx.outputs[2], bs.inputs["Base Color"])
golden = [unit(V(math.cos(i * 2.39996) * math.sqrt(1 - ((i + .5) / 48) ** 2), math.sin(i * 2.39996) * math.sqrt(1 - ((i + .5) / 48) ** 2), (i + .5) / 48)) for i in range(48)]; lines = []; X = 0
for name, (faces, far, low) in MODELS.items():
    tree = BVHTree.FromPolygons([Vector(p) for f in faces for p in f[0]], [[4 * i + k for k in range(4)] for i in range(len(faces))]); out = []
    for p, uv, c, prt, kind in faces:
        n = unit(np.cross(p[2] - p[0], p[3] - p[1])); mid = sum(p) / 4; shade = []
        for x, col in zip(p, c):
            if kind & 7 == GEM: shade.append(col); continue
            t = unit(np.cross(n, V(.31, .87, .39))); b = np.cross(n, t); a_ = x + (mid - x) * .12 + n * .012; hit = 0
            for g in golden: h = tree.ray_cast(Vector(a_), Vector(t * g[0] + b * g[1] + n * g[2]), far); hit += (1 - h[3] / far) if h[0] is not None else 0
            shade.append(col * mix(1, low, min(1, 1.6 * hit / len(golden))))
        out.append((p, uv, shade, prt, kind))
    me = bpy.data.meshes.new(name); me.from_pydata([(x[0], -x[2], x[1]) for f in out for x in f[0]], [], [[4 * i + k for k in range(4)] for i in range(len(out))]); uvl = me.uv_layers.new(name="UVMap"); cl = me.color_attributes.new("Col", "FLOAT_COLOR", "CORNER")
    for i, f in enumerate(out):
        for k in range(4): uvl.data[4 * i + k].uv = (f[1][k][0] / SW, 1 - f[1][k][1] / SH); cl.data[4 * i + k].color = (*f[2][k], 1)
    me.materials.append(mat); ob = bpy.data.objects.new(name, me); bpy.context.collection.objects.link(ob); ob.location.x = X; X += 5; print(name, len(out), "faces", flush=True)
    raw = b"".join(struct.pack(">12h8h", *(int(round(v * 2000)) for x in f[0] for v in x), *(int(round(v)) for x in f[1] for v in (x[0] * 4096 / SW, x[1] * 4096 / SH))) + bytes(int(round(255 * min(1, max(0, v)))) for x in f[2] for v in x) + bytes((f[3], f[4])) for f in out); s = base64.b64encode(gzip.compress(raw, 9, mtime=0)).decode()
    lines.append(f"    static final Props.Model {name.upper()} = Props.read({len(out)}, {max(f[3] for f in out) + 1},\n            " + "\n            + ".join(f'"{s[i:i + 230]}"' for i in range(0, len(s), 230)) + ");")
bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, "kit_hollowb.blend"))
open(sys.argv[1], "w", encoding="utf8").write("package com.newuniverse.nusmp.vfx.client.follower.magic;\n\n/** The solid things of the Sovereign of Hollow Stars' second set of attacks, modelled in Blender: docs/owner/art/follower_rework/hollow_star/kit/make_kit_hollowb.py writes this file. Drawn by {@link Props#thing}. */\nfinal class HollowBModels {\n    private HollowBModels() {}\n\n" + "\n".join(lines) + "\n}\n")
