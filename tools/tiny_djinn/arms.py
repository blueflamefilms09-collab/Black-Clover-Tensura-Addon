"""arms: the weapons the tiny Djinn hold (third look). Each is the Djinn's own full-size weapon in small: the same shape as tools/weaponkit/djinn_all.py, nothing round on top, the edge to the outside (-x).

Drawn round the grip: x across the blade, y up the weapon, -z the front. mini.py calls WEAPON[id](Arm(ctx, grip)).
"""
import math

SIDES = (1, -1)


class Arm:
    def __init__(self, c, grip, bone="weapon"):
        self.c, self.g, self.bone = c, grip, bone

    def box(self, x, y, w, h, sw, d=1.0, z=0.0, rot=0.0):
        """A block w wide with its foot at y, turned by rot degrees round its own middle."""
        gx, gy, gz = self.g
        p = (gx + x, gy + y + h / 2, gz + z)
        self.c.cube(self.bone, (p[0] - w / 2, p[1] - h / 2, p[2] - d / 2), (w, h, d), sw, rot=(0, 0, rot) if rot else None, pivot=p if rot else None)

    def gem(self, x, y, r, sw="gem", d=1.6, z=0.0):
        """A block standing on its corner, its middle at y."""
        self.box(x, y - r / 2, r, r, sw, d, z, 45)

    def bar(self, a, b, w, sw, d=None):
        gx, gy, gz = self.g
        self.c.seg(self.bone, (gx + a[0], gy + a[1], gz + (a[2] if len(a) > 2 else 0)), (gx + b[0], gy + b[1], gz + (b[2] if len(b) > 2 else 0)), w, sw, wz=d or w)

    def path(self, pts, w0, w1, sw, d=None):
        n = len(pts) - 1
        for k in range(n):
            self.bar(pts[k], pts[k + 1], w0 + (w1 - w0) * k / max(1, n - 1), sw, d)

    def haft(self, top, sw="wood", band="gold", low=-5.0, w=1.3):
        """The pole: bands, a wrapped grip, a pommel."""
        self.box(0, low, w, top - low, sw, w)
        self.box(0, low - 1.0, w + 0.9, 1.4, band, w + 0.9)
        self.box(0, top * 0.55, w + 0.6, 0.8, band, w + 0.6)
        self.box(0, top - 1.0, w + 1.1, 1.4, band, w + 1.1)

    def hilt(self, guard, sw="gold", grip="wood", gem="gem", h=1.4):
        self.box(0, -3.4, 1.4, 3.8, grip, 1.4)
        self.gem(0, -4.0, 1.6, sw, 1.8)
        self.box(0, 0.2, guard, h, sw, 1.8)
        self.gem(0, 0.2 + h / 2, 1.5, gem, 2.4)

    def blade(self, steps, core, edge, y=1.4, d=1.2, tip=True):
        """steps: (height, middle, width) from the foot up. The edge looks out on both sides of the core."""
        for k, (h, x, w) in enumerate(steps):
            self.box(x, y, w, h + 0.05, edge, d * 0.45)
            if w > 1.3:
                self.box(x, y - 0.02, w - 1.1, h + 0.05, core, d)
            y += h
        if tip:
            h, x, w = steps[-1]
            self.gem(x, y, w * 0.72, edge, d * 0.45)
        return y

    def crescent(self, x, y, r, a0, a1, w, sw, edge, n=6, d=0.9):
        """A bow of steel round (x, y) from a0 to a1 degrees (0 = +x, 90 = up): broad in the middle, a lit edge outside."""
        for k in range(n):
            u = (k + 0.5) / n
            wide = w * (0.35 + 0.75 * math.sin(math.pi * u))
            p, q = (math.radians(a0 + (a1 - a0) * (k + e) / n) for e in (0, 1))
            for rr, ww, s, dd in ((r, wide, sw, d), (r + wide / 2, 0.7, edge, d * 0.6)):
                self.bar((x + math.cos(p) * rr, y + math.sin(p) * rr), (x + math.cos(q) * rr, y + math.sin(q) * rr), ww, s, dd)


# ================================================================ the ones Magi shows
def firesword(a):                                                               # Amon: a black sword in a coat of fire
    a.hilt(7.4)
    for s in SIDES:
        a.bar((s * 3.4, 0.9), (s * 4.7, 3.2), 1.3, "gold")
    a.blade([(5, 0, 3.4), (5, 0, 3.8), (4.4, 0, 3.0)], "iron", "gold", 1.6, 1.3)
    a.box(0, 2.4, 0.8, 11.6, "gem", 1.6)
    for x, y, h, r in ((2.4, 3.2, 4.2, -16), (-2.5, 5.6, 4.8, 16), (2.6, 8.8, 4.8, -14), (-2.0, 12.0, 4.6, 14), (1.2, 14.4, 4.6, -10), (-0.4, 15.8, 4.6, 6)):
        a.box(x, y, 1.6, h, "fire", 0.9, 0, r)


def glaive(a):                                                                  # Focalor: a broad curved blade, feathers under it
    a.haft(15, "cloth")
    a.blade([(2.2, 0.3, 2.8), (2.6, 0.9, 3.6), (2.4, 0.9, 3.4), (2.2, 0.4, 2.7), (1.8, -0.4, 1.8)], "silver", "glow", 15.4)
    a.bar((-1.0, 16.4), (-3.4, 19.0), 1.4, "gold", 0.8)
    for k, (x, y, r) in enumerate(((1.6, 10.2, -152), (2.0, 11.6, -132), (-1.5, 10.4, 154), (-2.0, 11.8, 134))):
        a.box(x, y - 1.6, 1.4, 4.2, "white" if k % 2 else "cloth", 0.5, 0, r)


