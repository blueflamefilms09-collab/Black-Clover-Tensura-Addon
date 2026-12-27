"""The 36 Djinn weapons in Blender (kit: weapon_kit.py): python weapons_all.py <out dir> [id ...]   (DRAFT=1: a quick bake to judge the shape)
Every weapon has a blade of its own type with the edge on -x, and a hilt no other Djinn has. y0, y1 = the box of the mesh it replaces, g = where the hand closes."""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import armour_kit as A
from weapon_kit import Weapon

BOX = {"baal": (-11.5, 48, 8.1), "amon": (-10.1, 49.5, -4.2), "vinea": (-12.2, 49, 8), "focalor": (-10, 49, 9.5), "zagan": (-12.6, 39.7, 8.3), "zepar": (-13.9, 41.6, 0), "paimon": (-12.2, 48, 7.7),
       "valefor": (-25.3, 21.9, -1.7), "vepar": (-25.2, 49.4, -6.6), "agares": (-16, 50, 5.8), "crocell": (-12.7, 44, 10), "vassago": (-14.3, 42.9, 4.6), "furfur": (-8.7, 23.4, -1.6), "barbatos": (-30.8, 30.8, 0),
       "gusion": (-24.3, 33.6, -13.6), "dantalion": (-12.7, 46.9, 11.2), "alloces": (-11.7, 53.5, -4), "glasya_labolas": (-20.6, 30.4, -9.5), "belial": (-20.2, 54.5, -11), "marchosias": (-12.6, 17.8, 0), "sitri": (-31.8, 31.8, 0),
       "bifron": (-28.5, 47, 4), "bael": (-12.3, 54.5, -5), "shax": (-24.3, 24.3, -17), "buer": (-12.6, 46.8, 11.2), "andrealphus": (-14.8, 61, 4), "kimaris": (-16.7, 62, 3), "amdusias": (-10.7, 42.9, -4.8),
       "decarabia": (-10.9, 30.5, -4.5), "seere": (-29.3, 38.5, -22), "andromalius": (-13.6, 55, 9), "haagenti": (-17, 36.5, -9), "furcas": (-16.4, 53, 6.5), "balam": (-12.7, 58, 10.6), "camio": (-12.6, 48.4, 11.8),
       "murmur": (-13.1, 48.2, 2.2)}
GOLD, SILVER, IRON, BONE, WOOD = (196, 146, 62), (176, 184, 200), (74, 78, 92), (214, 198, 164), (104, 68, 40)


def m(name, c, **k): return A.metal(name, c, **k)
def steel(c=(150, 160, 182)): return m("steel", c, rough=.3, dark=.3, bump=.1)
def edge(c=(206, 216, 232)): return m("edge", c, rough=.28, dark=.55, bump=.06, worn=(255, 255, 255))
def hide(c): return m("hide", c, rough=.75, metallic=0.0, worn=tuple(min(255, int(x * 1.7 + 20)) for x in c), bump=.3)
def glow(c, core=None, s=2.6): return A.light("glow", c, s, core)
def horn(c=BONE, r=1.1): return m("horn", c, rough=.5, metallic=0.0, ribs=r, dark=.25)


def baal(w):                                                                     # a lance: the dragon's claw grips a blade forked like lightning
    navy, gold, st, ed, li, bn = m("navy", (30, 58, 140), scales=(1.1, 1.3)), m("gold", GOLD), steel((120, 150, 205)), edge(), glow((120, 200, 255), (225, 246, 255)), horn()
    w.part("haft"); w.turned([(1.0, -8), (1.05, 4), (1.05, 12), (1.0, 25)], navy); w.grip(3, 13, 1.12, hide((36, 32, 52)), gold, 5)
    for y in (2, 13, 23.5): w.collar(y, 1.3, 1.6, gold)
    w.part("butt"); w.tube("spike", [(0, -8, 0), (0, -9.5, 0), (.5, -11.5, 0)], [1.3, .9, .05], bn, 6)
    w.part("blade"); w.blade([(-2.0, 28), (-2.6, 32), (-1.5, 35.5), (-2.4, 37.5), (-1.7, 42), (0, 48)], [(2.0, 28), (1.7, 33), (2.5, 36), (1.4, 38.5), (1.8, 42), (0, 48)], .9, st, ed, True, raw=True, n=12, core=(li, .42, .58, .04, .86, "bolt"))
    for s in (-1, 1): w.blade([(s * 1.6, 27.5), (s * 4.2, 30), (s * 5.4, 34), (s * 4.6, 38)], [(s * .8, 29), (s * 3.0, 31.4), (s * 4.0, 34.2), (s * 4.6, 38)], .6, st, ed, n=7)
    w.part("claw"); w.turned([(1.2, 24.8), (2.2, 26.2), (2.4, 27.6), (1.6, 29)], navy)
    for k in range(4):
        a = k * 1.5708 + .785; c, z = math.cos(a), math.sin(a); w.tube("claw", [(c * 1.9, 25.6, z * 1.6), (c * 3.0, 28, z * 2.3), (c * 2.2, 31.2, z * 1.5)], [.85, .7, .04], bn, 5, sub=3)
    for s in (-1, 1): w.tube("horn", [(s * 1.4, 24.6, 0), (s * 3.8, 23.6, 0), (s * 5.2, 20.6, 0), (s * 4.6, 18, 0)], [.8, .7, .5, .04], bn, 6, sub=3)


def amon(w):                                                                     # a sword on fire: a black blade with a molten heart, wrapped in three layers of flame; ram horns guard the hand
    blk, hot, gold, li, bn = steel((62, 48, 50)), glow((255, 150, 50), (255, 206, 110), 1.0), m("gold", GOLD), glow((255, 130, 24), (255, 226, 130)), horn((92, 66, 48), 1.0)
    red, ora, yel = glow((226, 44, 8), (255, 84, 16), .8), glow((255, 104, 14), (255, 150, 34), 1.2), glow((255, 176, 40), (255, 226, 120), 1.5)
    w.part("grip"); w.grip(-8, .2, 1.15, hide((112, 26, 18)), gold, 5)
    w.part("guard"); w.turned([(1.6, -.2), (2.7, .8), (2.7, 2.2), (1.9, 3.4)], gold, 8, squash=.8)
    for s in (-1, 1): w.tube("horn", [(s * 1.8, 1.4, 0), (s * 5, 2.6, 0), (s * 7.6, 1.4, .3), (s * 7.4, -1.8, .8), (s * 5.2, -2.2, 1.2), (s * 5.2, -.6, 1.4)], [1.35, 1.25, 1.05, .8, .5, .05], bn, 6, sub=2)
    for g in (1, -1): w.gem((0, 1.6, g * 2.0), 1.0, li, (0, 0, g))
    w.part("blade"); w.blade([(-1.9, 2.8), (-2.6, 12), (-2.4, 24), (-2.9, 33), (-.6, 42.4)], [(1.9, 2.8), (1.9, 12), (1.6, 24), (1.4, 33), (-.6, 42.4)], 1.35, blk, hot, True, n=14, bev=.26, core=(li, .38, .62, .02, .9, "vein"))
    w.part("flame")                                                              # three layers of tongues: red outside, orange, yellow on the steel; each bellies out and rises toward the point
    for mat, th, W, L, out, belly, y0, y1, n, shift in ((red, .3, 1.9, 15.5, 7.4, .5, 2.6, 35, 4, 0), (ora, .55, 1.6, 13, 5.0, .7, 3.0, 35, 4, 3.6), (yel, .85, 1.1, 10, 3.4, .6, 3.6, 35, 3, 1.2)):
        for q in (-1, 1):
            for k in range(n):
                y = y0 + (y1 - y0) * (k + (.45 if q > 0 else 0)) / n + shift * .5; u = 1 - .35 * (y - 3) / 34; l = L * (1 + .18 * math.sin(k * 2.4 + q + shift))
                w.leaf((-.2 + q * .9, y), (-.3 + q * out * u, min(y + l, 48)), W * u, th, mat, None, bow=q * belly * u, n=3)
    for x, y, w_, th, mat, bow in ((-1.7, 49.5, 2.5, .3, red, .9), (-.5, 47.4, 1.7, .55, ora, -.6), (-.9, 45.2, 1.1, .85, yel, .4)): w.leaf((-.4, 34), (x, y), w_, th, mat, None, bow=bow, n=4)
    w.part("pommel"); w.gem((0, -9.1, .62), .95, li, long=1.0); w.gem((0, -9.1, -.62), .95, li, (0, 0, -1))
    for s in (-1, 1): w.tube("flame", [(s * 1.0, -7.8, 0), (s * 1.9, -9, 0), (s * .7, -10.1, 0)], [.6, .55, .05], gold, 5, sub=2)
    w.collar(-8.4, .9, 1.45, gold)
    w.orbit("orb_fire", (-.4, 20, 0), (0, 1, 0), 5)                              # tongues of fire climb round the steel, sparks fly off it
    for k in range(4): a = k * 1.5708; c, z = math.cos(a), math.sin(a); y = 6 + k * 8; r = 4.2; w.leaf((-.4 + c * r, y, z * r), (-.4 + c * (r + .4) - z * 3.0, y + 6.4, z * (r + .4) + c * 3.0), 1.05, .2, ora if k % 2 else yel, None, bow=.7, n=3)
    w.orbit("orb_sparks", (-.4, 26, 0), (.1, 1, .06), -4)
    for k in range(4): a = k * 1.5708; w.mote((-.4 + 6.4 * math.cos(a), 12 + (k * 3 % 4) * 9, 6.4 * math.sin(a)), .36, yel, 1.5)


def vinea(w):                                                                    # a trident of breaking waves, sea-dragon fins under the prongs
    blue, sil, st, ed, li, fin = m("scale", (36, 104, 164), scales=(1.0, 1.2)), m("silver", (190, 212, 226)), steel((126, 170, 206)), edge(), glow((70, 200, 255), (214, 250, 255)), m("fin", (62, 150, 206), rough=.4, dark=.3)
    w.part("haft"); w.turned([(1.0, -9.5), (1.05, 8), (1.0, 27)], blue); w.grip(3, 13, 1.12, hide((24, 52, 82)), sil, 5)
    for y in (2, 13): w.collar(y, 1.2, 1.55, sil)
    w.spin(15, 26, 1.35, .42, sil, 2.5, 5, taper=lambda t: 1 - .5 * t)
    w.part("butt"); w.leaf((0, -8.6), (.8, -12.2), 1.7, .5, fin, sil); w.collar(-9.6, 1.4, 1.5, sil)
    w.part("fins")
    for s in (-1, 1):
        for i, (l, d) in enumerate(((6.2, 2.0), (5.2, .2), (4.0, -1.8))): w.leaf((s * 1.0, 27.5 - i * 1.5), (s * (1.0 + l), 27.2 - i * 2.2 + d), .95, .3, fin, sil, bow=s * .5, n=4)
    w.turned([(1.3, 26.4), (2.1, 27.6), (2.2, 29.6), (1.5, 31)], sil)
    w.part("blade"); w.blade([(-1.5, 30), (-1.9, 35), (-2.3, 41), (0, 49)], [(1.5, 30), (1.9, 35), (2.3, 41), (0, 49)], .85, st, ed, True, n=9, core=(li, .44, .56, .06, .8, "line"))
    for s in (-1, 1):
        w.blade([(s * 1.4, 28.6), (s * 5.6, 29.8), (s * 7.6, 34), (s * 6.6, 39), (s * 7.6, 45)], [(s * 1.2, 31.2), (s * 4.0, 32), (s * 5.0, 34.6), (s * 4.6, 39), (s * 7.6, 45)], .7, st, ed, n=11)
        w.blade([(s * 6.8, 34.4), (s * 8.8, 34.2), (s * 9.8, 31.6)], [(s * 7.0, 36.8), (s * 9.2, 35.8), (s * 9.8, 31.6)], .5, st, ed, n=4)


def focalor(w):                                                                  # a wind glaive: one long feather of steel, a wing of feathers behind it
    grn, gold, st, ed, li, fe = m("haft", (38, 104, 86)), m("gold", GOLD), steel((150, 190, 182)), edge(), glow((120, 255, 200), (232, 255, 246)), m("feather", (214, 236, 226), rough=.5, metallic=.2, dark=.35)
    w.part("haft"); w.turned([(1.0, -7.5), (1.05, 9), (1.0, 27)], grn); w.grip(4.5, 14.5, 1.12, hide((66, 52, 36)), gold, 5)
    for y in (3.4, 14.5, 25.6): w.collar(y, 1.2, 1.55, gold)
    w.part("butt"); w.tube("talon", [(0, -7, 0), (-.2, -8.6, 0), (-1.0, -10, 0)], [1.15, .8, .05], gold, 6)
    w.part("blade"); w.blade([(-1.3, 27), (-3.4, 31), (-4.6, 38), (-3.4, 44.5), (.6, 49)], [(1.6, 27), (1.4, 32), (.6, 38), (.7, 43.5), (.6, 49)], .85, st, ed, n=13, bev=.38, core=(li, .62, .72, .1, .84, "line"))
    w.part("wing")
    for i, (x, y, l) in enumerate(((7.0, 41.0, .95), (7.8, 36.8, 1.0), (7.4, 32.8, 1.0), (6.0, 29.4, .9))): w.leaf((.8, 29.6 - i * .9), (x, y), 1.15 * l, .28, fe, gold, bow=1.0, n=5)
    w.turned([(1.3, 26.2), (2.0, 27.2), (1.7, 29.4)], gold)
    for s in (-1, 1): w.leaf((s * .8, 25.4, s * .8), (s * 1.9, 18.6, s * 1.5), .7, .22, fe, gold, n=4)


