"""Models the solid things of the Eclipse Queen's first ten newer attacks in Blender: the moon of Falling Phase and its shells, the sundial, the sickle with a face, the gates of sun and moon, the blade flower, the black sun, the rosary, the mask of the tide with shells and driftwood, the great bracelet, the burning flower.
Unwraps them onto magic_kit_eclipsea.png, bakes the soft shade of joints and corners into the corners' colours, saves eclipsea_kit.blend beside this file and writes EclipseAModels.java.
  <python with bpy> eclipsea_kit.py <EclipseAModels.java to write> <magic_kit_eclipsea.png>
Blocks, y up, the front looks along +z. The tools at the top (hull, loft, baking) come from clockwork/kit/make_kit_clock.py; every model is new."""
import base64, gzip, math, os, struct, sys
import bpy, bmesh, numpy as np
from mathutils import Vector
from mathutils.bvhtree import BVHTree
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE); sys.dont_write_bytecode = True
from eclipsea_paint import AT
V = lambda *a: np.array(a[0] if len(a) == 1 else a, float); unit = lambda v: v / max(1e-9, np.linalg.norm(v)); R = np.random.RandomState(7); T = math.tau; mix = lambda a, b, k: a + (b - a) * k
MATTE, METAL, GEM, GLOW, LEAF = range(5); FINE = 8; SW = SH = 256; W = V(1, 1, 1)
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
    n = len(p); mid = sum(p) / n; r = max(np.linalg.norm(x - mid) for x in p); nn = unit(np.cross(p[1] - p[0], p[2] - p[1])); up = V(0, 1, 0) if abs(nn[1]) < .9 else V(0, 0, -1) * np.sign(nn[1]); s = unit(np.cross(up, nn)); up = np.cross(nn, s); x, y, w, h = AT[cell]; m = min(w, h) if cell in ("dial", "face", "gauge") else min(w, h, 32 * r); uv = lambda v: (x + w / 2 + (v - mid) @ s / r * (m / 2 - .3), y + h / 2 - (v - mid) @ up / r * (m / 2 - .3)); e = 1 if m == min(w, h) else 1
    for j in range(0, n, 2): f = [mid, p[j], p[(j + 1) % n], p[(j + 2) % n]]; quad(f, [uv(v) for v in f], col, kind)
def lower():
    for i, (p, uv, c, a, k) in enumerate(Q): s = max(range(4), key=lambda s: p[(s + 2) % 4][1] + p[(s + 3) % 4][1] - p[s][1] - p[(s + 1) % 4][1]); o = [(s + j) % 4 for j in range(4)]; Q[i] = ([p[j] for j in o], [uv[j] for j in o], [c[j] for j in o], a, k)
def done(name, far=.4, low=.6): global part; lower(); MODELS[name] = (list(Q), far, low); Q.clear(); part = 0

def flat(p, cell, x0, y0, x1, y1, col=W, kind=METAL):
    """a face with a cell of the sheet laid over the x y plane: x0 y0 = its lower left corner"""
    p = [V(q) for q in p]; x, y, w, h = AT[cell]; quad(p, [(x + .2 + (w - .4) * np.clip((q[0] - x0) / (x1 - x0), 0, 1), y + h - .2 - (h - .4) * np.clip((q[1] - y0) / (y1 - y0), 0, 1)) for q in p], col, kind)
def plate(pts, t, cell, box, side="gold", col=W, kind=METAL, back=True):
    """a flat outline (x, y) of thickness 2t, its picture over the front and the back; the outline runs against the clock and is seen from its middle"""
    n = len(pts); mid = V(np.mean([p[0] for p in pts]), np.mean([p[1] for p in pts]), 0); P = [V(x, y, 0) for x, y in pts]; z = V(0, 0, t)
    for j in range(0, n, 2):
        a, b, c = P[j], P[(j + 1) % n], P[(j + 2) % n]
        flat([mid + z, a + z, b + z, c + z], cell, *box, col, kind)
        if back: flat([mid - z, c - z, b - z, a - z], cell, *box, col, kind)
    for j in range(n): a, b = P[j], P[(j + 1) % n]; face([a + z, a - z, b - z, b + z], side, W * .8, kind)
