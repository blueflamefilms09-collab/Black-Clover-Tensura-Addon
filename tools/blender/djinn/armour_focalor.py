"""Focalor's Djinn Equip, modelled in Blender: python armour_focalor.py <out dir> [draft].
From Magi (docs/sinbad_boss_lore.md): bird form, dark feathers on parts of the body, long hair with feathered ends, a golden collar, much jewellery, feather marks under the eyes, a third eye; built on the wind god Fujin."""
import math, os, sys
sys.dont_write_bytecode = True
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import armour_kit as K
from armour_kit import scroll

draft = len(sys.argv) > 2
K.start(6 if draft else 8); K.FALL = .4
k = K.Kit()
DARK = K.metal("dark", (26, 92, 88), .42, (150, 240, 214), .4, ribs=.5, dark=.12, bump=.35)            # one feather, its barbs across it
JADE = K.metal("jade", (74, 184, 156), .4, (214, 255, 238), .35, ribs=.5, dark=.14, bump=.3)
PALE = K.metal("pale", (206, 236, 222), .5, (255, 255, 255), .1, ribs=.5, dark=.3, bump=.25)
DOWN = K.metal("down", (30, 98, 94), .42, (150, 240, 214), .4, scales=(1.0, 1.25), dark=.08, bump=.4)  # small feathers lying over each other
GOLD = K.metal("gold", (226, 170, 72), .2, (255, 248, 212), 1.0, dark=.07)
HAIR = K.metal("hair", (22, 58, 62), .45, (120, 210, 196), .2, ribs=3.0, dark=.2, bump=.3)
CLOTH = K.metal("cloth", (214, 238, 228), .85, (255, 255, 255), 0.0, dark=.4, bump=.12, clean=True)
STONE = K.light("stone", (60, 255, 190), 2.0, (150, 255, 220))
MARK = K.light("mark", (80, 240, 200), 1.0, (120, 250, 214))
sin, cos, pi = math.sin, math.cos, math.pi
peak = lambda u, w=1.0: max(0.0, 1 - abs(u - .5) * 2 / w)


def feather(a, b, w, mat, up, bow=0.0, tip=None, n=3, quill=GOLD, flat=.2):     # a feather from a to b, bent along up; tip: its end in another colour
    from mathutils import Vector as V
    a, b, u = V(a), V(b), V(up).normalized(); p = lambda t: a + (b - a) * t + u * bow * sin(pi * t)
    k.leaf("feather", [p(i / n) for i in range(n + 1)], w, mat, tuple(u), (.45, .95, 1, .72, .06), flat, quill, .11)
    if tip: k.leaf("tip", [p(.62), p(.82), p(1.03)], w * .8, tip, tuple(u), (.5, .85, .04), flat * 1.7, detail=True)


# ---- head
k.piece("crest")
k.plate("diadem", (0, 0, 0), 4.3, 4.3, -100, 100, lambda u: 7.2 + 1.5 * peak(u, .3), lambda u: 6.3 - 1.6 * peak(u, .2), GOLD, lambda u, v: .3 + .4 * peak(u, .3), 14, 1, None, engrave=[(scroll(.5 + s * .22, .5, .2, 0, s, .25), .1) for s in (1, -1)], em=GOLD, box=.36)
k.gem((0, 6.9, 5.05), 1.0, STONE, long=1.4, setting=GOLD)
for s in (1, -1):
    for i in range(4): feather((s * (1.0 + i * .7), 7.3, 4.75 - i * .25), (s * (2.0 + i * 1.75), 13.2 - i * 1.35, 3.9 - i * .9), .85, (GOLD, JADE, GOLD, DARK)[i], (0, .1, 1), .5, None if i % 2 == 0 else PALE)
    k.tube("flare", [(s * .8, 5.7, 5.0), (s * 2.2, 5.9, 4.9), (s * 3.3, 5.3, 4.6)], [.34, .28, .04], GOLD, 5, sub=2)
k.piece("helm")
k.skull(HAIR, lift=.45, a=94)
for i in range(9):                                                               # the long hair; every lock ends in a feather
    a = math.radians(104 + i * 19); q = max(abs(sin(a)), abs(cos(a))); x, z = sin(a) / q * 4.3, cos(a) / q * 4.3; low = -8.6 + 4.6 * abs(i - 4) / 4 + (i % 2) * 1.5; n = (sin(a), 0, cos(a)); e = (x * 1.2, low, z * 1.35 - 1.5)
    k.leaf("lock", [(x * .9, 7.6, z * .9), (x * 1.13, 3.6, z * 1.14 - .3), (x * 1.06, -1.0, z * 1.2 - .9), e], 1.25, HAIR, n, (.5, 1, .9, .55), .28)
    k.ring("bead", e, .75, .2, GOLD, 6, 4, "y"); feather(e, (e[0] * 1.12, low - 4.4, e[2] - .9), 1.05, DARK if i % 2 else JADE, n, .3, PALE)
