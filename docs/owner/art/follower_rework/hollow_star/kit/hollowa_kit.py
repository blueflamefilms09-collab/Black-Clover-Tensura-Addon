"""Models the solid things of nine newer attacks of the Sovereign of Hollow Stars in Blender: dead star and its shells, star nail, the lips of a tear, the bands of a black hole's disc, clods, nine small dead worlds and their pit, lens rings, anchor and chain link, the great dead planet, the plates and the heart of a nova.
Writes HollowAModels.java (drawn by Props.thing) and saves hollowa_kit.blend beside this file.   <python with bpy> hollowa_kit.py <HollowAModels.java to write> <magic_kit_hollowa.png>
The helpers (hull, loft, box, turned) and the baking are the ones of clockwork/kit/make_kit_clock.py, read from there, not changed. Blocks, y up; balls stand round their own middle."""
import os, re, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE); sys.dont_write_bytecode = True
SRC = open(os.path.join(HERE, "../../clockwork/kit/make_kit_clock.py"), encoding="utf8").read(); HEAD, TAIL = SRC.split("# ================================================================== PISTON")[0], SRC[SRC.index("# ------------------------------------------------------------------ into Blender"):]
HEAD = HEAD.replace("from paint_kit_clock import AT", "from hollowa_paint import AT"); assert "hollowa_paint" in HEAD; exec(HEAD)
from collections import Counter
P = lambda r, a, z: V(math.cos(a) * r, math.sin(a) * r, z)
def noise(seed, n=5, k=1.7):
    """soft bumps over a ball: a sum of waves in random directions, about -1 .. 1"""
    g = np.random.RandomState(seed); d = [unit(g.randn(3)) * k * g.uniform(.7, 1.6) for _ in range(n)]; f = g.rand(n) * T; return lambda p: sum(math.sin(p @ a * 2.2 + b) for a, b in zip(d, f)) / n ** .5
def ico(sub, r, shape=lambda d: 1., squash=(1, 1, 1)):
    """a ball of triangles: places, faces"""
    bm = bmesh.new(); bmesh.ops.create_icosphere(bm, subdivisions=sub, radius=1); bm.verts.index_update(); p = [unit(V(*v.co)) for v in bm.verts]; f = [[v.index for v in x.verts] for x in bm.faces]; bm.free(); return [d * r * shape(d) * V(squash) for d in p], f
def patch(p, faces, cell, col=W, kind=MATTE, k=24., join=True, shade=None, tint=.05):
    """some triangles of a ball as faces, joined to four-sided ones where they lie nearly flat"""
    bm = bmesh.new(); vs = {}
    for i in {i for f in faces for i in f}: vs[i] = bm.verts.new(tuple(p[i]))
    for f in faces: bm.faces.new([vs[i] for i in f])
    bm.normal_update()
    if join: bmesh.ops.join_triangles(bm, faces=bm.faces[:], angle_face_threshold=1.2, angle_shape_threshold=1.6)
    bm.normal_update()
    for f in bm.faces:
        q = [V(*v.co) for v in f.verts]; n = unit(V(*f.normal)); uv = skin(q, n, cell, k); c = V(col) * (1 + (R.rand() - .5) * 2 * tint); c = [c * (shade(x) if shade else 1) for x in q]
        if len(q) == 3: q, uv, c = [*q, q[2]], [*uv, uv[2]], [*c, c[2]]
        quad(q, uv, c, kind)
    bm.free()
def shell(p, faces, deep, out, ins, side, col=W, k=24., shade=None, kinds=(MATTE, GEM, MATTE)):
    """a thick piece of a ball's crust: outside, inside, broken edge. deep = how far in the inside lies, as a part"""
    low = [x * deep for x in p]; patch(p, faces, out, col, kinds[0], k, shade=shade); patch(low, [f[::-1] for f in faces], ins, W, kinds[1], k); e = Counter(); [e.update([(f[i], f[(i + 1) % 3])]) for f in faces for i in range(3)]
    for a, b in e:
        if (b, a) not in e: face([low[a], low[b], p[b], p[a]], side, W, kinds[2], k)
