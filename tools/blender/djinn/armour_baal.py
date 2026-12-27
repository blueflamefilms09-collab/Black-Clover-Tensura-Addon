"""Baal's Djinn Equip, modelled in Blender: python armour_baal.py <out dir> [draft].
From Magi (docs/sinbad_boss_lore.md): a dragon motif, two horns, a jewel on the brow, a grand necklace, blue scale armour, claws, a long tail."""
import math, os, sys
sys.dont_write_bytecode = True
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import armour_kit as K
from armour_kit import scroll

draft = len(sys.argv) > 2
K.start(6 if draft else 8)
k = K.Kit()
BLUE = K.metal("scales", (46, 98, 214), .26, (196, 226, 255), .75, scales=(1.05, .8), dark=.05, bump=.4)
FINE = K.metal("fine", (42, 88, 196), .3, (140, 190, 250), .75, scales=(.72, .56), dark=.05, bump=.3)
DEEP = K.metal("deep", (32, 52, 124), .28, (120, 160, 230), .85, dark=.1)
GOLD = K.metal("gold", (214, 162, 74), .22, (255, 246, 208), 1.0, dark=.07)
HORN = K.metal("horn", (214, 178, 104), .4, (255, 244, 214), .35, ribs=1.0, dark=.16, bump=.35)
CLAW = K.metal("claw", (222, 214, 196), .3, (255, 255, 250), .1, dark=.2)
CLOTH = K.metal("cloth", (214, 206, 196), .8, (255, 255, 255), 0.0, dark=.35, bump=.12, clean=True)
STONE = K.light("stone", (90, 170, 255), 2.4, (150, 210, 255))
RUBY = K.light("ruby", (255, 60, 50), 1.5, (255, 90, 70))
sin, cos, pi = math.sin, math.cos, math.pi
peak = lambda u, w=1.0: max(0.0, 1 - abs(u - .5) * 2 / w)                        # 1 in the middle of a plate, 0 at w of its half width
S = lambda t: t * t * (3 - 2 * t)


def curls(n=2, r=.16, asp=.6, v=.5):                                             # the scrollwork, the same to both sides of the middle
    out = []
    for i in range(n):
        q = .17 + .3 * i / max(1, n - 1) if n > 1 else .28
        for s in (1, -1): out.append((scroll(.5 + s * (.5 - q), v + .06 * (-1) ** i, r, pi * .5 * (-1) ** i, s, asp), .1))
    return out + [([(.5, .12), (.5, .5), (.5, .9)], .08)]


# ---- head: a golden diadem with the jewel, two dragon horns, a crest of plates down the back, fins at the ears; the face stays free
k.piece("crest")
k.plate("diadem", (0, 0, 0), 4.3, 4.3, -112, 112, lambda u: 7.5 + 2.0 * peak(u, .34) ** 1.5, lambda u: 6.3 - 1.3 * peak(u, .22), GOLD, lambda u, v: .3 + .4 * peak(u, .3), 14, 1, None, engrave=curls(2, .22, .24), em=GOLD, box=.36)
k.gem((0, 6.9, 5.2), 1.0, STONE, long=1.35, setting=GOLD)
for s in (1, -1):
    k.gem((s * 2.6, 6.8, 4.75), .42, RUBY, setting=GOLD)
    k.tube("flare", [(s * .7, 8.2, 4.8), (s * 1.7, 9.4, 5.1), (s * 2.1, 11.2, 4.7)], [.42, .34, .04], GOLD, 6, sub=3)
