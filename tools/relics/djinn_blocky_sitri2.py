"""Sitri's second look, his own (not in Magi): the prince of the dawn. A sun rising over his brow as a crown, long straw-gold hair, white robes with gold hems, the pelt of a leopard over the left shoulder (the beast Sitri wears in the old books), sleeves with rays on them. Nothing behind him."""
import math
from djinn_blocky_parts import *


def build(s):
    B, L, P = s.box, s.limb, s.spire; S = pair(B)
    frame(B, "straw", "gold"); locks(s, "straw", 17, wide=4.8, n=6); S("helm", (4, -7.2, -2.6), (4.7, 1.2, 1), "straw"); S("helm", (3.6, .8, -3), (4.5, 5, -1.6), "straw")
    for k in range(-1, 2): B("crest", (k * 2.6 - 1.4, -7.8, -4.9), (k * 2.6 + 1.4, -5.7 + abs(k) * .9, -4.2), "straw", (("z", k * -10),))
    # ---- the sun comes up over a gold horizon
    B("crest", (-4.8, -8.3, -5), (4.8, -7.3, -4.2), "gold")
    for k in range(4): B("crest", (-2.6, -10.3, -4.7), (2.6, -7.9, -4), "gold", (("z", -67.5 + k * 45),), (0, -8.1, -4.4))
    B("crest", (-1.7, -9.8, -5.1), (1.7, -8.2, -4.2), "sun"); B("crest", (-1, -10.4, -5), (1, -9.6, -4.2), "sun")
    for a in (-78, -52, -26, 0, 26, 52, 78): q = 1 if a % 52 else 1.4; r = math.radians(a); P("crest", (math.sin(r) * 2.8, -8.1 - math.cos(r) * 2.8, -4.4), 4.4 * q, 1.5, a, ("gold", "sun"), bend=0, n=2)
    S("ears", (4.5, -3.4, -.6), (5.3, -1.6, .6), "gold", (("x", 45),)); S("ears", (4.7, -1.6, -.3), (5.1, .6, .3), "sun")
    # ---- a folded robe, one shoulder under the pelt
    torso(s, "linen", "gold", "linen", side="gold"); S("chest", (0, -1.2, -3.1), (4.9, .5, 3), "gold", (("z", 6),), (0, 0, 0)); S("chest", (.4, -2.2, -2.6), (4.6, -.8, 2.8), "linen", (("z", 10),), (0, 0, 0))
    for k in range(5): B("chest", (-4.4 + k * .3, 1 + k * 1.7, -3.2), (-2.4 + k * 1.4, 2.4 + k * 1.7, -2.6), "linen", (("z", 34),), trim="gold")
    stone(B, "chest", (0, 1.6, -3.7), 1.5, "sun")
    for k, (y, a, b) in enumerate(((-1.4, .4, 5.4), (1.4, .8, 5.2), (4.2, 1.4, 4.9), (7, 2.2, 4.8))): B("chest", (a, y, -3.7 + k * .1), (b, y + 3.2, -2.9), "straw", (("z", -12),)); B("chest", (a + .8, y + .9, -3.95 + k * .1), (a + 1.9, y + 1.8, -3.6), "ram"); B("chest", (b - 1.5, y + 1.7, -3.95 + k * .1), (b - .6, y + 2.5, -3.6), "ram")
    B("chest", (.4, -1.4, 2.4), (5.4, 6.4, 3.3), "straw", (("z", -5),))
    for x, y in ((1.4, 0), (3.4, 1.2), (1.8, 3), (4, 4), (2.6, 5.2)): B("chest", (x, y, 3.2), (x + 1.1, y + .9, 3.5), "ram")
    B("chest", (2.4, 9.6, -3.8), (4.4, 12.6, -2.8), "straw"); P("chest", (3.4, 12.2, -3.3), 3, 1.6, 180, ("straw", "ram"), bend=0, n=2)
    # ---- the skirt of the robe, long, open at one side
    B("belt", (-4.5, 9.2, -2.5), (4.5, 11, 2.5), "gold"); stone(B, "belt", (0, 10.1, -3), 1.7, "sun")
    for x, z, ln, w, m in ((0, -3.2, 11.4, 1.5, "linen"), (-2.7, -3, 11, 1.5, "linen"), (2.7, -3, 8.6, 1.5, "linen"), (-1.6, 2.9, 12, 1.8, "linen"), (1.6, 2.9, 12, 1.8, "linen"), (-3.9, 2.7, 11.4, 1.2, "linen"), (3.9, 2.7, 11.4, 1.2, "linen")): B("belt", (x - w, 10.8, z - .3), (x + w, 10.8 + ln, z + .3), m, (("x", 5 if z > 0 else -3), ("z", -x * 1.8)), (x, 10.8, z), trim="gold")
    for z in (-1.3, 1.3): B("belt", (-5, 10.8, z - 1.4), (-4.4, 21.8, z + 1.4), "linen", (("z", 7),), (-4.4, 10.8, 0), trim="gold")
    B("belt", (-.9, 11.4, -3.6), (.9, 20.4, -3.4), "gold", (("x", -3),), (0, 10.8, -3.2)); B("belt", (4.4, 10.8, -2.4), (5, 16, 2.4), "straw", (("z", -8),), (4.4, 10.8, 0), trim="ram")
    # ---- wide sleeves with rays
    B("pauldron_l", (-1.4, -3.4, -2.9), (3.9, -1.2, 2.9), "gold", (("z", 9),)); B("pauldron_l", (-.4, -1.6, -2.6), (3.9, 1.8, 2.6), "linen", (("z", 9),), trim="gold")
    for k in range(4): P("pauldron_l", (2.6, -2.6, -2.1 + k * 1.4), 5.2 - abs(k - 1.5) * .8, 1.4, 52, ("gold", "sun"), bend=0, n=2)
    rows(B, "vambrace_l", (2, 3.8, 5.6, 7.2), ("linen",), .3, ("gold", "linen", "linen", "gold")); B("vambrace_l", (2.6, 5.4, -2.6), (4.8, 11.4, 2.6), "linen", (("z", -8),), (3, 5.6, 0), trim="gold")
    B("gauntlet_l", (-1.4, 8.8, -2.4), (3.4, 10.6, 2.4), "gold")
    for k in range(4): B("gauntlet_l", (1.4, 10.4, -2.3 + k * 1.2), (3, 12, -1.3 + k * 1.2), "linen"); B("gauntlet_l", (1.7, 11.8, -2.15 + k * 1.2), (2.7, 13, -1.45 + k * 1.2), "gold")
    rows(B, "greave_l", (1.4, 3.2), ("linen",), .1, x=(-2.1, 2.1)); rows(B, "greave_l", (5.6, 7.4), ("gold", "linen"), .3, ("gold",), x=(-2.1, 2.1)); stone(B, "greave_l", (0, 5.6, -2.8), 1.1, "sun", d=.8)
    B("greave_l", (-2.4, 9.6, -3.4), (2.4, 12, 2.5), "gold"); B("greave_l", (-1.6, 10.6, -4.8), (1.6, 12, -3.2), "linen", trim="gold"); mirror(s)


