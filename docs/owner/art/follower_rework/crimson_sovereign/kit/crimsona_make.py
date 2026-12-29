"""Models the solid things of the Crimson Sovereign's nine attacks (CrimsonAMoves) in Blender: the bent band of ruby glass in ten pieces, the crown and its four daggers (sun, lily, eagle, thorn), scroll rod, lion stamp and wax seal, carpet roll and candelabrum, seven stair blades, tread and the great sword, the panes of red sky,
the armoury, its curtain and five weapons, block, headsman and axe, flask, stopper, courtier and two masks. Unwraps them onto magic_kit_crimsona.png, bakes the soft shade of joints into the corners' colours, saves crimsona_kit.blend beside this file and writes CrimsonAModels.java (drawn by Props.thing).
  <python with bpy> crimsona_make.py <CrimsonAModels.java to write> <magic_kit_crimsona.png>
The small modelling helpers (hull, loft, skin) and the export are the shared ones of granite_warden/kit/make_kit.py (read, not changed). Blocks, y up, the front looks along +z. Blades: the point is at y 0, the hilt up. Things with the mark FX lie on magic_sign_crimsona.png."""
import math, os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE); sys.dont_write_bytecode = True
src = open(os.path.join(HERE, "../../granite_warden/kit/make_kit.py"), encoding="utf8").read(); a, b = src.index("# ================================================================== the lion"), src.index("# ------------------------------------------------------------------ into Blender")
TAIL = src[b:]; exec(src[:a].replace("HERE = os.path.dirname(os.path.abspath(__file__)); ", "").replace("from paint_kit import AT", "from crimsona_paint import AT, FX")); AT.update({"fx_" + k: v for k, v in FX.items()})
sin, cos, pi = math.sin, math.cos, math.pi
def tub(rows, cell, sides=5, **q): loft(path([(c, r, r) for c, r in rows], sides), cell, **q)
def flat(rows, cell, sides=4, turn=0., **q): loft(path(rows, sides, turn=turn), cell, **q)
def face(f, uv, want, col=W, kind=MATTE):
    """one face whose outside looks along `want`"""
    f = [V(p) for p in f]; n = np.cross(f[2] - f[0], f[3] - f[1])
    if n @ V(want) < 0: f, uv, col = [f[i] for i in (1, 0, 3, 2)], [uv[i] for i in (1, 0, 3, 2)], (col if np.ndim(col[0]) == 0 else [col[i] for i in (1, 0, 3, 2)])
    quad(f, uv, col, kind)
def spot(cell, u, v): x, y, w, h = AT[cell]; return x + .25 + (w - .5) * min(1, max(0, u)), y + .25 + (h - .5) * min(1, max(0, v))
def lathe(n, rows, cell, rep=1, col=W, kind=MATTE, out=1, v=None, turn=0., c=(0, 0, 0), sx=1., sz=1.):
    """a turned piece of n sides round y through (radius, height) rows; the picture goes `rep` times round it, folded back so that no seam shows"""
    for i, ((r0, y0), (r1, y1)) in enumerate(zip(rows, rows[1:])):
        v0, v1 = v[i] if v else (0, 1); fold = lambda k: 1 - abs(((k * 2 * rep / n) % 2) - 1)
        for k in range(n):
            a0, a1 = T * (k + turn) / n, T * (k + 1 + turn) / n; q = lambda a, r, y: V(c) + V(sin(a) * r * sx, y, cos(a) * r * sz); m = (a0 + a1) / 2; u0, u1 = fold(k), fold(k + 1)
            face([q(a0, r0, y0), q(a1, r0, y0), q(a1, r1, y1), q(a0, r1, y1)], [spot(cell, u, 1 - z) for u, z in ((u0, v0), (u1, v0), (u1, v1), (u0, v1))], V(sin(m) * (y1 - y0), -(r1 - r0), cos(m) * (y1 - y0)) * out, col, kind)
def octa(c, r, cell, col=W, kind=GEM, s=(1, 1, 1)): hull([V(c) + V(d) * r * V(s) for d in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1))], cell, col, kind)
def spike(c, d, l, w, cell, col=W, kind=METAL, n=4, turn=.5, flat=1., ref=(.3, .2, .93)):
    d = unit(V(d)); x = unit(np.cross(d, V(ref))); y = np.cross(d, x) * flat; c = V(c); q = [c + (x * cos(T * (j + turn) / n) + y * sin(T * (j + turn) / n)) * w for j in range(n)]; t = c + d * l
    for j in range(n): k = (j + 1) % n; face([q[j], q[k], t, t], [spot(cell, *z) for z in ((.08, 1), (.92, 1), (.5, 0), (.5, 0))], (q[j] + q[k]) / 2 - c + d * .01, V(col) * (.84, 1.1, .96, 1.04, .88)[j % 5], kind)
def box(x0, x1, y0, y1, z0, z1, cell, col=W, kind=MATTE, **q): hull([(x, y, z) for x in (x0, x1) for y in (y0, y1) for z in (z0, z1)], cell, col, kind, **q)
def blade(rows, cell, c=(0, 0, 0), up=(0, 1, 0), side=(1, 0, 0), col=W, tip=0., hilt=1., dx=lambda y: 0.):
    """a blade with a ridge: rows of (height, half width right, half width left, half thickness); u runs from edge to edge, v from the hilt (0) to the point (1)"""
    c, up, side = V(c), unit(V(up)), unit(V(side)); f = np.cross(side, up); Y0, Y1 = rows[0][0], rows[-1][0]; v = lambda y: hilt + (tip - hilt) * (y - Y0) / (Y1 - Y0)
    for (y0, r0, l0, k0), (y1, r1, l1, k1) in zip(rows, rows[1:]):
        for s in (1, -1):
            for q in (1, -1): a0, a1 = (r0, r1) if q > 0 else (l0, l1); m0, m1 = (r0 - l0) / 2, (r1 - l1) / 2; face([c + up * y0 + side * m0 + f * s * k0, c + up * y0 + side * q * a0, c + up * y1 + side * q * a1, c + up * y1 + side * m1 + f * s * k1], [spot(cell, .5 + .5 * w * q, 1 - v(y)) for w, y in ((0, y0), (1, y0), (1, y1), (0, y1))], f * s + side * q * .15, V(col) * (1.06 if q > 0 else .94), METAL)

# ================================================================== the band of ruby glass a cut leaves: a crescent of 150 degrees round the origin, bent like a wide ribbon, thick, gold along the edge that cut. In ten pieces
def cutat(th):
    s = max(.03, cos(th / 1.32 * pi / 2)) ** .62; d = V(0, sin(th), cos(th)); x = V(1, 0, 0); I = d * (3.2 - .78 * s) + x * .40 * s; O = d * (3.2 + .30 * s) - x * .34 * s; n = unit(np.cross(O - I, V(0, cos(th), -sin(th)))); M = (I + O) / 2 + d * .10 * s; k = .15 * s; return I, O, M + n * k, M - n * k, d, s, n
