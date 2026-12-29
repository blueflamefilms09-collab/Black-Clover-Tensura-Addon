"""Bifron's second look, his own (not in Magi): the one with two faces. A mask of silver on the back of his head looks the other way, forked horns like lightning, coils round the arms, two short storm rods standing on the shoulders with a spark between them. Violet plate, no wings."""
from djinn_blocky_parts import *

BOLT = ["....w", "...w.", "..ww.", ".www.", "...ww", "..ww.", ".ww..", ".w..."]


def build(s):
    B, L, Z = s.box, s.limb, s.bolt; S = pair(B)
    B("helm", (-4.4, -8.8, -4.4), (4.4, -7, 4.4), "violet", trim="silver"); S("helm", (4, -7.2, -3.4), (4.6, -.6, 4.2), "violet", trim="silver"); S("helm", (3.3, -3.2, -4.8), (4.7, .4, -2.6), "silver")
    B("crest", (-1, -10.4, -4.8), (1, -8.4, 4.8), "violet", trim="silver"); B("crest", (-4.6, -7.9, -5), (4.6, -6.8, -4.2), "silver"); stone(B, "crest", (0, -7.5, -5), 1.5, "volt", "silver")
    # ---- the second face
    B("helm", (-4.2, -7.2, 4.1), (4.2, .2, 4.8), "silver"); B("helm", (-3.4, .1, 4), (3.4, 1, 4.7), "silver"); B("helm", (-.6, -4.6, 4.7), (.6, -2, 5.5), "claw"); B("helm", (-4.3, -7, 4.7), (4.3, -5.6, 5.2), "violet", trim="silver")
    S("helm", (.9, -5.1, 4.7), (3.4, -3.8, 5), "jet", (("z", -8),)); S("helm", (1.4, -4.8, 4.8), (2.8, -4.1, 5.2), "volt", (("z", -8),)); B("helm", (-2, -1.2, 4.7), (2, -.6, 5), "jet"); S("helm", (2.4, -3.4, 4.7), (2.8, -.6, 5), "volt")
    # ---- horns: forked bolts of silver
    Z("horn_l", [(3.4, -8.4), (6.4, -10.4), (5.2, -12.6), (8.4, -15), (7.4, -17), (9.6, -20)], 0, 1.7, "violet"); Z("horn_l", [(3.6, -8.6), (6.5, -10.4), (5.3, -12.6), (8.5, -15), (7.5, -17), (9.7, -20.4)], -.8, .6, "volt"); Z("horn_l", [(5.4, -12.4), (3.6, -14.4), (4.4, -16.6)], 0, 1.1, "silver"); B("horn_l", (2.4, -9.6, -1.4), (4.6, -7.6, 1.4), "silver", (("z", 32),))
    # ---- body: plate that is split by a bolt
    torso(s, "violet", "silver", "sash", BOLT, "silver"); S("chest", (.2, -1.4, -3.2), (4.7, .8, 3.1), "violet", (("z", 8),), (0, 0, 0), trim="silver")
    Z("chest", [(2.4, .4), (.4, 3), (1.6, 4), (-1, 7), (.2, 7.8), (-1.6, 10)], -3.35, .8, "volt"); stone(B, "chest", (0, 1.4, -3.6), 1.3, "volt", "silver")
    skirt(s, "sash", "violet", "sash", "silver", 8.4, "volt", "silver")
    for k in range(3): S("belt", (2.4 + k * .9, 10.8, -3.6 + k * .5), (3.8 + k * .9, 14.6 + k * 1.4, -3 + k * .5), "violet", (("z", -7 - k * 4), ("x", -5)), (3, 10.8, -3), trim="silver")
    # ---- shoulders: a cap with a storm rod; coils down the arm
    shoulder(B, "violet", "silver", 2, 1.4); B("pauldron_l", (1.2, -5.2, -1.2), (3.6, -3, 1.2), "silver")
    for k in range(3): B("pauldron_l", (.9 + k * .15, -6.6 - k * 1.8, -1.5 + k * .15), (3.9 - k * .15, -5.7 - k * 1.8, 1.5 - k * .15), "violet"); B("pauldron_l", (1.9, -7 - k * 1.8, -.5), (2.9, -5 - k * 1.8, .5), "silver")
    B("pauldron_l", (1.5, -12.6, -.9), (3.3, -10.8, .9), "volt", (("y", 45),)); Z("pauldron_l", [(3.2, -11.6), (4.6, -10.4), (4, -9.2), (5.6, -7.4)], 0, .45, "volt")
    B("vambrace_l", (-1.1, 1.6, -2.1), (3.1, 8, 2.1), "sash")
    for k in range(4): B("vambrace_l", (-1.7, 2.4 + k * 1.45, -2.7), (3.7, 3.2 + k * 1.45, 2.7), "silver" if k % 2 else "violet", (("z", 7),)); B("vambrace_l", (-1.35, 3.15 + k * 1.45, -2.35), (3.35, 3.5 + k * 1.45, 2.35), "volt")
    hand(B, "violet", "silver", "sash", 1.1)
    rows(B, "greave_l", (1.4, 3.2, 6.6, 8.3), ("sash", "violet", "violet", "violet"), .3, ("silver",), x=(-2.15, 2.15)); B("greave_l", (-2.4, 4.9, -2.9), (2.4, 6.7, 2.5), "silver"); stone(B, "greave_l", (0, 5.8, -3), 1.1, "volt", "violet", .8); Z("greave_l", [(2.6, 9.6), (4, 8), (3, 7), (4.8, 4.6)], 0, .7, "silver"); foot(B, "violet", "silver", "sash", 1.1); mirror(s, "horn")
    B("tail_seg", (-.8, -.8, -.6), (.8, .8, 6.2), "violet"); B("tail_seg", (-1.2, -1.2, 2.2), (1.2, 1.2, 3.2), "silver"); B("tail_tip", (-1.4, -1.4, -1), (1.4, 1.4, 5), "silver"); B("tail_tip", (-2.4, -.5, 4), (2.4, .5, 9), "volt"); B("tail_tip", (-1.2, -.5, 8.6), (1.2, .5, 14), "volt")


