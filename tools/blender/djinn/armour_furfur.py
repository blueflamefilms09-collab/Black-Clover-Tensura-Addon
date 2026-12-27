"""Furfur's Djinn Equip, modelled in Blender: python armour_furfur.py <out dir> [draft].
From Magi (docs/sinbad_boss_lore.md): antlers that stand straight up at both sides, long messy black hair, much jewelry, a silver necklace as his vessel; rending darkness. The winged stag is the Furfur of legend, the bells are this mod's voice of ruin."""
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
from mathutils import Vector as V
BLACK = K.metal("black", (40, 32, 58), .55, (150, 130, 196), .1, ribs=4.5, dark=.22, bump=.4)
FUR = K.metal("fur", (62, 48, 82), .8, (170, 150, 206), .0, ribs=3.2, dark=.22, bump=.4)
NIGHT = K.metal("night", (66, 46, 114), .28, (190, 164, 255), .8, dark=.08, bump=.3)
VIOLET = K.metal("violet", (120, 70, 196), .3, (232, 206, 255), .75, dark=.08, bump=.3)
SILVER = K.metal("silver", (196, 194, 214), .18, (255, 255, 255), 1.0, dark=.07)
BONE = K.metal("bone", (214, 200, 178), .5, (255, 250, 236), .0, ribs=2.4, dark=.22, bump=.4)
CLOTH = K.metal("cloth", (44, 26, 76), .75, (130, 100, 196), .0, dark=.18, bump=.25)
PLUME = K.metal("plume", (128, 84, 206), .55, (226, 204, 255), .1, ribs=2.0, dark=.25, bump=.35)
RAVEN = K.metal("raven", (76, 58, 122), .42, (176, 154, 244), .25, ribs=1.6, dark=.22, bump=.35)
HOOF = K.metal("hoof", (34, 28, 44), .3, (150, 140, 180), .3, dark=.15)
AMETHYST = K.light("amethyst", (190, 80, 255), 1.6, (222, 150, 255))


def bell(at, r, axis=(0, -1, 0)):
    p = lambda t: tuple(at[i] + axis[i] * t * r for i in range(3)); k.tube("bell", [p(0), p(.5), p(1.5), p(2.0)], [r * .35, r * .8, r, r * 1.25], SILVER, 5, sub=1); k.gem(p(2.0), r * .42, AMETHYST, axis)


def chain(pts, n, r=.2):                                                         # beads along a hanging line
    P = [V(p) for p in pts]
    for i in range(n): t = i / (n - 1) * (len(P) - 1); j = min(len(P) - 2, int(t)); f = t - j; k.gem(tuple(P[j] * (1 - f) + P[j + 1] * f), r, SILVER)
    k.tube("chain", P, r * .5, SILVER, 4, sub=2)


# ---- head
k.piece("crest")
k.plate("circlet", (0, 0, 0), 4.3, 4.3, -110, 110, lambda u: 7.0 + 1.2 * peak(u, .5), lambda u: 6.2 - 1.4 * peak(u, .22), SILVER, lambda u, v: .3 + .3 * peak(u, .3), 14, 1, SILVER, .2, box=.36, engrave=[(scroll(.5 + s * .25, .5, .2, 0, s, .25), .11) for s in (1, -1)], em=NIGHT)
k.tube("moon", [(cos(rad(d)) * 2.5, 9.0 + sin(rad(d)) * 2.5, 4.95) for d in range(-215, 36, 25)], [.05, .3, .5, .66, .76, .8, .76, .66, .5, .3, .05], SILVER, 6, sub=1, flat=.6)   # a crescent on its back
k.gem((0, 8.9, 5.0), 1.05, AMETHYST, long=1.3, setting=SILVER); k.leaf("drop", [(0, 5.6, 4.95), (0, 4.6, 5.05), (0, 3.6, 4.9)], .4, AMETHYST, (0, 0, 1), (.2, 1, .05), .5)
for s in (1, -1):
    chain([(s * .9, 6.2, 4.9), (s * 2.3, 5.3, 4.8), (s * 3.9, 6.3, 4.6)], 7, .2); k.tube("ray", [(s * 2.6, 7.4, 4.8), (s * 4.0, 8.8, 4.5), (s * 5.0, 10.8, 3.8)], [.45, .34, .03], SILVER, 5, sub=1)