for i in range(10):
    ts = [-1.31 + 2.62 * (i + j / 2) / 10 for j in range(3)]
    for t0, t1 in zip(ts, ts[1:]):
        A0, A1 = cutat(t0), cutat(t1); u0, u1 = (t0 + 1.31) / 2.62, (t1 + 1.31) / 2.62; uu = lambda u: 1 - abs(u * 6 % 2 - 1)
        for s, j in ((1, 2), (-1, 3)):
            face([A0[0], A1[0], A1[j], A0[j]], [spot("glass", uu(u), v) for u, v in ((u0, 0), (u1, 0), (u1, .5), (u0, .5))], A0[6] * s, W * (1.15 if s > 0 else .85), GEM); face([A0[j], A1[j], A1[1], A0[1]], [spot("glass", uu(u), v) for u, v in ((u0, .5), (u1, .5), (u1, 1), (u0, 1))], A0[6] * s, W * (1.0 if s > 0 else .78), GEM)
        g = lambda A, a, b: A[1] + (A[4] * a + A[6] * b) * (.03 + .085 * A[5]); G0, G1 = [[g(A, *z) for z in ((-.8, 1), (1.5, 0), (-.8, -1))] for A in (A0, A1)]
        for j in range(2): face([G0[j], G1[j], G1[j + 1], G0[j + 1]], [spot("gold", *z) for z in ((0, .1), (1, .1), (1, .45), (0, .45))], A0[4] * .6 + A0[6] * (1 - 2 * j), W * 1.05, METAL)
    for e, A, w in ((0, cutat(ts[0]), 1), (1, cutat(ts[-1]), -1)): face([A[0], A[2], A[1], A[3]], [spot("glass", *z) for z in ((0, .3), (.3, .5), (.6, .3), (.3, .1))], V(0, -cos(ts[0 if e == 0 else -1]), sin(ts[0 if e == 0 else -1])) * w, W * 1.5, GEM)
    done(f"cut{i}", .3, .9)
g_ = np.random.RandomState(4)
for k in range(2):                                                                              # chips of the same glass
    hull([unit(V(cos(T * j / 5), .0, sin(T * j / 5))) * g_.uniform(.30, .48) * V(1, 1, .5) + V(0, g_.uniform(-.14, .10), 0) for j in range(5)] + [V(.05, .62 + .2 * k, .02), V(-.04, -.40, 0)], "glass", W * 1.15, GEM); done(f"chip{k}", .2, .9)

# ================================================================== the crown: a high gold band that opens upwards, ermine round its foot, four rubies, four lilies between four sockets; its daggers, point down
lathe(10, [(.93, .10), (1.0, .62)], "frieze", 4, W * 1.1, METAL); lathe(10, [(.86, .10), (.92, .62)], "velvet", 2, W * .8, MATTE, -1); lathe(10, [(1.0, .62), (1.06, .70), (.92, .74)], "gold", 4, W * 1.08, METAL)
lathe(10, [(.86, .06), (.95, -.05), (1.05, .06), (.95, .19)], "ermine", 2, W * 1.05)
for i in range(4):
    a = T * i / 4; d = V(sin(a), 0, cos(a)); x = V(cos(a), 0, -sin(a)); c = d * 1.0; octa(c + V(0, .40, 0), .17, "ruby", W * 1.1, GEM, (1, 1.2, 1)); q = lambda u, y, o=0.: c * 1.02 + x * u + V(0, y, 0) + d * o
    hull([q(-.10, .70, -.05), q(.10, .70, -.05), q(-.10, .70, .05), q(.10, .70, .05), q(-.17, .95, .06), q(.17, .95, .06), q(0, 1.36, .10), q(0, 1.0, .14), q(0, 1.0, 0)], "gold", W * 1.12, METAL)          # the middle leaf of a lily
    for s in (1, -1): tub([(q(s * .05, .74), .06), (q(s * .27, .98, .04), .08), (q(s * .42, .86, .06), .015)], "gold", 3, kind=METAL, col=W * 1.0)
done("crown", .35, .72)
def grip(y, r, n=3, cell="leather"): lathe(6, [(r, y), (r * 1.12, y + .18), (r * .92, y + .42)], cell, 1, W * 1.5)
# sun: a waved blade
blade([(0, .002, .002, .002), (.16, .07, .075, .028), (.34, .10, .07, .032), (.54, .075, .105, .034), (.74, .11, .08, .036), (.96, .095, .095, .036), (1.0, .10, .10, .036)], "b1"); hull([V(x, y, z) for x, y, z in ((.30, 1.05, 0), (-.30, 1.05, 0), (.10, 1.0, .07), (-.10, 1.0, .07), (.10, 1.0, -.07), (-.10, 1.0, -.07), (.10, 1.12, .06), (-.10, 1.12, .06), (.10, 1.12, -.06), (-.10, 1.12, -.06))], "gold", W, METAL); grip(1.10, .05)
hull([V(cos(T * j / 8) * .13, 1.60 + sin(T * j / 8) * .13, z) for j in range(8) for z in (-.04, .04)] + [V(0, 1.60, .09), V(0, 1.60, -.09)], "ruby", W * 1.2, GEM); [spike((cos(T * j / 9) * .11, 1.60 + sin(T * j / 9) * .11, 0), (cos(T * j / 9), sin(T * j / 9), 0), .20 if j % 2 else .15, .05, "gold", W * 1.1) for j in range(9)]; done("dagsun", .15, .8)
# lily: slim, three petals
blade([(0, .002, .002, .002), (.30, .065, .065, .03), (.9, .085, .085, .036), (1.0, .06, .06, .03)], "b2"); tub([((-.30, 1.16, 0), .012), ((-.18, 1.05, 0), .045), ((0, 1.03, 0), .06), ((.18, 1.05, 0), .045), ((.30, 1.16, 0), .012)], "gold", 4, kind=METAL); grip(1.06, .045); octa((0, 1.40, 0), .07, "ruby")
hull([V(x, y, z) for x, y, z in ((0, 1.88, 0), (.085, 1.62, 0), (-.085, 1.62, 0), (0, 1.62, .05), (0, 1.62, -.05), (.04, 1.40, 0), (-.04, 1.40, 0))], "gold", W * 1.15, METAL); [tub([((s * .03, 1.42, 0), .035), ((s * .13, 1.60, 0), .055), ((s * .22, 1.66, 0), .045), ((s * .25, 1.55, 0), .01)], "gold", 4, kind=METAL) for s in (1, -1)]; done("daglily", .15, .8)
# eagle: a broad blade, the bird spreads its wings on top
blade([(0, .002, .002, .002), (.14, .09, .09, .03), (.8, .12, .12, .038), (1.0, .085, .085, .036)], "b4"); box(-.17, .17, 1.0, 1.08, -.06, .06, "gold", W, METAL); grip(1.06, .05)
hull([V(x, y, z) for x, y, z in ((0, 1.38, 0), (.07, 1.52, .04), (-.07, 1.52, .04), (.07, 1.52, -.05), (-.07, 1.52, -.05), (.04, 1.70, .05), (-.04, 1.70, .05), (0, 1.70, -.05))], "gold", W * 1.05, METAL); hull([V(x, y, z) for x, y, z in ((.045, 1.70, .05), (-.045, 1.70, .05), (0, 1.80, .02), (0, 1.70, -.04), (0, 1.70, .16))], "gold", W * 1.2, METAL)
[hull([V(s * x, y, z) for x, y, z in ((.04, 1.60, .02), (.04, 1.60, -.03), (.22, 1.76, 0), (.32, 1.86, 0), (.34, 1.70, 0), (.26, 1.58, 0), (.27, 1.48, 0), (.17, 1.46, 0), (.05, 1.46, 0), (.18, 1.60, .035), (.18, 1.60, -.035))], "gold", W * (1.1, .92)[s < 0], METAL) for s in (1, -1)]; octa((0, 1.55, .06), .045, "ruby"); done("dageagle", .15, .8)
# thorn: a black blade with barbs, a briar wound round the grip, a bud on top
blade([(0, .002, .002, .002), (.22, .05, .05, .03), (.28, .115, .05, .03), (.34, .06, .06, .032), (.52, .07, .07, .034), (.58, .07, .13, .034), (.64, .07, .07, .035), (1.0, .085, .085, .036)], "b3"); octa((0, 1.05, 0), .09, "ruby", W, GEM, (1, .8, .7))
for s in (1, -1): tub([((0, 1.02, 0), .045), ((s * .16, 1.0, .02), .045), ((s * .27, 1.10, 0), .035), ((s * .24, 1.22, 0), .006)], "gold", 4, kind=METAL); spike((s * .15, 1.0, .02), (s * .3, -1, 0), .11, .03, "gold")
grip(1.08, .04); tub([((sin(k * 1.5) * .07, 1.08 + .09 * k / 1.6, cos(k * 1.5) * .07), .022) for k in range(7)], "gold", 3, kind=METAL); hull([unit(V(cos(T * j / 5) * cos(b), sin(b) * 1.3, sin(T * j / 5) * cos(b))) * .11 + V(0, 1.56, 0) for j in range(5) for b in (-.6, .5)] + [V(0, 1.78, 0)], "ruby", W * 1.1, GEM); done("dagthorn", .15, .8)

