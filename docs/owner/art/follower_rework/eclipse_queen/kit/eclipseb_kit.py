"""Models the solid things of the Eclipse Queen's magic, second half, in Blender: unwraps them on magic_kit_eclipseb.png, bakes the soft shade of joints and corners into the corners' colours, saves eclipseb_kit.blend beside this file and writes EclipseBModels.java.
  <python with bpy> eclipseb_kit.py <EclipseBModels.java to write> <magic_kit_eclipseb.png>
Blocks. A thing grows along y from its foot at y 0, z = the side it shows. A face: low left, low right, high right, high left, seen from outside."""
import base64, gzip, math, os, re, struct, sys
import bpy, numpy as np
from mathutils import Vector
from mathutils.bvhtree import BVHTree
HERE = os.path.dirname(os.path.abspath(__file__)); AT = eval(re.search(r"^AT = (\{.*?\})\n", open(os.path.join(HERE, "eclipseb_paint.py"), encoding="utf8").read(), re.S | re.M)[1])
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

S3 = lambda x: x * x * (3 - 2 * x)
def planar(name, x0, y0, x1, y1):
    """the picture lies flat over x0..x1, y0..y1 of the model"""
    X, Y, w, h = AT[name]; return lambda p: (X + .4 + (w - .8) * min(1, max(0, (p[0] - x0) / (x1 - x0))), Y + .4 + (h - .8) * (1 - min(1, max(0, (p[1] - y0) / (y1 - y0)))))
def slab(a, b, z, tex, edge, un, kind=MATTE, ekind=METAL, back=None, ends=True):
    """a flat thick piece between two lines of points a (outer) and b (inner), z half its thickness"""
    f = lambda p, s: V(p[0], p[1], z * s); n = len(a) - 1; bk = back or tex; ub = un if back is None else None
    for i in range(n):
        q = [a[i], a[i + 1], b[i + 1], b[i]]; quad([f(p, 1) for p in q], [un(p) for p in q], WHITE, kind, V(0, 0, 1)); quad([f(p, -1) for p in q], [un(p) for p in q] if ub else cell(bk), WHITE, kind, V(0, 0, -1)); m = (V(*a[i], 0) + V(*a[i + 1], 0)) / 2; o = m - (V(*b[i], 0) + V(*b[i + 1], 0)) / 2; e = cell(edge, (i % 4) / 4, 0, (i % 4) / 4 + .25, .5)
        quad([f(a[i], -1), f(a[i + 1], -1), f(a[i + 1], 1), f(a[i], 1)], e, WHITE, ekind, o); np.linalg.norm(V(*b[i]) - V(*b[i + 1])) > 1e-3 and quad([f(b[i], -1), f(b[i + 1], -1), f(b[i + 1], 1), f(b[i], 1)], e, V(.8, .8, .8), ekind, -o)
    if ends:
        for i, o in ((0, 0), (n, n - 1)):
            if np.linalg.norm(V(*a[i]) - V(*b[i])) > 1e-3: d = V(*a[i], 0) - V(*a[n if i == 0 else 0], 0); quad([f(a[i], -1), f(b[i], -1), f(b[i], 1), f(a[i], 1)], cell(edge, 0, 0, .5, .5), WHITE, ekind, (V(*a[i], 0) + V(*b[i], 0) - V(*a[1 if i == 0 else n - 1], 0) - V(*b[1 if i == 0 else n - 1], 0)))
arc = lambda n, r, a0, a1, x=0., y=0.: [(x + cos(mix(a0, a1, i / n)) * r, y + sin(mix(a0, a1, i / n)) * r) for i in range(n + 1)]
def thorn(foot, tip, w, d, tex, kind=METAL, col=(V(1, 1, 1), V(1, 1, 1)), side=None):
    """a long four-sided point"""
    foot, tip = V(foot), V(tip); t = unit(tip - foot); a = unit(np.cross(t, V(side if side is not None else (0, 0, 1)))); b = np.cross(a, t); r = [foot + a * w, foot + b * d, foot - a * w, foot - b * d]
    for k in range(4): e = cell(tex, k * .25, 0, k * .25 + .25, 1); quad([r[k], r[(k + 1) % 4], tip, tip], e, [col[0], col[0], col[1], col[1]], kind, (r[k] + r[(k + 1) % 4]) / 2 - foot)
def ball(tex, r, n, rows, bump=lambda d: 1., at=(0, 0, 0), kind=MATTE, shade=None):
    P = lambda i, k: (lambda d: V(at) + d * r * bump(d))(V(cos(tau * k / n) * cos(-math.pi / 2 + math.pi * i / rows), sin(-math.pi / 2 + math.pi * i / rows), -sin(tau * k / n) * cos(-math.pi / 2 + math.pi * i / rows)))
    for i in range(rows):
        for k in range(n): f = [P(i, k), P(i, k + 1), P(i + 1, k + 1), P(i + 1, k)]; quad(f, cell(tex, k / n, i / rows, (k + 1) / n, (i + 1) / rows), WHITE if shade is None else [WHITE * shade(unit(q - V(at))) for q in f], kind, sum(f) / 4 - V(at))
