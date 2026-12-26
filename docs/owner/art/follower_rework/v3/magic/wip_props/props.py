"""Models the three great props in Blender: the throne sword of Sword Rain, the rose column of the Palace Garden, the bookcase of the Pyre. Lays them out on textures/particle/magic_props.png, bakes the soft shade of corners and joints
into the corners' colours, saves props.blend beside this file and writes the meshes into PropModels.java (drawn by Props.java).
  <python with bpy> props.py <PropModels.java to write> <file with PROP_AT and PROP_ROW: magic_textures.py> [magic_props.png]
Blocks. sword: y 0 = its point, up to the grip. column: y 0 = the ground. case: y 0 = the ground, z = away from the fire, two faces alike. The corners of a face: the lower edge first (0, 1), then the upper one (2, 3), so it can be cut at any height."""
import base64, gzip, math, os, re, struct, sys
import bpy, numpy as np
from mathutils import Vector
from mathutils.bvhtree import BVHTree
HERE = os.path.dirname(os.path.abspath(__file__)); src = open(sys.argv[2], encoding="utf8").read(); AT = eval(re.search(r"^PROP_AT = (\{.*?\})", src, re.S | re.M)[1]); ROW = eval(re.search(r"^PROP_ROW = (.*)$", src, re.M)[1])
V = lambda *a: np.array(a[0] if len(a) == 1 else a, float); unit = lambda v: v / max(1e-9, np.linalg.norm(v)); R = np.random.RandomState(5); tau = 2 * math.pi
hexc = lambda h: V((h >> 16 & 255) / 255, (h >> 8 & 255) / 255, (h & 255) / 255); mix = lambda a, b, k: a + (b - a) * k
MATTE, METAL, GEM, GLOW, LEAF = range(5)                       # how Props.java lights a face. GLOW is drawn as light over the face under it, LEAF is a cut-out that is seen from both sides
FINE, FRONT, UNDER = 8, 16, 32                                            # added to the kind: small things, left out from far away; a cut-out that lies on a body and is only seen from outside; the top of a book, with the next shelf over it
Q = []                                                         # corners 4x3, uv 4x2 (pixels of 128), colour 4x3, part, kind
part = 0
def quad(p, uv, col, kind=MATTE):
    c = [V(col)] * 4 if np.ndim(col[0]) == 0 else [V(x) for x in col]; Q.append(([V(x) for x in p], [tuple(map(float, x)) for x in uv], c, part, kind))
def cell(n, u0=0, v0=0, u1=1, v1=1, turn=False, flip=False):
    """the corners of a piece of the atlas for a face: low left, low right, high right, high left. turn = the picture's length runs upward"""
    x, y, w, h = AT[n]; s = 0 if w == 128 else .25; X = lambda u: x + s + (w - 2 * s) * u; Y = lambda v: y + .25 + (h - .5) * v      # a hair inside, or the neighbour shines through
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
MODELS = {}
def done(name): MODELS[name] = list(Q); Q.clear()

# ------------------------------------------------------------------ the throne sword, 5.2 long and slim: a flat with a sunk fuller, ground bevels, a crown for a guard, a wound grip, a ruby
STEEL, EDGE, RUNE, GOLD, OLD, HIDE, RUBY = map(hexc, (0xC4CAD8, 0xF4F7FF, 0xFF0A1C, 0xFFC552, 0xD08A2E, 0x7A2030, 0xF01A30))
B = ((0., 0., 0., 0.), (.30, .045, .105, .036), (.83, .110, .190, .062), (3.86, .125, .228, .078))                              # height, half width of the flat, half width with the edges, half thickness
for (y0, f0, w0, t0), (y1, f1, w1, t1) in zip(B, B[1:]):
    u0, u1 = 1 - (y0 / 3.95), 1 - (y1 / 3.95)
    if y0 > .5: u0 = .775                                    # the fuller begins where the point ends
    elif y1 > .5: u1 = .80
    shade = [mix(EDGE, STEEL, k) for k in ((.3, .3, .6, .6) if y0 < .5 else (.6, .6, 1, 1))]
    for s in (1, -1):
        c = 5
        k0, k1 = f0 / .125, f1 / .125; quad([V(-f0 * s, y0, t0 * s), V(f0 * s, y0, t0 * s), V(f1 * s, y1, t1 * s), V(-f1 * s, y1, t1 * s)], [(128 * u0, c - 5 * k0), (128 * u0, c + 5 * k0), (128 * u1, c + 5 * k1), (128 * u1, c - 5 * k1)], shade, METAL)
        for e in (1, -1):
            p = [V(e * f0, y0, t0 * s), V(e * w0, y0, 0), V(e * w1, y1, 0), V(e * f1, y1, t1 * s)]; uv = [(128 * u0, 10), (128 * u0, 16), (128 * u1, 16), (128 * u1, 10)]; q = [STEEL * .92, EDGE, EDGE, STEEL * .86]
            if e * s < 0: p, uv, q = ([x[i] for i in (1, 0, 3, 2)] for x in (p, uv, q))
            quad(p, uv, q, METAL)
