"""Models the solid things of Fenrir's second ten attacks in Blender: the Gjallarhorn on its post, the iron jaw, the wolf Skoll, ice blades, the ice spear, the wolf stake and its link, Gleipnir's great link and its broken half, the golden collar, the free Fenrir,
the wolf of thunder and the wolf of snow, hail and drifts, the broken sky, the broken spears of Asgard, plates of ice and the wolf at the end of the world. Unwraps them onto magic_kit_fenrirb.png, bakes the soft shade of joints and corners
into the corners' colours, saves fenrirb_kit.blend beside this file and writes FenrirBModels.java (drawn by Props.thing and FenrirBMoves.spirit).
  <python with bpy> fenrirb_make_kit.py <FenrirBModels.java to write> <magic_kit_fenrirb.png>
Blocks, y up, the front looks along +z. The corners of a face: the lower edge first (0, 1), then the upper one (2, 3), so Props can cut it at any height."""
import base64, gzip, math, os, struct, sys
import bpy, bmesh, numpy as np
from mathutils import Vector
from mathutils.bvhtree import BVHTree
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE); sys.dont_write_bytecode = True
from fenrirb_paint_kit import AT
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

# ================================================================== a wolf's head, in the cloth of each wolf. The middle of the skull is the origin, it looks along +z, half a skull is about .6 wide; the jaw is a model of its own that hangs from HINGE
HINGE = V(0, -.27, .22)
def skull(fur, pale, eye, col=W, ear=1., cheek=True, crown=(), teeth="tooth", L=1., brow=None, kind=MATTE, small=True):
    z = lambda v: .4 + (v - .4) * L if v > .4 else v; P = lambda pts: [(x, y, z(q)) for x, y, q in pts]
    sym([(.44, .60, -.20), (.60, .16, -.30), (.50, -.34, -.16), (.30, .62, .28), (.54, .16, .32), (.44, -.28, .40), (.36, .50, -.72), (.46, -.32, -.66), (.56, .1, -.6), (0, .70, .02)], fur, col, kind)
    sym(P([(.20, .44, .34), (.10, .16, 1.30), (.13, .06, 1.38), (.25, .22, .60), (.30, .06, .5)]), fur, V(col) * 1.05, kind)                                       # the bridge of the nose
    sym(P([(.33, .06, .42), (.20, .06, 1.16), (.17, -.02, 1.40), (.16, -.20, 1.42), (.23, -.24, 1.12), (.36, -.27, .52), (.1, .04, 1.42)]), pale, W * .98, kind)      # the lips
    sym(P([(.10, .13, 1.40), (.125, .05, 1.50), (.05, -.06, 1.52), (.09, .15, 1.28), (.07, -.05, 1.38)]), "ink", W * 1.6)
    sym(P([(.24, -.25, .45), (.14, -.21, 1.34), (.2, -.31, .5), (.10, -.27, 1.28)]), "pink", W * .55)                                                              # the roof of the mouth
    both(P([(.09, .40, .52), (.44, .60, .26), (.56, .42, .22), (.13, .26, .62), (.42, .38, .46), (.30, .56, .16)]), brow or fur, V(col) * (.72 if not brow else 1), kind)                   # heavy brows
    both(P([(.15, .22, .58), (.42, .345, .455), (.44, .20, .44), (.26, .13, .56), (.29, .23, .60)]), eye, W * 1.1, GEM, k=30)
    for s in (1, -1): f = [V(*p) for p in P([(s * .16, .20, .60), (s * .42, .20, .48), (s * .42, .33, .48), (s * .17, .25, .60)])]; face([p + V(0, 0, .02) for p in f], (0, .1, 1), "light", col=(V(.35, .9, 1) if eye == "eyec" else V(1, .72, .25)) * .7, kind=GLOW)
    for s in (1, -1):                                                                                                                                             # ears: a shell, dark and pink inside
        e = lambda x, y, q: (s * x, .52 + (y - .52) * ear, q); hull([e(.08, .58, .16), e(.62, .40, .04), e(.36, .50, -.34), e(.50, 1.24, -.08), e(.34, .54, .32)], fur, V(col) * .94, kind, axis=((s * .36, .5, 0), (s * .16, .8, -.1), .9 * ear)); hull([e(.16, .62, .245), e(.56, .50, .16), e(.485, 1.08, .02), e(.35, .60, .30)], "pink", W * .8, kind)
    for x, y, q, l, w in ((.135, -.18, 1.30, .40, .065), (.20, -.22, 1.10, .16, .055), (.24, -.23, .94, .18, .06), (.27, -.24, .76, .18, .06))[:4 if small else 1]: [lock((s * x, y, z(q)), (s * .12, -1, .06), l, w, teeth, bend=(0, 0, -.12), flat=1.1) for s in (1, -1)]
    if cheek:
        for y, q, d, l, w in ((.22, -.10, (1, .15, -.75), .62, .19), (-.02, .06, (1, -.22, -.62), .74, .22), (-.24, .02, (.72, -.62, -.52), .66, .20)): [lock((s * .46, y, q), (s * d[0], d[1], d[2]), l, w, pale, bend=(0, -.18, -.2), flat=.55, kind=kind) for s in (1, -1)]
    for x, y, q, d, l, w, c in crown: [lock((s * x, y, q), (s * d[0], d[1], d[2]), l, w, c, bend=(0, -.22, -.1), kind=kind) for s in ((1, -1) if x else (1,))]
def jaw(fur, pale, col=W, teeth="tooth", L=1., chin=True, kind=MATTE, small=True):
    z = lambda v: v * L if v > 0 else v
    sym([(.31, .05, -.10), (.33, -.06, z(.24)), (.13, .02, z(1.0)), (.15, -.12, z(.98)), (.30, -.26, .0), (.22, -.27, z(.42)), (.09, -.19, z(.9)), (.05, .0, z(1.06))], pale, V(col) * .95, kind)
    sym([(.21, .07, 0), (.10, .055, z(.86)), (.15, .13, z(.35)), (.06, .10, z(.80))], "pink", W * 1.05)
    for x, q, l, w in ((.115, .95, .32, .055), (.17, .70, .14, .045), (.20, .50, .15, .05))[:3 if small else 1]: [lock((s * x, .0, z(q)), (s * .1, 1, .05), l, w, teeth, bend=(0, 0, -.1), flat=1.1, up=(1, 0, 0)) for s in (1, -1)]
    if chin: lock((0, -.18, z(.62)), (0, -1, -.35), .42, .15, pale, kind=kind, up=(1, 0, 0)); [lock((s * .17, -.2, z(.25)), (s * .2, -1, -.6), .46, .15, fur, col, kind=kind, up=(1, 0, 0)) for s in (1, -1)]
