"""The covers of the named owners' books, each drawn after that character's own grimoire in the anime (Lucius: the manga). The pictures were studied on the English Black Clover wiki
(File:<Name> grimoire.png) and never copied or committed; docs/owner/grimoires/CANON_BOOKS.md says what each book looks like there. Used by grimoire_designs.py.

A cover has three inks: 1 the metal (c.one), 2 a second colour (c.two), 3 sunk, a darker field (lo under the inks, c.dark over the second colour).
"""
import math
import random

import numpy as np

from grimoire_designs import TAU, Pen, arc, bez, corners4, curl, lo, ngon, pol, rose, sides

PI = math.pi
CANON_LAYOUT = {}
# id: (sign of the magic, (body, leather, border, layout, settings, handwriting, signs on the circle), cover, metal, second colour)
BOOK = {}


def book(id, sgn, body, leather, border, hand, n, cover, metal, second=0):
    def reg(f):
        CANON_LAYOUT["canon_" + id] = f
        BOOK[id] = (sgn, (body, leather, border, "canon_" + id, {}, hand, n), cover, metal, second)
        return f
    return reg


# ------------------------------------------------------------------ parts
def both(f):
    f(lambda q: q); f(lambda q: [(y, x) for x, y in q])


def acanthus(q, z=1.0, w=.2):
    """A leafy corner scroll; the pen stands in the corner, -x and -y lead inwards along the edges."""
    q = q.at(0, 0, 0, z)
    def arm(m):
        q.s(m(bez((-.1, -.35), (-1.0, .15), (-1.9, -.5), (-2.9, .0), 22)), w * 1.2, w * .5)
        q.s(m(curl(-1.35, -.95, .62, .1, 1.7, 1.25)), w, w * .5)
        q.t(m([(-2.0, -.22), (-2.4, -.7), (-2.35, -1.25)]), .36); q.t(m([(-2.9, 0), (-3.4, -.05), (-3.85, -.4)]), .34); q.t(m([(-.7, -.05), (-.9, .2), (-1.3, .3)]), .26)
    both(arm); q.t([(-.1, -.1), (-.8, -.8), (-1.7, -1.7)], .55)


