"""Minecraft-like pixel blocks and things for Transmutation Magic: the materials that turn into one another, iron spikes, a lead weight, a copper bolt, brass links, blocky flowers and the pieces of the alchemist's plate.
Built, lit and baked in Blender through spell_lib. Run: python -W ignore models.py out     1 unit = 1 pixel, 16 = one block; things with a front have it to +z, long things point along +y."""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender')
import numpy as np, spell_lib
from spell_lib import *
spell_lib.K = 1
def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
for k, c in {'stone': '3A3A40 57575E 72727A 8C8C92 A8A8AC C4C4C6', 'iron': '4A4E58 747A86 A4A9B2 CBCED4 E6E8EC FFFFFF', 'copper': '4A1C0E 7E341A B45028 E0763E F8A066 FFD0A0',
             'verd': '0C3A36 176058 278A78 45B498 7ED8BC C4F8E0', 'brass': '3E2606 6E4A0C A8781A DCAA2E F8D45C FFF4B0', 'lead': '14161E 252A38 3A4256 525C74 6E7A94 98A4BC',
             'rubber': '08070A 141116 221C24 342A36 4C3E4E 74607A', 'salt': '9C94A0 C4BCC6 E0DAE0 F2EEF0 FFFAFA FFFFFF', 'sand': '8A6432 B08A4C D0AC6C E6C888 F4DEA4 FFF2C8',
             'dirt': '2E1A0E 4A2C18 6A4224 8A5A32 A87444 C49060', 'grass': '1C3A10 2E5A18 437C22 5C9C30 7CBC44 A4DC60', 'curse': '0E0418 1E0A30 34124E 561E78 8A38B0 D070F0',
             'red': '520810 8A1018 C41E22 F04038 FF7A68 FFC0B0', 'pink': '701C48 A83068 E0508C FF82B0 FFB4D0 FFE4EE', 'white': '8A90A0 B8BECC DCE0E8 F0F2F6 FFFFFF FFFFFF',
             'yellow': '7A4A00 B87C04 ECAC10 FFD430 FFEC70 FFFBC0', 'leaf': '0E2C12 1C4A1E 2E6C2A 479038 6CB84C 9CDC70', 'leather': '2A160E 4A2A18 6E4426 946238 BC8A54 E0B078',
             'steel': '181C26 2C323E 464E5E 6A7486 98A2B4 D8DEE8', 'pinksalt': '7A3450 AE5470 D8808E F0ACAE FFD4CC FFF4EE', 'ice': '706C78 9C989E C8C6CA ECEAEC FBFAF9 FFFFFF', 'saltg': '7C7690 A8A2B6 CCC6D2 E6E2E8 F6F2F4 FFFFFF'}.items(): R[k] = ramp(c)