def zagan(w):                                                                    # a living staff: roots at the foot, vines, a great open blossom
    wood, vine, lf, pt, pi, li = m("wood", (112, 74, 42), metallic=0, rough=.7, dark=.25), m("vine", (52, 122, 46), metallic=0, rough=.6), m("leaf", (74, 158, 58), metallic=0, rough=.55, dark=.3), m("petal", (214, 96, 150), metallic=0, rough=.5, dark=.4, worn=(255, 214, 232)), m("inner", (246, 168, 196), metallic=0, rough=.5, dark=.45), glow((214, 255, 120), (250, 255, 214))
    w.part("haft"); w.tube("trunk", [(0, -9.5, 0), (.6, -3, .3), (-.3, 5, -.2), (.2, 12, 0), (-.5, 19, .3), (0, 27, 0)], [1.35, 1.2, 1.15, 1.1, 1.2, 1.5], wood, 8, sub=3)
    w.spin(-7, 25, 1.45, .4, vine, 4.5, 5)
    w.part("butt")
    for k in range(3): a = k * 2.094; w.tube("root", [(math.cos(a) * .7, -8.2, math.sin(a) * .7), (math.cos(a) * 1.5, -10.2, math.sin(a) * 1.5), (math.cos(a) * .5, -12.6, math.sin(a) * .5)], [.7, .5, .05], wood, 5, sub=2)
    w.part("leaves")
    for y, a in ((-3, 0), (15.6, 180), (20, 20), (23.5, 200)): c, z = math.cos(math.radians(a)), math.sin(math.radians(a)); w.leaf((c * 1.2, y, z), (c * 5.2, y + 2.8, z * 2), 1.25, .22, lf, vine, bow=.4 * c, n=4)
    w.part("blossom"); w.turned([(1.4, 26), (2.4, 27.6), (2.2, 29)], lf)
    for n, l, y, q, mat in ((7, 6.0, 34.6, 0, pt), (6, 4.4, 38.2, .4, pt), (5, 2.6, 39.7, .1, pi)):
        for k in range(n):
            a = 6.2832 * k / n + q; c, z = math.cos(a), math.sin(a); w.leaf((c * 1.1, 28.4, z * 1.1), (c * l, y, z * l), 2.0 if n > 5 else 1.5, .3, mat, None, bow=0, n=5, face=0)
    w.turned([(.8, 28.5), (1.3, 31), (1.0, 34), (.1, 36)], li, 6)
    for k in range(5): a = 1.2566 * k + .6; w.leaf((math.cos(a) * 1.4, 28, math.sin(a) * 1.4), (math.cos(a) * 5.0, 26.4, math.sin(a) * 5.0), 1.0, .2, lf, None, n=3)
    lt = glow((255, 214, 70), (255, 236, 140), .8)
    w.orbit("orb_petals", (0, 33, 0), (.16, 1, 0), 1.6)                          # loose petals and pollen ride the breath of the blossom
    for k in range(5): a = k * 1.2566; c, z = math.cos(a), math.sin(a); y = 30.4 + (k * 2 % 5) * 1.7; w.leaf((c * 8.0, y, z * 8.0), (c * 8.6 - z * 3.6, y + 1.3, z * 8.6 + c * 3.6), 1.25, .2, pt, None, bow=.3, n=3)
    w.orbit("orb_pollen", (0, 33, 0), (-.2, 1, .12), -2.2)
    for k in range(6): a = k * 1.0472 + .4; w.mote((7.0 * math.cos(a), 29.6 + (k * 5 % 6) * 1.6, 7.0 * math.sin(a)), .5, lt, 1.3)


def zepar(w):                                                                    # a war axe: one great crescent, a pick behind, a ram's skull between them, a bell below
    red, st, ed, gold, li, bn, ir = m("haft", (86, 26, 28)), steel((146, 128, 136)), edge(), m("gold", GOLD), glow((255, 60, 60), (255, 196, 170)), horn((206, 186, 152)), m("iron", (112, 116, 134), dark=.3)
    w.part("haft"); w.turned([(1.15, -11), (1.1, 6), (1.15, 38)], red); w.grip(-5, 6, 1.25, hide((58, 22, 24)), gold, 5)
    for y in (-6.2, 6, 21.6, 36.4): w.collar(y, 1.3, 1.8, gold)
    w.part("blade"); w.blade([(-7.4, 18.4), (-10.8, 23), (-12, 29.6), (-10.8, 36), (-7.4, 40.6)], [(-7.3, 18.5), (-7.0, 23.6), (-7.2, 29.6), (-7.0, 35.4), (-7.3, 40.5)], .75, st, ed, n=14, bev=.55, tip=.3)
    w.blade([(-7.4, 25), (-7.6, 29.6), (-7.4, 34.2)], [(-1, 27), (-1, 29.6), (-1, 32.2)], .95, ir, ir, n=4, tip=.01, spine=1.0, bev=.2, core=(li, .3, .55, .1, .9, "runes"))
    w.part("spike"); w.blade([(1, 27.4), (6, 28), (11.4, 25.4)], [(1, 31.8), (5.6, 31.2), (11.4, 25.4)], 1.0, ir, ed, n=6, back=ed)
    w.part("top"); w.turned([(1.9, 25.4), (2.4, 27), (2.4, 32.4), (1.9, 34)], ir, 8); w.tube("tip", [(0, 37, 0), (0, 39, 0), (0, 41.6, 0)], [1.3, .9, .05], st, 6)
    for s in (-1, 1): w.tube("horn", [((3.1 - t * .27) * math.cos(1.9 + t * .72) - .2, 29.7 + (3.1 - t * .27) * math.sin(1.9 + t * .72), s * (2.3 + t * .16)) for t in range(10)], [1.05 - t * .1 for t in range(10)], bn, 6, sub=2)
    w.part("bell"); w.turned([(.5, -11), (1.4, -11.8), (1.7, -13), (2.2, -13.9)], gold, 8)


def paimon(w):                                                                   # a halberd of two moons: the great crescent cuts, the small one answers behind, a leaf point between them
    tl, gold, st, ed, li, sk = m("haft", (30, 88, 104)), m("gold", GOLD), steel((122, 180, 200)), edge(), glow((110, 230, 255), (232, 253, 255)), m("silk", (206, 60, 74), metallic=0, rough=.6)
    w.part("haft"); w.turned([(.95, -9), (1.05, 8), (1.05, 34)], tl); w.grip(2.7, 12.7, 1.12, hide((40, 110, 126)), gold, 5)
    for y in (1.6, 12.7, 24.0): w.collar(y, 1.2, 1.6, gold)
    w.part("blade"); w.blade([(-1.6, 35.4), (-2.6, 40), (0, 48)], [(1.6, 35.4), (2.6, 40), (0, 48)], .9, st, ed, True, n=9, core=(li, .4, .6, .06, .74, "line"))
    w.blade([(-1.8, 41.0), (-6.8, 40.0), (-9.8, 33.2), (-6.8, 26.4), (-1.8, 25.4)], [(-1.8, 41.0), (-4.6, 37.6), (-5.9, 33.2), (-4.6, 28.8), (-1.8, 25.4)], .75, st, ed, n=18, bev=.4, core=(li, .68, .8, .2, .8, "line"))
    w.blade([(1.7, 38.0), (4.8, 37.0), (6.4, 33.2), (4.8, 29.4), (1.7, 28.4)], [(1.7, 38.0), (3.2, 36.0), (3.9, 33.2), (3.2, 30.4), (1.7, 28.4)], .6, st, ed, n=12, bev=.4)
    w.part("mount"); w.turned([(1.3, 28.6), (2.0, 30), (2.3, 33.2), (2.0, 36.4), (1.2, 37.6)], gold, 8, squash=.8)
    for y in (31.2, 35.2): w.tube("strut", [(-1.6, y, 0), (-5.7, y, 0)], [.62, .5], gold, 6, sub=1); w.tube("strut", [(1.6, y, 0), (3.6, y, 0)], [.55, .42], gold, 6, sub=1)
    for g in (1, -1): w.gem((0, 33.2, g * 1.7), 1.15, li, (0, 0, g))
    w.part("butt"); w.turned([(1.0, -8.8), (1.9, -9.8), (1.5, -11.2), (.05, -12.2)], gold, 6)
    w.part("ribbon")
    for x, l in ((1.3, 9), (.2, 6.4)): w.tube("ribbon", [(x, 24.6, .9), (x + 1.6, 24.6 - l * .35, 1.5), (x + .5, 24.6 - l * .7, 1.3), (x + 1.9, 24.6 - l, 1.6)], [.55, .85, .75, .05], sk, 4, flat=.25, sub=3)


def valefor(w):                                                                  # a double dagger, not a bow: two straight storm blades, each broken like a bolt, a cross of gold before each
    gold, st, ed, li = m("gold", GOLD), steel((112, 88, 190)), edge(), glow((178, 120, 255), (250, 240, 255))
    c = -1.7; w.part("grip"); w.grip(c - 4.6, c + 4.6, 1.2, hide((44, 32, 78)), gold, 5)
    for s, L in ((1, 23.6), (-1, 21.8)):
        k = (L - 6.2) / 17.4; Y = lambda y: c + s * (6.2 + (y - 6.2) * k)
        w.part("hilt"); w.turned([(1.5, c + s * 4.4), (2.2, c + s * 5.2), (2.2, c + s * 6.4), (1.5, c + s * 7.2)], gold, 8, squash=.8)
        for q in (-1, 1): w.tube("quillon", [(q * 1.6, c + s * 5.8, 0), (q * 3.8, c + s * 5.4, 0), (q * 4.6, c + s * 7.0, 0), (q * 6.0, c + s * 6.8, 0)], [.85, .75, .6, .05], gold, 6, sub=2)
        for g in (1, -1): w.gem((0, c + s * 5.8, g * 1.7), .8, li, (0, 0, g))
        w.part("blade"); w.blade([(-2.0, Y(6.4)), (-3.3, Y(12.6)), (-1.8, Y(13.4)), (-2.9, Y(18.8)), (.2, Y(23.6))], [(2.0, Y(6.4)), (1.0, Y(11.4)), (2.6, Y(12.4)), (1.5, Y(17.8)), (.2, Y(23.6))], .85, st, ed, True, n=16, bev=.28, raw=True, core=(li, .42, .58, .04, .84, "bolt"))


def vepar(w):                                                                    # a real anchor: shank, wooden stock, two swept arms with spade flukes, its chain round the shank
    te, gold, st, ed, li, wd, ir = m("teal", (28, 108, 116)), m("gold", GOLD), steel((88, 150, 156)), edge((214, 244, 240)), glow((60, 230, 240), (220, 255, 255)), m("wood", WOOD, metallic=0, rough=.7), m("iron", (92, 104, 112))
    w.part("haft"); w.turned([(1.3, -21), (1.35, -2), (1.5, 20), (1.9, 42)], te); w.grip(-12, 0, 1.45, hide((92, 74, 50)), gold, 6)
    for y in (-13.2, 0, 12.4, 17.4): w.collar(y, 1.4, 2.0, gold)
    w.part("stock"); w.tube("stock", [(-9, 15.4, 0), (-4, 15.8, 0), (4, 15.8, 0), (9, 15.4, 0)], [.9, 1.3, 1.3, .9], wd, 8, sub=1)
    for s in (-1, 1): w.tube("cap", [(s * 8.4, 15.4, 0), (s * 9, 15.4, 0), (s * 10.2, 15.3, 0)], [1.25, 1.25, .7], gold, 8, sub=1)
    w.part("blade")
    for s in (-1, 1):
        w.blade([(0, 46), (s * 5.4, 45), (s * 9.6, 40.4), (s * 10.8, 33.4)], [(0, 40.6), (s * 4.6, 40), (s * 7.4, 37), (s * 8.4, 33.0)], 1.3, te, ed, n=10, tip=.02, bev=.3, core=(li, .56, .68, .1, .9, "vein"))
        w.blade([(s * 12.6, 38.6), (s * 13, 34), (s * 11.6, 28.4)], [(s * 5.4, 34.4), (s * 7.4, 32), (s * 11.6, 28.4)], 1.0, st, ed, True, n=7, bev=.24)
    w.part("crown"); w.turned([(2.6, 39.6), (3.0, 42), (2.4, 45.6), (1.3, 47), (.05, 49.4)], gold, 8, squash=.8)
    w.part("ring"); w.tube("ring", [(1.9 * math.cos(t / 10 * 6.2832), -22.9 + 1.9 * math.sin(t / 10 * 6.2832), 0) for t in range(11)], .42, ir, 6, sub=1, cap=False); w.collar(-21.6, 1.2, 1.7, gold)
    w.part("chain")
    for i in range(13):                                                          # closed links on a spiral round the shank, flat and upright in turn
        a, y = i * .8, 20.8 + i * 1.3; n = (math.cos(a), 0, math.sin(a)); q = math.hypot(2.25 * .8, 1.3); t = (-n[2] * 1.8 / q, 1.3 / q, n[0] * 1.8 / q)
        b = (-n[2] * 1.3 / q, -1.8 / q, n[0] * 1.3 / q); u = n if i % 2 else b; r = 2.45 if i % 2 else 2.2
        w.tube("link", [(r * n[0] + t[0] * h + u[0] * k, y + t[1] * h + u[1] * k, r * n[2] + t[2] * h + u[2] * k) for h, k in ((-1.35, 0), (-.8, .7), (.8, .7), (1.35, 0), (.8, -.7), (-.8, -.7), (-1.35, 0))], .3, ir, 4, sub=1, cap=False)