CROWN = lambda c, d, l=1.: ((0, .60, .05, (0, .75, -1), .62 * l, .17, c), (.24, .56, -.18, (.25, .72, -1), .74 * l, .20, c), (0, .52, -.42, (0, .60, -1), .95 * l, .24, d), (.44, .28, -.40, (.72, .42, -1), .92 * l, .23, c), (.46, -.02, -.52, (.80, -.05, -1), 1.0 * l, .24, d), (.32, -.30, -.50, (.5, -.65, -1), .92 * l, .23, c))

# ================================================================== Gjallarhorn: from the mouthpiece (the origin) forward and down, then up into its great mouth; bound with silver
H = [((0, 0, 0), .085), ((0, -.10, .45), .125), ((0, -.27, 1.05), .20), ((0, -.28, 1.70), .30), ((0, -.10, 2.34), .40), ((0, .22, 2.94), .53), ((0, .66, 3.48), .70), ((0, 1.08, 3.94), .98)]; N = 10
rings = path([(p, r, r) for p, r in H], N); X, Y, a, b = AT["horn"]
for i in range(len(rings) - 1):
    for j in range(N): k = (j + 1) % N; u0, u1 = X + .3 + 6.3 * j, X + .3 + 6.3 * (j + 1) - .3; v0, v1 = (Y + 47.6 - 6.7 * i, Y + 47.6 - 6.7 * (i + 1)); f = [rings[i][j], rings[i][k], rings[i + 1][k], rings[i + 1][j]]; n = np.cross(f[2] - f[0], f[3] - f[1]); uv = [(u0, v0), (u1, v0), (u1, v1), (u0, v1)]; mid = V(H[i][0]) / 2 + V(H[i + 1][0]) / 2; f, uv = (f, uv) if n @ (sum(f) / 4 - mid) > 0 else (f[::-1], uv[::-1]); quad(f, uv, W * (.96 + .08 * (j % 2)))
def band(i, k, wide, up, cell, n=N, kind=METAL):
    """a ring round the horn between its rows i and i + 1, u runs round it"""
    p = mix(V(H[i][0]), V(H[i + 1][0]), k); r = mix(H[i][1], H[i + 1][1], k); d = unit(V(H[i + 1][0]) - V(H[i][0])); g = (H[i + 1][1] - H[i][1]) / np.linalg.norm(V(H[i + 1][0]) - V(H[i][0])); x = V(1, 0, 0); y = np.cross(d, x)
    ring = lambda s, e: [p + d * wide * s + (x * math.cos(T * (j + .5) / n) + y * math.sin(T * (j + .5) / n)) * (r + g * wide * s + e) for j in range(n)]
    A, B, C, D = ring(-1, .0), ring(-1, up), ring(1, up), ring(1, .0)
    for j in range(n):
        q = (j + 1) % n; o = B[j] + B[q] - 2 * p; w = 1 / n * (1 if cell == "srune" else 1); face([B[j], B[q], C[q], C[j]], o - d * (o @ d), cell, [(j * w, 0), ((j + 1) * w, 0), ((j + 1) * w, 1), (j * w, 1)] if cell == "srune" else [(j * .09, 0), (j * .09 + .09, 0), (j * .09 + .09, .3), (j * .09, .3)], kind=kind)
        for f, nn in (([A[j], A[q], B[q], B[j]], -d), ([D[j], D[q], C[q], C[j]], d)): face(f, nn, "edge", [(j * .09, .3), (j * .09 + .09, .3), (j * .09 + .09, 1), (j * .09, 1)], kind=kind)
band(1, .3, .10, .035, "gold"); band(3, .5, .17, .05, "srune"); band(5, .25, .22, .06, "srune")
M = V(H[-1][0]); d = unit(V(H[-1][0]) - V(H[-2][0])); y = np.cross(d, V(1, 0, 0)); ring = lambda r, z, n=N: [M + d * z + (V(1, 0, 0) * math.cos(T * (j + .5) / n) + y * math.sin(T * (j + .5) / n)) * r for j in range(n)]
A, B, C, D, E = ring(1.0, -.10), ring(1.14, -.05), ring(1.14, .07), ring(.92, .09), ring(.34, -.85)                                                            # the golden lip, and the dark inside
for j in range(N):
    q = (j + 1) % N; o = B[j] + B[q] - 2 * M; o -= d * (o @ d); u = j * .1; g = [(u, .1), (u + .1, .1), (u + .1, .5), (u, .5)]
    face([A[j], A[q], B[q], B[j]], o - d * 2, "gold", g, W * .8, METAL); face([B[j], B[q], C[q], C[j]], o, "gold", g, kind=METAL); face([C[j], C[q], D[q], D[j]], d, "gold", g, W * 1.1, METAL); face([D[j], D[q], E[q], E[j]], -o, "horn", [(u, 0), (u + .1, 0), (u + .1, .4), (u, .4)], [W * .62, W * .62, W * .10, W * .10])