for s in (1, -1): y0, y1 = .95, 3.62; quad([V(-.05 * s, y0, .066 * s + .010 * s), V(.05 * s, y0, .066 * s + .010 * s), V(.054 * s, y1, .077 * s + .010 * s), V(-.054 * s, y1, .077 * s + .010 * s)], [(122, 16), (122, 22), (0, 22), (0, 16)], [mix(RUNE, V(1, .35, .1), .5)] * 2 + [RUNE] * 2, GLOW)
# the guard is his crown: a band with studs that bends up at its ends, lilies standing on it round the grip, a lily hanging down over the blade
part = 1; gold = lambda f, w, h: cell("gold", 0, 0, min(1, w / .8), 1) if f in "zZ" else cell("gold", 0, .75, min(1, w / .8), 1)
BAND = ((0., 3.90, .115, .150), (.27, 3.90, .115, .150), (.52, 3.98, .090, .115), (.70, 4.16, .055, .070))                      # x, middle height, half height, half depth
for (x0, y0, h0, d0), (x1, y1, h1, d1) in zip(BAND, BAND[1:]):
    for e in (1, -1):
        if x0 == 0:
            if e < 0: continue
            x0 = -x1; h0, d0 = h1, d1
        a, b = (x0, x1) if e > 0 else (-x1, -x0); (ya, ha, da), (yb, hb, db) = ((y0, h0, d0), (y1, h1, d1)) if e > 0 else ((y1, h1, d1), (y0, h0, d0)); w = abs(b - a) / .8; u = .5 - w / 2 if x0 < 0 else .05; cc = GOLD if abs(x1) < .3 else [GOLD, mix(GOLD, OLD, .35), mix(GOLD, OLD, .35), GOLD]
        for s in (1, -1):
            p = [V(a, ya - ha, da * s), V(b, yb - hb, db * s), V(b, yb + hb, db * s), V(a, ya + ha, da * s)]; p = p if s > 0 else [p[i] for i in (1, 0, 3, 2)]; quad(p, cell("gold", u, 0, u + w, 1), cc, METAL)
        quad([V(a, ya + ha, da), V(b, yb + hb, db), V(b, yb + hb, -db), V(a, ya + ha, -da)], cell("gold", u, .72, u + w, 1), GOLD, METAL); quad([V(a, ya - ha, -da), V(b, yb - hb, -db), V(b, yb - hb, db), V(a, ya - ha, da)], cell("gold", u, 0, u + w, .25), OLD, METAL)
for e in (1, -1):                                              # its two outer points: long gold leaves of four faces
    c = V(e * .70, 4.10, 0); t = V(e * .80, 4.52, 0); m = V(e * .775, 4.24, 0); ring = [V(.075, 0, 0), V(0, 0, .085), V(-.075, 0, 0), V(0, 0, -.085)]
    for i in range(4):
        a, b = ring[i], ring[(i + 1) % 4]; quad([m + b, m + a, t, t], [(33, 116), (40, 116), (36, 107), (36, 107)], [GOLD, GOLD, V(1, .95, .7), V(1, .95, .7)], METAL); quad([c + b * .55, c + a * .55, m + a, m + b], [(33, 116), (40, 116), (40, 113), (33, 113)], OLD, METAL)