def shape(rim, inn, t, ti, cell, box, side, col=W, kind=METAL, ridge=None):
    """a band between two lines of the same number of points, thicker along its middle"""
    for i in range(len(rim) - 1):
        o0, o1, i0, i1 = (V(*p, 0) for p in (rim[i], rim[i + 1], inn[i], inn[i + 1])); m0, m1 = mix(o0, i0, .5), mix(o1, i1, .5); Z = lambda p, h: p + V(0, 0, h)
        for s in (1, -1):
            f = (lambda q: q) if s > 0 else (lambda q: [q[k] for k in (1, 0, 3, 2)])
            flat(f([Z(o0, t * .45 * s), Z(m0, t * s), Z(m1, t * s), Z(o1, t * .45 * s)])[:: -1] if False else f([Z(m0, t * s), Z(o0, t * .45 * s), Z(o1, t * .45 * s), Z(m1, t * s)]), cell, *box, col, kind); flat(f([Z(i0, ti * s), Z(m0, t * s), Z(m1, t * s), Z(i1, ti * s)]), cell, *box, col, kind)
        face([Z(o0, t * .45), Z(o0, -t * .45), Z(o1, -t * .45), Z(o1, t * .45)], side, W * .85, kind); face([Z(i0, -ti), Z(i0, ti), Z(i1, ti), Z(i1, -ti)], side, W * 1.1, kind)
arc = lambda r, a, b, n, x=0, y=0: [(x + math.cos(math.radians(a + (b - a) * i / n)) * r, y + math.sin(math.radians(a + (b - a) * i / n)) * r) for i in range(n + 1)]

# ================================================================== FALLING PHASE: the moon whose shape EclipseAMoves.phase bends from crescent to full (part 1: its picture lies flat over x y, part 0: the gold edge), and an eighth of its broken shell
LAT = 9; PHI = [-11, 11, 40, 65, 90, 115, 140, 169]; PHI = PHI + [p + 180 for p in PHI[:-1]]; PHI = [-11, 11, 42, 74, 106, 138, 169, 191, 222, 254, 286, 318, 349]
q_ = lambda i, a: V(math.cos(math.radians(a)) * math.cos(math.radians(-90 + 180 * i / LAT)), math.sin(math.radians(-90 + 180 * i / LAT)), math.sin(math.radians(a)) * math.cos(math.radians(-90 + 180 * i / LAT)))
for i in range(LAT):
    for a, b in zip(PHI, PHI[1:]):
        belt = abs(a + 11) < 1 or abs(a - 169) < 1; part = 0 if belt else 1; p = [q_(i, b), q_(i, a), q_(i + 1, a), q_(i + 1, b)]
        if belt:                                                 # a gold hoop that stands out of the moon's edge
            mid_ = [(lambda c: V(c[0] * 1.10, c[1] * 1.03, 0))(q_(j, (a + b) / 2)) for j in (i, i + 1)]; face([mid_[0], p[1], p[2], mid_[1]], "goldrim", W * 1.15, k=8); face([p[0], mid_[0], mid_[1], p[3]], "goldrim", W * 1.15, k=8)
        else: flat(p, "moon", -1, -1, 1, 1, W, MATTE)
part = 0; done("moon", .1, 1.)
rnd_ = np.random.RandomState(4); J = {}
def sp(a, h, r): key = (a, h); d = J.setdefault(key, rnd_.uniform(-3.5, 3.5, 2)); a_, h_ = math.radians(a + (d[0] if 0 < a < 90 else 0)), math.radians(h + (d[1] if 4 < h < 80 else 0)); return V(math.cos(a_) * math.cos(h_), math.sin(h_), math.sin(a_) * math.cos(h_)) * r
G_ = [[(4 + 41 * i, 3 + 28 * j) for i in range(3)] for j in range(4)]; edge = []
for j in range(3):
    for i in range(2):
        c = [G_[j][i + 1], G_[j][i], G_[j + 1][i], G_[j + 1][i + 1]]; p = [sp(*x, 1.) for x in c]; flat(p, "moon", -.05, -.05, 1.05, 1.05, W, MATTE); face([sp(*x, .70) for x in (c[1], c[0], c[3], c[2])], "rock", W * .9, MATTE)