face([E[0], E[3], E[6], E[8]], d, "ink"); face([E[0], E[1], E[2], E[3]], d, "ink"); face([E[3], E[4], E[5], E[6]], d, "ink"); face([E[8], E[9], E[0], E[0]], d, "ink"); face([E[6], E[7], E[8], E[8]], d, "ink")
loft(path([((0, .02, -.16), .15, .15), ((0, 0, -.05), .12, .12), ((0, -.01, .1), .11, .11)], 6), "gold", W, METAL)
for x, l in ((-.20, .8), (.06, 1.05), (.28, .7)): hull([(x + a, y0, 1.74 + q) for a, y0, q in ((-.10, -.52, -.05), (.10, -.52, -.05), (-.10, -.52, .0), (.10, -.52, 0), (-.12, -.52 - l * .7, .10), (.07, -.52 - l, .12), (.12, -.52 - l * .82, .16), (-.12, -.52 - l * .7, .14))], "cloth")          # frozen banners hang from the middle band
done("horn", .35, .5)
# its post: a stone foot with knotwork, an old trunk and a fork of two wolf paws that hold the horn (origin = the foot; the horn lies at 2.15)
hull([(s * x, y0, t * q) for s in (1, -1) for t in (1, -1) for x, y0, q in ((.62, -.4, .62), (.62, .10, .62), (.46, .34, .46))], "stone", top=("snow", .9)); hull([(s * x, y0, t * q) for s in (1, -1) for t in (1, -1) for x, y0, q in ((.36, .3, .36), (.30, .95, .30))], "knot", W * 1.05)
loft(path([((0, .9, 0), .19, .19), ((.02, 1.35, 0), .16, .16), ((0, 1.72, 0), .20, .16)], 6), "wood"); band_ = path([((0, 1.05, 0), .225, .225), ((0, 1.25, 0), .215, .215)], 6); loft(band_, "gold", W, METAL)
for s in (1, -1): loft(path([((s * .06, 1.66, 0), .13, .13), ((s * .34, 1.88, 0), .12, .12), ((s * .42, 2.16, 0), .12, .11)], 5), "wood", W * 1.1); [lock((s * .42, 2.12, q), (-s * .25, 1, q * 2), .30, .07, "tooth", bend=(-s * .5, 0, 0)) for q in (-.10, .0, .10)]
done("post", .4, .55)

# ================================================================== the iron jaw: a wolf's muzzle forged like a trap. The hinge is the origin; both halves reach 2.5 forward, the teeth of the upper one down, of the lower one up
def teeth(up, rows, y):
    for x, q, l, w in rows: [lock((s * x, y, q), (s * -.10, up, .02), l, w, "edge", bend=(0, 0, -.10), flat=.9, kind=METAL, up=(1, 0, 0)) for s in ((1, -1) if x else (1,))]
sym([(.98, .02, -.05), (1.04, .00, .95), (.62, .00, 2.25), (.40, .02, 2.50), (.98, .34, -.05), (1.0, .32, .9), (.60, .34, 2.2), (.38, .32, 2.46)], "iron", W * 1.15, METAL); sym([(.92, .32, .0), (.94, .30, .85), (.54, .30, 2.15), (.62, .86, .05), (.46, .92, .75), (.30, .62, 2.05), (.32, .32, 2.36), (.16, .66, 1.9)], "iron", W * .95, METAL, out=(0, -1, 0))
sym([(.93, -.05, .02), (.97, -.05, .9), (.53, -.05, 2.17), (.33, -.05, 2.38), (.9, .05, .1), (.5, .05, 2.1)], "pink", W * .5); sym([(.24, .60, 2.10), (.26, .36, 2.52), (.12, .30, 2.62), (.14, .66, 2.2), (.1, .5, 2.56)], "iron", W * .55, METAL)                              # the dark palate, the nose
sym([(.07, .94, .10), (.07, 1.00, .7), (.05, .72, 1.95), (.10, .86, .1), (.10, .86, .8), (.08, .60, 1.95)], "edge", W * .9, METAL)                                   # the ridge
both([(.14, 1.00, .62), (.70, 1.02, .05), (.86, .66, .20), (.22, .72, 1.18), (.72, .60, .72), (.60, .92, .55)], "iron", W * 1.25, METAL)                              # iron brows
both([(.24, .60, 1.18), (.70, .74, .74), (.80, .48, .72), (.40, .44, 1.20), (.52, .60, 1.06)], "eyec", W, GEM, k=30)
for s in (1, -1): face([(s * .28, .50, 1.24), (s * .76, .52, .86), (s * .70, .70, .86), (s * .28, .60, 1.23)], (s * .5, .1, 1), "light", col=(.3, .85, 1), kind=GLOW); hull([(s * x, y0, q) for x, y0, q in ((.34, .86, .1), (.88, .66, -.02), (.62, .72, -.45), (.92, 1.75, -.42), (.60, .9, .22))], "iron", W * 1.05, METAL)
teeth(-1, ((.0, 2.36, .42, .10), (.20, 2.38, .46, .10), (.46, 2.22, 1.02, .15), (.66, 1.86, .50, .13), (.80, 1.48, .56, .13), (.92, 1.08, .52, .13), (.96, .68, .46, .12), (.95, .30, .40, .11)), .06)
for s in (1, -1):
    for q in (.25, .95, 1.6): a = 1.03 - .13 * (q > 1) - .18 * (q > 1.5); hull([(s * (a + o), .17 + h, q + w) for o, h, w in ((-.06, .07, 0), (-.06, -.07, 0), (-.06, 0, .07), (-.06, 0, -.07), (.06, .0, 0))], "gold", W, METAL)
done("jawup", .35, .5)
sym([(.92, -.02, -.05), (.96, .0, .95), (.54, .0, 2.10), (.32, -.02, 2.34), (.92, -.34, -.05), (.94, -.32, .9), (.52, -.34, 2.05), (.30, -.32, 2.28)], "iron", W * 1.15, METAL); sym([(.86, -.30, .0), (.86, -.30, .85), (.48, -.30, 2.0), (.55, -.62, .1), (.45, -.62, .8), (.24, -.50, 1.9)], "iron", W * .9, METAL, out=(0, 1, 0)); sym([(.86, .05, .02), (.89, .05, .9), (.46, .05, 2.02), (.26, .05, 2.24), (.8, -.05, .1), (.4, -.05, 2.0)], "pink", W * .5)
teeth(1, ((.10, 2.24, .36, .09), (.34, 2.14, .86, .14), (.56, 1.86, .42, .12), (.70, 1.52, .50, .12), (.82, 1.14, .48, .12), (.88, .76, .44, .12), (.88, .38, .38, .11)), -.06)
for s in (1, -1):                                                                                                                                                 # the springs of the trap at its hinge
    for i in range(4): x0, x1 = s * (.30 + .17 * i), s * (.30 + .17 * i + .12); loft([[(x, math.cos(T * (j + .5) / 6) * r - .0, -.10 + math.sin(T * (j + .5) / 6) * r) for j in range(6)] for x, r in ((x0, .20), (x0, .27), (x1, .27), (x1, .20))], "gold" if i % 2 else "edge", W * (.8 if i % 2 else .9), METAL, caps=(False, False))
    hull([(s * x, y0, q) for x, y0, q in ((.98, .24, -.3), (.98, -.24, -.3), (.98, .24, .12), (.98, -.24, .12), (1.10, .16, -.22), (1.10, -.16, -.22), (1.10, .16, .06), (1.10, -.16, .06))], "iron", W * 1.4, METAL)
