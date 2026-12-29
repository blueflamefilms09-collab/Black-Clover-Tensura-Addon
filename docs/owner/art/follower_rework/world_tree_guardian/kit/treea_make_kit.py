"""Models the solid things of the World-Tree Guardian's first ten attacks in Blender: the root arm and the wooden hand with its fingers, the roots and the knot of the basket cage, the moss mantle, the sapling in three ages with its apples, the turning slice of the
World-Tree, the river's crest, a silver fish, reeds and pebbles, the thin skipping slice, the notched trunk and its stump, the hooked root, the bough, leaf clumps, swing and nest of the canopy. Unwraps them onto magic_kit_treea.png, bakes the soft shade of joints
and corners into the corners' colours, saves treea_kit.blend beside this file and writes TreeAModels.java (drawn by Props.thing and TreeAMoves.bend).
  <python with bpy> treea_make_kit.py <TreeAModels.java to write> <magic_kit_treea.png>
Blocks, y up, the front looks along +z. The corners of a face: the lower edge first (0, 1), then the upper one (2, 3), so Props can cut it at any height. What is bent in the game (ROOT, HOOK, BOUGH) stands straight up here."""
import base64, gzip, math, os, struct, sys
import bpy, bmesh, numpy as np
from mathutils import Vector
from mathutils.bvhtree import BVHTree
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE); sys.dont_write_bytecode = True
from treea_paint import AT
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
def lump(c, r, cell, col=W, n=14, rough=.13, **q): u = [V(math.cos(i * 2.39996) * math.sqrt(1 - h * h), h, math.sin(i * 2.39996) * math.sqrt(1 - h * h)) for i in range(n) for h in [1 - 2 * (i + .5) / n]]; hull([V(c) + v * V(r) * R.uniform(1 - rough, 1 + rough) for v in u], cell, col, **q)
def lock(b, d, l, w, cell, col=W, bend=(0, 0, 0), flat=.6, kind=MATTE, up=(0, 1, 0)):
    """a tuft of fur, a tooth, a horn: four sides, thick in its first third, bent, with a point"""
    b, d, bend = V(b), unit(V(d)), V(bend); s = np.cross(d, V(up)); s = unit(s if np.linalg.norm(s) > .1 else np.cross(d, V(1, 0, .2))); f = np.cross(s, d); at = lambda k: b + d * l * k + bend * l * k * k; ring = lambda k, h: [at(k) + s * w * h, at(k) + f * w * h * flat, at(k) - s * w * h, at(k) - f * w * h * flat]
    loft([ring(0, .8), ring(.38, 1), ring(1, .02)], cell, col, kind, caps=(False, False), axis=(b, at(1) - b, np.linalg.norm(at(1) - b)), k=20)
def face(p, n, cell, uv=None, col=W, kind=MATTE):
    """one face that looks along n; uv: corners 0..1 of the cell, u to the right, v up"""
    p = [V(x) for x in p]; x, y, a, b = AT[cell]; uv = uv or [(0, 0), (1, 0), (1, 1), (0, 1)]; uv = [(x + .2 + u * (a - .4), y + b - .2 - v * (b - .4)) for u, v in uv]
    if np.cross(p[2] - p[0], p[3] - p[1]) @ V(n) < 0: p, uv = p[::-1], uv[::-1]; col = col[::-1] if np.ndim(col[0]) else col
    quad(p, uv, col, kind)
def lower():
    for i, (p, uv, c, a, k) in enumerate(Q): s = max(range(4), key=lambda s: p[(s + 2) % 4][1] + p[(s + 3) % 4][1] - p[s][1] - p[(s + 1) % 4][1]); o = [(s + j) % 4 for j in range(4)]; Q[i] = ([p[j] for j in o], [uv[j] for j in o], [c[j] for j in o], a, k)
def done(name, far=.3, low=.5): global part; lower(); MODELS[name] = (list(Q), far, low); Q.clear(); part = 0
# ------------------------------------------------------------------ parts of wood and leaf that many things use
def limb(pts, half, cell="bark", sides=7, k=40, rough=.12, col=W, ends=(None, None), flat=1., turn=0., kind=MATTE):
    """a grown limb through the points: rings that share their corners, bark that runs along it; ends = the picture of a cut end"""
    P = [V(p) for p in pts]; half = half if np.ndim(half) else [half] * len(P); rings = []; x = None; X0, Y0, CW, CH = AT[cell]
    for i, p in enumerate(P):
        d = unit(P[min(i + 1, len(P) - 1)] - P[max(i - 1, 0)]); x = (V(1, 0, 0) if abs(d[0]) < .8 else V(0, 0, 1)) if x is None else x; x = unit(x - d * (d @ x)); y = np.cross(x, d)
        rings.append([p + (x * math.cos(T * j / sides + turn) + y * flat * math.sin(T * j / sides + turn)) * half[i] * (1 + (R.rand() - .5) * 2 * rough) for j in range(sides)])
    v = R.rand() * CH
    for i in range(len(P) - 1):
        l = min(CH - .4, np.linalg.norm(P[i + 1] - P[i]) * k); v = 0 if v + l > CH - .4 else v
        for j in range(sides):
            a, b = j, (j + 1) % sides; w = min(CW - .4, T * max(half[i], half[i + 1]) / sides * k); u = (j * 11) % max(1, CW - w - .4); w0, w1 = [min(1, half[q] / max(half[i], half[i + 1], 1e-6)) * w / 2 for q in (i, i + 1)]; m = X0 + .2 + u + w / 2; y0, y1 = Y0 + CH - .2 - v, Y0 + CH - .2 - v - l
            f = [rings[i][a], rings[i][b], rings[i + 1][b], rings[i + 1][a]]; uv = [(m - w0, y0), (m + w0, y0), (m + w1, y1), (m - w1, y1)]
            if np.cross(f[2] - f[0], f[3] - f[1]) @ (sum(f) / 4 - (P[i] + P[i + 1]) / 2) < 0: f = [f[q] for q in (1, 0, 3, 2)]; uv = [uv[q] for q in (1, 0, 3, 2)]
            quad(f, uv, V(col) * (1 + (R.rand() - .5) * .16), kind)
        v += l
    for e, c in enumerate(ends):
        if c: cap(rings[-e], c, (P[0] - P[1]) if e == 0 else (P[-1] - P[-2]))
    return rings
