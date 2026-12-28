"""Zepar's Djinn Equip, modelled in Blender: python armour_zepar.py <out dir> [draft].
From Magi (docs/sinbad_boss_lore.md): an imp with dragon wings, hooves, two pairs of horns, a furry tail, a big belly, a third eye and a mischievous grin; sound magic, so gongs, bells and trumpets."""
import math, os, sys
sys.dont_write_bytecode = True
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import armour_kit as K
from armour_kit import scroll

draft = len(sys.argv) > 2
K.start(6 if draft else 8); K.FALL = .4; K.PLAIN = True
k = K.Kit()
WINE = K.metal("wine", (150, 26, 42), .26, (255, 170, 150), .8, dark=.06, bump=.3)
NIGHT = K.metal("night", (66, 26, 44), .32, (214, 120, 120), .8, dark=.08, bump=.3)
GOLD = K.metal("gold", (220, 160, 62), .2, (255, 246, 204), 1.0, dark=.07)
BRONZE = K.metal("bronze", (176, 116, 50), .28, (255, 226, 160), 1.0, dark=.08, bump=.4)
BONE = K.metal("bone", (222, 200, 164), .45, (255, 250, 230), .05, ribs=1.0, dark=.18, bump=.4)
FUR = K.metal("fur", (84, 42, 50), .8, (196, 128, 112), .0, ribs=3.4, dark=.2, bump=.4)
HIDE = K.metal("hide", (140, 26, 44), .55, (240, 130, 120), .1, dark=.16, bump=.35)
RUBY = K.light("ruby", (255, 50, 70), 1.7, (255, 96, 110))
sin, cos, pi = math.sin, math.cos, math.pi
peak = lambda u, w=1.0: max(0.0, 1 - abs(u - .5) * 2 / w)


def tuft(a, b, w, up, bow=.4, flat=.28): m = tuple((p + q) / 2 + u * bow for p, q, u in zip(a, b, up)); k.leaf("tuft", [a, m, b], w, FUR, up, (.7, 1, .03), flat)


def bell(at, r, axis=(0, -1, 0), mat=GOLD):                                      # a little bell hanging along axis
    p = lambda t: tuple(at[i] + axis[i] * t * r for i in range(3)); k.tube("bell", [p(0), p(.5), p(1.5), p(2.0)], [r * .35, r * .8, r, r * 1.25], mat, 5, sub=1); k.gem(p(2.0), r * .42, RUBY, axis)


def gong(c, r, back=False, n=16):                                                # a gong with raised rings and a boss that shines
    s = -1 if back else 1
    k.disc("gong", c, r, BRONZE, lambda v: .75 * max(0, 1 - (v / .67) ** 2) + .2, n, 3, back)
    k.ring("rim", (c[0], c[1], c[2] + s * .2), r, r * .075, GOLD, n, 4)
    for q in (.45, .62, .8): k.ring("groove", (c[0], c[1], c[2] + s * (.2 + .75 * max(0, 1 - (q / .67) ** 2))), r * q, r * .03, GOLD, n * 2, 4, detail=True)
    for i in range(12): a = i * pi / 6; k.gem((c[0] + cos(a) * r * .9, c[1] + sin(a) * r * .9, c[2] + s * .3), r * .04, GOLD, (0, 0, s))
    k.gem((c[0], c[1], c[2] + s * 1.0), r * .26, RUBY, (0, 0, s), setting=GOLD)


