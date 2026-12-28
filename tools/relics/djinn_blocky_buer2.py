"""Buer's second look, his own (not in Magi): the healer of the wheel. In the old books he is a lion's head whose legs turn like a wheel, so: a lion's mane of leaves round his face, goat's legs, a physician's apron with flasks at the belt, and one spoked wheel worn on the left shoulder like a shield."""
import math
from djinn_blocky_focalor import plume
from djinn_blocky_parts import *


def leaf(s, piece, at, ln, w, a, m=("herb", "herb", "leaf"), **k): plume(s, piece, at, ln, w, a, m, quill=False, bend=k.pop("bend", 0), prof=(.6, 1, .75, .35), **k)


def build(s):
    B, L, P = s.box, s.limb, s.spire; S = pair(B)
    B("helm", (-4.35, -8.6, -4.2), (4.35, -7, 4.4), "herb"); B("helm", (-4.35, -7.1, 4), (4.35, -.2, 4.6), "herb"); S("helm", (4, -7.2, -2.4), (4.5, 0, 4.2), "herb")
    for ring_, (r, n, z, ln, w) in enumerate(((4.6, 13, -3.6, 5.6, 2.9), (4.9, 12, -1.6, 7, 3.2), (4.7, 11, .8, 8, 3.4))):          # the mane, three rows, open under the chin
        for k in range(n):
            a = -140 + 280 * (k + (ring_ % 2) * .5) / (n - 1 + (ring_ % 2)); q = math.radians(a); leaf(s, "helm", (math.sin(q) * r, -4.2 - math.cos(q) * r, z), ln - (k % 2) * 1.2, w, a, ("herb", "leaf", "herb") if (k + ring_) % 2 else ("leaf", "herb", "straw"), r=(("x", 0),))
    for row in range(3):
        for k in range(4 + row % 2): x = (k - (3 + row % 2) / 2) * 2.2; leaf(s, "helm", (x, -8.4 + row * 3.4, 4.7 + (2 - row) * .3 + (k % 2) * .3), 6.4 + (row == 2) * 3.4, 3, 180 - x * 5, ("herb", "leaf", "straw") if (k + row) % 2 else ("leaf", "herb", "herb"))
    B("crest", (-4.5, -7.6, -5), (4.5, -6.7, -4.2), "gold"); stone(B, "crest", (0, -7.2, -5), 1.4, "life"); L("horn_l", [(3, -9, -1), (5.4, -11.4, 0), (5.8, -14.4, 2), (4.6, -16.4, 4.6)], [2.2, 1.7, 1.1], ["ram", "bone", "bone"]); B("horn_l", (3.9, -11.2, -1.5), (6, -10.2, 1), "gold", (("z", 35),))
    # ---- the healer's coat and apron
    torso(s, "herb", "gold", "linen", side="herb"); S("chest", (.2, -1.1, -3.1), (4.6, .7, 3), "linen", (("z", 8),), (0, 0, 0), trim="gold"); B("chest", (-2.6, 2, -3.3), (2.6, 10, -2.8), "linen", trim="gold"); B("chest", (-.45, 3, -3.6), (.45, 7, -3.2), "life"); B("chest", (-1.9, 4.5, -3.6), (1.9, 5.5, -3.2), "life"); S("chest", (2.2, .4, -3.2), (3, 2.6, -2.9), "linen")
    B("belt", (-4.5, 9.3, -2.6), (4.5, 10.8, 2.6), "bark", trim="gold"); stone(B, "belt", (0, 10, -3.4), 1.3, "life"); B("belt", (-2.7, 10.6, -3.4), (2.7, 19.4, -2.9), "linen", trim="gold"); B("belt", (-1.6, 14.4, -3.6), (1.6, 17, -3.3), "herb", trim="gold")
    for x, m in ((-3.9, "life"), (3.9, "boom"), (-5, "sun")): B("belt", (x - .8, 11, -3.5), (x + .8, 13.4, -2.3), m, glow=True); B("belt", (x - .45, 10.2, -3.2), (x + .45, 11.1, -2.6), "ram"); B("belt", (x - 1, 12.9, -3.7), (x + 1, 13.6, -2.1), "gold")
    for x, z, ln in ((3.6, -2.5, 8), (1.6, 2.8, 10.4), (3.8, 2.7, 9.4)): S("belt", (x - 1.5, 10.6, z - .25), (x + 1.4, 10.6 + ln, z + .25), "herb", (("z", -x * 1.8), ("x", 5 if z > 0 else -4)), (x, 10.6, z), trim="gold")
    S("belt", (4.4, 10.6, -2.4), (4.95, 18.4, 2.4), "herb", (("z", -8),), (4.4, 10.6, 0), trim="gold")
    # ---- arms: leaf sleeves over linen
    for r in ("l", "r"):
        x = 1 if r == "l" else -1; p = "pauldron_" + r; lo = lambda a, b: (min(x * a, x * b), max(x * a, x * b)); a, b = lo(-1.3, 3.7); B(p, (a, -3.1, -2.7), (b, -1, 2.7), "bark", (("z", x * 8),), trim="gold")
        for k in range(5): leaf(s, p, (x * 2.4, -2 + (k % 2) * .5, -2.2 + k * 1.1), 6.2, 2.4, x * (150 + (k % 2) * 8), ("herb", "leaf") if k % 2 else ("leaf", "herb"))
    c = (4.6, -.4, 0)                                                               # the wheel, on the left shoulder only
    for k in range(10): B("pauldron_l", (c[0] - .55, c[1] - 6.6, c[2] - 2.25), (c[0] + .55, c[1] - 5.3, c[2] + 2.25), "bark", (("x", k * 36),), c); B("pauldron_l", (c[0] - .75, c[1] - 6.9, c[2] - .6), (c[0] + .75, c[1] - 5, c[2] + .6), "gold", (("x", k * 36),), c) if k % 2 == 0 else None
    for k in range(5): B("pauldron_l", (c[0] - .3, c[1] - 5.6, c[2] - .5), (c[0] + .3, c[1], c[2] + .5), "gold", (("x", k * 72),), c)
    B("pauldron_l", (c[0] - .8, c[1] - 1.5, c[2] - 1.5), (c[0] + .9, c[1] + 1.5, c[2] + 1.5), "gold"); B("pauldron_l", (c[0] + .4, c[1] - .9, c[2] - .9), (c[0] + 1.4, c[1] + .9, c[2] + .9), "life", (("x", 45),))
    rows(B, "vambrace_l", (2.4, 4.2, 6), ("linen", "linen", "bark"), .25, ("gold",)); L("vambrace_l", [(3.4, 8, -1.4), (3.7, 5, 1.6), (3.4, 2.4, -.8)], [.7], ["leaf"]); hand(B, "linen", "ram", "bark", .5)
    # ---- a goat's legs
    for y, w in ((1.2, .5), (3, .6), (4.8, .3)): ring(B, "greave_l", -2.1 - w, 2.1 + w, -2.15 - w, 2.2 + w, y, 2, "ram", .35)
    ring(B, "greave_l", -1.95, 1.95, -2.05, 2.05, 6.8, 1.6, "bark", .15, "gold"); B("greave_l", (-1.9, 8.2, -2), (1.9, 10, 2.05), "ram"); L("greave_l", [(0, 6.6, 2), (0, 8.4, 3.4)], [2.2], ["ram"]); S2 = ((-1.9, -.1), (.1, 1.9))
    B("greave_l", (-2.3, 9.6, -2.6), (2.3, 11, 2.4), "ram")
    for a, b in S2: B("greave_l", (a, 10.4, -4.4), (b, 12.05, -.4), "jet"); B("greave_l", (a + .2, 10.8, -4.9), (b - .2, 12.05, -4.2), "jet")
    mirror_not = ("vambrace", "gauntlet", "greave", "horn")
    for p in mirror_not: s.mirror(p + "_l", p + "_r")


