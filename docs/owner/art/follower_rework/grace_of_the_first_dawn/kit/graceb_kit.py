"""Models the solid things of the Grace's magic, second half, in Blender: unwraps them on magic_kit_graceb.png, bakes the soft shade of joints and corners into the corners' colours, saves graceb_kit.blend beside this file and writes GraceBModels.java.
  <python with bpy> graceb_kit.py <GraceBModels.java to write> <magic_kit_graceb.png>
Blocks. A thing grows along y from its foot at y 0, z = the side it shows. A face: low left, low right, high right, high left, seen from outside."""
import base64, gzip, math, os, re, struct, sys
import bpy, numpy as np
from mathutils import Vector
from mathutils.bvhtree import BVHTree
HERE = os.path.dirname(os.path.abspath(__file__)); AT = eval(re.search(r"^AT = (\{.*?\})\n", open(os.path.join(HERE, "graceb_paint.py"), encoding="utf8").read(), re.S | re.M)[1])
V = lambda *a: np.array(a[0] if len(a) == 1 else a, float); unit = lambda v: v / max(1e-9, np.linalg.norm(v)); mix = lambda a, b, k: a + (b - a) * k; tau = 2 * math.pi; cos, sin = math.cos, math.sin
MATTE, METAL, GEM, GLOW, LEAF = range(5); FINE, FRONT = 8, 16
WHITE = V(1, 1, 1); Q = []; MODELS = {}; part = 0
def quad(p, uv, col=WHITE, kind=MATTE, out=None):
    """out = a direction the face must look to; it is turned round if it does not"""
    p = [V(x) for x in p]; uv = [tuple(map(float, x)) for x in uv]; c = [V(col)] * 4 if np.ndim(col[0]) == 0 else [V(x) for x in col]
    if out is not None and np.cross(p[2] - p[0], p[3] - p[1]) @ out < 0: p, uv, c = ([x[i] for i in (1, 0, 3, 2)] for x in (p, uv, c))
    Q.append((p, uv, c, part, kind))
def cell(n, u0=0, v0=0, u1=1, v1=1):
    """v 0 = the foot of the picture"""
    x, y, w, h = AT[n]; X = lambda u: x + .3 + (w - .6) * u; Y = lambda v: y + .3 + (h - .6) * (1 - v); return [(X(u0), Y(v0)), (X(u1), Y(v0)), (X(u1), Y(v1)), (X(u0), Y(v1))]
def done(name):
    global part
    MODELS[name] = list(Q); Q.clear(); part = 0
def moved(at, f, col=None):
    """everything added since at goes through f (a point to a point)"""
    Q[at:] = [([V(f(q)) for q in p], uv, c if col is None else [x * col for x in c], pr, k) for p, uv, c, pr, k in Q[at:]]
def sheet(name, f, us, vs, kind=LEAF, col=lambda u, v: WHITE, under=None, thick=0., shade=.86, un=lambda u: u, vn=lambda v: v):
    """a skin through f(u, v); under = the picture of its other side, thick away from it"""
    for u0, u1 in zip(us, us[1:]):
        for v0, v1 in zip(vs, vs[1:]):
            p = [V(f(u0, v0)), V(f(u1, v0)), V(f(u1, v1)), V(f(u0, v1))]; uv = cell(name, un(u0), vn(v0), un(u1), vn(v1)); c = [col(u0, v0), col(u1, v0), col(u1, v1), col(u0, v1)]; quad(p, uv, c, kind | (FRONT if under else 0))
            if under:
                n = [unit(np.cross(V(f(u + .01, v)) - V(f(u - .01, v)), V(f(u, v + .01)) - V(f(u, v - .01)))) * thick for u, v in ((u0, v0), (u1, v0), (u1, v1), (u0, v1))]; q = [a - b for a, b in zip(p, n)]; uw = cell(under, un(u0), vn(v0), un(u1), vn(v1)); quad([q[1], q[0], q[3], q[2]], [uw[i] for i in (1, 0, 3, 2)], [c[i] * shade for i in (1, 0, 3, 2)], kind | FRONT)
def loft(name, rings, us=None, vs=None, kind=MATTE, col=lambda i: WHITE, inside=False, turns=1., closed=True):
    """a body through rings of n points each; the picture goes turns times round and once along"""
    n = len(rings[0]); m = len(rings); vs = vs or [i / (m - 1) for i in range(m)]
    for i in range(m - 1):
        a, b = [V(x) for x in rings[i]], [V(x) for x in rings[i + 1]]; mid = (sum(a) + sum(b)) / (2 * n)
        for k in range(n if closed else n - 1):
            j = (k + 1) % n; u0, u1 = (k * turns / n) % 1, (k * turns / n) % 1 + turns / n
            if u1 > 1.001: u0, u1 = 0, turns / n
            f = [a[k], a[j], b[j], b[k]]; out = sum(f) / 4 - mid; quad(f, cell(name, u0, vs[i], u1, vs[i + 1]), [col(i), col(i), col(i + 1), col(i + 1)], kind, -out if inside else out)
def circle(n, r, y=0., turn=0., rz=None, x=0., z=0.): return [V(x + cos(tau * (k + turn) / n) * r, y, z + sin(tau * (k + turn) / n) * (r if rz is None else rz)) for k in range(n)]
def lid(name, ring, look, kind=MATTE, col=WHITE, top=None):
    """closes a ring: a flat top, or a low point"""
    n = len(ring); mid = sum(ring) / n; big = max(np.linalg.norm(p - mid) for p in ring); top = mid if top is None else V(top); x, y, w, h = AT[name]; L = V(look); a = unit(np.cross(L, V(.1, .2, 1))); b = np.cross(L, a); uv = lambda p: (x + w / 2 + (p - mid) @ a / big * (w / 2 - .6), y + h / 2 + (p - mid) @ b / big * (h / 2 - .6))
    for k in range(0, n, 2): p = [ring[k], ring[(k + 1) % n], ring[(k + 2) % n], top]; quad(p, [uv(q) for q in p], col, kind, L)