def agares(w):                                                                   # a harpoon: barbs swept back, driven out of a crocodile's jaws, its line coiled on the haft
    grn, gold, st, ed, li, bn, rp = m("croc", (42, 104, 80), scales=(1.1, 1.0)), m("gold", (186, 160, 84)), steel((134, 172, 160)), edge(), glow((70, 255, 190), (222, 255, 242)), horn((226, 216, 184)), m("rope", (170, 142, 92), metallic=0, rough=.8)
    w.part("haft"); w.turned([(1.0, -13), (1.05, 6), (1.05, 25)], m("haft", (50, 74, 62))); w.grip(.8, 10.8, 1.14, hide((44, 60, 48)), gold, 5)
    for y in (-.4, 10.8): w.collar(y, 1.2, 1.55, gold)
    w.part("line"); w.spin(13, 19.4, 1.4, .42, rp, 6, 5, step=7)
    w.part("jaws"); w.turned([(1.2, 20.6), (2.3, 22.4), (2.5, 25), (2.0, 27)], grn, 8, squash=.85)
    for s in (-1, 1):
        w.blade([(s * 2.4, 24.6), (s * 3.3, 28), (s * 2.9, 32.6), (s * 1.7, 35)], [(s * .5, 25.4), (s * 1.4, 28.6), (s * 1.5, 32), (s * 1.7, 35)], 1.35, grn, grn, n=6, bev=.3, spine=1.0)
        for i in range(4): w.tube("tooth", [(s * (1.6 - i * .02), 28 + i * 1.6, .7), (s * .75, 28.3 + i * 1.6, .8)], [.42, .04], bn, 4, sub=1); w.tube("tooth", [(s * (1.6 - i * .02), 28 + i * 1.6, -.7), (s * .75, 28.3 + i * 1.6, -.8)], [.42, .04], bn, 4, sub=1)
        for g in (1, -1): w.gem((s * 1.45, 24.4, g * 1.6), .62, li, (s * .45, 0, g), long=.8)
    w.part("blade"); w.turned([(.75, 26), (.7, 40)], st, 6); w.blade([(-1.2, 37), (-1.9, 40.5), (0, 50)], [(1.2, 37), (1.9, 40.5), (0, 50)], .9, st, ed, True, n=7, core=(li, .42, .58, .05, .7, "line"))
    for s in (-1, 1): w.blade([(s * .5, 44), (s * 3.6, 40.4), (s * 6.2, 34.4)], [(s * .5, 39.6), (s * 2.6, 38), (s * 6.2, 34.4)], .65, st, ed, n=7)
    w.part("butt"); w.turned([(1.0, -13), (1.7, -13.8), (1.2, -15), (.05, -16)], gold, 6)


def crocell(w):                                                                  # a frost staff: grown crystals held by silver icicle claws, rime climbing the haft
    wh, sil, ice, ed, li = m("haft", (150, 178, 196)), m("silver", (200, 214, 226)), m("ice", (128, 196, 232), rough=.12, metallic=.3, dark=.45, bump=.05), edge((240, 250, 255)), glow((120, 220, 255), (240, 252, 255), 1.8)
    w.part("haft"); w.turned([(1.0, -9.6), (1.05, 10), (1.05, 27)], wh); w.grip(5, 15, 1.12, hide((70, 104, 130)), sil, 5)
    for y in (3.8, 15, 25): w.collar(y, 1.2, 1.6, sil)
    w.part("crystal")
    def shard(x0, y0, x1, y1, r, z0=0.0, z1=0.0, mat=ice):
        a, b = (x0, y0, z0), (x1, y1, z1); p = lambda t: tuple(a[i] + (b[i] - a[i]) * t for i in range(3)); o = w.tube("shard", [p(0), p(.12), p(.68), p(1)], [r * .7, r, r * .92, .03], mat, 6, sub=1)
        for q in o.data.polygons: q.use_smooth = False
    shard(0, 27, .3, 44, 2.4); shard(-1.2, 28, -5.2, 38.6, 1.6); shard(1.2, 28, 4.6, 36.8, 1.5); shard(.2, 28, 1.6, 36, 1.3, 1.4, 4.2); shard(-.2, 28, -1.8, 36.8, 1.3, -1.4, -4.2); shard(-.8, 29, -2.6, 41, 1.1, .6, 1.8, li); shard(1.0, 29, 2.8, 40, 1.0, -.6, -1.6, li)
    w.part("claws"); w.turned([(1.3, 26), (2.4, 27.2), (2.7, 28.6), (2.2, 29.8)], sil, 8)
    for k in range(5): a = k * 1.2566 + .3; c, z = math.cos(a), math.sin(a); w.tube("claw", [(c * 2.2, 28, z * 2.2), (c * 3.8, 25.6, z * 3.8), (c * 4.0, 21.6 - k % 2 * 1.6, z * 4.0)], [.7, .55, .04], ice, 5, sub=2)
    w.part("rime")
    for y, a in ((17.5, .3), (19.6, 2.2), (21.4, 4.2), (0, 1.0), (-2.6, 3.4)): c, z = math.cos(a), math.sin(a); w.tube("rime", [(c * .8, y, z * .8), (c * 2.5, y + 2.4, z * 2.5)], [.75, .03], ice, 5, sub=1)
    w.part("butt"); shard(0, -9, 0, -12.7, 1.3)
    lt = glow((90, 200, 255), (160, 232, 255), .8)
    w.orbit("orb_shards", (0, 33, 0), (.2, 1, 0), 1.8)                           # splinters of ice hang about the crystal, frost light between them
    for k in range(6): a = k * 1.0472; c, z = math.cos(a), math.sin(a); y = 31 + (k * 5 % 6) * 1.1; shard(c * 7.4, y - 1.9, c * 7.7, y + 2.3, .62, z * 7.4, z * 7.7)
    w.orbit("orb_frost", (0, 33, 0), (-.16, 1, .14), -2.4)
    for k in range(6): a = k * 1.0472 + .5; w.mote((6.2 * math.cos(a), 29.4 + (k * 5 % 6) * 1.8, 6.2 * math.sin(a)), .42, lt, 2.0)


def vassago(w):                                                                  # a scythe: an anglerfish bites the great blade whose inner curve cuts, the lure hangs behind
    bone = horn((224, 226, 230))
    dk, sil, st, ed, li, fin = m("haft", (66, 78, 150), dark=.3), m("silver", (150, 166, 206)), steel((112, 142, 214)), edge(), glow((80, 140, 255), (214, 230, 255)), m("fin", (44, 70, 168), rough=.4, dark=.3)
    w.part("haft"); w.tube("haft", [(0, -11, 0), (.7, 0, 0), (0, 14, 0), (-.7, 28, 0), (0, 38, 0)], [1.0, 1.05, 1.05, 1.1, 1.4], dk, 8, sub=3); w.grip(-.4, 9.6, 1.35, hide((30, 32, 62)), sil, 5)
    w.part("blade"); w.blade([(-1, 34.6), (-8, 34.8), (-14.8, 31.4), (-20.4, 24.6), (-24.6, 12.6)], [(-1, 40.4), (-8, 42.2), (-16.6, 38.6), (-22.6, 29.6), (-24.6, 12.6)], 1.15, st, ed, n=20, bev=.4, tip=.3, core=(li, .7, .8, .3, .92, "line"))
    w.part("jaw"); w.turned([(1.6, 32.8), (2.7, 34.6), (3.1, 38), (2.3, 41), (.6, 42.6)], dk, 8, squash=.85); w.collar(32.2, 1.4, 2.0, sil)
    w.blade([(1, 40.4), (-3.4, 40.8), (-7.6, 41.4)], [(1, 42.6), (-3.6, 42.9), (-7.6, 41.4)], 1.9, dk, dk, n=5, bev=.3); w.blade([(1.4, 31.8), (-3.4, 30.8), (-7.8, 33.2)], [(1.4, 35), (-3.2, 33.8), (-7.8, 33.2)], 1.9, dk, dk, n=5, bev=.3)
    w.leaf((2.2, 36.6, 0), (6.4, 35.2, 0), 2.4, .4, fin, sil, n=3)
    for g in (1, -1): w.gem((-1.0, 38.9, g * 2.35), 1.0, li, (-.3, 0, g), long=.9)
    for g in (1, -1):
        for i in range(4): w.tube("tooth", [(-2.2 - i * 1.4, 33.4, g * 1.4), (-2.5 - i * 1.4, 36.0 - i * .2, g * 1.5)], [.5, .04], bone, 4, sub=1); w.tube("tooth", [(-2.6 - i * 1.3, 41.2, g * 1.4), (-2.9 - i * 1.3, 38.9 + i * .2, g * 1.5)], [.45, .04], bone, 4, sub=1)
    w.part("lure"); w.tube("lure", [(1.4, 40, 0), (4.4, 41.6, 0), (5.2, 38.4, 0), (4.6, 34.6, 0)], [.5, .4, .32, .25], sil, 5, sub=3); w.turned([(.2, 32), (.95, 33), (.75, 34), (.2, 34.7)], li, 6, x=4.6)
    w.part("butt"); w.blade([(-.8, -10.4), (-1.8, -12.4), (.2, -14.3)], [(1.0, -10.4), (.8, -12.4), (.2, -14.3)], .6, st, ed, n=4); w.collar(-11.2, 1.2, 1.5, sil)


def furfur(w):                                                                   # a war horn the hand can carry: it curls up from the fist, the bell forward; silver bands with thunder let in
    pu, sil, li, dk = m("horn", (108, 74, 160), rough=.4, metallic=.1, ribs=1.8, dark=.3), m("silver", (196, 190, 214)), glow((190, 120, 255), (246, 230, 255)), m("inside", (34, 22, 52), metallic=0, rough=.9)
    from mathutils import Vector as V
    P = [(.6, -6.6, 0), (.1, -2, 0), (0, 4, 0), (1.6, 10, 0), (5.4, 15.2, 0), (10.6, 18.4, 0)]; B, d = P[-1], (.86, .51)
    w.part("horn"); w.tube("horn", P, [.9, 1.15, 1.5, 2.15, 3.0, 4.0], pu, 10, sub=3, cap=False)
    ring = lambda r, t, n=10: [(B[0] + d[0] * t + d[1] * r * math.cos(a / n * 6.2832), B[1] + d[1] * t - d[0] * r * math.cos(a / n * 6.2832), r * math.sin(a / n * 6.2832)) for a in range(n)]
    w.part("bell"); w.solid([[V(p) for p in ring(r, t)] for r, t in ((3.8, -.6), (4.6, .2), (5.1, 1.3), (4.4, 1.6), (3.2, -1.2), (.1, -3.0))], [sil, dk], lambda k: 0, caps=(False, True))
    w.gem((B[0] - d[0], B[1] - d[1], 0), 1.35, li, (d[0], d[1], 0))
    w.part("grip"); w.grip(-5.6, 1.6, 1.4, hide((50, 34, 70)), sil, 5)
    def band(at, t, r, wide):                                                    # a ring square to the horn, a line of light in its middle
        n = V((-t[1], t[0], 0)); t = V((*t, 0)); at = V(at); w.solid([[at + t * h + n * q * math.cos(a / 10 * 6.2832) + V((0, 0, q * math.sin(a / 10 * 6.2832))) for a in range(10)] for q, h in ((r * .9, -wide), (r, -wide * .6), (r, wide * .6), (r * .9, wide))], [sil], lambda k: 0)
        w.tube("light", [at + n * (r + .05) * math.cos(a / 20 * 6.2832) + V((0, 0, (r + .05) * math.sin(a / 20 * 6.2832))) for a in range(21)], .2, li, 4, True, sub=1, cap=False)
    w.part("band"); w.collar(1.8, 1.1, 1.85, sil, 10, .0); band((1.0, 8.4, 0), (.28, .96), 2.35, .75); band((4.5, 14.3, 0), (.66, .75), 3.15, .9)
    w.part("mouthpiece"); w.turned([(1.0, -6.4), (.85, -7.2), (1.6, -8.2), (1.3, -8.7)], sil, 8, x=.6)
    w.part("strap"); w.tube("strap", [(2.0, 8.2, 1.9), (4.0, 3.4, 1.4), (1.2, -4.6, 1.2)], .3, hide((74, 44, 60)), 5, sub=4)


