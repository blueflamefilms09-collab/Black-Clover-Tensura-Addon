"""Models the solid things of Heavenpiercer's first ten attacks in Blender: the beaked arrow, the partridge of quills, the jointed pinions, the barred plume, the eagle's foot, the eagle of wind and its razor feathers, the falconer's gauntlet with bell and buckle, the hooded falcon,
the shadow of a man and its iron arrow, the white eagle that preens. Unwraps them onto magic_kit_piercera.png, bakes the soft shade of joints and corners into the corners' colours, saves piercera_kit.blend beside this file and writes PiercerAModels.java.
The eagle of wind keeps its smooth normals in its colours (it is drawn as light, PiercerAMoves.wind).   The mesh helpers are those of treea_make_kit.py.
  <python with bpy> piercera_kit.py <PiercerAModels.java to write> <magic_kit_piercera.png>
"""
import base64, gzip, math, os, struct, sys
import bpy, bmesh, numpy as np
from mathutils import Vector
from mathutils.bvhtree import BVHTree
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE); sys.dont_write_bytecode = True
from piercera_paint import AT, BR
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
def limb(pts, half, cell, sides=6, k=40, rough=0., col=W, ends=(True, True), turn=0., kind=MATTE, under=None, flat=1., up=None):
    """a round limb through the points, its picture along it; under = the cell of the side that looks to -z"""
    P = [V(p) for p in pts]; half = half if np.ndim(half) else [half] * len(P); rings = []; x = None if up is None else V(up)
    for i, p in enumerate(P):
        d = unit(P[min(i + 1, len(P) - 1)] - P[max(i - 1, 0)]); x = (V(1, 0, 0) if abs(d[0]) < .8 else V(0, 0, 1)) if x is None else x; x = unit(x - d * (d @ x)); y = np.cross(x, d); rings.append([p + (x * math.cos(T * j / sides + turn) + y * flat * math.sin(T * j / sides + turn)) * half[i] * (1 + (R.rand() - .5) * 2 * rough) for j in range(sides)])
    run = [0]
    for a, b in zip(P, P[1:]): run.append(run[-1] + np.linalg.norm(b - a) * k)
    for i in range(len(P) - 1):
        for j in range(sides):
            a, b = j, (j + 1) % sides; f = [rings[i][a], rings[i][b], rings[i + 1][b], rings[i + 1][a]]; n = sum(f) / 4 - (P[i] + P[i + 1]) / 2; c = under if under and n[2] < -.02 else cell; X0, Y0, CW, CH = AT[c]; l = min(run[i + 1] - run[i], CH - 1); v = run[i] % CH; v = 0 if v + l > CH - .4 else v
            w = min(CW - .4, T * max(half[i], half[i + 1]) / sides * k); u = (j * 7) % max(1, CW - w - .4); w0, w1 = [min(1, half[q] / max(half[i], half[i + 1], 1e-6)) * w / 2 for q in (i, i + 1)]; m = X0 + .2 + u + w / 2; y0, y1 = Y0 + CH - .2 - v, Y0 + CH - .2 - v - l; uv = [(m - w0, y0), (m + w0, y0), (m + w1, y1), (m - w1, y1)]
            if np.cross(f[2] - f[0], f[3] - f[1]) @ n < 0: f = [f[q] for q in (1, 0, 3, 2)]; uv = [uv[q] for q in (1, 0, 3, 2)]
            quad(f, uv, V(col) * (1 + (R.rand() - .5) * .08), kind)
    for e, on in enumerate(ends):
        if on and half[-e] > .03: fan(rings[-e], (P[0] - P[1]) if e == 0 else (P[-1] - P[-2]), cell, col, kind)
    return rings
def fan(ring, n, cell, col=W, kind=MATTE):
    c = sum(ring) / len(ring); n = unit(V(n)); s = unit(ring[0] - c); t = np.cross(n, s); X, Y, a, b = AT[cell]; r = max(np.linalg.norm(p - c) for p in ring); uv = [(X + a / 2 + (p - c) @ s / r * (a / 2 - .4), Y + b / 2 - (p - c) @ t / r * (min(a, b) / 2 - .4)) for p in ring]; N = len(ring)
    for i in range(1, N - 1, 2):
        q = [0, i, i + 1, i + 2 if i + 2 < N else i + 1]; f = [ring[j] for j in q]; w = [uv[j] for j in q]
        if np.cross(f[1] - f[0], f[2] - f[0]) @ n < 0: f = [f[0], *f[:0:-1]] if len(set(q)) == 4 else [f[0], f[2], f[1], f[1]]; w = [w[0], *w[:0:-1]] if len(set(q)) == 4 else [w[0], w[2], w[1], w[1]]
        quad(f, w, col, kind)
