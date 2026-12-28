"""Shax' second look, his own (not in Magi): the silencer. A white dove's hood, a cloth bound over the mouth, a cloak that is two folded wings lying round the shoulders and down the back, a bell without a clapper on the breast. Pale grey and white; the only light is what is left of a sound."""
import math
from djinn_blocky_focalor import plume
from djinn_blocky_parts import *


def build(s):
    B, L = s.box, s.limb; S = pair(B); W, G = ("ermine", "ermine", "dove"), ("dove", "dove", "ermine")
    B("helm", (-4.5, -9, -4.5), (4.5, -7, 4.5), "ermine"); B("helm", (-4.5, -7.1, 4), (4.5, 0, 4.8), "ermine"); S("helm", (4, -7.2, -3), (4.7, .2, 4.4), "ermine"); B("helm", (-3.4, -10, -3.4), (3.4, -8.8, 3.6), "ermine")
    B("crest", (-3, -9.4, -5.6), (3, -7.2, -4.2), "ermine"); B("crest", (-1.4, -8.8, -7.2), (1.4, -7.4, -5.2), "straw"); B("crest", (-.8, -8.2, -8.4), (.8, -7.2, -7), "straw"); S("crest", (1.9, -9.2, -5.9), (2.8, -8.4, -5.3), "jet")          # the dove looks out over his brow
    for row in range(3):                                                            # feathers lying down the back of the hood
        for k in range(5): plume(s, "helm", ((k - 2) * 1.9, -8.6 + row * 2.8, 4.8 + (k % 2) * .3 + (2 - row) * .3), 5.6, 2.5, 180 - (k - 2) * 7, G if (k + row) % 2 else W, quill=False, bend=0)
    for x in (-1, 1):
        for k in range(3): plume(s, "ears", (x * 4.5, -5.4 + k * 2, .4 + k * .7), 6 - k * .6, 2, x * (70 + k * 18), G if k % 2 else W, quill=False, bend=x * 5)
    # ---- the cloth over the mouth: a knot behind, a sealed seam in front
    B("crest", (-4.35, -2.9, -4.75), (4.35, .3, -4.1), "silver"); B("crest", (-3.4, .1, -4.6), (3.4, 1.4, -3.6), "silver"); S("crest", (4, -2.7, -4.4), (4.8, -.4, 4.4), "silver"); B("crest", (-2.4, -1.7, -5), (2.4, -1.1, -4.6), "dove")
    for k in range(-1, 2): B("crest", (k * 1.4 - .25, -2.3, -5.1), (k * 1.4 + .25, -.5, -4.6), "dove")
    # ---- body
    torso(s, "ermine", "silver", "dove", side="dove"); B("chest", (-1.8, 2, -4.4), (1.8, 4.4, -2.8), "silver"); B("chest", (-2.4, 4.2, -4.8), (2.4, 5.2, -2.7), "silver"); B("chest", (-.7, 1, -3.9), (.7, 2.2, -2.9), "silver"); B("chest", (-1.6, 5, -4.3), (1.6, 5.5, -3), "hush")
    for x in (-1, 1):
        for row in range(3):
            for k in range(4 - (row == 2)): plume(s, "chest", (x * (.9 + k * 1.35), -1 + row * 1.3, -3.4 + k * .5 - row * .1), 4.4 + row * .4, 1.9, 180 - x * (4 + k * 13), W if (row + k) % 2 else G, quill=False, bend=0)
        for k in range(5): plume(s, "chest", (x * (.5 + k * 1.25), 0 + k * .3, 3 + (k % 2) * .4), 20 - k * 1.6, 3, 180 - x * (2 + k * 3.4), W if k % 2 else G, quill=False, bend=0, r=(("x", -6),))           # the folded wings
        for k in range(4): plume(s, "chest", (x * (.8 + k * 1.5), -.6, 3.7), 8.4 - k * .4, 2.8, 180 - x * (3 + k * 8), W, quill=False, bend=0, r=(("x", -6),))
    skirt(s, "ermine", "dove", "dove", "silver", 7.4, "hush", "silver")
    for x in (-1, 1):
        for k in range(4): plume(s, "belt", (x * (1.8 + k * .9), 10.8, -3.2 + k * 1.1), 8.4 + k * .5, 2.4, 180 - x * (4 + k * 4), G if k % 2 else W, quill=False, bend=0)
    # ---- arms under a fall of feathers
    B("pauldron_l", (-1.3, -3.1, -2.7), (3.6, -1.2, 2.7), "ermine", (("z", 9),), trim="silver")
    for row in range(2):
        for k in range(5): plume(s, "pauldron_l", (2 + row * .7, -2 + row * 2.4, -2.2 + k * 1.1), 6.6, 2, 158 - row * 6, W if (k + row) % 2 else G, quill=False, bend=3)
    rows(B, "vambrace_l", (3, 4.7, 6.4), ("dove", "ermine", "ermine"), .2, ("silver",)); B("gauntlet_l", (-1.4, 7.9, -2.4), (3.4, 10.4, 2.4), "ermine", trim="silver")
    for k in range(4): B("gauntlet_l", (1.3, 10.2, -2.4 + k * 1.24), (3.1, 12, -1.3 + k * 1.24), "ermine"); B("gauntlet_l", (1.6, 11.8, -2.2 + k * 1.24), (2.8, 13.2, -1.5 + k * 1.24), "dove")
    rows(B, "greave_l", (1.4, 3.2, 5), ("dove", "ermine", "ermine"), .3, x=(-2.15, 2.15)); rows(B, "greave_l", (7, 8.6), ("straw",), 0, x=(-1.9, 1.9), z=2.05, h=1.6)
    for k in range(3): plume(s, "greave_l", (2.2, 7 - k * .6, -.8 + k), 4.6, 1.9, 150 - k * 16, W, quill=False, bend=0)
    foot(B, "straw", "dove", "straw", 1); mirror(s)
    B("tail_seg", (-2.2, -.4, -.6), (2.2, .4, 6.4), "ermine"); B("tail_tip", (-4, -.5, -1), (4, .5, 6), "ermine"); B("tail_tip", (-5.6, -.4, 4), (5.6, .4, 9), "dove"); S("tail_tip", (2.2, -.3, 8), (6.4, .3, 12), "ermine", (("y", 10),)); B("tail_tip", (-1.8, -.3, 8), (1.8, .3, 13), "hush")


