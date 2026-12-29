"""Models the three great props in Blender: the throne sword of Sword Rain, the rose column of the Palace Garden, the bookcase of the Pyre. Lays them out on textures/particle/magic_props.png, bakes the soft shade of corners and joints
into the corners' colours, saves props.blend beside this file and writes the meshes into PropModels.java (drawn by Props.java).
  <python with bpy> props.py <PropModels.java to write> <file with PROP_AT and PROP_BOOKS: magic_textures.py> [magic_props.png]
Blocks. sword: y 0 = its point, up to the grip. column: y 0 = the ground. case: y 0 = the ground, z = away from the fire, two faces alike. The corners of a face: the lower edge first (0, 1), then the upper one (2, 3), so it can be cut at any height."""
import base64, gzip, math, os, re, struct, sys
import bpy, numpy as np
from mathutils import Vector
from mathutils.bvhtree import BVHTree
HERE = os.path.dirname(os.path.abspath(__file__)); src = open(sys.argv[2], encoding="utf8").read(); AT = eval(re.search(r"^PROP_AT = (\{.*?\})", src, re.S | re.M)[1]); BOOKS = eval(re.search(r"^PROP_BOOKS = (.*?\)\)\))$", src, re.S | re.M)[1])
V = lambda *a: np.array(a[0] if len(a) == 1 else a, float); unit = lambda v: v / max(1e-9, np.linalg.norm(v)); R = np.random.RandomState(5); tau = 2 * math.pi
hexc = lambda h: V((h >> 16 & 255) / 255, (h >> 8 & 255) / 255, (h & 255) / 255); mix = lambda a, b, k: a + (b - a) * k
MATTE, METAL, GEM, GLOW, LEAF = range(5)                       # how Props.java lights a face. GLOW is drawn as light over the face under it, LEAF is a cut-out that is seen from both sides
FINE, FRONT, UNDER, INNER = 8, 16, 32, 64                       # added to the kind: small things that fade out far away; a cut-out only seen from outside; the top of a book, with the next shelf over it; the side of a case that lies on the ground when it has fallen
Q = []                                                         # corners 4x3, uv 4x2 (pixels of 128), colour 4x3, part, kind
part = 0
def quad(p, uv, col, kind=MATTE):
    c = [V(col)] * 4 if np.ndim(col[0]) == 0 else [V(x) for x in col]; Q.append(([V(x) for x in p], [tuple(map(float, x)) for x in uv], c, part, kind))
def cell(n, u0=0, v0=0, u1=1, v1=1, turn=False, flip=False):
    """the corners of a piece of the atlas for a face: low left, low right, high right, high left. turn = the picture's length runs upward"""
    x, y, w, h = AT[n]; s = 0 if w == 128 else .13; X = lambda u: x + s + (w - 2 * s) * u; Y = lambda v: y + .13 + (h - .26) * v      # a hair inside, or the neighbour shines through
    if flip: u0, u1 = u1, u0
    return [(X(u0), Y(v0)), (X(u0), Y(v1)), (X(u1), Y(v1)), (X(u1), Y(v0))] if turn else [(X(u0), Y(v1)), (X(u1), Y(v1)), (X(u1), Y(v0)), (X(u0), Y(v0))]
def box(x0, x1, y0, y1, z0, z1, faces, uv, col, kind=MATTE):
    """faces: any of x X y Y z Z. uv: a function (face, wide, high) -> four corners"""
    P = lambda x, y, z: V(x, y, z)
    F = {"Z": ((x0, y0, z1), (x1, y0, z1), (x1, y1, z1), (x0, y1, z1)), "z": ((x1, y0, z0), (x0, y0, z0), (x0, y1, z0), (x1, y1, z0)), "X": ((x1, y0, z1), (x1, y0, z0), (x1, y1, z0), (x1, y1, z1)), "x": ((x0, y0, z0), (x0, y0, z1), (x0, y1, z1), (x0, y1, z0)), "Y": ((x0, y1, z1), (x1, y1, z1), (x1, y1, z0), (x0, y1, z0)), "y": ((x0, y0, z0), (x1, y0, z0), (x1, y0, z1), (x0, y0, z1))}
    for f in faces: p = [V(*c) for c in F[f]]; quad(p, uv(f, np.linalg.norm(p[1] - p[0]), np.linalg.norm(p[3] - p[0])), col, kind)
