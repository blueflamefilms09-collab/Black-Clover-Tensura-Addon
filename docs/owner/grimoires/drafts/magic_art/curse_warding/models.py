"""Blocky figures of Curse-Warding Magic, built, lit and baked in Blender through spell_lib (front +z, up +y)."""
import sys; sys.path.insert(0,'/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
def ramp(k, s): R[k] = np.array([[int(h[i:i+2], 16) for i in (0, 2, 4)] for h in s.split()], float)
ramp('ink', '08030A 120A1C 1C1030 2A1A44 3A2860')
ramp('wine', '1E0C3A 2E1458 46207A 62309C 8448BE')
ramp('blood', '40208A 6A3CC0 9460E8 B68CF6 D4B8FF')
ramp('bone', '6A6478 948CA4 BEB6CE DCD6E8 EEEAF6 FCFAFF')
ramp('glow', 'A070F0 BC94FA D4B8FF E8DAFF F8F4FF')
ramp('slate', '1A141C 2A222E 3E3444 564A5C 726478')
ramp('skin', '8A7A80 B4A4A8 D8CACC F0E6E6 FFF8F6')

def glyph(b, x, y, z, s, rows, mat='glow', back=False):
    """a rune of the mod's own as little blocks on a front (or back) face"""
    for j, row in enumerate(rows):
        for i, c in enumerate(row):
            if c == '#': box(b, x + (i - 2) * s * (-1 if back else 1), y + (2 - j) * s, z, s, s, s * .5, mat)
RUNE = ('#.#.#', '.###.', '..#..', '..#..', '.###.')
EYE = ('.###.', '#...#', '#.#.#', '#...#', '.#.#.')

# ---- the singer of the Malevolent Femcantation: a veiled witch with an open mouth, hovering
model('curse_warding_chanter')
body = bone('body', -1, 0, 12, 0)
box(body, 0, 12, 0, 9, 10, 5, 'ink', art='wall'); box(body, 0, 20, 2.6, 10, 2, 1, 'wine')
glyph(body, 0, 16, 2.8, .9, RUNE, 'blood')
box(body, 0, 8, 0, 8, 4, 4.4, 'wine', art='hairs')
for x, l, w in ((-3, 9, 2.4), (0, 12, 2.8), (3, 8, 2.4), (-1.6, 6, 1.8), (1.8, 7, 1.8)): box(body, x, 8.4 - l, 0, w, l, 2.6, 'ink', art='drip2')
head = bone('head', body, 0, 22, 0)
box(head, 0, 23, .4, 7.4, 8, 6.4, 'skin')
for s in (-1, 1):
    box(head, s * 1.8, 27.4, 3.7, 2.2, .7, .4, 'ink'); box(head, s * 1.8, 26.6, 3.7, .7, .9, .4, 'blood'); box(head, s * 1.8, 25.2, 3.7, .7, 1.5, .4, 'blood')
    box(head, s * 4.4, 17, -.2, 2.2, 15, 6, 'wine', art='hairs'); box(head, s * 5.0, 12, -.8, 1.6, 9, 4, 'wine', art='hairs')
box(head, 0, 31, -.4, 10, 2.6, 7.6, 'ink', art='wall'); box(head, 0, 22, -3.2, 9.6, 10, 2, 'ink', art='wall'); box(head, 0, 33.4, -1, 6, 1.6, 5, 'ink')
box(head, 0, 30.4, 3.6, 8, 1.2, .8, 'bone'); box(head, 0, 31.4, 3.9, 1.6, 3.4, .8, 'bone'); box(head, 0, 32.4, 4.4, .9, .9, .4, 'glow')
for s in (-1, 1): box(head, s * 3, 31.4, 3.9, 1, 2.2, .8, 'bone')
box(head, 0, 23.6, 3.6, 3.2, 1.8, .4, 'ink'); box(head, 0, 24.9, 3.85, 2.2, .5, .4, 'bone')
jaw = bone('jaw', head, 0, 24, 1)
box(jaw, 0, 22.2, 1.4, 5, 1.6, 4.8, 'skin'); box(jaw, 0, 23.6, 3.6, 2.6, .5, .5, 'bone')
for s, n in ((-1, 'armR'), (1, 'armL')):
    a = bone(n, body, s * 5, 20, 0)
    box(a, s * 7.6, 18.4, 0, 6, 3.6, 3.8, 'ink', art='wall'); box(a, s * 12, 18.2, .6, 3.4, 4.2, 4.4, 'wine', art='hairs'); box(a, s * 12.6, 13.4, .6, 2, 5, 2.4, 'ink', art='drip2')
    box(a, s * 14.6, 19, 1, 2.2, 2.6, 2.4, 'skin')
    for k in (-.8, .2, 1.2): box(a, s * 16.4, 19.4 + k * .9, 1.4, 1.8, .6, .7, 'skin')

# ---- the Hex Eater: a black rune maw with bone teeth and one eye
model('curse_warding_eater')
top = bone('skull', -1, 0, 0, -5)
box(top, 0, 1, 0, 15, 7, 11, 'ink', art='chip'); box(top, 0, 1, 7, 12, 4.6, 4, 'ink', art='chip'); box(top, 0, 8, -.6, 11, 2.4, 8, 'wine', art='chip')
glyph(top, 0, 5.8, 5.6, .9, EYE, 'glow')
for s in (-1, 1):
    box(top, s * 7.6, 3, -1, 2.4, 5, 6, 'wine', art='chip')
    box(top, s * 6.6, 9.6, -1.6, 2.4, 3.4, 2.6, 'bone', rot=(-20, 0, -s * 26)); box(top, s * 8.4, 12, -2.6, 1.6, 3.2, 1.8, 'bone', rot=(-30, 0, -s * 44))
    box(top, s * 3.4, 6.2, 5.8, 1.8, 1.4, .8, 'blood')
    for k, z in enumerate((8, 4.6, 1.2, -2.2)): box(top, s * (5.2 if k == 0 else 6.6), -2.2 + (k > 0) * .8, z, 1.4, 3.4 - (k > 0) * .9, 1.4, 'bone')
for x in (-2.8, 0, 2.8): box(top, x, -1.4, 8.2, 1.3, 2.6, 1.3, 'bone')
box(top, 0, 1.2, -5.8, 9, 5, 1.4, 'wine')
low = bone('jaw', top, 0, 0, -5)
box(low, 0, -5.6, 0, 14, 3.4, 11, 'ink', art='chip'); box(low, 0, -5.2, 7, 11, 2.8, 4, 'ink', art='chip'); box(low, 0, -2.4, -.6, 10, .6, 9, 'blood')
for s in (-1, 1):
    for k, z in enumerate((7.6, 4, .4, -3)): box(low, s * (4.6 if k == 0 else 6), -2.4, z, 1.4, 3.2 - (k > 0) * .9, 1.4, 'bone')
for x in (-1.5, 1.5): box(low, x, -2.4, 8.4, 1.2, 2.4, 1.2, 'bone')
box(low, 0, -2.0, 3, 3.6, .7, 8, 'wine'); box(low, 0, -2.0, 8.6, 2.6, .6, 4, 'wine', rot=(-16, 0, 0))

# ---- the severing shears: two bone blades on one pin, crimson edges
model('curse_warding_shears')
pin = bone('pin', -1, 0, 0, 0)
box(pin, 0, -1.4, 0, 3, 2.8, 3, 'ink'); box(pin, 0, 1.4, 0, 1.8, .6, 1.8, 'glow')
for s, n in ((-1, 'bladeR'), (1, 'bladeL')):
    b = bone(n, pin, 0, 0, 0); y = -.5 + s * .5
    for z, w, l in ((1, 4.6, 6), (7, 3.8, 6), (13, 2.8, 5), (18, 1.8, 3.6), (21.4, .9, 2.4)):
        box(b, s * w / 2, y, z + l / 2, w, 1, l, 'bone', art='plate'); box(b, -s * .1, y, z + l / 2, .9, 1.3, l, 'blood')
    box(b, s * 2.4, y, -3.5, 2.2, 1, 6, 'ink', rot=(0, -s * 18, 0))
    cx, cz = s * 5.4, -10.4
    for dx, dz, w, d in ((0, 3.2, 6, 1.6), (0, -3.2, 6, 1.6), (-2.8, 0, 1.6, 6), (2.8, 0, 1.6, 6)): box(b, cx + dx, y - .2, cz + dz, w, 1.4, d, 'ink', art='chip')
    box(b, s * 1.9, y + 1, 4, 1.4, .4, 1.4, 'glow')

# ---- a heart of the old kind, cube built
model('curse_warding_heart')
h = bone('heart', -1, 0, 0, 0)
HEART = ('.##...##.', '####.####', '#########', '#########', '.#######.', '..#####..', '...###...', '....#....')
for j, row in enumerate(HEART):
    for i, c in enumerate(row):
        if c != '#': continue
        edge = any(not (0 <= j + v < len(HEART) and 0 <= i + u < 9 and HEART[j + v][i + u] == '#') for u, v in ((1, 0), (-1, 0), (0, 1), (0, -1)))
        d = 2.4 if edge else 4.4
        box(h, (i - 4) * 2, (3 - j) * 2 - 1, 0, 2, 2, d, 'wine' if edge else 'blood')
for x, y in ((-4, 3), (-4, 1), (-2, 3)): 
    for z in (2.4, -2.4): box(h, x, y, z, 2, 2, .6, 'glow')

# ---- the cursed charge: a block wrapped in talismans, ready to burst
model('curse_warding_charge')
c = bone('block', -1, 0, 0, 0)
box(c, 0, -7, 0, 14, 14, 14, 'wine', art='bands')
box(c, 0, -3.4, 0, 14.6, 6.8, 14.6, 'bone', art='wall')
for s in (-1, 1):
    glyph(c, 0, -.8, s * 7.5, 1.05, RUNE, 'blood', back=s < 0)
    for j, row in enumerate(RUNE):
        for i, ch in enumerate(row):
            if ch == '#': box(c, s * 7.5, -.8 + (2 - j) * 1.05, (i - 2) * 1.05, .5, 1.05, 1.05, 'blood')
box(c, 0, 7, 0, 10, 1.2, 10, 'ink', art='chip'); box(c, 0, 8.2, 0, 2, 3, 2, 'ink'); box(c, 0, 11.2, 0, 1.6, 1.8, 1.6, 'glow')
for x, z in ((-7, -7), (7, -7), (-7, 7), (7, 7)): box(c, x, -7.4, z, 1.8, 14.8, 1.8, 'ink')

# ---- a standing ward stone with a rune and a bone cap
model('curse_warding_stone')
s0 = bone('stone', -1, 0, 0, 0)
box(s0, 0, 0, 0, 10, 3, 8, 'slate', art='chip'); box(s0, 0, 3, 0, 7, 17, 4.4, 'slate', art='chip'); box(s0, 0, 20, 0, 10, 2.2, 6, 'ink', art='chip'); box(s0, 0, 22.2, 0, 6, 1.6, 4, 'bone'); box(s0, 0, 23.8, 0, 2.4, 2.4, 2.4, 'glow', rot=(0, 45, 0))
box(s0, 0, 7, 0, 7.6, 11.6, 5, 'bone', art='wall')
for s in (-1, 1): glyph(s0, 0, 12.8, s * 2.8, 1.15, EYE, 'blood', back=s < 0); box(s0, 0, 18.6, s * 2.4, 7.6, 1.6, .8, 'wine'); box(s0, 0, 4.4, s * 2.4, 7.6, 1.6, .8, 'wine')

# ---- the control bar of the Unbound Slave
model('curse_warding_bar')
x0 = bone('bar', -1, 0, 0, 0)
box(x0, 0, -1, 0, 26, 2.4, 2.8, 'ink', art='bands'); box(x0, 0, 1.2, 0, 2.8, 2.4, 18, 'ink', art='bands')
for s in (-1, 1):
    box(x0, s * 13.6, -1.6, 0, 2.2, 3.6, 3.8, 'bone'); box(x0, 0, .6, s * 9.6, 3.8, 3.6, 2.2, 'bone'); box(x0, s * 7, -1.4, 0, 2, 3.2, 3.4, 'blood')
box(x0, 0, 3.6, 0, 6, 2, 6, 'wine', art='chip'); glyph(x0, 0, 7.8, .2, 1.1, EYE, 'glow'); glyph(x0, 0, 7.8, -.2, 1.1, EYE, 'glow', back=True)

# ---- the mirror's frame (the glass is drawn over it)
model('curse_warding_frame')
f0 = bone('frame', -1, 0, 0, 0)
for s in (-1, 1):
    box(f0, s * 6, -9, 0, 1.8, 18, 2, 'bone', art='plate'); box(f0, 0, -10.6 if s < 0 else 8.6, 0, 14, 2, 2.4, 'bone', art='plate')
    for y in (-10.8, 8.6): box(f0, s * 6.4, y, 0, 3, 2.4, 3, 'ink')
box(f0, 0, 10.6, 0, 6, 2, 2, 'ink'); box(f0, 0, 12.6, 0, 2.4, 3, 1.6, 'bone'); box(f0, 0, 10.8, 1.2, 2, 2, .8, 'glow', rot=(0, 0, 45)); box(f0, 0, -12.8, 0, 3, 2.4, 1.6, 'ink')

finish(sys.argv[1], 'magic_kit_draft', 512)
from PIL import Image, ImageDraw
im = np.array(Image.open(sys.argv[1] + '/magic_kit_draft.png').convert('RGBA')); assert not im[352:].any(), 'sheet rows taken'
g = np.random.default_rng(3); y, x = np.mgrid[0:32, 0:32].astype(float)
def put(u, pal, v):
    p = ramp_(pal); o = np.zeros((32, 32, 4), np.uint8); o[..., :3] = p[np.clip((v * len(p)).astype(int), 0, len(p) - 1)]; o[..., 3] = 255; im[448:480, u:u + 32] = o
def ramp_(s): return np.array([[int(h[i:i+2], 16) for i in (0, 2, 4)] for h in s.split()])
v = .62 + (g.random((32, 32)) - .5) * .2 - .22 * (((x + y) % 8) < 2)
put(0, '9460E8 B68CF6 D4B8FF F8F4FF', v)              # lilac
put(32, '46207A 6A3CC0 9460E8 B68CF6', v)             # violet
put(64, '0C0618 1C1030 2A1A44', v)                    # deep
put(96, 'E8DAFF F8F4FF FFFFFF', g.random((32, 32)))   # light
put(128, '08030A 120A1C 1C1030', v)                   # ink
put(160, 'BEB6CE DCD6E8 EEEAF6 FCFAFF', v)            # pale
put(192, 'FFFFFF', x * 0)
# two tapes of 16 invented glyphs, 32 px each: bare light writing (y 352) and writing on an ink band with violet edges (y 384)
def glyphs(seed):
    r = np.random.default_rng(seed); out = []
    while len(out) < 16:
        a = np.zeros((7, 5), bool)
        for _ in range(int(r.integers(3, 6))):
            if r.random() < .5: c = int(r.integers(0, 5)); p, q = sorted(r.integers(0, 7, 2)); a[p:q + 1, c] = True
            else: row = int(r.integers(0, 7)); p, q = sorted(r.integers(0, 5, 2)); a[row, p:q + 1] = True
        if r.random() < .4: d = int(r.integers(0, 3)); [a.__setitem__((d + i, i), True) for i in range(5)]
        if 9 <= a.sum() <= 19: out.append(a)
    return out
for k, a in enumerate(glyphs(11)):
    big = np.kron(a, np.ones((4, 4))).astype(bool)          # 28 x 20
    big = np.pad(big, ((2, 2), (6, 6)))
    halo = big.copy()
    for ax in (0, 1):
        for s in (-2, 2): halo |= np.roll(big, s, ax)
    cell = np.zeros((32, 32, 4), np.uint8); cell[halo] = (106, 60, 192, 210); cell[big] = (244, 236, 255, 255)
    im[352:384, k * 32:k * 32 + 32] = cell
    band = np.zeros((32, 32, 4), np.uint8); band[2:30] = (24, 12, 44, 215); band[2:5] = (148, 96, 232, 255); band[27:30] = (148, 96, 232, 255); band[big] = (232, 218, 255, 255)
    im[384:416, k * 32:k * 32 + 32] = band
Image.fromarray(im).save(sys.argv[1] + '/magic_kit_draft.png', optimize=True)