for s in (1, -1): z = .158 * s; quad([V(-.30, 3.96, z), V(.30, 3.96, z), V(.30, 4.42, z * .86), V(-.30, 4.42, z * .86)], cell("crest"), [GOLD, GOLD, V(1, .93, .62), V(1, .93, .62)], LEAF); quad([V(.135, 3.40, .092 * s), V(-.135, 3.40, .092 * s), V(-.135, 3.86, .156 * s), V(.135, 3.86, .156 * s)], [(114.6, 106.4), (104.4, 106.4), (104.4, 116.6), (114.6, 116.6)], [V(1, .93, .62), V(1, .93, .62), GOLD, GOLD], LEAF)
for s in (1, -1):                                              # a ruby on the band
    c = V(0, 3.90, .155 * s); q = [V(-.075, 3.90, .15 * s), V(0, 3.82, .15 * s), V(.075, 3.90, .15 * s), V(0, 3.98, .15 * s)]; quad(q if s > 0 else q[::-1], [(88.5, 122.5), (93.5, 127.5), (98.5, 122.5), (93.5, 117.5)], RUBY, GEM); Q[-1] = ([x + V(0, 0, .02 * s) for x in Q[-1][0]], *Q[-1][1:])
part = 2; grip = lambda i, k: cell("grip", (k % 2) * .5, 0, (k % 2) * .5 + .5, 1) if i in (1, 2) else cell("gold", .2 * k % .8, 0, .2 * k % .8 + .2, .35)
hoop(6, ((.115, 3.99), (.115, 4.10)), lambda i, k: cell("gold", .16 * k, .68, .16 * k + .16, 1), GOLD, METAL, sz=.9); hoop(6, ((.080, 4.10), (.100, 4.45), (.078, 4.83)), lambda i, k: cell("grip", (k % 2) * .5, 0, (k % 2) * .5 + .5, 1), [HIDE, mix(HIDE, V(.2, .05, .1), .3)], MATTE, sz=.9)
hoop(6, ((.080, 4.83), (.135, 4.90), (.115, 4.96)), lambda i, k: cell("gold", .16 * k, .68 * i, .16 * k + .16, .32 + .68 * i), [GOLD, OLD], METAL, sz=.9)
for i in range(6):                                             # the ruby, held by the gold cup
    a, b = tau * i / 6, tau * (i + 1) / 6; q = lambda g, r, y: V(math.cos(g) * r, y, -math.sin(g) * r * .85); t = V(0, 5.33, 0); uv = [(88.6, 127.4), (98.4, 127.4), (93.5, 117.6), (93.5, 117.6)]
    quad([q(a, .165, 5.09), q(b, .165, 5.09), t, t], uv, [RUBY, RUBY, V(1, .55, .5), V(1, .55, .5)], GEM); quad([q(a, .10, 4.955), q(b, .10, 4.955), q(b, .165, 5.09), q(a, .165, 5.09)], [(89, 127), (98, 127), (98, 122), (89, 122)], [RUBY * .45] * 2 + [RUBY] * 2, GEM)
done("sword"); part = 0

