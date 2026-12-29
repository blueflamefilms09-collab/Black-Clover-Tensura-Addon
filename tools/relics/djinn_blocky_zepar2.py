"""Zepar's second look: his game set as it was (wine plate, bone horns, gongs, bat wings), and from his picture in Magi the dark mane and the shaggy arms and feet with claws of bone."""
import djinn_blocky_zepar as first
from djinn_blocky_parts import foot, hand, locks, ring


def build(s):
    first.build(s)
    B = s.box
    for p in ("vambrace_l", "vambrace_r", "gauntlet_l", "gauntlet_r", "greave_l", "greave_r"): del s.pieces[p]
    locks(s, "wine", 11, wide=4.8, tip="hide")
    for k, y in enumerate((2.6, 4.2, 5.8)): ring(B, "vambrace_l", -1.3, 3.3, -2.3, 2.3, y, 1.6, "hide", .45, "wine" if k == 1 else None)
    B("vambrace_l", (-1.75, 7, -2.75), (3.75, 7.9, 2.75), "gold"); B("vambrace_l", (3.4, 3.4, -1.2), (4.6, 6.6, 1.2), "bone", (("z", 6),), trim="gold"); B("vambrace_l", (4.3, 4.4, -.5), (5, 5.6, .5), "boom", (("z", 6),))
    hand(B, "hide", "bone", "wine", 1.2)
    B("greave_l", (-2.3, 1.4, -2.4), (2.35, 4.6, 2.3), "wine", trim="gold")
    for y in (6.2, 8): ring(B, "greave_l", -2.2, 2.2, -2.25, 2.25, y, 1.8, "hide", .45)
    B("greave_l", (-1.4, 4.4, -3.3), (1.4, 6.8, -2.4), "gold"); B("greave_l", (-.6, 5, -3.7), (.6, 6.2, -3), "boom", (("z", 45),)); B("greave_l", (-2.7, 9.7, -2.8), (2.7, 10.5, 2.8), "gold")
    foot(B, "hide", "bone", "wine", 1.2)
    for p in ("vambrace", "gauntlet", "greave"): s.mirror(p + "_l", p + "_r")


HELD = 1.6, 5


def weapon(s):
    """His axe: a gong set in the head, a stepped blade in front, a horn behind."""
    B = s.box
    for k in range(5): B("weapon", (-.8, -9 + k * 4, -.8), (.8, -5.2 + k * 4, .8), "wine" if k % 2 else "hide"); B("weapon", (-1.05, -5.6 + k * 4, -1.05), (1.05, -4.8 + k * 4, 1.05), "gold")
    B("weapon", (-1.2, -22, -1.2), (1.2, -9, 1.2), "wine", trim="gold")
    for k, (x0, x1, y0, y1) in enumerate(((1, 3.4, -18.4, -11.6), (3, 5.4, -19.6, -10.4), (5, 7.2, -21.2, -8.8), (6.8, 8.6, -23, -7))): B("weapon", (-x1, y0, -.8 + k * .18), (-x0, y1, .8 - k * .18), "silver" if k > 1 else "hide")
    B("weapon", (-9.2, -21.4, -.18), (-8.4, -8.6, .18), "pearl")
    s.limb("weapon", [(1, -15, 0), (4.4, -15.6, 0), (6.6, -13.6, 0), (7.6, -10.6, 0)], [2.4, 1.8, 1.1], ["bone"], .8); B("weapon", (1.9, -17, -1.2), (2.8, -13.6, 1.2), "gold")
    for z in (-1.3, 1.3): first.disc(s, "weapon", (0, -15, z), 2.3, .5, "gold", "wine", 8)
    s.spire("weapon", (0, -21.6, 0), 5, 2, 0, ("gold", "bone"), bend=0, n=2)
    B("weapon", (-1.4, 10.6, -1.4), (1.4, 12.6, 1.4), "gold"); B("weapon", (-.8, 12.4, -.8), (.8, 14, .8), "boom", (("z", 45),))
