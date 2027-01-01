"""Models the solid things of the Nightfall Huntress's attacks in Blender: the moon with real craters (whole, with a hole shot through it, broken pieces), the moon arrow, the hook arrow and the gold ring, the swinging moon blade and its chain, the street lantern, the bat (body, two wing joints, folded),
the snare tree and its bell, the panther (trunk, head, jaw, two joints a leg; the tail is bent by the game), the hunter's blind, the well with crank and bucket, the long arrow and the quiver.
Unwraps them onto magic_kit_huntress.png, bakes the soft shade of joints into the corners' colours, saves kit.blend beside this file and writes HuntressModels.java (drawn by Props.thing, the bent ones by HuntressMoves.bent).
  <python with bpy> make_kit.py <HuntressModels.java to write> <magic_kit_huntress.png> [name of a preview folder]
The modelling helpers (hull, loft, skin ...) and the export are the Granite Warden's (granite_warden/kit/make_kit.py, read, not changed). Blocks, y up, the front looks along +z."""
import math, os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE); sys.dont_write_bytecode = True
src = open(os.path.join(HERE, "../../granite_warden/kit/make_kit.py"), encoding="utf8").read(); a, b = src.index("# ================================================================== the lion"), src.index("# ------------------------------------------------------------------ into Blender")
TAIL = src[b:]
exec(src[:a].replace("HERE = os.path.dirname(os.path.abspath(__file__)); ", ""))
from mathutils import Matrix
def tub(rows, cell, sides=5, **q): loft(path([(c, r, r) for c, r in rows], sides), cell, **q)
def face(f, uv, want, col=W, kind=MATTE):
    """one face whose outside looks along `want`"""
    f = [V(p) for p in f]; n = np.cross(f[2] - f[0], f[3] - f[1])
    if n @ V(want) < 0: f, uv, col = [f[i] for i in (1, 0, 3, 2)], [uv[i] for i in (1, 0, 3, 2)], (col if np.ndim(col[0]) == 0 else [col[i] for i in (1, 0, 3, 2)])
    quad(f, uv, col, kind)
def spot(cell, u, v): x, y, w, h = AT[cell]; e = 1.2 if cell == "leaf" else .2; return x + e + (w - 2 * e) * u, y + e + (h - 2 * e) * v      # a cut-out keeps clear of the cells next to it
def turned(n, rows, cell, rep=1, col=W, kind=MATTE, out=1, c=(0, 0, 0), v=None):
    """a turned piece of n sides through (radius, height) rows going up; the picture goes `rep` times round it"""
    for i, ((r0, y0), (r1, y1)) in enumerate(zip(rows, rows[1:])):
        v0, v1 = v[i] if v else (0, 1)
        for k in range(n):
            a0, a1 = T * k / n, T * (k + 1) / n; q = lambda a, r, yy: V(c) + V(math.sin(a) * r, yy, math.cos(a) * r); m = (a0 + a1) / 2; per = n / rep; u0 = (k % per) / per; u1 = min(1, u0 + 1 / per)
            face([q(a0, r0, y0), q(a1, r0, y0), q(a1, r1, y1), q(a0, r1, y1)], [spot(cell, u, 1 - z) for u, z in ((u0, v0), (u1, v0), (u1, v1), (u0, v1))], V(math.sin(m) * (y1 - y0), -(r1 - r0), math.cos(m) * (y1 - y0)) * out, col, kind)