def along(pts, radii, n, squash=1., up=(0, 0, 1)):
    """rings round a bent line"""
    pts = [V(p) for p in pts]; T = [unit(pts[min(i + 1, len(pts) - 1)] - pts[max(i - 1, 0)]) for i in range(len(pts))]; a = V(up); R = []
    for p, t, r in zip(pts, T, radii): a = unit(a - t * (a @ t)); b = np.cross(t, a); R.append([p + (b * cos(tau * (k + .5) / n) + a * sin(tau * (k + .5) / n) * squash) * r for k in range(n)])
    return R
def box(x0, x1, y0, y1, z0, z1, tex, col=WHITE, faces="xXyYzZ", kind=METAL, tile=0):
    F = {"Z": (((x0, y0, z1), (x1, y0, z1), (x1, y1, z1), (x0, y1, z1)), (0, 0, 1)), "z": (((x1, y0, z0), (x0, y0, z0), (x0, y1, z0), (x1, y1, z0)), (0, 0, -1)), "X": (((x1, y0, z1), (x1, y0, z0), (x1, y1, z0), (x1, y1, z1)), (1, 0, 0)), "x": (((x0, y0, z0), (x0, y0, z1), (x0, y1, z1), (x0, y1, z0)), (-1, 0, 0)), "Y": (((x0, y1, z1), (x1, y1, z1), (x1, y1, z0), (x0, y1, z0)), (0, 1, 0)), "y": (((x0, y0, z0), (x1, y0, z0), (x1, y0, z1), (x0, y0, z1)), (0, -1, 0))}
    for f in faces:
        p, n = F[f]; w = np.linalg.norm(V(p[1]) - V(p[0])); h = np.linalg.norm(V(p[3]) - V(p[0])); name = tex
        if tex == "trim" and f in "yY": name = "gold"
        quad(p, cell(name, 0, 0, min(1, w * tile) if tile and name == tex else 1, 1), col, kind, V(n))
def tooth(u, w, r=0.): return u
S3 = lambda x: x * x * (3 - 2 * x)

# ------------------------------------------------------------------ the lotus: a whole petal, its two halves (they fold over a wound), the pod with its ring of stamens
def lotus(u, v): q = abs(u); return V(u * .40, v, .40 * (q * q * .42) * (1 - .4 * v) + .30 * v * v - .10 * v)
sheet("petal", lotus, (-1, 0, 1), (0, .36, .72, 1), under="petalb", thick=.03, un=lambda u: u / 2 + .5); done("PETAL")
for name, us in (("HALF_L", (-1, -.5, 0)), ("HALF_R", (0, .5, 1))): sheet("petal", lotus, us, (0, .36, .72, 1), under="petalb", thick=.03, un=lambda u: u / 2 + .5); done(name)
R = [circle(8, .05, -.16), circle(8, .16, -.08), circle(8, .20, .08)]; loft("green", R, turns=1); lid("pod", R[-1], (0, 1, 0), top=(0, .11, 0)); part = 1; loft("stamen", [circle(8, .21, .04), circle(8, .30, .20)], kind=LEAF, turns=2.); done("POD")
# ------------------------------------------------------------------ the crown: a gold band with settings, and one long facet of cut glass (six sides, a keel, a point)
n = 16; b = lambda r, y: circle(n, r, y); loft("trim", [b(1.0, -.10), b(1.04, .10)], turns=3.2, kind=METAL); loft("gold", [b(.94, -.10), b(.97, .10)], inside=True, turns=2, kind=METAL)
for y, s in ((.10, 1), (-.10, -1)):
    A, B = b(1.04 if s > 0 else 1.0, y), b(.97 if s > 0 else .94, y)
    for k in range(n): j = (k + 1) % n; quad([A[k], A[j], B[j], B[k]], cell("gold", k % 4 / 4, .6, k % 4 / 4 + .25, 1), kind=METAL, out=V(0, s, 0))
part = 1
for k in range(8):
    a = tau * k / 8; c = V(cos(a) * 1.0, .10, sin(a) * 1.0); o, w = V(cos(a), 0, sin(a)), V(-sin(a), 0, cos(a)); e = [c + o * .10 - V(0, .08, 0), c + w * .13, c - o * .09 - V(0, .08, 0), c - w * .13]; t = [x * 1. + V(0, .16, 0) + (x - c) * -.25 for x in e]
    for i in range(4): j = (i + 1) % 4; quad([e[i], e[j], t[j], t[i]], cell("gold", 0, 0, .5, 1), kind=METAL, out=(e[i] + e[j]) / 2 - c)