# ================================================================== the decree. Rod of the scroll (it lies along x), the stamp with the lion's head for a grip, the seal of wax
def lx(n0, name): global Q; Q[n0:] = [([V(p[1], -p[0], p[2]) for p in f], uv, c, k, d) for f, uv, c, k, d in Q[n0:]]          # y becomes x
lathe(8, [(.11, -1.9), (.11, 1.9)], "parch", 1, W * .95, v=[(.02, .10)]); [lathe(8, [(.12 * 1, s * 1.78), (.20, s * 1.80), (.20, s * 1.92), (.10, s * 1.96), (.10, s * 2.10), (.22, s * 2.22), (.18, s * 2.38), (.0, s * 2.52)], "gold", 2, W * 1.05, METAL, s) for s in (1, -1)]; lx(0, "rod"); done("rod", .2, .8)
lathe(14, [(0, 0), (1.42, 0)], "seal", 1, W * .7, METAL, 1, v=[(.3, .7)]); lathe(14, [(1.42, 0), (1.50, .10), (1.50, .22), (1.40, .30)], "gold", 3, W, METAL); lathe(14, [(1.40, .30), (1.32, .78)], "frieze", 4, W * 1.1, METAL); lathe(14, [(1.32, .78), (1.42, .86), (1.36, .98), (.95, 1.10), (.55, 1.34), (.42, 1.62), (.50, 1.74), (.62, 1.80)], "gold", 3, W, METAL); lathe(10, [(.62, 1.80), (.66, 1.92), (.56, 2.02)], "ruby", 2, W * 1.1, GEM)
# the lion: a deep mane in three tiers of locks, a broad muzzle, brows, ears. It looks along +z
lathe(10, [(.44, 2.0), (.74, 2.30), (.92, 2.85), (.80, 3.45), (.40, 3.80), (0, 3.86)], "gold", 3, W * .40, METAL, c=(0, 0, -.12))
for tier, (y, r, n, l) in enumerate(((2.42, .74, 9, .52), (2.86, .86, 10, .50), (3.30, .80, 9, .44))):
    for j in range(n):
        a = pi + (j - (n - 1) / 2) * T / n * (.94 if tier else .98) * .80 + (tier % 2) * .12; o = V(sin(a), 0, cos(a)); x = V(cos(a), 0, -sin(a)); c = o * r + V(0, y, -.12); hull([c + x * .20 + V(0, .16, 0), c - x * .20 + V(0, .16, 0), c + o * .16 + V(0, .06, 0), c - o * .12, c + o * .20 - V(0, l * .8, 0) + x * .06, c + o * .06 - V(0, l * .5, 0) - x * .10], "gold", W * (.46, .56, .66)[tier], METAL)
hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.50, 3.40, .44), (.58, 2.98, .50), (.44, 2.58, .56), (.32, 3.62, .32), (.38, 3.32, .78), (.46, 3.0, .80), (.36, 2.62, .80))], "gold", W * 1.3, METAL)          # the face
hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.16, 3.38, .80), (.18, 3.08, 1.24), (.34, 2.94, 1.14), (.34, 2.74, 1.12), (.18, 2.70, 1.24), (.14, 3.30, .92))], "gold", W * 1.5, METAL)          # the muzzle
hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.17, 3.15, 1.22), (.06, 2.98, 1.32), (.15, 3.02, 1.20), (.16, 3.18, 1.12))], "dark", W, MATTE); hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.24, 2.68, 1.02), (.22, 2.60, .72), (.12, 2.50, .98), (.14, 2.46, .74))], "gold", W * .9, METAL)          # nose, chin
for s in (1, -1): octa((s * .30, 3.22, .84), .13, "ruby", W * 1.25, GEM, (1, .7, .7)); hull([(s * x, y, z) for x, y, z in ((.12, 3.34, .98), (.48, 3.50, .82), (.46, 3.38, .90), (.12, 3.46, .90), (.44, 3.56, .60), (.14, 3.56, .64))], "gold", W * 1.2, METAL); hull([(s * x, y, z) for x, y, z in ((.42, 3.52, .26), (.82, 3.54, .16), (.58, 3.46, .40), (.74, 4.0, .16), (.54, 3.94, .20))], "gold", W * 1.2, METAL)
done("stamp", .6, .62)
rim = [1.0 + .10 * sin(j * 2.3) + .07 * sin(j * 5.1 + 1) for j in range(18)]; P_ = lambda j, r, z: V(sin(T * j / 18) * r * rim[j % 18], cos(T * j / 18) * r * rim[j % 18], z)
for j in range(18):                                                                              # the seal: thick wax with a swollen rim, his mark on both sides
    k = j + 1; q = V(sin(T * (j + .5) / 18), cos(T * (j + .5) / 18), 0)
    for s in (1, -1):
        su = lambda p: spot("seal", .5 + s * p[0] * .60, .5 - p[1] * .60)
        if j % 2 == 0: f = [V(0, 0, s * .15), P_(j, .80, s * .13), P_(j + 1, .80, s * .13), P_(j + 2, .80, s * .13)]; face(f, [su(p) for p in f], (0, 0, s), W * 1.15, GEM)
        for (r0, z0), (r1, z1), c in (((.80, .13), (.92, .24), 1.25), ((.92, .24), (1.06, .16), 1.1), ((1.06, .16), (1.10, 0), .9)): face([P_(j, r0, s * z0), P_(k, r0, s * z0), P_(k, r1, s * z1), P_(j, r1, s * z1)], [spot("wax", *z) for z in ((j % 6 / 6, r0 - .5), (j % 6 / 6 + .16, r0 - .5), (j % 6 / 6 + .16, r1 - .5), (j % 6 / 6, r1 - .5))], q * (z0 - z1 + .02 if r1 < 1 and False else (z0 - z1)) + V(0, 0, s * (r1 - r0)), W * c, GEM)
done("seal", .3, .85)
lump((0, 0, 0), .5, "wax", 12, kind=GEM); done("drop", .2, .95)

