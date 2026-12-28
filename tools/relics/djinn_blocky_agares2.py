"""Agares' second look, after Magi: one half of him is a beast. A huge plum-black arm of horned plates and claws on his main side, a small plain arm on the other, wild dark hair with short horns, a white scarf over a bare chest, ochre cloth, a clawed tail,
and behind his head the ring with three flames: the only full ring any of them has. His tide (green) burns in the stones."""
import math
from djinn_blocky_parts import foot, frame, hand, locks, ring, skirt, stone


def build(s):
    B, L = s.box, s.limb
    frame(B, "plum", "gold"); locks(s, "raven", 9, wide=4.8, tip="plum", n=6)
    for k, (x, a, ln) in enumerate(((-3.6, -44, 3.6), (-1.8, -18, 4.6), (.4, 8, 4.4), (2.2, 26, 4.8), (3.8, 50, 3.4))): s.spire("helm", (x, -8.2, .4 + (k % 2) * 1.4), ln, 2.4, a, ("raven", "raven", "plum"), bend=6, n=3)
    for x in (-1, 1): B("crest", (min(x * .4, x * 3.9), -6.7, -4.65), (max(x * .4, x * 3.9), -5.2 + (x > 0) * .9, -4.15), "raven")
    B("crest", (-4.6, -7.7, -4.75), (4.6, -6.6, -4.2), "gold"); stone(B, "crest", (0, -7.2, -4.8), 1.3, "swamp")
    L("horn_l", [(3.2, -8, -1.4), (4.8, -10, -1.8), (4.8, -12.6, -2.4)], [1.7, 1.1], ["plum", "bone"])
    # ---- a bare chest under a white scarf, gold chains
    for x in (-1, 1):
        for y, h in ((1.2, 4.2), (5.7, 1.8), (7.7, 1.7)): a, b = sorted((x * .15, x * (4.2 if y < 5 else 3.7))); B("chest", (a, y, -2.5), (b, y + h, -2), "sash")
        a, b = sorted((x * 4, x * 4.35)); B("chest", (a, 1, -2.2), (b, 9, 2.2), "sash"); s.bolt("chest", [(x * 3.6, 1), (x * 2, 5), (0, 7.4)], -2.8, .5, "gold")
    for k in range(5): B("chest", (-4.4 + k * 1.5, .2 + k * 1.7, -3.1), (-1.9 + k * 1.5, 2.5 + k * 1.7, -2.5), "white", (("z", 42),))
    B("chest", (-4.6, -.9, -2.9), (4.6, .9, 2.9), "white", trim="gold"); B("chest", (-4.35, .8, 1.95), (4.35, 9.4, 2.5), "plum", trim="gold"); stone(B, "chest", (0, 1, -3.1), 1.2, "swamp")
    for x, ln in ((-2.4, 10), (2.6, 12)): L("chest", [(x, 0, 2.8), (x * 1.3, ln * .4, 4), (x * 1.1, ln * .75, 4.4), (x * 1.5, ln, 5.4)], [2.2, 1.9, 1.3], ["white"], .2)
    skirt(s, "ochre", "ochre", "plum", "gold", 9.2, "swamp", "gold"); s.bolt("belt", [(-3.8, 11), (-1.4, 13), (1.4, 13), (3.8, 11)], -3.2, .5, "gold")
    # ---- the small arm: bandages and gold
    B("pauldron_l", (-1.25, -2.6, -2.3), (3.3, -1.2, 2.3), "gold"); B("pauldron_l", (1, -1.2, -2.3), (3.4, .8, 2.3), "white", (("z", 6),))
    for y in (2.2, 3.9, 5.6): ring(B, "vambrace_l", -1.1, 3.1, -2.1, 2.1, y, 1.7, "white", .12)
    B("vambrace_l", (-1.5, 7.2, -2.5), (3.5, 8, 2.5), "gold"); hand(B, "sash", "bone", "sash", .5)
    # ---- the beast's arm: plates like a crab's, horns up the outside, a hand of hooks, a burning seal on the back of it
    for k, (w, y, h) in enumerate(((4.4, -5.6, 3.6), (5.2, -3.2, 3.8), (4.6, -.4, 3.2))): B("pauldron_r", (-w - .4, y, -w * .78), (1.6 - k * .3, y + h, w * .78), "plum", (("z", -10 - k * 4),), (-1, y + 2, 0), trim="dread")
    for z, k in ((-2.4, 0), (.2, 1), (2.6, 0)): L("pauldron_r", [(-3.4, -4.6 - k, z), (-5.4, -7.4 - k, z * 1.3), (-5, -10.6 - k * 1.6, z * 1.5)], [1.8, 1.1], ["plum", "bone"])
    for k, (w, y) in enumerate(((3, 1.6), (3.5, 3.9), (4.1, 6))):
        ring(B, "vambrace_r", -1 - w, w - 1.6, -w, w, y, 2.3, "plum", .4, "dread"); L("vambrace_r", [(-w - .8, y + 1.6, 0), (-w - 3.2, y + .2, 0), (-w - 4, y - 2.2, 0)], [1.4, .8], ["plum", "bone"])
    stone(B, "vambrace_r", (-1, 6.6, -4.6), 1.6, "swamp")
    ring(B, "gauntlet_r", -5.4, 2.4, -4, 4, 8.5, 3.4, "plum", .45, "dread")
    for k in range(4):
        z = -4 + k * 2.1; o = (-12, -4, 4, 12)[k]
        L("gauntlet_r", [(-3.8, 11.6, z + .8), (-5.2, 14, z + .8 - o * .07), (-4.4, 16.6, z + .8 - o * .12), (-2.4, 18.6, z + .8 - o * .14)], [1.9, 1.6, 1.1], ["plum", "bone", "bone"])
    L("gauntlet_r", [(1.6, 10.6, -3.2), (2.6, 13, -4), (1.2, 15.4, -4.2)], [1.8, 1.1], ["plum", "bone"])
    # ---- legs: ochre cloth, wrapped shins, black claws
    for y, m in ((1.4, "ochre"), (3.2, "ochre"), (6.4, "white"), (8.2, "white")): ring(B, "greave_l", -2.2, 2.2, -2.25, 2.25, y, 1.8, m, .3 if m == "ochre" else .1)
    B("greave_l", (-2.4, 5.2, -2.5), (2.4, 6.2, 2.5), "gold"); B("greave_l", (-2.4, 10, -2.6), (2.4, 10.7, 2.6), "gold"); foot(B, "plum", "bone", "plum", 1.1); s.mirror("greave_l", "greave_r"); s.mirror("horn_l", "horn_r")
    # ---- the ring behind his head and its three flames
    n = 18; r = 8.2; w = r * math.tan(math.pi / n) + .2
    for k in range(n): B("backdrop", (-w, -r - .7, -.5), (w, -r + .7, .5), "gold" if k % 3 else "plum", (("z", k * 360 / n),), (0, 0, 0))
    for a in (0, -78, 78):
        q = math.radians(a); at = (math.sin(q) * r, -math.cos(q) * r, 0); B("backdrop", (at[0] - 1.3, at[1] - 1.3, -1), (at[0] + 1.3, at[1] + 1.3, 1), "gold", (("z", 45 + a),))
        for d, ln, w2 in ((0, 6.4, 2.6), (-30, 4, 1.7), (30, 4, 1.7)): s.spire("backdrop", at, ln, w2, a * .45 + d, ("ember", "sun", "sun"), bend=8, n=4)
    s.pieces["backdrop"] = [(g, [(x, y - 3, z, *v) for x, y, z, *v in q]) for g, q in s.pieces["backdrop"]]
    # ---- the tail
    B("tail_seg", (-1.3, -1.3, -.6), (1.3, 1.3, 6.2), "plum"); B("tail_seg", (-1.7, -1.7, 2.4), (1.7, 1.7, 4.4), "plum"); B("tail_seg", (-.4, -3.2, 2.8), (.4, -1.4, 4), "bone", (("x", 24),))
    B("tail_tip", (-2, -2, -1), (2, 2, 4), "plum")
    for a, ln in ((0, 11), (-34, 8), (34, 8)): L("tail_tip", [(0, 0, 3), (math.sin(math.radians(a)) * ln * .6, 0, 3 + ln * .55), (math.sin(math.radians(a)) * ln * .7, 0, 3 + ln)], [2.4, 1.4], ["ember", "sun"], .6)


