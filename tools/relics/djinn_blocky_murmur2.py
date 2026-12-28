"""Murmur's second look, his own (not in Magi): the duke who drums the dead to rest. A skull crown with a crescent moon, a ribbed breast of bone, purple funeral robes in long strips, and a war drum hung on his left hip by a strap across the breast; knucklebones on cords. His sound glows a cold lavender. No wings, no ring."""
import math
from djinn_blocky_parts import *


def drum(B, p, c, r, h, ax="x", skin="bone", body="dirge"):
    """An eight-sided drum lying along x: hoops, cords, a glowing sign on each skin."""
    for a in range(0, 90, 30):
        w = r * .27 / .5
        B(p, (c[0] - h, c[1] - r, c[2] - w), (c[0] + h, c[1] + r, c[2] + w), body, (("x", a),), c); B(p, (c[0] - h, c[1] - w, c[2] - r), (c[0] + h, c[1] + w, c[2] + r), body, (("x", a),), c)
        for q in (-1, 1):
            x0, x1 = sorted((c[0] + q * (h - .7), c[0] + q * (h + .25)))
            B(p, (x0, c[1] - r - .4, c[2] - w - .1), (x1, c[1] + r + .4, c[2] + w + .1), "gold", (("x", a),), c); B(p, (x0, c[1] - w - .1, c[2] - r - .4), (x1, c[1] + w + .1, c[2] + r + .4), "gold", (("x", a),), c)
            x0, x1 = sorted((c[0] + q * h, c[0] + q * (h + .45))); B(p, (x0, c[1] - r * .84, c[2] - w * .8), (x1, c[1] + r * .84, c[2] + w * .8), skin, (("x", a),), c); B(p, (x0, c[1] - w * .8, c[2] - r * .84), (x1, c[1] + w * .8, c[2] + r * .84), skin, (("x", a),), c)
    for q in (-1, 1): x0, x1 = sorted((c[0] + q * (h + .4), c[0] + q * (h + .65))); B(p, (x0, c[1] - r * .34, c[2] - r * .34), (x1, c[1] + r * .34, c[2] + r * .34), "hush", (("x", 45),), c)


