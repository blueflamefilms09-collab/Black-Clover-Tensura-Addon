"""Models the solid things of the Granite Warden's attacks in Blender: the lion of the mountain (trunk, upper leg, foreleg, head, jaw, mane), the slab in eight wedges, millstone, arch stones and keystone, crystals, paving stones, milestone, clod and chip. Unwraps them onto
magic_kit_granite.png, bakes the soft shade of joints and corners into the corners' colours, saves kit.blend beside this file and writes GraniteModels.java (drawn by Props.thing).
  <python with bpy> make_kit.py <GraniteModels.java to write> <magic_kit_granite.png>
Blocks, y up, the front looks along +z. The corners of a face: the lower edge first (0, 1), then the upper one (2, 3), so Props can cut it at any height."""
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
    """places on the sheet for points given in pixels: shifted as a whole into the cell, squeezed only when bigger than it"""
    x, y, a, b = AT[n]; st = np.array(st, float); lo, hi = st.min(0), st.max(0); size = np.maximum(hi - lo, 1e-6); room = V(a - .4, b - .4); k = np.minimum(1, room / size); st = (st - lo) * k; free = room - size * k; o = V(off[0] % 1, off[1] % 1) * free
    return [(x + .2 + s + o[0], y + b - .2 - t - o[1]) for s, t in st]
def skin(pts, n, cell, k=16., axis=None):
    """box unwrapping: seen along the strongest side of its normal; with an axis (foot, direction, length) the picture runs along it"""
    if axis is not None:
        o, d, l = V(axis[0]), unit(V(axis[1])), axis[2]; s = unit(np.cross(d, n) if abs(d @ n) < .95 else np.cross(d, V(.3, .8, .5))); h = AT[cell][3]; return fit(cell, [((p - o) @ s * k, np.clip((p - o) @ d / l, 0, 1) * (h - 1)) for p in pts], (R.rand(), 0))
    a = np.argmax(np.abs(n)); f = [(lambda p: (p[2] * -np.sign(n[0]), p[1])), (lambda p: (p[0], -p[2] * np.sign(n[1]))), (lambda p: (p[0] * np.sign(n[2]), p[1]))][a]; return fit(cell, [V(f(p)) * k for p in pts], (R.rand(), R.rand()))
def mesh(bm, cell, col=W, kind=MATTE, k=16., axis=None, top=None, tint=.05, out=None):
    """the faces of a bmesh as quads; top = (cell, how level, how often): what grows on the faces that look up"""
    bmesh.ops.triangulate(bm, faces=bm.faces[:]); bmesh.ops.join_triangles(bm, faces=bm.faces[:], angle_face_threshold=.35, angle_shape_threshold=1.4, cmp_seam=False, cmp_sharp=False, cmp_uvs=False, cmp_vcols=False, cmp_materials=False)
    for f in bm.faces:
        p = [V(*v.co) for v in f.verts]; n = unit(V(*f.normal))
        if out is not None and n @ V(out) > .8: continue                      # a side nobody can see
        c, ax = cell, axis
        if top and n[1] > top[1] and R.rand() < top[2]: c, ax = top[0], None
        uv = skin(p, n, c, k, ax)
        if len(p) == 3: p, uv = [*p, p[2]], [*uv, uv[2]]
        quad(p, uv, V(col) * (1 + (R.rand() - .5) * 2 * tint), kind)
    bm.free()
def hull(pts, cell, *a, **q):
    bm = bmesh.new(); [bm.verts.new(tuple(p)) for p in pts]; r = bmesh.ops.convex_hull(bm, input=bm.verts[:]); bmesh.ops.delete(bm, geom=list({g for g in r["geom_interior"] + r["geom_unused"] if isinstance(g, bmesh.types.BMVert)}), context="VERTS")
    bmesh.ops.dissolve_limit(bm, angle_limit=.09, verts=bm.verts[:], edges=bm.edges[:]); bmesh.ops.recalc_face_normals(bm, faces=bm.faces[:]); mesh(bm, cell, *a, **q)
