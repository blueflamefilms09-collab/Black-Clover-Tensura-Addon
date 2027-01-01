"""Models the solid things of the Shadow Ronin's attacks in Blender: the folding screen of the long night (eight panels, each really cut in two), their own shadow as tall as a tower, the red gates, the moon in two halves, pampas, the shadow that walks off, the demon mask in shards,
five brush strokes and the seal stone, bamboo, spider lilies. Unwraps them onto magic_kit_ronin.png, bakes the soft shade of joints and corners into the corners' colours, saves kit.blend beside this file and writes RoninModels.java (drawn by Props.thing).
  <python with bpy> models.py <RoninModels.java to write> <magic_kit_ronin.png>
Blocks, y up, the front looks along +z. The corners of a face: the lower edge first (0, 1), then the upper one (2, 3), so Props can cut it at any height."""
import base64, gzip, math, os, struct, sys
import bpy, bmesh, numpy as np
from mathutils import Vector
from mathutils.bvhtree import BVHTree
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE); sys.dont_write_bytecode = True
from atlas import AT
V = lambda *a: np.array(a[0] if len(a) == 1 else a, float); unit = lambda v: v / max(1e-9, np.linalg.norm(v)); R = np.random.RandomState(7); T = math.tau; mix = lambda a, b, k: a + (b - a) * k; sin, cos, pi = math.sin, math.cos, math.pi
MATTE, METAL, GEM, GLOW, LEAF = range(5); FINE, FRONT = 8, 16; W = V(1, 1, 1)
Q, MODELS, part = [], {}, 0
def quad(p, uv, col=W, kind=MATTE): Q.append(([V(x) for x in p], [tuple(map(float, x)) for x in uv], [V(col)] * 4 if np.ndim(col[0]) == 0 else [V(x) for x in col], part, kind))
def cell(n, u0=0, v0=0, u1=1, v1=1, turn=False):
    """a piece of a cell for a face, v upward: low left, low right, high right, high left; turn = its length runs up the face"""
    x, y, w, h = AT[n]; X = lambda u: x + .15 + (w - .3) * u; Y = lambda v: y + .15 + (h - .3) * (1 - v)
    return [(X(u0), Y(v0)), (X(u0), Y(v1)), (X(u1), Y(v1)), (X(u1), Y(v0))] if turn else [(X(u0), Y(v0)), (X(u1), Y(v0)), (X(u1), Y(v1)), (X(u0), Y(v1))]
def fit(n, st, off):
    """points given in pixels: shifted as a whole into the cell, squeezed only when bigger than it"""
    x, y, a, b = AT[n]; st = np.array(st, float); lo, hi = st.min(0), st.max(0); size = np.maximum(hi - lo, 1e-6); room = V(a - .4, b - .4); k = np.minimum(1, room / size); st = (st - lo) * k; o = V(off[0] % 1, off[1] % 1) * (room - size * k)
    return [(x + .2 + s + o[0], y + b - .2 - t - o[1]) for s, t in st]
def skin(p, n, c, k, along=None):
    if along is not None: d = unit(V(along)); s = unit(np.cross(d, n) if abs(d @ n) < .95 else np.cross(d, V(.3, .8, .5))); return fit(c, [((q @ s) * k, (q @ d) * k) for q in p], (R.rand(), R.rand()))
    a = np.argmax(np.abs(n)); f = [(lambda q: (q[2] * -np.sign(n[0]), q[1])), (lambda q: (q[0], -q[2] * np.sign(n[1]))), (lambda q: (q[0] * np.sign(n[2]), q[1]))][a]; return fit(c, [V(f(q)) * k for q in p], (R.rand(), R.rand()))
def lowfirst(p, uv):
    """turns the corners so that the lower edge comes first"""
    i = min(range(4), key=lambda j: p[j][1] + p[(j + 1) % 4][1]); return [p[(i + j) % 4] for j in range(4)], [uv[(i + j) % 4] for j in range(4)]
def mesh(bm, c, col=W, kind=MATTE, k=10., along=None, tint=.05, skip=None, pick=None, join=.35):
    """the faces of a bmesh as quads. skip = a direction nobody sees; pick(middle, normal) -> another (cell, colour) or None"""
    bmesh.ops.recalc_face_normals(bm, faces=bm.faces[:]); bmesh.ops.triangulate(bm, faces=[f for f in bm.faces if len(f.verts) > 4]); bmesh.ops.join_triangles(bm, faces=[f for f in bm.faces if len(f.verts) == 3], angle_face_threshold=join, angle_shape_threshold=1.6, cmp_seam=False, cmp_sharp=False, cmp_uvs=False, cmp_vcols=False, cmp_materials=False)
    for f in bm.faces:
        p = [V(*v.co) for v in f.verts]; n = unit(V(*f.normal))
        if skip is not None and n @ V(skip) > .8: continue
        cc, tone = c, V(col); got = pick(sum(p) / len(p), n) if pick else None
        if got: cc, tone = got[0], V(got[1])
        uv = skin(p, n, cc, k, along)
        if len(p) == 3: p, uv = [*p, p[2]], [*uv, uv[2]]
        p, uv = lowfirst(p, uv); quad(p, uv, tone * (1 + (R.rand() - .5) * 2 * tint), kind)
    bm.free()
def hull(pts, c, *a, flat=.09, **q):
    bm = bmesh.new(); [bm.verts.new(tuple(p)) for p in pts]; r = bmesh.ops.convex_hull(bm, input=bm.verts[:]); bmesh.ops.delete(bm, geom=list({g for g in r["geom_interior"] + r["geom_unused"] if isinstance(g, bmesh.types.BMVert)}), context="VERTS")
    bmesh.ops.dissolve_limit(bm, angle_limit=flat, verts=bm.verts[:], edges=bm.edges[:]); mesh(bm, c, *a, **q)
def box(x0, x1, y0, y1, z0, z1, c, *a, b=0., **q):
    """a block, its edges taken off by b"""
    hull([(x, y, z) for X, Y, Z in (((b, b, 0), (b, 0, b), (0, b, b)) if b else ((0, 0, 0),)) for x in (x0 + X, x1 - X) for y in (y0 + Y, y1 - Y) for z in (z0 + Z, z1 - Z)], c, *a, **q)
def loft(rings, c, *a, caps=(True, True), closed=True, **q):
    bm = bmesh.new(); r = [[bm.verts.new(tuple(p)) for p in g] for g in rings]; n = len(r[0])
    for x, y in zip(r, r[1:]): [bm.faces.new((x[i], x[(i + 1) % n], y[(i + 1) % n], y[i])) for i in range(n if closed else n - 1)]
    if caps[0] and closed: bm.faces.new(r[0][::-1])
    if caps[1] and closed: bm.faces.new(r[-1])
    mesh(bm, c, *a, **q)
def path(rows, sides=6, turn=.5, side=(1, 0, 0)):
    """rings across a way: rows of (place, half width along `side`, half width across it)"""
    P = [V(r[0]) for r in rows]; out = []
    for i, (_, rx, ry) in enumerate(rows): d = unit(P[min(i + 1, len(P) - 1)] - P[max(i - 1, 0)]); x = V(side) - d * (V(side) @ d); x = unit(x) if np.linalg.norm(x) > .15 else unit(np.cross(d, V(0, .3, 1))); y = np.cross(d, x); out.append([P[i] + x * cos(T * (j + turn) / sides) * rx + y * sin(T * (j + turn) / sides) * ry for j in range(sides)])
    return out
