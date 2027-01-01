"""Amon's Djinn Equip, modelled in Blender: python armour_amon.py <out dir> [draft].
From Magi: white cloth over back and arms, a third eye on the brow, gold jewellery, long hair, curled ram horns, fire. Here: charred plate with embers in its cracks under that white cloth, a sun behind the back."""
import math, os, sys
sys.dont_write_bytecode = True
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import armour_kit as K
from armour_kit import scroll

draft = len(sys.argv) > 2
K.start(6 if draft else 8); K.FALL = .4; K.PLAIN = True
k = K.Kit()
CHAR = K.metal("char", (74, 58, 58), .36, (214, 168, 126), .85, dark=.08, bump=.45)
RED = K.metal("red", (178, 36, 20), .28, (255, 186, 110), .8, dark=.07, bump=.3)
GOLD = K.metal("gold", (222, 160, 58), .2, (255, 246, 200), 1.0, dark=.07)
HORN = K.metal("horn", (206, 150, 96), .45, (255, 226, 170), .1, ribs=1.3, dark=.24, bump=.4)
HAIR = K.metal("hair", (196, 74, 24), .5, (255, 196, 90), .15, ribs=3.2, dark=.2, bump=.3)
CLOTH = K.metal("cloth", (232, 224, 208), .85, (255, 255, 255), 0.0, dark=.4, bump=.12, clean=True)
CLAW = K.metal("claw", (48, 36, 38), .25, (255, 170, 90), .6, dark=.2)
EMBER = K.light("ember", (255, 96, 16), 1.6, (255, 128, 30))
FIRE = K.light("fire", (255, 160, 30), 1.7, (255, 190, 60))
EYE = K.light("eye", (255, 190, 50), 2.2, (255, 216, 110))
sin, cos, pi = math.sin, math.cos, math.pi
peak = lambda u, w=1.0: max(0.0, 1 - abs(u - .5) * 2 / w)


def cracks(seed, n=4):                                                           # embers in the split plate: short lightning-shaped lines
    out = []
    for i in range(n):
        h = lambda q: (math.sin(seed * 12.9 + i * 7.7 + q * 3.1) * 43758.5) % 1
        u, v = .15 + .7 * ((i + h(1) * .7) / n), .15 + .3 * h(2); ln = [(u, v)]
        for j in range(4): u += (h(3 + j) - .5) * .16; v += .1 + .1 * h(8 + j); ln.append((u, min(v, .95)))
        out.append((ln, .1))
    return out


def tongue(a, b, w, mat, sway=.5, up=(0, 0, 1), flat=.28, sub=1, detail=False):                 # one tongue of flame from a to b, leaning on its way
    d = [b[i] - a[i] for i in range(3)]; side = (-d[1], d[0], 0); n = math.hypot(*side) or 1
    p = lambda t, s: tuple(a[i] + d[i] * t + side[i] / n * s for i in range(3))
    k.leaf("flame", [a, p(.32, sway), p(.68, -sway * .5), b], w, mat, up, (.7, 1, .6, .03), flat, sub=sub, detail=detail)


# ---- head
k.piece("crest")
k.plate("diadem", (0, 0, 0), 4.3, 4.3, -104, 104, lambda u: 7.4 + 1.2 * peak(u, .4), lambda u: 6.2 - 1.3 * peak(u, .3) ** 1.4, GOLD, lambda u, v: .3 + .45 * peak(u, .4), 14, 1, None, engrave=[(scroll(.5 + s * .24, .5, .2, 0, s, .25), .1) for s in (1, -1)], em=GOLD, box=.36)
k.gem((0, 6.6, 5.0), 1.15, EYE, long=.62, setting=GOLD)                          # the third eye
k.tube("slit", [(0, 7.15, 5.85), (0, 6.6, 5.95), (0, 6.05, 5.85)], [.12, .34, .12], CLAW, 4, True, sub=2)
for i in range(-3, 4):
    h = (4.6, 3.6, 2.8, 1.9)[abs(i)]
    tongue((i * 1.2, 7.7, 4.6 - abs(i) * .1), (i * 1.5, 7.7 + h, 4.3 - abs(i) * .25), .62, GOLD if i % 2 else FIRE, .3 * (-1) ** i)