def bloom_staff(a):                                                             # Zagan: a living branch, an open flower on it
    a.haft(15, "wood", "leaf")
    a.path([(1.0, -2, -0.5), (-1.0, 2, -0.7), (1.0, 6, -0.7), (-1.0, 10, -0.7), (0.6, 14, -0.6)], 0.8, 0.7, "vine")
    for s, y in ((1, 7), (-1, 10.6), (1, 13)):
        a.bar((s * 0.6, y), (s * 3.0, y + 1.8), 1.8, "leaf", 0.5)
    for k in range(6):
        t = math.radians(30 + 60 * k)
        a.bar((math.cos(t) * 0.8, 18.8 + math.sin(t) * 0.8), (math.cos(t) * 3.9, 18.8 + math.sin(t) * 3.9), 2.5, "petal", 0.8)
        t += math.radians(30)
        a.bar((math.cos(t) * 0.8, 18.8 + math.sin(t) * 0.8, -0.7), (math.cos(t) * 2.5, 18.8 + math.sin(t) * 2.5, -0.9), 1.5, "white", 0.5)
    a.gem(0, 18.8, 2.0, "gold", 2.6)


def bow(a, wood, tips, antler=False):
    for s in SIDES:
        a.path([(0, 0.6 + s * 1.4), (-2.4, 0.6 + s * 4.4), (-2.6, 0.6 + s * 7.6), (-0.2, 0.6 + s * 10.6), (0.6, 0.6 + s * 12.0)], 1.9, 0.9, wood, 1.4)
        a.path([(-1.6, 0.6 + s * 3.0), (-3.5, 0.6 + s * 6.0), (-2.2, 0.6 + s * 9.4)], 0.8, 0.7, tips, 0.8)
        a.bar((0.6, 0.6 + s * 12.0), (3.0, 0.6), 0.35, "glow")
        if antler:
            a.bar((-3.0, 0.6 + s * 6.6), (-5.6, 0.6 + s * 8.6), 1.0, "bone")
            a.bar((-1.8, 0.6 + s * 9.0), (-3.6, 0.6 + s * 11.8), 0.9, "bone")
            a.bar((-2.6, 0.6 + s * 4.8), (-4.4, 0.6 + s * 3.6), 1.6, "leaf", 0.5)
    a.box(0, -1.6, 2.2, 4.4, "gold", 2.0)
    a.gem(0, 0.6, 1.6, "gem", 2.6)
    a.bar((3.0, 0.6, -0.2), (-6.4, 0.6, -0.2), 0.6, "wood")
    a.gem(-6.8, 0.6, 1.9, "glow", 0.6)


def tome_staff(a):                                                              # Dantalion: an open book on a pole, pages lit
    a.haft(14, "wood")
    for s in SIDES:
        a.box(s * 2.2, 14.6, 4.2, 6.6, "cloth", 0.9, 0.3, s * -8)
        a.box(s * 2.1, 15.1, 3.6, 5.6, "bone", 1.0, -0.3, s * -8)
        for k in range(3):
            a.box(s * 2.1, 16.0 + 1.5 * k, 2.4, 0.6, "glow", 0.4, -0.9, s * -8)
        a.box(s * 4.2, 20.4, 1.4, 1.4, "gold", 1.6, 0, s * -8)
        a.box(s * 3.8, 14.0, 1.4, 1.4, "gold", 1.6, 0, s * -8)
    a.box(0, 14.2, 1.2, 7.4, "gold", 1.8)


def lion_sword(a):                                                              # Alloces: a lion's head holds the blade in its jaws
    a.box(0, -3.4, 1.4, 3.8, "crimson", 1.4)
    a.gem(0, -4.0, 1.9, "gold", 1.8)
    for k in range(7):
        t = math.radians(-20 + 220 * k / 6)
        a.bar((math.cos(t) * 1.8, 2.2 + math.sin(t) * 1.4), (math.cos(t) * 4.2, 2.2 + math.sin(t) * 3.4), 1.7, "fire" if k % 2 else "gold", 1.4)
    a.box(0, 0.4, 3.8, 3.6, "gold", 2.4, -0.2)
    a.box(0, 0.2, 2.2, 1.6, "bone", 0.8, -1.6)
    for s in SIDES:
        a.box(s * 1.0, 2.4, 0.8, 0.7, "eye", 0.5, -1.5)
    a.blade([(4.6, 0, 3.4), (4.8, 0, 3.8), (3.6, 0, 2.8)], "gold", "white", 4.6, 1.3)
    a.box(0, 5.4, 0.8, 9.4, "gem", 1.6)


def hollow_sword(a):                                                            # Belial: a black frame, nothing but light inside
    a.hilt(8.0, "gold", "crimson")
    for s in SIDES:
        a.bar((s * 3.6, 0.8), (s * 4.8, -1.6), 1.4, "black")
        a.box(s * 1.9, 1.6, 1.1, 13.4, "black", 1.4)
        a.bar((s * 1.9, 14.6), (0, 19.0), 1.2, "black", 1.4)
        a.bar((s * 2.2, 6.0), (s * 3.8, 8.4), 0.9, "crimson", 0.9)
    a.box(0, 1.8, 2.8, 13.4, "gem", 0.7)
    a.gem(0, 15.4, 2.4, "gem", 0.7)
    for y in (4.6, 9.2):
        a.box(0, y, 3.0, 0.7, "gold", 1.5, 0, 14)


