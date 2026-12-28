"""Models the solid things of the Phoenix Vestal's ten attacks in Blender, unwraps them on magic_kit_vestal.png, bakes the soft shade of joints into the corners' colours, saves vestal_kit.blend beside this file and writes VestalModels.java.
  <python with bpy> make_kit.py <VestalModels.java to write> <magic_kit_vestal.png>
Blocks, y up. The phoenix looks along +z and comes in pieces that VestalMoves joins: torso, neck, head, leg, wing (inner and outer half, left and right), tail plume. Strips (plume, paper, silk, streamer) stand along +y and are bent along a line by VestalMoves."""
import base64, gzip, math, os, struct, sys
import bpy, numpy as np
from mathutils import Vector
from mathutils.bvhtree import BVHTree
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE); sys.dont_write_bytecode = True; from paint_kit import AT
V = lambda *a: np.array(a[0] if len(a) == 1 else a, float); unit = lambda v: v / max(1e-9, np.linalg.norm(v)); mix = lambda a, b, k: a + (b - a) * k; tau, pi = 2 * math.pi, math.pi; sin, cos = math.sin, math.cos
MATTE, METAL, GEM, GLOW, LEAF = range(5); WHITE = V(1, 1, 1); Q = []; MODELS = {}; part = 0; UP = V(0, 1, 0)
def uv(n, u, v): x, y, w, h = AT[n]; return x + .6 + (w - 1.2) * min(1, max(0, u)), y + .6 + (h - 1.2) * min(1, max(0, v))
def quad(p, t, col=WHITE, kind=MATTE):
    c = [V(col)] * 4 if np.ndim(col[0]) == 0 else [V(x) for x in col]; Q.append(([V(x) for x in p], t, c, part, kind))
def out_(p, t, c, o):
    if np.cross(p[2] - p[0], p[3] - p[1]) @ o < 0: return [[x[j] for j in (1, 0, 3, 2)] for x in (p, t, c)]
    return p, t, c
def loft(g, cell, out, kind=MATTE, col=None, us=None, vs=None):
    """faces over a grid of points; out = a point inside, or a function that says where outside is; us(k), vs(i) = the place in the picture"""
    R, N = len(g) - 1, len(g[0]) - 1; col = col or (lambda i, k: WHITE); us = us or (lambda k: k / N); vs = vs or (lambda i: 1 - i / R)
    for i in range(R):
        for k in range(N):
            p = [V(g[i][k]), V(g[i][k + 1]), V(g[i + 1][k + 1]), V(g[i + 1][k])]; n = np.cross(p[2] - p[0], p[3] - p[1])
            if np.linalg.norm(n) < 1e-7: continue
            at = ((i, k), (i, k + 1), (i + 1, k + 1), (i + 1, k)); t = [uv(cell, us(b), vs(a)) for a, b in at]; c = [V(col(a, b)) for a, b in at]; m = sum(p) / 4; quad(*out_(p, t, c, out(m) if callable(out) else m - out), kind)
def done(name):
    global part
    MODELS[name] = list(Q); Q.clear(); part = 0
def moved(at, f, flip=False):
    for i in range(at, len(Q)):
        p, t, c, pr, k = Q[i]; p = [V(f(x)) for x in p]; o = (1, 0, 3, 2) if flip else (0, 1, 2, 3); Q[i] = ([p[j] for j in o], [t[j] for j in o], [c[j] for j in o], pr, k)
def rot(axis, deg):
    a = math.radians(deg); c, s = cos(a), sin(a); return {"x": np.array([[1, 0, 0], [0, c, -s], [0, s, c]]), "y": np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]]), "z": np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])}[axis]
def tri(x): x = x % 2; return x if x <= 1 else 2 - x
def curve(*p, n=6):
    p = [V(x) for x in p]; p = [2 * p[0] - p[1], *p, 2 * p[-1] - p[-2]]; o = []; S = len(p) - 3
    for i in range(n + 1): x = i / n * S; j = min(S - 1, int(x)); f = x - j; a, b, c, d = p[j:j + 4]; o.append(.5 * (2 * b + (c - a) * f + (2 * a - 5 * b + 4 * c - d) * f * f + (3 * b - a - 3 * c + d) * f ** 3))
    return o
def tube(cell, pts, rad, n, kind=MATTE, col=None, us=None, vs=None, squash=(1, 1), ends=True, first=V(.13, .1, 1)):
    """a body along the points; rad(0..1) = its radius"""
    pts = [V(p) for p in pts]; R = len(pts) - 1; T = [unit(pts[min(i + 1, R)] - pts[max(i - 1, 0)]) for i in range(R + 1)]; a = unit(np.cross(T[0], first)); g = []
    for i, p in enumerate(pts): a = unit(a - T[i] * (a @ T[i])); b = np.cross(T[i], a); r = rad(i / R); g.append([p + (a * cos(tau * k / n) * squash[0] + b * sin(tau * k / n) * squash[1]) * r for k in range(n + 1)])
    axis = lambda m: m - min((pts[i] + (pts[i + 1] - pts[i]) * q for i in range(R) for q in (0, .5, 1)), key=lambda c: np.linalg.norm(m - c))
    loft(g, cell, axis, kind, col, us, vs)
    if ends:
        for ring, o, r in ((g[0], -T[0], rad(0)), (g[-1], T[-1], rad(1))):
            if r > .012: cap(cell, ring[:-1], o, col(0, 0) if col else WHITE, kind)
def cap(cell, ring, up, col=WHITE, kind=MATTE):
    n = len(ring); mid = sum(ring) / n; r = max(np.linalg.norm(p - mid) for p in ring); a = unit(np.cross(up, V(.3, .2, .93))); b = np.cross(up, a); T = lambda p: uv(cell, .5 + .5 * ((p - mid) @ a) / r, .5 + .5 * ((p - mid) @ b) / r)
    if n % 2: fan = [(mid, ring[k], ring[(k + 1) % n], ring[(k + 1) % n]) for k in range(n)]
    else: fan = [(mid, ring[k], ring[(k + 1) % n], ring[(k + 2) % n]) for k in range(0, n, 2)]
    for p in fan: quad(*out_(list(p), [T(x) for x in p], [V(col)] * 4, up), kind)
