"""Vepar's Djinn Equip, modelled in Blender: python armour_vepar.py <out dir> [draft].
From Magi's own picture of it (English wiki, Vepar): a moth lady. Feathered feelers, wild blue-black hair, broad gold collar and arm bands, a necklace of big white beads, a pale pink skirt, and dark moth wings with bright eye
spots. She is the only Djinn with a moth's wings; nothing else stands behind her."""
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


HAIR = K.metal("hair", (44, 58, 104), .6, (110, 140, 210), .0, ribs=5.0, dark=.4, bump=.3)
GOLD = K.metal("gold", (232, 164, 64), .3, (255, 232, 160), .8, dark=.25)
SKIN = K.metal("skin", (196, 212, 222), .7, (236, 246, 250), .0, dark=.5, bump=.1)
WING = K.metal("wing", (52, 48, 84), .7, (120, 116, 180), .0, dark=.5, bump=.12)
TEAL = K.metal("teal", (54, 158, 168), .6, (160, 240, 236), .0, dark=.5, bump=.12)
ROSE = K.metal("rose", (240, 178, 196), .7, (255, 230, 236), .0, dark=.5, bump=.12)
CREAM = K.metal("cream", (248, 234, 206), .7, (255, 252, 240), .0, dark=.5, bump=.12)
BEAD = K.metal("bead", (246, 246, 250), .4, (255, 255, 255), .0, dark=.5)
SEA = K.light("sea", (70, 225, 225), 1.4, (150, 250, 246))


def spot(P, c, r):                                                               # an eye on a wing, drawn into the skin
    for q, (m, s) in enumerate(((CREAM, 1.0), (ROSE, .8), (TEAL, .56), (WING, .32))): k.shell("spot", lambda u, v, s=s, q=q: P(c[0] + cos(-u * 2 * pi) * r * s * max(v, .04), c[1] + sin(-u * 2 * pi) * r * s * 1.12 * max(v, .04), .1 + q * .05), 10, 1, m, 0, True)


k.piece("crest")
k.plate("tiara", (0, 0, 0), 4.3, 4.3, -104, 104, lambda u: 7.0 + 1.6 * peak(u, .4), lambda u: 6.1 - 1.0 * peak(u, .2), GOLD, lambda u, v: .35, 12, 1, None, box=.36); k.gem((0, 6.9, 4.9), .85, SEA, long=1.5, setting=GOLD)
k.piece("horn_l")                                                                # the feelers: a plume on each side of the brow
F = [V(p) for p in ((1.7, 8.0, 3.2), (2.8, 11.4, 3.4), (5.2, 14.4, 2.6), (8.6, 16.0, 1.2))]
k.tube("feeler", F, [.5, .42, .34, .1], GOLD, 5, sub=1)
for i in range(6):
    t = .9 + i * .36; j = min(2, int(t)); p, d = F[j].lerp(F[j + 1], t - j), (F[j + 1] - F[j]).normalized(); s = V((-d.y, d.x, 0)).normalized(); ln = 3.4 * sin(pi * (i + 1.5) / 8)
    for q in (1, -1): k.leaf("barb", [p, p + (s * q * .8 + d * .5) * ln * .6, p + (s * q * .8 + d * .9) * ln], .5, CREAM, (0, 0, 1), (.7, 1, .05), .25)
