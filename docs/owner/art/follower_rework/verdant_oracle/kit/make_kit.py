"""Models the solid things of the Verdant Oracle's ten attacks in Blender, unwraps them on magic_kit_oracle.png, bakes the soft shade of joints and corners into the colours, saves oracle_kit.blend beside this file and writes OracleModels.java and OracleModels2.java.
  <python with bpy> make_kit.py <folder of the two java files> <magic_kit_oracle.png>
Blocks, y up. Things that bend (stalks, twigs, willow strands, the bean) stand along +y and OracleMoves lays them along a line."""
import base64, gzip, math, os, struct, sys
import bpy, numpy as np
from mathutils import Vector
from mathutils.bvhtree import BVHTree
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE); sys.dont_write_bytecode = True; from paint_kit import AT
V = lambda *a: np.array(a[0] if len(a) == 1 else a, float); unit = lambda v: v / max(1e-9, np.linalg.norm(v)); mix = lambda a, b, k: a + (b - a) * k; sin, cos, pi, tau = math.sin, math.cos, math.pi, 2 * math.pi; rnd = lambda n, s=0: (math.sin(n * 12.9898 + s * 78.233) * 43758.547) % 1
MATTE, METAL, GEM, GLOW, LEAF, FRONT = 0, 1, 2, 3, 4, 20; W = V(1, 1, 1); UP = V(0, 1, 0); Q = []; MODELS = {}
def uv(n, u, v): x, y, w, h = AT[n]; return x + .6 + (w - 1.2) * min(1, max(0, u)), y + .6 + (h - 1.2) * min(1, max(0, v))
def quad(p, t, c, kind, out=None):
    p = [V(x) for x in p]; c = [V(x) for x in c]; t = list(t)
    if out is not None and np.cross(p[2] - p[0], p[3] - p[1]) @ out < 0: p, t, c = ([x[j] for j in (1, 0, 3, 2)] for x in (p, t, c))
    Q.append((p, t, c, 0, kind))
tri = lambda x: 1 - abs(x % 2 - 1)
def loft(g, cell, out, kind=MATTE, col=None, us=None, vs=None):
    """faces over a grid of points; out(middle) = where outside is; us(k), vs(i) = the place in the picture"""
    R, N = len(g) - 1, len(g[0]) - 1; col = col or (lambda i, k: W); us = us or (lambda k: k / N); vs = vs or (lambda i: 1 - i / R)
    for i in range(R):
        for k in range(N):
            at = ((i, k), (i, k + 1), (i + 1, k + 1), (i + 1, k)); p = [V(g[a][b]) for a, b in at]
            if np.linalg.norm(np.cross(p[2] - p[0], p[3] - p[1])) > 1e-7: quad(p, [uv(cell, us(b), vs(a)) for a, b in at], [col(a, b) for a, b in at], kind, out(sum(p) / 4) if out else None)
def curve(p, n):
    p = [V(x) for x in p]; p = [2 * p[0] - p[1], *p, 2 * p[-1] - p[-2]]; S = len(p) - 3; o = []
    for i in range(n + 1): x = i / n * S; j = min(S - 1, int(x)); f = x - j; a, b, c, d = p[j:j + 4]; o.append(.5 * (2 * b + (c - a) * f + (2 * a - 5 * b + 4 * c - d) * f * f + (3 * b - a - 3 * c + d) * f ** 3))
    return o
def tube(cell, pts, rad, n, kind=MATTE, col=None, us=None, vs=None, flat=1., end=True, turn=0.):
    pts = [V(p) for p in pts]; R = len(pts) - 1; T = [unit(pts[min(i + 1, R)] - pts[max(i - 1, 0)]) for i in range(R + 1)]; a = unit(np.cross(T[0], V(.13, .1, 1))); g = []
    for i, p in enumerate(pts): a = unit(a - T[i] * (a @ T[i])); b = np.cross(T[i], a); r = rad(i / R); g.append([p + (a * cos(tau * (k + turn) / n) + b * sin(tau * (k + turn) / n) * flat) * r for k in range(n + 1)])
    seg = [(pts[i], pts[i + 1]) for i in range(R)]; near = lambda m: m - min((a_ + (b_ - a_) * q for a_, b_ in seg for q in (.1, .5, .9)), key=lambda c: np.linalg.norm(m - c)); loft(g, cell, near, kind, col, us, vs)
    if end and rad(1) > .012: cap(cell, g[-1][:-1], T[-1], col(R, 0) if col else W, kind)
def cap(cell, ring, up, c=W, kind=MATTE):
    n = len(ring); mid = sum(ring) / n; r = max(np.linalg.norm(p - mid) for p in ring); a = unit(np.cross(up, V(.3, .2, .93))); b = np.cross(up, a); T = lambda p: uv(cell, .5 + .5 * ((p - mid) @ a) / r, .5 + .5 * ((p - mid) @ b) / r)
    for f in ([(mid, ring[k], ring[(k + 1) % n], ring[(k + 2) % n]) for k in range(0, n, 2)] if n % 2 == 0 else [(mid, ring[k], ring[(k + 1) % n], ring[(k + 1) % n]) for k in range(n)]): quad(f, [T(p) for p in f], [c] * 4, kind, up)
def lathe(cell, n, rows, kind=MATTE, col=None, us=None, vs=None, at=(0, 0, 0), s=(1, 1), turn=0., inside=False):
    """a body turned round y through (radius, height) rows"""
    d = V(at); g = [[d + V(cos(tau * (k + turn) / n) * r * s[0], y, sin(tau * (k + turn) / n) * r * s[1]) for k in range(n + 1)] for r, y in rows]; f = -1 if inside else 1
    def out(m):
        i = min(range(len(rows) - 1), key=lambda i: abs((rows[i][1] + rows[i + 1][1]) / 2 - (m[1] - d[1])) + abs((rows[i][0] + rows[i + 1][0]) / 2 - np.hypot((m[0] - d[0]) / s[0], (m[2] - d[2]) / s[1]))); dr, dy = rows[i + 1][0] - rows[i][0], rows[i + 1][1] - rows[i][1]; h = unit(V(m[0] - d[0], 0, m[2] - d[2])); return f * (h * dy + V(0, -dr, 0))
    loft(g, cell, out, kind, col, us, vs)
def ball(cell, at, r, s=(1, 1, 1), n=6, rows=4, kind=MATTE, col=None, us=None, lump=0., salt=0):
    at = V(at); g = [[at + V(cos(tau * k / n) * sin(pi * i / rows) * s[0], -cos(pi * i / rows) * s[1], sin(tau * k / n) * sin(pi * i / rows) * s[2]) * r * (1 + lump * (rnd(k % n + 9 * i, salt) - .5) * (0 < i < rows)) for k in range(n + 1)] for i in range(rows + 1)]
    loft(g, cell, lambda m: m - at, kind, col or (lambda i, k: W * mix(.72, 1.0, i / rows)), us or (lambda k: tri(2 * k / n)))