def turned(cell, n, rows, kind=MATTE, col=None, us=None, vs=None, at=(0, 0, 0), turn=0., inside=False):
    """a body turned round y through (radius, height) rows"""
    d = V(at); mid = .5 * (rows[0][1] + rows[-1][1]); f = -1 if inside else 1
    loft([[d + V(cos(tau * (k + turn) / n) * r, y, -sin(tau * (k + turn) / n) * r) for k in range(n + 1)] for r, y in rows], cell, lambda m: f * ((m - d) * V(1, 0, 1) + V(0, .6 * (m[1] - d[1] - mid), 0)), kind, col, us, vs)
def ball(cell, at, r, s=(1, 1, 1), n=6, kind=MATTE, col=WHITE, rows=4):
    at = V(at); loft([[at + V(cos(tau * k / n) * sin(pi * i / rows) * s[0], -cos(pi * i / rows) * s[1], sin(tau * k / n) * sin(pi * i / rows) * s[2]) * r for k in range(n + 1)] for i in range(rows + 1)], cell, at, kind, lambda i, k: V(col) * mix(.8, 1.05, i / rows), us=lambda k: tri(2 * k / n))
def feather(root, way, side, length, wide, cell="feather", bow=.10, rows=3, ridge=.16, shade=1., tone=WHITE, shape=None, kind=LEAF):
    """one vane with a ridge, bowed; way = where the tip points, side = across it; the quill lies on the ridge"""
    root, way, side = V(root), unit(V(way)), unit(V(side)); up = np.cross(side, way); shape = shape or (lambda f: 1.); g = []
    for i in range(rows + 1): f = i / rows; w = wide * shape(f); g.append([root + way * length * f + up * (-bow * length * f * f) + side * w * u - up * (abs(u) * ridge * w) for u in (-1, 0, 1)])
    loft(g, cell, lambda m: up, kind, lambda i, k: V(tone) * shade * mix(.92, 1., i / rows) * (1. if k != 2 else .90))

# ================================================================== the phoenix. At scale 1 it is about two blocks from wing tip to wing tip
DOWN = lambda rep=3: dict(us=lambda k: tri(k / 2.), vs=lambda i: tri(i / 1.5))
WARM, RED, DEEP, CREAM = V(1, .92, .84), V(1, .62, .48), V(.80, .40, .32), V(1, 1, .96)
# the torso lies along +z: tail root behind, breast in front; the belly hangs, the back is flat; three rows of breast feathers stand off it
rows = ((-.50, .035, .03, .02), (-.36, .10, .09, .01), (-.16, .175, .175, -.01), (.06, .215, .235, -.03), (.24, .195, .22, -.01), (.37, .135, .145, .05), (.44, .09, .09, .08))
g = [[V(cos(tau * k / 8 + pi / 8) * w, y + sin(tau * k / 8 + pi / 8) * h * (1 if sin(tau * k / 8 + pi / 8) < 0 else .8), z) for k in range(9)] for z, w, h, y in rows]
loft(g, "down", lambda m: m - V(0, 0, max(-.36, min(.30, m[2]))), MATTE, lambda i, k: mix(RED, WHITE, i / 6) * (1.0 if sin(tau * k / 8 + pi / 8) > 0 else 1.02), us=lambda k: tri(k / 2), vs=lambda i: tri(i / 1.5))
for z, y, n, l, w in ((.36, -.02, 5, .24, .075), (.20, -.16, 5, .26, .085)):
    for k in range(n): a = (k - (n - 1) / 2) * .42; d = V(sin(a), -cos(a), 0); feather(V(0, .02, z) + d * V(.185, .205, 1), V(d[0] * .25, d[1] * .22, -1), V(cos(a), sin(a), 0), l, w, "covert", -.18, 1, .2, .98)
for k in range(5): a = (k - 2) * .30; feather((sin(a) * .05, .045, -.42), (sin(a) * 1.1, .05 + .05 * cos(a), -1), (cos(a), 0, sin(a)), .42 - .05 * abs(k - 2), .085, "covert", .12, 2, .2)       # the short tail that covers the roots of the plumes
done("TORSO")
# the neck: a slow S from its root (0,0,0) up along +y, slim, with a collar of loose feathers
N = curve((0, -.07, 0), (0, .16, .085), (0, .40, .055), (0, .62, -.01), (0, .76, .03), n=6)
tube("down", N, lambda f: (.140, .125, .100, .084, .074, .068, .070)[round(f * 6)], 7, MATTE, lambda i, k: mix(V(1, .84, .70), CREAM, i / 6), us=lambda k: tri(k * 2 / 7), vs=lambda i: tri(i / 1.5), ends=False)
for r, y, n, l in ((.115, .10, 7, .22), (.088, .30, 6, .18)):
    for k in range(n): a = tau * (k + .5 * (y > .2)) / n; d = V(sin(a), 0, cos(a)); c = N[1] if y < .2 else N[3]; feather(V(0, y + .02, c[2]) + d * r, d * .42 + V(0, -1, 0), V(cos(a), 0, -sin(a)), l, .065, "covert", -.22, 1, .2, 1.)
