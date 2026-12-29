"""The shapes of the clover grimoires, modelled in Blender (bpy 5.x): nine kinds of book and fourteen raised emblems, exported as quads for the mod.

Frame of GrimoireBookPlan: units of 1/16 block, front cover +Z, spine at -X, middle (8, 8, 8). A book comes twice: "closed" (what an item draws) and as three pieces, "left" (the front board with
its half of the pages), "right" (the back board) and "spine", which the mod turns on their hinge (CloverPose), so it can stand at any opening. Every quad carries its place on the 256 x 448 picture
that CloverPainter paints for one book. The signs and layouts are in grimoire_designs.py.
    python -B tools/blender/grimoire_clover.py          # writes assets/anime_multiverse/grimoire_clover/mesh.txt
"""
import math
import os
import random
import sys

import bpy  # first: it is what makes bmesh importable
import bmesh

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from grimoire_designs import BACK, FRONT, PAGE_L, PAGE_R, SHAPE, SPINE, bez  # noqa: E402

EDGE, METAL, EMBLEM, PLAIN = (232, 160, 24, 48), (232, 208, 24, 32), (232, 240, 24, 32), (232, 272, 24, 48)
TW, TH = 256, 448
EMBLEM_SIZE = .52


def at(box, u, v):
    """A place in a region (u right, v up, 0..1), kept half a texel off its rim."""
    u, v = min(1, max(0, u)), min(1, max(0, v))
    return (box[0] + .5 + u * (box[2] - 1)) / TW, (box[1] + .5 + (1 - v) * (box[3] - 1)) / TH


def tile(box, scale=6.0):
    """Leather, metal and page edges repeat; a quad stays inside one tile as well as it can."""
    def f(c, n):
        a, b = (c.x + c.z, c.y) if abs(n.y) < .7 else (c.x, c.z)
        return at(box, (a * scale % box[2]) / box[2], (b * scale % box[3]) / box[3])
    return f


class Kit:
    def __init__(self):
        self.q = []                                        # (4 corners, 4 uvs)

    def take(self, bm, uvf, flat=None):
        """flat: one uv place for a whole face (small pieces)."""
        bmesh.ops.triangulate(bm, faces=[f for f in bm.faces if len(f.verts) > 4])
        bmesh.ops.join_triangles(bm, faces=[f for f in bm.faces if len(f.verts) == 3], cmp_seam=False, cmp_sharp=False, cmp_uvs=False, cmp_vcols=False, cmp_materials=False, angle_face_threshold=.02, angle_shape_threshold=3.2)
        bm.normal_update()
        for f in bm.faces:
            vs = [v.co.copy() for v in f.verts]
            if len(vs) == 3: vs.append(vs[2])
            mid = f.calc_center_median()
            self.q.append((vs, [uvf(flat and mid or c, f.normal) for c in vs]))
        bm.free()

    def solid(self, pts, z0, z1, uvf, bevel=0.0, dome=None, open_=False, flat=None):
        """An outline extruded from z0 to z1, its z1 rim bevelled; dome = a raised middle point (x, y, z)."""
        bm = bmesh.new()
        up = z1 > z0
        bm.faces.new([bm.verts.new((x, y, z0)) for x, y in pts])
        r = bmesh.ops.extrude_face_region(bm, geom=bm.faces[:])
        top = [v for v in r["geom"] if isinstance(v, bmesh.types.BMVert)]
        for v in top: v.co.z = z1
        if bevel:
            tops = set(top)
            es = [e for e in bm.edges if e.verts[0] in tops and e.verts[1] in tops and any(any(v not in tops for v in f.verts) for f in e.link_faces)]
            bmesh.ops.bevel(bm, geom=es, offset=bevel, segments=1, affect="EDGES", profile=.5)
        if dome:
            f = max(bm.faces, key=lambda f: (f.calc_center_median().z * (1 if up else -1), f.calc_area()))
            bmesh.ops.poke(bm, faces=[f])["verts"][0].co = dome
        bmesh.ops.recalc_face_normals(bm, faces=bm.faces)
        if open_:                                          # what lies on the cover needs no underside
            bmesh.ops.delete(bm, geom=[f for f in bm.faces if all(abs(v.co.z - z0) < 1e-5 for v in f.verts)], context="FACES")
        self.take(bm, uvf, flat)


