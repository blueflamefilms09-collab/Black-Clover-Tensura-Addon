"""Alloces' second look, after Magi: a knight in black plate, every plate ending in a point, a tall gorget, an open helm with swept wings of steel and black hair under it, skirts of long pointed plates. Nothing behind him. The lion's eyes (amber) are his stones."""
from djinn_blocky_parts import foot, frame, hand, locks, mirror, ring, stone


def build(s):
    B, L, P = s.box, s.limb, s.spire
    frame(B, "jet", "gold"); locks(s, "raven", 11, wide=4.4, tip="raven", n=5)
    B("helm", (-1, -10.6, -4.6), (1, -8.2, 5), "jet", trim="gold")
    for x in (-1, 1):
        a, b = sorted((x * 1.1, x * 4.4)); B("helm", (a, -9.4, -4.5), (b, -8, 4.5), "jet", (("z", x * 8),)); a, b = sorted((x * 3.8, x * 4.75)); B("helm", (a, -7, -4.9), (b, -1.6, 1), "jet", trim="gold")
        B("crest", (min(x * .5, x * 4.6), -7.9, -5.2), (max(x * .5, x * 4.6), -6.2, -4.3), "jet", (("z", x * -12),), (0, -7, -4.8), trim="gold"); B("crest", (min(x * 1.4, x * 3.4), -5.9, -4.7), (max(x * 1.4, x * 3.4), -4.9, -4.15), "raven")
    P("crest", (0, -7, -4.9), 5, 2.4, 0, ("jet", "gold"), bend=0, n=3); stone(B, "crest", (0, -7.2, -5.2), 1.3, "ember")
    for k, (a, ln) in enumerate(((22, 9.4), (42, 7.6), (64, 5.4))): P("horn_l", (4.3, -6.8 + k * 1.2, .4 + k * .6), ln, 2.2, a, ("jet", "jet", "gold"), bend=-7, n=4)
    # ---- a tall gorget, a keeled breast plate, laminated waist
    for x in (-1, 1):
        for k in range(2): a, b = sorted((x * .1, x * (4.9 - k * .2))); B("chest", (a, -2.3 + k * 1.6, -3.6 + k * .2), (b, -.4 + k * 1.6, -2.6), "jet", (("z", x * -12), ("x", 8)), (0, -1, -3), trim="gold")
        a, b = sorted((x * 4.2, x * 5)); B("chest", (a, -2.6, -2.9), (b, .4, 3), "jet", trim="gold")
        a, b = sorted((x * .05, x * 4.5)); B("chest", (a, 1.2, -3.2), (b, 5.8, -2), "jet", (("y", x * 13),), (0, 3, -3), trim="gold"); P("chest", (x * 3.4, 2.4, -2.9), 3.6, 1.6, x * 62, ("jet", "gold"), bend=0, n=2)
        for k in range(3): a, b = sorted((x * .1, x * (3.9 - k * .2))); B("chest", (a, 5.7 + k * 1.25, -2.8 + k * .1), (b, 7.2 + k * 1.25, -2), "dread" if k % 2 else "jet", (("z", x * -9),), (0, 6 + k, -2.4))
        a, b = sorted((x * 3.95, x * 4.4)); B("chest", (a, 1, -2.2), (b, 9, 2.2), "dread")
    B("chest", (-4.4, -2.2, 2.4), (4.4, .6, 3.2), "jet", trim="gold"); B("chest", (-4.4, .5, 1.95), (4.4, 9.4, 2.7), "jet", trim="gold")
    for k in range(3): P("chest", (0, 3 + k * 2.8, 2.6), 2.8, 1.8, 180, ("jet", "gold"), bend=0, n=2)
    stone(B, "chest", (0, 3, -4), 1.5, "ember")
    B("belt", (-4.5, 9.2, -2.6), (4.5, 10.8, 2.6), "dread", trim="gold"); stone(B, "belt", (0, 10, -3.1), 1.7, "ember")
    for i, (x, z, ln, r) in enumerate([(0, -3, 7.6, ())] + [(q * x, z, ln, (("z", -q * a),)) for q in (-1, 1) for x, z, ln, a in ((2, -3.2, 9.4, 4), (3.9, -2.9, 8.2, 8), (1.6, 2.9, 10, 2), (3.8, 2.8, 9, 7))]):
        for k, w in enumerate((2.5, 2.3, 1.8, 1)): B("belt", (x - w / 2, 10.6 + ln * k / 4, z - .3), (x + w / 2, 10.9 + ln * (k + 1) / 4, z + .3), "jet" if k < 3 else "gold", (("x", 5 if z > 0 else -4), *r), (x, 10.6, z), trim="gold" if k < 2 else None)
    for x in (-1, 1):
        for k in range(3): a, b = sorted((x * 4.4, x * (5.2 + k * .2))); B("belt", (a, 10.4 + k * 2.4, -2.3 + k * .3), (b, 13.2 + k * 2.4, 2.3 - k * .3), "jet", (("z", -x * 9),), (x * 4.4, 10.4, 0), trim="gold")
    for k in range(3):
        B("pauldron_l", (-1.4 + k * 1.05, -3.6 + k * 1.8, -2.9 + k * .1), (4.2 + k * .2, -1.3 + k * 1.8, 2.9 - k * .1), "jet", (("z", 12 + k * 6),), (1 + k * .5, -2 + k * 1.6, 0), trim="gold")
        P("pauldron_l", (3.4 + k * .3, -2.2 + k * 1.7, 0), 6.4 - k * 1.5, 2.4 - k * .4, 40 + k * 22, ("jet", "jet", "gold"), bend=-6, n=3)
    for y, m in ((2.6, "dread"), (4.3, "jet"), (6.1, "jet")): ring(B, "vambrace_l", -1.15, 3.15, -2.15, 2.15, y, 1.9, m, .15 if m == "dread" else .45, None if m == "dread" else "gold")
    for k in range(2): P("vambrace_l", (3.5, 6.6 - k * 2, 0), 4.4 - k, 1.7, 34 + k * 14, ("jet", "gold"), bend=0, n=2)
    hand(B, "jet", "gold", "dread", .8)
    for y, m in ((1.4, "jet"), (3.2, "jet"), (6.6, "jet"), (8.3, "jet")): ring(B, "greave_l", -2.15, 2.15, -2.2, 2.2, y, 1.8, m, .35, "gold" if y in (1.4, 8.3) else None)
    B("greave_l", (-2.4, 4.8, -3), (2.4, 6.8, 2.5), "jet", trim="gold"); P("greave_l", (0, 5.6, -3), 4.4, 2.3, 0, ("jet", "gold"), bend=0, n=2); stone(B, "greave_l", (0, 5.9, -3.3), 1, "ember", d=.8); P("greave_l", (2.5, 7.4, 0), 3.8, 1.8, 40, ("jet", "gold"), bend=0, n=2)
    foot(B, "jet", "gold", "jet", 1.2); mirror(s, "horn")