def barbatos(w):                                                                 # a hunter's recurve bow of grown wood: belly away from the archer, string on the archer's side
    wd, bk, lf, bn, li, st = m("wood", (122, 80, 44), metallic=0, rough=.65, dark=.25), m("bark", (70, 48, 30), metallic=0, rough=.85), m("leaf", (66, 140, 54), metallic=0, rough=.55, dark=.3), horn((206, 190, 152)), glow((160, 255, 120), (240, 255, 214)), m("string", (232, 236, 214), metallic=0, rough=.6, clean=True)
    w.part("grip"); w.grip(-4.2, 4.2, 1.35, hide((58, 82, 40)), bn, 4)
    for s in (-1, 1):
        w.part("limb"); w.tube("limb", [(0, s * 3.8, 0), (-2.0, s * 8, 0), (-3.0, s * 14, 0), (-.6, s * 21, 0), (3.8, s * 26, 0), (4.4, s * 29, 0), (2.6, s * 30.8, 0)], [1.5, 1.6, 1.45, 1.2, .9, .7, .2], wd, 7, flat=.72, sub=3)
        w.collar(s * 4.6 - .7, 1.4, 1.95, bn)
        w.part("bark"); w.tube("vine", [(.9, s * 5, .8), (-1.4, s * 9, 1.5), (-4.0, s * 13, .2), (-2.6, s * 17, -1.4), (-.2, s * 20.4, .2)], [.5, .5, .45, .4, .1], bk, 5, sub=3)
        w.part("horns"); w.tube("horn", [(-2.8, s * 11, 0), (-5.4, s * 14, 0), (-6.2, s * 18.4, 0)], [.8, .6, .04], bn, 5, sub=3); w.tube("tine", [(-5.2, s * 13.6, 0), (-7.8, s * 14.4, 0)], [.55, .04], bn, 5, sub=1)
        w.part("leaves"); w.leaf((-.6, s * 20, .3), (-3.8, s * 25, 1.4), 1.3, .2, lf, bn, bow=.4, n=4); w.leaf((1.6, s * 23.6, 0), (-.8, s * 28.2, -1.2), 1.1, .2, lf, bn, n=4)
        w.part("string"); w.tube("string", [(4.3, s * 28.4, 0), (4.3, 0, 0)], .16, st, 4, sub=1, cap=False)
    w.part("sight"); w.gem((-1.5, 0, 0), .9, li, (-1, 0, 0), long=1.6)


def gusion(w):                                                                   # a rapier, light and close to the hand: a cup of poured silver, a water bow over the knuckles
    sil, st, ed, li, wa = m("silver", (194, 210, 226)), steel((150, 184, 214)), edge(), glow((90, 210, 255), (230, 250, 255)), m("water", (72, 140, 196), rough=.2, metallic=.6, dark=.35)
    w.part("grip"); w.grip(-21.4, -12.2, 1.25, hide((26, 50, 84)), sil, 5)
    w.part("pommel"); w.turned([(1.2, -21.2), (2.0, -22.2), (1.5, -23.4), (.05, -24.3)], sil, 6)
    w.part("blade"); w.blade([(-1.5, -10.4), (-1.3, 8), (-.95, 22), (0, 33.6)], [(1.5, -10.4), (1.3, 8), (.95, 22), (0, 33.6)], .75, st, ed, True, n=12, core=(li, .3, .7, .02, .62, "line"), tip=.1)
    w.part("guard"); w.turned([(1.5, -9.0), (2.0, -10.2), (3.8, -11.2), (4.5, -13.2), (4.1, -13.4), (3.2, -12.0), (1.2, -11.6)], sil, 10)
    w.tube("rim", [(4.5 * math.cos(a / 20 * 6.2832), -13.2, 4.5 * math.sin(a / 20 * 6.2832)) for a in range(21)], .34, wa, 5, sub=1, cap=False)
    for k in range(5):                                                           # waves running round the cup
        a = k * 1.2566; w.tube("wave", [(q * math.cos(a + b), y, q * math.sin(a + b)) for q, y, b in ((2.2, -10.2, 0), (3.1, -10.7, .35), (3.9, -11.3, .45), (4.3, -12.4, .3))], .2, li, 4, True, sub=3)
    w.tube("bow", [(-4.1, -12.8, 0), (-5.8, -15.2, 0), (-5.2, -19.2, 0), (-1.6, -22.2, 0)], [.8, .9, .85, .6], wa, 6, sub=3)
    w.tube("quillon", [(4.1, -12.6, 0), (6.2, -11.8, 0), (7.0, -9.6, 0), (5.7, -8.8, 0), (5.3, -10.0, 0)], [.8, .75, .65, .5, .05], wa, 6, sub=3)


def dantalion(w):                                                                # a scholar's staff: a grimoire open like a pair of wings, gold set into its covers, a quill as the point, a key at the foot
    from mathutils import Vector as V
    pu, gold, pg, li, cv, bl = m("haft", (92, 72, 142)), m("gold", (222, 172, 78)), m("page", (238, 228, 200), metallic=0, rough=.8, worn=(255, 250, 236), dark=.5), glow((190, 140, 255), (246, 236, 255)), m("cover", (66, 36, 124), metallic=.1, rough=.55, dark=.35), m("ribbon", (150, 34, 62), metallic=0, rough=.6)
    ink = m("ink", (62, 40, 84), metallic=0, rough=.9, clean=True)
    w.part("haft"); w.turned([(1.0, -8), (1.05, 10), (1.0, 27)], pu); w.grip(6.2, 16.2, 1.12, hide((48, 34, 74)), gold, 5)
    for y in (5, 16.2, 23.6): w.collar(y, 1.2, 1.6, gold)
    w.part("butt"); w.collar(-8.6, 1.1, 1.6, gold); w.tube("key", [(0, -8, 0), (0, -12.7, 0)], [.6, .55], gold, 6, sub=1)
    for y in (-11.9, -10.2): w.tube("bit", [(0, y, 0), (2.4 if y < -11 else 1.8, y, 0)], .5, gold, 4, sub=1)
    X, Y0, Y1 = 10.6, 27.6, 42.8; YM = (Y0 + Y1) / 2
    rise = lambda u: -1.0 + 3.4 * u                                             # the covers open toward the reader
    page = lambda u: rise(u * .95) + .35 + 1.5 * math.sin(math.pi * min(1, u * .9 + .14)) ** .7
    for s in (-1, 1):
        w.part("book")
        for mat, x1, y0, y1, top, bot in ((cv, X, Y0, Y1, lambda u: rise(u) + .3, lambda u: rise(u) - .3), (pg, X * .95, Y0 + .6, Y1 - .6, page, lambda u: rise(u * .95) + .25)):
            rows = []
            for i in range(8):
                u = i / 7; x = s * (x1 * u + .02); rows.append([V((x, y0, top(u))), V((x, y1, top(u))), V((x, y1, bot(u))), V((x, y0, bot(u)))])
            w.solid(rows, [mat], lambda k: 0)
        C = lambda a, b: (s * a, YM + b, rise(a / X) - .33)                      # a point on the cover, a across, b up from its middle
        T = lambda pts, r=.17, mt=gold, sub=1: w.tube("orn", [C(*p) for p in pts], r, mt, 4, True, sub=sub)
        for q, r in ((.75, .24), (1.35, .13)): T([(1.0 + q, -7.6 + q), (1.0 + q, 7.6 - q), (X - q, 7.6 - q), (X - q, -7.6 + q), (1.0 + q, -7.6 + q)], r)
        cx = (X + 1.0) / 2; circ = lambda r, n=24, a0=0, a1=6.2832: [(cx + r * math.cos(a0 + (a1 - a0) * k / n), r * math.sin(a0 + (a1 - a0) * k / n)) for k in range(n + 1)]
        T(circ(2.7), .2); T(circ(3.15), .1)
        for k in range(12): a = k * .5236; T([(cx + 3.2 * math.cos(a), 3.2 * math.sin(a)), (cx + (3.7 if k % 3 else 4.1) * math.cos(a), (3.7 if k % 3 else 4.1) * math.sin(a))], .12)
        T([(cx - 2.1, 0), (cx, 1.45), (cx + 2.1, 0)], .17, li, 6); T([(cx - 2.1, 0), (cx, -1.45), (cx + 2.1, 0)], .17, li, 6); T([(cx, .75), (cx, -.75)], .5, li)   # the all-seeing eye
        for v in (-1, 1):
            for h in (-1, 1):
                ex, ey = cx + h * 3.0, v * 5.0; T([(ex - h * (.2 + .13 * k) * math.cos(k * .7) * 1.0, ey + v * (.2 + .13 * k) * math.sin(k * .7) * .8) for k in range(11)], .12, gold, 2)          # scrolls
                T([(cx + h * 4.25, v * 6.3), (cx + h * 3.1, v * 6.3)], .32); T([(cx + h * 4.25, v * 6.3), (cx + h * 4.25, v * 5.1)], .32)                                              # corner plates
            T([(cx - .8, v * 5.3), (cx, v * 6.0), (cx + .8, v * 5.3), (cx, v * 4.6), (cx - .8, v * 5.3)], .13)
        Q = lambda a, b: (s * a, YM + b, page(a / (X * .95)) + .02)              # and on the page
        R = lambda pts, r=.09, mt=ink, sub=1: w.tube("ink", [Q(*p) for p in pts], r, mt, 4, True, sub=sub)
        R([(1.7, -6.1), (1.7, 6.1), (9.3, 6.1), (9.3, -6.1), (1.7, -6.1)], .08, gold)
        if s < 0:                                                                # one page holds the circle
            for r in (2.9, 2.35): R([(5.5 + r * math.cos(k / 24 * 6.2832), r * math.sin(k / 24 * 6.2832)) for k in range(25)], .13, li)
            for o in (0, math.pi): R([(5.5 + 2.35 * math.sin(o + k * 2.0944), 2.35 * math.cos(o + k * 2.0944)) for k in range(4)], .11, li)
            for v in (-1, 1): R([(3.0, v * 4.7), (8.0, v * 4.7)], .1); R([(3.8, v * 5.3), (7.2, v * 5.3)], .08)
        else:                                                                    # the other a scholar's hand
            for r in range(9):
                y, x, e = 5.0 - r * 1.22, 2.4, (8.7 if r % 4 != 3 else 6.4); pts = []
                while x < e: pts.append((x, y + (.24 if len(pts) % 2 else -.2) * (1 if (len(pts) * 7 + r) % 5 else 2))); x += .3
                R(pts, .1, li if r == 0 else ink)
        w.part("hands"); w.tube("arm", [(s * .8, 24.4, 0), (s * 4.6, 24.0, .2), (s * 7.4, 25.6, 1.0), (s * 7.6, 28.6, 1.7)], [.8, .8, .7, .45], gold, 6, sub=3)
    w.part("back"); w.tube("spine", [(0, 26, -1.0), (0, 43.4, -1.0)], [1.15, 1.15], cv, 8, sub=1)
    for y in (27.4, 31.6, 38.2, 42.4): w.tube("rib", [(1.25 * math.cos(a / 12 * 6.2832), y, -1.0 + 1.25 * math.sin(a / 12 * 6.2832)) for a in range(13)], .3, gold, 4, sub=1, cap=False)
    w.part("blade"); w.leaf((0, 42.6, -.6), (.6, 46.9, -.6), 1.2, .3, m("quill", (228, 220, 246), metallic=.1, rough=.5, dark=.4), gold, bow=.5, n=5)
    w.part("mark"); w.tube("mark", [(.7, 28.2, .9), (1.4, 25.2, 1.7), (.8, 22.0, 1.5), (1.8, 19.0, 1.6)], [.5, .75, .65, .05], bl, 4, flat=.25, sub=3)
    lt = glow((168, 92, 255), (206, 150, 255), .8)
    w.orbit("orb_circle", (0, 21.2, 0), (0, 1, 0), 2)                            # the circle he reads from turns round the staff, letters of light drift about the book
    w.ring(21.0, 3.6, .3, lt); w.ring(21.0, 5.0, .3, lt, 24)
    for k in range(6): a = k * 1.0472; c, z = math.cos(a), math.sin(a); w.tube("ray", [(c * 3.8, 21, z * 3.8), (c * 5.1, 21, z * 5.1)], .2, lt, 4, sub=1); w.mote((c * 6.1, 21, z * 6.1), .32, lt, 1.8)
    w.orbit("orb_letters", (0, 35, 0), (.22, 1, .1), -1.5)
    for k, (r, y) in enumerate(((12.4, 31), (12.0, 38), (12.8, 41), (12.2, 34.5))): a = k * 1.5708; w.mote((r * math.cos(a), y, r * math.sin(a)), .55, lt, 1.9)
    return {"book": 1.7}