for i in range(5): feather(((i - 2) * .8, 8.3, 3.0 - i % 2), ((i - 2) * 2.0, 11.6 + (i == 2) * 1.6 - abs(i - 2) * .6, -4.0), .95, JADE if i % 2 else DARK, (0, 1, .6), .6, PALE)
for s in (1, -1):                                                                # the feather marks under the eyes
    for i in range(2): k.leaf("mark", [(s * (1.5 + i * 1.1), 2.75, 4.07), (s * (1.75 + i * 1.15), 2.0, 4.1), (s * (2.1 + i * 1.2), 1.0 + i * .2, 4.07)], .3, MARK, (0, 0, 1), (.4, 1, .05), .15)
k.piece("ears")
for s in (1, -1):
    k.gem((s * 4.45, 4.6, .4), .75, STONE, (s, 0, 0), setting=GOLD)
    for i in range(5): feather((s * 4.4, 5.2 - i * .7, .2), (s * (6.6 - abs(i - 1.5) * .25), 9.4 - i * 2.5, -6.6 + i * .55), 1.0, (DARK, JADE, DARK, JADE, PALE)[i], (s, .15, 0), .5, PALE if i % 2 == 0 else None)
    for i in range(2): k.tube("earring", [(s * 4.6, 3.8 - i * 1.0, .4), (s * 4.75, 3.3 - i * 1.0, .4), (s * 4.6, 2.7 - i * 1.0, .4)], [.12, .34, .05], GOLD, 5, sub=1)
# ---- body
k.piece("chest")
bust = lambda u, v: .3 + .7 * math.exp(-((abs(u - .5) * 2 - .45) / .32) ** 2) * sin(pi * min(1, v + .05))
k.plate("breast", (0, 0, 0), 4.05, 2.05, -84, 84, -.2, lambda u: -8.0 - 1.4 * peak(u, .7), DOWN, bust, 14, 5, GOLD, .24)
k.plate("back", (0, 0, 0), 4.05, 2.05, 96, 264, -.2, lambda u: -9.4 - .8 * peak(u, .7), DOWN, lambda u, v: .3 + .2 * peak(u, .5), 8, 3, GOLD, .22)
for s in (1, -1):                                                                # golden wings under the breast, meeting at a stone
    for i in range(4): feather((s * .5, -7.6 + i * .35, 2.95), (s * (4.5 - i * .25), -8.4 + i * 1.15, 2.1 - i * .05), .5, GOLD, (0, .2, 1), .75, None, 3, GOLD, .25)
k.gem((0, -7.6, 3.4), .8, STONE, long=1.3, setting=GOLD)
for i in range(18):                                                              # a ruff of pale and dark feathers under the collar
    a = math.radians(i * 20 + 10); x, z = 4.0 * math.copysign(abs(sin(a)) ** .7, sin(a)), 2.2 * math.copysign(abs(cos(a)) ** .7, cos(a)); ln = 3.0 + 1.0 * abs(cos(a))
    feather((x, .3, z), (x * 1.33, .1 - ln, z * 1.5 + math.copysign(.4, z)), .85, PALE if i % 2 else JADE, (sin(a), .35, cos(a)), .35, None, 2)
for j, (y0, y1, r) in enumerate(((1.0, -.6, .75), (-.3, -2.3, 1.05))):             # the great collar in two rows
    k.plate("collar", (0, 0, 0), 4.1, 2.3, 0, 360, y0, lambda u, y1=y1: y1 - .9 * max(0, cos(u * 2 * pi)) ** 2 + .8 * abs(sin(u * 2 * pi)), GOLD, lambda u, v, r=r: r - .35 + .55 * v, 16, 1, None, engrave=[(scroll((i + .5) / 14, .5, .3, pi * i, 1, .1), .1) for i in range(14)], em=GOLD, box=.8)
for i in range(7):
    a = math.radians(-66 + i * 22); x, z = 5.0 * math.copysign(abs(sin(a)) ** .8, a), 3.4 * cos(a) ** .8 + .5; y = -2.1 - .8 * cos(a) ** 2
    k.tube("drop", [(x, y + .3, z), (x, y - .7, z + .15), (x, y - 1.7 - .5 * cos(a), z + .1)], [.14, .44, .05], GOLD, 5, sub=1); k.gem((x, y - .5, z + .45), .28, STONE)