class Book:
    def __init__(self, body):
        self.body = body
        self.hw, self.hh, self.gap, self.t, self.cut = SHAPE[body]
        self.x0, self.x1, self.y0, self.y1, self.zb, self.zf = 8 - self.hw, 8 + self.hw, 8 - self.hh, 8 + self.hh, 8 - self.gap, 8 + self.gap

    # ---- boards
    def outline(self, seed):
        X0, X1, Y0, Y1, c = self.x0, self.x1, self.y0, self.y1, self.cut
        if self.body not in ("torn", "bark"):
            if c <= .3: return [(X0, Y0), (X1, Y0), (X1, Y1), (X0, Y1)]
            a = c * .3                                     # a cut corner in two steps reads as round, in one as a facet
            lo, hi = ([(X1 - a, Y0 + a)], [(X1 - a, Y1 - a)]) if self.body != "crystal" else ([], [])
            return [(X0, Y0), (X1 - c, Y0)] + lo + [(X1, Y0 + c), (X1, Y1 - c)] + hi + [(X1 - c, Y1), (X0, Y1)]
        r = random.Random(seed)
        deep = (0, .08, .22, .55, .12) if self.body == "torn" else (0, .10, .24, .16, .05)
        n = 9 if self.body == "torn" else 6
        def rag(a, b, n, ix, iy):
            out = []
            for i in range(n):
                t, d = (i + r.uniform(.2, .8)) / n, r.choice(deep)
                out.append((a[0] + (b[0] - a[0]) * t + ix * d, a[1] + (b[1] - a[1]) * t + iy * d))
            return out
        if self.body == "bark":
            return [(X0, Y0)] + rag((X0, Y0), (X1 - .4, Y0), n, 0, 1) + [(X1 - .25, Y0 + .3)] + rag((X1, Y0 + .4), (X1, Y1 - .4), n + 2, -1, 0) + [(X1 - .3, Y1 - .2)] + rag((X1 - .4, Y1), (X0, Y1), n, 0, -1) + [(X0, Y1)]
        return ([(X0, Y0)] + rag((X0, Y0), (X1 - 1.6, Y0), n, 0, 1) + [(X1 - 1.5, Y0 + .1), (X1 - 1.15, Y0 + .75), (X1 - .55, Y0 + .85), (X1 - .1, Y0 + 1.7)]
                + rag((X1, Y0 + 1.8), (X1, Y1 - 1.0), n + 1, -1, 0) + [(X1 - .2, Y1 - .8), (X1 - .75, Y1 - .55), (X1 - .9, Y1 - .05)] + rag((X1 - 1.0, Y1), (X0, Y1), n, 0, -1) + [(X0, Y1)])

    def board(self, k, sign):
        """sign +1 = the front board (its outside looks to +Z), -1 the back one."""
        z0 = self.zf if sign > 0 else self.zb
        z = z0 + sign * self.t
        box = FRONT if sign > 0 else BACK
        def uvc(c, n):
            u = (c.x - self.x0) / (2 * self.hw)
            if n.z * sign < -.5: return tile(PLAIN)(c, n)  # the inside
            return at(box, u if sign > 0 else 1 - u, (c.y - self.y0) / (2 * self.hh))
        k.solid(self.outline(5 if sign > 0 else 8), z0, z, uvc, {"torn": 0, "crystal": .20, "plate": .12}.get(self.body, .09))
        mt, em = tile(METAL), tile(EMBLEM)
        if self.body == "plate":                           # metal caps on the corners
            for sx in (1, -1):
                for sy in (1, -1):
                    cx, cy = (self.x1 + .07 if sx > 0 else self.x0 - .02), (self.y1 + .07 if sy > 0 else self.y0 - .07)
                    pts = [(cx - sx * a, cy - sy * b) for a, b in ((0, 0), (1.75, 0), (1.45, .55), (.75, .75), (.55, 1.45), (0, 1.75))]
                    k.solid(pts if sx * sy < 0 else pts[::-1], z - sign * (self.t * .8), z + sign * .13, mt, .05, open_=True)
        if self.body == "cord":                            # a cord sewn over the board's edge, five stitches and the line that joins them
            for i in range(5):
                y = self.y0 + .9 + i * (2 * self.hh - 1.8) / 4
                k.solid([(self.x0 - .02, y - .1), (self.x0 + 1.0, y - .1), (self.x0 + 1.0, y + .1), (self.x0 - .02, y + .1)], z, z + sign * .10, mt, open_=True)
            k.solid([(self.x0 + .9, self.y0 + .1), (self.x0 + 1.1, self.y0 + .1), (self.x0 + 1.1, self.y1 - .1), (self.x0 + .9, self.y1 - .1)], z, z + sign * .08, mt, open_=True)

    # ---- the back
    def back(self, k):
        half = self.gap + self.t
        bulge = {"bound": 1.0, "tall": .85, "torn": .6, "silk": .62, "cord": .32, "bone": .55, "plate": .7, "crystal": .9, "bark": 1.05}.get(self.body, .8)
        n = {"crystal": 3, "plate": 4}.get(self.body, 6)
        X0, Y0, Y1, hh = self.x0, self.y0, self.y1, self.hh
        def strip(y0, y1, grow, uvf, sharp=.8, z=0.0):
            bm = bmesh.new()
            p = []
            for i in range(n + 1):
                a = math.pi * i / n
                p.append((X0 + .10 - (bulge + grow) * max(0, math.sin(a)) ** sharp, 8 + z - (half + grow * .6) * math.cos(a)))
            lo, hi = [bm.verts.new((x, y0, q)) for x, q in p], [bm.verts.new((x, y1, q)) for x, q in p]
            for i in range(n): bm.faces.new((lo[i], lo[i + 1], hi[i + 1], hi[i]))
            bm.faces.new(lo[::-1]); bm.faces.new(hi)
            bmesh.ops.recalc_face_normals(bm, faces=bm.faces)
            k.take(bm, uvf)
        off = (.35, .5) if self.body == "torn" else (.02, .02)
        strip(Y0 + off[0], Y1 - off[1], 0, lambda c, nn: at(SPINE, (c.z - (8 - half)) / (2 * half), (c.y - Y0) / (2 * hh)))
        mt, pl = tile(METAL), tile(PLAIN)
        if self.body in ("bound", "plate", "thick", "huge"):
            e = hh - .5
            for y in (-e, -e / 3, e / 3, e): strip(8 + y - .16, 8 + y + .16, .11, mt if self.body in ("plate", "huge") else pl)
        if self.body == "tall":
            for y in (Y0 + .12, Y1 - .12): strip(y - .12, y + .12, .10, mt)
        if self.body == "bark":
            for y, w, g in ((-4.6, .30, .22), (-.6, .42, .30), (3.7, .26, .20)): strip(8 + y - w, 8 + y + w, g, pl, .7)
        if self.body == "bone":                            # vertebrae
            for i in range(8):
                y = Y0 + .95 + i * (2 * hh - 1.9) / 7
                strip(y - .52, y + .52, .10, mt, 2.2); strip(y - .20, y + .20, .55, mt, 1.6)

    # ---- paper
    def block(self, k):
        r, ed = random.Random(3), lambda c, nn: at(EDGE, (c.y if abs(nn.x) > .5 else c.x) * 1.7 % 1, (c.z - self.zb) / (2 * self.gap))
        n, xb = 5, self.x1 - (.35 if self.cut < 1 else .55)
        for i in range(n):
            a, b = self.zb + 2 * self.gap * i / n, self.zb + 2 * self.gap * (i + 1) / n
            q = .32 - .16 * abs(i - 2)
            j = (r.uniform(-.35, .3), r.uniform(-.25, .3), r.uniform(-.25, .3)) if self.body == "torn" else (0, 0, 0)
            x, y0, y1, c = xb - q + j[0], self.y0 + .38 + j[1], self.y1 - .38 - j[2], max(0, self.cut - .35)
            pts = [(self.x0 + .1, y0), (x - c, y0), (x, y0 + c), (x, y1 - c), (x - c, y1), (self.x0 + .1, y1)] if c > .3 else [(self.x0 + .1, y0), (x, y0), (x, y1), (self.x0 + .1, y1)]
            bm = bmesh.new()                               # only its rims show
            lo, hi = [bm.verts.new((*p, a)) for p in pts], [bm.verts.new((*p, b)) for p in pts]
            for m in range(len(pts) - 1): bm.faces.new((lo[m], lo[m + 1], hi[m + 1], hi[m]))
            k.take(bm, ed)

    def half_pages(self, k, side):
        """The pages of one half lie on the board's inside and face the reader."""
        zi, up = (self.zb, 1) if side > 0 else (self.zf, -1)
        n, th, rag = 8, self.gap - .06, random.Random(11 + side)
        px0, px1 = self.x0 - .62, self.x1 - .4             # the paper runs into the gutter, so the two pages meet
        xs = [px0 + (px1 - px0) * i / n for i in range(n + 1)]
        hs = [zi + up * th * (.10 + .90 * min(1, (i / n) * 3.2) ** .5) - up * .12 * (i / n) for i in range(n + 1)]
        y0, y1, c = self.y0 + .38, self.y1 - .38, max(0, self.cut - .35)
        cut = [(rag.choice((0, .1, .3, .05)), rag.choice((0, .1, .25, .4))) if self.body == "torn" else (0, 0) for _ in xs]
        if c > .3:
            xs[n - 1] = px1 - c; cut[n] = (c, c)
        box = PAGE_R if side > 0 else PAGE_L
        bm = bmesh.new()
        lo, hi = [bm.verts.new((x, y0 + q[0], h)) for x, h, q in zip(xs, hs, cut)], [bm.verts.new((x, y1 - q[1], h)) for x, h, q in zip(xs, hs, cut)]
        for i in range(n): bm.faces.new((lo[i], lo[i + 1], hi[i + 1], hi[i]) if up > 0 else (lo[i], hi[i], hi[i + 1], lo[i + 1]))
        def uvp(c, nn):
            u = (c.x - px0) / (px1 - px0)
            return at(box, u if side > 0 else 1 - u, (c.y - y0) / (y1 - y0))
        k.take(bm, uvp)
        b = bmesh.new()                                    # the block's three visible edges
        l2, h2 = [b.verts.new((x, y0 + q[0], h)) for x, h, q in zip(xs, hs, cut)], [b.verts.new((x, y1 - q[1], h)) for x, h, q in zip(xs, hs, cut)]
        l0, h0 = [b.verts.new((x, y0 + (q[0] if c > .3 else 0), zi)) for x, q in zip(xs, cut)], [b.verts.new((x, y1 - (q[1] if c > .3 else 0), zi)) for x, q in zip(xs, cut)]
        for i in range(n):
            b.faces.new((l0[i], l0[i + 1], l2[i + 1], l2[i])); b.faces.new((h0[i], h2[i], h2[i + 1], h0[i + 1]))
        b.faces.new((l0[n], h0[n], h2[n], l2[n]))
        bmesh.ops.recalc_face_normals(b, faces=b.faces)
        k.take(b, lambda c, nn: at(EDGE, (c.y if abs(nn.x) > .5 else c.x) * 1.7 % 1, abs(c.z - zi) / self.gap))