def hoop(n, rows, uv, col, kind=MATTE, turn=.5, sx=1., sz=1.):
    """a turned piece of n sides through (radius, height) rows"""
    for (r0, y0), (r1, y1), i in zip(rows, rows[1:], range(99)):
        for k in range(n):
            a, b = tau * (k + turn) / n, tau * (k + 1 + turn) / n; q = lambda g, r, y: V(math.cos(g) * r * sx, y, -math.sin(g) * r * sz); quad([q(a, r0, y0), q(b, r0, y0), q(b, r1, y1), q(a, r1, y1)], uv(i, k), col[i] if isinstance(col, list) else col, kind)
def tube(rows, uv, col, kind=MATTE):
    """a square bar through (middle, up, half height, half depth) rows, from left to right; every corner is shared, so it has no gaps"""
    C = lambda r, u, z: r[0] + r[1] * r[2] * u + V(0, 0, r[3] * z)
    for i, (p, q) in enumerate(zip(rows, rows[1:])):
        for u0, z0, u1, z1, k in ((-1, 1, 1, 1, 0), (1, -1, -1, -1, 1), (1, 1, 1, -1, 2), (-1, -1, -1, 1, 3)):
            if k == 1: f = [C(q, -1, -1), C(p, -1, -1), C(p, 1, -1), C(q, 1, -1)]
            else: f = [C(p, u0, z0), C(q, u0, z0), C(q, u1, z1), C(p, u1, z1)]
            quad(f, uv(i, k), col, kind)
def spike(c, r, y0, y1, uv, cols, kind=GEM, n=4, turn=0., sz=1., low=None, under=0):
    """a cut stone: n faces up to a point, and n down to one (low)"""
    for i in range(n):
        a, b = tau * (i + turn) / n, tau * (i + 1 + turn) / n; q = lambda g: V(c[0] + math.cos(g) * r, y0, c[1] - math.sin(g) * r * sz); t = V(c[0], y1, c[1]); quad([q(a), q(b), t, t], uv, [cols[1]] * 2 + [cols[2]] * 2, kind)
        if low is not None: f = V(c[0], low, c[1]); quad([f, f, q(b), q(a)], [uv[3], uv[2], uv[1], uv[0]], [cols[0]] * 2 + [cols[1]] * 2, kind + under)
def boss(c, w, h, s, out, uv, cols, kind):
    """a stone or petal that stands out of a flat side: four faces to a point in front (s = 1 looks along +z)"""
    p = [V(c[0], c[1] - h, c[2]), V(c[0] + w * s, c[1], c[2]), V(c[0], c[1] + h, c[2]), V(c[0] - w * s, c[1], c[2])]; t = V(c[0], c[1], c[2] + out * s)
    for i in range(4): quad([p[i], p[(i + 1) % 4], t, t], uv, [cols[i], cols[i], V(1, .5, .5), V(1, .5, .5)] if kind & 7 == GEM else cols[i], kind)
WHITE = V(1, 1, 1); STONE = [cell("gem", *x)[0] for x in ((.05, 0, 1, .95), (.95, 0, 1, .95), (.5, 0, 1, .1), (.5, 0, 1, .1))]
MODELS = {}
def done(name): MODELS[name] = list(Q); Q.clear()

# ------------------------------------------------------------------ the throne sword, 5.2 long and slim: a flat with a dark fuller and his signs in it, ground bevels, a crown for a guard, a wound grip, a ruby
STEEL, EDGE, RUNE, GOLD, OLD, HIDE, RUBY = map(hexc, (0xC4CAD8, 0xF4F7FF, 0xE01020, 0xFFC552, 0xD08A2E, 0x8A2434, 0xF01A30))
B = ((0., 0., 0., 0.), (.30, .045, .105, .036), (.83, .110, .190, .062), (3.86, .125, .228, .078))                              # height, half width of the flat, half width with the edges, half thickness
for (y0, f0, w0, t0), (y1, f1, w1, t1) in zip(B, B[1:]):
    u0, u1 = 128 * (1 - y0 / 3.95), 128 * (1 - y1 / 3.95)
    for s in (1, -1):
        k0, k1 = f0 / .125, f1 / .125; quad([V(-f0 * s, y0, t0 * s), V(f0 * s, y0, t0 * s), V(f1 * s, y1, t1 * s), V(-f1 * s, y1, t1 * s)], [(u0, 5 - 4.87 * k0), (u0, 5 + 4.87 * k0), (u1, 5 + 4.87 * k1), (u1, 5 - 4.87 * k1)], WHITE, METAL)
        for e in (1, -1):
            p = [V(e * f0, y0, t0 * s), V(e * w0, y0, 0), V(e * w1, y1, 0), V(e * f1, y1, t1 * s)]; uv = [(u0, 10.1), (u0, 13.9), (u1, 13.9), (u1, 10.1)]; q = [STEEL * .92, EDGE, EDGE, STEEL * .86]
            if e * s < 0: p, uv, q = ([x[i] for i in (1, 0, 3, 2)] for x in (p, uv, q))
            quad(p, uv, q, METAL)
