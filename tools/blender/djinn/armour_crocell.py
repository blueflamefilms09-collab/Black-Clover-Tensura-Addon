"""Crocell's Djinn Equip, modelled in Blender: python armour_crocell.py <out dir> [draft].
From Magi (docs/sinbad_boss_lore.md): a crown with a jutting horn, a jaw guard that stands forward, two stripes on each cheek, furry ears; his vessel is a gold bracelet. The frost is this mod's (Frost Sage)."""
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
ICE = K.metal("ice", (150, 212, 244), .14, (250, 255, 255), .25, dark=.3, bump=.5)
DEEPICE = K.metal("deepice", (70, 140, 214), .16, (220, 246, 255), .3, dark=.2, bump=.5)
SILVER = K.metal("silver", (186, 200, 220), .2, (255, 255, 255), 1.0, dark=.08)
STEEL = K.metal("steel", (74, 98, 142), .28, (206, 228, 255), .85, dark=.08, bump=.3)
NAVY = K.metal("navy", (26, 46, 104), .7, (110, 150, 220), .0, dark=.16, bump=.25)
FUR = K.metal("fur", (226, 234, 246), .8, (255, 255, 255), .0, ribs=3.0, dark=.3, bump=.4)
HAIR = K.metal("hair", (206, 220, 238), .6, (255, 255, 255), .05, ribs=5.0, dark=.28, bump=.35)
GOLD = K.metal("gold", (222, 170, 74), .2, (255, 246, 204), 1.0, dark=.07)
FROST = K.light("frost", (90, 200, 255), 1.6, (190, 240, 255))
EDGE = K.light("edge", (120, 210, 255), .9, (220, 246, 255))


def shard(a, b, w, m=None, up=(0, 0, 1), glow=True, sides=5):                    # a crystal: widest low down, a clean point, a line of light inside
    a, b = V(a), V(b); k.tube("shard", [a, a + (b - a) * .3, a + (b - a) * .74, b], [w * .7, w, w * .66, .03], m or ICE, sides, sub=1, up=up)
    if glow: u = V(up).normalized() * w * .82; k.tube("light", [a + (b - a) * .1 + u, a + (b - a) * .4 + u * 1.12, a + (b - a) * .86 + u * .45], [w * .1, w * .2, .02], EDGE, 4, True, sub=1)


def flake(P, r, n=6, w=.16):                                                      # a snowflake drawn into the skin: P turns (x, y) into a place
    for i in range(n):
        a = i * 2 * pi / n; k.tube("arm", [P(0, 0), P(cos(a) * r, sin(a) * r)], w, SILVER, 4, True, sub=1)
        for t in (.45, .72):
            for q in (1, -1): k.tube("twig", [P(cos(a) * r * t, sin(a) * r * t), P(cos(a) * r * t + cos(a + q) * r * .32, sin(a) * r * t + sin(a + q) * r * .32)], w * .8, SILVER, 4, True, sub=1)


# ---- head: the crown with its horn
k.piece("crest")
k.plate("crown", (0, 0, 0), 4.3, 4.3, -112, 112, lambda u: 7.4 + 1.8 * peak(u, .6), lambda u: 6.0 - 1.3 * peak(u, .25), SILVER, lambda u, v: .32 + .5 * peak(u, .4), 14, 1, SILVER, .24, box=.36, engrave=[(scroll(.5 + s * .26, .5, .2, 0, s, .25), .12) for s in (1, -1)], em=STEEL)
k.tube("horn", [(0, 7.6, 4.6), (0, 8.8, 7.0), (0, 11.4, 9.6), (0, 15.4, 11.0), (0, 19.0, 10.6)], [1.75, 1.55, 1.2, .7, .03], ICE, 7, sub=2)
k.tube("hornlight", [(0, 8.3, 8.6), (0, 11.0, 10.85), (0, 15.2, 11.75)], [.1, .26, .03], EDGE, 4, True, sub=3); k.tube("socket", [(0, 7.2, 4.5), (0, 8.1, 5.6)], [2.0, 1.95], SILVER, 8, sub=1); k.tube("hoop", [(0, 9.0, 7.2), (0, 9.5, 7.75)], [1.72, 1.64], SILVER, 8, sub=1)
for s in (1, -1):
    for i in range(4): shard((s * (1.9 + i * .75), 7.6, 4.6 - i * i * .32), (s * (2.9 + i * 1.15), (14.0, 12.2, 13.0, 10.8)[i], 4.6 - i * 1.0), (.8, .62, .72, .55)[i], (ICE, DEEPICE)[i % 2], (s * .15 * i, 0, 1))