# ================================================================== the state carpet: the roll that runs ahead (it lies along x) and a candelabrum
n0 = len(Q); lathe(14, [(.92, -1.5), (.92, 1.5)], "carpet", 1, W * 1.05, v=[(0, 1)]); Q[:] = [(f, [spot("carpet", (p[1] + 1.5) / 3, (i // 14 + (math.atan2(p[0], p[2]) / T * 14 % 14) / 14 * 2) % 1.0001) for p in f], c, k, d) for i, (f, uv, c, k, d) in enumerate(Q)]
Q.clear()
for j in range(14):
    a0, a1 = T * j / 14, T * (j + 1) / 14; m = (a0 + a1) / 2; q = lambda a, x, r=.92: V(x, sin(a) * r, cos(a) * r); v = j % 7 / 7; face([q(a0, -1.5), q(a0, 1.5), q(a1, 1.5), q(a1, -1.5)], [spot("carpet", *z) for z in ((0, v), (1, v), (1, v + 1 / 7), (0, v + 1 / 7))], q(m, 0), W * 1.05)
    for s in (1, -1):
        if j % 2 == 0: f = [V(s * 1.5, 0, 0)] + [q(T * (j + i) / 14, s * 1.5) for i in range(3)]; face(f, [spot("roll", .5 + p[2] * .54, .5 - p[1] * .54) for p in f], (s, 0, 0), W * 1.1)
for s in (1, -1): octa((s * 1.62, 0, 0), .20, "gold", W * 1.1, METAL, (1.5, 1, 1))
done("roll", .3, .85)
def candel(n, plain):
    """three feet, a stem with knops, two arms, three candles; `plain` for the pairs that stand further off"""
    for k in range(3): a = T * k / 3 + .5; tub([((0, .42, 0), .09), ((sin(a) * .46, .06, cos(a) * .46), .07), ((sin(a) * .58, .05, cos(a) * .58), .03)][:2 if plain else 3], "gold", 3, kind=METAL)
    lathe(n, [(.06, .30), (.13, .46), (.055, .62), (.05, 2.6)] if plain else [(.06, .30), (.14, .42), (.06, .56), (.055, 1.14), (.14, 1.24), (.055, 1.36), (.05, 2.6)], "gold", 2, W * 1.05, METAL)
    for x, y, h in ((-.6, 2.32, .34), (.6, 2.32, .34), (0, 2.62, .40)): lathe(n, [(.03, y - .06), (.17, y + .03)], "gold", 1, W * 1.1, METAL, c=(x, 0, 0)); lathe(3, [(.08, y), (.075, y + h)], "ivory", 1, W, c=(x, 0, 0))
    for s in (1, -1): tub([((0, 1.95, 0), .045), ((s * .34, 1.86, 0), .045), ((s * .60, 2.06, 0), .045), ((s * .60, 2.30, 0), .035)][::1], "gold", 3, kind=METAL)
candel(4, 0); octa((0, 1.72, 0), .12, "ruby"); done("candel", .3, .8); candel(3, 1); done("candelfar", .3, .8)
hull([V(cos(T * j / 4) * r, y, sin(T * j / 4) * r) for r, y in ((.05, 0), (.10, .12)) for j in range(4)] + [V(.01, .42, 0)], "flame", W, GLOW + 0 if False else MATTE, k=30.); Q[:] = [(f, [spot("flame", .5, max(0, .95 - p[1] * 1.7)) for p in f], [W] * 4, 0, MATTE) for f, *_ in Q]; done("flame", .01, 1.)

# ================================================================== the palace stair: seven blades that come out of the ground, none like the other (u runs along z: their flat looks to the side), a tread, the great sword that stands on top
SHAPES = [(1.55, "b4", [(1, 1), (1, 1), (.98, .98), (.62, 1.0)], (0, .35, .72, 1), 0), (2.05, "b2", [(1, 1), (.9, .9), (1.12, 1.12), (.05, .05)], (0, .5, .78, 1), 0), (2.55, "b3", [(1, 1), (.98, .98), (1.05, .8), (.06, .9)], (0, .5, .8, 1), 0), (3.10, "b1", [(1, 1), (.92, .92), (.86, .86), (.05, .05)], (0, .5, .86, 1), 0), (3.65, "b4", [(1, 1), (.84, .84), (.98, .98), (.5, .5), (.04, .04)], (0, .4, .72, .9, 1), 0), (4.25, "b2", [(1, 1), (1, .9), (1.1, .74), (.05, .5)], (0, .55, .85, 1), 0), (4.9, "b3", [(1, 1), (.88, .88), (1.08, 1.08), (.62, .62), (.04, .04)], (0, .5, .74, .9, 1), 0)]
for i, (H, cell, ws, ys, _) in enumerate(SHAPES):
    blade([(y * H, a * .56, b_ * .56, .13 if y < 1 else .02) for (a, b_), y in zip(ws, ys)], cell, side=(0, 0, 1), hilt=0., tip=1.); hull([(x, y, z) for x in (-.17, .17) for y, w in ((-.06, .66), (.16, .70), (.26, .60)) for z in (-w, w)], "gold", W, METAL); [octa((s * .19, .10, 0), .10, "ruby", W * 1.1) for s in (1, -1)]; done(f"stair{i}", .4, .8)
hull([(x, y, z) for x in (-.98, .98) for y, z in ((-.16, -.60), (-.16, .60), (.10, -.62), (.10, .62))], "tile", W * 1.2, METAL); box(-1.02, 1.02, .0, .13, -.66, -.56, "gold", W * 1.1, METAL); face([V(-.62, .125, -.62), V(.62, .125, -.62), V(.62, .125, .62), V(-.62, .125, .62)], [spot("velvet", *z) for z in ((0, 0), (1, 0), (1, 1), (0, 1))], (0, 1, 0), W * 1.05); done("tread", .3, .85)
# the great sword: point at y 0, 7 long; wings for a guard, a crowned heart in the middle
blade([(0, .004, .004, .004), (.55, .30, .30, .08), (2.6, .40, .40, .10), (4.6, .36, .36, .11), (5.0, .46, .46, .11), (5.12, .30, .30, .11)], "b1", side=(0, 0, 1), hilt=0., tip=1.)
for s in (1, -1):
    for j, (l, y, r) in enumerate(((1.35, .46, .13), (1.10, .12, .11), (.80, -.18, .09))): tub([((0, 5.20 - j * .06, s * .10), r), ((0, 5.18 - j * .1, s * l * .45), r), ((0, 5.20 + y * .4 - j * .1, s * l * .80), r * .8), ((0, 5.25 + y - j * .06, s * l), .02)], "gold", 4, kind=METAL, col=W * (1.1, 1., .9)[j])
hull([(x, y, z) for x, y, z in ((.24, 5.25, 0), (-.24, 5.25, 0), (0, 4.75, 0), (0, 5.55, .26), (0, 5.55, -.26), (0, 5.45, 0), (.12, 5.5, .2), (.12, 5.5, -.2), (-.12, 5.5, .2), (-.12, 5.5, -.2))], "ruby", W * 1.15, GEM); lathe(7, [(.12, 5.45), (.15, 5.8), (.12, 6.4)], "leather", 1, W * 1.5); lathe(7, [(.13, 6.4), (.22, 6.46), (.14, 6.56), (.30, 6.72), (.26, 6.92), (0, 7.02)], "gold", 2, W, METAL); octa((0, 6.76, 0), .30, "ruby", W * 1.1, GEM, (1.1, .5, 1.1)); done("great", .5, .78)
for k in range(2):                                                                              # a clod torn out of the meadow
    g = np.random.RandomState(20 + k); top = [V(cos(T * j / 7) * g.uniform(.62, .95), .22 + g.uniform(-.03, .05), sin(T * j / 7) * g.uniform(.5, .8)) for j in range(7)]; low = [p * V(.62, 0, .62) + V(0, -.18 - .3 * g.rand(), 0) for p in top]; c = sum(top) / 7 + V(0, .06, 0); foot = V(.1, -.68, 0)
    for j in range(7): i = (j + 1) % 7; face([top[j], top[i], c, c], [spot("turf", .5 + .5 * p[0], .5 + .5 * p[2]) for p in (top[j], top[i], c, c)], (0, 1, 0), W * 1.2); face([low[j], low[i], top[i], top[j]], [spot("dirt", *z) for z in ((j % 2 * .5, 1), (j % 2 * .5 + .5, 1), (j % 2 * .5 + .5, 0), (j % 2 * .5, 0))], top[j] + top[i], W * 1.1); face([foot, foot, low[i], low[j]], [spot("dirt", *z) for z in ((.5, 1), (.5, 1), (1, .4), (0, .4))], low[j] + low[i] - V(0, .6, 0), W * .8)
    done(f"clod{k}", .2, .8)

# ================================================================== the red sky in glass: one bowl, 4.6 round a middle that lies 1.7 above the ground (the origin of all its pieces), cut along one leaning line. Above the cut the whole cap, below it five broad shards with
# curved flanks, each turned so that its middle looks along +z. One thin skin (CrimsonAMoves.glass shades it round and sees through it) with a thick dark lip along every broken edge
RUB, LIT, DEEP = V(.86, .07, .13), V(1., .42, .22), V(.42, .02, .07); BOWL, MIDY = 4.6, 1.7
line = lambda a: 2.05 + .38 * sin(a + .5)                                                        # how high the cut lies over the middle
def on(a, y): r = math.sqrt(max(0, BOWL ** 2 - y ** 2)); return V(sin(a) * r, y, cos(a) * r)
def skin_(q, col, spin=0.):
    c, k = cos(spin), sin(spin); turned = [V(p[0] * c - p[2] * k, p[1], p[0] * k + p[2] * c) for p in q]; face(turned, [spot("fx_sky", 1 - abs(p[0] * .12 % 2 - 1), min(1, max(0, .5 - p[1] / 9))) for p in q], sum(turned) / 4, col, GEM)
def lip(p0, p1, inward, spin=0.):                                                                 # a broken edge: a strip that stands inwards
    c, k = cos(spin), sin(spin); q = [p0, p1, p1 * .955 + V(inward) * .02, p0 * .955 + V(inward) * .02]; q = [V(p[0] * c - p[2] * k, p[1], p[0] * k + p[2] * c) for p in q]; face(q, [spot("fx_sky", *z) for z in ((.2, .2), (.4, .2), (.4, .4), (.2, .4))], inward, [LIT * 1.2, LIT * 1.2, DEEP, DEEP], GEM)
N = 20
for i in range(N):
    a0, a1 = T * i / N, T * (i + 1) / N; rows = [(line, 0.), (lambda a: 2.85 + .24 * sin(a + .5), .3), (lambda a: 3.55 + .08 * sin(a + .5), .55), (lambda a: 4.12, .75), (lambda a: 4.46, .9), (lambda a: BOWL, 1.)]
    for (f0, w0), (f1, w1) in zip(rows, rows[1:]): t0, t1 = (mix(RUB, LIT, .55 - .5 * w) for w in (w0, w1)); skin_([on(a0, f0(a0)), on(a1, f0(a1)), on(a1, f1(a1)), on(a0, f1(a0))], [t0, t0, t1, t1])
    lip(on(a0, line(a0)), on(a1, line(a1)), (0, -1, 0))
done("skycap", .01, 1.)
CRACK = [(-2.62, .16, 1.3), (-1.30, -.20, 2.1), (-.28, .22, .4), (1.02, -.15, 3.0), (2.36, .20, 5.0)]          # five cracks from the ring to the cut: where, how far they lean, how they bend
crack = lambda i, h: CRACK[i % 5][0] + (T if i >= 5 else 0) + CRACK[i % 5][1] * (h - .5) + .10 * sin(h * 4 + CRACK[i % 5][2])
SKYMID = [(crack(i, .5) + crack(i + 1, .5)) / 2 for i in range(5)]
for i in range(5):
    n, rows = 5, 4; P_ = lambda j, k: (lambda h: (lambda a: on(a, mix(-MIDY, line(a), h)))(mix(crack(i, h), crack(i + 1, h), j / n)))(k / rows); tone = lambda k: mix(DEEP * 1.25, mix(RUB, LIT, .55), k / rows)
    for j in range(n):
        for k in range(rows): skin_([P_(j, k), P_(j + 1, k), P_(j + 1, k + 1), P_(j, k + 1)], [tone(k), tone(k), tone(k + 1), tone(k + 1)], SKYMID[i])
        lip(P_(j, rows), P_(j + 1, rows), (0, 1, 0), SKYMID[i])
    for j, w in ((0, -1), (n, 1)):
        for k in range(rows): lip(P_(j, k), P_(j, k + 1), (w * cos(SKYMID[i] * 0), 0, 0), SKYMID[i])
    done(f"shard{i}", .01, 1.)
print("SKYMID", [round(a, 3) for a in SKYMID])

# ================================================================== the armoury behind the seam, 6.6 wide, 4.2 high, 1.9 deep, open to +z; the curtain that hides it (its left half from the middle, x -3.6 to 0)
rx, ry, rz = 3.3, 4.2, -1.9
for i in range(4): x0, x1 = -rx + i * rx / 2, -rx + (i + 1) * rx / 2; face([V(x0, 0, rz), V(x1, 0, rz), V(x1, ry, rz), V(x0, ry, rz)], [spot("panel", *z) for z in ((0, 1), (1, 1), (1, 0), (0, 0))], (0, 0, 1), W * 1.25)
for s in (1, -1): face([V(s * rx, 0, 0), V(s * rx, 0, rz), V(s * rx, ry, rz), V(s * rx, ry, 0)], [spot("panel", *z) for z in ((0, 1), (1, 1), (1, 0), (0, 0))], (-s, 0, 0), W * .95)
face([V(-rx, 0, 0), V(rx, 0, 0), V(rx, 0, rz), V(-rx, 0, rz)], [spot("oak", *z) for z in ((0, 0), (1, 0), (1, 1), (0, 1))], (0, 1, 0), W * 1.5); face([V(-rx, ry, 0), V(rx, ry, 0), V(rx, ry, rz), V(-rx, ry, rz)], [spot("oak", *z) for z in ((0, 0), (1, 0), (1, 1), (0, 1))], (0, -1, 0), W * .7)
for y in (1.35, 3.0): box(-rx, rx, y, y + .14, rz, rz + .26, "gold", W * .95, METAL)                 # the racks
for x in (-1.65, 0, 1.65): box(x - .11, x + .11, 0, ry, rz, rz + .20, "oak", W * 1.6)
for x, c, h in ((-2.6, "b4", 3.0), (-1.05, "b2", 2.6), (.75, "b3", 3.0), (2.45, "b1", 2.8)):          # what stays on them
    blade([(0, .01, .01, .01), (h * .74, .17, .17, .05)], c, c=(x, .35, rz + .36), hilt=0., tip=1.); y = .35 + h * .74; box(x - .32, x + .32, y, y + .13, rz + .29, rz + .43, "gold", W * 1.1, METAL); lathe(3, [(.06, y + .1), (.05, y + .55)], "leather", 1, W * 1.6, c=(x, 0, rz + .36))
for x in (-2.55, -.6, .6, 2.55): lathe(4, [(.10, 0), (.10, .5)], "ivory", 1, W * 1.1, c=(x, 0, -.35)); spike((x, .54, -.35), (0, 1, 0), .40, .09, "flame", W * 1.1, MATTE)
done("room", .9, .55)
NF = 9                                                                                           # the curtain: folds, a gold fringe, heavier at the hem
def cur(f, y): x = -3.6 * (1 - f); return V(x, y, .20 * sin(f * NF * pi) * (.75 + .5 * (1 - y / 5.4)) + .05)
for i in range(NF * 1):
    f0, f1 = i / NF, (i + 1) / NF
    for g0, g1 in ((f0, (f0 + f1) / 2), ((f0 + f1) / 2, f1)):
        for y0, y1 in ((0, 1.8), (1.8, 5.4)): p = [cur(g0, y0), cur(g1, y0), cur(g1, y1), cur(g0, y1)]; quad(p, [spot("velvet", *z) for z in ((g0 * 2 % 1.0001, 1 - y0 / 5.4), (g0 * 2 % 1.0001 + .11, 1 - y0 / 5.4), (g0 * 2 % 1.0001 + .11, 1 - y1 / 5.4), (g0 * 2 % 1.0001, 1 - y1 / 5.4))], [W * (.55 + 1.0 * (.5 + 2.2 * x[2])) for x in p], MATTE); quad(p[::-1], [spot("velvet", *z) for z in ((0, .9), (.2, .9), (.2, .1), (0, .1))], W * .42, MATTE)
    p = [cur(f0, -.30), cur(f1, -.30), cur(f1, .10), cur(f0, .10)]; m = cur((f0 + f1) / 2, 0)[2]; face(p, [spot("frieze", *z) for z in ((i % 2 * .5, 1), (i % 2 * .5 + .5, 1), (i % 2 * .5 + .5, 0), (i % 2 * .5, 0))], (0, 0, 1), W * 1.2, LEAF)
keepq = [(f, uv, c, k, d) for f, uv, c, k, d in Q]; done("curtain", .2, .9); Q.extend(([p * V(-1, 1, 1) for p in f][::-1], uv[::-1], c[::-1] if isinstance(c, list) else c, k, d) for f, uv, c, k, d in keepq); done("curtainr", .2, .9)
lathe(6, [(.10, -3.95), (.10, 3.95)], "gold", 1, W, METAL); [lathe(6, [(.10, s * 3.9), (.24, s * 4.02), (.24, s * 4.12), (.12, s * 4.2), (.20, s * 4.42), (0, s * 4.75)], "gold", 1, W * 1.1, METAL, s) for s in (1, -1)]; lx(0, "rail")          # the rail it hangs from, with a ruby at both ends
for s in (1, -1): octa((s * 4.07, 0, .22), .13, "ruby", W * 1.2)
for x in (-3.0, 3.0): tub([((x, .05, 0), .035), ((x, 1.3, 0), .03)], "cord", 3, col=W * 1.1)
done("rail", .2, .8)
tub([((-.24, -.10, .02), .015), ((-.12, .03, .20), .055), ((.12, -.03, .20), .055), ((.24, .10, .02), .015)], "gold", 4, col=W * 1.2, kind=METAL); done("stitch", .2, .9)
# five weapons, each another one. The end that hits is at y 0, the shaft goes up
def shaft(y0, y1, r=.075, cell="oak"): lathe(6, [(r, y0), (r, (y0 + y1) / 2), (r * .9, y1)], cell, 1, W * 1.7); lathe(6, [(r, y1), (r * 1.8, y1 + .08), (0, y1 + .26)], "gold", 1, W, METAL)
spike((0, .95, 0), (0, -1, 0), .95, .13, "steel", W * 2.2, flat=.5); hull([(x, y, z) for z in (-.05, .05) for x, y in ((.10, 1.0), (.12, 1.55))] + [(.62, y, 0) for y in (.72, 1.0, 1.55, 1.84)] + [(.72, 1.28, 0)], "b4", W * 1.05, METAL); spike((-.05, 1.28, 0), (-1, .25, 0), .62, .14, "steel", W * 2.2, flat=.4); lathe(6, [(.11, .9), (.15, 1.28), (.11, 1.7)], "gold", 1, W, METAL); shaft(1.6, 4.5); tub([((.10, 1.9, 0), .05), ((.20, 2.2, .05), .10), ((.16, 2.6, 0), .02)], "velvet", 4, col=W * 1.1); done("halberd", .3, .8)
lathe(8, [(0, 0), (.20, .10), (.32, .42), (.30, .80), (.16, 1.02)], "steel", 2, W * 1.7, METAL); [hull([(cos(a) * r + -sin(a) * w, y, sin(a) * r + cos(a) * w) for r, y, w in ((.22, .12, .05), (.60, .34, .02), (.60, .62, .02), (.24, .96, .05), (.22, .12, -.05), (.60, .34, -.02), (.60, .62, -.02), (.24, .96, -.05))], "gold", W * 1.05, METAL) for a in [T * j / 6 for j in range(6)]]; shaft(1.0, 3.4, .09, "leather"); done("mace", .3, .8)
shaft(.95, 4.5); lathe(6, [(.11, .75), (.14, 1.05), (.10, 1.3)], "gold", 1, W, METAL)                   # the war scythe
sc = [(.02, .82, .16), (.45, .80, .24), (.95, .62, .26), (1.45, .30, .20), (1.80, -.02, .02)]
for (x0, y0, w0), (x1, y1, w1), i in zip(sc, sc[1:], range(4)):
    for s in (1, -1): k0, k1 = .05 * (1 - i / 5), .05 * (1 - (i + 1) / 5); face([V(x0, y0 - w0, 0), V(x1, y1 - w1, 0), V(x1, y1 + w1 * .4, s * k1), V(x0, y0 + w0 * .4, s * k0)], [spot("b2", *z) for z in ((0, i / 4), (0, i / 4 + .25), (1, i / 4 + .25), (1, i / 4))], (0, -.05, s), W, METAL)
    face([V(x0, y0 + w0 * .4, .05 * (1 - i / 5)), V(x1, y1 + w1 * .4, .05 * (1 - (i + 1) / 5)), V(x1, y1 + w1 * .4, -.05 * (1 - (i + 1) / 5)), V(x0, y0 + w0 * .4, -.05 * (1 - i / 5))], [spot("gold", *z) for z in ((0, 0), (1, 0), (1, .2), (0, .2))], (0, 1, 0), W, METAL)
done("scythe", .3, .8)
c = V(0, .48, 0); lump(c, .36, "steel", 14, kind=METAL, col=W * 1.7)                              # the morning star
for d in [(1, 0, 0), (-1, 0, 0), (0, 0, 1), (0, 0, -1), (0, -1, 0)] + [(x, y, z) for x in (-1, 1) for y in (-.8, .8) for z in (-1, 1)]: d = unit(V(d)); spike(c + d * .30, d, .30, .085, "gold", W * 1.1)
lathe(7, [(.12, .8), (.17, .95), (.12, 1.1)], "gold", 1, W, METAL); shaft(1.0, 3.7, .085); done("morning", .3, .8)
blade([(0, .003, .003, .003), (.35, .16, .16, .045), (2.6, .23, .23, .06), (3.05, .24, .24, .065)], "b4", hilt=0., tip=1.)               # the claymore: long grip, arms that slope down, open quatrefoils
for s in (1, -1): tub([((s * .05, 3.12, 0), .085), ((s * .72, 2.86, 0), .065)], "steel", 4, col=W * 1.8, kind=METAL); [octa((s * .80 + dx, 2.84 + dy, 0), .085, "gold", W, METAL) for dx, dy in ((.0, .09), (.09, 0), (0, -.09), (-.09, 0))]
lathe(6, [(.08, 3.1), (.10, 3.5), (.07, 4.15)], "leather", 1, W * 1.6); octa((0, 4.28, 0), .19, "gold", W, METAL); done("claymore", .3, .8)

# ================================================================== the verdict: the block, the headsman (he looks along +z, 4.4 high), his axe
hull([(x, y, z) for x in (-.95, .95) for y, z in ((0, -.62), (0, .62), (.86, -.52), (.86, .52))], "oak", W * 1.25); [box(x - .10, x + .10, 0, .90, -.65, .65, "iron", W * 1.5, METAL) for x in (-.68, .68)]; face([V(-.42, .872, -.40), V(.42, .872, -.40), V(.42, .872, .40), V(-.42, .872, .40)], [spot("velvet", *z) for z in ((0, 0), (.6, 0), (.6, .6), (0, .6))], (0, 1, 0), W * .7); done("block", .4, .75)
# robe in deep folds, steel breast with a gold collar, belt, tabard
def robe(rows, cell, n=16, col=W, deep=.10, v0=1., v1=0.):
    """a cloth hanging in folds: rows of (height, half width, half depth, how deep the folds are)"""
    for (y0, a0, b0, k0), (y1, a1, b1, k1), i in zip(rows, rows[1:], range(99)):
        for j in range(n):
            q = lambda j, y, a, b, k: V(sin(T * j / n) * a * (1 + k * (1 if j % 2 else -1)), y, cos(T * j / n) * b * (1 + k * (1 if j % 2 else -1))); sh = lambda j: W * (1.12 if j % 2 else .62) * V(col); m = V(sin(T * (j + .5) / n), .1, cos(T * (j + .5) / n)); V0, V1 = v0 + (v1 - v0) * i / (len(rows) - 1), v0 + (v1 - v0) * (i + 1) / (len(rows) - 1)
            face([q(j, y0, a0, b0, k0), q(j + 1, y0, a0, b0, k0), q(j + 1, y1, a1, b1, k1), q(j, y1, a1, b1, k1)], [spot(cell, *z) for z in ((j % 4 / 4, V0), (j % 4 / 4 + .25, V0), (j % 4 / 4 + .25, V1), (j % 4 / 4, V1))], m, [sh(j), sh(j + 1), sh(j + 1), sh(j)])
robe([(0, .98, .84, .13), (.9, .80, .66, .11), (1.95, .54, .42, .05)], "robe", col=W * 1.15); lathe(10, [(.56, 1.86), (.60, 1.98), (.56, 2.10)], "gold", 2, W, METAL, sz=.8); octa((0, 1.98, .50), .16, "ruby", W * 1.1, GEM, (1, 1.2, .6))
hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.48, 2.06, .34), (.48, 2.06, -.34), (.74, 2.72, .40), (.74, 2.72, -.38), (.66, 3.16, .24), (.66, 3.16, -.28), (.20, 2.70, .56), (.20, 2.10, .44))], "steel", W * 1.35, METAL); face([V(-.20, 2.08, .462), V(.20, 2.08, .462), V(.20, 2.86, .545), V(-.20, 2.86, .545)], [spot("frieze", *z) for z in ((0, 0), (0, 1), (1, 1), (1, 0))], (0, 0, 1), W * 1.1, METAL)
face([V(-.26, .25, .92), V(.26, .25, .92), V(.24, 1.86, .52), V(-.24, 1.86, .52)], [spot("black", *z) for z in ((0, 1), (1, 1), (1, 0), (0, 0))], (0, 0, 1), W * 1.5); face([V(-.26, .05, .97), V(.26, .05, .97), V(.26, .27, .925), V(-.26, .27, .925)], [spot("frieze", *z) for z in ((0, 1), (.5, 1), (.5, 0), (0, 0))], (0, 0, 1), W * 1.1, METAL)
for s in (1, -1): [hull([(s * x, y - .16 * j, z * (1 + .1 * j)) for x, y, z in ((.52 + .08 * j, 3.36, .30), (.52 + .08 * j, 3.36, -.32), (.98 + .10 * j, 3.16, .34), (.98 + .10 * j, 3.16, -.36), (.56, 3.06, .42), (.56, 3.06, -.44), (1.04 + .10 * j, 2.94, .30), (1.04 + .10 * j, 2.94, -.32))], "steel", W * (1.55, 1.25)[j], METAL) for j in (0, 1)]; octa((s * .80, 3.30, 0), .13, "ruby")
done("body", .6, .66)
# the hood: a deep point that falls back, a mantle over the shoulders, black where a face should be, a thin gold hem
def hood(y, a, b, z0, k=0.): return [V(sin(T * j / 12) * a, y + (.10 * cos(T * j / 12) if k == 0 else k * cos(T * j / 12)), z0 + cos(T * j / 12) * b) for j in range(12)]
Rn = [hood(3.02, .78, .62, 0), hood(3.24, .52, .46, .02), hood(3.44, .46, .46, .05), hood(3.78, .47, .50, .06), hood(4.10, .36, .40, .02), hood(4.36, .17, .20, -.10), hood(4.52, .02, .02, -.30)]
for i, (r0, r1) in enumerate(zip(Rn, Rn[1:])):
    for j in range(12):
        k = (j + 1) % 12; front = j in (0, 11) and 1 <= i <= 3
        if front: continue
        face([r0[j], r0[k], r1[k], r1[j]], [spot("robe", *z) for z in ((j / 12, 1 - i / 6), ((j + 1) / 12, 1 - i / 6), ((j + 1) / 12, 1 - (i + 1) / 6), (j / 12, 1 - (i + 1) / 6))], (r0[j] + r1[k]) / 2 - V(0, (r0[j][1] + r1[k][1]) / 2, 0) + V(0, .1, 0), W * (1.25, 1.1, 1.1, 1.15, 1.25, 1.3)[i])
o = [Rn[1][11], Rn[1][0], Rn[1][1], Rn[2][1], Rn[3][1], Rn[4][1], Rn[4][0], Rn[4][11], Rn[3][11], Rn[2][11]]
tub([(p + V(0, 0, .03), .045) for p in o + o[:1]], "gold", 4, kind=METAL, col=W * 1.1)
face([V(-.30, 3.22, .20), V(.30, 3.22, .20), V(.28, 4.10, .18), V(-.28, 4.10, .18)], [spot("dark", *z) for z in ((0, 0), (1, 0), (1, 1), (0, 1))], (0, 0, 1)); [face([V(s * .24, 3.24, .48), V(s * .24, 3.24, .18), V(s * .22, 4.12, .16), V(s * .22, 4.12, .40)], [spot("dark", *z) for z in ((0, 0), (1, 0), (1, 1), (0, 1))], (-s, 0, 0)) for s in (1, -1)]
for s in (1, -1): face([V(s * .06, 3.70, .23), V(s * .17, 3.74, .23), V(s * .17, 3.79, .23), V(s * .06, 3.74, .23)], [spot("ember", *z) for z in ((.2, .2), (.8, .2), (.8, .8), (.2, .8))], (0, 0, 1), W * 1.2)
done("hood", .5, .72)
# upper arm and forearm: y runs down along the limb, 1.0 and 1.0 long
robe([(-.02, .24, .26, .0), (.55, .25, .27, .05), (1.02, .20, .20, .0)], "robe", 8, W * 1.1); lathe(6, [(.20, .86), (.27, 1.0), (.20, 1.14)], "steel", 1, W * 1.7, METAL); done("upper", .3, .8)
lathe(7, [(.17, 0), (.22, .30), (.18, .78)], "steel", 1, W * 1.6, METAL); lathe(7, [(.19, .74), (.31, .62), (.30, .56)], "gold", 1, W, METAL); hull([(x, y, z) for x, y, z in ((.13, .78, .14), (-.13, .78, .14), (.13, .78, -.14), (-.13, .78, -.14), (.18, .98, .17), (-.18, .98, .17), (.18, .98, -.17), (-.18, .98, -.17), (.13, 1.16, .14), (-.13, 1.16, .14), (.13, 1.16, -.14), (-.13, 1.16, -.14))], "iron", W * 1.5, METAL); done("fore", .3, .8)
# the axe: shaft along y from 0 (its end) to 3.5, the edge looks along +z, 2.1 high
lathe(6, [(.075, 0), (.08, 1.7), (.075, 3.5)], "leather", 1, W * 1.7); lathe(6, [(0, -.22), (.15, -.12), (.10, .04)], "gold", 1, W, METAL); [lathe(6, [(.085, y), (.12, y + .06), (.085, y + .12)], "gold", 1, W, METAL) for y in (.9, 1.9, 2.4)]
ed = [(2.05, .92, .0), (2.35, 1.22, .0), (2.95, 1.34, .0), (3.55, 1.22, 0), (3.95, .92, 0)]; ro = [(2.72, .10), (2.76, .34), (3.0, .42), (3.22, .34), (3.26, .10)]
for (y0, z0, _), (y1, z1, _), (a0, b0), (a1, b1), i in zip(ed, ed[1:], ro, ro[1:], range(4)):
    for s in (1, -1): face([V(s * .11, a0, b0), V(0, y0, z0), V(0, y1, z1), V(s * .11, a1, b1)], [spot("b4", *z) for z in ((.45, i / 4), (1, i / 4), (1, i / 4 + .25), (.45, i / 4 + .25))], (s, 0, .1), W * 1.02, METAL)
face([V(.11, 2.72, .10), V(-.11, 2.72, .10), V(0, 2.05, .92), V(0, 2.05, .92)], [spot("steel", *z) for z in ((0, 0), (1, 0), (.5, 1), (.5, 1))], (0, -1, -.6), W * 1.6, METAL); face([V(.11, 3.26, .10), V(-.11, 3.26, .10), V(0, 3.95, .92), V(0, 3.95, .92)], [spot("steel", *z) for z in ((0, 0), (1, 0), (.5, 1), (.5, 1))], (0, 1, -.6), W * 1.9, METAL)
hull([(x, y, z) for x in (-.15, .15) for y, z in ((2.62, .14), (2.62, -.16), (3.36, .14), (3.36, -.16))], "gold", W, METAL); octa((0, 3.0, .14), .22, "ruby", W * 1.15, GEM, (1, 1.3, 1.2)); spike((0, 3.0, -.14), (0, .12, -1), .62, .17, "steel", W * 1.9); spike((0, 3.45, 0), (0, 1, 0), .5, .10, "gold", W); done("axe", .4, .8)

# ================================================================== the perfume: a round ribbed flask of gold with a window of red, its ruby stopper; a courtier of mist; two half masks
lathe(12, [(.30, 0), (.34, .06), (.22, .12)], "gold", 3, W, METAL); lathe(12, [(.22, .12), (.46, .26), (.60, .52), (.58, .78), (.40, 1.0), (.17, 1.12)], "frieze", 4, W * 1.05, METAL, v=[(0, .2), (.2, .5), (.5, .75), (.75, .95), (.9, 1)]); [octa((sin(T * j / 6) * .60, .60, cos(T * j / 6) * .60), .15, "ruby", W * 1.2, GEM, (1, 1.3, 1)) for j in range(6)]
lathe(8, [(.17, 1.12), (.14, 1.30), (.24, 1.36), (.24, 1.44), (.12, 1.46)], "gold", 2, W, METAL); tub([((0, 1.36, .20), .05), ((0, 1.42, .42), .045), ((0, 1.40, .50), .06)], "gold", 5, kind=METAL); tub([((0, 1.38, -.20), .04), ((.04, 1.24, -.42), .04), ((.0, .98, -.52), .035)], "leather", 4, col=W * 1.4); lump((0, .84, -.56), .17, "velvet", 12); done("flask", .3, .78)
hull([unit(V(cos(T * j / 6) * cos(b), sin(b), sin(T * j / 6) * cos(b))) * .24 + V(0, .28, 0) for j in range(6) for b in (-.55, .45)] + [V(0, .62, 0)], "ruby", W * 1.2, GEM); lathe(6, [(.07, -.10), (.09, .04), (.16, .08)], "gold", 1, W, METAL); done("stopper", .2, .85)
def fxr(rows, n, z0=0., c0=RUB, c1=LIT, cell="fx_bust"):
    for (y0, a0, b0, d0), (y1, a1, b1, d1), i in zip(rows, rows[1:], range(99)):
        for j in range(n):
            q = lambda j, y, a, b, d: V(sin(T * j / n) * a, y, d + cos(T * j / n) * b); fo = lambda j: 1 - abs(j / n * 4 % 2 - 1); m = V(sin(T * (j + .5) / n), .05, cos(T * (j + .5) / n)); v = lambda y: 1 - (y % 2.2) / 2.2
            face([q(j, y0, a0, b0, d0), q(j + 1, y0, a0, b0, d0), q(j + 1, y1, a1, b1, d1), q(j, y1, a1, b1, d1)], [spot(cell, *z) for z in ((fo(j), 1 - i / (len(rows) - 1)), (fo(j + 1), 1 - i / (len(rows) - 1)), (fo(j + 1), 1 - (i + 1) / (len(rows) - 1)), (fo(j), 1 - (i + 1) / (len(rows) - 1)))], m, [mix(c0, c1, k) for k in (y0 / 2.6, y0 / 2.6, y1 / 2.6, y1 / 2.6)], GEM)
fxr([(0, 1.0, .90, 0), (.35, .84, .74, 0), (.95, .50, .42, 0), (1.35, .30, .25, 0), (1.62, .46, .30, 0), (1.92, .52, .28, 0), (2.06, .30, .22, 0), (2.18, .14, .14, .02)], 10, c0=V(.50, .02, .08), c1=V(.95, .16, .22))          # skirt, waist, shoulders
fxr([(2.14, .10, .10, .02), (2.24, .60, .52, .02), (2.30, .58, .50, .02), (2.30, .10, .10, .02)], 12, c0=V(.9, .3, .3), c1=V(1, .6, .5))                                                              # the wide ruff
fxr([(2.28, .13, .13, .02), (2.42, .22, .24, .04), (2.62, .25, .27, .04), (2.82, .22, .25, .02), (2.98, .05, .06, 0)], 9, c0=V(.8, .1, .16), c1=V(.95, .2, .26))
fxr([(2.62, .30, .28, -.10), (2.90, .34, .30, -.12), (3.16, .24, .24, -.16), (3.30, .02, .02, -.18)], 8, c0=V(.40, .02, .07), c1=V(.62, .04, .10)); done("court", .3, .85)
def mask(name, feathers, horn):
    """half a face in gold, curved, with real holes for the eyes; it hangs before the face at (0, 2.64)"""
    q = lambda u, v: V(u * .40, 2.66 + v * .22 + (.05 * u * u), .34 - .26 * u * u + (.09 * math.exp(-(u / .16) ** 2) * (1 - max(0, v)))); us = [-1, -.72, -.34, -.12, .12, .34, .72, 1]; top = [.55, .85, .80, .62, .62, .80, .85, .55]; low = [-.10, -.75, -.72, -1.05, -1.05, -.72, -.75, -.10]
    for i in range(7):
        parts = [(low[i], low[i + 1], -.28, -.28), (.24, .24, top[i], top[i + 1])] if i in (1, 5) else [(low[i], low[i + 1], top[i], top[i + 1])]
        for a, b, c, d in parts:
            f = [q(us[i], a), q(us[i + 1], b), q(us[i + 1], d), q(us[i], c)]; uv = [spot("mask", .5 + u * .5, .5 - v * .5) for u, v in ((us[i], a), (us[i + 1], b), (us[i + 1], d), (us[i], c))]; face(f, uv, (0, 0, 1), W * 1.15, METAL); face([p - V(0, 0, .03) for p in f], uv, (0, 0, -1), W * .5, METAL)
        if i in (1, 5): face([q(us[i], -.28) - V(0, 0, .03), q(us[i + 1], -.28) - V(0, 0, .03), q(us[i + 1], .24) - V(0, 0, .03), q(us[i], .24) - V(0, 0, .03)], [spot("dark", *z) for z in ((0, 0), (1, 0), (1, 1), (0, 1))], (0, 0, 1))
    for x, a, l, w in feathers: d = V(sin(a), cos(a), -.22); s = V(cos(a), -sin(a), 0) * w; o = V(x, 2.84, .22 - x * x); p = o + d * l * .55; e = o + d * l + V(0, -.10 * l, -.32 * l); quad([o - s * .5, o + s * .5, p + s, p - s], [spot("feather", *z) for z in ((0, 1), (1, 1), (1, .45), (0, .45))], W * 1.1, LEAF); quad([p - s, p + s, e + s * .6, e - s * .6], [spot("feather", *z) for z in ((0, .45), (1, .45), (1, 0), (0, 0))], W * 1.2, LEAF)
    octa((0, 2.88, .36), .075, "ruby", W * 1.2, GEM)
    if horn: spike((0, 2.62, .42), (0, -.5, 1), .42, .10, "mask", W * 1.05)          # a beak
    done(name, .15, .9)
mask("maska", [(-.30, -.75, .75, .15), (-.15, -.36, .95, .17), (0, 0, 1.08, .18), (.15, .36, .95, .17), (.30, .75, .75, .15)], False); mask("maskb", [(.26, .30, 1.25, .20), (.34, .68, 1.0, .18), (.30, 1.05, .72, .15)], True)
TAIL = TAIL.replace("The Granite Warden's solid things", "The solid things of nine attacks of the Crimson Sovereign").replace("granite_warden/kit/make_kit.py", "crimson_sovereign/kit/crimsona_make.py").replace("GraniteModels", "CrimsonAModels").replace("kit.blend", "crimsona_kit.blend")
exec(TAIL)
