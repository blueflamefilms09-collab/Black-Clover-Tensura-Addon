"""Earth Magic figures (Mother Earth, the Wisdom King, the clay fools, a stone claw, a clay fist, a boulder) and the block tiles of the sheet. Own designs, blocky.
Run: bv/bin/python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
from PIL import Image
L.K = 1.25                                     # texture pixels a unit: coarse on purpose, as Minecraft is

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['mud'] = ramp('22140A 3A2412 56371C 735030 917048 AF9066')
R['clay'] = ramp('3E2818 5E4028 82603E A67F54 C8A070 E4C494')
R['deep'] = ramp('140E0A 241A12 36281C 4C3A2A 66503A')
R['rock'] = ramp('26201C 40362E 5C5046 7A6C5E 9A8B7A BCAC98')
R['moss'] = ramp('17300E 27501A 3E7426 62982F 90BE4A')
R['amber'] = ramp('B86A04 F09A10 FFC22C FFE266 FFF6B0')

def stone(b, x, y, z, w, h, d, rot=(0, 0, 0), at=None, mat='rock', art='chip'): box(b, x, y, z, w, h, d, mat, rot=rot, at=at, art=art)
def dirt(b, x, y, z, w, h, d, rot=(0, 0, 0), at=None, mat='mud'): box(b, x, y, z, w, h, d, mat, rot=rot, at=at, art='dirt')
def glow(b, x, y, z, w, h, d, rot=(0, 0, 0)): box(b, x, y, z, w, h, d, 'amber', rot=rot, art='flow')

# ---------------------------------------------------------------- Mother Earth, from the waist up (the waist is y 0)
model('earth_mother')
b = bone('body', -1, 0, 0, 0)
dirt(b, 0, -9, 0, 24, 10, 18, mat='deep'); dirt(b, 0, -1, 0, 18, 7, 13); dirt(b, 0, 5, -.4, 13, 8, 10, mat='clay')
for k, (x, z, s) in enumerate(((12, 4, 7), (-12, 2, 8), (7, 9, 6), (-6, 10, 5), (10, -8, 7), (-10, -7, 6), (0, -10, 8), (2, 10, 6))):
    stone(b, x, -10 + (k % 3), z, s, s * .9, s, rot=(k * 11 % 30 - 15, k * 37, k * 7 % 24 - 12))
dirt(b, 0, 12, 0, 19, 11, 12, mat='clay'); dirt(b, 0, 21, 0, 25, 5, 12); box(b, 0, 25, -.5, 22, 2, 11, 'moss')
for s in (1, -1):
    box(b, s * 11, 25.6, 0, 6, 3, 9, 'moss', rot=(0, 0, s * -10)); stone(b, s * 12.5, 26.4, -1, 3, 5, 3, rot=(0, 30, s * -22))
    stone(b, s * 4.6, 13.6, 5.6, 7.6, 6.4, 2.6, rot=(-6, s * 12, s * 6), mat='mud', art='dirt')
glow(b, 0, 15.6, 6.4, 2.6, 2.6, 1, rot=(0, 0, 45)); glow(b, 0, 9, 4.9, 1, 5, .6); glow(b, 1.6, 5.4, 4.8, 1, 4, .6, rot=(0, 0, 28))
h = bone('head', b, 0, 27, 1)
dirt(h, 0, 27, 1, 6, 4, 6, mat='clay'); box(h, 0, 30, 2, 12, 12, 11, 'clay', art='clay')
box(h, 0, 37.6, 7.4, 12.4, 2.2, 1.6, 'mud', art='dirt')
for s in (1, -1):
    glow(h, s * 3, 35.4, 7.6, 3.4, 1.8, 1, rot=(0, 0, s * 8)); box(h, s * 3, 37.2, 7.9, 4.4, 1, 1, 'deep', rot=(0, 0, s * 8))
box(h, 0, 32, 7.6, 3.4, 1, .8, 'deep')
dirt(h, 0, 40.6, 1, 14, 3.6, 13, mat='deep'); box(h, 0, 43.6, 1, 12, 1.8, 11, 'moss')
for k, (x, z, t, a) in enumerate(((0, 4, 8, 0), (4, 2, 6, -24), (-4, 2, 6, 24), (5.6, -2, 4.6, -46), (-5.6, -2, 4.6, 46))):
    stone(h, x, 44, z, 2.6, t, 2.6, rot=(-10, 0, a), at=(x, 44, z))
# hair: long ropes of clods
for s in (1, -1):
    for k, (x, z, l) in enumerate(((7.4, 0.4, 20), (8.2, -3, 24), (5, -5.6, 26))):
        for j in range(3):
            dirt(h, s * (x + j * 1.3), 39 - (j + 1) * l / 3 + 1.4, z - j * 1.1, 4.4 - j * .9, l / 3 + .6, 4.4 - j * .9, rot=(j * 4, 0, s * j * 6), mat='deep' if k != 1 else 'mud')
dirt(h, 0, 29, -5.8, 11, 12, 3.6, mat='deep')
glow(b, 0, 9, -5.6, 1.4, 14, .8); glow(b, 2.8, 17, -6.3, 1.2, 8, .8, rot=(0, 0, -40)); glow(b, -2.8, 12, -5.8, 1.2, 7, .8, rot=(0, 0, 42))
for s, a, f in ((1, 'armR', 'foreR'), (-1, 'armL', 'foreL')):
    u = bone(a, b, s * 12.5, 23, 0)
    stone(u, s * 15.6, 19.5, 0, 9, 8, 10, rot=(0, 0, s * -14), mat='mud', art='dirt'); dirt(u, s * 17, 9, 0, 6.6, 13, 6.6, mat='clay')
    e = bone(f, u, s * 17.4, 10, 0)
    dirt(e, s * 18, -2.5, .4, 8, 13, 8); stone(e, s * 18, 3.6, .4, 9.2, 3.2, 9.2); dirt(e, s * 18, -10.5, 1, 10, 8.6, 10, mat='clay')
    for k in range(3):
        stone(e, s * 18 + (k - 1) * 3.2, -16, 5.4, 2.8, 6.4, 2.8, rot=(-26, 0, 0)); box(e, s * 18 + (k - 1) * 3.2, -20.6, 7.6, 1.6, 4.6, 1.6, 'rock', rot=(-40, 0, 0))
    stone(e, s * 12.6, -13, 3.6, 2.8, 5.6, 2.8, rot=(-10, 0, s * -30))

# ---------------------------------------------------------------- the Wisdom King (feet at y 0, about 84 tall)
model('earth_myoo')
root = bone('body', -1, 0, 32, 0)
def leg(name, s):
    g = bone(name, root, s * 10, 32, 0)
    stone(g, s * 12, 0, 2.6, 13, 6, 17, mat='deep'); stone(g, s * 12, 0, 11.6, 13.4, 3.4, 3)
    dirt(g, s * 11.6, 5, .6, 9.4, 12, 10, mat='mud'); stone(g, s * 11.6, 8, .8, 11, 6.6, 11.6)
    stone(g, s * 11.2, 16, 3.6, 9, 5.4, 6, rot=(0, 0, 45)); dirt(g, s * 10.6, 18, 0, 11.4, 15, 12, mat='clay'); box(g, s * 16, 24, 0, 2, 7, 9, 'moss')
leg('legR', 1); leg('legL', -1)
dirt(root, 0, 28, 0, 26, 8, 16, mat='deep'); box(root, 0, 34, 0, 27.4, 3.4, 17.4, 'deep', art='bands')
for k in range(5):
    x = (k - 2) * 5.2; dirt(root, x, 27 - (2 - abs(k - 2)) * 2, 8.4, 5, 8 + (2 - abs(k - 2)) * 2, 1.8, rot=(-6, 0, 0), mat='mud')
    stone(root, x, 29, 9.6, 3.4, 3.4, 1.4, rot=(-6, 0, 45))
    stone(root, x, 26, -8.6, 5, 9, 1.8, mat='deep')
t = bone('torso', root, 0, 36, 0)
dirt(t, 0, 36, 0, 22, 9, 13, mat='clay'); dirt(t, 0, 44, 0, 31, 14, 17, mat='clay')
for s in (1, -1):
    stone(t, s * 7.6, 46.6, 8.4, 13.6, 9, 3, rot=(-4, s * 9, s * 4), mat='mud', art='dirt')
    stone(t, s * 19, 52, 0, 13, 9, 17, rot=(0, 0, s * -12)); stone(t, s * 21.6, 59, 0, 8, 4, 12, rot=(0, 0, s * -18), mat='deep'); box(t, s * 18, 60.6, 0, 9, 2.4, 12, 'moss', rot=(0, 0, s * -12))
    stone(t, s * 3.4, 37.4, 6.8, 5.6, 5.4, 1.4); stone(t, s * 3.6, 43, 7.4, 5.4, 3, 1.4)
for k in range(7):
    a = (k - 3) * .46; stone(t, math.sin(a) * 13.5, 56 - math.cos(a) * 9, 10.6 - abs(k - 3) * .6, 4.6, 4.6, 3, rot=(0, 0, 45), mat='clay')
glow(t, 0, 48.6, 9.4, 4.4, 4.4, 1.2, rot=(0, 0, 45)); glow(t, 0, 39, 7.2, 1.2, 8, .6)
h = bone('head', t, 0, 58, 1)
dirt(h, 0, 56, 1, 11, 6, 11, mat='mud'); box(h, 0, 61, 2, 17, 16, 15, 'clay', art='clay')
dirt(h, 0, 74.6, 1.6, 19, 4, 17, mat='deep')
for s in (1, -1):
    box(h, s * 4.6, 71, 10, 8.4, 3.4, 2.6, 'deep', art='chip', rot=(0, 0, s * 20))        # the brows of wrath
    glow(h, s * 4.4, 68.2, 9.8, 4.6, 2.6, 1.2, rot=(0, 0, s * 12)); box(h, s * 3.8, 68.6, 10.6, 1.6, 2, .6, 'deep')
    box(h, s * 4.2, 62, 10.4, 1.8, 4.6, 1.8, 'fang'); box(h, s * 9.4, 65, 1, 2.4, 8, 5, 'clay', art='clay'); glow(h, s * 9.6, 62.4, 1.4, 2.8, 2.8, 3.4)
    dirt(h, s * 8.8, 59, 4, 4, 8, 7, rot=(0, 0, s * 12), mat='deep')
box(h, 0, 65.4, 10, 5, 4.4, 3.4, 'clay', art='clay'); box(h, 0, 61.6, 9.6, 11, 3, 1.6, 'deep'); box(h, 0, 63, 10.2, 6, 1, 1, 'fang')
dirt(h, 0, 58, 7.6, 14, 4, 5, mat='deep'); glow(h, 0, 73.4, 9.6, 2.4, 3.4, .8, rot=(0, 0, 45))
stone(h, 0, 78, 0, 10, 5, 10); stone(h, 0, 82.4, 0, 6.4, 5, 6.4, mat='deep'); stone(h, 0, 86.6, 0, 3.6, 4, 3.6)
for s, a, f in ((1, 'armR', 'foreR'), (-1, 'armL', 'foreL')):
    u = bone(a, t, s * 17, 54, 0)
    dirt(u, s * 21, 40, 0, 10, 15, 10, mat='clay'); stone(u, s * 21, 47, 0, 11.6, 4, 11.6, mat='deep')
    e = bone(f, u, s * 21, 42, 0)
    dirt(e, s * 22, 39, 6, 9, 9, 16, mat='clay'); stone(e, s * 22, 38.4, 10, 10.4, 10.4, 5); dirt(e, s * 22, 37.4, 17.6, 11, 11, 9, mat='mud')
    for k in range(3): stone(e, s * 22, 38.4 + k * 3.2, 22.6, 11.4, 2.6, 2, mat='clay', art='dirt')
    if s == 1:                                       # the sword of stone, upright in the right fist
        box(e, 22, 33, 17.6, 3, 6, 3, 'deep'); stone(e, 22, 48.4, 17.6, 14, 3, 5, mat='deep'); glow(e, 22, 48.6, 20.4, 3.6, 3, .8)
        stone(e, 22, 51.4, 17.6, 8, 30, 3); glow(e, 22, 53, 19.2, 1.6, 26, .6); stone(e, 22, 81.4, 17.6, 5.6, 4, 3); stone(e, 22, 85.4, 17.6, 3, 3.4, 3)
    else:                                            # a lariat of clods
        for k, (y, z, x) in enumerate(((34, 18, 0), (27.4, 18.6, 1.6), (22.6, 17, 6.4), (24, 17, 11.6), (30, 17.4, 12.6))):
            stone(e, -22 - x, y, z, 4.2, 4.2, 4.2, rot=(k * 20, k * 33, 45), mat='deep')
w = bone('halo', t, 0, 58, -10)                      # the halo of flames, cut from rock: two ranks of curling tongues
for k in range(9):
    a = math.radians(-132 + k * 33); x, y = math.sin(a) * 23, 62 + math.cos(a) * 25; q = -math.degrees(a)
    tall = 19 - abs(k - 4) * 1.2 + (k % 2) * 4
    stone(w, x, y - 2, -10, 9.6, tall * .55, 2.6, rot=(0, 0, q), at=(x, y - 2, -10), mat='mud', art='dirt')
    p = V((x, y - 2, -10)) + Euler((0, 0, math.radians(q))).to_matrix() @ V((0, tall * .5, 0))
    stone(w, p.x, p.y, -10, 4.6, tall * .45, 2.2, rot=(0, 0, q + 18), at=tuple(p))
    p2 = p + Euler((0, 0, math.radians(q + 18))).to_matrix() @ V((0, tall * .42, 0))
    glow(w, p2.x, p2.y - 1, -10, 2.2, tall * .28, 1.6, rot=(0, 0, q + 36))

# ---------------------------------------------------------------- one of the holy fools: a lumpy man of clay (feet at y 0, 32 tall)
model('earth_fool')
b = bone('body', -1, 0, 10, 0)
dirt(b, 0, 10, 0, 12, 12, 9, rot=(14, 0, 0), at=(0, 10, 0), mat='clay'); dirt(b, 0, 19, 1.6, 15, 5, 10.4, rot=(16, 0, 0), at=(0, 19, 1.6), mat='mud'); box(b, 0, 23.4, .6, 9, 2, 8, 'moss', rot=(16, 0, 0))
h = bone('head', b, 0, 23, 4)
dirt(h, 0, 22.4, 5, 9.4, 10, 9, mat='clay')
box(h, -2.2, 27.4, 9.3, 2.4, 2.8, .8, 'deep'); box(h, 2.2, 27.4, 9.3, 2.4, 2.8, .8, 'deep'); box(h, 0, 23.6, 9.3, 3.4, 2, .8, 'deep'); dirt(h, 0, 31.4, 4.6, 11, 2.6, 10, mat='deep')
for s, n in ((1, 'armR'), (-1, 'armL')):
    a = bone(n, b, s * 8, 20, 1)
    dirt(a, s * 9.6, 11, 2, 4.4, 10, 4.4, mat='mud'); dirt(a, s * 10, 2.4, 3.4, 6.6, 9, 6.6, mat='clay')
for s, n in ((1, 'legR'), (-1, 'legL')):
    g = bone(n, b, s * 3.6, 10, 0)
    dirt(g, s * 3.8, 3, 0, 5, 8, 5.4, mat='mud'); dirt(g, s * 4, 0, 1.2, 6, 3.6, 8, mat='deep')

# ---------------------------------------------------------------- one claw of stone: it curves towards +z
model('earth_claw')
a = bone('base', -1, 0, 0, 0)
dirt(a, 0, -4, 0, 9, 6, 9, mat='deep'); stone(a, 0, 0, 0, 7, 15, 7, mat='mud', art='dirt'); stone(a, 0, 3, -3.6, 3, 9, 2.6, rot=(-18, 0, 0), mat='rock'); stone(a, 0, 6, 0, 8, 3, 8, mat='deep')
m1 = bone('mid', a, 0, 14, 0)
stone(m1, 0, 13, 0, 5.2, 14, 5.2, mat='deep'); stone(m1, 0, 11.8, 0, 6.6, 3.2, 6.6, mat='deep'); stone(m1, 0, 17, -3, 2, 7, 2, rot=(-35, 0, 0), mat='clay')
t1 = bone('tip', m1, 0, 26, 0)
stone(t1, 0, 25, 0, 4, 9, 4, mat='rock'); stone(t1, 0, 24, 0, 5, 2.4, 5, mat='deep'); box(t1, 0, 33, .2, 3, 7, 3, 'fang'); box(t1, 0, 39.4, .9, 2, 6, 2, 'fang'); box(t1, 0, 44.6, 1.8, 1, 5, 1, 'fang')

# ---------------------------------------------------------------- a fist of clay, knuckles down (they rest at y 0), the arm above
model('earth_fist')
b = bone('body', -1, 0, 0, 0)
dirt(b, 0, 5, -.6, 18, 11, 12, mat='clay')
for k in range(4):
    x = -6.9 + k * 4.6; dirt(b, x, 0, 4, 3.7, 7.4, 8.6, mat='clay'); stone(b, x, 6.6, 7.6, 3.5, 3.4, 2.4, mat='mud', art='dirt'); box(b, x, .2, 8.6, 3, 1, .6, 'deep')
dirt(b, 10.4, 4, 3.4, 4.6, 9.4, 6, rot=(0, 0, 16), mat='mud'); dirt(b, 8.6, 1, 6, 4.4, 5, 5, mat='clay')
stone(b, 0, 15.6, -.4, 14, 3.4, 11, mat='deep'); dirt(b, 0, 18.6, -.4, 9, 12, 8.6, mat='mud'); dirt(b, 0, 29, -.4, 11.4, 12, 10.6, mat='clay'); stone(b, 0, 39, -.4, 9, 7, 8, mat='deep')
box(b, -4, 32, 3, 5, 3.4, 5, 'moss'); glow(b, 0, 12.4, 6, 9, 1.1, .8); glow(b, 0, 22, 4.2, 1.1, 8, .8, rot=(0, 0, 20))

# ---------------------------------------------------------------- the boulder (its middle at 0)
model('earth_boulder')
b = bone('body', -1, 0, 0, 0)
stone(b, 0, -8, 0, 16, 16, 16, mat='rock')
for k, (x, y, z, s) in enumerate(((7, 2, 2, 9), (-7, -1, 3, 10), (1, 7, -1, 10), (0, -7, -2, 10), (2, 1, 7.4, 9), (-1, 0, -7.6, 10), (5, 6, 5, 7), (-6, 6, -4, 7), (6, -5, -5, 7), (-5, -6, 5, 7))):
    stone(b, x, y - s / 2, z, s, s, s, rot=(k * 23 % 50 - 25, k * 41, k * 17 % 40 - 20), mat=('rock', 'mud', 'deep', 'rock', 'clay')[k % 5], art='chip' if k % 3 else 'dirt')
box(b, 0, 9.4, 0, 9, 2.6, 9, 'moss', rot=(0, 24, 8))

finish(sys.argv[1], 'magic_kit_draft', 512)

# ---------------------------------------------------------------- the block tiles, 64 x 64 (four blocks each way at sixteen pixels a block), in the bottom row
def tile(k, kind):
    g = seed('tile', kind); n = 64
    def speck(sc): return np.kron(g.random((n // sc, n // sc)), np.ones((sc, sc)))
    v = .52 + (speck(1) - .5) * .30 + (speck(2) - .5) * .30 + (noise(g, n, n, 9) - .5) * .34
    y, x = np.mgrid[0:n, 0:n]
    def pick(m, val): return ramp(m)[(np.clip(val, 0, .999) * len(ramp(m))).astype(int)]
    if kind == 'dirt': out = pick('3A2414 52341E 6B4628 855A34 9D7044 B48858', v); out[g.random((n, n)) > .965] = (150, 132, 112)
    elif kind == 'stone':
        # cobble: stones with dark seams and a lit upper edge
        pts = [((i % 9) * 8 - 4 + g.uniform(-2, 2) + (i // 9 % 2) * 4, (i // 9) * 8 - 4 + g.uniform(-2, 2)) for i in range(81)]
        d = np.stack([np.hypot(x - a, (y - b) * 1.15) for a, b in pts]); order = np.sort(d, 0); who = d.argmin(0); tone = g.random(81)[who]
        v2 = .50 + (tone - .5) * .55 + (speck(1) - .5) * .22; seam = order[1] - order[0] < 1.3; v2 = np.where(seam, .08, v2); v2 += .22 * (~seam & np.roll(seam, 1, 0))
        out = pick('2A241F 453C34 62564A 807264 9E907F BEB09C', v2)
    elif kind == 'grasstop': out = pick('2A4A16 3C661F 528228 6A9C34 84B642 A0CC58', v)
    elif kind == 'grass':
        out = pick('3A2414 52341E 6B4628 855A34 9D7044 B48858', v); edge = 4 + (g.random(n) * 5).astype(int); edge = np.repeat((g.random(n // 2) * 6 + 3).astype(int), 2)
        top = pick('2A4A16 3C661F 528228 6A9C34 84B642 A0CC58', v + .06)
        for b in range(0, 64, 16):
            for a in range(n): out[b:b + edge[(a + b) % n], a] = top[b:b + edge[(a + b) % n], a]; out[min(63, b + edge[(a + b) % n]), a] = (58, 36, 20)
    elif kind == 'mud':
        row = y // 8; bx = (x + row % 2 * 8) % 16; v2 = v + .06 * np.sin(x * .5) - .30 * (y % 8 == 7) - .24 * (bx == 15) + .16 * (y % 8 == 0) + (g.random((8, 8))[row, ((x + row % 2 * 8) // 16) % 8] - .5) * .2
        out = pick('3E2C1E 5A4030 765640 907054 AA8A6A C4A684', v2)
    elif kind == 'deep':
        v2 = v + .26 * (np.abs(grain(g, n, n, 3, 14) - .5) < .06) - .22 * (np.abs(noise(g, n, n, 6) - .5) < .045)
        out = pick('1E1610 30241A 443426 5A4632 705A42 8C7254', v2)
    elif kind == 'clay': out = pick('6E4C30 8A623E A67C50 C09664 D8B07C ECCB98', v - .14 * (np.abs(noise(g, n, n, 7) - .5) < .035))
    else:                                             # dark stone split by glowing seams
        out = pick('140E0A 221912 34281E 48382A 5E4A36', v); c = noise(g, n, n, 8); vein = np.abs(c - .5) < .034; near = (np.abs(c - .5) < .075) & ~vein
        out[near] = (120, 56, 10); out[vein] = pick('F09A10 FFC22C FFE266 FFF2A0', g.random((n, n)))[vein]
    img = np.zeros((n, n, 4), np.uint8); img[..., :3] = np.clip(out, 0, 255); img[..., 3] = np.kron(g.integers(232, 256, (32, 32)), np.ones((2, 2)))
    sheet.paste(Image.fromarray(img), (k * 64, 448))

sheet = Image.open(sys.argv[1] + '/magic_kit_draft.png').convert('RGBA')
assert not np.array(sheet)[448:, :, 3].any(), 'the models reach into the tile row'
for k, kind in enumerate(('dirt', 'stone', 'grass', 'grasstop', 'mud', 'deep', 'clay', 'vein')): tile(k, kind)
sheet.save(sys.argv[1] + '/magic_kit_draft.png', optimize=True)