k.piece("helm")
for i in range(4):                                                              # overlapping plates, each over the next one's root
    a = math.radians(48 + i * 24); q = max(abs(sin(a)), abs(cos(a))); y, z = 4 + sin(a) / q * 4.15, cos(a) / q * 4.15
    dy, dz = cos(a), -sin(a)
    w = 1.7 - .14 * i
    def crest(u, v, y=y, z=z, dy=dy, dz=dz, w=w, a=a):
        x = (u - .5) * 2; ww = w * (1 - v ** 2.2) + .04; lift = .25 + (1 - abs(x)) * (.7 + .5 * v) + 1.9 * v ** 1.6
        return (x * ww, y + dy * 3.6 * v + sin(a) * lift, z + dz * 3.6 * v + cos(a) * lift)
    k.shell("crestplate", lambda u, v, c=crest: c(1 - u, v), 4, 3, DEEP if i % 2 else BLUE, .3)
    for u in (0, 1): k.tube("rim", [crest(u, j / 5) for j in range(6)], .16, GOLD, 5, True, sub=1, cap=False)
k.plate("nape", (0, 0, 0), 4.25, 4.25, 118, 242, 6.6, lambda u: .8 - 1.4 * peak(u), BLUE, lambda u, v: .2 + .5 * v, 8, 4, GOLD, box=.36)
for s in (1, -1):
    k.plate("cheek", (0, 0, 0), 4.2, 4.2, *((48, 116) if s > 0 else (-116, -48)), 6.4, (lambda u: 1.0 + 2.6 * (1 - u) ** 1.4) if s > 0 else (lambda u: 1.0 + 2.6 * u ** 1.4), BLUE, lambda u, v: .22, 6, 3, GOLD, box=.36)
k.piece("horn_l")
P = [(3.9, 6.9, .6), (5.7, 8.0, .2), (7.1, 10.4, -1.4), (7.3, 13.4, -3.6), (6.3, 16.2, -5.4), (5.0, 18.4, -5.4)]
k.tube("horn", P, [1.25, 1.15, .95, .7, .42, .06], HORN, 8, sub=3)
k.tube("prong", [(7.0, 10.6, -1.5), (8.6, 11.6, -1.6), (9.3, 13.4, -1.2)], [.55, .38, .04], HORN, 5, sub=2)
k.tube("root", [(4.0, 6.9, .6), (4.7, 7.3, .5), (5.2, 7.6, .4)], [1.55, 1.6, 1.35], GOLD, 8, sub=1)
k.piece("ears")
for s in (1, -1):
    for i in range(3):
        ln = 4.6 - i * .9
        def fin(u, v, s=s, i=i, ln=ln):
            w = .62 * (1 - v ** 1.8) + .03; x = (u - .5) * 2
            return (s * (4.4 + .35 * (1 - abs(x)) + v * 1.7), 5.6 - i * 1.35 + x * w * -1 + v * (1.6 - i * 1.0), -s * 0 - .2 - v * ln)
        k.shell("fin", (lambda u, v, f=fin: f(1 - u, v)) if s > 0 else fin, 2, 4, DEEP if i % 2 else GOLD, .2)
# ---- body
k.piece("chest")
def bust(u, v):                                                                 # two muscles of plate with a keel between them
    x = abs(u - .5) * 2
    return .3 + .75 * math.exp(-((x - .45) / .32) ** 2) * sin(pi * min(1, v * .95 + .06)) + .2 * math.exp(-(x / .06) ** 2)