def both(pts, *a, **q): hull(pts, *a, **q); hull([(-x, y, z) for x, y, z in pts], *a, **q)
def loft(rings, cell, *a, caps=(True, True), **q):
    bm = bmesh.new(); r = [[bm.verts.new(tuple(p)) for p in g] for g in rings]; n = len(r[0])
    for x, y in zip(r, r[1:]): [bm.faces.new((x[i], x[(i + 1) % n], y[(i + 1) % n], y[i])) for i in range(n)]
    if caps[0]: bm.faces.new(r[0][::-1])
    if caps[1]: bm.faces.new(r[-1])
    bmesh.ops.recalc_face_normals(bm, faces=bm.faces[:]); mesh(bm, cell, *a, **q)
def path(rows, sides=8, rough=0., turn=.5, square=.0):
    """rings across a way: rows of (place, half width along x, half width across)"""
    P = [V(r[0]) for r in rows]; out = []
    for i, (c, rx, ry) in enumerate(rows):
        d = unit(P[min(i + 1, len(P) - 1)] - P[max(i - 1, 0)]); x = V(1, 0, 0) - d * d[0]; x = unit(x if np.linalg.norm(x) > .2 else V(0, 0, 1) - d * d[2]); y = np.cross(d, x); ring = []
        for j in range(sides): a = T * (j + turn) / sides; s = 1 + rough * (R.rand() - .5); u, v = math.cos(a), math.sin(a); g = 1 / max(abs(u), abs(v)); g = 1 + (min(g, 1.42) - 1) * square; ring.append(P[i] + (x * u * rx + y * v * ry) * s * g)
        out.append(ring)
    return out
def stone(x0, x1, y0, y1, z0, z1, cell, c=.06, **q): hull([(x, y, z) for X, Y, Z in ((c, c, 0), (c, 0, c), (0, c, c)) for x in (x0 + X, x1 - X) for y in (y0 + Y, y1 - Y) for z in (z0 + Z, z1 - Z)], cell, **q)
def lump(c, r, cell, n=14, **q): u = [V(math.cos(i * 2.39996) * math.sqrt(1 - h * h), h, math.sin(i * 2.39996) * math.sqrt(1 - h * h)) for i in range(n) for h in [1 - 2 * (i + .5) / n]]; hull([V(c) + v * V(r) * R.uniform(.86, 1.12) for v in u], cell, **q)
def shard(foot, d, l, half, sides=5, col=W, glow=True):
    d = unit(V(d)); foot = V(foot); x = unit(np.cross(d, V(.31, .2, .93))); y = np.cross(d, x); a0 = R.rand() * T; ring = lambda f, r: [foot + d * l * f + (x * math.cos(a0 + T * j / sides) + y * math.sin(a0 + T * j / sides)) * r * (1 + .25 * (j % 2)) for j in range(sides)]
    A, B, C = ring(0, half * .82), ring(.68, half), foot + d * l
    for j in range(sides):
        k = (j + 1) % sides; u = 8 * (j % 6); s = lambda a, b: [(u + .5, a), (u + 7.5, a), (u + 7.5, b), (u + .5, b)]; X, Y, *_ = AT["crys"]; tone = V(col) * (.86, 1.12, .97, 1.2, .92)[j % 5]
        for f, uv in (([A[j], A[k], B[k], B[j]], s(47.5, 15)), ([B[j], B[k], C, C], s(15, .6))):
            n = np.cross(f[1] - f[0], f[2] - f[1]); f, uv = (f, uv) if n @ (sum(f) / 4 - foot - d * l * .4) > 0 else ([f[i] for i in (1, 0, 3, 2)], uv); quad(f, [(X + a, Y + b) for a, b in uv], tone, GEM)
def lower():
    for i, (p, uv, c, a, k) in enumerate(Q): s = max(range(4), key=lambda s: p[(s + 2) % 4][1] + p[(s + 3) % 4][1] - p[s][1] - p[(s + 1) % 4][1]); o = [(s + j) % 4 for j in range(4)]; Q[i] = ([p[j] for j in o], [uv[j] for j in o], [c[j] for j in o], a, k)
def done(name, far, low): global part; lower(); MODELS[name] = (list(Q), far, low); Q.clear(); part = 0

