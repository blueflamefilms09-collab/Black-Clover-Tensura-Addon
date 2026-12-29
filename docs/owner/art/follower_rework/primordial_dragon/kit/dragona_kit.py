"""Models the solid things of the Primordial Dragon's first set of attacks in Blender: the wave of treasure with goblet, crown, coin and gem; two jointed wings; the ember dragon in segments; the shed hide in panels; the armoured tail with its scythe;
two clawed hands with jointed fingers; the spitting jaws and coal; the bear trap of dragon jaws; the ancient head with its beard of horns; the nest and the sleeping little dragon. Unwraps them onto magic_kit_dragona.png, bakes the soft shade of
joints and corners into the corners' colours, saves dragona_kit.blend beside this file and writes DragonAModels.java (drawn by Props.thing).
  <python with bpy> dragona_kit.py <DragonAModels.java to write> <magic_kit_dragona.png>
Blocks, y up, the front looks along +z, +x is the caster's left."""
import base64, gzip, math, os, struct, sys
import bpy, bmesh, numpy as np
from mathutils import Vector
from mathutils.bvhtree import BVHTree
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE); sys.dont_write_bytecode = True
from dragona_paint import AT
V = lambda *a: np.array(a[0] if len(a) == 1 else a, float); unit = lambda v: v / max(1e-9, np.linalg.norm(v)); R = np.random.RandomState(7); T = math.tau; mix = lambda a, b, k: a + (b - a) * k; W = V(1, 1, 1)
MATTE, METAL, GEM, GLOW, LEAF = range(5)
Q, MODELS = [], {}; O, B = V(0, 0, 0), np.eye(3)
def rot(axis, deg): c, s = math.cos(math.radians(deg)), math.sin(math.radians(deg)); return {"x": np.array([[1, 0, 0], [0, c, s], [0, -s, c]]), "y": np.array([[c, 0, -s], [0, 1, 0], [s, 0, c]]), "z": np.array([[c, s, 0], [-s, c, 0], [0, 0, 1]])}[axis]
class at:
    """what is built inside is turned, sized and moved to a place"""
    def __init__(self, x=0, y=0, z=0, m=None, s=1.): self.o, self.m = V(x, y, z), (np.eye(3) if m is None else m) * s
    def __enter__(self): global O, B; self.old = O, B; O, B = O + self.o @ B, self.m @ B
    def __exit__(self, *a): global O, B; O, B = self.old
def quad(p, uv, col=W, kind=MATTE): Q.append(([V(x) @ B + O for x in p], [tuple(map(float, x)) for x in uv], [V(col)] * 4 if np.ndim(col[0]) == 0 else [V(x) for x in col], 0, kind))
def pic(p, n, col=W, kind=MATTE, u0=0, v0=0, u1=1, v1=1): x, y, w, h = AT[n]; X = lambda u: x + .25 + (w - .5) * u; Y = lambda v: y + .25 + (h - .5) * v; quad(p, [(X(u0), Y(v1)), (X(u1), Y(v1)), (X(u1), Y(v0)), (X(u0), Y(v0))], col, kind)
def fit(n, st, off):
    x, y, a, b = AT[n]; st = np.array(st, float); lo, hi = st.min(0), st.max(0); size = np.maximum(hi - lo, 1e-6); room = V(a - .4, b - .4); k = np.minimum(1, room / size); st = (st - lo) * k; free = room - size * k; o = V(off[0] % 1, off[1] % 1) * free
    return [(x + .2 + s + o[0], y + b - .2 - t - o[1]) for s, t in st]
def flat(p, n, cell, k=16.): a = np.argmax(np.abs(n)); f = [(lambda p: (p[2] * -np.sign(n[0]), p[1])), (lambda p: (p[0], -p[2] * np.sign(n[1]))), (lambda p: (p[0] * np.sign(n[2]), p[1]))][a]; return fit(cell, [V(f(x)) * k for x in p], (R.rand(), R.rand()))
def nrm(p): return unit(np.cross(p[2] - p[0], p[3] - p[1]))
def face(p, cell, col=W, kind=MATTE, k=16., tint=.05): p = [V(x) for x in p]; quad(p, flat(p, nrm(p), cell, k), V(col) * (1 + (R.rand() - .5) * 2 * tint), kind)
def out(p, c, cell, col=W, kind=MATTE, k=16., tint=.05): p = [V(x) for x in p]; n = nrm(p); face(p if n @ (sum(p) / 4 - V(c)) > 0 else p[::-1], cell, col, kind, k, tint)
def hull(pts, cell, col=W, kind=MATTE, k=16., tint=.06, away=None):
    bm = bmesh.new(); [bm.verts.new(tuple(p)) for p in pts]; r = bmesh.ops.convex_hull(bm, input=bm.verts[:]); bmesh.ops.delete(bm, geom=list({g for g in r["geom_interior"] + r["geom_unused"] if isinstance(g, bmesh.types.BMVert)}), context="VERTS")
    bmesh.ops.dissolve_limit(bm, angle_limit=.09, verts=bm.verts[:], edges=bm.edges[:]); bmesh.ops.recalc_face_normals(bm, faces=bm.faces[:]); bmesh.ops.triangulate(bm, faces=bm.faces[:]); bmesh.ops.join_triangles(bm, faces=bm.faces[:], angle_face_threshold=.4, angle_shape_threshold=1.5, cmp_seam=False, cmp_sharp=False, cmp_uvs=False, cmp_vcols=False, cmp_materials=False)
    for f in bm.faces:
        p = [V(*v.co) for v in f.verts]; n = unit(V(*f.normal))
        if away is not None and n @ V(away) > .8: continue
        uv = flat(p, n, cell, k)
        if len(p) == 3: p, uv = [*p, p[2]], [*uv, uv[2]]
        quad(p, uv, V(col) * (1 + (R.rand() - .5) * 2 * tint), kind)
    bm.free()
def both(f): f(1), f(-1)
def spike(base, tip, r, cell="horn", col=W, sides=4, kind=METAL, turn=.5):
    base, tip = V(base), V(tip); d = unit(tip - base); x = unit(np.cross(d, V(0, 1, 0) if abs(d[1]) < .9 else V(1, 0, 0))); y = np.cross(d, x); P = [base + (x * math.cos(T * (j + turn) / sides) + y * math.sin(T * (j + turn) / sides)) * r for j in range(sides)]; X, Y, w, h = AT[cell]; g = min(w / 2, 16) - .6
    for j in range(sides): o = X + .3 + (0 if j % 2 else w / 2); quad([P[j], P[(j + 1) % sides], tip, tip], [(o, Y + h - .5), (o + g, Y + h - .5), (o + g / 2, Y + .5), (o + g / 2, Y + .5)], V(col) * (1.06, .92, .84, 1.)[j % 4], kind)
def tube(rows, cell="horn", sides=5, col=W, kind=METAL, along=(0., 1.), squash=1., end=True, belly=None, k=None, ref=(1, 0, 0), start=False):
    """a bent body through rows of (place, radius); the picture runs along it from its root (bottom of the cell) to its tip, or lies on it in even pixels (k); belly = the picture of its under side"""
    P = [V(r[0]) for r in rows]; n = len(P); rings = []; L = [0.]
    for i in range(1, n): L.append(L[-1] + np.linalg.norm(P[i] - P[i - 1]))
    for i, (c, r) in enumerate(rows): d = unit(P[min(i + 1, n - 1)] - P[max(i - 1, 0)]); x = V(ref); x = unit(x - d * (d @ x)); y = np.cross(d, x); y = y if y[1] >= 0 or abs(y[1]) < .02 else -y; rings.append([P[i] + (x * math.cos(T * (j + .5) / sides) + y * math.sin(T * (j + .5) / sides) * squash) * r for j in range(sides)])
    for i in range(n - 1):
        c = (P[i] + P[i + 1]) / 2
        for j in range(sides):
            under = belly and math.sin(T * (j + 1) / sides) < -.5; ce = belly if under else cell; a, b = rings[i], rings[i + 1]; p = [a[j], a[(j + 1) % sides], b[(j + 1) % sides], b[j]]; shade = V(col) * (1 + (R.rand() - .5) * .10)
            if k: out(p, c, ce, shade, kind, k); continue
            X, Y, w, h = AT[ce]; g = min(w / 2, 16) - .6; o = X + .3 + (j % 2) * (w / 2 if w > 16 else 0); v = [Y + h - .4 - (h - .8) * mix(along[0], along[1], L[q] / L[-1]) for q in (i, i, i + 1, i + 1)]; uv = [(o, v[0]), (o + g, v[1]), (o + g, v[2]), (o, v[3])]; q = [V(z) for z in p]
            if nrm(q) @ (sum(q) / 4 - c) < 0: q, uv = q[::-1], uv[::-1]
            quad(q, uv, shade, kind)
    for on, r, s in ((end and rows[-1][1] > .03, rings[-1], P[-1] - P[-2]), (start, rings[0], P[0] - P[1])):
        if on:
            for j in range(1, sides - 1, 2): p = [r[0], r[j], r[j + 1], r[min(j + 2, sides - 1)]]; out(p, sum(r) / sides - s, cell, col, kind)