done("jawlow", .35, .5)

# ================================================================== Skoll, who hunts the sun: lean, the colour of embers. Trunk (origin = the middle of the chest), head, jaw, legs in two pieces, tail; about 3 long
loft(path([((0, -.02, -1.62), .20, .20), ((0, .02, -1.30), .34, .36), ((0, .0, -.80), .31, .33), ((0, -.06, -.25), .38, .46), ((0, -.10, .25), .43, .58), ((0, .02, .62), .36, .50), ((0, .26, .92), .28, .36), ((0, .46, 1.14), .24, .28)], 8), "furs", W * .95, axis=((0, 0, 1.2), (0, 0, -1), 2.9))
for a, y0, q, l in ((0, .46, .85, .70), (0, .52, .45, .72), (0, .46, .02, .66), (0, .36, -.45, .55), (0, .32, -.90, .46)): lock((a, y0 - .06, q), (0, .75, -1), l * .8, .17, "furs", W * .72, bend=(0, -.25, 0), flat=1.5)      # the raised back, dark
for s in (1, -1):
    for x, y0, q, dd, l in ((.24, .36, .92, (.8, .25, -1), .62), (.32, .08, .80, (.8, -.25, -1), .70), (.22, -.22, .72, (.5, -.8, -.8), .62), (.36, -.30, .32, (.35, -.7, -1), .50)): lock((s * x, y0, q), (s * dd[0], dd[1], dd[2]), l, .20, "furs", W * 1.12, bend=(0, -.2, -.1))
done("skolltrunk", .5, .5)
skull("furs", "furw", "eyes", ear=1.05, crown=CROWN("furs", "furs", .8), brow=None, L=1.08, small=False); moved(0, lambda p: p * .62); done("skollhead", .25, .5); jaw("furs", "furw", L=1.08, small=False); moved(0, lambda p: p * .62); done("skolljaw", .2, .6)
# legs hang along -y from their joint: thigh / shin with paw, front and hind
loft(path([((0, .16, 0), .17, .24), ((0, -.10, 0), .20, .27), ((0, -.42, .02), .13, .17), ((0, -.72, .0), .09, .11)], 6), "furs", W * 1.02, axis=((0, .2, 0), (0, -1, 0), .95)); done("skollarm", .3, .6)
loft(path([((0, .06, 0), .09, .11), ((0, -.34, .0), .07, .08), ((0, -.62, .02), .075, .085)], 6), "furs", W * .8, axis=((0, .1, 0), (0, -1, 0), .75)); hull([(s * x, y0, q) for s in (1, -1) for x, y0, q in ((.10, -.76, -.08), (.13, -.76, .20), (.10, -.60, -.08), (.11, -.60, .12), (.08, -.66, .26))], "furs", W * .6); [lock((x, -.72, .22), (0, -.25, 1), .14, .035, "tooth", flat=1.) for x in (-.09, 0, .09)]; done("skollshin", .25, .6)
loft(path([((0, .20, .02), .19, .30), ((0, -.12, .04), .20, .30), ((0, -.44, .10), .13, .18), ((0, -.66, .14), .085, .11)], 6), "furs", W * 1.02, axis=((0, .2, 0), (0, -1, 0), .9)); done("skollthigh", .3, .6)
loft(path([((0, .02, 0), .115, .115), ((0, -.10, -.02), .30 * .3, .09), ((0, -.46, .02), .07, .08), ((0, -.62, .04), .075, .085)], 6), "furs", W * .8, axis=((0, .1, 0), (0, -1, 0), .75)); hull([(s * x, y0 , q + .02) for s in (1, -1) for x, y0, q in ((.10, -.76, -.08), (.13, -.76, .20), (.10, -.60, -.08), (.11, -.60, .12), (.08, -.66, .26))], "furs", W * .6); [lock((x, -.72, .24), (0, -.25, 1), .14, .035, "tooth", flat=1.) for x in (-.09, 0, .09)]; done("skollhock", .25, .6)
loft(path([((0, 0, 0), .10, .10), ((0, .06, -.35), .20, .20), ((0, .10, -.80), .26, .25), ((0, .10, -1.25), .17, .16), ((0, .06, -1.65), .02, .02)], 6), "furs", W, axis=((0, 0, 0), (0, 0, -1), 1.7)); [lock((s * .12, .10, -.55 - .3 * i), (s * .45, .25 - .3 * i, -1), .6, .13, "furs", W * 1.15) for i in (0, 1) for s in (1, -1)]; done("skolltail", .3, .6)
# the ice that grows behind him: blades that lean the way he ran (+z), three kinds
for i, rows in enumerate((((0, 0, (.10, 1, .75), 1.55, .24), (-.26, -.12, (-.55, 1, .45), 1.05, .17), (.28, .10, (.62, 1, .55), .92, .16), (.08, .34, (.2, .8, 1.1), .70, .12)), ((0, 0, (-.18, 1, .85), 1.95, .27), (.27, -.16, (.7, 1, .35), 1.15, .18), (-.25, .22, (-.75, .9, .9), .80, .14)), ((0, 0, (.25, 1, .6), 1.10, .20), (-.22, .10, (-.45, 1, .9), .82, .15), (.24, .22, (.8, .8, .8), .60, .11)))): [shard((x, -.12, q), dd, l, h) for x, q, dd, l, h in rows]; done(f"rime{i}", .3, .55)

