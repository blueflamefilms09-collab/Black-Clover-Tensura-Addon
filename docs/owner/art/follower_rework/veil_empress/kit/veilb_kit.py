"""Models the solid things of the Veil-Dancer Empress's nine attacks of section veilb in Blender (bpy), saves veilb.blend beside this file and writes VeilBModels.java.
  <python with bpy> veilb_kit.py <VeilBModels.java to write> <magic_kit_veilb.png>"""
from veilb_lib import *
import veilb_lib as L_
sin, cos, pi = math.sin, math.cos, math.pi
def pic(p, cell, sub=(0, 0, 1, 1), col=W, kind=LEAF):
    """a whole picture of the sheet on four corners: lower left, lower right, upper right, upper left as you look at it; sub = the part of it (x, y from its top left, wide, high)"""
    x, y, a, b = AT[cell]; e = .6; l, r, t, o = x + a * sub[0] + e, x + a * (sub[0] + sub[2]) - e, y + b * sub[1] + e, y + b * (sub[1] + sub[3]) - e; quad([V(q) for q in p], [(l, o), (r, o), (r, t), (l, t)], col, kind)
def strip(rows, cell, col=W, kind=LEAF, turn=False):
    """a long picture over rows of (left, right), from its foot to its top; turn = the picture lies on its side"""
    n = len(rows) - 1
    for i in range(n):
        (a, b), (d, c) = rows[i], rows[i + 1]; f = 1 - (i + 1) / n
        if turn: x, y, w, h = AT[cell]; q = lambda s, t: (x + .3 + (w - .6) * t, y + .3 + (h - .6) * s); quad([V(a), V(b), V(c), V(d)], [q(0, i / n), q(1, i / n), q(1, (i + 1) / n), q(0, (i + 1) / n)], col, kind)
        else: pic((a, b, c, d), cell, (0, f, 1, 1 / n), col, kind)
def leaf(p, along, face_, l, w, cell, col=W, bend=.0):
    """a cut-out petal: foot at p, `along` = where its tip points, `face_` = the way it looks"""
    a = unit(V(along)); n = unit(V(face_) - a * (V(face_) @ a)); s = np.cross(a, n) * w / 2; p = V(p); e = a * l + n * bend; pic((p - s, p + s, p + e + s, p + e - s), cell, col=col)
def cup(p, along, face_, l, w, cell, col=W, bend=.2, n=2):
    """the same with a bend: n lengths"""
    a = unit(V(along)); f = unit(V(face_) - a * (V(face_) @ a)); s = np.cross(a, f) * w / 2; p = V(p); rows = [(p + a * l * k / n + f * bend * (k / n) ** 2 * l - s, p + a * l * k / n + f * bend * (k / n) ** 2 * l + s) for k in range(n + 1)]; strip(rows, cell, col)
def flower(c, n, r, cells=("petal1", "petal0"), rows=((6, 1., .15), (5, .66, .55)), heart="peony", turn=0.):
    """an open blossom looking along n"""
    n = unit(V(n)); a = unit(np.cross(n, V(0, 1, 0) if abs(n[1]) < .9 else V(1, 0, 0))); b = np.cross(n, a); c = V(c)
    for j, (k, s, up) in enumerate(rows):
        for i in range(k): g = T * (i + .5 * j) / k + turn; d = a * cos(g) + b * sin(g); leaf(c + n * .04 * j * r + d * r * .08, d + n * up, n - d * up, r * s, r * s * 1.12 * (6 / k) ** .5, cells[j % len(cells)])
    if heart: s = r * .34; q = c + n * r * .22; pic((q - a * s - b * s, q + a * s - b * s, q + a * s + b * s, q - a * s + b * s), heart)