def strip(rows, c, kind=LEAF, col=W, u=(0, 1), turn=False, back=False):
    """a cut-out band: rows of (one edge, other edge); the picture's length runs along it"""
    n = len(rows) - 1
    for i in range(n):
        a, b = rows[i], rows[i + 1]; u0, u1 = u[0] + (u[1] - u[0]) * i / n, u[0] + (u[1] - u[0]) * (i + 1) / n; k = cell(c, u0, 0, u1, 1); p, uv = [a[0], a[1], b[1], b[0]], ([k[0], k[3], k[2], k[1]] if not turn else cell(c, 0, u0, 1, u1)); c0 = col if np.ndim(col) == 1 else [col[0] + (col[1] - col[0]) * x for x in (i / n, i / n, (i + 1) / n, (i + 1) / n)]
        quad(p, uv, c0, kind)
def shift(n0, f):
    """moves everything built since face n0"""
    for i in range(n0, len(Q)): p, *r = Q[i]; Q[i] = ([V(f(x)) for x in p], *r)
def done(name, far=.6, low=.55): MODELS[name] = (list(Q), far, low); Q.clear(); globals().__setitem__("part", 0)
yaw = lambda p, a: V(p[0] * cos(a) + p[2] * sin(a), p[1], -p[0] * sin(a) + p[2] * cos(a))

# ================================================================== ONE BREATH, ONE CUT: the folding screen of one long night, eight panels of black lacquer, brocade and painted silk, 23.6 long; each panel is cut in two along one line that climbs over all of them (0.95 to 3.15)
PW, PH, PT = 2.95, 4.75, .07; cutline = lambda s: .95 + 2.2 * s / (8 * PW)
def panel(i):
    x, y, w, h = AT["screen"]; bm = bmesh.new(); uvl = bm.loops.layers.uv.new(); tag = bm.faces.layers.int.new()
    def f(pts, uv, t):
        g = bm.faces.new([bm.verts.new(p) for p in pts]); g[tag] = t
        for l, q in zip(g.loops, uv): l[uvl].uv = q
    e0, e1 = .10, .30                                                       # the lacquer frame, the brocade in it
    for s in (1, -1):
        z = PT * s; sd = lambda p, uv: (p, uv) if s > 0 else (p[::-1], uv[::-1]); rect = lambda x0, x1, y0, y1, d=0.: [(x0, y0, z + d * s), (x1, y0, z + d * s), (x1, y1, z + d * s), (x0, y1, z + d * s)]
        X = lambda u: x + w * (i + (u - e1) / (PW - 2 * e1)) / 8; Y = lambda v: y + h - h * (v - e1) / (PH - 2 * e1); f(*sd(rect(e1, PW - e1, e1, PH - e1, -.02), [(X(e1) + .1, Y(e1) - .1), (X(PW - e1) - .1, Y(e1) - .1), (X(PW - e1) - .1, Y(PH - e1) + .1), (X(e1) + .1, Y(PH - e1) + .1)]), 1)
        for a, b, c, d in ((e0, e1, e0, PH - e0), (PW - e1, PW - e0, e0, PH - e0), (e1, PW - e1, e0, e1), (e1, PW - e1, PH - e1, PH - e0)): sx, sy, *_ = AT["silk"]; f(*sd(rect(a, b, c, d, -.01), [(sx + 1 + (a * 11) % 40, sy + 1), (sx + 1 + (a * 11) % 40 + (b - a) * 12, sy + 1), (sx + 1 + (a * 11) % 40 + (b - a) * 12, sy + 15), (sx + 1 + (a * 11) % 40, sy + 15)]), 2)
        for a, b, c, d in ((0, e0, 0, PH), (PW - e0, PW, 0, PH), (e0, PW - e0, 0, e0), (e0, PW - e0, PH - e0, PH)): sx, sy, *_ = AT["blacklac"]; f(*sd(rect(a, b, c, d), [(sx + 2, sy + 1), (sx + 28, sy + 1), (sx + 28, sy + 12), (sx + 2, sy + 12)] if b - a > .5 else [(sx + 2, sy + 1), (sx + 2, sy + 12), (sx + 28, sy + 12), (sx + 28, sy + 1)]), 3)
        gx, gy, *_ = AT["gold"]
        for a, c in ((0, 0), (PW, 0), (0, PH), (PW, PH)): q = .34; A, B, C = (a, c), (a + (q if a == 0 else -q), c), (a, c + (q if c == 0 else -q)); p = [(*k, z + .012 * s) for k in (A, B, C)]; n = np.cross(V(p[1]) - V(p[0]), V(p[2]) - V(p[0])); p = p if n[2] * s > 0 else p[::-1]; f(p, [(gx + 2, gy + 2), (gx + 14, gy + 2), (gx + 2, gy + 14)], 4)
    sx, sy, *_ = AT["blacklac"]; k = [(sx + 2, sy + 1), (sx + 2, sy + 12), (sx + 28, sy + 12), (sx + 28, sy + 1)]
    f([(0, 0, -PT), (0, 0, PT), (0, PH, PT), (0, PH, -PT)], k, 3); f([(PW, 0, PT), (PW, 0, -PT), (PW, PH, -PT), (PW, PH, PT)], k, 3); f([(0, PH, PT), (PW, PH, PT), (PW, PH, -PT), (0, PH, -PT)], k, 3)
    y0, y1 = cutline(i * PW), cutline((i + 1) * PW); at = V(0, y0, 0); no = unit(V(-(y1 - y0), PW, 0))
    for name, inner in (("lo", True), ("hi", False)):
        b = bm.copy(); bmesh.ops.bisect_plane(b, geom=b.verts[:] + b.edges[:] + b.faces[:], plane_co=tuple(at), plane_no=tuple(no), clear_outer=inner, clear_inner=not inner); L, G = b.loops.layers.uv.verify(), b.faces.layers.int.verify(); G = b.faces.layers.int[0]
        for g in b.faces:
            p, uv = [V(*v.co) for v in g.verts], [tuple(l[L].uv) for l in g.loops]; t = g[G]
            if len(p) == 3: p, uv = [*p, p[2]], [*uv, uv[2]]
            if len(p) == 5: quad(*lowfirst([p[0], p[1], p[2], p[2]], [uv[0], uv[1], uv[2], uv[2]]), W, METAL if t == 4 else MATTE); p, uv = [p[0], p[2], p[3], p[4]], [uv[0], uv[2], uv[3], uv[4]]
            quad(*lowfirst(p, uv), W * (1.08 if t == 1 else 1), METAL if t == 4 else MATTE)
        s = 1 if inner else -1; c = [V(0, y0, PT * s), V(PW, y1, PT * s), V(PW, y1, -PT * s), V(0, y0, -PT * s)]; quad(c, cell("glow"), W); b.free(); done(f"screen_{name}{i}", .4, .75)
    bm.free()
for i in range(8): panel(i)

# ================================================================== HALF A MOON: a round red moon that is cut through its middle; y = away from the cut. And its broken-off chips
for s, name in ((1, "moon_hi"), (-1, "moon_lo")):
    g = lambda i, j: V(cos(T * j / 16) * cos(pi / 2 * i / 5), s * sin(pi / 2 * i / 5), sin(T * j / 16) * cos(pi / 2 * i / 5)); x, y, w, h = AT["moon"]
    def uv(p, d): p = unit(p); r = math.hypot(p[0], p[1]); q = math.acos(min(1, abs(p[2]))) / (pi / 2) * .49 / max(r, 1e-6); return (x + w * (.5 + p[0] * q), y + h * (.5 - p[1] * q))
    for i in range(5):
        for j in range(16):
            p = [g(i, j), g(i, j + 1), g(i + 1, j + 1), g(i + 1, j)] if s < 0 else [g(i, j + 1), g(i, j), g(i + 1, j), g(i + 1, j + 1)]; quad(*lowfirst(p, [uv(q, 0) for q in p]), W * 1.05)
    x2, y2, w2, h2 = AT["inside"]
    for j in range(8):                                                      # the cut: a round of glowing rings, laid as bands from edge to edge
        a = [g(0, j), g(0, j + 1), g(0, 15 - j), g(0, 16 - j)]; a = a if s > 0 else a[::-1]; n = np.cross(a[2] - a[0], a[3] - a[1]); a = a if n[1] * s < 0 else a[::-1]; quad(a, [(x2 + w2 * (.5 + .49 * q[0]), y2 + h2 * (.5 + .49 * q[2])) for q in a], W)
    done(name, .1, 1)

