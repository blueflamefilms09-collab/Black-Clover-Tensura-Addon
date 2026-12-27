"""Vepar's Djinn Equip, modelled in Blender: python armour_vepar.py <out dir> [draft].
From Magi (docs/sinbad_boss_lore.md): a lady with an insect's feelers, moth's wings, earrings and a necklace; her magic pulls a thousand swords, so ten of them turn in a ring behind her."""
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

CHITIN = K.metal("chitin", (14, 104, 116), .22, (170, 255, 240), .85, dark=.07, bump=.3)
DEEP = K.metal("deep", (10, 54, 72), .3, (110, 200, 210), .7, dark=.1, bump=.3)
GOLD = K.metal("gold", (222, 168, 84), .2, (255, 246, 210), 1.0, dark=.07)
FLUFF = K.metal("fluff", (238, 226, 206), .8, (255, 252, 240), .0, ribs=3.0, dark=.32, bump=.4)
HAIR = K.metal("hair", (24, 104, 116), .5, (150, 240, 230), .1, ribs=5.0, dark=.2, bump=.35)
WING = K.metal("wing", (22, 142, 146), .55, (170, 255, 240), .1, ribs=2.2, dark=.25, bump=.3)
ROSE = K.metal("rose", (226, 112, 156), .55, (255, 214, 226), .1, ribs=2.2, dark=.25, bump=.3)
CREAM = K.metal("cream", (240, 220, 196), .6, (255, 250, 240), .0, ribs=2.2, dark=.35, bump=.3)
STEEL = K.metal("steel", (172, 196, 206), .16, (255, 255, 255), 1.0, dark=.1)
SEA = K.light("sea", (70, 235, 235), 1.6, (150, 255, 250))
PEARL = K.metal("pearl", (240, 238, 246), .15, (255, 255, 255), .2, dark=.5)


def spot(P, c, r, n=12):                                                         # an eye on a wing, drawn into the skin: P turns (x, y, lift) into a place
    for q, (m, s) in enumerate(((DEEP, 1.0), (CREAM, .8), (ROSE, .6), (DEEP, .42))): k.shell("spot", lambda u, v, s=s, q=q: P(c[0] + cos(-u * 2 * pi) * r * s * max(v, .04), c[1] + sin(-u * 2 * pi) * r * s * 1.12 * max(v, .04), .1 + q * .05), n, 2, m, 0, True)
    k.shell("pupil", lambda u, v: P(c[0] + cos(-u * 2 * pi) * r * .3 * max(v, .04), c[1] + sin(-u * 2 * pi) * r * .34 * max(v, .04), .32), n, 2, SEA, 0, True)


# ---- head
k.piece("crest")
k.plate("tiara", (0, 0, 0), 4.3, 4.3, -104, 104, lambda u: 7.0 + 1.5 * peak(u, .45), lambda u: 6.2 - 1.5 * peak(u, .22), GOLD, lambda u, v: .3 + .3 * peak(u, .3), 14, 1, GOLD, .2, box=.36, engrave=[(scroll(.5 + s * .24, .5, .2, 0, s, .25), .1) for s in (1, -1)])
for s in (1, -1):                                                                # a moth sits on the brow
    k.leaf("moth", [(s * .4, 8.0, 5.2), (s * 2.1, 9.6, 5.0), (s * 3.5, 11.2, 4.2)], 1.15, WING, (0, 0, 1), (.4, 1, .1), .25, GOLD, .1); k.leaf("mothrose", [(s * 1.9, 9.4, 5.25), (s * 3.3, 10.9, 4.5)], .8, ROSE, (0, 0, 1), (.7, .1), .3, detail=True)
    k.leaf("moth", [(s * .4, 7.6, 5.2), (s * 1.9, 7.3, 5.2), (s * 3.0, 6.5, 4.9)], .75, ROSE, (0, 0, 1), (.4, 1, .1), .25, GOLD, .1)
    for i in range(3): k.gem((s * (1.7 + i * .95), 6.5 + i * .12, 4.85 - i * .05), .3, PEARL)
