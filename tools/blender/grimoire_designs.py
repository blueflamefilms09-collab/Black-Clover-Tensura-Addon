"""The designs of the clover grimoires: one sheet per magic (cover, back, two pages, spine, spell circle), drawn from one signature sign per magic.

A sheet is 512 x 896 (two dots per unit of the boxes below), four grey levels, no colour: 0 nothing, 1 (85) the engraving / the ink, 2 (170) the page's ruling, 3 (255) a sunk, darker field. The mod's CloverPainter colours it with the
book's own leather, metal and glow, so one sheet serves every cover, every fusion and every owner. All of it is drawn here; the wiki's pictures were studied, never copied.
    python tools/blender/grimoire_designs.py            # writes textures/grimoire_clover/<magic>.png and grimoire_clover/designs.txt
    python tools/blender/grimoire_designs.py --contact OUT.png
"""
import math
import multiprocessing
import os
import random
import sys

import numpy as np
from PIL import Image, ImageDraw

W, H = 256, 448
FRONT, BACK, PAGE_L, PAGE_R, SPINE, CIRCLE = (0, 0, 128, 160), (128, 0, 128, 160), (0, 160, 96, 128), (96, 160, 96, 128), (192, 160, 40, 160), (0, 320, 128, 128)
MOTE = (128, 320, 24, 24)
SS = 5
FINE = 2                                 # dots of a sheet per unit of the boxes above, each way
TAU = 2 * math.pi
# half width, half height, half thickness of the page block, board, corner cut
SHAPE = {"bound": (5.3, 6.7, 1.45, .46, .12), "tall": (4.75, 7.1, 1.15, .36, .15), "torn": (5.3, 6.8, 1.25, .44, 0), "silk": (5.35, 6.5, .85, .30, 1.0), "cord": (5.0, 6.8, 1.0, .28, .05),
         "bone": (5.4, 6.9, 1.25, .50, .7), "plate": (5.3, 6.6, 1.30, .50, .12), "crystal": (5.3, 6.8, 1.05, .46, 1.7), "bark": (5.25, 6.75, 1.40, .50, 0),
         "thin": (5.0, 6.6, .45, .26, .12), "thick": (5.3, 6.6, 2.75, .55, .12), "huge": (6.4, 8.2, 1.90, .60, .12), "pocket": (3.7, 4.7, .95, .36, .6)}


def bez(p0, p1, p2, p3, n=14):
    return [tuple((1 - t) ** 3 * a + 3 * (1 - t) ** 2 * t * b + 3 * (1 - t) * t * t * c + t ** 3 * d for a, b, c, d in zip(p0, p1, p2, p3)) for t in np.linspace(0, 1, n)]


def pol(r, a):
    return r * math.cos(a), r * math.sin(a)


def arc(x, y, r, a0, a1, n=26, k=1.0):
    return [(x + r * math.cos(a), y + r * k * math.sin(a)) for a in np.linspace(a0, a1, n)]


def curl(x, y, r0, r1, a0, turns, n=34):
    return [(x + (r0 + (r1 - r0) * t) * math.cos(a0 + turns * TAU * t), y + (r0 + (r1 - r0) * t) * math.sin(a0 + turns * TAU * t)) for t in np.linspace(0, 1, n)]


class Sheet:
    """One region of a sheet, supersampled. Drawing units run from the middle, x right, y UP."""

    def __init__(self, box, hw, hh, over=None):
        SS = over or globals()["SS"]
        self.w, self.h, self.ss = round(box[2] * FINE), round(box[3] * FINE), SS
        self.im = Image.new("L", (self.w * SS, self.h * SS), 0)
        self.d = ImageDraw.Draw(self.im)
        self.lo = Image.new("L", self.im.size, 0)          # the parts of a picture that lie deeper
        self.lo_d = ImageDraw.Draw(self.lo)
        self.kx, self.ky = self.w / (2 * hw) * SS, self.h / (2 * hh) * SS
        self.k = (self.kx + self.ky) / 2

    def px(self, p):
        return self.w * self.ss / 2 + p[0] * self.kx, self.h * self.ss / 2 - p[1] * self.ky

    def done(self):
        return np.asarray(self.im.resize((self.w, self.h), Image.BOX)) > 112

    def low_s(self, pts, w, w1):
        """A sunk stroke, w wide at its start and w1 at its end."""
        for i in range(len(pts) - 1):
            for j in range(13):
                t = j / 12; k = (i + t) / (len(pts) - 1); r = (w + (w1 - w) * k) * self.k / 2
                x, y = self.px((pts[i][0] + (pts[i + 1][0] - pts[i][0]) * t, pts[i][1] + (pts[i + 1][1] - pts[i][1]) * t)); self.lo_d.ellipse((x - r, y - r, x + r, y + r), fill=255)

    def low(self):
        return np.asarray(self.lo.resize((self.w, self.h), Image.BOX)) > 112


class Layer:
    """One more ink on a region: a pen draws on it as on the sheet itself."""

    def __init__(self, sh):
        self.kx, self.ky, self.k, self.px, self.w, self.h, self.ss = sh.kx, sh.ky, sh.k, sh.px, sh.w, sh.h, sh.ss
        self.im = Image.new("L", sh.im.size, 0); self.d = ImageDraw.Draw(self.im)

    done = Sheet.done