# ================================================================== their sword as it stands in the sheath: collar, guard, wound grip, cap. y = out of the sheath
loft(path([((0, 0, 0), .042, .030), ((0, .05, 0), .042, .030)], 6), "gold", W, METAL, k=20); loft([[(cos(T * j / 10) * r, y, sin(T * j / 10) * r * .86) for j in range(10)] for r, y in ((.115, .05), (.125, .062), (.115, .075))], "gold", W * .8, METAL, k=20)
loft([[(cos(T * j / 6) * .034, y, sin(T * j / 6) * .048) for j in range(6)] for y in (.075, .33, .60)], "grip", W, k=26, caps=(0, 0)); loft([[(cos(T * j / 6) * .040, y, sin(T * j / 6) * .054) for j in range(6)] for y in (.60, .66)], "gold", W, METAL, k=20); done("hilt", .08, .7)

# ================================================================== THE SHADOW DRAWS TOO: their own shadow as tall as a tower, from the waist up, in five pieces that move: trunk, head with the mask, upper arm, forearm with the hand, the blade
G0 = 10
def oval(y, rx, rz, z=0., n=12, square=.25, dip=0.):
    out = []
    for j in range(n): a = T * (j + .5) / n; c, s = cos(a), sin(a); k = 1 / max(abs(c), abs(s)) ** square; out.append((c * rx * k, y + dip * s, z + s * rz * k))
    return out
red = lambda y0, y1: (lambda m, n: ("robe", W) if y0 < m[1] < y1 else None)
loft([oval(-.6, 2.5, 1.9), oval(.7, 2.15, 1.6), oval(1.7, 1.75, 1.3), oval(3.2, 2.05, 1.45, .05), oval(4.7, 2.55, 1.5, .05), oval(5.45, 2.45, 1.25, 0), oval(6.0, 1.45, .95, 0), oval(6.35, .75, .7, .05)], "shade", W, k=9, along=(0, 1, 0), caps=(0, 1))
for y0, y1, r0, r1, z in ((1.25, 2.15, (1.93, 1.46), (1.84, 1.38), 0),): loft([oval(y0, *V(r0) * 1.05), oval(y1, *V(r1) * 1.05)], "scarf", W, k=9, caps=(0, 0))                                              # the red sash
part = 1
for s in (1, -1):                                                         # the collar: two pale bands that cross on the chest; shoulder folds
    f = [V(s * .62, 6.30, .52), V(s * .95, 5.55, 1.20), V(s * .45, 4.3, 1.72), V(-s * .45, 3.0, 1.66), V(-s * 1.0, 2.1, 1.42)]; z = .03 if s > 0 else .09
    for a, b in zip(f, f[1:]): w = V(.26, .05, 0); p = [b - w + (0, 0, z), b + w + (0, 0, z), a + w + (0, 0, z), a - w + (0, 0, z)]; quad(p, cell("bone", .1, .1, .5, .9), W)
    for a, b in zip(f, f[1:]): w0, w1 = V(s * .26, .05, .0), V(s * .60, .1, -.06); p = [b + w0, b + w1, a + w1, a + w0]; p = p if s > 0 else [p[1], p[0], p[3], p[2]]; quad([q + (0, 0, z + .02) for q in p], cell("throat"), W)
done("giant_trunk", 1.5, .55)
# the head: y 0 = the neck. Jaw, skull, the hair swept back into a tail of locks, the pale mask with its red eye before the face
loft([oval(-.35, .55, .55, 0, 10), oval(.35, .52, .55, .02, 10), oval(.75, .86, .92, .14, 10), oval(1.55, 1.02, 1.10, .08, 10), oval(2.25, .92, 1.0, 0, 10), oval(2.7, .45, .55, -.08, 10)], "hair", W, k=9, along=(0, 1, 0))
loft([oval(1.86, 1.06, 1.14, .06, 10), oval(2.10, 1.04, 1.11, .04, 10)], "scarf", W, k=9, caps=(0, 0)); part = 1
LOCK = lambda a, b, c, d, r: loft(path([(a, r, r * .8), (b, r * 1.15, r * .8), (c, r * .8, r * .55), (d, .03, .03)], 5), "hair", W * 1.25, k=9, along=(0, 1, -.6))
hull([(x, y, z) for x in (-.26, .26) for y, z in ((2.5, -.1), (2.5, -.6), (3.0, -.2), (3.0, -.66))], "scarf", W, k=9)
for a, b, c, d, r in (((0, 2.9, -.42), (.1, 3.75, -.9), (.25, 4.05, -1.9), (.3, 3.55, -2.9), .34), ((-.1, 2.9, -.45), (-.5, 3.5, -1.1), (-.8, 3.3, -2.0), (-1.0, 2.5, -2.7), .28), ((.12, 2.9, -.45), (.6, 3.35, -1.0), (.95, 3.0, -1.7), (1.25, 2.2, -2.2), .26), ((0, 2.95, -.4), (-.15, 3.9, -.5), (-.3, 4.35, -1.1), (-.35, 4.5, -1.8), .2), ((.2, 3.0, -.3), (.45, 3.7, -.35), (.6, 4.0, -.7), (.7, 4.05, -1.2), .15)): LOCK(a, b, c, d, r)
for s in (1, -1):
    loft(path([((s * .80, 2.0, .62), .20, .13), ((s * 1.10, 1.2, .72), .20, .11), ((s * 1.05, .3, .62), .13, .08), ((s * .98, -.35, .5), .03, .03)], 5), "hair", W * 1.25, k=9, along=(0, 1, 0)); loft(path([((s * .15, 2.55, .72), .20, .10), ((s * .42, 2.2, 1.20), .18, .08), ((s * .62, 1.72, 1.30), .03, .03)], 4), "hair", W * 1.25, k=9, along=(0, 1, 0))
part = 2; m0 = len(Q)                                                     # the mask: brow, cheeks, nose, teeth, one horn whole and one broken
face = [[(-.62, 1.95), (0, 2.02), (.62, 1.95)], [(-.86, 1.62), (0, 1.60), (.86, 1.62)], [(-.88, 1.22), (0, 1.25), (.88, 1.22)], [(-.74, .82), (0, .86), (.74, .82)], [(-.50, .42), (0, .36), (.50, .42)]]; dz = lambda x, y: 1.52 - .62 * (abs(x) / .9) ** 2 - .22 * abs(y - 1.25) + (.10 if abs(x) < .1 and .9 < y < 1.7 else 0)
for a, b in zip(face, face[1:]):
    for i in range(2): p = [V(*b[i], dz(*b[i])), V(*b[i + 1], dz(*b[i + 1])), V(*a[i + 1], dz(*a[i + 1])), V(*a[i], dz(*a[i]))]; quad(p, skin(p, V(0, 0, 1), "bone", 22), W)
for s in (1, -1):
    hull([V(s * x, y, z) for x, y, z in ((.05, 1.60, 1.60), (.05, 1.82, 1.58), (.78, 1.92, 1.12), (.80, 1.74, 1.14), (.40, 1.62, 1.62), (.42, 1.84, 1.56), (.1, 1.7, 1.45), (.7, 1.8, 1.0))], "bone", W * 1.05, k=22)                      # the brow
    c = V(s * .40, 1.40, 1.44); e = [c + V(s * -.24, -.10, .07), c + V(s * .28, -.02, -.12), c + V(s * .26, .16, -.12), c + V(s * -.20, .08, .06)]; e = e if s > 0 else [e[1], e[0], e[3], e[2]]; quad(e, cell("eye", .2, .2, .8, .8) if s > 0 else cell("dark"), W, GLOW if False else GEM if s > 0 else MATTE)
    loft(path([((s * .52, 1.90, 1.12), .16, .15), ((s * .72, 2.35, 1.22), .13, .12), ((s * .78, 2.95, 1.05), .02, .02)] if s > 0 else [((s * .52, 1.90, 1.12), .16, .15), ((s * .66, 2.28, 1.20), .12, .11)], 5), "fang", W, k=14, along=(0, 1, 0))
    for x, l in ((.12, .16), (.30, .30), (.46, .18)): hull([(s * (x - .07), .66, 1.44 - x * .25), (s * (x + .07), .66, 1.42 - x * .25), (s * x, .66, 1.32 - x * .25), (s * x, .66 - l, 1.46 - x * .25)], "fang", W, k=14)
