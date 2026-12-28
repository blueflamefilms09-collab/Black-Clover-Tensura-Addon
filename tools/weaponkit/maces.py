"""Hammers and maces, second remake (owner, 2026-12-27: "an actual mace", shapes after the maces and warhammers of Skyrim, sizes after the lore).
Every one has its own head, shaft and end piece and keeps what its original was known by. L = its own length in skin pixels, LORE = its length in blocks.
python -B maces.py <model dir> <sheet.png> [ids] [--hand] [--next | --poles | --poles3 | --whips | --shields]     a look at them, alone or in the hand at their LORE size (--next: maces2.py, --poles: poles2.py, --poles3: poles3.py, --whips: poles4.py, --shields: shields.py)"""
import math, os, sys
from crossbows import *


def paint(h, n, c, kind, seed):
    """Calm pixel faces: a lit rim and a few marks, no checkers."""
    R = np.random.default_rng(seed * 97 + h * 7 + n); a = np.zeros((h, n, 4)); a[..., 3] = 255; b = rgb(c); hi, lo = rgb(lt(c, .42)), rgb(dk(c, .45)); blot = R.random((h // 3 + 1, n // 3 + 1)).repeat(3, 0).repeat(3, 1)[:h, :n]
    for y in range(h):
        for x in range(n):
            v = b
            if kind == "steel": v = mix(mix(b, hi, .28), mix(b, lo, .22), y / max(1, h - 1)); v = mix(v, lo, .16) if blot[y, x] < .16 else v
            elif kind == "stone": v = mix(b, lo, .3) if blot[y, x] < .22 else mix(b, hi, .2) if blot[y, x] > .8 else b; v = mix(v, lo, R.random() * .1)
            elif kind == "wood": v = mix(b, lo, .4) if (x * 5 + seed) % 4 == 0 else b; v = mix(v, hi, .22) if (y + x * 7) % 13 == 0 else v
            elif kind == "wrap": v = (mix(b, hi, .3), b, b, mix(b, lo, .75))[(y + x) % 4]
            elif kind == "cord": v = (mix(b, hi, .35), b, mix(b, lo, .7))[y % 3]
            elif kind == "sheet": v = mix(b, hi, .22) if blot[y, x] > .84 else mix(b, lo, .22) if blot[y, x] < .16 else b
            elif kind == "bark": v = mix(b, lo, .5) if (x * 3 + y // 5 + seed) % 5 == 0 else mix(b, hi, .2) if blot[y, x] > .8 else b
            elif kind == "pages": v = mix(b, lo, .35) if x % 2 else b
            if kind in ("steel", "stone") and h > 4 and n > 4:
                if y == 0 or x == 0: v = mix(v, hi, .75)
                elif y == h - 1 or x == n - 1: v = mix(v, lo, .8)
            a[y, x, :3] = v
    return a


class M(X):
    def face_(self, P, h, n, c, kind, out, part, glow, seed):
        store = self.__dict__.setdefault("store", {}); h, n = min(h, 56), min(n, 56); k = (h, n, c, kind, seed % 2, glow)
        if k not in store:
            a = paint(h, n, c, kind, seed % 2); g = None
            if glow: g = a.copy(); g[..., 3] = glow
            store[k] = self.alloc(a, g)
        x, y = store[k]; i = .02; uv = [(x + i, y + h - i), (x + n - i, y + h - i), (x + n - i, y + i), (x + i, y + i)]
        self.quad(part, P, uv, out, 0)
        if glow: self.quad(part + "_glow", [np.array(v) + np.array(out, float) * .06 for v in P], uv, out, 2)

    def box(self, x0, x1, y0, y1, d, c, kind="steel", part="head", h1=None, d1=None, glow=0):
        """A block lying along x: height y0..y1 and depth d at x0, h1 and d1 at x1."""
        self.beam(part, (x0, (y0 + y1) / 2), (x1, (y0 + y1) / 2), y1 - y0, d, c, kind, -d / 2, h1, glow, d1)

    def tube(self, axis, at, a0, a1, r0, r1, c, kind="steel", part="shaft", glow=0, caps=True):
        """Eight-sided, along x (at = its y) or y (at = its x)."""
        def V(k, a, r):
            t = math.pi / 8 + k * math.pi / 4; u, v = r * math.cos(t), r * math.sin(t)
            return np.array((a, at + u, v)) if axis == "x" else np.array((at + u, a, v))
        ln = max(1, int(round(abs(a1 - a0)))); n = max(1, int(round(max(r0, r1) * .77))); seed = len(self.q); e = np.array((1, 0, 0) if axis == "x" else (0, 1, 0))
        for k in range(8):
            t = math.pi / 4 + k * math.pi / 4; o = np.array((0, math.cos(t), math.sin(t)) if axis == "x" else (math.cos(t), 0, math.sin(t)))
            self.face_([V(k, a0, r0), V(k + 1, a0, r0), V(k + 1, a1, r1), V(k, a1, r1)], ln, n, c, kind, o, part, glow, seed)
        if caps:
            for a, r, s in ((a0, r0, -1), (a1, r1, 1)):
                for i, j, k, l in ((0, 1, 2, 3), (3, 4, 7, 0), (4, 5, 6, 7)): self.face_([V(i, a, r), V(j, a, r), V(k, a, r), V(l, a, r)], max(2, n), max(2, 2 * n), c, "plain", e * s, part, glow, seed)

    def fins(self, n, ri, prof, c, th=1.8, part="flange", turn=0.0, lip=None):
        """n flanges round the shaft: prof = (radius, y) of the outer edge from the bottom up."""
        for k in range(n):
            t = turn + 2 * math.pi * k / n; e = np.array((math.cos(t), 0, math.sin(t))); s = np.array((-math.sin(t), 0, math.cos(t))); Y = np.array((0, 1, 0)); V = lambda r, y, o: e * r + Y * y + s * o
            for (r0, y0), (r1, y1) in zip(prof, prof[1:]):
                m0, m1 = max(ri, r0 - 2.6), max(ri, r1 - 2.6); h = max(1, int(round(abs(y1 - y0))))
                for o in (1, -1):
                    if max(m0, m1) > ri + .3: self.face_([V(ri, y0, o * th / 2), V(m0, y0, o * th / 2), V(m1, y1, o * th / 2), V(ri, y1, o * th / 2)], h, max(1, int(max(m0, m1) - ri)), c, "steel", s * o, part, 0, 0)
                    self.face_([V(m0, y0, o * th / 2), V(r0, y0, o * .35), V(r1, y1, o * .35), V(m1, y1, o * th / 2)], h, 3, lip or lt(c, .45), "plain", s * o, part, 0, 0)
                n_ = e * (y1 - y0) + Y * (r0 - r1); self.face_([V(r0, y0, -.35), V(r0, y0, .35), V(r1, y1, .35), V(r1, y1, -.35)], h, 1, lt(c, .6), "plain", n_, part, 0, 0)

    def relief(self, z, lines, wd, c, glow=0, part="relief", h=.7, kind="plain"):
        """Raised lines on both flat faces of a head that is 2 z deep."""
        for s in (1, -1):
            for l in lines:
                for a, b in zip(l, l[1:]): self.beam(part, a, b, wd, h, c, kind, z - .1 if s > 0 else -z + .1 - h, glow=glow)

    def strip(self, pts_, wd, c):
        """A cloth ribbon through (x, y, z) without gaps at the bends, cut to a point at its end."""
        p = np.array(pts_, float); t = np.gradient(p[:, :2], axis=0); t /= np.linalg.norm(t, axis=1)[:, None]; n = np.stack([-t[:, 1], t[:, 0]], 1) * wd / 2; n[-1] *= .15
        for i in range(len(p) - 1):
            V = lambda k, s: p[k] + (*(n[k] * s), 0)
            for o in (1, -1): self.face_([V(i, -1), V(i, 1), V(i + 1, 1), V(i + 1, -1)], 7, 4, c, "wrap" if i % 2 == 0 else "plain", (0, 0, o), "ribbon", 0, 0)

    def ring(self, x, y, r, n=8): return [(x + r * math.cos(2 * math.pi * k / n + math.pi / n), y + r * math.sin(2 * math.pi * k / n + math.pi / n)) for k in range(n + 1)]

    def bands(self, ys, r, c, h=2.2, x=0.0):
        for y in ys: self.tube("y", x, y - h / 2, y + h / 2, r, r, c, part="band")

    def star(self, x, y, r, c, glow): 
        for a in (0, math.pi / 4): self.relief(self.Z, [[(x - r * math.cos(a), y - r * math.sin(a)), (x + r * math.cos(a), y + r * math.sin(a))], [(x + r * math.sin(a), y - r * math.cos(a)), (x - r * math.sin(a), y + r * math.cos(a))]] if a == 0 else [[(x - r * .4, y - r * .4), (x + r * .4, y + r * .4)], [(x + r * .4, y - r * .4), (x - r * .4, y + r * .4)]], max(.8, r * .34), c, glow, "star")


def doom_hammer():
    """155. The old one: black iron, the burning doom eye, one long hooked claw, embers in the shaft."""
    w = M(155); I, L_, E, H = "2B2833", "4A4556", "FF6A1E", "FFC060"
    w.tube("y", 0, 6, 92, 2.7, 2.9, "241C22", "wood"); w.hold(14, 46); w.tube("y", 0, 14, 46, 3.3, 3.3, "4A2418", "wrap", "grip"); w.bands((13, 47, 70), 4.3, L_, 3)
    for y in (53, 58, 63, 76, 81): w.relief(2.7, [[(0, y), (0, y + 3)]], 1.5, E, 200)
    w.tube("y", 0, 0, 6, .4, 3.8, I); w.tube("y", 0, 84, 92, 3.4, 6.2, I)
    w.box(-13, 13, 91, 121, 25, I); w.box(13, 17, 94, 118, 21, L_); w.box(17, 31, 89, 123, 29, I, h1=36, d1=30); w.box(31, 34, 90, 122, 27, L_)          # block, neck, the big striking face
    w.box(-15.5, -13, 93, 119, 22, L_)
    for (x0, y0, a0), (x1, y1, a1) in zip(((-14, 108, 21), (-27, 106, 17), (-39, 101, 12.5), (-49, 93, 7.5)), ((-27, 106, 17), (-39, 101, 12.5), (-49, 93, 7.5), (-56, 82, 1))): w.beam("claw", (x0, y0), (x1, y1), a0, a0 * .75, I if x0 > -30 else L_, "steel", -a0 * .375, a1, 0, a1 * .75)
    w.relief(6.3, [[(-19, 107), (-26, 106)], [(-30, 105), (-36, 102.5)]], 1.7, E, 220)
    w.relief(12.5, [[(-10.5, 106), (-5, 111.5), (5, 111.5), (10.5, 106), (5, 100.5), (-5, 100.5), (-10.5, 106)]], 1.8, E, 230); w.relief(12.5, [[(0, 101), (0, 111)]], 3.2, H, 240); w.relief(12.5, [[(-4.2, 104), (-4.2, 108)], [(4.2, 104), (4.2, 108)]], 1.4, E, 220)      # an eye with a slit pupil
    for x in (-10, 10):
        for y in (94, 118): w.relief(12.5, [[(x - 1.2, y), (x + 1.2, y)]], 2.4, "8A8498", h=1)
    w.tube("y", 0, 120.5, 124, 6, 4.6, L_); w.tube("y", 0, 124, 140, 3.2, .3, "D8481A", "steel", "spike", 90)
    w.q = [(*q[:3], [np.array(v) * (-1, 1, -1) for v in q[3]], *q[4:]) for q in w.q]      # owner: the flat face strikes, the claw points back
    return w, 140


def familia_smiths_mace():
    """157. An apprentice's flanged iron mace: six pointed flanges, copper bands, a ring to hang it on the wall of the forge."""
    w = M(157); I, C, K = "7C8290", "C07A3E", "4A4E5A"
    w.tube("y", 0, 9, 78, 2.7, 2.5, "7A5230", "wood"); w.hold(14, 42); w.tube("y", 0, 14, 42, 3.4, 3.2, "5A3420", "wrap", "grip"); w.bands((13, 43), 4.2, C, 2.6); w.bands((58, 62), 3.5, K, 1.6)
    for a, b in zip(w.ring(0, 3.4, 4.4, 8), w.ring(0, 3.4, 4.4, 8)[1:]): w.beam("loop", a, b, 1.7, 2.2, K, "steel", -1.1)
    w.tube("y", 0, 7, 10.5, 2.6, 4.2, K)
    w.tube("y", 0, 72, 80, 3.2, 6, K); w.bands((80.5,), 6.6, C, 2.6); w.tube("y", 0, 81, 114, 5.2, 5.2, I, part="core"); w.bands((114.5,), 6.4, C, 2.6)
    w.fins(6, 4.6, ((6.5, 82), (10.5, 87), (12, 94), (18.5, 102), (11.5, 110), (6, 113.5)), I, 2.6)
    w.tube("y", 0, 115.5, 119, 5, 3.4, K); w.tube("y", 0, 119, 128, 3.4, .3, "B8C0CE", part="spike")
    return w, 128


def mjolnir():
    """161. Short handle, wide head, the knot cut into the steel, a strap to throw it by."""
    w = M(161); T, H, G, K = "8E98A8", "C9D2DF", "D9A94A", "5C6474"
    for a, b in zip(((0, 13), (-6, 9), (-7, 1), (0, -5), (7, 1), (6, 9)), ((-6, 9), (-7, 1), (0, -5), (7, 1), (6, 9), (0, 13))): w.beam("strap", a, b, 1.5, 2.2, "6A3E26", "plain", -1.1)
    w.tube("y", 0, 12, 18, 3.6, 5.4, G); w.hold(20, 56); w.tube("y", 0, 18, 62, 4.1, 4.4, "70402A", "wrap", "grip"); w.bands((19, 62), 5.4, K, 3); w.tube("y", 0, 62, 70, 5, 9, G)
    d = 32
    w.box(-26, 26, 70, 108, d, T); w.box(-26, 26, 107.5, 112, d - 6, K)
    for s in (-1, 1):
        w.box(s * 26, s * 30, 72, 106, d - 4, K); w.box(s * 30, s * 47, 68, 110, d + 2, T, h1=42); w.box(s * 47, s * 51, 68, 110, d + 2, H, h1=34, d1=d - 6)
        w.relief(d / 2 + 1, [[(s * 32.5, 71), (s * 32.5, 107)], [(s * 44.5, 71), (s * 44.5, 107)]], 1.3, K); w.relief(d / 2 + 1, [[(s * 38.5, 80), (s * 41.8, 89), (s * 38.5, 98), (s * 35.2, 89), (s * 38.5, 80)]], 1.3, G)
    k = d / 2                                                               # the knot: two bands woven round a gold boss
    for m in (1, -1): w.relief(k, [[(-22, 89 + m * 11), (-12, 89 + m * 11), (12, 89 - m * 11), (22, 89 - m * 11)]], 2.2, H)
    w.relief(k, [[(-22, 78), (-22, 100)], [(22, 78), (22, 100)], [(-14, 89), (0, 99.5), (14, 89), (0, 78.5), (-14, 89)]], 2.0, H)
    w.relief(k, [w.ring(0, 89, 4, 8)], 2, G, h=1.6); w.relief(k, [[(-2, 89), (2, 89)]], 4, "BFE4FF", 230, h=1.2)
    for s in (1, -1): w.blade([(s * 53, 100), (s * 58, 106), (s * 55, 111), (s * 62, 119)], pts((0, 1.2), (1, .3)), edge="", th=.6, seg=6, pal=P_("7FC4FF"), hamon=0, glow="9AD8FF", part="arc")
    return w, 117


def P_(c): return dict(dark=dk(c, .3), body=c, light=lt(c, .5), edge=lt(c, .8))


def sage_forge_hammer():
    """162. Navy steel and gold: a waisted head with two flared drums, the sage's blue circle on one side, the forge's ember ring round a gold spike on the other."""
    w = M(162); N, D, G, B = "2C3A66", "1E2848", "D9A93F", "6FD0FF"
    w.tube("y", 0, 9, 84, 2.8, 2.8, D, "steel"); w.hold(16, 46); w.tube("y", 0, 16, 46, 3.5, 3.5, "6B4428", "cord", "grip"); w.bands((15, 47, 64, 68), 4.4, G, 2.4)
    w.tube("y", 0, 0, 5, .6, 5, G); w.tube("y", 0, 5, 9, 5, 3, G); w.relief(3.4, [[(0, 3.6), (0, 6.6)]], 2.6, B, 230, h=1.4)
    w.tube("y", 0, 78, 90, 3, 7, N); w.bands((90,), 7.8, G, 2.4)
    w.box(-11, 11, 90, 116, 24, N); w.box(-12.2, -9.6, 88.5, 117.5, 26, G); w.box(9.6, 12.2, 88.5, 117.5, 26, G)
    for s, r in ((-1, 0), (1, 0)):
        w.tube("x", 103, *sorted((s * 12, s * 27)), *((15.5, 10) if s < 0 else (10, 15.5)), N, part="head"); w.tube("x", 103, *sorted((s * 27, s * 31)), 17.2, 17.2, G, part="head"); w.tube("x", 103, *sorted((s * 31, s * 36)), *((13, 15.6) if s < 0 else (15.6, 13)), D, part="head")
    n = 8
    def round_(x, r, c, gl, wd):                                           # a ring on an end face (in the y, z plane)
        p = [np.array((x, 103 + r * math.cos(2 * math.pi * k / n + math.pi / n), r * math.sin(2 * math.pi * k / n + math.pi / n))) for k in range(n + 1)]; o = np.array((1 if x > 0 else -1, 0, 0)); c0 = np.array((x, 103, 0))
        for a, b in zip(p, p[1:]):
            u = [(c0 + (v - c0) * f) for v, f in ((a, 1), (b, 1), (b, 1 - wd / r), (a, 1 - wd / r))]; w.face_(u, 2, max(2, int(r * .77)), c, "plain", o, "sigil", gl, 0)
    round_(-36.2, 10.5, B, 235, 1.7); round_(-36.2, 6, B, 200, 1.4); round_(-36.2, 2.4, "E6FAFF", 240, 2.3); round_(36.2, 9.5, "FF8A30", 235, 1.9); w.tube("x", 103, 36, 46, 4.4, .3, G, part="spike")
    w.relief(12, [w.ring(0, 103, 8, 8)], 2, G, h=1.2); w.relief(12, [[(-3.4, 103), (3.4, 103)]], 6.8, B, 235, h=1.8); w.relief(12, [[(x, y - .8), (x, y + .8)] for x, y in ((-8, 93), (8, 93), (-8, 113), (8, 113))], 1.8, G, h=1)
    w.tube("y", 0, 116, 119, 7.5, 5.5, G); w.tube("y", 0, 119, 132, 4.2, .3, G, part="spike")
    return w, 132


def starsplitter_hammer():
    """163. A giant's hammer: a golden barrel as big as a boulder, violet hoops, stars set in it that shine, on a long bare iron haft."""
    w = M(163); G, V_, D, S_ = "C99A3C", "7A58B8", "4A3A6A", "FFFBE0"
    w.tube("y", 0, 5, 98, 2.3, 2.5, "4A4358", "steel"); w.hold(14, 50); w.tube("y", 0, 14, 50, 2.9, 2.9, D, "cord", "grip"); w.bands((13, 51, 74, 92), 3.7, V_, 2.2); w.tube("y", 0, 0, 5, 1, 3.8, G); w.tube("y", 0, 94, 100, 3, 6, G)
    c = 120; R = 23
    w.tube("x", c, -38, 38, R, R, G, part="head"); w.tube("x", c, -43, -38, R - 5, R, D, part="head"); w.tube("x", c, 38, 43, R, R - 5, D, part="head")
    for x in (-33, -13, 13, 33): w.tube("x", c, x - 2, x + 2, R + 1.4, R + 1.4, V_, part="hoop")
    f = R * math.cos(math.pi / 8)
    for x, y, r in ((-23, 4, 3.8), (0, -3, 5), (23, 4, 3.8)): w.Z = f; w.star(x, c + y, r, S_, 235)
    w.relief(f, [[(-18.5, c + 2.8), (-6, c - 1.2)], [(6, c - 1.2), (18.5, c + 2.8)]], .8, "FFE08A", 200)       # the line of a constellation
    for s in (1, -1):
        for a, b in (((0, -11), (0, 11)), ((-11, 0), (11, 0))):              # the split star on both striking faces
            o = np.array((s, 0, 0)); p, q = np.array((s * 43.2, c + a[0], a[1])), np.array((s * 43.2, c + b[0], b[1])); t = np.cross((q - p) / 22, o) * 1.6; w.face_([p - t, p + t, q + t, q - t], 22, 3, "FFE08A", "plain", o, "star", 235, 0)
    return w, 146


def the_legacy():
    """164. The head floats: two winged blocks of old steel round a rune stone, a storm gem under and over it, a teal wrapped staff."""
    w = M(164); I, K, G, B, T = "6E7684", "464C58", "D0A040", "78DCFF", "24786C"
    w.tube("y", 0, 7, 76, 2.4, 2.4, K, "steel"); w.hold(18, 50); w.tube("y", 0, 18, 58, 3.1, 3.1, T, "wrap", "grip"); w.bands((17, 38, 59), 3.9, G, 2); w.tube("y", 0, 0, 4, 2.4, 4.4, K); w.tube("y", 0, 4, 9, 4.4, 2.4, K)
    w.tube("y", 0, 70, 80, 2.8, 6.4, I); w.tube("y", 0, 80, 83, 6.4, 5, G)
    for y, r in ((90, 4.2), (127, 3.4)): w.tube("y", 0, y - r * 1.4, y, .3, r, B, "plain", "gem", 220); w.tube("y", 0, y, y + r * 1.4, r, .3, B, "plain", "gem", 220)
    w.box(-9, 9, 97, 119, 22, I)
    for s in (-1, 1):
        w.box(s * 9, s * 13, 100, 116, 16, K); w.box(s * 13, s * 32, 97, 119, 18, I, h1=38, d1=27); w.box(s * 32, s * 36, 89, 127, 27, K, h1=34, d1=24)
        w.beam("wing", (s * 14, 119), (s * 30, 131), 5, 6, K, "steel", -3, 2); w.beam("wing", (s * 14, 97), (s * 30, 85), 5, 6, K, "steel", -3, 2)
        w.relief(12.6, [[(s * 28.5, 98), (s * 28.5, 118)]], 1.4, G); w.relief(11, [[(s * 19, 108), (s * 24, 108)]], 1.4, G, h=2.6)
    w.relief(11, [[(-3, 100.5), (-3, 115.5)], [(-3, 112), (4, 108), (-3, 104)]], 1.9, B, 230)
    for s in (1, -1): w.blade([(s * 3, 84), (s * 8, 89), (s * 4, 92), (s * 10, 97)], pts((0, 1), (1, .3)), edge="", th=.5, seg=6, pal=P_("7FC4FF"), hamon=0, glow="9AD8FF", part="arc")
    return w, 132


def the_librarians_maul():
    """165. A shut book of green granite on a wooden pole: spine with raised bands, stone pages, brass corners, a clasp and a ribbon."""
    w = M(165); C, D, G, P0 = "3E8A86", "2C6460", "C89A48", "C9CEC6"
    w.tube("y", 0, 5, 80, 2.5, 3, "8A6438", "wood"); w.hold(12, 42); w.tube("y", 0, 12, 42, 3.3, 3.3, "3A5A58", "cord", "grip"); w.bands((11, 43, 60), 4, G, 2); w.tube("y", 0, 0, 5, 2.6, 3.8, G); w.tube("y", 0, 74, 82, 3.4, 6.5, G)
    y0, y1 = 82, 134; Z = 13
    w.box(-19, 24, y0 + 3, y1 - 3, 2 * Z - 7, P0, "pages", "pages")
    for s in (1, -1): w.beam("cover", (-22, (y0 + y1) / 2), (27, (y0 + y1) / 2), y1 - y0, 4, C, "stone", Z - 4 if s > 0 else -Z)
    w.beam("spine", (-24, y0), (-24, y1), 6, 2 * Z - 3, D, "stone", -Z + 1.5); w.beam("spine", (-27.5, y0), (-27.5, y1), 3, 2 * Z - 10, D, "stone", -Z + 5)
    for y in (90, 102, 114, 126): w.beam("rib", (-25, y - 1.6), (-25, y + 1.6), 9, 2 * Z - .6, G if y in (90, 126) else C, "steel", -Z + .3)
    w.relief(Z, [[(-17, y0 + 4), (23, y0 + 4), (23, y1 - 4), (-17, y1 - 4), (-17, y0 + 4)]], 1.2, D)
    for x, sx in ((-19, 1), (25, -1)):
        for y, sy in ((y0 + 2, 1), (y1 - 2, -1)):
            if x > 0: w.relief(Z, [[(x, y), (x - 7, y)], [(x, y), (x, y + 7 * sy)], [(x - 1, y + 1 * sy), (x - 4, y + 4 * sy)]], 3.2, G, h=1.2)
    w.relief(Z, [w.ring(3, 112, 8, 8)], 1.8, "90F0E0", 200); w.relief(Z, [[(-3.5, 112), (3, 115.5), (9.5, 112), (3, 108.5), (-3.5, 112)]], 1.3, "D8FFF6", 210); w.relief(Z, [[(1.6, 112), (4.4, 112)]], 2.8, "D8FFF6", 240, h=1.1)      # the reading eye
    w.relief(Z, [[(-7, 95), (13, 95)], [(-4, 91.5), (10, 91.5)]], 1.3, P0)
    w.box(27, 29.5, 104, 112, 2 * Z + 1.5, G, part="clasp"); w.relief(Z, [[(22, 108), (28, 108)]], 5, G, h=1.4)
    w.strip([(12, 86, 3), (13.5, 77, 3.6), (11, 68, 4.2), (13, 59, 5)], 3.4, "A8283A")
    return w, 134


def time_hammer():
    """166. A chronomancer's stone: two carved blocks, burning cracks, a clock between them whose hands turn, sand running off the shaft."""
    w = M(166); T, D, O, H = "A8A096", "78706A", "FF8A3C", "FFD8A0"
    w.tube("y", 0, 10, 82, 2.6, 2.6, T, "stone"); w.hold(18, 48); w.tube("y", 0, 18, 48, 3.3, 3.3, "5A4A3E", "wrap", "grip"); w.bands((17, 49, 66), 4.3, D, 3); w.tube("y", 0, 0, 5, 1.6, 4.8, D, "stone"); w.tube("y", 0, 5, 11, 4.8, 2.4, D, "stone"); w.tube("y", 0, 76, 88, 3, 8, T, "stone")
    c = 106
    for s in (-1, 1):
        w.box(s * 12, s * 17, 95, 117, 18, D, "stone"); w.box(s * 17, s * 38, 88, 124, 28, T, "stone"); w.box(s * 38, s * 41, 91, 121, 24, D, "stone")
        w.relief(14, [[(s * 20, 91), (s * 35, 91), (s * 35, 121), (s * 20, 121), (s * 20, 91)]], 1.2, D); w.relief(14, [[(s * 32.5, 119), (s * 30, 113), (s * 26.5, 110), (s * 27.5, 104), (s * 23, 99.5), (s * 22, 94)], [(s * 26.5, 110), (s * 22.5, 112.5)], [(s * 27.5, 104), (s * 32, 101), (s * 33, 97)]], 1.1, "E8651E", 150, h=.4)
    w.beam("drum", (-15, c), (15, c), 30, 20, T, "stone", -10)
    w.relief(10, [w.ring(0, c, 13, 8)], 3, "B87A3C", h=3, kind="steel"); w.relief(10, [[(r * math.sin(t), c + r * math.cos(t)) for r in (8.4, 10.6)] for t in (k * math.pi / 6 for k in range(12))], 1.2, O, 220, h=1)
    a = len(w.q); w.relief(11, [[(0, c - 2), (0, c + 8.5)]], 1.3, H, 240, "hand"); m = len(w.q); w.relief(11.6, [[(-1.4, c), (6, c)]], 1.6, H, 240, "hand")
    w.spins = [(a, m, (0, c, 0), (0, 0, -1), 1.2), (m, len(w.q), (0, c, 0), (0, 0, -1), .3)]
    w.relief(12, [[(-1.3, c), (1.3, c)]], 2.6, "B87A3C", h=1.4)
    for x, y in ((-20, 84), (22, 81), (-24, 77), (18, 73), (26, 86), (-17, 70)): w.box(x, x + 1.8, y, y + 1.8, 1.8, O, "plain", "sand", glow=220)
    return w, 124


def vanguard_hammer():
    """167. The front line's warhammer: a riveted steel block, a beak behind it, the crimson stripe, and a long ribbon wound down the shaft."""
    w = M(167); T, H, K, R_ = "98A2B2", "D5DCE6", "586070", "B01C30"
    w.tube("y", 0, 7, 88, 2.4, 2.4, T, "steel"); w.hold(12, 40); w.tube("y", 0, 12, 40, 3.2, 3.2, "3A2A30", "cord", "grip"); w.bands((11, 41), 4.1, K, 2.6); w.tube("y", 0, 0, 7, 4.4, 3, K)
    for s in (1, -1): w.beam("langet", (0, 72), (0, 92), 3.4, 1.2, K, "steel", 2.1 if s > 0 else -3.3)      # the steel straps that hold the head on the shaft
    w.tube("y", 0, 84, 92, 3.4, 7, K)
    w.box(-12, 10, 92, 118, 22, T); w.box(-15, -12, 94, 116, 18, K); w.box(-30, -15, 90, 120, 24, T, h1=26); w.box(-34, -30, 88.5, 121.5, 27, H)
    w.box(10, 13, 94, 116, 19, K)
    for (x0, y0, a0), (x1, y1, a1) in (((13, 107, 17), (24, 106, 11)), ((24, 106, 11), (34, 102, 6)), ((34, 102, 6), (43, 95, .8))): w.beam("beak", (x0, y0), (x1, y1), a0, a0 * .8, H, "steel", -a0 * .4, a1, 0, a1 * .8)
    w.relief(11, [[(-10, 95), (8, 115)]], 5, R_, h=.8)
    for x in (-9.5, 7.5):
        for y in (95, 115): w.relief(11, [[(x - 1, y), (x + 1, y)]], 2, H, h=1.3)
    w.box(-6, 4, 118, 121, 14, K); w.tube("y", -1, 121, 134, 3.4, .3, H, part="spike")
    c = [(5.2 * math.sin(k * .8), 80 - k * 2.6, 5.2 * math.cos(k * .8)) for k in range(15)]                                                # really round the shaft
    for p, q in zip(c, c[1:]):
        o = np.array((p[0] + q[0], 0, p[2] + q[2]))
        for s in (1, -1): w.face_([np.array(p) + (0, -1.7, 0), np.array(p) + (0, 1.7, 0), np.array(q) + (0, 1.7, 0), np.array(q) + (0, -1.7, 0)], 4, 3, R_, "plain", o * s, "ribbon", 0, 0)
    w.strip([(-2, 82, 3), (6, 83, 5), (13, 79, 6), (17, 71, 5.5), (23, 66, 4), (27, 56, 3)], 4.2, R_); w.strip([(-2, 80, 3), (4, 77, 4.6), (9, 70, 5), (11, 61, 4.4), (16, 54, 3.6), (17, 45, 3)], 3.8, "8A1424")
    return w, 134


def vassal_hammer():
    """168. The seven star hammer: old iron with a wide striking face, the seven stars cut into its side, the vassal jewel, a plain worn haft."""
    w = M(168); I, D, L_, J = "6E4A3C", "4A3430", "9A7058", "FFC24A"
    w.tube("y", 0, 5, 84, 3, 2.6, "84582F", "wood"); w.hold(10, 38); w.tube("y", 0, 10, 38, 3.6, 3.4, "4A2E20", "wrap", "grip"); w.bands((39.5,), 4.1, D, 2.4); w.tube("y", 0, 0, 5, 4, 4.4, D)
    w.tube("y", 0, 74, 90, 3, 8, D)
    w.box(-14, 14, 90, 124, 28, I); w.box(-19, -14, 89, 125, 30, L_); w.box(-36, -19, 85, 129, 36, I, h1=36, d1=30); w.box(-40, -36, 84, 130, 38, D)
    w.box(14, 18, 91, 123, 26, L_); w.box(18, 28, 93, 121, 24, I); w.box(28, 34, 93, 121, 24, D, h1=18, d1=15)
    w.tube("y", 0, 124, 128, 7, 6, L_); w.tube("y", 0, 128, 134, 4.6, 3, D)
    stars = [(x, y) for x, y in ((-11, 97), (-5.5, 95), (-3, 101), (3, 102.5), (4, 110), (10.5, 113), (11.5, 105.5))]; w.Z = 14
    w.relief(14, [[stars[k] for k in (0, 1, 2, 3, 4, 5, 6, 3)]], .8, "E8C890", 150)
    for x, y in stars: w.star(x, y, 1.9, "FFF2C8", 235)
    w.relief(14, [w.ring(-7, 114, 5.4, 8)], 1.8, L_, h=1.4, kind="steel"); w.relief(14, [[(-9.8, 114), (-4.2, 114)]], 5.6, J, 225, h=2.2)
    return w, 134


R = dict(doom_hammer=doom_hammer, familia_smiths_mace=familia_smiths_mace, mjolnir=mjolnir, sage_forge_hammer=sage_forge_hammer, starsplitter_hammer=starsplitter_hammer, the_legacy=the_legacy, the_librarians_maul=the_librarians_maul, time_hammer=time_hammer, vanguard_hammer=vanguard_hammer, vassal_hammer=vassal_hammer)
# length in the hand, in blocks (a player is 1.8): a real one-handed mace is about 0.55 m and a war hammer 1.2 to 1.5 m; drawn a little bigger, as Minecraft's own swords are. The owner's yes: 2026-12-27
LORE = dict(doom_hammer=1.6, familia_smiths_mace=1.1, mjolnir=1.0, sage_forge_hammer=1.6, starsplitter_hammer=2.4, the_legacy=1.9, the_librarians_maul=1.7, time_hammer=1.6, vanguard_hammer=1.5, vassal_hammer=1.5)
NUMBER = dict(zip(R, (155, 157, 161, 162, 163, 164, 165, 166, 167, 168)))


if __name__ == "__main__":
    from multiprocessing import Pool
    import json, all_run
    from swords_ref import turned
    from PIL import Image, ImageDraw, ImageFont
    if "--next" in sys.argv: from maces2 import R, LORE, NUMBER
    if "--poles" in sys.argv: from poles2 import R, LORE, NUMBER
    if "--poles3" in sys.argv: from poles3 import R, LORE, NUMBER
    if "--whips" in sys.argv: from poles4 import R, LORE, NUMBER
    if "--shields" in sys.argv: from shields import R, LORE, NUMBER
    out, png = sys.argv[1:3]; only = sys.argv[3].split(",") if len(sys.argv) > 3 and sys.argv[3][0] != "-" else list(R); all_run.RS.update(R); os.makedirs(out, exist_ok=True); F_ = lambda n: ImageFont.load_default(n)
    lang = json.load(open(os.path.join(V.A, "lang/en_us.json"))); W_, H_ = (680, 640) if "--hand" in sys.argv else (560, 720)
    def build(i, size):
        """all_run.build at `size` blocks in the hand."""
        real = all_run.export; old = V.load(all_run.mesh_of(i)[0]); s3 = V.gl.read_display(A.display(i), "thirdperson_righthand")[2]
        all_run.export = lambda *a: real(*a, length=size / old["place"][3] / s3)
        try: return all_run.build(i, out)
        finally: all_run.export = real
    def held(i):
        import compare as CP; low = i in ("rems_morning_star", "aurora_tonic_tray", "efreetis_kusarigama")
        m, q = build(i, LORE[i]); ly, P, _, _ = V.load(all_run.mesh_of(i)[0])["quads"]; o = V.load(all_run.mesh_of(i)[0]); now = np.ptp(P[ly == 0][..., 1]) * o["place"][3] * V.gl.read_display(A.display(i), "thirdperson_righthand")[2]
        im = Image.new("RGB", (W_, H_ + 90), (16, 18, 26)); im.paste(CP.hand(m, os.path.join(out, i), i, W_, H_, arm=18 if low else 38, yaw=125, dist=6.2, target=(.1, 1.15, -1.0), bg=(.36, .39, .46), bright=1), (0, 0)); d = ImageDraw.Draw(im)
        d.text((12, H_ + 6), "%d. %s" % (NUMBER[i], lang["item.anime_multiverse." + i]), font=F_(32), fill="white"); d.text((12, H_ + 46), "%.1f blocks long (now %.1f)" % (LORE[i], now), font=F_(28), fill=(255, 214, 110)); return im
    def upright(m, i):
        """The tray and the hanging ball are shown the way they hang in the hand."""
        if i not in ("rems_morning_star", "aurora_tonic_tray"): return m
        from maces2 import DOWN
        a = math.atan2(-DOWN[0], -DOWN[1]); T = np.array(((math.cos(a), math.sin(a), 0), (-math.sin(a), math.cos(a), 0), (0, 0, 1)))
        return dict(m, quads=tuple(q @ T if getattr(q, "shape", (0,))[-1] == 3 else q for q in m["quads"]))
    def cell(i):
        m, q = all_run.build(i, out); print(i, q, flush=True); k = os.path.join(out, i); m = upright(m, i); im = Image.new("RGB", (W_, H_ + 50), (16, 18, 26)); im.paste(turned(m, k, W_, H_, 28), (0, 0)); d = ImageDraw.Draw(im)
        d.text((12, H_ + 6), "%d. %s" % (NUMBER[i], lang["item.anime_multiverse." + i]), font=F_(32), fill="white"); return im
    cell = held if "--hand" in sys.argv else cell
    with Pool(4) as p: c = p.map(cell, only)
    n = min(5, len(c)); im = Image.new("RGB", (n * (W_ + 8), (len(c) + n - 1) // n * (c[0].height + 8)), (16, 18, 26))
    for k, x in enumerate(c): im.paste(x, (k % n * (W_ + 8), k // n * (c[0].height + 8)))
    im.save(png, quality=90)
