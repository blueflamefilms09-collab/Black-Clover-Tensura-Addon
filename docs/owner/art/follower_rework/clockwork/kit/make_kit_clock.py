"""Models the solid things of the Clockwork Golem's newer attacks in Blender: the steam piston with its fist, vent pipes and pressure gauge, the clock-face ram on wheels, four loose gears, the housing with its running gear train, the clock tower with bell, the wall of locked gears and its winding key.
Unwraps them onto magic_kit_clock.png, bakes the soft shade of joints and corners into the corners' colours, saves kit_clock.blend beside this file and writes ClockAModels.java (drawn by Props.thing).
  <python with bpy> make_kit_clock.py <ClockAModels.java to write> <magic_kit_clock.png>
Blocks, y up, the front looks along +z; the piston's parts point along +y with their upper side at -z. Gears lie in the x y plane round their own middle. The corners of a face: the lower edge first, so Props can cut it at any height. Hull, loft and the baking come from obsidian_juggernaut/kit/make_kit.py."""
import base64, gzip, math, os, struct, sys
import bpy, bmesh, numpy as np
from mathutils import Vector
from mathutils.bvhtree import BVHTree
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE); sys.dont_write_bytecode = True
from paint_kit_clock import AT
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
DARK = W * .62
def gear(n, root, tip, inner, t, spokes, hub, hubt, cell="brass", rim=None, side=None, col=W, sharp=.16, wide=.29, spoke=.11, bend=0., lean=0., cap=None, valley=True):
    """a toothed wheel round z with real teeth: n of them from root to tip, a rim down to inner, spokes to the hub. bend: spokes curved like an S; lean: teeth of a ratchet"""
    rim, side = rim or cell, side or cell; P = lambda r, a, z: V(math.cos(a) * r, math.sin(a) * r, z); s = T / n; EDGE = V(col) * 1.12; foot = root * math.cos(s / 2) / math.cos(s / 2 - wide * s)
    for i in range(n):
        a = i * s; A, D, E, F = a - wide * s, a + (lean - sharp) * s, a + (lean + sharp) * s, a + wide * s; G = a + (1 - wide) * s
        for z in (t, -t):
            o = (lambda f: f) if z > 0 else (lambda f: [f[k] for k in (1, 0, 3, 2)])
            face(o([P(foot, A, z), P(tip, D, z), P(tip, E, z), P(foot, F, z)]), rim, EDGE, tint=.05)                                  # the tooth
            b, c = a - .5 * s, a + .5 * s; face(o([P(inner, b, z), P(root, b, z), P(root, c, z), P(inner, c, z)]), cell, col, tint=.05)
        face([P(tip, D, t), P(tip, D, -t), P(tip, E, -t), P(tip, E, t)], side, EDGE); face([P(foot, A, t), P(foot, A, -t), P(tip, D, -t), P(tip, D, t)], side, DARK * col); face([P(tip, E, t), P(tip, E, -t), P(foot, F, -t), P(foot, F, t)], side, DARK * col)
        if valley: face([P(foot, F, t), P(foot, F, -t), P(foot, G, -t), P(foot, G, t)], side, V(col) * .5)
    m, off = n, -.5 * s
    if inner > hub + .02:
        for j in range(m): b, c = T * j / m + off, T * (j + 1) / m + off; face([P(inner, c, t), P(inner, c, -t), P(inner, b, -t), P(inner, b, t)], side, DARK * col)
    for j in range(spokes):
        a = T * j / spokes; st = [(hub * .9, a), ((hub + inner) / 2, a + bend), (inner * 1.02, a)] if bend else [(hub * .9, a), (inner * 1.02, a)]
        for (r0, a0), (r1, a1) in zip(st, st[1:]):
            c0, c1 = P(r0, a0, 0), P(r1, a1, 0); d = unit(c1 - c0); w = V(-d[1], d[0], 0) * spoke; w1 = w * .8; z = V(0, 0, t * .7)
            for f in ([c0 - w + z, c1 - w1 + z, c1 + w1 + z, c0 + w + z], [c1 - w1 - z, c0 - w - z, c0 + w - z, c1 + w1 - z]): face(f, cell, V(col) * .92)
            for f in ([c0 - w - z, c1 - w1 - z, c1 - w1 + z, c0 - w + z], [c1 + w1 - z, c0 + w - z, c0 + w + z, c1 + w1 + z]): face(f, side, DARK * col)
    with at(m=rot("x", 90)): turned([(hub, -hubt), (hub, hubt)], 8, side, V(col) * .8, cap=(cap or cell, cap or cell))
