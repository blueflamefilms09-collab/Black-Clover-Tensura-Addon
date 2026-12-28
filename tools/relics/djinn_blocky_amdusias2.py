"""Amdusias' second look, his own (not in Magi): the maestro. One long turned horn on the brow, a tied mane of lilac hair, a conductor's coat with swallow tails, a white shirt front with a ruffle, the five lines of a stave round his sleeves and coat hem, organ pipes standing on the left shoulder only."""
from djinn_blocky_parts import *


def note(B, p, x, y, z, m="hush", d=.25): B(p, (x - .6, y, z - d), (x + .6, y + .9, z + d), m); B(p, (x + .3, y - 2.2, z - d), (x + .65, y + .2, z + d), m); B(p, (x + .3, y - 2.4, z - d), (x + 1.4, y - 1.8, z + d), m)


def build(s):
    B, L = s.box, s.limb; S = pair(B)
    B("helm", (-4.35, -8.8, -4.35), (4.35, -7, 4.4), "alicorn"); B("helm", (-4.35, -7.1, 4), (4.35, -.6, 4.7), "alicorn"); S("helm", (4, -7.2, -2.4), (4.6, -1, 4.2), "alicorn"); S("helm", (3.9, -1.2, -2.2), (4.7, 2.2, -.8), "lilac")
    for k in range(4): B("crest", (-4.3 + k * 2.3 - (k > 1) * .2, -8.4, -5), (-2 + k * 2.3, -5.8 - (k % 2) * .7, -4.2), "lilac", (("z", 14 - k * 10),))
    B("helm", (-1.6, -4.4, 4.4), (1.6, -2.6, 6.4), "sash", trim="gold"); L("helm", [(0, -3.4, 6), (.6, 1.4, 7.4), (-.4, 6.4, 7.2), (.4, 11.4, 7.8), (0, 15, 7.2)], [3, 3.4, 2.8, 1.6], ["alicorn", "lilac", "alicorn", "hush"], .8)              # the tied mane
    y, w = -7.8, 2.1
    for k in range(7): B("crest", (-w / 2, y - 2, -5.4 - k * .5), (w / 2, y + .1, -5.4 - k * .5 + w), "alicorn" if k % 2 else "silver", (("y", k * 26),)); y -= 1.8; w *= .84
    B("crest", (-1.6, -8.4, -5.6), (1.6, -7, -4), "gold"); B("crest", (-.3, y - 1.2, -8.9), (.3, y + .2, -8.3), "hush"); S("ears", (4.4, -6.4, -.4), (5.2, -4, 1), "lilac", (("z", 18),)); S("ears", (4.8, -8.4, -.1), (5.4, -6.2, .7), "alicorn", (("z", 18),))
    # ---- the coat: open over a white shirt, a ruffle, gold buttons, high collar
    B("chest", (-4.3, .6, -2.35), (4.3, 9.4, 2.5), "sash"); B("chest", (-2.4, .8, -2.9), (2.4, 9.2, -2.3), "ermine"); S("chest", (1.5, .6, -3.3), (4.5, 9.6, -2.2), "dusk", (("z", -4), ("y", 5)), (3, 0, -2.6), trim="gold")
    for k in range(4): B("chest", (-1.7 + k * .25, -.2 + k * 1.15, -3.7 + k * .15), (1.7 - k * .25, 1.2 + k * 1.15, -2.8), "ermine", (("z", (-1) ** k * 6),))
    for k in range(3): S("chest", (2, 5 + k * 1.5, -3.6), (2.8, 5.8 + k * 1.5, -3.1), "gold")
    S("chest", (1.2, -2, -3.2), (5, .8, -2.4), "dusk", (("z", 16), ("y", -12)), (1.2, .8, -3), trim="gold"); B("chest", (-4.8, -2.6, 2.4), (4.8, .8, 3.2), "dusk", trim="gold"); S("chest", (4.3, -2.2, -2.6), (5, .8, 2.8), "dusk", trim="gold"); stone(B, "chest", (0, .4, -4), 1.2, "hush")
    B("chest", (-4.4, .5, 2), (4.4, 9.4, 2.8), "dusk", trim="gold")
    for k in range(5): B("chest", (-3.9, 2 + k * 1.2, 2.7), (3.9, 2.25 + k * 1.2, 2.95), "hush")
    for x, y in ((-2.6, 4.2), (0, 3), (2.2, 5.4)): note(B, "chest", x, y, 3)
    # ---- swallow tails
    B("belt", (-4.4, 9.2, -2.5), (4.4, 10.6, 2.5), "sash", trim="gold"); S("belt", (.4, 9.4, -3), (4, 12, -2.4), "ermine", (("z", -16),), (.4, 9.4, -2.7), trim="gold")
    for k in range(3): S("belt", (.15 + k * .2, 10.4 + k * 4.2, 2.7 + k * .5), (4.4 - k * .75, 15 + k * 4.2, 3.2 + k * .5), "dusk", (("z", -3),), (.2, 10.4, 3), trim="gold" if k == 2 else None); S("belt", (.25 + k * .2, 10.4 + k * 4.2, 2.45 + k * .5), (4.2 - k * .75, 14.8 + k * 4.2, 2.7 + k * .5), "alicorn", (("z", -3),), (.2, 10.4, 3))
    for k in range(5): S("belt", (.7, 15.4 + k * .8, 3.6 + k * .1), (3.5 - k * .1, 15.65 + k * .8, 4.1 + k * .1), "hush", (("z", -3),), (.2, 10.4, 3))
    S("belt", (4.3, 10.4, -1), (4.9, 16, 2.9), "dusk", (("z", -8),), (4.4, 10.4, 0), trim="gold")
    # ---- arms: a puffed shoulder, stave lines, a lace cuff, white gloves
    B("pauldron_l", (-1.4, -3.3, -2.9), (3.9, .6, 2.9), "dusk", (("z", 7),), trim="gold"); B("pauldron_l", (-.8, -3.9, -2.2), (3, -3, 2.2), "alicorn")
    B("vambrace_l", (-1.25, .6, -2.25), (3.25, 7, 2.25), "dusk")
    for k in range(5): B("vambrace_l", (-1.45, 1.8 + k * .85, -2.45), (3.45, 2.05 + k * .85, 2.45), "hush")
    note(B, "vambrace_l", .4, 4, -2.5); note(B, "vambrace_l", 2.2, 3.2, -2.5); ring(B, "vambrace_l", -1.4, 3.4, -2.4, 2.4, 6.6, 1.4, "gold", .2); ring(B, "gauntlet_l", -1.6, 3.6, -2.6, 2.6, 7.8, 1.2, "ermine", .5); B("gauntlet_l", (-1.2, 8.8, -2.2), (3.2, 10.6, 2.2), "ermine")
    for k in range(4): B("gauntlet_l", (1.2, 10.4, -2.2 + k * 1.14), (2.9, 12.8, -1.2 + k * 1.14), "ermine")
    rows(B, "greave_l", (.8, 2.6, 4.4), ("sash",), .05, x=(-2.1, 2.1)); rows(B, "greave_l", (6, 7.8, 9.4), ("alicorn", "silver", "alicorn"), .2, ("gold",), x=(-2.05, 2.05)); B("greave_l", (-2.5, 5.2, -2.6), (2.5, 6.4, 2.5), "gold"); stone(B, "greave_l", (0, 5.8, -2.8), 1, "hush", d=.7)
    B("greave_l", (-2.4, 10.4, -3.4), (2.4, 12.1, 2.5), "jet", trim="gold"); B("greave_l", (-1.8, 11, -4.8), (1.8, 12.1, -3.2), "jet"); B("greave_l", (-1, 10.4, -3.9), (1, 11.4, -3.2), "gold"); mirror(s)
    for k, (x, z, h) in enumerate(((.4, .9, 6.4), (1.9, 1.3, 8.4), (3.4, .9, 7), (1.1, -.6, 4.8), (2.7, -.6, 5.6))): B("pauldron_l", (x - .7, -3.4 - h, z - .7), (x + .7, -3.2, z + .7), "gold" if k % 2 else "silver", trim="gold"); B("pauldron_l", (x - .5, -3.6 - h, z - .5), (x + .5, -3.3 - h, z + .5), "hush"); B("pauldron_l", (x - .35, -4.8, z - .85), (x + .35, -4.1, z - .6), "jet")
    B("tail_seg", (-1.2, -1.2, -.6), (1.2, 1.2, 6.2), "alicorn"); B("tail_seg", (-1.6, -1.6, 1.6), (1.6, 1.6, 4.8), "lilac"); B("tail_tip", (-2.4, -2.4, -1), (2.4, 2.4, 6), "lilac"); B("tail_tip", (-1.6, -1.6, 5.6), (1.6, 1.6, 11), "alicorn"); B("tail_tip", (-.8, -.8, 10.6), (.8, .8, 14), "hush")