k.piece("helm")
k.skull(HAIR, lift=.5, a=92)
for i in range(11):                                                              # the long hair, its ends flicked up like fire
    a = math.radians(98 + i * 16.4); q = max(abs(sin(a)), abs(cos(a))); x, z = sin(a) / q * 4.3, cos(a) / q * 4.3; low = -4.6 + 2.2 * abs(i - 5) / 5 + (i % 2) * 1.4
    k.leaf("lock", [(x * .9, 7.6, z * .9), (x * 1.13, 3.8, z * 1.14 - .3), (x * 1.08, .2, z * 1.2 - .5), (x * 1.3, low, z * 1.3 - 1.2), (x * 1.42, low + 1.0, z * 1.4 - 2.6)], 1.35, HAIR, (sin(a), 0, cos(a)), (.5, 1, 1, .7, .03), .28)
for i in range(4): tongue((0 + (i - 1.5) * 1.5, 8.2, 2.0 - i % 2 * 2.2), ((i - 1.5) * 2.0, 11.0 + i % 2, -1.6 - i % 2 * 2), .85, HAIR, .5, (1, 0, 0), .45)
for s in (1, -1):
    k.plate("cheek", (0, 0, 0), 4.25, 4.25, *((50, 108) if s > 0 else (-108, -50)), 6.4, (lambda u: 3.6 - 2.8 * math.sin(pi * u) ** 1.2) if s > 0 else (lambda u: 3.6 - 2.8 * math.sin(pi * u) ** 1.2), CHAR, lambda u, v: .3, 6, 2, GOLD, .2, box=.36, engrave=cracks(3 + s, 2), em=EMBER)
k.piece("horn_l")                                                                # a ram's horn: a full turn, outward as it goes
P, R = [], []
for i in range(10):
    t = i / 9; a = math.radians(118 + 425 * t); r = 4.5 * (1 - .6 * t); P.append((3.9 + 8.4 * t ** .85, 5.0 + sin(a) * r, .2 + cos(a) * r)); R.append(1.8 * (1 - t) ** .75 + .06)
k.tube("horn", P, R, HORN, 7, sub=2, up=(1, 0, 0))
k.tube("root", [(3.4, P[0][1] - .1, P[0][2] + .4), P[0], tuple((P[0][j] + P[1][j]) / 2 for j in range(3))], [1.8, 2.1, 1.85], GOLD, 8, sub=1, up=(1, 0, 0))
k.ring("hoop", P[5], R[5] * 1.15, .2, GOLD, 8, 4, "z")
# ---- body
k.piece("chest")
bust = lambda u, v: .35 + .8 * math.exp(-((abs(u - .5) * 2 - .45) / .3) ** 2) * sin(pi * min(1, v + .06)) + .1
k.plate("breast", (0, 0, 0), 4.05, 2.05, -84, 84, lambda u: -.2 - .8 * peak(u, .4), lambda u: -6.4 - 1.3 * peak(u, .8), CHAR, bust, 14, 5, GOLD, .26, engrave=cracks(1, 6), em=EMBER)
for i in range(3): k.plate("lame", (0, 0, 0), 4.05, 2.05, -80, 80, lambda u, i=i: -6.0 - i * 1.4 - .6 * peak(u), lambda u, i=i: -7.8 - i * 1.4 - .9 * peak(u, .7), RED if i % 2 == 0 else CHAR, lambda u, v, i=i: .36 - .07 * i + .2 * v, 8, 1, GOLD, .16)
k.plate("back", (0, 0, 0), 4.05, 2.05, 96, 264, -.2, lambda u: -9.4 - .8 * peak(u, .7), CHAR, lambda u, v: .3 + .2 * peak(u, .5), 8, 3, GOLD, .22, engrave=cracks(5, 4), em=EMBER)
k.plate("collar", (0, 0, 0), 4.1, 2.3, 0, 360, .95, lambda u: -.5 - 1.5 * max(0, cos(u * 2 * pi)) ** 2, GOLD, lambda u, v: .4 + .6 * v, 16, 1, None, engrave=[(scroll((i + .5) / 12, .5, .3, pi * i, 1, .1), .1) for i in range(12)], em=GOLD, box=.8)
k.disc("sun", (0, -4.0, 4.0), 1.9, GOLD, lambda v: .75 - .5 * v ** 2, 12, 2)     # the sun on the breast, eight rays, a burning heart
for i in range(8): a = i * pi / 4; r = 3.3 if i % 2 == 0 else 2.7; tongue((cos(a) * 1.5, -4.0 + sin(a) * 1.5, 4.2), (cos(a) * r, -4.0 + sin(a) * r, 3.85), .5, GOLD if i % 2 else RED, .12)
k.gem((0, -4.0, 4.55), 1.05, FIRE, setting=GOLD)
def sash(u, v):                                                                  # the white cloth, from the left shoulder across to the right hip
    t = v; x = 3.9 - 7.6 * t; y = -.1 - 9.3 * t; w = (u - .5) * (2.3 + .5 * t); fold = .16 * cos(u * 3 * 2 * pi); d = 3.25 - .55 * (abs(x) / 4) ** 3 + .3 * sin(pi * t)
    return (x + w * .78, y - w * .62, d + fold + .5 * sin(pi * t) * .6)
