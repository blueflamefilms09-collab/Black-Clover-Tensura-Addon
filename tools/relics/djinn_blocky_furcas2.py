"""Furcas' second look, his own (not in Magi): the old knight of the winter wind. A plain helm with a nose guard and small icicles on its rim, white brows and a very long white beard, plate gone pale with frost, a grey cloak in rags, icicles hanging from every edge. The one Djinn who looks old. No wings, no ring, no tail."""
from djinn_blocky_parts import *


def ice(s, p, xs, y, z, ln=2.6, w=.9):
    for k, x in enumerate(xs): h = ln * (.6 + .4 * ((k * 7) % 3) / 2); s.box(p, (x - w / 2, y, z - w / 2), (x + w / 2, y + h * .6, z + w / 2), "frost"); s.box(p, (x - w * .28, y + h * .55, z - w * .28), (x + w * .28, y + h, z + w * .28), "gale", glow=True)


def build(s):
    B, L, P = s.box, s.limb, s.spire; S = pair(B)
    B("helm", (-4.7, -8.8, -4.7), (4.7, -6.8, 4.7), "frost", trim="steel"); B("helm", (-4, -10.2, -4), (4, -8.6, 4), "steel"); B("helm", (-2.6, -11.4, -2.6), (2.6, -10, 2.6), "frost", trim="steel"); B("helm", (-.7, -13.6, -.7), (.7, -11, .7), "gale", (("y", 45),)); B("helm", (-4.6, -7, 4), (4.6, -.6, 4.8), "steel", trim="frost"); S("helm", (4, -7, -1), (4.7, -1, 4.4), "steel", trim="frost")
    B("crest", (-.6, -8.4, -5.3), (.6, -3.4, -4.5), "frost", trim="steel"); stone(B, "crest", (0, -8.2, -5.2), 1.3, "gale", "steel"); ice(s, "crest", (-3.6, -2.4, 2.4, 3.6), -6.8, -4.7, 1.5, .8); S("helm", (1, -6, -4.8), (3.8, -5.3, -4.2), "snow", (("z", -9),))
    # ---- the beard: from the cheekbones to the belt
    S("helm", (3, -3, -4.7), (4.7, 1.8, -2.6), "snow"); S("helm", (.4, -2.7, -4.9), (3.3, -1.9, -4.2), "snow", (("z", 14),)); B("helm", (-3.4, -.5, -4.9), (3.4, 2, -3.8), "snow")
    for x, ln, w in ((0, 9.6, 2), (-1.7, 8, 1.7), (1.7, 8.4, 1.7), (-3, 5.4, 1.3), (3, 5.8, 1.3)): L("helm", [(x, 1.4, -4.6), (x * .8, 1.4 + ln * .5, -5), (x * .45, 1.4 + ln, -4.8)], [w, w * .75], ["snow", "snow"], .5)
    B("helm", (-1.2, 6.4, -5.7), (1.2, 7.4, -4.3), "steel"); B("helm", (-.4, 10.4, -5.2), (.4, 12.2, -4.5), "gale"); locks(s, "snow", 9, wide=4.4, n=6)
    # ---- old plate
    torso(s, "frost", "steel", "night", side="steel"); S("chest", (.2, -1.6, -3.4), (4.9, .8, 3.3), "steel", (("z", 9),), (0, 0, 0), trim="frost")
    for k in range(4): S("chest", (.4, 2.4 + k * 1.5, -3.2), (4.4 - k * .2, 3.7 + k * 1.5, -2.5), "frost", (("z", 7),), (0, 3 + k * 1.5, -2.8))
    ice(s, "chest", (-3.6, -2.2, 2.2, 3.6), .8, -3.4, 2.4)
    # ---- the cloak, in rags
    cape(B, "dove", "night", "frost", 20, 7.4, 6, .4, 8, 3.2, 1.6); B("chest", (-5, -1.6, 2.2), (5, 1.6, 4.1), "pelt"); S("chest", (3.4, -1.7, -3.7), (5.3, 1.2, 2.8), "pelt", (("z", 9),))
    for x, y, ln in ((-5.6, 15.4, 4), (-3, 17.4, 5), (.6, 18, 4.4), (3.6, 16.6, 5.2), (6, 14.4, 4)): B("chest", (x - .8, y, 5.4), (x + .8, y + ln * .6, 5.9), "dove", (("x", 7), ("z", -x * 1.6))); B("chest", (x - .4, y + ln * .5, 5.45), (x + .4, y + ln, 5.85), "frost", (("x", 7), ("z", -x * 1.6)))
    # ---- hips
    skirt(s, "night", "steel", "dove", "frost", 8.4, "gale", "steel")
    for k in range(3): S("belt", (1.9 + k * .8, 10.8, -3.5 + k * .4), (4 + k * .7, 14.4 + k * .8, -2.9 + k * .4), "frost", (("z", -6 - k * 3), ("x", -5)), (3, 10.8, -3), trim="steel")
    ice(s, "belt", (-4.4, -3.2, -2, 2, 3.2, 4.4), 14.4, -3.8, 2.8)
    # ---- arms
    shoulder(B, "steel", "frost", 3, 1.5); ice(s, "pauldron_l", (1.6, 2.8, 4), 2.6, -2.7, 3); ice(s, "pauldron_l", (2.2, 3.6), 2.6, 2.7, 3.2); L("pauldron_l", [(2.4, -3, 0), (4, -5.4, .6), (4, -8, 1.6)], [2, 1.1], ["frost", "gale"])
    rows(B, "vambrace_l", (3, 4.7, 6.4), ("night", "steel", "frost"), .35, (None, "frost", "steel")); ice(s, "vambrace_l", (.2, 1.6), 7.9, 2.7, 2.6); stone(B, "vambrace_l", (1, 6.3, -2.9), .9, "gale", "steel", .7); hand(B, "steel", "frost", "frost", .6)
    rows(B, "greave_l", (1.4, 3.2, 6.6, 8.4), ("night", "steel", "frost", "steel"), .3, (None, "frost", "steel", "frost"), x=(-2.15, 2.15)); B("greave_l", (-2.5, 4.9, -2.9), (2.5, 6.7, 2.5), "steel", trim="frost"); stone(B, "greave_l", (0, 5.8, -3), 1, "gale", "steel", .8); ice(s, "greave_l", (-1.4, 1.4), 6.7, -2.8, 2)
    B("greave_l", (-2.4, 10.2, -3.6), (2.4, 12.1, 2.5), "steel", trim="frost"); B("greave_l", (-1.6, 10.9, -5), (1.6, 12.1, -3.5), "frost", trim="steel"); mirror(s)


