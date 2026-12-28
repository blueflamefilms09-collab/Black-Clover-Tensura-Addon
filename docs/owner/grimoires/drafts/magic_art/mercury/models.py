"""Blocky mirror-silver models for Mercury Magic (blade, spears, eagle, wings, guardian plate, shackle cuff), built, lit and baked in Blender through spell_lib.
Run: python -W ignore models.py out     Weapons point along +y; things with a face have it to +z."""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender')
import numpy as np, spell_lib
from spell_lib import *
spell_lib.K = 1.5
def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['merc'] = ramp('151A27 2A3247 4C5870 7C89A6 AFBCD6 DCE6F8 FFFFFF')       # the liquid's own mirror: dark horizon to white sky
R['mercd'] = ramp('0D111C 1B2233 343F57 586684 8796B4 BAC8E2 EEF4FF')
R['mercf'] = ramp('0C101A 171E2D 252F45 384460 525F7E 7B89AA')       # a field in shadow
R['eyeink'] = ramp('05070C 0A0E18 111726 1A2236 252F48')

# ---- mirror metal: bright above, a hard dark horizon, the ground thrown back below, a slanting glint
_paint = spell_lib.paint
def chrome(f, light):
    if f['art'] != 'chrome': return _paint(f, light)
    h, w = light.shape; g = seed(f['id']); y, x = np.mgrid[0:h, 0:w]; up = (h - 1 - y + .5) / h; side = f['side']
    wav = (noise(g, h, w, 7) - .5) * .12
    if side == 'top': v = .68 + wav + .2 * (((x + y) % 19) < 4) - .24 * ((((x + y) % 19) >= 9) & (((x + y) % 19) < 13))
    elif side == 'bottom': v = .42 + wav
    else:
        t = up + wav; v = .46 + .26 * t + wav
        if min(h, w) >= 4 and h >= 7: v = np.where((t > .34) & (t < .52), v - .34, v); v = np.where((t >= .52) & (t < .62), v + .14, v)      # the horizon in the mirror
        v = v + .22 * ((((x + y + int(g.integers(0, 31))) % 31) < 3) & (min(h, w) >= 5))
    v = v + .14 * (x < 1) - .12 * (x >= w - 1) + .16 * ((y < 1) & (side != 'bottom'))
    k = np.clip(v + (light - .5) * .42, 0, .999); ramp_ = R[f['mat']]; return ramp_[(k * len(ramp_)).astype(int)].copy().astype(float)
spell_lib.paint = chrome
def bx(b, x, y, z, w, h, d, mat='merc', rot=(0, 0, 0), at=None): box(b, x, y, z, w, h, d, mat, rot=rot, at=at, art='chrome')

# ---- the Silver Blade: a long double-edged sword (grip at y 0, point up)
model('mercury_blade'); r = bone('root', -1, 0, 0, 0)
bx(r, 0, -11, 0, 3.4, 2.6, 2.6, rot=(0, 45, 0)); bx(r, 0, -8.6, 0, 1.8, 8.6, 1.8, 'mercd')
bx(r, 0, 0, 0, 5, 3, 3.2)
for s in (1, -1):
    bx(r, s * 4.6, .4, 0, 5, 2, 2.2, rot=(0, 0, s * 14), at=(s * 2, 1.4, 0)); bx(r, s * 7.6, 1.6, 0, 2.2, 3, 1.6, rot=(0, 0, s * 28), at=(s * 7, 1.6, 0))
y = 3
for w, h, d in ((5.4, 8, 1.5), (5.0, 8, 1.4), (5.6, 7, 1.3), (4.6, 4, 1.1), (3.4, 3, 1.0), (2.2, 3, .9), (1, 2.6, .7)):
    bx(r, 0, y, 0, w, h, d); y += h
bx(r, 0, 4, 0, 1.2, 19, 2.0, 'mercd')

# ---- the Silver Spear: a thick shaft, a long leaf head (butt at y 0, point up)
model('mercury_spear'); r = bone('root', -1, 0, 0, 0)
bx(r, 0, 0, 0, 2.6, 3, 2.6, rot=(0, 45, 0)); bx(r, 0, 3, 0, 1.8, 25, 1.8, 'mercd')
for yy in (8, 25): bx(r, 0, yy, 0, 3, 1.6, 3)
bx(r, 0, 28, 0, 4.4, 2.4, 3.2, rot=(0, 45, 0))
y = 30
for w, h, d in ((4.6, 2, 2.4), (6.6, 3.4, 2.2), (5.2, 3.4, 1.8), (3.6, 3, 1.5), (2.2, 3, 1.2), (1, 2.4, .9)):
    bx(r, 0, y, 0, w, h, d); y += h

