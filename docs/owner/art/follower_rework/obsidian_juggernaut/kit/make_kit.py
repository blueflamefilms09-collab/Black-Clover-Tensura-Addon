"""Models the solid things of the Obsidian Juggernaut's attacks in Blender: the giant fist, the glass mountain in seven pieces, the splash that freezes, the furnace doors and their arch, shackle and chain link, spatter wall, black pillar, crust rafts, floes, the baked lava loaf, crystal, bubble shard, splinters. Unwraps them onto
magic_kit_juggernaut.png (one tile of the sheet = one facet of glass), bakes the soft shade of joints and corners into the corners' colours, saves kit.blend beside this file and writes JuggernautModels.java (drawn by Props.thing).
  <python with bpy> make_kit.py <JuggernautModels.java to write> <magic_kit_juggernaut.png>
Blocks, y up, the front looks along +z. The corners of a face: the lower edge first (0, 1), then the upper one (2, 3), so Props can cut it at any height. Helpers from granite_warden/kit/make_kit.py."""
import base64, gzip, math, os, struct, sys
import bpy, bmesh, numpy as np
from mathutils import Vector
from mathutils.bvhtree import BVHTree
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE); sys.dont_write_bytecode = True
from paint_kit import AT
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
    """the faces of a bmesh as quads; top = (cell, how level, how often): what grows on the faces that look up"""
    bmesh.ops.triangulate(bm, faces=bm.faces[:]); bmesh.ops.join_triangles(bm, faces=bm.faces[:], angle_face_threshold=.35, angle_shape_threshold=1.4, cmp_seam=False, cmp_sharp=False, cmp_uvs=False, cmp_vcols=False, cmp_materials=False)
    for f in bm.faces:
        p = [V(*v.co) for v in f.verts]; n = unit(V(*f.normal))
        if out is not None and n @ V(out) > .8: continue
        if cell == 'facet' and not (top and n[1] > top[1]): facet(p, V(col) * (1 + (R.rand() - .5) * 2 * tint), kind if kind else METAL); continue                      # a side nobody can see
        c, ax = cell, axis
        if top and n[1] > top[1] and R.rand() < top[2]: c, ax = top[0], None
        uv = skin(p, n, c, k, ax)
        if len(p) == 3: p, uv = [*p, p[2]], [*uv, uv[2]]
        quad(p, uv, V(col) * (1 + (R.rand() - .5) * 2 * tint), kind)
    bm.free()
def hull(pts, cell, *a, **q):
    bm = bmesh.new(); [bm.verts.new(tuple(p)) for p in pts]; r = bmesh.ops.convex_hull(bm, input=bm.verts[:]); bmesh.ops.delete(bm, geom=list({g for g in r["geom_interior"] + r["geom_unused"] if isinstance(g, bmesh.types.BMVert)}), context="VERTS")
    bmesh.ops.dissolve_limit(bm, angle_limit=.09, verts=bm.verts[:], edges=bm.edges[:]); bmesh.ops.recalc_face_normals(bm, faces=bm.faces[:]); mesh(bm, cell, *a, **q)
def both(pts, *a, **q): hull(pts, *a, **q); hull([(-x, y, z) for x, y, z in pts], *a, **q)
def loft(rings, cell, *a, caps=(True, True), **q):
    bm = bmesh.new(); r = [[bm.verts.new(tuple(p)) for p in g] for g in rings]; n = len(r[0])
    for x, y in zip(r, r[1:]): [bm.faces.new((x[i], x[(i + 1) % n], y[(i + 1) % n], y[i])) for i in range(n)]
    if caps[0]: bm.faces.new(r[0][::-1])
    if caps[1]: bm.faces.new(r[-1])
    bmesh.ops.recalc_face_normals(bm, faces=bm.faces[:]); mesh(bm, cell, *a, **q)
def path(rows, sides=8, rough=0., turn=.5, square=.0):
    """rings across a way: rows of (place, half width along x, half width across)"""
    P = [V(r[0]) for r in rows]; out = []
    for i, (c, rx, ry) in enumerate(rows):
        d = unit(P[min(i + 1, len(P) - 1)] - P[max(i - 1, 0)]); x = V(1, 0, 0) - d * d[0]; x = unit(x if np.linalg.norm(x) > .2 else V(0, 0, 1) - d * d[2]); y = np.cross(d, x); ring = []
        for j in range(sides): a = T * (j + turn) / sides; s = 1 + rough * (R.rand() - .5); u, v = math.cos(a), math.sin(a); g = 1 / max(abs(u), abs(v)); g = 1 + (min(g, 1.42) - 1) * square; ring.append(P[i] + (x * u * rx + y * v * ry) * s * g)
        out.append(ring)
    return out
