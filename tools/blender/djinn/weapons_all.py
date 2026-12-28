"""The 36 Djinn weapons in Blender (kit: weapon_kit.py): python weapons_all.py <out dir> [id ...]   (DRAFT=1: a quick bake to judge the shape)
Every weapon has a blade of its own type with the edge on -x, and a hilt no other Djinn has. y0, y1 = the box of the mesh it replaces, g = where the hand closes."""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import armour_kit as A
from weapon_kit import GROOVE, Weapon

BOX = {"baal": (-11.5, 48, 8.1), "amon": (-10.1, 49.5, -4.2), "vinea": (-12.2, 49, 8), "focalor": (-10, 49, 9.5), "zagan": (-12.6, 39.7, 8.3), "zepar": (-13.9, 41.6, 0), "paimon": (-12.2, 48, 7.7),
       "valefor": (-25.3, 21.9, -1.7), "vepar": (-25.2, 49.4, -6.6), "agares": (-16, 50, 5.8), "crocell": (-12.7, 44, 10), "vassago": (-14.3, 42.9, 4.6), "furfur": (-8.7, 23.4, -1.6), "barbatos": (-30.8, 30.8, 0),
       "gusion": (-24.3, 33.6, -13.6), "dantalion": (-12.7, 46.9, 11.2), "alloces": (-11.7, 53.5, -4), "glasya_labolas": (-20.6, 30.4, -9.5), "belial": (-20.2, 54.5, -11), "marchosias": (-12.6, 17.8, 0), "sitri": (-31.8, 31.8, 0),
       "bifron": (-28.5, 47, 4), "bael": (-12.3, 54.5, -5), "shax": (-24.3, 24.3, -17), "buer": (-12.6, 46.8, 11.2), "andrealphus": (-14.8, 61, 4), "kimaris": (-16.7, 62, 3), "amdusias": (-10.7, 42.9, -4.8),
       "decarabia": (-10.9, 30.5, -4.5), "seere": (-29.3, 38.5, -22), "andromalius": (-13.6, 55, 9), "haagenti": (-17, 36.5, -9), "furcas": (-16.4, 53, 6.5), "balam": (-12.7, 58, 10.6), "camio": (-12.6, 48.4, 11.8),
       "murmur": (-13.1, 48.2, 2.2)}
CALM = {"baal", "valefor", "vepar", "crocell", "furfur"}                              # the calmer look (armour_kit.PLAIN) with a 256 skin; the others follow as they are redone
for i, b in dict(baal=(-8.8, 37.5, -2.2), valefor=(-7, 20.5, -1.8), vepar=(-8.8, 34, -2), crocell=(-9, 39.5, -2.6), furfur=(-9.9, 31, -2.1)).items(): BOX[i] = b      # their Magi weapons, held at the grip
CUSTOM = "marchosias sitri bifron bael shax buer andrealphus kimaris amdusias decarabia seere andromalius haagenti furcas balam camio murmur".split()      # not from Magi: upgraded on 2026-12-28, with cleaner metal
GOLD, SILVER, IRON, BONE, WOOD = (196, 146, 62), (176, 184, 200), (74, 78, 92), (214, 198, 164), (104, 68, 40)


def m(name, c, **k): return A.metal(name, c, **k)
def steel(c=(150, 160, 182)): return m("steel", c, rough=.3, dark=.3, bump=.1)
def edge(c=(206, 216, 232)): return m("edge", c, rough=.28, dark=.55, bump=.06, worn=(255, 255, 255))
def hide(c): return m("hide", c, rough=.75, metallic=0.0, worn=tuple(min(255, int(x * 1.7 + 20)) for x in c), bump=.3)
def glow(c, core=None, s=2.6): return A.light("glow", c, s, core)
def horn(c=BONE, r=1.1): return m("horn", c, rough=.5, metallic=0.0, ribs=r, dark=.25)


def baal(w):                                                                     # his sword (Magi): a plain straight blade with a diamond point; two scaled dragon claws hold it, a red cord on the hilt
    gold, st, ed, li, sc = m("gold", GOLD), steel((196, 206, 222)), edge((240, 248, 255)), glow((90, 206, 255), (216, 246, 255), 1.8), m("scale", (56, 142, 194), scales=(1.0, 1.0))
    w.part("grip"); w.grip(-6.0, 1.0, 1.0, hide((150, 36, 44)), gold, 5)
    w.part("guard"); w.turned([(1.1, .6), (1.7, 1.4), (1.8, 2.6), (1.2, 3.6)], sc, 8); w.gem((0, 2.0, 1.75), .8, li, setting=gold)
    for s in (-1, 1):
        w.tube("claw", [(s * 1.0, 1.8, 0), (s * 3.4, 1.4, 0), (s * 4.8, 3.2, 0), (s * 4.0, 5.8, 0), (s * 2.4, 7.4, 0)], [1.2, 1.1, .9, .6, .04], sc, 6, sub=1); w.tube("talon", [(s * 3.6, 1.2, 0), (s * 5.4, .2, 0), (s * 6.0, -1.8, 0)], [.7, .5, .04], gold, 5, sub=1)
    w.part("blade"); w.blade([(-1.5, 3), (-1.35, 18), (-1.3, 30), (-2.0, 32.5), (0, 37.5)], [(1.5, 3), (1.35, 18), (1.3, 30), (2.0, 32.5), (0, 37.5)], .8, st, ed, True, n=10, bev=.42, core=(li, .5, .5, .04, .72, "line"))
    w.part("pommel"); w.turned([(1.1, -5.8), (1.7, -6.8), (1.2, -8.0), (.05, -8.8)], gold, 6)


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


def valefor(w):                                                                  # Magi gives him no weapon, so a fox's fang to go with the armour: one short curved dagger, white, with a violet wrap and a red jewel
    gold, li, fang, ed = m("gold", GOLD), glow((255, 50, 60), (255, 130, 130)), m("fang", (226, 222, 236), metallic=.1, rough=.4, dark=.4), edge((255, 255, 255))
    w.part("grip"); w.grip(-5.0, 1.4, 1.05, hide((70, 50, 150)), gold, 4)
    w.part("guard"); w.turned([(1.2, 1.2), (2.1, 2.0), (1.7, 3.2)], gold, 6, squash=.75)
    for s in (-1, 1): w.tube("ear", [(s * 1.2, 2.0, 0), (s * 2.8, 3.0, 0), (s * 3.4, 5.4, 0)], [.8, .7, .05], gold, 5, sub=1)
    for g in (1, -1): w.gem((0, 2.2, g * 1.1), .8, li, (0, 0, g))
    w.part("blade"); w.blade([(-1.8, 3), (-2.9, 9), (-2.0, 15), (1.8, 20.5)], [(1.4, 3), (.7, 9), (1.0, 14), (1.8, 20.5)], .85, fang, ed, n=9, bev=.34)
    w.part("pommel"); w.turned([(1.0, -4.8), (1.6, -5.8), (.8, -7.0)], gold, 6)


def vepar(w):                                                                    # one of her thousand swords (Magi, Vepar Istella): long, slim, straight as a needle, a red diamond set in gold at its root
    gold, dk, st, ed, li = m("gold", GOLD), m("dark", (46, 40, 84)), steel((196, 204, 220)), edge((240, 246, 255)), glow((255, 60, 84), (255, 150, 160))
    w.part("grip"); w.grip(-5.6, 1.6, 1.0, hide((60, 44, 104)), gold, 4)
    w.part("guard"); w.turned([(1.1, 1.4), (2.0, 2.4), (1.5, 3.8), (1.3, 5.0)], gold, 6, squash=.7)
    for s in (-1, 1): w.tube("quillon", [(s * 1.2, 2.6, 0), (s * 3.4, 3.0, 0), (s * 4.4, 4.8, 0)], [.8, .6, .05], gold, 5, sub=1)
    w.part("blade"); w.blade([(-2.2, 4.4), (-2.6, 8), (-1.5, 13), (-1.0, 24), (0, 34)], [(2.2, 4.4), (2.6, 8), (1.5, 13), (1.0, 24), (0, 34)], .8, st, ed, True, n=8, raw=True, bev=.3)
    for g in (1, -1): w.tube("frame", [(0, 5.0, g * .85), (-1.35, 8.2, g * .85), (0, 11.4, g * .85), (1.35, 8.2, g * .85), (0, 5.0, g * .85)], .32, gold, 4, sub=1, cap=False); w.gem((0, 8.2, g * .7), 1.0, li, (0, 0, g), long=1.7)
    w.part("pommel"); w.turned([(.9, -5.4), (1.5, -6.4), (1.0, -7.6), (.05, -8.8)], gold, 6)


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


