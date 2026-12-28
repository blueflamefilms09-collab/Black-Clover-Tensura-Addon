"""Cherry Blossom Magic figures: the mage's clone made of petals, the great folding fan, the spectral sakura tree. Own designs.
Run: bv/bin/python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['sakura'] = ramp('7A1446 B8306E E0508C F48CB6 FFC0D8 FFEAF2')
R['rose'] = ramp('5A0C34 8E1C55 C03C76 E86498 FF9CC0')
R['blush'] = ramp('C87A9C E8A6C0 FFC8DC FFE4EE FFF6FA FFFFFF')
R['bark'] = ramp('160A0E 26121A 3A1E26 543038 70464C 8E6264')
R['lacquer'] = ramp('1E060E 3A0E1E 5C1830 84264A AC3C66')
R['gold'] = ramp('6A3C04 A0660A D09612 F4C430 FFE46A FFF8C0')
R['ink'] = ramp('2A0818 3C0E24 521632 6A2244')

def cube(b, x, y, z, w, h, d, mat, rot=(0, 0, 0), at=None, art='dirt'): box(b, x, y, z, w, h, d, mat, rot=rot, at=at, art=art)
def flower(b, x, y, z, r, mat='blush', spin=0):
    """five notched petals flat on the front, gold in the middle"""
    for k in range(5):
        a = math.radians(spin + k * 72)
        P = lambda q, s: (x + math.sin(a + s) * q, y + math.cos(a + s) * q, z)
        quad(b, [P(0, 0), P(r * .78, .50), P(r * .84, 0), P(r, .22)], mat, (4, 4)); quad(b, [P(0, 0), P(r, -.22), P(r * .84, 0), P(r * .78, -.50)], mat, (4, 4))
    cube(b, x, y - r * .18, z + .25, r * .36, r * .36, .5, 'gold', art='chip')

# ------------------------------------------------------------ the clone: a player's shape made of petals, posed like a showman
L.K = 1.0
model('cherry_blossom_clone'); body = bone('body', -1, 0, 0, 0)
head = bone('head', body, 0, 24, 0); armr = bone('armR', body, -5, 22, 0); arml = bone('armL', body, 5, 22, 0); legr = bone('legR', body, -2, 12, 0); legl = bone('legL', body, 2, 12, 0)
cube(body, 0, 12, 0, 8, 12, 4, 'sakura'); cube(body, 0, 20.5, .3, 8.6, 3.7, 4.4, 'blush'); cube(body, 0, 12, .2, 8.4, 1.8, 4.5, 'rose')
cube(head, 0, 24, 0, 8, 8, 8, 'blush', art='chip')
for s in (-1, 1): cube(head, s * 1.9, 27, 4.1, 1.8, 1.2, .3, 'ink', art='chip'); cube(head, s * 1.9, 28.6, 4.1, 2.2, .5, .3, 'rose', art='chip')
cube(head, .2, 25.3, 4.1, 2.4, .5, .3, 'rose', art='chip')
cube(head, 0, 30.6, -.2, 9.2, 2.4, 9.2, 'rose'); cube(head, 0, 17, -4.6, 9.0, 14, 1.6, 'rose'); cube(head, -4.5, 22, -1, 1.2, 9.5, 6.5, 'rose'); cube(head, 4.5, 24, -1, 1.2, 7.5, 6.5, 'rose')
cube(head, 2.4, 29, 4.3, 4.4, 2.6, .9, 'rose', rot=(0, 0, -24))
flower(head, -4.2, 31, 4.9, 2.8, 'sakura', 10)
for b, x in ((armr, -6), (arml, 6)):
    cube(b, x, 12, 0, 4, 12, 4, 'sakura'); cube(b, x, 12, 0, 3.6, 2.6, 3.6, 'blush', art='chip'); cube(b, x, 20.6, 0, 4.8, 3.8, 4.8, 'blush')
for b, x in ((legr, -2), (legl, 2)):
    cube(b, x, 0, 0, 3.9, 12, 3.9, 'rose'); cube(b, x, 0, .2, 4.3, 4.5, 4.5, 'sakura')
for k in range(3): cube(arml, 6 + (k - 1) * .2, 9 - k * .2, 0, 1.2, 4, 1.2, 'ink', art='chip') if k == 0 else None
flower(arml, 6, 9.5, 2.4, 4.0, 'sakura')
for k in range(7):                       # the cloak of loose petals down the back
    x = -6 + k * 2; q = 3 + 2 * abs(k - 3) % 5
    quad(body, [(x, 22, -2.4), (x + 2.2, 22, -2.4), (x * 1.6 + 2.6, 4 + q, -5.5 - (k % 2)), (x * 1.6 - .6, 4 + q, -5.5 - (k % 2))], 'sakura' if k % 2 else 'blush', (4, 14))

# ------------------------------------------------------------ the great fan: ten ribs of lacquer, petal paper, a notched petal at every fold's end
model('cherry_blossom_fan'); hub = bone('hub', -1, 0, 0, 0)
A = [-81 + 18 * i for i in range(10)]
ribs = [bone('rib%d' % i, hub, 0, 0, 0) for i in range(10)]
def P(r, deg, z=0): a = math.radians(deg); return (r * math.sin(a), r * math.cos(a), z)
for i, a in enumerate(A):
    cube(ribs[i], 0, 0, .7, 1.3, 31, .9, 'lacquer', rot=(0, 0, -a), at=(0, 0, .7), art='bands')
    cube(ribs[i], 0, 30.4, .7, 2.0, 2.0, 1.2, 'gold', rot=(0, 0, -a), at=(0, 0, .7), art='chip')
for i in range(9):
    a, c = A[i], A[i + 1]; m = (a + c) / 2; b = ribs[i]; z = -.2 if i % 2 else .2
    quad(b, [P(11, a, z), P(11, c, z), P(21, c, z), P(21, a, z)], 'rose' if i % 2 else 'sakura', (6, 10))
    quad(b, [P(21, a, z), P(21, c, z), P(30, c, z), P(30, a, z)], 'sakura' if i % 2 else 'blush', (10, 9))
    quad(b, [P(30, a, z), P(30, m, z), P(35, m - 3.5, z), P(36.5, a + 3, z)], 'blush', (5, 7))
    quad(b, [P(30, m, z), P(30, c, z), P(36.5, c - 3, z), P(35, m + 3.5, z)], 'blush', (5, 7))
    x, y, _ = P(25 if i % 2 else 19, m); flower(b, x, y, z + .5, 3.6 if i % 2 else 2.8, 'blush' if i % 2 == 0 else 'rose', i * 31)
cube(hub, 0, -2, .9, 4, 4, 2.4, 'gold', art='plate'); cube(hub, 0, -6, .9, 1.4, 4, 1.4, 'lacquer'); cube(hub, 0, -9, .9, 3, 3.4, 2, 'rose')

# ------------------------------------------------------------ the spectral sakura (a unit is a quarter block when drawn)
L.K = 2.0
model('cherry_blossom_tree'); b = bone('body', -1, 0, 0, 0)
cube(b, 0, 0, 0, 5.6, 7, 5.6, 'bark', art='flow'); cube(b, .6, 6.5, -.3, 4.6, 8, 4.6, 'bark', rot=(0, 20, -7), art='flow'); cube(b, -.2, 13.5, .2, 3.8, 9, 3.8, 'bark', rot=(0, -15, 8), art='flow')
for k in range(4):
    a = k * 90 + 25; r = math.radians(a)
    cube(b, math.sin(r) * 3.6, -.6, math.cos(r) * 3.6, 2.6, 2.6, 6, 'bark', rot=(12, a, 0), art='flow')
    cube(b, math.sin(r) * 4.2, 14, math.cos(r) * 4.2, 2.2, 11, 2.2, 'bark', rot=(48 + 6 * (k % 2), a, 0), art='flow')
for x, y, z, s, m in ((0, 24, 0, 12, 'sakura'), (10, 20, 3, 9, 'sakura'), (-10, 21, -2, 9, 'blush'), (3, 20, 10, 9, 'blush'), (-3, 19, -10, 9, 'sakura'), (7, 27, -6, 8, 'blush'), (-7, 27, 6, 8, 'sakura'),
                      (1, 32, 1, 8, 'blush'), (15, 17, -3, 6, 'blush'), (-15, 18, 3, 6, 'sakura'), (-5, 16, 14, 6, 'sakura'), (6, 16, -14, 6, 'blush'), (12, 23, 10, 6, 'rose'), (-12, 23, -10, 6, 'rose'),
                      (-10, 17, 8, 6, 'rose'), (10, 17, -9, 6, 'rose'), (6, 31, 6, 5, 'sakura'), (-6, 31, -5, 5, 'blush')):
    cube(b, x, y - s * .36, z, s, s * .72, s, m); cube(b, x * 1.04, y + s * .24, z * 1.04, s * .66, s * .28, s * .66, m)
for k in range(16):
    a = math.radians(k * 137.5); q = 6 + (k * 5) % 11; x, z = math.cos(a) * q, math.sin(a) * q; l = 3 + (k * 7) % 5
    cube(b, x, 17.5 - l, z, 1.2, l, 1.2, 'blush' if k % 2 else 'sakura', art='chip')
finish(sys.argv[1], 'magic_kit_draft', 512)
