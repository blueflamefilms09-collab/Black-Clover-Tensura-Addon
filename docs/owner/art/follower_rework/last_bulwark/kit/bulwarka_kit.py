"""Models the solid things of the Last Bulwark's first nine newer attacks in Blender: the double gate in its piece of broken wall, the war standard with its cloth, the panels of the Sigil Wall, paving stones and boulders, the ram, the lance with seven field signs, the trebuchet with the maul head, the scales, crown and lantern of the Rampart, the weapons of Retaliation Pulse.
Unwraps them onto magic_kit_bulwarka.png, bakes the soft shade of joints and corners into the corners' colours, saves bulwarka_kit.blend beside this file and writes BulwarkAModels.java.
  <python with bpy> bulwarka_kit.py <BulwarkAModels.java to write> <magic_kit_bulwarka.png>
Blocks, y up, the front looks along +z. The tools at the top (hull, loft, baking) come from eclipse_queen/kit/eclipsea_kit.py; every model is new."""
import base64, gzip, math, os, struct, sys
import bpy, bmesh, numpy as np
from mathutils import Vector
from mathutils.bvhtree import BVHTree
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE); sys.dont_write_bytecode = True
from bulwarka_paint import AT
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

# ------------------------------------------------------------------ his masonry and his iron
def cut(w, h, d, cell=None, col=None, faces="xXyYzZ"):
    """one cut stone round the place we stand at: every face has the whole picture of a stone"""
    cell = cell or ("blk1", "blk2", "blk1", "blk2", "mblk")[R.randint(5)]; c = W * R.uniform(.88, 1.12) if col is None else col; w, h, d = w / 2, h / 2, d / 2
    F = {"Z": ((-w, -h, d), (w, -h, d), (w, h, d), (-w, h, d)), "z": ((w, -h, -d), (-w, -h, -d), (-w, h, -d), (w, h, -d)), "X": ((w, -h, d), (w, -h, -d), (w, h, -d), (w, h, d)), "x": ((-w, -h, -d), (-w, -h, d), (-w, h, d), (-w, h, -d)), "Y": ((-w, h, d), (w, h, d), (w, h, -d), (-w, h, -d)), "y": ((-w, -h, -d), (w, -h, -d), (w, -h, d), (-w, -h, d))}
    for f in faces: a = R.randint(2); pic([V(x) for x in F[f]], "mblk" if f == "Y" and cell == "mblk" else cell, c, MATTE, u0=a, u1=1 - a)
def stone(x, y, z, w, h, d, yaw=0., cell=None, col=None, faces="xXyYzZ"):
    with at(x, y, z, rot("y", yaw)): cut(w, h, d, cell, col, faces)
def rivet(x, y, z, r=.05, s=1, cell="ironp", col=W * 1.7): hull([(x - r, y - r, z), (x + r, y - r, z), (x + r, y + r, z), (x - r, y + r, z), (x, y, z + s * r * 1.1)], cell, col, METAL | FINE, out=(0, 0, -s))
def tube(rows, r, cell, sides=6, col=W, caps=(True, True)): loft(path([(p, r) for p in rows], sides), cell, col, METAL, caps=caps)
def hoop(R_, r, n, cell, col=W, axis="z", a0=0., a1=360., x=0., y=0.):
    """a round bar bent to a ring, four sided"""
    f = lambda a, q, w: V(x + math.cos(math.radians(a)) * (R_ + q), y + math.sin(math.radians(a)) * (R_ + q), w) if axis == "z" else V(math.cos(math.radians(a)) * (R_ + q), w, math.sin(math.radians(a)) * (R_ + q)); S = [(0, -r), (r, 0), (0, r), (-r, 0)]
    for i in range(n):
        a, b = a0 + (a1 - a0) * i / n, a0 + (a1 - a0) * (i + 1) / n
        for j in range(4): p = [f(a, *S[j][::-1]), f(b, *S[j][::-1]), f(b, *S[(j + 1) % 4][::-1]), f(a, *S[(j + 1) % 4][::-1])]; m = sum(p) / 4; g = f((a + b) / 2, 0, 0); n_ = np.cross(p[2] - p[0], p[3] - p[1]); face(p if n_ @ (m - g) > 0 else p[::-1], cell, col)

# ================================================================== GATE SLAM: a leaf of the double gate (hinge at x 0, meets its fellow at x 2.2; front and back alike, so the other leaf is this one turned half round), the broken wall it hangs in, the ring knocker, the bar
top = lambda x: 2.75 + 1.15 * math.sin(math.radians(90 * x / 2.2)) ** .9
for i in range(5):                                                 # five oak planks, none as thick as the next
    x0, x1 = .06 + .428 * i, .06 + .428 * (i + 1) - .018; z = .105 + .02 * (i % 2); a, b = top(x0), top(x1); y0 = .08 + .05 * (i % 2); c = W * (1.05 + .12 * (i % 3 - 1))
    for s in (1, -1): p = [V(x0, y0, z * s), V(x1, y0, z * s), V(x1, b, z * s), V(x0, a, z * s)]; X = i * 9.; q = [(X + .3 + 11 * (v[0] - x0) / .41 % 40, 96 + 63.5 - 61 * v[1] / 4) for v in p]; o = (0, 1, 2, 3) if s > 0 else (1, 0, 3, 2); quad([p[j] for j in o], [q[j] for j in o], c, MATTE)
    face([V(x0, a, z), V(x1, b, z), V(x1, b, -z), V(x0, a, -z)], "planks", W * 1.25, MATTE)
    if i == 4: face([V(x1, y0, z), V(x1, y0, -z), V(x1, b, -z), V(x1, b, z)], "planks", W * .8, MATTE)
    face([V(x0, y0, -z), V(x1, y0, -z), V(x1, y0, z), V(x0, y0, z)], "planks", W * .6, MATTE)