hull([(x, y, z) for x, y, z in ((-.5, .70, 1.38), (.5, .70, 1.38), (-.5, .60, 1.40), (.5, .60, 1.40), (0, .70, 1.60), (0, .60, 1.58))], "throat", W, k=12); hull([(-.13, 1.02, 1.5), (.13, 1.02, 1.5), (0, 1.0, 1.74), (0, 1.55, 1.58), (-.07, 1.5, 1.45), (.07, 1.5, 1.45)], "bone", W * 1.05, k=22)
done("giant_head", .7, .55)
# the arms: y 0 = the joint, the arm hangs down along -y
loft([oval(.35, .62, .62, 0, 8), oval(.05, .86, .84, 0, 8), oval(-1.0, .80, .78, 0, 8), oval(-2.25, .74, .72, 0, 8)], "shade", W, k=9, along=(0, 1, 0)); done("giant_arm", 1.2, .6)
loft([oval(.15, .74, .74, 0, 8), oval(-.7, .84, .88, -.1, 8), oval(-1.45, 1.05, 1.25, -.35, 8)], "shade", W, k=9, along=(0, 1, 0), caps=(1, 0)); loft([oval(-1.45, 1.08, 1.28, -.35, 8), oval(-1.62, 1.10, 1.32, -.37, 8)], "scarf", W, k=9); loft([oval(-1.3, .36, .36, 0, 6), oval(-2.0, .32, .34, 0, 6)], "skin", W, k=9)
part = 1; hull([(x, y, z) for x in (-.24, .24) for y, z in ((-1.95, -.3), (-1.95, .34), (-2.55, -.34), (-2.6, .32))], "skin", W, k=9)
for i in range(4): hull([(x, y, z) for x in (-.36, .36) for y in (-2.02 - .15 * i, -2.15 - .15 * i) for z in (.28, .52)], "skin", W * 1.3, k=9)
done("giant_fore", .9, .6)
# the blade of the shadow: y 0 = the middle of the grip, up along the steel, the edge looks to +z. A slow curve, 9 long
BY = [.45, 1.6, 3.0, 4.6, 6.2, 7.6, 8.4, 9.0]; back = lambda y: -.030 * (y ** 2) * .28; wide = [.40, .40, .38, .37, .35, .32, .26, .02]; x, y_, w, h = AT["steel"]
for (a, wa), (b, wb) in zip(zip(BY, wide), list(zip(BY, wide))[1:]):
    for s in (1, -1):
        u0, u1 = x + .3 + (w - .6) * (a / 9), x + .3 + (w - .6) * (b / 9); r = lambda y, f, t: V(t * s, y, back(y) + f); A = [r(a, 0, .05), r(a, wa * .55, .085), r(a, wa * 1.6, 0)]; B = [r(b, 0, .05), r(b, wb * .55, .085), r(b, wb * 1.6, 0)]; vs = (y_ + .3, y_ + 5, y_ + h - .3)
        for j in range(2): p, uv = [A[j], A[j + 1], B[j + 1], B[j]], [(u0, vs[j]), (u0, vs[j + 1]), (u1, vs[j + 1]), (u1, vs[j])]; p, uv = (p, uv) if s < 0 else ([p[1], p[0], p[3], p[2]], [uv[1], uv[0], uv[3], uv[2]]); quad(p, uv, W, METAL)
loft([[(cos(T * j / 10) * r, y, sin(T * j / 10) * r * 1.15 + .1) for j in range(10)] for r, y in ((.42, .32), (.46, .38), (.42, .45))], "gold", W, METAL, k=12); loft([[(cos(T * j / 6) * .13, y, sin(T * j / 6) * .19) for j in range(6)] for y in (-1.5, -.6, .32)], "grip", W, k=9); done("giant_blade", .3, .8)

# ================================================================== THOUSAND GATES: a gate of old red lacquer: round posts that lean in, black feet, a tie beam, a double lintel that rises at its ends with a black roof, a tablet; and the first one, with four small posts before and behind, a straw rope and white paper
def gate(first):
    global part
    H, X = 4.1, 1.62
    for s in (1, -1):
        loft([[(s * (X - .06 * y) + cos(T * (j + .5) / 7) * r, y, sin(T * (j + .5) / 7) * r) for j in range(7)] for y, r in ((.62, .215), (2.3, .20), (H, .185))], "redlac", W, k=11, along=(0, 1, 0), caps=(0, 0)); loft([[(s * (X - .06 * y) + cos(T * (j + .5) / 7) * r, y, sin(T * (j + .5) / 7) * r) for j in range(7)] for y, r in ((0, .27), (.62, .25))], "blacklac", W, k=16, caps=(0, 1))
        if first:
            for z in (.95, -.95):
                loft([[(s * X + cos(T * (j + .5) / 5) * .12, y, z + sin(T * (j + .5) / 5) * .12) for j in range(5)] for y in (0, 2.5)], "redlac", W, k=11, along=(0, 1, 0), caps=(0, 0)); hull([(s * X + a, y, z + b) for a, y, b in ((-.26, 2.5, -.26), (.26, 2.5, -.26), (-.26, 2.5, .26), (.26, 2.5, .26), (0, 2.78, 0))], "blacklac", W, k=16)
            for y in (.95, 2.0): box(s * X - .06, s * X + .06, y, y + .2, -1.25, 1.25, "redlac", W * .95, k=11, along=(0, 0, 1))
    part = 1; box(-1.95, 1.95, 2.92, 3.22, -.11, .11, "redlac", W, k=11, along=(1, 0, 0)); part = 2
    def lintel(y, h, d, out, lift, c, k=11, tone=W):                      # one beam in four lengths, its ends swing up
        xs = [-out, -out * .55, 0, out * .55, out]; up = [lift, lift * .22, 0, lift * .22, lift]; loft([[(a, y + u, -d), (a, y + u, d), (a, y + u + h, d), (a, y + u + h, -d)] for a, u in zip(xs, up)], c, tone, k=k, along=(1, 0, 0), join=0)
    lintel(H - .16, .26, .15, 2.05, .13, "redlac"); lintel(H + .10, .22, .21, 2.35, .24, "redlac", tone=W * 1.08); lintel(H + .32, .15, .32, 2.55, .34, "blacklac", 16)
    box(-.24, .24, 3.24, 3.94, -.14, .14, "blacklac", W, k=16)
    for s in (1, -1): quad([(-.17 * s, 3.31, .145 * s), (.17 * s, 3.31, .145 * s), (.17 * s, 3.87, .145 * s), (-.17 * s, 3.87, .145 * s)], cell("seal", .08, .1, .92, .9), W)
    if first:
        n = 8; P = [V(-1.42 + 2.84 * i / n, 2.90 - .42 * sin(pi * i / n), 0) for i in range(n + 1)]; loft(path([(p, .05 + .07 * sin(pi * i / n), .05 + .07 * sin(pi * i / n)) for i, p in enumerate(P)], 6, side=(0, 0, 1)), "rope", W, k=14, along=(1, 0, 0))
        for i in (1, 3, 5, 7): p = P[i]; quad([p + (-.17, -.88, .03), p + (.17, -.88, .03), p + (.17, -.06, .03), p + (-.17, -.06, .03)], cell("shide"), W, LEAF)
    done("gate_first" if first else "gate", .6, .55)
