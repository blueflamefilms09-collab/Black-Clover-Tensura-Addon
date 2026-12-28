"""Seere's second look, his own (not in Magi): the prince who has already arrived. A turban with a plume and a jewel, a short open vest, a broad sash, wide desert trousers, curled shoes, and one long scarf whose two ends stream behind him as if he never stood still. Cream, white and mint; hardly any metal."""
import math
from djinn_blocky_focalor import plume
from djinn_blocky_parts import *


def build(s):
    B, L, P = s.box, s.limb, s.spire; S = pair(B)
    for k, (w, y, h, r) in enumerate(((5, -7.4, 1.8, 7), (5.3, -8.9, 1.8, -7), (4.9, -10.3, 1.7, 6), (3.7, -11.6, 1.6, -5), (2, -12.7, 1.5, 0))): B("helm", (-w, y - h * .5, -w), (w, y + h * .6, w * .98), "sand" if k % 2 == 0 else "ermine", (("z", r),)); 
    B("helm", (-4.4, -7, 3.9), (4.4, -.6, 4.6), "sand"); S("helm", (4, -7, .4), (4.5, -1.6, 4.2), "sand"); L("helm", [(3.4, -6.4, 4.4), (4.6, -1, 5.8), (3.6, 4.4, 5.6), (5, 9.6, 6.6)], [2.4, 2.6, 1.8], ["ermine", "sand", "mist"], .35)
    for x in (-1, 1): L("crest", [(x * 4.8, -7.6, -5), (0, -10, -5.4)], [1.6], ["ermine"], .5)
    B("crest", (-1.7, -10.4, -6.1), (1.7, -7.4, -5), "gold", (("z", 45),)); B("crest", (-1, -9.8, -6.6), (1, -8, -5.4), "gale", (("z", 45),)); plume(s, "crest", (0, -9.6, -5.2), 10, 2.8, 6, ("ermine", "ermine", "mist"), bend=9); plume(s, "crest", (-.6, -9.6, -4.9), 7.4, 2.2, -16, ("mist", "jade"), bend=-8); S("ears", (4.6, -2.6, -.4), (5, -.4, .4), "gold"); S("ears", (4.3, -.6, -.6), (5.3, .5, .6), "gale", (("x", 45),))
    # ---- bare chest, an open vest, cords
    B("chest", (-3.9, .8, -2.3), (3.9, 9.4, 2.3), "sand"); S("chest", (1.7, .5, -3), (4.5, 7.8, -2.1), "ermine", (("z", -5),), (3, 0, -2.5), trim="jade"); B("chest", (-4.5, .4, 1.95), (4.5, 8, 2.7), "ermine", trim="jade"); S("chest", (4, .7, -2.4), (4.5, 7.6, 2.4), "ermine", trim="jade")
    for k in range(3): S("chest", (2.4, 1.6 + k * 1.9, -3.3), (3.6, 2.2 + k * 1.9, -2.9), "jade")
    for k in range(4): x = math.sin(math.radians(-60 + k * 40)) * 2.2; B("chest", (x - .6, 2.4 + (1.5 - abs(k - 1.5)) * .9, -2.9), (x + .6, 3.6 + (1.5 - abs(k - 1.5)) * .9, -2.3), "gale" if k in (1, 2) else "gold", (("z", 45),))
    for k in range(4): B("chest", (-3.2 + k * 1.7, 1.4 + (k % 2) * 1.6, 2.6), (-1.9 + k * 1.7, 2.7 + (k % 2) * 1.6, 2.95), "jade" if k % 2 else "gold", (("z", 45),)); S("chest", (3.95, 2 + k * 1.4, -1.6 + (k % 2) * 1.6), (4.75, 2.8 + k * 1.4, -.8 + (k % 2) * 1.6), "gold", (("x", 45),))
    # ---- the scarf: twice round the neck, two ends far behind
    for k in range(2): B("chest", (-4.7 + k * .5, -1.9 + k * 1.3, -3.5 + k * .3), (4.7 - k * .5, -.1 + k * 1.3, 3.5 - k * .2), "jade" if k else "mist", (("z", 7 - k * 13),))
    for x, z, m, up in ((1, 0, ("mist",), 0), (-1, .8, ("jade",), 2.4)):
        for k in range(6): y = 1 + k * 1.1 - up + (k % 2) * .5; z = 3 + k * 3.4; xx = x * (2 + k * .55); B("chest", (xx - .3, y - 1.8 + k * .08, z), (xx + .3, y + 1.8 - k * .08, z + 3.7), m[0], (("x", (-1) ** k * 9),), trim="gold" if k == 5 else None); B("chest", (xx - .4, y - .35, z + .6), (xx + .4, y + .35, z + 2.6), "gale" if k == 5 else "gold", (("x", (-1) ** k * 9),)) if k % 2 else None
    # ---- a sash, wide trousers gathered at the calf
    for k in range(3): B("belt", (-4.6 + k * .1, 8.6 + k * .95, -2.8 + k * .05), (4.6 - k * .1, 9.8 + k * .95, 2.8), "jade" if k % 2 else "mist", (("z", -3 + k * 3),))
    B("belt", (1.2, 9, -3.5), (3.6, 11, -2.6), "jade", (("z", 45),)); B("belt", (1.2, 10.6, -3.4), (2.6, 18.6, -3), "mist", (("z", 5), ("x", -5)), (2, 10.6, -3.2), trim="jade"); B("belt", (2.6, 10.6, -3.3), (4, 16.2, -2.9), "jade", (("z", -7), ("x", -5)), (3, 10.6, -3.1), trim="gold"); stone(B, "belt", (-1.4, 9.8, -3.1), 1.2, "gale")
    for x, h in ((1.5, 18.6), (2.3, 18.4), (3, 16.2), (3.7, 16)): B("belt", (x - .25, h, -4 + (h > 17) * .2), (x + .25, h + 1.7, -3.5 + (h > 17) * .2), "gold")
    for k in range(4): B("belt", (-3.8 + k * .7, 11.2, -3.2), (-3.4 + k * .7, 13 - abs(k - 1.5) * .5, -2.8), "gold"); S("belt", (4.4, 9.4, -2 + k * 1.1), (5, 11.8 + (k % 2), -1.4 + k * 1.1), "mist" if k % 2 else "jade")
    for y, w in ((.4, .5), (2.4, .95), (4.4, 1.25), (6.4, .95)): B("greave_l", (-1.95 - w * .6, y, -2.1 - w), (2 + w, y + 2.15, 2.1 + w), "ermine" if y in (.4, 4.4) else "sand")
    ring(B, "greave_l", -2.1, 2.1, -2.2, 2.2, 8.4, .9, "gold", .1); B("greave_l", (-1.95, 9.2, -2.05), (1.95, 10.4, 2.05), "sand"); B("greave_l", (-2.3, 10.2, -3.2), (2.3, 12, 2.5), "jade", trim="gold"); L("greave_l", [(0, 11.4, -2.8), (0, 11.2, -5), (0, 9.4, -6.2), (0, 8.2, -5.2)], [2.4, 1.4, .8], ["jade", "jade", "gold"]); B("greave_l", (-.6, 7.4, -5.7), (.6, 8.6, -4.5), "gale", (("x", 45),))
    for k in range(3): plume(s, "greave_l", (2.2, 10.6 - k * .5, .8 + k * .5), 5.6 - k, 1.7, 66 - k * 24, ("ermine", "mist"), quill=False, bend=-5)          # a wing at the heel
    # ---- arms: a loose cap sleeve, bangles, wrapped hands
    B("pauldron_l", (-1.4, -2.9, -2.7), (3.9, -.2, 2.7), "ermine", (("z", 9),), trim="jade"); B("pauldron_l", (.2, -.6, -2.6), (4, 1.9, 2.6), "ermine", (("z", 13),), trim="gold")
    ring(B, "vambrace_l", -1.1, 3.1, -2.1, 2.1, 2.8, .9, "gold", .15); 
    for k in range(4): B("vambrace_l", (-1.2, 4.6 + k * .95, -2.25), (3.2, 5.6 + k * .95, 2.25), "ermine" if k % 2 else "mist", (("z", (-1) ** k * 6),))
    B("vambrace_l", (-1.4, 8.1, -2.4), (3.4, 8.8, 2.4), "gold"); L("vambrace_l", [(3.2, 6, .6), (5.4, 7, 2.6), (6, 9.6, 5)], [1.6, 1.2], ["mist", "jade"], .3); B("gauntlet_l", (-1.15, 8.7, -2.2), (3.15, 10.3, 2.2), "ermine")
    for k in range(4): B("gauntlet_l", (1.2, 10.1, -2.2 + k * 1.14), (2.9, 11.4, -1.2 + k * 1.14), "sand")
    mirror(s)