# ------------------------------------------------------------------ emblems: outlines about (0, 0), y up, about 2.4 in radius
def leaf(angle, size, n=3, wide=1.0):
    """A clover leaf: a heart with its point at the middle, turned by angle (0 = up)."""
    half = bez((0, .12), (.30, .42), (.86, .62), (.80, 1.12), n + 1) + bez((.80, 1.12), (.74, 1.52), (.20, 1.56), (0, 1.22), n + 1)[1:]
    c, s = math.cos(-angle), math.sin(-angle)
    half = [(x * wide, y) for x, y in half]
    return [((x * c - y * s) * size, (x * s + y * c) * size) for x, y in half + [(-x, y) for x, y in reversed(half[1:-1])]]


def spade(k=1.0, dx=0.0, dy=0.0):
    half = bez((0, 2.35), (.35, 1.35), (1.95, .75), (1.95, -.45), 5) + bez((1.95, -.45), (1.95, -1.55), (.65, -1.6), (.28, -.75), 4)[1:] + [(.42, -1.65), (.95, -2.2)]
    return [(x * k + dx, y * k + dy) for x, y in (half + [(-x, y) for x, y in reversed(half[1:])])]


def split(right, gap=.16):
    """The right half of a sign, broken off along a crack, and its left twin."""
    top, bot = right[0][1], right[-1][1]
    crack = [(.42 * (1 if i % 2 else -1), bot + (top - bot) * i / 5) for i in range(1, 5)]
    r = [(x + gap, y) for x, y in right + crack]
    l = [(-x - gap, y - .25) for x, y in right] + [(x - gap, y - .25) for x, y in crack]
    return [r, l]