def stone(x0, x1, y0, y1, z0, z1, cell, c=.06, **q): hull([(x, y, z) for X, Y, Z in ((c, c, 0), (c, 0, c), (0, c, c)) for x in (x0 + X, x1 - X) for y in (y0 + Y, y1 - Y) for z in (z0 + Z, z1 - Z)], cell, **q)
def lump(c, r, cell, n=14, **q): u = [V(math.cos(i * 2.39996) * math.sqrt(1 - h * h), h, math.sin(i * 2.39996) * math.sqrt(1 - h * h)) for i in range(n) for h in [1 - 2 * (i + .5) / n]]; hull([V(c) + v * V(r) * R.uniform(.86, 1.12) for v in u], cell, **q)
def facet(p, col=W, kind=METAL):
    """one tile of the sheet over the whole face: four corners or three, long faces a tall tile"""
    if len(p) == 4 and min(np.linalg.norm(p[i] - p[(i + 1) % 4]) for i in range(4)) < 1e-4: k = min(range(4), key=lambda i: np.linalg.norm(p[i] - p[(i + 1) % 4])); p = [p[i] for i in range(4) if i != k]
    g = R.randint(4); n = len(p); L = [np.linalg.norm(p[(i + 1) % n] - p[i]) for i in range(n)]
    if n == 3: s = int(np.argmin([l + .35 * (p[i][1] + p[(i + 1) % 3][1]) * (max(L) < 2.5 * min(L)) for i, l in enumerate(L)])); p = [p[(s + i) % 3] for i in range(3)]; base, high = L[s], np.linalg.norm((p[0] + p[1]) / 2 - p[2]); x, y, a, b = AT[("T" if high > 1.6 * base else "F") + str(4 + g)]; quad([p[0], p[1], p[2], p[2]], [(x + .4, y + b - .4), (x + a - .4, y + b - .4), (x + a / 2, y + .6), (x + a / 2, y + .6)], col, kind); return
    s = min((0, 1), key=lambda i: L[i] + L[i + 2]) if max(L) > 1.35 * min(L) else min(range(4), key=lambda i: p[i][1] + p[(i + 1) % 4][1])
    if p[s][1] + p[(s + 1) % 4][1] > p[(s + 2) % 4][1] + p[(s + 3) % 4][1]: s = (s + 2) % 4
    p = [p[(s + i) % 4] for i in range(4)]; w = (np.linalg.norm(p[1] - p[0]) + np.linalg.norm(p[3] - p[2])) / 2; h = (np.linalg.norm(p[2] - p[1]) + np.linalg.norm(p[3] - p[0])) / 2; x, y, a, b = AT[("T" if h > 1.45 * w else "F") + str(g)]; quad(p, [(x + .4, y + b - .4), (x + a - .4, y + b - .4), (x + a - .4, y + .4), (x + .4, y + .4)], col, kind)
def lower():
    for i, (p, uv, c, a, k) in enumerate(Q): s = max(range(4), key=lambda s: p[(s + 2) % 4][1] + p[(s + 3) % 4][1] - p[s][1] - p[(s + 1) % 4][1]); o = [(s + j) % 4 for j in range(4)]; Q[i] = ([p[j] for j in o], [uv[j] for j in o], [c[j] for j in o], a, k)
def done(name, far, low): global part; lower(); MODELS[name] = (list(Q), far, low); Q.clear(); part = 0

VIO, ASH = V(1.15, 1.05, 1.18), V(.8, .78, .82)
def tube(rows, cell, *a, sides=5, rough=.0, **q): loft(path(rows, sides, rough), cell, *a, **q)
def link(c, u, w, a, b, r, cell="gold", col=W, gap=0, seg=6):
    """a chain link round c: long half a along u, short half b along w; gap > 0 = torn open"""
    c, u, w = V(c), unit(V(u)), unit(V(w)); n = np.cross(u, w); P = [T * (j + .5) / seg for j in range(seg + (0 if gap else 1))]; ring = []
    for g in P: d = unit(u * math.cos(g) * b + w * math.sin(g) * a); m = c + u * math.cos(g) * a + w * math.sin(g) * b; ring.append([m + (d * x + n * y) * r for x, y in ((1, 1), (-1, 1), (-1, -1), (1, -1))])
    loft(ring, cell, col, METAL, caps=(bool(gap), bool(gap)), k=20)
