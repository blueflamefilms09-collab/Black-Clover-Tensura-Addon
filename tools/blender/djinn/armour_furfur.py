"""Furfur's Djinn Equip, modelled in Blender: python armour_furfur.py <out dir> [draft].
From Magi's own picture of it (English wiki, Furfur): a dark, lean devil. Two straight antlers that curl at the end, wild black hair, ragged BAT wings, rows of silver necklace, a white sash with the wheel, spiked anklets, a thin
tail. Nothing else stands behind him."""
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


HIDE = K.metal("hide", (64, 52, 92), .6, (130, 110, 176), .1, dark=.35, bump=.2)
BLACK = K.metal("black", (38, 32, 52), .6, (100, 88, 136), .0, ribs=5.0, dark=.4, bump=.3)
SKINW = K.metal("skinw", (84, 58, 130), .7, (140, 110, 196), .0, dark=.45, bump=.15)
BONE = K.metal("bone", (206, 192, 170), .6, (246, 238, 220), .0, dark=.4, bump=.2)
SILVER = K.metal("silver", (178, 180, 200), .3, (244, 244, 255), .8, dark=.25)
SASH = K.metal("sash", (232, 230, 240), .8, (255, 255, 255), .0, dark=.45, bump=.15)
AMETHYST = K.light("amethyst", (180, 80, 255), 1.4, (214, 146, 255))


k.piece("crest")
k.plate("band", (0, 0, 0), 4.3, 4.3, -104, 104, lambda u: 7.0 + .5 * peak(u, .4), lambda u: 6.0 - .7 * peak(u, .25), SILVER, lambda u, v: .3, 12, 1, None, box=.36); k.gem((0, 6.4, 4.75), .95, AMETHYST, long=1.4, setting=SILVER)
k.piece("horn_l")                                                                # straight up, the end curled over: the picture's own antlers
k.tube("beam", [(2.6, 7.4, 1.0), (3.4, 11.0, .6), (4.0, 15.0, .2), (4.5, 18.6, .2), (4.0, 20.4, .6), (2.9, 19.8, 1.0), (3.1, 18.4, 1.1)], [1.0, .82, .72, .62, .5, .36, .05], BONE, 6, sub=1)
k.tube("tine", [(3.7, 13.0, .4), (5.6, 14.6, .6), (6.0, 16.8, .8)], [.55, .42, .04], BONE, 5, sub=1); k.ring("hoop", (3.1, 9.6, .75), 1.0, .34, SILVER, 8, 5, "y")
k.piece("helm")
hair(BLACK, ((8, 7.6, 13.0), (7, 6.8, 8.0)), 1.7, 2.4)
for i in range(6): w = sin(i * 2.1); k.tuft(((i - 2.5) * 1.2, 8.2, 3.0 + w), ((i - 2.5) * 2.5, 11.2 + w, -3.6), 1.5, BLACK, (0, 1, .3), .9)
for s in (1, -1):
    k.leaf("bang", [(s * 2.7, 8.0, 4.5), (s * 4.2, 5.0, 4.7), (s * 3.8, 1.6, 4.5)], .85, BLACK, (s * .4, 0, 1), (.7, 1, .05), .28); k.leaf("bang", [(s * .8, 8.0, 4.7), (s * 1.9, 6.4, 5.0), (s * 1.5, 4.8, 4.7)], .6, BLACK, (0, 0, 1), (.7, 1, .05), .28)
k.piece("ears")
for s in (1, -1): k.leaf("ear", [(s * 4.1, 3.6, .4), (s * 6.0, 4.6, 0), (s * 7.8, 6.0, -1.0)], 1.0, HIDE, (0, .15, 1), (.8, 1, .04), .4); k.ring("ring", (s * 4.9, 2.2, .5), 1.1, .24, SILVER, 9, 4)
k.piece("chest")
k.plate("torso", (0, 0, 0), 4.05, 2.05, 0, 360, -.2, -9.9, HIDE, lambda u, v: .22, 12, 2, None)
for s in (1, -1):
    k.plate("pec", (0, 0, 0), 4.05, 2.05, *((4, 62) if s > 0 else (-62, -4)), -1.4, -5.0, HIDE, lambda u, v: .3 + .75 * sin(pi * u) * sin(pi * min(1, v + .15)), 5, 2, None)
    k.leaf("mark", [(s * 1.2, -5.4, 2.7), (s * 2.6, -7.0, 2.6), (s * 1.6, -9.2, 2.6)], .4, SKINW, (0, 0, 1), (.1, 1, .1), .3, detail=True)
