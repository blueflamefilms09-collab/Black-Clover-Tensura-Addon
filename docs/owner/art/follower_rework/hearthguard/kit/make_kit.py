"""Models the solid things of the Hearthguard's attacks in Blender: brick, coal, scuttle, grate wing, house door (four boards and their fittings), chimney course, chimney collar and pot, poker, fireplace, kettle. Unwraps them onto magic_kit_hearthguard.png, bakes the soft shade of joints and
corners into the corners' colours, saves kit.blend beside this file and writes HearthguardModels.java (drawn by Props.thing).
  <python with bpy> make_kit.py <HearthguardModels.java to write> <magic_kit_hearthguard.png>
Blocks, y up, the front looks along +z. The corners of a face: the lower edge first (0, 1), then the upper one (2, 3), so Props can cut it at any height."""
import base64, gzip, math, os, struct, sys
import bpy, numpy as np
from mathutils import Vector
from mathutils.bvhtree import BVHTree
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE); sys.dont_write_bytecode = True
from paint_kit import AT
V = lambda *a: np.array(a[0] if len(a) == 1 else a, float); unit = lambda v: v / max(1e-9, np.linalg.norm(v)); R = np.random.RandomState(7); T = math.tau; mix = lambda a, b, k: a + (b - a) * k
MATTE, METAL, GEM, GLOW, LEAF = range(5); FINE, FRONT = 8, 16
Q, MODELS, part, W = [], {}, 0, V(1, 1, 1)
def quad(p, uv, col=W, kind=MATTE): Q.append(([V(x) for x in p], [tuple(map(float, x)) for x in uv], [V(col)] * 4 if np.ndim(col[0]) == 0 else [V(x) for x in col], part, kind))
def tex(n, w, h, u=0., v=0., k=24., turn=False):
    """a piece of the sheet w x h blocks big, k pixels a block, u v pixels from its low left corner; it is squeezed when it would leave its cell"""
    x, y, a, b = AT[n]; s = .15
    if turn: w, h = h, w
    pw, ph = min(a, w * k), min(b, h * k); u, v = min(u % a, a - pw), min(v % b, b - ph); x0, x1, y0, y1 = x + u + s, x + u + pw - s, y + b - v - s, y + b - v - ph + s
    return [(x0, y0), (x0, y1), (x1, y1), (x1, y0)] if turn else [(x0, y0), (x1, y0), (x1, y1), (x0, y1)]
def full(n, u0=0., v0=0., u1=1., v1=1.): x, y, a, b = AT[n]; s = .15; X = lambda u: x + s + (a - 2 * s) * u; Y = lambda v: y + b - s - (b - 2 * s) * v; return [(X(u0), Y(v0)), (X(u1), Y(v0)), (X(u1), Y(v1)), (X(u0), Y(v1))]
def box(x0, x1, y0, y1, z0, z1, faces, n, col=W, kind=MATTE, k=24., u=None, top=None, turn=False):
    F = {"Z": ((x0, y0, z1), (x1, y0, z1), (x1, y1, z1), (x0, y1, z1)), "z": ((x1, y0, z0), (x0, y0, z0), (x0, y1, z0), (x1, y1, z0)), "X": ((x1, y0, z1), (x1, y0, z0), (x1, y1, z0), (x1, y1, z1)), "x": ((x0, y0, z0), (x0, y0, z1), (x0, y1, z1), (x0, y1, z0)), "Y": ((x0, y1, z1), (x1, y1, z1), (x1, y1, z0), (x0, y1, z0)), "y": ((x0, y0, z0), (x1, y0, z0), (x1, y0, z1), (x0, y0, z1))}
    for f in faces: p = [V(*c) for c in F[f]]; w, h = np.linalg.norm(p[1] - p[0]), np.linalg.norm(p[3] - p[0]); quad(p, tex(top if top and f in "Yy" else n, w, h, R.randint(0, 64) if u is None else u, 0, k, turn), col, kind)
def hoop(n, rows, name, col=W, kind=MATTE, turn=.5, k=24., c=(0, 0, 0), sx=1., sz=1., out=1):
    """a turned piece of n sides through (radius, height) rows; out = -1: seen from inside"""
    c = V(*c)
    for j, ((r0, y0), (r1, y1)) in enumerate(zip(rows, rows[1:])):
        for i in range(n):
            a, b = T * (i + turn) / n, T * (i + 1 + turn) / n; q = lambda g, r, y: c + V(math.cos(g) * r * sx, y, -math.sin(g) * r * sz); p = [q(a, r0, y0), q(b, r0, y0), q(b, r1, y1), q(a, r1, y1)]; w = max(r0, r1) * T / n; h = math.hypot(r1 - r0, y1 - y0); quad(p if out > 0 else [p[z] for z in (1, 0, 3, 2)], tex(name, w, h, i * w * k, 5 * j, k), col[j] if isinstance(col, list) else col, kind)