# ---- head
k.piece("crest")
k.plate("diadem", (0, 0, 0), 4.3, 4.3, -104, 104, lambda u: 7.4 + 1.0 * peak(u, .5), lambda u: 6.2 - 1.0 * peak(u, .3), WINE, lambda u, v: .3 + .4 * peak(u, .4), 14, 1, GOLD, .24, box=.36)
k.disc("halfgong", (0, 7.6, 4.75), 2.3, GOLD, lambda v: .5 - .3 * v + .15 * sin(v * 9), 14, 3); k.ring("rim", (0, 7.6, 4.8), 2.3, .22, GOLD, 14, 5)
k.gem((0, 7.5, 5.25), 1.15, RUBY, long=.6, setting=GOLD)                         # the third eye
k.tube("slit", [(0, 8.1, 6.0), (0, 7.5, 6.12), (0, 6.9, 6.0)], [.12, .34, .12], NIGHT, 4, True, sub=2)
for i in range(7): a = math.radians(i * 30); r = 4.3 if i % 2 else 3.6; k.tube("ray", [(cos(a) * 2.2, 7.6 + sin(a) * 2.2, 4.75), (cos(a) * r, 7.6 + sin(a) * r, 4.5)], [.4, .05], BONE if i % 2 else GOLD, 5, sub=1)
for s in (1, -1): bell((s * 3.7, 6.2, 4.6), .42)
k.piece("helm")
k.skull(FUR, lift=.5, a=96)
for r, (n, y, ln) in enumerate(((8, 6.6, 7.6), (7, 8.0, 5.2))):                  # a mane
    for i in range(n):
        a = math.radians(100 + 160 * i / (n - 1)); q = max(abs(sin(a)), abs(cos(a))); x, z = sin(a) / q * 4.2, cos(a) / q * 4.2
        tuft((x, y, z), (x * (1.35 + .1 * (i % 2)), y - ln - (i % 2) * .8, z * 1.45 - .6), 1.4, (sin(a), .1, cos(a)), .8)
for i in range(5): tuft(((i - 2) * 1.1, 8.3, 2.6 - i % 2 * 1.4), ((i - 2) * 1.7, 10.6 + i % 2 * .7, -2.6), 1.15, (0, 1, .4), .6)
def jaw(u, v): a = math.radians(-76 + 152 * u); q = max(abs(sin(a)), abs(cos(a))); d = 4.35 + .35 * v; return (sin(a) / q * d, 1.6 - 1.0 * peak(u) + 2.6 * abs(u - .5) * 2 * (1 - v) * .9 - 2.2 * v, cos(a) / q * d)
k.shell("jaw", jaw, 12, 2, WINE, .3); k.tube("rim", [jaw(i / 24, 0) for i in range(25)], .24, GOLD, 5, True, sub=1); k.tube("rim", [jaw(i / 24, 1) for i in range(25)], .2, GOLD, 5, True, sub=1)
for i in range(8):                                                               # the grin: fangs along the jaw
    u = .22 + .56 * i / 7; p, big = jaw(u, .12), i in (1, 6); k.tube("fang", [(p[0], p[1] - .2, p[2] + .25), (p[0] * 1.01, p[1] + (1.5 if big else .8), p[2] + .3)], [.36 if big else .3, .04], BONE, 4, sub=1)