def crocell(w):                                                                  # his saber (Magi): very long and thin, hardly bent, a plain gold guard; the frost lies along the edge
    gold, st, ed, li = m("gold", GOLD), steel((178, 206, 226)), edge((236, 250, 255)), glow((120, 220, 255), (220, 248, 255), 1.8)
    w.part("grip"); w.grip(-6.4, 1.2, 1.0, hide((44, 74, 128)), gold, 5)
    w.part("guard"); w.tube("guard", [(-3.2, 2.6, 0), (-1.6, 1.8, 0), (0, 1.6, 0), (1.8, 1.4, 0), (3.0, .2, 0)], [.5, .8, 1.1, .8, .5], gold, 6, sub=1); w.collar(2.6, 1.2, 1.4, gold)
    w.part("blade"); w.blade([(-1.2, 3), (-1.5, 14), (-1.0, 25), (.9, 34), (3.6, 39.5)], [(1.1, 3), (.8, 14), (1.2, 25), (2.6, 33), (3.6, 39.5)], .62, st, ed, n=12, bev=.36, core=(li, .5, .62, .03, .8, "line"))
    w.part("pommel"); w.turned([(1.0, -6.2), (1.5, -7.2), (.9, -8.4), (.05, -9)], gold, 6)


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


def furfur(w):                                                                   # his curved sword (Magi): a scimitar, narrow at the hand, broad near the point; a bell hangs from the pommel for the voice of ruin
    sil, dk, st, ed, li = m("silver", (186, 184, 206)), m("dark", (58, 44, 92)), steel((150, 146, 178)), edge((238, 236, 255)), glow((190, 100, 255), (230, 180, 255))
    w.part("grip"); w.grip(-5.4, 1.2, 1.05, hide((46, 34, 72)), sil, 4)
    w.part("guard"); w.tube("guard", [(-3.8, 3.0, 0), (-2.2, 1.6, 0), (0, 1.6, 0), (2.2, 1.6, 0), (3.6, -.2, 0)], [.05, .8, 1.15, .8, .1], sil, 6, sub=1)
    for g in (1, -1): w.gem((0, 1.7, g * .95), .7, li, (0, 0, g))
    w.part("blade"); w.blade([(-1.4, 2.6), (-2.6, 10), (-3.4, 18), (-1.6, 25.5), (4.6, 31)], [(1.2, 2.6), (.4, 10), (.8, 17), (2.6, 23), (4.6, 31)], .8, st, ed, n=12, bev=.34, core=(li, .62, .74, .06, .7, "line"))
    w.part("pommel"); w.turned([(1.0, -5.2), (1.5, -6.2), (1.0, -7.2)], sil, 6); w.turned([(.4, -7.6), (.9, -8.2), (1.05, -9.2), (1.4, -9.9)], sil, 6)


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


def sitri(w):                                                                    # a golden bow of folded wings: two rows of feathers sweep away from the archer, a leopard's head over the hand
    gold, wh, li, st, tn = m("gold", (232, 176, 66)), m("feather", (252, 246, 228), metallic=.1, rough=.5, dark=.5), glow((255, 210, 100), (255, 250, 220)), glow((255, 236, 170), (255, 252, 230), 1.2), m("tawny", (226, 146, 62), metallic=.1, rough=.5, dark=.4)
    fur, sp = m("leopard", (236, 176, 88), metallic=.1, rough=.5, dark=.35), m("spot", (70, 40, 24), metallic=0, rough=.6)
    w.part("grip"); w.grip(-4.4, 4.4, 1.4, hide((150, 76, 40)), gold, 4)
    for s in (-1, 1):
        w.part("limb"); w.tube("limb", [(0, s * 4, 0), (-3.0, s * 8.6, 0), (-3.8, s * 15, 0), (-1.0, s * 22.4, 0), (3.2, s * 28.4, 0), (4.6, s * 33, 0), (2.6, s * 34.6, 0)], [1.8, 1.75, 1.45, 1.2, .95, .6, .08], gold, 7, flat=.75, sub=3); w.collar(s * 4.9 - .8, 1.6, 2.2, gold)
        w.part("wing")
        for i in range(7):
            t = i / 6; x, y = -3.0 - 1.0 * math.sin(math.pi * t) + 3.2 * t * t, 7.6 + 16 * t; w.leaf((x, s * y, 0), (x - 9.4 + 3.6 * t, s * (y + 5.4 + 2.2 * t), 0), 1.65 - .4 * t, .35, wh, gold, bow=-.9 * s, n=4)
            if i < 6:
                for g in (1, -1): w.leaf((x, s * (y + .8), g * .7), (x - 5.0 + 1.8 * t, s * (y + 4.0 + 1.4 * t), g * .8), 1.2 - .3 * t, .22, tn, None, bow=-.5 * s, n=3)
        w.part("string"); w.tube("string", [(4.4, s * 32.4, 0), (4.4, 0, 0)], .2, st, 4, sub=1, cap=False)
    w.part("leopard"); w.tube("head", [(-.9, 0, 0), (-3.2, .4, 0), (-5.0, 0, 0), (-6.6, -.7, 0)], [1.7, 2.3, 1.8, 1.0], fur, 8, sub=2); w.tube("nose", [(-6.6, -.3, 0), (-7.3, -.6, 0)], [.7, .3], sp, 5, sub=1)
    for g in (1, -1):
        w.tube("ear", [(-2.4, 2.0, g * 1.2), (-2.0, 3.7, g * 1.8)], [.9, .1], fur, 5, sub=1); w.gem((-4.6, .9, g * 1.5), .6, li, (-.6, .3, g), long=.8); w.tube("fang", [(-6.0, -1.4, g * .5), (-6.2, -2.8, g * .5)], [.35, .03], wh, 4, sub=1)
        for x, y in ((-2.6, .2), (-3.6, -.9), (-1.8, -1.0)): w.gem((x, y, g * 2.1), .42, sp, (0, 0, g))
    w.part("eye")
    for g in (1, -1):
        for y in (7.4, -7.4): w.gem((-2.2, y, g * 1.3), .75, li, (0, 0, g), long=1.6)


def bifron(w):                                                                   # a ghost glaive with two heads: a face on each end bears a blade, and the grave candles' fire licks along both
    pu, sil, st, ed, li, ir = m("haft", (74, 50, 142)), m("silver", (182, 172, 220)), steel((126, 98, 214)), edge((236, 230, 255)), glow((130, 90, 255), (228, 214, 255)), m("iron", (112, 100, 150))
    fl = glow((60, 210, 255), (170, 240, 255), 1.1)
    c = 9.25; w.part("haft"); w.turned([(1.05, -14), (1.1, 4), (1.05, 32)], pu); w.grip(-1, 10, 1.2, hide((58, 40, 98)), sil, 6)
    for y in (-2.4, 10, 18, -8): w.collar(y, 1.4, 1.75, sil)
    for s, r, L in ((1, 30, 24), (-1, -11.5, 24)):
        Y = lambda t: r + s * t; w.part("blade")
        w.blade([(-1.6, Y(1)), (-5.6, Y(6)), (-5.2, Y(12)), (-6.4, Y(17)), (1.2, Y(L))], [(1.6, Y(1)), (.6, Y(7)), (1.0, Y(12.6)), (-.2, Y(17.4)), (1.2, Y(L))], 1.0, st, ed, n=14, bev=.34, core=(li, .56, .74, .08, .88, "vein"))
        w.blade([(1.0, Y(3)), (6.2, Y(7)), (5.8, Y(14.6))], [(1.0, Y(6.6)), (3.4, Y(9)), (5.8, Y(14.6))], .7, ir, ed, n=6)
        w.part("mask"); w.turned([(1.5, Y(-3.6)), (2.8, Y(-1.8)), (3.0, Y(1)), (2.2, Y(3)), (1.3, Y(4))], ir, 8, squash=.85)
        for g in (1, -1):
            for q in (-1, 1): w.gem((q * 1.15, Y(.5), g * 2.4), .68, li, (q * .2, 0, g), long=.6)
            w.tube("mouth", [(-1.0, Y(-1.5), g * 2.3), (0, Y(-1.2), g * 2.6), (1.0, Y(-1.5), g * 2.3)], .26, li, 4, True, sub=1); w.tube("nose", [(0, Y(.8), g * 2.4), (0, Y(-.5), g * 2.9)], [.25, .5], ir, 4, sub=1)
        for q in (-1, 1): w.tube("horn", [(q * 2.2, Y(.4), 0), (q * 5.0, Y(-1.4), 0), (q * 5.8, Y(-6), 0)], [1.0, .8, .04], sil, 6, sub=3)
        w.part("fire")
        for x, y, tx, ty, rr, b in ((2.0, 3, 3.4, 11, .9, .5), (1.2, 10, 2.2, 17, .8, -.4), (-1.2, 3, -2.0, 8, .7, .4)): w.leaf((x, Y(y)), (tx, Y(ty)), rr, .6, fl, None, bow=b, n=3)


