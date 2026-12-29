"""Models the solid things of Ravenshot's magic in Blender, unwraps them on magic_kit_ravenshot.png, bakes the soft shade of joints and corners into the corners' colours, saves kit.blend beside this file and writes RavenshotModels.java (drawn by Props.thing).
  <python with bpy> kit.py <RavenshotModels.java to write> <magic_kit_ravenshot.png>
Blocks. Birds: z = where they fly, y up, x = their left; the body's middle at 0; a wing is modelled spread flat, its root (or wrist) at 0. feather: y 0 = the quill's point. arrow: y 0 = its point. tree: y 0 = the ground."""
import base64, gzip, math, os, struct, sys
import bpy, numpy as np
from mathutils import Vector
from mathutils.bvhtree import BVHTree
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE); sys.dont_write_bytecode = True
from paint import AT
V = lambda *a: np.array(a[0] if len(a) == 1 else a, float); unit = lambda v: v / max(1e-9, np.linalg.norm(v)); mix = lambda a, b, k: a + (b - a) * k; tau = 2 * math.pi
MATTE, METAL, GEM, GLOW, LEAF = range(5); FINE, FRONT = 8, 16
WHITE = V(1, 1, 1); Q = []; MODELS = {}; part = 0; rnd = lambda *a: (math.sin(sum(x * y for x, y in zip(a, (12.9898, 78.233, 37.719)))) * 43758.5453) % 1
def quad(p, uv, col=WHITE, kind=MATTE): c = [V(col)] * 4 if np.ndim(col[0]) == 0 else [V(x) for x in col]; Q.append(([V(x) for x in p], [tuple(map(float, x)) for x in uv], c, part, kind))
def out(p, uv, away, col=WHITE, kind=MATTE):
    """a face that looks away from a point; begins with its lower corners again"""
    p = [V(x) for x in p]; n = np.cross(p[2] - p[0], p[3] - p[1])
    if n @ (sum(p) / 4 - V(away)) < 0: i = (1, 0, 3, 2); p, uv = [p[k] for k in i], [uv[k] for k in i]; col = col if np.ndim(col[0]) == 0 else [col[k] for k in i]
    quad(p, uv, col, kind)
def cell(n, u0=0, v0=0, u1=1, v1=1):
    """low left, low right, high right, high left; v 0 = the top of the picture"""
    x, y, w, h = AT[n]; X = lambda u: x + .3 + (w - .6) * u; Y = lambda v: y + .3 + (h - .6) * v; return [(X(u0), Y(v1)), (X(u1), Y(v1)), (X(u1), Y(v0)), (X(u0), Y(v0))]
def body(rows, n, name, turn=.5, kind=MATTE, col=WHITE, wrap=1., high=1.):
    """a round body along z through (z, y of its middle, half wide, half high)"""
    L = rows[0][0]; T = rows[-1][0] - L
    for (z0, y0, a0, b0), (z1, y1, a1, b1) in zip(rows, rows[1:]):
        for k in range(n):
            g, h = tau * (k + turn) / n, tau * (k + 1 + turn) / n; q = lambda g, z, y, a, b: V(math.cos(g) * a, y + math.sin(g) * b, z); u0, u1 = (z0 - L) / T * wrap, (z1 - L) / T * wrap; v0, v1 = (k % 4) / 4 * high, (k % 4 + 1) / 4 * high; c = cell(name); X = lambda u: mix(c[0][0], c[1][0], u); Y = lambda v: mix(c[3][1], c[0][1], v); s = lambda g: (V(col) if np.ndim(col) else WHITE * col) * (.84 + .16 * math.sin(g))
            out([q(g, z0, y0, a0, b0), q(h, z0, y0, a0, b0), q(h, z1, y1, a1, b1), q(g, z1, y1, a1, b1)], [(X(u0), Y(v0)), (X(u0), Y(v1)), (X(u1), Y(v1)), (X(u1), Y(v0))], (0, (y0 + y1) / 2, (z0 + z1) / 2), [s(g), s(h), s(h), s(g)], kind)
