"""Models the solid things of the Heavenpiercer's second eleven attacks in Blender: a mountain top with its nest and sun egg, the great harp bow, a living eagle head on its neck, the framed piece of sky, the eagle standard, the needle, the window of heaven and its panes, the flaps of torn sky, three different pairs of wings, the golden eagle, the breast and head of the dawn eagle.
Unwraps them onto magic_kit_piercerb.png, bakes the soft shade of joints and corners into the corners' colours, saves piercerb_kit.blend beside this file and writes PiercerBModels.java.
  <python with bpy> piercerb_kit.py <PiercerBModels.java to write> <magic_kit_piercerb.png>
Blocks, y up, the front looks along +z. What bends (wings, neck, banner, flap) lies along x: PiercerBMoves.curve lays it on a line. The tools at the top (hull, loft, baking) come from clockwork/kit/make_kit_clock.py; every model is new."""
import base64, gzip, math, os, struct, sys
import bpy, bmesh, numpy as np
from mathutils import Vector
from mathutils.bvhtree import BVHTree
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE); sys.dont_write_bytecode = True
from piercerb_paint import AT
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
        p = [V(*v.co) for v in f.verts]; n = unit(V(*f.normal)); c_ = cell(sum(p) / len(p), n) if callable(cell) else cell
        if out is not None and n @ V(out) > .8: continue                          # a side nobody can see
        uv = skin(p, n, c_, k, axis)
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


# ------------------------------------------------------------------ feathers, tubes, heads
def feather(root, way, over, L, half, cell, segs=2, ridge=.12, droop=0., col=W, kind=LEAF):
    """a whole feather: a bent strip with a ridge along its shaft, two faces across, seen from both sides. over = the way its upper side looks, droop = how far its tip hangs back"""
    root, d, n = V(root), unit(V(way)), unit(V(over)); s = unit(np.cross(n, d)); n = np.cross(d, s); x, y, w, h = AT[cell]; P = lambda u, a: root + d * L * u - n * droop * L * u * u + s * half * a - n * (ridge * half * abs(a)); U = lambda a: x + w / 2 + a * (w / 2 - .15); Y = lambda u: y + h - .15 - (h - .3) * u
    for i in range(segs):
        u0, u1 = i / segs, (i + 1) / segs
        for a, b in ((-1, 0), (0, 1)): quad([P(u0, a), P(u0, b), P(u1, b), P(u1, a)], [(U(a), Y(u0)), (U(b), Y(u0)), (U(b), Y(u1)), (U(a), Y(u1))], V(col) * (.94 if a else 1.03), kind)
def tube(rows, cell, sides=8, col=W, kind=MATTE, caps=(True, True), k=16., flat_=None, tint=.04):
    """a body through rows of (middle, half width along x, half height), its rounds across the way it runs"""
    P = [V(r[0]) for r in rows]; R_ = []
    for i, r in enumerate(rows): d = unit(P[min(i + 1, len(P) - 1)] - P[max(i - 1, 0)]); x = V(1, 0, 0) - d * d[0]; x = unit(x) if np.linalg.norm(x) > .3 else V(0, 0, -1) * np.sign(d[0]); y = np.cross(d, x); y = y if y[1] >= -1e-6 else -y; R_.append([P[i] + x * math.cos(T * (j + .5) / sides) * r[1] + y * math.sin(T * (j + .5) / sides) * r[2] for j in range(sides)])
    loft(R_, cell, col, kind, k, caps=caps, tint=tint)
def head(skin_, hackle, col=W, eye="eye", crest=0):
    """an eagle's head, 1 long, looking along +z: skull, heavy brow, hooked beak; part + 1 = the lower beak, hinged at 0 -.10 .34"""
    global part; p0 = part
    tube([((0, -.10, -.56), .27, .27), ((0, .02, -.34), .36, .35), ((0, .09, -.06), .37, .34), ((0, .08, .18), .30, .27), ((0, .03, .38), .20, .20)], skin_, 10, col, caps=(True, True))
    tube([((0, .045, .34), .185, .175), ((0, .05, .52), .160, .165), ((0, .01, .70), .120, .145), ((0, -.09, .85), .080, .110), ((0, -.24, .92), .045, .060), ((0, -.40, .90), .006, .010)], "beak", 8, W * 1.12, METAL, caps=(True, False), k=14)
    for s in (1, -1):
        hull([(s * x, y, z) for x, y, z in ((.09, .20, .46), (.10, .34, .14), (.40, .36, -.16), (.43, .24, -.14), (.37, .185, .16), (.24, .165, .40), (.30, .31, .20))], skin_, col * .72)
        c = V(s * .335, .100, .120); n = unit(V(s, .02, .46)); t = unit(np.cross(V(0, 1, 0), n)); b = np.cross(n, t); r = .092; c = c + n * .022; pic([c - t * r - b * r, c + t * r - b * r, c + t * r + b * r, c - t * r + b * r], eye, W * 1.15, LEAF)
        c = V(s * .125, .10, .54); n = unit(V(s, .35, .1)); t = unit(np.cross(V(0, 1, 0), n)); b = np.cross(n, t); face([c + n * .03 - t * .035 - b * .02, c + n * .03 + t * .035 - b * .02, c + n * .03 + t * .035 + b * .02, c + n * .03 - t * .035 + b * .02], "horn", W * .7)
    for i in range(crest): a = (i - (crest - 1) / 2); feather((.11 * a, .33 - .02 * a * a, -.16 - .03 * abs(a)), (.14 * a, .10, -.95), (.2 * a, 1, .1), .66 - .05 * abs(a), .13, hackle, 1, .3, .06, col)
    part = p0 + 1; tube([((0, -.10, .30), .150, .055), ((0, -.115, .52), .115, .055), ((0, -.15, .72), .05, .035)], "beak", 6, W * .98, METAL, k=14); hull([(x, -.075 + .03 * (z > .5), z) for x in (-.06, .06) for z in (.34, .60)] + [(0, -.055, .5)], "maw", W * 1.4); part = p0
