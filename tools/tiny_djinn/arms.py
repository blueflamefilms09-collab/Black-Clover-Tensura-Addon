"""arms: the weapons the tiny Djinn hold (third look). Each is the Djinn's own full-size weapon in small: a thick haft with gold bands, a big head with a shape of its own, a lit edge.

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
def lance(a):                                                                   # Baal: a dark leaf blade with two jagged bolts beside it
    a.haft(17, "cloth")
    a.box(0, 17, 4.4, 1.2, "gold", 1.8)
    a.blade([(2.2, 0, 3.0), (3.4, 0, 3.8), (2.4, 0, 2.6)], "iron", "silver", 18)
    for s in SIDES:
        a.path([(s * 1.8, 17.8), (s * 3.6, 20.2), (s * 2.5, 21.4), (s * 4.0, 24.6)], 1.2, 0.7, "bolt", 0.8)
    a.gem(0, 17.6, 1.8)


def firesword(a):                                                               # Amon: a black sword in a coat of fire
    a.hilt(7.4)
    for s in SIDES:
        a.bar((s * 3.4, 0.9), (s * 4.7, 3.2), 1.3, "gold")
    a.blade([(5, 0, 3.4), (5, 0, 3.8), (4.4, 0, 3.0)], "iron", "gold", 1.6, 1.3)
    a.box(0, 2.4, 0.8, 11.6, "gem", 1.6)
    for x, y, h, r in ((2.4, 3.2, 4.2, -16), (-2.5, 5.6, 4.8, 16), (2.6, 8.8, 4.8, -14), (-2.0, 12.0, 4.6, 14), (1.2, 14.4, 4.6, -10), (-0.4, 15.8, 4.6, 6)):
        a.box(x, y, 1.6, h, "fire", 0.9, 0, r)


def trident(a):                                                                 # Vinea: three broad prongs, fins and a drop of water
    a.haft(15, "cloth")
    a.box(0, 15.4, 6.6, 1.4, "gold", 1.7)
    a.blade([(3.4, 0, 1.8), (3.0, 0, 2.6)], "silver", "water", 16.6)
    for s in SIDES:
        a.path([(s * 2.8, 16.2), (s * 3.9, 18.4), (s * 3.3, 22.0)], 1.5, 1.1, "silver", 1.0)
        a.gem(s * 3.3, 22.2, 1.3, "water", 0.7)
        a.bar((s * 1.2, 14.0), (s * 4.0, 11.6), 2.0, "water", 0.5)
        a.bar((s * 1.0, 11.8), (s * 3.0, 9.8), 1.5, "water", 0.5)
    a.gem(0, 16.1, 2.0)


def glaive(a):                                                                  # Focalor: a broad curved blade, feathers under it
    a.haft(15, "cloth")
    a.blade([(2.2, 0.3, 2.8), (2.6, 0.9, 3.6), (2.4, 0.9, 3.4), (2.2, 0.4, 2.7), (1.8, -0.4, 1.8)], "silver", "glow", 15.4)
    a.bar((-1.0, 16.4), (-3.4, 19.0), 1.4, "gold", 0.8)
    for k, (x, y, r) in enumerate(((1.6, 10.2, -152), (2.0, 11.6, -132), (-1.5, 10.4, 154), (-2.0, 11.8, 134))):
        a.box(x, y - 1.6, 1.4, 4.2, "white" if k % 2 else "cloth", 0.5, 0, r)
    a.gem(0, 15.2, 1.9)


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


def axe(a):                                                                     # Zepar: a double axe with two great crescents
    a.haft(18, "cloth")
    a.box(0, 13.2, 2.8, 4.8, "gold", 2.4)
    a.gem(0, 15.6, 2.0, "gem", 3.0)
    for s in SIDES:
        a.box(s * 2.4, 14.0, 2.4, 3.2, "crimson", 1.4)
        a.box(s * 4.0, 12.6, 1.8, 6.0, "crimson", 1.2)
        for y, w, h in ((11.2, 1.5, 1.8), (12.6, 1.8, 6.0), (18.2, 1.5, 1.8)):
            a.box(s * (5.4 if h > 3 else 4.9), y, w, h, "silver", 0.8)
    a.blade([(2.2, 0, 1.6)], "silver", "silver", 18.4)


def moon_glaive(a):                                                             # Paimon: a crescent moon that holds a pearl
    a.haft(15, "white")
    a.crescent(0, 19.8, 3.3, 128, 412, 2.0, "silver", "glow", 7)
    a.gem(0, 19.6, 2.0, "gem", 1.8)
    for s in SIDES:
        a.bar((s * 0.8, 14.6), (s * 3.2, 11.4), 1.5, "wind", 0.5)
        a.bar((s * 3.2, 11.4), (s * 2.6, 8.4), 1.1, "wind", 0.4)


def daggers(a):                                                                 # Valefor: two crossed fangs
    for s in SIDES:
        a.bar((s * 1.4, -3.6), (0, 0.6), 1.3, "cloth")
        a.bar((s * 0.2 - 1.6, 0.6 + s * 0.5), (s * 0.2 + 1.8, 0.6 - s * 0.5), 1.0, "gold", 1.6)
        a.path([(-s * 0.4, 1.2, s * 0.4), (-s * 2.2, 5.0, s * 0.4), (-s * 3.0, 8.6, s * 0.4), (-s * 2.8, 11.8, s * 0.4)], 2.3, 1.1, "silver", 0.8)
        a.path([(-s * 1.4, 1.6, s * 0.4), (-s * 3.2, 5.2, s * 0.4), (-s * 3.9, 8.6, s * 0.4)], 0.8, 0.7, "glow", 0.6)
    a.gem(0, 0.8, 1.8)


def anchor(a):                                                                  # Vepar: an anchor with coral on it and its chain
    a.haft(14.5, "cloth")
    a.box(0, 7.4, 6.6, 1.5, "gold", 1.6)
    a.box(0, 14.6, 1.8, 5.6, "iron", 1.5)
    for s in SIDES:
        a.path([(0, 15.2), (s * 3.0, 16.0), (s * 4.8, 18.4), (s * 5.0, 21.4)], 2.0, 1.4, "iron", 1.3)
        a.gem(s * 5.0, 21.4, 2.1, "gold", 1.2)
        a.bar((s * 2.6, 16.6), (s * 2.2, 19.6), 1.0, "coral", 0.8)
    a.gem(0, 20.6, 2.2, "gem", 1.8)
    for k in range(4):
        a.box(1.4 + (k % 2) * 0.9, 5.6 - 1.9 * k, 1.3, 1.6, "silver", 0.7, -0.9, 20 if k % 2 else -20)


def harpoon(a):                                                                 # Agares: a tooth of a spear with two hooks
    a.haft(16, "cloth")
    a.blade([(2.6, 0, 2.4), (2.6, 0, 3.0), (2.0, 0, 2.0)], "scale", "silver", 16.4)
    for s in SIDES:
        a.path([(s * 0.8, 17.0), (s * 3.4, 17.8), (s * 4.4, 15.4), (s * 3.6, 12.6)], 1.6, 0.9, "bone", 1.0)
    for k in range(4):
        a.box(0.9 if k % 2 else -0.9, 3.4 + 1.5 * k, 1.6, 1.1, "bone", 1.6, -0.2, 12)
    a.gem(0, 16.4, 1.7)


def crystal_staff(a):                                                           # Crocell: a crown of ice that holds a cold star
    a.haft(15, "silver", "silver")
    for x, h, r, w in ((-2.4, 5.0, 34, 1.7), (2.4, 5.0, -34, 1.7), (-1.5, 7.2, 14, 1.9), (1.5, 7.2, -14, 1.9)):
        a.box(x * 1.25, 14.8, w, h, "ice", 1.2, 0, r)
    a.blade([(4.4, 0, 2.0), (3.6, 0, 1.6)], "white", "ice", 15.0, 1.8)
    for s in SIDES:
        a.box(s * 1.3, 11.6, 0.9, 2.6, "ice", 0.9)
    a.gem(0, 16.2, 1.9, "gem", 2.6)


def scythe(a):                                                                  # Vassago: a moon of a blade, half black, half white
    a.haft(20, "bone", "silver")
    a.box(0.2, 19.2, 3.0, 2.4, "iron", 2.0)
    pts = [(0.8, 20.6), (-2.4, 21.6), (-5.4, 20.8), (-7.6, 18.4), (-8.6, 15.4)]
    a.path(pts, 2.9, 1.2, "black", 0.9)
    a.path([(x * 0.97 + 0.4, y - 1.5) for x, y in pts], 1.1, 0.8, "glow", 0.6)
    a.path([(1.4, 20.6), (3.4, 21.6), (4.4, 23.4)], 1.4, 0.8, "white", 0.8)
    a.gem(0.2, 20.4, 1.7, "gem", 2.6)


def horn(a):                                                                    # Furfur: a great war horn with bands and a wide mouth
    a.path([(1.0, -4.0), (0.0, -0.6), (-0.4, 3.0), (0.2, 6.6), (1.8, 9.8), (4.2, 12.2)], 1.4, 3.6, "bone")
    a.box(1.2, -5.0, 1.8, 1.4, "gold", 1.8)
    a.box(-0.3, 1.6, 2.8, 1.2, "gold", 2.8)
    a.box(1.2, 7.6, 4.0, 1.3, "gold", 4.0, 0, -28)
    a.box(5.0, 11.8, 6.0, 1.6, "gold", 5.4, 0, -48)
    a.box(5.9, 12.6, 4.4, 0.8, "glow", 4.0, 0, -48)
    a.path([(1.6, 7.4, -0.4), (4.4, 3.4, -0.4), (1.0, -3.0, -0.4)], 0.7, 0.7, "cloth2")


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


def mirror_rapier(a):                                                           # Gusion: a needle through a round mirror
    a.box(0, -3.4, 1.3, 3.8, "cloth", 1.3)
    a.gem(0, -4.0, 1.7, "silver", 1.6)
    a.box(0, 0.4, 1.6, 2.6, "silver", 1.4)
    for k in range(8):
        t = math.radians(45 * k + 22.5)
        a.box(math.cos(t) * 3.3, 6.2 + math.sin(t) * 3.3 - 1.4, 1.3, 2.8, "gold" if k % 2 else "silver", 1.5, -0.4, 45 * k + 22.5)
    for k in range(2):
        a.box(0, 4.0, 4.4, 4.4, "ice", 0.8, -0.4, 45 * k)
    a.bar((-1.2, 5.2, -1.0), (0.8, 7.6, -1.0), 0.8, "gem", 0.3)
    a.blade([(5.0, 0, 2.2), (4.6, 0, 1.9), (3.0, 0, 1.5)], "ice", "silver", 9.6, 1.0)
    for s in SIDES:
        a.path([(s * 2.6, 8.8), (s * 3.0, 11.0), (s * 1.0, 12.4)], 1.1, 0.8, "gold", 0.9)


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
    a.gem(0, 22.6, 1.8)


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


def claws(a, back, steel, tip):
    """A gauntlet with four long blades, on the fist."""
    a.box(0, -2.2, 4.8, 3.6, back, 4.6)
    a.box(0, 1.0, 5.2, 1.2, "gold", 5.0)
    a.box(0, -2.8, 5.2, 1.0, "gold", 5.0)
    a.gem(0, -0.4, 1.9, "gem", 5.4)
    for k in range(4):
        x, h = -2.1 + 1.4 * k, 6.6 if k in (1, 2) else 5.4
        a.path([(x, 1.8, -1.4), (x * 1.25, 1.8 + h * 0.55, -2.0), (x * 1.1, 1.8 + h, -0.8)], 1.3, 0.9, steel, 1.1)
        a.gem(x * 1.1, 1.8 + h, 0.9, tip, 0.7, -0.8)
    for s in SIDES:
        a.bar((s * 2.4, -0.8), (s * 4.2, 1.8), 1.1, steel)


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
def storm_glaive(a):                                                            # Bifron: a blade broken into a bolt
    a.haft(15, "wood", "silver")
    a.blade([(2.8, 0.5, 3.6), (2.6, -0.7, 3.8), (2.6, 0.7, 3.4), (2.4, -0.3, 2.4)], "iron", "silver", 15.4)
    a.path([(0.5, 15.6, -0.6), (0.9, 18.0, -0.6), (-0.8, 19.2, -0.6), (0.8, 21.8, -0.6), (-0.3, 24.6, -0.6)], 1.0, 0.7, "bolt", 0.5)
    a.gem(0, 15.2, 2.0, "bolt", 2.2)
    for s in SIDES:
        a.path([(s * 1.4, 14.6), (s * 3.6, 16.6), (s * 2.8, 17.8), (s * 4.4, 19.8)], 1.1, 0.7, "bolt", 0.7)


def claymore(a):                                                                # Bael: a king's sword, three spikes of a crown for a guard
    a.hilt(8.6, h=1.8)
    for x in (-3.6, 3.6):
        a.box(x, 1.8, 1.4, 2.6, "gold", 1.4)
        a.gem(x, 4.6, 1.3, "gem", 1.2)
    a.blade([(5.0, 0, 4.2), (5.0, 0, 4.0), (4.0, 0, 3.4), (2.0, 0, 2.4)], "silver", "white", 2.0, 1.4)
    a.box(0, 3.0, 1.0, 10.6, "gold", 1.8)
    for y in (5.0, 8.4, 11.8):
        a.gem(0, y, 1.3, "gem", 2.2)


def fan(a):                                                                     # Shax: a wide fan of steel feathers
    for k in range(7):
        t = math.radians(24 + 22 * k)
        p, q = (math.cos(t) * 1.2, 0.6 + math.sin(t) * 1.2), (math.cos(t) * 8.6, 0.6 + math.sin(t) * 8.6)
        a.bar(p, q, 2.3, "cloth" if k % 2 else "silver", 0.5)
        a.gem(math.cos(t) * 9.0, 0.6 + math.sin(t) * 9.0, 1.7, "gold" if k % 2 else "glow", 0.7)
        if k < 6:
            s = t + math.radians(22)
            a.bar((math.cos(t) * 5.6, 0.6 + math.sin(t) * 5.6, -0.4), (math.cos(s) * 5.6, 0.6 + math.sin(s) * 5.6, -0.4), 1.0, "gold", 0.4)
    a.box(0, -2.8, 1.5, 3.6, "gold", 1.5)
    a.gem(0, 0.6, 2.0, "gem", 1.8)


def wheel_staff(a):                                                             # Buer: a turning wheel with leaves at its rim
    a.haft(13.6, "wood")
    for k in range(8):
        p, q = math.radians(45 * k), math.radians(45 * (k + 1))
        a.bar((math.cos(p) * 4.2, 18.4 + math.sin(p) * 4.2), (math.cos(q) * 4.2, 18.4 + math.sin(q) * 4.2), 1.4, "wood" if k % 2 else "gold", 1.4)
        if k % 2:
            a.bar((math.cos(p) * 4.6, 18.4 + math.sin(p) * 4.6), (math.cos(p + 0.3) * 7.0, 18.4 + math.sin(p + 0.3) * 7.0), 1.9, "leaf", 0.6)
    for k in range(2):
        t = math.radians(45 + 90 * k)
        a.bar((-math.cos(t) * 4, 18.4 - math.sin(t) * 4), (math.cos(t) * 4, 18.4 + math.sin(t) * 4), 1.0, "vine", 0.8)
    a.gem(0, 18.4, 2.3, "gem", 2.0)


def star_lance(a):                                                              # Andrealphus: peacock feathers round a star
    a.haft(14.6, "cloth")
    for x, r, h in ((-3.0, 40, 5.4), (3.0, -40, 5.4), (-1.8, 20, 6.6), (1.8, -20, 6.6)):
        a.box(x, 15.4, 1.8, h, "feather", 0.7, 0.3, r)
        t = math.radians(r)
        a.gem(x - math.sin(t) * h * 0.5, 15.4 + h / 2 + math.cos(t) * h * 0.5, 1.7, "gem", 0.9, 0.2)
    a.blade([(3.0, 0, 2.2), (4.0, 0, 2.8), (2.0, 0, 1.8)], "gold", "white", 15.6)
    for k in range(2):
        a.box(0, 15.2, 3.2, 3.2, "gold", 1.6, -0.2, 45 * k)
    a.gem(0, 16.8, 1.7, "gem", 2.4, -0.2)


def pennon_lance(a):                                                            # Kimaris: a rider's lance with a torn banner
    a.haft(15.4, "black")
    a.box(0, 2.4, 3.6, 1.6, "iron", 3.6)
    a.blade([(2.4, 0, 2.4), (3.4, 0, 3.0), (2.6, 0, 2.0)], "iron", "crimson", 16.0)
    for y, w in ((13.0, 6.4), (11.2, 5.0), (9.4, 5.8)):
        a.box(-0.6 - w / 2, y, w, 1.85, "crimson", 0.5)
    a.gem(-3.0, 12.8, 1.7, "gem", 0.9)
    for s in SIDES:
        a.bar((s * 0.8, 15.6), (s * 3.2, 18.0), 1.2, "bone", 0.9)


def horn_rapier(a):                                                             # Amdusias: a unicorn's horn, twisted, in a basket of gold
    a.box(0, -3.4, 1.4, 3.8, "cloth", 1.4)
    a.gem(0, -4.0, 1.7, "gold", 1.8)
    a.box(0, 0.2, 5.4, 1.3, "gold", 2.4)
    for s in SIDES:
        a.path([(s * 2.6, 0.8), (s * 3.4, -1.6), (s * 0.8, -3.8)], 0.9, 0.8, "gold")
    for k in range(6):
        w = 2.7 - 0.38 * k
        a.box(0, 1.4 + 2.5 * k, w, 2.2, "white", w, 0, 4)
        a.box(0, 3.4 + 2.5 * k, w + 0.5, 0.7, "gold", w + 0.3, 0, 22)
    a.gem(0, 16.8, 1.1, "gem", 0.8)
    a.gem(0, 0.8, 1.6, "gem", 3.0)


def pincers(a):                                                                 # Decarabia: a crab's great claw
    a.haft(8.0, "cloth")
    a.box(0, 7.6, 5.0, 3.2, "gold", 3.2)
    for s, big in ((1, 1.0), (-1, 0.8)):
        a.path([(s * 1.6, 10.0), (s * 4.2, 12.8), (s * 4.4, 16.4), (s * 1.4, 19.4)], 3.4 * big, 1.6 * big, "gold", 2.0)
        for y in (13.2, 15.4):
            a.box(s * 2.4, y, 1.4, 1.1, "bone", 1.1, 0, s * 20)
        a.gem(s * 1.0, 19.8, 1.2, "white", 1.1)
        a.bar((s * 5.0, 12.0), (s * 6.6, 13.8), 1.3, "ice")
    a.gem(0, 9.4, 2.0, "gem", 3.8)


def sabre(a):                                                                   # Seere: a wing for a guard, a curved bright blade
    a.box(0, -3.4, 1.3, 3.8, "cloth", 1.3)
    a.gem(0, -4.0, 1.6, "gold", 1.6)
    a.box(0, 0.2, 4.0, 1.3, "gold", 1.8)
    for s in SIDES:
        for k in range(3):
            a.bar((s * 1.4, 0.8), (s * (5.4 - 0.9 * k), 0.4 + 1.5 * k), 1.3, "white", 0.6)
    a.blade([(3.4, 0.0, 2.4), (3.2, 0.5, 2.6), (3.0, 0.7, 2.5), (2.8, 0.4, 2.2), (2.6, -0.5, 1.7)], "silver", "white", 1.5, 1.0)
    a.gem(0, 0.8, 1.6, "gem", 2.4)


def spear_eye(a):                                                               # Andromalius: a spear that sees, a snake round the pole
    a.haft(15, "iron")
    a.path([(1.0, -1, -0.6), (-1.1, 2.6, -0.8), (1.1, 6.2, -0.8), (-1.1, 9.8, -0.8), (1.3, 13.0, -0.8), (3.2, 14.8, -0.8)], 1.1, 1.4, "accent")
    a.box(3.8, 14.4, 2.4, 1.7, "accent", 1.8, -0.8, 30)
    a.blade([(2.2, 0, 3.0), (3.6, 0, 4.4), (2.4, 0, 3.0)], "black", "silver", 15.6)
    a.box(0, 17.6, 3.0, 1.9, "white", 1.6)
    a.gem(0, 18.5, 1.4, "gem", 2.2)


def cleaver(a):                                                                 # Haagenti: a butcher's slab with a gold star
    a.box(0, -3.6, 1.6, 4.0, "wood", 1.6)
    a.box(0, -4.6, 2.4, 1.4, "gold", 2.4)
    a.box(0.2, 0.2, 5.6, 1.4, "gold", 2.0)
    for s in SIDES:
        a.path([(s * 2.6, 0.8), (s * 4.4, 1.6), (s * 4.8, 3.6)], 1.3, 0.9, "bone")
    a.box(0.4, 1.6, 5.4, 13.0, "iron", 1.3)
    a.box(-2.9, 1.8, 1.5, 12.2, "silver", 0.7)
    a.box(-1.2, 14.2, 3.4, 2.0, "iron", 1.3, 0, 32)
    for k in range(2):
        a.box(0.5, 7.0, 2.8, 2.8, "gold", 1.8, 0, 45 * k)
    a.gem(0.5, 8.4, 1.5, "gem", 2.2)
    for y in (3.6, 12.0):
        a.box(1.8, y, 1.0, 1.0, "gold", 1.8)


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
    a.gem(0, 15.2, 1.9, "gem", 2.2)


def flame_trident(a):                                                           # Balam: three torches on a bull's yoke
    a.haft(14, "wood")
    a.box(0, 14.2, 7.6, 1.9, "gold", 2.0)
    for s in SIDES:
        a.path([(s * 3.6, 15.0), (s * 5.6, 14.4), (s * 6.2, 12.2)], 1.3, 0.8, "bone")
    for x, h in ((-2.9, 3.4), (0, 4.8), (2.9, 3.4)):
        a.box(x, 16.0, 1.6, h, "gold", 1.4)
        a.box(x, 16.0 + h, 2.2, 1.0, "gold", 1.8)
        a.box(x, 17.0 + h, 1.9, 2.4, "fire", 1.5)
        a.gem(x, 19.6 + h, 1.4, "fire", 0.9)
    a.gem(0, 15.2, 1.7, "gem", 2.6)


def quill_staff(a):                                                             # Camio: a raven's feather, its nib dripping light
    a.haft(12.6, "wood")
    pts = [(0, 12.6), (0.3, 16.0), (-0.4, 19.4), (-1.8, 22.6)]
    a.path(pts, 0.9, 0.7, "white", 1.4)
    for k, (x, y, ln) in enumerate(((0.1, 13.4, 3.6), (0.3, 15.2, 4.0), (0.1, 17.0, 3.8), (-0.4, 18.8, 3.2), (-1.0, 20.4, 2.4))):
        for s in SIDES:
            a.bar((x, y), (x + s * ln * 0.75, y + ln * 0.62), 1.7, "black" if k % 2 else "feather", 0.6)
    a.gem(-2.0, 22.8, 1.5, "glow", 0.7)
    a.gem(0, 12.4, 1.9, "gem", 2.2)


def drum_mace(a):                                                               # Murmur: a drum with a skull's face and iron teeth
    a.haft(13.6, "wood")
    for k in range(2):
        a.box(0, 14.2, 6.6, 6.6, "cloth", 3.6, 0, 45 * k)
    a.box(0, 15.0, 5.0, 5.0, "bone", 4.2)
    for s in SIDES:
        a.box(s * 1.2, 17.6, 1.3, 1.3, "gem", 4.6)
        a.box(s * 0.8, 15.6, 0.7, 1.2, "black", 4.6)
    for k in range(8):
        t = math.radians(45 * k)
        a.bar((math.cos(t) * 4.0, 17.5 + math.sin(t) * 4.0), (math.cos(t) * 5.8, 17.5 + math.sin(t) * 5.8), 1.4, "gold" if k % 2 else "iron", 1.4)


WEAPON = {"baal": lance, "amon": firesword, "vinea": trident, "focalor": glaive, "zagan": bloom_staff, "zepar": axe, "paimon": moon_glaive, "valefor": daggers, "vepar": anchor,
          "agares": harpoon, "crocell": crystal_staff, "vassago": scythe, "furfur": horn, "barbatos": lambda a: bow(a, "wood", "leaf", True), "gusion": mirror_rapier,
          "dantalion": tome_staff, "alloces": lion_sword, "glasya_labolas": lambda a: claws(a, "black", "bone", "crimson"), "belial": hollow_sword,
          "marchosias": lambda a: claws(a, "cloth", "bone", "glow"), "sitri": lambda a: bow(a, "gold", "white"), "bifron": storm_glaive, "bael": claymore, "shax": fan,
          "buer": wheel_staff, "andrealphus": star_lance, "kimaris": pennon_lance, "amdusias": horn_rapier, "decarabia": pincers, "seere": sabre, "andromalius": spear_eye,
          "haagenti": cleaver, "furcas": halberd, "balam": flame_trident, "camio": quill_staff, "murmur": drum_mace}
BOTH = ("glasya_labolas", "marchosias")                                         # one on each fist
