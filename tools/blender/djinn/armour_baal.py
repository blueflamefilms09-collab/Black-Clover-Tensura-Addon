"""Baal's Djinn Equip, modelled in Blender: python armour_baal.py <out dir> [draft].
From Magi's own picture of it (English wiki, Baal): a dragon of lightning. Bright blue scales over the arms, the legs and one side of the ribs, the chest bare, a golden tiara with two long horns, blue hair in a long tail of its own,
a necklace with a red tassel, a white robe open at the front under a black sash with the wheel, clawed feet and a very long scaled tail. NO wings at rest and nothing round behind the back."""
import math, os, sys
sys.dont_write_bytecode = True
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import armour_kit as K
from armour_kit import back
from mathutils import Vector as V

draft = len(sys.argv) > 2
K.start(6 if draft else 8); K.FALL = .4; K.PLAIN = True
k = K.Kit()
sin, cos, pi, rad = math.sin, math.cos, math.pi, math.radians
peak = lambda u, w=1.0: max(0.0, 1 - abs(u - .5) * 2 / w)
sq = lambda a, p=.7: (math.copysign(abs(sin(a)) ** p, sin(a)), math.copysign(abs(cos(a)) ** p, cos(a)))     # a direction round the squarish body
arm, leg = (1, 0, 0), (0, 0, 0)


def hair(mat, rows, w=1.5, side=1.0, a0=98, bow=.4, tip=None):                   # locks round the back of the head: rows of (how many, y of the root, length)
    k.skull(mat, lift=.5, a=94)
    for r, (n, y, ln) in enumerate(rows):
        for i in range(n):
            a = rad(a0 + (360 - 2 * a0) * i / (n - 1)); q = max(abs(sin(a)), abs(cos(a))); x, z = sin(a) / q * (4.35 + r * .25), cos(a) / q * (4.35 + r * .25); low = y - ln * (1 - .35 * abs(i / (n - 1) - .5) * 2) - i % 2 * 1.5; j = side * sin(i * 2.4 + r)
            k.leaf("lock", [(x, y, z), (x * 1.16 + j * .3, y * .5, z * 1.15), (x * 1.08 - j * .4, (low + y) * .3, z * 1.18 - .7), (x * 1.25 + j, low, z * 1.35 - 1.0)], w, mat, (sin(a), 0, cos(a)), (.8, 1, .9, .04), .28)


def wheel(m, dark, y=-10.6, r=1.7):                                              # the eight-spoked wheel every vessel's belt carries
    k.disc("buckle", (0, y, 3.0), r, dark, lambda v: .4, 12, 1); k.ring("rim", (0, y, 3.25), r, .34, m, 12, 4); k.gem((0, y, 3.4), .5, m)
    for i in range(4): a = i * pi / 4; k.tube("spoke", [(cos(a) * r, y + sin(a) * r, 3.5), (-cos(a) * r, y - sin(a) * r, 3.5)], .14, m, 4, True, sub=1)


def ribbon(pts, w, m, up=(0, 0, 1), edge=None):                                  # a sash end: one folded sheet
    k.leaf("ribbon", pts, w, m, up, (.7, 1, 1, .95, .7), .1, edge, .14)


def fingers(m, w=.46, ln=1.0):
    for i in range(4): z = -1.65 + i * 1.1; k.tube("claw", [(2.75, -9.6, z), (3.3, -10.7, z * 1.05), (2.9, -11.4 - ln * .7, z * 1.05), (2.0, -11.6 - ln * 1.6, z)], [w, w, w * .7, .03], m, 4, sub=1)
    k.tube("thumb", [(.4, -9.6, 2.3), (.3, -10.8, 2.8), (.6, -11.4 - ln * .7, 2.3)], [w, w * .9, .03], m, 4, sub=1)


