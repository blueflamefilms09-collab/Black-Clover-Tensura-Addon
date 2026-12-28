"""Ash Magic figures: an ash moth (the insects), an ash sentinel with a glaive (the guards) and a trap mine. Own designs, blocky.
Run: bv/bin/python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
L.K = 1.25                                     # coarse texture pixels, as Minecraft is

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['ash'] = ramp('2E2A35 46414E 615C69 807A87 A39DA9 CBC5D0')
R['soot'] = ramp('110F15 1D1A22 2B2732 3D3845 56505F')
R['ember'] = ramp('6A1402 B8300A F05A10 FF9A20 FFD25A FFF3B0')

def c(b, x, y, z, w, h, d, m, rot=(0, 0, 0), art='chip', at=None): box(b, x, y, z, w, h, d, m, rot=rot, at=at, art=art)
def glow(b, x, y, z, w, h, d, rot=(0, 0, 0)): box(b, x, y, z, w, h, d, 'ember', rot=rot, art='flow')

# ---------------------------------------------------------------- an ash moth, middle at 0 (about 20 wide)
model('ash_moth')
b = bone('body', -1, 0, 0, 0)
c(b, 0, -1.6, 0, 3, 3.2, 4, 'soot'); c(b, 0, -1.4, -3.6, 2.4, 2.6, 3.4, 'ash'); c(b, 0, -1.1, -6.4, 1.6, 1.8, 2.4, 'soot'); c(b, 0, -1.4, 2.8, 2.8, 2.8, 2.2, 'soot')
for s in (1, -1):
    glow(b, s * 1.1, 0.0, 3.6, 1, 1, .8)
    c(b, s * 1.6, 1.2, 4.6, .5, .5, 4, 'ash', rot=(-28, s * 22, 0))
    w = bone('wingR' if s > 0 else 'wingL', b, s * 1.4, 0, 0)
    c(w, s * 5.4, 0, 1.6, 8, .5, 4.6, 'ash', rot=(0, s * -14, 0)); c(w, s * 8.6, .1, 3.0, 4.6, .5, 3.4, 'soot', rot=(0, s * -24, 0))
    c(w, s * 4.4, -.1, -2.6, 6, .5, 4.2, 'soot', rot=(0, s * 24, 0)); c(w, s * 6.4, 0, -4.6, 3, .5, 2.6, 'ash', rot=(0, s * 36, 0))
    glow(w, s * 6.6, .35, 1.4, 1.8, .4, 1.8)

# ---------------------------------------------------------------- an ash sentinel, feet at y 0 (about 34 tall): hooded, no legs, a glaive
model('ash_guard')
b = bone('body', -1, 0, 16, 0)
c(b, 0, 15, 0, 10, 10, 6, 'soot'); c(b, 0, 18, .4, 11, 6, 6.4, 'ash', art='plates'); glow(b, 0, 19.6, 3.8, 2.2, 2.2, .6, rot=(0, 0, 45))
c(b, 0, 11.6, 0, 9, 3.6, 5.4, 'ash'); c(b, 0, 7, -.2, 8, 5, 5, 'soot')
for k, (x, z, h) in enumerate(((-3, 1, 7), (0, 1.6, 8), (3, 1, 6), (-2, -1.6, 9), (2.4, -1.6, 7))):
    c(b, x, 7.6 - h, z, 2.6, h, 2.2, 'ash' if k % 2 else 'soot', rot=(0, 0, x * 3))
h = bone('head', b, 0, 25, 0)
c(h, 0, 25, 0, 8, 8, 8, 'soot'); c(h, 0, 31.8, -.2, 9.4, 2.4, 9.4, 'ash'); c(h, 0, 25, -4.2, 9.4, 8, 1.4, 'ash')
for s in (1, -1):
    c(h, s * 4.4, 25, .2, 1.4, 8, 8.6, 'ash'); glow(h, s * 1.9, 28.2, 4.1, 2.2, 1.2, .5); c(h, s * 3.6, 33.6, -1, 1.6, 4.4, 1.6, 'ash', rot=(-14, 0, s * -24))
c(h, 0, 25.4, 3.9, 6, 2, .8, 'ash', art='plates')
for s, n in ((1, 'armR'), (-1, 'armL')):
    a = bone(n, b, s * 6.6, 23, 0)
    c(a, s * 7.4, 21, 0, 5.4, 4.4, 6, 'ash', art='plate'); c(a, s * 7.8, 12.4, 0, 3.6, 9, 3.8, 'soot'); c(a, s * 7.8, 10, .2, 4.4, 4, 4.6, 'ash', art='plates')
    if s > 0:
        c(a, 7.8, 0, 3.4, 1.4, 36, 1.4, 'soot'); c(a, 7.8, 35, 3.4, 3, 1.6, 2.4, 'ash'); c(a, 7.8, 36.4, 3.4, 2.4, 8, 1, 'ash', art='plate')
        c(a, 9.6, 37, 3.4, 2.2, 5, .8, 'ash', rot=(0, 0, -18)); glow(a, 7.8, 36.6, 4.1, .7, 6, .5)

# ---------------------------------------------------------------- the mine, on the ground at y 0 (about 18 wide)
model('ash_mine')
b = bone('body', -1, 0, 0, 0)
c(b, 0, 0, 0, 13, 3, 13, 'soot'); c(b, 0, 0, 0, 13, 2.4, 13, 'soot', rot=(0, 45, 0)); c(b, 0, 2.6, 0, 9.6, 3, 9.6, 'ash', art='plate'); c(b, 0, 5.4, 0, 6, 2, 6, 'soot')
glow(b, 0, 7, 0, 3.6, 2.2, 3.6)
for k in range(4):
    a = k * 90 + 45
    c(b, 0, 2, 7.4, 2.2, 2.4, 4, 'ash', rot=(-30, a, 0), at=(0, 1, 0)); c(b, 0, 4.4, 6.6, 1.4, 4, 1.4, 'ash', rot=(26, a, 0), at=(0, 1, 0))
for k in range(4):
    glow(b, 0, 3.2, 4.9, 1, 1.6, .5, rot=(0, k * 90, 0)) if False else None
for s in (1, -1):
    glow(b, s * 4.9, 3.2, 0, .5, 1.6, 2.4); glow(b, 0, 3.2, s * 4.9, 2.4, 1.6, .5)

finish(sys.argv[1], 'magic_kit_draft', 256)