k.piece("horn_l")                                                                # the antlers: straight up, tines forward and out, bells on them
B = [(2.6, 7.6, .6), (4.2, 10.0, 0), (5.2, 13.6, -.5), (5.4, 17.6, -.5), (4.7, 21.4, .1), (3.6, 24.4, 1.0)]
k.tube("beam", B, [1.2, 1.05, .92, .78, .55, .04], BONE, 7, sub=2)
for pts, r in ((((4.0, 9.8, .2), (5.0, 11.0, 2.8), (5.2, 13.4, 4.8)), .62), (((5.2, 13.2, -.4), (8.0, 14.6, .2), (9.6, 17.6, .8)), .64), (((5.4, 16.8, -.5), (6.4, 18.2, 1.8), (6.6, 20.8, 3.0)), .54), (((5.1, 19.2, -.3), (7.0, 20.8, -.8), (7.8, 23.6, -.8)), .48)): k.tube("tine", pts, [r, r * .8, .04], BONE, 5, sub=2)
for p, r in (((3.5, 9.0, .25), 1.22), ((5.05, 13.0, -.42), 1.06)): k.ring("hoop", p, r, .26, SILVER, 9, 5, "y")
for p, l, r in (((8.4, 15.2, .3), 1.8, .5), ((6.3, 18.1, 1.7), 1.4, .42), ((5.0, 11.2, 3.0), 1.4, .42)): k.tube("cord", [p, (p[0], p[1] - l, p[2])], .09, SILVER, 4, sub=1); bell((p[0], p[1] - l, p[2]), r)
k.piece("helm")
k.skull(BLACK, lift=.7, a=92)
for r, (n, y, ln) in enumerate(((10, 7.6, 18.5), (9, 6.6, 13.0), (7, 8.2, 8.5))):  # long wild black hair, no two locks the same way
    for i in range(n):
        a = rad(97 + 166 * i / (n - 1)); q = max(abs(sin(a)), abs(cos(a))); w = sin(i * 2.4 + r * 1.7); x, z = sin(a) / q * (4.3 + r * .25), cos(a) / q * (4.3 + r * .25); low = y - ln * (1 - .35 * abs(i / (n - 1) - .5) * 2) + 2.0 * w; sx = 1.1 * w
        k.leaf("lock", [(x, y, z), (x * 1.2 + sx * .3, y * .5, z * 1.2 - .2), (x * 1.08 - sx * .6, (low + y) * .3, z * 1.18 - .8), (x * 1.3 + sx, low, z * 1.42 - 1.2)], 1.3, BLACK, (sin(a), 0, cos(a)), (.7, 1, .8, .04), .28)
        if i % 3 == 1: k.leaf("streak", [(x * 1.12 - sx * .5, (low + y) * .33, z * 1.2 - .8), (x * 1.3 + sx, low, z * 1.43 - 1.2)], .55, PLUME, (sin(a), 0, cos(a)), (.6, .04), .8, detail=True)
for s in (1, -1):
    for i in range(2): k.leaf("bang", [(s * (2.7 + i * 1.0), 8.0, 4.4), (s * (3.6 + i * .7), 4.6 - i, 4.7 - i * .3), (s * (3.1 + i * 1.1), 1.4 - i * 3.0, 4.6 - i * .3), (s * (4.0 + i * .9), -1.6 - i * 3.0, 4.2)], .72, BLACK, (s * .5, 0, 1), (.7, 1, .7, .03), .28)
    k.leaf("mark", [(s * 1.7, 2.8, 4.06), (s * 2.5, 1.9, 4.1), (s * 2.3, .6, 4.06)], .24, AMETHYST, (0, 0, 1), (.3, 1, .04), .15); k.leaf("mark", [(s * 2.9, 2.7, 4.06), (s * 3.5, 2.1, 4.1), (s * 3.5, 1.2, 4.06)], .2, AMETHYST, (0, 0, 1), (.3, 1, .04), .15)