k.shell("sash", sash, 6, 5, CLOTH, .15)
for u in (0, 1): k.tube("hem", [sash(u, j / 10) for j in range(11)], .15, GOLD, 4, True, sub=1)
k.gem((3.5, -.7, 3.35), .7, EMBER, setting=GOLD)
k.piece("belt")
k.plate("belt", (0, 0, 0), 4.1, 2.1, 0, 360, -9.7, -11.3, GOLD, lambda u, v: .5 + .18 * sin(pi * v), 14, 1, GOLD, .2, engrave=[(scroll((i + .5) / 14, .5, .32, pi * i, 1, .1), .1) for i in range(14)])
k.disc("buckle", (0, -10.5, 2.75), 1.7, GOLD, lambda v: .6 - .4 * v ** 2, 10, 2)
for i in range(10): a = i * pi / 5; tongue((cos(a) * 1.4, -10.5 + sin(a) * 1.4, 2.9), (cos(a) * 2.5, -10.5 + sin(a) * 2.5, 2.8), .35, GOLD, .08, sub=1)
k.gem((0, -10.5, 3.25), .8, EMBER, setting=GOLD)
def skirt(a0, a1, y1, d):                                                        # long white panels, open in front over a red one
    def f(u, v):
        a = math.radians(a0 + (a1 - a0) * u); o = .45 + v * d + .2 * cos(u * 5 * 2 * pi) * (.25 + v)
        return ((4.1 + o) * math.copysign(abs(sin(a)) ** .62, sin(a)), -11.1 + (y1 + 11.1) * v - .8 * v * sin(u * pi), (2.15 + o) * math.copysign(abs(cos(a)) ** .62, cos(a)))
    return f
for a0, a1, y1, d in ((24, 88, -18.4, .5), (92, 178, -21.0, .9)):
    for s in (1, -1):
        f = skirt(a0 * s, a1 * s, y1, d) if s > 0 else skirt(-a1, -a0, y1, d); k.shell("panel", f, 7, 3, CLOTH, 0)
        k.tube("hem", [f(i / 16, 1) for i in range(17)], .2, GOLD, 5, True, sub=1); k.tube("weave", [f(i / 24, .88 + .03 * (-1) ** i) for i in range(25)], .1, RED, 4, True, sub=1)
        for u in (0, 1): k.tube("hem", [f(u, j / 6) for j in range(7)], .13, GOLD, 4, True, sub=1)
def front(u, v): x = (u - .5) * 2; return (x * (1.75 - .5 * v), -11.4 - 8.2 * v - 1.3 * v * (1 - abs(x)), 3.0 + .2 * cos(x * 6) * (.3 + v) + .3 * v)
k.shell("front", front, 6, 3, RED, .15)
for ln in ([front(i / 12, 1) for i in range(13)], [front(0, j / 8) for j in range(9)], [front(1, j / 8) for j in range(9)]): k.tube("hem", ln, .17, GOLD, 5, True, sub=1)
for i in range(3): tongue((0, -14.0 - i * 2.0, 3.3 + i * .08), (0, -12.2 - i * 2.0, 3.35 + i * .08), .5, GOLD, .25, flat=.12)
# ---- the left arm (x -1..3, y 2..-10)
arm = (1, 0, 0)
k.piece("pauldron_l")
def cap(u, v): a = math.radians(-25 + 230 * u); r = .12 + 2.75 * sin(v * pi / 2); return (1 + sin(a) * r * 1.02 + .35 * v, 3.5 - 2.2 * v ** 2.4, cos(a) * r)
k.shell("cap", cap, 9, 3, CHAR, .3); k.tube("rim", [cap(i / 20, 1) for i in range(21)], .26, GOLD, 6, True, sub=1)
for i in range(2): k.plate("lame", arm, 2.05, 2.05, -10 - 2 * i, 190 + 2 * i, 1.4 - i * 1.7, lambda u, i=i: -.9 - i * 1.7 - .9 * abs(sin(u * 3 * pi)), (RED, CHAR)[i], lambda u, v, i=i: .55 + (.9 - .3 * i) * v ** 1.5, 9, 2, GOLD, .22, engrave=cracks(9, 5) if i else None, em=EMBER)
for i, (z, h, m) in enumerate(((-2.1, 3.0, RED), (-1.0, 4.6, GOLD), (.2, 5.6, FIRE), (1.3, 4.2, GOLD), (2.2, 2.6, RED))): tongue((2.6, 1.8, z), (5.2 - abs(z) * .3, 2.0 + h, z * 1.35), .85, m, .55, (0, 0, 1) if 0 else (1, .6, 0), .35)
k.gem((3.75, 1.0, .2), .75, EMBER, (1, .25, 0), setting=GOLD)
def sleeve(u, v):                                                                # the white cloth over the upper arm, open in front
    a = math.radians(62 + 158 * u); o = .5 + 1.5 * v + .22 * cos(u * 5 * 2 * pi) * (.3 + v); return (1 + (2.05 + o) * sin(a), -1.6 - 4.6 * v - .8 * sin(u * pi) * v, (2.05 + o) * cos(a))