SCALE = K.metal("scale", (56, 142, 194), .4, (160, 224, 246), .4, dark=.3)
DEEP = K.metal("deep", (30, 84, 136), .45, (110, 180, 220), .4, dark=.3)
LIGHT = K.metal("light", (128, 200, 226), .4, (214, 244, 252), .3, dark=.3)
HAIR = K.metal("hair", (36, 72, 122), .6, (96, 146, 196), .1, ribs=4.0, dark=.35, bump=.3)
GOLD = K.metal("gold", (232, 182, 70), .3, (255, 240, 170), .8, dark=.2)
ROBE = K.metal("robe", (236, 238, 246), .8, (255, 255, 255), .0, dark=.4, bump=.15)
SASH = K.metal("sash", (34, 34, 46), .8, (90, 90, 112), .0, dark=.3, bump=.15)
SKIN = K.metal("hide", (222, 176, 140), .8, (250, 214, 184), .0, dark=.3, bump=.1)
RED = K.metal("red", (190, 36, 48), .7, (240, 90, 90), .0, dark=.3)
VOLT = K.light("volt", (60, 180, 255), 1.0, (200, 244, 255))
EYE = K.light("eye", (255, 70, 60), 1.2, (255, 150, 120))


def scales(c, rows, r=2.45, w=1.5, ln=2.7, n=7, a0=0, a1=360, flare=.5, mats=(SCALE, DEEP), hz=None):      # rows of pointed scales, each over the root of the one below; rows: the heights
    for j, y in enumerate(rows):
        full = a1 - a0 >= 360
        for i in range(n):
            a = rad(a0 + (a1 - a0) * (i + (.5 if full and j % 2 else 0)) / (n if full else n - 1)); x, z = sq(a, .75); h = hz or r
            k.tuft((c[0] + x * r, y, z * h), (c[0] + x * (r + flare), y - ln, z * (h + flare)), w, mats[(i + j) % len(mats)] if len(mats) > 2 else mats[j % len(mats)], (sin(a), .25, cos(a)), .25, .3, (.85, 1, .03))


k.piece("crest")
k.plate("tiara", (0, 0, 0), 4.3, 4.3, -112, 112, lambda u: 7.1 + 1.5 * peak(u, .3), lambda u: 6.2 - .9 * peak(u, .25), GOLD, lambda u, v: .35, 12, 1, None, box=.36)
k.gem((0, 6.9, 4.9), .75, VOLT, long=1.4)
for s in (1, -1): k.tube("wing", [(s * .9, 7.6, 4.8), (s * 2.0, 8.8, 4.9), (s * 2.5, 10.4, 4.5)], [.5, .4, .04], GOLD, 4, sub=1)
k.piece("horn_l")
k.tube("horn", [(3.4, 7.0, 3.8), (5.2, 8.6, 3.2), (6.4, 11.4, 1.4), (6.6, 14.6, -1.4), (6.0, 17.4, -4.4)], [.8, .72, .58, .4, .04], GOLD, 6, sub=1); k.tube("root", [(3.3, 6.9, 3.9), (4.2, 7.6, 3.6)], [1.05, .95], GOLD, 6, sub=1)
k.piece("helm")
hair(HAIR, ((7, 7.2, 8.5),), 1.7, 1.0)
for i in range(6): x = (i - 2.5) * 1.5; k.tuft((x, 8.3, 3.6), (x * 1.5, 10.0 + i % 2 * 1.0, .2 - i % 3), 1.5, HAIR, (0, 1, .3), .9)
for s in (1, -1):
    k.leaf("bang", [(s * 2.4, 8.2, 4.4), (s * 4.0, 5.2, 4.8), (s * 4.6, .8, 4.1)], 1.0, HAIR, (s * .4, 0, 1), (.7, 1, .05), .28); k.leaf("bang", [(s * .9, 8.2, 4.5), (s * 2.0, 6.0, 4.9), (s * 2.7, 3.9, 4.5)], .75, HAIR, (s * .2, 0, 1), (.7, 1, .05), .28)