for i in range(6): w = sin(i * 2.1); k.tuft(((i - 2.5) * 1.1, 8.4, 3.0 + w), ((i - 2.5) * 2.0, 10.4 + w, -4.4), 1.25, BLACK, (0, 1, .3), 1.0)
k.piece("ears")                                                                  # a stag's ears and heavy silver rings
for s in (1, -1):
    k.leaf("ear", [(s * 4.1, 4.4, .2), (s * 6.4, 4.8, -.4), (s * 8.8, 4.0, -1.4)], 1.25, FUR, (0, .15, 1), (.6, 1, .04), .4); k.leaf("inner", [(s * 4.8, 4.5, .55), (s * 6.4, 4.75, .25), (s * 8.0, 4.25, -.6)], .65, PLUME, (0, .15, 1), (.6, 1, .04), .3, detail=True)
    for i in range(2): k.ring("ring", (s * (6.0 + i * 1.3), 3.3 - i * .1, -.2 - i * .4), .7, .16, SILVER, 8, 4)
    k.gem((s * 4.4, 3.4, .8), .45, AMETHYST, (s, 0, .3), setting=SILVER); bell((s * 4.6, 2.6, .8), .5)
# ---- body
k.piece("chest")
k.plate("breast", (0, 0, 0), 4.05, 2.05, -86, 86, -.2, lambda u: -7.0 - 1.4 * peak(u, .8), NIGHT, lambda u, v: .38 + .75 * math.exp(-((abs(u - .5) * 2 - .45) / .34) ** 2) * sin(pi * min(1, v + .06)), 14, 4, SILVER, .26, engrave=[(scroll(.5 + s * .24, .58, .26, 0, s, .5), .14) for s in (1, -1)], em=SILVER)
k.plate("ribs", (0, 0, 0), 4.05, 2.05, -84, 84, -7.0, -10.4, CLOTH, lambda u, v: .28, 10, 1, None)
for i in range(2):                                                               # ribs of silver, open in the middle
    for s in (1, -1): k.tube("rib", [(s * .6, -8.9 - i * .75, 2.75), (s * 2.6, -8.1 - i * .9, 2.65), (s * 4.45, -7.5 - i * 1.0, .9)], [.08, .32, .2], SILVER, 4, sub=1)
k.plate("back", (0, 0, 0), 4.05, 2.05, 96, 264, -.2, -10.2, NIGHT, lambda u, v: .3 + .2 * peak(u, .5), 8, 3, SILVER, .22)
for r, (n, y, ln, w) in enumerate(((15, .3, 3.8, 1.2), (13, 1.1, 2.4, 1.05))):   # a ruff of raven feathers
    for i in range(n): a = 2 * pi * (i + .5 * r) / n; x, z = sq(a); ln2 = ln * (1 - .4 * max(0, cos(a)) ** 3); k.feather((x * 3.6, y + .3, z * 2.0), (x * (6.3 - r * .6), y - ln2 - (i % 2) * .7, z * (3.9 - r * .3)), w, RAVEN, (sin(a), .5, cos(a)), .6, PLUME, 2)
for j, (dy, n) in enumerate(((0, 9), (1.7, 11))):                               # his vessel: the silver necklace, in rows
    P = [(5.0 * sin(rad(d)) * (1 - j * .08), -1.4 - dy - (1.5 + j * .7) * cos(rad(d)) ** 3, 3.5 + .95 * cos(rad(d)) - j * .1) for d in range(-60, 61, 20)]; chain(P, n, .3)
    for i in (1, 3, 5) if j else (2, 4): p = P[i]; k.tube("pendant", [(p[0], p[1], p[2] + .1), (p[0], p[1] - .8, p[2] + .25), (p[0], p[1] - 1.9, p[2] + .15)], [.1, .36, .03], SILVER, 5, sub=1)