for s in (1, -1): y0, y1 = .95, 3.80; U = lambda y: 128 * (1 - y / 3.95); quad([V(-.078 * s, y0, .076 * s), V(.078 * s, y0, .076 * s), V(.0875 * s, y1, .087 * s), V(-.0875 * s, y1, .087 * s)], [(U(y0), 14.1), (U(y0), 20.9), (U(y1), 20.9), (U(y1), 14.1)], RUNE, GLOW)
# the guard: one bar that bends up at its ends and runs out into two points
part = 1; ARM = ((.27, 3.90, .115, .150), (.50, 3.97, .085, .110), (.67, 4.13, .062, .078), (.79, 4.36, .040, .050), (.84, 4.68, 0., 0.)); half = [V(x, y, 0) for x, y, _, _ in ARM]; rows = []
for i, (x, y, h, d) in enumerate(ARM): g = unit((half[i + 1] if i + 1 < len(half) else half[i]) - (half[i - 1] if i else V(0, 3.90, 0))); rows.append((half[i], V(-g[1], g[0], 0) if i else V(0, 1, 0), h, d))
rows = [(V(-c[0], c[1], 0), V(-n[0], n[1], 0), h, d) for c, n, h, d in rows[::-1]] + rows; seg = [np.linalg.norm(a[0] - b[0]) / .8 for a, b in zip(rows, rows[1:])]
tube(rows, lambda i, k: cell("gold", .5 - seg[i] / 2, 0, .5 + seg[i] / 2, 1, flip=k == 1), GOLD, METAL)
# his crown on it: a band with rubies, three lilies in front and behind, one at each side; the middle one has a body
for s in (1, -1):
    z = .175; Z = lambda x, y, d: V(x * s, y, d * s); quad([Z(-.31, 3.96, z), Z(.31, 3.96, z), Z(.31, 4.11, z), Z(-.31, 4.11, z)], cell("crest", 0, .69, 1, 1), WHITE, METAL); quad([Z(-.31, 4.11, z), Z(.31, 4.11, z), Z(.33, 4.41, z + .035), Z(-.33, 4.41, z + .035)], cell("crest", 0, 0, 1, .69), WHITE, LEAF)
    X = lambda q, y, d: V(d * s, y, -q * s); quad([X(-z, 3.96, .31), X(z, 3.96, .31), X(z, 4.11, .31), X(-z, 4.11, .31)], cell("crest", .167, .69, .833, 1), WHITE, METAL); quad([X(-.105, 4.11, .31), X(.105, 4.11, .31), X(.105, 4.41, .34), X(-.105, 4.41, .34)], cell("crest", 0, 0, .333, .69), WHITE, LEAF + FINE)
    boss((0, 4.27, (z + .018) * s), .042, .105, s, .055, cell("gold", .02, .8, .1, .95), [OLD, GOLD, V(1, .92, .6), OLD * .85] if s > 0 else [OLD, OLD * .85, V(1, .92, .6), GOLD], METAL + FINE)
    quad([Z(-.125, 3.44, .096), Z(.125, 3.44, .096), Z(.125, 3.80, .150), Z(-.125, 3.80, .150)], cell("lily", 0, 1, 1, 0), WHITE, LEAF + FRONT); boss((0, 3.87, .150 * s), .075, .085, s, .06, STONE, [RUBY * .7, RUBY, V(1, .45, .45), RUBY], GEM + FINE)