def stem(name, pts, rad, n, seed=0., cols=None, kind=MATTE):
    """a branch: a tube of n sides through the points, the bark runs along it"""
    pts = [V(p) for p in pts]; x0, y0, w, h = AT[name]; T = [unit(pts[min(i + 1, len(pts) - 1)] - pts[max(i - 1, 0)]) for i in range(len(pts))]; a = unit(np.cross(T[0], V(.13, .1, 1))); rings = []; l = seed; L = []
    for i, p in enumerate(pts):
        a = unit(a - T[i] * (a @ T[i])); b = np.cross(T[i], a); l += np.linalg.norm(p - pts[i - 1]) * 16 if i else 0; L.append(l); r = rad(i / (len(pts) - 1)); rings.append([p + (a * math.cos(tau * k / n) + b * math.sin(tau * k / n)) * r for k in range(n)])
    for i in range(len(pts) - 1):
        for k in range(n):
            j = (k + 1) % n; v0, v1 = y0 + .4 + (h - .8) * k / n, y0 + .4 + (h - .8) * (k + 1) / n; c = (cols(i / (len(pts) - 1)), cols((i + 1) / (len(pts) - 1))) if cols else (WHITE, WHITE); u0, u1 = L[i], L[i + 1]
            if name not in ("bark", "twig"): u0, u1 = x0 + .3 + (w - .6) * i / (len(pts) - 1), x0 + .3 + (w - .6) * (i + 1) / (len(pts) - 1)
            out([rings[i][k], rings[i][j], rings[i + 1][j], rings[i + 1][k]], [(u0, v0), (u0, v1), (u1, v1), (u1, v0)], (pts[i] + pts[i + 1]) / 2, [c[0], c[0], c[1], c[1]], kind)
def blade(name, foot, d, side, l, w, bend=0., rows=1, kind=LEAF, col=WHITE, cup=0.):
    """a feather that arches: from its foot along d, w = half its width; cup = its two halves fold down from the shaft"""
    d, side = unit(V(d)), unit(V(side)); up = np.cross(side, d); at = lambda v: V(foot) + d * l * v + up * bend * math.sin(math.pi * .75 * v)
    for i in range(rows):
        v0, v1 = i / rows, (i + 1) / rows
        if not cup: quad([at(v0) - side * w, at(v0) + side * w, at(v1) + side * w, at(v1) - side * w], cell(name, 0, 1 - v1, 1, 1 - v0), col, kind); continue
        for s in (0, 1): e = lambda v, x: at(v) + side * w * x - up * cup * abs(x); a, b = (-1, 0) if s == 0 else (0, 1); quad([e(v0, a), e(v0, b), e(v1, b), e(v1, a)], cell(name, s / 2, 1 - v1, s / 2 + .5, 1 - v0), col, kind)
def spike(c, r, d, a, b, n, kind=GEM, name="gem", cols=(.55, .9, 1.25)):
    """a cut stone at c: points a ahead and b behind along d"""
    c, d = V(c), unit(V(d)); x = unit(np.cross(d, V(.3, .2, .9))); y = np.cross(d, x); q = [c + (x * math.cos(tau * k / n) + y * math.sin(tau * k / n)) * r for k in range(n)]; uv = cell(name, .1, .1, .9, .9); lo, me, hi = (WHITE * k for k in cols)
    for k in range(n):
        p0, p1 = q[k], q[(k + 1) % n]; out([p0, p1, c + d * a, c + d * a], uv, c, [me, me, hi, hi], kind)
        if b: out([p0, p1, c - d * b, c - d * b], uv, c, [me, me, lo, lo], kind)
def done(name):
    global part
    MODELS[name] = list(Q); Q.clear(); part = 0

# ------------------------------------------------------------------ a raven, .95 long: a full breast, a flat crown, a heavy bent beak with bristles, a ragged throat, a wedge of a tail. Eyes of amethyst
def raven(n, rows, beak_n, rich):
    body(rows, n, "plume", wrap=1.)
    hz = rows[-1][0]
    body(((hz - .02, .100, .050, .052), (hz + .11, .098, .036, .040), (hz + .20, .080, .018, .020), (hz + .245, .050, .002, .003)) if rich else ((hz - .02, .095, .045, .045), (hz + .20, .055, .002, .002)), beak_n, "beak", .5, high=2 if rich else 1)