k.plate("breast", (0, 0, 0), 4.05, 2.05, -84, 84, lambda u: -.2 - .9 * peak(u, .4), lambda u: -6.0 - 1.5 * peak(u, .8), BLUE, bust, 14, 5, GOLD, .26, engrave=None)
for i in range(3): k.plate("lame", (0, 0, 0), 4.05, 2.05, -80, 80, -5.6 - i * 1.5, lambda u, i=i: -7.5 - i * 1.5 - .8 * peak(u, .7), DEEP, lambda u, v, i=i: .34 - .07 * i + .18 * v, 8, 1, GOLD, .15)
k.plate("back", (0, 0, 0), 4.05, 2.05, 96, 264, -.2, lambda u: -8.6 - 1.4 * peak(u, .7), BLUE, lambda u, v: .3 + .25 * peak(u, .5), 8, 3, GOLD, .24)
for i in range(4): k.tube("spine", [(0, -1.2 - i * 2.1, -2.4), (0, -.5 - i * 2.1, -3.6), (0, .7 - i * 2.1, -4.6 + i * .25)], [.75, .5, .04], HORN, 4, sub=2)
k.plate("collar", (0, 0, 0), 4.1, 2.3, 0, 360, lambda u: .95, lambda u: -.7 - 1.9 * max(peak(u % 1, 1), 0) * 0 - 1.7 * max(0, cos(u * 2 * pi)) ** 2, GOLD, lambda u, v: .35 + .55 * v, 16, 1, None, engrave=[(scroll((i + .5) / 12, .5, .3, pi * i, 1, .1), .1) for i in range(12)], em=GOLD, box=.8)
for i in range(9):                                                              # the necklace: drops of gold, the longest in the middle, and the great stone
    a = math.radians(-72 + i * 18); m = 1 - abs(i - 4) / 4
    x, z = 4.7 * math.copysign(abs(sin(a)) ** .8, a), 3.1 * cos(a) ** .8 + .35
    y = -1.5 - 1.5 * cos(a) ** 2
    if i != 4: k.tube("drop", [(x, y + .5, z), (x * .98, y - .3 - .5 * m, z + .15), (x * .96, y - 1.0 - 1.1 * m, z + .1)], [.16, .42, .05], GOLD, 4, sub=1); k.gem((x, y - .25 - .4 * m, z + .4), .26, RUBY if i % 2 else STONE)
k.gem((0, -3.7, 3.35), 1.15, STONE, long=1.3, setting=GOLD)
for s in (1, -1): k.tube("claspwing", [(s * .9, -3.3, 3.4), (s * 2.3, -2.5, 3.6), (s * 3.3, -3.2, 3.3), (s * 3.0, -4.2, 3.1)], [.4, .36, .26, .05], GOLD, 6, sub=2)
k.piece("belt")
k.plate("belt", (0, 0, 0), 4.1, 2.1, 0, 360, -9.7, -11.4, GOLD, lambda u, v: .5 + .15 * sin(pi * v), 14, 1, GOLD, .2, engrave=[(scroll((i + .5) / 14, .5, .32, pi * i, 1, .1), .1) for i in range(14)])
k.plate("buckle", (0, 0, 0), 2.0, 2.6, -75, 75, lambda u: -9.0 + .7 * peak(u), lambda u: -11.8 - 1.3 * peak(u), GOLD, lambda u, v: .35 + .3 * peak(u), 8, 2, None, engrave=curls(1, .3, .7), em=GOLD)
k.gem((0, -10.5, 3.3), .85, STONE, setting=GOLD)
def drape(front):
    s = 1 if front else -1
    def f(u, v):
        x = (u - .5) * 2; w = 2.1 - .35 * v; y = -11.3 - v * (8.6 if front else 10.4) - .9 * v * (1 - abs(x))
        return (s * x * w, y, s * (2.75 + .28 * cos(x * 7.5) * (.3 + v) + (.25 if front else 1.0) * v))
    return f
for fr in (True, False):
    f = drape(fr); k.shell("drape", f, 6, 3, CLOTH, .15)
    k.tube("hem", [f(i / 12, 1) for i in range(13)], .2, GOLD, 5, True, sub=1); 
    for u in (.03, .97): k.tube("hem", [f(u, j / 8) for j in range(9)], .14, GOLD, 5, True, sub=1)
    for q in (.72, .84): k.tube("weave", [tuple(p + d for p, d in zip(f(i / 24, q + .035 * (-1) ** i), (0, 0, .03 if fr else -.03))) for i in range(25)], .08, GOLD, 4, True, sub=1)