part = 2; hoop(6, ((.080, 4.0), (.100, 4.45), (.078, 4.83)), lambda i, k: cell("grip", (k % 2) * .5, 0, (k % 2) * .5 + .5, 1), [HIDE, mix(HIDE, V(.2, .05, .1), .3)], MATTE, sz=.9)
hoop(6, ((.080, 4.83), (.135, 4.90), (.115, 4.96)), lambda i, k: cell("gold", .16 * k, .68 * i, .16 * k + .16, .32 + .68 * i), [GOLD, OLD], METAL, sz=.9)
spike((0, 0), .165, 5.09, 5.33, STONE, (RUBY * .45, RUBY, V(1, .55, .5)), n=6, sz=.85, low=4.72)      # the ruby, held by the gold cup
done("sword"); part = 0

# ------------------------------------------------------------------ the rose column, 6.4 high and her crown on it
MARBLE, WARM, SHADE, PINK, ROSE, DEEP = map(hexc, (0xFFFBF8, 0xF8E8E4, 0xD8C2C4, 0xFFB0C8, 0xF0608C, 0xB02858)); GILT = hexc(0xFFDC8C); OLDG = hexc(0xE6B060)
box(-.64, .64, 0, .17, -.64, .64, "xXzZY", lambda f, w, h: cell("marble", 0, .2, 1, .7) if f != "Y" else cell("marble"), MARBLE)
hoop(8, ((.60, .17), (.52, .45)), lambda i, k: cell("egg", 0, 0, 2 / 3, 1), MARBLE); c = [V(math.cos(tau * (k + .5) / 8) * .52, .45, -math.sin(tau * (k + .5) / 8) * .52) for k in range(8)]
for i in (0, 1, 2): quad([c[i], c[i + 1], c[6 - i], c[(7 - i) % 8]][::1], cell("marble"), WARM)          # its round top
# the shaft: eight round flutes that are really cut in, sharp edges between them, slimmer to the top
S = [(.425, .45), (.352, 5.40)]; part = 1; DEEPER = .84
def flute(lift, v, col, kind, only=range(8)):
    for i, ((r0, y0), (r1, y1)) in enumerate(zip(S, S[1:])):
        for k in only:
            for h in (0, 1):
                a, b = tau * (k + .5 * h) / 8, tau * (k + .5 * h + .5) / 8; q = lambda g, r, y, e: V(math.cos(g) * (r * e + lift), y, -math.sin(g) * (r * e + lift)); e0, e1 = (1, DEEPER) if h == 0 else (DEEPER, 1); v0, v1 = v[0] + (v[1] - v[0]) * h / 2, v[0] + (v[1] - v[0]) * (h + 1) / 2; u = [27 * y + 41 * k for y in (y0, y1)]
                quad([q(a, r0, y0, e0), q(b, r0, y0, e1), q(b, r1, y1, e1), q(a, r1, y1, e0)], [(u[0], v0), (u[0], v1), (u[1], v1), (u[1], v0)], col(y0, y1), kind)
flute(0, (21.1, 25.9), lambda y0, y1: MARBLE, MATTE); flute(.012, (31.1, 37.9), lambda y0, y1: WHITE, LEAF + FRONT, (1, 5))
part = 2; hoop(8, ((.33, 5.33), (.42, 5.47)), lambda i, k: cell("gold", .25 * (k % 4), .75, .25 * (k % 4) + .25, 1), GILT, METAL); hoop(8, ((.36, 5.46), (.44, 6.14)), lambda i, k: cell("marble", (k % 3) / 3, 0, (k % 3) / 3 + .33, 1), [[SHADE * .8, SHADE * .8, SHADE, SHADE]])
def leaf(a, steps, fine_from=9):
    """a leaf of the capital, bent outward through (radius, height, half width, how far along the picture) steps"""
    o, w = V(math.cos(a), 0, -math.sin(a)), V(-math.sin(a), 0, -math.cos(a)); at = lambda r, y, x: o * r + w * x + V(0, y, 0)
    for n_, ((r0, y0, w0, v0), (r1, y1, w1, v1)) in enumerate(zip(steps, steps[1:])): p = [at(r0, y0, -w0), at(r0, y0, w0), at(r1, y1, w1), at(r1, y1, -w1)]; quad(p, cell("leaf", 0, 1 - v1, 1, 1 - v0), [mix(WARM, WHITE, v) for v in (v0, v0, v1, v1)], LEAF + (FINE if n_ >= fine_from else 0))