def build(s):
    B, L, P = s.box, s.limb, s.spire; S = pair(B)
    # ---- the hood and the skull upon it
    B("helm", (-4.5, -8.6, -4.4), (4.5, -7, 4.7), "dirge"); B("helm", (-4.5, -7.2, 4), (4.5, 1.6, 4.8), "dirge", trim="gold"); S("helm", (4, -7.2, -3.4), (4.8, 1.4, 4.6), "dirge", trim="gold")
    B("crest", (-3.4, -12, -4.9), (3.4, -8.2, 1.4), "bone"); B("crest", (-2.7, -13, -4), (2.7, -11.8, .8), "bone"); B("crest", (-2.5, -8.4, -5), (2.5, -6.9, -4.2), "bone"); S("crest", (.7, -10.8, -5.15), (2.6, -9.2, -4.8), "jet"); S("crest", (1.2, -10.5, -5.35), (2.1, -9.6, -5), "hush"); B("crest", (-.5, -9, -5.15), (.5, -8.2, -4.8), "jet")
    for k in range(-2, 2): B("crest", (k * 1.2 + .45, -8.1, -5.2), (k * 1.2 + .7, -7, -4.9), "jet")
    for q in (-1, 1): L("crest", [(q * .8, -13.4, -2), (q * 4.2, -14.4, -2), (q * 6, -17.4, -2), (q * 5.4, -20.6, -2), (q * 3.4, -22.6, -2)], [2, 2.2, 1.7, .9], ["gold", "gold", "gold", "hush"], .55)
    B("crest", (-1.1, -14.4, -3), (1.1, -12.4, -.9), "gold"); stone(B, "crest", (0, -13.4, -3), 1, "hush"); S("ears", (4.8, -4.4, -.4), (5.2, 1, .4), "gold"); S("ears", (4.4, 1, -.7), (5.6, 2.2, .7), "bone", (("x", 45),))
    # ---- ribs of bone over the robe; the strap of the drum
    torso(s, "dirge", "gold", "sash", side="sash"); B("chest", (-.7, 1.4, -3.5), (.7, 8.8, -2.8), "bone")
    for k in range(4): S("chest", (.5, 2 + k * 1.7, -3.6 + k * .08), (4.4 - k * .5, 2.9 + k * 1.7, -2.8), "bone", (("z", -10),), (0, 2.4 + k * 1.7, -3.2)); S("chest", (4 - k * .4, 1.4 + k * 1.7, -3.2), (4.7 - k * .3, 2.6 + k * 1.7, -1), "bone")
    B("chest", (-3, 2.5, -2.95), (3, 8, -2.8), "hush"); S("chest", (.2, -1.5, -3.4), (4.9, .9, 3.2), "dirge", (("z", 9),), (0, 0, 0), trim="gold"); L("chest", [(-4, -.8, -3.6), (0, 4.6, -4), (4.6, 9.8, -3)], [1.5, 1.5], ["ram"], .35); L("chest", [(-4, -.8, 2.9), (4.6, 9.8, 2.9)], [1.5], ["ram"], .35); stone(B, "chest", (0, .4, -3.9), 1.3, "hush")
    for x in (-3, -1, 1, 3): B("chest", (x - 1.2, .6, 2.6), (x + 1.2, 20 - abs(x) * .8, 3.1), "dirge", (("x", 6), ("z", -x * 1.4)), (x, .6, 2.8), trim="gold"); B("chest", (x - .3, 5, 3.4), (x + .3, 12, 3.7), "hush", (("x", 6), ("z", -x * 1.4)), (x, .6, 2.8)) if abs(x) == 1 else None
    # ---- robe in strips; the drum on the hip; knucklebones
    B("belt", (-4.5, 9.2, -2.6), (4.5, 10.9, 2.6), "sash", trim="gold"); stone(B, "belt", (-1, 10, -3.2), 1.4, "hush")
    for k, (x, z, ln) in enumerate(((-3.6, -2.9, 10.6), (-2.1, -3.1, 11.4), (-.6, -3, 10.2), (.9, -3.1, 11.2), (2.4, -2.9, 9), (-3, 2.8, 10.4), (-1, 2.9, 11), (1, 2.9, 11), (3, 2.8, 10.4))): B("belt", (x - .8, 10.8, z - .25), (x + .8, 10.8 + ln, z + .25), "dirge" if k % 2 else "sash", (("x", 5 if z > 0 else -4), ("z", -x * 1.6)), (x, 10.8, z), trim="gold")
    for z in (-1.4, 1.2): B("belt", (-5, 10.8, z - 1.2), (-4.4, 20.6, z + 1.2), "dirge", (("z", 7),), (-4.4, 10.8, 0), trim="gold")
    drum(B, "belt", (6.4, 12.4, .4), 3.7, 1.7)
    for x, h in ((-3.4, 13.6), (-2.6, 14.8), (.8, 14)): B("belt", (x - .1, 10.8, -3.9), (x + .1, h, -3.7), "ram"); B("belt", (x - .45, h, -4.2), (x + .45, h + 1.5, -3.4), "bone"); B("belt", (x - .65, h + 1.1, -4.3), (x + .65, h + 1.7, -3.3), "bone")
    # ---- arms: hanging sleeves, bone hands
    B("pauldron_l", (-1.4, -3.4, -2.9), (3.9, -1, 2.9), "dirge", (("z", 9),), trim="gold"); B("pauldron_l", (.4, -5, -1.7), (3.4, -2.8, 1.5), "bone"); B("pauldron_l", (.8, -4.4, -1.95), (1.6, -3.6, -1.6), "jet"); B("pauldron_l", (2.2, -4.4, -1.95), (3, -3.6, -1.6), "jet"); B("pauldron_l", (-.2, -1.4, -2.7), (4, 1.4, 2.7), "sash", (("z", 9),), trim="gold")
    B("vambrace_l", (-1.25, 1, -2.25), (3.25, 6.4, 2.25), "dirge"); ring(B, "vambrace_l", -1.4, 3.4, -2.4, 2.4, 3, .8, "gold", .1); B("vambrace_l", (-1.6, 5.4, -2.7), (3.8, 8, 2.9), "dirge", trim="gold"); B("vambrace_l", (1.8, 7.6, -2.5), (3.9, 11.6, 2.9), "dirge", (("z", -6),), (3, 7.6, 0), trim="gold"); B("vambrace_l", (-.6, 5.6, -2.95), (2.6, 6, -2.65), "hush"); hand(B, "bone", "bone", "sash", .7)
    rows(B, "greave_l", (1.4, 3.2), ("sash",), .1, x=(-2.1, 2.1)); rows(B, "greave_l", (5.4, 7.2, 9), ("dirge", "bone", "dirge"), .25, ("gold", None, "gold"), x=(-2.1, 2.1)); stone(B, "greave_l", (0, 6, -2.8), 1, "hush", d=.7); foot(B, "bone", "bone", "sash", .8); mirror(s)
    B("tail_seg", (-.8, -.8, -.6), (.8, .8, 6.2), "bone"); B("tail_seg", (-1.3, -1.3, .6), (1.3, 1.3, 2.6), "bone"); B("tail_seg", (-1.1, -1.1, 4), (1.1, 1.1, 5.4), "bone"); B("tail_seg", (-.3, -2.4, 1), (.3, -1, 2.2), "bone"); B("tail_tip", (-1.2, -1.2, -1), (1.2, 1.2, 4), "bone"); B("tail_tip", (-2, -.6, 3.4), (2, .6, 8), "dirge"); B("tail_tip", (-1, -.5, 7.6), (1, .5, 12), "hush")