def lower():
    for i, (p, uv, c, a, k) in enumerate(Q): s = max(range(4), key=lambda s: p[(s + 2) % 4][1] + p[(s + 3) % 4][1] - p[s][1] - p[(s + 1) % 4][1]); o = [(s + j) % 4 for j in range(4)]; Q[i] = ([p[j] for j in o], [uv[j] for j in o], [c[j] for j in o], a, k)
def done(name, far=.4, low=.6): global part; lower(); MODELS[name] = (list(Q), far, low); Q.clear(); part = 0
def hand(l, w, cell="iron", col=W, z=.03):
    """a clock hand from the middle upwards, with a leaf point and a ring near its end"""
    out = [(-w, -.18 * l), (w, -.18 * l), (w * .8, .62 * l), (w * 2.1, .74 * l), (0, l), (-w * 2.1, .74 * l), (-w * .8, .62 * l)]
    for s in (1, -1):
        for f in ((0, 1, 2, 6), (6, 2, 3, 5), (5, 3, 4, 4)): f = f if s > 0 else f[::-1]; face([V(*out[i], z * s) for i in f], cell, col)
    for i in range(7): a, b = out[i], out[(i + 1) % 7]; face([V(*a, z), V(*a, -z), V(*b, -z), V(*b, z)], cell, DARK * col)
def bow(w, h, r, cell, col=W, sides=5):
    """the two loops of a winding key, over y 0"""
    for s in (1, -1): p = [(V(s * (.10 * w + .52 * w * (1 - math.cos(g)) * .95), .5 * h + .5 * h * math.sin(g), 0), r) for g in np.linspace(-2.6 + 2.6, T, 9)[:-1]]; ring = path([(V(s * (.52 * w - .50 * w * math.cos(g)), .5 * h + .5 * h * math.sin(g), 0), r) for g in np.linspace(0, T, 9)], sides); ring[-1] = ring[0]; loft(ring, cell, col, caps=(False, False))

# ================================================================== PISTON PUNCH: barrel, two rods, the fist, the valve wheel
turned([(.24, -.10), (.44, .02), (.50, .06), (.50, .20)], 12, ["iron", "iron", "band"], cap=("iron", None))
turned([(.45, .20), (.45, 1.42)], 12, "copper"); turned([(.45, .70), (.485, .72), (.485, .84), (.45, .86)], 12, "hoop")
turned([(.52, 1.40), (.52, 1.58), (.46, 1.70), (.27, 1.70), (.27, 1.5)], 12, ["band", "brass", "brass", "dark"], cap=("brass", None))
for a in (45, 135, 225, 315):                                    # four bolts hold the end plates together
    with at(m=rot("y", a)): box(.50, .59, .10, 1.52, -.045, .045, "steel", faces="XzZxyY")
for s in (1, -1):                                                # a sight glass on either side, amber behind it, and a steam pipe with its mouth looking back
    with at(m=rot("y", 90 - 90 * s)): box(.42, .485, .92, 1.34, -.10, .10, "brass", faces="XzZyY"); face([(.49, .96, .06), (.49, .96, -.06), (.49, 1.30, -.06), (.49, 1.30, .06)], "amber", W, GEM)
    loft(path([((s * .42, .45, 0), .10), ((s * .62, .45, 0), .10), ((s * .70, .36, 0), .10), ((s * .72, .12, 0), .10), ((s * .74, -.06, 0), .15)], 6), "copper", caps=(False, True)); 