def spray(q, z=1.0, n=5):
    """A fan of round-ended leaves, growing inwards from a corner."""
    for i in range(n):
        a = PI + (i + .5) * (PI / 2) / n; L = z * (1.9 if i == n // 2 else 1.45)
        q.s([(0, 0), pol(L, a)], .13 * z); q.d(*pol(L, a), .24 * z)
        for t in (.45, .75): q.s([pol(L * t, a), pol(L * t + .42 * z, a + .6)], .12 * z); q.s([pol(L * t, a), pol(L * t + .42 * z, a - .6)], .12 * z)


def vine(p, pts, w=.13, step=9, z=.34, leaf=True):
    """A stem with a leaf or a curl on either side in turn."""
    p.s(pts, w)
    for i in range(4, len(pts) - 2, step):
        (ax, ay), (bx, by) = pts[i - 1], pts[i + 1]; a = math.atan2(by - ay, bx - ax); s = 1 if (i // step) % 2 else -1
        if leaf: p.leaf(*pts[i], a + s * .9, z * 2.2, z * .6, False)
        else: q = p.at(*pts[i], a, 1, 1); q.s([(x, y * s) for x, y in curl(.05, z, z, z * .2, -PI / 2, 1.1, 20)], .11, .07)


def cartouche(n, r, d, a0=0.0, kx=1.0, ky=1.0, m=160):
    """A closed line with n round lobes."""
    return [(kx * (r - d * abs(math.sin(n * (a + a0) / 2)) ** .7) * math.cos(a), ky * (r - d * abs(math.sin(n * (a + a0) / 2)) ** .7) * math.sin(a)) for a in np.linspace(0, TAU, m)]


def frame(p, u, v, w=.14): p.box(-u, -v, u, v, w)


def edge(u, v, step):
    """Points along a frame, the whole way round: x, y, angle of the way."""
    nx, ny = round(2 * u / step), round(2 * v / step)
    return [(-u + 2 * u * (i + .5) / nx, v, 0) for i in range(nx)] + [(u, v - 2 * v * (i + .5) / ny, -PI / 2) for i in range(ny)] + [(u - 2 * u * (i + .5) / nx, -v, PI) for i in range(nx)] + [(-u, -v + 2 * v * (i + .5) / ny, PI / 2) for i in range(ny)]


def bare(c, r=1.62): c.one.d(0, 0, r, 0); c.two.d(0, 0, r, 0)


def S(c): return -1 if c.front else 1          # the side of the spine


# ------------------------------------------------------------------ the Vermillions
@book("fuegoleon", "flame", "bound", "calf", "none", "hand", 8, 0x8E2418, 0xC8983A)
def _(c):
    p, R = c.one, 3.75
    st = lambda k: [pol(k * (R if i % 2 == 0 else R * .70), PI / 2 + i * PI / 8) for i in range(17)]
    p.s(st(1), .24); p.s(st(.80), .13)
    for i in range(8):                                     # a heart in every point, loops between them
        a = PI / 2 + i * TAU / 8; q = p.at(*pol(R * .60, a), a - PI / 2)
        q.p(bez((0, .62), (.55, .2), (.5, -.35), (0, -.1), 10) + bez((0, -.1), (-.5, -.35), (-.55, .2), (0, .62), 10)); q.p([(0, .4), (.17, .1), (0, .02), (-.17, .1)], 0)
        q = p.at(*pol(R * .82, a + PI / 8), a + PI / 8 - PI / 2); q.s(arc(0, 0, .42, -.6, PI + .6, 16), .14); q.d(0, 0, .15)
    p.o(0, 0, 1.85, .16); c.sunk.append(1.78)
    for q in corners4(c, c.hw - .55, c.hh - .55): acanthus(q, .86, .24)


@book("mereoleona", "flame", "silk", "calf", "none", "hand", 12, 0xC2281A, 0xF09A34)
def _(c):
    p, n = c.one, 10
    p.s([(x, y) for x, y in cartouche(20, 4.55, .22, 0, 1, 1.12)], .16); p.s([(x * .93, y * .93 * 1.12) for x, y in ngon(n, 4.4) + ngon(n, 4.4)[:1]], .13)
    for i in range(n):                                     # lace: a flower in every field, stars of chords between
        a = PI / 2 + i * TAU / n; b = a + PI / n
        x, y = pol(3.35, b); y *= 1.12
        for k in range(6): p.d(x + .36 * math.cos(k * TAU / 6 + b), y + .36 * math.sin(k * TAU / 6 + b), .19)
        p.d(x, y, .16, 0); p.o(x, y, .66, .10)
        p.s([(pol(3.95, a)[0], pol(3.95, a)[1] * 1.12), (pol(2.35, b)[0], pol(2.35, b)[1] * 1.12), (pol(3.95, a + TAU / n)[0], pol(3.95, a + TAU / n)[1] * 1.12)], .11)
        p.at(*pol(2.3, a), a - PI / 2).t([(0, -.35), (.0, .2), (0, .95)], .42); p.d(*pol(2.05, b), .17)
    p.o(0, 0, 1.75, .16); c.sunk.append(1.68)
    for q in corners4(c, c.hw - .7, c.hh - .7): q.t([(0, 0), (-.5, -.2), (-1.3, -.1)], .4); q.t([(0, 0), (-.2, -.5), (-.1, -1.3)], .4)


@book("leopold", "flame", "bound", "calf", "none", "hand", 10, 0xC8402A, 0xF0A43A)
def _(c):
    p, r = c.one, random.Random(11)
    L = [r.uniform(.86, 1.12) for _ in range(28)]
    ray = lambda R, d: [(1.04 * pol(L[i % 28] * (R if i % 2 == 0 else R * d), PI / 2 + i * TAU / 28)[0], pol(L[i % 28] * (R if i % 2 == 0 else R * d), PI / 2 + i * TAU / 28)[1]) for i in range(29)]
    p.s(ray(4.2, .66), .24); p.s(ray(3.1, .74), .13)       # the burst with its crackling double line
    for i in range(14):
        a = PI / 2 + i * TAU / 14; p.at(*pol(2.05, a), a - PI / 2).t([(0, -.1), (.1, .3), (-.05, .85)], .3)
    bare(c, 1.85); p.o(0, 0, 1.8, .13); c.sunk.append(1.75)
    for q in corners4(c, c.hw - .6, c.hh - .6):            # flames that blow in from the corners
        for m, k in ((lambda t: t, 1), (lambda t: [(y, x) for x, y in t], .8)):
            q.t(m([(0, 0), (-1.0, -.15), (-2.2 * k, .05), (-3.2 * k, -.35)]), .5); q.t(m([(-.4, -.1), (-1.2, -.6), (-2.1 * k, -.75)]), .36); q.t(m([(-1.6, 0), (-2.2, .2), (-2.9 * k, .22)]), .24)


@book("mimosa", "plant", "bound", "calf", "none", "hand", 7, 0xC89A5C, 0x6E7E2C, 0xE07A28)
def _(c):
    p, t, r = c.one, c.two, random.Random(2)
    spots = [(-4.0, 4.0), (-4.1, 1.8), (-4.0, -.4), (-3.7, -2.4), (-2.6, -3.9), (-1.0, -3.2), (.4, -4.6), (1.6, -3.1), (3.0, -4.2), (3.9, -2.4), (4.1, -.3), (4.0, 1.9), (3.9, 4.1), (-2.0, -5.5), (2.1, -5.6), (-2.2, 4.9), (2.2, 4.9), (0, 5.3)]
    for a, b in zip(spots[:13], spots[1:13]): vine(p, bez(a, ((a[0] + b[0]) / 2 + .7, (a[1] + b[1]) / 2 + .3), ((a[0] + b[0]) / 2 - .6, (a[1] + b[1]) / 2 - .3), b, 16), .14, 5, .32)
    for i, (x, y) in enumerate(spots):                     # the garland of orange flowers
        z = .62 if i % 2 else .74
        for k in range(4): p.leaf(x, y, k * PI / 2 + .5 + i, z * 1.75, z * .34, False)
        p.d(x, y, z + .12, 0)
        for k in range(6): t.d(*(np.array((x, y)) + pol(z * .55, k * TAU / 6 + i)), z * .42)
        t.d(x, y, z * .2, 0); p.d(x, y, z * .18)
    for q in corners4(c, c.hw - 1.05, c.hh - 1.05): q.box(-.5, -.5, .5, .5, .13); q.p([(-.42, .42), (0, 0), (.42, .42)]); q.p([(-.42, -.42), (0, 0), (.42, -.42)])
    bare(c)


@book("kirsch", "cherry_blossom", "silk", "silk", "none", "brush", 5, 0xD8589C, 0xD0BE84, 0xF6EEF0)
def _(c):
    p = c.one; u, v = c.hw - .55, c.hh - .55
    p.s([(x * .98, y) for x, y in arc(0, 0, 1, 0, 0, 2)], .01)
    for f, w in ((0, .16), (.34, .09)): p.s([pt for sx, sy in ((1, 1), (-1, 1), (-1, -1), (1, -1)) for pt in (lambda A: A if sx * sy > 0 else A[::-1])([(sx * (u - f - 1.0 + x), sy * (v - f - 1.0 + y)) for x, y in ((1.0, 0), (.62, .1), (.55, .55), (.1, .62), (0, 1.0))])] + [(u - f, v - f - 1.0)], w)
    for q in corners4(c, u - .75, v - .75): acanthus(q, .62, .28); q.d(-.55, -.55, .3)
    c.two.p([(x * 1.0, y * 1.12) for x, y in arc(0, 0, 2.12, 0, TAU, 50)])      # the white oval in its wreath
    for k in range(26): a = k * TAU / 26; p.leaf(2.42 * math.cos(a), 2.42 * 1.12 * math.sin(a), a + PI / 2 + (.5 if k % 2 else -.5), .8, .2, False)
    p.s([(x, y * 1.12) for x, y in arc(0, 0, 2.22, 0, TAU, 60)], .13)
    for i in range(4): a = i * PI / 2; p.at(*((3.45, 0) if i == 0 else (0, 3.85) if i == 1 else (-3.45, 0) if i == 2 else (0, -3.85)), a).s([(-.2, .32), (.18, 0), (-.2, -.32)], .16)


# ------------------------------------------------------------------ the Silvas
@book("noelle", "water", "silk", "silk", "none", "hand", 6, 0xBFD6EA, 0xB99A48)
def _(c):
    p, s = c.one, S(c); u, v = c.hw - .7, c.hh - .7
    for k in range(9):                                     # the braid of lozenges beside the spine
        y = -4.0 + k * 1.0; p.s([(s * u, y + .5), (s * (u - .55), y), (s * u, y - .5)], .12); p.s([(s * (u - .55), y), (s * (u - 1.0), y + .3)], .1); p.d(s * (u - .2), y, .13)
    for sy in (1, -1):
        q = Pen(c.sh, s * (u - .6), sy * 2.1, 0, 1, s); g = lambda pts: [(x, y * sy) for x, y in pts]
        q.s(g(bez((0, 0), (-1.0, .3), (-1.4, 1.4), (-.6, 1.9), 18)), .15, .1); q.s(g(curl(-1.05, 1.35, .62, .1, .6, 1.2)), .13, .07); q.s(g(bez((-.4, .3), (-1.6, .1), (-2.4, .9), (-2.0, 1.7), 16)), .13, .08); q.s(g(curl(-2.35, 1.55, .42, .08, .2, 1.2)), .12, .07)
        for a, x, y in ((2.4, -1.4, .55), (1.2, -.9, 1.9), (2.9, -2.0, .6)): q.leaf(x, y * sy, a * sy, .8, .18, False)
        q = Pen(c.sh, s * u, sy * v, 0, 1, s); q.s(g(bez((0, 0), (-1.5, .1), (-2.0, -.8), (-3.2, -.5), 18)), .14, .08); q.s(g(curl(-1.5, -.7, .45, .08, 1.3, 1.2)), .12, .07); q.s(g(curl(-3.0, -.95, .42, .08, 1.6, 1.1)), .11, .07)
        q = Pen(c.sh, -s * u, sy * v, 0, 1, -s); q.s(g(bez((0, -1.7), (.05, -.6), (-.6, 0), (-1.8, 0), 18)), .13, .08); q.s(g(curl(-.75, -.8, .42, .08, .8, 1.2)), .12, .07)
        for a, x, y in ((-2.0, 0, -1.5), (3.0, -1.6, 0)): q.leaf(x, y * sy, a * sy, .75, .17, False)


@book("nozel", "mercury", "silk", "metal", "none", "hand", 7, 0xC2CFE4, 0x6E80AA)
def _(c):
    p = c.one; u, v = c.hw - .95, c.hh - .95
    for i, (x, y, a) in enumerate(edge(u, v, 1.05)): q = p.at(x, y, a, 1, 1); f = 1 if i % 2 else -1; q.s([(px, f * py) for px, py in bez((-.55, .15), (-.2, .4), (.2, -.2), (.55, .0), 12)], .16, .1); q.s([(px, f * py) for px, py in curl(.1, -.18, .3, .06, 1.4, 1.1, 18)], .11, .07)
    p.s(cartouche(8, 3.15, .55, PI / 8, .98, 1.08), .2); p.s([(x * .86, y * .86) for x, y in cartouche(8, 3.15, .55, PI / 8, .98, 1.08)], .1)      # the mirror frame round the emblem
    for sy in (1, -1):
        p.o(0, sy * 4.1, .42, .16); p.d(0, sy * 4.1, .14)
        for sx in (1, -1): q = Pen(c.sh, sx * .55, sy * 4.1, 0, 1, sx); q.t([(0, 0), (.6, .25 * sy), (1.4, 0)], .3); q.s([(x, y * sy) for x, y in curl(1.2, -.4, .36, .06, 1.6, 1.1)], .11, .07)
    for sx in (1, -1): p.t([(sx * 3.1, -.9), (sx * 3.45, 0), (sx * 3.1, .9)], .3)


# ------------------------------------------------------------------ the Black Bulls
def cloud(p, x, y, z=1.0, s=1):
    """A cloud as it is drawn on old silk: a lying lozenge of scales with two rolled ends and a tail in the wind."""
    q = p.at(x, y, 0, z, s)
    for k, (dx, dy, r) in enumerate(((0, .1, .55), (-.75, 0, .42), (.8, -.02, .45), (.25, .5, .38), (-.35, .45, .34))): q.d(dx, dy, r)
    q.p([(-1.5, -.1), (0, -.55), (1.6, -.15), (0, .3)])
    for dx in (-.7, 0, .7): q.s([(dx - .32, .02), (dx, .26), (dx + .32, .02), (dx, -.22), (dx - .32, .02)], .09, v=0)
    q.s(curl(-1.45, .12, .34, .06, -1.2, 1.2, 20), .15, .08); q.s(curl(1.6, .15, .34, .06, PI + 1.2, -1.2, 20), .15, .08)
    q.s(bez((.4, -.4), (1.5, -.9), (-.9, -1.3), (.3, -2.0), 24), .20, .08); q.s(curl(.05, -2.05, .3, .06, .3, 1.1, 18), .11, .07)


@book("yami", "dark", "cord", "night", "none", "brush", 5, 0x5A1468, 0x8684E0)
def _(c):
    p, s = c.one, S(c)
    for x, y, z, f in ((2.6, 4.9, 1.05, 1), (-.4, 5.6, .62, -1), (2.2, 2.35, .8, -1), (-3.3, 3.9, .85, 1), (-3.4, .6, .72, -1), (-2.7, -2.6, .95, 1), (3.5, -.9, .66, 1), (1.2, -3.2, .72, -1), (3.0, -4.6, .92, 1), (-3.9, -5.3, .6, -1), (-.6, -5.6, .62, 1)): cloud(p, s * x, y, z, f)
    bare(c)


@book("finral", "spatial", "tall", "calf", "none", "hand", 4, 0x3A4E2E, 0xB09A3C, 0x0C120C)
def _(c):
    p, t, s = c.one, c.two, S(c); u, v = c.hw - .5, c.hh - .5
    t.d(0, 0, 1.62); t.p([(-.62, -1.2), (.62, -1.2), (1.25, -4.6), (-1.25, -4.6)])                                # the keyhole
    for x in (-2.9, 2.9): t.p([(x, 1.5), (x + .34, -.7), (x + .85, -1.3), (x + .34, -1.9), (x, -4.2), (x - .34, -1.9), (x - .85, -1.3), (x - .34, -.7)])
    p.box(-u + .1, 2.55, u - .1, 4.0, .14)                                                                         # the plaited band
    for k in range(13):
        x = -u + .55 + k * (2 * u - 1.1) / 12
        if abs(x) > 1.0: p.s(bez((x - .36, 2.85), (x - .1, 2.85), (x + .1, 3.7), (x + .36, 3.7), 8), .13); p.s(bez((x - .36, 3.7), (x - .1, 3.7), (x + .1, 2.85), (x + .36, 2.85), 8), .13)
    p.d(0, 3.27, .95, 0); p.o(0, 3.27, .8, .15); p.d(0, 3.27, .30); [p.d(*(np.array((0, 3.27)) + pol(.45, k * TAU / 4 + .78)), .15) for k in range(4)]
    p.s([(s * (u - .1), v), (-s * u, v), (-s * u, -v), (s * (u - .1), -v)], .34); p.s([(s * (u - .1), v - .5), (-s * (u - .5), v - .5), (-s * (u - .5), 4.0)], .1); p.s([(s * (u - .1), -v + .5), (-s * (u - .5), -v + .5), (-s * (u - .5), 2.5)], .1)
    for sy in (1, -1): p.p([(-s * u, sy * v), (-s * (u - 1.3), sy * v), (-s * (u - 1.0), sy * (v - .7)), (-s * (u - .6), sy * (v - 1.0)), (-s * u, sy * (v - 1.4))])


@book("vanessa", "thread", "silk", "silk", "none", "hand", 9, 0xB888C4, 0xE6D696)
def _(c):
    p, s = c.one, S(c); u, v = c.hw - .5, c.hh - .5; q = Pen(c.sh, 0, 0, 0, 1, s)
    q.o(3.6, 3.6, .95, .13); q.s(curl(3.6, 3.6, .85, .1, 0, 3.2, 70), .10)                                       # the ball the threads run from
    for k, (a, b, e) in enumerate((((2.7, 3.9), (-1.0, 6.2), (-4.7, 4.4)), ((2.7, 3.6), (-1.8, 5.2), (-4.7, 1.6)), ((2.8, 3.3), (-2.4, 3.8), (-4.7, -1.6)), ((3.0, 3.0), (-2.6, 1.4), (-4.4, -5.4)), ((3.3, 2.7), (-1.6, -1.8), (-2.0, -5.9)), ((3.7, 2.6), (1.0, -2.6), (1.2, -5.9)), ((4.2, 2.8), (3.2, -1.0), (4.6, -4.2)))):
        m = ((a[0] + b[0]) / 2, (a[1] + b[1]) / 2 + .6); q.s(bez(a, m, b, e, 40), .13, .10)
    for k in range(5):                                     # the webs between them
        t = .30 + k * .15; q.s(bez((2.7 - t * 6.6, 4.4 - t * 1.5 + 1.0 * math.sin(t * 3)), (2.0 - t * 5.2, 2.6 - t * 2.4), (2.4 - t * 4.2, 1.0 - t * 4.0), (3.4 - t * 2.2, 1.4 - t * 6.6), 24), .09)
    for x, y, r, a in ((-3.9, 4.9, .55, 2.2), (-3.9, -4.6, .7, -2.6), (-1.6, -4.9, .55, -1.8), (1.7, -4.8, .6, -1.2), (3.9, -5.0, .7, -.6), (4.0, -1.4, .45, 0)): q.s(curl(x, y, r, r * .15, a, 1.4, 34), .13, .07)
    for x, y, a in ((-2.6, 5.3, 2.6), (-3.2, -2.9, -2.2), (2.6, -3.1, -1.0), (0, -4.3, -1.5)): q.leaf(x, y, a, .9, .2, False)
    bare(c, 1.55); p.o(0, 0, 1.62, .10)


@book("luck", "lightning", "bound", "silk", "none", "hand", 8, 0x74B4C0, 0xF0E2A0, 0xE8F3F2)
def _(c):
    p, t, d = c.one, c.two, c.dark; u, v = c.hw - .55, c.hh - .55
    frame(p, u, v, .20); m = 11; h = 15
    z = lambda n, L, j=.13: [(-L + 2 * L * i / n, j if i % 2 else -j) for i in range(n + 1)]
    for sy in (1, -1): p.s([(x, sy * (v - .75) + y) for x, y in z(18, u - .75)], .13)
    for sx in (1, -1): p.s([(sx * (u - .75) + y, x) for x, y in z(24, v - .75)], .13)
    U, V = u - 1.35, v - 1.35; t.fill(-U, -V, U, V)                                                               # the white panel with its grapevine, dark on it
    r = random.Random(5)
    for sx in (1, -1):
        for sy in (1, -1):
            q = Pen(d.sh, sx * U, sy * V, 0 if sy > 0 else PI, 1, sx if sy > 0 else -sx)
            vine(q, bez((-.2, -.1), (-2.2, -.3), (.2, -2.6), (-1.2, -V + .3), 40), .13, 6, .34); vine(q, bez((-.6, -.4), (-1.6, -1.2), (-2.4, -.4), (-U + .3, -1.0), 24), .12, 6, .30)
            for x, y in ((-.75, -2.1), (-2.35, -1.75), (-.7, -4.0)):
                for i, n in enumerate((3, 2, 1)): [q.d(x + (j - (n - 1) / 2) * .27, y - i * .24, .14) for j in range(n)]
            q.s(curl(-1.7, -2.6, .34, .06, 1, 1.3, 20), .1, .07)
    d.d(0, 0, 1.6, 0); d.o(0, 0, 1.75, .13)
    for sy in (1, -1): d.bolt(0, sy * 3.6, .85)


@book("gauche", "mirror", "crystal", "metal", "none", "hand", 4, 0x5350C0, 0xDDE2F8, 0x9AA2EC)
def _(c):
    p, t = c.one, c.two; u, v = c.hw - .55, c.hh - .55
    frame(p, u, v, .14); frame(p, u - 1.05, v - 1.05, .14)
    for x, y, a in edge(u - .52, v - .52, 1.05): p.at(x, y, a).p([(-.5, -.42), (.5, -.42), (0, .42)])                # the row of facets
    U, V = u - 1.05, v - 1.05
    t.fill(-U + .55, -V + .55, U - .55, V - .55); t.p([(0, V - .3), (U - .3, 0), (0, -V + .3), (-U + .3, 0)], 0); t.box(-U + .3, -V + .3, U - .3, V - .3, .1)
    p.s([(0, 3.55), (2.95, 0), (0, -3.55), (-2.95, 0), (0, 3.55)], .2); p.s([(0, 2.9), (2.4, 0), (0, -2.9), (-2.4, 0), (0, 2.9)], .1)      # the mirror
    for sx in (1, -1):
        for sy in (1, -1): p.s([(sx * 1.7, sy * 2.1), (sx * 2.35, sy * 2.9)], .11); p.s([(sx * 2.0, sy * 1.7), (sx * 2.65, sy * 2.4)], .09)
    bare(c, 1.55)


@book("magna", "magna", "bound", "scorched", "none", "hand", 6, 0xB4281A, 0xE8683A, 0x150B0B)
def _(c):
    p, t = c.one, c.two; u, v = c.hw - .75, c.hh - .75
    frame(p, u - .25, v - .25, .11)
    for q in corners4(c, u, v):                            # little flames lick round the frame
        both(lambda m: (q.s(m(curl(-.6, -.15, .42, .08, 1.0, 1.2)), .17, .09), q.t(m([(-.9, 0), (-1.5, .3), (-1.9, .05), (-2.4, .25)]), .32)))
    for y in (-1.6, 1.6):
        for sx in (1, -1): p.at(sx * (u - .25), y).t([(0, -.6), (sx * .28, 0), (-sx * .05, .8)], .34)
    for a, L0, L1 in ((.62, -3.0, 3.3), (PI - .62, -3.3, 3.0)):                                                     # a skull grown together with its crossbones; the emblem looks out of its eye
        q = t.at(-1.0, .1, a); q.s([(L0, 0), (L1, 0)], .95); [q.p([(L - f * .1, .45), (L + f * .9, 1.05), (L + f * .55, 0), (L + f * .9, -1.05), (L - f * .1, -.45)]) for L, f in ((L0, -1), (L1, 1))]
    t.p([(-1.0 + x * 3.0, .35 + y * 2.1) for x, y in arc(0, 0, 1, -.45, PI + .45, 50)] + [(-2.35, -1.5), (-2.0, -2.9), (.05, -2.9), (.4, -1.5)])
    t.d(0, 0, 1.78); t.d(0, 0, 1.52, 0); t.p([(-2.75 + x * .85, .1 + y * 1.0) for x, y in arc(0, 0, 1, 0, TAU, 30)], 0)
    t.p([(-1.45, -.95), (-1.05, -1.75), (-1.75, -1.7)], 0); [t.s([(x, -2.2), (x, -2.95)], .16, v=0) for x in (-1.65, -1.05, -.45)]


@book("zora", "ash", "bound", "stone", "none", "hand", 7, 0xBEC3C8, 0x4E5258)
def _(c):
    p = c.one
    for r, w in ((4.55, .13), (3.05, .22), (2.55, .10)): p.o(0, 0, r, w)
    for k in (0, PI): t = ngon(3, 3.0, PI / 2 + k); p.s(t + t[:1], .16)                                              # the six-pointed trap
    p.s(ngon(8, 1.9, PI / 8) + ngon(8, 1.9, PI / 8)[:1], .16); p.o(0, 0, 1.62, .13)
    for i in range(4):
        a = PI / 4 + i * PI / 2; x, y = pol(4.55, a); x, y = x * 1.06, y * 1.32
        p.d(x, y, 1.02, 0); p.o(x, y, 1.0, .16); p.p([(x + px, y + py) for px, py in arc(0, 0, .74, a - PI / 2 - 1.2, a + PI / 2, 20)]); p.o(x, y, .74, .08)
        b = i * PI / 2; x, y = pol(4.55, b); p.d(x * .98, y, .56, 0); p.o(x * .98, y, .5, .14); p.d(x * .98, y, .24)
    for i in range(24): a = i * TAU / 24; p.s([pol(3.3, a), pol(3.65 if i % 2 else 4.2, a)], .09)
    for sy in (1, -1): p.s(arc(0, 0, 5.75, sy * PI / 2 - .32, sy * PI / 2 + .32, 16), .13)
    c.sunk.append(1.55)


@book("charmy", "cotton", "silk", "cloud", "none", "hand", 6, 0xEEE6D0, 0xB4924A)
def _(c):
    p = c.one; u, v = c.hw - .95, c.hh - .95
    P = [(x, y) for sx, sy, a in ((1, 1, 0), (-1, 1, PI / 2), (-1, -1, PI), (1, -1, 3 * PI / 2)) for x, y in arc(sx * (u - 1), sy * (v - 1), 1, a, a + PI / 2, 10)]
    p.s(P + P[:1], .12); p.s([(x * .93, y * .945) for x, y in P + P[:1]], .08)
    for sx in (1, -1):                                     # garlands of leaves down both sides
        for sy in (1, -1):
            vine(p, bez((sx * (u - .5), sy * .3), (sx * (u - .1), sy * 2.2), (sx * (u - 1.2), sy * 3.2), (sx * (u - .8), sy * (v - .9)), 34), .13, 5, .36); vine(p, bez((sx * (u - .9), sy * (v - .8)), (sx * 2.8, sy * (v - .2)), (sx * 2.0, sy * (v - 1.3)), (sx * .5, sy * (v - .75)), 26), .12, 6, .3)
            p.s(curl(sx * (u - 1.45), sy * 1.4, .42, .06, 0 if sx < 0 else PI, 1.3 * sx * sy, 22), .11, .07)
    p.s(bez((-2.3, -2.55), (-.8, -2.95), (.8, -2.2), (2.3, -2.6), 20), .13); [p.leaf(x, -2.6 + .1 * math.sin(x * 2), 1.0 if i % 2 else -1.0, .55, .14, False) for i, x in enumerate(np.linspace(-1.9, 1.9, 9))]
    p.s(bez((0, 2.2), (.1, 3.0), (-.1, 3.6), (0, 4.4), 14), .12); [p.leaf(0, 2.6 + k * .42, PI / 2 + f * .75, .62, .16, False) for k in range(4) for f in (1, -1)]; p.leaf(0, 4.2, PI / 2, .7, .17, False)      # an ear of wheat


@book("grey", "transmutation", "tall", "silk", "none", "hand", 6, 0x8CB4C6, 0xC4A850)
def _(c):
    p, d = c.one, c.dark; u, v = c.hw - .55, c.hh - .55
    frame(d, u, v, .10)
    for q0 in corners4(c, u - .1, v - .1):
        q = Pen(d.sh, q0.x, q0.y, q0.a, 1, q0.f); acanthus(q, .72, .24)
    for sy in (1, -1):                                     # a small lily in the middle of the top and of the foot
        q = d.at(0, sy * (v - .1), 0 if sy > 0 else PI); q.t([(0, 0), (0, -.6), (0, -1.5)], .4); [q.s([(f * x, y) for x, y in bez((0, -.1), (.8, -.2), (.9, -.9), (.45, -1.0), 14)], .16, .08) for f in (1, -1)]; [q.leaf(f * .8, -.2, -.3 if f > 0 else PI + .3, .9, .18, False) for f in (1, -1)]
    oval = lambda k: [(x * .86, y * 1.22) for x, y in arc(0, 0, k, 0, TAU, 80)]
    p.s(oval(2.95), .16); p.s(oval(2.45), .16)             # the golden locket ring
    for i in range(8): a = PI / 8 + i * TAU / 8; [p.s([(pol(2.95, a + e)[0] * .86, pol(2.95, a + e)[1] * 1.22), (pol(2.45, a + e)[0] * .86, pol(2.45, a + e)[1] * 1.22)], .13) for e in (-.07, .07)]
    q = p.at(0, 3.75); q.t([(0, 0), (0, .5), (0, 1.35)], .44); [q.s([(f * x, y) for x, y in curl(.55, .25, .36, .06, PI, -1.1 , 18)], .14, .08) for f in (1, -1)]; [q.t([(f * .15, .1), (f * .5, .55), (f * .45, 1.0)], .28) for f in (1, -1)]


@book("gordon", "poison", "bound", "blotch", "none", "hand", 7, 0x5E3458, 0xE07038, 0xA41E2C)
def _(c):
    p, t = c.one, c.two
    t.d(0, 0, 4.35); t.d(0, 0, 3.45, 0); t.d(0, 0, 2.75); t.d(0, 0, 1.55, 0)
    for r, w in ((4.35, .13), (3.45, .13), (2.75, .13), (2.35, .08), (1.6, .14)): p.o(0, 0, r, w)
    for k in range(3): a = PI / 2 + k * TAU / 3 + PI; p.s([pol(3.4, a), pol(3.4, a + TAU / 3)], .10)
    for k in range(14): q = p.at(*pol(2.05, k * TAU / 14), k * TAU / 14); q.s(curl(0, 0, .2, .04, 0, 1.0, 12), .09, .06)
    for i in range(4):                                     # four small seals on the ring, a spark in each
        a = PI / 2 + i * PI / 2; x, y = pol(3.9, a); t.d(x, y, 1.0); p.d(x, y, 1.0, 0); p.o(x, y, .95, .15); p.star(x, y, .72, 4, .26, a); p.o(x, y, .22, .08, 0)
        b = a + PI / 4
        for e in (-.22, .22): p.at(*pol(4.45, b + e), b + e - PI / 2).p([(-.2, 0), (0, .6), (.2, 0)])
    frame(p, c.hw - .5, c.hh - .5, .10)
    for q in corners4(c, c.hw - 1.05, c.hh - 1.05): t.at(q.x, q.y).fill(-.55, -.55, .55, .55); q.box(-.55, -.55, .55, .55, .12); q.star(0, 0, .5, 4, .3, PI / 4); q.d(0, 0, .12, 0)


@book("henry", "recombination", "bound", "calf", "none", "hand", 6, 0xCCA866, 0x5A261A, 0x2E5E34)
def _(c):
    p, t = c.one, c.two                                    # his house: it is the Black Bulls' base
    def wall(x0, y0, x1, y1): p.box(x0, y0, x1, y1, .20)
    def roof(x0, x1, y, h, o=.35): t.p([(x0 - o, y), (x0 + .35, y + h), (x1 - .35, y + h), (x1 + o, y)]); [t.s([(x, y + .06), (x, y + h)], .06, v=0) for x in np.arange(x0 + .4, x1 - .2, .5)]; p.s([(x0 - o, y), (x1 + o, y)], .16)
    def win(x, y, w=.42, h=.55): p.fill(x - w, y - h, x + w, y + h); p.fill(x - w + .13, y - h + .13, x + w - .13, y + h - .13, 0); p.s([(x, y - h), (x, y + h)], .08); p.s([(x - w, y), (x + w, y)], .08)
    wall(-2.3, -4.7, 2.3, 2.55); roof(-2.3, 2.3, 2.55, 1.25)
    p.p([(-.95, 3.8), (0, 5.2), (.95, 3.8)]); p.p([(-.55, 3.95), (0, 4.75), (.55, 3.95)], 0); p.d(0, 4.2, .2)
    wall(-4.5, -4.7, -2.3, .75); roof(-4.5, -2.45, .75, .95); wall(2.3, -4.7, 4.5, 1.75); roof(2.45, 4.5, 1.75, .95)
    t.p([(2.0, -2.35), (2.2, -1.75), (4.6, -1.75), (4.85, -2.35)]); t.p([(-4.85, -2.35), (-4.6, -1.75), (-2.2, -1.75), (-2.0, -2.35)])
    for x, y in ((-3.4, -.55), (3.4, .45), (3.4, -.95)): win(x, y)
    for x in (-3.85, -2.95, 2.95, 3.85): win(x, -3.4, .32, .5)
    for x in (-1.55, 1.55): win(x, -3.1, .40, .62)
    p.p([(-.8, -4.7), (-.8, -2.9)] + arc(0, -2.9, .8, PI, 0, 12) + [(.8, -4.7)]); p.p([(-.55, -4.7), (-.55, -2.95)] + arc(0, -2.95, .55, PI, 0, 12) + [(.55, -4.7)], 0); p.s([(0, -4.7), (0, -2.4)], .1); p.d(.22, -3.6, .1)
    p.s([(-2.3, -1.95), (2.3, -1.95)], .14); [p.s([(x, 2.5), (x, 1.95)], .13) for x in (-1.9, 1.9)]; p.s([(-4.9, -4.8), (4.9, -4.8)], .26); [p.s([(x, -5.0), (x + .5, -5.5)], .10) for x in np.arange(-4.4, 4.2, .9)]
    p.fill(-1.9, 3.9, -1.35, 4.9); p.s([(-2.0, 4.95), (-1.25, 4.95)], .2); p.s(curl(-1.4, 5.6, .35, .08, -1.8, 1.0, 16), .13, .07)
    p.o(0, 0, 1.68, .16)


@book("nacht", "shadow", "tall", "night", "none", "brush", 6, 0x1C1B30, 0x6272B4)
def _(c):
    p = c.one; r = random.Random(3); u, v = c.hw, c.hh
    for sy in (1, -1):                                     # the dark runs in from the middle; the rim is left pale and ragged
        lo(c, [(-u + .6, 0)] + [(x, sy * (v - .8 - (1.5 * r.random() if i % 2 else .1))) for i, x in enumerate(np.linspace(-u + .7, u - .7, 13))] + [(u - .6, 0)])
    for sy in (1, -1):
        for sx in (1, -1):
            q = Pen(c.sh, 0, 0, 0, 1, sx); g = lambda pts: [(x, y * sy) for x, y in pts]
            q.s(g(bez((0, 5.2), (.2, 4.2), (1.5, 4.5), (1.2, 3.5), 18)), .13, .1); q.s(g(curl(.8, 3.55, .42, .07, 0, 1.2, 20)), .12, .07); q.s(g(bez((0, 3.6), (1.5, 2.9), (2.9, 2.9), (3.2, 1.3), 20)), .15, .1); q.s(g(curl(2.65, 1.35, .55, .08, 0, 1.3, 24)), .13, .07)
            q.s(g(bez((1.95, 1.2), (2.3, .9), (2.3, .3), (2.9, 0), 12)), .13); q.t(g([(0, 2.1), (0, 2.8), (0, 3.6)]), .4); q.leaf(1.5, 3.2 * sy, 1.0 * sy, .9, .18, False); q.leaf(2.7, 2.5 * sy, .6 * sy, .9, .18, False)
            q.s(g([(4.1, 0), (4.1, 3.4), (2.3, 5.3)]), .08); q.s(g([(3.85, 0), (3.85, 3.2), (2.1, 5.1)]), .08)
    p.o(0, 0, 1.68, .12)


# ------------------------------------------------------------------ captains and squads
@book("william", "world_tree", "bound", "silk", "none", "hand", 7, 0xD8BE62, 0xFBF4CE)
def _(c):
    p = c.one; u, v = c.hw - .55, c.hh - .55
    P = [(0, 4.3), (1.75, 3.0), (1.95, 2.4), (1.95, -2.4), (1.75, -3.0), (0, -4.3), (-1.75, -3.0), (-1.95, -2.4), (-1.95, 2.4), (-1.75, 3.0), (0, 4.3)]
    p.s(P, .18); p.s([(x * .84, y * .88) for x, y in P], .10); frame(p, u, v, .13)
    for q in corners4(c, u - .1, v - .1):                  # broad soft leaves of the great tree, a star in the corner
        q.star(-.75, -.75, .78, 8, .55, .2)
        q.s(bez((-.3, -1.7), (-1.6, -1.8), (-2.2, -.9), (-1.9, -.35), 20), .3, .1); q.s(curl(-1.25, -2.35, .62, .1, 1.4, 1.2, 26), .22, .1); q.s(bez((-.3, -3.0), (-1.2, -3.2), (-1.8, -3.9), (-1.0, -4.6), 18), .26, .1); q.s(curl(-1.1, -4.1, .42, .07, -1.5, 1.1, 20), .17, .08)
        q.leaf(-2.2, -.5, PI - .1, 1.5, .36); q.leaf(-1.0, -4.8, -1.9, 1.2, .3)


@book("langris", "spatial", "silk", "metal", "none", "hand", 6, 0x5CB8BC, 0xD6C67C, 0x1F6E96)
def _(c):
    p, t, s = c.one, c.two, S(c); u, v = c.hw - .5, c.hh - .5; q, w = Pen(c.sh, 0, 0, 0, 1, -s), Pen(t.sh, 0, 0, 0, 1, -s)
    x0, x1, y0, y1 = 2.65, u - .15, v - 2.05, v - .15
    w.fill(-u + .15, y0, x1, y1); w.fill(x0, -v + .15, x1, y1)                                                       # two bands of blue cross in the outer corner
    q.box(-u + .15, y0, x1, y1, .13); q.box(x0, -v + .15, x1, y1, .13); q.box(-u + .15, -v + .15, x1, -v + .85, .11)
    for k in range(5): x = -u + .85 + k * 1.5; f = 1 if k % 2 else -1; q.s([(x + a, (y0 + y1) / 2 + f * b) for a, b in bez((-.75, -.3), (-.2, -.9), (.2, .9), (.75, .3), 18)], .15); q.s(curl(x - .15, (y0 + y1) / 2 + f * .35, .32, .06, 0, 1.2, 18), .12, .07); q.d(x + .35, (y0 + y1) / 2 - f * .45, .14)
    for k in range(6): y = y0 - .75 - k * 1.5; f = 1 if k % 2 else -1; q.s([((x0 + x1) / 2 + f * b, y + a) for a, b in bez((-.75, -.3), (-.2, -.9), (.2, .9), (.75, .3), 18)], .15); q.s(curl((x0 + x1) / 2 + f * .35, y, .32, .06, 1.5, 1.2, 18), .12, .07); q.leaf((x0 + x1) / 2 - f * .5, y + .3, 1.5, .6, .15, False)
    x, y = (x0 + x1) / 2, (y0 + y1) / 2; w.d(x, y, 1.15, 0); q.d(x, y, 1.15, 0); q.o(x, y, 1.05, .16); [q.d(x + pol(.55, i * TAU / 6)[0], y + pol(.55, i * TAU / 6)[1], .24) for i in range(6)]; q.d(x, y, .2, 0)
    for i in range(16): q.d(-u + .5 + i * .5, y0 - .32, .1)
    for i in range(18): q.d(x0 - .32, y0 - .8 - i * .47, .1)
    [q.s(arc(-u + .7 + i * .9, -v + .5, .28, 0, PI, 10), .1) for i in range(9)]
    p.o(0, 0, 1.6, .001) if False else None


@book("klaus", "steel", "plate", "metal", "none", "rune", 6, 0x5C7A86, 0xD6E2EA)
def _(c):
    p = c.one; u, v = c.hw - .5, c.hh - .5
    frame(p, u, v, .11); frame(p, u - .7, v - .7, .11)
    for x, y, a in edge(u - .35, v - .35, .78): p.at(x, y, a).leaf(-.28, 0, 0, .56, .16, False)
    def arch(x, w, y0, y1, k=.16): p.s([(x - w, y0), (x - w, y1)] + bez((x - w, y1), (x - w, y1 + w * 1.1), (x - w * .4, y1 + w * 1.5), (x, y1 + w * 2.0), 14) + bez((x, y1 + w * 2.0), (x + w * .4, y1 + w * 1.5), (x + w, y1 + w * 1.1), (x + w, y1), 14) + [(x + w, y0)], k)
    V = v - .85
    arch(0, 2.15, -V, 1.05, .26); arch(0, 1.85, -V, 1.05, .10)                                                      # a cathedral window
    for sx in (1, -1):
        arch(sx * 3.12, .72, -V, 1.7, .18); p.o(sx * 3.12, 1.75, .38, .13); p.s([(sx * 3.12, 1.3), (sx * 3.12, -V)], .11); [p.at(sx * 3.12, y).p([(0, .5), (.24, 0), (0, -.5), (-.24, 0)]) for y in (.4, -1.4, -3.2)]
        p.t([(sx * 2.15, 3.1), (sx * 2.15, 4.0), (sx * 2.15, 5.0)], .5); p.o(sx * 1.35, 4.45, .45, .13); p.leaf(sx * 3.3, 4.1, PI / 2, 1.1, .28)
        p.s([(sx * x, y) for x, y in bez((0, -1.8), (1.5, -2.3), (1.4, -3.6), (0, -3.7), 20)], .18); p.s([(sx * x, y) for x, y in bez((0, -2.6), (-1.4, -3.1), (-1.5, -4.6), (0, -V + .05), 20)], .18); p.s([(sx * x, y) for x, y in curl(1.1, -4.5, .5, .08, 0, 1.3, 22)], .13, .08)
    p.t([(0, 3.6), (0, 4.3), (0, V)], .42); p.o(0, 0, 1.7, .13); p.s(arc(0, .1, 2.0, .5, PI - .5, 20), .001)


@book("kaiser", "vortex", "bound", "calf", "none", "hand", 6, 0x2A389E, 0xA6CCC6)
def _(c):
    p = c.one; u, v = c.hw - .5, c.hh - .5
    frame(p, u, v, .14); frame(p, u - 1.0, v - 1.0, .14)
    for i, (x, y, a) in enumerate(edge(u - .5, v - .5, .82)): q = p.at(x, y, a); q.s(bez((-.41, .22), (-.1, .22), (.1, -.22), (.41, -.22), 10), .12); q.s(bez((-.41, -.22), (-.1, -.22), (.1, .22), (.41, .22), 10), .12)      # the plait
    for q in corners4(c, u - 1.15, v - 1.15): acanthus(q, .62, .2); q.d(-.45, -.45, .16)
    lo(c, [pol(2.75 if i % 2 == 0 else 2.2, PI / 2 + i * PI / 14) for i in range(29)]); p.s([pol(2.85 if i % 2 == 0 else 2.3, PI / 2 + i * PI / 14) for i in range(29)], .09); c.sunk.append(2.1)


@book("letoile", "compass", "bound", "calf", "none", "hand", 8, 0x58A25E, 0xE8D88A, 0x1E5634)
def _(c):
    p, t = c.one, c.two; R = 4.35
    t.d(0, 0, R); t.d(0, 0, R - 1.05, 0)
    for r, w in ((R, .15), (R - 1.05, .13), (2.2, .10)): p.o(0, 0, r, w)
    for i in range(16): a = i * TAU / 16; p.s([pol(2.2, a), pol(R - 1.05, a)], .08)
    for i in range(4): a = PI / 4 + i * PI / 2; p.p([pol(1.3, a - .42), pol(3.05, a), pol(1.3, a + .42)]); p.p([pol(1.45, a - .04), pol(2.6, a - .02), pol(1.35, a - .30)], 0)
    for i in range(4): a = i * PI / 2; p.p([pol(1.45, a - .5), pol(R - .1, a), pol(1.45, a + .5)]); p.p([pol(1.6, a - .03), pol(3.75, a - .012), pol(1.5, a - .33)], 0)
    for i in range(4): a = PI / 4 + i * PI / 2; p.at(*pol(R - .52, a), a - PI / 2).p([(-.32, -.2), (0, .34), (.32, -.2), (0, -.05)])
    bare(c, 1.62); p.o(0, 0, 1.68, .14); c.sunk.append(1.6)
    for q in corners4(c, c.hw - .5, c.hh - .5): acanthus(q, .56, .2)
    for sy in (1, -1): p.s([(x, sy * (c.hh - .62)) for x in (-2.1, 2.1)], .10); q = p.at(0, sy * (R + .55), 0 if sy > 0 else PI); q.t([(0, -.3), (0, .3), (0, 1.0)], .4); [q.s([(f * x, y) for x, y in curl(.62, .15, .38, .06, PI, -1.1, 18)], .13, .07) for f in (1, -1)]


@book("charlotte", "briar", "tall", "moss", "none", "hand", 6, 0x1D4C72, 0xD0B444, 0x5C9AB8)
def _(c):
    p, t, d = c.one, c.two, c.dark; u, v = c.hw - .5, c.hh - .5
    k = 0
    for j in range(-4, 5):                                 # a field of small blue roses with fine briars
        for i in range(-3, 4):
            x, y = i * 1.42 + (.71 if j % 2 else 0), j * 1.32
            if abs(x) > u - .6 or abs(y) > v - .6: continue
            k += 1; q = t.at(x, y, k * 1.3, .52); rose(q, .85); [q.leaf(*pol(.8, a), a, .9, .26, False) for a in (.4, 2.5, 4.6)]
            if i < 3: t.s(bez((x + .45, y), (x + .7, y + .3), (x + .8, y - .3), (x + 1.0, y), 8), .07)
    frame(p, u, v, .13); frame(p, u - .38, v - .38, .09)
    for q in corners4(c, u, v): q.d(-.2, -.2, .3); q.d(-.2, -.2, .13, 0)
    for r in (2.25, 1.75): p.o(0, 0, r, .15)               # the golden wheel round the emblem
    t.d(0, 0, 2.35, 0)
    for i in range(8): a = i * TAU / 8; p.at(*pol(2.0, a), a - PI / 2).p([(-.3, -.18), (0, .22), (.3, -.18)])


@book("jack", "slash", "tall", "calf", "none", "jag", 5, 0x3C8E48, 0xD8D257, 0xB9DDA6)
def _(c):
    p, t, d = c.one, c.two, c.dark; u, v = c.hw - .45, c.hh - .45
    frame(p, u, v, .22); frame(p, u - .55, v - .55, .12)
    U, V = u - 1.0, v - 1.0
    e = lambda n, L: [L * (2 * i / n - 1) for i in range(n + 1)]
    ed = lambda x, k: .22 * math.sin(x * 2.6 + k)
    t.p([(x, V - .25 + ed(x, 0)) for x in e(24, U - .2)] + [(U - .25 + ed(y, 1), y) for y in e(30, V - .3)][::-1] + [(x, -V + .25 + ed(x, 2)) for x in e(24, U - .2)][::-1] + [(-U + .25 + ed(y, 3), y) for y in e(30, V - .3)])
    for sx in (1, -1):                                     # ferns press through the pale silk
        for x0, y0, x1, y1 in ((.8, -4.6, 2.4, 1.6), (2.7, -4.4, 3.1, .4), (1.3, 1.9, 2.3, 4.6)):
            pts = bez((sx * x0, y0), (sx * (x0 + 1.0), y0 + (y1 - y0) * .3), (sx * (x1 - .8), y0 + (y1 - y0) * .7), (sx * x1, y1), 26); d.s(pts, .10)
            for i in range(3, 25, 3): a = math.atan2(pts[i + 1][1] - pts[i - 1][1], pts[i + 1][0] - pts[i - 1][0]); L = .75 * (1 - i / 34); [d.leaf(*pts[i], a + f * .85, L, .13, False) for f in (1, -1)]
    d.d(0, 0, 1.6, 0)
    for q in corners4(c, u - .55, v - .55):                # a mantis' net in every corner
        t.at(q.x, q.y, q.a, 1, q.f).p([(0, 0)] + arc(0, 0, 1.75, PI, 1.5 * PI, 16), 0); q.p([(0, 0)] + arc(0, 0, 1.6, PI, 1.5 * PI, 16)); q.p([(-.14, -.14)] + [(x - .1, y - .1) for x, y in arc(0, 0, 1.36, PI + .1, 1.5 * PI - .1, 16)], 0)
        for k in (.5, .95): q.s(arc(0, 0, k, PI, 1.5 * PI, 10), .1)
        for a in (.4, .8, 1.2): q.s([(0, 0), pol(1.5, PI + a)], .1)


@book("rill", "painting", "tall", "silk", "none", "hand", 5, 0xF0ECE0, 0xE08A52, 0x4FB4CC)
def _(c):
    p, t, d = c.one, c.two, c.dark; u, v = c.hw - .45, c.hh - .45
    m = 1.45
    for f in (0, m):
        for x, y, a in edge(u - f, v - f, .33): p.d(x, y, .085)
    for i, (x, y, a) in enumerate(edge(u - m / 2, v - m / 2, 1.32)):                                               # a border of small bright flowers and suns, never the same twice
        k = i % 4
        if k == 0: [p.at(x, y, j * PI / 2 + .78).leaf(.06, 0, 0, .52, .17, False) for j in range(4)]; t.d(x, y, .13)
        elif k == 1: [t.d(*(np.array((x, y)) + pol(.27, j * TAU / 7)), .16) for j in range(7)]; p.d(x, y, .13)
        elif k == 2: d.o(x, y, .36, .13); [d.s([(x, y), (x + pol(.36, j * PI / 3)[0], y + pol(.36, j * PI / 3)[1])], .07) for j in range(6)]
        else: t.at(x, y, a).p(ngon(4, .42)); p.at(x, y, a).p(ngon(4, .2))
    U, V = u - m - .3, v - m - .3; frame(t, U, V, .10)
    for sx in (1, -1):
        for sy in (1, -1): t.leaf(sx * (U - .15), sy * (V - .15), math.atan2(-sy, -sx), 1.0, .22, False); p.d(sx * (U - .1), sy * (V - .1), .2)


@book("dorothy", "dream", "silk", "silk", "none", "hand", 7, 0xE486B4, 0xA8306E, 0xFBF0C0)
def _(c):
    p, t = c.one, c.two; u, v = c.hw - .5, c.hh - .5
    for sx in (1, -1): t.s([(sx * u, v), (sx * u, -v)], .16); t.s([(sx * (u - .38), v), (sx * (u - .38), -v)], .08)
    r = random.Random(8)
    for sx in (1, -1):                                     # dream branches, the same on both sides
        for pts in (bez((0, -5.9), (2.6, -4.4), (.6, -2.6), (2.3, -1.2), 34), bez((2.3, -1.2), (3.6, .2), (1.6, 2.0), (2.6, 3.6), 30), bez((2.6, 3.6), (2.8, 4.8), (1.2, 5.6), (.2, 5.5), 24), bez((1.5, -3.6), (2.6, -4.2), (3.4, -4.4), (3.9, -5.6), 18), bez((2.3, 1.2), (3.2, 1.6), (3.8, 2.4), (3.9, 3.4), 18), bez((2.6, 3.4), (3.3, 4.2), (3.6, 4.8), (3.8, 5.6), 16), bez((1.9, -1.8), (2.9, -2.1), (3.7, -1.6), (4.0, -.7), 18)):
            vine(p, [(sx * x, y) for x, y in pts], .11, 3, .27)
        for x, y in ((1.3, 4.2), (3.5, .7), (1.4, -5.2), (3.0, -3.2), (.6, 3.0), (3.7, -2.5), (.7, -3.1), (3.4, 2.7)): t.p([(sx * x + a, y + b * .62) for a, b in arc(0, 0, .30, 0, TAU, 18)])
    bare(c, 1.7)


@book("lemiel", "light", "bound", "calf", "none", "hand", 8, 0xB8982A, 0xF4E9AE, 0x7A5C12)
def _(c):
    p, t = c.one, c.two; u, v = c.hw - .5, c.hh - .5
    frame(p, u, v, .12); K = cartouche(12, 4.55, .55, 0, .98, 1.2, 200); p.p(K); p.p([(x * .965, y * .965) for x, y in K], 0); p.s([(x * .90, y * .90) for x, y in K], .10)
    for sx in (1, -1):                                     # great arabesques lie dark in the pale shield
        for sy in (1, -1):
            q, w = Pen(c.sh, 0, 0, 0 if sy > 0 else PI, 1, sx if sy > 0 else -sx), Pen(t.sh, 0, 0, 0 if sy > 0 else PI, 1, sx if sy > 0 else -sx)
            w.s(bez((.4, 2.1), (1.6, 1.8), (3.6, 2.2), (2.9, .5), 24), .5, .2); w.s(curl(2.2, 1.0, .8, .12, 0, 1.2, 28), .34, .14); w.s(curl(1.35, 2.95, .66, .1, -.6, 1.25, 26), .32, .13); w.t([(2.6, 2.0), (3.0, 2.8), (2.6, 3.6)], .5)
            q.s(curl(2.2, 3.35, .5, .08, 2.4, 1.2, 22), .16, .08); q.s(curl(3.3, 1.75, .4, .06, 2, 1.2, 20), .14, .08); q.leaf(.6, 3.6, .9, 1.0, .25); q.leaf(3.4, .7, 1.4, .8, .2)
    t.t([(0, 2.2), (0, 3.2), (0, 4.4)], .7); t.t([(0, -2.2), (0, -3.2), (0, -4.4)], .7)
    for q in corners4(c, u - .15, v - .15): acanthus(q, .46, .22)
    bare(c, 1.6)


@book("karna", "light", "tall", "night", "none", "hand", 6, 0x22307E, 0xD6B244, 0xA82226)
def _(c):
    p, t = c.one, c.two; u, v = c.hw - .5, c.hh - .5
    for a, kx, ky in ((.55, 4.2, 1.75), (-.55, 4.2, 1.75), (PI / 2, 4.9, 2.1), (0, 4.1, 2.5)): q = p.at(0, 0, a); q.s([(x * kx, y * ky) for x, y in arc(0, 0, 1, 0, TAU, 80)], .12)      # the paths of the moon
    for x, y, z in ((3.4, 2.4, .4), (-3.5, -2.3, .4), (-3.3, 2.5, .28), (3.4, -2.6, .28), (0, 5.0, .4), (0, -5.0, .4)): p.star(x, y, z * 1.5, 4, .3)
    frame(p, u, v, .11)
    for x in (-2.75, 2.75):                                # two red belts keep it shut
        p.fill(x - .72, -c.hh, x + .72, c.hh, 0); t.fill(x - .55, -c.hh, x + .55, c.hh); [t.d(x, y, .13, 0) for y in np.arange(-5.8, -.5, .95)]
        p.box(x - .78, 1.6, x + .78, 3.0, .24); p.s([(x, 1.6), (x, 3.0)], .16)
    bare(c, 1.6)


# ------------------------------------------------------------------ the Spade Kingdom
@book("zenon", "bone", "bound", "stone", "none", "jag", 6, 0x2C2E33, 0xC9CDD6)
def _(c):
    p, r = c.one, random.Random(4); u, v = c.hw - .45, c.hh - .45
    frame(p, u, v, .09)
    for i in range(44):                                    # bones driven outwards through the ring, to the very edge
        a = (i + .5) * TAU / 44 + r.uniform(-.03, .03); m = min((u - .15) / max(.01, abs(math.cos(a))), (v - .15) / max(.01, abs(math.sin(a)))); L = m if i % 3 == 0 else min(m, r.uniform(3.6, 5.0)); q = p.at(0, 0, a)
        q.s([(2.0, 0), (L, 0)], .20, .05); 
        if i % 3 == 0: q.d(L - .25, .08, .13); q.d(L - .25, -.08, .13)
    p.d(0, 0, 3.35, 0); p.o(0, 0, 3.35, .24)
    for i in range(24): a = i * TAU / 24; p.p([pol(1.9, a - .05), pol(3.2, a), pol(1.9, a + .05)])
    q = p.at(0, 0, .42); q.fill(-3.9, -1.15, 3.9, 1.15, 0); q.box(-3.75, -1.0, 3.75, 1.0, .18); [q.p([(f * 3.75, 1.0), (f * 4.35, .5), (f * 4.0, 0), (f * 4.35, -.5), (f * 3.75, -1.0)]) for f in (1, -1)]
    for f in (1, -1): q.s([(f * 1.9, .55), (f * 3.4, .55)], .10); q.s([(f * 1.9, -.55), (f * 3.4, -.55)], .10); q.s([(f * x, y) for x, y in curl(2.6, 0, .34, .06, 0, 1.2, 18)], .12, .07)
    p.d(0, 0, 1.65, 0); p.o(0, 0, 1.68, .14)


@book("vanica", "blood", "silk", "blotch", "none", "jag", 5, 0x3A0C16, 0xB4203A)
def _(c):
    p, r = c.one, random.Random(9)
    p.d(0, 0, 2.55); p.d(0, 0, 2.2, 0)
    for i in range(22):                                    # a crown of blood that splashes outwards and runs down
        a = i * TAU / 22 + r.uniform(-.06, .06); L = r.uniform(.5, 1.5) if i % 2 else r.uniform(1.4, 2.7); q = p.at(*pol(2.35, a), a - PI / 2); q.t([(0, -.25), (r.uniform(-.1, .1), L * .5), (r.uniform(-.2, .2), L)], .5)
        if i % 3 == 0: q.d(r.uniform(-.2, .2), L + .45, r.uniform(.12, .2))
    for x, L in ((-1.4, 2.5), (-.55, 3.3), (.3, 2.2), (1.15, 2.9)): p.s([(x, -2.0), (x, -2.2 - L)], .20, .12); p.drop(x, -2.4 - L, .22)
    for k in range(3): p.s(arc(0, 0, 1.85 - k * .001, .3 + k * TAU / 3, 1.8 + k * TAU / 3, 20), .11)
    for q in corners4(c, c.hw - .6, c.hh - .6): both(lambda m: q.s(m(bez((0, 0), (-1.0, .1), (-1.6, -.5), (-2.4, -.2), 16)), .14, .06)); q.d(-.6, -.6, .16)


@book("dante", "gravity", "bound", "calf", "none", "hand", 3, 0x59446A, 0xA594B8)
def _(c):
    p, s = c.one, S(c)
    for x in (.5, .75, 1.15): p.s([(s * (c.hw - x), c.hh - .5), (s * (c.hw - x), -c.hh + .5)], .10)
    frame(p, c.hw - .45, c.hh - .45, .09); q = p.at(0, 0)
    for r, w in ((4.15, .16), (3.8, .08), (2.85, .16), (2.6, .07), (1.75, .16)): q.o(0, 0, r, w)
    for i in range(18): a = i * TAU / 18; q.d(*pol(3.32, a), .30); q.d(*pol(3.32, a), .12, 0); q.d(*pol(3.98, a + PI / 18), .09)      # beads in their grooves
    for i in range(26): a = i * TAU / 26; q.s([pol(1.9, a), pol(2.45, a)], .14); q.d(*pol(2.2, a + PI / 26), .09)
    c.sunk.append(1.68)
    for k in corners4(c, c.hw - 1.0, c.hh - 1.0): k.o(-.1, -.1, .42, .12); k.d(-.1, -.1, .15)


@book("lucius", "soul", "tall", "night", "none", "hand", 8, 0x17171C, 0xE4E4EA)
def _(c):
    p, r = c.one, random.Random(1); u, v = c.hw - .4, c.hh - .4
    frame(p, u, v, .12)
    p.d(0, 0, 3.0); p.d(0, 0, 2.6, 0); [p.d(*pol(2.8, k * TAU / 30), .10, 0) for k in range(30)]; p.d(0, 0, 1.75)
    for i in range(22): a = i * TAU / 22; p.at(*pol(1.85, a), a - PI / 2).t([(0, 0), (.30, .35), (.16, .78)], .26)       # white flames turn round the emblem
    done = []
    def coin(x, y, R):
        p.d(x, y, R); n = 10 if R > .45 else 6
        if R > .24: p.d(x, y, R * .16, 0); [p.s([(x + pol(R * .34, k * TAU / n)[0], y + pol(R * .34, k * TAU / n)[1]), (x + pol(R * .74, k * TAU / n + .3)[0], y + pol(R * .74, k * TAU / n + .3)[1])], .09, v=0) for k in range(n)]
    for R, n in ((.92, 300), (.66, 500), (.46, 900), (.30, 1500), (.18, 2500)):                                     # the wall of coins behind it, the same on both sides
        for _ in range(n):
            x, y = r.uniform(0, u - .25 - R), r.uniform(-v + .25 + R, v - .25 - R)
            if x < R + .06: x = 0
            if math.hypot(x, y) < 3.12 + R or any(math.hypot(x - a, y - b) < R + q + .10 for a, b, q in done): continue
            done.append((x, y, R)); coin(x, y, R)
            if x > 0: coin(-x, y, R)


# ------------------------------------------------------------------ the Heart Kingdom
def flame_scroll(q):
    q.s(bez((0, -1.3), (1.5, -.9), (1.3, .7), (.2, 1.3), 22), .20, .1); q.s(curl(.35, .1, .72, .1, -1.0, 1.35, 28), .18, .08); q.t([(.9, .5), (1.2, 1.0), (1.0, 1.6)], .3); q.t([(.2, 1.3), (-.1, 1.7), (-.6, 1.8)], .28); q.s(bez((0, -1.3), (-1.0, -1.0), (-1.2, -.1), (-.7, .4), 16), .16, .08); q.s(curl(-.85, -.05, .36, .06, 1.2, 1.2, 18), .12, .07); q.t([(-.6, .5), (-.9, 1.0), (-.6, 1.4)], .26)


@book("floga", "flame", "silk", "silk", "none", "hand", 7, 0xBE2C1A, 0xF2B24C)
def _(c):
    p = c.one; u, v = c.hw - .6, c.hh - .6; k = 1.1
    P = [(-u + k, v), (u - k, v), (u - k, v - .55), (u - .55, v - .55), (u - .55, v - k), (u, v - k), (u, -v + k), (u - .55, -v + k), (u - .55, -v + .55), (u - k, -v + .55), (u - k, -v), (-u + k, -v), (-u + k, -v + .55), (-u + .55, -v + .55), (-u + .55, -v + k), (-u, -v + k), (-u, v - k), (-u + .55, v - k), (-u + .55, v - .55), (-u + k, v - .55), (-u + k, v)]
    p.s(P, .20)
    for sx in (1, -1):                                     # four medallions of flame
        for sy in (1, -1): q = Pen(c.sh, sx * 2.35, sy * 3.05, 0, 1.22, -sx); flame_scroll(q); p.s([(sx * 2.35 + x * 1.95, sy * 3.05 + y * 2.5) for x, y in arc(0, 0, 1, 0, TAU, 50)], .10)
    p.d(0, 0, 1.95, 0); p.o(0, 0, 1.8, .16); [p.at(*pol(1.95, a), a - PI / 2).t([(0, 0), (.08, .3), (-.05, .75)], .34) for a in np.linspace(0, TAU, 13)[:-1]]


@book("gadjah", "lightning", "cord", "calf", "none", "rune", 5, 0xC4965C, 0xF2DEAC, 0x561A2C)
def _(c):
    p, t = c.one, c.two; u, v = c.hw - .45, c.hh - .45                                                                # wooden lattice of the desert: dark cells between golden bars
    from PIL import Image, ImageDraw
    seeds = [(0, 0)] + [pol(2.35, PI / 6 + k * PI / 3) for k in range(6)]
    for cx, cy in ((-2.55, 4.15), (2.55, -4.15), (2.55, 4.15), (-2.55, -4.15)):
        t.d(cx, cy, 2.0); t.d(cx, cy, .001)
        for k in range(12): a = k * TAU / 12; t.s([(cx + pol(.8, a)[0], cy + pol(.8, a)[1]), (cx + pol(2.1, a)[0], cy + pol(2.1, a)[1])], .30, v=0)
        t.d(cx, cy, 1.12, 0); p.p([(cx + pol(.95 if i % 2 else .78, i * TAU / 32)[0], cy + pol(.95 if i % 2 else .78, i * TAU / 32)[1]) for i in range(32)]); p.o(cx, cy, 2.12, .13)
    for k in range(6):                                     # the hexagon round the emblem and its arms
        a = PI / 6 + k * PI / 3; q = t.at(*pol(2.55, a), a - PI / 2)
        if k in (0, 2, 3, 5): q.p([(-.95, -.4), (.95, -.4), (.62, .32), (-.62, .32)])
        else: q.p([(-.95, -.4), (.95, -.4), (.95, .9), (0, 1.55), (-.95, .9)])
    H = ngon(6, 2.12, 0); p.s(H + H[:1], .16); c.sunk.append(1.65)
    for sx in (1, -1):
        t.p([(sx * 2.9, .85), (sx * 4.0, 1.55), (sx * (u - .25), 1.35), (sx * (u - .25), -1.35), (sx * 4.0, -1.55), (sx * 2.9, -.85)]); p.s([(sx * 2.95, 0), (sx * (u - .25), 0)], .2); t.s([(sx * 2.9, 0), (sx * u, 0)], .42, v=0)
        for sy in (1, -1): t.fill(min(sx * .15, sx * .15), 0, 0, 0)
    for sy in (1, -1): t.p([(-.32, sy * 5.0), (.32, sy * 5.0), (.32, sy * (v - .25)), (-.32, sy * (v - .25))])
    frame(p, u, v, .14)


@book("lolopechka", "water", "silk", "silk", "none", "rune", 7, 0x2E80C8, 0xCFE8F2, 0x7E94BA)
def _(c):
    p, t = c.one, c.two; u, v = c.hw - .45, c.hh - .45
    frame(p, u, v, .10); W = 1.55
    for i, (x, y, a) in enumerate(edge(u - W / 2, v - W / 2, 1.3)): f = 1 if i % 2 else -1; q = p.at(x, y, a); q.s([(px, f * py) for px, py in bez((-.65, -.35), (-.2, -.7), (.1, .6), (.65, .35), 14)], .15); q.s([(px, f * py) for px, py in curl(-.12, .25, .36, .06, -.6, 1.25, 20)], .13, .07); q.d(.35, -.38 * f, .15)      # a broad border of small waves
    U, V = u - W - .1, v - W - .1; w = lambda x, k: .13 * math.sin(x * 4.2 + k)
    P = [(x, V + w(x, 0)) for x in np.linspace(-U, U, 40)] + [(U + w(y, 1), y) for y in np.linspace(V, -V, 50)] + [(x, -V + w(x, 2)) for x in np.linspace(U, -U, 40)] + [(-U + w(y, 3), y) for y in np.linspace(-V, V, 50)]
    t.p(P); p.s(P + P[:1], .13)
    for sx in (1, -1):                                     # small scrolls hold the heart
        for sy in (1, -1): p.s([(sx * x, sy * y) for x, y in bez((.2, 2.3), (1.0, 2.4), (2.1, 1.9), (2.2, .7), 18)], .15, .08); p.s([(sx * x, sy * y) for x, y in curl(1.15, 2.6, .4, .07, -1.4, 1.2, 20)], .13, .07)
        p.leaf(sx * 2.25, 0, 0 if sx > 0 else PI, .7, .18, False)
    p.t([(0, 2.2), (0, 2.9), (0, 3.7)], .36); p.t([(0, -2.2), (0, -2.9), (0, -3.7)], .36)


# ------------------------------------------------------------------ the others
@book("mars", "mineral", "crystal", "calf", "none", "rune", 5, 0xB8512C, 0xD9C24C, 0xE9E9F0)
def _(c):
    p, t, d, s = c.one, c.two, c.dark, S(c); u, v = c.hw, c.hh; r = random.Random(6)
    tear = [(.75 + .42 * math.sin(y * 1.7) + r.uniform(-.24, .24), y) for y in np.linspace(v, -v, 34)]                # two books in one: Fana's white one is sewn to his
    q, w, k = Pen(c.sh, 0, 0, 0, 1, -s), Pen(t.sh, 0, 0, 0, 1, -s), Pen(d.sh, 0, 0, 0, 1, -s)
    w.p(tear + [(u, -v), (u, v)])
    k.s(tear, .11)
    for x, y in tear[2:-2:2]: k.s([(x - .55, y + .13), (x + .5, y - .1)], .11)
    x0 = -u + .45
    for a, b in (((x0, v - .45), (x0, -v + .45)), ((x0, v - .45), (.7, v - .45)), ((x0, -v + .45), (.5, -v + .45))): q.s([a, b], .13); q.s([(a[0] + (.75 if a[0] == b[0] else 0), a[1] - (.75 if a[1] == b[1] and a[1] > 0 else -.75 if a[1] == b[1] else 0)), (b[0] + (.75 if a[0] == b[0] else 0), b[1] - (.75 if a[1] == b[1] and a[1] > 0 else -.75 if a[1] == b[1] else 0))], .13)
    [q.s([(x0, y), (x0 + .75, y + .32)], .14) for y in np.arange(-v + 1.2, v - 1.2, .62)]; [q.s([(x, sy * (v - .45)), (x + .3, sy * (v - 1.2))], .14) for x in np.arange(x0 + .95, .2, .62) for sy in (1, -1)]
    for x, y, z in ((3.3, 4.4, .42), (4.2, 3.6, .28), (2.6, 3.4, .22), (3.9, -3.6, .46), (2.8, -4.3, .3), (3.2, -2.6, .2), (3.6, 1.2, .24), (4.3, -.8, .3)): k.o(x, y, z, .11); k.d(x - z * .3, y + z * .3, z * .18)
    for sy in (1, -1):
        for a in (.2, .7, 1.2): g = k.at(u - .5, sy * (v - .5)); g.t([(0, 0), (-.8 * math.cos(a), -sy * .8 * math.sin(a)), (-1.7 * math.cos(a + .1), -sy * 1.7 * math.sin(a + .1))], .24)
    p.d(0, 0, 1.62, 0)


@book("secre", "sealing", "plate", "calf", "none", "rune", 5, 0x1B36AE, 0xC6D6F2, 0x8E2C6E)
def _(c):
    p, t, r = c.one, c.two, random.Random(12); u, v = c.hw - .8, c.hh - .8
    frame(p, u, v, .15)
    for q in corners4(c, u, v):                            # knots of silver wire hold the corners
        q.d(-.2, -.2, 1.0, 0)
        for k in range(4): a = k * PI / 2 + PI / 4; q.o(-.2 + .44 * math.cos(a), -.2 + .44 * math.sin(a), .42, .11)
        q.o(-.2, -.2, .92, .10); q.star(-.2, -.2, .34, 4, .4); [q.leaf(x, y, a, .8, .17, False) for x, y, a in ((-1.1, -.2, PI), (-.2, -1.1, -PI / 2))]
    P = [pol(1.98 + r.uniform(-.13, .17), a) for a in np.linspace(0, TAU, 26)[:-1]]; t.p(P)                              # the seal of wax
    t.s(arc(0, 0, 1.62, 0, TAU, 50), .13, v=0); t.d(1.75, -1.15, .34)


@book("rades", "soul_corpse", "bound", "hide", "none", "jag", 6, 0x2C1C1E, 0x8E6E34)
def _(c):
    p = c.one; u, v = c.hw - .5, c.hh - .5; frame(p, u, v, .13)
    def moon(x, y, r, a, s=1): O = arc(x, y, r, a - 1.95, a + 1.95, 34); I = arc(x - .34 * r * math.cos(a), y - .34 * r * math.sin(a), r * .80, a - 2.15, a + 2.15, 34); p.p(O + I[::-1]); p.s(O, .10); I2 = arc(x - .12 * r * math.cos(a), y - .12 * r * math.sin(a), r * .90, a - 1.6, a + 1.6, 30); p.s(I2, .09, v=0)
    lo(c, [(-u + .1, v - .1), (u - .1, v - .1), (u - .1, -v + .1), (-u + .1, -v + .1)])
    for sx in (1, -1):                                     # crescents locked into each other, all round the middle
        for sy in (1, -1):
            for x, y, r, a in ((1.45, 3.55, 1.25, 2.5), (3.45, 4.75, 1.05, -.6), (3.3, 2.15, 1.3, -2.4), (1.25, 5.35, .65, .4), (4.05, .55, .5, 1.6)): moon(sx * x, sy * y, r, a * sy if sx > 0 else PI - a * sy)
            p.d(sx * 2.45, sy * 3.55, .16); p.d(sx * 4.3, sy * 3.45, .13); p.d(sx * 2.2, sy * 5.75, .13)
    p.d(0, 0, 2.05, 0); p.o(0, 0, 1.95, .16); c.sunk.append(1.9)


def starfish(p, x, y, r, a=0.0): p.p([(x + pol(r if i % 2 == 0 else r * .42, a + i * PI / 5)[0], y + pol(r if i % 2 == 0 else r * .42, a + i * PI / 5)[1]) for i in range(10)]); [p.d(x + pol(r * .4, a + i * TAU / 5)[0], y + pol(r * .4, a + i * TAU / 5)[1], r * .1, 0) for i in range(5)]
def shell(p, x, y, r, a=0.0): q = p.at(x, y, a, r); q.p([(0, -.8)] + arc(0, 0, 1, -.25, PI + .25, 20)); [q.s([(0, -.7), pol(.92, PI / 2 + k * .5)], .09, v=0) for k in (-2, -1, 0, 1, 2)]


@book("kahono", "song", "silk", "silk", "none", "hand", 7, 0xD66A66, 0xFAF2EC)
def _(c):
    p, s = c.one, S(c); u, v = c.hw - .1, c.hh - .1; X = np.linspace(-u, u, 60)
    top, low = [(x, -1.9 + .42 * math.sin(x * .9 * -s)) for x in X], [(x, -4.0 + .36 * math.sin(x * 1.0 * -s + .6)) for x in X]
    p.p(top + low[::-1]); p.s([(x, y + .42) for x, y in top], .11); p.s([(x, y - .42) for x, y in low], .11)       # the white surf runs across
    for x, y in ((-3.2, -2.9), (3.3, -3.1), (0, -2.9)): p.s(curl(x, y, .5, .08, 0, 1.4, 26), .13, .08, 0)
    for x, y, r, k in ((3.6, 4.9, .95, 0), (-3.5, 4.9, .85, 1), (2.0, 5.4, .45, 1), (-3.9, 2.9, .45, 0), (4.0, 2.9, .42, 1), (-1.9, 5.5, .4, 0), (-3.7, -5.4, .6, 1), (3.6, -5.5, .62, 0), (1.5, -5.4, .36, 1), (-1.2, -5.5, .36, 0)): (shell if k else starfish)(p, s * x, y, r, x)
    for x, y, r in ((3.9, 1.4, .2), (3.3, .8, .13), (-4.0, 1.2, .22), (-3.4, .4, .13), (.4, 4.7, .18), (-.6, 5.2, .13), (4.2, -.6, .16), (-4.2, -.8, .16)): p.o(x, y, r, .09)


@book("kiato", "butoh", "silk", "silk", "none", "brush", 5, 0x3AA6D6, 0x1D5F92, 0xF4FAFC)
def _(c):
    p, t, s = c.one, c.two, S(c); u = c.hw - .05
    X = np.linspace(-u, u, 60); up, dn = [(x, 1.95 + .22 * math.sin(x * .7)) for x in X], [(x, -1.95 + .22 * math.sin(x * .7 + 1)) for x in X]
    t.p(up + dn[::-1]); p.s(up, .11); p.s(dn, .11)          # a white river through the middle, its ends curl back
    for f in (1, -1):                                      # the wave leaves the river, runs along it and rolls back into itself
        g = lambda pts: [(s * f * x, f * y) for x, y in pts]
        tongue = g([(-u, 2.0), (-u, 3.05), (-.6, 3.05)] + arc(-.6, 2.68, .37, PI / 2, -PI / 2, 12) + [(-2.6, 2.31)] + arc(-2.6, 2.12, .19, PI / 2, 3 * PI / 2, 8) + [(-2.6, 1.93)])
        t.p(tongue); p.s(tongue[1:-1], .11)
    for x, y, r in ((3.2, 5.0, .8), (2.2, 4.4, .45), (4.2, 4.0, .4), (1.6, 5.4, .3), (-3.6, 4.2, .55), (-2.8, 4.9, .32), (-4.2, 5.2, .28), (-3.2, -4.7, .85), (-2.1, -4.0, .42), (-4.2, -3.8, .36), (-1.6, -5.1, .3), (3.5, -4.2, .55), (2.7, -5.0, .34), (4.3, -5.3, .3), (.4, 4.4, .24), (.3, -4.2, .24)): t.d(x, y, r); p.s(arc(x, y, r + .12, .3, 2.6, 18), .08)


BOOK["asta"] = ("anti_magic", ("torn", "ruin", "none", None, {}, "jag", 5), 0x1B1613, 0x4A3A30, 0)      # nothing on it but age and the black clover


@book("yuno", "wind", "bound", "calf", "none", "hand", 7, 0x46502E, 0xC9A95A)
def _(c):
    p = c.one; u, v = c.hw - .55, c.hh - .55               # a garland of buds runs round it, a honeysuckle in every corner and on every side
    def honey(q, z=1.0, n=7, w=PI):
        q = q.at(0, 0, 0, z)
        for i in range(n): a = PI / 2 + (i - (n - 1) / 2) * w / (n - 1); L = 1.35 - .25 * abs(i - (n - 1) / 2) / n * 2; q.t([(0, 0), pol(L * .5, a + .05), pol(L, a)], .30); q.d(*pol(L, a), .13)
        q.d(0, 0, .30); q.d(0, 0, .12, 0)
    for q in corners4(c, u - .55, v - .55):
        honey(q.at(0, 0, .75 * PI), 1.0, 7, PI * .9); q.d(.1, .1, .42); q.star(.1, .1, .34, 5, .5, 0, v=0); q.d(.1, .1, .1)
        both(lambda m: (q.s(m(curl(-.95, .28, .34, .06, 0, 1.2, 20)), .12, .07), q.t(m([(-.3, .2), (-1.0, .1), (-1.6, .3)]), .22)))
    for sx in (1, -1):
        honey(p.at(sx * (u - .05), 0, sx * PI / 2), 1.05, 5, PI * .7)
        for sy in (1, -1):
            pts = [(sx * (u - .15 - .26 * math.sin((y - .7) * 2.4)), sy * y) for y in np.linspace(.7, v - 1.5, 40)]; p.s(pts, .12)
            for i in (6, 16, 26, 36): x, y = pts[i]; f = 1 if (i // 10) % 2 else -1; p.leaf(x, y, (PI / 2 + f * .8) * sy, .62, .17, False); q = p.at(x - sx * f * .42, y + sy * .1); q.d(0, 0, .17); q.o(0, 0, .28, .07)
    for sy in (1, -1):
        honey(p.at(0, sy * (v - .05), 0 if sy < 0 else PI), 1.0, 5, PI * .7)
        for sx in (1, -1): pts = [(sx * x, sy * (v - .15 - .2 * math.sin((x - .6) * 3.1))) for x in np.linspace(.6, u - 1.5, 26)]; p.s(pts, .12); [p.leaf(*pts[i], (0 if sx > 0 else PI) + f * .8, .6, .16, False) for i, f in ((6, 1), (13, -1), (20, 1))]
    bare(c, 1.55)
