"""Marchosias' second look, his own (not in Magi): the hunter as a wolf that burns from within. A wolf's skull-hood with its snout over his brow, a ruff and a mane of red-brown fur, ribs of embers under the hide, beast's arms and paws, a brush of a tail. No wings, no ring."""
from djinn_blocky_parts import *


def build(s):
    B, L, P = s.box, s.limb, s.spire; S = pair(B)
    # ---- the hood: the upper half of a wolf's head
    B("helm", (-4.4, -9, -4.4), (4.4, -7, 4.4), "wolf"); B("helm", (-4.4, -7.1, 4), (4.4, -.4, 4.7), "wolf"); S("helm", (4, -7.2, -2.6), (4.6, -1.4, 4.3), "wolf")
    B("crest", (-3.4, -10.2, -5.4), (3.4, -7.6, 1), "wolf"); B("crest", (-2, -9.6, -9.6), (2, -7.4, -5), "wolf"); B("crest", (-1.1, -10, -10.1), (1.1, -8.6, -8.8), "jet"); B("crest", (-1.7, -7.6, -9.2), (1.7, -7, -5.2), "rust")
    for z in (-9, -7.6, -6.2): S("crest", (1.3, -7.4, z), (1.8, -5.9 - (z > -7) * .5, z + .6), "bone")
    S("crest", (1.5, -9.8, -6), (2.9, -8.9, -5.2), "ember", (("z", 18),)); S("crest", (1.2, -10.7, -6.2), (3.4, -9.9, -4.6), "rust", (("z", 16),))
    for k, (w, y) in enumerate(((3, -9.2), (2.6, -11), (1.8, -12.6), (.9, -14))): B("horn_l", (2.9 - w / 2, y - 1.8, -.8), (2.9 + w / 2, y, .8), "wolf" if k < 3 else "char", (("z", 14),), (2.9, -9, 0)); B("horn_l", (2.9 - w * .28, y - 1.7, -1.1), (2.9 + w * .28, y, -.7), "ember" if k == 1 else "rust", (("z", 14),), (2.9, -9, 0)) if k < 3 else None
    for row, (y, n, w) in enumerate(((-6, 4, 4.6), (-3, 5, 5.4), (0, 5, 6))):          # the mane falls in steps down the back
        for k in range(n): x = (k - (n - 1) / 2) * 2 * w / n; P("helm", (x, y, 4.6 + row * .5), 5.2, 2.6, 180 - x * 7, ("wolf", "wolf", "rust" if row < 2 else "ember"), bend=-x * 1.5, n=3)
    S("helm", (4.4, -3.4, -3), (5.4, .6, -.4), "wolf", (("z", -14),)); S("helm", (4.4, -4, 0), (5.7, 1.4, 2.8), "wolf", (("z", -18),))
    # ---- a ruff, a dark chest with ribs that glow between
    for k in range(4): S("chest", (k * 1.25, -1 + (3 - k) * .5, -3.8 + k * .25), (k * 1.25 + 1.8, 2 + (3 - k) * .8, -2.4), "wolf", (("z", 6 + k * 8),))
    for k in range(3): S("chest", (k * 1.5, -1.2, 1.8), (k * 1.5 + 2, 2.6 - k * .3, 3.6), "wolf", (("z", k * 8),))
    B("chest", (-4.2, 1, -2.35), (4.2, 9.3, 2.45), "char"); B("chest", (-3.4, 3.6, -2.55), (3.4, 9, -2.3), "ember")
    for k in range(4): S("chest", (.5, 3.7 + k * 1.4, -3), (4.35 - k * .25, 4.7 + k * 1.4, -2.1), "wolf" if k < 1 else "rust", (("z", 8),), (0, 4 + k * 1.4, -2.5))
    B("chest", (-.6, 3, -3.2), (.6, 9.2, -2.5), "char"); stone(B, "chest", (0, 3.4, -3.6), 1.2, "ember", "bone")
    # ---- pelts round the hips, teeth on a cord
    B("belt", (-4.4, 9.3, -2.5), (4.4, 10.8, 2.5), "char", trim="bone"); stone(B, "belt", (0, 10.1, -3), 1.4, "ember", "bone")
    for k in range(5): S("belt", (.6 + k * .85, 10.6, -3.3), (1 + k * .85, 12.4 - k * .15, -2.8), "bone")
    for x, z, ln, w in ((1.4, -2.9, 5.6, 1.5), (3.6, -2.8, 7.6, 1.5), (1.4, 2.9, 8.6, 1.6), (3.7, 2.8, 7.2, 1.5)): S("belt", (x - w, 10.6, z - .3), (x + w, 10.6 + ln * .6, z + .3), "wolf", (("z", -x * 1.6), ("x", 5 if z > 0 else -5)), (x, 10.6, z)); S("belt", (x - w * .6, 10.4 + ln * .6, z - .2), (x + w * .6, 10.6 + ln, z + .4), "rust", (("z", -x * 1.6), ("x", 5 if z > 0 else -5)), (x, 10.6, z))
    for z in (-1.4, 1.2): S("belt", (4.3, 10.6, z - 1.3), (4.9, 16.6, z + 1.3), "wolf", (("z", -9),), (4.4, 10.6, 0))
    # ---- arms: heavy fur at the shoulder, bare char below, claws
    for k in range(3): B("pauldron_l", (-1.3 + k * .8, -3.3 + k * 1.9, -2.9 + k * .15), (4.3 + k * .1, -.7 + k * 1.9, 2.9 - k * .15), "wolf", (("z", 9 + k * 5),), (1, -2 + k * 1.7, 0))
    for z in (-1.6, 0, 1.6): P("pauldron_l", (3, -2.6, z), 4.2 - abs(z) * .4, 1.8, 48, ("wolf", "rust"), bend=8, n=3)
    rows(B, "vambrace_l", (3, 4.7, 6.4), ("char", "wolf", "wolf"), .4); stone(B, "vambrace_l", (1, 6.4, -2.9), .8, "ember", "bone", .7)
    for k in range(2): L("vambrace_l", [(3.4, 7 - k * 2.4, 0), (5, 5.6 - k * 2.4, .6), (5.4, 3.6 - k * 2.4, 1.2)], [1.3, .8], ["wolf", "rust"])
    hand(B, "char", "bone", "wolf", 1.7)
    rows(B, "greave_l", (1.4, 3.2), ("wolf", "wolf"), .5, x=(-2.2, 2.2), z=2.3); rows(B, "greave_l", (5.4, 7.2, 8.8), ("char", "wolf", "wolf"), .3, x=(-2.1, 2.1)); L("greave_l", [(0, 8.6, 2), (0, 7, 3.8), (0, 5, 4.4)], [1.8, 1], ["wolf", "rust"])
    foot(B, "wolf", "bone", "char", 1.5); mirror(s, "horn")
    B("tail_seg", (-1.6, -1.6, -.6), (1.6, 1.6, 6.2), "wolf"); B("tail_seg", (-2.2, -2.2, 1.4), (2.2, 2.2, 5), "wolf"); B("tail_tip", (-3.2, -3.2, -1), (3.2, 3.2, 5), "wolf"); B("tail_tip", (-2.6, -2.6, 4.4), (2.6, 2.6, 9), "rust"); B("tail_tip", (-1.5, -1.5, 8.6), (1.5, 1.5, 13), "ember")