_paint = spell_lib.paint
def mc(f, light):
    """one face in pixels, as a block of the game has them"""
    art = f['art']
    if not art or not art.startswith('mc_'): return _paint(f, light)
    h, w = light.shape; g = seed(f['id']); y, x = np.mgrid[0:h, 0:w]; up = h - 1 - y; m, side = f['mat'], f['side']; a = art[3:]
    edge = np.minimum(np.minimum(x, w - 1 - x), np.minimum(y, up)); n = g.random((h, w)); n2 = np.kron(g.random((h // 2 + 1, w // 2 + 1)), np.ones((2, 2)))[:h, :w]
    bev = .16 * ((y == 0) | (x == 0)) - .20 * ((up == 0) | (x == w - 1)); v = .52 + (n - .5) * .16 + (n2 - .5) * .18
    if a == 'stone': v += -.2 * ((n2 > .82) & (y % 3 == 0)) + .16 * ((n2 < .16) & (y % 4 == 1))
    if a == 'cobble':
        pts = g.random((11, 2)) * (h, w); d = np.sort(np.stack([np.hypot((y - p + h / 2) % h - h / 2, (x - q + w / 2) % w - w / 2) for p, q in pts]), 0)
        who = np.argmin(np.stack([np.hypot((y - p + h / 2) % h - h / 2, (x - q + w / 2) % w - w / 2) for p, q in pts]), 0); v = .40 + g.random(11)[who] * .34 + (n - .5) * .12 - .34 * (d[1] - d[0] < 1.1)
    if a == 'metal': v = .60 + (n - .5) * .08 + .22 * (y % 4 == 1) - .20 * (y % 4 == 3) + bev * 1.6 + .2 * ((x + y) % 23 < 3)
    if a == 'panel':                # copper and its green: four riveted plates
        q = max(4, w // 2); p, r = x % q, y % q; v = .55 + (n2 - .5) * .26 + .20 * ((r == 0) | (p == 0)) - .28 * ((r == q - 1) | (p == q - 1)) + .26 * (((p == 1) | (p == q - 3)) & ((r == 1) | (r == q - 3)))
    if a == 'gold': v = .56 + (n - .5) * .10 + bev * 1.5 + .28 * (((x + y) % 13 < 2) & (edge > 1)) - .16 * ((edge == 2))
    if a == 'dull': v = .50 + (n2 - .5) * .34 + bev - .22 * ((n > .93)) + .18 * (n < .05)
    if a == 'rubber': p, r = x % 4, y % 4; v = .34 + (n - .5) * .06 + .34 * ((p == 1) & (r == 1)) + .16 * ((p == 2) & (r == 1)) - .2 * ((p == 2) & (r == 2)) + bev
    if a == 'salt': v = .70 + (n2 - .5) * .42 + .24 * (n > .90) - .34 * ((n < .08) & (edge > 0)) - .14 * (up == 0) - .38 * (edge == 0) - .18 * (np.abs((x - y * .6) % 11 - 5) < .6) * (n2 > .35)
    if a == 'sand': v = .60 + (n - .5) * .40 + (n2 - .5) * .10 - .16 * ((n > .9))
    if a == 'dirt': v = .48 + (n - .5) * .46 + (n2 - .5) * .2
    if a == 'grass':
        v = .52 + (n - .5) * .52 + (n2 - .5) * .16
        if side != 'top':
            fringe = 3 + (g.random(w) * 3).astype(int); green = y < fringe[x % w]; ramp_ = R['dirt']; k = np.clip(v + (light - .5) * .8, 0, .999); out = ramp_[(k * len(ramp_)).astype(int)].copy().astype(float)
            gr = R['grass'][(k * 6).astype(int)]; out[green] = gr[green]; return out if side != 'bottom' else ramp_[(k * 6).astype(int)].copy().astype(float)
    if a == 'curse': r = np.hypot(x - (w - 1) / 2, y - (h - 1) / 2); v = .24 + (n2 - .5) * .3 + .6 * (np.abs(x - y) < 2) + .6 * (np.abs(x + y - w + 1) < 2) - .3 * (r < 2.5)
    if a == 'flat': v = .58 + (n - .5) * .2 + bev
    ramp_ = R[m]; k = np.clip(v + (light - .5) * .8, 0, .999); return ramp_[(k * len(ramp_)).astype(int)].copy().astype(float)
spell_lib.paint = mc

def bx(b, x, y, z, w, h, d, mat, art='flat', rot=(0, 0, 0), at=None): box(b, x, y, z, w, h, d, mat, rot=rot, at=at, art='mc_' + art)
def start(name): model('transmutation_' + name); return bone('root', -1, 0, 0, 0)

# ---- the materials, a full block each and as a slab of ground (middle at 0)
for name, mat, art in (('grass', 'grass', 'grass'), ('stone', 'stone', 'stone'), ('cobble', 'stone', 'cobble'), ('iron', 'iron', 'metal'), ('copper', 'copper', 'panel'), ('verd', 'verd', 'panel'), ('brass', 'brass', 'gold'),
                       ('lead', 'lead', 'dull'), ('rubber', 'rubber', 'rubber'), ('salt', 'saltg', 'salt'), ('sand', 'sand', 'sand'), ('dirt', 'dirt', 'dirt'), ('curse', 'curse', 'curse')):
    r = start(name); bx(r, 0, -8, 0, 16, 16, 16, mat, art)
for name, mat, art in (('grasstile', 'grass', 'grass'), ('stonetile', 'stone', 'stone'), ('irontile', 'iron', 'metal'), ('salttile', 'saltg', 'salt'), ('sandtile', 'sand', 'sand'), ('rubbertile', 'rubber', 'rubber')):
    r = start(name); bx(r, 0, -2, 0, 16, 4, 16, mat, art)

# ---- an iron spike out of the ground (foot at 0, 32 high)
r = start('spike'); y = 0
for s, h in ((9, 6), (7.4, 7), (5.8, 7), (4.2, 5), (2.8, 4), (1.4, 3)):
    bx(r, 0, y, 0, s, h, s, 'steel', 'flat'); y += h
# ---- a rod of the iron rain (middle at 0, point down)
r = start('rod'); bx(r, 0, -8, 0, 3.4, 18, 3.4, 'steel', 'flat'); bx(r, 0, 10, 0, 5, 2, 5, 'steel', 'flat')
bx(r, 0, -12, 0, 2.6, 4, 2.6, 'steel', 'flat'); bx(r, 0, -15, 0, 1.4, 3, 1.4, 'steel', 'flat')

# ---- the lead weight: a heavy block with a ring to hang it by (foot at 0)
r = start('weight'); bx(r, 0, 0, 0, 15, 4, 15, 'lead', 'dull'); bx(r, 0, 4, 0, 13, 8, 13, 'lead', 'dull'); bx(r, 0, 12, 0, 10, 3, 10, 'lead', 'dull')
for s in (-1, 1): bx(r, s * 3.5, 15, 0, 2.4, 5, 2.4, 'steel', 'flat')
bx(r, 0, 20, 0, 9.4, 2.4, 2.4, 'steel', 'flat')
for s in (-1, 1): bx(r, 0, 6, s * 6.8, 9, 4, .8, 'steel', 'flat'); bx(r, s * 6.8, 6, 0, .8, 4, 9, 'steel', 'flat')

# ---- the copper bolt: square shaft, a broad stepped head, four fins (points +y, middle at 0)
r = start('bolt'); bx(r, 0, -14, 0, 4, 22, 4, 'copper', 'panel'); y = 8
for s, h in ((12, 3), (9, 3), (6, 3), (3.4, 3), (1.6, 2)):
    bx(r, 0, y, 0, s, h, s, 'copper', 'gold' if s > 4 else 'flat'); y += h
for s in (-1, 1):
    bx(r, s * 4.5, -15, 0, 6, 8, 1.2, 'verd', 'panel', rot=(0, 0, s * 18)); bx(r, 0, -15, s * 4.5, 1.2, 8, 6, 'verd', 'panel', rot=(-s * 18, 0, 0))
bx(r, 0, -3, 0, 6, 2, 6, 'verd', 'panel')

# ---- one link of the brass whip (long along +y, 12 long) and the barbed tip
r = start('link'); bx(r, 0, -5, 0, 5, 10, 5, 'brass', 'gold'); bx(r, 0, -6.4, 0, 7, 2, 7, 'brass', 'gold')
r = start('tip'); bx(r, 0, -6, 0, 6, 6, 6, 'brass', 'gold'); y = 0
for s, h in ((10, 3), (7, 3), (4.4, 4), (2, 4)): bx(r, 0, y, 0, s, h, 2.6, 'brass', 'gold'); y += h

# ---- a cluster of cubic salt crystals (foot at 0)
r = start('crystal')
for x, y, z, s, a in ((0, -2, 0, 10, (0, 45, 20)), (5, -2, 2, 7, (15, 20, -30)), (-5, -2, -1, 7, (-10, 60, 34)), (1, 6, -3, 6, (30, 45, -14)), (-2, -2, 5, 5, (-35, 10, 14))):
    bx(r, x, y, z, s, s, s, 'ice', 'salt', rot=a)

# ---- an alchemic blade: brass guard, iron edge (grip at 0, points +y)
r = start('blade'); bx(r, 0, -9, 0, 3, 3, 3, 'brass', 'gold', rot=(0, 45, 0)); bx(r, 0, -6, 0, 2, 7, 2, 'leather'); bx(r, 0, 1, 0, 11, 2.6, 3, 'brass', 'gold')
for s in (-1, 1): bx(r, s * 6, 2, 0, 2, 4, 2.4, 'brass', 'gold')
y = 3.6
for s, h in ((5, 9), (4.4, 9), (3.4, 3), (2.2, 3), (1, 2)): bx(r, 0, y, 0, s, h, 1.4, 'steel', 'flat'); y += h
bx(r, 0, 5, 0, 1.2, 15, 2, 'brass', 'gold')

# ---- blocky flowers as the game grows them (foot at 0, about 16 high)
def stalk(r):
    bx(r, 0, 0, 0, 1.6, 10, 1.6, 'leaf'); bx(r, 2.6, 2, 0, 4.4, 1.4, 2.4, 'leaf', rot=(0, 0, 30)); bx(r, -2.6, 4, 0, 4.4, 1.4, 2.4, 'leaf', rot=(0, 0, -34))
r = start('poppy'); stalk(r)
for dx, dz in ((3, 0), (-3, 0), (0, 3), (0, -3)): bx(r, dx, 10, dz, 5.4 if dz == 0 else 6, 3.4, 6 if dz == 0 else 5.4, 'red')
bx(r, 0, 10, 0, 4, 3, 4, 'curse', 'dull')
r = start('tulip'); stalk(r); bx(r, 0, 9, 0, 7, 4, 7, 'pink')
for dx in (-1, 1):
    for dz in (-1, 1): bx(r, dx * 2.6, 13, dz * 2.6, 3, 5, 3, 'pink')
r = start('daisy'); stalk(r)
for k in range(8):
    a = k * math.pi / 4; bx(r, math.cos(a) * 5, 10.4 + .2 * (k % 2), math.sin(a) * 5, 6, 1.6, 3.4, 'white', rot=(0, -math.degrees(a), 0))
bx(r, 0, 10, 0, 5, 3.4, 5, 'yellow')

# ---- the Alchemist's Gilded Plate: eleven pieces round a body 32 high (feet at 0, front +z)
def plate(r, x, y, z, w, h, d, mat='brass'): bx(r, x, y, z, w, h, d, mat if mat == 'brass' else 'steel', 'gold' if mat == 'brass' else 'flat')
r = start('helm'); plate(r, 0, 30, 0, 10, 3, 10); plate(r, 0, 26, -4.6, 10, 4, 1.4, 'iron'); plate(r, 0, 33, 0, 2, 3, 9, 'iron')
for s in (-1, 1): plate(r, s * 4.6, 24.6, 0, 1.4, 6, 8, 'iron'); plate(r, s * 6, 30, 0, 2.4, 5, 2.4)
r = start('chest'); plate(r, 0, 15, 2.6, 10, 9.4, 1.8); plate(r, 0, 17, 3.8, 4, 5, 1.2, 'iron'); plate(r, 0, 23, 2.4, 12, 1.8, 2.4, 'iron')
r = start('back'); plate(r, 0, 15, -2.6, 10, 9.4, 1.8); plate(r, 0, 16, -3.8, 3, 8, 1, 'iron')
r = start('belt'); plate(r, 0, 11.6, 0, 10, 3, 6, 'iron'); plate(r, 0, 8, 3, 5, 4, 1.4); plate(r, 0, 8, -3, 5, 4, 1.4)
for s, n in ((1, 'right'), (-1, 'left')):
    r = start('shoulder' + n); plate(r, s * 7.4, 21.6, 0, 6.4, 3.6, 7); plate(r, s * 9.4, 24.6, 0, 3.6, 2.2, 5.4, 'iron'); plate(r, s * 9, 19, 0, 3.4, 2.8, 6)
    r = start('arm' + n); plate(r, s * 6.2, 12, 0, 6, 7, 6); plate(r, s * 6.2, 17.4, 0, 6.8, 1.4, 6.8, 'iron'); plate(r, s * 6.2, 12, 0, 6.8, 1.4, 6.8, 'iron')
    r = start('leg' + n); plate(r, s * 2.4, 3.4, 0, 5.4, 7, 5.8); plate(r, s * 2.4, 8.4, 2.8, 4, 3.4, 1.4, 'iron')
r = start('boots')
for s in (-1, 1): plate(r, s * 2.4, -.2, .6, 5.6, 3.6, 7, 'iron'); plate(r, s * 2.4, 3, 0, 6, 1.2, 6)

finish(sys.argv[1], 'magic_kit_draft', 512)