PLAIN = ((0, .30), (.24, .95), (.74, .92), (1, .10)); LONG = ((0, .22), (.12, .80), (.45, 1), (.80, .84), (1, .08))
def feather(b, d, n, L, w, cell, th=.03, bend=0., lean=0., rows=PLAIN, right=None, tone=1., kind=MATTE):
    """a feather with a body: thick along its shaft, sharp at both vanes. b = its root, d = where it points, n = its upper side, w = its width; bend = the tip leans along n, lean = to its side"""
    b, d = V(b), unit(V(d)); n = V(n); s = unit(np.cross(d, n)); n = np.cross(s, d); X, Y, a, h = AT[cell]; right = right or rows; col = V(tone, tone, tone) if np.ndim(tone) == 0 else V(tone); P = []
    for (v, q), (_, q2) in zip(rows, right): c = b + d * L * v + n * bend * L * v * v + s * lean * L * v * v; t = th * (1.05 - .75 * v); y = Y + .3 + (h - .6) * (1 - v); P.append(((c - s * w * q / 2, (X + a / 2 - (a / 2 - .4) * q, y)), (c + n * t, (X + a / 2, y)), (c + s * w * q2 / 2, (X + a / 2 + (a / 2 - .4) * q2, y)), (c - n * t, (X + a / 2, y))))
    for p, q in zip(P, P[1:]):
        for i, m, u in ((0, 1, n), (1, 2, n), (2, 3, -n), (3, 0, -n)):
            f = [p[i], p[m], q[m], q[i]]
            if np.cross(f[2][0] - f[0][0], f[3][0] - f[1][0]) @ u < 0: f = [f[1], f[0], f[3], f[2]]
            quad([x[0] for x in f], [x[1] for x in f], col * (1 if u @ n > 0 else .86), kind)
def egg(rows, cell, axis, sides=8, k=20, col=W, caps=(True, True)):
    """a body through rows of (middle, half width, half height, the way the ring's upper side looks)"""
    out = []
    for c, a, b, up in rows: up = unit(V(up)); out.append([V(c) + V(1, 0, 0) * math.cos(T * (j + .5) / sides) * a + up * math.sin(T * (j + .5) / sides) * b for j in range(sides)])
    loft(out, cell, col, caps=caps, k=k, axis=axis, tint=.03)
def claw(b, d, l, r, bend, cell="horn", n=4, sides=5):
    """a hooked claw: it bends towards `bend`"""
    b, d, bend = V(b), unit(V(d)), V(bend); limb([b + d * l * k + bend * l * k * k for k in np.linspace(0, 1, n + 1)], [r * (1 - .94 * k ** 1.25) for k in np.linspace(0, 1, n + 1)], cell, sides, 40, ends=(False, False), kind=METAL)

# ------------------------------------------------------------------ 1. the arrow with the beak of an eagle: y = the way it flies, 3.4 blocks long, its beak at +1.75
limb([(0, y, 0) for y in (-1.62, -.6, .4, 1.1)], [.052, .056, .056, .07], "ivory", 6, 26, ends=(True, False)); limb([(0, -1.70, 0), (0, -1.58, 0)], .075, "gold", 6, kind=METAL); limb([(0, .30, 0), (0, .42, 0)], .085, "gold", 6, kind=METAL)
for a in (.52, 2.62, 4.71): r = V(math.cos(a), 0, math.sin(a)); feather(r * .05 + V(0, -.58, 0), (r[0] * .30, -1, r[2] * .30), np.cross(r, V(0, 1, 0)), 1.10, .46, "feath", .03, rows=LONG, right=[(v, q * .55) for v, q in LONG])
sym([(.13, 1.02, -.13), (.15, 1.05, .10), (.19, 1.26, -.12), (.18, 1.28, .12), (.10, 1.47, -.07), (.12, 1.44, .12), (.05, 1.0, -.17), (.06, 1.24, -.21)], "covl", k=60, axis=((0, .9, 0), (0, 1, 0), .6))                      # the head
for i in range(7): a = T * i / 7; r = V(math.cos(a), 0, math.sin(a)); feather(r * .10 + V(0, 1.10, 0), (r[0] * .42, -1, r[2] * .42), r, .46, .19, "lfeath", .02, rows=((0, .5), (.6, 1), (1, .1)))                                # its ruff
limb([(0, 1.38, .02), (0, 1.55, .03), (0, 1.70, .01), (0, 1.80, -.06), (0, 1.83, -.17)], [.125, .105, .078, .045, .008], "beak", 6, 60, ends=(False, False), kind=METAL)                                  # the beak bends over
limb([(0, 1.38, -.10), (0, 1.52, -.11), (0, 1.64, -.10)], [.08, .06, .012], "beak", 5, 60, ends=(False, False), col=W * .8)
for s in (1, -1): hull([(s * .165, 1.30, .02), (s * .165, 1.40, .02), (s * .155, 1.30, .10), (s * .145, 1.40, .10), (s * .20, 1.34, .05), (s * .19, 1.38, .06)], "eye", k=60, kind=GEM); lock((s * .13, 1.22, .13), (s * .15, 1, 0), .30, .05, "gold", kind=METAL)      # fierce brows
done("shaft", .2, .6)