def disc(n, r, yy, cell, up=1, col=W, kind=MATTE, c=(0, 0, 0)):
    p = [V(c) + V(math.sin(T * k / n) * r, yy, math.cos(T * k / n) * r) for k in range(n)]; uv = [spot(cell, .5 + math.sin(T * k / n) * .48, .5 + math.cos(T * k / n) * .48) for k in range(n)]
    for i in range(n // 2 - 1): j = (i, i + 1, n - 2 - i, n - 1 - i); face([p[q] for q in j], [uv[q] for q in j], (0, up, 0), col, kind)
def sheet(p, cell, uv=((0, 1), (1, 1), (1, 0), (0, 0)), col=W, kind=LEAF): quad(p, [spot(cell, *x) for x in uv], col, kind)
def ball(ob_blobs, faces, voxel, cell, k=22., soft=2, tone=1., mirror=True, view=None):
    """balls laid into each other, melted into one skin (voxel remesh), smoothed and thinned out; one unbroken picture lies over all of it, folded back and forth inside its cell"""
    bm = bmesh.new()
    for c, r in ob_blobs: r = V(r, r, r) if np.ndim(r) == 0 else V(r); bmesh.ops.create_icosphere(bm, subdivisions=3, radius=1, matrix=Matrix.Translation(tuple(V(c))) @ Matrix.Diagonal((*map(float, r), 1)))
    me = bpy.data.meshes.new("v"); bm.to_mesh(me); bm.free(); ob = bpy.data.objects.new("v", me); bpy.context.scene.collection.objects.link(ob)
    a = ob.modifiers.new("melt", "REMESH"); a.mode = "VOXEL"; a.voxel_size = voxel; b_ = ob.modifiers.new("soft", "SMOOTH"); b_.iterations = soft; b_.factor = .5
    dg = bpy.context.evaluated_depsgraph_get(); n = len(ob.evaluated_get(dg).data.polygons); c_ = ob.modifiers.new("thin", "DECIMATE"); c_.ratio = min(1, faces / n * .92); c_.use_symmetry = mirror; c_.symmetry_axis = "X"; dg = bpy.context.evaluated_depsgraph_get(); bm = bmesh.new(); bm.from_mesh(ob.evaluated_get(dg).to_mesh()); bpy.data.objects.remove(ob)
    bmesh.ops.recalc_face_normals(bm, faces=bm.faces[:]); bmesh.ops.triangulate(bm, faces=bm.faces[:]); bmesh.ops.join_triangles(bm, faces=bm.faces[:], angle_face_threshold=1.0, angle_shape_threshold=1.6, cmp_seam=False, cmp_sharp=False, cmp_uvs=False, cmp_vcols=False, cmp_materials=False)
    x, y, w, h = AT[cell]; f_ = lambda v, n: n / 2 + (n / 2 - .6) * (2 / math.pi) * math.asin(math.sin(v * k / n * math.pi))
    for f in bm.faces:
        p = [V(*v.co) for v in f.verts]; uv = [(x + f_(q[2] + .13, w), y + f_(q[1] + abs(q[0]) * .55, h)) for q in p]
        if len(p) == 3: p, uv = [*p, p[2]], [*uv, uv[2]]
        quad(p, uv, W * tone * (1 + (R.rand() - .5) * .06))
    bm.free()
def limb(rows, step=.4):
    o = []; f = lambda r: V(r, r, r) if np.ndim(r) == 0 else V(r)
    for (a, ra), (b, rb) in zip(rows, rows[1:]): n = max(1, int(np.linalg.norm(V(b) - V(a)) / (step * min(f(ra).min(), f(rb).min()))) + 1); o += [(V(a) + (V(b) - V(a)) * i / n, f(ra) + (f(rb) - f(ra)) * i / n) for i in range(n)]
    return o + [(V(rows[-1][0]), f(rows[-1][1]))]
# ================================================================== the moon, radius 1: the craters painted on the sheet (paint_kit, seed 4) are pressed into the ball where they are painted
g_ = np.random.RandomState(4); CR = []
for i in range(34):
    v = g_.normal(size=3); v[1] *= .8; v /= np.linalg.norm(v); r = (.34, .27, .24, .2)[i] if i < 4 else .07 + .11 * g_.rand() ** 2; CR.append((v, r))
def dent(d):
    d = unit(d); h = 1.
    for v, r in CR:
        q = math.acos(max(-1, min(1, d @ v))) / r
        if q < 1.3: h += -.30 * r * max(0, 1 - q * q) + .14 * r * max(0, 1 - abs(q - 1) * 4)
    return d * h
def luna(nu, nv, hole=0.):
    P = lambda i, j: dent(V(math.sin(math.pi * j / nv) * math.cos(T * i / nu), math.cos(math.pi * j / nv), math.sin(math.pi * j / nv) * math.sin(T * i / nu)))
    for j in range(nv):
        for i in range(nu): f = [P(i, j + 1), P(i + 1, j + 1), P(i + 1, j), P(i, j)]; face(f, [spot("moon", u / nu, v / nv) for u, v in ((i, j + 1), (i + 1, j + 1), (i + 1, j), (i, j))], sum(f))
luna(18, 10); done("moon", .3, .75)
# the same with a round hole shot right through it (along z), its walls dark: the front and the back are rings of faces from the hole to the rim
def holed(n=16, r0=.40):
    rows = [r0, .58, .76, .90, 1.]
    for s in (1, -1):
        for a, b in zip(rows, rows[1:]):
            for k in range(n):
                q = lambda r, t: dent(V(math.cos(t) * r, math.sin(t) * r, s * math.sqrt(max(0, 1 - r * r)) + 1e-6)); t0, t1 = T * k / n, T * (k + 1) / n; f = [q(a, t0), q(a, t1), q(b, t1), q(b, t0)]; face(f, [spot("moon", .5 + .24 * p[0], .5 - .48 * p[1]) for p in f], (f[0] + f[2]) * V(1, 1, 1) + V(0, 0, s * .2))
    for k in range(n):
        t0, t1 = T * k / n, T * (k + 1) / n; z = math.sqrt(1 - r0 * r0) * .97; q = lambda t, z: V(math.cos(t) * r0, math.sin(t) * r0, z); f = [q(t0, -z), q(t1, -z), q(t1, z), q(t0, z)]; face(f, [spot("moon", .1 * u, v) for u, v in ((0, 0), (1, 0), (1, .3), (0, .3))], -(q(t0, 0) + q(t1, 0)), W * .55)
holed(); done("moonhole", .3, .8)
for i, pts in enumerate((((-.5, -.4), (.45, -.5), (.6, .3), (-.1, .6)), ((-.6, -.2), (.2, -.5), (.5, .1), (.0, .45)))):     # broken pieces: a bent crust with its craters, dark behind
    top = [V(x, .30 - .35 * (x * x + z * z), z) for x, z in pts]; low = [V(x * .8, -.12 - .1 * (j % 2), z * .8) for j, (x, z) in enumerate(pts)]; c = V(0, .36, 0)
    for j in range(4): k = (j + 1) % 4; face([top[j], top[k], c, c], [spot("moon", .55 + .16 * p[0] + .2 * i, .5 + .3 * p[2]) for p in (top[j], top[k], c, c)], (0, 1, 0)); face([low[j], low[k], top[k], top[j]], [spot("moon", .1 * u, .2 * v) for u, v in ((0, 1), (1, 1), (1, 0), (0, 0))], top[j] + top[k], W * .6)
    face(low, [spot("moon", .1 * u, .2 * v) for u, v in ((0, 1), (1, 1), (1, 0), (0, 0))], (0, -1, 0), W * .45); done(f"shard{i}", .3, .85)
# ================================================================== arrows: y runs along the shaft, the point is up; the nock at 0
def fletch(y0, y1, r, cell="vane", n=3, turn=0.):
    for k in range(n):
        a = T * (k + turn) / n; o = V(math.sin(a), 0, math.cos(a)); s = V(o[2], 0, -o[0]) * .010
        f = [o * .03 + V(0, y0 + .10, 0), o * .03 + V(0, y1, 0), o * r + V(0, y1 - (y1 - y0) * .45, 0), o * r + V(0, y0 - .04, 0)]; sheet(f, cell, ((0, .5), (.6, .5), (.5, 0), (0, 0)))
def headed(y, l, w, cell="gold", t=.035, col=W): hull([(0, y + l, 0), (w, y + l * .22, 0), (-w, y + l * .22, 0), (0, y + l * .30, t), (0, y + l * .30, -t), (w * .25, y, 0), (-w * .25, y, 0), (0, y, t * .8), (0, y, -t * .8), (w * 1.02, y + l * .06, 0), (-w * 1.02, y + l * .06, 0)], cell, col, METAL)
tub([((0, 0, 0), .030), ((0, 2.45, 0), .036)], "shaft", 5, axis=((0, 0, 0), (0, 1, 0), 2.45)); fletch(.08, .72, .20); headed(2.42, .62, .15); tub([((0, 2.30, 0), .052), ((0, 2.46, 0), .066)], "gold", 5, kind=METAL); done("arrow", .15, .8)
# the moon arrow: a heavier shaft, three claws of gold that hold the moon (its middle lies at y 3.02, radius .42)
tub([((0, 0, 0), .040), ((0, 2.40, 0), .055)], "shaft", 6, axis=((0, 0, 0), (0, 1, 0), 2.4)); fletch(.10, .90, .28, n=4, turn=.5); turned(8, [(.05, 2.30), (.13, 2.40), (.10, 2.52), (.20, 2.62)], "gold", 2, W, METAL); tub([((0, .98, 0), .07), ((0, 1.06, 0), .07)], "gold", 6, kind=METAL)
for k in range(3): a = T * k / 3; tub([(V(math.sin(a) * r, y, math.cos(a) * r), h) for r, y, h in ((.12, 2.54, .05), (.36, 2.66, .05), (.50, 2.95, .042), (.45, 3.22, .010))], "gold", 4, kind=METAL, col=W * 1.1)
done("moonshaft", .15, .8)
# the hook arrow: three barbs bent back and an eye for the rope
tub([((0, 0, 0), .036), ((0, 1.75, 0), .042)], "shaft", 5, axis=((0, 0, 0), (0, 1, 0), 1.75)); fletch(.30, .80, .18); headed(1.72, .42, .10)
for k in range(3): a = T * (k + .5) / 3; tub([(V(math.sin(a) * r, y, math.cos(a) * r), h) for r, y, h in ((.03, 1.86, .045), (.20, 1.92, .042), (.33, 1.78, .034), (.34, 1.56, .006))], "gold", 4, kind=METAL, col=W * 1.05)
tub([(V(math.sin(T * i / 8) * .09, .02 - math.cos(T * i / 8) * .09, 0), .025) for i in range(9)], "gold", 4, kind=METAL); done("hook", .15, .8)
# the ring the sky is pulled through: r 1, lies across y
N = 20; ringx = [(V(math.sin(T * i / N), 0, math.cos(T * i / N))) for i in range(N + 1)]
for i in range(N):
    A, B = ringx[i], ringx[i + 1]
    for j in range(5): p = lambda o, j: o * (1 + .10 * math.cos(T * j / 5)) + V(0, .10 * math.sin(T * j / 5), 0); m = (A + B) / 2 * math.cos(T * (j + .5) / 5) + V(0, math.sin(T * (j + .5) / 5), 0); face([p(A, j), p(B, j), p(B, j + 1), p(A, j + 1)], [spot("gold", u, (.33 * (i % 3) + .33 * v)) for u, v in ((0, 1), (0, 0), (1, 0), (1, 1))], m, W * (1.15 if i % 5 == 0 else 1), METAL)
done("hoop", .2, .8)
# a tassel: a knot, a skirt of gold threads; it hangs from the origin
tub([((0, 0, 0), .05), ((0, -.10, 0), .11), ((0, -.22, 0), .07)], "gold", 6, kind=METAL); turned(6, [(.17, -.85), (.15, -.5), (.07, -.22)], "tassel", 3, W, MATTE, 1, v=((0, .5), (.5, 1))); disc(6, .17, -.85, "tassel", -1, W * .5); done("tassel", .2, .8)
# ================================================================== the moon that swings: a crescent seven wide, horns up; thick at the inner rim, a ridge, then ground to a thin edge below. The chain holds the ring at the origin
M = 26; RO, RI, UP = 3.4, 2.62, 1.42; cy = 2.5
a0 = math.asin(((RO * RO - RI * RI + UP * UP) / (2 * UP)) / RO) ; b0 = math.asin(((RO * RO - RI * RI + UP * UP) / (2 * UP) - UP) / RI)
rows = []
for i in range(M + 1):
    f = i / M; A = -math.pi - a0 + (math.pi + 2 * a0) * f; B = -math.pi - b0 + (math.pi + 2 * b0) * f; o = V(math.cos(A) * RO, math.sin(A) * RO, 0); n = V(math.cos(B) * RI, UP + math.sin(B) * RI, 0); full = min(1, math.sin(math.pi * f) * 1.35); rows.append((n + V(0, cy - 3.8, 0), o + V(0, cy - 3.8, 0), full))
low_ = min(r[1][1] for r in rows)
def across_(r, v, z): return r[0] + (r[1] - r[0]) * v + V(0, 0, z * (.06 + .94 * r[2]))
PRO = ((0, .17), (.12, .24), (.60, .20), (1, .0))
for i in range(M):
    A, B = rows[i], rows[i + 1]; u0, u1 = (i % 13) / 13, (i % 13 + 1) / 13; tone = W * 1.06
    if i >= 13: u0, u1 = 1 - u0, 1 - u1
    for s in (1, -1):
        for (v0, z0), (v1, z1) in zip(PRO, PRO[1:]): f = [across_(A, v0, z0 * s), across_(B, v0, z0 * s), across_(B, v1, z1 * s), across_(A, v1, z1 * s)]; face(f, [spot("cres", u, v) for u, v in ((u0, v0), (u1, v0), (u1, v1), (u0, v1))], (0, 0, s), tone * (1.14 if v1 == 1 else 1), METAL)
    f = [across_(A, 0, -.17), across_(B, 0, -.17), across_(B, 0, .17), across_(A, 0, .17)]; face(f, [spot("gold", u, v) for u, v in ((0, 1), (1, 1), (1, 0), (0, 0))], (A[0] + B[0]) * -1 + V(0, 1.6, 0), W * 1.1, METAL)
mid = rows[M // 2][0]                                                                      # the holder: a boss on the inner rim, a stem up to the ring, two curls beside it
stone(-.42, .42, mid[1] - .22, mid[1] + .30, -.30, .30, "gold", .10, kind=METAL, col=W * 1.08); hull([(x, y, z) for x, y, z in ((-.24, mid[1] + .25, -.16), (.24, mid[1] + .25, -.16), (-.24, mid[1] + .25, .16), (.24, mid[1] + .25, .16), (-.11, -.34, -.09), (.11, -.34, -.09), (-.11, -.34, .09), (.11, -.34, .09))], "gold", kind=METAL)
for s in (1, -1): tub([((s * x, mid[1] + y, 0), r) for x, y, r in ((.30, .1, .10), (.80, .34, .09), (1.02, .78, .07), (.80, 1.05, .055), (.62, .84, .02))], "gold", 5, kind=METAL, col=W * 1.05); quad([V(-.26 * s, mid[1] - .20, .31 * s), V(.26 * s, mid[1] - .20, .31 * s), V(.26 * s, mid[1] + .28, .31 * s), V(-.26 * s, mid[1] + .28, .31 * s)], [spot("plate", *x) for x in ((0, 1), (1, 1), (1, 0), (0, 0))], W, METAL)
tub([(V(math.sin(T * i / 10) * .26, -.14 - math.cos(T * i / 10) * .26, 0), .075) for i in range(11)], "gold", 5, kind=METAL); done("blade", .4, .7)
def link(): 
    p = [V(0, 0, 0)] * 0; H_, R_ = .30, .20
    for i in range(5): a = math.pi * i / 4; p.append(V(math.cos(a) * R_, H_ + math.sin(a) * R_, 0))
    for i in range(5): a = math.pi + math.pi * i / 4; p.append(V(math.cos(a) * R_, -H_ + math.sin(a) * R_, 0))
    n = len(p)
    for i in range(n):
        A, B = p[i], p[(i + 1) % n]; out_ = lambda q: unit(q - V(0, max(-H_, min(H_, q[1])), 0))
        for j in range(4): c = lambda q, j: q + (out_(q) * math.cos(T * (j + .5) / 4) + V(0, 0, 1) * math.sin(T * (j + .5) / 4)) * .085; m = (out_(A) + out_(B)) / 2 * math.cos(T * (j + 1) / 4) + V(0, 0, 1) * math.sin(T * (j + 1) / 4); face([c(A, j), c(B, j), c(B, j + 1), c(A, j + 1)], [spot("gold", u, .1 * i + .1 * v) for u, v in ((0, 1), (0, 0), (1, 0), (1, 1))], m, W * 1.05, METAL)
link(); done("link", .2, .85)
# ================================================================== the street lantern, 3.9 high: a stepped foot, a fluted post with two rings, a ladder bar, the cage of the lamp with a pointed roof. The four panes are a thing of their own
turned(6, [(.42, 0), (.38, .20), (.17, .50), (.10, .82)], "iron", 2, W * 1.15, METAL); turned(5, [(.085, .80), (.070, 2.42)], "iron", 1, W * 1.1, METAL); turned(6, [(.07, 1.98), (.125, 2.06), (.07, 2.16)], "gold", 1, W * .9, METAL)
tub([((-.46, 2.30, 0), .04), ((.46, 2.30, 0), .04)], "iron", 3, kind=METAL); turned(6, [(.07, 2.40), (.27, 2.60), (.20, 2.67)], "iron", 2, W * 1.1, METAL)
q4 = [V(sx_ * 1., 0, sz_ * 1.) for sx_, sz_ in ((1, 1), (1, -1), (-1, -1), (-1, 1))]
for p in q4: tub([(p * .17 + V(0, 2.64, 0), .030), (p * .27 + V(0, 3.32, 0), .032)], "iron", 3, kind=METAL)
hull([p * .37 + V(0, 3.30, 0) for p in q4] + [p * .37 + V(0, 3.38, 0) for p in q4] + [p * .10 + V(0, 3.66, 0) for p in q4], "iron", W * 1.2, METAL); turned(5, [(.12, 3.64), (.13, 3.76), (.0, 3.98)], "gold", 1, W, METAL); done("post", .4, .7)
for i in range(4): a, b = q4[i], q4[(i + 1) % 4]; f = [a * .165 + V(0, 2.67, 0), b * .165 + V(0, 2.67, 0), b * .262 + V(0, 3.29, 0), a * .262 + V(0, 3.29, 0)]; face(f, [spot("glass", *x) for x in ((.1, 1), (.9, 1), (1, 0), (0, 0))], a + b)
done("panes", .1, 1.)
for i in range(4): a, b = q4[i], q4[(i + 1) % 4]; f = [a * .165 + V(0, 2.67, 0), b * .165 + V(0, 2.67, 0), (b * .20 + V(0, 2.88 + .1 * (i % 2), 0)), a * .21 + V(0, 3.02 - .1 * (i % 2), 0)]; face(f, [spot("dead", *x) for x in ((.1, 1), (.9, 1), (1, .5), (0, .4))], a + b, W * 1.2)
done("broken", .1, 1.)
hull([(-.10, 0, 0), (.11, .02, 0), (.02, .24, .01), (0, .1, .03)], "glass"); done("glint", .1, 1.)
# ================================================================== the bat: body with ruff, wide ears, small muzzle with fangs, gold eyes, feet; it looks along +z. The left wing (+x): the arm to the wrist, then the fingers; its skin hangs between them in scallops
ball([((0, 0, 0), (.20, .19, .30)), ((0, .06, .22), (.21, .20, .20)), ((0, .13, .42), (.17, .16, .16)), ((0, .08, .56), (.09, .075, .09)), ((0, -.02, -.28), (.12, .11, .14))], 34, .05, "batfur", 40, 1, 1.15)
for s in (1, -1):
    hull([(s * x, y, z) for x, y, z in ((.05, .24, .44), (.17, .18, .42), (.10, .22, .36), (.24, .52, .36), (.15, .50, .35), (.20, .36, .46))], "batfur", W * 1.3); face([V(s * .075, .25, .46), V(s * .165, .21, .445), V(s * .225, .48, .385), V(s * .17, .48, .39)], [spot("wing", *x) for x in ((.4, .9), (.6, .9), (.6, .3), (.4, .3))], (0, .2, 1), W * .9)
    hull([(s * x, y, z) for x, y, z in ((.05, .13, .555), (.13, .17, .535), (.13, .11, .54), (.075, .19, .55), (.09, .145, .585))], "eye", W * 1.2, GEM); hull([(s * x, y, z) for x, y, z in ((.022, .045, .62), (.055, .045, .60), (.04, .04, .57), (.04, -.055, .61))], "bone")
    hull([(s * x, y, z) for x, y, z in ((.05, -.10, -.26), (.10, -.10, -.26), (.07, -.16, -.22), (.07, -.24, -.38), (.09, -.10, -.34))], "leather")
hull([(-.03, .11, .63), (.03, .11, .63), (0, .085, .655), (0, .13, .61)], "mouth"); done("bat", .25, .7)
def web(ribs, k=3):
    """skin between two bones: ribs = rows of points from the front edge to the hem"""
    x, y, w, h = AT["wing"]
    for A, B in zip(ribs, ribs[1:]):
        for i in range(len(A) - 1): f = [V(p) for p in (A[i + 1], B[i + 1], B[i], A[i])]; uv = [(x + 1 + (p[0] * 26) % 62, y + 1 + min(37, abs(p[2] - .15) * 30)) for p in f]; u0 = min(u[0] for u in uv); uv = [(x + 1 + min(61, max(0, p[0] * 26 % 40 if False else (p[0] - min(q[0] for q in f)) * 26 + 6)), v) for p, (_, v) in zip(f, uv)]; quad(f, uv, W * 1.0, LEAF)
for s_, end in ((1, ""), (-1, "r")):                                                        # the left ones, then the right ones, mirrored
    fl = lambda p: V(p) * V(s_, 1, 1)
    web_ = lambda ribs: web([[fl(p) for p in r] for r in ribs]); tub_ = lambda rows, *q, **k: tub([(fl(c), r) for c, r in rows], *q, **k)
    sh, el, wr = V(0, .05, .10), V(.42, .16, -.02), V(.78, .12, .22)
    tub_([(sh, .045), (el, .038), (wr, .032)], "batfur", 4, col=W * 1.5); hem = [V(.10, -.04, -.62), V(.34, -.05, -.50), V(.62, -.04, -.66)]
    web_([[sh, (sh + hem[0]) / 2 + V(0, .06, 0), hem[0]], [(sh + el) / 2 + V(0, .01, 0), V(.27, .10, -.22), hem[1]], [el, V(.50, .12, -.36), hem[2]], [wr, V(.70, .10, -.24), hem[2] + V(.02, 0, .01)]]); done("wing1" + end, .2, .85)
    O = V(0, 0, 0); tips = [V(1.05, .04, .02), V(.92, -.03, -.52), V(.50, -.05, -.86), V(-.14, -.12, -.88)]
    for i, p in enumerate(tips[:3]): b_ = V(p[0] * .5, p[1] * .5 + .10, p[2] * .5 + .03); tub_([(O, .030), (b_, .024), (p, .006)], "batfur", 4, col=W * 1.5)
    hull([(s_ * x, y, z) for x, y, z in ((-.02, .02, .02), (.03, .02, .02), (.0, -.02, .02), (.02, .03, .16))], "bone")
    mids = [V(p[0] * .5, p[1] * .5 + .10, p[2] * .5 + .03) for p in tips[:3]] + [V(-.08, .0, -.42)]; cut = lambda a, b: (a + b) / 2 * .86
    for i in range(3): m = cut(tips[i], tips[i + 1]); q = (mids[i] + mids[i + 1]) / 2 + V(0, .03, 0); web_([[O, mids[i], tips[i]], [O, q, m]]); web_([[O, q, m], [O, mids[i + 1], tips[i + 1]]])
    done("wing2" + end, .2, .85)

# asleep: it hangs head down from the origin, wrapped in its wings, two gold eyes over the edge
loft(path([((0, 0, 0), .05, .04), ((0, -.10, 0), .13, .11), ((0, -.34, 0), .18, .15), ((0, -.54, .01), .16, .14), ((0, -.62, .02), .08, .07)], 6), "wing", W * .62); hull([(x, y, z) for x, y, z in ((-.12, -.55, .02), (.12, -.55, .02), (0, -.55, .14), (0, -.55, -.10), (-.08, -.76, .06), (.08, -.76, .06), (0, -.74, .14), (0, -.72, -.05))], "batfur", W * 1.4)
for s in (1, -1): hull([(s * x, y, z) for x, y, z in ((.05, -.70, .02), (.12, -.68, .02), (.08, -.72, .06), (.13, -.92, .02))], "batfur", W * 1.5); hull([(s * x, y, z) for x, y, z in ((.03, -.665, .125), (.10, -.63, .10), (.095, -.69, .095), (.05, -.62, .13), (.065, -.655, .16))], "eye", W * 1.2, GEM)
for x in (-.05, .05): tub([((x, -.02, 0), .02), ((x, .05, 0), .012)], "leather", 4)
done("sleeper", .2, .75)
# ================================================================== the young black tree, 8 high, straight; the game bends it. Thin branches with twigs in its upper half
part = 0; loft(path([((0, 0, 0), .24, .24), ((.02, .5, 0), .15, .15), ((-.02, 1.6, .02), .125, .125), ((.03, 2.7, -.02), .11, .11), ((0, 3.8, .02), .095, .095), ((.03, 4.9, 0), .08, .08), ((-.02, 6.0, 0), .062, .062), ((.01, 7.0, 0), .045, .045), ((0, 8.0, 0), .018, .018)], 5), "bark", W * 1.6)
for k in range(4): a = T * k / 4 + .4; hull([V(math.sin(a) * .10, .34, math.cos(a) * .10), V(math.sin(a) * .16 + math.cos(a) * .08, .02, math.cos(a) * .16 - math.sin(a) * .08), V(math.sin(a) * .16 - math.cos(a) * .08, .02, math.cos(a) * .16 + math.sin(a) * .08), V(math.sin(a) * .50, 0, math.cos(a) * .50)], "bark", W * 1.5)
for y, a, l in ((3.0, .5, .95), (3.7, 2.7, .90), (4.4, 4.6, .95), (5.1, 1.5, .80), (5.7, 3.5, .75), (6.3, 5.6, .62), (6.9, 2.4, .50)):
    o = V(math.sin(a), 0, math.cos(a)); s = V(o[2], 0, -o[0]); b0_ = V(0, y, 0); e = b0_ + o * l + V(0, l * .75, 0); m_ = b0_ + o * l * .55 + V(0, l * .28, 0); tub([(b0_, .045), (m_, .032), (e, .006)], "bark", 4, col=W * 1.7); tub([(m_, .022), (m_ + o * l * .22 + s * l * .30 + V(0, l * .35, 0), .005)], "bark", 3, col=W * 1.7)
done("tree", .5, .7)
turned(6, [(.235, -.42), (.165, -.32), (.14, -.12), (.03, -.05)], "silver", 2, W * 1.05, METAL, 1); disc(6, .22, -.41, "silver", -1, W * .35); tub([((0, -.07, 0), .03), ((0, .02, 0), .03)], "silver", 3, kind=METAL); lump((0, -.42, 0), .055, "gold", 7, kind=METAL); done("bell", .2, .8)
# ================================================================== the panther, as tall as a horse at the shoulder (1.75); trunk with neck in one skin: the origin on the ground under its middle, it looks along +z
ball(limb([((0, 1.42, -1.02), (.36, .38, .30)), ((0, 1.36, -.62), (.38, .36, .34)), ((0, 1.32, -.10), (.39, .37, .36)), ((0, 1.36, .42), (.41, .43, .36)), ((0, 1.50, .82), (.33, .36, .28)), ((0, 1.72, 1.10), (.22, .25, .22)), ((0, 1.86, 1.30), (.20, .21, .20))]) + [((s * .24, 1.44, -1.00), (.20, .36, .32)) for s in (1, -1)] + [((s * .27, 1.42, .52), (.18, .40, .28)) for s in (1, -1)] + [((0, 1.70, .55), (.14, .14, .26)), ((0, 1.62, -.95), (.18, .16, .24))], 210, .07, "fur", 26, 2, 1.25); done("trunk", .5, .62)
# head: the origin is the nape; long skull, broad muzzle, brow; round ears; gold eyes; the lower jaw hangs at (0, -.13, .22)
ball([((0, .02, .08), (.215, .20, .22)), ((0, .04, .26), (.205, .165, .20)), ((0, -.01, .46), (.135, .10, .16)), ((.055, -.045, .55), (.075, .065, .08)), ((-.055, -.045, .55), (.075, .065, .08)), ((.13, -.04, .24), (.10, .11, .12)), ((-.13, -.04, .24), (.10, .11, .12)), ((.085, .13, .32), (.06, .04, .07)), ((-.085, .13, .32), (.06, .04, .07))], 112, .042, "fur", 26, 1, 1.35)
for s in (1, -1):
    hull([(s * x, y, z) for x, y, z in ((.08, .16, .04), (.20, .10, .03), (.13, .14, -.05), (.11, .31, .0), (.19, .29, -.01), (.22, .20, .01))], "fur", W * 1.5); face([V(s * .10, .17, .045), V(s * .19, .13, .04), V(s * .185, .26, .015), V(s * .125, .28, .02)], [spot("mouth", *x) for x in ((.4, .9), (.6, .9), (.6, .5), (.4, .5))], (0, .3, 1), W * .6)
    hull([(s * x, y, z) for x, y, z in ((.075, .065, .435), (.155, .10, .375), (.15, .055, .39), (.095, .115, .41), (.12, .08, .435))], "eye", W * 1.25, GEM); hull([(s * x, y, z) for x, y, z in ((.05, -.09, .60), (.09, -.09, .58), (.065, -.09, .56), (.068, -.22, .585))], "bone", W * 1.1)
hull([(-.05, .015, .60), (.05, .015, .60), (0, -.035, .635), (0, .02, .56), (-.03, -.02, .62), (.03, -.02, .62)], "mouth", W * .8); face([V(-.11, -.10, .22), V(.11, -.10, .22), V(.09, -.095, .58), V(-.09, -.095, .58)], [spot("mouth", *x) for x in ((0, 0), (1, 0), (1, 1), (0, 1))], (0, -1, 0)); done("head", .25, .65)
hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.12, .02, 0), (.10, -.07, .02), (.085, .02, .32), (.05, -.06, .32), (.04, .01, .38))], "fur", W * 1.4); face([V(-.10, .025, .02), V(.10, .025, .02), V(.07, .025, .33), V(-.07, .025, .33)], [spot("mouth", *x) for x in ((0, 0), (1, 0), (1, 1), (0, 1))], (0, 1, 0), W * 1.1); [hull([(s * .05, .02, .30), (s * .075, .02, .28), (s * .055, .02, .27), (s * .058, .12, .29)], "bone") for s in (1, -1)]; done("jaw", .2, .8)
ball(limb([((0, .06, 0), (.17, .26, .23)), ((0, -.28, .01), (.14, .20, .17)), ((0, -.60, -.02), (.105, .11, .12))]), 44, .05, "fur", 26, 1, 1.2, False); done("arm", .3, .75)         # shoulder to elbow .62
ball(limb([((0, .02, 0), .11), ((0, -.30, .02), .088), ((0, -.58, .03), (.085, .06, .09)), ((0, -.625, .12), (.115, .062, .13))]), 48, .04, "fur", 26, 1, 1.2, False); [hull([(x - .022, -.65, .22), (x + .022, -.65, .22), (x, -.60, .20), (x, -.665, .31)], "bone") for x in (-.07, 0, .07)]; done("paw", .2, .8)
ball(limb([((0, .02, .02), (.20, .32, .30)), ((0, -.32, .10), (.16, .19, .20)), ((0, -.56, .16), (.11, .11, .12))]), 44, .05, "fur", 26, 1, 1.2, False); done("thigh", .3, .75)      # hip to knee .58
ball(limb([((0, .02, 0), .115), ((0, -.24, -.14), .085), ((0, -.36, -.19), .080), ((0, -.62, -.10), .076), ((0, -.70, -.04), (.078, .055, .08)), ((0, -.725, .05), (.105, .058, .13))]), 52, .04, "fur", 26, 1, 1.2, False); [hull([(x - .02, -.75, .15), (x + .02, -.75, .15), (x, -.70, .13), (x, -.765, .23)], "bone") for x in (-.065, 0, .065)]; done("shank", .2, .8)
loft(path([((0, 0, 0), .10, .10), ((0, .4, 0), .075, .075), ((0, .8, 0), .065, .065), ((0, 1.2, 0), .062, .062), ((0, 1.6, 0), .065, .065), ((0, 1.85, 0), .055, .055), ((0, 2.0, 0), .01, .01)], 5), "fur", W * 1.3); done("tail", .2, .9)
# ================================================================== the hunter's blind: a half shell of bent black branches, open behind; the slit lies in front (+z) between .95 and 1.45. Origin on the ground under the follower. Layers: 0 ribs, 1 rails, 2 cloth, 3 leaves
def rib(a, h, r, lean, thick=.07): o = V(math.sin(a), 0, math.cos(a)); return [(o * (r + .12 * math.sin(q * math.pi)) * (1 - lean * q ** 2.2) + V(0, h * math.sin(q * math.pi / 2 * .98), 0), thick * (1 - .75 * q)) for q in (0, .22, .45, .68, .86, 1)]
part = 0; front = [(-1.02, .95), (-.62, .92), (-.22, .90), (.22, .90), (.62, .92), (1.02, .95)]
for i, (a, h) in enumerate(front): tub(rib(a, h, 1.62, .02 * (i % 2)), "bark", 4, col=W * 1.8)
for a in (1.42, 1.86, 2.32, -1.42, -1.86, -2.32, math.pi): tub(rib(a, 2.75, 1.60, .62, .085), "bark", 4, col=W * 1.7)
for a in (-1.18, 1.18): tub([(V(math.sin(a) * 1.62, 0, math.cos(a) * 1.62), .10), (V(math.sin(a) * 1.70, 1.0, math.cos(a) * 1.70), .085), (V(math.sin(a) * 1.55, 1.7, math.cos(a) * 1.55), .07), (V(math.sin(a) * 1.05, 2.35, math.cos(a) * 1.10), .055), (V(math.sin(a) * .35, 2.70, math.cos(a) * .5), .02)], "bark", 5, col=W * 1.8)
def rail(a0, a1, y, r, n=7, wob=.05, thick=.045): tub([(V(math.sin(a) * r, y + wob * math.sin(i * 2.1 + y * 5), math.cos(a) * r), thick) for i, a in enumerate(np.linspace(a0, a1, n))], "bark", 4, col=W * 2)
part = 1; rail(-1.25, 1.25, .30, 1.66); rail(-1.25, 1.25, .72, 1.70); rail(-1.22, 1.22, 1.52, 1.56, 7, .03); rail(1.2, 2 * math.pi - 1.2, .55, 1.70, 9); rail(1.2, 2 * math.pi - 1.2, 1.25, 1.62, 9); rail(1.2, 2 * math.pi - 1.2, 1.95, 1.28, 9)
part = 2; x_, y_, w_, h_ = AT["coat"]
for k in range(10):                                                                         # dark cloth in swags inside the ribs: low in front, up over the back
    a0_, a1_ = -math.pi + T * k / 10 + T / 20, -math.pi + T * (k + 1) / 10 + T / 20; am = (a0_ + a1_) / 2; am = (am + math.pi) % T - math.pi; high = abs(am) > 1.2; rows_ = ((.0, 1.55), (.55, 1.60), (1.25, 1.52), (1.9, 1.20), (2.35, .82)) if high else ((.0, 1.52), (.45, 1.58), (.84, 1.56))
    for (h0, r0), (h1, r1) in zip(rows_, rows_[1:]): q = lambda a, h, r: V(math.sin(a) * r, h, math.cos(a) * r); face([q(a0_, h0, r0), q(a1_, h0, r0), q(a1_, h1, r1), q(a0_, h1, r1)], [spot("coat", u, 1 - v) for u, v in ((.2 * (k % 5), h0 / 2.4), (.2 * (k % 5) + .2, h0 / 2.4), (.2 * (k % 5) + .2, h1 / 2.4), (.2 * (k % 5), h1 / 2.4))], V(math.sin(am), 0, math.cos(am)), W * 1.1, LEAF)
