"""Models the solid things of the Abyss Harpooner's ten attacks in Blender: anchor, kraken arm, whale with bones and heart, the bow of a wreck, harpoon and reel, anglerfish, drift net (three shapes of one mesh), diving bell, manta, six corals and a fish, fish hook with float, chain link, clod.
Unwraps them onto magic_kit_harpooner.png, bakes the soft shade of joints and corners into the corners' colours, saves kit.blend beside this file and writes HarpoonerModels.java (drawn by HarpoonerMoves.show).
  <python with bpy> make_kit.py <HarpoonerModels.java to write> <magic_kit_harpooner.png>
Blocks, y up, the front looks along +z. Low-level helpers (unwrapping, lofts, export) as in obsidian_juggernaut/kit/make_kit.py; every model here is new."""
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
    x, y, a, b = AT[n]; st = np.array(st, float); lo, hi = st.min(0), st.max(0); size = np.maximum(hi - lo, 1e-6); room = V(a - .4, b - .4); k = np.minimum(1, room / size); st = (st - lo) * k; free = room - size * k; o = V(off[0] % 1, off[1] % 1) * free
    return [(x + .2 + s + o[0], y + b - .2 - t - o[1]) for s, t in st]
def skin(pts, n, cell, k=16., axis=None):
    if axis is not None:
        o, d, l = V(axis[0]), unit(V(axis[1])), axis[2]; s = unit(np.cross(d, n) if abs(d @ n) < .95 else np.cross(d, V(.3, .8, .5))); h = AT[cell][3]; return fit(cell, [((p - o) @ s * k, np.clip((p - o) @ d / l, 0, 1) * (h - 1)) for p in pts], (R.rand(), 0))
    a = np.argmax(np.abs(n)); f = [(lambda p: (p[2] * -np.sign(n[0]), p[1])), (lambda p: (p[0], -p[2] * np.sign(n[1]))), (lambda p: (p[0] * np.sign(n[2]), p[1]))][a]; return fit(cell, [V(f(p)) * k for p in pts], (R.rand(), R.rand()))
def mesh(bm, cell, col=W, kind=MATTE, k=16., axis=None, top=None, tint=.05, out=None, join=True):
    if join: bmesh.ops.triangulate(bm, faces=bm.faces[:]); bmesh.ops.join_triangles(bm, faces=bm.faces[:], angle_face_threshold=.35, angle_shape_threshold=1.4, cmp_seam=False, cmp_sharp=False, cmp_uvs=False, cmp_vcols=False, cmp_materials=False)
    elif any(len(f.verts) > 4 for f in bm.faces): bmesh.ops.triangulate(bm, faces=[f for f in bm.faces if len(f.verts) > 4])
    for f in bm.faces:
        p = [V(*v.co) for v in f.verts]; n = unit(V(*f.normal))
        if out is not None and n @ V(out) > .8: continue
        c, ax = cell, axis
        if top and n[1] > top[1] and R.rand() < top[2]: c, ax = top[0], None
        uv = skin(p, n, c, k, ax)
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
    bmesh.ops.recalc_face_normals(bm, faces=bm.faces[:]); q.setdefault("join", False); mesh(bm, cell, *a, **q)
def path(rows, sides=8, rough=0., turn=.5, square=.0):
    P = [V(r[0]) for r in rows]; out = []; x = None
    for i, (c, rx, ry) in enumerate(rows):
        d = unit(P[min(i + 1, len(P) - 1)] - P[max(i - 1, 0)]); s = V(1, 0, 0) if x is None else x; s = s - d * (s @ d); x = unit(s if np.linalg.norm(s) > .2 else V(0, 0, 1) - d * d[2]); y = np.cross(d, x); ring = []
        for j in range(sides): a = T * (j + turn) / sides; s = 1 + rough * (R.rand() - .5); u, v = math.cos(a), math.sin(a); g = 1 / max(abs(u), abs(v)); g = 1 + (min(g, 1.42) - 1) * square; ring.append(P[i] + (x * u * rx + y * v * ry) * s * g)
        out.append(ring)
    return out
def tube(rows, cell, *a, sides=5, rough=.0, square=0., turn=.5, **q): loft(path([(c, r[0], r[-1]) for c, *r in rows], sides, rough, turn, square), cell, *a, **q)
def box(x0, x1, y0, y1, z0, z1, cell, c=.05, **q): hull([(x, y, z) for X, Y, Z in ((c, c, 0), (c, 0, c), (0, c, c)) for x in (x0 + X, x1 - X) for y in (y0 + Y, y1 - Y) for z in (z0 + Z, z1 - Z)] if c else [(x, y, z) for x in (x0, x1) for y in (y0, y1) for z in (z0, z1)], cell, **q)
def lump(c, r, cell, n=14, **q): u = [V(math.cos(i * 2.39996) * math.sqrt(1 - h * h), h, math.sin(i * 2.39996) * math.sqrt(1 - h * h)) for i in range(n) for h in [1 - 2 * (i + .5) / n]]; hull([V(c) + v * V(r) * R.uniform(.88, 1.1) for v in u], cell, **q)
def cone(a, b, r, cell, *z, sides=3, r2=.012, **q):
    a, b = V(a), V(b); loft(path([(a, r, r), (b, r2, r2)], sides), cell, *z, caps=(False, False), **q)
def link(c, u, w, a, b, r, cell="iron", col=W, seg=8):
    c, u, w = V(c), unit(V(u)), unit(V(w)); n = np.cross(u, w); ring = []
    for j in range(seg + 1): g = T * j / seg; d = unit(u * math.cos(g) * b + w * math.sin(g) * a); m = c + u * math.cos(g) * a + w * math.sin(g) * b; ring.append([m + (d * x + n * y) * r for x, y in ((1, 0), (0, 1), (-1, 0), (0, -1))])
    loft(ring, cell, col, METAL, caps=(False, False), k=20)
def card(pts, cell, col=W, kind=LEAF, sides=(0, 1, 0, 1)):
    """a cut-out strip: rows of (left, right) from its top to its foot, the whole picture of the cell over it"""
    x, y, a, b = AT[cell]; n = len(pts) - 1; a0, a1, b0, b1 = sides; X = lambda s: x + .3 + (a - .6) * s; Y = lambda s: y + .3 + (b - .6) * s
    for i, ((l0, r0), (l1, r1)) in enumerate(zip(pts, pts[1:])): v0, v1 = mix(b0, b1, i / n), mix(b0, b1, (i + 1) / n); quad([l1, r1, r0, l0], [(X(a0), Y(v1)), (X(a1), Y(v1)), (X(a1), Y(v0)), (X(a0), Y(v0))], col, kind)
def lower():
    for i, (p, uv, c, a, k) in enumerate(Q): s = max(range(4), key=lambda s: p[(s + 2) % 4][1] + p[(s + 3) % 4][1] - p[s][1] - p[(s + 1) % 4][1]); o = [(s + j) % 4 for j in range(4)]; Q[i] = ([p[j] for j in o], [uv[j] for j in o], [c[j] for j in o], a, k)
def done(name, far, low, keep=False):
    global part
    if not keep: lower()
    MODELS[name] = (list(Q), far, low); Q.clear(); part = 0
def tinted(f, last=0):
    """colours the corners made since `last` by their place"""
    for i in range(last, len(Q)): p, uv, c, a, k = Q[i]; Q[i] = (p, uv, [V(x) * f(q) for x, q in zip(c, p)], a, k)

# ================================================================== the anchor: point of the crown at y 0, 7.4 high; arms along x, stock along z
RED = V(1.0, .92, .86)
tube([((0, .35, 0), .46, .42), ((0, 1.6, 0), .36, .33), ((0, 4.2, 0), .29, .27), ((0, 6.2, 0), .34, .34), ((0, 6.75, 0), .30, .20)], "rust", RED, METAL, sides=8, square=.8, k=14)
for y, r in ((1.5, .44), (4.5, .38)): tube([((0, y, 0), r, r), ((0, y + .28, 0), r, r)], "iron", W * 1.2, METAL, sides=8, square=.8)
link((0, 7.05, 0), (0, 1, 0), (1, 0, 0), .56, .50, .13, "rust", W * 1.05, 10)
for s in (1, -1):
    P = [(0, .28), (.8, .30), (1.6, .72), (2.25, 1.45), (2.62, 2.35)]; tube([((s * x, y, 0), a, b) for (x, y), a, b in zip(P, (.44, .42, .36, .29, .20), (.50, .42, .34, .28, .20))], "rust", RED * 1.05, METAL, sides=6, square=.6, k=14)
    hull([V(s * x, y, z) for x, y, z in ((2.98, 3.10, 0), (2.55, 2.55, .95), (2.55, 2.55, -.95), (2.02, 1.42, .72), (2.02, 1.42, -.72), (1.86, 1.05, 0), (2.74, 2.5, .3), (2.74, 2.5, -.3), (2.26, 1.55, .3), (2.26, 1.55, -.3), (2.38, 2.6, 0), (1.80, 1.5, 0))], "rust", V(1, .97, .92), kind=METAL, k=14)