HELD = 1.95, 4


def weapon(s):
    """A black knight's longsword shaped after his lance: a long three-stepped blade with a burning groove, a lion's face with two lit eyes for a guard."""
    B, L = s.box, s.limb
    for k, (w, y, h) in enumerate(((4, 5, 5.6), (3.3, 10, 9), (2.5, 18.4, 8.6), (1.4, 26.4, 4))): B("weapon", (-w / 2, -y - h, -.55 + k * .06), (w / 2, -y, .55 - k * .06), "jet", trim="gold" if k < 2 else None); B("weapon", (-w / 2 + .1, -y - h - .02, -.2), (-w / 2 - .5, -y - .3, .2), "silver"); B("weapon", (w / 2 - .1, -y - h - .02, -.2), (w / 2 + .5, -y - .3, .2), "silver")
    B("weapon", (-.4, -26, -.8), (.4, -5.4, .8), "ember")
    for x in (-1, 1): s.spire("weapon", (x * 1.7, -10, 0), 3.6, 1.6, x * 42, ("jet", "gold"), bend=0, n=2)
    for q in (-1, 1):
        B("weapon", (-2.2, -5.8, min(0, q * 1.7)), (2.2, -1.8, max(0, q * 1.7)), "gold"); B("weapon", (-1.1, -4, min(0, q * 2.4)), (1.1, -2, max(0, q * 2.4)), "gold")
        for x in (-1, 1): B("weapon", (min(x * .6, x * 1.7), -5, min(0, q * 2)), (max(x * .6, x * 1.7), -4.2, max(0, q * 2)), "ember")
    for x in (-1, 1):
        L("weapon", [(x * 1.8, -4, 0), (x * 5, -4.6, 0), (x * 7, -7, 0)], [2.2, 1.4], ["jet", "gold"], .8)
        for k in range(3): s.spire("weapon", (x * 1.9, -5 + k * 1.4, 0), 3.4, 1.5, x * (30 + k * 38), ("mane", "gold"), bend=0, n=2)
    for k in range(6): B("weapon", (-.95, -1.8 + k * 1.8, -.95), (.95, -.3 + k * 1.8, .95), "dread"); B("weapon", (-1.1, -.4 + k * 1.8, -1.1), (1.1, .1 + k * 1.8, 1.1), "gold")
    B("weapon", (-1.6, 8.8, -1.6), (1.6, 10.8, 1.6), "jet", trim="gold"); B("weapon", (-.9, 10.2, -.9), (.9, 12, .9), "ember", (("z", 45),))