SLEEVE = "linen"
HELD = 1.8, 4


def weapon(s):
    """The wheel staff: living wood that holds a small spoked wheel, leaves on the rim, a drop of green light at the hub."""
    B, L = s.box, s.limb; c = (0, -15, 0)
    for k in range(7): B("weapon", (-.8 + (k % 2) * .25, -9 + k * 3.6, -.8), (.8 + (k % 2) * .25, -5.3 + k * 3.6, .8), "bark"); B("weapon", (-1, -5.9 + k * 3.6, -1), (1.1, -5.2 + k * 3.6, 1), "gold") if k % 2 else None
    for k in range(5): L("weapon", [((-1) ** k * 1.05, -6 + k * 3.4, -.6), (-(-1) ** k * 1.05, -2.8 + k * 3.4, .6)], [.6], ["leaf"])
    for q in (-1, 1): L("weapon", [(0, -8.4, 0), (q * 3, -9.4, 0), (q * 4.4, -11.4, 0)], [1.5, 1.1], ["bark"], .8)
    for k in range(10): B("weapon", (-1.75, -20.2, -.6), (1.75, -18.9, .6), "bark", (("z", k * 36),), c); B("weapon", (-.5, -20.5, -.8), (.5, -18.6, .8), "gold", (("z", k * 36),), c) if k % 2 == 0 else None
    for k in range(5): B("weapon", (-.45, -19, -.3), (.45, -15, .3), "gold", (("z", k * 72),), c)
    for k in range(7): a = -108 + k * 36; q = math.radians(a); leaf(s, "weapon", (math.sin(q) * 5.2, -15 - math.cos(q) * 5.2, 0), 3.8, 2, a + 24)
    for k in range(5): q = math.radians(k * 72 + 36); x, y = math.sin(q) * 4.5, -15 - math.cos(q) * 4.5; B("weapon", (x - .55, y - .55, -.95), (x + .55, y + .55, .95), "life", (("z", 45),))          # a drop of light on every second felloe
    B("weapon", (-1.4, -16.4, -1), (1.4, -13.6, 1), "gold"); B("weapon", (-.9, -15.9, -1.5), (.9, -14.1, 1.5), "life", (("z", 45),)); s.spire("weapon", (0, 16, 0), 3.6, 1.6, 180, ("bark", "gold"), bend=0, n=2)