for y, l in ((.62, 1.62), (1.72, 1.86), (2.66, 1.62)):                 # the straps: from the hinge to a spear head, three rivets each
    for s in (1, -1):
        z = .16 * s; o = [V(-.02, y - .13, z), V(l, y - .11, z), V(l, y + .11, z), V(-.02, y + .13, z)]; pic(o if s > 0 else [o[1], o[0], o[3], o[2]], "strap", W * 1.35, u1=.9)
        h = [V(l, y - .24, z), V(l + .32, y, z), V(l, y + .24, z), V(l - .10, y, z)]; face(h if s > 0 else h[::-1], "ironp", W * 1.5)
        face([V(-.02, y + .13, .16), V(l, y + .11, .16), V(l, y + .11, .10), V(-.02, y + .13, .10)] if s > 0 else [V(l, y + .11, -.16), V(-.02, y + .13, -.16), V(-.02, y + .13, -.10), V(l, y + .11, -.10)], "ironp", W * 1.9)
        for x in (.45, .98, 1.5): rivet(x, y, z, .055, s)
    turned_ = [(0, y - .17), (0, y + .17)]; tube([(-.02, y - .19, 0), (-.02, y + .19, 0)], .14, "iron", 6, W * 1.4)
E_ = [(x, top(x)) for x in (.06, .55, 1.1, 1.65, 2.2)]             # an iron hem along the arch, and a shoe at the foot
for (xa, ya), (xb, yb) in zip(E_, E_[1:]):
    for s in (1, -1): p = [V(xa, ya - .17, .15 * s), V(xb, yb - .17, .15 * s), V(xb, yb + .04, .15 * s), V(xa, ya + .04, .15 * s)]; face(p if s > 0 else [p[1], p[0], p[3], p[2]], "ironp", W * 1.35)
    face([V(xa, ya + .04, .15), V(xb, yb + .04, .15), V(xb, yb + .04, -.15), V(xa, ya + .04, -.15)], "iron", W * 1.8)
box(.04, 2.19, .02, .24, -.16, .16, "strap", W * 1.3, "zZYX")
for s in (1, -1): box(1.35, 1.52, .98, 1.40, .15 * s, .15 * s + .20 * s if s > 0 else .15 * s, "iron", W * 1.6, "xXyZ") if s > 0 else box(1.35, 1.52, .98, 1.40, -.35, -.15, "iron", W * 1.6, "xXyz")      # the hooks for the bar
done("gateleaf", .35, .6)
R = np.random.RandomState(11); y = -.35                                # broken wall: it hangs on x 0 and runs out to -x in torn courses
for i, (l, h) in enumerate(((1.35, .62), (1.05, .58), (1.22, .60), (.78, .58), (1.02, .56), (.62, .54), (.80, .44))):
    y += h / 2; a = l * (.62 if i % 2 else .45)
    if l > .7: stone(-a / 2, y, 0, a - .02, h - .02, .82, R.uniform(-1.5, 1.5)); stone(-a - (l - a) / 2, y - .02, R.uniform(-.05, .05), l - a - .02, h - .05, .72, R.uniform(-5, 5))
    else: stone(-l / 2, y, 0, l, h - .02, .80, R.uniform(-3, 3))
    y += h / 2
hull([(-.62, y - .05, -.3), (-.05, y - .05, -.36), (-.05, y - .05, .36), (-.6, y - .05, .32), (-.1, y + .36, -.2), (-.16, y + .30, .22), (-.42, y + .12, 0)], "rubble", W * 1.05, MATTE)
for y in (.62, 1.72, 2.66): box(-.42, .02, y - .10, y + .10, .40, .47, "ironp", W * 1.6, "xXyYZ"); box(-.42, .02, y - .10, y + .10, -.47, -.40, "ironp", W * 1.6, "xXyYz")
done("jamb", .5, .6)
plate([(math.cos(T * j / 8 + T / 16) * .25, math.sin(T * j / 8 + T / 16) * .25) for j in range(8)], .05, "gold", (-.25, -.25, .25, .25), "gold", W * 1.1); hull([(x, y, z) for x in (-.09, .09) for y in (-.02, .14) for z in (.04, .17)], "gold", W * 1.25); part = 1; hoop(.27, .055, 10, "gold", W * 1.25, y=-.25); done("knocker", .15, .75)
box(-2.05, 2.05, -.15, .15, -.11, .11, "planks", W * 1.25, kind=MATTE, faces="yYzZ")
for x in (-1.72, 0, 1.72): box(x - .13, x + .13, -.18, .18, -.14, .14, "ironp", W * 1.7)
for x in (-2.12, 2.12): box(x - .1, x + .1, -.18, .18, -.14, .14, "iron", W * 1.7)
done("gatebar", .3, .65)