for j in range(3):
    for i, s in ((0, 1), (2, -1)): a, b = G_[j][i], G_[j + 1][i]; f = [sp(*a, 1.), sp(*a, .70), sp(*b, .70), sp(*b, 1.)]; face(f if s > 0 else [f[1], f[0], f[3], f[2]], "rock", W * 1.2, MATTE)
for i in range(2): a, b = G_[0][i], G_[0][i + 1]; face([sp(*a, .70), sp(*a, 1.), sp(*b, 1.), sp(*b, .70)][::-1], "rock", W * 1.1, MATTE)
done("shell8", .2, .85)

# ================================================================== SHADOW DIAL: the plate on its ebony step with twelve hour stones, and the blade that throws the shadow (it looks to noon, +z)
turned([(4.72, 0), (4.72, .12)], 24, "ebony", W * 1.6, turn=0); q = lambda r, y, j: V(math.cos(T * j / 24) * r, y, -math.sin(T * j / 24) * r)
for j in range(24): face([q(4.72, .12, j), q(4.72, .12, j + 1), q(4.5, .12, j + 1), q(4.5, .12, j)], "gold", W * .7)
turned([(4.5, .12), (4.42, .30)], 24, "hour", turn=0, wrap=16); disc([q(4.42, .30, j) for j in range(24)], "dial")
for j in range(12):
    with at(m=rot("y", 30 * j)):
        big = j % 3 == 0; h = .95 if big else .52; hull([(x, y, z) for x, y in ((-.17, .28), (.17, .28), (-.13, h), (.13, h)) for z in (4.05, 4.36)] + [(0, h + .16, 4.2)], "engr" if big else "gold", W * (1.15 if big else 1.0), k=24)
done("dialplate", .5, .7)
S_ = [(-2.35, .28), (2.05, .28), (2.05, .62), (1.72, 3.95), (1.42, 4.12)]     # the blade, seen from the side: z, y
X = lambda z, y, x: V(x, y, z)
def beam(a, b, wa, wb, t, cell, col=W):
    a, b = V(0, a[1], a[0]), V(0, b[1], b[0]); d = unit(b - a); n = V(0, d[2], -d[1]); hull([p + n * s * w + V(x, 0, 0) for p, w in ((a, wa), (b, wb)) for s in (1, -1) for x in (t, -t)], cell, col, k=20)
beam((-2.5, .34), (1.86, 4.05), .15, .13, .14, "engr", W * 1.1); beam((1.75, .30), (1.75, 3.95), .20, .13, .16, "gold"); beam((-2.4, .40), (1.8, .40), .12, .14, .13, "gold", W * .85)
beam((-.1, .5), (1.05, 1.62), .07, .07, .08, "ebony", W * 2); beam((1.05, 1.62), (1.7, 2.6), .07, .07, .08, "ebony", W * 2)
with at(0, 1.42, .98, rot("y", 90)):                             # a sun in the opening
    plate(arc(.50, 0, 330, 11), .11, "engr", (-.5, -.5, .5, .5), col=W * 1.25)
    for j in range(8): a = T * (j + .5) / 8; d, w = V(math.cos(a), math.sin(a), 0), V(-math.sin(a), math.cos(a), 0); hull([d * .46 + w * s * .12 + V(0, 0, z) for s in (1, -1) for z in (.07, -.07)] + [d * .82], "gold", W * 1.2)
with at(0, 4.28, 1.62): turned([(.02, -.24), (.20, -.12), (.23, .04), (.12, .20), (.02, .24)], 8, "gold", W * 1.25)
done("gnomon", .5, .65)

