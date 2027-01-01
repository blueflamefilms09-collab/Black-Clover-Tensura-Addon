"""Furfur's second look: the violet and silver of the game's own set, and from his picture in Magi the dark beast: a stag's antlers, bat wings, black fur, a tail."""
import math
from djinn_blocky_parts import foot, frame, hand, locks, mirror, ring, stone


def build(s):
    B, Z = s.box, s.bolt
    frame(B, "dread", "silver"); locks(s, "raven", 12, wide=4.4, tip="violet")
    B("crest", (-4.6, -7.7, -4.75), (4.6, -6.5, -4.2), "silver"); stone(B, "crest", (0, -7.3, -4.8), 1.8, "knell", "violet")
    for x in (-1, 1):
        for k in range(2): B("crest", (min(x * (1.7 + k * 1.4), x * (3 + k * 1.4)), -6.7, -4.6), (max(x * (1.7 + k * 1.4), x * (3 + k * 1.4)), -5.3 + k * 1.6, -4.15), "raven")
        s.limb("ears", [(x * 4.4, -5, 0), (x * 6.6, -6.2, .9), (x * 8.6, -6.8, 2)], [2.2, 1.2], ["dread", "violet"], .5); B("ears", (min(x * 4.4, x * 5.6), -3.6, -1.6), (max(x * 4.4, x * 5.6), -2.2, -.4), "silver")
        s.limb("helm", [(x * 4.1, -1.6, -3.4), (x * 5.2, .2, -4.4), (x * 5, 1.6, -5.4)], [1.3, .8], ["bone"])                                    # tusks along the jaw
    # ---- the antlers
    s.limb("horn_l", [(2.6, -8.2, -1), (4.2, -11, -.6), (4.8, -14.4, 0), (4.4, -18, .4), (5.2, -21.4, .2)], [2, 1.7, 1.4, 1], ["bone"])
    for p, w in (([(4.3, -11.4, -.6), (6.8, -13, -1.6), (8.2, -15.6, -2)], 1.2), ([(4.8, -14.8, 0), (7.6, -17, .4), (8.4, -20, .4)], 1.1), ([(4.5, -17.4, .4), (2.6, -20, .2)], .9)): s.limb("horn_l", p, [w, w * .7], ["bone"])
    B("horn_l", (1.7, -10, -2), (4.4, -8.6, .8), "silver", (("z", 24),)); B("horn_l", (3.5, -13.4, -1), (5.7, -12.6, 1), "silver", (("z", 8),))
    # ---- body
    for x in (-1, 1):
        a, b = sorted((x * .1, x * 4.4)); B("chest", (a, .8, -2.9), (b, 5.6, -1.95), "violet", (("y", x * 6),), (0, 3, -2.4), trim="silver")
        a, b = sorted((x * .2, x * 3.8))
        for k in range(2): B("chest", (a, 5.9 + k * 1.8, -2.5), (b, 7.5 + k * 1.8, -1.95), "dread")
        a, b = sorted((x * 3.95, x * 4.35)); B("chest", (a, 1, -2.2), (b, 9, 2.2), "dread")
        for k in range(3): B("chest", (min(x * (k * 1.6), x * (k * 1.6 + 2)), -1 + (2 - k) * .5, -3.3 + k * .3), (max(x * (k * 1.6), x * (k * 1.6 + 2)), 1 + (2 - k) * .5, -2.3), "raven", (("z", x * (6 + k * 8)),)); B("chest", (min(x * (.5 + k * 1.3), x * (1.2 + k * 1.3)), 2 - k * .5, -3.5 + k * .2), (max(x * (.5 + k * 1.3), x * (1.2 + k * 1.3)), 3.7 - k * .6, -2.8), "bone")
        B("chest", (min(x * .4, x * 4.7), -1, 1.7), (max(x * .4, x * 4.7), 1.6, 3), "raven", (("z", x * 6),))
        for k in range(3): Z("chest", [(x * 1.3, 4.6 + k * 1.5), (x * 2.6, 5.2 + k * 1.5), (x * 3.8, 4.5 + k * 1.5)], -2.95 + k * .12, .35, "knell" if k == 1 else "silver")          # sound rings over the ribs
    B("chest", (-4.35, .4, 1.95), (4.35, 9.4, 2.55), "violet", trim="silver"); stone(B, "chest", (0, 5, -3), 1.5, "knell", "silver")
    B("belt", (-4.4, 9.2, -2.4), (4.4, 10.9, 2.4), "silver"); stone(B, "belt", (0, 10, -2.9), 1.5, "knell", "violet"); B("belt", (-1.3, 11.6, -2.9), (1.3, 18.8, -2.4), "white", trim="silver")
    for x in (-1, 1):
        for a, b, z0, z1, ln, r, m in ((1.4, 4.6, -3, -2.4, 8.4, (("x", -4), ("z", -x * 5)), "violet"), (4.3, 4.9, -2.6, 2.6, 8.8, (("z", -x * 8),), "violet"), (.05, 4.7, 2.4, 3, 9.4, (("x", 6), ("z", -x * 3)), "violet"), (2, 4.9, -3.4, -2.9, 4, (("x", -4), ("z", -x * 9)), "dread")):
            a, b = sorted((x * a, x * b)); B("belt", (a, 10.7, z0), (b, 10.7 + ln, z1), m, r, (x * 3, 11, 0), trim="silver")
        B("belt", (x * 3.2 - .8, 14.6, -4.4), (x * 3.2 + .8, 16.2, -3.3), "silver"); B("belt", (x * 3.2 - .4, 16, -4.1), (x * 3.2 + .4, 16.8, -3.6), "knell")              # bells
    # ---- arm and leg
    B("pauldron_l", (-1.3, -3.1, -2.7), (3.7, -.9, 2.7), "violet", (("z", 8),), (0, -2, 0), trim="silver"); B("pauldron_l", (.8, -1.2, -2.7), (4, 1.2, 2.7), "raven", (("z", 12),), (2, -1, 0)); B("pauldron_l", (1, .8, -2.5), (3.9, 2.6, 2.5), "raven", (("z", 14),), (2, 1, 0))
    for z, ln in ((-1.4, 3.6), (0, 5), (1.4, 3.6)): s.limb("pauldron_l", [(2.4, -2.8, z), (3.4, -2.8 - ln * .55, z), (3.2, -2.8 - ln, z * 1.2)], [1.2, .7], ["bone"])
    for y in (1.8, 3.6, 5.4): ring(B, "vambrace_l", -1.25, 3.25, -2.25, 2.25, y, 1.8, "dread", .45, "violet" if y > 5 else None)
    B("vambrace_l", (-1.7, 7, -2.7), (3.7, 7.9, 2.7), "silver"); B("vambrace_l", (3.5, 6.8, -.8), (4.2, 8.2, .8), "knell", (("x", 45),))
    for k in range(2): s.limb("vambrace_l", [(3.3, 6.4 - k * 2.2, 0), (5, 5 - k * 2.2, 0), (5.6, 3.2 - k * 2.2, 0)], [1.1, .6], ["bone"])
    hand(B, "dread", "bone", "dread", 1.2)
    for y, m in ((1.4, "violet"), (3.2, "violet"), (6.2, "dread"), (8, "dread")): ring(B, "greave_l", -2.15, 2.15, -2.2, 2.2, y, 1.8, m, .45 if m == "dread" else .05)
    B("greave_l", (-2.4, 5.2, -2.5), (2.4, 6.2, 2.5), "silver"); stone(B, "greave_l", (0, 5.7, -2.7), 1.1, "knell", "silver", .8); B("greave_l", (-2.65, 9.8, -2.75), (2.65, 10.6, 2.75), "silver"); foot(B, "dread", "bone", "dread", 1.2)
    # ---- bat wings: an arm, a claw at the wrist, skin between the fingers
    B("wing_in_l", (-.8, -1.2, -1.1), (11.4, 1, 1.1), "dread")
    for x in (.4, 5.2, 10): B("wing_in_l", (x - .4, -1.5, -1.4), (x + 1, 1.3, 1.4), "silver")
    s.sheet("wing_in_l", (.4, .8, 0), (11, 0, 0), (0, 10.4, 0), 11, 11, lambda i, j: None if j > 6.4 + i * .36 + 1.4 * abs(math.sin(i * .57)) else ("bat", 2 - (j < 2) + (j > 7) + ((i * 5 + j * 3) % 7 == 0)))
    s.limb("wing_out_l", [(0, -1, 0), (-.8, -3.4, 0), (.6, -5.6, 0)], [1.5, .9], ["bone"]); B("wing_out_l", (-1.2, -1.4, -1.4), (1.6, 1.6, 1.4), "silver")
    angs, lens = (0, 30, 60, 90), (15, 19, 22.5, 24)

    def skin(i, j):
        x, y = i + .5, j + .5; a, r = math.degrees(math.atan2(x, y)), math.hypot(x, y); k = min(2, int(a // 30)); f = (a - k * 30) / 30
        edge = (lens[k] * (1 - f) + lens[k + 1] * f) * (1 - .3 * math.sin(math.pi * f) ** .8)
        if r > edge: return None
        return ("bat", 0) if r > edge - 1.2 else ("bat", (3 if .3 < f < .7 else 2) - (r < 5) + ((i * 5 + j * 3) % 8 == 0) - ((i * 3 + j * 7) % 9 == 0))
    s.sheet("wing_out_l", (0, 0, 0), (25, 0, 0), (0, 16, 0), 25, 16, skin)
    for a, ln in zip(angs, lens):
        d = math.sin(math.radians(a)), math.cos(math.radians(a)); s.limb("wing_out_l", [(0, 0, 0), (d[0] * ln * .5, d[1] * ln * .5, 0), (d[0] * ln, d[1] * ln, 0), (d[0] * (ln + 2), d[1] * (ln + 2), 0)], [1.2, .9, .7], ["dread", "dread", "bone"])
    for p in ("wing_in", "wing_out"): s.mirror(p + "_l", p + "_r")
    B("tail_seg", (-1.1, -1.1, -.6), (1.1, 1.1, 6.2), "dread"); B("tail_seg", (-1.4, -1.4, 2.2), (1.4, 1.4, 3), "silver")
    B("tail_tip", (-1.7, -1.7, -1), (1.7, 1.7, 4), "raven"); B("tail_tip", (-2.5, -2.5, 3), (2.5, 2.5, 9), "raven"); B("tail_tip", (-1.5, -1.5, 8.6), (1.5, 1.5, 13), "violet"); B("tail_tip", (-.7, -.7, 12.6), (.7, .7, 15.6), "violet")
    mirror(s, "horn")


HELD = 1.4, 3


def weapon(s):
    """His curved sword: a dark blade with a silver edge that rings, a bat wing for a guard, a bell for a pommel."""
    B = s.box; pts = [(0, -4), (-.9, -9), (-1, -14.6), (0, -20), (1.9, -24.6), (4.4, -28)]
    for i, w in enumerate((3.4, 3.6, 3.5, 3, 1.7)):
        (xa, ya), (xb, yb) = pts[i:i + 2]; s.limb("weapon", [(xa, ya, 0), (xb, yb, 0)], [w], ["silver"], .24); s.limb("weapon", [(xa + w * .24, ya, 0), (xb + w * .2, yb, 0)], [w * .56], ["violet"], .7)
    for z in (-.95, .95): s.bolt("weapon", [(.8, -5), (-.1, -9), (-.1, -14.4), (.8, -19.4), (2.2, -23)], z, .42, "knell")
    for x in (-1, 1): s.limb("weapon", [(x * .8, -3, 0), (x * 4, -4.4, 0), (x * 5.4, -7.4, 0)], [2.2, 1.3], ["dread", "bone"], .7); B("weapon", (min(x * 1.6, x * 3.8), -3.6, -.5), (max(x * 1.6, x * 3.8), -.6, .5), "bat", (("z", x * 18),))
    B("weapon", (-1.7, -4.7, -1.4), (1.7, -1.3, 1.4), "silver", (("z", 45),)); B("weapon", (-1, -4, -1.9), (1, -2, 1.9), "knell", (("z", 45),))
    for k in range(5): B("weapon", (-.95, -1 + k * 1.7, -.95), (.95, .4 + k * 1.7, .95), "dread"); B("weapon", (-1.1, .3 + k * 1.7, -1.1), (1.1, .8 + k * 1.7, 1.1), "silver")
    B("weapon", (-1.3, 7.4, -1.3), (1.3, 8.6, 1.3), "silver"); B("weapon", (-1.8, 8.4, -1.8), (1.8, 10.6, 1.8), "silver"); B("weapon", (-.7, 10.4, -.7), (.7, 11.8, .7), "knell")
