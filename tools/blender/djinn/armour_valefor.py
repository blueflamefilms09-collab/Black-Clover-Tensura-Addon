"""Valefor's Djinn Equip, modelled in Blender: python armour_valefor.py <out dir> [draft].
From Magi (docs/sinbad_boss_lore.md): a nine-tailed fox with white fur, long white hair, fox ears and an eye on each palm; his vessel is a gold necklace with a red jewel. The thief's sash and keys are this mod's."""
import math, os, sys
sys.dont_write_bytecode = True
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import armour_kit as K
from armour_kit import back, scroll

draft = len(sys.argv) > 2
K.start(6 if draft else 8); K.FALL = .4
k = K.Kit()
sin, cos, pi, rad = math.sin, math.cos, math.pi, math.radians
peak = lambda u, w=1.0: max(0.0, 1 - abs(u - .5) * 2 / w)
sq = lambda a, p=.7: (math.copysign(abs(sin(a)) ** p, sin(a)), math.copysign(abs(cos(a)) ** p, cos(a)))     # a direction round the squarish body

FUR = K.metal("fur", (226, 222, 240), .75, (255, 255, 255), .0, ribs=3.2, dark=.3, bump=.4)
HAIR = K.metal("hair", (206, 206, 232), .6, (255, 255, 255), .05, ribs=5.0, dark=.28, bump=.35)
DUSK = K.metal("dusk", (92, 66, 190), .6, (190, 170, 255), .1, ribs=3.2, dark=.2, bump=.4)
PLATE = K.metal("plate", (78, 56, 168), .26, (214, 196, 255), .8, dark=.07, bump=.3)
CLOTH = K.metal("cloth", (52, 36, 116), .7, (140, 120, 220), .0, dark=.16, bump=.25)
SILK = K.metal("silk", (168, 28, 46), .5, (255, 150, 140), .1, dark=.14, bump=.2)
GOLD = K.metal("gold", (226, 170, 66), .2, (255, 246, 204), 1.0, dark=.07)
CLAW = K.metal("claw", (60, 48, 84), .3, (220, 210, 250), .4, dark=.1)
PINK = K.metal("pink", (232, 150, 176), .7, (255, 220, 230), .0, ribs=3.0, dark=.3)
RED = K.light("red", (255, 40, 50), 1.6, (255, 80, 86))
FOX = K.light("foxfire", (70, 70, 255), 1.3, (128, 122, 255))
PALE = K.light("pale", (150, 160, 255), 1.6, (226, 230, 255))


def eye(at, n, r):                                                               # the eye that opens in the palm
    k.gem(at, r, PALE, n, 1.0, GOLD); a = [at[i] + n[i] * r * .66 for i in range(3)]; k.tube("slit", [(a[0], a[1] + r * .5, a[2]), tuple(a[i] + n[i] * .04 for i in range(3)), (a[0], a[1] - r * .5, a[2])], [.05, r * .26, .05], CLAW, 4, True, sub=2)


def key(x, y, z, r=1.0):                                                         # a gold key that hangs on the sash
    k.ring("bow", (x, y - .7 * r, z), .62 * r, .2 * r, GOLD, 8, 4); k.tube("shaft", [(x, y - 1.3 * r, z), (x, y - 3.6 * r, z + .1)], [.2 * r, .17 * r], GOLD, 4, sub=1)
    for i in (2.9, 3.5): k.tube("bit", [(x, y - i * r, z + .08), (x + .85 * r, y - i * r, z + .08)], [.2 * r, .2 * r], GOLD, 4, sub=1)