k.gem((0, 7.7, 5.1), .85, SEA, long=1.7, setting=GOLD); k.tube("drop", [(0, 5.8, 4.9), (0, 5.0, 5.0), (0, 4.2, 4.9)], [.1, .36, .04], GOLD, 5, sub=1)
k.piece("horn_l")                                                                # the feelers, feathered on both sides
F = [(1.7, 8.0, 3.2), (2.6, 11.6, 3.4), (5.0, 15.0, 2.6), (8.8, 17.0, 1.2), (12.4, 16.6, .2)]
k.tube("feeler", F, [.42, .36, .3, .22, .1], DEEP, 5, sub=2); k.ring("socket", (1.75, 8.3, 3.2), .62, .28, GOLD, 7, 4, "y")
from mathutils import Vector as V
for i in range(9):
    t = .8 + i * .39; j = min(3, int(t)); f = t - j; p, d = V(F[j]) * (1 - f) + V(F[j + 1]) * f, (V(F[j + 1]) - V(F[j])).normalized(); s = V((-d.y, d.x, 0)).normalized(); ln = 3.4 * sin(pi * (i + 1.6) / 11.5)
    for q in (1, -1): k.leaf("barb", [p, p + (s * q * .8 + d * .45) * ln * .55, p + (s * q * .82 + d * .8) * ln], .36, ROSE if i % 2 else FLUFF, (0, 0, 1), (.6, 1, .05), .25)
k.piece("helm")
k.skull(HAIR, lift=.5, a=94)
for r, (n, y, ln) in enumerate(((9, 7.4, 18.0), (6, 6.4, 12.5))):
    for i in range(n):
        a = rad(100 + 160 * i / (n - 1)); q = max(abs(sin(a)), abs(cos(a))); x, z = sin(a) / q * (4.35 + r * .2), cos(a) / q * (4.35 + r * .2); low = y - ln * (1 - .4 * abs(i / (n - 1) - .5) * 2) - i % 2
        k.leaf("lock", [(x, y, z), (x * 1.13, 3.0, z * 1.12 - .2), (x * .98, (low + y) * .3, z * 1.1 - .5), (x * 1.14, (low + y) * .3 + (low - y) * .3, z * 1.24 - .8), (x * 1.0, low, z * 1.2 - 1.0)], 1.35, HAIR, (sin(a), 0, cos(a)), (.7, 1, .95, .75, .05), .28)
        k.leaf("ends", [(x * 1.12, (low + y) * .3 + (low - y) * .28, z * 1.25 - .8), (x * 1.0, low, z * 1.21 - 1.0)], .95, ROSE, (sin(a), 0, cos(a)), (.8, .05), .6, detail=True)
for s in (1, -1): k.leaf("sidelock", [(s * 3.6, 7.8, 4.25), (s * 4.4, 4.4, 4.5), (s * 4.0, 1.0, 4.5), (s * 4.7, -3.0, 4.2), (s * 4.3, -6.0, 3.9)], .85, HAIR, (s * .5, 0, 1), (.6, 1, .8, .8, .04), .28); k.ring("cuff", (s * 4.02, 1.0, 4.5), .72, .3, GOLD, 6, 4, "y")
for s in (1, -1): k.leaf("mark", [(s * 1.6, 2.9, 4.06), (s * 2.6, 2.3, 4.1), (s * 3.9, 2.9, 4.06)], .26, SEA, (0, 0, 1), (.3, 1, .05), .15); k.gem((s * 2.6, 1.6, 4.05), .24, SEA)
k.piece("ears")                                                                  # long ears and heavy earrings
for s in (1, -1):
    k.leaf("ear", [(s * 4.2, 3.8, .6), (s * 5.9, 4.9, -.3), (s * 7.6, 6.6, -1.6)], .95, DEEP, (0, .2, 1), (.9, 1, .05), .4)
    k.ring("ring", (s * 4.9, 2.4, .7), 1.25, .22, GOLD, 10, 4); k.gem((s * 4.9, 2.4, .8), .62, SEA, setting=GOLD)
    for i in range(3): k.tube("drop", [(s * 4.9 + (i - 1) * .8, 1.2 - .3 * (i == 1), .7), (s * 4.9 + (i - 1) * .85, .4 - .6 * (i == 1), .75), (s * 4.9 + (i - 1) * .9, -.7 - .9 * (i == 1), .7)], [.1, .3, .04], GOLD, 5, sub=1)