done("CIRCLET")
rows = ((.03, -.10), (.105, .10), (.13, .34), (.095, .70), (.0, 1.12)); loft("glass", [circle(6, r, y, .5, r * .62) for r, y in rows], kind=GEM, turns=3, vs=(0, .16, .36, .7, 1), col=lambda i: (V(1, .86, .78), WHITE, WHITE, WHITE, V(1, .96, 1))[i])
moved(0, lambda p: p); done("FACET")
for k, (r, h, s) in enumerate(((.10, .42, 1.), (.07, .30, 1.4))): loft("glass", [[V(cos(tau * i / 3 + k) * r * q, y * h, sin(tau * i / 3 + k) * r * q * s) for i in range(3)] for q, y in ((.02, -.6), (1, 0), (.02, .7))], kind=GEM, turns=1, vs=(.2, .5, .9)); done("SPLINT" if k == 0 else "CHIP")
# ------------------------------------------------------------------ the wing: a flight feather, a covert, one length of the arm of the wing covered in down
sheet("quill", lambda u, v: V(u * .17 + .05 * v * v, v, .10 * (1 - u * u) * (1 - v) - .24 * v * v), (-1, 0, 1), (0, .4, .75, 1), un=lambda u: u / 2 + .5, col=lambda u, v: WHITE * (.80 + .20 * min(1, v * 2))); done("QUILL")
sheet("covert", lambda u, v: V(u * .24, v, .16 * (1 - u * u) * (.6 + .4 * v) - .22 * v * v), (-1, 0, 1), (0, .55, 1), un=lambda u: u / 2 + .5, col=lambda u, v: WHITE * (.84 + .16 * v)); done("COVERT")
loft("down", [circle(6, r, y, rz=r * .7) for r, y in ((.10, -.05), (.17, .25), (.17, .75), (.10, 1.05))], turns=2); lid("down", circle(6, .10, 1.05, rz=.07), (0, 1, 0)); done("WINGARM")
# ------------------------------------------------------------------ the sunrise altar piece: half a sun with a sleeping face, straight and flaming rays, the carved horizon it stands on
N = 10; hd = lambda r: .10 + .46 * math.sqrt(max(0, 1 - r * r * .94)); P = lambda r, k, z=None: V(cos(math.pi * k / N) * r, sin(math.pi * k / N) * r, hd(r) if z is None else z); x, y, w, h = AT["face"]; uv = lambda r, k: (x + w / 2 + cos(math.pi * k / N) * r * (w / 2 - .5), y + h - .5 - sin(math.pi * k / N) * r * (h - 1))
for r0, r1 in ((1, .86), (.86, .60), (.60, .30)):
    for k in range(N): quad([P(r0, k), P(r0, k + 1), P(r1, k + 1), P(r1, k)], [uv(r0, k), uv(r0, k + 1), uv(r1, k + 1), uv(r1, k)], METAL and WHITE, METAL, V(0, 0, 1))
for k in range(0, N, 2): quad([P(.30, k), P(.30, k + 1), P(.30, k + 2), P(0, k)], [uv(.30, k), uv(.30, k + 1), uv(.30, k + 2), uv(0, k)], WHITE, METAL, V(0, 0, 1))
nose = [V(-.07, .06, hd(.1) - .02), V(.07, .06, hd(.1) - .02), V(.03, .40, hd(.4) - .01), V(-.03, .40, hd(.4) - .01)]; tip = V(0, .10, hd(.1) + .13)
for a, b, o in ((0, 3, (-1, 0, .5)), (1, 2, (1, 0, .5))): quad([nose[a], tip, tip, nose[b]], cell("gold", 0, .3, .4, .9), WHITE * (1 if a else .92), METAL, V(o))
for k in range(N): quad([P(1, k, -.12), P(1, k + 1, -.12), P(1, k + 1), P(1, k)], cell("trim", k / N, 0, (k + 1) / N, 1), WHITE, METAL, P(1, k + .5, 0)); 
for k in range(0, N, 2): quad([P(1, k, -.12), P(1, k + 1, -.12), P(1, k + 2, -.12), V(0, 0, -.30)], cell("gold", 0, 0, 1, 1), WHITE * .8, METAL, V(0, 0, -1))
done("SUNFACE")
def ray(tex, name, pts, wide):
    for (x0, y0), (x1, y1), w0, w1 in zip(pts, pts[1:], wide, wide[1:]):
        for s in (-1, 1):
            for z, o in ((.11, 1), (-.07, -1)): p = [V(x0, y0, z * w0 / .15), V(x0 + s * w0, y0, 0), V(x1 + s * w1, y1, 0), V(x1, y1, z * w1 / .15)]; q = cell(tex, .02 if s < 0 else .52, y0 * .98, .48 if s < 0 else .98, y1 * .98); quad(p, q, WHITE * (1 if o > 0 else .75), METAL, V(s * .4, 0, o))
    done(name)
ray("raya", "RAY", ((0, 0), (0, .55), (0, 1)), (.15, .115, .0)); ray("rayb", "WAVY", ((0, 0), (.07, .22), (-.06, .47), (.05, .72), (0, 1)), (.13, .125, .10, .07, .0))
box(-1, 1, 0, .16, -.2, .30, "trim", tile=.5); box(-.94, .94, .16, .24, -.14, .24, "gold"); done("HORIZON")
# ------------------------------------------------------------------ the standing lantern: a stepped foot, four posts, three panes, a door of its own, a curved roof with a ring
sq = lambda r, y: circle(4, r * 1.4142, y, .5)
loft("trim", [sq(.30, 0), sq(.28, .09)], kind=METAL, turns=2.); loft("gold", [sq(.28, .09), sq(.13, .16)], kind=METAL); loft("gold", [sq(.09, .15), sq(.07, .36), sq(.24, .44)], kind=METAL); loft("trim", [sq(.255, .44), sq(.255, .52)], kind=METAL, turns=2.)
for a in range(4):                                             # the posts and the panes; the door's side (front) stays open, and the inner sides of the others can be seen through it
    g = tau * a / 4; T = lambda p, g=g: V(p[0] * cos(g) + p[2] * sin(g), p[1], -p[0] * sin(g) + p[2] * cos(g)); at = len(Q); box(.185, .245, .52, 1.10, .185, .245, "gold", faces="xXzZ")
    if a: quad([(-.19, .52, .215), (.19, .52, .215), (.19, 1.10, .215), (-.19, 1.10, .215)], cell("pane"), WHITE, MATTE); quad([(.19, .52, .195), (-.19, .52, .195), (-.19, 1.10, .195), (.19, 1.10, .195)], cell("pane"), V(1, .9, .7), MATTE)
    moved(at, T)