# ---- head: a white fox mask pushed up on the brow
k.piece("crest")
k.plate("band", (0, 0, 0), 4.3, 4.3, -104, 104, lambda u: 7.2 + .5 * peak(u, .5), lambda u: 6.0 - .4 * peak(u, .3), GOLD, lambda u, v: .3 + .15 * sin(pi * v), 14, 1, GOLD, .2, box=.36, engrave=[(scroll(.5 + s * .3, .5, .24, 0, s, .2), .1) for s in (1, -1)])
def mask(u, v): x = (u - .5) * 2; w = 3.0 * (1 - .62 * v ** 1.5) * (1 - .1 * (1 - v)); return (x * w, 10.6 - 4.6 * v - .3 * abs(x), 4.55 + 1.5 * (1 - x * x) ** .7 + 1.5 * max(0, v - .35) * (1 - abs(x)))
k.shell("mask", mask, 10, 4, FUR, .3); k.tube("rim", [mask(0, 1 - i / 8) for i in range(9)] + [mask(i / 12, 0) for i in range(13)] + [mask(1, i / 8) for i in range(9)] + [mask(1 - i / 8, 1) for i in range(9)], .2, GOLD, 5, True, sub=1)
for s in (1, -1):
    e = lambda u, v, up=.1: (lambda p: (p[0], p[1], p[2] + up))(mask(.5 + s * u, v))
    k.leaf("maskeye", [e(.1, .62), e(.22, .46), e(.36, .34)], .44, PALE, (0, 0, 1), (.2, 1, .05), .3, detail=True); k.leaf("liner", [e(.06, .72, .02), e(.22, .46, .02), e(.45, .24, .02)], .72, SILK, (0, 0, 1), (.2, 1, .05), .25, detail=True)
    for i in range(2): k.tube("whisker", [e(.24, .74 + i * .1), e(.4, .7 + i * .12)], [.12, .03], SILK, 4, True, sub=2)
    k.leaf("maskear", [(s * 1.7, 9.6, 5.0), (s * 2.4, 11.8, 4.9), (s * 2.7, 13.4, 4.6)], 1.05, FUR, (0, 0, 1), (1, .7, .04), .4); k.leaf("inner", [(s * 1.8, 10.2, 5.42), (s * 2.4, 11.8, 5.25), (s * 2.65, 12.8, 4.9)], .5, SILK, (0, 0, 1), (1, .7, .04), .3, detail=True)
k.leaf("flame", [mask(.5, .3), (0, 9.8, 6.2), (0, 10.5, 6.0)], .34, SILK, (0, 0, 1), (.3, 1, .05), .3, detail=True); k.gem(tuple(a + b for a, b in zip(mask(.5, .97), (0, .1, .05))), .44, CLAW)
for s in (1, -1):                                                                # a red cord with a tassel at each side
    k.gem((s * 4.35, 6.6, 2.6), .5, RED, (s, 0, 0), setting=GOLD); k.tube("cord", [(s * 4.6, 6.2, 2.7), (s * 4.95, 4.2, 2.9), (s * 4.8, 2.4, 2.8)], .18, SILK, 4, sub=1); k.tube("tassel", [(s * 4.8, 2.5, 2.8), (s * 4.85, 1.8, 2.8), (s * 4.9, .1, 2.9)], [.24, .5, .62], SILK, 5, sub=1)
k.piece("helm")
k.skull(HAIR, lift=.5, a=94)
for r, (n, y, ln) in enumerate(((9, 7.4, 17.0), (8, 6.0, 12.0))):                # the long white hair, dusk at its ends
    for i in range(n):
        a = rad(101 + 158 * i / (n - 1)); q = max(abs(sin(a)), abs(cos(a))); x, z = sin(a) / q * (4.35 + r * .2), cos(a) / q * (4.35 + r * .2); low = y - ln * (1 - .42 * abs(i / (n - 1) - .5) * 2) - (i % 2) * 1.6
        k.leaf("lock", [(x, y, z), (x * 1.12, y * .45, z * 1.12 - .2), (x * 1.0, (low + y) * .32, z * 1.12 - .7), (x * (1.12 + .1 * (i % 2)), low, z * 1.3 - 1.0)], 1.35, HAIR, (sin(a), 0, cos(a)), (.7, 1, .95, .05), .28)
        k.leaf("ends", [(x * 1.04, (low + y) * .32 - .28 * abs(low), z * 1.18 - .8), (x * (1.12 + .1 * (i % 2)), low, z * 1.31 - 1.02)], 1.0, DUSK, (sin(a), 0, cos(a)), (.8, .05), .6, detail=True)