# ------------------------------------------------------------------ the rose column, 6.4 high and her crown on it
MARBLE, WARM, SHADE, PINK, ROSE, DEEP, GREEN, MOSS = map(hexc, (0xFFFBFA, 0xF6E4E6, 0xC9BCD2, 0xFFB0C8, 0xF0608C, 0xB02858, 0x6FA05A, 0x3E6E48)); GILT = hexc(0xFFDC8C); OLDG = hexc(0xE6B060)
m1 = lambda f, w, h: cell("marble", 0, 0, 1, min(1, h * 2.2)) if f != "Y" else cell("marble")
box(-.64, .64, 0, .17, -.64, .64, "xXzZY", lambda f, w, h: cell("marble", 0, .2, 1, .7) if f != "Y" else cell("marble"), MARBLE); hoop(8, ((.60, .17), (.60, .25)), lambda i, k: cell("gold", .24 * (k % 4), .0, .24 * (k % 4) + .24, .3), GILT, METAL)
hoop(8, ((.60, .25), (.545, .37), (.44, .43), (.47, .52), (.405, .60)), lambda i, k: cell("egg", (k % 2) / 3, 0, (k % 2) / 3 + 1 / 3, 1) if i == 0 else cell("marble", (k % 3) / 3, .2 * i, (k % 3) / 3 + .33, .2 * i + .2), [MARBLE, WARM, WARM, MARBLE])
S = [(.405, .60), (.396, 2.2), (.373, 3.8), (.345, 5.36)]; part = 1
fl = lambda i, k: [(4 + 32 * S[i][1] + 40 * k, 32), (4 + 32 * S[i][1] + 40 * k, 22), (4 + 32 * S[i + 1][1] + 40 * k, 22), (4 + 32 * S[i + 1][1] + 40 * k, 32)]
hoop(8, S, fl, [[WARM * .96, WARM * .96, MARBLE, MARBLE], MARBLE, [MARBLE, MARBLE, WARM, WARM]])
G = [(r + .012, y) for r, y in S]; at_ = len(Q); hoop(8, G, lambda i, k: [(u, v + 10) for u, v in fl(i, k)], [[mix(ROSE, PINK, j / 8)] * 2 + [mix(ROSE, PINK, (j + 1) / 8)] * 2 for j in range(3)], GLOW); Q[at_:] = [f for i, f in enumerate(Q[at_:]) if i % 2 == 0]      # every second side has them
part = 2; hoop(8, ((.40, 5.36), (.40, 5.47)), lambda i, k: cell("gold", .24 * (k % 4), .7, .24 * (k % 4) + .24, 1), GILT, METAL); hoop(8, ((.345, 5.47), (.36, 5.85), (.50, 6.14)), lambda i, k: cell("marble", (k % 3) / 3, .5 * i, (k % 3) / 3 + .33, .5 * i + .5), [SHADE, WARM])
for k in range(8):                                             # acanthus round the bell: tall leaves that curl over
    a = tau * k / 8; o, w = V(math.cos(a), 0, -math.sin(a)), V(-math.sin(a), 0, -math.cos(a)); at = lambda r, y, x: o * r + w * x + V(0, y, 0); quad([at(.37, 5.45, -.18), at(.37, 5.45, .18), at(.53, 5.98, .23), at(.53, 5.98, -.23)], cell("leaf", 0, .12, .5, 1), [SHADE, SHADE, MARBLE, MARBLE], LEAF + FRONT); quad([at(.53, 5.98, -.23), at(.53, 5.98, .23), at(.67, 5.93, .17), at(.67, 5.93, -.17)], cell("leaf", 0, .0, .5, .35), [MARBLE, MARBLE, PINK, PINK], LEAF + FRONT + FINE)
box(-.62, .62, 6.14, 6.36, -.62, .62, "xXzZYy", lambda f, w, h: cell("egg") if f in "xXzZ" else cell("marble"), MARBLE)
part = 3; hoop(8, ((.50, 6.36), (.545, 6.78)), lambda i, k: cell("gold", .24 * (k % 4), 0, .24 * (k % 4) + .24, 1), [[OLDG, OLDG, GILT, GILT]], METAL, 0)
for k in range(8):                                             # her crown: four great lilies over the corners, four small ones between them
    a = tau * (k + .5) / 8; big = k % 2 == 0; o, w = V(math.cos(a), 0, -math.sin(a)), V(-math.sin(a), 0, -math.cos(a)); h = 1.12 if big else .66; x = .30 if big else .215; at = lambda r, y, q: o * r + w * q + V(0, y, 0); r = .505
    p = [at(r, 6.74, -x), at(r, 6.74, x), at(r + .16, 6.74 + h * .62, x), at(r + .16, 6.74 + h * .62, -x)]; X, Y, W, H = AT["lily"]; X += .4; W -= .8; H -= .3; quad(p, [(X, Y + H), (X + W, Y + H), (X + W, Y + 4), (X, Y + 4)], [OLDG, OLDG, GILT, GILT], LEAF); quad([p[3], p[2], at(r + .13, 6.74 + h, x), at(r + .13, 6.74 + h, -x)], [(X, Y + 4), (X + W, Y + 4), (X + W, Y + .4), (X, Y + .4)], [GILT, GILT, V(1, .97, .8), V(1, .97, .8)], LEAF)
