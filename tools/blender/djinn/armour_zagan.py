"""Zagan's Djinn Equip, modelled in Blender: python armour_zagan.py <out dir> [draft].
Life magic. His wiki page has no written look, so this stands on the set the owner liked: bark plate, antlers, blossoms, a cape of leaves; the wooden arm is Hakuryuu's."""
import math, os, sys
sys.dont_write_bytecode = True
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import armour_kit as K

draft = len(sys.argv) > 2
K.start(6 if draft else 8); K.FALL = .4
k = K.Kit()
BARK = K.metal("bark", (112, 74, 44), .75, (206, 164, 112), .0, ribs=2.1, dark=.14, bump=.6)
WOOD = K.metal("wood", (134, 94, 58), .7, (222, 184, 132), .0, dark=.16, bump=.45)
LEAF = K.metal("leaf", (62, 142, 48), .5, (190, 236, 120), .05, ribs=.8, dark=.18, bump=.35)
YOUNG = K.metal("young", (128, 192, 66), .5, (228, 255, 160), .05, ribs=.8, dark=.2, bump=.3)
VINE = K.metal("vine", (54, 116, 44), .55, (170, 220, 110), .05, dark=.2)
PETAL = K.metal("petal", (232, 104, 160), .5, (255, 220, 236), .0, ribs=1.6, dark=.42, bump=.12)
WHITE = K.metal("white", (246, 214, 230), .55, (255, 255, 255), .0, ribs=1.6, dark=.45, bump=.12)
BRASS = K.metal("brass", (190, 150, 70), .3, (255, 240, 190), 1.0, dark=.08)
SAP = K.light("sap", (170, 255, 60), 1.6, (214, 255, 130))
POLLEN = K.light("pollen", (255, 206, 60), 1.4, (255, 226, 120))
sin, cos, pi = math.sin, math.cos, math.pi
peak = lambda u, w=1.0: max(0.0, 1 - abs(u - .5) * 2 / w)


def leaf(a, b, w, mat, up, bow=0.0, n=3, flat=.14):
    from mathutils import Vector as V
    a, b, u = V(a), V(b), V(up).normalized(); p = lambda t: a + (b - a) * t + u * bow * sin(pi * t)
    k.leaf("leaf", [p(i / n) for i in range(n + 1)], w, mat, tuple(u), (.2, 1, .8, .04), flat, VINE if mat is YOUNG else YOUNG, .1)


def spiral(c, r, y0, y1, turns, w, mat, start=0.0, n=12, sides=4):                # a vine or a root wound round a limb
    k.tube("spiral", [(c[0] + sin(start + t / n * turns * 2 * pi) * r, y0 + (y1 - y0) * t / n, c[1] + cos(start + t / n * turns * 2 * pi) * r) for t in range(n + 1)], [w * .7] + [w] * (n - 1) + [w * .3], mat, sides, sub=1)


def sapline(seed, n=3):                                                          # light in the splits of the bark
    return [([((i + .5) / n + .06 * sin(seed + i * 2 + j * 1.9), .15 + j * .17) for j in range(5)], .1) for i in range(n)]


# ---- head
k.piece("crest")
for h, w in ((6.5, .42), (7.2, .34)): k.tube("circlet", [(sin(a) / max(abs(sin(a)), abs(cos(a))) * 4.45, h + .25 * sin(a * 5 + h), cos(a) / max(abs(sin(a)), abs(cos(a))) * 4.45) for a in (math.radians(-105 + i * 17.5) for i in range(13))], w, WOOD if h < 7 else VINE, 4, sub=1)
k.bloom((0, 7.1, 4.9), (0, .15, 1), 2.7, (PETAL, WHITE), SAP, 6, .4, .3, .26, 2)
for s in (1, -1):
    for i in range(3): leaf((s * 1.6, 6.9, 4.7), (s * (4.6 - i * .5), 9.0 - i * 1.7, 4.2), .95, LEAF if i % 2 else YOUNG, (0, .2, 1), .4)
    k.bloom((s * 3.9, 7.1, 4.3), (s * .6, .2, 1), 1.1, (WHITE,), POLLEN, 5)
k.piece("helm")
k.skull(BARK, lift=.35, a=100)
for r, (n, y, ln, m) in enumerate(((7, 7.6, 7.0, LEAF), (6, 7.9, 4.6, YOUNG))):  # a hood of leaves lying like tiles
    for i in range(n):
        a = math.radians(98 + 164 * i / (n - 1)); q = max(abs(sin(a)), abs(cos(a))); x, z = sin(a) / q * 4.4, cos(a) / q * 4.4
        leaf((x * .92, y, z * .92), (x * (1.28 + .08 * r), y - ln - (i % 2), z * (1.3 + .08 * r)), 1.65, m, (sin(a), .2, cos(a)), .75)