# ================================================================== SLIVER SHIELD: a sickle of beaten gold whose hollow side is a face in profile
INN = [(.66, 1.36), (.22, 1.12), (-.02, .86), (-.14, .60), (-.12, .42), (-.24, .27), (-.10, .10), (.13, -.06), (-.16, -.15), (-.04, -.26), (-.20, -.33), (-.06, -.43), (-.20, -.54), (.03, -.72), (-.02, -.90), (.20, -1.12), (.66, -1.36)]
OUT = arc(1.51, 64, 296, 16); shape(OUT, INN, .20, .10, "sliver", (-1.6, -1.65, .8, 1.65), "goldrim", W * 1.05)
for s in (1, -1):                                                # a silver star hangs from the upper horn, a knob ends the lower
    if s > 0:
        with at(.66, 1.02, 0): hull([(x, y, 0) for x, y in ((0, .2), (0, -.24), (.11, 0), (-.11, 0))] + [(0, 0, .07), (0, 0, -.07)], "silver", W * 1.1)
        beam_ = [(.655, y, z) for y in (1.2, 1.38) for z in (.015, -.015)] + [(.675, y, z) for y in (1.2, 1.38) for z in (.015, -.015)]; hull(beam_, "gold")
done("sickle", .3, .6)

# ================================================================== BETWEEN TWO LIGHTS: the gate of the sun and the gate of the moon
def pillars(cell, dark, base, x=1.18, h=2.75):
    for s in (1, -1):
        with at(x * s, 0, 0):
            box(-.30, .30, 0, .16, -.34, .34, dark, W * 1.6, "xXzZY"); hull([(a, y, z) for y, w in ((.16, .25), (.42, .15)) for a in (-w, w) for z in (-w, w)], base)
            hull([(a, y, z) for y, w in ((.40, .135), (h, .115)) for a in (-w, w) for z in (-w, w)], cell, W * 1.1, k=22); box(-.17, .17, 1.35, 1.52, -.17, .17, base, W * 1.2, "xXzZYy")
            hull([(a, y, z) for y, w in ((h, .13), (h + .20, .24), (h + .30, .24)) for a in (-w, w) for z in (-w, w)], base, W * 1.1)
def bend_(pts, w, t, cell, col=W):
    """a square bar along a line in the x y plane"""
    R_ = []
    for i, p in enumerate(pts): a, b = V(*pts[max(0, i - 1)], 0), V(*pts[min(len(pts) - 1, i + 1)], 0); d = unit(b - a); n = V(-d[1], d[0], 0); R_.append([V(*p, 0) + n * w * s + V(0, 0, t * z) for s, z in ((1, 1), (-1, 1), (-1, -1), (1, -1))])
    loft(R_, cell, col, k=18)
pillars("gold", "ebony", "engr"); bend_(arc(1.18, 180, 0, 8, 0, 3.0), .15, .17, "goldrim", W * 1.1); bend_(arc(.95, 180, 0, 6, 0, 3.02), .035, .08, "ebony", W * 2)
with at(0, 4.82, 0):
    hull([(x, y, z) for y, w in ((-.65, .16), (-.42, .10)) for x in (-w, w) for z in (-w, w)], "engr"); plate(arc(.46, 0, 330, 11), .13, "engr", (-.46, -.46, .46, .46), col=W * 1.3)
    for j in range(12):
        a = T * j / 12; r = .98 if j % 2 == 0 else .76; d, w = V(math.cos(a), math.sin(a), 0), V(-math.sin(a), math.cos(a), 0); b = .02 if j % 2 == 0 else .10
        hull([d * .44 + w * s * .11 + V(0, 0, z) for s in (1, -1) for z in (.07, -.07)] + [d * (r * .75) + w * b + V(0, 0, z) for z in (.05, -.05)] + [d * r], "ray" if j % 2 else "gold", W * 1.2, GEM if j % 2 else METAL)