k.piece("helm")
hair(HAIR, ((8, 7.6, 16.0), (7, 6.6, 10.0)), 1.8, 1.8)
for i in range(6): k.tuft(((i - 2.5) * 1.3, 8.2, 3.2), ((i - 2.5) * 2.3, 10.2 + i % 2, -4.0), 1.5, HAIR, (0, 1, .3), .9)
for s in (1, -1): k.leaf("bang", [(s * 2.6, 8.0, 4.5), (s * 4.3, 5.2, 4.7), (s * 4.5, 1.4, 4.2)], .85, HAIR, (s * .4, 0, 1), (.7, 1, .05), .28); k.leaf("lash", [(s * 2.0, 2.7, 4.06), (s * 3.0, 2.3, 4.1), (s * 3.9, 2.7, 4.06)], .28, TEAL, (0, 0, 1), (.3, 1, .05), .15)
k.piece("ears")
for s in (1, -1): k.ring("hoop", (s * 4.8, 2.0, .6), 1.4, .32, GOLD, 9, 4); k.tube("drop", [(s * 4.8, .7, .6), (s * 4.8, -.4, .6), (s * 4.8, -1.8, .6)], [.2, .55, .04], SEA, 5, sub=1)
k.piece("chest")
k.plate("torso", (0, 0, 0), 4.05, 2.05, 0, 360, -.2, -9.8, SKIN, lambda u, v: .18, 12, 2, None)
k.plate("top", (0, 0, 0), 4.05, 2.05, 0, 360, -1.8, lambda u: -5.0 - .7 * max(0, cos(u * 2 * pi)), ROSE, lambda u, v: .35 + .75 * max(0, math.exp(-((min(u, 1 - u) - .1) / .06) ** 2)) * sin(pi * min(1, v + .1)), 16, 2, None)
k.plate("band", (0, 0, 0), 4.05, 2.05, 0, 360, lambda u: -4.9 - .7 * max(0, cos(u * 2 * pi)), lambda u: -5.7 - .7 * max(0, cos(u * 2 * pi)), GOLD, lambda u, v: .55, 14, 1, None); k.gem((0, -5.9, 2.9), .7, SEA, setting=GOLD)
def col(u, v): a = 2 * pi * u; x, z = sq(a); return (x * (2.7 + 2.9 * v), 1.0 - 1.9 * v ** 1.5 - .7 * v * max(0, cos(a)), z * (2.3 + 1.6 * v))
k.shell("collar", col, 14, 2, GOLD, .3)
for i in range(7): a = rad(-66 + i * 22); p = col(a / 2 / pi % 1, .72); k.gem((p[0], p[1] + .4, p[2]), .42, SEA if i % 2 else BEAD, (sin(a), .7, cos(a)))
for i in range(11): a = rad(-62 + i * 12.4); k.gem((5.0 * sin(a), -1.7 - 3.2 * cos(a) ** 3, 3.3 + 1.1 * cos(a)), .8, BEAD)      # the big white beads
k.piece("belt")
k.plate("belt", (0, 0, 0), 4.1, 2.1, 0, 360, lambda u: -9.6 - .6 * max(0, cos(u * 2 * pi)), lambda u: -11.0 - 1.1 * max(0, cos(u * 2 * pi)) ** 2, GOLD, lambda u, v: .55, 14, 1, None); k.gem((0, -11.1, 3.1), .85, SEA, setting=GOLD)
def skirt(a0, a1, ln, m, flare, off, hem):
    def f(u, v): a = rad(a0 + (a1 - a0) * u); x, z = sq(a, .85); o = .5 + off + flare * v ** 1.3 + .25 * cos(u * 16) * v; return (x * (4.0 + o), -10.6 - (ln + .9 * sin(pi * u)) * v, z * (2.2 + o))
    k.shell("skirt", f, 7, 3, m, .12); k.shell("hem", lambda u, v: tuple(c * (1.008 if i != 1 else 1) for i, c in enumerate(f(u, .86 + .14 * v))), 7, 1, hem, 0, True)