def medal(tex, x, y, z, r, d, n=8, edge="gold", back=True):
    """a round coin that looks along z"""
    X, Y, w, h = AT[tex]; a = [V(x + cos(tau * (k + .5) / n) * r, y + sin(tau * (k + .5) / n) * r, 0) for k in range(n)]; q = r * cos(math.pi / n)
    uv = lambda p: (X + w / 2 + (p[0] - x) / r * (w / 2 - .6), Y + h / 2 - (p[1] - y) / r * (h / 2 - .6))
    for k in range(n): quad([a[k] + V(0, 0, z - d), a[(k + 1) % n] + V(0, 0, z - d), a[(k + 1) % n] + V(0, 0, z + d), a[k] + V(0, 0, z + d)], cell(edge, 0, .5, .4, .9), WHITE, METAL, a[k] + a[(k + 1) % n] - 2 * V(x, y, 0))
    for s in (1, -1) if back else (1,):
        for k in range(1, n - 1, 2): p = [a[0], a[k], a[k + 1], a[(k + 2) % n]] if k + 2 <= n else [a[0], a[k], a[k + 1], a[0]]; quad([v + V(0, 0, z + d * s) for v in p], [uv(v) for v in p], WHITE, MATTE, V(0, 0, s))
def block(x0, x1, y0, y1, z0, z1, tex, faces="xXyYzZ", top=None, kind=MATTE, tile=0): box(x0, x1, y0, y1, z0, z1, tex, WHITE, faces.replace("Y", "") if top else faces, kind, tile); top and box(x0, x1, y0, y1, z0, z1, top, WHITE, "Y", kind)

# ------------------------------------------------------------------ the obelisk, 6 high, its foot at 0
block(-.62, .62, 0, .28, -.62, .62, "step", "xXzZY", "ebony"); block(-.50, .50, .28, .52, -.50, .50, "step", "xXzZY", "ebony")
def taper(y0, w0, y1, w1, tex, kind=MATTE):
    for k in range(4): a, b = tau * (k - .5) / 4, tau * (k + .5) / 4; q = lambda g, w, y: V(cos(g) * w * 1.41421, y, -sin(g) * w * 1.41421); quad([q(a, w0, y0), q(b, w0, y0), q(b, w1, y1), q(a, w1, y1)], cell(tex if k % 2 == 0 or tex != "obel" else "obel2"), WHITE, kind, V(cos(tau * k / 4), 0, -sin(tau * k / 4)))
taper(.52, .38, 4.9, .27, "obel"); taper(4.86, .32, 5.02, .32, "gold", METAL); taper(5.02, .32, 5.75, .001, "gold", METAL); box(-.32, .32, 4.86, 5.02, -.32, .32, "gold", V(.6, .6, .6), "y"); done("OBELISK")
# ------------------------------------------------------------------ the sun with a bite taken out: a thick disc, short thick flames round what is left of it
R0, BX, BY, BR = 1., .62, .52, .74; D0 = math.hypot(BX, BY); ca = math.acos((R0 ** 2 + D0 ** 2 - BR ** 2) / (2 * D0 * R0)); cb = math.acos((BR ** 2 + D0 ** 2 - R0 ** 2) / (2 * D0 * BR)); dirn = math.atan2(BY, BX)
OUT = arc(16, R0, dirn + ca, dirn + tau - ca); INN = arc(16, BR, dirn + math.pi - cb, dirn - math.pi + cb - tau + tau, BX, BY); INN = arc(16, BR, dirn + math.pi - cb, dirn + math.pi + cb, BX, BY)
slab(OUT, INN, .11, "bite", "fire", planar("bite", -1, -1, 1, 1), MATTE, MATTE, ends=False); part = 1
for k in range(11): a = dirn + ca + .14 + (tau - 2 * ca - .28) * k / 10; l = 1.52 if k % 2 == 0 else 1.30; thorn((cos(a) * .95, sin(a) * .95, 0), (cos(a + .10) * l, sin(a + .10) * l, 0), .15, .09, "fire", MATTE)
done("SUNBITE")
# ------------------------------------------------------------------ the halfway mirror: five leaves of a fan (the straight edge stands upright at x 0), each with its phase; a post on claws
A0 = -math.pi / 2
for i in range(5):
    a, b = A0 + math.pi * i / 5, A0 + math.pi * (i + 1) / 5; U = planar("glass", 0, -1.2, 1.2, 1.2); g = arc(2, 1.18, a, b); slab(g, [(cos(a) * .02, sin(a) * .02), (.0, .0), (cos(b) * .02, sin(b) * .02)], .035, "glass", "silver", U, METAL, back="silver", ends=False)
    f1, f0 = arc(2, 1.40, a, b), arc(2, 1.14, a, b); part = 1; slab(f1, f0, .085, "gold", "gold", planar("gold", -.2, -1.4, 1.4, 1.4), METAL, ends=True); c = (a + b) / 2; medal(f"ph{i}", cos(c) * 1.27, sin(c) * 1.27, 0, .20, .13); part = 0; done(f"LEAF{i}")