for i in range(4):                                             # a rose jewel stands in it
    a, b = tau * i / 4, tau * (i + 1) / 4; q = lambda g, r, y: V(math.cos(g) * r, y, -math.sin(g) * r); t = V(0, 8.35, 0); f = V(0, 6.62, 0); quad([q(a, .27, 7.15), q(b, .27, 7.15), t, t], [(88.6, 127.4), (98.4, 127.4), (93.5, 117.6), (93.5, 117.6)], [ROSE, ROSE, PINK, PINK], GEM); quad([f, f, q(b, .27, 7.15), q(a, .27, 7.15)], [(93.5, 127.4), (93.5, 127.4), (98.4, 118), (88.6, 118)], [DEEP, DEEP, ROSE, ROSE], GEM)
part = 4; N = 20; rad = lambda y: float(np.interp(y, [y for _, y in S], [r for r, _ in S])); pt = lambda j, d, h: (lambda a, y: V(math.cos(a) * (rad(y) + d), y + h, -math.sin(a) * (rad(y) + d)))(tau * (j + .5) / 8, .52 + 4.72 * j / N)
for j in range(N):                                             # the vine winds up along the sides of the shaft
    p = [pt(j, .035, -.20), pt(j + 1, .035, -.20), pt(j + 1, .035, .20), pt(j, .035, .20)]; u = 10 * j; quad(p, [(u, 51.6), (u + 10, 51.6), (u + 10, 42.4), (u, 42.4)], [MOSS, mix(MOSS, GREEN, .5), GREEN, GREEN], LEAF + FRONT)
for n_, j in enumerate((1.5, 4.5, 7.5, 10.5, 13.5, 16.5, 19.0)):                          # its roses: a dark outer ring of petals, a lighter heart that stands out
    a = tau * (j + .5) / 8; y = .52 + 4.72 * j / N + (.06 if n_ % 2 else -.05); o, w = V(math.cos(a), .25, -math.sin(a)), V(-math.sin(a), 0, -math.cos(a)); o = unit(o); up = np.cross(w, o); up = up if up[1] > 0 else -up; b = .23 if n_ % 3 == 0 else .185
    for d, z, c0, c1, turn in ((.05, 1., DEEP, ROSE, 0.), (.12, .62, ROSE, PINK, .7)):
        c = o * 0 + V(math.cos(a) * (rad(y) * .97 + d), y, -math.sin(a) * (rad(y) * .97 + d)); x_, y_ = w * math.cos(turn) + up * math.sin(turn), up * math.cos(turn) - w * math.sin(turn); quad([c - x_ * b * z - y_ * b * z, c + x_ * b * z - y_ * b * z, c + x_ * b * z + y_ * b * z, c - x_ * b * z + y_ * b * z], cell("rose"), [c0, c0, c1, c1], LEAF + FRONT + (FINE if d > .1 else 0))
done("column"); part = 0

# ------------------------------------------------------------------ the bookcase, 3.5 wide and 4.2 high: carved sides, a plinth, four shelves of books on either side of a back board, a cornice with teeth and a crest
OAK, DARK, LIGHT, PAGE = map(hexc, (0xA8703E, 0x6E4226, 0xCB9256, 0xEAD6A8)); BIND = list(map(hexc, (0xB03038, 0x7A4A78, 0x3E6E5C, 0xB98A48, 0x3E5488, 0x8A3A2A, 0x5E6E3C, 0xA85A30))); GILD = hexc(0xE89A34)
def wood(f, w, h):
    s = R.randint(0, 128); hi = h > w; n = 28 * max(w, h); k = min(1., min(w, h) / .42); r = .5 if k <= .5 and R.rand() < .5 else 0
    return cell("wood", s / 128, r, (s + n) / 128, r + k, turn=hi)
def ember(p, k=1.):
    """the glowing cracks over a face that is there already"""
    q, uv, c, _, _ = Q[p]; n = unit(np.cross(q[1] - q[0], q[3] - q[0])); w, h = np.linalg.norm(q[1] - q[0]), np.linalg.norm(q[3] - q[0]); s = R.randint(0, 128); hi = h > w; quad([x + n * .012 for x in q], cell("ember", s / 128, 0, (s + 22 * max(w, h)) / 128, 1, turn=hi), V(1, .42, .08) * k, GLOW)