for k in range(8): leaf(tau * (k + .5) / 8, ((.40, 5.46, .155, 0), (.45, 5.75, .155, .72), (.55, 5.80, .155, 1.)), 1)          # the lower ring of leaves
for k in range(4): leaf(tau * (k + .5) / 4, ((.41, 5.60, .21, 0), (.50, 5.92, .21, .60), (.68, 6.11, .21, .86), (.74, 6.01, .21, 1.)), 1)          # four great ones carry the corners of the plate
box(-.62, .62, 6.14, 6.36, -.62, .62, "xXzZYy", lambda f, w, h: [(24 * x, y) for x, y in zip((0, 1, 1, 0), (127.87, 127.87, 124.13, 124.13))] if f in "xXzZ" else cell("marble"), MARBLE)
part = 3; hoop(8, ((.50, 6.36), (.535, 6.58)), lambda i, k: cell("crest", 0, .69, .5, 1), WHITE, METAL, 0)
for k in range(8):                                             # her crown: four great lilies over the corners, four small ones between them
    a = tau * (k + .5) / 8; big = k % 2 == 0; o, w = V(math.cos(a), 0, -math.sin(a)), V(-math.sin(a), 0, -math.cos(a)); h = 1.05 if big else .62; x = .34 if big else .215; at = lambda r, y, q: o * r + w * q + V(0, y, 0); r = .505; c = V(1, .93, .80)
    if big: quad([at(r, 6.56, -x), at(r, 6.56, x), at(r + .15, 6.56 + h * .55, x), at(r + .15, 6.56 + h * .55, -x)], cell("lily", 0, .45, 1, 1), c, LEAF); quad([at(r + .15, 6.56 + h * .55, -x), at(r + .15, 6.56 + h * .55, x), at(r + .12, 6.56 + h, x), at(r + .12, 6.56 + h, -x)], cell("lily", 0, 0, 1, .45), WHITE, LEAF)
    else: quad([at(r, 6.56, -x), at(r, 6.56, x), at(r + .09, 6.56 + h, x), at(r + .09, 6.56 + h, -x)], cell("lily"), c, LEAF)
spike((0, 0), .27, 6.97, 8.17, STONE, (DEEP, ROSE, PINK), low=6.44, under=FINE)             # a rose jewel stands in it
part = 4; N = 16; rad = lambda y: float(np.interp(y, [y for _, y in S], [r for r, _ in S])); pt = lambda j, h: (lambda a, y: V(math.cos(a) * (rad(y) + .02), y + h, -math.sin(a) * (rad(y) + .02)))(tau * j / 8, .66 + 4.4 * j / N)
for j in range(N): u = 13 * j; quad([pt(j, -.17), pt(j + 1, -.17), pt(j + 1, .17), pt(j, .17)], [(u, 47.9), (u + 13, 47.9), (u + 13, 38.1), (u, 38.1)], WHITE, LEAF + FRONT)          # the vine winds up from edge to edge of the flutes, in one piece
for n_, j in enumerate((1.5, 4.5, 7.5, 10.5, 13.0, 15.5)):                          # its roses: a dark outer ring of petals, a lighter heart that stands out
    a = tau * j / 8; y = .66 + 4.4 * j / N; o, w = unit(V(math.cos(a), .25, -math.sin(a))), V(-math.sin(a), 0, -math.cos(a)); up = np.cross(w, o); up = up if up[1] > 0 else -up; b = .21 if n_ % 3 == 0 else .17
    for d, z, c0, c1, turn in ((.05, 1., DEEP, ROSE, 0.), (.11, .62, ROSE, PINK, .7)):
        c = V(math.cos(a) * (rad(y) * .97 + d), y, -math.sin(a) * (rad(y) * .97 + d)); x_, y_ = w * math.cos(turn) + up * math.sin(turn), up * math.cos(turn) - w * math.sin(turn); quad([c - x_ * b * z - y_ * b * z, c + x_ * b * z - y_ * b * z, c + x_ * b * z + y_ * b * z, c - x_ * b * z + y_ * b * z], cell("rose"), [c0, c0, c1, c1], LEAF + FRONT + (FINE if d > .1 else 0))
done("column"); part = 0