SLEEVE = "sash"
HELD = 2.0, 2


def weapon(s):
    """The storm glaive: a blade at each end, one looking forward and one back, a bolt running through the shaft between them."""
    B, L = s.box, s.limb; shaft(B, -9.6, 12.6, ("violet", "sash"), "silver", 7)
    for q, y0, n in ((-1, -10, 1), (1, 13, .72)):
        pts = [(0, y0), (q * .9, y0 + q * 4 * n), (q * .4, y0 + q * 8.4 * n), (-q * 1.2, y0 + q * 12.6 * n), (-q * 3.8, y0 + q * 16 * n)]
        for i, w in enumerate((4 * n, 4.2 * n, 3.4 * n, 1.9 * n)): a, b = (*pts[i], 0), (*pts[i + 1], 0); L("weapon", [a, b], [w], ["silver"], .2); L("weapon", [(a[0] + q * w * .2, a[1], 0), (b[0] + q * w * .2, b[1], 0)], [w * .56], ["violet"], .6)
        for z in (-.95, .95): s.bolt("weapon", [(q * .4, y0 + q * n), (q * 1.6, y0 + q * 4 * n), (q * .2, y0 + q * 5.4 * n), (q * .8, y0 + q * 9 * n), (-q * .8, y0 + q * 12 * n)], z, .5, "volt")
        B("weapon", (-1.5, y0 - .9, -1.5), (1.5, y0 + .9, 1.5), "silver"); L("weapon", [(q * 1.2, y0, 0), (q * 3.8, y0 + q * .8, 0), (q * 4.6, y0 + q * 3.4, 0)], [1.5, .9], ["silver"], .7); B("weapon", (-1.1, y0 - 1.1, -1.8), (1.1, y0 + 1.1, 1.8), "volt", (("z", 45),))