loft("goldv", [circle(6, r, y) for r, y in ((.075, -1.95), (.075, 1.50))], turns=1, kind=METAL); loft("gold", [circle(6, r, y) for r, y in ((.02, 1.90), (.13, 1.66), (.02, 1.48))][::-1], kind=METAL); loft("gold", [circle(8, r, y) for r, y in ((.30, -2.06), (.16, -1.86), (.10, -1.60))], turns=2, kind=METAL); part = 1
for k in range(4):
    a = tau * (k + .5) / 4; o = V(cos(a), 0, sin(a)); w = V(-sin(a), 0, cos(a)); p = [V(0, -1.98, 0) + o * .16, V(0, -1.94, 0) + o * .52, V(0, -2.20, 0) + o * .74]; loft("claw", along(p, (.12, .13, .10), 4, 1, (0, 1, 0)), kind=METAL)
    for j in (-1, 0, 1): c = V(0, -2.24, 0) + o * .72 + w * .11 * j; thorn(c + V(0, .06, 0), c + o * .28 + w * .05 * j - V(0, .05, 0), .055, .07, "claw", side=(0, 1, 0))
done("POST")
# ------------------------------------------------------------------ the moon stones: five faces, a gold rim, dark rock under it
for i in range(5): n = 12; top = circle(n, .56, .0, .5); loft("goldv", [circle(n, .58, -.10, .5), top], turns=3, kind=METAL, vs=(.3, .5)); loft("slate", [circle(n, .40, -.40, .5), circle(n, .60, -.10, .5)], turns=2); lid("slate", circle(n, .40, -.40, .5), (0, -1, 0)); lid(f"ph{i}", top, (0, 1, 0)); done(f"STONE{i}")
# ------------------------------------------------------------------ the basin: a crescent of silver (horns to the front) on a carved foot; its rim lies at y 1
def horn(r, w, y, n=10): return [(V(sin(g) * r, y, -cos(g) * r), V(sin(g) * (r - w * cos(g * .56) ** .8), y, -cos(g) * (r - w * cos(g * .56) ** .8))) for g in [mix(-2.45, 2.45, i / n) for i in range(n + 1)]]
LOW, MID, TOP, INR = horn(.62, .34, .52), horn(.92, .56, .74), horn(1.10, .72, 1.0), horn(1.04, .60, 1.0)
for a, b, tx, v in ((LOW, MID, "silver", (0, 1)), (MID, TOP, "carve", (0, 1))):
    for i in range(10):
        for s in (0, 1): p = [a[i][s], a[i + 1][s], b[i + 1][s], b[i][s]]; mid = (a[i][1 - s] + a[i + 1][1 - s]) / 2; quad(p, cell(tx, (i % 5) / 5, 0, (i % 5) / 5 + .2, 1), WHITE, METAL, sum(p) / 4 - mid + V(0, -.2, 0))
for i in range(10): quad([LOW[i][0], LOW[i + 1][0], LOW[i + 1][1], LOW[i][1]], cell("silver"), V(.6, .6, .7), METAL, V(0, -1, 0)); quad([TOP[i][0], TOP[i + 1][0], INR[i + 1][0], INR[i][0]], cell("gold", 0, .5, .4, .9), WHITE, METAL, V(0, 1, 0)); quad([TOP[i][1], TOP[i + 1][1], INR[i + 1][1], INR[i][1]], cell("gold", 0, .5, .4, .9), WHITE, METAL, V(0, 1, 0))
part = 1; loft("silver", [circle(8, r, y, z=-.42) for r, y in ((.50, 0), (.50, .09), (.20, .20), (.13, .36), (.30, .56))], turns=2, kind=METAL); loft("trim", [circle(8, .52, .0, z=-.42), circle(8, .52, .10, z=-.42)], turns=2, kind=METAL); done("BASIN")
# ------------------------------------------------------------------ the moon jellyfish: its bell (drawn as clear water), what hangs in it
BE = [circle(10, r, y) for r, y in ((.40, -.10), (.50, .02), (.46, .20), (.28, .36), (.03, .42))]; loft("bell", BE, turns=1); loft("bell", [circle(10, .40, -.10), circle(10, .16, .08)][::-1], inside=True); done("BELL")
for k in range(4): a = tau * (k + .5) / 4; c = V(cos(a) * .19, .13, sin(a) * .19); q = circle(6, .095, .13, x=c[0], z=c[2]); lid("m2", circle(6, .07, .17, x=c[0], z=c[2]), (0, 1, 0), col=V(1, .8, .95))
part = 1
for k in range(8): a, b = tau * k / 8, tau * (k + 1) / 8; P = lambda g, r, y: V(cos(g) * r, y, sin(g) * r); quad([P(a, .30, -.95), P(b, .30, -.95), P(b, .42, -.06), P(a, .42, -.06)], cell("tent"), WHITE, LEAF)
for k in range(4): a = tau * (k + .25) / 4; o, w = V(cos(a), 0, sin(a)) * .10, V(-sin(a), 0, cos(a)) * .13; quad([o * 1.6 - w + V(0, -.85, 0), o * 1.6 + w + V(0, -.85, 0), o + w + V(0, .06, 0), o - w + V(0, .06, 0)], cell("rib"), WHITE, LEAF)
done("TENTS")
# ------------------------------------------------------------------ the orrery: foot and post; one gear; one bent arm (its hub at 0, its cup at x 1, y .42); a small sun; four moons
loft("goldv", [circle(8, r, y) for r, y in ((.10, .30), (.07, .5), (.055, 1.5))], turns=1, kind=METAL); loft("gold", [circle(8, r, y) for r, y in ((.16, .22), (.22, .32), (.10, .42))], turns=2, kind=METAL); loft("trim", [circle(8, .13, .86), circle(8, .13, .98)], turns=1, kind=METAL)
for k in range(3): a = tau * k / 3 + .5; o = V(cos(a), 0, sin(a)); loft("goldv", along([V(0, .30, 0) + o * .10, V(0, .34, 0) + o * .36, V(0, .05, 0) + o * .58], (.055, .06, .05), 4, 1, (0, 1, 0)), kind=METAL); c = V(0, .05, 0) + o * .60; thorn(c + V(0, .05, 0), c + o * .20 - V(0, .03, 0), .09, .07, "claw", side=(0, 1, 0))
done("ORPOST")
def cog(r, d):
    X, Y, w, h = AT["gear"]
    for s in (1, -1): p = [V(-r, d * s, r), V(r, d * s, r), V(r, d * s, -r), V(-r, d * s, -r)]; quad(p, [(X, Y + h), (X + w, Y + h), (X + w, Y), (X, Y)], WHITE, LEAF | FRONT, V(0, s, 0))
    loft("goldv", [circle(12, r * .86, -d), circle(12, r * .86, d)], turns=3, kind=METAL, vs=(.2, .5)); loft("goldv", [circle(12, r * .60, -d), circle(12, r * .60, d)], turns=3, kind=METAL, vs=(.2, .5), inside=True)