for s in (1, -1): k.leaf("sidelock", [(s * 3.7, 7.7, 4.2), (s * 4.35, 4.0, 4.5), (s * 4.0, .6, 4.55), (s * 4.5, -3.4, 4.1)], .85, HAIR, (s * .5, 0, 1), (.6, 1, .8, .04), .28); k.ring("cuff", (s * 4.05, .6, 4.55), .72, .3, GOLD, 6, 4, "y")
for i in range(5): k.tuft(((i - 2) * 1.2, 8.4, 2.4), ((i - 2) * 1.9, 9.4 + i % 2, -4.4), 1.3, HAIR, (0, 1, .3), .9)
for s in (1, -1):
    for i in range(3): k.leaf("mark", [(s * 1.7, 2.5 - i * .8, 4.06), (s * 2.7, 2.6 - i * .95, 4.1), (s * 3.8, 3.0 - i * 1.1, 4.06)], .2, FOX, (0, 0, 1), (.3, 1, .05), .15)
k.piece("horn_l")                                                                # the great ears
E1 = [(2.5, 7.4, .3), (3.6, 10.6, .1), (5.0, 14.2, -.5), (5.9, 17.6, -1.4)]
def ear(u, v): i = min(2, int(v * 3)); t = v * 3 - i; p = [E1[i][j] * (1 - t) + E1[i + 1][j] * t for j in range(3)]; w = 2.35 * (1 - v) ** .72 * (.8 + .9 * v * (1 - v)); a = rad(-130 + 260 * u); return (p[0] + w * sin(a) * .95, p[1] - .3 * w * sin(a), p[2] - w * cos(a) * .72 + .5 * w)
k.shell("ear", lambda u, v: ear(1 - u, 1 - v * .999), 8, 5, FUR, .35); k.leaf("inner", [(2.6, 8.0, .55), (3.7, 10.7, .2), (5.0, 14.0, -.45), (5.6, 16.4, -1.0)], 1.6, PINK, (0, -.1, 1), (.9, 1, .6, .05), .1)
k.shell("eartip", lambda u, v: tuple(a * 1.0 + b * .06 for a, b in zip(ear(1 - u, 1 - v * .36), (0, 0, -3))), 8, 3, DUSK, .2, detail=True)
for i in range(4): k.tuft((2.0 + i * .5, 7.9, 1.2), (2.2 + i * .85, 12.4 - abs(i - 1.5) * .8, 1.9), .62, FUR, (0, 0, 1), .4)
k.ring("earring", (5.0, 11.2, .2), .8, .2, GOLD, 8, 4); k.gem((5.0, 10.2, .4), .42, RED)
# ---- body
k.piece("chest")
k.plate("breast", (0, 0, 0), 4.05, 2.05, -84, 84, -.2, lambda u: -7.6 - .6 * peak(u), PLATE, lambda u, v: .35 + .6 * math.exp(-((abs(u - .5) * 2 - .45) / .32) ** 2) * sin(pi * min(1, v + .06)), 14, 4, GOLD, .26, engrave=[(scroll(.5 + s * .24, .62, .2, 0, s, .5), .13) for s in (1, -1)], em=GOLD)
k.plate("back", (0, 0, 0), 4.05, 2.05, 96, 264, -.2, -7.8, PLATE, lambda u, v: .3 + .2 * peak(u, .5), 8, 3, GOLD, .22)
k.plate("obi", (0, 0, 0), 4.05, 2.05, 0, 360, -7.2, -10.4, SILK, lambda u, v: .55 + .15 * sin(pi * v), 14, 2, GOLD, .18)
for i in range(4): k.tube("fold", [(sq(rad(j * 15))[0] * 4.75, -7.6 - i * .72 + .12 * sin(j), sq(rad(j * 15))[1] * 2.75) for j in range(25)], .1, CLOTH, 4, True, sub=1)
k.plate("fur", (0, 0, 0), 4.05, 2.1, 0, 360, .9, -2.6, FUR, lambda u, v: .4 + .9 * v, 14, 1, None, box=.8)
for r, (n, y, ln, w) in enumerate(((16, .2, 4.4, 1.25), (14, .9, 2.7, 1.1))):      # the ruff of white fur
    for i in range(n): a = 2 * pi * (i + .5 * r) / n; x, z = sq(a); k.tuft((x * 3.6, y + .3, z * 2.0), (x * (6.0 - r * .7), y - ln - (i % 2) * .7, z * (3.9 - r * .4) + .3 * z), w, FUR, (sin(a), .5, cos(a)), .55)