raven(8, ((-.36, .035, .030, .022), (-.24, .020, .098, .080), (-.08, -.005, .145, .130), (.08, .000, .140, .135), (.20, .045, .098, .102), (.27, .085, .086, .084), (.35, .105, .084, .074), (.415, .100, .056, .054)), 6, True)
for s in (1, -1): spike((s * .074, .128, .348), .019, (s, .15, .25), .012, 0, 4)
for i, (x, y, z) in enumerate(((0, -.055, .185), (.055, -.03, .19), (-.055, -.03, .19), (.03, -.08, .11), (-.035, -.085, .10))): blade("small", (x, y, z), (x * .8, -.75, -.35), (1, 0, .001), .13, .032, kind=LEAF)
for s in (1, -1):                                                                 # the feet, drawn up under the tail
    stem("scale", ((s * .045, -.10, -.12), (s * .05, -.145, -.19), (s * .05, -.135, -.27)), lambda k: .013, 3); [stem("horn", ((s * .05 + q * .004, -.135, -.265), (s * .05 + q * .025, -.13, -.33), (s * .05 + q * .03, -.155, -.355)), lambda k: .010 * (1 - .9 * k), 3) for q in (-1, 1)]
part = 1
for i, a in enumerate((-.42, .42, -.21, .21, 0)): blade("quill", (math.sin(a) * .05, .030 + .012 * (i / 4), -.27), (math.sin(a), .02 - .10 * abs(a), -math.cos(a)), (math.cos(a), 0, -math.sin(a) * -1), .40 - .10 * abs(a), .052, .012, 1)
done("RAVEN")
def small(side, d): return unit(np.cross(V(0, 1, 0), d)) * side
for s, tag in ((1, "L"), (-1, "R")):
    # inner: the arm, a layer of coverts, five long feathers behind. x runs outward, z forward
    stem("arm", ((0, .012, .085), (s * .20, .030, .125), (s * .42, .020, .085)), lambda k: .036 - .014 * k, 4)
    for r, (l, w, y, name) in enumerate(((.17, .055, .030, "small"), )):
        for i in range(4): x = .05 + .105 * i; blade(name, (s * x, y, .10 + .03 * math.sin(3 * x / .42)), (s * .10, -.05, -1), (1, 0, .1 * s), .22, .066)
    for i in range(5): x = .035 + .088 * i; blade("quill", (s * x, .008 + .003 * i, .085), (s * (.02 + .05 * i), -.05, -1), (1, 0, 0), .40 + .02 * i, .058, .018)
    done("WING_" + tag)
    stem("arm", ((0, .02, .085), (s * .10, .02, .075), (s * .22, .012, .03)), lambda k: .022 - .012 * k, 3)
    for i in range(3): blade("small", (s * (.02 + .06 * i), .022, .085 - .012 * i), (s * (.35 + .2 * i), -.03, -1), (1, 0, .4 * s), .20, .05)
    for i in range(6): g = math.radians(80 - 15.5 * i); blade("quill", (s * (.02 + .034 * i), .012 - .004 * i, .078 - .012 * i), (s * math.cos(g), .015 * i, -math.sin(g)), (math.sin(g), 0, s * math.cos(g)), (.44, .50, .55, .58, .57, .50)[i], .046, .03, 1)
    done("TIP_" + tag)
# ------------------------------------------------------------------ the same bird for the great swarm: twelve faces and a tail, a wing is one bent feathered sheet in two pieces
body(((-.34, .03, .03, .02), (-.05, 0, .135, .12), (.22, .06, .09, .09), (.40, .10, .055, .05)), 5, "plume"); body(((.38, .095, .045, .045), (.60, .055, .002, .002)), 3, "beak")
part = 1; quad([(-.17, .035, -.60), (.17, .035, -.60), (.10, .035, -.24), (-.10, .035, -.24)], [cell("tail")[k] for k in (3, 2, 1, 0)], WHITE, LEAF); done("FLOCK")
W = cell("wing"); X = lambda u: mix(W[0][0], W[1][0], u)
for s, tag in ((1, "L"), (-1, "R")):
    quad([(0, 0, -.44), (s * .42, .0, -.44), (s * .42, .02, .13), (0, .01, .13)], [(X(0), W[0][1]), (X(.52), W[0][1]), (X(.52), W[2][1]), (X(0), W[2][1])], WHITE, LEAF); done("FLAP_" + tag)
    quad([(0, 0, -.44), (s * .58, .0, -.44), (s * .58, .0, .13), (0, .02, .13)], [(X(.52), W[0][1]), (X(1), W[0][1]), (X(1), W[2][1]), (X(.52), W[2][1])], WHITE, LEAF); done("FLIP_" + tag)