HELD = 1.9, 3


def weapon(s):
    """The king's sword: a straight pale blade with seven stones of the tide in it, a crocodile's jaw for a guard."""
    B = s.box; B("weapon", (-1.6, -29, -.4), (1.6, -4, .4), "silver"); B("weapon", (-.8, -28, -.65), (.8, -4, .65), "plum")
    for w, y in ((1.2, 31), (.7, 32.8)): B("weapon", (-w, -y, -.36), (w, -y + 2.2, .36), "silver")
    for k in range(7): B("weapon", (-.55, -8.4 - k * 3.1, -.95), (.55, -7.3 - k * 3.1, .95), "swamp", (("z", 45),))
    for x in (-1, 1):
        s.limb("weapon", [(x * .8, -3, 0), (x * 3.4, -4, 0), (x * 4.6, -6.6, 0), (x * 4.2, -9.6, 0)], [2.6, 2.1, 1.3], ["plum", "plum", "gold"], .75)
        for k in range(3): B("weapon", (min(x * (2.4 + k * .3), x * (3.3 + k * .3)), -8.6 + k * 1.6, -.3), (max(x * (2.4 + k * .3), x * (3.3 + k * .3)), -7.7 + k * 1.6, .3), "bone", (("z", 45),))
    B("weapon", (-1.7, -4.6, -1.5), (1.7, -1.2, 1.5), "gold", (("z", 45),)); B("weapon", (-1, -3.9, -2), (1, -1.9, 2), "swamp", (("z", 45),))
    for k in range(5): B("weapon", (-.95, -.8 + k * 1.7, -.95), (.95, .6 + k * 1.7, .95), "ochre"); B("weapon", (-1.1, .5 + k * 1.7, -1.1), (1.1, 1 + k * 1.7, 1.1), "plum")
    B("weapon", (-1.5, 7.8, -1.5), (1.5, 9.6, 1.5), "gold"); s.limb("weapon", [(0, 9.4, 0), (1.2, 11.2, 0), (.2, 13, 0)], [1.4, .8], ["bone"])