def wing(A, ns, np_, ls, lp, cells, skin_, half, thick, col=W, tips=1.):
    global part                                                  # every feather is a part of its own, so the wing can lose them one by one
    """one wing along x from the shoulder at 0: an arm that you can take hold of, and three rows of feathers, the long ones as a fan at the hand. cells = flight feather, the hand's feather, coverts, small coverts"""
    lead_ = lambda h: .16 * math.sin(h * math.pi) * A / 3.4                                          # the arm bows forward a little
    for i in range(ns): part += 1; h = i / (ns - 1); feather((A * (.03 + .60 * h), -.012 * i, lead_(h * .6) - .10 * thick), (.05 + .30 * h, 0, -1), (0, 1, 0), ls * (.80 + .20 * math.sin(h * 2.6)), half, cells[0], 2, .16, .05, V(col) * (.93 + .07 * (i % 2)))
    for i in range(np_):
        part += 1; h = i / (np_ - 1); a = math.radians(68 - 62 * h ** .85); feather((A * (.66 + .34 * h), .006 * i - .05, lead_(.6 + .4 * h) - .10 * thick), (math.cos(a), 0, -math.sin(a)), (0, 1, 0), lp * (.80 + .24 * math.sin(.35 + h * 2.3)) * tips, half * (1.0 - .12 * h), cells[1], 3, .16, .09, V(col) * (.93 + .07 * (i % 2)))
    n = ns + np_ - 4
    for up in (1, -1):
        for i in range(n): part += 1; h = i / (n - 1); a = math.radians(84 - 66 * max(0, h - .5) * 2 * .9); feather((A * (.02 + .95 * h), up * thick * .42 + .008 * i * up, lead_(h) + .02), (math.cos(a), -up * .10, -math.sin(a)), (0, up, 0), ls * (.50 + .12 * h), half * 1.02, cells[2], 1, .22, .10, V(col) * (.95 + .08 * (i % 2)))
        m = n - 1
        for i in range(m): part += 1; h = (i + .4) / m; a = math.radians(82 - 40 * max(0, h - .5) * 2); feather((A * .97 * h, up * thick * .80 + .006 * i * up, lead_(h) + .13 * thick / .3), (math.cos(a), -up * .22, -math.sin(a)), (0, up, 0), ls * .30, half * .95, cells[3], 1, .25, .10, V(col) * (1.0 + .08 * (i % 2)))
    part = 0; tube([((A * h, 0, lead_(h) + .10 * (1 - h)), thick * (1 - .72 * h) * 1.05, thick * (1 - .66 * h)) for h in (-.04, .18, .42, .62, .82, 1.02)], skin_, 7, col, caps=(True, True))
def lumps(n, seed, a, b, c, sharp=0.):
    g = np.random.RandomState(seed); P = []
    for i in range(n): y = 1 - 2 * (i + .5) / n; f = i * 2.39996 + g.rand() * .5; r = math.sqrt(1 - y * y); P.append(V(math.cos(f) * r * a, y * b, math.sin(f) * r * c) * g.uniform(.78, 1.1))
    return P

# ================================================================== THE HIGHEST PERCH: three rock teeth with snow on what looks up, the ragged summit, the nest, the egg
snowy = lambda lim: (lambda p, n: "snow" if n[1] > lim else "rock")
def tooth(name, H, R0, seed, lean, spur=0):
    g = np.random.RandomState(seed); N = 7; rad = g.uniform(.72, 1.2, N); rows = []
    for i, (h, r) in enumerate(((-.12, 1.25), (.13, 1.0), (.30, .80), (.46, .64), (.62, .45), (.80, .27), (.93, .13))):
        step = g.uniform(-.075, .075, N) * H; rows.append([V(math.cos(T * j / N) * R0 * r * rad[j] * g.uniform(.86, 1.14) + lean * h * h * H, h * H + step[j] * (0 if i == 0 else 1), math.sin(T * j / N) * R0 * r * rad[(j + 2) % N] * g.uniform(.86, 1.14)) for j in range(N)])
    loft(rows[:4], snowy(.62), W, MATTE, 10, caps=(False, False), tint=.10); loft(rows[3:], lambda p, n: "snow" if n[1] > .16 or p[1] > H * .78 else "rock", W, MATTE, 10, caps=(False, False), tint=.08); top = V(lean * H * 1.06, H, 0); hull(rows[-1] + [top], "snow", W * 1.05, MATTE)
    for i in range(spur): a = g.uniform(0, T); x, z = math.cos(a) * R0 * 1.0, math.sin(a) * R0 * 1.0; h = H * g.uniform(.26, .42); hull([(x + u * R0 * .42, -.2, z + v * R0 * .42) for u, v in ((1, .2), (.1, 1), (-1, .1), (-.2, -1))] + [(x * 1.05 + u * .16, h * .7, z * 1.05 + v * .16) for u, v in ((1, 0), (0, 1), (-1, 0), (0, -1))] + [(x * 1.1, h, z * 1.1)], snowy(.40), W * .95, MATTE, 10)
    done(name, .7, .55)
