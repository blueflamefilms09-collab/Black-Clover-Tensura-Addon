"""Dantalion's second look, after Magi: big ribbed golden horns that curl round the ears, very long mulberry hair, the white stone on the brow, a lilac hood round the neck, golden plates over white and black, and black ribbons that curl up behind the shoulders."""
from djinn_blocky_parts import foot, frame, hand, locks, mirror, ring, shoulder, skirt, stone, torso


def build(s):
    B, L = s.box, s.limb
    frame(B, "mulb", "gold"); locks(s, "mulb", 23, wide=4.8, tip="mulb", n=7)
    for k in range(5): x = -3.4 + k * 1.7; B("helm", (x - 1, -9.4 + abs(k - 2) * .3, -3.8), (x + 1, -8.3, 4), "mulb", (("z", (k - 2) * 7),))
    for x in (-1, 1): L("helm", [(x * 4.4, -6, -3), (x * 4.9, -1, -3.5), (x * 4.5, 5, -3.7), (x * 4.1, 11, -3.5)], [1.8, 1.7, 1.1], ["mulb"], .6)
    for k in range(5): x = -3.4 + k * 1.7; B("crest", (x - .85, -7.8, -4.9), (x + .85, -4.9 + (0, -.7, 1.1, -.4, -1)[k], -4.2), "mulb", (("z", (2 - k) * 5),))
    for d, m in ((1.5, "silver"), (.9, "lure")): B("crest", (-d * .55, -7.4 - d, -5.3 - (m == "lure") * .3), (d * .55, -7.4 + d, -4.7), m)
    P = [(4.2, -7.4, 0), (6.4, -8.8, .6), (8.4, -7.6, 1), (9, -4.8, .8), (7.9, -2.2, -.2), (6, -1.8, -1.6), (5.4, -3.4, -2.8)]     # a ram's curl, a dark groove between the ribs
    W = [3.2, 3.2, 2.9, 2.5, 2, 1.3]
    for i, w in enumerate(W):
        L("horn_l", P[i:i + 2], [w * .82], ["bark"])
        for t in (.02, .36, .7): L("horn_l", [tuple(a + (b - a) * q for a, b in zip(P[i], P[i + 1])) for q in (t, t + .24)], [w * (1.06 - t * .1)], ["gold"])
    torso(s, "white", "gold", "jet", side="gold"); stone(B, "chest", (0, 5.2, -3), 1.7, "lure")
    for k in range(3):                                                             # the soft hood, thrown back, knotted in front
        for x in (-1, 1): a, b = sorted((x * .1, x * (5.1 - k * .5))); B("chest", (a, -1.8 + k * 1.1, -3.6 + k * .25), (b, -.4 + k * 1.1, -2.4), "lilac", (("z", x * (14 - k * 4)),), (0, 0, -3)); B("chest", (a, -2 + k * 1.3, 2), (b, -.4 + k * 1.3, 4.2 - k * .4), "lilac", (("z", x * 8),), (0, 0, 3))
    for x in (-1, 1): B("chest", (min(x * 4.1, x * 5.2), -1.4, -3), (max(x * 4.1, x * 5.2), .7, 3), "lilac"); B("chest", (min(x * .2, x * 1.4), 1, -3.8), (max(x * .2, x * 1.4), 4.4, -3.2), "lilac", (("z", -x * 12),))
    B("chest", (-.8, .4, -4.1), (.8, 1.8, -3.2), "lilac")
    skirt(s, "white", "jet", "jet", "gold", 10, "lure", "gold")
    for x in (-1, 1): B("belt", (min(x * 1.3, x * 3), 11, -3.4), (max(x * 1.3, x * 3), 18.4, -3), "white", (("x", -5), ("z", -x * 7)), (x * 2, 11, -3), trim="gold")
    shoulder(B, "gold", "white", 3, 1.4)
    for y, m in ((2.6, "jet"), (4.3, "jet"), (6, "gold")): ring(B, "vambrace_l", -1.15, 3.15, -2.15, 2.15, y, 1.8, m, .15 if m == "jet" else .5)
    stone(B, "vambrace_l", (1, 6.9, -2.8), 1, "lure", d=.8); hand(B, "gold", "bone", "jet", .8)
    for y, m in ((1.4, "jet"), (3.2, "jet"), (6.6, "gold"), (8.3, "gold")): ring(B, "greave_l", -2.15, 2.15, -2.2, 2.2, y, 1.8, m, .15 if m == "jet" else .4, None if m == "jet" else "white")
    B("greave_l", (-2.5, 5, -2.8), (2.5, 6.7, 2.5), "white", trim="gold"); stone(B, "greave_l", (0, 5.8, -3), 1.1, "lure", d=.8); foot(B, "gold", "white", "jet", .7)
    for x in (-1, 1):                                                              # two pairs of black ribbons, each a curl of its own
        for pts, w in (([(1.6, 3, 0), (5, 6, 1.4), (10, 5.6, 2), (13.6, 1, 1.8), (13, -5, 1), (9.4, -8, .4), (7, -5.6, .2), (8.4, -3.2, .3)], 2.3), ([(1.6, 6, 0), (4.6, 11, 1.6), (9.4, 14, 2.2), (13.4, 12.4, 2), (14, 9, 1.6), (11.6, 8.4, 1.4)], 1.9)):
            L("backdrop", [(x * a, b, c) for a, b, c in pts], [w * (1 - k * .09) for k in range(len(pts) - 1)], ["jet"], .3)
            L("backdrop", [(x * a, b, c - .1) for a, b, c in pts], [w * .28 * (1 - k * .09) for k in range(len(pts) - 1)], ["lilac"], 1.7)
    mirror(s, "horn")


HELD = 1.9, 0


def weapon(s):
    """His fan from Magi on a staff: seven black slats with golden edges opened over a lit stone, a thin gold shaft, two black ribbons."""
    B, L = s.box, s.limb
    for k in range(7):
        a = (k - 3) * 19; z = (k % 2) * .4 - .2
        for i, (w, m) in enumerate(((1.4, "gold"), (2.1, "jet"), (2.9, "jet"), (3.5, "lilac"))): B("weapon", (-w / 2, -14.6 - i * 2.6 - 2.7, z - .22), (w / 2, -14.6 - i * 2.6, z + .22), m, (("z", a),), (0, -13, 0))
        B("weapon", (-.24, -25.6, z - .42), (.24, -14.4, z + .42), "gold", (("z", a),), (0, -13, 0)); B("weapon", (-1.75, -25.7, z - .34), (1.75, -24.9, z + .34), "gold", (("z", a),), (0, -13, 0))
    B("weapon", (-2, -15, -1.2), (2, -11, 1.2), "gold", (("z", 45),)); B("weapon", (-1.2, -14.2, -1.8), (1.2, -11.8, 1.8), "lure", (("z", 45),))
    for k in range(9): B("weapon", (-.75, -11 + k * 3.4, -.75), (.75, -7.8 + k * 3.4, .75), "jet" if k % 2 else "ochre"); B("weapon", (-.95, -8.2 + k * 3.4, -.95), (.95, -7.6 + k * 3.4, .95), "gold")
    for x in (-1, 1): L("weapon", [(x * .8, -10.6, 0), (x * 2.6, -8, .3), (x * 2, -5, .5), (x * 3.4, -2, .3)], [1.2, 1.1, .7], ["jet", "jet", "lilac"], .3)
    B("weapon", (-1.2, 19.4, -1.2), (1.2, 21, 1.2), "gold"); B("weapon", (-.8, 20.6, -.8), (.8, 22.8, .8), "lure", (("z", 45),))