# ------------------------------------------------------------------ 2. the partridge of folded quills: z = the way it flies, 0.95 long
AX = ((0, 0, -.45), (0, 0, 1), .95); egg([((0, .02, -.40), .06, .05, (0, 1, .1)), ((0, .0, -.20), .19, .17, (0, 1, 0)), ((0, -.02, .04), .235, .215, (0, 1, 0)), ((0, .02, .24), .175, .175, (0, 1, .2)), ((0, .10, .34), .10, .11, (0, 1, .5))], "covq", AX, 8, 40)
lump((0, .19, .40), (.125, .12, .135), "covq", n=14, rough=.03, k=50); hull([(.05, .17, .50), (-.05, .17, .50), (.04, .22, .50), (-.04, .22, .50), (0, .15, .62), (0, .19, .60)], "beak", k=60, kind=METAL); hull([(-.09, .06, .43), (.09, .06, .43), (.10, .12, .48), (-.10, .12, .48), (0, .0, .36), (0, .14, .52)], "red", k=50)
for s in (1, -1):
    hull([(s * .105, .20, .42), (s * .105, .26, .42), (s * .10, .20, .48), (s * .095, .26, .48), (s * .13, .23, .45)], "eye", k=80, kind=GEM)
    for y, z, l in ((.10, .16, .52), (.02, .10, .50), (-.07, .14, .44)): feather((s * .17, y, z), (s * .22, .02, -1), (s, .5, .1), l, .17, "quill", .03, bend=-.12, rows=((0, .5), (.6, 1), (1, .1)))      # the folded quills lie along its flanks
    feather((s * .03, .29, .38), (s * .25, .75, -.7), (0, .6, .8), .24, .08, "quill", .012, rows=((0, .5), (.6, 1), (1, .1)))
for a in (-.62, -.3, 0, .3, .62): feather((a * .08, .05 - abs(a) * .04, -.34), (a, .16 - .1 * abs(a), -1), (0, 1, 0), .40, .16, "quill", .02, rows=((0, .5), (.6, 1), (1, .2)))
done("bird", .15, .6)
for s, name in ((1, "birdwingl"), (-1, "birdwingr")):                                       # short round whirring wings, the shoulder in the origin
    limb([(0, 0, 0), (s * .16, .03, .06), (s * .32, .03, .04)], [.06, .055, .03], "covq", 5, 50, ends=(False, True))
    for i in range(6): a = -.25 + 1.55 * i / 5; feather((s * (.05 + .27 * i / 5), .015 * (i % 2), .03), (s * math.sin(a), 0, -math.cos(a)), (0, 1, 0), .38 + .10 * math.sin(i * .62), .19, "quill", .02, bend=-.10, rows=((0, .5), (.6, 1), (1, .2)))
    for i in range(3): a = .1 + .5 * i; feather((s * (.08 + .10 * i), .035, .06), (s * math.sin(a), 0, -math.cos(a)), (0, 1, 0), .20, .15, "covq", .02, rows=((0, .5), (.6, 1), (1, .3)))
    done(name, .1, .7)

# ------------------------------------------------------------------ 3. the great pinions of the updraft, sky blue: arm and hand, each side. x = outwards, z = front, y = the upper side
def wingarm(s, cell, cov, L, n=6, rows=PLAIN, bend=-.14, w=.44, arm=1.35, r=.17):
    limb([(0, 0, 0), (s * arm * .35, .07, .05), (s * arm * .75, .06, .10), (s * arm, 0, .12)], [r * .95, r, r * .9, r * .8], cov, 7, 34, ends=(True, True))
    for i in range(n): f = (i + .3) / n; feather((s * arm * f, -.03 - .015 * (i % 2), -.02 + .08 * f), (s * (-.06 + .30 * f), -.03, -1), (0, 1, 0), L * (.86 + .14 * f), w, cell, .035, bend=bend, rows=rows)
    for i in range(n - 1): f = (i + .8) / n; feather((s * arm * f, .07, .02 + .08 * f), (s * (.0 + .28 * f), .08, -1), (0, 1, 0), L * .50, w * .92, cov, .035, bend=bend, rows=((0, .6), (.6, 1), (1, .25)))
def winghand(s, cell, cov, L, n=7, rows=LONG, bend=-.16, w=.40, reach=.85, r=.15, last=1.52):
    limb([(0, 0, 0), (s * reach * .5, .03, .03), (s * reach, 0, -.03)], [r, r * .85, r * .35], cov, 7, 34, ends=(True, False))
    for i in range(n): f = i / (n - 1); a = .30 + (last - .30) * f; feather((s * reach * (.05 + .85 * f), -.03 + .02 * (i % 2), .02), (s * math.sin(a), 0, -math.cos(a)), (0, 1, 0), L * (.80 + .20 * math.sin(.5 + 2.0 * f)), w, cell, .035, bend=bend, rows=rows)
    for i in range(n - 2): f = i / (n - 3); a = .32 + 1.0 * f; feather((s * reach * (.05 + .80 * f), .06, .04), (s * math.sin(a), .05, -math.cos(a)), (0, 1, 0), L * .46, w * .95, cov, .035, bend=bend, rows=((0, .6), (.6, 1), (1, .25)))
    lock((s * .05, .05, .12), (s * .8, .1, .5), .30, .07, cov)
for s, q in ((1, "l"), (-1, "r")): wingarm(s, "sfeath", "covs", 1.35); done("pinion" + q, .3, .55); winghand(s, "sfeath", "covs", 1.75); done("hand" + q, .3, .55)
for s in (1, -1):                                                                           # a leaf, folded along its rib
    X, Y, a, b = AT["leaf"]; f = [(0, 0, 0), (s * .11, .0, .035), (s * .11, .30, .035), (0, .30, 0)]; quad([V(x) for x in f] if s < 0 else [V(x) for x in f], [(X + 12, Y + b - .4), (X + 12 + s * 11.4, Y + b - .4), (X + 12 + s * 11.4, Y + .4), (X + 12, Y + .4)], W * (1.05 if s > 0 else .9), LEAF)
