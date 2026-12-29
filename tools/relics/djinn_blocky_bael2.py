"""Bael's second look, his own (not in Magi): the first king. A tall closed crown, a golden beard, ermine over the shoulders and a red mantle to the ground, plate cut like the blocks of a throne: broad, square, heavy. No ring, no wings."""
from djinn_blocky_parts import *


def build(s):
    B, L, P = s.box, s.limb, s.spire; S = pair(B)
    B("helm", (-4.35, -8.4, -4.35), (4.35, -7, 4.4), "royal"); B("helm", (-4.35, -7.1, 4), (4.35, 1, 4.7), "straw"); S("helm", (4, -7.1, -2.2), (4.6, .8, 4.2), "straw")
    for k in range(5): B("helm", ((k - 2) * 1.75 - 1, .4, 4.1 + (k % 2) * .3), ((k - 2) * 1.75 + 1, 4.6 - abs(k - 2) * .7, 4.8 + (k % 2) * .3), "straw")
    # ---- beard and moustache, the mouth stays free
    S("helm", (2.9, -2.6, -4.6), (4.6, .8, -3.4), "straw"); S("helm", (.3, -2.5, -4.75), (3.2, -1.8, -4.1), "straw", (("z", 10),)); B("helm", (-3, -.4, -4.8), (3, 1.4, -3.8), "straw"); B("helm", (-2.2, 1.2, -4.9), (2.2, 3.2, -3.9), "straw"); B("helm", (-1.2, 3, -4.9), (1.2, 4.8, -4), "straw"); B("helm", (-.9, 3.6, -5.1), (.9, 4.2, -3.9), "gold")
    # ---- the crown: a band, eight points, four bows that meet under an orb
    B("crest", (-4.9, -9.2, -4.9), (4.9, -7.4, 4.9), "gold")
    for k in range(-2, 3): stone(B, "crest", (k * 2, -8.3, -4.9), .75, "sun" if k % 2 == 0 else "boom", "gold", .5)
    for x, z in ((-4.4, -4.4), (0, -4.6), (4.4, -4.4), (-4.6, 0), (4.6, 0), (-4.4, 4.4), (0, 4.6), (4.4, 4.4)): c = 2 if x * z == 0 else 1.6; B("crest", (x - c / 2, -11.4 - (x * z == 0) * 1.2, z - c / 2), (x + c / 2, -9, z + c / 2), "gold"); B("crest", (x - .55, -12.8 - (x * z == 0) * 1.2, z - .55), (x + .55, -11.6 - (x * z == 0) * 1.2, z + .55), "sun", (("y", 45),))
    for a in (0, 90): 
        for q in (-1, 1): L("crest", [(q * 4.2 * (a == 0), -11, q * 4.2 * (a == 90)), (q * 3.4 * (a == 0), -13.8, q * 3.4 * (a == 90)), (0, -14.8, 0)], [1.1], ["gold"])
    B("crest", (-3.2, -12.2, -3.2), (3.2, -9, 3.2), "royal"); B("crest", (-1.3, -16.8, -1.3), (1.3, -14.4, 1.3), "sun", (("y", 45),)); B("crest", (-.4, -19, -.4), (.4, -16.6, .4), "gold");
    # ---- a breast plate like a wall of blocks
    for y, n, h in ((1, 2, 2.6), (3.7, 3, 2.4), (6.2, 2, 2.6)):
        for k in range(n): w = 8.6 / n; x = -4.3 + k * w; B("chest", (x + .08, y, -3.2 + (k + n) % 2 * .15), (x + w - .08, y + h, -2), "gold", trim="gold")
    B("chest", (-4.4, .4, 1.95), (4.4, 9.4, 2.6), "gold"); S("chest", (3.95, 1, -2.2), (4.5, 9.2, 2.2), "royal"); stone(B, "chest", (0, 4.8, -3.7), 1.7, "sun")
    for k in range(3): B("chest", (-3.3 + k * 2.3, 9 - (k == 1) * .2, -3.1), (-1.3 + k * 2.3, 10, -2.4), "gold")
    # ---- ermine, then the mantle
    for k in range(4): S("chest", (k * 1.35, -1.8 + (3 - k) * .35, -3.9 + k * .2), (k * 1.35 + 1.9, .9 + (3 - k) * .7, -2.6), "ermine", (("z", 5 + k * 6),)); S("chest", (k * 1.35 + .6, .2 + (3 - k) * .5, -4.1 + k * .2), (k * 1.35 + 1.1, 1 + (3 - k) * .5, -3.7 + k * .2), "jet")
    for k in range(4): x = -5.4 + k * 3.6; B("chest", (x - 1.9, -2, 2.4 + (k % 2) * .3), (x + 1.9, 3.4, 3.9 + (k % 2) * .3), "ermine", (("x", 6),)); B("chest", (x - .4, 1.4, 4 + (k % 2) * .3), (x + .3, 2.6, 4.3 + (k % 2) * .3), "jet", (("x", 6),))
    cape(B, "royal", "wine", "gold", 21.5, 8, 5, 1.6, 7, 3.1)
    for k in range(5): x = (k - 2) * 3.2; B("chest", (x - 1.8, 21 - abs(x) * .28, 5.5 + (k % 2) * .4), (x + 1.8, 23 - abs(x) * .28, 6.4 + (k % 2) * .4), "ermine", (("z", -x * 1.2),))
    skirt(s, "royal", "gold", "royal", "gold", 8.8, "sun", "gold"); B("belt", (-2, 11, -3.5), (2, 20.4, -3), "royal", trim="gold"); B("belt", (-1.2, 13, -3.7), (1.2, 15.4, -3.4), "sun", (("z", 45),))
    # ---- shoulders as steps of a throne, fists of gold
    for k in range(3): B("pauldron_l", (-1.4 + k * .9, -3.8 + k * 1.7, -3.2 + k * .15), (4.6 - (k == 0) * 1.2, -2 + k * 1.7, 3.2 - k * .15), "gold", (("z", 5),), (1, -2, 0), trim="gold")
    B("pauldron_l", (-.6, -5, -2.2), (2.4, -3.6, 2.2), "gold"); stone(B, "pauldron_l", (2, -1.6, -3.3), 1.2, "sun", d=.7); B("pauldron_l", (.2, 1, -2.6), (4.2, 2.6, 2.6), "royal")
    rows(B, "vambrace_l", (2.6, 4.4, 6.2), ("royal", "gold", "gold"), .3); B("vambrace_l", (3.3, 4.6, -1.6), (4.5, 8, 1.6), "gold"); stone(B, "vambrace_l", (1, 6.2, -2.9), 1, "boom", d=.7)
    B("gauntlet_l", (-1.6, 7.9, -2.6), (3.6, 10.6, 2.6), "gold", trim="gold")
    for k in range(4): B("gauntlet_l", (1, 10.3, -2.6 + k * 1.32), (3.6, 12.4, -1.45 + k * 1.32), "gold"); B("gauntlet_l", (3.2, 10, -2.5 + k * 1.32), (4, 11.2, -1.55 + k * 1.32), "gold")
    B("gauntlet_l", (-1.8, 9.4, -3.2), (0, 11.6, -1.8), "gold")
    rows(B, "greave_l", (1.4, 3.2), ("royal",), .1, x=(-2.15, 2.15)); rows(B, "greave_l", (5, 7, 9), ("gold",), .35, x=(-2.3, 2.3), z=2.35, h=1.9); B("greave_l", (-1.6, 4, -3.6), (1.6, 6.8, -2.4), "gold"); stone(B, "greave_l", (0, 5.4, -3.8), 1, "sun", d=.6)
    B("greave_l", (-2.7, 10.4, -4), (2.7, 12.1, 2.7), "gold"); B("greave_l", (-2.2, 10.9, -5.2), (2.2, 12.1, -3.8), "gold"); mirror(s)