quad([(-.24, .525, .24), (.24, .525, .24), (.24, .525, -.24), (-.24, .525, -.24)], cell("gold"), WHITE, METAL)
loft("trim", [sq(.255, 1.10), sq(.27, 1.17)], kind=METAL, turns=2.); loft("roof", [sq(.40, 1.20), sq(.22, 1.32), sq(.09, 1.52)], kind=METAL, turns=1.); loft("gold", [sq(.27, 1.14), sq(.40, 1.20)], kind=METAL, col=lambda i: WHITE * .7)
for k in range(4): a = tau * (k + .5) / 4; c = V(cos(a) * .55, 1.20, sin(a) * .55); t = c + V(cos(a) * .10, .13, sin(a) * .10); s = V(-sin(a), 0, cos(a)) * .05; i = V(cos(a), 0, sin(a)) * -.10; quad([c - s + i, c + s + i, t, t], cell("gold", 0, .5, .4, 1), WHITE, LEAF)
ringp = [V(cos(tau * k / 6) * .08, 1.60 + sin(tau * k / 6) * .08, 0) for k in range(6)]
for k in range(6): a, b = ringp[k], ringp[(k + 1) % 6]; c = V(0, 1.60, 0); o = lambda p, s: p + unit(p - c) * s; quad([o(a, .02), o(b, .02), o(b, -.02), o(a, -.02)], cell("gold", 0, .5, .3, .9), WHITE, LEAF)
done("LANTERN")
box(0, .38, 0, .58, -.02, .02, "pane", faces="zZ", kind=MATTE); box(0, .38, 0, .58, -.02, .02, "gold", faces="xXyY"); box(.33, .36, .24, .33, .02, .06, "gold", faces="xXyYZ"); done("LAMPDOOR")
loft("sun", [circle(8, max(.001, sin(math.pi * i / 6)), -cos(math.pi * i / 6)) for i in range(7)], turns=1.); done("SUNBALL")
# ------------------------------------------------------------------ the old blossom tree: one great branch that reaches along y, 13.5 long; its side branches; five-petalled blossoms in clusters. HANG = where the four heavy petals hang (GraceBMoves.HANG has the same numbers)
R_ = np.random.RandomState(11); path = [V(*p) for p in ((0, 0, -.9), (.25, 1.6, -.35), (.0, 3.2, .15), (-.45, 4.8, .25), (-.35, 6.4, .55), (.15, 8.0, .60), (.35, 9.6, .40), (.05, 11.1, .55), (-.30, 12.4, .35), (-.35, 13.5, .0))]; rad = (.62, .52, .44, .40, .35, .29, .23, .17, .11, .03)
def limb(pts, rs, n, seed): R = along(pts, rs, n); loft("bark", R, turns=1., vs=[(seed + i * .37) % 1 * .45 for i in range(len(R))]) if False else [quad(f, [(AT["bark"][0] + (seed * 23 + i * 11) % 44 + (0 if q in (0, 1) else 18), AT["bark"][1] + .5 + 31 * (k + (q in (1, 2))) / n) for q in range(4)], WHITE, MATTE, sum(f) / 4 - (V(pts[i]) + V(pts[i + 1])) / 2) for i in range(len(pts) - 1) for k in range(n) for f in [[R[i][k], R[i][(k + 1) % n], R[i + 1][(k + 1) % n], R[i + 1][k]]]]
limb(path, rad, 6, 1); part = 1; tips = [path[-1], path[-2]]
for j, (i, d, L) in enumerate(((1, (1, .55, .35), 1.7), (2, (-1, .7, .3), 2.2), (3, (.9, .9, .4), 2.4), (4, (-1, .8, -.1), 2.3), (5, (1, .8, .25), 2.5), (6, (-1, .9, .35), 2.0), (7, (1, 1, .1), 1.6), (8, (-.7, 1, .3), 1.0))):
    a = path[i]; d = unit(V(d)); b = a + d * L * .5 + V(0, 0, .16); c = a + d * L + V(0, .15, .42); limb([a, b, c], (rad[i] * .52, rad[i] * .32, .03), 4, j + 3); tips += [c, b, mix(b, c, .55)]
part = 2
for j, c in enumerate(tips + [path[k] for k in (3, 5, 6, 7)]):
    for q in range(2 if j % 3 else 3):
        g = unit(V(R_.randn(), R_.randn() * .7, R_.randn())); at = c + g * (.16 + .10 * R_.rand()); a = unit(np.cross(g, V(.3, .8, .5))); b = np.cross(g, a); s = .27 + .12 * R_.rand(); z = g * s * .35
        for h0, h1, u0, u1 in ((-1, 0, 0, .5), (0, 1, .5, 1)): e = lambda h, v: at + a * s * h + b * s * v + z * abs(h); quad([e(h0, -1), e(h1, -1), e(h1, 1), e(h0, 1)], cell("blossom", u0, 0, u1, 1), WHITE * (.88 + .12 * R_.rand()), LEAF)
for j, c in enumerate(tips[2:]):
    if j % 2: continue
    d = unit(V(R_.randn(), R_.rand() + .3, R_.randn())); s = unit(np.cross(d, V(.2, .3, .9))); quad([c - s * .11, c + s * .11, c + s * .11 + d * .5, c - s * .11 + d * .5], cell("leaf"), WHITE, LEAF)