k.plate("collar", (0, 0, 0), 4.05, 2.1, 0, 360, 1.0, -.9, SILVER, lambda u, v: .3 + .6 * v, 12, 1, None, box=.8)
for j in range(3):                                                               # his vessel: the silver necklace, in rows
    k.tube("row", [((4.9 - j * .4) * sin(rad(d)), -.8 - j * .75 - (1.4 + j * .55) * cos(rad(d)) ** 2, 3.0 + .95 * cos(rad(d))) for d in range(-60, 61, 20)], .32, SILVER, 4, sub=1)
for i in range(5): k.tube("pendant", [((i - 2) * 1.05, -4.2 + abs(i - 2) * .55, 4.0), ((i - 2) * 1.1, -6.2 + abs(i - 2) * .8, 3.9)], [.42, .04], SILVER, 4, sub=1)
k.gem((0, -3.6, 4.05), .8, AMETHYST, long=1.2, setting=SILVER)
k.piece("belt")
k.plate("sash", (0, 0, 0), 4.1, 2.1, 0, 360, -9.6, -12.2, SASH, lambda u, v: .55 + .15 * sin(pi * v), 12, 1, None); wheel(SILVER, HIDE, -10.8)
def loin(u, v): x = (u - .5) * 2; return (x * (2.3 - .3 * v), -12.0 - 7.4 * v - 1.2 * v * (1 - abs(x)), 3.0 + .3 * cos(x * 7) * v + .4 * v)
k.shell("loin", loin, 6, 2, SASH, .15)
for s in (1, -1):
    ribbon([(s * 1.6, -11.0, -2.8), (s * 3.6, -13.6, -4.4), (s * 3.4, -17.4, -4.6), (s * 6.0, -20.0, -6.4)], 1.3, SASH, (0, 0, -1))
    for i in range(3): a = rad(s * (52 + i * 44)); x, z = sq(a); k.leaf("strip", [(x * 4.6, -11.8, z * 2.6), (x * 5.2, -15.6, z * 3.3), (x * 5.5, -18.6 - i % 2 * 1.4, z * 3.8)], 2.0, BLACK, (sin(a), 0, cos(a)), (.9, 1, .05), .16)