hull([(0, -.55, 0), (.55, .1, .35), (-.55, .1, .35), (.55, .1, -.35), (-.55, .1, -.35), (.5, .6, .3), (-.5, .6, .3), (.5, .6, -.3), (-.5, .6, -.3)], "rust", RED * .95, kind=METAL)
for s in (1, -1): tube([((0, 5.75, s * .0), .40, .40), ((0, 5.75, s * 1.3), .36, .36), ((0, 5.75, s * 2.7), .24, .24)], "wood", W * 1.05, MATTE, sides=6, square=.8, caps=(False, True)); [tube([((0, 5.75, s * z), r, r), ((0, 5.75, s * (z + .26)), r, r)], "iron", W * 1.25, METAL, sides=6, square=.8) for z, r in ((.62, .45), (1.7, .39))]
G = np.random.RandomState(4)
for c, n in (((.40, 2.3, .1), (1, .1, .2)), ((.1, 3.2, .36), (.1, .2, 1)), ((-.38, 1.9, -.1), (-1, 0, -.2)), ((.2, 2.7, -.36), (.2, .1, -1)), ((1.3, .98, .2), (.2, 1, .3)), ((-1.4, .95, -.1), (-.2, 1, -.1)), ((-.36, 3.7, .1), (-1, 0, .2)), ((.3, 5.0, .30), (.6, .2, .6)), ((-1.9, 1.3, .3), (0, .3, 1))):
    c, n = V(c), unit(V(n)); r = .11 + .07 * G.rand(); g = path([(c - n * .06, r * 1.5, r * 1.5), (c + n * r * 1.5, r * .75, r * .75)], 5); loft(g, "shell", W * 1.05, FINE, caps=(False, False), k=40); loft([g[1], [c + n * r * .9] * 5], "mouth", W, FINE, caps=(False, False), k=30) if False else mesh((lambda bm: (bm.faces.new([bm.verts.new(tuple(p)) for p in g[1]]), bmesh.ops.recalc_face_normals(bm, faces=bm.faces[:]), bm)[2])(bmesh.new()), "mouth", W, FINE)
for x, y, z, a, l in ((.3, 5.5, .25, .4, 2.1), (-.3, 5.6, .1, 2.6, 1.7), (.05, 5.5, -.95, 1.2, 1.9), (.1, 5.45, 1.9, -.6, 1.6), (2.3, 1.5, .2, .2, 1.3), (-2.2, 1.45, -.3, 2.2, 1.4)):
    d = V(math.cos(a), 0, math.sin(a)); o = V(x, y, z); f = V(-d[2], 0, d[0]); card([(o + V(0, -l * j / 3, 0) - d * .24 + f * .16 * math.sin(j * 1.7), o + V(0, -l * j / 3, 0) + d * .24 + f * .16 * math.sin(j * 1.7)) for j in range(4)], "weed", W * 1.05, LEAF)
done("anchor", 1.6, .55)

# ================================================================== an arm of the kraken: from the root at x 0 to the tip at x 10, the suckers look along +z
xs = [0, .95, 1.9, 2.8, 3.65, 4.45, 5.2, 5.9, 6.55, 7.35, 8.05, 8.7, 9.3, 9.75, 10]; rad = lambda x: .80 * (1 - x / 10.6) ** .92 + .03; x0, y0, a0, b0 = AT["arm"]; S = 8
ring = lambda x, r: [V(x, math.sin(T * j / S) * r, -math.cos(T * j / S) * r * (.86 if .2 < j / S < .8 else 1)) for j in range(S + 1)]; v = 0
for i in range(14):
    A, B = ring(xs[i], rad(xs[i])), ring(xs[i + 1], rad(xs[i + 1]) if i < 13 else .015); h = 16 if i < 8 else 32; v = v % 64; v = 0 if v + h > 64 else v
    for j in range(S): u = lambda q: x0 + .3 + 63.4 * q / S; c = lambda q: W * (1.0 if 2 < q < 6 else .92 + .12 * (i % 2)); quad([A[j], A[j + 1], B[j + 1], B[j]], [(u(j), y0 + v + h - .2), (u(j + 1), y0 + v + h - .2), (u(j + 1), y0 + v + .2), (u(j), y0 + v + .2)], [c(j), c(j + 1), c(j + 1), c(j)])
    v += h
done("arm", .1, 1, True)

# ================================================================== the whale: nose at z 6, flukes at z -6; the skin (drawn as water), the bones and the heart in it
N = 12; prof = [(6.0, .30, .16, .10), (5.55, .95, .50, .06), (4.7, 1.42, .95, -.05), (3.5, 1.74, 1.38, -.18), (2.1, 1.90, 1.62, -.20), (.6, 1.84, 1.60, -.10), (-.9, 1.55, 1.38, .02), (-2.4, 1.10, 1.06, .14), (-3.7, .66, .74, .24), (-4.8, .34, .50, .30), (-5.5, .20, .26, .32)]
rr = [[V(math.sin(T * j / N) * w, c + math.cos(T * j / N) * (h * (1.0 if math.cos(T * j / N) > 0 else 1.06)), z) for j in range(N + 1)] for z, w, h, c in prof]; x0, y0, a0, b0 = AT["hide"]
def wc(p, j=0): return W * (.62 + .10 * p[2] / 6) if p[1] > -.1 else W * (1.0 if j % 2 else .80)
for i in range(10):
    for j in range(N): u = lambda q: x0 + .5 + 63 * q / N; f = [rr[i][j], rr[i + 1][j], rr[i + 1][j + 1], rr[i][j + 1]]; belly = 4 <= j <= 7 and i < 6; f = f[::-1]; quad(f, [(u(j), y0 + 6 * i), (u(j), y0 + 6 * i + 6), (u(j + 1), y0 + 6 * i + 6), (u(j + 1), y0 + 6 * i)][::-1], [wc(q, j) for q in f] if belly else [W * (.55 + .30 * max(0, -q[1] / 1.6)) for q in f])
quad([rr[0][0], rr[0][0], rr[0][3], rr[0][9]], [(1, 65), (6, 65), (6, 70), (1, 70)], W * .6); quad([rr[0][6], rr[0][6], rr[0][9], rr[0][3]], [(1, 65), (6, 65), (6, 70), (1, 70)], W * .8)
for s in (1, -1):
    part = 1 if s > 0 else 2                                                      # the long arms of a humpback, knobbly in front
    P = [((1.55, -.75, 3.0), .62, .20), ((2.4, -1.05, 2.75), .60, .16), ((3.4, -1.25, 2.2), .56, .13), ((4.3, -1.32, 1.45), .44, .10), ((5.0, -1.28, .65), .12, .05)]
    g = [[V(s * c[0], c[1], c[2]) + V(0, y * t, z * w) for y, z in ((0, 1), (1, .2), (0, -1), (-1, .2))] for c, w, t in P]; loft(g, "hide", W * .85, caps=(False, True))
    part = 3; hull([V(s * x, y, z) for x, y, z in ((.05, .42, -5.0), (.05, .18, -5.0), (.9, .36, -5.15), (2.0, .36, -5.75), (2.75, .36, -6.75), (1.7, .34, -6.35), (.7, .34, -6.15), (.05, .36, -6.0), (.9, .24, -5.4), (.9, .46, -5.5))], "hide", W * .6)