for s in (1, -1):                                                               # scaled tassets on both hips
    for i in range(2):
        a0, a1 = 38 + i * 6, 142 - i * 6
        k.plate("tasset", (0, 0, 0), 4.2, 2.3, *((a0, a1) if s > 0 else (-a1, -a0)), -10.9 - i * 1.9, lambda u, i=i: -13.4 - i * 2.0 - .9 * peak(u), BLUE if i else DEEP, lambda u, v, i=i: .45 - .1 * i + (.5 + .3 * i) * v, 8, 2, GOLD, .18)
# ---- the left arm (x -1..3, y 2..-10)
arm = (1, 0, 0)
k.piece("pauldron_l")
for i in range(3):                                                              # three scaled lames, each ending in a point, the topmost flaring over the shoulder
    def out(u, v, i=i): return .45 + (.95 - .25 * i) * v ** 1.5 + .15 * (2 - i)
    k.plate("lame", arm, 2.05, 2.05, -8 - 2 * i, 188 + 2 * i, 2.0 - i * 1.7, lambda u, i=i: -.6 - i * 1.7 - 1.1 * peak(u), (BLUE, DEEP, BLUE)[i], out, 9, 2, GOLD, .22, engrave=curls(2, .2, .3) if i == 1 else None)
def cap(u, v):                                                                  # the dome over the joint
    a = math.radians(-20 + 220 * u); r = .12 + 2.75 * sin(v * pi / 2); return (1 + sin(a) * r * 1.02 + .3 * v, 3.5 - 1.55 * v ** 2.4, cos(a) * r)
k.shell("cap", cap, 9, 3, BLUE, .3); k.tube("rim", [cap(i / 20, 1) for i in range(21)], .24, GOLD, 6, True, sub=1)
for i, (z, h) in enumerate(((-1.5, 3.4), (0, 4.6), (1.5, 3.2))): k.tube("spike", [(2.7, 2.3, z), (4.2, 3.4, z * 1.25), (4.9, 2.3 + h, z * 1.5)], [.75, .5, .04], HORN, 5, sub=2)
k.gem((1.6, 1.0, 3.05), .62, STONE, setting=GOLD)
k.piece("vambrace_l")
k.plate("bracer", arm, 2.05, 2.05, 0, 360, -3.6, -8.6, BLUE, lambda u, v: .55 - .28 * v + .12 * sin(v * pi), 10, 2, GOLD, .26)
k.plate("guard", arm, 2.2, 2.2, 28, 152, lambda u: -2.6 + 1.5 * peak(u), lambda u: -7.3 - .9 * peak(u), DEEP, lambda u, v: .75 - .25 * v + .2 * peak(u), 6, 2, GOLD, .24, engrave=curls(2, .16, .5, .45))
k.gem((4.15, -4.5, 0), .6, STONE, normal=(1, 0, 0), long=1.4, setting=GOLD)
for i in range(3): k.tube("blade", [(3.7, -4.6 - i * 1.3, -1.6), (4.8, -4.0 - i * 1.3, -3.0), (5.2, -2.6 - i * 1.3, -4.4 + i * .5)], [.5, .38, .03], HORN, 4, sub=2)
k.piece("gauntlet_l")
k.plate("cuff", arm, 2.05, 2.05, 0, 360, -8.4, -9.3, GOLD, lambda u, v: .45, 8, 1, GOLD, .2)
k.plate("hand", arm, 2.05, 2.05, 18, 162, -9.0, lambda u: -10.5 - .5 * peak(u), FINE, lambda u, v: .32, 5, 1, GOLD, .16)
for i in range(4):
    z = -1.65 + i * 1.1
    k.tube("claw", [(2.75, -9.5, z), (3.25, -10.6, z * 1.05), (2.9, -11.8, z * 1.05), (2.05, -12.7, z)], [.42, .44, .3, .03], CLAW, 4, sub=1)
    k.tube("knuckle", [(2.75, -9.3, z), (3.15, -10.0, z), (3.25, -10.6, z)], [.35, .55, .5], GOLD, 4, sub=1)