for i in range(5): leaf(((i - 2) * 1.0, 8.4, 2.6), ((i - 2) * 2.1, 10.2 + (i % 2) * .8, -2.4), 1.2, LEAF if i % 2 else YOUNG, (0, 1, .5), .7)
for s in (1, -1):
    k.plate("cheek", (0, 0, 0), 4.2, 4.2, *((52, 104) if s > 0 else (-104, -52)), 6.2, lambda u: 3.4 - 2.4 * sin(pi * u), BARK, lambda u, v: .3, 6, 2, VINE, .2, box=.36)
    k.tube("tendril", [(s * 4.6, 5.8, 2.4), (s * 4.9, 3.0, 2.9), (s * 4.7, .4, 2.6), (s * 5.1, -2.0, 3.0), (s * 4.7, -2.9, 3.7)], [.3, .26, .22, .16, .04], VINE, 5, sub=2); leaf((s * 4.9, 1.0, 2.8), (s * 6.0, -1.2, 3.2), .6, YOUNG, (0, 0, 1), .2, 2)
k.piece("horn_l")                                                                # an antler of living wood
B_ = [(2.9, 8.0, .4), (4.4, 10.4, -.2), (7.6, 12.6, -1.0), (9.4, 16.0, -1.4), (8.8, 20.0, -1.0), (9.8, 23.0, -.6)]
k.tube("beam", B_, [1.05, .95, .8, .62, .42, .05], BARK, 6, sub=2)
for a, m, b, w in (((4.4, 10.4, -.2), (4.0, 12.8, .6), (4.8, 15.4, 1.0), .5), ((7.6, 12.6, -1.0), (10.2, 13.0, -.2), (12.2, 15.2, .6), .5), ((9.2, 15.4, -1.4), (6.8, 17.4, -1.0), (6.2, 20.2, -.6), .45), ((9.0, 18.4, -1.2), (11.4, 19.6, -.8), (12.2, 21.8, -.4), .38)): k.tube("tine", [a, m, b], [w, w * .8, .04], BARK, 4, sub=1)
k.tube("root", [(2.2, 7.2, .5), (2.9, 8.0, .4), (3.7, 9.2, .1)], [1.5, 1.35, 1.05], WOOD, 6, sub=1); k.tube("vine", [(3.3, 8.2, 1.3), (4.9, 10.2, .7), (6.0, 11.8, -1.5), (8.4, 12.9, -.2), (8.6, 15.0, -2.0)], [.26, .24, .22, .2, .05], VINE, 4, sub=1)
k.bloom((7.7, 13.1, -.2), (.2, .5, 1), 1.6, (PETAL,), POLLEN, 5); k.bloom((9.2, 18.0, -.7), (.1, .3, 1), 1.15, (WHITE,), POLLEN, 5)
for a, b in (((5.0, 11.0, 0), (3.2, 12.0, 1.6)), ((10.6, 13.6, 0), (12.6, 12.6, 1.2)), ((6.7, 17.6, -.9), (4.6, 17.6, .2)), ((9.6, 20.8, -1), (11.4, 20.6, .4))): leaf(a, b, .8, YOUNG, (0, .4, 1), .2, 2)
# ---- body
k.piece("chest")
bust = lambda u, v: .4 + .8 * math.exp(-((abs(u - .5) * 2 - .45) / .3) ** 2) * sin(pi * min(1, v + .05)) - .15 * math.exp(-((u - .5) / .05) ** 2)
k.plate("breast", (0, 0, 0), 4.05, 2.05, -84, 84, -.2, lambda u: -7.2 - 1.6 * peak(u, .7), BARK, bust, 14, 5, WOOD, .34, engrave=sapline(1, 5), em=SAP)
for s in (1, -1):                                                                # roots that hold the ribs
    for i in range(3): k.tube("rib", [(s * .4, -6.6 - i * 1.1, 2.9), (s * 2.4, -6.2 - i * 1.1, 2.9), (s * 4.3, -6.9 - i * 1.0, 1.4), (s * 4.5, -7.6 - i * .9, -.6)], [.3, .42, .36, .06], WOOD, 4, sub=2)