k.gem((0, -5.6, 3.6), 1.1, AMETHYST, long=1.3, setting=SILVER)
k.piece("belt")
k.plate("belt", (0, 0, 0), 4.1, 2.1, 0, 360, -9.8, -11.3, NIGHT, lambda u, v: .55 + .2 * sin(pi * v), 14, 1, SILVER, .24, engrave=[(scroll((i + .5) / 14, .5, .32, pi * i, 1, .1), .11) for i in range(14)], em=SILVER)
k.tube("buckle", [(cos(rad(d)) * 1.7, -10.4 + sin(rad(d)) * 1.7, 3.3) for d in range(-215, 36, 25)], [.05, .22, .36, .46, .52, .55, .52, .46, .36, .22, .05], SILVER, 5, sub=1, flat=.6); k.gem((0, -10.3, 3.2), .8, AMETHYST, setting=SILVER)
for s in (1, -1):
    for i in range(2): P = [(s * 1.8, -10.9, 3.2), (s * 3.6, -12.6 - i * 1.3, 3.4 - .4 * i), (s * 4.9, -11.0, 1.0)]; chain(P, 7, .2)
    bell((s * 4.8, -11.2, 1.4), .55); bell((s * 2.5, -11.2, 3.1), .45)
for i in range(11):                                                              # a torn coat in strips
    a = rad(40 + i * 28); x, z = sq(a); w = sin(i * 2.3); ln = 7.6 + 1.3 * w + 2.0 * max(0, -cos(a)); m = (CLOTH, NIGHT)[i % 2]; e = 1.32 + .08 * (i % 2); n = (sin(a), 0, cos(a))
    P = [(x * 4.4, -10.8, z * 2.5), (x * 4.9, -10.8 - ln * .4, z * 3.0), (x * 5.2, -10.8 - ln * .8, z * 3.5 - .2), (x * 5.7 + .5 * w, -10.8 - ln, z * 3.9 - .4)]
    k.leaf("strip", P, 1.65, m, n, (.8, 1, .85, .05), .16, SILVER if i % 2 else None, .12)
    for q in range(2): c = V(P[2]) + V((0, 1.6 * q, 0)); k.ring("wave", tuple(c + V(n) * .1), .3 + .3 * q, .09, AMETHYST, 10, 4, detail=True) if abs(z) > abs(x) else None
def drape(u, v): x = (u - .5) * 2; return (x * (1.9 - .5 * v), -11.3 - 7.2 * v - 2.0 * v * (1 - abs(x)), 2.95 + .22 * cos(x * 7) * (.3 + v) + .35 * v)
k.shell("drape", drape, 6, 3, CLOTH, .15)
for ln in ([drape(i / 12, 1) for i in range(13)], [drape(0, j / 8) for j in range(9)], [drape(1, j / 8) for j in range(9)]): k.tube("hem", ln, .2, SILVER, 5, True, sub=1)
for q in range(3): k.tube("wave", [drape(.5 + .14 * (q + 1) * cos(t / 12 * 2 * pi), .55 + .075 * (q + 1) * sin(t / 12 * 2 * pi)) for t in range(13)], .13, AMETHYST, 4, True, sub=1, cap=False)
bell((0, -20.3, 3.2), .5)
# ---- the left arm (x -1..3, y 2..-10)
arm = (1, 0, 0)
k.piece("pauldron_l")                                                            # a stag's skull on the shoulder
def cap(u, v): a = rad(-25 + 230 * u); r = .12 + 2.9 * sin(v * pi / 2); return (1 + sin(a) * r * 1.02 + .3 * v, 3.5 - 2.4 * v ** 2.4, cos(a) * r)
k.shell("cap", cap, 9, 3, NIGHT, .3); k.tube("rim", [cap(i / 20, 1) for i in range(21)], .28, SILVER, 6, True, sub=1)
k.tube("skull", [(1.6, 4.0, -.3), (2.9, 3.8, .1), (4.2, 2.7, .5), (5.3, .9, .9), (5.7, -.5, 1.1)], [.8, 1.5, 1.3, .8, .5], BONE, 7, sub=1)
for q in (1, -1):
    k.gem((3.3 + .1 * q, 3.45, .3 + q * 1.25), .5, AMETHYST, (.35, .35, q)); k.ring("socket", (3.3 + .1 * q, 3.4, .3 + q * 1.3), .6, .16, HOOF, 8, 4, detail=True)
    k.tube("antler", [(2.4, 4.6, q * .8), (3.0, 6.6, q * 2.0), (4.4, 8.6, q * 2.2), (5.2, 10.6, q * 1.6)], [.5, .42, .3, .03], BONE, 5, sub=1); k.tube("tine", [(3.1, 6.8, q * 2.0), (4.8, 7.0, q * 3.2)], [.32, .03], BONE, 4, sub=1)