# ================================================================== the lion, sitting; it looks along +z, 7.4 high with its mane
MOSS = ("moss", .72, .75)
loft(path([((0, .05, -3.55), .75, .5), ((0, .75, -3.35), 1.35, 1.05), ((0, 1.75, -2.75), 1.62, 1.45), ((0, 2.85, -1.95), 1.55, 1.42), ((0, 3.85, -1.15), 1.50, 1.38), ((0, 4.75, -.50), 1.28, 1.15), ((0, 5.45, -.05), .92, .9)], 9, .10), "stone", top=MOSS)
for s in (1, -1):
    hull([(s * x, y, z) for x, y, z in ((.9, .15, -3.2), (2.05, .12, -3.0), (2.35, .15, -1.7), (2.2, .1, -.9), (.95, .1, -.8), (1.0, 2.55, -2.8), (1.95, 2.45, -2.45), (2.3, 1.75, -2.6), (2.42, 1.65, -1.4), (2.0, 2.2, -1.2), (1.3, 2.35, -1.1), (2.1, 1.1, -.55), (1.2, 1.35, -.5))], "stone", W * .97, top=MOSS)      # the haunch
    hull([(s * x, y, z) for x, y, z in ((1.2, 0, -.9), (2.3, 0, -.9), (2.4, 0, .5), (1.25, 0, .55), (1.3, .5, .35), (2.25, .5, .3), (1.35, .72, -.8), (2.2, .72, -.8), (1.75, .62, .35))], "stone", W * 1.05)                     # the hind foot and its toes
    for i in range(3): x = 1.45 + .37 * i; hull([(s * (x + a), y, z) for a, y, z in ((-.16, 0, .4), (.16, 0, .4), (-.15, 0, .82), (.15, 0, .82), (-.13, .36, .42), (.13, .36, .42), (-.1, .24, .8), (.1, .24, .8))], "dark", W * 1.25)
    hull([(s * x, y, z) for x, y, z in ((.7, 4.6, -.9), (1.35, 4.5, -.85), (1.85, 3.7, -.7), (1.9, 2.9, -.3), (1.6, 2.3, .1), (.8, 2.2, .45), (.75, 3.4, .7), (1.45, 3.4, .55), (1.3, 4.3, .2), (.6, 4.6, .2), (1.0, 2.4, -1.2), (1.7, 2.7, -1.2))], "stone", W * 1.04, top=MOSS)      # the shoulder
hull([(x * s, y, z) for s in (1, -1) for x, y, z in ((.75, 4.7, .5), (.95, 3.6, .82), (.65, 2.4, .70), (.25, 1.95, .35), (.9, 3.2, 0), (.4, 2.1, -.4), (.7, 4.7, -.2))], "cut", W * .92)                                               # the breast, paler stone
loft(path([((.3, .35, -3.5), .30, .30), ((1.5, .30, -4.25), .28, .28), ((2.75, .28, -3.75), .25, .25), ((3.15, .28, -2.5), .22, .22), ((3.05, .3, -1.5), .2, .2)], 6), "stone", W * .95)                                                 # the tail lies round its side
for a in (-.35, .0, .4): d = V(math.sin(a) * .5 - .1, .10 + .1 * abs(a), 1); hull([V(3.05, .3, -1.6) + x for x in (V(-.22, 0, 0), V(.22, 0, 0), V(0, .24, 0), V(0, -.2, 0), d * .5 + V(.26, 0, 0), d * .5 - V(.26, 0, 0), d * .5 + V(0, .25, 0), d * 1.25)], "mane", axis=((3.05, .3, -1.6), d, 1.3), k=18)
part = 1                                                                                                                                                                                                   # crystals out of its back
for f, d, l, h in (((.25, 4.1, -2.1), (.15, .8, -.8), 1.05, .20), ((-.35, 3.55, -2.7), (-.3, .7, -.85), .85, .17), ((.55, 3.2, -2.9), (.5, .6, -.8), .7, .15), ((-1.7, 4.0, -1.1), (-.8, .7, -.3), .7, .15), ((1.75, 3.9, -1.0), (.8, .75, -.25), .85, .17), ((.05, 2.6, -3.5), (0, .5, -1), .65, .14)): shard(f, d, l, h)
done("trunk", .9, .40)
# the upper leg: from the shoulder (0) down along -y to the elbow, 1.9 long; the lower leg from the elbow along +z, 4.3 long, its paw down
loft(path([((0, .25, 0), .58, .62), ((0, -.7, 0), .60, .64), ((0, -1.45, 0), .52, .55), ((0, -2.1, 0), .46, .50)], 7, .06), "stone"); done("upper", .5, .6)
loft(path([((0, .05, -.45), .36, .36), ((0, 0, 0), .56, .56), ((0, .02, 1.3), .50, .52), ((0, -.04, 2.5), .43, .44), ((0, -.02, 3.15), .50, .46)], 8, .05), "stone", W * 1.02, top=("moss", .8, .5))
hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.55, -.50, 2.9), (.76, -.50, 3.5), (.70, -.50, 4.1), (.60, .32, 3.2), (.62, .22, 3.8), (.45, .44, 3.3), (.4, .40, 3.8), (.5, .1, 4.2))], "stone", W * 1.06)
for i in range(4):
    x = -.54 + .36 * i; hull([(x + a, y, z) for a, y, z in ((-.17, -.52, 3.8), (.17, -.52, 3.8), (-.15, -.52, 4.45), (.15, -.52, 4.45), (-.15, .16, 3.8), (.15, .16, 3.8), (-.12, .02, 4.42), (.12, .02, 4.42))], "stone", W * 1.14)
    d = V(0, -.35, 1); hull([V(x, -.22, 4.36) + v for v in (V(-.09, 0, 0), V(.09, 0, 0), V(0, .12, 0), V(0, -.1, 0), d * .42)], "crys", W * 1.1, GEM, axis=((x, -.2, 4.36), d, .45))