def lid(n, r, y, name, col=W, kind=MATTE, turn=.5, c=(0, 0, 0), up=1, sx=1., sz=1.):
    """a round end, as quads from edge to edge"""
    p = [V(*c) + V(math.cos(T * (i + turn) / n) * r * sx, y, -math.sin(T * (i + turn) / n) * r * sz) for i in range(n)]
    for i in range(n // 2 - 1): f = [p[i], p[i + 1], p[n - 2 - i], p[n - 1 - i]]; u = [((q[0] - c[0]) / (2 * r * sx) + .5, (q[2] - c[2]) / (2 * r * sz) + .5) for q in f]; x, y_, a, b = AT[name]; uv = [(x + .15 + (a - .3) * g, y_ + .15 + (b - .3) * h) for g, h in u]; quad(f if up > 0 else [f[z] for z in (1, 0, 3, 2)], uv if up > 0 else [uv[z] for z in (1, 0, 3, 2)], col, kind)
def tube(pts, half, name, col=W, kind=METAL, n=4, k=24., ref=(0, 0, 1), ends=True, twist=0.):
    """a bar through the points, half = its half thickness (one number, or one for each point); all corners shared"""
    pts = [V(*p) for p in pts]; half = half if np.ndim(half) else [half] * len(pts); rings, along = [], 0; ref = V(*ref)
    for i, p in enumerate(pts):
        d = unit(pts[min(i + 1, len(pts) - 1)] - pts[max(i - 1, 0)]); x = unit(np.cross(d, ref)); y = np.cross(d, x); rings.append([p + (x * math.cos(T * (j + .5) / n + twist * i) + y * math.sin(T * (j + .5) / n + twist * i)) * half[i] * (1.414 if n == 4 else 1.05) for j in range(n)])
    for i in range(len(pts) - 1):
        l = np.linalg.norm(pts[i + 1] - pts[i]); c = col[i] if isinstance(col, list) else col
        for j in range(n):
            a, b = j, (j + 1) % n; f = [rings[i][a], rings[i][b], rings[i + 1][b], rings[i + 1][a]]; uv = tex(name, 2 * half[i], l, 7 * j, along * k, k, turn=False)
            mid = (pts[i] + pts[i + 1]) / 2; fm = sum(f) / 4
            if np.cross(f[2] - f[0], f[3] - f[1]) @ (fm - mid) < 0: f = [f[z] for z in (1, 0, 3, 2)]; uv = [uv[z] for z in (1, 0, 3, 2)]
            quad(f, uv, c, kind)
        along += l
    if ends:
        for e, d in ((0, pts[0] - pts[1]), (-1, pts[-1] - pts[-2])):
            r = rings[e]
            for a in range(n // 2 - 1):
                f = [r[a], r[a + 1], r[n - 2 - a], r[n - 1 - a]]; f = f if np.cross(f[2] - f[0], f[3] - f[1]) @ d > 0 else [f[z] for z in (1, 0, 3, 2)]; quad(f, tex(name, .1, .1), col[e] if isinstance(col, list) else col, kind)
def lower():
    """every face: its lower edge first (0, 1), then the upper one, for Props' cut"""
    for i, (p, uv, c, a, k) in enumerate(Q):
        s = max(range(4), key=lambda s: p[(s + 2) % 4][1] + p[(s + 3) % 4][1] - p[s][1] - p[(s + 1) % 4][1]); o = [(s + j) % 4 for j in range(4)]; Q[i] = ([p[j] for j in o], [uv[j] for j in o], [c[j] for j in o], a, k)
def done(name, far, low): global part; lower(); MODELS[name] = (list(Q), far, low); Q.clear(); part = 0

# ------------------------------------------------------------------ a brick, .62 long, its middle in the origin, with a worn edge above
box(-.31, .31, -.15, .10, -.16, .16, "zZ", "one", k=51); box(-.31, .31, -.15, .10, -.16, .16, "xX", "one", k=51); box(-.27, .27, .15, .15, -.12, .12, "Y", "top", k=58); box(-.31, .31, -.15, .1, -.16, .16, "y", "one", V(.7, .7, .7), k=51)
for a, b in (((-.31, .16), (.31, .16)), ((.31, .16), (.31, -.16)), ((.31, -.16), (-.31, -.16)), ((-.31, -.16), (-.31, .16))): f = lambda p: V(p[0] - math.copysign(.04, p[0]), .15, p[1] - math.copysign(.04, p[1])); quad([V(a[0], .10, a[1]), V(b[0], .10, b[1]), f(b), f(a)], tex("one", .6, .06, 0, 13, 51), V(1.1, 1.05, 1))
done("brick", .1, .9)
# ------------------------------------------------------------------ a coal: a lump cut out of a ball by a dozen planes
import bmesh
bm = bmesh.new(); bmesh.ops.create_icosphere(bm, subdivisions=1, radius=.20)
for v in bm.verts: v.co *= R.uniform(.80, 1.15); v.co.y *= .85
bm.faces.ensure_lookup_table()
for i, f in enumerate(bm.faces):
    p = [V(*v.co) for v in f.verts]; x, y, a, b = AT["coal"]; u, v = R.randint(2, 18), R.randint(2, 18); uv = [(u, v), (u + 11, v + 2), (u + 5, v + 11)]; quad([*p, p[2]], [(x + s, y + t) for s, t in (*uv, uv[2])]); x = AT["crack"][0]; quad([q * 1.02 for q in (*p, p[2])], [(x + s, y + t) for s, t in (*uv, uv[2])], V(1, .52, .12), GLOW)
bm.free(); done("coal", .05, 1)
# ------------------------------------------------------------------ the scuttle: hangs from its handle (the origin is where the hand holds it), its mouth runs forward into a lip
IRON, WARM = V(1, 1, 1), V(1.15, 1.02, .9); O = V(0, -.95, 0); rows = ((.17, 0., 0., .0), (.24, .14, .0, .0), (.31, .34, .02, .04), (.34, .50, .05, .16)); n = 10
def rim(r, y, z, tip, i, f=1.): a = T * i / n + math.pi / 2; c, s = math.cos(a), math.sin(a); k = max(0, s) ** 2; return O + V(c * r * f, y + tip * k * .75, (s * r + z + tip * k * 1.5) * f)
for j, (p, q) in enumerate(zip(rows, rows[1:])):
    for i in range(n):
        f = [rim(*p, i + 1), rim(*p, i), rim(*q, i), rim(*q, i + 1)]; quad(f, tex("iron", .2, q[1] - p[1], i * 5, 10 * j, 30), V(1.12, 1.06, 1.04) * (1 + .12 * j), METAL)
        if j: quad([rim(*p, i, .93), rim(*p, i + 1, .93), rim(*q, i + 1, .95), rim(*q, i, .95)], tex("black", .2, .16, i * 5), V(.8, .7, .66))
for i in range(n): quad([rim(*rows[3], i + 1), rim(*rows[3], i), rim(*rows[3], i, .95), rim(*rows[3], i + 1, .95)], tex("gold", .2, .05), W, METAL); quad([rim(.33, .40, .03, .1, i + 1, 1.03), rim(.33, .40, .03, .1, i, 1.03), rim(.35, .45, .03, .13, i, 1.03), rim(.35, .45, .03, .13, i + 1, 1.03)], tex("gold", .2, .05), W, METAL)
hoop(8, ((.21, -.07), (.14, .0)), "iron", kind=METAL, c=O); lid(8, .25, .24, "coal", c=O)
tube([(math.cos(a) * .37, math.sin(a) * .50 - .50, .02) for a in np.linspace(math.pi + .05, -.05, 9)], .025, "iron", V(.9, .9, .95), ends=False); tube([(-.13, .0, .02), (.13, .0, .02)], .045, "beam", kind=MATTE, n=6); tube([(0, -.80, -.24), (0, -.72, -.42), (0, -.55, -.42), (0, -.50, -.30)], .025, "iron", ends=False)
done("scuttle", .25, .6)
# ------------------------------------------------------------------ one wing of the little grate on the shield, hinged at x 0
for x, h in ((.0, .40), (.09, .50), (.18, .56), (.27, .60)): tube([(x, 0, 0), (x, h, 0)], .017, "iron"); hoop(4, ((.0, h - .01), (.032, h + .03), (.0, h + .10)), "iron", kind=METAL, c=(x, 0, 0))
for y in (.05, .34): tube([(-.015, y, 0), (.285, y, 0)], .021, "iron", W * 1.1, ref=(0, 1, 0))
done("grate", .06, .8)
# ------------------------------------------------------------------ the house door, 1.8 wide and 2.8 high, a round top, on both sides alike; it comes as four boards (board0..3) and what holds them together (doorfit: frame, window, bands, ring), so that it can fly together
BOARDS = [[], [], [], []]
WD, HI, TH, SP = .82, 1.86, .07, 1.0; arc = lambda x: HI + math.sqrt(max(0, 1 - (x / WD) ** 2)) * .82; xs = np.linspace(-WD, WD, 9)
for s in (1, -1):
    for j, (a, b) in enumerate(zip(xs, xs[1:])):
        first = len(Q); x0, x1 = (a, b) if s > 0 else (b, a)
        for y0, t0, t1 in ((0, 1.40, 1.40), (1.40, arc(x0), arc(x1))): px = lambda x: AT["plank"][0] + 1 + (x + WD) / (2 * WD) * 62; py = lambda y: AT["plank"][1] + 63 - (y % 1.40 if y > 1.40 else y) / 1.40 * 62; quad([V(x0, y0, TH * s), V(x1, y0, TH * s), V(x1, t1, TH * s), V(x0, t0, TH * s)], [(px(x0), py(y0) if y0 == 0 else py(1.4001)), (px(x1), py(y0) if y0 == 0 else py(1.4001)), (px(x1), py(t1)), (px(x0), py(t0))], V(1.0, .97, .95) if y0 else V(.92, .88, .86))
        BOARDS[j // 2] += Q[first:]; del Q[first:]
    # the round window: an iron ring that stands out, firelight behind a cross
    N = 10; c = V(0, 2.02, 0); P = lambda i, r, z: c + V(math.cos(T * i / N) * r, math.sin(T * i / N) * r, z * s); w = [P(i, .27, TH + .012) for i in range(N)]; ux = lambda p: (AT["glass"][0] + 16 + (p[0] - c[0]) / .27 * 15.6 * s, AT["glass"][1] + 16 - (p[1] - c[1]) / .27 * 15.6)
    for i in range(N // 2 - 1): f = [w[i], w[i + 1], w[N - 2 - i], w[N - 1 - i]]; f = f if s > 0 else [f[z] for z in (1, 0, 3, 2)]; quad(f, [ux(p) for p in f], W * 1.1); quad([p + V(0, 0, .004 * s) for p in f], full("wax"), V(1, .66, .22), GLOW)
    for i in range(N):
        for r0, z0, r1, z1, c_ in ((.36, TH, .33, TH + .05, 1.), (.33, TH + .05, .26, TH + .05, 1.25), (.26, TH + .05, .26, TH, .8)): f = [P(i, r0, z0), P(i + 1, r0, z0), P(i + 1, r1, z1), P(i, r1, z1)]; quad(f if s > 0 else [f[z] for z in (1, 0, 3, 2)], tex("iron", .2, .07, 3 * i), W * c_, METAL)
    part = 1
    for y in (.46, 1.42):                                      # two hinge bands that run out into a leaf point
        for x0, x1, h0, h1 in ((-.80, .30, .085, .07), (.30, .48, .07, .13), (.48, .70, .13, .0)): X0, X1 = (x0, x1); f = [V(X0, y - h0, (TH + .03) * s), V(X1, y - h1, (TH + .03) * s), V(X1, y + h1, (TH + .03) * s), V(X0, y + h0, (TH + .03) * s)]; quad(f if s > 0 else [f[z] for z in (1, 0, 3, 2)], full("band", 0, 0, min(1, (x1 - x0) / 1.1), 1), W, METAL)
        f = [V(-.80, y - .085, TH * s), V(.30, y - .07, TH * s), V(.30, y - .07, (TH + .03) * s), V(-.80, y - .085, (TH + .03) * s)]; quad(f if s < 0 else [f[z] for z in (1, 0, 3, 2)], tex("black", 1, .05), W, METAL)
    tube([(.56 + math.cos(a) * .09, .95 + math.sin(a) * .11, (TH + .06) * s) for a in np.linspace(0, T, 9)], .022, "gold", kind=METAL, ends=False); tube([(.56, 1.06, TH * s), (.56, 1.06, (TH + .10) * s)], .04, "iron", ref=(0, 1, 0)); part = 0
edge = [(-WD, 0), (-WD, HI * .5)] + [(x, arc(x)) for x in xs] + [(WD, HI * .5), (WD, 0)]      # its frame: a heavy beam round it
for i, (a, b) in enumerate(zip(edge, edge[1:])):
    n0 = lambda j: unit(V(*[(edge[min(j + 1, len(edge) - 1)][1] - edge[max(j - 1, 0)][1]) * -1, edge[min(j + 1, len(edge) - 1)][0] - edge[max(j - 1, 0)][0]])); na, nb = n0(i), n0(i + 1); A0, B0 = V(*a) - na * .05, V(*b) - nb * .05; A1, B1 = V(*a) + na * .09, V(*b) + nb * .09; z = TH + .05; L = math.dist(a, b); u = 13 * i
    p3 = lambda p, z: V(p[0], p[1], z)
    for f, c_ in (([p3(A1, -z), p3(B1, -z), p3(B1, z), p3(A1, z)], 1.0), ([p3(A1, z), p3(B1, z), p3(B0, z), p3(A0, z)], .95), ([p3(B1, -z), p3(A1, -z), p3(A0, -z), p3(B0, -z)], .95), ([p3(A0, z), p3(B0, z), p3(B0, TH), p3(A0, TH)], .7), ([p3(B0, -z), p3(A0, -z), p3(A0, -TH), p3(B0, -TH)], .7)):
        out = V(*(na + nb), 0) if c_ == 1.0 else V(0, 0, f[0][2]) if c_ == .95 else -V(*(na + nb), 0); m = np.cross(f[2] - f[0], f[3] - f[1]); quad(f if m @ out > 0 else [f[q] for q in (1, 0, 3, 2)], tex("dark", L, .22 if c_ == 1 else .14, u), W * c_ * 1.05)
done("doorfit", .3, .55)
for j, faces in enumerate(BOARDS):
    a, b = xs[2 * j] + .004, xs[2 * j + 2] - .004; Q.extend(faces); box(a, b, 0, 0, -TH, TH, "y", "dark"); m_ = (a + b) / 2
    for x, h, o in ((a, arc(a), 1), (b, arc(b), 0)): f = [V(x, 0, TH), V(x, 0, -TH), V(x, h, -TH), V(x, h, TH)]; quad(f if not o else [f[z] for z in (1, 0, 3, 2)], tex("dark", .14, min(h, .6), 5 * j), W * .9)
    for x, y in ((a, b),): f = [V(x, arc(x), TH), V(y, arc(y), TH), V(y, arc(y), -TH), V(x, arc(x), -TH)]; f = f if np.cross(f[2] - f[0], f[3] - f[1])[1] > 0 else [f[z] for z in (1, 0, 3, 2)]; quad(f, tex("beam", .4, .14, 9 * j), W)
    done(f"board{j}", .3, .8)
# ------------------------------------------------------------------ one course of the chimney (two rows of bricks), hollow; then its collar with the clay pot
H = .30
for q in range(4):
    c, s = [(1, 0), (0, 1), (-1, 0), (0, -1)][q]; P = lambda x, y, z: V(x * c + z * s, y, -x * s + z * c); quad([P(-.60, 0, .60), P(.60, 0, .60), P(.60, H, .60), P(-.60, H, .60)], tex("brick", 1.20, H, 28 * q + 4, 8 * (q % 2))); quad([P(-.60, H, .60), P(.60, H, .60), P(.36, H, .36), P(-.36, H, .36)], full("top", 0, 0, 1, .3), W * .95); quad([P(.36, 0, .36), P(-.36, 0, .36), P(-.36, H, .36), P(.36, H, .36)], tex("soot", .72, H, 9 * q), [W * .5, W * .5, W, W])
done("course", .3, .6)
for y0, y1, r0, r1, name in ((0, .16, .62, .74, "stone"), (.16, .34, .78, .78, "stone")):
    for q in range(4): c, s = [(1, 0), (0, 1), (-1, 0), (0, -1)][q]; P = lambda x, y, z: V(x * c + z * s, y, -x * s + z * c); quad([P(-r0, y0, r0), P(r0, y0, r0), P(r1, y1, r1), P(-r1, y1, r1)], tex(name, 1.5, .18, 9 * q, 12 * q + 1), W * (.85 if y0 == 0 else 1.02))
for q in range(4): c, s = [(1, 0), (0, 1), (-1, 0), (0, -1)][q]; P = lambda x, y, z: V(x * c + z * s, y, -x * s + z * c); quad([P(-.78, .34, .78), P(.78, .34, .78), P(.40, .40, .40), P(-.40, .40, .40)], tex("stone", 1.5, .4, 11 * q, 13))
part = 1; hoop(10, ((.46, .36), (.42, .55), (.36, 1.02), (.38, 1.08), (.46, 1.12), (.46, 1.24)), "clay", [W * .9, W, W * 1.05, W * .85, W * 1.1]); hoop(10, ((.46, 1.24), (.35, 1.24)), "clay", W * 1.15); hoop(10, ((.35, 1.24), (.31, .72)), "black", [[W * .2] * 2 + [W * .2] * 2][0][0] * 1.6, out=1); lid(10, .33, .74, "coal"); done("pot", .3, .6)
# ------------------------------------------------------------------ the poker, 7 long along y: the point is the origin; a barb, a wound shaft, a collar and a curled grip
tube([(0, 0, 0), (0, .16, 0), (0, .55, 0), (0, .95, 0)], [.004, .055, .105, .085], "iron", ends=False); tube([(0, .66, 0), (.17, .60, 0), (.31, .44, 0), (.33, .24, 0)], [.075, .070, .05, .004], "iron", ends=False)
tube([(0, .95, 0), (0, 1.9, 0), (0, 2.35, 0)], [.085, .08, .08], "iron", ends=False); tube([(0, 2.35 + .17 * i, 0) for i in range(10)], .088, "iron", [W * (1.1 if i % 2 else .82) for i in range(9)], ends=False, twist=.42); tube([(0, 3.88, 0), (0, 5.55, 0)], .08, "iron", ends=False)
for y in (2.31, 3.90, 5.55): hoop(8, ((.09, y - .07), (.145, y - .03), (.145, y + .03), (.09, y + .07)), "gold", kind=METAL)
tube([(0, 5.55, 0), (0, 6.1, 0), (0, 6.42, 0), (.06, 6.72, 0), (.24, 6.92, 0), (.48, 6.90, 0), (.62, 6.70, 0), (.58, 6.47, 0), (.40, 6.38, 0), (.28, 6.50, 0), (.33, 6.63, 0)], [.085, .10, .09, .085, .08, .075, .07, .065, .06, .05, .035], "iron", W * 1.05); done("poker", .15, .7)
# ------------------------------------------------------------------ the kettle: hangs from its chain, the origin is the hook of the crane
C = (0, -.98, 0); hoop(10, ((.17, 0), (.30, .06), (.36, .20), (.32, .36), (.17, .44)), "copper", [W * .55, W * .8, W, W * 1.12], METAL, c=C); hoop(8, ((.18, .44), (.14, .50), (.03, .53)), "copper", W * 1.1, METAL, c=C); hoop(6, ((.02, .52), (.05, .56), (.0, .61)), "gold", kind=METAL, c=C); lid(10, .17, 0, "black", up=-1, c=C)
tube([(.31, -.86, 0), (.45, -.76, 0), (.53, -.60, 0), (.60, -.57, 0)], [.075, .055, .04, .035], "copper"); tube([(math.cos(a) * .30, -.60 + math.sin(a) * .30, 0) for a in np.linspace(math.pi, 0, 8)], .022, "iron", ends=False); tube([(0, -.30, 0), (0, -.17, .02), (0, -.04, -.02), (0, .04, 0)], .026, "black", ends=False); done("kettle", .2, .6)
# ------------------------------------------------------------------ the fireplace: 3.6 wide, 4.7 high; hearthstone, brick jambs, an arch, the fire room, a mantel with house things on it, the breast that draws in to the flue
BK = "brick"; Z0, Z1 = -.80, .14
box(-1.80, 1.80, 0, .18, Z1, 1.10, "ZxX", "stone", k=20); quad([V(-1.80, .18, 1.10), V(1.80, .18, 1.10), V(1.80, .18, Z1), V(-1.80, .18, Z1)], full("stone", 0, 0, 1, .5), W * 1.06)
for s in (1, -1):
    a, b = (.74, 1.40) if s > 0 else (-1.40, -.74); box(a, b, 0, 1.86, Z0, Z1, "Z", BK, u=5 if s > 0 else 69); box(a, b, 0, 1.86, Z0, Z1, "X" if s > 0 else "x", BK, u=40); box(a, b, 0, 1.86, Z0, Z1, "x" if s > 0 else "X", "soot", u=8)
    box(a - .05, b + .05, 0, .30, Z1 - .05, Z1 + .06, "ZxX", "stone", W * .92); quad([V(a - .05, .30, Z1 + .06), V(b + .05, .30, Z1 + .06), V(b + .05, .30, Z1), V(a - .05, .30, Z1)], tex("stone", .7, .06), W * 1.1)
quad([V(-1.40, 0, Z0), V(1.40, 0, Z0), V(1.40, 1.86, Z0), V(-1.40, 1.86, Z0)][::-1], [tex(BK, 2.8, 1.86, 10)[i] for i in (3, 2, 1, 0)], W * .9)
quad([V(-.74, .10, -.62), V(.74, .10, -.62), V(.74, 1.75, -.62), V(-.74, 1.75, -.62)], tex("soot", 1.48, 1.65, 4), [W * 2.0, W * 2.0, W * .5, W * .5]); quad([V(-.74, .18, Z1), V(.74, .18, Z1), V(.74, .18, -.62), V(-.74, .18, -.62)], tex("soot", 1.48, .7), W * 1.6)
# the arch: voussoirs that stand out, the wall above it
N = 9; A = np.linspace(math.pi, 0, N + 1); inn = lambda a: V(math.cos(a) * .74, 1.12 + math.sin(a) * .42); ou = lambda a: V(math.cos(a) * 1.0, 1.12 + math.sin(a) * .72)
for i, (a, b) in enumerate(zip(A, A[1:])):
    key = i == N // 2; z = Z1 + (.10 if key else .06); g = .02; p = [inn(a - g), inn(b + g), ou(b + g) + (V(0, .06) if key else 0), ou(a - g) + (V(0, .06) if key else 0)]; q = [V(*x, z) for x in p]; back = [V(*x, Z1) for x in p]; nm, c_ = ("stone", 1.1) if key else ("one", 1.0 if i % 2 else .88); quad(q, tex(nm, .24, .28, 3 * i, 0, 40), W * c_)
    quad([V(*p[0], -.2), V(*p[1], -.2), q[1], q[0]][::-1], tex("soot", .24, .3, 4 * i), W * .9); quad([q[3], q[2], back[2], back[3]], tex(nm, .3, .06, 0, 12, 40), W * 1.1)
    f = lambda x: V(min(1., max(-1., x[0])), 1.86, Z1); o0, o1 = V(*ou(a), Z1), V(*ou(b), Z1); quad([o0, o1, f(o1), f(o0)], tex(BK, .3, .4, 60 + 5 * i, 12), W * .96)
part = 1; box(-1.40, 1.40, 1.80, 1.86, Z0, Z1 + .10, "Zy", "dark"); box(-1.72, 1.72, 1.86, 2.06, Z0 - .04, .46, "ZzxXy", "beam", W * 1.02); quad([V(-1.72, 2.06, .46), V(1.72, 2.06, .46), V(1.72, 2.06, Z0), V(-1.72, 2.06, Z0)], full("beam"), W * 1.15); box(-1.64, 1.64, 1.98, 2.02, .46, .475, "Z", "gold", kind=METAL)
for x in (-1.22, 1.22):                                        # two corbels under the mantel
    quad([V(x - .13, 1.44, Z1), V(x + .13, 1.44, Z1), V(x + .13, 1.86, .38), V(x - .13, 1.86, .38)], tex("beam", .26, .45), W)
    for s in (1, -1): f = [V(x + .13 * s, 1.44, Z1), V(x + .13 * s, 1.44, Z1), V(x + .13 * s, 1.86, Z1), V(x + .13 * s, 1.86, .38)]; quad(f if s < 0 else [f[i] for i in (1, 0, 3, 2)], tex("beam", .2, .4), W * .9)
part = 0; rows = ((1.26, .06, 2.06), (.72, -.10, 3.10), (.62, -.12, 3.30), (.62, -.12, 4.34)); u = 0
for (w0, z0, y0), (w1, z1, y1) in zip(rows, rows[1:]):
    b = Z0 + .04; h = y1 - y0
    for f, o in (([V(-w0, y0, z0), V(w0, y0, z0), V(w1, y1, z1), V(-w1, y1, z1)], 0), ([V(w0, y0, b), V(-w0, y0, b), V(-w1, y1, b), V(w1, y1, b)], 0), ([V(w0, y0, z0), V(w0, y0, b), V(w1, y1, b), V(w1, y1, z1)], 1), ([V(-w0, y0, b), V(-w0, y0, z0), V(-w1, y1, z1), V(-w1, y1, b)], 1)):
        x, y, _, _ = AT[BK]; m = 64 if not o else 30; k = 24; bot = y + 63.85 - (y0 * k) % 32; q = []
        for i, p in enumerate(f): s = (p[0] if not o else p[2] + .4); q.append((x + m + s * k * (1 if i in (1, 2) or not o else 1), bot - (0 if i < 2 else h * k)))
        quad(f, q if min(v for _, v in q) >= y else [(a, max(y + .15, v)) for a, v in q])
box(-.72, .72, 4.34, 4.50, Z0 - .04, -.02, "zZxXy", "stone"); box(-.80, .80, 4.50, 4.66, Z0 - .12, .06, "zZxXy", "stone", W * 1.05); quad([V(-.80, 4.66, .06), V(.80, 4.66, .06), V(.80, 4.66, Z0 - .12), V(-.80, 4.66, Z0 - .12)], tex("soot", 1.6, .9), W)
part = 2                                                       # on the wall and the mantel: a clock, two candles, a plate, a loaf
def dial(c, r, n, name, d, fr): hoop_ = [(math.cos(T * i / n) * r, math.sin(T * i / n) * r) for i in range(n)]; c = V(*c); up = unit(V(0, 1, -.16 / 1.04)); nn = V(0, .152, .988); P = lambda p, z, k=1.: c + V(p[0] * k, 0, 0) + up * p[1] * k + nn * z; [quad([P(hoop_[i], d), P(hoop_[i + 1], d), P(hoop_[n - 2 - i], d), P(hoop_[n - 1 - i], d)], [(AT[name][0] + 8 + 7.6 * p[0] / r, AT[name][1] + 8 - 7.6 * p[1] / r) for p in (hoop_[i], hoop_[i + 1], hoop_[n - 2 - i], hoop_[n - 1 - i])], W * 1.05) for i in range(n // 2 - 1)]; [quad([P(hoop_[i], 0, 1.18), P(hoop_[(i + 1) % n], 0, 1.18), P(hoop_[(i + 1) % n], d + .03), P(hoop_[i], d + .03)], tex(fr, .2, .1, 2 * i), W, METAL) for i in range(n)]
dial((0, 2.62, -.02), .26, 10, "clock", .05, "gold")
for x in (-1.45, 1.45): hoop(6, ((.12, 2.06), (.12, 2.10), (.05, 2.12), (.045, 2.20), (.085, 2.22)), "gold", kind=METAL + FINE, c=(x, 0, .20)); hoop(6, ((.055, 2.20), (.05, 2.52)), "wax", kind=FINE, c=(x, 0, .20)); lid(6, .05, 2.52, "wax", kind=FINE, c=(x, 0, .20))
hoop(8, ((.03, 2.075), (.20, 2.075)), "pale", W, FINE, c=(-.85, 0, .18)); hoop(8, ((.17, 2.075), (.19, 2.17), (.12, 2.26), (.0, 2.29)), "loaf", kind=FINE, c=(-.85, 0, .18), sx=1.25)
box(.62, .72, 2.06, 2.42, .0, .26, "zZxXY", "wax", V(.9, .35, .28), FINE); box(.73, .84, 2.06, 2.36, .0, .26, "zZxXY", "wax", V(.35, .5, .42), FINE); box(.85, .93, 2.06, 2.44, .0, .26, "zZxXY", "wax", V(.75, .55, .25), FINE)
part = 3                                                       # fire room: two iron dogs, three logs, the crane for the kettle
for x in (-.46, .46): tube([(x, .18, .22), (x, .34, .20), (x, .34, -.50)], .03, "black"); tube([(x, .34, .20), (x, .62, .20)], .032, "black"); hoop(6, ((.0, .60), (.065, .66), (.0, .74)), "gold", kind=METAL, c=(x, 0, .20))
def log(a, b, r): tube([a, b], r, "bark", W, MATTE, 6, ref=(0, 1, 0), ends=False); d = unit(V(*b) - V(*a)); x = unit(np.cross(d, V(0, 1, 0))); y = np.cross(d, x); [quad([(V(*c) + (x * math.cos(T * (j + .5) / 6) + y * math.sin(T * (j + .5) / 6)) * r * 1.05) for j in o], [(AT["end"][0] + 8 + 7 * math.cos(T * (j + .5) / 6), AT["end"][1] + 8 + 7 * math.sin(T * (j + .5) / 6)) for j in o]) for c, o in ((a, (0, 1, 2, 3)), (a, (3, 4, 5, 0)), (b, (3, 2, 1, 0)), (b, (0, 5, 4, 3)))]
log((-.62, .46, -.08), (.62, .46, -.10), .10); log((-.60, .46, -.33), (.60, .46, -.31), .10); log((-.52, .64, -.16), (.54, .62, -.24), .09); box(-.60, .60, .20, .27, -.45, .05, "ZY", "coal", W * 1.2)
done("fireplace", .55, .45)

# ------------------------------------------------------------------ into Blender: one object each with its unwrapping, the shade of joints and corners baked, the scene saved
bpy.ops.wm.read_factory_settings(use_empty=True); PNG = os.path.abspath(sys.argv[2])
mat = bpy.data.materials.new("kit"); mat.use_nodes = True; nt = mat.node_tree; bs = nt.nodes["Principled BSDF"]; at = nt.nodes.new("ShaderNodeVertexColor"); at.layer_name = "Col"; mx = nt.nodes.new("ShaderNodeMix"); mx.data_type = "RGBA"; mx.blend_type = "MULTIPLY"; mx.inputs[0].default_value = 1
im = nt.nodes.new("ShaderNodeTexImage"); im.image = bpy.data.images.load(PNG); im.interpolation = "Closest"; im.image.pack(); nt.links.new(im.outputs["Color"], mx.inputs[7]); nt.links.new(at.outputs["Color"], mx.inputs[6]); nt.links.new(mx.outputs[2], bs.inputs["Base Color"])
golden = [unit(V(math.cos(i * 2.39996) * math.sqrt(1 - ((i + .5) / 48) ** 2), math.sin(i * 2.39996) * math.sqrt(1 - ((i + .5) / 48) ** 2), (i + .5) / 48)) for i in range(48)]; SW, SH = 256, 128; lines = []; X = 0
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
open(sys.argv[1], "w", encoding="utf8").write("package com.newuniverse.nusmp.vfx.client.follower.magic;\n\n/** The Hearthguard's solid things, modelled in Blender: docs/owner/art/follower_rework/hearthguard/kit/make_kit.py writes this file. Drawn by {@link Props#thing}. */\nfinal class HearthguardModels {\n    private HearthguardModels() {}\n\n" + "\n".join(lines) + "\n}\n")
