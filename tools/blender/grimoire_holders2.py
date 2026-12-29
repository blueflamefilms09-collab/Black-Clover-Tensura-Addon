"""The second design of the book holders (owner, 2026-12-26: the book must really be held, face another way in each holder, and the clips must pop open when it is summoned). Proposal, not in the mod.
    python -B tools/blender/grimoire_holders2.py DUMP_DIR OUT_DIR SKIN SIZE SAMPLES HOLDER:BOOK:TICK,TICK[:near|far]...      DUMP_DIR: closed books of DumpClover.java, and BOOK_film/ for the opening one
Every holder is built in the frame of its book: x across, y up, z out of the body, the book standing on z = LAY. So every strap touches it, whatever way the book is turned.
Moving parts are hinges (pivot, axis, degrees, first and last tick, parent): the same few numbers can drive them in the game."""
import math, os, sys
import bpy, numpy as np
from mathutils import Matrix, Quaternion, Vector as V
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import grimoire_holders as g
from grimoire_holders import X, Y, Z, BROWN, DARK, TAN, WINE, BLACK, GOLD, STEEL, WOOD, R as RIGHT, Lf as LEFT
LAY, IRON = .35, (112, 118, 132)
ease = lambda x: max(0, min(1, x)) ** 2 * (3 - 2 * max(0, min(1, x)))


def snap(x):
    """springs open: past the end and back"""
    x = max(0, min(1, x)); return 1 - (1 - x) ** 2 * math.cos(x * 7.5) if x < 1 else 1


def frame(o, x, z, tilt=0): x, z = V(x), V(z); y = z.cross(x); return Matrix((( x.x, y.x, z.x, o[0]), (x.y, y.y, z.y, o[1]), (x.z, y.z, z.z, o[2]), (0, 0, 0, 1))) @ Matrix.Rotation(math.radians(tilt), 4, "Z")
right = lambda y, tilt=0, z=0, out=4.3: frame((-out, y, z), (0, 0, 1), (-1, 0, 0), tilt)
left = lambda y, tilt=0, z=0, out=4.3: frame((out, y, z), (0, 0, -1), (1, 0, 0), tilt)
back = lambda y, tilt=0: frame((0, y, -2.35), (-1, 0, 0), (0, 0, -1), tilt)


class Rig(g.Holder):
    def __init__(self, seed): super().__init__(seed); self.m, self.parts = Matrix.Identity(4), {}
    def quad(self, pts, r, n, *a, **k): super().quad([self.m @ V(p) for p in pts], r, self.m.to_3x3() @ V(n), *a, **k)
    def hinge(self, name, pivot, axis, deg, t0, t1, parent=None): self.parts[name] = (self.m @ V(pivot), (self.m.to_3x3() @ V(axis)).normalized(), deg, t0, t1, parent); self.at = name
    def pose(self, name, t):
        if name not in self.parts: return Matrix.Identity(4)
        p, ax, deg, t0, t1, parent = self.parts[name]; m = Matrix.Translation(p) @ Matrix.Rotation(math.radians(deg * snap((t - t0) / (t1 - t0))), 4, ax) @ Matrix.Translation(-p)
        return self.pose(parent, t) @ m if parent else m
    def rows(self, t):
        out = []; P = {k: self.pose(k, t) for k in {q[0] for q in self.q}}
        for at, pts, uv, n in self.q: m = P[at]; k = (m.to_3x3() @ V(n)); out += [[*(m @ V(p)), *c, 1, *k] for p, c in zip(pts, uv)]
        return out


def links(h, a, b, n, col=IRON, size=1.0, w=.30):
    """a real chain: closed links, every second one turned a quarter, each hooked through the next"""
    a, b = V(a), V(b); d = b - a; t = d.normalized(); L = size * 1.55; step = L - 2 * w - .04; k = max(1, round((d.length - L) / step) + 1); N = V(n).normalized(); S = t.cross(N).normalized()
    for i in range(k):
        c = a + t * (L / 2 + (d.length - L) * (i / (k - 1) if k > 1 else .5)); s, o = (S, N) if i % 2 == 0 else (N, S)
        for f in (-1, 1): h.bar(c + s * f * (size * .5 - w / 2), (w, L - w, w), "metal", col, s, t, o, "fblr"); h.bar(c + t * f * (L / 2 - w / 2), (size - w * .6, w, w), "metal", col, s, t, o, "fbud")