done("hide", .6, .62)
def bunch(c, o, s_, turn): o = unit(V(o)); s = unit(np.cross(V(0, 1, 0), o)); u = np.cross(o, s); c = V(c); X_ = (s * math.cos(turn) + u * math.sin(turn)) * s_; Y_ = (u * math.cos(turn) - s * math.sin(turn)) * s_ * .84; sheet([c - X_ - Y_ + o * .06, c + X_ - Y_ + o * .06, c + X_ + Y_ - o * .04, c - X_ + Y_ - o * .04], "leaf", col=W * (.70 + .65 * R.rand()))
part = 0
for i in range(30):
    a = -math.pi + T * (i * .61803 % 1); f_ = abs(a) < 1.15; h = (.15 + .72 * R.rand()) if f_ else .2 + 2.3 * R.rand(); r = 1.74 if h < 1.3 else 1.74 - (h - 1.3) * .62; o = V(math.sin(a), .15 if h < 1.3 else .7, math.cos(a)); part = 1 + int(h / 2.6 * 5); bunch((math.sin(a) * r, h, math.cos(a) * r), o + (R.rand(3) - .5) * .5, .46 + .20 * R.rand(), R.rand() * T)
for a in np.linspace(-1.1, 1.1, 5): part = 4; bunch((math.sin(a) * 1.60, 1.66, math.cos(a) * 1.60), (math.sin(a), .5, math.cos(a)), .34, R.rand() * 6)
done("foliage", .2, .85)
tub([((math.cos(a) * .24, math.sin(a) * .24, 0), r) for a, r in zip(np.linspace(.6, 5.3, 9), (.008, .03, .05, .062, .068, .062, .05, .03, .008))], "gold", 5, kind=METAL, col=W * 1.1); tub([((-.24, 0, 0), .03), ((-.24, .32, -.05), .03), ((-.18, .42, -.12), .03)], "gold", 4, kind=METAL); done("crook", .1, .9)
loft(path([((0, 0, 0), .06, .06), ((.02, .6, 0), .045, .045), ((-.02, 1.2, 0), .035, .035), ((0, 1.8, 0), .008, .008)], 4), "bark", W * 1.9)
for y, s in ((.55, 1), (.9, -1), (1.25, 1)): tub([((0, y, 0), .022), ((s * .26, y + .26, .05), .004)], "bark", 3, col=W * 1.9)
for y in (1.0, 1.4, 1.75): bunch((0, y, 0), (0, .2, 1), .24, y * 3)
done("twig", .2, .85)
# ================================================================== the well: a round wall of old stones 1.05 high (r 1.25), mossy cap, two posts, an axle with a crank of its own, a gabled roof of shingles. 3.6 high
turned(14, [(1.30, 0), (1.24, .45), (1.25, .92)], "stone", 2, W * 1.1, v=((0, .5), (.5, 1))); turned(14, [(1.25, .90), (1.36, .94), (1.36, 1.10), (1.02, 1.12)], "moss", 7, W * 1.1); turned(14, [(1.00, .10), (1.02, 1.12)], "stone", 2, W * .42, MATTE, -1); disc(14, 1.01, .30, "water", 1, W * 1.0)
for i in range(6): a = 1.1 * i + .3; stone(math.sin(a) * 1.30 - .16, math.sin(a) * 1.30 + .16, .0, .18 + .08 * (i % 2), math.cos(a) * 1.30 - .14, math.cos(a) * 1.30 + .14, "stone", .05)
part = 1
for s in (1, -1): stone(s * 1.16 - .10, s * 1.16 + .10, .85, 2.75, -.11, .11, "wood", .03, col=W * 1.25); hull([(s * x, y, z) for x, y in ((1.12, 2.05), (1.12, 2.25), (.62, 2.70), (.78, 2.70)) for z in (-.05, .05)], "wood", W * 1.1)
stone(-1.42, 1.42, 2.66, 2.84, -.09, .09, "wood", .03, col=W * 1.1)
x, y, w, h = AT["shingle"]; part = 2                                                       # the roof: two slopes, thick, a ridge, gables of boards
for s in (1, -1):
    P_ = lambda x, f, d=0.: V(x, 3.62 - .95 * f + d * .8, s * (.98 * f + d * .6)); n_ = 4
    for i in range(n_): x0, x1 = -1.55 + 3.1 * i / n_, -1.55 + 3.1 * (i + 1) / n_; [face([P_(x0, f1), P_(x1, f1), P_(x1, f0), P_(x0, f0)], [spot("shingle", (.5 * (i % 2)) + .5 * u, .5 * j + .5 * v) for u, v in ((0, 1), (1, 1), (1, 0), (0, 0))], (0, 1, s), W * 1.15) for j, (f0, f1) in enumerate(((0, .5), (.5, 1)))]
    face([P_(-1.55, 1, -.12), P_(1.55, 1, -.12), P_(1.55, 1), P_(-1.55, 1)], [spot("wood", *q) for q in ((0, .4), (1, .4), (1, 0), (0, 0))], (0, 0, s), W * 1.2); face([P_(-1.50, 1, -.12), P_(1.50, 1, -.12), P_(1.50, 0, -.12), P_(-1.50, 0, -.12)], [spot("wood", *q) for q in ((0, 1), (1, 1), (1, 0), (0, 0))], (0, -1, -s * .8), W * .75)
    for q in (1, -1): face([P_(q * 1.55, 1, -.12), P_(q * 1.55, 1), P_(q * 1.55, 0), P_(q * 1.55, 0, -.12)], [spot("wood", *z) for z in ((0, 1), (0, .6), (1, .6), (1, 1))], (q, 0, 0), W * 1.3)