for r in range(2):
    for i in range(7 - r): a = rad(-18 + 216 * (i + r * .5) / 6); x, z = sin(a), cos(a); k.feather((1 + x * 2.6, 1.6 - r * .3, z * 2.5), (1 + x * (4.0 - r * .3), -3.6 - (i % 2) * .9 + r * 1.7, z * (3.7 - r * .3)), 1.15, RAVEN, (x, .3, z), .5, PLUME, 2)
k.plate("sleeve", arm, 2.05, 2.05, 0, 360, .4, -4.0, CLOTH, lambda u, v: .22, 9, 1, None)
k.piece("vambrace_l")
k.plate("bracer", arm, 2.05, 2.05, 0, 360, -3.8, -8.5, NIGHT, lambda u, v: .5 - .2 * v, 10, 2, SILVER, .24)
k.plate("guard", arm, 2.25, 2.25, 38, 142, lambda u: -3.6 + 1.4 * peak(u), lambda u: -7.2 - 1.0 * peak(u), VIOLET, lambda u, v: .6 + .2 * peak(u), 6, 2, SILVER, .2)
for q in (1.4, .95): k.ring("wave", (4.05 + .25 * (1.5 - q), -5.2, 0), q, .18, SILVER, 16, 5, "x", detail=True)
k.gem((4.2, -5.2, 0), .55, AMETHYST, (1, 0, 0), setting=SILVER)
for i in range(4): k.feather((3.0, -7.8 + i * .9, -1.6), (5.0 - i * .1, -5.6 + i * 1.5, -5.4 + i * .5), .95, RAVEN, (1, 0, .4), .4, PLUME, 2)
for a in (30, -40): bell((1 + 2.7 * sin(rad(a)), -7.9, 2.7 * cos(rad(a))), .42)
k.piece("gauntlet_l")
k.plate("cuff", arm, 2.05, 2.05, 0, 360, -8.4, -9.2, SILVER, lambda u, v: .45, 8, 1, SILVER, .18)
k.plate("hand", arm, 2.05, 2.05, 15, 165, -9.0, lambda u: -10.5 - .5 * peak(u), NIGHT, lambda u, v: .34, 6, 1, SILVER, .18)
for i in range(4): z = -1.65 + i * 1.1; k.tube("claw", [(2.75, -9.5, z), (3.3, -10.7, z * 1.05), (2.9, -12.0, z * 1.05), (1.9, -13.2, z)], [.42, .44, .3, .03], SILVER, 4, sub=1)
k.tube("thumb", [(.4, -9.6, 2.3), (.3, -10.8, 2.75), (.6, -12.0, 2.3)], [.42, .38, .03], SILVER, 5, sub=1)
# ---- the left leg (x -2..2, y 0..-12): a stag's leg
leg = (0, 0, 0)
k.piece("greave_l")
k.plate("under", leg, 2.05, 2.05, 0, 360, -2.4, -9.8, FUR, lambda u, v: .28 + .3 * sin(v * pi), 8, 2, None)
k.plate("shinplate", leg, 2.05, 2.15, -68, 68, lambda u: -5.0 + 1.4 * peak(u), lambda u: -8.8 - 1.0 * peak(u), NIGHT, lambda u, v: .5 + .35 * peak(u, .5), 8, 2, SILVER, .22, engrave=[(scroll(.5, .5, .28, 0, 1, .8), .13)], em=SILVER)
k.tube("moon", [(cos(rad(d)) * 1.25, -4.7 + sin(rad(d)) * 1.25, 3.15) for d in range(-215, 36, 50)], [.05, .3, .42, .42, .3, .05], SILVER, 5, sub=1, flat=.6); k.gem((0, -4.6, 3.1), .55, AMETHYST)
for i in range(9):
    a = rad(i * 40 + 20); k.tuft((sin(a) * 2.2, -8.4, cos(a) * 2.2), (sin(a) * 3.5, -11.0 - i % 2 * .5, cos(a) * 3.5), 1.1, FUR, (sin(a), 0, cos(a)), .35)
    if cos(a) < .2: k.tuft((sin(a) * 2.2, -4.6, cos(a) * 2.2), (sin(a) * 3.6, -7.8 - i % 2, cos(a) * 3.6), 1.15, FUR, (sin(a), 0, cos(a)), .4)
