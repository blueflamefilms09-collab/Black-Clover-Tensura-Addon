"""Blocky figures of the Permeation drawings, built and baked in Blender through spell_lib. Run: python -W ignore models.py out"""
import sys; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender')
from spell_lib import *
def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['phase'] = ramp('0D4766 146E93 1E9BBE 3FCBE6 8FE9F8 E2FDFF')
R['hull'] = ramp('061D30 0A3049 104A68 196889 2A8DAE 57BCD6')
R['rim'] = ramp('9EF2FF D2FBFF FFFFFF FFFFFF')
R['vio'] = ramp('2A1B5E 3F2C8C 5A44BC 7E66E4 AE98FA E4DAFF')

# ---------------------------------------------------------------- the hand that passes into things (fingers point +z, about 26 units long)
model('permeation_hand'); arm = bone('arm', -1, 0, 0, -10)
palm = bone('palm', arm, 0, 0, 0); fg = bone('fingers', palm, 0, 1, 8); tm = bone('thumb', palm, -5, 0, 2)
box(arm, 0, -3.6, -13, 7.2, 7.2, 8, 'hull', art='flow')              # the sleeve end fades into the magic
box(arm, 0, -3.2, -5, 6.4, 6.4, 9, 'phase')
box(arm, 0, -3.9, -1.6, 7.6, 7.8, 2.2, 'hull', art='plate')          # cuff
box(palm, 0, -2.6, 4, 9.6, 5.2, 8, 'phase', art='clay')
box(palm, 0, 2.6, 4, 7.6, .7, 6, 'hull')                             # back of the hand
for i, x in enumerate((-3.6, -1.2, 1.2, 3.6)):
    ln = (6.6, 7.8, 8.0, 6.4)[i]
    box(fg, x, -1.6, 8 + ln / 2, 2.1, 3.0, ln, 'phase')
    box(fg, x, -1.5, 8 + ln + .6, 1.8, 2.6, 1.4, 'rim')
    box(fg, x, 1.4, 8.8, 2.1, .7, 1.6, 'rim')                        # knuckles
box(tm, -6, -2.2, 4.5, 2.6, 3.2, 6.6, 'phase')
box(tm, -6, -2.0, 8.6, 2.2, 2.8, 2, 'rim')

# ---------------------------------------------------------------- an invisible soldier: a heavy knight with a long sword, 34 units tall, front +z
model('permeation_knight'); root = bone('root', -1, 0, 12, 0)
hd = bone('head', root, 0, 24, 0); ra = bone('armR', root, -6, 22, 0); la = bone('armL', root, 6, 22, 0); rl = bone('legR', root, -2.4, 12, 0); ll = bone('legL', root, 2.4, 12, 0)
box(hd, 0, 24, 0, 8.6, 8.6, 8.6, 'phase', art='plate')
box(hd, 0, 27.4, 4.4, 7, 1.3, .5, 'hull'); box(hd, 0, 24.8, 4.4, 1.2, 3.4, .5, 'hull')      # the visor slit, a T
for s in (-1, 1): box(hd, s * 1.9, 27.6, 4.7, 1.3, .8, .4, 'rim')                            # two cold eyes
box(hd, 0, 32.4, -.5, 1.8, 3.4, 7.4, 'vio', art='flow')                                      # crest
box(root, 0, 17, 0, 10.4, 7.4, 6.2, 'phase', art='plate')
box(root, 0, 12, 0, 8.4, 5, 4.6, 'hull', art='bands')
box(root, 0, 19, 3.3, 2.6, 2.6, .5, 'rim')
box(root, 0, 9.4, 2.6, 5, 4, .7, 'vio', art='flow')
for b, s in ((ra, -1), (la, 1)):
    box(b, s * 7, 20.4, 0, 5.4, 4.4, 6, 'hull', art='plate')                                 # pauldron
    box(b, s * 7, 14, 0, 3.6, 7, 3.6, 'phase')
    box(b, s * 7, 10, 0, 4.4, 4.6, 4.4, 'hull', art='plate')
for b, s in ((rl, -1), (ll, 1)):
    box(b, s * 2.4, 5, 0, 4, 7.4, 4.2, 'phase', art='plates')
    box(b, s * 2.4, 0, .5, 4.6, 5.4, 5.4, 'hull', art='boot')
box(ra, -7, 10.6, 3.6, 1.8, 1.8, 5, 'vio')                                                   # grip
box(ra, -7, 8.4, 6.4, 1.4, 6.2, 1.6, 'hull', art='plate')                                    # cross guard
box(ra, -7, 10.2, 15.5, 1.2, 2.8, 17, 'rim')                                                 # blade along +z
box(ra, -7, 10.8, 25, 1.0, 1.6, 2.4, 'rim')

# ---- the echo of a person: a plain blocky body, feet at 0, 32 units, front +z
model('permeation_echo'); r = bone('root', -1, 0, 12, 0)
hd = bone('head', r, 0, 24, 0); ra = bone('armR', r, -6, 22, 0); la = bone('armL', r, 6, 22, 0); rl = bone('legR', r, -2, 12, 0); ll = bone('legL', r, 2, 12, 0)
box(hd, 0, 24, 0, 8, 8, 8, 'phase', art='clay'); box(r, 0, 12, 0, 8, 12, 4, 'phase', art='clay')
for s in (-1, 1): box(hd, s * 1.8, 27, 4.2, 1.6, 1.0, .4, 'rim')
for b, s in ((ra, -1), (la, 1)): box(b, s * 6, 12, 0, 4, 12, 4, 'phase', art='flow')
for b, s in ((rl, -1), (ll, 1)): box(b, s * 2, 0, 0, 4, 12, 4, 'phase', art='flow')
finish(sys.argv[1], 'magic_kit_draft', 512)

import numpy as np
sys.path.insert(0, __import__('os').path.dirname(__import__('os').path.abspath(__file__))); from sheet import Sheet, metal
def silk(u, e, R):
    q = e + .10 * np.sin(u * 5 + 1) + .04 * np.sin(u * 11); o = np.zeros(e.shape + (3,)); o[:] = R[2]
    for lo, k in ((-.6, 3), (.05, 4), (.62, 5)): o[q > lo] = R[k]
    o[np.abs(q + .2) < .07] = R[1]; o[np.abs(q - .42) < .05] = R[5]; o[np.abs(u) > .88] = R[1]; return o
s = Sheet(sys.argv[1] + '/magic_kit_draft.png')
s.env(0, silk, '061D30 0E5A7C 1E9BBE 3FCBE6 8FE9F8 E2FDFF'); s.env(1, metal, '04101F 0A3049 146E93 2A8DAE 9EF2FF FFFFFF'); s.env(2, silk, '1A1240 3F2C8C 5A44BC 7E66E4 AE98FA E4DAFF'); s.env(3, metal, '0D4766 1E9BBE 3FCBE6 8FE9F8 E2FDFF FFFFFF')
H = lambda h: np.array([int(h[i:i+2], 16) for i in (0, 2, 4)], float); own = np.full((32, 32, 4), 255.); own[..., :3] = H('E2FDFF'); own[2:30, 2:30, :3] = H('3FCBE6'); own[4:28, 4:28, :3] = H('1E9BBE'); own[4:28, 4:28, 3] = 90.; own[6:8, 6:26] = (158, 242, 255, 230)
s.tiles(own); s.smear('0A3049 1E9BBE 3FCBE6 E2FDFF FFFFFF'); s.save()
