"""Eye Magic props: the tall gaze mirrors of Reflect Iris. Blocky, own design.
Run: bv/bin/python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['rose'] = ramp('4A1430 7E2A50 B8507A E08AA4 FFC8D4 FFF0F2')
R['plumd'] = ramp('12040E 24081E 3A1232 5A2050 80347A')
R['glass'] = ramp('6A5C8C 8E86BC B4B4E0 D8DCF8 F4F6FF')
R['gold'] = ramp('5A3404 9A640A D49A18 FAC838 FFEA84 FFFBD0')

model('eye_mirror'); b = bone('body', -1, 0, 0, 0)
box(b, 0, 2, -.6, 14, 28, 1.2, 'glass', art='wall')                       # the glass
for s in (1, -1):
    box(b, s * 8, 1, 0, 2.6, 30, 3, 'rose', art='bands')                  # the two posts
    box(b, s * 8, 31, 0, 3.6, 3, 4, 'gold', art='plate'); box(b, s * 8, -1.5, 0, 3.6, 2.6, 4, 'gold', art='plate')
    box(b, s * 8, 14, .4, 3.4, 4, 3.6, 'plumd', art='plate'); box(b, s * 8, 15, 2.4, 1.6, 2, .8, 'gold', art='gem')
    box(b, s * 5.4, 30.5, 0, 5.6, 2.4, 2.4, 'gold', art='plate', rot=(0, 0, -s * 24))
    box(b, s * 5.4, -.4, 0, 5.6, 2.2, 2.4, 'gold', art='plate', rot=(0, 0, s * 24))
box(b, 0, 30, 0, 14, 2.4, 3, 'rose', art='bands'); box(b, 0, .2, 0, 14, 2.4, 3, 'rose', art='bands')
box(b, 0, 32.4, 0, 7, 4, 2.6, 'plumd', art='plate'); box(b, 0, 33.4, 1.2, 4.4, 2, .8, 'light'); box(b, 0, 33.6, 1.7, 1.2, 1.6, .5, 'plumd')
box(b, 0, 36.4, 0, 2.2, 2.2, 2, 'gold', rot=(0, 0, 45), art='plate')
box(b, 0, -3.4, 0, 3, 3, 2.4, 'gold', rot=(0, 0, 45), art='plate')

# ---- the eyes: every part is centred on z=0 and sticks out both ways, so an eye reads from behind too
R['scl'] = ramp('8C7A88 B8A8B4 DCCFD8 F4ECF0 FFFFFF'); R['ink'] = ramp('08020A 14061A 220C28 301236')
W = [(-14, 2.6), (-11, 6.6), (-8, 9.6), (-4.8, 11.4), (-1.6, 12.4), (1.6, 12.4), (4.8, 11.4), (8, 9.6), (11, 6.6), (14, 2.6)]   # the almond: (x, height of the white)
def whites(b):
    for x, h in W: box(b, x, 0, 0, 3.2, h, 1.0, 'scl', art='plate')
def arch(b, up, thick, mat):
    pts = [(-17, 0), (-13, 3.2), (-8.5, 5.6), (-3, 6.8), (3, 6.8), (8.5, 5.6), (13, 3.2), (17, 0)]
    for (x0, y0), (x1, y1) in zip(pts, pts[1:]):
        dx, dy = x1 - x0, (y1 - y0) * up
        box(b, (x0 + x1) / 2, (y0 + y1) / 2 * up, 0, (dx * dx + dy * dy) ** .5 + .8, thick, 2.6, mat, rot=(0, 0, math.degrees(math.atan2(dy, dx))), art='plate')
def lashes(b):
    for x, y, a, l in ((-10, 8.0, 30, 4), (-4, 10.0, 12, 5), (4, 10.0, -12, 5), (10, 8.0, -30, 4)):
        box(b, x, y + l / 2 - 1, 0, 1.4, l, 1.4, 'gold', rot=(0, 0, a), art='plate')
    box(b, -18.6, 0, 0, 4, 1.6, 1.6, 'gold', art='plate'); box(b, 18.6, 0, 0, 4, 1.6, 1.6, 'gold', art='plate')
def iris(b, r):
    for i in range(12):
        a = math.radians(i * 30 + 15)
        box(b, math.cos(a) * r * .86, math.sin(a) * r * .86, 0, r * .56, r * .3, 2.2, 'gold', rot=(0, 0, i * 30 + 105), art='plate')
    box(b, 0, 0, 0, r * 1.55, r * 1.0, 1.9, 'rose', art='gem'); box(b, 0, 0, 0, r * 1.0, r * 1.55, 2.0, 'rose', art='gem')
    box(b, 0, 0, 0, r * .42, r * 1.02, 3.0, 'ink', art='plate'); box(b, r * .34, r * .36, 0, r * .26, r * .26, 3.4, 'light')
model('eye_white'); b = bone('body', -1, 0, 0, 0); whites(b)
model('eye_up'); b = bone('body', -1, 0, 0, 0); arch(b, 1, 2.2, 'gold'); lashes(b)
model('eye_low'); b = bone('body', -1, 0, 0, 0); arch(b, -1, 1.6, 'rose')
model('eye_iris'); b = bone('body', -1, 0, 0, 0); iris(b, 7.0)
model('eye_shut'); b = bone('body', -1, 0, 0, 0); arch(b, -.45, 2.0, 'gold')
for x, a in ((-9, -24), (-3, -8), (3, 8), (9, 24)): box(b, x, -5, 0, 1.4, 4.4, 1.4, 'gold', rot=(0, 0, a), art='plate')
model('eye_mini'); b = bone('body', -1, 0, 0, 0)
for x, h in ((-7.5, 6.4), (-2.6, 10.6), (2.6, 10.6), (7.5, 6.4)): box(b, x, 0, 0, 5.1, h, 1.0, 'scl', art='plate')
for up, mat in ((1, 'gold'), (-1, 'rose')):
    pts = [(-13.5, 0), (-6, 6.0), (6, 6.0), (13.5, 0)]
    for (x0, y0), (x1, y1) in zip(pts, pts[1:]):
        dx, dy = x1 - x0, (y1 - y0) * up
        box(b, (x0 + x1) / 2, (y0 + y1) / 2 * up, 0, (dx * dx + dy * dy) ** .5 + 1, 2.2, 2.4, mat, rot=(0, 0, math.degrees(math.atan2(dy, dx))), art='plate')
box(b, 0, 0, 0, 8.4, 9.4, 1.8, 'rose', art='gem'); box(b, 0, 0, 0, 2.8, 8, 2.6, 'ink', art='plate')

finish(sys.argv[1], 'magic_kit_draft', 512)
from PIL import Image
im = np.array(Image.open(sys.argv[1] + '/magic_kit_draft.png').convert('RGBA')); assert not im[448:].any()
g = np.random.default_rng(3); y, x = np.mgrid[0:32, 0:32].astype(float)
def put(u, pal, v):
    p = ramp(pal); o = np.zeros((32, 32, 4), np.uint8); o[..., :3] = p[np.clip((v * len(p)).astype(int), 0, len(p) - 1)]; o[..., 3] = 255; im[448:480, u:u + 32] = o
v = .62 + (g.random((32, 32)) - .5) * .2 - .22 * (((x + y) % 8) < 2)
put(0, '7A4A08 B07A10 E0AA24 FFD24C FFF0A0', v)        # gold
put(32, '7E2A50 B8507A E08AA4 FFC8D4 FFF0F2', v)       # rose
put(64, '24081E 3A1232 5A2050 80347A', v)              # plum
put(96, 'FFE9A0 FFF6D0 FFFFFF', g.random((32, 32)))    # light
put(128, 'D8C8E0 ECE0F0 FFF8FF', v)                    # pale
put(192, 'FFFFFF', x * 0)
Image.fromarray(im).save(sys.argv[1] + '/magic_kit_draft.png', optimize=True)
