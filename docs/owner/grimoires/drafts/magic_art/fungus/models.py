"""Fungus Magic figures: blocky mushrooms after En Ringard's Mr. Mushroom, spore pods, shelf fungi. Own designs.
Run: bv/bin/python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
L.K = 1.0

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
for k, c in {'stem': '8E6E3E BC9C66 DEC690 F4E4B8 FFF6DA', 'gill': '46331E 6A5232 927650 B89C70 D8C096', 'red': '540A0E 8A141A BE2620 E8422C FF6C46',
             'spot': 'BCB09C D8CEBC EEE8DC FBF8F0 FFFFFF', 'brown': '2A170A 482812 6C4220 92602E B88446', 'black': '100B14 1E1724 322938 4A3E52 66586E',
             'tan': '6E4C28 94703E BE9A62 E2C28C F8E2B2', 'olive': '2C3A10 4A5A1A 6E7E28 98A83E C6D26A', 'teal': '0A5A60 108A84 22C4A2 6AECC0 D4FFEA',
             'glow': 'B07814 E2A828 FFD248 FFEC8E FFFCDC', 'ink': '080506 120C0C 1E1412 2C1E18 3A2A20', 'white': 'C4BCA8 DAD4C4 EEEADC FAF8EE FFFFFF',
             'puff': '8A7A58 B0A07A D2C4A0 ECE2C4 FFFAE8', 'orange': '5A2408 8C3E0C BE6216 E88A26 FFB650', 'mouth': '2A0408 4A0C12 701820 98282C C04A44',
             'bone': '7A7468 A49E8E CAC4B2 E8E4D4 FFFEF4', 'pink': '8A4A42 B86C5E DC9480 F4BCA4 FFE2D0'}.items():
    R[k] = ramp(c)

_paint = L.paint
def paint(f, light):
    art, m = f['art'], f['mat']; h, w = light.shape; y, x = np.mgrid[0:h, 0:w]; g = seed('f', f['id']); up = h - 1 - y
    plain = dict(f); plain['art'] = None
    out = _paint(plain, light)
    r = R[m]; base = lambda v, push=.7: r[(np.clip(v + (light - .5) * push, 0, .999) * len(r)).astype(int)].copy()
    blocky = lambda s: np.kron(g.random((h // s + 2, w // s + 2)), np.ones((s, s)))[:h, :w]
    if art == 'fibre':                              # a stem: long fibres, darker at the foot
        a = np.repeat(g.random((1, w)), h, 0); v = .62 + (a - .5) * .34 + (blocky(2) - .5) * .12 - .20 * (up < 2) + .10 * (y < 1); out = base(v, .8)
    if art == 'cap':                                # a skin in big pixels, a lit top edge, a dark lip
        v = .56 + (blocky(2) - .5) * .30 + (g.random((h, w)) - .5) * .08; v = v + .24 * (y < 1) - .22 * (up < 1) if f['side'] not in ('top', 'bottom') else v + .06; out = base(v, .85)
    if art == 'gill':
        t = x if f['side'] in ('front', 'back') else x
        if f['side'] in ('top', 'bottom'): a = np.arctan2(y - (h - 1) / 2, x - (w - 1) / 2); v = .50 + .30 * (np.floor(a * 26 / (2 * math.pi)).astype(int) % 2) - .14
        else: v = .42 + .34 * (t % 2)
        out = base(v, .5)
    if art == 'lit':                                # it gives its own light
        v = .66 + (blocky(2) - .5) * .4 + .16 * (np.minimum(np.minimum(x, w - 1 - x), np.minimum(y, up)) > 0); light = light * 0 + .5; out = base(v, 0)
    if art == 'rings':                              # a shelf fungus: growth rings from the root outwards
        if f['side'] in ('top', 'bottom'): d = np.hypot((x - (w - 1) / 2) * .8, h - 1 - y if f['side'] == 'bottom' else y)
        else: d = up * 2 + (x % 7 == 0)
        v = .50 + .26 * (np.floor(d / 1.6).astype(int) % 2) + (blocky(2) - .5) * .2; out = base(v, .7)
    if art == 'wart':
        v = .64 + (blocky(2) - .5) * .36 - .30 * (g.random((h, w)) > .93); out = base(v, .9)
    return out
L.paint = paint

def b(bn, x, y, z, w, h, d, mat, rot=(0, 0, 0), at=None, art=None): box(bn, x, y, z, w, h, d, mat, rot=rot, at=at, art=art)

def spots(bn, layers, n, salt, size=2.4):
    """white flecks that lie on a stepped cap: layers = (half width, foot, height)"""
    g = seed('spots', salt)
    half, y, h = layers[-1]; top = y + h
    for i in range(n):
        k = i % len(layers); half, y, h = layers[k]; s = size * (.7 + .6 * g.random())
        side = (i * 7 + salt) % 4; u = (g.random() - .5) * 2 * (half - s); v = y + max(0, (h - s)) * g.random()
        sx, sz = ((u, half + .15), (u, -half - .15), (half + .15, u), (-half - .15, u))[side]
        b(bn, sx, v, sz, s if side < 2 else .5, min(s, h), .5 if side < 2 else s, 'spot')
    for i in range(max(2, n // 3)):
        a = i * 2.4 + salt; q = half * (.2 + .55 * g.random()); b(bn, math.cos(a) * q, top, math.sin(a) * q, size * .9, .5, size * .9, 'spot')

def cap_layers(bn, mat, layers, art='cap'):
    for half, y, h in layers: b(bn, 0, y, 0, half * 2, h, half * 2, mat, art=art)

# ---- the common ones: red amanita, flat brown, young king oyster, a glowing one, the deathcap
model('fungus_red'); r = bone('body', -1, 0, 0, 0)
b(r, 0, 0, 0, 8, 3, 8, 'stem', art='fibre'); b(r, 0, 3, 0, 5.4, 9, 5.4, 'stem', art='fibre'); b(r, 0, 8, 0, 7.4, 1.4, 7.4, 'white')
b(r, 0, 10.4, 0, 15, 1.2, 15, 'gill', art='gill'); C = ((9.5, 11.6, 2.6), (7.8, 14.2, 2.8), (5.0, 17, 2)); cap_layers(r, 'red', C); spots(r, C, 9, 3)
model('fungus_brown'); r = bone('body', -1, 0, 0, 0)
b(r, 0, 0, 0, 5.4, 10, 5.4, 'stem', art='fibre'); b(r, 0, 9, 0, 15, 1.2, 15, 'gill', art='gill'); C = ((9.5, 10.2, 2.2), (7.4, 12.4, 1.6), (4, 14, 1)); cap_layers(r, 'brown', C)
model('fungus_tan'); r = bone('body', -1, 0, 0, 0)
b(r, 0, 0, 0, 8.6, 6, 8.6, 'stem', art='fibre'); b(r, 0, 6, 0, 7, 6, 7, 'stem', art='fibre'); b(r, 0, 11, 0, 9, 1.4, 9, 'gill', art='gill'); cap_layers(r, 'tan', ((6.2, 12.4, 2), (4.4, 14.4, 1.8)))
model('fungus_glow'); r = bone('body', -1, 0, 0, 0)
b(r, 0, 0, 0, 5, 2, 5, 'teal'); b(r, 0, 2, 0, 3.4, 9, 3.4, 'white', art='fibre'); b(r, 0, 9.6, 0, 11, 1.2, 11, 'teal', art='lit'); C = ((6.6, 10.8, 2.6), (5, 13.4, 2), (2.8, 15.4, 1.2)); cap_layers(r, 'teal', C)
for i in range(8):
    half, y, h = C[i % 2]; a = i * 2.4; u = math.sin(a) * (half - 1.4); side = i % 4
    sx, sz = ((u, half + .15), (u, -half - .15), (half + .15, u), (-half - .15, u))[side]; b(r, sx, y + .3, sz, 1.6 if side < 2 else .5, 1.6, .5 if side < 2 else 1.6, 'glow', art='lit')
model('fungus_death'); r = bone('body', -1, 0, 0, 0)
b(r, 0, 0, 0, 8.4, 3.4, 8.4, 'white', art='cap'); b(r, 0, 3.4, 0, 6.6, 1.2, 6.6, 'white')
for s in (1, -1): b(r, s * 3.6, 3, 0, 1.2, 3, 4, 'white', rot=(0, 0, -s * 18)); b(r, 0, 3, s * 3.6, 4, 2.4, 1.2, 'white', rot=(s * 18, 0, 0))
b(r, 0, 4, 0, 3.8, 12, 3.8, 'white', art='fibre'); b(r, 0, 12, 0, 6.6, 1, 6.6, 'white'); b(r, 0, 11, 0, 7.6, 1.2, 7.6, 'white', art='wart')
b(r, 0, 15, 0, 13, 1, 13, 'white', art='gill'); C = ((7.6, 16, 1.8), (6.4, 17.8, 1.8), (4.2, 19.6, 1.6), (2, 21.2, .8)); cap_layers(r, 'olive', C)

def eye(bn, x, y, z, w=1.6, h=2.4):
    b(bn, x, y, z, w, h, .6, 'ink'); b(bn, x - w * .18, y + h * .55, z + .3, w * .4, h * .28, .3, 'spot')

# ---- Heavy Mr. Mushroom: old, tired, black, its cap sagging, drooping brows and a long moustache
model('fungus_heavy'); r = bone('body', -1, 0, 0, 0)
b(r, 0, 0, 0, 14, 4, 14, 'tan', art='fibre'); b(r, 0, 4, 0, 11, 9, 11, 'tan', art='fibre')
b(r, 0, 12, 0, 19, 1.6, 19, 'gill', art='gill'); C = ((13, 13.6, 3), (11, 16.6, 3), (8, 19.6, 2.4), (4.4, 22, 1.4)); cap_layers(r, 'black', C); spots(r, C[:2], 7, 11, 3.2)
for i in range(16):                                   # the sagging rim
    a = i * math.pi / 8; c, s = math.cos(a), math.sin(a); k = 12.6 / max(abs(c), abs(s)); x, z = c * k, s * k
    if s > .8 and abs(c) < .5: continue
    b(r, x, 10.8 + (i % 3) * .6, z, 3.2, 3.4, 3.2, 'black', art='cap')
for s in (1, -1):
    eye(r, s * 2.6, 6.8, 5.8, 2.2, 1.2); b(r, s * 2.6, 8, 5.9, 3, 1, 1, 'brown')          # the lids half down
    b(r, s * 3.2, 9.4, 5.9, 4.2, 1.3, 1.2, 'white', rot=(0, 0, -s * 17))
    b(r, s * 2.2, 4.0, 6.0, 4, 1.4, 1.2, 'white', rot=(0, 0, -s * 14)); b(r, s * 4.8, 2.4, 6.0, 1.6, 2.6, 1.2, 'white', rot=(0, 0, s * 8))
b(r, 0, 5.2, 6, 2.2, 2.2, 1.6, 'pink'); b(r, 0, 2.8, 5.7, 2.4, 1, .6, 'ink')

# ---- Talking Mr. Mushroom: an amanita with a stern face, brows, nose and a jaw that moves
model('fungus_talk'); r = bone('body', -1, 0, 0, 0)
b(r, 0, 0, 0, 12, 3, 12, 'stem', art='fibre'); b(r, 0, 3, 0, 10, 10, 10, 'stem', art='fibre')
b(r, 0, 12.6, 0, 17, 1.4, 17, 'gill', art='gill'); C = ((11, 14, 3), (9, 17, 3), (6, 20, 2.4)); cap_layers(r, 'red', C); spots(r, C, 11, 5, 2.8)
for s in (1, -1):
    eye(r, s * 2.4, 8.2, 5.2, 1.8, 2.4); b(r, s * 2.6, 10.8, 5.4, 3.8, 1.2, 1, 'brown', rot=(0, 0, s * 18))
    b(r, s * 3.9, 6.6, 5.1, 1.4, 1, .5, 'pink')
b(r, 0, 6.6, 5.6, 1.8, 2.8, 1.8, 'stem'); b(r, 0, 4.6, 5.05, 5, 1.8, .4, 'mouth')
j = bone('jaw', r, 0, 4.6, 4); b(j, 0, 3.2, 5.3, 5.6, 1.5, 1.2, 'stem'); b(j, 0, 1.4, 5.0, 3.4, 1.8, 1.2, 'stem')

# ---- Running Mr. Mushroom: a Russula with a wide dish of a cap to ride on, a broad smile, arms and legs
model('fungus_runner'); r = bone('body', -1, 0, 10, 0)
b(r, 0, 6, 0, 11, 9, 11, 'stem', art='fibre'); b(r, 0, 5, 0, 9, 1.2, 9, 'stem')
b(r, 0, 14.6, 0, 15, 1, 15, 'gill', art='gill'); cap_layers(r, 'brown', ((10, 15.6, 2.2),))
for s in (1, -1):                                     # the raised white rim of the dish
    b(r, s * 10.4, 16.4, 0, 2.4, 2.4, 21, 'white', art='cap'); b(r, 0, 16.4, s * 10.4, 19, 2.4, 2.4, 'white', art='cap')
b(r, 0, 17.6, 0, 9, .8, 9, 'black', art='cap')
for s in (1, -1):
    eye(r, s * 2.6, 10, 5.8, 1.8, 2.8); b(r, s * 3.6, 8.2, 5.8, 1.6, 1.2, .5, 'pink')
    b(r, s * 2.8, 8.6, 5.9, 1.2, 1.2, .6, 'ink')
b(r, 0, 7.6, 5.9, 4.6, 1.4, .6, 'ink'); b(r, 0, 7.7, 6.1, 3, .7, .5, 'mouth')
for s, n in ((1, 'L'), (-1, 'R')):
    a = bone('arm' + n, r, s * 5.4, 11, 0); b(a, s * 8, 10, 0, 6, 2.2, 2.2, 'stem'); b(a, s * 11.4, 9.6, 0, 3, 3, 3, 'stem')
    g = bone('leg' + n, r, s * 3, 5.6, 0); b(g, s * 3, 1.4, 0, 2.8, 4.6, 2.8, 'stem'); b(g, s * 3, 0, 1.2, 3.4, 1.8, 5, 'stem')

# ---- Towering Mr. Mushroom: a giant king oyster with a face, arms that slam and legs planted wide
model('fungus_giant'); r = bone('body', -1, 0, 8, 0)
b(r, 0, 6, 0, 14, 8, 13, 'stem', art='fibre'); b(r, 0, 14, 0, 12, 10, 11, 'stem', art='fibre'); b(r, 0, 24, 0, 10.4, 7, 9.6, 'stem', art='fibre')
b(r, 0, 29.6, 0, 19, 1.8, 19, 'gill', art='gill'); C = ((13.4, 31.4, 3.4), (12, 34.8, 2.8), (9, 37.6, 2), (5, 39.6, 1.2)); cap_layers(r, 'tan', C)
for i in range(10):
    a = i * 2.4; q = 3 + (i * 37 % 7); b(r, math.cos(a) * q, 39.6 if q < 5 else 37.6 + 2 if q < 9 else 37.6, math.sin(a) * q, 2.2, .7, 2.2, 'brown')
for s in (1, -1):
    eye(r, s * 2.6, 21, 5.7, 2.2, 3); b(r, s * 2.8, 24.6, 5.8, 4.4, 1.4, 1.2, 'brown', rot=(0, 0, s * 24))
b(r, 0, 15.6, 5.8, 4, 3.6, .8, 'ink'); b(r, 0, 16.2, 6.1, 2.4, 2, .6, 'mouth')
for s, n in ((1, 'L'), (-1, 'R')):
    a = bone('arm' + n, r, s * 6, 22, 0); b(a, s * 9.6, 20.4, 0, 9, 4.2, 4.2, 'stem', art='fibre'); b(a, s * 6.6, 20, 0, 3.6, 5, 5, 'stem')
    f = bone('fore' + n, a, s * 13.6, 22.4, 0); b(f, s * 17.4, 20.6, 0, 8.6, 3.8, 3.8, 'stem', art='fibre'); b(f, s * 23.6, 19, 0, 6.4, 7, 7, 'stem', art='fibre')
    for k in (-2, 0, 2): b(f, s * 27.4, 20, k, 1.6, 4.4, 1.6, 'stem')
    g = bone('leg' + n, r, s * 4.4, 8, 0); b(g, s * 5.6, 3, 0, 5.4, 6, 5.4, 'stem', art='fibre', rot=(0, 0, s * 16), at=(s * 4.4, 8, 0)); b(g, s * 7, 0, 1, 7, 3, 8.4, 'stem', art='fibre')

# ---- a puffball, warted all over
model('fungus_puff'); r = bone('body', -1, 0, 6, 0)
b(r, 0, 1.6, 0, 9.4, 9.4, 9.4, 'puff', art='wart')
for s in (1, -1): b(r, s * 5.2, 3.1, 0, 1.2, 6.4, 6.4, 'puff', art='wart'); b(r, 0, 3.1, s * 5.2, 6.4, 6.4, 1.2, 'puff', art='wart')
b(r, 0, 11, 0, 6.4, 1.2, 6.4, 'puff', art='wart'); b(r, 0, .4, 0, 6, 1.2, 6, 'puff', art='wart')
for i in range(12):
    a = i * 2.39996; u = 1 - 2 * (i + .5) / 12; q = math.sqrt(1 - u * u); d = (math.cos(a) * q, u, math.sin(a) * q); k = 6.0 / max(abs(c) for c in d)
    b(r, d[0] * k, 6.3 + d[1] * k - .8, d[2] * k, 1.6, 1.6, 1.6, 'white')

# ---- one pointed flap of a puffball's skin when it splits, hinged at its root, pointing +z
model('fungus_flap'); r = bone('body', -1, 0, 0, 0)
b(r, 0, 0, 5.4, 6.4, 1.6, 6, 'puff', art='wart'); b(r, 0, 0, 9.6, 4.4, 1.4, 3, 'puff', art='wart'); b(r, 0, 0, 12, 2.2, 1.2, 2.2, 'puff', art='wart'); b(r, 0, 1.6, 5.4, 4.6, .6, 5, 'tan', art='cap')

# ---- the spore pod: a hard brown husk set with spikes, lit from its cracks
model('fungus_pod'); r = bone('body', -1, 0, 0, 0)
b(r, 0, -4, 0, 8, 8, 8, 'brown', art='wart'); b(r, 0, -5, 0, 5.4, 10, 5.4, 'brown', art='wart'); b(r, 0, -2.7, 0, 10, 5.4, 5.4, 'brown', art='wart'); b(r, 0, -2.7, 0, 5.4, 5.4, 10, 'brown', art='wart')
for s in (1, -1):
    b(r, s * 6.4, -1, 0, 3, 2, 2, 'orange'); b(r, 0, -1, s * 6.4, 2, 2, 3, 'orange'); b(r, 0, s * 6.4 - 1.5, 0, 2, 3, 2, 'orange')
    for t in (1, -1): b(r, s * 4.3, t * 3.3 - .7, 0, .6, 1.4, 1.4, 'glow', art='lit'); b(r, 0, t * 3.3 - .7, s * 4.3, 1.4, 1.4, .6, 'glow', art='lit'); b(r, s * 4.6, -1, t * 4.6, 2.4, 2, 2.4, 'orange', rot=(0, 45, 0))

# ---- a shelf fungus, banded, its root at the back (-z)
model('fungus_shelf'); r = bone('body', -1, 0, 0, 0)
b(r, 0, 0, 3, 14, 2.4, 6, 'tan', art='rings'); b(r, 0, 0, 7, 10, 2, 3, 'tan', art='rings'); b(r, 0, 2.4, 2.4, 10, 1.6, 4.8, 'brown', art='rings')
b(r, 0, 4, 1.6, 6, 1.2, 3.2, 'brown', art='rings'); b(r, 0, -.8, 3, 11, .8, 5, 'white', art='gill'); b(r, 0, .2, 8.8, 7, 1.4, .8, 'spot'); b(r, 0, .2, 6, 14.4, 1.2, .8, 'spot')

# ---- a morel: a tall pale stalk and a high pitted bell of a cap, what stands in the spore cloud
model('fungus_morel'); r = bone('body', -1, 0, 0, 0)
b(r, 0, 0, 0, 6, 2.4, 6, 'stem', art='fibre'); b(r, 0, 2.4, 0, 4.4, 9, 4.4, 'stem', art='fibre')
M = ((5.0, 9.4, 3.2), (6.0, 12.6, 4.4), (5.0, 17, 3.6), (3.6, 20.6, 2.8), (2.0, 23.4, 1.8)); cap_layers(r, 'brown', M, 'wart')
g = seed('morel', 1)
for half, y, h in M[:4]:
    for side in range(4):
        for k in range(2):
            u = (-.5 + k + (g.random() - .5) * .3) * half * .95; v = y + .3 + g.random() * max(0, h - 2.2); e = half + .1
            sx, sz = ((u, e), (u, -e), (e, u), (-e, u))[side]; b(r, sx, v, sz, 1.8 if side < 2 else .4, 1.9, .4 if side < 2 else 1.8, 'ink')

# ---- a small skull, for what the deathcaps breathe out
model('fungus_skull'); r = bone('body', -1, 0, 0, 0)
b(r, 0, 2, 0, 8, 6, 7, 'bone', art='cap'); b(r, 0, 8, -.4, 6, 1, 5.6, 'bone'); b(r, 0, 0, .8, 5, 2.2, 5, 'bone')
for s in (1, -1): b(r, s * 2, 3.6, 3.4, 2.4, 2.4, .6, 'ink'); b(r, s * 2, 4.2, 3.75, 1, 1, .3, 'glow', art='lit'); b(r, s * 1, 0, 3.25, .5, 1.8, .4, 'ink')
b(r, 0, 2.6, 3.4, 1, 1.2, .6, 'ink')

finish(sys.argv[1], 'magic_kit_draft', 512)

# painted swatches below the figures: four pixel clouds (64x64 at y 384), a wisp band (256), an ember (320), the white spot (448,448)
import numpy as np
from PIL import Image
out = sys.argv[1] + '/magic_kit_draft.png'; im = np.array(Image.open(out).convert('RGBA')); assert not im[384:, :, 3].any()
g = np.random.default_rng(23); pal = ramp('6E6A60 8A857A A6A094 BEB8AC D4CFC4 E8E4DA F8F5EC')
def cloud(k):
    # one soft body: a few broad lobes merged, lit from above, edges torn into pixels and short tongues
    y, x = np.mgrid[0:32, 0:32] + .5
    def noise(c): return np.kron(g.random((32 // c, 32 // c)), np.ones((c, c)))
    wx = x + (noise(4) - .5) * 5 + np.sin(y * .45 + k) * 1.6; wy = y + (noise(4) - .5) * 4 + np.sin(x * .38 + 2 * k) * 1.4
    f = np.zeros((32, 32))
    for cx, cy, r in [(16, 17, 9.5), (10.5, 19, 6.5), (21.5, 18, 6.8), (13, 11.5, 6), (20, 11, 5.2)]:
        cx += g.uniform(-1.5, 1.5); cy += g.uniform(-1.5, 1.5); f += np.clip(1 - np.hypot(wx - cx, wy - cy) / (r * 1.25), 0, 1) ** 1.5
    above = np.roll(f, 3, 0); v = .50 + (f - above) * .55 - (y - 16) / 55 + (noise(2) - .5) * .22 + (noise(4) - .5) * .18
    c = pal[(np.clip(v, 0, .999) * len(pal)).astype(int)]
    h = np.clip((f - .10) / .45 + (noise(2) - .5) * .7, 0, 1); a = np.where(h > .06, 70 + 185 * h, 0)
    a[[0, -1]] = 0; a[:, [0, -1]] = 0
    up = lambda q: np.kron(q, np.ones((2, 2) + (1,) * (q.ndim - 2)))
    im[384:448, k * 64:k * 64 + 64, :3] = up(c); im[384:448, k * 64:k * 64 + 64, 3] = up(a)
for k in range(4): cloud(k)
# mycelium: crooked white hyphae across the band (u along), and a round spore
im[384:448, 256:320] = 0
for k in range(7):
    y = 32.0 + (k - 3) * 3
    for x in range(64):
        y = np.clip(y + g.uniform(-2.4, 2.4) + (32 - y) * .12, 5, 58); w = 4 if k in (2, 3, 4) else 2
        im[384 + int(y) - w // 2:384 + int(y) + (w + 1) // 2, 256 + x] = (250, 246, 232, 255) if k != 3 else (255, 255, 250, 255)
        if g.random() < .09:
            d = 1 if g.random() < .5 else -1
            for j in range(int(g.integers(4, 11))): im[384 + int(np.clip(y + d * j, 0, 62)), 256 + min(63, x + j // 2)] = (216, 208, 184, 255)
yy, xx = np.mgrid[0:16, 0:16] + .5; d = np.hypot(xx - 8, yy - 8)
sp = np.zeros((16, 16, 4), np.uint8); sp[d < 7] = (168, 160, 120, 255); sp[d < 5.2] = (240, 232, 180, 255); sp[np.hypot(xx - 6, yy - 6) < 2.4] = (255, 255, 236, 255)
im[384:400, 320:336] = sp
im[448:464, 448:464] = 255
Image.fromarray(im).save(out, optimize=True)