def cap(ring, cell, n, col=W):
    """a flat end, its picture round the middle"""
    c = sum(ring) / len(ring); n = unit(V(n)); s = unit(ring[0] - c); t = np.cross(n, s); X, Y, a, b = AT[cell]; r = max(np.linalg.norm(p - c) for p in ring); uv = [(X + a / 2 + (p - c) @ s / r * (a / 2 - .4), Y + b / 2 - (p - c) @ t / r * (b / 2 - .4)) for p in ring]; N = len(ring)
    for i in range(1, N - 1, 2):
        q = [0, i, i + 1, i + 2 if i + 2 < N else i + 1]; f = [ring[j] for j in q]; w = [uv[j] for j in q]
        if np.cross(f[2] - f[0], f[2] - f[1]) @ n > 0 if len(set(q)) < 4 else np.cross(f[2] - f[0], f[3] - f[1]) @ n < 0: f = f[::-1]; w = w[::-1]
        if len(set(q)) < 4 and np.cross(f[1] - f[0], f[2] - f[0]) @ n < 0 and np.linalg.norm(f[0] - f[1]) > 1e-6: f = f[::-1]; w = w[::-1]
        quad(f, w, col)
def card(foot, up, side, w, h, cell, col=W, bend=0., kind=LEAF, uv=(0, 0, 1, 1)):
    """a cut-out that stands on its foot, in two pieces when it bends (bend = how far its tip leans along its own front)"""
    foot, up, side = V(foot), unit(V(up)), unit(V(side)); n = np.cross(side, up); u0, v0, u1, v1 = uv; at = lambda s, k: foot + side * s * w / 2 + up * h * k + n * bend * k * k
    for a, b in ((0, .5), (.5, 1)) if bend else ((0, 1),): face([at(-1, a), at(1, a), at(1, b), at(-1, b)], n, cell, [(u0, v0 + (v1 - v0) * a), (u1, v0 + (v1 - v0) * a), (u1, v0 + (v1 - v0) * b), (u0, v0 + (v1 - v0) * b)], col, kind)
def clump(c, r, twigs=7, n=16, cell="leafs", tone=1., low=.62):
    """a heap of leaves: a firm body, darker below, and twigs that break its outline"""
    c, r = V(c), V(r) if np.ndim(r) else V(r, r * .74, r); a = len(Q); lump(c, r, cell, n=n, rough=.17, k=22, tint=.07)
    for i in range(a, len(Q)): Q[i] = (*Q[i][:2], [V(1, 1, 1) * tone * mix(low, 1.12, min(1, max(0, .5 + .5 * (p[1] - c[1]) / r[1]))) * (V(1, 1, .92) if p[1] > c[1] else V(.9, 1, 1)) for p in Q[i][0]], *Q[i][3:])
    for i in range(twigs):
        h = .75 - 1.35 * (i + .5) / twigs; g = i * 2.39996 + R.rand(); o = V(math.cos(g) * math.sqrt(1 - h * h), h, math.sin(g) * math.sqrt(1 - h * h)); t_ = unit(np.cross(o, V(0, 1, 0))) * (1 if i % 2 else -1); d = unit(o * .55 + t_ * .75 - V(0, .25, 0)); s = r.mean() * R.uniform(.52, .72); s_ = unit(np.cross(d, o)); card(c + o * r * .80, d, s_, s * 1.5, s, "sprig", V(1, 1, 1) * tone * (.86 + .2 * h), bend=-.12)
def cutend(p, d, r, n=7): d = unit(V(d)); x = unit(np.cross(d, V(.3, .9, .2))); y = np.cross(d, x); return [V(p) + (x * math.cos(T * i / n) + y * math.sin(T * i / n)) * r for i in range(n)]
def mushroom(p, up, r, h, cell="cap"):
    p, up = V(p), unit(V(up)); x = unit(np.cross(up, V(.3, .1, .9))); y = np.cross(up, x); g = lambda q, k, n=6: [p + up * k + (x * math.cos(T * i / n) + y * math.sin(T * i / n)) * q for i in range(n)]
    loft([g(r * .3, 0), g(r * .24, h * .7)], "gill", caps=(False, False), axis=(p, up, h)); loft([g(r * .25, h * .62), g(r, h * .62), g(r * .82, h * .95), g(r * .3, h * 1.18)], cell, caps=(False, True), k=14)
def sidelimb(P, i, a, l, r, cell="bark", lean=.6, sides=5): p = V(P[i]); d = V(math.cos(a), lean, math.sin(a)); limb([p, p + d * l * .45, p + d * l * .8 + V(0, .1 * l, 0), p + d * l + V(0, .32 * l, 0)], [r, r * .75, r * .45, .012], cell, sides, k=48)