done("leaf", .1, 1)
lump((0, 0, 0), (.13, .09, .13), "dirt", n=10, rough=.22, k=50, top=("sod", .3)); done("clod", .2, .6)

# ------------------------------------------------------------------ 4. the barred plume, 3.4 blocks high, its quill in the ground: two that differ in where the vane is split
def plume(name, L, w, rows, right, lean):
    n = V(0, 0, 1); feather((0, 0, 0), (0, 1, 0), n, L, w, "feath", .085, bend=-.10, lean=lean, rows=rows, right=right); at = lambda v: V(0, L * v, 0) - n * -.10 * L * v * v * -1 + V(1, 0, 0) * -lean * L * v * v * -1
    s = unit(np.cross(V(0, 1, 0), n)); way = [V(0, L * v, 0) + n * -.10 * L * v * v + s * lean * L * v * v for v in (-.07, .10, .30, .55, .78, .94)]; limb(way, [.045, .095, .088, .068, .046, .016], "ivory", 6, 30, ends=(False, False))
    for s_, y, l in ((1, .30, .46), (-1, .36, .50), (1, .52, .42), (-1, .60, .40)): lock((s_ * .05, y, 0), (s_ * 1, .55, .25 * s_), l, .10, "down", bend=(0, -.5, 0), flat=.5)              # the down at its foot
    done(name, .3, .6)
plume("plume", 3.4, 1.50, [(.10, .16), (.17, .86), (.40, 1), (.435, .62), (.50, .98), (.76, .90), (.90, .60), (1, .06)], [(.10, .16), (.17, .62), (.40, .76), (.435, .78), (.50, .78), (.76, .74), (.90, .50), (1, .06)], .05)
plume("plume2", 3.4, 1.50, [(.10, .16), (.18, .66), (.36, .80), (.58, .80), (.62, .82), (.69, .80), (.88, .56), (1, .06)], [(.10, .16), (.18, .90), (.36, 1), (.58, .96), (.62, .58), (.69, .92), (.88, .62), (1, .06)], -.04)

# ------------------------------------------------------------------ 5. the eagle's foot: the leg with its trousers (ankle in the origin, y up), the ball of the foot, two links of a toe (along y, their soles look to -z), the claw
def digit(l, r0, r1, name): limb([(0, -.02, 0), (0, l * .22, .03), (0, l * .50, .02), (0, l * .80, .03), (0, l, 0)], [r0 * .92, r0 * 1.06, (r0 + r1) * .46, r1 * 1.05, r1 * .86], "scute", 8, 40, turn=.39, under="slate", ends=(True, True), up=(1, 0, 0)); [lump((0, l * v, -r0 * .72), (r0 * .62, l * .17, r0 * .42), "slate", W * 1.12, n=10, k=30) for v in (.25, .75)]; done(name, .3, .55)
limb([(0, -.10, 0), (0, .35, 0), (0, .9, .02), (0, 1.5, 0), (0, 2.3, -.05)], [.30, .25, .24, .30, .42], "scute", 8, 34, turn=.39, under="slate", ends=(False, True), up=(1, 0, 0)); lump((0, 2.2, -.06), (.52, .95, .56), "covb", n=16, rough=.06, k=26)
for j, (y, r, l, n) in enumerate(((1.75, .34, 1.02, 8), (2.35, .44, 1.0, 9), (2.95, .40, 1.0, 8))):
    for i in range(n): a = T * (i + .5 * (j % 2)) / n; d = V(math.cos(a), 0, math.sin(a)); feather(d * r + V(0, y, -.05), d * .32 - V(0, 1, 0), d, l, .46, "feath" if j == 0 else "covb", .05, bend=-.10, rows=((0, .5), (.5, 1), (1, .15)))
done("leg", .4, .5)
lump((0, 0, 0), (.42, .30, .42), "scute", n=18, rough=.06, k=30); lump((0, -.17, 0), (.38, .20, .38), "slate", W * 1.1, n=14, k=30); done("ball", .3, .55)
digit(.92, .235, .20, "toe"); digit(.74, .20, .165, "toe2")
limb([(0, -.02, 0), (0, .10, .01), (0, .20, 0)], [.17, .185, .15], "scute", 7, 40, under="slate", up=(1, 0, 0)); claw((0, .16, 0), (0, 1, .42), 1.02, .145, (0, -.10, -.92), n=6, sides=6); done("claw", .3, .6)