# ================================================================== the fist as big as a house, falling knuckles first: knuckles at y 0, 6.9 high, 5 wide; the fingers are folded on the -z side
hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((2.15, .95, .9), (2.35, 1.5, -.4), (2.3, 2.2, 1.25), (1.95, 3.6, 1.2), (1.9, 3.7, -.75), (2.25, 2.3, -.9), (1.5, 4.5, .95), (1.5, 4.5, -.6))], "facet", W * 1.0)
for i in range(4):
    x, dy, w = -1.74 + 1.16 * i, (.18, 0, .04, .22)[i], .52
    hull([(x + a, y + dy, z) for a, y, z in ((-w, .1, -1.25), (w, .1, -1.25), (-w, .0, .3), (w, .0, .3), (-w * .9, .35, 1.25), (w * .9, .35, 1.25), (-w * .8, 1.05, 1.75), (w * .8, 1.05, 1.75), (-w, 1.5, 1.3), (w, 1.5, 1.3), (-w, 1.35, -1.2), (w, 1.35, -1.2))], "facet", VIO * (1.1, 1, 1.05, .95)[i])      # knuckle to first joint
    hull([(x + a, y + dy, z) for a, y, z in ((-w * .96, .25, -1.95), (w * .96, .25, -1.95), (-w * .96, .1, -1.3), (w * .96, .1, -1.3), (-w * .9, 1.75, -2.2), (w * .9, 1.75, -2.2), (-w * .85, 2.15, -1.8), (w * .85, 2.15, -1.8), (-w * .9, 2.1, -1.0), (w * .9, 2.1, -1.0))], "facet", W * (1, 1.1, .96, 1.06)[i])      # folded up
    hull([(x + a, y + dy, z) for a, y, z in ((-.4, 1.95, -1.9), (.4, 1.95, -1.9), (-.4, 2.65, -1.7), (.4, 2.65, -1.7), (-.36, 2.75, -1.05), (.36, 2.75, -1.05), (-.4, 2.0, -.9), (.4, 2.0, -.9))], "facet", W * .9)
for x in (-1.16, 0, 1.16): hull([(x + a, y, z) for a in (-.12, .12) for y, z in ((.28, -1.75), (.2, 1.0), (1.2, 1.55), (2.1, -1.95), (2.3, -1.0), (1.9, 1.1))], "lava", W * 1.05, GEM)       # fire between the fingers
hull([(x, y, z) for x, y, z in ((2.2, 1.4, .4), (2.2, 2.9, .5), (2.75, 1.6, -.3), (2.7, 2.7, -.2), (2.75, 1.45, -1.4), (2.6, 2.5, -1.6), (2.0, 2.6, -1.5), (2.0, 1.4, -1.6))], "facet", VIO)                                                    # the thumb lies across
hull([(x, y, z) for x, y, z in ((2.7, 1.35, -1.5), (2.6, 2.35, -1.6), (2.4, 1.3, -2.5), (2.3, 2.2, -2.6), (.75, 1.0, -2.75), (.7, 1.75, -2.85), (.35, 1.3, -2.45), (.8, 1.05, -2.1), (.8, 1.8, -2.1))], "facet", VIO * 1.08)
loft(path([((0, 4.1, .15), 1.42, 1.02), ((0, 4.9, .1), 1.22, 1.02), ((0, 6.6, .1), 1.42, 1.2), ((0, 6.95, .1), 1.25, 1.05)], 8), "facet", W * .95)
g = [[V(math.cos(T * j / 10) * a, y, .1 + math.sin(T * j / 10) * b) for j in range(10)] for a, b, y in ((1.42, 1.24, 4.85), (1.66, 1.46, 4.92), (1.72, 1.52, 5.7), (1.48, 1.32, 5.8))]
for a, b in zip(g, g[1:]):
    for j in range(10):
        k = (j + 1) % 10; f = [a[j], a[k], b[k], b[j]]; n = np.cross(f[1] - f[0], f[3] - f[0]); mid = sum(f) / 4; f = f if n @ (mid - V(0, 5.3, .1)) > 0 else [f[i] for i in (1, 0, 3, 2)]; x0, y0, *_ = AT["band"]; u = lambda q: x0 + 1 + 11 * (q % 10); q0, q1 = (j, j + 1) if f[0] is a[j] else (j + 1, j)
        if a is g[1]: quad(f, [(x0 + 7 + 10.4 * q0, y0 + 23), (x0 + 7 + 10.4 * q1, y0 + 23), (x0 + 7 + 10.4 * q1, y0 + 1), (x0 + 7 + 10.4 * q0, y0 + 1)] if max(q0, q1) < 10 else [(x0 + 7 + 10.4 * (q0 - 1), y0 + 23), (x0 + 7 + 10.4 * (q1 - 1), y0 + 23), (x0 + 7 + 10.4 * (q1 - 1), y0 + 1), (x0 + 7 + 10.4 * (q0 - 1), y0 + 1)], W * 1.05, METAL)
        else: quad(f, skin(f, V(0, 1, 0), "gold"), W, METAL)