# ================================================================ the mod's own
def halberd(a):                                                                 # Furcas: an old knight's halberd, its edge grown with ice
    a.haft(19, "wood", "silver")
    a.box(-2.0, 13.6, 2.6, 3.4, "iron", 1.3)
    a.box(-3.8, 12.4, 1.8, 6.0, "iron", 1.1)
    for y, h, x in ((11.4, 2.0, -4.4), (13.0, 5.0, -5.1), (17.6, 2.0, -4.4)):
        a.box(x, y, 1.3, h, "ice", 0.8)
    a.path([(0.6, 15.4), (3.0, 16.0), (4.8, 14.4)], 1.8, 1.0, "silver", 1.0)
    a.blade([(2.2, 0, 2.2), (2.2, 0, 1.6)], "silver", "ice", 19.2)
    for x, r in ((-4.4, 24), (-3.4, 10)):
        a.box(x, 9.4, 0.9, 2.4, "ice", 0.8, 0, r)


def lance(a):                                                                   # Baal: a bolt in three strokes out of a dragon's jaws
    a.haft(15.6, "cloth")
    for (x0, y0), (x1, y1) in (((1.5, 16.4), (-1.7, 20.2)), ((1.6, 18.8), (-1.1, 23.0)), ((1.4, 21.8), (0.0, 26.0))):
        a.bar((x0, y0), (x1, y1), 1.9, "iron", 0.9)
        a.bar((x0 - 0.7, y0 - 0.2), (x1 - 0.7, y1 - 0.2), 0.8, "bolt", 1.1)
    for s in SIDES:
        a.path([(s * 1.0, 14.8), (s * 3.0, 16.0), (s * 3.2, 18.4), (s * 2.2, 20.0)], 1.7, 0.9, "scale", 1.4)
        a.path([(s * 1.4, 14.6), (s * 3.8, 14.0), (s * 5.0, 15.4)], 1.1, 0.7, "gold", 1.0)


def trident(a):                                                                 # Vinea: three waves, the tallest breaks forward
    a.haft(14.6, "cloth")
    a.path([(0, 14.8), (0.7, 18.0), (0.2, 21.0), (-1.5, 24.4)], 2.6, 1.2, "silver", 1.0)
    a.path([(-0.9, 15.4), (-0.3, 18.2), (-0.9, 21.0), (-2.2, 24.0)], 0.8, 0.7, "water", 1.1)
    a.path([(-0.6, 15.0), (-3.4, 15.8), (-4.0, 18.6), (-3.2, 20.6), (-4.6, 22.6)], 1.8, 0.9, "water", 0.9)
    a.path([(0.6, 15.0), (3.0, 15.6), (3.6, 17.6), (2.6, 19.2), (3.5, 20.8)], 1.5, 0.8, "water", 0.9)
    for s in SIDES:
        for k in range(3):
            a.bar((s * 0.8, 14.0 - 1.8 * k), (s * (4.0 - 0.6 * k), 12.0 - 2.2 * k), 1.6, "water" if k % 2 else "cloth", 0.5)


def axe(a):                                                                     # Zepar: one huge crescent in a ribbed block, two horns behind
    a.haft(18, "cloth")
    a.box(0, 12.6, 2.9, 6.0, "iron", 2.5)
    for y in (13.2, 15.2, 17.2):
        a.box(0, y, 3.2, 0.8, "gold", 2.8)
    for (y0, y1) in ((14.6, 13.0), (15.6, 15.6), (16.6, 18.2)):
        a.bar((-1.2, y0), (-5.0, y1), 2.6, "crimson", 1.0)
    a.path([(-3.2, 9.4), (-5.4, 11.4), (-6.5, 14.0), (-6.5, 17.2), (-5.4, 19.8), (-3.2, 21.8)], 1.7, 1.6, "silver", 0.9)
    for d in SIDES:
        a.path([(1.4, 15.6 + d * 1.2), (4.0, 15.6 + d * 1.6), (5.6, 15.6 + d * 3.8)], 1.5, 0.8, "bone")
    a.path([(0, 18.6), (0, 22.4)], 1.5, 1.0, "bone")


def moon_glaive(a):                                                             # Paimon: a waning moon as one long edge, a small one on the butt
    a.haft(14.6, "white")
    pts = [(0.8, 14.8), (-2.2, 16.2), (-3.9, 19.0), (-3.6, 22.2), (-1.4, 25.0)]
    a.path(pts, 2.4, 1.1, "silver", 0.9)
    a.path([(x - 1.1, y + 0.1) for x, y in pts[1:]], 0.8, 0.7, "glow", 0.6)
    a.path([(0.6, 15.0), (2.0, 17.4), (1.4, 19.8)], 1.1, 0.7, "gold", 0.8)
    a.path([(0.4, -5.2), (2.4, -6.4), (2.6, -8.6), (1.2, -10.4)], 1.5, 0.8, "silver", 0.8)
    for k, (x, y) in enumerate(((3.0, 9.8), (4.0, 11.4), (2.0, 8.0))):
        a.path([(0.8, 14.4), (x, 12.8), (x - 0.4, y)], 1.4, 1.0, "white" if k % 2 else "wind", 0.4)