def jaw(h, F, x, edge, stop, zf, name, t0, col=BROWN, width=1.0, chain=None, clip=None, swing=(-74, -62, -46), z0=.1):
    """one half of a band: from the back over the edge (y = edge) and down the front to y = stop, lying on the book. Three hinged pieces, so it whips back when the clip lets go. clip = metal of the clip at its end"""
    h.m = F; mid = edge + (stop - edge) * .5; P = [V((x, edge, z0)), V((x, edge, zf)), V((x, mid, zf)), V((x, stop, zf))]; N = [Y, Z, Z]
    for i in range(3):
        h.hinge(name + "abc"[i], P[i], X, swing[i], t0 + i * .5, t0 + 5 + i * 1.3, name + "abc"[i - 1] if i else None)
        if chain: links(h, P[i] + N[i] * .25, P[i + 1] + N[i] * .25, N[i], chain, width * .95)
        else: h.strap([P[i], P[i + 1] + (Z * .3 if i == 0 else V((0, 0, 0)))], [N[i]], width, .3, col, **({"holes": 1} if i == 1 else {}))
    if clip: h.buckle(P[3] + V((0, .55, .5)), width + .75, 1.5, clip, t=.36)
    h.at = "body"


def spring(h, F, c, w, l, metal, t0=0, on=None):
    """the snap clip that lets go first: a tongue on a pin, flips out"""
    h.m = F; c = V(c); h.at = on or "body"; h.bar(c, (w + .5, .5, .5), "metal", metal, faces="fbudlr"); h.hinge("clip%d" % len(h.parts), c + Z * .2, X, 118, t0, t0 + 3.5, on); h.bar(c + V((0, l / 2, .38)), (w, l, .34), "metal", metal, faces="fbudlr"); h.at = "body"


def back_plate(h, F, w, hh, col, **o): h.m = F; h.bar((0, 0, LAY / 2 - .05), (w, hh, LAY), "leather", col, stitch=1, **o)


# ---------------------------------------------------------------- the six; b = (width, height, thickness) of the closed book in player pixels. They return the book's place and the way it slides out
def place(F, roll=0, up=0): return F @ Matrix.Translation((0, up, 0)) @ Matrix.Rotation(math.radians(roll), 4, "Z")


def belt(h, b):
    """1: upright, leaning forward, low cup; the strap carries a brass ring that frames the emblem"""
    w, t, T = b; F = right(7.35, 13); zf = LAY + T * .94; bot = -t / 2
    h.ring(-4.3, 4.3, -2.3, 2.3, 13.1, 1.9, .45, BROWN, stitch=1); h.buckle((0, 13.1, 2.95), 3.2, 2.9)
    for x in (-.27, .27):
        a = F @ V((x * w, t / 2 - .4, .1)); h.strap([(-4.8, 14.3, a.z * .8), (-4.8, 12.0, a.z * .9), (-4.75, a.y, a.z)], [-X, -X], 1.3, .32, DARK, stitch=0); h.stud((-5.25, 13.1, a.z * .85), .8, **RIGHT)
    back_plate(h, F, w + .5, t + .5, BROWN); cup = .27 * t
    h.bar((0, bot - .18, LAY + T / 2), (w + .7, .36, T + .5), "leather", BROWN); h.bar((0, bot + cup / 2 - .2, zf + .2), (w + .7, cup, .36), "leather", BROWN, stitch=1)
    for s in (-1, 1): h.bar((s * (w / 2 + .2), bot + .62 * t / 2, LAY + T / 2), (.36, .62 * t, T + .3), "leather", BROWN, stitch=1, show="lr"); h.bar((s * (w / 2 - .5), bot + .35, zf + .32), (1.5, 1.4, .42), "metal", GOLD, faces="fudlr"); h.bar((s * (w / 2 - .5), bot - .35, LAY + T / 2), (1.5, .3, T + .8), "metal", GOLD, faces="dlrf")
    h.hinge("a", (0, t / 2 + .25, .1), X, -78, 2, 7); h.strap([(0, t / 2 + .05, .1), (0, t / 2 + .05, zf + .3)], [Y], 1.7, .32, DARK)
    h.hinge("b", (0, t / 2 + .05, zf), X, -88, 2.4, 8.5, "a"); r = 2.35; h.strap([(0, t / 2 + .1, zf), (0, r - .1, zf)], [Z], 1.7, .3, DARK, stitch=0)
    for i in range(8): a = i * math.pi / 4; o = V((math.sin(a), math.cos(a), 0)); h.bar(V((0, 0, zf + .26)) + o * r, (2 * r * math.tan(math.pi / 8) + .25, .62, .46), "metal", GOLD, ax=V((math.cos(a), -math.sin(a), 0)), ay=o, faces="fudlr")
    h.strap([(0, -r + .1, zf + .1), (0, bot + cup * .45, zf + .42)], [Z], 1.5, .3, DARK); h.at = "body"
    spring(h, F, (0, bot + cup * .28, zf + .62), 1.7, 1.5, GOLD); return place(F), Y