# ------------------------------------------------------------------ the great raven of the folded cloak, 1.2 long before it is scaled: rows of cloak feathers lie over the back, both wings half closed and swept back, layer over layer
body(((-.50, .06, .02, .015), (-.36, .05, .085, .055), (-.16, .02, .150, .120), (.06, .000, .165, .150), (.24, .025, .128, .125), (.35, .070, .095, .092), (.44, .095, .090, .078), (.52, .092, .058, .054)), 10, "plume", wrap=2.); z = .50
body(((z, .092, .052, .052), (z + .12, .092, .040, .042), (z + .22, .074, .020, .024), (z + .275, .036, .002, .003)), 6, "beak", high=2)
for s in (1, -1): spike((s * .078, .122, .452), .022, (s, .15, .25), .014, 0, 4)
part = 1
for r in range(5):                                                                 # back and flanks: loose feathers, so its outline is never smooth
    z = .30 - .155 * r
    for i in range(7): g = math.radians(-12 + 34 * i) + .17 * (r % 2); a, b = (.110, .128, .150, .145, .110)[r], (.105, .125, .140, .120, .085)[r]; o = V(math.cos(g), math.sin(g), 0); blade("small", (o[0] * a, (.035, .015, .005, .02, .04)[r] + o[1] * b, z), o * .42 + V(0, 0, -1), unit(np.cross(o, V(0, 0, 1))), .25, .062, .012)
for i, (x, y, z) in enumerate(((0, -.075, .27), (.07, -.05, .27), (-.07, -.05, .27), (.04, -.11, .19), (-.045, -.115, .18), (0, -.13, .10))): blade("small", (x, y, z), (x * .8, -.62, -.6), (1, 0, .001), .19, .045)
part = 2
for i, a in enumerate((-.34, .34, -.2, .2, -.07, .07)): blade("quill", (math.sin(a) * .06, .055 + .01 * (i / 5), -.34), (math.sin(a), .03 - .12 * abs(a), -math.cos(a)), (math.cos(a), 0, math.sin(a)), .52 - .12 * abs(a), .06, .015)
part = 3
for s in (1, -1):
    sh, wr, hd = V(s * .10, .085, .17), V(s * .42, .20, .06), V(s * .60, .15, -.20)
    stem("arm", (sh, mix(sh, wr, .5) + V(0, .03, .05), wr, mix(wr, hd, .5) + V(s * .03, .01, .03), hd), lambda k: .034 * (1 - .7 * k) + .004, 5)
    for i in range(7): k = i / 6; f = mix(sh, wr, k) + V(0, .015 - .002 * i, 0); blade("quill", f, (s * (.10 + .16 * k), -.12, -1), (1, .25 * s, 0), .42 + .16 * k, .066, .025)
    for i in range(7): k = i / 6; f = mix(wr, hd, k) + V(0, .008 + .003 * i, 0); blade("quill", f, (s * (.26 + .34 * k), -.10 + .10 * k, -1), (1, .18 * s, .3 * s), .62 + .06 * k - .12 * k * k, .052, .035)
    for i in range(6): k = i / 5; f = mix(sh, wr, k) + V(0, .04, .03); blade("small", f, (s * .14, -.05, -1), (1, .3 * s, 0), .24, .07, .02)
    for i in range(4): k = i / 3; f = mix(wr, hd, k) + V(0, .03, .02); blade("small", f, (s * .34, -.03, -1), (1, .2 * s, .3 * s), .24, .06, .02)
done("GREAT")

