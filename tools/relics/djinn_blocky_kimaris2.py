"""Kimaris' second look, his own (not in Magi): the rider who has become one with the dark steed. A war-horse's chamfron over the brow with its ears and a clipped mane, a wild mane down the back, barding of plates over the hips like a horse's skirt, hooves, a horse's tail. Rose light in the eyes."""
from djinn_blocky_parts import *


def build(s):
    B, L, P = s.box, s.limb, s.spire; S = pair(B)
    frame(B, "steed", "silver"); B("crest", (-2.8, -10, -5.2), (2.8, -7, 2), "steed"); B("crest", (-2.1, -9.4, -8.2), (2.1, -6.9, -4.8), "steed"); B("crest", (-1.7, -8.6, -10.6), (1.7, -6.6, -7.8), "steed", trim="silver"); B("crest", (-.6, -10.4, -8), (.6, -9.2, 1), "silver"); B("crest", (-.6, -9.1, -10.9), (.6, -8, -7.8), "silver")
    S("crest", (1.9, -8.9, -7.2), (2.5, -8, -5.8), "blush"); S("crest", (.7, -8.2, -10.9), (1.3, -7.6, -10.4), "blush"); P("crest", (0, -10, -5.6), 4.6, 1.7, -18, ("silver", "claw"), "x", bend=0, n=3)
    for k, (w, y) in enumerate(((1.9, -9.4), (1.7, -11), (1, -12.6))): B("horn_l", (2.6 - w / 2, y - 1.8, -1.6), (2.6 + w / 2, y, .2), "steed", (("z", 12),), (2.6, -9, 0)); B("horn_l", (2.6 - w * .25, y - 1.6, -1.8), (2.6 + w * .25, y, -1.5), "blush", (("z", 12),), (2.6, -9, 0)) if k == 0 else None
    for k in range(6): P("helm", ((k % 2) * .8 - .4, -9.2 + k * 1.1, .4 + k * 1), 5.4, 2.2, -34 - k * 19, ("plum", "steed", "blush" if k % 2 else "plum"), "x", bend=-7, n=3)      # the clipped crest
    for x, y, ln, m in ((-2.6, -4, 15, "plum"), (0, -3, 19, "steed"), (2.6, -4, 15, "plum"), (-1.3, -2, 17, "steed"), (1.3, -2, 17, "plum")): L("helm", [(x, y, 5), (x * 1.5, y + ln * .4, 6.6), (x * 1.3, y + ln * .75, 6.4), (x * 1.8, y + ln, 7.2)], [2.7, 2.3, 1.4], [m, m, "blush" if x == 0 else m], .5)
    # ---- riveted plate over a dark coat, a bridle across the chest
    torso(s, "steed", "silver", "jet", side="jet"); S("chest", (.2, -1.6, -3.3), (4.8, .8, 3.1), "steed", (("z", 9),), (0, 0, 0), trim="silver")
    for x in (-1, 1): L("chest", [(x * 4, .8, -3.4), (0, 5, -3.7)], [1.1], ["ram"], .4); L("chest", [(x * 4.2, 8, -3), (0, 5, -3.7)], [1.1], ["ram"], .4)
    for k in range(6): B("chest", (-1.9, 3.1, -4), (1.9, 3.9, -3.5), "silver", (("z", k * 60),), (0, 5, -3.8)); 
    B("chest", (-1, 4, -4.2), (1, 6, -3.4), "blush", (("z", 45),))
    # ---- barding: plates over cloth, open in front
    B("belt", (-4.6, 9.2, -2.6), (4.6, 11, 2.6), "ram", trim="silver"); stone(B, "belt", (0, 10, -3.1), 1.4, "blush", "silver"); B("belt", (-1.2, 11, -2.9), (1.2, 17.6, -2.5), "mulb", trim="silver")
    for k in range(4):
        for x, z, w in ((3.1, -3.1 - k * .22, 1.9), (2.4, 3.1 + k * .3, 2.4)): S("belt", (x - w + k * .1, 10.6 + k * 2.3, z - .3), (x + w + k * .16, 13.3 + k * 2.3, z + .3), "steed" if k % 2 else "plum", (("z", -5),), (x, 10.6, z), trim="silver")
        S("belt", (4.5 + k * .3, 10.6 + k * 2.3, -2.6 - k * .15), (5.1 + k * .3, 13.3 + k * 2.3, 2.8 + k * .2), "steed" if k % 2 else "plum", trim="silver")
    for k in range(3): S("belt", (1.8 + k * 1.2, 19.8, -4.1), (2.5 + k * 1.2, 21.2, -3.5), "blush" if k == 1 else "silver")
    # ---- arms
    for k in range(3): B("pauldron_l", (-1.4 + k, -3.5 + k * 1.8, -2.9 + k * .12), (4.1 + k * .15, -1.2 + k * 1.8, 2.9 - k * .12), "steed" if k % 2 == 0 else "plum", (("z", 9 + k * 5),), (1 + k * .5, -2 + k * 1.6, 0), trim="silver")
    for a in range(-2, 3): B("pauldron_l", (3.9 + (abs(a) == 2) * 0, -1.6 - 2.1, -.6), (4.6, -1.6 - .9, .6), "silver", (("x", a * 48),), (4.2, -1.2, 0))                                   # a horseshoe
    rows(B, "vambrace_l", (3, 4.7, 6.4), ("jet", "steed", "steed"), .35, (None, "silver", "silver")); stone(B, "vambrace_l", (1, 6.4, -2.9), .9, "blush", "silver", .7); hand(B, "steed", "silver", "jet", .8)
    # ---- a horse's legs
    for y, w in ((1.2, .6), (3, .5), (4.8, .15)): ring(B, "greave_l", -2.1 - w, 2.1 + w, -2.2 - w, 2.2 + w, y, 1.9, "steed", .3, "silver" if y < 4 else None)
    B("greave_l", (-1.8, 6.6, -2.7), (1.8, 9.2, 2), "jet"); B("greave_l", (-1.3, 5, -3.4), (1.3, 7.6, -2.4), "silver"); B("greave_l", (-.6, 5.6, -3.7), (.6, 6.8, -3.2), "blush", (("z", 45),))
    for x, z in ((-1.7, 0), (1.7, 0), (0, 2), (-1.4, 1.8), (1.4, 1.8), (-1.3, -1.8), (1.3, -1.8)): P("greave_l", (x, 7.6, z), 3.6, 1.7, 180 - x * 9, ("plum", "plum", "blush" if z == 0 else "plum"), bend=0, n=2)
    B("greave_l", (-2.5, 9.6, -3), (2.5, 10.8, 2.4), "jet"); B("greave_l", (-2.8, 10.6, -3.8), (2.8, 12.1, 2.6), "jet", trim="silver"); mirror(s, "horn")
    B("tail_seg", (-1.3, -1.3, -.6), (1.3, 1.3, 6.2), "plum"); B("tail_seg", (-1.7, -.6, .4), (1.7, 1.8, 5.6), "steed"); B("tail_tip", (-2.4, -2.4, -1), (2.4, 2.4, 5), "plum"); B("tail_tip", (-1.8, -1.8, 4.6), (1.8, 1.8, 11), "steed"); B("tail_tip", (-.9, -.9, 10.6), (.9, .9, 15), "blush")