k.piece("horn_l")                                                                # two pairs: a great one that rises, a small one that curls round the cheek
k.tube("horn", [(3.4, 7.4, .2), (6.0, 8.6, -.2), (8.8, 11.0, -.6), (9.6, 14.6, -.2), (8.2, 18.0, .8), (6.4, 20.0, 1.6)], [1.4, 1.3, 1.1, .85, .5, .05], BONE, 7, sub=2)
for p, r in (((5.0, 8.1, 0), 1.45), ((8.2, 10.4, -.55), 1.25)): k.tube("hoop", [(p[0] - .35, p[1] - .2, p[2]), (p[0] + .35, p[1] + .25, p[2] - .05)], [r, r], GOLD, 8, sub=1)
k.tube("small", [(4.0, 5.0, -.4), (6.4, 5.0, -1.4), (7.6, 3.2, -1.0), (7.2, 1.2, .8), (6.2, 1.0, 2.6), (5.8, 2.2, 3.8)], [.95, .9, .75, .55, .35, .04], BONE, 5, sub=2); k.tube("hoop", [(4.2, 5.0, -.45), (4.9, 5.05, -.75)], [1.1, 1.05], GOLD, 7, sub=1)
bell((7.7, 2.4, -.6), .5)
# ---- body
k.piece("chest")
k.plate("breast", (0, 0, 0), 4.05, 2.05, -84, 84, -.2, lambda u: -5.4 - .4 * peak(u), WINE, lambda u, v: .35 + .7 * math.exp(-((abs(u - .5) * 2 - .45) / .32) ** 2) * sin(pi * min(1, v + .06)), 14, 4, GOLD, .26, engrave=[(scroll(.5 + s * .22, .5, .22, 0, s, .5), .12) for s in (1, -1)], em=GOLD)
k.plate("belly", (0, 0, 0), 4.05, 2.05, -88, 88, -4.6, -10.4, NIGHT, lambda u, v: .35 + 1.5 * sin(pi * min(1, v * .9 + .08)) * peak(u, 1.1) ** .5, 12, 4, GOLD, .24)       # the big belly
gong((0, -7.4, 3.75), 2.75, n=14)
k.plate("back", (0, 0, 0), 4.05, 2.05, 96, 264, -.2, -10.2, WINE, lambda u, v: .3 + .2 * peak(u, .5), 8, 3, GOLD, .22)
k.plate("collar", (0, 0, 0), 4.1, 2.3, 0, 360, .95, lambda u: -.6 - 1.1 * max(0, cos(u * 2 * pi)) ** 2, GOLD, lambda u, v: .4 + .6 * v, 16, 1, None, engrave=[(scroll((i + .5) / 12, .5, .3, pi * i, 1, .1), .1) for i in range(12)], em=GOLD, box=.8)
for i in range(7): a = math.radians(-63 + i * 21); bell((4.9 * math.copysign(abs(sin(a)) ** .8, a), -1.4 - .8 * cos(a) ** 2, 3.0 * cos(a) ** .8 + .8), .5 if i != 3 else .75)
for i in range(9): a = math.radians(96 + i * 21); tuft((3.7 * math.copysign(abs(sin(a)) ** .7, sin(a)), .8, -2.0 * abs(cos(a)) ** .7), (5.3 * math.copysign(abs(sin(a)) ** .7, sin(a)), -2.4 - i % 2, -4.0 * abs(cos(a)) ** .7 - .4), 1.1, (sin(a), .5, cos(a)))
k.piece("belt")
k.plate("belt", (0, 0, 0), 4.1, 2.1, 0, 360, -9.8, -11.4, GOLD, lambda u, v: .55 + .2 * sin(pi * v), 14, 1, GOLD, .22, engrave=[(scroll((i + .5) / 14, .5, .32, pi * i, 1, .1), .1) for i in range(14)])
for i in range(6): a = math.radians(30 + i * 60); bell((5.0 * math.copysign(abs(sin(a)) ** .7, sin(a)), -11.3, 3.0 * math.copysign(abs(cos(a)) ** .7, cos(a))), .48)
def cloth(front):
    s = 1 if front else -1
    def f(u, v): x = (u - .5) * 2; return (s * x * (2.2 - .3 * v), -11.3 - 8.0 * v - 1.4 * v * (1 - abs(x)), s * (2.9 + .25 * cos(x * 7) * (.3 + v) + .4 * v))
    return f
for fr in (True, False):
    f = cloth(fr); k.shell("cloth", f, 6, 4, WINE, .15)
    for ln in ([f(i / 12, 1) for i in range(13)], [f(0, j / 8) for j in range(9)], [f(1, j / 8) for j in range(9)]): k.tube("hem", ln, .2, GOLD, 5, True, sub=1)
    for q in range(3): k.tube("wave", [f(.5 + .16 * (q + 1) * cos(t / 12 * 2 * pi), .5 + .085 * (q + 1) * sin(t / 12 * 2 * pi)) for t in range(13)], .13, GOLD, 4, True, sub=1, cap=False)   # rings of sound
    bell(tuple(a + b for a, b in zip(f(.5, 1), (0, .1, 0))), .5)
for s in (1, -1):
    for i in range(2): k.plate("tasset", (0, 0, 0), 4.2, 2.3, *((40 + i * 6, 140 - i * 6) if s > 0 else (-140 + i * 6, -40 - i * 6)), -10.9 - i * 1.9, lambda u, i=i: -13.4 - i * 2.0 - .8 * sin(pi * u), (NIGHT, WINE)[i], lambda u, v, i=i: .5 - .1 * i + (.6 + .3 * i) * v, 6, 1, GOLD, .2)
