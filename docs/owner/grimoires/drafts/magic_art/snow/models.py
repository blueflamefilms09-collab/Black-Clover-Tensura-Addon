"""Snow Magic figures (own designs, blocky): a voxel snowball, a packed snow block, a snowy pine, a little snow friend, a tiny cottage.
Run: bv/bin/python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *

import spell_lib as L
_paint = L.paint
def soft(f, light):
    """snow: the baked light picks the shade, a few speckles, a lit upper edge and a blue foot"""
    if f['mat'] != 'snow': return _paint(f, light)
    h, w = light.shape; g = L.seed(f['id'], 'snow'); y, x = np.mgrid[0:h, 0:w]; a = np.kron(g.random((h // 2 + 1, w // 2 + 1)), np.ones((2, 2)))[:h, :w]
    v = {'top': .97, 'bottom': .42, 'front': .76, 'back': .66}.get(f['side'], .71) + .10 * (light - .5) + .13 * (a > .90) - .12 * (a < .08) + .12 * (y < 1) * (f['side'] != 'top') - .16 * (y >= h - 1) * (f['side'] not in ('top', 'bottom'))
    ramp_ = R['snow']; return ramp_[(np.clip(v, 0, .999) * len(ramp_)).astype(int)].copy()
L.paint = soft

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['snow'] = ramp('5E7EB6 7E9CCE A2BEE4 C6DAF2 E4F0FC FFFFFF')
R['pine'] = ramp('061E1C 0E352C 17503C 246B4A 3A8A5C 62AC78')
R['wood'] = ramp('2A1608 4A2A10 6E4018 945A24 B87A36 D89C52')
R['coal'] = ramp('06060A 0E0E16 1A1A26 2A2A3A 44445A')
R['carrot'] = ramp('6A2804 A84408 E0660E FF8E22 FFB450')
R['warm'] = ramp('C86A10 F49A20 FFC640 FFE680 FFF6C8')
R['red'] = ramp('3A0410 68081C 9C1028 D02436 F25A54')

def cube(b, x, y, z, w, h, d, mat, art=None, rot=(0, 0, 0), at=None): box(b, x, y - h / 2, z, w, h, d, mat, rot=rot, at=at, art=art)      # y = middle
def stand(b, x, y, z, w, h, d, mat, art=None, rot=(0, 0, 0), at=None): box(b, x, y, z, w, h, d, mat, rot=rot, at=at, art=art)          # y = foot

# ---------------------------------------------------------------- a packed snowball: a voxel sphere, 16 across, its middle at 0
model('snow_ball')
b = bone('ball', -1, 0, 0, 0)
cube(b, 0, 0, 0, 12, 12, 12, 'snow')
for a in (-1, 1):
    cube(b, a * 7, 0, 0, 2, 8, 8, 'snow'); cube(b, 0, a * 7, 0, 8, 2, 8, 'snow'); cube(b, 0, 0, a * 7, 8, 8, 2, 'snow')
cube(b, 3, 7.4, 3, 4, 2, 4, 'snow'); cube(b, -7.4, -2, 3, 2, 4, 4, 'snow'); cube(b, 2, -3, -7.4, 4, 4, 2, 'snow')

# ---------------------------------------------------------------- a block of packed snow with a crust and two clods, 16 across, its middle at 0
model('snow_block')
b = bone('block', -1, 0, 0, 0)
cube(b, 0, 0, 0, 16, 14, 16, 'snow'); cube(b, 0, 7.6, 0, 17, 3, 17, 'snow'); cube(b, 4, 10, -3, 6, 3, 6, 'snow'); cube(b, -5, -6, 6, 7, 4, 7, 'snow')

# ---------------------------------------------------------------- a small pine under snow, foot at 0, about 40 high
model('snow_pine')
b = bone('pine', -1, 0, 0, 0)
stand(b, 0, 0, 0, 5, 9, 5, 'wood', art='bands')
for y, w in ((7, 22), (16, 17), (25, 12)):
    stand(b, 0, y, 0, w, 5, w, 'pine', art='chip'); stand(b, 0, y + 5, 0, w - 3, 2.4, w - 3, 'snow'); stand(b, 0, y + 7.4, 0, w - 9, 2, w - 9, 'pine', art='chip')
    for a in (-1, 1): stand(b, a * (w / 2 - 2), y - 1.6, a * 2, 3, 2, 5, 'pine', art='chip'); stand(b, -a * 2, y - 1.6, a * (w / 2 - 2), 5, 2, 3, 'pine', art='chip')
stand(b, 0, 34, 0, 6, 4, 6, 'snow'); stand(b, 0, 38, 0, 2.6, 4, 2.6, 'snow')

# ---------------------------------------------------------------- a little snow friend, foot at 0, front +z; head and arms on joints
model('snow_friend')
body = bone('body', -1, 0, 0, 0); head = bone('head', body, 0, 20, 0); arml = bone('arml', body, 7, 16, 0); armr = bone('armr', body, -7, 16, 0)
stand(body, 0, 0, 0, 16, 11, 16, 'snow'); stand(body, 0, 11, 0, 13, 9, 13, 'snow')
for y in (5, 13.5, 17): cube(body, 0, y, 8.2 if y < 11 else 6.8, 2, 2, 1, 'coal', art=None)
stand(head, 0, 20, 0, 11, 10, 11, 'snow'); stand(body, 0, 19, 0, 13.4, 2.6, 13.4, 'red', art='plate'); cube(body, 4, 16.6, 7.2, 3, 6, 1, 'red', art='plate')
for a in (-1, 1): cube(head, a * 2.6, 26.4, 5.8, 2, 2, .8, 'coal', art=None)
cube(head, 0, 24, 8, 2, 2, 6, 'carrot', art=None)
for k in range(-2, 3): cube(head, k * 1.7, 21.8 + abs(k) * .5, 5.8, 1, 1, .8, 'coal', art=None)
stand(head, 0, 30, 0, 9, 1.6, 9, 'coal', art='plate'); stand(head, 0, 31.6, 0, 6.4, 6, 6.4, 'coal', art='plate'); stand(head, 0, 32, 0, 6.8, 1.6, 6.8, 'red', art='plate')
for a, br in ((1, arml), (-1, armr)):
    cube(br, a * 11.6, 18, 0, 11, 1.6, 1.6, 'wood', art='bands', rot=(0, 0, a * 28)); cube(br, a * 16, 21.8, 0, 1.2, 5, 1.2, 'wood', art=None, rot=(0, 0, -a * 8)); cube(br, a * 17, 20.4, 0, 4, 1.2, 1.2, 'wood', art=None, rot=(0, 0, a * 10))

# ---------------------------------------------------------------- a tiny cottage under a thick roof of snow, foot at 0, door to +z
model('snow_house')
b = bone('house', -1, 0, 0, 0)
stand(b, 0, 0, 0, 26, 16, 22, 'wood', art='bands')
for x in (-13, 13):
    for z in (-11, 11): stand(b, x, 0, z, 3, 17, 3, 'wood', art='plate')
stand(b, 0, 16, 0, 31, 4, 28, 'snow'); stand(b, 0, 20, 0, 31, 4, 20, 'snow'); stand(b, 0, 24, 0, 31, 4, 12, 'snow'); stand(b, 0, 28, 0, 31, 3, 5, 'snow')
stand(b, 8, 26, -5, 6, 10, 6, 'red', art='tiles'); stand(b, 8, 36, -5, 7.4, 2, 7.4, 'snow')
cube(b, -6, 6, 11.3, 7, 12, .8, 'coal', art='plate'); cube(b, 6, 8.6, 11.3, 8, 7, .8, 'warm', art=None); cube(b, 6, 8.6, 11.9, .9, 7, .4, 'wood', art=None); cube(b, 6, 8.6, 11.9, 8, .9, .4, 'wood', art=None); cube(b, 6, 4.4, 11.8, 10, 1.6, 2, 'snow')
for a in (-1, 1): cube(b, a * 13.3, 8.6, 0, .8, 7, 8, 'warm', art=None); cube(b, a * 13.9, 8.6, 0, .4, .9, 8, 'wood', art=None)

finish(sys.argv[1], 'magic_kit_draft', 512)

# swatches in the bottom 64 rows: packed snow 0, shaded snow 64, ice 128, powder patch 192 (64x64), flake 256 (16x16), white spot 448
import numpy as np
from PIL import Image
out = sys.argv[1] + '/magic_kit_draft.png'; im = np.array(Image.open(out).convert('RGBA')); assert not im[448:, :, 3].any()
g = np.random.default_rng(7); y, x = np.mgrid[0:64, 0:64]
def big(n): return np.kron(g.random((64 // n + 1, 64 // n + 1)), np.ones((n, n)))[:64, :64]
def pick(cols, v): c = ramp(cols); return c[(np.clip(v, 0, .999) * len(c)).astype(int)]
a = big(8) * .5 + big(4) * .3 + big(2) * .2
im[448:, 0:64, :3] = pick('C9DCF2 DCEBF9 EDF6FD FBFEFF FFFFFF', .25 + a * .7 + .2 * (g.random((64, 64)) > .96))
a = big(8) * .5 + big(4) * .3 + big(2) * .2
im[448:, 64:128, :3] = pick('7C99C9 93B0D9 AEC8E8 C8DCF2', a)
streak = np.kron(g.random((1, 16)), np.ones((64, 4)))
im[448:, 128:192, :3] = pick('6FA8E0 93C6F0 BCE2FA E2F6FF FFFFFF', streak * .7 + big(4) * .3 + .25 * ((x + y) % 23 < 3))
im[448:, 0:192, 3] = 255
d = np.hypot(x - 31.5, y - 31.5); ang = np.arctan2(y - 31.5, x - 31.5); edge = 25 + 3 * np.sin(ang * 5) + 2 * np.sin(ang * 9 + 2) + (big(4) - .5) * 9
im[448:, 192:256, :3] = pick('C3D8F0 D9E8F8 ECF5FD FFFFFF', big(4) * .6 + big(2) * .4)
im[448:, 192:256, 3] = np.where(d < edge - 4, 255, np.where((d < edge + 3) & (big(2) > .5), 255, 0))
FL = ["...X...", ".X.X.X.", "..XXX..", "XXXXXXX", "..XXX..", ".X.X.X.", "...X..."]
for j, row in enumerate(FL):
    for i, ch in enumerate(row):
        if ch == 'X': im[448 + j * 2 + 1:450 + j * 2 + 1, 256 + i * 2 + 1:258 + i * 2 + 1] = (255, 255, 255, 255)
im[448:464, 448:464] = 255
Image.fromarray(im).save(out, optimize=True)