def daggers(a):                                                                 # Valefor: one long fang forward, one in reverse, on one grip
    a.box(0, -3.0, 1.4, 5.6, "cloth", 1.4)
    for y, d in ((2.6, 1), (-3.4, -1)):
        a.box(0, y, 3.0, 1.1, "silver", 1.8)
        for s in SIDES:
            a.path([(s * 1.4, y + 0.5), (s * 3.0, y + 0.7), (s * 3.6, y + 0.6 + d * 2.0)], 0.9, 0.7, "silver")
    up, low = [(0, 3.4), (-1.6, 6.4), (-2.0, 9.8), (-0.9, 13.0), (1.2, 15.8)], [(0, -3.6), (1.2, -6.4), (0.9, -9.2), (-1.0, -11.6)]
    for pts, w in ((up, 2.6), (low, 2.0)):
        a.path(pts, w, 1.0, "accent", 0.9)
        d = -0.9 if pts is up else 0.8
        a.path([(x + d * (1.1 if k else 0.6), y) for k, (x, y) in enumerate(pts)], 0.8, 0.6, "glow", 0.6)


def anchor(a):                                                                  # Vepar: a ship's anchor, its front fluke ground sharp
    a.haft(15.4, "cloth")
    a.box(0, 6.6, 6.8, 1.4, "gold", 1.5)
    a.box(0, 14.6, 2.3, 5.4, "iron", 2.0)
    for s in SIDES:
        a.path([(0, 19.4), (s * 2.8, 18.8), (s * 5.0, 16.6), (s * 6.0, 13.6)], 2.1, 1.5, "iron", 1.5)
        a.bar((s * 6.1, 14.6), (s * 7.6, 15.8), 1.5, "iron", 1.4)
        a.bar((s * 6.0, 14.0), (s * 4.0, 13.6), 1.4, "iron", 1.4)
    a.path([(-2.8, 20.0), (-5.8, 17.6), (-7.0, 13.8)], 0.8, 0.8, "glow", 0.7)
    a.box(0, 20.0, 1.3, 1.8, "iron", 1.2)
    a.bar((3.0, 17.2), (2.6, 14.8), 0.9, "coral", 0.8)
    for k in range(6):
        a.box(1.7 + (k % 2) * 0.9, 12.6 - 1.8 * k, 1.2, 1.6, "silver", 0.7, -0.6, 20 if k % 2 else -20)


def harpoon(a):                                                                 # Agares: one long iron, its barbs all on the front
    a.haft(14.4, "cloth")
    a.box(0, 14.6, 1.7, 9.4, "scale", 1.2)
    a.box(-0.7, 15.0, 0.7, 9.0, "silver", 0.8)
    a.path([(0, 23.4), (-0.3, 26.6)], 2.0, 1.0, "silver", 0.9)
    for y, x in ((22.6, -3.0), (20.2, -3.8), (17.8, -4.5)):
        a.path([(-0.6, y), (x * 0.8, y - 0.8), (x, y - 3.0)], 1.2, 0.7, "bone", 0.8)
    for s in SIDES:
        a.path([(s * 0.9, 12.8), (s * 2.4, 14.4), (s * 1.9, 17.4)], 1.9, 1.2, "scale", 1.8)
        a.box(s * 1.6, 15.2, 0.7, 1.4, "bone", 2.2)
    for k in range(4):
        a.bar((0.7, 11.6 - 2.4 * k), (2.2, 12.6 - 2.4 * k), 1.2, "scale", 0.7)


def crystal_staff(a):                                                           # Crocell: ice that split old wood, tallest at the front
    a.haft(13.4, "silver", "silver")
    for x, y, tx, ty, w, z in ((-0.4, 13.0, -1.6, 25.0, 2.2, 0), (0.6, 13.0, 2.0, 21.6, 1.8, 0.3), (-1.0, 13.0, -4.6, 19.4, 1.5, -0.3), (1.0, 12.8, 4.2, 17.4, 1.4, 0), (-0.8, 13.0, -2.8, 17.0, 1.2, -0.9)):
        mx, my = x + (tx - x) * 0.72, y + (ty - y) * 0.72
        a.bar((x, y, z), (mx, my, z), w, "ice")
        a.bar((mx, my, z), (tx, ty, z), w * 0.6, "white")
    for s in SIDES:
        a.path([(s * 0.6, 11.0), (s * 1.8, 12.4), (s * 3.0, 13.4)], 1.1, 0.9, "silver")
        a.box(s * 2.4, 10.0 - (s < 0), 0.8, 2.6 + (s < 0), "ice", 0.8)


def scythe(a):                                                                  # Vassago: the jaw of a deep-sea thing, its teeth inside, a lure behind
    a.haft(20, "bone", "silver")
    a.box(0.2, 19.2, 2.6, 2.6, "iron", 2.0)
    pts = [(0.8, 20.6), (-2.4, 21.8), (-5.6, 21.0), (-7.9, 18.6), (-9.0, 15.2)]
    a.path(pts, 2.6, 1.1, "black", 0.9)
    a.path([(x - 0.3, y + 1.2) for x, y in pts[1:]], 0.8, 0.7, "glow", 0.6)
    for x, y in ((-1.6, 19.6), (-3.4, 19.4), (-5.2, 18.4), (-6.6, 16.8)):
        a.bar((x, y + 0.4), (x + 0.7, y - 1.6), 0.8, "white", 0.7)
    a.path([(1.2, 20.8), (3.2, 21.8), (4.6, 20.6), (4.6, 18.6)], 0.8, 0.7, "black", 0.8)
    a.box(4.6, 17.0, 1.3, 1.5, "glow", 1.3)