def shoulder(h, b):
    """2: the book hangs on its side, spine up, in two bands that close round it like a book strap"""
    w, t, T = b[1], b[0], b[2]; F = right(8.1, 0); zf = LAY + T * .94
    g.sling(-1, h, WINE, y=13.0)
    for z in (-1, 1):
        a = F @ V((z * .3 * w, t / 2 + .5, .3)); h.strap([(-4.3, 13.5, z * 2.3), (-4.45, a.y, a.z)], [(-1, 0, z)], 1.2, .3, WINE); h.m = F
        for c in ((-.55, 0), (.55, 0), (0, -.45), (0, .45)): h.bar((z * .3 * w + c[0], t / 2 + .75 + c[1], .35), (.3 if c[0] else 1.4, 1.2 if c[0] else .3, .36), "metal", GOLD, faces="fbudlr")
        h.m = Matrix.Identity(4)
    back_plate(h, F, w * .86, t * .8, WINE)
    for s in (-1, 1):
        jaw(h, F, s * .3 * w, t / 2 + .05, -.02 * t, zf, "u%d" % s, 2 + (s > 0), WINE, 1.25, clip=GOLD)
        G = F @ Matrix.Rotation(math.pi, 4, "Z"); jaw(h, G, -s * .3 * w, t / 2 + .05, .14 * t, zf, "d%d" % s, 2.3 + (s > 0), WINE, 1.25, swing=(-60, -30, -20))
        spring(h, F, (s * .3 * w, -.14 * t, zf + .62), 1.3, 1.5, GOLD, s > 0, "d%dc" % s)
    return place(F, -90), V((0, 0, 1))