# ------------------------------------------------------------------ 6. the razor feather of the gale, and the eagle of wind (drawn as light: its colours are its normals)
feather((0, -.55, 0), (0, 1, 0), (0, 0, 1), 1.15, .34, "gfeath", .035, bend=.12, lean=.10, rows=LONG, right=[(v, q * .62) for v, q in LONG]); limb([(0, -.72, 0), (0, -.5, 0)], [.012, .024], "ivory", 4, 30, ends=(False, False)); done("razor", .1, .8)
def soft(rings, cell, closed=True, uk=1., v0=0., v1=1.):
    """rings of light: smooth normals kept as colours, the brush runs down them"""
    G = np.array(rings); n, m = G.shape[:2]; X, Y, a, b = BR[cell]; mid = G.mean(1)
    N = np.zeros_like(G)
    for i in range(n):
        for j in range(m): u = G[i, (j + 1) % m] - G[i, j - 1] if closed else G[i, min(j + 1, m - 1)] - G[i, max(j - 1, 0)]; w = G[min(i + 1, n - 1), j] - G[max(i - 1, 0), j]; q = np.cross(u, w); q = q if np.linalg.norm(q) > 1e-6 else G[i, j] - mid[i]; q = unit(q); N[i, j] = q if q @ (G[i, j] - mid[i]) > 0 or not closed else -q
    for i in range(n - 1):
        for j in range(m if closed else m - 1):
            k = (j + 1) % m; U = lambda q: X + .5 + (a - 1) * ((q / m * uk) % 1.0001 if uk <= 1 else (1 - abs((q / m * uk) % 2 - 1))); W_ = lambda q: Y + .5 + (b - 1) * (v0 + (v1 - v0) * q / (n - 1)); p = [G[i, j], G[i, k], G[i + 1, k], G[i + 1, j]]; c = [N[i, j], N[i, k], N[i + 1, k], N[i + 1, j]]; uv = [(U(j), W_(i)), (U(j + 1), W_(i)), (U(j + 1), W_(i + 1)), (U(j), W_(i + 1))]
            if np.cross(p[2] - p[0], p[3] - p[1]) @ sum(c) < 0: p, c, uv = p[::-1], c[::-1], uv[::-1]
            quad(p, uv, [x * .5 + .5 for x in c], MATTE)
def oval(c, a, b, up, front=0., m=10): c, up = V(c), unit(V(up)); return [c + V(1, 0, 0) * math.sin(T * j / m) * a + up * math.cos(T * j / m) * b * (1 - front * (math.cos(T * j / m) < 0)) for j in range(m)]
soft([oval(*r) for r in (((0, 1.76, .06), .06, .05, (0, .3, -1)), ((0, 1.74, .22), .44, .34, (0, .9, -.5)), ((0, 1.54, .36), .66, .56, (0, .8, -.5)), ((0, 1.20, .28), .70, .66, (0, .55, -.8)), ((0, .74, .02), .66, .62, (0, .3, -1)), ((0, .20, -.22), .92, .76, (0, .3, -1)), ((0, -.40, -.42), 1.45, .92, (0, .35, -1)), ((0, -1.00, -.60), 1.95, 1.0, (0, .3, -1)), ((0, -1.7, -.75), 2.2, .95, (0, .2, -1)))], "plume", uk=2, v0=0, v1=1); part = 1
def vane(b, d, o, l, w, bow=-.18):
    d, o = unit(V(d)), unit(V(o)); s = unit(np.cross(d, o)); rows = []
    for v, q in ((0, .5), (.45, 1), (.8, .7), (1, .05)): c = V(b) + d * l * v + o * bow * l * v * v; rows.append([c - s * w * q / 2, c + o * .07, c + s * w * q / 2])
    soft(rows, "gleam", False, 1.5, .25, .95)
for a in (-.95, -.45, 0, .45, .95): vane((a * .40, 1.70 - .12 * abs(a), -.05), (a * .55, .34, -1), (0, 1, .3), .78, .34, .10)           # the crest at the back of its head
for j, (y, z, r, l, n) in enumerate(((.95, .10, .62, .70, 7), (.42, -.10, .72, .92, 8), (-.15, -.32, 1.12, 1.10, 8))):                 # the ruff: three rows of long feathers that stand off
    for i in range(n): a = T * (i + .5 * (j % 2)) / n; o = V(math.sin(a), 0, math.cos(a) * .72); vane(o * r + V(0, y, z), unit(o * .62 - V(0, 1, 0)), o, l, l * .46)
done("windeagle", .1, 1)
soft([oval(*r, 0, 8) for r in (((0, 1.44, .74), .36, .38, (0, 1, .1)), ((0, 1.45, 1.06), .31, .34, (0, 1, .15)), ((0, 1.40, 1.36), .22, .28, (0, 1, .5)), ((0, 1.22, 1.58), .13, .18, (0, .6, 1)), ((0, .90, 1.64), .02, .02, (0, 0, 1)))], "breeze"); done("windbeak", .1, 1)
soft([oval(*r, 0, 6) for r in (((0, 1.18, .72), .27, .13, (0, 1, 0)), ((0, 1.15, 1.02), .19, .10, (0, 1, 0)), ((0, 1.12, 1.32), .03, .02, (0, 1, 0)))], "breeze"); done("windjaw", .1, 1)