part = 0; hull([(0, 1.42, .2), (0, 1.20, -1.8), (.16, 1.35, -.9), (-.16, 1.35, -.9), (0, 1.98, -1.35), (0, 1.75, -1.75)], "hide", W * .5); done("whale", .1, 1, True)
zs = np.linspace(4.2, -5.6, 13); yb = lambda z: .55 + .12 * math.cos(z * .5) - .035 * max(0, -z - 2) ** 1.0
loft(path([((0, yb(z), z), .24 * (1 - .06 * i) if i % 2 else .15 * (1 - .05 * i), .30 * (1 - .06 * i) if i % 2 else .15 * (1 - .05 * i)) for i, z in enumerate(zs)], 5), "bone", W * 1.1, caps=(True, True))
for i in range(7):                                                                # ribs, each bent round the lantern
    z = 2.9 - .72 * i; w = (1.18, 1.32, 1.36, 1.32, 1.2, 1.02, .8)[i]; h = (1.25, 1.5, 1.55, 1.5, 1.35, 1.1, .85)[i]
    for s in (1, -1): tube([((s * w * math.sin(a) * 1.0, yb(z) + (math.cos(a) - 1) * h * .82, z - .28 * a), r) for a, r in ((.12, .12), (.75, .115), (1.4, .10), (2.05, .085), (2.6, .03))], "bone", W * 1.1, sides=4, caps=(False, False))
hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.62, .62, 3.5), (.55, .15, 3.6), (.75, .45, 4.3), (.30, .30, 5.6), (.14, .12, 5.75), (.40, .75, 4.0), (.3, .5, 4.9))], "bone", W * 1.1)
for s in (1, -1): tube([((s * .72, .0, 3.4), .11), ((s * 1.05, -.38, 4.2), .12), ((s * .86, -.42, 5.0), .10), ((s * .30, -.28, 5.65), .06)], "bone", W * 1.05, sides=4)
for s in (1, -1): tube([((s * 1.0, -.45, 2.95), .10), ((s * 2.0, -.95, 2.8), .10), ((s * 2.9, -1.16, 2.45), .08), ((s * 4.2, -1.28, 1.5), .03)], "bone", W, sides=4)
done("bones", .5, .75)
lump((0, 0, 0), (.46, .56, .46), "light", 16, col=V(1, .86, .50), kind=GEM); tube([((0, .4, 0), .15), ((.12, .75, .05), .10)], "light", V(1, .7, .35), GEM, sides=4); tube([((-.15, .35, 0), .10), ((-.32, .62, -.05), .07)], "light", V(1, .7, .35), GEM, sides=4); tinted(lambda p: V(1, 1, 1) * (.86 + .14 * (p[1] > -.2)) * V(1, .82 + .18 * (p[1] > 0), .7 + .3 * (p[1] > .1))); done("heart", .1, 1)

# ================================================================== the bow of the old warship: keel at y 0, broken off at z 0, stem at z 7.2, mast 11 high
ZS = [0, 1.5, 3.0, 4.4, 5.7, 6.7, 7.25]; lev = lambda z, k: (lambda w, up: [(w * .22, .10 + up * .3), (w * .74, 1.05 + up * .4), (w * .98, 2.2 + up * .6), (w, 3.1 + up), (w * 1.06, 3.75 + up)][k])(2.15 * (1 - (z / 7.35) ** 2.6) ** .75 + .04, .9 * (z / 7.25) ** 2)
x0, y0, a0, b0 = AT["wood"]; hole = {(1, 1, 1), (4, 2, -1), (0, 2, -1), (0, 1, 1), (3, 1, -1)}; G = np.random.RandomState(12)
for s in (1, -1):
    for i in range(6):
        for k in range(4):
            f = [V(s * lev(ZS[i], k)[0], lev(ZS[i], k)[1], ZS[i] * (1 + .02 * k)), V(s * lev(ZS[i + 1], k)[0], lev(ZS[i + 1], k)[1], ZS[i + 1] * (1 + .02 * k)), V(s * lev(ZS[i + 1], k + 1)[0], lev(ZS[i + 1], k + 1)[1], ZS[i + 1] * (1.02 + .02 * k)), V(s * lev(ZS[i], k + 1)[0], lev(ZS[i], k + 1)[1], ZS[i] * (1.02 + .02 * k))]
            c = "wreck" if (i, k, s) in hole else "wood"; w = np.linalg.norm(f[1] - f[0]) * 15; q = fit(c, [(0, 0), (w, 0), (w, 16 if k else 14), (0, 16 if k else 14)], (G.rand(), 0)); q = [(u, round((v - y0) / 8 - .3) * 8 + y0 + (.3 if j < 2 else .3)) if c == "wood" and False else (u, v) for j, (u, v) in enumerate(q)]
            if s > 0: f, q = [f[j] for j in (1, 0, 3, 2)], [q[j] for j in (1, 0, 3, 2)]
            quad(f, q, W * (.80 + .12 * k) * (1 + .1 * (G.rand() - .5)))
            if s > 0: g = [x * V(.9, 1, 1) for x in f]; g = [g[j] for j in (1, 0, 3, 2)]; i < 3 and quad(g, fit("wreck", [(0, 0), (20, 0), (20, 14), (0, 14)], (G.rand(), 0)), W)
            elif i < 3: g = [x * V(.9, 1, 1) for x in f]; g = [g[j] for j in (1, 0, 3, 2)]; quad(g, fit("wreck", [(0, 0), (20, 0), (20, 14), (0, 14)], (G.rand(), 0)), W)
    for k in (2, 3): tube([((s * (lev(z, k)[0] + .06), lev(z, k)[1], z * (1 + .02 * k)), .11, .10) for z in ZS[:-1] + [7.2]], "brass" if k == 3 else "wreck", W * (.75 if k == 3 else 1.3), sides=4, caps=(True, False))
    tube([((s * (lev(z, 4)[0]), lev(z, 4)[1] + .05, z * 1.08), .13, .11) for z in ZS[:-1] + [7.2]], "wood", W * 1.15, sides=4)
    for z, y1, l in ((-.0, .9, .9), (0, 2.0, 1.3), (0, 2.8, .7), (0, 3.6, 1.1)): x = 2.15 * min(1, .5 + y1 / 5); box(s * x - .07, s * x + .07, y1 - .17, y1 + .17, z - l, z + .3, "wood", 0, col=W * .9)
    tube([((s * .3, .3, -.35), .13), ((s * 1.6, 1.1, -.35), .13), ((s * 2.05, 2.4, -.3), .12), ((s * 2.0, 3.9 + s * .5, -.25), .08)], "wreck", W * 1.7, sides=4)
    for y, x, r in ((2.35, 0, .0),): pass
    box(s * 1.35 - .30, s * 1.35 + .30, 2.35, 2.90, 1.75, 2.35, "iron", 0, col=W * .8) if False else None
hull([(s * .09, y, z) for s in (1, -1) for y, z in ((-.05, 0), (.15, 0), (.0, 5.6), (.3, 5.6), (1.6, 7.35), (1.6, 7.0), (4.8, 7.95), (4.8, 7.5))], "wreck", W * 1.8)
quad([V(-2.05, 3.05, 0), V(2.05, 3.05, 0), V(1.62, 3.4, 4.4), V(-1.62, 3.4, 4.4)], fit("wood", [(0, 0), (60, 0), (52, 60), (8, 60)], (0, 0)), W * .95); quad([V(-1.62, 3.4, 4.4), V(1.62, 3.4, 4.4), V(.1, 3.95, 7.1), V(-.1, 3.95, 7.1)], fit("wood", [(0, 0), (52, 0), (28, 40), (24, 40)], (0, 0)), W * .95)
tube([((0, 3.7, 5.4), .22), ((0, 5.3, 8.6), .18), ((0, 6.9, 11.8), .07)], "wood", W * 1.1, sides=6)            # bowsprit
part = 1; tube([((0, 2.9, 2.5), .27), ((0, 7.4, 2.15), .21), ((-.05, 11.3, 1.85), .09)], "wood", W * 1.1, sides=6)            # mast
tube([((0, 8.75, 2.05), .50, .50), ((0, 9.35, 2.0), .60, .60)], "wood", W * .95, sides=7, caps=(True, False))
for y, w, z, a in ((8.05, 2.75, 2.45, .07), (10.45, 1.75, 2.2, -.12)): tube([((-w, y - a * w, z), .06), ((0, y, z), .13), ((w, y + a * w, z), .06)], "wood", W * 1.05, sides=5)
part = 2
def sail(top, foot, y1, y0, z, belly, tilt):
    g = [[V(mix(-1, 1, u) * mix(top, foot, v), mix(y1, y0, v) + tilt * mix(-1, 1, u) * top * (1 - v), z + belly * math.sin(math.pi * min(1, .12 + .78 * v)) * (1 - .55 * abs(2 * u - 1) ** 2)) for u in np.linspace(0, 1, 5)] for v in np.linspace(0, 1, 4)]; X, Y, A, B = AT["sail"]
    for i in range(3):
        for j in range(4): u, v = lambda q: X + .3 + (A - .6) * q / 4, lambda q: Y + .3 + (B - .6) * q / 3; quad([g[i + 1][j], g[i + 1][j + 1], g[i][j + 1], g[i][j]], [(u(j), v(i + 1)), (u(j + 1), v(i + 1)), (u(j + 1), v(i)), (u(j), v(i))], W * 1.0, LEAF)