def split(p, faces, dirs): return [[f for f in faces if max(range(len(dirs)), key=lambda j: unit(sum(p[i] for i in f)) @ dirs[j]) == n] for n in range(len(dirs))]
def star8(r1, r2, inner, z, cell, col=W, kind=METAL, n=8, turn=0.):
    """an eight-pointed star, thick in the middle, in the x y plane"""
    for s in (1, -1):
        for i in range(n):
            a = T * i / n + turn; r = r1 if i % 2 == 0 else r2; h = T / n / 2; f = [V(0, 0, z * s), P(inner, a - h, 0), P(r, a, 0), P(inner, a + h, 0)]; face(f if s > 0 else [f[0], f[3], f[2], f[1]], cell, V(col) * (1.06 if i % 2 == 0 else .9), kind, 20)
def hoop(R0, r, seg, sides, cell, col=W, kind=METAL, z=0., flat=1.): g = path([(P(R0, T * i / seg, z), r) for i in range(seg + 1)], sides); g[-1] = g[0] = [P(R0 + r * math.cos(T * (j + .5) / sides), 0, z + r * flat * math.sin(T * (j + .5) / sides)) for j in range(sides)]; g = [[P(R0 + r * math.cos(T * (j + .5) / sides), T * i / seg, z + r * flat * math.sin(T * (j + .5) / sides)) for j in range(sides)] for i in range(seg)]; g.append(g[0]); \
    [face([g[i][j], g[i + 1][j], g[i + 1][(j + 1) % sides], g[i][(j + 1) % sides]], cell, V(col) * (1.1 - .3 * (j in (1, 2) and sides > 4)), kind, 20) for i in range(seg) for j in range(sides)]
def hills(p, r=1.): return lambda x: mix(.62, 1.22, min(1, max(0, (np.linalg.norm(x) / r - .90) / .20)))      # low places dark, high ones light
def dig(craters, bumps, amp):
    """craters: direction, half angle, depth. A floor, a rim that stands up"""
    def shape(d):
        h = 1 + amp * bumps(d)
        for c, w, deep in craters:
            a = math.acos(max(-1, min(1, d @ c))) / w
            if a < .8: h -= deep * (1 - .25 * a)
            elif a < 1.25: h += deep * .55
        return h
    return shape
sunk = lambda n, seed, w0, w1, deep: [(unit(np.random.RandomState(seed * 100 + i).randn(3)), np.random.RandomState(seed * 100 + i + 50).uniform(w0, w1), deep) for i in range(n)]

# ================================================================== DEAD STAR BOLT: radius 1. Six pieces of crust; the seventh is broken out, so the heart shows. Then the heart
N = noise(4); dirs = [unit(V(*d)) for d in ((0, .15, 1), (1, .5, .2), (-.9, .6, .3), (.1, 1, -.4), (-.7, -.5, -.6), (.8, -.3, -.8), (.1, -1, .4))]; pts, tri = ico(2, 1., lambda d: 1 + .07 * N(d) - .10 * max(0, d @ dirs[4]) ** 6)
for i, f in enumerate(split(pts, tri, dirs)[1:]): shell(pts, f, .74, "crust", "wound", "rock", W * 1.12, 22., hills(pts)); done(f"crust{i}", .3, .75)
pts, tri = ico(1, .80, lambda d: 1 - .22 * max(0, d @ dirs[0]) ** 4); patch(pts, tri, "wound", W, GEM, 22.); done("heart", .1, 1)