# ------------------------------------------------------------------ 1. the root that is bent in the game: four blocks high, knotted, with side roots that lie against it
N = 10; P = [(.05 * math.sin(i * 1.9), 4 * i / N, .05 * math.cos(i * 2.3)) for i in range(N + 1)]; rad = [.30 * (1 - .62 * (i / N) ** 1.2) * (1 + .13 * math.sin(i * 2.4)) for i in range(N)] + [.03]; limb(P, rad, "bark", 7, 34, .10)
for i, a, l in ((2, .4, .75), (3, 3.4, .6), (5, 1.7, .7), (6, 4.6, .5), (8, 2.9, .42)): sidelimb(P, i, a, l, .10 - .006 * i)
done("root", .35, .5)
# the wooden hand: palm (wrist in the origin, y to the knuckles, z the side the fingers close to), one link of a finger, a tip, a knot
rows = [(V(0, -.25, 0), .30, .27), (V(0, .05, -.02), .36, .28), (V(0, .40, -.03), .54, .30), (V(0, .78, -.02), .62, .27), (V(0, .98, 0), .58, .20)]; loft([[c + V(math.cos(T * j / 9) * a, 0, math.sin(T * j / 9) * b) * (1 + .10 * (R.rand() - .5)) for j in range(9)] for c, a, b in rows], "bark", W * 1.05, caps=(False, True), k=34)
for x in (-.40, -.13, .14, .41): limb([(x * .55, .0, -.24), (x * .85, .42, -.33), (x, .80, -.27), (x * 1.02, .98, -.13)], [.05, .10, .13, .10], "barkm" if x in (-.13,) else "bark", 6, 40, .08)          # the sinews on its back: roots
lump((.0, .33, -.33), (.15, .17, .09), "barkm", n=12); mushroom((-.33, .42, -.36), (-.3, .2, -1), .10, .13); card((.12, .34, -.40), (.2, .7, -1), (1, .1, .1), .24, .34, "fern", bend=.05)
done("palm", .35, .5)
def link(l, r0, r1, name): lump((0, 0, 0), (r0 * 1.22, r0 * 1.1, r0 * 1.22), "bark", W * 1.08, n=12, rough=.10, k=36); limb([(0, .02, 0), (.01, l * .5, -.01), (0, l, 0)], [r0 * .92, r1 * .86, r1], "bark", 7, 38, .06); done(name, .2, .55)
link(.55, .175, .150, "link"); link(.42, .155, .125, "link2")
lump((0, 0, 0), (.16, .15, .16), "bark", W * 1.08, n=12, k=36); limb([(0, .02, 0), (0, .24, 0), (0, .42, .03), (0, .56, .10)], [.13, .12, .075, .012], "bark", 7, 38, .06); done("tip", .2, .55)
# a sod with its earth, a clod, a splinter, a pebble
def ring(r, y, n, q=.18): return [V(math.cos(T * j / n) * r, y, math.sin(T * j / n) * r) * (1 + q * (R.rand() - .5) * V(1, .3, 1)) for j in range(n)]
A, B, C = ring(.20, -.24, 7), ring(.40, -.02, 7), ring(.40, .09, 7); loft([A, B], "dirt", caps=(True, False), k=36); loft([B, C], "sod", W * .8, caps=(False, True), k=40)
for a, s in ((.4, .26), (2.3, .3), (4.4, .24)): card((math.cos(a) * .2, .07, math.sin(a) * .2), (math.cos(a) * .3, 1, math.sin(a) * .3), (math.sin(a), 0, -math.cos(a)), s, s * 1.3, "reed", bend=.05)
done("sod", .2, .55); lump((0, 0, 0), (.20, .16, .20), "dirt", n=10, rough=.25, k=36); done("clod", .2, .6)
lock((0, -.25, 0), (0, 1, 0), .55, .06, "splint", flat=.5); lock((.03, -.22, 0), (.2, -1, .1), .18, .05, "splint", flat=.5); done("splinter", .1, .8); lump((0, 0, 0), (.20, .12, .16), "stone", n=11, rough=.16, k=40); done("pebble", .2, .7)
# the knot on top of the basket: three bark loops through one another and a burl
for a in range(3):
    q = a * T / 6; d = V(math.cos(q), 0, math.sin(q)); limb([d * math.cos(T * i / 10) * .52 * (1 + .1 * math.sin(3 * i)) + V(0, .30 + math.sin(T * i / 10) * .34, 0) + np.cross(d, V(0, 1, 0)) * .10 * math.sin(T * i / 5 + a) for i in range(11)], [.13 + .02 * math.sin(i) for i in range(11)], "bark", 6, 36, .08)
lump((0, .30, 0), (.30, .26, .30), "barkm", n=14, k=34); lock((.1, .5, 0), (.4, 1, .1), .5, .07, "bark"); lock((-.1, .5, .1), (-.5, 1, .3), .42, .06, "bark"); card((.05, .6, 0), (.1, 1, .2), (1, 0, .3), .42, .46, "sprig", bend=.08); card((-.1, .55, .1), (-.5, 1, .3), (.4, 0, 1), .36, .4, "sprig", bend=.08); done("knot", .3, .5)
# a leaf by itself, folded along its rib and bent
for s in (1, -1):
    for (y0, z0), (y1, z1) in (((0, 0), (.45, .06)), ((.45, .06), (.8, 0))): X, Y, a, b = AT["leaf"]; f = [V(0, y0, z0), V(s * .22, y0, z0 + .07), V(s * .22, y1, z1 + .07), V(0, y1, z1)]; u = [(X + 12, Y + b - .3 - y0 / .8 * (b - .6)), (X + 12 + s * 11.7, Y + b - .3 - y0 / .8 * (b - .6)), (X + 12 + s * 11.7, Y + b - .3 - y1 / .8 * (b - .6)), (X + 12, Y + b - .3 - y1 / .8 * (b - .6))]; quad(f, u, W * (1.05 if s > 0 else .92), LEAF)
done("leaf", .1, 1)

# ------------------------------------------------------------------ 3. the moss mantle: three shaggy tiers over dark lining, open in front, shoulder plates of bark, mushrooms, ferns. y 0 = the ground
G = [math.radians(a) for a in np.linspace(38, 322, 12)]                                    # 0 = in front
def tier(rows, cell, tone, hem, hemw=0.):
    pt = lambda a, r, y, s=1.: V(math.sin(a) * r * 1.02 * s, y + .07 * math.sin(a * 5 + y * 9), math.cos(a) * r * .88 * s)
    for (r0, y0), (r1, y1) in zip(rows, rows[1:]):
        for i, (a, b) in enumerate(zip(G, G[1:])):
            wob = lambda q, r: r * (1 + .05 * math.sin(q * 7 + r * 20)); f = [pt(a, wob(a, r0), y0), pt(b, wob(b, r0), y0), pt(b, wob(b, r1), y1), pt(a, wob(a, r1), y1)]; n = V(math.sin((a + b) / 2), .2, math.cos((a + b) / 2)); X, Y, w, h = AT[cell]; u = (i * 13) % 34 / 48; v = R.rand() * .4; face(f, n, cell, [(u, v), (u + .29, v), (u + .29, v + .6), (u, v + .6)], V(1, 1, 1) * tone * R.uniform(.92, 1.08)); face([p * V(.95, 1, .95) for p in f], -n, "moss", None, W * .42)
    r0, y0 = rows[0]
    for i, (a, b) in enumerate(zip(G, G[1:])):
        for lift, s, t in ((.10, 1.03, .80), (.0, .99, .62)): d_ = [.16 * math.sin(q * 11.3 + y0 * 21 + s * 40) + .09 * math.sin(q * 23.7 + y0 * 5) for q in (a, b)]; f = [pt(a, r0 + hemw + d_[0] * .2, max(.0, y0 - hem + lift - .05 + d_[0]), s), pt(b, r0 + hemw + d_[1] * .2, max(.0, y0 - hem + lift - .05 + d_[1]), s), pt(b, r0, y0 + .06 + lift, s), pt(a, r0, y0 + .06 + lift, s)]; u = ((i * 17 + 9 * s) % 32) / 48; face(f, V(math.sin(a), 0, math.cos(a)), "shag", [(u, 0), (u + .33, 0), (u + .33, 1), (u, 1)], [W * tone * t * q for q in (1.05, 1.05, .52, .52)], LEAF)