sail(2.6, 3.0, 7.95, 4.1, 2.55, 1.25, .07); sail(1.65, 2.35, 10.35, 8.45, 2.3, .75, -.12)
X, Y, A, B = AT["sail"]; J0, J1, J2 = V(0, 9.4, 2.3), V(0, 6.4, 10.9), V(0, 4.4, 6.6)
for i in range(3): f0, f1 = i / 3, (i + 1) / 3; b = lambda f: V(.55 * math.sin(math.pi * f), 0, 0); quad([J1 * f1 + J0 * (1 - f1), J1 * f0 + J0 * (1 - f0), mix(J0, J2, f0 * .98 + .02) + b(f0), mix(J0, J2, min(1, f1)) + b(f1) * (f1 < 1)], [(X + 1 + 30 * f1, Y + 2), (X + 1 + 30 * f0, Y + 2), (X + 1 + 30 * f0, Y + 3 + 34 * f0), (X + 1 + 30 * f1, Y + 3 + 34 * f1)], W, LEAF)
part = 3
def rope(a, b, sagging=.0, r=.045, n=3): a, b = V(a), V(b); tube([(mix(a, b, i / n) - V(0, sagging * 4 * (i / n) * (1 - i / n), 0), r) for i in range(n + 1)], "rope", W, sides=3, caps=(False, False), k=8)
rope((0, 11.0, 1.9), (0, 6.75, 11.5), .35); rope((2.05, 3.9, .6), (0, 8.9, 2.0), 0, .05, 1); rope((-2.05, 3.9, .6), (0, 8.9, 2.0), 0, .05, 1); rope((2.05, 3.9, 2.9), (0, 8.9, 2.0), 0, .05, 1); rope((-2.05, 3.9, 2.9), (0, 8.9, 2.0), 0, .05, 1); rope((2.6, 8.2, 2.45), (2.9, 4.6, 3.0), .0, .04, 2); rope((-2.6, 7.9, 2.45), (-3.0, 5.2, 2.2), .0, .04, 2)
part = 4                                                                          # the figurehead: a drowned woman of bone-white wood who holds a lantern out in front of the stem
BW = V(1.0, .97, .86); tube([((0, 2.5, 7.35), .26, .20), ((0, 3.2, 7.75), .34, .28), ((0, 3.75, 8.1), .27, .22), ((0, 4.15, 8.3), .38, .24), ((0, 4.42, 8.42), .20, .15)], "bone", BW, sides=6, square=.3); lump((0, 4.78, 8.56), (.24, .29, .25), "bone", 12, col=BW * 1.05)
hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.10, 5.12, 8.45), (.27, 4.9, 8.4), (.32, 4.2, 8.05), (.22, 3.5, 7.65), (.08, 5.05, 8.65), (.1, 4.6, 8.2))], "weed", V(.55, .85, .8)) if False else hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.10, 5.14, 8.42), (.28, 4.92, 8.40), (.34, 4.2, 8.02), (.22, 3.5, 7.62), (.09, 5.08, 8.62), (.1, 4.6, 8.15))], "hide", V(1, 1, 1))
tube([((.34, 4.18, 8.32), .11), ((.42, 4.05, 8.75), .09), ((.16, 4.35, 9.25), .08), ((0, 4.45, 9.4), .09)], "bone", BW, sides=4); tube([((-.34, 4.18, 8.32), .11), ((-.46, 3.65, 8.45), .09), ((-.2, 3.2, 8.3), .07)], "bone", BW, sides=4); tube([((0, 2.3, 7.35), .25), ((0, 1.7, 7.3), .16), ((0, 1.25, 7.55), .05)], "hide", W, sides=5)
part = 5; tube([((0, 4.42, 9.4), .035), ((0, 4.15, 9.4), .035)], "iron", W, sides=3); box(-.24, .24, 3.30, 3.42, 9.16, 9.64, "brass", 0, kind=METAL); hull([(x, 4.0, z) for x in (-.25, .25) for z in (9.15, 9.65)] + [(0, 4.24, 9.4)], "brass", kind=METAL); box(-.19, .19, 3.42, 4.0, 9.21, 9.59, "lamp", 0, col=W * 1.1, kind=GEM, k=60)
for x in (-.21, .21): [box(x - .035, x + .035, 3.42, 4.0, 9.4 + z - .035, 9.4 + z + .035, "brass", 0, kind=METAL | FINE) for z in (-.21, .21)]
done("ship", 1.6, .5)

# ================================================================== the harpoon as it flies, tip at z 3.1, butt at z -1.6, and the reel that stays in the hand (grip at the middle)
def blade(a, b, tip, w, t, cell="crystal", col=W): a, b, tip = V(a), V(b), V(tip); m = (a + b) / 2; s = unit(np.cross(b - a, tip - m)); hull([a, b, tip, m + (tip - m) * .32 + s * t, m + (tip - m) * .32 - s * t, *( [a + (tip - a) * .5 + unit(np.cross(s, tip - a)) * 0] )], cell, col, kind=GEM, k=22)
hull([(0, 0, 3.1), (.36, 0, 1.75), (-.36, 0, 1.75), (0, .20, 1.8), (0, -.20, 1.8), (.13, .13, 1.2), (-.13, .13, 1.2), (.13, -.13, 1.2), (-.13, -.13, 1.2)], "crystal", V(1, 1, 1), kind=GEM, k=22)
for a in range(4):
    c, s = math.cos(T * a / 4), math.sin(T * a / 4)
    for z, l, w in ((1.72, .86, .42), (1.18, .66, .34)): blade((c * .07, s * .07, z + .1), (c * .07, s * .07, z - w), (c * l, s * l, z - w * 1.9), .1, .055)
tube([((0, 0, 1.35), .13), ((0, 0, 1.1), .15), ((0, 0, .85), .10)], "brass", W, METAL, sides=6); tube([((0, 0, .9), .085), ((0, 0, -1.35), .085)], "wood", W * 1.05, sides=6)
for z in (.45, -.15, -.75, -1.32): tube([((0, 0, z), .12), ((0, 0, z - .12), .12)], "brass", W, METAL, sides=6)
link((0, 0, -1.62), (0, 0, 1), (1, 0, 0), .19, .16, .045, "brass", W, 6); done("harpoon", .5, .7)
tube([((0, 0, -.46), .09), ((0, 0, .30), .09)], "wrap", W * 1.2, sides=6); tube([((0, 0, -.52), .12), ((0, 0, -.42), .12)], "brass", W, METAL, sides=6); tube([((0, 0, .26), .16), ((0, 0, .38), .16)], "brass", W, METAL, sides=8)
part = 1; tube([((0, 0, .42), .17), ((0, 0, 1.0), .17)], "chain", W * .9, METAL, sides=6) if False else [tube([((0, 0, .42 + .15 * i), .20 - .02 * (i % 2)), ((0, 0, .54 + .15 * i), .20 - .02 * (i % 2))], "iron", W * (1.3 + .2 * (i % 2)), METAL, sides=6) for i in range(4)]
part = 0; tube([((0, 0, 1.02), .22), ((0, 0, 1.12), .22)], "brass", W, METAL, sides=8)
for a in range(4): c, s = math.cos(T * (a + .5) / 4) * .27, math.sin(T * (a + .5) / 4) * .27; tube([((c * .6, s * .6, .34), .035), ((c, s, .46), .035), ((c, s, .96), .035), ((c * .6, s * .6, 1.08), .035)], "brass", W, METAL, sides=4)
done("reel", .4, .7)

# ================================================================== the anglerfish: it looks along +z, the corner of its mouth at 0 0 -.6; part 0 = skull and body, 1 = the lower jaw (hinge there), 2 = the stalk
def halfring(z, w, h, y, n=8, sign=1): return [V(math.cos(math.pi * j / n) * w, y + sign * math.sin(math.pi * j / n) ** .85 * h, z) for j in range(n + 1)]
H = [halfring(*q) for q in ((-6.2, .55, .7, -.1), (-4.6, 1.15, 1.35, -.1), (-3.1, 1.85, 2.0, -.05), (-1.6, 2.45, 2.55, 0), (-.2, 2.70, 2.60, .05), (1.0, 2.50, 2.05, .12), (1.9, 1.95, 1.30, .22), (2.45, 1.20, .60, .32))]
def strip(rows, cell, c=lambda i, j: W, flip=False, kind=MATTE, k=9):
    for i, (a, b) in enumerate(zip(rows, rows[1:])):
        for j in range(len(a) - 1): f = [a[j], a[j + 1], b[j + 1], b[j]]; f = f if flip else f[::-1]; n = np.cross(f[2] - f[0], f[3] - f[1]); np.linalg.norm(n) > 1e-6 and quad(f, skin(f, unit(n), cell, k), c(i, j), kind)