with at(0, .52, -.42, rot("x", -90)): turned([(.10, 0), (.10, .14), (.05, .16), (.05, .34)], 6, ["brass", "brass", "steel"])
done("barrel", .35, .6)
turned([(.205, -1.75), (.205, 0), (.255, .02), (.255, .14), (.16, .15)], 8, ["steel", "band", "band", "steel"], [W * 1.05, W, W, W], cap=(None, "steel")); done("rod", .3, .8)
turned([(.145, -1.9), (.145, .10)], 8, "rib", W * 1.05, wrap=6); done("rodthin", .3, .8)
# the fist: a cuff, the palm, four fingers in three plated joints, steel knuckles, the thumb across
turned([(.24, -.42), (.34, -.40), (.42, -.18), (.42, -.04)], 10, ["iron", "iron", "band"], cap=("iron", "iron"))
hull([(x, y, z) for x, y, z in ((-.52, .05, -.34), (.52, .05, -.34), (-.40, -.10, -.26), (.40, -.10, -.26), (-.58, .50, -.40), (.58, .50, -.40), (-.56, .50, .20), (.56, .50, .20), (-.42, -.08, .26), (.42, -.08, .26))], "plate", W * 1.0, k=30)
for i in range(4):
    x, w, dy = -.435 + .29 * i, .118, (-.06, .02, .03, -.05)[i]; c = "brass"
    hull([(x + a, y + dy, z) for a in (-w, w) for y, z in ((.44, -.44), (.44, -.02), (.92, -.42), (1.04, -.28), (1.06, -.02))], c, W * (1.0, 1.05, .97, 1.04)[i])                       # knuckle to first joint
    hull([(x + a * .94, y + dy, z) for a in (-w, w) for y, z in ((.72, .01), (1.05, .01), (1.05, .28), (.96, .38), (.72, .36))], c, W * (.92, .97, .9, .96)[i])                          # folded down
    hull([(x + a * .88, y + dy, z) for a in (-w, w) for y, z in ((.38, .18), (.71, .16), (.71, .40), (.40, .44))], "copper", W * .95)                                                      # folded back into the palm
    hull([(x, 1.17 + dy, -.18), *((x + a * .8, 1.0 + dy, z) for a in (-w, w) for z in (-.32, -.05)), *((x + a * .5, 1.12 + dy, z) for a in (-w, w) for z in (-.24, -.12))], "steel", W * 1.05)      # a steel stud on the knuckle
hull([(.52, .10, -.10), (.74, .14, -.02), (.52, .12, .22), (.72, .18, .26), (.52, .50, .02), (.72, .56, .06), (.52, .56, .36), (.70, .58, .40)], "brass", W * .95); hull([(.68, .50, .22), (.70, .72, .22), (.62, .52, .50), (.62, .74, .52), (.10, .56, .42), (.10, .76, .42), (.12, .58, .58), (.12, .76, .58)], "brass", W * 1.02)
with at(0, .20, -.40, rot("x", -90)): turned([(.20, 0), (.20, .05), (.12, .06)], 8, "brass", cap=(None, "amber"))
done("fist", .4, .55)
ring = [[V(math.cos(T * j / 10) * r, math.sin(T * j / 10) * r, z) for r, z in ((.24, 0), (.29, .045), (.34, 0), (.29, -.045))] for j in range(11)]; ring[-1] = ring[0]; loft(ring, "crimson", W * 1.1, caps=(False, False))
for j in range(4): a = T * j / 4; d, w = V(math.cos(a), math.sin(a), 0), V(-math.sin(a), math.cos(a), 0) * .035; hull([d * r + w * e + V(0, 0, z) for r in (.04, .26) for e in (1, -1) for z in (.025, -.025)], "steel")
with at(m=rot("x", 90)): turned([(.075, -.06), (.075, .06)], 6, "brass", cap=("brass", "brass"))
done("wheel", .2, .7)

# ================================================================== STEAM VENT BURST: a vent on its riser (mouth to +z), its flap (hinge at 0), the gauge on its stem and the needle
turned([(.35, 0), (.35, .12), (.19, .15), (.19, .74)], 8, ["band", "brass", "copper"])
loft(path([((0, .72, 0), .19), ((0, .94, .03), .19), ((0, 1.10, .15), .19), ((0, 1.16, .32), .19)], 8), "copper", caps=(False, False))
with at(0, 1.16, .30, rot("x", 90)): turned([(.25, .0), (.25, .08), (.21, .10), (.40, .50), (.43, .52), (.43, .60), (.37, .60), (.20, .28)], 8, ["hoop", "brass", "brass", "brass", "band", "brass", "dark"], cap=(None, "dark"))
box(-.10, .10, 1.52, 1.62, .78, .90, "iron"); done("vent", .3, .6)
pts = [V(math.cos(T * (j + .5) / 8) * .43, -.42 + math.sin(T * (j + .5) / 8) * .43, 0) for j in range(8)]; disc([p + V(0, 0, .05) for p in pts], "plate"); disc([p for p in pts[::-1]], "iron")
for j in range(8): a, b = pts[j], pts[(j + 1) % 8]; face([a + V(0, 0, .05), a, b, b + V(0, 0, .05)], "brass")
box(-.08, .08, -.12, .05, -.02, .09, "iron"); done("flap", .2, .8)
turned([(.26, 0), (.26, .08), (.09, .12), (.09, 1.35), (.15, 1.36), (.15, 1.46)], 8, ["band", "brass", "copper", "brass", "hoop"])
with at(0, 2.0, 0, rot("x", 90)): turned([(.52, -.13), (.62, -.10), (.62, .10), (.52, .13)], 14, ["brass", "band", "brass"], W)
for s in (1, -1):
    with at(0, 2.0, 0, rot("y", 90 - 90 * s)): disc([V(math.cos(T * j / 14) * .53, math.sin(T * j / 14) * .53, .115) for j in range(14)], "gauge", W * 1.05, MATTE)