k.gem((0, -1.6, 3.95), .95, STONE, setting=GOLD)
k.piece("belt")
k.plate("belt", (0, 0, 0), 4.1, 2.1, 0, 360, -9.7, -11.2, GOLD, lambda u, v: .5 + .15 * sin(pi * v), 14, 1, GOLD, .2, engrave=[(scroll((i + .5) / 14, .5, .32, pi * i, 1, .1), .1) for i in range(14)])
k.gem((0, -10.4, 3.1), 1.0, STONE, setting=GOLD)
for s in (1, -1): k.tube("swirl", [(s * (1.1 + cos(t * 1.1) * (1.4 - t * .2) + .9), -10.4 + sin(t * 1.1) * (1.4 - t * .2), 3.0 - t * .03) for t in range(7)], [.36, .34, .32, .28, .24, .2, .05], GOLD, 5, sub=1)
def drape(u, v): x = (u - .5) * 2; return (x * (1.7 - .3 * v), -11.2 - 8.0 * v - 1.6 * v * (1 - abs(x)), 2.95 + .22 * cos(x * 7) * (.3 + v) + .35 * v)
k.shell("drape", drape, 6, 3, CLOTH, .15)
for ln in ([drape(i / 12, 1) for i in range(13)], [drape(0, j / 8) for j in range(9)], [drape(1, j / 8) for j in range(9)]): k.tube("hem", ln, .17, GOLD, 5, True, sub=1)
for i in range(2): k.tube("wind", [drape(.5 + cos(t * .8) * (.3 - t * .025), .55 + i * .2 + sin(t * .8) * (.09 - t * .007)) for t in range(10)], .1, JADE, 4, True, sub=2)
for i in range(15):                                                              # the skirt of long feathers, longest behind
    a = math.radians(48 + i * 18.9); x, z = 4.4 * math.copysign(abs(sin(a)) ** .7, sin(a)), 2.5 * math.copysign(abs(cos(a)) ** .7, cos(a)); ln = 6.0 + 5.4 * max(0, -cos(a)) + (i % 2) * 1.5
    feather((x, -10.8, z), (x * (1.3 + .12 * (i % 2)), -10.8 - ln, z * 1.45 - .8 * max(0, -cos(a))), 1.35, DARK if i % 2 else JADE, (sin(a), .2, cos(a)), .5, PALE)
# ---- the left arm (x -1..3, y 2..-10)
arm = (1, 0, 0)
k.piece("pauldron_l")
def cap(u, v): a = math.radians(-25 + 230 * u); r = .12 + 2.75 * sin(v * pi / 2); return (1 + sin(a) * r * 1.02 + .3 * v, 3.4 - 2.4 * v ** 2.4, cos(a) * r)
k.shell("cap", cap, 9, 3, GOLD, .3)
for i in range(6): k.tube("engraving", [cap(.1 + i * .16 + .05 * cos(t * .9) * (1 - t * .1), .62 + .22 * sin(t * .9) * (1 - t * .1)) for t in range(9)], .11, GOLD, 4, True, sub=1)
k.gem((2.9, 2.7, 0), .8, STONE, (.8, .6, 0), setting=GOLD)
for r, (n, ln, y, m) in enumerate(((7, 6.4, 1.6, DARK), (6, 4.6, .9, JADE), (5, 3.0, .5, PALE))):       # a wing's shoulder in three rows
    for i in range(n):
        t = i / (n - 1); a = math.radians(66 - 118 * t); z = -2.0 + 4.0 * t
        feather((2.7, y, z * .8), (3.0 + cos(a) * ln * .95 + r * .15, y + sin(a) * ln * .95, z * 1.5 - 1.3), .95, m, (.25, 0, 1) if 0 else (-sin(a) * .3, .2, 1), .3, PALE if r == 0 else None, 3 if r == 0 else 2)
k.plate("arm", arm, 2.05, 2.05, 0, 360, .4, -3.4, DOWN, lambda u, v: .22, 9, 2, GOLD, .18)
k.piece("vambrace_l")
k.plate("bracer", arm, 2.05, 2.05, 0, 360, -3.4, -8.6, DOWN, lambda u, v: .28, 10, 2, None)
for y, r in ((-3.7, 2.62), (-4.5, 2.7), (-7.8, 2.62), (-8.5, 2.55)): k.ring("bangle", (1, y, 0), r, .3, GOLD, 10, 5, "y")
k.plate("guard", arm, 2.2, 2.2, 45, 135, lambda u: -4.6 + .8 * peak(u), lambda u: -7.4 - .8 * peak(u), GOLD, lambda u, v: .5 + .25 * peak(u), 6, 2, None, engrave=[(scroll(.5, .5, .34, 0, 1, .7), .12)], em=GOLD)
k.gem((4.0, -5.9, 0), .55, STONE, (1, 0, 0), setting=GOLD)
for i in range(5): feather((3.3, -8.0 + i * .85, -1.7), (5.6 - i * .1, -5.0 + i * 1.5, -6.2 + i * .75), .9, DARK if i % 2 == 0 else JADE, (1, 0, .3), .4, PALE if i % 2 == 0 else None)
k.piece("gauntlet_l")
k.plate("hand", arm, 2.05, 2.05, 15, 165, -8.8, lambda u: -10.4 - .5 * peak(u), DOWN, lambda u, v: .3, 6, 1, GOLD, .18)
for i in range(4):
    z = -1.65 + i * 1.1
    k.tube("talon", [(2.75, -9.5, z), (3.3, -10.7, z * 1.05), (2.95, -12.0, z * 1.05), (1.9, -13.0, z)], [.4, .42, .3, .03], GOLD, 5, sub=1)
