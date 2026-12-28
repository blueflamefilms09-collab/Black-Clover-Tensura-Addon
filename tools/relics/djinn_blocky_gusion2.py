"""Gusion's second look. No picture of him was found in Magi's wiki, so this is our own: the seer of the tide mirror. A deep hood, a smooth mirror for a face with one lit eye-slit, scales of glass, a round mirror on the left arm instead of a ring behind him, a cloak cut into shards."""
from djinn_blocky_parts import foot, frame, hand, mirror, ring, shoulder, skirt, stone, torso


def build(s):
    B = s.box; frame(B, "steel", "silver")
    for x in (-1, 1): B("helm", (min(x * 3.9, x * 4.75), -8, -5.4), (max(x * 3.9, x * 4.75), -.4, 4.6), "steel", trim="silver")
    B("helm", (-4.75, -9.3, -5.4), (4.75, -7.9, 4.6), "steel", trim="silver"); B("helm", (-3, -10.4, -4), (3, -9.1, 4.2), "steel"); B("helm", (-1.2, -11.2, -2), (1.2, -10.2, 6), "silver", (("x", -8),), (0, -10, 0))
    B("helm", (-4.2, -4, 4.4), (4.2, 4.4, 5.2), "steel", (("x", 8),), (0, -3, 4.6), trim="silver")
    for x in (-1, 1): a, b = sorted((x * .06, x * 3.8)); B("crest", (a, -7.6, -5.2), (b, -4.7, -4.5), "glass", (("y", x * 9),), (0, -6, -4.9), trim="silver")
    B("crest", (-3.4, -4.75, -5), (3.4, -4.3, -4.4), "aqua"); B("crest", (-.35, -9.6, -5.7), (.35, -4.4, -5), "silver"); stone(B, "crest", (0, -9.2, -5.4), 1.5, "aqua", "silver")
    torso(s, "glass", "silver", "steel", side="steel")
    for k in range(4):                                                             # rows of glass scales, lying over one another
        for i in range(4 - k % 2): x = (i - (3 - k % 2) / 2) * 2; B("chest", (x - .95, 1 + k * 1.15, -3.3 + k * .08), (x + .95, 3 + k * 1.15, -2.7 + k * .08), "glass" if (i + k) % 2 else "ice", (("x", -10),), (x, 1 + k, -3))
    B("chest", (-4.7, -1.1, -2.9), (4.7, .8, 3), "steel", trim="silver"); stone(B, "chest", (0, .6, -3.2), 1.4, "aqua", "silver")
    skirt(s, "glass", "steel", "steel", "silver", 9, "aqua", "silver")
    for k in range(5): x = (k - 2) * 2.1; ln = 17 - abs(k - 2) * 2.2 - (k % 2) * 1.6; B("chest", (x - 1.1, .6, 2.8 + (k % 2) * .3), (x + 1.1, ln, 3.3 + (k % 2) * .3), "steel" if k % 2 else "night", (("x", 9), ("z", -x * 1.6)), (x, 0, 3), trim="silver"); B("chest", (x - .7, ln - .6, 2.9 + (k % 2) * .3), (x + .7, ln + 2, 3.2 + (k % 2) * .3), "glass", (("x", 9), ("z", -x * 1.6)), (x, 0, 3))
    shoulder(B, "glass", "silver", 3); s.spire("pauldron_l", (2.4, -2.6, 0), 5, 2.2, 34, ("glass", "ice"), bend=0, n=3)
    for y, m in ((2.2, "steel"), (3.9, "steel"), (5.8, "glass")): ring(B, "vambrace_l", -1.15, 3.15, -2.15, 2.15, y, 1.9, m, .3, "silver" if m == "glass" else None)
    hand(B, "steel", "ice", "glass", .7)
    for y, m in ((1.4, "steel"), (3.2, "steel"), (6.4, "glass"), (8.2, "glass")): ring(B, "greave_l", -2.15, 2.15, -2.2, 2.2, y, 1.8, m, .3, "silver" if m == "glass" else None)
    B("greave_l", (-2.4, 5, -2.6), (2.4, 6.4, 2.5), "silver"); stone(B, "greave_l", (0, 5.7, -2.8), 1.2, "aqua", "silver", .8); s.spire("greave_l", (0, 5, -2.8), 3.4, 2, 0, ("glass", "ice"), bend=0, n=2)
    foot(B, "steel", "ice", "glass", .9); mirror(s)
    c = (4, 5.4, 0)                                                                # the mirror itself, on the left forearm only
    for k in range(4): B("vambrace_l", (c[0], c[1] - 4.6, c[2] - 1.95), (c[0] + .7, c[1] + 4.6, c[2] + 1.95), "glass", (("x", k * 45),), c)
    for k in range(8): B("vambrace_l", (c[0] - .15, c[1] - 5.3, c[2] - 2.2), (c[0] + 1, c[1] - 4.4, c[2] + 2.2), "silver", (("x", k * 45),), c)
    B("vambrace_l", (c[0] + .3, c[1] - 1.3, c[2] - 1.3), (c[0] + 1.3, c[1] + 1.3, c[2] + 1.3), "aqua", (("x", 45),))


HELD = 1.75, 1.5


def weapon(s):
    """A rapier of mirror glass: a needle blade with a lit core, a round mirror for a guard, a swept bow over the hand."""
    B, L = s.box, s.limb
    for k, w in enumerate((1.7, 1.5, 1.3, 1.1, .7)): B("weapon", (-w / 2, -8.6 - k * 5, -.35), (w / 2, -3.4 - k * 5, .35), "glass"); B("weapon", (-.2, -8.4 - k * 5, -.55), (.2, -3.4 - k * 5, .55), "aqua") if k < 4 else None
    for k in range(4): B("weapon", (-1.2, -4.4, -3), (1.2, -3.6, 3), "glass", (("y", k * 45),), (0, -4, 0))
    for k in range(8): B("weapon", (-1.45, -4.7, -3.7), (1.45, -3.2, -2.9), "silver", (("y", k * 45),), (0, -4, 0))
    B("weapon", (-1.2, -6, -1.2), (1.2, -4.2, 1.2), "silver", (("y", 45),)); L("weapon", [(3, -3.8, 0), (3.8, -.6, 0), (3.2, 3, 0), (.9, 5, 0)], [1, .9, .7], ["silver"], .8); L("weapon", [(-3, -4, 0), (-4.6, -5, 0), (-5.2, -7, 0)], [1, .7], ["silver", "ice"], .8)
    for k in range(5): B("weapon", (-.8, -3.2 + k * 1.6, -.8), (.8, -1.9 + k * 1.6, .8), "steel"); B("weapon", (-.95, -2 + k * 1.6, -.95), (.95, -1.5 + k * 1.6, .95), "silver")
    B("weapon", (-1.3, 4.8, -1.3), (1.3, 6.8, 1.3), "silver"); B("weapon", (-.8, 6.2, -.8), (.8, 8, .8), "aqua", (("z", 45),))