turned([(.10, 2.60), (.14, 2.66), (.05, 2.80)], 6, "brass", cap=(None, "brass")); done("gauge", .3, .75)
for s in (1, -1): z = .16 * s; f = [V(-.035, -.10, z), V(.035, -.10, z), V(.008, .42, z), V(-.008, .42, z)]; quad(f if s > 0 else [f[i] for i in (1, 0, 3, 2)], fit("dark", [(0, 0), (1, 0), (1, 8), (0, 8)], (.5, .5)), W, MATTE); box(-.06, .06, -.06, .06, min(z, z * .7), max(z, z * .7), "brass", faces="xXyYzZ")
done("needle", .1, 1)

# ================================================================== CLOCK-FACE RAM: the great dial with the bronze ram's head, on its cart; a wheel; the two hands
C = 1.52
with at(0, C, 0, rot("x", 90)): turned([(1.20, -.16), (1.32, -.12), (1.32, .12), (1.20, .17), (1.10, .11)], 20, ["brass", "band", "brass", "brass"], wrap=12)
with at(0, C, 0): disc([V(math.cos(T * j / 20) * 1.12, math.sin(T * j / 20) * 1.12, .11) for j in range(20)], "dial", W, MATTE); disc([V(-math.cos(T * j / 20) * 1.21, math.sin(T * j / 20) * 1.21, -.16) for j in range(20)], "wood", W * 1.1, MATTE)
for i in range(12):                                             # short stout teeth round it, as on its shield
    a = T * i / 12 + T / 24
    with at(0, C, 0, rot("z", math.degrees(a))): hull([(r, y, z) for r, q in ((1.30, .15), (1.47, .10)) for y in (-q, q) for z in (-.10, .10)], "copper", W * 1.05, out=(-1, 0, 0))
# the head: brow, muzzle, lips, ears, amber eyes, two horns that curl back, down and forward again
with at(0, C, .10, np.eye(3) * 1.3):
    hull([(x * s, y, z - .10) for s in (1, -1) for x, y, z in ((.30, .36, .10), (.34, .08, .10), (.24, -.22, .10), (.25, .44, .38), (.33, .14, .52), (.25, -.18, .50), (.17, .36, .66), (.20, .12, .82))], "bronze", W * 1.18)
    hull([(x * s, y, z - .10) for s in (1, -1) for x, y, z in ((.22, .20, .62), (.25, -.10, .55), (.15, .06, 1.12), (.19, -.14, 1.16), (.16, -.30, 1.12), (.20, -.30, .60), (.10, .02, 1.22), (.12, -.20, 1.24))], "bronze", W * 1.35); hull([(x * s, y, z - .10) for s in (1, -1) for x, y, z in ((.15, -.32, .62), (.11, -.31, 1.10), (.10, -.42, 1.02), (.12, -.44, .66))], "copper", W * .85)
    hull([(x, y, z - .10) for x in (-.07, .07) for y, z in ((.46, .36), (.50, .44), (.38, .70), (.12, .86), (.08, .82))], "brass", W * 1.1)
    for s in (1, -1):
        hull([(s * x, y, z - .10) for x, y, z in ((.20, .17, .775), (.335, .14, .58), (.20, .06, .80), (.345, .04, .60), (.27, .10, .76))], "amber", W, GEM)
        hull([(s * x, y, z - .10) for x, y, z in ((.04, -.04, 1.22), (.12, -.01, 1.19), (.05, -.12, 1.25), (.12, -.10, 1.24), (.08, -.07, 1.10))], "dark", W, MATTE)
        rows = []
        for i in range(10): u = i / 9; g = -.35 + 5.2 * u; r = .46 - .17 * u; rows.append(((s * (.24 + .10 * min(1, u * 3) +   .62 * u ** 1.2), .30 + r * math.sin(1.9 - g) - .10, .24 + r * math.cos(1.9 - g) - .12), .185 * (1 - u) ** .7 + .025))
        loft(path(rows, 6), "horn", V(.62, .50, .46), k=22); hull([(s * x, y, z - .10) for x, y, z in ((.32, .06, .30), (.32, -.06, .36), (.62, -.14, .34), (.30, .06, .42), (.52, -.04, .42), (.50, -.18, .38))], "bronze", W * .9)