def satchel(h, b):
    """3: dropped into the bag edge first, the spine looks out; a flap over it with two clips"""
    w, t, T = b[1], b[0], b[2]; g.sling(1, h, DARK, 1.6); F = left(6.6, 0, -.5) @ Matrix.Rotation(math.radians(-9), 4, "X"); D = T + 1.0; W = w + 1.0; bot, top = -t / 2 - .5, t / 2 - 2.0; zf = D + .3
    for s in (-1, 1): h.strap([(4.35, 13.2, s * 2.3), (4.6, 10.2, s * 3.6 - .5)], [(1, 0, s)], 1.2, .3, DARK)
    h.m = F; h.bar((0, (bot + t / 2 + .6) / 2, .15), (W, t / 2 + .6 - bot, .3), "leather", BROWN); h.bar((0, bot, zf / 2), (W, .4, zf), "leather", BROWN)
    h.bar((0, (bot + top) / 2, zf), (W, top - bot, .4), "leather", BROWN, stitch=1); h.bar((0, top - .3, D / 2 + .1), (W - .4, .1, D - .2), "dark", (60, 40, 30), faces="u")
    for s in (-1, 1): h.bar((s * W / 2, (bot + top) / 2 + .4, zf / 2), (.4, top - bot + .8, zf), "leather", DARK, stitch=1, show="lr"); h.bar((s * (W / 2 - .5), bot + .4, zf + .15), (1.4, 1.4, .4), "metal", GOLD, faces="fudlr")
    f = W * .62; h.hinge("a", (0, t / 2 + .5, .1), X, -80, 3, 9); h.bar((0, t / 2 + .5, D / 2 + .2), (f, .4, D + .5), "leather", DARK, show="u", stitch=1)
    h.hinge("b", (0, t / 2 + .5, zf + .2), X, -70, 3.5, 11, "a"); h.bar((0, .6 + t / 2 - t * .4, zf + .45), (f, t * .8, .4), "leather", DARK, stitch=1, clover=0)
    for s in (-1, 1): h.strap([(s * f * .32, -.06 * t, zf + .6), (s * f * .32, -.36 * t, zf + .6)], [Z], .95, .28, TAN)
    h.at = "body"
    for s in (-1, 1): spring(h, F, (s * f * .32, -.41 * t, zf + .55), 1.1, 1.5, GOLD, s > 0)
    return place(F, -90), Y


def back_x(h, b):
    """4: slanted on the back on a wooden cross; four steel claws hold the corners of the book"""
    w, t, T = b; F = back(17.6, 24); zf = LAY + .75 + T * .94
    for s in (-1, 1):
        h.strap([(s * 2.8, 13.8, 2.3), (s * 2.8, 24.3, 2.3), (s * 2.8, 24.3, -2.4), (s * 1.2, 19.5, -2.7)], [Z, Y, -Z], 1.5, .35, BROWN, stitch=1); h.strap([(s * 2.8, 13.8, 2.3), (s * 4.3, 13.4, 2.3), (s * 4.3, 13.4, -2.4), (s * 1.2, 16, -2.7)], [Z, (s, 0, 0), -Z], 1.2, .3, BROWN); h.buckle((s * 2.8, 17.2, 2.9), 2.2, 1.8, STEEL, t=.4)
    h.strap([(-2.8, 20.4, 2.65), (2.8, 20.4, 2.65)], [Z], 1.0, .3, DARK, holes=1); h.buckle((0, 20.4, 3.1), 1.7, 1.6, STEEL, t=.36)
    h.m = F; dg = V((w / 2, t / 2, 0)); L = dg.length
    for i, s in enumerate((-1, 1)): d = V((s * dg.x, dg.y, 0)).normalized(); h.bar((0, 0, .3 + .32 * i), (1.0, 2 * L + .5, .5), "wood", WOOD, ax=d.cross(Z), ay=d, faces="fbudlr")
    h.bar((0, 0, .9), (2.2, 2.2, .3), "metal", STEEL, faces="fudlr"); lay = LAY + .75
    for sx in (-1, 1):
        for sy in (-1, 1):
            n = "c%d%d" % (sx, sy); d = V((sx * dg.x, sy * dg.y, 0)).normalized(); s = d.cross(Z); c = V((sx * w / 2, sy * t / 2, 0)); h.hinge(n, c + d * .7 + Z * .3, s, 100, .5 * (sx + 1) + .25 * (sy + 1), 5 + .5 * (sx + 1))
            q = c - V((sx * .75, sy * .75, 0)); h.bar(q + Z * (zf + .22), (2.3, 2.3, .42), "metal", STEEL, faces="fbudlr"); h.stud(q + Z * (zf + .5), .9, (190, 48, 52))
            h.bar((c.x + sx * .2, q.y, zf / 2 + .2), (.4, 2.3, zf + .3), "metal", STEEL, faces="fbudlr"); h.bar((q.x, c.y + sy * .2, zf / 2 + .2), (2.3, .4, zf + .3), "metal", STEEL, faces="fbudlr")
    h.at = "body"; return place(F) @ Matrix.Translation((0, 0, .75)), Z