def bael(w):                                                                     # the king's claymore: broad and straight, a jewelled crown clasps its root, a cat's and a toad's eye beside the ruby
    gold, st, ed, li, ru, ve = m("gold", (232, 178, 62)), steel((188, 188, 202)), edge((250, 250, 255)), glow((255, 214, 100), (255, 250, 220)), glow((230, 30, 60), (255, 130, 150), 1.6), m("velvet", (152, 20, 46), metallic=0, rough=.8, dark=.4)
    em = glow((40, 220, 110), (170, 255, 200), 1.6)
    w.part("grip"); w.grip(-10.4, .4, 1.3, hide((132, 22, 42)), gold, 5)
    w.part("blade"); w.blade([(-4.8, 4), (-4.4, 11), (-4.5, 32), (-5.8, 45), (0, 58)], [(4.8, 4), (4.4, 11), (4.5, 32), (5.8, 45), (0, 58)], 1.2, st, ed, True, n=14, raw=True, bev=.2, core=(li, .44, .56, .16, .8, "runes"), tip=.16)
    w.blade([(-2.0, 5), (-1.9, 14), (0, 19)], [(2.0, 5), (1.9, 14), (0, 19)], 1.7, gold, gold, True, n=5, bev=.3)
    w.part("crown"); w.turned([(1.7, .2), (2.6, 1.2), (6.0, 2.2), (6.6, 3.8), (6.2, 6.0)], gold, 10, squash=.52); w.turned([(5.9, 3.2), (6.8, 3.6), (6.8, 4.8), (5.9, 5.2)], ve, 10, squash=.53)
    for k in range(10):
        a = k * .62832; c, z = math.cos(a), math.sin(a) * .52; h = 12.6 if k % 5 == 0 else 10; w.tube("point", [(c * 6.0, 5.4, z * 6.0), (c * 6.8, 7.4, z * 6.8), (c * 7.4, h, z * 7.0)], [1.15, .95, .05], gold, 5, sub=1)
        if k % 5 == 0: w.mote((c * 7.4, h + .3, z * 7), .6, ru, 1.2)
    for s in (-1, 1): w.tube("arm", [(s * 4.4, 2.4, 0), (s * 9.0, 1.2, 0), (s * 11.6, -1.0, 0), (s * 10.4, -3.0, 0), (s * 9.0, -1.8, 0)], [1.3, 1.15, .95, .6, .08], gold, 6, sub=3)
    for g in (1, -1):
        w.gem((0, 4.2, g * 3.4), 1.25, ru, (0, 0, g), long=1.2, setting=gold)
        for s, q in ((-1, em), (1, li)): w.gem((s * 3.1, 4.2, g * 3.1), .7, q, (s * .3, 0, g), setting=gold)
    w.part("pommel"); w.turned([(1.4, -10.2), (2.6, -11.6), (2.3, -13.2), (1.2, -14)], gold, 8)
    for g in (1, -1): w.gem((0, -12.2, g * 2.3), .8, ru, (0, 0, g))
    for k in range(4): a = k * 1.5708 + .785; w.tube("fin", [(math.cos(a) * .9, -13.6, math.sin(a) * .9), (math.cos(a) * 1.3, -16, math.sin(a) * 1.3)], [.6, .05], gold, 4, sub=1)


def shax(w):                                                                     # a war fan: nine steel feathers opened from one rivet, gilded sticks, a dove with spread wings for a guard, a silk tassel
    sil, wh, st, ed, li, si, gold = m("silver", (206, 208, 230)), m("feather", (238, 238, 250), metallic=.3, rough=.4, dark=.5), steel((136, 144, 206)), edge((246, 248, 255)), glow((150, 160, 255), (240, 242, 255)), m("silk", (120, 96, 196), metallic=0, rough=.7, dark=.4), m("gold", (222, 184, 96))
    w.part("grip"); w.grip(-21, -11, 1.3, hide((84, 72, 138)), gold, 5)
    w.part("dove"); w.turned([(1.4, -11.2), (2.6, -9.8), (2.7, -7.8), (1.6, -6)], wh, 8, squash=.8)
    for g in (1, -1): w.tube("dovehead", [(0, -9.4, g * 2.0), (0, -10.6, g * 3.2), (0, -12.2, g * 3.6)], [1.1, .95, .05], wh, 6, sub=1)
    for s in (-1, 1):
        for i, (x, y) in enumerate(((8.4, -8.0), (8.0, -10.6), (6.4, -13.0))): w.leaf((s * 1.4, -9), (s * x, y), 1.25, .35, wh, sil, bow=-.8 * s, n=4, z=.15 * (-1) ** i)
    w.part("blade"); n = 9; o = (0, -8.4)
    for i in range(n):
        a = math.radians(-68 + 136 * i / (n - 1)); d, q = (math.sin(a), math.cos(a)), (math.cos(a), -math.sin(a)); L = 34 - 7.0 * (abs(i - 4) / 4) ** 1.6; p = lambda r, t: (o[0] + d[0] * r - q[0] * t, o[1] + d[1] * r - q[1] * t)
        w.blade([p(4, .3), p(12, 1.7), p(L * .72, 3.5), p(L * .88, 3.1), p(L, 0)], [p(4, -.3), p(12, -1.7), p(L * .72, -3.5), p(L * .88, -3.1), p(L, 0)], .45, wh if i % 2 else st, ed, True, n=6, bev=.2, z=.4 * (1 if i % 2 else -1), core=(li, .42, .58, .6, .9, "line"))
        for g in (1, -1): w.tube("stick", [(*p(4, 0), g * .95), (*p(L * .6, 0), g * .9)], [.45, .25], gold, 4, True, sub=1)
    w.part("rivet")
    for g in (1, -1): w.gem((0, -8.2, g * 2.4), 1.0, li, (0, 0, g), setting=gold)
    w.part("tassel"); w.turned([(1.2, -21), (1.9, -22), (1.1, -23.2)], gold, 6)
    for i, (x, y, b) in enumerate(((-1.8, -28.4, .6), (.3, -30, -.5), (2.2, -28, .6))): w.leaf((x * .2, -22.8), (x, y), .9, .5, si, None, bow=b, n=4, z=(i - 1) * .3)


def buer(w):                                                                     # a healer's crook: a fern unrolling round a blossom of light, bell flowers hanging in it, a moss-bound hand
    wd, gr, lf, li, gold, pt = m("wood", (134, 92, 46), metallic=0, rough=.7, dark=.3), m("stem", (104, 158, 48), metallic=0, rough=.5, dark=.35), m("leaf", (142, 206, 58), metallic=0, rough=.45, dark=.4), glow((210, 255, 90), (250, 255, 206)), m("gold", (224, 178, 74)), m("petal", (252, 232, 240), metallic=0, rough=.45, dark=.55)
    w.part("haft"); w.tube("trunk", [(0, -10, 0), (.6, -2, 0), (-.5, 8, .2), (.4, 18, 0), (0, 27, 0)], [1.45, 1.25, 1.2, 1.25, 1.45], wd, 8, sub=3); w.grip(6, 16, 1.5, hide((70, 104, 40)), gold, 5); w.spin(17.4, 28, 1.5, .45, gr, 2.5, 5)
    for y in (4.6, 16): w.collar(y, 1.4, 2.0, gold)
    for y, s in ((-4, 1), (1, -1), (20.6, -1), (24, 1)): w.leaf((s * 1.0, y), (s * 4.0, y + 2.6), 1.15, .3, lf, gold, bow=.4 * s, n=3)
    w.part("crook"); c = (-.8, 39.6); P = []; R = lambda i: 9.0 * (1 - i / 19)
    for i in range(14): a = math.radians(-60 + 46 * i); P.append((c[0] + math.cos(a) * R(i), c[1] + math.sin(a) * R(i), 0))
    w.tube("crook", [(0, 26, 0), (1.2, 29, 0)] + P, [1.5, 1.6] + [1.6 - .08 * i for i in range(14)], gr, 7, sub=2)
    w.part("leaves")
    for i in range(9):
        q = i * .82; a = math.radians(-60 + 46 * q); r = R(q); d = (math.cos(a), math.sin(a)); w.leaf((c[0] + d[0] * (r + .8), c[1] + d[1] * (r + .8)), (c[0] + d[0] * (r + 5.0) - d[1] * 2.4, c[1] + d[1] * (r + 5.0) + d[0] * 2.4), 1.5, .35, lf, gold, bow=.4, n=4) if r > 5.4 else None
    w.part("blossom")
    for g in (1, -1):
        for k in range(6): a = k * 1.0472; w.leaf((c[0], c[1], g * 1.1), (c[0] + math.cos(a) * 3.7, c[1] + math.sin(a) * 3.7, g * 2.0), 1.15, .35, pt, None, n=3)
        w.gem((c[0], c[1], g * 1.9), 1.1, li, (0, 0, g), setting=gold)
    w.part("bells")
    for x, y0, y1 in ((-4.8, 32.4, 28.6), (-8.4, 35, 31.0), (-2.0, 31, 27.6)): w.tube("stalk", [(x, y0, 0), (x - .2, y1, 0)], .25, gr, 4, sub=1); w.turned([(1.7, y1 - 2.8), (1.15, y1 - 1.6), (1.0, y1 - .6), (.3, y1 + .3)], pt, 6, x=x - .2); w.turned([(.05, y1 - 3.8), (.75, y1 - 2.9), (.4, y1 - 2)], li, 5, x=x - .2)
    w.part("butt")
    for k in range(3): a = 2.094 * k; w.tube("root", [(math.cos(a) * .7, -9.4, math.sin(a) * .7), (math.cos(a) * 2.0, -11.4, math.sin(a) * 2.0), (math.cos(a) * .5, -13.6, math.sin(a) * .5)], [.8, .65, .05], wd, 5, sub=2)
    lt = glow((170, 255, 80), (214, 255, 150), .8); w.orbit("orb_seeds", (-.8, 38, 0), (-.15, 1, .1), -2.2)                        # seed lights circle the crook
    for k in range(6): a = k * 1.0472 + .5; w.mote((-.8 + 11.4 * math.cos(a), 31 + (k * 5 % 6) * 2.6, 11.4 * math.sin(a)), .55, lt, 1.3)