k.ring("anklet", (0, -9.2, 0), 2.75, .32, SILVER, 10, 5, "y")
k.plate("fetlock", (0, 0, .1), 2.05, 2.15, 0, 360, -9.8, -12.0, HOOF, lambda u, v: .28 + .25 * v, 10, 1, None)
for s in (1, -1): k.tube("hoof", [(s * 1.1, -9.9, 1.6), (s * 1.2, -11.0, 2.9), (s * 1.25, -12.0, 4.2)], [.95, 1.15, 1.25], HOOF, 6, sub=1); k.tube("shoe", [(s * 1.22, -11.5, 3.55), (s * 1.25, -12.02, 4.25)], [1.3, 1.36], SILVER, 6, sub=1)
# ---- raven wings: the arm, then the hand with its long feathers
nb = lambda o: tuple(back((0, 0, -1), o) - back((0, 0, 0), o))
S = V((1.8, -3.0, -2.6)); J = V(back((0, 0, 0)))
E0 = [S, S + V((3.6, 3.6, -1.4)), S + V((8.36, 6.08, -3.0))]                      # shoulder to wrist; the wrist is where the game hangs the outer half
k.piece("wing_in_l")
k.tube("arm", [back(p) for p in E0], [1.0, 1.05, .9], RAVEN, 7, sub=2); k.tube("cuff", [back(S + V((4.2, 3.95, -1.6))), back(S + V((5.6, 4.7, -2.1)))], [1.3, 1.22], SILVER, 8, sub=1); k.gem(back(S + V((4.9, 4.3, -3.0))), .6, AMETHYST, nb(False))
for r, (n, ln, w, m, y) in enumerate(((6, 15.5, 1.75, RAVEN, 0), (6, 9.6, 1.6, PLUME, -.35), (6, 5.4, 1.35, RAVEN, -.7))):
    for i in range(n):
        t = i / (n - 1); p = E0[0] + (E0[2] - E0[0]) * t + V((0, .7 * sin(pi * t), y)); a = rad(-86 + 30 * t); L = ln * (.72 + .28 * t); e = p + V((cos(a) * L, sin(a) * L, -1.2 + y * 1.4)); k.feather(back(p), back(e), w, m, nb(False), .5, PLUME if m is RAVEN and not r else None, 3 if r < 2 else 2, SILVER if r < 2 else None, .16)
nf = lambda o: tuple(-c for c in nb(o))
for i in range(6): t = i / 5; p = E0[0] + (E0[2] - E0[0]) * t + V((0, .7 * sin(pi * t), .75)); a = rad(-86 + 30 * t); k.feather(back(p), back(p + V((cos(a) * 9.5, sin(a) * 9.5, -.5))), 1.75, (RAVEN, PLUME)[i % 2], nf(False), .3, None, 2, SILVER, .16)      # the row seen from the front
k.piece("wing_out_l")
W0 = E0[2]; E1 = [W0, W0 + V((4.6, 2.6, -1.4)), W0 + V((9.4, 2.2, -2.8))]; bk = lambda p: back(p, True)
k.tube("hand", [bk(p) for p in E1], [.95, .75, .3], RAVEN, 6, sub=2); k.gem(bk(W0 + V((0, .2, -1.0))), .75, AMETHYST, nb(True), 1.0, SILVER); k.tube("spur", [bk(W0 + V(p)) for p in ((0, .8, 0), (.2, 3.2, .3), (-.4, 5.4, .8))], [.6, .42, .03], BONE, 5, sub=1)
for r, (n, ln, w, m, y) in enumerate(((8, 21.0, 1.7, RAVEN, 0), (7, 11.5, 1.55, PLUME, -.35), (6, 6.0, 1.25, RAVEN, -.7))):
    for i in range(n):
        t = i / (n - 1); p = E1[0] + (E1[2] - E1[0]) * t + V((0, .9 * sin(pi * t), y)); a = rad(-58 + 74 * t ** 1.15); L = ln * (.8 + .2 * sin(pi * min(1, t + .25))); e = p + V((cos(a) * L, sin(a) * L, -2.2 + y * 1.4)); k.feather(bk(p), bk(e), w, m, nb(True), .8, PLUME if m is RAVEN and not r else None, 3 if r < 2 else 2, SILVER if r < 2 else None, .16)