done("BRANCH")
def great(u, v): q = abs(u); return V(u * .82, v * 2.3, .55 * q ** 2.2 * (1 - .3 * v) + .62 * v * v - .42 * v)
sheet("great", great, (-1, -.5, 0, .5, 1), (0, .22, .46, .70, 1), kind=LEAF, under="greatb", thick=.10, un=lambda u: u / 2 + .5, shade=.92); done("GREAT")
# ------------------------------------------------------------------ the frozen water (drawn as clear glass by GraceBMoves): a crown of water with nine points, its beads, a hanging drop; the lotus leaf over the pond
n = 18; ring = lambda i, r, y: V(cos(tau * i / n) * r, y, sin(tau * i / n) * r); pr = lambda i: 1. if i % 2 == 0 else 0.; big = lambda i: 1 + .22 * sin(i * 2.1) 
rowsW = [[ring(i, 1.12, 0) for i in range(n)], [ring(i, .84, .10) for i in range(n)], [ring(i, .72, .42) for i in range(n)], [ring(i, .80 + .10 * pr(i), .62 + .26 * pr(i) * big(i)) for i in range(n)]]; loft("white", rowsW, turns=n)
part = 1
for i in range(0, n, 2):
    a = tau * i / n; o = V(cos(a), 0, sin(a)); w = V(-sin(a), 0, cos(a)); y = .84 + .26 * (big(i) - 1); A = o * .90 + V(0, y, 0); B = o * 1.02 + V(0, y + .30 * big(i), 0); C = o * 1.16 + V(0, y + .46 * big(i), 0)
    r0, r1 = [A + w * .075, A + o * .06, A - w * .075, A - o * .06], [B + w * .035, B + o * .03, B - w * .035, B - o * .03]; loft("white", [r0, r1], turns=4); s = .085; b0 = [C + w * s, C + o * s, C - w * s, C - o * s]; loft("white", [r1, b0, [C + V(0, s * 1.2, 0)] * 4], turns=4)
done("SPLASH")
loft("white", [circle(6, r, y) for r, y in ((.001, -.42), (.22, -.30), (.32, -.08), (.24, .16), (.09, .42), (.001, .72))], turns=6); done("DROP")
n = 12; dish = lambda r, k: V(cos(tau * k / n) * r, .06 + .30 * r ** 3 + .05 * r * sin(k * 2.7), sin(tau * k / n) * r); x, y, w, h = AT["pad"]; uv = lambda r, k: (x + w / 2 + cos(tau * k / n) * r * (w / 2 - 1), y + h / 2 + sin(tau * k / n) * r * (h / 2 - 1))
for s in (1, -1):
    for r0, r1 in ((1, .62), (.62, .25)):
        for k in range(n): quad([dish(r0, k), dish(r0, k + 1), dish(r1, k + 1), dish(r1, k)] if s > 0 else [q - V(0, .035, 0) for q in (dish(r0, k), dish(r0, k + 1), dish(r1, k + 1), dish(r1, k))], [uv(r0, k), uv(r0, k + 1), uv(r1, k + 1), uv(r1, k)], WHITE if s > 0 else V(.82, .92, .70), MATTE, V(0, s, 0))
    lid("pad", [dish(.25, k) - V(0, .035 * (s < 0), 0) for k in range(n)], (0, s, 0), col=WHITE if s > 0 else V(.82, .92, .7)); q = Q[-6:]; Q[-6:] = [(p, [(x + w / 2 + (a - x - w / 2) * .25, y + h / 2 + (b - y - h / 2) * .25) for a, b in u], c, pp, k) for p, u, c, pp, k in q]
R = along([V(0, .06, 0), V(.10, -.35, .05), V(.02, -.8, .22), V(-.10, -1.1, .55)], (.055, .05, .045, .02), 4); loft("green", R, turns=1); done("LEAFPAD")
# ------------------------------------------------------------------ the golden gate: one wing (hinge at x 0, it reaches along +x, the sun rises at its far edge), and the frame with two columns and an arch
W, D = 1.7, .16; high = lambda x: 4.1 + .98 * math.sqrt(max(0, 1 - ((W - x) / (W + .04)) ** 2)); xs = [0, .34, .85, 1.28, W]
for a, b in zip(xs, xs[1:]):
    top = lambda x: high(x) / high(W)
    for s in (1, -1):
        for v0, v1, mid in ((0, .5, False), (.5, 1, True)): ya = lambda x, v: high(x) * v; p = [V(a, ya(a, v0), D * s), V(b, ya(b, v0), D * s), V(b, ya(b, v1), D * s), V(a, ya(a, v1), D * s)]; g = lambda x, v: (AT["door"][0] + .5 + 47 * x / W, AT["door"][1] + 95.5 - 95 * v * top(x)); quad(p, [g(a, v0), g(b, v0), g(b, v1), g(a, v1)], WHITE, METAL, V(0, 0, s))
    quad([V(a, high(a), D), V(b, high(b), D), V(b, high(b), -D), V(a, high(a), -D)], cell("gold"), WHITE, METAL, V(0, 1, 0))
quad([V(W, 0, D), V(W, 0, -D), V(W, high(W), -D), V(W, high(W), D)], cell("gold", 0, .2, .2, 1), WHITE, METAL, V(1, 0, 0)); part = 1
for s in (1, -1):                                              # the relief: a quarter of the sun and its rays stand out of the wing
    y0 = 5.08 * .385; Z = lambda r: s * (D + .02 + .20 * math.sqrt(max(0, 1 - r * r))); q = lambda r, k: V(W - cos(math.pi / 8 * k) * .56 * r, y0 + sin(math.pi / 8 * k) * .56 * r, Z(r))
    for r0, r1 in ((1, .6), (.6, .01)):
        for k in range(4): quad([q(r0, k), q(r0, k + 1), q(r1, k + 1), q(r1, k)], cell("sun", k / 4, 0, k / 4 + .25, 1), V(1.0, .97, .85), METAL, V(0, 0, s))
    for k in range(5):
        a = math.pi / 2 * (k + .35) / 5.2; d = V(-cos(a), sin(a), 0); w = V(-sin(a), -cos(a), 0); c = V(W, y0, D * s); L = min(1.62 / max(.05, cos(a)), 2.7 if k < 4 else 2.85) * .95; p0, p1 = c + d * .68, c + d * L; h = V(0, 0, .085 * s)
        for e in (1, -1): quad([p0 + h, p0 + w * e * .075, p1 + w * e * .15, p1 + h * .9], cell("raya", .02 if e * s > 0 else .52, .1, .48 if e * s > 0 else .98, .95), WHITE, METAL, V(0, 0, s) + w * e * .3)
