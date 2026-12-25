"""The covers of the named owners' books, each drawn after that character's own grimoire in the anime (Lucius: the manga). The pictures were studied on the English Black Clover wiki
(File:<Name> grimoire.png), laid flat and measured on the grid used here (x -5.3 .. 5.3, y -6.7 .. 6.7, the middle of the cover is 0, 0); they were never copied or committed.
docs/owner/grimoires/CANON_BOOKS.md says what each book looks like there. Used by grimoire_designs.py.

A cover has these inks, the later ones over the earlier: lo a sunk field, c.two, c.tri, c.qua, c.qui the second to fifth colour, c.dark dark lines, c.one the metal, which stands up from the leather in the game.
"""
import math
import random

import numpy as np

from grimoire_designs import TAU, Pen, arc, bez, corners4, curl, lo, ngon, pol, rose

PI = math.pi
CANON_LAYOUT = {}
# id: (sign of the magic, (body, leather, border, layout, settings, handwriting, signs on the circle), (cover, metal, second, third, fourth, fifth colour, leaves), (x, y, size) of the leaves)
BOOK = {}


def book(id, sgn, body, leather, hand, n, cover, metal, second=None, third=None, fourth=None, fifth=None, leaves=None, at=(0, 0, .8)):
    def reg(f):
        CANON_LAYOUT["canon_" + id] = f
        BOOK[id] = (sgn, (body, leather, "none", "canon_" + id, {}, hand, n), (cover, metal, second, third, fourth, fifth, leaves), at)
        return f
    return reg


# ------------------------------------------------------------------ parts
def both(f):
    f(lambda q: q); f(lambda q: [(y, x) for x, y in q])


def loop(q): return list(q) + [q[0]]


def groove(p, pts, w, g=.36):
    """A band with a line pressed along its middle."""
    p.s(pts, w); p.s(pts, w * g, v=0)


def inset(q, d):
    """A convex or gently bent outline, d further in."""
    a = sum(q[i][0] * q[(i + 1) % len(q)][1] - q[(i + 1) % len(q)][0] * q[i][1] for i in range(len(q))); f = 1 if a > 0 else -1; out = []
    for i in range(len(q)):
        (ax, ay), (bx, by), (cx, cy) = q[i - 1], q[i], q[(i + 1) % len(q)]
        ux, uy, vx, vy = bx - ax, by - ay, cx - bx, cy - by; lu, lv = math.hypot(ux, uy) or 1, math.hypot(vx, vy) or 1
        nx, ny = -uy / lu * f, ux / lu * f; mx, my = -vy / lv * f, vx / lv * f; k = d / max(.35, 1 + nx * mx + ny * my)
        out.append((bx + (nx + mx) * k, by + (ny + my) * k))
    return out


def moon(r, d=.45, k=.86):
    """A crescent round (0, 0), open to +x."""
    a = arc(0, 0, r, .95, TAU - .95, 34); x0, y0 = a[0]
    b = arc(r * d, 0, r * k, 0, TAU, 80); b = [q for q in b if math.hypot(*q) < r]; b.sort(key=lambda q: -q[1])
    return a + b[::-1]


def outline(p, pts, w=.12, fill=False): p.s(loop(pts), w)


def acanthus(q, z=1.0, w=.2):
    """A leafy corner scroll; the pen stands in the corner, -x and -y lead inwards along the edges."""
    q = q.at(0, 0, 0, z)
    def arm(m):
        q.s(m(bez((-.1, -.35), (-1.0, .15), (-1.9, -.5), (-2.9, .0), 22)), w * 1.2, w * .5)
        q.s(m(curl(-1.35, -.95, .62, .1, 1.7, 1.25)), w, w * .5)
        q.t(m([(-2.0, -.22), (-2.4, -.7), (-2.35, -1.25)]), .36); q.t(m([(-2.9, 0), (-3.4, -.05), (-3.85, -.4)]), .34); q.t(m([(-.7, -.05), (-.9, .2), (-1.3, .3)]), .26)
    both(arm); q.t([(-.1, -.1), (-.8, -.8), (-1.7, -1.7)], .55)


def lace(q, z=1.0, w=.11):
    """A corner of fine scrollwork, thick in the corner and running out along both edges."""
    q = q.at(0, 0, 0, z)
    def arm(m):
        for x, y, r, a in ((-.75, -.5, .42, 0), (-1.65, -.42, .36, 2.2), (-2.45, -.34, .28, 4.0), (-3.1, -.26, .2, 5.5)): q.s(m(curl(x, y, r, .06, a, 1.3, 26)), w, w * .7)
        q.s(m([(-.1, -.1), (-1.2, -.05), (-2.4, -.03), (-3.6, -.12)]), w, w * .6)
        for x, y in ((-1.2, -.85), (-2.05, -.72), (-2.8, -.55), (-3.55, -.12)): q.at(*m([(x, y)])[0]).drop(0, 0, .11)
    both(arm); q.s(curl(-1.25, -1.25, .45, .06, .8, 1.4, 26), w); q.t([(-.2, -.2), (-.6, -.6), (-1.0, -1.0)], .34); q.drop(-1.85, -1.85, .13)


def branch(p, x, y, a, L, w=.15, n=3, turn=.6, tip=.14, leaf=None):
    """A stem with side shoots, each ending in a round tip or a leaf."""
    q = p.at(x, y, a); q.s(bez((0, 0), (L * .35, .06 * L), (L * .7, -.05 * L), (L, 0), 12), w, w * .7)
    end = (lambda r, u, v, b: r.d(u, v, tip)) if leaf is None else (lambda r, u, v, b: r.leaf(u, v, b, leaf, leaf * .30, False))
    for i in range(n):
        t = (i + 1) / (n + .6) * L; k = L * .42 * (1 - .45 * i / n)
        for f in (1, -1): b = f * turn; ex, ey = t + k * math.cos(b), k * math.sin(b); q.s([(t, 0), (t + k * .5 * math.cos(b * .7), k * .5 * math.sin(b * .7)), (ex, ey)], w * .8, w * .6); end(q, ex, ey, b)
    end(q, L, 0, 0)