def alloces(w):                                                                  # a knight's longsword: a lion's head for a guard, its mane swept outward, a paw for a pommel
    gold, st, ed, li, dk = m("gold", (204, 148, 56)), steel((186, 168, 140)), edge((255, 244, 214)), glow((255, 170, 50), (255, 240, 190)), m("bronze", (138, 82, 34))
    w.part("grip"); w.grip(-8.4, 0, 1.12, hide((98, 44, 20)), gold, 5)
    w.part("blade"); w.blade([(-2.5, 4), (-2.5, 20), (-2.3, 40), (-1.9, 46.5), (0, 53.5)], [(2.5, 4), (2.5, 20), (2.3, 40), (1.9, 46.5), (0, 53.5)], .9, st, ed, True, n=14, raw=True, bev=.26, core=(li, .43, .57, .04, .7, "runes"), tip=.1)
    w.part("guard"); w.turned([(1.6, -.4), (2.9, .8), (3.0, 3.2), (2.3, 5.2), (1.4, 6.4)], gold, 8, squash=.8)
    for g in (1, -1):                                                            # the face on both sides: muzzle, brow, burning eyes
        w.tube("muzzle", [(0, 3.4, g * 2.0), (0, 1.6, g * 3.0)], [1.0, 1.0], gold, 6, sub=1); w.tube("nose", [(0, 2.2, g * 3.3), (0, 1.5, g * 3.5)], [.6, .35], dk, 5, True, sub=1)
        for s in (-1, 1): w.gem((s * 1.25, 3.7, g * 2.05), .46, li, (s * .3, 0, g)); w.tube("ear", [(s * 1.6, 4.6, g * 1.2), (s * 2.6, 6.2, g * 1.4)], [.7, .1], gold, 5, sub=1)
    for s in (-1, 1):
        for i, (x, y) in enumerate(((8.6, 4.6), (8.0, 1.6), (6.0, -1.2), (6.4, 7.2))): w.tube("mane", [(s * 2.0, 2.6 - i * .4 + (2.6 if i == 3 else 0), 0), (s * x * .62, y * .8 + .9, 0), (s * x, y, 0)], [1.15, .9, .04], gold if i % 2 == 0 else dk, 5, sub=3)
    w.part("pommel"); w.turned([(1.2, -8.2), (2.0, -9.2), (1.8, -10.6), (.8, -11.2)], gold, 8)
    for k in range(4): a = k * 1.5708 + .785; w.tube("claw", [(math.cos(a) * 1.5, -10, math.sin(a) * 1.5), (math.cos(a) * 1.3, -11.7, math.sin(a) * 1.3)], [.55, .05], horn((234, 222, 196)), 4, sub=1)


def glasya_labolas(w):                                                           # the slaughter fang: one great ivory fang, sharpened, in a socket of blood iron; small fangs over the knuckles
    red, ir, ed, li, iv = m("blood", (138, 24, 26), dark=.3), m("iron", (112, 98, 108), dark=.3), m("edge", (246, 238, 220), rough=.35, metallic=.1, dark=.55), glow((255, 40, 40), (255, 190, 180)), m("ivory", (206, 188, 152), rough=.45, metallic=0, dark=.35, ribs=5.5)
    w.part("grip"); w.grip(-17, -6.4, 1.4, hide((70, 20, 22)), ir, 5)
    w.part("pommel"); w.turned([(1.4, -16.8), (2.2, -17.8), (1.9, -19.2), (.05, -20.6)], ir, 6)
    w.part("socket"); w.turned([(1.6, -6.8), (3.4, -5.4), (4.4, -2.6), (4.2, -.4), (3.6, .6)], red, 8, squash=.62)
    for x in (-3.0, 0, 3.0):
        for g in (1, -1): w.tube("prong", [(x, -1.6, g * 2.3), (x * 1.02, 2.2, g * 1.9), (x * .9, 5.6 - abs(x) * .4, g * 1.1)], [1.0, .8, .05], red, 5, sub=2)
    for g in (1, -1): w.gem((0, -3.2, g * 2.4), 1.05, li, (0, -.2, g))
    w.part("blade"); w.blade([(-3.4, -1), (-5.0, 7), (-4.8, 16), (-1.8, 24.6), (4.6, 30.4)], [(3.4, -1), (2.4, 7), (2.4, 14), (3.4, 22), (4.6, 30.4)], 1.45, iv, ed, n=16, bev=.36, tip=.4, core=(li, .62, .76, .16, .82, "vein"))
    w.part("knuckle"); w.tube("bow", [(-3.4, -4.6, 0), (-5.4, -7.6, 0), (-5.2, -13.4, 0), (-1.6, -17.6, 0)], [1.0, .95, .9, .8], ir, 6, sub=3)
    for y in (-7.4, -10.4, -13.4): w.tube("fang", [(-5.2, y, 0), (-6.8, y + .6, 0), (-8.0, y + 2.0, 0)], [.95, .7, .05], iv, 6, sub=2)


def belial(w):                                                                   # the hollow throne: a greatsword with an empty heart, a black crown for a guard
    blk, gold, st, ed, li = m("black", (86, 58, 76), dark=.3), m("gold", (184, 132, 56)), steel((92, 62, 78)), edge((250, 222, 230)), glow((255, 60, 120), (255, 206, 222))
    w.part("grip"); w.grip(-16.4, -6, 1.2, hide((58, 14, 30)), gold, 6)
    w.part("blade")
    for s in (-1, 1): w.blade([(s * 2.6, -3), (s * 4.8, 6), (s * 5.4, 22), (s * 4.4, 40), (0, 54.5)], [(s * .4, -3), (s * 2.4, 6), (s * 2.7, 22), (s * 1.6, 38), (0, 54.5)], .85, st, ed, n=14, bev=.42)
    w.part("heart"); w.blade([(-.5, 0), (-.7, 18), (0, 39)], [(.5, 0), (.7, 18), (0, 39)], .4, li, li, True, n=6)
    for y in (8.6, 26): w.tube("bridge", [(-3.4, y - 1, 0), (0, y, 0), (3.4, y - 1, 0)], [.5, .65, .5], gold, 5, sub=1)
    w.part("guard"); w.turned([(1.6, -6.4), (2.6, -5.4), (2.8, -3.4), (2.2, -2.2)], blk, 8, squash=.8)
    for s in (-1, 1):
        for x, y, r in ((9.0, 1.6, 1.15), (6.2, 4.6, .95), (3.4, 5.4, .8)): w.tube("crown", [(s * 1.6, -4.6, 0), (s * x * .86, -3.6, 0), (s * x, y, 0)], [r, r * .9, .04], gold if x > 8 else blk, 6, sub=3)
        w.tube("under", [(s * 1.8, -5, 0), (s * 5.0, -7.2, 0), (s * 4.4, -10.4, 0)], [.9, .7, .04], blk, 5, sub=3)
    for g in (1, -1): w.gem((0, -4.4, g * 2.1), 1.0, li, (0, 0, g), long=1.3, setting=gold)
    w.part("pommel"); w.turned([(1.3, -16.2), (2.0, -17.2), (1.4, -18.8), (.05, -20.2)], gold, 4)


def marchosias(w):                                                               # the wolf's gauntlet: a sleeve of plates over the whole forearm, the wolf's head on the back of the hand, four burning talons on the knuckles
    ir, fu, li, st, gold = m("iron", (128, 104, 100), dark=.3), m("fur", (158, 62, 38), metallic=.2, rough=.6, dark=.35), glow((255, 90, 30), (255, 220, 140)), horn((226, 196, 160), 2.2), m("gold", (200, 134, 62))
    c = -2.45                                                                    # the arm lies in x -4.9..0, z -2.5..2.5, from the fist (y 0) back to the elbow (-y); -z is the back of the hand
    w.part("sleeve"); w.turned([(4.5, -12.2), (4.2, -8.6), (3.9, -4.4), (3.85, -1.6), (3.9, 1.4), (3.2, 2.6)], ir, 8, x=c)
    for y, r in ((-12.6, 4.9), (-7.6, 4.5), (-3.2, 4.25)): w.collar(y, 1.2, r, gold, 8, c)
    w.part("fur")
    for k in range(8): a = k * .7854 + .39; w.leaf((c + math.cos(a) * 4.1, -7.2, math.sin(a) * 4.1), (c + math.cos(a) * 5.5, -11.8 + (k % 2) * .9, math.sin(a) * 5.5), 1.7, .45, fu, gold, n=3, face=90 - math.degrees(a))
    w.part("wolf"); w.tube("skull", [(c, -4.6, -4.2), (c, -2.0, -5.0), (c, .8, -5.0), (c, 3.6, -4.4), (c, 4.8, -4.0)], [2.3, 2.6, 2.1, 1.35, .9], fu, 8, sub=1, flat=.8)
    w.turned([(.7, 4.4), (.8, 5.0), (.3, 5.5)], ir, 6, x=c, z=-4.3)
    for s in (-1, 1):
        w.gem((c + s * 1.35, -.2, -6.5), .62, li, (s * .55, .25, -1), long=.7); w.tube("ear", [(c + s * 1.6, -3.0, -5.6), (c + s * 2.6, -5.6, -7.0), (c + s * 3.0, -7.8, -7.6)], [1.25, .85, .05], fu, 5, sub=1)
        w.tube("fang", [(c + s * 1.0, 3.2, -4.6), (c + s * 1.3, 4.6, -3.2)], [.45, .04], st, 4, sub=1)
    w.part("fingers"); X = (-5.3, -3.4, -1.5, .4)
    for i, x in enumerate(X): w.tube("finger", [(x, .6, -2.2), (x, 3.2, -2.6), (x, 5.2, -1.9)], [1.15, 1.2, .95], ir, 6, sub=1); w.tube("knuckle", [(x, 1.4, -3.2), (x, 2.8, -3.7)], [.9, .55], gold, 5, sub=1)
    w.part("talon")
    for i, x in enumerate(X):
        f, L = (i - 1.5) * .9, (15.6, 17.8, 17.4, 15.0)[i]; P = [(x, 4.4, -2.1), (x + f * .5, 8.6, -3.1), (x + f, 13.2, -2.2), (x + f * 1.2, L, .9)]
        w.tube("talon", P, [1.0, .95, .62, .04], st, 6, sub=3); w.tube("ember", [(p[0], p[1], p[2] - r) for p, r in zip(P[:3], (1.0, .95, .62))], .26, li, 4, True, sub=5)
    w.part("thumb"); w.tube("thumb", [(1.2, -2.4, -.4), (2.8, .2, -.6), (3.4, 2.4, -.4)], [1.2, 1.15, .9], ir, 6, sub=1); w.tube("talon", [(3.3, 1.8, -.4), (4.6, 5.4, -.8), (4.4, 9.6, .8)], [.9, .75, .04], st, 6, sub=3)


def sitri(w):                                                                    # a golden bow of folded wings: long feathers sweep away from the archer, a leopard's eye at the hand
    gold, wh, li, st, ed = m("gold", (212, 164, 66)), m("feather", (244, 240, 226), metallic=.15, rough=.5, dark=.45), glow((255, 220, 120), (255, 252, 226)), m("string", (255, 246, 206), metallic=0, rough=.5, clean=True), edge()
    am = glow((255, 150, 30), (255, 214, 120), 1.6)
    w.part("grip"); w.grip(-4.4, 4.4, 1.35, hide((134, 84, 40)), gold, 4)
    for s in (-1, 1):
        w.part("limb"); w.tube("limb", [(0, s * 4, 0), (-2.6, s * 8.6, 0), (-3.4, s * 15, 0), (-1.0, s * 22, 0), (2.6, s * 28, 0), (4.6, s * 31.8, 0)], [1.6, 1.55, 1.3, 1.05, .8, .1], gold, 7, flat=.75, sub=3); w.collar(s * 4.8 - .7, 1.4, 2.0, gold)
        w.part("wing")
        for i in range(6):
            t = i / 5; x, y = -2.6 - 1.0 * math.sin(math.pi * t) + 2.4 * t * t, 8 + 14 * t; w.leaf((x, s * y, 0), (x - 6.4 + 2.2 * t, s * (y + 4.6 + 1.6 * t), 0), 1.35 - .3 * t, .26, wh, gold, bow=-.8 * s, n=4)
        w.part("string"); w.tube("string", [(4.2, s * 31, 0), (4.2, 0, 0)], .16, st, 4, sub=1, cap=False)
    w.part("eye")
    for g in (1, -1):
        for y in (6.9, -6.9): w.gem((-1.2, y, g * 1.0), .55, am, (0, 0, g), long=1.6)
    w.tube("beak", [(-1.2, 1.6, 0), (-3.6, 0, 0), (-1.2, -1.6, 0)], [.7, .5, .7], gold, 5, sub=1)