def rings(rows, cells, col=W, kind=MATTE, k=16., front=None, back=None):
    """a body along z through rows of (z, half width, bottom, top, width of the top as a part): six corners each, so six sides: under, lower side, upper side, top, upper side, lower side; cells = a picture for under, sides, top"""
    P = []
    for z, w, lo, hi, tw in rows: m = mix(lo, hi, .42); P.append([V(w * .80, lo, z), V(w, m, z), V(w * tw, hi, z), V(-w * tw, hi, z), V(-w, m, z), V(-w * .80, lo, z)])
    c6 = (cells[1], cells[1], cells[2], cells[1], cells[1], cells[0])
    for a, b in zip(P, P[1:]):
        c = (sum(a) + sum(b)) / 12
        for j in range(6):
            if c6[j]: out([a[j], a[(j + 1) % 6], b[(j + 1) % 6], b[j]], c, c6[j], W * (.92 if j in (0, 4) else 1.) * V(col), kind, k)
    for r, cell, s in ((P[-1], front, 1), (P[0], back, -1)):
        if cell: m = sum(r) / 6 - V(0, 0, s); out([r[0], r[1], r[2], r[3]], m, cell, col, kind, k); out([r[0], r[3], r[4], r[5]], m, cell, col, kind, k)
def arc(points, n):
    """a smooth curve through points"""
    p = [V(q) for q in points]; p = [2 * p[0] - p[1]] + p + [2 * p[-1] - p[-2]]; o = []
    for i in range(n + 1): t = i / n * (len(p) - 3); j = min(int(t), len(p) - 4); f = t - j; a, b, c, d = p[j:j + 4]; o.append(.5 * (2 * b + (c - a) * f + (2 * a - 5 * b + 4 * c - d) * f * f + (3 * b - a - 3 * c + d) * f ** 3))
    return o
def horn(points, r0, r1, n=5, cell="horn", sides=5, col=W): q = arc(points, n); tube([(c, mix(r0, r1, (i / n) ** .8)) for i, c in enumerate(q)], cell, sides, col, METAL)
def turned(rows, sides, cells, col=W, kind=METAL, cap=(None, None)):
    q = lambda j, r, y: V(math.cos(T * (j + .5) / sides) * r, y, -math.sin(T * (j + .5) / sides) * r)
    for i, ((r0, y0), (r1, y1)) in enumerate(zip(rows, rows[1:])):
        c = cells if isinstance(cells, str) else cells[i]
        for j in range(sides):
            p = [q(j, r0, y0), q(j + 1, r0, y0), q(j + 1, r1, y1), q(j, r1, y1)]
            if c == "band": pic(p, c, V(col), kind, j % 4 / 4, 0, j % 4 / 4 + .25, 1)
            elif c: face(p, c, col, kind)
    for c, (r, y), s in ((cap[0], rows[0], -1), (cap[1], rows[-1], 1)):
        if c: p = [q(j * s, r, y) for j in range(sides)]; [face([p[0], p[j], p[j + 1], p[min(j + 2, sides - 1)]], c, col, kind) for j in range(1, sides - 1, 2)]
def gem(c, r, h, cell="ruby", sides=4):
    c = V(c); P = [c + V(math.cos(T * j / sides) * r, 0, math.sin(T * j / sides) * r) for j in range(sides)]; x, y, w, hh = AT[cell]
    for s in (1, -1):
        for j in range(sides): a, b = P[j], P[(j + 1) % sides]; a, b = (b, a) if s > 0 else (a, b); t = c + V(0, h * s, 0); quad([a, b, t, t], [(x + 1, y + hh - 1), (x + w - 1, y + hh - 1), (x + w / 2, y + 1), (x + w / 2, y + 1)], W * (1.12, .85, .7, .98)[j % 4], GEM)
def coin(c=(0, 0, 0), m=None, r=.5, h=.07, sides=8, rim=True, under=True):
    with at(*c, m):
        P = [V(math.sin(T * (j + .5) / sides) * r, 0, math.cos(T * (j + .5) / sides) * r) for j in range(sides)]
        for s, cell in ((1, "coin"), (-1, "back")):
            if s < 0 and not under: continue
            x, y, w, hh = AT[cell]; uv = lambda p: (x + w / 2 + p[0] * s / r * 15.6, y + hh / 2 - (-p[2]) / r * 15.6)
            for j in range(0, sides - 2, 2):
                f = [P[0], P[j + 1], P[j + 2], P[(j + 3) % sides]]; f = f[::s]; quad([p + V(0, h * s, 0) for p in f], [uv(p) for p in f], W, METAL)
        if rim:
            for j in range(sides): a, b = P[j], P[(j + 1) % sides]; u = V(0, h, 0); face([a - u, b - u, b + u, a + u], "gold", W * .95, METAL)
def lower():
    for i, (p, uv, c, a, k) in enumerate(Q): s = max(range(4), key=lambda s: p[(s + 2) % 4][1] + p[(s + 3) % 4][1] - p[s][1] - p[(s + 1) % 4][1]); o = [(s + j) % 4 for j in range(4)]; Q[i] = ([p[j] for j in o], [uv[j] for j in o], [c[j] for j in o], a, k)
def done(name, far=.4, low=.6, mirror=None):
    """keeps what was built as a model; mirror = also its other hand under that name"""
    old = list(Q); lower(); MODELS[name] = (list(Q), far, low); Q.clear()
    if mirror: Q.extend(([V(-x[0], x[1], x[2]) for x in p][::-1], uv[::-1], c[::-1], a, k) for p, uv, c, a, k in old); lower(); MODELS[mirror] = (list(Q), far, low); Q.clear()

# ================================================================== HOARD CLEAVE: a length of the breaking wave of treasure (it breaks towards +z), goblet, crown, coin, gems
prof = [(-1.25, 0), (-.72, .62), (-.30, 1.35), (.22, 2.00), (.80, 2.22), (1.26, 1.92), (1.36, 1.46), (.94, 1.62), (.52, 1.26), (.40, .70), (.72, .24), (1.15, 0)]
for a, b, s0, s1 in ((-.72, 0, .95, 1.06), (0, .72, 1.06, .97)):
    for i in range(len(prof) - 1):
        q = lambda x, s, i: V(x, prof[i][1] * s, prof[i][0] + (s - 1) * .8); p = [q(a, s0, i), q(b, s1, i), q(b, s1, i + 1), q(a, s0, i + 1)]; face(p[::-1], "heap", W * (1.12 if i in (3, 4) else .82 if i in (6, 7, 8) else 1.), METAL, 17)
for x, s, e in ((-.72, .95, -1), (.72, .97, 1)):
    for f in ((0, 1, 9, 10), (1, 2, 8, 9), (2, 3, 7, 8), (3, 4, 6, 7), (4, 5, 6, 6)): face([V(x, prof[j][1] * s, prof[j][0] + (s - 1) * .8) for j in f][::e], "heap", W * .8, METAL)
