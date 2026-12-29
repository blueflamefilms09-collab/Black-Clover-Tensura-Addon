"""Crocell's second look: the ice of the game's own set, and from his picture in Magi the striped beast: a pale mane, one great horn on the brow, a tiger's arms and paws, a gold wheel on the belt. Nothing on his back."""
import math
from djinn_blocky_parts import foot, frame, hand, locks, mirror, ring, stone


def crystal(s, piece, at, ln, w, ang, axis="z", r=()):
    s.spire(piece, at, ln, w, ang, ("steel", "ice", "ice"), axis, 3, 3)


def build(s):
    B, Z = s.box, s.bolt
    frame(B, "steel", "silver"); locks(s, "mane", 13, wide=4.6, tip="pearl")
    B("crest", (-4.6, -7.6, -4.75), (4.6, -6.5, -4.2), "gold"); stone(B, "crest", (0, -7.2, -4.8), 1.6, "aqua")
    s.limb("crest", [(0, -8, -4.6), (0, -11, -6.2), (0, -14.4, -7), (0, -17.6, -7), (0, -20, -6.4)], [2.4, 1.9, 1.3, .7], ["steel", "ice", "ice", "aqua"])
    for k in range(2): B("crest", (-1.35 + k * .3, -10.2 - k * 2.6, -6.9 - k * .6), (1.35 - k * .3, -9.4 - k * 2.6, -4.3 - k * .9), "gold", (("x", -20),))
    for x in (-1, 1):
        for k in range(4): y = -8.2 + k * 2.1; ln = (3.4, 3, 2.6, 2.2)[k]; B("helm", (min(x * 4.1, x * (4.1 + ln)), y, -3.4 + k * .3), (max(x * 4.1, x * (4.1 + ln)), y + 1.9, .6 + k * .5), "mane", (("z", x * (-34 + k * 26)), ("y", x * 20)), (x * 4.2, y + 1, -1))      # the mane stands off his cheeks
        B("ears", (min(x * 2.6, x * 4.8), -11.4, -1.6), (max(x * 2.6, x * 4.8), -8.4, .4), "pelt", (("z", x * 16),)); B("ears", (min(x * 3.1, x * 4.3), -10.8, -2), (max(x * 3.1, x * 4.3), -8.6, -1.4), "steel", (("z", x * 16),))
        for k in range(2): B("crest", (min(x * (1.4 + k * 1.5), x * (2.7 + k * 1.5)), -6.7, -4.6), (max(x * (1.4 + k * 1.5), x * (2.7 + k * 1.5)), -5.4 + k * 1.2, -4.15), "mane")
        B("helm", (min(x * 2.2, x * 3), .1, -4.7), (max(x * 2.2, x * 3), 2.1, -3.9), "ice")                                                       # fangs at the chin
    B("helm", (-3.6, -.7, -4.6), (3.6, .5, -3.9), "gold")
    # ---- body
    for x in (-1, 1):
        a, b = sorted((x * .1, x * 4.4)); B("chest", (a, .8, -2.9), (b, 5.6, -1.95), "steel", (("y", x * 6),), (0, 3, -2.4), trim="silver")
        a, b = sorted((x * .2, x * 3.8))
        for k in range(2): B("chest", (a, 5.9 + k * 1.8, -2.5), (b, 7.5 + k * 1.8, -1.95), "pelt")
        a, b = sorted((x * 3.95, x * 4.35)); B("chest", (a, 1, -2.2), (b, 9, 2.2), "pelt")
        for k in range(3): B("chest", (min(x * (k * 1.6), x * (k * 1.6 + 2)), -1 + (2 - k) * .5, -3.3 + k * .3), (max(x * (k * 1.6), x * (k * 1.6 + 2)), 1.2 + (2 - k) * .6, -2.3), "mane", (("z", x * (6 + k * 8)),)); crystal(s, "chest", (x * (.9 + k * 1.2), 2.4 - k * .5, -3.1), 2.4 - k * .4, 1, 180 - x * 14)
        B("chest", (min(x * .4, x * 4.7), -1, 1.7), (max(x * .4, x * 4.7), 1.6, 3.1), "mane", (("z", x * 6),))
    B("chest", (-4.35, .4, 1.95), (4.35, 9.4, 2.55), "steel", trim="silver"); stone(B, "chest", (0, 4.6, -3), 1.3, "aqua", "silver")
    B("belt", (-4.4, 9.2, -2.4), (4.4, 10.9, 2.4), "gold")
    for k in range(4): B("belt", (-1.9, 9.5, -3.2 + k * .02), (1.9, 10.7, -2.5), "gold", (("z", k * 45),), (0, 10.1, -2.8))
    stone(B, "belt", (0, 10.1, -3.2), .9, "aqua", "steel", .9); B("belt", (-1.2, 11.8, -2.9), (1.2, 18.6, -2.4), "steel", trim="silver")
    for x in (-1, 1):
        for a, b, z0, z1, ln, r, m in ((1.4, 4.6, -3, -2.4, 8, (("x", -4), ("z", -x * 5)), "pelt"), (4.3, 4.9, -2.6, 2.6, 8.4, (("z", -x * 8),), "pelt"), (.05, 4.7, 2.4, 3, 9, (("x", 6), ("z", -x * 3)), "pelt"), (2, 4.9, -3.4, -2.9, 3.8, (("x", -4), ("z", -x * 9)), "ice")):
            a, b = sorted((x * a, x * b)); B("belt", (a, 10.7, z0), (b, 10.7 + ln, z1), m, r, (x * 3, 11, 0), trim="steel" if m == "pelt" else None)
    # ---- arm: crystals on the shoulder, striped fur in steps, a paw with claws of ice
    B("pauldron_l", (-1.3, -3.1, -2.7), (3.7, -.9, 2.7), "steel", (("z", 8),), (0, -2, 0), trim="silver"); B("pauldron_l", (.8, -1.2, -2.7), (4, 1.4, 2.7), "mane", (("z", 12),), (2, -1, 0))
    for z, ln, a in ((-1.5, 4.4, 26), (0, 6.4, 18), (1.5, 4.4, 30)): crystal(s, "pauldron_l", (2.2, -2.8, z), ln, 1.7, a)
    for y in (1.8, 3.6, 5.4): ring(B, "vambrace_l", -1.25, 3.25, -2.25, 2.25, y, 1.8, "pelt", .45)
    B("vambrace_l", (-1.7, 7, -2.7), (3.7, 7.9, 2.7), "gold")
    for k in range(3): crystal(s, "vambrace_l", (3.4, 6.8 - k * 1.8, 0), 3.4 - k * .6, 1.2, 48)
    hand(B, "pelt", "ice", "pelt", 1.1)
    # ---- leg
    for y, m in ((1.4, "steel"), (3.2, "steel"), (6.2, "pelt"), (8, "pelt")): ring(B, "greave_l", -2.15, 2.15, -2.2, 2.2, y, 1.8, m, .5 if m == "pelt" else .05)
    B("greave_l", (-2.4, 5.2, -2.5), (2.4, 6.2, 2.5), "gold"); crystal(s, "greave_l", (0, 6.4, -2.6), 3.4, 1.8, 0); B("greave_l", (-2.65, 9.8, -2.75), (2.65, 10.6, 2.75), "gold"); foot(B, "pelt", "ice", "pelt", 1.1)
    mirror(s)


