"""Tree Magic figures: oak blocks, pale heartwood, acorns, a splinter shaft, a root lance, a thorn sapling, a bark shield, a heartwood fist and a branch. Own designs.
Run: bv/bin/python -W ignore models.py out     (writes <model>.txt and magic_kit_draft.png, with flat swatches in its bottom 64 rows for the shapes drawn in Java)"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
from PIL import Image

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['bark'] = ramp('191008 2A1C0C 3F2B12 57401B 6F5B2A 8A733E')      # dark oak
R['heart'] = ramp('7A5428 A37A40 C49C5A DEBB78 F0D89C FFF0C4')     # stripped pale wood
R['leaf'] = ramp('102A06 1C4410 2B6018 3F8022 5CA02E 86C244')
R['hide'] = ramp('22140A 38230F 533617 6E4B21 8A622D A67C3C C29850')
R['nut'] = ramp('4E2A0A 74440F A0661C C4872E E2AA4A F8D27A')
R['cap'] = ramp('22140A 39240F 533819 6F5026 8E6C37 AC8A50')
R['amber'] = ramp('A04800 D87400 FFA018 FFC440 FFE27A FFF6C8')

_paint = L.paint
def mine(f, light):
    m = f['mat']
    if m not in ('bark', 'heart', 'leaf', 'nut', 'cap', 'amber', 'hide'): return _paint(f, light)
    h, w = light.shape; g = seed(f['id']); y, x = np.mgrid[0:h, 0:w]; edge = np.minimum(np.minimum(x, w - 1 - x), np.minimum(y, h - 1 - y)); push = .8
    if f['art'] == 'rings':                                  # the end of a log: square rings inside a bark rim
        d = np.maximum(np.abs(x - (w - 1) / 2) * max(1, h / w), np.abs(y - (h - 1) / 2) * max(1, w / h))
        v = np.where(edge < 1, .12, .72 - .30 * ((d.astype(int) % 3) == 1)) + (g.random((h, w)) - .5) * .12; m = 'heart' if (edge >= 1).any() else m
    elif m in ('bark', 'heart'):                             # grain along the face, furrows in the bark
        a = grain(g, h, w, 9, 1.0); b = g.random((h, w)); v = (.52 if m == 'bark' else .66) + (a - .5) * (.75 if m == 'bark' else .34) + (b - .5) * .16 - (.22 if m == 'bark' else .08) * (a < .25) + .10 * (x == 0) - .10 * (x == w - 1)
    elif m == 'hide': a = grain(g, h, w, 4, 1.0); v = .56 + (a - .5) * .28 + (g.random((h, w)) - .5) * .10 + .18 * ((y == 0) | (x == 0)) - .34 * ((edge < 1) & ~((y == 0) | (x == 0))); push = .95
    elif m == 'leaf': a = g.random((h, w)); v = .52 + (a - .5) * .85 + (noise(g, h, w, 4) - .5) * .35
    elif m == 'cap': v = .50 + .26 * (((x + y) % 3 == 0) | ((x - y) % 3 == 0)) - .14 + .16 * (y < 1) - .2 * (y > h - 2) + (g.random((h, w)) - .5) * .12
    elif m == 'nut': v = .55 + .20 * np.sin(np.pi * (x + .5) / w) - .18 * (x == w - 1) + .34 * ((np.abs(x - w * .3) < .9) & (y < h * .6)) + (g.random((h, w)) - .5) * .08
    else: v = .72 + .2 * np.sin(np.pi * (x + .5) / w) + (g.random((h, w)) - .5) * .2; light = light * 0 + .55
    r = R[m]; return r[(np.clip(v + (light - .5) * push, 0, .999) * len(r)).astype(int)]
L.paint = mine
L.K = 1.0

def c(b, x, y, z, w, h, d, mat, rot=(0, 0, 0), at=None, art=None): box(b, x, y, z, w, h, d, mat, rot=rot, at=at, art=art)
def along(b, z0, length, w, mat, art=None, roll=0, x=0, y=0):
    """a piece of a shaft lying along +z, centred on (x, y)"""
    c(b, x, y - w / 2, z0 + length / 2, w, w, length, mat, rot=(0, 0, roll), art=art)
def leafpair(b, x, y, z, s, yaw):
    for k in (1, -1): c(b, x + k * s * .55 * math.cos(yaw), y, z - k * s * .55 * math.sin(yaw), s, .8, s * .7, 'leaf', rot=(0, math.degrees(yaw), k * 24))

# ---- the splinter shaft: a sharpened trunk of oak, 56 long, pale point to +z, long splinters that stand off behind it
model('tree_shaft'); b = bone('body', -1, 0, 0, 0)
along(b, -26, 22, 9, 'bark'); along(b, -6, 14, 10, 'bark', roll=45); along(b, -4, 18, 8.4, 'bark'); along(b, 13, 7, 7, 'heart'); along(b, 19, 6, 5, 'heart', roll=45); along(b, 24, 5, 3.2, 'heart'); along(b, 28, 4, 1.6, 'heart', roll=45)
for k in range(4):                                           # the broken back end
    a = k * math.pi / 2 + .5; along(b, -33 - (k % 2) * 3, 8 + (k % 2) * 3, 2.6, 'heart', x=math.cos(a) * 2.8, y=math.sin(a) * 2.8)
for k in range(4):                                           # splinters peeled back from the point, wide as a block
    a = k * math.pi / 2 + .78
    for z0, q, n in ((8, 5.0, 16), (-14, 4.6, 13)):
        ax, ay = math.cos(a), math.sin(a)
        c(b, ax * q, ay * q - 1.1, z0 - n / 2, 2.2, 2.2, n, 'heart' if z0 > 0 else 'bark', rot=(math.degrees(-ay * .36), math.degrees(ax * .36), 0), at=(ax * q, ay * q, z0))
        c(b, ax * (q + 4.6), ay * (q + 4.6) - .6, z0 - n - 1.5, 1.2, 1.2, 6, 'heart', rot=(math.degrees(-ay * .42), math.degrees(ax * .42), 0), at=(ax * (q + 4.6), ay * (q + 4.6), z0 - n))
leafpair(b, 5.4, 1, -10, 6, .6); leafpair(b, -5, -3, -20, 5.4, -.5)

model('tree_splinter'); b = bone('body', -1, 0, 0, 0)
along(b, -9, 12, 2.6, 'heart'); along(b, 3, 4, 1.7, 'heart', roll=45); along(b, 7, 3, .9, 'heart'); c(b, 1.3, -1.3, -4, 1.0, 2.6, 8, 'bark')

model('tree_chip'); b = bone('body', -1, 0, 0, 0)
c(b, 0, -.4, 0, 5, 1.6, 6.4, 'bark', rot=(0, 8, 0)); c(b, .4, -1.6, -.3, 3.8, 1.2, 4.6, 'heart', rot=(0, -10, 0))

# ---- an acorn, nose down, its cap on top; the middle of it at 0
model('tree_acorn'); b = bone('body', -1, 0, 0, 0)
c(b, 0, -8, 0, 1.6, 1.6, 1.6, 'cap'); c(b, 0, -6.6, 0, 5, 1.8, 5, 'nut'); c(b, 0, -5, 0, 8.2, 2.4, 8.2, 'nut'); c(b, 0, -2.8, 0, 9.6, 5.6, 9.6, 'nut')
c(b, 0, 2.2, 0, 11.6, 3.2, 11.6, 'cap'); c(b, 0, 5.2, 0, 9.4, 2.2, 9.4, 'cap'); c(b, 0, 7.2, 0, 5.4, 1.4, 5.4, 'cap'); c(b, .6, 8.2, 0, 1.8, 3.8, 1.8, 'bark', rot=(0, 0, -22))
model('tree_cap'); b = bone('body', -1, 0, 0, 0)
c(b, 0, -2.6, 0, 11.6, 3.2, 11.6, 'cap'); c(b, 0, .4, 0, 9.4, 2.2, 9.4, 'cap'); c(b, 0, 2.4, 0, 5.4, 1.4, 5.4, 'cap'); c(b, .6, 3.4, 0, 1.8, 3.8, 1.8, 'bark', rot=(0, 0, -22))

# ---- a winged seed: the nose to +z, a green shoot and two leaf wings behind
model('tree_seed'); b = bone('body', -1, 0, 0, 0)
along(b, 4, 3, 3.4, 'nut'); along(b, -3, 7, 6, 'nut'); along(b, -5, 2.4, 4.4, 'cap'); along(b, 7, 2, 1.6, 'cap')
c(b, 0, -.8, -9, 1.6, 1.6, 9, 'leaf'); c(b, 0, .6, -14, 1.4, 1.4, 5, 'leaf', rot=(32, 0, 0))
w = bone('wings', b, 0, 0, -5)
for k in (1, -1):
    c(w, k * 7, -.5, -9, 10, 1.0, 5.4, 'leaf', rot=(0, k * 24, k * 14), at=(k * 1.5, 0, -6)); c(w, k * 13.4, -.4, -10.4, 5, .9, 3.2, 'leaf', rot=(0, k * 30, k * 14), at=(k * 1.5, 0, -6))
    c(w, k * 7, .2, -8.4, 11, .7, .9, 'heart', rot=(0, k * 24, k * 14), at=(k * 1.5, 0, -6))

# ---- the root lance: three joints, straight up, bent in the game
model('tree_lance'); j0 = bone('j0', -1, 0, 0, 0); j1 = bone('j1', j0, 0, 16, 0); j2 = bone('j2', j1, 0, 30, 0)
c(j0, 0, -2, 0, 11, 11, 11, 'bark', rot=(0, 12, 0)); c(j0, 0, 8, 0, 9, 9, 9, 'bark', rot=(0, 34, 0))
for k in range(5):
    a = k * 1.2566; c(j0, math.cos(a) * 8, -2, math.sin(a) * 8, 8.6, 4.2, 4.2, 'bark', rot=(0, -math.degrees(a), 22), at=(math.cos(a) * 5, 1, math.sin(a) * 5))
c(j1, 0, 15, 0, 7.4, 9, 7.4, 'bark', rot=(0, 8, 0)); c(j1, 0, 23, 0, 5.8, 8, 5.8, 'bark', rot=(0, 30, 0))
c(j2, 0, 29.6, 0, 4.4, 7, 4.4, 'heart', rot=(0, 45, 0)); c(j2, 0, 36, 0, 3, 6, 3, 'heart'); c(j2, 0, 41.6, 0, 1.6, 5, 1.6, 'heart', rot=(0, 45, 0)); c(j2, 0, 46, 0, .7, 3, .7, 'heart')
for bn, y, q, k in ((j0, 6, 5, 0), (j0, 13, 4.6, 2), (j1, 19, 3.8, 4), (j1, 26, 3, 1), (j2, 33, 2.2, 3)):
    a = k * 1.3; c(bn, math.cos(a) * q, y, math.sin(a) * q, 1.5, 6, 1.5, 'heart', rot=(math.sin(a) * 58, 0, -math.cos(a) * 58), at=(math.cos(a) * q, y, math.sin(a) * q))
leafpair(j0, 6, 11, 3, 4.6, 1.0); leafpair(j1, -4.4, 24, -2, 3.8, -.8)

# ---- the sapling of thorns that a seed bursts into: a short stem and four crooked thorned arms that unfold
model('tree_sprout'); b = bone('stem', -1, 0, 0, 0)
c(b, 0, -1, 0, 6, 8, 6, 'bark', rot=(0, 20, 0)); c(b, .5, 6, 0, 4.4, 8, 4.4, 'bark', rot=(0, 45, -8), at=(0, 6, 0)); c(b, 1.6, 13, 0, 2.6, 6, 2.6, 'heart', rot=(0, 0, 12), at=(1.6, 13, 0))
for k in (1, -1): c(b, k * 5.4, 0, -k * 2, 5.6, 2.6, 7, 'nut', rot=(0, k * 30, -k * 30), at=(k * 3, 0, 0))
leafpair(b, -.6, 19, 0, 6.4, .4)
for k, (dx, dz) in enumerate(((1, 0), (0, 1), (-1, 0), (0, -1))):
    arm = bone('a%d' % k, b, dx * 2, 5, dz * 2); out = lambda q, y: (dx * q, y, dz * q)
    def stick(q0, y0, q1, y1, th, mat):
        n = math.hypot(q1 - q0, y1 - y0); lean = math.degrees(math.atan2(q1 - q0, y1 - y0)); c(arm, dx * q0, y0, dz * q0, th, n + .6, th, mat, rot=(dz * lean, 0, -dx * lean), at=(dx * q0, y0, dz * q0))
    stick(2, 5, 9, 9, 3.4, 'bark'); stick(9, 9, 13, 15, 2.6, 'bark'); stick(13, 15, 12.4, 20, 1.6, 'heart')
    stick(7, 8, 9.4, 2.6, 1.2, 'heart'); stick(10, 11, 16, 11.6, 1.2, 'heart'); stick(12, 13.6, 10, 18, 1.1, 'heart')
    if k % 2 == 0: leafpair(arm, dx * 14, 16, dz * 14, 3.6, k)

# ---- a bark shield: a slab of oak with pale edges and a growth ring of amber, leaves at its crown
model('tree_plate'); b = bone('body', -1, 0, 0, 0)
c(b, 0, -9, 0, 13, 17, 2.8, 'bark')
for k in (1, -1):
    c(b, k * 8.2, -7.6, -1.0, 4.4, 13, 2.6, 'bark', rot=(0, k * 30, 0)); c(b, k * 4.2, 7.4, -.1, 4.2, 3.4, 2.4, 'bark', rot=(0, 0, -k * 14)); c(b, k * 3.6, -11.6, -.1, 3.6, 2.8, 2.4, 'bark', rot=(0, 0, k * 16))
c(b, -1, 9.6, 0, 3, 3.4, 2.2, 'heart', rot=(0, 0, 8)); c(b, 3.6, 9.8, 0, 1.6, 2.4, 1.8, 'heart', rot=(0, 0, -12))
c(b, 0, -3.2, 1.4, 5.2, 6.0, 1, 'heart', art='rings'); c(b, 0, -1.4, 2.0, 1.8, 2.2, .8, 'amber')
leafpair(b, 4.6, 11, .4, 4.6, .2); leafpair(b, -5, 9.6, .8, 3.8, -.3)

# ---- the heartwood fist, knuckles to +z, 1 unit of arm for each pixel: the forearm reaches back to z -34
model('tree_fist'); b = bone('body', -1, 0, 0, 0)
along(b, -28, 9, 6.4, 'bark'); along(b, -21, 11, 8.4, 'bark', roll=8); along(b, -12, 8, 7.2, 'bark'); along(b, -6, 3.6, 10.6, 'heart', art='rings')
c(b, 0, -6.4, -.6, 15.4, 12, 6.4, 'hide'); c(b, 0, -5.4, -3.6, 12, 9.6, 2, 'hide')
for k in range(4):                                           # four fingers curled, gaps between them, pale knuckles standing proud on top
    x = -6.6 + k * 4.4; z = (0, 1.6, 1.2, -.6)[k]
    c(b, x, .4, 5.4 + z / 2, 3.0, 5.4, 6.4 + z, 'hide'); c(b, x, -7.4, 9.0 + z, 3.0, 8.4, 3.6, 'hide'); c(b, x, -8.4, 5.6 + z, 3.0, 3.0, 3.4, 'hide')
    c(b, x, 4.6, 7.2 + z, 3.4, 3.4, 3.6, 'heart', rot=(20, 0, 0)); c(b, x, -2.2, 10.7 + z, 2.2, 3.0, .8, 'heart', art='rings')
c(b, 9.4, -7.6, 2.6, 4.4, 5.6, 9, 'hide', rot=(0, -20, 0)); c(b, 6.0, -9.6, 11.4, 10.4, 4.0, 4.0, 'hide', rot=(0, 16, 0)); c(b, .2, -9.0, 13.0, 3.4, 2.8, 2.6, 'heart', rot=(0, 16, 0))
for k, (x, y, z, n) in enumerate(((4.4, 3.8, -14, 18), (-4.6, 3.4, -20, 14), (4.6, -4.8, -22, 16), (-4.2, -4.6, -10, 12))):
    c(b, x, y, z, 2.0, 2.0, n, 'bark', rot=(0, 0, k * 17)); c(b, x * 1.55, y * 1.5, z - n / 2 - 2, 1.2, 1.2, 6, 'heart', rot=(-y * 4, x * 4, 0))
for x, y, z, n in ((0, 3.8, -28, 8), (0, 4.4, -18, 6), (3.8, 0, -16, 7), (-4.0, -1, -26, 6), (2, 4.4, -6, 5)): c(b, x, y, z, 1.1, 1.1, n, 'amber')
leafpair(b, 4, 4, -24, 3.6, .5); leafpair(b, -5, 1, -26, 3.4, -.6); leafpair(b, 0, 5, -20, 3.2, 1.4)

# ---- an oak bough that lies along +x from 0, with a joint where it breaks
model('tree_branch'); j0 = bone('in', -1, 0, 0, 0); j1 = bone('out', j0, 24, 0, 0)
c(j0, 6, -3.4, 0, 14, 9.6, 9.6, 'bark'); c(j0, 18, -3.4, .6, 13, 8.2, 8.2, 'bark', rot=(0, -5, 3)); c(j0, 1, -5.2, 0, 4, 10.6, 10.6, 'bark', rot=(20, 0, 0)); c(j0, -1.2, -4.6, 0, 1, 9, 9, 'heart')
for x, z, a in ((11, 3, 40), (19, -3, -48)):
    c(j0, x + 4, -.8, z + (4 if a > 0 else -4), 11, 2.4, 2.4, 'bark', rot=(0, -a, 12)); c(j0, x + 9, .4, z + (9 if a > 0 else -9), 7.4, 6.4, 7.4, 'leaf', rot=(0, a, 0))
for k, (dx, dz) in enumerate(((0, 0), (1.6, -1.8), (1, 2))): c(j0, 25 + dx, -1.8 + dz, dz, 4.6 - k, 1.3, 1.3, 'heart')
c(j1, 30, -2.4, 0, 13, 7, 7, 'bark', rot=(0, 6, 4)); c(j1, 40, -2, 0, 10, 4.8, 4.8, 'bark', rot=(0, -8, 6)); c(j1, 23.4, -1.8, -1, 3.4, 1.4, 1.4, 'heart'); c(j1, 23, .4, 1.4, 4, 1.4, 1.4, 'heart')
for x, z, a in ((30, 2, 55), (36, -2, -40)): c(j1, x + 3, 0, z + (4 if a > 0 else -4), 10, 2, 2, 'bark', rot=(0, -a, 14))
for x, y, z, s in ((48, .5, 0, 12), (43, 2, 6, 8.4), (44, -2, -7, 9), (33, 1.4, 10, 8), (39, 2.4, -10, 7.4)): c(j1, x, y - s / 2, z, s, s, s, 'leaf', rot=(0, x * 7, 0))

finish(sys.argv[1], 'magic_kit_draft', 512)

# ---- the see-through of the leaves, then the flat swatches (bottom 64 rows): bark 0, pale wood 64, leaves 128, amber 192, rings 256, one leaf 320
out = sys.argv[1] + '/magic_kit_draft.png'; im = np.array(Image.open(out)); g = seed('swatch')
for f in F:
    if f['mat'] == 'leaf' and 'same' not in f:
        (a, b), (w, h) = f['uv'], f['size']
        if min(w, h) >= 3: hole = g.random((h, w)) < .16; im[b:b + h, a:a + w, 3][hole] = 0
assert not im[448:, :, 3].any(), 'no room for the swatches'
def pick(m, v): return R[m][(np.clip(v, 0, .999) * len(R[m])).astype(int)]
y, x = np.mgrid[0:64, 0:64]
a = grain(g, 64, 64, 11, 1.0); im[448:, 0:64, :3] = pick('bark', .52 + (a - .5) * .9 + (g.random((64, 64)) - .5) * .22 - .22 * (a < .25) - .25 * ((g.random((64, 64)) < .05) | (np.roll(g.random((64, 64)) < .035, 1, 1))))
a = grain(g, 64, 64, 13, 1.0); im[448:, 64:128, :3] = pick('heart', .66 + (a - .5) * .42 + (g.random((64, 64)) - .5) * .14)
im[448:, 128:192, :3] = pick('leaf', .52 + (g.random((64, 64)) - .5) * .9 + (noise(g, 64, 64, 5) - .5) * .4)
im[448:, 192:256, :3] = pick('amber', .55 + (noise(g, 64, 64, 7) - .5) * .8 + (g.random((64, 64)) - .5) * .25)
d = np.maximum(np.abs(x - 31.5), np.abs(y - 31.5)).astype(int); im[448:, 256:320, :3] = pick('heart', .74 - .34 * (d % 5 == 0) - .14 * (d % 5 == 1) + (g.random((64, 64)) - .5) * .12)
im[448:, 0:320, 3] = np.kron(g.integers(236, 256, (32, 160)), np.ones((2, 2))); hole = np.kron(g.random((32, 32)) < .15, np.ones((2, 2))).astype(bool); im[448:, 128:192, 3][hole] = 0
LEAFBIT = ["....ABB.....", "..ABBCBBA...", ".ABCCSCBBA..", ".BBCSCCCBB..", "ABCCSCSCCBA.", "ABSCSSCCCB..", ".BCSSCCBBA..", "ABCCSCCBA...", ".BBCSBBA....", "..ABSB......", "....S.......", "...SS......."]
for j, row in enumerate(LEAFBIT):
    for i, ch in enumerate(row):
        if ch != '.': im[448 + j * 4:452 + j * 4, 320 + i * 4:324 + i * 4] = (*R['leaf'][{'A': 2, 'B': 3, 'C': 4, 'S': 5}[ch]].astype(int), 255)
Image.fromarray(im).save(out, optimize=True)

# a torn-earth scar (384,448, 64) and the plain white spot (448,448)
im = np.array(Image.open(out)); g = seed('scar'); y, x = np.mgrid[0:64, 0:64]; a = np.arctan2(y - 31.5, x - 31.5); d = np.hypot(x - 31.5, y - 31.5)
edge = 22 + 5 * np.sin(a * 5 + 1) + 3 * np.sin(a * 11) + (noise(g, 64, 64, 5) - .5) * 12
for k in range(9):
    b = k * .698 + .2 * math.sin(k * 3); edge = edge + 10 * np.exp(-((np.angle(np.exp(1j * (a - b)))) / .07) ** 2)
soil = ramp('140C06 251708 38240F 4E341A 65462A'); im[448:, 384:448, :3] = soil[(np.clip(.45 + (g.random((64, 64)) - .5) * .7 - .35 * (d < 9), 0, .999) * len(soil)).astype(int)]
im[448:, 384:448, 3] = np.where(d < edge, 255, 0); im[448:464, 448:464] = 255
Image.fromarray(im).save(out, optimize=True)