def count(): return len(L_.Q)
# ================================================================== Full Moon Draw
# the full moon, radius 1, its poles before and behind (z) so that it can be drawn out to an arrow; both sides show the palace
N, M = 12, 16; x0, y0, w_, h_ = AT["moon"]
for i in range(N):
    for j in range(M):
        q, uv, c = [], [], []
        for a, b in ((i, j), (i, j + 1), (i + 1, j + 1), (i + 1, j)):
            th, g = pi * a / N, T * b / M; q.append(V(sin(th) * sin(g), -sin(th) * cos(g), -cos(th))); up = 1 - abs(((b / M) * 2) % 2 - 1) if False else (b / M * 2 if b <= M / 2 else 2 - b / M * 2); uv.append((x0 + .4 + (w_ - .8) * a / N, y0 + .4 + (h_ - .8) * (1 - up))); c.append(V(1, .97, .97) * (.70 + .30 * min(1, up * 1.5)) * (1 - .06 * abs(cos(th)) ** 3))
        n = np.cross(q[1] - q[0], q[2] - q[0]) + np.cross(q[2] - q[0], q[3] - q[0])
        if n @ sum(q) < 0: q, uv, c = q[::-1], uv[::-1], c[::-1]
        quad(q, uv, c, GEM)
MODELS["moon"] = (list(L_.Q), .5, .8); L_.Q.clear()                         # not turned by lower(): it is never cut
# a new moon: a thin sickle, silver before, rose lacquer on its back; radius 1, opening to +x
K_ = 11
for i in range(K_):
    a, b = (pi * (.5 + .97 * (2 * k / K_ - 1) * .5) + pi / 2 for k in (i, i + 1)); th = lambda g: .02 + .44 * max(0, sin((g - pi * .515) / .97)) ** .8; o = lambda g, z=0.: V(cos(g), sin(g), z); q = lambda g, z=0.: V(cos(g) * (1 - th(g)), sin(g) * (1 - th(g)), z); m = lambda g, z: V(cos(g) * (1 - th(g) * .5), sin(g) * (1 - th(g) * .5), z * (.3 + 2.4 * th(g)))
    for s in (.10, -.10):
        for e, f in ((o, m), (m, q)): P = [e(a, s if e is m else 0), e(b, s if e is m else 0), f(b, s if f is m else 0), f(a, s if f is m else 0)] if True else 0; fc = (V(.62, .24, .46), V(1, .97, .98)) if e is o else (V(1, .97, .98), V(.72, .66, .88)); C = [fc[0], fc[0], fc[1], fc[1]]; n_ = np.cross(P[1] - P[0], P[2] - P[0]) + np.cross(P[2] - P[0], P[3] - P[0]); X0, Y0 = AT["pearl"][:2]; uv_ = [(X0 + 12 + q_ % 2, Y0 + 12 + q_ // 2) for q_ in range(4)]; quad(P if n_[2] * s > 0 else P[::-1], uv_, C if n_[2] * s > 0 else C[::-1], GEM)
done("sickle", .4, .7)
# the head of the great arrow, along +z: four horned blades round a pearl spike, plum rims
def blade(w1=1.45):
    r = lambda z, x, t: V(x, t, z); ax = [(3.3, .0), (1.9, .30), (.55, .36), (-.1, .34)]; ou = [(3.3, .0), (1.75, .58), (.35, 1.02 * w1 / 1.45), (-1.0, w1)]; mi = [(3.3, .0), (1.80, .44), (.45, .74), (-.62, 1.12)]
    for s in (1, -1):
        for i in range(3):
            A, B = (V(ax[k][1], .10 * s, ax[k][0]) for k in (i, i + 1)); C, D = (V(mi[k][1], .07 * s, mi[k][0]) for k in (i, i + 1)); E_, F = (V(ou[k][1], 0, ou[k][0]) for k in (i, i + 1))
            face([A, B, D, C] if i else [A, B, D], "steel", W, METAL, k=12, out=(0, s, 0)); face([C, D, F, E_] if i else [C, D, F], "rosed" if i < 2 else "rosep", W, METAL, k=12, out=(0, s, 0))
        face([V(ax[3][1], .1 * s, ax[3][0]), V(mi[3][1], .07 * s, mi[3][0]), V(mi[2][1], 0, mi[2][0] - .25)], "plum", W, k=12, out=(0, s, -1))
for k in range(4): i0 = count(); blade(1.45 if k % 2 == 0 else 1.2); shift(i0, turn=rot("z", 90 * k))
loft(rings([(-.5, .50, .50), (.1, .58, .58), (1.2, .36, .36), (2.3, .16, .16), (3.45, .01, .01)], 8, axis="z"), "pearl", W, METAL, k=12, caps=(True, False)); loft(rings([(-.75, .66, .66), (-.35, .74, .74), (-.05, .62, .62)], 8, axis="z"), "gold", W, METAL, k=12)
done("arrowhead", .6, .7)
# one of the four vanes at its tail: long swan feathers with gold ribs, foot on the axis, from z 0 (front) to -3.2; it stands along +y
for i, (z, l, h) in enumerate(((-.15, 1.9, 1.05), (-.95, 2.1, 1.35), (-1.75, 2.2, 1.55))):
    for s in (1, -1):
        a, b, c, d = V(.05 * s, .35, z), V(.05 * s, .30, z - .95), V(.02 * s, h, z - l), V(.03 * s, h * .82, z - l * .52); face([a, b, c, d], ("rosep", "pale", "steel")[i], W, METAL, k=16, out=(s, 0, 0), along=(0, 1, -.8))
    tube([((0, .35, z), .07), ((0, h * .86, z - l * .56), .05), ((0, h + .06, z - l - .1), .015)], "gold", W, METAL, n=4, k=20)
done("vane", .4, .7)
# ================================================================== Petal Storm: a peacock of rose petals. The parts hang at their joints
loft(rings([(-1.75, .22, .22, 0, 2.95), (-1.25, .62, .55, 0, 2.80), (-.45, .98, .92, 0, 2.62), (.45, 1.02, 1.05, 0, 2.72), (1.05, .74, .82, 0, 3.10), (1.35, .46, .52, 0, 3.50)], 10, axis="z"), "rosed", W, k=13, along=(0, .4, 1))
for j, (z, y, rx, ry, l) in enumerate(((-1.15, 2.80, .66, .60, .95), (-.60, 2.66, .94, .88, 1.0), (.0, 2.64, 1.03, 1.0, 1.0), (.55, 2.76, 1.0, 1.02, .95), (1.0, 3.05, .78, .85, .85))):
    for i in range(7):
        g = T * (i + .5 * (j % 2)) / 7; n = V(sin(g), cos(g), 0); p = V(n[0] * rx, y + n[1] * ry, z + .35); cup(p, V(n[0] * .16, n[1] * .16, -1), n, l, .92, ("petal0", "petal1", "petal2")[(i + j) % 3], bend=-.14)
for s in (1, -1):
    tube([((.42 * s, 2.0, .15), .20), ((.44 * s, 1.35, .02), .10), ((.44 * s, .12, .18), .075)], "gold", W, METAL, n=5, k=14)
    for a in (-.6, 0, .6, 3.14): beam_ = [((.44 * s, .10, .18), .08), ((.44 * s + sin(a) * .5, .04, .18 + cos(a) * .55), .02)]; tube(beam_, "gold", W, METAL, n=4, k=14)
done("bird", 1.0, .5)
# neck: from its joint up and forward in an S, darker and smooth, a ruff of petals at its foot
way = [((0, -.25, -.12), .62), ((0, .45, .28), .47), ((0, 1.15, .30), .33), ((0, 1.85, .10), .25), ((0, 2.45, .16), .23)]
tube(way, "plum", V(1.1, 1., 1.1), METAL, n=8, k=14)
for j, (y, z, r, l) in enumerate(((.0, .02, .58, .85), (.50, .28, .47, .75), (1.0, .30, .37, .62), (1.45, .22, .31, .5))):
    for i in range(6): g = T * (i + .5 * (j % 2)) / 6; n = V(sin(g), 0, cos(g)); cup(V(n[0] * r, y + .30, z + n[2] * r), V(n[0] * .22, -1, n[2] * .22), n, l, .56 - .05 * j, ("petal1", "petal0")[(i + j) % 2], bend=.12)
done("birdneck", .8, .55)
lump((0, .16, .12), (.30, .30, .38), "plum", 18, V(1.15, 1, 1.15), METAL, wild=.03, k=18); hull([(-.11, .20, .40), (.11, .20, .40), (0, .30, .42), (0, .02, .44), (0, .06, 1.02)], "gold", W, METAL, k=20)
for s in (1, -1):
    face([(.27 * s, .10, .05), (.25 * s, .08, .34), (.24 * s, .25, .36), (.26 * s, .32, .06)], "pale", W, k=20, out=(s, 0, 0)); hull([(.26 * s + a * .02, .19 + b * .07, .22 + c * .08) for a in (-1, 1) for b, c in ((1, 0), (0, 1), (-1, 0), (0, -1))], "hair", W, GEM, k=20)
for i in range(5):
    a = (i - 2) * .30; e = V(sin(a) * .62, .42 + cos(a) * .74, -.14 - .10 * abs(i - 2)); tube([((sin(a) * .10, .40, .02), .030), (e, .018)], "gold", W, METAL, n=3, k=20); d = unit(e - V(0, .4, 0)); leaf(e - d * .06, d, (0, 0, 1), .40, .34, "petal0"); leaf(e - d * .06, d, (1, 0, 0), .40, .34, "petal1")
done("birdhead", .5, .65)
# a wing, folded along the flank, its joint at the shoulder; long petals in three rows, gold at the bend
for j, (l, n, w) in enumerate(((2.5, 4, .72), (1.75, 4, .74), (1.05, 4, .70))):
    for i in range(n): a = -.12 - .20 * i - .05 * j; cup((.10 + .05 * j, .32 - .20 * i, .10 - .10 * i), (.10, a, -1), (1, .25, 0), l * (1 - .08 * i), w, ("petal1", "petal0", "petal2")[j], bend=-.10)
tube([((.06, .42, .30), .16), ((.16, .46, -.25), .13), ((.18, .30, -.70), .05)], "gold", W, METAL, n=5, k=16)
done("birdwing", .6, .6)
# a feather of the great wheel: foot at 0, along +y, it looks along +z and bends back; its eye is an open peony with gold tips
H_ = 6.1; bow_ = lambda k: V(0, H_ * k, -.55 * k * k); rows = [(bow_(k) + V(-w, 0, .10 if w > .3 else 0), bow_(k) + V(w, 0, .10 if w > .3 else 0)) for k, w in ((.0, .08), (.30, .30), (.62, .50), (.92, .62))]
for i, (cell, off) in enumerate((("feather", 0), ("feather", 1), ("feather", 2))): (a, b), (d, c) = rows[i], rows[i + 1]; m0, m1 = bow_((.0, .30, .62)[i]) + V(0, 0, .07), bow_((.30, .62, .92)[i]) + V(0, 0, .07); pic((a, m0, m1, d), "feather", (0, .33 * (2 - i), .5, .33), W * (.80 + .1 * i)); pic((m0, b, c, m1), "feather", (.5, .33 * (2 - i), .5, .33), W * (.80 + .1 * i))
tube([(bow_(0) + V(0, 0, .08), .075), (bow_(.5) + V(0, 0, .09), .055), (bow_(.93) + V(0, 0, .09), .035)], "gold", W, METAL, n=3, k=14)
flower(bow_(.985) + V(0, 0, .10), (0, .10, 1), 1.02, ("petal2", "petal1", "petal0"), ((7, 1., .10), (6, .74, .38), (5, .48, .8)), "peony")
done("plume", .5, .7)
for s in (0,): cup((0, 0, 0), (0, 1, 0), (0, 0, 1), 3.0, 1.05, "petal1", bend=-.05, n=2); cup((0, 0, .06), (0, 1, 0), (0, 0, 1), 1.9, .70, "petal0", bend=-.04, n=1)
done("underplume", .3, .8)
# one thick petal of the storm: a cupped leaf with two sides and a gold rim
for z, cell in ((.05, "petal0"), (-.05, "petal2")): cup((0, -.5, z), (0, 1, 0), (0, 0, 1), 1.0, .86, cell, bend=.22, n=2)
done("petal", .3, .8)
# ================================================================== the hands of the moon seamstress (and of the empress): along +y, the palm looks along +z, thumb at +x
loft(rings([(-.75, .25, .19), (-.10, .27, .20), (.22, .40, .23), (.75, .56, .24), (1.36, .55, .15)], 9, sq=.25), "skin", W, k=16)
hull([(.30, .12, .06), (.52, .60, .10), (.30, .62, .26), (.20, .20, .24), (.46, .30, .22), (.56, .55, -.08)], "skin", W * .98, k=16)
shade(lambda p: .84 + .16 * min(1, max(0, (p[1] + .7) / 1.2))); done("palm", .5, .62)
loft(rings([(-.08, .112, .118), (.04, .140, .146), (.36, .118, .125), (.66, .118, .125)], 6), "skin", W, k=18, caps=(False, False)); done("finger", .3, .72)
loft(rings([(-.06, .10, .11), (.06, .124, .130), (.34, .100, .104), (.60, .02, .024)], 6, turn=0), "skin", W, k=18, caps=(False, False)); face([(-.062, .27, -.112), (.062, .27, -.112), (.034, .58, -.062), (-.034, .58, -.062)], "rosep", W, GEM, k=20, out=(0, 0, -1)); done("fingertip", .3, .78)
# her wide sleeve: open to the hand (+y), rose brocade with a gold hem, plum lining, its long corner hangs to -z... the end is burnt away while drawing
R_ = lambda y, a, b, z: [(cos(T * j / 10) * a, y, z + sin(T * j / 10) * b * (1.55 if sin(T * j / 10) < 0 else 1)) for j in range(10)]
i0 = count(); loft([R_(.10, .74, .62, 0), R_(-.30, .80, .72, -.04), R_(-1.2, .78, .66, -.05), R_(-2.6, .82, .60, 0), R_(-4.2, .9, .62, 0)], "brocade", W, k=12, caps=(False, False)); loft([R_(.16, .78, .66, 0), R_(-.10, .82, .72, 0)], "gold", W, METAL, k=14, caps=(False, False))
def inside(g, h, cell, col):
    for j in range(10): q = [V(g[j]), V(g[(j + 1) % 10]), V(h[(j + 1) % 10]), V(h[j])]; m = sum(q) / 4; face(q, cell, col, k=10, out=(-m[0], 0, -m[2]))
inside(R_(.14, .72, .60, 0), R_(-.9, .50, .42, 0), "plum", W * 1.1); loft([R_(-.9, .50, .42, 0), R_(-.95, .02, .02, 0)], "plum", W * .5, k=10, caps=(False, False)); done("sleeve", .8, .6)
# silver needle, point at 0, 3.4 long, a real eye
loft(rings([(0, .004, .004), (.5, .045, .045), (2.6, .072, .072), (2.95, .085, .085)], 6), "steel", W * 1.0, METAL, k=16, caps=(False, True)); tube([((0, 2.93, 0), .05), ((.12, 3.10, 0), .05), ((.10, 3.42, 0), .05), ((0, 3.55, 0), .05), ((-.10, 3.42, 0), .05), ((-.12, 3.10, 0), .05), ((0, 2.93, 0), .05)], "gold", W, METAL, n=4, k=16); done("needle", .2, .85)
# what holds the moon as a lamp: cap and foot of gold with a scalloped rim, four stays, a hook on a chain, a tassel. The moon in it has radius 1
loft(rings([(.84, .66, .66), (.98, .60, .60), (1.12, .34, .34), (1.34, .12, .12), (1.46, .05, .05)], 10), "gold", W, METAL, k=16); loft(rings([(-1.30, .10, .10), (-1.12, .30, .30), (-.90, .56, .56), (-.80, .62, .62)], 10), "gold", W, METAL, k=16)
for i in range(10): a = T * (i + .5) / 10; leaf((cos(a) * .64, .92, sin(a) * .64), (cos(a) * .7, -1, sin(a) * .7), (cos(a), .5, sin(a)), .36, .42, "petal1")
for i in range(4): a = T * i / 4 + .4; tube([((cos(a) * r, y, sin(a) * r), .035) for y, r in ((.88, .62), (.45, 1.0), (0, 1.09), (-.45, 1.0), (-.84, .60))], "gold", W, METAL, n=3, k=16)
for i in range(3): y = 1.56 + i * .34; s = i % 2; q = lambda a: (sin(a) * .10 * s, y + cos(a) * .19, sin(a) * .10 * (1 - s)); tube([(q(T * k / 4), .035) for k in range(5)], "gold", W, METAL, n=3, k=16)
tube([((0, -1.28, 0), .12), ((0, -1.46, 0), .16), ((0, -1.55, 0), .10)], "rosep", W, n=6, k=16); loft(rings([(-2.35, .17, .17), (-2.0, .15, .15), (-1.55, .06, .06)], 6), "rosed", W, k=16, along=(0, 1, 0)); done("lampholder", .5, .65)
# a small button of moonstone with a gold rim, looks along +z
def disc(r0, z0, r1, z1, n, cell, col=W, kind=METAL): loft([[(cos(T * j / n) * r, sin(T * j / n) * r, z) for j in range(n)] for r, z in ((r0, z0), (r1, z1))], cell, col, kind, k=20)
disc(.24, -.04, .24, .05, 10, "gold"); disc(.19, .05, .15, .09, 8, "pearl")
for x, y in ((.05, .05), (-.05, .05), (.05, -.05), (-.05, -.05)): face([(x + a * .022, y + b * .022, .095) for a, b in ((-1, -1), (1, -1), (1, 1), (-1, 1))], "plum", W, out=(0, 0, 1))
done("button", .2, .8)
# the silver sewing box and its lid
box(-.30, .30, 0, .20, -.20, .20, "steel", W, METAL, k=30, only=("-x", "+x", "-z", "+z", "-y")); box(-.26, .26, .10, .13, -.16, .16, "brocade", W, k=30, only=("+y",)); box(-.32, .32, .16, .20, -.22, .22, "gold", W, METAL, k=30, only=("-x", "+x", "-z", "+z")); tube([((-.12, .12, 0), .07), ((-.12, .30, 0), .07)], "rosep", W, n=6, k=30); tube([((.10, .12, .04), .07), ((.10, .28, .04), .07)], "pearl", W, n=6, k=30); done("sewbox", .2, .7)
box(-.31, .31, 0, .05, 0, .42, "steel", W, METAL, k=30); disc_ = [(cos(T * j / 6) * .10, .05 + .05 * k, .21 + sin(T * j / 6) * .10) for k in (0, 1) for j in range(6)]; hull(disc_, "gold", W, METAL, k=30); done("boxlid", .2, .8)
exec(open(os.path.join(HERE, "veilb_hall.py")).read()) if os.path.exists(os.path.join(HERE, "veilb_hall.py")) else None
exec(open(os.path.join(HERE, "veilb_small.py")).read()) if os.path.exists(os.path.join(HERE, "veilb_small.py")) else None
write(*sys.argv[1:3], "The Veil-Dancer Empress's solid things for the attacks of VeilBMoves")