# ================================================================== BANNERFALL: the standard on its spiked pole (y 0 = the ground), its cloth, the pauldron of light
turned([(.01, -1.15), (.15, -.35), (.13, .05), (.24, .10), (.24, .22), (.10, .30)], 6, ["ironp", "ironp", "gold", "gold", "gold"], W * 1.5); turned([(.095, .30), (.085, 5.75)], 6, "log", W * 1.2, MATTE)
for y in (1.6, 3.0, 4.4): turned([(.13, y), (.13, y + .16)], 6, "gold", W * 1.1, cap=("gold", "gold"))
turned([(.17, 5.50), (.17, 5.95)], 6, "ironp", W * 1.6, cap=("ironp", "ironp"))
for s in (1, -1):                                                 # the cross bar that carries the cloth, with a hook and a ball at each end
    tube([(0, 5.72, 0), (s * 1.42, 5.72, 0)], .085, "iron", 6, W * 1.5, (False, True)); hull([(s * 1.50 + x, 5.72 + y, z) for x, y, z in ((.17, 0, 0), (-.17, 0, 0), (0, .17, 0), (0, -.17, 0), (0, 0, .17), (0, 0, -.17))], "gold", W * 1.2)
    for x in (.35, .75, 1.15): box(s * x - .06, s * x + .06, 5.58, 5.84, -.11, .11, "gold", W * 1.15, "xXYzZ")
hull([(x, y, z) for x, y, z in ((-.30, 6.32, 0), (.30, 6.32, 0), (0, 7.15, 0), (0, 5.95, 0), (0, 6.35, .10), (0, 6.35, -.10))], "steel", W * 1.15)
for s in (1, -1): hull([(s * .08, 6.02, .05), (s * .08, 6.02, -.05), (s * .46, 6.20, 0), (s * .52, 6.52, 0), (s * .36, 6.30, .04), (s * .36, 6.30, -.04)], "gold", W * 1.15)
done("standard", .3, .65)
for i in range(8):                                                # a heavy cloth, 2.5 wide and 3.7 long from y 0 downward, two tails
    for j in range(6):
        f = lambda a, b: V(-1.25 + 2.5 * a / 6, -(3.5 * b / 8 - (0 if b < 8 else (.62 * (1 - abs(abs(a / 3 - 1) - .5) * 2) * -1 + .10))), 0); p = [f(j, i + 1), f(j + 1, i + 1), f(j + 1, i), f(j, i)]; pic(p, "gate", W * 1.08, LEAF, j / 6, i / 8, (j + 1) / 6, (i + 1) / 8)
done("gatecloth", .05, 1.)
def lame(r, y0, y1, a0, a1, w, cell, n=5):
    for i in range(n):
        a, b = (math.radians(a0 + (a1 - a0) * (i + k) / n) for k in (0, 1)); q = lambda g, rr, x: V(x, math.sin(g) * rr, math.cos(g) * rr)
        pic([q(a, r, y1), q(a, r, y0), q(b, r, y0), q(b, r, y1)] if False else [q(a, r + .03, y0), q(b, r + .03, y0), q(b, r, y1), q(a, r, y1)], cell, W * 1.2, METAL, i / n, .0, (i + 1) / n, .24); pic([q(b, r - .02, y0), q(a, r - .02, y0), q(a, r - .05, y1), q(b, r - .05, y1)], cell, W * .8, METAL, 0, .3, .2, .5); face([q(a, r - .02, y0), q(b, r - .02, y0), q(b, r + .03, y0), q(a, r + .03, y0)], "gold", W * 1.2)
hull([(-.10, .20, 0), (.02, .26, .16), (.02, .26, -.16), (.20, .20, .20), (.20, .20, -.20), (-.10, .10, .24), (-.10, .10, -.24), (.27, .04, .27), (.27, .04, -.27), (0, .02, .29), (0, .02, -.29)], "steel", W * 1.15)      # a pauldron for his left shoulder: the cop with a small merlon crest and three lames that lie down the arm
for k in range(3):
    with at(.255 + .035 * k, .02 - .135 * k, 0, rot("z", 24 - 10 * k)): box(-.035, .035, -.10, .10, -.29 + .02 * k, .29 - .02 * k, "steel", W * 1.05); box(-.05, .05, -.12, -.07, -.305 + .02 * k, .305 - .02 * k, "gold", W * 1.2)
for z in (-.15, 0, .15): box(-.02, .06, .18, .34, z - .05, z + .05, "gold", W * 1.2, "xXYzZ")
done("pauldron", .2, .7)