# ================================================================== a spear of ice: the butt at the origin, the point at 3.7; a broad leaf, a gold collar, a shaft wound with leather, a frozen cloth
def leaf(z):
    E = [(0, 2.42, .09), (.25, 2.66, .10), (.33, 2.92, .10), (.20, 3.34, .07), (0, 3.72, .0)]
    for s in (1, -1):
        for t in (1, -1):
            for (x0, y0, t0), (x1, y1, t1) in zip(E, E[1:]): f = [V(0, y0, t0 * t), V(s * x0, y0, 0), V(s * x1, y1, 0), V(0, y1, t1 * t)]; v = lambda y0: (y0 - 2.42) / 1.3; h = lambda x: .5 + x * 1.4 * s; face(f, (s * .4, 0, t), "ice", [(h(0), v(y0)), (h(x0), v(y0)), (h(x1), v(y1)), (h(0), v(y1))], [W * 1.12, W * .86, W * .92, W * 1.2] if s * t > 0 else [W * .9, W * .74, W * .8, W], GEM)
leaf(0); [shard((s * .09, 2.46, 0), (s * .9, .62, 0), .46, .075, 4) for s in (1, -1)]
loft(path([((0, 0, 0), .055, .055), ((0, 1.2, 0), .062, .062), ((0, 2.4, 0), .055, .055)], 6), "frost", W * .95, axis=((0, 0, 0), (0, 1, 0), 2.4), k=22); loft(path([((0, 1.0, 0), .083, .083), ((0, 1.55, 0), .083, .083)], 6), "leather", W * 1.3); [loft(path([((0, y0, 0), .08, .08), ((0, y0 + .04, 0), .12, .12), ((0, y0 + .12, 0), .12, .12), ((0, y0 + .16, 0), .08, .08)], 6), "gold", W, METAL, caps=(False, False)) for y0 in (2.24, .92)]
shard((0, .06, 0), (0, -1, 0), .34, .085, 4); hull([(a, y0, q) for a, y0, q in ((.04, 2.22, -.03), (.04, 2.22, .03), (.04, 1.86, -.03), (.04, 1.86, .03), (.42, 2.10, .03), (.42, 2.10, -.02), (.40, 1.66, .10), (.40, 1.66, .05))], "cloth"); hull([(a, y0, q) for a, y0, q in ((.40, 2.10, .03), (.40, 2.10, -.02), (.40, 1.66, .10), (.40, 1.66, .05), (.78, 1.84, -.04), (.70, 1.60, .0), (.92, 1.48, -.06))], "cloth", W * .92)
done("spear", .2, .6)

# ================================================================== the stake of Chain Web: a carved stone post, 2.9 high, and on it a stone wolf that looks along +z and holds a ring in its teeth
hull([(s * x, y0, t * x) for s in (1, -1) for t in (1, -1) for x, y0 in ((.44, -.5), (.44, .12), (.34, .26))], "stone", top=("snow", .9))
for t, n in enumerate(((0, 0, 1), (1, 0, 0), (0, 0, -1), (-1, 0, 0))):
    n = V(n); s = np.cross(V(0, 1, 0), n); c = lambda u, y0, r: s * u * r + n * r + V(0, y0, 0); face([c(-1, .2, .30), c(1, .2, .30), c(1, 1.72, .25), c(-1, 1.72, .25)], n, "knot"); face([c(-1, 1.70, .285), c(1, 1.70, .285), c(1, 1.94, .285), c(-1, 1.94, .285)], n, "grune", [(t * .25, 0), (t * .25 + .25, 0), (t * .25 + .25, 1), (t * .25, 1)], kind=METAL)
    face([c(-1, 1.70, .285), c(1, 1.70, .285), c(1, 1.70, .2), c(-1, 1.70, .2)], (0, -1, 0), "gold", [(0, 0), (.3, 0), (.3, .1), (0, .1)], W * .6, METAL); face([c(-1, 1.94, .285), c(1, 1.94, .285), c(1, 1.94, .1), c(-1, 1.94, .1)], (0, 1, 0), "gold", [(0, 0), (.3, 0), (.3, .1), (0, .1)], W, METAL)
hull([(s * x, y0, q) for s in (1, -1) for x, y0, q in ((.25, 1.94, -.22), (.25, 1.94, .2), (.30, 2.3, -.26), (.30, 2.3, .1))], "stone", W * .9); at = len(Q); part = 1; skull("stone", "stone", "eyec", W * 1.05, ear=.9, cheek=False, crown=CROWN("stone", "stone", .6)[4:5], teeth="tooth", small=False); moved(at, lambda p: p * .66 + V(0, 2.62, .12)); at = len(Q); jaw("stone", "stone", W * .95, chin=False, small=False); a_ = .40; moved(at, lambda p: (lambda q: q * .66 + V(0, 2.62, .12) + HINGE * .66)(V(p[0], p[1] * math.cos(a_) - p[2] * math.sin(a_), p[1] * math.sin(a_) + p[2] * math.cos(a_))))
done("stake", .4, .45)
def oval(h, w, t, n, cell, far=1., rune=False, cut=None, sides=4):
    """a link that stands along y, h long and w wide outside, t thick, in n corners; cut = only the lower half, torn open"""
    out = []
    for j in range(n): a = T * (j + .5) / n; c, s = math.cos(a), math.sin(a); r = w / 2 - t / 2; y0 = (h / 2 - w / 2) * np.sign(s); out.append((V(c * r, s * r + y0, 0), V(c, s, 0)))
    o = range(n) if cut is None else [j for j in range(n) if j not in cut]
    for j in o:
        (p, pn), (q, qn) = out[j], out[(j + 1) % n]; l = np.linalg.norm(q - p) * 8 / 32; u = j * .125 % 1
        S = lambda c, m: [c + m * t / 2 + V(0, 0, t * .30), c + m * t * .30 + V(0, 0, t / 2), c - m * t * .30 + V(0, 0, t / 2), c - m * t / 2 + V(0, 0, t * .30), c - m * t / 2 - V(0, 0, t * .30), c - m * t * .30 - V(0, 0, t / 2), c + m * t * .30 - V(0, 0, t / 2), c + m * t / 2 - V(0, 0, t * .30)] if sides == 8 else [c + m * t / 2 + V(0, 0, t * .42), c - m * t / 2 + V(0, 0, t * .42), c - m * t / 2 - V(0, 0, t * .42), c + m * t / 2 - V(0, 0, t * .42)]
        A, B = S(p, pn), S(q, qn); mid = (p + q) / 2
        for k in range(sides): e = (k + 1) % sides; f = [A[k], A[e], B[e], B[k]]; nn = sum(f) / 4 - mid; runes = rune and k in ((1, 5) if sides == 8 else (0, 2)); face(f, nn, cell if not runes else "grune", [(u, .02), (u, .98), (u + .125, .98), (u + .125, .02)] if runes else [(u, .1), (u, .4), (u + l, .4), (u + l, .1)], W * (1.05 if runes else (.92, 1, .8, .78)[k % 4]), METAL)
    if cut is not None:
        for j, side in ((o[-1] + 1, 1), (o[0], -1)): p, pn = out[j % n]; tang = np.cross(V(0, 0, 1), pn) * side; [lock(p + pn * a * t + V(0, 0, b * t), tang + pn * a, t * l, t * .26, "light", V(1, .97, .82), flat=1., kind=GEM) for a, b, l in ((.2, .2, .9), (-.22, .1, .6), (.02, -.22, 1.2))]
