"""Nail Magic figures, blocky: forged iron nail, forge hammer, staple, studded plate, bent hook nail, and fingernails (claw, sprout, twisted lance; horn and steel). Own designs.
Run: bv/bin/python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
import numpy as np
from mathutils import Vector as V
def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['iron'] = ramp('0E0F15 1C1E27 2C303C 4A5162 79829A B4BCCE')
R['ember'] = ramp('7A1C00 C43606 FF6412 FF9E30 FFD468 FFF6CE')
R['bed'] = ramp('5E2630 8E3C46 BC605E DE8880 F6AC9E FFD6CA')
R['rim'] = ramp('26101A 40192A 62283A 863A4A AA5660 CC8084')
R['steeld'] = ramp('0E1420 1A2438 2C3A54 46587A 6E84A8 9CB0D0')
R['horn'] = ramp('6E5044 A8846C D2B496 EED8BC FFF0DA FFFCF4')
R['tipw'] = ramp('8A8294 BAB2C2 DED8E4 F4F0F8 FFFFFF FFFFFF')
R['steel'] = ramp('1E2636 3C4860 66748E 9EACC4 D8E4F4 FFFFFF')
R['wood'] = ramp('24120A 3E2212 5E361C 82502A AA7440 CC9A62')
plain = L.paint
NAILS = ('bed', 'horn', 'tipw', 'steel', 'rim', 'steeld')
def paint(f, light):
    m = f['mat']
    if m not in ('iron', 'ember', 'wood') + NAILS: return plain(f, light)
    h, w = light.shape; g = seed(f['id'], 'n'); y, x = np.mgrid[0:h, 0:w]; up = h - 1 - y; side = f['side']; over = {}
    if m == 'iron':
        v = .50 + (noise(g, h, w, 4) - .5) * .30 + (g.random((h, w)) - .5) * .12 - .30 * (g.random((h, w)) < .05) + .26 * (y < 1) + .16 * (x == 0) - .24 * (up < 1) - .12 * (x == w - 1); push = 1.05
    elif m == 'ember':
        v = .62 + (noise(g, h, w, 4) - .5) * .5; light = light * 0 + .72; push = .5
    elif m == 'wood':
        v = .50 + (grain(g, h, w, 14, 1.6) - .5) * .7 - .3 * (y % 7 == 0); push = 1.0
    else:
        v = .62 + (grain(g, h, w, 30, 2.4) - .5) * .22; push = .8          # fine ridges along the nail
        if side in ('front', 'back') and w > 3: v += .34 * (np.abs(x - w * .3) < max(1, w * .08)) + .14 * (np.abs(x - w * .66) < 1) - .14 * (x == w - 1)      # the shine of a polished plate
        if side in ('left', 'right'): v -= .10
        if f['art'] == 'moon' and side in ('front', 'back'):
            q = ((x - (w - 1) / 2) / (w * .62)) ** 2 + (up / (h * .62)) ** 2
            over = {(int(a), int(b)): (255, 238, 228) for a, b in zip(*np.where(q < 1))}
    rr = R[m]; k = np.clip(v + (light - .55) * push, 0, .999) * len(rr); out = rr[k.astype(int)].copy()
    for (a, b), c in over.items():
        if 0 <= a < h and 0 <= b < w: out[a, b] = np.array(c) * (.66 + .46 * light[a, b])
    return np.clip(out, 0, 255)
L.paint = paint
L.K = 2

# ---------------------------------------------------------------- a forged iron nail: point at 0, head at the top (40 tall)
model('nail_iron')
b = bone('body', -1, 0, 0, 0)
box(b, 0, 0, 0, 1.2, 3.4, 1.2, 'iron'); box(b, 0, 3, 0, 2.6, 3.4, 2.6, 'iron'); box(b, 0, 6, 0, 4, 3.6, 4, 'iron')
box(b, 0, 9.4, 0, 5.2, 24, 5.2, 'iron'); box(b, 0, 30.6, 0, 5.6, 2.8, 5.6, 'ember'); box(b, 0, 33.4, 0, 6.2, 1.8, 6.2, 'iron')
box(b, 0, 35.2, 0, 13, 3.4, 13, 'iron'); box(b, 0, 38.6, 0, 8.4, 2.6, 8.4, 'iron'); box(b, 0, 41.2, 0, 4, 1, 4, 'ember')

# ---------------------------------------------------------------- the forge hammer: the face that strikes at 0, haft up (54 tall, head 24 x 14 x 16)
model('nail_hammer')
b = bone('body', -1, 0, 0, 0)
box(b, 0, .6, 0, 24, 13, 16, 'iron', art='plate')
for s in (-1, 1): box(b, s * 13, 0, 0, 3.4, 14.4, 17.6, 'iron'); box(b, s * 15, 5, 0, 1.4, 4, 4, 'ember')
box(b, 0, -.4, 0, 18, 1.4, 12, 'ember'); box(b, 0, 13.6, 0, 20, 1.4, 12, 'iron'); box(b, 0, 4, 0, 26, 2, 18.2, 'ember')
box(b, 0, 15, 0, 7, 4, 7, 'iron'); box(b, 0, 19, 0, 4.4, 30, 4.4, 'wood'); box(b, 0, 34, 0, 5.4, 3, 5.4, 'iron'); box(b, 0, 49, 0, 7, 5, 7, 'iron')

# ---------------------------------------------------------------- the staple that holds a foe down: feet at 0, the bar at 16, 22 wide
model('nail_staple')
b = bone('body', -1, 0, 0, 0)
for s in (-1, 1):
    box(b, s * 11.5, 0, 0, 1.4, 1.8, 1.4, 'iron'); box(b, s * 11.5, 1.6, 0, 2.8, 1.8, 2.8, 'iron'); box(b, s * 11.5, 3.2, 0, 4, 6, 4, 'iron')
box(b, 0, 7.6, 0, 28, 3.6, 5, 'iron', art='plate'); box(b, 0, 11, 0, 10, 1.2, 4, 'ember')

# ---------------------------------------------------------------- a plate of the mail: dark iron, four studs and a hot nail head (12 x 14, middle at 0)
model('nail_plate')
b = bone('body', -1, 0, 0, 0)
box(b, 0, -7, 0, 12, 14, 2, 'iron', art='plate'); box(b, 0, -8.6, -.3, 8, 2, 1.6, 'iron')
for sx in (-1, 1):
    for sy in (-1, 1): box(b, sx * 3.8, sy * 4.6 - 1.2, 1.3, 2.4, 2.4, 1.4, 'steel')
box(b, 0, -2.2, 1.4, 4.4, 4.4, 1.8, 'iron'); box(b, 0, -1, 2.6, 2, 2, 1, 'ember')

# ---------------------------------------------------------------- a bent hook nail: head behind at 0, bending over at the top, barbed
def seg(b, p, a, l, w, d, mat, art=None, side=0.0, depth=0.0):
    """a piece from p, `a` degrees from upright toward +z; side and depth move it off the middle line; gives the middle line's end"""
    box(b, p[0] + side, p[1] - .4, p[2] + depth, w, l + .8, d, mat, rot=(a, 0, 0), at=tuple(p), art=art)
    r = math.radians(a); return (p[0], p[1] + l * math.cos(r), p[2] + l * math.sin(r))