def sheet(cell, foot, way, side, length, wide, rows=3, shape=None, bow=.1, fold=.12, half=True, col=None, kind=LEAF, up=None, cross=1, thick=0.):
    """a leaf: way = where the tip points, side = across it; half = the picture shows one half, foot below; fold = its middle lies lower"""
    foot, way, side = V(foot), unit(V(way)), unit(V(side)); up = np.cross(side, way) if up is None else V(up); shape = shape or (lambda f: 1.); g = []; N = 2 * cross
    for i in range(rows + 1):
        f = i / rows; w = wide * shape(f); g.append([foot + way * length * f - up * (bow * length * f * f) + side * w * u + up * (abs(u) * fold * w) for u in (k / cross - 1 for k in range(N + 1))])
    U = (lambda k: abs(k / cross - 1)) if half else (lambda k: k / N); c = (lambda i, k: col(i / rows, abs(k / cross - 1))) if col else None
    if not thick: loft(g, cell, lambda m: up, kind, c, U)
    else: h = [[p - up * thick * (1 - abs(k / cross - 1) ** 2) * (1 if 0 < i < rows else .3) for k, p in enumerate(r)] for i, r in enumerate(g)]; loft(g, cell, lambda m: up, MATTE, c, U); loft(h, cell, lambda m: -up, MATTE, lambda i, k: V(.80, .86, .70) * (c(i, k) if c else 1), U)
def flower(at, out, r, n=6, cup=.25, spin=0., tone=W):
    """a big white flower with a gold heart"""
    at, out = V(at), unit(V(out)); a = unit(np.cross(out, V(.2, .9, .37))); b = np.cross(out, a)
    for k in range(n):
        g = tau * k / n + spin; d = a * cos(g) + b * sin(g); s = np.cross(out, d); q = [at + d * r * .12 + s * r * .16, at + d * r * .12 - s * r * .16, at + d * r * .98 - s * r * .40 + out * r * cup, at + d * r * .98 + s * r * .40 + out * r * cup]
        quad(q, [uv("petal", *x) for x in ((0, 1), (1, 1), (1, 0), (0, 0))], [tone * .86] * 2 + [tone] * 2, LEAF, out)
    ring = [at + (a * cos(tau * k / 4) + b * sin(tau * k / 4)) * r * .24 + out * r * .02 for k in range(4)]; tip = at + out * r * .22
    for k in range(4): f = [ring[k], ring[(k + 1) % 4], tip, tip]; quad(f, [uv("heart", *x) for x in ((0, 1), (1, 1), (.5, 0), (.5, 0))], [W] * 4, MATTE, sum(f) / 4 - at + out * .01)
def done(name): MODELS[name] = list(Q); Q.clear()

# ------------------------------------------------------------------ what several attacks share: the seed, sap, stalks, small leaves
ball("sap", (0, .16, 0), .16, (.82, 1.12, .82), 7, 5, METAL, us=lambda k: .2 + .5 * tri(k * 2 / 7)); [sheet("leaf", (0, .03, 0), (sin(a), .75, cos(a)), (cos(a), 0, -sin(a)), .26, .07, 2, lambda f: (.5, 1, .1)[round(f * 2)], -.35, col=lambda f, u: V(1, .85, .5)) for a in (.3, 2.4, 4.5)]; done("SEED")
lathe("sap", 6, ((.01, -.62), (.33, -.48), (.43, -.18), (.30, .18), (.10, .58), (.01, .96)), METAL, lambda i, k: W * mix(.92, 1, i / 5), us=lambda k: .1 + .75 * tri(k / 3)); done("DROP")
tube("stalk", [(0, i / 12 * 4, 0) for i in range(13)], lambda f: (1 + .10 * sin(f * 21)) * (1 if f < .72 else max(.05, 1 - ((f - .72) / .28) ** 1.7)), 6, MATTE, lambda i, k: W * mix(.72, 1.0, i / 12), us=lambda k: tri(k / 3) * .9, vs=lambda i: tri(i / 3), end=False); done("STALK")
sheet("leaf", (0, 0, 0), (0, 1, 0), (1, 0, 0), 1, .26, 2, None, .10, .22); done("LEAF")
# ------------------------------------------------------------------ Two Leaves Open: one of the two, foot at 0, along +z, its shining top up; round, domed, thick in the middle
def dome(under):
    g = []
    for i in range(7):
        f = i / 6; w = 1.0 * (sin(min(1, (f + .05) / .52) * pi / 2) ** .62 if f < .48 else math.sqrt(max(0, 1 - ((f - .48) / .525) ** 2)) ** .82) * .98 + (.04 if i in (0, 6) else 0); g.append([V(u * w, .34 * sin(f * 2.5) * (1 - .55 * u * u * w * w) - .10 * f * f - (.055 * (1 - abs(u) ** 3) if under else 0) - .06 * (1 - abs(u)) ** 4, f * 2.05) for u in (-1, -.55, 0, .55, 1)])
    loft(g, "seedleaf", lambda m: V(0, -1 if under else 1, 0), MATTE, lambda i, k: V(.80, .92, .62) * .92 if under else V(1, 1, 1) * mix(.9, 1, i / 6), us=lambda k: abs(k - 2) / 2 * (1 if k % 2 == 0 else 1.1))