def bifron(w):                                                                   # a ghost glaive with two heads: the blades answer each other, a face of iron bears each of them
    pu, sil, st, ed, li, ir = m("haft", (62, 48, 118)), m("silver", (164, 158, 196)), steel((116, 98, 186)), edge(), glow((150, 100, 255), (236, 224, 255)), m("iron", (82, 78, 108))
    c = 9.25; w.part("haft"); w.turned([(1.0, -12), (1.05, 4), (1.0, 29)], pu); w.grip(-2, 10, 1.14, hide((40, 32, 72)), sil, 6)
    for y in (-3.2, 10): w.collar(y, 1.2, 1.55, sil)
    for s, r, L in ((1, 28, 19), (-1, -9.5, 19)):
        Y = lambda t: r + s * t; w.part("blade")
        w.blade([(-1.4, Y(1)), (-4.2, Y(5)), (-3.6, Y(10)), (-4.6, Y(14)), (.8, Y(L))], [(1.4, Y(1)), (.4, Y(6)), (.8, Y(10.6)), (-.2, Y(14)), (.8, Y(L))], .85, st, ed, n=12, bev=.4, core=(li, .6, .74, .08, .86, "runes"))
        w.blade([(1.0, Y(3)), (4.4, Y(6.4)), (4.0, Y(12.4))], [(1.0, Y(6)), (2.6, Y(8)), (4.0, Y(12.4))], .5, ir, ed, n=5)
        w.part("mask"); w.turned([(1.3, Y(-2.6)), (2.2, Y(-1.2)), (2.3, Y(1)), (1.5, Y(2.6))], ir, 8, squash=.85)
        for g in (1, -1):
            for q in (-1, 1): w.gem((q * .85, Y(.2), g * 1.8), .46, li, (q * .2, 0, g), long=.6)
        for q in (-1, 1): w.tube("horn", [(q * 1.7, Y(0), 0), (q * 3.8, Y(-1.6), 0), (q * 4.2, Y(-5), 0)], [.75, .6, .04], sil, 5, sub=3)


def bael(w):                                                                     # the king's claymore: broad and straight, a crown clasps its root, rubies on the points
    gold, st, ed, li, ru, ve = m("gold", (206, 160, 64)), steel((168, 166, 176)), edge(), glow((255, 224, 120), (255, 250, 220)), glow((230, 30, 60), (255, 150, 160), 1.6), m("velvet", (112, 18, 38), metallic=0, rough=.8)
    w.part("grip"); w.grip(-9.4, .4, 1.2, hide((104, 18, 34)), gold, 5)
    w.part("blade"); w.blade([(-4.2, 3), (-3.8, 10), (-3.9, 30), (-4.9, 43), (0, 54.5)], [(4.2, 3), (3.8, 10), (3.9, 30), (4.9, 43), (0, 54.5)], 1.05, st, ed, True, n=14, raw=True, bev=.22, core=(li, .45, .55, .1, .82, "runes"), tip=.16)
    w.part("crown"); w.turned([(1.6, .2), (2.2, 1.2), (5.0, 2.2), (5.4, 3.6), (5.1, 5.2)], gold, 10, squash=.52); w.turned([(4.9, 3.0), (5.6, 3.4), (5.6, 4.2), (4.9, 4.6)], ve, 10, squash=.53)
    for k in range(10):
        a = k * .62832; c, z = math.cos(a), math.sin(a) * .52; h = 10.4 if k % 5 == 0 else 8.6; w.tube("point", [(c * 5.0, 4.8, z * 5.0), (c * 5.6, 6.6, z * 5.6), (c * 6.2, h, z * 6.0)], [.95, .8, .05], gold, 5, sub=1)
    for s in (-1, 1): w.tube("arm", [(s * 3.6, 2.6, 0), (s * 7.2, 1.4, 0), (s * 9.0, -1.2, 0)], [1.0, .85, .1], gold, 6, sub=3)
    for g in (1, -1): w.gem((0, 3.8, g * 2.85), .95, ru, (0, 0, g), long=1.2)
    w.part("pommel"); w.turned([(1.3, -9.2), (2.2, -10.4), (1.9, -11.6), (.6, -12.3)], gold, 6)


def shax(w):                                                                     # a war fan: nine steel feathers opened from one rivet, a dove's wing for a guard, a silk tassel
    sil, wh, st, ed, li, si = m("silver", (190, 190, 210)), m("feather", (226, 228, 242), metallic=.35, rough=.4, dark=.4), steel((160, 166, 196)), edge(), glow((170, 180, 255), (244, 246, 255)), m("silk", (118, 112, 168), metallic=0, rough=.7)
    w.part("grip"); w.grip(-21, -11, 1.25, hide((74, 72, 104)), sil, 5)
    w.part("guard"); w.turned([(1.4, -11), (2.5, -9.8), (2.6, -7.8), (1.6, -6.4)], sil, 8, squash=.8)
    for s in (-1, 1):
        for x, y in ((6.4, -9.6), (5.4, -12.4)): w.leaf((s * 1.4, -9), (s * x, y), 1.1, .3, wh, sil, bow=-.6 * s, n=4)
    w.part("blade"); n = 9; o = (0, -8.4)
    for i in range(n):
        a = math.radians(-66 + 132 * i / (n - 1)); d, q = (math.sin(a), math.cos(a)), (math.cos(a), -math.sin(a)); L = 32.6 - 7.4 * (abs(i - 4) / 4) ** 1.6; p = lambda r, t: (o[0] + d[0] * r - q[0] * t, o[1] + d[1] * r - q[1] * t)
        w.blade([p(4, .3), p(12, 1.5), p(L * .72, 2.9), p(L * .9, 2.5), p(L, 0)], [p(4, -.3), p(12, -1.5), p(L * .72, -2.9), p(L * .9, -2.5), p(L, 0)], .42, wh if i % 2 else st, ed, True, n=6, bev=.2, z=.34 * (1 if i % 2 else -1), core=(li, .46, .54, .1, .8, "line"))
    w.part("rivet")
    for g in (1, -1): w.gem((0, -8.6, g * 2.1), .85, li, (0, 0, g))
    w.part("tassel"); w.turned([(1.2, -21), (1.7, -22), (1.0, -23)], sil, 6); w.tube("tassel", [(0, -22.6, 0), (.7, -23.4, 0), (.2, -24.3, 0)], [.8, 1.0, .5], si, 6, sub=1)


def buer(w):                                                                     # a healer's crook: a fern unrolling at the top, seed bells hanging in it, moss-bound hand
    wd, gr, lf, li, gold = m("wood", (108, 82, 40), metallic=0, rough=.7, dark=.25), m("stem", (92, 138, 44), metallic=0, rough=.55, dark=.3), m("leaf", (134, 188, 56), metallic=0, rough=.5, dark=.35), glow((220, 255, 110), (252, 255, 214)), m("gold", GOLD)
    w.part("haft"); w.tube("trunk", [(0, -10, 0), (.5, -2, 0), (-.4, 8, .2), (.3, 18, 0), (0, 27, 0)], [1.25, 1.15, 1.1, 1.15, 1.3], wd, 8, sub=3); w.grip(6, 16, 1.4, hide((62, 86, 36)), gold, 5); w.spin(17.4, 27, 1.35, .38, gr, 2.5, 5)
    w.part("crook"); c = (-.8, 38.6); P = []
    for i in range(15): a = math.radians(-60 + 46 * i); r = 7.6 * (1 - i / 17.5); P.append((c[0] + math.cos(a) * r, c[1] + math.sin(a) * r, 0))
    w.tube("crook", [(0, 26, 0), (.9, 29, 0)] + P, [1.35, 1.35] + [1.35 - .065 * i for i in range(15)], gr, 7, sub=2)
    w.part("leaves")
    for i in range(0, 9):
        a = math.radians(-60 + 46 * i * .82); r = 7.6 * (1 - i * .82 / 17.5); d = (math.cos(a), math.sin(a)); w.leaf((c[0] + d[0] * (r + .8), c[1] + d[1] * (r + .8)), (c[0] + d[0] * (r + 4.0) - d[1] * 1.6, c[1] + d[1] * (r + 4.0) + d[0] * 1.6), 1.0, .22, lf, gold, n=3) if r > 4.4 else None
    w.part("seeds")
    for x, y0, y1 in ((-4.4, 33.4, 29.4), (-7.2, 35, 32)): w.tube("stalk", [(x, y0, 0), (x - .2, y1, 0)], .2, gr, 4, sub=1); w.turned([(.15, y1 - 1.9), (.8, y1 - 1.3), (.75, y1 - .3), (.3, y1 + .3)], li, 6, x=x - .2)
    w.part("butt")
    for k in range(3): a = 2.094 * k; w.tube("root", [(math.cos(a) * .6, -9.4, math.sin(a) * .6), (math.cos(a) * 1.4, -11, math.sin(a) * 1.4), (math.cos(a) * .4, -12.6, math.sin(a) * .4)], [.65, .5, .05], wd, 5, sub=2)
    lt = glow((170, 255, 80), (214, 255, 150), .8)
    w.orbit("orb_leaves", (-.8, 36, 0), (.12, 1, 0), 1.6)                        # healing leaves and seed lights circle the crook
    for k in range(4): a = k * 1.5708; c, z = math.cos(a), math.sin(a); y = 30.6 + (k * 3 % 4) * 3.0; w.leaf((-.8 + c * 10.6, y, z * 10.6), (-.8 + c * 10.8 - z * 3.8, y + 1.4, z * 10.8 + c * 3.8), 1.25, .2, lf, gold, bow=.3, n=3)
    w.orbit("orb_seeds", (-.8, 36, 0), (-.15, 1, .1), -2.2)
    for k in range(6): a = k * 1.0472 + .5; w.mote((-.8 + 9.4 * math.cos(a), 30 + (k * 5 % 6) * 2.4, 9.4 * math.sin(a)), .55, lt, 1.3)


def andrealphus(w):                                                              # a star lance: a fluted blue spire, a peacock's train of steel eyes swept back over the hand
    bl, gold, st, ed, li, te = m("blue", (38, 74, 164)), m("gold", GOLD), steel((116, 150, 216)), edge(), glow((90, 170, 255), (224, 242, 255)), m("train", (22, 116, 124), rough=.35, metallic=.6, dark=.3)
    w.part("haft"); w.turned([(1.05, -11), (1.1, 4), (1.2, 15)], bl); w.grip(-2, 9, 1.18, hide((26, 36, 78)), gold, 5)
    for y in (-3.2, 9): w.collar(y, 1.2, 1.65, gold)
    w.part("blade"); w.blade([(-2.7, 16), (-2.5, 26), (-1.5, 44), (0, 61)], [(2.7, 16), (2.5, 26), (1.5, 44), (0, 61)], 1.5, st, ed, True, n=12, bev=.24, core=(li, .43, .57, .03, .74, "runes"), tip=.05)
    w.part("train")
    for i, (a, L) in enumerate(((-84, 8.6), (-56, 10.6), (-28, 11.6), (28, 11.6), (56, 10.6), (84, 8.6))):
        q = math.radians(a); d = (math.sin(q), -math.cos(q)); z = (.7, 0, -.7)[i % 3] * (1 if i < 3 else -1); e = (d[0] * L, 17.4 + d[1] * L)
        w.leaf((d[0] * 1.6, 17.4 + d[1]), e, 1.75, .34, te, gold, n=5, z=z)
        for g in (1, -1): w.gem((d[0] * L * .74, 17.4 + d[1] * L * .74, z + g * .2), .62, li, (0, 0, g), long=1.4)
    w.part("collar"); w.turned([(1.4, 13.6), (2.6, 15.2), (3.2, 17.4), (2.8, 19.4), (2.0, 20.6)], gold, 8, squash=.8)
    for g in (1, -1): w.tube("crest", [(0, 18, g * 2.2), (0, 21.6, g * 2.9), (0, 25.6, g * 1.9)], [.8, .6, .05], gold, 5, sub=3)
    w.part("butt"); w.turned([(1.1, -10.8), (1.8, -11.8), (1.2, -13.2), (.05, -14.8)], gold, 6)


def kimaris(w):                                                                  # a black knight's lance: a long six-sided spire, a warhorse's head before the hand, its mane streaming
    blk, sil, ed, li, st, ma = m("black", (98, 82, 118), dark=.3), m("silver", (150, 140, 170)), edge((240, 224, 246)), glow((255, 70, 120), (255, 206, 220)), steel((120, 96, 148)), m("mane", (112, 62, 134), rough=.5, metallic=.3, dark=.3)
    w.part("haft"); w.turned([(1.15, -12), (1.2, 4), (1.4, 14)], blk); w.grip(-3, 9, 1.28, hide((58, 28, 56)), sil, 6)
    for y in (-4.2, 9): w.collar(y, 1.2, 1.75, sil)
    w.part("blade"); w.turned([(3.0, 19), (2.7, 24), (1.9, 40), (1.0, 53), (.04, 62)], st, 6, flat=True)
    for k in range(3): a = k * 2.0944 + .5236; w.tube("ridge", [(math.cos(a) * 2.95, 20, math.sin(a) * 2.95), (math.cos(a) * 1.86, 40, math.sin(a) * 1.86), (math.cos(a) * .3, 60, math.sin(a) * .3)], [.34, .28, .1], ed, 4, sub=1)
    w.spin(21, 52, 2.0, .3, li, 3, 4, detail=True, taper=None)
    w.part("vamplate"); w.turned([(1.6, 12.6), (3.6, 14), (4.4, 16.4), (3.6, 19), (2.9, 20)], blk, 8); w.collar(18.4, 1.2, 3.6, sil)
    w.part("horse"); w.tube("neck", [(-2.4, 14, 0), (-5.6, 16.6, 0), (-7.4, 21, 0), (-8.0, 23.4, 0)], [2.0, 2.1, 1.75, 1.5], blk, 7, flat=.7, sub=2); w.tube("head", [(-7.0, 24.2, 0), (-9.4, 23.4, 0), (-11.8, 20.2, 0), (-12, 18.8, 0)], [1.3, 1.6, 1.15, .9], blk, 7, flat=.75, sub=2)
    for g in (1, -1): w.tube("ear", [(-7.4, 24.8, g * .7), (-6.8, 27.2, g * .9)], [.6, .05], blk, 5, sub=1); w.gem((-9.0, 23.8, g * 1.15), .5, li, (0, 0, g), long=.8)
    w.tube("bridle", [(-10.6, 23.2, 0), (-10.4, 21.6, 1.1), (-10.8, 19.8, 0)], .28, sil, 4, True, sub=2)
    for i, (x, y, tx, ty) in enumerate(((-6.8, 24.8, -4.2, 31.2), (-6.2, 22.4, -2.9, 28.0), (-5.2, 19.8, -2.4, 24.8), (-3.8, 17.4, -1.6, 21.6))): w.leaf((x, y), (tx, ty), 1.25, .5, ma, sil, bow=.7, n=4, z=1.0 * (-1) ** i)
    w.part("butt"); w.turned([(1.3, -11.8), (2.1, -13), (1.5, -14.8), (.05, -16.7)], sil, 6)