# ------------------------------------------------------------------ 7. the falconer's gauntlet: y = from the cuff to the knuckles, the palm looks to -z; a link and a tip of a finger; bell; buckle
C = [(y, r) for y, r in ((-1.55, .66), (-1.42, .64), (-.95, .47), (-.45, .36), (-.12, .31))]; limb([(0, y, 0) for y, r in C], [r for y, r in C], "leather", 10, 32, ends=(False, False), up=(1, 0, 0))
q = [V(math.cos(T * j / 10) * .59, -1.625, math.sin(T * j / 10) * .59) for j in range(10)]; fan(q, (0, -1, 0), "shadow", W * .55)
for y, r in ((-1.56, .70), (-1.02, .51), (-.42, .375)): limb([(0, y - .05, 0), (0, y + .05, 0)], r, "brass", 10, 30, kind=METAL, ends=(True, True), up=(1, 0, 0))
for i in range(5): a = T * (i + .25) / 5; d = V(math.cos(a), 0, math.sin(a)); lump(d * .57 + V(0, -1.24, 0), (.07, .07, .07), "gold", n=8, rough=0, k=40, kind=METAL)
sym([(.30, -.15, .12), (.30, -.15, -.12), (.36, .22, .15), (.36, .22, -.13), (.33, .50, .12), (.33, .50, -.10), (.12, .56, .15)], "red", k=34); sym([(.20, -.05, .15), (.24, .30, .19), (.05, .46, .19)], "brass", k=30, kind=METAL)                                         # brass on the back of the hand
hull([(-.05, -1.45, -.60), (.05, -1.45, -.60), (-.05, -1.45, -.66), (.05, -1.45, -.66), (0, -1.95, -.80)], "red", k=40); lump((0, -1.98, -.80), (.08, .09, .08), "gold", n=8, k=40, kind=METAL)            # the tassel
done("glove", .35, .5)
def finger(l, r0, r1, name, tip): lump((0, 0, 0), (r0 * 1.16, r0 * 1.1, r0 * 1.16), "red", W * .9, n=10, rough=.03, k=40); limb([(0, 0, 0), (0, l * .55, .01), (0, l, 0)], [r0, r0 * .95, r1], "red", 6, 34, ends=(False, True)); tip and limb([(0, l * .20, 0), (0, l * .38, 0)], r0 * 1.12, "brass", 6, 30, kind=METAL); done(name, .2, .6)
finger(.36, .125, .115, "finger", True); finger(.30, .118, .075, "fingertip", False)
egg([((0, .13, 0), .03, .03, (0, 0, 1)), ((0, .10, 0), .12, .12, (0, 0, 1)), ((0, .0, 0), .165, .165, (0, 0, 1)), ((0, -.10, 0), .12, .12, (0, 0, 1)), ((0, -.15, 0), .03, .03, (0, 0, 1))], "gold", None, 8, 40); hull([(-.12, -.03, .17), (.12, -.03, .17), (-.12, .0, .17), (.12, .0, .17), (0, -.015, .10)], "shadow"); limb([(math.cos(T * i / 6) * .06, .19 + math.sin(T * i / 6) * .06, 0) for i in range(7)], .02, "brass", 4, 30, ends=(False, False), kind=METAL)
done("bell", .1, .7)
def bar(a, b, r, cell="brass"): limb([a, b], r, cell, 4, 40, turn=.785, kind=METAL)
for a, b in (((-.24, -.22, 0), (.24, -.22, 0)), ((-.24, .22, 0), (.24, .22, 0)), ((-.22, -.24, 0), (-.22, .24, 0)), ((.22, -.24, 0), (.22, .24, 0))): bar(a, b, .062, "gold")
bar((0, -.22, .05), (0, .25, .06), .04); done("buckle", .1, .7)

# ------------------------------------------------------------------ 8. the hooded falcon of light: z = the way it flies; narrow pointed wings, a long tail, a red hood with its plume, claws thrown forward
AX = ((0, 0, -.65), (0, 0, 1), 1.3); egg([((0, .03, -.60), .07, .05, (0, 1, 0)), ((0, .02, -.30), .17, .14, (0, 1, 0)), ((0, 0, .05), .25, .22, (0, 1, 0)), ((0, .02, .34), .21, .20, (0, 1, .1)), ((0, .07, .54), .13, .13, (0, 1, .2))], "covl", AX, 8, 36)
lump((0, .12, .68), (.155, .15, .175), "hood", n=11, rough=.02, k=60); limb([(0, .12, .60), (0, .125, .66)], .165, "gold", 8, 30, kind=METAL, ends=(False, False)); limb([(0, .13, .80), (0, .13, .92), (0, .07, 1.0), (0, .0, 1.0)], [.075, .06, .035, .006], "horn", 5, 50, ends=(False, False), kind=METAL)
for a in (-.35, 0, .35): feather((0, .25, .64), (a, 1, -.55), (0, .5, 1), .30, .09, "red", .02, bend=-.3, rows=((0, .4), (.6, 1), (1, .1)))                       # the plume of the hood
for a in (-.26, 0, .26): feather((a * .2, .03 - abs(a) * .05, -.50), (a, .03, -1), (0, 1, 0), .92 - abs(a) * .5, .24, "lfeath", .025, rows=((0, .6), (.7, 1), (1, .4)))
for s in (1, -1):
    limb([(s * .10, -.14, .10), (s * .12, -.34, .44)], [.07, .045], "gold", 4, 40, kind=METAL)
    for a in (-.45, .45): claw((s * .12 + a * .05, -.33, .44), (a * .6, .1, 1), .24, .036, (0, -1.0, 0), n=2, sides=3)
