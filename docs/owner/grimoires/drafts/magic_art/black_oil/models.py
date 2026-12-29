"""Blocky pieces for Black Oil Magic (an oil fist, a hand with long nails, ritual candles, oil-coated arms, torn ground blocks, a skull and bone for the tar, the three readings of the nails),
built, lit and baked in Blender through spell_lib. 16 units = one block, one texture pixel a unit. Run: python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender')
import numpy as np, spell_lib
from spell_lib import *
spell_lib.K = 1
MATS = ('oil', 'nail', 'wax', 'wick', 'dirt', 'stone', 'bone', 'socket', 'heart', 'mana', 'heat', 'glass')
for k in MATS: R[k] = R['rock']
def rgb(h): return np.array([(h >> 16) & 255, (h >> 8) & 255, h & 255], float)
def pick(cols, g, h, w): a = np.array([rgb(c) for c in cols]); return a[g.integers(0, len(cols), (h, w))]
_paint = spell_lib.paint
def mine(f, light):
    m = f['mat']
    if m not in MATS: return _paint(f, light)
    h, w = light.shape; g = seed(f['id']); y, x = np.mgrid[0:h, 0:w]; up = h - 1 - y; side = f['side']; top = side == 'top'
    lit = (.55 + .9 * light)[..., None]
    if m in ('oil', 'nail', 'wax'):
        out = pick((0x120A18, 0x0E0814, 0x170D1F, 0x0B060F), g, h, w)
        n = noise(g, h, w, 4); flow = noise(g, h, w, 6)
        out[n > .66] = rgb(0x2C1A3A); out[n > .80] = rgb(0x46275C)
        band = ((x + (flow * 7).astype(int) - y // 2) % 11)
        if m != 'wax':
            out[(band == 0) & (flow > .42)] = rgb(0x8A4ED8); out[(band == 1) & (flow > .55)] = rgb(0xD9702A)
            if h > 2 and w > 2:
                out[0, :] = rgb(0xB070F0); out[:, 0] = rgb(0x6E3AA8); out[h - 1, :] = rgb(0xC8651E); out[0, :][g.random(w) < .25] = rgb(0xE8B4FF)
            if h >= 4 and w >= 4: out[1, 1] = rgb(0xFFFFFF); out[1, 2] = rgb(0xD8C0FF); out[2, 1] = rgb(0xD8C0FF)
            if m == 'nail': out[(x == w // 2) & (up > 0)] = rgb(0x6C3C9C)
            lit = (.78 + .42 * light)[..., None]
        else:
            out = pick((0x1C1620, 0x181219, 0x221B27, 0x141016), g, h, w)
            out[:, 0] = rgb(0x4C3A60); out[0, :] = rgb(0x6A5480); out[(x % 4 == 2) & (y < 3 + (x * 7) % 9)] = rgb(0x3A2C4A)
    elif m == 'wick': out = pick((0x6A5040, 0x8A6A50, 0x2A1C14), g, h, w)
    elif m == 'dirt':
        out = pick((0x866043, 0x79553A, 0x97704F, 0x6A4A32, 0x5C4030), g, h, w); out[g.random((h, w)) < .05] = rgb(0x8A8A8A)
        if side != 'bottom':
            drip = 2 + (noise(g, h, w, 3) * 7).astype(int); o = y < (h if top else drip)
            out[o] = rgb(0x160C1E); out[o & (y == 0)] = rgb(0x9A5CE0); out[o & (noise(g, h, w, 3) > .72)] = rgb(0x3C2050)
    elif m == 'stone':
        out = pick((0x848484, 0x7C7C7C, 0x8E8E8E, 0x6E6E72), g, h, w); o = y < (h if top else 1 + (noise(g, h, w, 3) * 6).astype(int)); out[o] = rgb(0x160C1E); out[o & (y == 0)] = rgb(0xD9702A)
    elif m == 'bone':
        out = pick((0xD8D4C0, 0xCCC8B2, 0xE4E0CE, 0xBDB8A0), g, h, w); o = y > h - 2 - (noise(g, h, w, 3) * 5).astype(int); out[o] = rgb(0x1A1022); out[o & (noise(g, h, w, 2) > .7)] = rgb(0x6E3AA8)
    elif m == 'socket': out = pick((0x140A14, 0x1E101C), g, h, w)
    elif m in ('heart', 'mana', 'heat', 'glass'):
        base = {'heart': (0xE8202C, 0xC8101C, 0x7A0008), 'mana': (0x3C9CFF, 0x1E6CE0, 0x0E3C8C), 'heat': (0xFF9A20, 0xF0600C, 0xA02800), 'glass': (0xE8F4FF, 0xC4D8EC, 0x7E96B4)}[m]
        out = pick((base[0], base[1]), g, h, w); out[(x == w - 1) | (up == 0)] = rgb(base[2])
        if h >= 3 and w >= 3: out[1, 1] = rgb(0xFFFFFF)
        lit = (.95 + .25 * light)[..., None]
    return np.clip(out * lit, 0, 255)
spell_lib.paint = mine

# ---------------------------------------------------------------- the fist of black oil, front +z
model('black_oil_fist'); b = bone('body', -1, 0, 0, 0)
box(b, 0, -6, -2, 14, 12, 8, 'oil')                                   # the palm
for k, x in enumerate((-5.25, -1.75, 1.75, 5.25)):                    # four fingers rolled over the front
    box(b, x, 1.5, 4, 3.3, 5, 5, 'oil'); box(b, x, -4.5, 4.6, 3.3, 6, 3.8, 'oil')
    box(b, x, 3.2, 1.5, 3.4, 3.6, 4, 'oil')                           # knuckle
box(b, -2.5, -7.4, 3.6, 10, 3.6, 5, 'oil'); box(b, 6.8, -5, 0, 3.4, 5, 7, 'oil')   # the thumb
box(b, 0, -5, -9, 10, 10, 6, 'oil'); box(b, 0.5, -4, -14, 7.5, 7.5, 5, 'oil'); box(b, -0.5, -2.5, -18.5, 5, 5, 4, 'oil')   # the wrist, breaking up
box(b, 2.5, 0, -23, 3, 3, 3, 'oil'); box(b, -3, -5, -22, 2, 2, 3, 'oil')
for x, z, l in ((-4, 1, 4), (3, -4, 6), (-1, -10, 3)): box(b, x, -6 - l, z, 2, l, 2, 'oil'); box(b, x, -7.5 - l, z, 2.8, 2.2, 2.8, 'oil')

# ---------------------------------------------------------------- the hand with five long nails, palm down, fingers +z
model('black_oil_hand'); b = bone('body', -1, 0, 0, 0)
box(b, 0, -2, -3, 11, 4, 9, 'oil'); box(b, 0, -2.5, -10, 7, 5, 6, 'oil'); box(b, 0, -2, -15, 5, 4, 4, 'oil'); box(b, 0.5, -1.5, -19, 3, 3, 3, 'oil')
for k, (x, ln) in enumerate(((-4.2, 1.0), (-1.4, 1.18), (1.4, 1.12), (4.2, .9))):
    j = bone('f%d' % (k + 1), b, x, 0, 1.5)
    box(j, x, -1.5, 4, 2.5, 3, 5, 'oil'); box(j, x, -1.7, 8, 2.2, 2.8, 3.6, 'oil')
    z = 9.6
    for n, (wd, hg, l, drop) in enumerate(((2.0, 2.0, 6, 0), (1.5, 1.6, 6, -1.1), (1.0, 1.1, 5, -3.0), (.6, .7, 3, -5.2))):
        box(j, x, -.8 + drop * ln, z + l * ln / 2, wd, hg, l * ln, 'nail', rot=(8 + 9 * n, 0, 0)); z += (l - .9) * ln
t = bone('f5', b, 5.5, -.5, -3)
box(t, 7.5, -2, -.5, 2.8, 3, 6, 'oil', rot=(0, 28, 0)); box(t, 9.2, -1.6, 4, 1.9, 1.9, 5, 'nail', rot=(10, 16, 0)); box(t, 9.9, -2.8, 8, 1.1, 1.1, 4, 'nail', rot=(24, 6, 0))

# ---------------------------------------------------------------- a black ritual candle, foot at 0
model('black_oil_candle'); b = bone('body', -1, 0, 0, 0)
box(b, 0, 0, 0, 10, 1.5, 10, 'oil'); box(b, 0.5, 1, -0.5, 8, 1.5, 8, 'oil')
box(b, 0, 2, 0, 5, 16, 5, 'wax'); box(b, 0, 17.5, 0, 6, 1.6, 6, 'wax'); box(b, -1, 18.6, 1, 3, 1.2, 3, 'wax')
for x, z, y0, l in ((2.6, 1, 9, 9), (-2.6, -1, 12, 6), (1, -2.6, 6, 12), (-1, 2.6, 13, 5)):
    box(b, x, y0, z, 1.4, l, 1.4, 'wax'); box(b, x, y0 - .8, z, 2, 1.6, 2, 'wax')
box(b, 0, 19, 0, 1, 3, 1, 'wick')

# ---------------------------------------------------------------- an arm coated to the shoulder, shoulder at 0, hanging down -y
model('black_oil_arm'); b = bone('shoulder', -1, 0, 0, 0)
box(b, 0, -5, 0, 5.6, 7, 5.6, 'oil'); box(b, 0, 1, 0, 7, 2.4, 7, 'oil')
e = bone('elbow', b, 0, -5, 0)
box(e, 0, -11.5, 0, 5.2, 7, 5.2, 'oil'); box(e, 0, -16.5, 0, 7.4, 5.4, 7.4, 'oil')
for x, z in ((-2.4, 3.9), (0, 3.9), (2.4, 3.9)): box(e, x, -17, z, 2.1, 3, 1.4, 'oil')
for x, y0, z, l in ((-3, -10, 1, 4), (3, -13, -2, 3), (1, -21, 2, 5), (-2, -20, -2, 4)):
    box(e, x, y0, z, 1.5, l, 1.5, 'oil'); box(e, x, y0 - 1.6, z, 2.1, 1.8, 2.1, 'oil')

# ---------------------------------------------------------------- torn ground: a dirt block and a stone block, coated on top
model('black_oil_block'); b = bone('body', -1, 0, 0, 0); box(b, 0, -5, 0, 10, 10, 10, 'dirt')
model('black_oil_stone'); b = bone('body', -1, 0, 0, 0); box(b, 0, -5, 0, 10, 9, 10, 'stone'); box(b, 3, 3, -2, 5, 3, 5, 'stone')

# ---------------------------------------------------------------- what sinks in the tar: a skull and a bone
model('black_oil_skull'); b = bone('body', -1, 0, 0, 0)
box(b, 0, 0, 0, 8, 7, 8, 'bone'); box(b, 0, -2, 1, 6, 2.4, 6, 'bone')
for x in (-2, 2): box(b, x, 2.5, 4.05, 2.2, 2, .4, 'socket')
box(b, 0, 1, 4.05, 1, 1.4, .4, 'socket')
model('black_oil_bone'); b = bone('body', -1, 0, 0, 0)
box(b, 0, -1, 0, 2, 2, 14, 'bone')
for z in (-7, 7):
    for x in (-1.2, 1.2): box(b, x, -1.4, z, 2.4, 2.8, 2.6, 'bone')

# ---------------------------------------------------------------- the readings: health, magicule, warmth
model('black_oil_heart'); b = bone('body', -1, 0, 0, 0)
for row, spans in ((4, ((-3.5, 2), (1.5, 2))), (2, ((-4.5, 4), (.5, 4))), (0, ((-4.5, 9),)), (-2, ((-3.5, 7),)), (-4, ((-2, 4),)), (-6, ((-.75, 1.5),))):
    for x0, wd in spans: box(b, x0 + wd / 2, row, 0, wd, 2, 3, 'heart')
model('black_oil_mana'); b = bone('body', -1, 0, 0, 0)
for y0, wd, hg in ((-6, 5, 2), (-4, 8, 5), (1, 6, 2), (3, 4, 2), (5, 2, 2)): box(b, 0, y0, 0, wd, hg, 3, 'mana')
model('black_oil_heat'); b = bone('body', -1, 0, 0, 0)
box(b, 0, -6, 0, 5, 4.5, 3.4, 'heat'); box(b, 0, -1.5, 0, 2.4, 3.5, 2.4, 'heat'); box(b, 0, 2, 0, 2.6, 5, 2.6, 'glass')
for y0 in (1, 3.5, 6): box(b, 2.4, y0, 0, 1.6, .8, 1, 'glass')

finish(sys.argv[1], 'magic_kit_draft', 512)