strip(H, "hide", lambda i, j: W * (1.0 + .18 * ((i + j) % 2) + (.10 if j in (3, 4) else 0)), True); quad([H[-1][j] for j in (8, 0, 4, 4)], fit("gum", [(0, 0), (14, 0), (7, 8), (7, 8)], (0, 0)), W); quad([H[-1][j] for j in (8, 4, 6, 6)][::1], fit("hide", [(0, 0), (8, 0), (4, 6), (4, 6)], (0, 0)), W); quad([H[-1][j] for j in (4, 0, 2, 2)], fit("hide", [(0, 0), (8, 0), (4, 6), (4, 6)], (0, 0)), W)
pal = [[r[0] * V(.93, 1, 1), V(0, r[0][1] + .75, r[0][2] - .1), r[8] * V(.93, 1, 1)] for r in H[2:]]; strip(pal, "mouth", lambda i, j: W * 1.6, False); [quad([a[0], a[1], b[1], b[0]] if s > 0 else [b[0], b[1], a[1], a[0]], skin([a[0], a[1], b[1], b[0]], V(s, 0, 0), "gum", 14), W * 1.1) for a, b in zip([(r[0], r[0] * V(.93, 1, 1) + V(0, .0, 0)) for r in H[2:]], [(r[0], r[0] * V(.93, 1, 1)) for r in H[3:]]) for s in (1,) if False]
strip([halfring(-6.2, .55, .7, -.1, sign=-1), halfring(-4.6, 1.15, 1.2, -.1, sign=-1), halfring(-3.1, 1.85, 1.6, -.05, sign=-1), halfring(-2.0, 2.3, 1.5, 0, sign=-1)], "hide", lambda i, j: W * (.8 + .1 * ((i + j) % 2)))
lip = [H[-1][j] for j in range(9)]; low_ = pal[-1]; [quad(q[::w], fit("gum", [(0, 0), (8, 0), (8, 6), (0, 6)], (0, 0)), W) for q in ([lip[0], lip[2], low_[1], low_[0]], [lip[2], lip[4], low_[1], low_[1]], [lip[4], lip[6], low_[1], low_[1]], [lip[6], lip[8], low_[2], low_[1]]) for w in (1, -1)]
lump((0, -.1, -6.15), (.62, .74, .55), "hide", 12, col=W); card([(V(0, 1.7, -8.3), V(0, .3, -6.4)), (V(0, 0, -7.7), V(0, -.1, -6.4)), (V(0, -1.7, -8.2), V(0, -.5, -6.4))], "fin", V(.6, .75, .7), LEAF)
def teeth(pts, sign, seed, lo, hi):
    G = np.random.RandomState(seed)
    for p, inn in pts: l = lo + (hi - lo) * G.rand() ** 1.3; r = .07 + .055 * l; p = V(p); b = p + V(0, -sign * .10, 0); t = p + V(inn[0] * .22 * l, sign * l, inn[1] * .22 * l + .05 * l); m = mix(b, t, .5) - V(inn[0], 0, inn[1]) * .10 * l; loft(path([(b, r, r), (m, r * .66, r * .66), (t, .012, .012)], 3), "tooth", W * 1.05, GEM, caps=(False, False), axis=(b, t - b, l + .1))
rim = [(H[i][0] * mix(1, 1, 0), i) for i in (3, 4, 5, 6, 7)]
def along_(rows, f): f = f * (len(rows) - 1); i = min(len(rows) - 2, int(f)); return mix(V(rows[i]), V(rows[i + 1]), f - i)
up = [r[0] * V(.95, 1, 1) for r in H[3:]] + [V(0, H[-1][0][1] + .02, 2.62)]
teeth([(along_(up, f) * V(s, 1, 1), (-s * .8, -.2 if f > .5 else 0)) for s in (1, -1) for f in (.10, .24, .38, .50, .62, .73, .83, .93)], -1, 5, .55, 1.45)
for s in (1, -1):
    c = V(s * 2.05, 1.72, .75); lump(c, (.62, .62, .62), "hide", 14, col=W * 1.25); d = unit(V(s * .55, .10, .85)); a = unit(np.cross(V(0, 1, 0), d)); b = np.cross(d, a); e = [c + d * .60 + (a * x + b * y) * .50 for x, y in ((-1, -1), (1, -1), (1, 1), (-1, 1))]; X, Y, A, B = AT["eye"]; o = [c + d * .60 + (a * math.cos(T * j / 8) + b * math.sin(T * j / 8)) * .52 for j in range(8)]; uv = [(X + 12 + 11 * math.cos(T * j / 8), Y + 12 - 11 * math.sin(T * j / 8)) for j in range(8)]
    part = 3; [quad([o[i] for i in q], [uv[i] for i in q], W * 1.1, GEM) for q in ((0, 1, 2, 3), (0, 3, 4, 7), (4, 5, 6, 7))]; part = 0
    fr = [((s * 2.2, .3, -2.2), (s * 2.1, -.9, -1.9)), ((s * 3.1, .7, -3.0), (s * 3.0, -1.1, -2.9)), ((s * 3.9, .9, -4.1), (s * 3.7, -1.0, -4.0))]; card([(V(a), V(b)) for a, b in fr][::-1], "fin", V(.6, .75, .7), LEAF)
for i, (z, h) in enumerate(((-1.2, 3.3), (-2.0, 3.2), (-2.8, 2.9), (-3.6, 2.5))): cone((0, 2.4 - .33 * i, z), (0, h, z - .7), .13, "bone", W * .8, sides=3)
part = 1; Jr = [halfring(*q, sign=-1) for q in ((-1.6, 2.28, 1.15, .0), (-.3, 2.72, 1.55, -.02), (1.0, 2.66, 1.50, .0), (2.1, 2.15, 1.20, .10), (2.85, 1.35, .70, .22), (3.05, .5, .35, .30))]
strip(Jr, "hide", lambda i, j: W * (.92 + .16 * ((i + j) % 2))); strip([[r[0] * V(.92, 1, 1), V(0, r[0][1] - .62, r[0][2] - .05), r[8] * V(.92, 1, 1)] for r in Jr], "mouth", lambda i, j: W * 1.8, True); strip([[r[0], r[0] * V(.92, 1, 1)] for r in Jr], "gum", lambda i, j: W * 1.1, True, k=14); strip([[r[8] * V(.92, 1, 1), r[8]] for r in Jr], "gum", lambda i, j: W * 1.1, True, k=14)
lo = [r[0] * V(.95, 1, 1) for r in Jr[1:]] + [V(0, .32, 3.08)]; teeth([(along_(lo, f) * V(s, 1, 1), (-s * .8, -.25 if f > .5 else 0)) for s in (1, -1) for f in (.04, .17, .30, .44, .56, .68, .80, .93)], 1, 9, .6, 1.7)
part = 2; tube([((0, 2.5, -.2), .20), ((0, 3.6, .3), .15), ((0, 4.3, 1.4), .11), ((0, 4.2, 2.8), .09), ((0, 3.5, 3.7), .07)], "hide", W * 1.3, sides=5, caps=(False, False)); done("angler", 1.6, .5)
lump((0, 0, 0), (.34, .38, .34), "lamp", 16, col=W * 1.15, kind=GEM, k=50); [cone((0, -.3, 0), (.30 * math.cos(a), -.95, .30 * math.sin(a)), .05, "tip", W, sides=3) for a in (0, 2.1, 4.2)]; done("lure", .1, 1)