for x, y, z, ax, an, r in ((-.36, 2.30, .55, "x", 24, .36), (.34, 1.62, -.30, "x", -48, .34), (-.30, .95, -.72, "x", -52, .32), (.44, 2.10, 1.16, "x", 62, .33), (-.42, 1.0, .52, "x", 84, .30)): coin((x, y, z), rot("y", R.uniform(-40, 40)) @ rot(ax, an), r, .05, 6, True, False)
gem((.12, 2.36, .62), .17, .20, "ruby"); gem((.46, 1.16, -.62), .15, .18, "emerald"); done("wave", .5, .55)
turned([(.24, 0), (.22, .06), (.07, .14), (.05, .34), (.11, .40), (.06, .46), (.26, .62), (.31, .84), (.29, 1.0)], 8, ["gold", "gold", "gold", "gold", "gold", "gold", "band", "gold"], W * 1.02, cap=("gold", None)); turned([(.27, 1.0), (.20, .66)], 8, ["mouth"], W * .8)
for i in range(4): a = T * i / 4 + .4; gem((math.cos(a) * .10, .40, math.sin(a) * .10), .05, .06, ("ruby", "emerald")[i % 2])
done("goblet", .25, .55)
def crown(n, r, hi, arch=False, cell="gold"):
    turned([(r, 0), (r * 1.06, .05), (r * 1.06, .30), (r, .34)], n, [cell, "band", cell], W * 1.03); turned([(r * .93, .34), (r * .93, 0)], n, [cell], W * .55)
    for i in range(n):
        a = T * (i + .5) / n; c, s = math.cos(a), math.sin(a); h = hi * (1 if i % 2 == 0 else .55); d = V(c, 0, s); w = V(-s, 0, c) * r * 2.0 * math.tan(math.pi / n) * .5; b = d * r * .98 + V(0, .30, 0); t = d * r * 1.16 + V(0, .30 + h, 0); m = b + (t - b) * .30
        face([b + w, b - w, m - w * .55, m + w * .55], cell, W * 1.05, METAL); quad([m + w * .55, m - w * .55, t, t], [(150, 108), (166, 108), (158, 70), (158, 70)], W * 1.1, METAL); face([b - w, b + w, m + w * .55, m - w * .55], cell, W * .7, METAL); quad([m - w * .55, m + w * .55, t, t], [(150, 108), (166, 108), (158, 70), (158, 70)], W * .75, METAL)
        if i % 2 == 0: gem(t, r * .16, r * .2, ("ruby", "sapphire", "emerald", "ruby")[i // 2 % 4])
crown(8, .60, .62); done("crown", .3, .55)
coin(); done("coin", .1, .9)
gem((0, 0, 0), .24, .30, "ruby", 5); done("ruby", .1, .9)
gem((0, 0, 0), .20, .32, "emerald", 4); done("emerald", .1, .9)

# ================================================================== WINGCLAP: arm and hand of a wing, hinged at the wrist (the hinge runs along y through the last finger). It spreads towards +x and is cupped towards +z
def skin_(a, b, c, d, u, col=W):
    """a piece of wing skin; u = (angle 0..1 over the fan, distance 0..1) of each corner"""
    X, Y, w, h = AT["wing"]; quad([a, b, c, d], [(X + 1 + (w - 2) * r * math.cos(g * math.pi / 2), Y + 1 + (h - 2) * r * math.sin(g * math.pi / 2)) for g, r in u], col, LEAF)
def web(root, A, C, g0, g1, sag, bite, torn=(), rows=4):
    """skin between two bent fingers from their root: rows out along them; its rim is bitten in between their tips"""
    at_ = lambda F, f: arc([root, *F], 12)[min(12, int(round(f * 12)))]
    for i in range(rows):
        f0, f1 = i / rows, (i + 1) / rows
        for j in range(2):
            def P(f, k):
                g = f * (1 - bite * math.sin(math.pi * k)) if f == 1 else f; g = max(g, .02); p = mix(at_(A, f), at_(C, f), k); p = V(root) + (p - V(root)) * (g / max(f, .02)); return p + V(0, 0, -sag * math.sin(math.pi * k) * f ** 1.2)
            k0, k1 = j / 2, (j + 1) / 2; p = [P(f0, k0), P(f0, k1), P(f1, k1), P(f1, k0)]; u = [(mix(g0, g1, k0), f0), (mix(g0, g1, k1), f0), (mix(g0, g1, k1), f1), (mix(g0, g1, k0), f1)]
            if (i, j) in torn: p[2 if j == 0 else 3] = mix(p[2 if j == 0 else 3], p[1 if j == 0 else 0], .85); u = list(u)
            skin_(*p, u, W * (1.05 if j == 0 else .95) * mix(.85, 1.2, f1))
S, E_, Wr = V(0, 0, 0), V(1.35, .95, -.35), V(2.35, 2.45, .05)
tube([(S, .34), (E_ * .5 + V(.05, .1, -.06), .30), (E_, .26)], "scale", 6, W, MATTE, k=15); tube([(E_, .27), (mix(E_, Wr, .5), .20), (Wr, .19)], "scale", 6, W * 1.05, MATTE, k=15); spike(E_ + V(-.05, .05, -.08), E_ + V(-.10, .75, -.50), .16)
for f in (.35, .7): c = mix(E_, Wr, f); spike(c + V(-.10, .10, 0), c + V(-.42, .42, -.18), .10)
F4 = [V(2.30, 1.0, .10), V(2.32, -.7, .20)]; body = [V(.15, -.55, -.05), V(.45, -1.75, .05)]
for i in range(4):                                               # the skin of the arm: from the arm down to the last finger's line and the flank
    f0, f1 = i / 4, (i + 1) / 4; L = arc([V(0, -.1, 0), *body], 8); K = arc([Wr, *F4], 8); top = lambda k: S + (E_ - S) * k / .5 if k <= .5 else mix(E_, Wr, (k - .5) / .5)
    for j in range(4):
        def P(f, k): p = mix(top(k), mix(L[8], K[8], k) + V(0, .62 * math.sin(math.pi * k) * 1.1, 0), f) if 0 < k < 1 else (L[int(f * 8)] if k == 0 else K[int(f * 8)]); return p + V(0, 0, -.34 * math.sin(math.pi * k) * f)
        k0, k1 = j / 4, (j + 1) / 4; p = [P(f0, k0), P(f0, k1), P(f1, k1), P(f1, k0)]
        if (i, j) == (3, 1): p[2] = mix(p[2], p[1], .8)
        if (i, j) == (3, 2): p[3] = mix(p[3], p[0], .8)
        skin_(*p, [(k0 * .6 + .2, f0 * .8 + .2), (k1 * .6 + .2, f0 * .8 + .2), (k1 * .6 + .2, f1 * .8 + .2), (k0 * .6 + .2, f1 * .8 + .2)], W * mix(.8, 1.15, f1))
done("arm_l", .5, .55, "arm_r")
F1, F2, F3, F4 = [V(1.5, .95, .20), V(3.0, 1.15, .62)], [V(1.55, .10, .16), V(3.05, -.95, .60)], [V(1.10, -.95, .12), V(1.90, -2.65, .45)], [V(-.05, -1.45, .05), V(-.03, -3.15, .15)]; Z = V(0, 0, 0)
for F, r in ((F1, .19), (F2, .14), (F3, .13), (F4, .13)):
    q = arc([Z, *F], 4); tube([(c, mix(r, .05, i / 4)) for i, c in enumerate(q)], "scale", 5, W * 1.1, MATTE, k=14, end=False); d = unit(q[-1] - q[-2]); spike(q[-1] - d * .06, q[-1] + d * .55 + V(0, -.12, .06), .09, "claw")
horn([(0, .1, 0), (-.06, .62, .12), (.24, 1.12, .34)], .17, .02, 4, "claw")
web(Z, F1, F2, 0, .33, .34, .20, ((3, 1),)); web(Z, F2, F3, .33, .66, .36, .24, ((2, 0), (3, 0))); web(Z, F3, F4, .66, 1, .30, .20, ((3, 1),)); done("hand_l", .5, .6, "hand_r")

# ================================================================== the parts of a dragon's head, each attack builds its own from them
def teeth(xs, z0, z1, wide, y, s, n, big, col=W, tip=None):
    """two rows of teeth along the lips; wide(f) = half the jaw's width there"""
    for i in range(n):
        f = i / (n - 1); z = mix(z0, z1, f); h = big * (.55 + .45 * abs(math.sin(i * 1.9 + .8))) * (1.5 if i == n - 1 else 1)
        for e in (1, -1): spike((e * wide(f), y, z), (e * wide(f) * .92, y + s * h, z + .05), h * .24, "tooth", col, 3, MATTE)

# ================================================================== LOW FLIGHT: the ember dragon: sleek head with horns laid back, a length of its body, chest, a folded wing, the end of its tail
rings([(-.55, .26, -.18, .26, .7), (-.18, .40, -.24, .44, .62), (.22, .40, -.20, .42, .6), (.52, .28, -.16, .26, .66), (1.05, .22, -.12, .18, .7), (1.45, .21, -.10, .19, .6), (1.72, .11, -.06, .07, .7)], ("ember", "ember", "scale"), W, MATTE, 16, "scale")
rings([(-.05, .28, -.42, -.22, .9), (.55, .24, -.38, -.20, .9), (1.10, .17, -.34, -.18, .9), (1.52, .08, -.28, -.18, .9)], ("ember", "ember", "mouth"), W * .95, MATTE, 16, "scale"); teeth(0, .55, 1.45, lambda f: mix(.24, .15, f), -.10, -1, 4, .15)
def side(s):
    horn([(s * .26, .34, -.10), (s * .42, .62, -.75), (s * .52, .66, -1.45), (s * .40, .92, -2.15)], .17, .02, 5); horn([(s * .34, .12, -.25), (s * .62, .22, -.85), (s * .70, .20, -1.35)], .11, .015, 3)
    hull([(s * .22, .44, .46), (s * .44, .28, .42), (s * .50, .46, -.25), (s * .24, .56, -.25), (s * .40, .34, .52)], "horn"); p = [(s * .41, .10, .26), (s * .345, .10, .50), (s * .345, .27, .48), (s * .40, .27, .24)]; o = V(s * .035, .0, .01); pic([V(q) + o for q in (p if s < 0 else [p[1], p[0], p[3], p[2]])], "eye", W, GEM)
both(side); done("ride_head", .3, .6)
q = [(V(0, 0, -.62), .34), (V(0, 0, -.40), .46), (V(0, 0, .15), .44), (V(0, 0, .62), .35)]; tube(q, "ember", 6, W, MATTE, belly="ember", k=15, end=False)
hull([(-.05, .34, .30), (.05, .34, .30), (-.05, .36, -.40), (.05, .36, -.40), (0, .82, -.52), (0, .50, .05)], "horn"); done("ride_part", .3, .7)
W1 = arc([(0, 0, 0), (.85, .42, -.35), (.95, .30, -1.6)], 4); tube([(c, mix(.17, .07, i / 4)) for i, c in enumerate(W1)], "scale", 5, W, MATTE, k=14); spike(W1[2], W1[2] + V(.20, .32, .42), .09, "claw")
for i, tip in enumerate(((1.25, .28, -3.3), (.95, .12, -3.5), (.62, .02, -3.3))): tube([(W1[2], .07), (mix(W1[2], V(tip), .5) + V(.12, .08, 0), .055), (tip, .02)], "horn", 4, W * 1.3, METAL)
G = [W1[2], (1.25, .28, -3.3), (.95, .12, -3.5), (.62, .02, -3.3), (.18, -.05, -2.4), (0, -.05, -.5)]; G = [V(g) for g in G]
for i in range(1, 5): m0, m1 = mix(G[0], G[i], .5) + V(.1, .1, 0), mix(G[0], G[i + 1], .5) + V(.05, .1, 0); r = [(i / 5, .05), (i / 5, .5), (i / 5 + .2, .5), (i / 5 + .2, .05)]; skin_(G[0], m0, m1, G[0], r); skin_(m0, G[i], mix(G[i + 1], m1, .12), m1, [(i / 5, .5), (i / 5, 1), (i / 5 + .2, .9), (i / 5 + .2, .5)], W * 1.15)
done("ride_wing_l", .3, .7, "ride_wing_r")
tube([(V(0, 0, .5), .34), (V(0, .02, -.2), .24), (V(0, .05, -1.0), .10)], "ember", 5, W, MATTE, k=15); hull([(0, .05, -.8), (.52, .08, -1.45), (-.52, .08, -1.45), (0, .06, -2.35), (0, .18, -1.3), (0, -.02, -1.3)], "horn", W * 1.2); done("ride_tail", .3, .7)

# ================================================================== SHED HIDE: the empty skin stands like a hood that is open in front; three panels and half a head on each side, parted along the spine (x 0, behind)
HY = [0, .75, 1.55, 2.20, 2.75]; HR = [1.72, 1.32, 1.24, 1.02, .52]
def hide(a, i): r = HR[i] * (1 + .05 * math.sin(a * 9 + i)); return V(math.sin(a) * r, HY[i] + (.10 * math.sin(a * 7) if i == 0 else 0), -math.cos(a) * r - (.10 if i == 0 else 0) + (0, .02, .06, .14, .30)[i])      # a = 0 at the spine, grows to the front along +x
def panel(a0, a1, name, extra=None):
    for i in range(4):
        for j in range(2):
            x, y = mix(a0, a1, j / 2), mix(a0, a1, (j + 1) / 2); p = [hide(x, i), hide(y, i), hide(y, i + 1), hide(x, i + 1)]
            if i == 0: p[0 if j == 0 else 1][1] += .16 * R.rand()
            face(p, "hide", W * mix(.86, 1.08, i / 4), LEAF, 15)
    if extra: extra()
    done(name + "_l", .5, .7, name + "_r")
def ridge():
    for i, (y, z, h) in enumerate(((.55, -1.45, .34), (1.05, -1.30, .42), (1.55, -1.24, .46), (2.0, -1.06, .42), (2.42, -.72, .34))): p = [(.0, y - .22, z + .03), (.10, y, z + .08), (0, y + .24, z + .06)]; t = V(0, y + .30, z - h); face([V(p[1]), V(p[0]), t, t], "hide", W * .9, LEAF); face([V(p[2]), V(p[1]), t, t], "hide", W * 1.1, LEAF)
def sleeve():
    q = arc([(1.12, 1.95, .30), (1.42, 1.25, .62), (1.25, .55, 1.05), (1.18, .10, 1.32)], 5); tube([(c, r) for c, r in zip(q, (.34, .30, .22, .20, .22, .24))], "hide", 6, W * 1.05, LEAF, k=15, end=False)
    for k in range(3): spike(q[5] + V((k - 1) * .15, .02, .06), q[5] + V((k - 1) * .22, -.10, .42), .08, "bone", W * .9, 3)
panel(0, .82, "hide_back", ridge); panel(.82, 1.55, "hide_side"); panel(1.55, 2.25, "hide_front", sleeve)
rows = [(-.35, .52, 2.62, 3.10, .55), (.10, .56, 2.62, 3.42, .55), (.55, .54, 2.66, 3.40, .55), (.95, .38, 2.74, 3.18, .6), (1.60, .32, 2.80, 3.08, .6), (2.02, .28, 2.80, 3.02, .55)]
for a, b in zip(rows, rows[1:]):
    P = [[V(0, r[3], r[0]), V(r[1] * r[4], r[3], r[0]), V(r[1], mix(r[2], r[3], .45), r[0]), V(r[1] * .92, r[2], r[0])] for r in (a, b)]
    for j in range(3): out([P[0][j], P[0][j + 1], P[1][j + 1], P[1][j]], (0, 2.9, (a[0] + b[0]) / 2), "hide", W * (1.12, 1.04, .92)[j], LEAF, 15)
r = rows[0]; P = [V(0, r[3], r[0]), V(r[1] * r[4], r[3], r[0]), V(r[1], mix(r[2], r[3], .45), r[0]), V(r[1] * .92, r[2], r[0]), V(0, r[2], r[0])]; b = V(0, 2.86, -.62); face([P[0], P[1], b, b], "hide", W * .95, LEAF); face([P[1], P[2], b, b], "hide", W * .9, LEAF); face([P[2], P[3], V(.42, 2.50, -.62), b], "hide", W * .85, LEAF); face([b, V(.42, 2.50, -.62), V(.52, 2.25, -.72), V(0, 2.25, -.86)], "hide", W * .9, LEAF)      # the nape: it closes the head and hangs over the hood
face([V(0, 3.02, 2.02), V(.16, 3.02, 2.02), V(.28, 2.90, 2.02), V(.0, 2.82, 2.02)], "hide", W, LEAF); p = [V(.555, 2.98, .62), V(.415, 3.0, .92), V(.35, 3.20, .88), V(.47, 3.24, .58)]; o = V(.03, .01, .01); pic([x + o for x in p][::-1], "slit", W, GEM)                      # an eye with nothing behind it
hull([(.20, 3.40, .62), (.55, 3.20, .62), (.60, 3.40, .0), (.26, 3.50, .0), (.42, 3.24, .98)], "hide", W * 1.1); horn([(.32, 3.36, .05), (.52, 3.62, -.30), (.60, 3.72, -.55)], .17, .11, 2, "horn", 5, W * 1.3); horn([(.50, 3.06, -.10), (.74, 3.12, -.38)], .11, .07, 1, "horn", 5, W * 1.3)
for i in range(4): spike((.34 - .02 * i, 2.80, 1.02 + .30 * i), (.33 - .02 * i, 2.56, 1.04 + .30 * i), .05, "tooth", W, 3)
done("hide_head_l", .5, .7, "hide_head_r")

# ================================================================== TAIL REAPER: one length of the armoured tail (z 0 to 1, the next is smaller), the scythe of bone, two slabs of ground
N6 = 6; q = lambda r, z, j, sq=.9: V(math.cos(T * (j + .5) / N6) * r, math.sin(T * (j + .5) / N6) * r * sq, z)
for j in range(N6):
    u = 1 <= j % 6 <= 1 or j in (0, 2); under = j == 4; ce = "belly" if under else "scale"; c = (0, 0, .5)
    out([q(.50, 1.06, j), q(.50, 1.06, j + 1), q(.55, .30, j + 1), q(.55, .30, j)], c, ce, W, MATTE, 15); out([q(.55, .30, j), q(.55, .30, j + 1), q(.42, -.02, j + 1), q(.42, -.02, j)], c, "horn" if not under else ce, W * 1.2, METAL, 15)      # a plate that lies over the next: its dark lip
hull([(-.13, .42, .25), (.13, .42, .25), (-.09, .42, .95), (.09, .42, .95), (0, 1.02, 1.12), (0, .80, .60)], "horn", W * 1.1, METAL); both(lambda s: spike((s * .42, .10, .60), (s * .92, .20, 1.05), .13)); done("tail", .3, .65)
turned_ = [(0, .40), (.35, .44), (.62, .34)]
for (z0, r0), (z1, r1), c in zip(turned_, turned_[1:], ("band", "gold")):
    for j in range(8): a, b = T * j / 8, T * (j + 1) / 8; g = lambda r, w, z: V(math.cos(w) * r, math.sin(w) * r, z); p = [g(r0, a, z0), g(r0, b, z0), g(r1, b, z1), g(r1, a, z1)]; (pic(p, "band", W, METAL, j % 4 / 4, 0, j % 4 / 4 + .25, 1) if c == "band" else face(p, c, W, METAL))
sp = arc([(0, .10, .45), (0, .42, 1.25), (0, .22, 2.25), (0, -.75, 3.05), (0, -2.05, 3.25)], 8); wd = [.34, .52, .60, .60, .55, .46, .34, .20, .015]; th = [.17, .17, .16, .15, .13, .11, .08, .05, .01]
D = [unit(sp[min(i + 1, 8)] - sp[max(i - 1, 0)]) for i in range(9)]; IN = [V(0, d[2], -d[1]) * -1 for d in D]; IN = [n if n[1] < 0 or i > 5 else -n for i, n in enumerate(IN)]
X, Y, w, h = AT["bone"]
for i in range(8):                                               # the blade: a thick back (dark horn), hollow flanks of bone, a bright edge on the inner side of the bend
    a, b = i, i + 1; bk = lambda i: sp[i] - IN[i] * wd[i] * .45; ed = lambda i: sp[i] + IN[i] * wd[i] * .75; md = lambda i, s: sp[i] - IN[i] * wd[i] * .10 + V(s * th[i], 0, 0)
    for s in (1, -1): out([bk(a), md(a, s), md(b, s), bk(b)], sp[i] - V(s, 0, 0), "horn", W * 1.15, METAL, 15); f = [md(a, s), ed(a), ed(b), md(b, s)]; vv = lambda i: Y + 1 + (h - 2) * (1 - i / 8); uv = [(X + 2, vv(a)), (X + 30, vv(a)), (X + 30, vv(b)), (X + 2, vv(b))]; g = [V(z) for z in f]; g, uv = (g, uv) if nrm(g)[0] * s > 0 else (g[::-1], uv[::-1]); quad(g, uv, W * (1.05 if s > 0 else .95), METAL)
spike(sp[2] - IN[2] * .1, sp[2] - IN[2] * 1.0 + V(0, .1, -.35), .16); done("scythe", .4, .65)
def slab(poly, y0, y1, top, side, under, col=W, kind=MATTE, k=16., low=.72):
    n = len(poly); u = [V(x, y1, z) for x, z in poly]; d = [V(x * low, y0, z * low) for x, z in poly]
    for i in range(1, n - 1, 2):
        face([u[0], u[i], u[i + 1], u[min(i + 2, n - 1)]], top, col, kind, k)
        if under: face([d[0], d[min(i + 2, n - 1)], d[i + 1], d[i]], under, V(col) * .8, kind, k)
    for i in range(n): a, b = i, (i + 1) % n; face([d[a], d[b], u[b], u[a]], side, V(col) * .95, kind, k)
slab([(-.62, 1.10), (.55, 1.22), (1.02, .30), (.70, -.72), (-.35, -.62), (-.95, .20)], -.62, 0, "grass", "earth", "stone"); done("slab_a", .3, .85)
slab([(-.85, .72), (.10, 1.02), (.82, .55), (.66, -.50), (-.20, -.60)], -.70, 0, "grass", "earth", "stone"); done("slab_b", .3, .85)
hull([V(R.uniform(-.5, .5), R.uniform(-.35, .35), R.uniform(-.45, .45)) for _ in range(11)], "stone", W * 1.1); done("rock", .3, .8)

# ================================================================== CROSSED CLAWS: forearm with palm (it reaches along +y, the palm looks along +z), one bone of a finger, a claw
q = [(V(0, -.2, -.05), .42), (V(0, .75, -.08), .52), (V(0, 1.55, -.02), .40), (V(0, 1.95, 0), .36)]; tube(q, "scale", 7, W, MATTE, k=15, end=False)
hull([(x * s, y, z) for s in (1, -1) for x, y, z in ((.38, 1.80, .20), (.36, 1.80, -.24), (.66, 2.25, .24), (.66, 2.30, -.26), (.62, 2.95, .16), (.58, 2.95, -.24), (.2, 3.08, -.26), (.2, 3.02, .18))], "scale", W * 1.05)
for x in (-.40, 0, .40): hull([(x + .16, 2.10, .22), (x - .16, 2.10, .22), (x + .15, 2.75, .20), (x - .15, 2.75, .20), (x, 2.45, .36)], "belly", W * .95)
for y, h in ((.35, .5), (1.0, .62), (1.55, .45)): spike((0, y, -.40), (0, y - .30, -.52 - h), .16)
hull([(-.52, 2.35, -.24), (.52, 2.35, -.24), (-.46, 2.80, -.24), (.46, 2.80, -.24), (0, 2.58, -.46)], "horn", W * 1.1, METAL); done("palm", .4, .6)
tube([(V(0, -.08, 0), .19), (V(0, .34, -.05), .17), (V(0, .68, 0), .155)], "scale", 6, W * 1.05, MATTE, k=15); hull([(-.14, .06, -.14), (.14, .06, -.14), (-.10, .50, -.16), (.10, .50, -.16), (0, .30, -.32)], "horn", W * 1.1, METAL); done("finger", .25, .7)
tube([(V(0, -.10, 0), .20), (V(0, .28, -.05), .20), (V(0, .66, .06), .13), (V(0, 1.02, .34), .012)], "claw", 6, W * 1.25, METAL, squash=1.15); tube([(V(0, -.12, 0), .23), (V(0, .06, -.02), .23)], "gold", 6, W, METAL, end=False); done("claw", .25, .75)

# ================================================================== COAL SPIT: the jaws that cough (upper with skull, lower), a length of neck (z 0 to 1), a lump of coal, a chip of it
rings([(-.62, .40, -.10, .42, .62), (-.12, .56, -.16, .72, .58), (.34, .56, -.12, .66, .55), (.62, .42, -.08, .42, .62), (1.15, .38, -.04, .36, .62), (1.55, .42, -.04, .46, .55), (1.82, .28, .02, .28, .6)], ("mouth", "scale", "horn"), W, MATTE, 16, "horn", "scale")
def side(s):
    horn([(s * .34, .55, .0), (s * .62, .95, -.42), (s * .86, 1.00, -1.05), (s * .84, 1.45, -1.55)], .23, .02, 5); horn([(s * .50, .26, -.20), (s * .92, .30, -.62), (s * 1.10, .46, -1.02)], .16, .015, 3)
    hull([(s * .20, .74, .62), (s * .62, .44, .66), (s * .72, .66, -.30), (s * .30, .84, -.35), (s * .56, .44, .78)], "horn", W * 1.1); p = [(s * .585, .18, .34), (s * .47, .18, .66), (s * .44, .42, .66), (s * .53, .44, .34)]; o = V(s * .03, 0, .01); pic([V(q) + o for q in (p if s < 0 else [p[1], p[0], p[3], p[2]])], "eye", W, GEM)
    hull([(s * .18, .44, 1.42), (s * .40, .30, 1.42), (s * .38, .32, 1.70), (s * .20, .36, 1.74), (s * .30, .60, 1.52)], "horn", W * 1.2); hull([(s * .50, -.12, .20), (s * .52, .16, .20), (s * .48, .10, -.50), (s * .46, -.14, -.45), (s * .74, -.06, -.62)], "scale", W * .9)
both(side); teeth(0, .50, 1.72, lambda f: mix(.40, .22, f), -.02, -1, 6, .30); spike((0, .45, 1.10), (0, .95, .82), .13); done("spit_up", .3, .6)
rings([(-.18, .44, -.40, -.06, .9), (.45, .42, -.42, -.06, .9), (1.10, .31, -.34, -.04, .9), (1.62, .18, -.22, -.02, .9)], ("belly", "scale", "mouth"), W * .95, MATTE, 16, "horn"); teeth(0, .40, 1.50, lambda f: mix(.36, .14, f), -.06, 1, 5, .26)
for z, w_, h in ((.55, .24, .42), (1.05, .16, .36), (1.48, .08, .30)): spike((0, -.32 + .06 * z, z), (0, -.36 - h, z - .25), .13)
both(lambda s: spike((s * .38, -.28, .05), (s * .60, -.62, -.38), .13)); hull([(-.16, -.04, .1), (.16, -.04, .1), (-.10, .04, 1.05), (.10, .04, 1.05), (0, .10, .6), (0, .02, 1.25)], "mouth", W * 1.5); done("spit_low", .3, .6)
tube([(V(0, 0, -.06), .42), (V(0, 0, .25), .50), (V(0, 0, 1.05), .42)], "scale", 7, W, MATTE, belly="belly", k=15, end=False); hull([(-.09, .38, .20), (.09, .38, .20), (-.06, .36, .85), (.06, .36, .85), (0, .86, .02)], "horn", W, METAL); done("neck", .3, .7)
tube([(V(0, 0, -.06), .42), (V(0, 0, .25), .50), (V(0, 0, 1.05), .42)], "old", 7, W * 1.08, MATTE, belly="belly", k=15, end=False); hull([(-.09, .38, .20), (.09, .38, .20), (-.06, .36, .85), (.06, .36, .85), (0, .96, -.05)], "horn", W, METAL); done("king_neck", .3, .7)
def ico(r, cell, seed, rough, col=W, k=26.):
    g = np.random.RandomState(seed); f = (1 + 5 ** .5) / 2; hull([unit(V(p)) * r * g.uniform(1 - rough, 1 + rough) for p in ((-1, f, 0), (1, f, 0), (-1, -f, 0), (1, -f, 0), (0, -1, f), (0, 1, f), (0, -1, -f), (0, 1, -f), (f, 0, -1), (f, 0, 1), (-f, 0, -1), (-f, 0, 1))], cell, col, GEM, k, .12)
ico(.5, "coal", 3, .16, W * 1.15, 30); done("coal", .3, 1); hull([(-.3, -.1, -.2), (.3, -.15, -.1), (.1, .25, -.15), (-.1, .1, .3), (.15, -.1, .3), (-.2, .2, .1)], "coal", W * 1.1, GEM, 24); done("chip", .3, 1)

# ================================================================== JAW SNARE: two halves of a trap that is a dragon's bite; the hinge lies along x, a half reaches along +z, its teeth stand along +y. The bone, and the teeth of light by themselves
def half(upper):
    pts = [(1.30, .0), (1.36, .75), (1.16, 1.50), (.86, 2.10), (.46, 2.52), (0, 2.62)] if upper else [(1.22, .0), (1.26, .75), (1.06, 1.45), (.76, 2.02), (.38, 2.38), (0, 2.46)]; full = [V(x, 0, z) for x, z in pts] + [V(-x, 0, z) for x, z in pts[:-1][::-1]]; n = len(full); X, Y, w, h = AT["bone"]
    for i in range(n - 1):
        a, b = full[i], full[i + 1]; na, nb = [unit(V(p[0], 0, p[2] - .7)) for p in (a, b)]; wa, wb = (.20, .20); bulge = -.34 if upper else -.24
        S0 = [a + na * wa, a + na * .05 + V(0, .16, 0), a - na * wa, a - na * .02 + V(0, bulge, 0)]; S1 = [b + nb * wb, b + nb * .05 + V(0, .16, 0), b - nb * wb, b - nb * .02 + V(0, bulge, 0)]; c = (a + b) / 2 - V(0, .06, 0)
        for j in range(4): out([S0[j], S0[(j + 1) % 4], S1[(j + 1) % 4], S1[j]], c, "bone", W * (1.05, .82, .85, 1.0)[j], METAL, 15)
    both(lambda s: turned_bolt(s * (1.32 if upper else 1.22)))
    if upper:                                                    # the back of the snout: a bridge of bone with nostrils, sockets and two horn stumps; it lies under the ring while the trap is open
        for s in (1, -1):
            a = arc([(s * 1.20, -.22, .35), (s * .80, -.62, 1.0), (s * .42, -.55, 1.85), (s * .24, -.26, 2.45)], 4); tube([(c, r) for c, r in zip(a, (.17, .19, .17, .14, .12))], "bone", 5, W * .96, METAL, k=15); horn([(s * 1.0, -.45, .62), (s * 1.35, -1.0, .30), (s * 1.30, -1.55, -.25)], .19, .02, 4)
        hull([(x, y, z) for x in (-.40, .40) for y, z in ((-.50, 1.55), (-.72, 1.55), (-.62, 1.15), (-.44, 1.15))] + [(-.24, -.30, 2.30), (.24, -.30, 2.30), (0, -.74, 1.85)], "bone", W * 1.05, METAL)
    else: both(lambda s: spike((s * .72, -.12, 1.95), (s * .92, -.62, 2.25), .14)); spike((0, -.1, 2.42), (0, -.72, 2.72), .15)
def turned_bolt(x):
    with at(x, 0, 0, rot("z", 90)): turned([(.22, -.16), (.26, 0), (.22, .16)], 6, ["gold", "gold"], W, cap=("gold", "gold"))
def fangs(upper):
    pts = [(1.30, .42), (1.30, .95), (1.14, 1.48), (.90, 1.96), (.58, 2.34), (.20, 2.54)] if upper else [(1.24, .66), (1.16, 1.18), (.98, 1.66), (.72, 2.04), (.38, 2.32)]; L = (.62, .80, .74, .92, 1.30, .84) if upper else (.66, .78, .86, 1.24, .80)
    for (x, z), l in zip(pts, L):
        for s in (1, -1): b = V(s * x, .10, z); tube([(b, l * .17), (b + V(-s * x * .10, l * .5, -.02), l * .15), (b + V(-s * x * .22, l, -.10 * l), .012)], "tooth", 5, W, MATTE)
half(True); done("snare_up", .4, .6); fangs(True); done("fangs_up", .2, 1); half(False); done("snare_low", .4, .6); fangs(False); done("fangs_low", .2, 1)

# ================================================================== KING SILENCER: the ancient's head with a broken horn and a beard of horns, its jaw; a small royal crown, a tuft of grass
rings([(-.80, .58, -.30, .52, .62), (-.25, .82, -.34, .96, .56), (.35, .80, -.26, .88, .52), (.72, .56, -.18, .50, .6), (1.45, .48, -.10, .38, .62), (2.05, .54, -.08, .54, .52), (2.42, .34, .02, .28, .6)], ("mouth", "old", "old"), W * 1.08, MATTE, 15, "old", "old")
def side(s):
    if s > 0: horn([(.46, .74, -.10), (.95, 1.35, -.55), (1.55, 1.55, -1.10), (1.95, 2.35, -1.25), (1.72, 3.05, -.85)], .34, .02, 7, sides=6)
    else: horn([(-.46, .74, -.10), (-.95, 1.35, -.55), (-1.45, 1.50, -1.00)], .34, .22, 3, sides=6); tube([(V(-1.18, 1.42, -.76), .33), (V(-1.34, 1.47, -.90), .33)], "gold", 6, W, METAL, start=True)       # broken long ago, bound with a ring of gold
    horn([(s * .72, .34, -.35), (s * 1.35, .42, -.80), (s * 1.75, .85, -1.10), (s * 1.80, 1.35, -.95)], .23, .02, 5); horn([(s * .22, .90, -.30), (s * .34, 1.45, -.75), (s * .42, 2.0, -.95)], .17, .015, 4)
    hull([(s * .24, .98, .75), (s * .82, .56, .82), (s * 1.02, .86, -.30), (s * .36, 1.12, -.40), (s * .74, .52, 1.02)], "old", W * 1.25); p = [(s * .835, .20, .36), (s * .67, .20, .74), (s * .60, .54, .72), (s * .76, .56, .34)]; o = V(s * .035, 0, .01); pic([V(q) + o for q in (p if s < 0 else [p[1], p[0], p[3], p[2]])], "eye", W, GEM)
    hull([(s * .22, .50, 1.88), (s * .52, .34, 1.88), (s * .50, .36, 2.28), (s * .24, .40, 2.32), (s * .38, .74, 2.02)], "old", W * 1.2)
    for z, y, l in ((.15, -.16, .85), (-.25, -.22, 1.05), (-.60, -.10, .90)): horn([(s * .74, y, z), (s * 1.02, y - .45 * l, z - .05), (s * .98, y - 1.0 * l, z + .22)], .14, .012, 3)                               # the beard begins behind the cheeks
both(side); teeth(0, .60, 2.25, lambda f: mix(.54, .28, f), -.06, -1, 6, .40); spike((0, .48, 1.45), (0, 1.10, 1.10), .17); done("king_head", .4, .55)
rings([(-.25, .62, -.62, -.12, .9), (.55, .58, -.64, -.12, .9), (1.40, .42, -.50, -.08, .9), (2.10, .24, -.34, -.04, .9)], ("belly", "old", "mouth"), W * 1.05, MATTE, 15, "old"); teeth(0, .55, 1.95, lambda f: mix(.50, .20, f), -.10, 1, 5, .34)
for s in (1, -1):
    for z, x, l in ((.05, .52, .95), (.62, .46, 1.10), (1.18, .36, 1.05)): horn([(s * x, -.50, z), (s * (x + .10), -.62 - .5 * l, z - .22), (s * x * .8, -.66 - l, z - .72)], .23, .012, 3)
horn([(0, -.34, 1.90), (0, -1.05, 1.75), (0, -1.75, 1.15)], .24, .012, 4); hull([(-.24, -.10, .1), (.24, -.10, .1), (-.16, .08, 1.35), (.16, .08, 1.35), (0, .16, .8), (0, .0, 1.70)], "mouth", W * 1.5); done("king_jaw", .4, .55)
crown(6, .34, .46); done("crownlet", .25, .6)
for i, (x, z, l, b) in enumerate(((-.12, .06, .95, .22), (.10, -.05, 1.10, .30), (.0, .12, .75, .40), (.20, .10, .80, .18))): X, Y, w, h = AT["blade"]; a = .5 * i - .7; d = V(math.cos(a), 0, math.sin(a)) * .075; r = V(x, 0, z); m = r + V(0, l * .55, b * .3); t = r + V(0, l, b); quad([r - d, r + d, m + d * .8, m - d * .8], [(X + 1, Y + h - 1), (X + w - 1, Y + h - 1), (X + w - 1, Y + 30), (X + 1, Y + 30)], W, LEAF); quad([m - d * .8, m + d * .8, t, t], [(X + 1, Y + 30), (X + w - 1, Y + 30), (X + w / 2, Y + 1), (X + w / 2, Y + 1)], W * 1.1, LEAF)
done("tuft", .2, .8)

# ================================================================== HOARD WARMTH: the nest of gold with cups in its rim, the little dragon asleep round the fire
prof = [(2.05, 0), (1.90, .28), (1.60, .42), (1.25, .32), (.85, .12)]; N_ = 14; g = np.random.RandomState(4); wob = 1 + .07 * (g.rand(N_) - .5) * 2; hi = 1 + .35 * (g.rand(N_) - .4)
for i in range(4):
    for j in range(N_): q = lambda i, j: V(math.cos(T * j / N_) * prof[i][0] * wob[j % N_], prof[i][1] * hi[j % N_], -math.sin(T * j / N_) * prof[i][0] * wob[j % N_]); face([q(i, j), q(i, j + 1), q(i + 1, j + 1), q(i + 1, j)], "heap", W * (1.05, 1.1, .95, .75)[i], METAL, 17)
turned([(.0, .10), (.80, .13)], 8, "ember", W * .9, GEM)
for a, y, an, r in ((.5, .52, 24, .30), (1.7, .48, -20, .28), (2.6, .55, 30, .32), (3.9, .50, 16, .30), (5.4, .52, -26, .30), (4.6, .30, 50, .28), (.0, .28, -48, .28)): d = 1.55 if y > .4 else 1.9; coin((math.cos(a) * d, y + .12, math.sin(a) * d), rot("y", a * 57) @ rot("z", -an), r, .045, 6, True, False)
for a, lean in ((1.1, 28), (4.2, -34)):
    with at(math.cos(a) * 1.62, .36, math.sin(a) * 1.62, rot("z", lean) @ rot("x", 14), .72): turned([(.20, 0), (.06, .14), (.05, .34), (.26, .54), (.30, .92)], 7, ["gold", "gold", "gold", "band"], W * 1.05, cap=("gold", None)); turned([(.28, .92), (.2, .6)], 7, ["mouth"], W * .7)
gem((1.5, .74, -.55), .16, .2, "ruby"); gem((-1.35, .72, .8), .15, .2, "sapphire"); gem((-.4, .72, -1.5), .14, .2, "emerald"); done("nest", .5, .55)
C = [(math.radians(d), r) for d, r in ((250, .30), (215, .42), (175, .47), (135, .45), (95, .36), (55, .25), (20, .17), (-14, .11), (-42, .03))]; q = [(V(math.cos(a) * (1.02 + .06 * (r < .2)), r * .92 + .05, -math.sin(a) * 1.02), r) for a, r in C]; tube(q, "small", 7, W, MATTE, k=15, squash=.95)
for a, r in C[1:7]: d = V(math.cos(a), 0, -math.sin(a)); b = d * 1.04 + V(0, r * 1.78, 0); tg = V(math.sin(a), 0, math.cos(a)); hull([b + tg * .13, b - tg * .13, b + d * .05, b - d * .05, b + V(0, .17 + r * .22, 0) - tg * .10], "horn", W * 1.4, METAL)          # a row of plates down its back
a = math.radians(272); hp = V(math.cos(a) * .98, .30, -math.sin(a) * .98)
with at(*(hp + V(.18, 0, .06)), rot("y", 80) @ rot("x", 6)):                                    # its head lies on its tail, eyes closed
    rings([(-.30, .20, -.14, .20, .7), (-.02, .29, -.18, .32, .62), (.22, .27, -.16, .28, .62), (.42, .19, -.14, .14, .7), (.68, .17, -.12, .10, .7), (.80, .11, -.09, .04, .7)], ("belly", "small", "small"), W * 1.08, MATTE, 15, "small")
    def side(s):
        horn([(s * .16, .27, .0), (s * .27, .44, -.24), (s * .30, .50, -.50)], .085, .012, 3, col=W * 1.4); hull([(s * .27, .02, .06), (s * .28, .10, .30), (s * .16, .24, .30), (s * .28, .22, .02)], "small", W * 1.15); p = [(s * .292, .075, .08), (s * .262, .075, .29), (s * .262, .115, .29), (s * .292, .115, .08)]; pic([V(x) + V(s * .012, 0, 0) for x in (p if s < 0 else [p[1], p[0], p[3], p[2]])], "slit", W, GEM); spike((s * .26, .02, -.12), (s * .50, .10, -.34), .07, "small")
    both(side)
fw = V(math.cos(math.radians(165)), 0, -math.sin(math.radians(165))); up = V(0, .92, 0); tg = V(.26, 0, .97)                                                                            # a wing folded over its flank
W1 = [fw * .98 + up * 1.0, fw * 1.40 + V(0, .84, 0) - tg * .30, fw * 1.58 + V(0, .34, 0) + tg * .45]; tube([(W1[0], .09), (W1[1], .08), (W1[2], .03)], "small", 5, W * .85, MATTE, k=15)
for i in range(3): t0, t1 = [mix(W1[2], fw * 1.12 + V(0, .84, 0) + tg * .78, k / 3) for k in (i, i + 1)]; skin_(W1[1], t0, t1, W1[0] if i == 2 else W1[1], [(i / 3, .1), (i / 3, .9), (i / 3 + .33, .9), (i / 3 + .33, .1)], W * 1.5)
q = arc([fw * .9 + V(0, .3, 0) - tg * .55, fw * 1.45 + V(0, .16, 0) - tg * .55, fw * 1.62 + V(0, .10, 0) - tg * .20], 2); tube([(c, r) for c, r in zip(q, (.18, .13, .11))], "small", 5, W * 1.05, MATTE, k=15); done("dragonet", .4, .6)

# ------------------------------------------------------------------ into Blender: one object each with its unwrapping, the shade of joints and corners baked, the scene saved
SW = SH = 256; bpy.ops.wm.read_factory_settings(use_empty=True); PNG = os.path.abspath(sys.argv[2])
mat = bpy.data.materials.new("kit"); mat.use_nodes = True; nt = mat.node_tree; bs = nt.nodes["Principled BSDF"]; vc = nt.nodes.new("ShaderNodeVertexColor"); vc.layer_name = "Col"; mx = nt.nodes.new("ShaderNodeMix"); mx.data_type = "RGBA"; mx.blend_type = "MULTIPLY"; mx.inputs[0].default_value = 1
im = nt.nodes.new("ShaderNodeTexImage"); im.image = bpy.data.images.load(PNG); im.interpolation = "Closest"; im.image.pack(); nt.links.new(im.outputs["Color"], mx.inputs[7]); nt.links.new(vc.outputs["Color"], mx.inputs[6]); nt.links.new(mx.outputs[2], bs.inputs["Base Color"])
golden = [unit(V(math.cos(i * 2.39996) * math.sqrt(1 - ((i + .5) / 40) ** 2), math.sin(i * 2.39996) * math.sqrt(1 - ((i + .5) / 40) ** 2), (i + .5) / 40)) for i in range(40)]; lines = []; X = 0
for name, (faces, far, low) in MODELS.items():
    tree = BVHTree.FromPolygons([Vector(p) for f in faces for p in f[0]], [[4 * i + k for k in range(4)] for i in range(len(faces))]); res = []
    for p, uv, c, prt, kind in faces:
        n = unit(np.cross(p[2] - p[0], p[3] - p[1])); mid = sum(p) / 4; shade = []
        for x, col in zip(p, c):
            if kind == GEM or low >= 1: shade.append(col); continue
            t = unit(np.cross(n, V(.31, .87, .39))); b = np.cross(n, t); a_ = x + (mid - x) * .12 + n * .012; hit = 0
            for g in golden: h = tree.ray_cast(Vector(a_), Vector(t * g[0] + b * g[1] + n * g[2]), far); hit += (1 - h[3] / far) if h[0] is not None else 0
            shade.append(col * mix(1, low, min(1, 1.6 * hit / len(golden))))
        res.append((p, uv, shade, prt, kind))
    me = bpy.data.meshes.new(name); me.from_pydata([(x[0], -x[2], x[1]) for f in res for x in f[0]], [], [[4 * i + k for k in range(4)] for i in range(len(res))]); uvl = me.uv_layers.new(name="UVMap"); cl = me.color_attributes.new("Col", "FLOAT_COLOR", "CORNER")
    for i, f in enumerate(res):
        for k in range(4): uvl.data[4 * i + k].uv = (f[1][k][0] / SW, 1 - f[1][k][1] / SH); cl.data[4 * i + k].color = (*f[2][k], 1)
    me.materials.append(mat); ob = bpy.data.objects.new(name, me); bpy.context.collection.objects.link(ob); ob.location.x = X; X += 6; print(name, len(res), end="  ", flush=True)
    raw = b"".join(struct.pack(">12h8h", *(int(round(v * 2000)) for x in f[0] for v in x), *(int(round(v)) for x in f[1] for v in (x[0] * 4096 / SW, x[1] * 4096 / SH))) + bytes(int(round(255 * min(1, max(0, v * .86)))) for x in f[2] for v in x) + bytes((f[3], f[4])) for f in res); s = base64.b64encode(gzip.compress(raw, 9, mtime=0)).decode()
    lines.append(f"    static final Props.Model {name.upper()} = Props.read({len(res)}, 1,\n            " + "\n            + ".join(f'"{s[i:i + 230]}"' for i in range(0, len(s), 230)) + ");")
bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, "dragona_kit.blend"))
open(sys.argv[1], "w", encoding="utf8").write("package com.newuniverse.nusmp.vfx.client.follower.magic;\n\n/** The solid things of the Primordial Dragon's first set of attacks, modelled in Blender: docs/owner/art/follower_rework/primordial_dragon/kit/dragona_kit.py writes this file. Drawn by {@link Props#thing}. */\nfinal class DragonAModels {\n    private DragonAModels() {}\n\n" + "\n".join(lines) + "\n}\n")