def horn(a):                                                                    # Furfur: a great war horn in silver, a stag's antler on it
    a.path([(0.8, -4.0), (0.0, -0.6), (-0.2, 3.0), (0.6, 6.6), (2.4, 9.8), (4.8, 12.2)], 1.4, 3.8, "bone")
    a.box(1.0, -5.0, 1.6, 1.4, "silver", 1.6)
    a.box(1.6, 7.6, 4.0, 1.0, "silver", 4.0, 0, -28)
    a.box(5.6, 11.8, 5.8, 1.4, "silver", 5.4, 0, -48)
    a.box(6.4, 12.6, 4.2, 0.7, "glow", 4.0, 0, -48)
    a.path([(-0.4, 5.0), (-3.0, 6.6), (-3.8, 9.6), (-2.6, 12.6)], 1.1, 0.8, "wood")
    a.path([(-3.0, 6.8), (-5.4, 7.6), (-6.4, 9.6)], 0.9, 0.7, "wood")
    a.path([(-3.7, 9.4), (-5.2, 11.2), (-5.2, 13.2)], 0.9, 0.7, "wood")


def mirror_rapier(a):                                                           # Gusion: two needles, the second the first one's reflection, in a guard of water
    a.box(0, -3.4, 1.3, 4.0, "cloth", 1.3)
    a.bar((0, -3.6), (0, -5.6), 1.0, "silver")
    a.box(0, 0.4, 3.6, 1.1, "silver", 1.6)
    a.blade([(7.0, -0.7, 1.4), (7.0, -0.7, 1.2), (4.6, -0.7, 0.9)], "ice", "silver", 1.4, 1.1)
    a.blade([(6.0, 1.1, 0.9), (6.4, 1.1, 0.8)], "ice", "ice", 1.4, 0.7)
    for y in (3.6, 7.0):
        a.box(0.2, y, 2.8, 0.7, "silver", 1.0)
    a.path([(-0.6, 0.8), (-2.8, 0.4), (-3.4, -1.8), (-2.4, -4.0), (-0.4, -4.8)], 1.3, 0.8, "water", 1.8)
    a.path([(1.0, 0.8), (3.2, 1.4), (4.0, 3.2), (3.0, 4.6)], 1.3, 0.8, "water", 1.2)


def fangs(a):                                                                   # Glasya-Labolas: a hound's jaw on the fist, three saw-backed fangs
    a.box(0, -2.2, 4.8, 3.6, "crimson", 4.6)
    a.box(0, 1.0, 4.4, 1.3, "bone", 4.8)
    for x, h in ((-1.7, 8.4), (0.1, 9.6), (1.9, 7.0)):
        a.path([(x, 2.0, -1.6), (x + 0.4, 2.0 + h * 0.5, -2.0), (x - 0.6, 2.0 + h, -1.2)], 1.4, 0.9, "bone", 1.0)
        for k in range(2):
            a.box(x + 0.9, 3.6 + k * 2.4, 0.9, 0.8, "bone", 0.7, -1.8, 35)
    for s in SIDES:
        a.path([(s * 2.2, 0.6), (s * 3.8, 1.8), (s * 3.6, 4.2)], 1.2, 0.8, "bone")
        a.box(s * 1.2, -0.8, 0.9, 0.9, "eye", 0.6, -2.4)


def paw(a):                                                                     # Marchosias: a wolf's paw with five short hooked claws, still glowing
    a.box(0, -2.4, 5.0, 3.8, "cloth", 4.8)
    for k in range(5):
        x = -2.4 + 1.2 * k
        a.bar((x, -2.0), (x * 1.3, -4.4 - (k % 2) * 0.8), 1.5, "white" if k % 2 else "hair", 4.0)
    for k in range(4):
        x, h = -2.1 + 1.4 * k, 5.4 if k in (1, 2) else 4.4
        a.box(x, 1.0, 1.7, 1.6, "cloth", 2.0, -1.4)
        a.path([(x, 2.2, -1.8), (x + 0.2, 2.2 + h * 0.5, -2.6), (x - 0.8, 2.2 + h, -1.8)], 1.3, 0.9, "iron", 1.1)
        a.bar((x - 0.4, 2.2 + h * 0.6, -2.4), (x - 1.0, 2.6 + h, -1.7), 0.9, "glow", 0.9)


def storm_glaive(a):                                                            # Bifron: each blade there twice, at both ends
    a.haft(13.6, "wood", "silver", -4.0)
    for f, y in ((1, 14.0), (-1, -4.6)):
        q = 1.0 if f > 0 else 0.72
        pts = [(0, 0), (-1.2, 3.4), (0.5, 6.2), (-1.0, 10.4)]
        a.path([(f * x, y + f * h * q) for x, h in pts], 2.6, 1.1, "iron", 1.0)
        a.path([(f * (x - 1.0), y + f * h * q) for x, h in pts], 0.8, 0.7, "bolt", 0.7)
        a.path([(f * (x + 2.3), y + f * (h * 0.86 - 0.4) * q, 0.6) for x, h in pts], 1.6, 0.8, "glow", 0.4)
        a.path([(0, y), (-2.6, y - f * 0.6), (-3.4, y - f * 2.6)], 1.0, 0.7, "silver")