tooth("tooth1", 5.6, 1.35, 3, .06, 2); tooth("tooth2", 4.0, 1.55, 9, -.10, 1); tooth("tooth3", 2.6, 1.30, 14, .12, 1)
g = np.random.RandomState(6); N = 26; ra = [g.uniform(.94, 1.07) for _ in range(N)]; q = lambda j, r, y: V(math.cos(T * j / N) * r, y, -math.sin(T * j / N) * r); jag = [g.uniform(-.7, .9) for _ in range(N)]; hy = [g.uniform(.10, .34) for _ in range(N)]
for j in range(N):                                               # the ground of the summit: snow, rock ribs, a broken edge that drops into the clouds
    k = (j + 1) % N; face([q(j, 8.6 + jag[j], .16), q(j + 1, 8.6 + jag[k], .16), q(j + 1, 5.0 + jag[k] * 1.4, .05), q(j, 5.0 + jag[j] * 1.4, .05)], "rock" if j in (4, 15, 21) else "snow", W * (1.1 if j in (4, 15, 21) else .96 + .03 * (j % 2)), MATTE, 6)
    face([q(j, 11.9 * ra[j], hy[j]), q(j + 1, 11.9 * ra[k], hy[k]), q(j + 1, 8.6 + jag[k], .16), q(j, 8.6 + jag[j], .16)], "rock" if j % 5 in (1, 2) else "snow", W, MATTE, 6); face([q(j, 12.5 * ra[j], -.9), q(j + 1, 12.5 * ra[k], -.9), q(j + 1, 11.9 * ra[k], hy[k]), q(j, 11.9 * ra[j], hy[j])], "rock", W * .85, MATTE, 8)
for j in range(0, N, 2): flat([q(j, 0, .06), q(j, 5.0 + jag[j] * 1.4, .05), q(j + 1, 5.0 + jag[(j + 1) % N] * 1.4, .05), q(j + 2, 5.0 + jag[(j + 2) % N] * 1.4, .05)], "snow", -5, -5, 5, 5, W * .97, MATTE)
done("summit", .5, .75)
g = np.random.RandomState(12)
for i in range(20):                                              # the nest: branches laid round it in three layers, each a tangent that sticks out
    a = i * 2.39996; ly = i // 7; r = 2.15 + .18 * (ly == 1) + g.uniform(-.14, .14); c = V(math.cos(a) * r, .22 + .38 * ly + g.uniform(-.08, .1), math.sin(a) * r); d = unit(V(-math.sin(a), g.uniform(-.14, .20), math.cos(a)) + V(math.cos(a), 0, math.sin(a)) * g.uniform(-.25, .35)); l = g.uniform(1.0, 1.65); t = g.uniform(.09, .15); tube([(c - d * l, t, t), (c + V(0, .05, 0), t * .95, t * .95), (c + d * l, t * .35, t * .35)], "bark", 4, W * g.uniform(.9, 1.3), k=16, tint=.1)
turned([(2.05, .95), (1.55, .42), (.02, .30)], 12, "straw", W * 1.05, MATTE); turned([(2.25, .0), (2.42, .55), (2.05, .98)], 12, "bark", W * .85, MATTE)
for i in range(5): a = i * 1.3 + .4; feather((math.cos(a) * 1.9, 1.0, math.sin(a) * 1.9), (math.cos(a) * .6, .9, math.sin(a) * .6), (math.cos(a), -.4, math.sin(a)), .9, .15, "fbar", 2, .2, .15)
done("nest", .5, .5)
N = 12; g = np.random.RandomState(2); rim_ = [1.45 + (.30 if j % 2 else -.18) + g.uniform(-.12, .12) for j in range(N)]; pt = lambda j, y, r: V(math.cos(T * j / N) * r, y, -math.sin(T * j / N) * r); rad = lambda y: 1.12 * math.sqrt(max(0, 1 - ((y - 1.25) / 1.32) ** 2))
for a, b in ((0.02, .45), (.45, 1.0)): [flat([pt(j, a, rad(a)), pt(j + 1, a, rad(a)), pt(j + 1, b, rad(b)), pt(j, b, rad(b))], "shell", *((lambda c: (min(p[0] for p in c) - .001, 0, max(p[0] for p in c) + .001, 1.8))([pt(j, a, rad(b)), pt(j + 1, a, rad(b))])), W * 1.05) for j in range(N)]
for j in range(N):
    a, b = rim_[j], rim_[(j + 1) % N]; o0, o1, i0, i1 = pt(j, a, rad(a)), pt(j + 1, b, rad(b)), pt(j, a, rad(a) - .13), pt(j + 1, b, rad(b) - .13); face([pt(j, 1.0, rad(1.)), pt(j + 1, 1.0, rad(1.)), o1, o0], "shell", W * 1.08); face([o0, o1, i1, i0], "yolk", W * 1.2, GEM); face([i0, i1, pt(j + 1, .7, .85), pt(j, .7, .85)], "yolk", W, GEM)
part = 1; turned([(.86, .72), (.80, 1.15), (.52, 1.5), (.03, 1.68)], 10, "sun", W * 1.1, GEM)                                     # the young sun that looks out of it
part = 2; cap_ = [(1.02, .0), (.93, .42), (.60, .82), (.02, 1.02)]; turned(cap_, N, "shell", W * 1.02); part = 0; done("egg", .3, .75)

# ================================================================== PLUCKED NOTE: a bow like a harp, y along its limbs, it shoots along +z; nocks at y +-2.45, z -.62
for s in (1, -1):
    L_ = [((0, s * y, z), a, b) for y, z, a, b in ((.18, .42, .13, .17), (.62, .56, .15, .20), (1.15, .50, .14, .19), (1.70, .16, .12, .16), (2.15, -.32, .10, .13), (2.45, -.62, .08, .11))]; tube(L_, "gold", 8, W * 1.05, METAL)
    tube([((0, s * y, z), a, a) for y, z, a in ((.55, .40, .07), (1.0, .14, .075), (1.45, -.02, .07), (1.80, .06, .05))], "engr", 6, W * 1.1, METAL)                   # the inner frame of the harp
    tube([((0, s * (2.45 + .34 * math.sin(a)), -.62 - .30 + .30 * math.cos(a)), .07 - .008 * i, .09 - .011 * i) for i, a in enumerate(np.linspace(.0, 5.0, 8))], "gold", 6, W * 1.15, METAL)             # the scroll at its end
    for i in range(6): y = .62 + .30 * i; z = np.interp(y, [.62, 1.15, 1.7, 2.15], [.62, .58, .24, -.24]); feather((0, s * y, z), (0, s * (.75 + .10 * i), .85 - .30 * i), (1, 0, 0), .98 - .06 * i, .20, "fgold", 2, .2, 0, W * 1.05)