# ================================================================== the drift net, one mesh in three shapes: falling like a bell, lying over the foes, drawn shut to a bag. Same faces in the same order.
def net(name, place, bagged):
    global part
    n, m = 14, 6; P = [[V(place(j / n * T, i / m)) for j in range(n + 1)] for i in range(m + 1)]; X, Y, A, B = AT["net"]
    for i in range(m):
        w = max(1, [1, 1, 2, 3, 3, 3][i])
        for j in range(n): f = [P[i + 1][j], P[i + 1][j + 1], P[i][j + 1], P[i][j]]; u0 = X + 16 * (j % 2 if w == 1 else 0) + .02; u1 = u0 + 16 * w - .04; quad(f, [(u0, Y + 31.98), (u1, Y + 31.98), (u1, Y + .02), (u0, Y + .02)], W * 1.0, LEAF)
    part = 1; O = P[m]; c = sum(O[:-1]) / n
    for j in range(n):                                                            # the rope along its edge
        a, b = O[j], O[j + 1]; r = .085
        for q in range(3): d = lambda p, g: p + (V(0, 1, 0) * math.cos(g) + unit(V(p[0] - c[0], 0, p[2] - c[2]) + 1e-6) * math.sin(g)) * r; g0, g1 = T * q / 3, T * (q + 1) / 3; x0, y0, a0, b0 = AT["rope"]; quad([d(a, g0), d(b, g0), d(b, g1), d(a, g1)], [(x0 + .3, y0 + .5), (x0 + .3, y0 + 31), (x0 + 7.7, y0 + 31), (x0 + 7.7, y0 + .5)], W * 1.1)
    for j in range(n):                                                            # cork floats and lead weights in turn, threaded on the rope
        p = O[j]; k = 1 if j % 2 else 0; part = 2 + k; t = unit(O[(j + 1) % n] - O[j - 1]) if j else unit(O[1] - O[n - 1]); a = unit(np.cross(t, V(0, 1, 0.01))); b = np.cross(a, t); r, l = ((.27, .22), (.17, .30))[k]; g = [[p + t * s * l + (a * x + b * y) * r for x, y in ((1, .4), (.4, 1), (-.4, 1), (-1, .4), (-1, -.4), (-.4, -1), (.4, -1), (1, -.4))[::2]] for s in (-1, 1)]
        for q in range(4): f = [g[0][q], g[0][(q + 1) % 4], g[1][(q + 1) % 4], g[1][q]][::-1]; quad(f, skin(f, V(0, 1, 0), ("cork", "lead")[k], 24), W * (1.05 - .1 * (q % 2)))
        for s in (0, 1): f = g[s] if s else g[s][::-1]; quad(f, skin(f, V(0, 1, 0), ("cork", "lead")[k], 24), W * .9)
    done(name, .1, 1, True)
R = np.random.RandomState(3); saved = R.get_state()
def bell_(a, f): r = 5.4 * math.sin(min(1, f * 1.05) * 1.35) / math.sin(1.35); r = 5.4 * f ** .82; return (math.cos(a) * r, 2.35 * (1 - f ** 1.9) + .20 * math.sin(a * 5) * f ** 3 - .16 * f * abs(math.sin(a * 3.5)), math.sin(a) * r)
FOES = ((0, 0, 1.95), (1.9, 1.5, 1.95), (-2.0, .9, 1.95), (-.6, -2.1, 1.95))
def laid(a, f): r = 5.5 * f; x, z = math.cos(a) * r, math.sin(a) * r; return (x, .10 + max([0] + [h * math.exp(-(((x - u) ** 2 + (z - v) ** 2) / 1.0) ** 1.9) * (f < .99) for u, v, h in FOES]) + .05 * math.sin(a * 6 + f * 9), z)
def bag(a, f): r = 1.75 * math.sin(math.pi * min(1, .02 + f * .88)) ** .8 + .10; r = r if f < .99 else .36; return (math.cos(a + f * .5) * r * (1 + .08 * math.sin(a * 3 + f * 5)), 3.0 * f ** 1.1, math.sin(a + f * .5) * r * (1 + .08 * math.cos(a * 4)))
for nm, sh in (("net", bell_), ("netlaid", laid), ("netbag", bag)): R.set_state(saved); net(nm, sh, nm == "netbag")

# ================================================================== the diving bell: rim at y 0, 3.75 high with its eye; windows in front and at both sides, a hatch with a wheel behind; hollow, dark inside
S = 12; ph = T / 24; Rw = lambda y: np.interp(y, [0, .22, .32, 1.95, 2.5, 2.95, 3.2], [1.78, 1.78, 1.62, 1.55, 1.30, .86, .40]); X, Y, A, B = AT["plate"]
pt = lambda j, y, r=0: V(math.sin(T * j / S) * (Rw(y) + r), y, math.cos(T * j / S) * (Rw(y) + r))      # corner 0 looks along +z
LV = [0, .22, .32, .52, 2.02, 2.5, 2.95, 3.2]; win = {11, 0, 2, 3, 8, 9}                      # two sectors for each window: round 0, 3 and 9
for i, (a, b) in enumerate(zip(LV, LV[1:])):
    for j in range(S):
        if i == 3 and j in win: continue
        f = [pt(j, a), pt(j + 1, a), pt(j + 1, b), pt(j, b)]; v0, v1 = ((24, 31), (22, 24), (24, 30), (1, 30), (1, 14), (16, 30), (16, 30))[i]; u = X + 16 * (j % 4); quad(f, [(u + .2, Y + v1), (u + 15.8, Y + v1), (u + 15.8, Y + v0), (u + .2, Y + v0)], W * (1.05 if i in (0, 5) else 1), METAL)
        if i > 1: g = [pt(j, a, -.09), pt(j + 1, a, -.09), pt(j + 1, b, -.09), pt(j, b, -.09)][::-1]; quad(g, skin(g, V(1, 0, 0), "coat", 10), W * .85)
for c in (0, 3, 9):                                                               # the plate round a window, its thick ring and eight bolts
    a = T * c / S; o = V(math.sin(a), 0, math.cos(a)); s = V(math.cos(a), 0, -math.sin(a)); ym = 1.27; r = .58
    edge = [pt(c - 1, .52), pt(c, .52), pt(c + 1, .52), None, pt(c + 1, 2.02), pt(c, 2.02), pt(c - 1, 2.02), None]; edge[3] = (edge[2] + edge[4]) / 2; edge[7] = (edge[6] + edge[0]) / 2; q = [o * 1.60 + V(0, ym, 0) + s * math.cos(g) * r + V(0, math.sin(g) * r, 0) for g in [T * (.625 + j / 8) for j in range(8)]]
    for j in range(8): k = (j + 1) % 8; f = [edge[j], edge[k], q[k], q[j]]; quad(f, skin(f, o, "plate", 14), W * .95, METAL); f = [x * V(.95, 1, .95) for x in f][::-1]; quad(f, skin(f, o, "coat", 10), W * .7)
    rg = [[o * (1.60 + d) + V(0, ym, 0) + s * math.cos(T * (j + .5) / 10) * e + V(0, math.sin(T * (j + .5) / 10) * e, 0) for j in range(10)] for d, e in ((-.10, .56), (.20, .53), (.24, .64), (.0, .74))]; loft(rg, "brass", W * 1.15, METAL, caps=(False, False))
    for j in range(5): g = T * (j + .25) / 5; lump(o * 1.80 + V(0, ym, 0) + s * math.cos(g) * .655 + V(0, math.sin(g) * .655, 0), (.06, .06, .06), "brass", 6, col=W * 1.35, kind=METAL | FINE)
for j in range(6): a = T * (j + .5) / 6; c, s = math.sin(a), math.cos(a); d = V(c, 0, s); e = V(s, 0, -c); hull([d * r + e * w + V(0, y, 0) for r in (1.66, 1.98) for w in (-.32, .32) for y in (.03, .30)], "lead", W * 1.1, k=20)
part = 1; rg = [V(math.sin(T * j / 8) * .42, 1.35 + math.cos(T * j / 8) * .42, -1.86) for j in range(9)]; tube([(p, .055) for p in rg], "iron", W * 1.6, METAL, sides=4, caps=(False, False)); [tube([((0, 1.35, -1.86), .045), (rg[j], .045)], "iron", W * 1.6, METAL, sides=4, caps=(False, False)) for j in (0, 2, 4, 6)]; tube([((0, 1.35, -1.5), .10), ((0, 1.35, -1.9), .10)], "brass", W, METAL, sides=6)
part = 0; tube([((0, 3.15, 0), .42), ((0, 3.32, 0), .42), ((0, 3.40, 0), .20)], "brass", W * 1.1, METAL, sides=8); link((0, 3.62, 0), (0, 1, 0), (1, 0, 0), .30, .27, .09, "iron", W * 1.4, 8)
tube([((0, 2.62, 1.05), .13), ((0, 2.72, 1.45), .13)], "brass", W, METAL, sides=6); tube([((0, 2.72, 1.42), .20), ((0, 2.74, 1.75), .34)], "brass", W * 1.1, METAL, sides=8, caps=(True, False)); part = 2; g = [V(math.sin(T * (j + .5) / 8) * .30, 2.74 + math.cos(T * (j + .5) / 8) * .30, 1.74) for j in range(8)]; x0, y0, *_ = AT["lamp"]; uv = [(x0 + 16 + 14 * math.sin(T * (j + .5) / 8), y0 + 16 - 14 * math.cos(T * (j + .5) / 8)) for j in range(8)]; [quad([g[i] for i in q][::-1], [uv[i] for i in q][::-1], W * 1.15, GEM) for q in ((0, 1, 2, 3), (0, 3, 4, 7), (4, 5, 6, 7))]
part = 0; tube([((1.05, 2.6, .55), .09), ((1.35, 3.0, .75), .09), ((1.0, 3.35, .5), .09), ((.3, 3.3, .1), .09)], "brass", W * .9, METAL, sides=5, caps=(False, False)); done("bell", 1.0, .55)