# ================================================================== CONSTELLATION SNARE: the nail, its point at 0, the head 2.1 up and leaning towards +z
turned([(.012, 0), (.075, .42), (.085, 1.5), (.13, 1.62), (.13, 1.74)], 6, ["silver", "steel", "silver", "gold"], [W * 1.1, W * 1.25, W * 1.1, W], cap=(None, "gold"))
with at(0, 1.62, 0): [hull([V(0, -.10, 0) + P(.09, a, 0)[[0, 2, 1]], V(0, .05, 0) + P(.10, a, 0)[[0, 2, 1]], P(.25, a, 0)[[0, 2, 1]] + V(0, .10, 0), P(.10, a + .5, 0)[[0, 2, 1]]], "silver") for a in (T * .25, T * .75)]
with at(0, 2.18, 0, rot("x", 14)): star8(.62, .36, .155, .17, "silver", W * 1.12, turn=T / 4); hoop(.26, .035, 8, 4, "gold", W * 1.1); [quad([V(0, 0, .215 * s) + V(x * s, y, 0) * .10 for x, y in ((0, -1), (1, 0), (0, 1), (-1, 0))], fit("wound", [(0, 0), (5, 0), (5, 5), (0, 5)], (.3, .3)), W * 1.1, GEM) for s in (1, -1)]
done("nail", .2, .7)

# ================================================================== VOID STEP: one lip of the tear (the other is the same, turned round): the night cloth rolls back like a scroll. The slit is at x 0, the roll towards +x, 3.1 high
HI, rows = 3.1, 11
def lip(f):
    w = .56 * math.sin(math.pi * min(1, max(0, f))) ** .72 + .015; s = .05 + .30 * math.sin(math.pi * f) ** .6; y = HI * f; o = []
    for a, r, t_ in ((-2.5, 1.0, 0), (-1.2, 1.0, 0), (0, 1.05, 0), (1.2, 1.0, 0), (2.4, .82, 0), (3.6, .55, 0), (4.7, .36, 0)): o.append(V(w + s * (.95 + r * math.cos(a)), y + .05 * math.cos(a) * s, s * r * math.sin(a)))
    inn = [V(w + s * (.95 + (r - .24) * math.cos(a)), y, s * (r - .24) * math.sin(a)) for a, r in ((4.7, .40), (3.6, .55), (2.4, .82), (1.2, 1.0), (0, 1.05), (-1.2, 1.0), (-2.5, 1.0))]; return o + inn
g = [lip(i / (rows - 1)) for i in range(rows)]
for i in range(rows - 1):
    for j in range(14):
        a, b = g[i], g[i + 1]; j1 = (j + 1) % 14; cell, col, kind = ("glow", W, GEM) if j in (6, 13) else ("lining", W * 1.25, MATTE) if j < 6 else ("night", W * 1.5, MATTE)
        if j in (0, 1): x, y, w, h = AT["hem"]; u0, u1 = (i % 4) * 32, (i % 4) * 32 + 32; v0, v1 = (y + 15.7 - 7.7 * j, y + 15.7 - 7.7 * (j + 1)); quad([a[j], a[j1], b[j1], b[j]], [(x + u0 + .3, v0), (x + u0 + .3, v1), (x + u1 - .3, v1), (x + u1 - .3, v0)], W * 1.15, METAL)
        else: face([a[j], a[j1], b[j1], b[j]], cell, col, kind, 24)
done("lip", .25, .6)

