"""Valefor's Djinn Equip, modelled in Blender: python armour_valefor.py <out dir> [draft].
From Magi's own picture of it (English wiki, Valefor): the white nine-tailed fox. Big ears with hoops, white braids, a third eye on the brow, a tassel necklace, bare chest, loose white cloth under a black sash with an ornate
belt plate, an eye on each palm. NO wings, no lights or rings behind him: the soft tails are his silhouette."""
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


FUR = K.metal("fur", (232, 230, 242), .8, (255, 255, 255), .0, dark=.45, bump=.15)
TIP = K.metal("tip", (150, 140, 214), .8, (206, 200, 250), .0, dark=.45, bump=.15)
HAIR = K.metal("hair", (222, 224, 240), .7, (255, 255, 255), .0, ribs=5.0, dark=.42, bump=.3)
CLOTH = K.metal("cloth", (244, 242, 238), .8, (255, 255, 255), .0, dark=.5, bump=.12)
SASH = K.metal("sash", (44, 40, 66), .7, (96, 88, 140), .0, dark=.4, bump=.15)
SKIN = K.metal("skin", (214, 186, 176), .7, (244, 220, 210), .0, dark=.5, bump=.1)
GOLD = K.metal("gold", (222, 170, 74), .3, (255, 236, 170), .8, dark=.25)
PINK = K.metal("pink", (226, 150, 170), .7, (255, 214, 224), .0, dark=.5)
CLAW = K.metal("claw", (66, 56, 98), .5, (160, 150, 210), .1, dark=.35)
RED = K.light("red", (255, 50, 60), 1.4, (255, 110, 110))
FOX = K.light("foxfire", (90, 90, 255), 1.3, (156, 150, 255))


def eye(at, n, r): k.gem(at, r, CLOTH, n, .8, CLAW); k.gem(tuple(at[i] + n[i] * r * .55 for i in range(3)), r * .5, FOX, n, 1.3)      # the eye that opens on brow and palms


k.piece("crest")
k.plate("band", (0, 0, 0), 4.3, 4.3, -104, 104, 7.2, 6.3, GOLD, lambda u, v: .3, 12, 1, None, box=.36); eye((0, 6.2, 4.75), (0, 0, 1), .95)
for s in (1, -1): k.gem((s * 2.6, 6.7, 4.8), .42, RED)
k.piece("horn_l")                                                                # the great ears
E1 = [(2.4, 7.4, .3), (3.4, 10.4, .1), (4.7, 13.4, -.4), (5.6, 16.0, -1.2)]
def ear(u, v): i = min(2, int(v * 3)); t = v * 3 - i; p = [E1[i][j] * (1 - t) + E1[i + 1][j] * t for j in range(3)]; w = 2.5 * (1 - v) ** .75 * (.85 + .8 * v * (1 - v)); a = rad(-130 + 260 * u); return (p[0] + w * sin(a) * .95, p[1] - .3 * w * sin(a), p[2] - w * cos(a) * .72 + .5 * w)
k.shell("ear", lambda u, v: ear(1 - u, 1 - v * .999), 6, 4, FUR, .35); k.leaf("inner", [(2.5, 7.9, .5), (3.5, 10.5, .2), (4.7, 13.0, -.35), (5.3, 14.8, -.85)], 1.6, PINK, (0, -.1, 1), (.9, 1, .6, .05), .1)
k.shell("eartip", lambda u, v: tuple(a + b * .06 for a, b in zip(ear(1 - u, 1 - v * .3), (0, 0, -3))), 6, 2, TIP, .2, detail=True); k.ring("hoop", (5.0, 9.4, .4), 1.15, .24, GOLD, 9, 4)
k.piece("helm")
hair(HAIR, ((8, 7.6, 17.0), (7, 6.6, 11.0)), 1.6, .8)
for i in range(5): k.tuft(((i - 2) * 1.4, 8.2, 3.2), ((i - 2) * 2.1, 9.6 + i % 2, -4.2), 1.5, HAIR, (0, 1, .3), .9)
for s in (1, -1):                                                                # a braid falls over each shoulder
    k.leaf("bang", [(s * 2.4, 8.0, 4.5), (s * 4.2, 5.6, 4.7), (s * 4.5, 2.4, 4.3)], .85, HAIR, (s * .4, 0, 1), (.7, 1, .05), .28)
    k.tube("braid", [(s * 4.5, 3.0, 3.6), (s * 4.7, .6, 4.2), (s * 4.0, -3.0, 4.6), (s * 3.9, -7.2, 4.3)], [.7, .85, .8, .62], HAIR, 6, sub=1)
    for y in (1.0, -7.2): k.ring("cuff", (s * (4.65 if y > 0 else 3.9), y, 4.15 if y > 0 else 4.3), .95, .34, GOLD, 7, 4, "y")
    k.tuft((s * 3.9, -7.4, 4.3), (s * 4.0, -10.0, 4.2), .9, TIP, (0, 0, 1), .5)
    for i in range(2): k.leaf("whisker", [(s * 2.0, 2.6 - i * .9, 4.06), (s * 3.0, 2.5 - i * .95, 4.12), (s * 4.0, 2.8 - i * 1.0, 4.06)], .22, TIP, (0, 0, 1), (.5, 1, .3), .15)