# ---- body: a short breastplate, chains over the bare waist, a collar of moth's down
k.piece("chest")
k.plate("breast", (0, 0, 0), 4.05, 2.05, -88, 88, -.4, lambda u: -5.4 - .8 * peak(u, .5) + .5 * peak(u, .15), CHITIN, lambda u, v: .3 + .95 * math.exp(-((abs(u - .5) * 2 - .45) / .3) ** 2) * sin(pi * min(1, v * .9 + .08)), 14, 4, GOLD, .26, engrave=[(scroll(.5 + s * .22, .5, .24, 0, s, .5), .13) for s in (1, -1)], em=GOLD)
k.plate("back", (0, 0, 0), 4.05, 2.05, 92, 268, -.2, lambda u: -5.4 - 2.2 * peak(u, .5), CHITIN, lambda u, v: .3 + .2 * peak(u, .5), 8, 3, GOLD, .22)
k.gem((0, -5.5, 3.0), .75, SEA, long=1.4, setting=GOLD)
for r, (n, y, ln, w) in enumerate(((17, .0, 3.6, 1.25), (15, .7, 2.4, 1.15), (12, 1.2, 1.3, 1.0))):
    for i in range(n): a = 2 * pi * (i + .5 * r) / n; x, z = sq(a); k.tuft((x * 3.5, y + .3, z * 2.0), (x * (5.9 - r * .5), y - ln - (i % 2) * .6, z * (3.7 - r * .3)), w, (ROSE, FLUFF, FLUFF)[r] if i % 3 or r else FLUFF, (sin(a), .5, cos(a)), .6)
for j in range(3):                                                               # chains over the waist
    for s in (1, -1): k.tube("chain", [(s * (.3 + j * .2), -5.9 - j * .2, 2.85), (s * (2.2 + j * .3), -7.6 - j * .75, 2.75), (s * 4.3, -8.0 - j * .9, 1.0)], .15, GOLD, 4, sub=2)
    k.gem((0, -6.9 - j * 1.0, 2.55), (.5, .38, .3)[j], (SEA, PEARL, PEARL)[j], setting=GOLD if not j else None)
for i in range(9): a = rad(-56 + i * 14); k.gem((5.0 * sin(a), -1.5 - 1.9 * cos(a) ** 3, 3.4 + .9 * cos(a)), .34, PEARL)      # the necklace
k.ring("ring", (0, -4.0, 4.35), 1.35, .24, GOLD, 12, 5); k.gem((0, -4.0, 4.35), .95, SEA, setting=GOLD); k.tube("drop", [(0, -5.3, 4.4), (0, -6.1, 4.5), (0, -7.2, 4.4)], [.1, .36, .04], GOLD, 5, sub=1)
k.piece("belt")
k.plate("belt", (0, 0, 0), 4.1, 2.1, 0, 360, lambda u: -9.8 - .7 * max(0, cos(u * 2 * pi)), lambda u: -11.0 - 1.2 * max(0, cos(u * 2 * pi)) ** 2, GOLD, lambda u, v: .5 + .2 * sin(pi * v), 14, 1, GOLD, .2, engrave=[(scroll((i + .5) / 14, .5, .32, pi * i, 1, .1), .1) for i in range(14)])
k.gem((0, -11.3, 3.2), .95, SEA, setting=GOLD)
def petal(a0, w, ln, m1, m2, flare, off, eye):                                   # a panel of the skirt shaped like a wing: broad, rounded, an eye near its hem
    c = rad(a0)
    def P(x, y, lift=0.0): a = c + x / 5.2; xx, zz = sq(a, .85); o = .5 + off + flare * (y / ln) ** 1.4 + lift; return (xx * (4.0 + o), -10.6 - y, zz * (2.2 + o))
    half = lambda t: w * (.55 + .75 * sin(min(1, t * 1.02) * pi * .62) - .95 * max(0, t - .72) ** 1.3 * 3.0)
    k.shell("petal", lambda u, v: P((u - .5) * 2 * half(v), ln * v), 6, 4, m1, 0); k.shell("band", lambda u, v: P((u - .5) * 2 * half(.8 + .2 * v), ln * (.8 + .2 * v), .1), 8, 2, m2, 0, True)
    k.tube("hem", [P((u / 8 - .5) * 2 * half(1), ln, .05) for u in range(9)], .16, GOLD, 4, True, sub=1)
    for q in (-.5, 0, .5): k.tube("vein", [P(q * 2 * half(t / 6) * .8, ln * t / 6 * .95, .04) for t in range(7)], .09, GOLD, 4, True, sub=1)
    if eye: spot(lambda x, y, l: P(x, -y, l), (0, -ln * .62), w * .46)