cog(1, .10); done("COG")
loft("goldv", along([V(-.42, .0, 0), V(0, 0, 0), V(.55, .02, 0), (.86, .10, 0), (1, .30, 0)], (.045, .045, .04, .035, .03), 4, 1, (0, 1, 0)), kind=METAL); ball("gold", .10, 6, 3, at=(-.46, 0, 0), kind=METAL); loft("gold", [circle(6, .04, .26, x=1.), circle(6, .13, .36, x=1.)], kind=METAL); done("ARM")
ball("sunball", .26, 8, 5)
for k in range(8): a = tau * k / 8; thorn((cos(a) * .22, 0, sin(a) * .22), (cos(a) * (.50 if k % 2 else .42), 0, sin(a) * (.50 if k % 2 else .42)), .07, .06, "fire", MATTE, side=(0, 1, 0))
thorn((0, .22, 0), (0, .52, 0), .07, .07, "fire", MATTE); done("OSUN")
for i in range(4): ball(f"m{i}", (.24, .19, .27, .21)[i], 10, 6); done(f"MOON{i}")
# ------------------------------------------------------------------ the moon that comes down: seas on it, craters really sunk in, a burning crack down one side; pieces of it
CR = [(unit(V(*c)), r, d) for c, r, d in (((1, .3, .5), .34, .07), ((-.6, .5, .8), .42, .08), ((.2, -.4, 1), .30, .06), ((-.9, -.3, -.2), .36, .07), ((.4, .7, -.8), .40, .07), ((.1, -.7, -.8), .34, .06), ((.0, .95, .3), .26, .05))]
def bump(d):
    k = 1.
    for c, r, h in CR: q = math.acos(max(-1, min(1, float(c @ d)))) / r; k += -h * (1 - q * q) if q < 1 else h * .35 * max(0, 1 - (q - 1) * 3)
    return k
ball("moon", 1, 20, 12, bump, shade=lambda d: min(1, max(.52, .97 + (bump(d) - 1) * 6))); part = 1; pts = [(-1.0, .9), (-.62, .62), (-.35, .74), (0, .48), (.32, .60), (.60, .36), (.95, .50)]
for i_, (e0, a0), (e1, a1), w0, w1 in zip(range(9), pts, pts[1:], (.0, .07, .10, .13, .10, .06), (.07, .10, .13, .10, .06, .0)):
    P = lambda e, a: (lambda d: d * bump(d) * 1.012)(V(cos(a) * cos(e), sin(e), -sin(a) * cos(e))); quad([P(e0, a0 - w0), P(e0, a0 + w0), P(e1, a1 + w1), P(e1, a1 - w1)], [(128.5 + 47 * q, 48.5 + 15 * w) for q, w in ((i_ / 6, 0), (i_ / 6, 1), ((i_ + 1) / 6, 1), ((i_ + 1) / 6, 0))], WHITE, LEAF)
done("BIGMOON")
rr = np.random.RandomState(3)
for i in range(2):
    n = 6; j = rr.uniform(.75, 1.2, (3, n)); C = [[V(cos(tau * (k + .2 * l) / n) * r * j[l][k], y + (j[l][k] - 1) * .3, sin(tau * (k + .2 * l) / n) * r * j[l][k]) for k in range(n)] for l, (r, y) in enumerate(((.38, -.45), (.62, .02), (.46, .40)))]; loft("rock", C, turns=2); lid("m0", C[2], (0, 1, 0), top=(0, .50, 0)); lid("crack", C[0], (0, -1, 0), top=(0, -.6, 0)); done(f"CHUNK{i}")