# ------------------------------------------------------------------ the bookcase, 3.5 wide and 4.2 high: carved sides, a plinth, four shelves of books on either side of a back board, a cornice with teeth, a pediment with the seal of the burning book
OAK, DARK, LIGHT, PAGE = map(hexc, (0xA8703E, 0x6E4226, 0xCB9256, 0xEAD6A8)); BIND = list(map(hexc, (0x9E2A34, 0x5C3C74, 0x2F6654, 0xA87434, 0x33508A, 0x7C3626, 0x56663A)))
def wood(f, w, h):
    s = R.randint(0, 128); hi = h > w; n = 28 * max(w, h); k = min(1., min(w, h) / .42); r = .5 if k <= .5 and R.rand() < .5 else 0
    return cell("wood", s / 128, r, (s + n) / 128, r + k, turn=hi)
def ember(p):
    """the glowing cracks over a face that is there already"""
    q, uv, c, _, kind = Q[p]; n = unit(np.cross(q[1] - q[0], q[3] - q[0])); w, h = np.linalg.norm(q[1] - q[0]), np.linalg.norm(q[3] - q[0]); s = R.randint(0, 128); hi = h > w; quad([x + n * .012 for x in q], cell("ember", s / 128, 0, (s + 22 * max(w, h)) / 128, min(1, min(w, h) / .36), turn=hi), V(1, .40, .07), GLOW + (kind & INNER))
def inner(n):                                                  # the last n faces: those that look to the fire
    for i in range(len(Q) - n, len(Q)):
        p, uv, c, prt, kind = Q[i]
        if np.cross(p[1] - p[0], p[2] - p[1])[2] < -1e-9 and abs(unit(np.cross(p[1] - p[0], p[2] - p[1]))[2]) > .9: Q[i] = (p, uv, c, prt, kind | INNER)
for s in (1, -1):                                              # the sides, each in two lengths with a carved door
    for y0, y1 in ((.0, 2.05), (2.05, 3.98)):
        part += 1; x0, x1 = (1.46, 1.74) if s > 0 else (-1.74, -1.46); out, inn = ("X", "x") if s > 0 else ("x", "X")
        box(x0, x1, y0, y1, -.40, .40, "zZ", wood, LIGHT); ember(-1); ember(-3); box(x0, x1, y0, y1, -.40, .40, inn, wood, DARK); box(x0, x1, y0, y1, -.40, .40, out, lambda f, w, h: cell("panel", turn=True), LIGHT); ember(-1)
part += 1; box(-1.46, 1.46, .3, 3.98, -.02, .02, "zZ", lambda f, w, h: cell("wood", 0, 0, .66, 1), DARK * .55)
part += 1
for j in range(2): box(-1.80 + 1.8 * j, 1.8 * j, 0, .34, -.46, .46, "zZ", lambda f, w, h: cell("cornice", 0, 1, 1, 0), OAK)
box(-1.80, 1.80, 0, .34, -.46, .46, "xX", lambda f, w, h: cell("cornice", 0, 1, .5, 0), OAK); box(-1.80, 1.80, 0, .34, -.46, .46, "Y", wood, OAK)
SHELF = (.34, 1.26, 2.16, 3.08)
for y in SHELF[1:]: part += 1; box(-1.46, 1.46, y - .10, y, -.38, .38, "zZ", wood, LIGHT); ember(-1); ember(-3); box(-1.46, 1.46, y - .10, y, -.38, .38, "Yy", wood, DARK)
part += 1; box(-1.82, 1.82, 3.94, 4.10, -.47, .47, "zZxXy", wood, LIGHT)
for j in range(2): box(-1.94 + 1.94 * j, 1.94 * j, 4.10, 4.36, -.56, .56, "zZ", lambda f, w, h: cell("cornice"), OAK)
box(-1.94, 1.94, 4.10, 4.36, -.56, .56, "xX", lambda f, w, h: cell("cornice", 0, 0, .5, 1), OAK); box(-1.94, 1.94, 4.10, 4.36, -.56, .56, "Yy", wood, OAK); ember(-2)
part += 1; SEALY = (4.36, 5.08)                                 # the pediment: two rising wings with a carved wave, the seal in the middle under a small roof, a gilded flower on either end
for s in (1, -1):
    for z in (.13, -.13):
        P = lambda x, y: V(x * s, y, z); f = lambda p: p if (z > 0) == (s > 0) else [p[i] for i in (1, 0, 3, 2)]
        quad(f([P(.44, 4.36), P(1.50, 4.36), P(1.50, 4.38), P(.44, 4.74)]), f([(0, 59.9), (30, 59.9), (30, 59.4), (0, 50)]), OAK); quad(f([P(.44, 4.74), P(1.50, 4.38), P(1.50, 4.60), P(.44, 4.96)]), f([(0, 127.9), (32, 127.9), (32, 124.1), (0, 124.1)]), LIGHT)
    p = [V(.44 * s, 4.96, .13), V(1.50 * s, 4.60, .13), V(1.50 * s, 4.60, -.13), V(.44 * s, 4.96, -.13)]; quad(p if s > 0 else [p[i] for i in (1, 0, 3, 2)], wood("Y", 1.1, .26), LIGHT)
    box(min(1.50 * s, 1.80 * s), max(1.50 * s, 1.80 * s), 4.36, 4.66, -.15, .15, "xXzZY", lambda f, w, h: cell("cornice", 0, 0, .25, 1), LIGHT); spike((1.65 * s, 0), .13, 4.80, 5.16, cell("gold", .02, .7, .12, 1), (OLD, GOLD, V(1, .93, .62)), METAL, low=4.62)