class Pen:
    """A turtle's frame on a sheet: position, turn, size, and mirror images (every stroke is repeated in each)."""

    def __init__(self, sh, x=0, y=0, a=0.0, z=1.0, flip=1, mirror=((1, 1),), fat=1.0):
        self.sh, self.x, self.y, self.a, self.z, self.f, self.m, self.fat = sh, x, y, a, z, flip, mirror, fat
        self.c, self.n = math.cos(a), math.sin(a)

    def at(self, x, y, a=0.0, z=1.0, flip=1):
        px, py = self.w((x, y))
        return Pen(self.sh, px, py, self.a + a * self.f, self.z * z, self.f * flip, self.m, self.fat)

    def w(self, p):
        x, y = p[0] * self.z * self.f, p[1] * self.z
        return self.x + x * self.c - y * self.n, self.y + x * self.n + y * self.c

    def each(self, pts):
        q = [self.w(p) for p in pts]
        for mx, my in self.m:
            yield [self.sh.px((x * mx, y * my)) for x, y in q]

    def p(self, pts, v=255):
        for q in self.each(pts):
            self.sh.d.polygon(q, fill=v)

    def s(self, pts, w=.16, w1=None, v=255):
        """A stroke, w wide at its start and w1 at its end."""
        w1 = w if w1 is None else w1
        for q in self.each(pts):
            n = max(1, len(q) - 1)
            for i in range(n):
                (ax, ay), (bx, by) = q[i], q[min(i + 1, len(q) - 1)]
                m = max(1, int(math.hypot(bx - ax, by - ay) / 2))
                for j in range(m + 1):
                    t = (i + j / m) / n
                    r = max(.40 * self.sh.ss * FINE, (w + (w1 - w) * t) * self.z * self.sh.k * self.fat / 2)
                    x, y = ax + (bx - ax) * j / m, ay + (by - ay) * j / m
                    self.sh.d.ellipse((x - r, y - r, x + r, y + r), fill=v)

    def t(self, pts, w=.3, v=255):
        """A tongue: swells in its first third and runs out to a point."""
        n = len(pts) - 1
        L, R = [], []
        for i, (x, y) in enumerate(pts):
            a, b = pts[max(0, i - 1)], pts[min(n, i + 1)]
            dx, dy = b[0] - a[0], b[1] - a[1]
            l = math.hypot(dx, dy) or 1
            u = i / n
            r = w * (min(1, u / .3 + .35) if u < .3 else (1 - (u - .3) / .7) ** .8) / 2
            L.append((x - dy / l * r, y + dx / l * r)); R.append((x + dy / l * r, y - dx / l * r))
        self.p(L + R[::-1], v)
        self.s(pts[: max(2, n // 2)], .05, v=v)

    def d(self, x, y, r, v=255):
        self.p(arc(x, y, r, 0, TAU, 28), v)

    def o(self, x, y, r, w=.14, v=255, k=1.0):
        self.s(arc(x, y, r, 0, TAU, 44, k), w, v=v)

    def star(self, x, y, r, n=5, q=.45, a=math.pi / 2, v=255):
        self.p([(x + pol(r if i % 2 == 0 else r * q, a + i * math.pi / n)[0], y + pol(r if i % 2 == 0 else r * q, a + i * math.pi / n)[1]) for i in range(2 * n)], v)

    def drop(self, x, y, r, v=255):
        self.p(bez((x, y + r * 1.7), (x + r * .3, y + r * .8), (x + r, y + r * .5), (x + r, y - r * .2), 9) + bez((x + r, y - r * .2), (x + r, y - r * 1.3), (x - r, y - r * 1.3), (x - r, y - r * .2), 12)
               + bez((x - r, y - r * .2), (x - r, y + r * .5), (x - r * .3, y + r * .8), (x, y + r * 1.7), 9), v)

    def leaf(self, x, y, a, L, w, vein=True):
        c, n = math.cos(a), math.sin(a)
        f = lambda u, v: (x + u * c - v * n, y + u * n + v * c)
        self.p([f(L * t, w * math.sin(math.pi * t ** .8)) for t in np.linspace(0, 1, 12)] + [f(L * t, -w * math.sin(math.pi * t ** .8)) for t in np.linspace(1, 0, 12)])
        if vein:
            self.s([f(L * .12, 0), f(L * .75, 0)], .07, v=0)

    def bolt(self, x, y, h, v=255):
        self.p([(x + h * a, y + h * b) for a, b in ((.18, 1), (-.42, -.08), (-.05, -.08), (-.2, -1), (.42, .16), (.05, .16), (.45, 1))], v)

    def box(self, x0, y0, x1, y1, w=.14, v=255):
        self.s([(x0, y0), (x1, y0), (x1, y1), (x0, y1), (x0, y0)], w, v=v)

    def fill(self, x0, y0, x1, y1, v=255):
        self.p([(x0, y0), (x1, y0), (x1, y1), (x0, y1)], v)


def ngon(n, r, a=math.pi / 2, x=0, y=0):
    return [(x + r * math.cos(a + i * TAU / n), y + r * math.sin(a + i * TAU / n)) for i in range(n)]


# ------------------------------------------------------------------ the 105 signs: each in a box of -1 .. 1, upright
SIGN = {}


def sign(f):
    SIGN[f.__name__[2:]] = f
    return f


def flame_shape(p, z=1.0, x=0, y=0, v=255):
    p.p([(x + a * z, y + b * z) for a, b in bez((0, -1), (-.9, -.95), (-.95, .0), (-.35, .45)) + bez((-.35, .45), (-.4, .05), (-.1, .0), (-.12, .25), 6) + bez((-.12, .25), (-.1, .6), (.0, .8), (.22, 1.05))
         + bez((.22, 1.05), (.15, .6), (.5, .45), (.5, .05), 8) + bez((.5, .05), (.62, .2), (.62, .3), (.6, .45), 6) + bez((.6, .45), (1.0, -.1), (.85, -.95), (0, -1))], v)


def skull(p, v=255):
    p.d(0, .2, .74, v); p.p([(-.45, -.35), (.45, -.35), (.36, -.92), (-.36, -.92)], v)
    for x in (-.3, .3):
        p.d(x, .12, .21, 255 - v)
    p.p([(0, -.12), (.1, -.34), (-.1, -.34)], 255 - v)
    for x in (-.17, 0, .17):
        p.s([(x, -.6), (x, -.92)], .07, v=255 - v)


def horns(p, y=.5, s=1.0):
    for f in (1, -1):
        p.t([(f * a * s, y + b * s) for a, b in bez((.3, -.1), (.95, .0), (.95, .45), (.6, .75))], .34 * s)


def spiral_arm(p, n, r=1.0, w=.2, t=.42):
    for i in range(n):
        p.t(curl(0, 0, .14, r, i * TAU / n, t, 20)[::-1], w * 1.4)


@sign
def s_flame(p): flame_shape(p); flame_shape(p, .45, .02, -.42, 0)
@sign
def s_explosion(p): p.star(0, 0, 1.05, 9, .55); p.star(0, 0, .5, 9, .5, v=0); p.d(0, 0, .16)
@sign
def s_magma(p):
    p.p([(-1, -.9), (-.32, .35), (.32, .35), (1, -.9)])
    for x, h in ((-.12, -.2), (.12, -.55)): p.s([(x, .35), (x + .05, h)], .13, v=0)
    for x, y in ((-.35, .75), (0, 1), (.38, .7)): p.drop(x, y, .13)
@sign
def s_water(p):
    p.t(bez((-1, -.55), (-.5, .75), (.35, 1.05), (.75, .35)) + curl(.45, .3, .3, .06, 0, -.9, 16)[1:], .55)
    p.s([(x, -.72 + .1 * math.sin(x * 7)) for x in np.linspace(-1, 1, 24)], .14); p.drop(.7, .85, .12)
@sign
def s_ice(p):
    for i in range(6):
        q = p.at(0, 0, i * TAU / 6); q.s([(0, 0), (0, 1)], .13); q.s([(-.26, .86), (0, .6), (.26, .86)], .11); q.s([(-.2, .5), (0, .3), (.2, .5)], .10)
@sign
def s_mercury(p):
    p.d(0, .1, .5); p.d(-.12, .22, .15, 0)
    p.s(arc(0, -.35, .85, math.pi * 1.08, math.pi * 1.92, 26, .55), .16, .16); p.d(.75, .62, .17); p.d(-.72, .5, .12)
@sign
def s_mist(p):
    for y, a, b in ((.6, -.5, .9), (.2, -1, .5), (-.2, -.6, 1), (-.6, -.95, .4)): p.s([(x, y + .09 * math.sin(x * 6)) for x in np.linspace(a, b, 20)], .17, .10)
@sign
def s_wind(p):
    p.s([(-1, .15)] + bez((-1, .15), (-.2, .15), (.2, .15), (.4, .3), 8) + curl(.45, .58, .3, .06, -math.pi / 2, .85, 20), .16, .11)
    p.s([(-.8, -.2), (.5, -.2)] + curl(.6, -.48, .28, .06, math.pi / 2, -.85, 20), .16, .11); p.s([(-.95, -.55), (.0, -.55)], .13, .08)
@sign
def s_star(p): p.star(0, 0, 1.05, 4, .28); p.star(0, 0, .55, 4, .45, math.pi / 4); p.d(0, 0, .12, 0)
@sign
def s_storm(p):
    p.d(-.35, .35, .38); p.d(.2, .5, .46); p.d(.62, .28, .33); p.fill(-.6, 0, .85, .3); p.bolt(.1, -.52, .52)
    p.s([(-.45, -.2), (-.6, -.7)], .11); p.s([(.65, -.2), (.5, -.7)], .11)
@sign
def s_earth(p):
    p.p([(-1.05, -.8), (-.35, .55), (.0, -.05), (.3, .95), (1.05, -.8)]); p.s([(-.35, .5), (-.5, -.2), (-.25, -.7)], .08, v=0); p.s([(.3, .85), (.15, .1), (.5, -.3), (.4, -.75)], .09, v=0)
@sign
def s_plant(p):
    p.s(bez((0, -1), (.1, -.4), (-.1, .2), (0, .6)), .12)
    for f in (1, -1): p.leaf(0, -.5, math.pi / 2 - f * 1.0, .85, .23); p.leaf(0, 0, math.pi / 2 - f * .8, .75, .2)
    p.leaf(0, .3, math.pi / 2, .75, .2)
@sign
def s_sand(p):
    p.p([(-.7, 1), (.7, 1), (.08, 0), (.7, -1), (-.7, -1), (-.08, 0)]); p.p([(-.45, .84), (.45, .84), (.2, .42), (-.2, .42)], 0); p.p([(-.35, -.5), (0, -.2), (.35, -.5)], 0)
    for y in (1, -1): p.s([(-.8, y), (.8, y)], .15)
@sign
def s_light(p):
    p.d(0, 0, .4); p.d(0, 0, .2, 0)
    for i in range(12): c, n = pol(1, i * TAU / 12); L = 1.05 if i % 2 == 0 else .8; p.p([(c * .52 - n * .09, n * .52 + c * .09), (c * L, n * L), (c * .52 + n * .09, n * .52 - c * .09)])
@sign
def s_lightning(p): p.bolt(0, 0, 1.0)
def blade(p, L=1.0, y=0):
    p.p([(-.13, y - .35), (-.13, y + L * .75), (0, y + L), (.13, y + L * .75), (.13, y - .35)]); p.s([(0, y - .25), (0, y + L * .7)], .05, v=0)
    p.s([(-.42, y - .38), (.42, y - .38)], .15); p.s([(0, y - .4), (0, y - .85)], .15); p.d(0, y - .92, .13)
@sign
def s_sword(p): blade(p)
@sign
def s_dark(p): p.d(0, 0, .9); p.d(.35, .2, .74, 0); p.star(.45, .2, .32, 4, .3)
@sign
def s_shadow(p):
    p.p(bez((-1, 0), (-.5, .7), (.5, .7), (1, 0)) + bez((1, 0), (.5, -.7), (-.5, -.7), (-1, 0))); p.p([(0, .48), (.13, 0), (0, -.48), (-.13, 0)], 0)
    for f in (1, -1): p.t([(f * .55, .45), (f * .75, .75), (f * .7, 1.05)], .26)
@sign
def s_poison(p):
    p.p([(-.18, .95), (.18, .95), (.18, .4), (.75, -.45), (.55, -.95), (-.55, -.95), (-.75, -.45), (-.18, .4)]); p.p([(-.28, .02), (.28, .02), (.5, -.35), (-.5, -.35)], 0); p.d(-.15, -.62, .1, 0); p.d(.2, -.7, .07, 0)
    p.s([(-.32, .95), (.32, .95)], .16)
@sign
def s_spatial(p):
    for r, w in ((1, .15), (.68, .13), (.36, .12)): p.s(arc(0, 0, r, .5 + r * 3, .5 + r * 3 + 5.2, 40, 1), w, w * .6)
    p.d(0, 0, .13)
@sign
def s_mirror(p): p.p([(0, 1.05), (.7, 0), (0, -1.05), (-.7, 0)]); p.p([(0, .72), (.46, 0), (0, -.72), (-.46, 0)], 0); p.s([(-.18, -.05), (.12, .4)], .11); p.s([(0, -.35), (.22, 0)], .09)
@sign
def s_gravity(p):
    p.d(0, 0, .34); p.o(0, 0, 1, .11, k=.38); q = p.at(0, 0, 1.05); q.o(0, 0, 1, .11, k=.38); q = p.at(0, 0, -1.05); q.o(0, 0, 1, .11, k=.38)
@sign
def s_time(p):
    p.o(0, 0, .92, .16); p.s([(0, 0), (0, .62)], .13); p.s([(0, 0), (.4, -.2)], .13); p.d(0, 0, .13)
    for i in range(12): a = i * TAU / 12; p.s([pol(.72, a), pol(.84, a)], .08)
@sign
def s_sealing(p):
    for f in (1, -1):
        p.t([(f * a, b) for a, b in bez((.1, .1), (.6, .8), (1.0, .75), (1.1, .45))], .5); p.t([(f * a, b) for a, b in bez((.08, -.1), (.35, -.4), (.3, -.7), (.55, -1.05))], .24)
    p.p([(0, .75), (.2, .1), (0, -.5), (-.2, .1)])
@sign
def s_reinforcement(p):
    for y in (.45, -.05, -.55): p.p([(-.85, y - .3), (0, y + .5), (.85, y - .3), (.85, y - .55), (0, y + .2), (-.85, y - .55)])
@sign
def s_beast(p):
    p.p(bez((-.55, -.35), (-.5, -.95), (.5, -.95), (.55, -.35)) + bez((.55, -.35), (.4, .1), (-.4, .1), (-.55, -.35)))
    for x, y, r in ((-.72, .12, .2), (-.28, .5, .23), (.28, .5, .23), (.72, .12, .2)): p.d(x, y, r); p.t([(x, y + r * .7), (x * 1.05, y + r + .22), (x * 1.1, y + r + .32)], .14)
@sign
def s_bone(p):
    for a in (.75, -.75):
        q = p.at(0, 0, a); q.s([(0, -.75), (0, .75)], .2)
        for y in (.82, -.82): q.d(-.15, y, .19); q.d(.15, y, .19)
@sign
def s_blood(p): p.drop(0, -.15, .58); p.s(arc(0, -.28, .36, 3.4, 4.7, 10), .11, v=0); p.drop(-.72, .35, .16); p.drop(.72, .35, .16)
@sign
def s_creation(p):
    h = ngon(6, .95); p.s(h + h[:1], .14); [p.s([(0, 0), h[i]], .12) for i in (0, 2, 4)]; p.d(0, 0, .17)
@sign
def s_copy(p): p.fill(-.9, -.35, .3, .9); p.fill(-.72, -.17, .12, .72, 0); p.fill(-.35, -.9, .9, .35, 0); p.fill(-.25, -.9, .9, .3); p.star(.32, -.3, .42, 4, .35, v=0)
@sign
def s_illusion(p):
    for f in (1, -1):
        p.p([(f * a, b) for a, b in bez((.06, .1), (.3, .95), (1.1, 1.1), (1.0, .4)) + bez((1.0, .4), (.95, .05), (.4, .0), (.06, .0))]); p.p([(f * a, b) for a, b in bez((.06, -.05), (.6, -.05), (.95, -.3), (.7, -.75)) + bez((.7, -.75), (.4, -.95), (.1, -.5), (.06, -.1))])
        p.d(f * .62, .5, .17, 0); p.d(f * .62, .5, .07); p.d(f * .5, -.42, .1, 0); p.s([(0, .3), (f * .22, .95)], .07)
    p.s([(0, .3), (0, -.55)], .13)
@sign
def s_dream(p):
    p.d(-.1, .1, .75); p.d(.22, .3, .62, 0); p.d(.35, -.35, .25); p.d(.65, -.4, .2); p.d(.05, -.45, .2); p.fill(.05, -.65, .7, -.4); p.star(.5, .55, .28, 5, .42)
@sign
def s_anti_magic(p): p.fill(-.24, -.35, .24, 1.05); p.fill(-.08, -.2, .02, .85, 0); p.fill(-.5, -.5, .5, -.33); p.fill(-.09, -1.05, .09, -.4)
@sign
def s_steel(p): p.p([(-.8, .8), (0, 1), (.8, .8), (.72, -.2), (0, -1), (-.72, -.2)]); p.s([(0, .8), (0, -.75)], .09, v=0); p.s([(-.6, .2), (.6, .2)], .09, v=0)
@sign
def s_thread(p):
    p.fill(-.5, -.65, .5, .65); [p.s([(-.5, y), (.5, y + .14)], .07, v=0) for y in (-.45, -.15, .15, .42)]
    for y in (.78, -.78): p.s([(-.7, y), (.7, y)], .18)
    p.s(bez((.5, -.4), (1.1, -.5), (.7, .4), (1.05, .8)), .09)
@sign
def s_transmutation(p): p.o(0, 0, .98, .12); t = ngon(3, .92); p.s(t + t[:1], .12); p.o(0, -.02, .42, .11); p.d(0, 0, .14)
@sign
def s_ash(p):
    p.s(bez((-.55, -.95), (-.2, -.2), (.1, .3), (.5, .95)), .10); p.p(bez((-.3, -.45), (-.85, .3), (-.1, .85), (.52, 1.0)) + bez((.52, 1.0), (.75, .4), (.4, -.25), (-.3, -.45)))
    p.s(bez((-.3, -.45), (0, .1), (.2, .4), (.45, .85)), .08, v=0); [p.s([(x, y), (x + dx, y + dy)], .08, v=0) for x, y, dx, dy in ((-.12, -.1, -.35, .1), (.1, .25, -.35, .15), (0, .05, .3, -.02))]
@sign
def s_cotton(p):
    for x, y, r in ((-.42, .1, .42), (.42, .1, .42), (0, .45, .45), (0, -.05, .45)): p.d(x, y, r)
    [p.s(c, .07, v=0) for c in (arc(-.4, .1, .22, .4, 4.2), arc(.42, .1, .22, -1, 2.6), arc(0, .5, .22, 0, 3.6))]; p.leaf(0, -.35, -2.3, .7, .16, False); p.leaf(0, -.35, -.85, .7, .16, False)
@sign
def s_recombination(p):
    for x, y in ((-.5, .5), (.5, -.5)): p.fill(x - .42, y - .42, x + .42, y + .42)
    for x, y in ((.5, .5), (-.5, -.5)): p.box(x - .36, y - .36, x + .36, y + .36, .13)
    p.d(.02, .5, .17); p.d(-.02, -.5, .17)
@sign
def s_painting(p):
    q = p.at(.1, .1, -.7); q.p([(-.09, 0), (.09, 0), (.05, 1), (-.05, 1)]); q.fill(-.14, -.22, .14, .02); q.p(bez((-.16, -.25), (-.3, -.7), (-.05, -.8), (0, -1.1)) + bez((0, -1.1), (.1, -.8), (.25, -.6), (.16, -.25)))
    p.t(bez((-.95, -.35), (-.4, -1.3), (.3, -.5), (.95, -.9)), .26)
@sign
def s_world_tree(p):
    p.p([(-.16, -.5), (-.1, .2), (.1, .2), (.16, -.5)])
    for f in (1, -1):
        [p.t([(f * a, b) for a, b in c], w) for c, w in ((bez((.05, -.45), (.35, -.65), (.6, -.55), (.95, -.95)), .2), (bez((.03, -.45), (.1, -.7), (.3, -.75), (.35, -1.05)), .17), (bez((.05, .1), (.4, .2), (.5, .4), (.85, .3)), .16))]
        p.d(f * .55, .5, .36); p.d(f * .25, .8, .3)
    p.d(0, .62, .4); [p.d(x, y, .07, 0) for x, y in ((-.5, .5), (0, .72), (.5, .55), (.2, .45), (-.2, .4))]
@sign
def s_dice(p):
    q = p.at(0, 0, .25); q.fill(-.78, -.78, .78, .78); [q.d(x, y, .17, 0) for x, y in ((-.42, .42), (.42, -.42), (0, 0), (.42, .42), (-.42, -.42))]
@sign
def s_slash(p):
    for a in (.8, -.8): q = p.at(0, 0, a); q.p(arc(-1.4, 0, 1.55, -.72, .72, 20) + arc(-1.75, 0, 1.75, .6, -.6, 20))
@sign
def s_compass(p):
    p.o(0, 0, .72, .10); p.star(0, 0, 1.08, 4, .2); p.star(0, 0, .6, 4, .3, math.pi / 4); p.p([(0, .95), (0, 0), (-.14, .14)], 0); p.p([(0, -.95), (0, 0), (.14, -.14)], 0)
@sign
def s_kotodama(p):
    p.p(bez((-1, .05), (-.5, .75), (-.2, .6), (0, .42), 8) + bez((0, .42), (.2, .6), (.5, .75), (1, .05), 8) + bez((1, .05), (.4, -.8), (-.4, -.8), (-1, .05))); p.p(bez((-.72, .06), (-.3, .3), (.3, .3), (.72, .06)) + bez((.72, .06), (.3, -.3), (-.3, -.3), (-.72, .06)), 0)
    [p.p([(x - .1, .2), (x + .1, .2), (x, .0)]) for x in (-.32, .32)]; p.t([(0, -.65), (.1, -.85), (0, -1.1)], .2)
@sign
def s_game(p): p.p([(-.85, -.7), (-1, .55), (-.45, .05), (0, .95), (.45, .05), (1, .55), (.85, -.7)]); [p.d(x, y, .12) for x, y in ((-1, .65), (0, 1.02), (1, .65))]; p.s([(-.75, -.42), (.75, -.42)], .1, v=0)
@sign
def s_demon_beast(p):
    horns(p, .25, 1.1); p.p([(-.62, .4), (.62, .4), (.8, -.2), (.35, -.95), (-.35, -.95), (-.8, -.2)]); [p.p([(f * .15, .02), (f * .55, .22), (f * .45, -.08)], 0) for f in (1, -1)]
    p.p([(-.45, -.35), (-.3, -.7), (-.15, -.35), (0, -.7), (.15, -.35), (.3, -.7), (.45, -.35)], 0)
@sign
def s_body(p):
    p.p(bez((-1, .3), (-.8, .95), (-.2, .95), (0, .45), 9) + bez((0, .45), (.2, .95), (.8, .95), (1, .3), 9) + bez((1, .3), (.95, -.3), (.3, -.6), (0, -1), 9) + bez((0, -1), (-.3, -.6), (-.95, -.3), (-1, .3), 9))
    p.s([(-.8, 0), (-.3, 0), (-.12, .35), (.12, -.4), (.3, 0), (.8, 0)], .12, v=0)
@sign
def s_eye(p):
    p.p(bez((-1, 0), (-.5, .75), (.5, .75), (1, 0)) + bez((1, 0), (.5, -.75), (-.5, -.75), (-1, 0))); p.d(0, 0, .42, 0); p.d(0, 0, .27); [p.s([pol(.85, a), pol(1.05, a)], .1) for a in (1.0, 1.57, 2.14)]
@sign
def s_eyeball(p): p.d(0, 0, .85); p.d(.15, .1, .4, 0); p.d(.15, .1, .24); p.d(.22, .18, .08, 0); [p.s(bez(a, b, c, d, 6), .07, v=0) for a, b, c, d in (((-.8, .1), (-.6, .2), (-.5, .0), (-.32, .1)), ((-.5, -.62), (-.4, -.4), (-.2, -.5), (-.1, -.35)))]; p.s([(-.7, -.6), (-1, -1)], .2, .1)
@sign
def s_curse(p):
    p.d(0, .5, .33); p.p([(-.22, .3), (.22, .3), (.32, -.45), (-.32, -.45)]); [p.s([(f * .15, .1), (f * .75, .2)], .22) for f in (1, -1)]; [p.s([(f * .15, -.4), (f * .28, -.95)], .22) for f in (1, -1)]
    p.s([(-.13, .56), (-.06, .44)], .07, v=0); p.s([(.13, .56), (.06, .44)], .07, v=0); p.s([(-.75, .75), (.18, -.12)], .09, v=0); p.s([(-.95, .92), (-.45, .5)], .12); p.d(-.95, .92, .13)
@sign
def s_curse_warding(p): p.fill(-.42, -1, .42, 1); p.box(-.28, -.84, .28, .84, .06, 0); p.s([(0, .65), (0, .1)], .09, v=0); p.s([(-.18, .45), (.18, .45)], .09, v=0); p.o(0, -.2, .15, .08, 0); p.s([(-.15, -.55), (.15, -.65)], .08, v=0)
@sign
def s_demon_fire(p): flame_shape(p, .8, 0, -.2); horns(p, .05, 1.0); [p.p([(f * .1, -.45), (f * .42, -.25), (f * .32, -.55)], 0) for f in (1, -1)]
@sign
def s_demon_ice(p): horns(p, .1, 1.05); p.p([(0, .7), (.35, .15), (.22, -.6), (0, -1.1), (-.22, -.6), (-.35, .15)]); p.s([(0, .55), (0, -.8)], .08, v=0); [p.p([(f * .5, .0), (f * .7, -.25), (f * .5, -.8), (f * .38, -.3)]) for f in (1, -1)]
@sign
def s_demon_light(p):
    horns(p, .25, .95); p.d(0, -.1, .5); p.p([(0, .2), (.12, -.1), (0, -.4), (-.12, -.1)], 0); [p.p([(pol(.6, a - .16)[0], -.1 + pol(.6, a - .16)[1]), (pol(1, a)[0], -.1 + pol(1, a)[1]), (pol(.6, a + .16)[0], -.1 + pol(.6, a + .16)[1])]) for a in np.linspace(math.pi * 1.02, math.pi * 1.98, 6)]
@sign
def s_demon_water(p):
    horns(p, .2, .9); p.d(0, .05, .45); [p.p([(f * .08, .05), (f * .34, .2), (f * .28, -.02)], 0) for f in (1, -1)]
    for f in (1, -1): p.s([(f * a, b) for a, b in bez((.3, -.15), (.5, -.5), (.95, -.35), (.95, -.75), 10) + curl(.78, -.78, .17, .05, 0, -.7, 10)], .2, .08); p.s([(f * a, b) for a, b in bez((.1, -.3), (.1, -.7), (.4, -.7), (.35, -1.05), 10)], .2, .08)
@sign
def s_barrier(p): h = ngon(6, 1.0); p.s(h + h[:1], .16); h = ngon(6, .62); p.p(h); p.s([h[5], h[2]], .08, v=0); p.s([h[0], h[3]], .08, v=0); p.s([h[1], h[4]], .08, v=0)
@sign
def s_key(p):
    p.o(0, .6, .33, .18); p.s([(0, .28), (0, -1)], .17); p.fill(0, -.98, .42, -.8); p.fill(0, -.66, .32, -.5); [p.d(x, y, .13) for x, y in ((0, 1.02), (-.42, .6), (.42, .6))]
@sign
def s_chain(p):
    p.s(arc(0, .55, .3, 0, TAU, 30, 1.45), .17); p.s(arc(0, -.55, .3, 0, TAU, 30, 1.45), .17); p.s([(0, .4), (0, -.4)], .3, v=0); p.s([(0, .38), (0, -.38)], .19)
@sign
def s_butoh(p):
    p.p([(0, -.85)] + arc(0, -.85, 1.75, math.pi / 2 - .95, math.pi / 2 + .95, 24)); [p.s([(0, -.85), (pol(1.75, a)[0], -.85 + pol(1.75, a)[1])], .06, v=0) for a in np.linspace(math.pi / 2 - .7, math.pi / 2 + .7, 7)]
    p.s(arc(0, -.85, 1.0, math.pi / 2 - .95, math.pi / 2 + .95, 20), .09, v=0); p.d(0, -.88, .16)
@sign
def s_briar(p):
    p.d(0, .25, .62); p.s(curl(0, .28, .45, .06, 2.6, 1.6), .09, v=0); [p.s(arc(0, .25, .5, a, a + 1.0), .07, v=0) for a in (3.6, 5.2)]; p.s([(0, -.35), (.05, -1.05)], .14); [p.leaf(0, -.6, a, .62, .17) for a in (.35, 2.8)]
@sign
def s_cherry_blossom(p):
    for i in range(5): q = p.at(0, 0, i * TAU / 5); q.p([(0, .1)] + bez((0, .1), (-.55, .4), (-.42, .95), (-.14, 1.0), 9) + [(0, .82)] + bez((.14, 1.0), (.42, .95), (.55, .4), (0, .1), 9)); q.s([(0, .3), (0, .55)], .06, v=0)
    p.d(0, 0, .2, 0); p.d(0, 0, .11)
@sign
def s_fungus(p): p.p(bez((-.95, .05), (-.8, 1.15), (.8, 1.15), (.95, .05)) + bez((.95, .05), (.4, -.12), (-.4, -.12), (-.95, .05))); p.p([(-.2, -.02), (.2, -.02), (.3, -.95), (-.3, -.95)]); [p.d(x, y, r, 0) for x, y, r in ((-.42, .4, .14), (.1, .62, .15), (.5, .32, .11))]; p.s([(.3, -.45), (-.3, -.35)], .08, v=0)
@sign
def s_food(p):
    p.p([(-.95, .02), (.95, .02)] + arc(0, .02, .95, 0, -math.pi, 20, .85)); p.s([(-.6, -.2), (.6, -.2)], .08, v=0); p.fill(-.4, -.95, .4, -.75); [p.s([(x + .1 * math.sin(t * 6), .25 + t * .75) for t in np.linspace(0, 1, 12)], .12, .07) for x in (-.4, 0, .4)]
@sign
def s_crystal(p):
    for a, L, w in ((0, 1.05, .28), (.62, .85, .22), (-.62, .85, .22)): q = p.at(0, -.8, a, 1); q.p([(-w, .15), (-w, L * 1.2), (0, L * 1.75), (w, L * 1.2), (w, .15), (0, 0)]); q.s([(0, .2), (0, L * 1.55)], .06, v=0); q.s([(-w, L * 1.2), (0, L * 1.05), (w, L * 1.2)], .06, v=0)
@sign
def s_corundum(p): p.p(ngon(6, 1.0, 0)); h = ngon(6, .52, 0); [p.s([h[i], h[(i + 1) % 6]], .08, v=0) for i in range(6)]; [p.s([h[i], ngon(6, 1.0, 0)[i]], .08, v=0) for i in range(6)]
@sign
def s_bronze(p): p.p(bez((-.8, -.6), (-.5, -.3), (-.6, .8), (0, .85)) + bez((0, .85), (.6, .8), (.5, -.3), (.8, -.6))); p.d(0, -.75, .19); p.o(0, .97, .14, .1); p.s([(-.55, -.25), (.55, -.25)], .08, v=0); p.s([(-.45, .15), (.45, .15)], .07, v=0)
@sign
def s_copper(p): p.d(0, 0, .95); p.o(0, 0, .72, .08, 0); p.fill(-.24, -.24, .24, .24, 0); [p.d(x, y, .09, 0) for x, y in ((0, .5), (0, -.5), (.5, 0), (-.5, 0))]
@sign
def s_iron(p): q = p.at(0, 0, .5); q.fill(-.62, .3, .62, .95); q.fill(-.13, -1.05, .13, .4); q.s([(-.35, .32), (-.35, .93)], .08, v=0); q.s([(-.14, -.7), (.14, -.8)], .07, v=0); q.s([(-.14, -.45), (.14, -.55)], .07, v=0)
@sign
def s_black_oil(p):
    p.p([(-1, 1), (1, 1), (1, .55)] + bez((1, .55), (.85, .3), (.65, .5), (.6, .2), 6) + bez((.6, .2), (.55, -.5), (.3, -.5), (.25, .1), 8) + bez((.25, .1), (.1, .4), (0, .2), (-.05, -.5), 7) + bez((-.05, -.5), (-.1, -1.15), (-.45, -1.1), (-.45, -.4), 8) + bez((-.45, -.4), (-.5, .3), (-.7, .1), (-.8, .3), 6) + [(-1, .5)]); p.drop(.42, -.8, .15); p.s([(-.25, -.4), (-.25, -.75)], .08, v=0)
@sign
def s_gel(p): p.p(bez((-1, -.75), (-1.0, .5), (-.4, .85), (0, .85)) + bez((0, .85), (.4, .85), (1.0, .5), (1, -.75))); [p.d(x, -.05, .13, 0) for x in (-.32, .32)]; p.s(arc(0, -.2, .2, 3.6, 5.8, 8), .08, v=0); p.s(arc(-.1, 0, .66, 2.0, 2.7, 8), .09, v=0)
@sign
def s_glass(p):
    for q in ([(-.1, .1), (-.35, 1.05), (.25, .85)], [(.05, .05), (.95, .65), (.75, -.15)], [(.0, -.1), (.7, -.4), (.35, -1.05)], [(-.12, -.08), (-.1, -1), (-.7, -.7)], [(-.2, .05), (-1, -.25), (-.85, .55)]): p.p(q)
@sign
def s_bubble(p):
    for x, y, r in ((-.25, -.2, .68), (.62, .5, .36), (.55, -.68, .22), (-.6, .78, .2)): p.o(x, y, r, .12); p.s(arc(x, y, r * .62, 1.8, 2.7, 8), .09)
@sign
def s_ice_wedge(p): p.p([(-.5, .85), (.5, .85), (.3, .1), (0, -1.1), (-.3, .1)]); p.s([(-.12, .7), (.0, -.75)], .08, v=0); p.s([(-.42, .5), (.42, .5)], .07, v=0); p.s([(-.65, 1), (.65, 1)], .14)
@sign
def s_legion(p):
    p.p(bez((-.7, -.2), (-.75, .75), (.75, .75), (.7, -.2)) + [(.7, -.85), (.32, -.85), (.32, -.3), (.1, -.3), (.1, -.9), (-.1, -.9), (-.1, -.3), (-.32, -.3), (-.32, -.85), (-.7, -.85)]); p.p([(-.45, .12), (.45, .12), (.45, -.06), (-.45, -.06)], 0); p.t(bez((-.1, .4), (-.2, 1.15), (.6, 1.2), (.95, .55)), .42)
@sign
def s_air(p):
    for i in range(3): q = p.at(0, 0, i * TAU / 3); q.s(bez((0, .05), (.3, .3), (.1, .7), (-.2, .75), 10) + curl(-.22, .53, .22, .05, math.pi / 2, .75, 14), .15, .09)
    p.d(0, 0, .12)
@sign
def s_hair(p):
    for k in range(5):
        y = .85 - k * .4
        for f in (1, -1): p.p([(f * a, y + b) for a, b in bez((.0, -.18), (.25, -.05), (.42, .05), (.36, .24), 8) + bez((.36, .24), (.15, .2), (.02, .08), (0, .04), 8)])
    p.t([(0, -.9), (.05, -1.0), (0, -1.2)], .3)
@sign
def s_memory(p): p.s(curl(0, 0, .95, .06, -.4, 2.4, 70), .15, .08); [p.d(*pol(1.0, a), .1) for a in (.6, 1.4, 2.2)]
@sign
def s_mineral(p): p.p([(-.4, 1), (.35, .9), (.95, .2), (.6, -.8), (-.35, -1), (-.95, -.1)]); [p.s(l, .08, v=0) for l in ([(-.4, 1), (-.1, .15), (.35, .9)], [(-.95, -.1), (-.1, .15), (.1, -.35), (-.35, -1)], [(.95, .2), (.1, -.35), (.6, -.8)])]
@sign
def s_modification(p):
    p.d(0, 0, .72); [p.at(0, 0, i * TAU / 8).p([(-.17, .6), (.17, .6), (.12, 1.02), (-.12, 1.02)]) for i in range(8)]; p.d(0, 0, .36, 0); p.p(ngon(6, .2))
@sign
def s_mucus(p):
    p.p([(-1, .95), (1, .95), (1, .7), (-1, .7)]); [p.s(bez((x, .8), (x * .6, .2), (x * .6, -.2), (x * .95, -.8), 12), .24, .1) for x in (-.75, -.25, .3, .8)]; p.p([(-1, -.95), (1, -.95), (1, -.72), (-1, -.72)]); p.d(.02, .1, .13)
@sign
def s_mud(p):
    p.p(bez((-1, -.55), (-.7, -.15), (.7, -.15), (1, -.55)) + bez((1, -.55), (.7, -1.0), (-.7, -1.0), (-1, -.55))); [p.s([(x, -.4), (x * 1.25, y)], .19, .15) for x, y in ((-.34, .5), (-.12, .78), (.12, .78), (.34, .55))]; p.s([(.38, -.35), (.8, .1)], .18, .14); p.d(0, -.12, .4)
@sign
def s_nail(p): p.p(bez((-.42, -.95), (-.7, .1), (-.3, .8), (.35, 1.1)) + bez((.35, 1.1), (.5, .4), (.55, -.3), (.42, -.95))); p.p(arc(0, -.72, .3, 0, math.pi, 12), 0); p.s(bez((-.2, -.2), (-.25, .3), (0, .6), (.2, .85), 8), .07, v=0)
@sign
def s_permeation(p): p.fill(.02, -1, .28, 1); [p.s([(.02, y), (.28, y)], .06, v=0) for y in (-.6, -.2, .6)]; p.s([(-1, 0), (.55, 0)], .2, v=255); p.s([(-.02, .17), (.32, .17)], .07, v=0); p.s([(-.02, -.17), (.32, -.17)], .07, v=0); p.p([(.5, .34), (1.05, 0), (.5, -.34)])
@sign
def s_poison_plant(p):
    p.p(bez((-.5, .45), (-.75, -.5), (-.3, -1.0), (0, -1.0)) + bez((0, -1.0), (.3, -1.0), (.75, -.5), (.5, .45))); p.p(arc(0, .45, .52, 0, TAU, 26, .32)); p.p(arc(0, .45, .34, 0, TAU, 22, .25), 0); p.t(bez((-.45, .5), (-.5, 1.05), (.3, 1.2), (.75, .8)), .32); [p.d(x, y, .08, 0) for x, y in ((-.2, -.1), (.18, -.35), (-.05, -.65))]
@sign
def s_red_ochre(p):
    p.p(bez((-.4, .0), (-.5, -.9), (.5, -.9), (.42, .0))); [p.s([(x, -.1), (x * 1.55, y)], .21, .17) for x, y in ((-.32, .62), (-.1, .92), (.12, .92), (.34, .66))]; p.s([(.32, -.45), (.85, .05)], .2, .16); p.s(curl(0, -.42, .26, .04, 0, 1.4, 20), .07, v=0)
@sign
def s_rock(p):
    p.p([(-.95, -.95), (-1.0, -.4), (-.45, -.12), (.1, -.3), (.05, -.95)]); p.p([(.18, -.95), (.2, -.35), (.7, -.2), (1.02, -.55), (.95, -.95)]); p.p([(-.5, .0), (-.55, .55), (.0, .95), (.55, .6), (.5, -.05), (.12, -.18)]); p.s([(-.3, .5), (0, .3), (.3, .45)], .08, v=0)
@sign
def s_sandstone(p):
    p.fill(-.75, .7, .75, .95); p.fill(-.6, .5, .6, .64); p.fill(-.42, -.6, .42, .5); [p.s([(x, -.5), (x, .42)], .08, v=0) for x in (-.21, 0, .21)]; p.fill(-.6, -.75, .6, -.62); p.fill(-.75, -.97, .75, -.8)
@sign
def s_scale(p):
    for x, y in ((0, .6), (-.5, .05), (.5, .05), (0, -.5)): p.p([(x - .46, y + .3)] + bez((x - .46, y + .3), (x - .5, y - .3), (x - .1, y - .4), (x, y - .55), 8) + bez((x, y - .55), (x + .1, y - .4), (x + .5, y - .3), (x + .46, y + .3), 8)); p.s([(x, y + .15), (x, y - .3)], .06, v=0)
@sign
def s_shakudo(p): p.d(0, 0, .95); p.p([(-.12, .42), (.12, .42), (.12, -.42), (-.12, -.42)], 0); [p.d(f * .5, 0, .19, 0) for f in (1, -1)]; [p.s(arc(0, 0, .74, a - .3, a + .3, 8), .08, v=0) for a in (math.pi / 2, -math.pi / 2)]; [p.d(*pol(.95, i * TAU / 4 + .785), .2) for i in range(4)]
@sign
def s_skin(p):
    p.p([(-.9, .75), (.05, .95), (.0, .1), (.1, -.9), (-.85, -.8)]); p.p([(.2, .92), (.92, .7), (.85, -.85), (.25, -.92), (.15, .1)]); [p.s([(-.14, y), (.36, y + .06)], .09) for y in (.7, .35, 0, -.35, -.7)]
@sign
def s_smoke(p):
    p.s(bez((-.1, -1), (.6, -.6), (-.7, -.2), (.0, .2), 14) + curl(-.08, .5, .32, .06, -math.pi / 2, .95, 22), .26, .1); p.s(bez((.4, -.7), (.9, -.3), (.2, .1), (.65, .5), 12) + curl(.52, .68, .2, .05, -.8, .8, 14), .15, .07)
@sign
def s_snow(p):
    for i in range(6): q = p.at(0, 0, i * TAU / 6); q.s([(0, .28), (0, .8)], .13); q.d(0, .92, .14); q.d(.0, .5, .13)
    h = ngon(6, .3); p.s(h + h[:1], .11)
@sign
def s_song(p):
    p.s([(-.35, -.6), (-.35, .75)], .13); p.s([(.6, -.4), (.6, .95)], .13); p.p([(-.42, .85), (.67, 1.05), (.67, .72), (-.42, .5)]); [p.at(x, y, .35).p(arc(0, 0, .3, 0, TAU, 20, .72)) for x, y in ((-.58, -.65), (.37, -.45))]
@sign
def s_soul_corpse(p):
    p.p([(-.35, 1.02), (.35, 1.02), (.65, .45), (.38, -1.02), (-.38, -1.02), (-.65, .45)]); q = p.at(0, .22, 0, .5); skull(q, 0); p.s([(-.15, -.55), (.15, -.55)], .08, v=0); p.s([(0, -.38), (0, -.82)], .08, v=0)
@sign
def s_soul(p):
    p.p(bez((-.55, .1), (-.55, .85), (.55, .85), (.55, .1)) + bez((.55, .1), (.55, -.5), (.1, -.55), (.35, -1.05)) + bez((.35, -1.05), (-.4, -.95), (-.55, -.5), (-.55, .1))); [p.d(x, .22, .13, 0) for x in (-.2, .2)]; p.o(0, 1.0, .28, .08, k=.3); [p.t([(f * .75, .1), (f * .95, .4), (f * .8, .75)], .13) for f in (1, -1)]
@sign
def s_sound(p): p.p([(-1, .25), (-.65, .25), (-.2, .7), (-.2, -.7), (-.65, -.25), (-1, -.25)]); [p.s(arc(-.2, 0, r, -.75, .75, 16), .13) for r in (.42, .75, 1.08)]
@sign
def s_spike(p): [p.p([(x - w, -.95), (x + sh, h), (x + w, -.95)]) for x, w, h, sh in ((0, .24, 1.05, 0), (-.45, .22, .5, -.12), (.45, .22, .6, .12), (-.82, .17, -.05, -.12), (.82, .17, .05, .12))]
@sign
def s_switching(p):
    for a in (0, math.pi): q = p.at(0, 0, a); q.s(arc(0, 0, .72, .35, math.pi - .25, 22), .2); q.p([(.4, .32), (1.05, .32), (.72, -.2)])
    p.star(0, 0, .3, 4, .4)
@sign
def s_tongue(p): p.p(arc(0, .55, .9, 0, TAU, 28, .42)); p.p(arc(0, .55, .62, 0, TAU, 26, .3), 0); p.p(bez((-.38, .55), (-.45, -.4), (-.3, -1.05), (.12, -1.05)) + bez((.12, -1.05), (.6, -1.0), (.35, -.1), (.38, .55))); p.s(bez((0, .45), (-.05, 0), (.05, -.4), (.1, -.75), 8), .08, v=0)
@sign
def s_tree(p): p.o(0, 0, .95, .15); p.o(.04, .02, .68, .09); p.o(.07, .03, .44, .09); p.d(.09, .04, .2); p.s([(.1, .05), (.75, -.55)], .07)
@sign
def s_stone(p): p.p([(-.65, -.95), (-.6, .55), (0, 1.0), (.6, .55), (.65, -.95)]); p.s([(0, .6), (0, -.6)], .1, v=0); p.s([(0, .45), (.28, .2), (0, -.02)], .1, v=0); p.s([(-.28, -.35), (0, -.1)], .1, v=0)
@sign
def s_vine(p):
    p.s(bez((-.75, -1), (.5, -.7), (-.7, .1), (.05, .35), 16) + curl(.12, .62, .3, .05, -math.pi / 2, 1.1, 24), .15, .09); [p.leaf(x, y, a, L, .2) for x, y, a, L in ((-.05, -.72, .2, .75), (-.25, -.18, 2.9, .7), (-.1, .25, 2.4, .62))]
@sign
def s_vortex(p): spiral_arm(p, 5, 1.05, .22, .5); p.d(0, 0, .17)
@sign
def s_wing(p):
    [p.t(bez((-.85, -.5 + .12 * i), (-.4, .2 + .16 * i), (.1 + .04 * i, .1 + .22 * i), (L, y), 12), .27) for i, (L, y) in enumerate(((.15, -.95), (.55, -.6), (.85, -.15), (1.0, .35), (.95, .9)))]; p.d(-.8, -.35, .17)
# canon books whose owner shares a magic with someone else
@sign
def s_magna(p):
    [p.at(0, -.05, a).s([(0, -1.05), (0, 1.05)], .17) for a in (.8, -.8)]; [p.d(*(pol(1.02, b)[0], pol(1.02, b)[1] - .05), .16) for b in (.77, 2.37, 3.91, 5.51)]; p.d(0, .1, .8, 0); skull(p.at(0, .05, 0, .95))


# ------------------------------------------------------------------ borders: an edge in every quarter, mirrored
def b_line(p, u, v): p.s([(0, v), (u, v), (u, 0)], .12)
def b_double(p, u, v): b_line(p, u, v); p.s([(0, v - .34), (u - .34, v - .34), (u - .34, 0)], .08)
def b_notch(p, u, v): p.s([(0, v), (u - 1.1, v), (u - 1.1, v - .55), (u - .55, v - .55), (u - .55, v - 1.1), (u, v - 1.1), (u, 0)], .12)
def b_scoop(p, u, v): p.s([(0, v)] + arc(u, v, 1.35, math.pi, math.pi * 1.5, 14) + [(u, 0)], .12)
def b_none(p, u, v): pass


def run(u, v, step):
    """Points along the quarter edge from the top middle round the corner to the side's middle: (x, y, outward angle)."""
    n = max(1, round(u / step))
    out = [(u * (i + .5) / n, v, 0) for i in range(n)]
    m = max(1, round(v / step))
    return out + [(u, v * (i + .5) / m, 1) for i in range(m)][::-1]


def b_zig(p, u, v):
    n, m = max(2, round(u / .42)), max(2, round(v / .42))
    p.s([(u * i / n, v - (.32 if i % 2 else 0)) for i in range(n + 1)] + [(u - (.32 if i % 2 else 0), v * i / m) for i in range(m - 1, -1, -1)], .12)
def b_dots(p, u, v): [p.d(x, y, .14) for x, y, _ in run(u, v, .62)]
def b_scallop(p, u, v):
    for x, y, k in run(u, v, .8): p.s(arc(x, y, .38, math.pi if k == 0 else math.pi / 2, TAU if k == 0 else math.pi * 1.5, 12), .11)
    b_line(p, u, v)
def b_key(p, u, v):
    for x, y, k in run(u, v, .95):
        q = p.at(x, y, 0 if k == 0 else -math.pi / 2); q.s([(-.47, 0), (-.47, -.5), (.2, -.5), (.2, -.2), (-.12, -.2)], .10); q.s([(-.47, 0), (.47, 0)], .10)
def b_thorn(p, u, v):
    b_line(p, u, v)
    for i, (x, y, k) in enumerate(run(u, v, .75)): q = p.at(x, y, 0 if k == 0 else -math.pi / 2, 1, 1 if i % 2 else -1); q.t([(0, 0), (.12, -.2), (.34, -.42)], .2); q.t([(0, 0), (-.1, .14), (-.26, .26)], .15)
def b_rope(p, u, v): [p.at(x, y, 0 if k == 0 else -math.pi / 2).s([(-.22, -.13), (.22, .13)], .17) for x, y, k in run(u, v, .36)]
def b_rivet(p, u, v): b_double(p, u, v); [p.d(x, y - (.17 if k == 0 else 0), .13) for x, y, k in run(u, v, 1.3) if k == 0]; [p.d(x - .17, y, .13) for x, y, k in run(u, v, 1.3) if k]
def b_wave(p, u, v): p.s([(x, v - .16 + .16 * math.cos(x * 7)) for x in np.linspace(0, u - .1, 60)] + [(u - .16 + .16 * math.cos(y * 7), y) for y in np.linspace(v - .1, 0, 70)], .12)
def b_crack(p, u, v):
    r = random.Random(3); p.s([(x, v - r.random() * .3) for x in np.linspace(0, u, 9)] + [(u - r.random() * .3, y) for y in np.linspace(v, 0, 11)], .11)


BORDER = {k[2:]: f for k, f in list(globals().items()) if k.startswith("b_")}


# ------------------------------------------------------------------ the ways a cover is laid out (the middle, radius 1.5, is the emblem's)
class Cover:
    def __init__(self, sh, magic, hw, hh, border, front):
        self.sh, self.f, self.hw, self.hh, self.front, self.magic = sh, SIGN[magic], hw, hh, front, magic
        self.r = random.Random(magic)
        q = Pen(sh, mirror=((1, 1), (-1, 1), (1, -1), (-1, -1)))
        BORDER[border](q, hw - .5, hh - .5)
        self.sunk = []
        self.one, self.four = Pen(sh), q
        self.two, self.tri, self.qua, self.qui, self.dark = [Pen(Layer(sh)) for _ in range(5)]      # the named owners' covers: up to four more colours, and dark lines over them
        self.halves = Pen(sh, mirror=((1, 1), (-1, 1)))
        self.i = .5 if border in ("line", "none", "crack") else .95      # how far the border reaches in

    def put(self, x, y, a=0.0, z=1.0, flip=1):
        self.f(Pen(self.sh, x, y, a, z, flip))

    def corners(self, z, turn=True, inset=0.0):
        x, y = self.hw - self.i - z - inset, self.hh - self.i - z - inset
        for sx, sy in ((1, 1), (-1, 1), (1, -1), (-1, -1)):
            self.put(sx * x, sy * y, (math.atan2(sy * 1.0, sx * 1.0) - math.pi / 2) if turn else 0, z, 1 if sx > 0 or turn else -1)

    def ring(self, r, w=.14): self.one.o(0, 0, r, w)


def l_star(c, n=8, z=.8, tips=True):
    """The signs stand round a pointed star like the petals of a rosette."""
    R = min(3.9, c.hw - .95)
    st = [pol(R if i % 2 == 0 else R * .70, math.pi / 2 + i * math.pi / n) for i in range(2 * n + 1)]
    c.one.s(st, .22); c.one.s([(x * .8, y * .8) for x, y in st], .11); c.ring(1.72, .15); c.sunk.append(1.65)
    for i in range(n):
        a = math.pi / 2 + (i + .5) * TAU / n
        q = c.one.at(*pol(R * .74, a), a - math.pi / 2)
        for f in (1, -1): q.at(0, 0, 0, 1, f).s([(.0, .0)] + bez((0, 0), (.55, .1), (.75, .75), (.3, .85), 10) + curl(.3, .62, .23, .05, math.pi / 2, .8, 12), .13, .08)
        q.t([(0, .1), (.05, .6), (0, 1.25)], .3)
    for i in range(n):                                     # a dart in every point of the star
        a = math.pi / 2 + i * TAU / n; q = c.one.at(*pol(R * .60, a), a - math.pi / 2); q.t([(0, -.35), (.02, .1), (0, R * .22)], .34)
    for y in (1, -1): c.put(0, y * (c.hh - c.i - z), 0 if y > 0 else math.pi, z)
    c.corners(z)


def l_rosette(c, n=8, z=.85, z2=.8):
    """Two turning rings of the sign, the outer one cut by the border; small signs in the corners."""
    R = min(3.0, c.hw - c.i - z - .15); c.ring(1.7, .13); c.sunk.append(1.63)
    for i in range(n): a = math.pi / 2 + i * TAU / n; c.put(*pol(R, a), a - math.pi / 2, z)
    c.ring(min(c.hw - c.i - .2, R + z + .22), .15); c.corners(z2, inset=-.1)


def l_vine(c, z=.62, n=5):
    """A winding stem all round, the sign blooming large in its bends; a bare middle."""
    z *= 1.45
    u, v = c.hw - c.i - z - .05, c.hh - c.i - z - .05
    side = [(u + .34 * math.sin(t * math.pi * 1.0 + .4), y) for t, y in zip(np.linspace(-3, 3, 90), np.linspace(-v, v, 90))]
    c.halves.s(side, .14)
    foot = [(x, v + .3 * math.sin(x * 2.1)) for x in np.linspace(-u, u, 50)]
    c.one.s(foot, .14); c.one.s([(x, -y) for x, y in foot], .14)
    m = max(2, round(v / (z * 1.35)))
    for sx in (1, -1):
        for i in range(-m + 1, m): c.put(sx * u, i * v / m, (.35 if i % 2 else -.35) * sx, z * (1 if i % 2 else .8), sx)
        for sy in (1, -1): c.put(sx * u, sy * v, math.atan2(sy, sx) - math.pi / 2, z * 1.12)
    k = max(1, round(u / (z * 1.5)))
    for sy in (1, -1):
        for i in range(-k + 1, k): c.put(i * u / k, sy * v, 0 if sy > 0 else math.pi, z * .9)


def l_crest(c, z=2.6, y=0.0, small=.75):
    """One great sign fills the board, the emblem sits on it in a sunk ring."""
    q = Pen(c.sh, 0, y, 0, z, fat=.62); c.f(q); c.one.d(0, 0, 1.62, 0); c.ring(1.62, .17); c.sunk.append(1.55)
    if small: c.corners(small)


def l_drift(c, k=9, z0=.5, z1=1.3, turn=.35):
    """Scattered like clouds over a bare board, never mirrored, big ones and small ones."""
    done = [(0, 0, 1.55)]
    zs = [z1, z1 * .9] + [z0 + (z1 * .75 - z0) * c.r.random() for _ in range(k - 2)]
    for z in sorted(zs, reverse=True):
        for _ in range(400):
            x, y = c.r.uniform(-1, 1) * (c.hw - c.i - z), c.r.uniform(-1, 1) * (c.hh - c.i - z)
            if all(math.hypot(x - a, y - b) > z + r + .12 for a, b, r in done):
                done.append((x, y, z)); c.put(x, y, c.r.uniform(-turn, turn), z, c.r.choice((1, -1))); break
    return done


def l_sky(c, k=10, z0=.4, z1=.95):
    """A drift whose signs are joined by fine lines, like a constellation."""
    d = l_drift(c, k, z0, z1, .3)
    pts = sorted(d[1:], key=lambda q: math.atan2(q[1], q[0]))
    for a, b in zip(pts, pts[1:] + pts[:1]):
        L = math.hypot(b[0] - a[0], b[1] - a[1]); f, g = (a[2] + .12) / L, 1 - (b[2] + .12) / L
        if g > f: c.one.s([(a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t) for t in (f, g)], .08)


def l_burst(c, n=56, z=.8, spokes=0):
    """Rays shooting from a ring to the border; the signs stand inside the ring or on its cardinal points."""
    r = c.r; R = 3.45
    for i in range(n):
        a = TAU * (i + .5) / n; co, si = pol(1, a); lim = min((c.hw - c.i - .15) / max(1e-6, abs(co)), (c.hh - c.i - .15) / max(1e-6, abs(si))); r1 = min(lim, (4.5 if i % 2 else 5.7) + r.random() * 1.7)
        if r1 > R + .45: c.one.s([(co * (R + .25), si * (R + .25)), (co * r1, si * r1)], .19, .06)
    c.ring(R, .18); c.sunk.append(R - .08); c.ring(1.55, .13); m = spokes or 8
    for i in range(m): a = math.pi / 2 + i * TAU / m; c.put(*pol(2.5, a), a - math.pi / 2, z)


def l_lattice(c, z=.55, step=1.75, bars=True):
    """An all-over diaper of small signs behind a sunk medallion."""
    u, v = c.hw - c.i - .1, c.hh - c.i - .1; dy = step * 1.02; j = 0; y = -math.floor(v / dy) * dy
    while y <= v - z * .7:
        x = -math.floor((u + step) / step) * step + (step / 2 if j % 2 else 0)
        while x <= u:
            if abs(x) <= u - z * .8 and abs(y) <= v - z * .7 and math.hypot(x, y) > 1.75 + z * .75: c.put(x, y, 0, z)
            x += step
        y += dy; j += 1
    c.ring(1.75, .17); c.ring(1.45, .09); c.sunk.append(1.68)


def l_column(c, z=.9, n=3):
    """A broad band runs down the board like a scroll, the signs in it one above the other; side panels stay plain."""
    b = 1.95; v = c.hh - c.i
    c.four.s([(b, 0), (b, v)], .15); c.four.s([(b + .3, 0), (b + .3, v)], .08)
    ys = [2.0 + z + .1 + i * (v - 2.0 - z * 2 - .2) / max(1, n - 1) for i in range(n)] if n > 1 else [(v + 1.75) / 2]
    for y in ys: c.put(0, y, 0, z); c.put(0, -y, math.pi, z)
    c.ring(1.75, .17); c.sunk.append(1.66)
    for sx in (1, -1):
        for sy in (1, -1): c.put(sx * (b + .35 + (c.hw - c.i - b - .35) / 2), sy * v * .55, 0, min(.72, (c.hw - c.i - b - .45) / 2), sx)
    c.four.s([(b + .3, v * .22), (c.hw - c.i, v * .22)], .09)


def l_panel(c, z=1.35):
    """A cusped window in a broad frame, large signs in its corners, small ones on the head and the foot."""
    u, v = c.hw - c.i - .25, c.hh - c.i - .25
    c.corners(z, inset=.0)
    c.four.s([(0, v - .75), (u - 2 * z - .35, v - .75)] + arc(u - .75, v - .75, 2 * z - .4, math.pi, 1.5 * math.pi, 18) + [(u - .75, 0)], .14)
    c.four.s(curl(u - 2 * z - .5, v - 1.25, .42, .08, math.pi / 2, .9, 20), .12); c.halves.s(arc(0, 0, 1.62, -.9, .9, 16), .10)


def l_surf(c, z=.95, rows=2):
    """Rows of the sign roll in from the head and the foot, smaller towards the middle."""
    for sy in (1, -1):
        y = c.hh - c.i - z
        for k in range(rows):
            zz = z * (1 - .28 * k); n = max(2, int((2 * (c.hw - c.i)) / (2.05 * zz))); w = 2 * (c.hw - c.i) / n
            for i in range(n): c.put(-c.hw + c.i + w * (i + .5), sy * y, 0, min(zz, w * .47))
            y -= zz + z * (1 - .28 * (k + 1)) + .15
            c.one.s([(-c.hw + c.i + .15, sy * (y + z * (1 - .28 * (k + 1)) + .05)), (c.hw - c.i - .15, sy * (y + z * (1 - .28 * (k + 1)) + .05))], .09)


# ------------------------------------------------------------------ great covers: one picture fills the board and the emblem is a part of it (level 1 raised; lo() = deeper)
def lo(c, pts):
    """A sunk field behind the picture."""
    c.sh.lo_d.polygon([c.sh.px(p) for p in pts], fill=255)


def rose(p, r=1.0):
    """A rose from above: five outer petals, a turning heart."""
    for i in range(5): p.d(*pol(.56 * r, math.pi / 2 + i * TAU / 5), .47 * r)
    p.o(0, 0, .60 * r, .10, 0)
    for i in range(5): a = math.pi / 2 + (i + .5) * TAU / 5; p.s([pol(.62 * r, a), pol(1.02 * r, a)], .11, v=0)
    p.s(curl(0, 0, .40 * r, .05 * r, .4, 1.7, 30), .12, v=0)


def thorn_vine(p, pts, w=.30, every=7, L=.62):
    p.s(pts, w)
    for i in range(3, len(pts) - 2, every):
        (ax, ay), (bx, by) = pts[i - 1], pts[i + 1]; a = math.atan2(by - ay, bx - ax); s = 1 if (i // every) % 2 else -1
        n = (math.cos(a + s * 1.25), math.sin(a + s * 1.25)); t = (math.cos(a), math.sin(a)); x, y = pts[i]
        p.p([(x - t[0] * .22, y - t[1] * .22), (x + t[0] * .22, y + t[1] * .22), (x + n[0] * L, y + n[1] * L)])


def l_great_briar(c):
    p = c.one
    lo(c, [pol(3.15, a) for a in np.linspace(0, TAU, 40)])
    for k in (0, math.pi):                                 # two canes wind round each other
        thorn_vine(p, [pol(2.62 + .36 * math.sin(4 * a + k), a) for a in np.linspace(0, TAU, 73)], .27, 9, .66)
    for sx in (1, -1):
        for sy in (1, -1):
            q = Pen(c.sh, sx * (c.hw - 1.98), sy * (c.hh - 2.05))
            thorn_vine(p, bez((sx * (c.hw - 1.95), sy * (c.hh - 2.2)), (sx * (c.hw - 1.35), sy * 3.3), (sx * (c.hw - 1.15), sy * 1.6), (sx * (c.hw - 1.2), sy * .1), 26), .24, 7, .5)
            for a in (.2, 1.9, 3.6): q.leaf(*pol(.8, a), a, 1.0, .34)
            q.d(0, 0, 1.22, 0); rose(q, 1.12)
    c.sunk.append(1.62)


def l_great_explosion(c):
    p, r = c.one, random.Random(4)
    ray = lambda n, a, b, t=0, j=.0: [pol((a if i % 2 == 0 else b) * (1 + r.uniform(-j, j)), t + math.pi / 2 + i * math.pi / n) for i in range(2 * n)]
    lo(c, ray(12, 5.0, 3.5, .13)); p.p(ray(12, 4.7, 2.9, 0, .06)); p.p(ray(12, 3.55, 2.45), 0); p.p(ray(12, 3.0, 2.15)); p.d(0, 0, 1.85, 0)
    for sx in (1, -1):
        for sy in (1, -1):
            for x, y, z, a in ((3.75, 5.15, .85, .5), (2.1, 5.75, .45, .1), (4.35, 3.75, .42, .9)): c.one.at(sx * x, sy * y, 0).star(0, 0, z, 4, .32, a)
    c.sunk.append(1.7)


def l_great_magma(c):
    p = c.one; v = c.hh - .55; u = c.hw - .6
    ridge = [(-u, -v), (-u, -4.0), (-3.6, -3.5), (-2.3, -2.2), (-1.55, -1.35), (1.55, -1.35), (2.4, -2.3), (3.5, -3.3), (u, -4.2), (u, -v)]
    p.p(ridge)
    for q, w in (([(0, -1.3), (.1, -2.4), (-.55, -3.4), (-.3, -4.6), (-1.0, -v)], .62), ([(.9, -1.35), (1.3, -2.6), (1.0, -3.6), (2.1, -v)], .42), ([(-1.1, -1.4), (-1.9, -3.0), (-2.7, -4.2), (-3.1, -v)], .40)):
        p.s(q, w, w * 1.5, 0); c.sh.low_s(q, w * .5, w)
    p.o(0, 0, 1.75, .20); c.sunk.append(1.66)
    for i, L in zip(range(-3, 4), (1.7, 2.3, 2.7, 3.2, 2.7, 2.3, 1.7)):       # the fountain over the emblem
        a = math.pi / 2 - i * .40; p.at(*pol(1.95, a), a - math.pi / 2).t([(0, 0), (.10 * i, L * .5), (.30 * i, L)], .62)
    for sx in (1, -1):
        for x, y, z in ((3.7, 4.7, .52), (4.1, 2.2, .40), (2.2, 5.6, .36), (4.3, .1, .30)): p.drop(sx * x, y, z)


def puff(p, x, y, z, a0=0.0):
    """A cloud's head with its curl."""
    p.d(x, y, z); p.s(curl(x, y, z * .62, z * .10, a0, 1.15, 26), .15, .10, 0)


def l_great_mist(c):
    p = c.one; u, v = c.hw - .15, c.hh - .1
    for sy in (1, -1):
        for y, k, z, o in ((4.1, 4, 1.32, 0), (5.7, 5, 1.12, .5)):
            for i in range(k + 1):
                x = -u + 2 * u * (i + (.0 if o == 0 else 0)) / k; yy = sy * (y + .35 * math.cos(i * 2.4 + o))
                p.d(x, yy, z + .17, 0); puff(p, x, yy, z, (math.pi if i % 2 else 0) + sy)
        p.p([(-c.hw, sy * v), (c.hw, sy * v), (c.hw, sy * 6.2), (-c.hw, sy * 6.2)])
    p.o(0, 0, 2.0, .24)
    for sx in (1, -1): p.s([(sx * 2.5, .45), (sx * 4.6, .45)], .24, .08); p.s([(sx * 2.4, -.15), (sx * 3.8, -.15)], .24, .08); p.s([(sx * 2.7, -.75), (sx * 4.9, -.75)], .24, .08)
    c.sunk.append(1.9)


def l_great_sand(c):
    p = c.one; u, v = c.hw - .55, c.hh - .55
    p.o(0, 0, 1.75, .22); c.sunk.append(1.66)
    for i in range(13):                                    # the sun of the desert
        a = i * math.pi / 12; L = 2.6 if i % 2 == 0 else 1.6; q = p.at(*pol(2.05, a), a - math.pi / 2)
        if i % 2 == 0: q.p([(-.32, 0), (.32, 0), (0, L)])
        else: q.s([(0, .1), (0, L)], .19)
    dune = lambda y, h, k: bez((-u, y), (-u * .4, y + h), (u * .1, y + h * k), (u, y - h * .3), 40)
    for y, h, k in ((-2.6, 1.7, -1.0), (-4.2, -1.3, 1.9)):
        top = dune(y, h, k); p.p([(-u, -v), *[(x, t + .22) for x, t in top], (u, -v)], 0); p.p([(-u, -v)] + top + [(u, -v)])
        for j in (1, 2): p.s([(x, t - .52 * j) for x, t in top if -u + .5 * j < x < u - .6 * j], .15, v=0)
    for sx in (1, -1): p.star(sx * 3.9, 5.2, .55, 4, .3); p.star(sx * 2.2, 5.75, .32, 4, .3)


def great_blade(p, L, w=.62, grip=1.7):
    p.p([(-w, 0), (-w * .92, L * .80), (0, L), (w * .92, L * .80), (w, 0)]); p.s([(0, .3), (0, L * .80)], .17, v=0)
    p.p([(-w * 2.6, -.05), (-w * 2.9, .42), (0, .16), (w * 2.9, .42), (w * 2.6, -.05), (0, -.42)]); p.p([(-.26, -.3), (.26, -.3), (.26, -grip), (-.26, -grip)]); p.d(0, -grip - .25, .42)
    for i in range(3): p.s([(-.26, -.65 - i * .38), (.26, -.50 - i * .38)], .11, v=0)


def l_great_sword(c):
    for f in (1, -1): great_blade(c.one.at(f * -2.75, -3.9, -f * .54), 9.7, .50, 1.2)
    p = c.one.at(0, -2.55)
    p.p([(-.98, 0), (-.98, 7.0), (0, 8.75), (.98, 7.0), (.98, 0)], 0); great_blade(p, 8.55, .80, 2.3)
    c.one.d(0, 0, 1.92, 0); c.ring(1.75, .24); c.sunk.append(1.64)


def l_great_shadow(c):
    p = c.one; v = c.hh; o = .42                          # the sewn edge covers the left of the board
    p.d(0, 0, 2.35); p.d(.0, .28, 1.98, 0); c.sunk.append(1.7)                  # an eclipse
    for sx in (1, -1):                                     # eyes in the dark
        for x, y, z in ((2.3, 4.7, 1.15), (3.95, 3.0, .62)):
            q = p.at(sx * (x - .25) + o, y, sx * .30, z, sx); q.p(bez((-1, -.15), (-.3, .55), (.5, .5), (1, .35), 12) + bez((1, .35), (.6, -.45), (-.4, -.5), (-1, -.15), 12)); q.p([(.0, .42), (.16, .02), (.0, -.38), (-.16, .02)], 0)
    for x, h, lean in ((-3.1, 3.7, -.10), (0, 2.8, 0), (3.1, 3.7, .10)):        # hands that rise from the foot
        q = p.at(x * .93 + o, -v + h - .9, -lean)
        q.p([(-.45, -h), (-.52, -.6), (-.85, .3), (.85, .3), (.52, -.6), (.45, -h)])
        for i, L in zip(range(4), (1.25, 1.7, 1.65, 1.2)): q.at(-.66 + i * .44, .15, .22 - i * .15).t([(0, 0), (0, L * .5), (.10 * (i - 1.5), L)], .46)
        q.p([(.45, -.55), (.85, .05), (1.55, .75), (1.42, .15), (.95, -.55), (.50, -1.0)])


def l_great_poison(c):
    p = c.one; c.sunk.append(1.68)
    body = [pol(2.55 + .16 * math.sin(6 * a), a) for a in np.linspace(math.pi * .72, math.pi * .72 + TAU * .90, 100)]
    n = len(body)                                          # a serpent round the emblem, its tail thin, its head over it
    for i, (x, y) in enumerate(body): p.d(x, y, .17 + .42 * min(1, i / n * 1.7))
    for i in range(18, n - 5, 6): x, y = body[i]; a = math.atan2(y, x); q = p.at(x, y, a - math.pi / 2); q.p([(-.20, 0), (0, .24), (.20, 0), (0, -.24)], 0)
    q = p.at(*body[-1], .12); q.p([(-.55, -.4), (-1.0, .55), (-.62, 1.5), (0, 1.95), (.62, 1.5), (1.0, .55), (.55, -.4)])
    for f in (1, -1): q.p([(f * .25, .75), (f * .68, 1.05), (f * .50, .60)], 0)
    q.s([(0, 1.9), (0, 2.45)], .16); q.s([(0, 2.4), (-.35, 2.85)], .13); q.s([(0, 2.4), (.35, 2.85)], .13)
    for x, y, z in ((3.9, 4.7, .62), (2.55, 5.45, .36), (4.35, 2.9, .32)):
        for sx in (1, -1): p.drop(sx * x, y - .3, z)
    skull(p.at(0, -4.55, 0, 1.30))
    for f in (1, -1): p.at(f * 3.1, -4.7, f * .5).p([(-1.05, .18), (1.05, .18), (1.05, -.18), (-1.05, -.18)]); [p.d(f * 3.1 + a * math.cos(f * .5) - b * math.sin(f * .5), -4.7 + a * math.sin(f * .5) + b * math.cos(f * .5), .29) for a in (-1.1, 1.1) for b in (-.2, .2)]


def l_great_sealing(c):
    p = c.one
    for sx in (1, -1):                                     # chains from the corners, a lock in the middle
        for sy in (1, -1):
            a = math.atan2(sy * (c.hh - .9), sx * (c.hw - .8)); q = p.at(0, 0, a)
            for i in range(5):
                x = 2.9 + i * 1.12
                if i % 2 == 0: q.at(x, 0).s([(-.42, .30), (.42, .30), (.62, 0), (.42, -.30), (-.42, -.30), (-.62, 0), (-.42, .30)], .24)
                else: q.s([(x - .62, 0), (x + .62, 0)], .30)
    p.o(0, 2.15, 1.42, .56, k=1.12)
    p.p([(-2.5, 2.05), (2.5, 2.05), (2.75, 1.7), (2.75, -2.2), (2.2, -2.75), (-2.2, -2.75), (-2.75, -2.2), (-2.75, 1.7)], 0)
    p.p([(-2.35, 1.95), (2.35, 1.95), (2.55, 1.65), (2.55, -2.1), (2.05, -2.6), (-2.05, -2.6), (-2.55, -2.1), (-2.55, 1.65)])
    p.d(0, 0, 1.80, 0); p.o(0, 0, 1.62, .13); c.sunk.append(1.56)
    for x in (-2.05, 2.05):
        for y in (1.45, -1.75): p.d(x, y, .22, 0)
    for y in (5.05, -5.05): p.at(0, y - .1).star(0, 0, .85, 4, .34)


def l_great_reinforcement(c):
    p = c.one
    sh = lambda z: [(-2.75 * z, 2.7 * z), (-1.3 * z, 2.75 * z), (0, 3.3 * z), (1.3 * z, 2.75 * z), (2.75 * z, 2.7 * z)] + bez((2.75 * z, 2.7 * z), (2.8 * z, -.6 * z), (1.8 * z, -2.4 * z), (0, -3.6 * z), 14) + bez((0, -3.6 * z), (-1.8 * z, -2.4 * z), (-2.8 * z, -.6 * z), (-2.75 * z, 2.7 * z), 14)
    lo(c, sh(1.0)); p.p(sh(1.12)); p.p(sh(.94), 0); lo(c, sh(.94)); p.s(sh(.80), .13)
    for x, y in ((-2.75, 2.75), (2.75, 2.75), (0, -3.55), (0, 3.35)): p.d(x, y, .30, 0); p.d(x, y, .20)
    p.d(0, 0, 1.75, 0); p.o(0, 0, 1.72, .20); c.sunk.append(1.62)
    for i, y in enumerate((4.2, 5.2)): p.p([(-1.9, y - .55), (0, y + .75), (1.9, y - .55), (1.9, y - 1.05), (0, y + .22), (-1.9, y - 1.05)])
    for sx in (1, -1):                                     # chevrons climb the sides
        for y in (-5.0, -3.9): p.at(sx * 3.35, y).p([(-1.0, -.45), (0, .45), (1.0, -.45), (1.0, .02), (0, .92), (-1.0, .02)])


def cube(p, r, w=.2):
    h = [pol(r, math.pi / 2 + i * TAU / 6) for i in range(6)]
    p.p(h); p.p([(0, 0), h[1], h[2], h[3]], 0)
    p.s([(0, 0), h[1]], w, v=0); p.s([(0, 0), h[5]], w, v=0); p.s([(0, 0), h[3]], w, v=0); p.s(h + h[:1], w)


def l_great_creation(c):
    p = c.one; R = 3.75; h = [pol(R, math.pi / 2 + i * TAU / 6) for i in range(6)]
    lo(c, [(0, 0), h[1], h[2], h[3]]); p.s(h + h[:1], .46)                      # a great cube, the emblem at its heart
    for i in (1, 3, 5): p.s([pol(1.8, math.pi / 2 + i * TAU / 6), h[i]], .40)
    top = [(0, 0), h[1], h[0], h[5]]; m = (sum(x for x, y in top) / 4, sum(y for x, y in top) / 4)
    p.p([(m[0] + (x - m[0]) * .74, m[1] + .12 + (y - m[1]) * .74) for x, y in top])
    for f in (1, -1):                                      # courses of bricks on the side faces
        for k in (.33, .66): p.s([(f * .35, -R * k * 1.0 - .02), (f * (R * .866 - .3), R * .5 - R * k - .1)], .14) if k > .5 else None
    for i in range(6): p.d(*h[i], .46); p.d(*h[i], .20, 0)
    p.d(0, 0, 1.85, 0); p.o(0, 0, 1.72, .20); c.sunk.append(1.62)
    for sx in (1, -1):
        for sy in (1, -1): cube(p.at(sx * (c.hw - 1.55), sy * (c.hh - 1.55)), .92, .15)
    for sy in (1, -1): p.star(0, sy * 5.2, .8, 4, .30)


def hub(c, r=1.74, w=.24, ring=True):
    """The bare round place of the emblem, with a ring."""
    c.one.d(0, 0, r + w * .5 + .14, 0)
    if ring: c.ring(r, w)
    c.sunk.append(r - w * .5 + .02)


def corners4(c, x, y):
    """Four pens, each the mirror image of the next."""
    return [Pen(c.sh, sx * x, sy * y, 0 if sy > 0 else math.pi, 1, sx if sy > 0 else -sx) for sx in (1, -1) for sy in (1, -1)]


def sides(c, x, y, a=0.0): return [Pen(c.sh, sx * x, y, sx * a, 1, sx) for sx in (1, -1)]


def l_great_mercury(c):
    p = c.one; p.s(arc(0, 3.95, 2.15, math.pi * 1.08, math.pi * 1.92, 30), .62); p.o(0, 0, 2.1, .62)
    for q in sides(c, 2.14, 3.75): q.s(bez((-.05, -.3), (.1, .4), (.0, .9), (-.35, 1.3), 10), .62, .15)
    p.s([(0, -2.2), (0, -5.5)], .62); p.s([(-1.5, -3.9), (1.5, -3.9)], .62)
    for x, y in ((0, -5.5), (-1.5, -3.9), (1.5, -3.9)): p.d(x, y, .52)
    for q in corners4(c, c.hw - 1.5, c.hh - 1.6): q.d(0, 0, .72); q.d(-.22, .22, .2, 0); q.d(-1.1, .35, .30); q.d(.1, -1.25, .36)
    c.sunk.append(1.72)


def l_great_wind(c):
    p = c.one; u = c.hw - .5
    for sy, f in ((1, 1), (-1, -1)):
        q = p.at(0, 0, 0 if sy > 0 else math.pi)
        for y, r, x1 in ((2.35, .95, 1.7), (3.9, .78, .2), (5.2, .55, 2.0)):
            q.s([(-u, y), (x1, y)], .10, .42); q.s(curl(x1, y + r, r, r * .22, -math.pi / 2, 1.15, 40), .42, .16)
        q.s([(-u + .9, 3.1), (-.6, 3.1)], .10, .22); q.s([(-u + .4, 4.6), (.0, 4.6)], .10, .22)
    hub(c)


def l_great_storm(c):
    p = c.one
    for x, y, z in ((-2.9, 3.0, 1.35), (-1.3, 4.1, 1.6), (.9, 4.3, 1.75), (2.9, 3.2, 1.4), (0, 2.8, 1.8)): p.d(x, y, z)
    p.p([(-3.9, 1.75), (3.9, 1.75), (3.6, 3), (-3.6, 3)])
    for x, y, r, a in ((-1.3, 4.0, .95, .3), (1.2, 4.2, 1.0, 2.2), (3.0, 3.0, .7, 1.0), (-3.0, 2.9, .7, 2.6)): p.s(curl(x, y, r, .15, a, 1.05, 26), .18, .10, 0)
    p.bolt(0, -4.15, 2.0)
    for q in sides(c, 3.0, -1.6): q.bolt(0, 0, 2.3)
    for x, y in ((-4.2, -4.2), (-2.1, -5.2), (2.1, -5.2), (4.2, -4.2), (-1.7, -3.0), (1.7, -3.0)): p.s([(x + .22, y + .7), (x - .22, y - .7)], .22, .10)
    hub(c, 1.72)


def peaks(p, u, y0, tops, snow=True):
    for x, h, w in tops:
        p.p([(x - w - .2, y0), (x, y0 + h + .35), (x + w + .2, y0)], 0); p.p([(x - w, y0), (x, y0 + h), (x + w, y0)])
        if snow: p.s([(x - w * .5, y0 + h * .55), (x - w * .2, y0 + h * .66), (x, y0 + h * .5), (x + w * .2, y0 + h * .66), (x + w * .5, y0 + h * .55)], .2, v=0)
        p.s([(x, y0 + h * .55), (x + w * .28, y0 + h * .22)], .14, v=0)


def l_great_earth(c):
    u, v = c.hw - .95, c.hh - .95
    peaks(c.one, u, -1.9, ((-2.55, 4.6, 1.75), (2.55, 4.6, 1.75), (0, 7.2, 2.7)))
    for k, (y, w) in enumerate(((-2.45, u), (-3.35, u * .86), (-4.25, u * .62), (-5.1, u * .34))):            # and the ground under them
        n = 6 - k; x = np.linspace(-w, w, n + 1); [c.one.p([(a + .09, y + .36), (b - .09, y + .36), (b - .22, y - .36), (a + .22, y - .36)]) for a, b in zip(x[:-1], x[1:])]
    hub(c, 1.78, .30)


def l_great_plant(c):
    p = c.one
    for i in range(12): a = math.pi / 2 + i * TAU / 12; p.leaf(*pol(1.9, a), a + (.35 if i % 2 else -.35), 2.15 if i % 2 else 1.7, .52)
    for q in corners4(c, c.hw - 1.0, c.hh - 1.0):
        q.s(bez((0, 0), (-1.2, -.1), (-2.0, -.6), (-2.7, -.1)), .18, .08); q.s(bez((0, 0), (-.1, -1.2), (-.6, -2.0), (-.1, -2.9)), .18, .08)
        for x, y, a in ((-.2, -.2, -2.36), (-1.3, -.25, -2.0), (-1.9, -.3, 2.4), (-.25, -1.3, -2.7), (-.3, -2.0, -.6)): q.leaf(x, y, a, 1.15, .30)
    hub(c)


def l_great_spatial(c):
    p = c.one
    for i, r in enumerate((6.1, 5.0, 4.05, 3.25)):         # a well of turning squares
        q = ngon(4, r * .92, math.pi / 4 + i * .26); p.s(q + q[:1], .30 - i * .02)
    for q in corners4(c, c.hw - 1.05, c.hh - 1.05): q.star(0, 0, .85, 4, .3)
    for y in (c.hh - 1.0, 1.0 - c.hh): p.d(0, y, .30)
    hub(c, 1.80, .36)


def l_great_mirror(c):
    p = c.one; p.o(0, .5, 3.05, .62, k=1.12); p.o(0, .5, 2.45, .13, k=1.12)
    for i in range(12): a = i * TAU / 12 + .26; p.d(3.05 * math.cos(a), .5 + 3.42 * math.sin(a), .42); p.d(3.05 * math.cos(a), .5 + 3.42 * math.sin(a), .17, 0)
    p.p([(-.45, -2.9), (.45, -2.9), (.36, -5.4), (-.36, -5.4)]); p.d(0, -5.6, .62); p.d(0, -5.6, .25, 0); p.p([(-1.1, -3.1), (1.1, -3.1), (.5, -3.9), (-.5, -3.9)])
    p.at(0, 4.6).star(0, 0, .9, 4, .32)
    for q in corners4(c, c.hw - 1.35, c.hh - 1.45): q.p([(-.6, .1), (.1, .8), (.75, -.1), (.0, -.9)]); q.s([(-.25, -.1), (.3, .3)], .13, v=0)
    c.sunk.append(1.66); c.one.d(0, 0, 1.85, 0)


def l_great_beast(c):
    p = c.one; p.p(bez((-2.9, -1.1), (-2.6, 2.6), (2.6, 2.6), (2.9, -1.1), 20) + bez((2.9, -1.1), (2.9, -3.0), (1.0, -2.6), (0, -2.5), 12) + bez((0, -2.5), (-1.0, -2.6), (-2.9, -3.0), (-2.9, -1.1), 12))
    for x, y, a, z in ((-3.35, 2.3, .5, .85), (-1.25, 3.75, .15, 1), (1.25, 3.75, -.15, 1), (3.35, 2.3, -.5, .85)):
        q = p.at(x, y, a, z); q.s([(0, -.35), (0, .35)], 1.55); q.t([(0, 1.0), (.0, 1.5), (0, 2.05)], .52)
    for x in (-2.4, -.8, .8, 2.4): p.t([(x + .55, -3.3), (x + .1, -4.4), (x - .45, -5.6)], .52)
    hub(c, 1.62, .18, False); c.sunk.append(1.68)


def l_great_blood(c):
    p = c.one; v = c.hh; w = c.hw / 3.5
    p.p([(-c.hw, v), (c.hw, v), (c.hw, v - 1.0), (-c.hw, v - 1.0)])
    for i, L in zip(range(-3, 4), (2.6, 1.3, 2.0, 1.1, 1.7, 2.3, 1.4)): p.s([(i * w, v - .9), (i * w, v - 1.0 - L)], w * .74, w * .52); p.d(i * w, v - 1.1 - L, w * .40)
    big = lambda z: bez((0, 3.7 * z), (.7 * z, 2.2 * z), (2.85 * z, 1.2 * z), (2.85 * z, -.5 * z), 16) + bez((2.85 * z, -.5 * z), (2.85 * z, -3.9 * z), (-2.85 * z, -3.9 * z), (-2.85 * z, -.5 * z), 24) + bez((-2.85 * z, -.5 * z), (-2.85 * z, 1.2 * z), (-.7 * z, 2.2 * z), (0, 3.7 * z), 16)
    p.p([(x, y) for x, y in big(1.12)], 0); p.p(big(1.0)); p.p(big(.84), 0); lo(c, big(.84)); p.s(arc(0, -.5, 2.0, -2.6, -1.5, 12), .24)
    p.o(0, -5.0, 1.0, .22, k=.35); p.o(0, -5.0, 2.3, .20, k=.35)
    for x in (-3.7, 3.7): p.drop(x, -3.4, .42)
    hub(c, 1.62, .18)


def l_great_copy(c):
    p = c.one
    def card(q, v=255): q.p([(-2.2, -3.1), (2.2, -3.1), (2.2, 3.1), (-2.2, 3.1)], 0); q.s([(-2.2, -3.1), (2.2, -3.1), (2.2, 3.1), (-2.2, 3.1), (-2.2, -3.1)], .40); q.s([(-1.72, -2.6), (1.72, -2.6), (1.72, 2.6), (-1.72, 2.6), (-1.72, -2.6)], .11)
    for x, y in ((1.45, 1.85), (.0, 0), (-1.45, -1.85)): card(p.at(x, y))
    for x, y in ((-2.9, 4.6), (2.9, -4.6)): p.star(x, y, 1.0, 4, .3); p.star(x * 1.25, y * .74, .45, 4, .3)
    hub(c, 1.68, .16)


def l_great_dream(c):
    p = c.one; p.d(-.35, .15, 3.25); p.d(.75, .75, 2.70, 0); p.d(0, 0, 1.9, 0)
    for x, y, z in ((3.0, 4.0, .85), (1.3, 5.2, .5), (3.75, 2.0, .42), (-3.6, 4.9, .55)): p.star(x, y, z, 5, .45)
    for x, y, z in ((-3.4, -4.6, 1.0), (-1.7, -4.0, 1.25), (.4, -4.3, 1.2), (2.3, -4.0, 1.2), (3.7, -4.7, .9)): p.d(x, y, z + .14, 0)
    for i, (x, y, z) in enumerate(((-3.4, -4.6, 1.0), (-1.7, -4.0, 1.25), (.4, -4.3, 1.2), (2.3, -4.0, 1.2), (3.7, -4.7, .9))): puff(p, x, y, z, i)
    p.p([(-4.2, -5.6), (4.4, -5.6), (4.4, -4.7), (-4.2, -4.7)]); c.sunk.append(1.68)


def l_great_steel(c):
    p = c.one
    for i in range(4):
        q = p.at(0, 0, i * math.pi / 2); L = (c.hh if i % 2 == 0 else c.hw) - .95
        q.p([(-1.55, 1.2), (0, L), (1.55, 1.2)]); q.s([(0, 1.6), (0, L - .7)], .13, v=0)
        d = p.at(0, 0, i * math.pi / 2 + math.pi / 4); d.p([(-.8, 1.4), (0, 3.6), (.8, 1.4)], 0); d.p([(-.62, 1.4), (0, 3.3), (.62, 1.4)])
    for q in corners4(c, c.hw - 1.5, c.hh - 1.7): q.p(ngon(6, .72)); q.d(0, 0, .30, 0)
    p.d(0, 0, 2.3); [p.d(*pol(2.02, i * TAU / 8 + .39), .17, 0) for i in range(8)]; hub(c, 1.62, .12, False); c.sunk.append(1.64)


def l_great_thread(c):
    p = c.one; p.s([(-3.0, -5.2), (3.1, 5.1)], .22, .62); q = p.at(3.0, 4.93, -.54); q.o(0, 0, .55, .28, k=1.7)
    loop = [(3.0, 5.0)] + bez((3.0, 5.0), (0, 6.3), (-4.6, 5.0), (-3.7, 2.2), 24) + bez((-3.7, 2.2), (-3.0, .4), (-2.8, -.9), (-2.2, -1.7), 14) + bez((-2.2, -1.7), (-.8, -3.6), (3.4, -3.0), (3.0, .3), 24) + bez((3.0, .3), (2.6, 3.2), (-1.8, 3.4), (-2.5, .9), 22)
    p.s(loop, .30, .2); p.s(bez((2.2, -2.0), (4.4, -3.6), (3.8, -5.6), (1.2, -5.2), 20) + bez((1.2, -5.2), (-.6, -4.8), (.4, -3.6), (1.3, -4.3), 14), .28, .12)
    hub(c, 1.72, .30); [p.s([pol(1.62, a), pol(1.98, a + .12)], .08, v=0) for a in np.linspace(0, TAU, 25)[:-1]]


def l_great_ash(c):
    p = c.one
    for i in range(8):                                     # charred leaves whirl up
        a = i * TAU / 8; q = p.at(*pol(3.15, a), a + .75); q.leaf(-.2, 0, 0, 2.4, .58); q.d(1.3, .42, .20, 0); q.d(.7, -.44, .16, 0)
    for x, y, z in ((-3.9, 5.0, .26), (3.6, 5.5, .20), (1.2, 5.7, .26), (-1.6, 5.4, .18), (4.3, 3.9, .2), (-4.3, 2.9, .18), (4.2, -4.9, .24), (-3.8, -5.3, .22), (0, -5.6, .20)): p.p(ngon(4, z * 1.5, .4, x, y))
    hub(c, 1.76, .30)


def l_great_cotton(c):
    p = c.one                                              # a sheep, for whom the emblem is the fleece
    for x in (-1.7, 1.7): p.s([(x, -2.6), (x, -5.1)], .85); p.s([(x - .42, -5.15), (x + .42, -5.15)], .22, v=0); p.p([(x - .55, -5.0), (x + .55, -5.0), (x + .62, -5.7), (x - .62, -5.7)])
    for i in range(12): a = i * TAU / 12; p.d(2.75 * math.cos(a), 2.55 * math.sin(a), 1.0)
    p.d(0, 0, 2.7)
    for i in range(12): a = (i + .5) * TAU / 12; p.s(curl(2.85 * math.cos(a), 2.65 * math.sin(a), .50, .1, a, .9, 14), .13, v=0)
    q = p.at(0, 4.0); q.d(0, -.1, 1.5, 0); q.p(bez((-1.0, .7), (-1.1, -1.6), (1.1, -1.6), (1.0, .7), 16)); q.d(0, .75, 1.05); [q.d(x, .95, .55) for x in (-.8, 0, .8)]
    for s in sides(c, 1.0, 4.1): s.leaf(.0, 0, -.35, 1.7, .40, False)
    for x in (-.42, .42): q.d(x, -.05, .17, 0)
    q.s([(-.2, -.75), (0, -.9), (.2, -.75)], .12, v=0); hub(c, 1.74, .16)


def l_great_recombination(c):
    for k, (sx, sy) in enumerate(((1, 1), (-1, 1), (-1, -1), (1, -1))):
        x0, x1, y0, y1 = .16, 3.75, .16, 4.35
        q = Pen(c.sh, 0, 0, 0 if sy > 0 else math.pi, 1, sx if sy > 0 else -sx); q.p([(x0, y0), (x1, y0), (x1, y1), (x0, y1)])
    p = c.one
    for x, y, on, sx in ((0, 3.2, 1, 1), (0, -3.2, -1, 1)): p.d(x + on * .55, y, .78, 0); p.d(x + on * .50, y, .60); p.p([(x - .3, y - .28), (x + .7, y - .28), (x + .7, y + .28), (x - .3, y + .28)]) if on > 0 else p.p([(x - .7, y - .28), (x + .3, y - .28), (x + .3, y + .28), (x - .7, y + .28)])
    for x, on in ((2.75, 1), (-2.75, -1)): p.d(x, on * .55, .78, 0); p.d(x, on * .50, .60); p.p([(x - .28, -.3 if on > 0 else -.7), (x + .28, -.3 if on > 0 else -.7), (x + .28, .7 if on > 0 else .3), (x - .28, .7 if on > 0 else .3)])
    for q in corners4(c, 2.2, 4.4): q.d(0, 0, .55, 0)
    hub(c, 1.76, .26)


def l_great_painting(c):
    p = c.one
    for f in (1, -1):                                      # two brushes behind the palette
        q = p.at(0, 0, f * .58); q.s([(0, -5.9), (0, 4.0)], .42, .30); q.p([(-.42, 3.6), (.42, 3.6), (.42, 4.5), (-.42, 4.5)]); q.t([(0, 4.5), (.1, 5.2), (-.15, 6.3)], 1.1)
    pts = [(3.35 * math.cos(a) * (1 - .10 * math.cos(a - 5.2)), 2.95 * math.sin(a)) for a in np.linspace(0, TAU, 50)]; p.p([(x * 1.07, y * 1.07) for x, y in pts], 0); p.p(pts)
    for a in (.25, .85, 1.5, 2.15, 2.8, 3.5): p.d(2.62 * math.cos(a), 2.36 * math.sin(a), .36, 0); p.d(2.62 * math.cos(a), 2.36 * math.sin(a), .19)
    p.d(1.9, -1.85, .42, 0); hub(c, 1.62, .14, False); c.sunk.append(1.66)


def l_great_dice(c):
    p = c.one; R = 3.25; k = .75
    box = lambda r, k: [(-r + k, -r), (r - k, -r), (r, -r + k), (r, r - k), (r - k, r), (-r + k, r), (-r, r - k), (-r, -r + k)]
    p.p(box(R, .8)); p.p(box(R - .34, .7), 0); p.p(box(R - .52, .62))
    for x in (-1.95, 1.95):
        for y in (-1.95, 1.95): p.d(x, y, .52, 0)
    for x, y, a, n in ((-3.1, 4.95, .3, 3), (3.1, -4.95, .3, 5), (3.2, 4.95, -.35, 2), (-3.2, -4.95, -.35, 4)):
        q = p.at(x, y, a); q.p(box(.98, .22))
        for dx, dy in {2: ((-.42, .42), (.42, -.42)), 3: ((-.5, .5), (0, 0), (.5, -.5)), 4: ((-.42, .42), (.42, .42), (-.42, -.42), (.42, -.42)), 5: ((-.5, .5), (.5, .5), (0, 0), (-.5, -.5), (.5, -.5))}[n]: q.d(dx, dy, .20, 0)
    hub(c, 1.60, .14, False); c.sunk.append(1.62)


def l_great_kotodama(c):
    p = c.one                                              # a wide open mouth, the emblem on its tongue, and the words that leave it
    lip = lambda z, k: bez((-3.9 * z, .9 * k), (-3.2 * z, 3.6 * k), (-1.2 * z, 4.1 * k), (0, 3.3 * k), 16) + bez((0, 3.3 * k), (1.2 * z, 4.1 * k), (3.2 * z, 3.6 * k), (3.9 * z, .9 * k), 16) + bez((3.9 * z, .9 * k), (3.4 * z, -4.7 * k), (-3.4 * z, -4.7 * k), (-3.9 * z, .9 * k), 30)
    p.p(lip(1, 1)); q = lip(.82, .80); p.p(q, 0); lo(c, q)
    for i in range(-3, 4): x = i * .80; p.p([(x - .36, 2.62), (x + .36, 2.62), (x + .30, 1.95 - (.45 if abs(i) == 2 else 0)), (x, 1.80 - (.55 if abs(i) == 2 else 0)), (x - .30, 1.95 - (.45 if abs(i) == 2 else 0))])
    for i in range(-2, 3): x = i * .72; p.p([(x - .32, -2.35), (x + .32, -2.35), (x + .26, -1.95), (x - .26, -1.95)])
    for f in (1, -1):
        q = p.at(0, 0, 0, 1, f); q.s([(1.4, 4.7), (2.1, 5.6)], .30, .12); q.s([(2.8, 4.3), (3.9, 5.1)], .30, .12); q.s([(1.4, -3.9), (2.1, -4.9)], .30, .12); q.s([(2.8, -3.4), (3.9, -4.4)], .30, .12)
    p.s([(0, 4.6), (0, 5.8)], .30, .12); p.s([(0, -3.9), (0, -5.2)], .30, .12); hub(c, 1.62, .22)


def l_great_game(c):
    p = c.one; u, v = c.hw - 1.15, c.hh - 1.15; n = 8; w = 2 * u / n
    for sy in (1, -1):
        for i in range(n):
            for j in range(3):
                if (i + j) % 2 == (0 if sy > 0 else 1): x, y = -u + i * w, sy * v - (j + (1 if sy > 0 else 0)) * w * (1 if sy > 0 else -1); p.p([(x, y), (x + w, y), (x + w, y + w), (x, y + w)])
    p.d(0, 0, 2.55, 0)
    p.p([(-2.75, 1.6), (2.75, 1.6), (2.75, v + .1), (-2.75, v + .1)], 0)
    p.o(0, 0, 2.35, .30)
    for i in range(12): p.d(*pol(2.35, i * TAU / 12), .30)
    q = p.at(0, 3.55); q.p([(-1.75, -1.0), (1.75, -1.0), (2.0, 1.1), (.95, .15), (0, 1.6), (-.95, .15), (-2.0, 1.1)], 0); q = p.at(0, 3.5, 0, .88); q.p([(-1.75, -.9), (1.75, -.9), (2.0, 1.1), (.95, .15), (0, 1.6), (-.95, .15), (-2.0, 1.1)]); [q.d(x, y, .30) for x, y in ((-2.0, 1.2), (0, 1.75), (2.0, 1.2))]
    hub(c, 1.72, .16)


def l_great_eyeball(c):
    p = c.one; e = lambda z, h: bez((-4.5 * z, 0), (-2.2 * z, h), (2.2 * z, h), (4.5 * z, 0), 26) + bez((4.5 * z, 0), (2.2 * z, -h), (-2.2 * z, -h), (-4.5 * z, 0), 26)
    for i in range(9): a = math.pi / 2 + (i - 4) * .28; [p.t([(x * .9, y * .85), (x * 1.15, y * 1.12), (x * 1.32 + .1 * i - .4, y * 1.34)], .40) for x, y in ((3.3 * math.cos(a) * 1.15, 3.35 * math.sin(a)), (3.3 * math.cos(a) * 1.15, -3.35 * math.sin(a)))]
    p.p(e(1.0, 4.5)); p.p(e(.92, 3.85), 0); p.d(0, 0, 2.85)
    for i in range(24): a = i * TAU / 24; p.s([pol(2.05, a), pol(2.65, a)], .11, v=0)
    for s in sides(c, 3.0, 0): s.s([(.2, .35), (.6, .15), (.95, .3)], .11); s.s([(.2, -.3), (.55, -.2), (.9, -.4)], .11)
    for q in corners4(c, c.hw - 1.25, c.hh - 1.15): q.d(0, 0, .72); q.d(-.12, -.12, .36, 0); q.d(-.15, -.15, .16)
    hub(c, 1.72, .14, False); c.sunk.append(1.76)


def l_great_curse(c):
    p = c.one; p.p([(-1.9, 2.0), (1.9, 2.0), (2.35, -2.3), (-2.35, -2.3)])         # a doll of straw, nailed down
    p.d(0, 3.55, 1.65)
    for q in sides(c, 0, 0): q.s([(1.7, 1.3), (4.0, 2.0)], 1.0, .75); q.s([(1.1, -2.2), (1.5, -4.9)], 1.15, .9); q.s([(3.35, 1.35), (3.15, 2.2)], .14, v=0); q.s([(.85, -4.25), (1.95, -4.05)], .14, v=0); q.at(4.1, 2.05, .9).t([(0, 1.9), (0, .9), (0, -.6)], .34); q.at(4.1, 2.05, .9).s([(-.42, 1.9), (.42, 1.9)], .28)
    for x in (-.6, .6): p.s([(x - .25, 3.95), (x + .25, 3.45)], .16, v=0); p.s([(x + .25, 3.95), (x - .25, 3.45)], .16, v=0)
    p.s([(-.8, 2.85), (.8, 2.85)], .13, v=0); [p.s([(x, 3.02), (x, 2.68)], .10, v=0) for x in (-.6, -.2, .2, .6)]
    p.s([(-2.0, 1.75), (2.0, 1.75)], .16, v=0); hub(c, 1.62, .16)


def l_great_curse_warding(c):
    p = c.one; u = c.hw - 1.0
    p.p([(-2.15, 4.2), (2.15, 4.2), (2.15, -5.5), (0, -4.8), (-2.15, -5.5)]); p.p([(-1.85, 3.9), (1.85, 3.9), (1.85, -4.95), (0, -4.35), (-1.85, -4.95)], 0); lo(c, [(-1.85, 3.9), (1.85, 3.9), (1.85, -4.95), (0, -4.35), (-1.85, -4.95)])
    for y in (2.9, -2.6): p.s([(-1.1, y), (1.1, y)], .30); p.s([(-.6, y - .6), (.6, y - .6)], .30); p.s([(0, y + .5), (0, y - 1.2)], .30)
    p.s([(x, 5.0 - .25 * math.cos(x * .6)) for x in np.linspace(-u, u, 40)], .95); [p.s([(x - .25, 4.45), (x + .25, 5.2)], .13, v=0) for x in np.arange(-u, u, .62)]
    for q in sides(c, 3.35, 4.1): q.p([(-.45, 0), (.45, 0), (.45, -1.2), (.95, -1.2), (.95, -2.5), (.45, -2.5), (.45, -3.8), (-.45, -3.8), (-.45, -2.2), (.05, -2.2), (.05, -1.5), (-.45, -1.5)])
    hub(c, 1.72, .22)


def l_great_demon_light(c):
    p = c.one
    for i in range(16): a = math.pi / 2 + i * TAU / 16; q = p.at(*pol(2.45, a), a - math.pi / 2); L = (2.0 if i % 8 == 4 else 2.9 if i % 4 == 0 else 1.7 if i % 2 == 0 else 1.0); q.p([(-.42, 0), (.42, 0), (0, L)]) if 1 < i < 15 or i > 20 else None
    p.d(0, 0, 2.55)
    for q in sides(c, 0, 0): q.p(bez((.9, 2.0), (2.4, 2.4), (3.4, 3.6), (2.7, 5.9), 16) + bez((2.7, 5.9), (2.3, 4.4), (1.3, 3.6), (.1, 3.3), 16)); [q.s([(1.2 + k * .5, 2.35 + k * .52), (.95 + k * .62, 3.15 + k * .42)], .11, v=0) for k in (0, 1, 2)]
    [p.d(*pol(2.16, i * TAU / 12), .13, 0) for i in range(12)]; hub(c, 1.72, .14, False); c.sunk.append(1.72)


def l_great_demon_water(c):
    p = c.one
    for i, (a, L) in enumerate(((.55, 1), (1.18, 1.1), (1.96, 1.1), (2.59, 1), (3.69, 1), (4.32, 1.1), (5.10, 1.1), (5.73, 1))):
        s = 1 if math.cos(a) > 0 else -1; s *= 1 if math.sin(a) > 0 else -1; q = p.at(*pol(1.75, a), a - math.pi / 2, 1, s)
        arm = bez((0, 0), (.4, 1.5 * L), (-1.0, 2.2 * L), (-.1, 3.3 * L), 22) + curl(.38, 3.3 * L, .50, .12, math.pi, -1.0, 18); q.s(arm, .95, .24)
        for k in range(3, 20, 4): x, y = arm[k]; q.d(x + .12, y, .17 - k * .003, 0)
    hub(c, 1.80, .34)


def l_great_fungus(c):
    p = c.one; cap = bez((-4.1, 1.6), (-3.9, 6.0), (3.9, 6.0), (4.1, 1.6), 30); p.p(cap + bez((4.1, 1.6), (2.0, 2.6), (-2.0, 2.6), (-4.1, 1.6), 20))
    for x, y, z in ((0, 4.05, .72), (-2.1, 3.45, .55), (2.1, 3.45, .55), (-1.05, 2.75, .28), (1.1, 2.75, .28), (-3.2, 2.35, .30), (3.2, 2.35, .30)): p.d(x, y, z, 0)
    p.p([(-1.7, 2.6), (1.7, 2.6), (1.8, .5), (-1.8, .5)]); p.p(bez((-1.7, 1.9), (-1.9, -1.0), (-2.2, -2.6), (-2.9, -4.4), 14) + bez((2.9, -4.4), (2.2, -2.6), (1.9, -1.0), (1.7, 1.9), 14)); p.s([(-c.hw + 1.1, -4.7), (c.hw - 1.1, -4.7)], .34)
    for q in sides(c, 3.65, -4.6): q.p([(-.28, 0), (.28, 0), (.2, 1.3), (-.2, 1.3)]); q.p(bez((-1.0, 1.2), (-.9, 2.5), (.9, 2.5), (1.0, 1.2), 14)); q.d(-.2, 1.8, .17, 0)
    hub(c, 1.72, .16)


def l_great_food(c):
    p = c.one; p.o(0, 0, 2.75, .34); p.o(0, 0, 2.25, .14); hub(c, 1.72, .14)
    q = p.at(-3.75, 0); [q.s([(x, 1.5), (x, 3.3)], .24) for x in (-.48, 0, .48)]; q.p([(-.62, 1.7), (.62, 1.7), (.30, .7), (-.30, .7)]); q.s([(0, .8), (0, -3.4)], .36, .55)
    q = p.at(3.75, 0); q.p([(-.32, .4), (-.32, 3.6), (.35, 2.7), (.48, .4)]); q.s([(0, .3), (0, -3.4)], .36, .55)
    for x in (-1.5, 0, 1.5): p.s([(x + .30 * math.sin(t * 5), 3.45 + t * 1.9) for t in np.linspace(0, 1, 22)], .32, .10)
    p.p([(-2.7, -4.0), (2.7, -4.0), (2.2, -5.4), (-2.2, -5.4)]); p.s([(-3.2, -3.9), (3.2, -3.9)], .32); p.s([(-1.6, -4.7), (1.6, -4.7)], .13, v=0)


def l_great_bronze(c):
    p = c.one
    p.p(bez((0, 4.6), (2.2, 4.6), (2.3, 2.6), (2.6, .4), 18) + bez((2.6, .4), (2.8, -1.6), (3.3, -2.3), (4.0, -3.1), 12) + bez((-4.0, -3.1), (-3.3, -2.3), (-2.8, -1.6), (-2.6, .4), 12) + bez((-2.6, .4), (-2.3, 2.6), (-2.2, 4.6), (0, 4.6), 18))
    p.o(0, 4.95, .55, .34); p.p([(-4.1, -3.2), (4.1, -3.2), (4.1, -3.75), (-4.1, -3.75)]); p.d(0, -4.35, .80); p.s([(-1.7, 3.0), (1.7, 3.0)], .15, v=0); p.s([(-1.85, 2.55), (1.85, 2.55)], .15, v=0); p.s([(-3.0, -2.3), (3.0, -2.3)], .15, v=0)
    for q in sides(c, 0, 0): q.s(arc(1.9, 3.7, 1.5, -.5, .8, 12), .24); q.s(arc(1.9, 3.7, 2.25, -.45, .7, 12), .24)
    hub(c, 1.72, .16)


def l_great_iron(c):
    p = c.one
    for f in (1, -1):
        q = p.at(0, .6, f * .62); q.s([(0, -3.0), (0, 4.2)], .46); q.p([(-1.45, 3.7), (1.45, 3.7), (1.45, 5.1), (-1.45, 5.1)], 0); q.p([(-1.3, 3.8), (1.0, 3.8), (1.5, 4.4), (1.0, 5.0), (-1.3, 5.0)])
    a = [(-3.9, -2.6), (3.0, -2.6), (3.0, -3.5), (1.4, -3.9), (1.2, -4.6), (2.3, -5.0), (2.3, -5.6), (-2.3, -5.6), (-2.3, -5.0), (-1.2, -4.6), (-1.4, -3.9), (-2.6, -3.5)]
    p.p([(x * 1.06, y + (.16 if y > -3 else -.05)) for x, y in a], 0); p.p(a); p.s([(-2.6, -3.05), (2.6, -3.05)], .13, v=0)
    for q in sides(c, 3.4, .1): q.star(0, 0, .62, 4, .3)
    hub(c, 1.78, .32)


def l_great_black_oil(c):
    p = c.one; v = c.hh; xs = np.linspace(-c.hw, c.hw, 9); L = (3.6, 2.2, 4.4, 1.9, 2.5, 1.8, 4.1, 2.4, 3.3)
    p.p([(-c.hw, v), (c.hw, v), (c.hw, v - 1.5), (-c.hw, v - 1.5)])
    for x, l in zip(xs, L): p.s([(x, v - 1.2), (x, v - l)], 1.35, .78); p.d(x, v - l, .52)
    for x, l in zip(xs[1:-1:2], L[1:-1:2]): p.s([(x - .15, v - .8), (x - .15, v - l + .2)], .13, v=0)
    for r, w in ((4.4, .9), ): p.p([(r * math.cos(a), -5.0 + w * math.sin(a)) for a in np.linspace(0, TAU, 40)])
    for x, h in ((-2.9, 1.3), (-1.5, 1.8), (0, 2.1), (1.5, 1.8), (2.9, 1.3)): p.at(x, -4.8, -x * .13).t([(0, -.3), (0, h * .4), (0, h)], .95); p.d(x * 1.25, -4.5 + h, .22)
    p.o(0, -5.0, 2.4, .13, 0, .18); hub(c, 1.74, .26)


def l_great_glass(c):
    p, r = c.one, random.Random(12); n = 13; A = sorted(i * TAU / n + r.uniform(-.13, .13) for i in range(n)); u, v = c.hw - .95, c.hh - .95
    edge = lambda a, k=1.0: (lambda t: (math.cos(a) * t * k, math.sin(a) * t * k))(min(u / max(1e-6, abs(math.cos(a))), v / max(1e-6, abs(math.sin(a)))))
    for i in range(n):
        a, b = A[i], A[(i + 1) % n] + (TAU if i == n - 1 else 0); g = .045; k = r.uniform(.52, .72); ia, ib = pol(2.15, a + g), pol(2.15, b - g); ma, mb = edge(a + g * .7, k), edge(b - g * .7, k * r.uniform(.9, 1.1))
        if i % 3 != 1: p.p([ia, ma, mb, ib])
        else: p.s([ia, ma, mb, ib, ia], .15)
        oa, ob = edge(a + g * .5), edge(b - g * .5); ma, mb = [(x * 1.07, y * 1.07) for x, y in (ma, mb)]
        if i % 3 != 2: p.s([ma, oa], .14); p.s([mb, ob], .14) if i % 2 else p.p([ma, oa, mb])
    hub(c, 1.76, .16)


def l_great_ice_wedge(c):
    p = c.one
    for i in range(8):
        a = math.pi / 2 + i * TAU / 8; L = 4.0 if i % 4 == 0 else 2.75 if i % 2 == 0 else 3.0; q = p.at(*pol(2.05, a), a - math.pi / 2)
        q.p([(-.72, .55), (0, 0), (.72, .55), (0, L)]); q.p([(.10, .45), (.52, .68), (.10, L * .72)], 0)
        if i % 2 == 0 and i % 4 == 0: [q.p([(f * .75, .9), (f * 1.35, 1.1), (f * .85, 2.4)]) for f in (1, -1)]
    for q in corners4(c, c.hw - 1.15, c.hh - 1.0): [q.p([(x - .32, .3), (x + .32, .3), (x, -h)]) for x, h in ((.35, 2.6), (-.45, 1.7), (-1.2, 1.0))]
    hub(c)


def l_great_legion(c):
    p = c.one
    for f in (1, -1): q = p.at(0, -.4, f * .56); q.s([(0, -5.6), (0, 4.9)], .30); q.p([(-.52, 4.6), (0, 4.2), (.52, 4.6), (0, 6.4)])
    out = bez((-2.7, -2.4), (-3.1, 3.4), (-1.3, 3.9), (0, 3.9), 18) + bez((0, 3.9), (1.3, 3.9), (3.1, 3.4), (2.7, -2.4), 18) + [(1.1, -3.7), (.75, -1.9), (-.75, -1.9), (-1.1, -3.7)]
    p.p([(x * 1.07, y * 1.05) for x, y in out], 0); p.p(out)
    fan = [pol(3.0 + 2.1, a) for a in np.linspace(math.pi * .80, math.pi * .20, 22)]; p.p([(x * .62, y * 1.10 + .15) for x, y in fan] + [pol(3.7, a) for a in np.linspace(math.pi * .28, math.pi * .72, 14)]); [p.s([(x * .62 * .86, y * .95), (x * .62, y * 1.10)], .12, v=0) for x, y in fan[2:-2:3]]
    for x in (-2.15, 2.15): [p.d(x * (1 + .04 * k), 1.4 - k * 1.3, .15, 0) for k in range(3)]
    hub(c, 1.64, .14)


def l_great_air(c):
    p = c.one
    for i in range(3):
        a = math.pi / 2 + i * TAU / 3; q = [pol(r, b) for r, b in zip(np.linspace(2.2, 4.1, 26), np.linspace(a - 2.0, a + .10, 26))]
        p.s(q, .95, .62); x, y = pol(3.15, a + .12); p.s(curl(x, y, .95, .22, a + .05, 1.25, 40), .62, .22)
    for q in corners4(c, c.hw - 1.2, c.hh - 1.0): q.d(0, 0, .20); q.d(-.6, .0, .13); q.d(0, -.6, .13)
    hub(c, 1.76, .36)


def braid(p, x, y0, y1, w=.62):
    n = int((y0 - y1) / .82)
    for i in range(n):
        y = y0 - i * .82
        for f in (1, -1): p.at(x, y, 0, 1, f).p([(0, -.75), (w * 1.15, .10), (w * .95, .62), (0, -.18)])


def l_great_hair(c):
    p = c.one; o = .35
    for x in (-2.95 + o, 3.05 + o * .3): braid(p, x, 4.0, -4.1, .80); p.s([(x - .6, -4.5), (x + .6, -4.5)], .34); [p.t([(x + d, -4.6), (x + d * 1.6, -5.2), (x + d * 1.2, -5.9)], .34) for d in (-.35, 0, .35)]
    q = p.at(.2, 4.75); [q.at(0, 0, 0, 1, f).p([(.2, .2), (2.3, 1.15), (2.0, 0), (2.3, -1.0), (.2, -.2)]) for f in (1, -1)]; q.d(0, 0, .52, 0); q.d(0, 0, .40)
    for f in (1, -1): q.at(0, 0, 0, 1, f).p([(.1, -.3), (1.15, -2.0), (.65, -1.95), (.35, -2.35), (-.05, -.5)])
    p.p([(-1.6, -3.1), (1.9, -3.1), (1.9, -3.8), (-1.6, -3.8)]); [p.s([(x, -3.7), (x, -5.2)], .20) for x in np.arange(-1.45, 1.9, .46)]
    hub(c, 1.72, .24)


def prism(p, h, w):
    p.p([(-w, 0), (-w, h * .74), (0, h), (w, h * .74), (w, 0)]); p.p([(w * .16, .1), (w * .16, h * .82), (w * .74, h * .68), (w * .74, .1)], 0)


def l_great_mineral(c):
    p = c.one                                              # a split stone, its heart full of crystals
    rim = [(z * 4.1 * math.cos(a), z * 4.75 * math.sin(a)) for a, z in zip(np.linspace(0, TAU, 15), (1, .95, 1.03, .96, 1.02, .97, 1, .95, 1.04, .97, 1.01, .95, 1.02, .97, 1))]
    p.p(rim); q = [(x * .82, y * .84) for x, y in rim]; p.p(q, 0); lo(c, q); q = [(x * .74, y * .77) for x, y in rim]; p.s(q, .14)
    for i in range(18):
        a = i * TAU / 18; L = 1.05 if i % 2 else 1.55; x, y = 3.05 * math.cos(a), 3.6 * math.sin(a); g = p.at(x, y, math.atan2(-y, -x) - math.pi / 2)
        g.p([(-.34, -.1), (-.34, L * .55), (0, L * .95), (.34, L * .55), (.34, -.1)]); g.s([(.05, 0), (.05, L * .6)], .10, v=0)
    for q in corners4(c, c.hw - 1.3, c.hh - 1.3): h = [(-.62, .25), (-.32, .6), (.32, .6), (.62, .25), (0, -.65)]; q.p(h); q.s([(-.62, .22), (.62, .22)], .11, v=0)
    hub(c, 1.66, .22)


def l_great_mucus(c):
    p = c.one; p.d(.35, 0, 3.1); p.d(.35, 0, 2.78, 0)       # a snail, the emblem in its shell
    p.s(curl(.2, 0, 2.85, 2.05, -.2, 1.35, 70), .34, .30); [p.s([pol(2.1, a), pol(2.85, a)], .13) for a in np.linspace(.3, 5.9, 15)]
    p.p(bez((-4.0, .8), (-4.4, -2.0), (-3.4, -3.6), (-1.5, -3.6), 16) + [(4.3, -3.6)] + bez((4.3, -3.6), (3.0, -3.0), (2.0, -2.6), (1.0, -2.95), 10) + bez((1.0, -2.95), (-1.6, -3.1), (-2.7, -1.6), (-2.7, .6), 14))
    p.d(-3.4, .9, .82); [p.s([(x0, 1.4), (x1, 3.0)], .20) for x0, x1 in ((-3.7, -4.1), (-3.1, -2.95))]; [p.d(x, 3.1, .30) for x in (-4.1, -2.95)]; p.d(-3.65, 1.0, .16, 0)
    for x, l in ((-3.0, .7), (-1.4, 1.3), (.2, .8), (1.7, 1.5), (3.2, .6)): p.s([(x, -3.5), (x, -3.7 - l)], .50, .30); p.d(x, -3.75 - l, .27)
    for x, y, z in ((3.7, 4.7, .5), (2.4, 5.3, .28), (-.3, 4.9, .34), (-2.0, 5.2, .22)): p.o(x, y, z, .16)
    hub(c, 1.70, .16)


def l_great_mud(c):
    p = c.one                                              # a golem that carries the emblem in its chest
    p.p([(-2.9, 2.7), (2.9, 2.7), (3.3, 1.2), (2.4, -2.7), (-2.4, -2.7), (-3.3, 1.2)]); p.p([(-1.35, 3.0), (1.35, 3.0), (1.55, 5.1), (.7, 5.7), (-.9, 5.6), (-1.55, 5.0)])
    for x in (-.65, .65): p.p([(x - .34, 4.05), (x + .34, 4.05), (x + .28, 4.55), (x - .28, 4.55)], 0)
    p.s([(-.6, 3.5), (.6, 3.5)], .16, v=0)
    for q in sides(c, 0, 0): q.p([(3.15, 2.4), (4.35, 1.9), (4.4, -.2), (3.5, -.4)]); q.p([(3.3, -.7), (4.5, -.5), (4.5, -2.6), (3.9, -3.2), (3.1, -2.6)]); q.p([(.4, -3.0), (2.3, -3.0), (2.6, -5.6), (.5, -5.6)]); q.s([(2.7, .8), (2.1, -.4), (2.5, -1.5)], .13, v=0); q.s([(1.0, 2.6), (1.5, 2.0)], .13, v=0); q.s([(1.0, -5.5), (1.0, -5.0)], .13, v=0); q.s([(1.7, -5.5), (1.7, -5.0)], .13, v=0)
    hub(c, 1.72, .18)


def l_great_permeation(c):
    p = c.one; u, v = c.hw - 1.05, c.hh - 1.05; w = 2 * u / 4; h = .92; j = 0; y = -v
    while y < v - .3:
        for i in range(-1, 5):
            x0, x1 = max(-u, -u + i * w + (w / 2 if j % 2 else 0)) + .07, min(u, -u + (i + 1) * w + (w / 2 if j % 2 else 0)) - .07
            if x1 - x0 > .35: p.p([(x0, y + .07), (x1, y + .07), (x1, min(v, y + h) - .07), (x0, min(v, y + h) - .07)])
        y += h; j += 1
    p.d(0, 0, 3.15, 0); p.o(0, 0, 2.85, .20); p.o(0, 0, 2.35, .24)
    p.p([(-.95, -v - .1), (.95, -v - .1), (.95, -2.0), (-.95, -2.0)], 0); p.p([(-.55, -v), (.55, -v), (.55, -1.9), (-.55, -1.9)]); p.p([(-.95, 1.9), (.95, 1.9), (.95, 3.1), (1.95, 3.1), (0, v + .15), (-1.95, 3.1), (-.95, 3.1)], 0); p.p([(-.55, 1.8), (.55, 1.8), (.55, 3.4), (1.45, 3.4), (0, 5.3), (-1.45, 3.4), (-.55, 3.4)])
    hub(c, 1.74, .24)


def l_great_poison_plant(c):
    p = c.one                                              # a flytrap shut round the emblem
    for q in sides(c, 0, 0):
        q.p(bez((.25, -2.7), (4.6, -2.4), (4.4, 2.6), (2.6, 4.3), 26) + bez((2.6, 4.3), (3.2, 2.0), (2.8, -1.2), (.25, -1.9), 20))
        for t in np.linspace(.12, .95, 7): x, y = bez((2.6, 4.3), (3.2, 2.0), (2.8, -1.2), (.25, -1.9), 40)[int(t * 39)]; q.p([(x, y + .24), (x, y - .24), (x - (1.25 if y > 1.6 else .85) * (1 if y > -1.3 else .4), y + (.25 if y > 0 else .1))])
        for x, y in ((3.35, 1.7), (3.45, .4), (3.0, -.9)): q.d(x, y, .20, 0)
        q.leaf(.2, -3.9, -.35, 3.6, .75); q.s(bez((3.0, 4.4), (3.4, 5.0), (3.2, 5.5), (2.6, 5.5)), .2, .1)
    p.s(bez((0, -2.4), (.3, -3.6), (-.3, -4.6), (0, -5.7)), .60); p.drop(0, 4.3, .55); hub(c, 1.70, .20)


def l_great_red_ochre(c):
    p = c.one; p.d(0, -.25, 2.65); p.p([(-1.5, -2.2), (1.5, -2.2), (1.35, -4.4), (-1.35, -4.4)])
    for x, y, a, L in ((-1.85, 1.5, .34, 2.9), (-.65, 2.1, .10, 3.35), (.65, 2.1, -.10, 3.25), (1.8, 1.5, -.32, 2.7)): p.at(x, y, a).s([(0, 0), (0, L)], 1.0, .82)
    p.at(2.0, -.9, -1.05).s([(0, 0), (0, 2.5)], 1.15, .85)
    for i in range(26): a = i * TAU / 26; x, y = 4.35 * math.cos(a), 5.3 * math.sin(a); p.d(x + .2 * math.sin(i * 5), y + .2 * math.cos(i * 3), .13 + .10 * (i % 3) / 2)
    q = p.at(-3.3, -4.5, 0, .95); q.s([(-.8, 0), (.7, .1)], .42); [q.s([(x, 0), (x - .1, -1.0)], .17) for x in (-.7, -.4, .4, .7)]; q.s([(.7, .1), (1.05, .7)], .3); q.s([(1.05, .7), (.8, 1.4)], .13); q.s([(1.05, .7), (1.4, 1.35)], .13)
    hub(c, 1.66, .16, False); c.sunk.append(1.68)


def l_great_rock(c):
    p, r = c.one, random.Random(9); n = 9; A = [i * TAU / n + r.uniform(-.12, .12) for i in range(n)]; R = [r.uniform(3.6, 4.1) for _ in A]
    for i in range(n):
        a, b = A[i], A[(i + 1) % n] + (TAU if i == n - 1 else 0); m = (a + b) / 2; k = lambda q, z: (pol(q, z)[0], pol(q, z)[1] * 1.22)
        p.p([pol(2.12, a + .06), k(R[i], a + .035), k(max(R[i], R[(i + 1) % n]) + .35, m), k(R[(i + 1) % n], b - .035), pol(2.12, b - .06)]); x, y = pol(3.0, m); p.s([(x - .3, y + .35), (x + .1, y), (x + .0, y - .4)], .13, v=0) if i % 2 else None
    for q in corners4(c, c.hw - 1.15, c.hh - 1.15): q.p([(-.6, -.2), (-.3, .5), (.4, .55), (.65, -.1), (.1, -.55)])
    hub(c, 1.72, .20)


def l_great_scale(c):
    p = c.one; u, v = c.hw - .75, c.hh - .8; w = 1.48; j = 0; y = -v + .2
    rows = int((2 * v) / 1.05) + 1
    for j in range(rows):
        y = v - j * 1.05
        for i in range(-4, 5):
            x = i * w + (w / 2 if j % 2 else 0)
            if abs(x) > u - .55 or y - 1.35 < -v: continue
            p.p([(x - .74, y), (x + .74, y)] + bez((x + .74, y), (x + .74, y - .8), (x + .3, y - 1.15), (x, y - 1.45), 8) + bez((x, y - 1.45), (x - .3, y - 1.15), (x - .74, y - .8), (x - .74, y), 8), 0)
            p.p([(x - .60, y + .1), (x + .60, y + .1)] + bez((x + .60, y), (x + .60, y - .7), (x + .24, y - .98), (x, y - 1.25), 8) + bez((x, y - 1.25), (x - .24, y - .98), (x - .60, y - .7), (x - .60, y), 8)); p.s([(x, y - .1), (x, y - .85)], .10, v=0)
    p.d(0, 0, 2.35, 0); p.o(0, 0, 2.15, .28); hub(c, 1.70, .14)


def l_great_shakudo(c):
    p = c.one; pts = [(3.85 * math.cos(a) * (1 + .07 * math.cos(4 * a)), 4.1 * math.sin(a) * (1 + .07 * math.cos(4 * a))) for a in np.linspace(0, TAU, 72)]; p.p(pts); p.p([(x * .90, y * .90) for x, y in pts], 0); p.p([(x * .85, y * .85) for x, y in pts])
    for i in range(8):                                     # petals cut through the guard
        a = i * TAU / 8 + TAU / 16; q = p.at(*pol(2.05, a), a - math.pi / 2); q.p(bez((0, 0), (.85, .4), (.75, 1.2), (0, 1.3 if i % 2 else 1.3), 10) + bez((0, 1.3), (-.75, 1.2), (-.85, .4), (0, 0), 10), 0)
    for y in (5.25, -5.25): p.s([(-2.2, y), (2.2, y)], .22, .22); p.d(0, y, .42)
    hub(c, 1.62, .13, False); c.sunk.append(1.70)


def l_great_skin(c):
    p = c.one; u, v = c.hw - .9, c.hh - .9                  # hides sewn together
    def seam(pts):
        p.s(pts, .16)
        for i in range(2, len(pts) - 1, 4): (ax, ay), (bx, by) = pts[i - 1], pts[i + 1]; a = math.atan2(by - ay, bx - ax); q = p.at(*pts[i], a); q.s([(-.28, -.42), (.28, .42)], .22); q.s([(.28, -.42), (-.28, .42)], .22)
    for sx in (1, -1):
        for sy in (1, -1): seam(bez((sx * 1.5, sy * 1.6), (sx * 2.4, sy * 2.2), (sx * 2.2, sy * 4.2), (sx * u, sy * v), 24))
    for s in (1, -1): seam(bez((s * 2.2, 0), (s * 3.0, .5 * s), (s * 3.5, -.4), (s * u, .1), 14)); seam(bez((0, s * 2.2), (.4, s * 3.2), (-.4, s * 4.4), (.1, s * v), 18))
    p.o(0, 0, 2.15, .24); [p.s([pol(1.92, a), pol(2.42, a + .10)], .22) for a in np.linspace(0, TAU, 19)[:-1]]; hub(c, 1.62, .10, False); c.sunk.append(1.66)


def l_great_smoke(c):
    p = c.one; o = .3
    for q, k in ((p.at(o, 0), 1), (p.at(o, 0, 0, 1, -1), -1)):
        q.s(bez((.3, -4.3), (1.4, -3.4), (4.4, -2.4), (3.3, .3), 26) + bez((3.3, .3), (2.6, 2.0), (4.3, 2.6), (3.2, 4.1), 18), .35, .95); q.s(curl(2.35, 4.1, .95, .16, 0, 1.15, 30), .80, .22)
        q.s(bez((.2, -4.2), (1.6, -3.0), (2.9, -2.4), (2.35, -1.4), 14), .22, .42)
    p.s(bez((o, 2.2), (o + .7, 3.0), (o - .8, 3.8), (o, 4.8), 18), .55, .30); p.s(curl(o + .42, 5.0, .45, .1, math.pi, -1.0, 18), .30, .12)
    q = p.at(o, -4.9); q.p([(-1.3, .55), (1.3, .55), (1.0, -.35), (.45, -.6), (.6, -1.0), (-.6, -1.0), (-.45, -.6), (-1.0, -.35)]); q.s([(-.9, .1), (.9, .1)], .13, v=0)
    hub(c, 1.74, .22)


def l_great_snow(c):
    p = c.one
    for i in range(6):
        a = math.pi / 2 + i * TAU / 6; q = p.at(*pol(1.9, a), a - math.pi / 2); L = 3.55 if i % 3 == 0 else 2.55; q.s([(0, 0), (0, L)], .42)
        for y, w in ((.85, .95), (1.75, .75)) + (((2.65, .55),) if i % 3 == 0 else ()): [q.s([(0, y), (f * w, y + w * .75)], .30) for f in (1, -1)]
        q.p(ngon(4, .42, math.pi / 2, 0, L)); d = p.at(*pol(2.0, a + TAU / 12), a + TAU / 12 - math.pi / 2); d.s([(0, 0), (0, 1.0)], .26); d.d(0, 1.2, .28)
    for x, y, z in ((-3.7, 5.0, .35), (3.7, 5.0, .35), (-3.7, -5.0, .35), (3.7, -5.0, .35), (-2.2, 5.6, .2), (2.2, -5.6, .2), (4.0, 3.7, .2), (-4.0, -3.7, .2)): p.d(x, y, z)
    p.s(ngon(6, 2.05, 0) + ngon(6, 2.05, 0)[:1], .28); hub(c, 1.62, .10, False); c.sunk.append(1.60)


def note(p, z=1.0, two=True):
    q = p.at(0, 0, 0, z)
    for x in ((-.62, .62) if two else (0,)): q.at(x - .22, -.8, .35).p([(.42 * math.cos(a), .31 * math.sin(a)) for a in np.linspace(0, TAU, 20)]); q.s([(x + .12, -.75), (x + .12, .9)], .17)
    if two: q.p([(-.58, .95), (.82, 1.15), (.82, .72), (-.58, .52)])
    else: q.t([(.12, .9), (.6, .5), (.55, -.1)], .3)


def l_great_song(c):
    p = c.one                                              # a lyre
    for q in sides(c, 0, 0): q.s(bez((.6, -3.6), (3.4, -3.0), (3.2, .2), (2.35, 2.0), 26) + bez((2.35, 2.0), (1.9, 3.2), (2.4, 4.4), (3.0, 4.6), 14), .85, .50); q.s(curl(2.95, 4.05, .55, .12, math.pi / 2, -.95, 18), .42, .16)
    p.s([(-2.5, 3.5), (2.5, 3.5)], .48); [p.s([(x, 3.4), (x, -3.4)], .14) for x in (-1.1, -.55, 0, .55, 1.1)]; p.p([(-1.5, -3.2), (1.5, -3.2), (1.9, -4.9), (-1.9, -4.9)]); p.s([(-1.2, -4.0), (1.2, -4.0)], .14, v=0)
    for x, y, z, t in ((-3.4, -4.6, .85, 1), (3.5, -4.5, .95, 0), (0, 5.3, .8, 1)): note(p.at(x, y), z, bool(t))
    hub(c, 1.74, .28)


def l_great_soul_corpse(c):
    p = c.one; k = lambda z: [(-1.5 * z, 5.5 * z), (1.5 * z, 5.5 * z), (3.0 * z, 2.7 * z), (1.75 * z, -5.6 * z), (-1.75 * z, -5.6 * z), (-3.0 * z, 2.7 * z)]
    p.p(k(1.0)); p.p([(x * .86, y * .92) for x, y in k(1.0)], 0); lo(c, [(x * .86, y * .92) for x, y in k(1.0)]); q = [(x * .74, y * .85) for x, y in k(1.0)]; p.s(q + q[:1], .13)
    skull(p.at(0, 3.35, 0, 1.15)); p.s([(0, -2.3), (0, -4.5)], .42); p.s([(-.75, -3.0), (.75, -3.0)], .42)
    for s in sides(c, 3.6, -3.9): s.p([(-.42, -1.5), (.42, -1.5), (.42, .5), (-.42, .5)]); s.t([(0, .7), (.12, 1.2), (0, 2.0)], .62); s.s([(-.75, -1.6), (.75, -1.6)], .24)
    hub(c, 1.74, .24)


def l_great_sound(c):
    p = c.one
    for r, w, h in ((2.6, .42, .72), (3.45, .42, .66), (4.3, .42, .58)): [p.s(arc(0, 0, r, a - h, a + h, 26), w) for a in (0, math.pi)]
    for sy in (1, -1):
        xs = np.linspace(-c.hw + 1.1, c.hw - 1.1, 15); H = (.35, .7, 1.1, .6, 1.4, .9, 1.7, 2.1, 1.5, 1.0, 1.55, .6, 1.0, .5, .3); [p.s([(x, sy * 4.35 - h * .62), (x, sy * 4.35 + h * .62)], .30) for x, h in zip(xs, H)]
    hub(c, 1.78, .38)


def l_great_spike(c):
    p, r = c.one, random.Random(2); n = 22
    for i in range(n):
        a = math.pi / 2 + i * TAU / n; co, si = pol(1, a); lim = min((c.hw - .85) / max(1e-6, abs(co)), (c.hh - .85) / max(1e-6, abs(si))); L = (lim if i % 2 == 0 else min(lim, 3.5)) - 2.0; q = p.at(*pol(1.95, a), a - math.pi / 2)
        q.p([(-.30, 0), (.30, 0), (0, L)]); q.p([(.03, .25), (.17, .25), (.03, L * .6)], 0) if i % 2 == 0 else None
    p.d(0, 0, 2.2); [p.d(*pol(1.98, i * TAU / 11), .13, 0) for i in range(11)]; hub(c, 1.62, .1, False); c.sunk.append(1.66)


def l_great_tongue(c):
    p = c.one                                              # a chameleon's tongue: out of the mouth, once round the emblem, a fly at its tip
    p.s([(-3.6, 5.0)] + bez((-3.6, 5.0), (-4.6, 2.4), (-4.0, .3), (-2.75, -1.1), 20) + [pol(2.65 + .10 * t, math.radians(202) + math.radians(292) * t) for t in np.linspace(.03, 1, 50)], 1.25, .62)
    p.d(*pol(2.75, math.radians(494)), .52)
    for t in np.linspace(.08, .88, 11): p.d(*pol(2.66, math.radians(202 + 292 * t)), .13, 0)
    p.p([(-c.hw + .8, c.hh - .8), (2.2, c.hh - .8), (.9, 4.35), (-c.hw + .8, 3.7)]); [p.p([(x, 4.0 + (x + 4) * .13), (x + .62, 4.1 + (x + 4) * .13), (x + .34, 3.05 + (x + 4) * .15)]) for x in (-2.2, -1.2, -.2)]; p.d(-.4, 5.2, .52, 0); p.d(-.4, 5.2, .26)
    q = p.at(3.35, 4.0, -.5); q.d(0, 0, .40); q.d(0, .52, .27); [q.at(0, .1, 0, 1, f).leaf(.2, 0, .5, 1.25, .36, False) for f in (1, -1)]
    for x, y, z in ((-3.5, -4.4, .42), (3.3, -4.6, .50), (.2, -5.0, .34)): p.drop(x, y, z)
    hub(c, 1.70, .18)


def l_great_tree(c):
    p = c.one; w = lambda r, k=.10: [(r * (1 + k * .5 * math.sin(5 * a + 1) + k * .35 * math.sin(9 * a)) * math.cos(a), r * (1 + k * .5 * math.sin(5 * a + 1) + k * .35 * math.sin(9 * a)) * math.sin(a)) for a in np.linspace(0, TAU, 90)]
    p.p(w(4.05)); p.p(w(3.62), 0); lo(c, w(3.62)); [p.s(w(r, .08), .17) for r in (3.25, 2.80, 2.32)]; p.s([pol(2.0, .7), pol(3.6, .62)], .17, .3, 0); p.s([pol(2.0, 3.6), pol(3.6, 3.7)], .14, .24, 0)
    for q in corners4(c, c.hw - 1.0, c.hh - .95): q.s(bez((0, 0), (-1.0, -.2), (-1.8, 0), (-2.6, -.4)), .22, .1); [q.leaf(x, y, a, 1.1, .32) for x, y, a in ((-.7, -.15, -2.4), (-1.4, -.1, 2.7), (-1.9, -.15, -2.3), (0, -.1, -1.9))]
    hub(c, 1.80, .24)


def l_great_stone(c):
    p = c.one                                              # a gate of standing stones
    p.p([(-4.0, 2.7), (3.9, 2.55), (4.1, 4.4), (-3.7, 4.6)]); p.s([(-2.0, 4.5), (-1.6, 3.7), (-1.9, 3.0)], .15, v=0); p.s([(1.6, 2.7), (1.9, 3.4)], .15, v=0)
    for q in sides(c, 0, 0): q.p([(2.25, 2.3), (3.8, 2.3), (4.05, -4.9), (2.15, -4.9)]); [q.s(pts, .16, v=0) for pts in ([(3.0, 1.5), (3.0, .2)], [(3.0, 1.2), (3.45, .8)], [(3.0, .75), (2.6, .4)], [(3.0, -1.0), (3.4, -1.5), (3.0, -2.0), (2.65, -1.5), (3.0, -1.0)], [(2.8, -3.8), (3.2, -3.1)])]
    p.s([(-c.hw + 1.1, -5.15), (c.hw - 1.1, -5.15)], .40)
    for x, w, h in ((0, 1.7, .55), ): p.p([(-w, -4.9), (w, -4.9), (w * .8, -4.9 + h), (-w * .8, -4.9 + h)]); p.p([(-w * .7, -4.25), (w * .7, -4.25), (w * .55, -3.7), (-w * .55, -3.7)])
    for x in (-2.4, 0, 2.4): p.star(x, 5.4, .42, 4, .3)
    hub(c, 1.72, .26)


def l_great_vine(c):
    p = c.one
    for s, q in ((1, p), (-1, p.at(0, 0, math.pi))):
        cane = bez((-3.6, -5.9), (-4.6, -2.0), (-3.6, 2.2), (-.6, 3.1), 34) + bez((-.6, 3.1), (1.8, 3.7), (3.3, 2.0), (2.6, .5), 18)
        q.s(cane, .62, .28)
        for i, f in ((6, 1), (13, -1), (20, 1), (27, -1), (34, 1), (42, 1)): (ax, ay), (bx, by) = cane[i - 1], cane[i + 1]; a = math.atan2(by - ay, bx - ax); q.leaf(*cane[i], a + f * 1.0, 1.7, .52)
        q.s(curl(-1.7, 4.9, .62, .12, -1.2, 1.3, 26), .22, .1); q.s(bez((-2.6, 2.4), (-2.6, 3.6), (-2.0, 3.8), (-1.45, 4.3)), .2, .22)
    hub(c, 1.72, .22)


def l_great_bubble(c):
    p = c.one
    for x, y, z in ((-2.7, -3.9, 1.35), (2.9, -3.3, 1.0), (.6, -4.9, .85), (3.0, 3.5, 1.3), (-2.9, 3.7, .95), (.2, 4.9, .75), (-3.9, .3, .55), (3.9, .4, .5), (-1.2, 3.6, .38), (1.4, -3.4, .36)):
        p.o(x, y, z, .24); p.s(arc(x, y, z * .62, 1.9, 2.9, 10), .20) if z > .7 else None
    p.o(0, 0, 2.5, .34); p.s(arc(0, 0, 2.08, 1.8, 2.75, 16), .24); p.d(*pol(2.08, 3.05), .14); c.sunk.append(1.72)


def l_great_memory(c):
    p = c.one                                              # a spiral of film round the emblem
    turn = [pol(2.35 + 1.55 * t, math.pi / 2 - 1.5 * TAU * t) for t in np.linspace(0, 1, 110)]
    p.s(turn, .85, .85); [p.d(x, y, .17, 0) for x, y in turn[3:-2:5]]
    for q in corners4(c, c.hw - 1.2, c.hh - 1.0): q.star(0, 0, .7, 4, .3)
    hub(c, 1.72, .20)


def l_great_barrier(c):
    p = c.one; R = 1.12; w = R * math.sqrt(3)              # a wall of six-sided plates
    for j in range(-4, 5):
        for i in range(-3, 4):
            x, y = i * w + (w / 2 if j % 2 else 0), j * R * 1.5
            if abs(x) > c.hw - 1.55 or abs(y) > c.hh - 1.6: continue
            d = math.hypot(x, y); h = ngon(6, R * .90, math.pi / 2, x, y)
            if d < 1.5: continue
            p.p(h) if d < 3.0 else p.s(h + h[:1], .24)
    p.p(ngon(6, 2.35, math.pi / 2), 0); q = ngon(6, 2.12, math.pi / 2); p.s(q + q[:1], .34); c.sunk.append(1.60)


def l_great_chain(c):
    p = c.one
    def link(q, on):
        if on: q.s([(-.55, .42), (.55, .42), (.85, 0), (.55, -.42), (-.55, -.42), (-.85, 0), (-.55, .42)], .32)
        else: q.s([(-.70, 0), (.70, 0)], .34)
    for f in (1, -1):
        a = math.atan2(c.hh - 1.3, f * (c.hw - 1.2)); L = math.hypot(c.hh - 1.3, c.hw - 1.2)
        for s in (1, -1):
            for i, d in enumerate(np.arange(2.75, L, 1.22)): link(p.at(s * d * math.cos(a), s * d * math.sin(a), a), i % 2 == 0)
    for i in range(12): a = i * TAU / 12; link(p.at(*pol(2.35, a), a + math.pi / 2, .74), i % 2 == 0)
    hub(c, 1.58, .14)


def l_great_gel(c):
    p = c.one                                              # one big slime, the emblem in its belly
    top = bez((-4.0, -3.2), (-4.4, 1.8), (-1.6, 3.9), (0, 3.9), 24) + bez((0, 3.9), (1.6, 3.9), (4.4, 1.8), (4.0, -3.2), 24); p.p(top + bez((4.0, -3.2), (2.6, -4.1), (-2.6, -4.1), (-4.0, -3.2), 16)); p.s(bez((-.3, 3.7), (-.2, 4.6), (.5, 4.7), (.3, 5.2), 10), .7, .25)
    for x in (-1.15, 1.15): p.d(x, 2.45, .36, 0)
    p.s(arc(0, -1.9, 1.0, -2.4, -.75, 14), .20, v=0); p.s(arc(-.2, -.4, 3.2, 2.35, 2.95, 12), .24, v=0)
    for x, w in ((-2.6, .5), (0, .35), (2.8, .45)): p.p([(x + w * 1.6 * math.cos(a), -4.75 + w * .7 * math.sin(a)) for a in np.linspace(0, TAU, 20)])
    hub(c, 1.62, .16)


def l_great_canon_gadjah(c):
    p = c.one                                              # lightning that strikes out of the emblem to every side
    for x, y, z in ((0, 3.95, 1.55), (2.55, 3.55, 1.75), (3.25, 0, 1.25), (2.55, -3.55, 1.75), (0, -3.95, 1.55), (-2.3, -3.55, 1.75), (-3.0, 0, 1.25), (-2.3, 3.55, 1.75)): p.at(x, y, math.atan2(y, x) + math.pi / 2).bolt(0, 0, z)
    hub(c, 1.78, .36)


LAYOUT = {k[2:]: f for k, f in list(globals().items()) if k.startswith("l_")}

# magic: body, leather, border, layout, layout settings, handwriting, signs on the spell circle
D = {
    "flame": ("bound", "calf", "line", "star", {}, "hand", 8), "explosion": ("bound", "scorched", "zig", "burst", dict(n=72, z=.72), "hand", 9), "magma": ("bark", "scorched", "crack", "surf", dict(z=1.25, rows=1), "rune", 6),
    "water": ("silk", "silk", "wave", "surf", dict(z=1.0), "hand", 6), "ice": ("crystal", "frost", "notch", "rosette", dict(n=6, z=1.05), "rune", 6), "mercury": ("silk", "metal", "scoop", "panel", {}, "hand", 5),
    "mist": ("silk", "cloud", "none", "drift", dict(k=11, z1=1.45), "hand", 7), "wind": ("tall", "moss", "line", "vine", {}, "hand", 8), "star": ("tall", "night", "double", "sky", {}, "hand", 8),
    "storm": ("cord", "cloud", "zig", "crest", dict(z=2.9), "hand", 6), "earth": ("bark", "stone", "key", "panel", {}, "rune", 6), "plant": ("bark", "moss", "line", "vine", dict(z=.7), "hand", 7),
    "sand": ("bound", "stone", "wave", "column", dict(n=2, z=.95), "hand", 8), "light": ("tall", "silk", "double", "rosette", dict(n=8), "hand", 12), "lightning": ("bound", "silk", "zig", "burst", dict(n=40, z=.85, spokes=6), "jag", 6),
    "sword": ("plate", "metal", "line", "star", dict(n=6, z=1.0), "hand", 8), "dark": ("cord", "night", "none", "drift", dict(k=8, z1=1.6), "brush", 5), "shadow": ("cord", "night", "none", "sky", dict(k=9, z1=1.1), "brush", 6),
    "poison": ("silk", "blotch", "scallop", "lattice", dict(z=.72, step=2.1), "hand", 7), "spatial": ("tall", "calf", "key", "column", dict(n=2, z=1.0), "hand", 4), "mirror": ("crystal", "metal", "double", "lattice", dict(z=.6), "hand", 8),
    "gravity": ("cord", "night", "dots", "rosette", dict(n=6, z=1.0), "brush", 3), "time": ("bound", "calf", "dots", "rosette", dict(n=10, z=.68), "hand", 12), "sealing": ("plate", "calf", "notch", "crest", dict(z=3.3), "rune", 5),
    "reinforcement": ("plate", "calf", "rivet", "column", dict(n=2), "jag", 6), "beast": ("bark", "hide", "thorn", "drift", dict(k=9, z1=1.25), "jag", 5), "bone": ("bone", "shell", "line", "burst", dict(spokes=6, z=.85), "rune", 6),
    "blood": ("silk", "blotch", "none", "surf", dict(z=.9), "jag", 5), "creation": ("crystal", "silk", "line", "lattice", dict(z=.78, step=2.0), "hand", 6), "copy": ("tall", "calf", "double", "lattice", dict(z=.7, step=2.0), "hand", 4),
    "illusion": ("cord", "night", "dots", "crest", dict(z=3.4, small=.8), "brush", 6), "dream": ("silk", "cloud", "scallop", "sky", dict(k=9, z1=1.15), "hand", 7), "anti_magic": ("torn", "ruin", "none", None, {}, "jag", 5),
    "steel": ("plate", "metal", "rivet", "panel", {}, "rune", 6), "thread": ("cord", "silk", "rope", "vine", dict(z=.62), "hand", 9), "transmutation": ("crystal", "calf", "key", "crest", dict(z=3.4, small=.0), "rune", 3),
    "ash": ("torn", "scorched", "none", "drift", dict(k=10, z1=1.35, turn=1.4), "hand", 7), "cotton": ("silk", "cloud", "scallop", "drift", dict(k=9, z1=1.2, turn=.2), "hand", 6), "recombination": ("plate", "stone", "key", "lattice", dict(z=.8, step=2.05), "rune", 4),
    "painting": ("tall", "silk", "line", "panel", dict(z=1.3), "hand", 5), "world_tree": ("bark", "moss", "thorn", "crest", dict(z=4.1, y=-.4, small=0), "hand", 7), "dice": ("bound", "night", "dots", "lattice", dict(z=.68, step=1.95), "hand", 6),
    "slash": ("tall", "hide", "none", "burst", dict(n=30, z=.95, spokes=5), "jag", 5), "compass": ("bound", "calf", "double", "crest", dict(z=3.9, small=.7), "hand", 8), "kotodama": ("cord", "ruin", "thorn", "column", dict(n=2, z=.9), "jag", 5),
    "game": ("plate", "night", "key", "panel", {}, "hand", 4), "demon_beast": ("bone", "ruin", "thorn", "crest", dict(z=3.3, small=.75), "jag", 5), "body": ("bound", "hide", "rope", "rosette", dict(n=5, z=1.0), "hand", 5),
    "eye": ("silk", "blotch", "scallop", "rosette", dict(n=7, z=.8), "hand", 7), "eyeball": ("bone", "blotch", "none", "drift", dict(k=12, z1=1.25, turn=1.5), "jag", 6), "curse": ("torn", "night", "crack", "panel", dict(z=1.25), "jag", 5),
    "curse_warding": ("cord", "silk", "rope", "column", dict(n=2, z=1.05), "brush", 8), "demon_fire": ("bone", "scorched", "crack", "star", dict(n=6, z=.95), "jag", 6), "demon_ice": ("bone", "shell", "zig", "burst", dict(n=44, z=.9, spokes=6), "jag", 6),
    "demon_light": ("bone", "night", "double", "rosette", dict(n=6, z=.95), "jag", 6), "demon_water": ("bone", "blotch", "wave", "panel", {}, "jag", 5), "barrier": ("plate", "silk", "double", "lattice", dict(z=.92, step=1.9), "rune", 6),
    "key": ("plate", "calf", "notch", "star", dict(n=8, z=.95), "hand", 4), "chain": ("plate", "metal", "rivet", "vine", dict(z=.6), "rune", 8), "butoh": ("cord", "silk", "wave", "rosette", dict(n=5, z=1.05), "brush", 5),
    "briar": ("tall", "moss", "thorn", "lattice", dict(z=.75, step=2.05), "hand", 6), "cherry_blossom": ("silk", "silk", "line", "sky", dict(k=11, z1=1.1), "brush", 5), "fungus": ("bark", "blotch", "scallop", "vine", dict(z=.66), "hand", 6),
    "food": ("bound", "calf", "scallop", "panel", dict(z=1.15), "hand", 5), "crystal": ("crystal", "frost", "line", "burst", dict(n=48, z=.95, spokes=5), "rune", 6), "corundum": ("crystal", "calf", "double", "rosette", dict(n=6, z=.9), "rune", 6),
    "bronze": ("plate", "hide", "key", "column", dict(n=2, z=1.0), "hand", 6), "copper": ("plate", "calf", "dots", "rosette", dict(n=8, z=.78), "hand", 8), "iron": ("plate", "stone", "rivet", "star", dict(n=6, z=.9), "rune", 6),
    "black_oil": ("silk", "night", "none", "surf", dict(z=1.35, rows=1), "jag", 5), "gel": ("silk", "blotch", "wave", "sky", dict(k=8, z1=1.15), "hand", 5), "glass": ("crystal", "metal", "crack", "star", dict(n=5, z=1.0), "hand", 5),
    "bubble": ("silk", "silk", "scoop", "drift", dict(k=11, z1=1.35, turn=3), "hand", 8), "ice_wedge": ("crystal", "frost", "zig", "surf", dict(z=1.05), "rune", 8), "legion": ("plate", "hide", "rivet", "lattice", dict(z=.78, step=2.05), "rune", 8),
    "air": ("tall", "cloud", "wave", "rosette", dict(n=6, z=.95), "hand", 3), "hair": ("cord", "hide", "rope", "column", dict(n=2, z=1.0), "brush", 6), "memory": ("tall", "night", "scoop", "crest", dict(z=3.5, small=.7), "hand", 5),
    "mineral": ("crystal", "stone", "notch", "lattice", dict(z=.72, step=1.95), "rune", 5), "modification": ("plate", "metal", "rivet", "rosette", dict(n=6, z=1.0), "rune", 8), "mucus": ("silk", "blotch", "scallop", "column", dict(n=2, z=.95), "hand", 5),
    "mud": ("bark", "blotch", "wave", "drift", dict(k=8, z1=1.3, turn=.6), "hand", 5), "nail": ("bone", "hide", "line", "star", dict(n=5, z=1.05), "jag", 5), "permeation": ("tall", "stone", "key", "surf", dict(z=.95), "hand", 4),
    "poison_plant": ("bark", "blotch", "thorn", "panel", {}, "hand", 5), "red_ochre": ("bark", "scorched", "none", "sky", dict(k=9, z1=1.2), "brush", 5), "rock": ("bound", "stone", "crack", "lattice", dict(z=.8, step=2.1), "rune", 5),
    "sandstone": ("bound", "stone", "key", "rosette", dict(n=6, z=.95), "rune", 6), "scale": ("bone", "shell", "scallop", "lattice", dict(z=.9, step=1.72), "jag", 7), "shakudo": ("plate", "night", "double", "crest", dict(z=3.6, small=.7), "brush", 4),
    "skin": ("torn", "hide", "rope", "lattice", dict(z=.8, step=2.0), "jag", 4), "smoke": ("cord", "cloud", "none", "drift", dict(k=8, z1=1.6, turn=.5), "brush", 5), "snow": ("silk", "frost", "dots", "sky", dict(k=12, z1=1.05), "hand", 6),
    "song": ("tall", "silk", "wave", "vine", dict(z=.68), "hand", 7), "soul_corpse": ("bone", "ruin", "rope", "column", dict(n=2, z=1.05), "jag", 6), "soul": ("silk", "night", "double", "star", dict(n=7, z=.9), "hand", 7),
    "sound": ("tall", "calf", "zig", "panel", {}, "hand", 6), "spike": ("bone", "shell", "thorn", "surf", dict(z=1.1), "jag", 9), "switching": ("plate", "silk", "notch", "rosette", dict(n=4, z=1.25), "hand", 4),
    "tongue": ("bone", "hide", "wave", "vine", dict(z=.68), "jag", 5), "tree": ("bark", "hide", "double", "sky", dict(k=8, z1=1.3), "hand", 6), "stone": ("bound", "stone", "notch", "column", dict(n=2, z=1.0), "rune", 5),
    "vine": ("tall", "moss", "rope", "drift", dict(k=9, z1=1.35, turn=.8), "hand", 6), "vortex": ("silk", "calf", "key", "crest", dict(z=3.7, small=.8), "hand", 5), "wing": ("tall", "silk", "scoop", "star", dict(n=8, z=1.0), "hand", 6),
}
# the great covers: the same kind of book as before, a new picture
D.update({m: (b, l, e, "great_" + m, {}, h, n) for m, b, l, e, h, n in (
    ("briar", "tall", "moss", "line", "hand", 6), ("explosion", "bound", "scorched", "zig", "hand", 9), ("magma", "bark", "scorched", "line", "rune", 6), ("mist", "silk", "cloud", "none", "hand", 7),
    ("sand", "bound", "stone", "line", "hand", 8), ("sword", "plate", "metal", "line", "hand", 8), ("shadow", "cord", "night", "none", "brush", 6), ("poison", "silk", "blotch", "scallop", "hand", 7),
    ("sealing", "plate", "calf", "notch", "rune", 5), ("reinforcement", "plate", "calf", "rivet", "jag", 6), ("creation", "crystal", "silk", "line", "hand", 6))})
for _m, (_b, _l, _e, _, _, _h, _n) in list(D.items()):          # the second round of great covers
    if "great_" + _m in LAYOUT: D[_m] = (_b, _l, {"thorn": "line", "rope": "line", "key": "double", "scallop": "line"}.get(_e, _e) if _m not in ("earth", "scale", "skin", "barrier", "chain") else "line", "great_" + _m, {}, _h, _n)
# named books that must not look like another owner's of the same magic: canon id -> (sign, design)
CANON = {
    "mereoleona": ("flame", ("silk", "calf", "none", "rosette", dict(n=12, z=.72), "hand", 12)), "leopold": ("explosion", ("bound", "calf", "line", "star", dict(n=10, z=.8), "hand", 10)),
    "magna": ("magna", ("bound", "scorched", "wave", "crest", dict(z=3.0, small=.0), "hand", 6)), "langris": ("spatial", ("silk", "metal", "scoop", "star", dict(n=8, z=.85), "hand", 6)),
    "karna": ("dark", ("tall", "night", "rope", "rosette", dict(n=6, z=.95), "hand", 6)), "floga": ("flame", ("silk", "silk", "wave", "vine", {}, "hand", 7)), "gadjah": ("lightning", ("cord", "calf", "key", "great_canon_gadjah", {}, "brush", 6)),
    "lolopechka": ("water", ("silk", "silk", "scallop", "rosette", dict(n=7, z=.9), "rune", 7)),
}


# ------------------------------------------------------------------ pages, spine, circle
def script(p, kind, seed):
    r = random.Random(seed); u, v = 3.75, 5.3
    if kind == "brush":
        for c in range(6):
            x, y, end = u - .3 - c * 1.32, v, -v + .2 if c < 5 else 1.2
            while y > end:
                for _ in range(r.randint(2, 4)):
                    a, b, q, k = r.uniform(-.42, -.18), r.uniform(.18, .42), y + r.uniform(-.28, .28), r.randrange(3)
                    p.s([(x + a, q), (x + b, q + .09)] if k == 0 else [(x + a / 3, y + .36), (x + b / 4, y - .36)] if k == 1 else [(x, y + .1), (x + r.choice((a, b)), y - .36)], .19, .09)
                y -= 1.05
        return
    y = v
    while y > -v:
        x, end = -u, u if y > -v + 1.6 else r.uniform(-1, 1.5)
        while x < end - .3:
            n = r.randint(3, 7)
            if kind == "jag":
                q = [t for i in range(n) for t in ((x + i * .28, y + r.uniform(.1, .45)), (x + i * .28 + .12, y - r.uniform(.1, .48))) if t[0] < end + .1]
                if len(q) > 1: p.s(q, .15, .10)
                if r.random() < .5: p.s([(x, y + .26), (min(end, x + n * .26), y + .33)], .11)
                x += n * .28 + .36
            elif kind == "rune":
                for i in range(n):
                    q, k = x + i * .4, r.randrange(4)
                    if q > end: break
                    p.s([(q, y + .33), (q, y - .33)], .12)
                    if k < 2: p.s([(q, y + .33), (q + .22, y + .06)], .11)
                    if k in (1, 2): p.s([(q, y - .33), (q + .22, y - .06)], .11)
                x += n * .4 + .3
            else:
                ph = [r.random() for _ in range(n + 1)]; q = []
                for t in np.linspace(0, n, n * 9):
                    j = min(n - 1, int(t)); s = math.sin(t * TAU); q.append((x + t * .27 + .09 * s, y + (.38 if ph[j] > .78 else .17) * max(0, s) - (.27 if ph[j] < .15 else .06) * max(0, -s)))
                q = [t for t in q if t[0] < end + .1]
                if len(q) > 2: p.s(q, .11)
                x += n * .27 + .34
        y -= {"jag": 1.22, "rune": 1.02}.get(kind, .93)


def ruling(p, body, border):
    """Every kind of book rules its pages its own way."""
    u, v = 4.45, 6.0
    if body in ("bound", "plate"): p.s([(0, v), (u, v), (u, 0)], .13); p.s([(0, v - .26), (u - .26, v - .26), (u - .26, 0)], .08); p.t(bez((u, v), (u - .6, v - .2), (u - .4, v - .9), (u - 1.0, v - 1.2)), .24)
    elif body == "tall": p.s(bez((u, 2.6), (u, 5.2), (u - .2, v), (1.8, v)), .13, .08); p.s(curl(u - .65, v - .65, .5, .1, .4, 1.3), .12, .08)
    elif body == "silk": p.s([(0, v)] + bez((0, v), (3.0, v), (u, v - .2), (u, v - 2.2)) + [(u, 0)], .11); p.d(u, v - 2.2, .17); p.d(0, v, .17)
    elif body == "cord": p.s([(0, v), (u, v)], .18, .09); p.s([(0, v - .38), (u, v - .38)], .09)
    elif body in ("bone", "crystal"): p.s([(0, v), (u - .75, v), (u, v - .75), (u, 0)], .14); p.s([(u - .75, v), (u - .75, v - .75), (u, v - .75)], .10)
    elif body == "bark": p.s(bez((0, v), (1.5, v - .25), (3, v + .15), (u, v - .1)) + bez((u, v - .1), (u - .2, 4), (u + .1, 2), (u, 0)), .12); p.leaf(u, v - .1, -2.35, 1.1, .26, False)


def picture(p, f, magic, n):
    """The left page: the sign large in its spell ring, its small echoes round it."""
    k = sum(map(ord, magic)) % 4
    f(Pen(p.sh, 0, .35, 0, 2.05, fat=.62))
    if k == 0: p.o(0, .35, 2.75, .10); p.o(0, .35, 3.0, .10)
    elif k == 1: p.s([(x, y + .35) for x, y in ngon(8, 3.05) + ngon(8, 3.05)[:1]], .11)
    elif k == 2: [p.s(arc(0, .35, 2.95, a + .12, a + TAU / 6 - .12, 12), .13) for a in np.linspace(0, TAU, 7)[:-1]]
    else: p.s([(0, 3.9), (3.05, .35), (0, -3.2), (-3.05, .35), (0, 3.9)], .11)
    for x in (-3.3, 3.3):
        for y in (4.75, -4.3): f(Pen(p.sh, x, y, 0, .62, 1 if x > 0 else -1))
    p.s([(-2.2, 4.8), (2.2, 4.8)], .12); p.s([(-1.4, 4.4), (1.4, 4.4)], .09); [p.s([(-w, y), (w, y)], .10) for w, y in ((2.2, -4.0), (1.7, -4.45), (2.0, -4.9))]


def spine(p, f, body, hh):
    e = hh - .55
    if body == "bone": return
    n = {"bound": 3, "plate": 3, "tall": 5, "silk": 6, "cord": 4, "crystal": 4, "bark": 3, "torn": 0}.get(body, 3)
    for i in range(n):
        y = e - (i + .5) * 2 * e / n
        f(Pen(p.sh, 0, y, 0, min(1.15, e / n * .72)))
        if i and body in ("tall", "silk", "crystal"): p.s([(-1.2, y + e / n), (1.2, y + e / n)], .10)
        if i and body == "cord": yy = y + e / n; p.s([(-1.3, yy + .25), (1.3, yy - .25)], .12); p.s([(-1.3, yy - .25), (1.3, yy + .25)], .12)
    if body == "silk": [p.s([(x, -e), (x, e)], .09) for x in (-1.3, 1.3)]
    if body == "tall": [p.s([(-1.4, y), (1.4, y)], .13) for y in (-e, e)]


def circle(p, f, n):
    """The spell circle behind the open book: two rings, the sign n times between them, a star of chords."""
    for r, w in ((9.6, .30), (9.05, .14), (6.3, .20), (4.4, .14)): p.o(0, 0, r, w)
    for i in range(n):
        a = math.pi / 2 + i * TAU / n; f(Pen(p.sh, *pol(7.68, a), a - math.pi / 2, 1.12 if n < 9 else .85))
        b = a + math.pi / n; p.s([pol(6.4, b), pol(9.0, b)], .16)
        m = max(1, (n - 1) // 2); p.s([pol(6.3, a), pol(6.3, a + m * TAU / n)], .13)
    p.d(0, 0, 4.35, 0); p.o(0, 0, 4.4, .16); f(Pen(p.sh, 0, 0, 0, 3.3, fat=.55))


AGAIN = "sword anti_magic sand time dream ash cotton game".split()        # signs the owner sent back: the cover takes the new drawing of the page


def sheet(name, sgn, d):
    if PROPOSED:
        import grimoire_plates as gp
        SIGN.update({k: gp.PLATE[k] for k in AGAIN})
    body, _, border, layout, kw, hand, n = d
    hw, hh = SHAPE[body][:2]
    out = np.zeros((H * FINE, W * FINE), np.uint8)
    def region(box, a): out[box[1] * FINE:(box[1] + box[3]) * FINE, box[0] * FINE:(box[0] + box[2]) * FINE] = a
    for box, front in ((FRONT, True), (BACK, False)):
        if name.startswith("canon_"): hw, hh = 5.3, 6.7     # an owner's cover is measured on one grid, whatever book it is laid on
        sh = Sheet(box, hw, hh)
        a = np.zeros((box[3] * FINE, box[2] * FINE), np.uint8)
        if layout:
            c = Cover(sh, sgn, hw, hh, border, front)
            LAYOUT[layout](c, **kw)
            y, x = np.mgrid[0:box[3] * FINE, 0:box[2] * FINE]
            r = np.hypot((x + .5) / sh.w * 2 * hw - hw, (y + .5) / sh.h * 2 * hh - hh)
            for q in c.sunk: a[r < q] = 3
            a[sh.low()] = 3
            a[c.two.sh.done()] = 2; a[c.tri.sh.done()] = 4; a[c.qua.sh.done()] = 5; a[c.qui.sh.done()] = 6; a[c.dark.sh.done()] = 3
            a[sh.done()] = 1
            if not front and c.sunk:                       # no emblem on the back: the magic's sign stands in its place
                q = Sheet(box, hw, hh); SIGN[sgn](Pen(q, z=1.15)); a[q.done()] = 1
        else:                                              # the ruined book: scratches and a rubbed ring round the black clover
            r = random.Random(5 + front); p = Pen(sh)
            for _ in range(17):
                x, y, L, t = r.uniform(-hw, hw), r.uniform(-hh, hh), r.uniform(.6, 2.8), r.uniform(0, 3.14)
                p.s(bez((x, y), (x + L * math.cos(t) * .4, y + L * math.sin(t) * .3), (x + L * math.cos(t) * .6, y + L * math.sin(t) * .8), (x + L * math.cos(t), y + L * math.sin(t))), .11, .05)
            a[sh.done()] = 3
        region(box, a)
    fw, fh = 4.9, 4.9 * 128 / 96
    for box, right in ((PAGE_L, False), (PAGE_R, True)):
        a = np.zeros((box[3] * FINE, box[2] * FINE), np.uint8)
        sh = Sheet(box, fw, fh); ruling(Pen(sh, mirror=((1, 1), (-1, 1), (1, -1), (-1, -1))), body, border); a[sh.done()] = 2
        sh = Sheet(box, fw, fh); script(Pen(sh), hand, name) if right else picture(Pen(sh), SIGN[sgn], name, n); a[sh.done()] = 1
        if PROPOSED and not right:
            a[a == 1] = 0; a = gp.left_page(name, sgn, a)
            for b, pic in gp.stamps(sgn): region(b, pic)
        region(box, a)
    hh = SHAPE[body][1]
    sh = Sheet(SPINE, 40 / 24, hh); spine(Pen(sh), SIGN[sgn], body, hh); region(SPINE, sh.done().astype(np.uint8))
    sh = Sheet(CIRCLE, 10, 10); circle(Pen(sh), SIGN[sgn], n); region(CIRCLE, sh.done().astype(np.uint8))
    sh = Sheet(MOTE, 1.2, 1.2); SIGN[sgn](Pen(sh, z=1.05)); region(MOTE, sh.done().astype(np.uint8))
    return out


PROPOSED = True                          # the owners' own books and the engraved page signs (the owner said yes, 2026-12-25); False = the sheets of before


def all_books():
    for m, d in D.items(): yield m, m, d
    import grimoire_canon as gc
    own = gc.BOOK if PROPOSED else {}
    LAYOUT.update(gc.CANON_LAYOUT)
    for c, (s, d) in CANON.items():
        if c not in own: yield "canon_" + c, s, d
    for c, b in own.items(): yield "canon_" + c, b[0], b[1]


def extra(name, d):
    """What designs.txt says after body and leather."""
    import grimoire_canon as gc
    id = name[6:] if name.startswith("canon_") else None
    if PROPOSED and id in gc.BOOK:
        body, (dx, dy, z) = gc.BOOK[id][1][0], gc.BOOK[id][3]
        return " %s %s %.2f %.2f %.2f" % ("great" if id in CANON else "own", " ".join("-" if c is None else "%06x" % c for c in gc.BOOK[id][2]), dx * SHAPE[body][0] / 5.3, dy * SHAPE[body][1] / 6.7, z)
    return " great" if str(d[3]).startswith("great_") else ""


GREY = (0, 85, 170, 255, 30, 60, 115)      # how a level is written in the picture (CloverPainter.level)


def one(job):
    n, s, d, td = job
    Image.fromarray(np.array(GREY, np.uint8)[sheet(n, s, d)]).save(os.path.join(td, n + ".png"), optimize=True)


def main():
    root = os.path.join(os.path.dirname(__file__), "..", "..", "src", "main", "resources", "assets", "anime_multiverse")
    if sys.argv[1:2] == ["--propose"]: root = os.path.join(sys.argv[2], "assets", "anime_multiverse")
    if sys.argv[1:2] == ["--contact"]:
        only = sys.argv[3:]
        cols = 12; bs = [b for b in all_books() if not only or b[0] in only]
        o = Image.new("L", (cols * 134, math.ceil(len(bs) / cols) * 178), 60); dr = ImageDraw.Draw(o)
        for i, (n, s, d) in enumerate(bs):
            a = sheet(n, s, d)[:160 * FINE:FINE, :128 * FINE:FINE]; o.paste(Image.fromarray(np.choose(a, (30, 230, 130, 0)).astype(np.uint8)), (i % cols * 134, i // cols * 178)); dr.text((i % cols * 134 + 2, i // cols * 178 + 162), n, fill=255)
        o.save(sys.argv[2]); return
    td = os.path.join(root, "textures", "grimoire_clover"); os.makedirs(td, exist_ok=True); os.makedirs(os.path.join(root, "grimoire_clover"), exist_ok=True)
    with open(os.path.join(root, "grimoire_clover", "designs.txt"), "w") as fh:
        fh.write("# written by tools/blender/grimoire_designs.py: book  body  leather  [great = a redrawn cover; own = drawn after the owner's book; all but own keep their sheet of before in textures/grimoire_clover/old]  [leather  metal  second  third  fourth  fifth colour  leaves  (- = none or as ever)  place and size of the leaves]\n")
        for n, s, d in all_books(): fh.write("%s %s %s%s\n" % (n, d[0], d[1], extra(n, d)))
    with multiprocessing.get_context("fork").Pool(4) as pool: pool.map(one, [(n, s, d, td) for n, s, d in all_books()], 4)
    if sys.argv[1:2] == ["--propose"]: return
    Image.fromarray(aura(), "RGBA").save(os.path.join(root, "textures", "entity", "grimoire_aura.png"), optimize=True)


def aura():
    """The soft cloud of the air round a book (textures/entity/grimoire_aura.png): white, its shape in the alpha, fading to nothing before the rim."""
    n = 64
    y, x = (np.mgrid[0:n, 0:n] + .5) / n * 2 - 1
    r, a = np.hypot(x, y), np.arctan2(y, x)
    r = r * (1 + .10 * np.sin(3 * a + .7) + .07 * np.sin(5 * a + 2.1))
    f = np.clip(1 - r / .86, 0, 1)
    v = f * f * (3 - 2 * f)
    return np.dstack([np.full((n, n, 3), 255, np.uint8), (np.round(v * 24) / 24 * 235).astype(np.uint8)])


if __name__ == "__main__":
    sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); sys.modules["grimoire_designs"] = sys.modules["__main__"]
    main()
