"""Crocell's Djinn Equip, modelled in Blender: python armour_crocell.py <out dir> [draft].
From Magi's own picture of it (English wiki, Crocell): a striped beast. A wild mane, a crown with a jutting horn, a jaw guard, furry ears, clawed fur arms, a wheel belt with a white sash, gold bracelets. NO wings and nothing
behind the back; the mane is his silhouette. The frost colours are this mod's (Frost Sage)."""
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


FUR = K.metal("fur", (214, 228, 240), .8, (255, 255, 255), .0, dark=.4, bump=.2)
STRIPE = K.metal("stripe", (44, 74, 128), .8, (110, 150, 210), .0, dark=.4, bump=.2)
MANE = K.metal("mane", (236, 226, 196), .7, (255, 252, 236), .0, ribs=5.0, dark=.4, bump=.3)
GOLD = K.metal("gold", (222, 170, 74), .3, (255, 236, 170), .8, dark=.2)
SASH = K.metal("sash", (238, 240, 246), .8, (255, 255, 255), .0, dark=.45, bump=.15)
SKIN = K.metal("hide", (94, 128, 176), .7, (170, 200, 236), .0, dark=.35, bump=.2)
ICE = K.metal("ice", (130, 206, 240), .3, (230, 250, 255), .2, dark=.4)
FROST = K.light("frost", (90, 200, 255), 1.4, (180, 236, 255))


def stripes(c, y0, y1, r, a0=20, a1=160, n=3, sides=(1,)):                       # dark bars painted round a limb
    for i in range(n):
        y = y0 + (y1 - y0) * (i + .5) / n
        for s in sides: k.leaf("bar", [(c[0] + s * sq(rad(a), .5)[0] * r, y - .5 * sin(rad((a - a0) / (a1 - a0) * 180)), sq(rad(a), .5)[1] * r) for a in [a0 + (a1 - a0) * j / 6 for j in range(7)]], .42, STRIPE, (0, 0, 1), (.1, .7, 1, 1, 1, .7, .1), .9, detail=True)


k.piece("crest")
k.plate("crown", (0, 0, 0), 4.3, 4.3, -112, 112, lambda u: 7.5 + 1.0 * peak(u, .5), lambda u: 6.1 - .8 * peak(u, .25), GOLD, lambda u, v: .35, 12, 1, None, box=.36)
k.tube("horn", [(0, 7.6, 4.5), (0, 9.0, 6.6), (0, 11.4, 8.2), (0, 14.4, 8.6)], [1.5, 1.25, .8, .04], ICE, 6, sub=1); k.tube("hoop", [(0, 7.4, 4.5), (0, 8.4, 5.7)], [1.75, 1.6], GOLD, 6, sub=1)
for s in (1, -1):
    for i in range(2): k.tube("point", [(s * (2.5 + i * 1.5), 7.4, 4.5 - i * .5), (s * (3.1 + i * 1.9), 10.6 - i * 1.0, 4.2 - i * 1.0)], [.7, .04], GOLD, 4, sub=1)
k.gem((0, 6.0, 4.9), .7, FROST, long=1.3)
k.piece("helm")
hair(MANE, ((8, 7.6, 15.5), (7, 6.6, 10.0)), 1.9, 1.4)
for i in range(6): k.tuft(((i - 2.5) * 1.3, 8.2, 3.2), ((i - 2.5) * 2.4, 11.0 + i % 2 * 1.2, -4.0), 1.6, MANE, (0, 1, .3), 1.0)      # it stands up like a lion's
for s in (1, -1):
    for i in range(3): k.tuft((s * 4.2, 6.6 - i * 2.4, 1.2 - i * .4), (s * (7.6 - i * .5), 6.0 - i * 3.6, -1.4), 1.5, MANE, (0, .4, 1), .8)
    k.leaf("bang", [(s * 2.6, 8.0, 4.5), (s * 4.3, 5.4, 4.7), (s * 4.7, 1.6, 4.0)], .9, MANE, (s * .4, 0, 1), (.7, 1, .05), .28)
    for i in range(2): k.leaf("stripe", [(s * 2.0, 2.6 - i * .9, 4.06), (s * 3.0, 2.5 - i * .95, 4.12), (s * 4.0, 2.8 - i * 1.0, 4.06)], .3, STRIPE, (0, 0, 1), (.7, 1, .4), .15)      # two stripes on each cheek