SLEEVE = "sand"
HELD = 1.8, 2


def weapon(s):
    """The swift sabre: one slim curved blade with two thinner ones like the lines a fast hand leaves behind it, a feathered guard, a silk tail."""
    B, L = s.box, s.limb; pts = [(0, -4), (-.8, -9), (-.8, -14.4), (.4, -19.4), (2.6, -23.8), (5.8, -27.4)]
    for i, w in enumerate((3.4, 3.7, 3.6, 3, 1.7)):
        (xa, ya), (xb, yb) = pts[i:i + 2]; L("weapon", [(xa, ya, 0), (xb, yb, 0)], [w], ["claw"], .22); L("weapon", [(xa + w * .26, ya, 0), (xb + w * .26, yb, 0)], [w * .46], ["jade"], .8); L("weapon", [(xa - w * .06, ya, 0), (xb - w * .06, yb, 0)], [w * .13], ["gale"], 3.6)
    B("weapon", (-1.6, -5, -1.3), (1.6, -3, 1.3), "gold"); B("weapon", (-.9, -4.9, -1.7), (.9, -3.1, 1.7), "gale", (("z", 45),)); L("weapon", [(-1.4, -4, 0), (-3.6, -2, 0), (-3.4, 2, 0), (-1, 5, 0)], [1.2, 1, .8], ["gold"], .8)
    for k in range(2): L("weapon", [(1.2, -4 + k * .9, 0), (3.6, -4.9 + k * 1.3, 0), (5.2 - k, -6.6 + k * 1.6, 0)], [1.3 - k * .3, .8], ["ermine", "mist"], .5)
    grip(B, -2.8, 5, "ermine", "jade", .85, 1.6); B("weapon", (-1.2, 5.2, -1.2), (1.2, 6.8, 1.2), "gold"); L("weapon", [(0, 6.6, 0), (1.2, 8.6, 0), (.2, 10.6, 0)], [1.3, .9], ["mist", "jade"], .3)