def andrealphus(w):                                                              # a star lance out of a peacock: the bird's scaled neck is the socket, its beak holds the spire, its train of eyes fans out behind the hand
    bl, gold, st, ed, li, te, gr, ey = m("blue", (34, 82, 196), scales=(1.2, 1.3), dark=.3), m("gold", (232, 180, 74)), steel((126, 170, 236)), edge((236, 246, 255)), glow((70, 170, 255), (220, 242, 255)), m("train", (16, 148, 132), rough=.35, metallic=.5, dark=.4), m("green", (84, 190, 78), rough=.35, metallic=.4, dark=.4), m("eye", (30, 60, 200), rough=.3, metallic=.3, dark=.5)
    w.part("haft"); w.turned([(1.05, -13), (1.1, 4), (1.2, 15)], m("navy", (30, 48, 124))); w.grip(-2, 9, 1.22, hide((32, 48, 118)), gold, 5)
    for y in (-3.4, 9): w.collar(y, 1.4, 1.8, gold)
    w.part("train")
    for i in range(9):
        a = math.radians(-128 + 32 * i); L = 14.6 - 1.6 * (abs(i - 4) / 4); d = (math.sin(a), -math.cos(a)) if False else (math.sin(a), -.35 + .75 * math.cos(a)); n = math.hypot(*d); d = (d[0] / n, d[1] / n)
        z = .8 * (1 if i % 2 else -1) if i != 4 else -1.2; b = (d[0] * 1.6, 14.4 + d[1]); e = (d[0] * L, 14.4 + d[1] * L) if i != 4 else (-3.0, 14.4 + 12.0)
        w.leaf(b, e, 2.2, .4, te if i % 2 else gr, gold, n=5, z=z)
        q = (b[0] + (e[0] - b[0]) * .76, b[1] + (e[1] - b[1]) * .76)
        u = ((e[0] - b[0]) / L * 1.9, (e[1] - b[1]) / L * 1.9); w.leaf((q[0] - u[0], q[1] - u[1]), (q[0] + u[0], q[1] + u[1]), 1.45, .75, ey, None, n=3, z=z); w.leaf((q[0] - u[0] * .5, q[1] - u[1] * .5), (q[0] + u[0] * .6, q[1] + u[1] * .6), .75, 1.05, li, None, n=2, z=z)
    w.part("neck"); w.turned([(1.6, 13), (3.0, 14.6), (3.2, 17.4), (2.4, 20.6), (2.6, 23.4), (3.0, 25.6), (2.2, 28)], bl, 8, squash=.85); w.collar(12.4, 1.8, 2.6, gold); w.collar(19.6, 1.4, 2.8, gold, squash=.85)
    for g in (1, -1): w.gem((-1.2, 25.4, g * 2.4), .7, li, (-.2, 0, g), long=.7, setting=gold)
    for i, (x, y) in enumerate(((5.6, 32.6), (7.2, 30.2), (7.8, 27.2))): w.tube("crest", [(2.2, 26, 0), (x * .7, y - 1.6, 0), (x, y, 0)], [.35, .3, .2], gold, 4, sub=2); w.mote((x, y, 0), .9, li, 1.4)
    for s in (-1, 1): w.blade([(s * 2.2, 25.6), (s * 3.2, 28.6), (s * 1.8, 33.6)], [(s * .6, 26), (s * 1.0, 29), (s * 1.8, 33.6)], 1.5, gold, gold, n=5, spine=1.0)
    w.part("blade"); w.blade([(-2.0, 27.4), (-2.6, 34), (-1.8, 50), (0, 68)], [(2.0, 27.4), (2.6, 34), (1.8, 50), (0, 68)], 1.6, st, ed, True, n=14, bev=.26, core=(li, .4, .6, .1, .8, "line"), tip=.05)
    w.part("butt"); w.turned([(1.1, -12.8), (2.0, -13.8), (1.3, -15.4), (.05, -17.4)], gold, 6)


def kimaris(w):                                                                  # a black knight's lance: a fluted spire out of a warhorse's helm, its mane streaming back over the hand like fire
    blk, sil, ed, li, st, ma = m("black", (74, 58, 112), dark=.3), m("silver", (190, 172, 214)), edge((246, 228, 250)), glow((255, 60, 130), (255, 200, 222)), steel((104, 78, 150)), m("mane", (150, 62, 162), rough=.4, metallic=.2, dark=.4)
    w.part("haft"); w.turned([(1.15, -12), (1.2, 4), (1.4, 14)], blk); w.grip(-3, 8, 1.32, hide((84, 34, 78)), sil, 6)
    for y in (-4.4, 8): w.collar(y, 1.4, 1.95, sil)
    w.part("blade"); w.turned([(3.2, 25), (2.9, 30), (2.0, 46), (1.0, 60), (.04, 69)], st, 6, flat=True)
    for k in range(6): a = k * 1.0472 + .5236; w.tube("ridge", [(math.cos(a) * 3.1, 25.6, math.sin(a) * 3.1), (math.cos(a) * 1.98, 46, math.sin(a) * 1.98), (math.cos(a) * .3, 67, math.sin(a) * .3)], [.38, .3, .1], ed, 4, sub=1)
    w.spin(27, 60, 2.35, .4, li, 3, 4, detail=True, taper=lambda t: 1 - .4 * t)
    w.part("vamplate"); w.turned([(1.6, 11), (3.2, 12), (5.4, 14.6), (5.6, 16.4), (4.0, 17.4)], blk, 10); w.collar(14.8, 1.6, 6.0, sil, 10)
    w.part("horse")
    w.turned([(3.0, 16.6), (4.0, 18.4), (4.2, 21.2), (3.4, 24.2), (3.6, 26.0), (3.0, 27)], blk, 8, squash=.8); w.collar(25.4, 1.6, 3.9, sil, squash=.85)
    for g in (1, -1):
        w.leaf((0, 17.6, g * 2.9), (0, 26.4, g * 3.6), 1.7, .7, sil, None, n=4)                                      # the chamfron down its face
        for s in (-1, 1): w.gem((s * 2.6, 20.4, g * 2.9), .85, li, (s * .6, 0, g), long=.7)
    for s in (-1, 1): w.tube("ear", [(s * 2.8, 17.8, 0), (s * 5.0, 15.6, 0), (s * 6.4, 11.6, 0)], [1.25, .95, .05], blk, 6, sub=2)
    w.part("mane")
    for i, (x, y, tx, ty, b) in enumerate(((3.6, 25, 10.4, 23.0, 1.0), (3.9, 22.6, 12.4, 18.4, 1.2), (4.0, 20.2, 12.8, 13.0, 1.3), (3.9, 18.2, 11.0, 8.0, 1.2), (3.4, 16.8, 8.0, 4.6, .9))): w.leaf((x, y), (tx, ty), 1.5, .6, ma, sil if i % 2 else None, bow=b, n=5, z=.7 * (-1) ** i)
    for i, (x, y, tx, ty) in enumerate(((3.8, 23.4, 9.0, 20.2), (4.0, 19.6, 9.4, 13.0))): w.leaf((x, y), (tx, ty), .8, .95, li, None, bow=.8, n=4)
    w.part("butt"); w.turned([(1.3, -11.8), (2.3, -13), (1.6, -14.8), (.05, -17.6)], sil, 6)