for s in (1, -1): link((s * 2.0, 5.25, .1), (1, 0, 0), (0, 0, 1), .5, .36, .12); link((s * 2.35, 4.6, .1), (s * .25, -1, 0), (1, 0, 0), .52, .3, .11, gap=0 if s < 0 else 1); s < 0 and link((-2.62, 3.85, .1), (-.1, -1, .2), (0, .2, 1), .5, .3, .11, gap=1)
P0 = [(-.9, 3.9, 1.32), (-.3, 3.2, 1.45), (-.75, 2.5, 1.42), (.1, 2.0, 1.45), (.9, 2.9, 1.38)]
for a, b in zip(P0, P0[1:]): a, b = V(a), V(b); d = unit(np.cross(b - a, V(0, 0, 1))) * .13; f = [a - d, a + d, b + d, b - d]; f = f if np.cross(f[1] - f[0], f[3] - f[0])[2] > 0 else [f[i] for i in (1, 0, 3, 2)]; quad([q + V(0, 0, .06) for q in f], fit("lava", [(0, 0), (4, 0), (4, 12), (0, 12)], (R.rand(), R.rand())), W * 1.05, GEM)
done("fist", 1.2, .55)
# ================================================================== the mountain, 9.6 high: a crooked horn, five crags that lean on it, and round its foot the splash that froze while it leapt out
def crag(foot, top, r, ridge=.0, n=7, cell="facet", cut=(.33, .66), col=W, wild=.16):
    foot, top = V(foot), V(top); G = np.random.RandomState(int(abs(foot[0] * 31 + foot[2] * 17 + top[1] * 7) * 10) % 9999); rings = []
    for f, s in ((0, 1), (cut[0], .66), (cut[1], .36), (.93, .11)):
        c = foot + (top - foot) * f; rings.append([c + V(math.cos(T * j / n + G.rand() * .25) * r * s * (1 + wild * (G.rand() - .5) * 2), (G.rand() - .5) * .5 * (f > 0) * r * .4, math.sin(T * j / n + G.rand() * .25) * r * s * (1 + wild * (G.rand() - .5) * 2)) for j in range(n)])
    rings.append([top + V(math.cos(T * j / n), 0, math.sin(T * j / n)) * .03 for j in range(n)]); loft(rings, cell, col, caps=(False, False))
crag((0, 0, 0), (.45, 9.6, .1), 3.1, n=8, col=VIO); done("mount0", 2, .6)
for i, (a, d, h, r, lean) in enumerate(((.35, 2.1, 6.4, 2.0, .9), (1.55, 2.3, 4.7, 1.9, .9), (2.85, 2.2, 7.1, 2.05, 1.0), (4.15, 2.4, 4.2, 1.9, .9), (5.35, 2.2, 5.5, 1.95, .95))):
    c, s = math.cos(a), math.sin(a); crag((c * d, 0, s * d), (c * d * (1 - .52 * lean), h, s * d * (1 - .52 * lean)), r, n=7, col=W * (1.05, .95, 1.1, .92, 1.02)[i])
    for k in (-1, 0, 1):                                                          # tongues of the splash: thin at the root, broad, bent over outwards, a drop at the end
        b = a + k * .40 + .1; c, s = math.cos(b), math.sin(b); r0 = d + r * .62; o = V(c, 0, s); q = V(-s, 0, c); H = (1.5 if k else 2.3) * (1 + .3 * R.rand()); w = .46 if k else .6
        ring = lambda e, y, w, t: [o * (e - t) + q * w * .6 + V(0, y, 0), o * (e + t * .4) + q * w + V(0, y - .05, 0), o * (e + t) + V(0, y - .08, 0), o * (e + t * .4) - q * w + V(0, y - .05, 0), o * (e - t) - q * w * .6 + V(0, y, 0)]
        loft([ring(r0, -.1, w * 1.1, .4), ring(r0 + .35, H * .5, w, .26), ring(r0 + .85, H * .9, w * .62, .17), ring(r0 + 1.35, H * 1.0, w * .16, .09)], "facet", VIO * 1.12)
    done(f"mount{i + 1}", 2, .6)
crag((.36, 7.6, .08), (.46, 9.75, .1), .92, n=7, cell="lava", col=W * 1.05, wild=.1, cut=(.3, .6)); Q[:] = [(p, u, c, a, GEM) for p, u, c, a, k in Q]; done("summit", .1, 1)
# ================================================================== the splash of the Kilnfist: it lies along +y (that is forward), 6 long, spread along x, its back at +z
for i, (a, l, w, bend) in enumerate(((-.62, 4.3, .26, -.5), (-.40, 5.5, .30, .35), (-.17, 4.9, .33, -.25), (.03, 6.1, .36, .30), (.24, 5.0, .32, -.35), (.45, 5.7, .29, .4), (.66, 4.1, .25, .1))):
    p = lambda f: V(math.sin(a) * l * f * (1 + .10 * f) + .22 * math.sin(f * 5 + i), .15 + math.cos(a) * l * f, .10 + bend * math.sin(f * 2.4) - .1 * f)
    tube([(p(f), w * k, w * k * .72) for f, k in ((0, 1.0), (.22, 1.15), (.45, .8), (.66, .48), (.80, .36), (.90, .85), (.97, .62), (1.0, .08))], "facet", (VIO, W)[i % 2] * 1.05, sides=5)
    if i < 6:                                                                     # the web between two fingers, torn along its edge
        A = [(-.62, 4.3, -.5), (-.40, 5.5, .35), (-.17, 4.9, -.25), (.03, 6.1, .30), (.24, 5.0, -.35), (.45, 5.7, .4), (.66, 4.1, .1)]; a2, l2, b2 = A[i + 1]; q = lambda f: V(math.sin(a2) * l2 * f * (1 + .10 * f) + .22 * math.sin(f * 5 + i + 1), .15 + math.cos(a2) * l2 * f, .10 + b2 * math.sin(f * 2.4) - .1 * f)
        hull([v + V(0, 0, z) for z in (-.07, .07) for v in (p(.0), q(.0), p(.50), q(.44), (p(.36) + q(.36)) / 2 + V(0, .1, .16))], "facet", W * 1.2)