k.piece("pauldron_l")
def cap(u, v): a = rad(-30 + 240 * u); r = .12 + 2.75 * sin(v * pi / 2); return (1 + sin(a) * r * 1.02 + .3 * v, 3.2 - 2.6 * v ** 2.2, cos(a) * r)
k.shell("cap", cap, 8, 2, HIDE, .25); k.tube("rim", [cap(i / 12, 1) for i in range(13)], .3, SILVER, 4, sub=1)
for a, b in (((2.4, 2.6, 0), (5.2, 5.8, -.6)), ((3.2, 1.4, 1.0), (6.2, 2.8, 1.4)), ((3.2, 1.4, -1.0), (6.0, 2.6, -2.2))): k.tube("spike", [a, b], [.75, .04], BONE, 5, sub=1)
k.plate("upper", arm, 2.05, 2.05, 0, 360, .4, -4.2, HIDE, lambda u, v: .22, 9, 1, None)
k.piece("vambrace_l")
k.plate("fore", arm, 2.05, 2.05, 0, 360, -4.0, -8.8, BLACK, lambda u, v: .3 + .2 * sin(pi * v), 9, 2, None)
for y in (-4.4, -8.2): k.ring("cuff", (1, y, 0), 2.65, .5, SILVER, 10, 5, "y")
for i in range(3): k.leaf("fin", [(3.0, -7.4 + i * 1.1, -1.0), (4.8, -6.4 + i * 1.3, -2.2), (5.8, -4.6 + i * 1.5, -3.6)], .8, SKINW, (1, 0, .5), (.8, 1, .05), .2)
k.gem((3.6, -6.2, .6), .7, AMETHYST, (1, 0, .2), setting=SILVER)
k.piece("gauntlet_l")
k.plate("hand", arm, 2.05, 2.05, 0, 360, -8.8, -10.6, HIDE, lambda u, v: .3, 9, 1, None); fingers(BLACK, .5, 1.2)
k.piece("greave_l")
k.plate("thigh", leg, 2.05, 2.05, 0, 360, -.8, -5.6, HIDE, lambda u, v: .25 + .2 * sin(pi * v), 9, 2, None); k.plate("shin", leg, 2.05, 2.05, 0, 360, -5.4, -10.2, BLACK, lambda u, v: .28, 9, 1, None)
k.tube("knee", [(0, -4.6, 2.4), (0, -3.6, 4.2)], [.9, .04], BONE, 5, sub=1); k.ring("anklet", (0, -9.0, 0), 2.6, .55, SILVER, 10, 5, "y")
for i in range(6): a = rad(30 + i * 60); k.tube("thorn", [(sin(a) * 2.6, -9.0, cos(a) * 2.6), (sin(a) * 4.3, -8.6, cos(a) * 4.3)], [.45, .04], SILVER, 4, sub=1)
k.shell("foot", lambda u, v: (sin(u * 2 * pi) * (2.4 - .3 * v), -10.2 - 1.8 * v ** .7, .7 + cos(u * 2 * pi) * (2.6 + .9 * sin(pi * v * .6))), 9, 2, HIDE, 0)
for i in range(3): x = (i - 1) * 1.35; k.tube("claw", [(x, -11.0, 2.8), (x * 1.1, -11.3, 4.2), (x * 1.15, -12.0, 5.2)], [.6, .46, .03], BLACK, 4, sub=1)
# ---- ragged bat wings, one skin each between plain bones
S = V((1.8, -3.0, -2.6)); W = S + V((8.36, 6.08, -3.0)); nb = lambda o: tuple(back((0, 0, -1), o) - back((0, 0, 0), o))
lerp = lambda P, t: (lambda j: P[j] * (1 - (t * (len(P) - 1) - j)) + P[j + 1] * (t * (len(P) - 1) - j))(min(len(P) - 2, int(t * (len(P) - 1))))
def skin(A, B, sag, put, rags=2):                                                # between bones A and B; its free edge hollow, with torn notches
    A, B = [V(p) for p in A], [V(p) for p in B]
    def f(u, v): e = sag * sin(pi * u) + .1 * abs(sin(u * pi * (rags + 1))) * (0 < u < 1); w = v * (1 - e); return put(lerp(A, w) * (1 - u) + lerp(B, w) * u + V((0, 0, -.5 * sin(pi * u) * v)))
    k.shell("skin", f, 6, 3, SKINW, 0); k.leaf("vein", [f(.5, j / 4) for j in range(5)], .22, HIDE, nb(put is outer), (1, .8, .6, .4, .1), .5, detail=True)
inner, outer = (lambda p: back(p)), (lambda p: back(p, True))
k.piece("wing_in_l")
k.tube("arm", [back(p) for p in (S, S + V((3.6, 4.0, -1.4)), W)], [1.0, .95, .8], HIDE, 6, sub=1)
skin([S, S + V((-.4, -5.0, -.6)), S + V((-.2, -10.5, -1.0))], [W, W + V((-1.6, -8.0, -.6)), W + V((-3.4, -16.0, -1.2))], .24, inner, 1)
k.piece("wing_out_l")
F = [[W, W + V((5.0, 5.4, -1.0)), W + V((10.6, 7.4, -2.4)), W + V((17.0, 5.4, -4.0))], [W, W + V((5.4, .8, -.8)), W + V((10.6, -1.6, -1.8)), W + V((14.6, -6.6, -2.8))], [W, W + V((2.8, -4.4, -.6)), W + V((5.4, -9.8, -1.2)), W + V((6.4, -16.0, -1.8))], [W, W + V((-1.0, -5.4, -.4)), W + V((-2.2, -10.8, -.8)), W + V((-3.4, -16.0, -1.2))]]
for i, q in enumerate(F): k.tube("finger", [outer(p) for p in q], [.8 - i * .08, .6, .42, .05], HIDE, 4, sub=1)
for i in range(3): skin(F[i], F[i + 1], .26, outer)
k.tube("thumb", [outer(W), outer(W + V((-.4, 3.0, .4))), outer(W + V((.6, 5.0, .8)))], [.7, .5, .04], BONE, 5, sub=1)
k.piece("tail_seg"); k.tube("seg", [(0, 0, .6), (0, 0, -3), (0, 0, -6.6)], [.8, .75, .65], HIDE, 6, sub=1)
k.piece("tail_tip"); k.leaf("tip", [(0, 0, 1), (0, 0, -4), (0, .4, -8), (0, 1.0, -14)], 3.6, BLACK, (0, 1, 0), (.25, 1, .6, .04), .3)
K.finish(k, "furfur", "b", sys.argv[1], *((256, 1024) if draft else (384, 1536)), budget=5000)