# ---- the left arm (x -1..3, y 2..-10)
arm = (1, 0, 0)
k.piece("pauldron_l")
def cap(u, v): a = math.radians(-25 + 230 * u); r = .12 + 3.0 * sin(v * pi / 2); return (1 + sin(a) * r * 1.02 + .4 * v, 3.8 - 2.4 * v ** 2.4, cos(a) * r)
k.shell("cap", cap, 9, 3, WINE, .3); k.tube("rim", [cap(i / 20, 1) for i in range(21)], .28, GOLD, 6, True, sub=1)
for i in range(2): k.plate("lame", arm, 2.05, 2.05, -10, 190, 1.2 - i * 1.6, lambda u, i=i: -1.0 - i * 1.6 - .7 * peak(u), (NIGHT, WINE)[i], lambda u, v, i=i: .6 + (.9 - .3 * i) * v ** 1.5, 8, 1, GOLD, .22)
for (x, y, z), d, r in (((2.2, 3.2, -.9), (.62, .78, -.12), 1.9), ((3.0, 2.0, 1.1), (.9, .35, .28), 1.4)):  # trumpets that blare from the shoulder
    p = lambda t: (x + d[0] * t, y + d[1] * t, z + d[2] * t); k.tube("trumpet", [p(0), p(1.6), p(3.4), p(4.4), p(4.9)], [r * .36, r * .4, r * .62, r * 1.0, r * 1.28], GOLD, 8, sub=1, cap=False)
    k.tube("throat", [p(4.85), p(3.0)], [r * 1.2, r * .3], NIGHT, 8, sub=1, cap=False); k.gem(p(3.6), r * .4, RUBY, d); k.tube("band", [p(1.4), p(1.8)], [r * .55, r * .55], WINE, 8, sub=1)
k.piece("vambrace_l")
k.plate("bracer", arm, 2.05, 2.05, 0, 360, -3.6, -8.5, WINE, lambda u, v: .55 - .25 * v, 10, 2, GOLD, .24)
k.plate("guard", arm, 2.25, 2.25, 35, 145, lambda u: -3.4 + 1.3 * peak(u), lambda u: -7.0 - 1.0 * peak(u), NIGHT, lambda u, v: .65 + .2 * peak(u), 6, 2, GOLD, .22)
for q in (1.5, 1.0): k.ring("wave", (4.15 + .25 * (1.6 - q), -5.0, 0), q, .2, GOLD, 16, 5, "x", detail=True)
k.gem((4.3, -5.0, 0), .55, RUBY, (1, 0, 0), setting=GOLD)
for i in range(3): tuft((3.0, -3.8 - i * 1.1, -1.9), (4.4, -4.8 - i * 1.3, -4.4), .95, (1, 0, -.4), .3)
bell((1, -8.0, 2.6), .45); bell((3.4, -8.0, 1.6), .45)
k.piece("gauntlet_l")
k.plate("cuff", arm, 2.05, 2.05, 0, 360, -8.4, -9.2, GOLD, lambda u, v: .5, 8, 1, GOLD, .2)
k.plate("hand", arm, 2.05, 2.05, 15, 165, -9.0, lambda u: -10.5 - .5 * peak(u), NIGHT, lambda u, v: .34, 6, 1, GOLD, .18)
for i in range(4): z = -1.65 + i * 1.1; k.tube("claw", [(2.75, -9.5, z), (3.3, -10.7, z * 1.05), (2.9, -11.9, z * 1.05), (2.0, -12.8, z)], [.44, .46, .3, .03], BONE, 4, sub=1)
k.tube("thumb", [(.4, -9.6, 2.3), (.3, -10.8, 2.75), (.6, -11.9, 2.3)], [.42, .38, .03], BONE, 5, sub=1)
# ---- the left leg (x -2..2, y 0..-12): fur, and a cloven hoof shod in gold
leg = (0, 0, 0)
k.piece("greave_l")
k.plate("under", leg, 2.05, 2.05, 0, 360, -2.4, -9.6, FUR, lambda u, v: .3 + .35 * sin(v * pi), 8, 2, None)
k.plate("thigh", leg, 2.05, 2.05, -62, 128, -1.0, lambda u: -4.2 - .6 * peak(u), WINE, lambda u, v: .45 + .15 * v, 7, 2, GOLD, .2)
for i in range(9):
    a = math.radians(i * 40 + 20); tuft((sin(a) * 2.2, -4.6 - i % 2 * .9, cos(a) * 2.2), (sin(a) * 3.7, -7.4 - i % 2 * 1.0, cos(a) * 3.7), 1.05, (sin(a), 0, cos(a)), .35)
    if i % 3: tuft((sin(a + .35) * 2.1, -7.0, cos(a + .35) * 2.1), (sin(a + .35) * 3.3, -9.9, cos(a + .35) * 3.3), 1.1, (sin(a + .35), 0, cos(a + .35)), .3)