def amdusias(w):                                                                 # an alicorn rapier: the unicorn's twisted horn wound with gold for a blade, a strung lyre for a guard, a lock of its mane at the pommel
    pe, gold, li, ed = m("horn", (244, 230, 248), rough=.3, metallic=.2, dark=.5), m("gold", (224, 178, 88)), glow((236, 120, 255), (255, 232, 255)), edge()
    mane, m2 = m("mane", (176, 128, 226), metallic=.1, rough=.5, dark=.45), m("mane2", (120, 188, 236), metallic=.1, rough=.5, dark=.45)
    w.part("grip"); w.grip(-8.4, 1, 1.15, hide((112, 62, 154)), gold, 5)
    w.part("blade"); rings = []; from mathutils import Vector as V
    R = lambda t: 2.15 * (1 - t) ** .75 + .03
    for i in range(29): t = i / 28; r = R(t); a = t * 11.4; rings.append([V((r * (1 if k % 2 == 0 else .58) * math.cos(a + k * 1.0472), 8.4 + 37 * t, r * (1 if k % 2 == 0 else .58) * math.sin(a + k * 1.0472))) for k in range(6)])
    w.solid(rings, [pe, ed], lambda k: 0)
    for q, mt, th in ((.52, li, .34), (2.62, gold, .3), (4.71, li, .34)): w.tube("wire", [(math.cos(i / 44 * 10.6 + q) * R(i / 47) * .66, 8.6 + 34.4 * i / 44, math.sin(i / 44 * 10.6 + q) * R(i / 47) * .66) for i in range(45)], th, mt, 4, True, sub=1)
    w.part("lyre"); w.turned([(1.5, .8), (2.6, 1.8), (2.0, 3.4)], gold, 8)
    for s in (-1, 1): w.tube("arm", [(s * 1.4, 2.2, 0), (s * 5.4, 2.6, 0), (s * 7.0, 6.2, 0), (s * 5.2, 10.0, 0), (s * 6.2, 13.8, 0), (s * 9.0, 14.0, 0), (s * 8.8, 11.8, 0), (s * 7.6, 12.0, 0)], [1.05, 1.1, 1.0, .85, .75, .65, .45, .08], gold, 6, sub=3)
    w.tube("yoke", [(-5.4, 10.6, 0), (0, 9.6, 0), (5.4, 10.6, 0)], [.6, .8, .6], gold, 6, sub=2); w.turned([(1.8, 7.2), (2.7, 8.4), (2.6, 10), (1.9, 11.4)], gold, 8)
    for g in (1, -1): w.gem((0, 9.2, g * 2.5), .95, li, (0, 0, g), setting=gold)
    for x in (-4.4, -3.5, -2.6, 2.6, 3.5, 4.4): w.tube("string", [(x, 3, 0), (x, 10.2, 0)], .15, li, 4, sub=1)
    w.part("bow"); w.tube("bow", [(-4.6, 2.4, 0), (-6.0, -1, 0), (-4.6, -5.8, 0), (-1.2, -8.8, 0)], [.7, .7, .6, .5], gold, 6, sub=3)
    w.part("pommel"); w.turned([(1.2, -8.2), (2.0, -9.2), (1.3, -10.7)], gold, 6)
    for i, (x, y, b) in enumerate(((-2.2, -17.4, .9), (.4, -19.4, -.8), (2.8, -17.0, .9))): w.leaf((x * .2, -10), (x, y), 1.25, .55, m2 if i == 1 else mane, None, bow=b, n=5, z=(i - 1) * .3)


def decarabia(w):                                                                # a pincer: a great serrated claw and a small one that closes on it, a starfish with a pearl on the joint
    sh, gold, ed, li, pa, kn = m("shell", (222, 104, 50), scales=(2.4, 2.4), metallic=.25, rough=.35, dark=.3), m("gold", (232, 184, 92)), edge((255, 246, 218)), glow((255, 214, 96), (255, 250, 214)), m("pale", (250, 222, 170), metallic=.1, rough=.5, dark=.5), m("knob", (166, 58, 34), rough=.4, metallic=.25)
    w.part("grip"); w.grip(-9, 0, 1.4, hide((40, 108, 116)), gold, 5); w.collar(-10.2, 1.5, 2.1, gold); w.turned([(.05, -13), (1.3, -11.6), (.9, -10)], pa, 6)
    w.part("joint"); w.turned([(1.6, -.6), (3.8, 1), (4.8, 3.8), (4.0, 6.8), (2.2, 8.2)], sh, 8, squash=.75)
    def jaw(back, inn, bite, th):
        w.blade(inn, back, th, sh, ed, n=14, bev=.2, spine=.85, back=pa)
        for (x, y), (tx, ty) in bite: w.tube("tooth", [(x, y, 0), (tx, ty, 0)], [1.1, .05], ed, 5, sub=1)
    w.part("blade")
    jaw([(-3.2, 3.4), (-9.0, 8), (-11.4, 17), (-9.0, 26), (.8, 33)], [(-.4, 6.0), (-3.0, 10.6), (-4.2, 17.4), (-2.2, 25.2), (.8, 33)], (((-3.0, 10.6), (-.4, 12)), ((-3.9, 14.4), (-1.0, 15.6)), ((-3.9, 18.4), (-1.0, 19.6)), ((-3.0, 22.4), (-.4, 23.4))), 1.9)
    jaw([(3.4, 3.8), (8.4, 8), (9.8, 14.6), (7.6, 21), (2.6, 25.4)], [(.8, 6.2), (3.2, 10), (4.2, 14.8), (3.6, 20), (2.6, 25.4)], (((3.4, 11.4), (1.2, 12.6)), ((4.1, 15.2), (1.6, 16.2)), ((3.8, 19), (1.8, 19.8))), 1.6)
    w.part("spines")
    for x, y, tx, ty in ((-8.4, 9, -12.4, 9.6), (-10.4, 14, -14.2, 16), (-10.4, 19.6, -13.6, 22.6), (7.8, 9.4, 11.4, 10.6), (9.0, 15, 12.2, 17.4)): w.tube("spine", [(x, y, 0), (tx, ty, 0)], [1.3, .05], pa, 5, sub=1)
    w.part("knobs")
    for x, y in ((-6.6, 12), (-7.6, 17.4), (-6.4, 23), (6.0, 12.4), (6.4, 17.4)):
        for g in (1, -1): w.gem((x, y, g * 1.7), .8, kn, (0, 0, g))
    w.part("star")
    for g in (1, -1):
        for k in range(5): a = 1.5708 + k * 1.2566; w.leaf((0, 3.6, g * 3.1), (math.cos(a) * 5.0, 3.6 + math.sin(a) * 5.0, g * 3.2), 1.25, .7, gold, pa, n=3)
        w.gem((0, 3.6, g * 3.7), 1.15, li, (0, 0, g), setting=gold)


def seere(w):                                                                    # a desert horseman's khopesh: a straight shank that swells into a sickle, the edge on its outside; the winged horse's wings for a guard, an ankh below
    gold, st, ed, li, wh, tq = m("gold", (230, 184, 84)), steel((214, 220, 214)), edge((255, 255, 246)), glow((110, 255, 226), (232, 255, 248)), m("feather", (250, 246, 230), metallic=.15, rough=.5, dark=.5), m("turquoise", (38, 158, 150), metallic=.2, rough=.35, dark=.4)
    w.part("grip"); w.grip(-26.4, -17, 1.2, hide((30, 104, 100)), gold, 5)
    w.part("blade"); w.blade([(-1.5, -14.6), (-1.4, -5), (-1.2, 3), (-6.2, 9), (-8.2, 17), (-4.6, 26), (4.6, 30.6)], [(1.5, -14.6), (1.4, -5), (1.4, 4), (-.6, 9.6), (-2.6, 17), (-.4, 23), (4.6, 30.6)], .95, st, ed, n=22, bev=.34, core=(li, .58, .72, .36, .86, "line"), back=gold, tip=.1)
    w.part("shank")
    for y in (-11, -6.4, -1.8): w.collar(y, 1.5, 1.95, gold if y != -6.4 else tq, 8, squash=.7)
    w.tube("barb", [(1.2, 3.2, 0), (3.6, 4.8, 0), (4.4, 7.4, 0)], [.9, .7, .05], gold, 5, sub=2)
    w.part("guard"); w.turned([(1.4, -17.2), (2.6, -16), (2.5, -14.4), (1.5, -13)], gold, 8, squash=.8)
    for g in (1, -1): w.gem((0, -15.2, g * 2.0), 1.0, li, (0, 0, g), setting=gold)
    for s in (-1, 1):
        for i, (x, y, r) in enumerate(((9.4, -9.6, 1.25), (9.0, -12.6, 1.2), (7.8, -15.2, 1.1), (6.2, -17.4, .95))): w.leaf((s * 1.4, -15.4 - i * .3), (s * x, y), r, .4, wh if i % 2 == 0 else tq, gold, bow=.9 * s, n=4, z=.16 * (-1) ** i)
    w.part("pommel"); w.turned([(1.3, -26.2), (1.9, -27.2), (1.2, -28.2)], gold, 6); w.tube("ankh", [(0, -28, 0), (1.9, -30, 0), (1.6, -32.4, 0), (0, -33.2, 0), (-1.6, -32.4, 0), (-1.9, -30, 0), (0, -28, 0)], .55, gold, 6, sub=2, cap=False)