# ================================================================== SIGIL WALL: a panel (1.3 wide, 2.7 high, foot at y 0, front to +z) with its engraved bed, tongue and sockets, and the bolt that locks two of them
bev = lambda w, h, z, b: [V(-w + b, 0, z), V(w - b, 0, z), V(w, b, z), V(w, h - b, z), V(w - b, h, z), V(-w + b, h, z), V(-w, h - b, z), V(-w, b, z)]
def panel_face(P, box_, col, flip=False):
    m = sum(P) / 8; f = lambda q: q[::-1] if flip else q
    for a, b, c, d in ((0, 1, 2, 7), (7, 2, 3, 6), (6, 3, 4, 5)): flat(f([P[a], P[b], P[c], P[d]]), "panel", *box_, col)
F0, F1 = bev(.62, 2.70, .20, .16), bev(.65, 2.72, .12, .12); B0 = bev(.62, 2.70, -.16, .16); panel_face(F0, (-.62, 0, .62, 2.70), W * 1.9); panel_face(B0, (-.62, 0, .62, 2.70), W * 1.6, True)
for a, b, c in ((F0, F1, 1.9), (F1, B0, 1.3)):
    for j in range(1, 8): face([b[j], b[(j + 1) % 8], a[(j + 1) % 8], a[j]], "ironp", W * c)
for y in (.35, .80, 2.05, 2.42):                                   # real rivets on the frame
    for s in (1, -1): rivet(s * .53, y, .20, .065)
hoop(.485, .055, 16, "gold", W * 1.05, y=2.7 * 52 / 96); Q[:] = [(p + V(0, 0, 0) if False else [v + (V(0, 0, .20) if c is not None and i >= len(Q) - 64 else 0) for v in p], u, c, a, k) for i, (p, u, c, a, k) in enumerate(Q)]
for y in (.5, 2.1): box(-.30, .30, y - .12, y + .12, -.26, -.15, "strap", W * 1.4, "xXyYz"); box(.60, .74, y + .18, y + .44, -.09, .09, "iron", W * 1.7, "XyYzZ")
for x in (-.44, 0, .44): box(x - .13, x + .13, 2.68, 2.93, -.12, .15, "ironp", W * 1.6, "xXYzZ")                 # a crest of three small merlons
done("panel", .3, .65)
box(-.42, .42, -.075, .075, -.075, .075, "steel", W * 1.0, "yYzZx"); box(.36, .46, -.12, .12, -.12, .12, "gold", W * 1.15); box(-.16, -.02, -.13, .13, -.12, .12, "ironp", W * 1.9); done("wallbolt", .15, .8)

# ================================================================== RUBBLE QUAKE: three paving stones torn out with their earth, two boulders, one cut block of a wall
def paver(pts, h, seed, cell="blk1", dirt=True):
    g = np.random.RandomState(seed); n = len(pts); m = V(np.mean([p[0] for p in pts]), 0, np.mean([p[1] for p in pts])); P = [V(x, 0, z) for x, z in pts]; up = V(0, h, 0); x, y, w, d = AT[cell]
    for j in range(0, n, 2): p = [m, P[(j + 2) % n], P[(j + 1) % n], P[j]]; quad([v + up for v in p], [(x + w / 2 + v[0] * w / 1.7, y + d / 2 + v[2] * d / 1.7) for v in p], W * 1.15, MATTE)
    for j in range(n): a, b = P[j], P[(j + 1) % n]; face([b, a, a + up, b + up], "rubble", W * g.uniform(.85, 1.05), MATTE)
    if dirt: hull([p * V(.98, 1, .98) for p in P] + [m + V(g.uniform(-.3, .3), -g.uniform(.25, .5), g.uniform(-.3, .3)) for _ in range(4)], "earth", W * 1.15, MATTE, out=(0, 1, 0))
paver([(-.70, -.52), (.10, -.58), (.72, -.50), (.76, .12), (.52, .56), (-.12, .60), (-.62, .50), (-.74, 0)], .34, 1); done("pave0", .4, .6)
paver([(-.55, -.48), (.20, -.56), (.58, -.20), (.50, .46), (-.10, .52), (-.60, .22)], .30, 2, "mblk"); done("pave1", .4, .6)
paver([(-.44, -.36), (.30, -.44), (.62, .06), (.18, .42), (-.30, .46), (-.52, .10)], .40, 3, "blk2"); done("pave2", .4, .6)
def boulder(r, n, seed, sq=.8): g = np.random.RandomState(seed); p = [unit(g.normal(size=3)) * r * g.uniform(.82, 1.05) for _ in range(n)]; hull([v * V(1, sq, .92) for v in p], "rubble", W * 1.1, MATTE, k=20)
boulder(.72, 17, 5); done("rock0", .4, .7); boulder(.46, 13, 8, .9); done("rock1", .3, .7)
R = np.random.RandomState(3); cut(1.0, .62, .66, "mblk", W * 1.05); done("cutstone", .3, .7)
hull([(x * .2, y * .16, z * .2) for x, y, z in ((1, 0, .2), (-1, .1, 0), (.2, .8, .9), (-.3, -.7, .8), (.1, .6, -1), (0, -.8, -.6), (.7, .5, -.4), (-.6, .7, .3))], "earth", W * 1.25, MATTE); done("clod", .1, .8)