def loops(shape):
    pi = math.pi
    heart = [(x, y - 2.15) for x, y in leaf(0, 2.75, 4)]
    # a clover hangs together: the leaves meet in a small knot, and the stem grows out of it with a bend
    knot = lambda r: [(r * math.cos(i * pi / 4), r * math.sin(i * pi / 4)) for i in range(8)]
    stem = lambda end, w: bez((-w, .1), (-w, -.9), (-w * .6, -1.6), (.30, end), 4) + bez((.30 + 2.6 * w, end + .06), (w * 1.6, -1.6), (w, -.9), (w, .1), 4)
    if shape == "THREE_LEAF": return [stem(-2.75, .15), knot(.34)] + [leaf(a, 1.62) for a in (0, 2 * pi / 3.3, -2 * pi / 3.3)]
    if shape == "FOUR_LEAF": return [stem(-3.0, .15), knot(.36)] + [[(x + .20 * math.sin(a), y + .20 * math.cos(a)) for x, y in leaf(a, 1.62, wide=.90)] for a in (pi / 4 + i * pi / 2 for i in range(4))]
    if shape == "FIVE_LEAF": return [stem(-3.2, .14), knot(.50)] + [[(x + .30 * math.sin(a), y + .30 * math.cos(a)) for x, y in leaf(a, 1.95, 4, .74)] for a in (i * 2 * pi / 5 for i in range(5))]
    if shape == "SPADE": return [spade()]
    if shape == "DOUBLE_SPADE": return [spade(.68, -1.35, .35), spade(.68, 1.35, -.35)]
    if shape == "TRIPLE_SPADE": return [spade(.60, 0, 1.15), spade(.60, -1.4, -1.0), spade(.60, 1.4, -1.0)]
    if shape == "HEART": return [heart]
    if shape == "TWO_HEART": return [[(x * .66 - 1.05, y * .66 + .45) for x, y in heart], [(x * .66 + 1.05, y * .66 - .45) for x, y in heart]]
    if shape == "CRACKED_HEART": return split(heart[:len(heart) // 2 + 1][::-1])
    if shape == "DIAMOND": return [[(0, 2.5), (1.75, 0), (0, -2.5), (-1.75, 0)]]
    if shape == "FIVE_SIDED": return [[(2.25 * math.cos(pi / 2 - i * 2 * pi / 5), 2.25 * math.sin(pi / 2 - i * 2 * pi / 5)) for i in range(5)]]
    if shape == "CRACKED_DIAMOND": return split([(0, 2.5), (1.75, 0), (0, -2.5)])
    ray = lambda a, r0, r1, w: [(r0 * math.cos(a) - w * math.sin(a), r0 * math.sin(a) + w * math.cos(a)), (r1 * math.cos(a), r1 * math.sin(a)), (r0 * math.cos(a) + w * math.sin(a), r0 * math.sin(a) - w * math.cos(a))]
    if shape == "BLACK_MAGIC": return [leaf(i * 2 * pi / 5, 1.22) for i in range(5)] + [ray(pi / 2 + (i + .5) * 2 * pi / 5, 1.2, 3.0, .30) for i in range(5)]
    if shape == "GOD_TIER": return [leaf(pi / 4 + i * pi / 2, 1.22) for i in range(4)] + [ray(i * pi / 4, 1.95, 3.1 if i % 2 == 0 else 2.7, .32) for i in range(8)]
    raise ValueError(shape)


EMBLEMS = ("THREE_LEAF", "FOUR_LEAF", "FIVE_LEAF", "SPADE", "DOUBLE_SPADE", "TRIPLE_SPADE", "HEART", "TWO_HEART", "CRACKED_HEART", "DIAMOND", "FIVE_SIDED", "CRACKED_DIAMOND", "BLACK_MAGIC", "GOD_TIER")


def emblem(k, shape):
    """Raised pieces with a ridge, standing on the plane z = 0 (the mod sets them on the front board)."""
    em = lambda c, n: at(EMBLEM, (c.x - 6.2) / 3.6, (c.y - 6.2) / 3.6)
    for i, lp in enumerate(loops(shape)):
        pts = [(8 + x * EMBLEM_SIZE, 8 + y * EMBLEM_SIZE) for x, y in lp]
        area = sum(a[0] * b[1] - b[0] * a[1] for a, b in zip(pts, pts[1:] + pts[:1]))
        if area < 0: pts.reverse()
        mx, my = sum(p[0] for p in pts) / len(pts), sum(p[1] for p in pts) / len(pts)
        k.solid(pts, 0, .16, em, dome=None if i == 0 and shape in ("THREE_LEAF", "FOUR_LEAF", "FIVE_LEAF") else (mx, my, .34), open_=True)


def write(fh, name, k):
    fh.write("part %s\n" % name)
    for vs, uv in k.q:
        fh.write("q " + " ".join("%.3f %.3f %.3f %.5f %.5f" % (*v, *t) for v, t in zip(vs, uv)) + "\n")
    return len(k.q)


def main(path):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as fh:
        fh.write("# written by tools/blender/grimoire_clover.py (Blender %s). body: half width, half height, half page block, board\n" % bpy.app.version_string)
        for body in SHAPE:
            b = Book(body)
            fh.write("body %s %.3f %.3f %.3f %.3f\n" % (body, b.hw, b.hh, b.gap, b.t))
            n = {}
            k = Kit(); b.board(k, 1); b.board(k, -1); b.back(k); b.block(k); n["closed"] = write(fh, body + ".closed", k)
            k = Kit(); b.board(k, 1); b.half_pages(k, -1); n["left"] = write(fh, body + ".left", k)
            k = Kit(); b.board(k, -1); b.half_pages(k, 1); n["right"] = write(fh, body + ".right", k)
            k = Kit(); b.back(k); n["spine"] = write(fh, body + ".spine", k)
            print(body, n, "open", n["left"] + n["right"] + n["spine"])
        for e in EMBLEMS:
            k = Kit(); emblem(k, e); print(e, write(fh, "emblem." + e, k))


if __name__ == "__main__":
    main(sys.argv[1] if len(sys.argv) > 1 else os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "src/main/resources/assets/anime_multiverse/grimoire_clover/mesh.txt"))