done("NECK")
# the head: round skull, brow, a strong bent beak, calm ruby eyes with a dark rim, cheek feathers, a crown of five feathers with fire eyes swept back
H = ((-.115, .035, .035, .02), (-.075, .080, .078, .025), (.0, .100, .098, .03), (.075, .084, .080, .02), (.125, .052, .052, .005))
loft([[V(cos(tau * k / 8 + pi / 8) * w, y + sin(tau * k / 8 + pi / 8) * h, z) for k in range(9)] for z, w, h, y in H], "down", V(0, .03, 0), MATTE, lambda i, k: CREAM, us=lambda k: .3 + .4 * tri(k / 2), vs=lambda i: .2 + .5 * tri(i / 2))
B = ((.105, .048, .050, .006), (.165, .038, .044, .000), (.225, .024, .032, -.018), (.262, .010, .016, -.052), (.262, .002, .003, -.085))
loft([[V(x * w, y + s * h, z) for x, s in ((-1, -.7), (-.75, .5), (0, 1), (.75, .5), (1, -.7), (0, -.9), (-1, -.7))] for z, w, h, y in B], "gold", lambda m: m - V(0, -.01 if m[2] < .2 else -.045, min(.21, m[2] - .001)), METAL, lambda i, k: (V(1, .80, .55), V(1, .9, .7), V(1, .86, .6), V(.9, .6, .4), V(.7, .4, .3))[i], us=lambda k: .3 + .06 * k, vs=lambda i: .3 + .1 * i)
loft([[V(x * w, y - s * .010, z) for x, s in ((-1, 0), (0, 1), (1, 0))] for z, w, y in ((.10, .034, -.040), (.165, .026, -.050), (.215, .006, -.050))], "gold", lambda m: V(0, -1, 0), METAL, lambda i, k: V(.75, .5, .35))
for s in (1, -1):
    c = V(s * .082, .048, .058); ax, ay = unit(V(-s * .42, 0, 1)), unit(V(-s * .22, 1, 0)); o = unit(V(s, .18, .42))
    ring = lambda r, d, sq=1.: [c + (ax * cos(tau * k / 6) * 1.18 + ay * sin(tau * k / 6) * sq) * r + o * d for k in range(6)]
    cap("dot", ring(.034, .010, .8), o, V(.45, .12, .10), MATTE); cap("ruby", ring(.024, .017, .85), o, WHITE, GEM); quad(*out_([c + ax * .004 + ay * .004 + o * .022 + ax * a * .007 + ay * b * .007 for a, b in ((-1, -1), (1, -1), (1, 1), (-1, 1))], [uv("lantern", .06, .03)] * 4, [WHITE] * 4, o), MATTE)
    quad(*out_([c + ax * -.050 + ay * .020 + o * .010, c + ax * .055 + ay * .014 + o * .016, c + ax * .050 + ay * .036 + o * .012, c + ax * -.046 + ay * .040 + o * .0], [uv("bone", *x) for x in ((0, 1), (1, 1), (1, 0), (0, 0))], [V(.8, .45, .3)] * 4, o), MATTE)            # a calm brow over it
    for k in range(2): feather((s * .080, .012 - .035 * k, .02 - .03 * k), (s * .30, -.45 - .2 * k, -1), (s * .2, 1, -.4), .17, .036, "covert", -.1, 1, .2, .95, RED)
