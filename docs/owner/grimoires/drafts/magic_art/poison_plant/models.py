"""Poison Plant Magic figures: blocky toxic plants after the real ones (nightshade, foxglove, hemlock, nettle, pitcher plant, flytrap, thorn apple, monkshood, castor leaf, aloe, bracken). Own designs.
Run: bv/bin/python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
L.K = 1.0

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
for k, c in {'venom': '1C0828 36104E 58207E 7E36AC AC5CD6', 'acid': '1E4A06 468A08 7CC812 B8F22C E8FF96', 'leaf': '0A2210 173C16 285C1C 3E8026 66A834',
             'dleaf': '100C1E 1E2030 243E26 33602A 4E8834', 'stem': '18280E 2C481A 466A26 648C34 90B24E', 'bloom': '24083E 461474 6C26A8 9644D2 C680F2', 'lilac': '561658 8A2886 BA46AE E072CC F8B2EA',
             'white': '98A486 BEC8AC DEE6CC F2F6E4 FFFFFF', 'berry': '040208 0E0816 1C122E 30204E 5A4694', 'lip': '34061E 661034 9A1A4E CA3066 F25A86', 'tooth': '98A45A C4D480 E4F2A0 F8FFD4 FFFFF0',
             'aloe': '14483A 24705A 3A9A6E 62C688 A8F0BC', 'gullet': '18040C 34081A 560E2A 7C1A3C A0304E', 'seed': '140A06 2A180C 4A2C14 6E461E 96682E'}.items():
    R[k] = ramp(c)
PUR = np.array((86, 26, 116)); ACID = np.array((190, 244, 60))

_paint = L.paint
def paint(f, light):
    art, m = f['art'], f['mat']; h, w = light.shape; y, x = np.mgrid[0:h, 0:w]; g = seed('p', f['id']); up = h - 1 - y
    plain = dict(f); plain['art'] = None
    out = _paint(plain, light)
    r = R[m]; base = lambda v, push=.7: r[(np.clip(v + (light - .5) * push, 0, .999) * len(r)).astype(int)].copy()
    blocky = lambda s: np.kron(g.random((h // s + 2, w // s + 2)), np.ones((s, s)))[:h, :w]
    shade = (.62 + .5 * light)[..., None]
    if art == 'leaf':                              # a midrib down the blade and veins that leave it at a slant
        flat = f['side'] in ('top', 'bottom'); v = .46 + (blocky(2) - .5) * .22
        if flat:
            d = np.abs(x - (w - 1) / 2); v = v + .34 * (d < .9) + .20 * (((y + d.astype(int)) % 4) == 0) - .16 * (d > w / 2 - 1.4)
        out = base(v, .7)
    if art == 'blotch':                            # a smooth stem with the purple blotches of hemlock
        v = .58 + (blocky(2) - .5) * .2; out = base(v, .8); q = (blocky(2) > .68) & (g.random((h, w)) > .15); out[q] = (PUR * shade)[q]
    if art == 'vein':                              # the skin of a pitcher: a purple net on green
        v = .60 + (blocky(3) - .5) * .24; out = base(v, .75)
        if f['side'] not in ('top', 'bottom'):
            q = ((x + (blocky(3) * 3).astype(int)) % 5 == 0) | (((y + (x // 5) * 3) % 9 == 0) & (g.random((h, w)) > .35)); out[q] = (PUR * shade)[q]
    if art == 'spots':                             # the freckled throat of a foxglove bell
        v = .56 + (blocky(2) - .5) * .2 + .2 * (up < 2); out = base(v, .7)
        q = (blocky(2) > .74) & (up < h * .6); out[q] = (np.array((64, 8, 62)) * shade)[q]; q2 = (blocky(2) > .86) & (up < 2); out[q2] = (np.array((250, 232, 246)) * shade)[q2]
    if art == 'gloss':                             # a wet black berry: one square of sky on it
        v = .34 + (blocky(2) - .5) * .18; out = base(v, .9); q = (np.abs(x - w * .3) < max(.6, w * .1)) & (np.abs(y - h * .3) < max(.6, h * .1)); out[q] = (170, 148, 226)
    if art == 'ooze':                              # venom shines out of its cracks
        v = .5 + (blocky(2) - .5) * .26; out = base(v, .8); q = (blocky(2) > .80) & (g.random((h, w)) > .3); out[q] = ACID
    if art == 'rib':                               # the ribbed lip of a pitcher
        v = .38 + .34 * ((x % 3) == 0) + .16 * ((x % 3) == 1) + (g.random((h, w)) - .5) * .08; out = base(v, .7)
    if art == 'lit':
        v = .7 + (blocky(2) - .5) * .34; light = light * 0 + .5; out = base(v, 0)
    return out
L.paint = paint

def b(bn, x, y, z, w, h, d, mat, rot=(0, 0, 0), at=None, art=None): box(bn, x, y, z, w, h, d, mat, rot=rot, at=at, art=art)

def leaf(bn, x, y, z, long, wide, mat='leaf', rot=(0, 0, 0), thick=.8, teeth=0.0, prof=(.34, .78, 1.0, .86, .62, .36, .14)):
    """a flat blocky blade from x y z along +z, turned round its root; teeth > 0 cuts its edge"""
    n = len(prof); step = long / n
    for i, p in enumerate(prof):
        w = wide * p
        b(bn, x, y, z + step * (i + .5), w, thick, step + .06, mat, rot=rot, at=(x, y, z), art='leaf')
        if teeth and 0 < i < n - 1:
            for s in (1, -1): b(bn, x + s * (w / 2 + teeth * .4), y, z + step * (i + .72), teeth, thick * .9, step * .42, mat, rot=rot, at=(x, y, z))

def stalk(bn, pts, wide, mat='stem', art=None):
    """a square stem through the points, segment by segment"""
    for (p, q) in zip(pts, pts[1:]):
        d = V(q) - V(p); l = d.length; mid = (V(p) + V(q)) / 2
        rx = math.degrees(math.atan2(d.z, d.y)); rz = -math.degrees(math.asin(max(-1, min(1, d.x / l))))
        b(bn, mid.x, mid.y - l / 2 - wide * .2, mid.z, wide, l + wide * .4, wide, mat, rot=(rx, 0, rz), at=(mid.x, mid.y, mid.z), art=art)

# ---------------- Venom Thorn: a hooked fang of a thorn, front +z, with its venom glands and two barbed leaves
model('poison_plant_thorn'); r = bone('body', -1, 0, 0, 0)
segs = [(8.0, -8, 0.0), (6.8, -3, 0.4), (5.4, 2, 1.0), (4.0, 6.6, 2.2), (2.8, 10.4, 4.0), (1.8, 13.4, 6.4)]
for i, (w, z, y) in enumerate(segs):
    b(r, 0, y - w / 2, z, w, w, 5.6, 'venom', rot=((0, -6, -14, -24, -36, -50)[i], 0, 0), art='ooze' if i < 3 else None)
    if i < 5: b(r, 0, y + w / 2 - .8, z, max(1, w * .34), 1.4, 4.6, 'acid', rot=((0, -6, -14, -24, -36)[i], 0, 0), art='lit')
b(r, 0, 8.6, 15.0, 1.1, 1.1, 3.6, 'acid', rot=(-62, 0, 0), art='lit')
for i, (z, s) in enumerate(((-4, 1), (1, -1), (5, 1))):
    b(r, s * (3.6 - i * .7), -.6 + i * .5, z, 3.4 - i * .5, 1.2, 1.6, 'venom', rot=(0, s * -38, 0)); b(r, s * (5.6 - i * .8), -.5 + i * .5, z + 1.6, 1.6, .9, .9, 'acid', rot=(0, s * -46, 0), art='lit')
for s in (1, -1):
    b(r, s * 4.4, -3.4, -9.6, 4, 4.4, 4, 'bloom', art='gloss'); b(r, s * 4.4, .9, -9.6, 1.6, 1, 1.6, 'acid')
    leaf(r, s * 3.0, 1.4, -10, -15, 8, 'dleaf', rot=(8, s * -34, s * 8), teeth=1.2)
b(r, 0, -3, -12.6, 4.6, 4.6, 3, 'stem', art='blotch'); b(r, 0, -2.2, -16, 3, 3, 4.6, 'stem', art='blotch')

# ---------------- Toxic Thorn Volley: a lean spine with two blades for feathers and a bead of venom
model('poison_plant_spine'); r = bone('body', -1, 0, 0, 0)
b(r, 0, -1.3, -9, 2.6, 2.6, 7, 'venom', art='ooze'); b(r, 0, -1.8, -2, 3.6, 3.6, 7, 'venom', art='ooze'); b(r, 0, -1.3, 5, 2.6, 2.6, 7, 'bloom'); b(r, 0, -.9, 11.6, 1.8, 1.8, 6.2, 'acid', art='lit'); b(r, 0, -.4, 16.6, .8, .8, 4.2, 'tooth')
for k, (x, y, z) in enumerate(((1, 0, -3), (0, 1, 1), (-1, 0, 4), (0, -1, 7))):
    b(r, x * 2.6, y * 2.6 - .8, z, 1.0 if not x else 2.4, 1.0 if not y else 2.4, 1.4, 'acid', rot=(y * 34, -x * 34, 0), art='lit')
for s_ in (1, -1):
    leaf(r, s_ * 1.0, -.3, -7, -11, 3.4, 'leaf', rot=(0, s_ * -26, s_ * 20), prof=(.6, 1, .5))
    leaf(r, 0, s_ * 1.2 - .4, -7, -11, 3.4, 'leaf', rot=(s_ * 26, 0, 90), prof=(.6, 1, .5))

# ---------------- Nightshade Dart: a dark shaft, a dripping point, a ring of purple bell petals and two black berries for its flights
model('poison_plant_dart'); r = bone('body', -1, 0, 0, 0)
b(r, 0, -1.2, -1, 2.4, 2.4, 18, 'seed'); b(r, 0, -1.7, 9.4, 3.4, 3.4, 2.8, 'bloom'); b(r, 0, -1.1, 12.2, 2.2, 2.2, 3, 'tooth'); b(r, 0, -.6, 15, 1.2, 1.2, 3, 'acid', art='lit'); b(r, 0, -.3, 17.2, .6, .6, 1.6, 'acid', art='lit')
for k in range(5):
    a = 2 * math.pi * k / 5 + .3; c, s = math.cos(a), math.sin(a); deg = math.degrees(a) - 90
    b(r, 0, 2.0, -9.4, 4.4, 1.0, 5.6, 'bloom', rot=(-26, 0, deg), at=(0, 0, -7)); b(r, 0, 3.6, -13.4, 2.6, .9, 3.6, 'bloom', rot=(-40, 0, deg), at=(0, 0, -10)); b(r, 0, 1.2, -7.6, 1.6, .8, 3.0, 'leaf', rot=(-8, 0, deg + 36), at=(0, 0, -6))
b(r, 0, -1, -10, 2, 2, 4, 'gold')
for s in (1, -1): b(r, s * 3.4, -2.2 + s * .6, -5, 4.2, 4.2, 4.2, 'berry', art='gloss'); b(r, s * 3.4, 2.0 + s * .6, -5, 2.4, .7, 2.4, 'leaf')
for s in (1, -1): leaf(r, s * 1.2, -1.6, -2, -12, 5, 'leaf', rot=(0, s * -26, s * -30), prof=(.4, .85, 1, .65, .3))

# ---------------- a nightshade flower, five petals on their own joints (they open), face +y
model('poison_plant_bell'); r = bone('body', -1, 0, 0, 0)
b(r, 0, -1, 0, 4, 2.4, 4, 'bloom'); b(r, 0, 1.2, 0, 2.6, 3.4, 2.6, 'gold'); b(r, 0, 4.4, 0, 1.0, 2.2, 1.0, 'acid', art='lit')
for k in range(5):
    a = 2 * math.pi * k / 5; c, s = math.cos(a), math.sin(a); j = bone('p%d' % k, r, s * 1.8, .4, c * 1.8); deg = math.degrees(a)
    at = (s * 1.8, .4, c * 1.8)
    for i, (wd, z0, ln) in enumerate(((5.6, 1.8, 3.4), (4.6, 5.2, 2.8), (2.8, 8.0, 2.4), (1.2, 10.4, 1.6))):
        box(j, s * 1.8, .0 + i * .15, c * 1.8 + (z0 - 1.8) + ln / 2, wd, 1.0, ln, 'bloom', rot=(0, deg, 0), at=at, art='leaf')

model('poison_plant_berry'); r = bone('body', -1, 0, 0, 0)
b(r, 0, -3, 0, 6, 6, 6, 'berry', art='gloss'); b(r, 0, -3.6, 0, 4, 7.2, 4, 'berry'); b(r, 0, 3.0, 0, 1.2, 2.4, 1.2, 'stem')
for k in range(5): b(r, 0, 3.0, 3.0, 1.8, .8, 4.2, 'leaf', rot=(14, k * 72, 0), at=(0, 3.0, 0))

# ---------------- foxglove: a tall spike, freckled bells that hang all round one side more than the other, buds at the tip
model('poison_plant_foxglove'); r = bone('foot', -1, 0, 0, 0); m1 = bone('mid', r, 0, 13, 0); m2 = bone('top', m1, 0, 25, 0)
stalk(r, ((0, 0, 0), (0, 13.6, .2)), 2.2); stalk(m1, ((0, 13, .2), (0, 25.6, .6)), 1.8); stalk(m2, ((0, 25, .6), (0, 36, 1.6)), 1.3)
def bell(bn, y, deg, sz):
    a = math.radians(deg); c, s = math.cos(a), math.sin(a)
    b(bn, 0, y - .6 * sz, 3.6, 2.6 * sz, 2.8 * sz, 2.8 * sz, 'lilac', rot=(-10, deg, 0), at=(0, y, 0))
    b(bn, 0, y - 3.6 * sz, 4.6, 3.8 * sz, 3.4 * sz, 3.8 * sz, 'lilac', rot=(-16, deg, 0), at=(0, y, 0), art='spots')
    b(bn, 0, y - 5.0 * sz, 5.0, 4.8 * sz, 1.5 * sz, 4.8 * sz, 'lilac', rot=(-18, deg, 0), at=(0, y, 0), art='spots')
for i, (y, deg, sz) in enumerate(((11.5, 0, 1.25), (13.5, 122, 1.1), (16.5, -96, 1.15), (19.5, 34, 1.1), (22.5, -34, 1.05), (25.0, 92, .95), (27.5, -8, .92), (30.0, -106, .8), (31.5, 50, .72))):
    bell(r if y < 13 else m1 if y < 25 else m2, y, deg, sz)
for i, (y, s) in enumerate(((33.4, 1), (35.0, -1), (36.6, 1))): b(m2, s * (1.4 - i * .2), y, 1.4, 2.0 - i * .4, 2.6 - i * .4, 2.0 - i * .4, 'acid' if i == 2 else 'lilac')
for k in range(4): leaf(r, 0, .4 + (k % 2) * .5, 0, 11 - (k % 2) * 2, 5.4, 'leaf', rot=(-20, k * 90 + 20, 0), prof=(.4, 1, .72, .25))

# ---------------- poison hemlock: a blotched hollow stem, white umbrellas of tiny flowers, leaves cut fine as fern
model('poison_plant_hemlock'); r = bone('foot', -1, 0, 0, 0); m1 = bone('head', r, 0, 17, 0)
stalk(r, ((0, 0, 0), (.6, 9, 0), (0, 17.6, 0)), 2.6, art='blotch')
def umbel(bn, x, y, z, rad, root):
    stalk(bn, (root, ((root[0] + x) / 2 + (x - root[0]) * .12, y - rad * .9, (root[2] + z) / 2 + (z - root[2]) * .12)), 1.1, art='blotch')
    hub = ((root[0] + x) / 2 + (x - root[0]) * .12, y - rad * .9, (root[2] + z) / 2 + (z - root[2]) * .12)
    hx, hy, hz = x, y - rad * .7, z
    stalk(bn, (hub, (hx, hy, hz)), 1.0)
    for k in range(4):
        a = k * 2 * math.pi / 4 + x; c, s = math.cos(a) * rad, math.sin(a) * rad
        stalk(bn, ((hx, hy, hz), (x + c * .85, y - .7, z + s * .85)), .5)
        b(bn, x + c, y - .6, z + s, rad * .62, 1.1, rad * .62, 'white')
    b(bn, x, y - .2, z, rad * .66, 1.2, rad * .66, 'white'); b(bn, x, y + .9, z, rad * .24, .5, rad * .24, 'white')
umbel(m1, 0, 29, 0, 5.4, (0, 17, 0)); umbel(m1, 9, 24, 3, 3.8, (0, 17, 0)); umbel(m1, -8, 25.5, -4, 4.0, (0, 17, 0))
for k, (y, deg) in enumerate(((3, 30), (10, -80))):
    a = math.radians(deg); at = (0, y, 0)
    b(r, 0, y, 5, .8, .6, 10, 'stem', rot=(-12, deg, 0), at=at)
    for i in range(2):
        for s in (1, -1): b(r, s * (2.3 - i * .5), y, 3.4 + i * 2.7, 3.8 - i * .9, .6, 1.5, 'leaf', rot=(-12, deg, 0), at=at)

# ---------------- stinging nettle: one toothed leaf (front +z) for the whip
def nleaf(bn, x, y, z, long, rot):
    wide = long * .62
    leaf(bn, x, y, z, long, wide, 'leaf', rot=rot, thick=.9, teeth=long * .10, prof=(.62, .98, .94, .76, .56, .34, .14))
    for k in range(3):
        for s in (1, -1): b(bn, x + s * wide * (.20 - k * .04), y + .9, z + long * (.22 + k * .2), .45, 1.5, .45, 'tooth', rot=rot, at=(x, y, z))
model('poison_plant_nettleleaf'); r = bone('body', -1, 0, 0, 0); nleaf(r, 0, 0, 1, 12, (0, 0, 0)); b(r, 0, 0, .5, 1, 1, 2, 'stem')
# ---------------- the pitcher plant: a tall veined tube swollen at the foot, a ribbed red lip, a lid on its hinge
model('poison_plant_pitcher'); r = bone('body', -1, 0, 0, 0); lid = bone('lid', r, 0, 34, -10)
def ringwall(bn, y, h, rad, mat, art, thick=2.2, n=8, rot0=22.5):
    for k in range(n):
        a = rot0 + k * 360 / n; wd = 2 * rad * math.tan(math.pi / n) + .25
        b(bn, 0, y, rad - thick / 2, wd, h, thick, mat, rot=(0, a, 0), at=(0, y, 0), art=art)
ringwall(r, 0, 4, 7.0, 'acid', 'vein'); ringwall(r, 4, 8, 10.6, 'acid', 'vein'); ringwall(r, 12, 7, 9.4, 'acid', 'vein'); ringwall(r, 19, 7, 8.4, 'leaf', 'vein'); ringwall(r, 26, 8, 9.8, 'acid', 'vein')
b(r, 0, 0, 0, 12, 1.4, 12, 'leaf'); b(r, 0, 6.5, 0, 17, 1, 17, 'gullet')
for k in range(8):
    a = 22.5 + k * 45; h = 34 - math.cos(math.radians(a)) * 1.6; wd = 2 * 11 * math.tan(math.pi / 8) + .2
    b(r, 0, h - .6, 10.4, wd, 2.6, 3.4, 'lip', rot=(0, a, 0), at=(0, h, 0), art='rib')
    b(r, 0, h - 3.6, 9.2, .9, 3.0, .9, 'tooth', rot=(0, a + 12, 0), at=(0, h, 0))
for s in (1, -1): b(r, s * 3.0, 4, 10.3, 1.4, 27, 1.6, 'leaf', art='leaf', rot=(0, 0, s * 1.5))
for i, (wd, z0, ln, up) in enumerate(((11, 0, 5, 0), (19, 5, 6, .8), (21, 11, 5, 1.2), (16, 16, 4, .8), (9, 20, 3, 0))):
    b(lid, 0, 34 + up, -10 + z0 + ln / 2, wd, 2.2, ln + .1, 'leaf' if i in (0, 4) else 'acid', rot=(-34, 0, 0), at=(0, 34, -10), art='vein')
    b(lid, 0, 33.2 + up, -10 + z0 + ln / 2, wd - 3, .9, ln, 'lip', rot=(-34, 0, 0), at=(0, 34, -10))
b(lid, 0, 36.4, 4, 2, 4, 2, 'lip', rot=(-20, 0, 0), at=(0, 34, -10))
for s, d in ((1, 70), (-1, -70), (1, 180)): leaf(r, 0, .5, 0, 24, 10, 'leaf', rot=(-8, d, 0), thick=1.1)
stalk(r, ((-9, 1, -5), (-15, 7, -6), (-13, 16, -7), (-8, 14, -8)), 1.4)

# ---------------- one lobe of a trap: its hinge at 0, it grows up and bends over toward +z, long teeth on its rim
prof = ((12, 0, 0.0, 6), (18, 5, -1.6, 6), (21, 10.6, -2.0, 6), (20, 16.2, -1.0, 6), (15, 21.4, 1.2, 5), (9, 25.6, 3.8, 3.6))
for name, big in (('poison_plant_jaw', True), ('poison_plant_bud', False)):   # the little heads get a plainer lobe
    model(name); r = bone('body', -1, 0, 0, 0)
    for i, (wd, y, z, h) in enumerate(prof):
        tilt = (-22, -10, 0, 10, 22, 34)[i]
        b(r, 0, y, z - 1.0, wd, h + .6, 2.0, 'leaf', rot=(tilt, 0, 0), art='leaf'); b(r, 0, y + .2, z + .7, wd - 2.6, h, 1.4, 'lip', rot=(tilt, 0, 0))
        if big:
            for s in (1, -1): b(r, s * (wd / 2 - .1), y, z - .6, 1.6, h + .6, 2.8, 'lip', rot=(tilt, 0, 0))
        if i > 0 and (big or i % 2):
            for s in (1, -1):
                b(r, s * (wd / 2 - .5), y + h / 2 - 1.0, z + 3.2, 1.8, 1.8, 6.4, 'tooth', rot=(tilt - 8, s * 16, 0), at=(s * (wd / 2 - .5), y + h / 2, z))
    for k in (-3, -1, 1, 3): b(r, k * 1.25, 28.4, 6.4, 1.2, 6.4, 1.2, 'tooth', rot=(48, 0, k * -4), at=(k * 1.25, 28.4, 4.6))
    if big:
        for k, (x, y) in enumerate(((-4, 9), (3.5, 14), (-1.5, 18.5))): b(r, x, y, .6, 2.4, 2.4, 1.6, 'gold' if k == 1 else 'gullet')

# ---------------- thorn apple (datura): a spiny green capsule that splits into four valves, black seeds and venom inside
model('poison_plant_pod'); r = bone('body', -1, 0, 0, 0)
b(r, 0, 1, 0, 4.6, 7, 4.6, 'gullet', art='ooze'); b(r, 0, -1.5, 0, 6, 4, 6, 'stem', art='blotch')
for k, (x, y, z) in enumerate(((3.6, 8, 1.5), (-3.6, 5, -1), (1, 9.5, -3.6), (-1.5, 6, 3.6), (0, 11, 0))): b(r, x, y, z, 2.2, 2.2, 2.2, 'seed')
for k in range(4):                               # a valve: four stepped plates that bulge, a thorn row on each; it hinges at its foot
    a = k * 90; ang = math.radians(a); foot = (math.sin(ang) * 3, 0, math.cos(ang) * 3); j = bone('v%d' % k, r, *foot)
    def q(px, py, pz, wx, hy, dz, mat, art=None):
        box(j, px, py, pz, wx, hy, dz, mat, rot=(0, a, 0), at=(0, py, 0), art=art)
    for wd, y, z, h in ((6.4, 0, 4.2, 3.8), (10.2, 3.4, 5.6, 5.6), (8.2, 8.6, 5.0, 4.6), (4.4, 12.8, 3.4, 3.4)):
        q(0, y, z, wd, h, 2.0, 'leaf', 'leaf'); q(0, y, z - 1.4, wd - 1.6, h, .9, 'white')          # green husk outside, pale lining inside
        for s_ in (1, -1): q(s_ * wd * .26, y + h * .35, z + 2.0, 1.0, 1.0, 2.6, 'acid')
    for x, y in ((-2, 4.4), (2.2, 6.8), (-.4, 10)): q(x, y, 3.4, 2.2, 2.2, 1.4, 'seed')

model('poison_plant_seed'); r = bone('body', -1, 0, 0, 0)
b(r, 0, -2, 0, 4, 4, 4, 'seed'); b(r, 0, -1.4, 0, 2.8, 2.8, 5.4, 'venom')
for i, (dx, dy, dz) in enumerate(((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1))): b(r, dx * 3.4, dy * 3.4 - .6, dz * 3.4, 1.2 if not dx else 3.2, 1.2 if not dy else 3.2, 1.2 if not dz else 3.2, 'tooth')

# ---------------- monkshood: the helmet flower, its mouth down and +z
model('poison_plant_hood'); r = bone('body', -1, 0, 0, 0)
b(r, 0, 7, -1, 10, 4, 9, 'bloom', art='leaf'); b(r, 0, 11, -2, 7, 3, 6, 'bloom'); b(r, 0, 13.4, -3, 4, 2.6, 4, 'bloom'); b(r, 0, 3, -4.4, 10, 5, 2.4, 'bloom')
b(r, 0, 4.6, 4.2, 7, 3.2, 2, 'bloom', rot=(24, 0, 0)); b(r, 0, 2.4, 5.4, 3.4, 3, 1.6, 'bloom', rot=(30, 0, 0))
for s in (1, -1): b(r, s * 5.2, 0, .4, 2, 9, 8, 'bloom', art='leaf', rot=(0, s * 8, s * 8)); b(r, s * 2.8, -1.6, 4.6, 2.6, 5, 1.4, 'lilac', rot=(12, s * 14, 0))
b(r, 0, 15.6, -4, 1.4, 4, 1.4, 'stem'); b(r, 0, 6.8, 2.8, 8, 1, 1, 'gold')

# ---------------- a castor leaf: seven fingers, red-purple ribs; it lies along +z from its stalk
model('poison_plant_castor'); r = bone('body', -1, 0, 0, 0)
b(r, 0, -.6, 1.5, 1.6, 1.6, 4, 'lip'); b(r, 0, -.4, 8.5, 12, 1.0, 10, 'leaf', art='leaf')
for deg, ln, wd in ((0, 19, 8.6), (38, 16, 7.6), (-38, 16, 7.6), (78, 12, 6.4), (-78, 12, 6.4)):
    leaf(r, 0, abs(deg) * .006, 6, ln, wd, 'leaf', rot=(0, deg, 0), prof=(.6, 1, .72, .28))
    b(r, 0, .5, 6 + ln * .36, 1.0, .6, ln * .72, 'lip', rot=(0, deg, 0), at=(0, .5, 6))

# ---------------- aloe: eight thick blades, each on its own joint, standing round the middle
model('poison_plant_aloe'); r = bone('body', -1, 0, 0, 0)
b(r, 0, 0, 0, 7, 3, 7, 'aloe'); b(r, 0, 3, 0, 2.4, 10, 2.4, 'aloe', art='lit')
for k in range(6):
    a = math.radians(k * 60); sn, cs = math.sin(a), math.cos(a); j = bone('b%d' % k, r, sn * 2.6, 1, cs * 2.6); long = 1.0 if k % 2 == 0 else .72
    pts = [(sn * o, 1 + y * long, cs * o) for o, y in ((2.6, 0), (4.2, 7.5), (6.4, 14), (7.4, 19.5), (7.2, 24))]
    for i, wd in enumerate((5.4, 4.0, 2.6, 1.3)):
        stalk(j, (pts[i], pts[i + 1]), wd, 'aloe', art='lit' if k % 2 else None)
        if i < 3:
            m = (V(pts[i]) + V(pts[i + 1])) / 2
            for s_ in (1, -1): b(j, m.x + cs * s_ * (wd / 2 + .5), m.y, m.z - sn * s_ * (wd / 2 + .5), 1.1, 1.1, 1.1, 'tooth')

# ---------------- bracken: one frond of five joints, leaflets in pairs, rust-gold spore pads under them
model('poison_plant_frond'); r = bone('f0', -1, 0, 0, 0); prev = r
for k in range(5):
    y = k * 6.4; j = r if k == 0 else bone('f%d' % k, prev, 0, y, 0); prev = j
    b(j, 0, y, 0, 1.6 - k * .2, 6.7, 1.6 - k * .2, 'stem')
    for s in (1, -1):
        ln = (9.5, 10, 8.4, 6.2, 3.8)[k]
        b(j, s * ln / 2, y + 2.2, 0, ln, 2.6, .8, 'leaf', rot=(0, 0, s * 16), at=(0, y + 2.2, 0), art='leaf')
        b(j, s * (ln + 1.2), y + 2.6, 0, 2.6, 1.3, .7, 'leaf', rot=(0, 0, s * 16), at=(0, y + 2.2, 0))
        for i in range(2): b(j, s * ln * (.3 + .36 * i), y + 2.6, .7, 1.3, 1.3, .7, 'gold', rot=(0, 0, s * 16), at=(0, y + 2.2, 0))
b(prev, 0, 32, 0, 3.4, 3.4, 1.8, 'acid')

# ---------------- the lighter plants of a whole garden: a foxglove spire, a hemlock umbel, a nightshade bush
model('poison_plant_spire'); r = bone('foot', -1, 0, 0, 0); m1 = bone('mid', r, 0, 13, 0); m2 = bone('top', m1, 0, 25, 0)
stalk(r, ((0, 0, 0), (0, 13.6, .2)), 2.4); stalk(m1, ((0, 13, .2), (0, 25.6, .6)), 2.0); stalk(m2, ((0, 25, .6), (0, 35, 1.4)), 1.4)
for y, deg, sz in ((12, 0, 1.35), (16, -100, 1.25), (19.5, 80, 1.2), (23.5, -10, 1.15), (27.5, 110, 1.0), (30, -80, .85)):
    bn = r if y < 13 else m1 if y < 25 else m2
    b(bn, 0, y - 1.0 * sz, 3.6, 2.8 * sz, 3.4 * sz, 3.0 * sz, 'lilac', rot=(-12, deg, 0), at=(0, y, 0))
    b(bn, 0, y - 4.6 * sz, 4.8, 4.6 * sz, 3.8 * sz, 4.4 * sz, 'lilac', rot=(-18, deg, 0), at=(0, y, 0), art='spots')
b(m2, .6, 33.6, 1.6, 2.2, 2.6, 2.2, 'lilac'); b(m2, -.4, 36, 1.5, 1.6, 2.2, 1.6, 'acid')
for k in range(3): leaf(r, 0, .4, 0, 12, 6.4, 'leaf', rot=(-22, k * 120 + 40, 0), prof=(.5, 1, .66))
model('poison_plant_umbel'); r = bone('foot', -1, 0, 0, 0); m1 = bone('head', r, 0, 17, 0)
stalk(r, ((0, 0, 0), (0, 17.6, 0)), 2.6, art='blotch')
for x, y, z, rad in ((0, 30, 0, 6.0), (9, 24.5, 3, 4.2), (-8, 26, -4, 4.4)):
    stalk(m1, ((0, 17, 0), (x, y - 1, z)), 1.2, art='blotch')
    b(m1, x, y - .6, z, rad * .95, 1.3, rad * .95, 'white')
    for k in range(3):
        a = k * math.pi * 2 / 3 + .4; b(m1, x + math.cos(a) * rad * .82, y - 1.4, z + math.sin(a) * rad * .82, rad * .56, 1.1, rad * .56, 'white')
for k, (y, deg) in enumerate(((3, 30), (9, 165))): leaf(r, 0, y, 0, 11, 5.4, 'leaf', rot=(-14, deg, 0), thick=.6, prof=(.2, 1, .7, .3))
model('poison_plant_bush'); r = bone('body', -1, 0, 0, 0)
stalk(r, ((0, 0, 0), (0, 8, 0), (-2, 13, 0)), 1.6, art='blotch'); stalk(r, ((0, 5, 0), (5, 10, 2)), 1.1)
for x, y, z, deg, ln in ((0, 4, 0, 20, 11), (0, 6, 0, 140, 11), (0, 8, 0, 265, 10), (-2, 12, 0, 60, 7)):
    leaf(r, x, y, z, ln, ln * .62, 'dleaf' if ln > 9 else 'leaf', rot=(-10, deg, 0), prof=(.5, 1, .5))
for x, y, z in ((5.6, 11, 2.4), (-2.4, 14, .6)):
    b(r, x, y + .4, z, 1.6, 1.8, 1.6, 'gold')
    for k in range(5): b(r, x, y, z + 2.6, 2.2, .9, 3.4, 'bloom', rot=(-14, k * 72, 0), at=(x, y, z))
for x, y, z in ((3, 6.5, 3.4), (-4.4, 6, 1), (1.6, 9, -3.4)): b(r, x, y, z, 3.4, 3.4, 3.4, 'berry', art='gloss')

finish(sys.argv[1], 'magic_kit_draft', 512)