k.disc("knee", (0, -5.0, 2.95), 1.7, GOLD, lambda v: .8 - .45 * v ** 2 + .1 * sin(v * 9), 12, 3); k.ring("rim", (0, -5.0, 3.0), 1.7, .2, GOLD, 24, 5, detail=True); k.gem((0, -5.0, 3.7), .6, RUBY, setting=GOLD)
k.ring("anklet", (0, -9.75, .1), 2.75, .34, GOLD, 10, 5, "y")
k.plate("fetlock", (0, 0, .1), 2.05, 2.15, 0, 360, -9.7, -12.0, NIGHT, lambda u, v: .3 + .3 * v, 10, 1, None)
for s in (1, -1):                                                                # the cloven front of the hoof, shod in gold
    k.tube("hoof", [(s * 1.15, -9.8, 1.6), (s * 1.25, -10.9, 2.9), (s * 1.3, -12.0, 4.1)], [.95, 1.15, 1.3], NIGHT, 6, sub=1)
    k.tube("shoe", [(s * 1.28, -11.45, 3.5), (s * 1.3, -12.02, 4.15)], [1.34, 1.42], GOLD, 6, sub=1); k.tube("spur", [(s * .9, -9.8, -2.0), (s * 1.3, -10.3, -3.3), (s * 1.4, -9.4, -4.2)], [.45, .36, .03], BONE, 4, sub=1)
# ---- dragon wings: the arm with a skin behind it, then the hand with its four fingers
def skin(a, b, sag, nv=4, nu=4):                                                # a membrane between two bones (lists of points), its free edge hollowed
    def at(q, v): i = min(int(v * (len(q) - 1)), len(q) - 2); t = v * (len(q) - 1) - i; return [q[i][j] * (1 - t) + q[i + 1][j] * t for j in range(3)]
    def f(u, v): w = v * (1 - sag * sin(pi * u)); p, r = at(a, w), at(b, w); return tuple(p[j] * (1 - u) + r[j] * u + (.35 * sin(pi * u) * v if j == 2 else 0) for j in range(3))
    k.shell("skin", f, nu, nv, HIDE, 0); k.tube("edge", [f(i / 12, 1) for i in range(13)], .16, NIGHT, 4, True, sub=1)
    for q in (.33, .66): k.tube("vein", [f(q + .05 * sin(j), j / 6) for j in range(7)], .1, NIGHT, 4, True, sub=1)