def chains(h, b):
    """5: no leather: a heavy chain over the shoulder, the book in an iron tray, two chains locked across it"""
    w, t, T = b; F = left(7.7, 12); zf = LAY + T * .94; e = .55; m, a = (4.35, 13.3), (-2.9, 24.35)
    for z in (1, -1): links(h, (m[0], m[1], z * 2.62), (a[0], a[1], z * 2.62), (0, 0, z), IRON, 1.35, .38)
    links(h, (a[0], 24.6, 2.9), (a[0], 24.6, -2.9), Y, IRON, 1.35, .38)
    for x, z in ((-.36, 2.6), (.36, -2.6)): p = F @ V((x * w, t / 2 + .3, .3)); links(h, (m[0] + .15, m[1] + .1, z), p, (1, 0, 0), IRON, 1.1, .34)
    h.m = F; I = (78, 82, 96)
    for s in (-1, 1):
        h.bar((s * (w / 2 - .4), 0, LAY / 2), (1.0, t + .6, LAY), "metal", I, faces="fbudlr"); h.bar((0, s * (t / 2 - .4), LAY / 2), (w, 1.0, LAY), "metal", I, faces="fbud"); h.bar((s * w * .36, t / 2 + .5, .3), (1.1, 1.0, .5), "metal", IRON, faces="fbudlr")
        h.bar((s * (w / 2 - .7), -t / 2 - .2, LAY + T / 2), (1.6, .4, T + .7), "metal", I, faces="fbudlr"); h.bar((s * (w / 2 - .7), -t / 2 + .45, zf + .25), (1.6, 1.7, .4), "metal", I, faces="fbudlr"); h.stud((s * (w / 2 - .7), -t / 2 + .55, zf + .5), .7, IRON)
    S = Matrix.Rotation(math.pi / 2, 4, "Z")
    for k, y in enumerate((.33 * t, -.24 * t)):
        jaw(h, F @ S, y, w / 2 + .1, .62, zf, "l%d" % k, 2.5 + k * .6, chain=IRON, width=1.05, swing=(-70, -46, -52)); jaw(h, F @ S.inverted(), -y, w / 2 + .1, .62, zf, "r%d" % k, 2.8 + k * .6, chain=IRON, width=1.05, swing=(-70, -46, -52))
    for k, y in enumerate((.33 * t, -.24 * t)):
        h.m = F; c = V((0, y, zf + .55)); s = 1.0 if k else .72; h.hinge("lock%d" % k, c + V((-.7 * s, .9 * s, 0)), Z, 42, .3 * k, 3, "l%dc" % k)
        h.bar(c + V((0, -.25 * s, .2)), (2.1 * s, 1.9 * s, .8), "metal", GOLD, faces="fbudlr"); h.bar(c + V((0, -.2 * s, .65)), (.45 * s, .8 * s, .1), "dark", (40, 30, 20), faces="f")
        for q in (-1, 1): h.bar(c + V((q * .7 * s, 1.0 * s, .15)), (.36, 1.1 * s, .4), "metal", STEEL, faces="fblr")
        h.bar(c + V((0, 1.55 * s, .15)), (1.76 * s, .36, .4), "metal", STEEL, faces="fbudlr"); h.at = "body"
    return place(F), Z