SLEEVE = "sash"
HELD = 1.7, 1


def weapon(s):
    """The alicorn rapier: the turned horn itself for a blade, a small lyre with light for strings as the guard."""
    B, L = s.box, s.limb; y, w = -5.6, 2.1
    for k in range(10): B("weapon", (-w / 2, y - 2.6, -w / 2), (w / 2, y, w / 2), "silver" if k % 2 else "alicorn", (("y", k * 24),)); B("weapon", (-w / 2 - .12, y - .5, -w / 2 - .12), (w / 2 + .12, y - .1, w / 2 + .12), "hush", (("y", k * 24 + 12),)) if k % 2 else None; y -= 2.45; w *= .88
    for q in (-1, 1): L("weapon", [(q * .8, -.6, 0), (q * 3.4, -2, 0), (q * 3.9, -5, 0), (q * 2.8, -7.6, 0), (q * 4, -9.6, 0)], [1.5, 1.4, 1.2, .9], ["gold"], .8)
    B("weapon", (-3.2, -7.4, -.5), (3.2, -6.4, .5), "gold")
    for x in (-1.9, -1.3, 1.3, 1.9): B("weapon", (x - .1, -6.6, -.1), (x + .1, -1, .1), "hush")
    for k in range(4): B("weapon", (-2.3, -1.6, -2.3), (2.3, -.5, 2.3), "alicorn" if k % 2 else "gold", (("y", k * 22.5),))                                    # a cup under the lyre
    for q in (-1, 1): L("weapon", [(q * 1, 6.8, 0), (q * 2.6, 8.6, .4), (q * 1.8, 11.2, -.2), (q * 3.2, 13.4, .3)], [1.7, 1.5, 1], ["lilac", "alicorn", "dusk"], .35)     # ribbons
    B("weapon", (3, -1.4, -.5), (4, 5.4, .5), "gold", (("z", 9),), (3.4, -1.4, 0))                                                                          # the knuckle bow
    B("weapon", (-1.6, -2, -1.3), (1.6, .2, 1.3), "gold"); B("weapon", (-.8, -1.7, -1.7), (.8, -.1, 1.7), "hush", (("z", 45),)); grip(B, .2, 4, "dusk", "gold", .85, 1.6); B("weapon", (-1.2, 6.6, -1.2), (1.2, 8.4, 1.2), "gold"); B("weapon", (-.7, 8.2, -.7), (.7, 9.6, .7), "hush", (("z", 45),))
