"""Copper Magic figures (own designs, cube built, Minecraft-like copper pixels): plates and blocks in the four ages, an ingot, a bell clapper, the great mace head, a lightning rod,
a storm mast, a wound coil, a smith's hammer, a clamp jaw, a wall pylon. Run: bv/bin/python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
L.K = 1.0

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['cu0'] = ramp('6A2C18 8E4024 B25730 D0703E E88C54 FFC08A')        # fresh
R['cu1'] = ramp('54443A 725C4C 927660 AC8C72 C2A288 DCC2A8')        # exposed
R['cu2'] = ramp('35513E 4A6A50 638462 7C9C70 98B486 BCD4A4')        # weathered
R['cu3'] = ramp('1F4C46 2D6A60 3F8A7A 52A68E 70C2A6 AAE6CC')        # oxidised
R['red'] = ramp('7A1008 B0240C E64A1C FF7C34 FFB266 FFF0C4')        # the red shine
R['band'] = ramp('26100A 3C1C0E 562812 72381A 924C24 B86630')       # dark copper, collars and grips
R['hide'] = ramp('1E120A 2E1C10 442A18 5C3A22 764C2E 90603C')       # grip leather

plain = L.paint
def paint(f, light):
    m = f['mat']
    if m not in ('cu0', 'cu1', 'cu2', 'cu3', 'red', 'band', 'hide'): return plain(f, light)
    h, w = light.shape; g = seed(f['id']); art = f['art']; y, x = np.mgrid[0:h, 0:w]
    two = np.kron(g.random((h // 2 + 1, w // 2 + 1)), np.ones((2, 2)))[:h, :w]
    v = .55 + (two - .5) * .22 + (g.random((h, w)) - .5) * .10
    if m in ('cu2', 'cu3'): n = noise(g, h, w, 4); v += .18 * (n > .72) - .17 * (n < .24)
    elif m in ('cu0', 'cu1'): n = noise(g, h, w, 6); v += .10 * (((x + y) % 11 < 3) & (n > .45)) - .08 * (n < .2)
    if art == 'cut': a, b = x % 8, y % 8; v += .22 * ((b == 0) | (a == 0)) - .28 * ((b == 7) | (a == 7)) - .0
    elif art == 'wire': v += .26 * (y % 3 == 0) - .24 * (y % 3 == 2)
    else: v += .24 * ((y < 1) | (x < 1)) - .28 * ((y > h - 2) | (x > w - 2))
    if art == 'rivet' and min(h, w) >= 8:
        for a in (2, h - 4):
            for b in (2, w - 4):
                v[a:a + 2, b:b + 2] = .95; v[a + 2:a + 3, b + 1:b + 3] = .12
    if art == 'shine': r = np.hypot((x - (w - 1) / 2) / w, (y - (h - 1) / 2) / h); v = .98 - r * 1.3 + (two - .5) * .2; light = light * 0 + .6
    ramp_ = R[m]; k = np.clip(v + (light - .5) * .8, 0, .999) * len(ramp_); return ramp_[k.astype(int)].copy()
L.paint = paint

def cube(b, x, y, z, w, h, d, mat, art=None, rot=(0, 0, 0), at=None): box(b, x, y - h / 2, z, w, h, d, mat, rot=rot, at=at, art=art)      # y = middle
AGES = ('cu0', 'cu1', 'cu2', 'cu3')

# ---------------------------------------------------------------- loose pieces, one joint each, all round 0
model('copper_bits')
js = [bone('p%d' % i, -1, 0, 0, 0) for i in range(4)]
for i, m in enumerate(AGES):                                            # plates, their face to +z
    cube(js[i], 0, 0, 0, 16, 16, 2.4, m, 'rivet'); cube(js[i], 0, 0, 1.6, 9, 9, 1.0, m, 'cut')
js = [bone('b%d' % i, -1, 0, 0, 0) for i in range(4)]
for i, m in enumerate(AGES): cube(js[i], 0, 0, 0, 16, 16, 16, m, 'cut')
s = bone('ingot', -1, 0, 0, 0)
cube(s, 0, -1, 0, 16, 5, 9, 'cu0'); cube(s, 0, 2.4, 0, 12, 2.4, 6, 'cu0', 'shine')
s = bone('slab', -1, 0, 0, 0)                                           # a floor plate, flat
cube(s, 0, 0, 0, 16, 2.4, 16, 'cu0', 'cut')
s = bone('slabg', -1, 0, 0, 0)
cube(s, 0, 0, 0, 16, 2.4, 16, 'cu2', 'cut')

# ---------------------------------------------------------------- the bell clapper: the knob to +z, the shank and its eye behind
model('copper_clapper')
c = bone('clapper', -1, 0, 0, 0)
cube(c, 0, 0, 4, 16, 16, 12, 'cu0', 'rivet'); cube(c, 0, 0, 4, 20, 10, 8, 'cu0'); cube(c, 0, 0, 4, 10, 20, 8, 'cu0'); cube(c, 0, 0, 11.5, 11, 11, 3, 'red', 'shine'); cube(c, 0, 0, 14, 5, 5, 3, 'cu0')
cube(c, 0, 0, -4, 11, 11, 4, 'band', 'cut'); cube(c, 0, 0, -13, 6, 6, 16, 'cu1', 'cut'); cube(c, 0, 0, -12, 8, 8, 2.4, 'band'); cube(c, 0, 0, -22, 9, 9, 3, 'band', 'cut')
for a in (-1, 1): cube(c, a * 4.6, 0, -27, 3, 3.6, 9, 'cu1')
cube(c, 0, 0, -32, 12, 3.6, 3, 'cu1')

# ---------------------------------------------------------------- the great mace's head: centre at 0, the shaft comes in from -y
model('copper_mace')
h = bone('head', -1, 0, 0, 0)
cube(h, 0, 0, 0, 18, 18, 18, 'red', 'cut'); cube(h, 0, 0, 0, 20, 4, 20, 'band', 'rivet'); cube(h, 0, 11, 0, 12, 4, 12, 'cu0', 'rivet'); cube(h, 0, 16, 0, 6, 7, 6, 'red', 'shine'); cube(h, 0, 21, 0, 2.6, 5, 2.6, 'cu0')
cube(h, 0, -12, 0, 10, 6, 10, 'band', 'cut'); cube(h, 0, -17, 0, 7, 5, 7, 'cu1')
for a in (-1, 1):
    cube(h, a * 13, 0, 0, 8, 14, 10, 'cu0', 'rivet'); cube(h, a * 19, 0, 0, 5, 9, 6, 'red', 'shine'); cube(h, 0, 0, a * 13, 10, 14, 8, 'cu0', 'rivet'); cube(h, 0, 0, a * 19, 6, 9, 5, 'red', 'shine')
    for b in (-1, 1): cube(h, a * 9.5, b * 7.5, a * 9.5, 5, 5, 5, 'cu1'); cube(h, a * 9.5, b * 7.5, -a * 9.5, 5, 5, 5, 'cu1')

# ---------------------------------------------------------------- the lightning rod as the game has it, a little fuller: foot at 0
model('copper_rod')
r = bone('rod', -1, 0, 0, 0)
cube(r, 0, 2, 0, 10, 4, 10, 'cu1', 'cut'); cube(r, 0, 24, 0, 4, 40, 4, 'cu0', 'cut'); cube(r, 0, 46, 0, 9, 9, 9, 'cu0', 'rivet'); cube(r, 0, 52.5, 0, 3, 4, 3, 'red', 'shine')
for y in (14, 24, 34): cube(r, 0, y, 0, 8, 2.4, 8, 'cu2', 'cut')

# ---------------------------------------------------------------- the storm mast: a thick pole with collars and three prongs, foot at 0 (6 blocks)
model('copper_mast')
t = bone('mast', -1, 0, 0, 0)
cube(t, 0, 3, 0, 20, 6, 20, 'cu2', 'cut'); cube(t, 0, 8, 0, 14, 5, 14, 'cu1', 'rivet'); cube(t, 0, 40, 0, 8, 62, 8, 'cu0', 'cut')
for y, s_ in ((24, 16), (42, 14), (58, 13)): cube(t, 0, y, 0, s_, 3, s_, 'band', 'rivet'); cube(t, 0, y + 3, 0, s_ - 4, 3, s_ - 4, 'cu3', 'cut')
cube(t, 0, 72, 0, 30, 5, 7, 'cu0', 'rivet'); cube(t, 0, 72, 0, 7, 5, 30, 'cu0', 'rivet'); cube(t, 0, 87, 0, 5, 26, 5, 'cu0'); cube(t, 0, 101, 0, 9, 7, 9, 'red', 'shine')
for a in (-1, 1): cube(t, a * 13, 82, 0, 4, 17, 4, 'cu0'); cube(t, a * 13, 92, 0, 7, 5, 7, 'cu1', 'rivet'); cube(t, 0, 80, a * 13, 4, 13, 4, 'cu0'); cube(t, 0, 87.5, a * 13, 6, 4, 6, 'cu1', 'rivet')

# ---------------------------------------------------------------- a wound coil: foot at 0, 2 blocks high
model('copper_coil')
k = bone('coil', -1, 0, 0, 0)
cube(k, 0, 1.5, 0, 18, 3, 18, 'band', 'rivet'); cube(k, 0, 16, 0, 8, 28, 8, 'band', 'cut')
for i in range(6): cube(k, 0, 6 + i * 3.8, 0, 14 + (i % 2) * .6, 2.8, 14 + (i % 2) * .6, 'cu0' if i % 3 else 'cu1', 'wire')
cube(k, 0, 29.5, 0, 17, 3, 17, 'cu1', 'rivet'); cube(k, 0, 33, 0, 7, 4, 7, 'red', 'shine')

# ---------------------------------------------------------------- the smith's hammer: the head at 0 striking down -y, the handle back along -z
model('copper_hammer')
m_ = bone('hammer', -1, 0, 0, 0)
cube(m_, 0, 0, 0, 9, 13, 9, 'cu0', 'rivet'); cube(m_, 0, -7.4, 0, 11, 2.4, 11, 'cu1', 'cut'); cube(m_, 0, 7.4, 0, 7, 2.4, 7, 'band'); cube(m_, 0, 0, -15, 3.4, 3.4, 22, 'hide', 'wire'); cube(m_, 0, 0, -27, 5, 5, 3, 'band')

# ---------------------------------------------------------------- a clamp jaw: its mouth towards -z
model('copper_jaw')
j = bone('jaw', -1, 0, 0, 0)
cube(j, 0, 0, 5, 5, 26, 5, 'cu0', 'cut'); cube(j, 0, 0, 9.5, 4, 8, 5, 'band', 'rivet'); cube(j, 0, 0, 14, 7, 7, 5, 'cu2', 'cut')
for a in (-1, 1): cube(j, 0, a * 13, -1, 7, 5, 16, 'cu0', 'rivet'); cube(j, 0, a * 9.6, -7, 4, 4, 4, 'red', 'shine'); cube(j, 0, a * 13, 6, 8, 7, 7, 'band', 'cut')

# ---------------------------------------------------------------- the pylon at each end of the wall: foot at 0, 3.6 blocks
model('copper_pylon')
p = bone('pylon', -1, 0, 0, 0)
cube(p, 0, 3, 0, 15, 6, 15, 'cu2', 'cut'); cube(p, 0, 24, 0, 10, 36, 10, 'cu0', 'cut'); cube(p, 0, 44, 0, 13, 4, 13, 'band', 'rivet')
for i in range(3): cube(p, 0, 48.5 + i * 3, 0, 9, 2.2, 9, 'cu0', 'wire'); cube(p, 0, 17 + i * 11, 0, 12, 2.6, 12, 'cu1', 'rivet')
cube(p, 0, 59, 0, 11, 8, 11, 'red', 'shine')

finish(sys.argv[1], 'magic_kit_draft', 512)
