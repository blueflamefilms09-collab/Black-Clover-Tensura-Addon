"""Paimon's second look: a woman of wind and feathers as in Magi: a long black mane with a crown of plumes, white and sky-blue feathers over the shoulders, hips and arms, bare gold between. No ring, no wings behind her: the feathers are on her body."""
from djinn_blocky_focalor import plume
from djinn_blocky_parts import foot, frame, hand, locks, mirror, ring, shoulder, skirt, stone, torso


def build(s):
    B = s.box; W, S = ("white", "white", "sky"), ("sky", "sky", "white")
    frame(B, "raven", "gold"); locks(s, "raven", 20, wide=4.6, tip="sky", n=6)
    B("crest", (-4.6, -7.7, -4.8), (4.6, -6.6, -4.2), "gold"); stone(B, "crest", (0, -7.3, -4.9), 1.5, "aqua")
    for k in range(-2, 3): plume(s, "crest", (k * .9, -8, -4.4 + abs(k) * .3), 6.4 - abs(k) * .9, 1.9, k * 20, W if k % 2 else S, bend=(k > 0) * 6 - (k < 0) * 6)
    for x in (-1, 1): B("crest", (min(x * 2, x * 4), -6.7, -4.65), (max(x * 2, x * 4), -4.9, -4.15), "raven")
    for k, (a, ln) in enumerate(((52, 8.4), (74, 7.6), (98, 6))): plume(s, "ears_l", (4.5, -5.2 + k * 1.1, .4 + k * .7), ln, 2, a, S if k % 2 else W, bend=-6)
    B("ears_l", (4.3, -6, -.6), (5.2, -3.4, 2), "gold")
    torso(s, "sky", "gold", "sash", side="gold"); stone(B, "chest", (0, 3.6, -3.2), 1.3, "aqua")
    for x in (-1, 1):
        for k in range(4): plume(s, "chest", (x * (.6 + k * 1.15), .3 - k * .15, -2.9 + k * .15), 4.2 - k * .3, 1.7, 180 - x * (8 + k * 14), W, quill=False, bend=0)          # a collar of down
        for k in range(3): plume(s, "chest", (x * (.8 + k * 1.5), .2, 2.7), 6.8 - k * .8, 2, 180 - x * (4 + k * 14), S if k % 2 else W, bend=0)
    skirt(s, "white", "sash", "sash", "gold", 5.4, "aqua", "gold")
    for x in (-1, 1):                                                              # a skirt of long feathers, open in front
        for k in range(4): plume(s, "belt", (x * (1.6 + k * 1.05), 10.8, -2.95 + k * .9), 9.6 + k * .5, 2.4, 180 - x * (5 + k * 5), W if k % 2 else S, bend=0)
        for k in range(3): plume(s, "belt", (x * (.7 + k * 1.5), 10.8, 2.7 + (k % 2) * .4), 11.4 - k * .6, 2.6, 180 - x * (3 + k * 6), S if k % 2 else W, bend=0)
    shoulder(B, "sky", "gold", 1)
    for k in range(5): plume(s, "pauldron_l", (1.4 + (k % 2) * .4, -2.4 + k * .3, -2.3 + k * 1.15), 6.8 - abs(k - 2) * .6, 2.4, 152 + (k % 2) * 9, W if k % 2 else S, bend=5)
    for y, m in ((2.4, "sash"), (4.2, "sash")): ring(B, "vambrace_l", -1.15, 3.15, -2.15, 2.15, y, 1.8, m, .1)
    B("vambrace_l", (-1.6, 5.9, -2.6), (3.6, 7.8, 2.6), "gold"); stone(B, "vambrace_l", (1, 6.8, -2.7), .9, "aqua", d=.8)
    for k in range(3): plume(s, "vambrace_l", (3.4, 6.8, -1.5 + k * 1.5), 6.2, 1.9, 28 + k * 5, W if k % 2 else S, bend=5)
    hand(B, "sash", "gold", "sash", .7)
    for y, m in ((1.4, "sash"), (3.2, "sash"), (6.4, "white"), (8.2, "sky")): ring(B, "greave_l", -2.15, 2.15, -2.2, 2.2, y, 1.8, m, .12 if m == "sash" else .4)
    B("greave_l", (-2.4, 5.3, -2.5), (2.4, 6.3, 2.5), "gold"); stone(B, "greave_l", (0, 5.8, -2.7), 1.1, "aqua", d=.8)
    for k in range(2): plume(s, "greave_l", (2.3, 9.4, -.6 + k * 1.4), 5.4, 1.9, 24 + k * 8, W if k else S, bend=5)
    foot(B, "sky", "gold", "sash", .9)
    mirror(s, "ears"); s.pieces["ears"] = s.pieces.pop("ears_l") + s.pieces.pop("ears_r")


HELD = 2.1, 9


def weapon(s):
    """Her fan, opened into a trident: three long points of silver, a fan of white feathers spread below them, a sky-blue shaft."""
    B = s.box
    for k in range(8): B("weapon", (-.75, -12 + k * 4, -.75), (.75, -8.2 + k * 4, .75), "sky" if k % 2 else "teal"); B("weapon", (-.95, -8.6 + k * 4, -.95), (.95, -7.9 + k * 4, .95), "gold")
    for k, a in enumerate((-64, -44, -24, 24, 44, 64)): plume(s, "weapon", (0, -10.6, (k % 2) * .3 - .15), 8.6, 2.9, a, ("white", "white", "sky"), bend=0)
    B("weapon", (-1.5, -13.4, -1.2), (1.5, -9.8, 1.2), "gold"); stone(B, "weapon", (0, -11.6, -1.1), 1.2, "aqua"); B("weapon", (-.7, -12.3, .8), (.7, -10.9, 2), "aqua", (("z", 45),))
    for k, w in enumerate((1.8, 2.2, 1.8, 1.1)): B("weapon", (-w / 2, -17.6 - k * 3.4, -.4), (w / 2, -13.2 - k * 3.4, .4), "silver"); B("weapon", (-.25, -17.4 - k * 3.2, -.65), (.25, -13.2 - k * 3.2, .65), "aqua") if k < 3 else None
    for x in (-1, 1): s.limb("weapon", [(x * .8, -12.6, 0), (x * 3.6, -14.8, 0), (x * 3.9, -18.6, 0), (x * 3, -22.4, 0)], [1.7, 1.6, 1.1], ["gold", "silver", "silver"], .4)
    B("weapon", (-1.1, 19.4, -1.1), (1.1, 21, 1.1), "gold"); plume(s, "weapon", (0, 20.6, 0), 4.4, 1.6, 180, ("white", "sky"), bend=0)