SLEEVE = "char"
HELD = 1.1, 2


def weapon(s):
    """Ember claws: a wolf's paw of dark iron over the fist, four hooked claws whose edges still burn."""
    B, L = s.box, s.limb
    B("weapon", (-2.9, -3.4, -1.8), (2.9, 1.2, 1.8), "char", trim="bone"); B("weapon", (-3.2, -4.6, -1.5), (3.2, -2.8, 1.5), "wolf"); B("weapon", (-1.2, -2.4, -2.1), (1.2, -.4, 2.1), "ember", (("z", 45),))
    for k, (x, ln) in enumerate(((-2.7, 9), (-.9, 11.6), (.9, 12), (2.7, 9.6))):
        L("weapon", [(x, -4, 0), (x * 1.12 - .5, -4 - ln * .4, 0), (x * 1.1 - .3, -4 - ln * .75, 0), (x + .8, -4 - ln, 0)], [1.5, 1.25, .8], ["jet", "bone", "bone"], .7); L("weapon", [(x + .7, -5, 0), (x * 1.12 + .2, -4 - ln * .42, 0), (x * 1.1 + .3, -4 - ln * .76, 0)], [.5, .4], ["ember"], .9)
        B("weapon", (x - .95, -5.2, -1.2), (x + .95, -3.6, 1.2), "rust")
    for x in (-1, 1): L("weapon", [(x * 2.8, .6, 0), (x * 3.4, 3.4, 0), (x * 1.4, 5.6, 0)], [1.1, .9], ["char", "wolf"], .8)
    grip(B, 1, 3, "wolf", "bone", .9, 1.6)
    for k in range(3): s.spire("weapon", (-1.6 + k * 1.6, 1, 1.4), 4, 1.6, 180 + (1 - k) * 14, ("wolf", "rust"), bend=0, n=2)