oval(.72, .42, .115, 6, "gold", rune=True); done("link", .15, .6)
oval(2.5, 1.5, .40, 10, "gold", rune=True); done("greatlink", .5, .5); oval(2.5, 1.5, .40, 10, "gold", rune=True, cut=(0, 1, 2, 3, 4)); done("halflink", .5, .55)

# ================================================================== the collar of Fenrir: one half of a golden ring as big as a gate. It stands on its broken end (the origin) and bows out to +x, on top a wolf's head looks at the one on the other half
C0, RAD, N = V(0, 2.75, 0), 2.75, 9; A0, A1 = -math.pi / 2 + .06, math.pi / 2 - .42; rows = []
for j in range(N + 1): a = mix(A0, A1, j / N); rows.append((C0 + V(math.cos(a), math.sin(a), 0) * RAD, V(math.cos(a), math.sin(a), 0), .30 + .10 * math.sin(math.pi * j / N)))
for j in range(N):
    (p, m, r), (q, n, s) = rows[j], rows[j + 1]; S = lambda c, m, r: [c + m * r + V(0, 0, .24), c - m * r * .7 + V(0, 0, .30), c - m * r * .9, c - m * r * .7 - V(0, 0, .30), c + m * r - V(0, 0, .24), c + m * r * 1.12]; A, B = S(p, m, r), S(q, n, s); mid = (p + q) / 2; u = j * .125 % 1
    for k in range(6): e = (k + 1) % 6; f = [A[k], A[e], B[e], B[k]]; g = k in (0, 3); face(f, sum(f) / 4 - mid, "grune" if g else "gold", [(u, .98), (u, .02), (u + .125, .02), (u + .125, .98)] if k == 0 else [(u, .02), (u, .98), (u + .125, .98), (u + .125, .02)] if g else [(u, .1), (u, .35), (u + .12, .35), (u + .12, .1)], W * (1.06, .8, .8, 1.06, .95, 1)[k], METAL)
for j in (2, 5, 8): (p, m, r), w = rows[j], .10; tg = np.cross(V(0, 0, 1), m); loft([[p + tg * w * z + m * math.cos(T * (k + .5) / 6) * r * 1.22 + V(0, 0, math.sin(T * (k + .5) / 6) * .40) for k in range(6)] for z in (-1, 1)], "silver", W, METAL); lock(p - m * r * .8, -m, .62, .13, "edge", flat=1., kind=METAL)      # bands, and thorns that pressed into his neck
p, m, r = rows[-1]; tg = np.cross(V(0, 0, 1), m); at = len(Q); part = 1; skull("gold", "gold", "eyec", W * 1.05, ear=.9, cheek=False, crown=CROWN("gold", "gold", .5)[1:4:2], teeth="edge", kind=METAL, small=False); jaw_ = len(Q); jaw("gold", "gold", W, teeth="edge", chin=False, kind=METAL, small=False); moved(jaw_, lambda p: V(p[0], p[1] * math.cos(.35) - p[2] * math.sin(.35), p[1] * math.sin(.35) + p[2] * math.cos(.35)) + HINGE); moved(at, lambda v: p + tg * .35 + (V(0, 0, 1) * -v[0] + m * v[1] + tg * v[2]) * .78)
part = 2; b, m, r = rows[0]; [lock(b + V(-.02, x, q), (-1, .15 * x, 0), l, .13, "light", V(1, .95, .75), flat=1., kind=GEM) for x, q, l in ((.12, .1, .34), (-.10, -.1, .26), (.0, .16, .2), (.16, -.14, .22))]
done("collar", .5, .5)

# ================================================================== Fenrir set free: long, lean, made to be drawn as wind and snow. Trunk with a mane that streams back, head, jaw, legs in two pieces
loft(path([((0, .05, -2.15), .10, .10), ((0, .05, -1.70), .32, .34), ((0, .02, -1.05), .30, .32), ((0, -.04, -.35), .40, .50), ((0, -.10, .25), .46, .64), ((0, .04, .72), .40, .54), ((0, .32, 1.10), .32, .40), ((0, .54, 1.40), .27, .31)], 8), "furw", axis=((0, 0, 1.4), (0, 0, -1), 3.5))
for i in range(5): [lock((s * .16, .60 - .10 * i, 1.05 - .42 * i), (s * .30, .55, -1), 1.35 - .12 * i, .22, "furw", bend=(0, -.25, -.2)) for s in (1, -1)]
for s in (1, -1):
    for x, y0, q, dd, l in ((.28, .30, 1.0, (.7, .1, -1), 1.15), (.34, -.02, .80, (.7, -.3, -1), 1.25), (.24, -.36, .60, (.4, -.7, -1), 1.0)): lock((s * x, y0, q), (s * dd[0], dd[1], dd[2]), l, .24, "furw", bend=(0, 0, -.2))