for q in (1, -1): face([V(q * 1.36, 2.74, .80), V(q * 1.36, 2.74, -.80), V(q * 1.36, 3.50, 0), V(q * 1.36, 3.50, 0)], [spot("wood", *z) for z in ((0, 1), (1, 1), (.5, 0), (.5, 0))], (q, 0, 0), W * .95)
tub([((-1.62, 3.64, 0), .075), ((1.62, 3.64, 0), .075)], "wood", 5, col=W * 1.3); done("well", .6, .55)
tub([((-1.30, 0, 0), .10), ((1.30, 0, 0), .10)], "wood", 6, col=W * 1.2); [tub([((x, 0, 0), .15), ((x + .06, 0, 0), .15)], "iron", 6, kind=METAL) for x in (-.62, .56)]; turned(8, [(.145, -.5), (.145, .5)], "rope", 2, W * 1.1) if False else tub([((-.36, 0, 0), .15), ((.36, 0, 0), .15)], "rope", 7)
tub([((1.28, 0, 0), .05), ((1.52, 0, 0), .05), ((1.54, .46, 0), .045), ((1.56, .48, 0), .045), ((1.92, .48, 0), .05)], "iron", 5, kind=METAL, col=W * 1.3); done("crank", .3, .75)
turned(8, [(.24, 0), (.30, .42)], "wood", 2, W * 1.3); turned(8, [(.255, .07), (.262, .13)], "iron", 2, W * 1.3, METAL); turned(8, [(.297, .32), (.305, .38)], "iron", 2, W * 1.3, METAL); turned(8, [(.22, .02), (.27, .42)], "wood", 2, W * .55, MATTE, -1); disc(8, .24, 0, "wood", -1, W * .6); disc(8, .225, .06, "wood", 1, W * .5)
tub([(V(math.cos(math.pi * i / 6) * .30, .40 + math.sin(math.pi * i / 6) * .36, 0), .022) for i in range(7)], "iron", 4, kind=METAL, col=W * 1.3); done("bucket", .3, .7)
# ================================================================== the quiver: a leather tube with gold bands; six arrows look out of it; its mouth is up, the origin in its middle
turned(7, [(.13, -.50), (.17, .42)], "leather", 1, W * 1.5); disc(7, .13, -.50, "leather", -1); turned(7, [(.165, .36), (.195, .40), (.195, .48), (.16, .50)], "gold", 1, W, METAL); turned(7, [(.130, -.54), (.155, -.50), (.155, -.42), (.135, -.40)], "gold", 1, W, METAL); disc(7, .17, .44, "leather", 1, W * .4)
for i in range(5): a = T * i / 5; c = V(math.sin(a) * .09, 0, math.cos(a) * .09); tub([(c + V(0, .40, 0), .014), (c * 1.4 + V(0, .84, 0), .014)], "shaft", 3); [sheet([c * 1.3 + V(0, .58, 0), c * 1.4 + V(0, .82, 0), c * 1.4 + d_ * .07 + V(0, .84, 0), c * 1.3 + d_ * .07 + V(0, .62, 0)], "vane", ((0, .5), (.6, .5), (.6, 0), (0, 0))) for d_ in (V(math.cos(a), 0, -math.sin(a)), V(-math.cos(a), 0, math.sin(a)))]
done("quiver", .2, .8)
TAIL = TAIL.replace("The Granite Warden's solid things", "The Nightfall Huntress's solid things").replace("granite_warden/kit", "nightfall_huntress/kit").replace("GraniteModels", "HuntressModels").replace("it's", "its")
exec(TAIL)