dome(False); dome(True); done("SEEDLEAF")
# ------------------------------------------------------------------ An Apple Each: the old bough (its thick end high up behind, hidden in leaves), a side twig that bends, the apple, the blossom
B = curve([(0, 1.9, -5.4), (.35, 2.3, -4.0), (-.25, 1.5, -2.5), (.25, .85, -1.0), (-.1, .35, .3), (.15, .5, 1.5)], 11); tube("bark", B, lambda f: mix(.36, .09, f ** .8) * (1 + .22 * (rnd(round(f * 11), 3) - .3)), 6, MATTE, us=lambda k: tri(k / 3), vs=lambda i: tri(i / 2.5))
for i, d, l in ((3, (1, .55, .2), 1.5), (5, (-1, .7, .3), 1.4), (7, (.9, .5, .5), 1.1)): p = B[i]; d = unit(V(d)); tube("bark", [p, p + d * l * .5 + V(0, .10, 0), p + d * l], lambda f: mix(.13, .04, f), 4, MATTE, us=lambda k: tri(k / 2), vs=lambda i: tri(i / 1.5), end=False)
for k, (x, y, z, r) in enumerate(((.3, 2.5, -5.0, 1.45), (-1.0, 2.45, -3.7, 1.0), (1.35, 2.4, -3.3, .95), (-1.25, 1.95, -1.7, .85), (1.15, 1.45, -.6, .75))): ball("bloom" if k % 2 else "foliage", (x, y, z), r, (1.15, .72, 1.05), 7, 4, LEAF + 16, us=lambda k: tri(k * 2 / 7) * .95, lump=.30, salt=k)
for k in range(7): p = B[4 + k] + V(.16 * (-1) ** k, .10, 0); a = k * 2.3; sheet("leaf", p, (cos(a), .3, sin(a)), (-sin(a), 0, cos(a)), .62, .20, 2, None, .25, .2)
done("BOUGH")
g = [(0.05 * sin(i * 1.9), i / 8 * 4, .05 * cos(i * 2.3)) for i in range(9)]; tube("bark", g, lambda f: mix(1.0, .42, f) * .085, 4, MATTE, us=lambda k: tri(k / 2), vs=lambda i: tri(i / 2), end=False)
for k in range(9): a = k * 2.4; y = .5 + k * .40; sheet("leaf", (0, y, 0), (cos(a), .75, sin(a)), (-sin(a), 0, cos(a)), .62, .19, 1, None, .1, .25, col=lambda f, u: W * mix(.8, 1, f))
for k in range(4): a = k * 2.4 + 1.1; y = .9 + k * .82; c = V(cos(a) * .22, y, sin(a) * .22); s, t = V(-sin(a), 0, cos(a)), V(0, 1, 0); quad([c - s * .19 - t * .19, c + s * .19 - t * .19, c + s * .19 + t * .19, c - s * .19 + t * .19], [uv("blossom", *x) for x in ((0, 1), (1, 1), (1, 0), (0, 0))], [W] * 4, LEAF)
done("TWIG")
rows = ((.05, .085), (.20, .02), (.40, .12), (.50, .36), (.47, .60), (.33, .76), (.14, .78), (.03, .68)); lathe("apple", 8, rows, METAL, lambda i, k: W * (.66, .72, .86, .96, 1, 1, .8, .45)[i], us=lambda k: tri(k / 4) if False else k / 8, vs=lambda i: 1 - i / 7); tube("bark", [(0, .70, 0), (.02, .86, 0), (.07, 1.02, .02)], lambda f: .032, 4, MATTE, end=False); sheet("leaf", (.04, .92, 0), (1, .35, .3), (-.3, 0, 1), .46, .15, 2, None, .3, .2); done("APPLE")
for s, r in ((1, 0), (.72, .6)):
    for k in range(5): a = tau * k / 5 + r; d, t = V(cos(a), .0, sin(a)), V(-sin(a), 0, cos(a)); quad([d * .03 * s - t * .05 * s, d * .03 * s + t * .05 * s, d * .30 * s + t * .13 * s + V(0, -.10 if s == 1 else -.22, 0), d * .30 * s - t * .13 * s + V(0, -.10 if s == 1 else -.22, 0)], [uv("petal", *x) for x in ((.2, .85), (.8, .85), (1, 0), (0, 0))], [V(1, .80, .82)] * 2 + [V(1, .95, .94)] * 2, LEAF)
ball("heart", (0, -.03, 0), .06, n=4, rows=2); done("BLOSSOM")
# ------------------------------------------------------------------ Maple Keys: the nut hangs at 0, the wing goes up from it and to one side; two sheets with a strong rib
ball("nut", (0, 0, 0), .34, (1, 1.05, .62), 7, 5, MATTE, lambda i, k: W * mix(.75, 1, i / 5)); tube("nut", [(0, -.30, 0), (0, -.44, 0), (.02, -.56, 0)], lambda f: (.13, .06, .004)[round(f * 2)], 5, MATTE, lambda i, k: W * .8, end=False)
for z in (1, -1):
    g = [[V(-.12 - .16 * sin(f * 2.4) + u * (.55 + .72 * sin(min(1, f / .74) * 1.571) ** 1.4) * 1.0, .16 + f * 2.75, z * (.055 * (1 - u) ** 2 + .012) + .10 * sin(f * 3.0) * u) for u in (0, .14, .55, 1.04)] for f in (0, .15, .32, .5, .68, .84, 1.0)]
    loft(g, "wing", lambda m: V(0, 0, z), 16 + LEAF, lambda i, k: V(1, 1, 1) if k else V(.86, .74, .5), us=lambda k: (0, .14, .55, 1.0)[k], vs=lambda i: 1 - (0, .15, .32, .5, .68, .84, 1.0)[i])
tube("bark", [(-.10, .1, 0), (-.26, 1.2, 0), (-.27, 2.2, 0), (-.16, 2.86, 0)], lambda f: mix(.075, .012, f), 4, MATTE, lambda i, k: V(1, .95, .7), end=False); done("KEY")
tube("bark", [(0, 0, 0), (.03, .35, 0), (0, .75, .02)], lambda f: .035, 4, MATTE, lambda i, k: V(1, .6, .5), end=False)
for s in (1, -1): f, d = V(0, .72, 0), unit(V(s, .55, .1)); t = V(-.1 * s, .1, 1); quad([f - t * .42, f + t * .42, f + d * .95 + t * .42, f + d * .95 - t * .42], [uv("redleaf", *x) for x in ((0, 1), (1, 1), (1, 0), (0, 0))], [W] * 4, LEAF)
done("MAPLET")
# ------------------------------------------------------------------ Fairy Ring After Rain: a stem of height 1 with its swollen foot and its skirt, an open cap, a high cap, a button; caps sit with their rim at 0
tube("stem", [(0, 0, 0), (.02, .16, 0), (0, .42, .01), (-.015, .74, 0), (0, 1.0, 0)], lambda f: (.205, .185, .125, .110, .125)[round(f * 4)], 6, MATTE, lambda i, k: W * (.72, .9, 1, .96, .78)[i], us=lambda k: tri(k / 3), end=False); lathe("skirt", 6, ((.225, .60), (.215, .68), (.115, .76)), LEAF, lambda i, k: W * (.92, 1, .9)[i], us=lambda k: tri(k / 2)); done("STEM")
def cap_(name, rows, gill):
    lathe("cap", 10, rows, METAL if False else MATTE, lambda i, k: W * mix(.86, 1.0, min(1, i / 3)), us=lambda k: k / 10 * 1.0, vs=lambda i: 1 - i / (len(rows) - 1)); lathe("gill", 10, ((rows[0][0], rows[0][1]), (.16, gill)), MATTE, lambda i, k: W * (.92, .55)[i], us=lambda k: tri(k / 2), inside=True); done(name)
