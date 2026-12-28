"""Camio's second look, his own (not in Magi): the crow who understands every voice. A black hood with a crow's beak over the brow, layers of black feathers on the shoulders that hang along the arms like half-open wings, a long feathered coat, a string of small bells and found things at the belt, blue light where a sound is caught. No wings on the back."""
import math
from djinn_blocky_focalor import plume
from djinn_blocky_parts import *


def build(s):
    B, L = s.box, s.limb; S = pair(B); A, Q = ("crow", "crow", "raven"), ("raven", "crow", "azure")
    f = lambda p, at, ln, w, a, m=A, **k: plume(s, p, at, ln, w, a, m, quill=False, bend=k.pop("bend", 0), **k)
    B("helm", (-4.6, -9, -4.6), (4.6, -7.2, 4.7), "crow"); B("helm", (-3.8, -10.2, -3.6), (3.8, -8.8, 4), "crow"); B("helm", (-4.6, -7.4, 4), (4.6, -.2, 4.9), "crow"); S("helm", (4, -7.4, -4), (4.8, .2, 4.6), "crow")
    B("crest", (-2.7, -9.8, -6.4), (2.7, -7.6, -4), "jet"); B("crest", (-2, -9.6, -8.6), (2, -7.6, -6), "jet"); B("crest", (-1.3, -9, -10.6), (1.3, -7.2, -8.2), "silver"); B("crest", (-.8, -8.2, -11.8), (.8, -6.2, -10.2), "silver"); B("crest", (-2, -8.4, -8.4), (2, -8.1, -5), "aqua"); S("crest", (2.5, -9.4, -5.8), (3, -8.4, -4.7), "aqua")
    for k in range(5): f("crest", ((k - 2) * 1.1, -9.6, -2.6 + abs(k - 2) * .6), 5.4 - abs(k - 2) * .7, 1.9, (k - 2) * 15, Q if k % 2 == 0 else A)
    for row in range(3):
        for k in range(5 - row % 2): x = (k - (4 - row % 2) / 2) * 2.1; f("helm", (x, -8 + row * 2.8, 4.9 + (2 - row) * .3 + (k % 2) * .25), 6.6, 2.7, 180 - x * 4, Q if (k + row) % 3 == 0 else A)
    S("helm", (4.4, -2, -4.6), (5, 1.8, -3), "crow", (("z", 8),))
    # ---- coat with a breast of small feathers, a chain of caught voices
    torso(s, "crow", "steel", "jet", side="crow")
    for x in (-1, 1):
        for row in range(3):
            for k in range(3): f("chest", (x * (.8 + k * 1.5), -1.4 + row * 1.5, -3.6 + k * .45 - row * .08), 4.2 + row * .4, 2, 180 - x * (5 + k * 14), Q if (row + k) % 3 == 0 else A)
        for k in range(4): f("chest", (x * (1.4 + k * 1.5), -1.4, 2.6 + (k % 2) * .4), 7.6 - k * .3, 2.8, 180 - x * (4 + k * 8), A, r=(("x", -6),))
    B("chest", (-.5, 6.6, -3), (.5, 9.4, -2.6), "steel"); stone(B, "chest", (0, 5.4, -3.8), 1.5, "aqua", "steel")
    # ---- the skirt of the coat in feathers, longest behind
    B("belt", (-4.5, 9.3, -2.6), (4.5, 10.9, 2.6), "ram", trim="steel"); stone(B, "belt", (0, 10.1, -3.2), 1.3, "aqua", "steel")
    for x in (-1, 1):
        for k, (px, z, ln) in enumerate(((1.6, -3, 7), (3.4, -2.8, 8.4), (4.6, -1.2, 9.4), (4.8, .8, 10.4), (4, 2.7, 11.4), (2.4, 3, 12), (.8, 3.1, 12.4))): f("belt", (x * px, 10.6, z), ln, 2.9, 180 - x * (3 + px * 2.2), Q if k % 2 else A)
        for k in range(3): f("belt", (x * (1 + k * 1.5), 10.6, 3.6), 7, 2.6, 180 - x * (4 + k * 4), A)
    for x, m, h in ((-3.7, "gold", 12.4), (-2.6, "aqua", 13.4), (2.4, "gold", 13), (3.6, "silver", 12.2)): B("belt", (x - .1, 10.6, -3.9), (x + .1, h, -3.7), "steel"); B("belt", (x - .6, h, -4.3), (x + .6, h + 1.1, -3.3), m); B("belt", (x - .85, h + .9, -4.5), (x + .85, h + 1.4, -3.1), m)
    # ---- arms: three rows of feathers down the outside, like half-open wings
    B("pauldron_l", (-1.4, -3.2, -2.8), (3.7, -1, 2.8), "crow", (("z", 9),), trim="steel")
    for row in range(2):
        for k in range(5): f("pauldron_l", (1.8 + row * 1, -2.6 + row * 1.7, -2.4 + k * 1.2), 6, 2.3, 148 - row * 4, Q if (k + row) % 3 == 0 else A)
    B("vambrace_l", (-1.2, 1, -2.2), (3.2, 7.4, 2.2), "jet"); ring(B, "vambrace_l", -1.2, 3.2, -2.2, 2.2, 6.6, 1.3, "steel", .3)
    for k in range(6): f("vambrace_l", (3, 1.2 + k * 1.25, -.8 + k * .5), 9.4 - k * .7, 2.4, 160 - k * 5, Q if k % 2 else A, r=(("x", 10 + k * 3),))
    stone(B, "vambrace_l", (1, 7.2, -2.8), .8, "aqua", "steel", .7); hand(B, "jet", "steel", "crow", 1.4)
    rows(B, "greave_l", (1.4, 3.2), ("jet", "crow"), .3, x=(-2.15, 2.15)); rows(B, "greave_l", (5.2, 7, 8.8), ("steel", "crow", "steel"), .05, x=(-2, 2), z=2.05)
    for k in range(3): f("greave_l", (2.1, 5.6 - k * .4, -1 + k * 1.1), 4.4, 2, 152 - k * 8, A)
    foot(B, "steel", "jet", "jet", 1.6); mirror(s)
    B("tail_seg", (-2, -.45, -.6), (2, .45, 6.4), "crow"); B("tail_tip", (-3.2, -.5, -1), (3.2, .5, 6), "crow"); B("tail_tip", (-4.4, -.4, 4), (4.4, .4, 9), "raven"); S("tail_tip", (1.6, -.3, 8), (4.8, .3, 13), "crow", (("y", 9),)); B("tail_tip", (-1.2, -.3, 8), (1.2, .3, 14), "azure")