SLEEVE = "dove"
HELD = 1.4, 6


def weapon(s):
    """A war fan of eleven long feathers, steel in the quills, a little bell that cannot ring."""
    B = s.box
    for k in range(11):
        a = -75 + k * 15; x = a / 75; plume(s, "weapon", (x * .6, -2, (k % 2) * .34 - .17), 20 - abs(x) * 2.6, 4.2, a, ("dove", "ermine", "ermine", "dove") if k % 2 else ("ermine", "ermine", "ermine", "silver"), quill=False, bend=0, prof=(.4, .8, 1, .7)); s.limb("weapon", [(x * .6, -2, 0), (x * .6 + math.sin(math.radians(a)) * 15, -2 - math.cos(math.radians(a)) * 15, 0)], [.6], ["silver"])
    for a in (-60, -30, 0, 30, 60): B("weapon", (-1.7, -9.4, -.55), (1.7, -8.5, .55), "hush", (("z", a),), (0, -1.6, 0))
    B("weapon", (-1.9, -3.4, -1.2), (1.9, .2, 1.2), "silver"); B("weapon", (-1, -2.8, -1.6), (1, -.8, 1.6), "hush", (("z", 45),)); grip(B, .2, 4, "dove", "silver", .9, 1.7)
    B("weapon", (-1.2, 7, -1.2), (1.2, 8, 1.2), "silver"); B("weapon", (-1.7, 7.8, -1.7), (1.7, 10, 1.7), "silver"); plume(s, "weapon", (0, 9.6, 0), 4.6, 1.7, 180, ("ermine", "dove"), quill=False, bend=0)