SLEEVE = "night"
HELD = 2.0, 5


def weapon(s):
    """The winter halberd: an axe blade of clear ice in broken plates, a hook behind it, a spike above; frost has grown down the shaft."""
    B, L, P = s.box, s.limb, s.spire; shaft(B, -9, 15, ("steel", "night"), "frost", 7)
    B("weapon", (-1.5, -16.6, -1.5), (1.5, -8.8, 1.5), "steel", trim="frost")
    for k, (y, w) in enumerate(((-17.6, 5.2), (-15, 7), (-12.4, 7.4), (-9.8, 5.6))): B("weapon", (-w, y - 1.35, -.5), (-1, y + 1.35, .5), "frost", (("z", (k - 1.5) * -7),), (-1, y, 0)); B("weapon", (-w - 1.3, y - 1.25, -.2), (-w + .3, y + 1.25, .2), "claw", (("z", (k - 1.5) * -7),), (-1, y, 0)); B("weapon", (-w + 1, y - .35, -.7), (-2, y + .35, .7), "gale", (("z", (k - 1.5) * -7),), (-1, y, 0))
    L("weapon", [(1.2, -13.6, 0), (4.4, -13.8, 0), (5.8, -11.4, 0), (5.2, -9.2, 0)], [2.6, 1.9, 1], ["frost", "frost", "claw"], .5); B("weapon", (-1, -13.6, -1.9), (1, -11.6, 1.9), "gale", (("z", 45),))
    P("weapon", (0, -16.4, 0), 10.6, 2.6, 0, ("frost", "claw", "gale"), bend=0, n=4)
    for k, (x, z) in enumerate(((.8, .5), (-.7, .6), (.6, -.7), (-.8, -.5))): P("weapon", (x, -8.6 + k * .7, z), 3 + (k % 2), 1, 180 - x * 6, ("frost", "gale"), bend=0, n=2)
    s.spire("weapon", (0, 14.8, 0), 3.8, 1.7, 180, ("steel", "frost"), bend=0, n=2)