# ------------------------------------------------------------------ the crown: band, dark crystals, the two crescents; and one of its rays, a spear of gold with its point at 0
n = 16; loft("trim", [circle(n, .96, -.16), circle(n, 1.02, .16)], turns=2, kind=METAL); loft("gold", [circle(n, .88, -.16), circle(n, .94, .16)], inside=True, turns=2, kind=METAL)
for y, s, r1, r0 in ((.16, 1, 1.02, .94), (-.16, -1, .96, .88)):
    A, B = circle(n, r1, y), circle(n, r0, y)
    for k in range(n): j = (k + 1) % n; quad([A[k], A[j], B[j], B[k]], cell("gold", k % 4 / 4, .6, k % 4 / 4 + .25, 1), kind=METAL, out=V(0, s, 0))
part = 1
for k in range(8): a = tau * (k + .5) / 8; c = V(cos(a) * .98, .16, sin(a) * .98); o = V(cos(a), 0, sin(a)); thorn(c, c + V(0, .52, 0) + o * .10, .12, .10, "crystal", GEM, side=o)
for s in (1, -1):
    at0 = len(Q); O_, I_ = arc(8, .42, .75, tau - .75), arc(8, .36, 1.02, tau - 1.02, .13, 0); slab(O_, I_, .05, "gold", "gold", planar("gold", -.4, -.4, .4, .4), METAL, ends=False); moved(at0, lambda p, s=s: V(s * (1.20 - p[2]), .30 + p[0] * -1 * 0 + p[0], p[1]))
done("CROWNLET")
thorn((0, 2.75, 0), (0, 0, 0), .24, .13, "goldv", col=(V(1, .9, .75), V(1, 1, 1))); thorn((0, 2.75, 0), (0, 3.0, 0), .24, .13, "gold"); taper(2.86, .08, 3.05, .10, "gold", METAL); thorn((0, 3.05, 0), (0, 3.45, 0), .12, .12, "crystal", GEM); at0 = len(Q); O_, I_ = arc(6, .40, math.pi + .15, tau - .15, 0, 3.02), arc(6, .34, math.pi + .15, tau - .15, 0, 3.10); slab(O_, I_, .05, "gold", "gold", planar("gold", -.4, 2.6, .4, 3.1), METAL, ends=False); done("RAY")
for i in range(4): p = [V(-.36, 0, 0), V(.36, 0, 0), V(.36, 1, 0), V(-.36, 1, 0)]; quad([x + V(0, 0, .04) for x in p], cell(f"gl{i}"), WHITE, LEAF | FRONT); quad([p[k] - V(0, 0, .04) for k in (1, 0, 3, 2)], [cell(f"gl{i}")[k] for k in (1, 0, 3, 2)], WHITE, LEAF | FRONT); done(f"GLYPH{i}")
# ------------------------------------------------------------------ the throne: three steps of black stone, a seat, lion-claw arms, a high back that is an eclipse with burning rays
for i, (w, z, y) in enumerate(((1.75, 1.75, 0), (1.45, 1.40, .24), (1.18, 1.05, .48))): block(-w, w, y, y + .24, -.95, z, "step", "xXZY", "ebony", tile=.5); box(-w, w, y, y + .24, -.95, z, "ebony", WHITE, "z")
part = 1; block(-.78, .78, .72, 1.22, -.62, .42, "ebony", "xXzZY"); box(-.80, .80, 1.12, 1.24, .40, .47, "trim", WHITE, "xXyYZ", METAL); box(-.62, .62, 1.22, 1.36, -.50, .40, "velvet", V(1.9, .55, .45), "xXYZ", MATTE)
for s in (1, -1):
    x0, x1 = sorted((.70 * s, 1.02 * s)); block(x0, x1, .72, 1.60, -.60, .30, "ebony", "xXzZ"); box(x0 - .04, x1 + .04, 1.60, 1.78, -.62, .48, "gold", WHITE, "xXzZYy", METAL); c = V(.86 * s, 1.68, .50)
    loft("claw", along([V(.86 * s, .74, .46), V(.86 * s, 1.15, .36), V(.86 * s, 1.60, .42)], (.17, .12, .15), 4, 1, (0, 0, 1)), kind=METAL)
    for j in (-1, 0, 1): thorn(c + V(.11 * j, .02, 0), c + V(.15 * j, -.16, .34), .075, .09, "claw", side=(0, 1, 0)); thorn(V(.86 * s + .12 * j, .80, .52), V(.86 * s + .17 * j, .72, .84), .075, .08, "claw", side=(0, 1, 0))