def jaw(u, v): a = rad(-78 + 156 * u); q = max(abs(sin(a)), abs(cos(a))); d = 4.35 + .9 * peak(u, .7) * v; return (sin(a) / q * min(d, 4.7), 1.1 - .6 * peak(u, .8) + 1.1 * abs(u - .5) * 2 * (1 - v) - 1.9 * v, cos(a) / q * d)
k.shell("jaw", jaw, 10, 1, GOLD, .3)
for s in (1, -1): p = jaw(.5 + s * .17, .1); k.tube("tusk", [(p[0], p[1] - .3, p[2] + .1), (p[0] * 1.05, p[1] + 1.6, p[2] + .3)], [.45, .03], ICE, 4, sub=1)
k.piece("ears")
for s in (1, -1): k.leaf("ear", [(s * 3.9, 6.0, .6), (s * 6.0, 8.4, 0), (s * 7.0, 11.2, -1.0)], 1.5, FUR, (0, 0, 1), (1, .95, .05), .4); k.leaf("inner", [(s * 4.3, 6.4, 1.1), (s * 6.0, 8.4, .6), (s * 6.7, 10.2, 0)], .7, STRIPE, (0, 0, 1), (1, .9, .05), .3, detail=True)
k.piece("chest")
k.plate("torso", (0, 0, 0), 4.05, 2.05, 0, 360, -.2, -9.9, SKIN, lambda u, v: .22, 12, 3, None)
for s in (1, -1): k.plate("pec", (0, 0, 0), 4.05, 2.05, *((4, 62) if s > 0 else (-62, -4)), -1.6, -5.0, FUR, lambda u, v: .3 + .7 * sin(pi * u) * sin(pi * min(1, v + .15)), 5, 2, None)
for i in range(3):
    for s in (1, -1): k.leaf("rib", [(s * 4.45, -5.6 - i * 1.5, 1.0), (s * 3.6, -5.9 - i * 1.5, 2.5), (s * 1.4, -6.5 - i * 1.5, 2.6)], .42, STRIPE, (s * .4, 0, 1), (1, .9, .05), .3, detail=True)
    k.leaf("spine", [(-4.0, -3.4 - i * 2.2, -2.45), (0, -4.2 - i * 2.2, -2.5), (4.0, -3.4 - i * 2.2, -2.45)], .5, STRIPE, (0, 0, -1), (.05, 1, .05), .3, detail=True)
for i in range(14): a = 2 * pi * i / 14; x, z = sq(a); ln = 3.6 * (1 - .4 * max(0, cos(a)) ** 3); k.tuft((x * 3.6, .8, z * 2.0), (x * 6.2, .3 - ln - i % 2 * .8, z * 3.9), 1.6, FUR if i % 3 else STRIPE, (sin(a), .5, cos(a)), .7)
k.tube("necklace", [(5.0 * sin(rad(d)), -.9 - 2.2 * cos(rad(d)) ** 2, 3.4 + .8 * cos(rad(d))) for d in range(-60, 61, 20)], .42, GOLD, 5, sub=1); k.gem((0, -3.6, 4.2), .95, FROST, long=1.3, setting=GOLD)
k.piece("belt")
k.plate("belt", (0, 0, 0), 4.1, 2.1, 0, 360, -9.7, -11.4, GOLD, lambda u, v: .5, 12, 1, None); wheel(GOLD, STRIPE)
k.plate("sash", (0, 0, 0), 4.1, 2.1, 0, 360, -11.2, -12.4, SASH, lambda u, v: .7 - .1 * v, 12, 1, None)
ribbon([(.6, -11.6, 3.4), (1.6, -14.4, 4.1), (.9, -17.4, 4.0), (2.0, -20.2, 4.4)], 1.2, SASH); ribbon([(-.8, -11.6, 3.3), (-1.8, -13.8, 3.9), (-1.4, -16.6, 3.8)], 1.0, SASH)
for s in (1, -1):
    ribbon([(s * 2.0, -11.6, -3.0), (s * 3.4, -15.0, -4.4), (s * 3.2, -18.6, -4.4), (s * 5.4, -21.6, -6.0)], 1.5, SASH, (0, 0, -1))
    for i in range(4): a = rad(s * (38 + i * 38)); x, z = sq(a); k.tuft((x * 4.4, -11.4, z * 2.5), (x * 5.6, -16.0 - i % 2, z * 3.9), 1.9, FUR if i % 2 == 0 else STRIPE, (sin(a), 0, cos(a)), .5)