def thigh(h, b):
    """6: flat against the side of the leg, the book lying on its side in an open tray; a lid with two toggles"""
    w, t, T = b[1], b[0], b[2]; F = right(6.3, 0); zf = LAY + T + .15; bot, top = -t / 2, t / 2
    h.ring(-4.3, 4.3, -2.3, 2.3, 13.0, 1.4, .4, BLACK, holes=1); h.buckle((0, 13.0, 2.9), 2.4, 2.1, STEEL); h.strap([(-4.78, 13.4, 0), (-4.5, 6.3 + top, 0)], [-X], 1.5, .3, BLACK, stitch=0); h.stud((-5.15, 12.8, 0), .8, STEEL, **RIGHT)
    for y in (4.2, 8.2): h.ring(-4.28, .1, -2.28, 2.28, y, 1.0, .3, BLACK, holes=1); h.buckle((-1.7, y, 2.75), 1.6, 1.5, STEEL, t=.34)
    back_plate(h, F, w + .6, t + .6, BLACK); h.bar((0, bot - .2, zf / 2 + .1), (w + .8, .4, zf + .2), "leather", BLACK); h.bar((0, bot + .55, zf + .15), (w + .8, 1.7, .36), "leather", BLACK, stitch=1)
    for s in (-1, 1):
        h.bar((s * (w / 2 + .22), 0, zf / 2 + .1), (.36, t + .2, zf + .2), "leather", BLACK, stitch=1, show="lr"); h.bar((s * (w / 2 - .15), -.05 * t, zf + .15), (.95, t * .82, .36), "leather", BLACK); h.bar((s * (w / 2 - .3), bot + .3, zf + .3), (1.5, 1.4, .42), "metal", STEEL, faces="fudlr")
    h.hinge("a", (0, top + .3, .1), X, -112, 2, 8); h.bar((0, top + .25, zf / 2 + .15), (w + .9, .4, zf + .5), "leather", BLACK, stitch=1, show="u"); h.bar((0, top - .35, zf + .4), (w + .9, 1.5, .36), "leather", BLACK, stitch=1)
    for s in (-1, 1): h.bar((s * (w / 2 - .1), top - .05, zf + .5), (1.2, 1.0, .4), "metal", STEEL, faces="fudlr")
    h.at = "body"
    for s in (-1, 1): spring(h, F, (s * (w / 2 - .15), top - 1.75, zf + .5), 1.0, 1.5, STEEL, .6 * (s > 0))
    return place(F, -90), Y


HOLDERS = dict(belt=belt, shoulder=shoulder, satchel=satchel, back=back_x, chains=chains, thigh=thigh); SCALE = dict(back=.66, thigh=.53)
VIEW = {"belt": ((58, 10, 25, 9.5), (30, 10, 40, 16)), "shoulder": ((62, 10, 25, 10), (30, 10, 40, 16)), "satchel": ((-58, 16, 25, 9), (-14, 10, 40, 16)), "back": ((158, 10, 25, 18), (140, 10, 40, 16)), "chains": ((-56, 10, 25, 10), (-14, 10, 40, 16)), "thigh": ((58, 14, 25, 8.5), (30, 10, 40, 16))}
OUT, FLY, READ = 5.5, 9.5, 21                                                                                               # ticks: the book leaves, flies, is in front of its owner


def book_at(m, way, s, t):
    """slides out of the holder, then flies to the place an open grimoire floats at"""
    if t <= OUT: return m
    d = m.to_3x3().normalized() @ V((0, 0, 0)); F, slide = way; k = ease((t - OUT) / (FLY - OUT)); a = Matrix.Translation(F * slide * k) @ m
    if t <= FLY: return a
    k = ease((t - FLY) / (READ - FLY)); hand = Matrix.Translation((-8.6, 17.5, 11.5)) @ Matrix.Rotation(math.radians(158), 4, "Y") @ Matrix.Rotation(math.radians(-20), 4, "X") @ Matrix.Scale(s * 1.12, 4)
    la, qa, sa = a.decompose(); lb, qb, sb = hand.decompose(); l = la.lerp(lb, k) + V((-3.5, 3, 0)) * math.sin(math.pi * k); return Matrix.Translation(l) @ qa.slerp(qb, k).to_matrix().to_4x4() @ Matrix.Scale(sa.x + (sb.x - sa.x) * k, 4)