part = 2; slab([(-.82, 1.2), (-.70, 2.7)], [(.82, 1.2), (.70, 2.7)], .10, "velvet", "ebony", planar("velvet", -.8, 1.2, .8, 2.7), MATTE, MATTE); moved(len(Q) - 6, lambda p: p + V(0, 0, -.55))
for s in (1, -1): loft("goldv", [circle(6, r, y, x=.86 * s, z=-.55) for r, y in ((.11, 1.2), (.09, 2.9))], turns=1, kind=METAL); thorn((.86 * s, 2.9, -.55), (.86 * s, 3.35, -.55), .13, .13, "gold")
at0 = len(Q); medal("ecl", 0, 3.35, 0, 1.12, .13, 16, "gold"); moved(at0, lambda p: p + V(0, 0, -.55)); part = 3
for k in range(15): a = tau * k / 16 - math.pi / 2 + tau / 16 * (1 if k else 1); l = 2.15 if k % 2 == 0 else 1.62; thorn((cos(a) * 1.06, 3.35 + sin(a) * 1.06, -.55), (cos(a) * l, 3.35 + sin(a) * l, -.55), .17, .10, "fire", MATTE, col=(V(1.2, 1.2, 1.1), V(1, .85, .7)))
done("THRONE")
# ------------------------------------------------------------------ the diamond ring: a band of white gold that stands upright (its axis is z, the stone on top), claws, the cut stone
def tor(g, r=1.): return [V(cos(g) * (r + dr), sin(g) * (r + dr), dz) for dr, dz in ((.0, .22), (.13, .16), (.13, -.16), (.0, -.22), (-.09, -.10), (-.09, .10))]
N = 22; ringp = [tor(math.pi / 2 + tau * k / N) for k in range(N)]
for k in range(N):
    a, b = ringp[k], ringp[(k + 1) % N]; mid = (sum(a) + sum(b)) / 12
    for i in range(6): j = (i + 1) % 6; f = [a[i], b[i], b[j], a[j]]; quad(f, cell("trim", (k % 4) / 4, 0, (k % 4) / 4 + .25, 1) if i == 1 else cell("white", .15 + .7 * i / 6, .1, .15 + .7 * (i + 1) / 6, .9), V(1, 1, 1) if i != 1 else V(1, .97, .9), METAL, sum(f) / 4 - mid)
part = 1; loft("white", [circle(8, r, y) for r, y in ((.20, 1.05), (.30, 1.22))], turns=1, kind=METAL)
for k in range(6): a = tau * k / 6; o = V(cos(a), 0, sin(a)); loft("white", along([V(0, 1.10, 0) + o * .20, V(0, 1.30, 0) + o * .42, V(0, 1.56, 0) + o * .45, V(0, 1.62, 0) + o * .34], (.05, .05, .045, .03), 4, 1, (0, 1, 0)), kind=METAL)
done("BAND"); G = [circle(8, r, y, .5) for r, y in ((.02, 1.14), (.42, 1.46), (.42, 1.52), (.26, 1.68))]; loft("gem", G, turns=2, kind=GEM); lid("gem", G[-1], (0, 1, 0), GEM); done("DIAMOND")
# ------------------------------------------------------------------ one wing of the ceiling door: hinge along z at x 0, 2.2 wide, 4.6 long, the outer long edge bows out
SE = [(2.0 + .45 * sin(math.pi * i / 6), -2.3 + 4.6 * i / 6) for i in range(7)]; X_, Y_, W_, H_ = AT["door"]; du = lambda x, z: (X_ + .4 + (W_ - .8) * x / 2.45, Y_ + .4 + (H_ - .8) * (z + 2.3) / 4.6)
for (x0, z0), (x1, z1) in zip(SE, SE[1:]):
    for s in (1, -1): quad([V(0, .10 * s, z0), V(x0, .10 * s, z0), V(x1, .10 * s, z1), V(0, .10 * s, z1)], [du(0, z0), du(x0, z0), du(x1, z1), du(0, z1)], WHITE, MATTE, V(0, s, 0))
    quad([V(x0, -.13, z0), V(x1, -.13, z1), V(x1, .13, z1), V(x0, .13, z0)], cell("gold"), WHITE, METAL, V(1, 0, 0))
for z in (-2.3, 2.3): quad([V(0, -.13, z), V(2.0, -.13, z), V(2.0, .13, z), V(0, .13, z)], cell("trim"), WHITE, METAL, V(0, 0, z))
part = 1; loft("goldv", [[V(cos(tau * k / 6) * .14, sin(tau * k / 6) * .14, z) for k in range(6)] for z in (-2.45, 2.45)], turns=1, kind=METAL)
for z in (-1.55, 0, 1.55):
    for s in (1, -1): c = V(1.0, .11 * s, z); q = [c + V(.95, 0, 0), c + V(0, 0, .13), c + V(-.95, 0, 0), c + V(0, 0, -.13)]; t = c + V(0, .07 * s, 0); [quad([q[k], q[(k + 1) % 4], t, t], cell("gold", 0, 0, .4, .5), WHITE, METAL, V(0, s, 0)) for k in range(4)]
done("WINGDOOR")

