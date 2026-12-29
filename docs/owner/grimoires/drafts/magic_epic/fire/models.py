import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['fur'] = ramp('6E0A03 A82004 DC460A F66E0E FF9016 FFB02C FFDA5C')     # gold with red gashes in it, as if painted with a wide brush
R['pelt'] = ramp('5E0803 9C1804 D03A08 F0600C FF8A14 FFB428')           # legs and back, deeper
R['skin'] = ramp('B8400C E46812 FF8E1E FFAE34 FFCC56 FFE890')           # muzzle, belly, paws
R['mud'] = ramp('1A0403 3A0805 680E06 9E1C08 D23A0A')                   # burnt: nose, lips, brow, throat
R['eye'] = ramp('FFF4C0 FFFFFF FFFFFF'); R['fang'] = ramp('F0C890 FFF0D0 FFFFFF FFFFFF')
R['hot'] = ramp('FF8A14 FFB02A FFD45C FFEDA0 FFFBE6 FFFFFF')            # the fist: white-hot
R['crack'] = ramp('B41E04 E8480A FF7A14 FF9A24'); R['raw'] = ramp('6E1204 AC2806 E0500A FF7E18 FFAC34 FFE08C'); R['gash'] = ramp('1E0504 3E0A05 7A1406 B82A08')
R['cold'] = ramp('040830 081668 0E2CA4 1646D8 2468F4 4694FF'); R['coldcrack'] = ramp('5CB8FF A8E4FF F2FDFF FFFFFF')
R['ball'] = ramp('FFB02A FFD050 FFE88C FFF6CC FFFFFF'); R['seam'] = ramp('2A0503 4C0A04 7E1406')
R['rock'] = ramp('1C1512 2E241F 453730 5F4D43 7D675A')

# brushwork of our own: broad strokes swept to the back and the ground, torn red gashes between them, one darker line along every lower edge
import spell_lib as L
_paint = L.paint
def brush(f, light):
    if f['mat'] not in ('fur', 'pelt', 'skin', 'hot', 'cold', 'raw'): return _paint(f, light)
    h, w = light.shape; g = seed(f['id']); y, x = np.mgrid[0:h, 0:w].astype(float); s = {'left': 1, 'right': -1}.get(f['side'], .3); ax, ay = (.5 * s, .86) if f['mat'] not in ('hot', 'cold', 'raw') else (.2 * s, .97)
    u, v = (x * ax + y * ay + 60) / 15, (x * ay - y * ax + 60) / 3.1; a = g.random((int(u.max()) + 3, int(v.max()) + 3)); i, j = u.astype(int), v.astype(int); p, q = u - i, v - j; p = p * p * (3 - 2 * p)
    n = (a[i, j] * (1 - p) + a[i + 1, j] * p) * (1 - q) + (a[i, j + 1] * (1 - p) + a[i + 1, j + 1] * p) * q; cut = {'fur': .30, 'pelt': .36, 'skin': .12, 'hot': .25, 'cold': .07, 'raw': .12}[f['mat']]
    k = np.where(n < cut, .10, np.where(n < cut + .07, .30, .50 + .42 * n)) + (light - .5) * .85 - .16 * (h - 1 - y < 1.5) + .10 * (y < 1); ramp = R[f['mat']]
    return ramp[(np.clip(k, 0, .999) * len(ramp)).astype(int)].copy()
L.paint = brush