k.piece("pauldron_l")
for r in range(3):
    for i in range(7 - r): a = rad(-20 + 220 * (i + r * .5) / 6); x, z = sin(a), cos(a); k.tuft((1 + x * (2.3 - r * .6), 2.6 + r * .55, z * (2.3 - r * .6)), (1 + x * (4.3 - r * .5), -1.6 - i % 2 * .8 + r * 1.6, z * (3.9 - r * .5)), 1.5, STRIPE if (i + r) % 3 == 0 else FUR, (x, .4, z), .6)
k.plate("upper", arm, 2.05, 2.05, 0, 360, .4, -4.2, FUR, lambda u, v: .3, 9, 1, None); stripes(arm, -.4, -4.0, 2.38, n=2)
k.piece("vambrace_l")
k.plate("fore", arm, 2.05, 2.05, 0, 360, -4.0, -8.8, FUR, lambda u, v: .35 + .35 * sin(pi * v), 9, 2, None); stripes(arm, -4.4, -7.0, 2.75, n=2)
k.ring("bracelet", (1, -7.8, 0), 2.7, .6, GOLD, 12, 6, "y"); k.gem((4.0, -7.8, 0), .7, FROST, (1, 0, 0))       # his vessel: a gold bracelet
for i in range(3): k.tuft((3.0, -5.0 - i * .6, -1.0 - i * .4), (5.2 - i * .3, -3.2 - i * 1.4, -3.4), 1.2, STRIPE if i == 1 else FUR, (1, 0, .4), .4)
k.piece("gauntlet_l")
k.plate("paw", arm, 2.05, 2.05, 0, 360, -8.8, -10.8, FUR, lambda u, v: .4 + .25 * sin(pi * v), 9, 2, None); fingers(ICE, .6, 1.3)
k.piece("greave_l")
k.plate("thigh", leg, 2.05, 2.05, 0, 360, -.8, -6.0, FUR, lambda u, v: .3 + .3 * sin(pi * v), 9, 2, None); stripes(leg, -1.4, -5.6, 2.6, 10, 170, 3)
k.plate("shin", leg, 2.05, 2.05, 0, 360, -5.8, -10.0, FUR, lambda u, v: .3, 9, 1, None); stripes(leg, -6.4, -8.6, 2.42, 10, 170, 2)
k.ring("anklet", (0, -9.4, 0), 2.6, .5, GOLD, 10, 5, "y")
k.shell("foot", lambda u, v: (sin(u * 2 * pi) * (2.5 - .3 * v), -10.0 - 2.0 * v ** .7, .7 + cos(u * 2 * pi) * (2.6 + 1.0 * sin(pi * v * .6))), 9, 2, FUR, 0)
for i in range(3): x = (i - 1) * 1.4; k.tube("claw", [(x, -11.0, 3.0), (x * 1.1, -11.2, 4.4), (x * 1.15, -12.0, 5.6)], [.62, .5, .03], ICE, 4, sub=1)
K.finish(k, "crocell", "b", sys.argv[1], *((256, 1024) if draft else (384, 1536)), budget=5000)