tier([(1.07, .34), (1.00, .70), (.94, 1.06)], "moss", 1.20, .36, .04); part = 1
tier([(1.03, .92), (.95, 1.14), (.87, 1.38)], "moss", 1.30, .46, .03); part = 2
tier([(.96, 1.36), (.84, 1.54), (.60, 1.70), (.46, 1.82)], "moss", 1.36, .46, .03)
for x, y, z, r in ((.46, 1.50, .36, .20), (-.46, 1.50, .36, .20), (.24, 1.36, .44, .18), (-.24, 1.36, .44, .18), (0, 1.27, .46, .17)): lump((x, y, z), (r, r * .8, r * .7), "moss", W * 1.1, n=10, rough=.2, k=40)      # it is closed over his chest by a thick braid of moss
mushroom((.05, 1.30, .56), (.1, .5, 1), .10, .10)
for s in (1, -1):                                                                          # three plates of bark a side, one over the other like the scales of a cone
    for j, (r, y, tip, w_) in enumerate(((.86, 1.40, .30, .42), (.72, 1.58, .27, .38), (.55, 1.73, .22, .32))):
        rows = []
        for k_, (o, dy, wd) in enumerate(((tip, -.20, .55), (tip * .62, -.03, 1.), (0, .06, .85))): rows.append([V(s * (r + o), y + dy + .05 * (1 - abs(q)), q * w_ * wd) for q in (-1, -.5, 0, .5, 1)])
        for a, b in zip(rows, rows[1:]):
            for q in range(4): f = [a[q], a[q + 1], b[q + 1], b[q]]; n = V(s * .6, 1, 0); face(f, n, "barkm" if j == 2 else "bark", [(q * .2, 0), (q * .2 + .2, 0), (q * .2 + .2, .5), (q * .2, .5)] if a is rows[0] else [(q * .2, .5), (q * .2 + .2, .5), (q * .2 + .2, 1), (q * .2, 1)], W * (1.0 + .08 * j)); face([p - V(s * .02, .05, 0) for p in f], -n, "bark", None, W * .4)
        e = rows[0]; [face([e[q] - V(s * .02, .05, 0), e[q + 1] - V(s * .02, .05, 0), e[q + 1], e[q]], V(s, 0, 0), "splint", [(q * .25, 0), (q * .25 + .25, 0), (q * .25 + .25, .2), (q * .25, .2)], W * .72) for q in range(4)]
    mushroom((s * .92, 1.62, .16), (s * .3, 1, .2), .17, .24); mushroom((s * 1.02, 1.52, -.14), (s * .5, 1, -.1), .12, .17); mushroom((s * .80, 1.76, -.22), (s * .1, 1, -.3), .10, .16)
    for g, h, z in ((.2, .62, -.30), (.9, .50, .02), (-.5, .56, -.42)): card((s * .72, 1.74, z), (s * .55, 1, g - .5), (.2, 0, 1), .36, h, "fern", bend=-.18)
for a, y, r, h in ((2.7, 1.62, .74, .52), (3.6, 1.60, .74, .5), (3.15, 1.18, .97, .4), (2.2, .98, .98, .4), (4.2, .95, .98, .42)): d = V(math.sin(a), 0, math.cos(a)); card(d * r + V(0, y, 0), d * .9 + V(0, 1, 0), V(d[2], 0, -d[0]), h * .7, h, "fern", bend=-.14)
for a, y, r in ((3.0, 1.34, .92), (3.45, 1.30, .94), (2.0, .74, 1.05)): d = V(math.sin(a), 0, math.cos(a)); mushroom(d * r + V(0, y, 0), d + V(0, .8, 0), .13, .2)
done("mantle", .3, .5)
lump((0, 0, 0), (.16, .12, .16), "moss", n=10, rough=.2, k=40); done("tuft", .2, .6)

# ------------------------------------------------------------------ 4. the sapling in three ages, its apple and its blossom
for s in (1, -1): card((0, .42, 0), (s, .75, .1), (0, 0, 1), .34, .52, "leaf", W * (1.1 if s > 0 else .95), bend=.12)
limb([(0, -.1, 0), (.03, .2, .02), (0, .46, 0)], [.05, .042, .03], "sod", 5, 30, .05); card((0, .42, 0), (.1, 1, .3), (1, 0, .2), .16, .26, "leaf", W * 1.15); done("sprout", .2, .7)
P = [(0, -.1, 0), (.06, .45, .02), (-.02, 1.0, .03), (.03, 1.5, 0)]; limb(P, [.13, .085, .07, .05], "bark", 6, 40, .08); limb([P[2], (.25, 1.35, .1), (.38, 1.6, .12)], [.05, .04, .02], "bark", 5); limb([P[2], (-.26, 1.4, -.1), (-.36, 1.62, -.12)], [.05, .04, .02], "bark", 5)
clump((.02, 1.85, 0), .42, 6, 12, tone=1.12); clump((.42, 1.68, .14), .28, 4, 10, tone=1.18); clump((-.42, 1.68, -.14), .30, 4, 10, tone=1.06); done("young", .4, .6)
P = [(0, -.25, 0), (.03, .1, .02), (.12, .7, .04), (.0, 1.3, .10), (-.06, 1.9, .02), (.02, 2.5, 0)]; limb(P, [.44, .29, .22, .20, .19, .13], "bark", 8, 34, .08)
for a in range(5): g = a * T / 5 + .3; d = V(math.cos(g), 0, math.sin(g)); limb([d * .16 + V(0, .22, 0), d * .42 + V(0, .07, 0), d * .78 + V(0, -.08, 0)], [.14, .10, .03], "bark", 5, 40)
A = [((1.05, 2.75, .25), .82), ((-.98, 2.70, -.15), .86), ((.10, 2.75, 1.02), .76), ((-.05, 2.80, -.98), .78), ((.05, 3.55, .05), .98)]
for c, r in A: c = V(c); limb([(-.03, 1.75, .03), mix(V(-.03, 1.8, .03), c, .55) - V(0, .12, 0), c], [.13, .09, .04], "bark", 5, 36, .06, ends=(None, None))
for j, (c, r) in enumerate(A): clump(c, r, 8, 16, tone=(1.05, .98, 1.12, .92, 1.16)[j])
part = 1
for i in range(17):                                                                        # blossoms on the outside of the crown
    c, r = A[i % 5]; g = i * 2.39996 + .5; h = .55 - 1.1 * ((i * .618) % 1) + (.25 if i % 5 == 4 else 0); o = V(math.cos(g) * math.sqrt(1 - h * h), h, math.sin(g) * math.sqrt(1 - h * h)); c = V(c)
    if o @ (c - V(0, 2.9, 0)) < -.1: o = -o * V(1, -1, 1)
    p = c + o * V(r, r * .74, r) * 1.02; s = unit(np.cross(o, V(.2, 1, .1))); card(p - np.cross(s, o) * .19, np.cross(s, o), s, .38, .38, "bloss", W)