hoop = lambda z, r: loft([[V(math.cos(T * (j + .5) / 8) * q, math.sin(T * (j + .5) / 8) * q + .01, z + h) for j in range(8)] for q, h in ((r - .1, -.17), (r, -.13), (r, .13), (r - .1, .17))], "gold", W, METAL, caps=(False, False))
hoop(1.9, .60); done("fore", .5, .5)
# the head; the middle of its skull is the origin. Only the head has a mouth that is open at the bottom, the jaw closes it
hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.72, .82, .1), (.98, .1, .05), (.78, -.35, .1), (.48, .92, .62), (.80, .25, .80), (.70, -.28, .85), (.7, .6, -.7), (.7, -.4, -.7))], "stone", W * 1.05)
hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.20, .88, .70), (.24, .45, 1.02), (.31, -.02, 1.58), (.40, -.05, .9), (.34, .5, .75))], "cut", W * 1.02)                                                                       # the bridge of the nose
both([(.02, -.06, 1.58), (.50, .02, 1.28), (.66, -.12, 1.0), (.68, -.42, .95), (.52, -.50, 1.30), (.02, -.46, 1.58), (.24, -.50, 1.60), (.30, .02, 1.50), (.6, 0, .6), (.6, -.42, .6), (.02, -.4, .6)], "cut", W * 1.06)                  # the lips
hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.33, .04, 1.62), (.17, -.22, 1.70), (.02, -.28, 1.68), (.27, .10, 1.40), (.2, -.2, 1.4))], "ink", W * 1.6)
both([(.10, .42, 1.06), (.86, .78, .72), (.98, .52, .68), (.14, .22, 1.18), (.58, .62, 1.04), (.86, .42, .86), (.5, .80, .6), (.2, .7, .6)], "stone", W * .80)                                                                        # heavy brows
both([(1.0, -.02, .4), (.98, -.3, .42), (.72, -.45, .82), (.80, .06, .86), (.6, -.2, .5)], "stone", W * .95)
EYE = [(.27, .22, 1.04), (.72, .40, .92), (.74, .20, .93), (.40, .06, 1.05), (.52, .22, 1.10)]; both(EYE, "eye", W * 1.1, GEM, k=30)
for s in (1, -1): p = [V(s * .36, .13, 1.115), V(s * .66, .22, 1.04), V(s * .66, .32, 1.02), V(s * .38, .22, 1.11)]; p = p if s > 0 else [p[i] for i in (1, 0, 3, 2)]; x, y, a, b = AT["light"]; quad(p, [(x + 1, y + 1), (x + 9, y + 1), (x + 9, y + 9), (x + 1, y + 9)], V(.62, .36, 1), GLOW)
for s in (1, -1): hull([(s * x, y, z) for x, y, z in ((.45, .85, .15), (.95, .62, .10), (1.0, 1.42, -.05), (.72, .8, .45), (.6, .7, -.3))], "stone", W * .97); hull([(s * x, y, z) for x, y, z in ((.60, .86, .33), (.90, .74, .28), (.95, 1.25, .06), (.74, .84, .41))], "ink", W * 2.2)
both([(.24, -.45, 1.48), (.42, -.45, 1.42), (.34, -.45, 1.28), (.32, -.92, 1.46)], "tooth"); both([(.52, -.45, 1.26), (.62, -.45, 1.2), (.56, -.45, 1.1), (.56, -.70, 1.2)], "tooth")
done("head", .45, .5)
# the jaw hangs from its hinge (the origin), which lies at (0, -.36, .55) of the head
hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.62, .04, -.1), (.58, -.04, .55), (.36, -.06, .92), (.52, -.34, 0), (.42, -.36, .55), (.24, -.36, .85))], "cut", W * .95)
hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.44, .02, 0), (.40, .02, .5), (.22, .01, .76), (.3, .10, .25))], "ink", V(3.4, 2.0, 2.4)); both([(.22, -.05, .86), (.38, -.05, .78), (.30, -.05, .68), (.30, .30, .80)], "tooth")
for x, l in ((0, .85), (-.22, .55), (.22, .55)): d = V(x * .6, -1, .15); o = V(x, -.3, .62); hull([o + v for v in (V(-.16, 0, .1), V(.16, 0, .1), V(0, 0, -.18), d * l * .4 + V(.17, 0, 0), d * l * .4 - V(.17, 0, 0), d * l * .4 + V(0, 0, .16), d * l)], "mane", axis=(o, d, l), k=18)
done("jaw", .4, .6)
# the mane: three rows of heavy locks of gold round the head; they sweep back
def lock(a, r0, r1, w, z0, z1, col):
    c = V(math.sin(a), math.cos(a), 0); s = V(math.cos(a), -math.sin(a), 0); f = V(0, 0, 1); b, t = c * r0 + f * z0, c * r1 + f * z1; d = t - b; m = b + d * .42 + f * .16; hull([b - s * w * .75, b + s * w * .75, b + f * .22, b - f * .28, m - s * w, m + s * w, m + f * .16, m - f * .26, t], "mane", col, METAL, axis=(b, d, np.linalg.norm(d)), k=18)