tube([((0, y, z), a, a) for y, z, a in ((-.30, .47, .12), (-.12, .42, .145), (.12, .42, .145), (.30, .47, .12))], "leather", 8, W * 1.2); turned([(.17, .28), (.19, .34), (.17, .40)], 8, "gold", W * 1.2) if False else None
with at(0, 0, .62): hull([(x, y, 0) for x, y in ((0, .24), (0, -.24), (.13, 0), (-.13, 0))] + [(0, 0, .16), (0, 0, -.16)], "sun", W * 1.1, GEM)
done("harp", .3, .7)

# ================================================================== TWO-HEADED SHOT: the neck (along x, 2 long, bends), the head, the spear
for r_ in range(5):                                              # rows of long hackles like roof tiles over a round neck
    x0 = .18 + .38 * r_; rr = .30 + .035 * r_
    for j in range(8): a = T * (j + .5 * (r_ % 2)) / 8; n = V(0, math.cos(a), math.sin(a)); feather(V(x0 + .34, 0, 0) + n * (rr + .055), V(-1, 0, 0) + n * .20, n, .62, .155, "cgold" if r_ < 3 else "ccream", 1, .25, .05, W * (1 - .05 * (j % 2)))
tube([((x, 0, 0), r, r) for x, r in ((0, .10), (.12, .25), (.6, .30), (1.2, .36), (1.85, .40), (2.05, .30))], "plumg", 8); done("neck", .25, .6)
head("plumw", "ccream", W * 1.02, crest=5); done("whitehead", .22, .55)
tube([((0, 0, z), r, r) for z, r in ((-1.0, .035), (.55, .045))], "gold", 6, W * 1.1, METAL); hull([(x, y, z) for x, y, z in ((0, 0, 1.45), (.21, 0, .78), (-.21, 0, .78), (0, .075, .80), (0, -.075, .80), (.06, 0, .50), (-.06, 0, .50))], "engr", W * 1.25)
for s in (1, -1): hull([(s * .03, .03, .55), (s * .03, -.03, .55), (s * .17, 0, .38), (s * .22, 0, .60), (s * .06, 0, .66)], "gold", W * 1.2)
for j in range(3): a = T * j / 3 + .5; n = V(math.cos(a), math.sin(a), 0); feather(n * .03 + V(0, 0, -.42), n * .42 + V(0, 0, -.9), np.cross(n, V(0, 0, 1)), .62, .13, "ccream", 1, .1)
done("spear", .25, .75)

# ================================================================== GROUND THE SKY: a square of sky as thick as a slab (part 0), its gold frame (1), four flaps in the middle that tear open (2 to 5)
M_, S_, t_ = 1.5, 3.4, .26; c5 = [-S_, -(S_ + M_) / 2, -M_, 0, M_, (S_ + M_) / 2, S_]
for i in range(6):
    for j in range(6):
        if 2 <= i <= 3 and 2 <= j <= 3: continue
        x0, x1, z0, z1 = c5[i], c5[i + 1], c5[j], c5[j + 1]; flat_ = lambda p, s: quad(p, [(.3 + 63.4 * (v[0] + S_) / (2 * S_), .3 + 63.4 * (.5 - s * v[2] / (2 * S_))) for v in p], W * (1.0 if s > 0 else 1.0), GEM)
        flat_([V(x0, t_, z1), V(x1, t_, z1), V(x1, t_, z0), V(x0, t_, z0)], 1); flat_([V(x0, -t_, z0), V(x1, -t_, z0), V(x1, -t_, z1), V(x0, -t_, z1)], -1)
for k in range(4):
    with at(m=rot("y", 90 * k)):
        part = 1; box(-S_ - .34, S_ + .34, -t_ - .20, t_ + .20, S_ - .02, S_ + .36, "rim", W * 1.05, "YyZz", k=6); part = 0
        part = 2 + k; P = lambda x, y, z: V(x, y, z); a, b, c = (-M_, M_), (M_, M_), (0, .12)
        for s in (1, -1):
            p = [P(a[0], s * t_, a[1]), P(b[0], s * t_, b[1]), P(.5, s * t_ * .7, c[1] + .5), P(-.35, s * t_ * .7, c[1] + .2)]; p = p if s > 0 else [p[1], p[0], p[3], p[2]]; quad(p, [(10 + 14 * v[0] + 12, 30 + 14 * v[2]) for v in p], W * 1.05, GEM)
        for (u, v) in (((-M_, M_), (-.35, .32)), ((-.35, .32), (.5, .62)), ((.5, .62), (M_, M_))): face([P(u[0], t_, u[1]), P(u[0], -t_, u[1]), P(v[0], -t_, v[1]), P(v[0], t_, v[1])][::-1], "yolk", W * 1.2, GEM)
        part = 1; hull([(S_ + .17 + x, y, S_ + .17 + z) for x in (-.36, .36) for y in (-t_ - .30, t_ + .30) for z in (-.36, .36)] + [(S_ + .17, s * (t_ + .52), S_ + .17) for s in (1, -1)], "engr", W * 1.15); part = 0