for i in range(13): a = rad(-60 + i * 10); k.gem((6.0 * sin(a), -.7 - 2.3 * cos(a) ** 3, 3.0 + 1.6 * cos(a)), .38, GOLD)     # his vessel: a gold necklace with a red jewel
k.gem((0, -4.1, 4.5), 1.35, RED, long=1.25, setting=GOLD)
for i in range(5): a = rad(-60 + i * 30); k.tube("ray", [(sin(a) * 1.5, -4.2 - cos(a) * 1.7, 4.5), (sin(a) * 2.4, -4.2 - cos(a) * 2.9, 4.4)], [.32, .04], GOLD, 5, sub=1)
k.piece("belt")
k.plate("belt", (0, 0, 0), 4.1, 2.1, 0, 360, -10.0, -11.2, GOLD, lambda u, v: .6 + .15 * sin(pi * v), 14, 1, GOLD, .2, engrave=[(scroll((i + .5) / 14, .5, .32, pi * i, 1, .1), .1) for i in range(14)])
for s in (1, -1): k.leaf("knot", [(0, -10.2, 3.2), (s * 1.7, -9.3, 3.8), (s * 2.9, -10.5, 3.2)], .95, SILK, (0, 0, 1), (.4, 1, .5), .45); k.leaf("ribbon", [(s * .4, -10.6, 3.3), (s * 1.2, -13.4, 3.9), (s * 1.0, -16.2, 3.5), (s * 1.9, -18.4, 3.7)], .72, SILK, (0, 0, 1), (.5, .9, 1, .6), .12, GOLD, .1)
k.gem((0, -10.3, 3.8), .8, FOX, setting=GOLD); key(3.5, -11.0, 3.0, 1.0); key(4.4, -10.9, 1.9, .8); key(-3.7, -11.0, 2.9, .9)
def panel(a0, a1, ln, m, flare=1.5):                                             # a panel of the long coat, hemmed in white fur
    def f(u, v): a = rad(a0 + (a1 - a0) * u); x, z = sq(a); o = .55 + flare * v ** 1.3 + .18 * cos(u * 14) * v; return (x * (4.1 + o), -10.9 - ln * v, z * (2.2 + o))
    k.shell("coat", f, 6, 3, m, .15); n = 6
    for i in range(n): p, q = f((i + .5) / n, .93), f((i + .5) / n, 1.0); k.tuft(p, (q[0] * 1.03, q[1] - 1.7, q[2] * 1.03), .95, FUR, (p[0], 0, p[2]), .1)
    for e in (0, 1): k.tube("hem", [f(e, j / 8) for j in range(9)], .18, GOLD, 5, True, sub=1)
    for q in range(3): c, h = .25 + q * .25, .62 + .12 * (q % 2); k.leaf("flame", [f(c - .02, h + .1), f(c + .03, h - .04), f(c, h - .2)], .55, FOX, (f(c, h)[0], 0, f(c, h)[2]), (.4, 1, .04), .3, detail=True)
panel(24, 100, 6.6, CLOTH); panel(-100, -24, 6.6, CLOTH); panel(106, 176, 8.0, CLOTH, 2.0); panel(184, 254, 8.0, CLOTH, 2.0)
# ---- the left arm (x -1..3, y 2..-10)
arm = (1, 0, 0)
k.piece("pauldron_l")
def cap(u, v): a = rad(-25 + 230 * u); r = .12 + 2.9 * sin(v * pi / 2); return (1 + sin(a) * r * 1.04 + .4 * v, 3.7 - 2.4 * v ** 2.4, cos(a) * r)
k.shell("cap", cap, 9, 3, PLATE, .3); k.tube("rim", [cap(i / 20, 1) for i in range(21)], .28, GOLD, 6, True, sub=1); k.gem((3.2, 2.9, 0), .8, FOX, (.8, .6, 0), setting=GOLD)
for i in range(3): k.tube("scratch", [cap(.3 + i * .16, .35), cap(.34 + i * .16, .85)], [.05, .16], GOLD, 4, True, sub=2)
for r in range(2):
    for i in range(8 - r): a = rad(-20 + 220 * (i + r * .5) / 7); x, z = sin(a), cos(a); k.tuft((1 + x * 2.7, 1.5 - r * .2, z * 2.6), (1 + x * (4.3 - r * .4), -2.6 - (i % 2) * .8 + r * 1.4, z * (3.9 - r * .3)), 1.1, (DUSK, FUR)[r], (x, .3, z), .5)