k.plate("under", (0, 0, 0), 4.0, 2.0, -82, 82, -7.0, -10.0, VINE, lambda u, v: .25, 8, 1, None)
k.plate("back", (0, 0, 0), 4.05, 2.05, 96, 264, -.2, -10.0, BARK, lambda u, v: .3 + .25 * peak(u, .5), 8, 3, WOOD, .28, engrave=sapline(4, 3), em=SAP)
for i in range(16):                                                              # a collar of leaves
    a = math.radians(i * 22.5 + 11); x, z = 3.7 * math.copysign(abs(sin(a)) ** .7, sin(a)), 2.0 * math.copysign(abs(cos(a)) ** .7, cos(a))
    leaf((x, .7, z), (x * 1.42, -1.6 - 1.3 * abs(cos(a)), z * 1.65 + math.copysign(.6, z)), 1.05, YOUNG if i % 2 else LEAF, (sin(a), .6, cos(a)), .5, 2)
for i in range(7):                                                               # the cape: long leaves, two rows
    t = i / 6; leaf(((t - .5) * -7.4, -.8, -2.6), ((t - .5) * -12.6, -12.4 - (i % 2) * 2.4 + 3.0 * abs(t - .5), -5.0 - (i % 2) * .5), 1.8, LEAF if i % 2 else YOUNG, (0, .2, -1), .9, 4)
for i in range(4): t = (i + .5) / 4; leaf(((t - .5) * -6.6, -.3, -2.9), ((t - .5) * -9.6, -7.0 - (i % 2), -4.4), 1.6, LEAF, (0, .2, -1), .8)
k.bloom((0, -3.7, 3.0), (0, .1, 1), 2.3, (PETAL, WHITE), SAP, 6, .35, 0, .3, 2)   # the great bloom on the breast
k.bloom((2.9, -1.7, 2.9), (.4, .4, 1), 1.15, (WHITE,), POLLEN, 5); k.bloom((-3.1, -5.6, 2.7), (-.4, 0, 1), 1.0, (WHITE,), POLLEN, 5)
k.tube("vine", [(3.6, .2, 2.6), (2.2, -1.9, 3.3), (1.6, -5.4, 3.3), (-1.8, -6.4, 3.3), (-3.8, -8.2, 2.3)], [.3, .28, .26, .22, .05], VINE, 5, sub=3)
k.piece("belt")
for q in (0, 1): k.tube("rope", [((4.6 + .22 * cos(i * 2.09 + q * pi)) * math.copysign(abs(sin(i / 18 * 2 * pi)) ** .7, sin(i / 18 * 2 * pi)), -10.4 + .5 * sin(i * 2.09 + q * pi), (2.7 + .2 * cos(i * 2.09 + q * pi)) * math.copysign(abs(cos(i / 18 * 2 * pi)) ** .7, cos(i / 18 * 2 * pi))) for i in range(19)], .42, WOOD if q else VINE, 4, sub=1, cap=False)
k.bloom((0, -10.4, 3.2), (0, 0, 1), 1.9, (WHITE, PETAL), SAP, 6, .3, 0, .3, 2)
for i in range(13):                                                              # the skirt of leaves, open in front, longest behind
    a = math.radians(34 + i * 24.3); x, z = 4.3 * math.copysign(abs(sin(a)) ** .7, sin(a)), 2.4 * math.copysign(abs(cos(a)) ** .7, cos(a)); ln = 6.4 + 4.2 * max(0, -cos(a)) + (i % 2) * 1.6
    leaf((x, -10.4, z), (x * (1.42 + .1 * (i % 2)), -10.6 - ln, z * 1.5), 1.75, LEAF if i % 2 else YOUNG, (sin(a), .2, cos(a)), .8)
for x, y1, m in ((0, -19.6, LEAF), (.95, -17.0, YOUNG), (-.95, -17.0, YOUNG)): leaf((x * .7, -11.4, 2.8), (x * 1.3, y1, 3.7), 1.15, m, (0, .1, 1), .5)
# ---- the left arm (x -1..3, y 2..-10)
arm = (1, 0, 0)
k.piece("pauldron_l")
def cap(u, v): a = math.radians(-25 + 230 * u); r = .12 + 2.85 * sin(v * pi / 2); return (1 + sin(a) * r * 1.02 + .3 * v, 3.6 - 2.6 * v ** 2.4, cos(a) * r)
k.shell("cap", cap, 9, 3, BARK, .4)
for r, (n, ln, y, m) in enumerate(((5, 6.0, .8, LEAF), (4, 4.6, 1.9, YOUNG), (3, 3.2, 2.8, LEAF))):       # leaves over the shoulder like lames
    for i in range(n):
        a = math.radians(18 + 144 * i / (n - 1)); leaf((1 + sin(a) * 1.8, y + .6, cos(a) * 1.8), (1.4 + sin(a) * (ln * .72 + 1.9), y - ln * .55, cos(a) * (ln * .5 + 2.0)), 1.5, m, (sin(a), 1, cos(a)), .95)