gate(False); gate(True)
box(-.085, .085, -.26, .30, -.075, .075, "rope", W * .95, k=22, b=.015, along=(0, 1, 0)); box(-.088, .088, -.10, -.04, -.078, .078, "redlac", W, k=11); done("clapper", .2, .7)       # one of the two sticks that are struck

# ================================================================== TALL GRASS: three tufts of black pampas stalks with long blades (y 0 = the ground), and the plume that sits on a stalk (y 0 = its root)
PL = []
for v in range(3):
    q = np.random.RandomState(40 + v); tops = []
    for i in range(3):
        a = T * (i + q.rand() * .5) / 3; foot = V(cos(a), 0, sin(a)) * .16; h = (2.7, 2.1, 3.1)[(i + v) % 3]; lean = V(cos(a), 0, sin(a)) * (.34 + .22 * q.rand()); P = [foot + lean * (k * k) + V(0, h * k, 0) for k in (0, .5, 1)]; tops.append((P[2], unit(P[2] - P[1]), a))
        for e in (0, 1): d = V(cos(a + 1.57 * e), 0, sin(a + 1.57 * e)) * .038; [quad([p - d, p + d, r + d * .8, r - d * .8], cell("stalk", .05, .5 * j, .95, .5 * j + .5), W, LEAF) for j, (p, r) in enumerate(zip(P, P[1:]))]
        b = a + 1 + q.rand(); o, s = V(cos(b), 0, sin(b)), V(-sin(b), 0, cos(b)) * .075; l = 1.2 + .7 * q.rand(); pts = [foot, foot + o * .35 * l + (0, .95 * l, 0), foot + o * .85 * l + (0, 1.25 * l, 0), foot + o * 1.3 * l + (0, 1.0 * l, 0)]; strip([(p - s, p + s) for p in pts], "blade")
    done(f"tuft{v}", .3, .6)
    for p, d, a in tops:                                                    # their plumes, as a thing of their own: the wind takes them
        o = V(cos(a), 0, sin(a))
        for e in (0, 1): s = V(cos(a + 1.57 * e), 0, sin(a + 1.57 * e)) * .36; strip([(p + d * y + o * z - s * w, p + d * y + o * z + s * w) for y, w, z in ((-.05, .8, 0), (.85, 1, .10), (1.75, .9, .62))], "plume")
    done(f"plumes{v}", .2, .85)

# ================================================================== THE SHADOW LEAVES FIRST: a thin black figure of them, made of pieces that run: trunk with skirts, head with tail, arm, sword arm, leg
F = lambda y, rx, rz, z=0., n=8: oval(y, rx, rz, z, n, .2)
loft([F(.62, .40, .34, -.06), F(.95, .30, .22), F(1.30, .30, .20), F(1.62, .40, .21), F(1.78, .20, .15), F(1.88, .10, .10)], "shade", W, k=16, along=(0, 1, 0), caps=(1, 1)); loft([F(.98, .325, .245), F(1.12, .315, .235)], "scarf", W, k=14, caps=(0, 0))
for s, l in ((1, .75), (-1, .95)): loft(path([((s * .16, 1.02, -.18), .12, .03), ((s * .20, .72, -.55), .15, .03), ((s * .24, .62, -.55 - .5 * l), .11, .02), ((s * .3, .66, -.55 - l), .01, .01)], 4), "scarf", W, k=14, along=(0, 0, 1))
done("shade_body", .3, .7)
loft([F(0, .10, .11), F(.08, .20, .23, .02), F(.30, .235, .26, .0), F(.50, .17, .2, -.02), F(.56, .06, .08, -.03)], "hair", W, k=16, along=(0, 1, 0)); loft([F(.33, .245, .27, 0), F(.40, .235, .26, 0)], "scarf", W, k=14, caps=(0, 0))
for a, b, c, r in (((0, .52, -.06), (.02, .80, -.34), (.06, .70, -.92), .10), ((-.03, .5, -.08), (-.14, .68, -.36), (-.30, .48, -.80), .08), ((.03, .5, -.08), (.16, .62, -.34), (.30, .38, -.70), .08), ((0, .5, -.02), (-.04, .86, -.14), (-.08, .98, -.5), .06)): loft(path([(a, r, r * .8), (b, r, r * .7), (c, .012, .012)], 4), "hair", W * 1.3, k=16)
for s in (1, -1): quad([V(s * .10 - .055, .20, .272), V(s * .10 + .055, .22 if s > 0 else .20, .268), V(s * .10 + .055, .275 if s > 0 else .25, .262), V(s * .10 - .055, .25 if s > 0 else .275, .262)], cell("eye", .2, .2, .8, .8), W, GEM)
done("shade_head", .2, .75)
loft([F(.08, .10, .11, 0, 6), F(-.28, .10, .11, 0, 6), F(-.56, .15, .19, -.05, 6)], "shade", W, k=16, along=(0, 1, 0), caps=(1, 1)); loft([F(-.52, .05, .05, 0, 5), F(-.74, .055, .06, 0, 5)], "skin", W * 1.4, k=16); done("shade_arm", .2, .8)
K = lambda y: -.055 * y * y                                              # the sword: y 0 = the fist, up along the blade, edge to +z
for (a, wa), (b, wb) in zip(((.10, .062), (.6, .060), (1.1, .056), (1.45, .045)), ((.6, .060), (1.1, .056), (1.45, .045), (1.66, .004))):
    for s in (1, -1): p = [V(0, a, K(a) - wa * .5), V(0, a, K(a) + wa), V(0, b, K(b) + wb), V(0, b, K(b) - wb * .5)]; uv = [(x + 1 + 60 * a / 1.66, y_ + .4), (x + 1 + 60 * a / 1.66, y_ + h - .4), (x + 1 + 60 * b / 1.66, y_ + h - .4), (x + 1 + 60 * b / 1.66, y_ + .4)]; p = [q + (.010 * s, 0, 0) for q in p]; p, uv = (p, uv) if s < 0 else ([p[1], p[0], p[3], p[2]], [uv[1], uv[0], uv[3], uv[2]]); quad(p, uv, W, METAL)
loft([[(cos(T * j / 8) * r, y, sin(T * j / 8) * r) for j in range(8)] for r, y in ((.09, .07), (.09, .10))], "gold", W, METAL, k=20); loft([[(cos(T * j / 5) * .028, y, sin(T * j / 5) * .036) for j in range(5)] for y in (-.26, .07)], "grip", W, k=26); done("shade_sword", .1, .85)
loft([F(.05, .15, .17, 0, 6), F(-.34, .17, .19, 0, 6), F(-.62, .20, .24, -.02, 6)], "robe", W, k=16, caps=(1, 1)); loft([F(-.60, .06, .07, 0, 5), F(-.80, .055, .065, 0, 5)], "skin", W, k=16); box(-.07, .07, -.88, -.78, -.10, .20, "rope", W, k=16); done("shade_leg", .2, .8)

# ================================================================== THE MASK MENDS: a demon mask as high as a door, really bent from one sheet (a grid of heights), broken into shards; its horns, brows, fangs, eyes, and a jaw of its own. y 0 = its chin line, 0..2.7, the front looks along +z
def depth(x, y):
    """how far the face stands out at a place: brow, eye hollows, cheekbones, nose, muzzle"""
    b = lambda cx, cy, rx, ry, d: d * math.exp(-((x - cx) / rx) ** 2 - ((y - cy) / ry) ** 2); s = abs(x); q = .62 * math.sqrt(max(0, 1 - (s / 1.18) ** 2.3)) + .06 - .10 * ((y - 1.35) / 1.35) ** 2
    q += .46 * math.exp(-(x / .14) ** 2) * max(0, min(1, (1.75 - y) / .75)) * (1 if y > 1.0 else max(0, 1 - (1.0 - y) / .10)); q += b(0, 1.02, .30, .12, .10); q += .32 * math.exp(-((s - .52) / .36) ** 2 - ((y - 1.83 - .28 * (s - .5)) / .16) ** 2); q -= .42 * math.exp(-((s - .47) / .24) ** 2 - ((y - 1.50 - .12 * (s - .45)) / .15) ** 2)
    q += .30 * math.exp(-((s - .66) / .24) ** 2 - ((y - 1.13) / .19) ** 2); q += .16 * math.exp(-((s - .20) / .30) ** 2 - ((y - .74) / .14) ** 2); q += .10 * math.exp(-(x / .10) ** 2) * (1 if y > 1.85 else 0); return q