SLEEVE = "sash"
HELD = 1.6, 4


def weapon(s):
    """The death drum mace: the head is a small war drum struck with its own skin, bone studs round the hoops, a bell and a crescent on the grip."""
    B, L, P = s.box, s.limb, s.spire; shaft(B, -8, 5.6, ("sash", "dirge"), "gold", 4, .85); drum(B, "weapon", (0, -14, 0), 5.4, 3.7)
    for k in range(8): a = math.radians(k * 45 + 22.5); P("weapon", (0, -14 - math.cos(a) * 5.2, math.sin(a) * 5.2), 2.4, 1.7, 0, ("bone", "bone"), "x", bend=0, n=2) if k in (0, 7) else B("weapon", (-.9, -14 - math.cos(a) * 5.9 - .8, math.sin(a) * 5.9 - .8), (.9, -14 - math.cos(a) * 5.9 + .8, math.sin(a) * 5.9 + .8), "bone")
    B("weapon", (-1.6, -21.6, -1.6), (1.6, -19.2, 1.6), "gold"); 
    for q in (-1, 1): L("weapon", [(q * .4, -21, 0), (q * 2.6, -22, 0), (q * 3.2, -24.4, 0), (q * 2, -26.4, 0)], [1.6, 1.4, .7], ["gold", "gold", "hush"], .6)
    B("weapon", (-1.6, -8.8, -1.6), (1.6, -6.6, 1.6), "gold"); B("weapon", (-1, -8.6, -2), (1, -6.8, 2), "hush", (("z", 45),)); B("weapon", (-1.1, 0, -1.1), (1.1, .5, 1.1), "bone")
    grip(B, 5.4, 3, "ram", "gold", .95, 1.6); B("weapon", (-1.5, 10, -1.5), (1.5, 11.6, 1.5), "bone"); B("weapon", (-1.1, 11.4, -1.1), (1.1, 12.8, 1.1), "bone")
    for x in (-1, 1): L("weapon", [(0, -6, 0), (x * 2.6, -4.4, 0)], [.35], ["ram"]); B("weapon", (x * 2.6 - .5, -4.6, -.5), (x * 2.6 + .5, -2.8, .5), "bone")
