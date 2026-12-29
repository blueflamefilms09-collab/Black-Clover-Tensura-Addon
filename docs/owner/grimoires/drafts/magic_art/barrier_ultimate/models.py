"""Blocky barrier constructs for Barrier Magic: the voodoo weapons, the padlock of Spatial Lock, the ritual mask and pin, the Kingdom's tower and crown. Built, lit and baked in Blender through spell_lib.
16 units = one block, one texture pixel a unit. Weapons point along +z with their middle at 0; things that stand, stand on y 0. Run: python -W ignore models.py out"""
import sys; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender')
import numpy as np, spell_lib
from spell_lib import *
import spell_lib; spell_lib.K = 0.7
spell_lib.K = 1
for k, c in {'vdark': '0B0314 190828 2A1048 3E1A66 562882', 'vmid': '2A1260 46229A 6A3FC0 9262DE B68AF0 DCC4FF',
             'vlight': 'B470E8 D690FA E9A0FF F6D0FF FBE8FF FFFFFF', 'vbone': '6A5A70 9C8AA0 CDBCD0 EDE2EE FFFAFF', 'vred': '3A0420 70083A AE1460 E02C8C FF70C0 FFB8E4'}.items():
    R[k] = np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in c.split()], float)
def plate(b, x, y, z, w, h, d, m='vmid', rot=(0, 0, 0), at=None): box(b, x, y, z, w, h, d, m, rot, at, art='plate')
def lit(b, x, y, z, w, h, d, m='vlight', rot=(0, 0, 0), at=None): box(b, x, y, z, w, h, d, m, rot, at)

model('barrier_sword'); b = bone('body', -1, 0, 0, 0)
plate(b, 0, -4, 6, 3, 8, 24, 'vdark'); lit(b, 0, 4, 6, 2, 1.6, 24); lit(b, 0, -5.6, 6, 2, 1.6, 24); lit(b, 0, -1, 6, 3.6, 2, 22, 'vmid')
for i, h in enumerate((8, 5, 2)): lit(b, 0, -h / 2, 19.5 + i * 3, 2.4 - i * .5, h, 3, 'vlight' if i else 'vmid')
plate(b, 0, -3, -8, 18, 6, 4); lit(b, -10, -2, -8, 3, 4, 3); lit(b, 10, -2, -8, 3, 4, 3); plate(b, 0, -8, -8, 4, 16, 3, 'vdark')
box(b, 0, -2, -13.5, 3, 4, 7, 'vdark', art='bands'); plate(b, 0, -3.5, -19, 7, 7, 4); lit(b, 0, -2, -19, 8, 4, 2, 'vred')

model('barrier_axe'); b = bone('body', -1, 0, 0, 0)
box(b, 0, -1.6, -2, 3.2, 3.2, 40, 'vdark', art='bands'); plate(b, 0, -3.5, -23, 7, 7, 3); plate(b, 0, -4, 11, 5, 8, 10)
for s in (1, -1):
    for i, (h, z0, d) in enumerate(((5, 7, 8), (4, 5, 12), (4, 3, 16))):
        y = 4 + sum((5, 4, 4)[:i]); plate(b, 0, y if s > 0 else -y - h, z0 + d / 2 + 0, 3 - i * .4, h, d, 'vmid' if i < 2 else 'vdark')
    y = 17; lit(b, 0, y if s > 0 else -y - 2, 11, 2, 2, 18); lit(b, 0, 13 if s > 0 else -16, 1.5, 2, 3, 3); lit(b, 0, 13 if s > 0 else -16, 20.5, 2, 3, 3)
lit(b, 0, -2, 20, 3, 4, 8); lit(b, 0, -1, 26, 2, 2, 4); lit(b, 0, -2.4, 11, 6, 4.8, 3, 'vred')

model('barrier_arrow'); b = bone('body', -1, 0, 0, 0)
box(b, 0, -1.2, -2, 2.4, 2.4, 34, 'vdark')
for i, (s, d) in enumerate(((11, 3), (9, 3), (6.5, 3), (4, 3), (1.8, 4))):
    z = 14 + i * 3; lit(b, 0, -s / 2, z, 2, s, d, 'vlight' if i in (0, 3, 4) else 'vmid'); lit(b, 0, -1, z, s, 2, d, 'vlight' if i in (0, 3, 4) else 'vmid')