k.plate("sleeve", arm, 2.05, 2.05, 0, 360, .4, -4.0, CLOTH, lambda u, v: .22, 9, 2, None)
k.piece("vambrace_l")
k.plate("bracer", arm, 2.05, 2.05, 0, 360, -4.2, -8.6, PLATE, lambda u, v: .5 - .2 * v, 10, 2, GOLD, .24)
k.plate("guard", arm, 2.25, 2.25, 40, 140, lambda u: -4.0 + 1.0 * peak(u), lambda u: -7.6 - .9 * peak(u), GOLD, lambda u, v: .55 + .2 * peak(u), 6, 2, None, engrave=[(scroll(.5, .5, .34, 0, 1, .7), .13)], em=GOLD); k.gem((4.15, -5.9, 0), .55, FOX, (1, 0, 0), setting=GOLD)
for i in range(9): a = i * 2 * pi / 9; k.tuft((1 + sin(a) * 2.3, -4.3, cos(a) * 2.3), (1 + sin(a) * 3.5, -2.2 - i % 2 * .6, cos(a) * 3.5), 1.0, FUR, (sin(a), 0, cos(a)), .1)
k.piece("gauntlet_l")
k.plate("cuff", arm, 2.05, 2.05, 0, 360, -8.4, -9.2, GOLD, lambda u, v: .45, 8, 1, GOLD, .18)
k.plate("hand", arm, 2.05, 2.05, 10, 170, -9.0, lambda u: -10.6 - .5 * peak(u), FUR, lambda u, v: .34 + .2 * sin(pi * v), 6, 2, None); eye((3.5, -9.9, 0), (1, 0, 0), .62); eye((-1.15, -9.3, 0), (-1, 0, 0), .8)
for i in range(4): z = -1.65 + i * 1.1; k.tube("claw", [(2.75, -9.9, z), (3.2, -11.0, z * 1.05), (2.8, -12.1, z * 1.05), (1.9, -12.9, z)], [.46, .46, .3, .03], CLAW, 4, sub=1)
k.tube("thumb", [(.4, -9.6, 2.3), (.3, -10.8, 2.75), (.6, -11.9, 2.3)], [.42, .38, .03], CLAW, 5, sub=1)
# ---- the left leg (x -2..2, y 0..-12): a fox's leg
leg = (0, 0, 0)
k.piece("greave_l")
k.plate("under", leg, 2.05, 2.05, 0, 360, -2.4, -9.8, FUR, lambda u, v: .28 + .3 * sin(v * pi), 8, 2, None)
k.plate("shinplate", leg, 2.05, 2.15, -70, 70, lambda u: -5.2 + 1.2 * peak(u), lambda u: -9.2 - .8 * peak(u), PLATE, lambda u, v: .5 + .35 * peak(u, .5), 8, 2, GOLD, .22, engrave=[(scroll(.5, .5, .28, 0, 1, .8), .13)], em=GOLD); k.gem((0, -5.0, 3.1), .7, FOX, setting=GOLD)
for i in range(9): a = rad(i * 40 + 20); k.tuft((sin(a) * 2.2, -9.0, cos(a) * 2.2), (sin(a) * 3.3, -11.3 - i % 2 * .4, cos(a) * 3.3), 1.1, FUR, (sin(a), 0, cos(a)), .3)
for i in range(5): a = rad(i * 40 + 100); k.tuft((sin(a) * 2.2, -5.0, cos(a) * 2.2), (sin(a) * 3.6, -8.2 - i % 2, cos(a) * 3.6), 1.2, FUR, (sin(a), 0, cos(a)), .4)
k.ring("anklet", (0, -9.3, 0), 2.75, .32, GOLD, 10, 5, "y")
k.shell("paw", lambda u, v: (sin(u * 2 * pi) * (2.45 - .35 * v), -10.2 - 1.8 * v ** .7, .7 + cos(u * 2 * pi) * (2.6 + .9 * sin(pi * v * .6))), 10, 2, FUR, 0)
for i in range(3): x = (i - 1) * 1.35; k.tube("toe", [(x, -10.9, 2.7), (x * 1.08, -11.2, 3.9), (x * 1.1, -11.7, 4.3)], [.75, .72, .4], FUR, 5, sub=1); k.tube("claw", [(x * 1.1, -11.3, 4.3), (x * 1.15, -12.0, 5.3)], [.34, .03], CLAW, 4, sub=1)
# ---- the nine tails: four at each side (they move with the wing beat), the ninth is the chain of links
k.piece("wing_in_l")
for i, (a0, ln, curl) in enumerate(((22, 27, 14), (50, 27, 26), (78, 25, 38), (106, 21, 52))):
    n, spine = 6, []; x, y = 1.0 + i * .35, -9.6 - i * .5
    for j in range(n + 1):
        spine.append((x, y, -3.2 - i * .4 - 5.0 * sin(pi * .85 * j / n))); a = rad(a0 + curl * (.9 - 1.9 * j / n)); x += sin(a) * ln / n; y += cos(a) * ln / n
    P = [back(p) for p in spine]; prof = [.55, 1.35, 2.1, 2.55, 2.5, 1.7, .06]
    k.tube("tail", P, prof, FUR, 7, sub=1)
    def at(t): j = min(n - 1, int(t * n)); f = t * n - j; return P[j] * (1 - f) + P[j + 1] * f, prof[j] * (1 - f) + prof[j + 1] * f, (P[j + 1] - P[j]).normalized()
    k.tube("tip", [at(t)[0] for t in (.72, .8, .9, .985)], [at(t)[1] * 1.07 for t in (.72, .8, .9, .985)], DUSK, 9, True, sub=2)
    for j in range(8):                                                           # the fur stands off the tail and is dusk near its end
        t = .2 + .08 * j; c, r, d = at(t); s = d.orthogonal().normalized(); q = K.Matrix.Rotation(j * 2.4, 3, d) @ s; e = at(min(.97, t + .2)); k.tuft(c + q * r * .8, e[0] + q * (e[1] + .75), 1.25, DUSK if t > .62 else FUR, tuple(q), .5)
