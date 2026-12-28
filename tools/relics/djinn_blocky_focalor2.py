"""Focalor's second look: his game set as it was (jade plate, gold strings, crest of feathers), and from his picture in Magi the long dark hair, the black feathers that hang from his shoulders like a cloak, the golden talons."""
import djinn_blocky_focalor as first
from djinn_blocky_parts import foot, hand, locks


def build(s):
    first.build(s)
    B, plume = s.box, first.plume
    for p in ("gauntlet_l", "gauntlet_r", "greave_r", "pauldron_r", "feather"): del s.pieces[p]
    locks(s, "raven", 14, wide=4.4, tip="jade")
    plume(s, "feather", (0, 0, 0), 19, 4.4, 0, ("raven", "raven", "raven", "jade", "mist"), eye=True, bend=3, prof=(.5, .9, 1, .9, .62, .3)); B("feather", (-.45, -.8, -.45), (.45, 1.6, .45), "gold")
    for k in range(4): plume(s, "pauldron_l", (1.8, -2 + k * .8, -2 + k * 1.3), 7.6 - k * .5, 2.6, 112 + k * 10, ("raven", "raven", "mist"), bend=9)
    hand(B, "raven", "gold", "jade", 1.3); B("gauntlet_l", (-1.6, 7.7, -2.6), (3.6, 8.5, 2.6), "gold")
    foot(B, "raven", "gold", "gold", 1.3)
    for p in ("gauntlet", "greave", "pauldron"): s.mirror(p + "_l", p + "_r")


HELD = 1.9, 3


def weapon(s):
    """A feather for a sword: a pale blade cut like a vane along a gold quill, two small wings for a guard."""
    B = s.box; pts = [(0, -4), (-.7, -9), (-1, -14), (-.9, -19), (-.2, -24), (1.2, -29), (3.2, -33)]
    for i, w in enumerate((3, 3.6, 3.9, 3.8, 3.2, 2)):
        (xa, ya), (xb, yb) = pts[i:i + 2]; s.limb("weapon", [(xa, ya, 0), (xb, yb, 0)], [w], ["mist"], .22); s.limb("weapon", [(xa + w * .3, ya, 0), (xb + w * .25, yb, 0)], [w * .4], ["jade"], .8); s.limb("weapon", [(xa, ya, 0), (xb, yb, 0)], [.6], ["gold"], 1.5)
        if i: B("weapon", (xa - w * .75, ya - 2.4, -.35), (xa - w * .2, ya - .6, .35), "white", (("z", -28),))
    B("weapon", (-.7, -13.6, -.9), (.7, -12.2, .9), "gale", (("z", 45),)); B("weapon", (-.6, -20.6, -.9), (.6, -19.4, .9), "gale", (("z", 45),))
    for x in (-1, 1):
        for k, (ln, a) in enumerate(((7, 58), (6, 82), (4.4, 106))): first.plume(s, "weapon", (x * .6, -3, 0), ln, 2.2, x * a, ("jade", "mist") if k % 2 else ("raven", "jade", "mist"), quill=k == 0, bend=-x * 5)
    B("weapon", (-1.6, -4.6, -1.4), (1.6, -1.4, 1.4), "gold", (("z", 45),)); B("weapon", (-.95, -3.95, -1.9), (.95, -2.05, 1.9), "gale", (("z", 45),))
    for k in range(5): B("weapon", (-.9, -.9 + k * 1.7, -.9), (.9, .5 + k * 1.7, .9), "raven"); B("weapon", (-1.05, .4 + k * 1.7, -1.05), (1.05, .9 + k * 1.7, 1.05), "gold")
    B("weapon", (-1.3, 7.6, -1.3), (1.3, 9.4, 1.3), "gold"); first.plume(s, "weapon", (0, 9.2, 0), 5, 1.6, 180, ("jade", "mist"), quill=False, bend=0)