for i, s in enumerate((12, 10, 8)):
    z = -18 + i * 4; plate(b, 0, -s / 2, z, 1, s, 4, 'vred' if i != 1 else 'vmid'); plate(b, 0, -.5, z, s, 1, 4, 'vred' if i != 1 else 'vmid')

model('barrier_trident'); b = bone('body', -1, 0, 0, 0)
box(b, 0, -1.5, -8, 3, 3, 30, 'vdark', art='bands'); plate(b, 0, -3, -24, 6, 6, 3)
plate(b, 0, -2.5, 9, 22, 5, 5); lit(b, 0, -3.5, 9, 6, 7, 6, 'vred')
for s in (-1, 0, 1):
    n = 22 if s == 0 else 15; x = s * 9
    plate(b, x, -2, 11 + n / 2, 3, 4, n); lit(b, x, -3, 11 + n + 1, 5, 6, 3); lit(b, x, -1.5, 11 + n + 4, 3, 3, 3); lit(b, x, -.8, 11 + n + 6.5, 1.4, 1.6, 2)
    if s: lit(b, s * 12, -1.5, 18, 3, 3, 4)

model('barrier_lock'); b = bone('body', -1, 0, 0, 0)
plate(b, 0, 0, 0, 24, 18, 9, 'vmid'); plate(b, 0, 2, 0, 20, 14, 10.4, 'vdark')
for s in (-1, 1):
    lit(b, s * 13, 0, 0, 3, 3, 10); lit(b, s * 13, 15, 0, 3, 3, 10); plate(b, s * 7.5, 18, 0, 4, 9, 4, 'vmid')
lit(b, 0, 26, 0, 19, 4, 4.4); lit(b, 0, 8, 0, 6, 6, 11.2, 'vred'); lit(b, 0, 4, 0, 3, 5, 11.2, 'vred')
lit(b, 0, -1, 0, 26, 1.6, 10.6, 'vlight'); lit(b, 0, 17.4, 0, 26, 1.6, 10.6, 'vlight')

model('barrier_mask'); b = bone('body', -1, 0, 0, 0)
plate(b, 0, 4, 0, 14, 18, 4, 'vdark'); plate(b, 0, 0, 0, 8, 4, 3.6, 'vdark'); plate(b, 0, 22, 0, 10, 3, 3.6, 'vdark')
plate(b, 0, 17, 2, 16, 3, 2, 'vmid'); lit(b, 0, 9, 2.4, 2.4, 9, 2.4, 'vmid')
for s in (-1, 1):
    lit(b, s * 4, 13, 2.2, 4.4, 3, 1, 'vred'); lit(b, s * 4, 13.8, 2.8, 2, 1.6, 1, 'vlight'); lit(b, s * 5.6, 8, 2.2, 1.4, 3, 1, 'vlight')
    plate(b, s * 9, 18, 0, 3, 8, 3, 'vred', rot=(0, 0, -s * 40)); plate(b, s * 4, 23, 0, 3, 9, 2.6, 'vmid', rot=(0, 0, -s * 14))
    lit(b, s * 8.4, 9, 0, 2, 5, 3, 'vbone')
plate(b, 0, 24, 0, 3, 11, 2.6, 'vred')
lit(b, 0, 4, 2.2, 10, 3.6, 1, 'vdark')
for i in range(-2, 3): lit(b, i * 2, 6, 2.8, 1.2, 1.8, 1, 'vbone'); lit(b, i * 2 + 1, 4, 2.8, 1.2, 1.4, 1, 'vbone')

model('barrier_pin'); b = bone('body', -1, 0, 0, 0)
lit(b, 0, 0, 0, .9, 6, .9, 'vbone'); box(b, 0, 6, 0, 1.8, 30, 1.8, 'vbone'); plate(b, 0, 36, 0, 6, 7, 6, 'vred'); plate(b, 0, 37.5, 0, 8, 4, 8, 'vred'); lit(b, 0, 42.6, 0, 3, 1.6, 3, 'vlight'); lit(b, 0, 32, 0, 4, 2, 4, 'vmid')

