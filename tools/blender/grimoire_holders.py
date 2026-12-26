"""Ways to carry a grimoire, built from cuboids in Blender with painted pixel textures (4 texels a player pixel). Proposal, not in the mod.
    python -B tools/blender/grimoire_holders.py DUMP_DIR OUT_DIR SKIN HOLDER:BOOK...      DUMP_DIR: closed books of DumpClover.java
Player pixels, Y up from the feet, +Z = the way the player looks, -X = the player's right."""
import math, os, sys
import bpy, numpy as np
from mathutils import Matrix, Vector as V
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "grimoire_revamp"))
K, AT = 4, 512
X, Y, Z = V((1, 0, 0)), V((0, 1, 0)), V((0, 0, 1))
BROWN, DARK, TAN, WINE, BLACK = (104, 62, 34), (62, 38, 26), (150, 100, 56), (92, 34, 34), (46, 40, 44)
GOLD, STEEL, WOOD, PARCH = (214, 166, 74), (150, 158, 172), (124, 84, 46), (222, 205, 165)


CLOVER = """.....##.##.....
....+######....
....#######....
....###-###....
.##..##-##..##.
+####.#-#.####.
######.-.######
###----#----###
#####-.#.-#####
.###...#...###.
.......##......
........##.....""".split("\n")