# ---- the Wing Barrage spear: a feathered javelin, two little wings at its tail
model('mercury_quill'); r = bone('root', -1, 0, 0, 0)
bx(r, 0, 0, 0, 1.4, 24, 1.4, 'mercd'); bx(r, 0, 22, 0, 3, 2, 3, rot=(0, 45, 0))
y = 24
for w, h, d in ((5.4, 3, 1.8), (4.0, 3.4, 1.4), (2.4, 3, 1.1), (1, 2.6, .8)):
    bx(r, 0, y, 0, w, h, d); y += h
for s in (1, -1):
    for k, (l, a) in enumerate(((9, 36), (8, 52), (6.5, 70))):
        bx(r, s * 1, 1 + k * 3.2, 0, 2.6 - .4 * k, l, .8, rot=(0, 0, s * (180 - a)), at=(s * 1, 1 + k * 3.2, 0))

# ---- the Silver Eagle: front +z, about 62 units from wing tip to wing tip
def wing(b1, b2, s, fs):
    """one wing: the arm with its coverts and secondaries on b1, the fanned primaries on b2; s = side"""
    bx(b1, s * 10.5, 1.4, 2.4, 12, 2.6, 4.2)
    bx(b1, s * 10.5, 1.2, -1.2, 12, 1.6, 5, 'mercf')
    for k in range(4):
        x = s * (6.2 + k * 3.0); l = 9 + k * 1.1
        bx(b1, x, 1.0 - .2 * (k % 2), -3 - l / 2, 2.9, 1.0, l, 'merc' if k % 2 else 'mercd', rot=(0, -s * 4 * k, 0), at=(x, 1.4, -3))
        bx(b1, x, 1.0 - .2 * (k % 2), -3 - l - 1, 1.6, .9, 2, rot=(0, -s * 4 * k, 0), at=(x, 1.4, -3))
    bx(b2, s * 19, 1.6, 3.2, 6.4, 2.2, 3.4); bx(b2, s * 23.4, 1.7, 3.2, 4, 1.8, 2.6)
    for k, (l, a) in enumerate(((13, 4), (15, 20), (17, 38), (17, 56), (15, 74), (11, 90))):
        x = s * (17.5 + k * 1.5); y = 1.5 + .05 * k
        bx(b2, x, y, 2.6 - l / 2, 2.8, .9, l, 'merc' if k % 2 else 'mercf', rot=(0, -s * a, 0), at=(x, y, 2.6))
        bx(b2, x, y, 2.6 - l - 1.4, 1.5, .8, 2.8, rot=(0, -s * a, 0), at=(x, y, 2.6))
model('mercury_eagle'); r = bone('root', -1, 0, 0, 0)
bx(r, 0, -4, 0, 8.6, 7.6, 11); bx(r, 0, -3, 6.4, 7, 7, 3.6); bx(r, 0, -3, -7, 6.4, 5.4, 4.6); bx(r, 0, 3.4, -1, 5.4, 1.4, 8, 'mercd')
for k in range(3): bx(r, 0, -4.8 + k * .1, 4 - k * 3.4, 6.4 - k, 1.2, 3, 'mercd')
head = bone('head', r, 0, 1, 7)
bx(head, 0, -.6, 9, 4.8, 5.4, 4.4, rot=(-28, 0, 0), at=(0, 0, 8))
bx(head, 0, 2.2, 12.4, 5.6, 5.4, 6)
bx(head, 0, 6.8, 11.4, 4.2, 1.4, 4)
for k in range(3): bx(head, 0, 6.4 - k * 1.4, 8.4 - k * 1.6, 2.6 - .5 * k, 1.2, 3.6, 'mercd', rot=(14, 0, 0))
bx(head, 0, 2.8, 16.6, 3.4, 2.8, 2.8); bx(head, 0, 2.2, 18.6, 2.4, 2.6, 1.6); bx(head, 0, 1, 18.9, 1.6, 1.8, 1.2, 'mercd'); bx(head, 0, 1.4, 16, 2.8, 1.2, 3, 'mercd')
for s in (1, -1):
    box(head, s * 2.9, 4.6, 13.4, .6, 1.8, 2, 'eyeink'); bx(head, s * 2.8, 6.4, 13.2, 1, 1.1, 3.6, 'mercd', rot=(8, 0, 0))