def claymore(a):                                                                # Bael: a king's slab of stone, broken; its weight holds the pieces up
    a.box(0, -3.4, 1.5, 3.8, "wood", 1.5)
    a.bar((0, -3.6), (0, -5.4), 1.3, "gold")
    a.box(0, 0.2, 8.6, 1.3, "gold", 2.2)
    for k in range(5):
        a.box(-3.8 + 1.9 * k, 1.4, 1.0, 2.4 + (k % 2 == 0) * 0.8, "gold", 2.4)
    for x, y, w, h, r in ((0, 1.8, 4.4, 6.0, 0), (0.3, 8.7, 4.2, 3.6, -4), (-0.4, 13.2, 3.8, 3.0, 5), (0.1, 17.1, 2.9, 2.4, -3)):
        a.box(x, y, w, h, "silver", 1.5, 0, r)
        a.box(x - w / 2, y + 0.2, 0.8, h - 0.4, "glow", 0.8, 0, r)
    a.box(0.1, 19.7, 1.5, 1.7, "silver", 1.1)
    for x, y in ((-3.4, 8.0), (3.2, 12.4), (-2.8, 16.6)):
        a.box(x, y, 0.9, 1.1, "silver", 0.9, 0, 30)


def fan(a):                                                                     # Shax: a fan thrown open to the front, a closed one behind it
    for k in range(8):
        t = math.radians(172 - 15 * k)
        r = 10.4 - abs(k - 3) * 0.3
        a.bar((math.cos(t) * 1.0, 0.8 + math.sin(t) * 1.0, -0.1 * k), (math.cos(t) * r * 0.55, 0.8 + math.sin(t) * r * 0.55, -0.1 * k), 1.3, "silver", 0.5)
        a.bar((math.cos(t) * r * 0.5, 0.8 + math.sin(t) * r * 0.5, -0.1 * k), (math.cos(t) * r, 0.8 + math.sin(t) * r, -0.1 * k), 2.3, "white" if k % 2 else "cloth", 0.5)
    for k in range(2):
        a.path([(0.6, 0.6, 0.9 + 0.5 * k), (4.0, 2.4 + 0.6 * k, 0.9 + 0.5 * k), (8.4, 4.0 + 1.4 * k, 0.9 + 0.5 * k)], 1.3, 0.9, "white" if k else "silver", 0.5)
    a.box(0, -3.4, 1.4, 4.2, "silver", 1.6)
    a.path([(0, -3.4), (1.0, -5.2), (0.6, -7.4)], 1.0, 0.8, "white", 0.4)


def wheel_staff(a):                                                             # Buer: a fern still rolled up, its leaves are the spokes
    a.haft(10.6, "wood", "leaf")
    pts = [(0, 10.4), (1.2, 13.4), (1.6, 16.0)] + [(-1.8 + math.cos(t) * r, 17.6 + math.sin(t) * r) for t, r in ((0.35 + 0.72 * k, 3.7 - 0.33 * k) for k in range(10))]
    a.path(pts, 1.5, 0.8, "vine", 1.4)
    for k in range(6):
        t = 0.1 + 0.62 * k
        p = (-1.8 + math.cos(t) * 3.9, 17.6 + math.sin(t) * 3.9)
        a.bar(p, (p[0] + math.cos(t + 0.25) * 2.4, p[1] + math.sin(t + 0.25) * 2.4), 1.7, "leaf", 0.5)
    for s, y in ((1, 3.4), (-1, 6.6), (1, 9.2)):
        a.bar((s * 0.6, y), (s * 3.0, y + 1.8), 1.7, "leaf", 0.5)


def star_lance(a):                                                              # Andrealphus: a cone of night sky, a peacock's tail streaming back
    a.haft(9.0, "cloth")
    for k, w in enumerate((3.2, 2.6, 2.0, 1.4, 0.9)):
        a.box(0, 9.6 + 3.4 * k, w, 3.5, "cloth2" if k % 2 else "cloth", w, 0)
        a.box(-w / 2, 9.8 + 3.4 * k, 0.6, 3.2, "glow", 0.7)
    a.box(0, 8.6, 4.2, 1.4, "gold", 4.0)
    for s in SIDES:
        for k in range(3):
            t = math.radians(-70 + 42 * k)
            r = 7.6 - 1.1 * k
            a.bar((s * 1.4, 9.0), (s * math.cos(t) * r, 9.0 + math.sin(t) * r), 1.5, "feather", 0.5)
            a.box(s * math.cos(t) * r, 8.4 + math.sin(t) * r, 1.2, 1.2, "gold", 0.8)