done("GATEWING")
for s in (1, -1):
    X = s * (W + .30); C = lambda r, y: circle(8, r, y, .5, x=X); at = len(Q); loft("trim", [C(.46, 0), C(.44, .30)], kind=METAL, turns=1.6); loft("gold", [C(.44, .30), C(.30, .46)], kind=METAL); loft("silk", [C(.27, .44), C(.23, 3.9)], kind=MATTE, turns=1., vs=(.35, 1)); loft("gold", [C(.24, 3.85), C(.38, 4.10)], kind=METAL); loft("trim", [C(.40, 4.10), C(.42, 4.36)], kind=METAL, turns=1.6)
N = 8; arc = lambda k, r, z: V(-cos(math.pi * k / N) * r * 1.0, 4.30 + sin(math.pi * k / N) * r * .60, z)
for k in range(N):
    for s in (1, -1): quad([arc(k, 1.62, .24 * s), arc(k + 1, 1.62, .24 * s), arc(k + 1, 2.30, .24 * s), arc(k, 2.30, .24 * s)], cell("trim", k % 5 / 5, 0, k % 5 / 5 + .2, 1), WHITE, METAL, V(0, 0, s))
    quad([arc(k, 2.30, .24), arc(k + 1, 2.30, .24), arc(k + 1, 2.30, -.24), arc(k, 2.30, -.24)], cell("gold"), WHITE, METAL, arc(k + .5, 1, 0) - V(0, 4.3, 0)); quad([arc(k, 1.62, .24), arc(k + 1, 1.62, .24), arc(k + 1, 1.62, -.24), arc(k, 1.62, -.24)], cell("gold"), WHITE * .7, METAL, V(0, 4.3, 0) - arc(k + .5, 1, 0))
part = 1; c = V(0, 5.72, 0)                                      # the half sun that crowns the arch
for k in range(5):
    a = math.pi * (k + .5) / 5; d = V(cos(a), sin(a), 0); w = V(-sin(a), cos(a), 0)
    for s in (1, -1):
        for e in (1, -1): quad([c + d * .22 + V(0, 0, .12 * s), c + d * .22 + w * .10 * e, c + d * .78, c + d * .78], cell("raya", .02 if e > 0 else .52, 0, .48 if e > 0 else .98, 1), WHITE, METAL, V(0, 0, s))
loft("sun", [circle(8, .30 * sin(math.pi * (i + 1) / 6), 5.72 - .30 * cos(math.pi * (i + 1) / 6)) for i in range(5)], turns=1.); done("GATEFRAME")
def cape(u, v):
    a = math.pi * (.5 + (u - .5) * mix(1.50, 1.34, v)) - math.pi; r = mix(.30, .60, S3(min(1, (1 - v) * 1.0))) + .045 * sin(u * tau * 6) * (1 - v); up = 1.46 - .10 * (abs(u - .5) * 2) ** 2 if v > .99 else 1.42 * v + .06; return V(cos(a) * r * 1.12, up, sin(a) * r)
sheet("cloak", cape, [i / 12 for i in range(13)], (0, .22, .55, .86, 1), vn=lambda v: v); done("CLOAK")
# ------------------------------------------------------------------ the vault of night: a dome of radius 1, cut into eleven thick pieces along the borders of its nearest points; stars on the inside, gold in the broken edges
SEEDS = [unit(V(cos(a) * c, s, sin(a) * c)) for a, s, c in [(tau * (k + .5) / 6 + .13 * (k % 2), .26 + .10 * (k % 3), .95) for k in range(6)] + [(tau * k / 4 + .3, .78, .62) for k in range(4)] + [(.4, 1., .06)]]
def cellof(i):
    """the border of a piece on the dome, by cutting a polygon in the plane that touches it"""
    c = SEEDS[i]; a = unit(np.cross(c, V(.2, .3, .93))); b = np.cross(c, a); P = [c * .9 + (a * cos(tau * k / 24) + b * sin(tau * k / 24)) * 1.6 for k in range(24)]
    for n in [unit(c - s) for j, s in enumerate(SEEDS) if j != i] + [V(0, 1, 0)]:
        O = []
        for p, q in zip(P, P[1:] + P[:1]):
            d, e = p @ n + (.02 if n[1] == 1 else 0), q @ n + (.02 if n[1] == 1 else 0)
            if d >= 0: O.append(p)
            if d * e < 0: O.append(p + (q - p) * d / (d - e))
        P = O
    P = [unit(p) for p in P]; O = []
    for p, q in zip(P, P[1:] + P[:1]):
        if np.linalg.norm(p - q) < .04: continue
        O.append(p)
        if np.linalg.norm(p - q) > .75: O.append(unit(p + q))
    return O if len(O) % 2 == 0 else O[:1] + [unit(O[0] + O[1])] + O[1:]