for x, y, z, s in ((-1.9, 5.6, .5, .16), (.9, 6.5, .3, .15), (2.6, 5.4, .6, .14), (-.5, 6.0, -.3, .13)): lump((x, y, z), (s, s * 1.5, s), "facet", 8, col=VIO)
done("splash", .8, .7)
# ================================================================== the furnace door: hinge at x 0, 1.25 wide, 2.7 high, its outside at +z, inside a burning grate; and the arch it hangs in
D0 = [(0, 0), (1.24, 0), (1.24, 2.62), (.85, 2.52), (.42, 2.28), (0, 1.92)]; x0, y0, a0, b0 = AT["door"]
hull([(x * .99 + .005, y, z) for x, y in D0 for z in (.02, .20)] + [(.25, .3, .30), (1.0, .3, .30), (1.0, 2.0, .30), (.25, 1.6, .30)], "facet", VIO, out=(0, 0, -1))
for f in ([0, 1, 2, 3], [0, 3, 4, 5]): f = f[::-1]; quad([V(D0[j][0], D0[j][1], .02) for j in f], [(x0 + D0[j][0] / 1.25 * a0, y0 + b0 - D0[j][1] / 2.62 * b0) for j in f], W * 1.1, GEM)
for y in (.42, 1.45): stone(-.10, .95, y, y + .24, .24, .38, "gold", .04, kind=METAL); [lump((x, y + .12, .40), (.06, .06, .05), "gold", 6, col=W * 1.3, kind=METAL) for x in (.2, .75)]; tube([((-.04, y - .1, .16), .13, .13), ((-.04, y + .34, .16), .13, .13)], "gold", W, METAL, sides=6)
link((1.02, 1.12, .47), (0, 1, .1), (1, 0, 0), .26, .19, .06, seg=6); done("door", .5, .6)
for s in (1, -1):
    for i in range(4): y = .62 * i; stone(s * 1.55 - .32, s * 1.55 + .32, y, y + .60, -.42, .22, "facet", .06, col=W * (.92, 1.1, 1, 1.08)[i]); 
for i in range(5): a = math.pi * (.5 + i) / 5; c, s = math.cos(a), math.sin(a); hull([V(math.cos(b) * r, 2.30 + math.sin(b) * r * .80, z) for b in (a - .30, a + .30) for r in (1.24, 1.90 + .14 * (i == 2)) for z in (-.42, .22 + .08 * (i == 2))], "facet", (W, VIO)[i % 2] * 1.05)
for s in (1, -1): quad([V(s * 1.235, 0, .22), V(s * 1.235, 0, -.42), V(s * 1.235, 2.4, -.42), V(s * 1.235, 2.4, .22)][::-s], fit("brick", [(0, 0), (10, 0), (10, 38), (0, 38)][::-s], (0, 0)), W * 1.1, GEM)
done("arch", .6, .6)
# ================================================================== a gold shackle, one half: hinge at x 0 z 0, it opens round y; bent as a half ring to the far lock (z 1.9), teeth inside; the link of a chain
n = 6; g = lambda r, y: [V(math.sin(math.pi * j / n) * r, y, .95 - math.cos(math.pi * j / n) * r) for j in range(n + 1)]; o0, o1, i0, i1 = g(.98, -.30), g(.98, .30), g(.80, -.27), g(.80, .27); x0, y0, *_ = AT["band"]
for j in range(n):
    u0, u1 = x0 + 7 + 14 * j, x0 + 21 + 14 * j; quad([o0[j], o0[j + 1], o1[j + 1], o1[j]][::-1], [(u0, y0 + 23), (u1, y0 + 23), (u1, y0 + 1), (u0, y0 + 1)][::-1], W * 1.08, METAL); f = [i0[j], i0[j + 1], i1[j + 1], i1[j]]; quad(f, fit("iron", [(0, 0), (8, 0), (8, 14), (0, 14)], (R.rand(), 0)), W * 1.05, GEM)
    f = [i1[j], i1[j + 1], o1[j + 1], o1[j]]; quad(f, skin(f, V(0, 1, 0), "gold"), W * 1.25, METAL); f = [i0[j], i0[j + 1], o0[j + 1], o0[j]][::-1]; quad(f, skin(f, V(0, 1, 0), "gold"), W * .7, METAL)