for s in (1, -1):
    box(s * 1.13 - .09, s * 1.13 + .09, .50, .70, -1.55, .24, "wood", W * 1.1); hull([(s * 1.13 + x, y, z) for x in (-.07, .07) for y, z in ((.68, -1.30), (.68, -1.10), (2.05, -.18), (1.88, -.18))], "wood", W * 1.05); box(s * 1.13 - .12, s * 1.13 + .12, .46, .74, .18, .32, "iron"); box(s * 1.13 - .11, s * 1.13 + .11, .47, .73, -.62, -.42, "belt")
box(-1.38, 1.38, .46, .58, -.96, -.84, "iron"); box(-1.05, 1.05, .50, .68, -1.36, -1.20, "wood"); box(-1.05, 1.05, 1.10, 1.24, -.98, -.86, "wood"); box(-1.38, 1.38, .46, .58, -.16, -.04, "iron"); box(-1.05, 1.05, 1.62, 1.76, -.38, -.18, "wood")
done("ram", .45, .55)
with at(m=rot("y", 90)):
    with at(m=rot("x", 90)): turned([(.42, -.09), (.52, -.09), (.52, .09), (.42, .09), (.42, -.09)], 12, ["wood", "belt", "wood", "iron"], W * 1.1, wrap=8)
    for j in range(6): a = T * j / 6; d, w = V(math.cos(a), math.sin(a), 0), V(-math.sin(a), math.cos(a), 0) * .05; hull([d * r + w * e + V(0, 0, z) for r in (.08, .43) for e in (1, -1) for z in (.05, -.05)], "wood", W * 1.15)
    with at(m=rot("x", 90)): turned([(.13, -.15), (.13, .15)], 8, "brass", cap=("brass", "brass"))
done("cartwheel", .25, .7)
hand(1.02, .045); done("minute", .1, 1); hand(.74, .062); done("hour", .1, 1)

# ================================================================== GEAR BARRAGE: four loose gears, each another kind
gear(12, .50, .65, .36, .11, 5, .13, .17, "brass", rim="tooth", side="brass", spoke=.06); done("gear_a", .2, .7)
gear(8, .40, .60, .26, .14, 4, .15, .19, "steel", side="iron", spoke=.12, cap="copper", wide=.32, sharp=.19); done("gear_b", .2, .7)
gear(10, .46, .60, .34, .10, 4, .14, .15, "copper", side="copper", spoke=.055, bend=.38, cap="brass"); done("gear_c", .2, .7)
gear(14, .50, .62, .30, .07, 3, .14, .10, "iron", side="iron", spoke=.10, col=W * 1.5)
with at(0, 0, .15): gear(7, .20, .31, .11, .085, 0, .12, .12, "brass", rim="tooth", wide=.32)
done("gear_d", .2, .7)