cap_("CAP_FLAT", ((1.0, 0), (1.03, .10), (.90, .30), (.62, .46), (.30, .55), (.02, .58)), .10); cap_("CAP_HIGH", ((.92, 0), (1.0, .16), (.96, .46), (.74, .80), (.40, 1.00), (.02, 1.06)), .16); cap_("BUTTON", ((.42, .02), (.74, .20), (.86, .55), (.72, .92), (.40, 1.12), (.02, 1.18)), .0)
lathe("moss", 7, ((1.0, -.05), (.94, .30), (.62, .62), (.02, .74)), MATTE, lambda i, k: W * (.62, .85, 1, 1)[i], us=lambda k: tri(k / 2)); done("MOSSLUMP")
# ------------------------------------------------------------------ Beanstalk in a Hurry: two stalks twisted round each other, ten long; bean, leaf, pod, tendril
for s in (0, pi):
    P = [V(cos(s + i / 26 * tau * 3.4) * .62, i / 26 * 10, sin(s + i / 26 * tau * 3.4) * .62) * V(*( [mix(1, .12, max(0, i / 26 - .82) / .18)] * 1), 1, mix(1, .12, max(0, i / 26 - .82) / .18)) for i in range(27)]
    tube("stalk", P, lambda f: .60 * (1 + .10 * sin(f * 60)) * (1 if f < .84 else max(.06, 1 - ((f - .84) / .16) ** 1.5)), 6, MATTE, lambda i, k: V(1, 1, 1) if s else V(.80, .92, .74), us=lambda k: tri(k / 3), vs=lambda i: tri(i / 2.6), end=False)
done("BEANSTALK")
ball("bean", (0, 0, 0), .17, (1.35, .85, .80), 7, 4, METAL); done("BEAN")
g = []; heart = (.10, .80, 1.0, .80, .42, .02)
for i in range(6): f = i / 5; w = .62 * heart[i]; g.append([V(u * w, .16 * abs(u) * w + .10 * sin(f * 3) - .34 * f * f, f * 1.5 - (.18 * abs(u) if i == 1 else 0)) for u in (-1, 0, 1)])
loft(g, "seedleaf", lambda m: UP, LEAF, lambda i, k: V(.86, 1, .82) if k != 1 else W, us=lambda k: abs(k - 1)); tube("stalk", [(0, .0, -.42), (0, .06, -.2), (0, .0, .06)], lambda f: .05, 4, MATTE, end=False); done("BEANLEAF")
P = [V(.10 * sin(i * .55), -i / 7 * 1.55, 0) for i in range(8)]; tube("pod", P, lambda f: (.03, .10, .155, .125, .16, .125, .13, .01)[round(f * 7)], 6, MATTE, us=lambda k: tri(k / 3), vs=lambda i: tri(i / 2), end=False, flat=.7); done("POD")
P = [V(cos(i * .95) * mix(.05, .30, i / 13) , .12 * i * .55, sin(i * .95) * mix(.05, .30, i / 13)) for i in range(14)]; tube("stalk", P, lambda f: mix(.060, .014, f), 3, MATTE, lambda i, k: V(.9, 1, .7), end=False); done("TENDRIL")
# ------------------------------------------------------------------ One Leaf Carries: an oak leaf like a boat, tip in front (+z), stem up behind; and a small one
def oakboat(under):
    g = []
    for i in range(11):
        f = i / 10; r = .16 + .55 * abs(f - .45) ** 2 * 2.2 + (.55 * max(0, f - .8) ** 1.4 * 6); g.append([V(u * 1.15, r * .55 + .42 * abs(u) ** 1.6 + .05 * sin(i * 2.1) * abs(u) - (.05 * (1 - abs(u)) if under else 0), (f - .5) * 4.6) for u in (-1, -.5, 0, .5, 1)])
    loft(g, "oak", lambda m: V(0, -1 if under else 1, 0), LEAF + 16, lambda i, k: V(.80, .72, .62) if under else W * (1 if k in (1, 2, 3) else .95), us=lambda k: abs(k - 2) / 2)
oakboat(False); oakboat(True); tube("bark", [(0, .30, -2.0), (0, .42, -2.45), (.03, .95, -2.85), (.02, 1.55, -2.95), (0, 1.72, -2.90)], lambda f: (.055, .07, .065, .07, .10)[round(f * 4)], 5, MATTE, lambda i, k: V(1, .82, .55)); done("OAKBOAT")
sheet("oak", (0, 0, -.5), (0, 0, 1), (1, 0, 0), 1, .27, 2, None, .15, .25); done("OAKLEAF")
# ------------------------------------------------------------------ Under the Willow: the leaning trunk with roots and limbs; a hanging strand of twigs, six long, folded a little so that it is never a line
T = curve([(0, -.2, 0), (.10, 1.0, -.12), (.42, 2.5, -.30), (.35, 4.0, -.15), (-.05, 5.4, .30)], 9); tube("greybark", T, lambda f: (.74, .56, .48, .44, .42, .40, .38, .38, .42, .30)[round(f * 9)], 8, MATTE, lambda i, k: W * mix(.8, 1, i / 9), us=lambda k: tri(k / 4), vs=lambda i: tri(i / 3), end=False)
for k in range(6): a = tau * k / 6 + .4; d = V(cos(a), 0, sin(a)); l = 1.3 + .5 * rnd(k, 2); tube("greybark", [V(0, .55, 0) + d * .35, V(0, .22, 0) + d * l * .7, V(0, -.12, 0) + d * l * 1.25], lambda f: (.30, .18, .03)[round(f * 2)], 5, MATTE, lambda i, k: W * .88, us=lambda k: tri(k / 2.5), end=False)
for k in range(7): a = tau * k / 7 + .2; d = V(cos(a), 0, sin(a)); p = T[8 if k % 2 else 9]; tube("greybark", curve([p, p + d * .9 + V(0, .75, 0), p + d * 2.1 + V(0, 1.05, 0)], 3), lambda f: mix(.24, .05, f), 5, MATTE, us=lambda k: tri(k / 2.5), end=False)
done("WILLOW")
g = [[V(u * .52, i / 9 * 6, .16 * abs(u) - .08) for u in (-1, 0, 1)] for i in range(10)]; loft(g, "willow", None, LEAF, None, us=lambda k: k / 2, vs=lambda i: tri(i / 3)); done("STRAND")
# ------------------------------------------------------------------ Garden Without Winter: the arbour, a flowering tree, the gate with its lantern, the bird bath, two hedges (a tenth of a ring each), a tuft of grass
for k in range(6):
    a = tau * (k + .5) / 6; R0 = 2.35; P = curve([V(cos(a + .10) * R0, -.1, sin(a + .10) * R0), V(cos(a - .06) * R0 * 1.02, 1.3, sin(a - .06) * R0 * 1.02), V(cos(a + .06) * R0, 2.6, sin(a + .06) * R0), V(cos(a) * R0 * .80, 3.8, sin(a) * R0 * .80), V(cos(a - .1) * R0 * .35, 4.6, sin(a - .1) * R0 * .35), V(0, 4.85, 0)], 8)
    tube("bark", P, lambda f: mix(.18, .075, f) * (1.3 if f == 0 else 1), 4, MATTE, lambda i, k: V(1, .92, .80), us=lambda k: tri(k / 2), vs=lambda i: tri(i / 2), end=False)
    for j, (h, r) in enumerate(((3, .52), (5, .60))): p = P[h]; o = unit(V(p[0], .55 if h > 4 else .1, p[2])); flower(p + o * .16 + V(-sin(a), 0, cos(a)) * .12 * (-1) ** k, o + V(0, .1, 0), r * (.9 + .25 * rnd(k, j)), 6, .22, k)
    for h in (2, 4, 6): p = P[h]; s = (-1) ** (h + k); d = V(-sin(a) * s, .45, cos(a) * s) + V(cos(a), 0, sin(a)) * .5; sheet("leaf", p, d, np.cross(d, V(cos(a), .2, sin(a))), .62, .22, 1, None, .1, .25)