SLEEVE = "jet"
HELD = 1.8, 4


def weapon(s):
    """The quill staff: one giant raven's feather whose shaft is the staff; the cut nib at the foot still holds blue ink that rings."""
    B, L = s.box, s.limb; shaft(B, -6, 13, ("jet", "crow"), "steel", 6, .72)
    L("weapon", [(0, -5, 0), (.3, -11, 0), (.1, -17, 0), (-1.4, -22.6, 0), (-3.6, -26, 0)], [1.4, 1.2, .9, .6], ["steel", "steel", "claw"], .9)
    for q in (-1, 1):
        for k in range(8): t = k / 7; y = -7 - k * 2.3; x = -(max(0, t - .6) * 5) ** 2 * .5; plume(s, "weapon", (x + q * .3, y, 0), 6.8 - abs(t - .35) * 4 - (q > 0) * .6, 2.5, q * (38 - t * 16), (("raven", "crow", "azure") if k % 3 == 1 else ("crow", "raven", "crow")), quill=False, bend=q * 5, r=())
    plume(s, "weapon", (-3, -24.6, 0), 5, 2.2, -36, ("raven", "azure"), quill=False, bend=-6)
    B("weapon", (-1.3, -6.4, -1.3), (1.3, -4.2, 1.3), "steel"); B("weapon", (-.9, -6.2, -1.7), (.9, -4.4, 1.7), "aqua", (("z", 45),))
    for q in (-1, 1): L("weapon", [(0, -4.6, 0), (q * 2.6, -3.8, 0), (q * 3, -2, 0)], [.8, .6], ["steel"]); B("weapon", (q * 3 - .8, -2.2, -.8), (q * 3 + .8, -.6, .8), "gold"); B("weapon", (q * 3 - 1.1, -.8, -1.1), (q * 3 + 1.1, -.2, 1.1), "gold")
    L("weapon", [(0, 12.8, 0), (0, 15.4, 0), (0, 18.4, 0)], [2, 1.1], ["steel", "aqua"], .6)