# ---------------- the lion of Leo Rugiens, front +z, foot at 0. The mane is not here: it is real fire, painted by the spell
model('fire_leo')
b = bone('chest', -1, 0, 17, 2)
box(b, 0, 9.5, 5, 13, 14, 12, 'fur'); box(b, 0, 8, 5.5, 9, 3, 9, 'skin'); box(b, 0, 22.6, 4, 7, 2.4, 11, 'pelt')
r = bone('hips', b, 0, 17, 0)
box(r, 0, 11, -5, 10.4, 11, 11, 'pelt'); box(r, 0, 10.6, -13, 12, 12.6, 9, 'fur'); box(r, 0, 21, -7, 5, 2.4, 17, 'pelt')
h = bone('head', b, 0, 20, 10)
box(h, 0, 13.4, 13.5, 14, 15, 8, 'pelt')                            # the collar the mane burns out of
box(h, 0, 15.4, 20.5, 14, 13, 9, 'fur')                             # skull
box(h, 0, 17, 30.4, 9, 5.8, 12, 'skin'); box(h, 0, 22.4, 29.4, 5, 2.4, 11, 'fur')       # muzzle, bridge of the nose
box(h, 0, 20.6, 36.2, 6, 3, 1.8, 'mud')                         # nose
box(h, 0, 15.8, 29, 7.8, 1.4, 13, 'mud')                             # roof of the mouth
for s in (-1, 1):
    box(h, s * 5.6, 22.2, 24.6, 3.6, 2.4, 2.2, 'eye'); box(h, s * 5.4, 24.3, 24.6, 5, 2.2, 4.4, 'mud', rot=(14, 0, s * 14)); box(h, s * 6.2, 20.8, 25, 2.4, 1.2, 1.6, 'mud')
    box(h, s * 6, 27.4, 18.6, 4, 5, 2.6, 'fur', rot=(-12, 0, -s * 16)); box(h, s * 6, 28, 20, 2, 3, .7, 'mud', rot=(-12, 0, -s * 16))
    box(h, s * 3.5, 11.4, 35.2, 2, 6, 2, 'fang'); box(h, s * 3.8, 13.8, 31, 1.2, 3, 2, 'fang'); box(h, s * 3.8, 14.2, 27.4, 1.2, 2.6, 2.6, 'fang'); box(h, s * 1.3, 14.2, 35.8, 1.6, 2.8, 1, 'fang')
    box(h, s * 6.6, 12.6, 20.6, 2.6, 8, 6, 'fur')                    # cheeks: the jaw hangs between them
j = bone('jaw', h, 0, 15.6, 20)
box(j, 0, 10.6, 28.4, 8, 3.6, 17, 'skin'); box(j, 0, 14, 28, 6, .8, 15, 'mud'); box(j, 0, 14.6, 28.6, 3.6, .8, 11, 'crack'); box(j, 0, 8.4, 34, 5.4, 4, 4.4, 'fur'); box(j, 0, 11, 21.4, 9.6, 5, 4.4, 'fur')
for s in (-1, 1): box(j, s * 2.9, 14, 35.6, 1.8, 5, 1.8, 'fang'); box(j, s * 3.4, 14, 30, 1, 2.4, 2.4, 'fang'); box(j, s * 1, 14, 36, 1.2, 2, 1, 'fang')
for nm, x, z in (('fl', 4.8, 7), ('fr', -4.8, 7)):
    g = bone(nm, b, x, 14, z); box(g, x, 7, z, 5.6, 9, 6.6, 'fur'); k = bone(nm + '2', g, x, 7.4, z); box(k, x, 2, z + .2, 4.6, 6, 5, 'pelt'); box(k, x, 0, z + 1.6, 6.4, 3.2, 7.4, 'skin')
    for c in (-2, 0, 2): box(k, x + c, .1, z + 5.8, 1.1, 1.5, 1.7, 'fang')
for nm, x, z in (('bl', 4.6, -13), ('br', -4.6, -13)):
    g = bone(nm, r, x, 16, z); box(g, x, 7, z + .4, 5.4, 12, 8.4, 'fur'); k = bone(nm + '2', g, x, 8, z - 1); box(k, x, 2, z - 2, 4, 7, 4.2, 'pelt'); box(k, x, 0, z - .2, 5.6, 2.8, 7.4, 'skin')
    for c in (-1.8, 0, 1.8): box(k, x + c, .1, z + 4, 1, 1.3, 1.4, 'fang')
t = bone('tail', r, 0, 20, -17); box(t, 0, 18.8, -21.4, 2.4, 2.4, 9.4, 'pelt'); u = bone('tail2', t, 0, 20, -26); box(u, 0, 18.9, -30, 2.2, 2.2, 9, 'fur')