k.tube("thumb", [(.4, -9.6, 2.3), (.3, -10.8, 2.75), (.6, -11.9, 2.3)], [.42, .38, .03], CLAW, 4, sub=1)
# ---- the left leg (x -2..2, y 0..-12)
leg = (0, 0, 0)
k.piece("greave_l")
k.plate("thigh", leg, 2.05, 2.05, -62, 128, -1.0, lambda u: -4.3 - .7 * peak(u), BLUE, lambda u, v: .3 + .1 * v, 7, 2, GOLD, .2)
k.plate("shin", leg, 2.05, 2.05, 0, 360, -6.2, -10.8, BLUE, lambda u, v: .3 + .2 * sin(v * pi), 10, 2, GOLD, .24)
k.plate("shinplate", leg, 1.7, 2.3, -62, 62, lambda u: -5.9 + .4 * peak(u), lambda u: -10.2 - .6 * peak(u), DEEP, lambda u, v: .3 + .3 * peak(u, .5) * (1 - v), 8, 3, GOLD, .2, engrave=curls(2, .14, .6, .5))
k.plate("knee", leg, 1.6, 2.2, -70, 70, lambda u: -3.9 + 1.5 * peak(u), lambda u: -6.2 - 1.1 * peak(u), GOLD, lambda u, v: .4 + .75 * peak(u, .9) * sin(pi * (.15 + .75 * v)), 8, 3, None, engrave=curls(1, .24, .7), em=GOLD)
k.gem((0, -5.1, 3.6), .5, STONE, setting=GOLD)
k.tube("kneespike", [(0, -3.6, 2.9), (0, -2.7, 3.6), (0, -1.3, 3.9)], [.6, .4, .03], HORN, 5, sub=2)
k.plate("boot", (0, 0, .35), 2.1, 2.5, 0, 360, lambda u: -10.3 - .3 * cos(u * 2 * pi), -12.0, FINE, lambda u, v: .3 + .3 * v, 10, 1, GOLD, .18)
for i in range(3): k.tube("toe", [((i - 1) * 1.25, -11.0, 2.6), ((i - 1) * 1.45, -10.9, 4.0), ((i - 1) * 1.55, -11.9, 5.2)], [.62, .55, .04], CLAW, 4, sub=1)
k.tube("heel", [(1.9, -9.6, -1.6), (2.9, -8.8, -2.9), (3.1, -7.2, -3.9)], [.55, .4, .03], HORN, 5, sub=2)
# ---- the tail: links that run back from the hip, each 6 long
k.piece("tail_seg")
def link(u, v):
    a = -u * 2 * pi; r = (2.0 - .2 * v) * (1 + .1 * sin(v * pi)); return (sin(a) * r, cos(a) * r * .9, .4 - 6.6 * v)
k.shell("link", link, 8, 2, BLUE, 0); k.tube("ring", [(sin(i / 10 * 2 * pi) * 2.1, cos(i / 10 * 2 * pi) * 1.9, 0) for i in range(11)], .22, GOLD, 6, True, sub=1, cap=False)
k.tube("ridge", [(0, 1.7, -1.6), (0, 3.0, -3.2), (0, 3.9, -5.4)], [.75, .5, .03], HORN, 4, sub=2)
k.piece("tail_tip")
def tip(u, v):
    a = -u * 2 * pi; r = 2.6 * (1 - v) ** .8 + .03; return (sin(a) * r, cos(a) * r * .9, -11 * v)
k.shell("tip", tip, 8, 3, BLUE, 0)
for s in (1, -1):
    for i in range(2): k.tube("barb", [(s * 1.0, .2, -5.5 - i * 2.4), (s * 3.3, .5, -7.0 - i * 2.2), (s * (5.0 - i), .7, -11.2 - i * 1.8)], [.7, .5, .03], HORN, 5, sub=2)
K.finish(k, "baal", "b", sys.argv[1], *((512, 512) if draft else (1024, 2048)))