SLEEVE = "linen"
HELD = 1.9, 0


def weapon(s):
    """The dawn bow: two rays of gold bent round a small sun, white feathers of light along the back of the limbs."""
    B, L = s.box, s.limb
    for q in (-1, 1):
        L("weapon", [(0, q * 2.4, 0), (-2, q * 5.4, 0), (-2.3, q * 9.6, 0), (-.4, q * 13.8, 0), (3.6, q * 17.4, 0)], [2.5, 2.2, 1.8, 1.2], ["gold", "gold", "linen", "gold"], .55); L("weapon", [(-1.2, q * 4, 0), (-2.2, q * 8.6, 0), (-.8, q * 13, 0)], [.7, .6], ["sun"], 1.5)
        for k, (x, y, ln) in enumerate(((-1.6, 5, 4.6), (-2.6, 7.6, 5.2), (-2.8, 10.2, 4.8), (-1.6, 12.8, 4))): s.spire("weapon", (x, q * y, 0), ln, 1.7, -(62 + k * 9) if q < 0 else -(118 - k * 9), ("gold", "linen", "sun"), bend=0, n=3)
        B("weapon", (-1.5, q * 3 - .7, -1.2), (1.4, q * 3 + .7, 1.2), "gold"); B("weapon", (3.2, min(q * .1, q * 17), -.12), (3.5, max(q * .1, q * 17), .12), "sun")
    B("weapon", (-1.1, -2.8, -1), (1.1, 2.8, 1), "ram", trim="gold")
    for k in range(4): B("weapon", (-4.3, -1.7, -.6), (-.9, 1.7, .6), "gold", (("z", k * 22.5),), (-2.6, 0, 0))
    B("weapon", (-3.7, -1.1, -1), (-1.5, 1.1, 1), "sun", (("z", 45),))