k.gem((0, 6.0, 5.1), .75, FROST, long=1.3, setting=SILVER)
k.piece("helm")
k.skull(HAIR, lift=.5, a=94)
for r, (n, y, ln) in enumerate(((9, 7.4, 14.5), (8, 6.4, 9.5))):                 # the sage's white hair, swept back
    for i in range(n):
        a = rad(100 + 160 * i / (n - 1)); q = max(abs(sin(a)), abs(cos(a))); x, z = sin(a) / q * (4.35 + r * .25), cos(a) / q * (4.35 + r * .25); low = y - ln * (1 - .4 * abs(i / (n - 1) - .5) * 2) - i % 2 * 1.4
        k.leaf("lock", [(x, y, z), (x * 1.18, y * .5, z * 1.16), (x * 1.08, (low + y) * .3, z * 1.2 - .6), (x * (1.2 + .1 * (i % 2)), low, z * 1.35 - .8)], 1.4, HAIR, (sin(a), 0, cos(a)), (.7, 1, .9, .04), .28)
for i in range(5): k.tuft(((i - 2) * 1.3, 8.4, 3.0), ((i - 2) * 2.1, 10.2 + i % 2 * 1.1, -4.2), 1.4, HAIR, (0, 1, .3), .9)
def jaw(u, v): a = rad(-80 + 160 * u); q = max(abs(sin(a)), abs(cos(a))); d = 4.35 + .3 * v + 1.9 * peak(u, .75) * (.35 + .65 * v); return (sin(a) / q * min(d, 4.75), 2.0 - 1.25 * peak(u, .8) + 1.6 * max(0, abs(u - .5) * 2 - .5) * (1 - v) - (2.7 + .8 * peak(u, .5)) * v, cos(a) / q * d)
k.shell("jaw", jaw, 14, 3, SILVER, .3); k.tube("rim", [jaw(i / 28, 0) for i in range(29)], .24, STEEL, 5, True, sub=1); k.tube("rim", [jaw(i / 28, 1) for i in range(29)], .24, STEEL, 5, True, sub=1)
for s in (1, -1):
    for i in range(4): p = jaw(.5 + s * (.07 + .1 * i), .1); k.tube("tusk", [(p[0], p[1] - .3, p[2] + .1), (p[0] * 1.04, p[1] + (1.9, .9, 1.3, .8)[i], p[2] + .35)], [(.46, .32, .38, .3)[i], .03], ICE, 4, sub=1)
    k.tube("groove", [jaw(.5 + s * .1, .5), jaw(.5 + s * .25, .35), jaw(.5 + s * .42, .4)], [.05, .18, .05], EDGE, 4, True, sub=3)
    for i in range(2): k.leaf("stripe", [(s * 2.0, 2.75 - i * .7, 4.06), (s * 3.0, 2.6 - i * .75, 4.12), (s * 4.0, 2.85 - i * .8, 4.06)], .22, FROST, (0, 0, 1), (.7, 1, .4), .15)      # two stripes on each cheek
k.leaf("chin", [jaw(.5, .35), tuple(V(jaw(.5, 1)) + V((0, -.6, .5))), tuple(V(jaw(.5, 1)) + V((0, -1.3, .1)))], .85, SILVER, (0, 0, 1), (.7, 1, .04), .5)
k.piece("ears")                                                                  # furry ears
for s in (1, -1):
    k.leaf("ear", [(s * 4.1, 4.6, .4), (s * 6.2, 6.4, -.2), (s * 8.2, 8.6, -1.4)], 1.35, FUR, (0, 0, 1), (1, .95, .05), .45); k.leaf("inner", [(s * 4.4, 4.8, .95), (s * 6.1, 6.3, .45), (s * 7.4, 7.7, -.4)], .7, DEEPICE, (0, 0, 1), (1, .9, .05), .3, detail=True)
    for i in range(4): k.tuft((s * 4.2, 5.0 - i * .5, .3), (s * (7.0 - i * .5), 5.0 - i * 1.4, -.4 - i * .3), .8, FUR, (0, .2, 1), .4)
    k.ring("ring", (s * 6.6, 6.0, .1), .7, .2, SILVER, 8, 4); shard((s * 6.6, 5.4, .1), (s * 6.7, 3.0, .1), .36)