# ================================================================== OVERCLOCK: the housing (back plate, two doors), the running train, the key for an ally
def panel(w, h, arch):
    """a frame of the housing with a round head; open, so that the train is seen from behind too"""
    pts = [(-w, 0), (w, 0), (w, h)] + [(math.cos(g) * w, h + math.sin(g) * arch) for g in np.linspace(0, math.pi, 9)[1:-1]] + [(-w, h)]
    n = len(pts)
    for i in range(n):
        a, b = V(*pts[i], 0), V(*pts[(i + 1) % n], 0); d = unit(b - a); o = V(d[1], -d[0], 0); q = .07; e = .12
        for f in ([a + o * q + V(0, 0, e), a + o * q - V(0, 0, e), b + o * q - V(0, 0, e), b + o * q + V(0, 0, e)], [a - o * q + V(0, 0, e), a + o * q + V(0, 0, e), b + o * q + V(0, 0, e), b - o * q + V(0, 0, e)], [a + o * q - V(0, 0, e), a - o * q - V(0, 0, e), b - o * q - V(0, 0, e), b + o * q - V(0, 0, e)], [a - o * q - V(0, 0, e), a - o * q + V(0, 0, e), b - o * q + V(0, 0, e), b - o * q - V(0, 0, e)]): face(f, "brass", W * 1.05)
panel(1.30, 2.0, 1.15); [hull([(x, y + d, z) for x, y in ((-1.28, .75), (1.28, .75)) for d in (-.06, .06) for z in (.17 * s - .03, .17 * s + .03)], 'wood', W * 1.2, MATTE) for s in (-1,)]; [hull([(x * q, y + d, -.17 + z) for x, y in ((1.28, 2.45), (.10, .75)) for d in (-.07, .07) for z in (-.03, .03)], 'brass', W * .9) for q in (1, -1)]; [box(s * 1.30 - .13, s * 1.30 + .13, -.02, .16, -.17, .17, "iron") for s in (1, -1)]; hull([(x, y, z) for x in (-.09, .09) for y, z in ((3.10, -.08), (3.10, .08), (3.45, 0))], "brass"); done("housing", .3, .6)
with at(.62, 0, 0): panel(.62, 1.75, .55); box(-.60, .60, .62, .74, -.14, -.08, 'wood', W * 1.2); box(-.60, .60, 1.62, 1.74, -.14, -.08, 'brass')
done("door", .3, .6)
gear(18, .84, .98, .66, .08, 6, .18, .15, "brass", rim="tooth", side="brass", spoke=.07); done("great", .25, .7)
gear(9, .40, .54, .24, .08, 3, .13, .14, "copper", side="copper", spoke=.06, cap="brass"); done("pinion", .2, .7)
gear(12, .40, .56, .30, .05, 4, .09, .12, "steel", side="steel", spoke=.045, sharp=.05, lean=.34, wide=.34); done("escape", .2, .75)
hull([(x, y, z) for x in (-.07, .07) for y in (-.07, .30) for z in (-.05, .05)], "brass", W * 1.1); [loft(path([((0, .02, 0), .07), ((s * .26, .02, 0), .06), ((s * .43, -.12, 0), .05), ((s * .43, -.27, 0), .035)], 4), "crimson", W * 1.1) for s in (1, -1)]; done("anchor", .15, .8)
with at(m=rot("x", 90)): turned([(.46, -.045), (.54, -.045), (.54, .045), (.46, .045), (.46, -.045)], 14, ["brass", "tooth", "brass", "brass"], W * 1.1, wrap=6)
for j in range(3): a = T * j / 3; d, w = V(math.cos(a), math.sin(a), 0), V(-math.sin(a), math.cos(a), 0) * .035; hull([d * r + w * e + V(0, 0, z) for r in (.03, .47) for e in (1, -1) for z in (.03, -.03)], "steel")
for j in range(6): a = T * (j + .5) / 6; hull([V(math.cos(a) * r, math.sin(a) * r, 0) + V(-math.sin(a), math.cos(a), 0) * e * .035 + V(0, 0, z) for r in (.53, .60) for e in (1, -1) for z in (.03, -.03)], "copper")
S_ = [(lambda g, r: V(math.cos(g) * r, math.sin(g) * r, .10))(T * 2.6 * i / 26, .06 + .30 * i / 26) for i in range(27)]
for a, b in zip(S_, S_[1:]):
    o = unit(a * (1, 1, 0)) * .017
    for s in (1, -1): f = [a - o, a + o, b + o, b - o]; quad([p + V(0, 0, .02 * s) for p in (f if s > 0 else f[::-1])], fit("steel", [(0, 0), (1, 0), (1, 1), (0, 1)], (R.rand(), R.rand())), W * 1.2, METAL)