# ------------------------------------------------------------------ the one feather, 6 long: two vanes with a hollow between them, their slits really cut (the picture), a shaft with body, the point of the quill gilded
LINE = lambda y: V(.34 * math.sin(max(0, y - .6) / 5.4 * 2.6), y, .16 * math.sin(y * .5))
def half(y): k = y / 6; return .75 * (.12 + .88 * min(1, max(0, (k - .08) / .2)) ** .6)
N = 9; Y = [.55 + 5.45 * i / N for i in range(N + 1)]
for a, b in zip(Y, Y[1:]):
    for s in (1, -1):
        for f in (1, -1):                                                          # front and back, .05 apart in the middle
            e = lambda y, u: LINE(y) + V(s * u * .75, 0, -.20 * u * u * (1 + .4 * math.sin(y * 2)) + f * (.045 * (1 - u))); U = lambda u: .5 + s * u / 2; v = lambda y: 1 - y / 6; x, y_, w, h = AT["great"]; T = lambda u, y: (x + .3 + (w - .6) * U(u), y_ + .3 + (h - .6) * v(y)); p = [e(a, 0), e(a, 1), e(b, 1), e(b, 0)]; uv = [T(0, a), T(1, a), T(1, b), T(0, b)]
            if (s * f) < 0: p, uv = [p[i] for i in (1, 0, 3, 2)], [uv[i] for i in (1, 0, 3, 2)]
            quad(p, uv, WHITE if f > 0 else WHITE * .92, LEAF + FRONT)
part = 1; stem("horn", [LINE(y) for y in (.30, .9, 1.8, 2.8, 3.9, 5.0, 5.75)], lambda k: .075 * (1 - k) + .012, 5, cols=lambda k: V(1.9, 1.7, 2.1) * (1 - .3 * k)); stem("gold", (V(0, 0, 0), V(0, .20, 0), LINE(.36)), lambda k: (.004, .055, .082)[round(k * 2)], 5, kind=METAL)
done("FEATHER")
# ------------------------------------------------------------------ a small feather, 1 long, bent and hollow, and one tuft of down
blade("small", (0, 0, 0), (0, 1, 0), (1, 0, 0), 1, .25, .13, 3, cup=.07); done("PLUME")
blade("down", (0, 0, 0), (0, 1, 0), (1, 0, 0), 1, .5, .16, 1, cup=.12); done("DOWN")

# ------------------------------------------------------------------ their arrow, 1.25 long: an amethyst point in a gold claw, a black shaft, three raven feathers
spike((0, .20, 0), .060, (0, -1, 0), .20, .12, 4); stem("gold", ((0, .24, 0), (0, .30, 0), (0, .38, 0)), lambda k: .036 - .012 * k, 5, kind=METAL); stem("shaft", ((0, .30, 0), (0, .75, 0), (0, 1.20, 0)), lambda k: .017, 4)
for k in range(3): a = tau * k / 3; o = V(math.cos(a), 0, math.sin(a)); quad([V(0, .84, 0), V(0, .84, 0) + o * .10 + V(0, .10, 0), V(0, 1.24, 0) + o * .11, V(0, 1.16, 0)], [(60, 60), (63, 50), (63, 8), (56, 14)], WHITE, LEAF)
done("ARROW")