SLEEVE = "royal"
HELD = 1.9, 4


def weapon(s):
    """The crown claymore: a slab of a blade in three broken stones that light holds together, a crown for a guard."""
    B, L = s.box, s.limb
    for k, (y0, y1, w, r) in enumerate(((-6, -13, 6, 0), (-13.8, -20, 5.6, 3), (-20.8, -26, 5, -3))): B("weapon", (-w / 2, y1, -.75), (w / 2, y0, .75), "silver", (("z", r),), trim="gold"); B("weapon", (-w / 2 - .8, y1 + .3, -.3), (w / 2 + .8, y0 - .3, .3), "claw", (("z", r),)); B("weapon", (-w * .2, y1 + 1, -1), (w * .2, y0 - 1, 1), "royal", (("z", r),))
    B("weapon", (-.6, -26, -.45), (.6, -5, .45), "sun"); B("weapon", (-1.6, -29, -.7), (1.6, -26.6, .7), "silver"); B("weapon", (-2.2, -28.6, -.3), (2.2, -26.8, .3), "claw"); B("weapon", (-.8, -31.2, -.5), (.8, -28.8, .5), "claw")
    B("weapon", (-5, -4.4, -1.5), (5, -2.4, 1.5), "gold")
    for k in range(5): x = -4.2 + k * 2.1; B("weapon", (x - .7, -7 - (k % 2 == 0) * .8, -1.3), (x + .7, -4.2, 1.3), "gold"); B("weapon", (x - .5, -8.2 - (k % 2 == 0) * .8, -.5), (x + .5, -7.2 - (k % 2 == 0) * .8, .5), "sun" if k % 2 == 0 else "boom", (("z", 45),))
    B("weapon", (-1.1, -4.6, -1.9), (1.1, -2.2, 1.9), "boom", (("z", 45),)); grip(B, -2.2, 6, "royal", "gold"); B("weapon", (-1.7, 8.6, -1.7), (1.7, 11, 1.7), "gold"); B("weapon", (-.9, 10.6, -.9), (.9, 12.4, .9), "sun", (("z", 45),))
