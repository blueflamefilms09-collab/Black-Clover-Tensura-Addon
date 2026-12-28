"""Zagan's second look: his game set as it was (bark knight, antlers, blossoms), and from his picture in Magi the fan of great leaves behind his neck in place of the arch, and hands and feet of root claws."""
import math
import djinn_blocky_zagan as first
from djinn_blocky_parts import foot, hand


def build(s):
    first.build(s)
    B = s.box
    for p in ("gauntlet_l", "gauntlet_r", "greave_r", "backdrop"): del s.pieces[p]
    # ---- broad leaves in five steps, two rows, a rib of light in every other one
    for row, (n, ln, w, spread, z) in enumerate(((7, 16, 6, 84, 0), (6, 11.5, 5, 74, -.9))):
        for k in range(n):
            a = -spread + 2 * spread * k / (n - 1); at = (0, 2, z + (k % 2) * .3); l = ln * (1 - .14 * abs(a) / 90)
            for i, f in enumerate((.45, .85, 1, .8, .5, .2)): B("backdrop", (-w * f / 2, 2 - l * (i + 1) / 6 - .1 - 2, at[2] - .22 + i * .02), (w * f / 2, 2 - l * i / 6 - 2, at[2] + .22 - i * .02), "leaf", (("z", a),), at)
            B("backdrop", (-.2, 1.2 - l * .9, at[2] - .4), (.2, 0, at[2] + .4), "life" if (k + row) % 2 == 0 else "bark", (("z", a),), at)
    for x, y, r, m in ((0, 1.6, 3, "petal"), (-5.4, -1.6, 1.7, "white"), (5.4, -1.6, 1.7, "white")): first.flower(s, "backdrop", (x, y, 1), r, m, 1, 5 if r > 2 else 4)
    hand(B, "bark", "bone", "bark", 1.2); s.bolt("gauntlet_l", [(-1.5, 8.4), (1, 9.4), (3.4, 8.6)], -2.9, .5, "leaf")
    foot(B, "bark", "bone", "bark", 1.2)
    for p in ("gauntlet", "greave"): s.mirror(p + "_l", p + "_r")


HELD = 2.1, 9


def weapon(s):
    """A great bloom on a stem: open petals in two rows round a heart of light, thorns and leaves down the shaft."""
    B, leaf = s.box, first.leaf
    s.limb("weapon", [(0, 20, 0), (.5, 12, .2), (-.3, 4, 0), (.4, -4, .2), (0, -12, 0), (0, -17, 0)], [1.5, 1.7, 1.7, 1.6, 1.8], ["bark"])
    s.bolt("weapon", [(-.9, 18), (.9, 14), (-.9, 10), (.9, 5), (-.9, 0), (.9, -5), (-.8, -10), (.6, -15)], -.9, .5, "leaf"); s.bolt("weapon", [(.9, 18), (-.9, 14), (.9, 10), (-.9, 5), (.9, 0), (-.9, -5), (.8, -10)], .9, .5, "leaf")
    for x, y in ((1, -8), (-1, -3), (1, 15)): s.spire("weapon", (x * .7, y, 0), 2.6, 1, x * 62, ("bark", "bone"), bend=0, n=2)
    for x, y in ((-1, -9), (1, -5)): leaf(s, "weapon", (x * .5, y, 0), 6, 2.8, x * 54)
    for k in range(6): B("weapon", (-1.4, -20, -2.6), (1.4, -15, -2), "leaf", (("x", -24), ("y", k * 60)), (0, -15.6, 0))
    for row, (n, ln, lean, w, m) in enumerate(((6, 9.5, 40, 4.2, "petal"), (6, 9, 20, 3.4, "petal"))):
        for k in range(n):
            for i, f in enumerate((.7, 1, .5)): B("weapon", (-w * f / 2, -17 - ln * (i + 1) / 3, -1.4 - i * .3), (w * f / 2, -17 - ln * i / 3 + .2, -.7 - i * .3), m, (("x", -lean), ("y", k * 60 + row * 30)), (0, -16.4, 0))
    B("weapon", (-1.5, -23, -1.5), (1.5, -17, 1.5), "life", (("y", 45),)); B("weapon", (-.8, -25, -.8), (.8, -22.6, .8), "gold")
    B("weapon", (-1.3, 19, -1.3), (1.3, 21, 1.3), "bark"); s.spire("weapon", (0, 20.6, 0), 3.4, 1.6, 180, ("bark", "bone"), bend=0, n=2)
