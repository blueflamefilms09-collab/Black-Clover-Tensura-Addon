"""Andromalius' second look, his own (not in Magi): the inquisitor who finds thieves by thunder. A deep pointed hood, a cloth over the brow with one open eye on it, a judge's coat with a stole, a great snake that lies round the shoulders and down the left arm (he holds one in the old books), small scales at the belt."""
import math
from djinn_blocky_parts import *


def build(s):
    B, L, P = s.box, s.limb, s.spire; S = pair(B)
    B("helm", (-4.8, -9, -5), (4.8, -7.4, 4.9), "inquis", trim="silver"); B("helm", (-4.2, -10.4, -4), (4.2, -8.8, 4.9), "inquis"); B("helm", (-3, -11.8, -2.4), (3, -10.2, 5), "inquis"); L("helm", [(0, -11, 2.8), (0, -12.4, 6), (0, -10.6, 9)], [4, 2.6], ["inquis", "inquis"]); B("helm", (-.6, -10.4, 8.4), (.6, -9.2, 9.6), "star", (("x", 45),))
    S("helm", (3.9, -7.6, -5), (4.9, .6, 4.8), "inquis", trim="silver"); B("helm", (-4.8, -7.6, 4), (4.8, 1, 4.9), "inquis", trim="silver"); S("helm", (3, -.6, -5), (4.8, 1.4, -3), "inquis", (("z", 10),))
    # ---- the seeing cloth
    B("crest", (-4.2, -7.6, -5), (4.2, -4.6, -4.3), "ermine", trim="silver"); B("crest", (-2.4, -7.2, -5.3), (2.4, -5.1, -4.9), "night"); B("crest", (-1.6, -7, -5.5), (1.6, -5.3, -5), "ermine"); B("crest", (-.8, -7, -5.8), (.8, -5.3, -5.2), "star"); B("crest", (-.25, -6.9, -6), (.25, -5.4, -5.5), "jet")
    for k in range(-1, 2): s.bolt("crest", [(k * 1.9, -7.8), (k * 2.5 + .3, -9.2), (k * 2.4 - .2, -9.9), (k * 3.2, -11.8)], -5.2, .45, "star")
    # ---- the coat, the stole
    torso(s, "inquis", "silver", "night", ["..w..", ".www.", "w.w.w", "..w..", ".www."], "inquis"); S("chest", (.3, -1.4, -3.2), (4.8, .9, 3.1), "inquis", (("z", 9),), (0, 0, 0), trim="silver"); S("chest", (1.4, 0, -3.5), (3, 11, -3), "ermine", trim="gold")
    for k in range(3): S("chest", (1.8, 2.6 + k * 2.6, -3.75), (2.6, 3.8 + k * 2.6, -3.4), "star" if k == 1 else "gold", (("z", 45),))
    for k in range(4): B("chest", (-.4, 1.4 + k * 2, -3.2), (.4, 2.2 + k * 2, -2.8), "silver")
    # ---- robe
    B("belt", (-4.5, 9.3, -2.6), (4.5, 10.8, 2.6), "night", trim="silver"); stone(B, "belt", (0, 10, -3.1), 1.3, "star", "silver")
    for x, z, ln, w, m in ((0, -2.9, 10.4, 1.4, "night"), (2.9, -3.1, 11, 1.7, "inquis"), (1.6, 2.9, 12, 1.7, "inquis"), (4, 2.7, 11.6, 1.2, "inquis")):
        for x in ((x, -x) if x else (0,)): B("belt", (x - w, 10.7, z - .3), (x + w, 10.7 + ln, z + .3), m, (("x", 5 if z > 0 else -4), ("z", -x * 1.7)), (x, 10.7, z), trim="silver")
    S("belt", (4.4, 10.7, -2.6), (5, 21.6, 2.8), "inquis", (("z", -7),), (4.4, 10.7, 0), trim="silver"); S("belt", (1.4, 10.8, -3.9), (3, 17, -3.5), "ermine", (("x", -4), ("z", -5)), (2.4, 10.7, -3.2), trim="gold")
    B("belt", (-6.6, 11.4, -3.9), (-2.4, 11.9, -3.5), "gold", (("z", -8),)); B("belt", (-4.7, 10, -3.9), (-4.3, 11.6, -3.5), "gold")                     # the scales of the judge
    for x, y in ((-6.3, 12), (-2.7, 11.6)): B("belt", (x - .15, y, -3.8), (x + .15, y + 2.4, -3.6), "gold"); B("belt", (x - 1.1, y + 2.4, -4.6), (x + 1.1, y + 3, -2.8), "gold"); B("belt", (x - .5, y + 1.7, -4.1), (x + .5, y + 2.5, -3.3), "star" if x < -4 else "boom")
    # ---- arms
    shoulder(B, "inquis", "silver", 2); B("vambrace_l", (-1.25, 1, -2.25), (3.25, 5.6, 2.25), "inquis"); rows(B, "vambrace_l", (4.6, 6.4), ("inquis", "night"), .5, ("silver",)); hand(B, "night", "silver", "inquis", .9)
    rows(B, "greave_l", (1.4, 3.2, 6.6, 8.4), ("night", "night", "inquis", "inquis"), .25, (None, None, "silver", "silver"), x=(-2.15, 2.15)); B("greave_l", (-2.4, 5, -2.8), (2.4, 6.6, 2.5), "silver"); stone(B, "greave_l", (0, 5.8, -3), 1, "star", "silver", .7); foot(B, "inquis", "silver", "night", .9); mirror(s)
    # ---- the snake: over both shoulders, its head risen beside his left cheek, the tail down the arm
    snake = [(-6, 3.4, -2.6), (-6.2, .2, 0), (-4.4, -1.4, 3.4), (0, -1.2, 4.6), (4.6, -1.8, 3.6), (6.6, -3, .6), (6.4, -5, -2.4), (5.8, -8, -4)]
    L("chest", snake, [1.6, 2.2, 2.6, 2.8, 2.7, 2.4, 2.1], ["scale", "deep"], .9)
    B("chest", (4.3, -10.4, -7.4), (7.3, -8, -3), "scale"); B("chest", (4.7, -10, -9), (6.9, -8.2, -7), "deep"); B("chest", (4.2, -9.9, -6.6), (4.7, -9.1, -5.7), "star"); B("chest", (6.9, -9.9, -6.6), (7.4, -9.1, -5.7), "star"); B("chest", (5.6, -8.7, -11), (6, -8.4, -8.8), "boom"); B("chest", (5, -8.4, -8.7), (5.4, -7.2, -8.3), "ermine"); B("chest", (6.2, -8.4, -8.7), (6.6, -7.2, -8.3), "ermine")
    L("vambrace_l", [(2, 1.4, -3), (4, 2.6, 0), (1.6, 3.8, 3), (-1.8, 5, .4), (1, 6.4, -3.1), (3.9, 7.6, -.6)], [1.9, 1.8, 1.6, 1.3, .9], ["scale", "deep"], .8)
    B("tail_seg", (-1.3, -1.3, -.6), (1.3, 1.3, 6.2), "scale"); B("tail_seg", (-1.5, -.4, .6), (1.5, .6, 4.8), "deep"); B("tail_tip", (-1.7, -1.7, -1), (1.7, 1.7, 6), "scale"); B("tail_tip", (-1.1, -1.1, 5.6), (1.1, 1.1, 11), "deep"); B("tail_tip", (-.6, -.6, 10.6), (.6, .6, 14), "star")