def andromalius(w):                                                              # a seeker's spear: a cobra winds up the haft, opens its hood and holds the leaf blade in its jaws
    dk, sil, st, ed, li, sn, bn = m("haft", (42, 46, 100)), m("silver", (184, 192, 226)), steel((142, 156, 214)), edge((234, 240, 255)), glow((120, 150, 255), (228, 236, 255)), m("snake", (84, 100, 210), scales=(1.1, 1.2), rough=.3, dark=.25), horn((240, 236, 222))
    be = m("belly", (206, 212, 240), metallic=.2, rough=.4, ribs=1.0, dark=.4)
    w.part("haft"); w.turned([(1.0, -10), (1.05, 8), (1.0, 34)], dk); w.grip(4, 14, 1.15, hide((58, 46, 96)), sil, 5)
    for y in (2.6, 14): w.collar(y, 1.4, 1.7, sil)
    w.part("snake"); w.spin(-9, 2.4, 1.6, .7, sn, 2.0, 6, taper=lambda t: .1 + .9 * min(1, t * 1.8)); w.spin(15.6, 31, 1.9, 1.05, sn, 3.0, 7, phase=.6)
    w.part("hood")
    w.blade([(-1.2, 28), (-5.8, 31.4), (-7.0, 36), (-4.4, 40.6), (-1.8, 42)], [(1.2, 28), (5.8, 31.4), (7.0, 36), (4.4, 40.6), (1.8, 42)], 1.0, sn, sn, True, n=9, bev=.3, tip=.01)
    for g in (1, -1):
        w.leaf((0, 28.6, g * .9), (0, 40, g * 1.5), 2.2, .5, be, None, n=5)
        for s in (-1, 1): w.tube("eyespot", [(s * 4.4 + 1.1 * math.cos(q * 1.0472), 35.6 + 1.4 * math.sin(q * 1.0472), g * 1.15) for q in range(7)], .3, li, 4, True, sub=1)
    w.part("head"); w.turned([(1.8, 39), (3.0, 40.8), (3.1, 43), (2.0, 45)], sn, 8, squash=.8)
    for s in (-1, 1):
        w.blade([(s * 2.9, 42), (s * 4.2, 45.2), (s * 3.2, 49.6)], [(s * 1.0, 43), (s * 2.2, 45.8), (s * 3.2, 49.6)], 1.4, sn, sn, n=5, spine=1.0); w.tube("fang", [(s * 2.5, 47.4, 1.1), (s * 1.6, 44.8, 1.4)], [.45, .03], bn, 4, sub=1); w.tube("fang", [(s * 2.5, 47.4, -1.1), (s * 1.6, 44.8, -1.4)], [.45, .03], bn, 4, sub=1)
        for g in (1, -1): w.gem((s * 1.7, 42, g * 2.3), .7, li, (s * .5, 0, g), long=.7)
    w.part("blade"); w.blade([(-1.2, 44), (-3.5, 50), (-2.4, 57), (0, 64)], [(1.2, 44), (3.5, 50), (2.4, 57), (0, 64)], 1.0, st, ed, True, n=12, bev=.28, core=(li, .4, .6, .1, .8, "vein"))
    w.part("butt"); w.turned([(1.0, -9.8), (1.8, -10.8), (1.1, -12.2), (.05, -14.4)], sil, 6)


def haagenti(w):                                                                 # a bull's cleaver: a slab of copper steel split by molten cracks, great horns over the hand, the nose ring and a chain below
    cu, st, ed, li, bn, gold = m("copper", (178, 92, 44)), steel((134, 84, 70)), edge((252, 230, 200)), glow((255, 120, 30), (255, 226, 150)), horn((228, 208, 166), 1.3), m("gold", (222, 172, 70))
    w.part("grip"); w.grip(-13.6, -4, 1.4, hide((110, 40, 34)), gold, 5)
    w.part("blade"); w.blade([(-3.0, -.4), (-9.0, 4), (-10.4, 16), (-11.0, 28), (-9.4, 35)], [(3.0, -.4), (3.4, 6), (3.2, 18), (4.2, 28), (6.4, 39)], 1.3, st, ed, n=14, bev=.26, raw=True, tip=.01, spine=1.0, back=gold, core=(li, .56, .7, .08, .92, "bolt"))
    w.part("spine")
    for y in (9, 16, 23): w.blade([(3.0, y), (5.6, y + 2.8), (6.6, y + 5.2)], [(3.2, y + 3.6), (4.6, y + 4.4), (6.6, y + 5.2)], .9, gold, ed, n=3, spine=1.0)
    for y in (6, 31): w.tube("rivet", [(1.6, y, -1.7), (1.6, y, 1.7)], .9, gold, 6, sub=1)
    w.part("bull"); w.turned([(1.8, -4.6), (3.4, -3.0), (4.0, -.4), (3.2, 2.4), (1.8, 3.6)], cu, 8, squash=.8)
    for g in (1, -1):
        w.tube("muzzle", [(0, .4, g * 2.6), (0, -3.2, g * 3.9)], [1.6, 1.5], cu, 7, sub=1); w.tube("nosering", [(-.9, -3.4, g * 5.1), (-.8, -5.0, g * 5.4), (.8, -5.0, g * 5.4), (.9, -3.4, g * 5.1)], .3, gold, 5, sub=2)
        for s in (-1, 1): w.gem((s * 1.9, .7, g * 3.0), .7, li, (s * .35, 0, g), long=.7); w.tube("nostril", [(s * .7, -3.2, g * 5.2), (s * .75, -3.0, g * 5.35)], .3, GROOVE(), 4, True, sub=1)
        w.leaf((0, 4.4, g * 1.6), (0, .8, g * 3.1), 1.1, .35, gold, None, n=3)
    for s in (-1, 1): w.tube("horn", [(s * 2.8, -.8, 0), (s * 7.6, -2.6, 0), (s * 11.4, -1.0, 0), (s * 12.4, 4.0, 0)] if s > 0 else [(s * 2.8, -1.0, 0), (s * 7.6, -3.2, 0), (s * 11.6, -5.0, 0), (s * 13, -9.6, 0)], [1.9, 1.75, 1.25, .05], bn, 7, sub=3); w.collar(-1.9, 1.6, 1.0, gold, 6, s * 3.6)
    w.part("ring"); w.collar(-14.6, 1.5, 2.1, gold); w.tube("ring", [(1.8 * math.cos(t / 8 * 6.2832), -16.1 + 1.8 * math.sin(t / 8 * 6.2832), 0) for t in range(9)], .45, gold, 5, sub=1, cap=False)