for s in (1, -1): petal(s * 60, 1.9, 8.2, WING, CREAM, 1.7, .1, True); petal(s * 104, 2.1, 9.0, ROSE, CREAM, 2.0, 0, False); petal(s * 146, 2.0, 9.8, WING, CREAM, 2.2, .15, True)
petal(180, 1.9, 10.4, ROSE, CREAM, 2.4, .3, True)
def drape(u, v): x = (u - .5) * 2; return (x * (1.8 - .5 * v), -11.6 - 7.4 * v - 1.6 * v * (1 - abs(x)), 2.95 + .22 * cos(x * 7) * (.3 + v) + .35 * v)
k.shell("drape", drape, 6, 3, DEEP, .15)
for ln in ([drape(i / 12, 1) for i in range(13)], [drape(0, j / 8) for j in range(9)], [drape(1, j / 8) for j in range(9)]): k.tube("hem", ln, .18, GOLD, 5, True, sub=1)
k.leaf("glyph", [drape(.5, .85), drape(.5, .55), drape(.5, .2)], .5, SEA, (0, 0, 1), (.05, 1, .05), .3, detail=True)
# ---- the left arm (x -1..3, y 2..-10)
arm = (1, 0, 0)
k.piece("pauldron_l")
for i in range(3):                                                               # an insect's shell in three lames
    f = lambda u, v, i=i: (lambda a, r: (1 + sin(a) * r * 1.05 + .5 * v, 3.9 - i * 1.25 - 2.3 * v ** 2.0 - .5 * peak(u), cos(a) * r))(rad(-15 + 210 * u), (.15 if not i else 2.2) + (2.7 - (0 if not i else 2.0) + i * .16) * sin(v * pi / 2))
    k.shell("lame", f, 9, 2, (CHITIN, DEEP, CHITIN)[i], .25); k.tube("rim", [f(j / 20, 1) for j in range(21)], .24, GOLD, 5, True, sub=1)