HELD = 1.75, 3


def weapon(s):
    """His curved sword of ice: a clear blade with a dark back and frost teeth, a gold wheel for a guard."""
    B = s.box; pts = [(0, -4), (-.8, -10), (-.9, -17), (-.1, -23.5), (1.6, -29), (3.8, -33.4)]
    for i, w in enumerate((3.4, 3.5, 3.4, 2.9, 1.7)):
        (xa, ya), (xb, yb) = pts[i:i + 2]; s.limb("weapon", [(xa, ya, 0), (xb, yb, 0)], [w], ["ice"], .26); s.limb("weapon", [(xa + w * .3, ya, 0), (xb + w * .25, yb, 0)], [w * .42], ["steel"], 1.0)
    for z in (-.55, .55): s.bolt("weapon", [(-.6, -5), (-1.4, -10), (-1.5, -17), (-.7, -23), (.8, -27.6)], z, .4, "aqua")
    for k in range(3): B("weapon", (.9 - k * .2, -9 - k * 4.4, -.5), (3.4 - k * .3, -7.8 - k * 4.4, .5), "ice", (("z", -38),))
    for k in range(4): B("weapon", (-2.7, -4.1, -.95 + k * .02), (2.7, -2.3, .95 - k * .02), "gold", (("z", k * 45),), (0, -3.2, 0))
    B("weapon", (-1.1, -4.3, -1.5), (1.1, -2.1, 1.5), "aqua", (("z", 45),))
    for k in range(5): B("weapon", (-.95, -.4 + k * 1.7, -.95), (.95, 1 + k * 1.7, .95), "steel"); B("weapon", (-1.1, .9 + k * 1.7, -1.1), (1.1, 1.4 + k * 1.7, 1.1), "silver")
    B("weapon", (-1.4, 8, -1.4), (1.4, 10, 1.4), "gold"); s.spire("weapon", (0, 9.8, 0), 4, 1.8, 180, ("ice", "aqua"), bend=0, n=2)