for s in (1, -1): skirt(*((10, 96) if s > 0 else (-96, -10)), 5.0, ROSE, 1.2, .3, CREAM); skirt(*((20, 110) if s > 0 else (-110, -20)), 8.2, CREAM, 1.7, 0, ROSE)
skirt(100, 260, 9.0, ROSE, 2.2, .2, CREAM)
k.piece("pauldron_l")
def cap(u, v): a = rad(-30 + 240 * u); r = .12 + 2.7 * sin(v * pi / 2); return (1 + sin(a) * r * 1.02 + .3 * v, 3.2 - 2.4 * v ** 2.2, cos(a) * r)
k.shell("cap", cap, 8, 2, GOLD, .3); k.gem((3.4, 2.0, 0), .75, SEA, (.8, .5, 0))
def puff(u, v): a = 2 * pi * u; r = 2.3 + .8 * sin(pi * v) + .5 * v; return (1 + sin(a) * r, .9 - 3.6 * v, cos(a) * r)
k.shell("puff", puff, 9, 3, ROSE, .15); k.plate("upper", arm, 2.05, 2.05, 0, 360, -2.4, -5.2, SKIN, lambda u, v: .15, 9, 1, None)
k.piece("vambrace_l")
k.plate("band", arm, 2.05, 2.05, 0, 360, -4.6, -8.8, GOLD, lambda u, v: .35 + .15 * abs(cos(pi * v)), 10, 2, None); k.plate("inlay", arm, 2.05, 2.05, 0, 360, -6.0, -7.4, TEAL, lambda u, v: .52, 10, 1, None)
k.gem((3.7, -6.7, 0), .7, SEA, (1, 0, 0), 1.3, GOLD); k.leaf("fin", [(3.1, -7.6, -1.2), (5.0, -5.8, -2.6), (6.0, -3.0, -3.8)], 1.3, ROSE, (1, 0, .5), (.6, 1, .05), .2)
k.piece("gauntlet_l")
k.plate("hand", arm, 2.05, 2.05, 0, 360, -8.8, -10.5, SKIN, lambda u, v: .16, 9, 1, None); fingers(TEAL, .4, .8); k.ring("vessel", (3.05, -10.7, 1.7), .6, .26, GOLD, 7, 4, "y")      # her vessel: a ring on the first finger
k.piece("greave_l")
k.plate("leg", leg, 2.05, 2.05, 0, 360, -1.0, -6.6, SKIN, lambda u, v: .16, 9, 1, None)
k.plate("boot", leg, 2.05, 2.05, 0, 360, lambda u: -5.8 + 1.0 * max(0, cos(u * 2 * pi)) ** 3, -10.4, GOLD, lambda u, v: .5 - .15 * v, 10, 2, None); k.plate("inlay", leg, 2.05, 2.05, 0, 360, -7.0, -8.4, TEAL, lambda u, v: .56, 10, 1, None); k.gem((0, -6.0, 2.9), .6, SEA)
k.shell("shoe", lambda u, v: (sin(u * 2 * pi) * (2.45 - .3 * v), -10.2 - 1.8 * v ** .7, .7 + cos(u * 2 * pi) * (2.6 + 1.0 * sin(pi * v * .6))), 9, 2, ROSE, 0); k.leaf("bow", [(-1.6, -9.6, 3.0), (0, -10.3, 3.7), (1.6, -9.6, 3.0)], .8, CREAM, (0, 0, 1), (1, .4, 1), .3)
# ---- the moth's wings: two at each side, one sheet each, the pattern lives in the skin
k.piece("wing_in_l")
R0 = (1.8, -3.0, -2.6); nb = tuple(back((0, 0, -1)) - back((0, 0, 0)))
def wing(a0, a1, radius, bow, spots, nu, nv, z0=0.0):                            # a0 lower edge, a1 upper edge (degrees over the horizon), radius(u)
    def P(x, y, lift=0.0): r = math.hypot(x, y); return back((R0[0] + x, R0[1] + y, R0[2] + z0 - bow * sin(min(1.3, r / 26) * pi * .5) - lift))
    f = lambda u, v, l=0.0: (lambda a, r: P(cos(a) * r, sin(a) * r, l))(rad(a0 + (a1 - a0) * u), .8 + (radius(u) - .8) * v)
    k.shell("wing", lambda u, v: f(1 - u, v), nu, nv, WING, 0)
    for lo, hi, m, l in ((.78, .9, TEAL, .06), (.93, 1.0, CREAM, .06)): k.shell("band", lambda u, v, lo=lo, hi=hi, l=l: f(1 - u, lo + (hi - lo) * v, l), nu * 2, 1, m, 0, True)
    for i in range(3): u = (i + 1) / 4; k.leaf("vein", [f(u, j / 4, .03) for j in range(5)], .28, TEAL, nb, (1, .9, .7, .5, .1), .3, detail=True)
    k.tube("lead", [f(1, j / 5) for j in range(6)], [.75, .66, .54, .42, .3, .05], HAIR, 5, sub=1)
    for (u, v, r) in spots: a, q = rad(a0 + (a1 - a0) * u), radius(u) * v; spot(lambda x, y, l: P(x, y, l + .06), (cos(a) * q, sin(a) * q), r)
wing(4, 58, lambda u: 18.0 + 8.0 * u ** 1.6 + 1.2 * sin(pi * u), 5.0, ((.5, .56, 3.4),), 8, 4)
wing(-70, -2, lambda u: 15.0 + 1.0 * sin(u * pi * 3) + 5.0 * math.exp(-((u - .16) / .13) ** 2), 3.6, ((.58, .54, 2.6),), 8, 3, 1.0)
k.piece("tail_seg"); k.leaf("train", [(0, .2, 1), (0, .5, -3), (0, .1, -8.4)], 2.4, ROSE, (0, 1, .1), (.7, 1, .5), .16)
k.piece("tail_tip")
for i in range(3): a = rad(-34 + i * 34); k.leaf("plume", [(0, 0, 1), (sin(a) * 4, .8, -6 * cos(a) - 1), (sin(a) * 9, .3, -13 * cos(a))], 2.8, CREAM if i % 2 else ROSE, (0, 1, .1), (.5, 1, .05), .16)
K.finish(k, "vepar", "b", sys.argv[1], *((256, 1024) if draft else (384, 1536)), budget=5000)