hull([(-.42, 0, -.30), (.40, 0, -.34), (.46, 0, .28), (-.36, 0, .36), (-.30, -.24, -.18), (.28, -.28, -.2), (.30, -.22, .2), (-.24, -.26, .22)], "earth", W * 1.2, MATTE, out=(0, 1, 0)); hull([(x, y, z) for x, z in ((-.42, -.30), (.40, -.34), (.46, .28), (-.36, .36)) for y in (0, .09)], "sod", W * 1.15, MATTE, out=(0, -1, 0)); done("turf", .2, .7)

# ================================================================== BULWARK BASH: the ram: a piece of wall (foot at y .45) with merlons, an iron beak, timber cheeks; a log it rolls on
R = np.random.RandomState(21); y = .50
for i, h in enumerate((.56, .54, .54, .50)):
    e = [-1.32, -.62, .10, .74, 1.32] if i % 2 else [-1.32, -.30, .52, 1.32]
    for a, b in zip(e, e[1:]): stone((a + b) / 2, y + h / 2, R.uniform(-.02, .03), b - a - .02, h - .02, .66, 0, None, None, "xXYzZ" if i == 3 else "xXzZ" if a > -1.3 and b < 1.3 else "xXzZ")
    y += h
for x in (-1.02, 0, 1.02): stone(x, y + .22, 0, .56, .46, .60, R.uniform(-3, 3), None, W * 1.1, "xXYzZ")
for yy in (.98, 2.02): box(-1.38, 1.38, yy - .11, yy + .11, -.38, .39, "strap", W * 1.35, "xXyYzZ")                                    # two iron girths
sq = lambda r, z, o=.785, n=8: [V(math.cos(T * j / n + o) * r, 1.50 + math.sin(T * j / n + o) * r, z) for j in range(n)]
loft([sq(.66, .34), sq(.62, .52), sq(.50, .70)], "ironp", W * 1.5, caps=(False, False)); loft([sq(.44, .60), sq(.40, 1.55)], "log", W * 1.25, caps=(False, False)); loft([sq(.52, 1.05), sq(.52, 1.28)], "gold", W * 1.1); loft([sq(.55, 1.55), sq(.60, 1.75), sq(.46, 2.05)], "iron", W * 1.6, caps=(True, False))
hull(sq(.46, 2.05) + [V(0, 1.42, 2.95), V(-.05, 1.62, 2.85), V(.05, 1.62, 2.85), V(0, 1.12, 2.55)], "steel", W * .95)                                 # the beak bends down a little
for s in (1, -1):
    hull([(s * .40, 1.60, 1.80), (s * .40, 1.90, 1.85), (s * .92, 2.02, 1.52), (s * .98, 1.90, 1.45), (s * .42, 1.70, 1.60)], "iron", W * 1.7)                       # two short horns of iron that catch
    box(s * 1.44 - .09, s * 1.44 + .09, .30, .62, -2.2, .72, "planks", W * 1.25, kind=MATTE); box(s * 1.44 - .08, s * 1.44 + .08, 1.62, 1.86, -1.9, .30, "planks", W * 1.15, kind=MATTE)      # timber cheeks run back beside him
    for z in (-1.75, -.55): box(s * 1.44 - .07, s * 1.44 + .07, .55, 1.72, z - .10, z + .10, "planks", W * 1.05, "xXzZ", MATTE)
    hull([(s * 1.44 + x, y_, z) for x in (-.05, .05) for y_, z in ((1.62, -.2), (1.62, .05), (.62, -1.55), (.62, -1.80))], "planks", W * 1.1, MATTE)
    for z in (-2.2, .52): box(s * 1.44 - .13, s * 1.44 + .13, .28, .66, z, z + .2, "ironp", W * 1.7)
done("ram", .5, .6)
with at(m=rot("z", 90)): turned([(.30, -1.62), (.30, 1.62)], 8, "log", W * 1.2, MATTE, cap=("rings", "rings")); [turned([(.335, y - .09), (.335, y + .09)], 8, "ironp", W * 1.7, cap=("ironp", "ironp")) for y in (-1.12, 1.12)]
done("roller", .3, .7)

# ================================================================== BANNERSTORM: a lance, and seven torn field signs (the cloth hangs from y 0 to -1.9 along the lance and 2.9 out to +x)
turned([(.01, -.9), (.10, -.2), (.085, 0)], 6, "ironp", W * 1.6); turned([(.085, 0), (.075, 4.9)], 6, "log", W * 1.25, MATTE); turned([(.16, 4.85), (.16, 5.05)], 6, "gold", W * 1.15, cap=("gold", "gold")); turned([(.11, 2.72), (.11, 2.84)], 6, "gold", W * 1.1, cap=("gold", "gold")); hull([(.17, 5.30, 0), (-.17, 5.30, 0), (0, 5.95, 0), (0, 5.02, 0), (0, 5.30, .07), (0, 5.30, -.07)], "steel", W * 1.15); done("lance", .2, .7)
for s in range(7):
    x, y, w, h = AT[f"f{s}"]
    for i in range(7):
        for j in range(3): f = lambda a, b: (V(2.9 * a / 7, -1.95 * b / 3, 0), (x + 1.3 + (w - 2.6) * (1 - b / 3), y + 1 + (h - 2.4) * a / 7)); g = [f(i, j + 1), f(i + 1, j + 1), f(i + 1, j), f(i, j)]; quad([v[0] for v in g], [v[1] for v in g], W * 1.08, LEAF)
    done(f"flag{s}", .05, 1.)