done("tree", .5, .5)
g = lambda r, y, n=7: [V(math.cos(T * i / n) * r, y, math.sin(T * i / n) * r) for i in range(n)]; loft([g(.05, -.15), g(.15, -.10), g(.185, .03), g(.14, .14), g(.04, .11)], "apple", k=56, kind=METAL); limb([(0, .10, 0), (.02, .24, 0)], [.022, .018], "bark", 4); card((.02, .2, 0), (1, .5, .2), (0, 0, 1), .14, .22, "leaf", bend=.05); done("apple", .15, .8)
for i in range(5): a = i * T / 5; d = V(math.cos(a), 0, math.sin(a)); s = V(-d[2], 0, d[0]); face([d * .03 - s * .03, d * .03 + s * .03, d * .2 + s * .10 + V(0, .07, 0), d * .2 - s * .10 + V(0, .07, 0)], (0, 1, 0), "bloss", [(.42, .3), (.58, .3), (.72, .02), (.28, .02)], W, LEAF)
done("flower", .1, 1)

# ------------------------------------------------------------------ 5. the slice of the World-Tree, 1.9 in radius: bark rim, two rings and the heart, each turns by itself round z. A notch with the river in it runs across each; when all four stand in line it is locked
def annulus(r0, r1, z, n, name, shine=1.):
    """front and back of a ring, its picture from the slice, and the walls of its step"""
    X, Y, a, b = AT["ring"]; q = lambda i, r, s, zz=None: V(math.cos(T * i / n) * r, math.sin(T * i / n) * r, s * (z if zz is None else zz)); U = lambda p: (X + 48 + p[0] / 1.72 * 47, Y + 48 - p[1] / 1.72 * 47)
    for s in (1, -1):
        for i in range(n):
            f = [q(i, r0, s), q(i, r1, s), q(i + 1, r1, s), q(i + 1, r0, s)]; uv = [U(p) for p in f]
            if np.cross(f[2] - f[0], f[3] - f[1])[2] * s < 0: f, uv = f[::-1], uv[::-1]
            quad(f, uv, W * shine * (1 + .05 * math.sin(i * 2.1)))
            for r, w_ in ((r1, 1), (r0, -1)):
                if r < .02: continue
                f = [q(i, r, s, z - .09), q(i + 1, r, s, z - .09), q(i + 1, r, s), q(i, r, s)]; o = V(math.cos(T * (i + .5) / n), math.sin(T * (i + .5) / n), 0) * w_; face(f, o, "gold", [(i % 3 * .3, .1), (i % 3 * .3 + .3, .1), (i % 3 * .3 + .3, .9), (i % 3 * .3, .9)], W * .82, METAL)
        for e in (1, -1):                                                                  # the notch: a bed with the river in it, and gold teeth on both sides
            for u in ((r0 + .02, r1 - .02),): f = [V(-.085, e * u[0], s * (z + .015)), V(.085, e * u[0], s * (z + .015)), V(.085, e * u[1], s * (z + .015)), V(-.085, e * u[1], s * (z + .015))]; X2, Y2, a2, b2 = AT["river"]; o_ = (r0 * 20) % 20; L = (u[1] - u[0]) * 34; uv2 = [(X2 + 1 + o_, Y2 + 15.6), (X2 + 1 + o_, Y2 + .4), (X2 + 1 + o_ + L, Y2 + .4), (X2 + 1 + o_ + L, Y2 + 15.6)]; f, uv2 = (f, uv2) if np.cross(f[2] - f[0], f[3] - f[1])[2] * s > 0 else (f[::-1], uv2[::-1]); quad(f, uv2, W * 1.1, GEM)
            if r0 > .1:
                for x in (.12, -.12): p, d = V(x, e * (r0 + r1) / 2, 0), (r1 - r0) / 2 - .02; f = [V(x - .035, p[1] - d, s * (z + .03)), V(x + .035, p[1] - d, s * (z + .03)), V(x + .035, p[1] + d, s * (z + .03)), V(x - .035, p[1] + d, s * (z + .03))]; face(f, (0, 0, s), "gold", None, W, METAL); side = V(math.copysign(1, x), 0, 0); face([V(x + side[0] * .035, p[1] - d, s * (z - .01)), V(x + side[0] * .035, p[1] + d, s * (z - .01)), V(x + side[0] * .035, p[1] + d, s * (z + .03)), V(x + side[0] * .035, p[1] - d, s * (z + .03))], side, "gold", None, W * .7, METAL)