done("sungate", .35, .6)
pillars("silver", "ebony", "silver"); bend_([(-1.18, 3.0), (-1.32, 3.35), (-1.24, 3.75), (-.92, 4.05), (-.45, 4.18), (0, 4.55), (.45, 4.18), (.92, 4.05), (1.24, 3.75), (1.32, 3.35), (1.18, 3.0)], .15, .17, "silver", W * 1.12); bend_([(-1.0, 3.0), (-1.09, 3.36), (-.98, 3.68), (-.74, 3.86), (0, 4.05), (.74, 3.86), (.98, 3.68), (1.09, 3.36), (1.0, 3.0)], .035, .08, "night", W * 1.6)
with at(0, 5.12, 0, rot("z", -28)):
    o_, i_ = arc(.62, 50, 310, 12), [(x + .24, y) for x, y in arc(.47, 72, 288, 12)]; i_[0] = i_[-1] = None; i_[0], i_[-1] = o_[0], o_[-1]; shape(o_, i_, .17, .09, "moon", (-.7, -.7, .7, .7), "silver", W * 1.1, MATTE)
with at(.12, 5.10, 0): hull([(0, .17, 0), (0, -.17, 0), (.09, 0, 0), (-.09, 0, 0), (0, 0, .07), (0, 0, -.07)], "gold", W * 1.3)
done("moongate", .35, .6)

# ================================================================== CORONA LASH: one gold blade of the flower the sceptre's head opens into (root at 0, tip up, inside to +z), and its molten heart
def leaf_(rows, cell, back, t, cup, box_, col=W, kind=METAL, edge=None):
    """a blade through rows of (height, half width); its middle lies cup deep to -z"""
    L = [(V(-w, y, 0), V(0, y, -cup * w), V(w, y, 0)) for y, w in rows]; U = lambda p: p - V(0, 0, t)
    for (a, b, c), (d, e, f) in zip(L, L[1:]):
        flat([a, b, e, d], cell, *box_, col, kind); flat([b, c, f, e], cell, *box_, col, kind); flat([U(b), U(a), U(d), U(e)], back, *box_, col * .9, kind); flat([U(c), U(b), U(e), U(f)], back, *box_, col * .9, kind)
        flat([U(a), a, d, U(d)], edge or cell, *box_, col * 1.15, kind); flat([c, U(c), U(f), f], edge or cell, *box_, col * 1.15, kind)
leaf_([(0, .07), (.22, .15), (.52, .19), (.80, .12), (1.05, .0)], "engr", "gold", .035, .55, (-.2, 0, .2, 1.05), W * 1.1); done("blade", .3, .7)
turned([(.02, -.22), (.17, -.12), (.22, .02), (.15, .16), (.02, .26)], 8, "molten", W * 1.2, GEM); done("ember", .1, 1.)

# ================================================================== BLACK NOON: the black ball and three crowns of long uneven rays (parts 1 to 3); it looks along +z
B_ = [(math.cos(math.radians(a)), math.sin(math.radians(a))) for a in (0, 25, 50, 72, 89.95)]
for (r0, y0), (r1, y1) in zip(B_, B_[1:]):
    for j in range(16): a, b = T * j / 16, T * (j + 1) / 16; c_ = lambda g, r, z: V(math.cos(g) * r, math.sin(g) * r, z); face([c_(a, r0, y0), c_(b, r0, y0), c_(b, r1, y1), c_(a, r1, y1)], "black", W, GEM, k=14)
G = np.random.RandomState(11); n = 27
for j in range(n):
    part = 1 + j % 3; a = T * (j + G.uniform(-.25, .25)) / n; ln = (1.15, .55, .32)[j % 3] * G.uniform(.75, 1.35); w = .155 if j % 3 == 0 else .12; sw = G.uniform(-.5, .5); pr = None; x, y, cw, ch = AT["ray"]
    for i, f in enumerate((0, .34, .70, 1.)):
        an = a + sw * f * f * .8 * ln / 1.2; r = .93 + ln * f; d, s = V(math.cos(an), math.sin(an), 0), V(-math.sin(an), math.cos(an), 0); h = w * (1, .74, .40, 0)[i]; row = (d * r - s * h, d * r + V(0, 0, .10 * (1 - f)), d * r + s * h, d * r - V(0, 0, .10 * (1 - f)), y + ch - 1 - (ch - 2) * f)
        if pr:
            for k in range(4):
                k2 = (k + 1) % 4; f_ = [pr[k2], pr[k], row[k], row[k2]]; u0, u1 = ((16, 31), (31, 16), (16, 1), (1, 16))[k][::-1] if False else ((16, 1), (31, 16), (16, 31), (1, 16))[k]; quad(f_, [(x + u0, pr[4]), (x + u1, pr[4]), (x + u1, row[4]), (x + u0, row[4])], W * (1.0 if k in (0, 3) else .85), GEM)
        pr = row