# ================================================================== BLACK HOLE: three bands of the disc round y, ragged; clods of ground (the long way of a pull is +x)
G = np.random.RandomState(8)
for n, (r0, r1, seg, gap) in enumerate(((1.42, 1.98, 32, 0), (1.94, 2.66, 32, 0), (2.62, 3.45, 32, 0))):
    x, y, w, h = AT["disc"]; v0, v1 = y + .4 + n * 8, y + n * 8 + 14.5; e0 = [.03 * math.sin(T * i / seg * 3 + n) for i in range(seg)]; e1 = [(.03 + .035 * n) * (math.sin(T * i / seg * 2 + n) + .6 * math.sin(T * i / seg * 5 + 2 * n)) for i in range(seg)]
    for i in range(seg):
        if gap and i % (seg // gap) == 0: continue
        a, b = T * i / seg, T * (i + 1) / seg; k = (i + 1) % seg; th = .045; f = lambda r, a_, y_: V(math.cos(a_) * r, y_, -math.sin(a_) * r); u0, u1 = x + (i * 14) % 112 + .4, x + (i * 14) % 112 + 13.6; uv = [(u0, v0), (u0, v1), (u1, v1), (u1, v0)]; q = [(r0 + e0[i], a), (r1 + e1[i], a), (r1 + e1[k], b), (r0 + e0[k], b)]
        quad([f(*c, th * (1 if j in (0, 3) else .3)) for j, c in enumerate(q)], uv, W, GEM); quad([f(*q[j], -th * (1 if j in (0, 3) else .3)) for j in (3, 2, 1, 0)], [uv[j] for j in (3, 2, 1, 0)], W * .9, GEM)
    done(f"band{n}", .1, 1)
for n in range(3):
    g = np.random.RandomState(20 + n); top = [V(x * g.uniform(.8, 1.1), .26, z * g.uniform(.8, 1.1)) for x, z in ((-.5, -.32), (0, -.5), (.5, -.3), (.52, .3), (.05, .5), (-.5, .34))]; low = [V(x * .8, -.05, z * .8) for x, _, z in top] + [V(.15, -.42, .05), V(-.2, -.34, -.05)]
    if n < 2: hull(top + low, "dirt", W, MATTE, k=26); [Q.__setitem__(i, (p, [tuple(c) for c in fit("grass", [(x[0] * 26, x[2] * 26) for x in p], (.5, .5))], c, a, k)) for i, (p, _, c, a, k) in enumerate(Q) if min(x[1] for x in p) > .2]
    else: hull([V(x, y, z) * g.uniform(.6, 1.15, 3) for x in (-.42, .42) for y in (-.3, .3) for z in (-.32, .32)] + [V(.55, .05, 0), V(-.1, .42, .1)], "stone", W * 1.05, MATTE, k=24)
    if n == 0:
        for a in (30, 100): 
            with at(-.08, .22, 0, rot("y", a)): pic([V(-.34, 0, 0), V(.34, 0, 0), V(.34, .52, 0), V(-.34, .52, 0)], "tuft", W * 1.1, LEAF)
    done(f"clod{n}", .2, .7)

# ================================================================== METEOR SWARM: nine dead worlds, radius about 1
def world(n, sub, shape, cell, col=W, k=22., extra=None, squash=(1, 1, 1), shade=None):
    pts, tri = ico(sub, 1., shape, squash); patch(pts, tri, cell, col, MATTE, k, shade=shade or hills(pts)); extra and extra(); done(f"world{n}", .35, .7)
world(0, 2, dig(sunk(6, 3, .42, .62, .13), noise(3), .03), "rock", W * 1.25)                      # cratered
def rings():
    with at(m=rot("z", 22)):
        for r0, r1, y, c, col in ((1.28, 1.62, .03, "sand", W * 1.25), (1.72, 2.02, .025, "silver", W * .9)):
            for i in range(16):
                a, b = T * i / 16, T * (i + 1) / 16; f = lambda r, a_, y_: V(math.cos(a_) * r, y_, -math.sin(a_) * r); [face(q, c, col, MATTE, 18) for q in ([f(r0, a, y), f(r1, a, y), f(r1, b, y), f(r0, b, y)], [f(r0, b, -y), f(r1, b, -y), f(r1, a, -y), f(r0, a, -y)], [f(r1, a, -y), f(r1, b, -y), f(r1, b, y), f(r1, a, y)])]
world(1, 2, lambda d: .92, "bands", W * 1.0, 20., rings, shade=lambda x: .8 + .3 * (x[1] > 0))             # ringed
def broken():
    n = 14; rim = [V(math.cos(T * i / n) * .97, 0, -math.sin(T * i / n) * .97) for i in range(n)]; x, y, w, h = AT["layer"]; uv = lambda v: (x + 32 + v[0] * 31, y + 32 + v[2] * 31); m = V(0, -.12, 0)
    for i in range(0, n, 2): q = [m, rim[i], rim[i + 1], rim[(i + 2) % n]]; quad(q, [uv(v) for v in q], W * 1.15, GEM)
pts, tri = ico(2, 1., lambda d: 1 + .05 * noise(7)(d)); low = [V(x[0], min(x[1], 0), x[2]) for x in pts]; patch(low, [f for f in tri if min(pts[i][1] for i in f) < -.02 and min(low[i][1] for i in f) < 0], "sand", W * 1.15, MATTE, 22.); broken(); hull([V(.2, .1, .1), V(.62, .16, .2), V(.4, .62, .05), V(.3, .2, -.3), V(.65, .25, -.2)], "sand", W * 1.2, MATTE); done("world2", .35, .7)      # half broken, its inside shows
def spikes():
    g = np.random.RandomState(31)
    for i in range(7): d = unit(g.randn(3)); t = unit(np.cross(d, V(.3, .7, .5))); b = np.cross(d, t); r = g.uniform(.14, .22); hull([d * .85 + (t * math.cos(a) + b * math.sin(a)) * r for a in (0, 2.1, 4.2)] + [d * g.uniform(1.35, 1.65)], "ice", W * 1.2, GEM)
world(3, 1, lambda d: .96 + .03 * noise(9)(d), "ice", W * 1.05, 20., spikes)                       # frozen
pts, tri = ico(2, 1., lambda d: 1 + .06 * noise(12)(d)); holes = [unit(V(*d)) for d in ((.2, .75, 1), (-1, -.1, .45), (.8, -.5, -.3), (-.2, .4, -1))]; keep = [f for f in tri if max(unit(sum(pts[i] for i in f)) @ h for h in holes) < .84]; shell(pts, keep, .80, "rock", "sand", "rock", W * 1.1, 20.); done("world4", .5, .55)      # hollow like a shell
N = noise(15, 6, 2.2); world(5, 2, lambda d: 1 + .15 * N(d), "crust", W * 1.3)                    # lumpy, still veined
world(6, 2, dig([(unit(V(.3, .2, 1)), .75, .22)], noise(16), .03), "sand", W * 1.25)               # one great crater
def twin():
    p, f = ico(1, .52, lambda d: 1 + .08 * noise(18)(d)); patch([x + V(.95, .55, 0) for x in p], f, "rock", W * 1.2, MATTE)
world(7, 2, lambda d: .82 + .05 * noise(17)(d), "luna", W * 1.15, 20., twin)                       # two grown together
def peaks():
    g = np.random.RandomState(41)
    for i in range(6): d = unit(g.randn(3)); t = unit(np.cross(d, V(.3, .7, .5))); b = np.cross(d, t); hull([d * .8 + (t * math.cos(a) + b * math.sin(a)) * .36 for a in (0, 1.57, 3.14, 4.7)] + [d * 1.42 + t * .06], "stone", W * .95, MATTE)
world(8, 1, lambda d: .92, "steel", W * 1.5, 20., peaks)                                             # horned with mountains
g = np.random.RandomState(51); n = 13; A = [T * (i + g.uniform(-.18, .18)) / n for i in range(n)]; hh = g.uniform(.22, .46, n); ro = g.uniform(1.45, 1.8, n)
for i in range(n):                                                     # the pit it leaves: a torn wall of turf round a dark floor
    k = (i + 1) % n; f = lambda r, a, y: V(math.cos(a) * r, y, -math.sin(a) * r); a, b = A[i], A[k] + (T if k == 0 else 0)
    face([f(.92, b, -.02), f(.92, a, -.02), f(1.18, a, hh[i]), f(1.18, b, hh[k])], "dirt", [W * .45, W * .45, W * .95, W * .95], MATTE, 16); face([f(ro[i], a, 0), f(ro[k], b, 0), f(1.18, b, hh[k]), f(1.18, a, hh[i])], "grass", W * 1.0, MATTE, 16)
    if i % 2 == 0: face([V(0, .02, 0), f(.94, a, .02), f(.94, b, .02), f(.94, A[(i + 2) % n] + (T if i + 2 >= n else 0), .02)] if i < n - 1 else [V(0, .02, 0), f(.94, a, .02), f(.94, b, .02), f(.94, b, .02)], "dirt", W * .28, MATTE, 16)
done("pit", .3, .8)

# ================================================================== SINGULARITY LANCE: a lens ring round z (radius 1), and the bow that carries the three
hoop(1., .085, 16, 4, "silver", W * 1.12); hoop(.80, .035, 12, 3, "gold", W * 1.05)
for i in range(16): a, b = T * i / 16, T * (i + 1) / 16; x, y, w, h = AT["scale"]; u = (i * 20) % 80; f = [P(.835, a, .03), P(.93, a, .03), P(.93, b, .03), P(.835, b, .03)]; quad(f, [(x + u + .3, y + 15.5), (x + u + .3, y + .5), (x + u + 19.7, y + .5), (x + u + 19.7, y + 15.5)], W * 1.05, METAL); quad([f[j] - V(0, 0, .06) for j in (1, 0, 3, 2)], [(x + u + .3, y + .5), (x + u + .3, y + 15.5), (x + u + 19.7, y + 15.5), (x + u + 19.7, y + .5)], W, METAL)
for i in range(4): a = T * i / 4 + T / 8; hull([P(r, a + s * w, z) for r, w, d in ((1.02, .10, .07), (1.24, .03, .02)) for s in (1, -1) for z in (d, -d)], "steel", W * 1.5); hull([P(.98, a + s * .05, z) for s in (1, -1) for z in (.10, -.10)] + [P(1.14, a, 0)], "wound", W, GEM)
done("lens", .2, .7)
for s in (1, -1): loft(path([((s * .10, 0, 0), .05), ((s * .30, 0, .5), .045), ((s * .10, 0, 1.0), .035)], 5), "silver", W * 1.1)
box(-.10, .10, -.05, .05, -.05, .05, "gold", faces="xXyYzZ"); done("strut", .2, .8)

# ================================================================== STAR TETHER: the anchor (its ring at 0, the crown at y 1.75, arms bent back), one link of the chain (long way = y)
turned([(.075, .14), (.095, .30), (.085, 1.1), (.13, 1.62)], 6, "silver", W * 1.1, cap=("silver", None))
with at(0, 0, 0, rot("y", 90)): hoop(.15, .035, 10, 4, "silver", W * 1.15)
loft(path([((-.52, .38, 0), .05), ((-.30, .32, 0), .06), ((.30, .32, 0), .06), ((.52, .38, 0), .05)], 5), "steel", W * 1.6)
for s in (1, -1):
    with at(s * .54, .385, 0): hull([V(x, y, z) for x, y, z in ((-.09, 0, 0), (.09, 0, 0), (0, .09, 0), (0, -.09, 0), (0, 0, .09), (0, 0, -.09))], "gold")
for q in range(2):                                                      # four arms, each with a broad barbed palm
    with at(m=rot("y", 90 * q)):
        for s in (1, -1):
            loft(path([((0, 1.70, 0), .15), ((s * .34, 1.66, 0), .125), ((s * .64, 1.42, 0), .095), ((s * .80, 1.06, 0), .06)], 5), "silver", W * 1.12)
            hull([(s * .86, .72, 0), (s * .62, 1.12, .20), (s * .62, 1.12, -.20), (s * .78, 1.34, 0), (s * .90, 1.12, .05), (s * .90, 1.12, -.05)], "silver", W * 1.22)
with at(0, 1.72, 0): hull([V(*d) * .20 for d in ((1, 0, 0), (-1, 0, 0), (0, 1.25, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1), (.7, .5, .7), (-.7, .5, .7), (.7, .5, -.7), (-.7, .5, -.7))], "steel", W * 1.5)
with at(0, 1.98, 0): star8(.42, .22, .10, .13, "wound", W * 1.05, GEM, turn=T / 4); 
with at(0, 1.98, 0, rot("y", 90)): star8(.42, .22, .10, .13, "wound", W * 1.05, GEM, turn=T / 4)
done("anchor", .25, .65)
g = [[(V(math.cos(a) * (.115 + .042 * c), (.165 * np.sign(math.sin(a)) * (abs(math.sin(a)) > .3)) + math.sin(a) * (.115 + .042 * c), .042 * s)) for c, s in ((1, 0), (0, 1), (-1, 0), (0, -1))] for a in (T * (i + .5) / 8 for i in range(8))]; g.append(g[0]); [face([g[i][j], g[i + 1][j], g[i + 1][(j + 1) % 4], g[i][(j + 1) % 4]], "silver", W * (1.2, 1.2, .8, .8)[j], METAL, 24) for i in range(8) for j in range(4)]; done("link", .1, .8)

# ================================================================== ECLIPSE: the great dead planet, radius 1, its face down
N = noise(61, 7, 2.6); pits = [(unit(V(.15, -1, .25)), .46, .055), (unit(V(-.75, -.6, .1)), .30, .045), (unit(V(.7, -.55, -.45)), .34, .05), (unit(V(.1, -.4, 1)), .28, .04), (unit(V(-.2, -.5, -.9)), .30, .045), (unit(V(.95, -.1, .5)), .24, .04), (unit(V(-.8, .2, -.6)), .3, .04), (unit(V(-.7, .1, .8)), .24, .04), (unit(V(.5, .5, .9)), .3, .04), (unit(V(.4, .3, -1)), .26, .04)]
pts, tri = ico(3, 1., dig(pits, N, .014)); s_ = lambda x: mix(.38, 1.30, min(1, max(0, (np.linalg.norm(x) - .955) / .085))); patch(pts, tri, "luna", W * .80, MATTE, 34., shade=s_, tint=.03); done("planet", .12, .65)

# ================================================================== NOVA COLLAPSE: one curved plate of the star's crust (twelve make the ball, radius 1; its middle looks along +z), and the star inside
def bowl(r, h): c = V(0, 0, h); return [c + P(r, T * i / 5 + T / 4, 0) * V(1, 1, 0) for i in range(5)]
cap_ = lambda r: V(0, 0, 1) if r == 0 else None
ring = lambda ang, rad, n=5, off=0.: [V(math.sin(ang) * math.cos(T * (i + off) / n + T / 4), math.sin(ang) * math.sin(T * (i + off) / n + T / 4), math.cos(ang)) * rad for i in range(n)]
o0, o1, i1, i0 = ring(.27, 1.04), ring(.585, 1.0), ring(.56, .86), ring(.27, .90); top, bot = V(0, 0, 1.06), V(0, 0, .90)
for i in range(5):
    k = (i + 1) % 5; x, y, w, h = AT["plate"]; f = [o0[i], o1[i], o1[k], o0[k]]; face(f, "plate", W * 1.5, METAL, 40); face([o1[i], i1[i], i1[k], o1[k]], "glow", W, GEM, 16); face([i0[k], i1[k], i1[i], i0[i]], "wound", W, GEM, 24)
    if i % 2 == 0: j = (i + 2) % 5; a = [top, o0[i], o0[k], o0[j]] if i < 4 else [top, o0[i], o0[k], o0[k]]; face(a, "plate", W * 1.6, METAL, 40); face([bot, i0[j] if i < 4 else i0[k], i0[k], i0[i]], "wound", W, GEM, 24)
done("plate", .1, .9)
pts, tri = ico(2, 1.); patch(pts, tri, "plasma", W, GEM, 22., tint=.02); done("sun", .1, 1)

TAIL = TAIL.replace("kit_clock.blend", "hollowa_kit.blend").replace("ClockAModels", "HollowAModels").replace("The Clockwork Golem's solid things for its newer attacks", "The solid things of nine newer attacks of the Sovereign of Hollow Stars").replace("clockwork/kit/make_kit_clock.py", "hollow_star/kit/hollowa_kit.py"); exec(TAIL)