model('barrier_tower'); b = bone('body', -1, 0, 0, 0)
plate(b, 0, 0, 0, 18, 6, 18, 'vdark'); plate(b, 0, 6, 0, 14, 28, 10, 'vmid'); plate(b, 0, 6.2, 0, 10, 27.6, 14, 'vmid')
plate(b, 0, 34, 0, 18, 5, 18, 'vdark'); lit(b, 0, 33, 0, 18.6, 1.4, 18.6, 'vlight')
for x, z in ((-7, -7), (7, -7), (-7, 7), (7, 7), (0, -8), (0, 8), (-8, 0), (8, 0)): plate(b, x, 39, z, 4, 5 if x and z else 3.4, 4, 'vmid')
for s in (-1, 1): lit(b, 0, 16, s * 7.1, 3, 9, .6, 'vlight'); lit(b, s * 7.1, 16, 0, .6, 9, 3, 'vlight')
plate(b, 0, 39, 0, 8, 8, 8, 'vred'); plate(b, 0, 47, 0, 5, 7, 5, 'vred'); lit(b, 0, 54, 0, 2.4, 6, 2.4, 'vlight')

model('barrier_crown'); b = bone('body', -1, 0, 0, 0)
for s in (-1, 1):
    plate(b, 0, 0, s * 14, 30, 8, 3, 'vdark'); plate(b, s * 14, 0, 0, 3, 8, 25, 'vdark')
    lit(b, 0, -1.2, s * 14, 31, 1.6, 3.8, 'vlight'); lit(b, s * 14, -1.2, 0, 3.8, 1.6, 25, 'vlight')
    lit(b, 0, 2, s * 15.6, 5, 5, 1.6, 'vred'); lit(b, s * 15.6, 2, 0, 1.6, 5, 5, 'vred')
    for x in (-12, 0, 12):
        h = 16 if x == 0 else 11
        plate(b, x, 8, s * 14, 6, h * .5, 3); plate(b, x, 8 + h * .5, s * 14, 3.6, h * .32, 3); lit(b, x, 8 + h * .82, s * 14, 2, h * .24, 2)
    plate(b, s * 14, 8, 0, 3, 8, 6); plate(b, s * 14, 16, 0, 3, 5, 3.6); lit(b, s * 14, 21, 0, 2, 3, 2)
finish(sys.argv[1], 'magic_kit_draft', 512)
import numpy as np
sys.path.insert(0, __import__('os').path.dirname(__import__('os').path.abspath(__file__))); from sheet import Sheet, metal
def silk(u, e, R):
    q = e + .10 * np.sin(u * 5 + 1) + .04 * np.sin(u * 11); o = np.zeros(e.shape + (3,)); o[:] = R[2]
    for lo, k in ((-.6, 3), (.05, 4), (.62, 5)): o[q > lo] = R[k]
    o[np.abs(q + .2) < .07] = R[1]; o[np.abs(q - .42) < .05] = R[5]; o[np.abs(u) > .88] = R[1]; return o
s = Sheet(sys.argv[1] + '/magic_kit_draft.png')
s.env(0, silk, '1A0840 34147A 541FB0 7A3CE0 A868F8 D0A8FF'); s.env(1, silk, '5A24B0 8244E0 A870FA C8A0FF E4CCFF FFFFFF'); s.env(2, silk, '701060 A82090 E040BC F878D8 FFB0EC FFE4F8'); s.env(3, silk, 'C8B0F0 DCC8FA ECDEFF F8F0FF FFFFFF FFFFFF')
own = np.full((32, 32, 4), 255.); own[..., :3] = (170, 170, 170); own[2:30, 2:30, :3] = (236, 236, 236); own[5:27, 5:27, :3] = (255, 255, 255); own[13:19, 13:19, :3] = (214, 214, 214)
s.tiles(own); s.smear('541FB0 7A3CE0 A868F8 E4CCFF FFFFFF'); s.save()