SLEEVE = "night"
HELD = 2.0, 5


def weapon(s):
    """The seeker spear: a narrow diamond of a head with an open eye in it, a snake wound up the shaft whose jaws hold the blade, a small balance under it."""
    B, L = s.box, s.limb; shaft(B, -9.6, 15, ("inquis", "night"), "silver", 7)
    for k, w in enumerate((2, 3.8, 4.4, 3.4, 2.2, 1)): B("weapon", (-w / 2, -14.4 - k * 2.5, -.4), (w / 2, -11.8 - k * 2.5, .4), "claw"); B("weapon", (-w * .27, -14.4 - k * 2.5, -.65), (w * .27, -11.8 - k * 2.5, .65), "inquis")
    B("weapon", (-1.2, -18.6, -.9), (1.2, -16.4, .9), "ermine", (("z", 45),)); B("weapon", (-.6, -18.1, -1.2), (.6, -16.9, 1.2), "star", (("z", 45),)); s.bolt("weapon", [(0, -20), (.5, -21.6), (-.4, -22.6), (.2, -25)], -.7, .4, "star"); s.bolt("weapon", [(0, -20), (.5, -21.6), (-.4, -22.6), (.2, -25)], .7, .4, "star")
    for k in range(9): a, b = math.radians(k * 95), math.radians(k * 95 + 95); L("weapon", [(math.cos(a) * 1.35, 9 - k * 2, math.sin(a) * 1.35), (math.cos(b) * 1.35, 7 - k * 2, math.sin(b) * 1.35)], [.7 + k * .08], ["scale" if k % 2 else "deep"])
    for x in (-1, 1): L("weapon", [(x * .8, -9, 0), (x * 1.9, -11, 0), (x * 1.5, -13.4, 0)], [1.7, 1.2], ["scale", "deep"], .9); B("weapon", (min(x * 1.4, x * 2.2), -11, -.8), (max(x * 1.4, x * 2.2), -10.1, .8), "star"); L("weapon", [(0, -7.4, 0), (x * 4.4, -8.2, 0)], [.7], ["gold"]); B("weapon", (x * 4.4 - .12, -8.2, -.12), (x * 4.4 + .12, -5.4, .12), "gold"); B("weapon", (x * 4.4 - 1.3, -5.6, -1.1), (x * 4.4 + 1.3, -4.9, 1.1), "gold")
    s.spire("weapon", (0, 14.8, 0), 3.6, 1.6, 180, ("silver", "claw"), bend=0, n=2)