box(-.47, .47, *SEALY, -.19, .19, "zZ", lambda f, w, h: cell("seal"), WHITE); box(-.47, .47, *SEALY, -.19, .19, "xX", wood, OAK); box(-.56, .56, 5.08, 5.18, -.25, .25, "zZxXYy", wood, LIGHT)
px, py = 2.92 / 128, .76 / 30; part += 1; first = part
for s in (1, -1):
    for r, y in enumerate(SHELF):
        row = (r + (0 if s > 0 else 2)) % 4; X0, Yb = 64 * (row % 2), 68 + 15 * (row // 2) + 15; x = 0; P = lambda X, Y, Z: V((X * px - 1.46) * s, y + .002 + Y * py, Z * s); sizes = [(sum(w), h) for w, h, _, _ in BOOKS[row]]; deep = [(.0, .06, .025, .09, .04, .0, .05)[(n_ + r) % 7] for n_ in range(len(sizes))]
        def volume(x0, x1, y0, y1, d, c, left, right, top):
            """some volumes in one block: their backs from the picture, the pages above, the covers at the sides where they stand free"""
            z = .36 - d; e = .06; quad([P(x0, y0, z), P(x1, y0, z), P(x1, y1, z), P(x0, y1, z)], [(X0 + x0 / 2 + e, Yb - y0 / 2 - e), (X0 + x1 / 2 - e, Yb - y0 / 2 - e), (X0 + x1 / 2 - e, Yb - y1 / 2 + e), (X0 + x0 / 2 + e, Yb - y1 / 2 + e)], [WHITE * .78] * 2 + [WHITE] * 2)
            if top: quad([P(x0, y1, z), P(x1, y1, z), P(x1, y1, .03), P(x0, y1, .03)], cell("paper"), PAGE, UNDER + FINE)
            if left: quad([P(x0, y0, .03), P(x0, y0, z), P(x0, y1, z), P(x0, y1, .03)], cell("plain"), c * .75, FINE)
            if right: quad([P(x1, y0, z), P(x1, y0, .03), P(x1, y1, .03), P(x1, y1, z)], cell("plain"), c * .75, FINE)
        for n_, (ws, h, c, how) in enumerate(BOOKS[row]):
            w = sum(ws); part = first + r * 4 + min(3, x * 4 // 128) + (16 if s < 0 else 0)          # they burn in armfuls
            free = lambda n: not 0 <= n < len(sizes) or sizes[n][1] < h - 2 or deep[n] > deep[n_] + .02 or BOOKS[row][n][3] < 0
            if h and how < 0:
                k = max(2, round(h / 5.5)); e = np.linspace(0, h, k + 1).astype(int)
                for j in range(k): volume(x + (0, 1, 3)[j % 3], x + w - (0, 2, 1)[j % 3], e[j], e[j + 1], .02 + .05 * (j % 2), BIND[(c + 2 * j) % 7], True, True, True)
            elif h: volume(x, x + w, 0, h, deep[n_], BIND[c], free(n_ - 1), free(n_ + 1), True)
            x += w
inner(len(Q))
done("case")

# ------------------------------------------------------------------ into Blender: one object each with its unwrapping, the shade of joints and corners baked, the scene saved
bpy.ops.wm.read_factory_settings(use_empty=True)
mat = bpy.data.materials.new("props"); mat.use_nodes = True; nt = mat.node_tree; bs = nt.nodes["Principled BSDF"]; at = nt.nodes.new("ShaderNodeVertexColor"); at.layer_name = "Col"; mx = nt.nodes.new("ShaderNodeMix"); mx.data_type = "RGBA"; mx.blend_type = "MULTIPLY"; mx.inputs[0].default_value = 1
if len(sys.argv) > 3: im = nt.nodes.new("ShaderNodeTexImage"); im.image = bpy.data.images.load(os.path.abspath(sys.argv[3])); im.interpolation = "Closest"; im.image.pack(); nt.links.new(im.outputs["Color"], mx.inputs[7]); nt.links.new(im.outputs["Alpha"], bs.inputs["Alpha"])
nt.links.new(at.outputs["Color"], mx.inputs[6]); nt.links.new(mx.outputs[2], bs.inputs["Base Color"])
golden = [unit(V(math.cos(i * 2.39996) * math.sqrt(1 - ((i + .5) / 48) ** 2), math.sin(i * 2.39996) * math.sqrt(1 - ((i + .5) / 48) ** 2), (i + .5) / 48)) for i in range(48)]
out = []
for m_, (name, faces) in enumerate(MODELS.items()):
    body = [f for f in faces if f[4] & 7 not in (GLOW, LEAF)]; tree = BVHTree.FromPolygons([Vector(p) for f in body for p in f[0]], [[4 * i + k for k in range(4)] for i in range(len(body))]); far = {"sword": .16, "column": .40, "case": .55}[name]; low = {"sword": .62, "column": .66, "case": .42}[name]; done_ = []
    for p, uv, c, prt, kind in faces:
        n = unit(np.cross(p[2] - p[0], p[3] - p[1])); mid = sum(p) / 4; shade = []
        for x, col in zip(p, c):
            if kind & 7 == GLOW: shade.append(col); continue
            t = unit(np.cross(n, V(.31, .87, .39))); b = np.cross(n, t); at_ = x + (mid - x) * .12 + n * .012; hit = 0
            for g in golden: d = t * g[0] + b * g[1] + n * g[2]; h = tree.ray_cast(Vector(at_), Vector(d), far); hit += (1 - h[3] / far) if h[0] is not None else 0
            shade.append(col * mix(1, low, min(1, 1.6 * hit / len(golden))))
        done_.append((p, uv, shade, prt, kind))
    MODELS[name] = done_
    me = bpy.data.meshes.new(name); me.from_pydata([(x[0], -x[2], x[1]) for f in done_ for x in f[0]], [], [[4 * i + k for k in range(4)] for i in range(len(done_))]); uvl = me.uv_layers.new(name="UVMap"); cl = me.color_attributes.new("Col", "FLOAT_COLOR", "CORNER")
    for i, f in enumerate(done_):
        for k in range(4): uvl.data[4 * i + k].uv = (f[1][k][0] / 128, 1 - f[1][k][1] / 128); cl.data[4 * i + k].color = (*f[2][k], 1)
    me.materials.append(mat); ob = bpy.data.objects.new(name, me); bpy.context.collection.objects.link(ob); ob.location.x = 4 * m_; print(name, len(done_), "faces", flush=True)
bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, "props.blend"))
# ------------------------------------------------------------------ into the class: per face 12 places (1/2000 block), 8 of the picture (1/32 pixel), 4 colours, part, kind
def text(faces):
    a = b"".join(struct.pack(">12h8h", *(int(round(v * 2000)) for x in f[0] for v in x), *(int(round(v * 32)) for x in f[1] for v in x)) + bytes(int(round(255 * min(1, max(0, v)))) for x in f[2] for v in x) + bytes((f[3], f[4])) for f in faces); return base64.b64encode(gzip.compress(a, 9, mtime=0)).decode()
java = open(sys.argv[1], encoding="utf8").read(); lines = []
for name, faces in MODELS.items(): s = text(faces); lines.append(f"    static final Props.Model {name.upper()} = Props.read({len(faces)}, {max(f[3] for f in faces) + 1},\n            " + "\n            + ".join(f'"{s[i:i + 230]}"' for i in range(0, len(s), 230)) + ");")
a, b = java.index("// <mesh>"), java.index("// </mesh>"); open(sys.argv[1], "w", encoding="utf8").write(java[:a] + "// <mesh>\n" + "\n".join(lines) + "\n    " + java[b:])
