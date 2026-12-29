"""Air Magic's solid things (Minecraft-like): torn ground blocks, a falling feather, an arrow that the air knocks down.
Run: bv/bin/python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib; spell_lib.K = 0.8
def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['dirt'] = ramp('2A180E 44281A 5E3A24 7A5030 956A40 B08654')
R['grass'] = ramp('1E3A14 2C541C 3E7026 528C30 6CA83E 8CC454')
R['stone'] = ramp('34343A 4A4A52 63636C 7E7E86 9A9AA2 B8B8BE')
R['quill'] = ramp('7A8AA6 A2B2CC C8D4E6 E4ECF6 F6F9FF FFFFFF')
R['wood'] = ramp('2C1A0A 4A2E14 6C4620 8E6232 B08248 CCA062')
def cube(b, x, y, z, w, h, d, mat, art='dirt', rot=(0, 0, 0), at=None): box(b, x, y - h / 2, z, w, h, d, mat, rot=rot, at=at, art=art)      # y = middle

model('air_clod')
g = bone('grass', -1, 0, 0, 0); d = bone('dirt', -1, 0, 0, 0); s = bone('stone', -1, 0, 0, 0)
cube(g, 0, -.8, 0, 8, 6.4, 8, 'dirt'); cube(g, 0, 3.2, 0, 8.3, 1.8, 8.3, 'grass')
for x, z in ((-2.6, 4), (1.8, 4), (4, -1), (-4, 1.2), (0, -4)): cube(g, x, 1.7, z, 1.5, 2, 1.5, 'grass')
cube(d, 0, 0, 0, 7, 6, 7, 'dirt'); cube(d, 2, 2.4, -1.4, 4, 3, 4, 'dirt'); cube(d, -2.6, -2.2, 1.8, 3.6, 3, 3.6, 'dirt')
cube(s, 0, 0, 0, 7, 7, 7, 'stone', art='chip'); cube(s, 2.4, 2.6, 1.8, 4, 3.4, 4, 'stone', art='chip'); cube(s, -2.6, -2, -1.6, 3, 4, 4.4, 'stone', art='chip')

# a feather as the game draws one: steps of white round a dark quill, lying in x-y, its tip up
model('air_feather')
f = bone('feather', -1, 0, 0, 0)
for k, (w, x) in enumerate(((2, .4), (4, .2), (6, 0), (7, -.1), (7, .1), (6, .4), (5, .8), (3, 1.3), (1.4, 1.9))):
    cube(f, x, -7 + k * 1.8, 0, w, 1.9, .8, 'quill', art=None)
cube(f, .1, -1, .5, .7, 16, .5, 'wood', art=None); cube(f, -.3, -9.6, .2, .8, 3.4, .7, 'wood', art=None)

# an arrow: the point towards +z
model('air_arrow')
a = bone('arrow', -1, 0, 0, 0)
cube(a, 0, 0, 0, 1, 1, 14, 'wood', art=None)
cube(a, 0, 0, 7.6, 2.4, 1, 1.6, 'stone', art='chip'); cube(a, 0, 0, 8.8, 1.2, 1, 1.4, 'stone', art='chip'); cube(a, 0, 0, 7.6, 1, 2.4, 1.6, 'stone', art='chip')
for z, w in ((-4.6, 2.6), (-6, 3.8), (-7.4, 3.8)):
    cube(a, 0, 0, z, w, .5, 1.5, 'quill', art=None); cube(a, 0, 0, z, .5, w, 1.5, 'quill', art=None)
finish(sys.argv[1], 'magic_kit_draft', 512)
import numpy as np
sys.path.insert(0, __import__('os').path.dirname(__import__('os').path.abspath(__file__))); from sheet import Sheet, metal
def silk(u, e, R):
    q = e + .10 * np.sin(u * 5 + 1) + .04 * np.sin(u * 11); o = np.zeros(e.shape + (3,)); o[:] = R[2]
    for lo, k in ((-.6, 3), (.05, 4), (.62, 5)): o[q > lo] = R[k]
    o[np.abs(q + .2) < .07] = R[1]; o[np.abs(q - .42) < .05] = R[5]; o[np.abs(u) > .88] = R[1]; return o
s = Sheet(sys.argv[1] + '/magic_kit_draft.png')
s.env(0, silk, '5A7896 7E9CB8 A8C4DA CCE0EE E8F4FA FFFFFF'); s.env(1, silk, '9AB8D0 BCD4E6 D8EAF4 ECF6FC FFFFFF FFFFFF'); s.env(2, silk, '2E7A80 4AA0A4 76C4C4 A8E0DC D4F4EE FFFFFF'); s.env(3, silk, '6A543A 8A7050 A89068 C6B088 E0CEAA F4E8CC')
own = np.full((32, 32, 4), 255.); own[..., :3] = (170, 170, 170); own[2:30, 2:30, :3] = (236, 236, 236); own[5:27, 5:27, :3] = (255, 255, 255); own[13:19, 13:19, :3] = (214, 214, 214)
s.tiles(own); s.smear('7E9CB8 A8C4DA CCE0EE E8F4FA FFFFFF'); s.save()
