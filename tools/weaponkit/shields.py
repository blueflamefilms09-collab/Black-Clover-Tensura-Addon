"""Numbers 243 to 256, the shields (owner, 2026-12-28: "Put the shields in").
A real shield first (kites and heaters curved; round, slab and odd shapes flat; raised rim, boss or emblem, straps and a grip behind), the picture of the old original built on it in relief.
Look: python -B maces.py <model dir> <sheet.png> --shields [--hand]"""
from poles3 import *

V3 = lambda *p: np.array(p, float)


class Sh:
    """A curved face from an outline: rows of (y, half width) from the bottom up. The front is +z, the grip behind."""

    def __init__(self, seed, rows, col, rim, back="5A3A24", bulge=6.0, th=3.0, fine=20, cols=8, edge=2.4):
        w = self.w = H(seed); self.n, self.bulge, self.th = seed, bulge, th; back, wood = BACK_PAINT.get(seed, (back, "wood"))
        ys, hw = np.array([r[0] for r in rows], float), np.array([r[1] for r in rows], float); self.ys, self.hw, self.W = ys, hw, hw.max()
        Y = []
        for y in np.unique(np.r_[ys, np.linspace(ys[0], ys[-1], fine)]):      # no slivers: rows closer than 3 are one
            if not Y or y - Y[-1] > 3 or y == ys[-1]: Y.append(y)
        self.col = col
        T = np.linspace(-1, 1, cols + 1)
        for y0, y1 in zip(Y, Y[1:]):
            a0, a1 = self.half(y0), self.half(y1)
            for t0, t1 in zip(T, T[1:]):
                c = col((t0 + t1) / 2 * (a0 + a1) / 2, (y0 + y1) / 2) if callable(col) else col
                h, n = max(2, int(round(y1 - y0))), max(2, int(round((t1 - t0) * max(a0, a1))))
                P = [V3(t * a, y, self.z(t * a) + th / 2) for t, a, y in ((t0, a0, y0), (t1, a0, y0), (t1, a1, y1), (t0, a1, y1))]
                w.face_(P, h, n, c, "sheet", V3(0, 0, 1), "plate", 0, int(t0 * 8))
            for t0, t1 in zip(T[::2], T[2::2]):                              # the back is half as fine: it is all one wood
                P = [V3(t * a, y, self.z(t * a) - th / 2) for t, a, y in ((t0, a0, y0), (t1, a0, y0), (t1, a1, y1), (t0, a1, y1))]
                w.face_(P, max(2, int(round(y1 - y0))), max(2, int(round((t1 - t0) * max(a0, a1)))), back, wood, V3(0, 0, -1), "plate", 0, 1)
            for s in (-1, 1):
                P = [V3(s * a, y, self.z(s * a) + z) for a, y, z in ((a0, y0, -th / 2), (a0, y0, th / 2), (a1, y1, th / 2), (a1, y1, -th / 2))]
                w.face_(P, max(2, int(round(y1 - y0))), 3, rim, "plain", V3(s, 0, 0), "rim", 0, 0)
        # the raised rim all round
        L = [V3(-a, y, self.z(a) + th / 2) for y, a in zip(ys, hw)]; R_ = [V3(a, y, self.z(a) + th / 2) for y, a in zip(ys, hw)]
        top = [V3(x, ys[-1], self.z(x) + th / 2) for x in np.linspace(-hw[-1], hw[-1], 9)]; bot = [V3(x, ys[0], self.z(x) + th / 2) for x in np.linspace(-hw[0], hw[0], 5)]
        for line in (L, R_, top, bot):
            for a, b in zip(line, line[1:]):
                if np.linalg.norm(b - a) > .5: w.rod(a, b, edge, edge, rim, "steel", "rim", 4, caps=False)
    def half(self, y): return float(np.interp(y, self.ys, self.hw))

    def z(self, x): return -self.bulge * (x / self.W) ** 2

    def at(self, x, y, up=0.0): return V3(x, y, self.z(x) + self.th / 2 + up)

    def line(self, pts, r, c, glow=0, up=None, part="relief", kind="steel", r1=None, sides=4):
        """A raised line lying on the face, through (x, y) points; long parts are cut so they follow the curve."""
        P = [V3(*pts[0], 0)]
        for p in pts[1:]:
            a, b = P[-1], V3(*p, 0); n = max(1, int(abs(b[0] - a[0]) // 12) + 1); P += [a + (b - a) * (k + 1) / n for k in range(n)]
        m = len(P) - 1; r1 = r if r1 is None else r1
        for k, (a, b) in enumerate(zip(P, P[1:])):
            if np.linalg.norm(b - a) > .3: self.w.rod(self.at(a[0], a[1], r * .6 if up is None else up), self.at(b[0], b[1], r * .6 if up is None else up), r + (r1 - r) * k / m, r + (r1 - r) * (k + 1) / m, c, kind, part, sides, glow, caps=k in (0, m - 1))

    def poly(self, pts, c, up=1.6, glow=0, part="relief", kind="sheet", side=None):
        """A raised flat piece with a convex outline (x, y), standing `up` off the face."""
        P = [V3(*p, 0) for p in pts]; mid = sum(P) / len(P); F = [self.at(p[0], p[1], up) for p in P]; B = [self.at(p[0], p[1], 0) for p in P]; m = self.at(mid[0], mid[1], up + .2)
        size = max(2, int(round(np.ptp([p[1] for p in P]))))
        for k in range(len(P)):
            j = (k + 1) % len(P)
            self.w.face_([m, F[k], F[j], F[j]], size, size, c, kind, V3(0, 0, 1), part, glow, k)
            d = P[j] - P[k]; self.w.face_([B[k], B[j], F[j], F[k]], 2, max(2, int(round(np.linalg.norm(d)))), side or lt(c, .25), "plain", V3(d[1], -d[0], 0), part, 0, 0)

    def oval(self, x, y, rx, ry, c, up=1.6, glow=0, n=10, **k): self.poly([(x + rx * math.cos(2 * math.pi * i / n), y + ry * math.sin(2 * math.pi * i / n)) for i in range(n)], c, up, glow, **k)

    def hoop(self, x, y, r, wire, c, glow=0, a0=0, a1=360, n=16, ry=None, up=None):
        self.line([(x + r * math.cos(t), y + (r if ry is None else ry) * math.sin(t)) for t in np.radians(np.linspace(a0, a1, n + 1))], wire, c, glow, up)

    def boss(self, x, y, r, c, gem=None, glow=200):
        o = self.at(x, y, 0)
        for k in range(3):
            a, b = k / 3 * math.pi / 2, (k + 1) / 3 * math.pi / 2
            self.w.rod(o + (0, 0, r * .6 * math.sin(a)), o + (0, 0, r * .6 * math.sin(b)), r * math.cos(a), max(.3, r * math.cos(b)), c, "steel", "boss", 10, caps=k == 0)
        if gem: self.w.rod(o + (0, 0, r * .5), o + (0, 0, r * .6 + 2), r * .5, r * .25, gem, "plain", "gem", 8, glow)

    def studs(self, pts, r, c, glow=0):
        for x, y in pts: self.w.rod(self.at(x, y, 0), self.at(x, y, r), r, r * .5, c, "steel" if not glow else "plain", "stud", 6, glow)

    def out(self, x, y, x2, y2, r, c, glow=0, z=0.0, part="spur"):
        """A horn, spur or flame standing out past the edge."""
        self.w.rod((x, y, self.z(min(abs(x), self.W)) + z), (x2, y2, self.z(min(abs(x2), self.W)) + z), r, .2, c, "steel", part, 6, glow)

    # ---- the back (owner, 2026-12-28: "the backs can have different designs"; straps only on a few)
    def bat(self, x, y, up=0.0): return V3(x, y, self.z(x) - self.th / 2 - up)

    def bline(self, pts, r, c, glow=0, kind="steel", sides=4):
        for (x0, y0), (x1, y1) in zip(pts, pts[1:]):
            m = max(1, int(abs(x1 - x0) // 12) + 1); P = [self.bat(x0 + (x1 - x0) * k / m, y0 + (y1 - y0) * k / m, r * .6) for k in range(m + 1)]
            for a, b in zip(P, P[1:]): self.w.rod(a, b, r, r, c, kind, "back", sides, glow, caps=False)

    def bhoop(self, x, y, r, wire, c, glow=0, a0=0, a1=360, n=14): self.bline([(x + r * math.cos(t), y + r * math.sin(t)) for t in np.radians(np.linspace(a0, a1, n + 1))], wire, c, glow)

    def bpoly(self, pts, c, up=1.0, glow=0, kind="sheet"):
        m = self.bat(sum(p[0] for p in pts) / len(pts), sum(p[1] for p in pts) / len(pts), up + .2); F = [self.bat(x, y, up) for x, y in pts]; size = max(2, int(round(np.ptp([p[1] for p in pts]))))
        for k in range(len(F)): self.w.face_([m, F[k], F[(k + 1) % len(F)], F[(k + 1) % len(F)]], size, size, c, kind, V3(0, 0, -1), "back", glow, k)

    def boval(self, x, y, rx, ry, c, up=1.0, glow=0, n=10): self.bpoly([(x + rx * math.cos(2 * math.pi * i / n), y + ry * math.sin(2 * math.pi * i / n)) for i in range(n)], c, up, glow)

    def bstuds(self, pts, r, c, glow=0):
        for x, y in pts: self.w.rod(self.bat(x, y), self.bat(x, y, r), r, r * .5, c, "steel" if not glow else "plain", "back", 6, glow)

    def span(self): h = self.ys[-1] - self.ys[0]; return self.ys[0] + h * .42, self.ys[0] + h * .72

    def grip(self, c="6A4426", kind="wrap", post="3A2414", r=2.6, across=False):
        lo, hi = self.span(); mid = (lo + hi) / 2; ends = [(-12, mid), (12, mid)] if across else [(0, lo), (0, hi)]
        self.w.rod((*ends[0], -7.5), (*ends[1], -7.5), r, r, c, kind, "handle", 8)
        for x, y in ends: self.w.rod((x, y, -7.5), (x, y, self.z(x) - self.th / 2), 1.8, 2.4, post, "cord", "handle", 6)

    def cords(self, c="3A2414"):
        lo, hi = self.span()
        for y in (lo - 4, hi + 6): self.w.rod((-self.half(y) * .5, y, self.z(self.half(y) * .5) - self.th / 2 - .6), (self.half(y) * .5, y, self.z(self.half(y) * .5) - self.th / 2 - .6), 1.1, 1.1, c, "cord", "handle", 4)

    def done(self):
        BACKS[self.n](self); return self.w, self.ys[-1] + 4


STRAPPED = ("bastion_aegis", "heros_shield", "hylian_hero_shield", "magebane_shield")      # arm straps are these four's signature; the rest are held by their own grip
BACK_PAINT = {243: ("221830", "stone"), 244: ("7A7E88", "stone"), 245: ("1E1420", "sheet"), 246: ("D4E6EE", "sheet"), 247: ("EEEADC", "sheet"), 248: ("8A5A34", "wood"), 249: ("2A3E78", "sheet"),
              250: ("8A6E24", "sheet"), 251: ("3A424C", "sheet"), 252: ("6E6656", "stone"), 253: ("C4CED8", "sheet"), 254: ("8A4A28", "sheet"), 255: ("3A2A18", "sheet")}


def b243(s):      # one watching eye, its veins running in from the edges
    for x in (-1, 1):
        for p in ([(x * 30, 96), (x * 19, 89), (x * 9, 90)], [(x * 32, 66), (x * 21, 72), (x * 9, 86)], [(x * 13, 36), (x * 17, 56), (x * 6, 82)]): s.bline(p, 1, "8A4AD0", 170)
    s.boval(0, 89, 11, 6.4, "D89AFF", 1.4, 220); s.boval(0, 89, 2.2, 6, "160820", 2.2); s.bhoop(0, 89, 13, 1.2, "56447A")
    s.grip("D8D0C0", "plain", "56447A", 2.8)
    for y in s.span(): s.w.ball((0, y, -7.5), 3.6, "EDE6D8", "plain", "handle", 0, rows=3)


def b244(s):      # the inside of a castle gate: crossed beams and iron
    for x in (-1, 1): s.bline([(x * 26, 34), (-x * 26, 96)], 3, "7A5030", kind="wrap")
    s.bline([(-30, 98), (30, 98)], 2.6, "5A3A24", kind="wrap"); s.bstuds([(0, 65), (-26, 34), (26, 34), (-26, 96), (26, 96), (-14, 98), (14, 98)], 3, "C8CCD4")
    s.grip(); s.cords()


def b245(s):      # held by the black sword's own hilt
    for x in (-1, 1):
        for p in ([(x * 3, 76), (x * 12, 83), (x * 10, 90), (x * 22, 94)], [(x * 4, 60), (x * 18, 68), (x * 22, 80)], [(x * 3, 40), (x * 13, 46), (x * 14, 30)]): s.bline(p, .9, "FF4FA8", 220)
    lo, hi = s.span(); s.grip("3A1E3A", "wrap", "17101C", 2.6)
    for x in (-1, 1): s.w.rod((0, hi + 3, -7.5), (x * 15, hi + 7, -7.5), 3, .8, "6A3A62", "steel", "handle", 6)
    s.w.ball((0, lo - 5, -7.5), 4, "FF4FA8", "plain", "handle", 220, rows=3)


def b246(s):      # the pearl inside of a shell, a coral branch to hold
    for a in (-48, -32, -16, 0, 16, 32, 48): s.bline([(0, 26), (30 * math.sin(math.radians(a)) * 1.2, 26 + 66 * math.cos(math.radians(a)))], 1.1, "8FC4E0", 60)
    s.boval(0, 27, 8, 6, "F4FAFF", 1.6, 120)
    s.grip("F0785A", "stone", "D8603F", 3)
    for y, x in ((48, 7), (58, -7), (66, 6)): s.w.rod((0, y, -7.5), (x, y + 6, -8), 1.8, .7, "FF9A78", "stone", "handle", 5)


def b247(s):      # a halo and a four-point star, a gold grip
    s.bhoop(0, 81, 12, 1.6, "E0BE5A", 190, n=16)
    s.bpoly([(0, 93), (3.6, 81), (0, 69), (-3.6, 81)], "E0BE5A", 1.4, 160); s.bpoly([(-11, 81), (0, 84.6), (11, 81), (0, 77.4)], "E0BE5A", 1.8, 160)
    s.grip("E0BE5A", "steel", "C89A30", 2.2)


def b248(s):      # leather pad on warm wood, a small silver maze stitched above
    s.bpoly([(-17, 38), (17, 38), (19, 76), (-19, 76)], "5A2E18", .8)
    for r, gap in ((10, 40), (5.5, 220)): s.bhoop(0, 88, r, .9, "D8E4F0", a0=gap, a1=gap + 290)
    s.bstuds([(x, y) for x in (-15, 15) for y in (41, 57, 73)], 1.8, "D8E4F0"); s.grip(); s.cords()


def b249(s):      # brown leather pad, three gold triangles of the royal crest
    s.bpoly([(-18, 36), (18, 36), (22, 76), (-22, 76)], "6E4024", .8)
    for x, y in ((0, 90), (-6, 80), (6, 80)): s.bpoly([(x - 6, y), (x + 6, y), (x, y + 10)], "FFCC3A", 1.6, 110)
    s.bstuds([(x, y) for x in (-19, 19) for y in (40, 72)], 2, "C8CEDC"); s.grip("4A2A18"); s.cords("5A3014")


def b250(s):      # no straps: a brass arm cuff and the green gem's socket
    s.bhoop(0, 46, 33, 2, "D8AA3A", n=14); s.boval(0, 82, 6.5, 6.5, "40E080", 1.6, 220); s.bhoop(0, 82, 8.5, 1.6, "D8AA3A")
    lo, hi = s.span()
    for y in (lo - 3, hi + 2):
        P = [(-13, y, -2), (-9, y, -9), (9, y, -9), (13, y, -2)]
        for a, b in zip(P, P[1:]): s.w.rod(a, b, 2.4, 2.4, "C89A30", "steel", "handle", 6)
    s.grip("1E2A5A", "wrap", "D8AA3A")


def b251(s):      # iron plates and the sign of broken magic
    for y in (30, 56, 98): s.bline([(-30, y), (30, y)], .9, "1C2026")
    s.bhoop(0, 82, 12, 1.3, "8FFFF0", 200, a0=75, a1=375); s.bline([(-11, 71), (11, 93)], 1.8, "8FFFF0", 220)
    s.bstuds([(sx * 27, y) for sx in (-1, 1) for y in (36, 62, 92)], 2.4, "B08050"); s.grip("2A2E34"); s.cords("20242A")


def b252(s):      # a handhold hewn out of the standing stone, one rune, moss
    s.bpoly([(-15, 40), (15, 40), (17, 80), (-17, 80)], "3A342C", .6, kind="stone")
    for p in ([(0, 86), (0, 106)], [(0, 101), (7, 95), (0, 90)], [(0, 101), (-7, 95)]): s.bline(p, 1.4, "FFC060", 230)
    for x, y in ((-22, 12), (20, 30), (-24, 88), (16, 6)): s.boval(x, y, 7, 3.4, "647C34", 1.2)
    s.grip("8A7E6C", "stone", "6E6252", 4)


def b253(s):      # the sword's blue eye and winged guard, its hilt to hold
    for x in (-1, 1): s.bpoly([(x * 6, 93), (x * 24, 103), (x * 21, 90), (x * 8, 85)], "E0B440", 1.2)
    s.bhoop(0, 91, 10, 1.8, "E0B440"); s.boval(0, 91, 7, 7, "5AE8F0", 1.8, 230)
    lo, hi = s.span(); s.grip("2C3440", "wrap", "5A6A76")
    for x in (-1, 1): s.w.rod((0, hi + 2, -7.5), (x * 13, hi - 3, -7.5), 2.8, .8, "E0B440", "steel", "handle", 6)
    s.w.ball((0, lo - 4, -7.5), 3.4, "5AE8F0", "plain", "handle", 200, rows=3)


def b254(s):      # copper coils round a fist grip
    for r in (17, 27, 37): s.bhoop(0, 46, r, 1.7, "F09048", 60 if r == 17 else 0, n=10)
    for k in range(4): a = math.pi / 2 * k + .8; s.bline([(17 * math.cos(a), 46 + 17 * math.sin(a)), (37 * math.cos(a + .2), 46 + 37 * math.sin(a + .2))], 1, "8FE8FF", 220)
    s.grip("22385E", "wrap", "8AA0C4", 3, across=True)


def b255(s):      # the open clockwork, a winding key to hold
    for x, y, r, n in ((-13, 62, 11, 9), (11, 72, 8, 7), (11, 38, 12, 10)):
        s.bhoop(x, y, r, 1.5, "D8A840", n=8); s.bstuds([(x, y)], 2.2, "FFE9A0")
        for k in range(n): a = 2 * math.pi * k / n; s.bline([(x + r * math.cos(a), y + r * math.sin(a)), (x + (r + 3) * math.cos(a), y + (r + 3) * math.sin(a))], 1.1, "D8A840")
    s.grip("B8862E", "steel", "8A6020")
    hi = s.span()[1]
    for x in (-1, 1):
        P = [(0, hi, -7.5), (x * 9, hi + 9, -7.5), (x * 11, hi + 2, -7.5), (0, hi, -7.5)]
        for a, b in zip(P, P[1:]): s.w.rod(a, b, 1.6, 1.6, "FFD060", "steel", "handle", 5)


BACKS = {243: b243, 244: b244, 245: b245, 246: b246, 247: b247, 248: b248, 249: b249, 250: b250, 251: b251, 252: b252, 253: b253, 254: b254, 255: b255}


def aegis_of_the_abyss():
    """243. A black shield carved as a snarling demon, horns out of its brow, its open mouth holding a galaxy."""
    K, E, P_, W_, G = "241C30", "7A66A0", "B070FF", "E8E2F4", "56447A"
    s = Sh(243, [(0, 1), (14, 13), (34, 24), (60, 32), (84, 36), (100, 33), (104, 22)], K, E, bulge=8)
    for sx in (-1, 1):
        s.poly([(sx * 3, 76), (sx * 14, 84), (sx * 31, 92), (sx * 28, 84), (sx * 12, 74)], G, 4.4)                 # the heavy brow
        s.poly([(sx * 8, 72), (sx * 14, 79), (sx * 25, 80), (sx * 22, 71), (sx * 14, 69)], "0C0814", 1)
        s.oval(sx * 16, 74.5, 4.6, 3, "D89AFF", 2.2, 230); s.oval(sx * 15.6, 74.5, 1.1, 2.8, "180A28", 2.9)
        for a, b, c_, d, r in ((24, 100, 40, 108, 6), (40, 108, 46, 122, 4.4), (46, 122, 38, 134, 2.6)): s.w.rod(V3(sx * a, b, -2), V3(sx * c_, d, -2), r, r * .62 if d < 134 else .2, "4A3A60", "stone", "horn", 7)
        s.line([(sx * 4, 66), (sx * 15, 60), (sx * 27, 63)], 2.2, G)                                               # cheek
        s.line([(sx * 26, 44), (sx * 30, 70)], 1.6, G)
    s.poly([(-5, 56), (0, 76), (5, 56), (0, 53)], G, 4.6)                                                           # nose
    M_ = [(-20, 46), (-12, 54), (0, 50), (12, 54), (20, 46), (15, 30), (0, 20), (-15, 30)]
    s.poly(M_, "1A0A34", .8, 90, side="5A2A8A"); s.line(M_ + [M_[0]], 2.4, G)
    s.oval(0, 36, 14.5, 10.5, "4A1E98", 1.3, 190, 12); s.oval(0, 36.5, 10, 7, "7A3AD8", 1.8, 215); s.oval(1, 37.5, 5, 3.6, "C89AFF", 2.3, 240)
    s.line([(-14, 32), (-8, 44), (3, 46), (12, 40), (9, 30), (0, 28), (-6, 33)], .9, "E8D0FF", 235, 2.8)          # the spiral of the galaxy
    s.studs([(-8, 30), (7, 45), (12, 34), (-11, 42), (3, 26), (-2, 46)], 1, "FFFFFF", 240)
    for x, y, x2, y2 in ((-15, 52, -13, 42), (-6, 52, -6, 45), (6, 52, 6, 45), (15, 52, 13, 42), (-12, 27, -10, 36), (0, 21, 0, 30), (12, 27, 10, 36)): s.w.rod(s.at(x, y, 3), s.at(x2, y2, 3), 2.2, .2, W_, "plain", "fang", 5)
    s.poly([(-7, 10), (0, 18), (7, 10), (0, 3)], G, 2)
    return s.done()


def bastion_aegis():
    """244. A castle wall to carry: a stone tower shield with three merlons, gold rim and corner plates, a glowing keystone, moss."""
    G, D, L_, M_, R_ = "B8882C", "5A5E68", "9AA0AC", "567A2E", "E8FFF0"
    def stone(x, y):
        row = int(y // 13); v = ((int((x + 60 + (row % 2) * 10) // 20) * 7 + row * 3) % 4)
        return ("666C78", "747A86", "5E6470", "6C727E")[v]
    s = Sh(244, [(0, 30), (6, 33), (100, 33), (106, 31)], stone, G, bulge=0, fine=17, th=4)
    for x in (-23, 0, 23):                                                  # merlons
        for dz in (0,):
            s.w.rod((x, 104, s.z(x)), (x, 118, s.z(x)), 9, 9, "6C727E", "stone", "merlon", 4)
            s.w.rod((x, 117, s.z(x)), (x, 120, s.z(x)), 10, 10, G, "steel", "merlon", 4)
    for y in (13, 26, 39, 78, 91): s.line([(-30, y), (30, y)], .7, D, up=.2)
    for i, y in enumerate((0, 13, 26, 78, 91)):
        for x in ((-20, 0, 20) if i % 2 else (-10, 10)): s.line([(x, y), (x, y + 13)], .7, D, up=.2)
    for y in (30, 96): s.line([(-32, y), (32, y)], 2.6, G, up=2)
    for sx in (-1, 1):
        for y, d in ((4, 1), (102, -1)): s.poly([(sx * 32, y), (sx * 19, y), (sx * 32, y + d * 13)], G, 3); s.studs([(sx * 28, y + d * 4)], 2.2, "FFE9A0")
        s.studs([(sx * 26, 30), (sx * 26, 96)], 2.2, "FFE9A0")
    s.poly([(0, 40), (19, 63), (0, 86), (-19, 63)], G, 3.4); s.poly([(0, 46), (14, 63), (0, 80), (-14, 63)], "2E3440", 4)
    s.poly([(0, 52), (9, 63), (0, 74), (-9, 63)], R_, 5.4, 230)
    for a, b in (((0, 74), (0, 84)), ((0, 52), (0, 43)), ((9, 63), (18, 63)), ((-9, 63), (-18, 63))): s.line([a, b], .9, R_, 220, 4.6)
    for x, y, n in ((-26, 112, 3), (20, 104, 3), (-30, 14, 4), (28, 40, 2), (-8, 3, 3)):
        for k in range(n): s.oval(max(-30, min(30, x + (k * 5) % 11 - 4)), y - k * 2.6 if y < 100 else 101 - k * 3, 4.4 - k * .6, 2.6, M_ if k % 2 else "6E9A38", 2 + .2 * k, kind="stone", n=6)
    return s.done()


def black_sword_greed_shield():
    """245. The Black Sword of Greed spread into a shield: black blade plates, two long upswept points, the slit eye of greed, pink veins."""
    K, K2, P_, L_ = "17101C", "33233C", "FF4FA8", "FFC0E0"
    s = Sh(245, [(0, 1), (16, 12), (36, 23), (58, 31), (80, 33), (96, 30)], K, "4A2A48", bulge=0)
    for sx in (-1, 1):
        s.poly([(sx * 6, 96), (sx * 30, 96), (sx * 38, 122)], K2, 1.4); s.line([(sx * 6, 96), (sx * 38, 122), (sx * 30, 96)], 1.5, "6A3A62", up=1.6)
        s.line([(sx * 14, 96), (sx * 34, 114)], .9, P_, 220, 2.2)
        s.poly([(sx * 4, 8), (sx * 20, 46), (sx * 29, 78), (sx * 16, 60), (sx * 6, 34)], K2, 2.2)                   # the two inner blades
        s.line([(sx * 4, 8), (sx * 20, 46), (sx * 29, 78)], 1.1, "7A4A74", up=2.6)
        s.line([(sx * 9, 62), (sx * 16, 72), (sx * 13, 82), (sx * 22, 92)], .8, P_, 225, .8)
        s.line([(sx * 6, 46), (sx * 11, 36), (sx * 8, 27), (sx * 13, 20)], .7, P_, 225, .8)
    E = [(-21, 64), (-11, 73), (0, 76), (11, 73), (21, 64), (11, 55), (0, 52), (-11, 55)]
    s.poly(E, "0A0610", 3); s.line(E + [E[0]], 2.4, "5A3454", up=3.6)
    s.oval(0, 64, 13, 8.6, "FF3A98", 4, 210); s.oval(0, 64, 2.6, 8.4, "14060F", 5); s.oval(-5, 67, 1.8, 1.8, L_, 4.8, 240, n=6)
    for a in (200, 235, 305, 340, 90): s.w.rod(s.at(19 * math.cos(math.radians(a)), 64 + 14 * math.sin(math.radians(a)), 3), s.at(12 * math.cos(math.radians(a)), 64 + 8.6 * math.sin(math.radians(a)), 3), 2, .2, "C8B8D0", "steel", "fang", 4)
    s.poly([(-6, 86), (0, 96), (6, 86), (0, 81)], "C02A72", 3, 180)
    return s.done()


def calamity_wave_aegis():
    """246. Sea-blue wave steel under a gold rim: the top edge is two breaking waves, silver swells across the face, a pearl in a gold boss."""
    B1, B2, G, F, W_ = "1C5C96", "2A7AB8", "D2A23A", "8FE8FF", "F0FDFF"
    s = Sh(246, [(0, 1), (14, 14), (36, 26), (64, 33), (92, 34), (98, 32)], lambda x, y: B1 if int((y + 5 * math.sin(x / 9)) // 11) % 2 else B2, G, bulge=8, fine=12, cols=6)
    for x0, k_ in ((-17, 1.15), (5, 1.0), (24, .8)):                        # three breakers rolling the same way along the top
        P = [(x0 + 9 * k_, 98), (x0 + 7 * k_, 98 + 11 * k_), (x0, 98 + 17 * k_), (x0 - 8 * k_, 98 + 15 * k_), (x0 - 10 * k_, 98 + 8 * k_), (x0 - 6 * k_, 98 + 6 * k_)]
        for k, (p, q) in enumerate(zip(P, P[1:])): s.w.rod(V3(p[0], p[1], -3), V3(q[0], q[1], -3), (6.4 - k * 1.1) * k_, (5.3 - k * 1.1) * k_ if k < 4 else .3, "2E8AC8" if k < 2 else F if k < 4 else W_, "steel", "crest", 6, 0 if k < 2 else 120)
        s.poly([(x0 - 8 * k_, 98), (x0 + 12 * k_, 98), (x0 + 5 * k_, 98 + 9 * k_)], "2E8AC8", 1)
        s.studs([(x0 - 7 * k_, 99 + 3 * k_)], 1.5, W_, 200)
    for y0, a, r in ((84, 5, 1.6), (36, 4.4, 1.7), (24, 3.6, 1.4), (13, 2.4, 1.1)):
        hw = s.half(y0) - 6; s.line([(x, y0 + a * .7 * math.sin(x * .2)) for x in np.linspace(-hw, hw, 9)], r, W_, 120)
    s.hoop(0, 62, 17, 2.6, G, up=2); s.hoop(0, 62, 12.6, 1, F, 200, up=2.4)
    s.boss(0, 62, 11, G, "DFF8FF", 210)
    for k in range(8): a = math.pi / 4 * k; s.w.rod(s.at(19 * math.cos(a), 62 + 19 * math.sin(a), 1.6), s.at(26 * math.cos(a + .25), 62 + 26 * math.sin(a + .25), 1.6), 2.2, .2, F, "plain", "relief", 5, 160)
    s.studs([(sx * (s.half(y) - 3), y) for sx in (-1, 1) for y in (24, 48, 76, 94)], 1.8, "FFE9A0")
    return s.done()


def celestial_support():
    """247. A small speckled-stone kite with a blue rim between two great feathered wings, two pale feathers crossed on its face."""
    S1, B, G, P_, W_ = "AEB2C0", "2A58C0", "E0BE5A", "BFE4FF", "F6F1DC"
    s = Sh(247, [(0, 1), (16, 14), (40, 26), (66, 30), (90, 31), (96, 28)], lambda x, y: ("AEB2C0", "A2A6B6", "BABECA")[(int(x // 5) * 5 + int(y // 6) * 3) % 3], B, bulge=5, edge=3)
    for sx in (-1, 1):                                                          # wings held close (owner: "Narrow the wings"): wide ones made the whole shield shrink to fit
        arm = [(sx * 25, 66), (sx * 31, 82), (sx * 35, 96), (sx * 37, 108)]
        for k, (a, b) in enumerate(zip(arm, arm[1:])): s.w.rod(V3(a[0], a[1], -5), V3(b[0], b[1], -5), 4 - k, 3 - k * .9, G, "steel", "wing", 7)
        for k in range(8):                                                   # long flight feathers, hanging down
            t = k / 7; o = (sx * (26 + 11 * t), 68 + 39 * t ** .8); ang = sx * (176 - 34 * t)
            s.w.quill(o, ang, 18 + 10 * math.sin(math.pi * (.25 + .7 * t)), 5.2, W_ if k % 2 else "E4DCC0", "FFF6C8", 1.2, -5.4 - .25 * k, "wing")
        for k in range(5): t = k / 4; s.w.quill((sx * (27 + 9 * t), 72 + 34 * t ** .8), sx * (170 - 36 * t), 11, 4.2, "FFFFFF", "FFF8D0", 1.2, -3.4, "wing")
        s.w.quill((sx * 1.5, 24), sx * 25, 50, 6.4, P_, "FFFFFF", 1.2, s.z(8) + 3.4, "relief")
        s.line([(sx * 1.5, 24), (sx * 21, 68)], .8, B, up=4.6)
    s.boss(0, 32, 7, G, "E8F8FF", 220)
    s.poly([(0, 70), (8, 80), (0, 90), (-8, 80)], G, 2.4); s.poly([(0, 74), (5, 80), (0, 86), (-5, 80)], P_, 3.4, 220)
    s.studs([(sx * (s.half(y) - 3), y) for sx in (-1, 1) for y in (44, 68, 90)], 1.6, "FFE9A0")
    return s.done()


def heros_shield():
    """248. An ice-blue kite with a silver maze winding round a shining gem."""
    I, I2, Sv, F = "7CC4E0", "68B0D0", "E6EEF6", "4FE8FF"
    s = Sh(248, [(0, 1), (18, 15), (40, 27), (62, 33), (96, 35), (102, 33)], lambda x, y: I if x < 0 else I2, Sv, bulge=8, edge=2.8)
    for r, gap in ((12, 20), (19, 160), (26, 300)):
        a = gap + 40; s.hoop(0, 62, r, 1.6, Sv, 0, a, a + 290, 22, ry=r * 1.12, up=1.4)
    for a, r0, r1 in ((60, 12, 19), (240, 12, 19), (150, 19, 26), (330, 19, 26), (20, 19, 26)):
        c, k = math.cos(math.radians(a)), math.sin(math.radians(a)); s.line([(r0 * c, 62 + r0 * 1.12 * k), (r1 * c, 62 + r1 * 1.12 * k)], 1.6, Sv, up=1.4)
    s.boss(0, 62, 8, Sv, F, 230)
    for y in (24, 100 - 6): s.line([(-s.half(y) + 6, y + 4), (0, y - 4), (s.half(y) - 6, y + 4)], 1.3, Sv)
    s.studs([(sx * (s.half(y) - 3), y) for sx in (-1, 1) for y in (40, 62, 90)], 1.9, "FFFFFF")
    s.poly([(0, 6), (6, 18), (0, 30), (-6, 18)], Sv, 2)
    return s.done()


def hylian_hero_shield():
    """249. The hero's kite: blue steel with a silver rim, the gold bird on a red field above three golden triangles."""
    U, Sv, R_, G, W_ = "22429E", "C8CEDC", "A8202C", "FFCC3A", "F4F0E4"
    s = Sh(249, [(0, 1), (16, 15), (38, 27), (60, 33), (92, 36), (102, 36), (108, 24)], U, Sv, bulge=8, edge=3.2)
    F = [(-27, 66), (0, 52), (27, 66), (29, 96), (15, 101), (0, 95), (-15, 101), (-29, 96)]
    s.poly(F, R_, 1.2); s.line(F + [F[0]], 1.6, Sv, up=1.8)
    s.poly([(0, 88), (4.4, 78), (0, 63), (-4.4, 78)], W_, 3.4); s.oval(0, 92, 3.4, 4, W_, 3.6, n=8); s.poly([(1, 95), (7, 94), (2, 91)], "F0C040", 3.8)
    for sx in (-1, 1):
        for q in (((3, 76), (4, 85), (13, 92), (12, 83)), ((12, 83), (13, 92), (23, 96), (21, 87)), ((21, 87), (23, 96), (29, 94), (28, 89))): s.poly([(sx * x, y) for x, y in q], W_, 2.8)      # the arched leading edge
        for x, y, x2, y2 in ((9, 82, 11, 68), (15, 86, 19, 72), (22, 89, 26, 77)): s.poly([(sx * (x - 3), y - 1), (sx * (x + 3), y + 2), (sx * x2, y2)], W_, 2.2)      # its feathers
    s.poly([(0, 68), (8, 56), (0, 60), (-8, 56)], W_, 3)
    for x, y in ((0, 33), (-10.5, 17), (10.5, 17)): s.poly([(x - 10, y), (x + 10, y), (x, y + 15.5)], G, 2.4, 120, side="A87A18")
    for sx in (-1, 1):
        s.poly([(sx * 36, 102), (sx * 25, 107), (sx * 22, 96), (sx * 32, 90)], Sv, 2.4); s.studs([(sx * 29, 100)], 2.4, G)
        s.studs([(sx * (s.half(y) - 4), y) for y in (40, 64, 82)], 2, G)
    return s.done()


def legendary_shield():
    """250. A round champion's shield: gold rim set with green stones, a blue ring of glowing runes, an eight-point star and a great emerald."""
    Sv, G, U, E, Gr = "AEB8CC", "D8AA3A", "1E2A5A", "8FE8FF", "40E080"
    R = 46; rows = [(R - R * math.cos(t), R * math.sin(t) + .6) for t in np.linspace(0, math.pi, 15)]
    ring_col = lambda x, y: U if 25 < math.hypot(x, y - R) < 39 else Sv
    s = Sh(250, rows, ring_col, G, bulge=0, fine=11, cols=10, edge=3.4)
    for r, wr in ((25, 1.5), (39, 1.8)): s.hoop(0, R, r, wr, G, n=28)
    runes = (((0, -1), (0, 1), (.7, .4)), ((-.6, -1), (0, 1), (.6, -1)), ((0, 1), (0, -1), (.7, -.2), (0, .1)), ((-.6, .8), (.6, -.8), (-.6, -.8)))
    for k in range(12):
        a = 2 * math.pi * (k + .5) / 12; u, v = V3(math.cos(a), math.sin(a), 0), V3(-math.sin(a), math.cos(a), 0); o = V3(0, R, 0) + u * 32
        s.line([tuple((o + v * p[0] * 3.4 + u * p[1] * 4)[:2]) for p in runes[k % 4]], .7, E, 230, .9)
    for k in range(8):
        a = math.pi / 4 * k + math.pi / 2; long = 38 if k % 2 == 0 else 27; u, v = (math.cos(a), math.sin(a)), (-math.sin(a), math.cos(a))
        P = lambda f, g: (u[0] * f + v[0] * g, R + u[1] * f + v[1] * g)
        s.poly([P(9, -5.4), P(long, 0), P(9, 5.4)], G if k % 2 == 0 else "B88A28", 3 if k % 2 == 0 else 2.4)
    s.boss(0, R, 15, G, Gr, 220)
    s.studs([(42.4 * math.cos(a), R + 42.4 * math.sin(a)) for a in np.linspace(0, 2 * math.pi, 9)[:-1] + .39], 3, Gr, 190)
    return s.done()


def magebane_shield():
    """251. Teal under a heavy bronze rim studded with warding stones, a golden eagle with raised wings clutching a broken spell."""
    T, Br, G, C = "1C7A70", "7A4E2E", "E0A84A", "8FFFF0"
    s = Sh(251, [(0, 1), (10, 12), (26, 24), (50, 33), (78, 34), (100, 30), (106, 34)], lambda x, y: T if (int(x // 8) + int(y // 8)) % 2 else "17685F", Br, bulge=9, edge=4)
    s.hoop(0, 58, 27, 1, "8FE8DC", 130, ry=40, n=26, up=.7)
    s.poly([(0, 82), (7, 64), (4, 42), (-4, 42), (-7, 64)], G, 4.6); s.poly([(0, 78), (5, 88), (0, 94), (-5, 86)], lt(G, .2), 5.6); s.poly([(-4, 90), (-12, 86), (-4, 85)], "C88A30", 5.6); s.oval(-1, 89, 1.3, 1.3, "FF5A30", 6.6, 240, n=6)
    for sx in (-1, 1):
        for k, (tx, ty) in enumerate(((16, 101), (23, 92), (27, 81), (28, 69), (25, 58))):
            s.poly([(sx * 3, 68 - k * 3.4), (sx * (8 + k * 2.4), 84 - k * 5), (sx * tx, ty), (sx * (tx - 6), ty - 12)], G if k % 2 else lt(G, .22), 3.8 - k * .35)
        s.line([(sx * 4, 44), (sx * 9, 36), (sx * 13, 37)], 1.5, lt(G, .2), up=3)
        s.line([(sx * 9, 36), (sx * 7, 30)], 1, lt(G, .2), up=3)
    for x in (-8, 0, 8): s.poly([(x * .35 - 2.6, 43), (x - 2.6, 24), (x, 19), (x + 2.6, 24), (x * .35 + 2.6, 43)], G, 2.6 + (x == 0))
    for sx in (-1, 1): s.line([(sx * 6, 33), (sx * 20, 30), (sx * 24, 34)], 1.1, C, 230, 1.6)                      # the spell it snapped
    s.studs([(sx * (s.half(y) - .5), y) for sx in (-1, 1) for y in (26, 50, 76, 98)] + [(0, 106), (0, 3)], 3, C, 190)
    return s.done()


def monolith_shield():
    """252. A standing stone on straps: rough, uneven, cracked, bound twice in old gold, one rune burning in its heart."""
    G, Rn, D, M_ = "A87C2C", "FFC060", "3A342C", "647C34"
    def stone(x, y): return ("8A7E6C", "7E7262", "968A76", "726858", "84786A")[(int((x + 40) // 11) * 3 + int((y + (x > 0) * 5) // 13) * 7) % 5]
    s = Sh(252, [(0, 24), (5, 30), (24, 28), (46, 33), (70, 29), (90, 31), (104, 24), (116, 9)], stone, "6E6252", back="4A4238", bulge=0, th=8, edge=3, fine=22)
    for y in (16, 88):
        hw = s.half(y) + 2; s.line([(-hw, y), (hw, y)], 4, G, up=1.6); s.studs([(x, y) for x in (-hw + 8, 0, hw - 8)], 3.2, "E8C468")
    for pts in (((-6, 116), (-2, 104), (-9, 96)), ((28, 58), (17, 52), (20, 42), (14, 36)), ((-30, 46), (-21, 41), (-22, 30))): s.line(pts, 1, D, up=.5)
    s.poly([(0, 36), (20, 55), (0, 76), (-20, 55)], "544A3C", 1.6); s.poly([(0, 42), (14, 55), (0, 70), (-14, 55)], "2A241C", 2.2)
    for pts in (((0, 44), (0, 68)), ((0, 62), (8, 55), (0, 48), (-8, 55), (0, 62)), ((0, 68), (6, 73)), ((0, 68), (-6, 73))): s.line(pts, 1.4, Rn, 235, 3)
    for x, y, k in ((-13, 27, 0), (13, 27, 1), (-15, 78, 2), (15, 78, 3)):
        for pts in (((( 0, -5), (0, 5)), ((0, 5), (4, 2), (0, -1))), (((-3, -5), (-3, 5), (3, -5), (3, 5)),), (((-3, 4), (3, 0), (-3, -4)), ((3, 5), (3, -5))), (((0, -5), (0, 5)), ((-4, 3), (4, -3))))[k]: s.line([(x + p, y + q) for p, q in pts], .8, Rn, 210, 1)
    for x, y in ((-22, 6), (-17, 3), (22, 92), (18, 99), (-26, 68)): s.oval(x, y, 6, 3, M_, 1.4, kind="stone", n=7)
    return s.done()


def shishou_shield():
    """253. Shishou grown broad: pale silver with angled shoulders and a centre ridge, the sword's own winged guard and blue eye as the crest."""
    Sv, Sv2, St, G, B, K = "D4DCE4", "BCC6D2", "5A6A76", "E0B440", "5AE8F0", "2C3440"
    s = Sh(253, [(0, 1), (20, 14), (48, 28), (76, 36), (92, 34), (100, 22), (108, 18)], lambda x, y: Sv if x < 0 else Sv2, St, bulge=9, edge=3)
    s.line([(0, 4), (0, 106)], 2.4, "F0F4F8", up=1)
    for sx in (-1, 1):
        s.line([(sx * 4, 26), (sx * 22, 62), (sx * 30, 84)], 1.3, St); s.line([(sx * 4, 40), (sx * 16, 66)], .9, "8FF4F0", 190)
        s.poly([(sx * 3, 68), (sx * 10, 76), (sx * 28, 86), (sx * 24, 74), (sx * 10, 64)], G, 3.4)                 # the guard's wings
        s.poly([(sx * 22, 84), (sx * 31, 96), (sx * 29, 82)], lt(G, .25), 3)
        s.poly([(sx * 3, 60), (sx * 18, 66), (sx * 22, 58), (sx * 9, 55)], "B88A24", 2.6)
        s.line([(sx * 5, 78), (sx * 9, 92), (sx * 5, 100)], 2, G, r1=.5, up=3)
        s.studs([(sx * (s.half(y) - 4), y) for y in (50, 76, 92)], 2.2, St)
    s.poly([(0, 46), (11, 66), (0, 88), (-11, 66)], K, 4.4); s.line([(0, 46), (11, 66), (0, 88), (-11, 66), (0, 46)], 1.2, G, up=5)
    s.boss(0, 66, 6.6, G, B, 235)
    s.poly([(0, 14), (5, 30), (0, 40), (-5, 30)], St, 2.6); s.poly([(0, 20), (2.4, 30), (0, 36), (-2.4, 30)], B, 3.4, 220)
    return s.done()


def thunder_shield():
    """254. A round steel-blue shield in an iron ring, four live bolts wheeling out from the boss."""
    B1, B2, I, F, W_ = "2A446E", "22385E", "8AA0C4", "8FE8FF", "F0FDFF"
    R = 45; rows = [(R - R * math.cos(t), R * math.sin(t) + .6) for t in np.linspace(0, math.pi, 13)]
    s = Sh(254, rows, lambda x, y: B1 if int((math.atan2(y - R, x) + math.pi) / (math.pi / 6)) % 2 else B2, I, bulge=0, fine=11, cols=10, edge=4)
    for k in range(4):
        a = math.pi / 2 * k + .5
        P = lambda r, d: (r * math.cos(a + d), R + r * math.sin(a + d))
        Z = [P(11, 0), P(23, .42), P(24, .02), P(35, .5), P(34, .2), P(43, .62)]
        s.line(Z, 2.6, F, 220, 1.6, r1=.7); s.line(Z, 1, W_, 245, 3.6, r1=.4)
        s.line([P(23, .42), P(30, .8), P(36, .86)], 1.2, F, 190, 1.2, r1=.3)
    s.hoop(0, R, 13, 2.4, I, up=1.6, n=16); s.boss(0, R, 10.5, "B8C8E4", "C8F8FF", 235)
    s.studs([(R * math.cos(a), R + R * math.sin(a)) for a in np.linspace(0, 2 * math.pi, 13)[:-1]], 2.6, "C8D6EC")
    for a in np.linspace(0, 2 * math.pi, 5)[:-1] + math.pi / 4: s.out((R + 1) * math.cos(a), R + (R + 1) * math.sin(a), (R + 14) * math.cos(a + .1), R + (R + 14) * math.sin(a + .1), 4, I)
    return s.done()


def timekeepers_bulwark():
    """255. A brass clock: the rim is a great gear, an ivory face with twelve hours, the two hands stopped, a gear showing in the glass."""
    Br, Br2, Iv, K, G = "B8862E", "8A6020", "E8DCC0", "221810", "FFD060"
    R = 42; rows = [(R - R * math.cos(t), R * math.sin(t) + .6) for t in np.linspace(0, math.pi, 13)]
    s = Sh(255, [(y + 7, x) for y, x in rows], lambda x, y: Iv if math.hypot(x, y - R - 7) < 31 else Br, Br2, bulge=0, fine=11, cols=8, edge=3); C = R + 7
    for k in range(14):                                                     # the gear teeth
        a = 2 * math.pi * k / 14; o = V3(R * math.cos(a), C + R * math.sin(a), s.z(R * math.cos(a)))
        s.w.rod(o, o + V3(math.cos(a) * 8, math.sin(a) * 8, 0), 5.4, 4, Br, "steel", "tooth", 4)
    s.hoop(0, C, 32, 2.6, G, n=30, up=2); s.hoop(0, C, 37, 1.2, Br2, n=30, up=1)
    for k in range(12):
        a = math.pi / 6 * k; u = (math.cos(a), math.sin(a)); r0 = 23 if k % 3 == 0 else 25.5
        s.line([(r0 * u[0], C + r0 * u[1]), (29 * u[0], C + 29 * u[1])], 1.7 if k % 3 == 0 else 1, K, up=1.2)
    for x, y, r, n in ((-9, C - 11, 7, 9), (4, C - 16, 4.6, 7)):
        s.hoop(x, y, r, 1.2, Br2, n=12, up=.9)
        for k in range(n): a = 2 * math.pi * k / n; s.line([(x + r * math.cos(a), y + r * math.sin(a)), (x + (r + 2.6) * math.cos(a), y + (r + 2.6) * math.sin(a))], .9, Br2, up=.9)
    s.line([(0, C), (-13, C + 11)], 2, K, up=3, r1=.8); s.line([(0, C), (13, C + 21)], 1.5, K, up=4, r1=.4); s.line([(0, C), (5, C - 9)], 1.5, K, up=3)
    s.line([(13, C + 21), (15, C + 24.4)], .9, G, 230, 4)
    s.boss(0, C, 4.6, G, "FFF0B0", 230)
    s.hoop(0, C + R + 11, 6, 2, G, n=12, up=-1.6) ; s.w.rod((0, C + R + 1, 0), (0, C + R + 6, 0), 3, 3, Br, "steel", "crown", 8)
    s.studs([(36 * math.cos(a), C + 36 * math.sin(a)) for a in np.linspace(0, 2 * math.pi, 9)[:-1] + .39], 2.2, "FFE9A0")
    return s.done()


def vassal_mirror():
    """256. The Vassal hand mirror, grown to shield size: an eight-sided silver frame, deep blue glass, a crown of leaves, scrolls and a tasselled grip."""
    w = H(256); Sv, Sv2, Gl, C = "D2DCEA", "8A9ABC", "8AC0E0", "6FF4FF"
    cy, R = 90, 33; O = lambda r, k: V3(r * math.cos(math.pi / 8 + math.pi / 4 * k), cy + r * math.sin(math.pi / 8 + math.pi / 4 * k), 0)
    for k in range(8):
        for r, z, col, kind, part, glow in ((R - 4, 2.2, Gl, "plain", "glass", 70), (R - 4, -2.2, Gl, "plain", "glass", 70)):
            w.face_([V3(0, cy, z + .6 * np.sign(z)), O(r, k) + (0, 0, z), O(r, k + 1) + (0, 0, z), O(r, k + 1) + (0, 0, z)], 20, 20, col, kind, V3(0, 0, np.sign(z)), part, glow, k)
        w.rod(O(R, k), O(R, k + 1), 4.4, 4.4, Sv, "steel", "frame", 8)
        for z in (3, -3): w.rod(O(R - 6, k) + (0, 0, z), O(R - 6, k + 1) + (0, 0, z), 1, 1, C, "plain", "frame", 4, 210, caps=False)
        p = O(R + 2, k); w.ball(p + (0, 0, 2.4), 2.6, C if k % 2 else Sv2, "plain", "gem", 220 if k % 2 else 0, rows=3)
    for x0, y0, x1, y1, wd in ((-19, cy - 4, -2, cy + 17, 2.2), (-17, cy - 13, -8, cy - 2, 1.2)): 
        for z in (3.6, -3.6): w.rod((x0, y0, z), (x1, y1, z), wd, .3, "FFFFFF", "plain", "shine", 4, 200)
    for ang, l, wd in ((0, 30, 7), (32, 24, 6), (-32, 24, 6), (62, 17, 4.6), (-62, 17, 4.6)):
        a = math.radians(ang); w.quill((R * math.sin(a), cy + R * math.cos(a)), ang, l, wd, Sv if ang % 64 else Sv2, "E8FBFF", 1.4, 0, "crown")
    w.ball((0, cy + R + 3, 2), 5.6, C, "plain", "gem", 225)
    for s_ in (-1, 1):
        P = [(s_ * 12, cy - R + 1), (s_ * 28, cy - R - 2), (s_ * 37, cy - R + 8), (s_ * 33, cy - R + 17), (s_ * 27, cy - R + 13)]
        for k, (a, b) in enumerate(zip(P, P[1:])): w.rod(V3(*a, 0), V3(*b, 0), 3.4 - k * .6, 2.8 - k * .6, Sv, "steel", "scroll", 6)
    w.rod((0, 46, 0), (0, cy - R, 0), 3, 5, Sv, "steel", "frame", 8); w.hold(14, 46); w.rod((0, 14, 0), (0, 46, 0), 3.8, 3.4, "4A5A78", "wrap", "grip", 8)
    for y in (13, 30, 47): w.rod((0, y - 1.4, 0), (0, y + 1.4, 0), 5, 5, Sv, "steel", "grip", 10)
    w.rod((0, 6, 0), (0, 12, 0), 2.2, 4.6, Sv, "steel", "grip", 8); w.ball((0, 4, 0), 3.4, C, "plain", "gem", 220)
    for x in (-4, 0, 4): w.path([V3(0, 1, 0), V3(x * .7, -7, 0), V3(x, -16 - (x == 0) * 3, 0)], .8, .7, "3A78C0", "cord", "tassel", 4)
    return w, cy + R + 32


R = dict(aegis_of_the_abyss=aegis_of_the_abyss, bastion_aegis=bastion_aegis, black_sword_greed_shield=black_sword_greed_shield, calamity_wave_aegis=calamity_wave_aegis, celestial_support=celestial_support,
         heros_shield=heros_shield, hylian_hero_shield=hylian_hero_shield, legendary_shield=legendary_shield, magebane_shield=magebane_shield, monolith_shield=monolith_shield, shishou_shield=shishou_shield,
         thunder_shield=thunder_shield, timekeepers_bulwark=timekeepers_bulwark, vassal_mirror=vassal_mirror)
LORE = dict(aegis_of_the_abyss=1.5, bastion_aegis=1.7, black_sword_greed_shield=1.4, calamity_wave_aegis=1.4, celestial_support=1.45, heros_shield=1.3, hylian_hero_shield=1.35, legendary_shield=1.2,
            magebane_shield=1.3, monolith_shield=1.6, shishou_shield=1.35, thunder_shield=1.15, timekeepers_bulwark=1.25, vassal_mirror=1.5)
NUMBER = dict(zip(R, range(243, 257)))