def loop(rows, n, cell, tone, pv):
    """a turned body round z through (radius, z) rows"""
    for j, ((r0, z0), (r1, z1)) in enumerate(zip(rows, rows[1:])):
        for i in range(n):
            wob = lambda i, r: r * (1 + .022 * math.sin((i % n) * 2.9) + .016 * math.sin((i % n) * 5.3 + 1)); q = lambda i, r, z: V(math.cos(T * i / n) * wob(i, r), math.sin(T * i / n) * wob(i, r), z); f = [q(i, r0, z0), q(i + 1, r0, z0), q(i + 1, r1, z1), q(i, r1, z1)]; m = T * (i + .5) / n; o = V(math.cos(m) * (z1 - z0), math.sin(m) * (z1 - z0), -(r1 - r0)); u = (i % 6) / 6; face(f, o if (z1 - z0) > 0 or r1 != r0 else o, cell[j] if isinstance(cell, list) else cell, [(u, pv[j]), (u + 1 / 6, pv[j]), (u + 1 / 6, pv[j + 1]), (u, pv[j + 1])], W * tone * (1 + .06 * math.sin(i * 1.7)))
loop([(1.62, -.16), (1.72, -.27), (1.92, -.20), (1.97, 0), (1.92, .20), (1.72, .27), (1.62, .16)], 18, "rim", 1.12, [1, .8, .5, .3, .5, .8, 1])
for s in (1, -1):
    for e in (1, -1): X2, Y2, a2, b2 = AT["river"]; f = [V(-.10, e * 1.60, s * .23), V(.10, e * 1.60, s * .23), V(.10, e * 1.93, s * .285), V(-.10, e * 1.93, s * .285)]; uv2 = [(X2 + 1, Y2 + 15.6), (X2 + 1, Y2 + .4), (X2 + 14, Y2 + .4), (X2 + 14, Y2 + 15.6)]; f, uv2 = (f, uv2) if np.cross(f[2] - f[0], f[3] - f[1])[2] * s > 0 else (f[::-1], uv2[::-1]); quad(f, uv2, W * 1.1, GEM)
for a in (.35, .9, 2.0, 2.6, 3.9, 5.2): d = V(math.cos(a), math.sin(a), 0); lump(d * 1.84 + V(0, 0, .12 * math.sin(a * 5)), (.24, .13, .24) if abs(d[1]) > .6 else (.13, .26, .24), "moss", n=11, k=36)
for a in (.62, 1.15, 2.3): d = V(math.cos(a), math.sin(a), 0); mushroom(d * 1.90 + V(0, 0, .1), d + V(0, .5, .2), .13, .2)
card((1.28, 1.42, 0), (.5, 1, 0), (0, .2, 1), .46, .56, "sprig", bend=.08); card((-1.2, 1.5, .05), (-.5, 1, 0), (.5, .2, 1), .42, .5, "sprig", bend=.08); done("slabrim", .3, .55)
annulus(1.15, 1.63, .19, 16, "a"); done("slaba", .2, .75); annulus(.66, 1.14, .23, 14, "b", 1.06); done("slabb", .2, .75); annulus(.0, .65, .28, 12, "c", 1.12); done("slabc", .2, .8)

# ------------------------------------------------------------------ 6. the river's blade: a thin crest that leans forward, z ahead; fish, tail, reeds
B_ = [(-3.4, -.1), (-2.3, .62), (-1.3, 1.42), (-.4, 2.25), (.4, 2.9), (1.15, 3.2), (1.75, 2.98), (2.05, 2.42)]; F_ = [(1.5, -.1), (.85, .36), (.50, .9), (.40, 1.5), (.55, 2.1), (.9, 2.5), (1.35, 2.66), (1.95, 2.38)]; H_ = (.86, .80, .70, .58, .47, .38, .26, .05)      # a wave that stands on the line and curls over: its back, its hollow front, half its thickness
def cr(i, q, s): k, w_ = ((0, 0), (.22, .78), (.52, 1), (.82, .74), (1, 0))[q]; return V(s * w_ * H_[i], mix(B_[i][1], F_[i][1], k), mix(B_[i][0], F_[i][0], k))
for s in (1, -1):
    for i in range(7):
        for q in range(4): f = [cr(i, q, s), cr(i, q + 1, s), cr(i + 1, q + 1, s), cr(i + 1, q, s)]; face(f, V(s, 0, (q - 1.5) * .9), "river", [(i / 7, q / 4), (i / 7, q / 4 + .25), (i / 7 + 1 / 7, q / 4 + .25), (i / 7 + 1 / 7, q / 4)], W * (1.12, 1, .9, .72)[q])
part = 1
for j, (k, l) in enumerate(((2.5, .42), (3.2, .50), (3.9, .58), (4.5, .66), (5.1, .62), (5.6, .66), (6.1, .56), (6.6, .50), (7, .46))):              # fingers of foam that hang over its edge
    i = min(6, int(k)); c = V(.10 * (-1) ** j, *(mix(V(*B_[i][::-1]), V(*B_[i + 1][::-1]), k - i))); lock(c - V(0, .10, .12), (.35 * (-1) ** j, .55 - .16 * k, 1), l, .15, "dew", W, bend=(0, -.42, .10), flat=.8)
done("crest", .3, .8)
rows = [(-.52, .035, .07), (-.36, .07, .12), (-.12, .115, .19), (.12, .12, .20), (.30, .10, .16), (.46, .045, .07)]
for (z0, a0, b0), (z1, a1, b1) in zip(rows, rows[1:]):
    for i in range(8): p = lambda z, a, b, q: V(math.sin(T * q / 8) * a, math.cos(T * q / 8) * b, z); f = [p(z0, a0, b0, i), p(z0, a0, b0, i + 1), p(z1, a1, b1, i + 1), p(z1, a1, b1, i)]; u = lambda z: (z + .52) / .98; v = lambda q: .5 + .48 * math.cos(T * q / 8); face(f, V(math.sin(T * (i + .5) / 8), math.cos(T * (i + .5) / 8), 0), "fish", [(u(z0), v(i)), (u(z0), v(i + 1)), (u(z1), v(i + 1)), (u(z1), v(i))], W, METAL)
card((0, .12, .02), (0, 1, -.7), (0, .35, 1), .30, .24, "fin"); card((.10, -.06, .12), (1, -.7, -.6), (0, .1, 1), .16, .22, "fin"); card((-.10, -.06, .12), (-1, -.7, -.6), (0, .1, 1), .16, .22, "fin"); done("fish", .2, .8)
card((0, 0, .02), (0, 0, -1), (0, 1, 0), .44, .36, "fin"); done("fishtail", .1, 1)
for a in (0, 1.05, 2.1): card((.08 * math.cos(a * 2), -.08, .08 * math.sin(a * 2)), (.12 * math.cos(a), 1, .12 * math.sin(a)), (math.cos(a), 0, math.sin(a)), .62, 1.25 - .12 * a, "reed", bend=.10)
done("reeds", .2, .8)