def furcas(w):                                                                   # an old knight's halberd: axe, spike and hook forged in one, a bearded helm for a socket, frost on the edge, a torn banner
    st, ed, sil, li, dk, cl = steel((132, 158, 196)), edge((226, 244, 255)), m("silver", (196, 206, 222)), glow((120, 210, 255), (232, 248, 255)), m("haft", (52, 68, 104)), m("cloth", (58, 92, 152), metallic=0, rough=.85, dark=.4)
    ice, bd = m("ice", (170, 220, 246), metallic=.1, rough=.15, dark=.5), m("beard", (226, 232, 242), metallic=.1, rough=.5, dark=.45)
    w.part("haft"); w.turned([(1.1, -13), (1.15, 6), (1.1, 32)], dk); w.grip(1.4, 11.6, 1.22, hide((74, 62, 70)), sil, 5)
    for y in (.0, 11.6, 27.6): w.collar(y, 1.4, 1.8, sil)
    w.part("blade"); w.blade([(-1.7, 39), (-2.3, 44), (0, 56)], [(1.7, 39), (2.3, 44), (0, 56)], 1.0, st, ed, True, n=8, core=(li, .42, .58, .06, .74, "line"))
    w.blade([(-7.4, 22.6), (-14.4, 25.2), (-17.4, 33), (-15.2, 41), (-9.4, 45.4)], [(-7.3, 22.8), (-7.6, 27.6), (-6.6, 33), (-7.8, 39.4), (-9.3, 45.2)], .8, st, ed, n=14, bev=.42, tip=.25, core=(li, .62, .8, .16, .84, "bolt"))
    w.blade([(-8.0, 29.0), (-8.0, 33), (-8.0, 37.0)], [(-1.4, 30.6), (-1.4, 33.4), (-1.4, 36.4)], 1.0, sil, sil, n=3, tip=.01, spine=1.0, bev=.2)
    w.part("hook"); w.blade([(1.4, 36.4), (7.6, 37.2), (13.2, 30.6)], [(1.4, 31), (6.4, 32.4), (13.2, 30.6)], .9, st, ed, n=8, back=ed)
    w.part("ice")
    for x, y, L in ((-12.6, 25.4, 4.2), (-10.6, 24.4, 6.2), (-8.8, 23.4, 3.6), (7.0, 32.2, 4.0), (9.4, 32, 3.0)): w.turned([(.04, y - L), (.7, y - .4), (.5, y + .6)], ice, 5, x=x, flat=True)
    w.part("helm"); w.turned([(1.8, 29), (2.9, 30.4), (3.2, 34.6), (2.7, 37.6), (1.4, 40)], sil, 8)
    for s in (-1, 1): w.leaf((s * 2.2, 36.6), (s * 5.4, 43.6), 1.2, .4, bd, sil, bow=.7 * s, n=4)
    for g in (1, -1):
        w.tube("visor", [(-2.2, 35.2, g * 2.3), (0, 34.9, g * 3.15), (2.2, 35.2, g * 2.3)], .42, li, 4, True, sub=2); w.tube("crest", [(0, 33.8, g * 3.2), (0, 37, g * 3.4), (0, 40.6, g * 1.9)], [.4, .6, .1], sil, 5, sub=2)
        for x, L in ((-1.3, 5.4), (0, 7.6), (1.3, 5.4)): w.leaf((x, 33, g * 2.8), (x * .5, 33 - L, g * 1.7), .85, .35, bd, None, n=4)
    w.part("banner"); from mathutils import Vector as V
    f = lambda u, d, q: 1.4 * math.sin(u * 5 + q) + d; rag = (0, 1.4, -.8, 2.2, -.4, 2.8, .4)
    rows = [[V((1.1 + 10.0 * u, 26.8 - 2.0 * u, f(u, 0, 0))), V((1.1 + 10.0 * u, 16.4 + rag[i] + 1.8 * u, f(u, 0, .4))), V((1.1 + 10.0 * u, 16.4 + rag[i] + 1.8 * u, f(u, -.24, .4))), V((1.1 + 10.0 * u, 26.8 - 2.0 * u, f(u, -.24, 0)))] for i, u in enumerate((0, .17, .34, .5, .67, .84, 1))]
    w.solid(rows, [cl], lambda k: 0); w.collar(15.6, 1.1, 1.6, sil)
    w.part("butt"); w.turned([(1.1, -12.8), (2.0, -13.8), (1.3, -15.2), (.05, -17.4)], ice, 6, flat=True)
    w.orbit("orb_snow", (0, 36, 0), (.1, 1, 0), 1.6)
    for k in range(5): a = k * 1.2566; w.mote((8.4 * math.cos(a), 24 + (k * 3 % 5) * 5, 8.4 * math.sin(a)), .4, li, 1.0)


def balam(w):                                                                    # a trident of three flames: an old man's face looks out below them, his beard runs down the haft, a ram's and a bull's horns beside it, a serpent winds up from the foot
    br, st, ed, li, bn, dk = m("bronze", (206, 116, 50)), steel((214, 120, 62)), edge((255, 240, 206)), glow((255, 120, 30), (255, 232, 160)), horn((222, 198, 156), 1.0), m("haft", (112, 44, 26))
    gold, sn, bd, fl = m("gold", GOLD), m("snake", (120, 132, 58), scales=(.8, .9), dark=.25), m("beard", (226, 214, 196), metallic=.1, rough=.5, dark=.4), glow((255, 90, 16), (255, 150, 40), 1.0)
    w.part("haft"); w.turned([(1.05, -9), (1.1, 10), (1.1, 31)], dk); w.grip(5.6, 15.6, 1.2, hide((112, 40, 22)), gold, 5)
    for y in (4.2, 15.6): w.collar(y, 1.4, 1.75, gold)
    w.part("snake"); w.spin(-8, 3.6, 1.5, .55, sn, 2.0, 5, taper=lambda t: .3 + .7 * min(1, t * 1.6)); w.tube("snakehead", [(1.5, 3.6, 0), (2.5, 5.0, .3), (3.0, 7.0, .5)], [.6, .95, .35], sn, 6, sub=2)
    w.part("blade"); wav = lambda s, y0, L, a, k, r: [(s * r * (1 - t) ** .55 + a * math.sin(t * k) * (1 - t * .5), y0 + L * t) for t in (0, .14, .28, .42, .56, .7, .84, 1)]
    w.blade(wav(-1, 35, 24, 1.1, 10, 2.3), wav(1, 35, 24, 1.1, 10, 2.3), 1.0, st, ed, True, n=16, bev=.24, core=(li, .38, .62, .03, .84, "vein"))
    for s in (-1, 1): w.blade([(s * 1.6, 33), (s * 6.6, 34.0), (s * 8.4, 38.6), (s * 6.8, 43.4), (s * 8.6, 48), (s * 6.8, 53)], [(s * 1.6, 36.6), (s * 4.0, 37), (s * 5.0, 39.6), (s * 3.6, 43.6), (s * 5.8, 48), (s * 6.8, 53)], .9, st, ed, n=14, core=(li, .5, .68, .2, .86, "vein"))
    w.part("fire")
    for x, y, tx, ty, r, b in ((-3.0, 37, -3.6, 46, 1.0, .5), (3.0, 37, 3.6, 46, 1.0, -.5), (-1.8, 36, -2.6, 41.6, .8, -.4), (1.8, 36, 2.6, 41.6, .8, .4)): w.leaf((x, y), (tx, ty), r, .5, fl, None, bow=b, n=3)
    w.part("heads"); w.turned([(1.4, 28), (2.7, 30), (3.1, 33.2), (2.5, 35.4), (1.5, 36.8)], br, 8); w.collar(35.2, 1.3, 2.9, gold)
    for s in (-1, 1):
        w.tube("ram", [(s * 2.4, 33.6, 0), (s * 5.4, 33.4, 0), (s * 7.2, 30.4, 0), (s * 5.8, 27.4, 0), (s * 3.8, 28.2, 0), (s * 4.4, 30.2, 0)], [1.35, 1.3, 1.1, .85, .55, .06], bn, 6, sub=2)
    for g in (1, -1):
        w.tube("nose", [(0, 33.4, g * 2.6), (0, 31.2, g * 3.5)], [.5, .7], br, 5, sub=1); w.tube("brow", [(-2.0, 33.4, g * 2.6), (0, 32.9, g * 3.3), (2.0, 33.4, g * 2.6)], [.4, .5, .4], bd, 5, sub=2)
        for s in (-1, 1): w.gem((s * 1.05, 32.4, g * 2.95), .5, li, (s * .3, 0, g), long=.7); w.tube("bull", [(s * 1.2, 34.6, g * 2.2), (s * 2.6, 36.0, g * 3.2), (s * 2.8, 38.4, g * 3.4)], [.6, .5, .04], bn, 5, sub=1)
        for x, L, r in ((-1.5, 6.2, .8), (0, 9.2, 1.0), (1.5, 6.2, .8)): w.leaf((x, 30.6, g * 2.6), (x * .5, 30.6 - L, g * 1.5), r, .4, bd, None, bow=.25 * (1 if x > 0 else -1), n=4)
    w.part("butt"); w.collar(-9.8, 1.2, 1.7, gold); w.tube("tail", [(0, -9.6, 0), (1.2, -11, 0), (-.9, -12.4, 0), (.7, -14, 0)], [1.1, .9, .6, .04], sn, 6, sub=3)
    w.orbit("orb_embers", (0, 44, 0), (.08, 1, 0), 2.4)
    for k in range(5): a = k * 1.2566; w.mote((9.6 * math.cos(a), 38 + (k * 3 % 5) * 3.2, 9.6 * math.sin(a)), .45, li, 1.4)