for a, m, b in (((1.6, 3.4, -1.2), (3.0, 5.8, -2.0), (4.6, 8.0, -1.6)), ((2.2, 3.2, .4), (4.4, 4.8, .8), (6.4, 6.6, .6)), ((3.0, 5.6, -2.0), (4.4, 6.0, -3.0), (5.8, 7.0, -3.4))): k.tube("twig", [a, m, b], [.55, .42, .04], BARK, 4, sub=2)
k.bloom((3.1, 2.9, 1.2), (.7, .6, .7), 1.9, (PETAL, WHITE), POLLEN, 5, .4, .4, .3, 2)
k.plate("arm", arm, 2.05, 2.05, 0, 360, .6, -3.6, BARK, lambda u, v: .25, 9, 2, None)
k.piece("vambrace_l")                                                            # the wooden arm: roots grown round it, light in the splits
k.plate("bracer", arm, 2.05, 2.05, 0, 360, -3.4, -8.8, BARK, lambda u, v: .3 + .2 * sin(v * pi), 10, 2, None, engrave=sapline(8, 5), em=SAP)
spiral((1, 0), 2.75, -3.2, -9.0, 1.6, .42, WOOD); spiral((1, 0), 2.8, -3.6, -8.6, -1.3, .3, VINE, 2.0)
for a, b in (((3.3, -4.4, -1.2), (6.0, -2.0, -2.8)), ((3.5, -5.8, .2), (6.4, -4.2, -.6)), ((3.2, -7.2, 1.0), (5.6, -6.2, 1.0))): k.tube("thorn", [a, tuple((p + q) / 2 + d for p, q, d in zip(a, b, (.2, -.4, 0))), b], [.55, .36, .03], WOOD, 5, sub=1)
leaf((3.4, -5.0, 1.4), (5.2, -2.8, 3.4), .95, YOUNG, (1, 0, .4), .4, 2); leaf((3.2, -6.6, -1.6), (5.0, -8.4, -3.4), .95, LEAF, (1, 0, -.4), .4, 2)
k.bloom((3.6, -4.2, .8), (1, .3, .4), 1.05, (WHITE,), POLLEN, 5)
k.piece("gauntlet_l")
k.plate("hand", arm, 2.05, 2.05, 0, 360, -8.6, lambda u: -10.3, BARK, lambda u, v: .3, 9, 1, WOOD, .22)
for i in range(4):
    z = -1.65 + i * 1.1; k.tube("rootclaw", [(2.6, -9.2, z), (3.35, -10.5, z * 1.1), (3.0, -11.9, z * 1.1), (1.9, -13.2, z)], [.45, .46, .32, .03], WOOD, 4, sub=1); k.tube("knot", [(2.9, -9.6, z), (3.35, -10.4, z * 1.1), (3.3, -10.9, z * 1.1)], [.3, .55, .3], BARK, 4, sub=1)