CEN = []
for i in range(len(SEEDS)):
    P = cellof(i); c = unit(sum(P)); CEN.append(c); a = unit(np.cross(c, V(.2, .3, .93))); b = np.cross(c, a)
    for r, tex, s in ((1.0, "nightout", 1), (.90, "nightin", -1)):
        x, y, w, h = AT[tex]; uv = lambda p: (x + w / 2 + max(-.98, min(.98, p @ a * 1.15)) * (w / 2 - .5), y + h / 2 + max(-.98, min(.98, p @ b * 1.15)) * (h / 2 - .5)); M = [unit(p + c * .9) for p in P]
        for k in range(len(P)): j = (k + 1) % len(P); f = [P[k], P[j], M[j], M[k]]; quad([q * r for q in f], [uv(q) for q in f], WHITE, MATTE, c * s)
        for k in range(0, len(P), 2): f = [M[k], M[(k + 1) % len(P)], M[(k + 2) % len(P)], c]; quad([q * r for q in f], [uv(q) for q in f], WHITE, MATTE, c * s)
    for k in range(len(P)): j = (k + 1) % len(P); quad([P[k] * .9, P[j] * .9, P[j], P[k]], cell("edge", 0, 0, 1, 1), WHITE, MATTE, (P[k] + P[j]) / 2 - c)
    moved(0, lambda p, c=c: p - c); done(f"NIGHT{i}")
# ------------------------------------------------------------------ the arm: a palm (it looks along +z, the fingers go along +y, the thumb is at +x), one joint of a finger, the forearm with its band, a wide sleeve that hangs down
palm = [[V(x * w, y, z * d + o) for x, z in ((1, .45), (.55, 1), (-.55, 1), (-1, .45), (-1, -.5), (-.5, -1), (.5, -1), (1, -.5))] for y, w, d, o in ((-.12, .25, .17, 0), (.12, .34, .19, .01), (.50, .47, .20, .0), (.86, .47, .15, -.02), (.98, .42, .11, -.03))]
loft("skin", palm, turns=4); lid("skin", palm[-1], (0, 1, 0)); at = len(Q); loft("skin", [[V(.30, .10, 0) + V(x * .17, y * .15 + x * .0, z * .15) + V(.0, 0, 0) for x, y, z in ((0, -1, 0), (.7, 0, .9), (0, 1.2, .3), (-.6, 0, -.9))], [V(.56, .36, .10) + V(x * .10, y * .10, z * .11) for x, y, z in ((.5, -1, 0), (.7, 0, .9), (-.3, 1.2, .3), (-.6, 0, -.9))]], turns=4); PALM = list(Q); done("PALM")
def mirrored(faces): return [([V(-p[i][0], p[i][1], p[i][2]) for i in (1, 0, 3, 2)], [uv[i] for i in (1, 0, 3, 2)], [c[i] for i in (1, 0, 3, 2)], pr, k) for p, uv, c, pr, k in faces]
Q.extend(mirrored(PALM)); done("PALM_L")
loft("skin", [[V(x * r, y, z * r * .92) for x, z in ((1, .3), (.45, 1), (-.45, 1), (-1, .3), (-.7, -.9), (.7, -.9))] for r, y in ((.78, -.06), (1., .10), (.92, .55), (.98, .92), (.70, 1.08))], turns=2, vs=(.1, .3, .5, .7, .9)); lid("skin", [V(x * .70, 1.08, z * .64) for x, z in ((1, .3), (.45, 1), (-.45, 1), (-1, .3), (-.7, -.9), (.7, -.9))], (0, 1, 0)); moved(0, lambda p: V(p[0] * .33, p[1], p[2] * .33)); done("JOINT")
loft("skin", [circle(8, r, y, rz=r * .85) for r, y in ((.36, -2.6), (.31, -1.2), (.24, -.05))], turns=2); part = 1; loft("trim", [circle(8, .30, -.42, rz=.27), circle(8, .285, -.18, rz=.26)], turns=1.6, kind=METAL)
for y, r in ((-.18, .285), (-.42, .30)): A, B = circle(8, r, y, rz=r * .91), circle(8, r - .06, y, rz=(r - .06) * .91); [quad([A[k], A[(k + 1) % 8], B[(k + 1) % 8], B[k]], cell("gold", 0, .5, .3, 1), WHITE, METAL, V(0, 1 if y > -.3 else -1, 0)) for k in range(8)]
part = 0
def bell(k, v, n=14):
    """v 0 = the hem, near the wrist; 1 = far up the arm. The hem hangs far down (-x is down when the arm lies along the ground)"""
    a = tau * k / n; low = max(0, -cos(a)); r = mix(.92, .46, v ** .6) * (1 + .06 * sin(k * tau / n * 7) * (1 - v)); hang = 1.45 * low ** 1.5 * (1 - v) ** 1.2; return V(cos(a) * r - hang, mix(-.75, -4.6, v) - .30 * low * (1 - v), sin(a) * r * .95)
VS = (0, .22, .55, 1); n = 14
for i in range(3):
    for k in range(n):
        f = [bell(k, VS[i]), bell(k + 1, VS[i]), bell(k + 1, VS[i + 1]), bell(k, VS[i + 1])]; mid = V(-.3 * (1 - VS[i]), f[0][1], 0); out = sum(f) / 4 - mid; out[1] = 0; u = (k % 7) / 7; vv = ((0, .36), (.36, .66), (.66, 1))[i]
        quad(f, cell("silk", u, vv[0], u + 1 / 7, vv[1]), WHITE, MATTE, out); quad([V(p[0] * .965, p[1], p[2] * .965) for p in f], cell("silk", u, .40, u + 1 / 7, .9), V(1, .76, .74) if i == 0 else V(.86, .56, .60), MATTE, -out)