for a0, a1 in ((0, 1), (1, 2), (2, 3), (3, 4)):
    c = [(-2.62, -2.75), (2.62, -2.75), (2.62, 2.75), (-2.62, 2.75)]; i = [(-2.25, -2.40), (2.25, -2.40), (2.25, 2.40), (-2.25, 2.40)]; p, q, r, s = c[a0], c[a1 % 4], i[a1 % 4], i[a0]; out = V(p[0] + q[0], 0, p[1] + q[1]); L = lambda e, y: V(e[0], y, e[1])
    for y, sg in ((.30, 1), (-.02, -1)): quad([L(p, y), L(q, y), L(r, y), L(s, y)], cell("gold"), WHITE, METAL, V(0, sg, 0))
    quad([L(p, -.02), L(q, -.02), L(q, .30), L(p, .30)], cell("trim"), WHITE, METAL, out); quad([L(s, -.02), L(r, -.02), L(r, .30), L(s, .30)], cell("trim"), WHITE, METAL, -out)
done("HATCH")
# ------------------------------------------------------------------ a dove: body with head, beak and tail along z; one wing (the other is its mirror image)
def sect(z, y, rx, ry): return [V(cos(tau * (k + .5) / 6) * rx, y + sin(tau * (k + .5) / 6) * ry, z) for k in range(6)]
loft("feather", [sect(*r) for r in ((-.34, .03, .05, .035), (-.16, .01, .13, .11), (.08, .0, .17, .16), (.26, .08, .11, .12), (.36, .17, .09, .10), (.46, .18, .075, .08), (.51, .17, .02, .02))], turns=1); thorn((0, .17, .49), (0, .13, .62), .03, .03, "fire", MATTE); [quad([V(s * .073 + 0, .19, .43), V(s * .074, .19, .47), V(s * .070, .225, .47), V(s * .070, .225, .43)], cell("ebony"), WHITE, MATTE | FINE, V(s, 0, 0)) for s in (1, -1)]
part = 1; sheet("wing", lambda u, v: V((u - .5) * .55 * (1.1 - v), .03 + .04 * v, -.80 + .52 * v), (0, .5, 1), (0, 1), LEAF, un=lambda u: u); done("DOVE")
def wing(flip): sheet("wing", lambda u, v: V(flip * (.08 + u * 1.05), .06 * sin(u * 3), .24 - .10 * u * u - (1 - v) * (.62 - .10 * u)), (0, .4, .75, 1), (0, 1), LEAF, un=lambda u: u)
wing(1); done("WING_L"); wing(-1); done("WING_R")
def puffc(c, r): ball("cloudm", r, 6, 4, at=c, bump=lambda d: .92 + .16 * abs(d[0]) - .25 * max(0, -d[1]))
[puffc(*x) for x in (((0, 0, 0), .60), ((.62, -.08, .10), .44), ((-.60, -.10, -.06), .46), ((.18, -.06, .42), .40))]; done("CLOUDS")
# ------------------------------------------------------------------ the two skies: halves of a dome, thick, painted on both sides; the edge of the break is gold. x runs away from the seam
def shell(tex, name):
    E, A = 6, 8; r0, r1 = 1., .90
    def P(i, k, r): e, a = math.pi / 2 * i / E, -math.pi / 2 + math.pi * k / A; return V(cos(a) * cos(e) * r, sin(e) * r * 1.04, sin(a) * cos(e) * r)
    def uv(i, k): e = i / E; w = cos(math.pi / 2 * min(e, .93)) ** .55; X, Y, W, H_ = AT[tex]; return X + .5 + (W - 1) * (.5 + (k / A - .5) * w), Y + .5 + (H_ - 1) * (1 - e * .98)
    for i in range(E):
        for k in range(A): c = [(i, k), (i, k + 1), (i + 1, k + 1), (i + 1, k)]; m_ = sum(P(*q, 1) for q in c); quad([P(*q, r0) for q in c], [uv(*q) for q in c], WHITE, MATTE, m_); quad([P(*q, r1) for q in c], [uv(*q) for q in c], V(.92, .92, .95), MATTE, -m_)
        for k in (0, A): quad([P(i, k, r1), P(i, k, r0), P(i + 1, k, r0), P(i + 1, k, r1)], cell("gold", 0, .4, .5, 1), WHITE, METAL, V(-1, 0, 0))
    for k in range(A): quad([P(0, k, r1), P(0, k + 1, r1), P(0, k + 1, r0), P(0, k, r0)], cell("gold", 0, 0, .5, .5), WHITE, METAL, V(0, -1, 0))
shell("day", 0); part = 1; ball("sunball", .17, 8, 5, at=(.62, .98, 0)); [thorn((.62 + cos(a) * .15, .98 + sin(a) * .15, 0), (.62 + cos(a) * .34, .98 + sin(a) * .34, 0), .05, .05, "fire", MATTE) for a in (tau * k / 10 for k in range(10))]; done("SKYDAY")
shell("night", 0); part = 1; at0 = len(Q); O_, I_ = arc(10, .27, .75, tau - .75), arc(10, .23, 1.05, tau - 1.05, .085, 0); slab(O_, I_, .06, "smoon", "smoon", planar("smoon", -.3, -.3, .3, .3), MATTE, MATTE, ends=False); moved(at0, lambda p: V(.62 + p[0] * -1, 1.02 + p[1], p[2])); [Q.__setitem__(i, (Q[i][0][::-1], Q[i][1][::-1], Q[i][2][::-1], Q[i][3], Q[i][4])) for i in range(at0, len(Q))]; done("SKYNIGHT")