k.piece("wing_in_l")
UP, LOW = [(0, 0, 0), (4, 1.4, 0), (8, 1.5, 0), (11, 0, 0)], [(0, -1.5, 0), (2.4, -7.6, 0), (5.5, -9.4, 0), (10.6, -10.6, 0)]
k.tube("arm", UP, [1.0, .95, .85, .95], NIGHT, 7, sub=2); k.tube("cuff", [(4.6, 1.45, 0), (6.6, 1.6, 0)], [1.15, 1.1], GOLD, 7, sub=1); k.gem((5.6, 1.6, 1.05), .5, RUBY); k.tube("spike", [(11, .4, 0), (11.6, 2.6, .2), (11.0, 5.0, .4)], [.8, .55, .04], BONE, 5, sub=2)
k.shell("skin", lambda u, v: tuple((UP[min(3, int(u * 3))][j] if u * 3 >= 3 else UP[int(u * 3)][j] * (1 - u * 3 % 1) + UP[int(u * 3) + 1][j] * (u * 3 % 1)) * (1 - v) + (LOW[3][j] if u >= 1 else LOW[int(u * 3)][j] * (1 - u * 3 % 1) + LOW[int(u * 3) + 1][j] * (u * 3 % 1)) * v + (.4 * sin(pi * u) * sin(pi * v) if j == 2 else 0) for j in range(3)), 6, 3, HIDE, 0)
for q in (.35, .7): k.tube("vein", [(11 * q * (1 - t / 6) + (1.5 + 7.6 * q) * t / 6, 1.0 - 10.2 * t / 6, .3) for t in range(7)], .12, NIGHT, 4, True, sub=1)
k.piece("wing_out_l")
F = [[(0, 0, 0), (8, 4.2, 0), (17, 5.0, 0), (25.5, .6, 0)], [(0, 0, 0), (8, .6, .1), (16, -2.6, .1), (21.8, -9.0, 0)], [(0, 0, 0), (5, -4.0, .1), (10.4, -9.4, .1), (13.2, -16.6, 0)], [(0, 0, 0), (1.4, -4.6, .1), (3.4, -10.0, .1), (4.4, -15.6, 0)]]
for i, q in enumerate(F): k.tube("finger", q, [.9 - i * .1, .66 - i * .06, .46 - i * .04, .04], NIGHT, 4, sub=2); k.tube("claw", [q[-1], tuple(a + (a - b) * .28 for a, b in zip(q[-1], q[-2]))], [.34, .03], BONE, 4, sub=1)
for i in range(3): skin(F[i], F[i + 1], .2)
skin(F[3], [(0, 0, 0), (-.2, -3.6, 0), (-.4, -7.2, 0), (-.4, -10.6, 0)], .12, 3, 2); k.gem((0, 0, .9), .6, RUBY, setting=GOLD); k.tube("band", [(3.4, 2.0, 0), (4.9, 2.8, 0)], [.95, .9], GOLD, 7, sub=1)
k.piece("tail")                                                                  # the furry tail, ringed in gold, a bell at its end
T_ = [(0, 0, 0), (.3, -5, .2), (-.3, -10, 0), (.2, -15, -.2), (0, -19, 0)]
k.tube("tail", T_, [1.2, 1.15, 1.0, .9, 1.0], FUR, 7, sub=2)
for i in range(4):
    for j in range(5): a = j * 2 * pi / 5 + i * .6; y = -2.0 - i * 3.9; tuft((sin(a) * .9, y, cos(a) * .9), (sin(a) * 2.3, y - 3.4, cos(a) * 2.3), .8, (sin(a), 0, cos(a)), .3)
for j in range(6): a = j * pi / 3; tuft((sin(a) * .8, -17.0, cos(a) * .8), (sin(a) * 1.7, -22.6 - j % 2, cos(a) * 1.7), 1.3, (sin(a), 0, cos(a)), .9)
for y in (-4.8, -12.6): k.ring("hoop", (0, y, 0), 1.5, .3, GOLD, 8, 5, "y")
bell((0, -12.8, 1.7), .55)
# ---- the great gong behind him, in a frame with horns
k.piece("backdrop")
gong((0, 0, -.2), 8.2, True, 20); k.disc("face", (0, 0, .2), 8.1, WINE, lambda v: .3 - .2 * v, 16, 2)
k.ring("frame", (0, 0, 0), 9.4, .6, NIGHT, 16, 5)
for i in range(8): a = i * pi / 4 + pi / 8; k.tube("clamp", [(cos(a) * 8.0, sin(a) * 8.0, 0), (cos(a) * 9.6, sin(a) * 9.6, 0), (cos(a) * 11.4, sin(a) * 11.4, -.3)], [.6, .75, .05], GOLD if i % 2 else BONE, 5, sub=1)
for i in range(16): a = i * pi / 8; k.leaf("rune", [(cos(a) * 5.0, sin(a) * 5.0, -.75), (cos(a + .06) * 5.7, sin(a + .06) * 5.7, -.8), (cos(a) * 6.3, sin(a) * 6.3, -.75)], .26, RUBY, (0, 0, 1), (.2, 1, .2), .5, detail=True)
K.finish(k, "zepar", "b", sys.argv[1], *((256, 1024) if draft else (384, 1536)), budget=5000)
