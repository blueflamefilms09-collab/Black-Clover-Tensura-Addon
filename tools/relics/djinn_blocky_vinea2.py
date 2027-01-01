"""Vinea's second look: her game set as it was (sea plate, shell, pearls, fins for swimming), and from her picture in Magi the long blue hair, the tiara of golden rays with a red stone, white ribbons, and legs and arms of fish scales."""
import djinn_blocky_vinea as first
from djinn_blocky_parts import foot, locks, ring, stone


def build(s):
    first.build(s)
    B = s.box
    for p in ("vambrace_l", "vambrace_r", "gauntlet_l", "gauntlet_r", "greave_l", "greave_r", "crest"): del s.pieces[p]
    locks(s, "hair", 17, wide=4.8, tip="silk", n=6)
    for x in (-1, 1): s.limb("helm", [(x * 4.7, -5, -1.4), (x * 5.2, 0, -2.2), (x * 5, 5, -2.6), (x * 4.6, 9, -2.8)], [1.5, 1.3, .9], ["hair", "hair", "silk"], .7)
    # ---- the tiara: a half sun of thin rays, two blue fins, the red stone
    B("crest", (-4.6, -7.6, -4.9), (4.6, -6.6, -4.2), "gold")
    for k in range(-4, 5): B("crest", (-.22, -12.4 + abs(k) * .35, -4.7), (.22, -7, -4.4), "gold", (("z", k * 17),), (0, -6.6, -4.5))
    for x in (-1, 1):
        for k, ln in enumerate((4.6, 3.4)): B("crest", (min(x * .4, x * 1.9), -7.4 - ln, -5.3 + k * .3), (max(x * .4, x * 1.9), -6.8, -4.9 + k * .3), "silk" if k else "hair", (("z", x * (30 + k * 32)),), (0, -6.8, -5))
        B("crest", (x * 3.3 - .5, -6.8, -5.1), (x * 3.3 + .5, -5.4, -4.5), "pearl")
    stone(B, "crest", (0, -7, -5.2), 1.3, "crim")
    # ---- arms: a pearl band, scales, white ribbons that trail behind the wrist
    for y, m in ((1.8, "belly"), (3.6, "scale"), (5.4, "scale")): ring(B, "vambrace_l", -1.2, 3.2, -2.2, 2.2, y, 1.8, m, .35)
    B("vambrace_l", (-1.6, 7.1, -2.6), (3.6, 8, 2.6), "gold"); stone(B, "vambrace_l", (1, 2.4, -2.7), .9, "crim", d=.8)
    for k in range(3): B("vambrace_l", (3.2, 3 + k * 1.5, -.3), (6 - k * .7, 4.2 + k * 1.5, .3), "silk", (("z", -34),), (3.3, 5 + k, 0))
    for k in range(2): s.limb("vambrace_l", [(2.6, 7.4, 2.2 + k * .3), (3.8 + k, 9.6, 4.2), (3.2 + k * 1.6, 12.6, 5.2), (4.4 + k, 15, 6.4)], [1.6, 1.4, .8], ["linen", "linen", "pearl"], .2)
    ring(B, "gauntlet_l", -1.4, 3.4, -2.4, 2.4, 8, 2.2, "scale", .25)
    for k in range(4): z = -2.4 + k * 1.24; B("gauntlet_l", (1.4, 10, z), (3.2, 11.8, z + 1), "belly", (("x", (k - 1.5) * 6),), (2, 10, z + .5)); B("gauntlet_l", (1.8, 11.6, z + .2), (2.8, 12.9, z + .8), "pearl", (("x", (k - 1.5) * 6),), (2, 10, z + .5))
    # ---- legs: scales to the knee, a fin on the calf
    for y, m in ((1.4, "belly"), (3.2, "scale"), (6.2, "scale"), (8, "deep")): ring(B, "greave_l", -2.15, 2.15, -2.2, 2.2, y, 1.8, m, .35)
    B("greave_l", (-2.45, 5.2, -2.5), (2.45, 6.1, 2.5), "gold"); stone(B, "greave_l", (0, 5.7, -2.7), 1.1, "aqua", d=.8)
    for k in range(3): B("greave_l", (2.2, 6 + k * 1.3, -.3), (4.8 - k * .6, 7 + k * 1.3, .3), "silk", (("z", -38),), (2.3, 7.4 + k, 0))
    foot(B, "scale", "pearl", "belly", .5)
    for p in ("vambrace", "gauntlet", "greave"): s.mirror(p + "_l", p + "_r")


HELD = 1.9, 5


def weapon(s):
    """Her sword from Magi: a broad waved silver blade in a horned collar, a great crystal ball under it, fins of steel and a red stone."""
    B, L = s.box, s.limb; pts = [(0, -13), (.7, -17), (-.5, -21), (.5, -25), (0, -29), (0, -32.5)]
    for i, w in enumerate((3.6, 3.5, 3.3, 3, 1.7)): p = [(*pts[i], 0), (*pts[i + 1], 0)]; L("weapon", p, [w], ["silver"], .24); L("weapon", p, [w * .34], ["silk"], .9)
    B("weapon", (-2.1, -13.8, -1), (2.1, -11.6, 1), "silver")
    for x in (-1, 1): L("weapon", [(x * 1.4, -12.6, 0), (x * 3.4, -14.2, 0), (x * 3.8, -16.6, 0)], [1.9, 1], ["silver", "pearl"], .55)
    B("weapon", (-.9, -11.8, -.9), (.9, -9.8, .9), "steel"); B("weapon", (-1.5, -10.6, -1.5), (1.5, -9.8, 1.5), "gold")
    B("weapon", (-2.1, -10, -2.1), (2.1, -5.8, 2.1), "aqua"); B("weapon", (-2.5, -9.2, -1.4), (2.5, -6.6, 1.4), "aqua"); B("weapon", (-1.4, -9.2, -2.5), (1.4, -6.6, 2.5), "aqua")
    for x in (-1, 1):
        L("weapon", [(x * 1.6, -4.8, 0), (x * 4.4, -5.6, 0), (x * 5, -8.6, 0), (x * 3.8, -10.6, 0)], [1.7, 1.4, .9], ["steel", "steel", "silver"], .7)
        for k, (a, ln) in enumerate(((78, 6), (106, 5), (134, 3.8))): s.spire("weapon", (x * 1.2, -4.2, 0), ln, 1.8, x * a, ("steel", "silver"), bend=x * -5, n=3)
    B("weapon", (-1.8, -5.8, -1.8), (1.8, -4.4, 1.8), "gold"); stone(B, "weapon", (0, -3.4, -1), 1.2, "crim"); stone(lambda p, a, b, m, r: B(p, (a[0], a[1], -b[2]), (b[0], b[1], -a[2]), m, r), "weapon", (0, -3.4, -1), 1.2, "crim")
    for k in range(6): B("weapon", (-.9, -2 + k * 1.7, -.9), (.9, -.6 + k * 1.7, .9), "steel"); B("weapon", (-1.05, -.7 + k * 1.7, -1.05), (1.05, -.2 + k * 1.7, 1.05), "silver")
    B("weapon", (-1.4, 8.2, -1.4), (1.4, 10.2, 1.4), "silver"); B("weapon", (-.8, 9.8, -.8), (.8, 11.2, .8), "crim", (("z", 45),))