wild = lambda q=.22: 1 + (R.rand() - .5) * 2 * q
for n_, r0, r1, more, w, z0, z1, tone, off in ((11, .78, 1.58, .62, .40, .30, .05, 1.10, .5), (13, .95, 1.98, .85, .47, -.05, -.62, .92, 0), (10, .9, 1.95, .70, .60, -.45, -1.55, .74, .5)):
    for i in range(n_): a = T * (i + off + (R.rand() - .5) * .45) / n_; low = (.5 - .5 * math.cos(a)) ** 1.4; q = wild(); lock(a, r0, r0 + (r1 + more * low - r0) * q, w * wild(.15), z0, z1 - .55 * (1 - low) * (n_ > 11) + (.35 * low if n_ == 13 else 0), W * tone * wild(.07))
done("mane", .5, .55)
# ================================================================== the slab, in the eight wedges it wants to break into; all of them round the place where the hammer hits it
C = V(0, 1.35); RIM = [(-1.32, 0), (.10, -.02), (1.36, 0), (1.44, 1.15), (1.12, 2.12), (.30, 2.62), (-.72, 2.44), (-1.42, 1.62)]; TH = .37
for i in range(8):
    a, b = V(RIM[i]), V(RIM[(i + 1) % 8]); m = (a + b) / 2; o = unit(m - C) * .07; g = lambda p, z: V(p[0], p[1], z); mid = C + (a + b - 2 * C) * .42; k = 15
    for s in (1, -1):
        z = TH * s; e = lambda p: p + (C - p) * .055; f = [g(C, z), g(e(a), z + .05 * s), g(e(b), z + .05 * s)]; f = f if s > 0 else f[::-1]; pts = [f[0], f[1], f[2], f[2]]; quad(pts, [(AT["stone"][0] + 48 + p[0] * k * s, AT["stone"][1] + 88 - p[1] * k) for p in pts], W * (1.02 if s > 0 else .85))
        f = [g(e(a), z + .05 * s), g(a, z * .72), g(b, z * .72), g(e(b), z + .05 * s)]; f = f if s > 0 else f[::-1]; quad(f, skin(f, V(0, 0, s), "dark"), W * 1.35)
    f = [g(a, -TH * .72), g(b, -TH * .72), g(b, TH * .72), g(a, TH * .72)]; quad(f, skin(f, g(unit(m - C), 0), "stone"), W * .9)
    for p, q in ((a, C), (C, b)):                                                # a geode: stone outside, and between it a jagged ridge of crystal (inside the slab it hides in its neighbour)
        n = g(unit(V(p[1] - q[1], q[0] - p[0])), 0); z = TH * .55
        for z0, z1 in ((TH, z), (-z, -TH)): f = [g(p, z0), g(p, z1), g(q, z1), g(q, z0)]; quad(f, skin(f, n, "cut"), W * .95)
        l = [p + (q - p) * k for k in (0, .3, .55, .8, 1)]; far = [np.linalg.norm(k - C) for k in l]; h = [0] + [far[k] * (.07 + .10 * R.rand()) for k in (1, 2, 3)] + [0]; mid = [g(l[k], (R.rand() - .5) * .16 * (0 < k < 4)) + n * h[k] for k in range(5)]
        for k in range(4):
            for f, w in (([g(l[k], z), mid[k], mid[k + 1], g(l[k + 1], z)], 1.15), ([mid[k], g(l[k], -z), g(l[k + 1], -z), mid[k + 1]], .85)): quad(f, skin(f, n, "crys"), W * (w * (.85 + .3 * R.rand())))
    done(f"wedge{i}", .1, .95)