# ------------------------------------------------------------------ the trinket: a thick old coin, 1.1 wide, a raven's head on both sides that really stands out; an eyelet on top. y 0 = its middle. A link of its chain
n = 18; R0 = .55; H = .075; c = cell("coin", 0, 0, 1, 1); cu = lambda x, y, s: (mix(c[0][0], c[1][0], .5 + s * x / R0 / 2), mix(c[0][1], c[2][1], .5 + y / R0 / 2)); pt = lambda k, r, z: V(math.cos(tau * k / n) * r, math.sin(tau * k / n) * r, z)
for s in (1, -1):
    for k in range(n):
        a, b = k, k + 1; quad([pt(a, .47, .045 * s), pt(b, .47, .045 * s), V(0, 0, .045 * s), V(0, 0, .045 * s)][::1] if s > 0 else [pt(b, .47, .045 * s), pt(a, .47, .045 * s), V(0, 0, .045 * s), V(0, 0, .045 * s)], [cu(*pt(q, .47, 0)[:2], s) for q in ((a, b) if s > 0 else (b, a))] + [cu(0, 0, s)] * 2, WHITE, METAL)
        out([pt(a, .47, .045 * s), pt(b, .47, .045 * s), pt(b, .50, H * s), pt(a, .50, H * s)], [cu(*pt(q, r, 0)[:2], s) for q, r in ((a, .47), (b, .47), (b, .50), (a, .50))], pt(k + .5, .8, 0), WHITE * .8, METAL); quad([pt(a, .55, H * s), pt(b, .55, H * s), pt(b, .50, H * s), pt(a, .50, H * s)] if s > 0 else [pt(b, .55, H * s), pt(a, .55, H * s), pt(a, .50, H * s), pt(b, .50, H * s)], cell("gold", .1, .02, .5, .25), WHITE, METAL)
for k in range(n): out([pt(k, .55, -H), pt(k + 1, .55, -H), pt(k + 1, .55, H), pt(k, .55, H)], cell("rim", (k % 6) / 6, 0, (k % 6 + 1) / 6, 1), (0, 0, 0), WHITE, METAL)
part = 1; HEAD = [(-.20, -.29), (.13, -.30), (.10, -.10), (.155, .015), (.34, .02), (.36, .055), (.28, .125), (.14, .155), (.03, .235), (-.11, .225), (-.205, .12), (-.235, -.08)]                      # a raven that looks to the right, its throat below
for s in (1, -1):
    m = V(-.03, .02, .125 * s); P = [V(x * s, y, .045 * s) for x, y in HEAD]; I = [V(x * s * .93 + .0, y * .93, .105 * s) for x, y in HEAD]; m[0] *= s
    for i in range(len(P)): j = (i + 1) % len(P); u = i / len(P); out([P[i], P[j], I[j], I[i]], cell("relief", .1, .7, .5, 1), m * V(1, 1, 0), WHITE * .78, METAL); out([I[i], I[j], m, m], [(cell("relief")[0][0] + 16 + 40 * x[0], cell("relief")[3][1] + 16 - 40 * x[1]) for x in (I[i], I[j], m, m)], (0, 0, 0), WHITE, METAL)
    spike((.055 * s, .095, .118 * s), .034, (0, 0, s), .03, 0, 5); quad([V(.15 * s, .066, .112 * s), V(.33 * s, .048, .108 * s), V(.33 * s, .060, .108 * s), V(.15 * s, .086, .112 * s)][::1] if s > 0 else [V(.33 * s, .048, .108 * s), V(.15 * s, .066, .112 * s), V(.15 * s, .086, .112 * s), V(.33 * s, .060, .108 * s)], cell("gold", .02, .55, .1, .62), WHITE * .35, METAL)
part = 2; loop = lambda k, w, h, r, y0: [V(0, y0 + math.sin(tau * i / k) * h, math.cos(tau * i / k) * w) for i in range(k + 1)]
stem("gold", loop(8, .075, .085, 0, .625), lambda k: .024, 4, kind=METAL); done("COIN")
stem("gold", loop(6, .045, .085, 0, 0), lambda k: .016, 3, kind=METAL); done("LINK")

# ------------------------------------------------------------------ the claw: a leg bone with scales, one joint of a toe, one talon. y runs towards the point
stem("scale", ((0, 0, 0), (0, .12, 0), (0, .5, .02), (0, .88, 0), (0, 1, 0)), lambda k: (.15, .185, .13, .185, .15)[round(k * 4)], 6); done("TOE")
stem("horn", ((0, 0, 0), (0, .10, 0), (0, .45, .05), (0, .78, .19), (0, 1., .40)), lambda k: (.12, .17, .13, .07, .004)[round(k * 4)], 6); done("TALON")
stem("scale", ((0, 0, 0), (0, .15, 0), (.03, 1.2, .04), (0, 2.6, -.03)), lambda k: (.17, .26, .19, .25)[round(k * 3)], 7)
part = 1
for i in range(16): a = i * 2.4; o = V(math.cos(a), 0, math.sin(a)); blade("small", V(0, 1.7 + .055 * i, 0) + o * .2, o * .5 + V(0, -1, 0), np.cross(V(0, 1, 0), o), .75, .19, .06)
done("SHANK")
spike((0, 0, 0), .16, (.1, 1, .05), .42, .26, 5); done("SHARD")