k.piece("chest")
k.plate("torso", (0, 0, 0), 4.05, 2.05, 0, 360, -.2, -9.6, SKIN, lambda u, v: .2, 12, 2, None)
for s in (1, -1): k.plate("pec", (0, 0, 0), 4.05, 2.05, *((4, 60) if s > 0 else (-60, -4)), -1.6, -4.8, SKIN, lambda u, v: .24 + .5 * sin(pi * u) * sin(pi * min(1, v + .15)), 5, 2, None); k.plate("robe", (0, 0, 0), 4.05, 2.05, *((34, 180) if s > 0 else (180, 326)), lambda u, s=s: .4 - 1.4 * (1 - u if s > 0 else u), -9.8, CLOTH, lambda u, v: .6 + .3 * v, 7, 2, None)      # the robe hangs open over a bare chest
k.ring("choker", (0, .5, .2), 2.7, .34, SASH, 12, 5, "y")
for i in range(11): a = rad(-60 + i * 12); k.gem((5.2 * sin(a), -.7 - 2.5 * cos(a) ** 3, 3.1 + 1.0 * cos(a)), .5, GOLD)      # his vessel: a gold necklace with a red jewel and a tassel
k.gem((0, -4.0, 4.1), 1.1, RED, long=1.2, setting=GOLD); k.tube("tassel", [(0, -5.2, 4.1), (0, -6.0, 4.15), (0, -8.2, 4.0)], [.25, .55, .7], SASH, 5, sub=1)
k.piece("belt")
k.plate("sash", (0, 0, 0), 4.1, 2.1, 0, 360, -8.8, -11.6, SASH, lambda u, v: .75 + .15 * sin(pi * v), 12, 1, None)
k.disc("plate", (0, -10.3, 3.2), 2.3, GOLD, lambda v: .5, 8, 1, 1.35); k.gem((0, -10.3, 3.8), 1.0, FOX, long=1.2, setting=GOLD)
for s in (1, -1): k.leaf("scroll", [(s * 2.2, -10.3, 3.4), (s * 3.6, -9.4, 3.3), (s * 4.6, -10.5, 2.4)], .8, GOLD, (0, 0, 1), (.9, 1, .05), .3)
def skirt(a0, a1, ln, flare):                                                    # loose white cloth, a violet hem
    def f(u, v): a = rad(a0 + (a1 - a0) * u); x, z = sq(a); o = .7 + flare * v ** 1.3 + .22 * cos(u * 14) * v; return (x * (4.1 + o), -11.4 - ln * v, z * (2.2 + o))
    k.shell("cloth", f, 6, 2, CLOTH, .15); k.shell("hem", lambda u, v: tuple(c * (1.01 if i != 1 else 1) for i, c in enumerate(f(u, .84 + .16 * v))), 6, 1, TIP, 0, True)