loft("trim", [circle(14, .455, -4.56, rz=.44), circle(14, .47, -4.74, rz=.455)], turns=1.5, kind=METAL); tuck = circle(14, .26, -4.98, rz=.25); loft("silk", [circle(14, .45, -4.74, rz=.435), tuck], turns=2, vs=(.7, .9)); lid("silk", tuck, (0, -1, 0))      # the shoulder: gathered and closed, she sees it from behind
ARM = list(Q); done("SLEEVE_ARM"); Q.extend(mirrored(ARM)); done("SLEEVE_ARM_L")

# ------------------------------------------------------------------ into Blender: one object each with its unwrapping, the shade of joints and corners baked, the scene saved
bpy.ops.wm.read_factory_settings(use_empty=True)
mat = bpy.data.materials.new("graceb kit"); mat.use_nodes = True; nt = mat.node_tree; bs = nt.nodes["Principled BSDF"]; at = nt.nodes.new("ShaderNodeVertexColor"); at.layer_name = "Col"; mx = nt.nodes.new("ShaderNodeMix"); mx.data_type = "RGBA"; mx.blend_type = "MULTIPLY"; mx.inputs[0].default_value = 1
im = nt.nodes.new("ShaderNodeTexImage"); im.image = bpy.data.images.load(os.path.abspath(sys.argv[2])); im.interpolation = "Closest"; im.image.pack(); nt.links.new(im.outputs["Color"], mx.inputs[7]); nt.links.new(im.outputs["Alpha"], bs.inputs["Alpha"]); nt.links.new(at.outputs["Color"], mx.inputs[6]); nt.links.new(mx.outputs[2], bs.inputs["Base Color"])
golden = [unit(V(cos(i * 2.39996) * math.sqrt(1 - ((i + .5) / 40) ** 2), sin(i * 2.39996) * math.sqrt(1 - ((i + .5) / 40) ** 2), (i + .5) / 40)) for i in range(40)]
FAR = {"GATEFRAME": .5, "GATEWING": .3, "SUNFACE": .4, "LANTERN": .25, "BRANCH": .6, "PALM": .3, "SLEEVE_ARM": .8, "PALM_L": .3, "SLEEVE_ARM_L": .8, "HORIZON": .3}; X = 0.
for name, faces in MODELS.items():
    body = [f for f in faces if f[4] & 7 != LEAF]; tree = BVHTree.FromPolygons([Vector(p) for f in body for p in f[0]], [[4 * i + k for k in range(4)] for i in range(len(body))]) if body else None; far = FAR.get(name, .12); out = []
    for p, uv, c, prt, kind in faces:
        n = unit(np.cross(p[2] - p[0], p[3] - p[1])); mid = sum(p) / 4; shade = []
        for x, col in zip(p, c):
            if tree is None or kind & 7 == LEAF or name.startswith("NIGHT") or name in ("SPLASH", "DROP"): shade.append(col); continue
            t = unit(np.cross(n, V(.31, .87, .39))); b = np.cross(n, t); at_ = x + (mid - x) * .15 + n * .012; hit = 0
            for g in golden: h = tree.ray_cast(Vector(at_), Vector(t * g[0] + b * g[1] + n * g[2]), far); hit += (1 - h[3] / far) if h[0] is not None else 0
            shade.append(col * mix(1, .50, min(1, 1.6 * hit / len(golden))))
        out.append((p, uv, shade, prt, kind))
    MODELS[name] = out; me = bpy.data.meshes.new(name); me.from_pydata([(x[0], -x[2], x[1]) for f in out for x in f[0]], [], [[4 * i + k for k in range(4)] for i in range(len(out))]); uvl = me.uv_layers.new(name="UVMap"); cl = me.color_attributes.new("Col", "FLOAT_COLOR", "CORNER")
    for i, f in enumerate(out):
        for k in range(4): uvl.data[4 * i + k].uv = (f[1][k][0] / 256, 1 - f[1][k][1] / 256); cl.data[4 * i + k].color = (*f[2][k], 1)
    lo, hi = min(x[0] for f in out for x in f[0]), max(x[0] for f in out for x in f[0]); me.materials.append(mat); ob = bpy.data.objects.new(name, me); bpy.context.collection.objects.link(ob); ob.location.x = X - lo; X += hi - lo + .5; print(name, len(out), flush=True)
bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, "graceb_kit.blend"))
def text(faces):
    a = b"".join(struct.pack(">12h8h", *(int(round(v * 2000)) for x in f[0] for v in x), *(int(round(v * 16)) for x in f[1] for v in x)) + bytes(int(round(255 * min(1, max(0, v)))) for x in f[2] for v in x) + bytes((f[3], f[4])) for f in faces); return base64.b64encode(gzip.compress(a, 9, mtime=0)).decode()
L = ["package com.newuniverse.nusmp.vfx.client.follower.magic;", "", "/** The solid things of the Grace's magic, second half, modelled in Blender: docs/owner/art/follower_rework/grace_of_the_first_dawn/kit/graceb_kit.py writes this file. Drawn by {@link Props#thing}. */", "final class GraceBModels {", "    private GraceBModels() {}", ""]
for name, faces in MODELS.items(): s = text(faces); L.append(f"    static final Props.Model {name} = Props.read({len(faces)}, {max(f[3] for f in faces) + 1},\n            " + "\n            + ".join(f'"{s[i:i + 230]}"' for i in range(0, len(s), 230)) + ");")
L.append(f"    static final Props.Model[] NIGHT = {{{', '.join(f'NIGHT{i}' for i in range(len(SEEDS)))}}};"); L.append("    /** The middle of every piece on a dome of radius 1. */\n    static final float[] NIGHT_AT = {" + ", ".join(f"{v:.4f}f" for c in CEN for v in c) + "};")
open(sys.argv[1], "w", encoding="utf8").write("\n".join(L) + "\n}\n")