model('nail_hook')
b = bone('body', -1, 0, 0, 0)
box(b, 0, 0, 0, 10, 3, 10, 'iron'); box(b, 0, -1.6, 0, 6, 1.8, 6, 'ember')
p = seg(b, (0, 3, 0), 0, 20, 4.6, 4.6, 'iron'); box(b, 0, 4, 0, 5.4, 4, 5.4, 'ember')
for a, l, w in ((22, 6, 4.6), (62, 6, 4.4), (108, 6, 4.2), (152, 6, 3.8), (180, 6, 3)): p = seg(b, p, a, l, w, w, 'iron')
p = seg(b, p, 180, 3, 1.8, 1.8, 'ember'); seg(b, (0, p[1] + 6, p[2]), 130, 7, 2.2, 2.2, 'iron')

# ---------------------------------------------------------------- the claw: a long fingernail, pink bed, pale half moon, dark side walls, white edge, curling toward -z (about 44 tall)
def claw(name, mats, edge):
    model(name)
    b = bone('body', -1, 0, 0, 0)
    p = (0, 0, 0)
    for k, (a, l, w, mat) in enumerate(((0, 9, 8, mats[0]), (-7, 9, 8.6, mats[0]), (-16, 8, 8, mats[0]), (-27, 8, 7, mats[1]), (-39, 7, 5.4, mats[2]), (-52, 5.4, 3, mats[2]))):
        art = 'moon' if k == 0 and mats[0] != 'steel' else None
        seg(b, p, a, l, w * .66, 2.4, mat, art=art, depth=.7)
        for s in (-1, 1): seg(b, p, a, l, w * .2, 2.4, edge if k < 5 else mat, side=s * w * .42, depth=-.3)
        p = seg(b, p, a, l, w * .2, 1.4, mat, depth=-1.2)
    seg(b, p, -64, 3.4, 1.4, 1.2, mats[2])