g = [(cos(tau * i / 12) * 2.16, 3.18 + .12 * sin(i * 2.2), sin(tau * i / 12) * 2.16) for i in range(13)]; tube("bark", g, lambda f: .075, 3, MATTE, lambda i, k: V(1, .92, .8), end=False); flower((0, 4.90, 0), (0, 1, 0), .62, 7, .35); done("ARBOUR")
T = curve([(0, -.1, 0), (.22, 1.4, .1), (-.05, 2.7, -.05), (.15, 4.0, .05)], 5); tube("bark", T, lambda f: mix(.24, .10, f), 5, MATTE, lambda i, k: V(.95, .86, .80), us=lambda k: tri(k / 2.5), vs=lambda i: tri(i / 2), end=False)
for k, (x, y, z, r) in enumerate(((.1, 5.4, 0, 1.35), (1.1, 4.35, .55, 1.05), (-1.05, 4.6, .3, 1.05), (.1, 4.05, -1.05, .95))): ball("bloom", (x, y, z), r, (1.05, .85, 1.05), 6, 4, MATTE, lambda i, k: V(1, .97, .97) * mix(.70, 1.0, i / 4), us=lambda k: k / 6, lump=.26, salt=k + 5); k and tube("bark", [T[3], V(x * .7, y - .4, z * .7)], lambda f: .06, 3, MATTE, end=False)
done("BLOOMTREE")
def post(x, h, r=.13, cell="wood"): lathe(cell, 4, ((r, 0), (r, h), (r * 1.5, h + .06), (.01, h + .30)), MATTE, at=(x, 0, 0), turn=.5, us=lambda k: tri(k / 1.), vs=lambda i: 1 - min(1, i / 1.5))
post(-1.05, 2.1); post(1.05, 2.1); P = [V(cos(pi * i / 8) * 1.05, 2.3 + sin(pi * i / 8) * .95, 0) for i in range(9)]; tube("wood", P, lambda f: .08, 3, MATTE, vs=lambda i: tri(i), end=False)
for s in (1, -1):                                    # the two wings stand open to the inside
    d = unit(V(-s * .35, 0, -1))
    for j in range(4): p = V(s * 1.02, .18, -.06) + d * (.14 + .27 * j); h = 1.05 + .22 * sin(j / 3 * pi); t = np.cross(UP, d) * .035; [quad([p - d * .10 + t * z, p + d * .10 + t * z, p + d * .10 + t * z + UP * h, p - d * .10 + t * z + UP * h], [uv("wood", *x) for x in ((0, 1), (.42, 1), (.42, 0), (0, 0))], [W] * 4, MATTE, t * z) for z in (1, -1)]
    for y in (.42, 1.02): p, q = V(s * 1.02, y, -.06), V(s * 1.02, y, -.06) + d * 1.08; tube("wood", [p, q], lambda f: .05, 4, MATTE, end=True, turn=.5)