done("skyslab", .4, .85)
turned([(.02, -.30), (.15, -.18), (.20, -.02), (.13, .18), (.01, .52)], 7, "sky", W * 1.15, GEM, wrap=3); done("drop", .2, .9)
# the shaft of day: open below and above, radius 1 on the ground, height 1
for y0, y1, r0, r1, c in ((0, .33, 1, .84, 1.), (.33, .68, .84, .66, .94), (.68, 1, .66, .5, .88)):
    for j in range(16): a, b = T * j / 16, T * (j + 1) / 16; g = c * (1.10 if j % 4 == 0 else .92 if j % 4 == 2 else 1.); face([(math.cos(a) * r0, y0, -math.sin(a) * r0), (math.cos(b) * r0, y0, -math.sin(b) * r0), (math.cos(b) * r1, y1, -math.sin(b) * r1), (math.cos(a) * r1, y1, -math.sin(a) * r1)], "white", W * g, GLOW, 8, tint=0)
done("shaft", .1, .9)

# ================================================================== RED BANNER: the lance with an eagle standard (foot at 0, 7 high), and the cloth along x (3.9 long, 1.75 high, hangs under the bar)
tube([((0, y, 0), r, r) for y, r in ((-.7, .01), (0, .10), (.12, .12), (5.7, .085))], "bark", 7, W * 1.35)
for y, r in ((.55, .15), (3.3, .13), (5.55, .16)): turned([(r * .8, y - .10), (r, y - .04), (r, y + .06), (r * .8, y + .12)], 8, "gold", W * 1.1)
turned([(.10, 5.7), (.24, 5.78), (.30, 5.95), (.24, 6.12), (.08, 6.20)], 9, "engr", W * 1.15)
with at(0, 6.62, 0):                                             # the eagle: small, solid, wings half open, looks along +z
    tube([((0, -.42, .02), .07, .07), ((0, -.24, .03), .18, .17), ((0, .02, .04), .22, .20), ((0, .24, .02), .15, .14), ((0, .40, .06), .11, .11), ((0, .50, .14), .10, .09)], "plumg", 8, W * 1.1, METAL); tube([((0, .49, .20), .06, .06), ((0, .47, .33), .045, .05), ((0, .38, .38), .008, .012)], "beak", 6, W * 1.2, METAL)
    for s in (1, -1):
        tube([((s * .14, .16, -.02), .08, .08), ((s * .50, .42, -.05), .07, .07), ((s * .95, .52, -.06), .04, .04)], "gold", 6, W * 1.1, METAL)
        for i in range(7): h = i / 6; feather((s * (.20 + .76 * h), .20 + .34 * math.sin(h * 1.7), -.05 - .01 * i), (s * (.10 + .55 * h), -1 + .55 * h, -.04), (0, 0, 1), .74 + .24 * h, .13, "fgold", 1, .2)
        hull([(s * .08 + x, y, z) for x in (-.05, .05) for y in (-.52, -.34) for z in (-.05, .14)], "foot", W)
    for i in (-1, 0, 1): feather((.05 * i, -.26, -.10), (.28 * i, -1, -.35), (0, .3, -1), .52, .12, "fgold", 1, .2)
tube([((x, 5.42, 0), .05, .05) for x in (-.35, 1.9)], "gold", 6, W * 1.1, METAL); hull([(1.9 + x, 5.42 + y, z) for x, y, z in ((.22, 0, 0), (-.08, 0, 0), (.02, .12, 0), (.02, -.12, 0), (.02, 0, .12), (.02, 0, -.12))], "engr", W * 1.2)
done("standard", .3, .65)
for i in range(13):                                              # stiff enough to wave in broad folds; the swallow tail is cut out of its picture
    for j in range(2): X = lambda a: 4.6 * a / 13; x, y, w, h = AT["banner"]; p = [V(X(i), -1.0 + j, 0), V(X(i + 1), -1.0 + j, 0), V(X(i + 1), j, 0), V(X(i), j, 0)]; quad(p, [(x + .2 + (w - .4) * v[0] / 4.6, y + .2 + (h - .4) * (.5 - v[1] / 2)) for v in p], W, LEAF)
done("bannercloth", .1, 1.)

# ================================================================== THREADED NEEDLE: the needle along +z with its eye behind, and one tatter of torn air
sec = lambda z, a, b: [(a * math.cos(T * (j + .5) / 8), b * math.sin(T * (j + .5) / 8), z) for j in range(8)]
loft([sec(z, a, b) for z, a, b in ((-.55, .085, .10), (0, .10, .10), (1.2, .075, .075), (2.2, .035, .035), (2.75, .002, .002))], "steel", W * 1.1, METAL, axis=((0, 0, -.55), (0, 0, 1), 3.3))
E_ = [(math.sin(a) * .115, math.cos(a) * .115, 0) for a in np.linspace(0, T, 9)[:-1]]; ey = [V(0, .19 * math.sin(a), -1.0 + .55 * math.cos(a)) for a in np.linspace(0, T, 11)]
for a, b in zip(ey, ey[1:]): tube([(a, .075, .06), (b, .075, .06)], "steel", 5, W * 1.15, METAL, caps=(False, False))
turned_z = [((0, 0, z), r, r) for z, r in ((-.02, .11), (.05, .16), (.18, .16), (.25, .11))]; tube(turned_z, "gold", 8, W * 1.15, METAL, caps=(False, False)); done("needle", .25, .75)
tube([((0, 0, 0), .16, .10), ((0, .30, .10), .13, .08), ((0, .55, .30), .08, .05), ((0, .62, .58), .01, .01)], "yolk", 5, W * 1.15, GEM); done("tatter", .2, .9)