# ================================================================== the manta: wings along x to 4, nose at z 1.7, tail to z -7; back = part 0, belly = part 1, tail = 2
st = [(0, 1.45, -1.75, .52), (.55, 1.62, -1.65, .46), (1.15, 1.25, -1.35, .32), (1.9, .85, -1.15, .22), (2.7, .30, -1.10, .14), (3.4, -.35, -1.25, .07), (4.0, -1.10, -1.50, .0)]
def surf(s, x, up): z1, z0, h = [np.interp(x, [q[0] for q in st], [q[k] for q in st]) for k in (1, 2, 3)]; return [V(s * x, up * h * p, mix(z1, z0, f)) for f, p in ((0, .10), (.28, 1.0 if up > 0 else .55), (.62, .72 if up > 0 else .45), (1, .0))]
for up, cell in ((1, "coat"), (-1, "bone")):
    part = 0 if up > 0 else 1
    for s in (1, -1):
        for (a, *_), (b, *_) in zip(st, st[1:]):
            A_, B_ = surf(s, a, up), surf(s, b, up)
            for k in range(3): f = [A_[k], B_[k], B_[k + 1], A_[k + 1]]; f = f if (s > 0) == (up > 0) else f[::-1]; f = f if np.linalg.norm(np.cross(f[2] - f[0], f[3] - f[1])) > 1e-5 else f; quad(f, skin(f, V(0, 1, 0), cell, 12), W * ((1.15 if k == 0 else .95) if up > 0 else (1.05 if k else .55)))
part = 0
for s in (1, -1): tube([((s * .52, -.02, 1.45), .20, .13), ((s * .62, -.05, 1.95), .17, .09), ((s * .50, -.10, 2.4), .05, .04)], "coat", W * 1.2, sides=4); lump((s * .74, .10, 1.42), (.11, .11, .13), "light", 8, col=V(.75, 1, .85), kind=GEM)
for s in (1, -1): quad([V(s * .5, .47, .55), V(s * 1.15, .36, .75), V(s * 1.35, .28, .45), V(s * .75, .46, .25)][::s], fit("bone", [(0, 0), (8, 0), (8, 4), (0, 4)], (.2, .2)), V(.24, .46, .46))      # the pale shoulder marks
part = 2; tube([((0, .12, -1.5), .20), ((0, .10, -2.4), .11), ((0, .08, -3.5), .085), ((0, .06, -4.6), .07), ((0, .05, -5.8), .05), ((0, .05, -7.0), .015)], "coat", W * 1.0, sides=4, caps=(False, False)); hull([(0, .30, -1.45), (0, .62, -1.95), (0, .25, -1.95), (.05, .28, -1.7), (-.05, .28, -1.7)], "coat", W); done("manta", .6, .8, True)

# ================================================================== the reef: antlers, a fan, a brain stone, tubes, a table, an anemone's foot, a small fish; each stands at y 0
def branch(p, d, l, r, deep, cell, G, col=W):
    p, d = V(p), unit(V(d)); q = p + d * l; e = r * .74; tube([(p, r), (mix(p, q, .55) + V(G.rand() - .5, 0, G.rand() - .5) * .12 * l, r * .85), (q, e)], cell, col, sides=5 if deep == 3 else 4, caps=(False, False), k=18)
    if deep == 0: tube([(q, e), (q + d * .12, e * 1.05), (q + d * .26, .02)], "tip", W * 1.1, GEM, sides=4, caps=(False, False)); return
    a = unit(np.cross(d, V(G.rand() - .5, .2, G.rand() - .5))); n = 3 if deep == 3 else 2
    for i in range(n): g = T * i / n + G.rand() * .9; b = np.cross(d, a); o = a * math.cos(g) + b * math.sin(g); branch(q - d * .04, d * .95 + o * (.72 if n == 3 else .62) + V(0, .30, 0), l * (.72 + .15 * G.rand()), e * .92, deep - 1, cell, G, col)
branch((0, -.1, 0), (.05, 1, .05), .95, .26, 2, "red", np.random.RandomState(2)); branch((.1, .25, 0), (.8, .8, .3), .75, .17, 1, "red", np.random.RandomState(5)); branch((-.1, .2, 0), (-.8, .75, -.4), .7, .17, 1, "red", np.random.RandomState(8)); done("antler", .8, .6)
X, Y, A, B = AT["fan"]; g = [[V(mix(-1.35, 1.35, u), 2.75 * (1 - v), .38 * (2 * u - 1) ** 2 + .16 * math.sin(v * 5)) for u in np.linspace(0, 1, 5)] for v in np.linspace(0, 1, 4)]
for i in range(3):
    for j in range(4): u, v = lambda q: X + .3 + (A - .6) * q / 4, lambda q: Y + .3 + (B - .6) * q / 3; quad([g[i + 1][j], g[i + 1][j + 1], g[i][j + 1], g[i][j]], [(u(j), v(i + 1)), (u(j + 1), v(i + 1)), (u(j + 1), v(i)), (u(j), v(i))], W, LEAF)
tube([((0, -.1, .1), .17), ((0, .6, .06), .12), ((.03, 1.4, .02), .07), ((0, 2.1, .0), .03)], "violet", V(1.2, .9, 1.1), sides=5, caps=(False, False)); [tube([((0, .55, .06), .08), ((s * .5, 1.15, .1), .055), ((s * .85, 1.9, .2), .02)], "violet", V(1.2, .9, 1.1), sides=4, caps=(False, False)) for s in (1, -1)]; done("fan", .3, .9)
g = [[V(math.cos(T * j / 9) * r * (1 + .06 * math.sin(j * 2.3)), y, math.sin(T * j / 9) * r) for j in range(9)] for r, y in ((.85, -.05), (1.0, .35), (.88, .75), (.55, 1.02), (.12, 1.12))]; loft(g, "brain", W * 1.05, caps=(False, True), k=20); done("brain", .4, .7)
G = np.random.RandomState(6)
for x, z, h, r in ((0, 0, 1.9, .24), (.42, .12, 1.45, .21), (-.38, .20, 1.25, .20), (.10, -.42, 1.55, .20), (-.25, -.30, .85, .17), (.45, -.30, .70, .16)):
    l = V(x * .35, 0, z * .35); q = path([((x, -.1, z), r * .8, r * .8), (V(x, h * .6, z) + l * .5, r * .95, r * .95), (V(x, h, z) + l, r * 1.18, r * 1.18)], 6); loft(q, "orange", W, caps=(False, False), k=18); m = sum(q[2]) / 6; loft([q[2], [m + (p - m) * .74 for p in q[2]], [m + (p - m) * .60 - V(0, .16, 0) for p in q[2]]], "orange", W * 1.3, caps=(False, False), k=18); bm = bmesh.new(); bm.faces.new([bm.verts.new(tuple(m + (p - m) * .62 - V(0, .15, 0))) for p in q[2]]); bm.normal_update(); (bm.faces[:][0].normal.y < 0) and bmesh.ops.reverse_faces(bm, faces=bm.faces[:]); mesh(bm, "mouth", W * 1.4)