class Holder:
    """Quads with their own atlas. at = the body part they move with."""
    def __init__(self, seed):
        self.q, self.px, self.r, self.x, self.y, self.h, self.at = [], np.zeros((AT, AT, 4), np.uint8), np.random.default_rng(seed), 0, 0, 0, "body"

    def tex(self, w, h, kind, col, **o):
        """paints w x h player pixels and returns their place in the atlas"""
        w, h = max(2, round(w * K)), max(2, round(h * K)); c = np.array(col, float); yy, xx = np.mgrid[0:h, 0:w]; edge = np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
        k = 1.10 - .26 * yy / max(1, h - 1); n = self.r.random((h // 2 + 1, w // 2 + 1)).repeat(2, 0).repeat(2, 1)[:h, :w]
        if kind == "leather":
            k = k * (.90 + .18 * n) - .10 * (n > .93); k[(yy == 1) & (edge >= 1)] *= 1.22; k[edge == 0] = .52
        elif kind == "metal":
            k = 1.0 + .22 * np.sin((xx + yy) * .55) - .25 * yy / max(1, h - 1); k[(yy == 0) | (xx == 0)] = 1.32; k[(yy == h - 1) | (xx == w - 1)] = .52
        elif kind == "wood":
            along = xx if w < h else yy; k = .82 + .30 * self.r.random(max(w, h))[along] + .06 * n; k[edge == 0] = .55
        elif kind == "dark": k = np.full((h, w), .5) + .08 * n
        elif kind == "cloth": k = .88 + .16 * ((xx + yy) % 2) - .1 * yy / h; k[edge == 0] = .6
        a = np.zeros((h, w, 4)); a[..., :3] = c * k[..., None]; a[..., 3] = 255
        if o.get("stitch"):
            m = (edge == o["stitch"]) & (((xx + yy) % 4) < 2) & ~((yy == o["stitch"]) & (xx == o["stitch"])); a[m, :3] = (212, 178, 122)
        if o.get("holes"):                                                                                                # a belt's holes, down its middle
            long, mid = (xx, yy == h // 2) if w > h else (yy, xx == w // 2); a[mid & (long % 6 == 3), :3] = c * .3
        if "clover" in o:                                                                                               # a clover pressed into the leather
            x0, y0, ink = (w - len(CLOVER[0])) // 2, (h - len(CLOVER)) // 2 + o["clover"], np.array(o.get("ink", GOLD), float)
            for j, row in enumerate(CLOVER):
                for i, q in enumerate(row):
                    if q != ".": a[y0 + j, x0 + i, :3] = ink * {"#": 1, "+": 1.25, "-": .62}[q]
        if self.x + w + 1 > AT: self.x, self.y, self.h = 0, self.y + self.h + 1, 0
        assert self.y + h <= AT, "atlas full"
        self.px[self.y:self.y + h, self.x:self.x + w] = a.clip(0, 255); r = (self.x / AT, self.y / AT, w / AT, h / AT); self.x += w + 1; self.h = max(self.h, h); return r

    def quad(self, pts, r, n, u0=0, u1=1, v0=0, v1=1):
        self.q.append((self.at, [tuple(p) for p in pts], [(r[0] + u * r[2], r[1] + v * r[3]) for u, v in ((u0, v0), (u0, v1), (u1, v1), (u1, v0))], tuple(n)))

    def bar(self, c, size, kind, col, ax=X, ay=Y, az=Z, faces="fbudlr", **o):
        """a cuboid round c: size along ax (its right), ay (its top), az (its front, which has the pattern)"""
        c = V(c); w, h, d = size; plain = {k: v for k, v in o.items() if k == "stitch" and False}
        for f in faces:
            n, r, u, s, t, e = {"f": (az, ax, ay, w, h, d), "b": (-az, -ax, ay, w, h, d), "u": (ay, ax, -az, w, d, h), "d": (-ay, ax, az, w, d, h), "r": (ax, -az, ay, d, h, w), "l": (-ax, az, ay, d, h, w)}[f]
            m = c + n * e / 2; self.quad([m - r * s / 2 + u * t / 2, m - r * s / 2 - u * t / 2, m + r * s / 2 - u * t / 2, m + r * s / 2 + u * t / 2], self.tex(s, t, kind, col, **(o if f in o.get("show", "f") else plain)), n)

    def box(self, a, b, kind, col, **o): a, b = V(a), V(b); self.bar((a + b) / 2, tuple(b - a), kind, col, **o)

    def strap(self, path, normals, width, thick, col, **o):
        """a flat band along a path; one texture runs its whole length"""
        path = [V(p) for p in path]; L = [0]
        for a, b in zip(path, path[1:]): L.append(L[-1] + (b - a).length)
        face, side = self.tex(L[-1], width, "leather", col, **o), self.tex(min(20, L[-1]), thick, "dark", col); ends = []
        for i, (a, b) in enumerate(zip(path, path[1:])):
            n = V(normals[i]).normalized(); t = (b - a).normalized(); s = n.cross(t) * width / 2; o1, o2 = a + n * thick, b + n * thick; u0, u1 = L[i] / L[-1], L[i + 1] / L[-1]
            self.quad([o1 + s, o1 - s, o2 - s, o2 + s], face, n, u0, u1); self.quad([a - s, a + s, b + s, b - s], face, -n, u0, u1)
            self.quad([a + s, o1 + s, o2 + s, b + s], side, s.normalized()); self.quad([o1 - s, a - s, b - s, o2 - s], side, -s.normalized())

    def ring(self, x0, x1, z0, z1, y, width, thick, col, **o):
        """a belt round a box of the body"""
        e = thick; P = [(x0 - e, y, z1), (x1 + e, y, z1), (x1, y, z1 + e), (x1, y, z0 - e), (x1 + e, y, z0), (x0 - e, y, z0), (x0, y, z0 - e), (x0, y, z1 + e)]
        for a, b, n in ((P[0], P[1], Z), (P[2], P[3], X), (P[4], P[5], -Z), (P[6], P[7], -X)): self.strap([a, b], [n], width, thick, col, **o)

    def buckle(self, c, w, h, col=GOLD, ax=X, ay=Y, az=Z, t=.42):
        c = V(c)
        for s in (-1, 1): self.bar(c + ax * s * (w - t) / 2, (t, h, .5), "metal", col, ax, ay, az, "fudlr"); self.bar(c + ay * s * (h - t) / 2, (w - 2 * t, t, .46), "metal", col, ax, ay, az, "fud")
        self.bar(c + ax * w * .06 + az * .1, (w * .74, t * .8, .5), "metal", col, ax, ay, az, "fudlr")

    def stud(self, c, r=.7, col=GOLD, ax=X, ay=Y, az=Z): self.bar(c, (r, r, .4), "metal", col, ax, ay, az, "fudlr")


R = dict(ax=Z, ay=Y, az=-X)                                    # on the player's right side: its front looks to -X, its right is the player's front
Lf = dict(ax=-Z, ay=Y, az=X)                                   # on the left side
Bk = dict(ax=-X, ay=Y, az=-Z)                                  # on the back


def cradle(h, side, y0, y1, x, thick, col, metal, wide=7.7):
    """an open leather frame for a book on a hip: back plate, cup, a strap over the top corner; the cover stays in sight"""
    A = R if side < 0 else Lf; f = side; o = x + thick + .55                                                          # x = where the leg ends, o = the outside of the book's front
    P = lambda out, y, z: (f * out, y, z)
    h.bar(P(x + .2, (y0 + y1) / 2, 0), (wide, y1 - y0, .4), "leather", col, **A, stitch=1)
    h.bar(P((x + o) / 2 + .1, y0 - .2, 0), (wide + .7, .45, o - x + .3), "leather", col, **A)
    for s in (-1, 1): h.bar(P((x + o) / 2 + .1, y0 + 1.5, s * (wide / 2 + .15)), (.4, 3.4, o - x + .3), "leather", col, **A, stitch=1, show="lr")
    h.bar(P(o + .12, y0 + .75, 0), (wide + .6, 1.9, .4), "leather", col, **A, stitch=1)
    for s in (-1, 1): h.bar(P(o + .2, y0 + .45, s * (wide / 2 - .35)), (1.5, 1.5, .55), "metal", metal, **A); h.bar(P((x + o) / 2 + .1, y0 - .2, s * (wide / 2 - .35)), (1.56, .6, o - x + .66), "metal", metal, **A, faces="dlr")
    y = y1 - 1.25; z = wide / 2 + .1
    h.strap([P(x, y, -z), P(o, y, -z)] if side < 0 else [P(x, y, z), P(o, y, z)], [-Z if side < 0 else Z], .95, .3, DARK); h.strap([P(o, y, -z - .3), P(o, y, z + .3)] if side < 0 else [P(o, y, z + .3), P(o, y, -z - .3)], [(f, 0, 0)], .95, .3, DARK, holes=1); h.strap([P(o, y, z), P(x, y, z)] if side < 0 else [P(o, y, -z), P(x, y, -z)], [Z if side < 0 else -Z], .95, .3, DARK)
    h.buckle(P(o + .42, y, 2.3), 1.7, 1.7, metal, **A, t=.36)
    return o


def book(side, y, x, thick, scale=.627, z=0, roll=0):
    """a closed book flat against a side: its cover looks out"""
    return Matrix.Translation((side * (x + .42 + thick / 2), y, z)) @ Matrix.Rotation(math.radians(roll), 4, "Z") @ Matrix.Rotation(math.radians(90 * side), 4, "Y") @ Matrix.Scale(scale, 4) @ Matrix.Translation((-7.7, -8, -8))


def belt(h, b):
    h.ring(-4.3, 4.3, -2.3, 2.3, 13.1, 1.9, .45, BROWN, stitch=1); h.buckle((0, 13.1, 2.95), 3.2, 2.9)
    for z in (-2.3, 2.3):
        h.strap([(-4.78, 14.6, z), (-4.78, 10.6, z)], [-X], 1.2, .3, DARK); h.stud((-5.2, 11.7, z), .7, **R)
    h.bar((2.7, 13.1, 2.85), (.7, 2.4, .35), "leather", DARK)
    cradle(h, -1, 3.0, 11.6, 4.3, b, BROWN, GOLD)
    h.box((4.8, 9.9, -1.5), (6.5, 13.2, 1.5), "leather", TAN); h.bar((6.65, 12.2, 0), (3.3, 2.0, .35), "leather", BROWN, **Lf, stitch=1); h.stud((6.9, 11.6, 0), .7, **Lf)
    h.at = "leg_r"; h.ring(-4.28, .1, -2.28, 2.28, 5.6, 1.0, .3, DARK, holes=1); h.buckle((-1.6, 5.6, 2.75), 1.7, 1.6, t=.36)
    return book(-1, 7.6, 4.3, b)


def sling(path_side, h, col, width=1.5, e=.3, y=12.6, pad=True):
    """a strap from one shoulder to the other hip, front and back. path_side = the hip (-1 right)"""
    s = path_side; z = 2.3; a, m = (-s * 2.7, 24.3), (s * 4.3, y); F = [(m[0], m[1], z), (a[0], a[1], z), (a[0], a[1], -z), (m[0], m[1], -z)]
    h.strap(F, [Z, Y, -Z], width, e, col, stitch=1)
    d = (V(F[1]) - V(F[0])).normalized(); n = V((0, 0, 1)); mid = V(F[0]) + (V(F[1]) - V(F[0])) * .62
    if pad: h.strap([V(F[0]) + (V(F[1]) - V(F[0])) * .74 + n * .1, V(F[1]) + n * .1 + Y * .1, V(F[2]) - n * .1 + Y * .1, V(F[3]) + (V(F[2]) - V(F[3])) * .74 - n * .1], [Z, Y, -Z], width + .9, .4, DARK, stitch=1)
    h.buckle(mid - d * 3.0 + n * .55, width + .9, 1.7, ax=d.cross(n) * -1, ay=d, t=.4)


def shoulder(h, b):
    sling(-1, h, WINE)
    for z in (-2.3, 2.3): h.strap([(-4.35, 13.3, z), (-4.35, 10.2, z * 1.15)], [-X], 1.2, .3, WINE)
    cradle(h, -1, 2.6, 11.2, 4.3, b, WINE, GOLD); return book(-1, 7.2, 4.3, b)


def satchel(h, b):
    sling(1, h, DARK, 1.6)
    x0, x1, y0, y1, z = 4.4, 8.0, 3.4, 10.6, 4.4
    h.box((x0, y0, -z), (x1, y1, z), "leather", BROWN, faces="fbdlr", stitch=1, show="r"); h.bar(((x0 + x1) / 2, y1 - .35, 0), (2 * z - .8, .1, x1 - x0 - .8), "dark", (60, 40, 30), **Lf, faces="u")
    for s in (-1, 1): h.box((x0 - .1, y0 + 1.2, s * z - (.0 if s > 0 else .5)), (x1 - .4, y1 + .5, s * z + (.5 if s > 0 else .0)), "leather", DARK, stitch=1, show="fb"); h.strap([(5.0, y1, s * (z + .2)), (4.6, 13.2, s * 2.3)], [(0, .2, s)], 1.1, .3, DARK)
    h.box((x1, y0 + .7, -3.2), (x1 + 1.0, y0 + 3.6, 3.2), "leather", TAN, stitch=1, show="r")                              # a pocket in front
    h.bar((x1 + .25, y1 - 1.9, 0), (2 * z + .7, 4.3, .45), "leather", DARK, **Lf, stitch=1, clover=-2); h.bar(((x0 + x1) / 2 + .2, y1 + .3, 0), (2 * z + .7, .45, 2.0), "leather", DARK, **Lf)
    for s in (-1, 1): h.strap([(x1 + .5, y1 - 2.6, s * 3.0), (x1 + 1.1, y0 + 2.3, s * 3.0)], [(1, 0, 0)], .9, .25, TAN); h.buckle((x1 + 1.45, y0 + 3.0, s * 3.0), 1.5, 1.5, **Lf, t=.34)
    return Matrix.Translation((5.4, 9.2, 0)) @ Matrix.Rotation(math.radians(8), 4, "Z") @ Matrix.Rotation(math.radians(90), 4, "Y") @ Matrix.Scale(.627, 4) @ Matrix.Translation((-7.7, -8, -8))


def back(h, b):
    for s in (-1, 1):
        h.strap([(s * 2.8, 13.6, 2.3), (s * 2.8, 24.3, 2.3), (s * 2.8, 24.3, -2.4)], [Z, Y], 1.5, .35, BROWN, stitch=1); h.strap([(s * 2.8, 13.6, 2.3), (s * 4.3, 13.2, 2.3), (s * 4.3, 13.2, -2.4)], [Z, (s, 0, 0)], 1.2, .3, BROWN); h.buckle((s * 2.8, 16.8, 2.9), 2.2, 1.8, STEEL, t=.4)
        h.box((s * 4.4 - .45, 11.6, -3.5), (s * 4.4 + .45, 24.6, -2.5), "wood", WOOD); h.bar((s * 4.4, 24.9, -3.0), (1.2, .8, 1.3), "metal", STEEL)
    h.strap([(-2.8, 19.6, 2.65), (2.8, 19.6, 2.65)], [Z], 1.0, .3, DARK, holes=1); h.buckle((0, 19.6, 3.1), 1.7, 1.6, STEEL, t=.36)
    for y in (12.6, 17.9, 23.2): h.box((-4.2, y - .45, -3.4), (4.2, y + .45, -2.6), "wood", WOOD)
    h.box((-4.4, 11.2, -3.6 - b - .9), (4.4, 11.8, -2.6), "wood", WOOD); h.box((-4.4, 11.6, -3.6 - b - .9), (4.4, 12.7, -3.6 - b - .5), "wood", WOOD)
    zf = -3.5 - b - .15
    for y in (14.6, 21.4): h.strap([(4.1, y, -3.3), (4.1, y, zf)], [X], 1.0, .3, BROWN); h.strap([(4.4, y, zf), (-4.4, y, zf)], [-Z], 1.0, .3, BROWN, holes=1); h.strap([(-4.1, y, zf), (-4.1, y, -3.3)], [-X], 1.0, .3, BROWN); h.buckle((-2.6, y, zf - .5), 1.8, 1.7, STEEL, **Bk, t=.36)
    h.bar((0, 26.2, -3.0), (6.4, 1.7, 1.7), "cloth", (120, 40, 44)); [h.bar((s * 2.1, 26.2, -3.0), (.7, 2.0, 2.0), "leather", BROWN) for s in (-1, 1)]     # a rolled blanket on top
    return Matrix.Translation((0, 18.0, -3.45 - b / 2)) @ Matrix.Rotation(math.radians(180), 4, "Y") @ Matrix.Scale(.70, 4) @ Matrix.Translation((-7.7, -8, -8))


def chain(h, a, b, normal, col=GOLD, size=.95):
    """links, every other one on edge"""
    a, b = V(a), V(b); d = b - a; n = max(2, round(d.length / (size * 1.05))); t = d.normalized(); N = V(normal).normalized(); S_ = t.cross(N).normalized(); w = .26
    for i in range(n):
        c = a + d * ((i + .5) / n); s = S_ if i % 2 else N; o = N if i % 2 else S_; L = size * 1.5
        for f in (-1, 1): h.bar(c + s * f * size * .34, (w, L, w), "metal", col, s, t, o, "fblr"); h.bar(c + t * f * (L / 2 - w / 2), (size * .68, w, w), "metal", col, s, t, o, "fbud")


def chest(h, b):
    sc = .47; bw, bh, bt = 11.4 * sc, 13.6 * sc, b * sc / .627; y, z = 17.2, 2.5
    zf = z + .35 + bt + .25
    h.bar((0, y, z + .12), (bw + .7, bh + .7, .35), "leather", DARK, stitch=1)
    for sx in (-1, 1):
        for sy in (-1, 1):
            cx, cy = sx * (bw / 2 + .1), y + sy * (bh / 2 + .1)
            h.bar((cx - sx * .55, cy, (z + zf) / 2), (1.7, .42, zf - z + .3), "metal", GOLD); h.bar((cx, cy - sy * .55, (z + zf) / 2), (.42, 1.7, zf - z + .3), "metal", GOLD); h.bar((cx - sx * .45, cy - sy * .45, zf), (1.3, 1.3, .36), "metal", GOLD); h.stud((cx - sx * .45, cy - sy * .45, zf + .25), .5, (190, 48, 52))
        chain(h, (sx * (bw / 2), y + bh / 2 + .5, z + .4), (sx * 3.3, 24.4, 2.4), Z); h.bar((sx * 3.3, 24.55, 0), (1.5, .4, 4.9), "leather", DARK); h.stud((sx * 3.3, 24.0, 2.6), 1.1)
        chain(h, (sx * (bw / 2 + .2), y - .6, z + .3), (sx * 4.4, y - 2.4, 2.4), Z, size=.8); chain(h, (sx * 4.45, y - 2.4, 2.3), (sx * 4.45, y - 2.4, -2.4), (sx, 0, 0), size=.8)
    chain(h, (-4.4, y - 2.4, -2.5), (4.4, y - 2.4, -2.5), -Z, size=.8)
    return Matrix.Translation((0, y, z + .35 + bt / 2)) @ Matrix.Scale(sc, 4) @ Matrix.Translation((-7.7, -8, -8))


def thigh(h, b):
    sc = .52; t = b * sc / .627
    h.ring(-4.3, 4.3, -2.3, 2.3, 13.0, 1.4, .4, BLACK, stitch=0, holes=1); h.buckle((0, 13.0, 2.9), 2.4, 2.1, STEEL)
    h.at = "leg_l"
    h.strap([(4.78, 13.4, .8), (4.55, 8.6, .4)], [X], 1.3, .3, BLACK); h.stud((5.15, 12.5, .7), .7, STEEL, **Lf)
    for y in (3.4, 7.0): h.ring(-.1, 4.28, -2.28, 2.28, y, 1.0, .3, BLACK, holes=1); h.buckle((1.7, y, 2.75), 1.6, 1.5, STEEL, t=.34)
    x, o = 4.6, 4.6 + t + .8; y0, y1, z = 1.6, 7.6, 3.35
    h.bar((x + .2, (y0 + y1) / 2 + .8, 0), (2 * z, y1 - y0 + 1.6, .4), "leather", BLACK, **Lf); h.bar(((x + o) / 2 + .1, y0 - .2, 0), (2 * z + .5, .45, o - x + .3), "leather", BLACK, **Lf)
    h.bar((o + .1, (y0 + y1) / 2 - .5, 0), (2 * z + .4, y1 - y0 - 1.0, .4), "leather", BLACK, **Lf, stitch=1, clover=0, ink=STEEL)
    for s in (-1, 1): h.bar(((x + o) / 2 + .1, (y0 + y1) / 2 - .2, s * (z + .1)), (.4, y1 - y0 - .4, o - x + .3), "leather", BLACK, **Lf, stitch=1, show="lr"); h.bar((o + .2, y0 + .35, s * (z - .3)), (1.3, 1.3, .5), "metal", STEEL, **Lf); h.bar((o + .2, y1 - 1.2, s * (z - .1)), (.9, .9, .5), "metal", STEEL, **Lf)
    return Matrix.Translation((x + .5 + t / 2, 6.5, 0)) @ Matrix.Rotation(math.radians(90), 4, "Y") @ Matrix.Scale(sc, 4) @ Matrix.Translation((-7.7, -8, -8))


HOLDERS = dict(belt=belt, shoulder=shoulder, satchel=satchel, back=back, chest=chest, thigh=thigh)


# ---------------------------------------------------------------- pictures
def player(skin):
    """the Minecraft player with its second layer, as rows for preview_clover.obj"""
    rows = []; S_ = skin.size[0] / 64
    def cube(x0, y0, z0, w, h, d, u, v, e):
        a, b = V((x0 - e, y0 - e, z0 - e)), V((x0 + w + e, y0 + h + e, z0 + d + e)); T = lambda *q: [c / 64 for c in q]
        F = {"f": (Z, (a.x, b.y, b.z), (b.x, b.y, b.z), (b.x, a.y, b.z), (a.x, a.y, b.z), u + d, v + d, w, h), "b": (-Z, (b.x, b.y, a.z), (a.x, b.y, a.z), (a.x, a.y, a.z), (b.x, a.y, a.z), u + 2 * d + w, v + d, w, h),
             "r": (-X, (a.x, b.y, a.z), (a.x, b.y, b.z), (a.x, a.y, b.z), (a.x, a.y, a.z), u, v + d, d, h), "l": (X, (b.x, b.y, b.z), (b.x, b.y, a.z), (b.x, a.y, a.z), (b.x, a.y, b.z), u + d + w, v + d, d, h),
             "u": (Y, (a.x, b.y, a.z), (b.x, b.y, a.z), (b.x, b.y, b.z), (a.x, b.y, b.z), u + d, v, w, d), "d": (-Y, (a.x, a.y, b.z), (b.x, a.y, b.z), (b.x, a.y, a.z), (a.x, a.y, a.z), u + d + w, v, w, d)}
        for n, p0, p1, p2, p3, tu, tv, tw, th in F.values():
            for p, (q, r) in zip((p0, p1, p2, p3), ((tu, tv), (tu + tw, tv), (tu + tw, tv + th), (tu, tv + th))): rows.append([*p, q / 64, r / 64, 1, *n])
    for e, o in ((0, 0), (1, 1)):
        cube(-4, 24, -4, 8, 8, 8, 32 * o, 0, .5 * e); cube(-4, 12, -2, 8, 12, 4, 16, 16 + 16 * o, .25 * e); cube(-8, 12, -2, 4, 12, 4, 40, 16 + 16 * o, .25 * e); cube(4, 12, -2, 4, 12, 4, 32 + 16 * o, 48, .25 * e)
        cube(-4, 0, -2, 4, 12, 4, 0, 16 + 16 * o, .25 * e); cube(0, 0, -2, 4, 12, 4, 16 - 16 * o, 48, .25 * e)
    return rows


def rows_of(h): return [[*p, *uv, 1, *n] for _, P, U, n in h.q for p, uv in zip(P, U)]


def shot(dump, out, skin, kind, name, size=900):
    import preview_clover as pc
    layers, glow = pc.load(os.path.join(dump, name + ".txt")); b = np.array(layers["BOOK"]); thick = (b[:, 2].max() - b[:, 2].min()) * .627
    h = Holder(sum(map(ord, kind))); m = HOLDERS[kind](h, thick); print(kind, name, len(h.q), "quads, atlas rows", h.y + h.h, "book", round(thick, 2))
    near, side = {"belt": ((52, 8, 21, 9), 90), "shoulder": ((40, 8, 25, 13), 90), "satchel": ((-46, 10, 25, 13), -90), "back": ((152, 10, 25, 18), 180), "chest": ((18, 6, 19, 18.5), -60), "thigh": ((-52, 8, 21, 8), -90)}[kind]
    for view, (yaw, pitch, wide, cy) in {"near": near, "front": (0, 4, 35, 16), "turned": (side, 4, 35, 16)}.items():
        bpy.ops.wm.read_factory_settings(use_empty=True); sc = bpy.context.scene; sc.render.engine = "CYCLES"; sc.cycles.samples, sc.cycles.use_denoising, sc.cycles.max_bounces, sc.cycles.transparent_max_bounces = 12, False, 0, 40
        sc.render.resolution_x = sc.render.resolution_y = size if view == "near" else size // 2; sc.view_settings.view_transform = "Standard"; sc.world = bpy.data.worlds.new("w"); sc.world.use_nodes = True; sc.world.node_tree.nodes["Background"].inputs[0].default_value = (.17, .30, .48, 1)
        im = bpy.data.images.new("atlas", AT, AT, alpha=True); im.pixels.foreach_set((h.px[::-1].astype("f4") / 255).ravel()); im.pack()
        rot = Matrix.Rotation(math.radians(pitch), 4, "X") @ Matrix.Rotation(math.radians(yaw), 4, "Y"); I = Matrix.Identity(3)
        sk = bpy.data.images.load(os.path.abspath(skin)); tex = bpy.data.images.load(os.path.join(dump, name + ".png")); mr = m.to_3x3().normalized()
        bk = [[*(m @ V(r[:3])), *r[3:6], *(mr @ V(r[6:9]))] for r in layers["BOOK"]]
        for n_, rows, img in (("player", player(sk), sk), ("holder", rows_of(h), im), ("book", bk, tex)):
            o = pc.obj(n_, rows, pc.material(n_ + "m", img, "BOOK", glow), I, True); o.matrix_world = rot @ Matrix.Translation((0, -cy, 0))
        cam = bpy.data.objects.new("cam", bpy.data.cameras.new("cam")); sc.collection.objects.link(cam); sc.camera = cam; cam.location, cam.data.type, cam.data.ortho_scale, cam.data.clip_end = (0, 0, 80), "ORTHO", wide, 200
        sc.render.filepath = os.path.join(out, f"{kind}_{view}.png"); bpy.ops.render.render(write_still=True)


if __name__ == "__main__":
    for a in sys.argv[4:]: k, b = a.split(":"); shot(sys.argv[1], sys.argv[2], sys.argv[3], k, b)