done("falcon", .2, .6)
FINE_ = ((0, .35), (.55, 1), (1, .05)); BLUNT = ((0, .4), (.7, 1), (1, .2))
for s, q in ((1, "l"), (-1, "r")):
    limb([(0, 0, 0), (s * .32, .05, .16), (s * .82, 0, -.02)], [.10, .085, .02], "covl", 5, 40, ends=(False, False))
    for i in range(3): f = i / 2; feather((s * (.07 + .38 * f), -.01, .06 + .08 * f), (s * (.05 + .22 * f), 0, -1), (0, 1, 0), .58, .30, "lfeath", .025, bend=-.08, rows=BLUNT)
    for i in range(5): f = i / 4; a = .42 + .78 * f; feather((s * (.52 + .26 * f), -.01 + .012 * (i % 2), .12 - .10 * f), (s * math.sin(a), 0, -math.cos(a)), (0, 1, 0), .66 + .62 * f, .24, "lfeath", .02, bend=-.08, lean=0, rows=FINE_)
    for i in range(3): f = i / 2; a = .1 + .8 * f; feather((s * (.12 + .50 * f), .05, .12), (s * math.sin(a), 0, -math.cos(a)), (0, 1, 0), .32, .30, "covl", .03, rows=((0, .7), (1, .6)))
    done("falconwing" + q, .2, .65)

# ------------------------------------------------------------------ 9. the shadow of a man, spread out: x to its side, y from the feet to the head, z = how far it stands off the ground (it is bent in the game); the iron arrow, its point at 0
def shade(way, half, thick=.09, last=True):
    P = [V(*p, 0) for p in way]; G = []
    for i, p in enumerate(P): d = unit(P[min(i + 1, len(P) - 1)] - P[max(i - 1, 0)]); s = V(d[1], -d[0], 0); h = half[i]; G.append([p - s * h, p - s * h * .82 + V(0, 0, thick), p + s * h * .82 + V(0, 0, thick), p + s * h])
    X, Y, a, b = AT["shadow"]; u0, v0 = R.rand() * 14, R.rand() * 10
    for i in range(len(G) - 1):
        for j, n in ((0, None), (1, V(0, 0, 1)), (2, None)): f = [G[i][j], G[i][j + 1], G[i + 1][j + 1], G[i + 1][j]]; f = f if np.cross(f[2] - f[0], f[3] - f[1])[2] > 0 else f[::-1]; quad(f, [(X + 3 + u0 + min(28, (p[0] + 1) * 13), Y + 45 - v0 - min(32, p[1] * 14)) for p in f], W * (1.25 if j == 1 else .8))
shade([(0, y) for y in (.74, .98, 1.26, 1.46)], [.19, .19, .27, .30], .11); shade([(0, y) for y in (1.44, 1.56, 1.66, 1.86, 2.08, 2.24)], [.11, .13, .29, .36, .32, .16], .13)
for s in (1, -1): shade([(s * .22, 1.36), (s * .54, 1.40), (s * .86, 1.44), (s * 1.00, 1.46), (s * 1.15, 1.48)], [.125, .10, .075, .14, .05], .09); shade([(s * .11, .82), (s * .22, .48), (s * .34, .16), (s * .40, .04), (s * .54, -.06)], [.135, .115, .085, .11, .06], .09)
done("shade", .1, 1)
limb([(0, .4, 0), (0, 2.35, 0)], [.06, .055], "iron", 5, 40, kind=METAL); limb([(0, 2.35, 0), (0, 2.47, 0)], [.085, .07], "iron", 5, 40, kind=METAL)
for a in (0, T / 3, 2 * T / 3): r = V(math.cos(a + .4), 0, math.sin(a + .4)); feather(r * .05 + V(0, 1.42, 0), (r[0] * .26, 1, r[2] * .26), np.cross(r, V(0, 1, 0)), .92, .56, "wfletch", .03, tone=1.35, rows=((0, .3), (.4, 1), (1, .85)), right=((0, .1), (.4, .2), (1, .1)))
for a in (.4, .4 + T / 2): r = V(math.cos(a), 0, math.sin(a)); t = np.cross(r, V(0, 1, 0)); hull([r * .04 + V(0, .62, 0) + t * .03, r * .04 + V(0, .62, 0) - t * .03, r * .24 + V(0, .62, 0), r * .20 + V(0, .50, 0), V(0, .0, 0), r * .05 + V(0, .30, 0) + t * .03, r * .05 + V(0, .30, 0) - t * .03], "iron", W * 1.2, METAL, k=40)
for y in (1.30,): limb([(0, y - .06, 0), (0, y + .06, 0)], .09, "brass", 5, 40, kind=METAL)
done("nail", .1, .95)

# ------------------------------------------------------------------ 10. the great white eagle at rest: feet on the ground, looking along z, 2.7 high to the neck; its head; the wing it lays over them in two joints; a flake of its down
AX = ((0, .1, 0), (0, 1, 0), 2.5); egg([((0, .30, -.30), .30, .26, (0, .3, -1)), ((0, .62, -.16), .62, .56, (0, .25, -1)), ((0, 1.08, -.02), .78, .70, (0, .15, -1)), ((0, 1.56, .06), .74, .66, (0, 0, -1)), ((0, 1.96, .08), .56, .52, (0, -.1, -1)), ((0, 2.28, .10), .38, .38, (0, -.1, -1)), ((0, 2.50, .14), .30, .30, (0, 0, -1))], "covw", AX, 10, 24)
for j, (y, z, r, l, n) in enumerate(((1.30, .10, .70, .52, 7), (1.72, .10, .60, .52, 6), (2.12, .12, .40, .50, 6))):                     # loose feathers over the breast
    for i in range(n): a = -1.35 + 2.7 * i / (n - 1); d = V(math.sin(a), 0, math.cos(a) * .92); feather(d * r + V(0, y, z), d * .42 - V(0, 1, 0), d, l, .36, "covw", .045, bend=-.16, rows=((0, .6), (.6, 1), (1, .2)), tone=1.04)