for i in range(7): t = i / 6; p = E1[0] + (E1[2] - E1[0]) * t + V((0, .9 * sin(pi * t), .75)); a = rad(-58 + 74 * t ** 1.15); k.feather(bk(p), bk(p + V((cos(a) * 12.0, sin(a) * 12.0, -1.1))), 1.75, (RAVEN, PLUME)[i % 2], nf(True), .3, None, 2, SILVER, .16)
k.piece("tail_seg")
k.tube("seg", [(0, 0, .6), (0, 0, -3), (0, 0, -6.6)], [1.0, 1.3, 1.1], FUR, 6, sub=1); k.tube("hoop", [(0, 0, -.2), (0, 0, -1.0)], [1.5, 1.5], SILVER, 8, sub=1)
for i in range(5): a = i * 2 * pi / 5; k.tuft((sin(a) * 1.0, cos(a) * 1.0, -1.2), (sin(a) * 2.2, cos(a) * 2.2, -6.2 - i % 2), 1.0, BLACK, (sin(a), cos(a), 0), .4)
k.piece("tail_tip")                                                              # the legend's burning tail, in his own colour
for i in range(6): a = i * pi / 3; k.tuft((sin(a) * 1.2, cos(a) * 1.2, 1), (sin(a) * 3.6, cos(a) * 3.6 + 1, -11 - i % 2 * 3), 2.0, BLACK, (sin(a), cos(a), 0), 1.2)
for i in range(4): a = i * pi / 2 + .4; k.leaf("flame", [(sin(a) * .6, cos(a) * .6, -2), (sin(a) * 2.6, cos(a) * 2.6 + .6, -9), (sin(a + .5) * 1.6, cos(a + .5) * 1.6 + 2.6, -17 - i % 2 * 3)], 1.5, AMETHYST, (sin(a), cos(a), 0), (.7, 1, .04), .4)
# ---- the moon behind him, bells on its horns
k.piece("backdrop")
D = list(range(-222, 43, 22)); k.tube("moon", [(cos(rad(d)) * 10.5, sin(rad(d)) * 10.5, 0) for d in D], [1.75 * max(.03, sin(pi * i / (len(D) - 1))) ** .8 for i in range(len(D))], SILVER, 6, sub=1, flat=.45)
for q in (1, -1): k.tube("moonline", [(cos(rad(d)) * 10.7, sin(rad(d)) * 10.7, q * .7 * max(0, sin(pi * i / (len(D) - 1)))) for i, d in enumerate(D[1:-1], 1)], .18, AMETHYST, 4, True, sub=2)
for q, m in ((7.6, NIGHT), (5.6, VIOLET)): k.ring("wave", (0, 0, 0), q, .3, m, 20, 4)      # rings of sound
k.ring("wave", (0, 0, 0), 3.6, .26, AMETHYST, 16, 4)
for s in (1, -1): p = (s * cos(rad(42)) * 10.5, sin(rad(42)) * 10.5, 0); k.gem(p, .6, AMETHYST); k.tube("cord", [p, (p[0], p[1] - 3.0, 0)], .12, SILVER, 4, sub=1); bell((p[0], p[1] - 3.0, 0), 1.0)
K.finish(k, "furfur", "b", sys.argv[1], *((512, 1024) if draft else (768, 1536)), budget=5000)