# ------------------------------------------------------------------ into Blender: one object each with its unwrapping, the shade of joints and corners baked, the scene saved
bpy.ops.wm.read_factory_settings(use_empty=True)
mat = bpy.data.materials.new("eclipseb kit"); mat.use_nodes = True; nt = mat.node_tree; bs = nt.nodes["Principled BSDF"]; at = nt.nodes.new("ShaderNodeVertexColor"); at.layer_name = "Col"; mx = nt.nodes.new("ShaderNodeMix"); mx.data_type = "RGBA"; mx.blend_type = "MULTIPLY"; mx.inputs[0].default_value = 1
im = nt.nodes.new("ShaderNodeTexImage"); im.image = bpy.data.images.load(os.path.abspath(sys.argv[2])); im.interpolation = "Closest"; im.image.pack(); nt.links.new(im.outputs["Color"], mx.inputs[7]); nt.links.new(im.outputs["Alpha"], bs.inputs["Alpha"]); nt.links.new(at.outputs["Color"], mx.inputs[6]); nt.links.new(mx.outputs[2], bs.inputs["Base Color"])
golden = [unit(V(cos(i * 2.39996) * math.sqrt(1 - ((i + .5) / 40) ** 2), sin(i * 2.39996) * math.sqrt(1 - ((i + .5) / 40) ** 2), (i + .5) / 40)) for i in range(40)]
FAR = {"THRONE": .5, "OBELISK": .35, "BIGMOON": .2, "SKYDAY": .1, "SKYNIGHT": .1}; X = 0.
for name, faces in MODELS.items():
    body = [f for f in faces if f[4] & 7 != LEAF]; tree = BVHTree.FromPolygons([Vector(p) for f in body for p in f[0]], [[4 * i + k for k in range(4)] for i in range(len(body))]) if body else None; far = FAR.get(name, .12); out = []
    for p, uv, c, prt, kind in faces:
        n = unit(np.cross(p[2] - p[0], p[3] - p[1])); mid = sum(p) / 4; shade = []
        for x, col in zip(p, c):
            if tree is None or kind & 7 == LEAF or name in ("BELL", "SUNBITE"): shade.append(col); continue
            t = unit(np.cross(n, V(.31, .87, .39))); b = np.cross(n, t); at_ = x + (mid - x) * .15 + n * .012; hit = 0
            for g in golden: h = tree.ray_cast(Vector(at_), Vector(t * g[0] + b * g[1] + n * g[2]), far); hit += (1 - h[3] / far) if h[0] is not None else 0
            shade.append(col * mix(1, .50, min(1, 1.6 * hit / len(golden))))
        out.append((p, uv, shade, prt, kind))
    MODELS[name] = out; me = bpy.data.meshes.new(name); me.from_pydata([(x[0], -x[2], x[1]) for f in out for x in f[0]], [], [[4 * i + k for k in range(4)] for i in range(len(out))]); uvl = me.uv_layers.new(name="UVMap"); cl = me.color_attributes.new("Col", "FLOAT_COLOR", "CORNER")
    for i, f in enumerate(out):
        for k in range(4): uvl.data[4 * i + k].uv = (f[1][k][0] / 256, 1 - f[1][k][1] / 256); cl.data[4 * i + k].color = (*f[2][k], 1)
    lo, hi = min(x[0] for f in out for x in f[0]), max(x[0] for f in out for x in f[0]); me.materials.append(mat); ob = bpy.data.objects.new(name, me); bpy.context.collection.objects.link(ob); ob.location.x = X - lo; X += hi - lo + .5; print(name, len(out), flush=True)
bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, "eclipseb_kit.blend"))
def text(faces):
    a = b"".join(struct.pack(">12h8h", *(int(round(v * 2000)) for x in f[0] for v in x), *(int(round(v * 16)) for x in f[1] for v in x)) + bytes(int(round(255 * min(1, max(0, v)))) for x in f[2] for v in x) + bytes((f[3], f[4])) for f in faces); return base64.b64encode(gzip.compress(a, 9, mtime=0)).decode()
L = ["package com.newuniverse.nusmp.vfx.client.follower.magic;", "", "/** The solid things of the Eclipse Queen's magic, second half, modelled in Blender: docs/owner/art/follower_rework/eclipse_queen/kit/eclipseb_kit.py writes this file. Drawn by {@link Props#thing}. */", "final class EclipseBModels {", "    private EclipseBModels() {}", ""]
for name, faces in MODELS.items(): s = text(faces); L.append(f"    static final Props.Model {name} = Props.read({len(faces)}, {max(f[3] for f in faces) + 1},\n            " + "\n            + ".join(f'"{s[i:i + 230]}"' for i in range(0, len(s), 230)) + ");")
for n_, c in (("LEAF", 5), ("STONE", 5), ("MOON", 4), ("CHUNK", 2), ("GLYPH", 4)): L.append(f"    static final Props.Model[] {n_}S = {{{', '.join(n_ + str(i) for i in range(c))}}};")
open(sys.argv[1], "w", encoding="utf8").write("\n".join(L) + "\n}\n")