part = 0; done("blacksun", .1, 1.)

# ================================================================== SHARD ROSARY: a cut bead between gold caps, the pendant, a splinter
turned([(.05, -.37), (.10, -.31), (.26, -.12), (.26, .12), (.10, .31), (.05, .37)], 6, ["gold", "crystal", "crystal", "crystal", "gold"], [W * 1.3, W * 1.1, W * 1.35, W * 1.2, W * 1.3], GEM, cap=("gold", "gold")); done("bead", .1, 1.)
with at(0, -.62, 0, rot("z", 90)): o_, i_ = arc(.60, 45, 315, 12), [(x + .20, y) for x, y in arc(.44, 70, 290, 12)]; i_[0], i_[-1] = o_[0], o_[-1]; shape(o_, i_, .13, .07, "moon", (-.62, -.62, .62, .62), "goldrim", W * 1.1, MATTE)
turned([(.05, -.14), (.09, -.06), (.05, .02)], 6, "gold", W * 1.3); hull([(0, -.42, 0), (0, -.88, 0), (.13, -.62, 0), (-.13, -.62, 0), (0, -.62, .11), (0, -.62, -.11)], "crystal", W * 1.5, GEM); done("pendant", .2, .8)
hull([(0, .30, 0), (.10, -.06, .06), (-.11, -.10, .02), (.02, -.24, -.08)], "crystal", W * 1.5, GEM); done("splinter", .1, 1.)

# ================================================================== TIDE TUG: the pale mask with two faces on its gold staff, a scallop, a horn shell, driftwood
turned([(.10, 0), (.10, 1.5), (.17, 1.55), (.17, 1.72), (.09, 1.78), (.08, 3.05), (.20, 3.12), (.20, 3.25)], 8, ["gold", "engr", "goldrim", "engr", "gold", "gold", "goldrim"], W * 1.1)
with at(0, 4.18, 0):
    M_ = [(0, .34), (.42, .30), (.78, .16), (.94, 0)]
    for s in (1, -1):
        with at(m=rot("y", 0 if s > 0 else 180)):
            for (r0, z0), (r1, z1) in zip(M_, M_[1:]):
                for j in range(12):
                    a, b = T * j / 12, T * (j + 1) / 12; c_ = lambda g, r, z: V(math.cos(g) * r * .94, math.sin(g) * r, z); p = [c_(a, r1, z1), c_(b, r1, z1), c_(b, r0, z0), c_(a, r0, z0)]
                    if r0 > 0 or j % 2 == 0: flat(p if r0 > 0 else [c_(a, r1, z1), c_(b, r1, z1), c_(T * (j + 2) / 12, r1, z1), c_(0, 0, z0)], "mask", -.94, -.94, .94, .94, W * 1.05, MATTE)
            hull([(-.10, -.20, .33), (.10, -.20, .33), (0, .18, .32), (0, -.16, .47), (0, -.24, .33)], "bone", W * 1.02, MATTE)
    o_ = arc(1.28, 150, 390, 14); i_ = [(x * .80, y * .80 + .03) for x, y in arc(1.18, 158, 382, 14)]; i_[0], i_[-1] = o_[0], o_[-1]; shape(o_, i_, .15, .08, "gold", (-1.3, -1.3, 1.3, 1.3), "goldrim", W * 1.15)          # a crescent of gold holds it like a bowl
    for s in (1, -1): hull([(s * 1.11 + x, .66 + y, z) for x, y, z in ((-.07, 0, 0), (.07, 0, 0), (0, .22, 0), (0, -.16, 0), (0, 0, .07), (0, 0, -.07))], "crystal", W * 1.6, GEM)