done("freetrunk", .4, .7)
skull("furw", "furw", "eyec", ear=1.15, L=1.12, crown=CROWN("furw", "furw", 1.25)[1:5], small=False); moved(0, lambda p: p * .78); done("freehead", .25, .7); jaw("furw", "furw", L=1.12, small=False); moved(0, lambda p: p * .78); done("freejaw", .2, .7)
loft(path([((0, .20, 0), .20, .30), ((0, -.10, .02), .21, .31), ((0, -.55, .04), .12, .16), ((0, -.88, .02), .085, .10)], 6), "furw", axis=((0, .2, 0), (0, -1, 0), 1.1)); done("freethigh", .3, .7)
loft(path([((0, .02, 0), .085, .10), ((0, -.45, .0), .07, .08), ((0, -.74, .04), .12, .13), ((0, -.86, .16), .11, .10), ((0, -.86, .32), .03, .03)], 6), "furw", axis=((0, .1, 0), (0, -1, 0), 1.0)); done("freeshin", .3, .7)

# ================================================================== the two wolves of Storm and Blizzard. The first is a heap of thunder: round lumps of cloud that have grown into a wolf; the second is driven snow: a white mask, and long blades of snow that the wind tears back
skull("cloud", "cloud", "eyes", W * 1.05, ear=1.1, cheek=False, L=.96, teeth="edge")
for x, y0, q, r in ((0, .62, -.34, .42), (.40, .42, -.52, .44), (.62, .0, -.40, .42), (.52, -.40, -.42, .44), (.50, -.12, -.02, .27), (.40, -.36, .14, .22)): [lump((s * x, y0, q), (r, r * .86, r), "cloud", 13, .10, tint=.015, k=11, col=W * (1.22 - .22 * abs(q))) for s in ((1, -1) if x else (1,))]
done("stormhead", .5, .42); jaw("cloud", "cloud", W * 1.05, L=.96, chin=False, teeth="edge"); [lump(c, (r, r * .8, r), "cloud", 11, .1) for c, r in (((0, -.26, .30), .24), ((.16, -.28, .02), .24), ((-.16, -.28, .02), .24), ((0, -.24, .66), .16))]; done("stormjaw", .3, .5)
skull("snow", "snow", "eyec", W, ear=1.3, L=1.14, brow="ice", crown=())
for i, (n, r, y0, q, l, w) in enumerate(((7, .34, .06, -.15, 1.0, .15), (9, .50, 0, -.42, 1.5, .18), (9, .46, 0, -.80, 2.1, .20))):
    for j in range(n): a = T * (j + .5 * (i % 2)) / n + .1 * math.sin(j * 2.1); c, s = math.sin(a), math.cos(a); lock((c * r * 1.1, s * r + y0, q), (c * (.75 - .16 * i), s * (.62 - .14 * i) + .10, -1), l * (.78 + .4 * R.rand()), w, ("snow", "ice", "snow")[(i + j) % 3], bend=(0, .10, -.1), flat=.5, kind=(MATTE, GEM, MATTE)[(i + j) % 3])
done("snowhead", .4, .55); jaw("snow", "snow", L=1.14); done("snowjaw", .3, .6)
lump((0, 0, 0), (.20, .18, .19), "ice", 9, .12, kind=GEM); done("hail", .1, 1)
for i, pts in enumerate((((0, .52, -.1, 0), (.62, .30, .10, 0), (-.55, .34, -.2, 0), (.1, .36, .5, 0)), ((0, .80, 0, 0), (.80, .42, -.15, 0), (-.75, .50, .2, 0), (.15, .46, .62, 0), (-.2, .40, -.65, 0)))): b = 1.35 + .45 * i; hull([(math.cos(T * k / 9) * b * (1 + .12 * math.sin(k * 2.3)), -.1, math.sin(T * k / 9) * b * .82 * (1 + .12 * math.cos(k * 1.9))) for k in range(9)] + [(math.cos(T * k / 9) * b * .82, .15, math.sin(T * k / 9) * b * .68) for k in range(9)] + [(x, y0, q) for x, y0, q, _ in pts], "snow", out=(0, -1, 0)); done(f"drift{i}", .1, 1)

# ================================================================== the sky over Ragnarok Bolts: a round sheet of night ice, .6 thick, 7 wide to each side, broken into nine pieces (each in its place round the middle)
P9 = [V(0.3, -.2)] + [V(math.cos(T * k / 8 + .3 * math.sin(k * 1.7)), math.sin(T * k / 8 + .3 * math.sin(k * 1.7))) * (4.5 + 1.1 * math.sin(k * 2.9)) for k in range(8)]; RIMQ = [V(math.cos(T * k / 26), math.sin(T * k / 26)) * (7.0 + .9 * math.sin(k * 2.6) + .5 * math.sin(k * 5.3)) for k in range(26)]
for i, c in enumerate(P9):
    poly = list(RIMQ)
    for j, o in enumerate(P9):                                                # cut away what lies nearer to another piece
        if i == j: continue
        n = unit(o - c); m = (o + c) / 2; new = []
        for a, b in zip(poly, poly[1:] + poly[:1]):
            da, db = (a - m) @ n, (b - m) @ n
            if da <= 0: new.append(a)
            if da * db < 0: new.append(a + (b - a) * da / (da - db))
        poly = new
    clean = [p for k, p in enumerate(poly) if np.linalg.norm(p - poly[k - 1]) > .35]; g = c if i else V(0, 0); mid = sum(clean) / len(clean); th = .32 + .10 * (i % 3); sh = lambda p, y0, k: V(mid[0] + (p[0] - mid[0]) * k, y0, mid[1] + (p[1] - mid[1]) * k)
    hull([sh(p, -th, .90) for p in clean] + [sh(p, 0, 1.0) for p in clean] + [sh(p, th, .92) for p in clean], "sky", W * 1.1, k=11, tint=.10); [Q.__setitem__(k, (p, fit("ice", [(u * 1., v) for u, v in uv], (.3, .4)) if abs(unit(np.cross(p[2] - p[0], p[3] - p[1]))[1]) < .75 else uv, [x * V(.42, .46, .62) if abs(unit(np.cross(p[2] - p[0], p[3] - p[1]))[1]) < .75 else x for x in cc], a, GEM if abs(unit(np.cross(p[2] - p[0], p[3] - p[1]))[1]) < .75 else kk)) for k, (p, uv, cc, a, kk) in enumerate(Q)]
    done(f"sky{i}", .1, 1)