k.tube("tie", [(0, 7.6, -4.6), (0, 8.6, -6.2)], [1.5, 1.3], GOLD, 6, sub=1)
for i in range(5): j = i - 2; k.leaf("ponytail", [(j * .4, 8.4, -5.8), (j * 1.1, 10.2, -9.0), (j * 1.6, 6.0, -11.4 + abs(j) * .4), (j * 1.9, -2.0 - i % 2 * 2, -10.6), (j * 1.5 + 1.2, -9.5 - i % 2 * 3.0, -8.6)], 1.15, HAIR, (0, .5, -1), (.7, 1, 1, .8, .04), .3)
k.piece("ears")
for s in (1, -1): k.ring("earring", (s * 4.7, 1.6, .4), .9, .24, GOLD, 8, 4); k.leaf("fin", [(s * 4.2, 5.0, -.4), (s * 6.0, 6.0, -2.0), (s * 7.2, 7.6, -4.6)], 1.0, SCALE, (0, 1, .2), (1, .9, .04), .4)
k.piece("chest")
k.plate("torso", (0, 0, 0), 4.05, 2.05, 0, 360, -.2, -9.9, SKIN, lambda u, v: .2, 12, 3, None)
for s in (1, -1): k.plate("pec", (0, 0, 0), 4.05, 2.05, *((4, 58) if s > 0 else (-58, -4)), -1.4, -4.6, SKIN, lambda u, v: .25 + .55 * sin(pi * u) * sin(pi * min(1, v + .15)), 5, 2, None)
for i in range(2): k.leaf("belly", [(-1.9, -6.2 - i * 1.6, 2.32), (0, -6.5 - i * 1.6, 2.42), (1.9, -6.2 - i * 1.6, 2.32)], .18, K.metal("shade", (176, 126, 100), .8, (200, 150, 120), .0, dark=.3) if i == 0 else SKIN, (0, 0, 1), (.2, 1, .2), .1, detail=True)
scales((0, 0, 0), (-1.2, -3.4, -5.6, -7.6), 4.3, 1.5, 2.9, 6, 74, 286, .35, (SCALE, DEEP), 2.4)              # from the ribs right round the back
for i in range(4): k.tuft((0, -1.0 - i * 2.2, -2.8), (0, -.2 - i * 2.2, -5.4 + i * .3), 1.1, LIGHT, (1, 0, 0), .3)
k.tube("chain", [(4.4 * sin(rad(d)), -.3 - 3.4 * cos(rad(d)) ** 2, 2.7 + .7 * cos(rad(d))) for d in range(-75, 76, 25)], .26, GOLD, 4, sub=1)
for i in range(5): d = rad(-50 + i * 25); k.gem((4.5 * sin(d), -.3 - 3.4 * cos(d) ** 2, 2.95 + .75 * cos(d)), .5, GOLD)
k.gem((0, -4.2, 3.8), .7, VOLT, long=1.2, setting=GOLD); k.leaf("tassel", [(0, -5.0, 3.8), (.1, -6.4, 3.9), (.2, -7.8, 3.7)], .6, RED, (0, 0, 1), (.4, 1, .9), .4)
k.piece("belt")
k.plate("sash", (0, 0, 0), 4.1, 2.1, 0, 360, -9.2, -11.6, SASH, lambda u, v: .55 + .1 * sin(pi * v), 12, 1, None); wheel(GOLD, SASH, -10.4, 1.6)
def robe(u, v):                                                                  # one wide sheet from hip to hip round the back, open at the front, longer behind
    a = rad(34 + 292 * u); x, z = sq(a, .8); f = .55 + 2.9 * v ** 1.15 + .55 * v * cos(u * 22); return (x * (4.2 + f), -11.2 - (7.8 + 2.6 * (1 - abs(u - .5) * 2)) * v, z * (2.2 + f))
