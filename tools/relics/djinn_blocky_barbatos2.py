"""Barbatos' second look, after Magi: a great white mane down to the knees, a crown of spiky hair, a bare dark chest with silver bands, white fur at the hips, legs of green-silver metal with spikes at the knee and small wings at the ankles, one long whip of a tail.
Leaves are kept to his stones and hems, so that he stays the hunter of the green wood."""
from djinn_blocky_focalor import plume
from djinn_blocky_parts import foot, hand, locks, mirror, ring, stone


def build(s):
    B, L, P = s.box, s.limb, s.spire
    for a, b in (((-4.35, -8.6, -4.35), (4.35, -7.1, 4.4)), ((-4.35, -7.2, 4), (4.35, -.5, 4.6))): B("helm", a, b, "snow")
    for x in (-1, 1): B("helm", (min(x * 4, x * 4.5), -7.2, -1.8), (max(x * 4, x * 4.5), -.8, 4.2), "snow"); L("helm", [(x * 4.6, -4, -2), (x * 5.2, 1, -2.4), (x * 4.6, 5.4, -3)], [1.5, 1], ["snow"], .7)
    locks(s, "snow", 22, wide=5, tip="ice", n=7)
    for k in range(9): x = -4 + k; P("helm", (x, -8, -1.6 + (k % 3) * 2), 5.6 - abs(x) * .5, 2.4, x * 14, ("snow", "snow", "ice"), bend=(x > 0) * 7 - (x < 0) * 7, n=3)
    for y in (0, 3.6, 7.6): 
        for x in (-1, 1): L("helm", [(x * 3.6, y - 1, 5.6), (x * 6.2, y + 1.6, 6.6), (x * 7.2, y + 4.4, 7)], [2, 1.2], ["snow", "ice"], .5)
    for k in range(-2, 3): B("crest", (k * 1.7 - .8, -8.2, -4.9), (k * 1.7 + .8, -5.6 + abs(k) * .4 - (k == 0) * .9, -4.2), "snow", (("z", k * -9),))
    B("crest", (-4.6, -7.4, -5), (4.6, -6.7, -4.4), "chrome"); stone(B, "crest", (0, -7.3, -5), 1.2, "life", "chrome")
    for x in (-1, 1): L("ears", [(x * 4.4, -4.4, 0), (x * 6.8, -5.6, .8), (x * 9, -7.4, 1.8)], [2, 1.2], ["ram", "chrome"], .45)
    # ---- body: bare and dark, silver straps
    for x in (-1, 1):
        for y, h, w in ((1.2, 3.8, 4.2), (5.4, 1.4, 3.7), (7, 1.4, 3.6), (8.5, 1, 3.4)): a, b = sorted((x * .15, x * w)); B("chest", (a, y, -2.55), (b, y + h, -2), "ram")
        a, b = sorted((x * 4, x * 4.35)); B("chest", (a, 1, -2.2), (b, 9, 2.2), "ram"); s.bolt("chest", [(x * 4, .6), (x * 1.6, 3), (0, 3.6)], -2.9, .6, "chrome")
        for k in range(3): B("chest", (min(x * k * 1.5, x * (k * 1.5 + 2)), -1.1, 1.8), (max(x * k * 1.5, x * (k * 1.5 + 2)), 1.6 - k * .3, 3.3), "snow", (("z", x * k * 8),))
    B("chest", (-4.35, .6, 1.95), (4.35, 9.4, 2.5), "ram"); stone(B, "chest", (0, 3.6, -3), 1.2, "life", "chrome")
    B("belt", (-4.4, 9.2, -2.4), (4.4, 10.8, 2.4), "chrome"); stone(B, "belt", (0, 10, -2.9), 1.5, "life", "chrome")
    for row, (y, ln) in enumerate(((10.4, 5.6), (11.8, 7))):                       # shaggy fur
        for k in range(7): x = -4 + k * 1.33; B("belt", (x - .85, y, -3.3 + row * .35), (x + .85, y + ln - (k * 5 % 3) * .9 - (k == 3) * 1.5, -2.7 + row * .35), "snow", (("x", -4), ("z", -x * 2.2)), (x, y, -3)); B("belt", (x - .85, y, 2.6 - row * .1), (x + .85, y + ln + 1.6 - (k * 4 % 3) * .9, 3.2 - row * .1), "snow", (("x", 5), ("z", -x * 2)), (x, y, 3))
        for x in (-1, 1):
            for k in range(3): z = -1.7 + k * 1.7; B("belt", (min(x * 4.4, x * 5), y, z - .95), (max(x * 4.4, x * 5), y + ln - k % 2, z + .95), "snow", (("z", -x * 9),), (x * 4.6, y, z))
    # ---- arms: bands of silver on bare skin
    B("pauldron_l", (-1.2, -2.5, -2.3), (3.3, -1, 2.3), "ram"); B("pauldron_l", (.2, -.9, -2.4), (3.5, .8, 2.4), "chrome", trim="silver")
    for z in (-1.4, .2, 1.8): L("pauldron_l", [(2.8, -.4, z), (4.8, -2, z), (5.4, -4.2, z)], [1.1, .7], ["chrome", "silver"])
    for y, m in ((1.6, "ram"), (3.4, "ram"), (5.2, "chrome"), (6.6, "chrome")): ring(B, "vambrace_l", -1.15, 3.15, -2.15, 2.15, y, 1.6, m, .1 if m == "ram" else .35, None if m == "ram" else "silver")
    stone(B, "vambrace_l", (1, 6.4, -2.7), .9, "life", "silver", .8); L("vambrace_l", [(3.4, 7.4, 0), (5.4, 5.6, .4), (6, 3, .6)], [1.2, .7], ["chrome", "silver"]); hand(B, "ram", "silver", "chrome", .8)
    # ---- legs: a beast's in metal, a horn on the knee, wings at the ankle
    for y, w in ((1.2, .5), (3, .35), (6.6, .1), (8.4, 0)): ring(B, "greave_l", -2.1 - w, 2.1 + w, -2.15 - w, 2.15 + w, y, 1.8, "chrome", .3, "silver")
    B("greave_l", (-1.6, 4.2, -3.6), (1.6, 7, -2.4), "silver", trim="chrome"); L("greave_l", [(0, 5.4, -3.2), (0, 3.4, -4.8), (0, .8, -5)], [1.8, 1.1], ["silver", "claw"]); stone(B, "greave_l", (0, 6, -3.8), .9, "life", "chrome", .7)
    for k in range(4): plume(s, "greave_l", (2.3, 9.8 - k * .5, .4 + k * .5), 6.6 - k * .9, 1.9, 74 - k * 22, ("snow", "snow", "ice"), quill=False, bend=-6)
    foot(B, "chrome", "claw", "silver", 1.2)
    B("tail_seg", (-.8, -.8, -.6), (.8, .8, 6.2), "snow"); B("tail_seg", (-1, -1, 2), (1, 1, 2.8), "chrome")
    B("tail_tip", (-1.2, -1.2, -1), (1.2, 1.2, 7), "snow"); B("tail_tip", (-1.9, -1.9, 5), (1.9, 1.9, 10), "snow"); B("tail_tip", (-1.1, -1.1, 9.6), (1.1, 1.1, 15), "ice")
    mirror(s)