for s in (1, -1):                                              # the sides, each in two lengths
    for y0, y1 in ((.0, 2.05), (2.05, 3.98)):
        part += 1; x0, x1 = (1.46, 1.74) if s > 0 else (-1.74, -1.46); out, inn = ("X", "x") if s > 0 else ("x", "X")
        box(x0, x1, y0, y1, -.40, .40, "zZ", wood, LIGHT); ember(-1); ember(-3); box(x0, x1, y0, y1, -.40, .40, inn, wood, DARK); mid = (y0 + y1) / 2
        for a, b in ((y0, mid), (mid, y1)): box(x0, x1, a, b, -.40, .40, out, lambda f, w, h: cell("panel"), OAK)
        x = x1 + .012 if s > 0 else x0 - .012; box(x, x, y0, y1, -.40, .40, out, lambda f, w, h: cell("ember", .3 * part, 0, .3 * part + .36, 1, turn=True), V(1, .42, .08), GLOW)
part += 1
for a, b in ((-1.46, 0), (0, 1.46)): box(a, b, .3, 3.98, -.02, .02, "zZ", lambda f, w, h: cell("wood", 0, 0, .33, 1), DARK * .55)
part += 1
for j in range(3): box(-1.80 + 1.2 * j, -.60 + 1.2 * j, 0, .34, -.46, .46, "zZ", lambda f, w, h: cell("cornice", 0, 1, 1, 0), OAK)
box(-1.80, 1.80, 0, .34, -.46, .46, "xX", lambda f, w, h: cell("cornice", 0, 1, .8, 0), OAK); box(-1.80, 1.80, 0, .34, -.46, .46, "Y", wood, OAK)
SHELF = (.34, 1.26, 2.16, 3.08)
for y in SHELF[1:]: part += 1; box(-1.46, 1.46, y - .10, y, -.38, .38, "zZ", wood, LIGHT); ember(-1); ember(-3); box(-1.46, 1.46, y - .10, y, -.38, .38, "Yy", wood, DARK)
part += 1; box(-1.82, 1.82, 3.94, 4.10, -.47, .47, "zZxXy", wood, LIGHT)
for j in range(4): box(-1.94 + .97 * j, -.97 + .97 * j, 4.10, 4.36, -.56, .56, "zZ", lambda f, w, h: cell("cornice"), OAK)
box(-1.94, 1.94, 4.10, 4.36, -.56, .56, "xX", lambda f, w, h: cell("cornice", 0, 0, 1, 1), OAK); box(-1.94, 1.94, 4.10, 4.36, -.56, .56, "Yy", wood, OAK); ember(-2)
part += 1
for s in (1, -1):                                              # the crest on it: carved leaves, and the seal of the library
    z = .40 * s; x = .86 * s; quad([V(-x, 4.36, z), V(x, 4.36, z), V(x, 4.82, z * .8), V(-x, 4.82, z * .8)], cell("leaf"), [OAK, OAK, LIGHT, LIGHT], LEAF)
    for e in (1, -1): quad([V((e * 1.52 - .30) * s, 4.36, z), V((e * 1.52 + .30) * s, 4.36, z), V((e * 1.52 + .30) * s, 4.76, z * .8), V((e * 1.52 - .30) * s, 4.76, z * .8)], cell("sprig"), [OAK, OAK, LIGHT, LIGHT], LEAF + FINE)