for j in range(1, 6): a = math.pi * j / n; c = V(math.sin(a) * .80, 0, .95 - math.cos(a) * .80); d = V(-math.sin(a), 0, math.cos(a)); t = V(math.cos(a), 0, math.sin(a)); loft([[c + t * .13 * u + V(0, .16 * v, 0) for u, v in ((1, 0), (0, 1), (-1, 0), (0, -1))], [c + d * .30 + t * .01 * u + V(0, .01 * v, 0) for u, v in ((1, 0), (0, 1), (-1, 0), (0, -1))]], "gold", W * 1.3, METAL, caps=(False, False), k=20)
tube([((0, -.38, 0), .17, .17), ((0, .38, 0), .17, .17)], "gold", W * .95, METAL, sides=6); stone(-.02, .20, -.22, .22, 1.70, 1.98, "gold", .03, col=W * 1.15, kind=METAL); done("jaw", .4, .65)
link((0, 0, 0), (0, 0, 1), (1, 0, 0), .34, .21, .075, seg=8); done("link", .15, .8)
# ================================================================== spatter that built up along the crack: 2.6 long (z), 1.3 high, it leans out along +x and has frozen in tongues
for v in range(2):
    zs = np.linspace(-1.3, 1.3, 5); hs = [(.35, .95, .60, 1.25, .30), (.30, .65, 1.35, .80, .40)][v]
    loft([[V(-.38, -.05, z), V(.42, -.05, z), V(.40 + .30 * h, h * .55, z), V(.30 + .42 * h, h, z + .08), V(-.02 + .1 * h, h * .72, z)] for z, h in zip(zs, hs)], "facet", (VIO, W)[v])
    for z, h in list(zip(zs, hs))[1:4]: tube([((.18 + .3 * h, h * .82, z), .20, .16), ((.62 + .4 * h, h * 1.10, z + .06), .12, .10), ((.95 + .45 * h, h * 1.02, z + .1), .13, .12), ((1.12 + .45 * h, h * .92, z + .1), .02, .02)], "facet", VIO * 1.1, sides=4)
    done(f"spatter{v}", .5, .6)
# ================================================================== the black pillar: six-sided basalt glass, drums with fire in the joints, broken off askew on top, 9 high
y = -.2; G = np.random.RandomState(3)
hexa = lambda r, y, t=0., c=(0, 0), sl=(0, 0): [V(c[0] + math.cos(T * j / 6 + t) * r, y + sl[0] * math.cos(T * j / 6 + t) + sl[1] * math.sin(T * j / 6 + t), c[1] + math.sin(T * j / 6 + t) * r) for j in range(6)]
for i, h in enumerate((2.2, 1.9, 1.75, 1.6, 1.35)):
    c = ((G.rand() - .5) * .12, (G.rand() - .5) * .12); t = (G.rand() - .5) * .10; r = .92 - .035 * i; top = i == 4; A, B = hexa(r, y, t, c), hexa(r * (.99 if not top else .96), y + h, t, c, (.32, -.24) if top else (0, 0)); x0, y0, a0, b0 = AT["basalt"]
    for j in range(6):
        k = (j + 1) % 6; f = [A[k], A[j], B[j], B[k]]; u = 0 if (i + j) % 2 else 0; quad(f, [(x0 + .3, y0 + min(b0, h * 26) - .4), (x0 + a0 - .3, y0 + min(b0, h * 26) - .4), (x0 + a0 - .3, y0 + .4), (x0 + .3, y0 + .4)], W * ((1.15, .92, 1.05, .86, 1.0, 1.22)[j]), METAL)
    if top:
        m = sum(B) / 6 + V(.1, -.25, -.05)
        for j in range(6): facet([B[(j + 1) % 6], B[j], m], VIO * 1.25)
        for j in (0, 1, 5): hull([B[j], (B[j] * 2 + m) / 3, (B[j] + B[(j + 1) % 6]) / 2, B[j] * .97 + V(0, .55 + .3 * G.rand(), 0) + m * .03, B[j] - V(0, .15, 0)], "facet", VIO * 1.2)      # splinters left standing at the rim
    else:
        C_, D_ = hexa(r * .88, y + h - .02, t, c), hexa(r * .88, y + h + .15, t, c); x1, y1, a1, b1 = AT["joint"]
        for j in range(6): k = (j + 1) % 6; quad([C_[k], C_[j], D_[j], D_[k]], [(x1 + 1, y1 + 15), (x1 + 25, y1 + 15), (x1 + 25, y1 + 1), (x1 + 1, y1 + 1)], W * 1.1, GEM); quad([B[(j + 1) % 6], B[j], C_[j], C_[k]], skin([B[k], B[j], C_[j], C_[k]], V(0, 1, 0), "coal"), VIO, METAL)
        y += h + .13