done("balance", .15, .8)
turned([(.05, 0), (.05, .36)], 6, "steel"); turned([(.085, .34), (.085, .42)], 6, "brass", cap=("brass", "brass"))
with at(0, .40, 0): bow(.40, .42, .05, "brass", W * 1.1, 3)
done("key", .15, .8)

# ================================================================== TITAN'S DESCENT: the clock tower, 14 high; its bell; a stone that breaks off
def square(r0, y0, r1, y1, cell, col=W, kind=MATTE, k=19., cut=1):
    """four sides of a square body from half width r0 to r1, cut into lengths so that the picture stays fine"""
    for q in range(4):
        with at(m=rot("y", 90 * q)):
            for i in range(cut): f = lambda u, y, r: V(-r + 2 * r * u, y, r); face([f(i / cut, y0, r0), f((i + 1) / cut, y0, r0), f((i + 1) / cut, y1, r1), f(i / cut, y1, r1)], cell, col, kind, k)
def lid(r, y, cell, col=W, up=True): f = [V(-r, y, r), V(r, y, r), V(r, y, -r), V(-r, y, -r)]; face(f if up else f[::-1], cell, col, MATTE, 12.)
square(2.15, 0, 2.15, .55, "slate", W * .95, cut=2); square(2.15, .55, 1.72, .85, "slate", W * 1.1, cut=2); lid(2.15, 0, "stone", W * .6, False)
square(1.60, .85, 1.60, 3.4, "brick", W * 1.05, cut=2); square(1.60, 3.4, 1.80, 3.5, "wood"); square(1.80, 3.5, 1.80, 3.82, "belt", W * 1.1, METAL, 16, 2); square(1.80, 3.82, 1.52, 3.95, "slate")
square(1.50, 3.95, 1.50, 7.0, "wood", W * 1.1, cut=2); square(1.50, 7.0, 1.95, 7.18, "brass", W, METAL); square(1.95, 7.18, 1.95, 7.5, "band", W, METAL, 16, 2); lid(1.95, 7.5, "slate", W * .8)
for q in range(4):
    with at(m=rot("y", 90 * q)):
        P = lambda x, y, z: V(x, y, z); pic([P(-1.22, 4.22, 1.66), P(1.22, 4.22, 1.66), P(1.22, 6.66, 1.66), P(-1.22, 6.66, 1.66)], "dial", W, MATTE)
        with at(0, 5.44, 1.5, rot("x", 90)): turned([(1.36, 0), (1.36, .22), (1.18, .22), (1.18, .16)], 16, ["brass", "tooth", "brass"], wrap=8)
        if q == 0: pic([P(-.62, .85, 1.66), P(.62, .85, 1.66), P(.62, 2.75, 1.66), P(-.62, 2.75, 1.66)], "door", W, MATTE)
        else: [pic([P(x - .36, 1.5, 1.65), P(x + .36, 1.5, 1.65), P(x + .36, 2.7, 1.65), P(x - .36, 2.7, 1.65)], "window", W, GEM) for x in (-.62, .62)]
        with at(1.72, 0, 1.72, rot("y", 45)): hull([(x, y, z) for x in (-.34, .34) for y, z in ((0, .62), (0, -.5), (1.5, .52), (2.3, .22), (3.2, -.12), (3.2, -.5), (1.5, -.5))], "stone", W * 1.05, MATTE, k=18, out=(0, -1, 0))      # a buttress on the corner
        box(1.34, 1.62, 3.95, 7.0, 1.34, 1.62, "copper", W * 1.02, "xXzZ", k=12)                                                                    # a copper post on the corner of the clock storey
        box(1.18, 1.66, 7.5, 9.2, 1.18, 1.66, "brick", W * 1.1, "xXzZ", MATTE, 18)                                                                   # the open belfry: four piers and pointed arches
        for s in (1, -1): f = [P(s * 1.18, 8.45, 1.5), P(s * .0, 9.2, 1.5), P(s * 1.18, 9.2, 1.5)]; f = [f[0], f[2], f[2], f[1]] if s > 0 else [f[2], f[0], f[1], f[1]]; face([P(s * 1.18, 8.35, 1.5), P(s * 1.18, 9.2, 1.5), P(0, 9.2, 1.5), P(s * .62, 8.82, 1.5)][:: s], "brick", W * 1.05, MATTE, 18); face([P(s * 1.18, 8.35, 1.3), P(s * 1.18, 9.2, 1.3), P(0, 9.2, 1.3), P(s * .62, 8.82, 1.3)][:: -s], "brick", W * .8, MATTE, 18)
        box(-1.2, 1.2, 7.5, 7.82, 1.44, 1.54, "brass", W * .95, "YzZ", k=14)
        with at(1.72, 9.45, 1.72): hull([(x, 0, z) for x in (-.17, .17) for z in (-.17, .17)] + [(0, 1.15, 0)], "brass", W * 1.08)