for k, (a, l, x) in enumerate(((0, .42, 0), (.34, .37, 1), (.34, .37, -1), (.68, .29, 1), (.68, .29, -1))):
    d = unit(V(x * sin(a) * .9, .80 - .15 * a, -.72)); feather((x * .030 * (1 + k // 3), .115 - .012 * (k // 3), -.01), d, unit(np.cross(d, V(1, 0, 0) if not x else V(1, .1 * x, .5 * x))), l, .030, "feather", -.16, 2, .15, 1.05, CREAM); t = V(x * .030 * (1 + k // 3), .115 - .012 * (k // 3), -.01) + d * l * 1.0 + V(0, -.0, 0)
done("HEAD")
# a leg: feathered thigh, golden shin, three toes in front and one behind, bent to hold
part = 0; tube("down", curve((0, .10, -.02), (0, -.04, .0), (0, -.18, -.03), n=3), lambda f: (.055, .085, .070, .030)[round(f * 3)], 6, MATTE, lambda i, k: V(1, .85, .72), us=lambda k: tri(k / 2), vs=lambda i: tri(i / 1.5)); tube("gold", [(0, -.16, -.03), (0, -.30, .0)], lambda f: .022, 4, METAL)
for a in (-.55, 0, .55, pi): d = V(sin(a), 0, cos(a)); s = .85 if a == pi else 1; tube("gold", [V(0, -.29, 0), V(0, -.30, 0) + d * .085 * s, V(0, -.36, 0) + d * .125 * s, V(0, -.425, 0) + d * .10 * s], lambda f: (.022, .021, .017, .002)[round(f * 3)], 4, METAL, lambda i, k: (WHITE, WHITE, V(.75, .5, .4), V(.35, .18, .16))[i], ends=False)
done("LEG")
# the wings. The left one points along +x, its front edge along +z; the inner half to the wrist, the outer half from there
def wing(s):
    m = lambda x, y, z: V(s * x, y, z); arm = [m(0, 0, 0), m(.22, .015, .055), m(.44, .02, .085), m(.64, .01, .05)]
    tube("down", arm, lambda f: (.105, .090, .070, .056)[round(f * 3)], 6, MATTE, lambda i, k: V(1, .92, .82), us=lambda k: tri(k / 2), vs=lambda i: tri(i / 1.5), squash=(1, .75), ends=False); at = lambda f: curve(*arm, n=20)[int(round(f * 20))]
    for k in range(7): f = .06 + .90 * k / 6; feather(at(f) + V(0, -.012 * (k % 2), -.03), m(.02 + .30 * f, -.03, -1), m(1, 0, .1), .56 + .24 * f, .088, "feather", .12, 2, .15, .97)            # the long ones
    for y, sh, l in ((.040, 1.03, .36), (-.040, .88, .33)):
        for k in range(6): f = .06 + .88 * k / 5; feather(at(f) + V(0, y, -.02), m(.06 + .22 * f, .04 * np.sign(y), -1), m(1, 0, .1), l + .05 * f, .080, "covert", .10 * np.sign(y), 1, .15 * np.sign(y), sh, CREAM if y > 0 else WARM)
    done("WING_IN_" + "LR"[s < 0])
    tube("down", [m(-.02, .01, .02), m(.15, .01, .01), m(.30, 0, -.06)], lambda f: (.058, .046, .012)[round(f * 2)], 6, MATTE, lambda i, k: V(1, .95, .86), us=lambda k: tri(k / 2), squash=(1, .75), ends=False)
    for k in range(9): a = math.radians(mix(6, 86, (k / 8) ** .95)); l = (.86, .98, 1.05, 1.06, 1.02, .97, .92, .87, .83)[k]; r = m(mix(.25, .0, k / 8), -.010 * (k % 2), mix(-.05, -.02, k / 8)); feather(r, m(cos(a), -.02, -sin(a)), m(sin(a), 0, cos(a)), l, .082, "feather", .14, 3, .16, 1.0)
    for y, sh, l in ((.036, 1.05, .46), (-.036, .90, .42)):
        for k in range(6): a = math.radians(mix(14, 84, k / 5)); feather(m(mix(.22, .0, k / 5), y, mix(-.03, .0, k / 5)), m(cos(a), .03 * np.sign(y), -sin(a)), m(sin(a), 0, cos(a)), l, .076, "covert", .10 * np.sign(y), 1, .15 * np.sign(y), sh, CREAM if y > 0 else WARM)
    done("WING_OUT_" + "LR"[s < 0])
wing(1); wing(-1)
# a tail plume, 4 long, bent by the drawing: a slim roof-shaped band of barbs, the end a broad drop with one calm eye of fire
def plume(name, L, n, half, eye, ridge=.30, barbs=0):
    E = L - eye * 2.5; ys = [(E + (eye * .5 if barbs else 0)) * i / n for i in range(n + 1)]; w = lambda f: half * (.45 + .55 * min(1, f * 4)) * (1 - .15 * f)
    loft([[V(u * w(y / L), y, -abs(u) * ridge * w(y / L)) for u in (-1, 0, 1)] for y in ys], "plume", lambda m: V(0, 0, 1), LEAF, lambda i, k: mix(V(.86, .62, .50), WHITE, min(1, i / n * 1.6)) * (.9 if k == 2 else 1), us=lambda k: .02 + .48 * k, vs=lambda i: tri(i / 2 + 1))
    ry = (0, .27, .52, .76, 1.0); half_ = lambda f: (.34 + .66 * sin(min(1, f / .55) * pi / 2)) if f < .55 else max(.12, math.sqrt(max(0, 1 - ((f - .55) / .47) ** 2)))
    loft([[V(u * eye, E - .10 * eye + 2.6 * eye * f, .26 * eye * (1 - u * u) * sin(pi * min(1, f + .1)) ) for u in (-1, 0, 1)] for f in ry], "eye", lambda m: V(0, 0, 1), LEAF, lambda i, k: WHITE * (.94 if k == 2 else 1), us=lambda k: k / 2, vs=lambda i: 1 - ry[i])
    for j in range(barbs):                                                     # long loose barbs on both sides, they make it a feather and not a band
        for u in (-1, 1): y = E * (.10 + .86 * (j + .25 * (u > 0)) / barbs); b = .75 + .35 * sin(pi * j / barbs); quad([V(u * x * half, y + h, z - .10) for x, h, z in ((.35, -.05, 0), (2.5 * b, .62 * b, -.12), (2.0 * b, 1.12 * b, -.12), (.25, .42, 0))], [uv("feather", *x) for x in ((0, .98), (0, .02), (1, .02), (1, .98))], V(1, .92, .86) * (.95 if u > 0 else 1), LEAF)
    done(name)
plume("PLUME", 4., 9, .100, .24)
plume("STREAMER", 7., 8, .27, .95, .34, 8)                                   # the seven of the last attack: long as ships' flags

# ------------------------------------------------------------------ the golden bowl, the ash in it, one single feather
turned("gold", 10, ((.085, 0), (.118, 0), (.118, .030), (.070, .052), (.078, .070)), METAL, lambda i, k: V(.95, .9, .85)); turned("engrave", 10, ((.078, .070), (.190, .102), (.242, .165), (.228, .232)), METAL, us=lambda k: tri(k / 2.5), vs=lambda i: 1 - .33 * i); turned("gold", 10, ((.228, .228), (.268, .238), (.268, .272), (.218, .272), (.190, .215)), METAL, lambda i, k: (V(.9, .8, .7), WHITE, CREAM, V(.8, .6, .5), V(.5, .35, .3))[i], us=lambda k: tri(k / 2.5)); cap("coal", [V(cos(tau * k / 10) * .20, .222, -sin(tau * k / 10) * .20) for k in range(10)], UP)
for s in (1, -1): tube("gold", [V(s * x, y, 0) for x, y in ((.232, .19), (.31, .185), (.365, .235), (.36, .315), (.30, .34), (.255, .27))], lambda f: .020, 4, METAL, squash=(1, 1.4), ends=False)
ball("ruby", (0, .150, .245), .034, (1, 1, .7), 6, GEM)
for k, a in enumerate((-62, -34, 34, 62)): feather((0, .13, .228), (sin(math.radians(a)), cos(math.radians(a)) * .8, .10), (cos(math.radians(a)), -sin(math.radians(a)), .1), .125, .028, "gold", -.1, 1, .3, 1, kind=LEAF)
done("BOWL")
turned("ash", 9, ((.215, .222), (.170, .262), (.095, .300), (.02, .315)), MATTE, us=lambda k: tri(k / 3), vs=lambda i: tri(i / 2)); done("ASH")
tube("gold", curve((0, -.16, .03), (0, .0, 0), (0, .12, 0), n=2), lambda f: .013 - .004 * f, 4, METAL); R = 5; bow = lambda y: .16 * y * y
half = lambda f: .17 * (.35 + .65 * sin(min(1, f / .42) * pi / 2)) * (1 if f < .6 else 1); g = [[V(u * .165, f, bow(f) - abs(u) * .05) for u in (-1, 0, 1)] for f in [i / R for i in range(R + 1)]]; loft(g, "covert", lambda m: V(0, 0, 1), LEAF, lambda i, k: V(1.0, .98, .9) * (.93 if k == 2 else 1)); done("FEATHER")

# ================================================================== the things
# Burnt Offerings: a strip of red paper, 3 long and thick enough to see, a gold seal with a ruby and a tassel on its lower end
n = 16; L = 3.; g = [[V(u * .19, L * i / n, .012) for u in (-1, 0, 1)] for i in range(n + 1)]
loft(g, "paper", lambda m: V(0, 0, 1), MATTE, vs=lambda i: 1 - i / n); part = 1; loft([[p * V(1, 1, -1) for p in r] for r in g], "paper", lambda m: V(0, 0, -1), MATTE, lambda i, k: V(.78, .72, .72), vs=lambda i: 1 - i / n); done("PAPER")
loft([[V(u * .15, L * i / n, .022) for u in (-1, 1)] for i in range(n + 1)], "script", lambda m: V(0, 0, 1), LEAF, vs=lambda i: 1 - i / n); done("SCRIPT")
turned("gold", 8, ((.0, -.03), (.13, -.03), (.15, 0), (.13, .03), (0, .03)), METAL); ball("ruby", (0, .035, 0), .055, (1, .6, 1), 6, GEM); moved(0, lambda p: rot("x", 90) @ p)
for k in range(4): a = tau * k / 4; d = V(cos(a), 0, sin(a)); tube("ribbon", [V(0, -.14, 0) + d * .015, V(0, -.32, 0) + d * .045, V(0, -.52, 0) + d * .055], lambda f: .022, 3, MATTE, ends=False)
done("SEAL")
# Temple Censer: belly with a band of keys, three lion legs with paws and faces, two standing ears; its lid a pierced dome with a little phoenix on top. 3 high
turned("bronze", 12, ((.02, .74), (.42, .78), (.72, .96), (.84, 1.20)), METAL, us=lambda k: tri(k / 3), vs=lambda i: 1 - .33 * i); turned("band", 12, ((.84, 1.20), (.855, 1.48)), METAL, us=lambda k: tri(k / 2)); turned("bronze", 12, ((.855, 1.48), (.78, 1.62), (.76, 1.70)), METAL, us=lambda k: tri(k / 3), vs=lambda i: .6 - .3 * i); turned("gold", 12, ((.76, 1.68), (.92, 1.72), (.92, 1.84), (.76, 1.84), (.70, 1.62)), METAL, lambda i, k: (V(.8, .65, .5), WHITE, CREAM, V(.7, .5, .4), V(.3, .2, .16))[i], us=lambda k: tri(k / 3)); cap("coal", [V(cos(tau * k / 12) * .72, 1.66, -sin(tau * k / 12) * .72) for k in range(12)], UP, V(.9, .6, .5))
for k in range(3):
    at = len(Q); tube("bronze", curve((0, .98, .60), (0, .86, .84), (0, .52, .80), (0, .26, .72), (0, .12, .84), n=5), lambda f: (.17, .19, .15, .115, .11, .13)[round(f * 5)], 5, METAL, us=lambda k: tri(k / 3), vs=lambda i: tri(i / 3)); ball("bronze", (0, .10, .92), .17, (1.15, .62, 1.15), 6, METAL, rows=3)
    for x in (-.11, 0, .11): tube("gold", [(x, .11, 1.02), (x, .03, 1.18)], lambda f: (.052, .010)[round(f)], 4, METAL, ends=False)
    ball("gold", (0, .93, .90), .155, (1.1, 1.05, .8), 6, METAL, rows=3)                    # the lion's face on the shoulder of the leg: muzzle, eyes, mane
    ball("gold", (0, .87, 1.02), .075, (1.2, .8, .9), 5, METAL, V(1, .95, .85), rows=3); [ball("ruby", (x, .975, 1.0), .028, n=4, kind=GEM, rows=3) for x in (-.07, .07)]; [feather((cos(a) * .10, .94 + sin(a) * .10, .88), (cos(a), sin(a), -.25), (-sin(a), cos(a), 0), .16, .062, "gold", 0, 1, .3, .85) for a in [tau * j / 6 + .5 for j in range(6)]]
    M = rot("y", 120 * k + 60); moved(at, lambda p: M @ p)
for s in (1, -1): tube("bronze", [V(s * .80, 1.70, z) if y == 0 else V(s * (.80 + .09 * y), 1.70 + .62 * y, z) for y, z in ((0, -.26), (.75, -.30), (1.0, -.16), (1.0, .16), (.75, .30), (0, .26))], lambda f: .070, 4, METAL, us=lambda k: tri(k / 2), squash=(1, 1.25))
done("CENSER")
turned("gold", 12, ((.80, 0), (.84, .07), (.74, .12)), METAL, us=lambda k: tri(k / 3)); turned("pierced", 12, ((.74, .12), (.66, .44)), METAL, us=lambda k: tri(k / 3)); turned("bronze", 12, ((.66, .44), (.42, .66), (.16, .76), (.10, .86)), METAL, us=lambda k: tri(k / 3), vs=lambda i: 1 - .33 * i); turned("bronze", 12, ((.70, .12), (.10, .60)), METAL, lambda i, k: V(.3, .2, .16), inside=True)
at = len(Q); ball("gold", (0, 0, 0), .16, (.8, .85, 1.35), 7, METAL); tube("gold", curve((0, .05, .15), (0, .22, .24), (0, .36, .19), n=3), lambda f: .070 - .028 * f, 5, METAL); ball("gold", (0, .39, .22), .068, (.9, 1, 1.2), 6, METAL); tube("gold", [(0, .39, .28), (0, .37, .37), (0, .33, .39)], lambda f: (.034, .020, .002)[round(f * 2)], 4, METAL, ends=False)
for s in (1, -1): [feather((s * .10, .06, .04 - .05 * j), (s * .9, .85 - .25 * j, -.35 - .12 * j), (0, .5, 1), .46 - .05 * j, .075, "gold", -.2, 2, .2, 1.05) for j in range(4)]
for j in range(5): feather((.03 * (j - 2), .02, -.16), (.30 * (j - 2), .95 - .1 * abs(j - 2), -.75), (1, 0, .0), .56, .066, "gold", -.3, 2, .25, .95)
for j in (-1, 0, 1): feather((0, .44, .20), (.35 * j, 1, -.5), (1, 0, 0), .15, .024, "gold", -.2, 1, .2, 1.1)
moved(at, lambda p: p * 1.15 + V(0, 1.02, 0)); done("LID")
tube("stick", [(0, 0, 0), (0, .5, 0), (0, 1., 0)], lambda f: .020, 4, MATTE, vs=lambda i: 1 - i / 2); ball("coal", (0, 1.02, 0), .034, (1, 1.5, 1), 5); done("STICK")
# Burning Sleeves: a long band of white silk with soft folds across and red hems, 6 long
n = 12; fold = lambda u, i: .10 * sin(u * 5.2 + i * .55) + .05 * sin(u * 9 - i * .8)
loft([[V(u * .74, 6. * i / n, fold(u, i)) for u in np.linspace(-1, 1, 7)] for i in range(n + 1)], "silk", lambda m: V(0, 0, 1), LEAF, lambda i, k: WHITE * (1 + 1.3 * fold(k / 3 - 1, i)) * .98, us=lambda k: k / 6, vs=lambda i: tri(i / 3)); done("SILK")
# Eggshell: six sides with broken edges and a cap, shell with a thickness, cream inside. 3.5 high
prof = lambda y: 1.28 * math.sqrt(max(0, 1 - ((y - 1.45) / (1.47 if y < 1.45 else 2.07)) ** 2)) * (1 - .035 * max(0, y - 1.45)); E = lambda a, y, d=0.: V(sin(a) * (prof(y) - d), y * (1 - .02 * d), cos(a) * (prof(y) - d)); G_ = np.random.RandomState(7)
ZIG = [2.28 + (.17 if k % 2 else -.17) + .10 * (G_.rand() - .5) for k in range(18)]; edge = lambda k: ZIG[k % 18]
def shellpart(name, ks, ylo, yhi, rows):
    ang = lambda k: tau * k / 18 - pi / 6; lo = lambda k: ylo if not callable(ylo) else ylo(k); hi = lambda k: yhi if not callable(yhi) else yhi(k); T = .10
    pt = lambda k, i, d: E(ang(k), mix(lo(k), hi(k), i / rows), d); vv = lambda y: 1 - y / 3.5; col = lambda k, i: WHITE * mix(.90, 1.04, mix(lo(k), hi(k), i / rows) / 3.5)
    for d, cell, f in ((0, "shell", 1), (T, "inside", -1)):
        for i in range(rows):
            for a, b in zip(ks, ks[1:]):
                p = [pt(a, i, d), pt(b, i, d), pt(b, i + 1, d), pt(a, i + 1, d)]; o = unit(sum(p) / 4 * V(1, 0, 1)) * f; y = [q[1] for q in p]; U = lambda k: (k % 6) / 6 if k != b else ((a % 6) + 1) / 6
                if np.linalg.norm(np.cross(p[2] - p[0], p[3] - p[1])) < 1e-6: continue
                quad(*out_(p, [uv(cell, U(k), vv(q)) for k, q in zip((a, b, b, a), y)], [col(a, i), col(b, i), col(b, i + 1), col(a, i + 1)], o + V(0, .2 * f, 0) * (sum(y) / 4 > 2.6)))
    rim = [pt(k, rows if callable(yhi) else 0, 0) for k in ks], [pt(k, rows if callable(yhi) else 0, T) for k in ks]; up = UP if callable(yhi) else -UP
    for j in range(len(ks) - 1): p = [rim[0][j], rim[0][j + 1], rim[1][j + 1], rim[1][j]]; quad(*out_(p, [uv("inside", *x) for x in ((0, 0), (.4, 0), (.4, .3), (0, .3))], [CREAM] * 4, up))
    if callable(yhi):
        for k, s in ((ks[0], -1), (ks[-1], 1)):
            for i in range(0, rows): p = [pt(k, i, 0), pt(k, i, T), pt(k, i + 1, T), pt(k, i + 1, 0)]; quad(*out_(p, [uv("inside", *x) for x in ((0, 0), (.3, 0), (.3, .3), (0, .3))], [CREAM] * 4, V(cos(ang(k)), 0, -sin(ang(k))) * s))
for j in range(6): shellpart("S", list(range(3 * j, 3 * j + 4)), .02, edge, 5); done(f"SHELL{j}")
shellpart("CAP", list(range(0, 19)), edge, 3.50, 4); done("SHELL_CAP")
# Sky Lanterns: soft paper over thin ribs, open below with a wick, a dark ring, a small red cord on top. 1.5 high
n = 10; P = ((.30, 0), (.47, .22), (.56, .58), (.55, .92), (.42, 1.22), (.16, 1.38), (.02, 1.40)); turned("lantern", n, P, MATTE, lambda i, k: (V(1, .80, .52), V(1, .88, .62), V(1, .96, .80), V(1, .98, .88), V(1, .92, .78), V(.96, .84, .70), V(.96, .84, .70))[i], us=lambda k: tri(k / 3), vs=lambda i: 1 - P[i][1] / 1.4)
turned("bark", n, ((.27, -.06), (.33, -.05), (.33, .035), (.29, .04)), MATTE, lambda i, k: V(.9, .7, .6), us=lambda k: tri(k / 4) * .4); turned("inside", n, ((.28, -.02), (.42, .5)), MATTE, lambda i, k: V(1, .82, .5), inside=True, us=lambda k: tri(k / 3)); tube("gold", [(-.28, -.02, 0), (.28, -.02, 0)], lambda f: .012, 3, METAL); ball("coal", (0, .02, 0), .06, n=5, rows=3)
tube("ribbon", curve((0, 1.38, 0), (.05, 1.50, 0), (0, 1.56, 0), (-.05, 1.50, 0), (0, 1.38, 0), n=6), lambda f: .014, 3, MATTE, ends=False); done("LANTERN")
# Nest of a Thousand Years: one twig that flies in; one sixth of the woven ring (radius 4.5, 2.5 high), its strands go over and under and fit to the next sixth; ribbon and bell
tube("bark", curve((0, 0, 0), (.10, .6, .05), (-.04, 1.2, 0), (.12, 1.9, .05), n=4), lambda f: .085 * (1 - .7 * f), 4, us=lambda k: tri(k / 2)); tube("bark", [(.05, .85, .02), (.32, 1.15, .10), (.42, 1.45, .06)], lambda f: .05 * (1 - .8 * f), 3, ends=False); tube("bark", [(0, 1.25, 0), (-.25, 1.45, -.08), (-.32, 1.75, -.05)], lambda f: .042 * (1 - .8 * f), 3, ends=False); done("TWIG")
def bell(at, r):
    k0 = len(Q); turned("gold", 6, ((.60, 0), (.42, .45), (.34, .85), (.02, 1.08)), METAL, us=lambda k: tri(k / 2)); ball("ruby", (0, -.02, 0), .18, n=4, kind=GEM, rows=2); moved(k0, lambda p: p * r + V(at))
R0 = 4.5; pol = lambda a, r, y: V(sin(a) * r, y, cos(a) * r); S6 = tau / 6; G_ = np.random.RandomState(21)
for j in range(5):                                              # five layers, each a strand outside and one inside that change places
    y = .18 + .47 * j; flare = .12 * j + .02 * j * j
    for s in (0, 1): part = j; tube("bark", [pol(S6 * i / 4, R0 + flare + (.30 if (i + s + j) % 2 else -.18), y + .13 * (1 if (i + j) % 2 else -1) * (1 if s else -1) + .05 * sin(i * pi / 2 + j)) for i in range(5)], lambda f, j=j, s=s: .235 - .014 * j + .02 * s, 3, us=lambda k: tri(k / 2), vs=lambda i: tri(i / 2), ends=False, col=lambda i, k, j=j: WHITE * mix(.80, 1.05, j / 4), first=UP)
for k in range(5): a = S6 * (k + .5) / 5; b = a + .16 * (1 if k % 2 else -1); part = 5; tube("bark", [pol(a, R0 - .05, -.1), pol((a + b) / 2, R0 + .42, 1.3), pol(b, R0 + .75 + .2 * (k % 2), 2.75 + .5 * (k % 3))], lambda f: .10 * (1 - .75 * f), 3, us=lambda k: tri(k / 2), ends=False)
for k in range(3): a = S6 * (k + .3) / 3; tube("bark", [pol(a, R0 + .5, .5 + .7 * k), pol(a + .10, R0 + 1.25, .7 + .75 * k)], lambda f: .06 * (1 - .8 * f), 3, ends=False)
# a red ribbon tied over the rim, with two loose ends, and a bell under it
a = S6 * .62; rb = lambda da, w, *rows: loft([[pol(a + da + u * w / R0, r, y) for u in (-1, 1)] for r, y in rows], "ribbon", lambda m: V(sin(a), 0, cos(a)), LEAF, vs=lambda i: tri(i / 2)); part = 6; rb(0, .20, (R0 - .1, 2.10), (R0 + .45, 2.62), (R0 + 1.02, 2.15), (R0 + .92, 1.35)); rb(-.05, .15, (R0 + .98, 1.55), (R0 + 1.18, .95), (R0 + 1.05, .25)); rb(.06, .15, (R0 + .96, 1.5), (R0 + 1.05, 1.0), (R0 + 1.25, .5)); bell(pol(a, R0 + 1.08, .98), .30)
done("NEST")
# what glows in its outer branches when it burns: a net of bright cracks a hair above them
for p_, t_, c_, pr_, k_ in [f for f in MODELS["NEST"] if f[3] < 6 and f[4] == MATTE]:
    n_ = unit(np.cross(p_[2] - p_[0], p_[3] - p_[1])); m_ = sum(p_) / 4; o_ = unit(m_ * V(1, 0, 1)); L_ = np.linalg.norm(p_[1] - p_[0]) + np.linalg.norm(p_[2] - p_[3])
    if n_ @ o_ > .25 and L_ + np.linalg.norm(p_[2] - p_[1]) * 2 > 1.4: part = pr_; quad([x + n_ * .015 for x in p_], [uv("crack", *x) for x in ((0, 1), (0, 0), (1, 0), (1, 1))], WHITE, MATTE)
done("NEST_FIRE")
# a phoenix as a flat picture (a shadow behind the egg shell, a shape in the smoke): it faces +z, wings up, wingspan 2
for u in (-1, 1):
    for j in range(5):
        a = math.radians(8 + 21 * j); d, e, L_ = V(u * cos(a), sin(a), 0), V(-sin(a) * u, cos(a), 0) * .15, 1.0 - .11 * j; o_ = V(u * (.30 - .05 * j), .02 + .03 * j, -.004 * j)
        quad([o_ - e, o_ + d * L_ - e, o_ + d * L_ + e, o_ + e], [uv("feather", *x) for x in ((0, .98), (0, .02), (1, .02), (1, .98))], WHITE, LEAF)
for k in (-1, 0, 1): d = V(k * .34, -1, 0); e = V(1, k * .34, 0) * .12; quad([V(k * .05, -.1, .01) - e, V(k * .05, -.1, .01) + d * (1.05 - .15 * abs(k)) - e, V(k * .05, -.1, .01) + d * (1.05 - .15 * abs(k)) + e, V(k * .05, -.1, .01) + e], [uv("feather", *x) for x in ((0, .98), (0, .02), (1, .02), (1, .98))], WHITE, LEAF)
quad([V(-.17, -.32, .02), V(.17, -.32, .02), V(.15, .28, .02), V(-.15, .28, .02)], [uv("covert", *x) for x in ((0, 1), (1, 1), (1, 0), (0, 0))], WHITE, LEAF)
quad([V(-.08, .18, .03), V(.08, .18, .03), V(.05, .55, .03), V(-.09, .55, .03)], [uv("covert", *x) for x in ((.2, .9), (.8, .9), (.8, .2), (.2, .2))], WHITE, LEAF); quad([V(-.24, .48, .03), V(.06, .46, .03), V(.09, .64, .03), V(-.05, .66, .03)], [uv("covert", *x) for x in ((.4, .8), (.6, .8), (.6, .4), (.4, .4))], WHITE, LEAF)
done("PICTURE")

# ------------------------------------------------------------------ into Blender: one object each with its unwrapping, the shade of joints and corners baked, the scene saved
bpy.ops.wm.read_factory_settings(use_empty=True)
mat = bpy.data.materials.new("vestal kit"); mat.use_nodes = True; nt = mat.node_tree; bs = nt.nodes["Principled BSDF"]; at = nt.nodes.new("ShaderNodeVertexColor"); at.layer_name = "Col"; mx = nt.nodes.new("ShaderNodeMix"); mx.data_type = "RGBA"; mx.blend_type = "MULTIPLY"; mx.inputs[0].default_value = 1
im = nt.nodes.new("ShaderNodeTexImage"); im.image = bpy.data.images.load(os.path.abspath(sys.argv[2])); im.interpolation = "Closest"; im.image.pack(); nt.links.new(im.outputs["Color"], mx.inputs[6]); nt.links.new(at.outputs["Color"], mx.inputs[7]); nt.links.new(mx.outputs[2], bs.inputs["Base Color"]); nt.links.new(im.outputs["Alpha"], bs.inputs["Alpha"])
golden = [unit(V(cos(i * 2.39996) * math.sqrt(1 - ((i + .5) / 40) ** 2), sin(i * 2.39996) * math.sqrt(1 - ((i + .5) / 40) ** 2), (i + .5) / 40)) for i in range(40)]
FAR = {"NEST_FIRE": .1, "PICTURE": .1, "NEST": .8, "CENSER": .45, "BOWL": .12, "HEAD": .10, "TORSO": .15, "NECK": .12, "LEG": .1}
for m_, (name, faces) in enumerate(MODELS.items()):
    body = [f for f in faces if f[4] != LEAF]; tree = BVHTree.FromPolygons([Vector(p) for f in body for p in f[0]], [[4 * i + k for k in range(4)] for i in range(len(body))]) if body else None; out = []; far = FAR.get(name, .3)
    for p, t_, c, prt, kind in faces:
        n = unit(np.cross(p[2] - p[0], p[3] - p[1])); mid = sum(p) / 4; shade = []
        for x, col in zip(p, c):
            if tree is None or kind in (LEAF, GLOW): shade.append(col); continue
            t = unit(np.cross(n, V(.31, .87, .39))); b = np.cross(n, t); at_ = x + (mid - x) * .15 + n * .006; hit = 0
            for g_ in golden: h = tree.ray_cast(Vector(at_), Vector(t * g_[0] + b * g_[1] + n * g_[2]), far); hit += (1 - h[3] / far) if h[0] is not None else 0
            shade.append(col * mix(1, .50, min(1, 1.5 * hit / len(golden))))
        # the lower edge first (0, 1), then the upper one (3, 2): Props cuts a model at a height that way
        lo = min(range(4), key=lambda k: p[k][1] + p[(k + 1) % 4][1]); o = [(lo + k) % 4 for k in range(4)]; out.append(([p[k] for k in o], [t_[k] for k in o], [shade[k] for k in o], prt, kind))
    MODELS[name] = out; me = bpy.data.meshes.new(name); me.from_pydata([(x[0], -x[2], x[1]) for f in out for x in f[0]], [], [[4 * i + k for k in range(4)] for i in range(len(out))]); uvl = me.uv_layers.new(name="UVMap"); cl = me.color_attributes.new("Col", "FLOAT_COLOR", "CORNER")
    for i, f in enumerate(out):
        for k in range(4): uvl.data[4 * i + k].uv = (f[1][k][0] / 256, 1 - f[1][k][1] / 256); cl.data[4 * i + k].color = (*f[2][k], 1)
    me.materials.append(mat); ob = bpy.data.objects.new(name, me); bpy.context.collection.objects.link(ob); ob.location.x = 9 * (m_ % 7); ob.location.y = 9 * (m_ // 7); print(name, len(out), "faces", flush=True)
bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, "vestal_kit.blend"))
def text(faces):
    a = b"".join(struct.pack(">12h8h", *(int(round(v * 2000)) for x in f[0] for v in x), *(int(round(v * 16)) for x in f[1] for v in x)) + bytes(int(round(255 * min(1, max(0, v)))) for x in f[2] for v in x) + bytes((f[3], f[4])) for f in faces); return base64.b64encode(gzip.compress(a, 9, mtime=0)).decode()
L = ["package com.newuniverse.nusmp.vfx.client.follower.magic;", "", "/** The solid things of the Phoenix Vestal's ten attacks, modelled in Blender: docs/owner/art/follower_rework/phoenix_vestal/kit/make_kit.py writes this file. Drawn by VestalMoves. */", "final class VestalModels {", "    private VestalModels() {}", ""]
for name, faces in MODELS.items(): s = text(faces); L.append(f"    static final Props.Model {name} = Props.read({len(faces)}, {max(f[3] for f in faces) + 1},\n            " + "\n            + ".join(f'"{s[i:i + 230]}"' for i in range(0, len(s), 230)) + ");")
open(sys.argv[1], "w", encoding="utf8").write("\n".join(L) + "\n}\n")