SLEEVE = "jet"
HELD = 2.1, 7


def weapon(s):
    """The jousting lance of the dark steed: a heavy cone in steps, a horse's head with a burning eye that the cone grows out of, mane streaming back."""
    B, L, P = s.box, s.limb, s.spire; shaft(B, -4, 15, ("ram", "steed"), "silver", 6, .85)
    for k, w in enumerate((3.8, 3.2, 2.6, 2, 1.3, .7)): B("weapon", (-w / 2, -15.2 - k * 3.4, -w / 2), (w / 2, -11.4 - k * 3.4, w / 2), "steed" if k % 2 == 0 else "plum", trim="silver"); B("weapon", (-w * .36, -14.6 - k * 3.4, -w / 2 - .2), (w * .36, -12.6 - k * 3.4, w / 2 + .2), "blush", (("y", 45),)) if k % 2 == 0 and k < 5 else None
    B("weapon", (-2.3, -12.2, -2), (2.3, -4.4, 2), "steed"); L("weapon", [(-.6, -10, 0), (-4.4, -8.4, 0), (-6.4, -5.2, 0)], [4, 3], ["steed", "steed"], .8); B("weapon", (-7.4, -6.4, -1.5), (-4.8, -4, 1.5), "silver", (("z", 32),))
    for z in (-1, 1): B("weapon", (-4.2, -9.6, min(z * 1.4, z * 2.1)), (-2.9, -8.4, max(z * 1.4, z * 2.1)), "blush", (("z", 30),)); P("weapon", (-.4, -11.6, z * 1.5), 3.2, 1.3, -20, ("steed", "blush"), bend=0, n=2)
    for k in range(5): P("weapon", (1.8, -11.6 + k * 1.7, 0), 5.6 - k * .4, 1.8, 74 + k * 13, ("plum", "steed", "blush"), bend=8, n=3)
    B("weapon", (-1.7, 14.6, -1.7), (1.7, 16.4, 1.7), "silver"); P("weapon", (0, 16, 0), 3.4, 1.5, 180, ("steed", "blush"), bend=0, n=2)