# ================================================================== the millstone: it stands on its edge and rolls along z; its axis is x, its middle the origin
N = 16
def wheel(rows, cell, face=None, col=W, kind=MATTE):
    for (r0, x0), (r1, x1) in zip(rows, rows[1:]):
        for i in range(N):
            p = lambda r, x, j: V(x, math.cos(T * j / N) * r, math.sin(T * j / N) * r); f = [p(r0, x0, i), p(r0, x0, i + 1), p(r1, x1, i + 1), p(r1, x1, i)]; n = unit(np.cross(f[2] - f[0], f[3] - f[1])); want = V((x0 + x1) * (3 if face else 0), 0, 0) + (0 if face else 1) * (f[0] + f[1] + f[2] + f[3]) * V(0, 1, 1)
            if n @ want < 0: f = [f[j] for j in (1, 0, 3, 2)]
            if face: x, y, *_ = AT["mill"]; uv = [(x + 31.8 + q[2] * 26.4 * np.sign(x0), y + 31.8 - q[1] * 26.4) for q in f]
            else: l = T * max(r0, r1) / N * 16; uv = fit(cell, [(0, 0), (l, 0), (l, 15 * math.hypot(r1 - r0, x1 - x0)), (0, 15 * math.hypot(r1 - r0, x1 - x0))], (i * .31, .5))
            quad(f, uv, col, kind)