k.shell("robe", robe, 18, 3, ROBE, .22)
k.tube("hem", [robe(i / 18, 1) for i in range(19)], .24, LIGHT, 4, True, sub=1)
ribbon([(1.0, -11.4, 3.2), (1.5, -14.6, 3.9), (1.1, -18.0, 3.9), (1.8, -21.4, 4.3)], 1.0, SASH); ribbon([(-.4, -11.4, 3.1), (-.9, -14.0, 3.7), (-.7, -17.2, 3.7)], .9, SASH)
k.piece("pauldron_l")
def cap(u, v): a = rad(-20 + 220 * u); r = .12 + 2.35 * sin(v * pi / 2); return (1 + sin(a) * r, 3.1 - 1.4 * v ** 2.2, cos(a) * r)
k.shell("cap", cap, 8, 2, SCALE, .3); scales(arm, (2.4, .5, -1.4), 2.2, 1.5, 3.0, 7, -15, 195, .45, (LIGHT, SCALE)); k.plate("upper", arm, 2.05, 2.05, 0, 360, .6, -4.2, DEEP, lambda u, v: .25, 8, 1, None)
k.piece("vambrace_l")
k.plate("fore", arm, 2.05, 2.05, 0, 360, -4.0, -8.8, DEEP, lambda u, v: .3, 8, 1, None); scales(arm, (-3.6, -5.6, -7.2), 2.2, 1.45, 2.6, 7, 0, 360, .28)
for i in range(3): k.leaf("fin", [(2.6, -4.6 - i * 1.2, -1.6), (4.2, -3.8 - i * 1.3, -3.4), (4.8, -1.8 - i * 1.5, -5.0 + i * .5)], .8, LIGHT, (1, 0, .4), (1, .9, .04), .4)
k.gem((3.9, -5.6, .6), .6, EYE, (1, 0, 0), 1.5, GOLD)                            # the dragon's eye on the arm
k.piece("gauntlet_l")
k.plate("hand", arm, 2.05, 2.05, 0, 360, -8.6, -10.6, SCALE, lambda u, v: .4, 8, 1, None); fingers(LIGHT, .6, 1.2)
k.piece("greave_l")
k.plate("leg", leg, 2.05, 2.05, 0, 360, -.8, -10.4, DEEP, lambda u, v: .25, 8, 2, None); scales(leg, (-1.4, -3.4, -5.4, -7.2), 2.2, 1.45, 2.6, 7, 0, 360, .25)
k.leaf("knee", [(0, -6.6, 2.7), (0, -5.0, 3.6), (0, -2.6, 3.7)], 1.3, LIGHT, (0, 0, 1), (.8, 1, .04), .5)
k.shell("foot", lambda u, v: (sin(u * 2 * pi) * (2.5 - .3 * v), -9.6 - 2.4 * v ** .7, .7 + cos(u * 2 * pi) * (2.6 + 1.0 * sin(pi * v * .6))), 9, 2, SCALE, 0)
for i in range(3): x = (i - 1) * 1.4; k.tube("claw", [(x, -10.8, 3.0), (x * 1.15, -10.9, 4.6), (x * 1.2, -12.0, 6.0)], [.7, .55, .03], LIGHT, 4, sub=1)
k.tuft((1.4, -9.2, -2.2), (2.6, -6.8, -5.2), 1.1, LIGHT, (1, 0, 0), .3)
# ---- the tail: links that run back from the hip, each 6 long; light plates below, a ridge above
k.piece("tail_seg")
def link(u, v): a = -u * 2 * pi; r = 2.45 * (1 + .1 * sin(v * pi)) - .15 * v; return (sin(a) * r, cos(a) * r * .95, .4 - 6.6 * v)
k.shell("link", link, 8, 1, DEEP, 0)
for j in range(2):
    for i in range(5): a = rad(-100 + 50 * i + j * 20); k.tuft((sin(a) * 2.35, cos(a) * 2.2, -.2 - j * 3.0), (sin(a) * 2.9, cos(a) * 2.8, -3.8 - j * 3.0), 1.5, SCALE if (i + j) % 2 else LIGHT, (sin(a), cos(a), 0), .2, .3, (.85, 1, .03))
for j in range(3): k.leaf("belly", [(-2.2, -1.2, -1.0 - j * 2.2), (0, -2.5, -1.3 - j * 2.2), (2.2, -1.2, -1.0 - j * 2.2)], 1.0, LIGHT, (0, -1, 0), (.6, 1, .6), .15)
k.piece("tail_tip")
def tip(u, v): a = -u * 2 * pi; r = 2.2 * (1 - v) ** .8 + .03; return (sin(a) * r, cos(a) * r * .95, -11 * v)
k.shell("tip", tip, 8, 3, SCALE, 0)
for s in (1, -1):
    for i in range(3): k.leaf("fan", [(s * .6, .2, -5.0 - i * 2.0), (s * (3.0 - i * .4), .6, -8.0 - i * 2.2), (s * (4.4 - i * 1.2), .8, -13.0 - i * 2.0)], 1.1, HAIR if i % 2 else LIGHT, (0, 1, 0), (.8, 1, .04), .3)
K.finish(k, "baal", "b", sys.argv[1], *((256, 1024) if draft else (384, 1536)), budget=5000)