# ---- body
k.piece("chest")
k.plate("breast", (0, 0, 0), 4.05, 2.05, -84, 84, -.2, lambda u: -6.0 - 1.0 * peak(u, .7), STEEL, lambda u, v: .4 + .95 * math.exp(-((abs(u - .5) * 2 - .42) / .36) ** 2) * sin(pi * min(1, v * .85 + .12)) ** .8, 14, 4, SILVER, .28, engrave=[(scroll(.5 + s * .25, .5, .24, 0, s, .5), .14) for s in (1, -1)], em=SILVER)
for i in range(3): k.plate("belly", (0, 0, 0), 4.05, 2.05, -80, 80, -5.8 - i * 1.5, lambda u, i=i: -7.6 - i * 1.5 - .7 * peak(u, .4), (NAVY, STEEL, NAVY)[i], lambda u, v, i=i: .42 - .06 * i + .25 * peak(u, .5) - .15 * v, 10, 1, None); k.tube("lip", [(4.6 * sin(rad(a)) / max(.75, abs(sin(rad(a))) ** .4), -7.6 - i * 1.5 - .7 * peak(.5 + a / 160, .4), 2.45 + .25 * cos(rad(a))) for a in range(-60, 61, 10)], .16, SILVER, 5, True, sub=1)
k.plate("back", (0, 0, 0), 4.05, 2.05, 96, 264, -.2, -10.2, STEEL, lambda u, v: .3 + .2 * peak(u, .5), 8, 3, SILVER, .22)
k.gem((0, -3.3, 3.3), 1.25, FROST, long=1.35, setting=SILVER)                    # ice grows out of the heart stone
for i in range(8): a = rad(i * 45 + 22); L = (3.4, 2.6)[i % 2]; shard((sin(a) * 1.3, -3.3 + cos(a) * 1.6, 3.2), (sin(a) * L * 1.15, -3.3 + cos(a) * L, 3.7), .4, (ICE, DEEPICE)[i % 2], (0, 0, 1), False, 4)
for r, (n, y, ln, w) in enumerate(((15, .4, 4.2, 1.35), (13, 1.2, 2.5, 1.2))):   # a heavy collar of fur
    for i in range(n): a = 2 * pi * (i + .5 * r) / n; x, z = sq(a); ln2 = ln * (1 - .45 * max(0, cos(a)) ** 3); k.tuft((x * 3.6, y + .3, z * 2.0), (x * (6.6 - r * .8), y - ln2 - (i % 2) * .8, z * (4.0 - r * .4)), w, FUR, (sin(a), .5, cos(a)), .75)