claw('nail_claw', ('bed', 'horn', 'tipw'), 'rim')
claw('nail_steel', ('steel', 'steel', 'steel'), 'steeld')

# ---------------------------------------------------------------- a sprout of the thicket: the same nail with fewer pieces (34 tall)
model('nail_sprout')
b = bone('body', -1, 0, 0, 0)
p = (0, 0, 0)
for k, (a, l, w, mat) in enumerate(((3, 10, 9, 'bed'), (-12, 9, 9.4, 'bed'), (-30, 8, 7, 'horn'), (-50, 7, 4, 'tipw'))):
    if k < 2:
        for s in (-1, 1): seg(b, p, a, l, w * .2, 2.2, 'rim', side=s * w * .4, depth=-.4)
    p = seg(b, p, a, l, w * (.62 if k < 2 else .9), 2.6, mat, art='moon' if k == 0 else None, depth=.2)
seg(b, p, -64, 4, 1.6, 1.2, 'tipw')

# ---------------------------------------------------------------- five nails of a hand twisted into one lance: root at 0, point at 76
model('nail_lance')
b = bone('body', -1, 0, 0, 0)
def strand(k):
    pts = []
    for i in range(9):
        f = i / 8; r = 9.5 * (1 - f) ** .8 + 1; g = math.radians(k * 72 + f * 250); pts.append(V((r * math.cos(g), f * 68, r * math.sin(g))))
    for i in range(8):
        d = pts[i + 1] - pts[i]; e = V((0, 1, 0)).rotation_difference(d.normalized()).to_euler(); w = 4.4 * (1 - i / 8) + 2.2
        mat = ('bed' if i < 5 else 'horn' if i < 7 else 'tipw') if k % 2 == 0 else ('rim' if i < 3 else 'bed' if i < 6 else 'tipw')
        box(b, pts[i].x, pts[i].y - .5, pts[i].z, w, d.length + 1.2, w * .7, mat, rot=tuple(math.degrees(a) for a in e), at=tuple(pts[i]))
for k in range(5): strand(k)
box(b, 0, 14, 0, 3, 18, 3, 'bed'); box(b, 0, 31, 0, 3.8, 24, 3.8, 'horn'); box(b, 0, 54, 0, 4.2, 14, 4.2, 'tipw'); box(b, 0, 67, 0, 3, 6, 3, 'tipw'); box(b, 0, 72, 0, 1.4, 5, 1.4, 'tipw')

finish(sys.argv[1], 'magic_kit_draft', 512)