def amdusias(w):                                                                 # an alicorn rapier: the unicorn's twisted horn for a blade, a strung lyre for a guard
    pe, gold, li, sil, ed = m("horn", (232, 212, 238), rough=.3, metallic=.25, dark=.4), m("gold", (206, 164, 84)), glow((255, 130, 255), (255, 232, 255)), m("silver", (206, 192, 220)), edge()
    w.part("grip"); w.grip(-8.4, 1, 1.1, hide((112, 62, 134)), gold, 5)
    w.part("blade"); rings = []
    from mathutils import Vector as V
    for i in range(23):
        t = i / 22; r = 1.75 * (1 - t) ** .8 + .03; a = t * 9.4; rings.append([V((r * (1 if k % 2 == 0 else .62) * math.cos(a + k * 1.0472), 7.6 + 35.3 * t, r * (1 if k % 2 == 0 else .62) * math.sin(a + k * 1.0472))) for k in range(6)])
    w.solid(rings, [pe, ed], lambda k: 0)
    w.tube("glow", [(math.cos(i / 40 * 9.4 + .52) * (1.75 * (1 - i / 44) ** .8) * .66, 8 + 31 * i / 40, math.sin(i / 40 * 9.4 + .52) * (1.75 * (1 - i / 44) ** .8) * .66) for i in range(41)], .26, li, 4, True, sub=1)
    w.part("lyre"); w.turned([(1.5, .8), (2.4, 1.8), (1.9, 3.2)], gold, 8)
    for s in (-1, 1): w.tube("arm", [(s * 1.4, 2.2, 0), (s * 4.8, 2.8, 0), (s * 6.0, 6.2, 0), (s * 4.4, 9.4, 0), (s * 5.4, 12.6, 0), (s * 7.4, 12.4, 0), (s * 7.0, 11, 0)], [.95, .95, .85, .75, .65, .5, .1], gold, 6, sub=3)
    w.tube("yoke", [(-4.6, 9.8, 0), (0, 9.2, 0), (4.6, 9.8, 0)], [.55, .7, .55], gold, 6, sub=2); w.turned([(1.6, 7), (2.3, 8), (2.2, 9.4), (1.7, 10.4)], gold, 8)
    for x in (-3.6, -2.7, 2.7, 3.6): w.tube("string", [(x, 3, 0), (x, 9.6, 0)], .13, li, 4, sub=1)
    w.part("bow"); w.tube("bow", [(-4.2, 2.6, 0), (-5.4, -1, 0), (-4.2, -5.6, 0), (-1.2, -8.6, 0)], [.6, .6, .55, .5], sil, 6, sub=3)
    w.part("pommel"); w.turned([(1.2, -8.2), (1.9, -9.2), (.9, -10.7)], gold, 6)


def decarabia(w):                                                                # a pincer: a great serrated claw and a small one that closes on it, a starfish on the joint
    sh, gold, ed, li, st, pa = m("shell", (190, 108, 52), scales=(1.6, 1.6), metallic=.25, rough=.4), m("gold", (206, 164, 92)), edge((255, 246, 218)), glow((255, 220, 110), (255, 250, 214)), steel((206, 168, 112)), m("pale", (238, 214, 166), metallic=.1, rough=.5, dark=.45)
    w.part("grip"); w.grip(-9, 0, 1.4, hide((106, 66, 34)), gold, 5); w.collar(-10, 1.3, 2.0, gold)
    w.part("joint"); w.turned([(1.6, -.4), (3.4, 1), (4.2, 3.6), (3.6, 6.4), (2.2, 7.6)], sh, 8, squash=.75)
    def jaw(back, inn, bite, th):
        w.blade(inn, back, th, sh, ed, n=13, bev=.24, spine=.8, back=pa)
        for (x, y), (tx, ty) in bite: w.tube("tooth", [(x, y, 0), (tx, ty, 0)], [.85, .05], ed, 5, sub=1)
    w.part("blade")
    jaw([(-3.0, 3.4), (-7.8, 8), (-9.4, 16), (-7.0, 24), (.4, 30.5)], [(-.4, 5.6), (-2.6, 10), (-3.4, 16.4), (-1.6, 23.6), (.4, 30.5)], (((-2.9, 11), (-.6, 12)), ((-3.6, 15), (-1.0, 16)), ((-3.2, 19), (-.8, 20))), 1.5)
    jaw([(3.2, 3.8), (7.0, 8), (8.0, 14), (6.0, 19.6), (2.0, 23.4)], [(.8, 5.8), (2.8, 9.6), (3.6, 14), (3.0, 18.6), (2.0, 23.4)], (((3.2, 11.4), (1.4, 12.4)), ((3.7, 15), (1.8, 15.8))), 1.25)
    w.part("spines")
    for x, y, tx, ty in ((-8.2, 11, -10.6, 12.6), (-9.0, 16, -11.4, 18.2), (7.6, 11, 9.8, 12.4)): w.tube("spine", [(x + (.9 if x < 0 else -.9), y, 0), (tx, ty, 0)], [1.0, .05], pa, 5, sub=1)
    w.part("star")
    for g in (1, -1):
        for k in range(5): a = 1.5708 + k * 1.2566; w.leaf((0, 3.4, g * 2.7), (math.cos(a) * 3.6, 3.4 + math.sin(a) * 3.6, g * 2.9), .9, .55, gold, None, n=2)
        w.gem((0, 3.4, g * 3.0), .75, li, (0, 0, g))


def seere(w):                                                                    # a horseman's sabre: long, curved, one clean edge; a winged knuckle guard, a streaming scarf
    gold, st, ed, li, wh, si = m("gold", (212, 176, 96)), steel((206, 208, 198)), edge((255, 255, 246)), glow((190, 255, 236), (250, 255, 252)), m("feather", (244, 242, 226), metallic=.15, rough=.5, dark=.45), m("silk", (72, 128, 112), metallic=0, rough=.7)
    w.part("grip"); w.grip(-26.4, -17, 1.15, hide((58, 92, 84)), gold, 5)
    w.part("blade"); w.blade([(-1.8, -15.4), (-2.6, -4), (-2.4, 12), (0, 27), (5.2, 38.5)], [(1.5, -15.4), (1.0, -4), (1.2, 12), (2.9, 24), (5.2, 38.5)], .8, st, ed, n=16, bev=.4, core=(li, .64, .74, .04, .78, "line"), tip=.1)
    w.part("guard"); w.turned([(1.4, -17), (2.4, -16), (2.2, -14.6), (1.4, -13.4)], gold, 8, squash=.8)
    w.tube("bow", [(-1.6, -15.8, 0), (-5.0, -16.6, 0), (-6.0, -20.6, 0), (-4.4, -25, 0), (-1.2, -27.2, 0)], [.8, .8, .75, .65, .55], gold, 6, sub=3)
    for x, y in ((7.2, -9.4), (7.8, -12.6), (6.6, -15.4)): w.leaf((1.2, -15.6), (x, y), 1.05, .3, wh, gold, bow=.8, n=4)
    for i in range(2): w.leaf((-3.4 - i * 1.4, -16.4 - i * 1.2), (-8.0, -13.4 - i * 3.0), .8, .26, wh, gold, bow=-.4, n=3)
    w.part("pommel"); w.turned([(1.2, -26.2), (1.9, -27.2), (1.0, -28.4)], gold, 6); w.tube("scarf", [(.4, -27.6, 0), (2.4, -28.4, .3), (4.4, -27, .5), (6.8, -28.4, .4), (9.0, -27.2, .2)], [.4, .8, .9, .75, .05], si, 4, flat=.25, sub=3)


def andromalius(w):                                                              # a seeker's spear: a serpent winds up the haft and holds the leaf blade in its jaws
    dk, sil, st, ed, li, sn, bn = m("haft", (44, 44, 88)), m("silver", (166, 172, 208)), steel((128, 134, 184)), edge(), glow((140, 160, 255), (232, 238, 255)), m("snake", (116, 128, 214), scales=(.8, .9), rough=.3, dark=.25), horn((232, 228, 214))
    w.part("haft"); w.turned([(.95, -10), (1.0, 8), (.95, 38)], dk); w.grip(4, 14, 1.08, hide((34, 32, 64)), sil, 5)
    for y in (2.8, 14): w.collar(y, 1.2, 1.5, sil)
    w.part("snake"); w.spin(-8.4, 2.6, 1.5, .6, sn, 2.2, 6, taper=lambda t: .1 + .9 * min(1, t * 2.2)); w.spin(15.4, 34, 1.65, .85, sn, 3.75, 7, phase=.6)
    w.part("head"); w.turned([(1.6, 33), (2.3, 35), (2.6, 37.4), (2.0, 39.4)], sn, 8, squash=.8)
    for s in (-1, 1):
        w.blade([(s * 2.4, 36.4), (s * 3.2, 39.4), (s * 2.2, 43)], [(s * .8, 37.4), (s * 1.6, 40), (s * 2.2, 43)], 1.2, sn, sn, n=5, spine=1.0); w.tube("fang", [(s * 1.9, 41.6, .9), (s * 1.3, 39.6, 1.1)], [.32, .03], bn, 4, sub=1)
        for g in (1, -1): w.gem((s * 1.3, 36.6, g * 2.0), .5, li, (s * .4, 0, g), long=.7)
        w.leaf((s * 1.8, 34.4), (s * 4.8, 31.4), 1.1, .35, sn, sil, n=4)
    w.part("blade"); w.blade([(-1.0, 38.6), (-2.7, 43.6), (-1.8, 49.4), (0, 55)], [(1.0, 38.6), (2.7, 43.6), (1.8, 49.4), (0, 55)], .85, st, ed, True, n=10, core=(li, .43, .57, .1, .76, "runes"))
    w.part("butt"); w.turned([(1.0, -9.8), (1.6, -10.8), (1.0, -12.2), (.05, -13.6)], sil, 6)


def haagenti(w):                                                                 # a bull's cleaver: a slab of copper steel with a straight chopping edge, great horns over the hand, the nose ring below
    cu, st, ed, li, bn, gold = m("copper", (168, 102, 52)), steel((156, 140, 128)), edge(), glow((255, 160, 70), (255, 232, 190)), horn((210, 192, 156), 1.3), m("gold", GOLD)
    w.part("grip"); w.grip(-13.6, -4, 1.35, hide((86, 50, 28)), cu, 5)
    w.part("blade"); w.blade([(-3.0, -.6), (-7.6, 4), (-8.6, 18), (-9.2, 30), (-7.6, 34)], [(2.4, -.6), (2.8, 6), (2.8, 18), (3.4, 30), (4.4, 36.5)], 1.15, st, ed, n=12, bev=.24, raw=True, tip=.01, spine=1.0, back=cu, core=(li, .7, .76, .1, .92, "runes"))
    for y in (6, 27): w.tube("rivet", [(1.2, y, -1.5), (1.2, y, 1.5)], .7, gold, 6, sub=1)
    w.part("bull"); w.turned([(1.7, -4.2), (2.9, -2.8), (3.3, -.6), (2.6, 1.6)], cu, 8, squash=.85)
    for g in (1, -1):
        w.tube("muzzle", [(0, -1.0, g * 2.2), (0, -3.6, g * 3.0)], [1.4, 1.1], cu, 6, sub=1)
        for s in (-1, 1): w.gem((s * 1.5, -.2, g * 2.7), .5, li, (s * .3, 0, g), long=.7)
    for s in (-1, 1): w.tube("horn", [(s * 2.4, -1.2, 0), (s * 6.4, -2.4, 0), (s * 9.4, -.4, 0), (s * 10, 3.6, 0)] if s > 0 else [(s * 2.4, -1.4, 0), (s * 6.4, -3.2, 0), (s * 9.6, -4.4, 0), (s * 10.6, -8.2, 0)], [1.5, 1.4, 1.0, .05], bn, 7, sub=3)
    w.part("ring"); w.collar(-14.4, 1.3, 1.9, gold); w.tube("ring", [(1.4 * math.cos(t / 8 * 6.2832), -15.5 + 1.5 * math.sin(t / 8 * 6.2832), 0) for t in range(9)], .38, gold, 5, sub=1, cap=False)