for s in (1, -1): k.ring("clasp", (s * 3.6, -1.5, 3.2), .8, .22, SILVER, 8, 4); k.gem((s * 3.6, -1.5, 3.2), .5, FROST)
def cape(u, v): x = (u - .5) * 2; return (-x * (4.4 + 2.6 * v), -.2 - 20.6 * v - 1.3 * v * (1 - abs(x)) + .5 * v * cos(x * 9), -2.9 - 2.4 * v ** .8 - .45 * cos(x * 8) * (.25 + v) + .9 * abs(x) ** 3)
k.shell("cape", cape, 12, 5, NAVY, .15)
for ln in ([cape(i / 24, 1) for i in range(25)], [cape(0, j / 12) for j in range(13)], [cape(1, j / 12) for j in range(13)]): k.tube("hem", ln, .26, SILVER, 5, True, sub=1)
def on_cape(x, y): u, v = .5 - x / 11, .52 - y / 21; p = V(cape(min(1, max(0, u)), min(1, max(0, v)))); return p + V((0, 0, -.12))
flake(on_cape, 3.6, w=.2); [k.tube("star", [on_cape(x - .5, y), on_cape(x + .5, y)], .16, EDGE, 4, True, sub=1) for x, y in ((3, 6), (-3.4, 5), (3.6, -5.4), (-3, -6.4), (0, 6.6), (.4, -7.4))]
for i in range(9): p, q = cape((i + .5) / 9, .95), cape((i + .5) / 9, 1); shard(p, (q[0] * 1.03, q[1] - 2.3 - i % 2, q[2] - .2), .5, (ICE, DEEPICE)[i % 2], (0, 0, -1), False, 4)
k.piece("belt")
k.plate("belt", (0, 0, 0), 4.1, 2.1, 0, 360, -9.8, -11.4, SILVER, lambda u, v: .55 + .2 * sin(pi * v), 14, 1, STEEL, .2, engrave=[(scroll((i + .5) / 14, .5, .32, pi * i, 1, .1), .1) for i in range(14)], em=STEEL)
k.disc("buckle", (0, -10.6, 3.0), 1.7, STEEL, lambda v: .5 - .3 * v, 12, 2); k.ring("rim", (0, -10.6, 3.05), 1.7, .26, SILVER, 12, 5); flake(lambda x, y: (x, -10.6 + y, 3.55), 1.25, w=.12); k.gem((0, -10.6, 3.5), .5, FROST)
def robe(a0, a1, ln, m, flare, off=0.0):
    f = lambda u, v: (lambda a, o: (sq(a)[0] * (4.1 + o), -11.0 - ln * v, sq(a)[1] * (2.2 + o)))(rad(a0 + (a1 - a0) * u), .4 + off + flare * v ** 1.3 + .22 * cos(u * 16) * v)
    k.shell("robe", f, 6, 3, m, .15)
    for ln2 in ([f(i / 12, 1) for i in range(13)], [f(0, j / 8) for j in range(9)], [f(1, j / 8) for j in range(9)]): k.tube("hem", ln2, .22, SILVER, 5, True, sub=1)
    for i in range(3): k.leaf("rime", [f(.25 + i * .25, 1), f(.25 + i * .25, .8 - i % 2 * .12), f(.25 + i * .25, .58 - i % 2 * .15)], .55, EDGE, (f(.5, 1)[0], 0, f(.5, 1)[2]), (.9, .5, .03), .2, detail=True)
robe(104, 178, 8.4, NAVY, 1.9); robe(182, 256, 8.4, NAVY, 1.9); robe(-22, 22, 8.0, NAVY, .9)
for s in (1, -1):                                                                # plates over the hips
    for i in range(3): k.plate("tasset", (0, 0, 0), 4.2, 2.3, *((32 + i * 5, 118 - i * 4) if s > 0 else (-118 + i * 4, -32 - i * 5)), -10.9 - i * 1.7, lambda u, i=i: -13.2 - i * 1.8 - .8 * peak(u), (STEEL, NAVY, STEEL)[i], lambda u, v, i=i: .75 - .1 * i + (.6 + .3 * i) * v, 6, 1, SILVER, .2)