# ================================================================== PLUCKED NOTE: a bell of sound (lip radius 1, foot at 0)
BP = [(.0, 1.06), (.30, 1.02), (.45, .84), (.52, .55), (.66, .28), (.86, .09), (1.02, 0.), (1.0, -.05)]; BC = [1.0, 1.0, .72, 1.0, .72, 1.0, 1.1]
for (r0, y0), (r1, y1), c in zip(BP, BP[1:], BC):
    for j in range(18): a, b = T * j / 18, T * (j + 1) / 18; face([(math.cos(a) * r1, y1, -math.sin(a) * r1), (math.cos(b) * r1, y1, -math.sin(b) * r1), (math.cos(b) * r0, y0, -math.sin(b) * r0), (math.cos(a) * r0, y0, -math.sin(a) * r0)], "gold", W * c, GEM, 8, tint=0)
done("bell", .1, .9)
# ================================================================== HAIL OF PANES: the round window (radius 1; part 0 the ring, 1 to 8 its outer lights, 9 to 16 the inner ones, 17 the sun), five broken panes, a splinter
def bit(ang0, ang1, r0, r1, n, tk):
    A_ = np.radians(np.linspace(ang0, ang1, n + 1)); UVw = lambda v: (40 + 39.4 * v[0], 216 - 39.4 * v[1]); p = lambda r, a, z: V(math.cos(a) * r, math.sin(a) * r, z)
    for a, b in zip(A_, A_[1:]):
        for z in (tk, -tk): f = [p(r0, a, z), p(r1, a, z), p(r1, b, z), p(r0, b, z)]; f = f if z > 0 else f[::-1]; quad(f, [UVw(v) for v in f], W * 1.05, GEM)
        face([p(r1, a, tk), p(r1, a, -tk), p(r1, b, -tk), p(r1, b, tk)], "edge", W, GEM)
    for a, s in ((A_[0], 1), (A_[-1], -1)): f = [p(r0, a, tk), p(r0, a, -tk), p(r1, a, -tk), p(r1, a, tk)]; face(f if s > 0 else f[::-1], "edge", W, GEM)
for i in range(8): part = 1 + i; bit(45 * i, 45 * i + 45, .67, .97, 2, .035); part = 9 + i; bit(45 * i, 45 * i + 45, .255, .67, 1, .035)
part = 17; disc([V(math.cos(T * j / 8) * .255, math.sin(T * j / 8) * .255, .05) for j in range(8)], "sun", W * 1.1, GEM); disc([V(-math.cos(T * j / 8) * .255, math.sin(T * j / 8) * .255, -.05) for j in range(8)], "sun", W * 1.1, GEM); part = 0
for j in range(24):
    a, b = T * j / 24, T * (j + 1) / 24; p = lambda r, a, z: V(math.cos(a) * r, math.sin(a) * r, z); c = W * (1.05 if j % 2 else .95)
    for f, cell in (((p(.96, a, .06), p(1.06, a, .075), p(1.06, b, .075), p(.96, b, .06)), "rim"), ((p(.96, b, -.06), p(1.06, b, -.075), p(1.06, a, -.075), p(.96, a, -.06)), "rim"), ((p(1.06, a, .075), p(1.06, a, -.075), p(1.06, b, -.075), p(1.06, b, .075)), "gold"), ((p(.96, a, -.06), p(.96, a, .06), p(.96, b, .06), p(.96, b, -.06)), "lead")): pic(f, cell, c, METAL, (j % 4) / 4, 0, (j % 4 + 1) / 4, 1) if cell == "rim" else face(f, cell, c)
done("window", .1, .85)
PANES = {"pane1": ([(-.85, -1.5), (.55, -1.62), (1.0, -.2), (.72, 1.25), (-.30, 1.62), (-1.02, .35)], "blue"), "pane2": ([(-.35, -1.7), (.45, -1.15), (.95, .55), (.25, 1.55), (-.72, 1.05), (-.88, -.6)], "amber"), "pane3": ([(-1.05, -.95), (.10, -1.35), (1.15, -.75), (.92, .75), (-.15, 1.25), (-1.0, .6)], "blue"), "pane4": ([(-.62, -1.45), (.62, -1.3), (.80, .1), (.12, 1.75), (-.45, 1.15), (-.82, .0)], "white"), "pane5": ([(-1.15, -1.0), (-.1, -1.45), (.82, -.95), (1.02, .30), (.40, 1.1), (-.78, .92)], "amber")}
for n, (o, cell) in PANES.items():                               # thick glass with a slanted, bright broken edge and a strip of lead still on one side
    I_ = [V(x * .86, y * .86, 0) for x, y in o]; O_ = [V(x, y, 0) for x, y in o]; z = V(0, 0, .13); lo_ = V(-1.15, -1.75, 0); x, y, w, h = AT[cell]; u = lambda v: (x + 1 + (w - 2) * (v[0] + 1.15) / 2.3, y + 1 + (h - 2) * (1 - (v[1] + 1.75) / 3.5)); mid = V(0, 0, 0)
    for s in (1, -1):
        for a, b, c, d in ((0, 1, 2, 3), (0, 3, 4, 5)): f = [I_[k] + z * s for k in (a, b, c, d)]; f = f if s > 0 else f[::-1]; quad(f, [u(v) for v in f], W * 1.08, GEM)
        for k in range(6): a, b = k, (k + 1) % 6; f = [O_[a] + z * .25 * s, O_[b] + z * .25 * s, I_[b] + z * s, I_[a] + z * s]; face(f if s > 0 else f[::-1], "edge" if cell != "amber" else "yolk", W * (1.15 if k % 2 else .92), GEM)
    for k in range(6): a, b = O_[k], O_[(k + 1) % 6]; face([a + z * .25, a - z * .25, b - z * .25, b + z * .25], "edge" if cell != "amber" else "yolk", W * .8, GEM)
    a, b = O_[2], O_[3]; tube([(a, .10, .10), (b, .10, .10)], "lead", 5, W * 1.3); done(n, .2, .85)