k.shell("sleeve", sleeve, 8, 2, CLOTH, 0); k.tube("hem", [sleeve(i / 16, 1) for i in range(17)], .2, GOLD, 5, True, sub=1)
k.piece("vambrace_l")
k.plate("bracer", arm, 2.05, 2.05, 0, 360, -4.0, -8.5, CHAR, lambda u, v: .5 - .22 * v, 10, 2, None, engrave=cracks(12, 6), em=EMBER)
for y, r in ((-3.9, 2.75), (-6.0, 2.62), (-8.3, 2.5)): k.ring("bangle", (1, y, 0), r, .34, GOLD, 10, 5, "y")
k.plate("guard", arm, 2.3, 2.3, 40, 140, lambda u: -4.2 + 1.6 * peak(u), lambda u: -7.0 - 1.2 * peak(u), RED, lambda u, v: .6 + .2 * peak(u), 6, 2, GOLD, .22)
k.gem((4.2, -5.4, 0), .62, FIRE, (1, 0, 0), 1.3, GOLD)
for i in range(3): tongue((3.4, -7.4 + i * 1.3, -1.9), (4.6 + i * .3, -4.6 + i * 1.5, -4.6), .6, (RED, GOLD, FIRE)[i], .4, (1, 0, .4), .35)
k.piece("gauntlet_l")
k.plate("hand", arm, 2.05, 2.05, 12, 168, -8.7, lambda u: -10.5 - .5 * peak(u), CHAR, lambda u, v: .34, 6, 1, GOLD, .18, engrave=cracks(17, 3), em=EMBER)
for i in range(4):
    z = -1.65 + i * 1.1
    k.tube("claw", [(2.75, -9.5, z), (3.25, -10.6, z * 1.05), (2.9, -11.8, z * 1.05), (2.05, -12.7, z)], [.42, .44, .3, .03], CLAW, 4, sub=1); k.gem((3.35, -10.1, z), .34, EMBER, (1, .2, 0))
