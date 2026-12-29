"""Rock Magic figures (boulders, a split boulder, crags, flint flakes, stone spikes, slabs, a torn-out peak) and the block tiles of the sheet. Own designs, cube-built.
Run: bv/bin/python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
from PIL import Image
L.K = 1                                          # one texture pixel a unit, as Minecraft is
N = 64

def pal(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
def pick(p, v): return p[(np.clip(v, 0, .999) * len(p)).astype(int)]
def cells(g, step, jit):
    """uneven stones: for every pixel the nearest seed, the gap to the second, and a tone of its own (tiles without a seam)"""
    y, x = np.mgrid[0:N, 0:N]; c = N // step
    pts = [((i % c) * step + g.uniform(-jit, jit) + (i // c % 2) * step / 2, (i // c) * step + g.uniform(-jit, jit)) for i in range(c * c)]
    d = np.stack([np.hypot((x - a + N / 2) % N - N / 2, ((y - b + N / 2) % N - N / 2) * 1.15) for a, b in pts]); o = np.sort(d, 0); who = d.argmin(0)
    return who, o[1] - o[0], g.random(c * c)[who]

def block(kind):
    g = seed('rock', kind); y, x = np.mgrid[0:N, 0:N]
    def speck(sc): return np.kron(g.random((N // sc, N // sc)), np.ones((sc, sc)))
    low = noise(g, N, N, 8)
    if kind == 'stone':
        v = .56 + (speck(2) - .5) * .20 + (low - .5) * .42 + (speck(1) - .5) * .12
        streak = (np.kron(g.random((N, N // 4)), np.ones((1, 4))) > .86); v = v - .20 * streak + .14 * np.roll(streak, 1, 0)
        return pick(pal('55555A 67676C 78787D 89898E 9A9A9E ADADB0'), v)
    if kind == 'cobble':
        who, gap, tone = cells(g, 8, 2.6); seam = gap < 1.5
        v = .56 + (tone - .5) * .52 + (speck(1) - .5) * .20; v = np.where(seam, .06, v); v += .24 * (~seam & np.roll(seam, 1, 0)) - .16 * (~seam & np.roll(seam, -1, 0))
        return pick(pal('2E2E33 4C4C52 66666C 808086 9A9AA0 B8B8BC'), v)
    if kind == 'andesite':
        v = .58 + (speck(2) - .5) * .28 + (low - .5) * .24
        out = pick(pal('66686A 7C7E80 919394 A6A8A8 BBBCBA D2D2CE'), v); r = g.random((N // 2, N // 2)); r = np.kron(r, np.ones((2, 2)))
        out[r > .91] = (216, 216, 210); out[r < .07] = (72, 74, 80); return out
    if kind == 'flint':
        who, gap, tone = cells(g, 12, 4.5); v = .34 + (tone - .5) * .62 + (speck(1) - .5) * .10 + .30 * (gap < 1.2)
        out = pick(pal('15161B 22242B 30333C 40444F 59606E 8A93A2'), v); out[(gap < 1.2) & (speck(2) > .72)] = (168, 178, 192); return out
    if kind == 'gravel':
        who, gap, tone = cells(g, 5 + 3, 3.4); w2, g2, t2 = cells(g, 4, 1.6)
        use = speck(8) > .45; t = np.where(use, tone, t2); seam = np.where(use, gap < 1.4, g2 < .7)
        v = .5 + (t - .5) * .8 + (speck(1) - .5) * .22; v = np.where(seam, .12, v)
        out = pick(pal('35322F 57524E 736D68 8E8984 A8A49F C4C0BA'), v); warm = (t > .42) & (t < .62) & ~seam; out[warm] = out[warm] * np.array([1.08, .98, .88]); return out
    if kind == 'deep':
        v = .46 + (speck(2) - .5) * .20 + (low - .5) * .26
        streak = np.kron(g.random((N // 2, N // 8)), np.ones((2, 8))); v = v + (streak - .5) * .44
        return pick(pal('1B1C21 28292F 35373E 43454D 53555E 686A72'), v)
    if kind == 'pit':                                   # the floor of a crater: broken dark stone
        who, gap, tone = cells(g, 8, 3.4); v = .42 + (tone - .5) * .5 + (speck(1) - .5) * .24; v = np.where(gap < 1.2, .03, v)
        return pick(pal('0E0E12 191A1F 25262C 32333A 41424A'), v)
    out = pick(pal('1B1C21 2A2B31 3A3C43 4B4D55 5E6068'), .5 + (speck(2) - .5) * .4 + (low - .5) * .5)      # seam: dark rock split by the amber of the magic
    c = noise(g, N, N, 9); vein = np.abs(c - .5) < .030; near = (np.abs(c - .5) < .068) & ~vein
    out[near] = (150, 74, 18); out[vein] = pick(pal('F08A18 FFAA30 FFC850 FFE080'), g.random((N, N)))[vein]; return out

KINDS = ('stone', 'cobble', 'andesite', 'flint', 'gravel', 'deep', 'pit', 'seam')
TILE = {k: block(k) for k in KINDS}
_paint = L.paint
EDGED = {'gstone': ('stone', 1.06), 'gcobble': ('cobble', 1.08), 'gand': ('andesite', 1.08), 'gdeep': ('deep', 1.3), 'edge': ('andesite', 1.15)}
def paint(f, light):
    m, lift = EDGED.get(f['mat'], (f['mat'], 0))
    if m not in TILE: return _paint(f, light)
    h, w = light.shape; g = seed('face', f['id']); a, b = int(g.integers(0, N // 4)) * 4, int(g.integers(0, N // 4)) * 4
    out = TILE[m][(np.arange(h) + b) % N][:, (np.arange(w) + a) % N].copy()
    y, x = np.mgrid[0:h, 0:w]; edge = np.ones((h, w))
    if min(h, w) > 4: edge = edge + .20 * (y < 1) + .10 * (x < 1) - .24 * (y > h - 2) - .14 * (x > w - 2)        # a lit upper edge, a dark lower one: every cube reads by itself
    shade = .40 + .84 * light
    if m == 'seam': shade = np.where((out[..., 0] > 140) & (out[..., 2] < 120), 1.05, shade)
    out = out * (shade * edge)[..., None]
    if lift:                                            # a pale rim on the upper and side edges: the shape of each limb shows from far off
        out = out * lift; rim = (y < 1) | (x < 1) | (x > w - 2)
        if min(h, w) > 3: out = np.where(rim[..., None], out * .35 + np.array([214, 214, 218]) * (.45 + .4 * light)[..., None], out)
    return np.clip(out, 0, 255)
L.paint = paint

def st(b, x, y, z, w, h, d, mat='stone', rot=(0, 0, 0), at=None): box(b, x, y, z, w, h, d, mat, rot=rot, at=at)
def cube(b, x, y, z, s, mat='stone', rot=(0, 0, 0)): box(b, x, y - s / 2, z, s, s, s, mat, rot=rot)      # by its middle

# ---------------------------------------------------------------- the boulder (its middle at 0, about 26 across)
model('rock_boulder')
b = bone('body', -1, 0, 0, 0)
cube(b, 0, 0, 0, 17, 'stone')
for k, (x, y, z, s, m) in enumerate(((8, 3, 1, 10, 'andesite'), (-8, -1, 3, 11, 'cobble'), (1, 8, -2, 11, 'cobble'), (0, -8, -1, 11, 'deep'), (2, 1, 8, 10, 'stone'), (-2, 0, -8, 11, 'andesite'),
                                     (6, 7, 6, 8, 'stone'), (-7, 7, -5, 8, 'andesite'), (7, -6, -6, 8, 'cobble'), (-6, -6, 6, 8, 'stone'), (9, -2, -4, 6, 'deep'), (-3, 6, 8, 6, 'seam'))):
    cube(b, x, y, z, s, m, rot=(k * 23 % 50 - 25, k * 41, k * 17 % 40 - 20))

# ---------------------------------------------------------------- half a boulder: it lies at +x of the break, the fresh face at x = 0
model('rock_half')
b = bone('body', -1, 0, 0, 0)
st(b, 4.5, -8, 0, 9, 16, 17, 'stone')
st(b, .2, -6.4, 0, .6, 13, 14, 'seam')
for k, (x, y, z, s, m) in enumerate(((10, 2, 1, 9, 'andesite'), (6, 7, -3, 9, 'cobble'), (5, -8, 2, 9, 'deep'), (7, 1, 7, 8, 'cobble'), (6, -1, -8, 8, 'andesite'), (11, -4, -3, 6, 'cobble'), (9, 6, 5, 6, 'stone'))):
    cube(b, x, y, z, s, m, rot=(k * 23 % 40 - 20, k * 37, k * 17 % 30 - 15))

# ---------------------------------------------------------------- a small boulder
model('rock_lump')
b = bone('body', -1, 0, 0, 0)
cube(b, 0, 0, 0, 9, 'cobble')
for x, y, z, s, m, r in ((3.6, 1, 1, 6, 'stone', (10, 30, 12)), (-3.4, -1, 2, 6, 'andesite', (-16, 50, 8)), (0, 3, -3, 6, 'deep', (20, 10, -14))): cube(b, x, y, z, s, m, rot=r)

# ---------------------------------------------------------------- pebbles: single blocks
for name, m in (('rock_bit', 'stone'), ('rock_bita', 'andesite'), ('rock_bitd', 'deep')):
    model(name); b = bone('body', -1, 0, 0, 0); cube(b, 0, 0, 0, 8, m)

# ---------------------------------------------------------------- a crag: a jagged tooth of rock that stands on y 0, about 34 tall, leaning to +z
model('rock_crag')
b = bone('body', -1, 0, 0, 0)
st(b, 0, -4, 0, 14, 15, 13, 'stone', rot=(5, 12, -3)); st(b, .6, 9, 1.2, 10.4, 11, 10, 'andesite', rot=(10, 36, 4)); st(b, .2, 18, 2.8, 7.4, 9, 7, 'stone', rot=(14, 8, -5)); st(b, .8, 25, 4.4, 4.6, 8, 4.6, 'andesite', rot=(18, 40, 6)); st(b, .8, 31, 5.8, 2.4, 6, 2.4, 'stone', rot=(20, 10, 0))
st(b, 7.2, -2, -1, 7, 15, 7, 'cobble', rot=(-6, 24, -14)); st(b, -6.8, -2, 1.6, 6.4, 11, 6.4, 'deep', rot=(8, -20, 17)); st(b, -2, -3, -6.6, 7, 9, 6, 'cobble', rot=(-14, 30, 8))

# ---------------------------------------------------------------- a flake of flint: flat, its point towards +z, 22 long
model('rock_flake')
b = bone('body', -1, 0, 0, 0)
st(b, 0, -1.6, -3, 9, 3.2, 8, 'flint'); st(b, .6, -1.4, 2.6, 7, 2.8, 5, 'flint', rot=(0, 9, 0)); st(b, .4, -1.2, 6.6, 4.6, 2.4, 4, 'flint', rot=(0, 16, 0)); st(b, 0, -.9, 9.6, 2.4, 1.8, 3.4, 'flint', rot=(0, 6, 0)); st(b, -.2, -.6, 12, 1, 1.2, 2.6, 'andesite')
st(b, -1, -1.2, -8.6, 6, 2.4, 4, 'flint', rot=(0, -20, 0)); st(b, -3.8, -.6, -1, 2.4, 1.2, 9, 'andesite', rot=(0, 14, 0)); st(b, 4.6, -.5, -3, 1.6, 1, 6, 'andesite', rot=(0, -12, 0)); st(b, 0, 1.2, -1, 1.6, 1, 11, 'deep')

# ---------------------------------------------------------------- a spike of stone, stands on y 0, 24 tall
model('rock_spike')
b = bone('body', -1, 0, 0, 0)
st(b, 0, -3, 0, 7, 11, 7, 'deep'); st(b, 0, 8, 0, 5, 7, 5, 'stone', rot=(0, 45, 0)); st(b, 0, 15, 0, 3.2, 6, 3.2, 'andesite'); st(b, 0, 21, 0, 1.6, 5, 1.6, 'andesite', rot=(0, 45, 0))

# ---------------------------------------------------------------- a slab of the ground, heaved up: 18 wide, its top at y 0
model('rock_slab')
b = bone('body', -1, 0, 0, 0)
st(b, 0, -6, 0, 17, 6, 15, 'stone'); st(b, -2, -.4, 1, 10, 2.4, 9, 'cobble', rot=(0, 18, 0)); st(b, 4, -10, -1, 9, 5, 10, 'deep', rot=(0, -12, 0)); st(b, -6, -9, 3, 6, 4, 7, 'cobble')

# ---------------------------------------------------------------- a plate of rock for the skin: 10 wide, 10 high, its face to +z
model('rock_plate')
b = bone('body', -1, 0, 0, 0)
st(b, 0, -5, 0, 10, 10, 3, 'stone'); st(b, -1.6, -3.6, 1.8, 5.4, 6, 1.4, 'andesite', rot=(0, 0, 10)); st(b, 2.8, -.6, 1.6, 3.6, 4, 1.2, 'cobble', rot=(0, 0, -16)); st(b, 0, -5.6, .6, 6, 1.6, 2.6, 'deep'); st(b, 1, -1.4, 1.7, 1, 5, .8, 'seam', rot=(0, 0, 36))

# ---------------------------------------------------------------- a whole crag torn out of a mountain (middle at 0): peaks above, a broken root below; 52 wide, 60 tall
model('rock_peak')
b = bone('body', -1, 0, 0, 0)
st(b, 0, -8, 0, 36, 18, 34, 'stone'); st(b, -1, 8, 0, 28, 10, 26, 'stone', rot=(0, 8, 0))
for k, (x, y, z, s, m) in enumerate(((18, 0, 6, 15, 'cobble'), (-18, -2, -4, 16, 'andesite'), (4, -2, 18, 15, 'andesite'), (-4, 2, -18, 16, 'cobble'), (14, 4, -12, 14, 'stone'), (-14, 3, 13, 15, 'deep'), (12, -10, 13, 12, 'deep'), (-13, -10, -12, 13, 'cobble'))):
    cube(b, x, y, z, s, m, rot=(k * 13 % 30 - 15, k * 41, k * 17 % 24 - 12))
for x, z, w, h, m, a in ((2, -2, 16, 14, 'andesite', 4), (-10, 6, 11, 10, 'stone', -12), (11, 8, 10, 9, 'stone', 14)):
    st(b, x, 10, z, w, h, w, m, rot=(a, 30, -a)); st(b, x - a * .25, 10 + h - 1, z + a * .2, w * .62, h * .66, w * .62, m, rot=(a, 62, -a)); st(b, x - a * .5, 10 + h * 1.62 - 2, z + a * .35, w * .28, h * .46, w * .28, 'andesite', rot=(a, 14, -a))
for k, (x, z, w, h, m) in enumerate(((0, 0, 24, 14, 'deep'), (10, -8, 12, 12, 'cobble'), (-11, 7, 11, 14, 'deep'), (-9, -10, 10, 10, 'stone'), (10, 10, 9, 9, 'cobble'))):
    st(b, x, -8 - h, z, w, h + 1, w, m, rot=(0, k * 27, 0)); st(b, x * 1.1, -8 - h - h * .6, z * 1.1, w * .55, h * .7, w * .55, 'deep', rot=(8, k * 51, -6)); st(b, x * 1.15, -8 - h - h * .95, z * 1.15, w * .22, h * .5, w * .22, 'deep', rot=(-6, k * 17, 9))
st(b, -18.4, -6, 6, 1.2, 14, 3, 'seam', rot=(18, 0, 8)); st(b, 6, -12, 17.6, 3, 16, 1.2, 'seam', rot=(0, 0, -26))

# ---------------------------------------------------------------- a knapped flint head seen flat: in the x-y plane, its point to +y, pale bevels along the edges
model('rock_knap')
b = bone('body', -1, 0, 0, 0)
st(b, 0, -9, 0, 10, 8, 3, 'flint'); st(b, 0, -1, 0, 8, 6, 3.4, 'flint'); st(b, 0, 5, 0, 5.4, 5, 2.8, 'flint'); st(b, 0, 10, 0, 2.8, 4, 2.2, 'flint'); st(b, 0, 14, 0, 1.4, 3, 1.6, 'edge')
for s in (1, -1):
    st(b, s * 4.9, -8, 0, 1.6, 9, 3.6, 'edge', rot=(0, 0, s * 8)); st(b, s * 3.5, 0, 0, 1.4, 9, 3.8, 'edge', rot=(0, 0, s * 19)); st(b, s * 1.7, 7.4, 0, 1.2, 7, 3.2, 'edge', rot=(0, 0, s * 18))
st(b, 0, -13, 0, 5, 4, 2.6, 'deep'); st(b, 0, -6, 0, 1.4, 12, 4.2, 'deep')

# ---------------------------------------------------------------- the Boulder Titan: a hunched crag giant, long arms to the ground; faces +z, stands on y 0, about 62 tall
model('rock_giant')
legs = bone('legs', -1, 0, 0, 0); body = bone('body', -1, 0, 26, 0); head = bone('head', body, 0, 50, 8)
for s in (1, -1):
    st(legs, s * 10, 0, 1.5, 14, 9, 17, 'gdeep'); st(legs, s * 9, 8, 0, 11, 19, 12, 'gcobble', rot=(0, 0, -s * 5))
st(legs, 0, 22, 0, 22, 9, 14, 'gdeep')
st(body, 0, 29, 1, 24, 9, 16, 'gcobble'); st(body, 0, 36, 2, 36, 17, 22, 'gstone'); st(body, 0, 48, -3, 28, 8, 17, 'gand')
st(body, -1.5, 37, 13.4, 3, 9, 1, 'seam'); st(body, 1, 43, 13.6, 3, 8, 1, 'seam', rot=(0, 0, -30))
for s in (1, -1): st(body, s * 9.5, 40, 12.5, 14, 11, 3, 'gand', rot=(0, 0, s * 6))
for x, y, w, h, a in ((-9, 54, 7, 11, 16), (3, 55, 8, 13, -6), (12, 51, 6, 9, -22)): st(body, x, y, -7, w, h, w, 'gdeep', rot=(-18, 30, a))
st(head, 0, 49, 12, 15, 13, 13, 'gand'); st(head, 0, 58.5, 17.5, 17, 4, 4, 'gcobble'); st(head, 0, 47, 15, 13, 5, 9, 'gcobble'); st(head, 0, 60, 9, 9, 4, 9, 'gstone')
for s in (1, -1): st(head, s * 3.8, 55, 18.6, 4.4, 2.8, .8, 'light')
st(head, 0, 51.6, 19.6, 8, 1.6, .8, 'light')
for s, n in ((1, 'A'), (-1, 'B')):
    arm = bone('arm' + n, body, s * 20, 48, 2); fore = bone('fore' + n, arm, s * 26, 29, 2)
    cube(arm, s * 25, 51, 1, 19, 'gand', rot=(8, s * 20, -s * 10)); cube(arm, s * 28, 59, -1, 9, 'gstone', rot=(20, 35, -s * 28)); st(arm, s * 25.5, 27, 2, 10, 19, 11, 'gcobble', rot=(0, 0, s * 4))
    st(fore, s * 27, 13, 2.5, 14, 18, 15, 'gstone'); st(fore, s * 27.5, 1, 4, 17, 14, 18, 'gcobble')
    for k in range(3): cube(fore, s * 27.5 + (k - 1) * 5.6, 5, 13.6, 5, 'gand')
    cube(fore, s * 34, 26, 2, 7, 'gdeep', rot=(30, 20, 40))

finish(sys.argv[1], 'magic_kit_draft', 512)

# ---------------------------------------------------------------- the block tiles, 64 x 64 (four blocks each way at sixteen pixels a block), in the bottom row
sheet = Image.open(sys.argv[1] + '/magic_kit_draft.png').convert('RGBA')
assert not np.array(sheet)[448:, :, 3].any(), 'the models reach into the tile row'
for k, kind in enumerate(KINDS):
    g = seed('a', kind); img = np.zeros((N, N, 4), np.uint8); img[..., :3] = np.clip(TILE[kind], 0, 255); img[..., 3] = np.kron(g.integers(240, 256, (32, 32)), np.ones((2, 2)))
    sheet.paste(Image.fromarray(img), (k * 64, 448))
sheet.save(sys.argv[1] + '/magic_kit_draft.png', optimize=True)