for s in (1, -1): wheel([(.27, .24 * s), (.62, .30 * s), (1.08, .25 * s)], "mill", True); wheel([(1.08, .25 * s), (1.15, .17 * s)], "stone", col=W * 1.1); wheel([(1.15, .17 * s), (1.20, .15 * s)], "iron", col=W * .8, kind=METAL)
wheel([(1.20, -.15), (1.20, .15)], "iron", kind=METAL)
for i in range(N): f = [V(x, math.cos(T * j / N) * .27, math.sin(T * j / N) * .27) for x, j in ((-.24, i), (-.24, i + 1), (.24, i + 1), (.24, i))]; n = np.cross(f[2] - f[0], f[3] - f[1]); f = f if n @ (f[0] * V(0, 1, 1)) < 0 else [f[j] for j in (1, 0, 3, 2)]; quad(f, skin(f, V(0, 1, 0), "dark"), W * .7)
done("millstone", .25, .6)
# ================================================================== the arch: a hewn block for its feet, a wedge for its bow (origin = the middle of the bow; it stands at the very top, 20 degrees wide), and the keystone
stone(-.50, .50, 0, .80, -.52, .52, "hewn", .07); done("block", .15, .85)
def bow(r0, r1, half, z, cell, c=.05, **q): hull([(math.sin(a) * r, math.cos(a) * r, w) for r, da, dz in ((r0, c / r0, 0), (r0 + c, 0, 0), (r0, 0, c), (r1, c / r1, 0), (r1 - c, 0, 0), (r1, 0, c)) for s in (1, -1) for a in [s * (half - da)] for w in (z - dz, dz - z)], cell, **q)
bow(1.62, 2.58, math.radians(9.9), .50, "hewn"); done("bow", .15, .85)
hull([(s * x, y, z * t) for s in (1, -1) for t in (1, -1) for x, y, z in ((.22, 1.38, .60), (.27, 1.34, .52), (.48, 2.80, .60), (.50, 2.72, .66), (.42, 2.92, .56), (.24, 1.44, .66), (.45, 2.84, .64))], "hewn", W * 1.1); hull([(s * x, y, z * t) for s in (1, -1) for t in (1, -1) for x, y, z in ((.54, 2.84, .70), (.54, 3.00, .70), (.46, 3.08, .60))], "gold", W, METAL)
done("keystone", .2, .8)
# ================================================================== amethyst: a small and a tall fan of crystals; they lean outwards (+z)
def fan(rows): lump((0, -.02, 0), (.42, .20, .36), "dark", 9, col=W * 1.1); [shard(f, d, l, h) for f, d, l, h in rows]
fan((((0, 0, 0), (.05, 1, .30), 1.05, .15), ((-.20, 0, .02), (-.55, .9, .15), .72, .11), ((.20, 0, .06), (.60, .85, .35), .62, .10))); done("fan", .3, .6)
fan((((0, 0, 0), (.02, 1, .38), 1.90, .24), ((-.24, 0, .04), (-.42, 1, .30), 1.35, .17), ((.26, 0, .0), (.46, 1, .22), 1.18, .16), ((-.10, 0, .22), (-.12, .8, .85), .85, .13), ((.14, 0, .24), (.75, .75, .75), .62, .10))); done("spire", .4, .55)
# ================================================================== the old road: three worn slabs, 2.5 wide and 1.3 long; hinged at their near edge (z 0); the ruts run along z. Then the milestone
for i, (w, skew) in enumerate(((1.25, .05), (1.19, -.07), (1.28, .02))):
    c = .06; o = [(-w, 0 + abs(skew)), (-w + .16, 0), (w - .1, 0), (w, .12), (w - abs(skew), 1.16), (w - .2, 1.26), (-w + .12, 1.25), (-w - .02, 1.1)]; top = [V(x * .965, .27, z * .95 + .03) for x, z in o]; mid = [V(x, .20, z) for x, z in o]; bot = [V(x * .96, 0, z * .95 + .03) for x, z in o]
    x, y, a, b = AT["pave"]; pv = lambda p: (x + 32 + p[0] * 24.6, y + 47 - p[2] / 1.27 * 46)
    for f in ([1, 0, 7, 6], [2, 1, 6, 5], [3, 2, 5, 4]): quad([top[j] for j in f], [pv(top[j]) for j in f], W * (1.04, .97, 1.08)[i]); quad([bot[j] for j in f][::-1], [pv(bot[j]) for j in f][::-1], W * .55)
    for j in range(8): k = (j + 1) % 8; quad([bot[j], bot[k], mid[k], mid[j]][::-1], skin([bot[j], bot[k], mid[k], mid[j]][::-1], unit(np.cross(bot[k] - bot[j], V(0, -1, 0))), "stone"), W * .82); quad([mid[j], mid[k], top[k], top[j]][::-1], skin([mid[j], mid[k], top[k], top[j]][::-1], V(0, 1, 0), "stone"), W * 1.12)
    done(f"slab{i}", .1, .95)