k.piece("tail_seg")
k.tube("seg", [(0, 0, .6), (0, 0, -3), (0, 0, -6.6)], [1.5, 2.0, 1.7], FUR, 7, sub=1)
for i in range(6): a = i * pi / 3; k.tuft((sin(a) * 1.5, cos(a) * 1.5, -1.0 - i % 2 * 1.4), (sin(a) * 2.7, cos(a) * 2.7, -5.6 - i % 2 * 1.4), 1.2, FUR, (sin(a), cos(a), 0), .4)
k.piece("tail_tip")
k.tube("tip", [(0, 0, 1), (0, 0, -4), (0, .6, -9), (0, 1.6, -14), (0, 3.4, -20)], [2.7, 3.8, 3.9, 2.6, .06], FUR, 7, sub=1); k.tube("dusk", [(0, .5, -8.6), (0, 1.6, -14), (0, 3.4, -20)], [4.1, 2.75, .1], DUSK, 9, True, sub=3)
for i in range(6): a = i * pi / 3 + .3; k.tuft((sin(a) * 3.0, cos(a) * 3.0, -3 - i % 2 * 3), (sin(a) * 4.2, cos(a) * 4.2 + .8, -12 - i % 2 * 3), 1.9, DUSK if i % 2 else FUR, (sin(a), cos(a), 0), .7)
# ---- foxfire that hangs behind the shoulders
k.piece("backdrop")
for i in range(7):
    a = rad(-66 + i * 22); r = 15.5 if i % 2 else 18.0; x, y = sin(a) * r, cos(a) * r - 1.5; h = 1.25 if i % 2 else 1.6
    k.tube("fire", [(x, y - 1.3 * h, 0), (x, y - .4 * h, 0), (x + .35 * h, y + .8 * h, 0), (x - .3 * h, y + 2.6 * h, 0)], [.25 * h, .95 * h, .6 * h, .04], FOX, 5, sub=1)
    k.leaf("tongue", [(x - .5 * h, y - .3 * h, .1), (x - 1.0 * h, y + .7 * h, .1), (x - .75 * h, y + 1.7 * h, .1)], .4 * h, FOX, (0, 0, 1), (.8, 1, .05), .4)
    k.tube("heart", [(x, y - .8 * h, .5 * h), (x + .1 * h, y + .6 * h, .55 * h)], [.3 * h, .1 * h], PALE, 5, True, sub=2)
K.finish(k, "valefor", "b", sys.argv[1], *((512, 1024) if draft else (768, 1536)), budget=5000)
