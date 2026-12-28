"""Amon's second look: his game set as it was (charred plate, ram horns, braided beard, crown of flame, white cloth), and from his picture in Magi the long red mane and the claws, which glow like embers."""
import djinn_blocky_amon as first
from djinn_blocky_parts import foot, hand, locks


def build(s):
    first.build(s)
    B, F = s.box, s.spire
    for p in ("gauntlet_l", "gauntlet_r", "greave_r"): del s.pieces[p]
    locks(s, "rust", 13, wide=4.6, tip="red")
    hand(B, "char", "fire", "char", 1.1); B("gauntlet_l", (-1.75, 7.7, -2.75), (3.75, 8.5, 2.75), "gold")
    foot(B, "char", "gold", "char", 1.1)
    for p in ("gauntlet", "greave"): s.mirror(p + "_l", p + "_r")


HELD = 1.95, 3


def weapon(s):
    """A sword of fire: a black blade with a molten core, tongues of flame along both edges, ram's horns for a guard."""
    B, F = s.box, s.spire
    B("weapon", (-1.3, -30, -.6), (1.3, -4, .6), "char"); B("weapon", (-.5, -31.5, -.85), (.5, -4, .85), "fire")
    for z in (-.7, .7): s.bolt("weapon", [(-.7, -5), (.7, -9), (-.7, -13), (.7, -17), (-.7, -21), (.6, -25), (0, -29)], z, .5, "fire")
    for x in (-1, 1):
        for k in range(6): y = -4.5 - k * 4.3; F("weapon", (x * 1.1, y - (x > 0) * 1.8, 0), 8.4 - k * .55, 3 - k * .16, x * (20 - k * 1.5), ("red", "fire", "fire"), bend=-x * 6, n=4)
    F("weapon", (0, -29, 0), 10, 3.6, 0, ("fire", "fire", "fire"), bend=5, n=4)
    for x in (-1, 1): s.limb("weapon", [(x * .8, -3, 0), (x * 4, -3.6, 0), (x * 6, -5.8, 0), (x * 5.4, -8, 0)], [2.4, 1.9, 1.2], ["ram", "ram", "gold"], .9)
    B("weapon", (-1.7, -4.7, -1.5), (1.7, -1.3, 1.5), "gold", (("z", 45),)); B("weapon", (-1, -4, -2), (1, -2, 2), "fire", (("z", 45),))
    for k in range(5): B("weapon", (-.95, -.9 + k * 1.7, -.95), (.95, .5 + k * 1.7, .95), "red"); B("weapon", (-1.1, .4 + k * 1.7, -1.1), (1.1, .9 + k * 1.7, 1.1), "gold")
    B("weapon", (-1.5, 7.6, -1.5), (1.5, 9.8, 1.5), "char", trim="gold"); F("weapon", (0, 9.6, 0), 4, 1.8, 180, ("red", "fire"), bend=0, n=2)