rim = lambda y: 1.14 * math.sqrt(max(.02, 1 - (abs(y - 1.62) / 1.24) ** 2.4)) if y > 1.62 else 1.14 - .34 * ((1.62 - y) / 1.08) ** 1.7
YS = [.58, .72, .88, 1.02, 1.16, 1.32, 1.46, 1.58, 1.72, 1.86, 2.02, 2.24, 2.50, 2.78]; XS = [-1, -.80, -.60, -.42, -.24, -.10, 0, .10, .24, .42, .60, .80, 1]
jag = np.random.RandomState(12).rand(20, 20, 2) - .5
def pt(i, j):
    e = 1 if 0 < i < len(YS) - 1 and 0 < j < len(XS) - 1 and j != 6 and not (4 <= i <= 8 and abs(XS[j]) in (.24, .42, .60)) else 0; y = YS[i] + jag[i, j, 0] * .11 * e; x = XS[j] * rim(y) + jag[i, j, 1] * .15 * e; return V(x, y, depth(x, y))
def paint_(p):
    """the painted shade of the mask: dark round the eyes and under brow, nose and cheek, red strokes over brow and cheek"""
    s, y = abs(p[0]), p[1]; g = lambda cx, cy, rx, ry: math.exp(-((s - cx) / rx) ** 2 - ((y - cy - .12 * (s - .45) * (cy > 1.3)) / ry) ** 2); d = min(1, 1.25 * g(.47, 1.50, .34, .17) + .55 * g(.34, .98, .13, .09) + .7 * g(0, .60, .55, .06) + .5 * g(.95, .8, .16, .5)); r = min(1, 1.1 * g(.0, 2.22, .10, .30) + 1.1 * g(.80, 1.02, .09, .26) + .9 * g(.42, 1.98, .34, .05)); c = V(1, 1, 1) * (1 - d) + V(.26, .07, .09) * d; return c * (1 - r) + V(.80, .10, .10) * r
SEED = [(-.62, 2.35), (.10, 2.45), (.72, 2.2), (-.75, 1.62), (-.1, 1.75), (.62, 1.55), (-.55, .95), (.08, .98), (.72, .92)]; SH = {k: [] for k in range(9)}
q = np.random.RandomState(3); eye_ = lambda p: abs(abs(p[0]) - .47) < .22 and abs(p[1] - 1.50 - .12 * (abs(p[0]) - .45)) < .085
for i in range(len(YS) - 1):
    for j in range(len(XS) - 1): p = [pt(i, j), pt(i, j + 1), pt(i + 1, j + 1), pt(i + 1, j)]; c = sum(p) / 4; SH[min(range(9), key=lambda k: math.hypot(c[0] - SEED[k][0], (c[1] - SEED[k][1]) * 1.1))].append((i, j, p, c))
for k, faces in SH.items():
    own = {(i, j) for i, j, *_ in faces}; o = V(*SEED[k], 0); o = sum(f[3] for f in faces) / len(faces)
    for i, j, p, c in faces:
        n = unit(np.cross(p[2] - p[0], p[3] - p[1])); b = [x - V(0, 0, .11) - n * .02 for x in p]; e = eye_(c); quad(p, cell("eye", .25, .3, .75, .7) if e and c[0] > 0 else cell("dark") if e else skin(p, n, "bone", 17), W if e else [paint_(q_) for q_ in p], GEM if e and c[0] > 0 else MATTE); quad([b[1], b[0], b[3], b[2]], skin(b, -n, "throat", 7), W)
        for di, dj, a, d in ((-1, 0, 0, 1), (0, 1, 1, 2), (1, 0, 2, 3), (0, -1, 3, 0)):                                              # the broken edge is mended with gold: a raised vein along it, and the edge itself
            if (i + di, j + dj) in own: continue
            e0, e1 = p[a], p[d]; outer = not (0 <= i + di < len(YS) - 1 and 0 <= j + dj < len(XS) - 1)
            f, uv = lowfirst([b[a], b[d], e1, e0][::-1] if False else [e1, e0, b[a], b[d]], cell("bone", 0, 0, .3, .2) if outer else cell("gold")); quad(f, uv, W, MATTE if outer else METAL)
            if not outer and (di, dj) in ((-1, 0), (0, 1)): t = unit(e1 - e0); s = np.cross(n, t) * .030; l = n * .035; m_ = (e0 + e1) / 2; f, uv = lowfirst([e0 - s + n * .004, e1 - s + n * .004, e1 + l, e0 + l], cell("gold", 0, .3, 1, 1)); quad(f, uv, W, METAL); f, uv = lowfirst([e0 + l, e1 + l, e1 + s + n * .004, e0 + s + n * .004], cell("gold", 0, 0, 1, .7)); quad(f, uv, W, METAL)
    if k in (0, 2):                                                       # horns: they swing out and up
        s = 1 if k == 2 else -1; loft(path([((s * .60, 2.22, .52), .20, .18), ((s * .84, 2.62, .66), .165, .15), ((s * 1.02, 3.08, .60), .11, .10), ((s * .98, 3.62, .36), .012, .012)], 6), "fang", W * 1.02, k=15, along=(0, 1, 0)); loft(path([((s * .59, 2.18, .50), .23, .21), ((s * .64, 2.30, .55), .22, .20)], 6), "gold", W, METAL, k=14)
    if k in (3, 5, 4): pass
    done(f"mask{k}", .35, .6)
for s in (1, -1):                                                          # the brows, thick and angry, that can frown
    hull([V(s * x, y, z) for x, y, z in ((.08, -.07, .10), (.08, .08, .06), (.42, .02, .17), (.44, .20, .12), (.92, .30, -.12), (.96, .44, -.16), (.1, 0, -.05), (.9, .33, -.25), (.42, .1, -.02))], "hair", W * 1.5, k=17); done("mask_brow_l" if s > 0 else "mask_brow_r", .1, .9)
# the jaw: y 0 = its hinge line; lower lip, chin with a tuft of beard, tongue red, five teeth up, and the upper fangs belong to the face
J = lambda x, y, z: V(x, y, z); arch = [(-.80, .20), (-.58, .50), (-.25, .72), (.25, .72), (.58, .50), (.80, .20)]
for (x0, z0), (x1, z1) in zip(arch, arch[1:]):
    a, b, c_, d = J(x0 * .74, -.52, z0 * .82), J(x1 * .74, -.52, z1 * .82), J(x1, -.02, z1), J(x0, -.02, z0); quad([a, b, c_, d], skin([a, b, c_, d], V(0, 0, 1), "bone", 17), W); i = V(0, 0, -.16); k_ = [d, c_, c_ * V(.84, 1, .80), d * V(.84, 1, .80)]; quad(k_, cell("throat"), W * 1.4); f = [b * V(.84, 1, .8), a * V(.84, 1, .8), k_[3], k_[2]]; quad(f, cell("throat"), W); quad([a * V(.84, 1, .8), b * V(.84, 1, .8), b, a], cell("bone", 0, 0, .5, .3), W * .7)