P = [(math.cos(a) * .36, .98 + math.sin(a) * .36) for a in np.linspace(math.pi, 0, 7)]; P = [(-.40, .0), *P, (.40, .0)]; x, y, a, b = AT["mark"]; uv = lambda p: (x + 16 + p[0] * 38, y + 46 - p[1] / 1.34 * 45)
for s in (1, -1): q = [V(u, v, .17 * s) for u, v in P]; [quad(f if s > 0 else [f[j] for j in (1, 0, 3, 2)], [uv(p) if s > 0 else uv((-p[0], p[1])) for p in (f if s > 0 else [f[j] for j in (1, 0, 3, 2)])], W * 1.05) for f in ([q[i], q[8 - i], q[7 - i], q[i + 1]] for i in range(4))]
for (u0, v0), (u1, v1) in zip(P, P[1:]): f = [V(u0, v0, -.17), V(u0, v0, .17), V(u1, v1, .17), V(u1, v1, -.17)]; quad(f, skin(f, unit(V(v0 - v1, u1 - u0, 0)), "stone"), W * .9)
stone(-.52, .52, -.10, .16, -.28, .28, "dark", .05, col=W * 1.3); [lump((a, .10, b), (.20, .13, .16), "moss", 8) for a, b in ((-.42, .22), (.40, -.2))]; done("milestone", .15, .8)
# ================================================================== a clod with turf on it, and a chip of stone
lump((0, 0, 0), (.24, .17, .21), "earth", 10, k=20, top=("turf", .55, 1)); done("clod", .1, 1); lump((0, 0, 0), (.22, .15, .19), "stone", 9, k=20); done("chip", .1, 1)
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
            if kind & 7 == GLOW: shade.append(col); continue
            t = unit(np.cross(n, V(.31, .87, .39))); b = np.cross(n, t); a_ = x + (mid - x) * .12 + n * .012; hit = 0
            for g in golden: h = tree.ray_cast(Vector(a_), Vector(t * g[0] + b * g[1] + n * g[2]), far); hit += (1 - h[3] / far) if h[0] is not None else 0
            shade.append(col * mix(1, low, min(1, 1.6 * hit / len(golden))))
        out.append((p, uv, shade, prt, kind))
    me = bpy.data.meshes.new(name); me.from_pydata([(x[0], -x[2], x[1]) for f in out for x in f[0]], [], [[4 * i + k for k in range(4)] for i in range(len(out))]); uvl = me.uv_layers.new(name="UVMap"); cl = me.color_attributes.new("Col", "FLOAT_COLOR", "CORNER")
    for i, f in enumerate(out):
        for k in range(4): uvl.data[4 * i + k].uv = (f[1][k][0] / SW, 1 - f[1][k][1] / SH); cl.data[4 * i + k].color = (*f[2][k], 1)
    me.materials.append(mat); ob = bpy.data.objects.new(name, me); bpy.context.collection.objects.link(ob); ob.location.x = X; X += 4; print(name, len(out), "faces", flush=True)
    raw = b"".join(struct.pack(">12h8h", *(int(round(v * 2000)) for x in f[0] for v in x), *(int(round(v)) for x in f[1] for v in (x[0] * 4096 / SW, x[1] * 4096 / SH))) + bytes(int(round(255 * min(1, max(0, v)))) for x in f[2] for v in x) + bytes((f[3], f[4])) for f in out); s = base64.b64encode(gzip.compress(raw, 9, mtime=0)).decode()
    lines.append(f"    static final Props.Model {name.upper()} = Props.read({len(out)}, {max(f[3] for f in out) + 1},\n            " + "\n            + ".join(f'"{s[i:i + 230]}"' for i in range(0, len(s), 230)) + ");")
bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, "kit.blend"))
open(sys.argv[1], "w", encoding="utf8").write("package com.newuniverse.nusmp.vfx.client.follower.magic;\n\n/** The Granite Warden's solid things, modelled in Blender: docs/owner/art/follower_rework/granite_warden/kit/make_kit.py writes this file. Drawn by {@link Props#thing}. */\nfinal class GraniteModels {\n    private GraniteModels() {}\n\n" + "\n".join(lines) + "\n}\n")