def pennon_lance(a):                                                            # Kimaris: a black war lance over a horse's head, its mane is fire
    a.haft(8.4, "black", "silver")
    for k, (w, h) in enumerate(((3.2, 4.2), (2.6, 4.2), (1.9, 4.0), (1.1, 3.6))):
        a.box(0, 12.2 + 3.7 * k, w * 0.7, h, "iron", w * 0.7)
        a.box(0, 12.2 + 3.7 * k, w, 1.5, "accent", w)
    a.path([(0.6, 8.2), (0, 11.0), (-2.4, 12.6), (-5.0, 10.6)], 3.0, 1.9, "black", 2.2)
    a.box(-5.4, 9.2, 1.5, 1.9, "iron", 1.9, 0, -40)
    a.box(-2.2, 12.2, 0.8, 0.8, "eye", 2.6)
    for z in (0.7, -0.7):
        a.bar((-0.6, 12.8, z), (-0.8, 14.8, z), 0.8, "black")
    for k in range(4):
        a.path([(1.4, 12.2 - 1.3 * k), (3.4, 12.8 - 1.5 * k), (5.4 - 0.4 * k, 11.8 - 1.9 * k)], 1.3, 0.8, "glow" if k % 2 else "crimson", 0.7)


def horn_rapier(a):                                                             # Amdusias: a unicorn's horn through a small lyre
    a.box(0, -3.4, 1.4, 3.8, "cloth", 1.4)
    for s in SIDES:
        a.bar((0, -3.6), (s * 1.6, -5.4), 1.0, "gold")
        a.path([(s * 0.4, 0.8), (s * 2.8, 1.4), (s * 3.3, 3.8), (s * 2.3, 6.0), (s * 3.3, 8.0)], 1.2, 0.8, "gold", 1.2)
        for x in (1.3, 1.9):
            a.box(s * x, 1.4, 0.35, 4.6, "glow", 0.35)
    a.box(0, 5.6, 4.8, 0.7, "gold", 0.8)
    a.box(0, 0.0, 2.2, 1.2, "gold", 2.0)
    for k in range(6):
        w = 2.1 - 0.29 * k
        a.box(0, 1.2 + 2.9 * k, w, 2.6, "white", w, 0, 4)
        a.box(0, 3.5 + 2.9 * k, w + 0.4, 0.6, "accent", w + 0.3, 0, 22)
    a.box(0, 18.4, 0.6, 1.4, "glow", 0.6)


def pincers(a):                                                                 # Decarabia: a crab's claw, the great finger in front
    a.haft(6.0, "cloth")
    a.box(0, 5.8, 4.6, 2.8, "gold", 3.0)
    a.path([(-1.2, 8.0), (-4.2, 10.6), (-5.0, 14.2), (-3.6, 17.8), (-0.6, 21.4)], 3.7, 1.4, "gold", 2.2)
    a.path([(1.2, 8.0), (3.6, 10.0), (4.2, 13.0), (2.2, 16.6)], 2.4, 1.2, "gold", 1.8)
    for x, y, d in ((-2.8, 11.6, 1), (-3.2, 14.0, 1), (-2.2, 16.6, 1), (2.6, 12.0, -1)):
        a.box(x + d * 0.4, y, 1.5, 1.0, "bone", 1.2, 0, d * 20)
    for x, y, tx, ty in ((-6.4, 12.6, -8.2, 13.6), (-6.2, 15.6, -7.8, 17.2), (5.2, 12.0, 6.8, 12.8)):
        a.bar((x, y), (tx, ty), 1.3, "ice")


def sabre(a):                                                                   # Seere: a sabre and two places where it was a moment ago
    a.box(0, -3.4, 1.3, 3.8, "cloth", 1.3)
    a.path([(0, 0.8), (-2.2, 0.8), (-2.9, -1.2), (-2.0, -3.4), (0, -4.2)], 1.0, 0.8, "gold", 1.4)
    a.bar((0, 0.8), (2.6, 1.4), 1.0, "gold", 1.4)
    for k, (dx, z, w, sw) in enumerate(((0, 0, 2.2, "silver"), (2.0, 0.6, 1.3, "white"), (3.8, 1.1, 0.8, "glow"))):
        q = 1 - 0.13 * k
        pts = [(dx * 0.3, 1.2, z), (dx * 0.6 - 1.0, 1.2 + 6.0 * q, z), (dx * 0.9 - 0.7, 1.2 + 11.4 * q, z), (dx + 1.4, 1.2 + 16.6 * q, z)]
        a.path(pts, w, w * 0.5, sw, 0.9 - 0.25 * k)
        if k == 0:
            a.path([(x - 1.0, y, z) for x, y, z in pts], 0.7, 0.6, "white", 0.5)
    for k in range(3):
        a.bar((0.8, 0.6), (4.2 - 0.4 * k, 0.2 - 1.6 * k), 1.2, "white", 0.5)


def spear_eye(a):                                                               # Andromalius: a pair of scales under the point, a snake holds them level
    a.haft(17, "iron")
    a.path([(1.0, 1, -0.6), (-1.1, 4.4, -0.8), (1.1, 7.8, -0.8), (-1.1, 11.2, -0.8), (1.2, 14.4, -0.8), (1.8, 17.2, -0.8)], 1.1, 1.3, "accent")
    a.blade([(2.0, 0, 2.4), (2.6, 0, 3.4), (2.6, 0, 2.2)], "black", "silver", 17.6)
    a.path([(-5.8, 14.2), (-2.6, 15.8), (0, 15.2), (2.8, 16.2), (5.2, 15.4)], 0.9, 0.9, "gold", 1.2)
    for x, y, ln, sw in ((-5.6, 14.2, 3.8, "white"), (5.0, 15.2, 2.2, "black")):
        for s in SIDES:
            a.bar((x, y), (x + s * 1.6, y - ln), 0.35, "gold")
        a.box(x, y - ln - 0.8, 4.0, 0.9, "gold", 2.4)
        a.box(x, y - ln, 2.2, 0.9, sw, 1.4)