done("mask", .4, .65)
F_ = [V(math.sin(math.radians(a)) * r, math.cos(math.radians(a)) * r, 0) for a, r in ((-68, .42), (-45, .52), (-20, .58), (0, .60), (20, .58), (45, .52), (68, .42))]
for i, (a, b) in enumerate(zip(F_, F_[1:])):
    for s in (1, -1): f = [V(0, -.05, 0), b, mix(a, b, .5) + V(0, .02, 0), a]; m_ = [f[0] + V(0, 0, .0), a, a * .55 + b * .55, b]; r_ = lambda p, z: p + V(0, 0, z * s); q0 = [r_(V(0, -.05, 0), .02), r_(b, .03), r_(mix(a, b, .5) * .72, .17), r_(a, .03)]; flat(q0 if s > 0 else [q0[k] for k in (0, 3, 2, 1)], "shell", -.6, -.05, .6, .6, W * (1.05 if i % 2 else .95), MATTE)
done("scallop", .2, .8)
tw = [(V(math.cos(i * .9) * .26 * (1 - i / 11), i * .085 - .3, math.sin(i * .9) * .26 * (1 - i / 11)), .24 * (1 - i / 11.5)) for i in range(11)]; loft(path(tw, 5), "shell", W * 1.0, MATTE); done("horn", .2, .75)
loft(path([((-1.1, .02, .1), .07), ((-.6, .05, 0), .13), ((0, 0, .05), .15), ((.55, .08, -.05), .12), ((1.05, .20, .1), .05)], 6), "wood", W * 1.05, MATTE); loft(path([((-.2, .05, 0), .09), ((-.45, .35, .15), .07), ((-.75, .55, .3), .03)], 5), "wood", W * 1.1, MATTE); loft(path([((.3, .05, 0), .08), ((.6, -.05, -.4), .03)], 5), "wood", W, MATTE); done("drift", .25, .7)

# ================================================================== BRACELET OF DUSK: one half with the lock and the sunset stone, the other half (turned over, y down), the hinge pin, the turning lock. Middle radius 2.5, hinge at z -2.5; the place is the hinge
R_, N_ = 2.5, 10; SEC = [(-.13, -.46), (.10, -.50), (.20, -.34), (.13, -.20), (.13, .20), (.20, .34), (.10, .50), (-.13, .46)]     # its cut: outward, up
def half():
    ang = lambda i: math.radians(-90 + 180 * i / N_); pt = lambda i, s: V(math.cos(ang(i)) * (R_ + s[0]), s[1], math.sin(ang(i)) * (R_ + s[0]) + R_)
    for i in range(N_):
        for k in range(8):
            s, u = SEC[k], SEC[(k + 1) % 8]; p = [pt(i, s), pt(i + 1, s), pt(i + 1, u), pt(i, u)]; p = [p[1], p[0], p[3], p[2]]
            if k == 3: pic(p, "band", W * 1.1, METAL, (i % 2) * .5 + .5, 0, (i % 2) * .5, 1)
            elif k == 7: face(p[::-1] if False else p, "gold", W * .75)
            else: face(p, "goldrim" if k in (1, 5) else "gold", W * (1.15 if k in (4, 5) else .95))
    for i in (0, N_): p = [pt(i, s) for s in SEC]; face([p[0], p[1], p[6], p[7]][:: 1 if i else -1], "gold", W * .8)