hull([(-.30, -.35, 0), (.22, -.28, .04), (.30, .12, -.03), (-.05, .5, 0), (-.05, -.05, .10), (.05, 0, -.10)], "blue", W * 1.25, GEM); done("splinter", .2, .9)

# ================================================================== HOLE IN THE BLUE: one torn flap of sky along x (0 = the uncut rim, 3.4 = its ragged tip), a lump of turf, a stone, the night behind
rw = [(0, 1.44), (.7, 1.12), (1.4, .86), (2.1, .58), (2.75, .34), (3.5, .06)]; sk = [0, .0, .10, -.10, .16, .05]
for i, ((x0, a), (x1, b)) in enumerate(zip(rw, rw[1:])):
    for s in (1, -1):
        for lo_, hi_ in ((-1, 0), (0, 1)):
            f = [V(x0, s * .09, sk[i] + a * hi_), V(x1, s * .09, sk[i + 1] + b * hi_), V(x1, s * .09, sk[i + 1] + b * lo_), V(x0, s * .09, sk[i] + a * lo_)]; f = f if s > 0 else f[::-1]
            if s > 0: quad(f, [(1 + 17 * v[0], 32 + 19 * v[2]) for v in f], W * .92, GEM)
            else: quad(f, [(1 + 17 * v[0], 32 + 19 * v[2]) for v in f], W * 1.10, GEM)
    for s in (1, -1): f = [V(x0, -.09, sk[i] + s * a), V(x1, -.09, sk[i + 1] + s * b), V(x1, .09, sk[i + 1] + s * b), V(x0, .09, sk[i] + s * a)]; face(f if s > 0 else f[::-1], "yolk", W * 1.2, GEM)
done("flap", .1, .95)
hull([V(p) * (1, .55, 1) + V(0, -.18, 0) for p in lumps(14, 5, .42, .5, .36)], lambda p, n: "turf" if n[1] > .45 else "soil", W * 1.05, MATTE); done("clod", .3, .7)
hull(lumps(16, 8, .40, .30, .34), "rock", W * 1.15, MATTE); done("stone", .3, .75)
for i in range(3):                                               # a bowl of night, open below, seen from inside
    a0, a1 = math.radians(8 + 28 * i), math.radians(8 + 28 * (i + 1))
    for j in range(14): p = lambda a, k: V(math.cos(a) * math.cos(T * k / 14), math.sin(a) * .62, math.sin(a * 1) * 0 + math.cos(a) * math.sin(T * k / 14)); f = [p(a0, j), p(a0, j + 1), p(a1, j + 1), p(a1, j)]; quad(f, [(64 + 24 + 23 * v[0], 24 + 23 * v[2]) for v in f], W * (1.25 - .15 * i), GEM)
done("nightbowl", .1, 1.)

# ================================================================== THE THREE PAIRS OF WINGS, all along x from the shoulder, feathers trailing to -z. Barred and heavy; golden and long, slotted at the tips; dawn, broad with fewer, wider feathers
wing(4.2, 10, 9, 2.5, 3.0, ("fbar", "fdark", "cbar", "ccream"), "plum", .37, .36); done("barwing", .3, .6)
wing(3.3, 8, 8, 1.55, 2.7, ("fgold", "fbar", "cgold", "cgold"), "plumg", .30, .24, tips=1.05); done("goldwing", .25, .6)
wing(4.4, 9, 9, 2.9, 3.5, ("fdawn", "fdawn", "cdawn", "cdawn"), "plumd", .44, .34); done("dawnwing", .3, .65)

# ================================================================== SUN IN THE CLAWS: the golden eagle (it flies along +z; wings at x +-.42, y .22, z .35; feet: part 2 thigh and foot, part 1 lower beak), the burning ball
tube([((0, .0, -1.75), .16, .10), ((0, .02, -1.25), .34, .27), ((0, 0, -.6), .52, .46), ((0, -.02, .1), .60, .55), ((0, .06, .7), .50, .47), ((0, .22, 1.15), .36, .36), ((0, .34, 1.45), .28, .28)], "plumg", 10, W, k=14)
for i in range(3):                                               # breast and nape hackles
    for j in range(5): a = (j - 2) * .62 + .3 * (i % 2); n = V(math.sin(a), -math.cos(a), 0); feather(V(0, .02, .75 - .55 * i) + n * (.47 + .04 * (i == 1)), V(0, 0, -1) + n * .16, n, .62, .22, "cgold", 1, .25, .05)
for j in range(5): a = (j - 2) * .5; n = V(math.sin(a), math.cos(a), 0); feather(V(0, .28, 1.32) + n * .30, V(0, -.35, -1) + n * .25, n, .6, .16, "ccream", 1, .25, .05)
for i in range(9): a = (i - 4) * .20; feather((.05 * (i - 4), .06 - .012 * abs(i - 4) * 2, -1.45), (math.sin(a), -.06, -math.cos(a)), (0, 1, 0), 1.75 - .06 * abs(i - 4), .23, "fbar" if i % 2 else "fgold", 2, .2, .05)
for i in range(5): a = (i - 2) * .26; feather((.07 * (i - 2), .16, -1.25), (math.sin(a), 0, -math.cos(a)), (0, 1, 0), .8, .20, "cgold", 1, .25)
with at(0, .46, 1.72, rot("x", 8)): head("plumg", "ccream", W * 1.05, crest=3)
part = 2
for s in (1, -1):
    tube([((s * .30, -.32, -.35), .23, .25), ((s * .33, -.62, -.28), .19, .20), ((s * .34, -.90, -.20), .10, .11)], "plumg", 7, W * .95); tube([((s * .34, -.86, -.20), .075, .085), ((s * .34, -1.20, -.14), .065, .07)], "foot", 6, W * 1.05)
    for k, (dx, dz) in enumerate(((-.16, .26), (.02, .32), (.19, .24), (.0, -.26))): b = V(s * .34, -1.20, -.14); m_ = b + V(dx, -.10, dz); e_ = m_ + V(dx * .55, -.26, dz * .30); tube([(b, .06, .06), (m_, .065, .065), (e_, .05, .05)], "foot", 5, W * 1.1); tube([(e_, .05, .05), (e_ + V(-dx * .10, -.16, -dz * .20), .035, .035), (e_ + V(-dx * .7, -.27, -dz * .75), .004, .004)], "horn", 5, W * 1.4, METAL)