for a in (-.42, -.21, 0, .21, .42): feather((a * .5, .55, -.55), (a, -.22, -1), (0, 1, -.3), 1.35 - abs(a) * .5, .42, "wfeath", .04, rows=PLAIN)               # the tail
for s in (1, -1):
    lump((s * .30, .42, .34), (.20, .36, .20), "covw", W * .94, n=12, k=24)
    for a in (-.6, 0, .6): limb([(s * .30, .12, .44), (s * .30 + a * .20, .10, .66), (s * .30 + a * .34, .06, .84)], [.085, .075, .06], "beak", 5, 30); claw((s * .30 + a * .34, .07, .84), (a * .6, .15, 1), .20, .05, (0, -.9, 0), n=2, sides=4)
s = -1                                                                                     # the wing it keeps folded: three rows over each other along its right side
lump((s * .66, 1.72, .10), (.22, .44, .40), "covw", n=14, rough=.05, k=24)
for i in range(6): f = i / 5; feather((s * (.76 - .05 * f), 1.55 - .16 * f, .28 - .70 * f), (s * -.10, -1, -.55 - .10 * f), (s, .1, 0), 1.45 + .20 * f, .40, "wfeath", .04, bend=-.06, rows=PLAIN)
for i in range(5): f = i / 4; feather((s * .80, 1.80 - .10 * f, .30 - .62 * f), (s * -.02, -1, -.40), (s, .1, 0), .82, .38, "covw", .045, rows=((0, .6), (.6, 1), (1, .25)), tone=1.05)
done("eagle", .4, .72)
sym([(.10, .02, -.18), (.24, .0, .02), (.12, .0, .26), (.27, .28, -.06), (.27, .30, .14), (.20, .48, -.08), (.18, .50, .14), (.10, .30, .40), (.13, .44, .32), (.06, .56, .02), (.12, .30, -.26)], "covw", k=40, axis=((0, -.1, 0), (0, 1, 0), .8))                   # its head: low skull, flat brow
limb([(0, .31, .32), (0, .32, .47), (0, .27, .60), (0, .16, .665), (0, .05, .645)], [.125, .112, .085, .048, .008], "beak", 7, 40, ends=(False, False), kind=METAL); limb([(0, .21, .34), (0, .19, .45), (0, .18, .52)], [.10, .07, .02], "beak", 5, 40, ends=(False, False), col=W * .85)
for s in (1, -1): hull([(s * .22, .30, .16), (s * .22, .40, .16), (s * .18, .30, .27), (s * .17, .40, .27), (s * .27, .35, .20)], "eye", k=80, kind=GEM); hull([(s * .10, .46, .34), (s * .22, .45, .28), (s * .28, .43, .08), (s * .12, .53, .22), (s * .20, .52, .02), (s * .27, .40, .26)], "covw", W * .82, k=40)
for i in range(6): a = T * (i + .5) / 6; d = V(math.sin(a), 0, math.cos(a)); feather(d * .20 + V(0, .14, 0), d * .5 - V(0, 1, 0), d, .46, .30, "covw", .04, bend=-.2, rows=((0, .6), (.6, 1), (1, .2)))
done("eaglehead", .3, .75)
wingarm(1, "wfeath", "covw", 1.75, 6, w=.50, arm=1.50, r=.21, bend=-.22); done("roof", .3, .75); winghand(1, "wfeath", "covw", 2.05, 8, w=.44, reach=.95, r=.18, bend=-.22, last=1.35); done("roofhand", .3, .75)
feather((0, -.30, 0), (0, 1, 0), (0, 0, 1), .66, .40, "wfeath", .03, bend=.42, lean=.12, rows=((0, .25), (.35, 1), (.75, .85), (1, .15)), tone=1.1)
for a in (0, 2.1, 4.2): lock((0, -.24, 0), (math.cos(a), .25, math.sin(a)), .24, .09, "down", bend=(0, .5, 0), flat=.5)
done("flake", .1, .9)
feather((0, -.3, 0), (0, 1, 0), (0, 0, 1), .62, .20, "quill", .02, bend=.16, rows=((0, .3), (.55, 1), (1, .15))); done("barb", .1, .8)
feather((0, -.45, 0), (0, 1, 0), (0, 0, 1), .95, .27, "lfeath", .025, bend=.20, lean=.10, rows=((0, .2), (.3, .95), (.75, .85), (1, .06))); done("lightf", .1, .9)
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
bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, "piercera_kit.blend")); print()
open(sys.argv[1], "w", encoding="utf8").write("package com.newuniverse.nusmp.vfx.client.follower.magic;\n\n/** The solid things of Heavenpiercer's first ten attacks, modelled in Blender: docs/owner/art/follower_rework/heavenpiercer/kit/piercera_kit.py writes this file. Drawn by {@link Props#thing} and PiercerAMoves. */\nfinal class PiercerAModels {\n    private PiercerAModels() {}\n\n" + "\n".join(lines) + "\n}\n")