def camio(w):                                                                    # a raven's quill as tall as a man: a vane of overlapping black feathers with a cutting side, the bird's skull below it, a claw round a blue light at the foot
    blk, sil, li, bn, st, ed = m("haft", (40, 48, 70)), m("silver", (158, 174, 206)), glow((80, 160, 255), (214, 236, 255)), horn((226, 222, 210)), steel((66, 84, 122)), edge((214, 232, 255))
    fe, f2 = m("vane", (40, 54, 92), rough=.3, metallic=.5, dark=.4, worn=(150, 186, 240)), m("vane2", (62, 52, 112), rough=.3, metallic=.5, dark=.4, worn=(180, 160, 240))
    w.part("haft"); w.turned([(1.05, -9), (1.1, 10), (1.0, 27)], blk); w.grip(6.8, 16.8, 1.2, hide((44, 42, 62)), sil, 5)
    for y in (5.4, 16.8): w.collar(y, 1.4, 1.75, sil)
    w.part("skull"); w.turned([(1.4, 24.6), (2.7, 26.4), (3.0, 28.8), (2.2, 31), (1.2, 32)], bn, 8, squash=.85)
    w.tube("beak", [(-1.8, 28.6, 0), (-5.6, 28.4, 0), (-8.8, 26.4, 0), (-10, 23.8, 0)], [1.7, 1.4, .85, .05], m("beak", (58, 62, 82)), 6, sub=3); w.tube("jaw", [(-1.6, 26.8, 0), (-4.8, 26.2, 0), (-7.4, 24.6, 0)], [1.0, .7, .05], bn, 6, sub=2)
    for g in (1, -1): w.gem((-1.0, 29.2, g * 2.3), .85, li, (-.2, 0, g), setting=sil)
    w.part("blade"); w.blade([(-1.0, 31), (-5.4, 35.4), (-7.0, 42), (-5.4, 50), (1.8, 58)], [(.2, 31), (.2, 37), (.4, 44), (.9, 51), (1.8, 58)], .8, st, ed, n=14, bev=.34, spine=1.0)
    w.part("vane")
    for i in range(8):
        t = i / 7; y = 32 + 21 * t; w.leaf((.4 + .8 * t, y), (6.8 - 3.6 * t * t, y + 6.4 - 1.0 * t), 1.55 - .45 * t, .4, fe if i % 2 else f2, None, bow=-.7, n=4, z=.18 * (1 if i % 2 else -1))
    for i in range(6):
        t = i / 5; y = 34 + 16 * t
        for g in (1, -1): w.leaf((-.2 + .6 * t, y, g * .85), (-4.0 + 1.6 * t, y + 5.0, g * .75), 1.0, .2, fe if i % 2 else f2, None, bow=.4, n=2)
    for g in (1, -1): w.tube("shaft", [(0, 31, g * .8), (.5, 41, g * 1.05), (1.7, 56, g * .25)], [.62, .5, .08], li, 4, sub=3)
    w.part("feathers")
    for k in range(9):
        a = k * .698; c, z = math.cos(a), math.sin(a); L = 7.2 if k % 2 else 5.4; w.leaf((c * 1.4, 25.6, z * 1.4), (c * 4.4, 25.6 - L, z * 4.4), 1.15, .3, fe if k % 2 else f2, sil if k % 3 == 0 else None, n=3, face=90 - math.degrees(a))
    w.part("butt"); w.collar(-10, 1.4, 1.75, sil); w.turned([(.05, -14.6), (1.15, -12.9), (.05, -11.2)], li, 6, flat=True)
    for k in range(3): a = 2.094 * k; w.tube("claw", [(math.cos(a) * .9, -9.8, math.sin(a) * .9), (math.cos(a) * 2.1, -11.8, math.sin(a) * 2.1), (math.cos(a) * 1.7, -14.2, math.sin(a) * 1.7), (math.cos(a) * .3, -15.6, math.sin(a) * .3)], [.6, .6, .45, .04], blk, 5, sub=2)
    w.orbit("orb_plumes", (0, 44, 0), (.1, 1, .05), -1.8)
    for k in range(3): a = k * 2.094; c, z = math.cos(a), math.sin(a); y = 36 + k * 6; w.leaf((c * 10, y, z * 10), (c * 9.4 - z * 4.4, y + 2.0, z * 9.4 + c * 4.4), .95, .2, li, None, bow=.4, n=3)


def murmur(w):                                                                   # the death drum: a mace on a dead king's spine, the drum held in his ribs, his crowned skull on top
    pu, br, bn, li, ir, ed = m("drum", (104, 58, 158)), m("gold", (204, 160, 84)), horn((232, 222, 198), 3), glow((190, 90, 255), (244, 222, 255)), m("iron", (92, 74, 124)), edge((236, 222, 250))
    w.part("haft"); w.turned([(1.0, -10), (1.05, 8), (1.0, 26)], ir); w.grip(-3, 8, 1.3, hide((66, 38, 92)), br, 5)
    for y in (-4.4, 8): w.collar(y, 1.5, 1.95, br)
    w.part("spine")
    for i in range(6):
        y = 10.4 + i * 2.35; w.turned([(1.2, y), (1.8, y + .5), (1.75, y + 1.2), (1.2, y + 1.7)], bn, 6)
        for s in (-1, 1): w.tube("process", [(s * 1.3, y + .9, 0), (s * 3.0, y + .3, 0)], [.6, .05], bn, 5, sub=1)
    w.part("drum"); w.turned([(2.2, 25), (4.8, 26.2), (5.0, 28), (4.7, 32.4), (5.0, 36.8), (4.8, 38.6), (2.4, 39.6)], pu, 10); w.collar(26.0, 2.0, 5.5, br, 10); w.collar(36.8, 2.0, 5.5, br, 10)
    for g in (1, -1):
        w.tube("sign", [(-1.6, 34.2, g * 4.75), (0, 30.4, g * 4.85), (1.6, 34.2, g * 4.75)], .34, li, 4, sub=1); w.tube("sign", [(-1.6, 30.6, g * 4.75), (1.6, 30.6, g * 4.75)], .3, li, 4, sub=1)
    w.part("ribs")
    for s in (-1, 1):
        for g in (1, -1):
            for y, r in ((28.8, 6.4), (31.8, 7.4), (34.8, 6.8)): w.tube("rib", [(s * 3.4, y + 1.4, -g * .1), (s * r, y + 1.0, g * 1.8), (s * r * .82, y, g * 4.6), (s * 2.4, y - .7, g * 6.0)], [.85, .95, .8, .1], bn, 4, sub=2)
    w.part("blade")
    for s in (-1, 1): w.blade([(s * 5.0, 26.4), (s * 9.6, 28.0), (s * 12.4, 32.4), (s * 9.6, 36.8), (s * 5.0, 38.4)], [(s * 5.0, 26.6), (s * 5.2, 29.6), (s * 5.4, 32.4), (s * 5.2, 35.2), (s * 5.0, 38.2)], .9, ir, ed, n=8, bev=.36, tip=.2)
    w.part("skull"); w.turned([(1.7, 39.2), (2.2, 40.2), (3.4, 42.6), (3.5, 45), (2.6, 47.2), (1.0, 48.2)], bn, 7)
    for g in (1, -1):
        for s in (-1, 1): w.gem((s * 1.3, 44, g * 2.75), .95, li, (s * .25, 0, g))
        w.tube("nose", [(0, 42.9, g * 3.2), (0, 41.9, g * 3.0)], [.12, .4], ir, 4, True, sub=1); w.tube("teeth", [(-1.3, 40.8, g * 2.1), (0, 40.7, g * 2.7), (1.3, 40.8, g * 2.1)], .4, ir, 4, True, sub=1)
    w.collar(46.0, 1.4, 3.6, br)
    for k in range(6): a = k * 1.0472 + .52; w.tube("crown", [(math.cos(a) * 3.2, 46.8, math.sin(a) * 3.2), (math.cos(a) * 4.0, 51.6, math.sin(a) * 4.0)], [.85, .05], br, 4, sub=1); k % 2 or w.mote((math.cos(a) * 3.8, 46.8, math.sin(a) * 3.8), .45, li, 1.2)
    w.part("butt"); w.turned([(1.2, -9.8), (2.2, -11), (2.0, -12.8), (.5, -14)], bn, 7)
    lt = glow((190, 90, 255), (222, 150, 255), .8); w.orbit("orb_souls", (0, 20, 0), (.14, 1, 0), 2.2)       # the souls he calls circle the drum, their tails behind them
    for k in range(4):
        a = k * 1.5708; f = lambda q, r, y: (r * math.cos(a - q), y, r * math.sin(a - q)); y = 19.6 + (k % 2) * 3; w.tube("soul", [f(-.06, 6.6, y), f(.06, 6.6, y + .1), f(.34, 6.5, y + .3), f(.68, 6.3, y - .2), f(1.1, 6.0, y + .5)], [.3, .95, .75, .42, .03], lt, 5, sub=1)


if __name__ == "__main__":
    out, draft = sys.argv[1], os.environ.get("DRAFT")
    for i in sys.argv[2:] or BOX:
        A.PLAIN, A.SOOT = i in CALM, .62 if i in CUSTOM else .3; w = Weapon(3 if draft else 14 if i in CUSTOM else 5); wide = globals()[i](w); y0, y1, g = BOX[i]
        w.done(i, out, (0, g, 0), weights=wide, **(dict(skin=256, bake=512 if draft else 1024) if A.PLAIN else dict(skin=384, bake=384) if draft else {}))
