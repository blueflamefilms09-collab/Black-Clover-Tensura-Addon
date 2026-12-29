"""Models the solid things of the Obsidian Juggernaut's attacks in Blender: the giant fist, the glass mountain in seven pieces, the splash that freezes, the giant with the oven in its breast and its two doors, shackle and chain link, spatter wall, black pillar, crust rafts and river banks, floes, the baked lava loaf, crystal, the foot, neck and shards of the bubble, the hot skin of the fist, splinters. Unwraps them onto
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
    n_ = np.cross(p[1] - p[0], p[2] - p[0]) + (np.cross(p[2] - p[0], p[3] - p[0]) if len(p) == 4 else 0); n_ = unit(n_); col = V(col) * (.60 + .52 * max(0, n_ @ SUN) + .10 * R.rand())
    g = R.randint(4); n = len(p); L = [np.linalg.norm(p[(i + 1) % n] - p[i]) for i in range(n)]
    if n == 3: s = int(np.argmin([l + .35 * (p[i][1] + p[(i + 1) % 3][1]) * (max(L) < 2.5 * min(L)) for i, l in enumerate(L)])); p = [p[(s + i) % 3] for i in range(3)]; base, high = L[s], np.linalg.norm((p[0] + p[1]) / 2 - p[2]); x, y, a, b = AT[("T" if high > 1.6 * base else "F") + str(4 + g)]; quad([p[0], p[1], p[2], p[2]], [(x + .4, y + b - .4), (x + a - .4, y + b - .4), (x + a / 2, y + .6), (x + a / 2, y + .6)], col, kind); return
    s = min((0, 1), key=lambda i: L[i] + L[i + 2]) if max(L) > 1.35 * min(L) else min(range(4), key=lambda i: p[i][1] + p[(i + 1) % 4][1])
    if p[s][1] + p[(s + 1) % 4][1] > p[(s + 2) % 4][1] + p[(s + 3) % 4][1]: s = (s + 2) % 4
    p = [p[(s + i) % 4] for i in range(4)]; w = (np.linalg.norm(p[1] - p[0]) + np.linalg.norm(p[3] - p[2])) / 2; h = (np.linalg.norm(p[2] - p[1]) + np.linalg.norm(p[3] - p[0])) / 2; x, y, a, b = AT[("T" if h > 1.45 * w else "F") + str(g)]; quad(p, [(x + .4, y + b - .4), (x + a - .4, y + b - .4), (x + a - .4, y + .4), (x + .4, y + .4)], col, kind)
def lower():
    for i, (p, uv, c, a, k) in enumerate(Q): s = max(range(4), key=lambda s: p[(s + 2) % 4][1] + p[(s + 3) % 4][1] - p[s][1] - p[(s + 1) % 4][1]); o = [(s + j) % 4 for j in range(4)]; Q[i] = ([p[j] for j in o], [uv[j] for j in o], [c[j] for j in o], a, k)
def done(name, far, low): global part; lower(); MODELS[name] = (list(Q), far, low); Q.clear(); part = 0

VIO, ASH, SUN = V(1.06, .98, 1.12), V(.8, .78, .82), unit(V(-.55, .72, .42))
def tube(rows, cell, *a, sides=5, rough=.0, **q): loft(path(rows, sides, rough), cell, *a, **q)
def link(c, u, w, a, b, r, cell="gold", col=W, gap=0, seg=6):
    """a chain link round c: long half a along u, short half b along w; gap > 0 = torn open"""
    c, u, w = V(c), unit(V(u)), unit(V(w)); n = np.cross(u, w); P = [T * (j + .5) / seg for j in range(seg + (0 if gap else 1))]; ring = []
    for g in P: d = unit(u * math.cos(g) * b + w * math.sin(g) * a); m = c + u * math.cos(g) * a + w * math.sin(g) * b; ring.append([m + (d * x + n * y) * r for x, y in ((1, 1), (-1, 1), (-1, -1), (1, -1))])
    loft(ring, cell, col, METAL, caps=(bool(gap), bool(gap)), k=20)
def vein(pts, w0, w1, out, lift=.05, cell="lava"):
    """a crack full of lava laid over a body: a band through the points, its middle raised; out = the way it looks"""
    pts = [V(p) for p in pts]; n = len(pts); up = unit(V(out)); r = [mix(w0, w1, i / (n - 1)) * (.75 + .5 * R.rand()) for i in range(n)]
    side = [unit(np.cross(pts[min(i + 1, n - 1)] - pts[max(i - 1, 0)], up)) for i in range(n)]
    for i in range(n - 1):
        f = [pts[i] - side[i] * r[i] + up * lift, pts[i] + side[i] * r[i] + up * lift, pts[i + 1] + side[i + 1] * r[i + 1] + up * lift, pts[i + 1] - side[i + 1] * r[i + 1] + up * lift]; f = f if np.cross(f[1] - f[0], f[2] - f[0]) @ up > 0 else [f[k] for k in (1, 0, 3, 2)]; quad(f, skin(f, up, cell, 14), W, GEM)
def spike(foot, top, r, col=W, root=.30, n=5):
    """a crystal that grows out of the glass: dark red at the root, black above, a slanted point"""
    foot, top = V(foot), V(top); d = top - foot; l = np.linalg.norm(d); rows = [(foot, r * .8, r * .8), (foot + d * root, r, r), (foot + d * .78, r * .72, r * .72)]; g = path(rows, n, .12)
    if root > .05: loft(g[:2], "root", W * 1.1, GEM, caps=(False, False), k=16)
    loft(g[1:] + [[top + (p - rows[2][0]) * .06 for p in g[2]]], "facet", col, caps=(False, False))
# ================================================================== the fist as big as a house, falling knuckles first: knuckles at y 0, the hand 4.4 high and 5 wide, a forearm that widens and is broken off, 10 high in all; the fingers are folded on the -z side
hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((2.25, 1.0, 1.0), (2.3, 1.2, -.9), (2.42, 2.1, 1.25), (2.4, 2.4, -.95), (1.95, 3.7, 1.25), (1.95, 3.7, -1.0), (1.5, 4.5, 1.05), (1.5, 4.5, -.85))], "facet", W * .98)
for i in range(4):
    x, dy, w, l = -1.83 + 1.22 * i, (.24, .02, .0, .16)[i], (.52, .57, .57, .55)[i], (.92, 1.04, 1.06, 1.0)[i]
    hull([(x + a * w, y + dy, z) for a, y, z in ((-.8, .18, -1.35), (.8, .18, -1.35), (-1, .55, -1.45), (1, .55, -1.45), (-.8, -.02, .55), (.8, -.02, .55), (-1, .40, 1.45), (1, .40, 1.45), (-.75, .95, 2.15), (.75, .95, 2.15), (-.9, 1.55, 1.9), (.9, 1.55, 1.9), (-1, 1.7, 1.2), (1, 1.7, 1.2), (-1, 1.4, -1.2), (1, 1.4, -1.2))], "facet", VIO * (1.0, .92, 1.02, .95)[i])      # the knuckle
    hull([(x + a * w, y + dy, z) for a, y, z in ((-.8, .30, -2.2), (.8, .30, -2.2), (-1, .70, -2.45), (1, .70, -2.45), (-1, .28, -1.5), (1, .28, -1.5), (-.95, 1.75 * l, -2.62), (.95, 1.75 * l, -2.62), (-.85, 2.15 * l, -2.3), (.85, 2.15 * l, -2.3), (-1, 1.9, -1.2), (1, 1.9, -1.2))], "facet", W * (.95, 1.05, .93, 1.02)[i])      # folded up
    hull([(x + a * w * .92, y + dy, z) for a, y, z in ((-1, 2.22 * l, -2.25), (1, 2.22 * l, -2.25), (-.9, 2.75 * l, -2.05), (.9, 2.75 * l, -2.05), (-.8, 2.95 * l, -1.4), (.8, 2.95 * l, -1.4), (-1, 2.2, -.8), (1, 2.2, -.8))], "facet", W * .88)      # the tip goes into the palm
    if i < 3: x += .61; hull([(x + a, y, z) for a in (-.09, .09) for y, z in ((.40, -2.3), (.30, 1.2), (1.05, 1.95), (1.8, 1.75), (2.35, -2.2), (2.5, -1.0), (2.1, 1.1))], "lava", W, GEM)      # fire between the fingers
hull([(2.25, 1.5, .5), (2.2, 3.1, .5), (2.95, 1.7, -.3), (2.85, 2.9, -.2), (3.0, 1.5, -1.5), (2.8, 2.7, -1.7), (2.0, 2.7, -1.6), (2.0, 1.4, -1.6)], "facet", VIO)
hull([(2.95, 1.45, -1.6), (2.8, 2.55, -1.75), (2.65, 1.25, -2.75), (2.5, 2.35, -2.95), (.85, .95, -3.15), (.75, 1.85, -3.25), (.35, 1.35, -2.75), (.8, 1.0, -2.45), (.8, 1.95, -2.45)], "facet", VIO)                                                    # the thumb lies across
arm = path([((0, 4.1, .1), 1.62, 1.12), ((0, 4.7, .1), 1.50, 1.10), ((0, 6.0, .05), 1.72, 1.42), ((.05, 7.6, 0), 2.10, 1.80), ((.1, 8.9, -.05), 2.0, 1.7)], 7, .05); arm[4] = [p + V(0, (.75, -.35, .5, -.6, .55, -.2, .15)[j], 0) for j, p in enumerate(arm[4])]
loft(arm, "facet", W * .97, caps=(False, False))
top = V(.1, 8.1, 0); [facet([arm[4][(j + 1) % 7], arm[4][j], top] if np.cross(arm[4][j] - arm[4][(j + 1) % 7], top - arm[4][(j + 1) % 7])[1] > 0 else [arm[4][j], arm[4][(j + 1) % 7], top], VIO * .8) for j in range(7)]
for foot, tip, r in (((-1.5, 7.2, .6), (-3.5, 10.3, 1.0), .52), ((1.55, 7.6, -.5), (3.2, 10.6, -1.1), .50), ((.2, 8.0, 1.2), (.5, 10.9, 2.5), .48), ((-.4, 8.0, -1.1), (-1.0, 10.2, -2.5), .44), ((-2.0, 3.3, .6), (-3.3, 5.5, 1.2), .36)): spike(foot, tip, r, VIO)
g = [[V(math.cos(T * j / 10) * a, y, .1 + math.sin(T * j / 10) * b) for j in range(10)] for a, b, y in ((1.62, 1.26, 4.5), (1.92, 1.56, 4.58), (2.0, 1.64, 5.45), (1.76, 1.42, 5.55))]
for a, b in zip(g, g[1:]):
    for j in range(10):
        k = (j + 1) % 10; f = [a[j], a[k], b[k], b[j]]; n = np.cross(f[1] - f[0], f[3] - f[0]); mid = sum(f) / 4; f = f if n @ (mid - V(0, 5.0, .1)) > 0 else [f[i] for i in (1, 0, 3, 2)]; x0, y0, *_ = AT["band"]; q0 = j % 7
        if a is g[1]: quad(f, [(x0 + 1 + 14 * q0, y0 + 23), (x0 + 15 + 14 * q0, y0 + 23), (x0 + 15 + 14 * q0, y0 + 1), (x0 + 1 + 14 * q0, y0 + 1)], W, METAL)
        else: quad(f, skin(f, V(0, 1, 0), "gold"), W, METAL)
for s in (1, -1): link((s * 2.35, 5.0, .1), (1, 0, 0), (0, 0, 1), .55, .40, .13); link((s * 2.72, 4.3, .1), (s * .2, -1, 0), (1, 0, 0), .56, .34, .12, gap=0 if s < 0 else 1); s < 0 and link((-2.95, 3.45, .15), (-.1, -1, .2), (0, .2, 1), .56, .34, .12, gap=1)
vein([(-1.5, 4.2, 1.18), (-.95, 3.5, 1.30), (-1.2, 2.7, 1.30), (-.62, 1.9, 1.32)], .16, .14, (0, .05, 1)); vein([(.9, 4.3, 1.12), (.35, 3.4, 1.30), (.75, 2.6, 1.30), (.60, 1.8, 1.32)], .13, .15, (0, .05, 1)); vein([(.35, 3.4, 1.30), (-.3, 2.7, 1.31), (-.05, 1.9, 1.32)], .12, .12, (0, .05, 1))
vein([(-.3, 5.6, 1.55), (.25, 6.4, 1.62), (-.25, 7.1, 1.78), (.3, 7.9, 1.86)], .16, .10, (0, 0, 1), .08); vein([(.2, 5.6, -1.45), (-.3, 6.5, -1.55), (.3, 7.3, -1.76), (-.1, 8.1, -1.80)], .16, .10, (0, 0, -1), .08)
done("fist", 1.4, .5)
# ================================================================== the mountain, 10 high: a crooked horn, five crags that lean on it, shards of glass standing out round its foot, lava running down from the summit
def peak(foot, top, r, n, seed, col=W, prof=((0, 1), (.30, .66), (.58, .37), (.82, .17)), wild=.20, cell="facet", rag=0):
    """a many-sided horn of triangles, every ring turned half a step against the last, so no line runs round it"""
    G = np.random.RandomState(seed); foot, top = V(foot), V(top); d = top - foot; h = d[1]; bend = V(G.rand() - .5, 0, G.rand() - .5) * r * .35; g = []
    for i, (f, s) in enumerate(prof): g.append([foot + d * f + bend * math.sin(f * 3.1) + V(math.cos(a), 0, math.sin(a)) * r * s * (1 + wild * (1 if j % 2 else -1) * (.6 + .6 * G.rand())) + V(0, (G.rand() - .5) * h * .13 * (i > 0) - rag * (i == 0) * (j % 2) * (.5 + .8 * G.rand()), 0) + (V(math.cos(a), 0, math.sin(a)) * .30 * rag * (i == 0) * (j % 2)) for j in range(n) for a in [T * (j + .5 * (i % 2) + .3 * (G.rand() - .5)) / n]])
    tip = top; mid = lambda y: foot + d * max(0, min(1, (y - foot[1]) / h))
    def tri(p): c = sum(p) / 3; p = p if np.cross(p[1] - p[0], p[2] - p[0]) @ (c - mid(c[1])) > 0 else [p[1], p[0], p[2]]; facet(p, V(col), METAL) if cell == "facet" else quad([*p, p[2]], skin([*p, p[2]], unit(np.cross(p[1] - p[0], p[2] - p[0])), cell, 10), col, GEM)
    for i, (a, b) in enumerate(zip(g, g[1:])):
        for j in range(n): k = (j + 1) % n; (tri([a[j], a[k], b[j]]), tri([b[j], b[k], a[k]])) if i % 2 == 0 else (tri([a[j], a[k], b[k]]), tri([b[j], b[k], a[j]]))
    [tri([g[-1][j], g[-1][(j + 1) % n], tip]) for j in range(n)]; return g
g = peak((0, -.2, 0), (.55, 10.0, .15), 3.2, 7, 5, VIO)
for j in (1, 4, 6): up = unit((g[2][j] - V(0, g[2][j][1], 0)) + V(0, 1.0, 0)); vein([g[3][j] * V(1.02, 1, 1.02), (g[3][j] + g[2][j]) / 2, g[2][j], (g[2][j] + g[1][j]) / 2, g[1][j]], .22, .13, up, .07)
done("mount0", 2.2, .5)
for i, (a, d, h, r) in enumerate(((.35, 2.4, 6.2, 2.0), (1.55, 2.6, 4.4, 1.9), (2.85, 2.4, 7.0, 2.0), (4.15, 2.7, 3.9, 1.9), (5.35, 2.5, 5.3, 1.95))):
    c, s = math.cos(a), math.sin(a); g = peak((c * d, -.2, s * d), (c * d * .62, h, s * d * .62), r, 6, 20 + i, W * (1.0, .92, 1.04, .9, .98)[i], wild=.24)
    j = int(np.argmax([p[0] * c + p[2] * s for p in g[2]])); up = unit(V(c, .55, s)); vein([g[3][j], g[2][j], (g[1][j] + g[2][j]) / 2, g[1][j]], .10, .17, up, .07)
    for k in (-1, 0, 1): b = a + k * .40 + .08; e = d + r * .72 + .25 * abs(k); H = (1.5, 2.5, 1.2)[k + 1] * (1 + .25 * R.rand()); spike((math.cos(b) * e, -.2, math.sin(b) * e), (math.cos(b) * (e + .55 * H), H, math.sin(b) * (e + .55 * H)), .36 + .08 * (k == 0), VIO, root=.34, n=4)
    done(f"mount{i + 1}", 2.2, .5)
peak((.36, 8.0, .10), (.58, 10.3, .16), .98, 8, 9, W, wild=.08, cell="lava", rag=1.5); done("summit", .1, 1)
# ================================================================== the splash of the Kilnfist: it lies along +y (that is forward), up is +z: a sheet of glass thrown out like water from a kicked puddle, its rim torn into seven long fingers with drops at their ends
def splash(half, cols, L0, tongue, rise, seed, thick=.16, rows=(0, .34, .62, .84, 1.)):
    G = np.random.RandomState(seed); amp = [G.uniform(.75, 1.2) for _ in range(cols)]; M = []
    for f in rows:
        row = []
        for j in range(cols):
            a = mix(-half, half, j / (cols - 1)); pk = j % 2; l = (L0 * (1 - .16 * (a / half) ** 2)) * f + (tongue * amp[j] * f ** 3.5 if pk else -.10 * L0 * f ** 3); z = rise * f ** 1.9 * (1 + .35 * (pk and f > .8)) + .22 * math.sin(f * 7 + j) * f + (.13 if pk else -.13) * f
            row.append(V(math.sin(a) * l * (1 + .1 * f), .1 + math.cos(a) * l, z))
        M.append(row)
    top = lambda i, j: M[i][j] + V(0, -.05, thick * (1.25 - rows[i])); low = lambda i, j: M[i][j] - V(0, -.05, thick * (1.25 - rows[i]))
    def two(f, out): c = sum(f) / 4; [facet(p if np.cross(p[1] - p[0], p[2] - p[0]) @ out > 0 else [p[1], p[0], p[2]], VIO * (1.0 if out[2] > 0 else .9)) for p in ([f[0], f[1], f[2]], [f[0], f[2], f[3]])] if R.rand() < .0 else facet(f if np.cross(f[2] - f[0], f[3] - f[1]) @ out > 0 else [f[k] for k in (1, 0, 3, 2)], VIO * (1.0 if out[2] > 0 else .9))
    n = len(rows)
    for i in range(n - 1):
        for j in range(cols - 1): two([top(i, j), top(i, j + 1), top(i + 1, j + 1), top(i + 1, j)], V(0, -.7, 1)); two([low(i, j), low(i, j + 1), low(i + 1, j + 1), low(i + 1, j)], V(0, .7, -1))
        for j, s in ((0, -1), (cols - 1, 1)): two([low(i, j), low(i + 1, j), top(i + 1, j), top(i, j)], V(s, 0, 0))
    for j in range(cols - 1): f = [top(n - 1, j), top(n - 1, j + 1), low(n - 1, j + 1), low(n - 1, j)]; f = f if np.cross(f[2] - f[0], f[3] - f[1]) @ V(0, 1, .3) > 0 else [f[k] for k in (1, 0, 3, 2)]; quad(f, skin(f, V(0, 1, 0), "white"), V(.86, .74, .92), METAL)        # the broken bright rim
    return [M[-1][j] for j in range(1, cols, 2)]
splash(.72, 15, 4.3, 2.0, 2.5, 4)
done("splash", .8, .55)
# ================================================================== the giant of the furnace, from the hips up, 6.6 high, looks along +z: a back of glass, shoulders, a low head, two fists on the ground; its breast is an oven, open in front (x -1.45..1.45, y 1.5..4.3), and the two slabs that shut it
stone(-1.95, 1.95, -.3, 1.5, -1.5, .75, "facet", .35, col=W * .95); hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((1.7, 1.3, -1.75), (2.35, 2.6, -1.95), (2.5, 4.2, -1.9), (1.6, 5.2, -1.7), (1.7, 1.3, -1.35), (2.3, 2.6, -1.3), (2.4, 4.2, -1.3), (1.6, 5.2, -1.2))], "facet", W * .85)
for s in (1, -1):
    hull([(s * x, y, z) for x, y, z in ((1.45, 1.4, -1.4), (1.45, 1.4, .7), (1.95, 1.4, .3), (1.95, 1.4, -1.4), (1.45, 4.3, -1.4), (1.45, 4.3, 1.0), (2.45, 4.4, .75), (2.5, 4.4, -1.4), (2.15, 2.6, .8), (2.3, 2.6, -1.4))], "facet", W * .95)                       # the ribs beside the oven
    quad([V(s * 1.44, 1.5, .8), V(s * 1.44, 1.5, -1.35), V(s * 1.44, 4.3, -1.35), V(s * 1.44, 4.3, .95)][::s], fit("brick", [(0, 0), (32, 0), (32, 44), (0, 44)][::s], (0, 0)), W, GEM)
    k = 1.0 if s > 0 else 1.22; lump((s * 3.05, 4.55, -.25), (1.15 * k, .95 * k, 1.15 * k), "facet", 14, col=VIO * 1.0); hull([(s * x, y, z) for x, y, z in ((2.6, 4.3, -.9), (3.8, 4.2, -.8), (2.7, 4.2, .6), (3.9, 4.0, .5), (3.2, 1.5, .4), (4.2, 1.5, .5), (3.3, 1.6, 1.4), (4.2, 1.6, 1.4))], "facet", W)      # shoulder, arm
    q = (.95, 1.35)[s < 0]; stone(s * 3.8 - q, s * 3.8 + q, -.2, .95 * q + .55, .95 - q * .8, .95 + q * .9, "facet", .28 * q, col=VIO * .97)
    for i in range(4): x = s * 3.8 + q * (-.75 + .5 * i); stone(x - q * .22, x + q * .22, .02, .75 * q + .2, .95 + q * .8, .95 + q * 1.22, "facet", .10 * q, col=W * (1, .92, 1.04, .95)[i])
    vein([(s * 3.35, 3.8, .62), (s * 3.75, 3.1, .78), (s * 3.45, 2.5, 1.02), (s * 3.8, 1.9, 1.30)], .13, .09, (0, .2, 1), .12)
    for foot, tip, r in (((s * 2.6, 4.9, -1.0), (s * 4.0, 7.2 + .7 * (s < 0), -2.4), .48), ((s * 1.3, 4.9, -1.4), (s * 1.9, 7.6 - .5 * (s > 0), -3.0), .46), ((s * 3.4, 4.9, -.7), (s * 5.0, 6.1, -1.5), .36)): spike(foot, tip, r, VIO)
quad([V(-1.45, 1.5, -1.15), V(1.45, 1.5, -1.15), V(1.45, 4.3, -1.15), V(-1.45, 4.3, -1.15)], fit("lava", [(0, 0), (40, 0), (40, 46), (0, 46)], (0, 0)), W, GEM); quad([V(-1.45, 1.51, .8), V(1.45, 1.51, .8), V(1.45, 1.51, -1.35), V(-1.45, 1.51, -1.35)], fit("lava", [(0, 0), (40, 0), (40, 30), (0, 30)], (0, 0)), W, GEM); quad([V(-1.45, 4.3, -1.35), V(1.45, 4.3, -1.35), V(1.45, 4.3, .95), V(-1.45, 4.3, .95)], fit("brick", [(0, 0), (40, 0), (40, 30), (0, 30)], (0, 0)), W, GEM)
hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((1.45, 4.25, 1.0), (2.45, 4.35, .7), (1.45, 4.25, -1.3), (2.3, 4.6, -1.4), (1.2, 5.1, .8), (1.5, 5.25, -1.2))], "facet", VIO * .95)                                # the collar above it
hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.62, 4.75, 1.75), (.88, 5.35, 1.75), (.98, 5.9, 1.55), (.55, 6.35, 1.1), (.92, 6.1, .2), (.95, 5.0, .1), (.72, 4.7, 1.2), (.35, 4.6, 1.8))], "facet", W * 1.0)                                                     # the head, pushed forward
hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.15, 5.42, 2.08), (1.1, 5.78, 1.72), (1.12, 6.05, 1.55), (.2, 5.85, 1.95), (.5, 6.4, 1.2), (1.0, 5.9, 1.2), (.1, 5.6, 1.6))], "facet", VIO)                               # the brow
for s in (1, -1): f = [V(s * .12, 5.14, 1.93), V(s * .80, 5.34, 1.86), V(s * .92, 5.66, 1.84), V(s * .10, 5.44, 1.95)][::s]; quad(f, fit("lava", [(0, 0), (12, 0), (12, 6), (0, 6)][::s], (.6, .5)), W, GEM); spike((s * .7, 6.0, .6), (s * 1.35, 7.0, -.35), .20, VIO, root=.0, n=4)
done("giant", 1.6, .5)
for s in (1, -1):                                                                  # a breast slab, its hinge at x 0, y 0 its lower edge: x goes 1.47 to the middle of the breast
    pts = [(0, 0), (1.47, -.12), (1.47, 2.5), (.95, 2.95), (0, 2.85)]; hull([(-s * x, y, z) for x, y in pts for z in (.0, .20)] + [(-s * x, y, .52) for x, y in ((.3, .35), (1.25, .25), (1.25, 1.9), (.4, 2.2))], "facet", VIO, out=(0, 0, -1)); x0, y0, a0, b0 = AT["door"]
    for ix in ([0, 1, 2, 3], [0, 3, 4, 4]): f = [V(-s * pts[j][0], pts[j][1], -.005) for j in ix]; u = [(x0 + .3 + pts[j][0] / 1.47 * (a0 - .6), y0 + b0 - .4 - (pts[j][1] + .12) / 3.07 * (b0 - .8)) for j in ix]; ok = np.cross(f[2] - f[0], f[3] - f[1])[2] < 0; o = [0, 1, 2, 3] if ok else [1, 0, 3, 2]; quad([f[j] for j in o], [u[j] for j in o], W, GEM)
    for y in (.45, 1.9): stone(*sorted((s * .10, -s * .95)), y, y + .26, .26, .60, "gold", .05, kind=METAL)
    vein([(-s * .35, 2.0, .53), (-s * .8, 1.45, .55), (-s * .5, 1.0, .53), (-s * 1.0, .5, .5)], .10, .07, (0, 0, 1), .05); done("breast_l" if s > 0 else "breast_r", .6, .6)
# ================================================================== a gold shackle, one half: hinge at x 0 z 0, it opens round y; bent as a half ring to the far lock (z 1.9), teeth inside; the link of a chain
n = 6; g = lambda r, y: [V(math.sin(math.pi * j / n) * r, y, .95 - math.cos(math.pi * j / n) * r) for j in range(n + 1)]; o0, o1, i0, i1 = g(.98, -.30), g(.98, .30), g(.80, -.27), g(.80, .27); x0, y0, *_ = AT["band"]
for j in range(n):
    u0, u1 = x0 + 7 + 14 * j, x0 + 21 + 14 * j; quad([o0[j], o0[j + 1], o1[j + 1], o1[j]][::-1], [(u0, y0 + 23), (u1, y0 + 23), (u1, y0 + 1), (u0, y0 + 1)][::-1], W * 1.08, METAL); f = [i0[j], i0[j + 1], i1[j + 1], i1[j]]; quad(f, fit("iron", [(0, 0), (8, 0), (8, 14), (0, 14)], (R.rand(), 0)), W * 1.05, GEM)
    f = [i1[j], i1[j + 1], o1[j + 1], o1[j]]; quad(f, skin(f, V(0, 1, 0), "gold"), W * 1.25, METAL); f = [i0[j], i0[j + 1], o0[j + 1], o0[j]][::-1]; quad(f, skin(f, V(0, 1, 0), "gold"), W * .7, METAL)
for j in range(1, 6): a = math.pi * j / n; c = V(math.sin(a) * .80, 0, .95 - math.cos(a) * .80); d = V(-math.sin(a), 0, math.cos(a)); t = V(math.cos(a), 0, math.sin(a)); loft([[c + t * .13 * u + V(0, .16 * v, 0) for u, v in ((1, 0), (0, 1), (-1, 0), (0, -1))], [c + d * .30 + t * .01 * u + V(0, .01 * v, 0) for u, v in ((1, 0), (0, 1), (-1, 0), (0, -1))]], "gold", W * 1.3, METAL, caps=(False, False), k=20)
tube([((0, -.38, 0), .17, .17), ((0, .38, 0), .17, .17)], "gold", W * .95, METAL, sides=6); stone(-.02, .20, -.22, .22, 1.70, 1.98, "gold", .03, col=W * 1.15, kind=METAL); done("jaw", .4, .65)
link((0, 0, 0), (0, 0, 1), (1, 0, 0), .34, .21, .075, seg=8); done("link", .15, .8)
# ================================================================== a wall of spatter that froze along the crack: 2.6 long (z), about 1.4 high, its foot at x 0; it leaves the crack to +x like a wave, tongues at its rim
for v in range(2):
    G = np.random.RandomState(60 + v); cols = 9; M = []
    for f in (0, .45, .8, 1.): M.append([V(.05 + (.95 + .5 * (j % 2)) * f ** 1.6 * (.8 + .4 * G.rand()), -.1 + ((1.0 + .75 * (j % 2) * (.6 + .7 * G.rand())) * math.sin(f * 1.45)) * (.75 + .25 * math.sin(j * 1.3 + v * 2)), mix(-1.32, 1.32, j / 8) * (1 + .03 * f)) for j in range(cols)])
    th = (.30, .20, .11, .03); A = [[p + V(-t * .3, t, 0) for p in r] for r, t in zip(M, th)]; B = [[p + V(t, -t * .6, 0) for p in r] for r, t in zip(M, th)]
    for P_, o in ((A, V(-.7, 1, 0)), (B, V(1, -.4, 0))):
        for i in range(3):
            for j in range(cols - 1): f = [P_[i][j], P_[i][j + 1], P_[i + 1][j + 1], P_[i + 1][j]]; facet(f if np.cross(f[2] - f[0], f[3] - f[1]) @ o > 0 else [f[k] for k in (1, 0, 3, 2)], VIO * (1 if o[1] > 0 else .92))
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
for i in range(6): a = T * (i + .5) / 6 + .2; spike((math.cos(a) * 1.0, -.15, math.sin(a) * 1.0), (math.cos(a) * 1.55, .75 + .45 * (i % 3), math.sin(a) * 1.55), .26, VIO, root=.3, n=4)
done("pillar", .8, .6)
# ================================================================== plates: crust that floats on lava (rafts), floes of black glass with burning broken edges
def plate(pts, th, top, side, skew=0., col=W, kt=METAL, ks=GEM, bevel=.90):
    up = [V(x * bevel, 0, z * bevel) for x, z in pts]; mid = [V(x, -.25 * th, z) for x, z in pts]; lo = [V(x * (1 - skew), -th, z * (1 - skew)) for x, z in pts]; n = len(pts); c = sum(up) / n
    if top == "facet": [facet([up[(j + 1) % n], up[j], c + V(0, .02, 0)], col * (.85 + .3 * R.rand())) for j in range(n)]
    else: f = [up[j] for j in range(n)][::-1]; [quad([f[0], f[j], f[min(j + 1, n - 1)], f[min(j + 2, n - 1)]], skin([f[0], f[j], f[min(j + 1, n - 1)], f[min(j + 2, n - 1)]], V(0, 1, 0), top, 14), col, kt) for j in range(1, n - 1, 2)]
    for j in range(n):
        k = (j + 1) % n; f = [mid[k], mid[j], up[j], up[k]]; quad(f, skin(f, unit(np.cross(f[1] - f[0], f[2] - f[1])), "white" if top == "facet" else top), V(.60, .50, .62) if top == "facet" else col * 1.35, METAL)      # the bright rim
        f = [lo[k], lo[j], mid[j], mid[k]]; quad(f, skin(f, unit(np.cross(f[1] - f[0], f[2] - f[1])), side), col, ks)
    if side == "lava": f = lo; [quad([f[0], f[j], f[min(j + 1, n - 1)], f[min(j + 2, n - 1)]], skin([f[0], f[j], f[min(j + 1, n - 1)], f[min(j + 2, n - 1)]], V(0, -1, 0), "ember", 12), W, GEM) for j in range(1, n - 1, 2)]
rag = lambda n, r, seed, sx=1., sz=1.: (lambda G: [(math.cos(T * (j + .5 * G.rand()) / n) * r * sx * G.uniform(.78, 1.15), math.sin(T * (j + .5 * G.rand()) / n) * r * sz * G.uniform(.78, 1.15)) for j in range(n)])(np.random.RandomState(seed))
for v, (n, s) in enumerate(((7, 4), (6, 9), (8, 15))): plate(rag(n, .62, s, 1.15, .9), .13, "crust", "joint"); done(f"raft{v}", .1, 1)
for v, (n, s) in enumerate(((5, 5), (6, 12), (5, 21), (7, 30))): plate(rag(n, 1.12, s, 1.1, 1.0), .40, "mirror", "lava", .12, W, METAL); done(f"floe{v}", .1, 1)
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

# ================================================================== what makes the bubble blown glass: the thick foot it stands on (radius 1), and the twisted neck on top where it was pulled off
n = 16; G = np.random.RandomState(12); g = []
for r, y in ((.955, .0), (1.03, -.02), (1.075, .035), (1.04, .085), (.985, .10)): g.append([V(math.cos(T * j / n) * r * (1 + .012 * math.sin(j * 2.1)), y * (1 + .35 * math.sin(j * 1.7)), math.sin(T * j / n) * r * (1 + .012 * math.sin(j * 2.1))) for j in range(n)])
for a, b in zip(g, g[1:]):
    for j in range(n): k = (j + 1) % n; f = [a[k], a[j], b[j], b[k]]; quad(f, skin(f, V(0, 1, 0), "smoke", 60), W, METAL)
done("foot", .1, 1)
g = []
for i, (y, r, dx) in enumerate(((-.10, .95, 0), (.12, .60, 0), (.38, .33, .02), (.70, .22, .08), (1.05, .25, .10), (1.32, .16, .02), (1.62, .05, -.12))): g.append([V(dx + math.cos(T * j / 6 + i * .45) * r * (1.15 if j % 2 else .85), y, math.sin(T * j / 6 + i * .45) * r * (1.15 if j % 2 else .85)) for j in range(6)])
loft(g, "smoke", W, METAL, caps=(False, False), k=22); done("neck", .4, .7)
# ================================================================== the hot skin over the great fist (Kilnfist): lumps of melting glass over four knuckles, hanging into drops; middle of the fist at 0, knuckles at -y
hull([(x, y, z) for x in (-.50, .50) for y, z in ((-.30, -.42), (-.30, .42), (.18, -.46), (.18, .46), (.42, -.34), (.42, .34))], "lava", W, GEM, k=20)
for i in range(4): lump((-.39 + .26 * i, -.36 - .03 * (i % 2), .10), (.17, .22, .40), "lava", 9, col=W, kind=GEM, k=20)
for x, z, l in ((-.42, .3, .30), (.10, .42, .42), (.44, -.1, .26)): tube([((x, -.30, z), .10, .10), ((x, -.52, z), .055, .055), ((x, -.52 - l, z), .09, .09), ((x, -.68 - l, z), .01, .01)], "lava", W, GEM, sides=5)
done("glove", .1, 1)
# ================================================================== broken crust that the river shoves up along its banks: 2.2 long (z), plates that lean out to +x
for i, (z, a, s) in enumerate(((-.75, .75, .62), (.0, .52, .80), (.72, .85, .58))):
    G = np.random.RandomState(80 + i); c, q = math.cos(a), math.sin(a); pts = [(0, -.55), (.25, .5), (.8, .62), (1.15, .1), (.85, -.5)]; pl = lambda x, w, h: V(x * s * c - h * q, x * s * q * 1.35 + h * c, z + w * s); up = [pl(x, w, .09) for x, w in pts]; lo = [pl(x, w, -.09) for x, w in pts]
    f = up[::-1]; o = unit(np.cross(f[1] - f[0], f[2] - f[1])); f, l = (f, lo) if o @ V(-q, c, 0) > 0 else (up, lo[::-1])
    for g_, cell, nn in ((f, "crust", V(0, 1, 0)), (l, "ember", V(0, -1, 0))): quad([g_[0], g_[1], g_[2], g_[3]], skin(g_[:4], nn, cell, 16), W, METAL if cell == "crust" else GEM); quad([g_[0], g_[3], g_[4], g_[4]], skin([g_[0], g_[3], g_[4], g_[4]], nn, cell, 16), W, METAL if cell == "crust" else GEM)
    for j in range(5): k = (j + 1) % 5; f = [lo[j], lo[k], up[k], up[j]]; f = f if np.cross(f[1] - f[0], f[3] - f[0]) @ (sum(f) / 4 - sum(up) / 5) > 0 else [f[m_] for m_ in (1, 0, 3, 2)]; quad(f, skin(f, V(1, 0, 0), "joint", 14), W, GEM)
done("bank", .4, .7)
HOT = ("fist", "mount0", "mount1", "mount2", "mount3", "mount4", "mount5", "splash", "spatter0", "spatter1", "link", "jaw", "neck", "foot", "chip0", "chip1", "crystal"); CLEAR = ("mount0", "mount1", "mount2", "mount3", "mount4", "mount5", "shell", "chip0")
# ------------------------------------------------------------------ into Blender: one object each with its unwrapping, the shade of joints and corners baked, the scene saved
bpy.ops.wm.read_factory_settings(use_empty=True); PNG = os.path.abspath(sys.argv[2])
mat = bpy.data.materials.new("kit"); mat.use_nodes = True; nt = mat.node_tree; bs = nt.nodes["Principled BSDF"]; at = nt.nodes.new("ShaderNodeVertexColor"); at.layer_name = "Col"; mx = nt.nodes.new("ShaderNodeMix"); mx.data_type = "RGBA"; mx.blend_type = "MULTIPLY"; mx.inputs[0].default_value = 1
im = nt.nodes.new("ShaderNodeTexImage"); im.image = bpy.data.images.load(PNG); im.interpolation = "Closest"; im.image.pack(); nt.links.new(im.outputs["Color"], mx.inputs[7]); nt.links.new(at.outputs["Color"], mx.inputs[6]); nt.links.new(mx.outputs[2], bs.inputs["Base Color"])
golden = [unit(V(math.cos(i * 2.39996) * math.sqrt(1 - ((i + .5) / 48) ** 2), math.sin(i * 2.39996) * math.sqrt(1 - ((i + .5) / 48) ** 2), (i + .5) / 48)) for i in range(48)]; lines = []; X = 0
for name, (faces, far, low) in MODELS.items():
    body = [f for f in faces if f[4] & 7 != GLOW]; tree = BVHTree.FromPolygons([Vector(p) for f in body for p in f[0]], [[4 * i + k for k in range(4)] for i in range(len(body))]); out = []
    for p, uv, c, prt, kind in faces:
        n = unit(np.cross(p[2] - p[0], p[3] - p[1])); mid = sum(p) / 4; shade = []
        inner = kind & 7 == GEM; low_ = .82 if inner else low
        for x, col in zip(p, c):
            if kind & 7 == GLOW: shade.append(col); continue
            t = unit(np.cross(n, V(.31, .87, .39))); b = np.cross(n, t); a_ = x + (mid - x) * .12 + n * .012; hit = 0
            for g in golden: h = tree.ray_cast(Vector(a_), Vector(t * g[0] + b * g[1] + n * g[2]), far); hit += (1 - h[3] / far) if h[0] is not None else 0
            shade.append(col * mix(1, low_, min(1, 1.6 * hit / len(golden))))
        out.append((p, uv, shade, prt, kind))
    me = bpy.data.meshes.new(name); me.from_pydata([(x[0], -x[2], x[1]) for f in out for x in f[0]], [], [[4 * i + k for k in range(4)] for i in range(len(out))]); uvl = me.uv_layers.new(name="UVMap"); cl = me.color_attributes.new("Col", "FLOAT_COLOR", "CORNER")
    for i, f in enumerate(out):
        for k in range(4): uvl.data[4 * i + k].uv = (f[1][k][0] / SW, 1 - f[1][k][1] / SH); cl.data[4 * i + k].color = (*f[2][k], 1)
    me.materials.append(mat); ob = bpy.data.objects.new(name, me); bpy.context.collection.objects.link(ob); ob.location.x = X; X += 4; print(name, len(out), "faces", flush=True)
    raw = b"".join(struct.pack(">12h8h", *(int(round(v * 2000)) for x in f[0] for v in x), *(int(round(v)) for x in f[1] for v in (x[0] * 4096 / SW, x[1] * 4096 / SH))) + bytes(int(round(255 * min(1, max(0, v)))) for x in f[2] for v in x) + bytes((f[3], f[4])) for f in out); s = base64.b64encode(gzip.compress(raw, 9, mtime=0)).decode()
    U, head = name.upper(), f"Props.read({len(out)}, {max(f[3] for f in out) + 1}, "; text = "\n            + ".join(f'"{s[i:i + 230]}"' for i in range(0, len(s), 230))
    if name in HOT or name in CLEAR: lines.append(f"    private static final String {U}_S = {text};\n    static final Props.Model {U} = {head}{U}_S);" + (f"\n    static final Props.Model {U}_HOT = other({head}{U}_S), 96, 96, 64, 48, 0.75f, true);" if name in HOT else "") + (f"\n    static final Props.Model {U}_CLEAR = other({head}{U}_S), 112, 224, 48, 32, 0.45f, false);" if name in CLEAR else ""))
    else: lines.append(f"    static final Props.Model {U} = {head}{text});")
bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, "kit.blend"))
open(sys.argv[1], "w", encoding="utf8").write("package com.newuniverse.nusmp.vfx.client.follower.magic;\n\n/** The Obsidian Juggernaut's solid things, modelled in Blender: docs/owner/art/follower_rework/obsidian_juggernaut/kit/make_kit.py writes this file. Drawn by {@link Props#thing}. */\nfinal class JuggernautModels {\n    private JuggernautModels() {}\n\n    /** The same thing out of another stuff (molten, or clear): every corner takes its place on that cell of the sheet from where it stands, folded so that the picture runs on from face to face; the baked shade stays by {@code shade}. */\n    private static Props.Model other(Props.Model d, int x, int y, int w, int h, float shade, boolean hot) {\n        for (int i = 0; i < d.faces * 4; i++) {\n            float a = d.at[i * 3], b = d.at[i * 3 + 1], c = d.at[i * 3 + 2], k = 0.62f / Math.max(1, d.high / 3);\n            d.uv[i * 2] = (x + 1 + (w - 2) * fold((a * 0.8f + c * 0.6f) * k + 0.31f)) / 256f; d.uv[i * 2 + 1] = (y + 1 + (h - 2) * fold((b + (a - c) * 0.35f) * k + 0.17f)) / 256f;\n            int v = d.col[i], g = Math.max(v >> 16 & 255, Math.max(v >> 8 & 255, v & 255)), s = Math.round(255 * (1 - shade) + shade * g); d.col[i] = 0xFF000000 | (hot ? (255 + s) / 2 : s) << 16 | (hot ? s : (255 + 3 * s) / 4) << 8 | (hot ? s * 2 / 3 : (255 + s) / 2);\n        }\n        for (int i = 0; i < d.faces; i++) d.kind[i] = 2;\n        return d;\n    }\n    private static float fold(float v) { v = Math.abs(v) % 2; return v > 1 ? 2 - v : v; }\n\n" + "\n".join(lines) + "\n}\n")