# ================================================================== SIEGE BREAKER: one trestle of the trebuchet (foot on the ground, bearing at y 4.2), the beam (axle at 0, the head at +y), the maul head, the weight box
for s in (1, -1):
    with at(0, 0, 0): hull([(x, y, z) for x in (-.13, .13) for y, z in ((-.2, s * 1.95), (-.2, s * 1.62), (4.25, s * .16), (4.25, s * -.14))], "log", W * 1.25, MATTE)
box(-.11, .11, 1.15, 1.38, -1.45, 1.45, "planks", W * 1.1, kind=MATTE); box(-.10, .10, 2.75, 2.95, -.75, .75, "planks", W * 1.1, kind=MATTE); box(-.20, .20, 3.85, 4.48, -.32, .32, "ironp", W * 1.6)
for s in (1, -1): box(-.17, .17, -.05, .22, s * 1.78 - .3, s * 1.78 + .3, "iron", W * 1.6)
turned_ = 0; hoop(.24, .06, 8, "gold", W * 1.15); Q[-32:] = [([V(v[2] + .22, v[1] + 4.2, v[0]) for v in p][::-1], u[::-1], c, a, k) for p, u, c, a, k in Q[-32:]]
box(-.16, .16, -.12, .10, -2.15, 2.15, "planks", W * 1.0, kind=MATTE, faces="xXYzZ"); done("trestle", .4, .65)
loft([[V(x, y, z) for x, z in ((-w, -w), (w, -w), (w, w), (-w, w))] for y, w in ((-1.95, .27), (-.4, .27), (1.6, .22), (5.0, .15))], "log", W * 1.25, MATTE)
for y, w in ((-1.5, .31), (-.42, .32), (.42, .30), (1.9, .25), (3.2, .22), (4.4, .19)): box(-w, w, y - .11, y + .11, -w, w, "ironp" if y != 3.2 else "rope", W * 1.7)
with at(m=rot("z", 90)): turned([(.13, -1.5), (.13, 1.5)], 6, "iron", W * 1.6, cap=("iron", "iron"))
done("beam", .35, .65)
R = np.random.RandomState(9)                                       # the head: a huge cut stone with bevelled ends, held by two iron girths and four straps
o8 = lambda r, z: [V(math.cos(T * (j + .5) / 8) * r, math.sin(T * (j + .5) / 8) * r, z) for j in range(8)]
loft([o8(.62, -1.35), o8(.86, -1.10), o8(.86, 1.10), o8(.62, 1.35)], "rubble", W * 1.12, MATTE)
for z in (-.72, .72): loft([o8(.93, z - .15), o8(.93, z + .15)], "strap", W * 1.5)
for j in range(8):
    if j % 2: a = T * j / 8; n = V(math.cos(a), math.sin(a), 0); t_ = V(-n[1], n[0], 0); q = [n * .88 + t_ * s * .14 + V(0, 0, z) for s, z in ((1, -.6), (-1, -.6), (-1, .6), (1, .6))]; face(q[::-1] if np.cross(q[2] - q[0], q[3] - q[1]) @ n < 0 else q, "gold", W * 1.1)
for z in (-1.36, 1.36): plate_ = [V(math.cos(T * j / 4) * .34, math.sin(T * j / 4) * .34, z) for j in range(4)]; face(plate_ if z > 0 else plate_[::-1], "gold", W * 1.2)
done("maulhead", .4, .65)
box(-.80, .80, -1.55, -.45, -.72, .72, "oak", W * 1.2, "xXyzZ", MATTE)
for y in (-1.45, -.60): box(-.84, .84, y - .10, y + .10, -.76, .76, "strap", W * 1.5, "xXyYzZ")
for s in (1, -1): box(s * .60 - .07, s * .60 + .07, -.5, .14, -.12, .12, "ironp", W * 1.7)
R = np.random.RandomState(6)
for x, z, r in ((-.42, -.25, .40), (.36, -.30, .42), (-.05, .32, .44), (.50, .34, .30)): g = R; hull([V(x, -.40, z) + unit(g.normal(size=3)) * r * V(1, .8, 1) for _ in range(9)], "rubble", W * 1.1, MATTE)
done("weight", .4, .65)
paver([(-.95, -.30), (-.35, -.42), (.40, -.40), (.98, -.26), (.80, .75), (.28, 1.15), (-.40, 1.02), (-.88, .60)], .42, 14, "blk1"); done("slab0", .5, .6)      # crater rim: the foot at z 0 lies under ground, the lip at +z stands up
paver([(-.70, -.30), (.05, -.38), (.72, -.24), (.62, .62), (.02, .98), (-.60, .52)], .38, 15, "mblk"); done("slab1", .5, .6)