# ------------------------------------------------------------------ the dead tree, 6 high: a crooked trunk that forks, eight dry branches with twigs like fingers, claw roots; the places of the pairs of eyes go into the table at the end
R = np.random.RandomState(11); EYES = []; bark = lambda k: WHITE * (.80 + .35 * k)
TRUNK = [V(*p) for p in ((0, -.1, 0), (.06, .45, .04), (-.10, 1.05, .10), (.16, 1.7, -.02), (.02, 2.35, -.16), (.30, 3.05, -.05), (.16, 3.7, .10), (.42, 4.4, .04))]
stem("bark", TRUNK, lambda k: (.42, .29, .25, .235, .20, .17, .13, .09)[round(k * 7)], 6, 0, bark)
for i in range(6): a = tau * (i + .3 * R.rand()) / 6; o = V(math.cos(a), 0, math.sin(a)); l = .8 + .5 * R.rand(); stem("bark", (o * .16 + V(0, .42, 0), o * .42 + V(0, .15, 0), o * l * .75 + V(-.12 * o[2], .10, .12 * o[0]), o * l + V(0, -.08, 0)), lambda k: .14 * (1 - .75 * k), 4, 40 * i, bark)
part = 1
def crooked(p, d, l, k, wild, lift):
    pts = [V(p)]; d = unit(V(d))
    for i in range(k): d = unit(d + (R.rand(3) - .5) * wild + V(0, lift, 0) * (1 if i % 2 else -.5)); pts.append(pts[-1] + d * l / k)
    return pts, d
B = ((2, 200, 1.55, .25, .15), (3, 20, 2.3, .45, .09), (4, 140, 2.2, .5, .09), (4, 285, 1.9, .35, .08), (5, 75, 1.9, .75, .10), (5, 215, 2.1, .8, .10), (6, 330, 1.7, .9, .12), (7, 110, 1.6, 1.5, .10), (7, 270, 1.5, 1.8, .10))
for b, (j, g, l, up, lift) in enumerate(B):
    g = math.radians(g); d = V(math.cos(g), up, math.sin(g)); p, d1 = crooked(TRUNK[j], d, l, 4, .75, lift); r0 = .115 - .008 * b; stem("bark", p, lambda k: r0 * (1 - .82 * k), 4, 31 * b, bark)
    for i in (1, 2, 3):
        for s in (1, -1) if i > 1 else (1,): q, _ = crooked(p[i], unit(p[i + 1] - p[i]) + (R.rand(3) - .5) * 1.5 + V(0, .5, 0), .55 + .35 * R.rand(), 2, .9, .1); stem("twig", q, lambda k: .040 * (1 - .85 * k), 3, 17 * b + i, bark, MATTE if s > 0 else FINE)
    m = mix(p[2], p[3], .35) if b % 3 else p[2]; EYES.append(m + V(0, r0 * .75 + .10, 0))
    if b in (1, 2, 5): EYES.append(mix(p[3], p[4], .6) + V(0, .14, 0))
EYES.append(TRUNK[3] + V(.0, .1, -.22)); done("TREE")

