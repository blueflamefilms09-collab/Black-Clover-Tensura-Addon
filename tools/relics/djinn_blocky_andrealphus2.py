"""Andrealphus' second look, his own (not in Magi): the peacock of the stars. A slim blue neck of scales, a crown of thin plumes, and the train of eyed feathers that hangs from his hips to the ground and spreads a little behind him. Stars in the eyes of the feathers. No wings, no ring."""
import math
from djinn_blocky_focalor import plume
from djinn_blocky_parts import *


def eye(s, piece, at, ln, w, a, r=(), z=.45):
    """A train feather: a thin stem of green and gold barbs, a round eye with a star in it."""
    x, y, zz = at; B = s.box; rr = (("z", a), *r)
    B(piece, (x - .3, y - ln, zz - .16), (x + .3, y, zz + .16), "gold", rr, at)
    for k in range(3): h = ln * (.2 + k * .2); B(piece, (x - w * (.3 + k * .06), y - h - ln * .2, zz - .1), (x + w * (.3 + k * .06), y - h, zz + .1), "teal" if k % 2 else "peacock", rr, at)
    B(piece, (x - w * .52, y - ln - w * .1, zz - .2), (x + w * .52, y - ln + w, zz + .2), "gold", rr, at); B(piece, (x - w * .38, y - ln + w * .08, zz - z * .8), (x + w * .38, y - ln + w * .84, zz + z * .8), "peacock", rr, at)
    B(piece, (x - w * .22, y - ln + w * .24, zz - z), (x + w * .22, y - ln + w * .68, zz + z), "azure", rr, at); B(piece, (x - w * .1, y - ln + w * .36, zz - z - .1), (x + w * .1, y - ln + w * .56, zz + z + .1), "star", rr, at)


def build(s):
    B, L = s.box, s.limb; S = pair(B)
    frame(B, "azure", "gold"); B("helm", (-4.4, -.8, 3.6), (4.4, 1.6, 4.6), "azure"); locks(s, "azure", 12, wide=4.2, tip="peacock", n=5)
    B("crest", (-4.7, -7.9, -5), (4.7, -6.8, -4.2), "gold"); B("crest", (-2, -7, -5), (2, -5.6, -4.2), "azure"); stone(B, "crest", (0, -7.3, -5.1), 1.4, "star")
    for k in range(-3, 4): r = math.radians(k * 15); ln = 9.4 - abs(k) * .7; L("crest", [(k * .55, -8.2, -3.8), (k * .55 + math.sin(r) * ln, -8.2 - math.cos(r) * ln, -3 + abs(k) * .2)], [.55], ["gold"]); c = (k * .55 + math.sin(r) * ln, -8.2 - math.cos(r) * ln, -3 + abs(k) * .2); B("crest", (c[0] - 1, c[1] - 1, c[2] - .5), (c[0] + 1, c[1] + 1, c[2] + .5), "peacock", (("z", 45),)); B("crest", (c[0] - .5, c[1] - .5, c[2] - .75), (c[0] + .5, c[1] + .5, c[2] + .75), "star", (("z", 45),))
    # ---- scales on the breast, a gorget of gold
    torso(s, "azure", "gold", "night", side="peacock")
    for row in range(5):
        for i in range(5 - row % 2): x = (i - (4 - row % 2) / 2) * 1.75; B("chest", (x - .85, .8 + row * 1.2, -3.35 + row * .1), (x + .85, 2.7 + row * 1.2, -2.7 + row * .1), ("azure", "peacock", "teal")[(row + i) % 3], (("x", -9),), (x, .8 + row * 1.2, -3), trim="gold" if (row + i) % 3 == 0 else None)
    S("chest", (.1, -1.6, -3.3), (4.8, .6, 3.1), "gold", (("z", 9),), (0, 0, 0)); stone(B, "chest", (0, .6, -3.8), 1.5, "star")
    # ---- the skirt, slim in front; the train behind
    skirt(s, "peacock", "azure", "night", "gold", 9.4, "star", "gold")
    for row, (n, ln, w, z) in enumerate(((7, 19.5, 4, 5.4), (6, 14.5, 3.6, 4.5), (5, 9.6, 3.2, 3.7))):
        for k in range(n): t = k - (n - 1) / 2; a = 180 - t * (15 - row * .6); eye(s, "belt", (t * .7, 9.4 + abs(t) * .1, z - abs(t) * .22 + (k % 2) * .3), ln - abs(t) * (1.4 - row * .2) + 1.6 * (abs(t) > 1.5), w, a, (("x", 13 - row * 2),))
    B("belt", (-2.6, 8.6, 2.6), (2.6, 11, 4.6), "gold"); stone(B, "belt", (0, 9.8, 4.4), 1.2, "star", d=-.8)
    # ---- arms: feather caps, blue scales, gold hands
    shoulder(B, "azure", "gold", 2)
    for k in range(4): plume(s, "pauldron_l", (2.2, -2.6 + (k % 2) * .4, -1.9 + k * 1.25), 6.4, 2.1, 146 + (k % 2) * 10, ("peacock", "teal") if k % 2 else ("azure", "peacock"), bend=4)
    rows(B, "vambrace_l", (2.6, 4.3, 6), ("azure", "peacock", "azure"), .3, ("gold",)); eye(s, "vambrace_l", (3.7, 7.8, 0), 7, 2.6, 18, (("y", 90),)); hand(B, "gold", "claw", "azure", .8)
    rows(B, "greave_l", (1.4, 3.2, 6.4, 8.2), ("night", "night", "azure", "peacock"), .3, (None, None, "gold", "gold"), x=(-2.15, 2.15)); B("greave_l", (-2.4, 5, -2.8), (2.4, 6.6, 2.5), "gold"); stone(B, "greave_l", (0, 5.8, -3), 1.1, "star", d=.8); foot(B, "gold", "claw", "azure", 1); mirror(s)


SLEEVE = "azure"
HELD = 2.1, 7


def weapon(s):
    """The starfall lance: a narrow blue spike in five steps with starlight down its middle, a half fan of eyed feathers for a guard."""
    B = s.box; shaft(B, -8, 16, ("azure", "night"), "gold", 7)
    for k, w in enumerate((3.2, 2.7, 2.2, 1.6, .9)): B("weapon", (-w / 2, -13.8 - k * 4, -w / 2), (w / 2, -9.6 - k * 4, w / 2), "silver" if k % 2 else "azure", trim="gold" if k < 4 else None)
    for k, w in enumerate((3.2, 2.7, 2.2, 1.6)): B("weapon", (-w / 2 - .25, -13.2 - k * 4, -.3), (w / 2 + .25, -10.6 - k * 4, .3), "star"); B("weapon", (-.3, -13.2 - k * 4, -w / 2 - .25), (.3, -10.6 - k * 4, w / 2 + .25), "star")
    for k, a in enumerate((-81, -54, -27, 27, 54, 81)): eye(s, "weapon", (0, -7.6, (k % 2) * .5 - .25), 9 - abs(a) * .02, 2.9, a, z=.5)
    B("weapon", (-1.7, -9.8, -1.7), (1.7, -6.4, 1.7), "gold"); stone(B, "weapon", (0, -8, -1.6), 1.2, "star"); B("weapon", (-.7, -8.7, 1), (.7, -7.3, 2.4), "star", (("z", 45),)); s.spire("weapon", (0, 15.8, 0), 4, 1.7, 180, ("gold", "silver"), bend=0, n=2)