def vine(p, pts, w=.13, step=9, z=.34, leaf=True):
    """A stem with a leaf or a curl on either side in turn."""
    p.s(pts, w)
    for i in range(4, len(pts) - 2, step):
        (ax, ay), (bx, by) = pts[i - 1], pts[i + 1]; a = math.atan2(by - ay, bx - ax); s = 1 if (i // step) % 2 else -1
        if leaf: p.leaf(*pts[i], a + s * .9, z * 2.2, z * .6, False)
        else: q = p.at(*pts[i], a, 1, 1); q.s([(x, y * s) for x, y in curl(.05, z, z, z * .2, -PI / 2, 1.1, 20)], .11, .07)


def frame(p, u, v, w=.14): p.box(-u, -v, u, v, w)


def edge(u, v, step):
    """Points along a frame, the whole way round: x, y, angle of the way."""
    nx, ny = round(2 * u / step), round(2 * v / step)
    return [(-u + 2 * u * (i + .5) / nx, v, 0) for i in range(nx)] + [(u, v - 2 * v * (i + .5) / ny, -PI / 2) for i in range(ny)] + [(u - 2 * u * (i + .5) / nx, -v, PI) for i in range(nx)] + [(-u, -v + 2 * v * (i + .5) / ny, PI / 2) for i in range(ny)]


def mirrored(c, both_ways=True):
    """The metal pen and the others, every stroke repeated left and right (and up and down)."""
    m = ((1, 1), (-1, 1), (1, -1), (-1, -1)) if both_ways else ((1, 1), (-1, 1))
    return [Pen(q.sh, mirror=m) for q in (c.one, c.two, c.tri, c.qua, c.dark)]


def flower(p, x, y, r, n=5, a=.3, v=255):
    for k in range(n): p.d(*(np.array((x, y)) + pol(r * .58, a + k * TAU / n)), r * .46, v)


def S(c): return -1 if c.front else 1          # the side of the spine


def scroll(p, x, y, r, a0, turns=1.25, w=.2, n=5, z=.5, f=1, inner=.12):
    """A leafy scroll: a spiral that starts at angle a0 on its rim and turns inwards, leaf tongues rolling off its back."""
    q = p.at(x, y, 0, 1, f); pts = curl(0, 0, r, r * inner, a0, turns, 46); q.s(pts, w, w * .5); q.d(*pts[-1], w * .62)
    for k in range(n):
        i = 1 + int(k * 26 / max(1, n)); (ax, ay), (bx, by) = pts[i], pts[i + 1]; t = math.atan2(by - ay, bx - ax); L = z * (1 - .10 * k)
        c = lambda u, v: (ax + u * math.cos(t) + v * math.sin(t), ay + u * math.sin(t) - v * math.cos(t)); q.t([c(-.1 * L, 0), c(.30 * L, .28 * L), c(.62 * L, .70 * L), c(.62 * L, 1.05 * L)], L * .52)


def spray(p, pts, w=.16, n=6, z=.5, both_sides=True):
    """A running stem, leaf tongues rolling off it on either side and a leaf at its end."""
    p.s(pts, w, w * .5); m = len(pts)
    for k in range(n):
        i = min(m - 2, 1 + int((k + .3) * (m - 2) / n)); (ax, ay), (bx, by) = pts[i], pts[i + 1]; t = math.atan2(by - ay, bx - ax); s = 1 if k % 2 or not both_sides else -1; L = z * (1 - .5 * k / n)
        c = lambda u, v: (ax + u * math.cos(t) - s * v * math.sin(t), ay + u * math.sin(t) + s * v * math.cos(t)); p.t([c(-.12 * L, 0), c(.35 * L, .22 * L), c(.80 * L, .55 * L), c(.95 * L, .95 * L)], L * .42)
    (ax, ay), (bx, by) = pts[-3], pts[-1]; p.leaf(bx, by, math.atan2(by - ay, bx - ax), z * .8, z * .2, False)


def palmette(p, x, y, a=0.0, z=1.0, n=7, spread=2.5):
    """A fan of petals on a small foot, with a curl on either side."""
    q = p.at(x, y, a, z)
    for k in range(n): b = PI / 2 + (k - (n - 1) / 2) * spread / (n - 1); L = 1.0 - .11 * abs(k - (n - 1) / 2); q.t([pol(.12, b), pol(.5 * L, b), pol(.82 * L, b + (.05 if b > PI / 2 else -.05 if b < PI / 2 else 0)), pol(L, b)], .27)
    q.d(0, 0, .17); [q.s([(f * u, v) for u, v in curl(.42, -.16, .26, .05, 2.4, 1.15, 18)], .10, .07) for f in (1, -1)]; q.t([(0, -.1), (0, -.35), (0, -.62)], .2)


def wisp(t, p, x, y, a, z, f=1):
    """A torn-off end of a cloud: three plump curls on one tail."""
    for q, g in ((t.at(x, y, a, z, f), .10), (p.at(x, y, a, z, f), 0)):
        for b, w, r in ((((-1.1, -.55), (-.5, -.5), (-.1, -.1), (.55, .05)), .30, .20), (((-.25, -.2), (-.35, .25), (.05, .62), (.32, .40)), .30, .17), (((.0, -.1), (.35, -.45), (.85, -.55), (.92, -.22)), .28, .16)): pts = bez(*b, 14); q.s(pts, .16 + g if b[0][0] < -1 else w + g, w + g); q.d(*pts[-1], r + g / 2)


def feather(p, pts, w=.4, n=7):
    """A long acanthus blade: swollen low down, a rib cut along it and short cuts to its edge."""
    p.t(pts, w); m = len(pts)
    if w >= .32: p.s(pts[1:max(3, m // 2)], .035, v=0)
    for k in range(n if w >= .42 else 0):
        i = min(m - 2, int(1 + (k + .5) * (m * .6) / n)); (ax, ay), (bx, by) = pts[i], pts[i + 1]; t = math.atan2(by - ay, bx - ax); h = w * .5 * (1 - .8 * i / m)
        for s in (1, -1): p.s([(ax, ay), (ax + h * math.cos(t + s * .8), ay + h * math.sin(t + s * .8))], .03, v=0)


def maple(p, x, y, a=0.0, z=1.0):
    """A broad lobed leaf with cut veins, its foot at (x, y)."""
    q = p.at(x, y, a, z)
    for b, L, w in ((0, 1.0, .24), (.55, .86, .20), (-.55, .86, .20), (1.15, .78, .17), (-1.15, .78, .17)): q.leaf(0, 0, PI / 2 + b, L, w, False)
    q.d(0, .22, .24)
    for b, L in ((0, .72), (.55, .60), (-.55, .60), (1.15, .5), (-1.15, .5)): q.s([(0, .02), pol(L, PI / 2 + b)], .03, v=0)


def volute(p, x, y, r, a0, turns, w, f=1, eye=.16):
    """A plump smooth scroll that ends in a round eye."""
    q = p.at(x, y, 0, 1, f); pts = curl(0, 0, r, r * .22, a0, turns, 40); q.s(pts, w, w * .62); q.d(*pts[-1], eye)
    return [q.w(k) for k in pts]


# ------------------------------------------------------------------ Asta
@book("asta", "anti_magic", "torn", "soot", "hand", 5, 0x35281F, 0x4A3E34, 0x0D0908, 0x15100D, 0x5C4836, 0x7A6248, leaves=0x070505, at=(0, 0, .80))
def _(c):
    k, g, b, h, r = c.two, c.tri, c.qua, c.qui, random.Random(23 if c.front else 41)      # cracks, burnt rims, rubbed hide, bare threads
    def rag(x0, y0, x1, y1, n, depth): return [(x0 + (x1 - x0) * i / n + r.uniform(-.1, .1), y0 + (y1 - y0) * i / n + r.uniform(-.1, .1)) for i in range(n + 1)]
    W, H = 5.3, 6.7
    for (ax, ay), (bx, by), (nx, ny) in (((-W, H), (W, H), (0, -1)), ((W, H), (W, -H), (-1, 0)), ((W, -H), (-W, -H), (0, 1)), ((-W, -H), (-W, H), (1, 0))):                       # the rims are charred and eaten, threads show at the break
        n = 34; e = [(ax + (bx - ax) * i / n, ay + (by - ay) * i / n) for i in range(n + 1)]; d = [max(.10, .34 + .30 * math.sin(i * .9 + r.random()) + r.uniform(-.22, .30)) for i in range(n + 1)]
        b.p([(x, y) for x, y in e] + [(x + nx * (q + .20 + r.uniform(0, .16)), y + ny * (q + .20 + r.uniform(0, .16))) for (x, y), q in list(zip(e, d))[::-1]]); g.p(e + [(x + nx * q, y + ny * q) for (x, y), q in list(zip(e, d))[::-1]]); b.p([(x, y) for x, y in e] + [(x + nx * q, y + ny * q) for (x, y), q in list(zip(e, d))[::-1]], 0)
        for i in range(0, n, 2):
            if r.random() < .5: x, y = e[i]; L = d[i] + r.uniform(.2, .6); h.s([(x + nx * d[i] * .6, y + ny * d[i] * .6), (x + nx * L + ny * r.uniform(-.2, .2), y + ny * L + nx * r.uniform(-.2, .2))], .05, .03)
    for x, y, z in ((W, H, 1.5), (-W, -H, 1.2), (W, -H, 1.7), (-W, H, 1.0)):              # corners worn through to the board
        q = [(x - math.copysign(z * r.uniform(.75, 1.1) * math.cos(a), x), y - math.copysign(z * r.uniform(.75, 1.1) * math.sin(a), y)) for a in np.linspace(0, PI / 2, 10)]; b.p([(x, y)] + [(u + math.copysign(-.16, x), v + math.copysign(-.16, y)) for u, v in q]); g.p([(x, y)] + q)
    def crack(x, y, a, L, w):
        pts = [(x, y)]
        while L > 0:
            t = r.uniform(.16, .42); a += r.uniform(-.65, .65); x, y = x + t * math.cos(a), y + t * math.sin(a); L -= t; pts.append((x, y))
            if r.random() < .16 and w > .05: crack(x, y, a + r.choice((-1, 1)) * r.uniform(.6, 1.2), L * .5, w * .7)
        b.s([(u + .07, v - .07) for u, v in pts], w * 1.5, .04); k.s(pts, w, .03)
    for x, y, a, L in ((-5.2, 3.9, -.3, 5.0), (5.2, 4.8, 3.5, 4.4), (4.9, -3.2, 2.7, 4.6), (-3.6, -6.5, 1.3, 4.0), (1.4, 6.6, -1.7, 3.2), (-5.2, -2.0, .3, 2.8), (2.3, -6.6, 1.9, 2.8)): crack(x, y, a, L, .12)
    for _ in range(26):                                                                    # scuffs and scratches
        x, y, a, L = r.uniform(-4.4, 4.4), r.uniform(-5.7, 5.7), r.uniform(-.5, 1.1), r.uniform(.3, 1.5)
        if math.hypot(x, y) > 1.7: (h if r.random() < .45 else k).s([(x, y), (x + L * .5 * math.cos(a), y + L * .5 * math.sin(a) + r.uniform(-.06, .06)), (x + L * math.cos(a), y + L * math.sin(a))], .045, .02)
    for x, y, z in ((-2.7, 2.5, .75), (3.0, 1.0, .55), (2.0, -4.0, .8), (-3.3, -3.6, .5)):  # places where the skin has peeled
        q = [(x + z * r.uniform(.55, 1.15) * math.cos(a), y + z * r.uniform(.4, .85) * math.sin(a)) for a in np.linspace(0, TAU, 15)[:-1]]; k.s(loop(q), .09); b.p(q); [h.s([(x - z * .5, y + v), (x + z * .45, y + v + .08)], .035, .02) for v in (-.2, .05, .25)]


# ------------------------------------------------------------------ the Vermillions
@book("fuegoleon", "flame", "bound", "calf", "hand", 8, 0x982A1C, 0xC09644, 0x5E1410, 0x7C2016, leaves=0xCE9C40, at=(0, 0, .80))
def _(c):
    p, dk, md = c.one, c.two, c.tri
    dk.d(0, 0, 2.20)
    for i in range(8):
        a = PI / 8 + i * TAU / 8; q, m = p.at(0, 0, a - PI / 2), md.at(0, 0, a - PI / 2)                             # eight open points, a heart and a bud in each
        heart = bez((0, 2.36), (.22, 1.98), (.66, 2.10), (.74, 2.52), 12) + [(0, 3.98)]; heart = heart + [(-x, y) for x, y in heart[-2::-1]]
        m.p(heart); q.s(loop(heart), .13); q.s([(-.42, 2.74), (0, 3.55), (.42, 2.74)], .055); [q.s([(f * x, y) for x, y in curl(.27, 2.54, .17, .05, 1.2, 1.0, 16)], .085) for f in (1, -1)]
        q.p(bez((0, 3.28), (.05, 3.05), (.24, 2.98), (0, 2.66), 8) + bez((0, 2.66), (-.24, 2.98), (-.05, 3.05), (0, 3.28), 8)); q.p([(0, 3.06), (.05, 2.94), (0, 2.82), (-.05, 2.94)], 0)
        q = p.at(0, 0, a - PI / 2 + PI / 8)                                                                          # a double bow ties them together and carries two tendrils
        q.s(arc(0, 0, 2.46, PI / 2 - .19, PI / 2 + .19, 10), .10); q.s(arc(0, 0, 2.66, PI / 2 - .15, PI / 2 + .15, 10), .07); q.d(0, 2.66, .10)
        for f in (1, -1): q.s([(f * x, y) for x, y in bez((.02, 2.72), (.18, 3.05), (.52, 2.86), (.62, 3.14), 12)], .09); q.s([(f * x, y) for x, y in curl(.44, 3.22, .19, .05, -.3, 1.0, 16)], .08); q.t([(f * .34, 2.92), (f * .62, 2.82), (f * .84, 2.98)], .13); q.d(f * .84, 2.99, .06)
        q.t([(0, 2.7), (0, 3.0), (0, 3.36)], .15)
    for i in range(16):                                    # pointed arches look in on the dark middle
        q = p.at(0, 0, i * TAU / 16 + PI / 16 - PI / 2); arch = bez((-.34, 1.72), (-.40, 2.02), (-.12, 2.12), (0, 2.28), 10); q.s(arch, .10); q.s([(-x, y) for x, y in arch], .10); q.d(-.34, 1.72, .075)
    for q in corners4(c, 4.95, 6.35):
        for k in range(5): b = PI + (k + .5) * PI / 10; feather(q, bez((-.10, -.12), pol(.42, b), pol(.80, b + .10), pol(1.12, b), 10), .34, 3)       # a fan of short leaves sits in the corner
        q.d(-.10, -.12, .20); q.d(-.10, -.12, .09, 0)
        def side(x0, y0, sw):                              # what runs along one edge; sw swaps the two edges
            g = (lambda z: [(v, u) for u, v in z]) if sw else (lambda z: z)
            feather(q, g(bez((-.30, -1.15), (-.42, -2.3), (.12, -3.2), (-.06, -4.6), 22)), .42, 9); q.d(*g([(-.06, -4.68)])[0], .11)
            q.s(g(bez((-.95, -1.55), (-.95, -2.4), (-.35, -2.6), (-.66, -3.35), 16)), .075); q.leaf(*g([(-.66, -3.30)])[0], PI / 2 + PI if not sw else PI, .62, .12)
            q.s(g(curl(.02, -1.25, .22, .05, 1.5, 1.1, 14)), .08)
        side(0, 0, False)
        feather(q, bez((-1.15, -.30), (-2.4, -.02), (-3.2, -.62), (-4.85, -.42), 24), .34, 9)                        # along the short edge a blade and a leafy stem run to the lily
        q.s(bez((-.95, -.75), (-1.9, -.75), (-2.9, -1.25), (-4.3, -.92), 20), .075); q.leaf(-2.55, -.98, PI + .1, .60, .14); q.leaf(-3.45, -1.06, PI - .15, .60, .13); q.leaf(-3.05, -1.05, PI + .75, .34, .08, False)
        q.o(-1.02, -1.62, .42, .085); q.o(-1.55, -1.92, .52, .085); q.s(bez((-.55, -1.05), (-1.1, -1.1), (-1.2, -2.3), (-1.75, -2.42), 14), .085)                                     # three threads knotted through each other
        feather(q, bez((-1.45, -2.72), (-2.35, -3.0), (-3.10, -2.35), (-2.62, -1.62), 18), .44, 7); feather(q, bez((-2.95, -1.95), (-2.75, -1.35), (-2.15, -1.12), (-1.60, -1.42), 14), .34, 5); q.d(-1.42, -2.70, .10)     # and a crescent of leaves round a bud
        k = q.at(-2.12, -2.02, -.75 * PI); k.p(bez((0, .34), (.06, .1), (.26, .04), (0, -.32), 8) + bez((0, -.32), (-.26, .04), (-.06, .1), (0, .34), 8)); k.d(0, -.02, .06, 0)
    for sy in (1, -1):
        q = p.at(0, sy * 5.62, 0 if sy < 0 else PI); feather(q, [(0, -.35), (0, .1), (0, .5), (0, .98)], .44, 4)      # a lily in the middle of the head and the foot
        for f in (1, -1): q.t([(f * x, y) for x, y in bez((.08, -.30), (.50, -.10), (.36, .42), (.74, .52), 12)], .28); q.s([(f * x, y) for x, y in curl(.30, -.42, .20, .05, 1.4, 1.1, 16)], .085); q.d(f * .74, .52, .07)
        q.d(0, -.36, .13)


@book("mereoleona", "flame", "silk", "calf", "hand", 12, 0xD83018, 0xF7A83C, 0xE8551E, leaves=0xF9B648, at=(0, 0, .75))
def _(c):
    p, t = c.one, c.two; r = lambda R, a: pol(R, a); n = 10
    t.p([(x, y) for x, y in cartouche(30, 4.35, .10)]); t.d(0, 0, 1.25, 0)
    p.s(cartouche(30, 4.42, .16), .10); p.o(0, 0, 4.12, .05)
    for i in range(30): a = (i + .5) * TAU / 30; q = p.at(*r(4.10, a), a - PI / 2); q.s(arc(0, -.28, .30, .2, PI - .2, 10), .06); q.d(0, -.12, .055)                 # a hem of small loops
    for i in range(n):                                     # ten roses of lace in a ring, knotted to each other
        a = PI / 2 + i * TAU / n; x, y = r(3.02, a); q = p.at(x, y, a)
        [q.s([(pol(.40, k * TAU / 7)[0] + .20 * math.cos(b), pol(.40, k * TAU / 7)[1] + .20 * math.sin(b)) for b in np.linspace(0, TAU, 14)], .06) for k in range(7)]; q.o(0, 0, .20, .07); q.d(0, 0, .09); q.s(cartouche(9, .74, .08, m=90), .06)
        b = a + PI / n; x, y = r(3.50, b); q = p.at(x, y, b - PI / 2); [q.s([(f * u, v) for u, v in curl(.20, .05, .20, .04, -1.2, 1.2, 16)], .07) for f in (1, -1)]; q.t([(0, -.2), (0, .1), (0, .42)], .15); q.t([(0, -.1), (0, -.5), (0, -.95)], .13)
        x, y = r(2.05, b); q = p.at(x, y, b - PI / 2); q.s(bez((-.52, .22), (-.42, -.42), (.42, -.42), (.52, .22), 14), .07); q.s(bez((-.30, .22), (-.22, -.18), (.22, -.18), (.30, .22), 12), .05); [q.t([(f * .10, .12), (f * .22, .36), (f * .12, .58)], .12) for f in (1, -1)]; q.d(0, .06, .07); q.t([(0, .1), (0, .4), (0, .72)], .11)
        x, y = r(1.78, a); q = p.at(x, y, a - PI / 2); q.p(bez((0, -.22), (-.30, .05), (-.12, .24), (0, .10), 8) + bez((0, .10), (.12, .24), (.30, .05), (0, -.22), 8)); p.s([r(1.36, a), r(1.58, a)], .06)
    p.s([(x, y) for x, y in cartouche(10, 1.45, .14)], .08); p.o(0, 0, 1.18, .06)
    for sx in (1, -1):                                     # the hem of another round looks in at the back edge
        if sx == S(c):
            for y in (-5.2, -2.6, 0, 2.6, 5.2): q = p.at(sx * 5.25, y, 0 if sx < 0 else PI); [q.s([(.25 + .18 * math.cos(b) + .22 * k, .18 * math.sin(b)) for b in np.linspace(0, TAU, 12)], .05) for k in range(2)]; q.t([(.6, 0), (.8, 0), (1.05, 0)], .16)


def cartouche(n, r, d, a0=0.0, kx=1.0, ky=1.0, m=240):
    """A closed line with n round lobes."""
    return [(kx * (r - d * abs(math.sin(n * (a + a0) / 2)) ** .7) * math.cos(a), ky * (r - d * abs(math.sin(n * (a + a0) / 2)) ** .7) * math.sin(a)) for a in np.linspace(0, TAU, m)]


@book("leopold", "flame", "bound", "calf", "hand", 10, 0xC8402A, 0xF0A43A, leaves=0xF6B444, at=(0, 0, .75))
def _(c):
    p, r = c.one, random.Random(11)
    L = [r.uniform(.84, 1.14) for _ in range(28)]
    ray = lambda R, d: [(1.04 * pol(L[i % 28] * (R if i % 2 == 0 else R * d), PI / 2 + i * TAU / 28)[0], pol(L[i % 28] * (R if i % 2 == 0 else R * d), PI / 2 + i * TAU / 28)[1]) for i in range(29)]
    p.s(ray(4.3, .66), .24); p.s(ray(3.55, .70), .10); p.s(ray(2.85, .76), .13)                                   # the burst with its crackling lines
    for i in range(14):
        a = PI / 2 + i * TAU / 14; p.at(*pol(1.85, a), a - PI / 2).t([(0, -.1), (.1, .3), (-.05, .8)], .28); p.at(*pol(3.05, a + PI / 14), a + PI / 14 - PI / 2).t([(0, 0), (.12, .25), (-.05, .62)], .2)
    p.o(0, 0, 1.55, .13); c.sunk.append(1.5)
    for q in corners4(c, 4.75, 6.2):                       # flames that blow in from the corners
        for m, k in ((lambda t: t, 1), (lambda t: [(y, x) for x, y in t], .85)):
            q.t(m([(0, 0), (-1.0, -.15), (-2.2 * k, .05), (-3.4 * k, -.35)]), .42); q.t(m([(-.4, -.1), (-1.2, -.6), (-2.1 * k, -.75)]), .32); q.t(m([(-1.6, 0), (-2.2, .2), (-2.9 * k, .22)]), .22)
            q.t(m([(-1.9 * k, -.1), (-2.4 * k, -.5), (-3.0 * k, -.72)]), .24); q.s(m(curl(-1.05, -1.15, .34, .06, 1.2, 1.1, 18)), .11); q.t(m([(-1.3, -.7), (-1.8, -1.1), (-2.5 * k, -1.2)]), .2)


@book("mimosa", "plant", "bound", "calf", "hand", 7, 0xC89062, 0xEADF60, 0xA09056, 0x74923A, 0xB86A28, 0xF0A044, leaves=0xF0E45C, at=(0, 2.75, .72))
def _(c):
    p, d, g, o, t = c.one, c.two, c.tri, c.qua, c.qui; r = random.Random(5)
    free = lambda x, y, k=0: y > .95 - k and (x / (3.0 + k)) ** 2 + ((y - 2.0) / (3.0 + k)) ** 2 < 1 or (abs(x) < 2.7 + k and .9 - k < y < 2.4)
    spots = [(-2.3, 5.45), (2.3, 5.45), (-3.85, 2.75), (3.85, 2.75), (0, .05), (-2.35, -.95), (2.35, -.95), (0, -2.25), (-1.4, -3.55), (1.1, -3.55), (-3.4, -4.1), (3.0, -4.1), (-4.0, .2), (4.0, .2), (-4.1, -2.3), (4.1, -2.3), (0, -5.55), (-2.0, -5.7), (2.0, -5.7)]
    d.fill(-5.0, -6.4, 5.0, 6.4); d.p([(3.05 * math.cos(a) * (1.0 if math.sin(a) > -.2 else 1.02), 2.0 + 3.05 * math.sin(a) * (1 if math.sin(a) > 0 else .40)) for a in np.linspace(0, TAU, 50)], 0)            # the light clearing
    for i in range(420):                                   # leaves crowd everywhere but in the light
        x, y = r.uniform(-4.8, 4.8), r.uniform(-6.1, 6.1)
        if not free(x, y): a = r.uniform(0, TAU); L = r.uniform(.55, .95); g.leaf(x, y, a, L, .17, False); g.s([(x, y), (x + L * .8 * math.cos(a), y + L * .8 * math.sin(a))], .035, v=0)
    for i, (x, y) in enumerate(spots):                     # open orange flowers, each in a wreath of its own leaves
        z = .80 if i < 12 else .60; [g.leaf(x, y, k * TAU / 7 + i, z * 1.55, z * .25, False) for k in range(7)]; [o.d(x + pol(z * .58, i + k * TAU / 8)[0], y + pol(z * .58, i + k * TAU / 8)[1], z * .40) for k in range(8)]; [t.d(x + pol(z * .54, i + k * TAU / 8)[0], y + pol(z * .54, i + k * TAU / 8)[1], z * .34) for k in range(8)]; t.d(x, y, z * .34, 0); [t.s([(x + pol(z * .30, i + (k + .5) * TAU / 8)[0], y + pol(z * .30, i + (k + .5) * TAU / 8)[1]), (x + pol(z * .92, i + (k + .5) * TAU / 8)[0], y + pol(z * .92, i + (k + .5) * TAU / 8)[1])], .045, v=0) for k in range(8)]; p.d(x, y, .10)
    for sx in (1, -1):
        for sy in (1, -1): x, y = sx * 4.35, sy * 5.75; [z.fill(x - .62, y - .62, x + .62, y + .62, 0) for z in (t, g, o)]; p.fill(x - .56, y - .56, x + .56, y + .56); p.box(x - .40, y - .40, x + .40, y + .40, .06, 0); q = p.at(x, y); [q.leaf(0, 0, k * PI / 2 + PI / 4, .46, .12, False) for k in range(4)]; [q.s([pol(.08, k * PI / 2), pol(.32, k * PI / 2)], .07, v=0) for k in range(4)]


@book("kirsch", "cherry_blossom", "silk", "silk", "brush", 5, 0xE574B0, 0xFBF3DA, 0xFBF3F6, 0x9C8A58, 0xEFA6CC, leaves=0xEDA9C6, at=(0, 0, .85))
def _(c):
    p, t, o, k = c.one, c.two, c.tri, c.qua
    P, T, O, K, _ = mirrored(c)
    P.s([(0, 6.1), (2.7, 6.1)] + bez((2.7, 6.1), (3.0, 5.4), (3.2, 4.7), (3.9, 4.6), 10) + bez((3.9, 4.6), (4.35, 4.3), (4.3, 4.0), (4.55, 3.6), 8) + [(4.55, 0)], .16); P.s([(0, 6.4), (4.85, 6.4), (4.85, 0)], .10)
    O.p([(2.95, 6.25)] + bez((2.95, 6.1), (3.2, 5.5), (3.4, 4.95), (4.0, 4.8), 10) + [(4.7, 4.3), (4.7, 6.25)])                                       # olive corners with a pale leaf
    for a, L in ((1.25 * PI, 1.15), (1.25 * PI + .55, .85), (1.25 * PI - .55, .85), (1.25 * PI + 1.0, .6), (1.25 * PI - 1.0, .6)): P.t([(4.62, 6.15), (4.62 + pol(L * .5, a)[0], 6.15 + pol(L * .5, a)[1]), (4.62 + pol(L, a)[0], 6.15 + pol(L, a)[1])], .20)
    o.p([(x * 1.02, y) for x, y in arc(0, 0, 3.05, 0, TAU, 60)]); o.d(0, 0, 2.62, 0); t.d(0, 0, 2.42); o.o(0, 0, 2.52, .08)
    for i in range(36): a = i * TAU / 36; p.leaf(*pol(2.92, a), a + 1.0, .42, .10, False)
    for i in range(12): a = (i + .5) * TAU / 12; o.leaf(*pol(3.0, a), a + .8, .85, .2, False); o.leaf(*pol(3.0, a), a - .8, .85, .2, False); p.d(*pol(3.42, a), .10)
    for a in range(4): q = p.at(0, 0, a * PI / 2); q.s([(-.42, 3.95), (0, 3.55), (.42, 3.95)], .17)
    for x, y in ((2.6, 4.6), (-2.6, -4.6)):                # two sprays of blossom
        for a in (.4, 1.7, 2.9, 4.2, 5.3): o.leaf(x, y, a, 1.1, .20, False)
        o.s(bez((x - 1.3, y - .5), (x - .4, y - .2), (x + .5, y + .5), (x + 1.2, y + .3), 10), .08); flower(k, x, y, .5, 5, .3); flower(k, x - 1.0 * (1 if x > 0 else -1), y + .55, .30, 5, 1); p.d(x, y, .10)


# ------------------------------------------------------------------ the Silvas
@book("noelle", "water", "silk", "silk", "hand", 6, 0xDDF0F4, 0xC2AC54, 0xB4D4E4, leaves=0xBFA64A, at=(.3, 0, .82))
def _(c):
    p, t, s = c.one, c.two, S(c); q, r = p.at(0, 0, 0, 1, -s), t.at(0, 0, 0, 1, -s)                                   # drawn with the spine on the left
    for y in np.arange(-3.0, 3.01, .75):                   # a trellis by the spine, plaited of vines
        for x in (-4.30, -3.62): q.s(loop([(x, y + .40), (x + .36, y), (x, y - .40), (x - .36, y)]), .085); r.p([(x, y + .24), (x + .21, y), (x, y - .24), (x - .21, y)]); q.d(x, y, .07)
    for k in (0, PI): q.s([(-3.96 + .62 * math.sin(y * PI / .75 + k) * .55 + .0, y) for y in np.linspace(-3.4, 3.4, 90)], .07)
    q.s([(-4.85, -5.9), (-4.85, 5.9)], .07); q.s([(-4.68, -3.5), (-4.68, 3.5)], .05)
    for f in (1, -1):
        k = Pen(p.sh, 0, 0, 0, 1, -s, mirror=((1, f),))
        spray(k, bez((-4.6, 3.3), (-4.4, 5.2), (-3.2, 3.9), (-2.2, 4.9), 26), .12, 7, .50); scroll(k, -2.55, 3.45, .70, 1.8, 1.4, .12, 6, .46); scroll(k, -3.85, 5.35, .44, 4.2, 1.3, .10, 5, .38); spray(k, bez((-2.3, 4.8), (-1.6, 5.4), (-1.1, 4.6), (-.75, 5.6), 16), .09, 4, .38)
        k.s(bez((-3.3, 3.0), (-2.4, 2.4), (-2.0, 1.7), (-2.5, 1.2), 14), .08, .05); k.leaf(-2.5, 1.25, 4.4, .55, .14, False); scroll(k, -2.75, 1.95, .26, .3, 1.2, .07, 3, .26); scroll(k, -1.45, 4.1, .30, 2.0, 1.2, .08, 3, .28)
        spray(k, bez((4.7, 3.2), (4.75, 4.9), (3.7, 5.9), (2.1, 6.0), 24), .10, 7, .48); scroll(k, 3.65, 4.75, .46, .4, 1.3, .09, 5, .36); scroll(k, 2.45, 5.35, .32, 1.6, 1.2, .08, 4, .30)


@book("nozel", "mercury", "silk", "silk", "hand", 7, 0xD6E6F4, 0x92A4D0, 0xC2D3EA, 0xE8F2FB, 0xB2C4E2, leaves=0x8A9ACA, at=(0, 0, .8))
def _(c):
    p, t, h, g = c.one, c.two, c.tri, c.qui
    P, T, H, *_ = mirrored(c); G = Pen(g.sh, mirror=P.m); u, v = 4.55, 5.95
    r = random.Random(3)
    for _ in range(40): x, y, L = r.uniform(-4, 4), r.uniform(-5.4, 5.4), r.uniform(.6, 1.8); (t if r.random() < .6 else h).s(bez((x, y), (x + L * .3, y + .3), (x + L * .7, y - .3), (x + L, y + .1), 12), .14, .05)               # the shimmer of quicksilver
    q = [(0, 2.0), (.42, 2.0)] + bez((.42, 2.0), (.55, 1.62), (.95, 1.62), (1.10, 1.95), 8) + [(2.05, 1.95), (2.05, 1.05)] + bez((2.05, 1.05), (1.68, .95), (1.68, .55), (2.10, .42), 8) + [(2.10, 0)]
    P.s(q, .13); P.s([(x * .90, y * .90) for x, y in q], .045); P.s([(1.35, 2.22), (2.36, 2.22), (2.36, 1.15)], .09); P.s([(1.45, 2.40), (2.54, 2.40), (2.54, 1.25)], .04); P.t([(0, 2.0), (0, 2.25), (0, 2.6)], .24); P.s(curl(.45, 2.35, .24, .05, -1.4, 1.2, 16), .09); P.s(curl(2.45, .38, .22, .05, 3.0, 1.2, 16), .08)
    for sy in (1, -1):                                     # an oval stone in leaves, over and under the plate
        p.s([(x * .42, sy * 3.75 + y * .58) for x, y in arc(0, 0, 1, 0, TAU, 30)], .13); h.p([(x * .36, sy * 3.75 + y * .50) for x, y in arc(0, 0, 1, 0, TAU, 30)])
        for f in (1, -1):
            k = Pen(p.sh, 0, sy * 3.75, 0 if sy > 0 else PI, 1, f); scroll(k, 1.25, -.08, .42, 2.8, 1.25, .11, 4, .36); spray(k, bez((.50, .30), (1.0, .85), (1.7, .30), (2.35, .60), 16), .09, 5, .36); k.t([(.3, .55), (.42, .9), (.30, 1.25)], .17)
        palmette(Pen(p.sh, 0, sy * 4.75, 0 if sy > 0 else PI), 0, 0, 0, .55, 5, 2.0)
    P.s(bez((0, v - .25), (1.4, v - .35), (2.2, v + .20), (3.1, v), 18), .13); P.s(bez((0, v - .02), (1.4, v - .10), (2.2, v + .42), (3.1, v + .2), 18), .05)
    P.s(bez((u, 0), (u - .22, 1.6), (u + .18, 2.8), (u, 4.2), 18), .13); P.s(bez((u + .22, 0), (u, 1.6), (u + .38, 2.8), (u + .22, 4.2), 18), .05)
    for q in corners4(c, u, v): scroll(q, -.62, -.60, .60, .9, 1.35, .17, 5, .46); scroll(q, -1.62, -.34, .36, 5.6, 1.2, .12, 4, .34, -1); scroll(q, -.34, -1.75, .36, 2.0, 1.2, .12, 4, .34); q.t([(-.1, -.1), (.15, .15), (.42, .42)], .25)
    for y, f in ((1.0, 1), (2.6, -1)): P.t([(u, y), (u - .32, y + .3 * f), (u - .30, y + .8 * f)], .22); P.s(curl(u - .42, y - .15 * f, .22, .05, 1.5 * f, 1.1 * f, 14), .08)
    P.s(curl(1.2, v - .62, .22, .05, 1.8, 1.2, 14), .08); P.t([(1.6, v - .18), (1.9, v - .55), (2.4, v - .55)], .2)


# ------------------------------------------------------------------ the Black Bulls
def cloud(t, p, h, x, y, w):
    """A cloud as on old silk, standing up from the cover: rounded folds one over the other, a spiral cut into each, plump curls of mist hugging it. t is the shade that shows in the cuts."""
    q, e = p.at(x, y, 0, w), t.at(x, y, 0, w); k = 1 / w ** .55; cut = .045 * k
    def curls(z, g):
        for f in (1, -1):
            for b, r in (((( .55, -.02), (1.02, -.02), (1.18, .22), (.98, .34)), .11), (((.62, .02), (1.10, -.10), (1.16, -.38), (.92, -.38)), .10), (((.40, .28), (.66, .36), (.74, .62), (.54, .66)), .10), (((.30, -.26), (.56, -.36), (.62, -.62), (.42, -.64)), .10)): pts = [(f * a, v) for a, v in bez(*b, 14)]; z.s(pts, .22 + g, .13 + g); z.d(*pts[-1], r + g / 2)
    curls(e, .05); curls(q, 0)
    for u, v, a, b in ((0, .30, .40, .22), (-.42, .15, .38, .22), (.42, .15, .38, .22), (-.74, -.03, .30, .17), (.74, -.03, .30, .17), (-.38, -.20, .36, .18), (.38, -.20, .36, .18), (0, -.04, .44, .22)):
        z = [(u + a * math.cos(n) * (1 + .05 * math.cos(3 * n)), v + b * math.sin(n)) for n in np.linspace(0, TAU, 40)]; e.p(z); q.p(z); q.s(z, cut, v=0)
        if w > .9: q.s([(u + a * .60 * (m / 24) * math.cos(m * .34), v + b * .60 * (m / 24) * math.sin(m * .34)) for m in range(5, 25)], cut * .8, v=0)


@book("yami", "dark", "cord", "silk", "brush", 5, 0x8A1A94, 0x7F8BF2, 0x4650C0, 0x7A1488, 0xA22AAA, leaves=0x8A96F6, at=(-.2, .1, .92))
def _(c):
    p, t, m, s = c.one, c.two, c.qua, S(c); q, u = p.at(0, 0, 0, 1, -s), t.at(0, 0, 0, 1, -s)
    def way(*z):                                           # a trail of mist: a raised band with a line cut along it
        pts = sum((bez(*k, 18) for k in z), []); u.s(pts, .42); q.s(pts, .34); q.s(pts, .07, v=0)
    way(((-2.2, 6.7), (-1.6, 6.0), (-3.4, 5.6), (-2.9, 4.6))); way(((-2.6, 2.7), (-1.8, 2.0), (-3.0, 1.9), (-3.9, 1.7)), ((-3.9, 1.7), (-5.0, 1.4), (-4.3, .7), (-3.7, .5))); way(((-3.9, -.3), (-4.1, -1.2), (-4.7, -1.2), (-5.0, -1.8)))
    way(((5.3, 2.3), (4.2, 2.2), (4.7, 1.2), (4.0, .8))); way(((3.4, -.1), (4.0, -1.2), (5.2, -.6), (4.3, -1.3)), ((4.3, -1.3), (3.4, -1.6), (1.6, -1.2), (2.1, -2.4))); way(((2.4, -4.0), (3.2, -5.0), (1.8, -4.9), (1.2, -5.3))); way(((.1, -5.6), (-1.2, -5.7), (-1.2, -6.3), (-2.6, -6.3))); way(((-1.0, 6.0), (.4, 5.7), (1.0, 6.3), (2.3, 6.5)))
    for x, y, w in ((-2.7, 3.55, 1.85), (2.5, -3.35, 2.05), (3.4, .3, 1.10), (-3.65, .0, 1.0), (3.6, 5.45, 1.15), (-1.1, 5.95, .80), (-3.8, -5.15, .90), (.5, -5.55, .80), (4.1, -4.95, .75)): cloud(u, q, None, x, y, w)
    for x, y, a, z, f in ((1.75, 1.85, 2.6, .80, 1), (.75, 5.0, 2.6, .55, 1), (-1.95, -1.45, -.5, .85, 1), (-1.55, -4.75, .3, .60, 1), (-4.5, 5.7, .5, .50, -1), (4.5, 3.6, 1.8, .50, -1)): wisp(u, q, x, y, a, z, f)


@book("finral", "spatial", "tall", "calf", "hand", 4, 0x3A4E2E, 0xB4A03C, 0x0C120C, 0x2E4026, leaves=0xCDB84E, at=(0, 0, .85))
def _(c):
    p, t, g, s = c.one, c.two, c.tri, S(c); u, v = 4.8, 6.2
    t.d(0, 0, 1.55); t.p([(-.62, -1.2), (.62, -1.2), (1.3, -4.7), (-1.3, -4.7)])                                   # the keyhole
    for x in (-3.0, 3.0): t.p(bez((x, 1.6), (x + .10, -.2), (x + .30, -.9), (x + .95, -1.3), 12) + bez((x + .95, -1.3), (x + .30, -1.7), (x + .10, -2.4), (x, -4.2), 12) + bez((x, -4.2), (x - .10, -2.4), (x - .30, -1.7), (x - .95, -1.3), 12) + bez((x - .95, -1.3), (x - .30, -.9), (x - .10, -.2), (x, 1.6), 12))
    p.box(-u + .25, 2.65, u - .25, 4.05, .16)                                                                       # the plaited band with its oval
    for k in range(17):
        x = -u + .62 + k * (2 * u - 1.24) / 16
        if abs(x) > 1.35: [p.s(bez((x - .32, a), (x - .1, a), (x + .1, b), (x + .32, b), 8), .11) for a, b in ((2.93, 3.77), (3.77, 2.93))]
    P = lambda k: [(x * 1.35 * k, 3.35 + y * .92 * k) for x, y in arc(0, 0, 1, 0, TAU, 40)]
    p.p(P(1.12), 0); g.p(P(1)); p.s(P(1), .17); p.s(P(.80), .07)
    for a in (PI / 2, PI / 2 + .7, PI / 2 - .7, PI / 2 + 1.35, PI / 2 - 1.35): q = p.at(0, 3.08, a - PI / 2); q.t([(0, 0), (.05, .3), (0, .58)], .22)
    p.t([(0, 3.1), (0, 2.95), (0, 2.75)], .2)
    p.s([(s * (u + .2), v), (-s * u, v), (-s * u, -v), (s * (u + .2), -v)], .36); p.s([(s * (u + .2), v - .5), (-s * (u - .5), v - .5), (-s * (u - .5), 4.2)], .1); p.s([(s * (u + .2), -v + .5), (-s * (u - .5), -v + .5), (-s * (u - .5), 2.4)], .1)
    for sy in (1, -1): p.p([(-s * u, sy * v), (-s * (u - 1.4), sy * v), (-s * (u - 1.1), sy * (v - .55)), (-s * (u - .85), sy * (v - .60)), (-s * (u - .60), sy * (v - .85)), (-s * (u - .55), sy * (v - 1.1)), (-s * u, sy * (v - 1.5))])


@book("vanessa", "thread", "silk", "silk", "hand", 9, 0xBC94CC, 0xE6E0A2, 0xA87EBC, 0xD6C69A, leaves=0xE8E0A0, at=(-.4, -.6, .8))
def _(c):
    p, t0, h, s = c.one, c.two, c.tri, S(c); q = p.at(0, 0, 0, 1, -s); t = t0.at(0, 0, 0, 1, -s); o = h.at(0, 0, 0, 1, -s)
    f = lambda *z, w=.10, e=.06, k=q: k.s(sum((bez(*b, 22) for b in z), []), w, e)
    rx, ry = 2.9, 4.0                                      # the ball of thread, a rose from above
    t.d(rx, ry, 1.35); q.s(curl(rx, ry, .10, 1.35, .4, 5.4, 150), .075)
    for k in range(6): a = k * TAU / 6 + .4; q.s(arc(rx + pol(1.05, a)[0], ry + pol(1.05, a)[1], .60, a - 1.3, a + 1.3, 12), .075); o.s(arc(rx + pol(1.12, a + .3)[0], ry + pol(1.12, a + .3)[1], .66, a - 1.0, a + 1.5, 12), .05)
    for i in range(3):                                     # strands of three run together over the whole cover
        j = i * .16
        f(((3.9 - j, 3.2), (3.4, 1.6 - j), (1.4, 1.5 - j), (-.4, 2.0 - j)), ((-.4, 2.0 - j), (-2.2, 2.5 - j * .5), (-3.6, 4.4), (-4.7, 3.9 + j)), w=.085 - .015 * i); f(((3.7, 2.8 - j), (3.0, 1.0 - j), (.2, 1.1 - j), (-1.6, .1 - j)), ((-1.6, .1 - j), (-3.6 - j, -1.2), (-3.9 - j, -4.4), (-2.6 - j, -6.2)), w=.085 - .015 * i)
        f(((4.3 + j, 2.6), (4.9, .4), (3.0 + j, -.2), (3.3 + j, -1.8)), ((3.3 + j, -1.8), (3.6 + j, -3.4), (4.8, -3.6), (3.4 + j, -5.8)), w=.08 - .015 * i); f(((3.6, 2.7), (2.2, 1.3 + j), (1.0, 2.6 + j), (.2 + j, 4.0)), ((.2 + j, 4.0), (-.4 + j, 5.2), (-2.0, 5.0 + j), (-3.0 + j, 6.2)), w=.08 - .015 * i)
        f(((.7 + j, -3.0), (.2 + j, -4.4), (.9 + j, -5.4), (.2 + j, -6.1)), w=.075 - .015 * i)
    f(((4.0, 3.0), (3.9, 1.0), (1.4, 1.6), (.9, .4)), ((.9, .4), (.6, -.8), (2.2, -1.3), (2.6, -.4))); f(((2.6, -.4), (3.4, -2.2), (1.6, -4.4), (.7, -3.0)), ((.7, -3.0), (.2, -1.8), (1.4, -.8), (2.0, -1.6)))
    for i in range(9): f(((3.95 - i * .10, 2.7 - i * .06), (3.6, 1.4 - i * .24), (2.4 - i * .08, 1.0 - i * .22), (1.2 + i * .10, .9 - i * .20)), w=.06, e=.035, k=q if i % 2 else o)          # the fan of single threads
    for x, y, r, a, n in ((-3.9, 3.0, .95, .6, 1.5), (-4.1, .8, .62, 5.2, 1.4), (-.2, 3.2, .55, 1.0, 1.5), (-1.2, 3.8, .40, 3.0, 1.4), (3.6, .8, .5, 4.0, 1.4), (2.7, -1.3, .55, 2.0, 1.5), (-3.6, -3.4, .75, 4.4, 1.5), (-2.0, -5.5, .55, 1.6, 1.5), (-.6, -5.6, .42, 3.4, 1.4), (1.8, -5.6, .55, .6, 1.5), (3.9, -4.6, .5, 2.6, 1.4), (3.0, -5.7, .34, 5, 1.4), (-4.2, 5.4, .55, .8, 1.5), (-2.0, 6.0, .34, 2.5, 1.3), (.9, 5.9, .4, .5, 1.3), (4.5, 5.9, .34, 3, 1.3), (-4.4, -1.2, .40, 1, 1.4), (-4.3, -5.6, .46, 2, 1.4), (4.5, -2.4, .34, 4, 1.4)): scroll(q, x, y, r, a, n, .085, 3, r * .5)
    for k in range(9):                                     # grass of loose ends along the foot and the back edge
        x = -4.6 + k * .5; f(((x, -6.2), (x + .2, -5.2), (x - .3, -4.6), (x + .5, -4.0 + .3 * (k % 3))), w=.06, e=.03, k=o); f(((-4.9, -5.6 + k * .7), (-4.2, -5.4 + k * .7), (-4.4, -4.9 + k * .7), (-3.7, -4.6 + k * .7)), w=.055, e=.03, k=o)
    frame(p, 4.92, 6.25, .10); frame(p, 4.74, 6.07, .04)
    for x, y, a in ((-3.0, 3.3, 2.4), (-2.6, -2.2, 3.8), (-3.5, -5.2, 1.2), (.1, -4.9, 2.0), (3.6, -3.3, .7), (4.1, -5.3, 5.4), (-1.0, 5.2, 1.0), (1.2, -5.1, .6)): q.leaf(x, y, a, .60, .14, False)


def grapes(p, x, y, z=1.0, w=.055):
    q = p.at(x, y, 0, z)
    for j, n in enumerate((3, 4, 3, 2, 1)):
        for i in range(n): q.o((i - (n - 1) / 2) * .34, .52 - j * .30, .165, w / z)
    q.s([(0, .7), (.05, 1.0)], .09)


def grape_leaf(p, x, y, a, z=1.0):
    q = p.at(x, y, a, z); q.p([(0, 0), (.42, -.05), (.34, .22), (.62, .42), (.30, .50), (.24, .82), (0, .62), (-.24, .82), (-.30, .50), (-.62, .42), (-.34, .22), (-.42, -.05)]); q.s([(0, .02), (0, .55)], .05, v=0); q.s([(0, .1), (.32, .36)], .04, v=0); q.s([(0, .1), (-.32, .36)], .04, v=0)


@book("luck", "lightning", "bound", "silk", "hand", 8, 0x8CC8CE, 0xF2E6A6, 0xEAF5F5, 0x5C97A8, leaves=0xF2DFA0, at=(0, 0, .85))
def _(c):
    p, t, b = c.one, c.two, c.tri; U, V = 2.85, 4.85
    frame(p, 4.7, 6.15, .17); t.fill(-U, -V, U, V); b.box(-U, -V, U, V, .13); b.box(-U + .22, -V + .22, U - .22, V - .22, .06)
    for sy in (1, -1): p.s([(x, sy * (5.42 + (.24 if i % 2 else -.24))) for i, x in enumerate(np.linspace(-3.0, 3.0, 17))], .10)
    for sx in (1, -1): p.s([(sx * (3.72 + (.24 if i % 2 else -.24)), y) for i, y in enumerate(np.linspace(-4.6, 4.6, 25))], .10)
    for q in corners4(c, 4.3, 5.8):                        # a knot of vines in every corner
        r = b.at(q.x, q.y, 0, 1, q.f if False else 1); sx, sy = (1 if q.x > 0 else -1), (1 if q.y > 0 else -1)
        for a in range(4): r.s([(sx * -abs(x) if False else x - sx * .45, y - sy * .45) for x, y in curl(.18 * math.cos(a * PI / 2 + .8), .18 * math.sin(a * PI / 2 + .8), .30, .05, a * PI / 2, 1.0, 14)], .07); r.leaf(-sx * .45, -sy * .45, a * PI / 2 + .8, .62, .13, False)
    M = Pen(b.sh, mirror=((1, 1), (-1, 1), (1, -1), (-1, -1)))
    M.s(bez((.15, .95), (1.2, 1.0), (.6, 2.1), (1.5, 1.75), 14), .08); M.s(bez((2.5, .2), (1.6, .8), (2.6, 2.4), (1.5, 2.9), 18), .09); M.s(bez((1.5, 2.9), (.9, 3.2), (1.2, 4.0), (2.2, 3.7), 14), .08); M.s(bez((.4, .1), (1.1, .05), (1.5, .5), (2.4, .1), 12), .07)
    for x, y, a in ((2.15, 3.95, -.7), (1.75, 2.95, -.6), (.95, 3.75, .5), (1.3, .95, -1.1)): grape_leaf(M, x, y, a, .72)
    grapes(M, .92, 2.20, .92); grapes(M, 2.25, 1.05, .92)
    for x, y, r, a in ((.42, 1.35, .30, .4), (1.65, .25, .22, 2.0), (1.6, 2.35, .22, 3.6), (.55, 3.1, .24, 1.0), (2.45, 2.75, .2, 5)): M.s(curl(x, y, r, .05, a, 1.2, 18), .07)
    for x, y, a in ((1.05, .35, .6), (1.9, .5, .9), (.7, .55, 1.2), (2.4, 2.3, 1.4), (1.2, 1.35, 2.6), (.35, 3.6, 1.2), (1.6, 4.3, .2)): M.leaf(x, y, a, .42, .12, False)
    for y, f in ((2.45, 1), (-2.45, 1)): b.at(0, y).bolt(0, 0, .62)
    for sy in (1, -1):
        for k in range(4): b.s([(-1.0 + k * .22, sy * (V - .3)), (0, sy * (V - 1.0 + k * .16)), (1.0 - k * .22, sy * (V - .3))], .06)
        for x in (0, .45, -.45): flower(b, x, sy * 3.55, .20, 5, 1)


@book("gauche", "mirror", "crystal", "silk", "hand", 4, 0xC4C8F0, 0xF7F8FF, 0x7480DE, 0xA9B0EC, leaves=0xA2A9E6, at=(0, 0, .72))
def _(c):
    p, t, b = c.one, c.two, c.tri
    b.fill(-4.65, -6.05, 4.65, 6.05); b.fill(-3.95, -5.3, 3.95, 5.3, 0)                                             # the band of mirrored triangles
    frame(p, 4.72, 6.12, .10); frame(p, 3.92, 5.26, .10)
    for x, y, a in edge(4.32, 5.7, 1.02): p.at(x, y, a).p([(-.44, -.33), (.44, -.33), (0, .33)])
    t.fill(-3.0, -4.4, 3.0, 4.4); t.fill(-3.3, -1.15, -.5, 1.15, 0); t.fill(.5, -1.15, 3.3, 1.15, 0); frame(p, 3.0, 4.4, .10)
    for sx in (1, -1):
        for sy in (1, -1): p.s([(sx * 3.0, sy * 1.15), (sx * 1.3, sy * 1.15)], .07)
    p.fill(-1.32, -2.0, 1.32, 2.0); D = [(0, 2.75), (1.85, 0), (0, -2.75), (-1.85, 0)]
    p.p([(x * 1.09, y * 1.09) for x, y in D], 0); t.p([(x * 1.09, y * 1.09) for x, y in D]); p.p(D)


@book("magna", "flame", "bound", "calf", "hand", 6, 0xC23420, 0xEE6E3C, 0x6A3440, 0x8E4A54, 0x120809, 0x4A3036, leaves=0xF05C74, at=(1.02, .12, .44))
def _(c):
    p, g, m, t, h = c.one, c.two, c.tri, c.qua, c.qui; u, v = 3.75, 5.05
    g.fill(-u, -v, u, v)
    p.box(-u, -v, u, v, .15); p.box(-u - .32, -v - .32, u + .32, v + .32, .08)
    for q in corners4(c, u, v):                            # flames curl out of the frame
        both(lambda f: (scroll(q, *f([(.25, -.35)])[0], .42, 3.6, 1.2, .18, 3, .42), q.t(f([(-.2, .1), (.35, .45), (.55, .95)]), .28), q.t(f([(-1.0, .1), (-1.5, .45), (-2.0, .30)]), .26), q.s(f(curl(-.80, .42, .28, .05, 4.6, 1.1, 18)), .14, .08)))
    for x, y, a in ((-1.2, v, 0), (1.3, v, 0), (-1.3, -v, PI), (1.2, -v, PI), (u, 2.0, -PI / 2), (u, -.3, -PI / 2), (u, -2.6, -PI / 2), (-u, 2.4, PI / 2), (-u, 0, PI / 2), (-u, -2.4, PI / 2)): q = p.at(x, y, a); q.t([(-.5, 0), (-.1, .25), (.0, .75)], .32); q.t([(.0, 0), (.35, .2), (.6, .55)], .26); q.s(curl(-.35, .28, .2, .05, 0, 1, 12), .09)
    q, w = t.at(0, .15, -.13, 1.12), h.at(0, .15, -.13, 1.12)                                                       # the skull that is grown together with its bones
    q.p(bez((-1.95, 1.05), (-.9, .72), (.9, .72), (1.75, .98), 14) + bez((1.75, .98), (2.35, .2), (1.9, -.75), (1.15, -.95), 12) + [(.95, -1.28), (.70, -1.0), (.48, -1.42), (.24, -1.05), (0, -1.5), (-.24, -1.05), (-.46, -1.40), (-.68, -.98), (-.95, -1.2)] + bez((-1.1, -.9), (-2.0, -.6), (-2.45, .2), (-1.95, 1.05), 12))
    for x0, y0, x1, y1, k in ((-1.6, .6, -2.25, 1.75, 1), (1.5, .6, 2.0, 1.60, 1), (-1.3, -.6, -2.15, -1.05, .85), (1.2, -.6, 2.05, -1.75, 1)):
        a = math.atan2(y1 - y0, x1 - x0); q.s([(x0, y0), (x1, y1)], .95 * k, .62 * k); r = q.at(x1, y1, a, k)
        r.p(bez((-.35, .34), (.05, .95), (.65, .95), (.72, .62), 10) + bez((.72, .62), (.30, .45), (.30, -.45), (.72, -.62), 10) + bez((.72, -.62), (.65, -.95), (.05, -.95), (-.35, -.34), 10))
        w.at(x1, y1, a, k).s(bez((-.1, .52), (.12, .74), (.35, .80), (.5, .72), 8), .07)
    q.p(bez((-2.0, .62), (-1.2, .62), (-.62, .28), (-.55, -.22), 12) + bez((-.55, -.22), (-1.0, -.5), (-1.75, -.42), (-2.0, .62), 12), 0)
    q.p([(1.02 + .80 * math.cos(a) * math.cos(-.25) - .60 * math.sin(a) * math.sin(-.25), .02 + .80 * math.cos(a) * math.sin(-.25) + .60 * math.sin(a) * math.cos(-.25)) for a in np.linspace(0, TAU, 36)], 0)
    q.p([(-.02, -.18), (.12, -.62), (-.10, -.60)], 0); q.p([(.26, -.18), (.40, -.60), (.20, -.60)], 0)
    for x in (-.58, -.35, -.11, .12, .36, .60): q.s([(x, -.86), (x * 1.04, -1.16)], .055, v=0)
    w.s(bez((-1.5, .86), (-.6, .62), (.5, .62), (1.3, .80), 14), .07); w.s(bez((-2.05, .15), (-2.0, -.25), (-1.7, -.55), (-1.3, -.72), 10), .05)
    for y in (4.2, 3.5, -3.4, -4.3): m.s(bez((-3.4, y), (-1.4, y + .25), (1.2, y - .2), (3.4, y + .1), 20), .05, .03)


@book("zora", "ash", "bound", "silk", "hand", 7, 0xD2D8DE, 0x707880, 0xF8FAFC, 0x3A434E, 0x9AA3AC, leaves=0x858B92, at=(0, 0, .92))
def _(c):
    p, w, d, g = c.one, c.two, c.tri, c.qua; r = random.Random(4)
    p.o(0, 0, 4.35, .10); p.o(0, 0, 3.28, .06); w.d(0, 0, 3.0); g.d(0, 0, 3.0); g.d(0, 0, 2.86, 0)
    def ring(x, y, R, w0=.13): p.o(x, y, R, w0); p.o(x, y, R - .24, .06); n = int(R * 15); [p.s([(x + pol(R - .02, a)[0], y + pol(R - .02, a)[1]), (x + pol(R - .22, a + .06 / R)[0], y + pol(R - .22, a + .06 / R)[1])], .045) for a in np.linspace(0, TAU, n)[:-1]]
    ring(0, 0, 3.08)
    d.p([(2.15, 2.15), (2.15, -2.15), (-2.15, -2.15), (-2.15, 2.15)]); q8 = [pol(2.02, PI / 8 + i * PI / 4) for i in range(8)]
    for k in (0, 1): q = [pol(3.02, k * PI / 4 + i * PI / 2) for i in range(4)]; p.s(loop(q), .13); p.s(loop([(x * .90, y * .90) for x, y in q]), .05); [p.s([(q[i][0] * (1 - t) + q[(i + 1) % 4][0] * t, q[i][1] * (1 - t) + q[(i + 1) % 4][1] * t), ((q[i][0] * (1 - t) + q[(i + 1) % 4][0] * t) * .91, (q[i][1] * (1 - t) + q[(i + 1) % 4][1] * t) * .91)], .035) for i in range(4) for t in np.linspace(.06, .94, 15)]
    for k in range(4): a = k * PI / 2; d.p([pol(2.60, a), pol(2.2, a + .27), pol(2.2, a - .27)])
    d.d(0, 0, 1.44, 0); w.d(0, 0, 1.40); ring(0, 0, 1.52, .11)
    for sx, sy in ((1, 1), (-1, 1), (1, -1), (-1, -1)):    # four dark moons
        x, y = sx * 3.45, sy * 4.0; [q.d(x, y, 1.36, 0) for q in (p, d, g, w)]; d.d(x, y, 1.05); ring(x, y, 1.30, .12); g.s(arc(x, y, .82, .4, 1.5, 12), .10, .04)
    for x, y, k in ((0, 4.40, 0), (0, -4.40, 0), (-4.35, 0, 1), (4.35, 0, -1)):                                     # and the phases of a pale one
        [q.d(x, y, .64, 0) for q in (p, d, g)]; w.d(x, y, .5); p.o(x, y, .54, .15)
        if k: d.p([(x, y - .47)] + [(x + k * a, y + b) for a, b in arc(0, 0, .47, -PI / 2, PI / 2, 14)] + [(x, y + .47)])
    a = 0.0
    while a < TAU:                                         # handwriting round the circle
        if min(abs((a - k * PI / 2 + PI) % TAU - PI) for k in range(4)) > .22 and min(abs((a - t + PI) % TAU - PI) for t in (.86, PI - .86, PI + .86, -.86)) > .36: q = d.at(*pol(3.70, a), a - PI / 2, .30); h = r.choice((.5, .55, 1.0, 1.1)); q.s([(-.45, -.35), (-.15, h * .5), (.05, -.35), (.25, r.uniform(-.1, .4)), (.5, -.35)], .20)
        a += .075


@book("charmy", "cotton", "silk", "silk", "hand", 6, 0xFBF5E4, 0xC2A65C, 0xDCC990, leaves=0xBD9C4A, at=(0, .75, .78))
def _(c):
    p, t = c.one, c.two
    for a in (1, -1):                                      # her knife and fork, crossed under the leaves
        q = p.at(0, -.75, a * 1.02)
        q.s([(0, -2.1), (0, .4)], .17, .13); q.d(0, -2.1, .14)
        if a > 0: q.p(bez((-.12, .3), (-.26, .9), (-.2, 1.6), (.02, 2.1), 12) + bez((.02, 2.1), (.26, 1.4), (.2, .7), (.10, .3), 12))
        else: q.p(bez((-.1, .3), (-.42, .6), (-.36, .95), (-.34, 1.15), 8) + [(.34, 1.15)] + bez((.34, 1.15), (.36, .95), (.42, .6), (.1, .3), 8)); [q.s([(x, 1.05), (x, 1.95)], .11, .08) for x in (-.29, -.10, .10, .29)]
    P = Pen(p.sh, mirror=((1, 1), (-1, 1), (1, -1), (-1, -1))); T = Pen(t.sh, mirror=P.m)
    P.s(bez((4.5, 0), (4.35, 1.6), (4.65, 3.2), (4.45, 4.9), 24) + bez((4.45, 4.9), (4.4, 6.0), (4.0, 6.1), (3.4, 6.05), 10) + bez((3.4, 6.05), (2.2, 5.9), (1.2, 6.2), (0, 6.05), 18), .09)
    for y, z in ((.10, .8), (1.45, 1.0), (2.85, 1.0), (4.15, .9)): scroll(P, 4.02, y + .45, .40 * z, .4, 1.3, .12, 5, .42 * z); P.t(bez((4.45, y - .2), (4.75, y + .1), (4.6, y + .5), (4.85, y + .8), 10), .18); T.leaf(3.55, y + .85, 1.9, .55, .13, False)
    for x, z in ((.75, .8), (2.0, .9), (3.2, .8)): scroll(P, x, 5.58, .32 * z, 1.8, 1.3, .11, 4, .36 * z); T.leaf(x + .45, 5.35, 4.9, .45, .11, False)
    scroll(P, 3.95, 5.45, .46, 1.0, 1.3, .14, 5, .46)


@book("grey", "transmutation", "tall", "silk", "hand", 6, 0xAFC6D0, 0xCBAE60, 0x6A8290, leaves=0x5C6E78, at=(0, -.2, .82))
def _(c):
    p, t = c.one, c.two
    for r, w in ((1.0, .12), (.93, .06), (.87, .11), (.80, .08)): p.s([(x * 2.75 * r, -.2 + y * 3.05 * r) for x, y in arc(0, 0, 1, 0, TAU, 80)], w)
    for i in range(12): a = i * TAU / 12 + .1; p.s([(2.75 * .965 * math.cos(b), -.2 + 3.05 * .965 * math.sin(b)) for b in np.linspace(a, a + .22, 6)], .09)
    for i in range(4):                                     # four bindings hold the oval
        for d in (-.10, -.05, 0, .05, .10): a = PI / 4 + i * PI / 2 + d; p.s([(2.80 * .76 * math.cos(a), -.2 + 3.1 * .76 * math.sin(a)), (2.80 * 1.01 * math.cos(a), -.2 + 3.1 * 1.01 * math.sin(a))], .075)
    palmette(p, 0, 3.45, 0, 1.0, 5, 1.7); [p.s([(f * x, y) for x, y in bez((.15, 3.2), (.6, 3.0), (1.1, 3.2), (.95, 3.6), 14)], .10, .07) for f in (1, -1)]; [p.t([(f * .35, 3.35), (f * .8, 3.7), (f * 1.05, 4.15)], .18) for f in (1, -1)]
    for q in corners4(c, 4.7, 6.25):                       # grey acanthus in the corners, two lines along the sides
        r = Pen(t.sh, q.x, q.y, q.a, 1.0, q.f)
        scroll(r, -.95, -.72, .52, .7, 1.3, .15, 5, .50); spray(r, bez((-.55, -.25), (-1.5, .10), (-2.3, -.55), (-3.3, -.18), 20), .13, 6, .50); spray(r, bez((-.20, -.55), (.12, -1.4), (-.50, -2.0), (-.15, -2.75), 18), .12, 5, .44); scroll(r, -2.35, -.62, .28, 5.0, 1.2, .09, 3, .28, -1); r.t([(-.1, -.1), (-.5, -.5), (-.95, -1.35)], .3)
    for sx in (1, -1): t.s([(sx * 4.55, -3.4), (sx * 4.55, 3.4)], .10); t.s([(sx * 4.25, -3.4), (sx * 4.25, 3.4)], .05); t.s([(sx * 4.72, -3.4), (sx * 4.72, 3.4)], .04)
    for sy in (1, -1):
        q = Pen(t.sh, 0, sy * 5.95, 0 if sy > 0 else PI); q.t([(0, -.95), (0, -.2), (0, .3)], .28); q.d(0, -.25, .11); q.s([(-1.45, .18), (1.45, .18)], .07)
        for f in (1, -1): q.s([(f * x, y) for x, y in curl(.62, -.32, .34, .05, 2.6, 1.25, 20)], .10, .07); q.t(bez((f * .10, .1), (f * .35, -.9), (f * .75, -.75), (f * .85, -1.05), 12), .18); q.t([(f * .95, -.1), (f * 1.35, -.35), (f * 1.40, -.75)], .17)


@book("gordon", "poison", "bound", "night", "hand", 7, 0x7A3C68, 0xF27A44, 0xA41C34, 0x7C4474, leaves=0xA02036, at=(0, 0, .80))
def _(c):
    p, t, g = c.one, c.two, c.tri
    t.d(0, 0, 4.15); g.d(0, 0, 3.32); g.d(0, 0, 3.32, 255); t.d(0, 0, 3.32, 0)
    for r, w in ((4.2, .13), (3.32, .11)): p.o(0, 0, r, w)
    for k in (0, 1): q = [pol(3.30, PI / 4 * k + i * PI / 2 + .12) for i in range(4)]; t.p(q); g.p(q, 0); [p.s(loop(z), .08) for z in (q, [(x * .93, y * .93) for x, y in q])]                 # two squares turned in each other
    for i in range(8): a = i * TAU / 8 + PI / 8; p.at(*pol(4.22, a), a - PI / 2).p([(-.26, 0), (.26, 0), (0, .55)]); p.at(*pol(4.22, a), a - PI / 2).p([(-.10, .08), (.10, .08), (0, .30)], 0)
    t.d(0, 0, 2.15); p.d(0, 0, 2.2, 0)
    for i in range(12): a = i * TAU / 12; p.at(*pol(2.15, a), a - PI / 2).p([(-.16, 0), (.16, 0), (0, .42)])
    p.o(0, 0, 2.15, .14); p.o(0, 0, 1.98, .05); p.o(0, 0, 1.22, .12); p.o(0, 0, 1.08, .05); g.d(0, 0, 1.05); t.d(0, 0, 1.05, 0)
    for i in range(12): q = p.at(*pol(1.60, i * TAU / 12), i * TAU / 12 - PI / 2); q.s(curl(-.10, .05, .20, .04, 0, 1.1, 14), .075); q.t([(.08, .1), (.28, -.05), (.36, -.24)], .12)
    for i in range(4):                                     # four seals on the ring
        x, y = pol(3.78, i * PI / 2); t.d(x, y, 1.0); p.d(x, y, 1.0, 0); p.o(x, y, .95, .11); p.o(x, y, .78, .045)
        for k in range(4): q = p.at(x, y, k * PI / 2); q.t([(0, .1), (0, .4), (0, .68)], .16); q.s(curl(.20, .24, .12, .03, 0, 1, 10), .05); q.d(.32, .32, .06)
        p.d(x, y, .13)
    frame(p, 4.95, 6.35, .10)
    for q in corners4(c, 4.95, 6.35):
        t.at(q.x, q.y, q.a, 1, q.f).p([(0, 0), (-1.2, 0), (-1.2, -1.2), (0, -1.2)]); q.box(-1.2, -1.2, 0, 0, .10); [q.at(-.6, -.6, k * PI / 2 + PI / 4).t([(0, .05), (.08, .3), (0, .66)], .19) for k in range(4)]; [q.at(-.6, -.6, k * PI / 2).t([(0, .05), (0, .25), (0, .42)], .12) for k in range(4)]


@book("henry", "recombination", "bound", "calf", "hand", 6, 0xD6B87E, 0x54341E, 0x8F6238, 0x50703E, 0xE9D7A6, 0x6E3A30, leaves=0xA9BC34, at=(.15, .95, .80))
def _(c):
    p, w, g, l, m = c.one, c.two, c.tri, c.qua, c.qui                  # beams, wood, green roof, plaster, red-brown roofs: the Black Bulls' hideout
    def wall(q, x0, y0, x1, y1): q.fill(x0, y0, x1, y1); p.box(x0, y0, x1, y1, .10)
    def window(x, y, a, b, nx=2, ny=3):
        l.fill(x - a - .10, y - b - .10, x + a + .10, y + b + .10); w.fill(x - a - .10, y - b - .10, x + a + .10, y + b + .10, 0); m.fill(x - a - .10, y - b - .10, x + a + .10, y + b + .10, 0); [m.fill(x - a + (2 * a) * (i + .16) / nx, y - b + 2 * b * (j + .12) / ny, x - a + (2 * a) * (i + .84) / nx, y - b + 2 * b * (j + .88) / ny) for i in range(nx) for j in range(ny)]; p.box(x - a - .12, y - b - .12, x + a + .12, y + b + .12, .07)
    for x0, y0, x1, y1 in ((-2.9, 4.0, -2.0, 5.1), (3.0, 3.8, 3.8, 4.7)): wall(w, x0, y0, x1, y1); p.fill(x0 - .15, y1 - .22, x1 + .15, y1); [p.s([(x0 + .1, y), (x1 - .1, y)], .05) for y in np.arange(y0 + .25, y1 - .3, .25)]
    wall(w, -3.6, -4.75, 4.1, 3.2)
    g.p([(-4.4, 2.95), (-3.3, 4.25), (3.9, 4.05), (4.6, 2.75)]); p.s(loop([(-4.4, 2.95), (-3.3, 4.25), (3.9, 4.05), (4.6, 2.75)]), .13)
    for i in range(24): x = -4.1 + i * .36; p.s([(x, 2.95 - .01 * i), (x * .86 - .02, 4.15)], .045) if abs(x + 1.4) > .8 and abs(x - 2.5) > .8 else None
    for x, y, a in ((-1.4, 4.15, .75), (2.5, 3.95, .80)):  # two gables
        P = [(x - a, 2.4), (x - a, y - .95), (x, y), (x + a, y - .95), (x + a, 2.4)]; g.p(P, 0); p.p(P, 0); l.p(P); w.p(P, 0); p.s([(x - a - .2, y - 1.15), (x, y + .06), (x + a + .2, y - 1.15)], .24); p.s([(x - a, 2.4), (x - a, y - 1.0)], .10); p.s([(x + a, 2.4), (x + a, y - 1.0)], .10); p.s([(x - a, y - 1.0), (x + a, y - 1.0)], .09)
    l.fill(-2.2, -.6, -.85, 2.5); w.fill(-2.2, -.6, -.85, 2.5, 0); p.box(-2.2, -.6, -.85, 2.5, .10); window(-1.52, 1.15, .42, 1.05, 2, 4)
    for x in (-3.0, -2.6): p.s([(x, -.5), (x, 2.7)], .06)
    for x in (-.55, 1.05, 1.35): p.s([(x, -.9), (x, 2.9)], .07)
    m.p([(1.4, 1.1), (1.75, 1.85), (3.9, 1.85), (4.45, 1.0)]); p.s(loop([(1.4, 1.1), (1.75, 1.85), (3.9, 1.85), (4.45, 1.0)]), .10); [p.s([(1.6 + i * .27, 1.1), (1.85 + i * .245, 1.8)], .04) for i in range(10)]
    wall(w, 1.65, -.95, 4.25, 1.05); window(2.35, .1, .45, .62, 3, 3); window(3.5, .1, .45, .62, 3, 3); l.fill(3.35, 2.0, 4.0, 2.7); p.box(3.35, 2.0, 4.0, 2.7, .07)
    m.p([(-4.45, -1.0), (-3.9, -.25), (-1.25, -.35), (-.95, -1.1)]); p.s(loop([(-4.45, -1.0), (-3.9, -.25), (-1.25, -.35), (-.95, -1.1)]), .10); [p.s([(-4.15 + i * .3, -1.0), (-3.75 + i * .26, -.35)], .04) for i in range(10)]
    wall(w, -4.2, -3.1, -1.15, -1.0); [p.s([(x, -3.05), (x, -1.05)], .06) for x in np.arange(-3.95, -1.2, .27)]; l.fill(-3.5, -4.65, -2.4, -3.2); p.box(-3.5, -4.65, -2.4, -3.2, .08); p.s([(-2.95, -4.6), (-2.95, -3.2)], .06)
    l.fill(-.95, -2.0, 1.35, -1.05); w.fill(-.95, -2.0, 1.35, -1.05, 0); p.s([(-.95, -2.0), (1.35, -2.0)], .12)
    D = [(-.60, -4.7), (-.60, -2.9)] + bez((-.60, -2.9), (-.55, -2.2), (.95, -2.2), (1.0, -2.9), 14) + [(1.0, -4.7)]; m.p(D); l.p([(.2 + (x - .2) * 1.28, -4.7 + (y + 4.7) * 1.10) for x, y in D]); w.p(D, 0); l.p(D, 0); m.p(D); p.s(D, .15); p.s([(.2, -4.6), (.2, -2.45)], .07); p.d(.42, -3.6, .09)
    l.fill(1.7, -4.65, 2.75, -1.1); w.fill(1.7, -4.65, 2.75, -1.1, 0); p.box(1.7, -4.65, 2.75, -1.1, .09); window(2.22, -2.5, .36, 1.0, 2, 4); [p.s([(x, -4.65), (x, -1.05)], .06) for x in (3.1, 3.5, 3.85)]
    p.s([(-4.5, -4.8), (4.7, -4.8)], .22); [p.s([(x, -5.0), (x + .5, -5.35)], .06, .03) for x in np.arange(-4.4, 4.4, .75)]


@book("nacht", "shadow", "tall", "night", "brush", 6, 0x16202E, 0x3E6A8A, 0x2B4560, 0x22344A, leaves=0x5284A6, at=(0, 0, .72))
def _(c):
    p, t, g = c.one, c.two, c.tri
    P, T, G, *_ = mirrored(c)
    P.s(bez((0, .95), (.35, 1.05), (.7, .85), (1.05, 1.0), 10) + bez((1.05, 1.0), (1.55, 1.25), (2.0, 1.1), (1.85, .75), 8) + bez((1.85, .75), (1.55, .50), (1.95, .3), (1.80, 0), 8), .12)     # a thorned cartouche
    P.t([(1.75, 1.0), (2.05, 1.3), (2.35, 1.25)], .18); P.t([(1.85, .42), (2.15, .45), (2.40, .22)], .15); P.t([(.9, .95), (1.0, 1.25), (1.35, 1.4)], .16); P.s(curl(1.42, .78, .17, .04, 1, 1.1, 14), .07)
    for y, z in ((1.75, 1.0), (2.75, .72), (3.55, .60)):   # a tree of iron scrolls over and under it, and its reflection
        scroll(P, .68 * z, y, .42 * z, 1.7, 1.3, .12 * z ** .5, 5, .42 * z); P.t(bez((.10, y - .15), (.7 * z, y + .75 * z), (1.3 * z, y + .45 * z), (1.65 * z, y + .80 * z), 12), .18 * z); P.t([(.9 * z, y - .30 * z), (1.4 * z, y - .30 * z), (1.7 * z, y + .02)], .16 * z)
    P.s([(0, 1.0), (0, 4.0)], .10); palmette(P, 0, 4.05, 0, .62, 5, 1.7)
    for u, v, w in ((2.55, 5.4, .07), (2.95, 5.85, .05)): T.s([(0, v), (u, 0)], w)                                  # thin lines: a long lozenge, pillars at both sides, rings in the corners
    for x, w in ((4.72, .10), (4.35, .05), (3.95, .05), (3.70, .05)): T.s([(x, 6.4), (x, 0)], w)
    T.s([(0, 6.3), (3.7, 6.3)], .06); T.o(3.7, 6.3, 1.25, .06); T.o(3.7, 6.3, .95, .04); T.o(3.7, 6.3, .45, .05)
    for x in (4.52,): [G.d(x, y, .06) for y in np.arange(.2, 6.2, .45)]


# ------------------------------------------------------------------ the Golden Dawn
@book("yuno", "wind", "bound", "calf", "hand", 7, 0x4A5230, 0xA08850, 0x3E4628, 0x56603A, leaves=0xAA9156, at=(0, 0, .86))
def _(c):
    p = c.one
    def petal(q, x, y, a, L, w=.11): r = q.at(x, y, a); r.p(bez((0, 0), (L * .3, w * .4), (L * .8, w * 1.7), (L, 0), 10) + bez((L, 0), (L * .8, -w * 1.7), (L * .3, -w * .4), (0, 0), 10))
    def fan(q, x, y, a, L):                                # a hand of long petals on short stems, as coral grows
        r = q.at(x, y, a)
        for b, k in ((0, 1.0), (.50, .90), (-.50, .90), (1.0, .66), (-1.0, .66)): r.s([(0, 0), (L * k * .45 * math.cos(b), L * k * .45 * math.sin(b))], .085); petal(r, L * k * .40 * math.cos(b), L * k * .40 * math.sin(b), b * 1.12, L * k * .60, .125)
    for q in corners4(c, 4.95, 6.3):
        q.o(-.36, -.36, .30, .10); q.d(-.36, -.36, .11)
        for a, L in ((PI + .08, 1.35), (1.25 * PI, 1.95), (1.5 * PI - .08, 1.35)): x, y = pol(.75, a); q.s([(-.36, -.36), (-.36 + x, -.36 + y)], .10); fan(q, -.36 + x, -.36 + y, a, L)
        for a in (PI + .50, 1.5 * PI - .50): x, y = pol(1.35, a); q.s([(-.5, -.5), (-.36 + x, -.36 + y)], .07); [petal(q, -.36 + x, -.36 + y, a + b, .46, .09) for b in (-.5, 0, .5)]
    for x, y, a in ((-4.8, 0, 0), (4.8, 0, PI), (0, 6.15, -PI / 2), (0, -6.15, PI / 2)):                            # a flower in the middle of each side
        q = p.at(x, y, a); q.o(.22, 0, .22, .09); q.d(.22, 0, .08); fan(q, .46, 0, 0, 1.25)
        for f in (1, -1): q.s([(.15, f * .25), (.35, f * .8), (.10, f * 1.25)], .08); [petal(q, .30, f * .75, f * b, .50, .10) for b in (.5, 1.3)]; petal(q, .1, f * 1.2, f * 1.7, .5, .1)
    for sx in (1, -1):
        for sy in (1, -1):
            v1, v2 = bez((sx * 4.65, sy * 1.2), (sx * 5.15, sy * 2.0), (sx * 3.95, sy * 2.8), (sx * 4.75, sy * 4.0), 30), bez((sx * 1.2, sy * 6.05), (sx * 1.7, sy * 6.5), (sx * 2.2, sy * 5.5), (sx * 2.9, sy * 6.1), 22)
            for v, st in ((v1, 5), (v2, 6)):
                p.s(v, .085)
                for i in range(2, len(v) - 2, st): a = math.atan2(v[i + 1][1] - v[i - 1][1], v[i + 1][0] - v[i - 1][0]); f = 1 if (i // st) % 2 else -1; petal(p, *v[i], a + f * .8, .55, .10); petal(p, *v[i], a - f * 1.0, .34, .08)
            for x, y in ((4.05, 1.85), (5.0, 2.65), (4.05, 3.45), (1.75, 5.55)): [petal(p, sx * x, sy * y, k * TAU / 5, .26, .10) for k in range(5)]; p.d(sx * x, sy * y, .09, 0)


@book("william", "world_tree", "bound", "silk", "hand", 7, 0xEBDF90, 0xFFFBDA, 0xE0D27A, 0xCDBB62, 0xF6EDB0, leaves=0xF6EFBC, at=(0, 0, .8))
def _(c):
    p, t, g, w = c.one, c.two, c.tri, c.qua
    P, T, G, W, _ = mirrored(c)
    O = lambda a, b, k: [(0, b), (a - k, b - k * .9), (a, b - k * 2.1), (a, 0)]
    T.p([(2.05, 0), (2.05, 3.2), (4.75, 3.9), (4.75, 0)]); G.p([(2.05, 0), (2.05, 1.6), (3.3, 0)]); G.s([(2.05, 3.0), (4.6, .6)], .05); G.s([(2.05, .4), (4.6, 3.6)], .04); W.p(O(1.60, 3.55, .95) + [(0, 0)]); W.s([(.3, 2.9), (1.2, 1.4)], .05, v=0)
    P.s(O(1.72, 3.60, .95), .15); P.s(O(1.46, 3.14, .80), .05); P.s([(2.05, 0), (2.05, 3.3)], .07); P.s([(4.80, 0), (4.80, 3.9)], .11); P.s([(4.60, 0), (4.60, 3.8)], .04)
    P.s(bez((4.8, 4.9), (4.75, 6.2), (3.6, 5.8), (2.9, 6.3), 16) + bez((2.9, 6.3), (2.0, 6.45), (1.4, 6.35), (.8, 6.35), 10), .10); P.s(bez((2.05, 3.3), (2.7, 3.9), (3.8, 3.5), (4.6, 4.1), 14), .06)
    for x, y, rr, a, n, f in ((3.75, 5.15, .56, 1.0, 6, 1), (2.35, 5.35, .44, 3.4, 5, 1), (3.15, 4.25, .38, 5.2, 4, 1), (1.70, 4.45, .36, 2.0, 4, 1), (1.25, 5.75, .28, 1, 3, 1), (4.35, 4.35, .24, 2, 3, 1)): scroll(G, x, y, rr, a, 1.4, .11, n, rr * .85)
    for x, y, a, L in ((1.0, 5.2, .3, 1.0), (2.75, 4.75, .5, .9), (2.0, 5.85, .2, .9), (3.0, 5.8, -.3, .9), (4.3, 5.6, 1.2, .7), (.9, 4.4, -.9, .8), (2.5, 3.95, .4, .7)): G.leaf(x, y, a, L, L * .20)
    for sy in (1, -1): p.star(0, sy * 5.2, 1.12, 8, .42); w.star(0, sy * 5.2, .60, 8, .5); p.star(0, sy * 5.2, .60, 8, .5, v=0); p.d(0, sy * 5.2, .2); p.t([(0, sy * 4.2), (0, sy * 3.9), (0, sy * 3.5)], .2); [p.star(f * 1.0, sy * 4.05, .20, 4, .3) for f in (1, -1)]


def arabesque(p, x0, y0, x1, y1, n=5, w=.10):
    """Leaf scrolls filling a panel, from one end to the other: a wave with a leafy spiral in every bay."""
    tall = abs(y1 - y0) > abs(x1 - x0); L, W = (y1 - y0, x1 - x0) if tall else (x1 - x0, y1 - y0); h = W / 2; d = L / n
    q = Pen(p.sh, x0 + h, y0, PI / 2, 1, 1, p.m) if tall else Pen(p.sh, x0, y0 + h, 0, 1, 1, p.m)
    if p.f < 0: q = Pen(p.sh, p.x - (x0 + h), y0, PI / 2, 1, 1, p.m) if tall else Pen(p.sh, p.x - x0, y0 + h, PI, 1, -1, p.m)
    q.s([(a, .62 * h * math.sin(a / d * PI)) for a in np.linspace(.05, L - .05, 26 * n)], w * 1.2)
    for i in range(n):
        s = 1 if i % 2 == 0 else -1; m = (i + .5) * d; r = min(h * .50, d * .36)
        scroll(q, m - r * .1, -s * h * .22, r, PI * .5 if s > 0 else -PI * .5, 1.35, w * 1.25, 4, r * .62, 1 if s < 0 else -1, .16) if s < 0 else scroll(q, m - r * .1, -s * h * .22, r, -PI * .5, 1.35, w * 1.25, 4, r * .62, 1, .16)
        for u, v, b, k in ((.42, .72, .5, .5), (-.42, .72, 2.6, .42), (.0, .80, 1.57, .30)): q.leaf(m + u * d, s * h * v * .80, s * b, h * k, h * k * .24, False)


@book("langris", "spatial", "silk", "silk", "hand", 6, 0x8ED6D2, 0xD6CE96, 0x2E7EA6, 0xBCB67E, leaves=0xDCD49A, at=(-1.05, -.5, .85))
def _(c):
    p, t, g, s = c.one, c.two, c.tri, S(c); q, b, o = [Pen(z.sh, flip=-s) for z in (p, t, g)]
    frame(p, 5.0, 6.4, .06)
    def band(x0, y0, x1, y1): o.fill(x0 - .30, y0 - .30, x1 + .30, y1 + .30); b.fill(x0, y0, x1, y1); o.fill(x0, y0, x1, y1, 0); q.box(x0, y0, x1, y1, .10); q.box(x0 - .28, y0 - .28, x1 + .28, y1 + .28, .06); [q.d(x, y, .045) for x, y, _ in [(u + (x0 + x1) / 2, v + (y0 + y1) / 2, a) for u, v, a in edge((x1 - x0) / 2 + .14, (y1 - y0) / 2 + .14, .27)]]
    band(-4.45, 3.65, 1.90, 5.35); band(-4.45, -5.55, 1.90, -4.55); band(2.65, -5.55, 4.25, 1.45); band(2.65, 4.05, 4.25, 5.95)
    for x in (-3.4, -1.28, .85):                           # the upper band: knots of scrolls with a lily between
        for f in (1, -1):
            for h in (1, -1): k = q.at(x, 4.5, 0, 1, f); k.s([(u, h * v) for u, v in curl(.52, .36, .28, .05, 3.6, 1.3, 20)], .10, .07); k.t([(.18, h * .05), (.55, h * .10), (.92, h * .42)], .15)
        [q.leaf(x, 4.5, a, .62, .13, False) for a in (PI / 2, -PI / 2)]; q.d(x, 4.5, .14)
    for x in (-2.34, -.22): [q.leaf(x, 4.5, a, .50, .12, False) for a in np.linspace(0, TAU, 7)[:-1]]; q.d(x, 4.5, .10, 0); q.d(x, 4.5, .06)
    for i in range(8): x = -4.05 + i * .78; k = q.at(x, -5.42); [k.t([(0, 0), pol(.35, a), pol(.72, a)], .17) for a in (PI / 2, PI / 2 + .62, PI / 2 - .62)]; k.s(arc(.39, .05, .24, 0, PI, 10), .06)
    way = bez((3.0, -5.4), (4.6, -4.2), (2.2, -3.2), (3.5, -2.0), 22) + bez((3.5, -2.0), (4.6, -.9), (2.4, -.4), (3.6, 1.25), 22)[1:]                                                                                               # a thorned vine climbs the side band
    q.s(way, .13)
    for i in range(3, 42, 5): x, y = way[i]; f = 1 if i % 2 else -1; q.t([(x, y), (x + f * .30, y + .15), (x + f * .42, y + .70)], .24); q.s(curl(x - f * .28, y + .10, .24, .05, 0 if f < 0 else PI, 1.2 * f, 16), .08); q.leaf(x, y, PI / 2 - f * .9, .50, .11, False)
    k = q.at(3.45, 4.1); k.s(bez((-.5, 0), (.6, .4), (-.6, 1.0), (.3, 1.75), 16), .12); [k.t([(x, y), (x + f * .3, y + .1), (x + f * .42, y + .55)], .22) for x, y, f in ((-.05, .35, 1), (0, .7, -1), (-.1, 1.0, 1), (.05, 1.3, -1))]
    o.fill(2.30, 1.80, 4.60, 3.70); q.box(2.30, 1.80, 4.60, 3.70, .12); q.box(2.48, 1.98, 4.42, 3.52, .05)          # the gilded square where the bands meet
    for sx in (1, -1):
        for sy in (1, -1): k = q.at(3.45 + sx * .48, 2.75 + sy * .38, 0, 1, sx); k.s([(u, sy * v) for u, v in curl(0, 0, .30, .05, 3.6, 1.3, 18)], .08); k.t([(-.35, 0), (-.05, sy * .25), (.36, sy * .28)], .13)
    q.leaf(3.45, 2.75, PI / 2, .7, .12, False); q.leaf(3.45, 2.75, -PI / 2, .7, .12, False); q.d(3.45, 2.75, .13)
    for x, y, f in ((1.0, 2.55, 1), (-3.75, -3.55, -1)):   # a shell in scrollwork under it, and one over the lower band
        r = q.at(x, y, 0 if f > 0 else PI); [r.t([(0, .3), (0 + pol(.5, a)[0], .3 + pol(.5, a)[1]), (pol(.88, a)[0], .3 + pol(.88, a)[1])], .19) for a in np.linspace(PI + .1, TAU - .1, 8)]; r.s(arc(0, .3, .95, PI, TAU, 16), .06); r.d(0, .3, .13)
        for k in (1, -1): scroll(r, k * 1.35, .22, .34, 1.8 if k > 0 else 1.3, 1.25 , .08, 4, .28, 1 if k > 0 else -1); r.s([(k * a, b) for a, b in bez((.2, .5), (.9, .85), (1.6, .75), (2.3, .5), 14)], .06); r.leaf(k * 1.9, .55, -.9 if k > 0 else PI + .9, .45, .11, False)
    for x, y, a in ((-4.45, -2.35, 1.3), (-4.1, -1.6, 1.9), (-4.5, -1.0, 1.4)): q.s(curl(x, y, .22, .05, a, 1.2, 14), .07); q.leaf(x + .1, y + .2, a, .42, .1, False)
    for i in range(24): q.d(-4.5 + i * .27, 3.16, .045); q.d(-4.5 + i * .27, -4.08, .045)


@book("klaus", "steel", "plate", "silk", "rune", 6, 0x86B0B8, 0xE8F2F4, 0x5F8790, 0x8FB0BA, leaves=0xE6F0F4, at=(0, -.25, .80))
def _(c):
    p, t, g = c.one, c.two, c.tri
    P, T, G, *_ = mirrored(c, False)
    t.fill(-4.75, -6.15, 4.75, 6.15); t.fill(-3.75, -5.2, 3.75, 5.2, 0); frame(p, 4.85, 6.25, .15); frame(p, 3.72, 5.18, .12)
    for i, (x, y, a) in enumerate(edge(4.28, 5.7, .92)): q = p.at(x, y, a, 1, 1 if i % 2 else -1); q.s(bez((-.45, -.2), (-.15, -.25), (.15, .25), (.45, .2), 8), .09); q.s(curl(-.16, .10, .17, .04, 3.4, 1.0, 10), .075); q.s(curl(.16, -.10, .17, .04, .3, 1.0, 10), .075)
    def lotus(q, x, y, z=1.0): r = q.at(x, y, 0, z); [r.t([(0, 0), (f * .28 * k, .22), (f * .42 * k, .62 - .10 * k)], .22) for f in (1, -1) for k in (.35, .9, 1.4)]; r.t([(0, 0), (0, .3), (0, .72)], .24); r.p([(-.30, 0), (.30, 0), (.18, -.18), (-.18, -.18)])
    P.s([(2.15, -5.9), (2.15, -1.9)], .24); P.s([(2.15, -1.5), (2.15, 4.9)], .20); lotus(P, 2.15, 4.95, .95); lotus(P, 2.15, -1.75, .9)
    for w, k in ((.26, 1.0), (.09, .86)): p.s([(-2.0 * k, -1.3)] + bez((-2.0 * k, -1.3), (-1.75 * k, 1.4 * k), (-1.0 * k, 2.35 * k), (0, 2.45 * k), 20) + bez((0, 2.45 * k), (1.0 * k, 2.35 * k), (1.75 * k, 1.4 * k), (2.0 * k, -1.3), 20), w)                  # the great arch
    P.s(bez((.55, 3.75), (1.4, 3.6), (1.95, 2.9), (2.05, 1.6), 16), .13); p.s([(x * .55, 3.35 + y * .78) for x, y in arc(0, 0, 1, 0, TAU, 36)], .18); t.p([(x * .48, 3.35 + y * .70) for x, y in arc(0, 0, 1, 0, TAU, 36)])
    lotus(p, 0, 5.2, 1.15); [lotus(P, x, y, .55) for x, y in ((.75, 4.35), (1.45, 3.75), (.62, 4.95))]; p.s([(0, 4.15), (0, 5.1)], .13)
    for w, k in ((.18, 1), (.07, .82)): P.s([(3.25 - .95 * k, -1.6)] + bez((3.25 - .95 * k, -1.6), (3.25 - .8 * k, -.3), (3.1, .2), (3.0, .5), 10), w); P.s([(3.25 + .60 * k, -1.6)] + bez((3.25 + .60 * k, -1.6), (3.25 + .5 * k, -.3), (3.2, .2), (3.0, .5), 10), w)
    P.s([(3.0 + x * .42, 1.25 + y * .62) for x, y in arc(0, 0, 1, 0, TAU, 30)], .16); lotus(P, 3.0, 2.35, 1.0); [lotus(P, x, y, .42) for x, y in ((2.55, 1.95), (3.42, 1.95))]; P.s([(3.62, -4.9), (3.62, -1.7)], .12)
    for k in (1.0, .72, .46): P.s(bez((.10, 1.95 * k + .1), (1.25 * k, 1.75 * k), (1.65 * k, .3), (.95 * k + .15, -1.05), 18), .12, .08)                                          # wings folding round the leaves
    P.s(bez((1.55, -1.25), (1.0, -.7), (.7, -1.2), (.12, -2.0), 14), .14); P.s(curl(1.05, 1.0, .26, .05, 2.6, 1.1, 14), .09); p.s([(x, -.25 + y) for x, y in loop(ngon(24, 1.18))], .11)
    G.p(bez((0, -2.0), (.55, -2.6), (1.15, -3.4), (.95, -4.2), 12) + bez((.95, -4.2), (.6, -4.9), (.3, -4.7), (0, -5.0), 10))                                                       # and the vase under them
    for k in (1.0, .70): P.s(bez((.02, -2.0 - (1 - k) * .8), (.6 * k, -2.55), (1.25 * k, -3.4), (.95 * k, -4.15), 14) + bez((.95 * k, -4.15), (.6 * k, -4.8 * (.85 + .15 * k)), (.3 * k, -4.6 * (.85 + .15 * k)), (0, -5.0 * (.85 + .15 * k)), 12), .13)
    P.s(curl(.62, -2.2, .30, .05, 1.0, 1.2, 16), .11); q = [(0, -3.05), (.34, -3.6), (0, -4.15), (-.34, -3.6)]; p.s(loop(q), .12); lotus(p, 0, -5.25, -.0 + .6)


@book("letoile", "compass", "bound", "calf", "hand", 8, 0x62AE66, 0xEEE28E, 0x2F7B4A, 0x5A4120, 0xFBF7DA, leaves=0xEFE47C, at=(0, 0, .68))
def _(c):
    p, t, b, w = c.one, c.two, c.tri, c.qua
    t.d(0, 0, 4.25); t.d(0, 0, 3.15, 0); b.o(0, 0, 4.42, .20); p.o(0, 0, 4.24, .09); b.o(0, 0, 3.12, .15); p.o(0, 0, 3.0, .06); b.o(0, 0, 1.45, .13); b.o(0, 0, 1.15, .13)
    for i in range(24): a = i * TAU / 24; b.s([pol(1.2, a), pol(4.3, a)], .06)
    for k, R, n in ((1, 2.05, PI / 4), (0, 3.35, 0)):      # the rose: every point half ivory, half brown
        for i in range(4):
            a = n + i * PI / 2; T, u, v = pol(R, a), pol(.85 if k == 0 else .72, a + PI / 4), pol(.85 if k == 0 else .72, a - PI / 4); [z.p([(0, 0), u, T, v], 0) for z in (t, w)]; b.p([(0, 0), u, T, v]); b.p([(0, 0), T, v], 0); w.p([(0, 0), T, v]); b.s([u, T, v], .05)
    t.d(0, 0, .92); w.d(0, 0, .92, 0); b.d(0, 0, .92, 0); p.o(0, 0, .92, .11)
    for i in range(4): q = p.at(*pol(3.72, i * PI / 2), i * PI / 2 - PI / 2); [q.s([(-.34 + .06 * k, -.32 + k * .28), (0, .02 + k * .28), (.34 - .06 * k, -.32 + k * .28)], .11) for k in range(2)]
    for f in (1, -1):                                      # a crown of iron scrolls holds it above
        m = lambda z: [(f * x, y) for x, y in z]; b.s(m(bez((3.0, 3.35), (2.4, 4.3), (1.6, 3.9), (1.3, 4.7), 16)), .15, .10); b.s(m(curl(.62, 5.0, .45, .07, -1.2, 1.3, 22)), .14, .08); b.s(m(curl(1.65, 4.75, .32, .06, .3, 1.2, 18)), .11); b.s(m(bez((0, 5.75), (.4, 5.4), (.9, 5.8), (1.15, 5.2), 12)), .13); b.d(f * 2.95, 3.45, .16)
        b.s(m(bez((3.0, -3.35), (2.4, -4.3), (1.6, -3.9), (1.3, -4.7), 16)), .15, .10); b.s(m(curl(.62, -5.0, .45, .07, 1.2, -1.3, 22)), .14, .08); b.d(f * 2.95, -3.45, .16)
    b.d(0, 5.85, .17); b.d(0, 4.85, .13); b.d(0, -5.1, .15)
    for q in corners4(c, 4.95, 6.35): lace(q, .95, .10)


@book("charlotte", "briar", "tall", "calf", "hand", 6, 0x1D4C72, 0xD0B444, 0x5C9AB8, 0x34708E, leaves=0xD6BC4C, at=(0, 0, .85))
def _(c):
    p, t, g = c.one, c.two, c.tri; u, v = 4.85, 6.25; r = random.Random(8); k = 0
    for j in range(-5, 6):                                 # a field of small blue roses, briars winding between them
        for i in range(-4, 5):
            x, y = i * 1.22 + (.61 if j % 2 else 0) + r.uniform(-.12, .12), j * 1.12 + r.uniform(-.1, .1)
            if abs(x) > u - .75 or abs(y) > v - .7: continue
            k += 1; q = t.at(x, y, k * 1.3, .43); rose(q, .9); [g.at(x, y, k * 1.3, .43).leaf(*pol(.8, a), a, 1.0, .30, False) for a in (.4, 1.7, 2.9, 4.4)]
            g.s(bez((x + .3, y), (x + .7, y + .55), (x + .5, y - .5), (x + 1.15, y - .1), 10), .07); g.s(bez((x, y - .3), (x + .4, y - .6), (x - .4, y - .7), (x + .3, y - 1.1), 10), .06); g.t([(x + .62, y + .15), (x + .72, y + .32), (x + .85, y + .42)], .12)
    frame(p, u, v, .14); frame(p, u - .34, v - .34, .06)
    for q in corners4(c, u, v): q.d(-.2, -.2, .3); q.d(-.2, -.2, .13, 0)
    t.d(0, 0, 2.3, 0); g.d(0, 0, 2.3, 0); p.o(0, 0, 2.15, .15); p.o(0, 0, 1.98, .05); p.o(0, 0, 1.42, .11)              # the golden wheel round the leaves
    for i in range(8): a = i * TAU / 8; p.at(*pol(1.72, a), a - PI / 2).p([(-.32, .22), (0, -.24), (.32, .22)]); p.s([pol(1.45, a + PI / 8), pol(1.98, a + PI / 8)], .07)


@book("jack", "slash", "tall", "calf", "jag", 5, 0x62CC66, 0xD8E44E, 0xB4E8AE, 0x46A852, 0xA2D8A0, 0xD8F6D0, leaves=0x2F8040, at=(1.1, .1, .95))
def _(c):
    p, t, g, d, w, r = c.one, c.two, c.tri, c.qua, c.qui, random.Random(6); s = -S(c); f = lambda z: [(s * x, y) for x, y in z]
    frame(p, 4.75, 6.2, .26); frame(p, 4.42, 5.86, .08); t.fill(-4.15, -5.6, 4.15, 5.6); g.box(-4.15, -5.6, 4.15, 5.6, .10)
    # a veil of the thinnest silk lies in waves across the cover, flowers woven into it
    up = bez((-4.1, 2.4), (-2.6, 3.4), (-1.0, 1.9), (.8, 1.55), 30) + bez((.8, 1.55), (2.2, 1.2), (3.0, .6), (4.1, .55), 20)[1:]; dn = bez((4.1, -1.2), (2.8, -.9), (2.0, -1.8), (.6, -2.0), 20) + bez((.6, -2.0), (-1.0, -2.4), (-1.6, -4.4), (-4.1, -4.3), 30)[1:]
    d.p(f(up + dn))
    for k in range(4): a = .28 * k; w.s(f([(x, y - a - .10 * math.sin(x * 2 + k)) for x, y in up]), .13 - .02 * k, .05); w.s(f([(x, y + a * .9 + .10 * math.sin(x * 1.7 + k)) for x, y in dn]), .05, .12 - .02 * k)
    q = w.at(0, 0, 0, 1, s)
    for x, y, rr, a, n in ((-2.9, .9, .85, 1.2, 6), (-1.2, .3, .62, 3.4, 5), (-2.7, -2.0, .75, 5.2, 6), (.3, -.8, .55, 2.2, 5), (-1.0, -1.6, .45, .6, 4), (-3.4, -3.3, .45, 2.8, 4), (2.6, -.5, .40, 1.4, 4)): scroll(q, x, y, rr, a, 1.35, .10, n, rr * .75)
    for pts in (bez((-4.0, 1.9), (-3.0, -.5), (-2.6, -1.0), (-3.4, -4.0), 26), bez((-3.6, 1.6), (-1.6, 1.8), (-.6, -.4), (1.0, -.2), 26), bez((-2.4, -1.4), (-1.0, -.9), (.6, -1.8), (3.4, -.6), 24)): q.s(pts, .06); [q.leaf(*pts[i], r.uniform(0, TAU), .48, .13, False) for i in range(3, 24, 4)]
    for x, y, z in ((-1.95, 1.35, .34), (-3.5, -.55, .30), (-1.7, -.75, .38), (-.4, .75, .28), (-2.1, -3.1, .30)): flower(q, x, y, z, 6, x); q.d(x, y, z * .22, 0)
    e = w.at(0, 0, 0, 1, s); scroll(e, -.3, 4.2, .6, 1, 1.3, .07, 5, .5); scroll(e, .9, 3.4, .4, 3, 1.3, .06, 4, .4)
    for q in corners4(c, 4.15, 5.6):                       # a net of threads in every corner
        z = [(0, 0)] + arc(0, 0, 2.2, PI, 1.5 * PI, 20); [Pen(k.sh, q.x, q.y, q.a, 1, q.f).p(z, 0) for k in (d, w)]; n = Pen(g.sh, q.x, q.y, q.a, 1, q.f); n.s(arc(0, 0, 2.15, PI, 1.5 * PI, 20), .17)
        for k in (.55, 1.05, 1.55): m = math.sqrt(2.15 ** 2 - k * k); n.s([(-k, 0), (-k, -m)], .10); n.s([(0, -k), (-m, -k)], .10)
        [n.d(*pol(2.15, PI + (i + .5) * PI / 14), .13) for i in range(7)]


@book("rill", "painting", "tall", "silk", "hand", 5, 0xF7F4EA, 0xE2CF72, 0x9BDDEA, 0xE47A5E, 0x3FA8DC, 0x6CC486, leaves=0xE2CE74, at=(0, 0, .85))
def _(c):
    p, t, r, b, g = c.one, c.two, c.tri, c.qua, c.qui
    t.fill(-4.85, -6.25, 4.85, 6.25); t.fill(-3.3, -4.75, 3.3, 4.75, 0)
    for u, v in ((4.95, 6.35), (3.22, 4.66)):              # beaded cords on both sides of the band
        frame(p, u + .13, v + .13, .05); frame(p, u - .13, v - .13, .05); [p.at(x, y, a).p([(-.13, -.08), (.03, .08), (.13, .08), (-.03, -.08)]) for x, y, a in edge(u, v, .29)]
    for i, (x, y, a) in enumerate(edge(4.08, 5.5, 1.36)):  # red crosses between suns of three colours
        if i % 2 == 0: [r.at(x, y, k * PI / 2).leaf(.04, 0, 0, .56, .17, False) for k in range(4)]; p.d(x, y, .11)
        else:
            q = (b, g, p)[i // 2 % 3]; [q.at(x, y, k * TAU / 14).p([(-.10, .30), (.10, .30), (0, .56)]) for k in range(14)]; q.d(x, y, .36); (p if q is not p else r).d(x, y, .13); q.o(x, y, .24, .04, 0)


@book("dorothy", "dream", "silk", "silk", "hand", 7, 0xF2A4CE, 0xFFF6DE, 0xBC4696, 0xD878B2, 0xF9CBE4, leaves=0xF6B78C, at=(0, .55, .82))
def _(c):
    p, l, b, w, r = c.one, c.two, c.tri, c.qua, random.Random(12)
    for sx in (1, -1): w.s([(sx * 4.85, -6.2), (sx * 4.85, 6.2)], .22); p.s([(sx * 4.62, -6.2), (sx * 4.62, 6.2)], .05)
    B, L = Pen(b.sh, mirror=((1, 1), (-1, 1))), Pen(l.sh, mirror=((1, 1), (-1, 1)))
    stem = bez((.35, 6.5), (.7, 5.2), (.3, 3.8), (1.0, 2.6), 16) + bez((1.0, 2.6), (2.1, 1.6), (2.2, .2), (1.4, -.9), 16)[1:] + bez((1.4, -.9), (.4, -2.0), (.4, -3.4), (.5, -6.5), 18)[1:]
    B.s(stem, .13); B.s(bez((1.35, 1.9), (1.0, 1.2), (.75, 1.3), (.45, .9), 10), .06)
    for i, a0, n in ((1, 1.0, 5), (4, .75, 6), (8, .65, 7), (12, .9, 6), (15, .35, 5), (31, -.35, 5), (34, -.8, 7), (37, -.55, 6), (41, -.75, 6), (45, -.9, 5)):          # boughs reach outwards from two bending stems, thick with small pointed leaves
        x, y = stem[i]; L0 = min(4.55 - x, 3.6); pts = bez((x, y), (x + L0 * .4, y + L0 * .22 * a0), (x + L0 * .7, y + L0 * a0 * .75), (x + L0, y + L0 * a0 * 1.1), 18); pts = [q for q in pts if abs(q[1]) < 6.3] or [(x, y)]; B.s(pts, .08, .045)
        for k in range(3, len(pts), 3):
            for f in (1, -1):
                h = math.atan2(pts[min(len(pts) - 1, k + 1)][1] - pts[k - 1][1], pts[min(len(pts) - 1, k + 1)][0] - pts[k - 1][0]) + f * r.uniform(.6, .9); X, Y = pts[k][0] + .30 * math.cos(h), pts[k][1] + .30 * math.sin(h)
                if abs(X) < 4.3 and math.hypot(X - 3.55, Y - .55) > 1.2: B.s([pts[k], (X, Y)], .04); q = L.at(X, Y, h); q.p([(0, 0), (.14, .13), (.30, .10), (.50, 0), (.30, -.10), (.14, -.13)])
    for k in range(9): a = k * TAU / 9 + .2; x, y = 3.55 + 1.25 * math.cos(a), .55 + 1.25 * math.sin(a); B.s([(3.55 + .5 * math.cos(a), .55 + .5 * math.sin(a)), (x, y)], .045); L.at(x, y, a).p([(-.1, 0), (.10, .15), (.45, 0), (.10, -.15)]) if x < 4.5 else None       # leaves round the great lights
    for i in range(3, 46, 4): x, y = stem[i]; L.leaf(x, y, PI - r.uniform(.2, 1.0) * (1 if i % 8 < 4 else -1), .36, .11, False) if abs(y - .5) > 2.2 else None
    for x, y, a in ((3.55, .55, .50), (3.9, 3.3, .22), (1.9, 5.5, .20), (4.2, -1.9, .20), (3.3, -5.3, .22), (1.45, 4.3, .13), (4.3, 2.1, .13), (2.2, -4.6, .13), (4.3, 5.4, .14), (4.2, -4.1, .12)):
        for sx in (1, -1): w.d(sx * x, y, 1.45 * a); p.d(sx * x, y, a)
    for y in (6.0, -5.6): p.p([(.4 * math.cos(q), y + .2 * math.sin(q)) for q in np.linspace(0, TAU, 24)])


@book("kaiser", "vortex", "bound", "calf", "hand", 6, 0x3448BE, 0xBFD8CE, 0x3F78B0, 0x243494, leaves=0xD2D6B4, at=(0, 0, .78))
def _(c):
    p, t, d = c.one, c.two, c.tri; U, V, u, v = 4.75, 6.15, 3.62, 5.0
    t.fill(-U, -V, U, V); t.fill(-u, -v, u, v, 0); frame(p, U, V, .12); frame(p, u, v, .12); frame(p, U - .17, V - .17, .04); frame(p, u + .17, v + .17, .04)
    mx, my = (U + u) / 2, (V + v) / 2
    def run(z, L, n):                                      # a vine that rolls along the border, a leafy curl in each bay
        d0 = 2 * L / n; z.s([(a, .24 * math.sin((a + L) / d0 * PI)) for a in np.linspace(-L, L, 24 * n)], .09)
        for i in range(n): f = 1 if i % 2 == 0 else -1; m = -L + (i + .5) * d0; z.s([(m + a, f * (-.06 + b)) for a, b in curl(0, 0, .20, .04, PI / 2, 1.3, 16)], .07); z.leaf(m + d0 * .30, f * .20, f * .8, .30, .08, False); z.leaf(m - d0 * .30, f * .20, PI - f * .8, .30, .08, False); z.d(m, -f * .30, .05)
    for sy in (1, -1): run(p.at(0, sy * my, 0 if sy > 0 else PI), u - .1, 7)
    for sx in (1, -1): run(p.at(sx * mx, 0, PI / 2 * sx), v - .1, 9)
    for sx in (1, -1):
        for sy in (1, -1): p.o(sx * mx, sy * my, .34, .08); [p.leaf(sx * mx, sy * my, k * PI / 2 + PI / 4, .34, .1, False) for k in range(4)]
    for q in corners4(c, u - .24, v - .24): lace(q, .86, .10); scroll(q, -1.05, -1.05, .34, 1.0, 1.3, .08, 4, .28)
    E = [(x, y * 1.05) for x, y in (pol((2.45 if i % 6 == 0 else 2.10 if i % 3 == 0 else 1.95 if i % 2 else 1.78), PI / 2 + i * TAU / 24) for i in range(24))]; d.p(E); d.d(0, 0, 1.52, 0); d.s([pol(1.40, a) for a in np.linspace(0, TAU, 40)], .05)          # a dark lace star round the leaves


@book("secre", "sealing", "plate", "calf", "rune", 5, 0x1E38C8, 0xB9CFF6, 0x8A3C98, 0x6E2A7C, 0xB066BC, leaves=0xA858B4, at=(0, 0, .72))
def _(c):
    p, t, d, h = c.one, c.two, c.tri, c.qua; u, v = 4.55, 5.95; r = random.Random(2)
    for sy in (1, -1): p.s([(-u + 1.2, sy * v), (u - 1.2, sy * v)], .22); p.s([(-u + 1.2, sy * v), (u - 1.2, sy * v)], .05, v=0)
    for sx in (1, -1): p.s([(sx * u, -v + 1.2), (sx * u, v - 1.2)], .22); p.s([(sx * u, -v + 1.2), (sx * u, v - 1.2)], .05, v=0)
    for q in corners4(c, u, v):                            # a knot of silver wire in every corner
        for x, y in ((0, 0), (-.72, 0), (0, -.72), (-.72, -.72)): q.o(x, y, .40, .10)
        for x, y, a in ((.18, .18, 0), (-.95, .22, 1.5), (.22, -.95, 4.6), (-.36, -.36, 3), (-1.0, -.95, 2.6)): q.s(curl(x, y, .26, .05, a, 1.2, 16), .08)
        for m in (lambda z: z, lambda z: [(b, a) for a, b in z]): q.t(m([(-.9, 0), (-1.3, .16), (-1.75, .02)]), .24); q.t(m([(-.9, 0), (-1.3, -.2), (-1.65, -.3)]), .18); q.s(m(curl(-1.2, .30, .18, .04, 3, 1.1, 12)), .07)
        q.t([(-.7, -.7), (-1.1, -1.1), (-1.5, -1.35)], .22); q.d(-.36, -.36, .10)
    t.p([((1.62 + .10 * math.sin(3 * a + .5) + .08 * math.sin(7 * a)) * math.cos(a), (1.66 + .10 * math.sin(3 * a + .5) + .08 * math.sin(5 * a + 1)) * math.sin(a)) for a in np.linspace(0, TAU, 80)])       # the wax seal
    d.o(0, 0, 1.28, .13); h.s(arc(0, 0, 1.44, 1.6, 3.4, 20), .10); h.s(arc(0, 0, 1.08, 4.7, 6.4, 18), .06); d.d(0, 0, 1.02)


# ------------------------------------------------------------------ the first Wizard King and the elves' enemies
@book("lemiel", "light", "bound", "calf", "hand", 8, 0xCFB836, 0x9A7A1E, 0xF6F0C4, 0xB89C2E, 0xE2D474, 0xD0C074, leaves=0x9A7A1E, at=(0, -.05, .86))
def _(c):
    p, w, g, l, e = c.one, c.two, c.tri, c.qua, c.qui
    P, W, G, L, _ = mirrored(c); E = Pen(e.sh, mirror=P.m)
    q = bez((0, 6.30), (.10, 5.80), (.40, 5.62), (.62, 5.62), 8) + [(1.10, 5.62), (1.10, 5.28)] + bez((1.10, 5.28), (2.05, 5.62), (2.75, 4.95), (2.32, 4.30), 12) + bez((2.32, 4.30), (2.9, 4.62), (3.62, 4.30), (3.56, 3.55), 12)[1:] + [(4.12, 3.55), (4.12, 3.12)] + bez((4.12, 3.12), (4.30, 2.92), (4.62, 2.90), (4.72, 2.62), 6) + [(4.72, 0)]
    W.p(q + [(0, 0)]); G.s(q[:-1], .26); L.s([(x * 1.04, y * 1.03) for x, y in q[:-1]], .06); G.s([(4.72, 2.62), (4.72, 0)], .10)          # the pale field, stepped and lobed
    for x, y, r, a, f in ((1.38, 5.02, .22, 2.2, 1), (2.10, 4.52, .24, .2, -1), (2.68, 4.12, .22, 2.2, 1), (3.34, 3.78, .22, .2, -1)): volute(G, x, y, r, a, 1.1, .12, f, .08)
    frame(e, 5.0, 6.4, .10); frame(l, 4.86, 6.26, .05)
    for k in corners4(c, 4.80, 6.20):                      # leafy scrolls pressed into the gold of the corners
        z = Pen(g.sh, k.x, k.y, k.a, 1, k.f); maple(z, -.62, -.62, .75 * PI, .62); volute(z, -1.55, -.42, .30, .3, 1.2, .13, 1, .09); volute(z, -.42, -1.75, .30, 1.3, 1.2, .13, -1, .09); feather(z, bez((-.4, -.25), (-1.1, .02), (-1.7, .0), (-2.25, -.35), 10), .26, 4); feather(z, bez((-.2, -.5), (.02, -1.3), (.02, -2.0), (-.30, -2.5), 10), .26, 4)
    B = Pen(p.sh, mirror=((1, 1), (-1, 1)))                # the two great scrolls that hold the leaves
    volute(B, .98, 1.50, .44, -.9, 1.25, .24, -1, .15); B.s(bez((.62, 1.16), (.95, .80), (1.45, .88), (1.62, 1.18), 14), .26, .20); volute(B, 1.86, 1.22, .28, 2.9, 1.1, .18, -1, .12)
    B.s(bez((1.80, 1.48), (3.35, 1.62), (3.72, -.45), (2.20, -1.22), 30), .20); B.s(bez((1.98, 1.14), (3.00, 1.18), (3.22, -.32), (2.05, -.98), 28), .15); B.s(bez((2.05, .84), (2.70, .82), (2.82, -.20), (1.95, -.72), 24), .12)
    feather(B, bez((2.10, -.80), (2.65, -.05), (2.10, .72), (1.28, .42), 18), .52, 6); volute(B, 1.42, .20, .22, 1.4, 1.0, .14, 1, .11)
    volute(B, 2.02, -1.46, .38, 1.1, 1.3, .22, -1, .14); feather(B, bez((2.05, -.82), (1.25, -.72), (.52, -1.10), (.60, -1.90), 18), .46, 6); volute(B, .92, -1.92, .33, 2.9, 1.25, .20, 1, .14)
    B.t([(1.52, -.62), (1.38, -.32), (1.42, .0)], .24); B.t([(1.30, -.72), (1.08, -.48), (1.02, -.20)], .20); B.t([(2.45, -1.12), (2.75, -1.45), (2.62, -1.82)], .22)
    maple(p, 0, 2.02, 0, 1.22)                              # a crown of broad leaves over them, a small one under
    for f in (1, -1): feather(p, [(f * x, y) for x, y in bez((.12, 2.08), (.65, 1.98), (1.0, 2.30), (1.58, 2.10), 14)], .36, 5)
    maple(p, 0, -2.28, PI, .62)
    for sy in (1, -1):
        k = Pen(g.sh, 0, 0, 0 if sy > 0 else PI, 1); maple(k, 0, 4.98, 0, .95); maple(k, 0, 4.10, PI, .55); k.leaf(0, 4.15, PI / 2, .62, .13)
        for f in (1, -1): volute(k, f * .92, 4.52, .32, 2.6 if f > 0 else 2.6, 1.2, .13, f, .10); feather(k, [(f * x, y) for x, y in bez((.25, 4.75), (.60, 5.05), (.95, 4.95), (1.35, 4.62), 12)], .26, 4)
    for x, y, r, a, f, t in ((3.48, 2.10, .86, 2.4, 1, 1.7), (1.18, 3.38, .50, .4, -1, 1.5), (4.12, .62, .32, 3.4, 1, 1.2), (3.42, -1.12, .74, 3.6, -1, 1.6), (2.20, -2.42, .46, .5, 1, 1.4), (1.10, -3.10, .38, 2.2, -1, 1.3), (4.15, -.12, .28, 2.2, -1, 1.1), (3.42, -2.55, .40, .2, 1, 1.3)):                                   # and vines in all the rest of the field
        volute(Pen(g.sh, mirror=B.m), x, y, r, a, t, .13, f, .11)
    Y = Pen(g.sh, mirror=B.m); feather(Y, bez((2.75, 1.45), (2.15, 1.95), (2.35, 2.9), (1.85, 3.75), 20), .40, 7); feather(Y, bez((2.72, -2.0), (2.1, -2.1), (1.75, -2.9), (1.45, -3.65), 16), .24, 5); Y.s(bez((2.45, -1.95), (3.2, -2.05), (3.7, -1.9), (4.05, -1.2), 14), .10)
    for x, y, a, z in ((3.35, 1.95, 2.2, .46), (3.62, 2.30, 5.0, .40), (3.05, 3.05, 1.0, .50), (1.62, 2.85, 3.6, .40), (3.95, 1.25, 5.2, .42), (3.25, -1.05, 2.6, .40), (2.85, -2.85, 4.2, .42), (1.65, -2.75, .6, .34), (4.1, -1.95, 5.4, .34)): Y.leaf(x, y, a, z, .11, False)


@book("rades", "soul_corpse", "thin", "hide", "jag", 6, 0x38282A, 0x8C763C, 0x282026, leaves=0x9A8242, at=(0, 0, 0))
def _(c):
    p, t = c.one, c.two
    P, T, *_ = mirrored(c); w = .25
    F = [(0, 6.15), (3.95, 6.15), (3.95, 5.45), (4.7, 5.45), (4.7, 0)]; T.p(F + [(0, 0)]); groove(P, F, .27); P.s([(3.95, 5.45), (4.7, 6.15)], .10); groove(P, [(3.05, 4.95), (3.95, 5.6)], .16); groove(P, [(3.55, 4.45), (4.45, 5.3)], .16)
    p.d(0, 0, 2.40, 0); groove(p, arc(0, 0, 2.25, 0, TAU, 70), .27); groove(P, [(0, 2.35), (0, 6.05)], .22); groove(P, [(2.35, 0), (4.6, 0)], .22)
    def crescent(x, y, r, a, d=.42, k=.84): q = moon(r, d, k); z = P.at(x, y, a); [Pen(P.sh, z.x, z.y, z.a, 1, 1, P.m).p(q, 0)]; groove(z, loop(q), .20, .30)
    crescent(2.55, 4.70, 1.22, .55); crescent(3.35, 3.75, 1.22, PI + .55); crescent(2.65, 4.62, .72, .9, .40, .8)           # two moons turn in each other in every quarter
    crescent(3.75, 1.25, .88, 1.1); crescent(3.05, 1.85, .60, 4.0)
    groove(P, bez((.95, 6.0), (1.55, 5.2), (.55, 4.9), (.55, 4.25), 16) + bez((.55, 4.25), (.6, 3.5), (1.3, 3.7), (1.75, 3.05), 14), .20); P.s(curl(.82, 2.90, .46, .08, 4.4, 1.35, 26), .15, .10); groove(P, bez((2.0, 2.0), (2.5, 2.6), (3.4, 2.3), (4.6, 2.7), 16), .19)
    P.s(bez((.15, 5.6), (.5, 5.3), (.9, 5.5), (1.35, 6.05), 10), .11); P.s(bez((2.45, .9), (2.9, .5), (3.0, .3), (3.0, .05), 8), .12); P.s(bez((4.6, .8), (4.2, .5), (4.15, .3), (4.2, .05), 8), .11)
    for f in (1, -1): q = [(f * (.42 - x), y) for x, y in moon(.98, -.42 + .95, .86)]; q = [(f * (.62 + .98 * -0 + x), y) for x, y in [(-a, b) for a, b in moon(.92, .50, .84)]]; p.p([(-x * 1.0, y) for x, y in q]) if False else p.p([(f * (.30 + x), y) for x, y in moon(.90, .52, .82)] if False else [(f * (.85 + a), b) for a, b in moon(.92, .50, .84)])
    p.fill(-.12, -.20, .12, .20)


@book("mars", "mineral", "crystal", "silk", "rune", 5, 0xC25632, 0xD8C850, 0xF6F8FE, 0x86C6E4, 0xF0EBA8, 0x9DB0DA, leaves=0xDCCB48, at=(-1.0, -.25, 0))
def _(c):
    p, t, b, y0, l, d, s = c.one, c.two, c.tri, c.qua, c.qui, c.dark, S(c); f = lambda z: [(-s * x, y) for x, y in z]
    seam = [(1.25, 6.7), (1.7, 5.9), (1.45, 5.0), (.75, 4.5), (.05, 3.7), (.1, 2.6), (-.35, 1.7), (.05, 1.0), (.65, .5), (.45, -.6), (-.1, -1.3), (-.5, -1.9), (-.85, -2.7), (-.45, -3.5), (-.05, -4.2), (-.3, -5.2), (.1, -6.7)]
    seam = sum((bez(seam[i], tuple(np.array(seam[i]) * .66 + np.array(seam[i + 1]) * .34 + (.16 * (-1) ** i, 0)), tuple(np.array(seam[i]) * .34 + np.array(seam[i + 1]) * .66 + (.16 * (-1) ** i, 0)), seam[i + 1], 6)[:-1] for i in range(16)), []) + [seam[-1]]
    t.p(f(seam + [(5.3, -6.7), (5.3, 6.7)]))               # half of the book is another book: white crystal, sewn on
    at = lambda y: min(seam, key=lambda q: abs(q[1] - y))[0]
    y0.p(f([(-4.95, 6.35), (at(6.0) - .1, 6.35), (at(5.4) - .1, 5.25), (-3.85, 5.25), (-3.85, -5.25), (at(-5.4) - .1, -5.25), (at(-6.0) - .1, -6.35), (-4.95, -6.35)]))
    for w, u, v in ((.16, 4.95, 6.35), (.15, 3.85, 5.25)): p.s(f([(at(v) - .1, v), (-u, v), (-u, -v), (at(-v) - .1, -v)]), w)
    n = 0                                                  # the gold frame: slanted bars between two rails, each bar broader at one end
    for y in np.arange(-5.0, 5.1, .52): n += 1; k = .13 if n % 2 else -.13; p.p(f([(-4.95, y - k - .10), (-4.95, y - k + .10), (-3.85, y + k + .07), (-3.85, y + k - .07)]))
    for sy in (1, -1):
        for x in np.arange(-3.6, at(sy * 5.8) - .25, .46): n += 1; k = .12 if n % 2 else -.12; p.p(f([(x - k - .09, sy * 6.35), (x - k + .09, sy * 6.35), (x + k + .06, sy * 5.25), (x + k - .06, sy * 5.25)]))
        p.s(f([(-4.95, sy * 6.35), (-3.85, sy * 5.25)]), .13)
    d.s(f(seam), .17); l.s(f([(x + .20, y) for x, y in seam]), .10)                                                  # a soft blue shadow under the torn lip
    for i, y in enumerate(np.arange(-5.9, 6.2, .70)): x = at(y); k = (.22, -.12, .05, -.24)[i % 4]; d.s(f([(x - .55, y - k), (x + .62, y + k)]), .07, .07); d.d(-s * (x - .55), y - k, .075); d.d(-s * (x + .62), y + k, .075)
    for x, y, r in ((3.0, 2.75, .62), (2.15, 3.20, .24), (2.05, 2.30, .28), (3.75, 2.05, .34), (3.95, 3.15, .20), (4.35, 4.75, .40), (3.55, 5.15, .18), (4.6, 5.4, .16), (2.25, 5.35, .24), (1.95, 4.55, .17), (1.8, -3.35, .56), (2.65, -2.95, .18), (.85, -4.55, .34), (1.55, -4.75, .18), (3.4, -2.3, .20), (1.3, -2.1, .14), (4.3, .3, .20), (3.4, -.9, .13)):
        b.d(-s * x, y, r); t.d(-s * x + .06 * r, y - .04 * r, r * .74); b.d(-s * x + .06 * r, y - .04 * r, r * .74, 0); l.s(arc(-s * x, y, r * .66, -1.5, .3, 10), .07 * min(1, r * 3)); [z.d(-s * x - .38 * r, y + .38 * r, r * .22, k) for z, k in ((b, 0), (t, 255))]
    for x, y, a in ((5.1, 6.4, 3.75), (4.5, 6.45, 3.4), (5.1, 5.9, 4.2), (3.3, -5.7, 1.0), (4.6, -6.3, 1.9), (3.9, -5.2, .7), (3.0, -6.2, .4)):
        q = l.at(-s * x, y, a if s < 0 else PI - a, 1, 1); q.s(bez((0, 0), (.5, .2), (.8, -.2), (1.4, .1), 12), .12, .05)
        for t0, e in ((.35, .7), (.65, -.8), (.95, .6)): q.s(bez((t0, .05), (t0 + .2, e * .3), (t0 + .15, e * .6), (t0 + .45, e * .85), 8), .07, .035)
    for z, x, y, r in ((p, -.95, -.40, .85), (b, 1.65, .05, .85)):
        z.at(-s * x, y).p([(0, r * 1.18), (r * .30, r * .30), (r, 0), (r * .30, -r * .30), (0, -r * 1.18), (-r * .30, -r * .30), (-r, 0), (-r * .30, r * .30)])
        (y0 if z is p else t).at(-s * x, y).p([(0, r * .95), (0, 0), (-r * .78, 0), (-r * .24, r * .24)]); z.at(-s * x, y).p([(0, r * .95), (0, 0), (-r * .78, 0), (-r * .24, r * .24)], 0)


@book("zenon", "bone", "bound", "calf", "jag", 6, 0x34373C, 0xD6DAE2, 0xB6BAC2, 0x70757C, 0xA2A7AF, leaves=0x26282C, at=(0, .05, .82))
def _(c):
    p, t, g, l, r = c.one, c.two, c.tri, c.qua, random.Random(9); R = 4.05
    frame(p, 5.0, 6.35, .11)
    for i in range(84):                                    # splinters of bone stand all round the ring
        a = i * TAU / 84; lim = min(4.9 / max(1e-6, abs(math.cos(a))), 6.2 / max(1e-6, abs(math.sin(a)))); L = min(lim, R + r.uniform(.45, 3.2))
        if lim > R + .3: (p if i % 3 else l).s([pol(R + .12, a), pol(L, a)], .12 if i % 3 else .15, .05)
    def bone(a, r0, r1, z=1.0):
        q = p.at(0, 0, a - PI / 2); q.p([(-.17 * z, r0), (.17 * z, r0), (.11 * z, (r0 + r1) / 2), (.20 * z, r1), (-.20 * z, r1), (-.11 * z, (r0 + r1) / 2)])
        for y, f in ((r0, -1), (r1, 1)): q.d(-.18 * z, y + f * .10, .20 * z); q.d(.18 * z, y + f * .10, .20 * z)
    def sword(a, r0, r1): q = l.at(0, 0, a - PI / 2); q.p([(-.10, r0 + 1.1), (.10, r0 + 1.1), (.09, r1 - .3), (0, r1), (-.09, r1 - .3)]); q.s([(-.42, r0 + 1.05), (.42, r0 + 1.05)], .14); q.s([(0, r0), (0, r0 + 1.0)], .15); [q.s([(-.08, r0 + .2 * k), (.08, r0 + .2 * k + .1)], .05, v=0) for k in range(1, 5)]; q.d(0, r0, .14)
    for a in (PI / 2, 1.5 * PI): bone(a, 1.55, 3.6, 1.25)
    for a in (.98, PI - .98, PI + .98, -.98): bone(a, 1.6, 4.9, 1.0)
    for a in (.52, PI - .52, PI + .52, -.52): bone(a, 1.9, 5.3 if False else 4.7, .8)
    for a in (.75, PI - .75, PI + .75, -.75): sword(a, 1.7, 5.0)
    p.o(0, 0, R, .22)
    for sx in (1, -1):                                     # two old axes in the upper corners
        q = l.at(sx * 4.0, 4.95, sx * -.8); q.s([(0, -2.2), (0, 1.0)], .16); q.p(bez((.05, .7), (.6, 1.1), (1.0, .7), (.95, .2), 8) + bez((.95, .2), (.6, .3), (.3, .1), (.05, .1), 8)); q.p([(-.05, .55), (-.8, .7), (-.05, .25)]); q.t([(0, .9), (0, 1.3), (0, 1.8)], .26)
    B = [(0, 1.18)] + bez((.0, 1.18), (.55, 1.18), (.95, 1.0), (1.05, .72), 8) + [(2.55, .72), (2.55, .52), (3.0, .52)] + bez((3.0, .52), (3.55, .45), (3.55, -.45), (3.0, -.52), 10) + [(2.55, -.52), (2.55, -.72), (1.05, -.72)] + bez((1.05, -.72), (.95, -1.0), (.55, -1.18), (0, -1.18), 8)
    B = B + [(-x, y) for x, y in B[::-1]]; [z.p([(x * 1.08, y * 1.16) for x, y in B], 0) for z in (p, l)]; t.p(B); g.s(loop(B), .16); p.s(loop([(x * 1.07, y * 1.14) for x, y in B]), .13)     # the plate that is nailed across
    for y in (-.36, -.18, 0, .18, .36): [t.s([(sx * 1.15, y), (sx * 3.1, y)], .05, v=0) or l.s([(sx * 1.15, y), (sx * 3.1, y)], .05) for sx in (1, -1)]
    for sx in (1, -1):
        for sy in (1, -1): q = p.at(sx * 3.35, sy * .85, 0, 1, sx); q.s([(x, sy * y) for x, y in curl(0, 0, .36, .06, 3.4, 1.3, 20)], .13); q.s([(x, sy * y) for x, y in bez((-2.3, .02), (-1.5, .35), (-.8, .05), (-.3, .2), 12)], .15, .10); q.t([(.1, sy * .35), (.5, sy * .4), (.85, sy * .1)], .22); q.t([(.2, sy * -.3), (.65, sy * -.25), (1.05, sy * -.55)], .20)
    for sy in (1, -1): p.d(0, sy * 1.42, .24); [p.d(sx * .38, sy * 1.35, .15) for sx in (1, -1)]


@book("vanica", "blood", "silk", "blotch", "jag", 5, 0x340A15, 0xB4203A, 0x5A1020, 0x7C1830, leaves=0xC02A44, at=(0, 0, .70))
def _(c):
    p, t, g, r = c.one, c.two, c.tri, random.Random(4)
    n = 170; B = [((2.12 + .10 * math.sin(5 * a) + .07 * math.sin(13 * a + 1) + .05 * math.sin(23 * a)) * math.cos(a), (2.12 + .10 * math.sin(5 * a) + .07 * math.sin(13 * a + 1) + .05 * math.sin(23 * a)) * math.sin(a)) for a in np.linspace(0, TAU, n)]
    t.p([(x * 1.35, y * 1.35) for x, y in B]); t.d(0, 0, 1.5, 0); p.p(B); p.p([(1.60 * math.cos(a) * (1 + .04 * math.sin(7 * a)), 1.60 * math.sin(a) * (1 + .04 * math.sin(9 * a + 2))) for a in np.linspace(0, TAU, n)], 0)            # a ring somebody drew in blood
    p.s(arc(0, 0, 1.38, .5, 2.6, 24), .09, .04); p.s(arc(0, 0, 1.40, 3.6, 5.6, 24), .10, .04); g.o(0, 0, 1.86, .05)
    for i in range(26):
        a = i * TAU / 26 + r.uniform(-.09, .09); L = r.choice((.35, .6, .9, 1.5, 2.2)); q = p.at(*pol(2.0, a), a - PI / 2); q.p([(-.17, 0), (.17, 0), (.05, L * .55), (.10, L * .92), (0, L), (-.10, L * .92), (-.05, L * .55)]); q.d(0, L * .95, .10 + .05 * (L > .8))
        if r.random() < .75: x, y = pol(2.2 + L + r.uniform(.2, 1.1), a + r.uniform(-.1, .1)); p.d(x, y, r.uniform(.05, .16)); g.d(x + .4, y - .3, .07)
    for x, L in ((-1.3, 1.6), (-.55, 2.7), (.1, 3.3), (.7, 2.1), (1.35, 2.5)): y = -math.sqrt(max(0, 4.4 - x * x)); p.s([(x, y + .2), (x, y - L)], .17, .08); p.drop(x, y - L, .17)
    for q in corners4(c, 5.0, 6.35):                       # and it dried in the corners
        z = Pen(t.sh, q.x, q.y, q.a, 1, q.f); z.p([(.3, .3)] + [(-(2.6 + .5 * math.sin(k * 2.2)) * math.cos(k * PI / 24), -(2.4 + .5 * math.sin(k * 1.7)) * math.sin(k * PI / 24)) for k in range(13)]); [q.d(-r.uniform(.3, 2.4), -r.uniform(.3, 2.4), r.uniform(.05, .14)) for _ in range(7)]


@book("dante", "gravity", "bound", "calf", "hand", 3, 0x5E4660, 0x9A82A8, 0x4A364E, 0x745A78, leaves=0xAE94BA, at=(0, 0, .62))
def _(c):
    p, t, g = c.one, c.two, c.tri
    g.d(0, 0, 4.65); t.d(0, 0, 4.05); g.d(0, 0, 2.75); t.d(0, 0, 1.75); g.d(0, 0, 1.25)
    for r, w in ((4.72, .13), (4.45, .05), (4.10, .09), (2.78, .13), (2.62, .05), (1.80, .10), (1.28, .11), (1.10, .05)): p.o(0, 0, r, w)
    for i in range(56): p.d(*pol(4.27, i * TAU / 56), .07)
    for i in range(16):                                    # sixteen weights in the ring, a mark between each two
        a = i * TAU / 16; x, y = pol(3.45, a); p.o(x, y, .46, .11); t.d(x, y, .40); p.o(x, y, .22, .05); q = p.at(*pol(3.45, a + PI / 16), a + PI / 16 - PI / 2); q.s([(0, -.42), (0, .42)], .07); q.d(0, .5, .07); q.d(0, -.5, .07)
    for i in range(32): a = i * TAU / 32; p.s([pol(1.90, a), pol(2.55, a)], .10 if i % 2 else .05); p.d(*pol(2.22, a + PI / 32), .06)
    for i in range(20): p.s([pol(1.36, i * TAU / 20), pol(1.70, i * TAU / 20)], .08)
    s = S(c); frame(p, 5.0, 6.4, .10); frame(p, 4.82, 6.22, .04)
    for x in (4.72,): [p.s([(s * (x + k), -6.2), (s * (x + k), 6.2)], .05) for k in (0,)]
    for sy in (1, -1): p.s([(-4.8, sy * 5.45), (4.8, sy * 5.45)], .09); p.s([(-4.8, sy * 5.2), (4.8, sy * 5.2)], .04); [p.s([(x, sy * 5.55), (x, sy * 6.12)], .05) for x in np.arange(-4.5, 4.6, .45)]


@book("lucius", "soul", "bound", "night", "hand", 8, 0x101014, 0xEDEDF1, 0x9C9CA6, leaves=0x141418, at=(0, 0, .95))
def _(c):
    p, t, r = c.one, c.two, random.Random(1); u, v = 4.95, 6.35
    frame(p, u, v, .13)
    def coin(x, y, R, s=0):                                # a white disc with a flower cut into it
        p.d(x, y, R); n = 12 if R > .7 else 10 if R > .4 else 7
        if R > .20:
            p.d(x, y, R * .14, 0); p.o(x, y, R * .84, .045, 0) if R > .4 else None
            for k in range(n):
                a = k * TAU / n + s; p.s([(x + pol(R * .26, a)[0], y + pol(R * .26, a)[1]), (x + pol(R * .52, a + .22)[0], y + pol(R * .52, a + .22)[1]), (x + pol(R * .72, a + .10)[0], y + pol(R * .72, a + .10)[1])], .05, v=0)
                if R > .7: p.s([(x + pol(R * .40, a + .30)[0], y + pol(R * .40, a + .30)[1]), (x + pol(R * .76, a + .30)[0], y + pol(R * .76, a + .30)[1])], .04, v=0)
    done = []
    for R, n in ((.95, 400), (.70, 600), (.50, 1200), (.33, 2200), (.20, 3800), (.11, 4000)):                       # the wall of coins, the same on both sides
        for _ in range(n):
            x, y = r.uniform(0, u - .2 - R), r.uniform(-v + .2 + R, v - .2 - R); d = math.hypot(x, y)
            if x < R + .05: x = 0
            d = math.hypot(x, y)
            if d < 3.12 + R or abs(d - 4.72) < .26 + R or any(math.hypot(x - a, y - b) < R + q + .07 for a, b, q in done): continue
            done.append((x, y, R)); coin(x, y, R)
            if x > 0: coin(-x, y, R)
    ring = [pol(4.72, a) for a in np.linspace(0, TAU, 160)]
    p.s(ring, .42); p.s(ring, .05, v=0)
    for i in range(72): p.at(*pol(4.72, i * TAU / 72), i * TAU / 72).s([(-.13, -.06), (.13, .06)], .045, v=0)
    p.d(0, 0, 3.08); p.d(0, 0, 2.62, 0)
    for i in range(30): q = p.at(*pol(2.85, i * TAU / 30), i * TAU / 30 - PI / 2); q.s(arc(0, -.08, .13, 0, PI, 8), .045, v=0); q.d(0, -.02, .035, 0)
    for i in range(24):                                    # white flames turn round the spade
        a = i * TAU / 24; q = p.at(*pol(1.62, a), a - PI / 2); q.t(bez((0, 0), (.34, .22), (.40, .60), (.12, .92), 12), .23); q.d(.15, .82, .09); q.t([(-.10, .05), (.08, .3), (.10, .55)], .10)
    p.d(0, 0, 1.55)
    for sx in (1, -1):                                     # and fine stems loop over the foot
        for k in range(3): p.s([(sx * x, y) for x, y in bez((4.7 - k * .5, -4.2), (2.4, -6.9 + k * .4), (.8, -4.4 - k * .3), (0, -5.9 + k * .4), 26)], .06); t.s([(sx * x, y) for x, y in bez((4.7 - k * .5, -4.2), (2.4, -6.9 + k * .4), (.8, -4.4 - k * .3), (0, -5.9 + k * .4), 26)], .12)


# ------------------------------------------------------------------ the Heart Kingdom
def flame_swirl(q):
    """A dragon of fire that turns about itself: a thick broken ring of flame, a branching blaze inside."""
    for a0, a1, r0, r1, w in ((.35, 3.0, 1.72, 1.55, .42), (3.35, 5.7, 1.72, 1.40, .42), (.9, 2.4, 1.32, 1.22, .15), (3.8, 5.2, 1.32, 1.20, .15)): q.t([((r0 + (r1 - r0) * t) * math.cos(a0 + (a1 - a0) * t), (r0 + (r1 - r0) * t) * math.sin(a0 + (a1 - a0) * t)) for t in np.linspace(0, 1, 22)], w)
    for a in (.9, 1.7, 2.5, 4.0, 4.8, 5.4): z = q.at(*pol(1.62, a), a); z.t([(0, -.1), (.22, .05), (.34, .42)], .22)
    q.s(bez((-.55, -1.15), (.15, -.55), (-.35, -.05), (.15, .65), 16), .26, .10)                                     # the blaze
    for x, y, a, L in ((-.15, -.55, .3, .85), (-.10, -.20, 2.5, .80), (-.05, .10, .75, .85), (.05, .30, 2.2, .75), (.15, .60, 1.3, .55), (.35, -.40, 1.3, .45), (-.55, .15, 1.2, .5)): z = q.at(x, y, a); z.t(bez((0, 0), (L * .35, .10), (L * .7, .02), (L, .28 * L), 10), .23)


@book("floga", "flame", "silk", "silk", "hand", 7, 0xCA3018, 0xF6A44E, 0xB02414, leaves=0xF9BC64, at=(0, -.15, .85))
def _(c):
    p, t = c.one, c.two
    P, *_ = mirrored(c)
    P.s([(0, 6.0), (3.3, 6.0)] + arc(4.55, 6.0, .95, PI, 1.5 * PI, 12) + [(4.55, 0)], .16); P.s([(0, 5.72), (3.1, 5.72), (3.3, 5.3)] + [(4.0, 4.75), (4.27, 4.6), (4.27, 0)], .05)
    for sx, sy in ((1, 1), (-1, 1), (1, -1), (-1, -1)): flame_swirl(p.at(sx * 2.05, sy * 2.95, 0 if sy > 0 else PI, 1.05, sx * sy))
    for sx in (1, -1):                                     # tongues reach from swirl to swirl over the top and the foot
        for sy in (1, -1): m = lambda z: [(sx * x, sy * y) for x, y in z]; p.t(m(bez((.1, 5.0), (1.2, 5.6), (2.6, 5.3), (3.7, 5.35), 14)), .20); p.t(m(bez((.3, 4.7), (.9, 4.9), (1.3, 4.6), (1.5, 4.9), 12)), .16); p.t(m([(3.6, 4.7), (3.9, 4.3), (3.85, 3.7)]), .2); p.t(m([(3.75, 1.9), (3.95, 1.3), (3.7, .8)]), .18)
    for sy in (1, -1): q = p.at(0, sy * 4.3, 0 if sy > 0 else PI); q.t([(0, -.7), (.10, .1), (0, .85)], .30); [q.s([(f * x, y) for x, y in curl(.32, .0, .25, .05, 3.5, 1.1, 16)], .09) for f in (1, -1)]


@book("gadjah", "lightning", "cord", "calf", "rune", 5, 0xD09A6A, 0xF3E3B6, 0x74304A, 0xE8D0A0, leaves=0xF6EAC4, at=(0, 0, .72))
def _(c):
    p, t, g = c.one, c.two, c.tri
    P, T, *_ = mirrored(c)
    def piece(q, w=.10): T.p(q); P.s(loop(inset(q, .10)), w)                                                         # a chip of wine-red leather let into the tan, a cream line inside its rim
    def sun(y):
        n = 11
        for i in range(n):
            a = PI / 2 + i * TAU / n; f = lambda r, b: (math.cos(a) * r - math.sin(a) * b, y + math.sin(a) * r + math.cos(a) * b); k = 1.0 if i % 2 else 1.10
            q = [f(1.12, -.24), f(1.86 * k, -.46), f(1.98 * k, -.20) if i % 3 == 0 else f(1.92 * k, 0), f(1.86 * k, .46), f(1.12, .24)]; t.p(q); p.s(loop(inset(q, .10)), .085)
        p.d(0, y, .90); [p.at(0, y, k * TAU / 26).p([(-.13, .84), (.13, .84), (0, 1.05)]) for k in range(26)]; p.o(0, y, .72, .03, 0)
    sun(3.3); sun(-3.3)
    piece([(.52, 5.92), (1.00, 6.36), (3.06, 4.35), (2.50, 2.10), (2.12, 2.22), (2.30, 4.10)])                                     # the broad angles that hold each sun
    T.p([(3.20, 3.98), (3.44, 3.62), (1.48, .42), (1.18, .60)]); P.s([(3.18, 3.75), (1.34, .62)], .035)     # two bars run to the middle
    piece([(3.56, 1.42), (2.44, 1.42), (3.22, 2.74), (3.56, 3.36)]); piece([(1.60, .12), (2.08, 1.16), (3.02, 1.16), (3.58, .52), (3.58, .12)])
    T.p([(.66, 1.22), (1.30, 1.70), (1.12, .84)]); T.p([(3.36, 1.22), (3.62, 1.22), (3.62, .78)]); T.p([(0, 5.62), (.62, 6.22), (0, 6.22)])
    piece([(3.40, 6.02), (2.00, 6.02), (3.16, 4.72)]); piece([(3.66, 5.80), (3.66, 3.85), (3.14, 4.55)], .08); piece([(1.36, 6.52), (1.70, 6.18), (3.30, 6.18), (3.30, 6.52)], .08)
    for y0, y1 in ((4.90, 6.44), (3.02, 4.66), (1.02, 2.78)): piece([(3.88, y0), (4.42, y0 + .12), (4.42, y1), (3.88, y1 - .12)], .09)
    T.p([(3.88, 0), (4.42, 0), (4.42, .80), (3.88, .72)]); P.s([(4.75, 0), (4.75, 6.5)], .05)
    t.p(ngon(6, 1.12, 0)); p.s(loop(ngon(6, .98, 0)), .05)


@book("lolopechka", "water", "silk", "silk", "rune", 7, 0x3C98DA, 0xDCF0F6, 0x8CA4C6, 0x6E8CB4, leaves=0xDDE9CC, at=(0, 0, .72))
def _(c):
    p, t, g = c.one, c.two, c.tri
    wave = lambda u, v, d: [(x, v + d * math.sin(x * 3.1)) for x in np.linspace(-u, u, 50)] + [(u + d * math.sin(y * 2.5), y) for y in np.linspace(v, -v, 70)] + [(x, -v - d * math.sin(x * 3.1)) for x in np.linspace(u, -u, 50)] + [(-u - d * math.sin(y * 2.5), y) for y in np.linspace(-v, v, 70)]
    t.p(wave(2.95, 4.45, .13)); p.s(loop(wave(3.02, 4.52, .13)), .13); frame(p, 4.9, 6.3, .05); [p.at(x, y, a + .6).p([(-.13, -.06), (.13, -.06), (.13, .06), (-.13, .06)]) for x, y, a in edge(4.78, 6.18, .26)]
    for i, (x, y, a) in enumerate(edge(3.95, 5.35, 1.02)): # waves curling in pairs all the way round
        q = p.at(x, y, a, 1, 1 if i % 2 else -1); q.s(curl(0, .02, .43, .06, -1.0, 1.55, 30), .12, .07); q.t(bez((.30, -.35), (.55, -.55), (.62, -.1), (.50, .25), 8), .16); q.t([(-.35, .35), (-.55, .6), (-.35, .72)], .15); q.d(.52, .52, .07); q.d(-.52, -.45, .06); q.t([(.1, -.45), (.2, -.65), (.42, -.7)], .13)
    for q in corners4(c, 4.45, 5.85): [q.t([(0, 0), pol(.5, a), pol(1.0, a)], .22) for a in (PI + .1, PI + .45, PI + .785, PI + 1.12, PI + 1.47)]
    G = Pen(g.sh, mirror=((1, 1), (-1, 1), (1, -1), (-1, -1))); G.s(curl(.85, .85, .34, .06, 3.9, 1.3, 20), .12); G.s(bez((0, 1.45), (.5, 1.1), (1.0, 1.4), (1.25, .75), 12) + bez((1.25, .75), (1.7, .5), (1.2, .3), (1.55, 0), 10), .12); G.t([(.1, 1.3), (.2, 1.6), (0, 1.95)], .2); G.leaf(1.3, .2, .5, .6, .14)


# ------------------------------------------------------------------ the Underwater Temple
def starfish(p, x, y, r, a=0.0, v=255): p.p([(x + pol(r if i % 2 == 0 else r * .40, a + i * PI / 5)[0], y + pol(r if i % 2 == 0 else r * .40, a + i * PI / 5)[1]) for i in range(10)], v); [p.d(x + pol(r * k, a + i * TAU / 5)[0], y + pol(r * k, a + i * TAU / 5)[1], r * .055, 0) for i in range(5) for k in (.22, .42, .62)]
def shell(p, x, y, r, a=0.0): q = p.at(x, y, a, r); q.p([(0, -.8)] + [(1.0 * math.cos(b) * (1 + .05 * math.cos(b * 14)), math.sin(b) * (1 + .05 * math.cos(b * 14))) for b in np.linspace(-.25, PI + .25, 40)]); [q.s([(0, -.7), pol(.88, PI / 2 + k * .42)], .055 / r, v=0) for k in range(-3, 4)]; q.p([(-.3, -.95), (.3, -.95), (.12, -.62), (-.12, -.62)])


@book("kahono", "song", "silk", "silk", "hand", 7, 0xDC6C68, 0xFCF4EE, 0xFBF1EC, 0xC74A62, 0xE78E86, leaves=0xCE5054, at=(0, -1.9, .80))
def _(c):
    p, w, m, l, s, r = c.one, c.two, c.tri, c.qua, S(c), random.Random(3); f = lambda z: [(-s * x, y) for x, y in z]
    up = bez((-5.3, -.2), (-3.4, -.6), (-2.4, -.9), (-.9, -.75), 20) + bez((-.9, -.75), (1.2, -.4), (2.4, .3), (5.3, .1), 24)[1:]
    dn = [(5.3, -3.0)] + bez((5.3, -3.0), (3.0, -2.6), (2.2, -3.0), (1.5, -3.15), 16) + bez((1.5, -3.15), (.7, -3.3), (.9, -4.0), (1.7, -3.9), 12)[1:] + bez((1.7, -3.9), (-1.2, -4.3), (-2.8, -3.4), (-5.3, -3.2), 22)[1:]
    w.p(f(up + dn)); m.s(f(up), .07); m.s(f(dn[1:]), .07); l.s(f([(x, y + .28) for x, y in up]), .10); l.s(f([(x, y - .28) for x, y in dn[1:]]), .10)                                    # a white current runs across
    for _ in range(26): x, y = r.uniform(-4.9, 4.9), r.uniform(-6.2, 6.2); l.d(x, y, r.uniform(.05, .16)) if y > 1.2 or y < -4.8 else None
    starfish(p, -s * 3.5, 4.8, 1.12, .5); shell(p, s * 3.5, 4.9, 1.0, .35 * s); starfish(p, s * 2.0, 5.6, .42, 1.0); starfish(m, s * 4.3, 2.9, .62, .2); shell(p, -s * 3.9, 2.4, .62, -.5); starfish(p, -s * 1.5, 5.5, .36, .1); starfish(p, -s * 3.6, -5.3, .95, .9); shell(p, s * 3.6, -5.2, .95, 2.7); starfish(m, 0, -5.5, .5, .4); shell(p, s * 1.5, -5.6, .42, 0); starfish(p, -s * 1.7, -5.7, .34, 1.4)
    m.s(curl(-s * 1.9, 3.7, .48, .06, 0, 1.7, 30), .12); m.s(curl(s * 1.2, 4.3, .34, .05, 2, 1.5, 24), .10)                        # sea snails
    for x, y, q in ((-2.7, 3.5, .16), (2.4, 3.9, .20), (.2, 5.5, .22), (.6, 4.9, .13), (4.4, 1.6, .22), (4.0, 1.2, .13), (-4.6, 1.2, .18), (-.8, 3.9, .14), (3.0, 2.6, .14), (-2.6, -4.9, .17), (2.5, -4.7, .15), (.9, -5.0, .13), (-4.7, 6.0, .16), (4.8, 6.0, .13)): p.o(-s * x, y, q, .075)


@book("kiato", "butoh", "silk", "silk", "brush", 5, 0x54C4E8, 0x2A70B4, 0xF7FCFF, 0x9FE2F6, leaves=0x3D86CC, at=(.3, -1.05, .85))
def _(c):
    p, w, l, s = c.one, c.two, c.tri, S(c); f = lambda z: [(-s * x, y) for x, y in z]
    up = [(-5.3, -.10)] + bez((-5.3, -.10), (-3.6, -.35), (-2.6, .0), (-1.9, -.02), 14) + bez((-1.9, -.02), (-1.0, -.05), (-1.1, .62), (-1.9, .62), 12) + bez((-1.9, .62), (-3.0, .62), (-3.0, 1.35), (-2.0, 1.36), 12) + [(5.3, 1.50)]
    dn = [(5.3, -2.25), (2.3, -2.42)] + bez((2.3, -2.42), (1.1, -2.46), (1.1, -3.1), (2.1, -3.12), 12) + bez((2.1, -3.12), (3.0, -3.16), (2.9, -3.9), (2.1, -3.96), 12) + bez((2.1, -3.96), (-1, -4.1), (-3, -4.5), (-5.3, -4.30), 20)
    w.p(f(up + dn)); [z.s(f(q), k) for q in (up, dn) for z, k in ((l, .42), (p, .13))]; [p.s(f([(x, y + d) for x, y in q]), .05) for q, d in ((up, .26), (dn, -.26))]                         # the river that folds back on itself
    for B in (((-2.7, 5.4, .85), (-3.4, 4.5, .72), (-2.9, 4.7, .75)), ((-1.0, 4.05, .55),), ((-1.95, 3.5, .30), (-1.65, 3.35, .22)), ((.15, 5.3, .36),), ((-1.3, 5.2, .15),), ((-4.9, 5.6, .55),), ((3.35, 6.0, .22), (3.9, 6.0, .30), (4.3, 5.7, .24), (3.8, 5.45, .20), (4.4, 4.95, .22)), ((3.9, -3.3, .34), (4.3, -2.95, .2), (4.0, -3.75, .18)), ((2.6, -5.7, .72), (3.4, -5.5, .62), (3.0, -5.2, .5)), ((4.4, -5.0, .24),), ((-3.6, -5.8, .46), (-3.1, -5.5, .30)), ((-1.2, -5.5, .26),), ((.4, -5.1, .18),), ((3.0, 3.0, .24),), ((4.3, 2.6, .16),)):
        for x, y, r in B: p.d(-s * x, y, r + .09)
        for x, y, r in B: p.d(-s * x, y, r - .02, 0); w.d(-s * x, y, r)
    for x, y in ((1.6, 4.2), (2.4, 5.0), (-4.3, 2.6), (-3.2, 2.2), (.8, 2.8), (-.4, -5.8), (1.4, -4.9)): l.d(-s * x, y, .16)


@book("karna", "light", "bound", "night", "hand", 6, 0x24389C, 0xD9BE58, 0x3850B8, leaves=0xC9A53C, at=(0, 0, .60))
def _(c):
    p, t = c.one, c.two
    def orbit(a, b, turn, k=1.0):                          # a thin gold ellipse that flares where it turns back
        for i in range(120):
            f = lambda j: (a * math.cos(j * TAU / 120) * math.cos(turn) - b * math.sin(j * TAU / 120) * math.sin(turn), a * math.cos(j * TAU / 120) * math.sin(turn) + b * math.sin(j * TAU / 120) * math.cos(turn)); w = .065 + .17 * k * abs(math.cos((i + .5) * TAU / 120)) ** 14; p.s([f(i), f(i + 1)], w)
    orbit(5.55, 1.15, 1.92, 1.25); orbit(5.55, 1.15, PI - 1.92, .8); orbit(5.1, 3.55, 1.05, .5); orbit(5.1, 3.55, PI - 1.05, .5); orbit(4.75, 1.75, .30, .8); orbit(4.75, 1.75, PI - .30, .8)
    for i in range(24): a = i * TAU / 24; t.s([pol(1.0, a), pol(2.5 if i % 2 else 1.8, a)], .08, .02)                       # light behind the leaves
    for r, n in ((.18, 9), (.11, 14)):
        q = random.Random(n); [p.d(q.uniform(-4.8, 4.8), q.uniform(-6.2, 6.2), r * .5) for _ in range(n)]
    for x, y, r in ((-3.7, 5.0, .5), (3.9, -4.7, .55), (4.1, 4.9, .34), (-4.0, -5.1, .36)): p.star(x, y, r, 4, .22)