done("tubes", .5, .65)
tube([((0, -.1, 0), .26), ((.05, .7, 0), .17), ((0, 1.15, 0), .24)], "rose", W * .9, sides=6, caps=(False, False))
for c, r, y in (((0, 0), 1.35, 1.2), ((.45, .2), .85, 1.65), ((-.5, -.2), .72, .75)): g = [[V(c[0] + math.cos(T * j / 10) * r * f * (1 + .10 * math.sin(j * 2.1 + r)), y + e, c[1] + math.sin(T * j / 10) * r * f * (1 + .10 * math.sin(j * 2.1 + r))) for j in range(10)] for f, e in ((.18, -.24), (.93, -.02), (1.0, .10), (.35, .02))]; loft(g[:3], "rose", W, caps=(False, False), k=16); loft(g[2:], "rose", W * 1.18, caps=(False, True), k=16)
tube([((.45, 1.2, .2), .14), ((.45, 1.6, .2), .20)], "rose", W * .8, sides=5, caps=(False, False)); done("table", .6, .6)
hull([(0, 0, .62), (.05, .22, .15), (-.05, .22, .15), (.05, -.22, .15), (-.05, -.22, .15), (.15, 0, .2), (-.15, 0, .2), (0, .1, -.45), (0, -.1, -.45)], "fish", W * 1.05, GEM, k=26); quad([V(0, -.05, -.4), V(0, -.36, -.85), V(0, .36, -.85), V(0, .05, -.4)], fit("fin", [(0, 0), (12, -8), (12, 14), (0, 8)], (0, 0)), W * 1.1, LEAF); quad([V(0, .18, .2), V(0, .18, -.25), V(0, .42, -.35), V(0, .36, .0)], fit("fin", [(0, 0), (12, 0), (12, 8), (0, 8)], (0, 0)), W * 1.1, LEAF); done("fish", .2, .9)

# ================================================================== the hook of the one who fishes from above: its eye at y 0, the bend at y -2.6, the point back up; feather, red float
P = [(0, -.22), (0, -.9), (0, -1.6), (.08, -2.15), (.42, -2.58), (.90, -2.62), (1.25, -2.28), (1.32, -1.75)]; tube([((x, y, 0), .115 if 1 < i < 6 else .10, .10) for i, (x, y) in enumerate(P)], "iron", W * 1.5, METAL, sides=6, caps=(True, False), square=.4)
hull([(1.18, -1.8, .09), (1.18, -1.8, -.09), (1.46, -1.8, .09), (1.46, -1.8, -.09), (1.30, -1.12, 0), (.98, -1.72, 0), (1.2, -1.45, 0)], "iron", W * 1.9, kind=METAL); link((0, .0, 0), (0, 1, 0), (1, 0, 0), .22, .17, .07, "iron", W * 1.5, 8); tube([((0, -.45, 0), .15), ((0, -.95, 0), .15)], "wrap", W * 1.3, sides=6)
for a in (0, 1.57): d = V(math.cos(a), 0, math.sin(a)); f = V(-d[2], 0, d[0]); card([(V(-.10 - .28 * e, -.55 - 1.5 * e, 0) - d * .26 + f * .1 * e, V(-.10 - .28 * e, -.55 - 1.5 * e, 0) + d * .26 + f * .1 * e) for e in (0, .5, 1)], "feather", W * 1.1, LEAF)
part = 1; x0, y0, *_ = AT["float"]; g = [[V(math.sin(T * j / 8) * r, 1.05 + y, math.cos(T * j / 8) * r) for j in range(9)] for r, y in ((.04, -.44), (.27, -.30), (.38, 0), (.30, .26), (.07, .44))]
for i in range(4):
    for j in range(8): v0, v1 = ((15.5, 12), (12, 8.2), (7.8, 4), (4, .4))[i]; quad([g[i][j], g[i][j + 1], g[i + 1][j + 1], g[i + 1][j]], [(x0 + 5, y0 + v0), (x0 + 12, y0 + v0), (x0 + 12, y0 + v1), (x0 + 5, y0 + v1)], W * 1.1, METAL)
tube([((0, 1.4, 0), .05), ((0, 1.85, 0), .04)], "wood", W * 1.4, sides=4); done("hook", .4, .7)
link((0, 0, 0), (0, 1, 0), (1, 0, 0), .30, .19, .07, "iron", W * 1.5, 8); done("link", .15, .85)
R = np.random.RandomState(11)
for i in range(2): lump((0, 0, 0), (.5, .38, .44), "wreck", 11, col=V(1.9, 1.75, 1.5), top=("sand", .3, .8)); done(f"clod{i}", .1, 1)

# ------------------------------------------------------------------ into Blender: one object each with its unwrapping, the shade of joints and corners baked, the scene saved
ONLY = None
bpy.ops.wm.read_factory_settings(use_empty=True); PNG = os.path.abspath(sys.argv[2])
mat = bpy.data.materials.new("kit"); mat.use_nodes = True; nt = mat.node_tree; bs = nt.nodes["Principled BSDF"]; at = nt.nodes.new("ShaderNodeVertexColor"); at.layer_name = "Col"; mx = nt.nodes.new("ShaderNodeMix"); mx.data_type = "RGBA"; mx.blend_type = "MULTIPLY"; mx.inputs[0].default_value = 1
im = nt.nodes.new("ShaderNodeTexImage"); im.image = bpy.data.images.load(PNG); im.interpolation = "Closest"; im.image.pack(); nt.links.new(im.outputs["Color"], mx.inputs[7]); nt.links.new(at.outputs["Color"], mx.inputs[6]); nt.links.new(mx.outputs[2], bs.inputs["Base Color"])
golden = [unit(V(math.cos(i * 2.39996) * math.sqrt(1 - ((i + .5) / 48) ** 2), math.sin(i * 2.39996) * math.sqrt(1 - ((i + .5) / 48) ** 2), (i + .5) / 48)) for i in range(48)]; lines = []; X = 0
for name, (faces, far, low) in MODELS.items():
    body = [f for f in faces if f[4] & 7 not in (GLOW, LEAF)]; tree = BVHTree.FromPolygons([Vector(p) for f in body for p in f[0]], [[4 * i + k for k in range(4)] for i in range(len(body))]) if body else None; out = []
    for p, uv, c, prt, kind in faces:
        n = unit(np.cross(p[2] - p[0], p[3] - p[1])); mid = sum(p) / 4; shade = []
        for x, col in zip(p, c):
            if kind & 7 in (GLOW, LEAF) or low >= 1 or tree is None: shade.append(col); continue
            t = unit(np.cross(n, V(.31, .87, .39))); b = np.cross(n, t); a_ = x + (mid - x) * .12 + n * .012; hit = 0
            for g in golden: h = tree.ray_cast(Vector(a_), Vector(t * g[0] + b * g[1] + n * g[2]), far); hit += (1 - h[3] / far) if h[0] is not None else 0
            shade.append(col * mix(1, low, min(1, 1.6 * hit / len(golden))))
        out.append((p, uv, shade, prt, kind))
    me = bpy.data.meshes.new(name); me.from_pydata([(x[0], -x[2], x[1]) for f in out for x in f[0]], [], [[4 * i + k for k in range(4)] for i in range(len(out))]); uvl = me.uv_layers.new(name="UVMap"); cl = me.color_attributes.new("Col", "FLOAT_COLOR", "CORNER")
    for i, f in enumerate(out):
        for k in range(4): uvl.data[4 * i + k].uv = (f[1][k][0] / SW, 1 - f[1][k][1] / SH); cl.data[4 * i + k].color = (*f[2][k], 1)
    me.materials.append(mat); ob = bpy.data.objects.new(name, me); bpy.context.collection.objects.link(ob); ob.location.x = X; X += 12; print(name, len(out), "faces", flush=True)
    raw = b"".join(struct.pack(">12h8h", *(int(round(v * 2000)) for x in f[0] for v in x), *(int(round(v)) for x in f[1] for v in (x[0] * 4096 / SW, x[1] * 4096 / SH))) + bytes(int(round(255 * min(1, max(0, v)))) for x in f[2] for v in x) + bytes((f[3], f[4])) for f in out); s = base64.b64encode(gzip.compress(raw, 9, mtime=0)).decode()
    lines.append(f"    static final Props.Model {name.upper()} = Props.read({len(out)}, {max(f[3] for f in out) + 1},\n            " + "\n            + ".join(f'"{s[i:i + 230]}"' for i in range(0, len(s), 230)) + ");")
bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, "kit.blend"))
open(sys.argv[1], "w", encoding="utf8").write("package com.newuniverse.nusmp.vfx.client.follower.magic;\n\n/** The Abyss Harpooner's solid things, modelled in Blender: docs/owner/art/follower_rework/abyss_harpooner/kit/make_kit.py writes this file. Drawn by {@link HarpoonerMoves}. */\nfinal class HarpoonerModels {\n    private HarpoonerModels() {}\n\n" + "\n".join(lines) + "\n}\n")