square(1.66, 9.2, 2.02, 9.3, "brass", W, METAL); square(2.02, 9.3, 2.02, 9.48, "band", W, METAL, 16, 2); lid(1.7, 9.21, "wood", W * .7, False)
square(1.98, 9.48, 1.18, 10.9, "roof", W * 1.05, k=22, cut=2); square(1.18, 10.9, .16, 13.1, "roof", W * 1.12, k=19, cut=2)
for q in range(4):                                              # a small gable with a lit window on every slope
    with at(m=rot("y", 90 * q)): pic([V(-.30, 9.75, 1.98), V(.30, 9.75, 1.98), V(.30, 10.6, 1.98), V(-.30, 10.6, 1.98)], "window", W, GEM); hull([(x, y, z) for x, y, z in ((-.42, 10.5, 2.06), (.42, 10.5, 2.06), (0, 11.05, 2.06), (-.42, 10.5, 1.3), (.42, 10.5, 1.3), (0, 11.05, 1.1))], "roof", W * 1.15, MATTE); [box(min(x, x * 1.35), max(x, x * 1.35), 9.6, 10.55, 1.4, 2.0, "copper", W, "xXZ", k=12) for x in (-.30, .30)]
turned([(.20, 13.05), (.26, 13.15), (.10, 13.3), (.22, 13.5), (.10, 13.7), (.02, 14.5)], 6, "brass", W * 1.1); done("tower", .9, .5)
turned([(.62, 0), (.54, .10), (.42, .35), (.36, .70), (.22, .86), (.07, .90), (.07, 1.10)], 12, ["band", "brass", "brass", "brass", "brass", "iron"], W * 1.05, cap=("dark", None)); turned([(.10, -.18), (.13, -.06), (.05, .05)], 6, "iron", cap=("iron", None)); done("bell", .3, .7)
G = np.random.RandomState(3)
for v in range(2): hull([V(x, y, z) * G.uniform(.75, 1.2, 3) for x in (-.3, .3) for y in (-.2, .2) for z in (-.24, .24)] + [V(.1, .3, .05)], ("slate", "brick")[v], W * 1.08, MATTE, k=20); done(f"rubble{v}", .2, .9)

# ================================================================== WINDING WALL: two sizes of great gears that mesh (12 and 8 teeth, radii 3 to 2), the wedge that locks them, the great key
gear(12, 1.08, 1.33, .80, .16, 6, .27, .24, "brass", rim="tooth", side="copper", spoke=.10, wide=.30, sharp=.15, cap="plate"); done("wall_big", .35, .65)
gear(8, .68, .92, .46, .16, 4, .22, .24, "steel", side="iron", spoke=.10, wide=.30, sharp=.15, cap="copper"); done("wall_small", .3, .65)
turned([(.10, 0), (.10, .95), (.20, .97), (.20, 1.12)], 8, ["steel", "brass", "band"], cap=(None, "brass")); box(-.26, .26, .30, .42, -.05, .05, "brass")
with at(0, 1.08, 0): bow(1.0, .95, .10, "brass", W * 1.12, 6); hull([(x, y, z) for x, y, z in ((0, .02, 0), (0, .85, 0), (.13, .42, 0), (-.13, .42, 0), (0, .42, .12), (0, .42, -.12))], "crimson", W * 1.15, GEM)
done("bigkey", .3, .75)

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
bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, "kit_clock.blend"))
open(sys.argv[1], "w", encoding="utf8").write("package com.newuniverse.nusmp.vfx.client.follower.magic;\n\n/** The Clockwork Golem's solid things for its newer attacks, modelled in Blender: docs/owner/art/follower_rework/clockwork/kit/make_kit_clock.py writes this file. Drawn by {@link Props#thing}. */\nfinal class ClockAModels {\n    private ClockAModels() {}\n\n" + "\n".join(lines) + "\n}\n")