# ---- the left arm (x -1..3, y 2..-10)
arm = (1, 0, 0)
k.piece("pauldron_l")
def cap(u, v): a = rad(-25 + 230 * u); r = .12 + 3.0 * sin(v * pi / 2); return (1 + sin(a) * r * 1.02 + .4 * v, 3.8 - 2.4 * v ** 2.4, cos(a) * r)
k.shell("cap", cap, 9, 3, SILVER, .3); k.tube("rim", [cap(i / 20, 1) for i in range(21)], .28, STEEL, 6, True, sub=1)
for a, b, w in (((2.2, 3.0, -.4), (6.6, 9.6, -2.2), 1.05), ((2.9, 2.4, .8), (8.4, 6.2, .4), .85), ((1.4, 3.4, .7), (3.2, 8.6, 1.4), .75), ((1.6, 3.2, -1.4), (3.6, 9.0, -4.0), .72), ((3.0, 1.8, -1.2), (7.6, 3.6, -3.2), .7), ((2.8, 1.8, 1.9), (5.8, 4.2, 3.6), .58)): shard(a, b, w, ICE if w > .74 else DEEPICE, (.3, .1, 1))
for i in range(2): k.plate("lame", arm, 2.05, 2.05, -10, 190, 1.2 - i * 1.6, lambda u, i=i: -1.0 - i * 1.6 - .7 * peak(u), (STEEL, NAVY)[i], lambda u, v, i=i: .6 + (.8 - .3 * i) * v ** 1.5, 8, 1, SILVER, .22)
k.piece("vambrace_l")
k.plate("bracer", arm, 2.05, 2.05, 0, 360, -3.8, -8.5, STEEL, lambda u, v: .5 - .2 * v, 10, 2, SILVER, .24)
k.ring("bracelet", (1, -7.7, 0), 2.75, .5, GOLD, 12, 6, "y")                     # his vessel: a gold bracelet
for i in range(8): a = i * pi / 4; k.gem((1 + sin(a) * 3.2, -7.7, cos(a) * 3.2), .3, FROST if i % 2 else SILVER, (sin(a), 0, cos(a)))
for i in range(4): shard((3.1, -7.0 + i * .7, -.9 + i * .5), (5.9 - i * .35, -4.6 + i * 1.6, -3.0 + i * 1.0), .58 - i * .04, (ICE, DEEPICE)[i % 2], (.6, 0, 1))
k.gem((3.8, -5.6, .9), .6, FROST, (1, 0, .3), setting=SILVER)
k.piece("gauntlet_l")
k.plate("cuff", arm, 2.05, 2.05, 0, 360, -8.4, -9.2, SILVER, lambda u, v: .5, 8, 1, SILVER, .2)
k.plate("hand", arm, 2.05, 2.05, 15, 165, -9.0, lambda u: -10.5 - .5 * peak(u), STEEL, lambda u, v: .34, 6, 1, SILVER, .18)
for i in range(4): z = -1.65 + i * 1.1; k.tube("finger", [(2.75, -9.5, z), (3.3, -10.7, z * 1.05), (2.9, -11.9, z * 1.05), (2.1, -13.0, z)], [.44, .46, .3, .03], (SILVER, ICE)[i % 2], 4, sub=1)
k.tube("thumb", [(.4, -9.6, 2.3), (.3, -10.8, 2.75), (.6, -11.9, 2.3)], [.42, .38, .03], SILVER, 5, sub=1)
# ---- the left leg (x -2..2, y 0..-12)
leg = (0, 0, 0)
k.piece("greave_l")
k.plate("thigh", leg, 2.05, 2.05, -62, 128, -1.0, lambda u: -4.2 - .6 * peak(u), NAVY, lambda u, v: .4 + .15 * v, 7, 2, SILVER, .2)
k.plate("shin", leg, 2.05, 2.05, 0, 360, -5.4, -9.6, STEEL, lambda u, v: .4 + .2 * sin(v * pi), 10, 2, SILVER, .22)
k.plate("shinplate", leg, 1.9, 2.5, -48, 48, lambda u: -5.4 + 1.6 * peak(u), lambda u: -8.6 - 1.2 * peak(u), SILVER, lambda u, v: .4 + .35 * peak(u, .5), 6, 2, None, engrave=[(scroll(.5, .5, .3, 0, 1, .8), .13)], em=STEEL)
k.gem((0, -4.6, 3.4), .6, FROST, setting=SILVER)
for s in (-1, 0, 1): shard((s * .7, -5.0, 2.9), (s * 2.0, -1.6 - abs(s) * .9, 4.0), .52, (DEEPICE, ICE)[s == 0], (0, 0, 1))
for i in range(9): a = rad(i * 40); k.tuft((sin(a) * 2.2, -9.4, cos(a) * 2.2), (sin(a) * 3.6, -10.9 - i % 2 * .5, cos(a) * 3.6), 1.15, FUR, (sin(a), .3, cos(a)), .4)
k.plate("foot", (0, 0, .3), 2.05, 2.3, 0, 360, -10.2, -12.0, STEEL, lambda u, v: .3 + .2 * v, 9, 1, SILVER, .18)
for i in range(3): shard(((i - 1) * 1.2, -11.2, 2.4), ((i - 1) * 1.7, -12.0, 5.6 - abs(i - 1) * .7), .72, ICE, (0, 1, 0), False)
# ---- wings of ice: six long crystals at each side out of a silver joint, small ones between
k.piece("wing_in_l")
RT = V((2.0, -3.0, -2.8)); nb = tuple(back((0, 0, -1)) - back((0, 0, 0)))
k.tube("arm", [back(RT + V(p)) for p in ((-.6, -.4, .2), (2.2, 1.2, -.6), (5.2, 2.4, -1.2), (7.8, 2.0, -1.4))], [1.0, 1.1, .9, .5], SILVER, 7, sub=2); k.gem(back(RT + V((3.4, 1.7, -1.9))), .85, FROST, nb, 1.0, SILVER)
for i in range(7):
    a = rad(74 - i * 21); L = (15, 20, 23.5, 22, 18.5, 14.5, 10.5)[i]; r0 = RT + V((1.6 + i * .8 if i < 5 else 4.6 - (i - 4) * 1.2, .9 + (.35 * i if i < 4 else 1.0 - (i - 4) * .8), -.9)); e = r0 + V((cos(a) * L, sin(a) * L, -3.6 - i * .2)); m = r0 + (e - r0) * .5 + V((0, 0, -.8))
    k.leaf("wingshard", [back(r0), back(r0 + (e - r0) * .22 + V((0, 0, -.5))), back(r0 + (e - r0) * .72 + V((0, 0, -.6))), back(e)], 1.75 - .07 * i, (ICE, DEEPICE)[i % 2], nb, (.45, 1, .74, .02), .42)
    for q in (1, -1): k.tube("seam", [back(r0 + (e - r0) * t + V((0, 0, -.55 * sin(pi * t)))) + V(nb) * q * (.72 - .6 * t) for t in (.06, .35, .65, .92)], [.06, .24, .16, .02], EDGE, 4, True, sub=2)
    if i < 6: b = rad(74 - i * 21 - 10.5); shard(back(r0 + V((.4, 0, -.6))), back(r0 + V((cos(b) * L * .48, sin(b) * L * .48, -2.4))), .72, (DEEPICE, ICE)[i % 2], nb, False, 4)