k.tube("thumb", [(.4, -9.6, 2.3), (.3, -10.8, 2.75), (.6, -11.9, 2.3)], [.42, .38, .03], CLAW, 4, sub=1)
# ---- the left leg (x -2..2, y 0..-12)
leg = (0, 0, 0)
k.piece("greave_l")
k.plate("thigh", leg, 2.05, 2.05, -62, 128, -1.0, lambda u: -4.3 - .7 * peak(u), CHAR, lambda u, v: .3 + .1 * v, 7, 2, GOLD, .2, engrave=cracks(21, 3), em=EMBER)
k.plate("shin", leg, 2.05, 2.05, 0, 360, -6.2, -10.8, CHAR, lambda u, v: .3 + .2 * sin(v * pi), 10, 2, None, engrave=cracks(23, 6), em=EMBER)
k.plate("shinplate", leg, 1.7, 2.3, -58, 58, lambda u: -6.0 + .4 * peak(u), lambda u: -9.8 - .7 * peak(u), RED, lambda u, v: .35 + .3 * peak(u, .5) * (1 - v), 8, 3, GOLD, .2)
for i in (-1, 0, 1): tongue((i * .55, -9.6, 3.1), (i * 1.0, -7.4 + (i == 0) * .9, 3.2), .4, GOLD, .15, flat=.2)
k.disc("knee", (0, -4.9, 2.7), 1.65, GOLD, lambda v: .8 - .5 * v ** 2, 10, 2); k.gem((0, -4.9, 3.4), .65, FIRE, setting=GOLD)
for i in range(5): a = math.radians(20 + i * 35); tongue((cos(a) * 1.4, -4.9 + sin(a) * 1.4, 2.9), (cos(a) * 2.5, -4.9 + sin(a) * (2.7 if i == 2 else 2.3), 3.0), .42, GOLD if i % 2 else RED, .12)
for y in (-9.9, -10.7): k.ring("anklet", (0, y, 0), 2.62, .28, GOLD, 10, 5, "y")
k.plate("boot", (0, 0, .35), 2.1, 2.5, 0, 360, -10.5, -12.0, CHAR, lambda u, v: .3 + .3 * v, 10, 1, GOLD, .18)
for i in range(3): k.tube("toe", [((i - 1) * 1.25, -11.0, 2.6), ((i - 1) * 1.45, -10.9, 4.0), ((i - 1) * 1.55, -11.9, 5.2)], [.62, .55, .04], CLAW, 4, sub=1)
# ---- the white cloak in two lengths (the second swings from the first), and the sun behind the back
def cloak(w0, w1, ln, out, end): return lambda u, v: ((u - .5) * -2 * (w0 + (w1 - w0) * v), .6 - (ln + .6) * v - (end * (.5 + .5 * abs(sin(u * 4 * pi))) * v ** 6), -out * v - .38 * cos(u * 5 * 2 * pi) * (.5 + .5 * v) - .5 * (1 - (2 * u - 1) ** 2))
k.piece("cloak_a"); f = cloak(4.6, 5.2, 11, 0, 0); k.shell("cloth", f, 10, 3, CLOTH, 0)
k.tube("yoke", [f(i / 10, 0) for i in range(11)], .42, GOLD, 5, sub=1)
for u in (0, 1): k.tube("hem", [f(u, j / 8) for j in range(9)], .16, GOLD, 4, True, sub=1); k.gem(tuple(a + b for a, b in zip(f(u, 0), (0, -.1, -.3))), .8, EMBER, (0, 0, -1), setting=GOLD)
def low(u, v): a = f(u, 1); x = 1 + .16 * v; return (a[0] * x, -11.6 * v - 1.5 * abs(sin(u * 4 * pi)) * v ** 6, a[2] - .3 * v * cos(u * 5 * 2 * pi))
k.piece("cloak_b"); k.shell("cloth", low, 10, 4, CLOTH, 0); k.tube("hem", [low(i / 32, 1) for i in range(33)], .24, GOLD, 5, True, sub=1)
for q, h in ((.8, 1), (.7, .6)): k.tube("weave", [tuple(a + b for a, b in zip(low(i / 40, q + .035 * h * (-1) ** i), (0, 0, -.04))) for i in range(41)], .13, RED if h == 1 else GOLD, 4, True, sub=1)
for u in (0, 1): k.tube("hem", [low(u, j / 8) for j in range(9)], .16, GOLD, 4, True, sub=1)
k.piece("backdrop")
k.ring("sunring", (0, 0, 0), 9.4, .8, GOLD, 24, 5); k.ring("inner", (0, 0, 0), 8.0, .4, EMBER, 24, 4)
for i in range(12):
    a = i * pi / 6; c, q = cos(a), sin(a); big = i % 2 == 0; r = 17.2 if big else 14.2
    tongue((c * 9.6, q * 9.6, 0), (c * r, q * r, 0), 1.75 if big else 1.3, RED if big else GOLD, .9 if big else .5, flat=.42)
    tongue((c * 9.8, q * 9.8, .1), (c * (r - 2.4), q * (r - 2.4), .1), 1.0 if big else .7, FIRE if big else EMBER, .55, flat=.75, detail=True)
    k.gem((c * 9.4, q * 9.4, .55), .62, EMBER) if big else k.tube("spoke", [(c * 8.0, q * 8.0, 0), (c * 9.4, q * 9.4, 0)], .35, GOLD, 4, sub=1)
K.finish(k, "amon", "b", sys.argv[1], *((256, 1024) if draft else (384, 1536)), budget=5000)