# ------------------------------------------------------------------ into Blender: one object each with its unwrapping, the shade of joints and corners baked, the scene saved
bpy.ops.wm.read_factory_settings(use_empty=True)
mat = bpy.data.materials.new("ravenshot kit"); mat.use_nodes = True; nt = mat.node_tree; bs = nt.nodes["Principled BSDF"]; at = nt.nodes.new("ShaderNodeVertexColor"); at.layer_name = "Col"; mx = nt.nodes.new("ShaderNodeMix"); mx.data_type = "RGBA"; mx.blend_type = "MULTIPLY"; mx.inputs[0].default_value = 1
im = nt.nodes.new("ShaderNodeTexImage"); im.image = bpy.data.images.load(os.path.abspath(sys.argv[2])); im.interpolation = "Closest"; im.image.pack(); nt.links.new(im.outputs["Color"], mx.inputs[7]); nt.links.new(im.outputs["Alpha"], bs.inputs["Alpha"]); nt.links.new(at.outputs["Color"], mx.inputs[6]); nt.links.new(mx.outputs[2], bs.inputs["Base Color"])
golden = [unit(V(math.cos(i * 2.39996) * math.sqrt(1 - ((i + .5) / 40) ** 2), math.sin(i * 2.39996) * math.sqrt(1 - ((i + .5) / 40) ** 2), (i + .5) / 40)) for i in range(40)]
for m_, (name, faces) in enumerate(MODELS.items()):
    solid = [f for f in faces if f[4] & 7 != LEAF]; tree = BVHTree.FromPolygons([Vector(p) for f in solid for p in f[0]], [[4 * i + k for k in range(4)] for i in range(len(solid))]) if solid else None; far = {"TREE": .5, "COIN": .10, "RAVEN": .08}.get(name, .14); o = []
    for p, uv, c, prt, kind in faces:
        n = unit(np.cross(p[2] - p[0], p[3] - p[1])); mid = sum(p) / 4; shade = []
        for x, col in zip(p, c):
            if tree is None or kind & 7 in (LEAF, GEM): shade.append(col); continue
            t = unit(np.cross(n, V(.31, .87, .39))); b = np.cross(n, t); at_ = x + (mid - x) * .15 + n * .012; hit = 0
            for g in golden: h = tree.ray_cast(Vector(at_), Vector(t * g[0] + b * g[1] + n * g[2]), far); hit += (1 - h[3] / far) if h[0] is not None else 0
            shade.append(col * mix(1, .55, min(1, 1.6 * hit / len(golden))))
        o.append((p, uv, shade, prt, kind))
    MODELS[name] = o; me = bpy.data.meshes.new(name); me.from_pydata([(x[0], -x[2], x[1]) for f in o for x in f[0]], [], [[4 * i + k for k in range(4)] for i in range(len(o))]); uvl = me.uv_layers.new(name="UVMap"); cl = me.color_attributes.new("Col", "FLOAT_COLOR", "CORNER")
    for i, f in enumerate(o):
        for k in range(4): uvl.data[4 * i + k].uv = (f[1][k][0] / 256, 1 - f[1][k][1] / 256); cl.data[4 * i + k].color = (*f[2][k], 1)
    me.materials.append(mat); ob = bpy.data.objects.new(name, me); bpy.context.collection.objects.link(ob); ob.location.x = 3 * m_; print(name, len(o), "faces", flush=True)
bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, "kit.blend"))
def text(faces):
    # the picture's place is stored as a 16-bit number: 16 = one pixel of 256, so the sheet may repeat up to 8 times
    a = b"".join(struct.pack(">12h8h", *(int(round(v * 2000)) for x in f[0] for v in x), *(int(round(v * 16)) for x in f[1] for v in x)) + bytes(int(round(255 * min(1, max(0, v)))) for x in f[2] for v in x) + bytes((f[3], f[4])) for f in faces); return base64.b64encode(gzip.compress(a, 9, mtime=0)).decode()
L = ["package com.newuniverse.nusmp.vfx.client.follower.magic;", "", "/** The solid things of Ravenshot, modelled in Blender: docs/owner/art/follower_rework/ravenshot/kit/kit.py writes this file. Drawn by {@link Props#thing}. */", "final class RavenshotModels {", "    private RavenshotModels() {}", "",
     "    /** Where the pairs of eyes sit on the tree: x, y, z each. */", "    static final float[] EYES = {" + ", ".join(f"{v:.3f}f" for e in EYES for v in e) + "};"]
for name, faces in MODELS.items(): s = text(faces); L.append(f"    static final Props.Model {name} = Props.read({len(faces)}, {max(f[3] for f in faces) + 1},\n            " + "\n            + ".join(f'"{s[i:i + 230]}"' for i in range(0, len(s), 230)) + ");")
open(sys.argv[1], "w", encoding="utf8").write("\n".join(L) + "\n}\n")