k.tube("thumb", [(.4, -9.4, 2.3), (.2, -10.8, 2.85), (.6, -12.2, 2.3)], [.45, .4, .03], WOOD, 5, sub=1); k.ring("moss", (1, -8.7, 0), 2.6, .34, VINE, 10, 5, "y")
# ---- the left leg (x -2..2, y 0..-12)
leg = (0, 0, 0)
k.piece("greave_l")
k.plate("thigh", leg, 2.05, 2.05, -62, 128, -1.0, lambda u: -4.6 - .7 * peak(u), BARK, lambda u, v: .3 + .1 * v, 7, 2, WOOD, .24)
k.plate("shin", leg, 2.05, 2.05, 0, 360, -5.8, -11.0, BARK, lambda u, v: .3 + .25 * sin(v * pi), 10, 2, None, engrave=sapline(12, 4), em=SAP)
spiral((0, 0), 2.7, -5.8, -11.0, 1.4, .38, VINE, 1.0); spiral((0, 0), 2.7, -6.4, -11.2, -1.0, .3, WOOD, 3.0)
for x, y1, m in ((-1.3, -3.4, LEAF), (1.3, -3.4, LEAF), (0, -1.9, YOUNG)): leaf((x * .3, -6.0, 2.7), (x * 1.6, y1, 3.5), 1.1, m, (0, .1, 1), .7)
k.bloom((0, -5.6, 3.2), (0, .1, 1), 1.35, (PETAL,), POLLEN, 5)
leaf((2.4, -8.0, -.6), (5.2, -5.4, -2.4), 1.0, YOUNG, (.6, 0, 1), .4, 2); leaf((2.4, -9.0, .4), (4.8, -8.0, .2), .85, LEAF, (.3, .8, 1), .3, 2)
k.plate("foot", (0, 0, .3), 2.05, 2.35, 0, 360, -10.7, -12.0, BARK, lambda u, v: .3 + .35 * v, 10, 1, WOOD, .24)
for i in range(4): x = (i - 1.5) * 1.15; k.tube("roottoe", [(x, -11.0, 2.4), (x * 1.25, -10.9, 3.9), (x * 1.5, -12.0, 5.4 - abs(i - 1.5) * .5)], [.55, .5, .04], WOOD, 4, sub=1)
# ---- an arch of branches behind him; the flower he stands on in the air
k.piece("backdrop")
for q in (1, -1):
    pts = [(q * 5.0, -13, 0), (q * 10.6, -7.5, .3), (q * 13.2, 0, 0), (q * 11.4, 8.0, -.3), (q * 6.2, 13.8, 0), (q * -.6, 15.6, .3)]
    k.tube("bough", pts, [.95, 1.1, 1.0, .85, .6, .08], BARK, 5, sub=2); k.tube("vine", [(p[0] * (1.07 if i % 2 else .93), p[1], .8 * (-1) ** i) for i, p in enumerate(pts)], [.2, .3, .3, .28, .24, .05], VINE, 4, sub=2)
    for a, b in (((13.0, 1.4), (17.0, 5.6)), ((11.0, 8.4), (14.6, 13.2)), ((6.4, 13.6), (8.2, 17.4)), ((12.0, -5.0), (16.2, -5.6))):
        k.tube("twig", [(q * a[0], a[1], 0), (q * (a[0] + b[0]) / 2, (a[1] + b[1]) / 2 + .8, .4), (q * b[0], b[1], 0)], [.5, .36, .04], BARK, 5, sub=1)
        for w in (1, -1): leaf((q * (a[0] * .4 + b[0] * .6), a[1] * .4 + b[1] * .6, 0), (q * (b[0] + w * 1.0), b[1] + 1.2 - w * 1.6, .8 * w), 1.0, YOUNG if w > 0 else LEAF, (0, 0, 1), .3, 2)
    for x, y, r, m in ((13.4, -1.6, 2.2, (PETAL, WHITE)), (9.8, 10.6, 1.9, (WHITE,)), (10.2, -8.6, 1.6, (PETAL,))): k.bloom((q * x, y, .8), (0, 0, 1), r, m, POLLEN, 5, .35, x, .28, len(m))
    for x, y, ln in ((12.6, 4.6, 4.4), (8.6, 11.8, 5.6), (4.0, 14.8, 3.6)):       # hanging tendrils with a light at the end
        k.tube("tendril", [(q * x * .93, y, 0), (q * (x * .93 - .5), y - ln * .5, .3), (q * x * .9, y - ln, 0)], [.18, .15, .08], VINE, 4, sub=1); k.tube("seed", [(q * x * .9, y - ln + .2, 0), (q * x * .9, y - ln - .5, 0), (q * x * .9, y - ln - 1.4, 0)], [.1, .42, .04], SAP, 5, sub=1)
k.bloom((0, 15.4, .9), (0, 0, 1), 2.6, (PETAL, WHITE), SAP, 6, .35, .2, .28, 2)
k.piece("petal")
k.leaf("petal", [(0, 0, .5), (0, .3, 6), (0, 1.4, 11), (0, 3.4, 15.6), (0, 6.2, 19)], 3.1, PETAL, (0, 1, 0), (.35, .95, 1, .8, .05), .1, WHITE, .16); k.leaf("inner", [(0, .5, .5), (0, .9, 5), (0, 2.0, 10)], 1.8, WHITE, (0, 1, 0), (.4, 1, .05), .24, detail=True)
k.piece("heart")
k.shell("pod", lambda u, v: (sin(u * 2 * pi) * 4.8 * max(v, .03), 1.2 - 1.6 * v ** 3, cos(u * 2 * pi) * 4.8 * max(v, .03)), 12, 2, YOUNG, 0)
for i in range(9): a = i * 2.4; r = 3.4 * math.sqrt(i / 9); k.gem((sin(a) * r, 1.05, cos(a) * r), .44, POLLEN, (0, 1, 0))
K.finish(k, "zagan", "b", sys.argv[1], *((512, 1024) if draft else (768, 1536)), budget=5000)
