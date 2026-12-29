"""Haagenti's second look, his own (not in Magi): the winged bull who turns metal into gold. Great swept horns with gold tips, a ring in the bull's nose on his helm, a smith's leather apron with flasks, bronze plates like scales, hooves, and two short wings of copper blades that fold at the shoulder blades."""
import math
from djinn_blocky_parts import *


def build(s):
    B, L, P = s.box, s.limb, s.spire; S = pair(B)
    frame(B, "hide", "copper"); B("crest", (-3.4, -9.8, -5.2), (3.4, -7, 2.4), "hide"); B("crest", (-2.4, -9.2, -7.6), (2.4, -6.8, -5), "hide"); B("crest", (-2.7, -8.5, -8.6), (2.7, -6.6, -7.2), "ram"); S("crest", (.6, -7.9, -8.8), (1.5, -7.2, -8.4), "jet"); S("crest", (2, -9, -7.2), (2.7, -8.1, -6), "sun")
    for a, b in (((-1.1, -7, -8.9), (-.6, -5.4, -8.4)), ((.6, -7, -8.9), (1.1, -5.4, -8.4)), ((-1.1, -5.7, -8.9), (1.1, -5.2, -8.4))): B("crest", a, b, "gold")
    for k in range(7): B("crest", ((k % 3 - 1) * 1.5 - .9, -10.8 + (k % 2) * .4, -5 + (k // 3) * 2), ((k % 3 - 1) * 1.5 + .9, -9.4, -3.2 + (k // 3) * 2), "copper", (("y", k * 25),))             # curls between the horns
    L("horn_l", [(3, -8.8, -1.4), (7, -9.6, -1.8), (9.8, -11.8, -3), (10.6, -15, -4.2), (9.4, -18, -4.4)], [3.6, 3.2, 2.5, 1.5], ["bone", "bone", "ram", "gold"]); B("horn_l", (3.8, -11.2, -3.5), (5, -6.9, .6), "gold"); B("horn_l", (6.4, -11.6, -3.6), (7.4, -7.9, 0), "copper", (("z", 14),))
    S("ears", (4.4, -6.4, -.6), (7.6, -4.8, .9), "hide", (("z", 16),)); S("ears", (4.8, -6.1, -.8), (7, -5.1, -.5), "copper", (("z", 16),)); S("helm", (3.4, -1.6, -4.7), (4.7, 2.2, -2), "hide", trim="copper"); B("helm", (-4.4, -1, 3.8), (4.4, 3, 5), "hide"); locks(s, "copper", 5, wide=4, n=5)
    # ---- a great chest: bronze plates like scales, the apron over it
    torso(s, "hide", "copper", "ram", side="hide"); S("chest", (.1, -2, -3.4), (5.2, 1, 3.5), "hide", (("z", 10),), (0, 0, 0), trim="copper")
    for row in range(3):
        for k in range(4): x = (k - 1.5) * 2.2 + (row % 2) * .5 - .25; B("chest", (x - 1.05, .6 + row * 1.7, -3.5 + row * .1), (x + 1.05, 3 + row * 1.7, -2.6 + row * .1), "copper" if (k + row) % 2 else "gold", (("x", -8),), (x, .6 + row * 1.7, -3))
    B("chest", (-3, 5.6, -3.6), (3, 10, -3), "ram", trim="copper"); S("chest", (2, .6, -3.8), (3, 6, -3.3), "ram"); stone(B, "chest", (0, 3.6, -4), 1.6, "sun", "copper")
    for q in (0, 60, 120): B("chest", (-1.9, 7.6, -3.85), (1.9, 7.95, -3.55), "gold", (("z", q),), (0, 7.8, -3.7))                          # the alchemist's sign
    # ---- the wings: copper blades, short and folded
    for x in (-1, 1):
        L("chest", [(x * 1.6, 1.4, 2.8), (x * 5, -2.6, 5), (x * 8.6, -3.4, 6.4)], [2.2, 1.7], ["hide", "copper"], .9)
        for k in range(6): t = k / 5; P("chest", (x * (3.4 + t * 5), -1.4 - t * 1.8, 4.6 + t * 1.8), 8 + math.sin(t * 2.6) * 3.4, 2.3, 180 - x * (6 + t * 34), ("copper", "gold", "copper") if k % 2 else ("gold", "copper", "sun"), bend=-x * 3, n=3)
    # ---- hips
    B("belt", (-4.7, 9.2, -2.8), (4.7, 11.2, 2.8), "ram", trim="gold"); stone(B, "belt", (0, 10.1, -3.4), 1.7, "sun", "gold"); B("belt", (-2.8, 11, -3.5), (2.8, 19, -3), "ram", trim="copper"); B("belt", (-1.2, 13.6, -3.7), (1.2, 16, -3.4), "copper", (("z", 45),))
    for x, m, h in ((4, "sun", 2.8), (5.4, "life", 2.2), (-4, "boom", 2.4), (-5.4, "sun", 2.9)): B("belt", (x - .7, 11.2, -3.7), (x + .7, 11.2 + h, -2.4), m, glow=True); B("belt", (x - .4, 10.3, -3.4), (x + .4, 11.4, -2.7), "ram"); B("belt", (x - .85, 11.1 + h, -3.9), (x + .85, 11.7 + h, -2.2), "gold")
    for x, z, ln, w in ((3.8, -2.6, 7.4, 1.6), (1.6, 3, 9.4, 1.7), (4, 2.8, 8.4, 1.4)): S("belt", (x - w, 10.8, z - .4), (x + w, 10.8 + ln, z + .4), "hide", (("z", -x * 1.7), ("x", 5 if z > 0 else -5)), (x, 10.8, z), trim="copper")
    S("belt", (4.5, 10.8, -2.5), (5.2, 17.6, 2.5), "hide", (("z", -9),), (4.6, 10.8, 0), trim="copper")
    # ---- thick arms
    for k in range(3): B("pauldron_l", (-1.5 + k * .9, -4 + k * 2, -3.3 + k * .15), (4.7 - k * .1, -1.6 + k * 2, 3.3 - k * .15), "copper" if k % 2 else "hide", (("z", 9 + k * 4),), (1, -2 + k * 1.6, 0), trim="gold")
    P("pauldron_l", (3.2, -3.4, 0), 4, 2.4, 40, ("bone", "gold"), bend=-6, n=3); rows(B, "vambrace_l", (3.2, 4.9, 6.6), ("ram", "hide", "copper"), .5, ("copper", "copper", "gold")); stone(B, "vambrace_l", (1, 6.6, -3.1), 1, "sun", "gold", .7)
    B("gauntlet_l", (-1.7, 8.2, -2.7), (3.7, 10.8, 2.7), "hide", trim="copper")
    for k in range(4): B("gauntlet_l", (1, 10.6, -2.6 + k * 1.32), (3.4, 12.6, -1.4 + k * 1.32), "ram"); B("gauntlet_l", (3, 10.2, -2.5 + k * 1.32), (4, 11.4, -1.5 + k * 1.32), "gold")
    for y, w in ((1.2, .7), (3.1, .7), (5, .3)): ring(B, "greave_l", -2.1 - w, 2.1 + w, -2.2 - w, 2.3 + w, y, 2.1, "hide", .35, "copper" if y < 2 else None)
    ring(B, "greave_l", -2, 2, -2.05, 2.05, 7, 1.7, "copper", .2, "gold"); B("greave_l", (-2, 8.4, -2.1), (2, 10, 2.1), "hide")
    for x in (-1.6, 0, 1.6): P("greave_l", (x, 8.6, -2), 2.6, 1.8, 180, ("ram", "copper"), bend=0, n=2)
    for a, b in ((-2.6, -.15), (.15, 2.6)): B("greave_l", (a, 9.8, -4), (b, 12.1, 2.6), "jet"); B("greave_l", (a + .2, 10.8, -5), (b - .2, 12.1, -3.9), "gold")
    mirror(s, "horn"); B("tail_seg", (-.8, -.8, -.6), (.8, .8, 6.2), "hide"); B("tail_seg", (-1.1, -1.1, 3), (1.1, 1.1, 4), "copper"); B("tail_tip", (-1.2, -1.2, -1), (1.2, 1.2, 3), "hide"); B("tail_tip", (-2, -2, 2.6), (2, 2, 7.6), "copper"); B("tail_tip", (-1.1, -1.1, 7), (1.1, 1.1, 11), "gold")


SLEEVE = "ram"
HELD = 1.6, 3


def weapon(s):
    """The bull cleaver: one broad square blade turning from bronze to gold at the edge, a bull's horns for a guard, a hole at the heel."""
    B, L = s.box, s.limb
    for k in range(6): y = -5.4 - k * 3; w = (3.4, 4.4, 5, 5.2, 5.2, 4.6)[k]; B("weapon", (-w + 1.6, y - 3.1, -.8), (1.6, y, .8), "copper", trim=None); B("weapon", (-w - .2, y - 3.1, -.45), (-w + 2, y, .45), "gold"); B("weapon", (-w - 1.2, y - 3.1 + (k == 5) * 1, -.18), (-w + .2, y, .18), "claw")
    B("weapon", (1, -23, -1.1), (2.2, -5, 1.1), "hide", trim="gold"); L("weapon", [(1.4, -22.6, 0), (.8, -25, 0), (-1.4, -26.4, 0)], [2, 1.2], ["hide", "gold"], .7)
    for z in (-.95, .95):
        for q in (0, 60, 120): B("weapon", (-3.4, -14.2, z - .12), (.8, -13.8, z + .12), "sun", (("z", q),), (-1.3, -14, z))
        for y in (-9, -19): B("weapon", (-1.5, y - .6, z - .15), (-.3, y + .6, z + .15), "gold", (("z", 45),))
    B("weapon", (-2.2, -5.8, -1.7), (2.4, -2.6, 1.7), "hide", trim="gold"); B("weapon", (-.9, -5, -2.1), (.9, -3.2, 2.1), "sun", (("z", 45),))
    for q in (-1, 1): L("weapon", [(q * 1.6, -4.2, 0), (q * 4.4, -4, 0), (q * 5.8, -6.4, 0), (q * 5.4, -8.6, 0) if q > 0 else (q * 6.2, -7.4, 0)], [2, 1.6, .9], ["bone", "bone", "gold"], .8)
    grip(B, -2.6, 5, "ram", "copper", 1.05, 1.8); B("weapon", (-1.6, 6.2, -1.6), (1.6, 8.4, 1.6), "gold")