HELD = 1.9, 0


def weapon(s):
    """His bow: each limb is the long silver blade of his spear from Magi, bound in green metal, strung with light."""
    B, L = s.box, s.limb
    for q in (-1, 1):
        L("weapon", [(0, q * 2.6, 0), (-1.8, q * 6, 0), (-1.4, q * 10, 0), (1.2, q * 14.4, 0), (4.6, q * 17.6, 0)], [2.4, 2.3, 1.9, 1.1], ["chrome", "silver", "silver", "claw"], .5)
        L("weapon", [(-1.2, q * 5, 0), (-1.9, q * 9, 0), (.6, q * 14, 0)], [.8, .6], ["life"], 1.3)
        s.spire("weapon", (-1.8, q * 5.4, 0), 6, 1.7, -q * 32 if q > 0 else 180 + 32, ("chrome", "silver", "claw"), bend=0, n=3) if q < 0 else L("weapon", [(-1.8, 5.4, 0), (-4.2, 8, 0), (-5, 11, 0)], [1.6, .9], ["chrome", "claw"], .5)
        B("weapon", (-1.5, q * 3.6 - .6, -1.2), (1.3, q * 3.6 + .6, 1.2), "silver"); B("weapon", (3.9, min(q * .1, q * 17.2), -.12), (4.2, max(q * .1, q * 17.2), .12), "life")
        plume(s, "weapon", (-.6, q * 3.2, .8), 4, 1.5, -90 - q * 34, ("snow", "ice"), quill=False, bend=0)
        for k in range(3): B("weapon", (-2.5 + k * .35, q * (6.4 + k * 2.6) - .45, -.9), (-.4 + k * .35, q * (6.4 + k * 2.6) + .45, .9), "chrome", trim="gold")
        for x, y, a in ((-2.6, 7.6, 60), (-2.4, 10.6, 74), (-.6, 14.4, 96)): plume(s, "weapon", (x, q * y, 0), 3.4, 1.7, -a if q < 0 else a - 180, ("moss", "leaf"), bend=0)
    B("weapon", (-1.1, -3, -1), (1.1, 3, 1), "moss", trim="gold"); B("weapon", (-1.4, -1.7, -1.3), (1.4, 1.7, 1.3), "ram", trim="chrome"); B("weapon", (-1.9, -.9, -.7), (-.8, .9, .7), "life", (("z", 45),))