w1 = bone('wingR', r, 4, 2, 1); w2 = bone('wingR2', w1, 16.5, 2.4, 2); wing(w1, w2, 1, None)
w3 = bone('wingL', r, -4, 2, 1); w4 = bone('wingL2', w3, -16.5, 2.4, 2); wing(w3, w4, -1, None)
tail = bone('tail', r, 0, -.5, -9)
for k, a in enumerate((-30, -15, 0, 15, 30)):
    l = 13 - abs(k - 2) * 1.2
    bx(tail, 0, -.6 - .15 * abs(k - 2), -9 - l / 2, 3.2, 1, l, 'merc' if k % 2 == 0 else 'mercd', rot=(0, a, 0), at=(0, 0, -9))
    bx(tail, 0, -.6 - .15 * abs(k - 2), -9 - l - 1.2, 1.8, .9, 2.4, rot=(0, a, 0), at=(0, 0, -9))
legs = bone('legs', r, 0, -4, -1)
for s in (1, -1):
    bx(legs, s * 2.4, -7, -2, 1.8, 3.4, 1.8, rot=(30, 0, 0)); bx(legs, s * 2.4, -8.2, -3, 2.6, 1.4, 2.6, 'mercd')
    for k in (-1, 0, 1): bx(legs, s * 2.4 + k * 1.1, -8.8, -1.4, .7, .9, 2.6, rot=(18, k * 14, 0), at=(s * 2.4, -8, -2.6))

# ---- the casting wings of the barrage: the eagle's two wings alone
model('mercury_wings'); r = bone('root', -1, 0, 0, 0)
w1 = bone('wingR', r, 4, 2, 1); w2 = bone('wingR2', w1, 16.5, 2.4, 2); wing(w1, w2, 1, None)
w3 = bone('wingL', r, -4, 2, 1); w4 = bone('wingL2', w3, -16.5, 2.4, 2); wing(w3, w4, -1, None)

# ---- the Silver Guardian's plate: a kite shield with a rim and a small eagle on it (middle at y 0, face +z)
model('mercury_plate'); r = bone('root', -1, 0, 0, 0)
rows = ((8, 13, 3), (2, 14, 6), (-3, 12, 5), (-7, 9, 4), (-10, 6, 3), (-12.4, 2.8, 2.4))
for yy, w, h in rows:
    bx(r, 0, yy, 0, w, h, 1.2, 'mercf')
    for s in (1, -1): bx(r, s * (w / 2 + .5), yy, .2, 1.3, h, 1.8)
bx(r, 0, 11, .2, 14.4, 1.5, 1.8); bx(r, 0, -13.6, .2, 2, 1.4, 1.8)
bx(r, 0, -1.6, 1, 2.4, 8, 1); bx(r, 0, 4.4, 1.1, 2.6, 2.8, 1.2); bx(r, 1.9, 4.2, 1.2, 1.6, 1.1, .9); bx(r, 0, -6.6, 1, 4.6, 1.8, .9)
for s in (1, -1):
    for i, (yy, hh) in enumerate(((1.2, 3.6), (2.6, 4.2), (4.2, 4.4))): bx(r, s * (2 + 1.55 * i), yy - .4 * i, .9 - .05 * i, 1.6, hh - .3 * i, .9)

# ---- the shackle: a faceted cuff with bolts, round y
model('mercury_cuff'); r = bone('root', -1, 0, 0, 0)
for k in range(8):
    a = k * 45
    bx(r, 0, -2.2, 8.2, 7.4, 4.4, 2.2, rot=(0, a, 0), at=(0, 0, 0))
    bx(r, 0, -2.9, 8.4, 7.6, .9, 2.6, 'mercd', rot=(0, a, 0), at=(0, 0, 0)); bx(r, 0, 2.0, 8.4, 7.6, .9, 2.6, 'mercd', rot=(0, a, 0), at=(0, 0, 0))
    if k % 2 == 0: bx(r, 0, -1.2, 9.8, 2.4, 2.4, 1.8, rot=(0, a, 0), at=(0, 0, 0))

finish(sys.argv[1], 'magic_kit_draft', 512)