for i in range(6): a = T * (i + .5) / 6 + .2; crag((math.cos(a) * 1.0, -.1, math.sin(a) * 1.0), (math.cos(a) * 1.45, .55 + .35 * (i % 3), math.sin(a) * 1.45), .34, n=4, col=VIO)
done("pillar", .8, .6)
# ================================================================== plates: crust that floats on lava (rafts), floes of black glass with burning broken edges
def plate(pts, th, top, side, skew=0., col=W, kt=METAL, ks=GEM, bevel=.90):
    up = [V(x * bevel, 0, z * bevel) for x, z in pts]; mid = [V(x, -.25 * th, z) for x, z in pts]; lo = [V(x * (1 - skew), -th, z * (1 - skew)) for x, z in pts]; n = len(pts); c = sum(up) / n
    if top == "facet": [facet([up[(j + 1) % n], up[j], c + V(0, .02, 0)], col * (.85 + .3 * R.rand())) for j in range(n)]
    else: f = [up[j] for j in range(n)][::-1]; [quad([f[0], f[j], f[min(j + 1, n - 1)], f[min(j + 2, n - 1)]], skin([f[0], f[j], f[min(j + 1, n - 1)], f[min(j + 2, n - 1)]], V(0, 1, 0), top, 14), col, kt) for j in range(1, n - 1, 2)]
    for j in range(n):
        k = (j + 1) % n; f = [mid[k], mid[j], up[j], up[k]]; quad(f, skin(f, unit(np.cross(f[1] - f[0], f[2] - f[1])), "white" if top == "facet" else top), V(.60, .50, .62) if top == "facet" else col * 1.35, METAL)      # the bright rim
        f = [lo[k], lo[j], mid[j], mid[k]]; quad(f, skin(f, unit(np.cross(f[1] - f[0], f[2] - f[1])), side), col, ks)
    if top == "facet": f = lo; [quad([f[0], f[j], f[min(j + 1, n - 1)], f[min(j + 2, n - 1)]], skin([f[0], f[j], f[min(j + 1, n - 1)], f[min(j + 2, n - 1)]], V(0, -1, 0), "ember", 12), W, GEM) for j in range(1, n - 1, 2)]
rag = lambda n, r, seed, sx=1., sz=1.: (lambda G: [(math.cos(T * (j + .5 * G.rand()) / n) * r * sx * G.uniform(.78, 1.15), math.sin(T * (j + .5 * G.rand()) / n) * r * sz * G.uniform(.78, 1.15)) for j in range(n)])(np.random.RandomState(seed))
for v, (n, s) in enumerate(((7, 4), (6, 9), (8, 15))): plate(rag(n, .62, s, 1.15, .9), .13, "crust", "joint"); done(f"raft{v}", .1, 1)
for v, (n, s) in enumerate(((5, 5), (6, 12), (5, 21), (7, 30))): plate(rag(n, 1.12, s, 1.1, 1.0), .36, "facet", "lava", .12, VIO * 1.05); done(f"floe{v}", .1, 1)
# ================================================================== the baked bomb: a quarter of a round loaf (x > 0, z > 0), radius 1, crust outside, glowing crumb inside
for y0_, y1_ in ((0, 1),):
    A = [0, .26, .62, .95, 1.27, 1.57]; ring = lambda p, r=1.: [V(math.cos(math.pi / 2 * j / 4) * math.sin(p) * r, -.78 * math.cos(p) * r if math.cos(p) > 0 else -.95 * math.cos(p) * r, math.sin(math.pi / 2 * j / 4) * math.sin(p) * r) for j in range(5)]
    P_ = [.0, .55, 1.0, 1.45, 1.9, 2.35, 2.75, math.pi]; B = [ring(p, 1 + .05 * (i % 2)) for i, p in enumerate(P_)]; x0, y0, a0, b0 = AT["loaf"]
    for i in range(7):
        for j in range(4): f = [B[i][j + 1], B[i][j], B[i + 1][j], B[i + 1][j + 1]]; u = lambda q: x0 + 1 + 15.4 * q; v = lambda q: y0 + 47 - 46 * q / 7; quad(f, [(u(j + 1), v(i)), (u(j), v(i)), (u(j), v(i + 1)), (u(j + 1), v(i + 1))], W * (1.0 + .10 * i / 7 + .1 * (R.rand() - .5)))
    for s in (0, 4):
        pts = [b[s] for b in B[1:-1]]
        for i in range(5):
            f = [V(0, pts[i][1], 0), pts[i], pts[i + 1], V(0, pts[i + 1][1], 0)]; f = f if (s == 0) == (np.cross(f[1] - f[0], f[2] - f[1])[2] < 0) else [f[k] for k in (1, 0, 3, 2)]; quad(f, skin(f, V(0, 0, 1) if s == 0 else V(1, 0, 0), "lava", 18), W * 1.08, GEM)