def furcas(w):                                                                   # an old knight's halberd: axe, spike and hook forged in one, a visored helm for a socket, a torn banner
    st, ed, sil, li, dk, cl = steel((146, 158, 178)), edge(), m("silver", (178, 188, 204)), glow((190, 230, 255), (250, 253, 255)), m("haft", (74, 82, 98)), m("cloth", (88, 104, 134), metallic=0, rough=.85)
    w.part("haft"); w.turned([(1.05, -13), (1.1, 6), (1.05, 32)], dk); w.grip(1.4, 11.6, 1.18, hide((62, 58, 66)), sil, 5)
    for y in (.2, 11.6, 27): w.collar(y, 1.2, 1.65, sil)
    w.part("blade"); w.blade([(-1.5, 38), (-1.9, 43), (0, 53)], [(1.5, 38), (1.9, 43), (0, 53)], .9, st, ed, True, n=7, core=(li, .43, .57, .08, .7, "runes"))
    w.blade([(-8.0, 25.2), (-13, 27.4), (-14.8, 33), (-13.4, 38.6), (-9.6, 42)], [(-7.9, 25.3), (-7.6, 28.6), (-7.0, 33), (-7.6, 37.8), (-9.5, 41.9)], .7, st, ed, n=12, bev=.55, tip=.25)
    w.blade([(-8.0, 29.6), (-8.0, 33), (-8.0, 36.4)], [(-1.4, 31.4), (-1.4, 33.4), (-1.4, 35.6)], .85, st, st, n=3, tip=.01, spine=1.0, bev=.2, core=(li, .3, .5, .1, .9, "runes"))
    w.part("hook"); w.blade([(1.4, 35.8), (6.4, 36.4), (10.8, 31.4)], [(1.4, 31.4), (5.6, 32.4), (10.8, 31.4)], .8, st, ed, n=7, back=ed)
    w.part("helm"); w.turned([(1.7, 29), (2.6, 30.4), (2.8, 34.6), (2.3, 37.2), (1.3, 39)], sil, 8)
    for g in (1, -1): w.tube("visor", [(-1.9, 34.4, g * 2.1), (0, 34.2, g * 2.75), (1.9, 34.4, g * 2.1)], .3, li, 4, True, sub=2); w.tube("crest", [(0, 31, g * 2.6), (0, 35.6, g * 3.1), (0, 39, g * 1.7)], [.4, .5, .1], sil, 5, sub=2)
    w.part("banner"); from_ = [(1.2, 26.4), (1.2, 17.6)]
    from mathutils import Vector as V
    rows = [[V((1.1 + 7.0 * u, 26.4 - 1.4 * u, 1.1 * math.sin(u * 5))), V((1.1 + 7.0 * u, 18.4 + (2.2 if i % 2 else -.6) * u, 1.1 * math.sin(u * 5 + .4))), V((1.1 + 7.0 * u, 18.4 + (2.2 if i % 2 else -.6) * u, 1.1 * math.sin(u * 5 + .4) - .22)), V((1.1 + 7.0 * u, 26.4 - 1.4 * u, 1.1 * math.sin(u * 5) - .22))] for i, u in enumerate((0, .2, .4, .6, .8, 1))]
    w.solid(rows, [cl], lambda k: 0); w.collar(17.2, 1.1, 1.5, sil)
    w.part("butt"); w.turned([(1.1, -12.8), (1.8, -13.8), (1.1, -15), (.05, -16.4)], sil, 6)


def balam(w):                                                                    # a trident of three flames: wavy blades, a ram, a bull and a man look out below them, a serpent's tail at the foot
    br, st, ed, li, bn, dk = m("bronze", (166, 92, 42)), steel((176, 132, 96)), edge((255, 238, 204)), glow((255, 130, 40), (255, 236, 176)), horn((196, 168, 128), 1.0), m("haft", (92, 46, 28))
    w.part("haft"); w.turned([(1.0, -9), (1.05, 10), (1.05, 32)], dk); w.grip(5.6, 15.6, 1.14, hide((98, 40, 20)), br, 5)
    for y in (4.4, 15.6, 28): w.collar(y, 1.2, 1.6, br)
    w.part("blade"); wav = lambda s, x0, y0, L, a, k: [(x0 + s * (1.7 * (1 - t) ** .6 + .0) + a * math.sin(t * k) * (1 - t * .5), y0 + L * t) for t in (0, .14, .28, .42, .56, .7, .84, 1)]
    w.blade(wav(-1, 0, 34, 24, .9, 11), wav(1, 0, 34, 24, .9, 11), .9, st, ed, True, n=16, core=(li, .4, .6, .03, .82, "vein"))
    for s in (-1, 1): w.blade([(s * 1.4, 33), (s * 5.4, 34.4), (s * 6.6, 38.4), (s * 5.4, 42.4), (s * 6.8, 46.4), (s * 5.6, 50.6)], [(s * 1.4, 36), (s * 3.4, 36.8), (s * 4.0, 39), (s * 3.2, 42.6), (s * 4.9, 46.6), (s * 5.6, 50.6)], .8, st, ed, n=14, core=(li, .5, .66, .2, .86, "vein"))
    w.part("heads"); w.turned([(1.4, 29.4), (2.5, 31), (2.8, 33.4), (2.0, 35.6)], br, 8)
    for s in (-1, 1): w.tube("horn", [(s * 2.2, 33, 0), (s * 4.6, 32.6, 0), (s * 5.8, 30, 0), (s * 4.4, 27.8, 0), (s * 3.0, 28.8, 0)], [1.0, .95, .75, .5, .05], bn, 6, sub=3)
    for g in (1, -1):
        w.tube("face", [(0, 34, g * 1.9), (0, 31, g * 2.9)], [1.15, .8], br, 6, sub=1)
        for s in (-1, 1): w.gem((s * .8, 33.2, g * 2.75), .4, li, (s * .3, 0, g), long=.7); w.tube("bull", [(s * 1.0, 34.6, g * 2.0), (s * 2.0, 36.6, g * 3.0)], [.5, .04], bn, 5, sub=1)
    w.part("butt"); w.tube("tail", [(0, -8.4, 0), (1.0, -9.8, 0), (-.8, -11.2, 0), (.6, -12.7, 0)], [1.05, .85, .6, .04], br, 6, sub=3)


def camio(w):                                                                    # a raven's quill as tall as a man: a black vane with a cutting nib, the bird's skull where it joins the haft
    blk, sil, li, bn, st, ed, fe = m("haft", (44, 50, 64)), m("silver", (148, 162, 188)), glow((110, 180, 255), (228, 242, 255)), horn((214, 212, 204)), steel((78, 92, 116)), edge(), m("vane", (38, 46, 66), rough=.35, metallic=.5, dark=.35, worn=(150, 180, 226))
    w.part("haft"); w.turned([(1.0, -9), (1.05, 10), (.95, 27)], blk); w.grip(6.8, 16.8, 1.12, hide((30, 32, 44)), sil, 5)
    for y in (5.6, 16.8): w.collar(y, 1.2, 1.55, sil)
    w.part("skull"); w.turned([(1.3, 24.4), (2.3, 26.2), (2.4, 28.4), (1.5, 30.4)], bn, 8, squash=.85); w.tube("beak", [(-1.4, 27.6, 0), (-4.6, 27.0, 0), (-7.4, 24.2, 0)], [1.3, .95, .05], m("beak", (52, 54, 64)), 6, sub=3)
    for g in (1, -1): w.gem((-.7, 28.0, g * 1.9), .62, li, (-.2, 0, g))
    w.part("blade")
    w.blade([(-.9, 29), (-4.4, 33.4), (-5.4, 39), (-3.6, 44.4), (1.6, 48.4)], [(.2, 29), (.4, 35), (.6, 40), (1.0, 44.6), (1.6, 48.4)], .7, fe, ed, n=12, bev=.3, spine=1.0)
    w.blade([(3.4, 32), (4.9, 37), (4.6, 42), (1.6, 48.4)], [(.4, 30), (.5, 36), (.8, 42), (1.6, 48.4)], .7, fe, fe, n=9, bev=.3, spine=1.0)
    for g in (1, -1): w.tube("shaft", [(0, 28.6, g * .6), (.5, 37, g * .75), (1.4, 46.8, g * .2)], [.5, .42, .08], li, 4, sub=3)
    w.part("feathers")
    for s, x, y in ((1, 7.6, 25.8), (1, 6.8, 22.4), (1, 5.2, 19.6), (-1, -4.0, 19.4)): w.leaf((s * .9, 26.4), (x, y), 1.05, .28, fe, sil, bow=.7 * s, n=4)
    w.part("butt"); w.collar(-9.6, 1.1, 1.5, sil); w.blade([(-.9, -9), (-.8, -10.8), (0, -12.6)], [(.9, -9), (.8, -10.8), (0, -12.6)], .7, st, ed, True, n=4)


def murmur(w):                                                                   # the death drum: a flanged mace whose head is a drum between two skins, a crowned skull on top
    pu, br, bn, li, ir, ed = m("haft", (74, 48, 108)), m("silver", (156, 140, 180)), horn((222, 212, 190), 3), glow((200, 110, 255), (246, 226, 255)), m("iron", (84, 72, 104)), edge()
    w.part("haft"); w.turned([(1.15, -10), (1.2, 6), (1.3, 26)], pu); w.grip(-3, 8, 1.3, hide((44, 30, 60)), br, 5)
    for y in (-4.2, 8, 23): w.collar(y, 1.3, 1.85, br)
    w.part("drum"); w.turned([(2.2, 25), (5.0, 26.4), (5.4, 28), (4.6, 32.4), (5.4, 36.8), (5.0, 38.4), (2.4, 39.4)], pu, 12); w.collar(26.2, 1.8, 5.9, br, 12); w.collar(36.8, 1.8, 5.9, br, 12)
    for k in range(12): a = k * .5236; b = a + .2618; w.tube("cord", [(math.cos(a) * 5.4, 28, math.sin(a) * 5.4), (math.cos(b) * 4.75, 32.4, math.sin(b) * 4.75), (math.cos(a + .5236) * 5.4, 36.8, math.sin(a + .5236) * 5.4)], .22, bn, 4, True, sub=1)
    w.part("blade")
    for k in range(6):
        a = k * 1.0472; c, z = math.cos(a), math.sin(a)
        from mathutils import Vector as V
        prof = [(4.6, 27.6), (8.6, 29.0), (10.6, 32.4), (8.6, 35.8), (4.6, 37.2)]; rings = []
        for r, y in prof: rr = 4.4; rings.append([V((c * r, y, z * r)), V((c * (r * .5 + 2.3) - z * .7, y, z * (r * .5 + 2.3) + c * .7)), V((c * rr, y, z * rr)), V((c * (r * .5 + 2.3) + z * .7, y, z * (r * .5 + 2.3) - c * .7))])
        w.solid(rings, [ir, ed], lambda q: 1 if q in (0, 3) else 0)
    w.part("skull"); w.turned([(1.8, 38.8), (2.5, 40), (3.0, 42.4), (2.6, 44.8), (1.2, 46)], bn, 8)
    for g in (1, -1):
        for s in (-1, 1): w.gem((s * 1.05, 42.2, g * 2.35), .72, li, (s * .25, 0, g))
        w.tube("teeth", [(-1.0, 40, g * 2.3), (0, 40, g * 2.6), (1.0, 40, g * 2.3)], .4, ir, 4, True, sub=1)
    for k in range(6): a = k * 1.0472 + .52; w.tube("crown", [(math.cos(a) * 2.3, 44.4, math.sin(a) * 2.3), (math.cos(a) * 3.0, 48.2, math.sin(a) * 3.0)], [.6, .05], br, 4, sub=1)
    w.part("butt"); w.turned([(1.3, -9.8), (2.1, -10.8), (1.7, -12.4), (.4, -13.1)], br, 6)
    lt = glow((190, 90, 255), (222, 150, 255), .8)
    w.orbit("orb_souls", (0, 45.6, 0), (.14, 1, 0), 2.2)                           # the souls he calls circle the skull, their tails behind them
    for k in range(4):
        a = k * 1.5708; f = lambda q, r, y: (r * math.cos(a - q), y, r * math.sin(a - q)); y = 45.4 + (k % 2) * 1.2; w.tube("soul", [f(-.06, 7.2, y), f(.06, 7.2, y + .1), f(.3, 7.1, y + .2), f(.62, 6.8, y - .2), f(.95, 6.6, y + .4)], [.3, .8, .62, .34, .03], lt, 6, sub=2)


if __name__ == "__main__":
    out, draft = sys.argv[1], os.environ.get("DRAFT")
    for i in sys.argv[2:] or BOX:
        w = Weapon(3 if draft else 5); wide = globals()[i](w); y0, y1, g = BOX[i]
        w.done(i, out, (0, g, 0), weights=wide, **(dict(skin=384, bake=384) if draft else {}))