# ---------------- the fist of Calidos Brachium: back of the hand up, front +z, wrist at 0,0,0. A right hand, thumb on the left (+x is his left when he looks along +z)
model('fire_fist')
a = bone('fore', -1, 0, 0, -4)
box(a, 0, -4, -3.6, 8, 8, 4, 'hot')
h = bone('fist', a, 0, 0, 0)
box(h, 0, -6, 4.4, 14, 12, 9.4, 'hot'); box(h, 0, -5.4, 9, 13.4, 10.8, 3, 'crack')
for i, x in enumerate((-5.3, -1.75, 1.8, 5.3)):
    up = (0, .7, .5, -.4)[i]
    box(h, x, .4 + up, 11.2, 3.1, 6, 5.4, 'hot'); box(h, x, -5.8, 10.8 + up * .4, 3.1, 5.7, 4.6, 'hot')
    box(h, x, 5.6 + up, 8.6, 2.2, 1.2, 3, 'hot')
box(h, 5, -7.4, 9.6, 10, 3.4, 4.2, 'hot', rot=(0, -10, -7)); box(h, 7.6, -5, 5, 2.6, 6, 7, 'hot')
for x, y, z, w, q, d in ((-3.4, 6, 3, .8, .4, 7), (.2, 6, 2, .8, .4, 6), (3.6, 6, 3.4, .8, .4, 7), (-7.1, 0, 4, .4, 1, 7), (7.1, 1, 3, .4, 1, 6), (-7.1, -3.6, 5, .4, .8, 5)): box(h, x, y - .1, z, w, q, d, 'crack')

def fist(name, hot, crack):
    model(name); a = bone('fore', -1, 0, 0, -4); box(a, 0, -4, -3.6, 8, 8, 4, hot); h = bone('fist', a, 0, 0, 0); box(h, 0, -6, 4.4, 14, 12, 9.4, hot); box(h, 0, -5.4, 9, 13.4, 10.8, 3, crack)
    for i, x in enumerate((-5.3, -1.75, 1.8, 5.3)):
        up = (0, .7, .5, -.4)[i]; box(h, x, .4 + up, 11.2, 3.1, 6, 5.4, hot); box(h, x, -5.8, 10.8 + up * .4, 3.1, 5.7, 4.6, hot); box(h, x, 5.6 + up, 8.6, 2.2, 1.2, 3, hot)
    box(h, 5, -7.4, 9.6, 10, 3.4, 4.2, hot, rot=(0, -10, -7)); box(h, 7.6, -5, 5, 2.6, 6, 7, hot)
fist('fire_fist_blue', 'cold', 'coldcrack'); fist('fire_fist_red', 'raw', 'gash')

# ---------------- the paw of Leo Palma: wrist at 0,0,0, front +z, sole down. Broad, four round toes, pads under it, hooked claws of different length
R['pad'] = ramp('1C0406 3A080A 5E100C 8A1E10'); R['horn'] = ramp('4A1606 9A3C0A DE8A28 FFD488 FFF0C4')
model('fire_paw')
b = bone('paw', -1, 0, 0, 0)
box(b, 0, -5, -3, 11, 10.4, 9, 'fur'); box(b, 0, -6, 6, 17, 10, 12, 'fur'); box(b, 0, 3.6, 4.6, 11.6, 2.4, 9, 'pelt'); box(b, 0, -5.2, 12.6, 15.6, 6, 6, 'mud')
box(b, 0, -7.4, 3.6, 8.4, 2, 7, 'pad'); box(b, -4.6, -7.1, 1.6, 4, 1.8, 5, 'pad'); box(b, 4.6, -7.1, 1.6, 4, 1.8, 5, 'pad')
for i, x in enumerate((-6.6, -2.25, 2.25, 6.6)):
    f, l, w = (-.6, 2.0, 2.6, .4)[i], (.75, 1.35, 1.05, .85)[i], (3.4, 3.7, 3.7, 3.4)[i]
    box(b, x, -6.4, 14 + f, w, 8, 6.4, 'skin'); box(b, x, 1.2, 13 + f, w - 1.2, 1.8, 4.4, 'pelt'); box(b, x, -7.3, 14 + f, w - 1.2, 1.4, 4.2, 'pad'); box(b, x, -4.4, 17.4 + f, w - 1.2, 4, 1.6, 'skin')
    box(b, x, -2.6, 18.9 + f, 1.9, 2.4, 3.4, 'horn', rot=(12, 0, 0)); box(b, x, -5.2, 20.9 + f, 1.6, 3.6, 2, 'horn', rot=(-16, 0, 0)); box(b, x, -5 - 3.6 * l, 20.4 + f, 1.1, 3.8 * l, 1.3, 'horn', rot=(16, 0, 0))