for x, l, z in ((-.56, .30, .46), (-.26, .16, .64), (0, .14, .68), (.26, .16, .64), (.56, .30, .46)): hull([(x - .08, -.04, z), (x + .08, -.04, z), (x, -.04, z - .13), (x, l, z + .02)], "fang", W, k=14)
for x in (-.12, .10): loft(path([((x, -.46, .56), .13, .10), ((x * 1.6, -.80, .60), .09, .07), ((x * 2.2, -1.12, .46), .01, .01)], 5), "hair", W * 1.5, k=14, along=(0, 1, 0))
hull([(x, y, z) for x, y, z in ((-.28, -.18, .1), (.28, -.18, .1), (-.24, -.10, .56), (.24, -.10, .56), (0, -.02, .4), (0, -.3, .3))], "petal", V(.9, .6, .6), k=8); done("mask_jaw", .3, .65)
for s in (1, -1):
    for x, l, z in ((.60, .42, .50), (.30, .20, .66), (.08, .15, .72)): hull([(s * x - .09, .02, z), (s * x + .09, .02, z), (s * x, .02, z - .14), (s * x * .98, -l, z + .05)], "fang", W, k=14)
done("mask_teeth", .1, .9)

# ================================================================== FIVE CUTS, ONE SOUND: five strokes of a broad brush, each written differently: a thick band bent through the air (its middle lies at 0, about 2.6 long). And the seal stone that stamps them: soapstone, a small crouching hare as its handle
STROKES = [[(-1.3, .62, -.15), (-.7, .52, .12), (0, .10, .22), (.7, -.42, .10), (1.3, -.98, -.2)], [(.25, 1.35, -.1), (-.05, .75, .15), (-.10, 0, .22), (.05, -.65, .1), (.55, -1.0, -.02), (.95, -.72, -.12)], [(1.15, .95, -.2), (.60, .72, .08), (.02, .18, .22), (-.42, -.50, .12), (-1.05, -1.05, -.2)], [(-1.2, .05, -.1), (-.62, .62, .1), (.15, .72, .2), (.70, .15, .18), (.28, -.55, .1), (-.55, -.85, -.1)], [(-1.35, -.55, -.2), (-.8, -.15, .05), (-.1, .10, .22), (.6, .32, .12), (1.25, .92, -.15)]]
def smoothway(P, n):
    P = [V(p) for p in P]; P = [2 * P[0] - P[1], *P, 2 * P[-1] - P[-2]]; out = []
    for i in range(n + 1): u = i / n * (len(P) - 3); k = min(int(u), len(P) - 4); f = u - k; a, b, c, d = P[k:k + 4]; out.append(.5 * (2 * b + (c - a) * f + (2 * a - 5 * b + 4 * c - d) * f * f + (3 * b - a - 3 * c + d) * f ** 3))
    return out
for i, S in enumerate(STROKES):
    P = smoothway(S, 9); rows = []; x, y_, w, h = AT["stroke" if i % 2 == 0 else "stroke2"]
    for k, p in enumerate(P): t = unit(P[min(9, k + 1)] - P[max(0, k - 1)]); s = unit(np.cross(V(0, 0, 1), t)); u = k / 9; rows.append((p, s, (.30, .40, .44, .43, .40, .37, .34, .30, .26, .20)[k], .10 * (1 - u * .8)))
    for k in range(9):
        (p, s, a, d), (r, t, b, e) = rows[k], rows[k + 1]; U = lambda j: x + .3 + (w - .6) * j / 9
        for z in (1, -1):
            for m0, m1 in ((-1, 0), (0, 1)):
                at = lambda p, s, a, d, m: p + s * a * m + V(0, 0, z * d * (1 if m == 0 else .12)); f = [at(p, s, a, d, m0), at(r, t, b, e, m0), at(r, t, b, e, m1), at(p, s, a, d, m1)]; g = lambda j, m: (U(j), y_ + .3 + (h - .6) * (.5 - .5 * m)); uv = [g(k, m0), g(k + 1, m0), g(k + 1, m1), g(k, m1)]
                f, uv = (f, uv) if z > 0 else (f[::-1], uv[::-1]); quad(*lowfirst(f, uv), W, LEAF + FRONT)
    done(f"stroke{i}", .1, .95)
box(-.30, .30, .0, .62, -.30, .30, "stone", W, k=22, b=.05); quad([(-.26, .0, -.26), (.26, .0, -.26), (.26, .0, .26), (-.26, .0, .26)], cell("seal"), W); part = 1
E_ = lambda c, r, n=10: [V(c) + V(cos(i * 2.39996) * math.sqrt(1 - u * u), u, sin(i * 2.39996) * math.sqrt(1 - u * u)) * V(r) for i in range(n) for u in [1 - 2 * (i + .5) / n]]
hull(E_((0, .78, -.04), (.19, .18, .25), 12), "stone", W * .92, k=22); hull(E_((0, .95, .19), (.12, .11, .14), 10), "stone", W, k=22)
for s in (1, -1): loft(path([((s * .06, 1.02, .16), .045, .03), ((s * .09, 1.16, .02), .05, .03), ((s * .10, 1.22, -.14), .01, .01)], 4), "stone", W, k=22)
loft(path([((0, .66, .33), .02, .02), ((.06, .52, .36), .02, .02), ((.05, .30, .36), .02, .02), ((.08, .16, .35), .045, .045), ((.09, .0, .35), .06, .06)], 4), "petal", V(1, .8, .8), k=16); done("hanko", .2, .6)

# ================================================================== BAMBOO WAITS: a cane with its knots, cut at a slant: the stump, the long top with its twigs and leaves (y 0 = the cut), a shoot that breaks the ground
def cane(y0, y1, r0, r1, sides=6, low=None, high=None, seg=.92):
    ys = [y0]; k = math.floor(y0 / seg) + 1
    while k * seg < y1 - .05: ys.append(k * seg); k += 1
    ys.append(y1); x, y, w, h = AT["bamboo"]; r = lambda y: mix(r0, r1, (y - y0) / (y1 - y0))
    for a, b in zip(ys, ys[1:]):
        for j in range(sides):
            g = lambda j_, yy: V(cos(T * j_ / sides) * r(yy), yy, sin(T * j_ / sides) * r(yy)); v0 = 1 - (a / seg - math.floor(a / seg + 1e-6)); v1 = 1 - (b / seg - math.floor(a / seg + 1e-6)); p = [g(j + 1, a), g(j, a), g(j, b), g(j + 1, b)]
            for q in p:
                if low is not None and abs(q[1] - y0) < 1e-6: q[1] += low * q[0]
                if high is not None and abs(q[1] - y1) < 1e-6: q[1] += high * q[0]
            u0 = x + .2 + 5.2 * (j % 3); quad(p, [(u0 + 5, y + h * v0 - .2 + 0 * u0), (u0, y + h * v0 - .2), (u0, y + h * v1 + .2), (u0 + 5, y + h * v1 + .2)], W, METAL)