skirt(14, 100, 7.4, 1.4); skirt(-100, -14, 7.4, 1.4); skirt(104, 256, 8.2, 2.0)
ribbon([(1.6, -11.4, 3.5), (2.2, -14.6, 4.2), (1.7, -18.4, 4.3)], .8, SASH); ribbon([(-1.6, -11.4, 3.5), (-2.2, -13.6, 4.1), (-1.8, -16.6, 4.2)], .8, SASH)
k.piece("pauldron_l")
def slv(u, v): a = 2 * pi * u; r = 2.35 + 1.5 * v ** 1.2 + .15 * cos(a * 4) * v; return (1 + sin(a) * r + .3 * v, 2.5 - 6.3 * v - .8 * v * abs(cos(a)), cos(a) * r)
k.shell("cap", lambda u, v: (1 + sin(2 * pi * u) * 2.4 * sin(v * pi / 2), 3.3 - .9 * v * v, cos(2 * pi * u) * 2.4 * sin(v * pi / 2) + .001), 9, 1, CLOTH, 0); k.shell("sleeve", slv, 10, 3, CLOTH, .2); k.shell("hem", lambda u, v: tuple(c * 1.004 for c in slv(u, .86 + .14 * v)), 10, 1, TIP, 0, True)
for i in range(6): a = rad(-20 + 220 * i / 5); k.tuft((1 + sin(a) * 1.4, 3.2, cos(a) * 1.4), (1 + sin(a) * 3.6, 1.0 - i % 2 * .7, cos(a) * 3.5), 1.4, FUR, (sin(a), .8, cos(a)), .5)
k.piece("vambrace_l")
k.plate("fore", arm, 2.05, 2.05, 0, 360, -3.8, -8.8, SKIN, lambda u, v: .18, 9, 1, None); k.ring("bangle", (1, -5.4, 0), 2.55, .4, GOLD, 10, 5, "y"); k.ring("bangle", (1, -8.0, 0), 2.6, .55, GOLD, 10, 5, "y")
for i in range(3): k.leaf("mark", [(3.35, -6.0 - i * .6, -1.4 + i * .4), (3.42, -6.3 - i * .6, 0), (3.35, -6.0 - i * .6, 1.4 - i * .4)], .26, TIP, (1, 0, 0), (.2, 1, .2), .2, detail=True)
k.piece("gauntlet_l")
k.plate("hand", arm, 2.05, 2.05, 0, 360, -8.8, -10.4, SKIN, lambda u, v: .2, 9, 1, None); eye((3.4, -9.6, 0), (1, 0, 0), .85); fingers(CLAW, .44, 1.0)
k.piece("greave_l")
k.plate("trouser", leg, 2.05, 2.05, 0, 360, -1.0, -8.6, CLOTH, lambda u, v: .3 + 1.0 * sin(pi * v * .75), 10, 2, None); k.ring("tie", (0, -8.6, 0), 2.7, .5, SASH, 10, 5, "y")
k.plate("shin", leg, 2.05, 2.05, 0, 360, -8.6, -10.4, FUR, lambda u, v: .25, 9, 1, None)
for i in range(7): a = i * 2 * pi / 7; k.tuft((sin(a) * 2.2, -9.2, cos(a) * 2.2), (sin(a) * 3.4, -11.6, cos(a) * 3.4), 1.4, FUR, (sin(a), 0, cos(a)), .3)
k.shell("paw", lambda u, v: (sin(u * 2 * pi) * (2.5 - .3 * v), -10.2 - 1.8 * v ** .7, .7 + cos(u * 2 * pi) * (2.6 + 1.0 * sin(pi * v * .6))), 9, 2, FUR, 0)
for i in range(3): x = (i - 1) * 1.35; k.tube("claw", [(x, -11.2, 3.2), (x * 1.1, -12.0, 5.0)], [.55, .03], CLAW, 4, sub=1)
# ---- the nine tails: four at each side (they move with the wing beat), the ninth is the chain of links
k.piece("wing_in_l")
for i, (a0, ln, curl) in enumerate(((20, 24, 16), (50, 24, 28), (80, 22, 38), (110, 19, 50))):
    n, spine = 6, []; x, y = 1.0 + i * .35, -9.6 - i * .5
    for j in range(n + 1): spine.append((x, y, -3.2 - i * .4 - 5.0 * sin(pi * .85 * j / n))); a = rad(a0 + curl * (.9 - 1.9 * j / n)); x += sin(a) * ln / n; y += cos(a) * ln / n
    P = [back(p) for p in spine]; R = [.6, 1.4, 2.3, 2.9, 2.9, 2.0, .06]
    k.tube("tail", P, R, FUR, 7, sub=1); k.tube("tip", [P[4].lerp(P[5], .3), P[5], P[6].lerp(P[5], .04)], [2.72, 2.1, .12], TIP, 7, True, sub=2)
    for j in range(5):
        c = P[2 + j // 2]; d = (P[3 + j // 2] - c).normalized(); q = K.Matrix.Rotation(j * 2.4, 3, d) @ d.orthogonal().normalized(); k.tuft(c + q * 1.8, c + d * 6.0 + q * 3.4, 1.7, TIP if j == 4 else FUR, tuple(q), .5)
k.piece("tail_seg"); k.tube("seg", [(0, 0, .6), (0, 0, -3), (0, 0, -6.6)], [1.6, 2.2, 1.9], FUR, 7, sub=1)
k.piece("tail_tip"); k.tube("tip", [(0, 0, 1), (0, 0, -4), (0, .6, -9), (0, 1.6, -14), (0, 3.4, -19)], [2.6, 3.8, 3.8, 2.6, .06], FUR, 7, sub=1); k.tube("dusk", [(0, 1.0, -11), (0, 1.6, -14), (0, 3.4, -19)], [3.5, 2.7, .1], TIP, 7, True, sub=2)
for i in range(4): a = i * pi / 2 + .4; k.tuft((sin(a) * 3.0, cos(a) * 3.0, -4), (sin(a) * 4.2, cos(a) * 4.2 + .8, -11), 2.0, FUR, (sin(a), cos(a), 0), .7)
K.finish(k, "valefor", "b", sys.argv[1], *((256, 1024) if draft else (384, 1536)), budget=5000)