def film(dump, out, skin, size, samples, kind, name, ticks, views="near far"):
    import preview_clover as pc
    layers, glow = pc.load(os.path.join(dump, name + ".txt")); B = np.array(layers["BOOK"])[:, :3]; lo, hi = B.min(0), B.max(0); s = SCALE.get(kind, .60); c = (lo + hi) / 2; h = Rig(sum(map(ord, kind))); dim = (hi - lo) * s
    m, way = HOLDERS[kind](h, tuple(dim)); h.m = Matrix.Identity(4); base = m @ Matrix.Translation((0, 0, LAY + dim[2] / 2)) @ Matrix.Scale(s, 4); n = (m.to_3x3() if way != Y or kind != "satchel" else m.to_3x3()) @ V(way)
    if way == Y and kind in ("satchel", "thigh"): n = V((0, 1, 0))                                                        # the book is turned in there: up is up
    slide = 7.5 if way == Y else 3.5; print(kind, name, len(h.q), "quads", len(h.parts), "hinges, atlas rows", h.y + h.h, "book", [round(x, 2) for x in dim], flush=True)
    for view, (yaw, pitch, wide, cy) in zip(("near", "far"), VIEW[kind]):
        if view not in views: continue
        bpy.ops.wm.read_factory_settings(use_empty=True); sc = bpy.context.scene; sc.render.engine = "CYCLES"; sc.cycles.samples, sc.cycles.use_denoising, sc.cycles.max_bounces, sc.cycles.transparent_max_bounces = samples, False, 0, 24; sc.render.use_persistent_data = True
        sc.render.threads_mode, sc.render.threads = "FIXED", int(os.environ.get("THREADS", "4")); sc.render.resolution_x = sc.render.resolution_y = size; sc.view_settings.view_transform = "Standard"; sc.world = bpy.data.worlds.new("w"); sc.world.use_nodes = True; sc.world.node_tree.nodes["Background"].inputs[0].default_value = (.17, .30, .48, 1)
        im = bpy.data.images.new("atlas", g.AT, g.AT, alpha=True); im.pixels.foreach_set((h.px[::-1].astype("f4") / 255).ravel()); im.pack(); sk = bpy.data.images.load(os.path.abspath(skin)); tex = bpy.data.images.load(os.path.join(dump, name + ".png"))
        rot = Matrix.Rotation(math.radians(pitch), 4, "X") @ Matrix.Rotation(math.radians(yaw), 4, "Y"); I = Matrix.Identity(3); W = rot @ Matrix.Translation((0, -cy, 0))
        mats = {k: pc.material(k, i, "BOOK", glow) for k, i in (("pl", sk), ("ho", im), ("bk", tex))}; pc.obj("player", g.player(sk), mats["pl"], I, True).matrix_world = W
        cam = bpy.data.objects.new("cam", bpy.data.cameras.new("cam")); sc.collection.objects.link(cam); sc.camera = cam; cam.location, cam.data.type, cam.data.ortho_scale, cam.data.clip_end = (0, 0, 80), "ORTHO", wide, 200
        for t in ticks:
            for o in [o for o in bpy.data.objects if o.name.startswith(("holder", "book"))]: bpy.data.objects.remove(o)
            f = os.path.join(dump, name + "_film", "%s_%03d.txt" % (name, 40 + round((t - READ) * 1.0))) if t > READ else None; rows, cc = (pc.load(f)[0]["BOOK"], V((8, 8, 8))) if f and os.path.exists(f) else (layers["BOOK"], V(c))
            M = book_at(base, (n, slide), s, t); mr = M.to_3x3().normalized(); pc.obj("holder", h.rows(t), mats["ho"], I, True).matrix_world = W
            pc.obj("book", [[*(M @ (V(r[:3]) - cc)), *r[3:6], *(mr @ V(r[6:9]))] for r in rows], mats["bk"], I, True).matrix_world = W
            sc.render.filepath = os.path.join(out, "%s_%s_%03d.png" % (kind, view, round(t * 2))); bpy.ops.render.render(write_still=True)


if __name__ == "__main__":
    dump, out, skin, size, samples = sys.argv[1:6]; os.makedirs(out, exist_ok=True)
    for a in sys.argv[6:]: k, b, t, *v = a.split(":"); film(dump, out, skin, int(size), int(samples), k, b, [float(x) for x in t.split(",")], *v)