box(b, 9.4, -5, 1.6, 3, 5.6, 4.6, 'skin'); box(b, 9.8, -7.6, 3.8, 1.2, 3.4, 1.8, 'horn', rot=(-14, 0, 0))

# ---------------- Magna's ball: a baseball cut out of pixels, two burnt seams round it, middle at 0,0,0
model('fire_pitch')
c = bone('ball', -1, 0, 0, 0)
for w, q, d in ((12, 8, 8), (8, 12, 8), (8, 8, 12), (11, 11, 6), (6, 11, 11), (11, 6, 11), (10, 10, 10)): box(c, 0, -q / 2, 0, w, q, d, 'ball')
for k in range(30):                                                 # the seam of a real baseball: one closed line that visits every side
    T = 4 * math.pi * k / 30; th = math.pi / 2 - (math.pi / 2 - .44) * math.cos(T); ph = T / 2 + .44 * math.sin(2 * T); x, y, z = math.sin(th) * math.cos(ph), math.sin(th) * math.sin(ph), math.cos(th)
    f = min(6.2 / max(abs(x), abs(y), abs(z)), 6.9); w = 2.5 if k % 2 else 1.7; box(c, x * f, y * f - w / 2, z * f, w, w, w, 'seam')

# the small one of the buckshot
model('fire_shot')
c = bone('ball', -1, 0, 0, 0)
for w, q, d in ((11, 7, 7), (7, 11, 7), (7, 7, 11)): box(c, 0, -q / 2, 0, w, q, d, 'ball')
for x, y, z in ((3.6, 3.6, 0), (-3.6, 3.6, 1), (3.4, -3.6, 1), (-3.6, -3.4, -1), (0, 3.6, 3.8), (0, -3.8, 3.6), (1, 3.4, -3.8), (-1, -3.6, -3.6)): box(c, x, y - 1.7, z, 3.4, 3.4, 3.4, 'seam')

# ---------------- a link of the soul chain, middle at 0,0,0, long side +z. Pale: the spell gives it its colour
R['iron'] = ramp('2E2624 6E625A B4A89C EEE6DA FFFFFF')
model('fire_link')
c = bone('link', -1, 0, 0, 0)
for d in (-1, 1): box(c, d * 2.7, -.95, 0, 1.8, 1.9, 9.6, 'iron'); box(c, 0, -.95, d * 5.4, 6, 1.9, 1.9, 'iron')

# ---------------- stones that fly: three kinds, each on its own joint, middle at 0,0,0
model('fire_rock')
for n, bs in (('a', ((0, 0, 0, 6, 5, 5), (1.6, 1.8, .6, 4, 3, 4))), ('b', ((0, 0, 0, 4, 7, 4), (-1.2, -2, .8, 4, 3, 4))), ('c', ((0, 0, 0, 4, 4, 5),))):
    k = bone(n, -1, 0, 0, 0)
    for x, y, z, w, q, d in bs: box(k, x, y - q / 2, z, w, q, d, 'rock', art='chip')

finish(sys.argv[1], 'magic_kit_draft', 512)
# it burns away in patches, not all at once: the alpha says which pixels go first
from PIL import Image
p = sys.argv[1] + '/magic_kit_draft.png'; im = np.array(Image.open(p)); g = np.random.default_rng(5); n = sum(np.kron(g.random((512 // k, 512 // k)), np.ones((k, k))) * w for k, w in ((8, .45), (4, .35), (2, .2)))
im[..., 3] = np.where(im[..., 3] > 0, 150 + 105 * np.clip((n - .2) / .6, 0, 1), 0); Image.fromarray(im).save(p)
