"""Kotodama Magic figures (own designs, blocky): the otherworld trident, a demon sword, a hand of underworld matter, a shadow devil mask, the great eye, the word lock and a halt stake.
Run: bv/bin/python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
L.K = 1.0

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['ink'] = ramp('050308 0B0714 130C22 1D1234 2A1A4A')
R['iron'] = ramp('140E22 221839 342756 4A3A76 6C58A0')
R['vio'] = ramp('3A1478 5A24B0 8A4CFF B088FF E4D4FF')
R['silver'] = ramp('37324A 5C5678 8A84A6 BCB6D4 EDEAF8')
R['bone'] = ramp('6A5C88 9A8CB8 C8BCE0 EEE8FA')

_paint = L.paint
def paint(f, light):
    out = _paint(f, light); h, w = light.shape
    if f['mat'] in ('ink', 'iron') and min(h, w) > 2:            # a violet lip of mana on the black things
        c = np.array((138, 76, 255), float)
        out[0, :] = out[0, :] * .35 + c * .65; out[:, 0] = out[:, 0] * .6 + c * .4
    if f['mat'] == 'vio': out = out * .35 + np.array(R['vio'][3]) * .25 + out * .4
    return out
L.paint = paint

def b(bn, x, y, z, w, h, d, mat='ink', art=None, rot=(0, 0, 0), at=None): box(bn, x, y, z, w, h, d, mat, rot=rot, at=at, art=art)

# ------------------------------------------------ the otherworld trident: butt at y 0, the middle point at the top (y 70)
model('kotodama_trident')
t = bone('body', -1, 0, 0, 0)
b(t, 0, 0, 0, 3, 3, 3, 'vio'); b(t, 0, 3, 0, 2, 45, 2, 'iron', 'flow')
for y in (9, 23, 37): b(t, 0, y, 0, 2.8, 1.6, 2.8, 'silver')
b(t, 0, 47, 0, 3.8, 3, 3.8, 'silver'); b(t, 0, 47.6, 0, 1.6, 1.8, 4.2, 'vio')
b(t, 0, 50, 0, 14, 2.6, 2.6, 'iron')
for s in (1, -1):
    b(t, s * 6.2, 52, 0, 2.4, 9, 2.0, 'iron'); b(t, s * 6.2, 61, 0, 1.6, 3, 1.4, 'vio')
    b(t, s * 7.6, 58.5, 0, 1.6, 4.2, 1.2, 'iron', rot=(0, 0, s * 42), at=(s * 6.6, 58.5, 0))
    b(t, s * 3.0, 50.4, 0, 1.4, 4.4, 1.6, 'vio', rot=(0, 0, -s * 38), at=(s * 3.0, 50.4, 0))
b(t, 0, 52, 0, 2.8, 13, 2.2, 'iron'); b(t, 0, 65, 0, 1.9, 3.5, 1.6, 'vio'); b(t, 0, 68, 0, 1.0, 3, 1.0, 'vio')
for s in (1, -1): b(t, s * 1.9, 62, 0, 1.6, 5, 1.2, 'iron', rot=(0, 0, s * 40), at=(s * 1.2, 62, 0))

# ------------------------------------------------ a demon sword: pommel at y 0, blade up to the point at y 58
model('kotodama_sword')
s_ = bone('body', -1, 0, 0, 0)
b(s_, 0, 0, 0, 4, 4, 3.2, 'iron'); b(s_, 0, 1, 0, 1.8, 2, 3.8, 'vio')
b(s_, 0, 4, 0, 2.6, 10, 2.4, 'ink', 'belt')
b(s_, 0, 14, 0, 9, 3.4, 3.6, 'iron'); b(s_, 0, 14.6, 0, 3.2, 2.4, 4.4, 'vio')
for s in (1, -1):
    b(s_, s * 6.0, 15.0, 0, 4.4, 2.6, 2.8, 'iron', rot=(0, 0, s * 24), at=(s * 4, 16, 0))
    b(s_, s * 8.6, 16.6, 0, 2.0, 6.4, 2.0, 'iron', rot=(0, 0, -s * 16), at=(s * 8.6, 16.6, 0))
    b(s_, s * 9.6, 22.4, 0, 1.2, 3.2, 1.2, 'vio', rot=(0, 0, -s * 26), at=(s * 9.6, 22.4, 0))
b(s_, 0, 17, 0, 6.4, 27, 1.8, 'iron', 'flow'); b(s_, 0, 17, 0, 1.6, 30, 2.6, 'ink')
for s in (1, -1):
    b(s_, s * 3.5, 19, 0, 1.0, 24, 1.0, 'vio')
    b(s_, s * 3.9, 27, 0, 1.8, 6, 1.2, 'iron', rot=(0, 0, -s * 34), at=(s * 3.2, 27, 0))
    b(s_, s * 3.9, 38, 0, 1.6, 5, 1.2, 'iron', rot=(0, 0, -s * 30), at=(s * 3.2, 38, 0))
for y in (21, 27, 33, 39): b(s_, 0, y, 0, 2.6, 2.2, 3.0, 'vio')
b(s_, 0, 44, 0, 5.0, 6, 1.6, 'iron'); b(s_, 0, 50, 0, 3.4, 4, 1.4, 'iron'); b(s_, 0, 54, 0, 1.8, 3, 1.2, 'vio'); b(s_, 0, 57, 0, .8, 2, 1.0, 'vio')

# ------------------------------------------------ a hand of the underworld: forearm from y 0, palm, clawed fingers that curl, front +z
model('kotodama_hand')
arm = bone('arm', -1, 0, 0, 0)
b(arm, 0, 0, 0, 7, 9, 6, 'ink', 'flow'); b(arm, 0, 8, 0, 5.4, 9, 4.6, 'ink', 'flow'); b(arm, 0, 6, 0, 8, 2.2, 7, 'iron', rot=(0, 20, 6))
b(arm, .4, 12.5, 0, 6.4, 1.4, 5.6, 'vio', rot=(0, -10, -8))
palm = bone('palm', arm, 0, 17, 0)
b(palm, 0, 16.5, 0, 10, 8, 4.4, 'iron'); b(palm, 0, 18, 2.0, 4, 3.6, 1.0, 'vio')
fingers = []
for k, (x, l) in enumerate(((-3.8, 7), (-1.3, 8.6), (1.3, 8.2), (3.8, 6.4))):
    f = bone('f%d' % k, palm, x, 24.5, 0)
    b(f, x, 24, 0, 2.1, l, 2.4, 'iron')
    g = bone('g%d' % k, f, x, 24 + l, 0)
    b(g, x, 23.6 + l, 0, 1.8, l * .75, 2.0, 'ink'); b(g, x, 23.6 + l + l * .75, 0, 1.1, 3.8, 1.2, 'bone')
th = bone('thumb', palm, 4.6, 18, 0)
b(th, 6.2, 17.6, .6, 2.4, 7, 2.6, 'iron', rot=(0, 0, -34), at=(4.6, 18, .6)); b(th, 8.6, 23.0, .6, 1.6, 5, 1.8, 'ink', rot=(0, 0, -14), at=(8.6, 23, .6)); b(th, 9.4, 27.8, .6, 1.0, 3.2, 1.1, 'bone', rot=(0, 0, -6), at=(9.4, 27.8, .6))

# ------------------------------------------------ a mask of dread: horned head with a face on both sides (seen by the caster and by the foe), shadow torso under it
model('kotodama_devil')
h = bone('body', -1, 0, 0, 0)
b(h, 0, 0, 0, 3, 5, 3); b(h, 0, 4, 0, 6, 6, 4, 'ink', 'flow'); b(h, 0, 9, 0, 10, 6, 5, 'ink', 'flow'); b(h, 0, 14, 0, 18, 5, 6, 'ink', 'flow')
for s in (1, -1):
    b(h, s * 11, 10, 0, 4, 10, 4, 'ink', 'flow', rot=(0, 0, s * 18), at=(s * 9, 18, 0)); b(h, s * 14, 3, 0, 2.6, 8, 2.6, 'iron', rot=(0, 0, s * 8), at=(s * 14, 11, 0))
    for k in (-1, 0, 1): b(h, s * 15 + k * 1.3, -1, 0, .9, 4.6, 1.0, 'bone', rot=(0, 0, k * 12), at=(s * 15 + k * 1.3, 3.6, 0))
    b(h, s * 9, 18, 0, 4, 4, 4, 'iron', rot=(0, 0, -s * 30), at=(s * 9, 18, 0))
head = bone('head', h, 0, 19, 0)
b(head, 0, 20, 0, 12, 13, 7)
b(head, 0, 18.4, 0, 8, 3, 6, 'iron')
for s in (1, -1):
    b(head, s * 7.6, 28, 0, 5, 3.6, 3.6, 'iron', rot=(0, 0, s * 12), at=(s * 6, 29, 0))
    b(head, s * 10.6, 29.6, 0, 3.2, 8, 3.0, 'iron', rot=(0, 0, -s * 12), at=(s * 10.6, 29.6, 0))
    b(head, s * 11.0, 36.6, 0, 2.0, 5.4, 2.0, 'bone', rot=(0, 0, s * 14), at=(s * 11, 37, 0))
for face in (1, -1):
    for s in (1, -1):
        b(head, s * 3.0, 27.0, face * 3.6, 3.8, 2.0, .8, 'vio', rot=(0, 0, s * 18), at=(s * 3, 28, face * 3.6))
        b(head, s * 3.2, 29.4, face * 3.8, 5.0, 1.6, 1.0, 'iron', rot=(0, 0, s * 22), at=(s * 3, 30, face * 3.8))
    b(head, 0, 21.4, face * 3.6, 8.4, 2.6, .8, 'vio', 'throat')
    for x in (-3.4, -1.7, 0, 1.7, 3.4):
        b(head, x, 22.6, face * 4.0, .9, 2.0, .6, 'bone'); b(head, x + .5, 21.0, face * 4.0, .8, 1.4, .6, 'bone')
    b(head, 0, 25, face * 3.7, 1.4, 3, .8, 'iron')

# ------------------------------------------------ the great eye that reveals: lids of black iron, a white ball, a violet iris; looks along +z
model('kotodama_eye')
e = bone('body', -1, 0, 0, 0)
for x, hh in ((-9, 8), (-6, 12), (-3, 14), (0, 15), (3, 14), (6, 12), (9, 8)): b(e, x, -hh / 2, 0, 3, hh, 5, 'silver')
iris = bone('iris', e, 0, 0, 0)
b(iris, 0, -5.5, 2.4, 9, 11, 1.4, 'vio', 'gem'); b(iris, 0, -6.6, 2.2, 6, 13.2, 1.2, 'vio'); b(iris, 0, -4.5, 3.3, 3, 9, .8, 'ink'); b(iris, -2.2, 2.0, 3.8, 1.6, 1.6, .5, 'bone')
for x, hh, tilt in ((-12, 4.0, 40), (-8.4, 7.6, 26), (-4.2, 9.4, 12), (0, 10.0, 0), (4.2, 9.4, -12), (8.4, 7.6, -26), (12, 4.0, -40)):
    b(e, x, hh - 1.4, 1.2, 5, 3.0, 6.4, 'iron', rot=(0, 0, tilt), at=(x, hh, 1.2)); b(e, x, -hh - 1.4, 1.2, 5, 3.0, 6.4, 'iron', rot=(0, 0, -tilt), at=(x, -hh, 1.2))
for x, hh, a in ((-10, 9, 42), (-5, 12.6, 20), (0, 14, 0), (5, 12.6, -20), (10, 9, -42)): b(e, x, hh, 0, 1.4, 5.4, 1.4, 'iron', rot=(0, 0, a), at=(x, hh, 0))

# ------------------------------------------------ the word lock: a black padlock with a violet keyhole on both sides; the shackle drops shut
model('kotodama_lock')
body = bone('body', -1, 0, 0, 0)
b(body, 0, 0, 0, 14, 11, 6, 'iron', 'plate'); b(body, 0, -1.2, 0, 10, 1.4, 5, 'ink')
for s in (1, -1):
    b(body, 0, 5, s * 3.2, 4.2, 4.0, .6, 'vio'); b(body, 0, 2, s * 3.2, 2.0, 3.6, .6, 'vio')
    b(body, s * 6.6, 0, 0, 1.6, 11, 7, 'silver')
sh = bone('shackle', body, 0, 11, 0)
for s in (1, -1): b(sh, s * 4.6, 11, 0, 2.4, 7, 2.4, 'silver')
b(sh, 0, 18, 0, 8, 2.4, 2.4, 'silver')
for s in (1, -1): b(sh, s * 4.0, 17, 0, 2.6, 2.6, 2.5, 'silver', rot=(0, 0, s * 45))

# ------------------------------------------------ the halt stake: a heavy square nail of black word-iron, point at y 0
model('kotodama_stake')
st = bone('body', -1, 0, 0, 0)
b(st, 0, 0, 0, 1.6, 4, 1.6, 'vio'); b(st, 0, 3.6, 0, 3.4, 5, 3.4, 'iron'); b(st, 0, 8.4, 0, 6, 22, 6, 'iron', 'flow')
for y in (12, 25): b(st, 0, y, 0, 7.4, 2.0, 7.4, 'silver')
for rot in (0, 90):
    for y, w, hh in ((21.4, 4.2, 1.2), (18.6, 1.3, 2.8), (16.4, 3.4, 1.2), (14.8, 1.3, 1.6)):
        b(st, 0, y, 0, w if rot == 0 else 6.6, hh, 6.6 if rot == 0 else w, 'vio')
b(st, 0, 30, 0, 10, 4.4, 10, 'iron'); b(st, 0, 34, 0, 6, 2.0, 6, 'silver')

finish(sys.argv[1], 'magic_kit_draft', 512)

import numpy as np
sys.path.insert(0, __import__('os').path.dirname(__import__('os').path.abspath(__file__))); from sheet import Sheet, metal
def silk(u, e, R):
    q = e + .10 * np.sin(u * 5 + 1) + .04 * np.sin(u * 11); o = np.zeros(e.shape + (3,)); o[:] = R[2]
    for lo, k in ((-.6, 3), (.05, 4), (.62, 5)): o[q > lo] = R[k]
    o[np.abs(q + .2) < .07] = R[1]; o[np.abs(q - .42) < .05] = R[5]; o[np.abs(u) > .88] = R[1]; return o
s = Sheet(sys.argv[1] + '/magic_kit_draft.png')
s.env(0, silk, '07030F 140A28 2A1660 4A28A8 8A4CFF E4D8FF'); s.env(1, metal, '030207 0D0818 1D1234 34206A 8A4CFF E4D8FF'); s.env(2, metal, '1A0A40 3A1478 6A30D8 A070FF D8C4FF FFFFFF'); s.env(3, silk, '1C1A22 3A3842 66636E 8C8894 B4B0BC E8E6EE')
H = lambda h: np.array([int(h[i:i+2], 16) for i in (0, 2, 4)], float); own = np.full((32, 32, 4), 255.); own[..., :3] = H('B088FF'); own[2:30, 2:30, :3] = H('4A24A0'); own[4:28, 4:28, :3] = H('1D1234'); own[6:26, 6:26, :3] = H('130C22'); own[4:6, 4:28, :3] = H('8A4CFF')
s.tiles(own); s.smear('140A28 4A28A8 8A4CFF D8C4FF FFFFFF'); s.save()