done("loaf", .2, .9)
# ================================================================== a crystal from the back: dark red root, black glass, 1.5 long
r = lambda f, w: [V(math.cos(T * j / 5) * w * (1 + .2 * (j % 2)), f, math.sin(T * j / 5) * w * (1 + .2 * (j % 2))) for j in range(5)]
loft([r(0, .13), r(.45, .24)], "root", W * 1.2, GEM, caps=(True, False), k=30); loft([r(.45, .24), r(1.05, .20), [V(.02, 1.55, .02) + V(math.cos(T * j / 5), 0, math.sin(T * j / 5)) * .015 for j in range(5)]], "facet", VIO * 1.1, caps=(False, False)); done("crystal", .1, 1)
# ================================================================== a shard of the bubble (bent, thin), and splinters with a shell-shaped break
S_ = [[(lambda a, b: V(math.sin(a) * math.cos(b), math.cos(a) * math.cos(b) - 1, math.sin(b)))(.62 * (i / 2 - .5) * (1 + .25 * ((i + j) % 2)), .62 * (j / 2 - .5) * (1.2 - .3 * (i % 2))) for j in range(3)] for i in range(3)]
for d, k in ((0, 1), (-.045, -1)):
    for i in range(2):
        for j in range(2): f = [S_[i][j], S_[i][j + 1], S_[i + 1][j + 1], S_[i + 1][j]][::k]; f = [x * (1 + d) for x in f]; quad(f, skin(f, V(0, 1, 0), "smoke", 40), W * (1.1 if k > 0 else .8), METAL)
done("shell", .1, 1)
for v in range(3): G = np.random.RandomState(50 + v); hull([(x * G.uniform(.8, 1.2), y, z * G.uniform(.8, 1.2)) for x, y, z in ((-.24, -.55, 0), (.20, -.62, .05), (0, -.4, .16), (0, -.4, -.12), (.32, .05, .02), (-.30, .1, .04), (.04, .1, .19), (.05, .75 + .3 * v, .03))], "facet", VIO * 1.15); done(f"chip{v}", .1, 1)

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
            if kind & 7 == GLOW: shade.append(col); continue
            t = unit(np.cross(n, V(.31, .87, .39))); b = np.cross(n, t); a_ = x + (mid - x) * .12 + n * .012; hit = 0
            for g in golden: h = tree.ray_cast(Vector(a_), Vector(t * g[0] + b * g[1] + n * g[2]), far); hit += (1 - h[3] / far) if h[0] is not None else 0
            shade.append(col * mix(1, low, min(1, 1.6 * hit / len(golden))))
        out.append((p, uv, shade, prt, kind))
    me = bpy.data.meshes.new(name); me.from_pydata([(x[0], -x[2], x[1]) for f in out for x in f[0]], [], [[4 * i + k for k in range(4)] for i in range(len(out))]); uvl = me.uv_layers.new(name="UVMap"); cl = me.color_attributes.new("Col", "FLOAT_COLOR", "CORNER")
    for i, f in enumerate(out):
        for k in range(4): uvl.data[4 * i + k].uv = (f[1][k][0] / SW, 1 - f[1][k][1] / SH); cl.data[4 * i + k].color = (*f[2][k], 1)
    me.materials.append(mat); ob = bpy.data.objects.new(name, me); bpy.context.collection.objects.link(ob); ob.location.x = X; X += 4; print(name, len(out), "faces", flush=True)
    raw = b"".join(struct.pack(">12h8h", *(int(round(v * 2000)) for x in f[0] for v in x), *(int(round(v)) for x in f[1] for v in (x[0] * 4096 / SW, x[1] * 4096 / SH))) + bytes(int(round(255 * min(1, max(0, v)))) for x in f[2] for v in x) + bytes((f[3], f[4])) for f in out); s = base64.b64encode(gzip.compress(raw, 9, mtime=0)).decode()
    lines.append(f"    static final Props.Model {name.upper()} = Props.read({len(out)}, {max(f[3] for f in out) + 1},\n            " + "\n            + ".join(f'"{s[i:i + 230]}"' for i in range(0, len(s), 230)) + ");")
bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, "kit.blend"))
open(sys.argv[1], "w", encoding="utf8").write("package com.newuniverse.nusmp.vfx.client.follower.magic;\n\n/** The Obsidian Juggernaut's solid things, modelled in Blender: docs/owner/art/follower_rework/obsidian_juggernaut/kit/make_kit.py writes this file. Drawn by {@link Props#thing}. */\nfinal class JuggernautModels {\n    private JuggernautModels() {}\n\n" + "\n".join(lines) + "\n}\n")