half()
for i in (2.5, 5, 7.5):                                          # round dusk stones in raised settings
    a = math.radians(-90 + 180 * i / N_)
    with at(math.cos(a) * 2.62, 0, math.sin(a) * 2.62 + R_, rot("y", math.degrees(math.pi / 2 - a))): b = .30 if i == 5 else .22; turned_ = [(b, 0), (b, .10), (b * .7, .15)]; [face([V(math.cos(g0) * r0, math.sin(g0) * r0, z0), V(math.cos(g1) * r0, math.sin(g1) * r0, z0), V(math.cos(g1) * r1, math.sin(g1) * r1, z1), V(math.cos(g0) * r1, math.sin(g0) * r1, z1)], "gold", W * 1.3) for (r0, z0), (r1, z1) in zip(turned_, turned_[1:]) for g0, g1 in ((T * j / 8, T * (j + 1) / 8) for j in range(8))]; [flat([V(0, 0, .26), V(math.cos(T * j / 8) * b * .7, math.sin(T * j / 8) * b * .7, .14), V(math.cos(T * (j + 1) / 8) * b * .7, math.sin(T * (j + 1) / 8) * b * .7, .14), V(math.cos(T * (j + 2) / 8) * b * .7, math.sin(T * (j + 2) / 8) * b * .7, .14)], "dusk", -b, -b, b, b, W * 1.1, GEM) for j in (0, 2, 4, 6)]
with at(0, 0, 2 * R_):                                           # the housing of the lock hangs over the gap
    hull([(x, y, z) for x in (-.62, .62) for y in (-.62, .62) for z in (-.20, .26)] + [(x * .8, y * .8, .36) for x in (-.62, .62) for y in (-.62, .62)], "gold", W * 1.05); hull([(x, .62 + y, z) for x, y, z in ((-.34, 0, -.1), (.34, 0, -.1), (-.34, 0, .24), (.34, 0, .24), (0, .42, .0), (0, .42, .14))], "engr", W * 1.15)
    with at(0, -.80, .08): hull([(0, .30, 0), (.24, .06, 0), (.16, -.30, 0), (0, -.46, 0), (-.16, -.30, 0), (-.24, .06, 0), (0, 0, .20), (0, 0, -.12)], "dusk", W * 1.15, GEM)
done("cuff", .35, .6)
half(); done("cuff2", .35, .6)
turned([(.30, -.66), (.30, -.24)], 8, "gold", W * 1.15, cap=("engr", None)); turned([(.26, -.24), (.26, .24)], 8, "ebony", W * 2); turned([(.30, .24), (.30, .66), (.14, .82)], 8, "gold", W * 1.15, cap=(None, "engr")); done("hinge", .3, .65)
O_ = arc(.44, 0, 330, 11)
with at(0, 0, .10): plate(O_, .10, "lock", (-.62, -.62, .62, .62), "goldrim", W * 1.15)
hull([(x, y, z) for x in (-.07, .07) for y in (.02, .46) for z in (.18, .34)], "ebony", W * 2.4); done("bolt", .2, .75)

# ================================================================== SUNSPOT BLOOM: a thick petal (root at 0, tip up, inside to +z), the molten heart with its stamens
leaf_([(0, .16), (.45, .46), (1.05, .70), (1.65, .62), (2.2, .36), (2.7, .0)], "petal", "petal", .13, .42, (-.72, 0, .72, 2.7), W * 1.05, GEM); done("petal", .3, .8)
turned([(.52, 0), (.66, .18), (.60, .44), (.34, .66), (.04, .74)], 10, "molten", W * 1.15, GEM)
for j in range(7): a = T * j / 7; hull([(math.cos(a) * r + x, y, math.sin(a) * r + z) for r, y, w in ((.34, .5, .05), (.52, 1.02, .035)) for x in (-w, w) for z in (-w, w)] + [(math.cos(a) * .56, 1.2, math.sin(a) * .56)], "ray", W * 1.1, GEM)
done("heart", .2, .9)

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
bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, "eclipsea_kit.blend"))
open(sys.argv[1], "w", encoding="utf8").write("package com.newuniverse.nusmp.vfx.client.follower.magic;\n\n/** The solid things of the Eclipse Queen's first ten newer attacks, modelled in Blender: docs/owner/art/follower_rework/eclipse_queen/kit/eclipsea_kit.py writes this file. Drawn by {@link Props#thing}. */\nfinal class EclipseAModels {\n    private EclipseAModels() {}\n\n" + "\n".join(lines) + "\n}\n")