# ------------------------------------------------------------------ 7. the thin slice: .55 in radius, bark round it, rings on both sides
def disc(r, z, n, s): X, Y, a, b = AT["ring"]; q = [V(math.cos(T * i / n) * r, math.sin(T * i / n) * r, z * s) for i in range(n)]; [quad(f, uv, W * 1.06) for i in range(n // 2 - 1) for f, uv in [(lambda f: (f if s > 0 else f[::-1], [(X + 48 + p[0] / r * 46, Y + 48 - p[1] / r * 46) for p in (f if s > 0 else f[::-1])]))([q[i], q[i + 1], q[n - 2 - i], q[n - 1 - i]])]]
disc(.50, .075, 14, 1); disc(.50, .075, 14, -1); loop([(.50, -.075), (.57, -.06), (.57, .06), (.50, .075)], 14, "rim", 1.15, [.9, .7, .3, .1]); done("slice", .15, .75)

# ------------------------------------------------------------------ 8. the trunk, 6.6 long, y 0 = where it was hewn (a pale wedge), and the stump it leaves
P = [(0, .05, 0), (.02, .55, 0), (-.05, 1.3, .03), (.03, 2.4, -.02), (.0, 3.6, .05), (-.04, 4.8, 0), (.02, 5.8, .03), (.0, 6.6, .0)]; rg = limb(P[1:], [.66, .60, .56, .53, .50, .46, .45], "bark", 10, 26, .07, ends=(None, None)); cap(rg[-1], "ring", (0, 1, 0))
for i in range(10): j = (i + 1) % 10; a, b = rg[0][i], rg[0][j]; lo = lambda p: V(p[0] * .28, .02 + .22 * R.rand() * 0, p[2] * .28 - .12); face([lo(a), lo(b), b, a], (a + b) / 2 - V(0, .3, 0), "splint", [(i % 3 * .3, 0), (i % 3 * .3 + .3, 0), (i % 3 * .3 + .3, 1), (i % 3 * .3, 1)], W * (.9 + .1 * (i % 2)))
for a, l in ((.3, .4), (1.4, .55), (2.6, .35), (3.9, .5), (5.2, .45)): lock((math.cos(a) * .12, .16, math.sin(a) * .12 - .1), (math.cos(a) * .3, -1, math.sin(a) * .3), l, .07, "splint", flat=.5)
for y, a, l, r in ((2.7, .4, .9, .17), (3.5, 2.9, .7, .15), (4.5, 5.0, 1.05, .15), (5.4, 1.6, .8, .13)):                   # broken branches: two with their twigs still on
    d = V(math.cos(a), .75, math.sin(a)); p = V(math.cos(a) * .36, y, math.sin(a) * .36); q = p + unit(d) * l; limb([p, mix(p, q, .5) + V(0, -.04, 0), q], [r, r * .8, r * .7], "bark", 6, 36, .06, ends=(None, "end"))
    lock(q, d, .24, .05, "splint", flat=.6); s_ = unit(np.cross(d, V(0, 1, 0))); card(mix(p, q, .75), d + s_ * .8, V(0, 1, 0) + d * .1, .62, .7, "sprig", bend=.1); card(mix(p, q, .55), d - s_ * .9, V(0, 1, 0), .52, .6, "sprig", W * .9, bend=.1)
for y, a in ((1.3, 4.2), (1.55, 4.6), (1.15, 4.75), (3.1, 4.3)): d = V(math.cos(a), 0, math.sin(a)); loft([[d * .5 + V(0, y - .05, 0) + (d * math.cos(q) + V(-d[2], 0, d[0]) * math.sin(q)) * .24 * k_ + V(0, h, 0) for q in np.linspace(-1.5, 1.5, 6)] for k_, h in ((.55, 0), (1, .05), (.75, .11))], "gill", W * V(1, .85, .62), caps=(True, True), k=30)
for y, a, r in ((.95, 1.2, .3), (2.0, 5.6, .34), (4.0, .9, .3), (5.0, 3.6, .28)): lump((math.cos(a) * .46, y, math.sin(a) * .46), (.16 + .1 * abs(math.sin(a)), r, .16 + .1 * abs(math.cos(a))), "moss", n=12, k=34)
done("trunk", .5, .5)
rg = limb([(0, -.3, 0), (0, .12, 0), (0, .5, 0), (.0, .74, 0)], [1.05, .76, .67, .66], "bark", 10, 28, .07); top = rg[-1]
for i in range(10): j = (i + 1) % 10; a, b = top[i], top[j]; hi = lambda p: V(p[0] * .30, .52 + (.46 if p[2] < -.05 else 0) * .6, p[2] * .30 - .12); face([a, b, hi(b), hi(a)], V(0, 1, 0) - (a + b) * .3 * V(1, 0, 1), "splint", [(i % 3 * .3, 0), (i % 3 * .3 + .3, 0), (i % 3 * .3 + .3, 1), (i % 3 * .3, 1)], W * (.88 + .1 * (i % 2)))
for a, l in ((3.6, .5), (4.2, .7), (4.7, .85), (5.2, .62), (5.8, .42), (.5, .25), (1.7, .22)): lock((math.cos(a) * .3, .66, math.sin(a) * .3), (math.cos(a) * -.15, 1, math.sin(a) * .1), l, .08, "splint", flat=.45)
for a in range(6): g = a * T / 6 + .4; d = V(math.cos(g), 0, math.sin(g)); limb([d * .55 + V(0, .22, 0), d * .95 + V(0, .10, 0), d * 1.4 + V(0, -.1, 0)], [.24, .17, .05], "bark", 6, 34)
for a in (1.1, 3.0): lump((math.cos(a) * .68, .35, math.sin(a) * .68), (.24, .2, .24), "moss", n=12, k=34)
done("stump", .4, .5)

# ------------------------------------------------------------------ 9. the hooked root: long, knobbed, earth still on it, two claws at its end that bend back
N = 12; P = [(.06 * math.sin(i * 1.7), 5 * i / N, .06 * math.cos(i * 2.6)) for i in range(N + 1)]; rad = [.27 * (1 - .5 * i / N) * (1 + .16 * math.sin(i * 2.7)) for i in range(N)] + [.09]; limb(P, rad, "bark", 7, 32, .12)
for i, a, l in ((2, 1.2, .6), (4, 3.9, .7), (6, .3, .6), (7, 2.5, .55), (9, 5.0, .5), (10, 1.6, .4)): sidelimb(P, i, a, l, .085)
for i, a in ((1, 2.0), (3, 5.2), (5, 1.1), (8, 3.3), (10, 4.0)): d = V(math.cos(a), 0, math.sin(a)); lump(V(P[i]) + d * .20, (.17, .20, .17), "dirt", n=10, rough=.22, k=34)
p = V(P[-1])
for s in (1, -1): limb([p - V(0, .15, 0), p + V(s * .14, .16, .06), p + V(s * .24, .34, .28), p + V(s * .18, .30, .58)], [.12, .10, .075, .012], "bark", 6, 44, .05, W * 1.1)
done("hook", .35, .5)

# ------------------------------------------------------------------ 10. the bough that is bent in the game, a broad clump of leaves, the swing, the nest
N = 9; P = [(.05 * math.sin(i * 2.1), 5 * i / N, .05 * math.cos(i * 1.6)) for i in range(N + 1)]; limb(P, [.36 * (1 - .62 * i / N) * (1 + .10 * math.sin(i * 2.2)) for i in range(N)] + [.08], "bark", 8, 28, .09)
for i, a, l in ((3, .7, .7), (5, 3.6, .9), (7, 1.9, .8), (8, 5.0, .7)): p = V(P[i]); d = unit(V(math.cos(a), .8, math.sin(a))); limb([p, p + d * l * .5, p + d * l + V(0, .1, 0)], [.11, .08, .03], "bark", 5, 40); card(p + d * l * .7, d, np.cross(d, V(.3, 0, 1)), .5, .56, "sprig", bend=.08)
for i, a in ((1, 4.0), (2, 1.0), (4, 5.0)): d = V(math.cos(a), 0, math.sin(a)); lump(V(P[i]) + d * .22, (.18, .28, .18), "moss", n=11, k=34)
done("bough", .35, .5)
clump((0, 0, 0), (1.25, .62, 1.25), 11, 20, tone=1.02, low=.55); [card((math.cos(a) * .8, -.38, math.sin(a) * .8), (math.cos(a) * .35, -1, math.sin(a) * .35), (math.sin(a), 0, -math.cos(a)), .55, .62, "sprig", W * .72, bend=.05) for a in (.4, 2.4, 4.6)]; done("clump", .5, .6)
for x in (-.42, .42): limb([(x, 0, 0), (x, 1.0, 0), (x, 2.0, 0)], .032, "rope", 4, 30, 0); lump((x, -.06, 0), (.07, .07, .07), "rope", n=8, k=30)
def plank(x0, x1, y0, y1, z0, z1): [face(*q) for q in (([(x0, y1, z0), (x1, y1, z0), (x1, y1, z1), (x0, y1, z1)], (0, 1, 0), "wood", None, W * 1.05), ([(x0, y0, z0), (x1, y0, z0), (x1, y0, z1), (x0, y0, z1)], (0, -1, 0), "wood", None, W * .6), ([(x0, y0, z1), (x1, y0, z1), (x1, y1, z1), (x0, y1, z1)], (0, 0, 1), "wood", [(0, 0), (1, 0), (1, .2), (0, .2)], W * .85), ([(x0, y0, z0), (x1, y0, z0), (x1, y1, z0), (x0, y1, z0)], (0, 0, -1), "wood", [(0, 0), (1, 0), (1, .2), (0, .2)], W * .85), ([(x0, y0, z0), (x0, y0, z1), (x0, y1, z1), (x0, y1, z0)], (-1, 0, 0), "end", None, W * .9), ([(x1, y0, z0), (x1, y0, z1), (x1, y1, z1), (x1, y1, z0)], (1, 0, 0), "end", None, W * .9))]
plank(-.56, .56, -.05, .03, -.17, .17); card((-.42, 1.1, .03), (.1, 1, 0), (1, 0, 0), .2, .3, "sprig"); card((.42, 1.5, -.03), (-.1, 1, 0), (1, 0, .3), .2, .3, "sprig"); card((.42, .5, .03), (.2, 1, 0), (.4, 0, 1), .18, .26, "sprig"); done("swing", .2, .7)
g = lambda r, y, n=9: [V(math.cos(T * i / n) * r * R.uniform(.95, 1.07), y + .03 * (R.rand() - .5), math.sin(T * i / n) * r * R.uniform(.95, 1.07)) for i in range(n)]; loft([g(.14, -.12), g(.34, .0), g(.40, .16)], "nest", caps=(True, False), k=30); a, b, c = g(.41, .16), g(.28, .17), g(.2, .04)
for i in range(9): j = (i + 1) % 9; face([a[i], a[j], b[j], b[i]], (0, 1, 0), "nest", None, W * 1.15); face([b[i], b[j], c[j], c[i]], -(b[i] + b[j]) * V(1, 0, 1) + V(0, .3, 0), "nest", None, W * .6)
cap(c, "nest", (0, 1, 0), W * .5)
for x, z in ((.08, .04), (-.08, .05), (.0, -.10)): lump((x, .12, z), (.075, .10, .075), "dew", n=12, rough=.02, k=60)
for a in (.5, 1.9, 3.3, 5.0): d = V(math.cos(a), .15, math.sin(a)); lock(V(d) * .36 + V(0, .08, 0), (-d[2] + d[0] * .5, .2, d[0] + d[2] * .5), .36, .02, "nest")
done("nest", .2, .6)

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
bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, "treea_kit.blend")); print()
open(sys.argv[1], "w", encoding="utf8").write("package com.newuniverse.nusmp.vfx.client.follower.magic;\n\n/** The solid things of the World-Tree Guardian's first ten attacks, modelled in Blender: docs/owner/art/follower_rework/world_tree_guardian/kit/treea_make_kit.py writes this file. Drawn by {@link Props#thing} and TreeAMoves. */\nfinal class TreeAModels {\n    private TreeAModels() {}\n\n" + "\n".join(lines) + "\n}\n")