# ================================================================== RAMPART: one scale of the dome (radius 4.6, foot at y 0, 27 degrees wide at the ground), the crown of merlons on top, the lantern that hangs in it
D_, HH = 4.6, 4.35; HP = [0, .95, 1.9, 2.75, 3.45, 3.95]
def dome(a, y, o=0.): r = (D_ + o) * math.sqrt(max(0, 1 - (y / (HH + .55 + o)) ** 2)); return V(math.sin(math.radians(a)) * r, y + o * (y / HH) * .8, math.cos(math.radians(a)) * r)
for i in range(5):
    y0, y1 = HP[i], HP[i + 1]; w0, w1 = 13.5 * (1 - .0 * i), 13.5; v0, v1 = (4 - i) / 5 * 0, 0
    for j in range(2):
        a0, a1 = (-13.5, 0) if j == 0 else (0, 13.5); o0, o1 = .16, .04                                                       # every band overlaps the one above it
        p = [dome(a0, y0, o0), dome(a1, y0, o0), dome(a1, y1, o1), dome(a0, y1, o1)]; pic(p, "plate", W * (1.25 + .06 * i), METAL, j / 2, .25 * (i % 4), (j + 1) / 2, .25 * (i % 4) + .25)
        p = [dome(a1, y0, -.06), dome(a0, y0, -.06), dome(a0, y1, -.06), dome(a1, y1, -.06)]; face(p, "oak", W * 1.0, k=8)
        face([dome(a0, y0, -.06), dome(a1, y0, -.06), dome(a1, y0, o0), dome(a0, y0, o0)], "gold", W * 1.0)
    for a, s in ((-13.5, 0), (13.5, 1)): p = [dome(a, y0, -.06), dome(a, y0, o0), dome(a, y1, o1), dome(a, y1, -.06)]; face(p if not s else p[::-1], "gold", W * 1.05)
    for a in (-9, 9):                                              # rivets that glow
        c = dome(a, (y0 + y1) / 2, .11); n = unit(c * V(1, .9, 1)); t_ = unit(np.cross(V(0, 1, 0), n)); u = np.cross(n, t_); r = .12; P_ = [c + t_ * r, c + u * r, c - t_ * r, c - u * r]; tip = c + n * .10; face([P_[0], P_[1], tip, tip], "glow", W * 1.1, GEM); face([P_[1], P_[2], tip, tip], "glow", W * 1.1, GEM); face([P_[2], P_[3], tip, tip], "glow", W * 1.1, GEM); face([P_[3], P_[0], tip, tip], "glow", W * 1.1, GEM)
done("scale", .3, .7)
R = np.random.RandomState(4); r = 2.05                                 # the crown: a course of stone on an iron hoop with eight merlons (its foot at y 0)
q = lambda j, rr, y: V(math.cos(T * j / 16) * rr, y, -math.sin(T * j / 16) * rr)
for j in range(16):
    pic([q(j, r + .12, 0), q(j + 1, r + .12, 0), q(j + 1, r + .12, .22), q(j, r + .12, .22)], "strap", W * 1.5, METAL, (j % 5) / 6, 0, (j % 5 + 1) / 6, 1); c = W * R.uniform(.95, 1.15)
    pic([q(j, r + .04, .22), q(j + 1, r + .04, .22), q(j + 1, r + .04, .62), q(j, r + .04, .62)], ("blk1", "blk2", "mblk")[j % 3], c, MATTE); face([q(j + 1, r - .42, 0), q(j, r - .42, 0), q(j, r - .42, .62), q(j + 1, r - .42, .62)], "brick", W * .9, MATTE); face([q(j, r + .04, .62), q(j + 1, r + .04, .62), q(j + 1, r - .42, .62), q(j, r - .42, .62)], "rubble", W * 1.2, MATTE); face([q(j + 1, r + .12, 0), q(j, r + .12, 0), q(j, r - .42, 0), q(j + 1, r - .42, 0)], "iron", W, METAL)
    if j % 2 == 0:
        with at(m=rot("y", 0)):
            a, b = q(j, 1, 0), q(j + 1, 1, 0); f = lambda k, rr, y: V(*(mix(a, b, k) * V(rr, 0, rr))) + V(0, y, 0); y0, y1 = .62, 1.12; P0 = [f(.02, r + .02, y0), f(.98, r + .02, y0), f(.98, r - .38, y0), f(.02, r - .38, y0)]; P1 = [v + V(0, y1 - y0, 0) for v in P0]
            for k in range(4): pic([P0[k], P0[(k + 1) % 4], P1[(k + 1) % 4], P1[k]], "blk1", c, MATTE)
            pic(P1, "mblk", c, MATTE)
for k in range(4): a = T * k / 4; d = V(math.cos(a), 0, math.sin(a)); tube([d * (r - .3) + V(0, .15, 0), V(0, .02, 0) + d * .1], .07, "iron", 4, W * 1.5)
done("crown", .4, .65)
turned([(.02, .62), (.05, .30)], 4, "iron", W * 1.6); turned([(.08, .34), (.42, .02), (.40, -.06)], 6, "ironp", W * 1.6); turned([(.29, -.06), (.29, -.74)], 6, "lamp", W * 1.15, GEM); turned([(.42, -.74), (.42, -.86), (.10, -1.02)], 6, "ironp", W * 1.6, cap=(None, "ironp"))
for j in range(6): a = T * (j + .5) / 6; box(math.cos(a) * .33 - .035, math.cos(a) * .33 + .035, -.78, -.02, -math.sin(a) * .33 - .035, -math.sin(a) * .33 + .035, "gold", W * 1.1, "xXzZ")
disc([V(math.cos(T * j / 6) * .42, -.74, -math.sin(T * j / 6) * .42) for j in range(6)], "gold"); done("lantern", .25, .75)

