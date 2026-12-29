"""Body Magic figures (own designs, blocky): giant fist, the two titan arms, a pointing hand, a leg, ground blocks, a heart, the forearm gun, a hardened plate, a ramming shoulder.
Run: bv/bin/python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
L.K = 1.3

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['flesh'] = ramp('7A3E28 9C5838 BC7650 D29066 E4AA7E F4C69A')       # skin, warm
R['ember'] = ramp('8A2408 C84A10 F07820 FFA838 FFD066 FFF0B4')       # the body's own force, running in lines
R['wrap'] = ramp('6A5C4C 94846C BCAC8E DCCEAE F2E8CC FFFCEE')       # cloth bands
R['sinew'] = ramp('36080C 5E1014 8E1C1C BC3028 DE5440 F58468')       # muscle as force
R['hard'] = ramp('2C1A12 533018 80501E AC7A2E D2A452 F4D48A')       # hardened frame: bronze-bone
R['dirt'] = ramp('2A180E 44281A 5E3A24 7A5030 956A40 B08654')
R['grass'] = ramp('1E3A14 2C541C 3E7026 528C30 6CA83E 8CC454')
R['stone'] = ramp('26242C 3A3742 514D5A 6A6572 86818E A6A2AE')
R['iron'] = ramp('140C0C 241818 382626 503838 6E5050 927070')
R['heart'] = ramp('3A0410 6E0A18 A81420 DC2A30 F85A52 FFA090')
R['crease'] = ramp('2E120C 441C12 5C2A1A 723A24 8A4C30')
R['bone'] = ramp('6A503A 8E7254 B49874 D8C098 F0DEB8 FFF4DA')
R['shine'] = ramp('FF9C90 FFC4B8 FFE4DC FFFFFF FFFFFF')

def cube(b, x, y, z, w, h, d, mat, art='chip', rot=(0, 0, 0), at=None): box(b, x, y - h / 2, z, w, h, d, mat, rot=rot, at=at, art=art)      # y = middle
def skin(b, x, y, z, w, h, d, rot=(0, 0, 0), at=None): cube(b, x, y, z, w, h, d, 'flesh', None, rot, at)
def glow(b, x, y, z, w, h, d, rot=(0, 0, 0)): cube(b, x, y, z, w, h, d, 'ember', None, rot)

# ---------------------------------------------------------------- the giant fist: knuckles to +z, the forearm behind, 0 in the palm
model('body_fist')
f = bone('fist', -1, 0, 0, 0); e = bone('arm', f, 0, 0, -7)
skin(f, 0, -.4, -1.5, 13, 10.6, 8)
for i, x in enumerate((-4.9, -1.63, 1.63, 4.9)):
    d = (i in (0, 3)) * .6
    skin(f, x, 2.6 - d, 4.4, 2.9, 4.8, 5.6); skin(f, x, -2.2, 4.6 - d, 2.85, 4.6, 4.8); skin(f, x, 3.0 - d, 7.6, 2.3, 3.0, 1.0)
    cube(f, x, 4.9 - d, 6.4, 2.3, .7, 1.9, 'wrap', 'plate'); glow(f, x, .2, 7.4 - d, 2.4, .7, .7)
for x in (-3.27, 0, 3.27): cube(f, x, .4, 4.2, .45, 8.6, 5.4, 'crease', None); cube(f, x, 5.0, .6, .45, .3, 6, 'crease', None)
skin(f, -2.0, -5.2, 6.0, 9.5, 3.0, 3.6, rot=(0, 0, 4)); skin(f, -7.2, -2.6, 2.2, 3.2, 4.0, 7.4, rot=(0, 16, 0)); cube(f, -2, -3.6, 6.4, 9, .45, 3.2, 'crease', None, rot=(0, 0, 4))      # the thumb over the front
cube(f, 0, -.4, -6.8, 11.4, 10, 3.2, 'wrap', 'bands'); cube(f, 0, -.4, -6.8, 12.2, 2.4, 3.6, 'sinew', None)
skin(e, 0, -.4, -11.5, 10, 9, 6.4); cube(e, 0, -.4, -15.6, 10.8, 9.8, 2.2, 'wrap', 'bands')
skin(e, 0, -.4, -18.4, 8.4, 7.6, 3.6)
for a in (-1, 1):
    glow(f, a * 6.6, 1.2, -1.5, .5, .9, 7, rot=(18 * a, 0, 0)); glow(e, a * 5.15, -.4, -11.5, .5, .8, 6.2, rot=(-24, 0, 0)); glow(f, a * 3.3, 5.0, -2.5, .8, .5, 5.4)

# ---------------------------------------------------------------- titan arms: two giant arms from the shoulders, 0 between them; each joint bends
model('body_arms')
root = bone('root', -1, 0, 0, 0)
for s, n in ((1, 'R'), (-1, 'L')):
    arm = bone('arm' + n, root, s * 7, 0, 0); fore = bone('fore' + n, arm, s * 23, -3, 0)
    skin(arm, s * 8.5, .4, 0, 7, 8.4, 9); cube(arm, s * 8.6, 4.6, 0, 8, 2.6, 10, 'hard', 'plate', rot=(0, 0, s * -10))      # the shoulder
    skin(arm, s * 16.4, -1.2, 0, 11, 6.4, 7, rot=(0, 0, s * -9)); skin(arm, s * 15.8, 2.6, 0, 8, 5, 7.8, rot=(0, 0, s * -9)); skin(arm, s * 15.4, 5.6, 0, 5, 2.4, 6, rot=(0, 0, s * -9))      # the arm and its swollen top
    cube(arm, s * 12, .2, 0, 1.6, 9, 9.4, 'wrap', 'bands', rot=(0, 0, s * -9)); glow(arm, s * 16.4, -.6, 3.75, 9, .8, .5, rot=(0, 0, s * -20)); glow(arm, s * 16.4, -.6, -3.75, 9, .8, .5, rot=(0, 0, s * 4))
    cube(fore, s * 23, -2.8, 0, 7.4, 6, 7.4, 'crease', None)
    skin(fore, s * 23, 3.0, 0, 7.4, 7.6, 7.4); skin(fore, s * 23.6, 3.6, 0, 8.6, 4.6, 8.2); cube(fore, s * 23, 8.0, 0, 7.6, 3.0, 7.6, 'wrap', 'bands')
    skin(fore, s * 23, 13.4, 0, 11, 8, 10)
    for i in range(4): skin(fore, s * 23 - s * 4.1 + s * i * 2.75, 18.4, 1.4, 2.4, 3.0, 6.4); cube(fore, s * 23 - s * 4.1 + s * i * 2.75, 18.4, 4.75, 1.9, .5, .4, 'crease', None)
    for x in (-2.75, 0, 2.75): cube(fore, s * 23 + x, 18.3, 1.4, .4, 2.8, 6.6, 'crease', None)
    skin(fore, s * 16.8, 13.4, 1.6, 2.8, 6, 4.4)
    for z in (-3.9, 3.9): glow(fore, s * 23, 3.2, z, .9, 7, .5); glow(fore, s * 23, 13.4, z * 1.3, 7, .8, .5)

# ---------------------------------------------------------------- a pointing hand: the finger to +z, its tip at z 20
model('body_point')
h = bone('hand', -1, 0, 0, 0)
skin(h, 0, -.6, -2, 10, 7.6, 8)
skin(h, -3.2, 1.6, 4.4, 3.2, 3.4, 5.6); skin(h, -3.2, 1.6, 10.6, 3.0, 3.2, 7); skin(h, -3.2, 1.6, 16.8, 2.8, 3.0, 5.6); cube(h, -3.2, 3.2, 17.6, 1.8, .5, 3, 'wrap', 'plate'); glow(h, -3.2, 1.6, 20, 1.4, 1.5, 1.0)
for i, x in enumerate((0, 3.2)): skin(h, x + .2, 1.2 - i * .5, 3.4, 3.0, 3.4, 4); skin(h, x + .2, -1.6 - i * .5, 3.6, 3.0, 3.0, 3.6)
skin(h, -4.4, -4, 2.4, 3.2, 3.0, 7, rot=(0, 24, 0))
cube(h, 0, -.6, -7.4, 9.4, 7.6, 3, 'wrap', 'bands'); skin(h, 0, -.6, -11.6, 8, 6.6, 5.6); cube(h, 0, -.6, -15.2, 8.8, 7.4, 1.8, 'sinew', None)
for a in (-1, 1): glow(h, a * 5.1, 0, -2, .5, .8, 7.4); glow(h, a * 4.1, -.6, -11.6, .5, .8, 5)

# ---------------------------------------------------------------- the great leg: sole at 0, toes to +z
model('body_leg')
g = bone('leg', -1, 0, 0, 0)
cube(g, 0, 1.0, 2.2, 10.8, 2.4, 15, 'iron', 'plate'); cube(g, 0, 4.4, 3.4, 10, 4.6, 11.4, 'wrap', 'bands'); skin(g, 0, 3.6, 10, 9.2, 3.0, 2.4)
for i in range(3): skin(g, -3.1 + i * 3.1, 3.2, 11.4, 2.7, 2.4, 1.4)
cube(g, 0, 10.4, 0, 9.2, 8, 9.2, 'wrap', 'bands'); cube(g, 0, 15.2, 0, 10.4, 2.4, 10.4, 'sinew', None); skin(g, 0, 21, 0, 9.6, 10, 9.6); skin(g, 0, 20.6, -4.6, 7, 8, 3)
cube(g, 0, 28, 0, 10.8, 5, 10.8, 'hard', 'plate')
for a in (-1, 1): glow(g, a * 5.0, 21, 0, .5, 9, 1.0, rot=(20 * a, 0, 0)); glow(g, a * 2.6, 21, 4.95, .8, 9, .5, rot=(0, 0, 10 * a)); glow(g, a * 5.55, 1.2, 2, .4, .8, 13)

# ---------------------------------------------------------------- ground blocks: one joint each, all round 0 so a block can be thrown alone
model('body_rubble')
g = bone('grass', -1, 0, 0, 0); s = bone('stone', -1, 0, 0, 0); d = bone('slab', -1, 0, 0, 0)
cube(g, 0, -.8, 0, 8, 6.4, 8, 'dirt', art='dirt'); cube(g, 0, 3.2, 0, 8.4, 1.8, 8.4, 'grass', art='dirt')
for x, z in ((-2.6, 4), (1.8, 4), (4, -1), (-4, 1.2), (0, -4)): cube(g, x, 1.6, z, 1.6, 2, 1.6 if abs(x) < 4 else 2, 'grass', art='dirt')
cube(s, 0, 0, 0, 8, 8, 8, 'stone'); cube(s, 2, 3, 2, 4.4, 3.2, 4.4, 'stone'); cube(s, -3, -2, -1.6, 3, 4, 5, 'stone')
cube(d, 0, -1.2, 0, 9, 3.6, 13, 'stone'); cube(d, 0, 1.4, 0, 9.4, 1.8, 13.4, 'grass', art='dirt'); cube(d, 1, -3.4, 1, 6, 2, 8, 'dirt', art='dirt')

# ---------------------------------------------------------------- a heart of cubes, 0 in its middle, the face to +z
model('body_heart')
h = bone('heart', -1, 0, 0, 0)
ROWS = ('.XX...XX.', 'XXXX.XXXX', 'XXXXXXXXX', 'XXXXXXXXX', '.XXXXXXX.', '..XXXXX..', '...XXX...', '....X....')
for j, row in enumerate(ROWS):
    xs = [i for i, c in enumerate(row) if c == 'X']; runs = []
    for i in xs:
        if runs and runs[-1][1] == i - 1: runs[-1][1] = i
        else: runs.append([i, i])
    for a, b in runs:
        cube(h, ((a + b) / 2 - 4) * 2.4, (3.5 - j) * 2.4, 0, (b - a + 1) * 2.4, 2.4, 5.2, 'heart', None)
        if b - a >= 2: cube(h, ((a + b) / 2 - 4) * 2.4, (3.5 - j) * 2.4, 0, (b - a - 1) * 2.4, 2.4, 7.6, 'heart', None)
for a in (-1, 1): cube(h, -5.2, 6.0, a * 4.0, 2.4, 2.4, .6, 'shine', None); cube(h, -7.0, 3.8, a * 4.0, 1.4, 1.6, .6, 'shine', None)

# ---------------------------------------------------------------- the forearm restructured into a gun: along +z, the elbow at 0, the mouth at z 30
model('body_barrel')
a_ = bone('arm', -1, 0, 0, 0); r = bone('ring', a_, 0, 0, 14); r2 = bone('ring2', a_, 0, 0, 23)
skin(a_, 0, 0, 3, 7.4, 8.8, 7); skin(a_, 0, 0, 3.4, 8.8, 7.0, 6.4); skin(a_, 0, 0, -1.2, 5.6, 5.6, 2); cube(a_, 0, 0, 7.6, 10, 9.6, 2.4, 'wrap', 'bands')
skin(a_, 0, 0, 12, 7.6, 7.6, 7); cube(a_, 0, 0, 18.5, 6.4, 6.4, 8, 'iron', 'plate'); cube(a_, 0, 0, 25, 5.4, 5.4, 6, 'hard', 'bands')
for x, y in ((0, 3.6), (0, -3.6), (3.6, 0), (-3.6, 0)):
    cube(a_, x, y, 18, 2.2, 2.2, 18, 'sinew', None, rot=(0, 0, 0)); cube(a_, x * 1.05, y * 1.05, 29, 2.0, 2.0, 3.4, 'iron', 'plate')
cube(a_, 0, 0, 28.6, 5.0, 5.0, 2, 'iron', 'plate'); glow(a_, 0, 0, 29.9, 2.6, 2.6, .6)
for b, z, s_ in ((r, 14, 11.6), (r2, 23, 9.6)):
    for k in (-1, 1): cube(b, 0, k * s_ / 2, z, s_ + 1.4, 1.4, 2.2, 'hard', 'plate'); cube(b, k * s_ / 2, 0, z, 1.4, s_ - 1.4, 2.2, 'hard', 'plate'); glow(b, 0, k * (s_ / 2 + .8), z, 1.6, .4, 2.6)

# ---------------------------------------------------------------- a slab of hardened frame: its face to +z, 0 in the middle
model('body_plate')
p = bone('plate', -1, 0, 0, 0)
cube(p, 0, 0, -.4, 8.6, 14, 2.0, 'crease', None)
for y, w, d in ((5.6, 9.4, 2.4), (2.2, 11.4, 3.0), (-1.2, 10.6, 3.0), (-4.6, 8.6, 2.6)):      # ribs of packed bone, one under another
    cube(p, 0, y, .6, w * .5, 2.8, d, 'bone', 'plate')
    for a in (-1, 1): cube(p, a * w * .42, y - .5, .0, w * .44, 2.6, d * .8, 'bone', 'plate', rot=(0, a * 24, a * -14))
cube(p, 0, .4, 2.2, 1.8, 13, 1.2, 'sinew', None); glow(p, 0, .4, 2.95, .7, 12, .4)
cube(p, 0, 8.4, -.4, 6, 2.2, 2.2, 'bone', 'plate', rot=(-20, 0, 0)); cube(p, 0, -8.0, -.4, 5, 2.2, 2.2, 'bone', 'plate', rot=(20, 0, 0))

# ---------------------------------------------------------------- a ramming shoulder: the point of the shoulder to +z, the arm folded across, 0 in the middle
model('body_ram')
m_ = bone('ram', -1, 0, 0, 0)
for y, w, d, h, t in ((8.6, 8, 8, 3, 0), (5.8, 13, 13, 3.4, 0), (2.4, 16, 15, 3.8, 0)):      # the guard: three stepped plates, a dome over the point of the shoulder
    cube(m_, 0, y, 1, w, h, d, 'hard', 'plate'); cube(m_, 0, y - h / 2, 1, w + .8, .9, d + .8, 'iron', 'plate')
for x in (-4.5, 0, 4.5): cube(m_, x, 2.6, 9.4, 2.6, 2.6, 2.6, 'bone', 'plate', rot=(0, 0, 45)); cube(m_, x, 2.6, 11.0, 1.4, 1.4, 1.4, 'bone', 'plate', rot=(0, 0, 45))
skin(m_, 1.6, -4.6, 1.6, 9.6, 10.4, 9.6, rot=(-24, 0, 0)); cube(m_, 1.6, -6.4, 2.6, 10.6, 2.6, 10.6, 'wrap', 'bands', rot=(-24, 0, 0))
skin(m_, -1.6, -11.6, 6.4, 7.8, 7.4, 13, rot=(0, -24, 0)); skin(m_, -6, -11.4, 13.0, 8.4, 7.8, 6.4, rot=(0, -24, 0)); cube(m_, -3.6, -11.5, 9.4, 9, 8.4, 2.4, 'wrap', 'bands', rot=(0, -24, 0))
skin(m_, -7.4, -1.6, -1, 7, 12, 10); cube(m_, -7.4, -8.6, -1, 8, 2.4, 11, 'sinew', None)
for y in (-2, 2): glow(m_, 8.3, y, 2, .5, .9, 11); glow(m_, 0, y, 8.75, 12, .9, .5)

finish(sys.argv[1], 'magic_kit_draft', 512)
import numpy as np
sys.path.insert(0, __import__('os').path.dirname(__import__('os').path.abspath(__file__))); from sheet import Sheet, metal
def silk(u, e, R):
    q = e + .10 * np.sin(u * 5 + 1) + .04 * np.sin(u * 11); o = np.zeros(e.shape + (3,)); o[:] = R[2]
    for lo, k in ((-.6, 3), (.05, 4), (.62, 5)): o[q > lo] = R[k]
    o[np.abs(q + .2) < .07] = R[1]; o[np.abs(q - .42) < .05] = R[5]; o[np.abs(u) > .88] = R[1]; return o
s = Sheet(sys.argv[1] + '/magic_kit_draft.png')
s.env(0, silk, '2A0608 5E1014 8E1C1C BC3028 DE5440 F89478'); s.env(1, metal, '2A0608 5E1014 8E1C1C BC3028 F58468 FFD0C0'); s.env(2, silk, '6A1C08 C84A10 F07820 FFA838 FFD066 FFF4C8'); s.env(3, metal, '5A5248 8C8478 C4BCB0 E4DED2 F8F4EC FFFFFF')
own = np.full((32, 32, 4), 255.); own[..., :3] = (168, 122, 46); own[2:30, 2:30, :3] = (210, 164, 82); own[4:28, 4:28, :3] = (172, 122, 46); own[6:8, 6:26, :3] = (244, 212, 138)
s.tiles(own); s.smear('5E1014 BC3028 F07820 FFD066 FFF4C8'); s.save()