tube("iron", [(0, 3.2, 0), (0, 2.96, 0)], lambda f: .03, 3, MATTE, end=False); lathe("iron", 4, ((.05, 2.98), (.20, 2.86), (.21, 2.82)), MATTE); lathe("glass", 4, ((.13, 2.42), (.17, 2.62), (.17, 2.82)), GEM, us=lambda k: tri(k)); lathe("iron", 4, ((.06, 2.32), (.16, 2.36), (.15, 2.43)), MATTE)
for k in range(7): p = P[k + 1]; sheet("leaf", p, (p[0] * .6 + .3 * (-1) ** k, .5, .4 * (-1) ** k), (0, .3, 1), .42, .16, 1); k in (1, 5) and flower(p + V(0, .05, .10), (0, .3, 1), .34, 4, .2, .78); k == 3 and flower(p + V(0, .05, -.10), (0, .3, -1), .34, 4, .2, .78)
done("GATE")
lathe("stone", 8, ((.54, 0), (.26, .20), (.17, .56), (.52, 1.04), (.88, 1.30), (.74, 1.34)), MATTE, lambda i, k: W * (.75, .85, .9, .8, 1, 1)[i], us=lambda k: tri(k / 2), vs=lambda i: tri(i / 2.5)); cap("water", [V(cos(tau * k / 8) * .76, 1.29, sin(tau * k / 8) * .76) for k in range(8)], UP)
ball("bean" if 0 else "feather", (.62, 1.56, .3), .17, (1.0, .95, 1.35), 5, 3, MATTE, lambda i, k: V(1, 1, .8)); ball("feather", (.62, 1.74, .46), .11, n=5, rows=3, col=lambda i, k: V(1, .95, .7)); tube("horn", [(.62, 1.73, .55), (.62, 1.71, .66)], lambda f: (.03, .004)[round(f)], 3, end=False); sheet("feather", (.62, 1.58, .12), (0, .35, -1), (1, 0, 0), .30, .07, 1, half=False); done("BIRDBATH")
def arc(cell, R0, prof, n, span, col, us, vs, wob, ends=True):
    g = []
    for i, (r, y) in enumerate(prof): g.append([V(sin(span * (k / n - .5)) * (R0 + r), y * (1 + wob * (rnd(k * 5 + i % 3, 7) - .5) * (0 < k < n) if y > .3 else 1), cos(span * (k / n - .5)) * (R0 + r)) for k in range(n + 1)])
    mid = V(0, -.6 if R0 > 9 else .45, 0); loft(g, cell, lambda m: m - unit(V(m[0], 0, m[2])) * R0 - mid, MATTE, col, us, vs)
    if ends:
        for k in (0, n): r = [g[i][k] for i in range(len(prof))]; s = unit(V(-cos(span * (k / n - .5)), 0, sin(span * (k / n - .5)))) * (1 if k == 0 else -1); m = len(r); [quad([r[i], r[i + 1], r[m - 2 - i], r[m - 1 - i]], [uv(cell, .1, .9), uv(cell, .1, .3), uv(cell, .8, .3), uv(cell, .8, .9)], [W * .85] * 4, MATTE, s) for i in range((m - 1) // 2)]
arc("hedge", 8.0, ((-.52, 0), (-.56, .75), (-.30, 1.10), (.30, 1.10), (.56, .75), (.52, 0)), 3, tau / 10 * .94, lambda i, k: W * (.70, .95, 1, 1, .95, .70)[i], lambda k: tri(k / 2), lambda i: (1, .4, .1, .5, .3, 1)[i], .22)
flower((.9, .78, 8.45), (.1, .5, 1), .34, 5, .2)
done("HEDGE")
arc("winter", 12.2, ((-2.8, .02), (-1.1, .14), (-.72, .80), (.0, 1.34), (.72, .80), (1.1, .14), (2.8, .02)), 3, tau / 10, lambda i, k: (V(.92, .97, 1), W, V(.94, .97, 1), W, V(.94, .97, 1), W, V(.92, .97, 1))[i], lambda k: tri(k), lambda i: (.02, .98, .52, .02, .52, .98, .02)[i], .62, False); done("WINTERHEDGE")
for a in (0, 1.05, 2.1): d = V(cos(a), 0, sin(a)); quad([-d * .5, d * .5, d * .56 + UP * .72, -d * .56 + UP * .72], [uv("tuft", *x) for x in ((0, 1), (1, 1), (1, 0), (0, 0))], [W * .85] * 2 + [W] * 2, LEAF)
done("TUFT")
# ------------------------------------------------------------------ Something Hungry Grows Here: one lobe. The hinge lies along x at 0, the lobe goes up; inside is +z. A cushion with a swollen rim and eleven long teeth
def lobe(f, u, inside):                                # f along the hinge -1..1, u from the hinge to the rim
    h = 4.5 * (1 - .52 * abs(f) ** 2.4); x = 3.9 * f * (1 - .10 * (1 - u) ** 2) * (.55 + .45 * min(1, u * 2.2 + .25)); belly = 1.15 * sin(min(1, u * 1.02) * pi) ** .8 * (1 - .75 * f * f); return V(x, h * u, -belly - (.0 if inside else .30 * sin(pi * min(1, u + .06)) ** .5 * (1 - f ** 4) + .02) + .30 * u * u)
U = (0, .16, .38, .62, .84, 1.0); F = [-1, -.78, -.5, -.18, .18, .5, .78, 1]
for ins in (True, False): loft([[lobe(f, u, ins) for f in F] for u in U], "inside" if ins else "outside", lambda m: V(0, 0, 1 if ins else -1), GEM if ins else MATTE, (lambda i, k: W * (.55, .70, .86, .96, 1, 1)[i]) if ins else (lambda i, k: W * mix(.7, 1, i / 5)), us=lambda k: tri(k / 3.5) if ins else tri(k / 2), vs=lambda i: 1 - U[i])
def rim(f): return lobe(f, 1.0, True) + V(0, -.02, -.02)
for k in range(12):
    f = -1.02 + 2.04 * (k + .27) / 12; f = max(-.97, min(.97, f)); p = rim(f); q = rim(min(1, f + .05)) - rim(max(-1, f - .05)); s = unit(q); n = unit(np.cross(s, V(0, 0, 1))); n = n if n[1] > 0 or abs(f) > .9 and n[0] * f > 0 else -n; n = unit(n + V(0, .55, 0)); l = 1.25 - .38 * abs(f) ** 2
    tube("tooth", [p - n * .10, p + n * l * .5 + V(0, 0, .16), p + n * l + V(0, 0, .52)], lambda g_: (.165, .105, .006)[round(g_ * 2)], 4, MATTE, us=lambda k: tri(k / 2), end=False)
done("LOBE")
P = [V(0, 0, i / 5 * 3.4) for i in range(6)]; g = [[V(u * (.32, .55, .95, 1.25, 1.0, .25)[i], .30 * abs(u) + (.1, .55, .80, .75, .45, .05)[i], P[i][2]) for u in (-1, 0, 1)] for i in range(6)]; loft(g, "seedleaf", lambda m: UP, LEAF, lambda i, k: W * mix(.65, 1, i / 5), us=lambda k: abs(k - 1)); done("TRAPLEAF")
# ------------------------------------------------------------------ The Owl Already Knows: stump, body, head, eye, lid, wing (left +x), foot. The owl's feet stand at 0, the head turns on (0, 0, 0) of its own
lathe("moss", 10, ((2.35, -.1), (1.95, .35), (1.75, 1.1), (1.85, 1.55), (1.45, 1.72)), MATTE, lambda i, k: W * (.7, .8, .9, 1, 1)[i], us=lambda k: tri(k / 2.5), vs=lambda i: tri(i / 2)); cap("bark", [V(cos(tau * k / 10) * 1.47, 1.70, sin(tau * k / 10) * 1.47) for k in range(10)], UP)
for k in range(5): a = tau * k / 5 + .5; d = V(cos(a), 0, sin(a)); tube("bark", [d * 1.5 + V(0, .8, 0), d * 2.4 + V(0, .30, 0), d * 3.3 + V(0, -.15, 0)], lambda f: (.55, .36, .05)[round(f * 2)], 5, MATTE, us=lambda k: tri(k / 2.5), end=False)
for k in range(5): a = 1.0 + k * 1.2; ball("moss", (cos(a) * 1.75, 1.45, sin(a) * 1.75), .45, (1.2, .6, 1.2), 5, 3, salt=k, lump=.2)
done("STUMP")
B = ((.55, -.05, .10), (1.35, .55, .06), (1.78, 1.6, 0), (1.72, 2.8, -.05), (1.42, 3.9, -.05), (1.12, 4.7, .0), (.75, 5.1, .02)); n = 10
loft([[V(cos(tau * k / n) * r, y, sin(tau * k / n) * r * .92 + z) for k in range(n + 1)] for r, y, z in B], "moss", lambda m: m * V(1, 0, 1) + V(0, m[1] * .1 - .25, 0), MATTE, lambda i, k: mix(V(.95, .92, .72), V(1, 1, 1), abs(k - n / 4) > 2) * mix(.75, 1, i / 6) if k <= n else W, us=lambda k: tri(k / 2.5), vs=lambda i: tri(i / 2))
def at_body(a, y):
    for (r0, y0, z0), (r1, y1, z1) in zip(B, B[1:]):
        if y <= y1: f = (y - y0) / (y1 - y0); r = mix(r0, r1, f); return V(cos(a) * r, y, sin(a) * r * .92 + mix(z0, z1, f))
    return V(cos(a) * .75, y, sin(a) * .7)
for j, y in enumerate((4.85, 4.15, 3.4, 2.6, 1.8, 1.05)):          # leaf feathers over one another, pale on the breast, only in front and behind (the wings lie at the sides)
    N = 12
    for k in range(N):
        a = tau * (k + .5 * (j % 2)) / N; side = abs(cos(a)) > .90 and y < 4.6
        if side: continue
        p = at_body(a, y); d = V(cos(a), 0, sin(a)); front = sin(a) > .35; L, w = 1.12, .43; f = p + d * .03 + V(0, .10, 0); t = at_body(a, max(.0, y - L)) + d * .20; s = V(-sin(a), 0, cos(a)); quad([f - s * w * .8, f + s * w * .8, t + s * w, t - s * w], [uv("down" if sin(a) > .45 and y < 4.5 else "feather", *x) for x in ((0, 1), (1, 1), (1, 0), (0, 0))], [(V(1, .97, .72) if front else V(.80, .92, .78)) * .70] * 2 + [(V(1, 1, .86) if front else V(.88, 1, .82))] * 2, LEAF, d)
for k in range(5): a = (k - 2) * .20; quad([V(sin(a) * .5 - .28, .9, -1.35), V(sin(a) * .5 + .28, .9, -1.35), V(sin(a) * 1.5 + .34, -1.15, -2.0), V(sin(a) * 1.5 - .34, -1.15, -2.0)], [uv("plume", *x) for x in ((0, 1), (1, 1), (1, 0), (0, 0))], [W * .7] * 2 + [W * .95] * 2, LEAF, V(0, 0, -1))
done("OWLBODY")
lathe("moss", 10, ((.70, -.55), (1.30, -.10), (1.62, .60), (1.55, 1.30), (1.12, 1.90), (.50, 2.16), (.02, 2.20)), MATTE, lambda i, k: W * mix(.7, 1, i / 6), us=lambda k: tri(k / 2.5), vs=lambda i: tri(i / 2), s=(1.10, .92))
fz = lambda x, y: 1.50 * math.sqrt(max(.0, 1 - (x / 1.85) ** 2 - ((y - .75) / 1.75) ** 2)) + .06
def disc(u, v): s = -1 if u < 0 else 1; a = abs(u); top = 1.62 - .26 * (1 - a) ** 3 - .9 * max(0, a - .72) ** 1.5 * 4; low = -.42 + 1.15 * a ** 1.9; x = s * a * 1.42 * (.72 + .28 * sin(v * pi)); y = mix(low, top, v); return V(x, y, fz(x, y) + .10 * a * (1 - a) * 4 * .5 - .12 * (abs(a - .5) < .15) * (.25 < v < .75))
g = [[disc(u, v) for u in (-1, -.75, -.5, -.25, 0, .25, .5, .75, 1)] for v in (0, .22, .45, .68, .88, 1)]; loft(g, "face", lambda m: V(0, 0, 1), MATTE, None, us=lambda k: k / 8, vs=lambda i: 1 - (0, .22, .45, .68, .88, 1)[i])
for k in range(16):                                    # the rim of the heart: small dark leaves
    q = k / 16 * 4; u, v = ((q * 2 - 1, 1) if q < 1 else (1, 2 - q) if q < 2 else (1 - (q - 2) * 2, 0) if q < 3 else (-1, q - 3)); p = disc(u, v); o = unit(p - V(0, .7, p[2])) ; s = V(o[1], -o[0], 0); f = p - V(0, 0, .02) - o * .10; t = f + o * .42 + V(0, 0, -.12); quad([f - s * .24, f + s * .24, t + s * .20, t - s * .20], [uv("feather", *x) for x in ((0, 1), (1, 1), (1, .1), (0, .1))], [W * .7] * 2 + [W * .9] * 2, LEAF, V(0, 0, 1))
g = [[V(x, y, z) for x, z in ((-w, 0), (0, d), (w, 0))] for y, w, d in ((.74, .10, .10), (.48, .17, .34), (.22, .11, .42), (-.02, .01, .28))]; g = [[p + V(0, 0, fz(0, .4) - .02) for p in r] for r in g]; loft(g, "horn", lambda m: V(m[0], 0, 1), METAL, lambda i, k: W * (1, 1, .85, .6)[i])
for s in (1, -1):                                      # ear tufts: twigs with moss and two leaves each
    b = V(s * .92, 1.62, .25); d = unit(V(s * .62, 1, -.15)); tube("bark", [b, b + d * .55, b + d * 1.0 + V(s * .16, .02, 0)], lambda f: (.13, .085, .02)[round(f * 2)], 4, MATTE, end=False); tube("bark", [b + d * .42, b + d * .72 + V(-s * .24, .12, 0)], lambda f: (.055, .012)[round(f)], 3, MATTE, end=False)
    for j in range(4): sheet("leaf", b + d * (.10 + .24 * j), d * .8 + V((-1) ** j * .7, .1, .15), (0, .2, 1), .62, .20, 1, None, .05, .2, col=lambda f, u: W * mix(.75, 1, f))
    sheet("feather", b + V(0, -.12, .05), d, np.cross(d, V(0, 0, 1)), 1.05, .30, 1, half=False, bow=0., col=lambda f, u: W * mix(.7, 1, f))
done("OWLHEAD")
E_ = lambda r, z, n: [V(cos(tau * k / n) * r, sin(tau * k / n) * r, z) for k in range(n)]
r0, r1, r2 = E_(.40, .0, 8), E_(.36, .09, 8), E_(.18, .14, 8); lathe  # an eye: a low gold dome that looks along +z, its picture laid flat over it
T = lambda p: uv("eye", .5 + p[0] / .84, .5 - p[1] / .84)
for a, b in ((r0, r1), (r1, r2)):
    for k in range(8): f = [a[k], a[(k + 1) % 8], b[(k + 1) % 8], b[k]]; quad(f, [T(p) for p in f], [W] * 4, GEM, sum(f) / 4 + V(0, 0, .02))
for k in range(0, 8, 2): f = [V(0, 0, .15), r2[k], r2[(k + 1) % 8], r2[(k + 2) % 8]]; quad(f, [T(p) for p in f], [W] * 4, GEM, V(0, 0, 1))
done("OWLEYE")
g = [[V(cos(pi * k / 6) * .44 * cos(h), -.02 + sin(h) * .0 + (.44 * sin(pi * k / 6)) * mix(1, -.92, i / 3), .10 + .13 * sin(pi * k / 6) * sin(pi * (i + .7) / 4.4)) for k in range(7)] for i, h in enumerate((0, 0, 0, 0))]; loft(g, "moss", lambda m: V(0, 0, 1), LEAF, lambda i, k: V(1, .95, .72) * (.75, .95, 1, .62)[i], us=lambda k: tri(k / 3)); done("OWLLID")
arm = [V(0, .1, 0), V(1.3, .22, .10), V(2.7, .10, .05), V(3.9, -.30, -.05)]
g = [[V(x, y0 + dy, z0 + .10 * (1 - abs(q - 1))) for q, dy in enumerate((.42, -.10, -.75))] for x, y0, z0 in ((0, .15, 0), (1.2, .28, .06), (2.5, .16, .05), (3.7, -.22, 0))]; loft(g, "moss", lambda m: V(0, 0, 1), LEAF, lambda i, k: W * mix(.8, 1, i / 3), us=lambda k: k / 2, vs=lambda i: tri(i / 1.5))
for k in range(10): f = k / 9; b = curve(arm, 18)[int(f * 18)] + V(0, -.05, -.02 - .015 * (k % 2)); a = mix(-1.62, -.12, f ** 1.5); d = V(cos(a), sin(a), -.03); L = mix(1.75, 2.5, sin(f * 2.2)); s = V(-d[1], d[0], 0) * .37; quad([b - s * .7, b + s * .7, b + d * L + s, b + d * L - s], [uv("plume", *x) for x in ((0, 1), (1, 1), (1, 0), (0, 0))], [W * .72] * 2 + [W * .98] * 2, LEAF, V(0, 0, 1))
for j, (L, z, w) in enumerate(((1.15, .06, .34), (.72, .11, .30))):
    for k in range(9): f = (k + .5 * j) / 9; b = curve(arm, 18)[int(f * 18)] + V(0, .20 * j + .02, z); a = mix(-1.62, -.35, f ** 1.6); d = V(cos(a), sin(a), 0); s = V(-d[1], d[0], 0) * w; [quad([b * V(1, 1, m) - s * .8, b * V(1, 1, m) + s * .8, (b + d * L) * V(1, 1, m) + s, (b + d * L) * V(1, 1, m) - s], [uv("feather", *x) for x in ((0, 1), (1, 1), (1, 0), (0, 0))], [V(.9, 1, .8) * .72] * 2 + [V(.95, 1, .85)] * 2, LEAF, V(0, 0, m)) for m in ((1, -1) if j == 0 else (1,))]
done("OWLWING")
for s in (1, -1):
    for a in (-.5, 0, .5): d = V(sin(a), 0, cos(a)); b = V(s * .62, .0, .72); tube("horn", [b + V(0, .20, -.1), b + d * .42 + V(0, .15, 0), b + d * .72 + V(0, .04, 0), b + d * .80 + V(0, -.16, 0)], lambda f: (.14, .12, .08, .01)[round(f * 3)], 4, MATTE, lambda i, k: W * (1, 1, .8, .4)[i], end=False)
    ball("feather", (s * .62, .34, .55), .42, (1, .95, 1.1), 6, 3)
done("OWLFEET")

# ------------------------------------------------------------------ into Blender: one object each with its unwrapping, the shade of joints and corners baked, the scene saved
bpy.ops.wm.read_factory_settings(use_empty=True)
mat = bpy.data.materials.new("oracle kit"); mat.use_nodes = True; nt = mat.node_tree; bs = nt.nodes["Principled BSDF"]; vc = nt.nodes.new("ShaderNodeVertexColor"); vc.layer_name = "Col"; mx = nt.nodes.new("ShaderNodeMix"); mx.data_type = "RGBA"; mx.blend_type = "MULTIPLY"; mx.inputs[0].default_value = 1
im = nt.nodes.new("ShaderNodeTexImage"); im.image = bpy.data.images.load(os.path.abspath(sys.argv[2])); im.interpolation = "Closest"; im.image.pack(); nt.links.new(im.outputs["Color"], mx.inputs[6]); nt.links.new(vc.outputs["Color"], mx.inputs[7]); nt.links.new(mx.outputs[2], bs.inputs["Base Color"]); nt.links.new(im.outputs["Alpha"], bs.inputs["Alpha"])
rays = [V(cos(i * 2.39996) * math.sqrt(1 - ((i + .5) / 32) ** 2), sin(i * 2.39996) * math.sqrt(1 - ((i + .5) / 32) ** 2), (i + .5) / 32) for i in range(32)]
for m_, (name, faces) in enumerate(MODELS.items()):
    body = [f for f in faces if f[4] & 7 != LEAF]; tree = BVHTree.FromPolygons([Vector(p) for f in body for p in f[0]], [[4 * i + k for k in range(4)] for i in range(len(body))]) if body else None; out = []; big = max(np.linalg.norm(p) for f in faces for p in f[0]); far = min(1.2, big * .22)
    for p, t_, c, prt, kind in faces:
        n = unit(np.cross(p[2] - p[0], p[3] - p[1])); mid = sum(p) / 4; shade = []
        for x, col in zip(p, c):
            if tree is None or kind & 7 == GLOW or kind & 7 == GEM: shade.append(col); continue
            t = unit(np.cross(n, V(.31, .87, .39))); b = np.cross(n, t); at_ = x + (mid - x) * .15 + n * .01 * big ** .5; hit = 0
            for r in rays: h = tree.ray_cast(Vector(at_), Vector(t * r[0] + b * r[1] + n * r[2]), far); hit += (1 - h[3] / far) if h[0] is not None else 0
            shade.append(col * mix(1, .52 if kind & 7 != LEAF else .72, min(1, 1.5 * hit / len(rays))))
        lo = min(range(4), key=lambda k: p[k][1] + p[(k + 1) % 4][1]); o = [(lo + k) % 4 for k in range(4)]; out.append(([p[k] for k in o], [t_[k] for k in o], [shade[k] for k in o], prt, kind))      # the lower edge first (0, 1), then the upper one (3, 2): Props cuts a model at a height that way
    MODELS[name] = out; me = bpy.data.meshes.new(name); me.from_pydata([(x[0], -x[2], x[1]) for f in out for x in f[0]], [], [[4 * i + k for k in range(4)] for i in range(len(out))]); uvl = me.uv_layers.new(name="UVMap"); cl = me.color_attributes.new("Col", "FLOAT_COLOR", "CORNER")
    for i, f in enumerate(out):
        for k in range(4): uvl.data[4 * i + k].uv = (f[1][k][0] / 256, 1 - f[1][k][1] / 256); cl.data[4 * i + k].color = (*f[2][k], 1)
    me.materials.append(mat); ob = bpy.data.objects.new(name, me); bpy.context.collection.objects.link(ob); ob.location.x = 9 * (m_ % 7); ob.location.y = 9 * (m_ // 7); print(name, len(out), end=" ", flush=True)
bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, "oracle_kit.blend"))
def text(faces):
    a = b"".join(struct.pack(">12h8h", *(int(round(v * 2000)) for x in f[0] for v in x), *(int(round(v * 16)) for x in f[1] for v in x)) + bytes(int(round(255 * min(1, max(0, v)))) for x in f[2] for v in x) + bytes((f[3], f[4])) for f in faces); return base64.b64encode(gzip.compress(a, 9, mtime=0)).decode()
names = list(MODELS); cut_ = names.index("ARBOUR")
for file, part in (("OracleModels", names[:cut_]), ("OracleModels2", names[cut_:])):
    L = ["package com.newuniverse.nusmp.vfx.client.follower.magic;", "", "/** The solid things of the Verdant Oracle's ten attacks, modelled in Blender: docs/owner/art/follower_rework/verdant_oracle/kit/make_kit.py writes this file. Drawn by OracleMoves. */", f"final class {file} {{", f"    private {file}() {{}}", ""]; size = 0
    for name in part: s = text(MODELS[name]); size += len(s); L.append(f"    static final Props.Model {name} = Props.read({len(MODELS[name])}, 1,\n            " + "\n            + ".join(f'"{s[i:i + 230]}"' for i in range(0, len(s), 230)) + ");"); assert len(s) < 65000, name
    open(os.path.join(sys.argv[1], file + ".java"), "w", encoding="utf8").write("\n".join(L) + "\n}\n"); print("\n", file, size)