scale = 2.92 / 128; part += 1; first = part
for s in (1, -1):
    for r, y in enumerate(SHELF):
        order = list(range(len(ROW))); shift = (r * 5 + (3 if s < 0 else 0)) % len(ROW); order = order[shift:] + order[:shift]; x = -1.46; starts = [sum(w for w, _ in ROW[:i]) for i in range(len(ROW) + 1)]
        for n_, i in enumerate(order):
            w, h = ROW[i]
            if h:
                hh = h / 16 * .80; dz = (.0, .05, .02, .07, .03)[(i * 3 + r) % 5]; z = .36 - dz; c = BIND[(i * 5 + r * 3 + (2 if s < 0 else 0)) % 8]; tile = (i * 3 + r) % 8; x0, x1 = x + .004, x + w * scale - .004; yy = y + .002
                P = lambda X, Y, Z: V(X * s, Y, Z * s); part = first + (r * 4 + n_ * 4 // len(ROW)) + (16 if s < 0 else 0)                                    # they burn in armfuls
                x_, y_, w_, h_ = AT["spine"]; quad([P(x0, yy, z), P(x1, yy, z), P(x1, yy + hh, z), P(x0, yy + hh, z)], [(tile * 8 + .5, y_ + 16), (tile * 8 + 7.5, y_ + 16), (tile * 8 + 7.5, y_), (tile * 8 + .5, y_)], [c * .72, c * .72, c, c]); quad([P(x0, yy + hh, z), P(x1, yy + hh, z), P(x1, yy + hh, .03), P(x0, yy + hh, .03)], cell("paper"), PAGE, UNDER)
                if ROW[order[n_ - 1]][1] < h - 2 or n_ == 0: quad([P(x0, yy, .03), P(x0, yy, z), P(x0, yy + hh, z), P(x0, yy + hh, .03)], cell("plain"), c * .6, FINE)
                if n_ + 1 < len(order) and ROW[order[n_ + 1]][1] < h - 2: quad([P(x1, yy, z), P(x1, yy, .03), P(x1, yy + hh, .03), P(x1, yy + hh, z)], cell("plain"), c * .7, FINE)
            x += w * scale
        cut = starts[order[0]]; u = cut / 128
        for q in range(2):                                     # the gold on their backs, one picture for a whole shelf
            part = first + r * 4 + 2 * q + (16 if s < 0 else 0); a, b = q / 2, (q + 1) / 2; P = lambda X, Y: V(X * s, Y, .366 * s); quad([P(-1.46 + 2.92 * a, y), P(-1.46 + 2.92 * b, y), P(-1.46 + 2.92 * b, y + .80), P(-1.46 + 2.92 * a, y + .80)], [(128 * (u + a), 90), (128 * (u + b), 90), (128 * (u + b), 74), (128 * (u + a), 74)], GILD, GLOW + FINE)
done("case")

# ------------------------------------------------------------------ into Blender: one object each with its unwrapping, the shade of joints and corners baked, the scene saved
bpy.ops.wm.read_factory_settings(use_empty=True)
mat = bpy.data.materials.new("props"); mat.use_nodes = True; nt = mat.node_tree; bs = nt.nodes["Principled BSDF"]; at = nt.nodes.new("ShaderNodeVertexColor"); at.layer_name = "Col"; mx = nt.nodes.new("ShaderNodeMix"); mx.data_type = "RGBA"; mx.blend_type = "MULTIPLY"; mx.inputs[0].default_value = 1
if len(sys.argv) > 3: im = nt.nodes.new("ShaderNodeTexImage"); im.image = bpy.data.images.load(os.path.abspath(sys.argv[3])); im.interpolation = "Closest"; im.image.pack(); nt.links.new(im.outputs["Alpha"], mx.inputs[7]); nt.links.new(im.outputs["Alpha"], bs.inputs["Alpha"])
nt.links.new(at.outputs["Color"], mx.inputs[6]); nt.links.new(mx.outputs[2], bs.inputs["Base Color"])
golden = [unit(V(math.cos(i * 2.39996) * math.sqrt(1 - ((i + .5) / 48) ** 2), math.sin(i * 2.39996) * math.sqrt(1 - ((i + .5) / 48) ** 2), (i + .5) / 48)) for i in range(48)]
out = []
for m_, (name, faces) in enumerate(MODELS.items()):
    body = [f for f in faces if f[4] & 7 not in (GLOW, LEAF)]; tree = BVHTree.FromPolygons([Vector(p) for f in body for p in f[0]], [[4 * i + k for k in range(4)] for i in range(len(body))]); far = {"sword": .16, "column": .45, "case": .55}[name]; low = {"sword": .62, "column": .50, "case": .38}[name]; done_ = []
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