# ---- a great snowflake turns behind him
k.piece("backdrop")
k.ring("ring", (0, 0, 0), 5.4, .42, SILVER, 18, 5); k.ring("ring", (0, 0, 0), 8.8, .3, STEEL, 24, 4); k.gem((0, 0, .1), 1.5, FROST, setting=SILVER); k.gem((0, 0, -.1), 1.5, FROST, (0, 0, -1))
for i in range(6):
    a = i * pi / 3 + pi / 6; d, s = V((cos(a), sin(a), 0)), V((-sin(a), cos(a), 0)); k.leaf("spoke", [d * 1.6, d * 5.4, d * 10.6, d * 14.2], .85, ICE, (0, 0, 1), (.55, .75, 1, .03), .42)
    for q in (1, -1): k.tube("spokelight", [d * 2.4 + V((0, 0, q * .3)), d * 7 + V((0, 0, q * .4)), d * 13 + V((0, 0, q * .12))], [.06, .18, .02], EDGE, 4, True, sub=2)
    for r, l in ((6.4, 3.2), (9.2, 2.6)):
        for q in (1, -1): k.leaf("twig", [d * r, d * (r + l * .5) + s * q * l * .5, d * (r + l * .9) + s * q * l], .55, (DEEPICE, ICE)[r > 7], (0, 0, 1), (.8, 1, .03), .28)
    b = a + pi / 6; e = V((cos(b), sin(b), 0)); k.leaf("shard", [e * 5.0, e * 7.2, e * 9.6], .65, DEEPICE, (0, 0, 1), (.6, 1, .03), .28)
K.finish(k, "crocell", "b", sys.argv[1], *((512, 1024) if draft else (768, 1536)), budget=5000)