# ================================================================== a broken spear of Asgard, point down (the origin is its point): winged blade, collar with runes, and a shaft that is snapped twice, so that it runs down like a bolt
B = [(0, 0, 0), (.24, .58, .10), (.30, .92, .115), (.17, 1.42, .10), (.11, 1.62, .09)]
for s in (1, -1):
    for t in (1, -1):
        for (x0, y0, t0), (x1, y1, t1) in zip(B, B[1:]): face([V(0, y0, t0 * t), V(s * x0, y0, 0), V(s * x1, y1, 0), V(0, y1, t1 * t)], (s * .4, 0, t), "bolt", [(.5, y0 / 1.7), (.5 + s * x0, y0 / 1.7), (.5 + s * x1, y1 / 1.7), (.5, y1 / 1.7)], [W, W * .82, W * .82, W] if s * t > 0 else [W * .84, W * .70, W * .70, W * .84], METAL)
    hull([(s * x, y0, q) for x, y0, q in ((.08, 1.55, .06), (.08, 1.55, -.06), (.10, 1.85, .06), (.10, 1.85, -.06), (.50, 1.62, .0), (.72, 1.16, 0), (.46, 1.80, .03), (.46, 1.80, -.03))], "gold", W, METAL)
loft(path([((0, 1.56, 0), .10, .10), ((0, 1.62, 0), .16, .16), ((0, 1.86, 0), .16, .16), ((0, 1.92, 0), .10, .10)], 6), "silver", W, METAL)
for (x0, y0), (x1, y1), r in (((0, 1.9), (.10, 2.72), .085), ((-.20, 2.62), (.02, 3.60), .085), ((.24, 3.42), (.10, 4.30), .075)):
    d = unit(V(x1 - x0, y1 - y0, 0)); loft(path([((x0, y0, 0), r, r), ((x1, y1, 0), r, r)], 6), "bolt", W * .95, METAL, axis=((x0, y0, 0), d, 1)); [lock(V(x1, y1, 0) + V(a * r, 0, b * r), d + V(a * .3, 0, b * .3), l, r * .5, "light", V(1, .97, .8), flat=1., kind=GEM) for a, b, l in ((.5, .4, .26), (-.5, 0, .16), (.2, -.5, .20))]
    if y0 > 2: [lock(V(x0, y0, 0) + V(a * r, 0, b * r), -d + V(a * .3, 0, b * .3), l, r * .5, "light", V(1, .97, .8), flat=1., kind=GEM) for a, b, l in ((.5, .4, .2), (-.4, -.3, .26))]
done("asgard", .25, .6)

# ================================================================== World-Ending Howl: the ground breaks into thick plates of ice (hinged at their near edge, z 0), and the head of the wolf at the end of the world: night and stars, mountains of frost for a mane
for i, (w, l, sk) in enumerate(((1.35, 1.9, .2), (1.1, 1.6, -.25), (1.55, 1.75, .05))): o = [(-w * .8, 0), (w * .75, .08), (w, l * .55), (w * .55 + sk, l), (-w * .5 + sk, l * .94), (-w, l * .45)]; hull([(x, .06, q) for x, q in o] + [(x * .92, -.42, q * .94 + .05) for x, q in o] + [(x * .93, .16, q * .93 + .06) for x, q in o], "ice", W * .92, GEM, top=("snow", .85)); hull([(x * .8, -.38, q * .8 + .15) for x, q in o] + [(x * .5, -.72, q * .5 + .4) for x, q in o], "earth"); done(f"plate{i}", .15, .9)
skull("star", "star", "eyec", W * 1.5, ear=1.0, crown=(), brow="frost", L=1.06, cheek=False)
sym([(.13, .455, .42), (.03, .345, .86), (.17, .33, .60), (.05, .50, .40)], "frost", W * 1.05); sym([(.20, .665, .24), (.1, .74, -.1), (.30, .635, -.12), (.05, .60, .40)], "frost")                                                    # frost on the nose and the brow
for i, (n, r, q, l, w) in enumerate(((9, .50, -.20, .85, .24), (11, .62, -.55, 1.25, .30), (11, .66, -1.0, 1.55, .36))):
    for j in range(n):
        a = T * (j + .5 * (i % 2)) / n; c, s = math.sin(a), math.cos(a)
        if s < -.80 and i == 0: continue
        k = .85 + .35 * R.rand(); b = V(c * r, s * r * .95 + .02, q); dd = unit(V(c * (1.0 - .12 * i), s * (.95 - .1 * i) + .10, -.62 - .12 * i)); lock(b, dd, l * k, w, "star", W * (1.5 - .2 * i), bend=(0, .06, -.12), flat=.7); lock(b + dd * l * k * .52 + V(0, .06, .05), dd, l * k * .50, w * .74, "frost", W * 1.05, bend=(0, .06, -.12), flat=.8)          # a mountain with snow on its peak
done("worldhead", .45, .55); jaw("star", "star", W * 1.35, L=1.06); done("worldjaw", .3, .6)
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
bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, "fenrirb_kit.blend")); print()
open(sys.argv[1], "w", encoding="utf8").write("package com.newuniverse.nusmp.vfx.client.follower.magic;\n\n/** The solid things of Fenrir's second ten attacks, modelled in Blender: docs/owner/art/follower_rework/fenrir/kit/fenrirb_make_kit.py writes this file. Drawn by {@link Props#thing} and FenrirBMoves.spirit. */\nfinal class FenrirBModels {\n    private FenrirBModels() {}\n\n" + "\n".join(lines) + "\n}\n")