k.tube("spike", [(2.4, 3.3, -.3), (4.2, 4.6, -.8), (5.2, 6.8, -1.6)], [.75, .5, .04], CHITIN, 5, sub=2); k.gem((3.4, 2.5, 1.0), .6, SEA, (.8, .4, .5), setting=GOLD)
for i in range(7): a = rad(-20 + 220 * i / 6); k.tuft((1 + sin(a) * 2.6, .2, cos(a) * 2.6), (1 + sin(a) * 3.9, -2.6 - i % 2 * .7, cos(a) * 3.8), 1.15, FLUFF if i % 2 else ROSE, (sin(a), .3, cos(a)), .4)
k.plate("sleeve", arm, 2.05, 2.05, 0, 360, .2, -4.0, DEEP, lambda u, v: .2, 9, 1, None)
k.piece("vambrace_l")
k.plate("bracer", arm, 2.05, 2.05, 0, 360, -4.0, -8.6, DEEP, lambda u, v: .3, 10, 2, None)
for y in (-4.2, -5.0, -7.6, -8.4): k.ring("coil", (1, y, 0), 2.7, .3, GOLD, 12, 5, "y")      # the coil of the magnet
for i in range(3): k.leaf("fin", [(3.2, -7.8 + i * .9, -1.2), (5.0, -6.6 + i * 1.2, -2.6), (6.2 - i * .4, -4.4 + i * 1.6, -4.4)], .95, (WING, ROSE, CREAM)[i], (1, 0, .5), (.6, 1, .05), .2, GOLD, .1)
k.gem((4.1, -6.2, 0), .7, SEA, (1, 0, 0), 1.4, GOLD)
k.piece("gauntlet_l")
k.plate("hand", arm, 2.05, 2.05, 15, 165, -8.8, lambda u: -10.5 - .6 * peak(u), CHITIN, lambda u, v: .32, 6, 1, GOLD, .18)
for i in range(4): z = -1.65 + i * 1.1; k.tube("claw", [(2.75, -9.5, z), (3.25, -10.7, z * 1.05), (2.9, -12.0, z * 1.05), (2.0, -13.0, z)], [.4, .42, .28, .03], CHITIN, 4, sub=1)
k.ring("vessel", (3.05, -10.9, 1.7), .52, .2, GOLD, 7, 4, "y"); k.gem((3.7, -10.9, 1.8), .46, SEA, (1, 0, .2)); k.tube("thumb", [(.4, -9.6, 2.3), (.3, -10.8, 2.75), (.6, -11.9, 2.3)], [.4, .36, .03], CHITIN, 5, sub=1)   # her vessel: a ring on the first finger
# ---- the left leg (x -2..2, y 0..-12)
leg = (0, 0, 0)
k.piece("greave_l")
k.plate("thigh", leg, 2.05, 2.05, 0, 360, -3.0, -5.4, DEEP, lambda u, v: .22, 9, 1, GOLD, .18)
for i in range(3): k.plate("shin", leg, 2.05, 2.05, 0, 360, -5.4 - i * 1.6, lambda u, i=i: -7.2 - i * 1.6 - .6 * peak(u, .3) - .5 * abs(cos(u * pi)) ** 8, (CHITIN, DEEP, CHITIN)[i], lambda u, v, i=i: .55 - i * .1 - .15 * v, 9, 1, GOLD, .18)
k.leaf("knee", [(0, -3.4, 2.9), (0, -5.2, 3.5), (0, -7.0, 2.9)], 1.3, CHITIN, (0, 0, 1), (.1, 1, .1), .45); k.gem((0, -5.1, 3.85), .55, SEA, setting=GOLD)
for i in range(8): a = i * pi / 4; k.tuft((sin(a) * 2.1, -10.1, cos(a) * 2.1), (sin(a) * 3.3, -8.4 - i % 2 * .5, cos(a) * 3.3), 1.05, FLUFF, (sin(a), 0, cos(a)), .1)
k.leaf("fin", [(1.9, -9.6, -1.2), (3.6, -8.0, -2.6), (4.8, -5.4, -3.6)], 1.1, ROSE, (1, 0, .6), (.6, 1, .05), .2, GOLD, .1)
k.plate("foot", (0, 0, .2), 2.05, 2.2, 0, 360, -10.3, -12.0, CHITIN, lambda u, v: .28 + .15 * v, 8, 1, GOLD, .16)
k.tube("toe", [(0, -10.9, 2.0), (0, -11.3, 3.8), (0, -12.0, 5.6)], [1.35, 1.0, .06], CHITIN, 6, sub=2, flat=.7)
# ---- the moth's wings: two at each side, one sheet each, the pattern lives in the skin
k.piece("wing_in_l")
R0 = (1.8, -3.0, -2.6)
def wing(a0, a1, radius, bow, tone, edge, spots, nu, nv, ribs, z0=0.0):          # a0 lower edge, a1 upper edge (degrees over the horizon), radius(u)
    def P(x, y, lift=0.0): r = math.hypot(x, y); return back((R0[0] + x, R0[1] + y, R0[2] + z0 - bow * sin(min(1.3, r / 26) * pi * .5) - lift))
    f = lambda u, v, l=0.0: (lambda a, r: P(cos(a) * r, sin(a) * r, l))(rad(a0 + (a1 - a0) * u), .8 + (radius(u) - .8) * v)
    k.shell("wing", lambda u, v: f(1 - u, v), nu, nv, tone, 0)
    for lo, hi, m, l in ((.74, 1.0, edge, .06), (.9, 1.0, DEEP, .1), (.62, .7, CREAM, .06)): k.shell("band", lambda u, v, lo=lo, hi=hi, l=l: f(1 - u, lo + (hi - lo) * v + .02 * sin(u * 40), l), nu * 3, 1, m, 0, True)
    for i in range(ribs): u = (i + .5) / ribs; k.tube("vein", [f(u + .03 * sin(j), j / 7, .02) for j in range(8)], [.2, .19, .17, .15, .13, .11, .1, .06], GOLD, 4, True, sub=1)
    k.tube("lead", [f(1, j / 6) for j in range(7)], [.7, .62, .52, .42, .32, .22, .05], CHITIN, 5, sub=1)
    for i in range(9): q = f((i + .5) / 9, .95, .14); k.gem(q, .26, SEA, tuple(back((0, 0, -1)) - back((0, 0, 0))))
    for (u, v, r) in spots: a, q = rad(a0 + (a1 - a0) * u), radius(u) * v; spot(lambda x, y, l: P(x, y, l + .06), (cos(a) * q, sin(a) * q), r)