# ================================================================== RETALIATION PULSE: the blows he took: a sword that broke, an axe, an arrow, a war pick (the point at 0, the shaft along +y)
hull([(0, 0, 0), (-.16, .42, 0), (.16, .42, 0), (0, .40, .06), (0, .40, -.06), (.17, 1.05, 0), (-.17, 1.05, 0), (0, 1.05, .06), (0, 1.05, -.06)], "glow", W * 1.1)
hull([(-.17, 1.10, 0), (.17, 1.10, 0), (0, 1.10, .06), (0, 1.10, -.06), (.18, 1.72, 0), (-.18, 1.62, 0), (0, 1.66, .07), (0, 1.66, -.07)], "glow", W * 1.0)      # notched halfway
hull([(x, y, z) for x, y in ((-.52, 1.80), (.52, 1.80), (-.44, 1.64), (.44, 1.64)) for z in (-.09, .09)] + [(-.62, 1.60, 0), (.62, 1.60, 0)], "gold", W * 1.1); tube([(0, 1.78, 0), (0, 2.28, 0)], .075, "rope", 6, W * 1.1); hull([(.13, 2.40, 0), (-.13, 2.40, 0), (0, 2.53, 0), (0, 2.27, 0), (0, 2.40, .13), (0, 2.40, -.13)], "gold", W * 1.15); done("brokensword", .2, .75)
for a, b in ((0, 1), (1, 2), (2, 3)):
    E2 = [(-.62, .02), (-.22, -.14 + .14), (.22, .0), (.62, .02)]; e0, e1 = E2[a], E2[b]; I2 = [(-.34, .46), (-.12, .52), (.12, .52), (.34, .46)]; hull([(e0[0], e0[1], 0), (e1[0], e1[1], 0)] + [(I2[k][0], I2[k][1], z) for k in (a, b) for z in (-.07, .07)], "glow", W * 1.1)
hull([(x, y, z) for x in (-.14, .14) for y in (.44, .86) for z in (-.12, .12)], "gold", W * 1.0); hull([(-.10, .80, z) for z in (-.07, .07)] + [(.10, .80, z) for z in (-.07, .07)] + [(0, 1.24, 0)], "gold", W * .9)
Q[:] = [([V(v[0], v[1], v[2]) for v in p], u, c, a, k) for p, u, c, a, k in Q]
with at(0, .64, 0, rot("x", 90)): tube([(0, 0, 0), (0, 1.75, 0)], .07, "log", 6, W * 1.3); [turned([(.095, y), (.095, y + .12)], 6, "gold", W * 1.1, cap=("gold", "gold")) for y in (.35, 1.55)]
done("warax", .2, .75)
hull([(0, 0, 0), (.15, .42, 0), (-.15, .42, 0), (0, .30, .06), (0, .30, -.06), (0, .5, 0)], "glow", W * 1.15); tube([(0, .4, 0), (0, 2.05, 0)], .05, "log", 5, W * 1.4)
for k in range(3):
    with at(0, 0, 0, rot("y", 120 * k)): p = [V(.03, 1.45, 0), V(.24, 1.68, 0), V(.24, 2.18, 0), V(.03, 2.0, 0)]; face(p, "glow", W * 1.0, LEAF)
done("arrow", .15, .8)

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
    me.materials.append(mat); ob = bpy.data.objects.new(name, me); bpy.context.collection.objects.link(ob); ob.location.x = X; X += 7; print(name, len(out), "faces", flush=True)
    raw = b"".join(struct.pack(">12h8h", *(int(round(v * 2000)) for x in f[0] for v in x), *(int(round(v)) for x in f[1] for v in (x[0] * 4096 / SW, x[1] * 4096 / SH))) + bytes(int(round(255 * min(1, max(0, v)))) for x in f[2] for v in x) + bytes((f[3], f[4])) for f in out); s = base64.b64encode(gzip.compress(raw, 9, mtime=0)).decode()
    lines.append(f"    static final Props.Model {name.upper()} = Props.read({len(out)}, {max(f[3] for f in out) + 1},\n            " + "\n            + ".join(f'"{s[i:i + 230]}"' for i in range(0, len(s), 230)) + ");")
bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, "bulwarka_kit.blend"))
open(sys.argv[1], "w", encoding="utf8").write("package com.newuniverse.nusmp.vfx.client.follower.magic;\n\n/** The solid things of the Last Bulwark's first nine newer attacks, modelled in Blender: docs/owner/art/follower_rework/last_bulwark/kit/bulwarka_kit.py writes this file. Drawn by {@link Props#thing}. */\nfinal class BulwarkAModels {\n    private BulwarkAModels() {}\n\n" + "\n".join(lines) + "\n}\n")