def cleaver(a):                                                                 # Haagenti: a slab as broad as a door, a bull's horns at its back
    a.haft(18, "wood", "gold", -5.0, 1.5)
    a.box(-3.0, 6.2, 5.0, 11.6, "iron", 1.4)
    a.box(-5.7, 5.8, 1.0, 12.4, "gold", 0.8)
    a.box(-3.0, 17.4, 4.4, 1.0, "iron", 1.4)
    a.box(-3.2, 7.4, 1.2, 1.2, "black", 1.6, 0, 45)
    for y in (6.8, 11.4, 16.0):
        a.box(0, y, 2.6, 1.2, "gold", 2.4)
    for y, d in ((16.0, 1), (8.0, -1)):
        a.path([(0.8, y), (3.4, y + d * 0.2), (4.8, y + d * 1.6), (5.0, y + d * 4.0)], 1.7, 0.8, "bone")
    a.path([(0, -5.6), (1.0, -7.4), (0.4, -9.4)], 0.8, 0.8, "wood", 0.8)


def flame_trident(a):                                                           # Balam: three candles of fate, one low, one burning, one tall; one red thread
    a.haft(13.4, "wood")
    for x, y, h in ((-3.4, 15.0, 3.2), (0, 15.4, 5.4), (3.4, 15.8, 7.8)):
        if x:
            a.path([(0, 13.4), (x * 0.8, 13.8), (x, y)], 1.2, 1.1, "gold")
        a.box(x, y - 0.4, 2.0, 1.1, "gold", 2.0)
        a.path([(x, y + 0.6), (x + 0.6, y + 0.6 + h * 0.5), (x - 0.3, y + 0.6 + h)], 1.8, 1.1, "fire", 1.3)
    a.path([(-5.0, 16.8, -1.0), (-1.6, 18.0, -1.0), (1.2, 17.0, -1.0), (4.8, 19.4, -1.0)], 0.5, 0.5, "crimson")
    a.path([(1.0, -1, -0.5), (-1.0, 2.4, -0.7), (1.0, 5.8, -0.7), (-1.0, 9.2, -0.7), (0.8, 12.6, -0.6)], 0.5, 0.5, "crimson")


def quill_staff(a):                                                             # Camio: a pen's nib as long as a sword, on a raven's feather
    a.haft(13.6, "black", "silver")
    a.blade([(2.2, 0, 2.2), (2.6, 0, 3.6), (2.4, 0, 2.4), (2.6, 0, 1.3)], "silver", "glow", 14.6)
    a.box(0, 17.4, 1.0, 1.0, "black", 1.6, 0, 45)
    a.box(0, 18.6, 0.4, 5.0, "black", 1.5)
    for k in range(6):
        for s in SIDES:
            ln = (2.2 + 0.7 * k if k < 4 else 6.2 - 0.8 * k) * (1.0 if s > 0 else 0.62)
            a.bar((s * 0.5, 4.4 + 1.5 * k), (s * ln, 6.6 + 1.5 * k), 1.5, "black" if k % 2 else "feather", 0.5)
    a.path([(0, -5.0), (-0.3, -8.4)], 0.9, 0.7, "white")


def drum_mace(a):                                                               # Murmur: a war drum laid across the haft
    a.haft(14.0, "wood")
    a.box(0, 13.8, 6.0, 5.6, "cloth", 5.0)
    for s in SIDES:
        a.box(s * 3.4, 13.0, 1.2, 7.2, "gold", 6.4)
        a.box(s * 4.2, 13.7, 0.6, 5.8, "bone", 5.2)
        for k in range(3):
            a.bar((s * 2.8, 14.2 + 2.2 * k, -2.7), (s * 0.2, 15.0 + 1.8 * k, -2.7), 0.5, "white")
        for y, d in ((20.2, 1), (13.0, -1)):
            a.path([(s * 3.4, y), (s * 4.0, y + d * 1.4), (s * 3.2, y + d * 2.8)], 1.1, 0.8, "bone")
    a.path([(0.6, 13.0), (2.2, 10.8), (1.8, 8.0)], 1.1, 0.8, "cloth2", 0.4)


WEAPON = {"baal": lance, "amon": firesword, "vinea": trident, "focalor": glaive, "zagan": bloom_staff, "zepar": axe, "paimon": moon_glaive, "valefor": daggers, "vepar": anchor,
          "agares": harpoon, "crocell": crystal_staff, "vassago": scythe, "furfur": horn, "barbatos": lambda a: bow(a, "wood", "leaf", True), "gusion": mirror_rapier,
          "dantalion": tome_staff, "alloces": lion_sword, "glasya_labolas": fangs, "belial": hollow_sword,
          "marchosias": paw, "sitri": lambda a: bow(a, "gold", "white"), "bifron": storm_glaive, "bael": claymore, "shax": fan,
          "buer": wheel_staff, "andrealphus": star_lance, "kimaris": pennon_lance, "amdusias": horn_rapier, "decarabia": pincers, "seere": sabre, "andromalius": spear_eye,
          "haagenti": cleaver, "furcas": halberd, "balam": flame_trident, "camio": quill_staff, "murmur": drum_mace}
BOTH = ("glasya_labolas", "marchosias")                                         # one on each fist