wing(4, 58, lambda u: 19.5 + 9.5 * u ** 1.6 - 2.2 * sin(u * pi * 3) ** 2 + 1.5 * sin(pi * u), 5.0, WING, ROSE, ((.52, .55, 3.1),), 10, 5, 7)
wing(-70, -2, lambda u: 15.5 + 1.2 * sin(u * pi * 3) + 7.5 * math.exp(-((u - .16) / .13) ** 2), 3.6, ROSE, CREAM, ((.58, .56, 2.4),), 10, 4, 6, 1.0)
for i in range(6): a = rad(-60 + i * 24); k.tuft(back((1.6, -3.4, -2.3)), back((1.8 + cos(a) * 4.4, -3.2 + sin(a) * 4.4, -3.4)), 1.2, FLUFF, tuple(back((0, 0, -1)) - back((0, 0, 0))), .8)
k.piece("tail_seg")                                                              # the train: scales of a wing, one over the other
k.leaf("scale", [(0, .2, 1), (0, .6, -2.6), (0, .3, -6), (0, -.1, -8.6)], 2.7, WING, (0, 1, .1), (.5, 1, .95, .1), .16, GOLD, .14); k.leaf("rose", [(0, .5, -3.8), (0, .5, -6), (0, 0, -8.3)], 1.9, ROSE, (0, 1, .1), (.3, 1, .1), .22, detail=True); k.leaf("eye", [(0, .8, -4.6), (0, .8, -5.8), (0, .5, -7.0)], .75, SEA, (0, 1, .1), (.1, 1, .1), .4, detail=True)
for s in (1, -1): k.leaf("side", [(s * .8, .1, .4), (s * 2.8, -.1, -3.0), (s * 3.4, -.4, -6.4)], 1.3, CREAM, (s * .3, 1, 0), (.6, 1, .05), .16, GOLD, .1)
k.piece("tail_tip")
for i in range(5): a = rad(-50 + i * 25); k.leaf("plume", [(0, 0, 1), (sin(a) * 4, .8, -6 * cos(a) - 1), (sin(a) * 9, .3, -14 * cos(a)), (sin(a) * 11, -1, -19 * cos(a))], 2.6, (WING, ROSE)[i % 2], (0, 1, .1), (.5, .8, 1, .05), .16, GOLD, .2)
k.gem((0, .8, -.5), 1.3, SEA, (0, 1, 0), setting=GOLD)
# ---- the thousand swords: ten in a ring that the magnet turns
k.piece("backdrop")
k.ring("magnet", (0, 0, 0), 6.0, .55, DEEP, 20, 6); k.ring("line", (0, 0, .2), 6.0, .2, SEA, 24, 4, detail=True); k.ring("line", (0, 0, -.2), 6.0, .2, SEA, 24, 4, detail=True)
for i in range(10):
    a = i * pi / 5; d, s = V((cos(a), sin(a), 0)), V((-sin(a), cos(a), 0)); L = 1.0 if i % 2 else 1.22
    k.leaf("blade", [d * 8.4, d * (8.4 + 5.0 * L), d * (8.4 + 9.4 * L)], .92, STEEL, (0, 0, 1), (.75, 1, .04), .32); k.tube("fuller", [d * 8.8 + V((0, 0, .28)), d * (8.4 + 6.5 * L) + V((0, 0, .26))], [.16, .05], SEA, 4, True, sub=2)
    k.tube("guard", [d * 8.0 + s * 1.5, d * 8.5, d * 8.0 - s * 1.5], [.14, .42, .14], GOLD, 5, sub=1); k.tube("grip", [d * 6.5, d * 8.3], [.3, .28], DEEP, 5, sub=1)
K.finish(k, "vepar", "b", sys.argv[1], *((512, 1024) if draft else (768, 1536)), budget=5000)