part = 0; done("goldeagle", .3, .6)
for i in range(6):
    for j in range(12): p = lambda a, k: V(math.cos(a) * math.cos(T * k / 12), math.sin(a), -math.cos(a) * math.sin(T * k / 12)); a0, a1 = -math.pi / 2 + math.pi * i / 6, -math.pi / 2 + math.pi * (i + 1) / 6; f = [p(a0, j), p(a0, j + 1), p(a1, j + 1), p(a1, j)]; x, y, w, h = AT["sun"]; u = lambda k_, r: (x + .3 + ((k_ * 5.3) % 26) + r * 5, y + .3 + i * 5.2); quad(f, [(x + .3 + (j * 5) % 25, y + 5.4 + i * 5), (x + 5.3 + (j * 5) % 25, y + 5.4 + i * 5), (x + 5.3 + (j * 5) % 25, y + .4 + i * 5), (x + .3 + (j * 5) % 25, y + .4 + i * 5)], W * 1.05, GEM)
done("sunball", .1, 1.)

# ================================================================== THOUSAND QUILL DAWN: breast and neck out of the ground (y up, looks along +z; shoulders at x +-1.0, y 3.1, z -.2), its head (part 1 the lower beak), one burning quill along +z
PR = ([-.4, .6, 1.7, 2.6, 3.3, 3.95, 4.5, 4.85], [1.05, 1.42, 1.62, 1.36, .92, .64, .54, .50], [-.45, -.25, .10, .16, .12, .18, .38, .55])
tube([((0, y, z), r, r * .84) for y, r, z in zip(*PR)], "plumd", 12, W * .92, k=22)
for r_ in range(8):                                              # a breast of broad feathers, row over row, smaller and denser towards the neck
    y = .75 + .52 * r_; R1, zc = np.interp(y, PR[0], PR[1]), np.interp(y, PR[0], PR[2]); n_ = 7 if r_ < 5 else 6; w_ = R1 * 2.9 / n_ * .62
    for j in range(n_): a = (j - (n_ - 1) / 2 + (.25 if r_ % 2 else -.25)) * 2.9 / n_; n = unit(V(math.sin(a), .10, math.cos(a))); feather(V(math.sin(a) * R1, y, zc + math.cos(a) * R1 * .84) + n * .13, V(math.sin(a) * .1, -1, 0) + n * .26, n, w_ * 2.6, w_, "cdawn", 1, .22, .12, W * (.92 + .10 * ((j + r_) % 2) + .04 * R.rand()))
for r_ in range(3):                                              # and a cloak of long ones down its back
    y = 1.9 + .95 * r_; R1, zc = np.interp(y, PR[0], PR[1]), np.interp(y, PR[0], PR[2])
    for j in range(5): a = math.pi + (j - 2 + (.25 if r_ % 2 else -.25)) * .48; n = unit(V(math.sin(a), .10, math.cos(a))); feather(V(math.sin(a) * R1, y, zc + math.cos(a) * R1 * .84) + n * .12, V(math.sin(a) * .1, -1, 0) + n * .20, n, 1.75, .40, "fdawn", 1, .22, .08, W * (1.0 + .10 * (j % 2)))
done("dawnbreast", .4, .6)
head("plumd", "fdawn", W * 1.1, "eyef", 5); done("dawnhead", .22, .6)
x_, y_, w_, h_ = AT["fdawn"]                                      # a burning quill: two crossed vanes that taper to a point in front and to the bare shaft behind
for k in range(2):
    with at(m=rot("z", 90 * k)):
        for (z0, r0, v0), (z1, r1, v1) in zip(((-1.15, .045, 1), (-.30, .22, .62)), ((-.30, .22, .62), (1.15, .012, .06))):
            for q in (-1, 1): quad([(0, .03, z0), (q * r0, 0, z0), (q * r1, 0, z1), (0, .03, z1)], [(x_ + 8, y_ + h_ * v0 - .2), (x_ + 8 + q * min(5.5, r0 * 27), y_ + h_ * v0 - .2), (x_ + 8 + q * min(5.5, r1 * 27), y_ + h_ * v1), (x_ + 8, y_ + h_ * v1)], W * V(1.25, 1.12, .95), LEAF)
done("firequill", .1, 1.)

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
bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, "piercerb_kit.blend"))
open(sys.argv[1], "w", encoding="utf8").write("package com.newuniverse.nusmp.vfx.client.follower.magic;\n\n/** The solid things of the Heavenpiercer's second eleven attacks, modelled in Blender: docs/owner/art/follower_rework/heavenpiercer/kit/piercerb_kit.py writes this file. Drawn by PiercerBMoves.show. */\nfinal class PiercerBModels {\n    private PiercerBModels() {}\n\n" + "\n".join(lines) + "\n}\n")