SL = .75
for v in range(2):
    q = np.random.RandomState(60 + v); cane(0, .95 + .1 * v, .135, .13, high=SL); y = .95 + .1 * v; c = [V(cos(T * j / 6) * .13, y + SL * cos(T * j / 6) * .13, sin(T * j / 6) * .13) for j in range(6)]; [quad(f[::-1], [(176 + 8 + p[0] * 58, 8 + p[2] * 58) for p in f[::-1]], W * 1.1) for f in ([c[0], c[1], c[4], c[5]], [c[1], c[2], c[3], c[4]])]; done(f"cane_lo{v}", .3, .6)
    y0 = .95 + .1 * v; H = 4.9 + .5 * v; cane(y0, H, .13, .055, low=SL); f = [V(cos(T * j / 6) * .13, y0 + SL * cos(T * j / 6) * .13, sin(T * j / 6) * .13) for j in range(6)]; [quad(k, [(184 + p[0] * 58, 8 + p[2] * 58) for p in k], W * 1.1) for k in ([f[0], f[1], f[4], f[5]], [f[1], f[2], f[3], f[4]])]; part = 1
    for i, yy in enumerate((2.2, 3.0, 3.7, 4.3, 4.8)):
        a = i * 2.4 + v; o = V(cos(a), 0, sin(a)); r0 = V(0, yy, 0); tip = r0 + o * .55 + (0, .28, 0); 
        for j in range(3): b = a + (j - 1) * .75; d = V(cos(b), -.35 - .25 * q.rand(), sin(b)); s = unit(np.cross(d, V(0, 1, 0))) * .13; l = .75 + .25 * q.rand(); st = r0 + o * (.18 + .12 * j) + (0, .12 * j, 0); strip([(st - s, st + s), (st + d * l * .5 + V(0, .16, 0) - s, st + d * l * .5 + V(0, .16, 0) + s), (st + d * l - s * .9, st + d * l + s * .9)], "leaf", turn=True)
    shift(0, lambda p: p - V(0, y0, 0)); done(f"cane_hi{v}", .5, .6)
for i in range(3): r = (.16, .13, .08)[i]; y = .28 * i; loft([[(cos(T * (j + .5 * i) / 5) * r, y, sin(T * (j + .5 * i) / 5) * r) for j in range(5)], [(cos(T * (j + .5 * i) / 5) * r * .55, y + .42, sin(T * (j + .5 * i) / 5) * r * .55) for j in range(5)]], "bamboo", V(.95, .8, .55), k=14, caps=(0, 1))
hull([(.05, .9, 0), (-.03, .9, .05), (-.03, .9, -.05), (0, 1.12, 0)], "leaf", W, k=8); done("shoot", .2, .7)

# ================================================================== LILIES AT THE ROADSIDE: a red spider lily: the bare stalk (1 high, stretched), the bud, the open flower: six narrow petals that roll back, long curled threads that stand out and up
loft(path([((0, 0, 0), .035, .035), ((.02, .5, .01), .030, .030), ((0, 1, 0), .026, .026)], 4), "lstalk", W, k=8, along=(0, 1, 0), caps=(0, 0)); done("lily_stalk", .1, 1)
hull([V(cos(T * j / 5) * r, y, sin(T * j / 5) * r) for y, r in ((0, .03), (.12, .09), (.26, .08)) for j in range(5)] + [V(0, .44, 0)], "bud", W, k=16)
for j in range(3): a = T * j / 3 + .4; o = V(cos(a), 0, sin(a)); hull([o * .05 + (0, .04, 0), o * .20 + (0, .14, 0), o * .24 + (0, .24, 0), o * .14 + (0, .2, .04), o * .3 + (0, .40, 0)], "bud", W * .9, k=16)
done("lily_bud", .1, .9)
for j in range(6):
    a = T * j / 6; o, s = V(cos(a), 0, sin(a)), V(-sin(a), 0, cos(a)) * .105; strip([(r * o + V(0, y, 0) - s * w, r * o + V(0, y, 0) + s * w) for r, y, w in ((.03, 0, .7), (.28, .26, 1.0), (.56, .24, 1.1), (.70, -.02, .95), (.50, -.17, .55))], "petal")
for j in range(5):
    a = T * (j + .5) / 5; o, s = V(cos(a), 0, sin(a)), V(-sin(a), 0, cos(a)) * .23; strip([(r * o + V(0, y, 0) - s * w, r * o + V(0, y, 0) + s * w) for r, y, w in ((.03, .03, .25), (.52, .14, .85), (.92, .42, 1.2), (.98, .84, 1.2))], "thread")
done("lily", .15, .85)

# ------------------------------------------------------------------ into Blender: one object each with its unwrapping, the shade of joints and corners baked, the scene saved
bpy.ops.wm.read_factory_settings(use_empty=True); PNG = os.path.abspath(sys.argv[2]); only = sys.argv[3:] ; SW = SH = 256
mat = bpy.data.materials.new("kit"); mat.use_nodes = True; nt = mat.node_tree; bs = nt.nodes["Principled BSDF"]; at = nt.nodes.new("ShaderNodeVertexColor"); at.layer_name = "Col"; mx = nt.nodes.new("ShaderNodeMix"); mx.data_type = "RGBA"; mx.blend_type = "MULTIPLY"; mx.inputs[0].default_value = 1
im = nt.nodes.new("ShaderNodeTexImage"); im.image = bpy.data.images.load(PNG); im.interpolation = "Closest"; im.image.pack(); nt.links.new(im.outputs["Color"], mx.inputs[7]); nt.links.new(at.outputs["Color"], mx.inputs[6]); nt.links.new(mx.outputs[2], bs.inputs["Base Color"])
golden = [unit(V(cos(i * 2.39996) * math.sqrt(1 - ((i + .5) / 32) ** 2), sin(i * 2.39996) * math.sqrt(1 - ((i + .5) / 32) ** 2), (i + .5) / 32)) for i in range(32)]; lines = []; X = 0
for name, (faces, far, low) in MODELS.items():
    tree = BVHTree.FromPolygons([Vector(p) for f in faces for p in f[0]], [[4 * i + k for k in range(4)] for i in range(len(faces))]); out = []
    for p, uv, c, prt, kind in faces:
        n = unit(np.cross(p[2] - p[0], p[3] - p[1])); mid = sum(p) / 4; shade = []
        for x, col in zip(p, c):
            if kind & 7 in (GLOW, LEAF): shade.append(col); continue
            t = unit(np.cross(n, V(.31, .87, .39))); b = np.cross(n, t); a_ = x + (mid - x) * .12 + n * .012; hit = 0
            for g in golden: h = tree.ray_cast(Vector(a_), Vector(t * g[0] + b * g[1] + n * g[2]), far); hit += (1 - h[3] / far) if h[0] is not None else 0
            shade.append(col * mix(1, low, min(1, 1.6 * hit / len(golden))))
        out.append((p, uv, shade, prt, kind))
    me = bpy.data.meshes.new(name); me.from_pydata([(x[0], -x[2], x[1]) for f in out for x in f[0]], [], [[4 * i + k for k in range(4)] for i in range(len(out))]); uvl = me.uv_layers.new(name="UVMap"); cl = me.color_attributes.new("Col", "FLOAT_COLOR", "CORNER")
    for i, f in enumerate(out):
        for k in range(4): uvl.data[4 * i + k].uv = (f[1][k][0] / SW, 1 - f[1][k][1] / SH); cl.data[4 * i + k].color = (*f[2][k], 1)
    me.materials.append(mat); ob = bpy.data.objects.new(name, me); bpy.context.collection.objects.link(ob); ob.location.x = X; X += 6; print(name, len(out), end="  ", flush=True)
    raw = b"".join(struct.pack(">12h8h", *(int(round(v * 2000)) for x in f[0] for v in x), *(int(round(v)) for x in f[1] for v in (x[0] * 4096 / SW, x[1] * 4096 / SH))) + bytes(int(round(255 * min(1, max(0, v)))) for x in f[2] for v in x) + bytes((f[3], f[4])) for f in out); s = base64.b64encode(gzip.compress(raw, 9, mtime=0)).decode()
    lines.append(f"    static final Props.Model {name.upper()} = Props.read({len(out)}, {max(f[3] for f in out) + 1},\n            " + "\n            + ".join(f'"{s[i:i + 230]}"' for i in range(0, len(s), 230)) + ");")
bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, "kit.blend"))
open(sys.argv[1], "w", encoding="utf8").write("package com.newuniverse.nusmp.vfx.client.follower.magic;\n\n/** The Shadow Ronin's solid things, modelled in Blender: docs/owner/art/follower_rework/shadow_ronin/kit/models.py writes this file. Drawn by {@link Props#thing}. */\nfinal class RoninModels {\n    private RoninModels() {}\n\n" + "\n".join(lines) + "\n}\n")