k.tube("thumb", [(.4, -9.6, 2.3), (.3, -10.8, 2.75), (.6, -12.0, 2.3)], [.4, .36, .03], GOLD, 4, sub=1)
# ---- the left leg (x -2..2, y 0..-12)
leg = (0, 0, 0)
k.piece("greave_l")
k.plate("thigh", leg, 2.05, 2.05, -62, 128, -1.0, lambda u: -4.6 - .7 * peak(u), DOWN, lambda u, v: .3 + .1 * v, 7, 2, GOLD, .2)
k.plate("shin", leg, 2.05, 2.05, 0, 360, -6.0, -10.6, DOWN, lambda u, v: .28 + .15 * sin(v * pi), 10, 2, None)
k.plate("shinplate", leg, 1.7, 2.3, -50, 50, lambda u: -6.4 + .6 * peak(u), lambda u: -9.2 - 1.0 * peak(u), GOLD, lambda u, v: .3 + .3 * peak(u, .5), 6, 2, None, engrave=[(scroll(.5, .45, .3, 0, 1, .8), .12)], em=GOLD)
k.gem((0, -5.0, 3.0), .8, STONE, setting=GOLD)
for s in (1, -1):
    for i in range(3): feather((s * .5, -5.0, 2.7), (s * (2.6 - i * .35), -3.4 - i * 1.3, 2.6), .5, GOLD, (0, 0, 1), .45, None, 2, GOLD, .3)
for y in (-9.6, -10.4): k.ring("anklet", (0, y, 0), 2.6, .27, GOLD, 10, 5, "y")
for i in range(4): feather((2.1, -10.0, -.8), (5.0 - i * .5, -5.8 - i * 1.5, -4.2 + i * .1), .8, (DARK, JADE, PALE, JADE)[i], (1, 0, .7), .35, PALE if i == 0 else None)
k.plate("foot", (0, 0, .2), 2.05, 2.2, 0, 360, -10.4, -12.0, DOWN, lambda u, v: .28 + .15 * v, 8, 1, GOLD, .16)
for i in range(3): k.tube("talon", [((i - 1) * 1.25, -10.7, 2.4), ((i - 1) * 1.7, -10.3, 4.2), ((i - 1) * 2.0, -12.0, 6.0)], [.6, .52, .04], GOLD, 5, sub=2)
k.tube("spur", [(0, -10.8, -2.3), (0, -10.6, -3.8), (0, -12.0, -4.9)], [.55, .42, .04], GOLD, 5, sub=1)
# ---- Fujin's ring of three winds, and the one feather the wind repeats fourteen times
k.piece("backdrop")
k.ring("ring", (0, 0, 0), 5.0, .42, GOLD, 18, 6)
for i in range(3):
    b = i * 2 * pi / 3; k.tube("tomoe", [(cos(b + t * .42) * (3.3 - t * .06), sin(b + t * .42) * (3.3 - t * .06), 0) for t in range(5)], [1.15, .95, .7, .42, .05], STONE if i == 0 else JADE, 6, sub=1, flat=.5); k.ring("eye", (cos(b) * 3.3, sin(b) * 3.3, .2), .8, .2, GOLD, 8, 4)
k.piece("feather")
p = [(0, -1, 0), (0, 4, -.5), (0, 10, -.8), (.4, 16, -.4), (1.0, 21, .6)]
k.leaf("vane", p, 2.5, DARK, (0, 0, 1), (.35, .95, 1, .8, .05), .12, GOLD, .22); k.leaf("inlay", [(.1, 10.5, -.75), (.4, 16, -.4), (.95, 20.4, .5)], 1.5, PALE, (0, 0, 1), (.2, .9, .05), .3, detail=True)
k.leaf("covert", [(0, 0, 0), (0, 3.4, .1), (0, 7.2, -.4)], 1.7, JADE, (0, 0, 1), (.5, 1, .06), .3, GOLD); k.tube("quill", [(0, -3, 0), (0, 0, 0), (0, 2, 0)], [.14, .42, .3], GOLD, 5, sub=1); k.gem((0, .6, .5), .5, STONE); k.gem((0, .6, -.5), .5, STONE, (0, 0, -1))
K.finish(k, "focalor", "b", sys.argv[1], *((512, 1024) if draft else (768, 1536)), budget=5000)
